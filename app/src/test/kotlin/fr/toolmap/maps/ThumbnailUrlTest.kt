package fr.toolmap.maps

import fr.toolmap.core.source.TileSource
import fr.toolmap.core.tiles.TileMath
import fr.toolmap.data.relief.ReliefTiles
import fr.toolmap.data.tiles.TileHost
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * The picture of a map in « Cartes disponibles »: one tile at its preview location. The shadow of the sun (relief spec
 * § 13) asks for the shadow of now there, as its line of the validated preview `02-cartes-disponibles-un-groupe` shows a
 * picture of it; at night it has none (P41 test version, 0.4.1206).
 */
class ThumbnailUrlTest {
    /** 2025-12-09 12:03 UTC, at Chamonix (the preview location of the risk and of the shadow). */
    private val noon = 1_765_281_780_000L
    private val lon = 6.87
    private val lat = 45.92
    private val shadow = TileSource(id = ReliefTiles.SHADOW_SOURCE_ID, name = "Ombre du soleil", isLayer = true)

    @Test
    fun `a map asks for its plain tile`() {
        val url = assertNotNull(thumbnailUrl(TileSource(id = "osm", name = "OSM"), lon, lat, 12, noon))
        val tile = TileMath.tileAt(lon, lat, 12)
        assertEquals(TileHost.HOST, url.host)
        assertEquals(listOf("osm", "12", tile.x.toString(), tile.y.toString()), url.pathSegments)
        assertNull(url.encodedQuery)
    }

    @Test
    fun `the shadow of the sun asks for the shadow of now there`() {
        val url = assertNotNull(thumbnailUrl(shadow, lon, lat, 12, noon))
        assertEquals(ReliefTiles.SHADOW_SOURCE_ID, url.pathSegments.first())
        assertEquals(ReliefTiles.nowQuery(noon, lat, lon), url.encodedQuery)
    }

    @Test
    fun `at night the shadow has no picture`() {
        // 2025-12-09 23:00 UTC: the sun is down at Chamonix.
        assertNull(thumbnailUrl(shadow, lon, lat, 12, noon + 11 * 3_600_000L - 3 * 60_000L))
    }

    /**
     * The picture of the shadow is asked as a picture: drawn even while « Soleil et vue » shows another time, when the
     * tiles of the map for now are given up (essai 19 of 2026-12-16; `ReliefInterceptorTest` in `:data`).
     */
    @Test
    fun `the picture of the shadow is asked as a picture, that of a map as before`() {
        val url = assertNotNull(thumbnailUrl(shadow, lon, lat, 12, noon))
        assertEquals("1", thumbnailRequest(shadow, url).header(ReliefTiles.PICTURE_HEADER))
        val osm = TileSource(id = "osm", name = "OSM")
        val plain = thumbnailRequest(osm, assertNotNull(thumbnailUrl(osm, lon, lat, 12, noon)))
        assertNull(plain.header(ReliefTiles.PICTURE_HEADER))
    }
}
