package fr.toolmap.core.sortie

import fr.toolmap.core.track.Geodesy
import kotlin.math.cos

/**
 * The name of the start of an outing (user's answer of 2026-12-14 to question 18): the user's own point (waypoint)
 * nearest to the start, within [MAX_M]; none otherwise, and the texts keep « au départ ». No search on the network.
 */
object StartPlace {
    const val MAX_M = 200.0

    /** Longest name kept: the outing frame carries it. */
    const val MAX_NAME = 60

    /** A named point near the start, as [nearest] reads it. */
    data class Named(
        val name: String?,
        val lat: Double,
        val lon: Double,
    )

    /** The box around ([lat], [lon]) that holds every point within [MAX_M]: south, north, west, east. */
    fun box(
        lat: Double,
        lon: Double,
    ): DoubleArray {
        val dLat = Math.toDegrees(MAX_M / Geodesy.EARTH_RADIUS_METERS) * 1.01
        val c = cos(Math.toRadians(lat)).coerceAtLeast(0.01)
        val dLon = (dLat / c).coerceAtMost(180.0)
        return doubleArrayOf(lat - dLat, lat + dLat, lon - dLon, lon + dLon)
    }

    /** The name of the nearest point with a name, within [MAX_M] of the start; null when there is none. */
    fun nearest(
        lat: Double,
        lon: Double,
        points: List<Named>,
    ): String? =
        points
            .mapNotNull { p ->
                val name =
                    p.name?.trim()?.replace(Regex("\\s+"), " ")?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                val d = Geodesy.distance(lat, lon, p.lat, p.lon)
                if (d <= MAX_M) (name to d) else null
            }.minByOrNull { it.second }
            ?.first
            ?.take(MAX_NAME)
}
