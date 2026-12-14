package fr.toolmap.core.zone

import fr.toolmap.core.terrain.TerrainMask
import java.util.Arrays
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.tan

/**
 * A contour a layer is drawn in or out of (P41.2, spec § 6.3): a country, a massif or a Croquis zone, as [rings] of
 * points in millionths of a degree (longitude, latitude, longitude… without a closing point), read by the even-odd rule
 * (outer rings and holes alike). Its pieces in each zoom-[CELL_ZOOM] cell (≈ 100 km) are cut once, at first use, and
 * kept.
 */
class ZoneShape(
    val rings: List<IntArray>,
) {
    /** The rings in Web Mercator world coordinates (x and y from 0 to 1, y down), the plane tiles are cut in. */
    internal val world: List<DoubleArray> =
        rings.filter { it.size >= MIN_RING }.map { ring ->
            DoubleArray(ring.size) { i ->
                if (i % 2 == 0) worldX(ring[i] / MICRO) else worldY(ring[i] / MICRO)
            }
        }

    internal val west: Double = world.minOfOrNull { r -> (r.indices step 2).minOf { r[it] } } ?: 1.0
    internal val east: Double = world.maxOfOrNull { r -> (r.indices step 2).maxOf { r[it] } } ?: 0.0
    internal val top: Double = world.minOfOrNull { r -> (1 until r.size step 2).minOf { r[it] } } ?: 1.0
    internal val bottom: Double = world.maxOfOrNull { r -> (1 until r.size step 2).maxOf { r[it] } } ?: 0.0

    private val cells = ConcurrentHashMap<Long, List<DoubleArray>>()

    /** The pieces of the shape in the zoom-[CELL_ZOOM] cell ([cx], [cy]), in world coordinates. */
    internal fun cell(
        cx: Int,
        cy: Int,
    ): List<DoubleArray> {
        val key = cx.toLong() shl Int.SIZE_BITS or (cy.toLong() and LOW_BITS)
        cells[key]?.let { return it }
        // A shape seen across a whole country fills a few hundred cells: start again past a bound.
        if (cells.size > MAX_CELLS) cells.clear()
        val side = 1.0 / (1 shl CELL_ZOOM)
        val pieces = Clip.box(world, cx * side, cy * side, (cx + 1) * side, (cy + 1) * side)
        cells[key] = pieces
        return pieces
    }

    companion object {
        /** The zoom of the cells the shape is cut into once (≈ 100 km): spec § 6.3. */
        const val CELL_ZOOM = 8

        private const val MICRO = 1_000_000.0
        private const val MIN_RING = 6
        private const val MAX_CELLS = 4096
        private const val LOW_BITS = 0xFFFFFFFFL
        private const val MAX_LATITUDE = 85.05112878
        private const val FULL_TURN = 360.0
        private const val HALF = 0.5

        internal fun worldX(lon: Double): Double = lon / FULL_TURN + HALF

        internal fun worldY(lat: Double): Double {
            val phi = Math.toRadians(lat.coerceIn(-MAX_LATITUDE, MAX_LATITUDE))
            return (1 - ln(tan(PI / 4 + phi / 2)) / PI) / 2
        }
    }
}

/**
 * The layer's zone (P41.2, spec § 6.3): the union of [shapes], the layer drawn [inside] it or outside. A tile no edge
 * crosses is in or out whole (one point test): [coverage]; only the tiles a contour crosses are filled pixel by pixel
 * ([alphas]): even-odd rule, four sub-rows per pixel row, exact horizontal coverage, so the edge is smoothed over one
 * pixel.
 */
