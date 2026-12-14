package fr.toolmap.core.zone

import fr.toolmap.core.terrain.TerrainMask
import java.io.ByteArrayInputStream
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.tan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** The contours of the countries shipped in the APK (P41.2.2, spec § 6.2). */
class CountryMapTest {
    /** The tile at zoom [z] holding the point ([lon], [lat]), as (x, y). */
    private fun tile(
        lon: Double,
        lat: Double,
        z: Int,
    ): Pair<Int, Int> {
        val n = 1 shl z
        val x = floor((lon + 180.0) / 360.0 * n).toInt()
        val r = Math.toRadians(lat)
        val y = floor((1 - ln(tan(r) + 1 / kotlin.math.cos(r)) / PI) / 2 * n).toInt()
        return x to y
    }

    private fun ZoneArea.at(
        lon: Double,
        lat: Double,
        z: Int = 13,
    ): TerrainMask.Coverage {
        val (x, y) = tile(lon, lat, z)
        return coverage(z, x, y)
    }

    @Test
    fun `the index names the countries of the world, read once`() {
        val world = CountryMap.WORLD
        assertEquals(250, world.codes.size)
        for (code in listOf("FRA", "CHE", "ITA", "AUT", "DEU", "ESP", "AND", "SVN", "NOR", "USA", "RUS")) {
            assertTrue(code in world.codes, code)
        }
        assertNull(world.shape("XXX"))
        // A contour is read once, then kept.
        assertSame(world.shape("CHE"), world.shape("CHE"))
    }

    @Test
    fun `a map limited to Switzerland is whole in Bern, absent at Chamonix and in part at Geneva`() {
        val switzerland = ZoneArea(listOf(assertNotNull(CountryMap.WORLD.shape("CHE"))), inside = true)
        assertEquals(TerrainMask.Coverage.ALL, switzerland.at(7.447, 46.948))
        assertEquals(TerrainMask.Coverage.NONE, switzerland.at(6.869, 45.923))
        assertEquals(TerrainMask.Coverage.NONE, switzerland.at(2.35, 48.86, z = 10))
        // The border runs across the Geneva airport.
        assertEquals(TerrainMask.Coverage.PART, switzerland.at(6.109, 46.238, z = 12))
        // Outside: the other way round.
        val outside = ZoneArea(switzerland.shapes, inside = false)
        assertEquals(TerrainMask.Coverage.ALL, outside.at(6.869, 45.923))
        assertEquals(TerrainMask.Coverage.NONE, outside.at(7.447, 46.948))
    }

    @Test
    fun `France and Italy together leave no seam along the Mont Blanc`() {
        val world = CountryMap.WORLD
        val both = ZoneArea(listOf(assertNotNull(world.shape("FRA")), assertNotNull(world.shape("ITA"))), true)
        // The border crosses these tiles: the quick sort says « in part », every pixel is drawn all the same.
        for ((z, point) in listOf(
            12 to (6.865 to 45.833),
            14 to (6.865 to 45.833),
            13 to (6.884 to 45.680),
            13 to (6.893 to 45.233),
        )) {
            val (x, y) = tile(point.first, point.second, z)
            val alphas = both.alphas(z, x, y, SIZE)
            assertTrue(alphas.all { it == FULL }, "z$z")
        }
    }

    @Test
    fun `the countries near the centre of the map come nearest first`() {
        // Above Sion (Valais): Switzerland, Italy a few km south, France beyond the Mont Blanc.
        val near = CountryMap.WORLD.nearby(46.20, 7.36, 300.0)
        assertEquals(listOf("CHE", "ITA", "FRA"), near.take(3).map { it.first })
        assertEquals(0.0, near.first().second)
        assertTrue(near.map { it.first }.containsAll(listOf("DEU", "AUT", "LIE")), near.toString())
        assertTrue("ESP" !in near.map { it.first })
        // Chamonix is in France, some 10 km from Italy and Switzerland.
        val chamonix = CountryMap.WORLD.nearby(45.923, 6.869, 30.0)
        assertEquals("FRA", chamonix.first().first)
        assertEquals(setOf("FRA", "ITA", "CHE"), chamonix.map { it.first }.toSet())
    }

    @Test
    fun `the names are French, sorted and found without their accents`() {
        val names = CountryNames()
        assertEquals("Suisse", names.of("CHE"))
        assertEquals("Italie", names.of("ITA"))
        assertEquals("Kosovo", names.of("XKX"))
        assertEquals("QQQ", names.of("QQQ"))
        assertEquals(listOf("EGY", "FRA", "SWE"), names.sorted(listOf("SWE", "FRA", "EGY")))
        assertTrue(names.matches("CIV", "cote d'iv"))
        assertTrue(names.matches("CHE", "SUI"))
        assertTrue(names.matches("CHE", ""))
        assertTrue(!names.matches("CHE", "ital"))
        // Every country of the map has a name of its own.
        assertTrue(CountryMap.WORLD.codes.all { names.of(it) != it })
    }

    @Test
    fun `a missing or damaged file gives no country instead of a crash`() {
        assertTrue(CountryMap.read { null }.codes.isEmpty())
        assertTrue(CountryMap.read { ByteArrayInputStream("NOPE".toByteArray()) }.codes.isEmpty())
        val cut = CountryMap.read { ByteArrayInputStream(byteArrayOf('T'.code.toByte(), 'M'.code.toByte())) }
        assertTrue(cut.codes.isEmpty())
    }

    private companion object {
        const val SIZE = 256
        const val FULL: Byte = -1
    }

    @Test
    fun `the contours of the Alps are read in a few milliseconds`() {
        val map = CountryMap.read { CountryMap::class.java.getResourceAsStream("/countries-100m.bin") }
        val start = System.nanoTime()
        for (code in listOf("FRA", "CHE", "ITA", "AUT")) assertNotNull(map.shape(code))
        val ms = (System.nanoTime() - start) / 1e6
        println("Alps contours read in %.1f ms".format(ms))
        assertTrue(ms < 2_000, "$ms ms")
    }
}
