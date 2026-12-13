package fr.toolmap.core.sun

import fr.toolmap.core.relief.SunInterval
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SunSheetTest {
    private val zone = ZoneId.of("Europe/Paris")
    private val date = LocalDate.of(2026, 12, 8)

    private fun at(text: String): Long = date.atTime(LocalTime.parse(text)).atZone(zone).toInstant().toEpochMilli()

    private fun hm(ms: Long?): String =
        java.time.Instant.ofEpochMilli(ms!! + 30_000L).atZone(zone).toLocalTime().toString().take(5)

    @Test
    fun goldenHoursAreCutToTheDirectSun() {
        // Chamonix, centre, 8 December 2026 (spec § 3.3): direct sun 12:09 → 16:06.
        val day = SunDay.of(date.atStartOfDay(zone).toInstant().toEpochMilli(), 45.9237, 6.8694)
        val sheet = SunSheet(day, listOf(SunInterval(at("12:09"), at("16:06"))))
        assertEquals(3 * 3_600_000L + 57 * 60_000L, sheet.directMs)
        val morning = assertNotNull(sheet.goldenMorning)
        assertTrue(morning.hidden)
        assertEquals("07:40", hm(morning.startMs))
        assertEquals("08:51", hm(morning.endMs))
        val evening = assertNotNull(sheet.goldenEvening)
        assertEquals("15:58", hm(evening.litStartMs))
        assertEquals("16:06", hm(evening.litEndMs))
        assertEquals("07:27", hm(sheet.blueMorning?.startMs))
        assertEquals("17:22", hm(sheet.blueEvening?.endMs))
    }

    @Test
    fun noSunMeansEveryGoldenHourHidden() {
        val day = SunDay.of(date.atStartOfDay(zone).toInstant().toEpochMilli(), 45.9237, 6.8694)
        val sheet = SunSheet(day, emptyList())
        assertEquals(null, sheet.firstSunMs)
        assertTrue(sheet.goldenMorning!!.hidden && sheet.goldenEvening!!.hidden)
    }
}
