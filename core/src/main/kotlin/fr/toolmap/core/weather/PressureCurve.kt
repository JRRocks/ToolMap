package fr.toolmap.core.weather

import fr.toolmap.core.settings.PressureFormat
import fr.toolmap.core.settings.PressureUnit
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToLong

/** What the curve of the « Baromètre » screen shows (Q8 A): the last 24 hours, or the 72 hours kept. */
enum class ChartSpan(
    val minutes: Long,
) {
    DAY(24 * 60L),
    THREE_DAYS(72 * 60L),
}

/** A horizontal line of the curve at [value] (in the unit shown), with its label on the right or not. */
data class ScaleLine(
    val value: Double,
    val labelled: Boolean,
)

/** The pressure axis of the curve, in the unit shown: from [min] at the bottom to [max] at the top. */
data class PressureScale(
    val min: Double,
    val max: Double,
    val lines: List<ScaleLine>,
)

/** A point of the curve: its minute (since 1970-01-01 UTC), its sea-level pressure in the unit shown and in hPa. */
data class CurvePoint(
    val minute: Long,
    val value: Double,
    val hpa: Double,
)

/** A mark under the curve: a time (« 09:00 ») or a day (« 7 déc. ») at [minute]. */
data class TimeMark(
    val minute: Long,
    val label: String,
)

/**
 * The curve of the « Baromètre » screen (P41.3.5, `docs/specs/barometer-weather.md` § 9.2), worked out from the
 * history: the window ends at the last measure, [span] long; the curve is cut where nothing was measured for more than
 * [PressureCurves.GAP_MINUTES] (a hole), each [pieces] being drawn as one line.
 */
data class PressureCurve(
    val span: ChartSpan,
    val startMinute: Long,
    val endMinute: Long,
    val unit: PressureUnit,
    val scale: PressureScale,
    val pieces: List<List<CurvePoint>>,
) {
    /** The points of the window that have a sea-level pressure, oldest first. */
    val points: List<CurvePoint> get() = pieces.flatten()

    /** The point nearest to [minute], for the value under the finger; `null` for an empty curve. */
    fun nearest(minute: Long): CurvePoint? {
        val all = points
        if (all.isEmpty()) return null
        var low = 0
        var high = all.size - 1
        while (low < high) {
            val mid = (low + high) / 2
            if (all[mid].minute < minute) low = mid + 1 else high = mid
        }
        val after = all[low]
        val before = all.getOrNull(low - 1) ?: return after
        return if (minute - before.minute <= after.minute - minute) before else after
    }
}

object PressureCurves {
    /** Nothing measured for longer than this between two points: a hole in the curve (spec § 4.3, « Sans mesure »). */
    const val GAP_MINUTES = 15L

    /** The curve ends at least this far above and below the pressures shown, in hPa. */
    const val MARGIN_HPA = 0.5

    /** The axis spans at least this much, in hPa, so as not to blow up the noise of a phone (spec § 9.2). */
    const val MIN_SPAN_HPA = 10.0

    /** The curve of the last [span] before the last measure of [points] (oldest first); `null` with nothing to draw. */
    fun of(
        points: List<PressurePoint>,
        span: ChartSpan,
        unit: PressureUnit,
    ): PressureCurve? {
        val end = points.lastOrNull { it.seaLevelHpa != null }?.minute ?: return null
        val start = end - span.minutes
        val pieces = ArrayList<List<CurvePoint>>()
        var piece = ArrayList<CurvePoint>()
        var previous: Long? = null
        for (p in points) {
            if (p.minute < start || p.minute > end) continue
            val hpa = p.seaLevelHpa
            val gap = previous != null && p.minute - previous > GAP_MINUTES
            if (hpa == null || gap) {
                if (piece.isNotEmpty()) pieces.add(piece)
                piece = ArrayList()
            }
            if (hpa == null) {
                previous = null
                continue
            }
            piece.add(CurvePoint(p.minute, PressureFormat.value(hpa, unit), hpa))
            previous = p.minute
        }
        if (piece.isNotEmpty()) pieces.add(piece)
        val values = pieces.flatten().map { it.value }
        return PressureCurve(span, start, end, unit, scale(values, unit, span), pieces)
    }

