package fr.toolmap.core.route

import fr.toolmap.core.quiet.Polygon
import fr.toolmap.core.quiet.QuietZone
import fr.toolmap.core.quiet.Ring
import fr.toolmap.core.quiet.ZoneShape
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint
import java.util.Locale
import kotlin.math.cos
import kotlin.math.hypot

/**
 * A quiet zone the routed legs go round (« Éviter » of the route panel, P41.13.4, spec `calques-donnees.md` § 5.4): a
 * « Zone à éviter » of the editor drawn on the outline of the zone, with no handle. Unlike an [AvoidZone] it is sent to
 * BRouter as a weighted polygon ([WEIGHT], ADR-174): a detour strongly advised rather than a ban, so that a way still
 * goes through when there is no other one. Its outer [rings] only: a hole of the zone is avoided with it.
 */
data class AvoidArea(
    /** The id of the quiet zone at Biodiv'Sports. */
    val zoneId: Long,
    /** The species or the area, as the panel writes it (« Chamois »). */
    val name: String,
    /** The outer ring of each polygon of the zone, not closed (the last point is joined to the first). */
    val rings: List<List<TrackPoint>>,
) {
    init {
        require(rings.isNotEmpty() && rings.all { it.size >= MIN_POINTS }) { "zone $zoneId has no ring" }
    }

    /** The outline as a shape: what the crossings and the crosshair are measured against. */
    val shape: ZoneShape by lazy {
        ZoneShape(
            rings.map { ring ->
                val coords = DoubleArray(ring.size * 2)
                ring.forEachIndexed { i, p ->
                    coords[2 * i] = p.lon
                    coords[2 * i + 1] = p.lat
                }
                Polygon(listOf(Ring(coords)))
            },
        )
    }

    fun contains(
        lat: Double,
        lon: Double,
    ): Boolean = shape.contains(lon, lat)

    /** The line [points] goes through the area. */
    fun crosses(points: List<TrackPoint>): Boolean = ZoneCrossing.metersInside(points, shape) > 0.0

    /**
     * Where the no-entry sign is drawn: inside the largest ring, always (a bent zone has the middle of its box out of
     * it). The middle of the box when it is inside, otherwise the middle of the widest stretch inside on its parallel.
     */
    val signPoint: TrackPoint by lazy {
        val ring = rings.maxBy { it.size }
        val lat = (ring.minOf { it.lat } + ring.maxOf { it.lat }) / 2
        val lon = (ring.minOf { it.lon } + ring.maxOf { it.lon }) / 2
        if (contains(lat, lon)) TrackPoint(lat, lon) else TrackPoint(lat, middleOn(ring, lat) ?: lon)
    }

    /**
     * The sign kept [meters] away from the position ([lat], [lon]) whose dot would hide it: see the overload that takes
     * a list of points.
     */
    fun signPoint(
        lat: Double,
        lon: Double,
        meters: Double,
    ): TrackPoint = signPoint(listOf(TrackPoint(lat, lon)), meters)

    /**
     * The sign kept [meters] away from the [marks] drawn over it (the position dot, the stops of the route): [signPoint]
     * when it is far enough from all of them, otherwise the middle of the widest stretch inside on another parallel of
     * the largest ring (a quarter, three quarters, then the eighths of its height), the first far enough from all, or
     * else the one farthest from the nearest mark.
     */
    fun signPoint(
        marks: List<TrackPoint>,
        meters: Double,
    ): TrackPoint {
        val first = signPoint
        if (marks.isEmpty()) return first

        fun clearance(p: TrackPoint) = marks.minOf { flatMeters(p, it.lat, it.lon) }
        var bestMeters = clearance(first)
        if (bestMeters >= meters) return first
        val ring = rings.maxBy { it.size }
        val south = ring.minOf { it.lat }
        val height = ring.maxOf { it.lat } - south
        var best = first
        for (share in SIGN_SHARES) {
            val at = south + height * share
            val middle = middleOn(ring, at) ?: continue
            val p = TrackPoint(at, middle)
            val d = clearance(p)
            if (d >= meters) return p
            if (d > bestMeters) {
                best = p
                bestMeters = d
            }
        }
        return best
    }

    /** The middle of the widest stretch of [ring] on the parallel [lat], or `null` when the parallel misses it. */
    private fun middleOn(
        ring: List<TrackPoint>,
        lat: Double,
    ): Double? {
        val cuts =
            ring.indices
                .mapNotNull { i ->
                    val a = ring[i]
                    val b = ring[(i + 1) % ring.size]
                    if ((a.lat > lat) == (b.lat > lat)) {
                        null
                    } else {
                        a.lon + (lat - a.lat) / (b.lat - a.lat) * (b.lon - a.lon)
                    }
                }.sorted()
        val widest = cuts.chunked(2).filter { it.size == 2 }.maxByOrNull { it[1] - it[0] } ?: return null
        return (widest[0] + widest[1]) / 2
    }

    /** Distance in meters from [p] to ([lat], [lon]) on a local flat projection (enough for a sign's few meters). */
    private fun flatMeters(
        p: TrackPoint,
        lat: Double,
        lon: Double,
    ): Double {
        val perDegree = Math.toRadians(1.0) * Geodesy.EARTH_RADIUS_METERS
        val dy = (p.lat - lat) * perDegree
        val dx = (p.lon - lon) * perDegree * cos(Math.toRadians(lat))
        return hypot(dx, dy)
    }

    companion object {
        /**
         * The weight given to BRouter: each meter inside costs as much as [WEIGHT] meters of the profile's cost outside
         * (ADR-174). A detour up to that many times the length crossed is taken; beyond it, the way goes through.
         */
        const val WEIGHT = 100

        private const val MIN_POINTS = 3

        /** The parallels tried for a sign kept away from the position, as shares of the ring's height. */
        private val SIGN_SHARES = doubleArrayOf(0.25, 0.75, 0.125, 0.375, 0.625, 0.875)

        /** The area of [zone]: the outer ring of each of its polygons. `null` when it has no usable ring. */
        fun of(zone: QuietZone): AvoidArea? {
            val rings =
                zone.shape.polygons.mapNotNull { polygon ->
                    val outer = polygon.rings.firstOrNull() ?: return@mapNotNull null
                    var points = (0 until outer.size).map { TrackPoint(outer.lat(it), outer.lon(it)) }
                    if (points.size > 1 && points.first() == points.last()) points = points.dropLast(1)
                    points.takeIf { it.size >= MIN_POINTS }
                }
            return if (rings.isEmpty()) null else AvoidArea(zone.id, zone.name, rings)
        }

        /**
         * The `polygons` of BRouter: for each ring `lon,lat,lon,lat,…,weight`, the rings joined by `|`; empty without
         * area. The odd last number is the weight (`IBRouterService.aidl`).
         */
        fun polygons(areas: List<AvoidArea>): String =
            areas.flatMap { it.rings }.joinToString("|") { ring ->
                ring.joinToString(",", postfix = ",$WEIGHT") {
                    String.format(Locale.ROOT, "%.7f,%.7f", it.lon, it.lat)
                }
            }
    }
}
