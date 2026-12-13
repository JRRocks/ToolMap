package fr.toolmap.core.tutorial

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The way through the tutorial (P41.17.3, § 3.2): Suivant, Retour, the end, a line of the guide. */
class TutorialFlowTest {
    @Test
    fun `the tour goes from the welcome through six numbered steps to the end, then closes`() {
        var flow: TutorialFlow? = TutorialFlow.tour()
        assertTrue(flow!!.atWelcome)
        assertNull(flow.number)
        val numbers = mutableListOf<Int?>()
        val steps = mutableListOf<TutorialStep?>()
        while (true) {
            flow = flow!!.next() ?: break
            numbers += flow.number
            steps += flow.step
        }
        assertEquals(listOf(1, 2, 3, 4, 5, 6, null), numbers)
        assertEquals<List<TutorialStep?>>(TutorialSteps.all(), steps)
        assertEquals(6, TutorialFlow.tour().count)
    }

    @Test
    fun `without the red night mode, five steps`() {
        val flow = TutorialFlow.tour(redNight = false)
        assertEquals(5, flow.count)
        assertEquals(TutorialStep.END, flow.steps.last())
    }

    @Test
    fun `Back comes back one step, and closes from the welcome`() {
        val first = TutorialFlow.tour().next()!!
        val second = first.next()!!
        assertEquals(first, second.back())
        assertTrue(first.back()!!.atWelcome)
        assertNull(TutorialFlow.tour().back())
    }

    @Test
    fun `a line of the guide is alone, without a number`() {
        val line = TutorialFlow.line(TutorialStep.COLOURS)
        assertEquals(TutorialStep.COLOURS, line.step)
        assertNull(line.number)
        assertNull(line.next())
        assertNull(line.back())
    }
}
