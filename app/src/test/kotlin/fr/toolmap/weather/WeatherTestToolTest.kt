package fr.toolmap.weather

import android.app.Application
import android.content.Context
import fr.toolmap.alert.AndroidAlertNotifier
import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.settings.PressureUnit
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.weather.PressureDrop
import fr.toolmap.data.weather.PressureHistoryStore
import fr.toolmap.data.weather.WeatherFiles
import fr.toolmap.data.weather.WeatherService
import fr.toolmap.data.weather.WeatherStateStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The commands of `dumpsys activity … weather` (P41.3.7, `tools/emulator/baro.sh`): the story of the previews from the
 * assets of the debug APK, a drop that alerts once per episode, a rise that arms the alert again, the settings, the
 * barometer read; one line each.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class WeatherTestToolTest {
    @get:Rule
    val temp = TemporaryFolder()

    private val context: Context get() = RuntimeEnvironment.getApplication()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val drops = mutableListOf<PressureDrop>()
    private val previousSink = Problems.sink
    private val problems = mutableListOf<Problem>()
    private lateinit var settings: SettingsStore
    private lateinit var alerts: PressureAlerts
    private lateinit var tool: WeatherTestTool

    @Before
    fun setUp() {
        Problems.sink = Problems.Sink { synchronized(problems) { problems.add(it) } }
        settings = SettingsStore(File(temp.root, "settings.json"))
        // Robolectric has no ringtone to play: the sound is left out.
        settings.update { it.copy(alerts = it.alerts.copy(sound = false)) }
        alerts = PressureAlerts(AndroidAlertNotifier(context, settings))
        val weather =
            WeatherService(
                settings.settings,
                PressureHistoryStore(File(temp.root, WeatherFiles.HISTORY)),
                WeatherStateStore(File(temp.root, WeatherFiles.STATE)),
                scope,
                {
                    drops.add(it)
                    alerts.onPressureDrop(it)
                },
            )
        tool = WeatherTestTool(context, weather, settings, alerts)
    }

    @After
    fun tearDown() {
        scope.cancel()
        Problems.sink = previousSink
    }

    /** The answer to `dumpsys … weather <words>`. */
    private fun ask(vararg words: String): String {
        val out = StringWriter()
        assertTrue(tool.dump(arrayOf("weather", *words), PrintWriter(out, true)))
        return out.toString().trim()
    }

    /** The value of [key] in an answer: `key=value`. */
    private fun String.field(key: String): String =
        Regex("(?:^| )$key=(\\S+)").find(this)?.groupValues?.get(1) ?: error("no $key in « $this »")

    @Test
    fun `the story of the previews takes the place of the history`() {
        val empty = ask("status")
        assertTrue(empty.startsWith("weather status points=0 "), empty)
        assertEquals("on", empty.field("alert"))
        assertEquals("3.00", empty.field("threshold"))
        assertEquals("on", empty.field("watch"))
        assertEquals("hpa", empty.field("unit"))

        val before = System.currentTimeMillis() / 60_000L
        val story = ask("story")
        val after = System.currentTimeMillis() / 60_000L
        assertTrue(story.startsWith("weather story done "), story)
        assertEquals("562", story.field("points"))
        assertEquals("rest", story.field("state"), "the state of the last point, « au repos » on the screen")
        assertEquals("-4.39", story.field("change"))
        assertEquals("1010.63", story.field("level"))
        assertEquals("no", story.field("armed"))
        assertTrue(drops.isEmpty(), "the alert of the story is already given: no notification")
        val last = story.field("to")
        assertTrue(last == clock(before) || last == clock(after), "$last, now ${clock(before)}")
        assertTrue(story.field("bell") == clock(before - 125) || story.field("bell") == clock(after - 125), story)
        assertTrue(problems.isEmpty(), "$problems")
    }

    @Test
    fun `a drop alerts once per episode, and a rise arms the alert again`() {
        ask("story")
        val drop = ask("drop")
        assertTrue(drop.startsWith("weather drop change=-4.00 alert=no "), "the story's alert is not armed: $drop")
        assertEquals("-4.00", ask("status").field("change"))
        val rise = ask("rise")
        assertEquals("+1.00", rise.field("change"))
        assertEquals("no", rise.field("alert"))
        assertEquals("yes", rise.field("armed"))

        val first = ask("drop")
        assertEquals("-4.00", first.field("change"))
        assertEquals("yes", first.field("alert"))
        assertEquals("no", first.field("armed"))
        assertEquals(first.field("to"), first.field("bell"))
        // The notification is in the shade; the banner waits for ToolMap on screen.
        assertEquals("yes", first.field("notification"))
        assertEquals("no", first.field("banner"))
        val alert = drops.single()
        assertEquals(-4.0, alert.changeHpa, 1e-9)

        assertEquals("no", ask("drop").field("alert"), "once per episode")
        assertEquals(1, drops.size)
        // « Compris »: no notification any more.
        alerts.dismiss()
        assertEquals("no", ask("status").field("notification"))
        alerts.onScreen(true)
        ask("rise")
        val again = ask("drop", "3.5")
        assertEquals("yes", again.field("alert"))
        assertEquals("yes", again.field("notification"))
        assertEquals("yes", again.field("banner"))
        assertEquals(-3.5, drops.last().changeHpa, 1e-9)

        // A threshold of 5 hPa: the drop by default goes 1 hPa beyond it.
        settings.update { it.copy(alerts = it.alerts.copy(pressureDropHpa = 5.0)) }
        ask("rise")
        assertEquals("-6.00", ask("drop").field("change"))
        assertTrue(problems.isEmpty(), "$problems")
    }

    @Test
    fun `clear leaves no history, the alert armed, no bell`() {
        ask("story")
        val clear = ask("clear")
        assertTrue(clear.startsWith("weather clear done points=0 "), clear)
        assertEquals("yes", clear.field("armed"))
        assertEquals("-", clear.field("bell"))
        // From nothing, a drop starts at 1013,25 hPa.
        val drop = ask("drop")
        assertEquals("yes", drop.field("alert"))
        assertEquals("1009.25", drop.field("level"))
    }

    @Test
    fun `the settings of the barometer, and the barometer read`() {
        assertEquals("weather unit unit=mmhg", ask("unit", "mmhg"))
        assertEquals(PressureUnit.MMHG, settings.settings.value.pressure)
        assertTrue(ask("watch", "off").startsWith("weather watch off "))
        assertFalse(settings.settings.value.alerts.pressureWatchWithoutGps)
        assertTrue(ask("alert", "off").startsWith("weather alert off "))
        assertFalse(settings.settings.value.alerts.pressureDropEnabled)
        // The alert off: a drop changes the history, and does not alert.
        val drop = ask("drop")
        assertEquals("-4.00", drop.field("change"))
        assertEquals("no", drop.field("alert"))
        assertTrue(drops.isEmpty())
        ask("alert", "on")
        ask("watch", "on")
        assertTrue(settings.settings.value.alerts.pressureDropEnabled)
        assertTrue(settings.settings.value.alerts.pressureWatchWithoutGps)
        // Robolectric has no barometer.
        assertEquals("weather sensor none", ask("sensor"))
    }

    @Test
    fun `a command it does not know, or a wrong value, gives the usage, and other dumps are not its own`() {
        assertTrue(ask("tide").startsWith("weather tide usage: "))
        assertTrue(ask("unit", "bar").startsWith("weather unit usage: "))
        assertTrue(ask("drop", "-2").startsWith("weather drop usage: "))
        assertTrue(ask("watch").startsWith("weather watch usage: "))
        assertFalse(tool.dump(arrayOf("engine-bench"), PrintWriter(StringWriter())))
        assertTrue(problems.isEmpty(), "$problems")
    }

    private fun clock(minute: Long) =
        java.time.LocalDateTime
            .ofInstant(java.time.Instant.ofEpochSecond(minute * 60), java.time.ZoneId.systemDefault())
            .toString()
}
