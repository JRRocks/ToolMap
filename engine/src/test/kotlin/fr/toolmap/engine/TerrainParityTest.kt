package fr.toolmap.engine

import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.MaskRaster
import fr.toolmap.core.elevation.TerrariumTile
import fr.toolmap.core.terrain.Horn
import fr.toolmap.core.terrain.TerrainLimits
import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.core.terrain.TerrainRaster
import org.junit.Assume.assumeTrue
import org.junit.Before
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Slope and aspect masks (P41.1.2): the native engine gives the opacities of the Kotlin code bit for bit, on real
 * elevation tiles (`fixtures/terrarium`) and on the edge cases (flat terrain, a slope on a bound, sectors at 22.5°,
 * missing and present neighbours).
 */
class TerrainParityTest {
    @Before
    fun load() {
        val state = NativeEngine.install()
        if (System.getProperty("toolmap.engine.required") == "true") {
            assertEquals(NativeEngine.State.ACTIVE, state, "the native engine is required here")
        }
        assumeTrue("no native engine on this machine (Rust not installed)", state == NativeEngine.State.ACTIVE)
    }

    private val masks =
        listOf(
            TerrainMask(null, null, minSlope = 30),
            TerrainMask(null, null, maxSlope = 25),
            TerrainMask(null, null, minSlope = 28, maxSlope = 45),
            TerrainMask(null, null, aspects = TerrainMask.N or TerrainMask.NE or TerrainMask.NW),
            TerrainMask(1800, null, minSlope = 30, aspects = TerrainMask.S or TerrainMask.SE or TerrainMask.E),
            TerrainMask(1200, 2600, 10..12, 35, null, 0x5A),
            TerrainMask(1500, null),
        )

    /** A real Terrarium tile of the fixtures, decoded to metres. */
    private fun realTile(name: String): FloatArray {
        val dir = File(checkNotNull(System.getProperty("fixtures.dir")) { "fixtures.dir not set" }, "terrarium")
        val image = ImageIO.read(File(dir, "$name.png"))
        val side = image.width
        val argb = image.getRGB(0, 0, side, side, null, 0, side)
        return FloatArray(argb.size) { i ->
            val p = argb[i]
            TerrariumTile.decodeElevation((p shr 16) and 0xFF, (p shr 8) and 0xFF, p and 0xFF).toFloat()
        }
    }

    private fun assertSame(
        padded: FloatArray,
        spans: FloatArray,
        window: DemWindow,
        size: Int,
        mask: TerrainMask,
        name: String,
    ) {
        val limits = TerrainLimits.of(mask)
        val expected = TerrainRaster.tileAlphasReference(padded, 256, spans, window, size, mask, limits)
        val actual =
            NativeBridge.terrainAlphas(
                padded,
                256,
                spans,
                window.depth,
                window.col,
                window.row,
                size,
                mask.min?.toFloat() ?: Float.NaN,
                mask.max?.toFloat() ?: Float.NaN,
                limits.toArray(),
                limits.aspects,
            )
        assertContentEquals(expected, actual, "$name, $mask")
    }

    @Test
    fun `real elevation tiles give the opacities of the Kotlin code`() {
        val tiles =
            listOf(Triple("13-4252-2915", 13, 2915), Triple("12-2126-1456", 12, 1456), Triple("10-532-362", 10, 362))
        for ((name, z, y) in tiles) {
            val padded = Horn.pad(realTile(name), 256, List(8) { null })
            val spans = Horn.rowSpans(z, y, 256)
            val x = name.split('-')[1].toInt()
            val windows =
                listOf(
                    DemWindow.of(z, x, y) to 256,
                    DemWindow.of(z + 2, x * 4 + 1, y * 4 + 3) to 256,
                    DemWindow.of(z + 1, x * 2 + 1, y * 2) to 512,
                    DemWindow.of(z + 3, x * 8 + 7, y * 8) to 256,
                )
            for ((window, size) in windows) {
                for (mask in masks) assertSame(padded, spans, window, size, mask, "$name $window")
            }
        }
    }

