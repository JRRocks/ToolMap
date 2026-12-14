package fr.toolmap.core.weather

import fr.toolmap.core.record.Fix
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Positions listened to again after a pause (the map shown again, the screen on): spec § 4.3, rapport § 19. */
class WeatherBarometerPauseTest {
    private val t0 = WeatherSimulation.START_MILLIS

    private fun station(
        seaLevelHpa: Double,
        altitudeMeters: Double,
    ) = WeatherSimulation.stationHpa(seaLevelHpa, altitudeMeters)

    private fun fix(
        millis: Long,
        northMeters: Double = 0.0,
    ) = Fix(
        lat = 45.0 + northMeters / 111_195.0,
        lon = 6.5,
        ele = 1000.0,
        timeMillis = millis,
        accuracyMeters = 5.0,
        verticalAccuracyMeters = 5.0,
        eleIsMsl = true,
    )

    /** [seconds] of readings and positions, one a second, from [from], at 1000 m; the points it gave. */
    private fun WeatherBarometer.gpsOn(
        from: Long,
        seconds: Int,
        seaLevelHpa: Double,
        northMeters: Double = 0.0,
    ): List<PressurePoint> {
        val points = ArrayList<PressurePoint>()
        for (i in 0 until seconds) {
            val t = from + i * 1000L
            onPressure(station(seaLevelHpa, 1000.0), t)?.let { points += it }
            onFix(fix(t, northMeters), t)?.let { points += it }
        }
        return points
    }

    /** At rest on the map for 10 minutes (1015 hPa at 1000 m), then 4 minutes away from it: the time of the return. */
    private fun restThenAway(barometer: WeatherBarometer): Long {
        barometer.onListening(t0)
        barometer.gpsOn(t0, 600, 1015.0)
        assertEquals(WeatherState.REST, barometer.state(t0 + 600_000L))
        return t0 + 840_000L
    }

    @Test
    fun `back on the map the first readings wait for a position`() {
        val barometer = WeatherBarometer()
        val back = restThenAway(barometer)
        barometer.onListening(back)
        for (i in 0 until 20) assertNull(barometer.onPressure(station(1014.7, 1000.0), back + i * 1000L))
        assertEquals(WeatherState.REST, barometer.state(back + 20_000L), "the state of before, not blind")
    }

    @Test
    fun `the weather of the pause goes to the weather when the phone did not move`() {
        val barometer = WeatherBarometer()
        val back = restThenAway(barometer)
        val before = barometer.seaLevelHpa!!
        // The weather fell by 0.3 hPa while ToolMap showed the barometer: slow, no jump.
        barometer.onListening(back)
        for (i in 0 until 5) barometer.onPressure(station(1014.7, 1000.0), back + i * 1000L)
        val points = barometer.gpsOn(back + 5_000L, 600, 1014.7)
        assertEquals(WeatherState.REST, points.first().state)
        assertTrue(points.all { it.state == WeatherState.REST }, points.map { it.state }.toString())
        assertTrue(abs(barometer.seaLevelHpa!! - before + 0.3) < 0.05, "from $before to ${barometer.seaLevelHpa}")
    }

    @Test
    fun `a jump during the pause is a move, as before`() {
        val barometer = WeatherBarometer()
        val back = restThenAway(barometer)
        val before = barometer.seaLevelHpa!!
        // 1.5 hPa at once (the test of the main session): a lift, not the weather.
        barometer.onListening(back)
        barometer.onPressure(station(1013.5, 1000.0), back)
        assertTrue(barometer.gpsOn(back + 1_000L, 1, 1013.5).isEmpty(), "no point before the state is known")
        assertEquals(WeatherState.WALK, barometer.state(back + 1_000L))
        val points = barometer.gpsOn(back + 2_000L, 600, 1013.5)
        assertEquals(WeatherState.REST, points.first().state, "at rest again 3 minutes later")
        assertEquals(Math.floorDiv(back + 181_000L, 60_000L), points.first().minute)
        assertTrue(abs(barometer.seaLevelHpa!! - before) < 0.1, "from $before to ${barometer.seaLevelHpa}")
    }

    @Test
    fun `back 200 m away the phone walked`() {
        val barometer = WeatherBarometer()
        val back = restThenAway(barometer)
        barometer.onListening(back)
        barometer.onPressure(station(1015.0, 1000.0), back)
        assertTrue(barometer.gpsOn(back + 1_000L, 1, 1015.0, northMeters = 200.0).isEmpty())
        assertEquals(WeatherState.WALK, barometer.state(back + 1_000L))
        // Still there 3 minutes later: a new rest, its first point then.
        val points = barometer.gpsOn(back + 2_000L, 200, 1015.0, northMeters = 200.0)
        assertEquals(WeatherState.REST, points.first().state)
        assertEquals(Math.floorDiv(back + 181_000L, 60_000L), points.first().minute)
    }

