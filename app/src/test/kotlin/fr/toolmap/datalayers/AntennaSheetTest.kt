package fr.toolmap.datalayers

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.network.AntennaFile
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
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The sheet of an antenna (P41.12.5, spec § 4.7, aperçu 06-fiche-antenne). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w400dp-h900dp-xxhdpi")
class AntennaSheetTest {
    @get:Rule
    val rule = createComposeRule()

    private val site =
        AntennaFile.site(
            "1722557\t45.87944\t6.88722\t21\tAiguille du Midi\t" +
                "free|2024-05-31|5G NR 3500/200.240.340,LTE 700/200.240.340;" +
                "sfr|2017-07-18|GSM 900/200,UMTS 2100/240,LTE 800/340,5G NR 3500/200;" +
                "bouygues|2000-02-22|GSM 900/200,UMTS 900/240,LTE 1800/340,5G NR 3500/200",
        )!!

    @Test
    fun `the sheet says what the ANFR gives, the operator drawn first, and its three actions`() {
        var text: AntennaText? = null
        val taps = ArrayList<String>()
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                Column(Modifier.background(Color.White)) {
                    val t = antennaText(site, NetworkParams.Operator.FREE, LocalDate.of(2026, 12, 3))
                    text = t
                    AntennaSheetContent(
                        site = site,
                        text = t,
                        from = 45.92522 to 6.86890,
                        onGoTo = { taps += "aller" },
                        onWatch = { taps += "alerte" },
                        onCreateWaypoint = { taps += "waypoint" },
                    )
                }
            }
        }
        rule.onNodeWithText("Antenne · Aiguille du Midi").assertExists()
        rule.onNodeWithText("Free : 4G, 5G").assertExists()
        rule.onNodeWithText("Bouygues Telecom et SFR : 2G, 3G, 4G, 5G").assertExists()
        rule.onNodeWithText("Hauteur 21 m · 3 secteurs : 200°, 240°, 340°").assertExists()
        rule
            .onNodeWithText(
                "Free en service depuis le 31/05/2024, SFR depuis le 18/07/2017, " +
                    "Bouygues Telecom depuis le 22/02/2000",
            ).assertExists()
        rule.onNodeWithText("Support ANFR n° 1722557 · fichier du 03/12/2026").assertExists()
        rule.onNodeWithText("depuis votre position", useUnmergedTree = true).assertExists()
        rule.onNodeWithText("Aller vers ce point").performClick()
        rule.onNodeWithText("Alerte de proximité").performClick()
        rule.onNodeWithText("Créer un waypoint").performClick()
        assertEquals(listOf("aller", "alerte", "waypoint"), taps)
        assertTrue(
            text!!.description.startsWith("Free : 4G, 5G\nBouygues Telecom et SFR : 2G, 3G, 4G, 5G\nHauteur 21 m"),
        )
        render("code-06-fiche-antenne")
    }

    @Test
    fun `a support with no place, no height and no azimuth says only what it has`() {
        val bare = AntennaFile.site("42\t45.0\t6.0\t\t\torange||LTE 800/")!!
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                val t = antennaText(bare, NetworkParams.Operator.ALL, null)
                AntennaSheetContent(bare, t, null, {}, {}, {})
            }
        }
        rule.onNodeWithText("Antenne").assertExists()
        rule.onNodeWithText("Orange : 4G").assertExists()
        rule.onNodeWithText("Support ANFR n° 42").assertExists()
        rule.onNodeWithText("depuis votre position", useUnmergedTree = true).assertDoesNotExist()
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
}
