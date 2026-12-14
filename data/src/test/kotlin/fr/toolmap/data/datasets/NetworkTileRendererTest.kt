package fr.toolmap.data.datasets

import android.app.Application
import android.graphics.BitmapFactory
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.network.CoverageLayers
import fr.toolmap.core.network.CoverageScan
import fr.toolmap.core.network.CoverageTile
import fr.toolmap.core.network.NetworkPaint
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** The tiles of « Réseau mobile » (P41.12.5, spec § 4.1 and § 4.7, aperçu 03-reseau-carte-A). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class NetworkTileRendererTest {
    private val size = CoverageScan.SIZE

    // Computation tile (2120, 1460): Free « bon » for calls, nothing for the others; « Tous » « faible ».
    private val tile =
        CoverageTile(
            2120,
            1460,
            size,
            Array(CoverageLayers.COUNT) { layer ->
                val value =
                    when (layer) {
                        CoverageLayers.index(NetworkParams.Operator.FREE, NetworkParams.Use.CALLS) -> 70
                        CoverageLayers.index(NetworkParams.Operator.ALL, NetworkParams.Use.CALLS) -> 42
                        else -> 0
                    }
                ByteArray(size * size) { value.toByte() }
            },
        )

    private fun renderer(sim: NetworkParams.Operator = NetworkParams.Operator.FREE) =
        NetworkTileRenderer(
            levels = { x, y -> if (x == 2120 && y == 1460) tile else null },
            arcep = { _, _ -> null },
            arcepLayer = { -1 },
            sim = { sim },
        )

    private fun pixel(
        png: ByteArray,
        x: Int,
        y: Int,
    ): Int = BitmapFactory.decodeByteArray(png, 0, png.size).getPixel(x, y)

    @Test
    fun `the operator of the SIM card is drawn by default, in its blue`() {
        val png = assertNotNull(renderer().render(DataSet.NETWORK, 12, 2120, 1460, DataParams.parse("")))
        assertEquals(NetworkPaint.PALETTE[3], pixel(png, 128, 128))
    }

    @Test
    fun `another operator and « Tous les réseaux » are drawn from their own layer`() {
        val all = DataParams.parse("${NetworkParams.OPERATOR}=tous")
        val png = assertNotNull(renderer().render(DataSet.NETWORK, 12, 2120, 1460, all))
        assertEquals(NetworkPaint.PALETTE[1], pixel(png, 128, 128))
        val orange = DataParams.parse("${NetworkParams.OPERATOR}=orange")
        val none = assertNotNull(renderer().render(DataSet.NETWORK, 12, 2120, 1460, orange))
        val p = pixel(none, 128, 128)
        assert(p == NetworkPaint.PALETTE[0] || p == NetworkPaint.PALETTE[4]) { Integer.toHexString(p) }
    }

    @Test
    fun `nothing is drawn where nothing is stored, out of the zooms, or for the ARCEP map alone`() {
        assertNull(renderer().render(DataSet.NETWORK, 12, 2122, 1460, DataParams.parse("")))
        assertNull(renderer().render(DataSet.NETWORK, 9, 265, 182, DataParams.parse("")))
        val arcep = DataParams.parse("${NetworkParams.MODE}=arcep")
        assertNull(renderer().render(DataSet.NETWORK, 12, 2120, 1460, arcep))
    }
}
