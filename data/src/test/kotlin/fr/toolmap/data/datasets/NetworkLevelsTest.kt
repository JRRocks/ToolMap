package fr.toolmap.data.datasets

import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.datalayer.NetworkParams.Operator
import fr.toolmap.core.datalayer.NetworkParams.Use
import fr.toolmap.core.network.AntennaSite
import fr.toolmap.core.network.AntennaSystem
import fr.toolmap.core.network.CoverageLayers
import fr.toolmap.core.network.CoverageScan
import fr.toolmap.core.network.OperatorAntennas
import fr.toolmap.core.relief.ReliefSampler
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The levels of a zone computed and kept on the phone (P41.12.4): tiles of the zone, kept, read back, not redone. */
class NetworkLevelsTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val flat =
        ReliefSampler { _, _, _ -> FloatArray(ReliefSampler.TILE_SIZE * ReliefSampler.TILE_SIZE) { 1_000f } }
    private val site =
        AntennaSite(
            7,
            45.0005,
            6.0005,
            30.0,
            "Essai",
            listOf(OperatorAntennas(Operator.ORANGE, null, listOf(AntennaSystem("LTE 800", emptyList())))),
        )

    @Test
    fun `the tiles of a zone are computed once, kept and read back`() {
        val store = NetworkLevelStore(folder.root)
        var asked: LonLatBox? = null
        val compute =
            NetworkCompute(
                sites = { box ->
                    asked = box
                    listOf(site)
                },
                relief = { flat },
                store = store,
            )
        val zone = LonLatBox(6.0, 45.0, 6.001, 45.001)
        val date = LocalDate.of(2026, 12, 3)
        var last = 0 to 0
        val outcome = compute.compute(zone, date, LocalDate.of(2026, 12, 14)) { done, total -> last = done to total }
        assertEquals(1, outcome.tiles)
        assertEquals(1 to 1, last)
        assertTrue(asked!!.west < 5.7 && asked!!.north > 45.25, "$asked")
        val (xs, ys) = CoverageScan.tilesOf(zone)
        val tile = assertNotNull(store.get(xs.first, ys.first))
        val levels = tile.levels[CoverageLayers.index(Operator.ALL, Use.CALLS)]
        assertTrue(levels.any { it.toInt() != 0 })
        assertEquals(date, store.fileDate())
        // Kept: nothing to do the second time, unless asked again.
        assertEquals(0, compute.compute(zone, date, LocalDate.of(2026, 12, 14)).tiles)
        assertEquals(1, compute.compute(zone, date, LocalDate.of(2026, 12, 14), again = true).tiles)
    }

    @Test
    fun `a damaged tile is forgotten`() {
        val store = NetworkLevelStore(folder.root)
        val file = File(folder.root, "reseau/12/3/4.niv")
        file.parentFile.mkdirs()
        file.writeBytes(ByteArray(30) { 1 })
        assertNull(store.get(3, 4))
        assertTrue(!file.exists())
    }

    @Test
    fun `levels out of the saved zones are forgotten after the delay, those of a zone are kept`() {
        val store = NetworkLevelStore(folder.root)
        val old = 1_000_000L
        for ((x, y) in listOf(3 to 4, 5 to 6, 7 to 8)) {
            val file = File(folder.root, "reseau/12/$x/$y.niv")
            file.parentFile.mkdirs()
            file.writeBytes(ByteArray(30) { 1 })
            file.setLastModified(if (x == 7) old * 10 else old)
        }
        // 3/4 kept by a zone, 5/6 old and out of every zone, 7/8 recent.
        val forgotten = store.purge(before = old * 5) { x, y -> x == 3 && y == 4 }
        assertEquals(1, forgotten)
        assertTrue(File(folder.root, "reseau/12/3/4.niv").exists())
        assertTrue(!File(folder.root, "reseau/12/5/6.niv").exists())
        assertTrue(File(folder.root, "reseau/12/7/8.niv").exists())
    }
}
