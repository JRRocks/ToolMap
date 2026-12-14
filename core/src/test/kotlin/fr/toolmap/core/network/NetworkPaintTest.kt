package fr.toolmap.core.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NetworkPaintTest {
    private val size = NetworkPaint.SIZE
    private val palette = NetworkPaint.PALETTE

    private fun paint(
        z: Int,
        x: Int,
        y: Int,
        levels: (Long, Long) -> Byte?,
        classes: ((Long, Long) -> Byte)? = null,
    ): IntArray? {
        val at = NetworkPaint.placement(z, x, y)
        val n = at.width * at.height
        val lv =
            ByteArray(n) {
                levels(at.originX + it % at.width, at.originY + it / at.width) ?: NetworkPaint.NO_LEVEL
            }
        val cl =
            classes?.let { f -> ByteArray(n) { f(at.originX + it % at.width, at.originY + it / at.width) } }
                ?: ByteArray(0)
        val out = IntArray(size * size)
        return if (NetworkPaint.paint(lv, cl, at, out = out)) out else null
    }

    @Test
    fun `the thresholds are the gaps to « bon » of the spec`() {
        assertEquals(listOf(60, 50, 40), NetworkPaint.THRESHOLDS.toList())
    }

    @Test
    fun `a tile at zoom 12 reads its own cells, one per pixel`() {
        // The left half of computation tile 2120 is « bon », the right half « faible ».
        val out = paint(12, 2120, 1460, { cx, _ -> if (cx < 2120L * 256 + 128) 70 else 42 })!!
        assertEquals(palette[3], out[10 * size + 0])
        assertEquals(palette[3], out[10 * size + 127])
        assertEquals(palette[1], out[10 * size + 128])
        assertEquals(palette[1], out[10 * size + 255])
    }

    @Test
    fun `a closer zoom interpolates, so that the edge between two classes is smooth`() {
        // At zoom 14 a cell spans 4 pixels: between 70 (« bon ») and 42 (« faible ») the drawing goes through « moyen ».
        val out = paint(14, 4 * 2120, 4 * 1460, { cx, _ -> if (cx < 2120L * 256 + 32) 70 else 42 })!!
        val row = (0 until size).map { out[50 * size + it] }
        val fair = row.indexOfFirst { it == palette[2] }
        assertTrue(fair > 0, "$row")
        assertTrue(row.subList(0, fair).all { it == palette[3] })
        assertTrue(row.last() == palette[1])
    }

    @Test
    fun `no signal is hatched, the hatches join from one tile to the next`() {
        val left = paint(14, 8480, 5840, { _, _ -> 0 })!!
        val right = paint(14, 8481, 5840, { _, _ -> 0 })!!
        assertTrue(left.all { it == palette[0] || it == palette[4] })
        // Along x + y, the hatch at the right edge of the left tile goes on at the left edge of the right tile.
        // (255, j + 1) of the left tile and (0, j) of the right tile are on the same line x + y.
        for (j in 0 until size - 1) {
            assertEquals(left[(j + 1) * size + 255] == palette[4], right[j * size] == palette[4], "row $j")
        }
        assertTrue(left.count { it == palette[4] } in size * size * 3 / 14..size * size * 5 / 14)
    }

    @Test
    fun `a class of the ARCEP map wins over the computation, and nothing stays clear`() {
        val out =
            paint(
                12,
                2120,
                1460,
                { _, _ -> 70 },
                { cx, _ -> if (cx < 2120L * 256 + 128) 1 else NetworkPaint.NO_CLASS },
            )!!
        assertEquals(palette[1], out[0])
        assertEquals(palette[3], out[255])
        assertEquals(null, paint(12, 2120, 1460, { _, _ -> null }))
        val half = paint(12, 2120, 1460, { cx, _ -> if (cx < 2120L * 256 + 128) 70 else null })!!
        assertEquals(0, half[255])
        assertFalse(half[0] == 0)
    }

    @Test
    fun `the window is read with one cell of margin at every zoom drawn`() {
        for (z in NetworkPaint.MIN_ZOOM..NetworkPaint.MAX_ZOOM) {
            val x = 2120 shl (z - 12).coerceAtLeast(0) shr (12 - z).coerceAtLeast(0)
            val y = 1460 shl (z - 12).coerceAtLeast(0) shr (12 - z).coerceAtLeast(0)
            val at = NetworkPaint.placement(z, x, y)
            assertTrue(at.u0 >= 0 && at.v0 >= 0, "zoom $z")
            val last = at.u0.toLong() + at.step.toLong() * (size - 1)
            assertTrue((last shr 16) + 1 < at.width, "zoom $z")
        }
    }
}
