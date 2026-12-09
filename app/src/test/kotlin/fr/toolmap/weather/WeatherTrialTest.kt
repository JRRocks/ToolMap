package fr.toolmap.weather

import fr.toolmap.core.altitude.Atmosphere
import fr.toolmap.core.weather.DropAlert
import fr.toolmap.core.weather.PressurePoint
import fr.toolmap.core.weather.PressureTendency
import fr.toolmap.core.weather.TendencyWord
import fr.toolmap.core.weather.WeatherReading
import fr.toolmap.core.weather.WeatherState
import org.junit.Test
import java.io.File
import kotlin.math.roundToLong
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The histories of the testing tools (P41.3.7): the story of the previews as the debug APK carries it, with the values
 * the previews show (`docs/previews/p41-barometre`), and the drop and the rise that drive the alert.
 */
class WeatherTrialTest {
    private val end = 29_418_510L

    private val story = WeatherTrial.story(File("src/debug/assets/${WeatherTrial.STORY_ASSET}").readText(), end)

    /** Rounded to 0.1 hPa, as the screens say it. */
    private fun tenth(hpa: Double) = (hpa * 10).roundToLong() / 10.0

    @Test
    fun `the story is the 72 hours of the previews, ending at the minute asked`() {
        val points = story.points
        assertEquals(562, points.size)
        assertEquals(end - 72 * 60, points.first().minute)
        assertEquals(end, points.last().minute)
        assertEquals(points.sortedBy { it.minute }, points)
        assertEquals(setOf(WeatherState.REST, WeatherState.WALK, WeatherState.BLIND), points.map { it.state }.toSet())
        // The walk from 09:00 to 17:00 and the last measure at 06:30 with the position on; the rest by the watch.
        val walk = (end - 1290)..(end - 810)
        points.forEach { assertEquals(it.minute != end && it.minute !in walk, it.fromWatch, "point ${it.minute}") }
        // The alert at 04:25, already given: −3,2 hPa in 3 h, at 1014 hPa (preview 10).
        assertEquals(end - 125, story.alertMinute)
        assertEquals(-3.2, tenth(PressureTendency.change(points, story.alertMinute)!!))
        assertEquals(1014.0, PressureTendency.level(points, story.alertMinute)!!, 0.5)
    }

    @Test
    fun `the last measure says what the screens of the previews say`() {
        val reading = WeatherReading.of(story.points, 3.0)
        assertNotNull(reading)
        assertEquals(end, reading.minute)
        assertEquals(WeatherState.REST, reading.state)
        // « Pression · 1010 hPa », « −4,4 hPa en 3 h » in red, « 763,38 hPa à 2300 m ».
        assertEquals(1010.0, reading.seaLevelHpa, 0.5)
        assertEquals(-4.4, tenth(reading.tendency!!.changeHpa))
        assertEquals(TendencyWord.FALLING_FAST, reading.tendency!!.word)
        assertEquals(763.38, reading.pressureHpa)
        assertEquals(2300.0, reading.altitudeMeters!!, 0.5)
        assertEquals(Atmosphere.seaLevelHpa(763.38, 2300.0), reading.seaLevelHpa, 0.005)
        // Only the last measure has the pressure read.
        assertTrue(story.points.dropLast(1).all { it.pressureHpa == null })
    }

    @Test
    fun `a drop rebuilds the last 3 hours into a tendency of exactly that much`() {
        val now = end + 7
        val change = WeatherTrial.change(story.points, now, -4.0)
        val kept = story.points.filter { it.minute <= now - 215 }
        assertEquals(kept, change.history.take(kept.size))
        val rebuilt = change.history.drop(kept.size)
        assertEquals((now - 210..now - 5 step 5).toList(), rebuilt.map { it.minute })
        assertEquals(now, change.last.minute)
        val level = kept.last().seaLevelHpa!!
        val all = change.history + change.last
        assertEquals(-4.0, PressureTendency.change(all, now)!!, 1e-9)
        assertEquals(level - 4.0, PressureTendency.level(all, now)!!, 1e-9)
        assertTrue(rebuilt.filter { it.minute <= now - 180 }.all { it.seaLevelHpa == level }, "steady first")
        assertTrue(all.zipWithNext().all { (a, b) -> b.seaLevelHpa!! <= a.seaLevelHpa!! || a.minute < now - 210 })
        assertTrue((rebuilt + change.last).all { it.state == WeatherState.REST && it.fromWatch })
        // The alert of the settings fires on it, once per episode: a rise arms it again.
        val alert = DropAlert(armed = true)
        assertTrue(alert.onTendency(PressureTendency.change(all, now), now, 3.0))
        assertTrue(!alert.onTendency(PressureTendency.change(all, now), now, 3.0))
        val rise = WeatherTrial.change(all, now + 1, 1.0)
        val risen = rise.history + rise.last
        assertEquals(1.0, PressureTendency.change(risen, now + 1)!!, 1e-9)
        assertTrue(!alert.onTendency(1.0, now + 1, 3.0))
        assertTrue(alert.armed)
    }

    @Test
    fun `the pressure read keeps the altitude of the last point kept, and an empty history starts at 1013,25 hPa`() {
        val now = 1_000_000L
        val home = PressurePoint(now - 400, 1015.0, 900.0, WeatherState.REST)
        val drop = WeatherTrial.change(listOf(home), now, -4.0)
        val ratio = 900.0 / 1015.0
        (drop.history.drop(1) + drop.last).forEach { assertEquals(it.seaLevelHpa!! * ratio, it.pressureHpa!!, 1e-9) }
        assertEquals(1011.0, drop.last.seaLevelHpa!!, 1e-9)

        val empty = WeatherTrial.change(emptyList(), now, -4.0)
        assertEquals(1013.25, empty.history.first().seaLevelHpa)
        assertEquals(1009.25, empty.last.seaLevelHpa!!, 1e-9)
        assertNull(empty.last.pressureHpa)
        assertEquals(-4.0, PressureTendency.change(empty.history + empty.last, now)!!, 1e-9)
    }
}
