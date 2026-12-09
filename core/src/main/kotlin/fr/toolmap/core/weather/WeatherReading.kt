package fr.toolmap.core.weather

import fr.toolmap.core.altitude.Atmosphere

/**
 * What the « Pression » row of the positioning panel and the « Baromètre » screen say of the last measure (P41.3.5,
 * `docs/specs/barometer-weather.md` § 9.1, § 9.2): when, the sea-level pressure, the pressure read and the altitude it
 * stands for, what the phone was doing, and the 3-hour tendency with its word for the alert threshold.
 */
data class WeatherReading(
    /** Minutes since 1970-01-01 UTC. */
    val minute: Long,
    val seaLevelHpa: Double,
    /** The pressure the barometer read, in hPa, and the altitude where it gives [seaLevelHpa]. */
    val pressureHpa: Double?,
    val altitudeMeters: Double?,
    val state: WeatherState,
    /** `null` before 3 hours of measures (« Tendance après 3 h de mesures »). */
    val tendency: Tendency?,
) {
    /** The tendency is a drop that reaches the alert threshold: written in red, on the red pill. */
    val falling: Boolean get() = tendency?.word == TendencyWord.FALLING_FAST

    companion object {
        /** The last point of [points] (oldest first) that has a sea-level pressure; `null`: no measure yet. */
        fun of(
            points: List<PressurePoint>,
            thresholdHpa: Double,
        ): WeatherReading? {
            val last = points.lastOrNull { it.seaLevelHpa != null } ?: return null
            val seaLevel = last.seaLevelHpa ?: return null
            val pressure = last.pressureHpa
            return WeatherReading(
                minute = last.minute,
                seaLevelHpa = seaLevel,
                pressureHpa = pressure,
                altitudeMeters = pressure?.let { Atmosphere.altitudeMeters(it, seaLevel) },
                state = last.state,
                tendency = PressureTendency.at(points, last.minute, DropAlert.clampThreshold(thresholdHpa)),
            )
        }
    }
}
