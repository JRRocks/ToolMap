package fr.toolmap.core.track

import fr.toolmap.core.geo.ZoomMapping
import fr.toolmap.core.layers.LayerZoom

/**
 * When the cones of the photos of a waypoint show on the map (`docs/specs/waypoint-photos.md` § 8, note of Q5): from
 * the zoom « 17 » that the scale says, by the rule of the zoom ranges of the layers, with the mapping of the map.
 */
object PhotoCones {
    /** The displayed zoom from which the cones show (rounded: from 16.5 included). */
    const val MIN_DISPLAY_ZOOM = 17

    /** The camera zoom of MapLibre from which the layer of the cones is drawn, for the map's [mapping]. */
    fun minCameraZoom(mapping: ZoomMapping): Float =
        requireNotNull(LayerZoom.cameraRange(MIN_DISPLAY_ZOOM, null, mapping).minZoom)
}
