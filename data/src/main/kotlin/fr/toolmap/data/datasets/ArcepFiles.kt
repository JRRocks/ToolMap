package fr.toolmap.data.datasets

import android.database.sqlite.SQLiteException
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.network.ArcepFormatException
import fr.toolmap.core.network.ArcepIndex
import fr.toolmap.core.network.ArcepTile
import fr.toolmap.core.network.CoverageScan
import fr.toolmap.core.network.DataReleases
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.tiles.TileMath
import fr.toolmap.data.tiles.TileInterceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.zip.GZIPInputStream

/**
 * The ARCEP maps (P41.12.7, spec § 4.5, ADR-173): the index of the newest release `donnees-arcep-<quarter>`,
 * downloaded once a quarter (looked for again once a day, on a network that is not metered, when the maps are more than
 * a quarter old), then the tiles of a zone, each by one range request on the tiles file of the release. A failure
 * waits an hour. Blocking: called off the main thread.
 */
class ArcepFiles(
    private val store: () -> ArcepStore,
    private val client: OkHttpClient,
    private val isOffline: () -> Boolean,
    private val isMetered: () -> Boolean,
    private val now: () -> Long = System::currentTimeMillis,
    private val apiUrl: String = DataReleases.API_URL,
) {
    @Volatile private var failedAt: Long? = null

    @Volatile private var parsed: Pair<String, ArcepIndex>? = null

    /** What the maps weigh on the device (« Stockage », spec § 6). */
    fun bytes(): Long = store().bytes()

    /** The index on the device, or `null` before the first download. */
    fun index(): ArcepIndex? {
        val s = store()
        val tag = s.tag() ?: return null
        parsed?.takeIf { it.first == tag }?.let { return it.second }
        val bytes = s.index() ?: return null
        return try {
            ArcepIndex.parse(bytes).also { parsed = tag to it }
        } catch (e: ArcepFormatException) {
            Problems.expected("donnees.arcep.index", e)
            null
        }
    }

    /** Downloads the index when it is missing or due; returns true when a new one is in place. */
    @Synchronized
    fun ensureIndex(): Boolean {
        if (isOffline()) return false
        val time = now()
        if (failedAt?.let { time - it < RETRY_MILLIS } == true) return false
        val s = store()
        val date = index()?.date
        if (date != null) {
            val age = ChronoUnit.DAYS.between(date, Instant.ofEpochMilli(time).atOffset(ZoneOffset.UTC).toLocalDate())
            if (age < MAX_AGE_DAYS || isMetered()) return false
            if (time - (s.checkedAt() ?: 0L) < DAY_MILLIS) return false
        }
        return attempt {
            val body = get(apiUrl).use { it.body?.string() ?: throw IOException("empty answer") }
            val index = DataReleases.newest(body, DataReleases.ARCEP_PREFIX, DataReleases.ARCEP_INDEX)
            val tiles = DataReleases.newest(body, DataReleases.ARCEP_PREFIX, DataReleases.ARCEP_TILES)
            when {
                index == null || tiles == null || index.tag != tiles.tag -> {
                    throw ArcepFormatException("no ARCEP release")
                }

                index.tag == s.tag() -> {
                    s.setCheckedAt(time)
                    false
                }

                else -> {
                    val bytes =
                        get(index.url).use {
                            GZIPInputStream(it.body?.byteStream() ?: throw IOException("empty index")).readBytes()
                        }
                    ArcepIndex.parse(bytes)
                    s.setIndex(bytes, index.tag, tiles.url, time)
                    true
                }
            }
        } ?: false
    }

    /**
     * Downloads the tiles of [box] that have coverage and are not on the device yet, at most [maxTiles]; returns how
     * many were added, or `null` when the download failed (what came is kept).
     */
    @Synchronized
    fun fetch(
        box: LonLatBox,
        maxTiles: Int = MAX_TILES,
    ): Int? {
        if (isOffline()) return null
        val index = index() ?: return null
        val url = store().tilesUrl() ?: return null
        val s = store()
        val missing =
            tilesIn(index, box).filter { (x, y) ->
                index.range(x, y) != null && !s.hasTile(x, y)
            }.take(maxTiles)
        var added = 0
        return attempt {
            for ((x, y) in missing) {
                val range = checkNotNull(index.range(x, y))
                val request =
                    Request
                        .Builder()
                        .url(url)
                        .header("User-Agent", TileInterceptor.DEFAULT_USER_AGENT)
                        .header("Range", "bytes=${range.first}-${range.last}")
                        .build()
                val blob =
                    client.newCall(request).execute().use {
                        if (it.code != PARTIAL) throw IOException("HTTP ${it.code} for a range")
                        it.body?.bytes() ?: throw IOException("empty tile")
                    }
                if (blob.size.toLong() != range.last - range.first + 1) throw IOException("tile of ${blob.size} bytes")
                ArcepTile.decode(blob, index.layers.size)
                s.putTile(x, y, blob)
                added++
            }
            added
        }
    }

    /**
     * What « Télécharger » would add for [box] (spec § 4.6, aperçu 04-reseau-affiche-arcep): the tiles with coverage
     * not on the device yet, with their 10 layers, and their bytes; before the index, every tile of [box] at the
     * measured weight (§ 4.5: ≈ 40 Ko).
     */
    fun estimate(box: LonLatBox): Pair<Int, Long> {
        val index = index()
        if (index == null) {
            val (xs, ys) = CoverageScan.tilesOf(box)
            val n = xs.count() * ys.count()
            return n to n * TILE_BYTES
        }
        val s = store()
        val missing = tilesIn(index, box).mapNotNull { (x, y) -> index.range(x, y)?.takeIf { !s.hasTile(x, y) } }
        return missing.size to missing.sumOf { it.last - it.first + 1 }
    }

    /** Whether the tile ([x], [y]) at zoom 12 is on the device (« Ici : carte de l'ARCEP », spec § 4.1). */
    fun hasTile(
        x: Int,
        y: Int,
    ): Boolean = store().hasTile(x, y)

    /** The tile ([x], [y]) at zoom 12 when it is on the device. */
    fun tile(
        x: Int,
        y: Int,
    ): ArcepTile? {
        val index = index() ?: return null
        val blob = store().tile(x, y) ?: return null
        return try {
            ArcepTile.decode(blob, index.layers.size)
        } catch (e: ArcepFormatException) {
            Problems.expected("donnees.arcep.tuile", e)
            null
        }
    }

    private fun <T> attempt(block: () -> T): T? =
        try {
            block()
        } catch (e: IOException) {
            failedAt = now()
            Problems.expected("donnees.arcep.telechargement", e)
            null
        } catch (e: ArcepFormatException) {
            failedAt = now()
            Problems.expected("donnees.arcep.format", e)
            null
        } catch (e: SQLiteException) {
            // The base could not be written (full storage): what came is kept.
            failedAt = now()
            Problems.expected("donnees.arcep.ecriture", e)
            null
        }

    private fun get(url: String): Response {
        val request = Request.Builder().url(url).header("User-Agent", TileInterceptor.DEFAULT_USER_AGENT).build()
        val response = client.newCall(request).execute()
        if (!response.isSuccessful) {
            response.close()
            throw IOException("HTTP ${response.code}")
        }
        return response
    }

    companion object {
        /** A quarter and the weeks the ARCEP takes to publish it. */
        const val MAX_AGE_DAYS = 120L
        const val MAX_TILES = 64

        /** A tile and its 10 layers, measured on the classes of the computation (spec § 4.5). */
        const val TILE_BYTES = 40_000L
        private const val PARTIAL = 206
        private const val DAY_MILLIS = 24L * 3600 * 1000
        private const val RETRY_MILLIS = 3600L * 1000

        /** The tiles at the zoom of the index covering [box]. */
        fun tilesIn(
            index: ArcepIndex,
            box: LonLatBox,
        ): List<Pair<Int, Int>> {
            val nw = TileMath.tileAt(box.west, box.north, index.zoom)
            val se = TileMath.tileAt(box.east, box.south, index.zoom)
            return (nw.y..se.y).flatMap { y -> (nw.x..se.x).map { x -> x to y } }
        }
    }
}
