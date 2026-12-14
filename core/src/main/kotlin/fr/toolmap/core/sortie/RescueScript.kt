package fr.toolmap.core.sortie

import fr.toolmap.core.geo.CoordinateFormat
import fr.toolmap.core.record.TrackActivity
import java.util.Locale

/** What the watcher's phone knows of an outing, to write « Quoi dire au 112 ». A field left `null` is omitted. */
data class RescueFacts(
    val persons: Int? = null,
    val activity: TrackActivity? = null,
    /** « 17:00 », in the watcher's local time. */
    val returnAt: String,
    /** Where the walker meant to come back, as a place: « au parking des Granges, à Chamonix ». */
    val startPlace: String? = null,
    /** The start point, written when no [startPlace] names it. */
    val startLat: Double? = null,
    val startLon: Double? = null,
    /** The last position received: its time (« 16:42 »), place and elevation. */
    val lastAt: String? = null,
    val lastLat: Double? = null,
    val lastLon: Double? = null,
    val lastEle: Double? = null,
    /** The objective (« la Pointe de la Combe ») and whether the way back is the same. */
    val target: String? = null,
    val sameWayBack: Boolean = false,
    /** The way, as a phrase that follows the objective (« par le Lac Vert »). */
    val way: String? = null,
    val vehicle: String? = null,
    val equipment: String? = null,
)

/**
 * The text the watcher reads to the emergency number (docs/specs/sortie.md § 4.4, image 25). Coordinates are
 * written as decimal degrees then degrees, minutes, seconds, whatever format ToolMap shows: what the rescuers ask
 * for most. Each coordinate stays on one line (no-break spaces inside, a break only after the comma between the
 * latitude and the longitude), so that it is read in one go.
 */
object RescueScript {
    private const val NBSP = ' '

    fun write(f: RescueFacts): String {
        val plural = (f.persons ?: 1) > 1
        val they = if (plural) "Elles" else "Elle"
        val out = ArrayList<String>()
        val who =
            when (val n = f.persons) {
                null, 1 -> "Une personne seule n'est pas rentrée"
                else -> "${count(n)} personnes ne sont pas rentrées"
            }
        out += "$who ${outing(f.activity)}."
        val must = if (plural) "devaient" else "devait"
        out += "$they $must être de retour à ${f.returnAt}${f.startPlace?.let { " $it" }.orEmpty()}."
        // Named or not, the start keeps its coordinates: a name from the walker's own waypoints may mean nothing to the
        // rescuers (the start named by a waypoint, user's answer of 2026-12-14).
        if (f.startLat != null && f.startLon != null) {
            out += "${if (plural) "Leur" else "Son"} point de départ : ${both(f.startLat, f.startLon)}."
        }
        if (f.lastLat != null && f.lastLon != null) {
            val at = f.lastAt?.let { ", à $it" }.orEmpty()
            val ele = f.lastEle?.let { ", altitude ${Math.round(it)} m" }.orEmpty()
            out += "${if (plural) "Leur" else "Sa"} dernière position connue$at : ${both(f.lastLat, f.lastLon)}$ele."
        }
        if (f.target != null) {
            val went = if (plural) "allaient" else "allait"
            val parts =
                listOf("$they $went vers ${f.target}") +
                    listOfNotNull("retour par le même chemin".takeIf { f.sameWayBack }, f.way)
            out += parts.joinToString(", ") + "."
        }
        f.vehicle?.let { out += sentence(it) }
        f.equipment?.let { out += "Équipement : $it." }
        return out.joinToString(" ")
    }

    /** `45.92824, 6.87491, soit 45° 55' 41.7" N, 6° 52' 29.7" E`. */
    fun both(
        lat: Double,
        lon: Double,
    ): String {
        val decimal = unbroken(CoordinateFormat.decimalDegrees(lat, lon))
        val dms = unbroken(CoordinateFormat.degreesMinutesSeconds(lat, lon))
        return "$decimal, soit $dms"
    }

    private fun unbroken(coordinates: String) = coordinates.split(", ").joinToString(", ") { it.replace(' ', NBSP) }

    private fun outing(activity: TrackActivity?): String =
        when (activity) {
            TrackActivity.HIKE, TrackActivity.WALK, null -> "d'une randonnée"
            TrackActivity.SNOWSHOE -> "d'une sortie en raquettes"
            TrackActivity.SKIMO -> "d'une sortie à ski de randonnée"
            TrackActivity.RUN, TrackActivity.TRAIL_RUN -> "d'une course à pied"
            else -> "d'une sortie"
        }

    private fun count(n: Int): String =
        when (n) {
            2 -> "Deux"
            3 -> "Trois"
            4 -> "Quatre"
            5 -> "Cinq"
            else -> n.toString()
        }

    private fun sentence(text: String): String {
        val t = text.trim().trimEnd('.')
        return t.replaceFirstChar { it.titlecase(Locale.FRENCH) } + "."
    }
}
