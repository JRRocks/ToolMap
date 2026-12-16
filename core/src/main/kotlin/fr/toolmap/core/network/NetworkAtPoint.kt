package fr.toolmap.core.network

import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.relief.ReliefMath
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sinh
import kotlin.math.sqrt

/**
 * The network at the centre point and the nearest network (P41.12.8, spec § 4.8; aperçus 05-point-central-ligne and
 * -options): the class of the computed levels in the cell of [CoverageScan.ZOOM] under a point, and the nearest cell,
 * as the crow flies and [MAX_METERS] at most, where a layer reaches « moyen » or better.
 */
object NetworkAtPoint {
    /** How far « Réseau le plus proche » looks (spec § 4.8). */
    const val MAX_METERS = 5_000.0

    /** The class of a stored level, as the drawing decides it: « aucun » where no antenna reaches. */
    fun classOf(level: Byte): CoverageClass {
        val l = level.toInt() and 0xFF
        val t = NetworkPaint.THRESHOLDS
        return when {
            l == 0 -> CoverageClass.NONE
            l >= t[0] -> CoverageClass.GOOD
            l >= t[1] -> CoverageClass.FAIR
            l >= t[2] -> CoverageClass.WEAK
            else -> CoverageClass.NONE
        }
    }

    /**
     * The class of [operator] for [use] at ([lon], [lat]) from the tiles [read] gives, `null` where nothing was
     * computed.
     */
    fun classAt(
        lon: Double,
        lat: Double,
        operator: NetworkParams.Operator,
        use: NetworkParams.Use,
        read: (Int, Int) -> CoverageTile?,
    ): CoverageClass? {
        val px = floor(ReliefMath.pixelX(lon, CoverageScan.ZOOM)).toLong()
        val py = floor(ReliefMath.pixelY(lat, CoverageScan.ZOOM)).toLong()
        val side = CoverageScan.SIZE.toLong()
        val tile = read(Math.floorDiv(px, side).toInt(), Math.floorDiv(py, side).toInt()) ?: return null
        if (tile.size != CoverageScan.SIZE) return null
        val at = Math.floorMod(py, side).toInt() * tile.size + Math.floorMod(px, side).toInt()
        return classOf(tile.levels[CoverageLayers.index(operator, use)][at])
    }

    /** A cell found: its middle and how far it is from the point asked. */
    data class Found(
        val lon: Double,
        val lat: Double,
        val meters: Double,
    )

    /**
     * The middle of the nearest cell to ([lon], [lat]) where [operator] reaches « moyen » or better for [use], within
     * [maxMeters]; `null` when there is none in the tiles computed.
     */
    fun nearest(
        lon: Double,
        lat: Double,
        operator: NetworkParams.Operator,
        use: NetworkParams.Use,
        read: (Int, Int) -> CoverageTile?,
        maxMeters: Double = MAX_METERS,
    ): Found? {
        val zoom = CoverageScan.ZOOM
        val cx = ReliefMath.pixelX(lon, zoom)
        val cy = ReliefMath.pixelY(lat, zoom)
        val perCell = ReliefMath.metresPerPixel(lat, zoom)
        val reach = ceil(maxMeters / perCell).toLong()
        val side = CoverageScan.SIZE.toLong()
        val layer = CoverageLayers.index(operator, use)
        val fair = NetworkPaint.THRESHOLDS[1]
        var best: Triple<Long, Long, Double>? = null
        val x0 = floor(cx).toLong() - reach
        val x1 = floor(cx).toLong() + reach
        val y0 = floor(cy).toLong() - reach
        val y1 = floor(cy).toLong() + reach
        for (ty in Math.floorDiv(y0, side)..Math.floorDiv(y1, side)) {
            for (tx in Math.floorDiv(x0, side)..Math.floorDiv(x1, side)) {
                val tile = read(tx.toInt(), ty.toInt())?.takeIf { it.size == CoverageScan.SIZE } ?: continue
                val plane = tile.levels[layer]
                for (y in maxOf(y0, ty * side)..minOf(y1, ty * side + side - 1)) {
                    val dy = (y + 0.5 - cy) * perCell
                    val row = (y - ty * side).toInt() * tile.size
                    for (x in maxOf(x0, tx * side)..minOf(x1, tx * side + side - 1)) {
                        val l = plane[row + (x - tx * side).toInt()].toInt() and 0xFF
                        if (l == 0 || l < fair) continue
                        val dx = (x + 0.5 - cx) * perCell
                        val d = sqrt(dx * dx + dy * dy)
                        if (d <= maxMeters && (best == null || d < best.third)) best = Triple(x, y, d)
                    }
                }
            }
        }
        val (x, y, d) = best ?: return null
        val n = (x + 0.5) / (CoverageScan.SIZE.toDouble() * (1L shl zoom))
        val m = (y + 0.5) / (CoverageScan.SIZE.toDouble() * (1L shl zoom))
        return Found(n * 360.0 - 180.0, Math.toDegrees(atan(sinh(PI * (1 - 2 * m)))), d)
    }

    /**
     * Whether ([lon], [lat]) lies where no network passes, computed for « tous les réseaux » (P41.12.10, choice 11 a):
     * the last position of a silent member there says why it is silent. `false` where nothing was computed.
     */
    fun withoutNetwork(
        lon: Double,
        lat: Double,
        read: (Int, Int) -> CoverageTile?,
    ): Boolean = classAt(lon, lat, NetworkParams.Operator.ALL, NetworkParams.Use.CALLS, read) == CoverageClass.NONE
}
