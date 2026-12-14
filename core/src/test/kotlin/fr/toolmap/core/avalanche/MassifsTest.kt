package fr.toolmap.core.avalanche

import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MassifsTest {
    private val france = MassifMap.FRANCE

    @Test
    fun `the 35 massifs of France are in the APK, numbered as the BRA API`() {
        assertEquals(35, france.massifs.size)
        assertEquals(
            (1..23).toList() + listOf(40, 41, 64, 65, 66, 67, 68, 69, 70, 72, 73, 74),
            france.massifs.map {
                it.number
            },
        )
        assertEquals("FR-03", france[3]?.region)
        assertEquals(1878, france.massifs.sumOf { m -> m.rings.sumOf { it.size / 2 } })
    }

    @Test
    fun `a point is found in its massif`() {
        assertEquals(3, france.massifAt(45.9237, 6.8694)?.number) // Chamonix, Mont-Blanc
        assertEquals(17, france.massifAt(44.794, 6.926)?.number) // Abriès, Queyras
        assertEquals(7, france.massifAt(45.341, 5.814)?.number) // Saint-Pierre-de-Chartreuse
        assertEquals(10, france.massifAt(45.30, 6.58)?.number) // Val Thorens, Vanoise
        assertEquals(66, france.massifAt(42.89, -0.11)?.number) // Cauterets, Haute-Bigorre
    }

    @Test
    fun `outside every massif there is none`() {
        assertNull(france.massifAt(48.85, 2.35)) // Paris
        assertNull(france.massifAt(45.76, 4.83)) // Lyon
        assertNull(france.massifAt(-33.9, 151.2))
    }

    @Test
    fun `two massifs never overlap and their common line leaves no gap`() {
        // A fine grid over the Alps: no point in two massifs.
        var inSome = 0
        for (i in 0..300) {
            for (j in 0..300) {
                val lat = 43.8 + i * (46.5 - 43.8) / 300
                val lon = 5.2 + j * (7.8 - 5.2) / 300
                val count =
                    france.massifs.count {
                        it.contains(Math.round(lon * 1e6).toInt(), Math.round(lat * 1e6).toInt())
                    }
                assertTrue(count <= 1, "point $lat, $lon in $count massifs")
                if (count == 1) inSome++
            }
        }
        assertTrue(inSome > 30_000)
        // Two neighbours run along their common line in opposite directions: a point just off one side is in one massif, just off the
        // other side in the other one, never in neither (a gap) nor in both (an overlap).
        var shared = 0
        var doubled = 0
        for (a in france.massifs) {
            for (b in france.massifs) {
                if (a.number >= b.number) continue
                for (ring in a.rings) {
                    val n = ring.size / 2
                    for (i in 0 until n) {
                        val x1 = ring[2 * i]
                        val y1 = ring[2 * i + 1]
                        val x2 = ring[2 * ((i + 1) % n)]
                        val y2 = ring[2 * ((i + 1) % n) + 1]
                        when (b.edgeDirection(x1, y1, x2, y2)) {
                            0 -> {
                                continue
                            }

                            1 -> {
                                doubled++
                                continue
                            }
                        }
                        val mx = (x1 + x2) / 2
                        val my = (y1 + y2) / 2
                        // 2 m off the middle of the edge, on its normal.
                        val dx = (y2 - y1).toDouble()
                        val dy = -(x2 - x1).toDouble()
                        val k = OFFSET / Math.hypot(dx, dy)
                        val sides =
                            listOf(1, -1).map { side ->
                                val px = (mx + side * k * dx).toInt()
                                val py = (my + side * k * dy).toInt()
                                a.contains(px, py) to b.contains(px, py)
                            }
                        val (left, right) = sides
                        val ok =
                            (left.first && !left.second && right.second && !right.first) ||
                                (left.second && !left.first && right.first && !right.second)
                        assertTrue(ok, "gap or overlap between ${a.region} and ${b.region}: $sides")
                        shared++
                    }
                }
            }
        }
        assertTrue(shared > 100, "$shared shared edges")
        // The EAWS data has one sliver: two edges (about 440 m on the Spanish border) that FR-65 and FR-66 both run in the same
        // direction. A point there belongs to the first of the two, never to none. No other one may appear.
        assertEquals(2, doubled, "edges two massifs run in the same direction")
    }

    @Test
    fun `the massifs of a screen are those whose box meets it`() {
        // Around Chamonix, at zoom 12: the Mont-Blanc and its neighbours, not the Pyrenees.
        val numbers = france.massifsIn(45.85, 6.75, 46.0, 7.0).map { it.number }
        assertTrue(3 in numbers)
        assertTrue(66 !in numbers)
    }

    @Test
    fun `the zones of a tile are the massifs of its pixel centres`() {
        // Zoom 10 around Chamonix and the Aravis (several massifs), zoom 13 on a limit, and a tile of Paris.
        for ((z, x, y) in listOf(
            Triple(10, 531, 364),
            Triple(9, 265, 183),
            Triple(13, 4252, 2917),
            Triple(12, 2072, 1408),
        )) {
            val size = 256
            val tile = france.zones(z, x, y, size)
            val side = size.toDouble() * (1L shl z)
            var inside = 0
            for (j in 0 until size step 3) {
                val fy = (y * size + j + 0.5) / side
                val lat = Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - 2 * fy))))
                for (i in 0 until size step 3) {
                    val lon = (x * size + i + 0.5) / side * 360 - 180
                    val zone = tile.zones[j * size + i].toInt()
                    val expected = france.massifAt(lat, lon)
                    assertEquals(
                        expected?.number,
                        if (zone ==
                            0
                        ) {
                            null
                        } else {
                            tile.massifs[zone - 1].number
                        },
                        "$z/$x/$y $i,$j",
                    )
                    if (zone != 0) inside++
                }
            }
            if (z == 12) assertEquals(0, inside) else assertTrue(inside > 0, "$z/$x/$y")
        }
    }

    @Test
    fun `the label point of a massif is inside it`() {
        for (massif in france.massifs) {
            val (lon, lat) = massif.labelPoint()
            assertTrue(massif.contains(lon, lat), massif.region)
        }
    }

    @Test
    fun `a damaged file gives no massif and is reported`() {
        val problems = mutableListOf<Problem>()
        val before = Problems.sink
        Problems.sink = Problems.Sink { problems += it }
        try {
            val cut = gzip("TMMS".toByteArray() + byteArrayOf(1, 5, 3))
            assertTrue(MassifMap.read(cut).massifs.isEmpty())
            assertTrue(MassifMap.read(gzip("NOPE!".toByteArray())).massifs.isEmpty())
            assertTrue(MassifMap.read(byteArrayOf(1, 2, 3)).massifs.isEmpty())
            assertEquals(3, problems.size)
            assertTrue(problems.none { it.expected })
        } finally {
            Problems.sink = before
        }
    }

    /** 1 when the massif runs from the first point to the second, -1 the other way, 0 when it has no such edge. */
    private fun Massif.edgeDirection(
        x1: Int,
        y1: Int,
        x2: Int,
        y2: Int,
    ): Int {
        for (ring in rings) {
            val n = ring.size / 2
            for (i in 0 until n) {
                val j = (i + 1) % n
                val ax = ring[2 * i]
                val ay = ring[2 * i + 1]
                val bx = ring[2 * j]
                val by = ring[2 * j + 1]
                if (ax == x1 && ay == y1 && bx == x2 && by == y2) return 1
                if (ax == x2 && ay == y2 && bx == x1 && by == y1) return -1
            }
        }
        return 0
    }

    private fun gzip(bytes: ByteArray): ByteArray =
        ByteArrayOutputStream().also { out -> GZIPOutputStream(out).use { it.write(bytes) } }.toByteArray()

    private companion object {
        /** About 2 m, in millionths of a degree. */
        const val OFFSET = 20.0
    }
}
