package fr.toolmap.core.terrain

import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.MaskRaster
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TerrainRasterTest {
    private val size = 32
    private val res = 10.0

    /** A plane tile, [size]², pixel (i, j) at [ox] + i, [oy] + j: elevation = 1000 + east × x + south × y metres. */
    private fun plane(
        east: Double,
        south: Double,
        ox: Int = 0,
        oy: Int = 0,
    ): FloatArray =
        FloatArray(size * size) { p ->
            val x = (ox + p % size) * res
            val y = (oy + p / size) * res
            (1000.0 + east * x + south * y).toFloat()
        }

    /** The plane's eight neighbour tiles, all present. */
    private fun neighbours(
        east: Double,
        south: Double,
    ): Array<FloatArray?> =
        arrayOf(
            plane(east, south, -size, -size),
            plane(east, south, 0, -size),
            plane(east, south, size, -size),
            plane(east, south, -size, 0),
            plane(east, south, size, 0),
            plane(east, south, -size, size),
            plane(east, south, 0, size),
            plane(east, south, size, size),
        )

    private fun gradient(
        dem: FloatArray,
        around: Array<FloatArray?>,
    ): Pair<FloatArray, FloatArray> {
        val e = FloatArray(size * size)
        val s = FloatArray(size * size)
        Horn.gradient(Horn.window(dem, size, around), size, DoubleArray(size) { res }, e, s)
        return e to s
    }

    /** Gradient of a plane going down at [slope]° towards [towards]° (0 = north, 90 = east). */
    private fun facing(
        slope: Double,
        towards: Double,
    ): Pair<Double, Double> {
        val t = tan(Math.toRadians(slope))
        val a = Math.toRadians(towards)
        // Down towards (sin a, cos a) in (east, north): dz/d east = −t sin a, dz/d south = +t cos a.
        return -t * sin(a) to t * cos(a)
    }

    @Test
    fun `the gradient of an inclined plane is its slope, inside and on the edges`() {
        val (ge, gs) = facing(35.0, 0.0)
        val (e, s) = gradient(plane(ge, gs), neighbours(ge, gs))
        for (p in e.indices) {
            assertEquals(ge.toFloat(), e[p], 1e-4f)
            assertEquals(gs.toFloat(), s[p], 1e-4f)
        }
        val t = sqrt(e[size * 5 + 5] * e[size * 5 + 5] + s[size * 5 + 5] * s[size * 5 + 5])
        assertEquals(tan(Math.toRadians(35.0)).toFloat(), t, 1e-4f)
    }

    @Test
    fun `without neighbours the edge repeats the tile and the slope is gentler there, still continuous`() {
        val (ge, gs) = facing(30.0, 90.0)
        val (e, _) = gradient(plane(ge, gs), arrayOfNulls(8))
        val inside = e[size * 10 + 10]
        assertEquals(ge.toFloat(), inside, 1e-4f)
        val edge = e[size * 10]
        assertEquals(ge.toFloat() / 2, edge, 1e-4f)
        for (p in e.indices) assertTrue(abs(e[p]) <= abs(ge.toFloat()) + 1e-4f)
    }

    @Test
    fun `each of the eight aspects is told from the gradient`() {
        val thresholds = TerrainMask(null, null, aspects = Aspect.ALL).thresholds()
        val expected =
            listOf(0.0 to 0, 45.0 to 1, 90.0 to 2, 135.0 to 3, 180.0 to 4, 225.0 to 5, 270.0 to 6, 315.0 to 7)
        for ((towards, sector) in expected) {
            val (ge, gs) = facing(30.0, towards)
            assertEquals(sector, TerrainRaster.sector(ge.toFloat(), gs.toFloat(), thresholds), "towards $towards")
        }
    }

    @Test
    fun `a slope exactly on 22,5 degrees goes to the cardinal sector`() {
        val thresholds = TerrainMask(null, null, aspects = Aspect.ALL).thresholds()
        val t = thresholds.tanSector
        // Down towards north-north-east: east = t, north = 1.
        assertEquals(TerrainRaster.SECTOR_N, TerrainRaster.sector(-t, 1f, thresholds))
        assertEquals(TerrainRaster.SECTOR_E, TerrainRaster.sector(-1f, t, thresholds))
        assertEquals(TerrainRaster.SECTOR_S, TerrainRaster.sector(t, -1f, thresholds))
        assertEquals(TerrainRaster.SECTOR_W, TerrainRaster.sector(1f, -t, thresholds))
        assertEquals(TerrainRaster.SECTOR_NE, TerrainRaster.sector(-t * 1.01f, 1f, thresholds))
    }

    @Test
    fun `flat ground has no aspect and is left out by an aspect condition`() {
        val mask = TerrainMask(null, null, aspects = Aspect.ALL)
        val thresholds = mask.thresholds()
        val (ge, gs) = facing(4.0, 0.0)
        assertEquals(TerrainRaster.FLAT, TerrainRaster.sector(ge.toFloat(), gs.toFloat(), thresholds))
        val (e, s) = gradient(plane(ge, gs), neighbours(ge, gs))
        val alphas = TerrainRaster.alphasReference(plane(ge, gs), e, s, size, mask, thresholds)
        assertTrue(alphas.all { it == 0.toByte() })
    }

    @Test
    fun `slope and aspect conditions on known planes`() {
        val (ge, gs) = facing(35.0, 0.0)
        val dem = plane(ge, gs)
        val (e, s) = gradient(dem, neighbours(ge, gs))

        fun alphas(mask: TerrainMask) = TerrainRaster.alphasReference(dem, e, s, size, mask, mask.thresholds())
        val opaque = (-1).toByte()
        assertTrue(alphas(TerrainMask(null, null, minSlope = 30)).all { it == opaque })
        assertTrue(alphas(TerrainMask(null, null, minSlope = 40)).all { it == 0.toByte() })
        assertTrue(alphas(TerrainMask(null, null, maxSlope = 40)).all { it == opaque })
        assertTrue(alphas(TerrainMask(null, null, maxSlope = 30)).all { it == 0.toByte() })
        assertTrue(alphas(TerrainMask(null, null, aspects = Aspect.N or Aspect.S)).all { it == opaque })
        assertTrue(alphas(TerrainMask(null, null, aspects = Aspect.NE or Aspect.NW)).all { it == 0.toByte() })
        // On the bound, half way up the ramp.
        val (be, bs) = facing(30.0, 180.0)
        val onBound = plane(be, bs)
        val (e2, s2) = gradient(onBound, neighbours(be, bs))
        val half = TerrainMask(null, null, minSlope = 30)
        val mid = TerrainRaster.alphasReference(onBound, e2, s2, size, half, half.thresholds())
        for (a in mid) assertEquals(128.0, (a.toInt() and 0xFF).toDouble(), 2.0)
    }

    @Test
    fun `with elevation alone the opacities are those of the elevation mask`() {
        val (ge, gs) = facing(20.0, 45.0)
        val dem = plane(ge, gs)
        val (e, s) = gradient(dem, neighbours(ge, gs))
        val mask = TerrainMask(1100, 1200)
        assertContentEquals(
            MaskRaster.alphas(dem, size, mask),
            TerrainRaster.alphasReference(dem, e, s, size, mask, mask.thresholds()),
        )
    }

    @Test
    fun `the steepest tangent under a tile bounds its interpolated pixels`() {
        val (ge, gs) = facing(35.0, 270.0)
        val dem = plane(ge, gs)
        val (e, s) = gradient(dem, neighbours(ge, gs))
        val window = DemWindow.of(15, 1, 2, maxDemZoom = 13)
        val steepest = TerrainRaster.steepest(e, s, size, window)
        assertEquals(tan(Math.toRadians(35.0)).toFloat(), steepest, 1e-4f)
        val mask = TerrainMask(null, null, minSlope = 40)
        assertEquals(TerrainMask.Coverage.NONE, mask.gradientCoverage(steepest, mask.thresholds()))
        val alphas = TerrainRaster.tileAlphasReference(dem, e, s, size, window, size, mask, mask.thresholds())
        assertTrue(alphas.all { it == 0.toByte() })
    }

    @Test
    fun `pixels are square on the ground, smaller towards the poles`() {
        val sizes = Horn.rowSizes(13, 2915, 256)
        val lat =
            Math.toDegrees(
                kotlin.math.atan(
                    kotlin.math.sinh(Math.PI * (1 - 2 * (2915 * 256 + 128.5) / (256.0 * 8192))),
                ),
            )
        assertEquals(156_543.03392804097 * cos(Math.toRadians(lat)) / 8192, sizes[128], 1e-9)
        assertTrue(sizes.toList().zipWithNext().all { (a, b) -> b > a }, "northern hemisphere: bigger southwards")
        assertEquals(sizes[0], 2 * Horn.rowSizes(13, 2915, 512)[0], 0.001)
    }
}
