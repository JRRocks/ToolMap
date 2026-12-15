package fr.toolmap.maps

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import fr.toolmap.DarkLargeText
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.data.sources.SourceRepository
import fr.toolmap.map.BarPanel
import fr.toolmap.ui.theme.ToolMapTheme
import okhttp3.OkHttpClient
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import kotlin.io.path.createTempDirectory
import kotlin.test.assertEquals

/**
 * The sheet of the risk layer (P41.1.7.5.3, aperçu `06-fiche-risque`): the line « Bulletin du Mont-Blanc » and the
 * colours of the layer, « Pente minimale » and its window (P41.1.7.5.4); with `-Ptoolmap.renders=<folder>`, its render at 2 px per dp.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class RiskLayerSheetTest {
    @get:Rule
    val rule = createComposeRule()

    private val thumbnails =
        MapThumbnails(OkHttpClient(), SourceRepository(File(createTempDirectory("risk-sheet").toFile(), "s"), listOf()))

    private fun show(
        onBulletin: () -> Unit = {},
        onSlope: (Int) -> Unit = {},
    ) {
        val noop = {}
        rule.setContent {
            ToolMapTheme {
                Box(Modifier.width(411.dp).background(MAP).padding(12.dp)) {
                    BarPanel(
                        maxHeight = 900.dp,
                        header = {
                            LayerSheetBand("Risque d'avalanche", "Rando Hiver (modifié)", 1, 6, noop, noop)
                        },
                    ) {
                        LayerSheet(
                            layer = LayerConfig("risk", RiskLayer.SOURCE_ID),
                            name = "Risque d'avalanche",
                            rank = 1,
                            count = 6,
                            thumbnails = thumbnails,
                            currentZoom = 14.0,
                            fade = PanelFade(null, null, 1f) { _, _ -> },
                            onVisible = {},
                            onOpacity = {},
                            onTypeOpacity = noop,
                            onConditions = noop,
                            onColors = noop,
                            onUp = noop,
                            onDown = noop,
                            more = MoreActions(false, noop, noop, noop, noop),
                            riskLine =
                                RiskSheetLine(
                                    "Bulletin du Mont-Blanc",
                                    "3 au-dessus de 2200 m, 2 en dessous · 8 déc. à 16:00",
                                    onBulletin,
                                ),
                            minSlopeLine = MinSlopeLine(30, onSlope),
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `the line of the bulletin opens it, the colours say the scale`() {
        var opened = 0
        show(onBulletin = { opened++ })
        rule.onNodeWithText("3 au-dessus de 2200 m, 2 en dessous · 8 déc. à 16:00").assertExists()
        rule.onNodeWithText("Échelle chaude, sans vert · normal").assertExists()
        rule.onNodeWithText("Bulletin du Mont-Blanc").performClick()
        assertEquals(1, opened)
    }

    @Test
    fun `the minimum slope opens its window, OK gives the value, Annuler leaves it`() {
        val chosen = mutableListOf<Int>()
        show(onSlope = { chosen += it })
        rule.onNodeWithText("30° · les pentes plus douces restent sans couleur").performClick()
        rule.onNodeWithText("Les pentes plus douces restent sans couleur, quel que soit le bulletin.").assertExists()
        rule.onNodeWithText("Un pas de 1° · 30° par défaut").assertExists()
        rule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(30f, 25f..35f, 9))).performSemanticsAction(
            SemanticsActions.SetProgress,
        ) { it(28f) }
        rule.onNodeWithText("28°").assertExists()
        rule.onNodeWithText("OK").performClick()
        assertEquals(listOf(28), chosen)
        rule.onNodeWithText("30° · les pentes plus douces restent sans couleur").performClick()
        rule.onNodeWithText("Annuler").performClick()
        assertEquals(listOf(28), chosen)
    }

    @Test
    fun renderDialog() {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        show()
        rule.onNodeWithText("30° · les pentes plus douces restent sans couleur").performClick()
        rule.waitForIdle()
        val bitmap = rule.onNode(isDialog()).captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, "47-pente-minimale.png")).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test
    fun render() {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        show()
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, "46-fiche-risque.png")).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeSheet() {
        DarkLargeText.largeText()
        show()
        DarkLargeText.save(rule, "fiche-risque")
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "w320dp-h914dp-night-xhdpi")
    fun darkLargeMinSlope() {
        DarkLargeText.largeText()
        show()
        rule.onNodeWithText("30° · les pentes plus douces restent sans couleur").performClick()
        DarkLargeText.save(rule, "pente-minimale", dialog = true)
    }

    private companion object {
        val MAP = Color(0xFFF3EEE4)
    }
}
