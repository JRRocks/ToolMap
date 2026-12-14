package fr.toolmap.data.datasets

import android.graphics.Bitmap
import fr.toolmap.core.compute.Compute
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.network.ArcepLayer
import fr.toolmap.core.network.ArcepTile
import fr.toolmap.core.network.CoverageLayers
import fr.toolmap.core.network.CoverageScan
import fr.toolmap.core.network.CoverageTile
import fr.toolmap.core.network.NetworkPaint
import java.io.ByteArrayOutputStream

/**
 * Draws the tiles of « Réseau mobile » (P41.12.5, spec § 4.1, § 4.4, § 4.7; aperçus 03 and 04): the levels computed
 * on the device ([levels]) and the ARCEP maps stored with the zones ([arcep]), as the mode of the layer says (« Auto »
 * by default: the ARCEP map where it is stored, the computation elsewhere). The operator is the one chosen, else that of
 * the SIM card ([sim]). `null` where nothing is stored: the map under it shows through.
 */
class NetworkTileRenderer(
    private val levels: (Int, Int) -> CoverageTile?,
    private val arcep: (Int, Int) -> ArcepTile?,
    private val arcepLayer: (ArcepLayer) -> Int,
    private val sim: () -> NetworkParams.Operator,
) : DataTileRenderer {
    /** The last computation tiles read: a screen asks the same ones for each of its tiles. */
    private val levelCache = Recent<CoverageTile>()
    private val arcepCache = Recent<ArcepTile>()

    override fun render(
        set: DataSet,
        z: Int,
        x: Int,
        y: Int,
        params: DataParams,
    ): ByteArray? {
        if (z !in NetworkPaint.MIN_ZOOM..NetworkPaint.MAX_ZOOM) return null
        val mode = NetworkParams.mode(params)
        val operator = NetworkParams.operatorShown(params, sim())
        val use = NetworkParams.use(params)
        val at = NetworkPaint.placement(z, x, y)
        val n = at.width * at.height
        val computed = if (mode == NetworkParams.Mode.ARCEP) null else ByteArray(n) { NetworkPaint.NO_LEVEL }
        val mapped = if (mode == NetworkParams.Mode.CALCULATED) null else ByteArray(n) { NetworkPaint.NO_CLASS }
        val layer = CoverageLayers.index(operator, use)
        val mapLayer =
            arcepLayer(
                ArcepLayer(
                    operator.key,
                    if (use ==
                        NetworkParams.Use.CALLS
                    ) {
                        ArcepLayer.VOICE
                    } else {
                        ArcepLayer.INTERNET
                    },
                ),
            )
        var found = false
        val side = CoverageScan.SIZE.toLong()
        for (ty in Math.floorDiv(at.originY, side)..Math.floorDiv(at.originY + at.height - 1, side)) {
            for (tx in Math.floorDiv(at.originX, side)..Math.floorDiv(at.originX + at.width - 1, side)) {
                val col0 = maxOf(at.originX, tx * side)
                val col1 = minOf(at.originX + at.width, (tx + 1) * side)
                val row0 = maxOf(at.originY, ty * side)
                val row1 = minOf(at.originY + at.height, (ty + 1) * side)
                computed?.let { out ->
                    levelCache.get(
                        tx.toInt(),
                        ty.toInt(),
                        levels,
                    )?.takeIf { it.size == CoverageScan.SIZE }?.let { tile ->
                        found = true
                        val plane = tile.levels[layer]
                        for (r in row0 until row1) {
                            val src = (r - ty * side).toInt() * tile.size
                            val dst = (r - at.originY).toInt() * at.width
                            for (c in col0 until col1) {
                                out[dst + (c - at.originX).toInt()] = plane[src + (c - tx * side).toInt()]
                            }
                        }
                    }
                }
                if (mapped != null && mapLayer >= 0) {
                    arcepCache.get(tx.toInt(), ty.toInt(), arcep)?.let { tile ->
                        found = true
                        for (r in row0 until row1) {
                            val dst = (r - at.originY).toInt() * at.width
                            for (c in col0 until col1) {
                                val cls = tile.classOf(mapLayer, (c - tx * side).toInt(), (r - ty * side).toInt())
                                mapped[dst + (c - at.originX).toInt()] = cls.ordinal.toByte()
                            }
                        }
                    }
                }
            }
        }
        if (!found) return null
        val pixels = IntArray(NetworkPaint.SIZE * NetworkPaint.SIZE)
        if (!NetworkPaint.paint(computed ?: ByteArray(0), mapped ?: ByteArray(0), at, out = pixels)) return null
        return Compute.fastPng(pixels, NetworkPaint.SIZE, NetworkPaint.SIZE) ?: platformPng(pixels)
    }

    private fun platformPng(pixels: IntArray): ByteArray {
        val bitmap = Bitmap.createBitmap(pixels, NetworkPaint.SIZE, NetworkPaint.SIZE, Bitmap.Config.ARGB_8888)
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, out)
        bitmap.recycle()
        return out.toByteArray()
    }

    /** The last [KEPT] tiles read (a missing one is asked again: it may have been computed since). */
    private class Recent<T : Any> {
        private val kept = LinkedHashMap<Long, T>(KEPT, LOAD, true)

        @Synchronized
        fun get(
            x: Int,
            y: Int,
            read: (Int, Int) -> T?,
        ): T? {
            val key = (x.toLong() shl 32) or (y.toLong() and 0xFFFF_FFFFL)
            kept[key]?.let { return it }
            val tile = read(x, y) ?: return null
            kept[key] = tile
            if (kept.size > KEPT) kept.remove(kept.keys.first())
            return tile
        }

        /** Forgets every tile: a zone was computed or downloaded. */
        @Synchronized
        fun clear() = kept.clear()
    }

    /** A computation or an ARCEP download changed the stored tiles: they are read again. */
    fun forget() {
        levelCache.clear()
        arcepCache.clear()
    }

    private companion object {
        const val KEPT = 24
        const val LOAD = 0.75f
        const val PNG_QUALITY = 100
    }
}
