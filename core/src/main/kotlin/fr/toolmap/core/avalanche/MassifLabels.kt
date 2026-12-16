package fr.toolmap.core.avalanche

import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

/**
 * Where the number of each massif goes on the map below the risk layer's pixel zoom (spec P41, § 5.6, aperçu
 * `10-massifs`): the point of the massif farthest from its border within the part of the screen that neither the
 * banner, nor the buttons, nor the bar covers; no number where less than a disc of [MIN_RADIUS_DP] is free there. The
 * screen is sampled on a grid of [STEP_DP] and the distance to the border is a chamfer distance (3-4): the same choice
 * as the generator of the aperçu (`tools/p41-pente/real_maps.py`, `label_point`), on a coarser grid.
 */
object MassifLabels {
    /** Grid of the search, in dp: about 10 000 points on a phone. */
    const val STEP_DP = 5f

    /** Half of the smallest free disc that takes a number (the 30 dp disc of the aperçu). */
    const val MIN_RADIUS_DP = 15f

    /**
     * The map view: its size in px and the positions (longitude, latitude in degrees) of three of its corners, so that
     * a turned map is placed as well.
     */
    class Screen(
        val width: Float,
        val height: Float,
        val topLeft: DoubleArray,
        val topRight: DoubleArray,
        val bottomLeft: DoubleArray,
    )

    /** The free part of the screen, in px of the map view: inside the box, outside every [blocked] box. */
    class Free(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float,
        val blocked: List<FloatArray> = emptyList(),
    ) {
        fun contains(
            x: Float,
            y: Float,
        ): Boolean =
            x in left..right && y in top..bottom &&
                blocked.none { b -> x >= b[0] && x <= b[2] && y >= b[1] && y <= b[3] }
    }

    /** The number [level] of [massif], to draw at ([lon], [lat]). */
    data class Label(
        val massif: Int,
        val level: Int,
        val lon: Double,
        val lat: Double,
    )

