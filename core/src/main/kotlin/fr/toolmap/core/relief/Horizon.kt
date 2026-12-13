package fr.toolmap.core.relief

import kotlin.math.acos
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sin

/**
 * The horizon of a point (P41.4.2, `docs/specs/relief-soleil-vue.md` § 5): for each azimuth (every [stepDeg] from
 * north, clockwise), the elevation angle in degrees of the highest relief, curvature and refraction applied, with the
 * distance and elevation of the point that makes it. A missing elevation never raises the horizon: a ray where one is
 * missing is [complete] `false`, and its angle can only be too low, never too high.
 */
class Horizon(
    val stepDeg: Double,
    /** Horizon angle per ray, degrees; −90 when nothing was read on the ray. */
    val anglesDeg: DoubleArray,
    val distancesM: DoubleArray,
    val elevationsM: DoubleArray,
    val complete: BooleanArray,
    /** Distance of the first missing elevation per ray, or the ray's whole length when none is missing. */
    val readToM: DoubleArray,
    /** Ground under the observer (relief), NaN when unknown. */
    val groundM: Double,
    /** Height of the eye above sea level. */
    val eyeAltitudeM: Double,
    val maxDistanceM: Double,
) {
    val rays: Int get() = anglesDeg.size

    /** Whether no elevation was missing on any ray. */
    val allComplete: Boolean get() = complete.all { it }

    /** Relief taken into account in every direction up to this distance (spec § 9: "relief pris en compte jusqu'à…"). */
    val reachM: Double get() = readToM.minOrNull() ?: 0.0

    /**
     * The lowest the horizon can be: the sea-level horizon seen from the eye, 0 when the eye is unknown. A ray where
     * nothing was read (−90) or read only down to lower ground nearby never lets the sun through below it (essai du
     * 2026-12-13: « 24 h 00 de soleil » outside the saved zone).
     */
    val floorDeg: Double
        get() =
            if (eyeAltitudeM.isNaN() || eyeAltitudeM <= 0.0) {
                0.0
            } else {
                -Math.toDegrees(acos(ReliefMath.EARTH_RADIUS_M / (ReliefMath.EARTH_RADIUS_M + eyeAltitudeM)))
            }

    /** Horizon angle towards [azimuthDeg], linear between the two nearest rays, never below [floorDeg]. */
    fun angleAt(azimuthDeg: Double): Double {
        val (i, j, t) = neighbours(azimuthDeg)
        return max(anglesDeg[i] + (anglesDeg[j] - anglesDeg[i]) * t, floorDeg)
    }

    /** Whether the two rays around [azimuthDeg] are complete. */
    fun completeAt(azimuthDeg: Double): Boolean {
        val (i, j, _) = neighbours(azimuthDeg)
        return complete[i] && complete[j]
    }

    private fun neighbours(azimuthDeg: Double): Triple<Int, Int, Double> {
        val a = ((azimuthDeg % 360.0) + 360.0) % 360.0 / stepDeg
        val f = floor(a)
        val i = f.toInt() % rays
        return Triple(i, (i + 1) % rays, a - f)
    }

    companion object {
        const val DEFAULT_EYE_M = 1.7
        const val DEFAULT_MAX_DISTANCE_M = 60_000.0
        const val DEFAULT_STEP_DEG = 0.5

        /**
         * The horizon of ([lat], [lon]); the eye is [eyeM] above `max(relief, knownAltitudeM)` (spec § 7.1: a known
         * altitude below the relief is not taken).
         */
        fun of(
            relief: ReliefGrid,
            lat: Double,
            lon: Double,
            eyeM: Double = DEFAULT_EYE_M,
            knownAltitudeM: Double? = null,
            maxDistanceM: Double = DEFAULT_MAX_DISTANCE_M,
            stepDeg: Double = DEFAULT_STEP_DEG,
            bands: DistanceBands = DistanceBands.VIEW,
            refraction: Refraction = Refraction.LIGHT,
        ): Horizon {
            val rays = (360.0 / stepDeg).toInt()
            val ground = relief.elevation(lat, lon)
            val base =
                when {
                    ground.isNaN() -> knownAltitudeM ?: Double.NaN
                    knownAltitudeM != null -> max(ground, knownAltitudeM)
                    else -> ground
                }
            val eye = base + eyeM
            val best = DoubleArray(rays) { Double.NEGATIVE_INFINITY }
            val bestD = DoubleArray(rays)
            val bestZ = DoubleArray(rays) { Double.NaN }
            val complete = BooleanArray(rays) { true }
            val readTo = DoubleArray(rays) { maxDistanceM }
            val (ds, zs) = bands.schedule(lat, maxDistanceM)
            if (eye.isNaN()) {
                return Horizon(
                    stepDeg,
                    DoubleArray(rays) { -90.0 },
                    bestD,
                    bestZ,
                    BooleanArray(rays),
                    DoubleArray(rays),
                    ground,
                    eye,
                    maxDistanceM,
                )
            }
            val drops = DoubleArray(ds.size) { ReliefMath.curvatureDrop(ds[it], refraction) }
            // Zoom by zoom, so each zoom's origin and scale are computed once.
            val zoomOrigins = HashMap<Int, DoubleArray>()
            for (z in zs.distinct()) {
                zoomOrigins[z] =
                    doubleArrayOf(
                        ReliefMath.pixelX(lon, z),
                        ReliefMath.pixelY(lat, z),
                        ReliefMath.metresPerPixel(lat, z),
                    )
            }
            for (r in 0 until rays) {
                val az = Math.toRadians(r * stepDeg)
                val sa = sin(az)
                val ca = cos(az)
                for (s in ds.indices) {
                    val o = zoomOrigins.getValue(zs[s])
                    val d = ds[s]
                    val z = relief.sample(zs[s], o[0] + sa * d / o[2], o[1] - ca * d / o[2])
                    if (z.isNaN()) {
                        if (complete[r]) {
                            complete[r] = false
                            readTo[r] = d
                        }
                        continue
                    }
                    val slope = (z - drops[s] - eye) / d
                    if (slope > best[r]) {
                        best[r] = slope
                        bestD[r] = d
                        bestZ[r] = z
                    }
                }
            }
            val angles =
                DoubleArray(rays) {
                    if (best[it] ==
                        Double.NEGATIVE_INFINITY
                    ) {
                        -90.0
                    } else {
                        Math.toDegrees(atan(best[it]))
                    }
                }
            return Horizon(stepDeg, angles, bestD, bestZ, complete, readTo, ground, eye, maxDistanceM)
        }
    }
}
