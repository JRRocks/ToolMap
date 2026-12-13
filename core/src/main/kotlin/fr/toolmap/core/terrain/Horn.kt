package fr.toolmap.core.terrain

import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.sinh

/**
 * Horn's gradient of the elevations (`docs/specs/slope-zone-maps.md` § 3.2): for each pixel of a DEM tile, from its
 * eight neighbours (a b c / d · f / g h i, rows going south), the elevation change per metre eastwards and southwards.
 */
object Horn {
    /** Ground length of a 256-pixel tile's pixel at the equator and zoom 0, metres (Web Mercator). */
    private const val EQUATOR_PIXEL_256 = 156_543.03392804097
    private const val TILE_256 = 256.0

    /** Index of each neighbour in the array given to [window]: rows from the north, west to east, centre left out. */
    const val NW = 0
    const val N = 1
    const val NE = 2
    const val W = 3
    const val E = 4
    const val SW = 5
    const val S = 6
    const val SE = 7

    /**
     * The ground length of a pixel on each of the [size] rows of tile ([z], …, [y]), metres: Web Mercator pixels are
     * square on the ground, 156 543.03 × cos(φ) / 2^z for a 256-pixel tile, φ the latitude of the row's centre. Computed
     * here, in Kotlin, and handed to the native engine as it is (no cosine there).
     */
    fun rowSizes(
        z: Int,
        y: Int,
        size: Int,
    ): DoubleArray {
        val world = size.toDouble() * (1L shl z)
        val atZoom = EQUATOR_PIXEL_256 * (TILE_256 / size) / (1L shl z)
        return DoubleArray(size) { j ->
            val lat = atan(sinh(PI * (1.0 - 2.0 * (y.toDouble() * size + j + 0.5) / world)))
            atZoom * cos(lat)
        }
    }

    /**
     * The ([size] + 2)² window of the elevations of [center] (a [size] × [size] DEM tile) with a one-pixel apron taken
     * from its eight [neighbours] (indices [NW] … [SE]). A missing neighbour (offline and not stored) is replaced by
     * the edge of the centre tile repeated (a one-sided difference there: continuous, the slope a little gentler on
     * one DEM pixel); a missing corner by the apron next to it.
     */
    fun window(
        center: FloatArray,
        size: Int,
        neighbours: Array<FloatArray?>,
    ): FloatArray {
        require(center.size == size * size) { "a DEM tile of another size" }
        require(neighbours.size == NEIGHBOURS) { "eight neighbours, some of them null" }
        val side = size + 2
        val last = size - 1
        val out = FloatArray(side * side)
        for (j in 0 until size) System.arraycopy(center, j * size, out, (j + 1) * side + 1, size)
        val north = neighbours[N]
        val south = neighbours[S]
        val west = neighbours[W]
        val east = neighbours[E]
        for (i in 0 until size) {
            out[1 + i] = north?.get(last * size + i) ?: center[i]
            out[(side - 1) * side + 1 + i] = south?.get(i) ?: center[last * size + i]
        }
        for (j in 0 until size) {
            out[(j + 1) * side] = west?.get(j * size + last) ?: center[j * size]
            out[(j + 1) * side + side - 1] = east?.get(j * size) ?: center[j * size + last]
        }
        out[0] = neighbours[NW]?.get(last * size + last) ?: out[1]
        out[side - 1] = neighbours[NE]?.get(last * size) ?: out[side - 2]
        out[(side - 1) * side] = neighbours[SW]?.get(last) ?: out[(side - 1) * side + 1]
        out[side * side - 1] = neighbours[SE]?.get(0) ?: out[side * side - 2]
        return out
    }

    /**
     * The gradient of each pixel of a [size] × [size] tile from its ([size] + 2)² [window] ([Horn.window]):
     * dz/d east into [east], dz/d south into [south], metres per metre. [rowSizes] are the ground lengths of the pixels
     * of each row ([Horn.rowSizes]). Float operations in this exact order: the native engine matches them bit for bit.
     */
    fun gradient(
        window: FloatArray,
        size: Int,
        rowSizes: DoubleArray,
        east: FloatArray,
        south: FloatArray,
    ) {
        val side = size + 2
        require(window.size == side * side) { "a window without its apron" }
        require(rowSizes.size == size && east.size == size * size && south.size == size * size) { "sizes differ" }
        for (j in 0 until size) {
            val eightRes = (EIGHT * rowSizes[j]).toFloat()
            val up = j * side
            val mid = (j + 1) * side
            val down = (j + 2) * side
            for (i in 0 until size) {
                val a = window[up + i]
                val b = window[up + i + 1]
                val c = window[up + i + 2]
                val d = window[mid + i]
                val f = window[mid + i + 2]
                val g = window[down + i]
                val h = window[down + i + 1]
                val k = window[down + i + 2]
                east[j * size + i] = ((c + 2f * f + k) - (a + 2f * d + g)) / eightRes
                south[j * size + i] = ((g + 2f * h + k) - (a + 2f * b + c)) / eightRes
            }
        }
    }

    private const val NEIGHBOURS = 8
    private const val EIGHT = 8.0
}
