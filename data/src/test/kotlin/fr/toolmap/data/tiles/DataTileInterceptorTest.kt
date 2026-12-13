package fr.toolmap.data.tiles

import fr.toolmap.core.data.DataRef
import fr.toolmap.core.layers.BlendMode
import fr.toolmap.core.layers.BlendRecipe
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.StyleSources
import fr.toolmap.core.source.LevelDef
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.source.ZoomSet
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Tiles of the data layers (P41.12, ADR-171): drawn from the data on the phone, never stored, 404 without data. */
class DataTileInterceptorTest {
    private val store = InMemoryTileStore()
    private val stats = TileStats()
    private val offline = OfflineMode(initial = false)

    /** Every call to the renderer: data set, tile and settings. */
    private val calls = mutableListOf<String>()
    private var drawn: ByteArray? = "zones".encodeToByteArray()
    private var failure: IOException? = null
    private val renderer =
        DataTileRenderer { set, z, x, y, params ->
            calls += "$set $z/$x/$y $params"
            failure?.let { throw it }
            drawn
        }

    private val quietude =
        TileSource(
            id = "quietude",
            name = "Zones de quiétude",
            isLayer = true,
            levels = listOf(LevelDef(ZoomSet.range(0, 19), listOf(DataRef.server("quietude")))),
        )
    private val osm =
        TileSource(id = "osm", name = "OSM", levels = listOf(LevelDef(ZoomSet.range(0, 18), listOf("http://x/{\$z}"))))

    private val blends = mutableListOf<List<Pair<String, String?>>>()
    private val client =
        OkHttpClient
            .Builder()
            .addInterceptor(
                TileInterceptor(
                    StaticSourceLookup(listOf(osm, quietude)),
                    store,
                    stats,
                    offline,
                    blender =
                        TileBlender { layers ->
                            blends += layers.map { (part, bytes) -> part.sourceId to bytes?.decodeToString() }
                            "blended".encodeToByteArray()
                        },
                    dataTiles = renderer,
                ),
            ).build()

    private fun get(
        styleId: String,
        z: Int = 12,
    ): Response {
        val query = StyleSources.queryOf(styleId)?.let { "?$it" } ?: ""
        val url = "https://${TileHost.HOST}/${StyleSources.sourceOf(styleId)}/$z/2100/1470$query"
        return client.newCall(Request.Builder().url(url).build()).execute()
    }

    @Test
    fun `a data tile is drawn with the settings of the layer and never stored`() {
        get(StyleSources.id("quietude", null, "month=12&pr=all")).use { response ->
            assertEquals(200, response.code)
            assertEquals("image/png", response.header("Content-Type"))
            assertContentEquals("zones".encodeToByteArray(), response.body!!.bytes())
        }
        assertEquals(listOf("quietude 12/2100/1470 month=12&pr=all"), calls)
        assertNull(store.get(TileKey("quietude", 12, 2100, 1470)))
        assertEquals(1, stats.snapshot().count(TileOutcome.COMPOSED))
    }

    @Test
    fun `no data is no tile, offline too`() {
        drawn = null
        offline.set(true)
        get("quietude").use { assertEquals(404, it.code) }
        assertEquals(listOf("quietude 12/2100/1470 null"), calls)
    }

    @Test
    fun `unreadable data is no tile`() {
        failure = IOException("damaged base")
        get("quietude").use { assertEquals(404, it.code) }
    }

    @Test
    fun `a zoom outside the layer is not drawn`() {
        get("quietude", z = 20).use { assertEquals(404, it.code) }
        assertEquals(emptyList(), calls)
    }

    @Test
    fun `a blended data layer is drawn with its own settings over the map under it`() {
        store.put(TileKey("osm", 12, 2100, 1470), StoredTile("osm".encodeToByteArray(), "image/png"))
        val layers =
            listOf(
                LayerConfig("", "osm"),
                LayerConfig("", "quietude", blend = BlendMode.MULTIPLY, dataParams = "month=6"),
            )
        val recipe = BlendRecipe(layers)
        get(StyleSources.id("quietude", recipe)).use { assertEquals(200, it.code) }
        assertEquals(listOf("osm" to "osm", "quietude" to "zones"), blends.single())
        assertEquals(listOf("quietude 12/2100/1470 month=6"), calls)
    }
}
