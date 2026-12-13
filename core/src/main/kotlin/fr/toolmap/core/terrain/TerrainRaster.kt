package fr.toolmap.core.terrain

import fr.toolmap.core.compute.Compute
import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.MaskRaster
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * The slope limits of a [TerrainMask] as the pixels compare them (spec P41, § 3.4): tangents computed once per layer, in
 * Kotlin (`tan` in `Double`, rounded to `Float`), so that neither the pixel loop nor the native engine needs any
 * trigonometry. A `NaN` bound is no bound; [aspects] 0 is no aspect condition.
 */
data class TerrainLimits(
    val lowTan: Float,
    val lowWidth: Float,
    val highTan: Float,
    val highWidth: Float,
    val aspects: Int,
) {
    val hasSlope: Boolean get() = !lowTan.isNaN() || !highTan.isNaN()

    /** The limits as the native engine reads them: the four slope values, tan 22.5°, tan² 5°. */
    fun toArray(): FloatArray = floatArrayOf(lowTan, lowWidth, highTan, highWidth, SECTOR_TAN, FLAT_TAN2)

    companion object {
        /** No slope or aspect condition: only the elevation band is drawn. */
        val NONE = TerrainLimits(Float.NaN, Float.NaN, Float.NaN, Float.NaN, 0)

        /** tan 22.5°: the edge between an axis sector (N, E, S, W) and a diagonal one. */
        val SECTOR_TAN: Float = tan(Math.toRadians(22.5)).toFloat()

        /** tan² 5°: below this slope a pixel has no aspect (flat terrain). */
        val FLAT_TAN2: Float = tan(Math.toRadians(5.0)).let { it * it }.toFloat()

        /** Half the width of the ramp around a bound, in degrees. */
        private const val HALF_RAMP = 0.5

        fun of(mask: TerrainMask): TerrainLimits {
            val low = mask.minSlope?.takeIf { it > 0 }
            val high = mask.maxSlope
            return TerrainLimits(
                lowTan = low?.let(::tangent) ?: Float.NaN,
                lowWidth = low?.let(::rampWidth) ?: Float.NaN,
                highTan = high?.let(::tangent) ?: Float.NaN,
                highWidth = high?.let(::rampWidth) ?: Float.NaN,
                aspects = if (mask.hasAspects) mask.aspects and TerrainMask.ALL_ASPECTS else 0,
            )
        }

        /** The tangent of a slope bound of [degrees], as the pixels compare it. */
        fun tangent(degrees: Int): Float = tan(Math.toRadians(degrees.toDouble())).toFloat()

        /** The ramp is one degree wide around the bound, measured in tangent. */
        fun rampWidth(degrees: Int): Float =
            (tan(Math.toRadians(degrees + HALF_RAMP)) - tan(Math.toRadians(degrees - HALF_RAMP))).toFloat()
    }
}

/**
 * Terrain masks computed on Horn's gradient of a DEM tile (spec P41, § 3.3, 3.4): the Kotlin reference the native
 * engine is checked against (`terrainAlphas`, ADR-119).
 */
object TerrainRaster {
    /** Opacity (0..1) of the lower slope bound for a slope tangent [t]: 1 when there is none. */
    fun lowerOpacity(
        t: Float,
        limits: TerrainLimits,
    ): Float = if (limits.lowTan.isNaN()) 1f else ((t - limits.lowTan) / limits.lowWidth + 0.5f).coerceIn(0f, 1f)

    /** Opacity (0..1) of the upper slope bound for a slope tangent [t]: 1 when there is none. */
    fun upperOpacity(
        t: Float,
        limits: TerrainLimits,
    ): Float = if (limits.highTan.isNaN()) 1f else ((limits.highTan - t) / limits.highWidth + 0.5f).coerceIn(0f, 1f)

    /**
     * The aspect sector bit ([TerrainMask.N] … [TerrainMask.NW]) of a slope whose gradient is ([east], [south]):
     * the way down points east by −[east] and north by [south]. 0 for flat terrain (under 5°).
     */
    fun sector(
        east: Float,
        south: Float,
    ): Int {
        if (east * east + south * south < TerrainLimits.FLAT_TAN2) return 0
        val x = -east
        val y = south
        val ax = abs(x)
        val ay = abs(y)
        val t = TerrainLimits.SECTOR_TAN
        return when {
            ax <= t * ay -> if (y > 0f) TerrainMask.N else TerrainMask.S
            ay <= t * ax -> if (x > 0f) TerrainMask.E else TerrainMask.W
            y > 0f -> if (x > 0f) TerrainMask.NE else TerrainMask.NW
            else -> if (x > 0f) TerrainMask.SE else TerrainMask.SW
        }
    }

