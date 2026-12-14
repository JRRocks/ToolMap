package fr.toolmap.core.terrain

import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.MaskRaster
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TerrainRasterTest {
    private fun tanOf(degrees: Double): Float = tan(Math.toRadians(degrees)).toFloat()

    /** The gradient of a slope of [degrees] going down towards [bearing] (degrees from north, clockwise). */
    private fun slope(
        degrees: Double,
        bearing: Double,
    ): Pair<Float, Float> {
        val m = tan(Math.toRadians(degrees))
        val b = Math.toRadians(bearing)
        return (-sin(b) * m).toFloat() to (cos(b) * m).toFloat()
    }

    private fun alphasOf(
        slopes: List<Pair<Float, Float>>,
        mask: TerrainMask,
        elevations: FloatArray = FloatArray(slopes.size) { 2000f },
    ): List<Int> {
        val n = slopes.size
        val east = FloatArray(n) { slopes[it].first }
        val south = FloatArray(n) { slopes[it].second }
        // One row of n pixels repeated n times: rows do not change the slopes.
        val size = n
        val grid = { a: FloatArray -> FloatArray(size * size) { a[it % size] } }
        val elev = FloatArray(size * size) { elevations[it % size] }
        return TerrainRaster.alphas(elev, grid(east), grid(south), size, mask).take(size).map { it.toInt() and 0xFF }
    }

    @Test
    fun `without slope or aspect the bytes are those of the elevation mask`() {
        val random = Random(41)
        val size = 32
        val elevations = FloatArray(size * size) { 1400f + random.nextFloat() * 300f }
        val east = FloatArray(size * size) { random.nextFloat() - 0.5f }
        val south = FloatArray(size * size) { random.nextFloat() - 0.5f }
        for (mask in listOf(TerrainMask(1500, null), TerrainMask(null, 1550), TerrainMask(1450, 1600))) {
            assertContentEquals(
                MaskRaster.alphas(elevations, size, mask),
                TerrainRaster.alphas(elevations, east, south, size, mask),
            )
        }
    }

    @Test
    fun `a lower slope bound clears gentler slopes with a one degree ramp`() {
        val mask = TerrainMask(null, null, minSlope = 30)
        val slopes = listOf(10.0, 29.0, 30.0, 31.0, 45.0).map { slope(it, 0.0) }
        val limits = TerrainLimits.of(mask)
        assertEquals(tanOf(30.0), limits.lowTan)
        val alphas = alphasOf(slopes, mask)
        assertEquals(0, alphas[0])
        assertEquals(0, alphas[1])
        assertEquals(128, alphas[2], "on the bound: half")
        assertEquals(255, alphas[3])
        assertEquals(255, alphas[4])
    }

    @Test
    fun `an upper slope bound clears steeper slopes`() {
        val mask = TerrainMask(null, null, maxSlope = 45)
        val alphas = alphasOf(listOf(20.0, 44.0, 46.0, 60.0).map { slope(it, 90.0) }, mask)
        assertEquals(listOf(255, 255, 0, 0), alphas)
    }

    @Test
    fun `aspects are eight sectors of 45 degrees`() {
        val expected =
            mapOf(
                0.0 to TerrainMask.N,
                22.4 to TerrainMask.N,
                22.6 to TerrainMask.NE,
                45.0 to TerrainMask.NE,
                67.4 to TerrainMask.NE,
                67.6 to TerrainMask.E,
                90.0 to TerrainMask.E,
                135.0 to TerrainMask.SE,
                180.0 to TerrainMask.S,
                225.0 to TerrainMask.SW,
                270.0 to TerrainMask.W,
                315.0 to TerrainMask.NW,
                337.6 to TerrainMask.N,
            )
        for ((bearing, sector) in expected) {
            val (e, s) = slope(30.0, bearing)
            assertEquals(sector, TerrainRaster.sector(e, s), "bearing $bearing")
        }
    }

    @Test
    fun `flat terrain has no aspect and is not drawn under an aspect condition`() {
        val (e4, s4) = slope(4.0, 0.0)
        val (e6, s6) = slope(6.0, 0.0)
        assertEquals(0, TerrainRaster.sector(e4, s4))
        assertEquals(0, TerrainRaster.sector(0f, 0f))
        assertEquals(TerrainMask.N, TerrainRaster.sector(e6, s6))
        val alphas = alphasOf(listOf(e4 to s4, e6 to s6, 0f to 0f), TerrainMask(null, null, aspects = TerrainMask.N))
        assertEquals(listOf(0, 255, 0), alphas)
    }

    @Test
    fun `only the chosen aspects are drawn, with sharp edges`() {
        val mask = TerrainMask(null, null, aspects = TerrainMask.NW or TerrainMask.N or TerrainMask.NE or TerrainMask.E)
        val bearings = listOf(0.0, 45.0, 90.0, 135.0, 180.0, 225.0, 270.0, 315.0)
        assertEquals(listOf(255, 255, 255, 0, 0, 0, 0, 255), alphasOf(bearings.map { slope(35.0, it) }, mask))
    }

    @Test
    fun `the conditions combine with ET, the lowest opacity`() {
        val mask = TerrainMask(1500, null, minSlope = 30, aspects = TerrainMask.N)
        val slopes = listOf(slope(35.0, 0.0), slope(35.0, 180.0), slope(20.0, 0.0), slope(35.0, 0.0))
        val elevations = floatArrayOf(2000f, 2000f, 2000f, 1000f)
        // The fourth pixel is below the band; its neighbour's step makes the elevation edge soft, so check it alone.
        val alphas = alphasOf(slopes, mask, elevations)
        assertEquals(listOf(255, 0, 0, 0), alphas)
    }

    @Test
    fun `the gradient is copied at the DEM's own zoom and interpolated below`() {
        val grid = FloatArray(16) { (it % 4).toFloat() }
        val same = TerrainRaster.interpolate(grid, 4, DemWindow.of(5, 0, 0, maxDemZoom = 5), 4)
        assertContentEquals(grid, same)
        val finer = TerrainRaster.interpolate(grid, 4, DemWindow.of(5, 0, 0, maxDemZoom = 5), 8)
        assertContentEquals(MaskRaster.elevations(grid, 4, DemWindow.of(5, 0, 0, maxDemZoom = 5), 8), finer)
    }

    @Test
    fun `the tangent range of a gradient grid`() {
        val east = floatArrayOf(0.3f, 0f, -0.4f)
        val south = floatArrayOf(0.4f, 0.1f, 0f)
        val (low, high) = TerrainRaster.tangentRange(east, south)
        assertEquals(0.1f, low)
        assertEquals(0.5f, high)
    }

    /**
     * The quick sort of a tile with a minimum slope may say « nothing », never « all » (remark of the P41 coding
     * session, 2026-12-13): between the two steep sides of a narrow valley, the interpolated slope of a pixel is gentler
     * than that of the elevation points around it. The highest tangent of the points bounds every pixel from above.
     */
    @Test
    fun `in a narrow valley pixels are gentler than the points around, so a minimum slope never keeps all`() {
        val size = 8
        // A V valley running north-south, its bottom between columns 3 and 4: 45° on both sides (1 m down per metre,
        // pixels of 10 m, Horn's spans 8 × 10 m).
        val dem = FloatArray(size * size) { k -> kotlin.math.abs(k % size - 3.5f) * 10f }
        val spans = FloatArray(size) { 80f }
        val padded = Horn.pad(dem, size, List(8) { null })
        val east = FloatArray(size * size)
        val south = FloatArray(size * size)
        Horn.gradient(padded, size, spans, east, south)
        // The map tile one zoom finer, over the western half of the DEM tile: the valley bottom inside it.
        val window = DemWindow.of(11, 0, 0, maxDemZoom = 10)
        val (lowPixel, highPixel) =
            TerrainRaster.tangentRange(
                TerrainRaster.interpolate(east, size, window, size),
                TerrainRaster.interpolate(south, size, window, size),
            )
        val bound = Horn.maxTangent(padded, size, spans, window)
        assertEquals(tanOf(45.0), bound, 1e-6f)
        // Pixels near the bottom are gentler than 30° though the points on both sides are at 45°…
        assertTrue(lowPixel < tanOf(30.0))
        // … and no pixel is steeper than the bound of the points.
        assertTrue(highPixel <= bound)
        // So « dès 30° » keeps part of the tile, never all of it; « dès 50° » none of it.
        val from30 = TerrainMask(null, null, minSlope = 30)
        assertEquals(TerrainMask.Coverage.PART, TerrainRaster.coverage(from30, dem, size, window, padded, spans))
        val from50 = TerrainMask(null, null, minSlope = 50)
        assertEquals(TerrainMask.Coverage.NONE, TerrainRaster.coverage(from50, dem, size, window, padded, spans))
        // Even a tile whose points are all steep (the valley sides alone) is never « all » under a minimum slope.
        val sides = TerrainMask(null, null, minSlope = 10)
        assertEquals(TerrainMask.Coverage.PART, TerrainRaster.coverage(sides, dem, size, window, padded, spans))
    }
}
