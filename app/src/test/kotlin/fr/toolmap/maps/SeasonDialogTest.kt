package fr.toolmap.maps

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import fr.toolmap.DarkLargeText
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.RangeLogic
import fr.toolmap.core.layers.Season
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

/**
 * « Saison du calque » (P41.2.4, preview `14-saison`): the line Saison of the panel, its dialog, the presets, the
 * sentence and the line of the sheet; out of season, « inactif en cette saison ». With `-Ptoolmap.renders=<folder>`,
 * the dialog rendered at 2 px per dp for the comparison with the preview.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class SeasonDialogTest {
    @get:Rule
    val rule = createComposeRule()

    private var layer by mutableStateOf(LayerConfig("l", "ign-pentes", displayMinZoom = 13))
    private val seasons = mutableListOf<Season?>()

    private fun panel(season: Season?) {
        layer = layer.copy(displaySeason = season)
        rule.setContent {
            ToolMapTheme {
                Box(Modifier.fillMaxSize().background(MAP)) {
                    DisplayConditionsPanel(
                        layer = layer,
                        name = "IGN Pentes (montagne)",
                        currentZoom = 14.0,
                        centerElevation = 1854.0,
                        centerTerrain = null,
                        onZoomRange = { _, _ -> },
                        onElevationRange = { _, _, _: RangeLogic -> },
                        onSlopeRange = { _, _ -> },
                        onAspects = {},
                        onClose = {},
                        modifier = Modifier.align(Alignment.BottomCenter),
                        onSeason = {
                            seasons += it
                            layer = layer.copy(displaySeason = it)
                        },
                    )
                }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun `the pill opens the dialog, a preset and OK change the season`() {
        panel(Season.WINTER)
        rule.onNodeWithText("Visible à partir du zoom 13, du 1er décembre au 30 avril seulement.").assertExists()
        render("saison-panneau.png", dialog = false)
        rule.onNodeWithText("1 déc. au 30 avr.").performClick()
        rule.onNodeWithText("Saison du calque").assertExists()
        rule.onNodeWithText("chaque année · vide = toute l'année").assertExists()
        // The fields are read as one button each, with the whole day (accessibility).
        rule.onNodeWithContentDescription("Du : 1er décembre").assertHasClickAction()
        rule.onNodeWithContentDescription("Au : 30 avril").assertHasClickAction()
        rule.onNodeWithText("Hiver").assertIsSelected()
        rule.onNodeWithText("Été").assertIsNotSelected()
        render("saison.png")
        rule.onNodeWithText("Été").performClick()
        rule.onNodeWithText("Été").assertIsSelected()
        rule.onNodeWithText("OK").performClick()
        assertEquals(listOf<Season?>(Season.SUMMER), seasons)
        rule.onNodeWithText("1 juin au 30 sept.").assertExists()
    }

    @Test
    @Config(qualifiers = "w320dp-h914dp-xhdpi")
    fun `in a 320 dp dialog, as on a phone, the presets hold on two rows as in the preview`() {
        panel(Season.WINTER)
        rule.onNodeWithText("1 déc. au 30 avr.").performClick()
        val winter = rule.onNodeWithText("Hiver").getBoundsInRoot()
        val summer = rule.onNodeWithText("Été").getBoundsInRoot()
        val bulletins = rule.onNodeWithText("Saison des bulletins").getBoundsInRoot()
        val all = rule.onNodeWithText("Toute l'année").getBoundsInRoot()
        assertEquals(winter.top, summer.top)
        assertEquals(bulletins.top, all.top)
        assertTrue(bulletins.top > winter.bottom)
        assertTrue(all.left > bulletins.right)
        render("saison-320.png")
    }

    @Test
    fun `Toute l'année empties both fields and takes the condition away`() {
        panel(Season.BULLETINS)
        rule.onNodeWithText("1 nov. au 31 mai").performClick()
        rule.onNodeWithText("Saison des bulletins").assertIsSelected()
        rule.onNodeWithText("Toute l'année").performClick()
        rule.onNodeWithContentDescription("Du : aucun jour").assertExists()
        rule.onNodeWithText("OK").assertIsEnabled().performClick()
        assertEquals(listOf<Season?>(null), seasons)
        rule.onNodeWithText("Saison").assertDoesNotExist()
    }

    @Test
    fun `Saison is added from the menu, its dialog opens and Annuler changes nothing`() {
        panel(null)
        rule.onNodeWithText("Ajouter une condition").performClick()
        rule.onNodeWithText("d'une date à l'autre").assertExists()
        rule.onNodeWithText("Saison").performClick()
        rule.onNodeWithText("Saison du calque").assertExists()
        rule.onNodeWithText("Annuler").performClick()
        rule.onNodeWithText("Saison du calque").assertDoesNotExist()
        assertEquals(emptyList(), seasons)
    }

    @Test
    fun `the days are written as in the preview, the calendar keeps day and month only`() {
        assertEquals("1 déc.", SeasonText.short(1201))
        assertEquals("30 avr.", SeasonText.short(430))
        assertEquals("29 févr.", SeasonText.short(229))
        assertEquals("1er décembre", SeasonText.long(1201))
        assertEquals("30 avril", SeasonText.long(430))
        listOf(101, 229, 430, 1201, 1231).forEach { assertEquals(it, SeasonText.dayOf(SeasonText.millisOf(it))) }
    }

    @Test
    fun `out of season the line of the layer says so, and its sheet too`() {
        val winter = LayerConfig("l", "ign-pentes", displayMinZoom = 13, displaySeason = Season.WINTER)
        rule.setContent {
            ToolMapTheme {
                Column {
                    CompositionLocalProvider(LocalToday provides LocalDate.of(2027, 7, 14)) {
                        Text(inactiveText(winter, 14.0, LocalToday.current) ?: "-")
                    }
                    Text(inactiveText(winter, 14.0, LocalDate.of(2027, 1, 1)) ?: "dessiné")
                    Text(inactiveText(winter, 11.0, LocalDate.of(2027, 1, 1)) ?: "-")
                    Text(conditionsLineText(winter) ?: "-")
                }
            }
        }
        rule.onNodeWithText("inactif en cette saison").assertExists()
        rule.onNodeWithText("dessiné").assertExists()
        rule.onNodeWithText("inactif à ce zoom").assertExists()
        rule.onNodeWithText("1 déc. au 30 avr. · à partir du zoom 13").assertExists()
    }

    private fun render(
        file: String,
        dialog: Boolean = true,
    ) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        rule.waitForIdle()
        val node = if (dialog) rule.onNode(isDialog()) else rule.onRoot()
        val bitmap = node.captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, file)).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargePanel() {
        DarkLargeText.largeText()
        panel(Season.WINTER)
        DarkLargeText.save(rule, "panneau-saison")
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "w320dp-h914dp-night-xhdpi")
    fun darkLargeDialog() {
        DarkLargeText.largeText()
        panel(Season.WINTER)
        rule.onNodeWithText("1 déc. au 30 avr.").performClick()
        DarkLargeText.save(rule, "saison", dialog = true)
    }

    private companion object {
        val MAP = Color(0xFFDDE5DA)
    }
}
