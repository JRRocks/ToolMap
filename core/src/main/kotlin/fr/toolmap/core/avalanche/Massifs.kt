package fr.toolmap.core.avalanche

import fr.toolmap.core.problem.Problems
import java.io.ByteArrayInputStream
import java.io.IOException
import java.util.Arrays
import java.util.zip.GZIPInputStream
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.sinh

/**
 * One massif of the avalanche bulletins: its [number] (the `id-massif` of the BRA API, and `FR-<nn>` of EAWS) and its
 * contour, as [rings] of points in millionths of a degree (longitude, latitude, longitude… with no closing point).
 * The outer ring of each polygon and its holes are read alike, by the even-odd rule.
 */
class Massif(
    val number: Int,
    val rings: List<IntArray>,
) {
    /** The box of the massif, in millionths of a degree. */
    val west: Int = rings.minOf { ring -> (ring.indices step 2).minOf { ring[it] } }
    val east: Int = rings.maxOf { ring -> (ring.indices step 2).maxOf { ring[it] } }
    val south: Int = rings.minOf { ring -> (1 until ring.size step 2).minOf { ring[it] } }
    val north: Int = rings.maxOf { ring -> (1 until ring.size step 2).maxOf { ring[it] } }

    /** The EAWS region of the massif, « FR-03 ». */
    val region: String get() = "FR-%02d".format(number)

    /**
     * True when the point ([lon], [lat], in millionths of a degree) is in the massif. A point on the line between two
     * massifs belongs to exactly one of them: the crossing rule is half-open (`y1 <= y < y2`), the same for both.
     */
    fun contains(
        lon: Int,
        lat: Int,
    ): Boolean {
        if (lon < west || lon > east || lat < south || lat > north) return false
        var inside = false
        for (ring in rings) {
            val n = ring.size / 2
            var j = n - 1
            for (i in 0 until n) {
                val xi = ring[2 * i].toLong()
                val yi = ring[2 * i + 1].toLong()
                val xj = ring[2 * j].toLong()
                val yj = ring[2 * j + 1].toLong()
                if ((yi > lat) != (yj > lat)) {
                    // x of the edge at lat, compared without division: (x - xi) * (yj - yi) against (xj - xi) * (lat - yi).
                    val left = (lon - xi) * (yj - yi)
                    val right = (xj - xi) * (lat - yi)
                    if (if (yj > yi) left < right else left > right) inside = !inside
                }
                j = i
            }
        }
        return inside
    }

    /**
     * The longitudes (millionths of a degree) where the contour crosses the parallel [lat], written in [out]; their
     * count. The same edges as [contains] counts (half-open in latitude), so a point is inside where an odd number of
     * them lie at or west of it.
     */
    internal fun crossings(
        lat: Int,
        out: DoubleArray,
    ): Int {
        var count = 0
        for (ring in rings) {
            val n = ring.size / 2
            var j = n - 1
            for (i in 0 until n) {
                val xi = ring[2 * i]
                val yi = ring[2 * i + 1]
                val xj = ring[2 * j]
                val yj = ring[2 * j + 1]
                if ((yi > lat) != (yj > lat)) {
                    out[count++] = xi + (lat - yi).toDouble() * (xj - xi) / (yj - yi)
                }
                j = i
            }
        }
        return count
    }

    /**
     * A point well inside the massif, for its number on the map below zoom 12: the centre of the largest square of a
     * 24 × 24 grid over its box that lies in the massif, the farthest from its contour (a concave massif may not hold
     * its centroid).
     */
    fun labelPoint(): Pair<Int, Int> {
        var best: Pair<Int, Int>? = null
        var bestDistance = -1.0
        for (gy in 0 until LABEL_GRID) {
            for (gx in 0 until LABEL_GRID) {
                val lon = west + ((east - west).toLong() * (2 * gx + 1) / (2 * LABEL_GRID)).toInt()
                val lat = south + ((north - south).toLong() * (2 * gy + 1) / (2 * LABEL_GRID)).toInt()
                if (!contains(lon, lat)) continue
                val distance = distanceToContour(lon, lat)
                if (distance > bestDistance) {
                    bestDistance = distance
                    best = lon to lat
                }
            }
        }
        return best ?: (rings[0][0] to rings[0][1])
    }

    /** The distance from the point to the nearest edge, in millionths of a degree (longitudes not scaled: a ranking). */
    private fun distanceToContour(
        lon: Int,
        lat: Int,
    ): Double {
        var best = Double.MAX_VALUE
        for (ring in rings) {
            val n = ring.size / 2
            var j = n - 1
            for (i in 0 until n) {
                best =
                    minOf(best, segmentDistance(lon, lat, ring[2 * j], ring[2 * j + 1], ring[2 * i], ring[2 * i + 1]))
                j = i
            }
        }
        return best
    }

    private fun segmentDistance(
        px: Int,
        py: Int,
        ax: Int,
        ay: Int,
        bx: Int,
        by: Int,
    ): Double {
        val dx = (bx - ax).toDouble()
        val dy = (by - ay).toDouble()
        val length = dx * dx + dy * dy
        val t = if (length == 0.0) 0.0 else (((px - ax) * dx + (py - ay) * dy) / length).coerceIn(0.0, 1.0)
        val cx = ax + t * dx - px
        val cy = ay + t * dy - py
        return Math.sqrt(cx * cx + cy * cy)
    }

    private companion object {
        const val LABEL_GRID = 24
    }
}

