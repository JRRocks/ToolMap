package fr.toolmap.core.sun

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/** Where the sun is, seen from a point: [elevationDeg] is apparent (refraction included), [azimuthDeg] from north, clockwise. */
data class SunPosition(
    val elevationDeg: Double,
    val azimuthDeg: Double,
)

/**
 * The sun, offline (P41.4.1, `docs/specs/relief-soleil-vue.md` § 3): NOAA's formulas, those of the Library's
 * `astro-soleil-lune` SolarCalculator (julian century, mean longitude, anomaly, equation of centre, obliquity,
 * declination, equation of time), extended to any instant, with NOAA's atmospheric refraction; events are found by
 * iterating with the declination at the estimated instant ([SunDay]).
 */
object Sun {
    private const val DEG = PI / 180.0
    private const val DAY_MS = 86_400_000.0

    /** The sun at [epochMs] (UTC) from ([lat], [lon]) in degrees; elevation apparent. */
    fun position(
        epochMs: Long,
        lat: Double,
        lon: Double,
    ): SunPosition {
        val geometric = geometricPosition(epochMs, lat, lon)
        return SunPosition(geometric.elevationDeg + refractionDeg(geometric.elevationDeg), geometric.azimuthDeg)
    }

    /** As [position], without refraction: the geometric elevation of the sun's centre. */
    fun geometricPosition(
        epochMs: Long,
        lat: Double,
        lon: Double,
    ): SunPosition {
        val t = julianCenturies(epochMs.toDouble())
        val dec = declinationDeg(t) * DEG
        val minutes = ((epochMs / 60_000.0) % 1440.0 + 1440.0) % 1440.0
        val trueSolarTime = minutes + equationOfTimeMin(t) + 4.0 * lon
        val hourAngle = (trueSolarTime / 4.0 - 180.0) * DEG
        val phi = lat * DEG
        val cosZenith = (sin(phi) * sin(dec) + cos(phi) * cos(dec) * cos(hourAngle)).coerceIn(-1.0, 1.0)
        val elevation = 90.0 - acos(cosZenith) / DEG
        var azimuth = atan2(sin(hourAngle), cos(hourAngle) * sin(phi) - tan(dec) * cos(phi)) / DEG + 180.0
        azimuth %= 360.0
        if (azimuth < 0) azimuth += 360.0
        return SunPosition(elevation, azimuth)
    }

    /** NOAA's atmospheric refraction (degrees) for a geometric elevation; none above 85°. */
    fun refractionDeg(geometricElevationDeg: Double): Double {
        val e = geometricElevationDeg
        if (e > 85.0) return 0.0
        val te = tan(e * DEG)
        val arcSeconds =
            when {
                e > 5.0 -> 58.1 / te - 0.07 / (te * te * te) + 0.000086 / (te * te * te * te * te)
                e > -0.575 -> 1735.0 + e * (-518.2 + e * (103.4 + e * (-12.79 + e * 0.711)))
                else -> -20.772 / te
            }
        return arcSeconds / 3600.0
    }

    /** Solar noon (epoch ms) nearest to [nearMs], for the longitude [lon]. */
    internal fun noonNear(
        nearMs: Long,
        lon: Double,
    ): Double {
        var noon = nearMs.toDouble()
        repeat(2) {
            val t = julianCenturies(noon)
            val utcMidnight = floor(nearMs / DAY_MS) * DAY_MS
            var candidate = utcMidnight + (720.0 - 4.0 * lon - equationOfTimeMin(t)) * 60_000.0
            while (candidate - nearMs > DAY_MS / 2) candidate -= DAY_MS
            while (nearMs - candidate > DAY_MS / 2) candidate += DAY_MS
            noon = candidate
        }
        return noon
    }

    /**
     * The instant when the geometric elevation of the sun's centre is [h0Deg], before ([rising]) or after the solar
     * noon [noonMs]; four passes with the declination at the estimate. `null` when it does not happen that day.
     */
    internal fun eventNear(
        noonMs: Double,
        lat: Double,
        h0Deg: Double,
        rising: Boolean,
    ): Double? {
        val phi = lat * DEG
        val eqtAtNoon = equationOfTimeMin(julianCenturies(noonMs))
        var estimate = noonMs
        repeat(4) {
            val t = julianCenturies(estimate)
            val dec = declinationDeg(t) * DEG
            val cosH = (sin(h0Deg * DEG) - sin(phi) * sin(dec)) / (cos(phi) * cos(dec))
            if (cosH > 1.0 || cosH < -1.0) return null
            val hourAngleDeg = acos(cosH) / DEG
            // The noon of the estimate moves a little with the equation of time.
            val noonHere = noonMs + (eqtAtNoon - equationOfTimeMin(t)) * 60_000.0
            estimate = noonHere + (if (rising) -1.0 else 1.0) * hourAngleDeg * 4.0 * 60_000.0
        }
        return estimate
    }

    internal fun declinationDeg(t: Double): Double =
        asin(sin(obliquityDeg(t) * DEG) * sin(apparentLongitudeDeg(t) * DEG)) / DEG

    private fun julianCenturies(epochMs: Double): Double = (epochMs / DAY_MS + 2440587.5 - 2451545.0) / 36525.0

    private fun meanLongitudeDeg(t: Double): Double {
        val l0 = (280.46646 + t * (36000.76983 + t * 0.0003032)) % 360.0
        return if (l0 < 0) l0 + 360.0 else l0
    }

    private fun meanAnomalyDeg(t: Double): Double = 357.52911 + t * (35999.05029 - 0.0001537 * t)

    private fun eccentricity(t: Double): Double = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)

    private fun equationOfCentreDeg(t: Double): Double {
        val m = meanAnomalyDeg(t) * DEG
        return sin(m) * (1.914602 - t * (0.004817 + 0.000014 * t)) +
            sin(2 * m) * (0.019993 - 0.000101 * t) +
            sin(3 * m) * 0.000289
    }

    private fun apparentLongitudeDeg(t: Double): Double {
        val omega = 125.04 - 1934.136 * t
        return meanLongitudeDeg(t) + equationOfCentreDeg(t) - 0.00569 - 0.00478 * sin(omega * DEG)
    }

    private fun obliquityDeg(t: Double): Double {
        val seconds = 21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))
        val e0 = 23.0 + (26.0 + seconds / 60.0) / 60.0
        val omega = 125.04 - 1934.136 * t
        return e0 + 0.00256 * cos(omega * DEG)
    }

    /** Equation of time in minutes. */
    private fun equationOfTimeMin(t: Double): Double {
        val eps = obliquityDeg(t) * DEG
        val l0 = meanLongitudeDeg(t) * DEG
        val e = eccentricity(t)
        val m = meanAnomalyDeg(t) * DEG
        val y = tan(eps / 2.0).let { it * it }
        val et =
            y * sin(2 * l0) - 2 * e * sin(m) + 4 * e * y * sin(m) * cos(2 * l0) -
                0.5 * y * y * sin(4 * l0) - 1.25 * e * e * sin(2 * m)
        return et / DEG * 4.0
    }
}
