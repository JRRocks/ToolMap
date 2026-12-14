package fr.toolmap.core.sun

import kotlin.math.roundToLong

/**
 * The sun events of one local day (P41.4.1, `docs/specs/relief-soleil-vue.md` § 3.2), epoch milliseconds (UTC);
 * `null` when the event does not happen that day (polar day or night). Thresholds bear on the geometric elevation of
 * the sun's centre; sunrise and sunset use −0.833° (upper limb, standard refraction).
 */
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
    /** End of the morning blue hour (−4°); it starts at [civilDawn]. */
    val blueHourEnd: Long?,
    /** Start of the evening blue hour (−4°); it ends at [civilDusk]. */
    val blueHourStart: Long?,
    /** End of the morning golden hour (+6°); it starts at [blueHourEnd]. */
    val goldenHourEnd: Long?,
    /** Start of the evening golden hour (+6°); it ends at [blueHourStart]. */
    val goldenHourStart: Long?,
    val polar: Polar,
) {
    enum class Polar { NONE, DAY, NIGHT }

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
                rising: Boolean,
            ): Long? = Sun.eventNear(noon, lat, h0, rising)?.roundToLong()
            val noonMs = noon.roundToLong()
            val sunrise = at(SUNRISE_DEG, true)
            val sunset = at(SUNRISE_DEG, false)
            val polar =
                when {
                    sunrise != null || sunset != null -> Polar.NONE
                    Sun.geometricPosition(noonMs, lat, lon).elevationDeg > SUNRISE_DEG -> Polar.DAY
                    else -> Polar.NIGHT
                }
            return SunDay(
                noon = noonMs,
                noonElevationDeg = Sun.position(noonMs, lat, lon).elevationDeg,
                sunrise = sunrise,
                sunset = sunset,
                civilDawn = at(CIVIL_DEG, true),
                civilDusk = at(CIVIL_DEG, false),
                nauticalDawn = at(NAUTICAL_DEG, true),
                nauticalDusk = at(NAUTICAL_DEG, false),
                astronomicalDawn = at(ASTRONOMICAL_DEG, true),
                astronomicalDusk = at(ASTRONOMICAL_DEG, false),
                blueHourEnd = at(BLUE_END_DEG, true),
                blueHourStart = at(BLUE_END_DEG, false),
                goldenHourEnd = at(GOLDEN_END_DEG, true),
                goldenHourStart = at(GOLDEN_END_DEG, false),
                polar = polar,
            )
        }
    }
}
