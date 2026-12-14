package fr.toolmap.datalayers

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import fr.toolmap.core.quiet.BiodivSportsParser
import fr.toolmap.core.quiet.QuietZone
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import kotlin.test.assertEquals

/** The sheet of a quiet zone (P41.13.2, spec § 5.3, aperçus 08-fiche-zone and 08-fiche-zone-menu). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w412dp-h2400dp")
class QuietZoneSheetTest {
    @get:Rule
    val rule = createComposeRule()

    private fun zone(
        species: String = "7",
        url: String = "\"https://biodiv-sports.fr/zone/101\"",
    ): QuietZone =
        BiodivSportsParser.parseZone(
            """{"type":"Feature","id":101,"geometry":{"type":"Polygon","coordinates":[[[6.86,45.92],[6.88,45.92],""" +
                """[6.88,45.94],[6.86,45.94],[6.86,45.92]]]},"properties":{"name":"Tétras-lyre","description":""" +
                """"<p>Restez sur les itinéraires balisés.</p>",""" +
                """"period":[true,true,true,true,true,true,false,false,false,false,false,true],""" +
                """"practices":[2,3],"species_id":$species,"structure":""" +
                """"LPO Auvergne-Rhône-Alpes","info_url":$url,"rules":[],"update_datetime":"2025-10-02T08:00:00Z"}}""",
        )

    private fun show(
        zone: QuietZone,
        from: Pair<Double, Double>?,
        onOpenPage: (String) -> Unit = {},
    ) {
        val facts =
            QuietZoneFacts(
                month = 12,
                practiceNames = mapOf(2 to "Ski de rando", 3 to "Raquettes"),
                dataDate = LocalDate.of(2026, 12, 8),
                from = from,
            )
        rule.setContent {
            ToolMapTheme {
                CompositionLocalProvider(LocalFormats provides Formats()) {
                    QuietZoneSheet(zone, facts, onOpenPage = onOpenPage, onDismiss = {})
                }
            }
        }
    }

    @Test
    fun `the sheet says the zone, its period, its practices, its source and the way to its edge`() {
        show(zone(), from = 45.93 to 6.80)
        rule.onNodeWithText("Tétras-lyre").assertExists()
        rule.onNodeWithText("Zone de quiétude · tétras-lyre").assertExists()
        rule.onNodeWithText("À préserver du 1er décembre au 30 juin").assertExists()
        rule.onNodeWithContentDescription("décembre, le mois affiché").assertExists()
        rule.onNodeWithText("Ski de rando · Raquettes").assertExists()
        rule.onNodeWithText("Restez sur les itinéraires balisés.").assertExists()
        rule.onNodeWithText("Saisie par LPO Auvergne-Rhône-Alpes, mise à jour le 02/10/2025").assertExists()
        rule.onNodeWithText("Données Biodiv'Sports du 08/12/2026").assertExists()
        rule.onNodeWithText("depuis votre position", useUnmergedTree = true).assertExists()
        rule.onNodeWithText("Aller vers ce point").assertDoesNotExist()
    }

    @Test
    fun `inside the zone, the sheet says so instead of a distance`() {
        show(zone(), from = 45.93 to 6.862)
        rule.onNodeWithText("Vous êtes dans cette zone").assertExists()
        rule.onNodeWithText("depuis votre position", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun `its menu opens the page of the zone`() {
        var opened: String? = null
        show(zone(), from = null) { opened = it }
        rule.onNodeWithContentDescription("Menu").performClick()
        rule.onNodeWithText("Page de la zone").performClick()
        assertEquals("https://biodiv-sports.fr/zone/101", opened)
    }

    @Test
    fun `a regulated area is a rule, without a page when the service gives none`() {
        show(zone(species = "null", url = "null"), from = null)
        rule.onNodeWithText("Zone de quiétude · règle").assertExists()
        rule.onNodeWithContentDescription("Menu").assertDoesNotExist()
    }
}
