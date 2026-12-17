package fr.toolmap.core.sketch

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SketchHitTest {
    private val style = SketchStyle(SketchPalette.COLORS[0], 2.0, 2.0)
    private val square = listOf(XY(0.0, 0.0), XY(100.0, 0.0), XY(100.0, 100.0), XY(0.0, 100.0))

    @Test
    fun aTapInsideAZoneOrBesideASideFindsTheTopmostShape() {
        val zone = RawStroke(style, square, SketchShape(closed = true, fill = SketchFill.TINT))
        val inner = RawStroke(style, listOf(XY(40.0, 40.0), XY(60.0, 40.0), XY(50.0, 60.0)), SketchShape(true))
        val line = RawStroke(style, listOf(XY(200.0, 0.0), XY(300.0, 0.0)), SketchShape(closed = false))
        val pen = RawStroke(style, listOf(XY(0.0, 500.0), XY(100.0, 500.0)))
        val strokes = listOf(zone, inner, line, pen)
        assertEquals(0, SketchHit.shapeAt(strokes, XY(10.0, 10.0), reach = 5.0))
        assertEquals(1, SketchHit.shapeAt(strokes, XY(50.0, 45.0), reach = 5.0))
        assertEquals(0, SketchHit.shapeAt(strokes, XY(-4.0, 50.0), reach = 5.0))
        assertEquals(2, SketchHit.shapeAt(strokes, XY(250.0, 4.0), reach = 5.0))
        assertNull(SketchHit.shapeAt(strokes, XY(250.0, 20.0), reach = 5.0))
        // A pen stroke is never chosen: only shapes are.
        assertNull(SketchHit.shapeAt(strokes, XY(50.0, 500.0), reach = 5.0))
    }

    @Test
    fun aConvertedRouteIsAZoneThatATapFinds() {
        val ring =
            (0 until 360).map { a ->
                XY(
                    1000 * kotlin.math.cos(Math.toRadians(a.toDouble())),
                    1000 * kotlin.math.sin(Math.toRadians(a.toDouble())),
                )
            }
        val stroke = SketchFromLine.zone(ring.map { it.toLonLat() }, SketchPalette.COLORS[4])!!.toRaw()
        assertEquals(SketchShape(closed = true, fill = SketchFill.TINT), stroke.shape)
        assertEquals(0, SketchHit.shapeAt(listOf(stroke), XY(100.0, 100.0), reach = 1.0))
        assertNull(SketchHit.shapeAt(listOf(stroke), XY(2000.0, 0.0), reach = 1.0))
    }
}
