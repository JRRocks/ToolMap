package fr.toolmap.storage

import android.content.Context
import android.database.sqlite.SQLiteException
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.Lazy
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import fr.toolmap.core.download.ZoneStatus
import fr.toolmap.core.geo.Bounds
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.tiles.TooManyTilesException
import fr.toolmap.data.download.ZoneDownloader
import fr.toolmap.data.download.ZoneJobStore
import fr.toolmap.data.storage.PurgeOutcome
import fr.toolmap.data.storage.StorageManager
import fr.toolmap.data.tiles.MbTilesStore
import fr.toolmap.download.DownloadScheduler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Where an erasing is: tiles done out of how many, then the compaction of the file. */
data class PurgeProgress(
    val done: Int,
    val total: Int,
    val compacting: Boolean = false,
)

/** What to erase in the storages [storageIds]: the tiles that intersect [area] at [zooms] (« Effacer une zone »). */
data class AreaPurge(
    val storageIds: List<String>,
    val area: Bounds,
    val zooms: IntRange,
)

/**
 * Starts the erasing of tiles in a [TilePurgeWorker] (`docs/specs/library-create-purge.md` § 2, P41.15.2): the sheet can
 * close meanwhile. The worker tells its progress and its outcome here, for the sheet and the storage screen.
 */
@Singleton
class TilePurgeScheduler
    @Inject
    constructor(
        private val workManagerProvider: Lazy<WorkManager>,
    ) {
        private val mutableProgress = MutableStateFlow<PurgeProgress?>(null)

        /** The erasing in course, or `null`. */
        val progress: StateFlow<PurgeProgress?> = mutableProgress.asStateFlow()

        private val mutableResults = MutableSharedFlow<PurgeOutcome>(extraBufferCapacity = 4)

        /** Each erasing finished: « Tuiles effacées : 36 · 1,0 Mo libérés » on the storage screen. */
        val results: SharedFlow<PurgeOutcome> = mutableResults.asSharedFlow()

        fun start(purge: AreaPurge) {
            mutableProgress.value = PurgeProgress(0, 0)
            val data =
                workDataOf(
                    TilePurgeWorker.KEY_STORAGES to purge.storageIds.toTypedArray(),
                    TilePurgeWorker.KEY_BOUNDS to
                        doubleArrayOf(purge.area.minX, purge.area.minY, purge.area.maxX, purge.area.maxY),
                    TilePurgeWorker.KEY_MIN_ZOOM to purge.zooms.first,
                    TilePurgeWorker.KEY_MAX_ZOOM to purge.zooms.last,
                )
            enqueue(data)
        }

        /**
         * Erases the tiles of the finished download [jobId] that no other finished zone of the list needs, then takes
         * the zone off the list (« Effacer ses tuiles », P41.15.3).
         */
        fun startDownload(jobId: String) {
            mutableProgress.value = PurgeProgress(0, 0)
            enqueue(workDataOf(TilePurgeWorker.KEY_JOB to jobId))
        }

        private fun enqueue(data: Data) {
            val work = OneTimeWorkRequestBuilder<TilePurgeWorker>().setInputData(data).build()
            workManagerProvider.get().enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.APPEND_OR_REPLACE, work)
        }

        internal fun report(progress: PurgeProgress) {
            mutableProgress.value = progress
        }

        internal fun finished(outcome: PurgeOutcome?) {
            mutableProgress.value = null
            if (outcome != null) mutableResults.tryEmit(outcome)
        }

        private companion object {
            const val WORK_NAME = "tile-purge"
        }
    }

@EntryPoint
@InstallIn(SingletonComponent::class)
interface TilePurgeEntryPoint {
    fun storage(): StorageManager

    fun store(): MbTilesStore

    fun jobs(): ZoneJobStore

    fun downloads(): DownloadScheduler

    fun purges(): TilePurgeScheduler

    fun downloader(): ZoneDownloader
}

/**
 * Erases the tiles of an [AreaPurge], storage after storage, then compacts each file when the phone has room for it. A
 * download running in one of these storages is paused meanwhile, then started again.
 */
class TilePurgeWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val entry = EntryPointAccessors.fromApplication(applicationContext, TilePurgeEntryPoint::class.java)
        val purges = entry.purges()
        val jobId = inputData.getString(KEY_JOB)
        val plan = if (jobId != null) planOfDownload(entry, jobId) else readPurge()?.let { planOfArea(entry, it) }
        if (plan == null) {
            purges.finished(null)
            return Result.failure()
        }
        val paused = pauseDownloads(entry, plan.storages)
        var outcome = PurgeOutcome.NONE
        var erased = false
        try {
            val total = plan.total
            var before = 0
            for (storage in plan.storages) {
                val onProgress = { done: Int, _: Int -> purges.report(PurgeProgress(before + done, total)) }
                val onCompacting = { purges.report(PurgeProgress(total, total, compacting = true)) }
                val one = plan.erase(storage, onProgress, onCompacting)
                before += one.removed
                outcome += one
            }
            erased = true
        } catch (e: IOException) {
            // The tile folder went (card out) while erasing: what was erased stays erased.
            Problems.expected("storage.purge.area", e)
        } catch (e: SQLiteException) {
            // A file that cannot be written (full disk, damaged): what was erased stays erased.
            Problems.expected("storage.purge.area.sqlite", e)
        } finally {
            paused.forEach { entry.downloads().resume(it) }
        }
        // « Effacer ses tuiles »: the zone then leaves the downloads list (§ 2).
        if (erased && jobId != null) entry.downloads().remove(jobId)
        purges.finished(outcome)
        return Result.success()
    }

    // What one erasing does: the storages it touches, its tile count, and how it erases in one storage.
    private class Plan(
        val storages: List<String>,
        val total: Int,
        val erase: (storage: String, onProgress: (Int, Int) -> Unit, onCompacting: () -> Unit) -> PurgeOutcome,
    )

    private fun planOfArea(
        entry: TilePurgeEntryPoint,
        purge: AreaPurge,
    ): Plan {
        val storage = entry.storage()
        val total = purge.storageIds.sumOf { storage.areaFigures(it, purge.area, purge.zooms).tiles }.toInt()
        return Plan(purge.storageIds, total) { id, onProgress, onCompacting ->
            storage.purgeArea(id, purge.area, purge.zooms, onProgress, onCompacting)
        }
    }

    // The tiles of the download [jobId] that no other finished zone of the list needs (P41.15.3).
    private fun planOfDownload(
        entry: TilePurgeEntryPoint,
        jobId: String,
    ): Plan? {
        val jobs = entry.jobs().jobs.value
        val job = jobs.firstOrNull { it.request.id == jobId } ?: return null
        val others = jobs.filter { it.status == ZoneStatus.DONE && it.request.id != jobId }.map { it.request }
        val tiles =
            try {
                entry.downloader().tilesOnlyIn(job.request, others)
            } catch (e: TooManyTilesException) {
                // A zone too big to plan was never downloaded: nothing of it to erase.
                Problems.expected("storage.purge.download", e)
                return null
            }
        val total = tiles.values.sumOf { zooms -> zooms.values.sumOf { it.size } }
        val storage = entry.storage()
        return Plan(tiles.keys.toList(), total) { id, onProgress, onCompacting ->
            storage.purgeTiles(id, tiles.getValue(id), onProgress, onCompacting)
        }
    }

    private fun readPurge(): AreaPurge? {
        val ids = inputData.getStringArray(KEY_STORAGES)?.toList()?.takeIf { it.isNotEmpty() } ?: return null
        val b = inputData.getDoubleArray(KEY_BOUNDS)?.takeIf { it.size == BOUNDS_SIZE } ?: return null
        val min = inputData.getInt(KEY_MIN_ZOOM, -1)
        val max = inputData.getInt(KEY_MAX_ZOOM, -1)
        if (min < 0 || max < min) return null
        return AreaPurge(ids, Bounds(b[0], b[1], b[2], b[3]), min..max)
    }

    // The downloads of these storages that run or wait: paused while their file is erased (§ 2).
    private fun pauseDownloads(
        entry: TilePurgeEntryPoint,
        storages: Collection<String>,
    ): List<String> {
        val running =
            entry.jobs().jobs.value.filter { job ->
                job.status in DownloadScheduler.ACTIVE &&
                    job.request.sourceIds.any { source -> entry.store().storageIdsOf(source).any(storages::contains) }
            }
        running.forEach { entry.downloads().pause(it.request.id) }
        return running.filter { it.status != ZoneStatus.INTERRUPTED }.map { it.request.id }
    }

    companion object {
        const val KEY_JOB = "job"
        const val KEY_STORAGES = "storages"
        const val KEY_BOUNDS = "bounds"
        const val KEY_MIN_ZOOM = "minZoom"
        const val KEY_MAX_ZOOM = "maxZoom"
        private const val BOUNDS_SIZE = 4
    }
}
