package fr.toolmap.core.track

import kotlin.math.max
import kotlin.math.pow

/**
 * « Taille pleine jusqu'au zoom » of a waypoint icon (2026-12-18): at and above that zoom the icon keeps its full size;
 * below it, the icon shrinks a little more at each zoom level out, down to [MIN_FACTOR].
 *
 * A setting is `null` (« Hériter »: the folder's, then its parent's...), [NEVER] (full size at every zoom, as before) or
 * a zoom of [ZOOMS]. Nothing set anywhere is [NEVER]: the icons look as they always did.
 */
object IconZoom {
    /** The icon never shrinks. */
    const val NEVER: Int = 0

    /** The zooms offered. */
    val ZOOMS: IntRange = 5..18

    /** Zoom levels of the map the scale is computed for; MapLibre interpolates linearly in between. */
    val MAP_ZOOMS: IntRange = 0..22

    /** Zoom levels out to halve the icon. */
    const val HALVING_LEVELS: Double = 2.0

    /** The smallest the icon gets, a fraction of its full size: still a dot to tap. */
    const val MIN_FACTOR: Double = 0.3

    /**
     * The setting in force: the waypoint's own, else the first one set along [folders] (the waypoint's folder first,
     * then its parents), else [NEVER]. A value the app does not offer (a database restored from elsewhere) counts as
     * « Hériter », as on the map, whose expression only knows [ZOOMS] (P41 battery, 2026-12-20: a folder at 99 hid its
     * parent's setting, and the map drew full size a point whose `fz` was 3).
     */
    fun resolve(
        own: Int?,
        folders: List<Int?>,
    ): Int = sanitize(own) ?: folders.firstNotNullOfOrNull { sanitize(it) } ?: NEVER

    /** The size of the icon at [zoom], a fraction of its full size, for the setting [fullSizeZoom]. */
    fun factor(
        zoom: Double,
        fullSizeZoom: Int,
    ): Double {
        if (fullSizeZoom <= NEVER || zoom >= fullSizeZoom) return 1.0
        return max(MIN_FACTOR, 2.0.pow((zoom - fullSizeZoom) / HALVING_LEVELS))
    }

    /** A value read from a file or a backup, brought back into what the app offers; anything else is `null`. */
    fun sanitize(value: Int?): Int? = value?.takeIf { it == NEVER || it in ZOOMS }
}
