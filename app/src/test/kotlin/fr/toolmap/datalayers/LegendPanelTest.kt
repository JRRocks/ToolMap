package fr.toolmap.datalayers

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import fr.toolmap.core.avalanche.RiskSummary
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.LegendKind
import fr.toolmap.core.datalayer.LegendSection
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.data.avalanche.RiskBulletins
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
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The « Légende » panel with the layers of the other designs (layers spec § 3.6, aperçus `15-legende` and
 * `15-legende-sombre` validated on 2026-12-12; slope spec § 5.12; relief spec § 13): the shadow of the sun, the risk of
 * avalanche and IGN Pentes « selon le bulletin ». With `-Ptoolmap.renders=<folder>`, its renders by day and in the dark
 * theme, at 2 px per dp like the aperçus. The network section's words and source follow what is drawn here (the
 * coverage's own tests, spec § 3.6, § 4.5).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class LegendPanelTest {
    @get:Rule
    val rule = createComposeRule()

    private val montBlanc =
        RiskSummary(
            massif = 3,
            name = "Mont-Blanc",
            levels = setOf(2, 3),
            split = RiskSummary.Split.Altitude(3, 2, 2200),
            aspects = TerrainMask.NW or TerrainMask.N or TerrainMask.NE or TerrainMask.E,
            issued = LocalDateTime.of(2026, 12, 8, 16, 0),
        )

    /** The four layers of the favorite « Couverture » in their starting order (answer 20), as in the aperçu. */
    private val couverture =
        listOf(
            LegendSection("sun", LegendKind.SUN, DataParams.EMPTY),
            LegendSection("quiet", LegendKind.QUIET_ZONES, DataParams.EMPTY),
            LegendSection("risk", LegendKind.RISK, DataParams.EMPTY),
            LegendSection("network", LegendKind.NETWORK, DataParams.EMPTY),
        )

    private val facts =
        LegendFacts(
            antennasDate = LocalDate.of(2026, 12, 3),
            networkHere = true,
            quietDate = LocalDate.of(2026, 12, 8),
            sim = NetworkParams.Operator.FREE,
            month = 12,
            riskCentre = RiskBulletins.Centre(3, montBlanc),
            minSlope = 30,
            sun = SunFacts(LocalTime.of(13, 0)),
        )

    private fun show(
        sections: List<LegendSection> = couverture,
        legendFacts: LegendFacts = facts,
        dark: Boolean = false,
        favorite: String? = "Couverture",
        actions: LegendActions = LegendActions(),
    ) {
        rule.setContent {
            ToolMapTheme(darkTheme = dark) {
                Box(Modifier.width(411.dp).background(if (dark) Color(0xFF0E1A20) else Color(0xFFF3F5F4))) {
                    LegendPanel(sections, favorite, legendFacts, onClose = {}, actions = actions)
                }
            }
        }
    }

    @Test
    fun `the four sections of the aperçu, the risk in the words of its banner, « Bulletin » opens it`() {
        val opened = mutableListOf<Int>()
        show(actions = LegendActions(onBulletin = { opened += it }))
        rule.onNodeWithText("Couverture · 4 calques de données").assertExists()
        rule.onNodeWithText("Ombre du soleil").assertExists()
        rule.onNodeWithText("Ombre du relief à 13:00").assertExists()
        rule.onNodeWithText("Soleil de face").assertExists()
        rule.onNodeWithText("Zones de quiétude · décembre").assertExists()
        rule.onNodeWithText("Risque d'avalanche · Mont-Blanc").assertExists()
        rule.onNodeWithContentDescription("Niveaux du bulletin : 2, 3").assertExists()
        rule.onNodeWithText("3 au-dessus de 2200 m, 2 en dessous · surtout NW à E").assertExists()
        rule
            .onNodeWithText(
                "Météo-France, 8 déc. à 16:00 · Pentes de 30° et plus. Une pente sans couleur n'est pas sûre.",
            ).assertExists()
        rule.onNodeWithText("Réseau Free · appels et SMS").assertExists()
        rule.onNodeWithText("Bulletin").performClick()
        assertEquals(listOf(3), opened)
        renderTo("15-legende")
    }

    @Test
    fun `the same legend in the dark theme`() {
        show(dark = true)
        rule.onNodeWithText("Risque d'avalanche · Mont-Blanc").assertExists()
        renderTo("15-legende-sombre")
    }

    @Test
    fun `at night the sun says « Soleil couché » alone, without altitudes « Altitudes manquantes ici »`() {
        show(listOf(couverture.first()), facts.copy(sun = SunFacts(LocalTime.of(19, 0), up = false)), favorite = null)
        rule.onNodeWithText("1 calque de données").assertExists()
        rule.onNodeWithText("Soleil couché").assertExists()
        rule.onNodeWithText("Ombre du relief", substring = true).assertDoesNotExist()
        renderTo("legende-soleil-couche")
    }

    @Test
    fun `without altitudes, the sun says so`() {
        show(listOf(couverture.first()), facts.copy(sun = SunFacts(LocalTime.of(13, 0), missing = true)))
        rule.onNodeWithText("Altitudes manquantes ici").assertExists()
        rule.onNodeWithText("Soleil de face").assertDoesNotExist()
    }

    @Test
    fun `an expired bulletin gives the grey entry and the lines of its banner, « Réessayer » asks again`() {
        val asked = mutableListOf<Int>()
        val expired = RiskBulletins.Centre(3, null, expired = LocalDateTime.of(2026, 12, 7, 16, 0))
        show(couverture, facts.copy(riskCentre = expired), actions = LegendActions(onRetry = { asked += it }))
        rule.onNodeWithText("Risque d'avalanche · Mont-Blanc").assertExists()
        rule.onNodeWithText("Bulletin du 7 déc. expiré").assertExists()
        rule.onNodeWithText("Pentes de 30° et plus en gris : aucun niveau sans bulletin valable.").assertExists()
        rule.onNodeWithText("Connectez-vous pour le mettre à jour.").assertExists()
        rule.onNodeWithContentDescription("Niveaux du bulletin", substring = true).assertDoesNotExist()
        rule.onNodeWithText("Réessayer").performClick()
        assertEquals(listOf(3), asked)
        renderTo("legende-risque-expire")
    }

    @Test
    fun `without a key, « Réglages » opens the settings of the avalanche`() {
        var settings = 0
        val noKey = RiskBulletins.Centre(3, null, missing = RiskBulletins.Missing.NO_KEY)
        show(couverture, facts.copy(riskCentre = noKey), actions = LegendActions(onSettings = { settings++ }))
        rule.onNodeWithText("Pas de clé Météo-France").assertExists()
        rule.onNodeWithText("Pentes de 30° et plus en gris : aucun niveau sans bulletin.").assertExists()
        rule.onNodeWithText("Ajoutez votre clé dans Réglages ▸ Avalanche.").assertExists()
        rule.onNodeWithText("Réglages").performClick()
        assertEquals(1, settings)
    }

    @Test
    fun `IGN Pentes after the bulletin shows the lines of its banner, nothing without a valid bulletin`() {
        val slopes = LegendSection("slopes", LegendKind.SLOPES, DataParams.EMPTY, opacity = 0.3f)
        val opened = mutableListOf<Int>()
        show(listOf(couverture[2], slopes), favorite = null, actions = LegendActions(onBulletin = { opened += it }))
        rule.onNodeWithText("2 calques de données").assertExists()
        rule.onNodeWithText("IGN Pentes · bulletin Mont-Blanc").assertExists()
        rule.onNodeWithContentDescription("Classes de pente d'IGN", substring = true).assertExists()
        rule
            .onNodeWithText(
                "Opacité : 75 % sur les versants NW à E au-dessus de 2200 m (niveau 3), 55 % en dessous ;" +
                    " 30 % ailleurs",
            ).assertExists()
        rule.onNodeWithText("Météo-France, 8 déc. à 16:00 · les couleurs disent la pente").assertExists()
        rule.onAllNodesWithText("Bulletin")[1].performClick()
        assertEquals(listOf(3), opened)
        renderTo("legende-ign-pentes")
    }

    @Test
    fun `outside every massif the risk says nothing, IGN Pentes neither without a valid bulletin`() {
        val slopes = LegendSection("slopes", LegendKind.SLOPES, DataParams.EMPTY, opacity = 0.3f)
        show(couverture + slopes, facts.copy(riskCentre = null))
        rule.onNodeWithText("Couverture · 3 calques de données").assertExists()
        rule.onNodeWithText("Risque d'avalanche", substring = true).assertDoesNotExist()
        rule.onNodeWithText("IGN Pentes", substring = true).assertDoesNotExist()
        val expired = RiskBulletins.Centre(3, null, expired = LocalDateTime.of(2026, 12, 7, 16, 0))
        assertTrue(facts.copy(riskCentre = expired).shows(couverture[2]))
        assertTrue(!facts.copy(riskCentre = expired).shows(slopes))
    }

    @Test
    fun `the shadow of now is on its step of 5 minutes`() {
        val facts = sunFacts(1_765_281_780_000L, 45.92, 6.87) // 2025-12-09 12:03 UTC
        assertEquals(0, facts.time.minute % 5)
        assertTrue(facts.up)
    }

    /** The network section alone, as in the coverage's own test (spec § 3.6, § 4.5). */
    private fun showNetwork(
        mode: NetworkParams.Mode,
        facts: LegendFacts,
    ) {
        val params = DataParams.EMPTY.with(NetworkParams.MODE, mode.key)
        rule.setContent {
            ToolMapTheme {
                LegendPanel(
                    sections = listOf(LegendSection("reseau", LegendKind.NETWORK, params)),
                    favoriteName = null,
                    facts = facts.copy(sim = NetworkParams.Operator.FREE),
                    onClose = {},
                )
            }
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h2400dp")
    fun `the ARCEP map forced where none is stored keeps the classes of the computation`() {
        showNetwork(NetworkParams.Mode.ARCEP, LegendFacts(networkHere = true, antennasDate = LocalDate.of(2026, 12, 3)))
        rule.onNodeWithText("Pas de carte de l'ARCEP ici").assertExists()
        rule.onNodeWithText("bon").assertExists()
        rule.onNodeWithText("aucun").assertExists()
        rule.onNodeWithText("très bonne").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w412dp-h2400dp")
    fun `the ARCEP map stored here gives its words and its date`() {
        showNetwork(NetworkParams.Mode.AUTO, LegendFacts(arcepHere = true, arcepDate = LocalDate.of(2026, 6, 30)))
        rule.onNodeWithText("très bonne").assertExists()
        rule
            .onNodeWithText("Carte de l'ARCEP du 30/06/2026 (Mon Réseau Mobile), simulée par les opérateurs.")
            .assertExists()
    }

    @Test
    @Config(qualifiers = "w412dp-h2400dp")
    fun `the computation forced where nothing is computed`() {
        showNetwork(NetworkParams.Mode.CALCULATED, LegendFacts(arcepHere = true))
        rule.onNodeWithText("Pas encore calculé ici").assertExists()
        rule.onNodeWithText("moyen").assertExists()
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
