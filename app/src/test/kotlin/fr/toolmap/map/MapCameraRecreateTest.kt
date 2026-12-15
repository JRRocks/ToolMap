package fr.toolmap.map

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.viewinterop.AndroidView
import fr.toolmap.core.state.CameraState
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.maplibre.android.MapLibre
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * The map of a screen made anew (another theme, another text size; essai du 2026-12-15): until its style is loaded,
 * 1 to 2 s, the boxes, the scale and the « Légende » pill read the camera it opens on, not the default view; the room of
 * an open tool panel asked meanwhile is kept for that camera, so that the map comes back where it was instead of
 * sliding there once ready. MapLibre's native methods are no-ops here: the style never loads.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, instrumentedPackages = ["org.maplibre.android"])
class MapCameraRecreateTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val kept = CameraState(lat = 45.92, lon = 6.87, zoom = 11.5, bearing = 30.0)

    @Before
    fun setUp() {
        MapLibre.getInstance(RuntimeEnvironment.getApplication())
    }

    @Test
    fun `before its map is ready the controller shows the camera it opens on`() {
        val controller = MapController(RuntimeEnvironment.getApplication(), initialCamera = kept)
        assertFalse(controller.isReady)
        assertEquals(kept, controller.liveCamera)
        // Without a camera given, the default view, as before.
        assertEquals(CameraState(), MapController(RuntimeEnvironment.getApplication()).liveCamera)
    }

    @Test
    fun `attaching a view shows the camera the map opens on until its style is loaded`() {
        val controller = MapController(RuntimeEnvironment.getApplication())
        rule.setContent {
            val mapView = rememberMapViewWithLifecycle()
            AndroidView(factory = { mapView.also { controller.attach(it, kept) } })
        }
        rule.waitForIdle()
        assertFalse(controller.isReady)
        assertEquals(kept, controller.liveCamera)
    }

    @Test
    fun `the room of a tool panel asked before the map is ready is kept for it`() {
        val controller = MapController(RuntimeEnvironment.getApplication(), initialCamera = kept)
        controller.setCentreInsets(top = 240, bottom = 520)
        assertEquals(240 to 520, controller.centreInsets)
        controller.setCentreInsets(top = 0, bottom = 0)
        assertEquals(0 to 0, controller.centreInsets)
    }
}
