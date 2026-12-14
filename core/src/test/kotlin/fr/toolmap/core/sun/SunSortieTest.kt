package fr.toolmap.core.sun

import fr.toolmap.core.sun.SunDay.Polar
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The expectations of the outing (P41.6, ADR-191) on the sun of the relief (P41.4.1): written by the outing's session
 * on its own first copy of `Sun`, kept by the P41 test version to say whether a call changed (ADR-191, decision 1).
 */
class SunSortieTest {
    private val paris = ZoneId.of("Europe/Paris")

    /** Centre of Chamonix, the point of docs/specs/relief-soleil-vue.md § 3.3 and docs/specs/sortie.md § 2.3. */
    private val lat = 45.9237
    private val lon = 6.8694

    private fun day(date: LocalDate) = SunDay.of(date.atStartOfDay(paris).toInstant().toEpochMilli(), lat, lon)

    /** The local time to the nearest minute, as the screens show it. */
    private fun hm(ms: Long?): String {
        val t = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(ms!! + 30_000), paris)
        return "%02d:%02d".format(t.hour, t.minute)
    }

    @Test
    fun `Chamonix on 8 December 2026 matches the relief specification`() {
        val d = day(LocalDate.of(2026, 12, 8))
        assertEquals(Polar.NONE, d.polar)
        assertEquals("08:01", hm(d.sunrise))
        assertEquals("16:48", hm(d.sunset))
        assertEquals("07:27", hm(d.civilDawn))
        assertEquals("17:22", hm(d.civilDusk))
        assertEquals("06:49", hm(d.nauticalDawn))
        assertEquals("17:59", hm(d.nauticalDusk))
        assertEquals("06:13", hm(d.astronomicalDawn))
        assertEquals("18:36", hm(d.astronomicalDusk))
        assertEquals("07:40", hm(d.blueHourEnd))
        assertEquals("17:09", hm(d.blueHourStart))
        assertEquals("08:51", hm(d.goldenHourEnd))
        assertEquals("15:58", hm(d.goldenHourStart))
        assertEquals("12:24", hm(d.noon))
        assertEquals(21.4, d.noonElevationDeg, 0.06)
    }

    @Test
    fun `Saturday 12 December 2026 in Chamonix`() {
        val d = day(LocalDate.of(2026, 12, 12))
        assertEquals("16:47", hm(d.sunset))
        assertEquals("17:22", hm(d.civilDusk))
    }

    @Test
    fun `polar day and polar night give no events`() {
        val tromsoLat = 69.65
        val tromsoLon = 18.96
        val oslo = ZoneId.of("Europe/Oslo")
        val summer =
            SunDay.of(
                LocalDate.of(2026, 6, 21).atStartOfDay(oslo).toInstant().toEpochMilli(),
                tromsoLat,
                tromsoLon,
            )
        assertEquals(Polar.DAY, summer.polar)
        assertNull(summer.sunrise)
        assertNull(summer.sunset)
        val winter =
            SunDay.of(
                LocalDate.of(2026, 12, 21).atStartOfDay(oslo).toInstant().toEpochMilli(),
                tromsoLat,
                tromsoLon,
            )
        assertEquals(Polar.NIGHT, winter.polar)
        assertNull(winter.sunset)
        assertNotNull(winter.civilDusk)
    }

    @Test
    fun `position at noon faces south and refraction lifts a low sun`() {
        val d = day(LocalDate.of(2026, 12, 8))
        val p = Sun.position(d.noon, lat, lon)
        assertEquals(180.0, p.azimuthDeg, 0.1)
        assertEquals(0.0, Sun.refractionDeg(86.0))
        assertTrue(Sun.refractionDeg(0.0) > 0.4 && Sun.refractionDeg(0.0) < 0.6)
        val atSunset = Sun.position(d.sunset!!, lat, lon)
        assertEquals(-0.833 + Sun.refractionDeg(-0.833), atSunset.elevationDeg, 0.01)
        assertTrue(atSunset.azimuthDeg in 225.0..240.0)
    }
}
