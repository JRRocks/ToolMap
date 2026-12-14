package fr.toolmap.outing

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import fr.toolmap.R
import fr.toolmap.alert.AndroidAlertNotifier
import fr.toolmap.core.eventlog.EventLog
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.service.BackgroundNotification

/**
 * The walker's outing on the phone (P41.8.2, docs/specs/sortie.md § 4.3): « Sortie confiée · retour 17:00 » and
 * « Terminer la sortie » in ToolMap's notification, an inexact alarm at the return time (no permission needed: the
 * exact alarm is the watcher's, P41.8.3), and the questions on the channel of the alerts.
 */
class AndroidOutingNotifier(
    private val context: Context,
    settings: SettingsStore,
) : OutingNotifier {
    private val alerts = AndroidAlertNotifier(context, settings)

    override fun line(returnMs: Long?) {
        if (returnMs == null) {
            BackgroundNotification.remove(context, BackgroundNotification.Part.OUTING)
            return
        }
        BackgroundNotification.update(
            context,
            BackgroundNotification.Part.OUTING,
            BackgroundNotification.Line(
                text = context.getString(R.string.outing_background_line, clock(returnMs)),
                stopLabel = context.getString(R.string.outing_finish),
                stop = action(OutingActionReceiver.ACTION_FINISH),
            ),
        )
    }

    override fun schedule(atMs: Long?) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = action(OutingActionReceiver.ACTION_RETURN_TIME)
        manager.cancel(pending)
        if (atMs == null) return
        catchExpected("outing.reminder.schedule", SecurityException::class) {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, pending)
        }
    }

    override fun ask(
        reminder: OutingReminder,
        returnMs: Long,
    ) {
        val title =
            when (reminder) {
                OutingReminder.RETURN_TIME -> context.getString(R.string.outing_reminder_return, clock(returnMs))

                OutingReminder.BACK_AT_START,
                OutingReminder.STOPPED_NEAR_START,
                -> context.getString(R.string.outing_reminder_back)
            }
        val actions =
            buildList {
                add(
                    NotificationCompat.Action(
                        0,
                        context.getString(R.string.outing_finish),
                        action(OutingActionReceiver.ACTION_FINISH),
                    ),
                )
                if (reminder == OutingReminder.RETURN_TIME) {
                    add(
                        NotificationCompat.Action(
                            0,
                            context.getString(R.string.outing_plus_hour),
                            action(OutingActionReceiver.ACTION_PLUS_HOUR),
                        ),
                    )
                }
            }
        EventLog.event("outing.reminder", "kind" to reminder.name)
        alerts.raiseOuting(title, context.getString(R.string.outing_mine, clock(returnMs)), actions)
    }

    override fun clearAsk() = alerts.clearOuting()

    override fun declined(watcherName: String) {
        alerts.raiseOuting(context.getString(R.string.outing_declined_notify, watcherName), "", emptyList())
    }

    private fun action(name: String): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            name.hashCode(),
            Intent(context, OutingActionReceiver::class.java).setAction(name),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface OutingEntryPoint {
    fun outingController(): OutingController
}

/** « Terminer la sortie », « +1 h » and the alarm of the return time, from the notifications (P41.8.2). */
class OutingActionReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val controller = EntryPointAccessors.fromApplication(context, OutingEntryPoint::class.java).outingController()
        EventLog.event("outing.action", "action" to intent.action)
        when (intent.action) {
            ACTION_FINISH -> controller.finish()
            ACTION_PLUS_HOUR -> controller.plusHour()
            ACTION_RETURN_TIME -> controller.onReturnTime()
        }
    }

    companion object {
        const val ACTION_FINISH = "fr.toolmap.outing.FINISH"
        const val ACTION_PLUS_HOUR = "fr.toolmap.outing.PLUS_HOUR"
        const val ACTION_RETURN_TIME = "fr.toolmap.outing.RETURN_TIME"
    }
}
