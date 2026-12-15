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
import fr.toolmap.core.avalanche.RiskSummary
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
        rule.onNodeWithText("Niveau 2 partout").assertExists()
    }

    @Test
    fun `two levels by half`() {
        show(example.copy(split = RiskSummary.Split.Halves(3, 'N', 2, 'S'), aspects = 0))
        rule.onNodeWithText("3 au nord, 2 au sud").assertExists()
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

    private fun showMissing(
        missing: RiskBulletins.Missing,
        onRetry: () -> Unit = {},
        onSettings: () -> Unit = {},
    ) {
        rule.setContent {
            ToolMapTheme {
                Box(Modifier.width(411.dp).background(MAP).padding(horizontal = 12.2.dp, vertical = 8.dp)) {
                    RiskBannerMissing(missing, 30, onRetry, onSettings)
                }
            }
        }
    }

    @Test
    fun `without any bulletin the grey banners of the answers « Pente 26 » and « Pente 27 »`() {
        var settings = 0
        showMissing(RiskBulletins.Missing.NO_KEY, onSettings = { settings++ })
        rule.onNodeWithText("Pas de clé Météo-France").assertExists()
        rule.onNodeWithText("Pentes de 30° et plus en gris : aucun niveau sans bulletin.").assertExists()
        rule.onNodeWithText("Ajoutez votre clé dans Réglages ▸ Avalanche.").assertExists()
        rule.onNodeWithText("Réglages").performClick()
        assertEquals(1, settings)
    }

    @Test
    fun `out of season and never received say so and try again`() {
        var retried = 0
        showMissing(RiskBulletins.Missing.OUT_OF_SEASON, onRetry = { retried++ })
        rule.onNodeWithText("Pas de bulletin (hors saison)").assertExists()
        rule.onNodeWithText("Météo-France publie les bulletins pendant la saison de ski.").assertExists()
        rule.onNodeWithText("Réessayer").performClick()
        assertEquals(1, retried)
    }

    @Test
    fun `a massif without any bulletin received`() {
        showMissing(RiskBulletins.Missing.NEVER)
        rule.onNodeWithText("Pas de bulletin valable").assertExists()
        rule.onNodeWithText("Pentes de 30° et plus en gris : aucun niveau sans bulletin valable.").assertExists()
        rule.onNodeWithText("Connectez-vous pour le recevoir.").assertExists()
    }

    @Test
    fun renderNeverReceived() = renderWith("60-jamais-recu") { showMissing(RiskBulletins.Missing.NEVER) }

    @Test
    fun renderNoKey() = renderWith("60-sans-cle") { showMissing(RiskBulletins.Missing.NO_KEY) }

    @Test
    fun renderOutOfSeason() = renderWith("60-hors-saison") { showMissing(RiskBulletins.Missing.OUT_OF_SEASON) }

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

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeBanner() {
        DarkLargeText.largeText()
        show(dark = true)
        DarkLargeText.save(rule, "bandeau")
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeExpired() {
        DarkLargeText.largeText()
        showExpired(dark = true)
        DarkLargeText.save(rule, "bandeau-expire")
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeNoKey() {
        DarkLargeText.largeText()
        showMissing(RiskBulletins.Missing.NO_KEY)
        DarkLargeText.save(rule, "bandeau-sans-cle")
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeOutOfSeason() {
        DarkLargeText.largeText()
        showMissing(RiskBulletins.Missing.OUT_OF_SEASON)
        DarkLargeText.save(rule, "bandeau-hors-saison")
    }

    private companion object {
        val MAP = Color(0xFFF3EEE4)
    }
}
