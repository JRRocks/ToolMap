package fr.toolmap.data.relief

import android.app.Application
import android.graphics.Bitmap
import fr.toolmap.core.relief.Horizon
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.data.tiles.BitmapElevationMasker
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** P41.4.2: the relief reads Terrarium tiles through the masker's cache, each one once. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class DemReliefSamplerTest {
    /** A Terrarium PNG of a flat 1500 m relief: 1500 + 32768 = 34268 = 133 * 256 + 220. */
    private val flat: ByteArray =
        ByteArrayOutputStream()
            .also {
                Bitmap
                    .createBitmap(256, 256, Bitmap.Config.ARGB_8888)
                    .apply { eraseColor(android.graphics.Color.rgb(133, 220, 0)) }
                    .compress(Bitmap.CompressFormat.PNG, 100, it)
            }.toByteArray()

    @Test
    fun tilesAreDecodedOnceAndSharedWithTheMasker() {
        val masker = BitmapElevationMasker()
        val fetched = HashMap<String, Int>()
        val sampler =
            DemReliefSampler(masker) { z, x, y ->
                fetched.merge("$z/$x/$y", 1, Int::plus)
                flat
            }
        val first = Horizon.of(ReliefGrid(sampler), 45.92, 6.87, maxDistanceM = 10_000.0)
        Horizon.of(ReliefGrid(sampler), 45.92, 6.87, maxDistanceM = 10_000.0, eyeM = 5.0)
        assertEquals(1500.0, first.groundM, 1e-3)
        assertTrue(first.allComplete)
        assertTrue(fetched.values.all { it == 1 }, "$fetched")
        // The masker's own requests find the same tile in memory.
        assertNotNull(masker.dem(fetched.keys.first()) { error("loaded twice") })
    }

    @Test
    fun aMissingTileIsNull() {
        val sampler = DemReliefSampler(BitmapElevationMasker()) { _, _, _ -> null }
        assertNull(sampler.tile(13, 4252, 2930))
    }

    @Test
    fun aCancelledRequestStopsInsteadOfCountingTheTileMissing() {
        // Essai du 2026-12-13: MapLibre cancelled tiles, and their elevations were reported missing for good.
        val masker = BitmapElevationMasker()
        var cancelled = false
        val sampler =
            DemReliefSampler(masker, isCancelled = { cancelled }) { _, _, _ ->
                cancelled = true
                throw java.io.IOException("Canceled")
            }
        assertFailsWith<java.io.IOException> { sampler.tile(13, 4252, 2930) }
        // The same tile, asked again by a request still shown, is loaded: nothing of the cancelled one was kept.
        val again = DemReliefSampler(masker) { _, _, _ -> flat }
        assertNotNull(again.tile(13, 4252, 2930))
    }

    @Test
    fun aComputationOnDemandKeepsNoElevation() {
        // « Calculer ici » (P41.12.6): a stored tile is read in the store, any other is asked as a zone download does,
        // so that the interceptor hands it to a sink instead of writing it (« effacées après le calcul »).
        val tags = ArrayList<Any?>()
        val client =
            okhttp3.OkHttpClient
                .Builder()
                .addInterceptor { chain ->
                    tags += chain.request().tag(fr.toolmap.data.tiles.BulkFetch::class.java)
                    okhttp3.Response
                        .Builder()
                        .request(chain.request())
                        .protocol(okhttp3.Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(flat.toResponseBody())
                        .build()
                }.build()
        val stored = fr.toolmap.data.tiles.TileKey("terrarium", 11, 1063, 730)
        val fetch = DemReliefSampler.transientFetcher(client, stored = { if (it == stored) flat else null })
        assertNotNull(fetch(11, 1063, 730))
        assertTrue(tags.isEmpty(), "a stored tile is not asked")
        assertNotNull(fetch(11, 1064, 730))
        assertEquals(1, tags.size)
        assertNotNull(tags.single())
    }
}
