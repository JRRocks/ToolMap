package fr.toolmap.core.sortie

import fr.toolmap.core.record.TrackActivity
import fr.toolmap.core.track.TrackStats
import fr.toolmap.core.track.TrackStatsCalculator

/**
 * The activities that learn their own walking pace (docs/specs/sortie.md § 2.2). Walking and hiking share one pace;
 * any other activity keeps the DIN 33466 rule.
 */
enum class PaceGroup {
    HIKE,
    SNOWSHOE,
    SKIMO,
    RUN,
    ;

    companion object {
        fun of(activity: TrackActivity?): PaceGroup? =
            when (activity) {
                TrackActivity.WALK, TrackActivity.HIKE -> HIKE
                TrackActivity.SNOWSHOE -> SNOWSHOE
                TrackActivity.SKIMO -> SKIMO
                TrackActivity.RUN, TrackActivity.TRAIL_RUN -> RUN
                else -> null
            }
    }
}

/**
 * The three speeds of the DIN 33466 rule plus the share of pauses. [flatMetersPerHour] is a horizontal speed,
 * [upMetersPerHour] and [downMetersPerHour] vertical ones. [pauseRatio] is the time stopped over the time moving.
 */
data class Pace(
    val flatMetersPerHour: Double = TrackStatsCalculator.WALK_FLAT_METERS_PER_HOUR,
    val upMetersPerHour: Double = TrackStatsCalculator.WALK_UP_METERS_PER_HOUR,
    val downMetersPerHour: Double = TrackStatsCalculator.WALK_DOWN_METERS_PER_HOUR,
    val pauseRatio: Double = 0.0,
) {
    /**
     * Moving time by the DIN formula with these speeds: the longer of the horizontal and vertical times plus half
     * of the shorter one. Equal to [TrackStatsCalculator.estimateWalkMillis] for [DIN].
     */
    fun movingMillis(
        distanceMeters: Double,
        ascentMeters: Double,
        descentMeters: Double,
    ): Double {
        val horizontal = distanceMeters / flatMetersPerHour
        val vertical = ascentMeters / upMetersPerHour + descentMeters / downMetersPerHour
        return (maxOf(horizontal, vertical) + minOf(horizontal, vertical) / 2) * MILLIS_PER_HOUR
    }

    companion object {
        /** The fixed rule, no pauses: what ToolMap used before the pace was learned. */
        val DIN = Pace()

        internal const val MILLIS_PER_HOUR = 3_600_000.0
    }
}

/**
 * The pace that times every walk in ToolMap (choice 4 A): learned [pace] (or [Pace.DIN]) and today's rhythm.
 *
 * `time = moving(d, up, down) × dayFactor × (1 + pauses)`.
 */
data class PaceModel(
    val pace: Pace = Pace.DIN,
    /** Number of tracks the pace was learned from; 0 when [pace] is the DIN rule. */
    val learnedFrom: Int = 0,
    /** Today's rhythm: 1.15 means 15 % slower than usual. Always within [PaceLearner.DAY_FACTOR_MIN]..MAX. */
    val dayFactor: Double = 1.0,
) {
    val isDin: Boolean get() = learnedFrom == 0

    fun movingMillis(
        distanceMeters: Double,
        ascentMeters: Double,
        descentMeters: Double,
    ): Double = pace.movingMillis(distanceMeters, ascentMeters, descentMeters)

    /** Expected time, pauses and today's rhythm included, rounded to the millisecond. */
    fun walkMillis(
        distanceMeters: Double,
        ascentMeters: Double,
        descentMeters: Double,
    ): Long = Math.round(movingMillis(distanceMeters, ascentMeters, descentMeters) * dayFactor * (1 + pace.pauseRatio))

    companion object {
        val DIN = PaceModel()
    }
}

/**
 * The walking time of a measured line at this pace: the one figure of every screen that times a walk (start sheet and
 * pill of « Aller vers », route summary, track sheet), so that two screens never give two times for the same line.
 */
fun PaceModel.walkMillis(stats: TrackStats): Long =
    walkMillis(stats.distance2dMeters, stats.ascentMeters, stats.descentMeters)
