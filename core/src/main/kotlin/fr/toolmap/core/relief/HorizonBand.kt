package fr.toolmap.core.relief

import fr.toolmap.core.sun.Sun
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** A point of the band, in pixels from its top left corner. */
data class BandPoint(
    val x: Float,
    val y: Float,
)

/** A piece of the sun's path, lit (solid line) or hidden by a ridge (dotted line), drawn as one stroke. */
class BandStroke(
    val lit: Boolean,
    val points: List<BandPoint>,
)

/** A mark of the sun every two hours: [hour] of the day (local), lit or hidden, and where its text goes. */
class BandMark(
    val hour: Int,
    val lit: Boolean,
    val at: BandPoint,
    /** Top left corner of the text, or `null` when it fits nowhere. */
    val label: BandPoint?,
    /** The text is over the relief (written light there, as the labels of the lines). */
    val overGround: Boolean = false,
)

/** A text under or in the band: a direction (« S ») or the height of a line (« 30° »). */
class BandText(
    val text: String,
    val at: BandPoint,
    /** Written over the relief (a light text), not over the sky. */
    val overGround: Boolean = false,
)

/**
 * The horizon band of the point sheet (P41.4.5, `docs/specs/relief-soleil-vue.md` § 5, aperçus 9 and 15): the horizon
 * of the point unrolled from east to west through the south, the sun's path of the day over it, a mark every two hours,
 * a line every 10°, the directions every 45° under it. Everything is laid out here in pixels; the screen only draws.
 */
