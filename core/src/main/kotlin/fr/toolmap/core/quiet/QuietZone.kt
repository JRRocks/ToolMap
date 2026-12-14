package fr.toolmap.core.quiet

import fr.toolmap.core.datalayer.LonLatBox

/**
 * One ring of a polygon: its points in degrees, `lon, lat, lon, lat, …`, closed or not (the last point is joined to
 * the first).
 */
class Ring(
    val coords: DoubleArray,
) {
    val size: Int get() = coords.size / 2

    fun lon(i: Int): Double = coords[2 * i]

    fun lat(i: Int): Double = coords[2 * i + 1]
}

/** A polygon: its outer ring, then its holes. */
class Polygon(
    val rings: List<Ring>,
)

/** The shape of a zone: one or several polygons (a point of the service is already a polygon of 16 sides). */
class ZoneShape(
    val polygons: List<Polygon>,
) {
    val box: LonLatBox by lazy {
        var w = Double.POSITIVE_INFINITY
        var s = Double.POSITIVE_INFINITY
        var e = Double.NEGATIVE_INFINITY
        var n = Double.NEGATIVE_INFINITY
        for (polygon in polygons) {
            val outer = polygon.rings.firstOrNull() ?: continue
            for (i in 0 until outer.size) {
                w = minOf(w, outer.lon(i))
                e = maxOf(e, outer.lon(i))
                s = minOf(s, outer.lat(i))
                n = maxOf(n, outer.lat(i))
            }
        }
        LonLatBox(w, s, e, n)
    }

    /**
     * Whether the point is inside: in a polygon's outer ring and in none of its holes (even-odd rule on every ring of
     * the polygon, which is the same for valid polygons).
     */
    fun contains(
        lon: Double,
        lat: Double,
    ): Boolean {
        if (!box.contains(lon, lat)) return false
        return polygons.any { polygon ->
            var inside = false
            for (ring in polygon.rings) if (crossesOdd(ring, lon, lat)) inside = !inside
            inside
        }
    }

    private fun crossesOdd(
        ring: Ring,
        lon: Double,
        lat: Double,
    ): Boolean {
        var odd = false
        val n = ring.size
        var j = n - 1
        for (i in 0 until n) {
            val yi = ring.lat(i)
            val yj = ring.lat(j)
            if ((yi > lat) != (yj > lat)) {
                val x = ring.lon(j) + (lat - yj) / (yi - yj) * (ring.lon(i) - ring.lon(j))
                if (lon < x) odd = !odd
            }
            j = i
        }
        return odd
    }
}

/**
 * A quiet zone for wildlife from Biodiv'Sports (P41.13, spec § 5.1): a species (or a regulated area when
 * [speciesId] is `null`), the months it must be left in peace, the practices concerned, its recommendations and its shape.
 */
class QuietZone(
    val id: Long,
    /** The species or the regulated area (« Tétras-lyre », « Réserve naturelle … »). */
    val name: String,
    /** The recommendations, as plain text (the service sends HTML). */
    val description: String,
    /** The 12 months, January first: bit `m - 1` set when month `m` is in the period. */
    val months: Int,
    /** Ids of the practices concerned (1 terrestre, 2 vertical, 3 aérien, 4 équipement…). */
    val practices: List<Int>,
    val speciesId: Long?,
    /** The structure that entered the zone, when the service gives its name. */
    val structure: String?,
    /** The page of the species or of the zone on the web. */
    val infoUrl: String?,
    /** The date of the last change of the zone, `AAAA-MM-JJ`, when given. */
    val updated: String?,
    /** The names of the rules of a regulated area. */
    val rules: List<String>,
    val shape: ZoneShape,
) {
    /** A rule, not a recommendation (arrêté de protection de biotope, réserve naturelle…): always drawn (§ 5.2). */
    val isRegulatory: Boolean get() = speciesId == null

    /** Whether month [month] (1 to 12) is in the period. */
    fun inForce(month: Int): Boolean = QuietPeriod.contains(months, month)

    /** Whether the zone concerns one of [practices] ([practices] empty: « Toutes »). */
    fun concerns(practices: Set<Int>): Boolean = practices.isEmpty() || this.practices.any { it in practices }
}

/** The periods of the zones: twelve months in a mask, a period across the year (December to June) included. */
object QuietPeriod {
    const val ALL_MONTHS = 0xFFF

