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

    @Test
    fun `a box of 500 m fits a band of 100 dp at a street zoom, not the world`() {
        // The box framed around one received position (± 0.0025°), in the band left over the card « Ouvrir par défaut ».
        val zoom = MapShift.fitZoom(45.0896, 6.0678, 45.0946, 6.0728, 300.0, 100.0 - 2 * 25.0, 20.0)
        assertTrue(zoom in 12.0..15.0, "zoom $zoom")
        // Wider room, closer view.
        assertTrue(MapShift.fitZoom(45.0896, 6.0678, 45.0946, 6.0728, 300.0, 400.0, 20.0) > zoom)
        assertEquals(17.0, MapShift.fitZoom(45.0, 6.0, 45.0, 6.0, 300.0, 300.0, 17.0))
    }

    @Test
    fun `a narrow band keeps a padding, a covered one leaves the boxes then the sheet`() {
        // 109 dp free: the padding shrinks to a quarter of it.
        val narrow = MapShift.band(800.0, 200.0, 491.0, 48.0)
        assertEquals(200.0, narrow.topDp)
        assertEquals(491.0, narrow.bottomDp)
        assertEquals(109.0 / 4, narrow.padDp, 1e-9)
        // A wide band keeps the whole padding.
        assertEquals(48.0, MapShift.band(800.0, 200.0, 300.0, 48.0).padDp)
        // The card reaches the boxes: the band starts at the top of the map.
        val covered = MapShift.band(640.0, 220.0, 400.0, 48.0)
        assertEquals(0.0, covered.topDp)
        assertEquals(400.0, covered.bottomDp)
        // The sheet and its card cover almost the whole map: the band keeps its smallest height above the bottom.
        val full = MapShift.band(640.0, 220.0, 620.0, 48.0)
        assertEquals(0.0, full.topDp)
        assertEquals(640.0 - MapShift.MIN_BAND_DP, full.bottomDp)
        assertEquals(MapShift.MIN_BAND_DP / 4, full.padDp)
    }

    @Test
    fun `offset to the right puts the target west, and down is an offset up`() {
        val (lat, west) = MapShift.offset(45.0921, 6.0703, 15.0, 100.0, 0.0, 0.0)
        assertEquals(45.0921, lat, 1e-9)
        assertTrue(west < 6.0703)
        val down = MapShift.down(45.0921, 6.0703, 15.0, 80.0, 30.0)
        val offset = MapShift.offset(45.0921, 6.0703, 15.0, 0.0, -80.0, 30.0)
        assertEquals(down.first, offset.first, 1e-12)
        assertEquals(down.second, offset.second, 1e-12)
    }

    @Test
    fun `a position is never under the boxes nor the bars`() {
        // A band of 53 dp between the boxes and the card (360 dp, font 1.0): in its middle, not under the boxes.
        val (x1, y1) =
            MapShift.spot(
                360.0,
                800.0,
                topDp = 300.0,
                bottomDp = 447.0,
                chromeTopDp = 24.0,
                boxesRightDp = 260.0,
            )
        assertEquals(180.0, x1, 1e-9)
        assertEquals(326.5, y1, 1e-9)
        // The card over the boxes (font 1.3): right of the boxes, between the bars and the card.
        val (x2, y2) =
            MapShift.spot(
                360.0,
                800.0,
                topDp = 330.0,
                bottomDp = 480.0,
                chromeTopDp = 24.0,
                boxesRightDp = 260.0,
            )
        assertEquals(310.0, x2, 1e-9)
        assertEquals(172.0, y2, 1e-9)
        assertTrue(x2 - MapShift.MARKER_DP / 2 >= 260.0)
        // A wide band: its middle, as before.
        val (x3, y3) =
            MapShift.spot(
                411.0,
                900.0,
                topDp = 200.0,
                bottomDp = 400.0,
                chromeTopDp = 24.0,
                boxesRightDp = 290.0,
            )
        assertEquals(205.5, x3, 1e-9)
        assertEquals(350.0, y3, 1e-9)
    }
}
