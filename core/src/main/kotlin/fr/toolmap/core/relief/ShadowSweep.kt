package fr.toolmap.core.relief

import fr.toolmap.core.compute.Compute
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * The shadow of the relief on one elevation tile (P41.4.3): [depth] in metres under the ray that grazes the last
 * obstacle (> 0: shadow; NaN: unknown), and [cosIncidence], the cosine of the angle between the sun and the
 * perpendicular to the ground (NaN: unknown), for each of the [size] × [size] pixels, row after row.
 */
class ShadowField(
    val size: Int,
    val depth: FloatArray,
    val cosIncidence: FloatArray,
) {
    /** Whether an elevation was missing somewhere on the tile or towards the sun. */
    val anyUnknown: Boolean get() = depth.any { it.isNaN() } || cosIncidence.any { it.isNaN() }
}

/**
 * The shadow of the relief by one sweep in the direction of the sun (`docs/specs/relief-soleil-vue.md` § 6.1), and
 * its colours (§ 6.2: shadow and slopes in the sun, question 2 b). The per-cell loops ([sweepReference],
 * [shadeReference]) have their twin in the native engine (ADR-119, § 8): no trigonometry in them, `+ − × /`, `floor`,
 * comparisons and `sqrt` in `Double`, in the same order; the sines and cosines are computed once here and passed.
 */
object ShadowSweep {
    /** A shadow beyond this distance is not looked for. */
    const val MAX_REACH_M = 30_000.0

    /** Margin over the highest coarse elevation around: the coarse tiles round the summits down. */
    const val TOP_MARGIN_M = 150.0

    /** Ceiling of the sweep before any obstacle: finite, so the interpolation of the depths stays a number. */
    const val NO_CEILING = -1.0e9

    const val SHADOW_COLOUR = 0x23395B
    const val SUN_COLOUR = 0xF5B041
    const val SHADOW_OPACITY = 0.46
    const val SHADOW_FULL_DEPTH_M = 6.0
    const val SUN_OPACITY = 0.34
    const val SUN_COS_LOW = 0.30
    const val SUN_COS_SPAN = 0.60

