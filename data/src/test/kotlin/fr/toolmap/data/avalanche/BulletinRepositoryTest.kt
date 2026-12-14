package fr.toolmap.data.avalanche

import fr.toolmap.core.avalanche.AvalancheBulletin
import fr.toolmap.core.avalanche.AvalancheSettings
import fr.toolmap.core.avalanche.KeyStatus
import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import java.io.File
import java.nio.file.Files
import java.time.Instant
import java.time.LocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BulletinRepositoryTest {
    private val server = MockWebServer()
    private val dir: File = Files.createTempDirectory("bulletins").toFile()
    private val problems = mutableListOf<Problem>()
    private val before = Problems.sink
    private var now = paris("2026-12-08T16:20")
    private var avalanche = AvalancheSettings(apiKey = KEY)

    private val repository by lazy {
        BulletinRepository(
            BraClient(OkHttpClient(), server.url("/public/DPBRA/v1/")),
            BulletinStore(dir),
            settings = { avalanche },
            clock = { now },
        )
    }

    @BeforeTest
    fun start() {
        server.start()
        Problems.sink = Problems.Sink { problems += it }
    }

    @AfterTest
    fun stop() {
        Problems.sink = before
        server.shutdown()
        dir.deleteRecursively()
    }

    private fun paris(text: String): Instant =
        LocalDateTime.parse(text).atZone(AvalancheBulletin.FRENCH_TIME).toInstant()

    private fun bulletin(
        massif: Int,
        issued: String,
        validUntil: String,
    ) = MockResponse().setBody(
        """<BULLETINS_NEIGE_AVALANCHE ID="$massif" MASSIF="M$massif" DATEBULLETIN="$issued" DATEVALIDITE="$validUntil">
          <CARTOUCHERISQUE><RISQUE RISQUE1="3" RISQUEMAXI="3"/></CARTOUCHERISQUE>
        </BULLETINS_NEIGE_AVALANCHE>""",
    )

    private fun refresh(vararg massifs: Int) = runBlocking { repository.refresh(massifs.toList()) }

    private fun forMap(massif: Int) = runBlocking { repository.forMap(massif) }

    @Test
    fun `nothing is asked while the bulletins are off or without a key`() {
        avalanche = AvalancheSettings(apiKey = "")
        assertEquals(BulletinRepository.Refresh(), refresh(3))
        avalanche = AvalancheSettings(enabled = false, apiKey = KEY)
        assertEquals(BulletinRepository.Refresh(), refresh(3))
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `a bulletin is downloaded once, kept, and not asked again before the next publication`() {
        server.enqueue(bulletin(3, "2026-12-08T16:00:00", "2026-12-09T16:00:00"))
        assertEquals(setOf(3), refresh(3).updated)
        val request = server.takeRequest()
        assertEquals("/public/DPBRA/v1/massif/BRA?id-massif=3&format=xml", request.path)
        assertEquals(KEY, request.getHeader("apikey"))
        assertEquals(3, forMap(3)?.risk?.level1)
        // Ten minutes later, during the evening and the next morning: nothing asked, the bulletin is fresh.
        for (time in listOf("2026-12-08T16:35", "2026-12-08T21:00", "2026-12-09T09:00")) {
            now = paris(time)
            assertEquals(BulletinRepository.Refresh(), refresh(3))
        }
        assertEquals(1, server.requestCount)
        assertTrue(problems.isEmpty())
    }

    @Test
    fun `an expired bulletin is never given to the map, even when nothing newer comes`() {
        server.enqueue(bulletin(3, "2026-12-08T16:00:00", "2026-12-09T16:00:00"))
        refresh(3)
        now = paris("2026-12-09T15:59")
        assertNotNull(forMap(3))
        now = paris("2026-12-09T16:00")
        assertNull(forMap(3))
        // The new bulletin does not come (server down): still nothing on the map, the old one kept for its sheet.
        server.enqueue(MockResponse().setResponseCode(503))
        now = paris("2026-12-09T16:05")
        assertEquals(BulletinRepository.Refresh(), refresh(3))
        assertNull(forMap(3))
        assertEquals(1, runBlocking { repository.history(3) }.size)
        assertTrue(problems.single().expected)
        // Asked again ten minutes later, during the hours of the publication.
        server.enqueue(bulletin(3, "2026-12-09T16:00:00", "2026-12-10T16:00:00"))
        now = paris("2026-12-09T16:14")
        assertEquals(BulletinRepository.Refresh(), refresh(3))
        now = paris("2026-12-09T16:15")
        assertEquals(setOf(3), refresh(3).updated)
        assertEquals(LocalDateTime.parse("2026-12-09T16:00"), forMap(3)?.issued)
        assertEquals(2, runBlocking { repository.history(3) }.size)
    }

    @Test
    fun `a refused key stops the round`() {
        server.enqueue(MockResponse().setResponseCode(403))
        assertEquals(BulletinRepository.Refresh(keyRefused = KeyStatus.NO_SUBSCRIPTION), refresh(3, 4, 5))
        assertEquals(1, server.requestCount)
        server.enqueue(MockResponse().setResponseCode(401))
        assertEquals(KeyStatus.REFUSED, refresh(3).keyRefused)
    }

    @Test
    fun `out of season, a massif is asked once a day`() {
        now = paris("2026-06-10T08:00")
        server.enqueue(MockResponse().setResponseCode(404))
        refresh(3)
        server.enqueue(MockResponse().setBody("<message>Pas de bulletin</message>"))
        refresh(4)
        now = paris("2026-06-10T20:00")
        assertEquals(BulletinRepository.Refresh(), refresh(3, 4))
        assertEquals(2, server.requestCount)
        now = paris("2026-06-11T08:00")
        server.enqueue(MockResponse().setResponseCode(404))
        server.enqueue(MockResponse().setResponseCode(404))
        refresh(3, 4)
        assertEquals(4, server.requestCount)
        assertTrue(problems.isEmpty())
    }

    @Test
    fun `old bulletins are deleted after the days kept, the newest stays`() {
        server.enqueue(bulletin(3, "2026-12-01T16:00:00", "2026-12-02T16:00:00"))
        now = paris("2026-12-01T16:20")
        refresh(3)
        server.enqueue(bulletin(3, "2026-12-02T16:00:00", "2026-12-03T16:00:00"))
        now = paris("2026-12-02T16:20")
        refresh(3)
        assertEquals(2, runBlocking { repository.history(3) }.size)
        // Nine days later, the round deletes both but the newest, though nothing new came (404).
        server.enqueue(MockResponse().setResponseCode(404))
        now = paris("2026-12-11T16:20")
        refresh(3)
        val kept = runBlocking { repository.history(3) }
        assertEquals(listOf(LocalDateTime.parse("2026-12-02T16:00")), kept.map { it.bulletin.issued })
    }

    private companion object {
        /** A made-up key, of the shape of the real ones. */
        const val KEY = "eyJ0ZXN0IjoidG9vbG1hcCJ9.c2FtcGxlS2V5Rm9yVGVzdHM3ZjlhMTIz"
    }
}
