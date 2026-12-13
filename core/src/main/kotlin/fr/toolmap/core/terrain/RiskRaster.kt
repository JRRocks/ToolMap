package fr.toolmap.core.terrain

import fr.toolmap.core.compute.Compute
import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.MaskRaster
import kotlin.math.sqrt

/**
 * The colours of the avalanche risk layer (spec P41, § 5.6, 5.10): one opaque RGB per level, index 0 for a massif
 * without a valid bulletin (plain grey, never hatches), 1 to 5 for the danger levels; and their opacities, first on
 * the aspects the bulletin marks ([alphas] 0 to 5), then on the others (6 to 11).
 */
class RiskStyle(
    val colors: IntArray,
    val alphas: FloatArray,
) {
    init {
        require(colors.size == LEVELS && alphas.size == 2 * LEVELS) { "6 colours, 12 opacities" }
    }

    companion object {
        /** Index 0 and 1 to 5 of [colors]. */
        const val LEVELS = 6

        /** Opacity of a slope facing an aspect the bulletin marks, then of the others (§ 5.6, point 3). */
        const val STRONG = 0.78f
        const val WEAK = 0.30f

        /** Plain grey of a massif without a valid bulletin (aperçu `06-sans-bulletin`), at 42 %. */
        const val NO_BULLETIN_COLOR = 0x6B737A
        const val NO_BULLETIN_ALPHA = 0.42f

        /** Scale B, chosen (Q3, answer b): warm, no green. */
        val B =
            RiskStyle(
                intArrayOf(NO_BULLETIN_COLOR, 0xFFECA0, 0xFFCE40, 0xFF8800, 0xD62418, 0x601050),
                FloatArray(2 * LEVELS) { k ->
                    when {
                        k % LEVELS == 0 -> NO_BULLETIN_ALPHA
                        k < LEVELS -> STRONG
                        else -> WEAK
                    }
                },
            )
    }
}

/**
 * The risk of each zone of a tile (the massifs of [fr.toolmap.core.avalanche.TileZones]; zone 0 is outside every
 * massif and draws nothing): the altitude splitting the bulletin in two ([altitudes], NaN for none), the level (0 =
 * no valid bulletin, 1 to 5) of each aspect sector above it then below it ([levels], 16 per zone: sectors N, NE, E,
 * SE, S, SW, W, NW above, then the same below), and the aspects the bulletin marks ([exposed], 8 bits as
 * [TerrainMask.N] … [TerrainMask.NW]).
 */
class RiskTable(
    val altitudes: FloatArray,
    val levels: ByteArray,
    val exposed: IntArray,
) {
    val zones: Int get() = altitudes.size

    init {
        require(levels.size == zones * PER_ZONE && exposed.size == zones) { "16 levels and the aspects of each zone" }
        require(levels.all { it in 0 until RiskStyle.LEVELS }) { "levels 0 to 5" }
    }

    companion object {
        const val PER_ZONE = 16
        const val BELOW = 8
    }
}

/**
 * The avalanche risk layer drawn on Horn's gradient of a DEM tile (spec P41, § 5.6, 3.6): the Kotlin reference the
 * native engine is checked against (`riskPixels`, ADR-119).
 */
object RiskRaster {
    /**
     * The ARGB (straight colours) of each pixel of a [size] × [size] grid: in a massif ([zones] ≠ 0), on slopes from
     * the minimum slope ([minTan], ramp [minWidth] wide, as a lower bound of [TerrainRaster]), the colour of the level
     * of its sector, above or below the altitude of the bulletin, at the opacity of its aspect; 0 elsewhere.
     */
    fun pixels(
        elevations: FloatArray,
        east: FloatArray,
        south: FloatArray,
        size: Int,
        zones: ByteArray,
        table: RiskTable,
        style: RiskStyle,
        minTan: Float,
        minWidth: Float,
    ): IntArray {
        val out = IntArray(size * size)
        for (p in 0 until size * size) {
            val zone = zones[p].toInt() and BYTE
            if (zone == 0) continue
            val ge = east[p]
            val gs = south[p]
            val t = sqrt(ge * ge + gs * gs)
            val ramp = ((t - minTan) / minWidth + 0.5f).coerceIn(0f, 1f)
            val bit = TerrainRaster.sector(ge, gs)
            if (bit == 0) continue
            val sector = Integer.numberOfTrailingZeros(bit)
            val base = zone * RiskTable.PER_ZONE + sector
            val above = elevations[p] >= table.altitudes[zone]
            val level = table.levels[if (above) base else base + RiskTable.BELOW].toInt()
            val strong = table.exposed[zone] and bit != 0
            val a = ramp * style.alphas[if (strong) level else RiskStyle.LEVELS + level]
            val alpha = (a * OPAQUE + 0.5f).toInt()
            if (alpha != 0) out[p] = (alpha shl ALPHA_SHIFT) or (style.colors[level] and RGB)
        }
        return out
    }

    /**
     * The ARGB of each pixel of a [size] px map tile under [window], from the [padded] elevation tile ([Horn.pad],
     * [demSize] a side) and its row [spans]: done by the [Compute.accelerator] when there is one (same ints,
     * ADR-119), else by [tilePixelsReference]. [minSlope] is the minimum slope in degrees (25 to 35, § 5.6).
     */
    fun tilePixels(
        padded: FloatArray,
        demSize: Int,
        spans: FloatArray,
        window: DemWindow,
        size: Int,
        zones: ByteArray,
        table: RiskTable,
        style: RiskStyle,
        minSlope: Int,
    ): IntArray {
        val minTan = TerrainLimits.tangent(minSlope)
        val minWidth = TerrainLimits.rampWidth(minSlope)
        return Compute.accelerator?.riskPixels(
            padded,
            demSize,
            spans,
            window.depth,
            window.col,
            window.row,
            size,
            zones,
            table.altitudes,
            table.levels,
            table.exposed,
            style.colors,
            style.alphas,
            floatArrayOf(minTan, minWidth, TerrainLimits.SECTOR_TAN, TerrainLimits.FLAT_TAN2),
        ) ?: tilePixelsReference(padded, demSize, spans, window, size, zones, table, style, minTan, minWidth)
    }

    /** [tilePixels] in Kotlin: the reference the accelerator is checked against. */
    fun tilePixelsReference(
        padded: FloatArray,
        demSize: Int,
        spans: FloatArray,
        window: DemWindow,
        size: Int,
        zones: ByteArray,
        table: RiskTable,
        style: RiskStyle,
        minTan: Float,
        minWidth: Float,
    ): IntArray {
        val east = FloatArray(demSize * demSize)
        val south = FloatArray(demSize * demSize)
        Horn.gradient(padded, demSize, spans, east, south)
        val elevations = MaskRaster.elevations(Horn.center(padded, demSize), demSize, window, size)
        return pixels(
            elevations,
            TerrainRaster.interpolate(east, demSize, window, size),
            TerrainRaster.interpolate(south, demSize, window, size),
            size,
            zones,
            table,
            style,
            minTan,
            minWidth,
        )
    }

    private const val BYTE = 0xFF
    private const val RGB = 0xFFFFFF
    private const val ALPHA_SHIFT = 24
    private const val OPAQUE = 255f
}
