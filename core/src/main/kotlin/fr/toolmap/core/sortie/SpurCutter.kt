package fr.toolmap.core.sortie

import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint
import kotlin.math.abs

/**
 * Leaves the dead ends out of the way back (choice 6 A, docs/specs/sortie.md § 3.3): a stretch of the way walked
 * out and back, within [TOLERANCE_METERS] of itself, in opposite directions, ending in a dead end (a detour to a
 * lake or a viewpoint). Hairpins and loops are never cut: two close passages walked the same way are not a dead end,
 * and the two legs of a hairpin part by their elevation.
 */
object SpurCutter {
    const val TOLERANCE_METERS = 15.0

    /** Shorter out-and-backs (GPS wobble at a stop) stay: each leg must be at least this long. */
    const val MIN_LEG_METERS = 30.0

    /** Where both points have an elevation, the two legs of a dead end differ by less than this. */
    const val MAX_ELEVATION_GAP = 8.0

    private const val STEP_METERS = 5.0

    /** [points] without their dead ends; the points kept are the original ones, in their order. */
    fun cut(points: List<TrackPoint>): List<TrackPoint> {
        if (points.size < 3) return points
        val q = resample(points)
        if (q.size < 3) return points
        val spurs = spurs(q)
        if (spurs.isEmpty()) return points
        // Arc positions of the original points, to drop those strictly inside a dead end.
        val arcs = DoubleArray(points.size)
        for (i in 1 until points.size) arcs[i] = arcs[i - 1] + Geodesy.distance(points[i - 1], points[i])
        return points.filterIndexed { i, _ -> spurs.none { (from, to) -> arcs[i] > from && arcs[i] < to } }
    }

    /** One resampled point: position, elevation and arc length from the start. */
    private class Sample(
        val point: TrackPoint,
        val arc: Double,
    )

    private fun resample(points: List<TrackPoint>): List<Sample> {
        val out = ArrayList<Sample>()
        out += Sample(points[0], 0.0)
        var arc = 0.0
        var nextAt = STEP_METERS
        for (i in 1 until points.size) {
            val a = points[i - 1]
            val b = points[i]
            val d = Geodesy.distance(a, b)
            while (d > 0 && arc + d >= nextAt) {
                val f = (nextAt - arc) / d
                val ele = if (a.ele != null && b.ele != null) a.ele + (b.ele - a.ele) * f else null
                out += Sample(TrackPoint(a.lat + (b.lat - a.lat) * f, a.lon + (b.lon - a.lon) * f, ele), nextAt)
                nextAt += STEP_METERS
            }
            arc += d
        }
        return out
    }

    /** The arc intervals of the dead ends, the longest first, without overlap. */
    private fun spurs(q: List<Sample>): List<Pair<Double, Double>> {
        val k = (MIN_LEG_METERS / STEP_METERS).toInt()
        val found = ArrayList<Pair<Int, Int>>()
        for (t in k until q.size - k) {
            if (!close(q[t - k], q[t + k])) continue
            // A turning point: the path comes back on itself here. Grow both legs as long as they stay together.
            var a = t - 1
            var b = t + 1
            while (true) {
                val options =
                    listOf(a - 1 to b + 1, a - 1 to b, a to b + 1).filter { (x, y) -> x >= 0 && y < q.size }
                val best = options.minByOrNull { (x, y) -> Geodesy.distance(q[x].point, q[y].point) } ?: break
                if (!close(q[best.first], q[best.second])) break
                a = best.first
                b = best.second
            }
            if (q[t].arc - q[a].arc >= MIN_LEG_METERS && q[b].arc - q[t].arc >= MIN_LEG_METERS) found += a to b
        }
        val kept = ArrayList<Pair<Int, Int>>()
        for (s in found.sortedByDescending { q[it.second].arc - q[it.first].arc }) {
            if (kept.none { s.first < it.second && it.first < s.second }) kept += s
        }
        return kept.map { q[it.first].arc to q[it.second].arc }
    }

    private fun close(
        x: Sample,
        y: Sample,
    ): Boolean {
        if (Geodesy.distance(x.point, y.point) >= TOLERANCE_METERS) return false
        val ex = x.point.ele
        val ey = y.point.ele
        return ex == null || ey == null || abs(ex - ey) < MAX_ELEVATION_GAP
    }
}
