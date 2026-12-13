package fr.toolmap.core.avalanche

import fr.toolmap.core.terrain.TerrainMask
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RiskSummaryTest {
    private fun bulletin(
        risk: Risk,
        aspects: Int = 0,
        name: String = "MONT-BLANC",
    ) = AvalancheBulletin(
        massif = 3,
        massifName = name,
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
        snow = null,
    )

    private fun risk(
        level1: Int?,
        level2: Int?,
        altitude: Int? = null,
        zone1: String = "",
        zone2: String = "",
        change1: Int? = null,
    ) = Risk(level1, change1, zone1, level2, null, zone2, altitude, null, "", null, null)

    private val nwToE = TerrainMask.NW or TerrainMask.N or TerrainMask.NE or TerrainMask.E

    @Test
    fun `the example of the aperçu, 3 above 2200 m and 2 below, mostly NW to E`() {
        val s = requireNotNull(RiskSummary.of(bulletin(risk(3, 2, 2200), nwToE)))
        assertEquals("Mont-Blanc", s.name)
        assertEquals(setOf(2, 3), s.levels)
        assertEquals(RiskSummary.Split.Altitude(3, 2, 2200), s.split)
        assertEquals(nwToE, s.aspects)
        assertEquals(LocalDateTime.of(2026, 12, 8, 16, 0), s.issued)
    }

    @Test
    fun `one level everywhere, the highest of the day, every aspect counted as none`() {
        val s = requireNotNull(RiskSummary.of(bulletin(risk(2, null, change1 = 3), TerrainMask.ALL_ASPECTS)))
        assertEquals(setOf(3), s.levels)
        assertEquals(RiskSummary.Split.One(3), s.split)
        assertEquals(0, s.aspects)
        // The same level above and below the altitude is one level.
        assertEquals(RiskSummary.Split.One(2), RiskSummary.of(bulletin(risk(2, 2, 2000)))?.split)
    }

    @Test
    fun `two levels by half of the compass`() {
        val s = requireNotNull(RiskSummary.of(bulletin(risk(3, 2, zone1 = "N", zone2 = "S"))))
        assertEquals(RiskSummary.Split.Halves(3, 'N', 2, 'S'), s.split)
        assertEquals(setOf(2, 3), s.levels)
    }

    @Test
    fun `no level, no summary`() {
        assertNull(RiskSummary.of(bulletin(risk(null, null))))
    }

    @Test
    fun `names in the case and with the accents of the app`() {
        assertEquals("Mont-Blanc", RiskSummary.displayName("MONT-BLANC"))
        assertEquals("Haute-Ariège", RiskSummary.displayName("HAUTE-ARIEGE"))
        assertEquals("Dévoluy", RiskSummary.displayName("DEVOLUY"))
        assertEquals("Orlu St-Barthélemy", RiskSummary.displayName("ORLU ST-BARTHELEMY"))
        assertEquals("Haut-Var Haut-Verdon", RiskSummary.displayName("HAUT-VAR HAUT-VERDON"))
    }

    @Test
    fun `the name of a massif after « de »`() {
        assertEquals("du Mont-Blanc", RiskSummary.ofMassif("Mont-Blanc"))
        assertEquals("des Aravis", RiskSummary.ofMassif("Aravis"))
        assertEquals("de la Haute-Ariège", RiskSummary.ofMassif(RiskSummary.displayName("HAUTE-ARIEGE")))
        assertEquals("de l'Oisans", RiskSummary.ofMassif("Oisans"))
        assertEquals("de Belledonne", RiskSummary.ofMassif("Belledonne"))
        assertEquals("d'Aspe-Ossau", RiskSummary.ofMassif("Aspe-Ossau"))
        assertEquals("d'Andorre", RiskSummary.ofMassif("Andorre"))
        assertEquals("du Haut-Var/Haut-Verdon", RiskSummary.ofMassif(RiskSummary.displayName("HAUT-VAR/HAUT-VERDON")))
    }
}
