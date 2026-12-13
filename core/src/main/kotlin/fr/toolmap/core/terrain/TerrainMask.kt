package fr.toolmap.core.terrain

import kotlin.math.tan

/**
 * The terrain conditions a layer is drawn under (P20, P41.1, ADR-160): an elevation band ([min], [max] metres,
 * inclusive, `null` = unbounded), a slope band ([minSlope], [maxSlope], whole degrees 0..60, `null` = unbounded) and the
 * aspects it faces ([aspects], one bit per sector of [Aspect], 0 = any). Its pixels outside are transparent, so the map
 * under it shows there. [whole] are the tile zooms where the layer is drawn whole whatever the terrain (a zoom range
 * joined by « OU »); `null` = never. It replaces the elevation-only `ElevationMask`: same role, more conditions.
 *
 * The conditions travel in the query of the layer's tile URL ([query], [parse]): the tile interceptor reads them, and a
 * new condition is a new URL, so MapLibre asks for the tiles again. A band of elevation alone keeps the query it always
 * had (`alt=1500,`), so the tiles already asked for keep their address.
 */
data class TerrainMask(
    val min: Int?,
    val max: Int?,
    val whole: IntRange? = null,
    val minSlope: Int? = null,
    val maxSlope: Int? = null,
    val aspects: Int = 0,
) {
    init {
        require(minSlope == null || minSlope in 0..MAX_SLOPE) { "a slope bound out of 0..$MAX_SLOPE" }
        require(maxSlope == null || maxSlope in 0..MAX_SLOPE) { "a slope bound out of 0..$MAX_SLOPE" }
        require(aspects in 0..Aspect.ALL) { "aspects beyond the eight sectors" }
    }

    val hasElevation: Boolean get() = min != null || max != null

    val hasSlope: Boolean get() = minSlope != null || maxSlope != null

    val hasAspects: Boolean get() = aspects != 0

    /** True when a pixel's slope or aspect matters: the gradient of the elevations has to be computed. */
    val needsGradient: Boolean get() = hasSlope || hasAspects

    /** True when the tiles of zoom [z] are drawn whole, without looking at the terrain. */
    fun isWholeAt(z: Int): Boolean = !(hasElevation || needsGradient) || (whole != null && z in whole)

    /**
     * `alt=1500,` / `alt=,1200&whole=8,16` / `slope=35,&asp=87`: the URL query that carries these conditions. A mask
     * without any condition writes `alt=,` (a plain band, drawn whole), as the elevation masks always did.
     */
    fun query(): String =
        buildString {
            if (hasElevation || !needsGradient) pair(ALT, min, max)
            if (hasSlope) pair(SLOPE, minSlope, maxSlope)
            if (hasAspects) {
                if (isNotEmpty()) append('&')
                append(ASP).append('=').append(Integer.toHexString(aspects))
            }
            whole?.let { append('&').append(WHOLE).append('=').append(it.first).append(',').append(it.last) }
        }

    private fun StringBuilder.pair(
        key: String,
        a: Int?,
        b: Int?,
    ) {
        if (isNotEmpty()) append('&')
        append(key).append('=').append(a ?: "").append(',').append(b ?: "")
    }

    /** Whether a tile (or the part of a DEM tile under it), whose elevations go from [low] to [high], is shown. */
    fun coverage(
        low: Float,
        high: Float,
    ): Coverage {
        val above = min?.toFloat() ?: Float.NEGATIVE_INFINITY
        val below = max?.toFloat() ?: Float.POSITIVE_INFINITY
        return when {
            high < above || low > below -> Coverage.NONE
            low >= above && high <= below -> Coverage.ALL
            else -> Coverage.PART
        }
    }

    /**
     * Whether a tile is shown by its slope and aspect conditions, [steepest] being the highest slope tangent of the
     * gradient under it ([TerrainRaster.steepest]). The slope of a pixel is that of the gradient interpolated between
     * DEM pixels: never steeper than the steepest of them, but possibly gentler than the gentlest (two opposite sides
     * of a narrow valley), so only « none » (too gentle everywhere for a lower bound) and « all » (gentle enough
     * everywhere for an upper bound) can be told without the pixels.
     */
    fun gradientCoverage(
        steepest: Float,
        thresholds: TerrainThresholds,
    ): Coverage {
        if (!needsGradient) return Coverage.ALL
        val low = thresholds.minTan
        if (!low.isNaN() && steepest < low - thresholds.minWidth) return Coverage.NONE
        val high = thresholds.maxTan
        val allBySlope = low.isNaN() && (high.isNaN() || steepest < high - thresholds.maxWidth)
        return if (allBySlope && !hasAspects) Coverage.ALL else Coverage.PART
    }

    /** The per-pixel parameters of this mask's slope and aspect conditions, computed once (no trigonometry per pixel). */
    fun thresholds(): TerrainThresholds = TerrainThresholds.of(this)

    enum class Coverage {
        NONE,
        PART,
        ALL,
        ;

        /** Both conditions (« ET »): none if either is none, all if both are all. */
        fun and(other: Coverage): Coverage =
            when {
                this == NONE || other == NONE -> NONE
                this == ALL && other == ALL -> ALL
                else -> PART
            }
    }

    companion object {
        /** Highest slope bound, in degrees: the end of the bar (« 60° et + ») means no bound. */
        const val MAX_SLOPE = 60

        private const val ALT = "alt"
        private const val SLOPE = "slope"
        private const val ASP = "asp"
        private const val WHOLE = "whole"
        private const val HEX = 16

        /**
         * The conditions in a tile URL [query], or `null` when the query has none (a plain layer) or a broken one (the
         * tile is then drawn whole, as before).
         */
        fun parse(query: String?): TerrainMask? {
            if (query.isNullOrEmpty()) return null
            val params =
                query.split('&').mapNotNull { part ->
                    val eq = part.indexOf('=')
                    if (eq <= 0) null else part.substring(0, eq) to part.substring(eq + 1)
                }.toMap()
            if (ALT !in params && SLOPE !in params && ASP !in params) return null
            val alt = params[ALT]?.let { bounds(it) ?: return null }
            val slope = params[SLOPE]?.let { bounds(it) ?: return null }
            if (slope != null && (slope.toList().any { it != null && it !in 0..MAX_SLOPE })) return null
            val aspects =
                params[ASP]?.let { hex ->
                    hex.toIntOrNull(HEX)?.takeIf { it in 1..Aspect.ALL } ?: return null
                } ?: 0
            val whole =
                params[WHOLE]?.split(',')?.let { zooms ->
                    if (zooms.size != 2) return null
                    val a = zooms[0].toIntOrNull() ?: return null
                    val b = zooms[1].toIntOrNull() ?: return null
                    a..b
                }
            return TerrainMask(alt?.first, alt?.second, whole, slope?.first, slope?.second, aspects)
        }

        /** `1500,` → (1500, null); `null` when broken. */
        private fun bounds(value: String): Pair<Int?, Int?>? {
            val parts = value.split(',')
            if (parts.size != 2) return null
            val low = parts[0].takeIf { it.isNotEmpty() }?.let { it.toIntOrNull() ?: return null }
            val high = parts[1].takeIf { it.isNotEmpty() }?.let { it.toIntOrNull() ?: return null }
            return low to high
        }
    }
}

