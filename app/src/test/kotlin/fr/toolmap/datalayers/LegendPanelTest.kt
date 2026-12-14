package fr.toolmap.datalayers

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.LegendSection
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** The network section of « Légende » (spec § 3.6, § 4.5): its words and its source follow what is drawn here. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w412dp-h2400dp")
class LegendPanelTest {
    @get:Rule
    val rule = createComposeRule()

    private fun show(
        mode: NetworkParams.Mode,
        facts: LegendFacts,
    ) {
        val params = DataParams.EMPTY.with(NetworkParams.MODE, mode.key)
        rule.setContent {
            ToolMapTheme {
                LegendPanel(
                    sections = listOf(LegendSection("reseau", DataSet.NETWORK, params)),
                    favoriteName = null,
                    facts = facts.copy(sim = NetworkParams.Operator.FREE),
                    onClose = {},
                )
            }
        }
    }

    @Test
    fun `the ARCEP map forced where none is stored keeps the classes of the computation`() {
        show(NetworkParams.Mode.ARCEP, LegendFacts(networkHere = true, antennasDate = LocalDate.of(2026, 12, 3)))
        rule.onNodeWithText("Pas de carte de l'ARCEP ici").assertExists()
        rule.onNodeWithText("bon").assertExists()
        rule.onNodeWithText("aucun").assertExists()
        rule.onNodeWithText("très bonne").assertDoesNotExist()
    }

    @Test
    fun `the ARCEP map stored here gives its words and its date`() {
        show(NetworkParams.Mode.AUTO, LegendFacts(arcepHere = true, arcepDate = LocalDate.of(2026, 6, 30)))
        rule.onNodeWithText("très bonne").assertExists()
        rule
            .onNodeWithText("Carte de l'ARCEP du 30/06/2026 (Mon Réseau Mobile), simulée par les opérateurs.")
            .assertExists()
    }

    @Test
    fun `the computation forced where nothing is computed`() {
        show(NetworkParams.Mode.CALCULATED, LegendFacts(arcepHere = true))
        rule.onNodeWithText("Pas encore calculé ici").assertExists()
        rule.onNodeWithText("moyen").assertExists()
    }
}
