package fr.toolmap.core.terrain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RiskRasterTest {
    /** Zone 1: 3 above 2200 m, 2 below, NW to NE marked; zone 2: no valid bulletin. */
    private val table =
        RiskTable(
            floatArrayOf(Float.NaN, 2200f, Float.NaN),
            ByteArray(3 * RiskTable.PER_ZONE).also { l ->
                for (s in 0 until 8) {
                    l[RiskTable.PER_ZONE + s] = 3
                    l[RiskTable.PER_ZONE + RiskTable.BELOW + s] = 2
                }
            },
            intArrayOf(0, TerrainMask.NW or TerrainMask.N or TerrainMask.NE, 0),
        )
    private val minTan = TerrainLimits.tangent(30)
    private val minWidth = TerrainLimits.rampWidth(30)

    /** One pixel at [elevation] m, in [zone], whose way down points north ([south] > 0) or south. */
    private fun pixel(
        elevation: Float,
        south: Float,
        zone: Int = 1,
        east: Float = 0f,
    ): Int =
        RiskRaster.pixels(
            floatArrayOf(elevation),
            floatArrayOf(east),
            floatArrayOf(south),
            1,
            byteArrayOf(zone.toByte()),
            table,
            RiskStyle.B,
            minTan,
            minWidth,
        )[0]

    private fun argb(
        alpha: Float,
        rgb: Int,
    ) = ((alpha * 255f + 0.5f).toInt() shl 24) or rgb

    @Test
    fun `steep slopes take the colour of the level above or below the altitude`() {
        assertEquals(argb(0.78f, 0xFF8800), pixel(2500f, 0.8f))
        assertEquals(argb(0.78f, 0xFFCE40), pixel(1800f, 0.8f))
    }

    @Test
    fun `slopes the bulletin does not mark are pale`() {
        assertEquals(argb(0.30f, 0xFF8800), pixel(2500f, -0.8f))
    }

    @Test
    fun `a massif without a valid bulletin is plain grey`() {
        assertEquals(argb(0.42f, 0x6B737A), pixel(2500f, 0.8f, zone = 2))
        assertEquals(argb(0.42f, 0x6B737A), pixel(2500f, -0.8f, zone = 2))
    }

    @Test
    fun `gentle slopes flat ground and the outside of the massifs stay empty`() {
        assertEquals(0, pixel(2500f, 0.4f))
        assertEquals(0, pixel(2500f, 0f))
        assertEquals(0, pixel(2500f, 0.8f, zone = 0))
    }

    @Test
    fun `the minimum slope fades over one degree`() {
        val half = pixel(2500f, minTan)
        assertEquals(argb(0.5f * 0.78f, 0xFF8800), half)
    }

    @Test
    fun `a table with a level out of the scale is refused`() {
        assertFailsWith<IllegalArgumentException> { RiskTable(floatArrayOf(0f), ByteArray(16) { 6 }, intArrayOf(0)) }
        assertFailsWith<IllegalArgumentException> { RiskTable(floatArrayOf(0f), ByteArray(15), intArrayOf(0)) }
    }
}
