package fr.toolmap.map

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.core.graphics.createBitmap
import fr.toolmap.core.terrain.RiskStyle
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The squares of the massifs' numbers (P41.1.7.4.2, aperçu `10-massifs`). With `-Ptoolmap.renders=<folder>`, the five
 * of them are also written side by side on a light map colour, at 2.625 px per dp, for the comparison with the aperçu.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class RiskLabelLayersTest {
    private val density = 2.625f

    private fun close(
        pixel: Int,
        rgb: Int,
        tolerance: Int = 6,
    ): Boolean =
        abs(Color.red(pixel) - (rgb shr 16 and 0xFF)) <= tolerance &&
            abs(Color.green(pixel) - (rgb shr 8 and 0xFF)) <= tolerance &&
            abs(Color.blue(pixel) - (rgb and 0xFF)) <= tolerance

    private fun count(
        bitmap: Bitmap,
        test: (Int) -> Boolean,
    ): Int {
        var n = 0
        for (y in 0 until bitmap.height) for (x in 0 until bitmap.width) if (test(bitmap.getPixel(x, y))) n++
        return n
    }

    @Test
    fun `a square of 24 dp in the colour of its level, its digit dark or white`() {
        for (level in 1..5) {
            val badge = RiskLabelLayers.badge(level, density)
            // 24 dp and room for the shadow (2 + 1 dp on each side).
            assertEquals(Math.round(30 * density), badge.width)
            val colour = RiskStyle.B.colors[level]
            // Near a corner of the square, inside its edge: the colour of the level, opaque.
            val m = Math.round(3 * density + 4 * density)
            val corner = badge.getPixel(m, m)
            assertEquals(255, Color.alpha(corner))
            assertTrue(close(corner, colour), "level $level: ${Integer.toHexString(corner)}")
            val white = count(badge) { Color.alpha(it) == 255 && close(it, 0xFFFFFF, 20) }
            val ink = count(badge) { Color.alpha(it) == 255 && close(it, 0x122027, 20) }
            if (level >= 4) {
                assertTrue(white > 40 && ink < 10, "level $level: white digit ($white, $ink)")
            } else {
                assertTrue(ink > 40 && white < 10, "level $level: dark digit ($ink, $white)")
            }
            // Transparent outside the square and its shadow.
            assertEquals(0, Color.alpha(badge.getPixel(0, 0)))
        }
    }

    @Test
    fun render() {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        val badges = (1..5).map { RiskLabelLayers.badge(it, density) }
        val gap = Math.round(8 * density)
        val sheet = createBitmap(badges.sumOf { it.width } + gap * 6, badges[0].height + 2 * gap)
        val canvas = Canvas(sheet)
        canvas.drawColor(0xFFFBE9D2.toInt())
        var x = gap.toFloat()
        for (b in badges) {
            canvas.drawBitmap(b, x, gap.toFloat(), null)
            x += b.width + gap
        }
        File(folder).mkdirs()
        FileOutputStream(File(folder, "40-cases-chiffres.png")).use {
            sheet.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
