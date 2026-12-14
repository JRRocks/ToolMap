package fr.toolmap.core.sortie

import fr.toolmap.core.alert.FollowStatus
import fr.toolmap.core.track.TrackPoint

/**
 * The way back by the same path (P41.7, docs/specs/sortie.md § 3.2), the one « Retour au départ » follows: the parts of
 * the track end to end (the straight line over a gap of the GPS or a pause is walked too), recorded until
 * [untilMillis] when given, its dead ends left out ([SpurCutter]). The Position menu, the turnaround time and
 * « Confier ma sortie » measure this same line, so that they all give one distance for one way back.
 */
object ReturnWay {
    fun points(
        segments: List<List<TrackPoint>>,
        untilMillis: Long? = null,
    ): List<TrackPoint> {
        val all = segments.flatten()
        val until = untilMillis ?: return SpurCutter.cut(all)
        // The recording grows at its end: keep up to the last point recorded by then (an untimed point in between
        // stays where it is).
        val last = all.indexOfLast { it.timeMillis != null && it.timeMillis <= until }
        return SpurCutter.cut(all.subList(0, last + 1))
    }

    /** The length, climb and descent of [points] as walked out (reverse it for the way back). */
    fun leg(segments: List<List<TrackPoint>>): Leg = Leg.of(points(segments))
}

/** « Vers le départ · 319 m · 5 min » of the Position menu: the way back, or what is left of it while it is followed. */
object ReturnLeft {
    /** Below this, there is no way back to speak of (spec § 3.1). */
    const val MIN_METERS = 50.0

    /**
     * [way] as walked out ([fr.toolmap.core.record.LiveStats] give it, reverse it to walk back); with [following], the
     * metres left along the line followed (its climbs in proportion); `null` under [MIN_METERS] before the way back.
     */
    fun of(
        way: Leg,
        following: FollowStatus?,
    ): Leg? {
        if (following == null) return way.takeIf { it.meters >= MIN_METERS }
        val left = following.remainingMeters.coerceAtLeast(0.0)
        val f = if (way.meters > 0) (left / way.meters).coerceAtMost(1.0) else 0.0
        return Leg(left, way.ascent * f, way.descent * f)
    }
}