    @Test
    fun `a measure of the watch that saw the phone carried ends the rest`() {
        val barometer = WeatherBarometer()
        val back = restThenAway(barometer)
        barometer.onWatchMeasure(station(1015.0, 1000.0), moved = true, timeMillis = back - 60_000L)
        barometer.onListening(back)
        barometer.onPressure(station(1015.0, 1000.0), back)
        // The point of the watch is a minute old: no point is due yet, the state says it.
        assertTrue(barometer.gpsOn(back + 1_000L, 1, 1015.0).isEmpty())
        assertEquals(WeatherState.WALK, barometer.state(back + 1_000L))
    }

    @Test
    fun `measures of the watch at rest keep the rest across the pause`() {
        val barometer = WeatherBarometer()
        restThenAway(barometer)
        val before = barometer.seaLevelHpa!!
        // 30 minutes on another screen, the watch measuring every 10 minutes; the weather falls by 0.6 hPa.
        val start = t0 + 600_000L
        for (k in 1..3) {
            val point =
                barometer.onWatchMeasure(station(1015.0 - 0.2 * k, 1000.0), false, start + k * 600_000L)!!
            assertEquals(WeatherState.REST, point.state)
        }
        val back = start + 1_860_000L
        barometer.onListening(back)
        barometer.onPressure(station(1014.4, 1000.0), back)
        val points = barometer.gpsOn(back + 1_000L, 600, 1014.4)
        assertTrue(points.all { it.state == WeatherState.REST }, points.map { it.state }.toString())
        assertTrue(abs(barometer.seaLevelHpa!! - before + 0.6) < 0.05, "from $before to ${barometer.seaLevelHpa}")
    }

    @Test
    fun `a barometer started again from its snapshot during the pause continues the rest at the return`() {
        val barometer = WeatherBarometer()
        val back = restThenAway(barometer)
        val before = barometer.seaLevelHpa!!
        // Android ended the process during the pause: the next one starts again from the state written then.
        val json = WeatherSnapshotCodec.encode(barometer.snapshot())
        assertTrue(json.contains("\"restLatitude\":45.0"), json)
        val again = WeatherBarometer(snapshot = WeatherSnapshotCodec.decodeOrNull(json))
        again.onListening(back)
        again.onPressure(station(1014.7, 1000.0), back)
        val points = again.gpsOn(back + 1_000L, 600, 1014.7)
        assertTrue(points.all { it.state == WeatherState.REST }, points.map { it.state }.toString())
        assertTrue(abs(again.seaLevelHpa!! - before + 0.3) < 0.05, "from $before to ${again.seaLevelHpa}")
    }

    @Test
    fun `a state written before the place of the rest was kept starts the rest again at the return`() {
        val barometer = WeatherBarometer()
        val back = restThenAway(barometer)
        val older = barometer.snapshot().copy(restLatitude = null, restLongitude = null)
        val again = WeatherBarometer(snapshot = older)
        again.onListening(back)
        again.onPressure(station(1015.0, 1000.0), back)
        assertTrue(again.gpsOn(back + 1_000L, 1, 1015.0).isEmpty())
        assertEquals(WeatherState.WALK, again.state(back + 1_000L))
    }

    @Test
    fun `no position at all for 3 minutes after the start is blind`() {
        val barometer = WeatherBarometer()
        barometer.onListening(t0)
        val points =
            (0 until 200).mapNotNull { i -> barometer.onPressure(station(1015.0, 1000.0), t0 + i * 1000L) }
        assertEquals(1, points.size)
        assertEquals(WeatherState.BLIND, points.single().state)
        assertEquals(Math.floorDiv(t0 + 181_000L, 60_000L), points.single().minute, "3 minutes after the start")
    }

    @Test
    fun `a tunnel while positions come is blind after 3 minutes, as before`() {
        val barometer = WeatherBarometer()
        barometer.onListening(t0)
        barometer.gpsOn(t0, 600, 1015.0)
        val t = t0 + 600_000L
        for (i in 0 until 200) barometer.onPressure(station(1015.0, 1000.0), t + i * 1000L)
        assertEquals(WeatherState.BLIND, barometer.state(t + 200_000L))
    }
}
