package fr.toolmap.map

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.LegendKind
import fr.toolmap.core.datalayer.LegendSection
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.maps.AreaSelection
import fr.toolmap.core.print.PrintArea
import fr.toolmap.core.print.PrintPlanner
import fr.toolmap.core.print.PrintTemplate
import fr.toolmap.core.quiet.QuietPractice
import fr.toolmap.core.source.BuiltinSources
import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.core.track.PhotoSource
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.core.zone.CountryNames
import fr.toolmap.core.zone.ZoneCondition
import fr.toolmap.core.zone.ZoneKind
import fr.toolmap.data.storage.AreaFigures
import fr.toolmap.datalayers.LegendFacts
import fr.toolmap.datalayers.LegendPanel
import fr.toolmap.datalayers.NetworkFacts
import fr.toolmap.datalayers.NetworkSettingsPanel
import fr.toolmap.datalayers.QuietSettingsPanel
import fr.toolmap.maps.DisplayConditionsPanel
import fr.toolmap.maps.LayerZoneSheet
import fr.toolmap.maps.PurgeAreaPanel
import fr.toolmap.maps.PurgeAreaUi
import fr.toolmap.maps.PurgeRow
import fr.toolmap.photos.PhotoDirectionPanel
import fr.toolmap.photos.PhotoImages
import fr.toolmap.print.PrintActions
import fr.toolmap.print.PrintConfirmSheet
import fr.toolmap.print.PrintStage
import fr.toolmap.print.PrintUi
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The panels that let the map show reduce to their band (question 9 of the test version, answer A, « les douze »,
 * 2026-12-15; images `docs/previews/p41-integration/img/reduire-bandes-*.png`): ⌄ between « ? » and ✕ reduces, the
 * band then says the state that matters, « ? » goes; ⌃ or a touch on the band opens it again.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class PanelFoldTest {
    @get:Rule
    val rule = createComposeRule()

    private val locale = Locale.getDefault()
    private var folded by mutableStateOf(false)
    private val fold get() = PanelFold(folded, { folded = it })

    @Before
    fun setUp() {
        Locale.setDefault(Locale.FRANCE)
        PhotoImages.testImages = { null }
    }

    @After
    fun tearDown() {
        Locale.setDefault(locale)
        PhotoImages.testImages = null
    }

    @Test
    fun `the legend reduces to its band, which keeps its words, and opens again`() {
        show {
            LegendPanel(
                sections = listOf(LegendSection("network", LegendKind.NETWORK, DataParams.EMPTY)),
                favoriteName = null,
                facts = LegendFacts(networkHere = true, sim = NetworkParams.Operator.FREE, month = 12),
                onClose = {},
                fold = fold,
            )
        }
        rule.onNodeWithText("Réseau Free · appels et SMS").assertExistsOnce()
        rule.onNodeWithContentDescription(FOLD).performClick()
        rule.onAllNodesWithText("Réseau Free · appels et SMS").assertCountEquals(0)
        rule.onNodeWithText("1 calque de données").assertExistsOnce()
        // A touch on the band opens it again, as ⌃ does.
        rule.onNodeWithText("Légende").performClick()
        rule.onNodeWithText("Réseau Free · appels et SMS").assertExistsOnce()
        rule.onNodeWithContentDescription(FOLD).assertExistsOnce()
    }

    @Test
    fun `Réseau affiché reduced says what is shown, as the legend's title`() {
        folded = true
        show {
            NetworkSettingsPanel(
                params = DataParams.EMPTY,
                sim = NetworkParams.Operator.FREE,
                facts = NetworkFacts(computedHere = true, antennasDate = LocalDate.of(2026, 12, 3)),
                onParams = {},
                onClose = {},
                fold = fold,
            )
        }
        rule.onNodeWithText("Réseau Free · appels et SMS").assertExistsOnce()
        rule.onAllNodesWithText("Mode").assertCountEquals(0)
        rule.onNodeWithContentDescription(UNFOLD).performClick()
        assertEquals(false, folded)
        rule.onNodeWithText("Réseau mobile").assertExistsOnce()
    }

    @Test
    fun `Conditions d'affichage reduced says the layer and its conditions`() {
        folded = true
        show {
            DisplayConditionsPanel(
                layer =
                    LayerConfig(
                        id = "slopes",
                        sourceId = "osm",
                        displayMinZoom = 13,
                        displayMinSlope = 30,
                        displayAspects = TerrainMask.N or TerrainMask.NE or TerrainMask.E,
                    ),
                name = "OpenStreetMap",
                currentZoom = 14.0,
                centerElevation = null,
                centerTerrain = null,
                onZoomRange = { _, _ -> },
                onElevationRange = { _, _, _ -> },
                onSlopeRange = { _, _ -> },
                onAspects = {},
                onClose = {},
                fold = fold,
            )
        }
        rule.onNodeWithText("OpenStreetMap · À partir du zoom 13 · pentes dès 30° · N à E").assertExistsOnce()
        rule.onAllNodesWithText("Zoom").assertCountEquals(0)
    }

    @Test
    fun `Zone du calque reduced says the zone, and keeps its arrow back`() {
        folded = true
        var back = 0
        show {
            LayerZoneSheet(
                zone = ZoneCondition(ZoneKind.COUNTRY, listOf("FRA", "CHE")),
                name = "OpenStreetMap",
                countries = listOf("FRA", "CHE", "ITA"),
                countryNames = CountryNames(),
                sketchZones = emptyList(),
                onZone = {},
                onBack = { back++ },
                onClose = {},
                fold = fold,
            )
        }
        rule.onNodeWithText("OpenStreetMap · France, Suisse").assertExistsOnce()
        rule.onAllNodesWithText("Dedans").assertCountEquals(0)
        rule.onNodeWithContentDescription("Retour").performClick()
        assertEquals(1, back)
    }

    @Test
    fun `Effacer une zone reduced says what the frame holds, without its help`() {
        show {
            PurgeAreaPanel(
                ui =
                    PurgeAreaUi(
                        selection = AreaSelection(5.9, 45.4, 6.0, 45.5),
                        rows = listOf(PurgeRow("osm", "OpenStreetMap", 1, true, setOf(14), AreaFigures(36, 1_048_576))),
                        zooms = 13..17,
                        zoomFloor = 0,
                        zoomCeiling = 20,
                        figures = AreaFigures(36, 1_048_576),
                    ),
                freeBytes = null,
                onZooms = {},
                onChecked = { _, _ -> },
                onErase = {},
                onClose = {},
                onHelp = {},
                fold = fold,
            )
        }
        rule.onNodeWithContentDescription(HELP).assertExistsOnce()
        rule.onNodeWithContentDescription(FOLD).performClick()
        rule.onNodeWithText("1,0 Mo · 36 tuiles à effacer").assertExistsOnce()
        rule.onAllNodesWithContentDescription(HELP).assertCountEquals(0)
        rule.onAllNodesWithText("Effacer la zone").assertCountEquals(0)
    }

    @Test
    fun `Direction de la photo reduced says the bearing and where it comes from`() {
        folded = true
        show {
            PhotoDirectionPanel(
                photo = WaypointPhoto(id = 1, waypointId = 7, order = 0, source = PhotoSource.PHONE_CAMERA),
                bearingDeg = 45.0,
                onKeep = {},
                onClose = {},
                onHelp = {},
                fold = fold,
            )
        }
        rule.onNodeWithText("45° NE · suit la boussole du téléphone").assertExistsOnce()
        rule.onAllNodesWithContentDescription(HELP).assertCountEquals(0)
    }

    @Test
    fun `a tool panel keeps its band words reduced, and its chevron sits before the close button`() {
        show {
            ToolPanel(title = "Mesure", maxHeight = 600.dp, subtitle = "3 points · 2,83 km", onClose = {
            }, fold = fold) {
                androidx.compose.material3.Text("Distance")
            }
        }
        val chevron = rule.onNodeWithContentDescription(FOLD).fetchSemanticsNode().boundsInRoot
        val close = rule.onNodeWithContentDescription("Fermer").fetchSemanticsNode().boundsInRoot
        assertEquals(true, chevron.right <= close.left, "⌄ before ✕")
        rule.onNodeWithContentDescription(FOLD).performClick()
        rule.onAllNodesWithText("Distance").assertCountEquals(0)
        rule.onNodeWithText("3 points · 2,83 km").assertExistsOnce()
    }

    // --- Opened again as it was: same tab, same scroll, same parts unfolded (answer 9 a; essai 19 of the 0.4.1212,
    // 2026-12-16: « Imprimer à l'échelle » came back at the top, « Enregistrer une zone » with « Données » folded).

    @Test
    fun `Imprimer à l'échelle opens again where it was scrolled, by ⌃ as by its band`() {
        val template = PrintTemplate()
        val sources = BuiltinSources.load().associateBy { it.id }
        val stack = listOf(LayerConfig("l1", "ign-maps"))
        val plan = PrintPlanner.plan(template, PrintArea(45.0, 6.0), stack, sources::get)
        show {
            PrintConfirmSheet(
                ui = PrintUi(stage = PrintStage.CONFIRM, template = template, plan = plan, missingTiles = 0),
                actions = PrintActions({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}),
                maxHeight = 420.dp,
                fold = fold,
            )
        }
        val scrolled = scrollTheList()
        foldAndOpen()
        assertEquals(scrolled, scrolled(), "opened again by ⌃ where it was")
        rule.onNodeWithContentDescription(FOLD).performClick()
        rule.onNodeWithText("Imprimer à l'échelle").performClick()
        rule.waitForIdle()
        assertEquals(scrolled, scrolled(), "opened again by its band where it was")
    }

    @Test
    fun `a tool panel opens again where it was scrolled`() {
        show {
            ToolPanel(title = "Mesure", maxHeight = 300.dp, subtitle = "3 points · 2,83 km", onClose = {
            }, fold = fold) {
                repeat(LINES) { androidx.compose.material3.Text("Ligne $it") }
            }
        }
        val scrolled = scrollTheList()
        foldAndOpen()
        assertEquals(scrolled, scrolled())
    }

    @Test
    fun `the legend opens again where it was scrolled`() {
        show {
            Box(Modifier.height(SHORT)) {
                LegendPanel(
                    sections =
                        listOf(
                            LegendSection("quiet", LegendKind.QUIET_ZONES, DataParams.EMPTY),
                            LegendSection("network", LegendKind.NETWORK, DataParams.EMPTY),
                        ),
                    favoriteName = null,
                    facts =
                        LegendFacts(
                            networkHere = true,
                            quietDate = LocalDate.of(2026, 12, 8),
                            sim = NetworkParams.Operator.FREE,
                            month = 12,
                        ),
                    onClose = {},
                    fold = fold,
                )
            }
        }
        val scrolled = scrollTheList()
        foldAndOpen()
        assertEquals(scrolled, scrolled())
    }

    @Test
    fun `Réseau affiché opens again where it was scrolled`() {
        show {
            Box(Modifier.height(SHORT)) {
                NetworkSettingsPanel(
                    params = DataParams.EMPTY,
                    sim = NetworkParams.Operator.FREE,
                    facts = NetworkFacts(computedHere = true, antennasDate = LocalDate.of(2026, 12, 3)),
                    onParams = {},
                    onClose = {},
                    fold = fold,
                )
            }
        }
        val scrolled = scrollTheList()
        foldAndOpen()
        assertEquals(scrolled, scrolled())
    }

    @Test
    fun `Zones affichées opens again where it was scrolled`() {
        show {
            Box(Modifier.height(SHORT)) {
                QuietSettingsPanel(
                    params = DataParams.EMPTY,
                    practices = listOf(QuietPractice(1, "Randonnée"), QuietPractice(2, "Ski de rando")),
                    dataDate = LocalDate.of(2026, 12, 8),
                    onParams = {},
                    onClose = {},
                    currentMonth = 12,
                    fold = fold,
                )
            }
        }
        val scrolled = scrollTheList()
        foldAndOpen()
        assertEquals(scrolled, scrolled())
    }

    @Test
    fun `Conditions d'affichage opens again where it was scrolled`() {
        show {
            Box(Modifier.height(SHORT)) {
                DisplayConditionsPanel(
                    layer = LayerConfig(id = "slopes", sourceId = "osm", displayMinZoom = 13, displayMinSlope = 30),
                    name = "OpenStreetMap",
                    currentZoom = 14.0,
                    centerElevation = null,
                    centerTerrain = null,
                    onZoomRange = { _, _ -> },
                    onElevationRange = { _, _, _ -> },
                    onSlopeRange = { _, _ -> },
                    onAspects = {},
                    onClose = {},
                    fold = fold,
                )
            }
        }
        val scrolled = scrollTheList()
        foldAndOpen()
        assertEquals(scrolled, scrolled())
    }

    @Test
    fun `Zone du calque opens again with the search typed`() {
        show {
            LayerZoneSheet(
                zone = ZoneCondition(ZoneKind.COUNTRY, listOf("FRA", "CHE")),
                name = "OpenStreetMap",
                countries = listOf("FRA", "CHE", "ITA"),
                countryNames = CountryNames(),
                sketchZones = emptyList(),
                onZone = {},
                onBack = {},
                onClose = {},
                fold = fold,
            )
        }
        rule.onNode(hasSetTextAction()).performTextInput("ita")
        rule.onAllNodesWithText("Suisse").assertCountEquals(0)
        foldAndOpen()
        rule.onNodeWithText("ita").assertExists()
        rule.onNodeWithText("Italie").assertExists()
        rule.onAllNodesWithText("Suisse").assertCountEquals(0)
    }

    @Test
    fun `Effacer une zone opens again with its maps unfolded where they were scrolled`() {
        show {
            PurgeAreaPanel(
                ui =
                    PurgeAreaUi(
                        selection = AreaSelection(5.9, 45.4, 6.0, 45.5),
                        rows =
                            (1..ROWS).map {
                                PurgeRow("map$it", "Carte $it", 1, true, setOf(14), AreaFigures(36, 1_048_576))
                            },
                        zooms = 13..17,
                        zoomFloor = 0,
                        zoomCeiling = 20,
                        figures = AreaFigures(36 * ROWS.toLong(), 1_048_576L * ROWS),
                    ),
                freeBytes = null,
                onZooms = {},
                onChecked = { _, _ -> },
                onErase = {},
                onClose = {},
                onHelp = {},
                fold = fold,
            )
        }
        rule.onNodeWithText("Cartes").performClick()
        val scrolled = scrollTheList()
        foldAndOpen()
        assertEquals(scrolled, scrolled())
        rule.onNodeWithText("Carte 1").assertExists()
    }

    /** The one list of the panel that scrolls up and down. */
    private val list = SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)

    /** How far that list is scrolled, in pixels. */
    private fun scrolled(): Float =
        rule.onNode(list).fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()

    /** Scrolls the list down as a finger would, and says how far. */
    private fun scrollTheList(): Float {
        rule.onNode(list).performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, SCROLL_PX) }
        rule.waitForIdle()
        return scrolled().also { assertTrue(it > 0f, "the list is scrolled") }
    }

    /** ⌄ then ⌃: reduced to its band, then opened again. */
    private fun foldAndOpen() {
        rule.onNodeWithContentDescription(FOLD).performClick()
        rule.onNodeWithContentDescription(UNFOLD).performClick()
        rule.waitForIdle()
    }

    private fun show(content: @Composable () -> Unit) {
        rule.setContent { ToolMapTheme { content() } }
        rule.waitForIdle()
    }

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.assertExistsOnce() = assertExists()

    private companion object {
        const val FOLD = "Réduire le panneau"
        const val UNFOLD = "Rouvrir le panneau"
        const val HELP = "Aide et à propos"
        const val SCROLL_PX = 150f
        const val LINES = 30
        const val ROWS = 8
        val SHORT = 170.dp
    }
}
