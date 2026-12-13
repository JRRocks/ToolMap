package fr.toolmap.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.toolmap.R
import fr.toolmap.core.geo.ZoomMapping
import fr.toolmap.core.track.BearingQuality
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.PhotoCones
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.core.track.WaypointSymbols
import fr.toolmap.data.tracks.WaypointEntity
import fr.toolmap.maps.HelpDialog
import fr.toolmap.photos.PhotoDirectionPanel
import fr.toolmap.photos.PhotoHeading
import fr.toolmap.photos.PhotoHeadingSensor
import fr.toolmap.photos.PhotosViewModel
import fr.toolmap.photos.shownPhotoIndex

/**
 * « Direction de la photo » on the map (`docs/specs/waypoint-photos.md` § 5, Q20 A): the map centred on the place of
 * the shot, saying 17 at least; the cone of [photo] following the compass, drawn at every zoom; the panel at the bottom
 * and its help. ✕ and Back keep the photo without a bearing (the caller's Back handler).
 */
@Composable
internal fun PhotoDirectionTool(
    photo: WaypointPhoto,
    waypoints: List<WaypointEntity>?,
    controller: MapController,
    mapping: ZoomMapping,
    photos: PhotosViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val waypoint = waypoints?.firstOrNull { it.id == photo.waypointId }
    LaunchedEffect(photo.id, waypoints != null && waypoint == null) {
        // The waypoint went while its photo waited: nothing to aim at.
        if (waypoints != null && waypoint == null) photos.closeDirection(photo)
    }
    if (waypoint == null) return
    val lat = photo.originLat ?: waypoint.lat
    val lon = photo.originLon ?: waypoint.lon
    val heading by produceState<PhotoHeading?>(null, photo.id) {
        PhotoHeadingSensor(context).headings(NorthOffsets.declinationDegrees(lat, lon)).collect { value = it }
    }
    LaunchedEffect(photo.id) {
        controller.flyTo(lat, lon, maxOf(controller.liveCamera.zoom, mapping.toCameraZoom(CONE_SHOWN_ZOOM)))
    }
    val bearing = heading?.bearingDeg
    val cone =
        bearing?.let {
            PhotoCone(
                waypointLat = waypoint.lat,
                waypointLon = waypoint.lon,
                originLat = lat,
                originLon = lon,
                bearingDeg = it,
                fovDeg = photo.fovDeg ?: WaypointPhoto.DEFAULT_FOV_DEG,
                colorArgb = WaypointSymbols.colorOf(waypoint.sym),
                originShown = Geodesy.distance(lat, lon, waypoint.lat, waypoint.lon) > PhotoCone.ORIGIN_SHOWN_METERS,
            )
        }
    LaunchedEffect(cone) { controller.showPhotoTool(cone) }
    DisposableEffect(Unit) { onDispose { controller.showPhotoTool(null) } }
    var help by remember { mutableStateOf(false) }
    PhotoDirectionPanel(
        photo = photo,
        bearingDeg = bearing,
        onKeep = {
            heading?.let {
                photos.keepDirection(
                    photo,
                    it.bearingDeg,
                    if (it.rough) BearingQuality.AIMED_ROUGH else BearingQuality.AIMED,
                )
            }
        },
        onClose = { photos.closeDirection(photo) },
        onHelp = { help = true },
        modifier = modifier,
    )
    if (help) {
        HelpDialog(
            stringResource(R.string.photo_direction_help),
            title = stringResource(R.string.photo_direction_title),
        ) { help = false }
    }
}

/**
 * The photos of the waypoints on the map (§ 8, P41.14.4): the pastille of each waypoint that has photos, and the cones
 * of the waypoint whose sheet is open ([waypointId] and its [waypointPhotos]), from the zoom 17; the photo shown first
 * darker. Nothing of the sheet's cones while « Direction de la photo » is open ([toolOpen]).
 */
@Composable
internal fun PhotoMapLayers(
    controller: MapController,
    mapping: ZoomMapping,
    photos: PhotosViewModel,
    waypoints: List<WaypointEntity>?,
    waypointId: Long?,
    waypointPhotos: List<WaypointPhoto>,
    toolOpen: Boolean,
) {
    val counts by photos.counts.collectAsStateWithLifecycle()
    LaunchedEffect(counts.keys) { controller.showPhotoBadges(counts.keys) }
    val waypoint = waypointId?.let { id -> waypoints?.firstOrNull { it.id == id } }
    val cones =
        if (waypoint == null || toolOpen) {
            emptyList()
        } else {
            val dark = shownPhotoIndex(waypointPhotos)
            waypointPhotos.mapIndexedNotNull { index, photo ->
                val bearing = photo.bearingDeg?.takeIf { photo.hasCone } ?: return@mapIndexedNotNull null
                val lat = photo.originLat ?: waypoint.lat
                val lon = photo.originLon ?: waypoint.lon
                PhotoCone(
                    waypointLat = waypoint.lat,
                    waypointLon = waypoint.lon,
                    originLat = lat,
                    originLon = lon,
                    bearingDeg = bearing,
                    fovDeg = photo.fovDeg ?: WaypointPhoto.DEFAULT_FOV_DEG,
                    colorArgb = WaypointSymbols.colorOf(waypoint.sym),
                    originShown =
                        Geodesy.distance(lat, lon, waypoint.lat, waypoint.lon) > PhotoCone.ORIGIN_SHOWN_METERS,
                    dark = index == dark,
                )
            }
        }
    val minZoom = PhotoCones.minCameraZoom(mapping)
    LaunchedEffect(cones, minZoom) { controller.showPhotoCones(cones, minZoom) }
}