    /**
     * The shadow field of the elevation tile ([z], [x], [y]) (z ≤ 13), the sun at [azimuthDeg] and an apparent
     * [elevationDeg] above 0. Elevations are read at the tile's zoom near it, coarser farther away
     * ([DistanceBands.SHADOW], counted from the tile). `null` when the tile itself has no elevations.
     */
    fun tile(
        relief: ReliefGrid,
        z: Int,
        x: Int,
        y: Int,
        azimuthDeg: Double,
        elevationDeg: Double,
        refraction: Refraction = Refraction.LIGHT,
    ): ShadowField? {
        require(elevationDeg > 0.0) { "the sun is down" }
        val size = ReliefSampler.TILE_SIZE
        val half = size / 2.0
        val centreX = x.toLong() * size + half
        val centreY = y.toLong() * size + half
        val lat = latitudeOf(centreY, z)
        val cell = ReliefMath.metresPerPixel(lat, z)
        // The tile with a border of one pixel, for the slopes.
        val padded = size + 2
        val dem = FloatArray(padded * padded)
        var low = Double.POSITIVE_INFINITY
        for (i in 0 until padded) {
            for (j in 0 until padded) {
                val v = relief.pixel(z, x.toLong() * size + j - 1, y.toLong() * size + i - 1)
                dem[i * padded + j] = v
                if (i in 1..size && j in 1..size && !v.isNaN()) low = min(low, v.toDouble())
            }
        }
        if (low == Double.POSITIVE_INFINITY) return null
        val tanE = tan(Math.toRadians(elevationDeg))
        val top = regionTop(relief, z, x, y, cell)
        val reach = min(MAX_REACH_M, max(0.0, top + TOP_MARGIN_M - low) / tanE) / cell
        val az = Math.toRadians(azimuthDeg)
        // Towards the sun in the grid's axes (x east, y south), and across.
        val ux = sin(az)
        val uy = -cos(az)
        val vx = -uy
        val vy = ux
        var uMin = Double.POSITIVE_INFINITY
        var uMax = Double.NEGATIVE_INFINITY
        var vMin = Double.POSITIVE_INFINITY
        var vMax = Double.NEGATIVE_INFINITY
        for (cx in doubleArrayOf(-half, half)) {
            for (cy in doubleArrayOf(-half, half)) {
                uMin = min(uMin, cx * ux + cy * uy)
                uMax = max(uMax, cx * ux + cy * uy)
                vMin = min(vMin, cx * vx + cy * vy)
                vMax = max(vMax, cx * vx + cy * vy)
            }
        }
        val uLo = floor(uMin).toInt() - 1
        val uHi = ceil(uMax + reach).toInt() + 1
        val vLo = floor(vMin).toInt() - 1
        val vHi = ceil(vMax).toInt() + 1
        val rows = uHi - uLo + 1
        val cols = vHi - vLo + 1
        val grid = FloatArray(rows * cols)
        val bands = DistanceBands.SHADOW
        for (r in 0 until rows) {
            val u = (uLo + r).toDouble()
            for (c in 0 until cols) {
                val v = (vLo + c).toDouble()
                val dx = u * ux + v * vx
                val dy = u * uy + v * vy
                val beyond = max(0.0, max(abs(dx) - half, abs(dy) - half)) * cell
                var bz = bands.zooms.last()
                for (b in bands.limitsM.indices) {
                    if (beyond <= bands.limitsM[b]) {
                        bz = bands.zooms[b]
                        break
                    }
                }
                val zr = min(bz, z)
                val scale = (1L shl (z - zr)).toDouble()
                grid[r * cols + c] = relief.sample(zr, (centreX + dx) / scale, (centreY + dy) / scale).toFloat()
            }
        }
        val curvature = (1.0 - refraction.k) / (2.0 * ReliefMath.EARTH_RADIUS_M) * cell * cell
        val cosE = cos(Math.toRadians(elevationDeg))
        val sunX = ux * cosE
        val sunY = cos(az) * cosE
        val sunZ = sin(Math.toRadians(elevationDeg))
        val depth = FloatArray(size * size)
        val cosI = FloatArray(size * size)
        sweep(
            grid,
            rows,
            cols,
            uLo,
            vLo,
            curvature,
            cell * tanE,
            ux,
            uy,
            dem,
            size,
            cell,
            sunX,
            sunY,
            sunZ,
            depth,
            cosI,
        )
        return ShadowField(size, depth, cosI)
    }

    /** [sweepReference], by the native engine when it is there. */
    fun sweep(
        grid: FloatArray,
        rows: Int,
        cols: Int,
        uLo: Int,
        vLo: Int,
        curvature: Double,
        rise: Double,
        ux: Double,
        uy: Double,
        dem: FloatArray,
        size: Int,
        cell: Double,
        sunX: Double,
        sunY: Double,
        sunZ: Double,
        depthOut: FloatArray,
        cosOut: FloatArray,
    ) {
        val accelerator = Compute.accelerator
        if (accelerator != null &&
            accelerator.reliefShadow(
                grid,
                rows,
                cols,
                uLo,
                vLo,
                curvature,
                rise,
                ux,
                uy,
                dem,
                size,
                cell,
                sunX,
                sunY,
                sunZ,
                depthOut,
                cosOut,
            )
        ) {
            return
        }
        sweepReference(
            grid,
            rows,
            cols,
            uLo,
            vLo,
            curvature,
            rise,
            ux,
            uy,
            dem,
            size,
            cell,
            sunX,
            sunY,
            sunZ,
            depthOut,
            cosOut,
        )
    }

