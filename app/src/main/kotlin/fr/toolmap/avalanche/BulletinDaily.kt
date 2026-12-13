package fr.toolmap.avalanche

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import fr.toolmap.core.avalanche.AvalancheSettings
import fr.toolmap.core.avalanche.BulletinTargets
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.data.avalanche.RiskBulletins
import java.time.Duration
import java.time.Instant
import java.util.concurrent.TimeUnit

@EntryPoint
@InstallIn(SingletonComponent::class)
interface BulletinDailyEntryPoint {
    fun bulletins(): RiskBulletins
}

/**
 * « Télécharger chaque jour » (spec P41, § 5.3 and 5.4): the bulletins of the massifs of the offline zones, each day
 * towards 16:30 French time, once the bulletins of the next day are out. One unique periodic work, kept while the
 * bulletins are on with a key and the daily download ticked, removed otherwise.
 */
object BulletinDaily {
    private const val WORK = "bulletins-daily"
    private const val PERIOD_HOURS = 24L

    /** Puts the daily round in place or takes it away, after [avalanche]; safe to call at each change. */
    fun schedule(
        context: Context,
        avalanche: AvalancheSettings,
        now: Instant = Instant.now(),
    ) {
        catchExpected("avalanche.daily.schedule", IllegalStateException::class) {
            val manager = WorkManager.getInstance(context)
            if (!avalanche.enabled || !avalanche.hasKey || !avalanche.dailyDownload) {
                manager.cancelUniqueWork(WORK)
                return@catchExpected
            }
            val request =
                PeriodicWorkRequestBuilder<Worker>(PERIOD_HOURS, TimeUnit.HOURS)
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .setInitialDelay(Duration.between(now, BulletinTargets.nextDaily(now)))
                    .build()
            // KEEP: a round already planned keeps its hour.
            manager.enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }

    class Worker(
        context: Context,
        params: WorkerParameters,
    ) : CoroutineWorker(context, params) {
        override suspend fun doWork(): Result {
            val entry = EntryPointAccessors.fromApplication(applicationContext, BulletinDailyEntryPoint::class.java)
            // A failed request is noted by the repository and asked again at the next round, not retried here.
            entry.bulletins().daily()
            return Result.success()
        }
    }
}
