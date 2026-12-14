package fr.toolmap.core.weather

import java.util.Random
import kotlin.math.PI
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MotionTestTest {
    private val gravity = 9.81

    @Test
    fun `a phone on a table has not moved`() {
        val rng = Random(1)
        val test = MotionTest()
        repeat(85) {
            test.add(0.02 * rng.nextGaussian(), 0.02 * rng.nextGaussian(), gravity + 0.02 * rng.nextGaussian())
        }
        assertEquals(false, test.moved)
    }

    @Test
    fun `a phone in the pocket of a walker has moved`() {
        val test = MotionTest()
        // Two steps a second, ±2 m/s² on the vertical axis, read 50 times a second.
        repeat(85) { i -> test.add(0.3, 0.1, gravity + 2.0 * sin(2 * PI * 2.0 * i / 50.0)) }
        assertEquals(true, test.moved)
    }

    @Test
    fun `too few readings tell nothing`() {
        val test = MotionTest()
        repeat(MotionTest.MIN_SAMPLES - 1) { test.add(0.0, 0.0, gravity + it) }
        assertNull(test.moved)
        assertNull(test.deviationMps2)
    }

    @Test
    fun `a reading that is not a number is left out`() {
        val test = MotionTest()
        repeat(30) { test.add(0.0, 0.0, gravity) }
        test.add(Double.NaN, 0.0, gravity)
        test.add(0.0, Double.POSITIVE_INFINITY, gravity)
        assertEquals(30, test.samples)
        assertEquals(0.0, test.deviationMps2!!, 1e-12)
        assertEquals(false, test.moved)
    }

    @Test
    fun `the threshold can be set`() {
        val test = MotionTest(thresholdMps2 = 3.0)
        repeat(85) { i -> test.add(0.0, 0.0, gravity + 2.0 * sin(2 * PI * 2.0 * i / 50.0)) }
        assertEquals(false, test.moved)
    }
}
