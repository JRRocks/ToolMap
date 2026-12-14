package fr.toolmap.core.weather

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class PressureTendencyTest {
    private val start = 29_500_000L

    /** A point every [step] minutes for [hours] hours, the sea-level pressure given by [seaLevel] (minutes from start). */
    private fun series(
        hours: Int = 4,
        step: Long = 5,
        state: (Long) -> WeatherState = { WeatherState.REST },
        seaLevel: (Long) -> Double?,
    ): List<PressurePoint> =
        (0..hours * 60L step step).map { m -> PressurePoint(start + m, seaLevel(m), 800.0, state(m)) }

    @Test
    fun `a steady fall gives its change over 3 hours`() {
        val points = series { m -> 1015.0 - 1.5 * m / 60.0 }
        assertEquals(-4.5, PressureTendency.change(points, start + 240)!!, 1e-9)
        val tendency = assertNotNull(PressureTendency.at(points, start + 240, 3.0))
        assertEquals(TendencyWord.FALLING_FAST, tendency.word)
    }

    @Test
    fun `the medians set aside a lone wrong point`() {
        val points = series { m -> if (m == 235L) 1030.0 else 1012.0 }
        assertEquals(0.0, PressureTendency.change(points, start + 240)!!, 1e-9)
    }

    @Test
    fun `no tendency before 3 hours of measurements`() {
        val points = series(hours = 2) { 1012.0 }
        assertNull(PressureTendency.change(points, start + 120))
    }

    @Test
    fun `no tendency when a window has no sea-level pressure`() {
        val unknownNow = series { m -> if (m > 225) null else 1012.0 }
        assertNull(PressureTendency.change(unknownNow, start + 240))
        val gapThen = series { m -> 1012.0 }.filterNot { it.minute in start + 45..start + 60 }
        assertNull(PressureTendency.change(gapThen, start + 240))
    }

    @Test
    fun `the watch every 10 minutes is enough for both windows`() {
        val points = series(step = 10) { m -> 1015.0 - m / 60.0 }
        assertEquals(-3.0, PressureTendency.change(points, start + 240)!!, 1e-9)
    }

    @Test
    fun `at most 30 minutes moving without position in the 3 hours`() {
        val thirty = series(state = { m -> if (m in 200L..225L) WeatherState.BLIND else WeatherState.REST }) { 1012.0 }
        assertEquals(30L, PressureTendency.blindMinutes(thirty, start + 240))
        assertNotNull(PressureTendency.change(thirty, start + 240))
        val thirtyFive =
            series(state = { m ->
                if (m in
                    200L..230L
                ) {
                    WeatherState.BLIND
                } else {
                    WeatherState.REST
                }
            }) { 1012.0 }
        assertEquals(35L, PressureTendency.blindMinutes(thirtyFive, start + 240))
        assertNull(PressureTendency.change(thirtyFive, start + 240))
    }

    @Test
    fun `a blind point counts for 15 minutes at most and only inside the 3 hours`() {
        val points =
            listOf(
                PressurePoint(start, 1012.0, 800.0, WeatherState.REST),
                PressurePoint(start + 40, 1012.0, 800.0, WeatherState.BLIND),
                PressurePoint(start + 200, 1012.0, 800.0, WeatherState.BLIND),
                PressurePoint(start + 260, 1012.0, 800.0, WeatherState.BLIND),
            )
        assertEquals(15L, PressureTendency.blindMinutes(points, start + 40))
        // At 220: ]40 ; 220] holds the point of 200 (15 min); the point of 40 is out of the window.
        assertEquals(15L, PressureTendency.blindMinutes(points, start + 220))
        // At 270: ]90 ; 270] holds 200 and 260, 15 min each.
        assertEquals(30L, PressureTendency.blindMinutes(points, start + 270))
        // At 375: ]195 ; 375] holds only the last 5 minutes of the point of 200, and the 15 of the point of 260.
        assertEquals(20L, PressureTendency.blindMinutes(points, start + 375))
    }

    @Test
    fun `the words follow the threshold`() {
        assertEquals(TendencyWord.STABLE, PressureTendency.word(-0.4, 3.0))
        assertEquals(TendencyWord.STABLE, PressureTendency.word(0.99, 3.0))
        assertEquals(TendencyWord.FALLING, PressureTendency.word(-1.0, 3.0))
        assertEquals(TendencyWord.FALLING, PressureTendency.word(-2.9, 3.0))
        assertEquals(TendencyWord.FALLING_FAST, PressureTendency.word(-3.0, 3.0))
        assertEquals(TendencyWord.RISING, PressureTendency.word(1.2, 3.0))
        assertEquals(TendencyWord.RISING_FAST, PressureTendency.word(3.4, 3.0))
        assertEquals(TendencyWord.FALLING, PressureTendency.word(-3.4, 4.0))
        assertEquals(TendencyWord.FALLING_FAST, PressureTendency.word(-2.0, 2.0))
    }

    @Test
    fun `median of an even count is the mean of the two middle values`() {
        assertEquals(2.5, PressureTendency.median(listOf(4.0, 1.0, 3.0, 2.0)))
        assertEquals(3.0, PressureTendency.median(listOf(5.0, 3.0, 1.0)))
        assertNull(PressureTendency.median(emptyList()))
    }
}
