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
import fr.toolmap.core.avalanche.BulletinTargets
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.avalanche.RiskSummary
import fr.toolmap.core.layers.LayerStack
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
 * The banner of IGN Pentes « selon le bulletin » (P41.1.8.4, aperçu `08-ign-bulletin`) and the choice of the banner
 * under the pills; with `-Ptoolmap.renders=<folder>`, its render at 2 px per dp.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class SlopesBannerTest {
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

    private val slopes =
        LayerStack().add(BulletinTargets.IGN_SLOPES).let { stack ->
            stack.setOpacity("l1", 0.3f).setBulletinOpacity("l1", true)
        }

    private fun show(
        stack: LayerStack,
        centre: RiskBulletins.Centre?,
        onBulletin: (Int) -> Unit = {},
    ) {
        rule.setContent {
            ToolMapTheme {
                Box(Modifier.width(411.dp).background(MAP).padding(horizontal = 12.2.dp, vertical = 8.dp)) {
                    BulletinBanner(stack, centre, minSlope = 30, onBulletin = onBulletin, onRetry = {})
                }
            }
        }
    }

    @Test
    fun `the lines of the aperçu and « Bulletin »`() {
        val opened = mutableListOf<Int>()
        show(slopes, RiskBulletins.Centre(3, example)) { opened += it }
        rule.onNodeWithText("IGN Pentes · bulletin Mont-Blanc").assertExists()
        rule
            .onNodeWithText(
                "Opacité\u00A0: 75\u00A0% sur les versants NW à E au-dessus de 2200 m (niveau 3), 55\u00A0% en " +
                    "dessous\u00A0; 30\u00A0% ailleurs",
            ).assertExists()
        rule.onNodeWithText("Météo-France, 8 déc. à 16:00 · les couleurs disent la pente").assertExists()
        rule.onNodeWithContentDescription("Classes de pente d'IGN : 30-35°, 35-40°, 40-45°, 45° et +").assertExists()
        rule.onNodeWithText("Bulletin").performClick()
        assertEquals(listOf(3), opened)
    }

    @Test
    fun `the stronger level below, or one level on every aspect`() {
        show(slopes, RiskBulletins.Centre(3, example.copy(split = RiskSummary.Split.Altitude(2, 3, 2200))))
        rule
            .onNodeWithText(
                "Opacité\u00A0: 75\u00A0% sur les versants NW à E en dessous de 2200 m (niveau 3), 55\u00A0% " +
                    "au-dessus\u00A0; 30\u00A0% ailleurs",
            ).assertExists()
    }

    @Test
    fun `one level and no aspect marked`() {
        val one = example.copy(levels = setOf(2), split = RiskSummary.Split.One(2), aspects = 0)
        show(slopes, RiskBulletins.Centre(3, one))
        rule
            .onNodeWithText("Opacité\u00A0: 75\u00A0% sur tous les versants (niveau 2)\u00A0; 30\u00A0% ailleurs")
            .assertExists()
    }

    @Test
    fun `the risk layer above keeps its own banner`() {
        show(slopes.add(RiskLayer.SOURCE_ID), RiskBulletins.Centre(3, example))
        rule.onNodeWithText("Risque d'avalanche · Mont-Blanc").assertExists()
        rule.onNodeWithText("IGN Pentes · bulletin Mont-Blanc").assertDoesNotExist()
    }

    @Test
    fun `IGN Pentes above the risk layer shows its banner`() {
        val stack =
            LayerStack()
                .add(RiskLayer.SOURCE_ID)
                .add(BulletinTargets.IGN_SLOPES)
                .setOpacity("l2", 0.3f)
                .setBulletinOpacity("l2", true)
        show(stack, RiskBulletins.Centre(3, example))
        rule.onNodeWithText("IGN Pentes · bulletin Mont-Blanc").assertExists()
        rule.onNodeWithText("Risque d'avalanche · Mont-Blanc").assertDoesNotExist()
    }

    @Test
    fun `no banner without « Selon le bulletin » or without a bulletin`() {
        show(slopes.setBulletinOpacity("l1", false), RiskBulletins.Centre(3, example))
        rule.onNodeWithText("IGN Pentes · bulletin Mont-Blanc").assertDoesNotExist()
    }

    @Test
    fun `no banner out of every massif`() {
        show(slopes, null)
        rule.onNodeWithText("Bulletin").assertDoesNotExist()
    }

    @Test
    fun render() {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        show(slopes, RiskBulletins.Centre(3, example))
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, "52-bandeau-ign.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeSlopes() {
        DarkLargeText.largeText()
        show(slopes, RiskBulletins.Centre(3, example))
        DarkLargeText.save(rule, "bandeau-ign")
    }

    private companion object {
        val MAP = Color(0xFFF3EEE4)
    }
}
