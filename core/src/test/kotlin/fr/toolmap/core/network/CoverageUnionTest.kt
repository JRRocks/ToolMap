package fr.toolmap.core.network

import fr.toolmap.core.datalayer.NetworkParams.Operator
import fr.toolmap.core.datalayer.NetworkParams.Use
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.ReliefMath
import fr.toolmap.core.relief.SyntheticRelief
import java.io.File
import java.time.LocalDate
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * P41.5.4, the visibility of the relief brick for the mobile network (P41.12), checked where both meet, in the trial
 * version: the antenna stands at its mast height above the ground and the radio horizon bends by its refraction
 * (`RadioHorizon`); several antennas make one map, whose level at each cell is the best of the antennas alone (the
 * « meilleur dégagement » of the relief report, § 5); and the cost of 10 antennas at 20 km is measured.
 */
class CoverageUnionTest {
    private val lat = 45.0
    private val lon = 6.0
    private val today = LocalDate.of(2026, 12, 16)

    private val tileX = floor(ReliefMath.pixelX(lon, CoverageScan.ZOOM) / CoverageScan.SIZE).toInt()
    private val tileY = floor(ReliefMath.pixelY(lat, CoverageScan.ZOOM) / CoverageScan.SIZE).toInt()

    private fun antennas(
        op: Operator,
        vararg labels: String,
    ) = OperatorAntennas(op, LocalDate.of(2020, 1, 1), labels.map { AntennaSystem(it, emptyList()) })

    /** Ridges north-south and east-west, so that each antenna hides some cells from the other. */
    private val ridges = { e: Double, n: Double ->
        when {
            e in 1_200.0..1_350.0 -> 1_180.0
            n in -2_100.0..-1_950.0 -> 1_160.0
            else -> 1_000.0 + 0.01 * e
        }
    }

    private fun relief() = ReliefGrid(SyntheticRelief(lat, lon, elevation = ridges))

    @Test
    fun `several antennas give at each cell and in each layer the best of the antennas alone`() {
        val a =
            AntennaSite(1, lat - 0.004, lon + 0.003, 25.0, "A", listOf(antennas(Operator.ORANGE, "LTE 800", "GSM 900")))
        val b =
            AntennaSite(
                2,
                lat - 0.012,
                lon + 0.030,
                40.0,
                "B",
                listOf(antennas(Operator.ORANGE, "LTE 800"), antennas(Operator.SFR, "LTE 2600", "5G NR 3500")),
            )
        // Without a height, the mast of the ANFR file is taken (RadioModel.DEFAULT_SUPPORT_HEIGHT_M).
        val c = AntennaSite(3, lat - 0.020, lon + 0.010, null, "C", listOf(antennas(Operator.FREE, "UMTS 2100")))
        val size = 96
        val each = listOf(a, b, c).map { CoverageScan.scan(relief(), listOf(it), tileX, tileY, today, size) }
        val union = CoverageScan.scan(relief(), listOf(a, b, c), tileX, tileY, today, size)
        var reached = 0
        var differ = 0
        for (layer in 0 until CoverageLayers.COUNT) {
            for (i in 0 until size) {
                for (j in 0 until size) {
                    val alone = each.mapNotNull { it.gap(layer, i, j) }
                    assertEquals(alone.maxOrNull(), union.gap(layer, i, j), "layer $layer, cell $i, $j")
                    if (alone.isNotEmpty()) reached++
                    if (alone.size > 1 && alone.distinct().size > 1) differ++
                }
            }
        }
        // The case is not empty: cells reached, and cells where the antennas disagree (the ridges).
        assertTrue(reached > 0)
        assertTrue(differ > 0)
        // Each operator in its own layer, and « Tous les réseaux » the best of all.
        val all = CoverageLayers.index(Operator.ALL, Use.CALLS)
        for (i in 0 until size) {
            for (j in 0 until size) {
                val ops =
                    listOf(Operator.ORANGE, Operator.SFR, Operator.FREE).mapNotNull {
                        union.gap(CoverageLayers.index(it, Use.CALLS), i, j)
                    }
                assertEquals(ops.maxOrNull(), union.gap(all, i, j), "Tous les réseaux, cell $i, $j")
            }
        }
    }

    @Test
    fun `a higher mast reaches cells behind the ridge that a low one does not`() {
        val low = AntennaSite(1, lat - 0.004, lon + 0.003, 5.0, "Bas", listOf(antennas(Operator.ORANGE, "LTE 800")))
        val high = low.copy(heightMeters = 60.0)
        val layer = CoverageLayers.index(Operator.ORANGE, Use.CALLS)
        val size = 96
        val lowTile = CoverageScan.scan(relief(), listOf(low), tileX, tileY, today, size)
        val highTile = CoverageScan.scan(relief(), listOf(high), tileX, tileY, today, size)
        var better = 0
        for (i in 0 until size) {
            for (j in 0 until size) {
                val l = lowTile.gap(layer, i, j) ?: continue
                val h = highTile.gap(layer, i, j) ?: continue
                assertTrue(h >= l - CoverageScan.STEP_DB, "cell $i, $j: $h with the high mast, $l with the low one")
                if (h > l) better++
            }
        }
        assertTrue(better > 0)
    }

    @Test
    fun `the cost of 10 antennas at 20 km for one tile is measured`() {
        // Ten sites on a circle of 20 km around the middle of the tile, each with 4G 800 and 2G 900 (calls), as in
        // the mountains, where the antennas that reach a valley stand far on the other ridges.
        val mpp = ReliefMath.metresPerPixel(lat, CoverageScan.ZOOM)
        val centreLat = lat - CoverageScan.SIZE / 2 * mpp / METRES_PER_DEGREE
        val centreLon = lon + CoverageScan.SIZE / 2 * mpp / (METRES_PER_DEGREE * cos(Math.toRadians(lat)))
        val sites =
            (0 until 10).map { k ->
                val bearing = Math.toRadians(36.0 * k + 5.0)
                val dLat = 20_000.0 * cos(bearing) / METRES_PER_DEGREE
                val dLon = 20_000.0 * sin(bearing) / (METRES_PER_DEGREE * cos(Math.toRadians(centreLat)))
                val op = Operator.entries[k % 4]
                AntennaSite(
                    10L + k,
                    centreLat + dLat,
                    centreLon + dLon,
                    30.0,
                    "S$k",
                    listOf(antennas(op, "LTE 800", "GSM 900")),
                )
            }
        val relief = ReliefGrid(SyntheticRelief(lat, lon, elevation = { e, n -> 1_000.0 + 0.004 * e - 0.003 * n }))
        // A first scan warms the JVM up; the second is measured.
        CoverageScan.scan(relief, sites, tileX, tileY, today)
        val start = System.nanoTime()
        val tile = CoverageScan.scan(relief, sites, tileX, tileY, today)
        val millis = (System.nanoTime() - start) / 1_000_000
        val reached = tile.levels[CoverageLayers.index(Operator.ALL, Use.CALLS)].count { it.toInt() != 0 }
        assertTrue(reached > 0, "the antennas at 20 km reach the tile")
        File("build").mkdirs()
        File("build/coverage-cost.txt").writeText(
            "P41.5.4: 10 antennas at 20 km, one tile of ${CoverageScan.SIZE} x ${CoverageScan.SIZE} cells " +
                "(zoom ${CoverageScan.ZOOM}): $millis ms on the build machine (JVM, Kotlin), " +
                "$reached cells of « Tous les réseaux » reached\n",
        )
    }

    private companion object {
        const val METRES_PER_DEGREE = 111_320.0
    }
}
