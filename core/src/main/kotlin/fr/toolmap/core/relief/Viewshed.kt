package fr.toolmap.core.relief

import fr.toolmap.core.compute.Compute
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Where the eye's altitude comes from (spec § 7.1): the panel says it. */
enum class AltitudeSource { WAYPOINT, POSITION, RELIEF }

/**
 * The eye of the viewshed and of the line of sight (spec § 7.1, question 8 a): `max(relief, known altitude) + height`.
 * A known altitude below the relief is not taken: the eye is never buried.
 */
data class Eye(
    val groundM: Double,
    val baseM: Double,
    val source: AltitudeSource,
) {
    companion object {
        /**
         * [knownAltitudeM] is a waypoint's altitude ([knownSource] [AltitudeSource.WAYPOINT]) or the phone's on site
         * ([AltitudeSource.POSITION], given here already lowered by its uncertainty: [positionAltitude]).
         */
        fun of(
            reliefM: Double,
            knownAltitudeM: Double?,
            knownSource: AltitudeSource = AltitudeSource.WAYPOINT,
        ): Eye =
            when {
                knownAltitudeM == null -> Eye(reliefM, reliefM, AltitudeSource.RELIEF)
                reliefM.isNaN() || knownAltitudeM > reliefM -> Eye(reliefM, knownAltitudeM, knownSource)
                else -> Eye(reliefM, reliefM, AltitudeSource.RELIEF)
            }

        /**
         * The phone's altitude as the eye takes it: the lowest the measure allows (altitude less its uncertainty),
         * never more than the true point sees; `null` without a known uncertainty.
         */
        fun positionAltitude(
            altitudeM: Double?,
            uncertaintyM: Double?,
        ): Double? =
            if (altitudeM == null || uncertaintyM == null ||
                uncertaintyM.isNaN()
            ) {
                null
            } else {
                altitudeM - uncertaintyM
            }
    }
}

/**
 * A polar viewshed (P41.5.1, `docs/specs/relief-soleil-vue.md` § 7.1): [rays] = 8 × [half] rays from the observer
 * towards the cells of the border of a square of half side [half] (so a pixel finds its ray without trigonometry),
 * sampled at the distances [distancesM]; [runningMax] holds, ray after ray, the highest obstacle slope
 * `(z − drop − eye) / d` up to and including each sample (−∞ before any known elevation).
 */
class PolarViewshed(
    val latitude: Double,
    val longitude: Double,
    val eyeAltitudeM: Double,
    val eye: Eye,
    val observerHeightM: Double,
    val targetHeightM: Double,
    val radiusM: Double,
    val refraction: Refraction,
    val half: Int,
    val distancesM: DoubleArray,
    val runningMax: FloatArray,
    /** Whether an elevation was missing on some ray. */
    val anyMissing: Boolean,
) {
    val rays: Int get() = 8 * half

    /** Clearance in metres of a target standing on [groundM] at the offset ([eastM], [northM]); NaN beyond the radius. */
    fun clearance(
        eastM: Double,
        northM: Double,
        groundM: Double,
    ): Double {
        val out = DoubleArray(1)
        Viewshed.clearancesReference(
            floatArrayOf(groundM.toFloat()),
            1,
            eastM,
            northM,
            1.0,
            half,
            distancesM,
            runningMax,
            eyeAltitudeM,
            targetHeightM,
            dropCoefficient(),
            radiusM,
            out,
        )
        return out[0]
    }

    fun dropCoefficient(): Double = (1.0 - refraction.k) / (2.0 * ReliefMath.EARTH_RADIUS_M)
}

/**
 * The directions a viewshed looks in, from [fromDeg] to [toDeg] clockwise, azimuths from the north (both included;
 * across the north when [fromDeg] > [toDeg], e.g. 350 to 10). For a source whose effect is wanted only on one side,
 * such as an antenna far from the area shown (layers, P41): the other rays are not read at all.
 */
