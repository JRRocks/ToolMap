package fr.toolmap.data.datasets

import fr.toolmap.core.datalayer.DataLayers
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.layers.BlendMode
import fr.toolmap.core.layers.BlendRecipe
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.StyleSources
import fr.toolmap.core.source.LevelDef
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.source.ZoomSet
import fr.toolmap.data.tiles.InMemoryTileStore
import fr.toolmap.data.tiles.OfflineMode
import fr.toolmap.data.tiles.StaticSourceLookup
import fr.toolmap.data.tiles.StoredTile
import fr.toolmap.data.tiles.TileBlender
import fr.toolmap.data.tiles.TileHost
import fr.toolmap.data.tiles.TileInterceptor
import fr.toolmap.data.tiles.TileKey
import fr.toolmap.data.tiles.TileStats
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Tiles of the data layers (P41.12, ADR-171): drawn from the data on the device, never stored, 404 without data. */
class DataTileInterceptorTest {
    private val store = InMemoryTileStore()
    private val stats = TileStats()
    private val offline = OfflineMode(initial = false)
    private val asked = mutableListOf<Pair<DataSet, DataParams>>()
    private var drawn: ByteArray? = "network".encodeToByteArray()
    private val blends = mutableListOf<List<Pair<String, String?>>>()

    private val osm =
        TileSource(id = "osm", name = "osm", levels = listOf(LevelDef(ZoomSet.range(0, 18), listOf("http://x/{\$z}"))))

    private fun client(tiles: DataTileRenderer?) =
        OkHttpClient
            .Builder()
            .addInterceptor(
                if (tiles == null) {
                    TileInterceptor(StaticSourceLookup(DataLayers.sources + osm), store, stats, offline)
                } else {
                    TileInterceptor(
                        StaticSourceLookup(DataLayers.sources + osm),
                        store,
                        stats,
                        offline,
                        blender =
                            TileBlender { layers ->
                                blends += layers.map { (part, bytes) -> part.sourceId to bytes?.decodeToString() }
                                "blended".encodeToByteArray()
                            },
                        dataTiles = tiles,
                    )
                },
            ).build()

    private val renderer =
        DataTileRenderer { set, _, _, _, params ->
            asked += set to params
            drawn
        }

    private fun get(
        client: OkHttpClient,
        path: String,
    ) = client.newCall(Request.Builder().url("https://${TileHost.HOST}/$path").build()).execute()

    @Test
    fun `a data tile is drawn with the settings of its url and never stored`() {
        val style = StyleSources.id(DataSet.NETWORK.sourceId, null, "mode=calc&op=sfr")
        val query = StyleSources.queryOf(style)
        get(client(renderer), "${DataSet.NETWORK.sourceId}/12/2100/1470?$query").use {
            assertEquals(200, it.code)
            assertContentEquals("network".encodeToByteArray(), it.body!!.bytes())
        }
        assertEquals(listOf(DataSet.NETWORK to DataParams.of("mode" to "calc", "op" to "sfr")), asked)
        assertNull(store.get(TileKey(DataSet.NETWORK.sourceId, 12, 2100, 1470)))
    }

    @Test
    fun `nothing to draw is no tile, also without a renderer and offline`() {
        drawn = null
        get(client(renderer), "${DataSet.QUIET_ZONES.sourceId}/12/2100/1470").use { assertEquals(404, it.code) }
        offline.set(true)
        get(client(null), "${DataSet.NETWORK.sourceId}/12/2100/1470").use { assertEquals(404, it.code) }
        assertEquals(DataParams.EMPTY, asked.single().second)
    }

    @Test
    fun `a data tile outside its zooms is no tile`() {
        get(client(renderer), "${DataSet.NETWORK.sourceId}/20/1/1").use { assertEquals(404, it.code) }
        assertEquals(emptyList(), asked)
    }

    @Test
    fun `a blended data layer is drawn with its settings over the map under it`() {
        store.put(TileKey("osm", 12, 2100, 1470), StoredTile("osm".encodeToByteArray(), "image/png"))
        val recipe =
            BlendRecipe(
                listOf(
                    LayerConfig("", "osm"),
                    LayerConfig("", DataSet.NETWORK.sourceId, blend = BlendMode.MULTIPLY, dataParams = "use=data"),
                ),
            )
        get(client(renderer), "${DataSet.NETWORK.sourceId}/12/2100/1470?${recipe.query()}").use {
            assertEquals(200, it.code)
        }
        assertEquals(listOf("osm" to "osm", DataSet.NETWORK.sourceId to "network"), blends.single())
        assertEquals(DataParams.of("use" to "data"), asked.single().second)
    }
}
