package fr.toolmap.core.terrain

import fr.toolmap.core.avalanche.AvalancheBulletin
import fr.toolmap.core.avalanche.RiskLevels
import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.MaskRaster
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * What the bulletin says of each zone of a tile (the massifs of `TileZones`; zone 0 is outside every massif), for the
 * layers of the user that follow it (P41.1.8, spec § 5.9): the snow lines on north and south slopes ([north],
 * [south], metres, NaN when not given), the altitude splitting the bulletin ([altitudes], NaN for none), the band of
 * its strongest level ([strongest]: [ABOVE], [BELOW] or both; 0 without a valid bulletin) and the aspects it marks
 * ([exposed], 8 bits as [TerrainMask.N] … [TerrainMask.NW]).
 */
class BulletinTable(
    val north: FloatArray,
    val south: FloatArray,
    val altitudes: FloatArray,
    val strongest: ByteArray,
    val exposed: IntArray,
) {
    val zones: Int get() = north.size

    init {
        require(listOf(south.size, altitudes.size, strongest.size, exposed.size).all { it == zones }) {
            "one value of each kind per zone"
        }
    }

    companion object {
        const val ABOVE = 1
        const val BELOW = 2

        /** The table of the zones 1 to n of a tile, from the bulletin of each of its massifs (`null`: none valid). */
        fun of(bulletins: List<AvalancheBulletin?>): BulletinTable {
            val zones = bulletins.size + 1
            val north = FloatArray(zones) { Float.NaN }
            val south = FloatArray(zones) { Float.NaN }
            val altitudes = FloatArray(zones) { Float.NaN }
            val strongest = ByteArray(zones)
            val exposed = IntArray(zones)
            bulletins.forEachIndexed { k, bulletin ->
                val zone = k + 1
                if (bulletin == null) return@forEachIndexed
                bulletin.snow?.northLimit?.let { north[zone] = it.toFloat() }
                bulletin.snow?.southLimit?.let { south[zone] = it.toFloat() }
                val split = RiskLevels.of(bulletin)
                altitudes[zone] = split.altitude?.toFloat() ?: Float.NaN
                val above = split.above.max()
                val below = split.below.max()
                strongest[zone] =
                    when {
                        split.altitude == null || above == below -> ABOVE or BELOW
                        above > below -> ABOVE
                        else -> BELOW
                    }.toByte()
                // No aspect marked: every aspect, as on the risk layer (out of caution).
                exposed[zone] =
                    if (bulletin.aspects == 0) TerrainMask.ALL_ASPECTS else bulletin.aspects and TerrainMask.ALL_ASPECTS
            }
            return BulletinTable(north, south, altitudes, strongest, exposed)
        }
    }
}

/**
 * The opacity a layer that follows the bulletin gets from it (P41.1.8, spec § 5.9), to multiply into its terrain mask:
 * with « Neige du bulletin » ([TerrainMask.snow]), nothing under the snow line of the massif of the pixel (north on
 * NW, N, NE, south on SE, S, SW, half-way on E and W, the higher of the two on flat ground; the layer's own lower
 * bound, [TerrainMask.min], without a valid bulletin), with the same one-pixel soft edge as the elevation band; with
 * « Selon le bulletin » ([TerrainMask.bop]), the opacity of the aspects the bulletin marks in the band of its
 * strongest level, of those aspects in the other band, or of everywhere else.
 */
object BulletinRaster {
    /**
     * The factor (0..255) of each pixel of a [size] × [size] grid of [elevations] and gradients ([east], [south], as
     * [TerrainRaster.alphas] reads them) in [zones] of [table].
     */
    fun alphas(
        elevations: FloatArray,
        east: FloatArray,
        south: FloatArray,
        size: Int,
        zones: ByteArray,
        table: BulletinTable,
        mask: TerrainMask,
    ): ByteArray {
        val out = ByteArray(size * size)
        val fallback = mask.min?.toFloat()
        val bop = mask.bop
        val last = size - 1
        for (j in 0 until size) {
            val up = max(j - 1, 0) * size
            val down = min(j + 1, last) * size
            val line = j * size
            for (i in 0 until size) {
                val p = line + i
                val zone = zones[p].toInt() and BYTE
                val bit = TerrainRaster.sector(east[p], south[p])
                var a = 1f
                if (mask.snow) {
                    val limit = snowLine(table, zone, bit) ?: fallback
                    if (limit != null) {
                        val e = elevations[p]
                        val gx = abs(elevations[line + min(i + 1, last)] - elevations[line + max(i - 1, 0)]) * 0.5f
                        val gy = abs(elevations[down + i] - elevations[up + i]) * 0.5f
                        val step = max(max(gx, gy), MIN_STEP)
                        a = ((e - limit) / step + 0.5f).coerceIn(0f, 1f)
                    }
                }
                if (bop != null) a *= opacity(table, zone, bit, elevations[p], bop) / PERCENT
                out[p] = (a * OPAQUE + 0.5f).toInt().toByte()
            }
        }
        return out
    }

    /**
     * [alphas] of the tile under [window], from the [padded] elevation tile ([Horn.pad], [demSize] a side) and its row
     * [spans], as [TerrainRaster.tileAlphasReference] reads them.
     */
    fun tileAlphas(
        padded: FloatArray,
        demSize: Int,
        spans: FloatArray,
        window: DemWindow,
        size: Int,
        zones: ByteArray,
        table: BulletinTable,
        mask: TerrainMask,
    ): ByteArray {
        val east = FloatArray(demSize * demSize)
        val south = FloatArray(demSize * demSize)
        Horn.gradient(padded, demSize, spans, east, south)
        return alphas(
            MaskRaster.elevations(Horn.center(padded, demSize), demSize, window, size),
            TerrainRaster.interpolate(east, demSize, window, size),
            TerrainRaster.interpolate(south, demSize, window, size),
            size,
            zones,
            table,
            mask,
        )
    }

    /** The snow line of [zone] for a slope facing [bit] (0: flat); `null` when its bulletin gives none. */
    private fun snowLine(
        table: BulletinTable,
        zone: Int,
        bit: Int,
    ): Float? {
        if (zone == 0 || zone >= table.zones) return null
        val n = table.north[zone]
        val s = table.south[zone]
        if (n.isNaN() && s.isNaN()) return null
        if (n.isNaN()) return s
        if (s.isNaN()) return n
        return when {
            bit and NORTH != 0 -> n
            bit and SOUTH != 0 -> s
            bit == 0 -> max(n, s)
            else -> (n + s) * 0.5f
        }
    }

    /** The opacity in percent of a pixel of [zone] facing [bit] at elevation [e]. */
    private fun opacity(
        table: BulletinTable,
        zone: Int,
        bit: Int,
        e: Float,
        bop: BulletinOpacity,
    ): Float {
        if (zone == 0 || zone >= table.zones) return bop.elsewhere.toFloat()
        val strongest = table.strongest[zone].toInt()
        if (strongest == 0 || bit == 0 || table.exposed[zone] and bit == 0) return bop.elsewhere.toFloat()
        val altitude = table.altitudes[zone]
        val band = if (altitude.isNaN() || e >= altitude) BulletinTable.ABOVE else BulletinTable.BELOW
        return (if (strongest and band != 0) bop.marked else bop.other).toFloat()
    }

    private val NORTH = TerrainMask.NW or TerrainMask.N or TerrainMask.NE
    private val SOUTH = TerrainMask.SE or TerrainMask.S or TerrainMask.SW
    private const val BYTE = 0xFF
    private const val MIN_STEP = 0.01f
    private const val OPAQUE = 255f
    private const val PERCENT = 100f
}
