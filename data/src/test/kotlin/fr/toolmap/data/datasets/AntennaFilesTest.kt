package fr.toolmap.data.datasets

import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.datalayer.NetworkParams
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okio.Buffer
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.zip.GZIPOutputStream
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The France file of the antennas downloaded from the releases of the app (P41.12.2, spec § 2.1). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AntennaFilesTest {
    private val dir: File = kotlin.io.path.createTempDirectory("toolmap-antennas").toFile()
    private val server = MockWebServer().apply { start() }
    private val store = AntennaStore(dir)
    private var time = LocalDate.of(2026, 12, 4).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
    private var offline = false
    private var metered = false

    private val files =
        AntennaFiles({ store }, OkHttpClient(), { offline }, { metered }, { time }, server.url("/releases").toString())

    @After
    fun tearDown() {
        server.shutdown()
        dir.deleteRecursively()
    }

    private fun gzip(text: String): Buffer {
        val bytes = ByteArrayOutputStream()
        GZIPOutputStream(bytes).use { it.write(text.toByteArray()) }
        return Buffer().write(bytes.toByteArray())
    }

    private fun file(
        date: String,
        vararg lines: String,
    ) = gzip((listOf("toolmap-anfr\t1\t$date") + lines).joinToString("\n") + "\n")

    private fun releases(tag: String) =
        MockResponse().setBody(
            """[{"tag_name":"android-0.4.505","assets":[]},""" +
                """{"tag_name":"$tag","assets":[{"name":"antennes-france.tsv.gz",""" +
                """"browser_download_url":"${server.url("/$tag.gz")}","size":100}]}]""",
        )

    private val midi = "1722557\t45.87861\t6.88722\t21\tAiguille du Midi\tfree|2024-05-31|LTE 700/200.240.340"
    private val sappey = "900123\t45.10000\t5.90000\t30\tLe Sappey\tbouygues|2011-03-12|UMTS 2100/0.120.240"

    @Test
    fun `the file is downloaded once, read, then left alone for a month`() {
        server.enqueue(releases("donnees-anfr-2026-12-03"))
        server.enqueue(MockResponse().setBody(file("2026-12-03", midi, sappey, "ligne abîmée")))
        assertTrue(files.ensure())
        assertEquals(2, store.count())
        assertEquals(LocalDate.of(2026, 12, 3), store.fileDate())
        assertEquals("donnees-anfr-2026-12-03", store.tag())
        val site = store.sitesIn(LonLatBox(6.8, 45.8, 6.9, 45.9)).single()
        assertEquals(NetworkParams.Operator.FREE, site.operators.single().operator)
        assertEquals("ToolMap/0.1 (+https://github.com/JRRocks/ToolMap)", server.takeRequest().getHeader("User-Agent"))

        time += 20 * DAY
        assertFalse(files.ensure())
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `an old file is looked for again on a network that is not metered, once a day`() {
        server.enqueue(releases("donnees-anfr-2026-12-03"))
        server.enqueue(MockResponse().setBody(file("2026-12-03", midi)))
        files.ensure()
        time += 40 * DAY
        metered = true
        assertFalse(files.ensure())
        assertEquals(2, server.requestCount)

        metered = false
        server.enqueue(releases("donnees-anfr-2026-12-03"))
        assertFalse(files.ensure())
        assertEquals(3, server.requestCount)
        time += DAY / 2
        assertFalse(files.ensure())
        assertEquals(3, server.requestCount)

        time += DAY
        server.enqueue(releases("donnees-anfr-2027-01-03"))
        server.enqueue(MockResponse().setBody(file("2027-01-03", midi, sappey)))
        assertTrue(files.ensure())
        assertEquals(LocalDate.of(2027, 1, 3), store.fileDate())
        assertEquals(2, store.count())
    }

    @Test
    fun `a broken file or an HTTP error keeps the previous one and waits an hour`() {
        server.enqueue(releases("donnees-anfr-2026-12-03"))
        server.enqueue(MockResponse().setBody(file("2026-12-03", midi)))
        files.ensure()
        time += 40 * DAY
        server.enqueue(releases("donnees-anfr-2027-01-03"))
        server.enqueue(MockResponse().setBody(gzip("id;adm_lb_nom;sup_id\n1;FREE;2\n")))
        assertFalse(files.ensure())
        assertEquals(LocalDate.of(2026, 12, 3), store.fileDate())
        assertEquals(1, store.count())

        time += 30 * 60 * 1000L
        assertFalse(files.ensure())
        assertEquals(4, server.requestCount)
        time += 31 * 60 * 1000L
        server.enqueue(MockResponse().setResponseCode(503))
        assertFalse(files.ensure())
        assertEquals(5, server.requestCount)
        assertEquals(1, store.count())
    }

    @Test
    fun `offline, nothing is asked`() {
        offline = true
        assertFalse(files.ensure())
        assertEquals(0, server.requestCount)
        assertEquals(null, store.fileDate())
    }

    private companion object {
        const val DAY = 24L * 3600 * 1000
    }
}
