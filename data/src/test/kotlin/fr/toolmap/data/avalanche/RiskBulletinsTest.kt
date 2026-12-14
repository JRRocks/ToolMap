package fr.toolmap.data.avalanche

import fr.toolmap.core.avalanche.AvalancheBulletin
import fr.toolmap.core.avalanche.AvalancheSettings
import fr.toolmap.core.avalanche.BulletinTargets
import fr.toolmap.core.avalanche.MassifLabels
import fr.toolmap.core.avalanche.MassifMap
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.layers.LayerStack
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import java.io.File
import java.nio.file.Files
import java.time.Instant
import java.time.LocalDateTime
import java.util.Collections
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The triggers of the bulletin rounds and the `bra=` stamp of the risk layer (P41.1.7.3.3). */
class RiskBulletinsTest {
    private val server = MockWebServer()
    private val dir: File = Files.createTempDirectory("risk-bulletins").toFile()
    private val asked: MutableList<Int> = Collections.synchronizedList(mutableListOf())
    private var now = paris("2026-12-13T09:00")
    private var avalanche = AvalancheSettings(apiKey = KEY)
    private var zones = listOf<ZoneShape>()
    private var millis = 1_000L

    private val repository by lazy {
        BulletinRepository(
            BraClient(OkHttpClient(), server.url("/public/DPBRA/v1/")),
            BulletinStore(dir),
            settings = { avalanche },
            clock = { now },
        )
    }
    private val bulletins by lazy { RiskBulletins(repository, { avalanche }, { zones }, clock = { millis }) }

    private val withRisk = LayerStack().add("osm").add(RiskLayer.SOURCE_ID)

