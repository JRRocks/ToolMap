package fr.toolmap.map

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import fr.toolmap.core.geo.ZoomMapping
import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.track.PhotoSource
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.data.photos.AndroidPhotoMedia
import fr.toolmap.data.tracks.TrackDatabase
import fr.toolmap.data.tracks.TrackRepository
import fr.toolmap.data.tracks.WaypointEntity
import fr.toolmap.photos.PhotosViewModel
import fr.toolmap.testing.stopTurningLooper
import fr.toolmap.ui.theme.ToolMapTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.maplibre.android.maps.Style
import org.maplibre.android.style.sources.GeoJsonSource
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.lang.reflect.Proxy
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * « Direction de la photo » open while the screen is recreated (another theme, another text size; essai du 2026-12-14:
 * three `map.overlay.photos` problems). The map view goes first and MapLibre clears its style; then the panel's
 * effects end and ask the map to drop the cone: nothing may be called on the cleared style.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class PhotoDirectionRecreateTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val app = RuntimeEnvironment.getApplication()
    private lateinit var db: TrackDatabase
    private lateinit var photos: PhotosViewModel
    private val taken = ArrayList<Problem>()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        db = TrackDatabase.inMemory(app)
        photos = PhotosViewModel(app, TrackRepository(db), AndroidPhotoMedia(app))
        Problems.sink = Problems.Sink { taken += it }
    }

    @After
    fun tearDown() {
        Problems.sink = Problems.stderr
        photos.stopTurningLooper()
        Dispatchers.resetMain()
        db.close()
    }

    @Test
    fun `recreating the screen with the panel open reports no problem`() {
        val style = loadedStyle()
        val controller = MapController(app)
        controller.useStyle(style)
        val waypoint = WaypointEntity(id = 7, name = "Aiguille du Midi", lat = 45.87861, lon = 6.88750, createdAt = 0)
        val photo =
            WaypointPhoto(
                id = 1,
                waypointId = 7,
                order = 0,
                widthPx = 4000,
                heightPx = 3000,
                bearingDeg = 240.0,
                source = PhotoSource.PHONE_CAMERA,
            )
        rule.setContent {
            ToolMapTheme {
                PhotoDirectionTool(photo, listOf(waypoint), controller, ZoomMapping.STANDARD, photos)
            }
        }
        rule.waitForIdle()
        assertEquals(emptyList(), taken.map { it.where }, "panel open")

        // The map view is destroyed first: MapLibre clears its style, which then refuses every call.
        clear(style)
        assertFailsWith<IllegalStateException> { style.getSourceAs<GeoJsonSource>("tm-photo-tool") }
        rule.activityRule.scenario.recreate()
        rule.waitForIdle()

        assertTrue(taken.none { !it.expected }, "problems: ${taken.map { it.where }}")
    }

    /** A style as MapLibre hands it once loaded, on a map whose native side answers nothing (no `libmaplibre.so`). */
    private fun loadedStyle(): Style {
        val nativeMapClass = Class.forName("org.maplibre.android.maps.NativeMap")
        val nativeMap =
            Proxy.newProxyInstance(nativeMapClass.classLoader, arrayOf(nativeMapClass)) { _, method, _ ->
                when (method.returnType) {
                    java.lang.Boolean.TYPE -> false
                    Integer.TYPE -> 0
                    java.lang.Long.TYPE -> 0L
                    java.lang.Float.TYPE -> 0f
                    java.lang.Double.TYPE -> 0.0
                    else -> null
                }
            }
        val constructor = Style::class.java.getDeclaredConstructor(Style.Builder::class.java, nativeMapClass)
        constructor.isAccessible = true
        val style = constructor.newInstance(Style.Builder(), nativeMap)
        Style::class.java.getDeclaredMethod("onDidFinishLoadingStyle").apply { isAccessible = true }.invoke(style)
        assertTrue(style.isFullyLoaded)
        return style
    }

    private fun clear(style: Style) {
        Style::class.java.getDeclaredMethod("clear").apply { isAccessible = true }.invoke(style)
    }
}
