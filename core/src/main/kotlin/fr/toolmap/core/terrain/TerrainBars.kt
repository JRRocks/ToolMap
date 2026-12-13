package fr.toolmap.core.terrain

import fr.toolmap.core.layers.ZoomBar

/**
 * The slope bar of « Conditions d'affichage » (P41.1, spec § 4.4): whole degrees from 0 to « 60° et + », one step a
 * degree; a handle at an end of the bar means no limit on that side, as on the zoom and elevation bars.
 */
object SlopeBar {
    const val MAX = TerrainMask.MAX_SLOPE

    /** Under this map zoom the elevations are too coarse and the slopes softened (spec § 3.1): the panel says so. */
    const val SHARP_ZOOM = 12

    /** The bar position of a slope band: an unset bound sits at the end of the bar. */
    fun rangeOf(
        min: Int?,
        max: Int?,
    ): ZoomBar.Range = ZoomBar.Range((min ?: 0).coerceIn(0, MAX), (max ?: MAX).coerceIn(0, MAX))

    /** Back to layer bounds: a handle at an end of the bar means "no limit" (`null`). */
    fun toBounds(range: ZoomBar.Range): Pair<Int?, Int?> =
        (range.min.takeIf { it > 0 }) to (range.max.takeIf { it < MAX })
}

/**
 * The aspects of a layer as « Conditions d'affichage » shows them (P41.1, spec § 4.4): 8 sectors, index 0 = N … 7 = NW
 * (bit `1 shl index` of [TerrainMask.N] … [TerrainMask.NW]); 0 means all of them (no condition).
 */
object AspectRose {
    const val SECTORS = 8

    /** True when sector [index] is drawn. */
    fun isLit(
        aspects: Int,
        index: Int,
    ): Boolean = aspects == 0 || (aspects and (1 shl index)) != 0

    /**
     * [aspects] after a touch on sector [index]: lit and unlit swap; all 8 lit is no condition (0), and the last lit
     * sector stays lit (a layer drawn on no slope at all would be an empty layer).
     */
    fun toggled(
        aspects: Int,
        index: Int,
    ): Int {
        val all = if (aspects == 0) TerrainMask.ALL_ASPECTS else aspects and TerrainMask.ALL_ASPECTS
        val next = all xor (1 shl index)
        return when (next) {
            0 -> all
            TerrainMask.ALL_ASPECTS -> 0
            else -> next
        }
    }

    /** How the pill writes the aspects. */
    sealed interface Text {
        /** All 8: no condition. */
        data object All : Text

        /** Neighbouring sectors, clockwise from [from] to [to] (« NW à E »). */
        data class Run(
            val from: Int,
            val to: Int,
        ) : Text

        /** Single sector or sectors apart, from N clockwise (« N, S »). */
        data class Each(
            val indices: List<Int>,
        ) : Text
    }

    fun text(aspects: Int): Text {
        val lit = (0 until SECTORS).filter { isLit(aspects, it) }
        if (lit.size == SECTORS) return Text.All
        // A run starts at a lit sector whose anticlockwise neighbour is unlit; a single one means one block.
        val starts = lit.filter { !isLit(aspects, (it + SECTORS - 1) % SECTORS) }
        if (lit.size < 2 || starts.size != 1) return Text.Each(lit)
        val from = starts[0]
        return Text.Run(from, (from + lit.size - 1) % SECTORS)
    }

    /** The sector index of an aspect bit ([TerrainMask.N] … [TerrainMask.NW]); -1 for 0 (flat ground). */
    fun indexOf(bit: Int): Int = if (bit == 0) -1 else Integer.numberOfTrailingZeros(bit)
}
