package fr.toolmap.tracks

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.toolmap.R
import fr.toolmap.core.track.Waypoint
import fr.toolmap.data.photos.KmzFiles
import fr.toolmap.data.tracks.ItemKind
import fr.toolmap.data.tracks.ItemRef
import fr.toolmap.data.tracks.TrackSelection
import fr.toolmap.download.formatBytes
import fr.toolmap.maps.MapsIcons
import fr.toolmap.photos.PhotoIcons
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.share.ShareIcons
import fr.toolmap.share.ShareViewModel
import fr.toolmap.share.WaypointGroupSendDialog
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalFormats
import kotlinx.coroutines.launch

/**
 * « Partager » and « Exporter » of a waypoint (P41.14.5, `docs/specs/waypoint-photos.md` § 9, previews
 * `05-partage-A.png` and `05-exporter.png`): a waypoint with photos ToolMap reads opens a sheet (photos and position,
 * KMZ, GPX); any other item keeps the gesture of before ([share] and [export] call the GPX ones given).
 */
class WaypointSharing internal constructor(
    private val ask: (Request) -> Unit,
    private val photoCounts: () -> Map<Long, Int>,
    private val gpxShare: (ItemRef, String?) -> Unit,
    private val gpxExport: (ItemRef, String?) -> Unit,
    private val inGroup: () -> Boolean = { false },
) {
    /** In a group, a waypoint always opens the sheet: « Envoyer au groupe » is one of its rows (P41.14.6). */
    fun share(
        ref: ItemRef,
        name: String?,
    ) = if (hasPhotos(ref) || (ref.kind == ItemKind.WAYPOINT && inGroup())) {
        ask(Request(ref, name, export = false))
    } else {
        gpxShare(ref, name)
    }

    fun export(
        ref: ItemRef,
        name: String?,
    ) = if (hasPhotos(ref)) ask(Request(ref, name, export = true)) else gpxExport(ref, name)

    private fun hasPhotos(ref: ItemRef) = ref.kind == ItemKind.WAYPOINT && (photoCounts()[ref.id] ?: 0) > 0

    internal data class Request(
        val ref: ItemRef,
        val name: String?,
        val export: Boolean,
    )
}

/**
 * The sheets of [WaypointSharing], drawn where it is remembered; [onGpxShare] and [onGpxExport] are the GPX gestures.
 * With [group], the sheet « Partager » has « Envoyer au groupe » while the device is in a group.
 */
@Composable
fun rememberWaypointSharing(
    vm: TracksViewModel,
    onGpxShare: (ItemRef, String?) -> Unit,
    onGpxExport: (ItemRef, String?) -> Unit,
    group: ShareViewModel? = null,
): WaypointSharing {
    val inGroup = group?.ui?.collectAsStateWithLifecycle()?.value?.inGroup == true
    val groupNow by rememberUpdatedState(inGroup)
    var sending by remember { mutableStateOf<WaypointSharing.Request?>(null) }
    val context = LocalContext.current
    val resources = LocalResources.current
    val formats = LocalFormats.current
    val scope = rememberCoroutineScope()
    val counts by vm.photoCounts.collectAsStateWithLifecycle()
    val share by rememberUpdatedState(onGpxShare)
    val export by rememberUpdatedState(onGpxExport)
    var request by remember { mutableStateOf<WaypointSharing.Request?>(null) }
    var photos by remember { mutableStateOf<Pair<Int, Long>?>(null) }
    var pendingKmz by remember { mutableStateOf<TrackSelection?>(null) }
    val kmzLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(KmzFiles.MIME)) { uri ->
            val selection = pendingKmz
            if (uri != null && selection != null) vm.exportKmzTo(context.contentResolver, uri, selection)
            pendingKmz = null
        }
    val current = request
    LaunchedEffect(current) {
        photos = null
        if (current == null) return@LaunchedEffect
        val found = vm.kmzPhotos(TrackSelection(waypointIds = listOf(current.ref.id)))
        // Photos that ToolMap no longer reads: the GPX of before (outside a group, where the sheet has no other row).
        if (found.first == 0 && (current.export || !groupNow)) {
            request = null
            if (current.export) export(current.ref, current.name) else share(current.ref, current.name)
        } else {
            photos = found
        }
    }
    val found = photos
    if (current != null && found != null) {
        val selection = TrackSelection(waypointIds = listOf(current.ref.id))
        val close = { request = null }
        val kmzName = TrackSharing.fileName(current.name, TrackSharing.KMZ_EXTENSION)
        if (current.export) {
            WaypointExportSheet(
                name = current.name.orEmpty(),
                photoCount = found.first,
                photoBytes = found.second,
                onKmz = {
                    close()
                    pendingKmz = selection
                    kmzLauncher.launch(kmzName)
                },
                onGpx = {
                    close()
                    export(current.ref, current.name)
                },
                onDismiss = close,
            )
        } else {
            WaypointShareSheet(
                name = current.name.orEmpty(),
                photoCount = found.first,
                photoBytes = found.second,
                onGroup =
                    if (inGroup) {
                        {
                            close()
                            sending = current
                        }
                    } else {
                        null
                    },
                onPhotos = {
                    close()
                    scope.launch {
                        val waypoint = vm.waypoint(current.ref.id) ?: return@launch
                        val files = vm.photoCopies(TrackSharing.directory(context), current.ref.id)
                        if (files.isEmpty()) return@launch
                        val title = resources.getString(R.string.tracks_share)
                        TrackSharing.shareImages(context, files, shareText(waypoint, formats), title)
                    }
                },
                onKmz = {
                    close()
                    scope.launch {
                        vm.exportKmzToCache(TrackSharing.directory(context), kmzName, selection)?.let {
                            TrackSharing.share(context, it, resources.getString(R.string.tracks_share), KmzFiles.MIME)
                        }
                    }
                },
                onGpx = {
                    close()
                    share(current.ref, current.name)
                },
                onDismiss = close,
            )
        }
    }
    val toSend = sending
    if (group != null && toSend != null) {
        WaypointGroupSendDialog(group, toSend.ref.id, toSend.name.orEmpty(), onDone = { sending = null })
    }
    return remember(vm) {
        WaypointSharing(
            ask = { request = it },
            photoCounts = { counts },
            gpxShare = { ref, name -> share(ref, name) },
            gpxExport = { ref, name -> export(ref, name) },
            inGroup = { groupNow },
        )
    }
}

