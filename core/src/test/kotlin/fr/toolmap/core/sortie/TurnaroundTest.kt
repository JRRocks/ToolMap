package fr.toolmap.core.sortie

import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The example of docs/specs/sortie.md § 2.4, checked by the prototype `tools/sortie/demi_tour.py`. */
class TurnaroundTest {
    private val zone = ZoneId.of("Europe/Paris")
    private val metersPerDegree = Math.PI * Geodesy.EARTH_RADIUS_METERS / 180.0

    private fun at(
        h: Int,
        m: Int,
    ) = ZonedDateTime.of(2026, 12, 8, h, m, 0, 0, zone).toInstant().toEpochMilli()

    private fun hm(ms: Long): String {
        val t = ZonedDateTime.ofInstant(Instant.ofEpochMilli(ms), zone)
        return "%02d:%02d".format(t.hour, t.minute)
    }

    /** Nearest minute, as an arrival is shown. */
    private fun hmNearest(ms: Long) = hm(ms + 30_000)

    private val now = at(12, 5)
    private val ridges = at(16, 6)
    private val sunset = at(16, 48)

    /** From here (1511 m) to the summit (1932 m): 3.06 km, a steady 421 m climb, one point every 10 m. */
    private val ahead =
        WayAhead.of(
            List(307) {
                val m = minOf(it * 10.0, 3060.0)
                TrackPoint(0.0, m / metersPerDegree, 1511.0 + 421.0 * m / 3060.0)
            },
        )

    /** Done since the car park at 09:07: 5.20 km, 520 m up, 50 m down. */
    private val walked = Leg(5200.0, 520.0, 50.0)

    private val learned =
        PaceModel(
            Pace(flatMetersPerHour = 4200.0, upMetersPerHour = 330.0, downMetersPerHour = 480.0, pauseRatio = 0.12),
            learnedFrom = 8,
            dayFactor = 1.15,
        )

    private fun turn(
        deadline: Long,
        model: PaceModel = learned,
        mode: ReturnMode = ReturnMode.ROUND_TRIP,
    ) = Turnaround.compute(now, ahead, walked, mode, deadline, model)

    @Test
    fun `the way ahead reads its length, climb and elevation`() {
        assertEquals(3060.0, ahead.length, 0.5)
        assertEquals(421.0, ahead.legTo(ahead.length).ascent, 0.5)
        assertEquals(1511.0 + 421.0 / 2, ahead.elevationAt(1530.0)!!, 0.5)
        assertTrue(ahead.hasElevation)
    }

    @Test
    fun `learned pace, last sun 16_06 - turn back before 13_00, 1_3 km from here, near 1696 m`() {
        val r = assertIs<TurnaroundResult.TurnBefore>(turn(ridges))
        assertEquals("13:00", hm(r.turnBy))
        assertEquals("13:00", hm(r.turnByExact))
        assertEquals("1,3", "%.1f".format(java.util.Locale.FRANCE, r.metersAhead / 1000))
        assertEquals(1696.0, r.elevation!!, 6.0)
        assertEquals("14:12", hmNearest(r.targetArrival))
        assertEquals("18:11", hmNearest(r.homeViaTarget))
    }

    @Test
    fun `margins of 15 and 30 minutes`() {
        assertEquals("12:50", hm(assertIs<TurnaroundResult.TurnBefore>(turn(ridges - 15 * 60_000)).turnBy))
        assertEquals("12:40", hm(assertIs<TurnaroundResult.TurnBefore>(turn(ridges - 30 * 60_000)).turnBy))
    }

    @Test
    fun `DIN rule turns back at 13_20, computed 13_21, 2_2 km from here`() {
        val r = assertIs<TurnaroundResult.TurnBefore>(turn(ridges, PaceModel.DIN))
        assertEquals("13:20", hm(r.turnBy))
        assertEquals("13:21", hm(r.turnByExact))
        assertEquals("2,2", "%.1f".format(java.util.Locale.FRANCE, r.metersAhead / 1000))
        assertEquals("13:52", hmNearest(r.targetArrival))
    }

    @Test
    fun `sunset fallback turns back at 13_20, computed 13_24`() {
        val r = assertIs<TurnaroundResult.TurnBefore>(turn(sunset))
        assertEquals("13:20", hm(r.turnBy))
        assertEquals("13:24", hm(r.turnByExact))
    }

    @Test
    fun `the summit in time gives the time to leave it`() {
        val r = assertIs<TurnaroundResult.ReachTarget>(turn(at(17, 22), PaceModel.DIN))
        assertEquals("14:15", hm(r.leaveBy))
    }

    @Test
    fun `too late even turning back now`() {
        val r = assertIs<TurnaroundResult.TooLate>(turn(at(14, 0)))
        assertTrue(r.homeIfNow > at(14, 0))
    }

    @Test
    fun `a loop finished in time, or walked back the same way`() {
        val done = assertIs<TurnaroundResult.Arrival>(turn(at(20, 0), mode = ReturnMode.LOOP))
        assertEquals("14:12", hmNearest(done.arrival))
        // The end of the loop (14:12) is late for 13:30, and walking back the 5.2 km done takes longer: finish it.
        val late = assertIs<TurnaroundResult.Arrival>(turn(at(13, 30), mode = ReturnMode.LOOP))
        assertTrue(late.late)
        // A loop whose end is far: walking back the short way done is earlier and in time.
        val shortDone = Turnaround.compute(now, ahead, Leg(800.0, 20.0, 0.0), ReturnMode.LOOP, at(13, 30), learned)
        val back = assertIs<TurnaroundResult.TurnBefore>(shortDone)
        assertTrue(back.sameWay)
    }

