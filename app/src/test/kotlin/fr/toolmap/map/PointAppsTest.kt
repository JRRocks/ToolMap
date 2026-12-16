package fr.toolmap.map

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.test.core.app.ApplicationProvider
import fr.toolmap.core.geo.PointLinks
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * « Ouvrir avec » of a sheet (Waypoints 25 d to 30 a): the app retained in the settings gets the guidance when it has a
 * link for it, the system's list offers the guidance in place of the position, and the message of the centre point
 * comes when no app can open a position. « Ouvrir avec » of the centre keeps the position (Waypoints 31 a).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class PointAppsTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val pm = shadowOf(context.packageManager)
    private val geo = PointLinks.geo(LAT, LON)
    private val navigation = "google.navigation:q=45.878610,6.887500&mode=w"

    private fun installs(
        pkg: String,
        vararg uris: String,
    ) {
        for (uri in uris) {
            val info =
                ResolveInfo().apply {
                    isDefault = true
                    activityInfo =
                        ActivityInfo().apply {
                            packageName = pkg
                            name = "$pkg.Main"
                            applicationInfo = ApplicationInfo().apply { packageName = pkg }
                        }
                }
            pm.addResolveInfoForIntent(view(uri, null), info)
            pm.addResolveInfoForIntent(view(uri, pkg), info)
        }
    }

    private fun view(
        uri: String,
        pkg: String?,
    ) = Intent(Intent.ACTION_VIEW, Uri.parse(uri)).apply { pkg?.let { setPackage(it) } }

    private fun open(
        app: String?,
        guide: Boolean,
    ): Intent? {
        // From the screen, as in the app: an activity, not the application.
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        openPoint(activity, LAT, LON, app, "Ouvrir le point avec", NO_APP, guide = guide)
        return shadowOf(activity).nextStartedActivity
    }

    @Test
    fun `the retained Google Maps gets the guidance on foot`() {
        installs(PointLinks.GOOGLE_MAPS_PACKAGE, geo, navigation)
        val started = assertNotNull(open(PointLinks.GOOGLE_MAPS_PACKAGE, guide = true))
        assertEquals(navigation, started.dataString)
        assertEquals(PointLinks.GOOGLE_MAPS_PACKAGE, started.`package`)
    }

    @Test
    fun `the centre keeps sending the position to the retained Google Maps`() {
        installs(PointLinks.GOOGLE_MAPS_PACKAGE, geo, navigation)
        val started = assertNotNull(open(PointLinks.GOOGLE_MAPS_PACKAGE, guide = false))
        assertEquals(geo, started.dataString)
    }

    @Test
    fun `the system's list offers Google Maps with its guidance, not a second time with the position`() {
        installs(PointLinks.GOOGLE_MAPS_PACKAGE, geo, navigation)
        installs("org.osmand", geo)
        val chooser = assertNotNull(open(null, guide = true))
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        @Suppress("DEPRECATION")
        val initial = chooser.getParcelableArrayExtra(Intent.EXTRA_INITIAL_INTENTS)!!.map { it as Intent }
        assertEquals(listOf(navigation), initial.map { it.dataString })
        @Suppress("DEPRECATION")
        val excluded = chooser.getParcelableArrayExtra(Intent.EXTRA_EXCLUDE_COMPONENTS)!!.map { it as ComponentName }
        // ToolMap itself first: it opens `geo:` links since P41.10.4 and is never among the other apps (test version).
        assertEquals(listOf("fr.toolmap", PointLinks.GOOGLE_MAPS_PACKAGE), excluded.map { it.packageName })
        @Suppress("DEPRECATION")
        val target = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
        assertEquals(geo, target.dataString)
    }

    @Test
    fun `without any app the message of the centre point comes`() {
        assertNull(open(null, guide = true))
        assertEquals(NO_APP, ShadowToast.getTextOfLatestToast())
        assertTrue(ShadowToast.shownToastCount() == 1)
    }

    private companion object {
        const val LAT = 45.87861
        const val LON = 6.8875
        const val NO_APP = "Aucune application ne sait ouvrir une position sur ce téléphone."
    }
}
