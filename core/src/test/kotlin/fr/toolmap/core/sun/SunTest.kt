package fr.toolmap.core.sun

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * P41.4.1: the sun against NREL's SPA (`tools/relief/spa_reference.py`, 6 places, 2026–2030), and the worked example
 * of `docs/specs/relief-soleil-vue.md` § 3.3.
 */
class SunTest {
    private data class Pos(
        val place: String,
        val lat: Double,
        val lon: Double,
        val ms: Long,
        val el: Double,
        val az: Double,
    )

    private data class Ev(
        val place: String,
        val lat: Double,
        val lon: Double,
        val dayStart: Long,
        val name: String,
        val ms: Long?,
    )

    private val lines =
        javaClass
            .getResourceAsStream("/sun/spa-reference.csv")!!
            .bufferedReader()
            .readLines()
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .map { it.split(',') }

    private val positions =
        lines.filter { it[0] == "P" }.map {
            Pos(it[1], it[2].toDouble(), it[3].toDouble(), it[4].toLong(), it[5].toDouble(), it[6].toDouble())
        }
    private val events =
        lines.filter { it[0] == "E" }.map {
            Ev(
                it[1],
                it[2].toDouble(),
                it[3].toDouble(),
                it[4].toLong(),
                it[5],
                it[6].takeIf { v ->
                    v != "-"
                }?.toLong(),
            )
        }

    private val polarPlaces = setOf("Tromso", "Longyearbyen")

    @Test
    fun positionMatchesSpa() {
        assertTrue(positions.size > 1000)
        var checkedEl = 0
        var checkedAz = 0
        for (p in positions) {
            val got = Sun.position(p.ms, p.lat, p.lon)
            if (p.el > 1.0) {
                assertTrue(
                    abs(got.elevationDeg - p.el) <= 0.02,
                    "${p.place} ${p.ms}: elevation ${got.elevationDeg} vs ${p.el}",
                )
                checkedEl++
            }
            if (p.el > 1.0 && p.el < 85.0) {
                val d = abs(((got.azimuthDeg - p.az + 540.0) % 360.0) - 180.0)
                assertTrue(d <= 0.1, "${p.place} ${p.ms}: azimuth ${got.azimuthDeg} vs ${p.az}")
                checkedAz++
            }
        }
        assertTrue(checkedEl > 500 && checkedAz > 500)
    }

    private fun SunDay.event(name: String): Long? =
        when (name) {
            "sunrise" -> sunrise
            "sunset" -> sunset
            "civilDawn" -> civilDawn
            "civilDusk" -> civilDusk
            "nauticalDawn" -> nauticalDawn
            "nauticalDusk" -> nauticalDusk
            "astronomicalDawn" -> astronomicalDawn
            "astronomicalDusk" -> astronomicalDusk
            "blueHourEnd" -> blueHourEnd
            "blueHourStart" -> blueHourStart
            "goldenHourEnd" -> goldenHourEnd
            "goldenHourStart" -> goldenHourStart
            else -> error(name)
        }

    @Test
    fun eventsMatchSpaAtMiddleLatitudes() {
        var checked = 0
        for (e in events.filter { it.place !in polarPlaces }) {
            val day = SunDay.of(e.dayStart, e.lat, e.lon)
            val got = day.event(e.name)
            if (e.ms == null) {
                assertNull(got, "${e.place} ${e.dayStart} ${e.name}")
                continue
            }
            assertNotNull(got, "${e.place} ${e.dayStart} ${e.name}")
            assertTrue(abs(got - e.ms) <= 10_000, "${e.place} ${e.dayStart} ${e.name}: ${got - e.ms} ms")
            checked++
        }
        assertTrue(checked > 1000)
    }

    @Test
    fun polarPlacesGiveNullAndPolarRight() {
        var nulls = 0
        for (e in events.filter { it.place in polarPlaces }) {
            val day = SunDay.of(e.dayStart, e.lat, e.lon)
            val got = day.event(e.name)
            // Near polar days the sun grazes the threshold: the instant may be off by up to ~16 min, and an event
            // within a few minutes of not happening may be found by one method only. Away from that, both agree.
            if (e.ms == null || got == null) {
                if (e.ms == null && got == null) nulls++
                continue
            }
            assertTrue(abs(got - e.ms) <= 1_200_000, "${e.place} ${e.dayStart} ${e.name}: ${got - e.ms} ms")
        }
        assertTrue(nulls > 50)
        // Longyearbyen: polar night in December, polar day in June.
        val zone = ZoneId.of("Europe/Oslo")
        val winter = SunDay.of(midnight(2026, 12, 21, zone), 78.22, 15.65)
        assertEquals(SunDay.Polar.NIGHT, winter.polar)
        assertNull(winter.sunrise)
        assertNull(winter.sunset)
        val summer = SunDay.of(midnight(2027, 6, 21, zone), 78.22, 15.65)
        assertEquals(SunDay.Polar.DAY, summer.polar)
        assertNull(summer.sunrise)
        assertNull(summer.civilDusk)
        assertEquals(SunDay.Polar.NONE, SunDay.of(midnight(2027, 3, 20, zone), 78.22, 15.65).polar)
    }

    private fun midnight(
        y: Int,
        m: Int,
        d: Int,
        zone: ZoneId,
    ) = ZonedDateTime.of(LocalDate.of(y, m, d), LocalTime.MIDNIGHT, zone).toInstant().toEpochMilli()

    private fun hhmm(
        ms: Long?,
        zone: ZoneId,
    ): String {
        val t = java.time.Instant.ofEpochMilli(ms!! + 30_000).atZone(zone)
        return "%02d:%02d".format(t.hour, t.minute)
    }

    @Test
    fun chamonixExampleOfTheSpecification() {
        val zone = ZoneId.of("Europe/Paris")
        val day = SunDay.of(midnight(2026, 12, 8, zone), 45.9237, 6.8694)
        assertEquals("06:13", hhmm(day.astronomicalDawn, zone))
        assertEquals("18:36", hhmm(day.astronomicalDusk, zone))
        assertEquals("06:49", hhmm(day.nauticalDawn, zone))
        assertEquals("17:59", hhmm(day.nauticalDusk, zone))
        assertEquals("07:27", hhmm(day.civilDawn, zone))
        assertEquals("17:22", hhmm(day.civilDusk, zone))
        assertEquals("07:40", hhmm(day.blueHourEnd, zone))
        assertEquals("17:09", hhmm(day.blueHourStart, zone))
        assertEquals("08:01", hhmm(day.sunrise, zone))
        assertEquals("16:48", hhmm(day.sunset, zone))
        assertEquals("08:51", hhmm(day.goldenHourEnd, zone))
        assertEquals("15:58", hhmm(day.goldenHourStart, zone))
        assertEquals("12:24", hhmm(day.noon, zone))
        assertEquals(21.4, day.noonElevationDeg, 0.05)
        assertEquals(SunDay.Polar.NONE, day.polar)
    }

    @Test
    fun refractionIsNoaas() {
        assertEquals(0.0, Sun.refractionDeg(86.0))
        assertTrue(Sun.refractionDeg(0.0) > 0.45 && Sun.refractionDeg(0.0) < 0.5)
        assertTrue(Sun.refractionDeg(45.0) < 0.02)
    }
}
