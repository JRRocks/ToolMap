package fr.toolmap.data.relief

import fr.toolmap.core.problem.Problems
import fr.toolmap.core.relief.MissingElevationException
import fr.toolmap.core.relief.ReliefSampler
import fr.toolmap.data.elevation.SourceElevationTiles
import fr.toolmap.data.tiles.BulkFetch
import fr.toolmap.data.tiles.ElevationMasker
import fr.toolmap.data.tiles.TileHost
import fr.toolmap.data.tiles.TileKey
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

/**
 * The relief of the sun and view computations (P41.4.2, `docs/specs/relief-soleil-vue.md` § 4.1): Terrarium tiles
 * decoded once and kept in the [masker]'s memory, the same cache as the maps drawn by elevation (P20), so a tile the
 * map has already decoded costs nothing. [fetch] gives a tile's PNG bytes, `null` when it is not available.
 *
 * A computation for a request that [isCancelled] (MapLibre no longer shows its tile) stops with the `IOException` of
 * the cancelled load: it is neither counted as missing elevations nor kept (code-p41-relief, essai du 2026-12-13).
 */
class DemReliefSampler(
    private val masker: ElevationMasker,
    private val isCancelled: () -> Boolean = { false },
    private val fetch: (z: Int, x: Int, y: Int) -> ByteArray?,
) : ReliefSampler {
    override fun tile(
        z: Int,
        x: Int,
        y: Int,
    ): FloatArray? {
        val grid =
            try {
                masker.dem("$z/$x/$y", isCancelled) { fetch(z, x, y) }
            } catch (e: IOException) {
                if (isCancelled()) throw e
                Problems.expected("relief.dem.load", e, "z" to z, "x" to x, "y" to y)
                null
            }
        if (grid == null || grid.size != ReliefSampler.TILE_SIZE) {
            // Nothing is invented: the computation goes on without this tile and says so (spec § 9).
            Problems.expected("relief.dem.missing", MissingElevationException("elevation tile not available"), "z" to z)
            return null
        }
        return grid.elevations
    }

    companion object {
        /**
         * The tile bytes for a computation whose elevations are not kept (« Calculer ici » of the mobile network,
         * spec § 3.5: « effacées après le calcul »): a tile already [stored] (a saved zone) is read there, any other is
         * fetched as a zone download does ([BulkFetch]), without being written to the store.
         */
        fun transientFetcher(
            client: OkHttpClient,
            stored: (TileKey) -> ByteArray?,
            sourceId: String = SourceElevationTiles.TERRARIUM_SOURCE_ID,
        ): (Int, Int, Int) -> ByteArray? {
            val fetch = fetcher(client, sourceId) { BulkFetch { _, _ -> } }
            return { z, x, y -> stored(TileKey(sourceId, z, x, y)) ?: fetch(z, x, y) }
        }

        /**
         * The tile bytes through the app's tile client: the source `terrarium` goes through the interceptor (stored
         * tiles first, offline mode, User-Agent), as [SourceElevationTiles] does, but blocking (background threads).
         * A [bulk] tag sends the tile to its sink instead of the store.
         */
        fun fetcher(
            client: OkHttpClient,
            sourceId: String = SourceElevationTiles.TERRARIUM_SOURCE_ID,
            bulk: (() -> BulkFetch)? = null,
        ): (Int, Int, Int) -> ByteArray? =
            { z, x, y ->
                val url =
                    HttpUrl
                        .Builder()
                        .scheme("https")
                        .host(TileHost.HOST)
                        .addPathSegment(sourceId)
                        .addPathSegment(z.toString())
                        .addPathSegment(x.toString())
                        .addPathSegment(y.toString())
                        .build()
                try {
                    client.newCall(
                        Request
                            .Builder()
                            .url(url)
                            .get()
                            .apply { bulk?.let { tag(BulkFetch::class.java, it()) } }
                            .build(),
                    ).execute().use { response ->
                        if (response.isSuccessful) response.body?.bytes() else null
                    }
                } catch (e: IOException) {
                    Problems.expected("relief.dem.fetch", e, "z" to z, "x" to x, "y" to y)
                    null
                }
            }
    }
}