data class Sector(
    val fromDeg: Double,
    val toDeg: Double,
) {
    /** Whether [azimuthDeg] is inside, widened by [marginDeg] on each side. */
    fun contains(
        azimuthDeg: Double,
        marginDeg: Double = 0.0,
    ): Boolean {
        val width = ((toDeg - fromDeg) % 360.0 + 360.0) % 360.0
        if (width + 2 * marginDeg >= 360.0) return true
        val offset = ((azimuthDeg - (fromDeg - marginDeg)) % 360.0 + 360.0) % 360.0
        return offset <= width + 2 * marginDeg
    }
}

/** The viewshed of a point (spec § 7.1) and its cut into map tiles (§ 7.1, P41.5.2). */
object Viewshed {
    /** Near the eye, the ground every metre up to this distance: a few decimetres there decide what is seen far away. */
    const val NEAR_M = 100.0
    const val NEAR_STEP_M = 1.0

    /** What one looks for: a person (1.7 m, question 5 a) or the ground. */
    const val PERSON_M = 1.7
    const val GROUND_M = 0.0

    val RADII_M = doubleArrayOf(2_000.0, 5_000.0, 10_000.0, 20_000.0)
    const val DEFAULT_RADIUS_M = 5_000.0

    /** The sample distances: every metre up to [NEAR_M], then one per pixel of each band, up to [radiusM]. */
    fun schedule(
        lat: Double,
        radiusM: Double,
        bands: DistanceBands = DistanceBands.VIEW,
    ): Pair<DoubleArray, IntArray> {
        val ds = ArrayList<Double>()
        val zs = ArrayList<Int>()
        var d = NEAR_STEP_M
        while (d <= NEAR_M) {
            ds += d
            zs += bands.zooms[0]
            d += NEAR_STEP_M
        }
        d = NEAR_M
        for (i in bands.limitsM.indices) {
            val step = ReliefMath.metresPerPixel(lat, bands.zooms[i])
            val limit = min(bands.limitsM[i], radiusM)
            while (d + step <= limit) {
                d += step
                ds += d
                zs += bands.zooms[i]
            }
            if (bands.limitsM[i] >= radiusM) break
        }
        return ds.toDoubleArray() to zs.toIntArray()
    }

    /** Half side of the square of rays: no gap of one pixel at the edge of any band up to [radiusM]. */
    fun halfSide(
        lat: Double,
        radiusM: Double,
        bands: DistanceBands = DistanceBands.VIEW,
    ): Int {
        var rays = 8.0
        for (i in bands.limitsM.indices) {
            val edge = min(bands.limitsM[i], radiusM)
            rays = max(rays, 2 * PI * edge / ReliefMath.metresPerPixel(lat, bands.zooms[i]))
            if (bands.limitsM[i] >= radiusM) break
        }
        return ceil(rays / 8.0).toInt()
    }

    fun compute(
        relief: ReliefGrid,
        lat: Double,
        lon: Double,
        knownAltitudeM: Double? = null,
        knownSource: AltitudeSource = AltitudeSource.WAYPOINT,
        observerHeightM: Double = Horizon.DEFAULT_EYE_M,
        targetHeightM: Double = PERSON_M,
        radiusM: Double = DEFAULT_RADIUS_M,
        refraction: Refraction = Refraction.LIGHT,
        bands: DistanceBands = DistanceBands.VIEW,
        /**
         * Only the rays of these directions are read; the others see nothing (every point there is hidden). `null`,
         * the default: all around, as « Vue d'ici ».
         */
        sector: Sector? = null,
    ): PolarViewshed {
        val eye = Eye.of(relief.elevation(lat, lon), knownAltitudeM, knownSource)
        val h0 = eye.baseM + observerHeightM
        val (ds, zs) = schedule(lat, radiusM, bands)
        val half = halfSide(lat, radiusM, bands)
        val rays = 8 * half
        val samples = ds.size
        val elevations = FloatArray(rays * samples)
        val origins = HashMap<Int, DoubleArray>()
        for (z in zs.distinct()) {
            origins[z] =
                doubleArrayOf(ReliefMath.pixelX(lon, z), ReliefMath.pixelY(lat, z), ReliefMath.metresPerPixel(lat, z))
        }
        var missing = false
        // A ray covers 360 / rays degrees: one ray of margin, so that the edge of the sector is computed too.
        val margin = 360.0 / rays
        for (r in 0 until rays) {
            val (pe, pn) = perimeter(r, half)
            if (sector != null && !sector.contains(Math.toDegrees(atan2(pe, pn)), margin)) {
                // Outside the sector: an endless wall at the first sample, the same input for Kotlin and Rust.
                elevations.fill(Float.POSITIVE_INFINITY, r * samples, (r + 1) * samples)
                continue
            }
            val norm = sqrt(pe * pe + pn * pn)
            val ue = pe / norm
            val un = pn / norm
            for (s in 0 until samples) {
                val o = origins.getValue(zs[s])
                val v = relief.sample(zs[s], o[0] + ue * ds[s] / o[2], o[1] - un * ds[s] / o[2]).toFloat()
                if (v.isNaN()) missing = true
                elevations[r * samples + s] = v
            }
        }
        val drops = DoubleArray(samples) { ReliefMath.curvatureDrop(ds[it], refraction) }
        val runningMax = FloatArray(rays * samples)
        rays(elevations, rays, samples, ds, drops, h0, runningMax)
        return PolarViewshed(
            lat,
            lon,
            h0,
            eye,
            observerHeightM,
            targetHeightM,
            radiusM,
            refraction,
            half,
            ds,
            runningMax,
            missing || h0.isNaN(),
        )
    }

