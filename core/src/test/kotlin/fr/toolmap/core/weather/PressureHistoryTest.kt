package fr.toolmap.core.weather

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PressureHistoryTest {
    private fun point(minute: Long) = PressurePoint(minute, 1012.0, 800.0, WeatherState.REST)

    @Test
    fun `the history goes forward and keeps 72 hours`() {
        val history = PressureHistory()
        assertTrue(history.add(point(1_000L)))
        assertFalse(history.add(point(1_000L)))
        assertFalse(history.add(point(990L)))
        assertTrue(history.add(point(1_005L)))
        assertEquals(listOf(1_000L, 1_005L), history.points.map { it.minute })
        assertTrue(history.add(point(1_000L + 72 * 60)))
        // The point of 1 000 is exactly 72 h old: kept; the next one pushes it out.
        assertEquals(3, history.points.size)
        assertTrue(history.add(point(1_001L + 72 * 60)))
        assertEquals(listOf(1_005L, 1_000L + 72 * 60, 1_001L + 72 * 60), history.points.map { it.minute })
    }

    @Test
    fun `points read from a file are put in order`() {
        val history = PressureHistory(listOf(point(30L), point(10L), point(20L), point(20L)))
        assertEquals(listOf(10L, 20L, 30L), history.points.map { it.minute })
        assertEquals(30L, history.last?.minute)
    }
}
