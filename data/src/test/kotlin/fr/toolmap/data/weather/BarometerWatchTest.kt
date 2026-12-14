package fr.toolmap.data.weather

import fr.toolmap.core.altitude.Atmosphere
import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.settings.AlertSettings
import fr.toolmap.core.settings.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BarometerWatchTest {
    @get:Rule
    val temp = TemporaryFolder()

    /** The alarm as Android would hold it: the time it goes off, or none. */
    private class FakeAlarm : WatchAlarm {
        var at: Long? = null
        var sets = 0

        override fun set(elapsedMillis: Long) {
            at = elapsedMillis
            sets++
        }

        override fun cancel() {
            at = null
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val settings = MutableStateFlow(AppSettings())
    private val previousSink = Problems.sink
    private val problems = mutableListOf<Problem>()
    private val alarm = FakeAlarm()
    private var wall = 1_782_892_800_000L
    private var elapsed = 5_000_000L
    private var servicesAtWork = false
    private var reading: WatchReading? = WatchReading(station(1015.0), moved = false)
    private var measures = 0
    private val dir: File get() = temp.root

    private val weather by lazy {
        WeatherService(
            settings,
            PressureHistoryStore(File(dir, WeatherFiles.HISTORY)),
            WeatherStateStore(File(dir, WeatherFiles.STATE)),
            scope,
        )
    }

    @Before
    fun setUp() {
        Problems.sink = Problems.Sink { synchronized(problems) { problems.add(it) } }
    }

    @After
    fun tearDown() {
        scope.cancel()
        Problems.sink = previousSink
    }

    private fun station(seaLevelHpa: Double) = seaLevelHpa / Atmosphere.seaLevelHpa(1.0, 1400.0)

    private fun watch(
        barometer: Boolean = true,
        settingsShown: Boolean = true,
    ) = BarometerWatch(
        settings,
        weather,
        barometer,
        alarm,
        {
            measures++
            reading
        },
        WatchStateStore(File(dir, "watch.json")),
        { servicesAtWork },
        scope,
        clock = { wall },
        elapsed = { elapsed },
        settingsShown = settingsShown,
    )

    /** Time goes by: the wall clock and the time since the phone started. */
    private fun later(millis: Long) {
        wall += millis
        elapsed += millis
    }

    /** The alarm goes off if it is due at the time reached; whether it did. */
    private fun BarometerWatch.alarmGoesOff(): Boolean {
        val due = alarm.at ?: return false
        if (due > elapsed) return false
        alarm.at = null
        var finished = false
        onAlarm { finished = true }
        assertTrue(finished, "the receiver is told the work is done")
        return true
    }

    @Test
    fun `armed in 10 minutes once ToolMap was opened, and a measure at each alarm`() {
        val watch = watch().apply { start() }
        assertNull(alarm.at, "never opened: no watch")
        watch.onAppOpened()
        assertEquals(elapsed + BarometerWatch.INTERVAL_MILLIS, alarm.at)
        repeat(6) {
            later(BarometerWatch.INTERVAL_MILLIS)
            assertTrue(watch.alarmGoesOff())
            assertEquals(elapsed + BarometerWatch.INTERVAL_MILLIS, alarm.at, "the next alarm")
        }
        assertEquals(6, measures)
        assertEquals(6, weather.status.value.points.size)
        assertTrue(weather.status.value.points.all { it.fromWatch })
    }

    @Test
    fun `cancelled while positions are listened to, and set again when they stop`() {
        val watch = watch().apply { start() }
        watch.onAppOpened()
        weather.onStart(wall)
        assertNull(alarm.at)
        later(30 * 60_000L)
        weather.onStop()
        assertEquals(elapsed + BarometerWatch.INTERVAL_MILLIS, alarm.at)
        // An alarm that goes off while the sensor runs again measures nothing and is not set again.
        weather.onStart(wall)
        alarm.at = elapsed
        assertTrue(watch.alarmGoesOff())
        assertEquals(0, measures)
        assertNull(alarm.at)
    }

    @Test
    fun `stops after 48 hours without ToolMap on screen, unless one of its services is at work`() {
        val watch = watch().apply { start() }
        watch.onAppOpened()
        var count = 0
        while (alarm.at != null && count < 400) {
            later(BarometerWatch.INTERVAL_MILLIS)
            watch.alarmGoesOff()
            count++
        }
        assertNull(alarm.at, "no alarm any more")
        assertEquals(48 * 6, measures, "a measure every 10 minutes for 48 hours")
        // A service at work (the listening to a group, say) keeps the watch.
        servicesAtWork = true
        watch.onBoot {}
        assertEquals(elapsed + BarometerWatch.INTERVAL_MILLIS, alarm.at)
        later(BarometerWatch.INTERVAL_MILLIS)
        assertTrue(watch.alarmGoesOff())
        assertEquals(48 * 6 + 1, measures)
        // ToolMap opened again: the watch goes on without the service.
        servicesAtWork = false
        watch.onAppOpened()
        later(BarometerWatch.INTERVAL_MILLIS)
        assertTrue(watch.alarmGoesOff())
        assertEquals(48 * 6 + 2, measures)
    }

    @Test
    fun `« Mesurer aussi GPS éteint » off cancels the alarm, on sets it again at once (option B)`() {
        val watch = watch().apply { start() }
        watch.onAppOpened()
        settings.value = AppSettings(alerts = AlertSettings(pressureWatchWithoutGps = false))
        assertNull(alarm.at)
        later(60 * 60_000L)
        assertFalse(watch.alarmGoesOff())
        assertEquals(0, measures)
        settings.value = AppSettings(alerts = AlertSettings(pressureWatchWithoutGps = true))
        assertEquals(elapsed + BarometerWatch.INTERVAL_MILLIS, alarm.at, "the first measure within 10 minutes")
    }

    @Test
    fun `no watch with the alert off, or without a barometer`() {
        settings.value = AppSettings(alerts = AlertSettings(pressureDropEnabled = false))
        val off = watch().apply { start() }
        off.onAppOpened()
        assertNull(alarm.at)
        settings.value = AppSettings()
        assertEquals(elapsed + BarometerWatch.INTERVAL_MILLIS, alarm.at)
        alarm.at = null
        val none = watch(barometer = false).apply { start() }
        none.onAppOpened()
        none.onBoot {}
        assertNull(alarm.at)
    }

    @Test
    fun `no watch while its settings are not on screen, and the alarm of an earlier version is cancelled`() {
        // An alarm set by a version that ran the watch.
        alarm.at = elapsed + 300_000L
        val hidden = watch(settingsShown = false).apply { start() }
        assertNull(alarm.at, "cancelled as soon as the process starts")
        hidden.onAppOpened()
        hidden.onBoot {}
        assertNull(alarm.at)
        alarm.at = elapsed
        assertTrue(hidden.alarmGoesOff(), "an old alarm that still goes off")
        assertNull(alarm.at, "is not set again")
        assertEquals(0, measures)
        assertFalse(hidden.wanted())
    }

    @Test
    fun `an alarm already set is not put off by a new opening, but set again after a restart`() {
        val watch = watch().apply { start() }
        watch.onAppOpened()
        val first = alarm.at
        later(4 * 60_000L)
        watch.onAppOpened()
        assertEquals(first, alarm.at, "not put off")
        assertEquals(1, alarm.sets)
        // The phone restarted: Android forgot the alarm, the time since it started begins again.
        elapsed = 30_000L
        alarm.at = null
        watch.onBoot {}
        assertEquals(elapsed + BarometerWatch.INTERVAL_MILLIS, alarm.at)
        // And a process started afresh finds the alarm in its file.
        val again = watch().apply { start() }
        again.onAppOpened()
        assertEquals(elapsed + BarometerWatch.INTERVAL_MILLIS, alarm.at)
        assertEquals(2, alarm.sets)
    }

    @Test
    fun `a measure the sensor cannot give writes no point, and the watch goes on`() {
        val watch = watch().apply { start() }
        watch.onAppOpened()
        reading = null
        later(BarometerWatch.INTERVAL_MILLIS)
        assertTrue(watch.alarmGoesOff())
        assertTrue(weather.status.value.points.isEmpty())
        assertEquals(elapsed + BarometerWatch.INTERVAL_MILLIS, alarm.at)
        reading = WatchReading(station(1015.0), moved = null)
        later(BarometerWatch.INTERVAL_MILLIS)
        assertTrue(watch.alarmGoesOff())
        assertEquals(1, weather.status.value.points.size)
    }
}
