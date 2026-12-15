package fr.toolmap.map

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.toolmap.R
import fr.toolmap.core.geo.ZoomMapping
import fr.toolmap.core.track.BearingQuality
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.PhotoCones
import fr.toolmap.core.track.PhotoExif
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.core.track.WaypointSymbols
import fr.toolmap.data.tracks.WaypointEntity
import fr.toolmap.maps.HelpDialog
import fr.toolmap.photos.DirectionState
import fr.toolmap.photos.PhotoDirectionPanel
import fr.toolmap.photos.PhotoHeading
import fr.toolmap.photos.PhotoHeadingSensor
import fr.toolmap.photos.PhotosViewModel
import fr.toolmap.photos.shownPhotoIndex
import kotlin.math.atan2
import kotlin.math.roundToInt

/**
 * « Direction de la photo » on the map (`docs/specs/waypoint-photos.md` § 5, Q20 A, states of `02-direction-etats.png`
 * validated on 2026-12-13): the map centred on the place of the shot, saying 17 at least; the cone of [photo], drawn at
 * every zoom, following the compass (« Boussole à calibrer » while it is not precise), turned by a finger around the
 * place of the shot (« Réglée à la main »), or fixed at the bearing of the EXIF (« Lue dans la photo »); a touch of the
 * line of state puts it back on the compass. A photo that already has a bearing (« Régler la direction ») opens set by
 * hand at it. The panel at the bottom and its help. ✕ and Back keep the photo without a bearing (the caller's Back
 * handler).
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
    var mode by remember(photo.id) { mutableStateOf(DirectionMode.of(photo)) }
    var fixed by remember(photo.id) { mutableStateOf(photo.bearingDeg) }
    val bearing = if (mode == DirectionMode.COMPASS) heading?.bearingDeg else fixed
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
    // Reduced to its band at the bottom edge (question 9 of the test version), until closed: the cone stays.
    var folded by rememberSaveable(photo.id) { mutableStateOf(false) }
    ConeTurner(controller, lat, lon) { degrees ->
        mode = DirectionMode.BY_HAND
        fixed = degrees
    }
    PhotoDirectionPanel(
        photo = photo,
        bearingDeg = bearing,
        fold = PanelFold(folded, { folded = it }),
        state =
            when (mode) {
                DirectionMode.COMPASS -> {
                    if (heading?.rough == true) DirectionState.COMPASS_ROUGH else DirectionState.COMPASS
                }

                DirectionMode.BY_HAND -> {
                    DirectionState.BY_HAND
                }

                DirectionMode.FROM_EXIF -> {
                    DirectionState.FROM_EXIF
                }
            },
        onCompass = { mode = DirectionMode.COMPASS },
        onKeep = {
            when (mode) {
                DirectionMode.COMPASS -> {
                    heading?.let {
                        photos.keepDirection(
                            photo,
                            it.bearingDeg,
                            if (it.rough) BearingQuality.AIMED_ROUGH else BearingQuality.AIMED,
                        )
                    }
                }

                DirectionMode.BY_HAND -> {
                    fixed?.let { photos.keepDirection(photo, it, BearingQuality.SET_BY_HAND) }
                }

                DirectionMode.FROM_EXIF -> {
                    fixed?.let { photos.keepDirection(photo, it, BearingQuality.FROM_EXIF) }
                }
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

/** Where the bearing of the tool comes from; the compass is precise or not by itself. */
private enum class DirectionMode {
    COMPASS,
    BY_HAND,
    FROM_EXIF,
    ;

    companion object {
        /** A photo read with a bearing opens on it; one already set (« Régler la direction ») opens set by hand. */
        fun of(photo: WaypointPhoto): DirectionMode =
            when {
                photo.bearingDeg == null -> COMPASS
                photo.bearingQuality == BearingQuality.FROM_EXIF -> FROM_EXIF
                else -> BY_HAND
            }
    }
}

/**
 * The ring around the place of the shot ([lat], [lon]) where a finger turns the cone: the bearing from the place to the
 * finger, the rotation of the map added. Only this ring takes touches; the rest of the map moves as usual.
 */
@Composable
private fun ConeTurner(
    controller: MapController,
    lat: Double,
    lon: Double,
    onTurn: (Double) -> Unit,
) {
    // The camera is read so that the ring follows the map when it moves.
    val camera = controller.liveCamera
    val center = remember(camera, lat, lon) { controller.latLonToScreen(lat, lon) } ?: return
    val latestBearing by rememberUpdatedState(camera.bearing)
    val latestTurn by rememberUpdatedState(onTurn)
    val description = stringResource(R.string.photo_cone_turn)
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .offset {
                    val half = TURN_RING.toPx() / 2
                    IntOffset((center.x - half).roundToInt(), (center.y - half).roundToInt())
                }.size(TURN_RING)
                .semantics { contentDescription = description }
                .pointerInput(Unit) {
                    val half = TURN_RING.toPx() / 2

                    fun turn(local: Offset) {
                        // The finger relative to the place of the shot, in the frame of the ring.
                        val dx = local.x - half
                        val dy = local.y - half
                        if (dx * dx + dy * dy < MIN_TURN_RADIUS_PX * MIN_TURN_RADIUS_PX) return
                        val screen = Math.toDegrees(atan2(dx.toDouble(), -dy.toDouble()))
                        latestTurn(PhotoExif.normalized(screen + latestBearing))
                    }
                    var finger = Offset.Zero
                    detectDragGestures(
                        onDragStart = {
                            finger = it
                            turn(it)
                        },
                        onDrag = { change, amount ->
                            change.consume()
                            finger += amount
                            turn(finger)
                        },
                    )
                },
        )
    }
}

/** The ring where a finger turns the cone: the length of the cone (64 dp) on each side, and some room. */
private val TURN_RING = 176.dp

/** Too near the place of the shot, a finger gives no clear direction. */
private const val MIN_TURN_RADIUS_PX = 12f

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
