package fr.toolmap.data.avalanche

import fr.toolmap.core.avalanche.AvalancheBulletin
import fr.toolmap.core.avalanche.BulletinRead
import fr.toolmap.core.avalanche.BulletinReader
import fr.toolmap.core.avalanche.BulletinSchedule
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BulletinTrialTest {
    @Test
    fun `the testing tools' bulletin reads as one of the Mont-Blanc, valid now and not a day later`() {
        val now = LocalDateTime.of(2026, 12, 14, 9, 30)
        val bulletin = assertIs<BulletinRead.Read>(BulletinReader.read(BulletinTrial.xml(now))).bulletin
        assertEquals(BulletinTrial.MASSIF, bulletin.massif)
        assertEquals(LocalDateTime.of(2026, 12, 14, 8, 0), bulletin.issued)
        assertEquals(1100, bulletin.snow?.northLimit)
        assertEquals(1400, bulletin.snow?.southLimit)
        assertTrue(BulletinSchedule.usableOnMap(bulletin, AvalancheBulletin.zoned(now)))
        assertFalse(BulletinSchedule.usableOnMap(bulletin, AvalancheBulletin.zoned(now.plusDays(1))))
    }
}
