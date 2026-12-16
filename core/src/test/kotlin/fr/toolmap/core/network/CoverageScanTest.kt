package fr.toolmap.core.network

import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.datalayer.NetworkParams.Operator
import fr.toolmap.core.datalayer.NetworkParams.Use
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.ReliefMath
import fr.toolmap.core.relief.SyntheticRelief
import java.time.LocalDate
import kotlin.math.floor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The scan of the « Calculé » mode (P41.12.4): layers, operators, uses, the relief that hides, the encoding. */
class CoverageScanTest {
    private val lat = 45.0
    private val lon = 6.0
    private val today = LocalDate.of(2026, 12, 14)

    private fun site(
        vararg operators: OperatorAntennas,
        height: Double? = 30.0,
    ) = AntennaSite(1, lat, lon, height, "Essai", operators.toList())

    private fun lte800(op: Operator) =
        OperatorAntennas(op, LocalDate.of(2020, 1, 1), listOf(AntennaSystem("LTE 800", emptyList())))

    /** The tile of the site, and the cell of the site in it. */
    private val tileX = floor(ReliefMath.pixelX(lon, CoverageScan.ZOOM) / CoverageScan.SIZE).toInt()
    private val tileY = floor(ReliefMath.pixelY(lat, CoverageScan.ZOOM) / CoverageScan.SIZE).toInt()
    private val siteJ = floor(ReliefMath.pixelX(lon, CoverageScan.ZOOM)).toInt() - tileX * CoverageScan.SIZE
    private val siteI = floor(ReliefMath.pixelY(lat, CoverageScan.ZOOM)).toInt() - tileY * CoverageScan.SIZE

    private fun scan(
        sites: List<AntennaSite>,
        elevation: (Double, Double) -> Double = { _, _ -> 1_000.0 },
    ) = CoverageScan.scan(ReliefGrid(SyntheticRelief(lat, lon, elevation = elevation)), sites, tileX, tileY, today)

    @Test
    fun `a 4G antenna fills its operator, Tous les reseaux, calls and Internet, nothing else`() {
        val tile = scan(listOf(site(lte800(Operator.SFR))))
        val i = siteI
        val j = siteJ + 20
        val own = assertNotNull(tile.gap(CoverageLayers.index(Operator.SFR, Use.INTERNET), i, j))
        assertEquals(own, tile.gap(CoverageLayers.index(Operator.SFR, Use.CALLS), i, j))
        assertEquals(own, tile.gap(CoverageLayers.index(Operator.ALL, Use.INTERNET), i, j))
        assertTrue(own > 0.0, "$own")
        assertNull(tile.gap(CoverageLayers.index(Operator.ORANGE, Use.CALLS), i, j))
    }

    @Test
    fun `a 2G antenna gives calls, not Internet`() {
        val gsm = OperatorAntennas(Operator.BOUYGUES, null, listOf(AntennaSystem("GSM 900", emptyList())))
        val tile = scan(listOf(site(gsm)))
        assertNotNull(tile.gap(CoverageLayers.index(Operator.BOUYGUES, Use.CALLS), siteI, siteJ + 20))
        assertNull(tile.gap(CoverageLayers.index(Operator.BOUYGUES, Use.INTERNET), siteI, siteJ + 20))
    }

    @Test
    fun `antennas not yet in service are left out`() {
        val later =
            OperatorAntennas(Operator.FREE, LocalDate.of(2027, 1, 1), listOf(AntennaSystem("LTE 800", emptyList())))
        val tile = scan(listOf(site(later)))
        assertNull(tile.gap(CoverageLayers.index(Operator.ALL, Use.CALLS), siteI, siteJ + 20))
    }

