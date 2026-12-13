package fr.toolmap.core.terrain

import fr.toolmap.core.tiles.TileMath
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The slope and the aspect of the ground at one point (P41.1, spec § 4.4 and § 4.5): the Horn gradient of the DEM
 * pixel under it, as the masks compute it, in whole degrees (spec § 4.1) and as an aspect sector bit
 * ([TerrainMask.N] … [TerrainMask.NW], 0 on flat ground, under 5°).
 */
data class TerrainPoint(
    val slope: Int,
    val aspect: Int,
) {
    /** A DEM pixel: the tile ([x], [y]) at the DEM zoom and the pixel ([column], [row]) in it. */
    data class Cell(
        val x: Int,
        val y: Int,
        val column: Int,
        val row: Int,
    )

    companion object {
        /**
         * The 3 × 3 DEM pixels around ([lat], [lon]) at [zoom], tiles of [size] px a side, row after row from the
         * north-west: x goes round the world; a row beyond a pole is the edge row repeated.
         */
        fun cells(
            lat: Double,
            lon: Double,
            zoom: Int,
            size: Int,
        ): List<Cell> {
            val tiles = TileMath.tilesPerAxis(zoom)
            val pixels = tiles * size
            val s = sin(Math.toRadians(lat.coerceIn(-TileMath.MAX_LATITUDE, TileMath.MAX_LATITUDE)))
            val gx = floor((lon + 180.0) / 360.0 * pixels).toLong()
            val gy = floor((0.5 - ln((1 + s) / (1 - s)) / (4 * PI)) * pixels).toLong()
            return (-1..1).flatMap { dy ->
                (-1..1).map { dx ->
                    val px = Math.floorMod(gx + dx, pixels)
                    val py = (gy + dy).coerceIn(0, pixels - 1)
                    Cell((px / size).toInt(), (py / size).toInt(), (px % size).toInt(), (py % size).toInt())
                }
            }
        }

        /**
         * The point whose 3 × 3 [elevations] (metres, row after row from the north-west) lie on the DEM row whose
         * [span] is 8 × the ground size of a pixel ([Horn.rowSpans]).
         */
        fun of(
            elevations: FloatArray,
            span: Float,
        ): TerrainPoint {
            require(elevations.size == 9) { "3 × 3 elevations expected" }
            val east = FloatArray(1)
            val south = FloatArray(1)
            Horn.gradient(elevations, 1, floatArrayOf(span), east, south)
            val tangent = sqrt(east[0] * east[0] + south[0] * south[0])
            val degrees = Math.toDegrees(atan(tangent.toDouble())).roundToInt()
            return TerrainPoint(degrees, TerrainRaster.sector(east[0], south[0]))
        }
    }
}
