package fr.toolmap.data.datasets

import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.network.ArcepLayer
import fr.toolmap.core.network.CoverageClass
import fr.toolmap.core.tiles.TileMath
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The ARCEP maps: index of the newest quarter, then the tiles of a zone by range (P41.12.7, ADR-173). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ArcepFilesTest {
    private val dir: File = kotlin.io.path.createTempDirectory("toolmap-arcep").toFile()
    private val server = MockWebServer().apply { start() }
    private val store = ArcepStore(dir)
    private var time = LocalDate.of(2026, 7, 20).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
    private var offline = false
    private val files =
        ArcepFiles({ store }, OkHttpClient(), { offline }, { false }, { time }, server.url("/releases").toString())

    // Written by tools/data/arcep_pack.py: tiles (2000, 1400) and (2001, 1400) at zoom 12, both with coverage.
    private fun resource(name: String) =
        checkNotNull(javaClass.getResourceAsStream("/arcep/$name")).use { it.readBytes() }

    private val index = resource("arcep-index.bin.gz")
    private val tiles = resource("arcep-tuiles.bin")
    private val ranges = mutableListOf<String>()

    init {
        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse =
                    when (request.path) {
                        "/releases" -> {
                            MockResponse().setBody(
                                """[{"tag_name":"donnees-arcep-2026_T2","assets":[""" +
                                    """{"name":"arcep-index.bin.gz","browser_download_url":"${server.url(
                                        "/index.gz",
                                    )}","size":1},""" +
                                    """{"name":"arcep-tuiles.bin","browser_download_url":"${server.url(
                                        "/tuiles.bin",
                                    )}","size":1}]}]""",
                            )
                        }

                        "/index.gz" -> {
                            MockResponse().setBody(Buffer().write(index))
                        }

                        "/tuiles.bin" -> {
                            val range = checkNotNull(request.getHeader("Range")).also { ranges += it }
                            val (from, to) = range.removePrefix("bytes=").split('-').map(String::toInt)
                            MockResponse().setResponseCode(206).setBody(Buffer().write(tiles.copyOfRange(from, to + 1)))
                        }

                        else -> {
                            MockResponse().setResponseCode(404)
                        }
                    }
            }
    }

    @After
    fun tearDown() {
        server.shutdown()
        dir.deleteRecursively()
    }

    private fun boxOf(
        x: Int,
        y: Int,
    ): LonLatBox {
        val b = TileMath.boundsLonLat(x, y, 12)
        return LonLatBox(b.minX + 1e-6, b.minY + 1e-6, b.maxX - 1e-6, b.maxY - 1e-6)
    }

    @Test
    fun `the index then the tiles of a zone come, each tile once`() {
        assertTrue(files.ensureIndex())
        assertEquals("donnees-arcep-2026_T2", store.tag())
        assertEquals(LocalDate.of(2026, 6, 30), files.index()?.date)
        assertNull(files.tile(2001, 1400))

        assertEquals(1, files.fetch(boxOf(2001, 1400)))
        assertEquals(1, ranges.size)
        val tile = assertNotNull(files.tile(2001, 1400))
        val sfr = files.index()!!.layerIndex(ArcepLayer("sfr", ArcepLayer.INTERNET))
        assertEquals(CoverageClass.FAIR, tile.classOf(sfr, 44, 10))

        // Both tiles: only the missing one is asked for.
        val both =
            LonLatBox(boxOf(2000, 1400).west, boxOf(2000, 1400).south, boxOf(2001, 1400).east, boxOf(2001, 1400).north)
        assertEquals(1, files.fetch(both))
        assertEquals(2, ranges.size)
        assertEquals(2, store.tileCount())

        // Outside the grid: nothing to ask.
        assertEquals(0, files.fetch(boxOf(2100, 1400)))
        assertEquals(2, ranges.size)
    }

    @Test
    fun `the index is left alone within the quarter and offline nothing is asked`() {
        assertTrue(files.ensureIndex())
        val asked = server.requestCount
        time += 30L * 24 * 3600 * 1000
        assertFalse(files.ensureIndex())
        assertEquals(asked, server.requestCount)
        offline = true
        assertNull(files.fetch(boxOf(2001, 1400)))
        assertEquals(asked, server.requestCount)
    }

    @Test
    fun `a server without range is reported, nothing kept`() {
        assertTrue(files.ensureIndex())
        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest) = MockResponse().setBody(Buffer().write(tiles))
            }
        assertNull(files.fetch(boxOf(2001, 1400)))
        assertEquals(0, store.tileCount())
    }

    @Test
    fun `the weight of « Télécharger » is that of the tiles still missing`() {
        // Before the index: every tile of the screen at the measured weight (spec § 4.5).
        assertEquals(1 to ArcepFiles.TILE_BYTES, files.estimate(boxOf(2001, 1400)))
        assertTrue(files.ensureIndex())
        val range = assertNotNull(files.index()!!.range(2001, 1400))
        assertEquals(1 to range.last - range.first + 1, files.estimate(boxOf(2001, 1400)))
        assertEquals(1, files.fetch(boxOf(2001, 1400)))
        assertEquals(0 to 0L, files.estimate(boxOf(2001, 1400)))
    }
}
