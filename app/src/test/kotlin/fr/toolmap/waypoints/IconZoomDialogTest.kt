package fr.toolmap.waypoints

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import fr.toolmap.core.track.IconZoom
import fr.toolmap.core.track.Waypoint
import fr.toolmap.testing.RenderTheme
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalFormats
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * Battery of P41 (2026-12-20), non-regression of the « Taille au dézoom » dialog (0.4.1228): every choice it offers is
 * given back as is, the current one is ticked, the folder wording, and the waypoint dialog saves what was picked.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w411dp-h914dp")
class IconZoomDialogTest {
    @get:Rule
    val rule = createComposeRule()

    private fun label(value: Int?): String =
        when (value) {
            null -> "Comme le dossier"
            IconZoom.NEVER -> "Toujours en taille pleine"
            else -> "Taille pleine jusqu'au zoom $value"
        }

    @Test
    fun `each choice is given back as is, and the current one is ticked`() {
        var picked: Any? = "nothing"
        var current by mutableStateOf<Int?>(14)
        rule.setContent {
            RenderTheme(night = false) {
                IconZoomDialog(
                    title = "Taille de l'icône au dézoom",
                    current = current,
                    folder = false,
                    onPick = {
                        picked = it
                        current = it
                    },
                    onDismiss = {},
                )
            }
        }
        val choices = listOf(null, IconZoom.NEVER) + IconZoom.ZOOMS
        for (value in choices) {
            rule.onNode(hasScrollAction()).performScrollToNode(hasText(label(value)))
            rule.onNodeWithText(label(value)).performClick()
            rule.waitForIdle()
            assertEquals(value, picked, "the row « ${label(value)} »")
            rule.onNodeWithText(label(value)).assertIsSelected()
        }
        // One choice ticked at a time.
        rule.onNode(hasScrollAction()).performScrollToNode(hasText(label(IconZoom.ZOOMS.first)))
        rule.onNodeWithText(label(IconZoom.ZOOMS.first)).assertIsNotSelected()
    }

    @Test
    fun `a value no row offers ticks no row, and a folder says « parent »`() {
        rule.setContent {
            RenderTheme(night = false) {
                IconZoomDialog(title = "Taille des icônes", current = 99, folder = true, onPick = {}, onDismiss = {})
            }
        }
        rule.onNodeWithText("Comme le dossier parent (sinon taille pleine)").assertIsNotSelected()
        rule.onNodeWithText("Toujours en taille pleine").assertIsNotSelected()
    }

    @Test
    fun `cancel dismisses without a pick`() {
        var picked = false
        var dismissed = false
        rule.setContent {
            RenderTheme(night = false) {
                IconZoomDialog("Taille", current = null, folder = false, onPick = { picked = true }, onDismiss = {
                    dismissed =
                        true
                })
            }
        }
        rule.onNodeWithText("Annuler").performClick()
        rule.waitForIdle()
        assertEquals(true, dismissed)
        assertEquals(false, picked)
    }

    // A text field in a dialog never lets Robolectric go idle on a screen wider than 320 dp (LargeFontTest): the
    // waypoint dialog is laid out on a 320 dp screen.
    @Test
    @Config(qualifiers = "fr-rFR-w320dp-h700dp")
    fun `the waypoint dialog shows its setting, and saves the one picked`() {
        var saved: Waypoint? = null
        // The clock is driven by hand, as in LargeFontTest.
        rule.mainClock.autoAdvance = false
        rule.setContent {
            RenderTheme(night = false) {
                CompositionLocalProvider(LocalFormats provides Formats()) {
                    WaypointDialog(
                        initial = Waypoint(45.0, 6.0, name = "Col", fullSizeZoom = 14),
                        start = 45.0 to 6.0,
                        defaultName = "Waypoint 1",
                        center = { 45.0 to 6.0 },
                        terrainElevation = { _, _ -> null },
                        onSave = { saved = it },
                        onSaveAndGo = {},
                        onDismiss = {},
                    )
                }
            }
        }
        settle()
        rule.onNodeWithText("Taille au dézoom : pleine jusqu'au zoom 14").performScrollTo().tap()
        settle()
        rule.onNodeWithText("Toujours en taille pleine").tap()
        settle()
        rule.onNodeWithText("Taille au dézoom : toujours pleine").performScrollTo().tap()
        settle()
        // « Comme le dossier » is the first row, shown without scrolling.
        rule.onNodeWithText(label(null)).tap()
        settle()
        rule.onNodeWithText("Taille au dézoom : comme le dossier").assertExists()
        rule.onNodeWithText("Enregistrer").tap()
        settle()
        val back = assertNotNull(saved)
        assertNull(back.fullSizeZoom, "« comme le dossier » saved as null")
        assertEquals("Col", back.name)
    }

    /** The click by its semantics action: with the clock driven by hand, a click by touch is never delivered. */
    private fun androidx.compose.ui.test.SemanticsNodeInteraction.tap() =
        performSemanticsAction(SemanticsActions.OnClick)

    private fun settle() {
        rule.mainClock.advanceTimeBy(SETTLE_MS)
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        rule.mainClock.advanceTimeBy(SETTLE_MS)
    }

    private companion object {
        const val SETTLE_MS = 200L
    }
}
