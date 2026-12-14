package fr.toolmap.datalayers

import android.app.Application
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.QuietParams
import fr.toolmap.core.quiet.QuietPractice
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** « Zones affichées » (P41.13.2, spec § 5.2, aperçus 08-zones-affichees and 08-fiche-calque-quietude). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w412dp-h2400dp")
class QuietSettingsPanelTest {
    @get:Rule
    val rule = createComposeRule()

    private val practices = listOf(QuietPractice(1, "Randonnée"), QuietPractice(2, "Ski de rando"))

    private fun show(start: DataParams = DataParams.EMPTY): () -> DataParams {
        var params by mutableStateOf(start)
        rule.setContent {
            ToolMapTheme {
                QuietSettingsPanel(
                    params = params,
                    practices = practices,
                    dataDate = LocalDate.of(2026, 12, 8),
                    onParams = { params = it },
                    onClose = {},
                    currentMonth = 12,
                )
                Text(quietSummary(params, practices, currentMonth = 12))
            }
        }
        return { params }
    }

    @Test
    fun `this month, every practice and no alert by default, with the legend and the source`() {
        show()
        rule.onNodeWithText("Zones affichées").assertExists()
        rule.onNodeWithText("Zones de quiétude de la faune").assertExists()
        rule.onNodeWithText("Décembre (ce mois-ci)").assertExists()
        rule.onNodeWithText("Toutes").assertExists()
        rule.onNodeWithText("Alerte à l'entrée d'une zone").assertExists()
        rule.onNodeWithText("Vibration et son : Réglages ▸ Alertes").assertExists()
        rule.onNodeWithText("en vigueur").assertExists()
        rule.onNodeWithText("autre saison").assertExists()
        rule.onNodeWithText("règle").assertExists()
        rule
            .onNodeWithText(
                "Données Biodiv'Sports du 08/12/2026 (LPO Auvergne-Rhône-Alpes) ; enregistrées avec les zones hors ligne.",
            ).assertExists()
        rule.onNodeWithText("Toutes les pratiques · décembre · alerte éteinte").assertExists()
    }

    @Test
    fun `a practice, another month and the alert go into the settings of the layer`() {
        val params = show()
        rule.onNodeWithText("Ski de rando").performClick()
        assertEquals(setOf("2"), QuietParams.practices(params()))
        rule.onNodeWithText("Décembre (ce mois-ci)").performClick()
        rule.onNodeWithText("Juin").performClick()
        assertEquals(6, QuietParams.month(params()))
        rule.onNodeWithText("Ski de rando · juin · alerte éteinte").assertExists()
        rule.onNodeWithText("Toutes").performClick()
        assertEquals(emptySet(), QuietParams.practices(params()))
        rule.onNodeWithText("Juin").performClick()
        rule.onNodeWithText("Décembre (ce mois-ci)").performClick()
        // The current month is the default: nothing kept, it follows the calendar.
        assertNull(QuietParams.month(params()))
    }

    @Test
    fun `a touch on the words of the alert turns it on and off, as on its switch`() {
        val params = show()
        rule.onNodeWithText("Alerte à l'entrée d'une zone").performClick()
        assertEquals(true, QuietParams.alert(params()))
        rule.onNodeWithText("Toutes les pratiques · décembre · alerte allumée").assertExists()
        rule.onNodeWithText("Vibration et son : Réglages ▸ Alertes").performClick()
        assertEquals(false, QuietParams.alert(params()))
    }
}
