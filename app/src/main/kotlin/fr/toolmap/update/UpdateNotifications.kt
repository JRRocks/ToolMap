package fr.toolmap.update

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.Formatter
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import fr.toolmap.MainActivity
import fr.toolmap.R

/**
 * The notifications of an update (P31 variant B; P41.18, docs/specs/app-update.md § 3.6): the progress of the download
 * while its dialog is closed, « ⏸️ En attente du réseau » after a cut, « 📦 ToolMap 0.4.293 est prête » (Android's
 * confirmation, or a held APK while ToolMap is not on screen), and, posted by the new version, « ✅ ToolMap est à jour ».
 */
object UpdateNotifications {
    private const val CHANNEL_ID = "app-update"
    private const val DONE_CHANNEL_ID = "app-updated"

    /** « prête »: default importance without sound, so that it shows in the status bar (answer 14 a, 2026-12-14). */
    private const val READY_CHANNEL_ID = "app-update-ready"
    private const val NOTIFICATION_ID = 0x7031

    /** The progress, also the notification of the foreground task: WorkManager removes it when the task ends. */
    const val PROGRESS_ID = 0x7032
    private const val DONE_ID = 0x7033
    private const val PERCENT = 100
    private const val LARGE_ICON_PX = 192

    /** Also called by each notification below: none depends on an earlier call having made the channel. */
    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.update_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    fun progressNotification(
        context: Context,
        version: String?,
        done: Long,
        total: Long,
    ): Notification {
        ensureChannel(context)
        val percent = if (total > 0) (done * PERCENT / total).toInt() else 0
        return NotificationCompat
            .Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(version?.let { context.getString(R.string.update_progress_title, it) })
            .setContentText(
                context.getString(
                    R.string.update_progress_bytes,
                    Formatter.formatShortFileSize(context, done),
                    Formatter.formatShortFileSize(context, total),
                ),
            ).setProgress(PERCENT, percent, total <= 0)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openApp(context))
            .build()
    }

    fun progress(
        context: Context,
        version: String,
        done: Long,
        total: Long,
    ) {
        // The download goes on again: it replaces « En attente du réseau ».
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        notify(context, PROGRESS_ID, progressNotification(context, version, done, total))
    }

    /**
     * « ⏸️ En attente du réseau · 21 Mo / 34 Mo », its paused bar and « Annuler » (aperçu 36). It replaces the progress, so
     * that Android does not group the two (seen on the emulator, 2026-12-14).
     */
    fun waiting(
        context: Context,
        done: Long,
        total: Long,
    ) {
        ensureChannel(context)
        cancelProgress(context)
        val percent = if (total > 0) (done * PERCENT / total).toInt() else 0
        notify(
            context,
            NOTIFICATION_ID,
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(context.getString(R.string.update_waiting_title))
                .setContentText(
                    context.getString(
                        R.string.update_progress_bytes,
                        Formatter.formatShortFileSize(context, done),
                        Formatter.formatShortFileSize(context, total),
                    ),
                ).setProgress(PERCENT, percent, total <= 0)
                .setOnlyAlertOnce(true)
                .setContentIntent(openApp(context))
                .addAction(0, context.getString(R.string.action_cancel), cancelUpdate(context))
                .build(),
        )
    }

    /** « 📦 ToolMap 0.4.293 est prête » (aperçu 23), with the mountain icon (answer 13 a, 2026-12-14). */
    fun ready(
        context: Context,
        version: String,
    ) {
        cancelProgress(context)
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(READY_CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    READY_CHANNEL_ID,
                    context.getString(R.string.update_ready_channel),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply { setSound(null, null) },
            )
        }
        notify(
            context,
            NOTIFICATION_ID,
            NotificationCompat
                .Builder(context, READY_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_toolmap)
                .setContentTitle(context.getString(R.string.update_ready_title, version))
                .setContentText(context.getString(R.string.update_ready_text))
                .setAutoCancel(true)
                .setContentIntent(openApp(context))
                .build(),
        )
    }

    /**
     * « ✅ ToolMap est à jour · Version 0.4.293 · touchez pour ouvrir », with « Ouvrir » (aperçu 24): its own channel,
     * high importance without sound, so that it shows a few seconds at the top of the screen, then stays.
     */
    fun done(
        context: Context,
        version: String,
    ) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(DONE_CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    DONE_CHANNEL_ID,
                    context.getString(R.string.update_done_channel),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply { setSound(null, null) },
            )
        }
        val open = openApp(context)
        notify(
            context,
            DONE_ID,
            NotificationCompat
                .Builder(context, DONE_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_toolmap)
                .setLargeIcon(
                    ContextCompat.getDrawable(context, R.mipmap.ic_launcher)?.toBitmap(LARGE_ICON_PX, LARGE_ICON_PX),
                )
                .setContentTitle(context.getString(R.string.update_done_title))
                .setContentText(context.getString(R.string.update_done_text, version))
                .setAutoCancel(true)
                .setContentIntent(open)
                .addAction(0, context.getString(R.string.update_done_open), open)
                .build(),
        )
    }

    fun cancel(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        cancelProgress(context)
    }

    fun cancelProgress(context: Context) = NotificationManagerCompat.from(context).cancel(PROGRESS_ID)

    private fun notify(
        context: Context,
        id: Int,
        notification: Notification,
    ) {
        val allowed =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        if (allowed) NotificationManagerCompat.from(context).notify(id, notification)
    }

    private fun openApp(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun cancelUpdate(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            NOTIFICATION_ID,
            Intent(context, UpdateInstallReceiver::class.java).setAction(UpdateInstallReceiver.ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
