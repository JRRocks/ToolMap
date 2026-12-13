package fr.toolmap.core.sortie

import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.core.track.TrackStatsCalculator

/** How the return is counted (docs/specs/sortie.md § 2.1). */
enum class ReturnMode {
    /** Back to the start by the same way: the default for « Aller vers » (choice 3 A). */
    ROUND_TRIP,

    /** The followed track ends within [Turnaround.LOOP_METERS] of its start: finishing the loop is the return. */
    LOOP,

    /** The end of the way is the arrival (hut, station). */
    ONE_WAY,
}

/** A distance with its climb and descent, the three numbers a [PaceModel] times. */
data class Leg(
    val meters: Double,
    val ascent: Double,
    val descent: Double,
) {
    /** The same leg walked the other way: its climbs become descents. */
    fun reversed() = Leg(meters, descent, ascent)

    operator fun plus(other: Leg) = Leg(meters + other.meters, ascent + other.ascent, descent + other.descent)

    companion object {
        val ZERO = Leg(0.0, 0.0, 0.0)

        /** The 2D distance and the climb and descent of [points] (smoothed elevations, as everywhere in ToolMap). */
        fun of(points: List<TrackPoint>): Leg {
            if (points.size < 2) return ZERO
            val stats = TrackStatsCalculator.compute(listOf(points))
            return Leg(stats.distance2dMeters, stats.ascentMeters, stats.descentMeters)
        }
    }
}

/**
 * The way ahead from the current position, with cumulated distance, climb and descent at every point, so that
 * the leg up to any distance is read without walking the line again.
 */
class WayAhead private constructor(
    private val meters: DoubleArray,
    private val ascent: DoubleArray,
    private val descent: DoubleArray,
    private val elevation: Array<Double?>,
) {
    val length: Double get() = meters.last()

    /** False when the way carries no elevation: times on the distance alone, « sans dénivelé connu ». */
    val hasElevation: Boolean = elevation.any { it != null }

    /** The leg from the start of the way to [x] meters along it, interpolated inside a segment. */
    fun legTo(x: Double): Leg {
        val i = index(x)
        if (i >= meters.size - 1) return Leg(meters.last(), ascent.last(), descent.last())
        val f = fraction(i, x)
        return Leg(x, lerp(ascent[i], ascent[i + 1], f), lerp(descent[i], descent[i + 1], f))
    }

    /** The smoothed elevation at [x] meters, `null` when the way has none there. */
    fun elevationAt(x: Double): Double? {
        val i = index(x)
        if (i >= meters.size - 1) return elevation.last()
        val a = elevation[i] ?: return null
        val b = elevation[i + 1] ?: return a
        return lerp(a, b, fraction(i, x))
    }

    private fun index(x: Double): Int {
        var lo = 0
        var hi = meters.size - 1
        if (x >= meters[hi]) return hi
        while (hi - lo > 1) {
            val mid = (lo + hi) ushr 1
            if (meters[mid] <= x) lo = mid else hi = mid
        }
        return lo
    }

    private fun fraction(
        i: Int,
        x: Double,
    ): Double {
        val span = meters[i + 1] - meters[i]
        return if (span <= 0) 0.0 else ((x - meters[i]) / span).coerceIn(0.0, 1.0)
    }

    private fun lerp(
        a: Double,
        b: Double,
        f: Double,
    ) = a + (b - a) * f

    companion object {
        private const val MEDIAN_WINDOW = 5

        /** [points] from the current position to the objective. */
        fun of(points: List<TrackPoint>): WayAhead {
            require(points.isNotEmpty())
            val ele = TrackStatsCalculator.smoothedElevations(points, MEDIAN_WINDOW)
            val m = DoubleArray(points.size)
            val up = DoubleArray(points.size)
            val down = DoubleArray(points.size)
            for (i in 1 until points.size) {
                m[i] = m[i - 1] + Geodesy.distance(points[i - 1], points[i])
                val e0 = ele[i - 1]
                val e1 = ele[i]
                val dz = if (e0 != null && e1 != null) e1 - e0 else 0.0
                up[i] = up[i - 1] + maxOf(dz, 0.0)
                down[i] = down[i - 1] + maxOf(-dz, 0.0)
            }
            return WayAhead(m, up, down, ele)
        }
    }
}

