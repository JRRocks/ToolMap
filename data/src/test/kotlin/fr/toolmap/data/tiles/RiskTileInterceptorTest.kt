package fr.toolmap.data.tiles

import fr.toolmap.core.avalanche.AvalancheBulletin
import fr.toolmap.core.avalanche.MassifMap
import fr.toolmap.core.avalanche.Risk
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.source.LevelDef
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.source.ZoomSet
import fr.toolmap.core.terrain.Horn
import fr.toolmap.core.terrain.MassifTint
import fr.toolmap.core.terrain.TerrainMask
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okio.Buffer
import java.time.LocalDateTime
import kotlin.math.tan
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** The avalanche risk layer drawn by the interceptor (P41.1.7.3): what is read, computed and coloured. */
class RiskTileInterceptorTest {
    private val server = MockWebServer()

    @BeforeTest
    fun startServer() = server.start()

    @AfterTest
    fun stopServer() = server.shutdown()

    /** Elevation tiles of 8 px over a plane of [degrees] falling northwards; keeps the pixels it is asked to write. */
    private class PlaneMasker(
        degrees: Double,
    ) : ElevationMasker {
        private val side = 8
        val asked = mutableListOf<String>()
        var written: IntArray? = null
        var bulletin: BulletinZones? = null
        var terrain: TerrainGrid? = null
        private val drop = tan(Math.toRadians(degrees)).toFloat()

        override fun dem(
            key: String,
            isCancelled: () -> Boolean,
            load: () -> ByteArray?,
        ): DemGrid {
            asked += key
            val (z, _, y) = key.split('/').map { it.toInt() }
            val metres = Horn.rowSpans(z, y, side)[0] / 8f
            // Rising southwards: the way down points north, the slope faces north.
            return DemGrid(
                side,
                FloatArray(side * side) { k ->
                    2000f + ((y * side + k / side) % 1000) * drop * metres
                },
            )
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
            this.bulletin = bulletin
            this.terrain = terrain
            return byteArrayOf(1)
        }

        override fun cut(
            tile: ByteArray,
            alphas: (Int) -> ByteArray,
        ): ByteArray = byteArrayOf(1)

        override fun png(
            pixels: IntArray,
            size: Int,
        ): ByteArray {
            written = pixels
            return byteArrayOf(1)
        }
    }

    private val terrarium get() =
        TileSource(
            id = "terrarium",
            name = "terrarium",
            levels =
                listOf(
                    LevelDef(
                        ZoomSet.range(0, 15),
                        listOf("http://${server.hostName}:${server.port}/t/{\$z}/{\$x}/{\$y}.png"),
                    ),
                ),
        )

    private val layer get() =
        TileSource(
            id = "s",
            name = "s",
            levels =
                listOf(
                    LevelDef(
                        ZoomSet.range(0, 18),
                        listOf("http://${server.hostName}:${server.port}/s/{\$z}/{\$x}/{\$y}.png"),
                    ),
                ),
        )

    private fun bulletin(level: Int) =
        AvalancheBulletin(
            massif = 3,
            massifName = "MONT-BLANC",
            issued = LocalDateTime.of(2026, 12, 8, 16, 0),
            validUntil = LocalDateTime.of(2026, 12, 9, 16, 0),
            nextIssue = null,
            published = null,
            amended = false,
            risk = Risk(level, null, "", null, null, "", null, level, "", null, null),
            aspects = TerrainMask.N,
            aspectsComment = "",
            natural = "",
            accidental = "",
            summary = "",
            notice = "",
            stabilityTitle = "",
            stabilityText = "",
            situations = emptyList(),
            snow = null,
        )

    private fun code(
        masker: ElevationMasker,
        tile: String,
        query: String = "bra=1&pal=B&min=30",
        bulletins: (Int) -> AvalancheBulletin? = { null },
        source: String = "bera",
    ): Int =
        OkHttpClient
            .Builder()
            .addInterceptor(
                TileInterceptor(
                    StaticSourceLookup(listOf(terrarium, layer)),
                    InMemoryTileStore(),
                    TileStats(),
                    OfflineMode(),
                    masker = masker,
                    bulletins = bulletins,
                ),
            ).build()
            .newCall(Request.Builder().url("https://${TileHost.HOST}/$source/$tile?$query").build())
            .execute()
            .use { it.code }

