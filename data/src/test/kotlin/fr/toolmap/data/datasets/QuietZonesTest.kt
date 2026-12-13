package fr.toolmap.data.datasets

import fr.toolmap.core.datalayer.DataCell
import fr.toolmap.core.datalayer.DataGrid
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.quiet.BiodivSportsParser
import fr.toolmap.core.quiet.ParsedZone
import fr.toolmap.core.quiet.QuietFormatException
import fr.toolmap.core.quiet.QuietPractice
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The zones of the screen asked to the service and kept on the device (P41.13.1, spec § 3.3, § 3.5, § 5.1). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class QuietZonesTest {
    private val dir: File = kotlin.io.path.createTempDirectory("toolmap-quiet").toFile()
    private val store = QuietZoneStore(File(dir, QuietZoneStore.FILE))

    // Around Chamonix: one zone, a square with a hole, in the cell of the index under it.
    private val area = LonLatBox(6.86, 45.92, 6.88, 45.94)
    private val practicesJson = """{"count":1,"next":null,"results":[{"id":1,"name":"Terrestre"}]}"""

    private val zoneJson =
        """{"type":"FeatureCollection","count":1,"next":null,"features":[{"type":"Feature","id":101,""" +
            """"geometry":{"type":"Polygon","coordinates":[[[6.86,45.92],[6.88,45.92],[6.88,45.94],[6.86,45.94],""" +
            """[6.86,45.92]]]},"properties":{"name":"Tétras-lyre","description":"<p>Restez sur les sentiers.</p>",""" +
            """"period":[true,true,true,true,true,true,false,false,false,false,false,true],"practices":[1],""" +
            """"species_id":7,"structure":"LPO","info_url":null,"rules":[],"update_datetime":"2026-11-04T10:21:33Z"}}]}"""

    private class FakeSource(
        val zones: List<ParsedZone>,
    ) : QuietZoneSource {
        var asked = 0
        var fail: Exception? = null

        override fun zonesOf(cell: DataCell): List<ParsedZone> {
            asked++
            fail?.let { throw it }
            // Like the service: only the zones in the rectangle of the cell.
            return zones.filter { it.zone.shape.box.intersects(DataGrid.boxOf(cell)) }
        }

        override fun practices() = listOf(QuietPractice(1, "Terrestre"))
    }

    private var time = 1_765_000_000_000L
    private var offline = false

    private fun zones(source: QuietZoneSource) = QuietZones({ store }, source, { offline }, { time })

    @Test
    fun `the cells of the screen are asked once a day, and the zones read back`() {
        val source = FakeSource(BiodivSportsParser.parseZones(zoneJson).zones)
        val zones = zones(source)
        val cells = DataGrid.cellsOf(area).size

        assertEquals(cells, zones.refresh(area))
        assertEquals(cells, source.asked)
        assertEquals(listOf(101L), zones.zonesIn(area).map { it.id })
        assertEquals("Restez sur les sentiers.", zones.zonesIn(area).single().description)
        assertEquals(time, zones.dataTime(area))
        assertEquals(listOf(QuietPractice(1, "Terrestre")), zones.practices())

        time += QuietZones.DAY_MILLIS - 1
        assertEquals(0, zones.refresh(area))
        assertEquals(cells, source.asked)

        time += 1
        assertEquals(cells, zones.refresh(area))
        assertEquals(2 * cells, source.asked)
    }

    @Test
    fun `offline, or zoomed out on a whole country, nothing is asked and there is no data`() {
        val source = FakeSource(emptyList())
        val zones = zones(source)
        offline = true
        assertEquals(0, zones.refresh(area))
        offline = false
        assertEquals(0, zones.refresh(LonLatBox(-5.0, 42.0, 8.0, 51.0)))
        assertEquals(0, source.asked)
        assertNull(zones.dataTime(area))
    }

    @Test
    fun `a cell with no zone is kept, no zone here is not no data`() {
        val zones = zones(FakeSource(emptyList()))
        zones.refresh(area)
        assertTrue(zones.zonesIn(area).isEmpty())
        assertEquals(time, zones.dataTime(area))
    }

    @Test
    fun `a failure stores nothing and waits an hour before the next try`() {
        val source = FakeSource(emptyList())
        val zones = zones(source)
        val cells = DataGrid.cellsOf(area).size
        source.fail = IOException("no network")
        assertEquals(0, zones.refresh(area))
        source.fail = QuietFormatException("changed format")
        assertEquals(0, zones.refresh(area))
        assertEquals(cells, source.asked)
        assertNull(zones.dataTime(area))

        time += 3600L * 1000 + 1
        source.fail = null
        assertEquals(cells, zones.refresh(area))
    }

    @Test
    fun `what was seen online is forgotten after seven days`() {
        val source = FakeSource(BiodivSportsParser.parseZones(zoneJson).zones)
        val zones = zones(source)
        zones.refresh(area)
        // Far away, eight days later: the zones of Chamonix are purged.
        time += 8 * QuietZones.DAY_MILLIS
        zones.refresh(LonLatBox(2.30, 48.80, 2.35, 48.85))
        assertNull(zones.dataTime(area))
        assertTrue(zones.zonesIn(area).isEmpty())
    }

    @Test
    fun `the cells of a saved zone keep their zones past seven days`() {
        val source = FakeSource(BiodivSportsParser.parseZones(zoneJson).zones)
        val kept = DataGrid.cellsOf(area).toSet()
        val zones = QuietZones({ store }, source, { offline }, { time }, keptCells = { kept })
        zones.refresh(area)
        time += 8 * QuietZones.DAY_MILLIS
        zones.refresh(LonLatBox(2.30, 48.80, 2.35, 48.85))
        assertEquals(listOf(101L), zones.zonesIn(area).map { it.id })
        assertTrue(zones.dataTime(area) != null)
    }

    @Test
    fun `a saved zone asks for more cells than the screen, then counts its zones and their weight`() {
        val source = FakeSource(BiodivSportsParser.parseZones(zoneJson).zones)
        val zones = zones(source)
        // About 5 cells by 5: wider than the screen allows, within a saved zone.
        val wide = LonLatBox(6.5, 45.7, 7.9, 46.6)
        val cells = DataGrid.cellsOf(wide).size
        assertTrue(cells > QuietZones.MAX_CELLS && cells <= QuietZones.MAX_AREA_CELLS)
        assertNull(zones.figures(wide))
        assertEquals(0, zones.refresh(wide))
        assertEquals(cells, zones.refresh(wide, QuietZones.MAX_AREA_CELLS))
        val figures = zones.figures(wide)!!
        assertEquals(1, figures.zones)
        assertTrue(figures.bytes > 200, "the feature of the zone: ${figures.bytes} bytes")
        assertEquals(time, figures.dataTime)
        // A place with no zone: none, but data.
        val empty = LonLatBox(2.30, 48.80, 2.35, 48.85)
        zones.refresh(empty)
        assertEquals(0, zones.figures(empty)!!.zones)
    }

    @Test
    fun `the client asks every page of the rectangle with an identifying User-Agent`() {
        MockWebServer().use { server ->
            val page2 = server.url("/api/v2/sensitivearea/?page=2").toString()
            server.enqueue(MockResponse().setBody(zoneJson.replace("\"next\":null", "\"next\":\"$page2\"")))
            server.enqueue(MockResponse().setBody(zoneJson.replace("\"id\":101", "\"id\":102")))
            val client = BiodivSportsClient(OkHttpClient(), server.url("/").toString().trimEnd('/'), "ToolMap/test")
            val found = client.zonesOf(DataGrid.cellAt(6.87, 45.93))
            assertEquals(listOf(101L, 102L), found.map { it.zone.id })
            val first = server.takeRequest()
            assertEquals("ToolMap/test", first.getHeader("User-Agent"))
            val url = requireNotNull(first.requestUrl)
            assertEquals("geojson", url.queryParameter("format"))
            assertEquals("ignore", url.queryParameter("period"))
            assertEquals("1000", url.queryParameter("page_size"))
            assertEquals(4, url.queryParameter("in_bbox")?.split(",")?.size)
            assertEquals("2", server.takeRequest().requestUrl?.queryParameter("page"))
        }
    }

    /**
     * The service as it answers (curl, 2026-12-13): the GeoJSON of the zones is refused with 406 to
     * `Accept: application/json`, given without Accept or with `application/geo+json`; the practices take JSON.
     */
    @Test
    fun `the zones are asked as GeoJSON, which the service refuses to a JSON Accept`() {
        MockWebServer().use { server ->
            server.dispatcher =
                object : Dispatcher() {
                    override fun dispatch(request: RecordedRequest): MockResponse {
                        val accept = request.getHeader("Accept")
                        val geojson = request.requestUrl?.queryParameter("format") == "geojson"
                        return when {
                            geojson && accept != null && "application/geo+json" !in accept && "*/*" !in accept -> {
                                MockResponse().setResponseCode(406)
                            }

                            geojson -> {
                                MockResponse().setBody(zoneJson)
                            }

                            else -> {
                                MockResponse().setBody(practicesJson)
                            }
                        }
                    }
                }
            val client = BiodivSportsClient(OkHttpClient(), server.url("/").toString().trimEnd('/'))
            assertEquals(listOf(101L), client.zonesOf(DataGrid.cellAt(6.87, 45.93)).map { it.zone.id })
            assertTrue(client.practices().isNotEmpty())
        }
    }

    @Test
    fun `an HTTP error is an expected failure`() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(503))
            val client = BiodivSportsClient(OkHttpClient(), server.url("/").toString().trimEnd('/'))
            val failure = runCatchingIo { client.zonesOf(DataCell(531, 364)) }
            assertTrue(failure is QuietServiceException)
        }
    }

    private fun runCatchingIo(block: () -> Unit): IOException? =
        try {
            block()
            null
        } catch (e: IOException) {
            e
        }
}
