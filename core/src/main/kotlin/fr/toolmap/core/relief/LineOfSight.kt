package fr.toolmap.core.relief

import kotlin.math.max
import kotlin.math.sqrt

/**
 * Whether A and B see each other (P41.5.1, `docs/specs/relief-soleil-vue.md` § 7.2), with the profile to draw: the
 * ground [groundM] at the distances [distancesM] from A, raised by the Earth's bulge, the straight [lineM] from A's eye
 * to B's target, and the [gapM] of the ground over that line. [clearanceM] is the margin at B, in the viewshed's unit:
 * ≥ 0 visible with that margin, < 0 hidden by that much. The obstacle is the sample that most exceeds the line.
 */
class LineOfSightResult(
    val lengthM: Double,
    val distancesM: DoubleArray,
    val groundM: DoubleArray,
    val lineM: DoubleArray,
    val gapM: DoubleArray,
    val eyeA: Eye,
    val eyeB: Eye,
    val obstacleIndex: Int,
    val clearanceM: Double,
    /** Whether an elevation was missing along the line. */
    val anyMissing: Boolean,
) {
    val visible: Boolean get() = clearanceM >= 0.0
    val obstacleDistanceM: Double get() = if (obstacleIndex >= 0) distancesM[obstacleIndex] else Double.NaN
    val obstacleGroundM: Double get() = if (obstacleIndex >= 0) groundM[obstacleIndex] else Double.NaN
    val obstacleGapM: Double get() = if (obstacleIndex >= 0) gapM[obstacleIndex] else Double.NaN
}

object LineOfSight {
    const val STEP_M = 5.0

    /**
     * A at ([aLat], [aLon]), its eye [aHeightM] above `max(relief, aKnownM)`; B at ([bLat], [bLon]), the target
     * [bHeightM] above `max(relief, bKnownM)`. Samples every metre on the first 100 m, then every [STEP_M], at zoom 13.
     */
    fun between(
        relief: ReliefGrid,
        aLat: Double,
        aLon: Double,
        aKnownM: Double?,
        aHeightM: Double,
        bLat: Double,
        bLon: Double,
        bKnownM: Double?,
        bHeightM: Double,
        refraction: Refraction = Refraction.LIGHT,
        aSource: AltitudeSource = AltitudeSource.WAYPOINT,
        bSource: AltitudeSource = AltitudeSource.WAYPOINT,
    ): LineOfSightResult {
        val z = DistanceBands.FINEST_ZOOM
        val ax = ReliefMath.pixelX(aLon, z)
        val ay = ReliefMath.pixelY(aLat, z)
        val bx = ReliefMath.pixelX(bLon, z)
        val by = ReliefMath.pixelY(bLat, z)
        val m = ReliefMath.metresPerPixel(aLat, z)
        val length = sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay)) * m
        val ds = ArrayList<Double>()
        if (length > Viewshed.NEAR_M) {
            var d = 0.0
            while (d < Viewshed.NEAR_M) {
                ds += d
                d += Viewshed.NEAR_STEP_M
            }
            val far = max(1, ((length - Viewshed.NEAR_M) / STEP_M).toInt())
            for (k in 0..far) ds += Viewshed.NEAR_M + (length - Viewshed.NEAR_M) * k / far
        } else {
            val n = max(2, (length / Viewshed.NEAR_STEP_M).toInt())
            for (k in 0..n) ds += length * k / n
        }
        val d = ds.toDoubleArray()
        val count = d.size
        val ground = DoubleArray(count)
        var missing = false
        for (k in 0 until count) {
            val t = if (length > 0.0) d[k] / length else 0.0
            ground[k] = relief.sample(z, ax + (bx - ax) * t, ay + (by - ay) * t)
            if (ground[k].isNaN()) missing = true
        }
        val eyeA = Eye.of(ground[0], aKnownM, aSource)
        val eyeB = Eye.of(ground[count - 1], bKnownM, bSource)
        val h0 = eyeA.baseM + aHeightM
        val hb = eyeB.baseM + bHeightM
        val line = DoubleArray(count)
        val gap = DoubleArray(count)
        val coefficient = (1.0 - refraction.k) / (2.0 * ReliefMath.EARTH_RADIUS_M)
        var best = Double.NEGATIVE_INFINITY
        var obstacle = -1
        var worstGap = Double.NEGATIVE_INFINITY
        for (k in 0 until count) {
            val t = if (length > 0.0) d[k] / length else 0.0
            line[k] = h0 + (hb - h0) * t
            gap[k] = ground[k] + d[k] * (length - d[k]) * coefficient - line[k]
            if (k == 0 || k == count - 1 || ground[k].isNaN()) continue
            val slope = (ground[k] - d[k] * d[k] * coefficient - h0) / d[k]
            if (slope > best) best = slope
            if (gap[k] > worstGap) {
                worstGap = gap[k]
                obstacle = k
            }
        }
        val targetSlope = (hb - length * length * coefficient - h0) / length
        val clearance =
            when {
                h0.isNaN() || hb.isNaN() -> Double.NaN
                best == Double.NEGATIVE_INFINITY -> Double.POSITIVE_INFINITY
                else -> (targetSlope - best) * length
            }
        return LineOfSightResult(length, d, ground, line, gap, eyeA, eyeB, obstacle, clearance, missing)
    }
}
