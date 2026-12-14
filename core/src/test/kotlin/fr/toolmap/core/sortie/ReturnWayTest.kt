package fr.toolmap.core.sortie

import fr.toolmap.core.alert.FollowKind
import fr.toolmap.core.alert.FollowLine
import fr.toolmap.core.alert.FollowRef
import fr.toolmap.core.alert.FollowStatus
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReturnWayTest {
    private val m = Math.PI * Geodesy.EARTH_RADIUS_METERS / 180.0

    /** A straight path north, one point every 10 m from [fromMeters], one second apart from [t0]. */
    private fun north(
        fromMeters: Double,
        count: Int,
        t0: Long,
    ) = (0 until count).map { TrackPoint((fromMeters + it * 10.0) / m, 0.0, 1000.0, t0 + it * 1_000L) }

    @Test
    fun `the line over a gap of the GPS is walked back, as « Retour au départ » follows it`() {
        // 116 m, a gap of 9 min while walking 9 m more, then 203 m (the case of the essai of 0.4.717).
        val before = north(0.0, 12, 0L).map { it.copy(lat = it.lat * 116.0 / 110.0) }
        val after = north(125.0, 21, 600_000L).map { it.copy(lat = 125.0 / m + (it.lat - 125.0 / m) * 203.0 / 200.0) }
        val segments = listOf(before, after)
        val leg = ReturnWay.leg(segments)
        assertEquals(116.0 + 9.0 + 203.0, leg.meters, 0.5)
        // The same line as the one followed back, to the metre.
        val followed =
            FollowLine.of(
                FollowRef(FollowKind.TRACK, 1L, reversed = true, untilMillis = 1_000_000L),
                segments,
            )
        var length = 0.0
        for (i in 1 until followed.size) {
            length += Geodesy.distance(followed[i - 1].lat, followed[i - 1].lon, followed[i].lat, followed[i].lon)
        }
        assertEquals(length, leg.meters, 1e-6)
    }

    @Test
    fun `while it is followed, what is left of it, its climbs in proportion`() {
        val way = Leg(1_000.0, 200.0, 40.0)
        assertEquals(way, ReturnLeft.of(way, null))
        val half = ReturnLeft.of(way, FollowStatus(3.0, 600.0, 400.0, 1_000.0, offTrack = false, arrived = false))
        assertEquals(Leg(400.0, 80.0, 16.0), half)
        assertNull(ReturnLeft.of(Leg(30.0, 0.0, 0.0), null), "no way back under 50 m")
    }
}
