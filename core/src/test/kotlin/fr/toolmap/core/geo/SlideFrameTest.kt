package fr.toolmap.core.geo

import kotlin.test.Test
import kotlin.test.assertEquals

class SlideFrameTest {
    private val waypoint = ScreenDisc(500.0, 1700.0, 24.0)

    @Test
    fun `a waypoint alone comes to the middle of the band`() {
        assertEquals(540.0 to 600.0, SlideFrame.target(waypoint, emptyList(), 200.0, 1000.0, 1080.0))
    }

    @Test
    fun `a far cone is framed with its waypoint`() {
        // The place of the shot 300 px below the waypoint, its cone 168 px around it.
        val cone = ScreenDisc(500.0, 2000.0, 168.0)
        val (x, y) = SlideFrame.target(waypoint, listOf(cone), 200.0, 1000.0, 1080.0)
        // Box: y from 1676 to 2168, centre 1922 → 600; the waypoint goes 222 px above the middle.
        assertEquals(378.0, y, 1e-9)
        // Box: x from 332 to 668, centred on 500: the waypoint stays in the middle across.
        assertEquals(540.0, x, 1e-9)
        val coneBottom = cone.y + (y - waypoint.y) + cone.radius
        assertEquals(true, coneBottom <= 1000.0)
    }

    @Test
    fun `a box taller than the band centres the waypoint as before`() {
        val cone = ScreenDisc(500.0, 2900.0, 168.0)
        assertEquals(540.0 to 600.0, SlideFrame.target(waypoint, listOf(cone), 200.0, 1000.0, 1080.0))
    }
}
