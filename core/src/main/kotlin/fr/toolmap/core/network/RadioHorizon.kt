package fr.toolmap.core.network

import fr.toolmap.core.relief.DistanceBands
import fr.toolmap.core.relief.PolarViewshed
import fr.toolmap.core.relief.Refraction
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.Sector
import fr.toolmap.core.relief.Viewshed
import kotlin.math.sqrt

/**
 * The horizon of an antenna for the mobile network (P41.12.3, spec `calques-donnees.md` § 4.3), read from the brick of
 * the viewshed of P41.5 (`fr.toolmap.core.relief.Viewshed`, choice of the user of 2026-12-13 « a, reprendre l'outil »):
 * the same rays, the same running maximum of the obstacle slopes, here with the radio curvature (k = 4/3, [Refraction.RADIO]),
 * the antenna [antennaM] above its ground and the phone [PHONE_M] above the cell. For each cell it gives what the
 * network needs and the view does not: the **missing angle** (how far under the horizon of the antenna the phone is,
 * radians, 0 when seen) and the **distance of the obstacle** that hides it, from which the diffraction comes.
 */
object RadioHorizon {
    /** A phone held in the hand (spec § 4.3). */
    const val PHONE_M = 1.5

    /** The rays of the antenna at ([lat], [lon]), [antennaM] above the relief, up to [radiusM]. */
    fun of(
        relief: ReliefGrid,
        lat: Double,
        lon: Double,
        antennaM: Double,
        radiusM: Double,
        bands: DistanceBands = DistanceBands.VIEW,
        /** Only the rays towards the tile computed (P41.12.3, spec § 4.3 point 3); `null`: all around. */
        sector: Sector? = null,
    ): PolarViewshed =
        Viewshed.compute(
            relief,
            lat,
            lon,
            observerHeightM = antennaM,
            targetHeightM = PHONE_M,
            radiusM = radiusM,
            refraction = Refraction.RADIO,
            bands = bands,
            sector = sector,
        )

    /**
     * For each cell of a [size] × [size] grid (ground [grounds], cell (i, j) at (east, north) = ([east0] + j × [pixelM],
     * [north0] − i × [pixelM]) from the antenna): [angles] the missing angle (radians, 0 when seen, NaN beyond the
     * radius or without ground) and [obstacles] the distance of the obstacle from the antenna (metres, NaN when seen).
     * The obstacle is the first sample of the ray where the running maximum reaches the slope that hides the cell.
     */
    fun shadowsReference(
        horizon: PolarViewshed,
        grounds: FloatArray,
        size: Int,
        east0: Double,
        north0: Double,
        pixelM: Double,
        angles: DoubleArray,
        obstacles: DoubleArray,
    ) {
        val n = size * size
        val clearances = DoubleArray(n)
        Viewshed.clearancesReference(
            grounds,
            size,
            east0,
            north0,
            pixelM,
            horizon.half,
            horizon.distancesM,
            horizon.runningMax,
            horizon.eyeAltitudeM,
            horizon.targetHeightM,
            horizon.dropCoefficient(),
            horizon.radiusM,
            clearances,
        )
        val distances = horizon.distancesM
        val samples = distances.size
        for (i in 0 until size) {
            val north = north0 - i * pixelM
            for (j in 0 until size) {
                val east = east0 + j * pixelM
                val k = i * size + j
                val c = clearances[k]
                if (c.isNaN()) {
                    angles[k] = Double.NaN
                    obstacles[k] = Double.NaN
                    continue
                }
                if (c >= 0.0) {
                    angles[k] = 0.0
                    obstacles[k] = Double.NaN
                    continue
                }
                val d = sqrt(east * east + north * north)
                val safe = if (d < 1.0) 1.0 else d
                angles[k] = -c / safe
                // The last sample strictly before the cell, as the clearance took it, then the first one that
                // reached its slope: the running maximum never goes down along a ray.
                val ray = Viewshed.rayOf(east, north, horizon.half)
                val last = before(distances, d) - 1
                val base = ray * samples
                val slope = horizon.runningMax[base + last]
                var lo = 0
                var hi = last
                while (lo < hi) {
                    val mid = (lo + hi) ushr 1
                    if (horizon.runningMax[base + mid] >= slope) hi = mid else lo = mid + 1
                }
                obstacles[k] = distances[lo]
            }
        }
    }

    /** The number of samples strictly nearer than [d]. */
    private fun before(
        distances: DoubleArray,
        d: Double,
    ): Int {
        var lo = 0
        var hi = distances.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (distances[mid] < d) lo = mid + 1 else hi = mid
        }
        return lo
    }

    /**
     * The diffraction loss (dB) of a cell [missingRad] under the horizon, hidden by an obstacle at [obstacleM] from the
     * antenna, the phone at [distanceM]: the obstacle stands `missing × obstacle` above the direct line (knife edge,
     * ITU-R P.526, [RadioModel.knifeEdgeDb]).
     */
    fun diffractionDb(
        missingRad: Double,
        obstacleM: Double,
        distanceM: Double,
        mhz: Int,
    ): Double =
        if (missingRad.isNaN() || missingRad <= 0.0 || obstacleM.isNaN()) {
            0.0
        } else {
            RadioModel.knifeEdgeDb(RadioModel.knifeEdgeV(missingRad * obstacleM, obstacleM, distanceM, mhz))
        }
}
