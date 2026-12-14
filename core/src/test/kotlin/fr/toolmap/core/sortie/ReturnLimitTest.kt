package fr.toolmap.core.sortie

import fr.toolmap.core.sun.SunDay
import fr.toolmap.core.sun.SunDay.Polar
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReturnLimitTest {
    private val zone = ZoneId.of("Europe/Paris")
    private val day = LocalDate.of(2026, 12, 8)
    private val lat = 45.9237
    private val lon = 6.8694
    private val sun = ReturnLimit.sunDay(day, zone, lat, lon)
    private val start = at(9, 7)
    private val ridges = at(16, 6)

    private fun at(
        h: Int,
        m: Int,
    ) = ZonedDateTime.of(2026, 12, 8, h, m, 0, 0, zone).toInstant().toEpochMilli()

    private fun hm(ms: Long?): String {
        val t = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(ms!! + 30_000), zone)
        return "%02d:%02d".format(t.hour, t.minute)
    }

    private fun limit(
        choice: LimitChoice = LimitChoice(),
        terrain: TerrainSunInfo = TerrainSunInfo.Known(ridges),
        watcher: Long? = null,
        sunDay: SunDay = sun,
    ) = ReturnLimit.compute(choice, sunDay, terrain, day, zone, start, watcher)

    @Test
    fun `the default is the last sun behind the ridges, no margin`() {
        val r = limit()
        assertEquals(LimitSource.LAST_SUN, r.source)
        assertEquals(ridges, r.time)
        assertEquals(ridges, r.deadline)
        assertNull(r.fallback)
        assertEquals("17:22", hm(r.night))
    }

    @Test
    fun `sunset and end of civil dusk in Chamonix on 8 December 2026`() {
        assertEquals("16:48", hm(limit(LimitChoice(LimitSource.SUNSET)).deadline))
        assertEquals("17:22", hm(limit(LimitChoice(LimitSource.CIVIL_DUSK)).deadline))
    }

    @Test
    fun `the margin is taken off`() {
        assertEquals(at(15, 51), limit(LimitChoice(marginMinutes = 15)).deadline)
        assertEquals(at(15, 36), limit(LimitChoice(marginMinutes = 30)).deadline)
        assertEquals(ridges, limit(LimitChoice(marginMinutes = 30)).time)
    }

    @Test
    fun `a ridge of known height to the west hides the sun at the hand-checked time`() {
        // A ridge 3.0° high all along the west: the sun's upper edge (center − 16') leaves it when the apparent
        // center is at 3.0° − 0.267°. By hand: about 2.46° of geometric height above sunset (−0.833°), the sun going
        // down by about 0.125° a minute at 46° N in December (15°/h × cos 46° × cos 23° × sin of its azimuth), so
        // some 26 min before the sunset of 16:48: 16:22, to a few minutes. Searched minute by minute on
        // Sun.position, then given as the terrain answer.
        var t = at(12, 30)
        while (fr.toolmap.core.sun.Sun.position(t, lat, lon).elevationDeg > 3.0 - 0.267) t += 60_000
        assertEquals("16:25", hm(t))
        val r = limit(terrain = TerrainSunInfo.Known(t))
        assertEquals(LimitSource.LAST_SUN, r.source)
        assertEquals("16:25", hm(r.deadline))
    }

    @Test
    fun `without elevations the limit is the sunset, and it says so`() {
        val r = limit(terrain = TerrainSunInfo.Missing)
        assertEquals(LimitSource.SUNSET, r.source)
        assertEquals(LimitSource.LAST_SUN, r.requested)
        assertEquals(LimitFallback.NO_RELIEF, r.fallback)
        assertEquals("16:48", hm(r.deadline))
    }

    @Test
    fun `a partial horizon keeps the last sun and its reach`() {
        val r = limit(terrain = TerrainSunInfo.Known(at(16, 15), reachKm = 12.0))
        assertEquals(LimitSource.LAST_SUN, r.source)
        assertEquals(12.0, r.reliefReachKm)
        assertEquals(at(16, 15), r.deadline)
    }

    @Test
    fun `no sun at the arrival point, or sun gone before the start, falls back to the sunset`() {
        val none = limit(terrain = TerrainSunInfo.Known(null))
        assertEquals(LimitFallback.NO_SUN_TODAY, none.fallback)
        assertEquals("16:48", hm(none.deadline))
        val gone = ReturnLimit.compute(LimitChoice(), sun, TerrainSunInfo.Known(at(14, 10)), day, zone, at(14, 30))
        assertEquals(LimitFallback.SUN_ALREADY_GONE, gone.fallback)
        assertEquals(at(14, 10), gone.sunGoneAt)
        assertEquals("16:48", hm(gone.deadline))
    }

    @Test
    fun `a chosen time, and the watcher's time when it is earlier`() {
        val chosen = limit(LimitChoice(LimitSource.CHOSEN, chosenMinuteOfDay = 16 * 60 + 30))
        assertEquals(at(16, 30), chosen.deadline)
        assertEquals(LimitSource.CHOSEN, chosen.source)
        assertEquals(LimitFallback.NO_CHOSEN_TIME, limit(LimitChoice(LimitSource.CHOSEN)).fallback)
        val watcher = limit(watcher = at(15, 0))
        assertEquals(LimitSource.WATCHER, watcher.source)
        assertEquals(LimitSource.LAST_SUN, watcher.requested)
        assertEquals(at(15, 0), watcher.deadline)
        assertEquals(LimitSource.LAST_SUN, limit(watcher = at(17, 0)).source)
        assertEquals(at(14, 45), limit(LimitChoice(marginMinutes = 15), watcher = at(15, 0)).deadline)
    }

    @Test
    fun `polar day and night`() {
        val oslo = ZoneId.of("Europe/Oslo")
        val summer = ReturnLimit.sunDay(LocalDate.of(2026, 6, 21), oslo, 69.65, 18.96)
        assertEquals(Polar.DAY, summer.polar)
        val r = limit(LimitChoice(LimitSource.SUNSET), sunDay = summer)
        assertNull(r.deadline)
        assertEquals(LimitFallback.POLAR_DAY, r.fallback)
        val winter = ReturnLimit.sunDay(LocalDate.of(2026, 12, 21), oslo, 69.65, 18.96)
        assertEquals(LimitFallback.POLAR_NIGHT, limit(terrain = TerrainSunInfo.Missing, sunDay = winter).fallback)
        assertEquals(at(15, 0), limit(terrain = TerrainSunInfo.Missing, sunDay = winter, watcher = at(15, 0)).deadline)
    }

    @Test
    fun `an outing past midnight aims at the next day`() {
        val late = ZonedDateTime.of(2026, 12, 9, 0, 30, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(LocalDate.of(2026, 12, 9), ReturnLimit.day(late, zone))
    }
}
