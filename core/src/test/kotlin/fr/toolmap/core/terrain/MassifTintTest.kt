package fr.toolmap.core.terrain

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class MassifTintTest {
    @Test
    fun `each zone gets the colour of its level at 25 percent, the limits a line of two pixels`() {
        // 4 x 4: zone 1 on the left half, zone 2 on the right, nothing on the last row.
        val zones =
            byteArrayOf(
                1,
                1,
                2,
                2,
                1,
                1,
                2,
                2,
                1,
                1,
                2,
                2,
                0,
                0,
                0,
                0,
            )
        val pixels = MassifTint.pixels(zones, 4, intArrayOf(0, 3, 0))
        val orange = (64 shl 24) or 0xFF8800
        val grey = (64 shl 24) or RiskStyle.NO_BULLETIN_COLOR
        val o = MassifTint.OUTLINE
        assertContentEquals(
            intArrayOf(
                orange,
                o,
                o,
                grey,
                orange,
                o,
                o,
                grey,
                o,
                o,
                o,
                o,
                o,
                o,
                o,
                o,
            ),
            pixels,
        )
    }

    @Test
    fun `the highest level of a zone is taken over its altitudes and aspects`() {
        val levels = ByteArray(2 * RiskTable.PER_ZONE)
        levels[RiskTable.PER_ZONE + 3] = 2
        levels[RiskTable.PER_ZONE + 12] = 4
        val table = RiskTable(floatArrayOf(Float.NaN, 2200f), levels, intArrayOf(0, 0))
        assertContentEquals(intArrayOf(0, 4), MassifTint.highest(table))
        assertEquals(0, MassifTint.pixels(ByteArray(4), 2, intArrayOf(0)).sum())
    }
}
