package fr.toolmap.core.alert

import fr.toolmap.core.geo.LonLat
import fr.toolmap.core.record.Fix
import fr.toolmap.core.track.TrackPoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FollowRefTest {
    private val t0 = 1_797_066_480_000L

    /** A straight walk to the north, one point every 10 s and 10 m. */
    private fun walk(
        from: Int,
        count: Int,
    ): List<TrackPoint> =
        (from until from + count).map { i ->
            TrackPoint(
                45.0 + i * 9.0e-5,
                6.0,
                1000.0,
                t0 + i * 10_000L,
            )
        }

    private fun fix(
        p: TrackPoint,
        time: Long,
    ) = Fix(p.lat, p.lon, p.ele, time, accuracyMeters = 5.0)

    @Test
    fun `the until time is written and read back`() {
        val state = AlertState(follow = FollowRef(FollowKind.TRACK, 7L, reversed = true, untilMillis = t0))
        val text = AlertStateCodec.encode(state)
        assertTrue("\"untilMillis\":$t0" in text)
        assertEquals(state, AlertStateCodec.decodeOrEmpty(text))
    }

    @Test
    fun `a state saved before the field reads as before`() {
        val state = AlertStateCodec.decodeOrEmpty("""{"follow":{"kind":"TRACK","id":5,"reversed":true},"watches":[]}""")
        assertEquals(FollowRef(FollowKind.TRACK, 5L, reversed = true), state.follow)
        assertNull(state.follow?.untilMillis)
    }

    @Test
    fun `without an until time the whole line is followed`() {
        val segments = listOf(walk(0, 50), walk(50, 50))
        assertEquals(100, FollowLine.of(FollowRef(FollowKind.TRACK, 1L), segments).size)
    }

    @Test
    fun `the way back keeps only the points recorded until then`() {
        // Recorded until point 59; the recording goes on to point 119 (the way back is part of the outing).
        val segments = listOf(walk(0, 40), walk(40, 80))
        val ref = FollowRef(FollowKind.TRACK, 1L, reversed = true, untilMillis = t0 + 59 * 10_000L)
        val line = FollowLine.of(ref, segments)
        assertEquals(60, line.size)
        assertEquals(LonLat(6.0, 45.0 + 59 * 9.0e-5), line.last())
    }

    @Test
    fun `no arrival is announced when the way back starts`() {
        val points = walk(0, 120)
        val ref = FollowRef(FollowKind.TRACK, 1L, reversed = true, untilMillis = t0 + 119 * 10_000L)
        val engine = AlertEngine()
        engine.setFollow(TrackFollower(FollowLine.of(ref, listOf(points)), ref.reversed))
        val here = points.last()
        repeat(5) { i ->
            val update = engine.onFix(fix(here, t0 + (120 + i) * 10_000L))
            assertTrue(update.events.none { it == AlertEvent.Arrived }, "arrival at the start: ${update.events}")
        }
    }

    @Test
    fun `a dead end of the way out is left out of the way back`() {
        // 600 m north, a 200 m detour east and back on the same path, then 300 m north again.
        val out = mutableListOf<TrackPoint>()
        var time = t0

        fun add(
            lat: Double,
            lon: Double,
        ) {
            out += TrackPoint(lat, lon, 1000.0, time)
            time += 10_000L
        }
        for (i in 0..60) add(45.0 + i * 9.0e-5, 6.0)
        for (i in 1..20) add(45.0 + 60 * 9.0e-5, 6.0 + i * 1.27e-4)
        for (i in 19 downTo 0) add(45.0 + 60 * 9.0e-5 + 2.0e-6, 6.0 + i * 1.27e-4)
        for (i in 61..90) add(45.0 + i * 9.0e-5, 6.0)
        val ref = FollowRef(FollowKind.TRACK, 1L, reversed = true, untilMillis = time)
        val line = FollowLine.of(ref, listOf(out))
        assertTrue(line.all { it.lon < 6.0 + 3.0e-4 }, "the detour is still there")
        assertEquals(LonLat(6.0, 45.0 + 90 * 9.0e-5), line.last())
    }
}
