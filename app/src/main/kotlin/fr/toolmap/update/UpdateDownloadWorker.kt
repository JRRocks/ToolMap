package fr.toolmap.update

import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import dagger.hilt.android.EntryPointAccessors
import fr.toolmap.core.problem.Problems

/**
 * The download of an update (P41.18.3, docs/specs/app-update.md § 3.2, point 7): one unique WorkManager task with the
 * « network » constraint, in the foreground (`dataSync`) when ToolMap is on screen, an ordinary task otherwise. A cut
 * ends it with [Result.retry]: WorkManager runs it again once the network is back, and it resumes the installer's
 * session where it stopped. A task Android stops after its 10 minutes resumes the same way at the next one.
 */
class UpdateDownloadWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val controller =
            EntryPointAccessors.fromApplication(applicationContext, UpdateEntryPoint::class.java).updateController()
        UpdateNotifications.ensureChannel(applicationContext)
        try {
            setForeground(foregroundInfo())
        } catch (e: IllegalStateException) {
            // Android refuses a foreground service started from the background (API 31+): an ordinary task then.
            Problems.expected("update.worker.foreground", e)
        }
        return when (controller.runDownload { isStopped }) {
            UpdateController.Outcome.DONE -> Result.success()
            UpdateController.Outcome.RETRY -> Result.retry()
            UpdateController.Outcome.FAILED -> Result.failure()
        }
    }

    override suspend fun getForegroundInfo(): ForegroundInfo = foregroundInfo()

    private fun foregroundInfo(): ForegroundInfo {
        val notification = UpdateNotifications.progressNotification(applicationContext, null, 0, 0)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(UpdateNotifications.PROGRESS_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(UpdateNotifications.PROGRESS_ID, notification)
        }
    }

    companion object {
        const val NAME = "app-update"
    }
}