    @Test
    fun `without slope or aspect the terrain mask is the elevation mask`() {
        val dem = realTile("13-4252-2915")
        val padded = Horn.pad(dem, 256, List(8) { null })
        val spans = Horn.rowSpans(13, 2915, 256)
        val window = DemWindow.of(15, 17009, 11661)
        val mask = TerrainMask(1800, 2400)
        val terrain =
            NativeBridge.terrainAlphas(
                padded,
                256,
                spans,
                window.depth,
                window.col,
                window.row,
                256,
                1800f,
                2400f,
                TerrainLimits.of(mask).toArray(),
                0,
            )
        assertContentEquals(MaskRaster.alphas(MaskRaster.elevations(dem, 256, window, 256), 256, mask), terrain)
    }

    /** A plane falling at [degrees] towards [bearing] (degrees from north, clockwise), over a whole padded tile. */
    private fun plane(
        degrees: Double,
        bearing: Double,
        metres: Double,
    ): FloatArray {
        val m = tan(Math.toRadians(degrees))
        val b = Math.toRadians(bearing)
        // Going down towards the bearing: the elevation grows the other way.
        return FloatArray(258 * 258) { k ->
            val x = (k % 258 - 129) * metres
            val y = (k / 258 - 129) * metres
            (2000.0 - m * (sin(b) * x - cos(b) * y)).toFloat()
        }
    }

    @Test
    fun `edge cases give the opacities of the Kotlin code`() {
        val metres = 13.3
        val spans = FloatArray(256) { (8 * metres).toFloat() }
        val window = DemWindow.of(13, 0, 0)
        val cases =
            buildList {
                add("flat" to FloatArray(258 * 258) { 1500f })
                for (degrees in listOf(4.9, 5.0, 5.1, 29.5, 30.0, 30.5, 45.0, 60.0, 75.0)) {
                    add("slope $degrees" to plane(degrees, 10.0, metres))
                }
                for (bearing in listOf(22.5, 67.5, 112.5, 157.5, 202.5, 247.5, 292.5, 337.5)) {
                    add("sector edge $bearing" to plane(35.0, bearing, metres))
                }
            }
        for ((name, padded) in cases) {
            for (mask in masks) assertSame(padded, spans, window, 256, mask, name)
        }
    }

    @Test
    fun `neighbour tiles give the border of the gradient`() {
        val dem = realTile("13-4252-2915")
        val west = realTile("12-2126-1456")
        val withNeighbours = Horn.pad(dem, 256, listOf(null, null, null, west, dem, null, west, null))
        val spans = Horn.rowSpans(13, 2915, 256)
        for (mask in masks) assertSame(withNeighbours, spans, DemWindow.of(13, 4252, 2915), 256, mask, "neighbours")
    }

    @Test
    fun `arguments the engine does not work on are declined`() {
        val padded = FloatArray(258 * 258)
        val spans = FloatArray(256) { 100f }
        val limits = TerrainLimits.NONE.toArray()
        assertNull(NativeBridge.terrainAlphas(padded, 256, FloatArray(10), 0, 0, 0, 256, 0f, 0f, limits, 0))
        assertNull(NativeBridge.terrainAlphas(FloatArray(10), 256, spans, 0, 0, 0, 256, 0f, 0f, limits, 0))
        assertNull(NativeBridge.terrainAlphas(padded, 256, spans, 0, 0, 0, 256, 0f, 0f, FloatArray(2), 0))
        assertNull(NativeBridge.terrainAlphas(padded, 256, spans, 0, 0, 0, 256, 0f, 0f, limits, 0x100))
        assertNull(NativeBridge.terrainAlphas(padded, 256, spans, -1, 0, 0, 256, 0f, 0f, limits, 0))
    }
}
