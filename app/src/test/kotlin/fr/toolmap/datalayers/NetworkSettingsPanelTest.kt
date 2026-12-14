package fr.toolmap.datalayers

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

/** « Réseau affiché » (P41.12.5, spec § 4.6; aperçus 04-reseau-affiche, 04-reseau-operateur, 04-fiche-reseau-A). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w400dp-h900dp-xxhdpi")
class NetworkSettingsPanelTest {
    @get:Rule
    val rule = createComposeRule()

    private val computed = NetworkFacts(computedHere = true, antennasDate = LocalDate.of(2026, 12, 3))

    private fun show(
        start: DataParams = DataParams.EMPTY,
        facts: NetworkFacts = computed,
    ): () -> DataParams {
        var params by mutableStateOf(start)
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                Column(Modifier.background(Color.White)) {
                    NetworkSettingsPanel(
                        params = params,
                        sim = NetworkParams.Operator.FREE,
                        facts = facts,
                        onParams = { params = it },
                        onClose = {},
                    )
                    Text(networkSummary(params, NetworkParams.Operator.FREE, facts))
                }
            }
        }
        return { params }
    }

    @Test
    fun `Auto, the operator of the SIM card and calls by default, with what is shown here and the source`() {
        show()
        rule.onNodeWithText("Réseau affiché").assertExists()
        rule.onNodeWithText("Réseau mobile").assertExists()
        rule.onNodeWithText("Ici : calculé, pas de carte de l'ARCEP enregistrée").assertExists()
        rule.onNodeWithText("Free · votre carte SIM").assertExists()
        rule.onNodeWithText("Appels et SMS").assertExists()
        rule.onNodeWithText("Antennes sur la carte").assertExists()
        rule.onNodeWithText("À partir du zoom 13").assertExists()
        rule.onNodeWithText("bon").assertExists()
        rule.onNodeWithText("aucun").assertExists()
        rule
            .onNodeWithText(
                "Calculé d'après les antennes de l'ANFR (fichier du 03/12/2026) et le relief : une estimation, pas une mesure.",
            ).assertExists()
        rule.onNodeWithText("Auto · calculé ici · Free · appels et SMS\nAntennes ANFR du 03/12/2026").assertExists()
        renderTo("network-settings")
    }

    @Test
    fun `mode, operator, use and antennas go into the settings of the layer`() {
        val params = show()
        rule.onNodeWithText("Calculé").performClick()
        assertEquals(NetworkParams.Mode.CALCULATED, NetworkParams.mode(params()))
        rule.onNodeWithText("Free · votre carte SIM").performClick()
        renderTo("network-operator")
        rule.onNodeWithText("Orange").performClick()
        assertEquals(NetworkParams.Operator.ORANGE, NetworkParams.operator(params()))
        rule.onNodeWithText("Internet").performClick()
        assertEquals(NetworkParams.Use.INTERNET, NetworkParams.use(params()))
        rule.onNodeWithText("Antennes sur la carte").performClick()
        assertFalse(NetworkParams.antennas(params()))
        rule.onNodeWithText("Calculé · calculé ici · Orange · internet\nAntennes ANFR du 03/12/2026").assertExists()
        // Back to the SIM card's operator and to Auto: the defaults, not values kept.
        rule.onNodeWithText("Orange").performClick()
        rule.onNodeWithText("Free · votre carte SIM").performClick()
        rule.onNodeWithText("Auto").performClick()
        assertNull(params()[NetworkParams.OPERATOR])
        assertNull(params()[NetworkParams.MODE])
    }

    @Test
    fun `where the ARCEP map is stored, Auto shows it and the legend takes its words`() {
        show(facts = computed.copy(arcepHere = true, arcepDate = LocalDate.of(2026, 6, 30)))
        rule.onNodeWithText("Ici : carte de l'ARCEP du 30/06/2026").assertExists()
        rule.onNodeWithText("très bonne").assertExists()
        rule.onNodeWithText("aucune").assertExists()
        rule.onNodeWithText(
            "Auto · carte de l'ARCEP ici · Free · appels et SMS\nAntennes ANFR du 03/12/2026",
        ).assertExists()
    }

    @Test
    fun `nothing here yet`() {
        show(facts = NetworkFacts())
        rule.onNodeWithText("Ici : pas encore calculé, pas de carte de l'ARCEP enregistrée").assertExists()
        rule.onNodeWithText("Auto · pas encore calculé ici · Free · appels et SMS").assertExists()
    }

    private fun renderTo(name: String) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(File(folder).apply { mkdirs() }, "$name.png")).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
