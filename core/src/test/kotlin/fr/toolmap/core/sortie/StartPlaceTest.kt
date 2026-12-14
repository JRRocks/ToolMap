package fr.toolmap.core.sortie

import fr.toolmap.core.track.Geodesy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StartPlaceTest {
    private val lat = 45.9237
    private val lon = 6.8694

    /** A point [m] meters north of the start. */
    private fun north(
        m: Double,
        name: String?,
    ) = StartPlace.Named(name, lat + Math.toDegrees(m / Geodesy.EARTH_RADIUS_METERS), lon)

    @Test
    fun `the nearest named point within 200 m names the start`() {
        val points =
            listOf(north(150.0, "Chalet"), north(40.0, "  Parking des   Granges "), north(10.0, null), north(5.0, " "))
        assertEquals("Parking des Granges", StartPlace.nearest(lat, lon, points))
    }

    @Test
    fun `nothing within 200 m, no name`() {
        assertNull(StartPlace.nearest(lat, lon, listOf(north(210.0, "Refuge"))))
        assertNull(StartPlace.nearest(lat, lon, emptyList()))
    }

    @Test
    fun `a long name is cut, and the box holds every point within 200 m`() {
        assertEquals(StartPlace.MAX_NAME, StartPlace.nearest(lat, lon, listOf(north(1.0, "x".repeat(100))))?.length)
        val (s, n, w, e) = StartPlace.box(lat, lon).toList()
        val east = Math.toDegrees(StartPlace.MAX_M / Geodesy.EARTH_RADIUS_METERS) / Math.cos(Math.toRadians(lat))
        assertTrue(s < north(-200.0, null).lat && n > north(200.0, null).lat)
        assertTrue(w < lon - east && e > lon + east)
    }
}
