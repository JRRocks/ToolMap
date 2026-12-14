package fr.toolmap.core.avalanche

import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.terrain.RiskTable
import fr.toolmap.core.terrain.TerrainMask
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RiskLevelsTest {
    private fun bulletin(
        risk: Risk,
        aspects: Int = 0,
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
        snow = null,
    )

    private fun risk(
        level1: Int?,
        level2: Int?,
        altitude: Int? = null,
        zone1: String = "",
        zone2: String = "",
        change1: Int? = null,
        change2: Int? = null,
    ) = Risk(level1, change1, zone1, level2, change2, zone2, altitude, null, "", null, null)

    private fun all(level: Int) = IntArray(8) { level }

    @Test
    fun `the highest level of the day, above or below, with its change`() {
        assertEquals(3, RiskLevels.highest(bulletin(risk(2, 3, 2200, "<2200", ">2200"))))
        assertEquals(4, RiskLevels.highest(bulletin(risk(2, null, change1 = 4))))
        assertEquals(0, RiskLevels.highest(bulletin(risk(null, null))))
    }

    @Test
    fun `an altitude split gives one level above and one below`() {
        val split = RiskLevels.of(bulletin(risk(3, 2, 2200)))
        assertEquals(2200, split.altitude)
        assertContentEquals(all(3), split.above)
        assertContentEquals(all(2), split.below)
        // The zones of the XML may name the lower one first.
        val named = RiskLevels.of(bulletin(risk(2, 3, 2200, "<2200", ">2200")))
        assertContentEquals(all(3), named.above)
        assertContentEquals(all(2), named.below)
    }

    @Test
    fun `the map takes the highest level of the day`() {
        val split = RiskLevels.of(bulletin(risk(2, 2, 2000, change1 = 3)))
        assertContentEquals(all(3), split.above)
        assertContentEquals(all(2), split.below)
    }

    @Test
    fun `an aspect split gives each half its level and the sides the higher one`() {
        // N 4 / S 2: NW, N, NE 4; SE, S, SW 2; E and W 4 (out of caution).
        val split = RiskLevels.of(bulletin(risk(4, 2, zone1 = "N", zone2 = "S")))
        assertContentEquals(intArrayOf(4, 4, 4, 2, 2, 2, 4, 4), split.above)
        assertContentEquals(split.above, split.below)
        // E 1 / O 3: NE, E, SE 1; SW, W, NW 3; N and S 3.
        val east = RiskLevels.of(bulletin(risk(1, 3, zone1 = "E", zone2 = "O")))
        assertContentEquals(intArrayOf(3, 1, 1, 1, 3, 3, 3, 3), east.above)
    }

    @Test
    fun `two levels without a known split take the higher one and say so`() {
        val problems = mutableListOf<Problem>()
        val before = Problems.sink
        Problems.sink = Problems.Sink { problems += it }
        try {
            val split = RiskLevels.of(bulletin(risk(2, 4, zone1 = "?", zone2 = "")))
            assertContentEquals(all(4), split.above)
            assertEquals(listOf("avalanche.risk.loc"), problems.map { it.where })
            assertTrue(problems.all { it.expected })
        } finally {
            Problems.sink = before
        }
    }

    @Test
    fun `a single level or none`() {
        assertContentEquals(all(3), RiskLevels.of(bulletin(risk(3, null))).above)
        assertContentEquals(all(0), RiskLevels.of(bulletin(risk(null, null))).below)
        assertContentEquals(all(0), RiskLevels.of(bulletin(risk(7, null))).above)
    }

    @Test
    fun `the table of a tile holds every zone and no bulletin as 0`() {
        val marked = TerrainMask.NW or TerrainMask.N
        val table = RiskLevels.table(listOf(bulletin(risk(3, 2, 2200), marked), null, bulletin(risk(1, null))))
        assertEquals(4, table.zones)
        assertTrue(table.altitudes[0].isNaN())
        assertEquals(2200f, table.altitudes[1])
        assertEquals(3, table.levels[RiskTable.PER_ZONE + 2].toInt())
        assertEquals(2, table.levels[RiskTable.PER_ZONE + RiskTable.BELOW + 2].toInt())
        assertEquals(marked, table.exposed[1])
        assertTrue((0 until RiskTable.PER_ZONE).all { table.levels[2 * RiskTable.PER_ZONE + it].toInt() == 0 })
        // No aspect marked: every slope strong.
        assertEquals(TerrainMask.ALL_ASPECTS, table.exposed[3])
    }
}
