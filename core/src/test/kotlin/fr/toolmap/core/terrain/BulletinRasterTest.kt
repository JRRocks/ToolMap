package fr.toolmap.core.terrain

import fr.toolmap.core.avalanche.AvalancheBulletin
import fr.toolmap.core.avalanche.Risk
import fr.toolmap.core.avalanche.SnowCover
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class BulletinRasterTest {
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

    /** 3 above 2200 m, 2 below. */
    private val split = Risk(3, null, "", 2, null, "", 2200, 3, "", null, null)
    private val nwToE = TerrainMask.NW or TerrainMask.N or TerrainMask.NE or TerrainMask.E

    /** One pixel a side: a slope facing north (south > 0), south (south < 0), east (east < 0) or flat. */
    private val faces = mapOf("N" to (0f to 0.5f), "S" to (0f to -0.5f), "E" to (-0.5f to 0f), "flat" to (0f to 0f))

    private fun alpha(
        face: String,
        elevation: Float,
        zone: Int,
        table: BulletinTable,
        mask: TerrainMask,
    ): Int {
        val (east, south) = faces.getValue(face)
        val zones = byteArrayOf(zone.toByte())
        val out =
            BulletinRaster.alphas(
                floatArrayOf(elevation),
                floatArrayOf(east),
                floatArrayOf(south),
                1,
                zones,
                table,
                mask,
            )
        return out[0].toInt() and 0xFF
    }

    @Test
    fun `the snow line follows the aspect of the slope`() {
        val table = BulletinTable.of(listOf(bulletin(split, snow = SnowCover(1400, 1800, emptyList()))))
        val snow = TerrainMask(null, null, snow = true)
        assertEquals(255, alpha("N", 1600f, 1, table, snow))
        assertEquals(0, alpha("S", 1600f, 1, table, snow))
        // East and west: half-way (1600 m); flat ground: the higher line.
        assertEquals(255, alpha("E", 1650f, 1, table, snow))
        assertEquals(0, alpha("E", 1550f, 1, table, snow))
        assertEquals(0, alpha("flat", 1700f, 1, table, snow))
        assertEquals(255, alpha("flat", 1900f, 1, table, snow))
    }

    @Test
    fun `one snow line given serves every slope`() {
        val table = BulletinTable.of(listOf(bulletin(split, snow = SnowCover(null, 1800, emptyList()))))
        val snow = TerrainMask(null, null, snow = true)
        assertEquals(0, alpha("N", 1600f, 1, table, snow))
        assertEquals(255, alpha("N", 1900f, 1, table, snow))
    }

    @Test
    fun `without a bulletin the lower bound of the layer stands in for the snow line`() {
        val table = BulletinTable.of(listOf(null))
        val mask = TerrainMask(1500, null, snow = true)
        assertEquals(0, alpha("N", 1400f, 1, table, mask))
        assertEquals(255, alpha("N", 1600f, 1, table, mask))
        assertEquals(0, alpha("N", 1400f, 0, table, mask))
        // Neither a bulletin nor a lower bound: nothing hidden.
        assertEquals(255, alpha("N", 100f, 0, table, TerrainMask(null, null, snow = true)))
    }

    @Test
    fun `the opacities of « Selon le bulletin »`() {
        val table = BulletinTable.of(listOf(bulletin(split, aspects = nwToE)))
        val bop = TerrainMask(null, null, bop = BulletinOpacity(75, 55, 30))
        // Marked aspect in the band of the strongest level (above 2200 m), in the other band, an unmarked aspect.
        assertEquals(191, alpha("N", 2500f, 1, table, bop))
        assertEquals(140, alpha("N", 2000f, 1, table, bop))
        assertEquals(77, alpha("S", 2500f, 1, table, bop))
        // Flat ground and the pixels outside every massif: elsewhere.
        assertEquals(77, alpha("flat", 2500f, 1, table, bop))
        assertEquals(77, alpha("N", 2500f, 0, table, bop))
    }

    @Test
    fun `no aspect marked marks them all, one level marks both bands`() {
        val one = Risk(2, null, "", null, null, "", null, 2, "", null, null)
        val table = BulletinTable.of(listOf(bulletin(one)))
        val bop = TerrainMask(null, null, bop = BulletinOpacity(75, 55, 30))
        assertEquals(191, alpha("S", 1000f, 1, table, bop))
        assertEquals(191, alpha("N", 3000f, 1, table, bop))
    }

    @Test
    fun `the snow line and the opacities multiply`() {
        val table = BulletinTable.of(listOf(bulletin(split, nwToE, SnowCover(1400, 1800, emptyList()))))
        val both = TerrainMask(null, null, snow = true, bop = BulletinOpacity(75, 55, 30))
        assertEquals(140, alpha("N", 2000f, 1, table, both))
        assertEquals(0, alpha("S", 1600f, 1, table, both))
    }

    @Test
    fun `the table of a tile`() {
        val table = BulletinTable.of(listOf(null, bulletin(split, nwToE, SnowCover(1400, null, emptyList()))))
        assertEquals(3, table.zones)
        assertContentEquals(byteArrayOf(0, 0, BulletinTable.ABOVE.toByte()), table.strongest)
        assertContentEquals(intArrayOf(0, 0, nwToE), table.exposed)
        assertEquals(1400f, table.north[2])
        assertEquals(true, table.south[2].isNaN())
        assertEquals(2200f, table.altitudes[2])
    }
}
