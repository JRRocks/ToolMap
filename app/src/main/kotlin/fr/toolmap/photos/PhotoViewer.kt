package fr.toolmap.photos

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import fr.toolmap.R
import fr.toolmap.core.geo.Navigation
import fr.toolmap.core.track.BearingQuality
import fr.toolmap.core.track.GalleryAccess
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.PhotoAvailability
import fr.toolmap.core.track.PhotoSource
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.download.formatBytes
import fr.toolmap.maps.MapsIcons
import fr.toolmap.tracks.ConfirmDialog
import fr.toolmap.tracks.TracksIcons
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.DropdownMenu
import fr.toolmap.ui.theme.FilledTonalButton
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** What the viewer can be asked to do with the photo shown. */
class PhotoViewerActions(
    val onShare: (WaypointPhoto) -> Unit,
    val onOpenInGallery: (WaypointPhoto) -> Unit,
    val onMoveFirst: (WaypointPhoto) -> Unit,
    val onRemove: (WaypointPhoto) -> Unit,
    val onRepick: (WaypointPhoto) -> Unit,
    val onShowOnMap: (WaypointPhoto) -> Unit,
    /** « Régler la direction » (§ 5); `null` hides it. */
    val onSetDirection: ((WaypointPhoto) -> Unit)? = null,
)

/** Photos taken from this far from the waypoint say where (§ 7, Q6 A). */
const val ORIGIN_SHOWN_METERS = 30.0

/**
 * The viewer (§ 7, preview `03-visionneuse.png`): black in both themes, the whole photo, swipe to the next one, pinch to
 * zoom; ←, the waypoint's name and « Photo 1 sur 3 », ⋮ (text only); under the photo its date and source, bearing,
 * place of the shot, place of the original, and « Voir sur la carte ». A photo ToolMap does not read shows why and what
 * mends it.
 */
