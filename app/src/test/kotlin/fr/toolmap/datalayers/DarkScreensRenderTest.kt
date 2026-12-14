package fr.toolmap.datalayers

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.LegendKind
import fr.toolmap.core.datalayer.LegendSection
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.maps.AreaSelection
import fr.toolmap.core.network.AntennaFile
import fr.toolmap.core.quiet.BiodivSportsParser
import fr.toolmap.core.quiet.QuietPractice
import fr.toolmap.data.datasets.QuietAreaFigures
import fr.toolmap.draw.QuietPass
import fr.toolmap.draw.RouteQuiet
import fr.toolmap.draw.RouteQuietCard
import fr.toolmap.maps.DataAreaFigures
import fr.toolmap.maps.DataAreaRow
import fr.toolmap.maps.SaveAreaUi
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
import java.time.ZoneId

/**
 * The screens of the data layers in the dark theme and with a font scale of 1.3 (demande de la session maître du
 * 2026-12-14 : contraste AA en clair et en sombre, `docs/plan-design-2026-10.md` § 3; textes coupés). Each test
 * checks that its texts are there; the renders are written on request (-Ptoolmap.renders=<folder>) to be looked at.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w400dp-h900dp-night-xxhdpi")
class DarkScreensRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private val day = LocalDate.of(2026, 12, 3)

    private fun show(content: @Composable () -> Unit) {
        rule.setContent {
            ToolMapTheme(darkTheme = true) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, FONT_SCALE)) {
                    // A surface, as the bottom sheet gives its content: the texts take its colour.
                    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Column(Modifier.fillMaxWidth()) { content() }
                    }
                }
            }
        }
    }

    @Test
    fun networkPanel() {
        show {
            NetworkSettingsPanel(
                params = DataParams.EMPTY,
                sim = NetworkParams.Operator.FREE,
                facts = NetworkFacts(computedHere = true, antennasDate = day),
                onParams = {},
                onClose = {},
            )
        }
        rule.onNodeWithText("Réseau affiché").assertExists()
        render("dark-04-reseau-affiche")
        rule.onNodeWithText("Free · votre carte SIM").performClick()
        render("dark-04-reseau-operateur")
    }

    @Test
    fun legend() {
        show {
            LegendPanel(
                sections =
                    listOf(
                        LegendSection("reseau", LegendKind.NETWORK, DataParams.EMPTY),
                        LegendSection("quietude", LegendKind.QUIET_ZONES, DataParams.EMPTY),
                    ),
                favoriteName = null,
                facts =
                    LegendFacts(
                        antennasDate = day,
                        networkHere = true,
                        quietDate = day,
                        sim = NetworkParams.Operator.FREE,
                    ),
                onClose = {},
            )
        }
        rule.onNodeWithText("Légende").assertExists()
        render("dark-legende")
    }

    @Test
    fun antennaSheet() {
        val site =
            AntennaFile.site(
                "1722557\t45.87944\t6.88722\t21\tAiguille du Midi\t" +
                    "free|2024-05-31|5G NR 3500/200.240.340,LTE 700/200.240.340;" +
                    "sfr|2017-07-18|GSM 900/200,UMTS 2100/240,LTE 800/340,5G NR 3500/200",
            )!!
        show {
            AntennaSheetContent(
                site = site,
                text = antennaText(site, NetworkParams.Operator.FREE, day),
                from = 45.92522 to 6.86890,
                onGoTo = {},
                onWatch = {},
                onCreateWaypoint = {},
            )
        }
        rule.onNodeWithText("Créer un waypoint").assertExists()
        render("dark-06-fiche-antenne")
    }

    @Test
    fun quietZoneSheet() {
        val zone =
            BiodivSportsParser.parseZone(
                """{"type":"Feature","id":101,"geometry":{"type":"Polygon","coordinates":[[[6.86,45.92],""" +
                    """[6.88,45.92],[6.88,45.94],[6.86,45.94],[6.86,45.92]]]},"properties":{"name":"Tétras-lyre",""" +
                    """"description":"<p>Restez sur les itinéraires balisés.</p>",""" +
                    """"period":[true,true,true,true,true,true,false,false,false,false,false,true],""" +
                    """"practices":[2,3],"species_id":7,"structure":"LPO Auvergne-Rhône-Alpes",""" +
                    """"info_url":"https://biodiv-sports.fr/zone/101","rules":[],""" +
                    """"update_datetime":"2025-10-02T08:00:00Z"}}""",
            )
        show {
            QuietZoneSheetContent(
                zone,
                QuietZoneFacts(12, mapOf(2 to "Ski de rando", 3 to "Raquettes"), day, 45.93 to 6.80),
            ) {}
        }
        rule.onNodeWithText("Tétras-lyre").assertExists()
        render("dark-08-fiche-zone")
    }

    @Test
    fun quietPanel() {
        show {
            QuietSettingsPanel(
                params = DataParams.EMPTY,
                practices = listOf(QuietPractice(1, "Randonnée"), QuietPractice(2, "Ski de rando")),
                dataDate = day,
                onParams = {},
                onClose = {},
                currentMonth = 12,
            )
        }
        rule.onNodeWithText("Zones affichées").assertExists()
        render("dark-08-zones-affichees")
    }

    @Test
    fun routeCards() {
        val chamois = QuietPass("Chamois", 3, 378.0)
        show {
            RouteQuietCard(
                RouteQuiet(crossed = listOf(chamois), frame = LonLatBox(5.9, 45.4, 6.0, 45.5)),
                routing = true,
                onAvoid = {},
                onShow = {},
            )
            RouteQuietCard(
                RouteQuiet(
                    avoided = listOf("Chamois"),
                    detourMeters = 318.0,
                    detourMillis = 300_000L,
                ),
                false,
                {
                },
                {},
            )
            RouteQuietCard(
                RouteQuiet(crossed = listOf(chamois), rules = listOf(QuietPass("Réserve naturelle", null, 756.0))),
                false,
                {},
                {},
            )
        }
        render("dark-09-itineraire")
    }

    @Test
    fun saveAreaData() {
        val time = day.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val ui =
            SaveAreaUi(
                selection = AreaSelection(6.85, 45.91, 6.89, 45.94),
                rows = emptyList(),
                maxZoom = 16,
                sliderMax = 18,
                dataRows = listOf(DataAreaRow(DataSet.QUIET_ZONES, "Zones de quiétude de la faune")),
                dataFigures =
                    mapOf(
                        DataSet.QUIET_ZONES to
                            DataAreaFigures.Quiet(QuietAreaFigures(zones = 4, bytes = 9_000, dataTime = time)),
                    ),
            )
        show { SaveAreaData(ui) { _, _ -> } }
        rule.onNodeWithText("Données").assertExists()
        rule.onNodeWithText("Données").performClick()
        render("dark-10-enregistrer-zone")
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
    }
}
