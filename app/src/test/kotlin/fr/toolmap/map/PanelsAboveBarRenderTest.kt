package fr.toolmap.map

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.LegendKind
import fr.toolmap.core.datalayer.LegendSection
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.quiet.QuietPractice
import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.core.terrain.TerrainPoint
import fr.toolmap.core.zone.CountryNames
import fr.toolmap.datalayers.LegendFacts
import fr.toolmap.datalayers.LegendPanel
import fr.toolmap.datalayers.NetworkFacts
import fr.toolmap.datalayers.NetworkSettingsPanel
import fr.toolmap.datalayers.QuietSettingsPanel
import fr.toolmap.maps.DisplayConditionsPanel
import fr.toolmap.maps.LayerZoneSheet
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
import kotlin.test.assertTrue

/**
 * The panels of the map against the bar of the four menus (rule of the user, 2026-12-14): before, the panel at the
 * bottom edge and the bar lifted above it (0.4.1204); now, the bar at the bottom and the panel above it, framed as the
 * panels of the bar ([aboveBarPanel]). The bar and the panels are the app's own, on a phone of 411 × 914 dp; the five
 * panels of the map also in the dark theme with a text 1.3 times larger, as on the phone of the user (request of the
 * master session, 2026-12-14). With `-Ptoolmap.renders=<folder>`, the images for the comparison on the emulator.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class PanelsAboveBarRenderTest {
    @get:Rule
    val rule = createComposeRule()

    /** The two data layers of the capture of the user: the network and the quiet zones (no real place). */
    private val sections =
        listOf(
            LegendSection("quiet", LegendKind.QUIET_ZONES, DataParams.EMPTY),
            LegendSection("network", LegendKind.NETWORK, DataParams.EMPTY),
        )

    private val facts =
        LegendFacts(
            antennasDate = LocalDate.of(2026, 12, 3),
            networkHere = true,
            quietDate = LocalDate.of(2026, 12, 8),
            sim = NetworkParams.Operator.FREE,
            month = 12,
        )

    private val network = NetworkFacts(computedHere = true, antennasDate = LocalDate.of(2026, 12, 3))

    @Test
    fun `the legend opens above the bar, which stays at the bottom`() {
        show(above = true) { legend(it) }
        assertAboveBar()
        renderTo("barre-legende-apres")
    }

    @Test
    fun `the legend under the bar, as in 0_4_1204`() {
        show(above = false) { legend(it) }
        renderTo("barre-legende-avant")
    }

    @Test
    fun `« Réseau affiché » opens above the bar, which stays at the bottom`() {
        show(above = true) { networkPanel(it) }
        assertAboveBar()
        renderTo("barre-reseau-apres")
    }

    @Test
    fun `« Réseau affiché » under the bar, as in 0_4_1204`() {
        show(above = false) { networkPanel(it) }
        renderTo("barre-reseau-avant")
    }

    @Test
    fun `dark, text 1_3 times larger, the legend stays above the bar`() = large("legende") { legend(it) }

    @Test
    fun `dark, text 1_3 times larger, « Réseau affiché » stays above the bar`() = large("reseau") { networkPanel(it) }

    @Test
    fun `dark, text 1_3 times larger, « Zones affichées » stays above the bar`() = large("quietude") { quietPanel(it) }

    @Test
    fun `dark, text 1_3 times larger, the display conditions stay above the bar`() =
        large("conditions") { conditionsPanel(it) }

    @Test
    fun `dark, text 1_3 times larger, « Zone du calque » stays above the bar`() = large("zone") { zonePanel(it) }

    /** The phone of the user: the dark theme, the text 1.3 times larger; the panel still above the bar. */
    private fun large(
        name: String,
        panel: @Composable (Modifier) -> Unit,
    ) {
        show(above = true, dark = true, fontScale = LARGE_TEXT, panel = panel)
        assertAboveBar()
        renderTo("barre-$name-sombre-130")
    }

    @Composable
    private fun legend(modifier: Modifier) {
        LegendPanel(sections, null, facts, onClose = {}, modifier = modifier)
    }

    @Composable
    private fun quietPanel(modifier: Modifier) {
        QuietSettingsPanel(
            params = DataParams.EMPTY,
            practices = listOf(QuietPractice(1, "Randonnée"), QuietPractice(2, "Ski de rando")),
            dataDate = LocalDate.of(2026, 12, 8),
            onParams = {},
            onClose = {},
            modifier = modifier,
            currentMonth = 12,
        )
    }

    @Composable
    private fun conditionsPanel(modifier: Modifier) {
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
            centerElevation = 1854.0,
            centerTerrain = TerrainPoint(35, TerrainMask.SW),
            onZoomRange = { _, _ -> },
            onElevationRange = { _, _, _ -> },
            onSlopeRange = { _, _ -> },
            onAspects = {},
            onClose = {},
            modifier = modifier,
        )
    }

    @Composable
    private fun zonePanel(modifier: Modifier) {
        LayerZoneSheet(
            zone = null,
            name = "OpenStreetMap",
            countries = listOf("FRA", "CHE", "ITA", "AUT", "DEU"),
            countryNames = CountryNames(),
            sketchZones = emptyList(),
            onZone = {},
            onBack = {},
            onClose = {},
            modifier = modifier,
        )
    }

    @Composable
    private fun networkPanel(modifier: Modifier) {
        NetworkSettingsPanel(
            params = DataParams.EMPTY,
            sim = NetworkParams.Operator.FREE,
            facts = network,
            onParams = {},
            onClose = {},
            modifier = modifier,
        )
    }

    private var barTop = 0f
    private var barBottom = 0f
    private var panelBottom = 0f
    private var rootHeight = 0f

    /**
     * The map screen's bottom: the chrome 12 dp from the edges, the bar bleeding to them, the panel [above] it or not;
     * in the [dark] theme or not, the text [fontScale] times larger.
     */
    private fun show(
        above: Boolean,
        dark: Boolean = false,
        fontScale: Float = 1f,
        panel: @Composable (Modifier) -> Unit,
    ) {
        rule.setContent {
            ToolMapTheme(darkTheme = dark) {
                val screen = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(screen.density, fontScale)) {
                    MapBottom(above, panel)
                }
            }
        }
        rule.waitForIdle()
    }

    @Composable
    private fun MapBottom(
        above: Boolean,
        panel: @Composable (Modifier) -> Unit,
    ) {
        var barHeight by remember { mutableIntStateOf(0) }
        var panelHeight by remember { mutableIntStateOf(0) }
        val density = LocalDensity.current
        val barDp = with(density) { barHeight.toDp() }
        val panelDp = with(density) { panelHeight.toDp() }
        Box(
            Modifier.fillMaxSize().background(MAP).onGloballyPositioned {
                rootHeight = it.size.height.toFloat()
            },
        ) {
            Box(Modifier.fillMaxSize().padding(12.dp)) {
                MapBottomChrome(
                    attribution = {},
                    bar = {
                        Bar(
                            bleedBottom = if (above) 12.dp else 0.dp,
                            modifier =
                                Modifier.onSizeChanged { barHeight = it.height }.onGloballyPositioned {
                                    barTop = it.boundsInRoot().top
                                    barBottom = it.boundsInRoot().bottom
                                },
                        )
                    },
                    end = {},
                    modifier = Modifier.padding(bottom = if (above) 0.dp else panelDp),
                    lift = { if (above) panelDp + 12.dp else 0.dp },
                )
            }
            val place =
                if (above) {
                    Modifier.align(Alignment.BottomCenter).aboveBarPanel(
                        bottom = barDp + 12.dp,
                        maxHeight = 914.dp - barDp - 96.dp,
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                } else {
                    Modifier.align(Alignment.BottomCenter)
                }
            panel(
                place.testTag("panel").onSizeChanged { panelHeight = it.height }.onGloballyPositioned {
                    panelBottom = it.boundsInRoot().bottom
                },
            )
        }
    }

    @Composable
    private fun Bar(
        bleedBottom: Dp,
        modifier: Modifier,
    ) {
        MapBottomBar(
            locationMode = LocationMode.FREE,
            tracksOpen = false,
            positionOpen = false,
            onMenu = {},
            onMaps = {},
            onTracks = {},
            onPosition = {},
            onPositionLongPress = {},
            bottomBleed = bleedBottom,
            modifier = modifier.bleed(start = 12.dp, end = 12.dp, bottom = bleedBottom),
        )
    }

    /** The bar at the bottom of the screen (12 dp of chrome margin, its colour bleeding under it), the panel above it. */
    private fun assertAboveBar() {
        val px = 2f // xhdpi
        assertTrue(barBottom >= rootHeight - 12 * px - 1, "the bar moved: its bottom at $barBottom of $rootHeight")
        assertTrue(
            panelBottom <= barTop - 12 * px + 1,
            "the panel ends at $panelBottom, under the top of the bar $barTop",
        )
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

private val MAP = Color(0xFFE4EBCF)

/** The text size of the phone of the user (Android's font scale), against 1 on the emulator. */
private const val LARGE_TEXT = 1.3f
