package fr.toolmap.map

import fr.toolmap.map.ShadowSwap.Step
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The shadow of « Soleil et vue » never leaves the map empty between two times of the sun (essai 19, 2026-12-16). */
class ShadowSwapTest {
    /** The layers of the style, as [ReliefLayers] applies the steps: template and whether drawn fully. */
    private class Style {
        val layers = mutableMapOf<Int, Pair<String, Boolean>>()

        fun apply(steps: List<Step>) {
            for (step in steps) {
                when (step) {
                    is Step.Add -> layers[step.layer.slot] = step.layer.template to !step.faint
                    is Step.Reveal -> layers[step.layer.slot] = step.layer.template to true
                    is Step.Remove -> layers.remove(step.layer.slot)
                }
            }
        }

        val drawn: List<String> get() = layers.values.filter { it.second }.map { it.first }
    }

    private fun t(minute: Int) = "shadow?sun=$minute"

    @Test
    fun theFirstShadowIsDrawnAtOnce() {
        val swap = ShadowSwap()
        val style = Style()
        style.apply(swap.want(t(0)))
        assertEquals(listOf(t(0)), style.drawn)
        assertNull(swap.loading)
    }

    @Test
    fun aNewTimeKeepsTheOldShadowUntilTheNewOneIsLoaded() {
        val swap = ShadowSwap()
        val style = Style()
        style.apply(swap.want(t(0)))
        style.apply(swap.want(t(5)))
        // The tiles of 5 load faintly; the map still draws the shadow of 0, not an empty map.
        assertEquals(listOf(t(0)), style.drawn)
        assertEquals(2, style.layers.size)
        style.apply(swap.idle())
        assertEquals(listOf(t(5)), style.drawn)
        assertEquals(1, style.layers.size)
    }

    /** The playback on a slow phone: a step every second of the screen, the tiles of a step longer to compute. */
    @Test
    fun aSlowPlaybackSkipsStepsButNeverDrawsNoShadow() {
        val swap = ShadowSwap()
        val style = Style()
        style.apply(swap.want(t(0)))
        val shownTimes = mutableListOf(t(0))
        for (step in 1..30) {
            style.apply(swap.want(t(step * 5)))
            // Never more than two shadows asked of the tile server, always one drawn.
            assertTrue(style.layers.size <= 2, "${style.layers.size} layers at step $step")
            assertEquals(1, style.drawn.size, "step $step: ${style.drawn}")
            // The map becomes idle every third step: the tiles took three steps to compute.
            if (step % 3 == 0) {
                style.apply(swap.idle())
                assertEquals(1, style.drawn.size)
                shownTimes += style.drawn.single()
            }
        }
        // The shadow followed the playback, skipping steps rather than stopping.
        assertEquals(listOf(t(0), t(5), t(15), t(30), t(45)), shownTimes.take(5))
        assertEquals(shownTimes, shownTimes.distinct())
    }

    @Test
    fun aFastPlaybackShowsEveryStep() {
        val swap = ShadowSwap()
        val style = Style()
        style.apply(swap.want(t(0)))
        for (step in 1..12) {
            style.apply(swap.want(t(step * 5)))
            assertEquals(listOf(t((step - 1) * 5)), style.drawn)
            style.apply(swap.idle())
            assertEquals(listOf(t(step * 5)), style.drawn)
        }
    }

    @Test
    fun backToTheShadowDrawnDropsTheOneLoading() {
        val swap = ShadowSwap()
        val style = Style()
        style.apply(swap.want(t(0)))
        style.apply(swap.want(t(5)))
        style.apply(swap.want(t(0)))
        assertEquals(mapOf(0 to (t(0) to true)), style.layers)
        // Idle with nothing loading changes nothing.
        style.apply(swap.idle())
        assertEquals(listOf(t(0)), style.drawn)
    }

    @Test
    fun noShadowRemovesBothLayersAtOnce() {
        val swap = ShadowSwap()
        val style = Style()
        style.apply(swap.want(t(0)))
        style.apply(swap.want(t(5)))
        style.apply(swap.want(null))
        assertTrue(style.layers.isEmpty())
        style.apply(swap.want(t(10)))
        assertEquals(listOf(t(10)), style.drawn)
    }
}
