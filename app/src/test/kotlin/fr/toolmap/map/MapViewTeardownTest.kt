package fr.toolmap.map

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.viewinterop.AndroidView
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The map view of a recreated screen (another theme, another text size; essai du 2026-12-15): its controller lets go of
 * it once, while it still works, before it is destroyed, so that nothing keeps calling a destroyed map (MapLibre logged
 * « after the MapView was destroyed » many times a second). MapLibre's native methods are no-ops here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, instrumentedPackages = ["org.maplibre.android"])
class MapViewTeardownTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setUp() {
        MapLibre.getInstance(RuntimeEnvironment.getApplication())
    }

    @Test
    fun `the map is let go of once, before its view is destroyed`() {
        var view: MapView? = null
        val calls = ArrayList<Boolean>()
        rule.setContent {
            val mapView = rememberMapViewWithLifecycle(beforeDestroy = { calls += view!!.isDestroyed })
            view = mapView
            AndroidView(factory = { mapView })
        }
        rule.waitForIdle()
        val first = assertNotNull(view)
        assertTrue(calls.isEmpty())

        rule.activityRule.scenario.recreate()
        rule.waitForIdle()

        assertEquals(listOf(false), calls, "once, while the view still worked")
        assertTrue(first.isDestroyed)
    }

    @Test
    fun `a controller let go of reaches no map`() {
        val controller = MapController(RuntimeEnvironment.getApplication())
        controller.detach()
        assertFalse(controller.isReady)
        assertNull(controller.lastFix())
        assertNull(controller.visibleArea())
    }
}
