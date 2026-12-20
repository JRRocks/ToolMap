package fr.toolmap.data.avalanche

import fr.toolmap.data.avalanche.BulletinFixtures.xml
import java.io.File
import java.nio.file.Files
import java.time.Instant
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Battery of P41 (2026-12-20) around the bulletin cache of 0.4.1231: damaged, empty, huge, vanishing or stray files never
 * crash a read, are reported through `Problems` once per file and never parsed again while they stay the same.
 */
class BulletinStoreRobustnessTest {
    private val dir: File = Files.createTempDirectory("bulletins-robust").toFile()
    private val reader = CountingReader()
    private val store = BulletinStore(dir, reader)
    private val problems = ProblemCatcher()
    private val now = Instant.parse("2026-12-08T17:00:00Z")

    @AfterTest
    fun clean() {
        problems.close()
        dir.deleteRecursively()
    }

    private fun day(d: Int) = Instant.parse("2026-12-0${d}T16:00:00Z")

    /** Writes [bytes] as the file of [massif] received on day [d], as a damaged phone or an old version might. */
    private fun raw(
        massif: Int,
        d: Int,
        bytes: ByteArray,
    ): File = File(File(dir, "$massif").apply { mkdirs() }, "${day(d).toEpochMilli()}.xml").apply { writeBytes(bytes) }

    /** Every read the tiles, the banner and the sheet make, [times] times. */
    private fun readAll(
        massif: Int,
        times: Int = 50,
    ) = repeat(times) {
        store.newest(massif)
        store.history(massif)
        store.known(massif)
        store.forMap(massif, now)
    }

    @Test
    fun `a damaged newest file is reported once, never parsed again, and the one before it is used`() {
        store.save(3, xml(3, risk = 2, tag = "OLD"), day(6))
        raw(3, 7, "<BULLETINS_NEIGE_AVALANCHE ID=\"3\" MASSIF=\"X\"><CARTOUCHE".toByteArray())
        readAll(3)
        assertEquals("OLD", assertNotNull(store.newest(3)).bulletin.massifName)
        assertEquals(1, store.history(3).size)
        assertEquals(2, reader.total.get(), "one parse per file however often it is asked")
        assertEquals(listOf("avalanche.bulletin.xml"), problems.bugs().map { it.where }, "reported once, as a bug")
    }

    @Test
    fun `an empty file, a file of zeros and random bytes are reported, never thrown`() {
        val random = Random(1231)
        raw(5, 6, ByteArray(0))
        raw(5, 7, ByteArray(4096))
        raw(5, 8, random.nextBytes(64 * 1024))
        readAll(5)
        assertNull(store.newest(5))
        assertEquals(emptyList(), store.history(5))
        assertNull(store.forMap(5, now))
        assertNull(store.known(5).bulletin)
        assertEquals(3, reader.total.get())
        assertEquals(3, problems.bugs().size, "one report per damaged file: ${problems.bugs().map { it.where }}")
    }

    @Test
    fun `a bulletin of several megabytes reads once and stays in memory`() {
        val big = xml(7, risk = 4, tag = "BIG", filler = "Neige ventée. ".repeat(400_000))
        assertTrue(big.size > 5_000_000)
        store.save(7, big, day(8))
        readAll(7, times = 20)
        val kept = assertNotNull(store.forMap(7, now))
        assertEquals(4, kept.risk.highest)
        assertTrue(kept.summary.length > 5_000_000)
        assertEquals(1, reader.total.get())
        assertEquals(emptyList(), problems.all.toList())
    }

    @Test
    fun `a bulletin made only of nested elements reads without blowing the stack`() {
        // 20 000 levels of unknown elements inside the risk: skipped by the reader, never recursed into.
        val deep = "<A>".repeat(20_000) + "</A>".repeat(20_000)
        store.save(8, xml(8, tag = "DEEP", filler = deep), day(8))
        readAll(8, times = 5)
        assertEquals(1, reader.total.get())
        // Whatever the reader makes of it, a read never throws and anything wrong is reported.
        if (store.newest(8) == null) assertTrue(problems.bugs().isNotEmpty())
    }

