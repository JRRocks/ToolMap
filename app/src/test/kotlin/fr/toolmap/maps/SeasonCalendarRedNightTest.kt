package fr.toolmap.maps

import android.app.Application
import android.view.View
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import fr.toolmap.core.layers.Season
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import kotlin.test.assertEquals

/**
 * The calendar of « Du » and « Au » in « Saison du calque » takes the red filter of the red night, like the dialog
 * it opens from (P41.16, `docs/specs/red-night-mode.md` § 3.3): Material's calendar called directly kept the colours
 * of the dark theme (P41 test version 0.4.1201, seen on the emulator).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class SeasonCalendarRedNightTest {
    @get:Rule
    val rule = createComposeRule()

    /** The layer types of the windows on screen once « Du » is touched: the season dialog, then its calendar. */
    private fun windowsAfterDu(red: Boolean): List<Int> {
        rule.setContent {
            ToolMapTheme(darkTheme = true, redNight = red) {
                SeasonDialog(season = Season.WINTER, onDone = {}, onDismiss = {})
            }
        }
        rule.onNodeWithContentDescription("Du : 1er décembre").performClick()
        rule.waitForIdle()
        assertEquals(2, rule.onAllNodes(isDialog()).fetchSemanticsNodes().size, "the calendar is not open")
        return ShadowDialog.getShownDialogs().filter { it.isShowing }.map { it.window!!.decorView.layerType }
    }

    @Test
    fun `in the red night the calendar of « Du » is red like its dialog`() {
        assertEquals(listOf(View.LAYER_TYPE_HARDWARE, View.LAYER_TYPE_HARDWARE), windowsAfterDu(red = true))
    }

    @Test
    fun `out of the red night the calendar keeps no filter`() {
        assertEquals(listOf(View.LAYER_TYPE_NONE, View.LAYER_TYPE_NONE), windowsAfterDu(red = false))
    }
}
