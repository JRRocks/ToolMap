package fr.toolmap.core.sketch

import fr.toolmap.core.geo.LonLat
import fr.toolmap.core.track.PathStyle
import fr.toolmap.core.track.WaypointInk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SketchFromLineTest {
    private val ring =
        listOf(
            LonLat(2.30, 48.85),
            LonLat(2.35, 48.85),
            LonLat(2.35, 48.88),
            LonLat(2.30, 48.88),
            LonLat(2.30, 48.85),
        )

    @Test
    fun `a closed outline becomes one tinted zone through its corners, the repeated last point dropped`() {
        val zone = assertNotNull(SketchFromLine.zone(ring, PathStyle.DEFAULT_COLOR))
        assertEquals(SketchShape(closed = true, SketchFill.TINT), zone.shape)
        assertEquals(ring.dropLast(1).map { XY.of(it) }, zone.path.vertices(closed = true))
        assertEquals(4, zone.path.curves.size, "four sides, the closing one included")
        assertEquals(SketchPalette.COLORS[0], zone.style.color)
    }

    @Test
    fun `the outline is thin on a phone showing the whole zone and the sketch shows from that zoom`() {
        val zone = assertNotNull(SketchFromLine.zone(ring, PathStyle.DEFAULT_COLOR))
        val sketch = Sketch("Zone", listOf(zone))
        val shownFrom = assertNotNull(sketch.minVisibleZoom())
        // The ring is about 3.7 km wide: on 360 dp it fills the screen near zoom 12.
        assertTrue(shownFrom < 12.0, "shown from zoom $shownFrom")
        assertTrue(zone.style.widthMeters in 10.0..40.0, "${zone.style.widthMeters} m")
    }

    @Test
    fun `an open line is closed too, and too few points give nothing`() {
        assertNotNull(SketchFromLine.zone(ring.take(3), PathStyle.DEFAULT_COLOR))
        assertNull(SketchFromLine.zone(ring.take(2), PathStyle.DEFAULT_COLOR))
        assertNull(SketchFromLine.zone(listOf(ring[0], ring[0], ring[1], ring[0]), PathStyle.DEFAULT_COLOR))
    }

    @Test
    fun `a long outline is thinned to the vertex limit`() {
        val many =
            List(10_000) { i ->
                LonLat(
                    2.3 + 0.05 * kotlin.math.cos(i * 0.000628),
                    48.86 + 0.03 * kotlin.math.sin(i * 0.000628),
                )
            }
        val zone = assertNotNull(SketchFromLine.zone(many, PathStyle.DEFAULT_COLOR))
        assertTrue(zone.path.curves.size <= SketchFromLine.MAX_VERTICES, "${zone.path.curves.size}")
    }

    @Test
    fun `each ready colour of a folder maps to the sketch colour of the same name`() {
        val expected = listOf(0, 4, 3, 2, 1, 5).map { SketchPalette.COLORS[it] }
        assertEquals(expected, WaypointInk.PALETTE.take(6).map { SketchFromLine.nearestPaletteColor(it) })
    }

    @Test
    fun `the glyph of a waypoint of its own colour is white on a dark disc and near-black on a light one`() {
        assertEquals("summit", WaypointInk.glyphId("summit", 0xFF1E88E5.toInt()))
        assertEquals("summit", WaypointInk.glyphId("summit", 0xFF202124.toInt()))
        assertEquals("summit" + WaypointInk.DARK_SUFFIX, WaypointInk.glyphId("summit", 0xFFFDD835.toInt()))
        assertEquals("summit" + WaypointInk.DARK_SUFFIX, WaypointInk.glyphId("summit", 0xFFFFFFFF.toInt()))
    }
}