class ZoneArea(
    val shapes: List<ZoneShape>,
    val inside: Boolean,
) {
    /** Whether the layer shows none, all or part of the Web Mercator tile ([z], [x], [y]). */
    fun coverage(
        z: Int,
        x: Int,
        y: Int,
    ): TerrainMask.Coverage {
        var union = TerrainMask.Coverage.NONE
        for (shape in shapes) {
            when (classify(pieces(shape, z, x, y))) {
                TerrainMask.Coverage.ALL -> {
                    union = TerrainMask.Coverage.ALL
                    break
                }

                TerrainMask.Coverage.PART -> {
                    union = TerrainMask.Coverage.PART
                }

                TerrainMask.Coverage.NONE -> {
                    Unit
                }
            }
        }
        return if (inside) union else flip(union)
    }

    /** The opacity of each pixel of the tile ([z], [x], [y]) of [size] × [size] pixels: 255 shown, 0 cleared. */
    fun alphas(
        z: Int,
        x: Int,
        y: Int,
        size: Int,
    ): ByteArray {
        val union = FloatArray(size * size)
        val sets = shapes.map { pieces(it, z, x, y) }.filter { it.isNotEmpty() }
        if (sets.isNotEmpty()) fill(sets, size, union)
        return ByteArray(size * size) { i ->
            val shown = if (inside) union[i] else 1f - union[i]
            (shown.coerceIn(0f, 1f) * BYTE).roundToInt().toByte()
        }
    }

    /** The pieces of [shape] in the tile, in tile coordinates (0 to 1 across the tile); empty when it misses it. */
    private fun pieces(
        shape: ZoneShape,
        z: Int,
        x: Int,
        y: Int,
    ): List<DoubleArray> {
        val tiles = (1L shl z).toDouble()
        val west = x / tiles
        val north = y / tiles
        val side = 1 / tiles
        if (shape.east < west || shape.west > west + side || shape.bottom < north || shape.top > north + side) {
            return emptyList()
        }
        val source =
            if (z >= ZoneShape.CELL_ZOOM) {
                val shift = z - ZoneShape.CELL_ZOOM
                shape.cell(x shr shift, y shr shift)
            } else {
                shape.world
            }
        if (source.isEmpty()) return emptyList()
        val local =
            source.map { ring ->
                DoubleArray(ring.size) { i -> snap(if (i % 2 == 0) ring[i] * tiles - x else ring[i] * tiles - y) }
            }
        return Clip.box(local, 0.0, 0.0, 1.0, 1.0)
    }

    /** One shape alone: no piece → out; a piece whose edge crosses the inside of the tile → part; else the centre. */
    private fun classify(pieces: List<DoubleArray>): TerrainMask.Coverage {
        if (pieces.isEmpty()) return TerrainMask.Coverage.NONE
        for (ring in pieces) {
            val n = ring.size / 2
            var j = n - 1
            for (i in 0 until n) {
                if (!alongBorder(ring[2 * j], ring[2 * j + 1], ring[2 * i], ring[2 * i + 1])) {
                    return TerrainMask.Coverage.PART
                }
                j = i
            }
        }
        return if (contains(pieces, HALF, HALF)) TerrainMask.Coverage.ALL else TerrainMask.Coverage.NONE
    }

    /** True when the edge lies on one side of the tile: it does not cross its inside. */
    private fun alongBorder(
        u1: Double,
        v1: Double,
        u2: Double,
        v2: Double,
    ): Boolean =
        (u1 == 0.0 && u2 == 0.0) || (u1 == 1.0 && u2 == 1.0) || (v1 == 0.0 && v2 == 0.0) || (v1 == 1.0 && v2 == 1.0)

    private fun contains(
        pieces: List<DoubleArray>,
        u: Double,
        v: Double,
    ): Boolean {
        var inside = false
        for (ring in pieces) {
            val n = ring.size / 2
            var j = n - 1
            for (i in 0 until n) {
                val ui = ring[2 * i]
                val vi = ring[2 * i + 1]
                val uj = ring[2 * j]
                val vj = ring[2 * j + 1]
                if ((vi > v) != (vj > v) && u < ui + (v - vi) * (uj - ui) / (vj - vi)) inside = !inside
                j = i
            }
        }
        return inside
    }

    /**
     * The cover of the union of the shapes' [sets] of pieces, written in [union], four sub-rows per pixel row: in each
     * sub-row, the spans of each shape (even-odd), joined where they meet or overlap, so two zones side by side leave
     * no seam along their common border.
     */
    private fun fill(
        sets: List<List<DoubleArray>>,
        size: Int,
        union: FloatArray,
    ) {
        val points = sets.sumOf { set -> set.sumOf { it.size / 2 } } + 1
        val crossings = DoubleArray(points)
        val starts = DoubleArray(points)
        val ends = DoubleArray(points)
        val row = FloatArray(size + 1)
        val width = size.toDouble()
        for (j in 0 until size) {
            Arrays.fill(row, 0f)
            for (k in 0 until SUB_ROWS) {
                val v = (j + (k + HALF) / SUB_ROWS) / size
                var spans = 0
                for (set in sets) {
                    val count = crossings(set, v, size, crossings)
                    Arrays.sort(crossings, 0, count)
                    var c = 0
                    while (c + 1 < count) {
                        starts[spans] = crossings[c].coerceIn(0.0, width)
                        ends[spans] = crossings[c + 1].coerceIn(0.0, width)
                        spans++
                        c += 2
                    }
                }
                if (sets.size == 1) {
                    // One shape: its spans are already in order and apart.
                    for (n in 0 until spans) span(row, starts[n], ends[n])
                } else {
                    joined(row, starts, ends, spans)
                }
            }
            row.copyInto(union, j * size, 0, size)
        }
    }

    /** The longitudes where the edges of [pieces] cross the sub-row [v], in pixels, written in [out]; their count. */
    private fun crossings(
        pieces: List<DoubleArray>,
        v: Double,
        size: Int,
        out: DoubleArray,
    ): Int {
        var count = 0
        for (ring in pieces) {
            val n = ring.size / 2
            var b = n - 1
            for (a in 0 until n) {
                val va = ring[2 * a + 1]
                val vb = ring[2 * b + 1]
                if ((va > v) != (vb > v)) {
                    val ua = ring[2 * a]
                    out[count++] = (ua + (v - va) * (ring[2 * b] - ua) / (vb - va)) * size
                }
                b = a
            }
        }
        return count
    }

    /** Adds the union of the [count] spans [starts]..[ends] of several shapes: each stretch counted once. */
    private fun joined(
        row: FloatArray,
        starts: DoubleArray,
        ends: DoubleArray,
        count: Int,
    ) {
        if (count == 0) return
        val order = (0 until count).sortedBy { starts[it] }
        var from = starts[order[0]]
        var to = ends[order[0]]
        for (n in 1 until count) {
            val i = order[n]
            if (starts[i] <= to) {
                if (ends[i] > to) to = ends[i]
            } else {
                span(row, from, to)
                from = starts[i]
                to = ends[i]
            }
        }
        span(row, from, to)
    }

    /** Adds the span [a]..[b] (pixels) of one sub-row: whole pixels a quarter each, the two ends their share of it. */
    private fun span(
        row: FloatArray,
        a: Double,
        b: Double,
    ) {
        if (b <= a) return
        val first = floor(a).toInt()
        val last = floor(b).toInt()
        if (first == last) {
            row[first] += ((b - a) * WEIGHT).toFloat()
            return
        }
        row[first] += ((first + 1 - a) * WEIGHT).toFloat()
        for (i in first + 1 until last) row[i] += WEIGHT.toFloat()
        // The last pixel exists only when the span ends inside the tile; row has one cell more for b == size.
        row[last] += ((b - last) * WEIGHT).toFloat()
    }

    /** A side of a cell is a side of its tiles: rounding must not make it cross them. */
    private fun snap(t: Double): Double =
        when {
            kotlin.math.abs(t) < SNAP -> 0.0
            kotlin.math.abs(t - 1) < SNAP -> 1.0
            else -> t
        }

    private fun flip(coverage: TerrainMask.Coverage): TerrainMask.Coverage =
        when (coverage) {
            TerrainMask.Coverage.NONE -> TerrainMask.Coverage.ALL
            TerrainMask.Coverage.ALL -> TerrainMask.Coverage.NONE
            TerrainMask.Coverage.PART -> TerrainMask.Coverage.PART
        }

    private companion object {
        const val SUB_ROWS = 4
        const val WEIGHT = 1.0 / SUB_ROWS
        const val HALF = 0.5
        const val BYTE = 255f
        const val SNAP = 1e-9
    }
}

