package fr.toolmap.core.terrain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.sinh
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HornTest {
    private val size = 4

    /** A plane over a 3 × 3 block of tiles: [at] gives the elevation of global pixel (x, y), the centre tile at (4, 4). */
    private fun tile(
        tx: Int,
        ty: Int,
        at: (Int, Int) -> Float,
    ) = FloatArray(size * size) { k -> at(tx * size + k % size, ty * size + k / size) }

    private fun padded(
        at: (Int, Int) -> Float,
        missing: Set<Int> = emptySet(),
    ): FloatArray {
        val offsets = listOf(-1 to -1, 0 to -1, 1 to -1, -1 to 0, 1 to 0, -1 to 1, 0 to 1, 1 to 1)
        val neighbours = offsets.mapIndexed { k, (dx, dy) -> if (k in missing) null else tile(1 + dx, 1 + dy, at) }
        return Horn.pad(tile(1, 1, at), size, neighbours)
    }

    private fun gradient(
        padded: FloatArray,
        spans: FloatArray,
    ): Pair<FloatArray, FloatArray> {
        val east = FloatArray(size * size)
        val south = FloatArray(size * size)
        Horn.gradient(padded, size, spans, east, south)
        return east to south
    }

    @Test
    fun `the pixel size of each row follows the latitude of its centre`() {
        val spans = Horn.rowSpans(13, 2915, 256)
        for (r in listOf(0, 128, 255)) {
            val n = PI * (1 - 2 * (2915 + (r + 0.5) / 256) / 8192.0)
            val metres = Horn.EQUATOR_METRES * cos(atan(sinh(n))) / 8192
            assertEquals(8 * metres, spans[r].toDouble(), 8 * metres * 1e-6)
        }
        // About 13.3 m per pixel at the latitude of Chamonix (spec § 3.1).
        assertTrue(spans[128] / 8 in 13.0f..13.6f)
        // A 512 px tile has half as large pixels.
        assertEquals(spans[0] / 2, Horn.rowSpans(13, 2915, 512)[0], 1e-3f)
    }

    @Test
    fun `a plane rising eastwards has a constant eastward gradient`() {
        // 10 m more per pixel eastwards, pixels of 20 m: a gradient of 0.5 (26.57°).
        val spans = FloatArray(size) { 8 * 20f }
        val (east, south) = gradient(padded({ x, _ -> x * 10f }), spans)
        for (k in east.indices) {
            assertEquals(0.5f, east[k])
            assertEquals(0f, south[k])
        }
    }

    @Test
    fun `a plane rising southwards has a positive southward gradient`() {
        val spans = FloatArray(size) { 8 * 10f }
        val (east, south) = gradient(padded({ _, y -> 1000f + y * 10f }), spans)
        for (k in east.indices) {
            assertEquals(0f, east[k])
            assertEquals(1f, south[k])
        }
    }

    @Test
    fun `a missing neighbour repeats the edge of the tile, the gradient is found on one side only`() {
        val spans = FloatArray(size) { 8 * 20f }
        // West (3) and east (4) tiles missing: the border columns repeat the tile's own edge.
        val (east, _) = gradient(padded({ x, _ -> x * 10f }, missing = setOf(0, 3, 5, 2, 4, 7)), spans)
        assertEquals(listOf(0.25f, 0.5f, 0.5f, 0.25f), east.take(size))
    }

    @Test
    fun `the border of the padded tile comes from its neighbours`() {
        val out = padded({ x, y -> (y * 100 + x).toFloat() })
        val side = size + 2
        // Pixel (3, 3) of the padded tile is global (3, 3) (centre starts at global 4), corners at (3, 3) and (8, 8).
        assertEquals(303f, out[0])
        assertEquals(308f, out[side - 1])
        assertEquals(803f, out[(side - 1) * side])
        assertEquals(808f, out[side * side - 1])
        assertEquals(404f, out[side + 1])
        // Missing corner: the centre's corner pixel.
        assertEquals(404f, padded({ x, y -> (y * 100 + x).toFloat() }, missing = setOf(0))[0])
        assertTrue(abs(out[side * 3 + side - 1] - 608f) == 0f)
    }
}
