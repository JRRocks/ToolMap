package fr.toolmap.core.route

import fr.toolmap.core.quiet.Polygon
import fr.toolmap.core.quiet.QuietPeriod
import fr.toolmap.core.quiet.QuietZone
import fr.toolmap.core.quiet.Ring
import fr.toolmap.core.quiet.ZoneShape
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackOps
import fr.toolmap.core.track.TrackPoint
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A route and the quiet zones (P41.13.4): meters inside, zones crossed in a month, the avoided zones of the editor. */
class ZoneCrossingTest {
    /** A square of [side] degrees whose south-west corner is at [lon], [lat]. */
    private fun square(
        lon: Double,
        lat: Double,
        side: Double,
        hole: Boolean = false,
    ): ZoneShape {
        val rings =
            mutableListOf(Ring(doubleArrayOf(lon, lat, lon + side, lat, lon + side, lat + side, lon, lat + side)))
        if (hole) {
            val q = side / 4
            rings +=
                Ring(
                    doubleArrayOf(
                        lon + q,
                        lat + q,
                        lon + 3 * q,
                        lat + q,
                        lon + 3 * q,
                        lat + 3 * q,
                        lon + q,
                        lat + 3 * q,
                    ),
                )
        }
        return ZoneShape(listOf(Polygon(rings)))
    }

    private fun zone(
        id: Long,
        shape: ZoneShape,
        months: Int = QuietPeriod.ALL_MONTHS,
        practices: List<Int> = listOf(1),
        species: Long? = 7,
    ) = QuietZone(id, "Chamois", "", months, practices, species, null, null, null, emptyList(), shape)

    private val line = listOf(TrackPoint(45.005, 5.99), TrackPoint(45.005, 6.02))

    @Test
    fun `the meters inside are those of the line between the edges, holes left out`() {
        val shape = square(6.0, 45.0, 0.01)
        val inside = ZoneCrossing.metersInside(line, shape)
        val expected = Geodesy.distance(45.005, 6.0, 45.005, 6.01)
        assertEquals(expected, inside, 0.5)
        // A hole of half the side leaves half of it.
        assertEquals(expected / 2, ZoneCrossing.metersInside(line, square(6.0, 45.0, 0.01, hole = true)), 0.5)
        // Wholly inside, many points: the whole length.
        val within = (0..10).map { TrackPoint(45.002, 6.001 + it * 0.0008) }
        assertEquals(Geodesy.distance(45.002, 6.001, 45.002, 6.009), ZoneCrossing.metersInside(within, shape), 0.5)
        // Beside it: nothing.
        assertEquals(0.0, ZoneCrossing.metersInside(listOf(TrackPoint(45.02, 5.99), TrackPoint(45.02, 6.02)), shape))
    }

    @Test
    fun `the zones crossed are those in force on land that month, rules always, in the order of the route`() {
        val first = zone(1, square(6.0, 45.0, 0.005))
        val second = zone(2, square(6.012, 45.0, 0.005))
        // December to March only.
        val winter = zone(3, square(6.006, 45.0, 0.004), months = QuietPeriod.maskOf(List(12) { it < 3 || it == 11 })!!)
        val air = zone(4, square(6.0, 45.0, 0.02), practices = listOf(3))
        val rule = zone(5, square(6.015, 45.0, 0.01), practices = emptyList(), species = null)
        val zones = listOf(second, rule, winter, air, first)
        val low = listOf(TrackPoint(45.002, 5.99), TrackPoint(45.002, 6.03))
        assertEquals(listOf(1L, 3L, 2L, 5L), ZoneCrossing.crossings(low, zones, 1).map { it.zone.id })
        assertEquals(listOf(1L, 2L, 5L), ZoneCrossing.crossings(low, zones, 7).map { it.zone.id })
        // A zone that names no practice is kept.
        assertEquals(
            1,
            ZoneCrossing.crossings(low, listOf(zone(6, square(6.0, 45.0, 0.01), practices = emptyList())), 7).size,
        )
        assertTrue(ZoneCrossing.crossings(low.take(1), zones, 1).isEmpty())
    }

    @Test
    fun `the period ends with the last month of its run, across the year too`() {
        val winter = zone(1, square(6.0, 45.0, 0.01), months = QuietPeriod.maskOf(List(12) { it < 3 || it == 11 })!!)
        assertEquals(3, ZoneCrossing.untilMonth(winter, 12))
        assertEquals(3, ZoneCrossing.untilMonth(winter, 2))
        assertNull(ZoneCrossing.untilMonth(winter, 7))
    }

    @Test
    fun `an avoided zone goes to BRouter as weighted polygons, its outer rings only`() {
        val shape =
            ZoneShape(listOf(square(6.0, 45.0, 0.01, hole = true).polygons[0], square(6.1, 45.0, 0.01).polygons[0]))
        val area = assertNotNull(AvoidArea.of(zone(9, shape)))
        assertEquals(2, area.rings.size)
        assertEquals(4, area.rings[0].size)
        assertEquals(
            "6.0000000,45.0000000,6.0100000,45.0000000,6.0100000,45.0100000,6.0000000,45.0100000,100|" +
                "6.1000000,45.0000000,6.1100000,45.0000000,6.1100000,45.0100000,6.1000000,45.0100000,100",
            AvoidArea.polygons(listOf(area)),
        )
        assertTrue(area.contains(45.005, 6.005))
        assertTrue(area.crosses(line))
        assertFalse(area.crosses(listOf(TrackPoint(45.02, 5.99), TrackPoint(45.02, 6.02))))
        assertEquals("", AvoidArea.polygons(emptyList()))
    }

