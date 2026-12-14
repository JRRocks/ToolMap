package fr.toolmap.avalanche

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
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
 * The full bulletin (P41.1.7.5.2, aperçu `06-bulletin-complet`): its sections, ← ; with `-Ptoolmap.renders=<folder>`,
 * its render at 2 px per dp. The texts are those of the aperçu (examples).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class FullBulletinScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val bulletin =
        AvalancheBulletin(
            massif = 3,
            massifName = "MONT-BLANC",
            issued = LocalDateTime.of(2026, 12, 8, 16, 0),
            validUntil = LocalDateTime.of(2026, 12, 9, 16, 0),
            nextIssue = null,
            published = null,
            amended = false,
            risk = Risk(2, 3, "", 2, null, "", 2200, 3, "", 3, LocalDateTime.of(2026, 12, 10, 0, 0)),
            aspects = TerrainMask.NW or TerrainMask.N or TerrainMask.NE or TerrainMask.E,
            aspectsComment = "",
            natural =
                "Avec le réchauffement de l'après-midi, coulées et avalanches de taille moyenne possibles dans les " +
                    "pentes raides au soleil, surtout sous 2500 m.",
            accidental =
                "Plaques à vent récentes au-dessus de 2200 m, sur les versants nord-ouest à est, près des crêtes, " +
                    "des cols et dans les combes : un seul skieur peut les déclencher. En dessous, plaques plus " +
                    "rares et plus petites.",
            summary = "",
            notice = "",
            stabilityTitle = "",
            stabilityText =
                "Le vent de sud-ouest de dimanche a formé des accumulations encore mal liées à la neige ancienne ; " +
                    "elles se stabilisent lentement avec le froid.",
            situations = emptyList(),
            snow = SnowCover(1400, 1800, emptyList()),
        )

    private val sheet =
        RiskBulletins.Sheet(
            requireNotNull(BulletinDetails.of(bulletin)),
            LocalDateTime.of(2026, 12, 8, 16, 12),
            bulletin,
        )

    private fun show(onBack: () -> Unit = {}) {
        rule.setContent {
            ToolMapTheme { Box(Modifier.size(411.dp, 914.dp)) { FullBulletinScreen(sheet, onBack = onBack) } }
        }
    }

    @Test
    fun `the sections of the aperçu, the source and ←`() {
        var back = 0
        show { back++ }
        rule.onNodeWithText("Bulletin du Mont-Blanc").assertExists()
        rule.onNodeWithText("Météo-France · bulletin complet").assertExists()
        rule
            .onNodeWithText("Pentes les plus exposées : NW à E · le plus fort de la journée : 3, l'après-midi")
            .assertExists()
        rule.onNodeWithText("Départs spontanés").assertExists()
        rule.onNodeWithText("Déclenchements provoqués").assertExists()
        rule.onNodeWithText("Stabilité du manteau").assertExists()
        rule.onNodeWithText("Dès 1400 m au nord, 1800 m au sud.").assertExists()
        rule.onNodeWithText("Le 10 déc. : 3, stable.").assertExists()
        rule.onNodeWithText("Sur meteofrance.com").assertExists()
        rule
            .onNodeWithText(
                "Bulletin : Météo-France · publié le 8 déc. à 16:00, reçu à 16:12 · gardé 7 jours sur ce " +
                    "téléphone, lisible hors ligne",
            ).assertExists()
        rule.onNodeWithContentDescription("Retour").performClick()
        assertEquals(1, back)
    }

    @Test
    fun render() {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        show()
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, "45-bulletin-complet.png")).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeFull() {
        DarkLargeText.largeText()
        show()
        DarkLargeText.save(rule, "bulletin-complet")
    }
}
