package fr.toolmap.data.tiles

import fr.toolmap.core.avalanche.AvalancheBulletin
import fr.toolmap.core.avalanche.AvalancheSettings
import fr.toolmap.core.avalanche.BulletinRead
import fr.toolmap.core.avalanche.BulletinReader
import fr.toolmap.core.avalanche.BulletinSchedule
import fr.toolmap.core.avalanche.MassifMap
import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.data.avalanche.BraClient
import fr.toolmap.data.avalanche.BulletinRepository
import fr.toolmap.data.avalanche.BulletinStore
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.lang.management.ManagementFactory
import java.nio.file.Files
import java.time.Instant
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Battery of P41 (2026-12-20) around the native crash of 0.4.1227 (JNI global references of the XML parser full): the
 * risk tiles drawn by the interceptor on many threads, with the bulletins read as the app reads them
 * (`TileModule`: `BulletinRepository.forMapNow`), and the number of parses and the memory allocated, measured before
 * (the code of 0.4.1228, rebuilt here) and after the fix.
 */
class RiskTileBulletinLoadTest {
    private val dir: File = Files.createTempDirectory("risk-load").toFile()
    private val parses = AtomicInteger()
    private val problems: MutableList<Problem> = Collections.synchronizedList(ArrayList())
    private val previousSink = Problems.sink
    private val now = Instant.parse("2026-12-08T17:00:00Z")

    init {
        Problems.sink = Problems.Sink { problems.add(it) }
    }

    @AfterTest
    fun clean() {
        Problems.sink = previousSink
        dir.deleteRecursively()
    }

    private fun xml(
        massif: Int,
        tag: String,
    ) = """<BULLETINS_NEIGE_AVALANCHE ID="$massif" MASSIF="$tag" DATEBULLETIN="2026-12-08T16:00:00"
           DATEVALIDITE="2026-12-09T16:00:00"><CARTOUCHERISQUE><RISQUE RISQUE1="3" RISQUEMAXI="4"/>
           <RESUME>${"Plaques à vent sur les pentes nord. ".repeat(60)}</RESUME></CARTOUCHERISQUE>
           </BULLETINS_NEIGE_AVALANCHE>""".toByteArray()

    private val countingReader: (ByteArray) -> BulletinRead = { bytes ->
        parses.incrementAndGet()
        BulletinReader.read(bytes)
    }

    /** [kept] bulletins of every French massif, a day apart, the newest received at 16:00 on 8 Dec. */
    private fun keepEverywhere(
        store: BulletinStore,
        kept: Int,
    ) {
        for (massif in MassifMap.FRANCE.massifs) {
            for (k in kept - 1 downTo 0) {
                store.save(
                    massif.number,
                    xml(massif.number, "D$k"),
                    Instant.parse("2026-12-08T16:00:00Z").minusSeconds(86_400L * k),
                )
            }
        }
    }

    /** Tiles of 8 px drawn without relief (below zoom 12): only the bulletins matter. */
    private class FlatMasker : ElevationMasker {
        override fun dem(
            key: String,
            isCancelled: () -> Boolean,
            load: () -> ByteArray?,
        ): DemGrid? = null

        override fun mask(
            tile: ByteArray,
            dem: DemGrid,
            window: DemWindow,
            mask: TerrainMask,
            terrain: TerrainGrid?,
            bulletin: BulletinZones?,
            zone: ((Int) -> ByteArray)?,
        ): ByteArray = byteArrayOf(1)

        override fun cut(
            tile: ByteArray,
            alphas: (Int) -> ByteArray,
        ): ByteArray = byteArrayOf(1)

        override fun png(
            pixels: IntArray,
            size: Int,
        ): ByteArray = byteArrayOf(1)
    }

    /** The 36 tiles of zoom 10 around the northern Alps, each asked [times] times by [threads] threads at once. */
    private fun drawTiles(
        bulletins: (Int) -> AvalancheBulletin?,
        threads: Int = 24,
        times: Int = 8,
    ): Map<Int, Int> {
        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(
                    TileInterceptor(
                        StaticSourceLookup(emptyList()),
                        InMemoryTileStore(),
                        TileStats(),
                        OfflineMode(),
                        masker = FlatMasker(),
                        bulletins = bulletins,
                    ),
                ).build()
        val tiles = (529..534).flatMap { x -> (362..367).map { y -> "10/$x/$y" } }
        val codes = ConcurrentHashMap<Int, AtomicInteger>()
        val pool = Executors.newFixedThreadPool(threads)
        val barrier = CyclicBarrier(threads)
        try {
            val jobs =
                List(threads) { t ->
                    pool.submit {
                        barrier.await(10, TimeUnit.SECONDS)
                        repeat(times) { round ->
                            for (i in tiles.indices) {
                                val tile = tiles[(i + t + round) % tiles.size]
                                val url = "https://${TileHost.HOST}/bera/$tile?bra=1&pal=B&min=30"
                                val code = client.newCall(Request.Builder().url(url).build()).execute().use { it.code }
                                codes.computeIfAbsent(code) { AtomicInteger() }.incrementAndGet()
                            }
                        }
                    }
                }
            jobs.forEach { it.get(120, TimeUnit.SECONDS) }
        } finally {
            pool.shutdownNow()
        }
        return codes.mapValues { it.value.get() }
    }

