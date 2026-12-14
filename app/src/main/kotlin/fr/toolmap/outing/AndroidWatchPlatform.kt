package fr.toolmap.outing

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.content.edit
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import fr.toolmap.MainActivity
import fr.toolmap.R
import fr.toolmap.core.eventlog.EventLog
import fr.toolmap.core.p2p.AlarmKind
import fr.toolmap.core.p2p.MeshNode
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.PeerFix
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.share.ShareEntryPoint
import fr.toolmap.share.ShareService

/**
 * The watcher's phone (P41.8.3, docs/specs/sortie.md § 4.4 and 4.7): the exact alarm (`setAlarmClock`, or
 * `setAndAllowWhileIdle` without « Alarmes et rappels »), the plain notification at the return time, and the
 * notifications on the channel « Veille des sorties ». What is remembered goes to a small preferences file.
 */
class AndroidWatchPlatform(
    private val context: Context,
    /** Whether Android lets the alarm take the whole screen; the tests give their answer. */
    private val fullScreenAllowed: (() -> Boolean)? = null,
) : WatchPlatform {
    private val alarms get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val notifications get() = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val prefs get() = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    override fun set(
        o: Outing,
        ringMs: Long,
    ): AlarmKind {
        val ring = broadcast(WatchActionReceiver.ACTION_ALARM, o.id)
        val returnMs = o.returnSec * MS_PER_S
        val back = broadcast(WatchActionReceiver.ACTION_RETURN_TIME, o.id)
        alarms.cancel(back)
        if (returnMs < ringMs) {
            catchExpected("outing.watch.return", SecurityException::class) {
                alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, returnMs, back)
            }
        }
        val exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()
        if (exact) {
            val set =
                catchExpected("outing.watch.alarm", SecurityException::class) {
                    alarms.setAlarmClock(AlarmManager.AlarmClockInfo(ringMs, openShare(o.id)), ring)
                    true
                }
            if (set.isSuccess) return AlarmKind.EXACT
        }
        catchExpected("outing.watch.alarm.approx", SecurityException::class) {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ringMs, ring)
        }
        EventLog.event("outing.watch.approximate", "outing" to MeshNode.hex(o.id))
        return AlarmKind.APPROXIMATE
    }

    override fun cancel(id: Long) {
        alarms.cancel(broadcast(WatchActionReceiver.ACTION_ALARM, id))
        alarms.cancel(broadcast(WatchActionReceiver.ACTION_RETURN_TIME, id))
        notifications.cancel(tag(id), RECEIVED_ID)
        notifications.cancel(tag(id), RETURN_ID)
        notifications.cancel(tag(id), RING_ID)
    }

    override fun received(
        o: Outing,
        walkerName: String,
        kind: AlarmKind,
    ) {
        val returnAt = clock(o.returnSec * MS_PER_S)
        val ringAt = clock(o.alarmDueSec * MS_PER_S)
        var text = context.getString(R.string.outing_watch_received_text, returnAt, ringAt)
        // Without « Alarmes et rappels » (Android 14 and later), the notification says it and opens the setting.
        val approximate = kind == AlarmKind.APPROXIMATE && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        if (approximate) text += " " + context.getString(R.string.outing_watch_received_approx)
        val open =
            if (approximate) {
                PendingIntent.getActivity(
                    context,
                    0,
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                        .setData(android.net.Uri.parse("package:" + context.packageName)),
                    PendingIntent.FLAG_IMMUTABLE,
                )
            } else {
                openShare(o.id)
            }
        notify(RECEIVED_ID, o.id, context.getString(R.string.outing_watch_received_title, walkerName), text, open)
    }

    override fun returnPassed(
        o: Outing,
        walkerName: String,
    ) {
        val title =
            context.getString(
                R.string.outing_watch_return_passed,
                walkerName,
                clock(o.returnSec * MS_PER_S),
                clock(o.alarmDueSec * MS_PER_S),
            )
        notify(RETURN_ID, o.id, title, null, openShare(o.id))
    }

    override fun ring(
        o: Outing,
        walkerName: String,
        lastFix: PeerFix?,
    ) {
        ensureAlarmChannel()
        val title = context.getString(R.string.outing_watch_ring_title, walkerName)
        var text = context.getString(R.string.outing_watch_ring_text, clock(o.returnSec * MS_PER_S), o.marginMin)
        if (lastFix != null) {
            text += " " + context.getString(R.string.outing_watch_ring_fix, clock(lastFix.timeSec * MS_PER_S))
        }
        val screen = alarmScreen(o.id)
        val builder =
            NotificationCompat
                .Builder(context, ALARM_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_map)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(screen)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .addAction(
                    0,
                    context.getString(R.string.outing_alarm_handle),
                    alarmScreen(o.id, handle = true),
                ).addAction(
                    0,
                    context.getString(R.string.outing_watch_finished),
                    broadcast(WatchActionReceiver.ACTION_FINISH, o.id),
                )
        // Full screen as an alarm clock when Android allows it (choice 10 A); else the sound repeats until touched.
        if (canUseFullScreen()) builder.setFullScreenIntent(screen, true)
        val notification = builder.build().apply { flags = flags or Notification.FLAG_INSISTENT }
        EventLog.event("outing.watch.ring", "fullScreen" to canUseFullScreen())
        catchExpected("outing.watch.ring", SecurityException::class) {
            notifications.notify(tag(o.id), RING_ID, notification)
        }
    }

    override fun stopRing(id: Long) {
        notifications.cancel(tag(id), RING_ID)
    }

    private fun canUseFullScreen(): Boolean =
        fullScreenAllowed?.invoke()
            ?: (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE || notifications.canUseFullScreenIntent())

    /**
     * « Veille des sorties » (alarme): the alarm's sound (`USAGE_ALARM`, it goes through the silent mode and, on most
     * phones, « Ne pas déranger »), whatever « Silencieux / Alerte » says, and the vibration.
     */
    private fun ensureAlarmChannel() {
        if (notifications.getNotificationChannel(ALARM_CHANNEL_ID) != null) return
        notifications.createNotificationChannel(
            NotificationChannel(
                ALARM_CHANNEL_ID,
                context.getString(R.string.outing_alarm_channel),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                    AudioAttributes
                        .Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                enableVibration(true)
                vibrationPattern = ALARM_VIBRATION
                setBypassDnd(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
        )
    }

    /** The screen of the alarm, or with [handle] « Que faire » at once (« Je m'en occupe » of the notification). */
    private fun alarmScreen(
        id: Long,
        handle: Boolean = false,
    ): PendingIntent =
        PendingIntent.getActivity(
            context,
            ("alarm$handle" + id).hashCode(),
            Intent(context, OutingAlarmActivity::class.java)
                .putExtra(WatchActionReceiver.EXTRA_OUTING, id)
                .putExtra(OutingAlarmActivity.EXTRA_HANDLE, handle)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    override fun read(): WatchMemory {
        val p = prefs
        return WatchMemory(
            told = p.getStringSet(KEY_TOLD, emptySet()).orEmpty().mapNotNull(::id).toSet(),
            declinedAtRev = pairs(p.getStringSet(KEY_DECLINED, emptySet()).orEmpty()),
            postponedToSec = pairs(p.getStringSet(KEY_POSTPONED, emptySet()).orEmpty()),
            groupRungSec = pairs(p.getStringSet(KEY_GROUP_RUNG, emptySet()).orEmpty()),
        )
    }

    override fun write(memory: WatchMemory) {
        prefs.edit {
            putStringSet(KEY_TOLD, memory.told.map(MeshNode::hex).toSet())
            putStringSet(KEY_DECLINED, memory.declinedAtRev.map { (k, v) -> "${MeshNode.hex(k)}=$v" }.toSet())
            putStringSet(KEY_POSTPONED, memory.postponedToSec.map { (k, v) -> "${MeshNode.hex(k)}=$v" }.toSet())
            putStringSet(KEY_GROUP_RUNG, memory.groupRungSec.map { (k, v) -> "${MeshNode.hex(k)}=$v" }.toSet())
        }
    }

    private fun id(hex: String): Long? = hex.toULongOrNull(HEX)?.toLong()

    private fun pairs(entries: Set<String>): Map<Long, Long> =
        entries
            .mapNotNull { e ->
                val k = id(e.substringBefore('='))
                val v = e.substringAfter('=', "").toLongOrNull()
                if (k != null && v != null) k to v else null
            }.toMap()

    private fun notify(
        id: Int,
        outing: Long,
        title: String,
        text: String?,
        open: PendingIntent,
    ) {
        ensureChannel()
        val builder =
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_map)
                .setContentTitle(title)
                .setContentIntent(open)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        if (text != null) builder.setContentText(text).setStyle(NotificationCompat.BigTextStyle().bigText(text))
        catchExpected("outing.watch.notify", SecurityException::class) {
            notifications.notify(tag(outing), id, builder.build())
        }
    }

    private fun ensureChannel() {
        if (notifications.getNotificationChannel(CHANNEL_ID) != null) return
        notifications.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.outing_watch_channel),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply { enableVibration(true) },
        )
    }

    private fun tag(id: Long) = "outing-" + MeshNode.hex(id)

    private fun openShare(id: Long): PendingIntent =
        PendingIntent.getActivity(
            context,
            ("open" + id).hashCode(),
            Intent(context, MainActivity::class.java)
                .setAction(ShareService.ACTION_OPEN)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )

    private fun broadcast(
        action: String,
        id: Long,
    ): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            (action + id).hashCode(),
            Intent(context, WatchActionReceiver::class.java)
                .setAction(action)
                .putExtra(WatchActionReceiver.EXTRA_OUTING, id),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    private companion object {
        const val MS_PER_S = 1_000L
        const val HEX = 16
        const val PREFS = "outing-watch"
        const val KEY_TOLD = "told"
        const val KEY_DECLINED = "declined"
        const val KEY_POSTPONED = "postponed"
        const val KEY_GROUP_RUNG = "group-rung"
        const val CHANNEL_ID = "outing-watch"

        // In the ids 41600 to 41699 of P41 « sortie » (see AndroidAlertNotifier).
        const val RECEIVED_ID = 41_610
        const val RETURN_ID = 41_611
        const val RING_ID = 41_612
        const val ALARM_CHANNEL_ID = "outing-alarm"
        val ALARM_VIBRATION = longArrayOf(0, 800, 400, 800, 400, 800)
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WatchEntryPoint {
    fun watchController(): WatchController
}

/**
 * The alarms of the outings watched here (P41.8.3), and the start of the phone, an update of ToolMap or a change of
 * time, after which Android has forgotten them: they are set again from the outings kept by the group.
 */
class WatchActionReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        // The process may have just started for this alarm: the group and its outings are read first.
        EntryPointAccessors.fromApplication(context, ShareEntryPoint::class.java).controller().load()
        val controller = EntryPointAccessors.fromApplication(context, WatchEntryPoint::class.java).watchController()
        val id = intent.getLongExtra(EXTRA_OUTING, 0L)
        EventLog.event("outing.watch.action", "action" to intent.action)
        when (intent.action) {
            ACTION_ALARM -> {
                controller.onAlarm(id)
            }

            ACTION_RETURN_TIME -> {
                controller.onReturnTime(id)
            }

            ACTION_HANDLE -> {
                controller.handle(id)
            }

            ACTION_FINISH -> {
                controller.finish(id)
            }

            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED,
            -> {
                controller.rearm()
            }
        }
    }

    companion object {
        const val ACTION_ALARM = "fr.toolmap.outing.WATCH_ALARM"
        const val ACTION_RETURN_TIME = "fr.toolmap.outing.WATCH_RETURN_TIME"
        const val ACTION_HANDLE = "fr.toolmap.outing.WATCH_HANDLE"
        const val ACTION_FINISH = "fr.toolmap.outing.WATCH_FINISH"
        const val EXTRA_OUTING = "outing"
    }
}