    /**
     * The opacity (0..255) of each pixel of a [size] × [size] grid for [mask]: the elevation band of
     * `MaskRaster.alphas` on [elevations] (same one pixel soft edge, same bytes when there is no slope or aspect
     * condition), the slope ramps on the tangent √(east² + south²) of the interpolated gradient ([east], [south]), and
     * the aspect sectors (sharp edges); the lowest of them (« ET »).
     */
    fun alphas(
        elevations: FloatArray,
        east: FloatArray,
        south: FloatArray,
        size: Int,
        mask: TerrainMask,
        limits: TerrainLimits = TerrainLimits.of(mask),
    ): ByteArray {
        val out = ByteArray(size * size)
        val low = mask.min?.toFloat()
        val high = mask.max?.toFloat()
        val slopes = limits.hasSlope
        val aspects = limits.aspects
        val last = size - 1
        for (j in 0 until size) {
            val up = max(j - 1, 0) * size
            val down = min(j + 1, last) * size
            val line = j * size
            for (i in 0 until size) {
                val e = elevations[line + i]
                val gx = abs(elevations[line + min(i + 1, last)] - elevations[line + max(i - 1, 0)]) * 0.5f
                val gy = abs(elevations[down + i] - elevations[up + i]) * 0.5f
                val step = max(max(gx, gy), MIN_STEP)
                var a = 1f
                if (low != null) a = min(a, ((e - low) / step + 0.5f).coerceIn(0f, 1f))
                if (high != null) a = min(a, ((high - e) / step + 0.5f).coerceIn(0f, 1f))
                val ge = east[line + i]
                val gs = south[line + i]
                if (slopes) {
                    val t = sqrt(ge * ge + gs * gs)
                    a = min(a, min(lowerOpacity(t, limits), upperOpacity(t, limits)))
                }
                if (aspects != 0 && sector(ge, gs) and aspects == 0) a = 0f
                out[line + i] = (a * OPAQUE + 0.5f).toInt().toByte()
            }
        }
        return out
    }

    /**
     * The opacity (0..255) of each pixel of a [size] × [size] map tile under [window] for [mask], from the [padded]
     * elevation tile ([Horn.pad], [demSize] a side) and its row [spans] ([Horn.rowSpans]): done by the
     * [Compute.accelerator] when there is one (same bytes, ADR-119), else by [tileAlphasReference].
     */
    fun tileAlphas(
        padded: FloatArray,
        demSize: Int,
        spans: FloatArray,
        window: DemWindow,
        size: Int,
        mask: TerrainMask,
    ): ByteArray {
        val limits = TerrainLimits.of(mask)
        return Compute.accelerator?.terrainAlphas(
            padded,
            demSize,
            spans,
            window.depth,
            window.col,
            window.row,
            size,
            mask.min?.toFloat() ?: Float.NaN,
            mask.max?.toFloat() ?: Float.NaN,
            limits.toArray(),
            limits.aspects,
        ) ?: tileAlphasReference(padded, demSize, spans, window, size, mask, limits)
    }

    /** [tileAlphas] in Kotlin: the reference the accelerator is checked against. */
    fun tileAlphasReference(
        padded: FloatArray,
        demSize: Int,
        spans: FloatArray,
        window: DemWindow,
        size: Int,
        mask: TerrainMask,
        limits: TerrainLimits = TerrainLimits.of(mask),
    ): ByteArray {
        val east = FloatArray(demSize * demSize)
        val south = FloatArray(demSize * demSize)
        Horn.gradient(padded, demSize, spans, east, south)
        val elevations = MaskRaster.elevations(Horn.center(padded, demSize), demSize, window, size)
        return alphas(
            elevations,
            interpolate(east, demSize, window, size),
            interpolate(south, demSize, window, size),
            size,
            mask,
            limits,
        )
    }

    /**
     * Whether [mask] keeps none, all or part of the map tile under [window]: the elevations of the DEM tile [dem]
     * ([demSize] a side) under it, and, with a slope condition and the [padded] tile and its [spans] at hand, the
     * highest slope tangent there ([Horn.maxTangent], an upper bound: the lowest is taken as 0).
     */
    fun coverage(
        mask: TerrainMask,
        dem: FloatArray,
        demSize: Int,
        window: DemWindow,
        padded: FloatArray? = null,
        spans: FloatArray? = null,
    ): TerrainMask.Coverage {
        val (low, high) = MaskRaster.range(dem, demSize, window)
        if (!mask.hasSlope || padded == null || spans == null) return mask.coverage(low, high)
        return mask.coverage(low, high, 0f, Horn.maxTangent(padded, demSize, spans, window))
    }

    /**
     * One gradient component ([grid], [demSize] × [demSize]) at the pixel centres of a [size] × [size] map tile under
     * [window], interpolated like the elevations (`MaskRaster.elevations`, spec § 3.3); at the DEM's own zoom and size
     * the centres coincide and the grid is copied.
     */
    fun interpolate(
        grid: FloatArray,
        demSize: Int,
        window: DemWindow,
        size: Int,
    ): FloatArray =
        if (window.depth == 0 && size == demSize) grid.copyOf() else MaskRaster.elevations(grid, demSize, window, size)

    /**
     * Lowest and highest slope tangents of a gradient grid ([east], [south]), for the quick sort of a tile (spec § 4.3):
     * on the grid interpolated to the map tile, the exact range its pixels compare; on the DEM pixels under a tile, the
     * highest is an upper bound for the interpolated grid (a blend of vectors is never longer than the longest).
     */
    fun tangentRange(
        east: FloatArray,
        south: FloatArray,
    ): Pair<Float, Float> {
        require(east.size == south.size) { "two components of the same size" }
        var low = Float.POSITIVE_INFINITY
        var high = 0f
        for (k in east.indices) {
            val t2 = east[k] * east[k] + south[k] * south[k]
            if (t2 < low) low = t2
            if (t2 > high) high = t2
        }
        return sqrt(low) to sqrt(high)
    }

    private const val MIN_STEP = 0.01f
    private const val OPAQUE = 255f
}