    /**
     * The pressure axis for [values] (in [unit]): a line every 2 hPa, 2 mmHg or 0.05 inHg, labelled on each line over
     * 24 h and on every other one over 3 days; from the line under the lowest value less [MARGIN_HPA] to the one over
     * the highest plus it, then widened a line at a time to [MIN_SPAN_HPA], on the side where the curve is nearest
     * the edge. The story of the design gives 1008 to 1018 hPa over 24 h, 1008 to 1022 over 3 days, 756 to 764 mmHg.
     */
    fun scale(
        values: List<Double>,
        unit: PressureUnit,
        span: ChartSpan,
    ): PressureScale {
        val step = step(unit)
        val margin = PressureFormat.value(MARGIN_HPA, unit)
        val minSpan = PressureFormat.value(MIN_SPAN_HPA, unit)
        val low = values.minOrNull() ?: PressureFormat.value(STANDARD_HPA, unit)
        val high = values.maxOrNull() ?: low
        // In whole steps, so that the lines and their labels fall on round values whatever the unit.
        var bottom = floor((low - margin) / step + EPSILON).toLong()
        var top = ceil((high + margin) / step - EPSILON).toLong()
        while ((top - bottom) * step < minSpan - EPSILON) {
            if (low - bottom * step <= top * step - high) bottom-- else top++
        }
        val labelEvery = if (span == ChartSpan.DAY) 1L else 2L
        val lines = (bottom..top).map { k -> ScaleLine(k * step, Math.floorMod(k, labelEvery) == 0L) }
        return PressureScale(bottom * step, top * step, lines)
    }

    /** The distance between two lines of the axis, in the unit. */
    fun step(unit: PressureUnit): Double =
        when (unit) {
            PressureUnit.HPA -> 2.0
            PressureUnit.MMHG -> 2.0
            PressureUnit.INHG -> 0.05
        }

    /**
     * The marks under the curve of [startMinute] to [endMinute], in the time zone [zone]. Over 24 h: every 6 hours,
     * at 03:00, 09:00, 15:00 and 21:00 (the last measure is written apart, at the right end). Over 3 days: the day at
     * the start, then each midnight with the day it starts (« 7 déc. »).
     */
    fun timeMarks(
        startMinute: Long,
        endMinute: Long,
        span: ChartSpan,
        zone: ZoneId,
        locale: Locale = Locale.FRENCH,
    ): List<TimeMark> {
        val start = zoned(startMinute, zone)
        val marks = ArrayList<TimeMark>()
        when (span) {
            ChartSpan.DAY -> {
                var t = start.truncatedTo(ChronoUnit.HOURS)
                while (minuteOf(t) <= endMinute) {
                    val minute = minuteOf(t)
                    if (minute > startMinute && t.minute == 0 && t.hour % HOURS_BETWEEN_MARKS == FIRST_MARK_HOUR) {
                        marks.add(TimeMark(minute, time(minute, zone)))
                    }
                    t = t.plusHours(1)
                }
            }

            ChartSpan.THREE_DAYS -> {
                val days = DateTimeFormatter.ofPattern("d MMM", locale)
                marks.add(TimeMark(startMinute, start.format(days)))
                var day = start.toLocalDate().plusDays(1)
                while (true) {
                    val midnight = day.atStartOfDay(zone)
                    val minute = minuteOf(midnight)
                    if (minute > endMinute) break
                    marks.add(TimeMark(minute, midnight.format(days)))
                    day = day.plusDays(1)
                }
            }
        }
        return marks
    }

    /** The time of [minute] in [zone], as the screens write it: `06:30`. */
    fun time(
        minute: Long,
        zone: ZoneId,
    ): String = zoned(minute, zone).format(HOURS)

    /**
     * The time of [minute], with its day when it is not the day of [dayMinute]: `06:30`, or `7 déc. 21:10` (the last
     * measure of a phone left in a drawer, a point of the curve over 3 days).
     */
    fun stamp(
        minute: Long,
        dayMinute: Long,
        zone: ZoneId,
        locale: Locale = Locale.FRENCH,
    ): String {
        val time = zoned(minute, zone)
        return if (time.toLocalDate() == zoned(dayMinute, zone).toLocalDate()) {
            time.format(HOURS)
        } else {
            time.format(DateTimeFormatter.ofPattern("d MMM HH:mm", locale))
        }
    }

    private fun zoned(
        minute: Long,
        zone: ZoneId,
    ): ZonedDateTime = Instant.ofEpochSecond(minute * SECONDS_PER_MINUTE).atZone(zone)

    private fun minuteOf(time: ZonedDateTime): Long =
        (time.toEpochSecond().toDouble() / SECONDS_PER_MINUTE).roundToLong()

    private val HOURS = DateTimeFormatter.ofPattern("HH:mm")
    private const val SECONDS_PER_MINUTE = 60L
    private const val HOURS_BETWEEN_MARKS = 6
    private const val FIRST_MARK_HOUR = 3
    private const val STANDARD_HPA = 1013.25
    private const val EPSILON = 1e-9
}