    @Test
    fun `many threads drawing risk tiles parse the newest bulletin of each massif once`() {
        val store = BulletinStore(dir, countingReader)
        keepEverywhere(store, kept = 4)
        val repository =
            BulletinRepository(
                BraClient(OkHttpClient(), "http://localhost.invalid/".toHttpUrl()),
                store,
                settings = { AvalancheSettings(apiKey = "") },
                clock = { now },
            )
        val asked = Collections.newSetFromMap(ConcurrentHashMap<Int, Boolean>())
        val calls = AtomicLong()
        val codes =
            drawTiles({ massif ->
                asked += massif
                calls.incrementAndGet()
                repository.forMapNow(massif)
            })
        assertTrue((codes[200] ?: 0) > 0, "risk tiles were drawn: $codes")
        assertEquals(setOf(200, 404), codes.keys + 404, "only drawn tiles or tiles outside every massif: $codes")
        assertTrue(calls.get() > 1_000, "the tiles asked for bulletins ${calls.get()} times")
        assertEquals(asked.size, parses.get(), "one parse per massif asked (${asked.size}), for ${calls.get()} asks")
        assertEquals(emptyList(), problems.map { it.where })
    }

    @Test
    fun `measure - parses and memory per tile, before and after the fix`() {
        val kept = 4
        val store = BulletinStore(dir, countingReader)
        keepEverywhere(store, kept)
        val massifs = MassifMap.FRANCE.massifs.map { it.number }
        val beforeStore = LegacyStore(dir) { bytes -> countingReader(bytes) }

        // What the interceptor and the banner asked of the store for each tile in 0.4.1228 at worst (cache of the
        // repository just cleared by a round, and « hors saison » read without the lock): the newest bulletin and what
        // is known of the massif, each of which parsed every bulletin kept. 64 tile threads, the same asks.
        fun run(ask: (Int) -> Unit): Pair<Int, Long> {
            parses.set(0)
            val allocated = AtomicLong()
            val pool = Executors.newFixedThreadPool(16)
            val bean = ManagementFactory.getThreadMXBean() as com.sun.management.ThreadMXBean
            try {
                List(64) { t ->
                    pool.submit {
                        val start = bean.getThreadAllocatedBytes(Thread.currentThread().id)
                        repeat(20) { i -> ask(massifs[(t * 7 + i) % massifs.size]) }
                        allocated.addAndGet(bean.getThreadAllocatedBytes(Thread.currentThread().id) - start)
                    }
                }.forEach { it.get(120, TimeUnit.SECONDS) }
            } finally {
                pool.shutdownNow()
            }
            return parses.get() to allocated.get()
        }
        val asks = 64 * 20
        val (beforeParses, beforeBytes) =
            run { m ->
                beforeStore.newestByHistory(m)
                beforeStore.known(m)
            }
        // After: the same asks, the first ones warm the cache like the first tiles shown.
        val (afterParses, afterBytes) =
            run { m ->
                store.forMap(m, now)
                store.known(m)
            }
        val (warmParses, warmBytes) =
            run { m ->
                store.forMap(m, now)
                store.known(m)
            }
        val line =
            "bulletin parses for $asks tile asks over ${massifs.size} massifs ($kept kept each): " +
                "before $beforeParses (${beforeBytes / 1024} KiB allocated), " +
                "after $afterParses (${afterBytes / 1024} KiB), then $warmParses (${warmBytes / 1024} KiB)"
        println(line)
        File("build").mkdirs()
        File("build/bulletin-parse-measure.txt").writeText(line + "\n")
        // Before: every ask parsed every kept bulletin, twice (newest, then known).
        assertEquals(asks * 2 * kept, beforeParses)
        // After: each newest bulletin once, the older ones never; then nothing at all.
        assertTrue(afterParses <= massifs.size, "after: $afterParses parses")
        assertEquals(0, warmParses)
        assertTrue(warmBytes * 10 < beforeBytes, "memory: before $beforeBytes bytes, after $warmBytes")
        assertEquals(emptyList(), problems.map { it.where })
    }

    /** The reads of `BulletinStore` in 0.4.1228 (before commit fa74fec5): every call parsed every file kept. */
    private class LegacyStore(
        private val dir: File,
        private val reader: (ByteArray) -> BulletinRead,
    ) {
        private fun history(massif: Int): List<AvalancheBulletin> =
            File(dir, massif.toString())
                .listFiles { f -> f.isFile && f.name.endsWith(".xml") }
                .orEmpty()
                .sortedByDescending { it.name.removeSuffix(".xml").toLongOrNull() ?: 0 }
                .mapNotNull { (reader(it.readBytes()) as? BulletinRead.Read)?.bulletin }

        fun newestByHistory(massif: Int): AvalancheBulletin? =
            history(massif).firstOrNull()?.takeIf {
                BulletinSchedule.usableOnMap(
                    it,
                    Instant.parse("2026-12-08T17:00:00Z").atZone(AvalancheBulletin.FRENCH_TIME),
                )
            }

        fun known(massif: Int): AvalancheBulletin? = history(massif).firstOrNull()
    }
}
