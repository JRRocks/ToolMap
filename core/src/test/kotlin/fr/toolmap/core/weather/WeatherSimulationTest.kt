package fr.toolmap.core.weather

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The cases of the simulation of the design (`tools/baro-sim/sim.py`, spec § 6.4 and § 11.1), played through
 * [WeatherMonitor] with fixed draws ([WeatherSimulation]): threshold 3 hPa, rule R2.
 */
class WeatherSimulationTest {
    private val draws = 1L..100L

    @Test
    fun `at a bivouac in steady weather the watch gives no alert`() {
        val score = WeatherSimulation.score(draws.map { WeatherSimulation.bivouac(it, rateHpaPerHour = 0.0) })
        assertEquals(0, score.falseAlerts)
    }

    /**
     * As the simulation counts it (median and 90 %): the alert can only fire at a measure of the watch, every 10
     * minutes, where the script judged every 5 minutes, hence 90 % within 15 minutes rather than 10. The fronts seen
     * late or missed are those whose true drop barely reaches the threshold (the script misses 4 of them at 4 hPa).
     */
    @Test
    fun `at a bivouac a front is seen within 15 minutes of a perfect barometer`() {
        val score = WeatherSimulation.score(draws.map { WeatherSimulation.bivouac(it, rateHpaPerHour = 1.5) })
        val delays = score.delaysMinutes.sorted()
        assertEquals(0, score.falseAlerts)
        assertTrue(score.detections >= 0.95 * (score.detections + score.misses), "seen ${score.detections}")
        assertTrue(delays[delays.size / 2] <= 5, "delays: $delays")
        assertTrue(delays[(delays.size - 1) * 9 / 10] <= 15, "delays: $delays")
    }

    @Test
    fun `on a recorded hike with good references there is no false alert`() {
        val score = WeatherSimulation.score(draws.map { WeatherSimulation.hike(it, emptyList()) })
        assertEquals(0, score.falseAlerts)
    }

    @Test
    fun `on a recorded hike a front is seen while walking`() {
        val front = listOf(WeatherSimulation.Front(3.0, 1.5, 4.0))
        val score = WeatherSimulation.score(draws.map { WeatherSimulation.hike(it, front) })
        assertEquals(0, score.falseAlerts)
        assertEquals(0, score.misses)
        // The slow filter follows a drop while walking: 35 minutes after a perfect barometer in the simulation.
        assertTrue(score.delaysMinutes.sorted()[score.delaysMinutes.size / 2] <= 45, "${score.delaysMinutes.sorted()}")
    }

    @Test
    fun `walking with the GPS off and the motion seen gives no false alert`() {
        val score =
            WeatherSimulation.score(draws.map { WeatherSimulation.blindWalk(it, climbMeters = 45.0, climbHours = 3.0) })
        assertEquals(0, score.falseAlerts)
    }

    @Test
    fun `a steep walk with the GPS off gives no false alert either`() {
        val score =
            WeatherSimulation.score(
                draws.map {
                    WeatherSimulation.blindWalk(it, climbMeters = 600.0, climbHours = 2.0)
                },
            )
        assertEquals(0, score.falseAlerts)
    }
}
