package fr.toolmap.tutorial

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import fr.toolmap.R
import fr.toolmap.core.tutorial.RecommendedMaps
import fr.toolmap.core.tutorial.TutorialFlow
import fr.toolmap.core.tutorial.TutorialStep
import fr.toolmap.core.tutorial.TutorialTarget
import fr.toolmap.core.tutorial.WelcomeCountry
import fr.toolmap.map.LocationMode
import fr.toolmap.map.MainMenuPanel
import fr.toolmap.map.MainMenuState
import fr.toolmap.map.MapBottomBar
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The tutorial (P41.17.3, `docs/specs/first-launch.md` § 3.2): welcome, steps, bubble, Back, targets. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h891dp")
class TutorialLayerTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val targets = TutorialTargets()
    private var flow by mutableStateOf<TutorialFlow?>(TutorialFlow.tour())
    private var closed = 0
    private var guide = 0
    private val chosen = mutableListOf<String>()

    /** Every target of the tour on the screen, then the tutorial over it. */
    private fun setContent(withTargets: Boolean = true) {
        rule.setContent {
            CompositionLocalProvider(LocalTutorialTargets provides targets) {
                Box(Modifier.fillMaxSize()) {
                    if (withTargets) {
                        Column {
                            for (target in TutorialTarget.entries) {
                                Box(Modifier.size(80.dp, 20.dp).tutorialTarget(target))
                            }
                        }
                    }
                    flow?.let { current ->
                        TutorialLayer(
                            flow = current,
                            targets = targets,
                            bottomPadding = 0.dp,
                            welcome =
                                WelcomeState(
                                    country = WelcomeCountry.FRANCE,
                                    chosen = RecommendedMaps.RANDO_ETE,
                                    onChoose = { chosen += it.key },
                                    onChangeCountry = {},
                                ),
                            pictureOf = { StepPicture.None },
                            onNoRoom = {},
                            onFlow = { next ->
                                if (next == null) closed++
                                flow = next
                            },
                            onGuide = { guide++ },
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `the welcome offers the maps of France, Passer le tuto closes, Faire le tour opens step 1`() {
        setContent()
        rule.onNodeWithText("Bienvenue dans ToolMap").assertExists()
        rule.onNodeWithText("six étapes", substring = true).assertExists()
        rule.onNodeWithText("Conseillée").assertExists()
        rule.onNodeWithText("OpenStreetMap").performClick()
        assertEquals(listOf("osm"), chosen)
        rule.onNodeWithText("Faire le tour").performClick()
        assertEquals(TutorialStep.PRINT, flow?.step)
        flow = TutorialFlow.tour()
        rule.onNodeWithText("Passer le tuto").performClick()
        assertNull(flow)
        assertEquals(1, closed)
    }

    @Test
    fun `the tour goes through every step with a bubble of the same height, then Terminer closes`() {
        flow = TutorialFlow.tour().next()
        setContent()
        val heights = mutableSetOf<Float>()
        for (number in 1..6) {
            rule.onNodeWithText("$number sur 6", substring = true, useUnmergedTree = true).assertExists()
            heights += rule.onNodeWithTag(BUBBLE_TAG).getBoundsInRoot().height.value
            rule.onNodeWithText("Suivant").performClick()
        }
        assertEquals(1, heights.size, "the bubble keeps its height: $heights")
        rule.onNodeWithText("C'est tout !", useUnmergedTree = true).assertExists()
        // The end has no next step: its bubble fits its text, shorter than the bubble of the steps.
        val end = rule.onNodeWithTag(BUBBLE_TAG).getBoundsInRoot().height.value
        assertTrue(end < heights.single(), "end $end, steps $heights")
        rule.onNodeWithText("Terminer").performClick()
        assertNull(flow)
        assertEquals(1, closed)
    }

    @Test
    fun `Passer le tuto closes from each numbered step`() {
        setContent()
        for (index in 0 until 6) {
            flow = TutorialFlow.tour().copy(index = index)
            rule.onNodeWithText("Passer le tuto").performClick()
            assertNull(flow)
        }
        assertEquals(6, closed)
    }

    @Test
    fun `Back comes back one step, and closes from the welcome`() {
        flow = TutorialFlow.tour().copy(index = 1)
        setContent()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        assertEquals(TutorialStep.PRINT, flow?.step)
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        assertTrue(flow!!.atWelcome)
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        assertNull(flow)
    }

    @Test
    fun `a line of the guide has Guide and OK, and Back goes back to the list`() {
        flow = TutorialFlow.line(TutorialStep.SKETCH)
        setContent()
        rule.onNodeWithText("OK").assertExists()
        rule.onNodeWithText("Guide").performClick()
        assertEquals(1, guide)
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        assertEquals(2, guide)
        rule.onNodeWithText("OK").performClick()
        assertNull(flow)
    }

    @Test
    fun `a step whose targets are missing shows after its wait, without holes`() {
        flow = TutorialFlow.tour().copy(index = 0)
        rule.mainClock.autoAdvance = false
        setContent(withTargets = false)
        rule.mainClock.advanceTimeBy(500)
        rule.onNodeWithTag(BUBBLE_TAG).assertDoesNotExist()
        rule.mainClock.advanceTimeBy(2_500)
        rule.onNodeWithTag(BUBBLE_TAG).assertExists()
    }

    @Test
    fun `the menu and the bar record where the targets of their steps are`() {
        rule.setContent {
            CompositionLocalProvider(LocalTutorialTargets provides targets) {
                Column {
                    MainMenuPanel(
                        state = MainMenuState(showCoordinates = false, measureAllowed = true, printAllowed = true),
                        onAction = {},
                        onCoordinates = {},
                        maxHeight = 2000.dp,
                        unfoldMore = true,
                    )
                    MapBottomBar(
                        locationMode = LocationMode.FREE,
                        tracksOpen = false,
                        positionOpen = false,
                        onMenu = {},
                        onMaps = {},
                        onTracks = {},
                        onPosition = {},
                        onPositionLongPress = {},
                    )
                }
            }
        }
        rule.waitForIdle()
        for (target in listOf(
            TutorialTarget.MENU_PRINT,
            TutorialTarget.MENU_NIGHT,
            TutorialTarget.MENU_MORE,
            TutorialTarget.MORE_GUIDE,
            TutorialTarget.TAB_MENU,
            TutorialTarget.TAB_MAPS,
            TutorialTarget.TAB_TRACKS,
            TutorialTarget.TAB_POSITION,
        )) {
            assertTrue(target in targets.bounds, "$target recorded")
        }
    }

    @Test
    fun `a path never breaks at its arrow`() {
        val paths =
            listOf(
                R.string.tuto_print_path,
                R.string.tuto_share_path,
                R.string.tuto_elevation_path,
                R.string.tuto_colours_path,
                R.string.tuto_sketch_path,
                R.string.tuto_red_path,
                R.string.tuto_end_path,
            )
        for (id in paths) {
            val path = rule.activity.getString(id)
            assertTrue("▸" in path)
            assertEquals(path.count { it == '▸' }, Regex(" ▸ ").findAll(path).count(), path)
            assertTrue(" ▸" !in path && "▸ " !in path, path)
        }
    }
}