    @BeforeTest
    fun start() {
        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    val massif = requireNotNull(request.requestUrl?.queryParameter("id-massif")).toInt()
                    asked += massif
                    return MockResponse().setBody(
                        """<BULLETINS_NEIGE_AVALANCHE ID="$massif" MASSIF="M$massif" DATEBULLETIN="2026-12-12T16:00:00"
                          DATEVALIDITE="2026-12-13T16:00:00">
                          <CARTOUCHERISQUE><RISQUE RISQUE1="3" RISQUEMAXI="3"/></CARTOUCHERISQUE>
                        </BULLETINS_NEIGE_AVALANCHE>""",
                    )
                }
            }
        server.start()
    }

    @AfterTest
    fun stop() {
        server.shutdown()
        dir.deleteRecursively()
    }

    private fun paris(text: String): Instant =
        LocalDateTime.parse(text).atZone(AvalancheBulletin.FRENCH_TIME).toInstant()

    private fun chamonix(stack: LayerStack = withRisk) =
        runBlocking { bulletins.onScreen(stack, 45.88, 6.82, 45.96, 6.92) }

    private val chamonixMassifs = BulletinTargets.inBox(MassifMap.FRANCE, 45.88, 6.82, 45.96, 6.92)

    @Test
    fun `the massifs on screen are asked when a risk layer is shown, then the stamp changes`() {
        val before = bulletins.stamp.value
        assertEquals(emptySet(), chamonix(LayerStack().add("osm")).updated)
        assertEquals(0, server.requestCount)
        millis = 5_000L
        val round = chamonix()
        assertEquals(chamonixMassifs, round.updated)
        assertEquals(chamonixMassifs, asked.toSet())
        assertEquals(5_000L, bulletins.stamp.value)
        assertTrue(bulletins.stamp.value > before)
    }

    @Test
    fun `a massif already asked waits for the next opening of the map, then the schedule decides`() {
        chamonix()
        val count = server.requestCount
        chamonix()
        assertEquals(count, server.requestCount, "asked once until the map opens again")
        // Back to the foreground ten minutes later: asked again only if the schedule says it is due (it is not yet,
        // the bulletin kept is valid until 16:00 and the next one comes out at 16:00).
        bulletins.forget()
        now = paris("2026-12-13T09:10")
        chamonix()
        assertEquals(count, server.requestCount)
        // After the publication of the next bulletin: asked again.
        bulletins.forget()
        now = paris("2026-12-13T16:40")
        chamonix()
        assertEquals(count * 2, server.requestCount)
    }

    @Test
    fun `without a key nothing is asked nor marked asked, the key set they are`() {
        avalanche = AvalancheSettings(apiKey = "")
        chamonix()
        assertEquals(0, server.requestCount)
        avalanche = AvalancheSettings(apiKey = KEY)
        chamonix()
        assertEquals(chamonixMassifs, asked.toSet())
    }

    @Test
    fun `an offline zone asks its massifs, and the daily round those of every zone unless it is off`() {
        val zone = ZoneShape.Rectangle(west = 6.82, south = 45.88, east = 6.92, north = 45.96)
        assertEquals(chamonixMassifs, runBlocking { bulletins.zone(zone) }.updated)
        // Paris: no massif, nothing asked.
        assertEquals(emptySet(), runBlocking { bulletins.zone(ZoneShape.Rectangle(2.25, 48.80, 2.42, 48.90)) }.updated)
        asked.clear()
        now = paris("2026-12-13T16:30")
        zones = listOf(zone)
        avalanche = AvalancheSettings(apiKey = KEY, dailyDownload = false)
        assertEquals(emptySet(), runBlocking { bulletins.daily() }.updated)
        assertEquals(emptyList(), asked.toList())
        avalanche = AvalancheSettings(apiKey = KEY)
        assertEquals(chamonixMassifs, runBlocking { bulletins.daily() }.updated)
    }

    @Test
    fun `below the pixel zoom the massifs with a bulletin get their number`() {
        // Zoom 11 around Chamonix: 411 × 800 dp at density 1, about 0.56° by 0.43°.
        val screen =
            MassifLabels.Screen(
                411f,
                800f,
                doubleArrayOf(6.60, 46.13),
                doubleArrayOf(7.16, 46.13),
                doubleArrayOf(6.60, 45.70),
            )
        val free = MassifLabels.Free(6f, 264f, 405f, 780f)
        assertEquals(MassifLabels.EMPTY_GEOJSON, bulletins.labels(screen, free, 1f))
        chamonix()
        val json = bulletins.labels(screen, free, 1f)
        assertTrue("\"level\":3" in json, json)
        assertTrue("\"massif\":3}" in json, "Mont-Blanc numbered: $json")
    }

    @Test
    fun `the banner says the bulletin of the massif at the centre`() {
        // Chamonix is in the Mont-Blanc massif (3); the Lake of Geneva in none.
        assertEquals(
            RiskBulletins.Centre(3, null, missing = RiskBulletins.Missing.NEVER),
            bulletins.centre(45.9237, 6.8694),
        )
        assertEquals(null, bulletins.centre(46.45, 6.55))
        chamonix()
        val centre = requireNotNull(bulletins.centre(45.9237, 6.8694))
        assertEquals(3, centre.massif)
        assertEquals("M3", centre.summary?.name)
        assertEquals(setOf(3), centre.summary?.levels)
    }

    @Test
    fun `without any bulletin the banner says why - no key, out of season, or none received yet`() {
        avalanche = AvalancheSettings()
        assertEquals(RiskBulletins.Missing.NO_KEY, bulletins.centre(45.9237, 6.8694)?.missing)
        avalanche = AvalancheSettings(apiKey = KEY)
        assertEquals(RiskBulletins.Missing.NEVER, bulletins.centre(45.9237, 6.8694)?.missing)
        // Météo-France has no bulletin for the massif (404): out of season.
        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse = MockResponse().setResponseCode(404)
            }
        chamonix()
        assertEquals(RiskBulletins.Missing.OUT_OF_SEASON, bulletins.centre(45.9237, 6.8694)?.missing)
    }

    @Test
    fun `an expired bulletin gives its date to the banner, and « Réessayer » asks again at once`() {
        chamonix()
        now = paris("2026-12-14T09:00")
        val centre = requireNotNull(bulletins.centre(45.9237, 6.8694))
        assertEquals(null, centre.summary)
        assertEquals(LocalDateTime.parse("2026-12-12T16:00"), centre.expired)
        // The schedule would wait (just asked); « Réessayer » does not.
        asked.clear()
        runBlocking { bulletins.retry(3) }
        assertEquals(listOf(3), asked.toList())
    }

    @Test
    fun `a tap finds the massif, and its sheet says the bulletin kept and when it was received`() {
        assertEquals(3, bulletins.massifAt(45.9237, 6.8694))
        assertEquals(null, bulletins.massifAt(46.45, 6.55))
        assertEquals(null, runBlocking { bulletins.sheet(3) })
        chamonix()
        now = paris("2026-12-14T09:00")
        val sheet = requireNotNull(runBlocking { bulletins.sheet(3) })
        assertEquals(LocalDateTime.parse("2026-12-13T16:00"), sheet.details.validUntil)
        assertEquals(setOf(3), sheet.details.summary.levels)
        assertEquals(LocalDateTime.parse("2026-12-13T09:00"), sheet.received)
    }

    private companion object {
        /** A made-up key, of the shape of the real ones. */
        const val KEY = "eyJ0ZXN0IjoidG9vbG1hcCJ9.c2FtcGxlS2V5Rm9yVGVzdHM3ZjlhMTIz"
    }
}
