package fr.toolmap.avalanche

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import fr.toolmap.DarkLargeText
import fr.toolmap.core.avalanche.BannerHiding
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
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The ✕ of the banners (answer « Pente 35 », b, 2026-12-15, aperçus `66-B-*`): it puts the banner away into the
 * « Légende » pill; the banner stays away on any massif and with any bulletin until the level at the centre rises above
 * that of the ✕, then comes back once. With `-Ptoolmap.renders=<folder>`, the renders set beside the aperçus.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class BannerHideTest {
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

    private val risk = LayerStack().add(RiskLayer.SOURCE_ID)

    private val slopes =
        LayerStack().add(BulletinTargets.IGN_SLOPES).let { it.setOpacity("l1", 0.3f).setBulletinOpacity("l1", true) }

    private var hidden by mutableStateOf(BannersHidden())
    private var centre by mutableStateOf<RiskBulletins.Centre?>(RiskBulletins.Centre(3, example))
    private val hides = mutableListOf<Pair<Boolean, Int?>>()
    private val shows = mutableListOf<Boolean>()

    private fun show(
        stack: LayerStack,
        dark: Boolean = false,
    ) {
        rule.setContent {
            ToolMapTheme(darkTheme = dark) {
                Box(Modifier.width(411.dp).background(MAP).padding(horizontal = 12.2.dp, vertical = 8.dp)) {
                    BulletinBanner(
                        stack,
                        centre,
                        minSlope = 30,
                        onBulletin = {},
                        onRetry = {},
                        hidden = hidden,
                        onHide = { slopes, level ->
                            hides += slopes to level
                            val at = BannerHiding.hiddenAt(level)
                            hidden = if (slopes) hidden.copy(slopes = at) else hidden.copy(risk = at)
                        },
                        onShow = { slopes ->
                            shows += slopes
                            hidden = if (slopes) hidden.copy(slopes = 0) else hidden.copy(risk = 0)
                        },
                    )
                }
            }
        }
    }

    @Test
    fun `the cross puts the banner of the risk layer away at the highest level of the bulletin`() {
        show(risk)
        rule.onNodeWithText("Risque d'avalanche · Mont-Blanc").assertExists()
        rule.onNodeWithContentDescription("Ranger le bandeau dans la légende").performClick()
        assertEquals(listOf<Pair<Boolean, Int?>>(false to 3), hides)
        rule.onNodeWithText("Risque d'avalanche · Mont-Blanc").assertDoesNotExist()
    }

    @Test
    fun `put away, it stays away on another massif and with a new bulletin at the same level`() {
        hidden = BannersHidden(risk = 3)
        show(risk)
        rule.onNodeWithText("Risque d'avalanche · Mont-Blanc").assertDoesNotExist()
        centre = RiskBulletins.Centre(4, example.copy(massif = 4, name = "Beaufortain", levels = setOf(1, 3)))
        rule.onNodeWithText("Risque d'avalanche · Beaufortain").assertDoesNotExist()
        assertEquals(emptyList<Boolean>(), shows)
    }

    @Test
    fun `the level rising above that of the cross brings it back, once`() {
        hidden = BannersHidden(risk = 2)
        show(risk)
        rule.onNodeWithText("Risque d'avalanche · Mont-Blanc").assertExists()
        rule.waitForIdle()
        assertEquals(listOf(false), shows)
        assertEquals(BannersHidden(), hidden)
    }

    @Test
    fun `the banner of IGN Pentes has the same cross, with a choice of its own`() {
        hidden = BannersHidden(risk = 5)
        show(slopes)
        rule.onNodeWithText("IGN Pentes · bulletin Mont-Blanc").assertExists()
        rule.onNodeWithContentDescription("Ranger le bandeau dans la légende").performClick()
        assertEquals(listOf<Pair<Boolean, Int?>>(true to 3), hides)
        rule.onNodeWithText("IGN Pentes · bulletin Mont-Blanc").assertDoesNotExist()
    }

    @Test
    fun `a grey banner, without a level, has no cross and stays`() {
        hidden = BannersHidden(risk = 5)
        centre = RiskBulletins.Centre(3, null, expired = LocalDateTime.of(2026, 12, 7, 16, 0))
        show(risk)
        rule.onNodeWithText("Bulletin du 7 déc. expiré").assertExists()
        rule.onNodeWithContentDescription("Ranger le bandeau dans la légende").assertDoesNotExist()
    }

    /** The warning of the source line is never cut, even at 1.3 times the text (aperçu `66-B-ouvert-sombre-13`). */
    @Test
    fun `at 1,3 times the text the warning is whole`() {
        RuntimeEnvironment.setFontScale(1.3f)
        show(risk, dark = true)
        val layouts = mutableListOf<TextLayoutResult>()
        rule
            .onNodeWithText("n'est pas sûre.", substring = true, useUnmergedTree = true)
            .fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult]
            .action
            ?.invoke(layouts)
        val layout = layouts.single()
        assertFalse(layout.hasVisualOverflow, "warning cut: ${layout.lineCount} lines")
        assertTrue(layout.lineCount >= 3, "${layout.lineCount} lines at ×1,3")
    }

    @Test
    fun renderOpen() = renderWith("66-code-B-ouvert-clair") { show(risk) }

    /** Dark theme, text 1.3 times larger: aperçu `66-B-ouvert-sombre-13`. */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeOpen() {
        DarkLargeText.largeText()
        show(risk, dark = true)
        DarkLargeText.save(rule, "66-code-B-ouvert")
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
