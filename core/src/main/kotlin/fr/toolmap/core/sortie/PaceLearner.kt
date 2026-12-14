package fr.toolmap.core.sortie

import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.core.track.TrackStatsCalculator
import kotlin.math.abs

/** One recorded track offered to [PaceLearner]: its segments (points with their time) and when it ended. */
data class PaceTrack(
    val segments: List<List<TrackPoint>>,
    val endMillis: Long,
)

/** What [PaceLearner.learn] found: the pace, and how many tracks it came from (0: the DIN rule). */
data class LearnedPace(
    val pace: Pace,
    val trackCount: Int,
    val flatLearned: Boolean,
    val upLearned: Boolean,
    val downLearned: Boolean,
) {
    val isDin: Boolean get() = !flatLearned && !upLearned && !downLearned

    fun model(dayFactor: Double = 1.0): PaceModel =
        PaceModel(pace = pace, learnedFrom = if (isDin) 0 else trackCount, dayFactor = dayFactor)

    companion object {
        val DIN = LearnedPace(Pace.DIN, 0, flatLearned = false, upLearned = false, downLearned = false)
    }
}

/**
 * Learns the three DIN speeds of one walker from their recorded tracks (docs/specs/sortie.md § 2.2).
 *
 * Every track is cut into 200 m stretches of horizontal distance. Intervals slower than [MOVING_MPS] are pauses,
 * not moving time. Each stretch is flat, up or down by its smoothed slope; for each class the learned speed is the
 * DIN speed over the time-weighted median of `real time / DIN time` of its stretches. A median: a photo stop cut
 * badly or a stretch in a car does not pull it.
 */
object PaceLearner {
    const val STRETCH_METERS = 200.0
    const val SLOPE_CLASS = 0.05
    const val MOVING_MPS = 0.3
    const val MAX_TRACKS = 10
    const val MIN_TRACK_MOVING_MILLIS = 30 * 60_000L
    const val MAX_AGE_MILLIS = 2 * 365 * 24 * 3_600_000L
    const val MIN_CLASS_MILLIS = 20 * 60_000L
    const val RATIO_MIN = 0.5
    const val RATIO_MAX = 2.5
    const val PAUSE_MAX = 0.4
    const val DAY_FACTOR_MIN = 0.7
    const val DAY_FACTOR_MAX = 1.6

    /** Today's rhythm waits for this much walking … */
    const val DAY_MIN_MOVING_MILLIS = 30 * 60_000L

    /** … and this distance. */
    const val DAY_MIN_METERS = 1000.0

    /** Today's rhythm is the ratio over the last this much walking. */
    const val DAY_WINDOW_MILLIS = 30 * 60_000L

    private const val MEDIAN_WINDOW = 5
    private const val PASSES = 4

    /** A 200 m stretch: horizontal distance, smoothed climb and descent, moving time. */
    internal data class Stretch(
        val meters: Double,
        val ascent: Double,
        val descent: Double,
        val movingMillis: Long,
    ) {
        val slope: Double get() = (ascent - descent) / meters
    }

    /**
     * The pace learned from [tracks] at [nowMillis]: the [MAX_TRACKS] most recent tracks with at least
     * [MIN_TRACK_MOVING_MILLIS] of timed walking, none older than [MAX_AGE_MILLIS]. A track whose points carry no
     * time (an imported track, or one whose direction was reversed) does not count.
     */
    fun learn(
        tracks: List<PaceTrack>,
        nowMillis: Long,
    ): LearnedPace {
        val used =
            tracks
                .asSequence()
                .filter { nowMillis - it.endMillis <= MAX_AGE_MILLIS }
                .sortedByDescending { it.endMillis }
                .map { it to stretches(it.segments) }
                .filter { (_, s) -> s.sumOf { it.movingMillis } >= MIN_TRACK_MOVING_MILLIS }
                .take(MAX_TRACKS)
                .toList()
        if (used.isEmpty()) return LearnedPace.DIN
        val all = used.flatMap { it.second }
        val flatStretches = all.filter { abs(it.slope) < SLOPE_CLASS }
        val upStretches = all.filter { it.slope >= SLOPE_CLASS }
        val downStretches = all.filter { it.slope <= -SLOPE_CLASS }
        val flatLearned = flatStretches.sumOf { it.movingMillis } >= MIN_CLASS_MILLIS
        val upLearned = upStretches.sumOf { it.movingMillis } >= MIN_CLASS_MILLIS
        val downLearned = downStretches.sumOf { it.movingMillis } >= MIN_CLASS_MILLIS
        // First pass: the ratios to the DIN times (docs/specs/sortie.md § 2.2). The next passes take the ratios to
        // the times of the pace learned so far, so that the horizontal half of a climb is timed at the walker's own
        // flat speed: the same median, without the bias of the DIN flat speed (ADR-190).
        var pace = Pace.DIN
        repeat(PASSES) {
            val flat = if (flatLearned) classRatio(flatStretches, pace) else 1.0
            val up = if (upLearned) classRatio(upStretches, pace) else 1.0
            val down = if (downLearned) classRatio(downStretches, pace) else 1.0
            pace =
                Pace(
                    flatMetersPerHour = bound(pace.flatMetersPerHour / flat, Pace.DIN.flatMetersPerHour),
                    upMetersPerHour = bound(pace.upMetersPerHour / up, Pace.DIN.upMetersPerHour),
                    downMetersPerHour = bound(pace.downMetersPerHour / down, Pace.DIN.downMetersPerHour),
                )
        }
        val pauses =
            used
                .mapNotNull { (track, _) -> pauseRatio(track.segments) }
                .let { if (it.isEmpty()) 0.0 else median(it) }
                .coerceIn(0.0, PAUSE_MAX)
        val learned =
            LearnedPace(
                pace = pace.copy(pauseRatio = pauses),
                trackCount = used.size,
                flatLearned = flatLearned,
                upLearned = upLearned,
                downLearned = downLearned,
            )
        return if (learned.isDin) LearnedPace.DIN else learned
    }

