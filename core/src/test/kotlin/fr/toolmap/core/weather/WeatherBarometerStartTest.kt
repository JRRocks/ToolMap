package fr.toolmap.core.weather

import fr.toolmap.core.altitude.Atmosphere
import fr.toolmap.core.record.Fix
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The start of the listening with a constant sensor and a constant position: the sea-level pressure of the curve does
 * not move (spec § 4.3, rapport de conception § 20: the test of the main session on the emulator, 2026-12-13).
 */
class WeatherBarometerStartTest {
    private val t0 = WeatherSimulation.START_MILLIS

    /** The virtual barometer of the test. */
    private val sensorHpa = 875.50

    /**
     * The position of the test, 1200 m above the ellipsoid: the altitude service gives the weather barometer the
     * height above the sea level, the undulation of the geoid there (about 54 m) taken off.
     */
    private val gpsMeters = 1146.4

    /** The sea-level pressure of the sensor at the altitude of the GPS: 1004.76 hPa, the level of the end of the test. */
    private val gpsLevel = Atmosphere.seaLevelHpa(sensorHpa, gpsMeters)

    /**
     * What the weather barometer kept of the emulator before the test: calibrated at rest at its own place and
     * pressure 10 minutes earlier, at 1016.28 hPa, the first level of the test.
     */
    private val before =
        WeatherSnapshot(
            seaLevelHpa = 1016.28,
            varianceHpa2 = 0.03,
            filterMillis = t0 - 600_000L,
            lastReferenceMillis = mapOf("REST" to t0 - 600_000L, "GPS_MSL" to t0 - 600_000L),
            state = WeatherState.REST.code,
            restAltitudeMeters = 25.0,
            restSinceMillis = t0 - 3_600_000L,
            lastMeasureMillis = t0 - 600_000L,
            lastMeasureHpa = 1013.25,
            lastPointMillis = t0 - 600_000L,
        )

    private fun fix(
        millis: Long,
        northMeters: Double,
    ) = Fix(
        lat = 45.0 + northMeters / 111_195.0,
        lon = 6.5,
        ele = gpsMeters,
        timeMillis = millis,
        accuracyMeters = 5.0,
        verticalAccuracyMeters = null,
        eleIsMsl = true,
    )

    /**
     * Listening from [t0] for [seconds]: a reading of the sensor every second, a position every 2 s (as the emulator of
     * the test gave them), [northMetersPerFix] further each time; the elevation model at the first position and every
     * 5 minutes, if [terrainMeters] is given. The points it gave; [states] gets the state at the end of each minute.
     */
    private fun WeatherBarometer.listen(
        seconds: Int,
        terrainMeters: Double? = null,
        northMetersPerFix: Double = 0.0,
        states: MutableList<WeatherState> = ArrayList(),
    ): List<PressurePoint> {
        onListening(t0)
        val points = ArrayList<PressurePoint>()
        for (i in 0 until seconds) {
            val t = t0 + i * 1000L
            onPressure(sensorHpa, t)?.let { points += it }
            if (i % 2 == 1) onFix(fix(t, northMetersPerFix * (i / 2)), t)?.let { points += it }
            if (terrainMeters != null && i % 300 == 3) onTerrain(terrainMeters, t)
            if (i % 60 == 59) states += state(t)
        }
        return points
    }

    /** What `weather status` gives as `level=` at each point: the median of the last 15 minutes. */
    private fun levels(points: List<PressurePoint>): List<Double> =
        points.indices.map { k -> PressureTendency.level(points.subList(0, k + 1), points[k].minute)!! }

    private fun assertSteady(values: List<Double>) =
        assertTrue(values.max() - values.min() <= 0.1, "moves by more than 0.1 hPa: $values")

    @Test
    fun `the test of the main session, a constant sensor and a constant position, keeps the level put`() {
        val states = ArrayList<WeatherState>()
        val points = WeatherBarometer(snapshot = before).listen(16 * 60, states = states)
        // Walking until 3 minutes of positions prove the rest, then at rest: no point meanwhile.
        assertEquals(listOf(WeatherState.WALK, WeatherState.WALK, WeatherState.WALK), states.take(3))
        assertTrue(states.drop(3).all { it == WeatherState.REST }, states.toString())
        assertEquals(Math.floorDiv(t0 + 181_000L, 60_000L), points.first().minute, "the first point once at rest")
        assertTrue(points.all { it.state == WeatherState.REST }, points.map { it.state }.toString())
        assertEquals(3, points.size)
        assertSteady(points.map { it.seaLevelHpa!! })
        assertSteady(levels(points))
        assertEquals(gpsLevel, points.first().seaLevelHpa!!, 0.05)
    }

    @Test
    fun `the calibration brought from elsewhere is overturned before the first point`() {
        val barometer = WeatherBarometer(snapshot = before)
        barometer.onListening(t0)
        val early = ArrayList<PressurePoint>()
        for (i in 0 until 60) {
            val t = t0 + i * 1000L
            barometer.onPressure(sensorHpa, t)?.let { early += it }
            if (i % 2 == 1) barometer.onFix(fix(t, 0.0), t)?.let { early += it }
        }
        // The GPS disagreed with 1016.28 hPa: 5 outliers in a row, then the filter started again from it (≈ 10 s).
        assertEquals(gpsLevel, barometer.seaLevelHpa!!, 0.05)
        assertTrue(early.isEmpty(), "a point with the level brought from elsewhere: $early")
        assertEquals(WeatherState.WALK, barometer.state(t0 + 59_000L), "walking until the rest is proved")
    }

    @Test
    fun `the elevation model 30 m above the GPS settles before the first point`() {
        val points = WeatherBarometer().listen(16 * 60, terrainMeters = gpsMeters + 30.0)
        assertEquals(WeatherState.REST, points.first().state)
        assertSteady(points.map { it.seaLevelHpa!! })
        assertSteady(levels(points))
    }

    @Test
    fun `a phone that walks from the start makes its first point after 3 minutes, walking`() {
        val barometer = WeatherBarometer(snapshot = before)
        val points = barometer.listen(4 * 60, northMetersPerFix = 2.0)
        assertEquals(Math.floorDiv(t0 + 181_000L, 60_000L), points.single().minute)
        assertEquals(WeatherState.WALK, points.single().state)
    }

    @Test
    fun `positions that never come make a blind point after 3 minutes, as before`() {
        val barometer = WeatherBarometer(snapshot = before)
        barometer.onListening(t0)
        val points = (0 until 200).mapNotNull { i -> barometer.onPressure(sensorHpa, t0 + i * 1000L) }
        assertEquals(WeatherState.BLIND, points.single().state)
    }
}
