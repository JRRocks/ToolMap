package fr.toolmap.alert

import android.app.Application
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * The banner of an alert over the map (P41.3.6, `docs/specs/barometer-weather.md` § 9.4, preview 11): « Compris »
 * closes it; the text of a pressure drop opens the curve, and says so to TalkBack; that of a followed line opens
 * nothing, as before.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp")
class MapAlertBannerTest {
    @get:Rule
    val rule = createComposeRule()

    private var dismissed = 0
    private var opened = 0

    @Test
    fun `« Compris » closes the banner of a drop, a touch on its text opens the curve`() {
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                MapAlertBanner(
                    title = "Pression en baisse rapide",
                    text = "−3,2 hPa en 3 h (1014 hPa)",
                    onDismiss = { dismissed++ },
                    onOpen = { opened++ },
                    openLabel = "Voir la courbe",
                )
            }
        }
        rule.onNodeWithText("−3,2 hPa en 3 h (1014 hPa)").performClick()
        assertEquals(1, opened)
        assertEquals(0, dismissed)
        val banner = rule.onNodeWithText("Pression en baisse rapide").fetchSemanticsNode()
        assertEquals("Voir la courbe", banner.config[SemanticsActions.OnClick].label)
        rule.onNodeWithText("Compris").performClick()
        assertEquals(1, dismissed)
        assertEquals(1, opened)
    }

    @Test
    fun `the banner of a followed line opens nothing`() {
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                MapAlertBanner(title = "Arrivée", text = "Vous avez atteint la fin de la trace.", onDismiss = {})
            }
        }
        val node = rule.onNodeWithText("Arrivée").fetchSemanticsNode()
        assertFalse(SemanticsActions.OnClick in node.config)
    }
}
