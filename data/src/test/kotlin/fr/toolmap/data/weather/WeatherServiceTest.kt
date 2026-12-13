package fr.toolmap.data.weather

import fr.toolmap.core.altitude.Atmosphere
import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.record.Fix
import fr.toolmap.core.settings.AlertSettings
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.weather.PressureHistory
import fr.toolmap.core.weather.PressureHistoryCodec
import fr.toolmap.core.weather.PressurePoint
import fr.toolmap.core.weather.WeatherSnapshotCodec
import fr.toolmap.core.weather.WeatherState
import fr.toolmap.core.weather.WeatherUpdate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WeatherServiceTest {
    @get:Rule
    val temp = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val settings = MutableStateFlow(AppSettings())
    private val previousSink = Problems.sink
    private val problems = mutableListOf<Problem>()
    private val drops = mutableListOf<PressureDrop>()

    @Before
    fun setUp() {
        Problems.sink = Problems.Sink { synchronized(problems) { problems.add(it) } }
    }

    @After
    fun tearDown() {
        scope.cancel()
        Problems.sink = previousSink
    }

    private val t0 = 1_782_892_800_000L

    private fun service(dir: File) =
        WeatherService(
            settings,
            PressureHistoryStore(File(dir, WeatherFiles.HISTORY)),
            WeatherStateStore(File(dir, WeatherFiles.STATE)),
            scope,
            { drops.add(it) },
        )

    /** The weather of the night at the bivouac: steady, then −1.5 hPa/h for 4 hours from hour 4. */
    private fun weather(millis: Long): Double = 1015.0 - 1.5 * ((millis - t0) / 3_600_000.0 - 4.0).coerceIn(0.0, 4.0)

    private fun station(seaLevelHpa: Double) = seaLevelHpa / Atmosphere.seaLevelHpa(1.0, ALTITUDE)

    /** Arrival at the bivouac with the GPS on: readings every second and positions every 5 s, over [minutes]. */
    private fun continuous(
        service: WeatherService,
        minutes: Int,
    ) {
        service.onStart(t0)
        for (second in 0 until minutes * 60) {
            val t = t0 + second * 1000L
            service.onPressure(station(weather(t)), t)
            if (second % 5 == 0) service.onFix(fix(t), t)
        }
        service.onStop()
    }

    /** A position at the bivouac, at [millis]. */
    private fun fix(millis: Long) =
        Fix(
            lat = 45.0,
            lon = 6.5,
            ele = ALTITUDE,
            timeMillis = millis,
            accuracyMeters = 5.0,
            verticalAccuracyMeters = 5.0,
            eleIsMsl = true,
        )

    /** Measures of the watch at rest every 10 min over ]from ; to], in minutes after t0. */
    private fun watch(
        service: WeatherService,
        from: Int,
        to: Int,
        every: Int = 10,
    ): List<WeatherUpdate?> =
        runBlocking {
            (from + every..to step every).map { minute ->
                val t = t0 + minute * 60_000L
                service.onWatchMeasure(station(weather(t)), false, t)
            }
        }

    private fun historyOf(dir: File) = PressureHistoryCodec.decode(File(dir, WeatherFiles.HISTORY).readBytes()).points

    @Test
    fun `the continuous measure makes a point every five minutes, written with the state`() {
        val dir = File(temp.root, "a")
        val service = service(dir)
        continuous(service, 31)
        val status = service.status.value
        assertTrue(status.loaded)
        // The first one once the state is known (3 minutes of positions, spec § 4.3), then one every 5 minutes.
        assertEquals((3L..28L step 5).map { t0 / 60_000L + it }, status.points.map { it.minute })
        val file = historyOf(dir)
        assertEquals(status.points.map { it.minute to it.state }, file.map { it.minute to it.state })
        status.points.zip(file).forEach { (memory, disk) ->
            assertEquals(memory.seaLevelHpa ?: 0.0, disk.seaLevelHpa ?: 0.0, 1e-4)
        }
        // Calibrated by the GPS, at rest after three minutes of positions that stay put.
        assertEquals(1015.0, status.seaLevelHpa!!, 0.5)
        assertEquals(WeatherState.REST, status.points.last().state)
        // Written again when the sensor stopped, with the last reading.
        val state = WeatherSnapshotCodec.decodeOrNull(File(dir, WeatherFiles.STATE).readText())
        assertNotNull(state)
        assertEquals(t0 + 28 * 60_000L, state.lastPointMillis)
        assertEquals(t0 + (31 * 60 - 1) * 1000L, state.lastMeasureMillis)
        assertTrue(problems.isEmpty(), "$problems")
    }

    @Test
    fun `a process ended between two measures of the watch goes on as if it had not been`() {
        // One process for the whole night…
        val whole = File(temp.root, "whole")
        val one = service(whole)
        continuous(one, 20)
        watch(one, 20, 9 * 60)
        // …and the same night with the process ended after each hour.
        val cut = File(temp.root, "cut")
        continuous(service(cut), 20)
        var minute = 20
        while (minute < 9 * 60) {
            val next = minOf(minute + 60, 9 * 60)
            watch(service(cut), minute, next)
            minute = next
        }
        assertContentEquals(
            File(whole, WeatherFiles.HISTORY).readBytes(),
            File(cut, WeatherFiles.HISTORY).readBytes(),
            "the same points",
        )
        assertEquals(
            WeatherSnapshotCodec.decodeOrNull(File(whole, WeatherFiles.STATE).readText()),
            WeatherSnapshotCodec.decodeOrNull(File(cut, WeatherFiles.STATE).readText()),
            "the same state",
        )
        assertEquals(2, drops.size, "one alert in each night")
        assertEquals(drops[0].minute, drops[1].minute)
        assertEquals(drops[0].seaLevelHpa, drops[1].seaLevelHpa)
        // The process started again reads the history from the file, at 0.1 Pa.
        assertEquals(drops[0].changeHpa, drops[1].changeHpa, 1e-3)
    }

    @Test
    fun `the drop fires one alert, at the threshold of the settings, and none when it is off`() {
        val service = service(File(temp.root, "a"))
        continuous(service, 20)
        watch(service, 20, 9 * 60)
        val drop = drops.single()
        // A perfect barometer says −3 hPa in 3 hours at 6 h 00 (minute 360).
        val minute = drop.minute - t0 / 60_000L
        assertTrue(minute in 360L..380L, "alert at minute $minute")
        assertTrue(drop.changeHpa <= -3.0)
        assertEquals(weather(t0 + minute * 60_000L), drop.seaLevelHpa, 0.3)

        drops.clear()
        settings.value = AppSettings(alerts = AlertSettings(pressureDropHpa = 4.0))
        val later = service(File(temp.root, "b"))
        continuous(later, 20)
        watch(later, 20, 9 * 60)
        val minuteAt4 = drops.single().minute - t0 / 60_000L
        assertTrue(minuteAt4 in 400L..430L, "alert at 4 hPa at minute $minuteAt4")

        drops.clear()
        settings.value = AppSettings(alerts = AlertSettings(pressureDropEnabled = false))
        val off = service(File(temp.root, "c"))
        continuous(off, 20)
        val updates = watch(off, 20, 9 * 60)
        assertTrue(drops.isEmpty())
        assertTrue(updates.last()!!.tendency!!.changeHpa < -3.0, "the history and the tendency go on")
    }

    @Test
    fun `the history keeps 72 hours`() {
        val dir = File(temp.root, "a")
        val service = service(dir)
        continuous(service, 20)
        watch(service, 20, 80 * 60, every = 30)
        val points = service.status.value.points
        assertTrue(points.last().minute - points.first().minute <= PressureHistory.KEEP_MINUTES)
        assertTrue(points.size >= 72 * 2)
        val file = historyOf(dir)
        assertTrue(file.last().minute - file.first().minute <= 2 * PressureHistory.KEEP_MINUTES)
        assertEquals(points.map { it.minute }, file.takeLast(points.size).map { it.minute })
    }

    @Test
    fun `files that cannot be read are logged and the barometer starts afresh`() {
        val dir = File(temp.root, "a").apply { mkdirs() }
        File(dir, WeatherFiles.HISTORY).writeText("not a history")
        File(dir, WeatherFiles.STATE).writeText("{ not json")
        val service = service(dir)
        service.load()
        assertTrue(service.status.value.loaded)
        assertTrue(service.status.value.points.isEmpty())
        assertNull(service.status.value.seaLevelHpa)
        assertEquals(setOf("weather.history.read", "weather.state.decode"), problems.map { it.where }.toSet())
        continuous(service, 9)
        assertEquals(2, historyOf(dir).size)
        assertNotNull(WeatherSnapshotCodec.decodeOrNull(File(dir, WeatherFiles.STATE).readText()))
    }

    @Test
    fun `a measure of the watch without a point still writes the state`() {
        val dir = File(temp.root, "a")
        val service = service(dir)
        continuous(service, 19)
        // In the same minute as the last point of the continuous measure (minute 18): no new point.
        val t = t0 + 18 * 60_000L + 59_500L
        val update = runBlocking { service.onWatchMeasure(station(1015.0), false, t) }
        assertNull(update)
        val state = WeatherSnapshotCodec.decodeOrNull(File(dir, WeatherFiles.STATE).readText())
        assertEquals(t, state!!.lastMeasureMillis)
    }

    @Test
    fun `back on the map after a pause the rest goes on, and the weather of the pause stays in the curve`() {
        val dir = File(temp.root, "a")
        val service = service(dir)
        // At rest on the map for 10 minutes, then 4 minutes on another screen (rapport de conception, § 19).
        continuous(service, 10)
        val before = service.status.value.seaLevelHpa!!
        val back = t0 + 14 * 60_000L
        service.onStart(back)
        // The weather fell by 0.3 hPa meanwhile, slowly; readings at once, the first position 5 seconds later.
        for (second in 0 until 600) {
            val t = back + second * 1000L
            service.onPressure(station(1014.7), t)
            if (second >= 5 && second % 5 == 0) service.onFix(fix(t), t)
        }
        val after = service.status.value.points.filter { it.minute >= back / 60_000L }
        assertTrue(after.isNotEmpty())
        assertTrue(after.all { it.state == WeatherState.REST }, "${after.map { it.state }}")
        assertEquals(before - 0.3, service.status.value.seaLevelHpa!!, 0.05)
        assertTrue(problems.isEmpty(), "$problems")
    }

    /** A point at rest of the testing tools: [minute] after t0, at the sea-level pressure [hpa]. */
    private fun point(
        minute: Long,
        hpa: Double,
    ) = PressurePoint(t0 / 60_000L + minute, hpa, station(hpa), WeatherState.REST)

    /** Every 5 min over [from ; to] after t0: steady at 1015 hPa until minute 180, then 4 hPa lower at minute 360. */
    private fun falling(
        from: Long,
        to: Long,
    ) = (from..to step 5).map { point(it, 1015.0 - 4.0 * ((it - 180) / 180.0).coerceIn(0.0, 1.0)) }

    private fun stateOf(dir: File) = WeatherSnapshotCodec.decodeOrNull(File(dir, WeatherFiles.STATE).readText())!!

    @Test
    fun `the testing tools put a history in place, and a point taken after it alerts as a measure would`() {
        val dir = File(temp.root, "a")
        val service = service(dir)
        continuous(service, 20)
        val calibrated = service.status.value.seaLevelHpa
        val points = falling(0, 355)
        val drop = point(360, 1011.0)

        val update = runBlocking { service.replaceHistory(points, then = drop) }
        assertNotNull(update)
        assertTrue(update.alert)
        val alert = drops.single()
        assertEquals(drop.minute, alert.minute)
        assertEquals(1011.0, alert.seaLevelHpa)
        assertEquals(update.tendency!!.changeHpa, alert.changeHpa)
        assertTrue(alert.changeHpa <= -3.0, "${alert.changeHpa}")
        // The screens and the files show the history put in place, and the bell of the curve.
        val status = service.status.value
        assertEquals((points + drop).map { it.minute }, status.points.map { it.minute })
        assertEquals((points + drop).map { it.minute }, historyOf(dir).map { it.minute })
        assertEquals(drop.minute, status.lastAlertMinute)
        assertEquals(calibrated, status.seaLevelHpa, "the barometer's own state is kept")
        assertFalse(status.alertArmed)
        assertFalse(stateOf(dir).alertArmed)
        assertEquals(drop.minute, stateOf(dir).lastAlertMinute)

        // The same drop again: one alert per episode.
        val again = runBlocking { service.replaceHistory(points, then = drop) }
        assertFalse(again!!.alert)
        assertEquals(1, drops.size)
        // A rise re-arms the alert; the drop that follows alerts again.
        val steady = falling(0, 175)
        val rise = runBlocking { service.replaceHistory(steady, then = point(180, 1016.0)) }
        assertFalse(rise!!.alert)
        assertTrue(service.status.value.alertArmed)
        assertTrue(stateOf(dir).alertArmed)
        assertTrue(runBlocking { service.replaceHistory(points, then = drop) }!!.alert)
        assertEquals(2, drops.size)

        // A process started again reads the files put in place.
        val reopened = service(dir)
        reopened.load()
        assertEquals(service.status.value.points.map { it.minute }, reopened.status.value.points.map { it.minute })
        assertEquals(drop.minute, reopened.status.value.lastAlertMinute)
        assertTrue(problems.isEmpty(), "$problems")
    }

    @Test
    fun `the testing tools set the state of the alert, and the settings still rule it`() {
        val dir = File(temp.root, "a")
        val service = service(dir)
        val points = falling(0, 355)
        // The alert of the preview's story, 2 h before the end, already given.
        val none =
            runBlocking { service.replaceHistory(points, alertArmed = false, lastAlertMinute = points[47].minute) }
        assertNull(none)
        assertEquals(points[47].minute, service.status.value.lastAlertMinute)
        assertFalse(stateOf(dir).alertArmed)
        // A point not later than the history brings nothing.
        assertNull(runBlocking { service.replaceHistory(points, then = points.last()) })
        // Armed again by hand, without a bell; the alert off in the settings: the drop does not alert.
        settings.value = AppSettings(alerts = AlertSettings(pressureDropEnabled = false))
        val off = runBlocking { service.replaceHistory(points, point(360, 1011.0), alertArmed = true) }
        assertFalse(off!!.alert)
        assertTrue(off.tendency!!.changeHpa <= -3.0)
        assertNull(service.status.value.lastAlertMinute)
        assertTrue(drops.isEmpty())
        // An empty history: nothing on the screens, a file without points.
        runBlocking { service.replaceHistory(emptyList()) }
        assertTrue(service.status.value.points.isEmpty())
        assertTrue(historyOf(dir).isEmpty())
        assertTrue(problems.isEmpty(), "$problems")
    }

    private companion object {
        const val ALTITUDE = 2300.0
    }
}
