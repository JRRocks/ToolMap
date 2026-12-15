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
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import fr.toolmap.DarkLargeText
import fr.toolmap.core.avalanche.BulletinTargets
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.RangeLogic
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
 * The layers of the user that follow the bulletin (P41.1.8.3): « Selon le bulletin » on the sheet of IGN Pentes
 * (aperçu `15-fiche`), « Neige du bulletin » in the panel of the conditions (aperçus `02-A-ajout`, `09-neige-propose`);
 * with `-Ptoolmap.renders=<folder>`, their renders at 2 px per dp.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class BulletinLayersTest {
    @get:Rule
    val rule = createComposeRule()

    private val thumbnails =
        MapThumbnails(
            OkHttpClient(),
            SourceRepository(File(createTempDirectory("bulletin-sheet").toFile(), "s"), listOf()),
        )

    private fun sheet(
        on: Boolean,
        onChange: ((Boolean) -> Unit)?,
    ) {
        val noop = {}
        val layer =
            LayerConfig("l5", BulletinTargets.IGN_SLOPES, opacity = 0.3f, displayMinZoom = 13, bulletinOpacity = on)
        rule.setContent {
            ToolMapTheme {
                Box(Modifier.width(411.dp).background(MAP).padding(12.dp)) {
                    BarPanel(
                        maxHeight = 900.dp,
                        header = { LayerSheetBand("IGN Pentes (montagne)", "Rando Hiver", 1, 5, noop, noop) },
                    ) {
                        LayerSheet(
                            layer = layer,
                            name = "IGN Pentes (montagne)",
                            rank = 1,
                            count = 5,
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
                            onBulletinOpacity = onChange,
                        )
                    }
                }
            }
        }
    }

    private fun panel(
        layer: LayerConfig,
        offered: Boolean,
        bulletin: SnowBulletin?,
        onSnow: (Boolean) -> Unit = {},
    ) {
        rule.setContent {
            ToolMapTheme {
                DisplayConditionsPanel(
                    layer = layer,
                    name = "SnowBase Map",
                    currentZoom = 14.0,
                    centerElevation = 1854.0,
                    centerTerrain = null,
                    onZoomRange = { _, _ -> },
                    onElevationRange = { _, _, _: RangeLogic -> },
                    onSlopeRange = { _, _ -> },
                    onAspects = {},
                    onClose = {},
                    snowOffered = offered,
                    snowBulletin = bulletin,
                    onSnowLine = onSnow,
                )
            }
        }
    }

    private val snowBase = LayerConfig("l2", BulletinTargets.SNOWBASE, displayMinElevation = 1550)
    private val montBlanc = SnowBulletin("Mont-Blanc", "8 déc.", 1400, 1800)

    @Test
    fun `« Selon le bulletin » says the opacities and its switch changes the layer`() {
        val changes = mutableListOf<Boolean>()
        sheet(on = false) { changes += it }
        rule
            .onNodeWithText("Opacité 75\u00A0% ou 55\u00A0% sur les versants du bulletin, 30\u00A0% ailleurs")
            .assertExists()
        rule.onNodeWithText("Selon le bulletin").performClick()
        assertEquals(listOf(true), changes)
    }

    @Test
    fun `no line without the bulletins`() {
        sheet(on = false, onChange = null)
        rule.onNodeWithText("Selon le bulletin").assertDoesNotExist()
    }

    @Test
    fun `« Neige du bulletin » is offered only while the bulletins are on`() {
        val changes = mutableListOf<Boolean>()
        panel(snowBase, offered = true, bulletin = null) { changes += it }
        rule.onNodeWithText("Ajouter une condition").performClick()
        rule.onNodeWithText("au-dessus de la limite du jour").assertExists()
        rule.onNodeWithText("Neige du bulletin").performClick()
        assertEquals(listOf(true), changes)
    }

    @Test
    fun `not offered with the bulletins off`() {
        panel(snowBase, offered = false, bulletin = null)
        rule.onNodeWithText("Ajouter une condition").performClick()
        rule.onNodeWithText("Neige du bulletin").assertDoesNotExist()
    }

    @Test
    fun `the line says the snow of the massif at the centre and what stands in for it`() {
        val changes = mutableListOf<Boolean>()
        panel(snowBase.copy(displaySnowLine = true), offered = true, bulletin = montBlanc) { changes += it }
        rule
            .onNodeWithText(
                "Mont-Blanc, 8 déc.\u00A0: dès 1400\u00A0m au nord, 1800\u00A0m au sud, 1600\u00A0m à l'est et à " +
                    "l'ouest. Sans bulletin valable\u00A0: l'altitude ci-dessus, dès 1550\u00A0m.",
            ).assertExists()
        rule.onNodeWithContentDescription("limite du jour", substring = true).assertExists()
        rule.onNodeWithContentDescription("Retirer la condition Neige du bulletin").performClick()
        assertEquals(listOf(false), changes)
    }

    @Test
    fun `without a bulletin at the centre`() {
        panel(snowBase.copy(displaySnowLine = true), offered = true, bulletin = null)
        rule
            .onNodeWithText(
                "Pas de bulletin valable au centre de la carte. Sans bulletin valable\u00A0: l'altitude ci-dessus, " +
                    "dès 1550\u00A0m.",
            ).assertExists()
    }

    @Test
    fun renderSheet() {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        sheet(on = true) {}
        save(folder, "51-fiche-selon-bulletin.png")
    }

    @Test
    fun renderSnow() {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        panel(snowBase.copy(displaySnowLine = true), offered = true, bulletin = montBlanc)
        save(folder, "51-neige-du-bulletin.png")
    }

    private fun save(
        folder: String,
        name: String,
    ) {
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, name)).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeSheet() {
        DarkLargeText.largeText()
        sheet(on = true, onChange = {})
        DarkLargeText.save(rule, "fiche-ign-bulletin")
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeSnow() {
        DarkLargeText.largeText()
        panel(snowBase.copy(displaySnowLine = true), offered = true, bulletin = montBlanc)
        DarkLargeText.save(rule, "panneau-neige")
    }

    private companion object {
        val MAP = Color(0xFFF3EEE4)
    }
}
