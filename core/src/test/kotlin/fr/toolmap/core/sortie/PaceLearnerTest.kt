package fr.toolmap.core.sortie

import fr.toolmap.core.record.TrackActivity
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.core.track.TrackStatsCalculator
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class PaceLearnerTest {
    private val now = 1_800_000_000_000L

    /** The walker of the example (docs/specs/sortie.md § 2.4): 4.2 km/h, 330 m/h up, 480 m/h down. */
    private val walker = Pace(flatMetersPerHour = 4200.0, upMetersPerHour = 330.0, downMetersPerHour = 480.0)

    /** Builds a walk east along the equator, 10 m a step, timed by [pace]. */
    private class Walk(
        val pace: Pace,
        startMillis: Long,
    ) {
        val points = ArrayList<TrackPoint>()
        var meters = 0.0
        var ele = 1000.0
        var time = startMillis
        private val metersPerDegree = Math.PI * Geodesy.EARTH_RADIUS_METERS / 180.0

        init {
            add()
        }

        private fun add() {
            points += TrackPoint(0.0, meters / metersPerDegree, ele, time)
        }

        /** [distance] meters at [slope], walked at [speedFactor] times the time [pace] gives. */
        fun go(
            distance: Double,
            slope: Double = 0.0,
            speedFactor: Double = 1.0,
        ): Walk {
            repeat((distance / 10).toInt()) {
                val dz = 10 * slope
                meters += 10
                ele += dz
                time += Math.round(pace.movingMillis(10.0, maxOf(dz, 0.0), maxOf(-dz, 0.0)) * speedFactor)
                add()
            }
            return this
        }

        /** Stands still for [millis], one fix a minute. */
        fun stop(millis: Long): Walk {
            var left = millis
            while (left > 0) {
                val step = minOf(60_000L, left)
                time += step
                left -= step
                add()
            }
            return this
        }

        fun track() = PaceTrack(listOf(points.toList()), time)
    }

    private fun typicalWalk(
        start: Long,
        pace: Pace = walker,
    ) = Walk(pace, start).go(3000.0).go(2000.0, 0.25).go(2000.0).go(2000.0, -0.25).go(1000.0)

    private fun assertNear(
        expected: Double,
        actual: Double,
        tolerance: Double = 0.02,
    ) = assertTrue(
        abs(actual - expected) / expected <= tolerance,
        "expected $expected ±${tolerance * 100}%, got $actual",
    )

    @Test
    fun `speeds of a synthetic walker are found within 2 percent`() {
        val learned = PaceLearner.learn(listOf(typicalWalk(now - 86_400_000L).track()), now)
        assertTrue(learned.flatLearned && learned.upLearned && learned.downLearned)
        assertEquals(1, learned.trackCount)
        assertNear(4200.0, learned.pace.flatMetersPerHour)
        assertNear(330.0, learned.pace.upMetersPerHour)
        assertNear(480.0, learned.pace.downMetersPerHour)
        assertEquals(0.0, learned.pace.pauseRatio, 1e-9)
    }

    @Test
    fun `a 20 minute stop leaves the moving time and goes to the pauses`() {
        val walk = Walk(walker, now - 86_400_000L).go(1500.0).stop(20 * 60_000L).go(1500.0)
        walk.go(2000.0, 0.25).go(2000.0).go(2000.0, -0.25).go(1000.0)
        val learned = PaceLearner.learn(listOf(walk.track()), now)
        assertNear(4200.0, learned.pace.flatMetersPerHour)
        val moving = walk.time - walk.points.first().timeMillis!! - 20 * 60_000L
        assertEquals(20 * 60_000.0 / moving, learned.pace.pauseRatio, 1e-3)
    }

    @Test
    fun `pauses are capped at 40 percent`() {
        val walk = typicalWalk(now - 86_400_000L).stop(5 * 3_600_000L)
        assertEquals(PaceLearner.PAUSE_MAX, PaceLearner.learn(listOf(walk.track()), now).pace.pauseRatio)
    }

    @Test
    fun `a class with less than 20 minutes keeps the DIN speed`() {
        // 3.6 km of flat (about 51 min) and a short climb (100 m of climb, about 18 min).
        val walk = Walk(walker, now - 86_400_000L).go(3600.0).go(250.0, 0.25)
        val learned = PaceLearner.learn(listOf(walk.track()), now)
        assertTrue(learned.flatLearned)
        assertFalse(learned.upLearned)
        assertFalse(learned.downLearned)
        assertNear(4200.0, learned.pace.flatMetersPerHour)
        assertEquals(TrackStatsCalculator.WALK_UP_METERS_PER_HOUR, learned.pace.upMetersPerHour)
        assertEquals(TrackStatsCalculator.WALK_DOWN_METERS_PER_HOUR, learned.pace.downMetersPerHour)
    }

    @Test
    fun `a stretch at 60 km per hour does not move the median`() {
        val walk = typicalWalk(now - 86_400_000L)
        val car = Pace(flatMetersPerHour = 60_000.0, upMetersPerHour = 30_000.0, downMetersPerHour = 30_000.0)
        val fast = walker.movingMillis(10.0, 0.0, 0.0) / car.movingMillis(10.0, 0.0, 0.0)
        walk.go(2000.0, speedFactor = 1 / fast)
        val learned = PaceLearner.learn(listOf(walk.track()), now)
        assertNear(4200.0, learned.pace.flatMetersPerHour)
    }

    @Test
    fun `a track without times is ignored`() {
        val timed = typicalWalk(now - 86_400_000L).track()
        val untimed = PaceTrack(timed.segments.map { s -> s.map { it.copy(timeMillis = null) } }, timed.endMillis)
        assertSame(LearnedPace.DIN, PaceLearner.learn(listOf(untimed), now))
        assertEquals(PaceModel.DIN, LearnedPace.DIN.model())
        assertTrue(LearnedPace.DIN.model().isDin)
    }

    @Test
    fun `old, short and extra tracks are left out`() {
        val old = typicalWalk(now - 3L * 365 * 86_400_000L, Pace(2000.0, 150.0, 250.0)).track()
        assertSame(LearnedPace.DIN, PaceLearner.learn(listOf(old), now))
        val short = Walk(walker, now - 86_400_000L).go(1500.0).track()
        assertSame(LearnedPace.DIN, PaceLearner.learn(listOf(short), now))
        val recent = List(10) { typicalWalk(now - (it + 1) * 86_400_000L).track() }
        val older = List(5) { typicalWalk(now - (it + 20) * 86_400_000L, Pace(2000.0, 150.0, 250.0)).track() }
        val learned = PaceLearner.learn(older + recent, now)
        assertEquals(10, learned.trackCount)
        assertNear(4200.0, learned.pace.flatMetersPerHour)
    }

    @Test
    fun `the learned pace times a walk the way the walker walked it`() {
        val learned = PaceLearner.learn(listOf(typicalWalk(now - 86_400_000L).track()), now)
        val model = learned.model()
        assertEquals(1, model.learnedFrom)
        val real = walker.movingMillis(3060.0, 421.0, 0.0)
        assertNear(real, model.walkMillis(3060.0, 421.0, 0.0).toDouble())
    }

    @Test
    fun `DIN model gives the same times as before`() {
        for ((d, up, down) in listOf(
            Triple(8260.0, 941.0, 0.0),
            Triple(3060.0, 421.0, 50.0),
            Triple(500.0, 0.0, 300.0),
        )) {
            assertEquals(TrackStatsCalculator.estimateWalkMillis(d, up, down), PaceModel.DIN.walkMillis(d, up, down))
        }
    }

    @Test
    fun `pauses and today's rhythm lengthen the time`() {
        val model = PaceModel(walker.copy(pauseRatio = 0.12), learnedFrom = 8, dayFactor = 1.15)
        val moving = walker.movingMillis(3060.0, 421.0, 0.0)
        assertEquals(Math.round(moving * 1.15 * 1.12), model.walkMillis(3060.0, 421.0, 0.0))
    }

    @Test
    fun `today's rhythm waits for 30 minutes and 1 km, then stays within bounds`() {
        val start = now - 3_600_000L
        assertNull(PaceLearner.dayFactor(listOf(Walk(walker, start).go(1500.0).points), walker))
        val usual = Walk(walker, start).go(4000.0)
        assertEquals(1.0, PaceLearner.dayFactor(listOf(usual.points), walker)!!, 0.01)
        val slower = Walk(walker, start).go(2000.0).go(2000.0, speedFactor = 1.15)
        assertEquals(1.15, PaceLearner.dayFactor(listOf(slower.points), walker)!!, 0.01)
        val crawling = Walk(walker, start).go(4000.0, speedFactor = 3.0)
        assertEquals(PaceLearner.DAY_FACTOR_MAX, PaceLearner.dayFactor(listOf(crawling.points), walker))
        val flying = Walk(walker, start).go(8000.0, speedFactor = 0.3)
        assertEquals(PaceLearner.DAY_FACTOR_MIN, PaceLearner.dayFactor(listOf(flying.points), walker))
    }

    @Test
    fun `activities share or keep their pace`() {
        assertEquals(PaceGroup.HIKE, PaceGroup.of(TrackActivity.WALK))
        assertEquals(PaceGroup.HIKE, PaceGroup.of(TrackActivity.HIKE))
        assertEquals(PaceGroup.RUN, PaceGroup.of(TrackActivity.TRAIL_RUN))
        assertEquals(PaceGroup.SNOWSHOE, PaceGroup.of(TrackActivity.SNOWSHOE))
        assertEquals(PaceGroup.SKIMO, PaceGroup.of(TrackActivity.SKIMO))
        assertNull(PaceGroup.of(TrackActivity.BICYCLE))
        assertNull(PaceGroup.of(null))
    }

    @Test
    fun `weighted median follows the weights`() {
        assertEquals(1.0, PaceLearner.weightedMedian(listOf(1.0 to 10.0, 2.0 to 1.0, 3.0 to 1.0)))
        assertEquals(2.0, PaceLearner.weightedMedian(listOf(1.0 to 1.0, 2.0 to 5.0, 3.0 to 1.0)))
    }
}
