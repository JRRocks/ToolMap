package fr.toolmap.weather

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.data.weather.WatchAlarm

/**
 * The alarm of the barometer's watch (P41.3, spec § 7.3): `setAndAllowWhileIdle` on the time since the phone started,
 * waking it up, towards [BarometerAlarmReceiver]. Inexact: no permission (an exact alarm would need « Alarmes et
 * rappels », refused by default since Android 14, for nothing more while the phone sleeps).
 */
class AndroidWatchAlarm(
    private val context: Context,
) : WatchAlarm {
    private val manager: AlarmManager get() = context.getSystemService(AlarmManager::class.java)

    override fun set(elapsedMillis: Long) {
        // The system may refuse (500 alarms of one app at most): the watch then simply does not measure.
        catchExpected("weather.watch.alarm", SecurityException::class, IllegalStateException::class) {
            manager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, elapsedMillis, intent(context))
        }
    }

    override fun cancel() {
        catchExpected("weather.watch.alarm", SecurityException::class) { manager.cancel(intent(context)) }
    }

    companion object {
        const val ACTION = "fr.toolmap.weather.WATCH"
        private const val REQUEST = 4141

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