    @Test
    fun `a tile outside every massif reads nothing`() {
        val masker = PlaneMasker(40.0)
        assertEquals(404, code(masker, PARIS))
        assertTrue(masker.asked.isEmpty())
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `below zoom 12 each massif is tinted whole with its highest level, outlined, without reading the relief`() {
        val masker = PlaneMasker(40.0)
        // Zoom 10 around Chamonix: the Mont-Blanc (3) and its neighbours, without a bulletin.
        assertEquals(200, code(masker, "10/531/364", bulletins = { if (it == 3) bulletin(4) else null }))
        assertTrue(masker.asked.isEmpty(), "no elevation read below zoom 12")
        assertEquals(0, server.requestCount)
        val pixels = assertNotNull(masker.written)
        val tile = MassifMap.FRANCE.zones(10, 531, 364, RiskLayer.TILE_SIZE)
        val red = (64 shl 24) or 0xD62418
        val grey = (64 shl 24) or 0x6B737A
        assertTrue(pixels.count { it == red } > 500, "the Mont-Blanc at 25 % of the red of level 4")
        assertTrue(pixels.count { it == grey } > 500, "the massifs without a bulletin in grey")
        assertTrue(pixels.count { it == MassifTint.OUTLINE } > 100, "the outlines")
        // A pixel well inside the Mont-Blanc has its tint; outside every massif nothing.
        val mont = tile.massifs.indexOfFirst { it.number == 3 } + 1
        val inside =
            (1 until RiskLayer.TILE_SIZE - 1).flatMap { y ->
                (1 until RiskLayer.TILE_SIZE - 1).map { x -> y * RiskLayer.TILE_SIZE + x }
            }.first { i ->
                val s = RiskLayer.TILE_SIZE
                listOf(i, i - 1, i + 1, i - s, i + s).all { tile.zones[it].toInt() == mont }
            }
        assertEquals(red, pixels[inside])
        assertTrue(
            tile.zones.indices.filter { tile.zones[it].toInt() == 0 }.all {
                pixels[it] == 0 ||
                    pixels[it] == MassifTint.OUTLINE
            },
        )
    }

    @Test
    fun `a massif without steep slopes is read but not computed`() {
        val masker = PlaneMasker(20.0)
        assertEquals(404, code(masker, CHAMONIX))
        assertEquals(9, masker.asked.distinct().size)
        assertEquals(null, masker.written)
    }

    @Test
    fun `steep slopes of a massif without a bulletin are grey`() {
        val masker = PlaneMasker(40.0)
        assertEquals(200, code(masker, CHAMONIX))
        val pixels = assertNotNull(masker.written)
        val coloured = pixels.filter { it != 0 }
        assertTrue(coloured.size > 1000)
        assertTrue(coloured.all { it and 0xFFFFFF == 0x6B737A })
    }

    @Test
    fun `steep slopes take the colour of the bulletin of their massif`() {
        val masker = PlaneMasker(40.0)
        assertEquals(200, code(masker, CHAMONIX, bulletins = { if (it == 3) bulletin(4) else null }))
        val pixels = assertNotNull(masker.written)
        // Facing north, marked by the bulletin: red at 78 % in the Mont-Blanc.
        assertTrue(pixels.any { it == ((0.78f * 255f + 0.5f).toInt() shl 24 or 0xD62418) })
    }

    @Test
    fun `the minimum slope of the url decides what is coloured`() {
        assertEquals(404, code(PlaneMasker(32.0), CHAMONIX, "bra=1&pal=B&min=35"))
        assertEquals(200, code(PlaneMasker(32.0), CHAMONIX, "bra=1&pal=B&min=30"))
    }

    @Test
    fun `a layer that follows the bulletin is cut out on the massifs of its tile`() {
        server.enqueue(
            MockResponse().setBody(Buffer().write(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47))).addHeader(
                "Content-Type",
                "image/png",
            ),
        )
        val masker = PlaneMasker(40.0)
        val query = "bop=75,55,30&bra=1"
        assertEquals(200, code(masker, CHAMONIX, query, { if (it == 3) bulletin(4) else null }, source = "s"))
        // No terrain condition of its own: the whole tile, the gradient and the zones of the massifs all the same.
        assertNotNull(masker.terrain)
        val (zones, table) = assertNotNull(masker.bulletin).of(256)
        assertEquals(256 * 256, zones.size)
        val mont = zones.map { it.toInt() and 0xFF }.filter { it != 0 }.distinct()
        assertTrue(mont.isNotEmpty())
        assertTrue(mont.any { table.exposed[it] == TerrainMask.N && table.strongest[it].toInt() != 0 })
    }

    @Test
    fun `a layer without the bulletin is not cut out on the massifs`() {
        server.enqueue(MockResponse().setBody(Buffer().write(byteArrayOf(1))).addHeader("Content-Type", "image/png"))
        val masker = PlaneMasker(40.0)
        assertEquals(200, code(masker, CHAMONIX, "slope=30,", source = "s"))
        assertEquals(null, masker.bulletin)
    }

    private companion object {
        /** Zoom 13 over Chamonix (Mont-Blanc, massif 3) and over Paris. */
        const val CHAMONIX = "13/4252/2917"
        const val PARIS = "13/4149/2818"
    }
}
