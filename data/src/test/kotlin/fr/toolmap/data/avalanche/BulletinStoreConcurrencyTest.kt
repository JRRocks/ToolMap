package fr.toolmap.data.avalanche

import fr.toolmap.core.avalanche.AvalancheSettings
import fr.toolmap.data.avalanche.BulletinFixtures.xml
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import java.io.File
import java.nio.file.Files
import java.time.Instant
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Battery of P41 (2026-12-20), concurrency and load on the bulletin cache of 0.4.1231: many tile threads read while
 * bulletins arrive and old ones are purged; no read fails, no file is parsed twice, nothing but expected problems.
 */
class BulletinStoreConcurrencyTest {
    private val dir: File = Files.createTempDirectory("bulletins-load").toFile()
    private val reader = CountingReader()
    private val store = BulletinStore(dir, reader)
    private val problems = ProblemCatcher()
    private val pool = Executors.newFixedThreadPool(THREADS)
    private val start = Instant.parse("2026-12-01T06:00:00Z")

    @AfterTest
    fun clean() {
        pool.shutdownNow()
        problems.close()
        dir.deleteRecursively()
    }

    @Test
    fun `tiles reading while bulletins arrive and are purged never fail and parse each file at most once`() {
        val massifs = (1..6).toList()
        // Two bulletins already kept in each massif.
        for (m in massifs) for (k in 0 until 2) store.save(m, xml(m, tag = "F$m-$k"), start.plusSeconds(k * 3600L))
        val failures = Collections.synchronizedList(ArrayList<Throwable>())
        val seen = Collections.synchronizedSet(HashSet<String>())
        val writing = AtomicBoolean(true)
        val go = CountDownLatch(1)
        val readers =
            List(THREADS - 1) { t ->
                pool.submit {
                    val random = Random(t)
                    go.await()
                    try {
                        var rounds = 0
                        while (writing.get() || rounds < 200) {
                            val m = massifs[random.nextInt(massifs.size)]
                            when (random.nextInt(4)) {
                                0 -> store.newest(m)?.let { seen += it.bulletin.massifName }
                                1 -> store.history(m).forEach { seen += it.bulletin.massifName }
                                2 -> store.known(m)
                                else -> store.forMap(m, start)
                            }
                            rounds++
                        }
                    } catch (e: Throwable) {
                        failures += e
                    }
                }
            }
        val writer =
            pool.submit {
                go.await()
                try {
                    // 30 new bulletins per massif, an hour apart, each round followed by a purge of those over 3 h old.
                    for (k in 2 until 32) {
                        val at = start.plusSeconds(k * 3600L)
                        for (m in massifs) store.save(m, xml(m, tag = "F$m-$k"), at)
                        store.prune(at, keepDays = 0)
                    }
                } catch (e: Throwable) {
                    failures += e
                } finally {
                    writing.set(false)
                }
            }
        go.countDown()
        writer.get(60, TimeUnit.SECONDS)
        readers.forEach { it.get(60, TimeUnit.SECONDS) }

        assertEquals(emptyList(), failures.toList())
        assertEquals(emptyList(), problems.bugs().map { "${it.where}: ${it.error}" })
        // Only files purged while being read may fail, as expected problems of the read.
        assertTrue(
            problems.expected().all {
                it.where == "bera.store.read"
            },
            problems.expected().map { it.where }.toString(),
        )
        // Each file was parsed at most once, whatever the number of threads.
        val twice = reader.byTag.filterValues { it.get() > 1 }
        assertEquals(emptyMap(), twice.mapValues { it.value.get() })
        // In the end, each massif holds only its newest bulletin, which every read gives.
        for (m in massifs) {
            assertEquals(listOf("F$m-31"), store.history(m).map { it.bulletin.massifName })
            assertEquals("F$m-31", assertNotNull(store.newest(m)).bulletin.massifName)
        }
        assertTrue(seen.size >= massifs.size, "the readers saw bulletins: $seen")
    }

    @Test
    fun `a thousand threads asking the same new file at the same instant parse it once`() {
        store.save(3, xml(3, tag = "ONE"), start)
        val crowd = Executors.newFixedThreadPool(200)
        val barrier = CyclicBarrier(200)
        try {
            val futures =
                List(1000) {
                    crowd.submit<String?> {
                        if (it < 200) barrier.await(10, TimeUnit.SECONDS)
                        store.newest(3)?.bulletin?.massifName
                    }
                }
            assertTrue(futures.all { it.get(30, TimeUnit.SECONDS) == "ONE" })
        } finally {
            crowd.shutdownNow()
        }
        assertEquals(1, reader.total.get())
    }

    @Test
    fun `the repository keeps one newest bulletin per massif for the tiles, read once, renewed by a new bulletin`() {
        val massifs = 1..10
        for (m in massifs) store.save(m, xml(m, tag = "R$m"), start)
        var now = Instant.parse("2026-12-08T17:00:00Z")
        val repository =
            BulletinRepository(
                BraClient(OkHttpClient(), "http://localhost.invalid/".toHttpUrl()),
                store,
                settings = { AvalancheSettings(apiKey = "") },
                clock = { now },
            )
        val barrier = CyclicBarrier(THREADS)
        val futures =
            List(THREADS) { t ->
                pool.submit<Int> {
                    barrier.await(10, TimeUnit.SECONDS)
                    var found = 0
                    repeat(500) { i ->
                        val m = massifs.first + (i + t) % massifs.count()
                        if (repository.forMapNow(m) != null) found++
                        repository.newestNow(m)
                    }
                    found
                }
            }
        assertTrue(futures.all { it.get(60, TimeUnit.SECONDS) == 500 })
        assertEquals(massifs.count(), reader.total.get(), "one parse per massif for 32 000 tile reads")
        // A massif without any bulletin is remembered as such, without a parse.
        repeat(100) { assertNull(repository.newestNow(42)) }
        assertEquals(massifs.count(), reader.total.get())

        // A new bulletin of massif 3 (« Réessayer », the testing tools): the tiles get it, one more parse only.
        val newer = xml(3, risk = 5, tag = "R3-NEW")
        assertTrue(runBlocking { repository.keepNow(3, newer) })
        repeat(100) { assertEquals("R3-NEW", repository.newestNow(3)?.massifName) }
        // keepNow reads the bytes itself (not through the store's reader), then the store parses the new file once.
        assertEquals(massifs.count() + 1, reader.total.get())

        // Past its validity: still the newest for the banner, never on the map.
        now = Instant.parse("2026-12-10T12:00:00Z")
        assertNull(repository.forMapNow(3))
        assertEquals("R3-NEW", repository.newestNow(3)?.massifName)
        assertEquals(emptyList(), problems.all.map { it.where })
    }

    private companion object {
        const val THREADS = 32
    }
}
