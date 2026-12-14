package fr.toolmap.core.terrain

/**
 * The avalanche risk layer below its pixel zoom (spec P41, § 5.6, aperçu `10-massifs`): the relief is too coarse
 * there to colour slopes, so each massif is tinted whole with the colour of its highest level of the day at [ALPHA],
 * grey without a valid bulletin, and outlined where it meets another massif or the outside.
 */
object MassifTint {
    /** Opacity of the tint (« teinté de la couleur de son niveau maximal à 25 % »). */
    const val ALPHA = 0.25f

    /** The outline of the massifs in aperçu `10-massifs`: dark grey (40, 40, 48) at 200 / 255. */
    const val OUTLINE = (200 shl 24) or (40 shl 16) or (40 shl 8) or 48

    /**
     * The ARGB pixels of a [size] px tile whose pixel zones are [zones] (0 outside every massif, k for the k-th massif
     * of the tile), each zone k coloured by [highest]`[k]` (0 = no valid bulletin, 1 to 5), in the colours of [style].
     * A pixel is outline when its right or lower neighbour lies in another zone: both sides are marked, a line of
     * two pixels, about 1 dp on the map. Zero (transparent) where nothing is drawn.
     */
    fun pixels(
        zones: ByteArray,
        size: Int,
        highest: IntArray,
        style: RiskStyle = RiskStyle.B,
    ): IntArray {
        require(zones.size == size * size) { "zones of a $size px tile" }
        val tint =
            IntArray(highest.size) { k ->
                if (k == 0) {
                    0
                } else {
                    val level = highest[k].coerceIn(0, RiskStyle.LEVELS - 1)
                    val alpha = (ALPHA * BYTE + HALF).toInt()
                    (alpha shl 24) or (style.colors[level] and RGB)
                }
            }
        val edge = BooleanArray(size * size)
        for (y in 0 until size) {
            val row = y * size
            for (x in 0 until size) {
                val here = zones[row + x]
                if (x + 1 < size && zones[row + x + 1] != here) {
                    edge[row + x] = true
                    edge[row + x + 1] = true
                }
                if (y + 1 < size && zones[row + size + x] != here) {
                    edge[row + x] = true
                    edge[row + size + x] = true
                }
            }
        }
        return IntArray(size * size) { i ->
            when {
                edge[i] -> OUTLINE
                else -> tint.getOrElse(zones[i].toInt() and BYTE_MASK) { 0 }
            }
        }
    }

    /** The highest level of each zone of [table] (above and below its altitude, every aspect), 0 for none. */
    fun highest(table: RiskTable): IntArray =
        IntArray(table.zones) { zone ->
            var top = 0
            for (k in 0 until RiskTable.PER_ZONE) top = maxOf(top, table.levels[zone * RiskTable.PER_ZONE + k].toInt())
            top
        }

    private const val BYTE = 255f
    private const val HALF = 0.5f
    private const val RGB = 0xFFFFFF
    private const val BYTE_MASK = 0xFF
}
