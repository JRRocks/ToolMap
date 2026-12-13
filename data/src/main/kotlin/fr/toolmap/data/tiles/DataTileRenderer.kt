package fr.toolmap.data.tiles

import java.io.IOException

/**
 * Draws the tiles of the data layers (P41.12, ADR-171) from the data the app keeps (`datasets/`): the tile of zoom [z]
 * at [x], [y] of the data set [dataSet] with the layer's settings [params] (`null`: its defaults), as a PNG, or `null`
 * when there is nothing to draw there (no data, nothing in the tile: the layers under it show through). A drawn tile
 * is never stored. An [IOException] says the data could not be read.
 */
fun interface DataTileRenderer {
    @Throws(IOException::class)
    fun render(
        dataSet: String,
        z: Int,
        x: Int,
        y: Int,
        params: String?,
    ): ByteArray?

    companion object {
        /** No data set is known: every data tile is empty. */
        val NONE = DataTileRenderer { _, _, _, _, _ -> null }
    }
}