    @Test
    fun `a ridge between the antenna and the cell lowers the level`() {
        val mpp = ReliefMath.metresPerPixel(lat, CoverageScan.ZOOM)
        // A ridge 150 m high, 600 m east of the antenna, across the whole row.
        val ridge = { e: Double, _: Double -> if (e in 600.0..700.0) 1_150.0 else 1_000.0 }
        val layer = CoverageLayers.index(Operator.ALL, Use.CALLS)
        val cell = siteJ + (1_500.0 / mpp).toInt()
        val open = assertNotNull(scan(listOf(site(lte800(Operator.ORANGE))))).gap(layer, siteI, cell)!!
        val hidden = scan(listOf(site(lte800(Operator.ORANGE))), ridge).gap(layer, siteI, cell)!!
        assertTrue(open - hidden > 15.0, "open $open, hidden $hidden")
    }

    @Test
    fun `a far antenna reads only the rays towards the tile, with the same levels`() {
        // 6 km west of the tile, behind a ridge: its sector is narrow, the levels the same as with every ray.
        val far = AntennaSite(2, lat + 0.01, lon - 0.08, 30.0, "Loin", listOf(lte800(Operator.FREE)))
        val ridge = { e: Double, n: Double -> if (e in -4_000.0..-3_800.0 && n > 0) 1_120.0 else 1_000.0 }
        val relief = { ReliefGrid(SyntheticRelief(lat, lon, elevation = ridge)) }
        val narrow = CoverageScan.scan(relief(), listOf(far), tileX, tileY, today)
        val all = CoverageScan.scan(relief(), listOf(far), tileX, tileY, today, useSector = false)
        for (layer in 0 until CoverageLayers.COUNT) {
            assertTrue(narrow.levels[layer].contentEquals(all.levels[layer]), "layer $layer")
        }
        assertTrue(all.levels[CoverageLayers.index(Operator.FREE, Use.CALLS)].any { it.toInt() != 0 })
    }

    @Test
    fun `the sector of a box seen from outside spans its corners`() {
        val east = CoverageScan.sectorOf(1_000.0, 2_000.0, -500.0, 500.0)
        assertTrue(east.contains(90.0) && east.contains(65.0) && !east.contains(0.0) && !east.contains(180.0))
        // Across the north: from about 315° to 45°.
        val north = CoverageScan.sectorOf(-1_000.0, 1_000.0, 1_000.0, 2_000.0)
        assertTrue(north.contains(0.0) && north.contains(320.0) && north.contains(40.0) && !north.contains(90.0))
    }

    @Test
    fun `levels are kept by steps of 2 dB, 0 for none`() {
        assertEquals(10.0, CoverageScan.decode(CoverageScan.encode(10.4)))
        assertEquals(-20.0, CoverageScan.decode(CoverageScan.encode(-20.9)))
        assertNull(CoverageScan.decode(0))
        assertEquals(NetworkParams.Operator.entries.size * 2, CoverageLayers.COUNT)
    }

    @Test
    fun reliefOfAScreenAtChamonix() {
        // The frame of aperçu 10 (0,96 × 1,05 km): one tile of zoom 12, 36 of zoom 11 for the 30 km (spec § 4.4).
        val box = fr.toolmap.core.datalayer.LonLatBox(6.8632, 45.9190, 6.8756, 45.9284)
        val tiles = CoverageScan.reliefTiles(box)
        assertTrue(tiles in 30..42, "tiles: $tiles")
        val bytes = tiles * CoverageScan.RELIEF_TILE_BYTES
        assertTrue(bytes in 4_240_000L..6_360_000L, "bytes: $bytes")
    }

    @Test
    fun levelsKeptForTheFrameOfAperçu10() {
        // 37 × 41 cells, ten layers at the step of 2 dB: ≈ 3 Ko (spec § 4.4).
        val box = fr.toolmap.core.datalayer.LonLatBox(6.8632, 45.9190, 6.8756, 45.9284)
        val bytes = CoverageScan.levelBytes(box)
        assertTrue(bytes in 2_500L..3_500L, "bytes: $bytes")
    }
}
