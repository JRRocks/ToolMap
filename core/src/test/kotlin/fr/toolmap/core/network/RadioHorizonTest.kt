package fr.toolmap.core.network

import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.SyntheticRelief
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The horizon of an antenna read from the brick of the viewshed (P41.12.3): plateau, wall, and the loss it gives. */
class RadioHorizonTest {
    private val lat = 45.0
    private val lon = 6.0

    private fun shadow(
        elevation: (Double, Double) -> Double,
        east: Double,
        north: Double,
    ): Pair<Double, Double> {
        val relief = ReliefGrid(SyntheticRelief(lat, lon, elevation = elevation))
        val horizon = RadioHorizon.of(relief, lat, lon, antennaM = 25.0, radiusM = 5_000.0)
        val angles = DoubleArray(1)
        val obstacles = DoubleArray(1)
        val ground = elevation(east, north).toFloat()
        RadioHorizon.shadowsReference(horizon, floatArrayOf(ground), 1, east, north, 1.0, angles, obstacles)
        return angles[0] to obstacles[0]
    }

    @Test
    fun `on a plateau every cell is seen`() {
        for ((e, n) in listOf(300.0 to 0.0, 0.0 to -2_000.0, 3_000.0 to 3_000.0)) {
            val (angle, obstacle) = shadow({ _, _ -> 1_000.0 }, e, n)
            assertEquals(0.0, angle)
            assertTrue(obstacle.isNaN())
        }
    }

    @Test
    fun `behind a wall the cell misses the angle of its top, and the wall is the obstacle`() {
        // A wall 100 m high from 2 000 to 2 060 m east of the antenna, on a plain at 1 000 m.
        val wall = { e: Double, _: Double -> if (e in 2_000.0..2_060.0) 1_100.0 else 1_000.0 }
        val (angle, obstacle) = shadow(wall, 4_000.0, 0.0)
        // Top of the wall seen from the eye at 1 025 m, against the phone at 1 001.5 m (curvature: a few cm).
        val expected = 75.0 / 2_000.0 + 23.5 / 4_000.0
        assertEquals(expected, angle, 1.5e-3)
        assertTrue(obstacle in 1_990.0..2_070.0, "$obstacle")
        val loss = RadioHorizon.diffractionDb(angle, obstacle, 4_000.0, 800)
        assertTrue(loss > 20.0, "$loss")
        // In front of the wall: seen, no loss.
        val (front, _) = shadow(wall, 1_500.0, 0.0)
        assertEquals(0.0, front)
        assertEquals(0.0, RadioHorizon.diffractionDb(front, Double.NaN, 1_500.0, 800))
    }

    @Test
    fun `beyond the radius nothing is said`() {
        val (angle, obstacle) = shadow({ _, _ -> 1_000.0 }, 6_000.0, 0.0)
        assertTrue(angle.isNaN() && obstacle.isNaN())
    }
}
