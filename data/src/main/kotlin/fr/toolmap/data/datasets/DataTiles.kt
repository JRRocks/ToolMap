package fr.toolmap.data.datasets

import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet

/**
 * Draws a tile of a data layer (P41.12, ADR-171) from the data stored on the device: the PNG of tile [z]/[x]/[y] of
 * [set] with its [params], or `null` when there is nothing to draw there (no data, nothing in the tile: the map under
 * it shows through). Never touches the network, never stores the tile; called on OkHttp's threads.
 */
fun interface DataTileRenderer {
    fun render(
        set: DataSet,
        z: Int,
        x: Int,
        y: Int,
        params: DataParams,
    ): ByteArray?
}

/** The renderers of the data sets: a set without one draws nothing yet. */
class DataTiles(
    private val renderers: Map<DataSet, DataTileRenderer> = emptyMap(),
) : DataTileRenderer {
    override fun render(
        set: DataSet,
        z: Int,
        x: Int,
        y: Int,
        params: DataParams,
    ): ByteArray? = renderers[set]?.render(set, z, x, y, params)
}
