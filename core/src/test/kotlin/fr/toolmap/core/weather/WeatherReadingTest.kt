package fr.toolmap.core.weather

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WeatherReadingTest {
    private val start = 29_500_000L

    @Test
    fun `the last measure, its altitude and its tendency`() {
        // 4 hours of a fall of 1,5 hPa an hour, at rest at 2300 m (the story of the design).
        val points =
            (0..240L step 10).map { m ->
                PressurePoint(start + m, 1016.0 - 1.5 * m / 60.0, 763.38, WeatherState.REST, fromWatch = true)
            }
        val reading = assertNotNull(WeatherReading.of(points, 3.0))
        assertEquals(start + 240, reading.minute)
        assertEquals(1010.0, reading.seaLevelHpa, 1e-9)
        assertEquals(WeatherState.REST, reading.state)
        assertEquals(-4.5, reading.tendency!!.changeHpa, 1e-9)
        assertTrue(reading.falling)
        // 763,38 hPa read where the sea level is at 1010 hPa: about 2300 m up.
        assertEquals(2300.0, reading.altitudeMeters!!, 10.0)
        // A higher threshold: the same fall is no alert.
        assertFalse(assertNotNull(WeatherReading.of(points, 5.0)).falling)
    }

    @Test
    fun `no tendency before 3 hours, no reading before a sea-level pressure`() {
        val short = (0..60L step 10).map { m -> PressurePoint(start + m, 1012.0, 900.0, WeatherState.WALK) }
        val reading = assertNotNull(WeatherReading.of(short, 3.0))
        assertNull(reading.tendency)
        assertFalse(reading.falling)
        assertNull(WeatherReading.of(emptyList(), 3.0))
        assertNull(WeatherReading.of(listOf(PressurePoint(start, null, 900.0, WeatherState.WALK)), 3.0))
    }
}
