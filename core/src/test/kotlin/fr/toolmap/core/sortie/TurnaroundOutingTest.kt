package fr.toolmap.core.sortie

import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint
import kotlinx.serialization.json.Json
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The turnaround time of one outing: limit, states and notifications along the walk (P41.6.6). */
class TurnaroundOutingTest {
    private val zone = ZoneId.of("Europe/Paris")
    private val metersPerDegree = Math.PI * Geodesy.EARTH_RADIUS_METERS / 180.0
    private val start = TrackPoint(45.96353, 6.88888, 1041.0)

    private fun at(
        h: Int,
        m: Int,
    ) = ZonedDateTime.of(2026, 12, 8, h, m, 0, 0, zone).toInstant().toEpochMilli()

    /** [from] to [to] meters north of the start, climbing 941 m over 8.26 km, a point every 10 m. */
    private fun way(
        from: Double,
        to: Double = 8260.0,
    ): List<TrackPoint> =
        generateSequence(from) { it + 10.0 }.takeWhile { it < to }.plus(to).map { m ->
            TrackPoint(start.lat + m / metersPerDegree, start.lon, 1041.0 + 941.0 * m / 8260.0)
        }.toList()

    private fun walked(m: Double) = Leg(m, 941.0 * m / 8260.0, 0.0)

    private val pace = PaceModel.DIN

    @Test
    fun `the start sheet says the round trip without a state to notify`() {
        val state = TurnaroundOuting.preview(at(9, 7), way(0.0), ReturnMode.ROUND_TRIP, pace, LimitChoice(), zone)
        assertNotNull(state)
        assertNull(state.notify)
        // No relief yet: the sunset, and it is said (choice 15 A).
        assertEquals(LimitSource.SUNSET, state.limit.source)
        assertEquals(LimitFallback.NO_RELIEF, state.limit.fallback)
        assertTrue(state.hasElevation)
        assertEquals(at(9, 7), state.homeIfNow)
    }

    @Test
    fun `the states follow the walk and each is notified once`() {
        // A 16:00 limit: the round trip by the summit does not fit, a turnaround time falls on the way.
        val choice = LimitChoice(LimitSource.CHOSEN, chosenMinuteOfDay = 16 * 60)
        val outing = TurnaroundOuting(start, at(9, 7), ReturnMode.ROUND_TRIP, zone)
        val first = assertNotNull(outing.update(at(9, 7), way(0.0), Leg.ZERO, pace, choice))
        val turn = assertIs<TurnaroundResult.TurnBefore>(first.result)
        assertEquals(TurnaroundPhase.LARGE, first.phase)
        assertNull(first.notify)
        assertTrue(turn.home <= at(16, 0))

        // Walking at the planned pace: the same turnaround time, 25 minutes before it.
        val soonAt = turn.turnBy - 25 * 60_000L
        val done = turn.metersAhead * (soonAt - at(9, 7)) / (turn.turnByExact - at(9, 7))
        val soon = assertNotNull(outing.update(soonAt, way(done), walked(done), pace, choice))
        assertEquals(TurnaroundPhase.SOON, soon.phase)
        assertEquals(TurnaroundPhase.SOON, soon.notify)
        val again = assertNotNull(outing.update(soonAt + 30_000L, way(done), walked(done), pace, choice))
        assertNull(again.notify, "one notification per state")

        // At the turnaround point at the turnaround time: « Maintenant ».
        val there = turn.metersAhead
        val late = turn.turnByExact
        val now = assertNotNull(outing.update(late, way(there), walked(there), pace, choice))
        assertEquals(TurnaroundPhase.NOW, now.phase)
        assertEquals(TurnaroundPhase.NOW, now.notify)
        assertEquals(late + pace.walkMillis(there, 0.0, 941.0 * there / 8260.0), now.homeIfNow)

        // « Continuer »: no more notification, even when it becomes too late.
        outing.silence()
        val tooLate = assertNotNull(outing.update(at(15, 0), way(there), walked(there), pace, choice))
        assertEquals(TurnaroundPhase.TOO_LATE, tooLate.phase)
        assertNull(tooLate.notify)
        assertTrue(tooLate.silenced)
    }

    @Test
    fun `one way counts the arrival at the objective`() {
        val outing = TurnaroundOuting(start, at(9, 7), ReturnMode.ONE_WAY, zone)
        val state = assertNotNull(outing.update(at(9, 7), way(0.0), Leg.ZERO, pace, LimitChoice(LimitSource.SUNSET)))
        val arrival = assertIs<TurnaroundResult.Arrival>(state.result)
        assertFalse(arrival.late)
        assertEquals(TurnaroundPhase.LARGE, state.phase)
    }

    @Test
    fun `the alert is off by default and old settings read with the defaults`() {
        val old = Json { ignoreUnknownKeys = true }.decodeFromString<AppSettings>("""{"alerts":{"vibrate":false}}""")
        assertFalse(old.alerts.turnaroundEnabled)
        assertEquals(LimitChoice(), old.alerts.turnaroundChoice)
        assertFalse(old.alerts.turnaroundOneWay)
        val on = old.copy(alerts = old.alerts.copy(turnaroundEnabled = true, turnaroundLimit = LimitSource.CIVIL_DUSK))
        val back = Json.decodeFromString<AppSettings>(Json.encodeToString(AppSettings.serializer(), on))
        assertEquals(on.alerts, back.alerts)
    }
}
