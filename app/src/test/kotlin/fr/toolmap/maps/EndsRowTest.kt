package fr.toolmap.maps

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import fr.toolmap.core.layers.ElevationBar
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.core.layers.RangeLogic
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.test.assertTrue

/**
 * The marks under the altitude bar (answer « Pente 32 », b, 2026-12-15): « 0 m », « centre 1854 m » and « 4800 m et + »
 * on one line while they fit; else the centre on a second line, under the brown mark of the bar, the ends whole on the
 * first. With `-Ptoolmap.renders=<folder>`, the renders set beside the aperçus `rendus/64-reperes-*`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class EndsRowTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    @Config(qualifiers = "w411dp-h914dp-xxhdpi")
    fun `at 411 dp and the normal text the three marks are on one line`() {
        val marks = show(1f, 12, "64-code-411-10")
        assertTrue(abs(marks.centre.top - marks.start.top) < 1f, "centre ${marks.centre}, start ${marks.start}")
    }

    @Test
    @Config(qualifiers = "w411dp-h914dp-xxhdpi")
    fun `with the text at 1,3 the centre goes under the brown mark, the ends stay whole on their line`() {
        val marks = show(1.3f, 12, "64-code-411-13")
        assertUnderTheMark(marks, panelLeft = 12f, panelWidth = 411f - 24f)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun `on a narrow screen the centre goes under the brown mark`() {
        val marks = show(1f, 0, "64-code-360-10")
        assertUnderTheMark(marks, panelLeft = 0f, panelWidth = 360f)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun `at twice the text the ends stay whole and apart, the centre under the mark`() {
        val marks = show(2f, 0, "64-code-360-20")
        assertTrue(marks.start.right + 5f <= marks.end.left, "start ${marks.start}, end ${marks.end}")
        assertTrue(marks.centre.top >= marks.start.bottom - 1f, "centre ${marks.centre}")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun `on a narrow screen with the text at 1,3 the centre goes under the brown mark`() {
        val marks = show(1.3f, 0, "64-code-360-13")
        assertUnderTheMark(marks, panelLeft = 0f, panelWidth = 360f)
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-xxhdpi")
    fun `at 320 dp with the text at 1,3 the centre goes under the brown mark`() {
        val marks = show(1.3f, 0, "64-code-320-13")
        assertUnderTheMark(marks, panelLeft = 0f, panelWidth = 320f)
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-xxhdpi")
    fun `at 320 dp and twice the text the ends stay whole and apart`() {
        val marks = show(2f, 0, "64-code-320-20")
        assertTrue(marks.start.right + 5f <= marks.end.left, "start ${marks.start}, end ${marks.end}")
        assertTrue(marks.end.right <= 320f, "end ${marks.end}")
        assertTrue(marks.centre.top >= marks.start.bottom - 1f, "centre ${marks.centre}")
    }

    private class Marks(
        val start: Rect,
        val centre: Rect,
        val end: Rect,
    )

    /** The centre on its own line, its middle on the brown mark (16 dp + label + 4 + 18 dp to 4 + 48 + 18 dp). */
    private fun assertUnderTheMark(
        marks: Marks,
        panelLeft: Float,
        panelWidth: Float,
    ) {
        assertTrue(marks.centre.top >= marks.start.bottom - 1f, "centre ${marks.centre}, start ${marks.start}")
        assertTrue(abs(marks.start.top - marks.end.top) < 1f, "start ${marks.start}, end ${marks.end}")
        val trackStart = panelLeft + 116f + 38f
        val trackEnd = panelLeft + panelWidth - 70f
        val mark = trackStart + (trackEnd - trackStart) * (ElevationBar.positionOf(ELEVATION) / ElevationBar.STEPS)
        val middle = (marks.centre.left + marks.centre.right) / 2
        assertTrue(abs(middle - mark) < 2f, "centre middle $middle, mark $mark")
    }

    private fun show(
        fontScale: Float,
        margin: Int,
        name: String,
    ): Marks {
        RuntimeEnvironment.setFontScale(fontScale)
        val layer = LayerStack().add("osm").layers.single()
        rule.setContent {
            ToolMapTheme {
                Box(Modifier.fillMaxSize().background(Color(0xFFE4EBCF))) {
                    Box(Modifier.align(Alignment.TopCenter).padding(horizontal = margin.dp, vertical = 8.dp)) {
                        DisplayConditionsPanel(
                            layer = layer,
                            name = "OpenStreetMap",
                            currentZoom = 14.0,
                            centerElevation = ELEVATION,
                            centerTerrain = null,
                            onZoomRange = { _, _ -> },
                            onElevationRange = { _, _, _: RangeLogic -> },
                            onSlopeRange = { _, _ -> },
                            onAspects = {},
                            onClose = {},
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        val density = RuntimeEnvironment.getApplication().resources.displayMetrics.density

        fun bounds(text: String): Rect {
            val r = rule.onAllNodesWithText(text, useUnmergedTree = true)[0].fetchSemanticsNode().boundsInRoot
            return Rect(r.left / density, r.top / density, r.right / density, r.bottom / density)
        }
        save(name, density)
        return Marks(bounds("0 m"), bounds("centre 1854 m"), bounds("4800 m et +"))
    }

    /** The altitude section, from « Altitude » to « Ajouter une condition », as in `rendus/64-reperes-*`. */
    private fun save(
        name: String,
        density: Float,
    ) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        val top = rule.onAllNodesWithText("Altitude", useUnmergedTree = true)[0].fetchSemanticsNode().boundsInRoot.top
        val bottom =
            rule
                .onAllNodesWithText("Ajouter une condition", useUnmergedTree = true)[0]
                .fetchSemanticsNode()
                .boundsInRoot.top
        val full = rule.onRoot().captureToImage().asAndroidBitmap()
        val y0 = (top - 14 * density).toInt().coerceAtLeast(0)
        val y1 = (bottom - 10 * density).toInt().coerceAtMost(full.height)
        val crop = Bitmap.createBitmap(full, 0, y0, full.width, y1 - y0)
        val out = File(folder, "pente-32-36").apply { mkdirs() }
        FileOutputStream(File(out, "$name.png")).use { crop.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        const val ELEVATION = 1854.0
    }
}
