package fr.toolmap.core.weather

import fr.toolmap.core.record.Fix
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WeatherMonitorTest {
    private val t0 = WeatherSimulation.START_MILLIS

    private fun station(seaLevelHpa: Double) = WeatherSimulation.stationHpa(seaLevelHpa, 2300.0)

    /** The weather of the night at the bivouac: steady, then −1.5 hPa/h for 4 hours from hour 4. */
    private fun weather(millis: Long): Double = 1015.0 - 1.5 * ((millis - t0) / 3_600_000.0 - 4.0).coerceIn(0.0, 4.0)

    /** Calibrated by 5 minutes of GPS at rest at 2300 m. */
    private fun calibrated(monitor: WeatherMonitor) {
        for (i in 0 until 300) {
            val t = t0 + i * 1000L
            monitor.onPressure(station(1015.0), t, 3.0)
            val fix = Fix(45.0, 6.5, 2300.0, t, 5.0, null, 5.0, eleIsMsl = true)
            monitor.onFix(fix, t, 3.0)
        }
    }

    /** Watch measures at rest every 10 minutes over ]from ; to] (in minutes after t0); the updates. */
    private fun watch(
        monitor: WeatherMonitor,
        from: Int,
        to: Int,
        threshold: Double? = 3.0,
    ): List<WeatherUpdate> =
        (from + 10..to step 10).mapNotNull { minute ->
            val t = t0 + minute * 60_000L
            monitor.onWatchMeasure(station(weather(t)), false, t, threshold)
        }

    @Test
    fun `a night drop fires the alert once`() {
        val monitor = WeatherMonitor()
        calibrated(monitor)
        val updates = watch(monitor, 0, 9 * 60)
        val alerts = updates.filter { it.alert }
        assertEquals(1, alerts.size)
        // A perfect barometer says −3 hPa in 3 hours at 6 h 00 (minute 360).
        val minute = alerts.single().point.minute - t0 / 60_000L
        assertTrue(minute in 360L..375L, "alert at minute $minute")
        assertEquals(TendencyWord.FALLING_FAST, alerts.single().tendency!!.word)
        assertFalse(monitor.snapshot().alertArmed)
    }

    @Test
    fun `no alert when it is off, but the history and the tendency go on`() {
        val monitor = WeatherMonitor()
        calibrated(monitor)
        val updates = watch(monitor, 0, 9 * 60, threshold = null)
        assertTrue(updates.none { it.alert })
        assertTrue(updates.last().tendency!!.changeHpa < -3.0)
        assertTrue(monitor.snapshot().alertArmed)
    }

    @Test
    fun `a monitor started again from its files does not fire the same alert twice`() {
        val monitor = WeatherMonitor()
        calibrated(monitor)
        watch(monitor, 0, 6 * 60 + 30)
        val again =
            WeatherMonitor(
                snapshot = WeatherSnapshotCodec.decodeOrNull(WeatherSnapshotCodec.encode(monitor.snapshot())),
                points = PressureHistoryCodec.decode(PressureHistoryCodec.encode(monitor.points)).points,
            )
        val later = watch(again, 6 * 60 + 30, 9 * 60)
        assertTrue(later.none { it.alert })
        assertEquals(monitor.points.size + later.size, again.points.size)
    }

    @Test
    fun `the tendency is that of the history`() {
        val monitor = WeatherMonitor()
        calibrated(monitor)
        watch(monitor, 0, 8 * 60)
        val minute = t0 / 60_000L + 8 * 60
        val tendency = monitor.tendency(minute, 3.0)
        assertNotNull(tendency)
        assertEquals(PressureTendency.change(monitor.points, minute), tendency.changeHpa)
        assertNull(monitor.tendency(t0 / 60_000L + 60, 3.0), "not 3 hours of history yet")
    }

    @Test
    fun `a point made elsewhere is taken as a measure's, after the history only`() {
        val minute0 = t0 / 60_000L
        // Steady for 3 hours, then 4 hPa lower in the next 3 hours: the story the testing tools put in place.
        val points =
            (0L..355L step 5).map {
                val hpa = 1015.0 - 4.0 * ((it - 180) / 180.0).coerceIn(0.0, 1.0)
                PressurePoint(minute0 + it, hpa, station(hpa), WeatherState.REST)
            }
        val monitor = WeatherMonitor(points = points)
        val drop = PressurePoint(minute0 + 360, 1011.0, station(1011.0), WeatherState.REST)
        val update = monitor.onPoint(drop, 3.0)
        assertNotNull(update)
        assertTrue(update.alert)
        assertEquals(drop, update.point)
        assertEquals(PressureTendency.change(monitor.points, drop.minute), update.tendency!!.changeHpa)
        assertEquals(drop.minute, monitor.lastAlertMinute)
        assertEquals(points + drop, monitor.points)
        assertNull(monitor.onPoint(drop, 3.0), "not later than the last point")
        assertNull(monitor.seaLevelHpa, "the barometer itself measured nothing")
    }
}
