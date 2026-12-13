package fr.toolmap.core.terrain

import fr.toolmap.core.zone.ZoneRef

/**
 * The terrain conditions a layer is drawn under (P20, P41.1): its pixels outside the elevation band [min]..[max] metres,
 * outside the slope band [minSlope]..[maxSlope] degrees (inclusive bounds, `null` = unbounded), or on a slope facing
 * none of the [aspects] (8 bits, [N] = 1 … [NW] = 128; 0 = all) are transparent, so the map under it shows there.
 * [whole] are the tile zooms where the layer is drawn whole whatever the terrain (a zoom range joined by « OU »);
 * `null` = never.
 *
 * The conditions travel in the query of the layer's tile URL ([query], [parse]): the tile interceptor reads them, and
 * new conditions are a new URL, so MapLibre asks for the tiles again. `alt=` keeps the form it had before slopes.
 */
data class TerrainMask(
    val min: Int?,
    val max: Int?,
    val whole: IntRange? = null,
    val minSlope: Int? = null,
    val maxSlope: Int? = null,
    val aspects: Int = 0,
    /** « Neige du bulletin » (P41.1.8): the lower bound is the snow line of the bulletin, [min] the fallback. */
    val snow: Boolean = false,
    /** « Selon le bulletin » (P41.1.8): the opacity of each pixel set by the bulletin; null when the layer has none. */
    val bop: BulletinOpacity? = null,
    /** The zone the layer is drawn in or out of (P41.2, spec § 6); it needs no elevation. */
    val zone: ZoneRef? = null,
) {
    val hasElevation: Boolean get() = min != null || max != null

    /** A lower slope bound of 0° keeps every pixel: it is no condition. */
    val hasSlope: Boolean get() = (minSlope != null && minSlope > 0) || maxSlope != null

    /** No sector or all eight sectors: no condition. */
    val hasAspects: Boolean get() = aspects and ALL_ASPECTS != 0 && aspects and ALL_ASPECTS != ALL_ASPECTS

    val hasConditions: Boolean get() = hasElevation || hasSlope || hasAspects || snow

    /** True when the tiles need the elevations: a condition, or the opacity set by the bulletin. */
    val needsTerrain: Boolean get() = hasConditions || bop != null

    /** True when the tiles of zoom [z] are drawn whole, without looking at the terrain nor the zone. */
    fun isWholeAt(z: Int): Boolean = (!hasConditions && zone == null) || (whole != null && z in whole)

    /** `alt=1500,` / `alt=,1200&whole=8,16` / `slope=35,&asp=87`: the URL query that carries these conditions. */
    fun query(): String =
        buildList {
            val slopes = minSlope != null || maxSlope != null
            val other = slopes || aspects != 0 || snow || bop != null || zone != null
            if (hasElevation || !other) add("$ALT=${min ?: ""},${max ?: ""}")
            if (slopes) add("$SLOPE=${minSlope ?: ""},${maxSlope ?: ""}")
            if (aspects != 0) add("$ASP=${Integer.toHexString(aspects and ALL_ASPECTS)}")
            if (snow) add("$SNOW=1")
            bop?.let { add("$BOP=${it.marked},${it.other},${it.elsewhere}") }
            zone?.let { add("$ZONE=${it.query()}") }
            whole?.let { add("$WHOLE=${it.first},${it.last}") }
        }.joinToString("&")

    /**
     * Whether a tile is shown, from the lowest and highest elevations under it ([low], [high]) and the lowest and
     * highest slope tangents ([minTan], [maxTan], NaN when they were not read): [Coverage.NONE] when one condition
     * clears the whole tile, [Coverage.ALL] when every condition keeps it whole, [Coverage.PART] otherwise.
     */
    fun coverage(
        low: Float,
        high: Float,
        minTan: Float = Float.NaN,
        maxTan: Float = Float.NaN,
    ): Coverage {
        // The snow line moves the lower bound: below the fallback it may be, so the band is only known per pixel.
        val elevation = if (snow) Coverage.PART else elevationCoverage(low, high)
        val slope = slopeCoverage(minTan, maxTan)
        val aspect = if (hasAspects) Coverage.PART else Coverage.ALL
        return when {
            elevation == Coverage.NONE || slope == Coverage.NONE -> Coverage.NONE
            elevation == Coverage.ALL && slope == Coverage.ALL && aspect == Coverage.ALL -> Coverage.ALL
            else -> Coverage.PART
        }
    }

    private fun elevationCoverage(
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
     * The opacity of a slope is the lower of a ramp that rises with the tangent (lower bound) and one that falls
     * (upper bound): their values at the ends of the tile's range of tangents decide.
     */
    private fun slopeCoverage(
        minTan: Float,
        maxTan: Float,
    ): Coverage {
        if (!hasSlope) return Coverage.ALL
        if (minTan.isNaN() || maxTan.isNaN()) return Coverage.PART
        val limits = TerrainLimits.of(this)
        return when {
            TerrainRaster.lowerOpacity(maxTan, limits) == 0f || TerrainRaster.upperOpacity(minTan, limits) == 0f -> {
                Coverage.NONE
            }

            TerrainRaster.lowerOpacity(minTan, limits) == 1f && TerrainRaster.upperOpacity(maxTan, limits) == 1f -> {
                Coverage.ALL
            }

            else -> {
                Coverage.PART
            }
        }
    }

    enum class Coverage { NONE, PART, ALL }

    companion object {
        const val N = 1
        const val NE = 2
        const val E = 4
        const val SE = 8
        const val S = 16
        const val SW = 32
        const val W = 64
        const val NW = 128
        const val ALL_ASPECTS = 0xFF

        /** Slopes are typed, kept and written in whole degrees, 0 to [MAX_SLOPE] (spec P41, § 4.1). */
        const val MAX_SLOPE = 60

        private const val ALT = "alt"
        private const val SLOPE = "slope"
        private const val ASP = "asp"
        private const val WHOLE = "whole"
        private const val SNOW = "snow"
        private const val BOP = "bop"
        private const val ZONE = "zone"
        private const val HEX = 16

        /**
         * The conditions in a tile URL [query], or `null` when the query has none (a plain layer) or one of them is
         * malformed (the tile is then drawn whole).
         */
        fun parse(query: String?): TerrainMask? {
            if (query.isNullOrEmpty()) return null
            val params =
                query.split('&').mapNotNull { part ->
                    val eq = part.indexOf('=')
                    if (eq <= 0) null else part.substring(0, eq) to part.substring(eq + 1)
                }.toMap()
            if (listOf(ALT, SLOPE, ASP, SNOW, BOP, ZONE).none { it in params }) return null
            var low: Int? = null
            var high: Int? = null
            params[ALT]?.let { alt ->
                val (a, b) = bounds(alt) ?: return null
                low = a
                high = b
            }
            var minSlope: Int? = null
            var maxSlope: Int? = null
            params[SLOPE]?.let { slope ->
                val (a, b) = bounds(slope) ?: return null
                if ((a != null && a !in 0..MAX_SLOPE) || (b != null && b !in 0..MAX_SLOPE)) return null
                minSlope = a
                maxSlope = b
            }
            val aspects =
                params[ASP]?.let { asp ->
                    if (asp.isEmpty() || asp.length > 2) return null
                    asp.toIntOrNull(HEX) ?: return null
                } ?: 0
            val whole =
                params[WHOLE]?.split(',')?.let { zooms ->
                    if (zooms.size != 2) return null
                    val a = zooms[0].toIntOrNull() ?: return null
                    val b = zooms[1].toIntOrNull() ?: return null
                    a..b
                }
            val snow =
                when (params[SNOW]) {
                    null -> false
                    "1" -> true
                    else -> return null
                }
            val bop =
                params[BOP]?.let { value ->
                    val parts = value.split(',').map { it.toIntOrNull() ?: return null }
                    if (parts.size != 3 || parts.any { it !in 0..PERCENT }) return null
                    BulletinOpacity(parts[0], parts[1], parts[2])
                }
            val zone = params[ZONE]?.let { ZoneRef.parse(it) ?: return null }
            return TerrainMask(low, high, whole, minSlope, maxSlope, aspects, snow, bop, zone)
        }

        private const val PERCENT = 100

        /** `1500,` / `,1200` / `1000,1600`: two bounds, each empty (unbounded) or a whole number; `null` if malformed. */
        private fun bounds(value: String): Pair<Int?, Int?>? {
            val parts = value.split(',')
            if (parts.size != 2) return null
            val a = parts[0].takeIf { it.isNotEmpty() }?.let { it.toIntOrNull() ?: return null }
            val b = parts[1].takeIf { it.isNotEmpty() }?.let { it.toIntOrNull() ?: return null }
            return a to b
        }
    }
}

/**
 * « Selon le bulletin » (P41.1.8, spec § 5.9), in percent: the opacity on the aspects the bulletin marks in the band of
 * its strongest level ([marked], 75), on those aspects in the other band ([other], 55), and everywhere else
 * ([elsewhere], the layer's own opacity, 30 for IGN Pentes).
 */
data class BulletinOpacity(
    val marked: Int,
    val other: Int,
    val elsewhere: Int,
) {
    companion object {
        const val MARKED = 75
        const val OTHER = 55
    }
}
