package fr.toolmap.core.track

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PhotoCompassTest {
    // Device axes (x right, y top of the screen, z out of the screen) as columns, in world coordinates (east, north, up).
    private fun matrix(
        x: DoubleArray,
        y: DoubleArray,
        z: DoubleArray,
    ): FloatArray = FloatArray(9) { i -> listOf(x, y, z)[i % 3][i / 3].toFloat() }

    private val east = doubleArrayOf(1.0, 0.0, 0.0)
    private val west = doubleArrayOf(-1.0, 0.0, 0.0)
    private val north = doubleArrayOf(0.0, 1.0, 0.0)
    private val south = doubleArrayOf(0.0, -1.0, 0.0)
    private val up = doubleArrayOf(0.0, 0.0, 1.0)

    @Test
    fun `phone held upright facing east gives 90 degrees`() {
        // The back camera (−z) looks east: z points west, the top of the phone up, its right side south.
        assertEquals(90.0, PhotoCompass.azimuth(matrix(south, up, west))!!, 1e-6)
    }

    @Test
    fun `phone held upright facing north gives 0 degrees`() {
        assertEquals(0.0, PhotoCompass.azimuth(matrix(east, up, south))!!, 1e-6)
    }

    @Test
    fun `phone lying flat gives the top of the screen`() {
        // Screen up, top of the phone towards the east.
        val flat = matrix(south, east, up)
        assertEquals(90.0, PhotoCompass.azimuth(flat)!!, 1e-6)
        // Turned a quarter to the left (landscape): the top of the screen is the right side of the phone.
        assertEquals(180.0, PhotoCompass.azimuth(flat, screenRotation = 1)!!, 1e-6)
    }

    @Test
    fun `tilted by more than 45 degrees counts as upright`() {
        val c = Math.cos(Math.toRadians(30.0))
        val s = Math.sin(Math.toRadians(30.0))
        // Camera looks north and 30° down: z = (0, -c, s), y = (0, s, c).
        val tilted = matrix(east, doubleArrayOf(0.0, s, c), doubleArrayOf(0.0, -c, s))
        assertEquals(0.0, PhotoCompass.azimuth(tilted)!!, 1e-6)
    }

    @Test
    fun `wrong matrix gives nothing`() {
        assertNull(PhotoCompass.azimuth(FloatArray(4)))
    }

    @Test
    fun `mean of 350 and 10 degrees is 0`() {
        val mean = PhotoCompass.circularMean(listOf(350.0, 10.0))!!
        assertEquals(0.0, if (mean > 180) mean - 360 else mean, 1e-9)
        assertEquals(45.0, PhotoCompass.circularMean(listOf(40.0, 50.0))!!, 1e-9)
        assertNull(PhotoCompass.circularMean(emptyList()))
        assertNull(PhotoCompass.circularMean(listOf(0.0, 180.0)))
    }

    @Test
    fun `window keeps the last half second`() {
        val window = PhotoCompass.Window()
        window.add(0, 100.0)
        window.add(400, 110.0)
        assertEquals(110.0, window.add(1000, 110.0)!!, 1e-9)
        assertEquals(55.0, window.add(1200, 0.0)!!, 1e-9)
    }
}

class PhotoConesTest {
    @Test
    fun `cones show from the displayed zoom 16_5`() {
        for (mapping in listOf(
            fr.toolmap.core.geo.ZoomMapping.STANDARD,
            fr.toolmap.core.geo.ZoomMapping.forScreen(2.625, 1.0),
        )) {
            val min = PhotoCones.minCameraZoom(mapping)
            kotlin.test.assertTrue(mapping.toCameraZoom(16.5).toFloat() >= min, "16.5 with $mapping")
            kotlin.test.assertTrue(mapping.toCameraZoom(16.49).toFloat() < min, "16.49 with $mapping")
        }
    }
}
