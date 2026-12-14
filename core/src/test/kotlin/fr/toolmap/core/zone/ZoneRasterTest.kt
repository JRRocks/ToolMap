package fr.toolmap.core.zone

import fr.toolmap.core.avalanche.MassifMap
import fr.toolmap.core.layers.FavoriteChange
import fr.toolmap.core.layers.FavoriteChanges
import fr.toolmap.core.layers.LayerElevation
import fr.toolmap.core.layers.LayerField
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.core.layers.Workspace
import fr.toolmap.core.layers.WorkspaceCodec
import fr.toolmap.core.terrain.TerrainMask
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** The zone of a layer (P41.2.1, spec § 4.2, 4.3, 6.3): its URL, the quick sort of a tile and the edge drawn. */
class ZoneRasterTest {
    /** Longitude of the point [px] pixels into the tile [x] at zoom [Z]. */
    private fun lon(
        x: Int,
        px: Double = 0.0,
    ) = (x + px / SIZE) / (1 shl Z) * 360.0 - 180.0

    private fun lat(
        y: Int,
        px: Double = 0.0,
    ) = Math.toDegrees(atan(sinh(PI * (1 - 2 * (y + px / SIZE) / (1 shl Z)))))

    private fun micro(degrees: Double) = (degrees * 1_000_000).roundToInt()

    /** A box ring from [west] to [east] and [south] to [north], in degrees. */
    private fun box(
        west: Double,
        south: Double,
        east: Double,
        north: Double,
    ) = intArrayOf(
        micro(west),
        micro(south),
        micro(east),
        micro(south),
        micro(east),
        micro(north),
        micro(west),
        micro(north),
    )

    private fun area(
        vararg rings: IntArray,
        inside: Boolean = true,
    ) = ZoneArea(listOf(ZoneShape(rings.toList())), inside)

    private fun ByteArray.at(
        i: Int,
        j: Int,
    ) = this[j * SIZE + i].toInt() and 0xFF

    @Test
    fun `the URL names countries, massifs and a Croquis zone, and refuses a malformed one`() {
        for (value in listOf("c:FRA,in", "c:CHE,ITA,out", "m:FR-03,in", "f:zone-1.1f3a,in")) {
            assertEquals(value, assertNotNull(ZoneRef.parse(value)).query())
        }
        assertEquals(listOf("CHE", "ITA"), ZoneRef.parse("c:CHE,ITA,out")?.keys)
        for (value in listOf(
            "c:fra,in",
            "c:FRAN,in",
            "x:FRA,in",
            "c:FRA",
            "c:FRA,maybe",
            "f:a.1,b.2,in",
            "f:zone,in",
            "cFRA,in",
            ":FRA,in",
        )) {
            assertNull(ZoneRef.parse(value), value)
        }
        val form = ZoneForm(listOf(listOf(6_000_000, 45_000_000, 7_000_000, 45_000_000, 7_000_000, 46_000_000)))
        val condition = ZoneCondition(ZoneKind.FORM, listOf("zone-1"), inside = false, form = form)
        assertEquals("f:zone-1.${form.version},out", condition.ref().query())
        // A redrawn zone is a new URL: its tiles are drawn again.
        val redrawn = form.copy(rings = listOf(form.rings[0] + listOf(6_500_000, 46_500_000)))
        assertTrue(condition.copy(form = redrawn).ref() != condition.ref())
    }

    @Test
    fun `the zone travels in the tile URL with the other conditions, and needs no elevation`() {
        val zone = ZoneRef(ZoneKind.COUNTRY, listOf("CHE"), true)
        val mask = TerrainMask(null, null, zone = zone)
        assertEquals("zone=c:CHE,in", mask.query())
        assertEquals(mask, TerrainMask.parse(mask.query()))
        assertTrue(!mask.needsTerrain)
        assertTrue(!mask.isWholeAt(14))
        val both = TerrainMask(1500, null, 8..16, zone = zone)
        assertEquals("alt=1500,&zone=c:CHE,in&whole=8,16", both.query())
        assertEquals(both, TerrainMask.parse(both.query()))
        // « OU »: whole at the zooms of the range, the zone included.
        assertTrue(both.isWholeAt(12))
        assertNull(TerrainMask.parse("zone=c:che,in"))
    }

