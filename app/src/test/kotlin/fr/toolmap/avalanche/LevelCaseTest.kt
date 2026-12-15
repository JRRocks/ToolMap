package fr.toolmap.avalanche

import android.app.Application
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The digit of a level case is never cut (version d'essai 0.4.1206, texte agrandi : chiffres coupés en bas): with a
 * larger text, the case of the banner (34 × 19 dp) and that of the bulletin sheet (30 × 22 dp) grow around their digit.
 * The risk section of the legend draws the cases of the banner.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class LevelCaseTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun bannerCaseHoldsItsDigitAtNormalSize() = check(1f, 34, 19, 12.5f)

    @Test
    fun bannerCaseHoldsItsDigitAtOnePointThree() = check(1.3f, 34, 19, 12.5f)

    @Test
    fun bannerCaseHoldsItsDigitAtTwice() = check(2f, 34, 19, 12.5f)

    @Test
    fun sheetCaseHoldsItsDigitAtTwice() = check(2f, 30, 22, 14f)

    private fun check(
        fontScale: Float,
        width: Int,
        height: Int,
        fontSize: Float,
    ) {
        RuntimeEnvironment.setFontScale(fontScale)
        rule.setContent {
            ToolMapTheme {
                LevelCase(
                    3,
                    on = true,
                    Modifier.sizeIn(minWidth = width.dp, minHeight = height.dp).testTag(CASE),
                    fontSize.sp,
                )
            }
        }
        val case = rule.onNodeWithTag(CASE).getBoundsInRoot()
        val digit = rule.onNodeWithText("3", useUnmergedTree = true).getBoundsInRoot()
        assertTrue(case.bottom - case.top >= height.dp, "case $case at ×$fontScale")
        assertTrue(
            digit.top >= case.top && digit.bottom <= case.bottom,
            "digit $digit outside its case $case at ×$fontScale",
        )
        // A digit taller than its case would be laid out in the case's height and cut: its layout says so.
        val layouts = mutableListOf<TextLayoutResult>()
        rule
            .onNodeWithText("3", useUnmergedTree = true)
            .fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult]
            .action
            ?.invoke(layouts)
        val layout = layouts.single()
        assertFalse(layout.didOverflowHeight, "digit cut in its case at ×$fontScale")
        assertTrue(layout.multiParagraph.height <= layout.size.height, "digit taller than its case at ×$fontScale")
    }

    private companion object {
        const val CASE = "case"
    }
}
