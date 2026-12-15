package fr.toolmap.map

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * « La carte suit » when the text is larger (question 7 of the test version, answer a, the recommended C, 2026-12-15):
 * one row whose segments keep 4 dp of inner margins while the four names fit whole on it, as on a phone of 411 dp at
 * the text size of 1,3; two rows of two beyond, the names whole up to the largest size of Android. Native graphics:
 * Robolectric measures no text without them.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class FollowChoicesLayoutTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `at the usual text size the four ways are whole on one row`() {
        show(1f)
        assertOneRow()
        NAMES.forEach { assertFalse(cut(it), "$it is cut") }
    }

    @Test
    fun `at the text size of 1,3 the four ways are still whole on one row`() {
        show(1.3f)
        assertOneRow()
        NAMES.forEach { assertFalse(cut(it), "$it is cut") }
    }

    @Test
    fun `at the largest text size the four ways go on two rows of two, whole`() {
        show(2f)
        val libre = bounds("Libre")
        val suivi = bounds("Suivi")
        val boussole = bounds("Boussole")
        val explorer = bounds("Explorer")
        assertTrue(abs(libre.top - suivi.top) < 1f, "Libre and Suivi share the first row")
        assertTrue(abs(boussole.top - explorer.top) < 1f, "Boussole and Explorer share the second row")
        assertTrue(boussole.top > libre.bottom, "Boussole is under Libre")
        NAMES.forEach { assertFalse(cut(it), "$it is cut") }
    }

    private fun assertOneRow() {
        val tops = NAMES.map { bounds(it).top }
        assertTrue(tops.max() - tops.min() < 1f, "the four ways share one row: $tops")
    }

    private fun bounds(text: String) =
        rule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /**
     * The name is drawn cut: « Bouss… », or clipped by its segment. Not `hasVisualOverflow`: a name that ends with « … »
     * may not say so there, and one that fits may (the paragraph takes the whole width of the segment).
     */
    private fun cut(text: String): Boolean {
        val layouts = mutableListOf<TextLayoutResult>()
        rule.onNodeWithText(text, useUnmergedTree = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) {
            it(layouts)
        }
        val layout = layouts.single()
        return layout.isLineEllipsized(layout.lineCount - 1) ||
            layout.multiParagraph.intrinsics.maxIntrinsicWidth > layout.size.width + 1f
    }

    private fun show(fontScale: Float) {
        rule.setContent {
            val screen = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(screen.density, fontScale)) {
                ToolMapTheme {
                    // The panel stands 12 dp from each side of the screen, as above the bar.
                    Box(Modifier.padding(12.dp)) {
                        PositionMenuPanel(
                            state =
                                PositionMenuState(
                                    realTime = true,
                                    follow = FollowChoice.COMPASS,
                                    recording = false,
                                ),
                            onFollow = {},
                            onRealTime = {},
                            onRecorder = {},
                            onShare = {},
                            onHelp = {},
                            maxHeight = 2000.dp,
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    private companion object {
        val NAMES = listOf("Libre", "Suivi", "Boussole", "Explorer")
    }
}
