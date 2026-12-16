package fr.toolmap.received

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import fr.toolmap.core.geo.PositionExtractor
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLog
import org.robolectric.shadows.ShadowLooper
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The sheet « Position reçue » opens at its full height (`img/n12-5.png`): on a phone of 360 dp with the font at 1.3,
 * the row « Enregistrer comme waypoint · Copier les coordonnées » shows whole from the start, not under the fold of a
 * half-open sheet.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h640dp-xhdpi")
class ReceivedSheetHeightTest {
    @get:Rule
    val rule = createComposeRule()

    /** What the sheet says it covers, for the map. */
    private var sheetPx = 0

    private fun show(
        text: String,
        banner: Boolean,
        from: State<Pair<Double, Double>?> = mutableStateOf(45.0800 to 6.0600),
        steps: Int = SETTLE_STEPS,
        fontScale: Float = FONT_SCALE,
    ) {
        Locale.setDefault(Locale.FRANCE)
        // The trace of the sheet (SheetTrace) in the output of the test.
        ShadowLog.stream = System.out
        val found = PositionExtractor.extract(text)
        val received = ReceivedText(text, found, selected = 0, serial = 1)
        rule.mainClock.autoAdvance = false
        // The font of the system: the sheet has its own window, which does not take a LocalDensity of the test.
        RuntimeEnvironment.setFontScale(fontScale)
        rule.setContent {
            run {
                ToolMapTheme(darkTheme = false) {
                    ReceivedOverlay(
                        received = received,
                        from = from.value,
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
                        onSheetHeight = { sheetPx = it },
                    )
                }
            }
        }
        settle(steps)
    }

    private fun settle(steps: Int = SETTLE_STEPS) =
        repeat(steps) {
            rule.mainClock.advanceTimeBy(SETTLE_STEP_MS)
            ShadowLooper.idleMainLooper()
        }

    @Test
    fun `the two tiles are as high as each other when one name takes two lines`() {
        // At 360 dp and 1.0, « Enregistrer comme waypoint » takes two lines, « Copier les coordonnées » one.
        show("Rdv au parking du télésiège des Marmottes 45.0921, 6.0703 à 8h", banner = false, fontScale = 1f)
        val save = rule.onNodeWithText("Enregistrer comme waypoint").fetchSemanticsNode().size.height
        val copy = rule.onNodeWithText("Copier les coordonnées").fetchSemanticsNode().size.height
        assertEquals(save, copy)
    }

    @Test
    fun `the icons of the two tiles are on one line when only one name takes two lines`() {
        show("Rdv au parking du télésiège des Marmottes 45.0921, 6.0703 à 8h", banner = false, fontScale = 1f)
        // The names start under their icons: the same top means the icons are on one line.
        val save = rule.onNodeWithText("Enregistrer comme waypoint", useUnmergedTree = true).fetchSemanticsNode()
        val copy = rule.onNodeWithText("Copier les coordonnées", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals(save.positionOnScreen.y, copy.positionOnScreen.y)
    }

    @Test
    fun `the sheet tells the map its whole height, the drag handle once`() {
        val screen = ApplicationProvider.getApplicationContext<Application>().resources.displayMetrics.heightPixels
        // Without the card, the sheet draws its handle (48 dp) above the content: what it covers starts at the handle.
        show("Rdv au parking du télésiège des Marmottes 45.0921, 6.0703 à 8h", banner = false)
        val handle = rule.onNodeWithContentDescription("Drag handle", substring = true).fetchSemanticsNode()
        assertEquals(screen - sheetPx, handle.positionOnScreen.y.toInt())
    }

    @Test
    fun `the sheet under its card tells the map the card and the sheet, no handle more`() {
        val screen = ApplicationProvider.getApplicationContext<Application>().resources.displayMetrics.heightPixels
        show("https://jrrocks.github.io/ToolMap/p#45.0921,6.0703,1824,5,1796736720", banner = true)
        val title = rule.onNodeWithText("Ouvrir ces liens directement dans ToolMap").fetchSemanticsNode()
        val top = screen - sheetPx
        // The card starts where the sheet says: its title a padding under it, not 48 dp more.
        val gap = title.positionOnScreen.y - top
        assertTrue(gap in 0f..(24 * 2f), "title at ${title.positionOnScreen.y}, sheet from $top")
    }

    private fun grows(steps: Int) {
        // The screen made again (a change of theme): the position comes back while the sheet opens.
        val from = mutableStateOf<Pair<Double, Double>?>(null)
        show(
            "Rdv au parking du télésiège des Marmottes 45.0921, 6.0703 à 8h",
            banner = false,
            from = from,
            steps = steps,
        )
        // Applied at once. A write outside a snapshot waits for Compose's global snapshot manager, whose dispatcher all
        // the tests of this JVM share: an earlier test can leave it stuck (Robolectric empties the main looper between
        // tests), and a sheet already still then never sees the position (the joint suite of P41).
        Snapshot.withMutableSnapshot { from.value = 45.0800 to 6.0600 }
        settle()
        rule.onNodeWithText("depuis votre position", useUnmergedTree = true).fetchSemanticsNode()
        assertWhole("Enregistrer comme waypoint")
        assertWhole("Copier les coordonnées")
    }

    @Test
    fun `the sheet grown by the distance as it opens still shows its last row`() = grows(steps = 2)

    @Test
    fun `the sheet grown by the distance at once still shows its last row`() = grows(steps = 0)

    @Test
    fun `the sheet grown by the distance once open still shows its last row`() = grows(steps = SETTLE_STEPS)

    @Test
    fun `at the font 2_0 no word of the tiles is cut`() {
        show("Rdv au parking du télésiège des Marmottes 45.0921, 6.0703 à 8h", banner = false, fontScale = 2f)
        assertNoWordCut("Enregistrer comme waypoint")
        assertNoWordCut("Copier les coordonnées")
    }

    /** Every line of [text] ends between two words, and nothing is left out of the lines shown. */
    private fun assertNoWordCut(text: String) {
        val node = rule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
        val results = ArrayList<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        val layout = results.single()
        val lines = (0 until layout.lineCount).map { text.substring(layout.getLineStart(it), layout.getLineEnd(it)) }
        assertFalse(layout.hasVisualOverflow, "« $text » does not fit: $lines, ${layout.size} in ${node.size}")
        for (line in 0 until layout.lineCount - 1) {
            val end = layout.getLineEnd(line)
            assertTrue(text[end - 1] == ' ' || text[end] == ' ', "« $text » cut at « ${text.substring(0, end)} »")
        }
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
