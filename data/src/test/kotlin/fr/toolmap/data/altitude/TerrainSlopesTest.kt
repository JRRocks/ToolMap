package fr.toolmap.data.altitude

import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.core.terrain.TerrainPoint
import fr.toolmap.core.tiles.TileMath
import fr.toolmap.data.elevation.ElevationTiles
import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TerrainSlopesTest {
    /** A 256 px Terrarium tile whose elevation is `1000 + 2 * y` metres: it rises to the south. */
    private fun southRamp(): ByteArray {
        val image = BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB)
        for (y in 0 until 256) {
            for (x in 0 until 256) {
                val v = Math.round((1000.0 + 2 * y + 32768.0) * 256).toInt()
                image.setRGB(x, y, ((v shr 16) and 0xFF shl 16) or ((v shr 8) and 0xFF shl 8) or (v and 0xFF))
            }
        }
        return ByteArrayOutputStream().also { ImageIO.write(image, "png", it) }.toByteArray()
    }

    private class Tiles(
        private val png: ByteArray?,
    ) : ElevationTiles {
        val requested = ArrayList<Triple<Int, Int, Int>>()

        override suspend fun tile(
            z: Int,
            x: Int,
            y: Int,
        ): ByteArray? {
            requested += Triple(z, x, y)
            return png
        }
    }

    @Test
    fun `the slope at the centre of a tile is the Horn gradient of its pixels`() =
        runBlocking {
            val tiles = Tiles(southRamp())
            val tile = TileMath.tileAt(6.0, 45.0, 13)
            val n = (1 shl 13).toDouble()
            val lon = (tile.x + 0.5) / n * 360 - 180
            val lat = Math.toDegrees(atan(sinh(PI * (1 - 2 * (tile.y + 0.5) / n))))

            val point = TerrainSlopes(tiles, zoom = 13).at(lat, lon)

            // 2 m a pixel of 156 543 × cos φ / 2^13 m: about 8.4°, rising to the south, so facing north.
            val pixel = 156543.03392804097 * cos(Math.toRadians(lat)) / n
            val degrees = Math.toDegrees(atan(2 / pixel)).roundToInt()
            assertEquals(TerrainPoint(degrees, TerrainMask.N), point)
            assertEquals(listOf(Triple(13, tile.x, tile.y)), tiles.requested.distinct())
        }

    @Test
    fun `no tile or an unreadable one gives nothing`() =
        runBlocking {
            assertNull(TerrainSlopes(Tiles(null)).at(45.0, 6.0))
            assertNull(TerrainSlopes(Tiles(byteArrayOf(1, 2, 3))).at(45.0, 6.0))
        }
}
