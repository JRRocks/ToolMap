package fr.toolmap.data.weather

import fr.toolmap.core.altitude.Atmosphere
import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.record.Fix
import fr.toolmap.core.settings.AlertSettings
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.weather.PressureHistory
import fr.toolmap.core.weather.PressureHistoryCodec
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
        service.onStart()
        for (second in 0 until minutes * 60) {
            val t = t0 + second * 1000L
            service.onPressure(station(weather(t)), t)
            if (second % 5 == 0) {
                val fix =
                    Fix(
                        lat = 45.0,
                        lon = 6.5,
                        ele = ALTITUDE,
                        timeMillis = t,
                        accuracyMeters = 5.0,
                        verticalAccuracyMeters = 5.0,
                        eleIsMsl = true,
                    )
                service.onFix(fix, t)
            }
        }
        service.onStop()
    }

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
        assertEquals((0L..30L step 5).map { t0 / 60_000L + it }, status.points.map { it.minute })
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
        assertEquals(t0 + 30 * 60_000L, state.lastPointMillis)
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
        assertEquals(weather(t0 + minute * 60_000L), drop.seaLevelHpa!!, 0.3)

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
        continuous(service, 6)
        assertEquals(2, historyOf(dir).size)
        assertNotNull(WeatherSnapshotCodec.decodeOrNull(File(dir, WeatherFiles.STATE).readText()))
    }

    @Test
    fun `a measure of the watch without a point still writes the state`() {
        val dir = File(temp.root, "a")
        val service = service(dir)
        continuous(service, 21)
        // In the same minute as the last point of the continuous measure (minute 20): no new point.
        val t = t0 + 20 * 60_000L + 59_500L
        val update = runBlocking { service.onWatchMeasure(station(1015.0), false, t) }
        assertNull(update)
        val state = WeatherSnapshotCodec.decodeOrNull(File(dir, WeatherFiles.STATE).readText())
        assertEquals(t, state!!.lastMeasureMillis)
    }

    private companion object {
        const val ALTITUDE = 2300.0
    }
}
