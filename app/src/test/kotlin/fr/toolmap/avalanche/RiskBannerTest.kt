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
import fr.toolmap.core.avalanche.RiskSummary
import fr.toolmap.core.terrain.TerrainMask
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
 * The banner of the risk layer (P41.1.7.4.3, aperçu `05-B-couleurs`): its lines and its action; with
 * `-Ptoolmap.renders=<folder>`, its renders by day and in the dark theme at 2 px per dp, the scale of the aperçus.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class RiskBannerTest {
    @get:Rule
    val rule = createComposeRule()

    private val example =
        RiskSummary(
            massif = 3,
            name = "Mont-Blanc",
            levels = setOf(2, 3),
            split = RiskSummary.Split.Altitude(3, 2, 2200),
            aspects = TerrainMask.NW or TerrainMask.N or TerrainMask.NE or TerrainMask.E,
            issued = LocalDateTime.of(2026, 12, 8, 16, 0),
        )

    private fun show(
        summary: RiskSummary = example,
        dark: Boolean = false,
        onBulletin: () -> Unit = {},
    ) {
        rule.setContent {
            ToolMapTheme(darkTheme = dark) {
                Box(Modifier.width(411.dp).background(MAP).padding(horizontal = 12.2.dp, vertical = 8.dp)) {
                    RiskBanner(summary, minSlope = 30, onBulletin = onBulletin)
                }
            }
        }
    }

    @Test
    fun `the lines of the aperçu and « Bulletin »`() {
        var opened = 0
        show(onBulletin = { opened++ })
        rule.onNodeWithText("Risque d'avalanche · Mont-Blanc").assertExists()
        rule.onNodeWithText("3 au-dessus de 2200 m, 2 en dessous · surtout NW à E").assertExists()
        rule
            .onNodeWithText(
                "Météo-France, 8 déc. à 16:00 · Pentes de 30° et plus. Une pente sans couleur n'est pas sûre.",
            ).assertExists()
        rule.onNodeWithContentDescription("Niveaux du bulletin : 2, 3").assertExists()
        rule.onNodeWithText("Bulletin").performClick()
        assertEquals(1, opened)
    }

    @Test
    fun `one level, or one by half of the compass`() {
        show(example.copy(levels = setOf(2), split = RiskSummary.Split.One(2), aspects = 0))
        rule.onNodeWithText("2 à toutes les altitudes").assertExists()
    }

    @Test
    fun `two levels by half`() {
        show(example.copy(split = RiskSummary.Split.Halves(3, 'N', 2, 'S'), aspects = 0))
        rule.onNodeWithText("3 sur les versants N, 2 sur les versants S").assertExists()
    }

    private fun showExpired(
        dark: Boolean = false,
        onRetry: () -> Unit = {},
    ) {
        rule.setContent {
            ToolMapTheme(darkTheme = dark) {
                Box(Modifier.width(411.dp).background(MAP).padding(horizontal = 12.2.dp, vertical = 8.dp)) {
                    RiskBannerExpired(LocalDateTime.of(2026, 12, 7, 16, 0), minSlope = 30, onRetry = onRetry)
                }
            }
        }
    }

    @Test
    fun `without a valid bulletin, the lines of the aperçu 06 and « Réessayer »`() {
        var asked = 0
        showExpired(onRetry = { asked++ })
        rule.onNodeWithText("Bulletin du 7 déc. expiré").assertExists()
        rule.onNodeWithText("Pentes de 30° et plus en gris : aucun niveau sans bulletin valable.").assertExists()
        rule.onNodeWithText("Connectez-vous pour le mettre à jour.").assertExists()
        rule.onNodeWithContentDescription("Niveaux du bulletin", substring = true).assertDoesNotExist()
        rule.onNodeWithText("Réessayer").performClick()
        assertEquals(1, asked)
    }

    @Test
    fun renderExpired() = renderWith("43-sans-bulletin-jour") { showExpired() }

    @Test
    fun renderExpiredDark() = renderWith("43-sans-bulletin-sombre") { showExpired(dark = true) }

    /** Not coded: the proposal of rapport § 43 for a massif of which no bulletin was ever received. */
    @Test
    fun renderNeverReceivedProposal() =
        renderWith("43-proposition-jamais-recu") {
            rule.setContent {
                ToolMapTheme {
                    Box(Modifier.width(411.dp).background(MAP).padding(horizontal = 12.2.dp, vertical = 8.dp)) {
                        RiskBannerGrey(
                            title = "Pas de bulletin valable",
                            line = "Pentes de 30° et plus en gris : aucun niveau sans bulletin valable.",
                            source = "Connectez-vous pour le recevoir.",
                            action = "Réessayer",
                            onAction = {},
                        )
                    }
                }
            }
        }

    /** Not coded: the proposals of rapport § 48, without a key and out of season (spec § 5.11 asks for a preview). */
    @Test
    fun renderNoKeyProposal() =
        renderWith("48-proposition-sans-cle") {
            rule.setContent {
                ToolMapTheme {
                    Box(Modifier.width(411.dp).background(MAP).padding(horizontal = 12.2.dp, vertical = 8.dp)) {
                        RiskBannerGrey(
                            title = "Pas de clé Météo-France",
                            line = "Pentes de 30° et plus en gris : aucun niveau sans bulletin.",
                            source = "Ajoutez votre clé dans Réglages ▸ Avalanche.",
                            action = "Réglages",
                            onAction = {},
                        )
                    }
                }
            }
        }

    @Test
    fun renderOutOfSeasonProposal() =
        renderWith("48-proposition-hors-saison") {
            rule.setContent {
                ToolMapTheme {
                    Box(Modifier.width(411.dp).background(MAP).padding(horizontal = 12.2.dp, vertical = 8.dp)) {
                        RiskBannerGrey(
                            title = "Pas de bulletin (hors saison)",
                            line = "Pentes de 30° et plus en gris : aucun niveau sans bulletin valable.",
                            source = "Météo-France publie les bulletins pendant la saison de ski.",
                            action = "Réessayer",
                            onAction = {},
                        )
                    }
                }
            }
        }

    @Test
    fun renderDay() = render(dark = false, "42-bandeau-jour")

    @Test
    fun renderDark() = render(dark = true, "42-bandeau-sombre")

    @Test
    fun renderOneLevel() =
        render(false, "42-bandeau-un-niveau", example.copy(levels = setOf(2), split = RiskSummary.Split.One(2)))

    @Test
    fun renderHalves() =
        render(false, "42-bandeau-moities", example.copy(split = RiskSummary.Split.Halves(3, 'N', 2, 'S'), aspects = 0))

    private fun render(
        dark: Boolean,
        name: String,
        summary: RiskSummary = example,
    ) {
        renderWith(name) { show(summary, dark = dark) }
    }

    private fun renderWith(
        name: String,
        content: () -> Unit,
    ) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        content()
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        val MAP = Color(0xFFF3EEE4)
    }
}
