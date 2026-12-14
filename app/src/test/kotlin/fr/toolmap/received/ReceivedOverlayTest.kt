package fr.toolmap.received

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import fr.toolmap.MainActivity
import fr.toolmap.ReceivedLinks
import fr.toolmap.core.geo.NavTarget
import fr.toolmap.core.geo.PositionExtractor
import fr.toolmap.core.track.Waypoint
import fr.toolmap.ui.theme.ToolMapTheme
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The screens of a received text (P41.10.5, docs/specs/sans-reseau.md § 2.3): the sheet of one position (`a4-3a`), the
 * list of several (`a4-4a`) and « Aucune position dans ce texte » (`a4-4b`), and what their buttons hand over.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h760dp-xxhdpi")
class ReceivedOverlayTest {
    @get:Rule
    val rule = createComposeRule()

    private val locale = Locale.getDefault()

    @Before
    fun setUp() = Locale.setDefault(Locale.FRANCE)

    @After
    fun tearDown() = Locale.setDefault(locale)

    private var goTo: NavTarget? = null
    private var saved: WaypointPrefillFromText? = null
    private var savedAll: List<Waypoint>? = null
    private var selected: Int? = -1
    private var link: String? = null
    private var searched: String? = null
    private var dismissed = false

    private fun show(
        text: String,
        selectedIndex: Int? = null,
    ) {
        val found = PositionExtractor.extract(text)
        val received =
            ReceivedText(
                text,
                found,
                selected =
                    selectedIndex ?: if (found.positions.size ==
                        1
                    ) {
                        0
                    } else {
                        null
                    },
                serial = 1,
            )
        rule.mainClock.autoAdvance = false
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                ReceivedOverlay(
                    received = received,
                    from = null,
                    terrainElevation = { _, _ -> 1824.0 },
                    onSelect = { selected = it },
                    onGoTo = { goTo = it },
                    onSave = { saved = it },
                    onSaveAll = { savedAll = it },
                    onCopy = {},
                    onOpenWith = {},
                    onOpenLink = { link = it },
                    onSearch = { searched = it },
                    onDismiss = { dismissed = true },
                )
            }
        }
        settle()
    }

    @Test
    fun `one position gives its sheet`() {
        show("Rdv au parking 45.0921, 6.0703 à 8h")
        rule.onNodeWithText("parking").assertExists()
        rule.onNodeWithText("1824 m · 45.09210, 6.07030").assertExists()
        rule.onNodeWithText("Rdv au parking 45.0921, 6.0703 à 8h").assertExists()
        rule.onNodeWithText("Enregistrer comme waypoint").performClick()
        settle()
        val prefill = assertNotNull(saved)
        assertEquals("parking", prefill.name)
        assertEquals(1824.0, prefill.altitude)
        assertEquals("Rdv au parking 45.0921, 6.0703 à 8h", prefill.description)
        rule.onNodeWithText("Aller vers ce point").performClick()
        settle()
        assertEquals(45.0921, assertNotNull(goTo).lat, 1e-9)
    }

    @Test
    fun `a ToolMap page gives the time and accuracy of the reading`() {
        show("https://jrrocks.github.io/ToolMap/p#45.0921,6.0703,1824,5,1796736720")
        rule.onNodeWithText("Position reçue").assertExists()
        rule.onNodeWithText("1824 m · 45.09210, 6.07030").assertExists()
        // Not of today: the day comes before the hour (2026-12-08, 13:32 UTC).
        rule.onNodeWithText("relevée le 08/12 à ", substring = true).assertExists()
        rule.onNodeWithText(" · ±\u00A05\u00A0m", substring = true).assertExists()
    }

    @Test
    fun `several positions give a numbered list`() {
        show("Parking 45.0921, 6.0703 · télésiège 45.0945, 6.0738 · lac 45.0962, 6.0683")
        rule.onNodeWithText("3 positions dans ce texte").assertExists()
        rule.onNodeWithText("télésiège").performClick()
        settle()
        assertEquals(1, selected)
        rule.onNodeWithText("Tout enregistrer").performClick()
        settle()
        assertEquals(listOf("Parking", "télésiège", "lac"), assertNotNull(savedAll).map { it.name })
    }

    @Test
    fun `no position offers the link and the words`() {
        show("Parking du Pic Blanc demain 8h https://maps.app.goo.gl/7Kq2wX")
        rule.onNodeWithText("Aucune position dans ce texte").assertExists()
        rule.onNodeWithText("Chercher « Pic Blanc »").performClick()
        settle()
        assertEquals("Pic Blanc", searched)
        rule.onNodeWithText("Ouvrir le lien").performClick()
        settle()
        assertEquals("https://maps.app.goo.gl/7Kq2wX", link)
        rule.onNodeWithText("Fermer").performClick()
        settle()
        assertTrue(dismissed)
    }

    @Test
    fun `the links that open a position`() {
        assertTrue(ReceivedLinks.isPositionLink("geo:45.0921,6.0703"))
        assertTrue(ReceivedLinks.isPositionLink("toolmap://p?d=abc"))
        assertTrue(ReceivedLinks.isPositionLink("https://jrrocks.github.io/ToolMap/p#45.0921,6.0703"))
        assertFalse(ReceivedLinks.isPositionLink("toolmap://join?d=abc"))
        assertFalse(ReceivedLinks.isPositionLink("toolmap://operation?d=abc"))
        assertEquals("fr.toolmap.action.RECEIVED_TEXT", MainActivity.ACTION_RECEIVED_TEXT)
    }

    @Test
    fun `the view model reads the text off the main thread`() {
        val vm = ReceivedViewModel()
        vm.receive("Rdv au parking 45.0921, 6.0703 à 8h")
        runBlocking {
            withTimeout(5_000) {
                while (vm.state.value == null) {
                    ShadowLooper.idleMainLooper()
                    yield()
                }
            }
        }
        val state = assertNotNull(vm.state.value)
        assertEquals(1, state.found.positions.size)
        assertEquals(0, state.selected)
        vm.dismiss()
        assertEquals(null, vm.state.value)
    }

    private fun settle() {
        repeat(SETTLE_STEPS) {
            rule.mainClock.advanceTimeBy(SETTLE_STEP_MS)
            ShadowLooper.idleMainLooper()
        }
    }

    private companion object {
        const val SETTLE_STEPS = 40
        const val SETTLE_STEP_MS = 50L
    }
}
