package fr.toolmap.core.sun

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/** Where the sun stands: [elevationDeg] apparent (refraction included), [azimuthDeg] from north, clockwise. */
data class SunPosition(
    val elevationDeg: Double,
    val azimuthDeg: Double,
)

/**
 * The sun by the NOAA formulas of the Library's `astro-soleil-lune` (docs/specs/relief-soleil-vue.md § 3, posed
 * here by P41.6 because it came first: same interface as the relief specification, ADR-191).
 */
object Sun {
    private const val MILLIS_PER_DAY = 86_400_000.0
    private const val MILLIS_PER_DEGREE_OF_HOUR = 240_000.0

    /** Declination (degrees) and equation of time (minutes) at [epochMs]. */
    internal class Orbit(
        val declinationDeg: Double,
        val equationOfTimeMinutes: Double,
    )

    internal fun orbit(epochMs: Long): Orbit {
        val jd = epochMs / MILLIS_PER_DAY + 2_440_587.5
        val t = (jd - 2_451_545.0) / 36_525.0
        val l0 = mod360(280.46646 + t * (36_000.76983 + t * 0.0003032))
        val m = 357.52911 + t * (35_999.05029 - 0.0001537 * t)
        val e = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)
        val mr = rad(m)
        val c =
            sin(mr) * (1.914602 - t * (0.004817 + 0.000014 * t)) + sin(2 * mr) * (0.019993 - 0.000101 * t) +
                sin(3 * mr) * 0.000289
        val trueLong = l0 + c
        val omega = 125.04 - 1934.136 * t
        val lambda = trueLong - 0.00569 - 0.00478 * sin(rad(omega))
        val eps0 = 23 + (26 + (21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))) / 60) / 60
        val eps = eps0 + 0.00256 * cos(rad(omega))
        val decl = deg(asin(sin(rad(eps)) * sin(rad(lambda))))
        val y = tan(rad(eps) / 2).let { it * it }
        val l0r = rad(l0)
        val eot =
            4 *
                deg(
                    y * sin(2 * l0r) - 2 * e * sin(mr) + 4 * e * y * sin(mr) * cos(2 * l0r) -
                        0.5 * y * y * sin(4 * l0r) - 1.25 * e * e * sin(2 * mr),
                )
        return Orbit(decl, eot)
    }

    /** Hour angle (degrees, −180..180, positive in the afternoon) at [epochMs] and longitude [lon]. */
    internal fun hourAngle(
        epochMs: Long,
        lon: Double,
        orbit: Orbit = orbit(epochMs),
    ): Double {
        val utcMinutes = (epochMs - floor(epochMs / MILLIS_PER_DAY) * MILLIS_PER_DAY) / 60_000.0
        val trueSolar = utcMinutes + orbit.equationOfTimeMinutes + 4 * lon
        return wrap180(trueSolar / 4 - 180)
    }

    /** Geometric elevation of the sun's center, without refraction. */
    internal fun geometricElevation(
        epochMs: Long,
        lat: Double,
        lon: Double,
    ): Double {
        val o = orbit(epochMs)
        val h = rad(hourAngle(epochMs, lon, o))
        val phi = rad(lat)
        val d = rad(o.declinationDeg)
        val cosZenith = (sin(phi) * sin(d) + cos(phi) * cos(d) * cos(h)).coerceIn(-1.0, 1.0)
        return 90 - deg(acos(cosZenith))
    }

    fun position(
        epochMs: Long,
        lat: Double,
        lon: Double,
    ): SunPosition {
        val o = orbit(epochMs)
        val h = rad(hourAngle(epochMs, lon, o))
        val phi = rad(lat)
        val d = rad(o.declinationDeg)
        val cosZenith = (sin(phi) * sin(d) + cos(phi) * cos(d) * cos(h)).coerceIn(-1.0, 1.0)
        val elevation = 90 - deg(acos(cosZenith))
        val azimuth = mod360(deg(atan2(sin(h), cos(h) * sin(phi) - tan(d) * cos(phi))) + 180)
        return SunPosition(elevation + refractionDeg(elevation), azimuth)
    }

    /** NOAA atmospheric refraction (degrees) for a geometric elevation; none above 85°. */
    fun refractionDeg(geometricElevationDeg: Double): Double {
        val e = geometricElevationDeg
        if (e > 85.0) return 0.0
        val te = tan(rad(e))
        val seconds =
            when {
                e > 5.0 -> 58.1 / te - 0.07 / (te * te * te) + 0.000086 / (te * te * te * te * te)
                e > -0.575 -> 1735.0 + e * (-518.2 + e * (103.4 + e * (-12.79 + e * 0.711)))
                else -> -20.774 / te
            }
        return seconds / 3600.0
    }

    /** Solar noon (hour angle 0) nearest to [aroundMs]. */
    internal fun noonNear(
        aroundMs: Long,
        lon: Double,
    ): Long {
        var t = aroundMs
        repeat(PASSES) { t -= Math.round(hourAngle(t, lon) * MILLIS_PER_DEGREE_OF_HOUR) }
        return t
    }

    /**
     * When the sun's center reaches the geometric elevation [h0Deg] on the morning ([evening] false) or the evening
     * of the day whose solar noon is [noonMs]; `null` when it does not (polar day or night).
     */
    internal fun crossing(
        noonMs: Long,
        lat: Double,
        lon: Double,
        h0Deg: Double,
        evening: Boolean,
    ): Long? {
        var t = noonMs + (if (evening) 1 else -1) * 6 * 3_600_000L
        repeat(PASSES) {
            val o = orbit(t)
            val phi = rad(lat)
            val d = rad(o.declinationDeg)
            val cosH0 = (sin(rad(h0Deg)) - sin(phi) * sin(d)) / (cos(phi) * cos(d))
            if (abs(cosH0) > 1.0) return null
            val target = deg(acos(cosH0)) * if (evening) 1 else -1
            t += Math.round(wrap180(target - hourAngle(t, lon, o)) * MILLIS_PER_DEGREE_OF_HOUR)
        }
        return t
    }

    private const val PASSES = 4

    private fun rad(d: Double) = Math.toRadians(d)

    private fun deg(r: Double) = Math.toDegrees(r)

    private fun mod360(d: Double) = ((d % 360) + 360) % 360

    private fun wrap180(d: Double): Double {
        val m = mod360(d)
        return if (m > 180) m - 360 else m
    }
}

