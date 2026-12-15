package fr.toolmap.datalayers

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.quiet.BiodivSportsParser
import fr.toolmap.core.quiet.QuietZone
import fr.toolmap.maps.BackBand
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

/**
 * The answers of the user to the questions Couches 29 to 33 (15/12/2026), each as coded: the dark green month bar,
 * the operator edge, the card of data not found, whole titles in a larger text. Renders on request
 * (-Ptoolmap.renders=<folder>), to be put beside the validated aperçus.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w411dp-h900dp-xxhdpi")
class ChoicesCouchesTest {
    @get:Rule
    val rule = createComposeRule()

    private val day = LocalDate.of(2026, 12, 8)

    private fun show(
        dark: Boolean,
        fontScale: Float = 1f,
        content: @Composable () -> Unit,
    ) {
        rule.setContent {
            ToolMapTheme(darkTheme = dark) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Column(Modifier.fillMaxWidth()) { content() }
                    }
                }
            }
        }
    }

    private fun zone(
        name: String,
        species: String,
    ): QuietZone =
        BiodivSportsParser.parseZone(
            """{"type":"Feature","id":101,"geometry":{"type":"Polygon","coordinates":[[[6.86,45.92],""" +
                """[6.88,45.92],[6.88,45.94],[6.86,45.94],[6.86,45.92]]]},"properties":{"name":"$name",""" +
                """"description":"<p>Restez sur les itinéraires balisés.</p>",""" +
                """"period":[true,true,true,true,true,true,false,false,false,false,false,true],""" +
                """"practices":[2,3],"species_id":$species,"structure":"LPO Auvergne-Rhône-Alpes",""" +
                """"info_url":"https://biodiv-sports.fr/zone/101","rules":[],""" +
                """"update_datetime":"2025-10-02T08:00:00Z"}}""",
        )

    @Composable
    private fun zoneSheet(zone: QuietZone) {
        QuietZoneSheetContent(zone, QuietZoneFacts(12, mapOf(2 to "Ski de rando", 3 to "Raquettes"), day)) {}
    }

    @Test
    fun `Couches 29, the month bar of a zone in dark green`() {
        show(dark = false) { zoneSheet(zone("Tétras-lyre", "7")) }
        rule.onNodeWithText("Tétras-lyre").assertExists()
        render("code-couches29-mois-clair")
    }

    @Test
    @Config(qualifiers = "fr-rFR-w411dp-h900dp-night-xxhdpi")
    fun `Couches 29, the month bar in the dark theme`() {
        show(dark = true, fontScale = FONT_SCALE) { zoneSheet(zone("Tétras-lyre", "7")) }
        render("code-couches29-mois-sombre-130")
    }

    @Test
    fun `Couches 30, the edge of the operator button`() {
        show(dark = false) {
            NetworkSettingsPanel(
                params = DataParams.EMPTY,
                sim = NetworkParams.Operator.FREE,
                facts = NetworkFacts(computedHere = true, antennasDate = LocalDate.of(2026, 12, 3)),
                onParams = {},
                onClose = {},
            )
        }
        rule.onNodeWithText("Free · votre carte SIM").assertExists()
        render("code-couches30-bord-operateur")
    }

    @Composable
    private fun failures() {
        Column(Modifier.padding(12.dp)) {
            ComputeHereNotice(
                bytes = 5_291_000L,
                offline = false,
                running = null,
                onCompute = {},
                failure = NetworkWork.Failure.ANTENNAS,
            )
            Spacer(Modifier.size(12.dp))
            ArcepDownloadNotice(
                tiles = 1,
                bytes = 40_000L,
                offline = false,
                running = null,
                onDownload = {},
                failure = NetworkWork.Failure.ARCEP,
            )
        }
    }

    @Test
    fun `Couches 32, data not found, a line in the card and Réessayer`() {
        show(dark = false) { failures() }
        rule
            .onNodeWithText("Le fichier des antennes n'a pas pu être téléchargé. Réessayez plus tard.")
            .assertExists()
        rule
            .onNodeWithText("Les cartes de l'ARCEP n'ont pas pu être téléchargées. Réessayez plus tard.")
            .assertExists()
        rule.onAllNodesWithText("Réessayer").assertCountEquals(2)
        rule.onAllNodesWithText("Réessayer")[0].assertIsEnabled()
        render("code-couches32-echec-clair")
    }

    @Test
    @Config(qualifiers = "fr-rFR-w411dp-h900dp-night-xxhdpi")
    fun `Couches 32, in the dark theme at 130 percent`() {
        show(dark = true, fontScale = FONT_SCALE) { failures() }
        render("code-couches32-echec-sombre-130")
    }

    @Composable
    private fun titles() {
        BackBand(LAYER, "1re carte sur 2", {}, {})
        Spacer(Modifier.size(8.dp))
        BackBand(MAP, "Rando Hiver · 2e carte sur 3", {}, {})
        Spacer(Modifier.size(8.dp))
        zoneSheet(zone(ZONE, "null"))
    }

    @Test
    @Config(qualifiers = "fr-rFR-w360dp-h900dp-xxhdpi")
    fun `Couches 33, whole titles at 360 dp and 130 percent`() {
        show(dark = false, fontScale = FONT_SCALE) { titles() }
        rule.onNodeWithText(LAYER).assertExists()
        rule.onNodeWithText(ZONE).assertExists()
        render("code-couches33-titres-360-clair")
    }

    @Test
    @Config(qualifiers = "fr-rFR-w411dp-h900dp-night-xxhdpi")
    fun `Couches 33, whole titles at 411 dp and 130 percent, dark`() {
        show(dark = true, fontScale = FONT_SCALE) { titles() }
        render("code-couches33-titres-411-sombre")
    }

    @Test
    @Config(qualifiers = "fr-rFR-w411dp-h900dp-xxhdpi")
    fun `Couches 33, whole titles at 411 dp and 130 percent, light`() {
        show(dark = false, fontScale = FONT_SCALE) { titles() }
        render("code-couches33-titres-411-clair")
    }

    @Test
    @Config(qualifiers = "fr-rFR-w360dp-h900dp-night-xxhdpi")
    fun `Couches 33, whole titles at 360 dp and 130 percent, dark`() {
        show(dark = true, fontScale = FONT_SCALE) { titles() }
        render("code-couches33-titres-360-sombre")
    }

    private fun render(name: String) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(File(folder).apply { mkdirs() }, "$name.png")).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private companion object {
        const val FONT_SCALE = 1.3f
        const val LAYER = "Zones de quiétude de la faune"
        const val MAP = "Carte topographique IGN des Alpes du Nord"
        const val ZONE = "Réserve naturelle nationale de la Haute Chaîne du Jura"
    }
}
