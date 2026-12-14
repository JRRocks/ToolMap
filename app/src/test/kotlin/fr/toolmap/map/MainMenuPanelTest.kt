package fr.toolmap.map

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import fr.toolmap.core.settings.NightKind
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The main menu does not repeat the settings: « Réglages… » leads to them (P11.11). Since P29.2 (« Portée ») the four
 * tiles are its fixed foot, « Plus » unfolds in place (no page of its own) and « Partager l'app » (« Quitter » until
 * P40.1) is at the top, far from the
 * thumb. The block of the maps shown left the menu on 2026-10-28: the Maps item of the bar shows them.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class MainMenuPanelTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `the options that the settings repeat are gone and Reglages is still in the menu`() {
        setContent()
        rule.onAllNodesWithText("Réglages…").assertCountEquals(1)
        rule.onAllNodesWithText("Mode hors ligne").assertCountEquals(0)
        rule.onAllNodesWithText("Mode nuit (thème sombre)").assertCountEquals(0)
        rule.onAllNodesWithText("Netteté des cartes…").assertCountEquals(0)
        rule.onAllNodesWithText("Informations à l'écran").assertCountEquals(1)
    }

    @Test
    fun `the tiles run their commands`() {
        setContent()
        rule.onNodeWithText("Masquer").performClick()
        rule.onNodeWithText("Verrouiller").performClick()
        rule.onNodeWithText("Imprimer").performClick()
        rule.onNodeWithText("Mesurer").performClick()
        assertEquals(listOf(MenuAction.HIDE, MenuAction.LOCK, MenuAction.PRINT, MenuAction.MEASURE), actions)
    }

    @Test
    fun `print and measure are off while a tool is on`() {
        setContent(toolsAllowed = false)
        rule.onNodeWithText("Imprimer").assertIsNotEnabled()
        rule.onNodeWithText("Mesurer").assertIsNotEnabled()
    }

    @Test
    fun `the tiles stay at the foot while the rows scroll, Partager l'app comes before Reglages`() {
        setContent(maxHeight = 360)
        // The rows scroll in a panel too short for them; the foot does not.
        rule.onNodeWithText("Mesurer").assertExists()
        val top = { text: String -> rule.onNodeWithText(text).fetchSemanticsNode().boundsInRoot.top }
        assertTrue(top("Partager l'app") < top("Réglages…"))
        assertTrue(top("Plus") < top("Partager l'app"))
        assertTrue(top("Masquer") > top("Réglages…"))
    }

    @Test
    fun `the maps shown are not in the menu, the Maps item of the bar leads to them`() {
        setContent()
        rule.onAllNodesWithText("Cartes affichées", substring = true).assertCountEquals(0)
        rule.onAllNodesWithText("Carte affichée", substring = true).assertCountEquals(0)
        rule.onAllNodesWithText("sans favori", substring = true).assertCountEquals(0)
    }

    @Test
    fun `the switch rows are switches for TalkBack and report the change`() {
        val changes = mutableListOf<Boolean>()
        setContent(onCoordinates = { changes += it })
        val switch = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)
        rule.onNode(
            switch and hasText("Informations à l'écran", substring = true),
            useUnmergedTree = false,
        ).assertIsOff()
        rule.onNode(switch and hasText("Mode nuit", substring = true)).assertIsOff()
        rule.onNodeWithText("Informations à l'écran").performScrollTo().performClick()
        assertEquals(listOf(true), changes)
    }

    @Test
    fun `the red night line says what the switch does`() {
        setContent(night = false, kind = NightKind.RED)
        rule.onNodeWithText("Met tout l'écran en rouge").assertExists()
    }

    @Test
    fun `the red night line, switched on`() {
        setContent(night = true, kind = NightKind.RED)
        rule.onNodeWithText("Tout l'écran en rouge").assertExists()
    }

    @Test
    fun `the night mode line says what the switch does, then what it did`() {
        setContent(night = false, kind = NightKind.DARK_MAP)
        rule.onNodeWithText("Assombrit la carte à 60\u00A0%").assertExists()
    }

    @Test
    fun `the night mode line, switched on`() {
        setContent(night = true, kind = NightKind.DARK_MAP)
        rule.onNodeWithText("Carte assombrie à 60\u00A0%").assertExists()
        val switch = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)
        rule.onNode(switch and hasText("Mode nuit", substring = true)).assertIsOn()
    }

    @Test
    fun `Partager l'app took the place of Quitter and opens its page`() {
        setContent()
        rule.onAllNodesWithText("Quitter").assertCountEquals(0)
        rule.onNodeWithText("Partager l'app").performScrollTo().performClick()
        assertEquals(listOf(MenuAction.SHARE_APP), actions)
    }

    @Test
    fun `Plus unfolds in place with what is new and the report of an error, and no second way to the backup`() {
        setContent()
        rule.onAllNodesWithText("Nouveautés").assertCountEquals(0)
        rule.onNodeWithText("Plus").performClick()
        rule.onNodeWithText("Nouveautés").performScrollTo().performClick()
        rule.onNodeWithText("Signaler une erreur").performScrollTo().performClick()
        assertEquals(listOf(MenuAction.WHATS_NEW, MenuAction.REPORT_ERROR), actions)
        rule.onAllNodesWithText("Sauvegarde et restauration…").assertCountEquals(0)
        // The rest of the menu is still there, under the unfolded row.
        rule.onNodeWithText("Réglages…").assertExists()
    }

    @Test
    fun `Guide des fonctions stands under Nouveautes in Plus and opens the guide`() {
        setContent()
        rule.onNodeWithText("Plus").performClick()
        val top = { text: String -> rule.onNodeWithText(text).fetchSemanticsNode().boundsInRoot.top }
        assertTrue(top("Nouveautés") < top("Guide des fonctions"))
        assertTrue(top("Guide des fonctions") < top("Signaler une erreur"))
        rule.onNodeWithText("Impression, partage, altitude, croquis…").assertExists()
        rule.onNodeWithText("Guide des fonctions").performScrollTo().performClick()
        assertEquals(listOf(MenuAction.GUIDE), actions)
    }

    @Test
    fun `Back folds Plus before anything else`() {
        setContent()
        rule.onNodeWithText("Plus").performClick()
        rule.onNodeWithText("Nouveautés").assertExists()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        rule.onAllNodesWithText("Nouveautés").assertCountEquals(0)
        rule.onNodeWithText("Nouveautés, signaler une erreur").assertExists()
    }

    @Test
    fun `the commands of the tracks panel and the zone download are not in the menu`() {
        setContent()
        // Drawing, waypoints and search are in the flag's panel (P14.3); the zone is saved from the maps panel (R3).
        for (unfolded in listOf(false, true)) {
            if (unfolded) rule.onNodeWithText("Plus").performClick()
            rule.onAllNodesWithText("Dessiner une trace").assertCountEquals(0)
            rule.onAllNodesWithText("Trace").assertCountEquals(0)
            rule.onAllNodesWithText("Waypoint ici").assertCountEquals(0)
            rule.onAllNodesWithText("Lieu, trace ou waypoint").assertCountEquals(0)
            rule.onAllNodesWithText("Télécharger la zone affichée…").assertCountEquals(0)
        }
    }

    @Test
    fun `the tile diagnostics are not offered outside debug builds`() {
        setContent(diagnostics = false)
        rule.onNodeWithText("Plus").performClick()
        rule.onAllNodesWithText("Diagnostic des tuiles").assertCountEquals(0)
        rule.onAllNodesWithText("Textes de la mise à jour").assertCountEquals(0)
    }

    @Test
    fun `the texts of the update are in Plus in debug builds`() {
        setContent(diagnostics = true)
        rule.onNodeWithText("Plus").performClick()
        rule.onNodeWithText("Textes de la mise à jour").performScrollTo().performClick()
        assertEquals(listOf(MenuAction.UPDATE_TEXTS), actions)
    }

    @Test
    fun `the tile diagnostics are in Plus in debug builds`() {
        setContent(diagnostics = true)
        rule.onNodeWithText("Plus").performClick()
        rule.onNodeWithText("Diagnostic des tuiles").performScrollTo().performClick()
        assertEquals(listOf(MenuAction.DIAGNOSTICS), actions)
    }

    private val actions = mutableListOf<MenuAction>()

    private fun setContent(
        diagnostics: Boolean = false,
        toolsAllowed: Boolean = true,
        night: Boolean = false,
        kind: NightKind = NightKind.RED,
        maxHeight: Int = 2000,
        onCoordinates: (Boolean) -> Unit = {},
    ) {
        rule.setContent {
            MainMenuPanel(
                state =
                    MainMenuState(
                        showCoordinates = false,
                        nightMode = night,
                        nightKind = kind,
                        measureAllowed = toolsAllowed,
                        printAllowed = toolsAllowed,
                        diagnostics = diagnostics,
                    ),
                onAction = { actions += it },
                onCoordinates = onCoordinates,
                maxHeight = maxHeight.dp,
            )
        }
    }
}
