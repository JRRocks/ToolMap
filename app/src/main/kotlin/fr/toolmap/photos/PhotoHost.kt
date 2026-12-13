package fr.toolmap.photos

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.toolmap.core.track.GalleryAccess
import fr.toolmap.core.track.PhotoSource
import fr.toolmap.core.track.WaypointPhoto
import kotlinx.coroutines.flow.flowOf

/**
 * The windows of the photos of the waypoints over a screen (P41.14.2): « Ajouter une photo », Android's photo picker,
 * the viewer. A waypoint being created has no id yet: its photos wait in [pending] until it is saved.
 */
@Stable
class PhotoHost internal constructor() {
    /** The waypoint « Ajouter une photo » is open for ([NEW] for the one being created). */
    var addFor by mutableStateOf<Long?>(null)
        internal set

    /** The waypoint whose viewer is open, and the photo shown first. */
    var viewer by mutableStateOf<Pair<Long, Int>?>(null)
        internal set

    /** The photos picked for the waypoint being created, joined once it is saved. */
    var pending by mutableStateOf<List<Uri>>(emptyList())
        internal set

    internal var pickFor: Long? = null
    internal var repick: WaypointPhoto? = null
    internal var launchPick: () -> Unit = {}
    internal var launchRepick: () -> Unit = {}

    fun add(waypointId: Long) {
        addFor = waypointId
    }

    fun open(
        waypointId: Long,
        index: Int,
    ) {
        viewer = waypointId to index
    }

    /** The photos picked for the waypoint being created, as photos of the dialog (no id, read by their link). */
    fun pendingPhotos(): List<WaypointPhoto> =
        pending.mapIndexed { i, uri ->
            WaypointPhoto(
                id = -1L - i,
                waypointId = NEW,
                order = i,
                galleryUri = uri.toString(),
                galleryAccess = GalleryAccess.GRANTED,
                source = PhotoSource.GALLERY,
            )
        }

    /** The waypoint being created was saved as [id], or given up (`null`): its picked photos follow it or go. */
    fun settlePending(
        vm: PhotosViewModel,
        id: Long?,
    ) {
        if (id != null) vm.addFromGallery(id, pending)
        pending = emptyList()
    }

    companion object {
        /** The waypoint being created, before it has an id. */
        const val NEW = -1L

        /** Android's photo picker gives 10 photos at most at once (§ 6). */
        const val PICK_MAX = 10
    }
}

/** A [PhotoHost] with its two pickers: several photos to join, one to relink. */
@Composable
fun rememberPhotoHost(vm: PhotosViewModel): PhotoHost {
    val host = remember { PhotoHost() }
    val pick =
        rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(PhotoHost.PICK_MAX)) { uris ->
            val target = host.pickFor ?: return@rememberLauncherForActivityResult
            host.pickFor = null
            if (target == PhotoHost.NEW) {
                host.pending = (host.pending + uris).distinct().take(WaypointPhoto.MAX_PER_WAYPOINT)
            } else {
                vm.addFromGallery(target, uris)
            }
        }
    val repick =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            val photo = host.repick ?: return@rememberLauncherForActivityResult
            host.repick = null
            if (uri != null) vm.relink(photo, uri)
        }
    val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    host.launchPick = { pick.launch(request) }
    host.launchRepick = { repick.launch(request) }
    return host
}

/** Where the viewer shows a waypoint and what « Voir sur la carte » does. */
class PhotoWaypoint(
    val name: String,
    val lat: Double,
    val lon: Double,
)

/**
 * The windows of [host]: « Ajouter une photo » and the viewer. [waypointOf] names a waypoint and gives its place;
 * [onShowOnMap] moves the map to the cone of a photo (the photo, its waypoint).
 */
@Composable
fun PhotoHostWindows(
    host: PhotoHost,
    vm: PhotosViewModel,
    waypointOf: (Long) -> PhotoWaypoint?,
    onShowOnMap: (WaypointPhoto, PhotoWaypoint) -> Unit,
    newWaypointName: () -> String = { "" },
) {
    val context = LocalContext.current
    val counts by vm.counts.collectAsStateWithLifecycle()
    host.addFor?.let { id ->
        val count = if (id == PhotoHost.NEW) host.pending.size else counts[id] ?: 0
        AddPhotoSheet(
            waypointName = if (id == PhotoHost.NEW) newWaypointName() else waypointOf(id)?.name.orEmpty(),
            count = count,
            onPick = {
                host.addFor = null
                host.pickFor = id
                host.launchPick()
            },
            onDismiss = { host.addFor = null },
        )
    }
    val viewer = host.viewer
    val viewerId = viewer?.first
    val photos by remember(viewerId) { viewerId?.let { vm.photos(it) } ?: flowOf(null) }
        .collectAsStateWithLifecycle(null)
    LaunchedEffect(viewerId, photos == null) { photos?.let { vm.verify(it) } }
    val waypoint = viewerId?.let(waypointOf)
    val list = photos
    if (viewer != null && waypoint != null && list != null) {
        PhotoViewer(
            waypointName = waypoint.name,
            waypointLat = waypoint.lat,
            waypointLon = waypoint.lon,
            photos = list,
            startIndex = viewer.second,
            actions =
                PhotoViewerActions(
                    onShare = { vm.share(context, it) },
                    onOpenInGallery = { vm.openInGallery(context, it) },
                    onMoveFirst = { vm.moveFirst(it.id) },
                    onRemove = { vm.remove(it.id) },
                    onRepick = {
                        host.repick = it
                        host.launchRepick()
                    },
                    onShowOnMap = {
                        host.viewer = null
                        onShowOnMap(it, waypoint)
                    },
                ),
            onDismiss = { host.viewer = null },
        )
    }
}