    /**
     * The sweep on the turned grid [grid] ([rows] × [cols]; row r is at u = [uLo] + r cells towards the sun, column c
     * at v = [vLo] + c across), then back to the pixels of the tile, and the incidence of the sun on each pixel's slope.
     * Each cell loses the curvature drop counted from the tile's centre, `curvature × (u² + v²)`; [rise] is the rise of
     * the sun's ray over one cell (m). [dem] is the tile with a border of one pixel ([size] + 2 square), [cell] its
     * pixel in metres; ([sunX], [sunY], [sunZ]) the direction of the sun (east, north, up). NaN elevations never make a
     * shadow and never stop a ray; they make the pixels around them unknown.
     */
    fun sweepReference(
        grid: FloatArray,
        rows: Int,
        cols: Int,
        uLo: Int,
        vLo: Int,
        curvature: Double,
        rise: Double,
        ux: Double,
        uy: Double,
        dem: FloatArray,
        size: Int,
        cell: Double,
        sunX: Double,
        sunY: Double,
        sunZ: Double,
        depthOut: FloatArray,
        cosOut: FloatArray,
    ) {
        val depths = DoubleArray(rows * cols)
        val ceiling = DoubleArray(cols) { NO_CEILING }
        for (r in rows - 1 downTo 0) {
            val u = (uLo + r).toDouble()
            for (c in 0 until cols) {
                val v = (vLo + c).toDouble()
                val raw = grid[r * cols + c].toDouble()
                val zc = raw - curvature * (u * u + v * v)
                if (zc.isNaN()) {
                    depths[r * cols + c] = Double.NaN
                    ceiling[c] = ceiling[c] - rise
                } else {
                    depths[r * cols + c] = ceiling[c] - zc
                    val m = if (zc > ceiling[c]) zc else ceiling[c]
                    ceiling[c] = m - rise
                }
            }
        }
        val vx = -uy
        val vy = ux
        val half = size / 2.0
        val padded = size + 2
        val twoCells = 2.0 * cell
        for (i in 0 until size) {
            val dy = i + 0.5 - half
            for (j in 0 until size) {
                val dx = j + 0.5 - half
                val pu = dx * ux + dy * uy - uLo
                val pv = dx * vx + dy * vy - vLo
                val fu = floor(pu)
                val fv = floor(pv)
                val r0 = fu.toInt()
                val c0 = fv.toInt()
                val tu = pu - fu
                val tv = pv - fv
                val a = depths[r0 * cols + c0]
                val b = depths[r0 * cols + c0 + 1]
                val c = depths[(r0 + 1) * cols + c0]
                val d = depths[(r0 + 1) * cols + c0 + 1]
                val near = a + (b - a) * tv
                val far = c + (d - c) * tv
                depthOut[i * size + j] = (near + (far - near) * tu).toFloat()
                val west = dem[(i + 1) * padded + j].toDouble()
                val east = dem[(i + 1) * padded + j + 2].toDouble()
                val north = dem[i * padded + j + 1].toDouble()
                val south = dem[(i + 2) * padded + j + 1].toDouble()
                val ge = (east - west) / twoCells
                val gn = (north - south) / twoCells
                cosOut[i * size + j] = ((sunZ - ge * sunX - gn * sunY) / sqrt(ge * ge + gn * gn + 1.0)).toFloat()
            }
        }
    }

    /** [shadeReference], by the native engine when it is there. */
    fun shade(
        field: ShadowField,
        depth: Int,
        col: Int,
        row: Int,
        outSize: Int,
    ): IntArray {
        val out = IntArray(outSize * outSize)
        val accelerator = Compute.accelerator
        if (accelerator != null &&
            accelerator.reliefShade(field.depth, field.cosIncidence, field.size, depth, col, row, outSize, out)
        ) {
            return out
        }
        shadeReference(field.depth, field.cosIncidence, field.size, depth, col, row, outSize, out)
        return out
    }

    /**
     * The colours of a map tile cut from a [ShadowField] ([depths], [cosines], [size] square): the cell ([col], [row])
     * of a 2^[levels] grid of the field, [outSize] pixels square, straight ARGB. The shadow in [SHADOW_COLOUR] at
     * [SHADOW_OPACITY] from [SHADOW_FULL_DEPTH_M] deep, less above; the slopes in the sun in [SUN_COLOUR],
     * `SUN_OPACITY × (cos i − 0.30) / 0.60` bounded to 0..[SUN_OPACITY], times `1 − shadow`; the shadow over the
     * orange. Unknown pixels are transparent.
     */
    fun shadeReference(
        depths: FloatArray,
        cosines: FloatArray,
        size: Int,
        levels: Int,
        col: Int,
        row: Int,
        outSize: Int,
        out: IntArray,
    ) {
        val scale = size.toDouble() / ((1L shl levels).toDouble() * outSize)
        for (i in 0 until outSize) {
            val py = ((row.toDouble() * outSize + i) + 0.5) * scale - 0.5
            for (j in 0 until outSize) {
                val px = ((col.toDouble() * outSize + j) + 0.5) * scale - 0.5
                val d = bilinear(depths, size, px, py)
                val ci = bilinear(cosines, size, px, py)
                out[i * outSize + j] = colour(d, ci)
            }
        }
    }