@Composable
fun PhotoViewer(
    waypointName: String,
    waypointLat: Double,
    waypointLon: Double,
    photos: List<WaypointPhoto>,
    startIndex: Int,
    actions: PhotoViewerActions,
    onDismiss: () -> Unit,
) {
    if (photos.isEmpty()) {
        LaunchedEffect(Unit) { onDismiss() }
        return
    }
    val pager = rememberPagerState(initialPage = startIndex.coerceIn(0, photos.size - 1)) { photos.size }
    var zoomed by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var askRemove by remember { mutableStateOf<Int?>(null) }
    val current = photos[pager.currentPage.coerceIn(0, photos.size - 1)]
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = Color.White,
                    )
                }
                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(
                        waypointName,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        stringResource(R.string.photo_position, pager.currentPage + 1, photos.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                }
                Box {
                    IconButton(onClick = { menu = true }) {
                        Icon(
                            Icons.Filled.MoreVert,
                            contentDescription = stringResource(R.string.menu),
                            tint = Color.White,
                        )
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        menuItems(current, pager.currentPage, actions) { askRemove = it }.forEach { (label, action) ->
                            DropdownMenuItem(
                                text = { Text(stringResource(label)) },
                                onClick = {
                                    menu = false
                                    action()
                                },
                            )
                        }
                    }
                }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                val screenWidth = LocalConfiguration.current.screenWidthDp.dp
                HorizontalPager(
                    state = pager,
                    userScrollEnabled = !zoomed,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxWidth().heightIn(min = screenWidth * 3 / 4).padding(top = 24.dp),
                ) { page ->
                    PhotoPage(photos[page], actions, onZoom = { zoomed = it })
                }
                if (photos.size > 1) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.Center) {
                        repeat(photos.size) { i ->
                            Box(
                                Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (i ==
                                            pager.currentPage
                                        ) {
                                            Color.White
                                        } else {
                                            Color.White.copy(alpha = 0.35f)
                                        },
                                    ),
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.height(16.dp))
                }
                PhotoFacts(current, waypointLat, waypointLon)
            }
            // Out of the scrolled facts: « Voir sur la carte » stays on screen whatever their number.
            if (current.availability == PhotoAvailability.READABLE ||
                current.availability == PhotoAvailability.IN_GALLERY
            ) {
                FilledTonalButton(
                    onClick = { actions.onShowOnMap(current) },
                    modifier =
                        Modifier.fillMaxWidth().padding(
                            horizontal = 20.dp,
                            vertical = 16.dp,
                        ).heightIn(min = 48.dp),
                ) {
                    Icon(MapsIcons.Map, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text(stringResource(R.string.photo_show_on_map), modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
    askRemove?.let { index ->
        ConfirmDialog(
            title = waypointName,
            message = stringResource(R.string.photo_remove_message, index + 1, photos.size),
            confirmLabel = stringResource(R.string.storage_confirm),
            onConfirm = {
                askRemove = null
                photos.getOrNull(index)?.let(actions.onRemove)
            },
            onDismiss = { askRemove = null },
        )
    }
}

/** The ⋮ of the viewer, text only (§ 7): what ToolMap cannot do with the photo is left out. */
private fun menuItems(
    photo: WaypointPhoto,
    index: Int,
    actions: PhotoViewerActions,
    askRemove: (Int) -> Unit,
): List<Pair<Int, () -> Unit>> =
    listOfNotNull(
        (R.string.photo_share to { actions.onShare(photo) }).takeIf { photo.readable },
        (R.string.photo_open_gallery to { actions.onOpenInGallery(photo) })
            .takeIf { photo.galleryUri != null && photo.galleryAccess != GalleryAccess.GONE },
        R.string.photo_move_first to { actions.onMoveFirst(photo) },
        actions.onSetDirection?.let { set -> R.string.photo_set_direction to { set(photo) } },
        R.string.photo_remove to { askRemove(index) },
    )

/** The photo itself, pinch to zoom; or, for a photo ToolMap does not read, what happened and what mends it. */
@Composable
private fun PhotoPage(
    photo: WaypointPhoto,
    actions: PhotoViewerActions,
    onZoom: (Boolean) -> Unit,
) {
    when (photo.availability) {
        PhotoAvailability.READABLE -> {
            val maxPx =
                with(LocalDensity.current) {
                    (LocalConfiguration.current.screenHeightDp.dp).roundToPx()
                }.coerceAtMost(4096)
            val image by rememberFullPhoto(photo, maxPx)
            var scale by remember(photo.id) { mutableFloatStateOf(1f) }
            var offset by remember(photo.id) { mutableStateOf(Offset.Zero) }
            val transform =
                rememberTransformableState { zoom, pan, _ ->
                    scale = (scale * zoom).coerceIn(1f, 6f)
                    offset = if (scale == 1f) Offset.Zero else offset + pan
                    onZoom(scale > 1f)
                }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                image?.let {
                    Image(
                        it,
                        contentDescription = null,
                        contentScale = ContentScale.FillWidth,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .transformable(transform)
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offset.x,
                                    translationY = offset.y,
                                ),
                    )
                }
            }
        }

        PhotoAvailability.DELETED -> {
            Unreadable(
                PhotoIcons.BrokenImage,
                stringResource(R.string.photo_deleted_title),
                stringResource(R.string.photo_deleted_text),
                listOf(
                    R.string.photo_repick to { actions.onRepick(photo) },
                    R.string.photo_remove to { actions.onRemove(photo) },
                ),
            )
        }

        PhotoAvailability.IN_GALLERY -> {
            Unreadable(
                PhotoIcons.Image,
                stringResource(R.string.photo_lost_title),
                null,
                listOf(
                    R.string.photo_open_gallery to { actions.onOpenInGallery(photo) },
                    R.string.photo_repick to { actions.onRepick(photo) },
                ),
            )
        }

        PhotoAvailability.MISSING -> {
            Unreadable(
                PhotoIcons.BrokenImage,
                stringResource(R.string.photo_missing_title),
                null,
                listOf(
                    R.string.photo_repick to { actions.onRepick(photo) },
                    R.string.photo_remove to { actions.onRemove(photo) },
                ),
            )
        }
    }
}

@Composable
private fun Unreadable(
    icon: ImageVector,
    title: String,
    detail: String?,
    buttons: List<Pair<Int, () -> Unit>>,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color(0xFF1E1E1E))
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFFB4C8D2), modifier = Modifier.size(40.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, textAlign = TextAlign.Center)
        if (detail != null) {
            Text(
                detail,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(8.dp))
        for ((label, onClick) in buttons) {
            OutlinedButton(onClick = onClick, shape = RoundedCornerShape(50)) {
                Text(stringResource(label), color = Color.White)
            }
        }
    }
}

