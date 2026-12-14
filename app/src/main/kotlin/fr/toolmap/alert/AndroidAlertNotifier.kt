package fr.toolmap.alert

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import fr.toolmap.MainActivity
import fr.toolmap.R
import fr.toolmap.core.alert.AlertEvent
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.problem.catchReported
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.ui.Formats

/**
 * Notification, vibration and sound of an alert, each as the settings say. The channel itself is silent and does not
 * vibrate: the sound and the vibration are played here, so that switching them off in ToolMap's settings really does.
 */
class AndroidAlertNotifier(
    private val context: Context,
    private val settings: SettingsStore,
) : AlertNotifier {
    override fun raise(event: AlertEvent) {
        val alerts = settings.settings.value.alerts
        val text = AlertTexts.of(context.resources, Formats(settings.settings.value), event)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(manager)
        val open =
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE,
            )
        val builder =
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_map)
                .setContentTitle(text.title)
                .setContentText(text.body)
                .setContentIntent(open)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
        if (event == AlertEvent.BackOnTrack) builder.setTimeoutAfter(BACK_ON_TRACK_TIMEOUT_MILLIS)
        manager.notify(notificationId(event), builder.build())
        if (alerts.vibrate) vibrate(patternFor(event))
        if (alerts.sound && event != AlertEvent.BackOnTrack) sound()
    }

    /**
     * A notification of the turnaround time (P41.6.6, docs/specs/sortie.md § 2.5): the channel of the alerts, the
     * vibration and the sound of Réglages ▸ Alertes; each new state replaces the last one.
     */
    fun raiseTurnaround(
        title: String,
        body: String,
        actions: List<NotificationCompat.Action>,
        /** The same state, its time computed again: the text changes without the vibration and the sound. */
        quiet: Boolean = false,
    ) = raiseOn(TURNAROUND_ID, title, body, actions, quiet)

    /** The notification of the turnaround time is still on the screen (not swiped away). */
    fun turnaroundShown(): Boolean {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return manager.activeNotifications.any { it.id == TURNAROUND_ID }
    }

    /** A question of the walker's outing (P41.8.2): « Il est 17:00 : la sortie est-elle terminée ? ». */
    fun raiseOuting(
        title: String,
        body: String,
        actions: List<NotificationCompat.Action>,
    ) = raiseOn(OUTING_ID, title, body, actions)

    fun clearOuting() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(OUTING_ID)
    }

    private fun raiseOn(
        id: Int,
        title: String,
        body: String,
        actions: List<NotificationCompat.Action>,
        quiet: Boolean = false,
    ) {
        val alerts = settings.settings.value.alerts
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(manager)
        val open =
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE,
            )
        val builder =
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_map)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(open)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSilent(quiet)
        actions.forEach(builder::addAction)
        manager.notify(id, builder.build())
        if (quiet) return
        if (alerts.vibrate) vibrate(TURNAROUND_PATTERN)
        if (alerts.sound) sound()
    }

    /** The turnaround of an outing is over (« Aller vers » stopped): its notification goes. */
    fun clearTurnaround() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(TURNAROUND_ID)
    }

    private fun ensureChannel(manager: NotificationManager) {
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.alert_channel),
                NotificationManager.IMPORTANCE_HIGH,
            )
                .apply {
                    setSound(null, null)
                    enableVibration(false)
                },
        )
    }

    private fun vibrate(pattern: LongArray) {
        val vibrator =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ContextCompat.getSystemService(context, VibratorManager::class.java)?.defaultVibrator
            } else {
                ContextCompat.getSystemService(context, Vibrator::class.java)
            }
        if (vibrator?.hasVibrator() == true) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, NO_REPEAT))
        }
    }

    /** A sound the app may not read (a file on the phone's storage) is a refusal of the system; else a bug. */
    private fun sound() {
        catchExpected("alert.sound", SecurityException::class) {
            RingtoneManager.getRingtone(
                context,
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
            )?.play()
        }
    }

    private fun patternFor(event: AlertEvent): LongArray =
        when (event) {
            is AlertEvent.Proximity -> longArrayOf(0, 300, 150, 300)
            is AlertEvent.OffTrack -> longArrayOf(0, 600, 200, 600, 200, 600)
            AlertEvent.BackOnTrack -> longArrayOf(0, 150)
            AlertEvent.Arrived -> longArrayOf(0, 200, 100, 200, 100, 600)
        }

    private fun notificationId(event: AlertEvent): Int =
        when (event) {
            is AlertEvent.Proximity -> {
                PROXIMITY_BASE +
                    (event.place.id xor (event.place.id ushr 32)).toInt().and(ID_MASK)
            }

            // The same notification, so that "back on the line" replaces the warning.
            is AlertEvent.OffTrack, AlertEvent.BackOnTrack -> {
                OFF_TRACK_ID
            }

            AlertEvent.Arrived -> {
                ARRIVED_ID
            }
        }

    private companion object {
        const val CHANNEL_ID = "alerts"
        const val OFF_TRACK_ID = 4300
        const val ARRIVED_ID = 4301

        // P41 « sortie » keeps the ids 41600 to 41699, used by no other feature (master session, 2026-12-14).
        const val TURNAROUND_ID = 41_601
        const val OUTING_ID = 41_602
        val TURNAROUND_PATTERN = longArrayOf(0, 400, 150, 400, 150, 400)
        const val PROXIMITY_BASE = 4400
        const val ID_MASK = 0xFF
        const val NO_REPEAT = -1
        const val BACK_ON_TRACK_TIMEOUT_MILLIS = 15_000L
    }
}

/**
 * Starts and stops [AlertService]. A refusal (the app is not in the foreground) is not fatal: the alerts then only
 * work while the app is on screen.
 */
class AndroidAlertServiceControl(
    private val context: Context,
) : AlertServiceControl {
    override fun start() {
        // ForegroundServiceStartNotAllowedException (Android 12+) is an IllegalStateException.
        catchExpected("alert.service.start", IllegalStateException::class, SecurityException::class) {
            AlertService.start(context)
        }
    }

    override fun stop() {
        // Stopping the app's own service is not refused: a failure is a bug.
        catchReported("alert.service.stop") { context.stopService(Intent(context, AlertService::class.java)) }
    }
}
