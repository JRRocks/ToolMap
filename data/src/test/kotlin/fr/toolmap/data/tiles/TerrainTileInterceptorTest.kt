package fr.toolmap.data.tiles

import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.source.LevelDef
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.source.ZoomSet
import fr.toolmap.core.terrain.Horn
import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.core.zone.ZoneShape
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okio.Buffer
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.sinh
import kotlin.math.tan
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Tiles under slope and aspect conditions (P41.1.2): the quick sort, the neighbours, what is read and downloaded. */
class TerrainTileInterceptorTest {
    private val server = MockWebServer()
    private val png = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 1, 2, 3)

    @BeforeTest
    fun startServer() = server.start()

    @AfterTest
    fun stopServer() = server.shutdown()

    /** Elevation tiles of 4 px over a plane of [degrees] rising eastwards; records what was asked and masked. */
    private class PlaneMasker(
        degrees: Double,
    ) : ElevationMasker {
        private val side = 4
        private val rise = tan(Math.toRadians(degrees)).toFloat() * Horn.rowSpans(Z, Y, side)[0] / 8f
        val asked = mutableListOf<String>()
        var masked = 0
        var terrain: TerrainGrid? = null
        var zone: ((Int) -> ByteArray)? = null

        override fun dem(
            key: String,
            isCancelled: () -> Boolean,
            load: () -> ByteArray?,
        ): DemGrid {
            asked += key
            val tileX = key.split('/')[1].toInt()
            return DemGrid(side, FloatArray(side * side) { k -> 1500f + ((tileX - X) * side + k % side) * rise })
        }

        override fun mask(
            tile: ByteArray,
            dem: DemGrid,
            window: DemWindow,
            mask: TerrainMask,
            terrain: TerrainGrid?,
            bulletin: BulletinZones?,
            zone: ((Int) -> ByteArray)?,
        ): ByteArray {
            masked++
            this.terrain = terrain
            this.zone = zone
            return byteArrayOf(1)
        }

        var cut = 0
        var zoneAlphas: ByteArray? = null

        override fun cut(
            tile: ByteArray,
            alphas: (Int) -> ByteArray,
        ): ByteArray {
            cut++
            zoneAlphas = alphas(side)
            return byteArrayOf(2)
        }
    }

    private fun source(id: String) =
        TileSource(
            id = id,
            name = id,
            levels =
                listOf(
                    LevelDef(
                        ZoomSet.range(0, 18),
                        listOf("http://${server.hostName}:${server.port}/$id/{\$z}/{\$x}/{\$y}.png"),
                    ),
                ),
        )

    private fun client(
        masker: ElevationMasker,
        zones: ZoneAreas = ZoneAreas(),
    ): OkHttpClient =
        OkHttpClient
            .Builder()
            .addInterceptor(
                TileInterceptor(
                    StaticSourceLookup(listOf(source("s"), source("terrarium"))),
                    InMemoryTileStore(),
                    TileStats(),
                    OfflineMode(),
                    masker = masker,
                    zones = zones,
                ),
            ).build()

    private fun code(
        masker: ElevationMasker,
        query: String,
        zones: ZoneAreas = ZoneAreas(),
    ): Int =
        client(masker, zones)
            .newCall(Request.Builder().url("https://${TileHost.HOST}/s/$Z/$X/$Y?$query").build())
            .execute()
            .use { it.code }

    @Test
    fun `a tile without a slope steep enough is neither read nor downloaded`() {
        val masker = PlaneMasker(10.0)
        assertEquals(404, code(masker, "slope=30,"))
        assertEquals(0, server.requestCount)
        assertEquals(0, masker.masked)
        // The tile and its 8 neighbours were read to know it.
        assertEquals(9, masker.asked.distinct().size)
    }

    @Test
    fun `a tile outside the elevation band reads no neighbour`() {
        val masker = PlaneMasker(40.0)
        assertEquals(404, code(masker, "alt=9000,&slope=30,"))
        assertEquals(listOf("$Z/$X/$Y"), masker.asked)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `a steep tile is downloaded and cut out on the gradient of its neighbourhood`() {
        server.enqueue(MockResponse().setBody(Buffer().write(png)).addHeader("Content-Type", "image/png"))
        val masker = PlaneMasker(50.0)
        assertEquals(200, code(masker, "slope=30,"))
        assertEquals(1, server.requestCount)
        assertEquals(1, masker.masked)
        val terrain = assertNotNull(masker.terrain)
        assertEquals(6 * 6, terrain.padded.size)
        // The west border comes from the western neighbour: lower than the tile's own edge.
        assertTrue(terrain.padded[6] < terrain.padded[7])
    }

    @Test
    fun `a tile gentle enough everywhere under an upper bound is drawn whole`() {
        server.enqueue(MockResponse().setBody(Buffer().write(png)).addHeader("Content-Type", "image/png"))
        val masker = PlaneMasker(10.0)
        assertEquals(200, code(masker, "slope=,40"))
        assertEquals(1, server.requestCount)
        assertEquals(0, masker.masked)
    }

    @Test
    fun `aspects are always cut out`() {
        server.enqueue(MockResponse().setBody(Buffer().write(png)).addHeader("Content-Type", "image/png"))
        val masker = PlaneMasker(30.0)
        assertEquals(200, code(masker, "asp=40"))
        assertEquals(1, masker.masked)
        assertNotNull(masker.terrain)
    }

    /** « Suisse » for the tests: a box from [west] (pixels into the tile, 256 a side) eastwards, over the tile's rows. */
    private fun switzerland(west: Double): ZoneAreas {
        val n = (1 shl Z).toDouble()

        fun lon(px: Double) = (X + px / 256) / n * 360 - 180

        fun lat(px: Double) = Math.toDegrees(atan(sinh(PI * (1 - 2 * (Y + px / 256) / n))))

        fun micro(d: Double) = Math.round(d * 1_000_000).toInt()
        val ring =
            intArrayOf(
                micro(lon(west)),
                micro(lat(1024.0)),
                micro(lon(2048.0)),
                micro(lat(1024.0)),
                micro(lon(2048.0)),
                micro(lat(-1024.0)),
                micro(lon(west)),
                micro(lat(-1024.0)),
            )
        return ZoneAreas(countries = { if (it == "CHE") ZoneShape(listOf(ring)) else null })
    }

    @Test
    fun `a map kept to Switzerland downloads nothing over France and reads no elevation`() {
        val masker = PlaneMasker(30.0)
        assertEquals(404, code(masker, "zone=c:CHE,in", switzerland(west = 600.0)))
        assertEquals(0, server.requestCount)
        assertTrue(masker.asked.isEmpty())
        // « Partout sauf en Suisse » over Switzerland: nothing either.
        assertEquals(404, code(masker, "zone=c:CHE,out", switzerland(west = -600.0)))
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `inside its zone a tile is the plain one, crossed by its edge it is cut, without elevation`() {
        server.enqueue(MockResponse().setBody(Buffer().write(png)).addHeader("Content-Type", "image/png"))
        server.enqueue(MockResponse().setBody(Buffer().write(png)).addHeader("Content-Type", "image/png"))
        val masker = PlaneMasker(30.0)
        assertEquals(200, code(masker, "zone=c:CHE,in", switzerland(west = -600.0)))
        assertEquals(0, masker.cut)
        assertEquals(200, code(masker, "zone=c:CHE,in", switzerland(west = 128.0)))
        assertEquals(1, masker.cut)
        assertEquals(2, server.requestCount)
        assertTrue(masker.asked.isEmpty())
        val alphas = assertNotNull(masker.zoneAlphas)
        assertEquals(listOf(0, 0, 255, 255), (0 until 4).map { alphas[it].toInt() and 0xFF })
    }

    @Test
    fun `with an elevation band, the zone is cut out with it`() {
        server.enqueue(MockResponse().setBody(Buffer().write(png)).addHeader("Content-Type", "image/png"))
        val masker = PlaneMasker(30.0)
        assertEquals(200, code(masker, "alt=1000,&zone=c:CHE,in", switzerland(west = 128.0)))
        assertEquals(1, masker.masked)
        assertNotNull(masker.zone)
        assertTrue(masker.asked.isNotEmpty())
    }

    @Test
    fun `with the contours shipped in the app, Chamonix is out of Switzerland and in France`() {
        server.enqueue(MockResponse().setBody(Buffer().write(png)).addHeader("Content-Type", "image/png"))
        val masker = PlaneMasker(30.0)
        assertEquals(404, code(masker, "zone=c:CHE,in"))
        assertEquals(0, server.requestCount)
        assertEquals(200, code(masker, "zone=c:FRA,in"))
        assertEquals(0, masker.cut)
        assertEquals(1, server.requestCount)
        assertTrue(masker.asked.isEmpty())
    }

    @Test
    fun `a zone whose contour is unknown here is left aside, the tile drawn whole`() {
        server.enqueue(MockResponse().setBody(Buffer().write(png)).addHeader("Content-Type", "image/png"))
        val masker = PlaneMasker(30.0)
        assertEquals(200, code(masker, "zone=c:XXX,in", switzerland(west = 128.0)))
        assertEquals(0, masker.cut)
        assertEquals(1, server.requestCount)
    }

    private companion object {
        const val Z = 13
        const val X = 4252
        const val Y = 2915
    }
}
