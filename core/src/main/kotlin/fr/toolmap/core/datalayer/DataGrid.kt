package fr.toolmap.core.datalayer

import fr.toolmap.core.tiles.TileMath

/** One cell of the index of the data sets: a tile of zoom [DataGrid.ZOOM] (≈ 28 km at 45° N, spec § 3.3). */
data class DataCell(
    val x: Int,
    val y: Int,
)

/** A rectangle in degrees: west, south, east, north. */
data class LonLatBox(
    val west: Double,
    val south: Double,
    val east: Double,
    val north: Double,
) {
    val isValid: Boolean get() = west <= east && south <= north

    fun intersects(other: LonLatBox): Boolean =
        west <= other.east && other.west <= east && south <= other.north && other.south <= north

    fun contains(
        lon: Double,
        lat: Double,
    ): Boolean = lon in west..east && lat in south..north
}

/**
 * The grid of cells that says, for a tile to draw or a tap, which objects of a data set to look at without reading the
 * whole base (spec § 3.3); also the unit of the online requests (at most one per cell and per day, § 3.5).
 */
object DataGrid {
    const val ZOOM = 10

    fun cellAt(
        lon: Double,
        lat: Double,
    ): DataCell = TileMath.tileAt(lon, lat, ZOOM).let { DataCell(it.x, it.y) }

    /** The cells a rectangle touches, west to east, north to south. */
    fun cellsOf(box: LonLatBox): List<DataCell> {
        val nw = cellAt(box.west, box.north)
        val se = cellAt(box.east, box.south)
        return (nw.y..se.y).flatMap { y -> (nw.x..se.x).map { x -> DataCell(x, y) } }
    }

    /** The cells under a map tile [z]/[x]/[y]. */
    fun cellsOfTile(
        z: Int,
        x: Int,
        y: Int,
    ): List<DataCell> = cellsOf(boxOfTile(z, x, y))

    fun boxOfTile(
        z: Int,
        x: Int,
        y: Int,
    ): LonLatBox = TileMath.boundsLonLat(x, y, z).let { LonLatBox(it.minX, it.minY, it.maxX, it.maxY) }

    fun boxOf(cell: DataCell): LonLatBox = boxOfTile(ZOOM, cell.x, cell.y)
}
