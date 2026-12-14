package fr.toolmap.data.tutorial

import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.tutorial.TutorialAssets
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import okio.Buffer
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TutorialDownloaderTest {
    @get:Rule val folder = TemporaryFolder()
    private val server = MockWebServer()
    private val problems = mutableListOf<Problem>()
    private lateinit var previous: Problems.Sink

    @Before
    fun setUp() {
        server.start()
        previous = Problems.sink
        Problems.sink = Problems.Sink { problems += it }
    }

    @After
    fun tearDown() {
        Problems.sink = previous
        server.shutdown()
    }

    private fun asset(
        name: String,
        bytes: ByteArray,
    ) = TutorialAssets.Asset(name, bytes.size.toLong(), TutorialAssets.sha256(bytes), "© OpenStreetMap contributors")

    private fun downloader(dir: java.io.File = folder.root.resolve("tuto")) =
        TutorialDownloader(OkHttpClient(), dir) { server.url("/tuto-1/${it.name}").toString() }

    @Test
    fun `files are taken one at a time in the order of the queue and kept checked`() {
        val a = "aaaa".toByteArray()
        val b = "bbbbbb".toByteArray()
        server.enqueue(MockResponse().setBody(Buffer().write(a)))
        server.enqueue(MockResponse().setBody(Buffer().write(b)))
        val files = downloader().fetchAll(listOf(asset("illus-imprimer.webp", a), asset("illus-partage.webp", b)))
        assertEquals(listOf("illus-imprimer.webp", "illus-partage.webp"), files.keys.toList())
        assertEquals("/tuto-1/illus-imprimer.webp", server.takeRequest().path)
        assertEquals("/tuto-1/illus-partage.webp", server.takeRequest().path)
        assertTrue(problems.isEmpty())
    }

    @Test
    fun `a wrong hash is refused, reported as a bug, and nothing is kept`() {
        val good = "good".toByteArray()
        server.enqueue(MockResponse().setBody("evil"))
        val dir = folder.root.resolve("tuto")
        assertNull(downloader(dir).fetch(asset("illus-rouge.webp", good)))
        assertFalse(dir.resolve("illus-rouge.webp").exists())
        assertEquals(listOf("tutorial.asset"), problems.map { it.where })
        assertFalse(problems.single().expected)
    }

    @Test
    fun `a network failure or a truncated file goes without a picture, signalled as expected`() {
        val bytes = "picture".toByteArray()
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        server.enqueue(MockResponse().setBody("pic"))
        server.enqueue(MockResponse().setResponseCode(404))
        val d = downloader()
        assertNull(d.fetch(asset("illus-croquis.webp", bytes)))
        assertNull(d.fetch(asset("illus-croquis.webp", bytes)))
        assertNull(d.fetch(asset("illus-croquis.webp", bytes)))
        assertEquals(3, problems.size)
        assertTrue(problems.all { it.expected && it.where == "tutorial.download" })
    }

    @Test
    fun `the folder is deleted at the end`() {
        val bytes = "x".toByteArray()
        server.enqueue(MockResponse().setBody("x"))
        val dir = folder.root.resolve("tuto")
        val d = downloader(dir)
        d.fetch(asset("illus-couleurs.webp", bytes))
        assertTrue(dir.exists())
        d.clear()
        assertFalse(dir.exists())
        d.clear()
        assertTrue(problems.isEmpty())
    }
}
