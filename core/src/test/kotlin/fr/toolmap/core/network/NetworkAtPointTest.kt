package fr.toolmap.core.network

import fr.toolmap.core.datalayer.NetworkParams.Operator
import fr.toolmap.core.datalayer.NetworkParams.Use
import fr.toolmap.core.relief.ReliefMath
import kotlin.math.floor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The network at the centre point and « Réseau le plus proche » (P41.12.8, spec § 4.8). */
class NetworkAtPointTest {
    private val lon = 6.9580
    private val lat = 45.9710
    private val px = floor(ReliefMath.pixelX(lon, CoverageScan.ZOOM)).toLong()
    private val py = floor(ReliefMath.pixelY(lat, CoverageScan.ZOOM)).toLong()
    private val side = CoverageScan.SIZE.toLong()
    private val tx = Math.floorDiv(px, side).toInt()
    private val ty = Math.floorDiv(py, side).toInt()
    private val layer = CoverageLayers.index(Operator.FREE, Use.CALLS)

    /** A tile with « aucun » everywhere for Free, and [good] cells at « bon » (dx, dy from the point). */
    private fun tile(vararg good: Pair<Int, Int>): CoverageTile {
        val levels = Array(CoverageLayers.COUNT) { ByteArray(CoverageScan.SIZE * CoverageScan.SIZE) }
        levels[layer].fill(CoverageScan.encode(-30.0))
        for ((dx, dy) in good) {
            val x = Math.floorMod(px, side).toInt() + dx
            val y = Math.floorMod(py, side).toInt() + dy
            levels[layer][y * CoverageScan.SIZE + x] = CoverageScan.encode(0.0)
        }
        return CoverageTile(tx, ty, CoverageScan.SIZE, levels)
    }

    @Test
    fun theClassOfTheCellUnderThePoint() {
        val read = { x: Int, y: Int -> if (x == tx && y == ty) tile(0 to 0) else null }
        assertEquals(CoverageClass.GOOD, NetworkAtPoint.classAt(lon, lat, Operator.FREE, Use.CALLS, read))
        assertEquals(CoverageClass.NONE, NetworkAtPoint.classAt(lon, lat, Operator.ORANGE, Use.CALLS, read))
        assertNull(NetworkAtPoint.classAt(lon, lat, Operator.FREE, Use.CALLS) { _, _ -> null })
    }

    @Test
    fun theNearestCellWithANetworkWithin5Km() {
        // Two cells at « bon »: 3 cells east and 10 cells north; the first is nearer.
        val read = { x: Int, y: Int -> if (x == tx && y == ty) tile(3 to 0, 0 to -10) else null }
        val found = assertNotNull(NetworkAtPoint.nearest(lon, lat, Operator.FREE, Use.CALLS, read))
        val perCell = ReliefMath.metresPerPixel(lat, CoverageScan.ZOOM)
        assertTrue(found.meters in 2 * perCell..4 * perCell, "${found.meters}")
        assertTrue(found.lon > lon, "east of the point")
        // Nothing within 5 km: none.
        assertNull(
            NetworkAtPoint.nearest(lon, lat, Operator.FREE, Use.CALLS, { x, y ->
                if (x == tx &&
                    y == ty
                ) {
                    tile()
                } else {
                    null
                }
            }),
        )
        assertNull(NetworkAtPoint.nearest(lon, lat, Operator.FREE, Use.CALLS, read, maxMeters = perCell))
    }

    @Test
    fun aSilentMemberIsWithoutNetworkOnlyWhereNoNetworkIsComputed() {
        val all = CoverageLayers.index(Operator.ALL, Use.CALLS)
        val levels = Array(CoverageLayers.COUNT) { ByteArray(CoverageScan.SIZE * CoverageScan.SIZE) }
        val none = CoverageTile(tx, ty, CoverageScan.SIZE, levels)
        assertTrue(NetworkAtPoint.withoutNetwork(lon, lat) { x, y -> if (x == tx && y == ty) none else null })
        levels[all].fill(CoverageScan.encode(-5.0))
        assertEquals(false, NetworkAtPoint.withoutNetwork(lon, lat) { x, y -> if (x == tx && y == ty) none else null })
        // Nothing computed: nothing is said.
        assertEquals(false, NetworkAtPoint.withoutNetwork(lon, lat) { _, _ -> null })
    }
}
