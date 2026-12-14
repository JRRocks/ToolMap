package fr.toolmap.data.datasets

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import fr.toolmap.core.datalayer.DataCell
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.datalayer.QuietParams
import fr.toolmap.core.quiet.BiodivSportsParser
import fr.toolmap.core.quiet.ParsedZone
import fr.toolmap.core.quiet.QuietPractice
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.tan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The tiles of the quiet zones (P41.13.2, spec § 5.2, aperçu 07-quietude-carte-A). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class QuietTileRendererTest {
    private val dir: File = kotlin.io.path.createTempDirectory("toolmap-quiet-tiles").toFile()
    private val store = QuietZoneStore(File(dir, QuietZoneStore.FILE))

    // A square of 0.02° around 6.87, 45.93; zone 1 in force from December to June, zone 2 a reserve.
    private fun feature(
        id: Long,
        species: String,
        period: String,
        practices: String = "[1]",
    ) = """{"type":"Feature","id":$id,"geometry":{"type":"Polygon","coordinates":[[[6.86,45.92],[6.88,45.92],""" +
        """[6.88,45.94],[6.86,45.94],[6.86,45.92]]]},"properties":{"name":"Zone $id","period":$period,""" +
        """"practices":$practices,"species_id":$species}}"""

    private val winter = "[true,true,true,true,true,true,false,false,false,false,false,true]"

    private fun zones(vararg features: String): QuietZones {
        val json = """{"type":"FeatureCollection","next":null,"features":[${features.joinToString(",")}]}"""
        val parsed = BiodivSportsParser.parseZones(json).zones
        val source =
            object : QuietZoneSource {
                override fun zonesOf(cell: DataCell): List<ParsedZone> = parsed

                override fun practices(): List<QuietPractice> = emptyList()
            }
        return QuietZones({ store }, source, { false }).also { it.refresh(LonLatBox(6.86, 45.92, 6.88, 45.94)) }
    }

    private val z = 14
    private val n = (1 shl z).toDouble()
    private val x = floor((6.87 + 180) / 360 * n).toInt()
    private val y = floor((1 - ln(tan(PI / 4 + 45.93 * PI / 360)) / PI) / 2 * n).toInt()

    private fun render(
        zones: QuietZones,
        month: Int,
        params: DataParams = DataParams.EMPTY,
    ): Bitmap? =
        QuietTileRenderer(zones) { month }.render(DataSet.QUIET_ZONES, z, x, y, params)?.let {
            BitmapFactory.decodeByteArray(it, 0, it.size)
        }

    /** The colours of the tile, counted. */
    private fun Bitmap.count(test: (Int) -> Boolean): Int {
        var count = 0
        for (py in 0 until height) for (px in 0 until width) if (test(getPixel(px, py))) count++
        return count
    }

    private fun isGreenFill(c: Int) = Color.alpha(c) in 1..0x60 && Color.green(c) - Color.red(c) > 0x20

    private fun isViolet(c: Int) =
        Color.alpha(c) > 0x80 && Color.red(c) > Color.green(c) && Color.blue(c) > Color.green(c)

    @Test
    fun `a zone in force is filled in green, the same zone out of its period has only its grey outline`() {
        val zones = zones(feature(1, "7", winter))
        val december = assertNotNull(render(zones, 12))
        assertEquals(QuietTileRenderer.SIZE, december.width)
        assertTrue(december.count(::isGreenFill) > 1000)

        val august = assertNotNull(render(zones, 8))
        assertEquals(0, august.count(::isGreenFill))
        assertTrue(august.count { Color.alpha(it) > 0x80 && Color.red(it) in 0x50..0x80 } > 50)
    }

    @Test
    fun `a reserve is hatched in violet in every month`() {
        val zones =
            zones(feature(2, "null", "[false,false,false,false,false,false,false,false,false,false,false,false]"))
        for (month in listOf(1, 8)) assertTrue(assertNotNull(render(zones, month)).count(::isViolet) > 500)
    }

    @Test
    fun `the practices kept leave the other zones out`() {
        val zones = zones(feature(1, "7", winter, practices = "[2]"))
        val params = DataParams.EMPTY.with(QuietParams.PRACTICES, "1")
        assertNull(render(zones, 12, params))
        assertNotNull(render(zones, 12, DataParams.EMPTY.with(QuietParams.PRACTICES, "2")))
    }

    @Test
    fun `no zone in the tile, nothing drawn`() {
        val zones = zones()
        assertNull(render(zones, 12))
    }
}