    @Test
    fun `a layer with a zone gets it in its URL, its Croquis contour kept for the tiles`() {
        val form = ZoneForm(listOf(listOf(6_000_000, 45_000_000, 7_000_000, 45_000_000, 7_000_000, 46_000_000)))
        val zone = ZoneCondition(ZoneKind.FORM, listOf("z9"), form = form)
        val stack = LayerStack().add("osm").let { it.setZone(it.layers.single().id, zone) }
        val mask = assertNotNull(LayerElevation.maskOf(stack.layers.single()))
        assertEquals(zone.ref(), mask.zone)
        assertNotNull(ZoneForms.shape(zone.ref().keys.single()))
        assertNull(LayerElevation.maskOf(stack.setZone(stack.layers.single().id, null).layers.single()))
    }

    @Test
    fun `a favorite keeps the zone, its copy of the contour included, and tells a new zone apart`() {
        val form = ZoneForm(listOf(listOf(1, 2, 3, 4, 5, 6)))
        val zone = ZoneCondition(ZoneKind.FORM, listOf("z1"), form = form)
        val stack = LayerStack().add("osm").let { it.setZone(it.layers.single().id, zone) }
        val favorite = Workspace.of("w", "Zone", stack)
        val decoded = assertNotNull(WorkspaceCodec.decodeOrNull(WorkspaceCodec.encode(favorite)))
        assertEquals(favorite, decoded)
        assertTrue(decoded.matches(stack))
        assertEquals(zone, decoded.toStack { true }.stack.layers.single().displayZone)
        val other = stack.setZone(stack.layers.single().id, zone.copy(inside = false))
        val change = FavoriteChanges.of(favorite, other).single() as FavoriteChange.Changed
        assertEquals(setOf(LayerField.ELEVATION), change.fields)
    }

    @Test
    fun `a tile no edge crosses is in or out whole, one crossed is in part`() {
        val zone = area(box(lon(X - 3), lat(Y + 4), lon(X + 4), lat(Y - 3)))
        assertEquals(TerrainMask.Coverage.ALL, zone.coverage(Z, X, Y))
        assertEquals(TerrainMask.Coverage.NONE, zone.coverage(Z, X + 10, Y))
        assertEquals(TerrainMask.Coverage.NONE, zone.coverage(Z, X, Y - 10))
        val crossing = area(box(lon(X, 100.0), lat(Y + 4), lon(X + 4), lat(Y - 3)))
        assertEquals(TerrainMask.Coverage.PART, crossing.coverage(Z, X, Y))
        // « Partout sauf »: the other way round.
        val outside = area(box(lon(X - 3), lat(Y + 4), lon(X + 4), lat(Y - 3)), inside = false)
        assertEquals(TerrainMask.Coverage.NONE, outside.coverage(Z, X, Y))
        assertEquals(TerrainMask.Coverage.ALL, outside.coverage(Z, X + 10, Y))
        // A tile on the corner of the cells the zone is cut in, inside it: whole, not crossed by the cells' sides.
        val corner = area(box(lon(CELL_X - 5), lat(CELL_Y + 5), lon(CELL_X + 5), lat(CELL_Y - 5)))
        for ((x, y) in listOf(CELL_X to CELL_Y, CELL_X - 1 to CELL_Y, CELL_X to CELL_Y - 1, CELL_X - 1 to CELL_Y - 1)) {
            assertEquals(TerrainMask.Coverage.ALL, corner.coverage(Z, x, y), "$x/$y")
        }
        // At zooms under the cells, the whole contour.
        assertEquals(TerrainMask.Coverage.PART, crossing.coverage(6, X shr 8, Y shr 8))
    }

    @Test
    fun `a vertical edge is smoothed over one pixel, with its exact share`() {
        val alphas = area(box(lon(X, 128.4), lat(Y + 4), lon(X + 4), lat(Y - 3))).alphas(Z, X, Y, SIZE)
        for (j in listOf(0, 100, 255)) {
            for (i in 0..127) assertEquals(0, alphas.at(i, j), "$i,$j")
            assertTrue(alphas.at(128, j) in 150..156, "${alphas.at(128, j)}")
            for (i in 129 until SIZE) assertEquals(255, alphas.at(i, j), "$i,$j")
        }
        val outside = area(box(lon(X, 128.4), lat(Y + 4), lon(X + 4), lat(Y - 3)), inside = false).alphas(Z, X, Y, SIZE)
        assertEquals(255, outside.at(0, 0))
        assertEquals(0, outside.at(200, 0))
        assertEquals(255, alphas.at(128, 0) + outside.at(128, 0))
    }

