package fr.toolmap.core.weather

import kotlin.math.abs

/** The word of a 3-hour tendency (spec § 6.2). */
enum class TendencyWord { STABLE, FALLING, RISING, FALLING_FAST, RISING_FAST }

/** The 3-hour change of the sea-level pressure at a minute, and its word. */
data class Tendency(
    /** In hPa: negative when the pressure falls. */
    val changeHpa: Double,
    val word: TendencyWord,
)

/**
 * The 3-hour tendency of the sea-level pressure (P41.3, `docs/specs/barometer-weather.md` § 6.1, § 6.2):
 * `T(t)` = median of the sea-level pressures of the points of ]t − 15 min ; t], minus the median of those of
 * ]t − 3 h − 15 min ; t − 3 h]. The medians set aside a lone wrong point. No tendency when one of the two windows has
 * no sea-level pressure, or when more than 30 minutes of the 3 hours were spent moving without position ([blindMinutes]).
 */
object PressureTendency {
    const val SPAN_MINUTES = 180L
    const val WINDOW_MINUTES = 15L
    const val MAX_BLIND_MINUTES = 30L

    /**
     * A point stands for the time since the point before it, but no more than this: after a longer gap nothing tells
     * what happened in between.
     */
    const val MAX_POINT_SPAN_MINUTES = 15L

    /** Below this change (in hPa, either way) the pressure is « stable »: a phone is not truer than 0.5 to 1 hPa. */
    const val STABLE_HPA = 1.0

    /** The tendency at [minute], with its word for the alert threshold [thresholdHpa]; `null` when there is none. */
    fun at(
        points: List<PressurePoint>,
        minute: Long,
        thresholdHpa: Double,
    ): Tendency? = change(points, minute)?.let { Tendency(it, word(it, thresholdHpa)) }

    /** `T(minute)` in hPa from [points] (oldest first); `null` when it cannot be told. */
    fun change(
        points: List<PressurePoint>,
        minute: Long,
    ): Double? {
        if (blindMinutes(points, minute) > MAX_BLIND_MINUTES) return null
        val now = level(points, minute) ?: return null
        val then =
            median(seaLevels(points, minute - SPAN_MINUTES - WINDOW_MINUTES, minute - SPAN_MINUTES)) ?: return null
        return now - then
    }

    /** The sea-level pressure at [minute]: the median of ]minute − 15 min ; minute], the « now » of [change]. */
    fun level(
        points: List<PressurePoint>,
        minute: Long,
    ): Double? = median(seaLevels(points, minute - WINDOW_MINUTES, minute))

    /**
     * The word of a change for the threshold s: « stable » under 1 hPa either way; « baisse rapide » at −s or below,
     * « hausse rapide » at +s or above; « en baisse » or « en hausse » in between. The words, the threshold and the
     * computation stay in hectopascals whatever unit is shown.
     */
    fun word(
        changeHpa: Double,
        thresholdHpa: Double,
    ): TendencyWord =
        when {
            changeHpa <= -thresholdHpa -> TendencyWord.FALLING_FAST
            changeHpa >= thresholdHpa -> TendencyWord.RISING_FAST
            abs(changeHpa) < STABLE_HPA -> TendencyWord.STABLE
            changeHpa < 0.0 -> TendencyWord.FALLING
            else -> TendencyWord.RISING
        }

    /**
     * Minutes of ]minute − 3 h ; minute] spent moving without position: each point in the [WeatherState.BLIND] state
     * counts for the time since the point before it (at most [MAX_POINT_SPAN_MINUTES]), within the 3 hours.
     */
    fun blindMinutes(
        points: List<PressurePoint>,
        minute: Long,
    ): Long {
        val start = minute - SPAN_MINUTES
        var total = 0L
        var previous: Long? = null
        for (point in points) {
            if (point.minute > minute) break
            val since = previous
            previous = point.minute
            if (point.minute <= start || point.state != WeatherState.BLIND || since == null) continue
            val from = maxOf(since, point.minute - MAX_POINT_SPAN_MINUTES, start)
            total += point.minute - from
        }
        return total
    }

    /** The known sea-level pressures of the points of ]from ; to]. */
    private fun seaLevels(
        points: List<PressurePoint>,
        from: Long,
        to: Long,
    ): List<Double> = points.mapNotNull { p -> p.seaLevelHpa.takeIf { p.minute > from && p.minute <= to } }

    /** The median; the mean of the two middle values for an even count; `null` for none. */
    fun median(values: List<Double>): Double? {
        if (values.isEmpty()) return null
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) / 2.0
    }
}
