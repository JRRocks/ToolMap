package fr.toolmap.core.route

import fr.toolmap.core.settings.AppSettingsCodec
import fr.toolmap.core.settings.WalkPaceChoice
import fr.toolmap.core.sortie.Pace
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.core.sortie.walkMillis
import fr.toolmap.core.track.TrackFormat
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.core.track.TrackStatsCalculator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

/** P41.6.5: one walking pace, the same time on every screen for the same line (docs/specs/sortie.md § 2.2, choice 4 A). */
class WalkTimeAgreementTest {
    /** 3.3 km to the north, climbing 600 m: a point every 0.001°, 20 m higher each time. */
    private val line = List(31) { TrackPoint(45.0 + it * 0.001, 6.0, 1000.0 + it * 20) }

    private val learned = PaceModel(Pace(4200.0, 330.0, 480.0, 0.12), learnedFrom = 8, dayFactor = 1.15)

    private fun times(pace: PaceModel): List<Long> {
        // « Aller vers »: what remains from the start of the way (start sheet and pill).
        val way = GoToWay(line, RoutingProfiles.HIKING, null, computedAtMillis = 0L)
        val goTo = assertNotNull(GoTo.progress(way, line[0].lat, line[0].lon, GoToRules(pace = pace))?.remainingMillis)
        // The route summary of the same line, drawn as one routed leg.
        val a = RouteStop(line.first().lat, line.first().lon)
        val b = RouteStop(line.last().lat, line.last().lon)
        val plan =
            RoutePlan(listOf(a, b), listOf(RouteLeg(RoutingProfiles.HIKING, LegMode.ROUTED, LegState.OK, line, null)))
        val route = assertNotNull(RouteSummary.of(plan, RoutingProfiles.HIKING, pace).durationMillis)
        // The track sheet of the same line.
        val track = pace.walkMillis(TrackStatsCalculator.compute(listOf(line)))
        return listOf(goTo, route, track)
    }

    @Test
    fun `the start sheet, the route summary and the track sheet give one time for one line`() {
        val learnedTimes = times(learned)
        assertEquals(1, learnedTimes.toSet().size, "$learnedTimes")
        val din = times(PaceModel.DIN)
        assertEquals(1, din.toSet().size, "$din")
        assertNotEquals(din.first(), learnedTimes.first())
        // The DIN rule gives the times of before to the millisecond.
        assertEquals(TrackStatsCalculator.compute(listOf(line)).estimatedWalkMillis, din.first())
    }

    @Test
    fun `the pill keeps a duration in one piece`() {
        assertEquals("2 h 07", TrackFormat.duration(7_620_000L, unbroken = true))
        assertEquals("45 min", TrackFormat.duration(2_700_000L, unbroken = true))
        assertEquals("2 h 07", TrackFormat.duration(7_620_000L))
    }

    @Test
    fun `settings saved before the walking pace read as learned`() {
        val old = AppSettingsCodec.decodeOrDefault("""{"placemarks":{"goToProfile":"hiking-mountain"}}""")
        assertEquals(WalkPaceChoice.LEARNED, old.placemarks.goToPace)
        val din = old.copy(placemarks = old.placemarks.copy(goToPace = WalkPaceChoice.DIN))
        assertEquals(
            WalkPaceChoice.DIN,
            AppSettingsCodec.decodeOrDefault(AppSettingsCodec.encode(din)).placemarks.goToPace,
        )
    }
}
