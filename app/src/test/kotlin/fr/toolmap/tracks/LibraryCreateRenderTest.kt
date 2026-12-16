package fr.toolmap.tracks

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import fr.toolmap.core.track.Waypoint
import fr.toolmap.testing.RenderTheme
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalFormats
import fr.toolmap.waypoints.WaypointDialog
import fr.toolmap.waypoints.WaypointOrigin
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * PNG renders of the creation from the library (P41.15.1, `docs/specs/library-create-purge.md` § 1), to compare with
 * `docs/previews/p41-waypoints/img/09-bibliotheque-A*.png`, `09-bibliotheque-dossier*.png` and `10-waypoint-liste*.png`.
 * Skipped unless the folder is given:
 * `./gradlew :app:testDebugUnitTest --tests '*LibraryCreateRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w411dp-h914dp-xxhdpi")
class LibraryCreateRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private val fixture = TracksFixture()

    @After
    fun tearDown() = fixture.close()

    private fun showLibrary(more: Int = 0) {
        fixture.fill()
        runBlocking {
            repeat(more) {
                fixture.repository.createWaypoint(Waypoint(45.45 + it * 0.001, 5.98, name = "Repère ${it + 1}"))
            }
        }
        fixture.await(rule::waitForIdle) {
            fixture.vm.library.value?.let { it.tracks.size == 3 && it.waypoints.size == 5 + more } == true
        }
        fixture.vm.library.value
            ?.folders
            ?.firstOrNull()
            ?.let { fixture.vm.expandFolder(it.id) }
        rule.setContent {
            Themed {
                TracksScreen(vm = fixture.vm, onBack = {}, onImport = {}, onOpenDetail = {}, onShowOnMap = {})
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun button() {
        val out = folder()
        showLibrary(more = 8)
        save(out, "library-new")
        // The list goes down: the button folds into (+).
        rule.onRoot().performTouchInput { swipeUp() }
        rule.waitForIdle()
        save(out, "library-new-folded")
    }

    /** Folded into (+), the button is still read « Nouveau » (run 19 of the trial of 0.4.1212: TalkBack read nothing). */
    @Test
    fun `the folded button is read Nouveau`() {
        showLibrary(more = 8)
        rule.onAllNodesWithContentDescription("Nouveau", useUnmergedTree = true).assertCountEquals(0)
        rule.onRoot().performTouchInput { swipeUp() }
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Nouveau", useUnmergedTree = true).assertExists()
    }

    @Test
    fun createSheet() {
        val out = folder()
        showLibrary()
        rule.onNodeWithText("Nouveau", useUnmergedTree = true).performClick()
        rule.waitForIdle()
        save(out, "library-create")
    }

    @Test
    fun createInFolder() {
        val out = folder()
        showLibrary()
        rule.onAllNodesWithContentDescription("Menu")[0].performClick()
        rule.waitForIdle()
        save(out, "library-folder-menu")
        rule.onNodeWithText("Créer dans ce dossier…").performClick()
        rule.waitForIdle()
        save(out, "library-create-folder")
    }

    // A text field in a dialog never lets Robolectric go idle on a screen wider than 320 dp (TracksRenderTest): the
    // dialog is drawn on a 320 dp screen.
    @Test
    @Config(qualifiers = "fr-rFR-w320dp-h700dp-xxhdpi")
    fun waypointAtPosition() = renderDialog("library-waypoint-position", position = true)

    @Test
    @Config(qualifiers = "fr-rFR-w320dp-h700dp-xxhdpi")
    fun waypointAtCenter() = renderDialog("library-waypoint-center", position = true, swap = true)

    @Test
    @Config(qualifiers = "fr-rFR-w320dp-h700dp-xxhdpi")
    fun waypointWithoutPosition() = renderDialog("library-waypoint-no-position", position = false)

    private fun renderDialog(
        name: String,
        position: Boolean,
        swap: Boolean = false,
    ) {
        val out = folder()
        val origin =
            WaypointOrigin(
                position = if (position) 45.9237 to 6.8694 else null,
                accuracyMeters = if (position) 5.0 else null,
                center = 45.87754 to 6.88596,
            )
        rule.mainClock.autoAdvance = false
        rule.setContent {
            Themed {
                Box(Modifier.fillMaxSize().background(Color(0xFFF1F4F5)))
                WaypointDialog(
                    initial = null,
                    start = origin.start,
                    defaultName = "Waypoint 1",
                    center = { origin.center },
                    terrainElevation = { lat, _ -> if (lat > 45.9) 1035.0 else 3760.0 },
                    onSave = {},
                    onSaveAndGo = {},
                    onDismiss = {},
                    photos = emptyList(),
                    origin = origin,
                )
            }
        }
        rule.mainClock.advanceTimeBy(SETTLE_MS)
        if (swap) {
            // The chip touched: the centre of the map instead of the position, and its altitude.
            rule.onNodeWithText("Votre position · ±\u00A05\u00A0m", useUnmergedTree = true).performClick()
            rule.mainClock.advanceTimeBy(SETTLE_MS)
        }
        save(out, name)
    }

    private fun folder(): File {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        return File(folder).apply { mkdirs() }
    }

    private fun save(
        out: File,
        name: String,
    ) {
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        const val SETTLE_MS = 1_000L
    }
}

@Composable
private fun Themed(content: @Composable () -> Unit) {
    RenderTheme(night = false) {
        CompositionLocalProvider(LocalFormats provides Formats(), content = content)
    }
}
