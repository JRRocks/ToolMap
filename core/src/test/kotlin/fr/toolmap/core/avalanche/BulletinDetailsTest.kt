package fr.toolmap.core.avalanche

import fr.toolmap.core.terrain.TerrainMask
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BulletinDetailsTest {
    private fun bulletin(
        risk: Risk,
        aspects: Int = 0,
        snow: SnowCover? = null,
    ) = AvalancheBulletin(
        massif = 3,
        massifName = "MONT-BLANC",
        issued = LocalDateTime.of(2026, 12, 8, 16, 0),
        validUntil = LocalDateTime.of(2026, 12, 9, 16, 0),
        nextIssue = null,
        published = null,
        amended = false,
        risk = risk,
        aspects = aspects,
        aspectsComment = "",
        natural = "",
        accidental = "",
        summary = "",
        notice = "",
        stabilityTitle = "",
        stabilityText = "",
        situations = emptyList(),
        snow = snow,
    )

    private val nwToE = TerrainMask.NW or TerrainMask.N or TerrainMask.NE or TerrainMask.E

    @Test
    fun `the example of the aperçu 06-bulletin`() {
        val risk = Risk(2, 3, "", 2, null, "", 2200, 3, "", 3, LocalDateTime.of(2026, 12, 10, 0, 0))
        val d = requireNotNull(BulletinDetails.of(bulletin(risk, nwToE, SnowCover(1400, 1800, emptyList()))))
        assertEquals(RiskSummary.Split.Altitude(3, 2, 2200), d.summary.split)
        assertEquals(LocalDateTime.of(2026, 12, 9, 16, 0), d.validUntil)
        assertEquals(nwToE, d.markedAspects)
        assertEquals(listOf(BulletinDetails.DayChange(2, 3, BulletinDetails.Zone.Above(2200))), d.dayChanges)
        assertEquals(3, d.dayHighest)
        assertEquals(BulletinDetails.Snow(1400, 1800), d.snow)
        assertEquals(BulletinDetails.Tomorrow(3, 0), d.tomorrow)
    }

    @Test
    fun `the first zone below the altitude, by halves, everywhere`() {
        val below = Risk(1, 2, "<2400", 3, null, ">2400", 2400, null, "", null, null)
        assertEquals(
            listOf(BulletinDetails.DayChange(1, 2, BulletinDetails.Zone.Below(2400))),
            requireNotNull(BulletinDetails.of(bulletin(below))).dayChanges,
        )
        val halves = Risk(3, null, "N", 2, 1, "S", null, null, "", null, null)
        assertEquals(
            listOf(BulletinDetails.DayChange(2, 1, BulletinDetails.Zone.Half('S'))),
            requireNotNull(BulletinDetails.of(bulletin(halves))).dayChanges,
        )
        val one = Risk(2, 3, "", null, null, "", null, null, "", null, null)
        assertEquals(
            listOf(BulletinDetails.DayChange(2, 3, BulletinDetails.Zone.Everywhere)),
            requireNotNull(BulletinDetails.of(bulletin(one))).dayChanges,
        )
    }

    @Test
    fun `no change, no snow limit, tomorrow higher or lower`() {
        val up = Risk(2, null, "", null, null, "", null, 2, "", 3, null)
        val d = requireNotNull(BulletinDetails.of(bulletin(up, snow = SnowCover(null, null, emptyList()))))
        assertEquals(emptyList(), d.dayChanges)
        assertNull(d.snow)
        assertEquals(BulletinDetails.Tomorrow(3, 1), d.tomorrow)
        val down = Risk(4, null, "", null, null, "", null, null, "", 2, null)
        assertEquals(BulletinDetails.Tomorrow(2, -1), requireNotNull(BulletinDetails.of(bulletin(down))).tomorrow)
        assertNull(BulletinDetails.of(bulletin(Risk(null, null, "", null, null, "", null, null, "", null, null))))
    }
}
