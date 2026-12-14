package fr.toolmap.core.terrain

import fr.toolmap.core.layers.ZoomBar
import kotlin.math.PI
import kotlin.math.tan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TerrainPointTest {
    private val pixel = 20f

    /** The 3 × 3 elevations of a plane, [east] and [south] metres a metre, on pixels of [pixel] m. */
    private fun plane(
        east: Double,
        south: Double,
    ) = FloatArray(9) { k -> ((k % 3) * pixel * east + (k / 3) * pixel * south).toFloat() }

    private fun tanOf(degrees: Double) = tan(degrees * PI / 180)

    @Test
    fun `a plane rising to the east is a west facing slope of its angle`() {
        val point = TerrainPoint.of(plane(tanOf(30.0), 0.0), 8 * pixel)
        assertEquals(TerrainPoint(30, TerrainMask.W), point)
    }

    @Test
    fun `a plane rising to the south faces north, one rising to the north faces south`() {
        assertEquals(TerrainPoint(35, TerrainMask.N), TerrainPoint.of(plane(0.0, tanOf(35.0)), 8 * pixel))
        assertEquals(TerrainPoint(12, TerrainMask.S), TerrainPoint.of(plane(0.0, -tanOf(12.0)), 8 * pixel))
        assertEquals(TerrainMask.SW, TerrainPoint.of(plane(tanOf(20.0), -tanOf(20.0)), 8 * pixel).aspect)
    }

    @Test
    fun `flat ground has no aspect and a slope rounded to the degree`() {
        assertEquals(TerrainPoint(0, 0), TerrainPoint.of(FloatArray(9) { 1500f }, 8 * pixel))
        assertEquals(TerrainPoint(4, 0), TerrainPoint.of(plane(tanOf(4.4), 0.0), 8 * pixel))
        assertEquals(TerrainPoint(5, TerrainMask.E), TerrainPoint.of(plane(-tanOf(5.4), 0.0), 8 * pixel))
    }

    @Test
    fun `the 3 by 3 pixels go round the world and stop at the poles`() {
        val cells = TerrainPoint.cells(TerrainMaskTestPoint.NORTH_EDGE, -180.0, 2, 256)
        assertEquals(9, cells.size)
        // West of the first column is the last column of the last tile.
        assertEquals(TerrainPoint.Cell(3, 0, 255, 0), cells[0])
        assertEquals(TerrainPoint.Cell(0, 0, 0, 0), cells[1])
        assertEquals(TerrainPoint.Cell(0, 0, 1, 0), cells[2])
        // The row beyond the pole is the edge row again; the centre row is the first one.
        assertEquals(cells[3], cells[0])
        assertEquals(TerrainPoint.Cell(0, 0, 0, 1), cells[7])
        val inside = TerrainPoint.cells(45.0, 6.0, 13, 512)
        assertTrue(inside.all { it.column in 0 until 512 && it.row in 0 until 512 })
        assertEquals(inside[4].column + 1, inside[5].column)
    }

    @Test
    fun `the slope bar ends mean no limit`() {
        assertEquals(ZoomBar.Range(35, 60), SlopeBar.rangeOf(35, null))
        assertEquals(ZoomBar.Range(0, 45), SlopeBar.rangeOf(null, 45))
        assertEquals(null to null, SlopeBar.toBounds(ZoomBar.Range(0, 60)))
        assertEquals(35 to 45, SlopeBar.toBounds(ZoomBar.Range(35, 45)))
    }

    @Test
    fun `touching the rose lights and puts out sectors, never the last one`() {
        val noNorth = AspectRose.toggled(0, 0)
        assertEquals(TerrainMask.ALL_ASPECTS and TerrainMask.N.inv(), noNorth)
        assertEquals(0, AspectRose.toggled(noNorth, 0), "all 8 lit again is no condition")
        assertEquals(TerrainMask.S, AspectRose.toggled(TerrainMask.S, 4), "the last lit sector stays")
        assertTrue(AspectRose.isLit(0, 3))
        assertTrue(!AspectRose.isLit(TerrainMask.N, 1))
    }

    @Test
    fun `the pill names a run of neighbours or each sector`() {
        val nwToE = TerrainMask.NW or TerrainMask.N or TerrainMask.NE or TerrainMask.E
        assertEquals(AspectRose.Text.Run(7, 2), AspectRose.text(nwToE))
        assertEquals(AspectRose.Text.Each(listOf(0, 4)), AspectRose.text(TerrainMask.N or TerrainMask.S))
        assertEquals(AspectRose.Text.Each(listOf(5)), AspectRose.text(TerrainMask.SW))
        assertEquals(AspectRose.Text.All, AspectRose.text(0))
        assertEquals(AspectRose.Text.Run(1, 7), AspectRose.text(TerrainMask.ALL_ASPECTS and TerrainMask.N.inv()))
        assertEquals(5, AspectRose.indexOf(TerrainMask.SW))
        assertEquals(-1, AspectRose.indexOf(0))
    }
}

private object TerrainMaskTestPoint {
    const val NORTH_EDGE = 85.05
}
