package fr.toolmap.core.weather

import fr.toolmap.core.altitude.ReferenceResult
import fr.toolmap.core.record.Fix

/** What a measure brought to the history. */
data class WeatherUpdate(
    /** The new point, to append to the file. */
    val point: PressurePoint,
    /** The 3-hour tendency at that point, when it can be told. */
    val tendency: Tendency?,
    /** Whether the drop alert fires with this point (one per episode). */
    val alert: Boolean,
)

/**
 * The weather barometer, its history and its alert together (P41.3, `docs/specs/barometer-weather.md` § 4 to § 6):
 * each measure goes to the [WeatherBarometer]; a new point goes to the history (72 h), gives the 3-hour tendency
 * ([PressureTendency]) and, when the alert is on (its threshold given), may fire it ([DropAlert], once per episode).
 *
 * Pure: the files, the sensors, the alarms and the clock are the caller's (`WeatherService` of `:data`), which keeps
 * [snapshot] and the new points between two measures of the watch. Not thread-safe: the caller serialises the calls.
 */
class WeatherMonitor(
    config: WeatherConfig = WeatherConfig(),
    snapshot: WeatherSnapshot? = null,
    points: List<PressurePoint> = emptyList(),
) {
    private val barometer = WeatherBarometer(config, snapshot)
    private val history = PressureHistory(points)
    private val alert = DropAlert(snapshot?.alertArmed ?: true, snapshot?.lastAlertMinute)

    /** The points of the history, oldest first. */
    val points: List<PressurePoint> get() = history.points

    /** The sea-level pressure of the weather filter, in hPa, once calibrated. */
    val seaLevelHpa: Double? get() = barometer.seaLevelHpa

    /** The minute of the last drop alert (the bell of the curve), `null` before any. */
    val lastAlertMinute: Long? get() = alert.lastAlertMinute

    /** Whether the next drop may alert: not until the pressure has risen again after an alert (spec § 6.3). */
    val alertArmed: Boolean get() = alert.armed

    /** The state at [timeMillis] ([WeatherBarometer.state]). */
    fun state(timeMillis: Long): WeatherState = barometer.state(timeMillis)

    /** Positions are listened to again from [timeMillis] ([WeatherBarometer.onListening]). */
    fun onListening(timeMillis: Long) = barometer.onListening(timeMillis)

    /** A reading of the sensor while positions are listened to; [alertThresholdHpa] `null` when the alert is off. */
    fun onPressure(
        hpa: Double,
        timeMillis: Long,
        alertThresholdHpa: Double?,
    ): WeatherUpdate? = take(barometer.onPressure(hpa, timeMillis), alertThresholdHpa)

    /** A position, the pressure being read alongside. */
    fun onFix(
        fix: Fix,
        timeMillis: Long,
        alertThresholdHpa: Double?,
    ): WeatherUpdate? = take(barometer.onFix(fix, timeMillis), alertThresholdHpa)

    /** The altitude of the elevation model at the position. */
    fun onTerrain(
        altitudeMeters: Double,
        timeMillis: Long,
    ): ReferenceResult = barometer.onTerrain(altitudeMeters, timeMillis)

    /** A measure of the watch, GPS off ([WeatherBarometer.onWatchMeasure]). */
    fun onWatchMeasure(
        hpa: Double,
        moved: Boolean?,
        timeMillis: Long,
        alertThresholdHpa: Double?,
    ): WeatherUpdate? = take(barometer.onWatchMeasure(hpa, moved, timeMillis), alertThresholdHpa)

    /**
     * A point made elsewhere, taken as a measure's would be (tendency, alert): the testing tools inject a drop with it
     * (P41.3.7, `BuildConfig.DEV_TOOLS`). `null` when it is not later than the last point.
     */
    fun onPoint(
        point: PressurePoint,
        alertThresholdHpa: Double?,
    ): WeatherUpdate? = take(point, alertThresholdHpa)

    /** The tendency at [minute] over the history, for the threshold [thresholdHpa] (the words of the screen). */
    fun tendency(
        minute: Long,
        thresholdHpa: Double,
    ): Tendency? = PressureTendency.at(history.points, minute, DropAlert.clampThreshold(thresholdHpa))

    /** What to keep between two measures: the barometer's and the alert's state. */
    fun snapshot(): WeatherSnapshot =
        barometer.snapshot().copy(alertArmed = alert.armed, lastAlertMinute = alert.lastAlertMinute)

    private fun take(
        point: PressurePoint?,
        alertThresholdHpa: Double?,
    ): WeatherUpdate? {
        if (point == null || !history.add(point)) return null
        val threshold = DropAlert.clampThreshold(alertThresholdHpa ?: DropAlert.DEFAULT_THRESHOLD_HPA)
        val change = PressureTendency.change(history.points, point.minute)
        val fires = alertThresholdHpa != null && alert.onTendency(change, point.minute, threshold)
        val tendency = change?.let { Tendency(it, PressureTendency.word(it, threshold)) }
        return WeatherUpdate(point, tendency, fires)
    }
}
