package fr.toolmap.share

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.photos.BearingChip
import fr.toolmap.photos.GroupPhotoFit
import fr.toolmap.photos.GroupPhotoImages
import fr.toolmap.photos.PhotoIcons
import fr.toolmap.photos.rememberThumbnail
import fr.toolmap.ui.theme.toolMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * The photo that goes with a waypoint sent to the group (P41.14.6, `docs/specs/waypoint-photos.md` § 10, preview
 * `06-groupe-A.png`): only the photos ToolMap reads are offered, the first one by default; the switch is on when there
 * is one. [full] when the member already has [fr.toolmap.core.p2p.GroupPhotos.MAX_PER_MEMBER] points with a photo.
 */
@Stable
internal class GroupPhotoChoice(
    val photos: List<WaypointPhoto>,
    val full: Boolean,
) {
    var on by mutableStateOf(photos.isNotEmpty())
    var index by mutableIntStateOf(0)

    /** The photo to send; `null` when the switch is off. */
    val chosen: WaypointPhoto? get() = if (on) photos.getOrNull(index) else null

    /** Sending is refused while a photo is asked over the limit: « envoyez sans photo ». */
    val blocked: Boolean get() = on && full && photos.isNotEmpty()

    fun next() {
        if (photos.isNotEmpty()) index = (index + 1) % photos.size
    }
}

/**
 * The photos of waypoint [waypointId] for the dialog « Envoyer au groupe »; `null` while they load or when it has
 * none (no section then).
 */
@Composable
internal fun rememberGroupPhotoChoice(
    vm: ShareViewModel,
    waypointId: Long,
): GroupPhotoChoice? =
    produceState<GroupPhotoChoice?>(null, waypointId) {
        val all = vm.waypointPhotos(waypointId)
        value = if (all.isEmpty()) null else GroupPhotoChoice(all.filter { it.readable }, vm.photosFull())
    }.value

/** The section « Joindre une photo » of the dialog « Envoyer au groupe ». */
@Composable
internal fun GroupPhotoSection(choice: GroupPhotoChoice) {
    val readable = choice.photos.isNotEmpty()
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(PhotoIcons.Image, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.weight(1f).padding(start = 16.dp, end = 4.dp)) {
            Text(stringResource(R.string.group_photo_attach))
            // Slightly tighter than bodySmall, so that the line stays one as in the preview.
            Text(
                stringResource(R.string.group_photo_attach_sub),
                style = MaterialTheme.typography.bodySmall.copy(letterSpacing = SUB_SPACING),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = choice.on && readable, onCheckedChange = { choice.on = it }, enabled = readable)
    }
    val photo = choice.chosen ?: return
    if (choice.full) {
        Text(
            stringResource(R.string.group_photo_limit),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
        return
    }
    val fit by rememberGroupPhotoFit(photo)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        GroupPhotoThumb(photo, Modifier.width(THUMB_WIDTH))
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(stringResource(R.string.group_photo_rank, choice.index + 1, choice.photos.size))
            val size = fit
            Text(
                if (size == null) "" else groupPhotoSize(size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (choice.photos.size > 1) {
                TextButton(onClick = { choice.next() }, modifier = Modifier.padding(top = 4.dp)) {
                    Text(stringResource(R.string.group_photo_other))
                }
            }
        }
    }
}

@Composable
private fun groupPhotoSize(fit: GroupPhotoFit): String =
    stringResource(
        R.string.group_photo_size,
        fit.widthPx,
        fit.heightPx,
        (fit.photo.image.size / BYTES_PER_KO).roundToInt().coerceAtLeast(1),
    )

/** The reduced photo the group will get, made off the main thread; `null` while it is made or when it fails. */
@Composable
private fun rememberGroupPhotoFit(photo: WaypointPhoto) =
    LocalContext.current.let { context ->
        produceState<GroupPhotoFit?>(null, photo.id, photo.galleryUri, photo.file) {
            value = withContext(Dispatchers.Default) { GroupPhotoImages.encode(context, photo) }
        }
    }

@Composable
private fun GroupPhotoThumb(
    photo: WaypointPhoto,
    modifier: Modifier,
) {
    val image by rememberThumbnail(photo, THUMB_PX)
    Box(
        modifier
            .aspectRatio(THUMB_RATIO)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.toolMap.tile),
    ) {
        image?.let {
            Image(
                it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
        photo.bearingDeg?.let { BearingChip(it, Modifier.align(Alignment.BottomStart).padding(6.dp)) }
    }
}

/**
 * The photo of a point received from the group, under its line in the sheet (preview `06-groupe-recu.png`), with its
 * bearing written on it.
 */
@Composable
internal fun ReceivedGroupPhoto(
    image: ByteArray,
    bearingDeg: Double?,
    modifier: Modifier = Modifier,
) {
    val bitmap = remember(image) { GroupPhotoImages.decode(image)?.asImageBitmap() } ?: return
    ReceivedGroupPhoto(bitmap, bearingDeg, modifier)
}

@Composable
private fun ReceivedGroupPhoto(
    bitmap: ImageBitmap,
    bearingDeg: Double?,
    modifier: Modifier,
) {
    val description = stringResource(R.string.group_photo_received)
    Box(
        modifier
            .fillMaxWidth()
            .height(RECEIVED_HEIGHT)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.toolMap.tile),
    ) {
        Image(
            bitmap,
            contentDescription = description,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        bearingDeg?.let { BearingChip(it, Modifier.align(Alignment.BottomStart).padding(8.dp), fontSize = 15.sp) }
    }
}

private val RECEIVED_HEIGHT = 170.dp
private val THUMB_WIDTH = 112.dp
private val SUB_SPACING = 0.sp
private const val THUMB_PX = 320
private const val THUMB_RATIO = 4f / 3f
private const val BYTES_PER_KO = 1024f
