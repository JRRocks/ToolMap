package fr.toolmap.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import fr.toolmap.BuildConfig
import fr.toolmap.core.eventlog.EventLog

/**
 * Received by the **new** version once Android replaced ToolMap (P41.18.5, docs/specs/app-update.md § 3.4): when it is
 * the version ToolMap noted before handing it to Android, less than a day ago, « ✅ ToolMap est à jour · Ouvrir ». An
 * install by hand (link, adb) has no note: no notification (the banner of the map says it at the next start).
 */
class AppUpdatedReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val prefs = context.getSharedPreferences(UpdateController.PREFS, Context.MODE_PRIVATE)
        val version = prefs.getString(UpdateController.KEY_STARTED_VERSION, null)
        val at = prefs.getLong(UpdateController.KEY_STARTED_AT, 0)
        prefs.edit {
            remove(UpdateController.KEY_STARTED_VERSION)
            remove(UpdateController.KEY_STARTED_AT)
        }
        val post = AfterUpdate.notifies(version, at, BuildConfig.VERSION_NAME, System.currentTimeMillis())
        EventLog.event("update.replaced", "version" to BuildConfig.VERSION_NAME, "noted" to version, "notify" to post)
        if (post) UpdateNotifications.done(context, BuildConfig.VERSION_NAME)
    }
}

/** The rule of the notification after an update (§ 3.4), testable on the JVM. */
object AfterUpdate {
    const val MAX_AGE_MS = 24L * 3600 * 1000

    /** The version noted before the installation is the one installed, and the note is less than a day old. */
    fun notifies(
        noted: String?,
        notedAtMs: Long,
        installed: String,
        nowMs: Long,
    ): Boolean = noted != null && noted == installed && nowMs - notedAtMs in 0 until MAX_AGE_MS
}
