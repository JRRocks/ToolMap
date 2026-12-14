package fr.toolmap.avalanche

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import fr.toolmap.DarkLargeText
import fr.toolmap.core.avalanche.AvalancheBulletin
import fr.toolmap.core.avalanche.BulletinDetails
import fr.toolmap.core.avalanche.Risk
import fr.toolmap.core.avalanche.SnowCover
import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.data.avalanche.RiskBulletins
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import kotlin.test.assertEquals

/**
 * The sheet of a bulletin (P41.1.7.5.1, aperçu `06-bulletin`): its lines and its actions; with
 * `-Ptoolmap.renders=<folder>`, its renders in the light and dark themes at 2 px per dp, the scale of the aperçus.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class BulletinSheetTest {
    @get:Rule
    val rule = createComposeRule()

    private val example =
        RiskBulletins.Sheet(
            requireNotNull(
                BulletinDetails.of(
                    AvalancheBulletin(
                        massif = 3,
                        massifName = "MONT-BLANC",
                        issued = LocalDateTime.of(2026, 12, 8, 16, 0),
                        validUntil = LocalDateTime.of(2026, 12, 9, 16, 0),
                        nextIssue = null,
                        published = null,
                        amended = false,
                        risk = Risk(2, 3, "", 2, null, "", 2200, 3, "", 3, null),
                        aspects = TerrainMask.NW or TerrainMask.N or TerrainMask.NE or TerrainMask.E,
                        aspectsComment = "",
                        natural = "",
                        accidental = "",
                        summary = "",
                        notice = "",
                        stabilityTitle = "",
                        stabilityText = "",
                        situations = emptyList(),
                        snow = SnowCover(1400, 1800, emptyList()),
                    ),
                ),
            ),
            received = LocalDateTime.of(2026, 12, 8, 16, 12),
        )

    private fun show(
        dark: Boolean = false,
        onBack: () -> Unit = {},
        onClose: () -> Unit = {},
        onFull: () -> Unit = {},
        onUpdate: () -> Unit = {},
    ) {
        rule.setContent {
            ToolMapTheme(darkTheme = dark) {
                Box(Modifier.width(411.dp).background(MAP).padding(12.dp)) {
                    BulletinSheet(example, 600.dp, onBack, onClose, onFull, onUpdate)
                }
            }
        }
    }

    @Test
    fun `the lines of the aperçu and its four actions`() {
        val taps = mutableListOf<String>()
        show(
            onBack = { taps += "back" },
            onClose = { taps += "close" },
            onFull = { taps += "full" },
            onUpdate = { taps += "update" },
        )
        rule.onNodeWithText("Bulletin du Mont-Blanc").assertExists()
        rule.onNodeWithText("Météo-France · risque d'avalanche").assertExists()
        rule.onNodeWithText("Publié le 8 déc. à 16:00 · valable jusqu'au 9 déc. à 16:00").assertExists()
        rule.onNodeWithText("au-dessus de 2200 m").assertExists()
        rule.onNodeWithText("en dessous").assertExists()
        rule.onNodeWithText("Pentes les plus exposées : NW à E").assertExists()
        rule.onNodeWithContentDescription("Pentes les plus exposées : NW à E").assertExists()
        rule
            .onNodeWithText(
                "Dans la journée : 2 le matin, 3 l'après-midi au-dessus de 2200 m. " +
                    "La carte montre le plus fort de la journée, 3.",
            ).assertExists()
        rule.onNodeWithText("Neige : dès 1400 m au nord, 1800 m au sud.").assertExists()
        rule.onNodeWithText("Demain : 3, stable.").assertExists()
        rule.onNodeWithText("Le texte de Météo-France, gardé sur ce téléphone").assertExists()
        rule.onNodeWithText("Reçu le 8 déc. à 16:12").assertExists()
        rule.onNodeWithContentDescription("Retour").performClick()
        rule.onNodeWithContentDescription("Fermer").performClick()
        rule.onNodeWithText("Bulletin complet").performClick()
        rule.onNodeWithText("Mettre à jour").performClick()
        assertEquals(listOf("back", "close", "full", "update"), taps)
    }

    @Test
    fun renderDay() = render(dark = false, "44-feuille-jour")

    @Test
    fun renderDark() = render(dark = true, "44-feuille-sombre")

    private fun render(
        dark: Boolean,
        name: String,
    ) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        show(dark = dark)
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeSheet() {
        DarkLargeText.largeText()
        show(dark = true)
        DarkLargeText.save(rule, "feuille-bulletin")
    }

    private companion object {
        val MAP = Color(0xFFF3EEE4)
    }
}