    /** The cell of the border of the square of half side [half] that ray [r] points to: (east, north). */
    fun perimeter(
        r: Int,
        half: Int,
    ): Pair<Double, Double> {
        val m = half
        return when (r / (2 * m)) {
            0 -> m.toDouble() to (r - m).toDouble()
            1 -> (m - (r - 2 * m)).toDouble() to m.toDouble()
            2 -> -m.toDouble() to (m - (r - 4 * m)).toDouble()
            else -> ((r - 6 * m) - m).toDouble() to -m.toDouble()
        }
    }

    /** The ray of the offset ([e], [n]): a division and a rounding, no trigonometry; −1 at the observer. */
    fun rayOf(
        e: Double,
        n: Double,
        half: Int,
    ): Int {
        val m = half.toDouble()
        val ae = abs(e)
        val an = abs(n)
        if (ae == 0.0 && an == 0.0) return -1
        val total = 8 * half
        val index =
            if (ae >= an) {
                if (e > 0.0) {
                    floor(n * m / ae + 0.5).toInt() + half
                } else {
                    4 * half + half - floor(n * m / ae + 0.5).toInt()
                }
            } else {
                if (n > 0.0) {
                    2 * half + half - floor(e * m / an + 0.5).toInt()
                } else {
                    6 * half + floor(e * m / an + 0.5).toInt() + half
                }
            }
        return ((index % total) + total) % total
    }

    /** [raysReference], by the native engine when it is there. */
    fun rays(
        elevations: FloatArray,
        rays: Int,
        samples: Int,
        distances: DoubleArray,
        drops: DoubleArray,
        eyeAltitude: Double,
        out: FloatArray,
    ) {
        val accelerator = Compute.accelerator
        if (accelerator != null &&
            accelerator.viewshedRays(elevations, rays, samples, distances, drops, eyeAltitude, out)
        ) {
            return
        }
        raysReference(elevations, rays, samples, distances, drops, eyeAltitude, out)
    }

    /**
     * Along each ray, the running maximum of the obstacle slopes `(z − drop − eye) / d`, inclusive. A NaN elevation
     * never stops a ray.
     */
    fun raysReference(
        elevations: FloatArray,
        rays: Int,
        samples: Int,
        distances: DoubleArray,
        drops: DoubleArray,
        eyeAltitude: Double,
        out: FloatArray,
    ) {
        for (r in 0 until rays) {
            var best = Double.NEGATIVE_INFINITY
            for (s in 0 until samples) {
                val z = elevations[r * samples + s].toDouble()
                if (!z.isNaN()) {
                    val slope = (z - drops[s] - eyeAltitude) / distances[s]
                    if (slope > best) best = slope
                }
                out[r * samples + s] = best.toFloat()
            }
        }
    }