/** Whether the sun stays above (DAY) or below (NIGHT) the sunrise height all day. */
enum class Polar { NONE, DAY, NIGHT }

/** The sun events of one local day; `null` when the event does not happen that day (polar day or night). */
class SunDay(
    val noon: Long,
    val noonElevationDeg: Double,
    val sunrise: Long?,
    val sunset: Long?,
    val civilDawn: Long?,
    val civilDusk: Long?,
    val nauticalDawn: Long?,
    val nauticalDusk: Long?,
    val astronomicalDawn: Long?,
    val astronomicalDusk: Long?,
    val blueHourEnd: Long?,
    val blueHourStart: Long?,
    val goldenHourEnd: Long?,
    val goldenHourStart: Long?,
    val polar: Polar,
) {
    companion object {
        const val SUNRISE_DEG = -0.833
        const val CIVIL_DEG = -6.0
        const val NAUTICAL_DEG = -12.0
        const val ASTRONOMICAL_DEG = -18.0
        const val BLUE_END_DEG = -4.0
        const val GOLDEN_END_DEG = 6.0

        /** [dayStartMs]: local midnight of the day in the phone's time zone. */
        fun of(
            dayStartMs: Long,
            lat: Double,
            lon: Double,
        ): SunDay {
            val noon = Sun.noonNear(dayStartMs + 12 * 3_600_000L, lon)

            fun at(
                h0: Double,
                evening: Boolean,
            ) = Sun.crossing(noon, lat, lon, h0, evening)
            val sunrise = at(SUNRISE_DEG, false)
            val polar =
                when {
                    sunrise != null -> Polar.NONE
                    Sun.geometricElevation(noon, lat, lon) > SUNRISE_DEG -> Polar.DAY
                    else -> Polar.NIGHT
                }
            return SunDay(
                noon = noon,
                noonElevationDeg = Sun.position(noon, lat, lon).elevationDeg,
                sunrise = sunrise,
                sunset = at(SUNRISE_DEG, true),
                civilDawn = at(CIVIL_DEG, false),
                civilDusk = at(CIVIL_DEG, true),
                nauticalDawn = at(NAUTICAL_DEG, false),
                nauticalDusk = at(NAUTICAL_DEG, true),
                astronomicalDawn = at(ASTRONOMICAL_DEG, false),
                astronomicalDusk = at(ASTRONOMICAL_DEG, true),
                blueHourEnd = at(BLUE_END_DEG, false),
                blueHourStart = at(BLUE_END_DEG, true),
                goldenHourEnd = at(GOLDEN_END_DEG, false),
                goldenHourStart = at(GOLDEN_END_DEG, true),
                polar = polar,
            )
        }
    }
}
