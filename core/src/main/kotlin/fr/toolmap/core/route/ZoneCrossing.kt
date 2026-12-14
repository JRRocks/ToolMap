package fr.toolmap.core.route

import fr.toolmap.core.quiet.QuietPeriod
import fr.toolmap.core.quiet.QuietZone
import fr.toolmap.core.quiet.ZoneShape
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint

/** A quiet zone a route goes through, and how many meters of the route are inside it (P41.13.4). */
class QuietCrossing(
    val zone: QuietZone,
    val meters: Double,
)

/**
 * How a route meets the quiet zones (P41.13.4, spec `calques-donnees.md` § 5.4): the meters of a line inside a zone,
 * and the zones a route goes through in a month.
 */
object ZoneCrossing {
    /** Practice « terrestre » of Biodiv'Sports: the one of a route on foot, by bike or by car. */
    const val PRACTICE_LAND = 1

    /** Under a meter inside, the line only grazes the edge: the zone is not counted as crossed. */
    private const val MIN_METERS = 1.0

    /**
     * Meters of [line] inside [shape] (holes left out). Each segment is cut where it meets an edge (in degrees: the
     * segments of a route are short enough to be straight there) and each piece whose middle is inside is measured.
     */
    fun metersInside(
        line: List<TrackPoint>,
        shape: ZoneShape,
    ): Double = measure(line, shape).first

    /** Meters inside, then meters from the start of the line to where it first enters ([Double.MAX_VALUE]: never). */
    private fun measure(
        line: List<TrackPoint>,
        shape: ZoneShape,
    ): Pair<Double, Double> {
        if (line.size < 2) return 0.0 to Double.MAX_VALUE
        val box = shape.box
        var total = 0.0
        var along = 0.0
        var entry = Double.MAX_VALUE
        val cuts = ArrayList<Double>()
        for (k in 1 until line.size) {
            val segment = Geodesy.distance(line[k - 1], line[k])
            along += segment
            val a = line[k - 1]
            val b = line[k]
            if (maxOf(a.lon, b.lon) < box.west || minOf(a.lon, b.lon) > box.east) continue
            if (maxOf(a.lat, b.lat) < box.south || minOf(a.lat, b.lat) > box.north) continue
            val start = along - segment
            cuts.clear()
            cuts += 0.0
            cuts += 1.0
            for (polygon in shape.polygons) {
                for (ring in polygon.rings) {
                    val n = ring.size
                    for (i in 0 until n) {
                        val j = (i + 1) % n
                        cut(a, b, ring.lon(i), ring.lat(i), ring.lon(j), ring.lat(j))?.let { cuts += it }
                    }
                }
            }
            cuts.sort()
            for (c in 1 until cuts.size) {
                val t0 = cuts[c - 1]
                val t1 = cuts[c]
                if (t1 <= t0) continue
                val mid = (t0 + t1) / 2
                if (shape.contains(a.lon + (b.lon - a.lon) * mid, a.lat + (b.lat - a.lat) * mid)) {
                    if (entry == Double.MAX_VALUE) entry = start + segment * t0
                    total +=
                        Geodesy.distance(
                            a.lat + (b.lat - a.lat) * t0,
                            a.lon + (b.lon - a.lon) * t0,
                            a.lat + (b.lat - a.lat) * t1,
                            a.lon + (b.lon - a.lon) * t1,
                        )
                }
            }
        }
        return total to entry
    }

    /** Where, from 0 at [a] to 1 at [b], the segment meets the edge from (x1, y1) to (x2, y2); `null` when it does not. */
    private fun cut(
        a: TrackPoint,
        b: TrackPoint,
        x1: Double,
        y1: Double,
        x2: Double,
        y2: Double,
    ): Double? {
        val rx = b.lon - a.lon
        val ry = b.lat - a.lat
        val sx = x2 - x1
        val sy = y2 - y1
        val d = rx * sy - ry * sx
        if (d == 0.0) return null
        val qx = x1 - a.lon
        val qy = y1 - a.lat
        val t = (qx * sy - qy * sx) / d
        val u = (qx * ry - qy * rx) / d
        return if (t in 0.0..1.0 && u in 0.0..1.0) t else null
    }

    /**
     * The zones [line] goes through in [month] (1 to 12), in the order the line first enters them: the regulated areas
     * always, the others when in force that month and concerning the practices on land (a zone that names none is kept).
     */
    fun crossings(
        line: List<TrackPoint>,
        zones: List<QuietZone>,
        month: Int,
    ): List<QuietCrossing> {
        if (line.size < 2) return emptyList()
        val first = HashMap<Long, Double>()
        val out = ArrayList<QuietCrossing>()
        for (zone in zones) {
            if (!zone.isRegulatory) {
                if (!zone.inForce(month)) continue
                if (zone.practices.isNotEmpty() && PRACTICE_LAND !in zone.practices) continue
            }
            val (meters, entry) = measure(line, zone.shape)
            if (meters < MIN_METERS) continue
            first[zone.id] = entry
            out += QuietCrossing(zone, meters)
        }
        return out.sortedBy { first[it.zone.id] }
    }

    /** The last month (1 to 12) of the period of [zone] that holds [month]: « à préserver jusqu'au 31 mars ». */
    fun untilMonth(
        zone: QuietZone,
        month: Int,
    ): Int? = QuietPeriod.runs(zone.months).firstOrNull { run -> inRun(run.first, run.last, month) }?.last

    private fun inRun(
        first: Int,
        last: Int,
        month: Int,
    ): Boolean = if (first <= last) month in first..last else month >= first || month <= last
}
