package fr.toolmap.core.sortie

import fr.toolmap.core.relief.Horizon
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.SyntheticRelief
import fr.toolmap.core.track.TrackPoint
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The last sun of the relief at the arrival point for the turnaround time (P41.6.8, spec of the outing § 2.3). */
class ArrivalTerrainTest {
    private val lat = 45.92
    private val lon = 6.87
    private val zone = ZoneId.of("Europe/Paris")
    private val day = LocalDate.of(2026, 12, 8)

    /** A high ridge 3 km to the south-west: it hides the afternoon sun well before the sunset. */
    private val ridge: (Double, Double) -> Double = { e, n ->
        val a = Math.toRadians(225.0)
        val x = (e * sin(a) + n * cos(a) - 3_000.0) / 1_500.0
        1_000.0 + 900.0 * exp(-x * x)
    }

    private fun horizon(relief: SyntheticRelief) = Horizon.of(ReliefGrid(relief), lat, lon)

    @Test
    fun `no elevation near the point, the relief is missing`() {
        val none = SyntheticRelief(lat, lon, missing = { _, _, _ -> true }, elevation = ridge)
        assertEquals(TerrainSunInfo.Missing, ArrivalTerrain.of(horizon(none), lat, lon, day, zone))
        assertEquals(TerrainSunInfo.Missing, ArrivalTerrain.of(null, lat, lon, day, zone))
    }

    @Test
    fun `whole horizon, the last sun behind the ridge before the sunset, without a reach`() {
        val info =
            assertIs<TerrainSunInfo.Known>(
                ArrivalTerrain.of(horizon(SyntheticRelief(lat, lon, elevation = ridge)), lat, lon, day, zone),
            )
        val last = assertNotNull(info.lastSun)
        val sunset = assertNotNull(ReturnLimit.sunDay(day, zone, lat, lon).sunset)
        assertTrue(last < sunset - 30 * 60_000L, "last sun ${last - sunset} ms from the sunset")
        assertNull(info.reachKm)
    }

    @Test
    fun `elevations missing beyond 12 km to the west, the reach is said and the last sun is never earlier`() {
        val base = SyntheticRelief(lat, lon, elevation = ridge)
        val full = assertIs<TerrainSunInfo.Known>(ArrivalTerrain.of(horizon(base), lat, lon, day, zone))
        val holed =
            SyntheticRelief(
                lat,
                lon,
                missing = { z, x, _ -> x < base.tileOf(z, -12_000.0, 0.0).first },
                elevation = ridge,
            )
        val partial = assertIs<TerrainSunInfo.Known>(ArrivalTerrain.of(horizon(holed), lat, lon, day, zone))
        val reach = assertNotNull(partial.reachKm)
        assertTrue(reach in 3.0..20.0, "reach $reach km")
        assertTrue(assertNotNull(partial.lastSun) >= assertNotNull(full.lastSun))
    }

    @Test
    fun `the outing takes the relief of its arrival point and the day of its arrival`() {
        val h = horizon(SyntheticRelief(lat, lon, elevation = ridge))
        val start = TrackPoint(lat, lon, 1_000.0)
        val now = ZonedDateTime.of(day, java.time.LocalTime.of(9, 0), zone).toInstant().toEpochMilli()
        val asked = mutableListOf<Pair<TrackPoint, LocalDate>>()
        val way = List(31) { TrackPoint(lat + it * 100.0 / 111_195.0, lon, 1_000.0 + it * 10.0) }
        val state =
            assertNotNull(
                TurnaroundOuting(start, now, ReturnMode.ROUND_TRIP, zone).update(
                    now,
                    way,
                    Leg.ZERO,
                    PaceModel.DIN,
                    LimitChoice(),
                    terrainAt = { p, d ->
                        asked += p to d
                        ArrivalTerrain.of(h, p.lat, p.lon, d, zone)
                    },
                ),
            )
        assertEquals(listOf(start to day), asked)
        assertEquals(LimitSource.LAST_SUN, state.limit.source)
        assertNull(state.limit.fallback)
        // Without the relief: the sunset, said (choice 15 A).
        val missing =
            assertNotNull(
                TurnaroundOuting(start, now, ReturnMode.ROUND_TRIP, zone)
                    .update(now, way, Leg.ZERO, PaceModel.DIN, LimitChoice(), terrainAt = {
                        _,
                        _,
                        ->
                        TerrainSunInfo.Missing
                    }),
            )
        assertEquals(LimitFallback.NO_RELIEF, missing.limit.fallback)
    }
}