    @Test
    fun `a file deleted between the listing and the read is an expected problem, and the reads go on`() {
        store.save(3, xml(3, tag = "A"), day(6))
        store.save(3, xml(3, tag = "B"), day(7))
        val older = File(File(dir, "3"), "${day(6).toEpochMilli()}.xml")
        // The newest is parsed first: delete the older one right then, as a purge by another thread would.
        reader.before = { if (older.exists()) older.delete() }
        val history = store.history(3)
        assertEquals(listOf("B"), history.map { it.bulletin.massifName })
        assertEquals(listOf("bera.store.read"), problems.expected().map { it.where })
        assertEquals(emptyList(), problems.bugs())
        reader.before = {}
        readAll(3)
        assertEquals("B", assertNotNull(store.newest(3)).bulletin.massifName)
        assertEquals(1, reader.byTag["B"]?.get())
    }

    @Test
    fun `a file rewritten under the same name is read again once, with its new content`() {
        store.save(3, xml(3, risk = 2, tag = "FIRST"), day(8))
        readAll(3, times = 10)
        // Same name, other size: an amended bulletin received in the same millisecond.
        store.save(3, xml(3, risk = 5, tag = "AMENDED", filler = "Modifié"), day(8))
        readAll(3, times = 10)
        assertEquals("AMENDED", assertNotNull(store.newest(3)).bulletin.massifName)
        // Same size, later date: read again too.
        val file = File(File(dir, "3"), "${day(8).toEpochMilli()}.xml")
        val same = xml(3, risk = 4, tag = "AMENDEX", filler = "Modifié")
        assertEquals(file.length(), same.size.toLong())
        file.writeBytes(same)
        file.setLastModified(file.lastModified() + 10_000)
        readAll(3, times = 10)
        assertEquals("AMENDEX", assertNotNull(store.newest(3)).bulletin.massifName)
        assertEquals(3, reader.total.get())
    }

    @Test
    fun `stray files, temporary files, folders named like bulletins and odd massif folders are left alone`() {
        store.save(3, xml(3, tag = "GOOD"), day(7))
        val folder = File(dir, "3")
        File(folder, "notanumber.xml").writeText("<x/>")
        File(folder, "${day(8).toEpochMilli()}.xml.tmp").writeText("half a bulletin")
        File(folder, "${day(8).toEpochMilli()}.xml").mkdirs() // a folder where a file should be
        File(dir, "massif").mkdirs()
        File(dir, "README").writeText("not a massif")
        readAll(3)
        assertEquals(listOf("GOOD"), store.history(3).map { it.bulletin.massifName })
        assertEquals(1, reader.total.get(), "no parse of a file that is not a bulletin")
        store.prune(day(9).plusSeconds(86_400L * 30), keepDays = 1)
        assertEquals(listOf("GOOD"), store.history(3).map { it.bulletin.massifName }, "the newest always stays")
        assertEquals(emptyList(), problems.all.toList())
    }

    @Test
    fun `a damaged request file reads as no request, a missing massif as nothing known`() {
        File(dir, "4").mkdirs()
        File(File(dir, "4"), "request").writeText("garbage")
        val known = store.known(4)
        assertNull(known.lastRequest)
        assertEquals(false, known.lastFoundNone)
        val nothing = store.known(99)
        assertNull(nothing.lastRequest)
        assertNull(nothing.bulletin)
        File(File(dir, "4"), "request").writeText("")
        assertNull(store.known(4).lastRequest)
        assertEquals(emptyList(), problems.all.toList())
    }

    @Test
    fun `a folder that disappears entirely, then comes back, is read again`() {
        store.save(3, xml(3, tag = "BEFORE"), day(7))
        readAll(3, times = 5)
        File(dir, "3").deleteRecursively()
        assertNull(store.newest(3))
        assertNull(store.forMap(3, now))
        store.save(3, xml(3, tag = "AFTER"), day(8))
        assertEquals("AFTER", assertNotNull(store.newest(3)).bulletin.massifName)
        assertEquals(2, reader.total.get())
    }

    @Test
    fun `an expired bulletin never colours the map, but stays the newest kept`() {
        store.save(3, xml(3, tag = "OLD"), day(8))
        val later = Instant.parse("2026-12-09T16:00:00Z") // 17:00 in Paris: past its validity
        assertNull(store.forMap(3, later))
        assertEquals("OLD", assertNotNull(store.newest(3)).bulletin.massifName)
        assertEquals("OLD", assertNotNull(store.known(3).bulletin).massifName)
        assertEquals(1, reader.total.get())
    }
}
