package fr.toolmap.core.avalanche

import fr.toolmap.core.avalanche.BulletinSchedule.Known
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BulletinScheduleTest {
    /** A French legal time of December (UTC + 1). */
    private fun paris(text: String): Instant =
        LocalDateTime.parse(text).atZone(AvalancheBulletin.FRENCH_TIME).toInstant()

    private fun bulletin(
        issued: String = "2026-12-08T16:00:00",
        validUntil: String? = "2026-12-09T16:00:00",
    ): AvalancheBulletin {
        val validity = validUntil?.let { " DATEVALIDITE=\"$it\"" }.orEmpty()
        val xml =
            """<BULLETINS_NEIGE_AVALANCHE ID="3" MASSIF="MONT-BLANC" DATEBULLETIN="$issued"$validity>
              <CARTOUCHERISQUE><RISQUE RISQUE1="2" RISQUEMAXI="2"/></CARTOUCHERISQUE>
            </BULLETINS_NEIGE_AVALANCHE>"""
        return assertIs<BulletinRead.Read>(BulletinReader.read(xml.toByteArray())).bulletin
    }

    @Test
    fun `a massif never asked is asked`() {
        assertTrue(BulletinSchedule.shouldRequest(Known(), paris("2026-12-09T09:00")))
    }

    @Test
    fun `ten minutes between two requests around the publication, an hour otherwise`() {
        // 15:30 to 18:30: every 10 minutes.
        val busy = Known(lastRequest = paris("2026-12-09T16:00"))
        assertFalse(BulletinSchedule.shouldRequest(busy, paris("2026-12-09T16:09:59")))
        assertTrue(BulletinSchedule.shouldRequest(busy, paris("2026-12-09T16:10")))
        // Before 15:30 and from 18:30 on: every hour.
        val morning = Known(lastRequest = paris("2026-12-09T09:00"))
        assertFalse(BulletinSchedule.shouldRequest(morning, paris("2026-12-09T09:59:59")))
        assertTrue(BulletinSchedule.shouldRequest(morning, paris("2026-12-09T10:00")))
        val evening = Known(lastRequest = paris("2026-12-09T18:30"))
        assertFalse(BulletinSchedule.shouldRequest(evening, paris("2026-12-09T18:45")))
        assertTrue(BulletinSchedule.shouldRequest(evening, paris("2026-12-09T19:30")))
        // The window is read in French time, not in UTC (15:20 UTC is 16:20 in Paris in winter).
        val utc = Known(lastRequest = Instant.parse("2026-12-09T15:05:00Z"))
        assertTrue(BulletinSchedule.shouldRequest(utc, Instant.parse("2026-12-09T15:20:00Z")))
    }

    @Test
    fun `a bulletin received after the last publication is kept until the next one`() {
        val known = Known(bulletin = bulletin(), receivedAt = paris("2026-12-08T16:20"))
        assertFalse(BulletinSchedule.shouldRequest(known, paris("2026-12-08T23:00")))
        assertFalse(BulletinSchedule.shouldRequest(known, paris("2026-12-09T15:59")))
        // 16:00 of the next day: a new bulletin is expected.
        assertTrue(BulletinSchedule.shouldRequest(known, paris("2026-12-09T16:00")))
    }

    @Test
    fun `a bulletin received before the publication of the day is asked again after it`() {
        val known = Known(bulletin = bulletin(), receivedAt = paris("2026-12-09T08:00"))
        assertFalse(BulletinSchedule.shouldRequest(known, paris("2026-12-09T15:00")))
        assertTrue(BulletinSchedule.shouldRequest(known, paris("2026-12-09T16:05")))
    }

    @Test
    fun `out of season, one request a day`() {
        val none = Known(lastRequest = paris("2026-06-10T07:00"), lastFoundNone = true)
        assertFalse(BulletinSchedule.shouldRequest(none, paris("2026-06-10T12:00")))
        assertFalse(BulletinSchedule.shouldRequest(none, paris("2026-06-10T23:59")))
        assertTrue(BulletinSchedule.shouldRequest(none, paris("2026-06-11T00:01")))
    }

    @Test
    fun `an expired bulletin is never used on the map and is asked again`() {
        val b = bulletin()
        val at = { text: String -> ZonedDateTime.ofInstant(paris(text), AvalancheBulletin.FRENCH_TIME) }
        assertTrue(BulletinSchedule.usableOnMap(b, at("2026-12-09T15:59")))
        assertFalse(BulletinSchedule.usableOnMap(b, at("2026-12-09T16:00")))
        assertFalse(BulletinSchedule.usableOnMap(b, at("2027-01-01T12:00")))
        // A bulletin received late (after 16:00 of its validity day) is asked again, not used.
        val late = Known(bulletin = b, receivedAt = paris("2026-12-09T16:30"), lastRequest = paris("2026-12-09T16:30"))
        assertTrue(BulletinSchedule.shouldRequest(late, paris("2026-12-09T16:41")))
    }

    @Test
    fun `the last publication is today at 16 once past, yesterday before`() {
        val at = { text: String -> ZonedDateTime.ofInstant(paris(text), AvalancheBulletin.FRENCH_TIME) }
        assertEquals(paris("2026-12-08T16:00"), BulletinSchedule.lastPublication(at("2026-12-09T15:59")).toInstant())
        assertEquals(paris("2026-12-09T16:00"), BulletinSchedule.lastPublication(at("2026-12-09T16:00")).toInstant())
        // Across the change to summer time (29 March 2026), 16:00 stays 16:00 in Paris.
        assertEquals(paris("2026-03-29T16:00"), BulletinSchedule.lastPublication(at("2026-03-29T17:00")).toInstant())
    }
}