/**
 * The eight sectors a slope faces (the way it goes down), 45° each, bit 0 to 7: N, NE, E, SE, S, SW, W, NW (the
 * letters of the app, P41.1 Q14).
 */
object Aspect {
    const val N = 1
    const val NE = 1 shl 1
    const val E = 1 shl 2
    const val SE = 1 shl 3
    const val S = 1 shl 4
    const val SW = 1 shl 5
    const val W = 1 shl 6
    const val NW = 1 shl 7

    /** Every sector: still a condition (flat ground, without an aspect, is left out). */
    const val ALL = 0xFF

    /** Sectors in bit order. */
    const val COUNT = 8
}

/**
 * The parameters of a mask's slope and aspect conditions as the pixels compare them (`docs/specs/slope-zone-maps.md`
 * § 3.4): bounds as slope tangents with the width of their one-degree ramp, NaN for none; [flat2] the squared tangent
 * under which ground is flat (no aspect); [tanSector] the tangent of 22.5°, the half width of a sector. All computed
 * here, in Kotlin, once per layer, and handed as they are to the native engine, which computes no tangent.
 */
data class TerrainThresholds(
    val minTan: Float,
    val minWidth: Float,
    val maxTan: Float,
    val maxWidth: Float,
    val aspects: Int,
    val flat2: Float = FLAT2,
    val tanSector: Float = TAN_SECTOR,
) {
    companion object {
        /** Slopes under 5° are flat: they face no direction. */
        const val FLAT_DEGREES = 5.0

        val FLAT2: Float = tanDeg(FLAT_DEGREES).let { (it * it).toFloat() }

        val TAN_SECTOR: Float = tanDeg(SECTOR_HALF).toFloat()

        private const val SECTOR_HALF = 22.5
        private const val HALF_RAMP = 0.5

        fun of(mask: TerrainMask): TerrainThresholds {
            val low = mask.minSlope
            val high = mask.maxSlope
            return TerrainThresholds(
                minTan = low?.let { tanDeg(it.toDouble()).toFloat() } ?: Float.NaN,
                minWidth = low?.let(::rampWidth) ?: Float.NaN,
                maxTan = high?.let { tanDeg(it.toDouble()).toFloat() } ?: Float.NaN,
                maxWidth = high?.let(::rampWidth) ?: Float.NaN,
                aspects = mask.aspects,
            )
        }

        /** tan(b + 0.5°) − tan(b − 0.5°): the one-degree ramp around bound [degrees], as a tangent. */
        private fun rampWidth(degrees: Int): Float =
            (tanDeg(degrees + HALF_RAMP) - tanDeg(degrees - HALF_RAMP)).toFloat()

        private fun tanDeg(degrees: Double): Double = tan(Math.toRadians(degrees))
    }
}
