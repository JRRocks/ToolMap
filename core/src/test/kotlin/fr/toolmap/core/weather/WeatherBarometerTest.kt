package fr.toolmap.core.weather

import fr.toolmap.core.record.Fix
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WeatherBarometerTest {
    private val t0 = WeatherSimulation.START_MILLIS

    private fun station(
        seaLevelHpa: Double,
        altitudeMeters: Double,
    ) = WeatherSimulation.stationHpa(seaLevelHpa, altitudeMeters)

    private fun fix(
        millis: Long,
        northMeters: Double = 0.0,
        ele: Double? = 1000.0,
        accuracy: Double? = 5.0,
        msl: Boolean = true,
    ) = Fix(
        lat = 45.0 + northMeters / 111_195.0,
        lon = 6.5,
        ele = ele,
        timeMillis = millis,
        accuracyMeters = accuracy,
        verticalAccuracyMeters = 5.0,
        eleIsMsl = msl,
    )

    /** [seconds] of positions and readings, one a second, from [from]; the points it gave. */
    private fun WeatherBarometer.gpsOn(
        from: Long,
        seconds: Int,
        seaLevelHpa: (Long) -> Double = { 1015.0 },
        altitude: (Long) -> Double = { 1000.0 },
        north: (Long) -> Double = { 0.0 },
        gpsAltitude: (Long) -> Double? = altitude,
    ): List<PressurePoint> {
        val points = ArrayList<PressurePoint>()
        for (i in 0 until seconds) {
            val t = from + i * 1000L
            onPressure(station(seaLevelHpa(t), altitude(t)), t)?.let { points += it }
            onFix(fix(t, north(t), gpsAltitude(t)), t)?.let { points += it }
        }
        return points
    }

    /** A barometer calibrated at 1000 m (sea level 1015 hPa) by 5 minutes of GPS at rest, ending at the returned time. */
    private fun calibrated(): Pair<WeatherBarometer, Long> {
        val barometer = WeatherBarometer()
        barometer.gpsOn(t0, 300)
        return barometer to t0 + 300_000L
    }

    @Test
    fun `with the GPS on the phone is at rest once 3 minutes of positions stay together`() {
        val barometer = WeatherBarometer()
        barometer.gpsOn(t0, 170)
        assertEquals(WeatherState.WALK, barometer.state(t0 + 170_000L))
        barometer.gpsOn(t0 + 170_000L, 20)
        assertEquals(WeatherState.REST, barometer.state(t0 + 190_000L))
    }

    @Test
    fun `walking with the GPS on is not a rest`() {
        val barometer = WeatherBarometer()
        barometer.gpsOn(t0, 600, north = { (it - t0) / 1000.0 * 1.2 })
        assertEquals(WeatherState.WALK, barometer.state(t0 + 600_000L))
    }

    @Test
    fun `a wide position or a vague one breaks the rest`() {
        val (barometer, t) = calibrated()
        assertEquals(WeatherState.REST, barometer.state(t))
        barometer.onPressure(station(1015.0, 1000.0), t)
        barometer.onFix(fix(t, accuracy = 80.0), t)
        assertEquals(WeatherState.WALK, barometer.state(t))
        barometer.gpsOn(t + 1000L, 120)
        assertEquals(WeatherState.WALK, barometer.state(t + 121_000L), "the rest needs 3 minutes again")
    }

    @Test
    fun `readings without positions are blind`() {
        val (barometer, t) = calibrated()
        for (i in 1..200) barometer.onPressure(station(1015.0, 1000.0), t + i * 1000L)
        assertEquals(WeatherState.BLIND, barometer.state(t + 200_000L))
    }

    @Test
    fun `at rest every change of pressure goes to the weather`() {
        val (barometer, t) = calibrated()
        val before = barometer.seaLevelHpa!!
        // The weather falls by 2 hPa in an hour: the phone stays on the table.
        barometer.gpsOn(t, 3600, seaLevelHpa = { 1015.0 - 2.0 * (it - t) / 3_600_000.0 })
        val after = barometer.seaLevelHpa!!
        // The filter lags a little behind a steady fall: under 0.1 hPa, plus the 2 minutes since the last reference.
        assertTrue(abs(after - before + 2.0) < 0.2, "from $before to $after")
        assertEquals(WeatherState.REST, barometer.state(t + 3_600_000L))
    }

    @Test
    fun `a lift is not taken for the weather`() {
        val (barometer, t) = calibrated()
        val before = barometer.seaLevelHpa!!
        // 30 m up in 30 s, the position unchanged: 3.4 hPa less, which the rest would give to the weather.
        val altitude = { millis: Long -> 1000.0 + 30.0 * ((millis - t) / 30_000.0).coerceIn(0.0, 1.0) }
        barometer.gpsOn(t, 40, altitude = altitude)
        assertEquals(WeatherState.WALK, barometer.state(t + 40_000L))
        barometer.gpsOn(t + 40_000L, 600, altitude = altitude)
        assertEquals(WeatherState.REST, barometer.state(t + 640_000L), "at rest again, at the new floor")
        assertTrue(abs(barometer.seaLevelHpa!! - before) < 1.0, "from $before to ${barometer.seaLevelHpa}")
    }

    @Test
    fun `the watch measure at rest follows the weather`() {
        val (barometer, t) = calibrated()
        val before = barometer.seaLevelHpa!!
        val first = barometer.onWatchMeasure(station(1015.0, 1000.0), moved = false, timeMillis = t + 600_000L)
        assertNotNull(first)
        assertEquals(WeatherState.REST, first.state)
        assertTrue(first.fromWatch)
        // The weather falls by 1 hPa: each measure takes the filter three quarters of the way.
        val second = barometer.onWatchMeasure(station(1014.0, 1000.0), moved = false, timeMillis = t + 1_200_000L)!!
        assertTrue(abs(second.seaLevelHpa!! - before + 0.75) < 0.1, "from $before to ${second.seaLevelHpa}")
        val third = barometer.onWatchMeasure(station(1014.0, 1000.0), moved = false, timeMillis = t + 1_800_000L)!!
        val fourth = barometer.onWatchMeasure(station(1014.0, 1000.0), moved = false, timeMillis = t + 2_400_000L)!!
        assertTrue(third.seaLevelHpa!! < second.seaLevelHpa!!)
        assertTrue(abs(fourth.seaLevelHpa!! - before + 1.0) < 0.05, "from $before to ${fourth.seaLevelHpa}")
    }

    @Test
    fun `a watch measure that saw the phone carried keeps the sea-level pressure`() {
        val (barometer, t) = calibrated()
        barometer.onWatchMeasure(station(1015.0, 1000.0), moved = false, timeMillis = t + 600_000L)
        val kept = barometer.seaLevelHpa!!
        val walked = barometer.onWatchMeasure(station(1015.0, 1050.0), moved = true, timeMillis = t + 1_200_000L)!!
        assertEquals(WeatherState.BLIND, walked.state)
        assertEquals(kept, walked.seaLevelHpa)
        val unknown = barometer.onWatchMeasure(station(1015.0, 1080.0), moved = null, timeMillis = t + 1_800_000L)!!
        assertEquals(WeatherState.BLIND, unknown.state, "no accelerometer: taken as moving")
        assertEquals(kept, unknown.seaLevelHpa)
    }

    @Test
    fun `a jump of pressure between two watch measures is a move`() {
        val (barometer, t) = calibrated()
        barometer.onWatchMeasure(station(1015.0, 1000.0), moved = false, timeMillis = t + 600_000L)
        val kept = barometer.seaLevelHpa!!
        // 20 m down by car, the phone still on the seat when measured: 2.3 hPa in 10 minutes.
        val car = barometer.onWatchMeasure(station(1015.0, 980.0), moved = false, timeMillis = t + 1_200_000L)!!
        assertEquals(WeatherState.BLIND, car.state)
        assertEquals(kept, car.seaLevelHpa)
    }

    @Test
    fun `after a long gap the rest starts again from the altitude of the moment`() {
        val (barometer, t) = calibrated()
        barometer.onWatchMeasure(station(1015.0, 1000.0), moved = false, timeMillis = t + 600_000L)
        val kept = barometer.seaLevelHpa!!
        // 45 minutes without a measure, the phone carried 30 m up unseen: 3.4 hPa, under the jump of 45 minutes.
        val point = barometer.onWatchMeasure(station(1015.0, 1030.0), moved = false, timeMillis = t + 3_300_000L)!!
        assertEquals(WeatherState.REST, point.state)
        assertTrue(abs(point.seaLevelHpa!! - kept) < 0.05, "from $kept to ${point.seaLevelHpa}")
    }

    @Test
    fun `continuous points come every 5 minutes and watch points at each measure`() {
        val barometer = WeatherBarometer()
        val points = barometer.gpsOn(t0, 1200)
        assertEquals(listOf(0L, 5L, 10L, 15L), points.map { it.minute - points.first().minute })
        assertTrue(points.none { it.fromWatch })
        val t = t0 + 1_200_000L
        val watch =
            listOf(10, 11, 30).mapNotNull {
                barometer.onWatchMeasure(station(1015.0, 1000.0), moved = false, timeMillis = t + it * 60_000L)
            }
        assertEquals(3, watch.size)
        assertTrue(watch.all { it.fromWatch })
    }

    @Test
    fun `without any calibration the points have the pressure read only`() {
        val barometer = WeatherBarometer()
        val point = barometer.onWatchMeasure(950.0, moved = false, timeMillis = t0)!!
        assertNull(point.seaLevelHpa)
        assertEquals(950.0, point.pressureHpa!!, 1e-9)
        assertNull(barometer.onWatchMeasure(Double.NaN, moved = false, timeMillis = t0 + 600_000L))
        assertNull(barometer.onWatchMeasure(1500.0, moved = false, timeMillis = t0 + 600_000L))
    }

    @Test
    fun `a GPS altitude that may be above the ellipsoid is left out while the terrain is fresh`() {
        val barometer = WeatherBarometer()
        val t = t0
        barometer.onPressure(station(1015.0, 1000.0), t)
        barometer.onTerrain(1000.0, t)
        val terrainOnly = barometer.seaLevelHpa!!
        for (i in 1..300) {
            val millis = t + i * 1000L
            barometer.onPressure(station(1015.0, 1000.0), millis)
            barometer.onFix(fix(millis, ele = 1100.0, msl = false), millis)
        }
        assertEquals(terrainOnly, barometer.seaLevelHpa)
    }

    @Test
    fun `no measure for 15 minutes is no measure`() {
        val (barometer, t) = calibrated()
        assertEquals(WeatherState.REST, barometer.state(t + 14 * 60_000L))
        assertEquals(WeatherState.NO_MEASURE, barometer.state(t + 16 * 60_000L))
        assertEquals(WeatherState.NO_MEASURE, WeatherBarometer().state(t))
    }

    @Test
    fun `a barometer started again from its snapshot goes on exactly as before`() {
        val (barometer, t) = calibrated()
        barometer.onWatchMeasure(station(1015.0, 1000.0), moved = false, timeMillis = t + 600_000L)
        val json = WeatherSnapshotCodec.encode(barometer.snapshot())
        val again = WeatherBarometer(snapshot = WeatherSnapshotCodec.decodeOrNull(json))
        for (i in 2..20) {
            val millis = t + i * 600_000L
            val hpa = station(1015.0 - 0.1 * i, 1000.0)
            val moved = i % 7 == 0
            assertEquals(
                barometer.onWatchMeasure(hpa, moved, millis),
                again.onWatchMeasure(hpa, moved, millis),
            )
            assertEquals(barometer.snapshot(), again.snapshot())
        }
    }

    @Test
    fun `a snapshot it cannot trust starts again uncalibrated`() {
        val damaged = WeatherSnapshot(seaLevelHpa = Double.NaN, restAltitudeMeters = 1000.0, state = 1)
        val barometer = WeatherBarometer(snapshot = damaged)
        assertNull(barometer.seaLevelHpa)
        val point = barometer.onWatchMeasure(900.0, moved = false, timeMillis = t0)!!
        assertNull(point.seaLevelHpa)
        val unknown = WeatherSnapshot(seaLevelHpa = 1015.0, lastReferenceMillis = mapOf("FUTURE_SOURCE" to t0))
        assertEquals(1015.0, WeatherBarometer(snapshot = unknown).seaLevelHpa)
    }
}
