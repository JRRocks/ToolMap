package fr.toolmap.core.weather

/**
 * The rapid-drop alert, one per episode (P41.3, `docs/specs/barometer-weather.md` § 6.3, rule R2 of the simulation):
 * it fires when the 3-hour tendency reaches −s (the threshold, 3 hPa by default) and is armed again only once the
 * tendency is back above −s/2. A tendency that cannot be told ([PressureTendency.change] is `null`, among others when
 * more than 30 minutes of the 3 hours were spent moving without position) neither fires nor re-arms.
 *
 * Its state ([armed], [lastAlertMinute]) is kept between two measurements of the watch: Android ends the process in
 * between (spec § 5.3).
 */
class DropAlert(
    armed: Boolean = true,
    lastAlertMinute: Long? = null,
) {
    /** Whether the next drop to the threshold fires the alert. */
    var armed: Boolean = armed
        private set

    /** The minute of the last alert, if any. */
    var lastAlertMinute: Long? = lastAlertMinute
        private set

    /** Takes the tendency [changeHpa] at [minute]; `true` when the alert fires now. */
    fun onTendency(
        changeHpa: Double?,
        minute: Long,
        thresholdHpa: Double,
    ): Boolean {
        if (changeHpa == null) return false
        if (!armed) {
            if (changeHpa > -thresholdHpa / 2.0) armed = true
            return false
        }
        if (changeHpa > -thresholdHpa) return false
        armed = false
        lastAlertMinute = minute
        return true
    }

    companion object {
        /** The default threshold: 3 hPa in 3 h (answer to Q2 of the design). */
        const val DEFAULT_THRESHOLD_HPA = 3.0
        const val MIN_THRESHOLD_HPA = 2.0
        const val MAX_THRESHOLD_HPA = 6.0

        /** The threshold set by the slider: 2 to 6 hPa by half hectopascals. */
        fun clampThreshold(hpa: Double): Double =
            if (!hpa.isFinite()) {
                DEFAULT_THRESHOLD_HPA
            } else {
                (Math.round(hpa.coerceIn(MIN_THRESHOLD_HPA, MAX_THRESHOLD_HPA) * 2.0) / 2.0)
            }
    }
}