    private fun stop(i: Int) = RouteStop(45.005, 5.99 + i * 0.03)

    /** BRouter's answer: through the zone without area, round it by the north with one. */
    private fun RoutePlanEditor.computeAll() {
        while (true) {
            val i = plan.pending.firstOrNull() ?: return
            val from = plan.stops[i]
            val to = plan.stops[i + 1]
            val points =
                if (plan.key(i).polygons.isEmpty()) {
                    listOf(from.point, to.point)
                } else {
                    listOf(from.point, TrackPoint(45.02, 5.99), TrackPoint(45.02, 6.02), to.point)
                }
            applyResult(plan.key(i), LegResult.Ok(points, if (plan.key(i).polygons.isEmpty()) 60_000 else 90_000))
        }
    }

    @Test
    fun `avoiding a zone asks again for the legs through it, and the way without it gives the detour`() {
        val area = AvoidArea.of(zone(9, square(6.0, 45.0, 0.01)))!!
        val e = RoutePlanEditor()
        e.add(stop(0))
        e.add(stop(1))
        e.add(stop(2))
        e.computeAll()
        assertNull(e.withoutAreas())
        assertTrue(e.addAreas(listOf(area)))
        assertFalse(e.addAreas(listOf(area)))
        assertEquals(listOf(0), e.plan.pending)
        assertEquals(AvoidArea.polygons(listOf(area)), e.plan.key(0).polygons)
        e.computeAll()
        assertFalse(area.crosses(e.plan.geometry))
        val before = assertNotNull(e.withoutAreas())
        assertTrue(before.areas.isEmpty())
        assertTrue(area.crosses(before.geometry))
        assertTrue(TrackOps.length(e.plan.geometry) > TrackOps.length(before.geometry))
        // Undo and remove bring the way through the zone back from the cache.
        assertTrue(e.removeArea(0))
        assertTrue(e.plan.pending.isEmpty())
        assertTrue(area.crosses(e.plan.geometry))
        e.undo()
        assertEquals(listOf(area), e.plan.areas)
        assertTrue(e.clear())
        assertTrue(e.plan.areas.isEmpty())
    }

    @Test
    fun `avoided zones are kept in the plan of the route file`() {
        val area = AvoidArea.of(zone(9, square(6.0, 45.0, 0.01)))!!.copy(name = "Chamois & co")
        val e = RoutePlanEditor()
        e.add(stop(0))
        e.add(stop(1))
        e.computeAll()
        e.addAreas(listOf(area))
        e.computeAll()
        val extras = RoutePlanGpx.attach(emptyList(), e.plan)
        val back = assertNotNull(RoutePlanGpx.planOf(e.plan.geometry, extras))
        assertEquals(listOf(area), back.areas)
        assertEquals(e.plan.key(0), back.key(0))
    }

    @Test
    fun `the no-entry sign stands inside the zone, a bent one too`() {
        // A « U » open to the north: the middle of its box is in the notch, out of the zone.
        val u =
            listOf(
                TrackPoint(45.0, 6.0),
                TrackPoint(45.0, 6.03),
                TrackPoint(45.03, 6.03),
                TrackPoint(45.03, 6.02),
                TrackPoint(45.01, 6.02),
                TrackPoint(45.01, 6.01),
                TrackPoint(45.03, 6.01),
                TrackPoint(45.03, 6.0),
            )
        val area = AvoidArea(1, "U", listOf(u))
        assertFalse(area.contains(45.015, 6.015))
        val sign = area.signPoint
        assertTrue(area.contains(sign.lat, sign.lon), "$sign")
        val square = AvoidArea.of(zone(9, square(6.0, 45.0, 0.01)))!!
        assertEquals(45.005, square.signPoint.lat, 1e-9)
        assertEquals(6.005, square.signPoint.lon, 1e-9)
    }

    @Test
    fun `the sign moves aside from the position dot that would hide it, and stays inside`() {
        val square = AvoidArea.of(zone(9, square(6.0, 45.0, 0.01)))!!
        val first = square.signPoint
        // Far from the dot: the sign stays at the middle.
        assertEquals(first, square.signPoint(45.0, 6.0, 30.0))
        // The dot on the sign: another parallel, inside, at least 30 m away.
        val moved = square.signPoint(first.lat, first.lon, 30.0)
        assertTrue(moved != first)
        assertTrue(square.contains(moved.lat, moved.lon), "$moved")
        assertTrue(abs(moved.lat - first.lat) * 111_000 >= 30.0, "$moved")
        // The dot wider than the zone: the farthest spot tried, still inside.
        val far = square.signPoint(first.lat, first.lon, 5_000.0)
        assertTrue(square.contains(far.lat, far.lon), "$far")
    }

    @Test
    fun `the sign keeps clear of every mark over it, the position and the stops`() {
        val square = AvoidArea.of(zone(9, square(6.0, 45.0, 0.01)))!!
        val first = square.signPoint
        // A stop on the middle and the position on the first spot tried: the sign goes to the next one.
        val quarter = square.signPoint(first.lat, first.lon, 30.0)
        val moved = square.signPoint(listOf(first, quarter), 30.0)
        assertTrue(moved != first && moved != quarter, "$moved")
        assertTrue(square.contains(moved.lat, moved.lon), "$moved")
        assertEquals(first, square.signPoint(emptyList(), 30.0))
    }
}