class HorizonBand(
    val widthPx: Float,
    val heightPx: Float,
    val fromAzimuthDeg: Double,
    val toAzimuthDeg: Double,
    val bottomDeg: Double,
    val topDeg: Double,
    /** The horizon as a closed polygon down to the bottom of the band. */
    val horizon: List<BandPoint>,
    val strokes: List<BandStroke>,
    val marks: List<BandMark>,
    /** Lines of height, every 10°: their y. */
    val lines: List<Float>,
    /** Heights written on their line (not cut by an edge, not under the relief). */
    val lineLabels: List<BandText>,
    /** Directions written under the band: x of their centre. */
    val directions: List<BandText>,
) {
    fun x(azimuthDeg: Double): Float =
        ((azimuthDeg - fromAzimuthDeg) / (toAzimuthDeg - fromAzimuthDeg) * widthPx).toFloat()

    fun y(elevationDeg: Double): Float = ((topDeg - elevationDeg) / (topDeg - bottomDeg) * heightPx).toFloat()

    companion object {
        const val MIN_FROM_DEG = 95.0
        const val MIN_TO_DEG = 265.0
        const val MARGIN_DEG = 10.0
        const val MIN_TOP_DEG = 30.0
        const val TOP_ROOM_DEG = 6.0
        const val TOP_EDGE_DEG = 3.0
        const val LINE_STEP_DEG = 10.0
        const val DIRECTION_EDGE_DEG = 4.0
        const val PATH_STEP_MS = 60_000L
        const val MARK_HOURS = 2

        // Clearances of a text, in dp (§ 5).
        const val CLEAR_SOLID_DP = 3.5f
        const val CLEAR_DOTTED_DP = 2.5f
        const val CLEAR_MARK_DP = 4.5f

        /** The room on each side of a scale label that an hour label keeps clear of. */
        const val LINE_LABEL_SIDE_DP = 12f

        // The letters of the application, as `Navigation` (Soleil 19 a, chosen on 2026-12-15).
        private val DIRECTIONS = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")

        /**
         * Lays out the band of [horizon] for the day [dayStartMs]..[dayEndMs] at ([lat], [lon]). [lit] says whether the
         * point has direct sun at an instant; [hourOf] gives the local hour of an instant (time zone of the phone);
         * [textSize] measures a text in pixels; [density] turns dp into pixels.
         */
        fun layout(
            horizon: Horizon,
            lat: Double,
            lon: Double,
            dayStartMs: Long,
            dayEndMs: Long,
            widthPx: Float,
            heightPx: Float,
            density: Float,
            lit: (Long) -> Boolean,
            hourOf: (Long) -> Double,
            textSize: (String) -> Pair<Float, Float>,
            directionNames: List<String> = DIRECTIONS,
        ): HorizonBand {
            // The path of the sun while it is above the bottom of any reasonable band (its upper limb over −2°).
            data class Sample(
                val t: Long,
                val az: Double,
                val el: Double,
                val lit: Boolean,
            )
            val samples = ArrayList<Sample>()
            var t = dayStartMs
            while (t <= dayEndMs) {
                val p = Sun.position(t, lat, lon)
                if (p.elevationDeg > -2.0) samples += Sample(t, p.azimuthDeg, p.elevationDeg, lit(t))
                t += PATH_STEP_MS
            }
            val up = samples.filter { it.el > -TerrainSun.UPPER_LIMB_DEG }
            var from = MIN_FROM_DEG
            var to = MIN_TO_DEG
            if (up.isNotEmpty()) {
                from = min(from, up.minOf { it.az } - MARGIN_DEG)
                to = max(to, up.maxOf { it.az } + MARGIN_DEG)
            }
            from = max(0.0, from)
            to = min(360.0, to)
            var highest = Double.NEGATIVE_INFINITY
            var lowest = Double.POSITIVE_INFINITY
            var az = from
            while (az <= to) {
                val a = horizon.angleAt(az)
                if (a > -90.0) {
                    highest = max(highest, a)
                    lowest = min(lowest, a)
                }
                az += horizon.stepDeg
            }
            val noon = up.maxOfOrNull { it.el } ?: 0.0
            // Room above the ridges and the sun (essai du 2026-12-13: the top touched the edge); « 30° » stays under
            // the top edge, as in aperçu 9.
            val top = maxOf(MIN_TOP_DEG + TOP_EDGE_DEG, highest + TOP_ROOM_DEG, noon + TOP_ROOM_DEG)
            val bottom = if (lowest.isFinite()) min(0.0, floor(lowest) - 1.0) else 0.0
            val xOf = { a: Double -> ((a - from) / (to - from) * widthPx).toFloat() }
            val yOf = { e: Double -> ((top - e) / (top - bottom) * heightPx).toFloat() }

            val ground = ArrayList<BandPoint>()
            ground += BandPoint(0f, heightPx)
            az = from
            while (az <= to + 1e-9) {
                val a = horizon.angleAt(az).coerceAtLeast(bottom)
                ground += BandPoint(xOf(az), yOf(a).coerceIn(0f, heightPx))
                az += horizon.stepDeg
            }
            ground += BandPoint(widthPx, heightPx)

            // One stroke per lit or hidden piece, cut at the edges of the band.
            val strokes = ArrayList<BandStroke>()
            var current = ArrayList<BandPoint>()
            var currentLit: Boolean? = null
            for (s in samples) {
                val inside = s.az in from..to && s.el >= bottom
                if (!inside || s.lit != currentLit) {
                    if (current.size >= 2 && currentLit != null) strokes += BandStroke(currentLit, current)
                    val keep = current.lastOrNull()
                    current = ArrayList()
                    // The pieces join: a new piece starts where the last one ended.
                    if (inside && keep != null && currentLit != null) current += keep
                    currentLit = if (inside) s.lit else null
                }
                if (inside) current += BandPoint(xOf(s.az), yOf(s.el))
            }
            if (current.size >= 2 && currentLit != null) strokes += BandStroke(currentLit, current)

            val solid = strokes.filter { it.lit }.flatMap { it.points }
            val dotted = strokes.filter { !it.lit }.flatMap { it.points }
            val marksAt = ArrayList<Triple<Int, Boolean, BandPoint>>()
            for (s in samples) {
                val h = hourOf(s.t)
                val whole = h.roundToInt()
                if (abs(h - whole) * 60.0 < 0.5 && whole % MARK_HOURS == 0 && s.az in from..to && s.el >= bottom) {
                    if (marksAt.none { it.first == whole }) {
                        marksAt +=
                            Triple(whole, s.lit, BandPoint(xOf(s.az), yOf(s.el)))
                    }
                }
            }

            val lines = ArrayList<Float>()
            val lineLabels = ArrayList<BandText>()
            val taken = ArrayList<FloatArray>()
            var e = ceil(bottom / LINE_STEP_DEG) * LINE_STEP_DEG
            while (e <= top) {
                if (e > bottom) {
                    val y = yOf(e)
                    lines += y
                    val text = "${e.roundToInt()}°"
                    val (w, h) = textSize(text)
                    val pad = 3f * density
                    val box = floatArrayOf(pad, y - h / 2, pad + w, y + h / 2)
                    // Not cut by an edge; over the relief it is written light (essai du 2026-12-13: the lines of
                    // 10° to 40° were all hidden under high ridges).
                    val groundAt = { x: Float ->
                        yOf(horizon.angleAt(from + (x / widthPx) * (to - from)).coerceAtLeast(bottom))
                    }
                    if (box[1] >= 0f && box[3] <= heightPx) {
                        // Light only when the whole text is over the relief; astride a ridge it stays dark (fifth
                        // essai: the upper half of « 40° », white on the light sky).
                        val overGround =
                            box[1] >= maxOf(groundAt(box[0]), groundAt((box[0] + box[2]) / 2), groundAt(box[2]))
                        lineLabels += BandText(text, BandPoint(box[0], box[1]), overGround)
                        // A little room around it, so that an hour does not touch it (essai du 2026-12-13: « 8 h »
                        // against « 30° »).
                        // Wider on the sides (second essai: « 8 h » still 8 px from « 30° » on the same line).
                        val room = CLEAR_MARK_DP * density
                        val side = LINE_LABEL_SIDE_DP * density
                        val roomy = floatArrayOf(box[0] - side, box[1] - room, box[2] + side, box[3] + room)
                        // Every label of a line stays (third essai, summer: 40° to 10° gone); the hours make room.
                        taken += roomy
                    }
                }
                e += LINE_STEP_DEG
            }

            val marks = ArrayList<BandMark>()
            val points = marksAt.map { it.third }
            for ((hour, isLit, at) in marksAt) {
                val text = "$hour h"
                val (w, h) = textSize(text)
                val candidates =
                    listOf(5f, 9f).flatMap { g ->
                        val gap = g * density
                        listOf(
                            floatArrayOf(at.x - w / 2, at.y - gap - h),
                            floatArrayOf(at.x - w / 2, at.y + gap),
                            floatArrayOf(at.x + gap, at.y - h / 2),
                            floatArrayOf(at.x - gap - w, at.y - h / 2),
                            floatArrayOf(at.x + gap, at.y - gap - h),
                            floatArrayOf(at.x - gap - w, at.y - gap - h),
                            floatArrayOf(at.x + gap, at.y + gap),
                            floatArrayOf(at.x - gap - w, at.y + gap),
                        )
                    }
                val chosen =
                    candidates.firstOrNull { (left, topY) ->
                        val box = floatArrayOf(left, topY, left + w, topY + h)
                        box[0] >= 0f && box[1] >= 0f && box[2] <= widthPx && box[3] <= heightPx &&
                            clear(box, solid, CLEAR_SOLID_DP * density) &&
                            clear(box, dotted, CLEAR_DOTTED_DP * density) &&
                            clear(box, points, CLEAR_MARK_DP * density) &&
                            taken.none { overlaps(it, box) }
                    }
                val label = chosen?.let { BandPoint(it[0], it[1]) }
                chosen?.let { taken += floatArrayOf(it[0], it[1], it[0] + w, it[1] + h) }
                // Light only when the whole text is over the relief: astride a ridge it stays dark.
                val groundAt = { x: Float -> yOf(horizon.angleAt(from + (x / widthPx) * (to - from))) }
                val onGround =
                    chosen != null &&
                        chosen[1] >= maxOf(groundAt(chosen[0]), groundAt(chosen[0] + w / 2), groundAt(chosen[0] + w))
                marks += BandMark(hour, isLit, at, label, onGround)
            }

            val directions = ArrayList<BandText>()
            for (i in 0 until 8) {
                val a = i * 45.0
                if (a - from > DIRECTION_EDGE_DEG && to - a > DIRECTION_EDGE_DEG) {
                    directions += BandText(directionNames[i], BandPoint(xOf(a), heightPx))
                }
            }
            return HorizonBand(
                widthPx,
                heightPx,
                from,
                to,
                bottom,
                top,
                ground,
                strokes,
                marks,
                lines,
                lineLabels,
                directions,
            )
        }

        /** Whether no point of [path] comes nearer than [clearance] to [box] (left, top, right, bottom). */
        internal fun clear(
            box: FloatArray,
            path: List<BandPoint>,
            clearance: Float,
        ): Boolean =
            path.none { p ->
                val dx = max(max(box[0] - p.x, 0f), p.x - box[2])
                val dy = max(max(box[1] - p.y, 0f), p.y - box[3])
                hypot(dx, dy) < clearance
            }

        private fun overlaps(
            a: FloatArray,
            b: FloatArray,
        ): Boolean = a[0] < b[2] && b[0] < a[2] && a[1] < b[3] && b[1] < a[3]
    }
}