    @Test
    fun `a horizontal edge counts four sub-rows`() {
        // South of the edge at 64.5 px: two sub-rows of row 64 of four.
        val alphas = area(box(lon(X - 1), lat(Y + 4), lon(X + 2), lat(Y, 64.5))).alphas(Z, X, Y, SIZE)
        assertEquals(0, alphas.at(10, 63))
        assertEquals(128, alphas.at(10, 64))
        assertEquals(255, alphas.at(10, 65))
    }

    @Test
    fun `holes are cleared, two zones side by side leave no seam`() {
        val holed =
            area(
                box(lon(X - 1), lat(Y + 2), lon(X + 2), lat(Y - 1)),
                box(lon(X, 64.0), lat(Y, 192.0), lon(X, 192.0), lat(Y, 64.0)),
            ).alphas(Z, X, Y, SIZE)
        assertEquals(0, holed.at(128, 128))
        assertEquals(255, holed.at(10, 10))
        val pair =
            ZoneArea(
                listOf(
                    ZoneShape(listOf(box(lon(X - 1), lat(Y + 2), lon(X, 100.3), lat(Y - 1)))),
                    ZoneShape(listOf(box(lon(X, 100.3), lat(Y + 2), lon(X + 2), lat(Y - 1)))),
                ),
                inside = true,
            )
        assertEquals(TerrainMask.Coverage.PART, pair.coverage(Z, X, Y))
        val alphas = pair.alphas(Z, X, Y, SIZE)
        for (i in 0 until SIZE) assertTrue(alphas.at(i, 50) >= 254, "$i: ${alphas.at(i, 50)}")
    }

    @Test
    fun `a massif of the bulletins covers the pixels the massif map gives it`() {
        val map = MassifMap.FRANCE
        val massif = assertNotNull(map.massifAt(CHAMONIX_LAT, CHAMONIX_LON))
        val zone = ZoneArea(listOf(ZoneShape(massif.rings)), inside = true)
        val z = 11
        val n = 1 shl z
        val x = floor((CHAMONIX_LON + 180) / 360 * n).toInt()
        val y =
            floor(
                (1 - ln(tan(Math.toRadians(CHAMONIX_LAT)) + 1 / Math.cos(Math.toRadians(CHAMONIX_LAT))) / PI) / 2 * n,
            ).toInt()
        assertEquals(TerrainMask.Coverage.PART, zone.coverage(z, x, y))
        val tile = map.zones(z, x, y, SIZE)
        val index = tile.massifs.indexOf(massif) + 1
        val alphas = zone.alphas(z, x, y, SIZE)
        var agree = 0
        for (k in alphas.indices) {
            if (((alphas[k].toInt() and 0xFF) >= 128) == (tile.zones[k].toInt() == index)) agree++
        }
        assertTrue(agree >= alphas.size * 99 / 100, "$agree of ${alphas.size}")
        // Far from it, nothing: no tile of the layer is read there.
        assertEquals(TerrainMask.Coverage.NONE, zone.coverage(z, x + 20, y))
    }

    @Test
    fun `a tile crossed by an edge is filled in a few milliseconds`() {
        val zone = area(box(lon(X, 100.0), lat(Y, 300.0), lon(X + 4), lat(Y - 3)))
        repeat(WARM_UP) { zone.alphas(Z, X, Y, SIZE) }
        val start = System.nanoTime()
        repeat(RUNS) { zone.alphas(Z, X, Y, SIZE) }
        val ms = (System.nanoTime() - start) / 1e6 / RUNS
        println("zone fill z=$Z ms=%.3f".format(java.util.Locale.ROOT, ms))
        assertTrue(ms < 50, "$ms ms")
        assertSame(zone.shapes.single(), zone.shapes.single())
    }

    private companion object {
        const val Z = 14
        const val SIZE = 256

        // A tile near Chamonix at zoom 14, and one on the corner of four zoom-8 cells (64 tiles a side).
        const val X = 8508
        const val Y = 5838
        const val CELL_X = 8512
        const val CELL_Y = 5824
        const val CHAMONIX_LAT = 45.92
        const val CHAMONIX_LON = 6.87
        const val WARM_UP = 20
        const val RUNS = 50
    }
}
