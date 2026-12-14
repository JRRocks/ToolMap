package fr.toolmap.core.relief

import fr.toolmap.core.sun.Sun

/** A span of direct sun, epoch milliseconds. */
data class SunInterval(
    val startMs: Long,
    val endMs: Long,
) {
    val durationMs: Long get() = endMs - startMs
}

/**
 * The last direct sun of a point ([atMs], `null` when the sun never reaches it in the span asked), and whether the
 * horizon was complete in the directions where the sun goes from then (from the start when it never shines) to its
 * setting: when it is not, the true last sun may be earlier, never later (spec § 11.1).
 */
data class LastSun(
    val atMs: Long?,
    val horizonComplete: Boolean,
)

/**
 * The sun behind the ridges (P41.4.2, `docs/specs/relief-soleil-vue.md` § 5): a point is in direct sun when the upper
 * limb of the sun (centre + [UPPER_LIMB_DEG]) is above its horizon in the sun's direction. The span is sampled every
 * minute, then each change is refined by bisection to [PRECISION_MS].
 */
object TerrainSun {
    const val UPPER_LIMB_DEG = 0.266
    const val STEP_MS = 60_000L
    const val PRECISION_MS = 5_000L

    fun isLit(
        horizon: Horizon,
        lat: Double,
        lon: Double,
        atMs: Long,
    ): Boolean {
        val p = Sun.position(atMs, lat, lon)
        return p.elevationDeg + UPPER_LIMB_DEG > horizon.angleAt(p.azimuthDeg)
    }

    /** The intervals of direct sun between [fromMs] and [toMs]: the sun may come back through a gap. */
    fun directSun(
        horizon: Horizon,
        lat: Double,
        lon: Double,
        fromMs: Long,
        toMs: Long,
    ): List<SunInterval> {
        val out = ArrayList<SunInterval>()
        var previous = isLit(horizon, lat, lon, fromMs)
        var start: Long? = if (previous) fromMs else null
        var t = fromMs
        while (t < toMs) {
            val next = minOf(t + STEP_MS, toMs)
            val lit = isLit(horizon, lat, lon, next)
            if (lit != previous) {
                var lo = t
                var hi = next
                while (hi - lo > PRECISION_MS) {
                    val mid = (lo + hi) / 2
                    if (isLit(horizon, lat, lon, mid) == previous) lo = mid else hi = mid
                }
                val edge = (lo + hi) / 2
                if (lit) {
                    start = edge
                } else {
                    out += SunInterval(start ?: fromMs, edge)
                    start = null
                }
                previous = lit
            }
            t = next
        }
        if (start != null) out += SunInterval(start, toMs)
        return out
    }

    fun firstDirectSun(
        horizon: Horizon,
        lat: Double,
        lon: Double,
        fromMs: Long,
        toMs: Long,
    ): Long? = directSun(horizon, lat, lon, fromMs, toMs).firstOrNull()?.startMs

    fun lastDirectSun(
        horizon: Horizon,
        lat: Double,
        lon: Double,
        fromMs: Long,
        toMs: Long,
    ): LastSun {
        val last = directSun(horizon, lat, lon, fromMs, toMs).lastOrNull()?.endMs
        // Directions the sun goes through from then until it is below the lowest horizon of all.
        val lowest = maxOf(horizon.anglesDeg.minOrNull() ?: -90.0, horizon.floorDeg)
        var complete = true
        var t = last ?: fromMs
        while (t <= toMs) {
            val p = Sun.position(t, lat, lon)
            // Below every horizon, a direction cannot matter.
            if (p.elevationDeg + UPPER_LIMB_DEG > lowest && !horizon.completeAt(p.azimuthDeg)) {
                complete = false
                break
            }
            t += STEP_MS
        }
        return LastSun(last, complete)
    }
}
