package fr.toolmap.map

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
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
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The title of the band of a panel that reduces (« ? ⌄ ✕ », question 9 of the test version) gets smaller just enough
 * to hold whole on its line on a narrow screen with a larger text (question 15, answer a by default, 2026-12-16), like
 * the numbers of « Traces et waypoints » (answer 8 b): never larger than the size chosen in Android, a title that holds
 * keeps its size, the band keeps its height. A band without the chevron keeps its « … ». The size is read from the
 * width of the title: the layout keeps the style's.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class BandTitleTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `on 320 dp at the text size of 1,3 a long title is whole on its line, a little smaller`() {
        show(LONG, scale = 1.3f)
        val shrunk = layout(LONG, 0)
        assertFalse(shrunk.isLineEllipsized(0), "whole")
        assertEquals(1, shrunk.lineCount)
        val width = shrunk.multiParagraph.intrinsics.maxIntrinsicWidth
        val full = layout(LONG, 1).multiParagraph.intrinsics.maxIntrinsicWidth
        assertTrue(width <= shrunk.size.width + 1f, "whole: $width in ${shrunk.size.width}")
        assertTrue(width < full, "smaller: $width, $full at the size chosen")
        // Just as needed: the title still takes almost all of its room.
        assertTrue(width > shrunk.layoutInput.constraints.maxWidth * JUST_AS_NEEDED, "$width")
        // The band keeps its height.
        assertEquals(height(WIDE), height(NARROW), 0.5f)
    }

    @Test
    fun `a title that holds keeps its size`() {
        show(SHORT, scale = 1.3f)
        val narrow = layout(SHORT, 0)
        assertFalse(narrow.isLineEllipsized(0))
        assertEquals(
            layout(SHORT, 1).multiParagraph.intrinsics.maxIntrinsicWidth,
            narrow.multiParagraph.intrinsics.maxIntrinsicWidth,
            1f,
        )
    }

    @Test
    fun `a title that holds keeps the size chosen in Android, whatever the text size`() {
        rule.setContent {
            val screen = LocalDensity.current
            Column {
                SCALES.forEach { scale ->
                    CompositionLocalProvider(LocalDensity provides Density(screen.density, scale)) {
                        ToolMapTheme {
                            // The band that reduces, then one without the chevron, whose title never shrinks.
                            listOf(true, false).forEach { fold ->
                                Column(Modifier.width(2000.dp)) {
                                    PanelBand(title = SHORT, fold = PanelFold(false, {}).takeIf { fold }, close = {})
                                }
                            }
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        SCALES.forEachIndexed { index, scale ->
            assertEquals(
                layout(SHORT, 2 * index + 1).multiParagraph.intrinsics.maxIntrinsicWidth,
                layout(SHORT, 2 * index).multiParagraph.intrinsics.maxIntrinsicWidth,
                0.5f,
                "× $scale",
            )
        }
    }

    @Test
    fun `a band without the chevron keeps its « … »`() {
        show(LONG, scale = 1.3f, fold = false)
        assertTrue(layout(LONG, 0).isLineEllipsized(0))
    }

    /** The band on a screen of 320 dp (the panel 12 dp from each edge), then on a wide one. */
    private fun show(
        title: String,
        scale: Float,
        fold: Boolean = true,
    ) {
        rule.setContent {
            val screen = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(screen.density, scale)) {
                ToolMapTheme {
                    Column {
                        listOf(NARROW to 296.dp, WIDE to 2000.dp).forEach { (tag, width) ->
                            Column(Modifier.width(width).testTag(tag)) {
                                PanelBand(
                                    title = title,
                                    fold = if (fold) PanelFold(false, {}) else null,
                                    close = {
                                        IconButton(onClick = {}) { Icon(Icons.Filled.Close, contentDescription = null) }
                                    },
                                ) {
                                    IconButton(onClick = {}) { Icon(MenuIcons.Help, contentDescription = null) }
                                }
                            }
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun layout(
        title: String,
        index: Int,
    ): TextLayoutResult {
        val found = mutableListOf<TextLayoutResult>()
        rule
            .onAllNodesWithText(title, useUnmergedTree = true)[index]
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(found) }
        return found.single()
    }

    private fun height(tag: String): Float =
        rule.onNodeWithTag(tag).getUnclippedBoundsInRoot().let { it.bottom - it.top }.value

    private companion object {
        const val NARROW = "narrow"
        const val WIDE = "wide"

        /** The longest of the twelve, panel open: cut on 320 dp at × 1,3 beside « ? ⌄ ✕ » (question 15). */
        const val LONG = "Enregistrer une zone"
        const val SHORT = "Mesure"

        /** The text sizes of Android, the larger ones scaled less than in proportion (Android 14). */
        val SCALES = listOf(0.85f, 1f, 1.15f, 1.3f, 1.5f, 1.8f, 2f)

        /** The least share of its room the shrunk title takes: it steps down by 0,25 sp, about 1,5 %. */
        const val JUST_AS_NEEDED = 0.9f
    }
}
