package fr.toolmap.maps

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import fr.toolmap.core.layers.BlendMode
import fr.toolmap.core.layers.Workspaces
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * « Couverture », the third favourite shipped (P41.12.11, ADR-170, spec `calques-donnees.md` § 3.7): a chip after
 * « Rando été » and « Rando Hiver », whose five maps apply in the order the stack starts with, and that « Rétablir »
 * brings back with the others. The switch of « Hors ligne… » that shows the saved zones, « Zones enregistrées » since
 * (choice 18 a), is checked by `MapsRootPanelTest`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w412dp-h2000dp")
class CouvertureFavoriteTest {
    @get:Rule
    val rule = createComposeRule()

    private val fixture = MapsPanelFixture(builtin = true, dataLayers = true)

    @After
    fun tearDown() = fixture.close()

    private fun setContent() {
        rule.setContent {
            val state by fixture.vm.state.collectAsState()
            MapsRootPanel(
                state = state,
                maps = fixture.maps,
                vm = fixture.vm,
                actions =
                    MapsRootActions(onOpenAvailable = {
                    }, onSaveArea = {}, onOpenDownloads = {}, onOpenStorage = {}),
                currentZoom = 12.0,
                maxHeight = 1900.dp,
            )
        }
    }

    @Test
    fun `Couverture is the third chip, after Rando été and Rando Hiver`() {
        setContent()
        rule.waitUntil { fixture.vm.favorites.value.size == 3 }
        assertEquals(listOf("Rando été", "Rando Hiver", "Couverture"), fixture.vm.favorites.value.map { it.name })
        val left = { name: String -> rule.onNodeWithText(name).fetchSemanticsNode().boundsInRoot.left }
        assertTrue(left("Rando été") < left("Rando Hiver"))
        assertTrue(left("Rando Hiver") < left("Couverture"))
        rule.onNodeWithText("Couverture").performTouchInput { longClick() }
        rule.onNodeWithText("5 cartes · favori fourni").assertExists()
    }

    @Test
    fun `applied, Couverture shows the data layers over OpenStreetMap, the sun shadow on top`() {
        setContent()
        rule.waitUntil { fixture.vm.favorites.value.size == 3 }
        rule.onNodeWithText("Couverture").performClick()
        rule.waitForIdle()
        val stack = fixture.vm.state.value.stack.layers
        assertEquals(Workspaces.couverture.layers.map { it.sourceId }, stack.map { it.sourceId })
        assertEquals(BlendMode.MULTIPLY, stack[1].blend)
        assertEquals(Workspaces.couverture.id, fixture.vm.state.value.favorite)
    }

    @Test
    fun `Rétablir brings back the three favourites shipped`() {
        setContent()
        rule.waitUntil { fixture.vm.favorites.value.size == 3 }
        // One after the other, as from the sheet of each: two deletions at once would race on the list of hidden ones.
        fixture.vm.deleteWorkspace(Workspaces.randoEte.id)
        rule.waitUntil { fixture.vm.favorites.value.size == 2 }
        fixture.vm.deleteWorkspace(Workspaces.couverture.id)
        rule.waitUntil { fixture.vm.favorites.value.size == 1 }
        rule.onNodeWithText("Rétablir (2)").performScrollTo().performClick()
        rule.waitUntil { fixture.vm.favorites.value.size == 3 }
        assertEquals(Workspaces.builtin, fixture.vm.favorites.value)
    }
}