/** What the turnaround computation says at one moment (docs/specs/sortie.md § 2.4). */
sealed interface TurnaroundResult {
    /** Arrival at the objective, at the pace of the day. */
    val targetArrival: Long

    /** Round trip: the objective can be reached and left in time; leave it before [leaveBy] (rounded down). */
    data class ReachTarget(
        override val targetArrival: Long,
        val leaveBy: Long,
        val leaveByExact: Long,
        /** Back at the start by way of the objective, leaving it on arrival. */
        val homeViaTarget: Long,
    ) : TurnaroundResult

    /** Round trip: turn back before [turnBy] (rounded down to 5 min), [metersAhead] from here. */
    data class TurnBefore(
        override val targetArrival: Long,
        val turnBy: Long,
        val turnByExact: Long,
        val metersAhead: Double,
        val elevation: Double?,
        /** Back at the start when turning at [turnByExact]. */
        val home: Long,
        val homeViaTarget: Long,
        /** Loop only: turning back means walking back the way already done. */
        val sameWay: Boolean = false,
    ) : TurnaroundResult

    /** Even turning back now brings the walker to the start after the limit. */
    data class TooLate(
        override val targetArrival: Long,
        val homeIfNow: Long,
        val homeViaTarget: Long,
    ) : TurnaroundResult

    /** Loop finished in time, or one way: arrival at [arrival] (the end of the loop or the objective). */
    data class Arrival(
        override val targetArrival: Long,
        val arrival: Long,
        val late: Boolean,
    ) : TurnaroundResult
}

/**
 * The latest turnaround time: the largest `t = now + ahead(x)` such that `t + back(x) ≤ D`, by bisection on the
 * distance `x` along the way (docs/specs/sortie.md § 2.4).
 */
object Turnaround {
    const val LOOP_METERS = 200.0
    const val ROUND_MILLIS = 5 * 60_000L
    private const val BISECTION_STEPS = 40

    /**
     * [ahead]: the way from here to the objective. [walked]: the way already done, from the start to here, in the
     * walking direction (it is walked back reversed). [deadline]: `D`, margin included.
     */
    fun compute(
        nowMs: Long,
        ahead: WayAhead,
        walked: Leg,
        mode: ReturnMode,
        deadline: Long,
        model: PaceModel,
    ): TurnaroundResult {
        val back0 = walked.reversed()

        fun aheadMs(x: Double) = model.walkMillis(ahead.legTo(x))

        /** From [x] meters ahead back to the start: the way ahead up to [x] reversed, then the way walked reversed. */
        fun backMs(x: Double) = model.walkMillis(back0 + ahead.legTo(x).reversed())

        fun home(x: Double) = nowMs + aheadMs(x) + backMs(x)
        val length = ahead.length
        val targetArrival = nowMs + aheadMs(length)
        val homeViaTarget = home(length)
        if (mode ==
            ReturnMode.ONE_WAY
        ) {
            return TurnaroundResult.Arrival(targetArrival, targetArrival, targetArrival > deadline)
        }
        if (mode == ReturnMode.LOOP) {
            if (targetArrival <= deadline) return TurnaroundResult.Arrival(targetArrival, targetArrival, late = false)
            val ownSteps = nowMs + model.walkMillis(back0)
            if (ownSteps >= targetArrival || ownSteps > deadline) {
                return TurnaroundResult.Arrival(targetArrival, targetArrival, late = true)
            }
        }
        val sameWay = mode == ReturnMode.LOOP
        if (home(0.0) > deadline) return TurnaroundResult.TooLate(targetArrival, home(0.0), homeViaTarget)
        if (!sameWay && homeViaTarget <= deadline) {
            val leave = deadline - backMs(length)
            return TurnaroundResult.ReachTarget(targetArrival, floor5(leave), leave, homeViaTarget)
        }
        var lo = 0.0
        var hi = length
        repeat(BISECTION_STEPS) {
            if (hi - lo < 1.0) return@repeat
            val mid = (lo + hi) / 2
            if (home(mid) <= deadline) lo = mid else hi = mid
        }
        val exact = nowMs + aheadMs(lo)
        return TurnaroundResult.TurnBefore(
            targetArrival = targetArrival,
            turnBy = floor5(exact),
            turnByExact = exact,
            metersAhead = lo,
            elevation = ahead.elevationAt(lo),
            home = home(lo),
            homeViaTarget = homeViaTarget,
            sameWay = sameWay,
        )
    }

