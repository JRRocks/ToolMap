package fr.toolmap.core.route

import fr.toolmap.core.quiet.Polygon
import fr.toolmap.core.quiet.QuietZone
import fr.toolmap.core.quiet.Ring
import fr.toolmap.core.quiet.ZoneShape
import fr.toolmap.core.track.TrackPoint
import java.util.Locale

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
        if (contains(lat, lon)) return@lazy TrackPoint(lat, lon)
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
        val widest = cuts.chunked(2).filter { it.size == 2 }.maxByOrNull { it[1] - it[0] }
        TrackPoint(lat, widest?.let { (it[0] + it[1]) / 2 } ?: lon)
    }

    companion object {
        /**
         * The weight given to BRouter: each meter inside costs as much as [WEIGHT] meters of the profile's cost outside
         * (ADR-174). A detour up to that many times the length crossed is taken; beyond it, the way goes through.
         */
        const val WEIGHT = 100

        private const val MIN_POINTS = 3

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
