package fr.toolmap.weather

import fr.toolmap.core.altitude.Atmosphere
import fr.toolmap.core.weather.PressurePoint
import fr.toolmap.core.weather.WeatherState
import fr.toolmap.data.weather.WeatherStatus
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * The story of the previews (`docs/specs/barometer-weather.md` § 9), made simple: the sea-level pressure steady, then
 * down by 4,4 hPa in 3 hours to 1010 hPa at 06:30 on 9 December 2026, when the barometer reads 763,38 hPa at 2300 m;
 * the alert at 04:25. A point every 10 minutes, at rest.
 */
internal object WeatherStory {
    val zone: ZoneId = ZoneId.of("Europe/Paris")

    /** The minute (since 1970 UTC) of a time of December 2026 in Paris. */
    fun minute(
        day: Int,
        hour: Int,
        minute: Int,
    ): Long =
        LocalDateTime
            .of(2026, 12, day, hour, minute)
            .atZone(zone)
            .toEpochSecond() / SECONDS_PER_MINUTE

    val end = minute(9, 6, 30)
    val alert = minute(9, 4, 25)
    const val READ_HPA = 763.38
    const val ALTITUDE_METERS = 2300.0
    val seaLevelEnd = Atmosphere.seaLevelHpa(READ_HPA, ALTITUDE_METERS)

    /** The last [hours] hours up to [end]: steady, then a straight drop over the last 4 hours, 4,4 hPa in 3 hours. */
    fun points(hours: Int = 24): List<PressurePoint> =
        (end - hours * MINUTES_PER_HOUR..end step STEP_MINUTES).map { m ->
            val before = minOf((end - m).toDouble(), DROP_MINUTES)
            val seaLevel = seaLevelEnd + DROP_HPA / SPAN_MINUTES * before
            PressurePoint(m, seaLevel, READ_HPA * seaLevel / seaLevelEnd, WeatherState.REST)
        }

    /** The history of the last [hours] hours; the alert only when the history holds the 3 h 15 min it needs. */
    fun status(hours: Int = 24): WeatherStatus =
        WeatherStatus(
            loaded = true,
            points = points(hours),
            seaLevelHpa = seaLevelEnd,
            lastAlertMinute = alert.takeIf { end - hours * MINUTES_PER_HOUR <= it - ALERT_HISTORY_MINUTES },
        )

    private const val SECONDS_PER_MINUTE = 60L
    private const val MINUTES_PER_HOUR = 60L
    private const val STEP_MINUTES = 10L
    private const val DROP_MINUTES = 240.0
    private const val DROP_HPA = 4.4
    private const val SPAN_MINUTES = 180.0
    private const val ALERT_HISTORY_MINUTES = 195L
}
