package fr.toolmap.core.geo

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MapShiftTest {
    @Test
    fun `no shift gives the same point`() {
        val (lat, lon) = MapShift.down(45.0921, 6.0703, 15.0, 0.0, 0.0)
        assertEquals(45.0921, lat, 1e-9)
        assertEquals(6.0703, lon, 1e-9)
    }

    @Test
    fun `down is south on a map north up, north on a map turned around`() {
        val (south, lon) = MapShift.down(45.0921, 6.0703, 15.0, 100.0, 0.0)
        assertTrue(south < 45.0921)
        assertEquals(6.0703, lon, 1e-9)
        // At zoom 15, a dp is 40 075 km / (512 × 2^15) at the equator, times cos(45°) here: 100 dp ≈ 169 m.
        val metres = 111_195.0 * (45.0921 - south)
        assertTrue(metres in 160.0..178.0, "$metres m")
        val (north, _) = MapShift.down(45.0921, 6.0703, 15.0, 100.0, 180.0)
        assertTrue(north > 45.0921)
    }
}
