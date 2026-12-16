package fr.toolmap.map

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Parcelable
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import fr.toolmap.MainActivity
import fr.toolmap.R
import fr.toolmap.core.geo.PointLinks
import fr.toolmap.core.geo.PointTarget
import fr.toolmap.core.problem.Problems
import fr.toolmap.ui.LocalAppSettings

/** An app that can open a position, offered as the default of « Ouvrir avec » in the settings (ADR-044). */
data class PointApp(
    val packageName: String,
    val label: String,
)

/** The apps that open a position: those that handle `geo:` links, and Waze when it is installed. */
fun pointApps(context: Context): List<PointApp> {
    val pm = context.packageManager
    val packages =
        pm
            .queryIntentActivities(pointIntent(null, 0.0, 0.0), PackageManager.MATCH_DEFAULT_ONLY)
            .mapTo(mutableSetOf<String>()) { it.activityInfo.packageName }
    if (pointIntent(PointLinks.WAZE_PACKAGE, 0.0, 0.0).resolveActivity(pm) != null) {
        packages += PointLinks.WAZE_PACKAGE
    }
    packages -= context.packageName
    return packages
        .map { PointApp(it, pm.getApplicationLabel(pm.getApplicationInfo(it, 0)).toString()) }
        .sortedBy { it.label.lowercase() }
}

/**
 * Hands the position to the default app [app] when it can open it. Otherwise the system asks which app to use, among the
 * apps that open `geo:` links and Waze when it is installed. [chooserTitle] and [noAppMessage] come from the composition.
 * [showMessage], when given, shows [noAppMessage] in the app instead of a `Toast`, which the system draws out of the red
 * of the red night (P41.16, `docs/specs/red-night-mode.md` § 3.4).
 * With [guide] (« Ouvrir avec » of a sheet, Waypoints 26 a), the apps that have a guidance link of their own (Waze,
 * Google Maps on foot) get it, in place of their `geo:` entry in the system's list.
 */
fun openPoint(
    context: Context,
    lat: Double,
    lon: Double,
    app: String?,
    chooserTitle: String,
    noAppMessage: String,
    showMessage: ((String) -> Unit)? = null,
    guide: Boolean = false,
) {
    val pm = context.packageManager
    val direct = app?.let { pointIntent(it, lat, lon, guide) }
    if (direct != null && direct.resolveActivity(pm) != null) {
        context.startActivity(direct)
        return
    }
    val generic = pointIntent(null, lat, lon)
    val own = if (guide) PointLinks.GUIDANCE_PACKAGES else setOf(PointLinks.WAZE_PACKAGE)
    val extra =
        own.sorted().mapNotNull { pkg ->
            pointIntent(pkg, lat, lon, guide).takeIf { it.resolveActivity(pm) != null }?.let { pkg to it }
        }
    val others =
        pm.queryIntentActivities(generic, PackageManager.MATCH_DEFAULT_ONLY).any {
            it.activityInfo.packageName != context.packageName
        }
    if (!others && extra.isEmpty()) {
        if (showMessage != null) {
            showMessage(noAppMessage)
        } else {
            Toast.makeText(context, noAppMessage, Toast.LENGTH_LONG).show()
        }
        return
    }
    val chooser = Intent.createChooser(generic, chooserTitle)
    // ToolMap opens `geo:` links itself since P41.10.4: it is not among the « other » apps.
    val excluded = mutableListOf(ComponentName(context, MainActivity::class.java))
    if (extra.isNotEmpty()) {
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, extra.map { it.second }.toTypedArray<Parcelable>())
        // An app offered with its own link is not offered a second time with the `geo:` one.
        if (guide) {
            excluded +=
                pm
                    .queryIntentActivities(generic, PackageManager.MATCH_DEFAULT_ONLY)
                    .filter { info -> extra.any { it.first == info.activityInfo.packageName } }
                    .map { ComponentName(it.activityInfo.packageName, it.activityInfo.name) }
        }
    }
    chooser.putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS, excluded.toTypedArray<Parcelable>())
    context.startActivity(chooser)
}

/**
 * Opens a position with « Ouvrir avec » of a sheet: the app of « Ouvrir les positions avec » (Waypoints 27 c), with
 * the guidance when it has a link for it (Waypoints 26 a); the system's list otherwise; the message of the centre point
 * when no app can (Waypoints 30 a).
 */
@Composable
fun rememberPointGuide(showMessage: ((String) -> Unit)? = null): (Double, Double) -> Unit {
    val context = LocalContext.current
    val app = LocalAppSettings.current.pointApp
    val title = stringResource(R.string.point_open_title)
    val none = stringResource(R.string.point_open_none)
    // During the red night, the message of the screen rather than a `Toast` (red night § 3.4), as at the centre point.
    val red = LocalAppSettings.current.maps.redNight
    val inApp = if (red) showMessage ?: LocalScreenMessage.current else null
    return remember(context, app, title, none, inApp) {
        { lat, lon -> openPoint(context, lat, lon, app, title, none, inApp, guide = true) }
    }
}

/**
 * The message at the bottom of the screen that shows a sheet with « Ouvrir avec » (its snackbar); `null` where there
 * is none. Read during the red night only, where a `Toast` would be drawn out of the red (red night § 3.4).
 */
val LocalScreenMessage = staticCompositionLocalOf<((String) -> Unit)?> { null }

/** The intent that opens the position in [app], or in the apps that open `geo:` links when [app] is null. */
private fun pointIntent(
    app: String?,
    lat: Double,
    lon: Double,
    guide: Boolean = false,
): Intent {
    val target: PointTarget = PointLinks.target(app, lat, lon, guide)
    return Intent(Intent.ACTION_VIEW, Uri.parse(target.uri)).apply { target.packageName?.let { setPackage(it) } }
}

/** « Ouvrir le lien » of a shortened map link (P41.10.5): the browser or the app of the link resolves it, online. */
fun openLink(
    context: Context,
    link: String,
) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: ActivityNotFoundException) {
        // No browser on the phone: nothing opens (never the link in the log: it is private).
        Problems.expected("intent.position.link", e)
    }
}
