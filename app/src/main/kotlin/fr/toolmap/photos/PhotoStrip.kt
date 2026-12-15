package fr.toolmap.photos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.track.GpxLink
import fr.toolmap.core.track.PhotoAvailability
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.share.SheetRow
import fr.toolmap.tracks.TracksIcons
import fr.toolmap.ui.theme.toolMap
import java.net.URI
import java.net.URISyntaxException
import kotlin.math.roundToInt

/** The photo whose cone is drawn dark on the map: the first one that has a cone (§ 7, § 8). */
fun shownPhotoIndex(photos: List<WaypointPhoto>): Int = photos.indexOfFirst { it.hasCone }

/**
 * One photo as a square tile: its image with its bearing in small (« ↙ 240° »), or, for a photo ToolMap does not
 * read, an icon and the word that says why (« Effacée », « Dans la galerie », « Absente », § 7).
 */
@Composable
fun PhotoThumb(
    photo: WaypointPhoto,
    size: Dp,
    corner: Dp,
    description: String,
    onClick: () -> Unit,
    selected: Boolean = false,
    bearingChip: Boolean = true,
) {
    val px = with(LocalDensity.current) { size.roundToPx() }
    val shape = RoundedCornerShape(corner)
    val frame =
        if (selected) {
            Modifier.border(
                BorderStroke(3.dp, MaterialTheme.colorScheme.primary),
                RoundedCornerShape(corner + 4.dp),
            ).padding(4.dp)
        } else {
            Modifier.padding(4.dp)
        }
    Box(
        frame
            .size(size)
            .clip(shape)
            .background(MaterialTheme.toolMap.tile)
            .clickable(role = Role.Image, onClickLabel = description, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        when (photo.availability) {
            PhotoAvailability.READABLE -> {
                val image by rememberThumbnail(photo, px)
                image?.let {
                    Image(
                        it,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                val bearing = photo.bearingDeg
                if (bearingChip && bearing != null) {
                    BearingChip(
                        bearing,
                        Modifier.align(Alignment.BottomStart).padding(
                            if (size >=
                                64.dp
                            ) {
                                6.dp
                            } else {
                                3.dp
                            },
                        ),
                    )
                }
            }

            PhotoAvailability.DELETED -> {
                StateLabel(PhotoIcons.BrokenImage, stringResource(R.string.photo_state_deleted), size)
            }

            PhotoAvailability.IN_GALLERY -> {
                StateLabel(PhotoIcons.Image, stringResource(R.string.photo_state_in_gallery), size)
            }

            PhotoAvailability.MISSING -> {
                StateLabel(PhotoIcons.BrokenImage, stringResource(R.string.photo_state_missing), size)
            }
        }
    }
}

@Composable
private fun StateLabel(
    icon: ImageVector,
    label: String,
    size: Dp,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier =
                Modifier.size(size / 3),
        )
        if (size >= 64.dp) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

/** « ↙ 240° » on a dark chip, the arrow turned to the bearing. */
@Composable
fun BearingChip(
    bearingDeg: Double,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 11.sp,
) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xCC1F2A30))
            .padding(horizontal = (fontSize.value * 6 / 11).dp, vertical = (fontSize.value / 11).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            TracksIcons.Arrow,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(fontSize.value.dp).rotate(bearingDeg.toFloat()),
        )
        Spacer(Modifier.width(2.dp))
        Text(
            "${bearingDeg.roundToInt() % 360}°",
            color = Color.White,
            fontSize = fontSize,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** The « Ajouter » tile of the strip (and the add box of the dialog when [label] is `null`). */
@Composable
private fun AddTile(
    size: Dp,
    corner: Dp,
    label: String?,
    onClick: () -> Unit,
) {
    val description = stringResource(R.string.photo_dialog_add)
    Box(
        Modifier
            .padding(4.dp)
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(MaterialTheme.toolMap.tile)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                PhotoIcons.AddAPhoto,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp),
            )
            if (label != null) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

/**
 * The strip of the waypoint's sheet (Q1 A, § 7): tiles of 72 dp, 8 dp apart, the first photo on the left, the bearing
 * in small on each, « Ajouter » last; the photo whose cone is dark has a petrol frame; it scrolls past the screen.
 */
@Composable
fun PhotoStrip(
    photos: List<WaypointPhoto>,
    onOpen: (Int) -> Unit,
    onAdd: () -> Unit,
    contentPadding: PaddingValues,
) {
    val shown = shownPhotoIndex(photos)
    LazyRow(
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        itemsIndexed(photos, key = { _, p -> p.id }) { i, photo ->
            PhotoThumb(
                photo = photo,
                size = 72.dp,
                corner = 12.dp,
                description = stringResource(R.string.photo_open, i + 1),
                selected = i == shown,
                onClick = { onOpen(i) },
            )
        }
        if (photos.size < WaypointPhoto.MAX_PER_WAYPOINT) {
            item { AddTile(72.dp, 12.dp, stringResource(R.string.photo_add_tile), onAdd) }
        }
    }
}

/**
 * The « Photos » block of the waypoint's dialog (§ 7): its label, tiles of 56 dp and an add box; without photo, a
 * line « Ajouter une photo » in the style of « Ajouter une description ».
 */
@Composable
fun DialogPhotoBlock(
    photos: List<WaypointPhoto>,
    onOpen: (Int) -> Unit,
    onAdd: () -> Unit,
) {
    Column {
        Text(
            stringResource(R.string.photo_dialog_label),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        LazyRow(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
            itemsIndexed(photos, key = { _, p -> p.id }) { i, photo ->
                PhotoThumb(
                    photo = photo,
                    size = 56.dp,
                    corner = 10.dp,
                    description = stringResource(R.string.photo_open, i + 1),
                    onClick = { onOpen(i) },
                )
            }
            if (photos.size < WaypointPhoto.MAX_PER_WAYPOINT) item { AddTile(56.dp, 10.dp, null, onAdd) }
        }
    }
}

/**
 * « Ajouter une photo » (§ 5, § 6): « Prendre une photo » (the phone's camera, when [onTake] is given) and « Choisir
 * dans la galerie ».
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPhotoSheet(
    waypointName: String,
    count: Int,
    onPick: () -> Unit,
    onDismiss: () -> Unit,
    onTake: (() -> Unit)? = null,
) {
    // Opened whole: with a large font on a small screen, half open put the last line under the gesture bar.
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 8.dp)) {
            Text(
                stringResource(R.string.photo_add_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Text(
                if (count ==
                    0
                ) {
                    waypointName
                } else {
                    pluralStringResource(R.plurals.photo_add_subtitle, count, waypointName, count)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
            if (onTake != null) {
                SheetRow(
                    icon = PhotoIcons.PhotoCamera,
                    title = stringResource(R.string.photo_take),
                    summary = stringResource(R.string.photo_take_detail),
                    onClick = onTake,
                    summaryWraps = true,
                )
            }
            SheetRow(
                icon = PhotoIcons.PhotoLibrary,
                title = stringResource(R.string.photo_pick),
                summary = stringResource(R.string.photo_pick_detail),
                onClick = onPick,
                summaryWraps = true,
            )
        }
    }
}

/**
 * The `http(s)` links of a GPX under the description (§ 7): link icon, text of the link (else its address) in petrol,
 * its domain in small, « open in new »; touching it opens the browser. Other schemes are not shown.
 */
@Composable
fun WaypointLinks(
    links: List<GpxLink>,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val web = links.mapNotNull { link -> domainOf(link.href)?.let { link to it } }
    Column(modifier) {
        for ((link, domain) in web) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button) {
                        catchExpected("photos.link.open", IllegalArgumentException::class) {
                            // No browser, or an address the system refuses.
                            uriHandler.openUri(link.href)
                        }
                    }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(PhotoIcons.Link, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(12.dp))
                Text(
                    link.text?.takeIf { it.isNotBlank() } ?: link.href,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    domain,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    PhotoIcons.OpenInNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/** The domain of an `http(s)` address, without `www.`; `null` for any other address. */
fun domainOf(href: String): String? =
    try {
        val uri = URI(href.trim())
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") null else uri.host?.removePrefix("www.")?.takeIf { it.isNotEmpty() }
    } catch (e: URISyntaxException) {
        fr.toolmap.core.problem.Problems.expected("photos.link.parse", e)
        null
    }

/** The photos of the waypoint of a sheet, and what touching them does. */
class SheetPhotos(
    val photos: List<WaypointPhoto>,
    val onOpen: (Int) -> Unit,
    val onAdd: () -> Unit,
)