    /**
     * The labels of the massifs of [map] with a level in [levels] (1 to 5; a massif without a valid bulletin has no
     * number), on [screen], within [free]; [density] converts dp to px.
     */
    fun place(
        map: MassifMap,
        levels: Map<Int, Int>,
        screen: Screen,
        free: Free,
        density: Float,
    ): List<Label> {
        val step = STEP_DP * density
        if (screen.width <= 0f || screen.height <= 0f || step <= 0f) return emptyList()
        val tl = mercator(screen.topLeft)
        val tr = mercator(screen.topRight)
        val bl = mercator(screen.bottomLeft)
        // The grid is tied to the map, not to the screen: its points are on the map where they were before a slide of
        // the map (the centre moved for the panel of a tool, a small pan), so the number of a massif stays on its place.
        val (originX, originY) = gridOrigin(screen, tl, tr, bl, step)
        val cols = ((screen.width - originX) / step).toInt().coerceAtLeast(1)
        val rows = ((screen.height - originY) / step).toInt().coerceAtLeast(1)
        val lons = IntArray(cols * rows)
        val lats = IntArray(cols * rows)
        var south = Int.MAX_VALUE
        var north = Int.MIN_VALUE
        var west = Int.MAX_VALUE
        var east = Int.MIN_VALUE
        for (r in 0 until rows) {
            val v = (originY + r * step) / screen.height
            for (c in 0 until cols) {
                val u = (originX + c * step) / screen.width
                val mx = tl[0] + (tr[0] - tl[0]) * u + (bl[0] - tl[0]) * v
                val my = tl[1] + (tr[1] - tl[1]) * u + (bl[1] - tl[1]) * v
                val i = r * cols + c
                lons[i] = (mx * MassifMap.MICRO).roundToInt()
                lats[i] = (latitude(my) * MassifMap.MICRO).roundToInt()
                south = minOf(south, lats[i])
                north = maxOf(north, lats[i])
                west = minOf(west, lons[i])
                east = maxOf(east, lons[i])
            }
        }
        val candidates =
            map.massifs.filter { m ->
                (levels[m.number] ?: 0) in 1..MAX_LEVEL &&
                    m.east >= west && m.west <= east && m.north >= south && m.south <= north
            }
        if (candidates.isEmpty()) return emptyList()
        // Zone of each free point: k + 1 for the k-th candidate, 0 outside them or where the screen is covered.
        val zones = IntArray(cols * rows)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val i = r * cols + c
                if (!free.contains((originX + c * step).toFloat(), (originY + r * step).toFloat())) continue
                val k = candidates.indexOfFirst { it.contains(lons[i], lats[i]) }
                zones[i] = k + 1
            }
        }
        val distance = chamfer(zones, cols, rows)
        // The farthest point from the border; among equals (a long massif), the nearest to the middle of its free part.
        val top = IntArray(candidates.size)
        val sumC = DoubleArray(candidates.size)
        val sumR = DoubleArray(candidates.size)
        val count = IntArray(candidates.size)
        for (i in zones.indices) {
            val k = zones[i] - 1
            if (k < 0) continue
            top[k] = maxOf(top[k], distance[i])
            sumC[k] += i % cols
            sumR[k] += i / cols
            count[k]++
        }
        val best = IntArray(candidates.size) { -1 }
        val bestGap = DoubleArray(candidates.size) { Double.MAX_VALUE }
        for (i in zones.indices) {
            val k = zones[i] - 1
            if (k < 0 || distance[i] != top[k]) continue
            val dc = i % cols - sumC[k] / count[k]
            val dr = i / cols - sumR[k] / count[k]
            val gap = dc * dc + dr * dr
            if (gap < bestGap[k]) {
                bestGap[k] = gap
                best[k] = i
            }
        }
        return candidates.mapIndexedNotNull { k, massif ->
            val i = best[k]
            // Chamfer units: 3 for a step; the disc of MIN_RADIUS_DP must fit in the free part of the massif.
            if (i < 0 || distance[i] * STEP_DP / ORTHOGONAL < MIN_RADIUS_DP) return@mapIndexedNotNull null
            Label(
                massif.number,
                levels.getValue(massif.number),
                lons[i] / MassifMap.MICRO,
                lats[i] / MassifMap.MICRO,
            )
        }
    }

    /** [labels] as a GeoJSON FeatureCollection of points with their `level` and `massif`. */
    fun geoJson(labels: List<Label>): String =
        labels.joinToString(",", "{\"type\":\"FeatureCollection\",\"features\":[", "]}") { l ->
            "{\"type\":\"Feature\",\"properties\":{\"level\":${l.level},\"massif\":${l.massif}}," +
                "\"geometry\":{\"type\":\"Point\",\"coordinates\":[${"%.6f".format(java.util.Locale.ROOT, l.lon)}," +
                "${"%.6f".format(java.util.Locale.ROOT, l.lat)}]}}"
        }

    /** No label: the empty collection. */
    const val EMPTY_GEOJSON = "{\"type\":\"FeatureCollection\",\"features\":[]}"

    /**
     * The chamfer distance (3 for a step, 4 for a diagonal) of each point of a zone to the nearest point of another
     * zone, of no zone, or past the edge of the grid; 0 outside the zones.
     */
    internal fun chamfer(
        zones: IntArray,
        cols: Int,
        rows: Int,
    ): IntArray {
        val d = IntArray(zones.size) { if (zones[it] > 0) Int.MAX_VALUE else 0 }

        fun relax(
            i: Int,
            c: Int,
            r: Int,
            weight: Int,
        ) {
            if (c < 0 || c >= cols || r < 0 || r >= rows) {
                d[i] = minOf(d[i], weight)
                return
            }
            val n = r * cols + c
            val from = if (zones[n] != zones[i]) 0 else d[n]
            if (from != Int.MAX_VALUE) d[i] = minOf(d[i], from + weight)
        }
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val i = r * cols + c
                if (zones[i] == 0) continue
                relax(i, c - 1, r, ORTHOGONAL)
                relax(i, c - 1, r - 1, DIAGONAL)
                relax(i, c, r - 1, ORTHOGONAL)
                relax(i, c + 1, r - 1, DIAGONAL)
            }
        }
        for (r in rows - 1 downTo 0) {
            for (c in cols - 1 downTo 0) {
                val i = r * cols + c
                if (zones[i] == 0) continue
                relax(i, c + 1, r, ORTHOGONAL)
                relax(i, c + 1, r + 1, DIAGONAL)
                relax(i, c, r + 1, ORTHOGONAL)
                relax(i, c - 1, r + 1, DIAGONAL)
            }
        }
        return d
    }

    /**
     * The first point of the grid on [screen], in px, between 0 and [step]: where the grid of the whole map, through the
     * Mercator point (0, 0), crosses the screen. The screen is the affine image of its three corners [tl], [tr], [bl].
     */
    private fun gridOrigin(
        screen: Screen,
        tl: DoubleArray,
        tr: DoubleArray,
        bl: DoubleArray,
        step: Float,
    ): Pair<Double, Double> {
        val ax = tr[0] - tl[0]
        val ay = tr[1] - tl[1]
        val bx = bl[0] - tl[0]
        val by = bl[1] - tl[1]
        val det = ax * by - ay * bx
        if (det == 0.0) return step * HALF.toDouble() to step * HALF.toDouble()
        // (u, v) of the Mercator origin: tl + u * (tr - tl) + v * (bl - tl) = 0.
        val u = (-tl[0] * by + tl[1] * bx) / det
        val v = (-ax * tl[1] + ay * tl[0]) / det
        return (u * screen.width).mod(step.toDouble()) to (v * screen.height).mod(step.toDouble())
    }

    /** (longitude, Web Mercator ordinate in degrees) of a (longitude, latitude) point. */
    private fun mercator(point: DoubleArray): DoubleArray =
        doubleArrayOf(point[0], Math.toDegrees(ln(tan(PI / QUARTER + Math.toRadians(point[1]) / 2))))

    private fun latitude(mercatorY: Double): Double = Math.toDegrees(atan(sinh(Math.toRadians(mercatorY))))

    private const val HALF = 0.5f
    private const val QUARTER = 4
    private const val ORTHOGONAL = 3
    private const val DIAGONAL = 4
    private const val MAX_LEVEL = 5
}
