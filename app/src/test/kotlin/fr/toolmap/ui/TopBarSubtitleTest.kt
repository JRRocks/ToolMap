package fr.toolmap.ui

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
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

    @Test
    fun `numbers that hold keep the size chosen in Android, whatever the text size`() {
        rule.setContent {
            val screen = LocalDensity.current
            Column {
                SCALES.forEach { scale ->
                    CompositionLocalProvider(LocalDensity provides Density(screen.density, scale)) {
                        ToolMapTheme { bars(SHORT) }
                    }
                }
            }
        }
        rule.waitForIdle()
        val nodes = rule.onAllNodesWithText(SHORT, useUnmergedTree = true)
        SCALES.forEachIndexed { index, scale ->
            val (shrunk, other) =
                (0..1).map { at ->
                    val found = mutableListOf<TextLayoutResult>()
                    nodes[2 * index + at].performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(found) }
                    found.single()
                }
            assertEquals(
                other.multiParagraph.intrinsics.maxIntrinsicWidth,
                shrunk.multiParagraph.intrinsics.maxIntrinsicWidth,
                0.5f,
                "× $scale",
            )
        }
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
                ToolMapTheme { bars(libraryCounts(24, 12, 156)) }
            }
        }
        rule.waitForIdle()
    }

    /** The bar of « Traces et waypoints », which shrinks its numbers, then one that does not. */
    @Composable
    private fun bars(subtitle: String) {
        Column {
            listOf(true, false).forEach { shrink ->
                ToolMapTopBar(
                    title = "Traces et waypoints",
                    onBack = {},
                    subtitle = subtitle,
                    shrinkSubtitle = shrink,
                    actions = {
                        IconButton(onClick = {}) {}
                        IconButton(onClick = {}) {}
                    },
                )
            }
        }
    }

    private companion object {
        /** The least share of its room the shrunk subtitle takes: it steps down by 0,25 sp, about 2 %. */
        const val JUST_AS_NEEDED = 0.9f

        /** Numbers short enough to hold at every text size. */
        const val SHORT = "3 traces"

        /** The text sizes of Android, the larger ones scaled less than in proportion (Android 14). */
        val SCALES = listOf(0.85f, 1f, 1.15f, 1.3f, 1.5f, 1.8f, 2f)
    }
}