    /** One pixel of [shadeReference]. */
    fun colour(
        depth: Double,
        cosIncidence: Double,
    ): Int {
        if (depth.isNaN()) return 0
        var s = depth / SHADOW_FULL_DEPTH_M
        if (s < 0.0) s = 0.0
        if (s > 1.0) s = 1.0
        val shadow = SHADOW_OPACITY * s
        var sun = 0.0
        if (!cosIncidence.isNaN()) {
            sun = SUN_OPACITY * (cosIncidence - SUN_COS_LOW) / SUN_COS_SPAN
            if (sun < 0.0) sun = 0.0
            if (sun > SUN_OPACITY) sun = SUN_OPACITY
            sun = sun * (1.0 - s)
        }
        val under = sun * (1.0 - shadow)
        val alpha = shadow + under
        if (alpha <= 0.0) return 0
        val red = (((SHADOW_COLOUR shr 16) and 0xFF) * shadow + ((SUN_COLOUR shr 16) and 0xFF) * under) / alpha
        val green = (((SHADOW_COLOUR shr 8) and 0xFF) * shadow + ((SUN_COLOUR shr 8) and 0xFF) * under) / alpha
        val blue = ((SHADOW_COLOUR and 0xFF) * shadow + (SUN_COLOUR and 0xFF) * under) / alpha
        val a = floor(alpha * 255.0 + 0.5).toInt()
        return (a shl 24) or
            (floor(red + 0.5).toInt() shl 16) or
            (floor(green + 0.5).toInt() shl 8) or
            floor(blue + 0.5).toInt()
    }

    /** Bilinear between pixel centres, the border pixels repeated beyond the edge. */
    private fun bilinear(
        values: FloatArray,
        size: Int,
        px: Double,
        py: Double,
    ): Double {
        val fx = floor(px)
        val fy = floor(py)
        val x0 = fx.toInt()
        val y0 = fy.toInt()
        val tx = px - fx
        val ty = py - fy
        val xa = clampIndex(x0, size)
        val xb = clampIndex(x0 + 1, size)
        val ya = clampIndex(y0, size)
        val yb = clampIndex(y0 + 1, size)
        val a = values[ya * size + xa].toDouble()
        val b = values[ya * size + xb].toDouble()
        val c = values[yb * size + xa].toDouble()
        val d = values[yb * size + xb].toDouble()
        val top = a + (b - a) * tx
        val bottom = c + (d - c) * tx
        return top + (bottom - top) * ty
    }

    private fun clampIndex(
        i: Int,
        size: Int,
    ): Int =
        if (i < 0) {
            0
        } else if (i > size - 1) {
            size - 1
        } else {
            i
        }

    /**
     * The highest elevation around the tile, up to [MAX_REACH_M], from the coarse tiles (zoom 10 or the tile's own):
     * what bounds how far a shadow can come from.
     */
    private fun regionTop(
        relief: ReliefGrid,
        z: Int,
        x: Int,
        y: Int,
        cell: Double,
    ): Double {
        val zc = min(z, COARSE_ZOOM)
        val shift = z - zc
        val margin = ceil(MAX_REACH_M / (cell * (1L shl shift) * ReliefSampler.TILE_SIZE)).toInt()
        val cx = x shr shift
        val cy = y shr shift
        var top = Double.NEGATIVE_INFINITY
        val n = 1 shl zc
        for (ty in cy - margin..cy + margin) {
            if (ty < 0 || ty >= n) continue
            for (tx in cx - margin..cx + margin) {
                val t = relief.tile(zc, ((tx % n) + n) % n, ty) ?: continue
                for (v in t) if (v > top) top = v.toDouble()
            }
        }
        return top
    }

    private fun latitudeOf(
        globalY: Double,
        z: Int,
    ): Double {
        val n = ReliefSampler.TILE_SIZE.toDouble() * (1L shl z)
        return Math.toDegrees(kotlin.math.atan(kotlin.math.sinh(Math.PI * (1 - 2 * globalY / n))))
    }

    private const val COARSE_ZOOM = 10
}
