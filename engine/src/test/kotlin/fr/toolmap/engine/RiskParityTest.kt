package fr.toolmap.engine

import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.TerrariumTile
import fr.toolmap.core.terrain.Horn
import fr.toolmap.core.terrain.RiskRaster
import fr.toolmap.core.terrain.RiskStyle
import fr.toolmap.core.terrain.RiskTable
import fr.toolmap.core.terrain.TerrainLimits
import fr.toolmap.core.terrain.TerrainMask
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
import kotlin.test.assertTrue

/**
 * The avalanche risk layer (P41.1.7.2): the native engine gives the colours of the Kotlin code bit for bit, on real
 * elevation tiles (`fixtures/terrarium`) cut into massifs, and on the edge cases (a slope on the minimum, sectors at
 * 22.5°, the altitude of the bulletin, a massif without a bulletin).
 */
class RiskParityTest {
    @Before
    fun load() {
        val state = NativeEngine.install()
        if (System.getProperty("toolmap.engine.required") == "true") {
            assertEquals(NativeEngine.State.ACTIVE, state, "the native engine is required here")
        }
        assumeTrue("no native engine on this machine (Rust not installed)", state == NativeEngine.State.ACTIVE)
    }

    /** Three massifs: altitude split 3 / 2 marked NW to E; aspect split N 4 / S 2; no valid bulletin. */
    private val table: RiskTable =
        run {
            val levels = ByteArray(4 * RiskTable.PER_ZONE)
            for (s in 0 until 8) {
                levels[RiskTable.PER_ZONE + s] = 3
                levels[RiskTable.PER_ZONE + RiskTable.BELOW + s] = 2
                val north = s == 0 || s == 1 || s == 7
                val south = s in 3..5
                val l =
                    if (north) {
                        4
                    } else if (south) {
                        2
                    } else {
                        4
                    }
                levels[2 * RiskTable.PER_ZONE + s] = l.toByte()
                levels[2 * RiskTable.PER_ZONE + RiskTable.BELOW + s] = l.toByte()
            }
            RiskTable(
                floatArrayOf(Float.NaN, 2200f, Float.NaN, Float.NaN),
                levels,
                intArrayOf(
                    0,
                    TerrainMask.NW or TerrainMask.N or TerrainMask.NE or TerrainMask.E,
                    TerrainMask.ALL_ASPECTS,
                    0,
                ),
            )
        }

    /** Zones in bands and a diagonal, every zone and the outside on each tile. */
    private fun zones(size: Int): ByteArray =
        ByteArray(size * size) { p -> ((p % size + p / size * 3) / (size / 2) % 4).toByte() }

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
        minSlope: Int,
        name: String,
    ): IntArray {
        val minTan = TerrainLimits.tangent(minSlope)
        val minWidth = TerrainLimits.rampWidth(minSlope)
        val zones = zones(size)
        val style = RiskStyle.B
        val expected =
            RiskRaster.tilePixelsReference(
                padded,
                256,
                spans,
                window,
                size,
                zones,
                table,
                style,
                minTan,
                minWidth,
            )
        val actual =
            NativeBridge.riskPixels(
                padded,
                256,
                spans,
                window.depth,
                window.col,
                window.row,
                size,
                zones,
                table.altitudes,
                table.levels,
                table.exposed,
                style.colors,
                style.alphas,
                floatArrayOf(minTan, minWidth, TerrainLimits.SECTOR_TAN, TerrainLimits.FLAT_TAN2),
            )
        assertContentEquals(expected, actual, "$name, min $minSlope")
        return expected
    }

    @Test
    fun `real elevation tiles give the colours of the Kotlin code`() {
        var coloured = 0
        val tiles = listOf(Triple("13-4252-2915", 13, 2915), Triple("12-2126-1456", 12, 1456))
        for ((name, z, y) in tiles) {
            val padded = Horn.pad(realTile(name), 256, List(8) { null })
            val spans = Horn.rowSpans(z, y, 256)
            val x = name.split('-')[1].toInt()
            val windows =
                listOf(
                    DemWindow.of(z, x, y) to 256,
                    DemWindow.of(z + 2, x * 4 + 1, y * 4 + 3) to 256,
                    DemWindow.of(z + 1, x * 2 + 1, y * 2) to 512,
                )
            for ((window, size) in windows) {
                for (min in listOf(25, 30, 35)) {
                    coloured += assertSame(padded, spans, window, size, min, "$name $window").count { it != 0 }
                }
            }
        }
        assertTrue(coloured > 10_000, "$coloured coloured pixels")
    }

    /** A plane falling at [degrees] towards [bearing] (degrees from north, clockwise), around [base] m. */
    private fun plane(
        degrees: Double,
        bearing: Double,
        metres: Double,
        base: Double = 2000.0,
    ): FloatArray {
        val m = tan(Math.toRadians(degrees))
        val b = Math.toRadians(bearing)
        return FloatArray(258 * 258) { k ->
            val x = (k % 258 - 129) * metres
            val y = (k / 258 - 129) * metres
            (base - m * (sin(b) * x - cos(b) * y)).toFloat()
        }
    }

    @Test
    fun `edge cases give the colours of the Kotlin code`() {
        val metres = 13.3
        val spans = FloatArray(256) { (8 * metres).toFloat() }
        val window = DemWindow.of(13, 0, 0)
        val cases =
            buildList {
                add("flat" to FloatArray(258 * 258) { 2200f })
                for (degrees in listOf(24.5, 25.0, 29.5, 30.0, 30.5, 35.0, 45.0, 60.0)) {
                    add("slope $degrees" to plane(degrees, 10.0, metres))
                }
                for (bearing in listOf(22.5, 67.5, 112.5, 157.5, 202.5, 247.5, 292.5, 337.5)) {
                    add("sector edge $bearing" to plane(35.0, bearing, metres))
                }
                add("across the altitude" to plane(40.0, 0.0, metres, 2200.0))
            }
        for ((name, padded) in cases) {
            for (min in listOf(25, 30, 35)) assertSame(padded, spans, window, 256, min, name)
        }
    }

    @Test
    fun `arguments the engine does not work on are declined`() {
        val padded = FloatArray(258 * 258)
        val spans = FloatArray(256) { 100f }
        val zones = ByteArray(256 * 256)
        val slope = floatArrayOf(0.5f, 0.02f, TerrainLimits.SECTOR_TAN, TerrainLimits.FLAT_TAN2)
        val style = RiskStyle.B

        fun call(
            zones: ByteArray = ByteArray(256 * 256),
            altitudes: FloatArray = table.altitudes,
            levels: ByteArray = table.levels,
            exposed: IntArray = table.exposed,
            colors: IntArray = style.colors,
            limits: FloatArray = slope,
        ) = NativeBridge.riskPixels(
            padded,
            256,
            spans,
            0,
            0,
            0,
            256,
            zones,
            altitudes,
            levels,
            exposed,
            colors,
            style.alphas,
            limits,
        )
        assertTrue(call() != null)
        assertNull(call(zones = ByteArray(10)))
        assertNull(call(zones = zones.copyOf().also { it[5] = 4 }))
        assertNull(call(levels = table.levels.copyOf().also { it[17] = 6 }))
        assertNull(call(exposed = IntArray(3)))
        assertNull(call(exposed = table.exposed.copyOf().also { it[1] = 0x100 }))
        assertNull(call(colors = IntArray(5)))
        assertNull(call(limits = FloatArray(3)))
    }
}
