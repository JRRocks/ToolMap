package fr.toolmap.ui

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.IconButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import fr.toolmap.map.libraryCounts
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The numbers under « Traces et waypoints » when the text is larger (question 8 of the test version, answer B,
 * 2026-12-15): whole on one line, their text a little smaller just as needed, never larger than the size chosen; the
 * other screens keep their « … ». The size is read from the width of the numbers: the layout keeps the style's.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class TopBarSubtitleTest {
    @get:Rule
    val rule = createComposeRule()

    private val long = "24 traces · 12 itinéraires · 156 waypoints"

    @Test
    fun `the numbers of the tracks are whole on one line at the text size of 1,3, a little smaller`() {
        show(1.3f)
        val (shrunk, other) = layouts()
        assertFalse(shrunk.isLineEllipsized(0))
        assertEquals(1, shrunk.lineCount)
        val width = shrunk.multiParagraph.intrinsics.maxIntrinsicWidth
        val full = other.multiParagraph.intrinsics.maxIntrinsicWidth
        assertTrue(width <= shrunk.size.width + 1f, "whole: $width in ${shrunk.size.width}")
        assertTrue(width < full, "smaller: $width, $full at the size chosen")
        // Just as needed: the numbers still take almost all of their room.
        assertTrue(width > shrunk.layoutInput.constraints.maxWidth * JUST_AS_NEEDED, "$width")
        // The other screens keep their « … ».
        assertTrue(other.isLineEllipsized(0))
    }

    @Test
    fun `at the usual text size the numbers keep their size`() {
        show(1f)
        val (shrunk, other) = layouts()
        assertFalse(shrunk.isLineEllipsized(0))
        assertEquals(
            other.multiParagraph.intrinsics.maxIntrinsicWidth,
            shrunk.multiParagraph.intrinsics.maxIntrinsicWidth,
            1f,
        )
    }

    /** The subtitle of « Traces et waypoints », then that of a screen that does not shrink it. */
    private fun layouts(): Pair<TextLayoutResult, TextLayoutResult> {
        val nodes = rule.onAllNodesWithText(long, useUnmergedTree = true)
        val layouts =
            (0..1).map { index ->
                val found = mutableListOf<TextLayoutResult>()
                nodes[index].performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(found) }
                found.single()
            }
        return layouts[0] to layouts[1]
    }

    private fun show(fontScale: Float) {
        rule.setContent {
            val screen = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(screen.density, fontScale)) {
                ToolMapTheme {
                    Column {
                        listOf(true, false).forEach { shrink ->
                            ToolMapTopBar(
                                title = "Traces et waypoints",
                                onBack = {},
                                subtitle = libraryCounts(24, 12, 156),
                                shrinkSubtitle = shrink,
                                actions = {
                                    IconButton(onClick = {}) {}
                                    IconButton(onClick = {}) {}
                                },
                            )
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    private companion object {
        /** The least share of its room the shrunk subtitle takes: it steps down by 0,25 sp, about 2 %. */
        const val JUST_AS_NEEDED = 0.9f
    }
}
