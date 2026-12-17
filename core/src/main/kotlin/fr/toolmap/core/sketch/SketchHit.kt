package fr.toolmap.core.sketch

/**
 * Which shape of a sketch a tap of the Forme mode falls on (2026-12-17): a finished shape is chosen again to change its
 * pattern or its colour, a zone converted from a route included.
 */
object SketchHit {
    /**
     * The index in [strokes] of the topmost shape under [point]: inside a zone, or within [reach] map meters of the
     * sides of a line or a zone; `null` when the tap falls on none. Pen strokes are left out.
     */
    fun shapeAt(
        strokes: List<RawStroke>,
        point: XY,
        reach: Double,
    ): Int? {
        for (i in strokes.indices.reversed()) {
            val stroke = strokes[i]
            val shape = stroke.shape ?: continue
            val points = stroke.points
            if (points.isEmpty()) continue
            if (shape.closed && points.size >= MIN_ZONE_POINTS && contains(points, point)) return i
            if (nearSides(points, shape.closed, point, reach + stroke.style.widthMeters / 2)) return i
        }
        return null
    }

    /** Whether [point] lies inside the polygon [ring] (even-odd rule, the ring closes by itself). */
    fun contains(
        ring: List<XY>,
        point: XY,
    ): Boolean {
        var inside = false
        var j = ring.size - 1
        for (i in ring.indices) {
            val a = ring[i]
            val b = ring[j]
            if ((a.y > point.y) != (b.y > point.y) &&
                point.x < (b.x - a.x) * (point.y - a.y) / (b.y - a.y) + a.x
            ) {
                inside = !inside
            }
            j = i
        }
        return inside
    }

    private fun nearSides(
        points: List<XY>,
        closed: Boolean,
        point: XY,
        reach: Double,
    ): Boolean {
        if (points.size == 1) return point.distanceTo(points[0]) <= reach
        val sides = if (closed) points.size else points.size - 1
        for (k in 0 until sides) {
            if (distanceToSegment(point, points[k], points[(k + 1) % points.size]) <= reach) return true
        }
        return false
    }

    private fun distanceToSegment(
        p: XY,
        a: XY,
        b: XY,
    ): Double {
        val dx = b.x - a.x
        val dy = b.y - a.y
        val length2 = dx * dx + dy * dy
        if (length2 == 0.0) return p.distanceTo(a)
        val t = (((p.x - a.x) * dx + (p.y - a.y) * dy) / length2).coerceIn(0.0, 1.0)
        return p.distanceTo(XY(a.x + t * dx, a.y + t * dy))
    }

    private const val MIN_ZONE_POINTS = 3
}