    fun contains(
        months: Int,
        month: Int,
    ): Boolean = month in 1..MONTHS && (months shr (month - 1)) and 1 == 1

    /** The mask of twelve booleans, January first; `null` when there are not twelve. */
    fun maskOf(flags: List<Boolean>): Int? {
        if (flags.size != MONTHS) return null
        return flags.foldIndexed(0) { i, mask, on -> if (on) mask or (1 shl i) else mask }
    }

    /**
     * The months of the period as runs of following months, a run across the year joined (December to June is one
     * run, 12 to 6); the whole year is 1 to 12; an empty period has none.
     */
    fun runs(months: Int): List<MonthRun> {
        val mask = months and ALL_MONTHS
        if (mask == 0) return emptyList()
        if (mask == ALL_MONTHS) return listOf(MonthRun(1, MONTHS))
        // Start after a month that is out of the period, so that a run across the year is not cut.
        val start = (1..MONTHS).first { !contains(mask, it) }
        val runs = mutableListOf<MonthRun>()
        var first: Int? = null
        var last = 0
        for (k in 1..MONTHS) {
            val m = (start + k - 1) % MONTHS + 1
            if (contains(mask, m)) {
                if (first == null) first = m
                last = m
            } else if (first != null) {
                runs += MonthRun(first, last)
                first = null
            }
        }
        if (first != null) runs += MonthRun(first, last)
        return runs
    }

    private const val MONTHS = 12
}

/** Following months of a period, [first] to [last] (1 to 12), across the year when [last] < [first]. */
data class MonthRun(
    val first: Int,
    val last: Int,
)

/** How a zone is drawn (spec § 5.2, choice 4 a). */
enum class QuietLook {
    /** In force in the month shown: light green fill, solid outline, dots. */
    ACTIVE,

    /** Out of its period: grey dashed outline, no fill. */
    OTHER_SEASON,

    /** A regulated area: violet outline and hatches, always drawn. */
    RULE,

    /** Not one of the practices kept: not drawn. */
    HIDDEN,
    ;

    companion object {
        /** The look of [zone] in [month] (1 to 12) for the [practices] kept (empty: « Toutes »). */
        fun of(
            zone: QuietZone,
            month: Int,
            practices: Set<Int>,
        ): QuietLook =
            when {
                zone.isRegulatory -> RULE
                !zone.concerns(practices) -> HIDDEN
                zone.inForce(month) -> ACTIVE
                else -> OTHER_SEASON
            }
    }
}

/** Where to go to reach a zone from outside (spec § 5.3): the nearest point of its edge. */
object QuietGeometry {
    private const val METERS_PER_DEGREE = 111_320.0

    /**
     * The point of the edge of [zone] nearest to [lat], [lon] (holes included), as latitude and longitude, or `null`
     * for a zone without an edge. Computed on a local flat projection around the point: good to a few metres over
     * tens of kilometres, which is what the sheet shows.
     */
    fun nearestEdge(
        zone: QuietZone,
        lat: Double,
        lon: Double,
    ): Pair<Double, Double>? {
        val kx = METERS_PER_DEGREE * kotlin.math.cos(Math.toRadians(lat))
        val ky = METERS_PER_DEGREE
        var best = Double.MAX_VALUE
        var bestLat = 0.0
        var bestLon = 0.0
        for (polygon in zone.shape.polygons) {
            for (ring in polygon.rings) {
                val n = ring.size
                if (n < 2) continue
                for (i in 0 until n) {
                    val j = (i + 1) % n
                    val ax = (ring.lon(i) - lon) * kx
                    val ay = (ring.lat(i) - lat) * ky
                    val bx = (ring.lon(j) - lon) * kx
                    val by = (ring.lat(j) - lat) * ky
                    val dx = bx - ax
                    val dy = by - ay
                    val len = dx * dx + dy * dy
                    val t = if (len == 0.0) 0.0 else (-(ax * dx + ay * dy) / len).coerceIn(0.0, 1.0)
                    val px = ax + t * dx
                    val py = ay + t * dy
                    val d = px * px + py * py
                    if (d < best) {
                        best = d
                        bestLon = lon + px / kx
                        bestLat = lat + py / ky
                    }
                }
            }
        }
        return if (best == Double.MAX_VALUE) null else bestLat to bestLon
    }
}
