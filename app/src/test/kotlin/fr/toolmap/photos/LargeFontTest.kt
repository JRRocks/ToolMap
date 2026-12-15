package fr.toolmap.photos

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import fr.toolmap.testing.LargeFont
import fr.toolmap.tracks.WaypointShareSheet
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.ToolMapTheme
import fr.toolmap.waypoints.WaypointDialog
import fr.toolmap.waypoints.WaypointOrigin
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The sheets and the dialog of the photos with the phone's font at × 1.3 (essai du 2026-12-14 : « …leur direction est
 * souven… », « Enregi »): every text is read whole. A sheet and a dialog have their own window: [LargeFont] sets the
 * scale for them too, which [assertWhole] checks on the title.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w411dp-h914dp-xxhdpi")
class LargeFontTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `the summaries of « Ajouter une photo » are read whole`() {
        show { AddPhotoSheet("Aiguille du Midi", 3, onPick = {}, onDismiss = {}, onTake = {}) }
        assertWhole("Ajouter une photo", scaled = true)
        assertWhole("Jusqu'à 10 photos ; leur direction est souvent inconnue")
        assertWhole("Appareil photo du téléphone, puis la direction")
    }

    @Test
    fun `the summaries of « Partager » are read whole`() {
        show {
            WaypointShareSheet("Aiguille du Midi", 3, 10_800_000L, onPhotos = {}, onKmz = {}, onGpx = {}, onDismiss = {
            }, onGroup = {})
        }
        assertWhole("Partager « Aiguille du Midi »", scaled = true)
        assertWhole("Pour une messagerie : 3 photos, nom et coordonnées")
        assertWhole("Pour une application de cartes, photos comprises · 10,8 Mo")
        assertWhole("Avec une photo réduite (10 Ko) ; dans un groupe seulement")
    }

    /** On a small screen the sheet is taller than half of it: it opens whole, its last line above the bottom. */
    @Test
    @Config(qualifiers = "fr-rFR-w320dp-h700dp-xxhdpi")
    fun `« Partager » opens whole on a small screen`() {
        show {
            WaypointShareSheet("Aiguille du Midi", 3, 10_800_000L, onPhotos = {}, onKmz = {}, onGpx = {}, onDismiss = {
            }, onGroup = {})
        }
        val last =
            rule.onNodeWithText(
                "Sans les photos, comme aujourd'hui",
                useUnmergedTree = true,
            ).fetchSemanticsNode()
        // Half open, the line ends on the screen's edge, under the gesture bar (48 dp at most).
        val density = last.layoutInfo.density.density
        val above = 700 * density - GESTURE_BAR_DP * density
        assertTrue(last.boundsInWindow.bottom <= above, "bottom ${last.boundsInWindow.bottom}, above $above")
    }

    // A text field in a dialog never lets Robolectric go idle on a screen wider than 320 dp (LibraryCreateRenderTest):
    // the dialog is laid out on a 320 dp screen, the narrowest.
    @Test
    @Config(qualifiers = "fr-rFR-w320dp-h700dp-xxhdpi")
    fun `the texts of « Nouveau waypoint » are read whole on a narrow phone`() {
        showWaypointDialog(LARGE)
        assertWhole("Nouveau waypoint", scaled = true)
        // The chip keeps ⇄ (18 dp after 8 dp) on its right, inside its 8 dp padding.
        assertWhole("Votre position · ±\u00A05\u00A0m", room = 34)
        // The three actions do not fit on one row: one under the other, the whole width (Waypoints 24 b).
        listOf("Annuler", "Y aller", "Enregistrer").forEach { assertWhole(it) }
        val save = bounds("Enregistrer")
        val go = bounds("Y aller")
        val cancel = bounds("Annuler")
        assertTrue(save.bottom <= go.top && go.bottom <= cancel.top, "not one under the other: $save, $go, $cancel")
        val saveButton = buttonBounds("Enregistrer")
        assertEquals(saveButton.width, buttonBounds("Y aller").width, "« Enregistrer » and « Y aller » as wide")
        assertEquals(
            (saveButton.left + saveButton.right) / 2,
            (cancel.left + cancel.right) / 2,
            1f,
            "« Annuler » centred",
        )
    }

    /** At the normal size the three actions keep their row, as validated (`02-dialogue.png`). */
    @Test
    @Config(qualifiers = "fr-rFR-w320dp-h700dp-xxhdpi")
    fun `the actions of « Nouveau waypoint » keep one row at the normal size`() {
        showWaypointDialog(1f)
        listOf("Annuler", "Y aller", "Enregistrer").forEach { assertWhole(it) }
        val save = bounds("Enregistrer")
        val go = bounds("Y aller")
        val cancel = bounds("Annuler")
        assertEquals(save.center.y, go.center.y, 1f, "« Y aller » beside « Enregistrer »")
        assertEquals(save.center.y, cancel.center.y, 1f, "« Annuler » on the same row")
        assertTrue(cancel.right < go.left && go.right < save.left, "order: $cancel, $go, $save")
    }

    private fun bounds(text: String) =
        rule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun buttonBounds(text: String) =
        rule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().parent!!.boundsInRoot

    private fun showWaypointDialog(scale: Float) {
        val origin = WaypointOrigin(position = 45.9237 to 6.8694, accuracyMeters = 5.0, center = 45.87754 to 6.88596)
        rule.mainClock.autoAdvance = false
        show(scale) {
            WaypointDialog(
                initial = null,
                start = origin.start,
                defaultName = "Waypoint 1",
                center = { origin.center },
                terrainElevation = { _, _ -> 1035.0 },
                onSave = {},
                onSaveAndGo = {},
                onDismiss = {},
                photos = emptyList(),
                origin = origin,
            )
        }
        rule.mainClock.advanceTimeBy(SETTLE_MS)
    }

    private fun show(
        scale: Float = LARGE,
        content: @Composable () -> Unit,
    ) {
        rule.setContent {
            ToolMapTheme(darkTheme = true) {
                CompositionLocalProvider(LocalFormats provides Formats()) { LargeFont(scale, content = content) }
            }
        }
        if (rule.mainClock.autoAdvance) rule.waitForIdle()
    }

    /**
     * [text] laid out without being cut, with [room] dp left after it in what holds it; when [scaled], also at × 1.3
     * (the window of the sheet or dialog follows).
     */
    private fun assertWhole(
        text: String,
        scaled: Boolean = false,
        room: Int = 0,
    ) {
        val node = rule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
        val layouts = ArrayList<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
        val layout = layouts.single()
        val last = layout.lineCount - 1
        assertEquals(text.length, layout.getLineEnd(last, visibleEnd = true), "« $text » is cut")
        assertFalse(layout.isLineEllipsized(last), "« $text » ends with an ellipsis")
        // Nor cut by what holds it (a button clips its label).
        val holder = node.parent?.boundsInRoot
        if (holder != null) {
            val after = room * node.layoutInfo.density.density
            assertTrue(
                node.boundsInRoot.right + after <= holder.right + 1f,
                "« $text » goes past its holder: ${node.boundsInRoot} in $holder",
            )
        }
        if (scaled) assertEquals(1.3f, layout.layoutInput.density.fontScale, "font scale of « $text »")
    }

    private companion object {
        const val SETTLE_MS = 1_000L
        const val LARGE = 1.3f
    }
}

private const val GESTURE_BAR_DP = 48
