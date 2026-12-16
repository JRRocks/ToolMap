package fr.toolmap.map

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Parcelable
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import fr.toolmap.R
import fr.toolmap.core.geo.PointLinks
import fr.toolmap.core.geo.PointTarget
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
    if (generic.resolveActivity(pm) == null && extra.isEmpty()) {
        Toast.makeText(context, noAppMessage, Toast.LENGTH_LONG).show()
        return
    }
    val chooser = Intent.createChooser(generic, chooserTitle)
    if (extra.isNotEmpty()) {
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, extra.map { it.second }.toTypedArray<Parcelable>())
        // An app offered with its own link is not offered a second time with the `geo:` one.
        val replaced =
            pm
                .queryIntentActivities(generic, PackageManager.MATCH_DEFAULT_ONLY)
                .filter { info -> extra.any { it.first == info.activityInfo.packageName } }
                .map { ComponentName(it.activityInfo.packageName, it.activityInfo.name) }
        if (guide && replaced.isNotEmpty()) {
            chooser.putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS, replaced.toTypedArray<Parcelable>())
        }
    }
    context.startActivity(chooser)
}

/**
 * Opens a position with « Ouvrir avec » of a sheet: the app of « Ouvrir les positions avec » (Waypoints 27 c), with
 * the guidance when it has a link for it (Waypoints 26 a); the system's list otherwise; the message of the centre point
 * when no app can (Waypoints 30 a).
 */
@Composable
fun rememberPointGuide(): (Double, Double) -> Unit {
    val context = LocalContext.current
    val app = LocalAppSettings.current.pointApp
    val title = stringResource(R.string.point_open_title)
    val none = stringResource(R.string.point_open_none)
    return remember(context, app, title, none) {
        { lat, lon -> openPoint(context, lat, lon, app, title, none, guide = true) }
    }
}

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
