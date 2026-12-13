package fr.toolmap.core.terrain

import kotlin.math.PI
import kotlin.math.cosh

/**
 * Horn's gradient of a DEM tile (spec P41, § 3.2): for each pixel, from its 8 neighbours (window a b c / d · f / g h i,
 * rows going south), the elevation change per metre eastwards and southwards. Everything the native engine needs that
 * a cosine would give (the pixel sizes) is computed here, in Kotlin, and passed to it as is.
 */
object Horn {
    /** Metres per pixel at the equator of a 256 px tile at zoom 0 (Web Mercator). */
    const val EQUATOR_METRES = 156543.03392804097

    /** Tiles of this size are the ones [EQUATOR_METRES] is given for. */
    private const val REFERENCE_SIZE = 256.0

    /** Horn's weights sum to 8 on each side of the pixel. */
    private const val WEIGHTS = 8.0

    /**
     * 8 × the ground size of a pixel (metres) on each row of the DEM tile ([demZ], x, [demY]), [demSize] px a side:
     * Web Mercator pixels are square, 156 543.03 × cos φ / 2^z m (256 px tiles), φ the latitude of the row's centre.
     * Computed in `Double`, then rounded to `Float`.
     */
    fun rowSpans(
        demZ: Int,
        demY: Int,
        demSize: Int,
    ): FloatArray {
        val tiles = (1L shl demZ).toDouble()
        return FloatArray(demSize) { r ->
            val n = PI * (1.0 - 2.0 * (demY + (r + 0.5) / demSize) / tiles)
            // cos(atan(sinh n)) = 1 / cosh n.
            val metres = EQUATOR_METRES / cosh(n) / tiles * (REFERENCE_SIZE / demSize)
            (WEIGHTS * metres).toFloat()
        }
    }

    /**
     * The DEM tile [center] ([size] × [size], row after row) with a one pixel border taken from its 8 [neighbours]
     * (NW, N, NE, W, E, SW, S, SE; `null` when not available): ([size] + 2)² values. A missing neighbour's border is
     * the centre's own edge row or column repeated (a gradient on one side only, spec § 3.2).
     */
    fun pad(
        center: FloatArray,
        size: Int,
        neighbours: List<FloatArray?>,
    ): FloatArray {
        require(neighbours.size == NEIGHBOURS) { "8 neighbours expected" }
        val side = size + 2
        val last = size - 1
        val out = FloatArray(side * side)
        for (r in 0 until size) center.copyInto(out, (r + 1) * side + 1, r * size, r * size + size)
        val (nw, n, ne, w) = neighbours
        val e = neighbours[NEIGHBOUR_E]
        val sw = neighbours[NEIGHBOUR_SW]
        val s = neighbours[NEIGHBOUR_S]
        val se = neighbours[NEIGHBOUR_SE]
        for (c in 0 until size) {
            out[c + 1] = n?.get(last * size + c) ?: center[c]
            out[(side - 1) * side + c + 1] = s?.get(c) ?: center[last * size + c]
        }
        for (r in 0 until size) {
            out[(r + 1) * side] = w?.get(r * size + last) ?: center[r * size]
            out[(r + 1) * side + side - 1] = e?.get(r * size) ?: center[r * size + last]
        }
        out[0] = nw?.get(last * size + last) ?: center[0]
        out[side - 1] = ne?.get(last * size) ?: center[last]
        out[(side - 1) * side] = sw?.get(last) ?: center[last * size]
        out[side * side - 1] = se?.get(0) ?: center[last * size + last]
        return out
    }

    /**
     * Horn's gradient of every pixel of a [size] × [size] tile from its [padded] elevations ([pad]) and [spans]
     * ([rowSpans]), in `Float`, in this exact order (the native engine follows it bit for bit):
     * `east = ((c + 2f + i) − (a + 2d + g)) / span`, `south = ((g + 2h + i) − (a + 2b + c)) / span`.
     * Fills [east] and [south] (dz/dx eastwards, dz/dy southwards, metres per metre).
     */
    fun gradient(
        padded: FloatArray,
        size: Int,
        spans: FloatArray,
        east: FloatArray,
        south: FloatArray,
    ) {
        val side = size + 2
        require(padded.size == side * side && spans.size == size) { "a padded tile and its spans expected" }
        require(east.size == size * size && south.size == size * size) { "gradient arrays of the tile's size" }
        for (r in 0 until size) {
            val up = r * side
            val mid = up + side
            val down = mid + side
            val span = spans[r]
            for (c in 0 until size) {
                val a = padded[up + c]
                val b = padded[up + c + 1]
                val cc = padded[up + c + 2]
                val d = padded[mid + c]
                val f = padded[mid + c + 2]
                val g = padded[down + c]
                val h = padded[down + c + 1]
                val i = padded[down + c + 2]
                east[r * size + c] = (cc + 2f * f + i - (a + 2f * d + g)) / span
                south[r * size + c] = (g + 2f * h + i - (a + 2f * b + cc)) / span
            }
        }
    }

    private const val NEIGHBOURS = 8
    private const val NEIGHBOUR_E = 4
    private const val NEIGHBOUR_SW = 5
    private const val NEIGHBOUR_S = 6
    private const val NEIGHBOUR_SE = 7
}