    @Test
    fun `one way says the arrival and whether it is late`() {
        val r = assertIs<TurnaroundResult.Arrival>(turn(ridges, mode = ReturnMode.ONE_WAY))
        assertEquals("14:12", hmNearest(r.arrival))
        assertTrue(!r.late)
        assertTrue(assertIs<TurnaroundResult.Arrival>(turn(at(14, 0), mode = ReturnMode.ONE_WAY)).late)
    }

    @Test
    fun `a way without elevations is timed on its distance`() {
        val flat = WayAhead.of(List(307) { TrackPoint(0.0, minOf(it * 10.0, 3060.0) / metersPerDegree) })
        assertTrue(!flat.hasElevation)
        assertNull(flat.elevationAt(100.0))
        val r = Turnaround.compute(now, flat, Leg(5200.0, 0.0, 0.0), ReturnMode.ROUND_TRIP, ridges, learned)
        assertIs<TurnaroundResult.ReachTarget>(r)
    }

    @Test
    fun `rounding down to 5 minutes`() {
        assertEquals(at(13, 20), Turnaround.floor5(at(13, 24) + 59_000))
    }

    @Test
    fun `loop or not from the ends of a track`() {
        val a = TrackPoint(45.0, 6.0)
        assertEquals(ReturnMode.LOOP, Turnaround.modeOfTrack(a, TrackPoint(45.001, 6.0), true))
        assertEquals(ReturnMode.ROUND_TRIP, Turnaround.modeOfTrack(a, TrackPoint(45.01, 6.0), true))
        assertEquals(ReturnMode.ONE_WAY, Turnaround.modeOfTrack(a, TrackPoint(45.01, 6.0), false))
    }

    @Test
    fun `one computation on a 2000 point line takes less than 5 ms`() {
        val long = WayAhead.of(List(2000) { TrackPoint(0.0, it * 5.0 / metersPerDegree, 1500.0 + it * 0.3) })
        repeat(50) { Turnaround.compute(now, long, walked, ReturnMode.ROUND_TRIP, ridges, learned) }
        val runs = 200
        val start = System.nanoTime()
        repeat(runs) { Turnaround.compute(now, long, walked, ReturnMode.ROUND_TRIP, ridges, learned) }
        val perRunMs = (System.nanoTime() - start) / 1e6 / runs
        println("Turnaround.compute, 2000 points: %.3f ms".format(perRunMs))
        assertTrue(perRunMs < 5.0, "$perRunMs ms")
    }

    @Test
    fun `states, one notification each, hysteresis of 10 minutes`() {
        val alert = TurnaroundAlert()
        val h = at(13, 0)

        fun before(turnBy: Long) =
            TurnaroundResult.TurnBefore(at(14, 12), turnBy, turnBy, 1300.0, 1696.0, at(16, 5), at(18, 11))
        assertEquals(TurnaroundAlert.Update(TurnaroundPhase.LARGE, null), alert.update(at(12, 5), before(h)))
        assertEquals(
            TurnaroundAlert.Update(TurnaroundPhase.SOON, TurnaroundPhase.SOON),
            alert.update(at(12, 30), before(h)),
        )
        assertEquals(TurnaroundAlert.Update(TurnaroundPhase.SOON, null), alert.update(at(12, 31), before(h)))
        // A level stretch: H gains 5 min, the alert stays amber.
        assertEquals(TurnaroundPhase.SOON, alert.update(at(12, 32), before(at(13, 5))).phase)
        // H gains 15 min: back to grey.
        assertEquals(TurnaroundPhase.LARGE, alert.update(at(12, 33), before(at(13, 15))).phase)
        // Amber again: no second notification.
        assertEquals(TurnaroundAlert.Update(TurnaroundPhase.SOON, null), alert.update(at(12, 50), before(at(13, 15))))
        assertEquals(
            TurnaroundAlert.Update(TurnaroundPhase.NOW, TurnaroundPhase.NOW),
            alert.update(at(13, 15), before(at(13, 15))),
        )
        alert.silence()
        val late = TurnaroundResult.TooLate(at(14, 12), at(16, 40), at(18, 11))
        assertEquals(TurnaroundAlert.Update(TurnaroundPhase.TOO_LATE, null), alert.update(at(13, 40), late))
        assertEquals(TurnaroundPhase.RETURNING, alert.update(at(13, 41), late, returning = true).phase)
    }

    @Test
    fun `a change of limit is not held by the hysteresis`() {
        val alert = TurnaroundAlert()
        val soon = TurnaroundResult.TurnBefore(at(14, 12), at(13, 0), at(13, 0), 1300.0, 1696.0, at(16, 5), at(18, 11))
        alert.update(at(12, 40), soon)
        val later = soon.copy(turnBy = at(13, 15), turnByExact = at(13, 15))
        assertEquals(TurnaroundPhase.SOON, alert.update(at(12, 41), later).phase)
        assertEquals(TurnaroundPhase.LARGE, alert.update(at(12, 42), later, limitChanged = true).phase)
    }
}