    /** [clearancesReference], by the native engine when it is there. */
    fun clearances(
        grounds: FloatArray,
        size: Int,
        east0: Double,
        north0: Double,
        pixelM: Double,
        polar: PolarViewshed,
        out: DoubleArray,
    ) {
        val accelerator = Compute.accelerator
        val coefficient = polar.dropCoefficient()
        if (accelerator != null &&
            accelerator.viewshedClearances(
                grounds,
                size,
                east0,
                north0,
                pixelM,
                polar.half,
                polar.distancesM,
                polar.runningMax,
                polar.eyeAltitudeM,
                polar.targetHeightM,
                coefficient,
                polar.radiusM,
                out,
            )
        ) {
            return
        }
        clearancesReference(
            grounds,
            size,
            east0,
            north0,
            pixelM,
            polar.half,
            polar.distancesM,
            polar.runningMax,
            polar.eyeAltitudeM,
            polar.targetHeightM,
            coefficient,
            polar.radiusM,
            out,
        )
    }

    /**
     * The clearance in metres of a target [target] metres above each pixel of a [size] × [size] grid (ground
     * [grounds]), pixel (i, j) at (east, north) = ([east0] + j × [pixelM], [north0] − i × [pixelM]) from the observer:
     * ≥ 0 visible with that margin, < 0 hidden by that much; NaN beyond [radius] or where the ground is unknown;
     * +∞ when nothing stands in the way (at the observer).
     */
    fun clearancesReference(
        grounds: FloatArray,
        size: Int,
        east0: Double,
        north0: Double,
        pixelM: Double,
        half: Int,
        distances: DoubleArray,
        runningMax: FloatArray,
        eyeAltitude: Double,
        target: Double,
        dropCoefficient: Double,
        radius: Double,
        out: DoubleArray,
    ) {
        val samples = distances.size
        if (eyeAltitude.isNaN()) {
            out.fill(Double.NaN, 0, size * size)
            return
        }
        for (i in 0 until size) {
            val n = north0 - i * pixelM
            for (j in 0 until size) {
                val e = east0 + j * pixelM
                val ground = grounds[i * size + j].toDouble()
                val d = sqrt(e * e + n * n)
                if (d > radius || ground.isNaN()) {
                    out[i * size + j] = Double.NaN
                    continue
                }
                val ray = rayOf(e, n, half)
                // The last sample strictly before the target.
                var lo = 0
                var hi = samples
                while (lo < hi) {
                    val mid = (lo + hi) ushr 1
                    if (distances[mid] < d) lo = mid + 1 else hi = mid
                }
                val index = lo - 1
                val obstacle =
                    if (index >= 0 &&
                        ray >= 0
                    ) {
                        runningMax[ray * samples + index].toDouble()
                    } else {
                        Double.NEGATIVE_INFINITY
                    }
                val safe = if (d < 1.0) 1.0 else d
                val targetSlope = (ground + target - safe * safe * dropCoefficient - eyeAltitude) / safe
                out[i * size + j] =
                    if (obstacle ==
                        Double.NEGATIVE_INFINITY
                    ) {
                        Double.POSITIVE_INFINITY
                    } else {
                        (targetSlope - obstacle) * safe
                    }
            }
        }
    }

    /** Teal of the visible (question 4 a), at 40 %. */
    const val VISIBLE_ARGB = (102 shl 24) or 0x14918C

    /** The colours of a clearance grid: the visible in teal, the hidden left as it is. */
    fun colours(clearances: DoubleArray): IntArray =
        IntArray(clearances.size) {
            if (clearances[it] >=
                0.0
            ) {
                VISIBLE_ARGB
            } else {
                0
            }
        }

    /** The share of the disc that is visible, from clearances of pixels inside it. */
    fun visibleShare(clearances: DoubleArray): Double {
        var inside = 0
        var seen = 0
        for (c in clearances) {
            if (c.isNaN()) continue
            inside++
            if (c >= 0.0) seen++
        }
        return if (inside == 0) 0.0 else seen.toDouble() / inside
    }
}
