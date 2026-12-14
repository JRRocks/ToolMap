package fr.toolmap.core.zone

import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max

/**
 * How far a point is from a contour, in km, for the lists of the sheet « Zone du calque » (P41.2.3): the countries near
 * the centre of the map first. On a plane tangent at the point: exact enough within a few hundred km.
 */
object ZoneDistance {
    private const val KM_PER_DEGREE_LAT = 110.574
    private const val KM_PER_DEGREE_LON = 111.320
    private const val MICRO = 1_000_000.0
    private const val HALF_TURN = 180.0
    private const val FULL_TURN = 360.0
    private const val MIN_RING = 6

    /** Distance to the box (west, south, east, north, millionths of a degree); 0 inside it. */
    fun toBox(
        lat: Double,
        lon: Double,
        box: IntArray,
    ): Double {
        val west = box[0] / MICRO
        val south = box[1] / MICRO
        val east = box[2] / MICRO
        val north = box[3] / MICRO
        val dy = max(0.0, max(south - lat, lat - north))
        val dx = if (lon in west..east) 0.0 else minOf(turn(west - lon), turn(lon - east))
        return hypot(dx * KM_PER_DEGREE_LON * cos(Math.toRadians(lat)), dy * KM_PER_DEGREE_LAT)
    }

    /** Distance to the shape of [rings] (outer rings and holes, even-odd rule); 0 inside it. */
    fun toRings(
        lat: Double,
        lon: Double,
        rings: List<IntArray>,
    ): Double {
        val kx = KM_PER_DEGREE_LON * cos(Math.toRadians(lat))
        var inside = false
        var best = Double.MAX_VALUE
        for (ring in rings) {
            if (ring.size < MIN_RING) continue
            val n = ring.size / 2
            var px = x(ring, n - 1, lon, kx)
            var py = y(ring, n - 1, lat)
            for (i in 0 until n) {
                val qx = x(ring, i, lon, kx)
                val qy = y(ring, i, lat)
                if ((py > 0) != (qy > 0) && px + (0 - py) * (qx - px) / (qy - py) > 0) inside = !inside
                best = minOf(best, toSegment(px, py, qx, qy))
                px = qx
                py = qy
            }
        }
        return if (inside) 0.0 else best
    }

    private fun x(
        ring: IntArray,
        i: Int,
        lon: Double,
        kx: Double,
    ) = signed(ring[2 * i] / MICRO - lon) * kx

    private fun y(
        ring: IntArray,
        i: Int,
        lat: Double,
    ) = (ring[2 * i + 1] / MICRO - lat) * KM_PER_DEGREE_LAT

    /** The distance from the origin to the segment from (px, py) to (qx, qy). */
    private fun toSegment(
        px: Double,
        py: Double,
        qx: Double,
        qy: Double,
    ): Double {
        val dx = qx - px
        val dy = qy - py
        val length = dx * dx + dy * dy
        val t = if (length == 0.0) 0.0 else ((-px * dx - py * dy) / length).coerceIn(0.0, 1.0)
        return hypot(px + t * dx, py + t * dy)
    }

    /** A difference of longitude brought within ±180°. */
    private fun signed(d: Double): Double =
        when {
            d > HALF_TURN -> d - FULL_TURN
            d < -HALF_TURN -> d + FULL_TURN
            else -> d
        }

    /** A difference of longitude eastwards, from 0 to 360°. */
    private fun turn(d: Double): Double = ((d % FULL_TURN) + FULL_TURN) % FULL_TURN
}