/** The text that goes with the photos: name, coordinates in the format chosen, altitude, description (§ 9). */
internal fun shareText(
    waypoint: Waypoint,
    formats: Formats,
): String =
    listOfNotNull(
        waypoint.name?.takeIf { it.isNotBlank() },
        formats.position(waypoint.lat, waypoint.lon).text,
        waypoint.ele?.let { formats.elevation(it) },
        waypoint.desc?.takeIf { it.isNotBlank() },
    ).joinToString("\n")

/** « Partager « Aiguille du Midi » » · « Waypoint et 3 photos » (preview `05-partage-A.png`). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WaypointShareSheet(
    name: String,
    photoCount: Int,
    photoBytes: Long,
    onPhotos: () -> Unit,
    onKmz: () -> Unit,
    onGpx: () -> Unit,
    onDismiss: () -> Unit,
    onGroup: (() -> Unit)? = null,
) {
    // Without a photo ToolMap reads, only in a group: « Fichier GPX » and « Envoyer au groupe » (§ 9).
    val photos = photoCount > 0
    // Opened whole: with a large font on a small screen, half open put the last line under the gesture bar.
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        SheetContent(
            title = stringResource(R.string.waypoint_share_title, name),
            subtitle =
                if (photos) {
                    pluralStringResource(R.plurals.waypoint_share_subtitle, photoCount, photoCount)
                } else {
                    stringResource(R.string.waypoint_share_subtitle_none)
                },
        ) {
            if (photos) {
                ShareRow(
                    icon = PhotoIcons.PhotoLibrary,
                    title = stringResource(R.string.waypoint_share_photos),
                    summary = pluralStringResource(R.plurals.waypoint_share_photos_detail, photoCount, photoCount),
                    onClick = onPhotos,
                )
                ShareRow(
                    icon = MapsIcons.Map,
                    title = stringResource(R.string.waypoint_share_kmz),
                    summary = stringResource(R.string.waypoint_share_kmz_detail, formatBytes(photoBytes)),
                    onClick = onKmz,
                )
            }
            ShareRow(
                icon = SettingsIcons.Route,
                title = stringResource(R.string.waypoint_share_gpx),
                summary = stringResource(R.string.waypoint_share_gpx_detail),
                onClick = onGpx,
            )
            if (onGroup != null) {
                ShareRow(
                    icon = ShareIcons.Groups,
                    title = stringResource(R.string.waypoint_share_group),
                    summary =
                        stringResource(
                            if (photos) R.string.waypoint_share_group_detail else R.string.waypoint_share_group_none,
                        ),
                    onClick = onGroup,
                )
            }
        }
    }
}

/** « Exporter « Aiguille du Midi » » · « Le fichier est enregistré là où vous le choisissez » (`05-exporter.png`). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WaypointExportSheet(
    name: String,
    photoCount: Int,
    photoBytes: Long,
    onKmz: () -> Unit,
    onGpx: () -> Unit,
    onDismiss: () -> Unit,
) {
    // Opened whole: with a large font on a small screen, half open put the last line under the gesture bar.
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        SheetContent(
            title = stringResource(R.string.waypoint_export_title, name),
            subtitle = stringResource(R.string.waypoint_export_subtitle),
        ) {
            ShareRow(
                icon = MapsIcons.Map,
                title = stringResource(R.string.waypoint_share_kmz),
                summary =
                    pluralStringResource(
                        R.plurals.waypoint_export_kmz_detail,
                        photoCount,
                        photoCount,
                        formatBytes(photoBytes),
                    ),
                onClick = onKmz,
            )
            ShareRow(
                icon = SettingsIcons.Route,
                title = stringResource(R.string.waypoint_share_gpx),
                summary = stringResource(R.string.waypoint_export_gpx_detail),
                onClick = onGpx,
            )
        }
    }
}

@Composable
private fun SheetContent(
    title: String,
    subtitle: String,
    rows: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 8.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        )
        rows()
    }
}

/**
 * A row of these sheets: as the rows of the other sheets, with 8 dp on the right and a summary a little tighter, so
 * that « Pour une application de cartes, photos comprises · 10,8 Mo » stays on one line as in the preview; on two
 * with a large font, never cut (essai du 2026-12-14).
 */
@Composable
private fun ShareRow(
    icon: ImageVector,
    title: String,
    summary: String,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {}
            .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.weight(1f).padding(start = 20.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                summary,
                style = MaterialTheme.typography.bodySmall.copy(letterSpacing = SUMMARY_SPACING),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private val SUMMARY_SPACING = 0.2.sp