/**
 * The massifs of the French bulletins, read once from the resource `massifs-fr.bin` (EAWS regions, CC0 1.0, built by
 * `tools/p41-pente/eaws_massifs.py`; P41.1.7.1, spec § 5.7).
 */
class MassifMap(
    val massifs: List<Massif>,
) {
    private val byNumber = massifs.associateBy { it.number }

    operator fun get(number: Int): Massif? = byNumber[number]

    /** The massif of the point ([lat], [lon] in degrees), or null outside them all. */
    fun massifAt(
        lat: Double,
        lon: Double,
    ): Massif? {
        val x = Math.round(lon * MICRO).toInt()
        val y = Math.round(lat * MICRO).toInt()
        return massifs.firstOrNull { it.contains(x, y) }
    }

    /** The massifs whose box meets the given box (degrees): those a screen or an offline zone may show. */
    fun massifsIn(
        south: Double,
        west: Double,
        north: Double,
        east: Double,
    ): List<Massif> {
        val s = Math.round(south * MICRO).toInt()
        val w = Math.round(west * MICRO).toInt()
        val n = Math.round(north * MICRO).toInt()
        val e = Math.round(east * MICRO).toInt()
        return massifs.filter { it.east >= w && it.west <= e && it.north >= s && it.south <= n }
    }

    /**
     * The massif of each pixel centre of a [size] px Web Mercator tile ([zoom], [x], [y]), as [massifAt] gives it at
     * that centre rounded to the millionth of a degree (the first massif where two overlap): one scan line per pixel
     * row rather than a point test per pixel (P41.1.7.2).
     */
    fun zones(
        zoom: Int,
        x: Int,
        y: Int,
        size: Int,
    ): TileZones {
        val side = size.toDouble() * (1L shl zoom)
        val lons =
            IntArray(size) { i -> Math.round(((x * size + i + 0.5) / side * FULL_TURN - HALF_TURN) * MICRO).toInt() }
        val lats = IntArray(size) { j -> Math.round(latitude((y * size + j + 0.5) / side) * MICRO).toInt() }
        val here =
            massifs.filter { m ->
                m.east >= lons.first() && m.west <= lons.last() && m.north >= lats.last() && m.south <= lats.first()
            }
        val zones = ByteArray(size * size)
        if (here.isEmpty()) return TileZones(here, zones)
        val crossings = DoubleArray(here.maxOf { m -> m.rings.sumOf { it.size / 2 } })
        for (j in 0 until size) {
            val lat = lats[j]
            here.forEachIndexed { k, massif ->
                if (lat < massif.south || lat > massif.north) return@forEachIndexed
                val count = massif.crossings(lat, crossings)
                if (count == 0) return@forEachIndexed
                Arrays.sort(crossings, 0, count)
                // Inside where an odd number of crossings lie at or west of the pixel: the even-odd rule of contains.
                var c = 0
                for (i in 0 until size) {
                    val lon = lons[i]
                    while (c < count && crossings[c] <= lon) c++
                    val at = j * size + i
                    if (c % 2 == 1 && zones[at].toInt() == 0) zones[at] = (k + 1).toByte()
                }
            }
        }
        return TileZones(here, zones)
    }

    companion object {
        const val MICRO = 1_000_000.0
        private const val FULL_TURN = 360.0
        private const val HALF_TURN = 180.0

        /** The latitude (degrees) of the Web Mercator row at [fy] (0 at the top of the world, 1 at the bottom). */
        private fun latitude(fy: Double): Double = Math.toDegrees(atan(sinh(PI * (1 - 2 * fy))))

        private const val RESOURCE = "/massifs-fr.bin"
        private val MAGIC = "TMMS".toByteArray(Charsets.US_ASCII)

        /** The massifs of France, read once. */
        val FRANCE: MassifMap by lazy {
            val bytes =
                MassifMap::class.java.getResourceAsStream(RESOURCE)?.use { it.readBytes() }
                    ?: error("Missing resource $RESOURCE")
            read(bytes)
        }

        /** Reads the format of `eaws_massifs.py`; a damaged file gives no massif, and is reported (it ships in the APK). */
        fun read(gzipped: ByteArray): MassifMap =
            try {
                parse(GZIPInputStream(ByteArrayInputStream(gzipped)).use { it.readBytes() })
            } catch (e: IOException) {
                Problems.report("avalanche.massifs.read", e)
                MassifMap(emptyList())
            }

        private fun parse(bytes: ByteArray): MassifMap {
            val input = Varints(bytes)
            if (!bytes.copyOfRange(0, MAGIC.size).contentEquals(MAGIC) || bytes[MAGIC.size] != VERSION) {
                throw IOException("Not a massif file")
            }
            input.at = MAGIC.size + 1
            val massifs =
                List(input.next()) {
                    val number = input.next()
                    val rings = mutableListOf<IntArray>()
                    repeat(input.next()) {
                        repeat(input.next()) {
                            val count = input.next()
                            val ring = IntArray(2 * count)
                            var x = 0
                            var y = 0
                            for (i in 0 until count) {
                                x += input.nextSigned()
                                y += input.nextSigned()
                                ring[2 * i] = x
                                ring[2 * i + 1] = y
                            }
                            if (count < 3) throw IOException("Ring of $count points")
                            rings += ring
                        }
                    }
                    Massif(number, rings)
                }
            return MassifMap(massifs)
        }

        private const val VERSION: Byte = 1
    }

    /** Reads the varints of the file; a file cut short throws. */
    private class Varints(
        private val bytes: ByteArray,
    ) {
        var at = 0

        fun next(): Int {
            var value = 0L
            var shift = 0
            while (true) {
                if (at >= bytes.size) throw IOException("Massif file cut short")
                val b = bytes[at++].toInt() and 0xFF
                value = value or ((b and 0x7F).toLong() shl shift)
                if (b and 0x80 == 0) break
                shift += 7
                if (shift > 63) throw IOException("Varint too long")
            }
            return value.toInt()
        }

        fun nextSigned(): Int {
            val raw = next().toLong() and 0xFFFFFFFFL
            return ((raw ushr 1) xor -(raw and 1)).toInt()
        }
    }
}

/** The massifs that meet a map tile, and the zone of each pixel: 0 outside them, else 1 + its massif's index. */
class TileZones(
    val massifs: List<Massif>,
    val zones: ByteArray,
)
