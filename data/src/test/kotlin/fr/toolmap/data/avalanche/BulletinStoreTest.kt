package fr.toolmap.data.avalanche

import fr.toolmap.core.avalanche.BulletinReader
import java.io.File
import java.nio.file.Files
import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Each bulletin file is parsed once, however many tiles ask for it: parsing every kept bulletin for every tile
 * overflowed the JNI global references of Android's XML parser (native crash of 0.4.1227, 2026-12-20).
 */
class BulletinStoreTest {
    private val dir: File = Files.createTempDirectory("bulletins").toFile()
    private val parses = AtomicInteger()
    private val store =
        BulletinStore(dir) { bytes ->
            parses.incrementAndGet()
            BulletinReader.read(bytes)
        }

    @AfterTest
    fun clean() {
        dir.deleteRecursively()
    }

    private fun xml(
        massif: Int,
        risk: Int,
    ) = """<BULLETINS_NEIGE_AVALANCHE ID="$massif" MASSIF="M$massif" DATEBULLETIN="2026-12-08T16:00:00"
           DATEVALIDITE="2026-12-09T16:00:00"><CARTOUCHERISQUE><RISQUE RISQUE1="$risk" RISQUEMAXI="$risk"/>
           </CARTOUCHERISQUE></BULLETINS_NEIGE_AVALANCHE>""".toByteArray()

    private fun keep(
        massif: Int,
        day: Int,
        risk: Int = 3,
    ) = store.save(massif, xml(massif, risk), Instant.parse("2026-12-0${day}T16:00:00Z"))

    @Test
    fun `each file is parsed once, whatever is asked and how often`() {
        keep(3, 6)
        keep(3, 7)
        keep(3, 8)
        repeat(200) {
            store.newest(3)
            store.known(3)
            store.forMap(3, Instant.parse("2026-12-08T17:00:00Z"))
            store.history(3)
        }
        assertEquals(3, parses.get())
    }

    @Test
    fun `the newest bulletin parses only the newest file`() {
        keep(3, 6)
        keep(3, 7)
        keep(3, 8, risk = 4)
        assertEquals(4, assertNotNull(store.newest(3)).bulletin.risk.highest)
        assertEquals(1, parses.get())
    }

    @Test
    fun `many threads asking at once parse each file once`() {
        keep(3, 7)
        keep(3, 8)
        val threads = Executors.newFixedThreadPool(32)
        val start = CountDownLatch(1)
        repeat(500) {
            threads.execute {
                start.await()
                store.history(3)
            }
        }
        start.countDown()
        threads.shutdown()
        assertTrue(threads.awaitTermination(30, TimeUnit.SECONDS))
        assertEquals(2, parses.get())
    }

    @Test
    fun `a newer bulletin is read when it comes, and a pruned file is forgotten`() {
        keep(3, 6)
        store.newest(3)
        keep(3, 8, risk = 5)
        assertEquals(5, assertNotNull(store.newest(3)).bulletin.risk.highest)
        store.prune(Instant.parse("2026-12-09T16:00:00Z"), keepDays = 1)
        assertEquals(1, store.history(3).size)
        assertEquals(2, parses.get())
    }
}