/** Date and source, bearing, place of the shot, place of the original (§ 7). */
@Composable
private fun PhotoFacts(
    photo: WaypointPhoto,
    waypointLat: Double,
    waypointLon: Double,
) {
    val fmt = LocalFormats.current
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        photo.takenAtMillis?.let { at ->
            Fact(PhotoIcons.Schedule, dateText(at), stringResource(sourceLabel(photo.source)))
        } ?: Fact(PhotoIcons.Schedule, stringResource(sourceLabel(photo.source)), null)
        photo.bearingDeg?.let { bearing ->
            Fact(
                TracksIcons.Arrow,
                stringResource(R.string.photo_direction, fmt.bearing(bearing), Navigation.compassPoint(bearing)),
                photo.bearingQuality?.let { stringResource(qualityLabel(it)) },
                iconRotation = bearing.toFloat(),
            )
        }
        val lat = photo.originLat
        val lon = photo.originLon
        if (lat != null && lon != null) {
            val away = Geodesy.distance(lat, lon, waypointLat, waypointLon)
            if (away > ORIGIN_SHOWN_METERS) {
                Fact(
                    Icons.Filled.Place,
                    stringResource(R.string.photo_taken_from, fmt.distance(away)),
                    fmt.position(lat, lon).text,
                )
            }
        }
        val size = "${photo.widthPx} × ${photo.heightPx} · ${formatBytes(photo.bytes)}"
        when (photo.galleryAccess) {
            GalleryAccess.OWNED -> {
                Fact(
                    PhotoIcons.PhotoLibrary,
                    stringResource(R.string.photo_in_gallery),
                    stringResource(R.string.photo_album) + " · " + size,
                )
            }

            GalleryAccess.GRANTED -> {
                Fact(PhotoIcons.PhotoLibrary, stringResource(R.string.photo_in_gallery), size)
            }

            GalleryAccess.LOST -> {
                // The size once known (a restored photo): the name the photo picker gives is only a number (« 102.jpg »).
                val detail = if (photo.widthPx > 0) size else photo.galleryName
                Fact(PhotoIcons.PhotoLibrary, stringResource(R.string.photo_in_gallery), detail)
            }

            GalleryAccess.GONE -> {
                Fact(PhotoIcons.BrokenImage, stringResource(R.string.photo_deleted_from_gallery), photo.galleryName)
            }

            GalleryAccess.NONE -> {
                Unit
            }
        }
    }
}

@Composable
private fun Fact(
    icon: ImageVector,
    title: String,
    detail: String?,
    iconRotation: Float = 0f,
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            icon,
            contentDescription = null,
            tint = Color(0xFFB4C8D2),
            modifier = Modifier.padding(top = 2.dp).size(22.dp).rotate(iconRotation),
        )
        Spacer(Modifier.width(20.dp))
        Column {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = Color.White)
            if (detail !=
                null
            ) {
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
            }
        }
    }
}

private val DAY_MONTH = DateTimeFormatter.ofPattern("d MMM", Locale.FRENCH)
private val DAY_MONTH_YEAR = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRENCH)
private val TIME = DateTimeFormatter.ofPattern("HH:mm")

/** « 8 déc. à 10:42 », the year only when it is not this one, as elsewhere in the app. */
@Composable
private fun dateText(millis: Long): String {
    val at = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
    val day = if (at.year == LocalDate.now().year) DAY_MONTH.format(at) else DAY_MONTH_YEAR.format(at)
    return stringResource(R.string.photo_date_at, day, TIME.format(at))
}

private fun sourceLabel(source: PhotoSource): Int =
    when (source) {
        PhotoSource.PHONE_CAMERA -> R.string.photo_source_camera
        PhotoSource.GALLERY -> R.string.photo_source_gallery
        PhotoSource.GROUP -> R.string.photo_source_group
        PhotoSource.IMPORT -> R.string.photo_source_import
    }

private fun qualityLabel(quality: BearingQuality): Int =
    when (quality) {
        BearingQuality.AIMED -> R.string.photo_aimed
        BearingQuality.AIMED_ROUGH -> R.string.photo_aimed_rough
        BearingQuality.SET_BY_HAND -> R.string.photo_set_by_hand
        BearingQuality.FROM_EXIF -> R.string.photo_from_exif
    }