    /**
     * Today's rhythm: once the outing has [DAY_MIN_MOVING_MILLIS] of walking and [DAY_MIN_METERS], the real moving
     * time of its last [DAY_WINDOW_MILLIS] of walking over what [pace] expected for them, within
     * [DAY_FACTOR_MIN]..[DAY_FACTOR_MAX]. `null` before that.
     */
    fun dayFactor(
        walked: List<List<TrackPoint>>,
        pace: Pace,
    ): Double? {
        val stretches = stretches(walked)
        if (stretches.sumOf { it.movingMillis } < DAY_MIN_MOVING_MILLIS) return null
        if (stretches.sumOf { it.meters } < DAY_MIN_METERS) return null
        var real = 0.0
        var expected = 0.0
        for (s in stretches.asReversed()) {
            if (real >= DAY_WINDOW_MILLIS) break
            real += s.movingMillis
            expected += pace.movingMillis(s.meters, s.ascent, s.descent)
        }
        if (expected <= 0.0) return null
        return (real / expected).coerceIn(DAY_FACTOR_MIN, DAY_FACTOR_MAX)
    }

    /** Time-weighted median of `real / expected` over [stretches], each ratio within [RATIO_MIN]..[RATIO_MAX]. */
    private fun classRatio(
        stretches: List<Stretch>,
        pace: Pace,
    ): Double =
        weightedMedian(
            stretches.map {
                val expected = pace.movingMillis(it.meters, it.ascent, it.descent)
                (it.movingMillis / expected).coerceIn(RATIO_MIN, RATIO_MAX) to it.movingMillis.toDouble()
            },
        )

    /** A learned speed stays within the DIN speed over [RATIO_MAX] and over [RATIO_MIN]. */
    private fun bound(
        speed: Double,
        din: Double,
    ): Double = speed.coerceIn(din / RATIO_MAX, din / RATIO_MIN)

    /** `(total − moving) / moving` of one track, or `null` when it has no timed movement. */
    internal fun pauseRatio(segments: List<List<TrackPoint>>): Double? {
        var total = 0L
        var moving = 0L
        for (segment in segments) {
            for (i in 1 until segment.size) {
                val t0 = segment[i - 1].timeMillis ?: continue
                val t1 = segment[i].timeMillis ?: continue
                if (t1 <= t0) continue
                total += t1 - t0
                if (Geodesy.distance(segment[i - 1], segment[i]) / ((t1 - t0) / 1000.0) >= MOVING_MPS) moving += t1 - t0
            }
        }
        if (moving <= 0) return null
        return (total - moving).toDouble() / moving
    }

    /** The 200 m stretches of [segments]; a shorter tail, or a stretch with no timed movement, is left out. */
    internal fun stretches(segments: List<List<TrackPoint>>): List<Stretch> {
        val out = ArrayList<Stretch>()
        for (segment in segments) {
            if (segment.size < 2) continue
            val ele = smoothed(segment)
            var meters = 0.0
            var ascent = 0.0
            var descent = 0.0
            var moving = 0L
            for (i in 1 until segment.size) {
                val a = segment[i - 1]
                val b = segment[i]
                val flat = Geodesy.distance(a, b)
                meters += flat
                val e0 = ele[i - 1]
                val e1 = ele[i]
                if (e0 != null && e1 != null) {
                    if (e1 > e0) ascent += e1 - e0 else descent += e0 - e1
                }
                val t0 = a.timeMillis
                val t1 = b.timeMillis
                if (t0 != null && t1 != null && t1 > t0 && flat / ((t1 - t0) / 1000.0) >= MOVING_MPS) moving += t1 - t0
                if (meters >= STRETCH_METERS) {
                    if (moving > 0) out += Stretch(meters, ascent, descent, moving)
                    meters = 0.0
                    ascent = 0.0
                    descent = 0.0
                    moving = 0L
                }
            }
        }
        return out
    }

    private fun smoothed(segment: List<TrackPoint>): Array<Double?> =
        TrackStatsCalculator.smoothedElevations(segment, MEDIAN_WINDOW)

    /** Median of `(value, weight)` pairs: the value where the cumulated weight reaches half of the total. */
    internal fun weightedMedian(values: List<Pair<Double, Double>>): Double {
        val sorted = values.sortedBy { it.first }
        val half = sorted.sumOf { it.second } / 2
        var sum = 0.0
        for ((value, weight) in sorted) {
            sum += weight
            if (sum >= half) return value
        }
        return sorted.last().first
    }

    private fun median(values: List<Double>): Double {
        val s = values.sorted()
        val n = s.size
        return if (n % 2 == 1) s[n / 2] else (s[n / 2 - 1] + s[n / 2]) / 2
    }
}
