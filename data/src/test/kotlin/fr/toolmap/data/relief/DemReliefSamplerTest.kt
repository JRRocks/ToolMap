package fr.toolmap.data.relief

import android.app.Application
import android.graphics.Bitmap
import fr.toolmap.core.relief.Horizon
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.data.tiles.BitmapElevationMasker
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
}
