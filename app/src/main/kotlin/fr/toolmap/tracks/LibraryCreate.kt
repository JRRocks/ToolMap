package fr.toolmap.tracks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.toolmap.R
import fr.toolmap.core.track.Waypoint
import fr.toolmap.core.track.WaypointNames
import fr.toolmap.data.tracks.ItemKind
import fr.toolmap.data.tracks.ItemRef
import fr.toolmap.map.MenuIcons
import fr.toolmap.photos.PhotoFix
import fr.toolmap.photos.PhotoHost
import fr.toolmap.photos.PhotoHostWindows
import fr.toolmap.photos.PhotoWaypoint
import fr.toolmap.photos.PhotosViewModel
import fr.toolmap.photos.rememberPhotoHost
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.waypoints.WaypointDialog
import fr.toolmap.waypoints.WaypointOrigin
import kotlinx.coroutines.flow.flowOf

/** What the sheet « Créer » makes (P41.15.1, `docs/specs/library-create-purge.md` § 1). */
enum class LibraryCreation { WAYPOINT, TRACK, ROUTE, FOLDER }

/**
 * The button « Nouveau » of the library (Q13 A, previews `09-bibliotheque-A.png` and `09-bibliotheque-A-replie.png`):
 * petrol, 56 dp, corners of 14 dp; folded into (+) while the list goes down, « Nouveau » again when it comes back up.
 */
@Composable
internal fun LibraryNewButton(
    listState: LazyListState,
    onClick: () -> Unit,
) {
    var expanded by remember { mutableStateOf(true) }
    LaunchedEffect(listState) {
        var last = 0 to 0
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }.collect { now ->
            val down = now.first > last.first || (now.first == last.first && now.second > last.second)
            val up = now.first < last.first || (now.first == last.first && now.second < last.second)
            if (down) expanded = false
            if (up || now == (0 to 0)) expanded = true
            last = now
        }
    }
    ExtendedFloatingActionButton(
        onClick = onClick,
        expanded = expanded,
        shape = RoundedCornerShape(14.dp),
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        // Folded into (+), the name goes: the icon says it (TalkBack, run 19 of the trial of 0.4.1212).
        icon = {
            Icon(Icons.Filled.Add, contentDescription = if (expanded) null else stringResource(R.string.library_new))
        },
        text = { Text(stringResource(R.string.library_new)) },
    )
}

/**
 * The sheet « Créer » (preview `09-bibliotheque-A-creer.png`), titled « Créer dans « cerknicko-jezero » » when it was
 * opened from a folder ([folderName], preview `09-bibliotheque-dossier-creer.png`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LibraryCreateSheet(
    folderName: String?,
    onPick: (LibraryCreation) -> Unit,
    onDismiss: () -> Unit,
) {
    // Opened whole: with a large font on a small screen, half open put the last line under the gesture bar.
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 8.dp)) {
            Text(
                if (folderName == null) {
                    stringResource(R.string.library_create_title)
                } else {
                    stringResource(R.string.library_create_in, folderName)
                },
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
            CreateRow(SettingsIcons.Place, R.string.library_new_waypoint, R.string.library_new_waypoint_sub) {
                onPick(LibraryCreation.WAYPOINT)
            }
            CreateRow(MenuIcons.Polyline, R.string.library_new_track, R.string.library_new_track_sub) {
                onPick(LibraryCreation.TRACK)
            }
            CreateRow(MenuIcons.Directions, R.string.library_new_route, R.string.library_new_route_sub) {
                onPick(LibraryCreation.ROUTE)
            }
            CreateRow(TracksIcons.CreateNewFolder, R.string.library_new_folder, R.string.library_new_folder_sub) {
                onPick(LibraryCreation.FOLDER)
            }
        }
    }
}

@Composable
private fun CreateRow(
    icon: ImageVector,
    title: Int,
    summary: Int,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.weight(1f).padding(start = 20.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(summary),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Where the sheet « Créer » puts what it makes: the top of the library, or a folder. */
data class CreateTarget(
    val folderId: Long?,
    val folderName: String?,
)

/** The windows of the creation and of « Modifier… » of a waypoint over the library; [highlighted] is the item saved. */
@Stable
class LibraryCreateState {
    var sheet by mutableStateOf<CreateTarget?>(null)
    var waypoint by mutableStateOf<CreateTarget?>(null)
    var editing by mutableStateOf<Pair<Long, Waypoint>?>(null)
    var highlighted by mutableStateOf<ItemRef?>(null)
}

/** How the creation reaches the rest of the app. */
class LibraryCreateActions(
    /** The phone's last position, and how old it is (Q14 A: used when it has less than two minutes). */
    val lastFix: () -> PhotoFix?,
    val mapCenter: () -> Pair<Double, Double>,
    val onNewTrack: (Long?) -> Unit,
    val onNewRoute: (Long?) -> Unit,
    val onNewFolder: (Long?) -> Unit,
    /** A waypoint was created: the screen shows it and says so. */
    val onCreated: (ItemRef, Waypoint) -> Unit,
    val onGoTo: (Waypoint) -> Unit,
    val onOpenOnMap: (ItemRef, MapRequest) -> Unit,
)

