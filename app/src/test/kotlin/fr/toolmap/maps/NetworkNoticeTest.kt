package fr.toolmap.maps

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.datalayers.ArcepDownloadNotice
import fr.toolmap.datalayers.ComputeHereNotice
import fr.toolmap.datalayers.NetworkFacts
import fr.toolmap.datalayers.NetworkSettingsPanel
import fr.toolmap.datalayers.NetworkWork
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.After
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

/**
 * « Calculer ici » in the sheet of the network layer and « Télécharger » in « Réseau affiché » (P41.12.6, spec § 3.5,
 * § 4.6; aperçus 04-fiche-reseau-calculer-ici and 04-reseau-affiche-arcep), in the light and dark themes.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w400dp-h900dp-xxhdpi")
class NetworkNoticeTest {
    @get:Rule
    val rule = createComposeRule()

    private val fixture = MapsPanelFixture(dataLayers = true)

    /** The screen of aperçu 04-fiche-reseau-calculer-ici, at Chamonix. */
    private val screen = LonLatBox(6.8632, 45.9190, 6.8756, 45.9284)

    @After
    fun tearDown() = fixture.close()

    private fun showSheet(dark: Boolean = false) {
        fixture.vm.addLayer(DataSet.NETWORK.sourceId)
        rule.setContent {
            ToolMapTheme(darkTheme = dark) {
                val state by fixture.vm.state.collectAsState()
                MapsRootPanel(
                    state = state,
                    maps = fixture.maps,
                    vm = fixture.vm,
                    actions = MapsRootActions({}, {}, {}, {}, visibleArea = { screen }),
                    currentZoom = 16.0,
                    maxHeight = 860.dp,
                )
            }
        }
        rule.onNodeWithText("Réseau mobile").performClick()
    }

    @Test
    fun `nothing computed here, the sheet offers Calculer ici with the weight of the elevations`() {
        showSheet()
        rule.onNodeWithText("Réseau pas encore calculé ici").assertExists()
        // In French, as on the phone: « 5,3 Mo », with a comma (formatBytes follows the language of the phone).
        rule
            .onNodeWithText(
                "Altitudes de l'écran et de 30\u00A0km autour : ≈\u00A05,3\u00A0Mo, effacées après le calcul.",
            )
            .assertExists()
        rule.onNodeWithText("Auto · pas encore calculé ici · ", substring = true).assertExists()
        render("code-04-fiche-reseau-calculer-ici")
        // Without the file of the antennas (the test reaches no service), the computation stops and the card says
        // so, with « Réessayer » (choice Couches 32 a).
        rule.onNodeWithText("Calculer ici").assertIsEnabled().performClick()
        rule.waitUntil(TIMEOUT) { fixture.vm.networkWork.state.value.let { it.running == null && it.generation == 1L } }
        kotlin.test.assertEquals(NetworkWork.Failure.ANTENNAS, fixture.vm.networkWork.state.value.failure)
        rule
            .onNodeWithText("Le fichier des antennes n'a pas pu être téléchargé. Réessayez plus tard.")
            .assertExists()
        rule.onNodeWithText("Réessayer").assertIsEnabled()
    }

    @Test
    fun `the screen made anew, the card comes back once the map is ready`() {
        // After a change of theme the map screen is made anew: its actions are remembered once, the map not ready yet,
        // so the area is unknown until it is (essai de 159c1258).
        fixture.vm.addLayer(DataSet.NETWORK.sourceId)
        var ready by mutableStateOf(false)
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                val state by fixture.vm.state.collectAsState()
                val actions =
                    remember {
                        MapsRootActions(
                            {},
                            {},
                            {},
                            {},
                            visibleArea = { screen.takeIf { ready } },
                            mapReady = { ready },
                        )
                    }
                MapsRootPanel(
                    state = state,
                    maps = fixture.maps,
                    vm = fixture.vm,
                    actions = actions,
                    currentZoom = 16.0,
                    maxHeight = 860.dp,
                )
            }
        }
        rule.onNodeWithText("Réseau mobile").performClick()
        rule.onNodeWithText("Réseau pas encore calculé ici").assertDoesNotExist()
        ready = true
        rule.onNodeWithText("Réseau pas encore calculé ici").assertExists()
        rule.onNodeWithText("Calculer ici").assertIsEnabled()
    }

    @Test
    fun `offline, Calculer ici is greyed`() {
        fixture.vm.setOffline(true)
        showSheet()
        rule.onNodeWithText("Calculer ici").assertIsNotEnabled()
        render("code-04-fiche-reseau-hors-ligne")
    }

    @Test
    fun `without a network on the phone, Calculer ici is greyed too`() {
        fixture.deviceOnline.value = false
        showSheet()
        rule.onNodeWithText("Calculer ici").assertIsNotEnabled()
        // Back on a network: it can be asked again.
        fixture.deviceOnline.value = true
        rule.waitUntil(TIMEOUT) { !fixture.vm.networkWork.offlineMode.value }
        rule.onNodeWithText("Calculer ici").assertIsEnabled()
    }

    @Test
    fun `in the ARCEP mode without a map here, Réseau affiché offers Télécharger`() {
        var asked = 0
        showPanel(dark = false) { asked++ }
        rule.onNodeWithText("Pas de carte de l'ARCEP ici").assertExists()
        rule
            .onNodeWithText(
                "Elle s'enregistre avec les zones hors ligne ; pour cet écran : 1\u00A0tuile, ≈\u00A040\u00A0Ko.",
            )
            .assertExists()
        rule.onNodeWithText("Télécharger").performClick()
        assertEquals(1, asked)
        render("code-04-reseau-affiche-arcep")
    }

    @Test
    @Config(qualifiers = "fr-rFR-w400dp-h900dp-night-xxhdpi")
    fun dark() {
        showPanel(dark = true) {}
        rule.onNodeWithText("Télécharger").assertExists()
        render("sombre-04-reseau-affiche-arcep")
    }

    @Test
    @Config(qualifiers = "fr-rFR-w400dp-h900dp-night-xxhdpi")
    fun darkSheet() {
        showSheet(dark = true)
        rule.onNodeWithText("Calculer ici").assertExists()
        render("sombre-04-fiche-reseau-calculer-ici")
    }

    @Test
    fun `while it computes, the button waits and a bar says how far it is`() {
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                Box(Modifier.background(MaterialTheme.colorScheme.surface).padding(12.dp)) {
                    ComputeHereNotice(
                        bytes = 5_291_000L,
                        offline = false,
                        running = NetworkWork.Running(NetworkWork.Kind.COMPUTE, done = 1, total = 3),
                        onCompute = {},
                    )
                }
            }
        }
        rule.onNodeWithText("Calculer ici").assertIsNotEnabled()
        render("code-04-calcul-en-cours")
    }

    private fun showPanel(
        dark: Boolean,
        onDownload: () -> Unit,
    ) {
        rule.setContent {
            ToolMapTheme(darkTheme = dark) {
                Column(Modifier.background(MaterialTheme.colorScheme.surface)) {
                    Box(Modifier.fillMaxWidth()) {
                        NetworkSettingsPanel(
                            params = DataParams.EMPTY.with(NetworkParams.MODE, NetworkParams.Mode.ARCEP.key),
                            sim = NetworkParams.Operator.FREE,
                            facts = NetworkFacts(arcepDate = LocalDate.of(2026, 6, 30)),
                            onParams = {},
                            onClose = {},
                            arcepNotice = {
                                ArcepDownloadNotice(
                                    tiles = 1,
                                    bytes = 40_000L,
                                    offline = false,
                                    running = null as NetworkWork.Running?,
                                    onDownload = onDownload,
                                )
                            },
                        )
                    }
                }
            }
        }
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
        const val TIMEOUT = 10_000L
    }
}
