package fr.toolmap.data.altitude

import fr.toolmap.core.elevation.PngException
import fr.toolmap.core.elevation.TerrariumTile
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.terrain.Horn
import fr.toolmap.core.terrain.TerrainPoint
import fr.toolmap.data.elevation.ElevationCompleter
import fr.toolmap.data.elevation.ElevationTiles

/**
 * The slope and the aspect of the ground at a position (P41.1: the centre of the map in « Conditions d'affichage » and
 * in its quick menu), from the same Terrarium tiles as its elevation. The last few decoded tiles are kept: the 3 × 3
 * pixels of a point lie on one tile, or on up to four at a corner.
 */
class TerrainSlopes(
    private val tiles: ElevationTiles,
    private val zoom: Int = ElevationCompleter.DEFAULT_ZOOM,
) {
    private data class Key(
        val x: Int,
        val y: Int,
    )

    private val recent = LinkedHashMap<Key, TerrariumTile>()

    /** The slope and aspect at ([lat], [lon]); `null` when a tile cannot be had now (offline) or is unreadable. */
    suspend fun at(
        lat: Double,
        lon: Double,
    ): TerrainPoint? {
        val first = TerrainPoint.cells(lat, lon, zoom, REFERENCE_SIZE)[CENTRE]
        val size = tile(Key(first.x, first.y))?.size ?: return null
        val cells = TerrainPoint.cells(lat, lon, zoom, size)
        val elevations = FloatArray(cells.size)
        for ((i, cell) in cells.withIndex()) {
            val decoded = tile(Key(cell.x, cell.y)) ?: return null
            if (decoded.size != size) return null
            elevations[i] = decoded.pixel(cell.column, cell.row).toFloat()
        }
        val centre = cells[CENTRE]
        return TerrainPoint.of(elevations, Horn.rowSpans(zoom, centre.y, size)[centre.row])
    }

    private suspend fun tile(key: Key): TerrariumTile? {
        synchronized(recent) { recent[key] }?.let { return it }
        val png = tiles.tile(zoom, key.x, key.y) ?: return null
        val decoded =
            try {
                TerrariumTile.fromPng(png)
            } catch (e: PngException) {
                // The tile came from the server (or was stored from it): its data, not a bug here.
                Problems.expected("altitude.slope.decode", e, "z" to zoom, "x" to key.x, "y" to key.y)
                return null
            }
        synchronized(recent) {
            recent[key] = decoded
            while (recent.size > CACHED_TILES) recent.remove(recent.keys.first())
        }
        return decoded
    }

    private companion object {
        const val CACHED_TILES = 4
        const val CENTRE = 4
        const val REFERENCE_SIZE = 256
    }
}