    /** [ms] rounded down to 5 minutes (13:24 → 13:20). */
    fun floor5(ms: Long): Long = Math.floorDiv(ms, ROUND_MILLIS) * ROUND_MILLIS

    /** The mode of a followed track: a loop when its end is within [LOOP_METERS] of its start. */
    fun modeOfTrack(
        first: TrackPoint,
        last: TrackPoint,
        roundTripChosen: Boolean,
    ): ReturnMode =
        when {
            Geodesy.distance(first, last) < LOOP_METERS -> ReturnMode.LOOP
            roundTripChosen -> ReturnMode.ROUND_TRIP
            else -> ReturnMode.ONE_WAY
        }

    private fun PaceModel.walkMillis(leg: Leg) = walkMillis(leg.meters, leg.ascent, leg.descent)
}

/** The states of the turnaround alert (docs/specs/sortie.md § 2.5). */
enum class TurnaroundPhase {
    /** H more than 30 min away: grey band. */
    LARGE,

    /** H within 30 min: amber band, one notification. */
    SOON,

    /** H reached, objective not reached: red band, banner under the guidance card, notification. */
    NOW,

    /** Even turning back now arrives after the limit (or the one-way arrival does): red band, one notification. */
    TOO_LATE,

    /** On the way back (« Revenir par le même chemin », or the loop finished): grey, amber if late. */
    RETURNING,
}

/**
 * Turns the successive [TurnaroundResult]s into states and notifications: one notification per state and per
 * outing, none after « Continuer », and a state only goes back when H gains 10 min (a level stretch does not make
 * the alert blink), unless the limit itself changed (elevations arrived during the outing).
 */
class TurnaroundAlert {
    var phase: TurnaroundPhase? = null
        private set

    /** « Continuer » touched: no more notification for this outing; the band stays. */
    var silenced: Boolean = false
        private set

    private val notified = HashSet<TurnaroundPhase>()

    data class Update(
        val phase: TurnaroundPhase,
        /** The state to notify now, or `null`. */
        val notify: TurnaroundPhase?,
    )

    fun silence() {
        silenced = true
    }

    fun update(
        nowMs: Long,
        result: TurnaroundResult,
        limitChanged: Boolean = false,
        returning: Boolean = false,
    ): Update {
        val raw = if (returning) TurnaroundPhase.RETURNING else phaseOf(nowMs, result, 0L)
        val current = phase
        val next =
            if (current == null || returning || current == TurnaroundPhase.RETURNING || limitChanged ||
                raw.ordinal >= current.ordinal
            ) {
                raw
            } else {
                // Going back: only once H has gained 10 minutes.
                val held = phaseOf(nowMs, result, HYSTERESIS_MILLIS)
                if (held.ordinal < current.ordinal) held else current
            }
        phase = next
        val notify =
            when (next) {
                TurnaroundPhase.SOON, TurnaroundPhase.NOW, TurnaroundPhase.TOO_LATE -> {
                    if (!silenced && notified.add(next)) next else null
                }

                else -> {
                    null
                }
            }
        return Update(next, notify)
    }

    companion object {
        const val SOON_MILLIS = 30 * 60_000L
        const val HYSTERESIS_MILLIS = 10 * 60_000L

        /** The state [result] gives at [nowMs], H moved [shift] earlier. */
        fun phaseOf(
            nowMs: Long,
            result: TurnaroundResult,
            shift: Long,
        ): TurnaroundPhase {
            val h =
                when (result) {
                    is TurnaroundResult.TooLate -> {
                        return TurnaroundPhase.TOO_LATE
                    }

                    is TurnaroundResult.Arrival -> {
                        return if (result.late) TurnaroundPhase.TOO_LATE else TurnaroundPhase.LARGE
                    }

                    is TurnaroundResult.ReachTarget -> {
                        result.leaveBy
                    }

                    is TurnaroundResult.TurnBefore -> {
                        result.turnBy
                    }
                } - shift
            return when {
                h - nowMs > SOON_MILLIS -> TurnaroundPhase.LARGE
                h > nowMs -> TurnaroundPhase.SOON
                else -> TurnaroundPhase.NOW
            }
        }
    }
}
