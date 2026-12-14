package fr.toolmap.core.avalanche

import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.layers.LayerStack
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BulletinTargetsTest {
    private val france = MassifMap.FRANCE

    @Test
    fun `only a visible risk layer follows the bulletin`() {
        assertFalse(BulletinTargets.follows(LayerStack().add("osm")))
        val stack = LayerStack().add("osm").add(RiskLayer.SOURCE_ID)
        assertTrue(BulletinTargets.follows(stack))
        assertFalse(BulletinTargets.follows(stack.setVisible("l2", false)))
    }

    @Test
    fun `a layer that follows the bulletin needs it, without the banner of the risk layer`() {
        val stack = LayerStack().add("osm").add(BulletinTargets.IGN_SLOPES)
        assertFalse(BulletinTargets.needs(stack))
        val following = stack.setBulletinOpacity("l2", true)
        assertTrue(following.layers[1].bulletinOpacity)
        assertTrue(BulletinTargets.needs(following))
        assertFalse(BulletinTargets.follows(following))
        assertFalse(BulletinTargets.needs(following.setVisible("l2", false)))
        val snow = stack.setSnowLine("l1", true)
        assertTrue(snow.layers[0].displaySnowLine)
        assertTrue(BulletinTargets.needs(snow))
        assertTrue(BulletinTargets.needs(LayerStack().add(RiskLayer.SOURCE_ID)))
    }

    @Test
    fun `the massifs on a screen of Chamonix, none on a screen of Paris`() {
        val chamonix = BulletinTargets.inBox(france, 45.88, 6.82, 45.96, 6.92)
        assertTrue(3 in chamonix, chamonix.toString())
        assertTrue(chamonix.none { it > 40 }, "no Pyrenean massif: $chamonix")
        assertEquals(emptySet(), BulletinTargets.inBox(france, 48.80, 2.25, 48.90, 2.42))
    }

    @Test
    fun `an offline zone asks the massifs of its box, a corridor widened by its radius`() {
        val rectangle = ZoneShape.Rectangle(west = 6.82, south = 45.88, east = 6.92, north = 45.96)
        assertEquals(BulletinTargets.inBox(france, 45.88, 6.82, 45.96, 6.92), BulletinTargets.ofZone(france, rectangle))
        // A track from Paris towards the north: far from any massif, whatever its width.
        val far = listOf(ZoneShape.Point(2.35, 48.85), ZoneShape.Point(2.40, 48.95))
        assertEquals(emptySet(), BulletinTargets.ofZone(france, ZoneShape.Corridor(far, 5_000.0)))
        // A point just outside a massif's box: the corridor's radius brings the massif in.
        val massif = requireNotNull(france[3])
        val west = massif.west / 1e6 - 0.02
        val mid = (massif.south + massif.north) / 2e6
        val near = listOf(ZoneShape.Point(west, mid), ZoneShape.Point(west - 0.01, mid))
        assertFalse(3 in BulletinTargets.ofZone(france, ZoneShape.Polygon(near + ZoneShape.Point(west, mid + 0.01))))
        assertTrue(3 in BulletinTargets.ofZone(france, ZoneShape.Corridor(near, 3_000.0)))
    }

    @Test
    fun `the daily round is at 16 30 French time, today if still ahead, else tomorrow`() {
        // 13 December, winter time: UTC+1.
        assertEquals(
            Instant.parse("2026-12-13T15:30:00Z"),
            BulletinTargets.nextDaily(Instant.parse("2026-12-13T10:00:00Z")),
        )
        assertEquals(
            Instant.parse("2026-12-14T15:30:00Z"),
            BulletinTargets.nextDaily(Instant.parse("2026-12-13T15:30:00Z")),
        )
        // Summer time (UTC+2).
        assertEquals(
            Instant.parse("2027-04-01T14:30:00Z"),
            BulletinTargets.nextDaily(Instant.parse("2027-04-01T06:00:00Z")),
        )
    }
}
