package fr.toolmap.maps

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.printToString
import androidx.compose.ui.unit.dp
import fr.toolmap.core.datalayer.DataGrid
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.data.datasets.QuietZoneStore
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * The age of the data of « Zones affichées » (P41.12.6, spec § 6, aperçus 21-mise-a-jour-6-mois and
 * 21-hors-ligne-pas-de-donnees): past 6 months, the date in red with its age and « Mettre à jour », greyed offline;
 * offline without data, « Pas de données ici : enregistrez la zone ».
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w400dp-h900dp-xxhdpi")
class DataAgeRowTest {
    @get:Rule
    val rule = createComposeRule()

    private val fixture = MapsPanelFixture(dataLayers = true)
    private val screen = LonLatBox(6.8632, 45.9190, 6.8756, 45.9284)

    @After
    fun tearDown() {
        rule.waitForIdle()
        fixture.close()
    }

    private fun show() {
        // The store of the zones opens in its folder (read off the main thread while the test runs).
        File(fixture.root, "datasets").mkdirs()
        fixture.vm.addLayer(DataSet.QUIET_ZONES.sourceId)
        rule.setContent {
            ToolMapTheme {
                val state by fixture.vm.state.collectAsState()
                MapsRootPanel(
                    state = state,
                    maps = fixture.maps,
                    vm = fixture.vm,
                    actions = MapsRootActions({}, {}, {}, {}, visibleArea = { screen }),
                    currentZoom = 14.0,
                    maxHeight = 860.dp,
                )
            }
        }
        // The sheet of the layer holds « Zones affichées ».
        rule.onNodeWithText("Zones de quiétude de la faune").performClick()
    }

    /** The cell under the camera, asked on [day]. */
    private fun asked(day: LocalDate) {
        val camera = fixture.vm.state.value.camera
        val store = QuietZoneStore(File(File(fixture.root, "datasets"), QuietZoneStore.FILE))
        val time = day.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 12 * 3_600_000L
        store.putCell(DataGrid.cellAt(camera.lon, camera.lat), emptyList(), time)
    }

    @Test
    fun `zones older than 6 months show their age and Mettre à jour`() {
        val day = LocalDate.now().minusMonths(7).minusDays(2)
        asked(day)
        show()
        val shown = day.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        rule.waitUntil(TIMEOUT) {
            rule.onAllNodesWithTextExists("Données Biodiv'Sports du $shown · il y a 7 mois")
        }
        rule.onNodeWithText("Mettre à jour").assertIsEnabled()
        fixture.vm.setOffline(true)
        rule.waitUntil(TIMEOUT) { fixture.vm.networkWork.offlineMode.value }
        rule.onNodeWithText("Mettre à jour").assertIsNotEnabled()
    }

    @Test
    fun `recent zones keep their date, without Mettre à jour`() {
        asked(LocalDate.now().minusDays(3))
        show()
        rule.waitUntil(TIMEOUT) {
            rule.onAllNodesWithTextExists("Aucune zone ici · Biodiv'Sports du", substring = true)
        }
        rule.onNodeWithText("Mettre à jour").assertDoesNotExist()
    }

    @Test
    fun `offline without data, the row asks to save the zone`() {
        fixture.vm.setOffline(true)
        show()
        rule.waitUntil(TIMEOUT) {
            rule.onAllNodesWithTextExists("Pas de données ici : enregistrez la zone", substring = true)
        }
    }

    private fun androidx.compose.ui.test.junit4.ComposeContentTestRule.onAllNodesWithTextExists(
        text: String,
        substring: Boolean = false,
    ): Boolean =
        onAllNodes(androidx.compose.ui.test.hasText(text, substring = substring))
            .fetchSemanticsNodes()
            .isNotEmpty()

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
