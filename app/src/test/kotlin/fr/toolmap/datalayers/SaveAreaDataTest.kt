package fr.toolmap.datalayers

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.maps.AreaSelection
import fr.toolmap.data.datasets.QuietAreaFigures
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
import java.time.LocalDate
import java.time.ZoneId

/** « Données » of « Enregistrer une zone » (P41.13.3, aperçu 10-enregistrer-zone-A, spec § 6). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w412dp-h2400dp-xxhdpi")
class SaveAreaDataTest {
    @get:Rule
    val rule = createComposeRule()

    private val day = LocalDate.of(2026, 12, 8).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun show(figures: DataAreaFigures): () -> SaveAreaUi =
        show(
            listOf(DataAreaRow(DataSet.QUIET_ZONES, "Zones de quiétude de la faune")),
            mapOf(DataSet.QUIET_ZONES to figures),
        )

    private fun show(
        rows: List<DataAreaRow>,
        figures: Map<DataSet, DataAreaFigures>,
    ): () -> SaveAreaUi {
        var ui by mutableStateOf(
            SaveAreaUi(
                selection = AreaSelection(6.85, 45.91, 6.89, 45.94),
                rows = emptyList(),
                maxZoom = 16,
                sliderMax = 18,
                dataRows = rows,
                dataFigures = figures,
            ),
        )
        rule.setContent {
            ToolMapTheme {
                Column {
                    SaveAreaData(ui) { row, checked ->
                        ui = ui.copy(dataRows = ui.dataRows.map { if (it == row) it.copy(checked = checked) else it })
                    }
                }
            }
        }
        return { ui }
    }

    @Test
    fun `the line folds the rows, which say the zones, their weight and the date`() {
        show(DataAreaFigures.Quiet(QuietAreaFigures(zones = 4, bytes = 9_000, dataTime = day)))
        rule.onNodeWithText("Données").assertExists()
        rule.onNodeWithText("Zones de quiétude de la faune · 1 sur 1").assertExists()
        rule.onNodeWithText("Données").performClick()
        rule.onNodeWithText("Zones de quiétude de la faune").assertExists()
        rule.onNodeWithText("4 zones · 9\u00A0Ko · Biodiv'Sports du 08/12/2026").assertExists()
    }

    @Test
    fun `no zone here is not no data, and an unchecked row says so`() {
        val ui = show(DataAreaFigures.Quiet(QuietAreaFigures(zones = 0, bytes = 0, dataTime = day)))
        rule.onNodeWithText("Données").performClick()
        rule.onNodeWithText("Aucune zone ici · Biodiv'Sports du 08/12/2026").assertExists()
        rule.onNodeWithText("Zones de quiétude de la faune").performClick()
        rule.onNodeWithText("Non cochée").assertExists()
        rule.onNodeWithText("0 sur 1").assertExists()
        kotlin.test.assertEquals(false, ui().dataRows.single().checked)
    }

    @Test
    fun `while the service is asked`() {
        show(DataAreaFigures.Computing)
        rule.onNodeWithText("Données").performClick()
        rule.onNodeWithText("Biodiv'Sports · calcul…").assertExists()
    }

    @Test
    fun `the computed network says the elevations fetched and erased, and the levels kept`() {
        val ui =
            show(
                listOf(
                    DataAreaRow(DataSet.NETWORK, "Réseau mobile"),
                    DataAreaRow(DataSet.QUIET_ZONES, "Zones de quiétude de la faune"),
                ),
                mapOf(
                    DataSet.NETWORK to DataAreaFigures.Network(tiles = 37, bytes = 5_291_000, kept = 3_000),
                    DataSet.QUIET_ZONES to
                        DataAreaFigures.Quiet(QuietAreaFigures(zones = 0, bytes = 0, dataTime = day)),
                ),
            )
        rule.onNodeWithText("Réseau mobile, Zones de quiétude de la faune · 2 sur 2").assertExists()
        rule.onNodeWithText("Données").performClick()
        rule.onNodeWithText("Réseau mobile · calculé").assertExists()
        rule
            .onNodeWithText(
                "37\u00A0tuiles d'altitudes à télécharger · 5,3\u00A0Mo, effacées après le calcul · 3\u00A0Ko gardés",
            ).assertExists()
        render("code-10-enregistrer-zone-donnees")
        // Counted in the total of the panel, as the maps.
        kotlin.test.assertEquals(37L to 5_291_000L, ui().dataFetch)
        rule.onNodeWithText("Réseau mobile · calculé").performClick()
        kotlin.test.assertEquals(0L to 0L, ui().dataFetch)
    }

    @Test
    fun `the ARCEP maps say the tiles to fetch and their date`() {
        show(
            listOf(DataAreaRow(DataSet.NETWORK, "Réseau mobile", arcep = true)),
            mapOf(
                DataSet.NETWORK to
                    DataAreaFigures.Network(tiles = 1, bytes = 40_000, arcepDate = LocalDate.of(2026, 6, 30)),
            ),
        )
        rule.onNodeWithText("Données").performClick()
        rule.onNodeWithText("Réseau mobile · carte ARCEP").assertExists()
        rule.onNodeWithText("1\u00A0tuile à télécharger · 40\u00A0Ko · ARCEP du 30/06/2026").assertExists()
    }

    private fun render(name: String) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        java.io.FileOutputStream(java.io.File(java.io.File(folder).apply { mkdirs() }, "$name.png")).use {
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
