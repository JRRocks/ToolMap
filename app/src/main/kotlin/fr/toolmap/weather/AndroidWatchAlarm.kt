package fr.toolmap.weather

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.data.weather.WatchAlarm

/**
 * The alarm of the barometer's watch (P41.3, spec § 7.3): `setAndAllowWhileIdle` on the time since the phone started,
 * waking it up, towards [BarometerAlarmReceiver], asked early enough to go off by the time given ([triggerFor]).
 * Inexact: no permission (an exact alarm would need « Alarmes et rappels », refused by default since Android 14, for
 * nothing more while the phone sleeps).
 */
class AndroidWatchAlarm(
    private val context: Context,
) : WatchAlarm {
    private val manager: AlarmManager get() = context.getSystemService(AlarmManager::class.java)

    override fun set(elapsedMillis: Long) {
        val trigger = triggerFor(SystemClock.elapsedRealtime(), elapsedMillis, Build.VERSION.SDK_INT)
        // The system may refuse (500 alarms of one app at most): the watch then simply does not measure.
        catchExpected("weather.watch.alarm", SecurityException::class, IllegalStateException::class) {
            manager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, trigger, intent(context))
        }
    }

    override fun cancel() {
        catchExpected("weather.watch.alarm", SecurityException::class) { manager.cancel(intent(context)) }
    }

    companion object {
        const val ACTION = "fr.toolmap.weather.WATCH"
        private const val REQUEST = 4141

        /**
         * When to ask for an inexact alarm that must go off by [latestElapsed] (ms since the phone started). Android
         * gives `setAndAllowWhileIdle` a window of 75 % of the delay asked (`AlarmManagerService.maxTriggerTime`):
         * asked at now + d, it may go off until now + 1.75 d. From Android 12, an inexact alarm goes off at the end of
         * its window when nothing else wakes the phone (seen on the emulator: asked at 10 min, it went off every 17 min
         * 30 s), so it is asked at now + (latest − now) / 1.75, the end of its window falling on [latestElapsed]: it
         * goes off between the two, at the end while the phone sleeps. Before Android 12, an alarm goes off at the
         * start of its window: it is asked at [latestElapsed].
         */
        fun triggerFor(
            nowElapsed: Long,
            latestElapsed: Long,
            sdkInt: Int,
        ): Long =
            if (sdkInt < Build.VERSION_CODES.S || latestElapsed <= nowElapsed) {
                latestElapsed
            } else {
                // 1 / 1.75 = 4 / 7, rounded down: the end of the window never passes the time asked.
                nowElapsed + (latestElapsed - nowElapsed) * 4 / 7
            }

        /** The broadcast of the alarm: always the same, so that a new alarm replaces the one set before. */
        fun intent(context: Context): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                REQUEST,
                Intent(context, BarometerAlarmReceiver::class.java).setAction(ACTION),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
    }
}