/** Sutherland–Hodgman: rings cut to an axis-aligned box, the points on its sides set exactly on them. */
internal object Clip {
    fun box(
        rings: List<DoubleArray>,
        left: Double,
        top: Double,
        right: Double,
        bottom: Double,
    ): List<DoubleArray> =
        rings.mapNotNull { ring ->
            var r = ring
            r = side(r, AXIS_X, left, keepAbove = true)
            r = side(r, AXIS_X, right, keepAbove = false)
            r = side(r, AXIS_Y, top, keepAbove = true)
            r = side(r, AXIS_Y, bottom, keepAbove = false)
            r.takeIf { it.size >= MIN_RING }
        }

    private fun side(
        ring: DoubleArray,
        axis: Int,
        bound: Double,
        keepAbove: Boolean,
    ): DoubleArray {
        val n = ring.size / 2
        if (n == 0) return ring
        val out = DoubleArray(ring.size * 2)
        var count = 0
        val other = 1 - axis

        fun keeps(i: Int) = if (keepAbove) ring[2 * i + axis] >= bound else ring[2 * i + axis] <= bound

        fun cross(
            from: Int,
            to: Int,
        ) {
            val a = ring[2 * from + axis]
            val t = (bound - a) / (ring[2 * to + axis] - a)
            val o = ring[2 * from + other] + t * (ring[2 * to + other] - ring[2 * from + other])
            out[2 * count + axis] = bound
            out[2 * count + other] = o
            count++
        }
        var prev = n - 1
        for (i in 0 until n) {
            val inNow = keeps(i)
            val inBefore = keeps(prev)
            if (inNow) {
                if (!inBefore) cross(prev, i)
                out[2 * count] = ring[2 * i]
                out[2 * count + 1] = ring[2 * i + 1]
                count++
            } else if (inBefore) {
                cross(prev, i)
            }
            prev = i
        }
        return out.copyOf(2 * count)
    }

    private const val AXIS_X = 0
    private const val AXIS_Y = 1
    private const val MIN_RING = 6
}
