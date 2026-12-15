package fr.toolmap.datalayers

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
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
import java.time.LocalDate
import java.time.ZoneId

/** « Données » of « Enregistrer une zone » (P41.13.3, aperçu 10-enregistrer-zone-A, spec § 6). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w412dp-h2400dp")
class SaveAreaDataTest {
    @get:Rule
    val rule = createComposeRule()

    private val day = LocalDate.of(2026, 12, 8).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun show(figures: DataAreaFigures): () -> SaveAreaUi {
        var ui by mutableStateOf(
            SaveAreaUi(
                selection = AreaSelection(6.85, 45.91, 6.89, 45.94),
                rows = emptyList(),
                maxZoom = 16,
                sliderMax = 18,
                dataRows = listOf(DataAreaRow(DataSet.QUIET_ZONES, "Zones de quiétude de la faune")),
                dataFigures = mapOf(DataSet.QUIET_ZONES to figures),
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
}