/**
 * The sheet « Créer », the dialog « Nouveau waypoint » opened over the list (Q14 A, previews `10-waypoint-liste.png`,
 * `10-waypoint-liste-centre.png`) and « Modifier… » of a waypoint, both with their photos when [photos] is given.
 */
@Composable
internal fun LibraryCreateWindows(
    state: LibraryCreateState,
    vm: TracksViewModel,
    photos: PhotosViewModel?,
    actions: LibraryCreateActions,
) {
    val resources = LocalResources.current
    val library by vm.library.collectAsStateWithLifecycle()
    val host = photos?.let { rememberPhotoHost(it, actions.lastFix) }
    state.sheet?.let { target ->
        LibraryCreateSheet(
            folderName = target.folderName,
            onPick = { what ->
                state.sheet = null
                when (what) {
                    LibraryCreation.WAYPOINT -> state.waypoint = target
                    LibraryCreation.TRACK -> actions.onNewTrack(target.folderId)
                    LibraryCreation.ROUTE -> actions.onNewRoute(target.folderId)
                    LibraryCreation.FOLDER -> actions.onNewFolder(target.folderId)
                }
            },
            onDismiss = { state.sheet = null },
        )
    }
    state.waypoint?.let { target ->
        val origin =
            remember(target) {
                val fix = actions.lastFix()?.takeIf { it.ageMillis in 0..FRESH_FIX_MILLIS }
                WaypointOrigin(
                    position = fix?.let { it.lat to it.lon },
                    accuracyMeters = fix?.accuracyMeters?.takeIf { it < Float.MAX_VALUE }?.toDouble(),
                    center = actions.mapCenter(),
                )
            }
        val defaultName =
            remember(target) {
                val prefix = resources.getString(R.string.waypoint_default_prefix)
                val next = WaypointNames.nextNumber(library?.waypoints.orEmpty().map { it.name }, prefix)
                resources.getString(R.string.waypoint_default_name, prefix, next)
            }
        val save = { waypoint: Waypoint, go: Boolean ->
            state.waypoint = null
            vm.saveWaypoint(null, waypoint, folderId = target.folderId, announce = false) { id ->
                if (host != null && photos != null) host.settlePending(photos, id)
                actions.onCreated(ItemRef(ItemKind.WAYPOINT, id), waypoint)
            }
            if (go) actions.onGoTo(waypoint)
        }
        WaypointDialog(
            initial = null,
            start = origin.start,
            defaultName = defaultName,
            center = actions.mapCenter,
            terrainElevation = vm::terrainElevation,
            onSave = { save(it, false) },
            onSaveAndGo = { save(it, true) },
            onDismiss = {
                state.waypoint = null
                if (host != null && photos != null) host.settlePending(photos, null)
            },
            photos = host?.pendingPhotos(),
            onAddPhoto = { host?.add(PhotoHost.NEW) },
            origin = origin,
        )
    }
    state.editing?.let { (id, waypoint) ->
        val saved by remember(id) { photos?.photos(id) ?: flowOf(emptyList()) }.collectAsStateWithLifecycle(emptyList())
        WaypointDialog(
            initial = waypoint,
            start = waypoint.lat to waypoint.lon,
            defaultName = waypoint.name ?: stringResource(R.string.tracks_unnamed),
            center = actions.mapCenter,
            terrainElevation = vm::terrainElevation,
            onSave = {
                state.editing = null
                vm.saveWaypoint(id, it)
            },
            onSaveAndGo = {
                state.editing = null
                vm.saveWaypoint(id, it)
                actions.onGoTo(it)
            },
            onDismiss = { state.editing = null },
            photos = if (photos != null) saved else null,
            onAddPhoto = { host?.add(id) },
            onOpenPhoto = { index -> host?.open(id, index) },
        )
    }
    if (host != null && photos != null) {
        PhotoHostWindows(
            host = host,
            vm = photos,
            waypointOf = { wid ->
                library?.waypoints?.firstOrNull { it.id == wid }?.let { w ->
                    PhotoWaypoint(w.name ?: resources.getString(R.string.tracks_unnamed), w.lat, w.lon)
                }
            },
            onShowOnMap = { photo, waypoint ->
                val lat = photo.originLat ?: waypoint.lat
                val lon = photo.originLon ?: waypoint.lon
                actions.onOpenOnMap(ItemRef(ItemKind.WAYPOINT, photo.waypointId), MapRequest(lat, lon, lat, lon))
            },
            newWaypointName = { resources.getString(R.string.waypoint_title_new) },
        )
    }
}

/** A position older than this is not « votre position » (Q14 A). */
private const val FRESH_FIX_MILLIS = 120_000L
