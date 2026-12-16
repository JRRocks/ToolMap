package fr.toolmap.download

import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import fr.toolmap.BuildConfig
import fr.toolmap.R
import fr.toolmap.core.datalayer.DataArea
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.download.NetworkStep
import fr.toolmap.core.download.ZoneJob
import fr.toolmap.core.download.ZoneProgress
import fr.toolmap.core.download.ZoneStatus
import fr.toolmap.core.problem.Problems
import fr.toolmap.data.avalanche.RiskBulletins
import fr.toolmap.data.download.RefusalReason
import fr.toolmap.data.download.ZoneDownloader
import fr.toolmap.data.download.ZoneJobStore
import fr.toolmap.data.download.ZoneResult
import fr.toolmap.data.tiles.TileLocation
import fr.toolmap.datalayers.NetworkWork
import fr.toolmap.perf.MapPerfLog
import fr.toolmap.storage.TileStorages
import kotlinx.coroutines.CancellationException

@EntryPoint
@InstallIn(SingletonComponent::class)
interface DownloadEntryPoint {
    fun jobs(): ZoneJobStore

    fun downloader(): ZoneDownloader

    fun bulletins(): RiskBulletins

    fun networkWork(): NetworkWork
}

/**
 * Runs one zone download in a foreground service (WorkManager `dataSync`). Pausing cancels the work: the tiles
 * stored so far stay, and resuming runs the same job again, skipping them. Failures to reach the server end in
 * [Result.retry] (exponential back-off) a few times before the job is marked failed.
 */
class ZoneDownloadWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val jobId = inputData.getString(KEY_JOB_ID) ?: return Result.failure()
        val entry = EntryPointAccessors.fromApplication(applicationContext, DownloadEntryPoint::class.java)
        val jobs = entry.jobs()
        val job = jobs.get(jobId) ?: return Result.failure()
        // Every write below is an update: a job removed from the list while it ran stays removed (P29.7).
        // The maps are on a card that is out: nothing could be stored, so the job is refused now (ADR-042).
        if (!TileStorages.isUsable(applicationContext, TileLocation(applicationContext.filesDir).active())) {
            jobs.update(
                job.copy(
                    status = ZoneStatus.FAILED,
                    message = applicationContext.getString(R.string.download_refused_card),
                    updatedAtMillis = System.currentTimeMillis(),
                ),
            )
            return Result.failure()
        }
        DownloadNotifications.ensureChannel(applicationContext)
        val notificationId = jobId.hashCode()
        val pause = WorkManager.getInstance(applicationContext).createCancelPendingIntent(id)

        fun notification(progress: ZoneProgress) =
            DownloadNotifications.progress(applicationContext, job.request.name, progress, pause)

        try {
            setForeground(foregroundInfo(notificationId, notification(job.progress)))
        } catch (e: IllegalStateException) {
            // Android refused to start the foreground service (app in the background on API 31+): carry on without.
            Problems.expected("download.zone.foreground", e)
        }
        var current =
            job.copy(
                status = ZoneStatus.RUNNING,
                message = null,
                updatedAtMillis = System.currentTimeMillis(),
            )
        jobs.update(current)
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        val startNanos = SystemClock.elapsedRealtimeNanos()
        val result =
            try {
                entry.downloader().run(job.request) { progress ->
                    current = current.copy(progress = progress, updatedAtMillis = System.currentTimeMillis())
                    jobs.update(current)
                    manager.notify(notificationId, notification(progress))
                }
            } catch (e: CancellationException) {
                jobs.update(current.copy(status = ZoneStatus.PAUSED, updatedAtMillis = System.currentTimeMillis()))
                throw e
            }
        if (BuildConfig.PERF_LOG) logTiming(result, (SystemClock.elapsedRealtimeNanos() - startNanos) / 1_000_000L)
        // « Calcul du réseau mobile » after the tiles (P41.12.6): a stop during it pauses the zone, as during the tiles.
        if (result is ZoneResult.Completed) {
            current =
                try {
                    networkStep(jobs, current, entry.networkWork())
                } catch (e: CancellationException) {
                    jobs.update(current.copy(status = ZoneStatus.PAUSED, updatedAtMillis = System.currentTimeMillis()))
                    throw e
                }
        }
        val outcome = finish(jobs, current, result, manager, notificationId)
        // The bulletins of the massifs of the zone, kept offline with it (spec P41, § 5.4): a few kilobytes. The zone
        // is already done: a stop here leaves it done, the bulletins come with the next round.
        if (result is ZoneResult.Completed) entry.bulletins().zone(job.request.shape)
        return outcome
    }

    /**
     * « Calcul du réseau mobile » (P41.12.6, spec § 6): once the tiles are there, the network of the zone is computed
     * (or its ARCEP maps fetched) when the zone keeps it; the step is shown in « Téléchargements ».
     */
    private suspend fun networkStep(
        jobs: ZoneJobStore,
        job: ZoneJob,
        work: NetworkWork,
    ): ZoneJob {
        val request = job.request
        if (DataSet.NETWORK.key !in request.dataSets || job.network?.state == NetworkStep.State.DONE) return job
        var current = job.copy(network = NetworkStep(NetworkStep.State.RUNNING))
        jobs.update(current)
        val outcome =
            work.forZone(DataArea.boxOf(request.shape), request.networkArcep) { done, total ->
                current = current.copy(network = NetworkStep(NetworkStep.State.RUNNING, done, total))
                jobs.update(current)
            }
        val step = current.network ?: NetworkStep()
        current =
            current.copy(
                network =
                    if (outcome.failed) {
                        step.copy(state = NetworkStep.State.FAILED, missing = outcome.failure?.name?.lowercase())
                    } else {
                        step.copy(state = NetworkStep.State.DONE, done = step.total)
                    },
            )
        jobs.update(current)
        return current
    }

    private fun finish(
        jobs: ZoneJobStore,
        job: ZoneJob,
        result: ZoneResult,
        manager: NotificationManager,
        notificationId: Int,
    ): Result {
        val name = job.request.name
        val now = System.currentTimeMillis()
        return when (result) {
            is ZoneResult.Completed -> {
                jobs.update(job.copy(status = ZoneStatus.DONE, progress = result.progress, updatedAtMillis = now))
                val text = applicationContext.getString(R.string.download_notification_done, result.progress.processed)
                manager.notify(notificationId, DownloadNotifications.finished(applicationContext, name, text))
                Result.success()
            }

            is ZoneResult.Interrupted -> {
                val giveUp = runAttemptCount >= MAX_ATTEMPTS
                jobs.update(
                    job.copy(
                        status = if (giveUp) ZoneStatus.FAILED else ZoneStatus.INTERRUPTED,
                        progress = result.progress,
                        message = result.reason,
                        updatedAtMillis = now,
                    ),
                )
                if (giveUp) {
                    val text = applicationContext.getString(R.string.download_notification_failed)
                    manager.notify(notificationId, DownloadNotifications.finished(applicationContext, name, text))
                    Result.failure()
                } else {
                    Result.retry()
                }
            }

            is ZoneResult.Refused -> {
                jobs.update(job.copy(status = ZoneStatus.FAILED, message = refusal(result), updatedAtMillis = now))
                manager.cancel(notificationId)
                Result.failure()
            }
        }
    }

    /** The line the zone scenario of tools/perf reads (docs/specs/performance.md §7, scenario Z). */
    private fun logTiming(
        result: ZoneResult,
        ms: Long,
    ) {
        // Named here, not from the class: R8 renames the classes of the benchmark build.
        val (outcome, progress) =
            when (result) {
                is ZoneResult.Completed -> "completed" to result.progress
                is ZoneResult.Interrupted -> "interrupted" to result.progress
                is ZoneResult.Refused -> "refused" to null
            }
        Log.i(
            MapPerfLog.TAG,
            "zone $outcome ms=$ms total=${progress?.total} " +
                "downloaded=${progress?.downloaded} stored=${progress?.alreadyStored} missing=${progress?.missing} " +
                "failed=${progress?.failed} bytes=${progress?.bytes}",
        )
    }

    private fun refusal(result: ZoneResult.Refused): String =
        applicationContext.getString(
            when (result.reason) {
                RefusalReason.OFFLINE -> R.string.download_refused_offline
                RefusalReason.UNKNOWN_SOURCE -> R.string.download_refused_unknown_source
                RefusalReason.TOO_MANY_TILES -> R.string.download_refused_too_many
                RefusalReason.RESTRICTED_SOURCE -> R.string.download_refused_restricted
                RefusalReason.NOTHING_TO_DOWNLOAD -> R.string.download_refused_nothing
            },
        )

    private fun foregroundInfo(
        notificationId: Int,
        notification: android.app.Notification,
    ): ForegroundInfo =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(notificationId, notification)
        }

    companion object {
        const val KEY_JOB_ID = "job-id"
        private const val MAX_ATTEMPTS = 6
    }
}
