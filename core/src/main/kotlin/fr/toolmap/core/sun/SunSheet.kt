package fr.toolmap.core.sun

import fr.toolmap.core.relief.SunInterval

/**
 * A golden or blue hour of the point sheet (P41.4.5, `docs/specs/relief-soleil-vue.md` § 1, aperçu 9): its span
 * without relief ([startMs]..[endMs]), and the part of it in direct sun ([litStartMs]..[litEndMs]), `null` when the
 * ridges hide the sun all along it (« caché »).
 */
data class SheetSpan(
    val startMs: Long,
    val endMs: Long,
    val litStartMs: Long?,
    val litEndMs: Long?,
) {
    val hidden: Boolean get() = litStartMs == null
}

/**
 * What the sheet of a point says of one day: the direct sun behind the ridges (first and last instant, total), and the
 * hours of the day without relief ([day]) with the golden hours cut to the direct sun.
 */
class SunSheet(
    val day: SunDay,
    val intervals: List<SunInterval>,
) {
    val firstSunMs: Long? get() = intervals.firstOrNull()?.startMs
    val lastSunMs: Long? get() = intervals.lastOrNull()?.endMs
    val directMs: Long get() = intervals.sumOf { it.durationMs }

    /** Morning golden hour (−4° to +6°), `null` when the sun does not go through it that day. */
    val goldenMorning: SheetSpan? get() = span(day.blueHourEnd, day.goldenHourEnd)
    val goldenEvening: SheetSpan? get() = span(day.goldenHourStart, day.blueHourStart)

    /** Blue hours (−6° to −4°): the sun is under the sky line, there is nothing to cut. */
    val blueMorning: SheetSpan? get() = plain(day.civilDawn, day.blueHourEnd)
    val blueEvening: SheetSpan? get() = plain(day.blueHourStart, day.civilDusk)

    private fun plain(
        start: Long?,
        end: Long?,
    ): SheetSpan? = if (start == null || end == null) null else SheetSpan(start, end, start, end)

    private fun span(
        start: Long?,
        end: Long?,
    ): SheetSpan? {
        if (start == null || end == null || end <= start) return null
        var litStart: Long? = null
        var litEnd: Long? = null
        for (interval in intervals) {
            val a = maxOf(start, interval.startMs)
            val b = minOf(end, interval.endMs)
            if (b > a) {
                if (litStart == null) litStart = a
                litEnd = b
            }
        }
        return SheetSpan(start, end, litStart, litEnd)
    }
}
