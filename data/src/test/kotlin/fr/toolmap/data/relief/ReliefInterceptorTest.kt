package fr.toolmap.data.relief

import android.app.Application
import fr.toolmap.core.source.LevelDef
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.source.ZoomSet
import fr.toolmap.data.tiles.InMemoryTileStore
import fr.toolmap.data.tiles.OfflineMode
import fr.toolmap.data.tiles.StaticSourceLookup
import fr.toolmap.data.tiles.TileHost
import fr.toolmap.data.tiles.TileInterceptor
import fr.toolmap.data.tiles.TileStats
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals

/** P41.4.4: offline, a sun tile asks nothing of the network and is not drawn without stored elevations. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class ReliefInterceptorTest {
    private val server = MockWebServer()

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.shutdown()

    @Test
    fun offlineWithoutStoredElevationsNothingIsAskedNorDrawn() {
        server.enqueue(MockResponse().setResponseCode(500))
        val terrarium =
            TileSource(
                id = TileInterceptor.DEM_SOURCE_ID,
                name = "terrarium",
                levels =
                    listOf(
                        LevelDef(
                            ZoomSet.range(0, 15),
                            listOf("http://${server.hostName}:${server.port}/{\$z}/{\$x}/{\$y}.png"),
                        ),
                    ),
            )
        val client =
            OkHttpClient
                .Builder()
                .addInterceptor(
                    TileInterceptor(
                        StaticSourceLookup(listOf(terrarium)),
                        InMemoryTileStore(),
                        TileStats(),
                        OfflineMode(true),
                    ),
                ).build()
        val url = "https://${TileHost.HOST}/${ReliefTiles.SHADOW_SOURCE_ID}/13/4252/2930?sun=1526,167"
        client.newCall(Request.Builder().url(url).build()).execute().use { assertEquals(404, it.code) }
        val bad = "https://${TileHost.HOST}/${ReliefTiles.SHADOW_SOURCE_ID}/13/4252/2930?sun=x"
        client.newCall(Request.Builder().url(bad).build()).execute().use { assertEquals(400, it.code) }
        assertEquals(0, server.requestCount)
    }
}
