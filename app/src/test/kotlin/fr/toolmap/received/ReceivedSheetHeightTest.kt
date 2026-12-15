package fr.toolmap.received

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import fr.toolmap.core.geo.PositionExtractor
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.Locale
import kotlin.test.assertTrue

/**
 * The sheet « Position reçue » opens at its full height (`img/n12-5.png`): on a phone of 360 dp with the font at 1.3,
 * the row « Enregistrer comme waypoint · Copier les coordonnées » shows whole from the start, not under the fold of a
 * half-open sheet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h640dp-xhdpi")
class ReceivedSheetHeightTest {
    @get:Rule
    val rule = createComposeRule()

    private fun show(
        text: String,
        banner: Boolean,
    ) {
        Locale.setDefault(Locale.FRANCE)
        val found = PositionExtractor.extract(text)
        val received = ReceivedText(text, found, selected = 0, serial = 1)
        rule.mainClock.autoAdvance = false
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = FONT_SCALE)) {
                ToolMapTheme(darkTheme = false) {
                    ReceivedOverlay(
                        received = received,
                        from = 45.0800 to 6.0600,
                        terrainElevation = { _, _ -> 1824.0 },
                        onSelect = {},
                        onGoTo = {},
                        onSave = {},
                        onSaveAll = {},
                        onCopy = {},
                        onOpenWith = {},
                        onOpenLink = {},
                        onSearch = {},
                        onDismiss = {},
                        banner = if (banner) ({ OpenByDefaultCard({}, {}) }) else null,
                    )
                }
            }
        }
        repeat(SETTLE_STEPS) {
            rule.mainClock.advanceTimeBy(SETTLE_STEP_MS)
            ShadowLooper.idleMainLooper()
        }
    }

    @Test
    fun `the sheet of a text shows its last row whole`() {
        show("Rdv au parking du télésiège des Marmottes 45.0921, 6.0703 à 8h", banner = false)
        assertWhole("Enregistrer comme waypoint")
        assertWhole("Copier les coordonnées")
    }

    @Test
    fun `the sheet of a ToolMap page under its card shows its last row whole`() {
        show("https://jrrocks.github.io/ToolMap/p#45.0921,6.0703,1824,5,1796736720", banner = true)
        assertWhole("Enregistrer comme waypoint")
        assertWhole("Copier les coordonnées")
    }

    /** The text lies inside the screen: its bottom above the bottom of the screen. */
    private fun assertWhole(text: String) {
        val node = rule.onNodeWithText(text).fetchSemanticsNode()
        val bottom = node.positionOnScreen.y + node.size.height
        val screen = ApplicationProvider.getApplicationContext<Application>().resources.displayMetrics.heightPixels
        assertTrue(bottom <= screen, "« $text » ends at $bottom px, under the screen ($screen px)")
    }

    private companion object {
        const val FONT_SCALE = 1.3f
        const val SETTLE_STEPS = 40
        const val SETTLE_STEP_MS = 50L
    }
}
