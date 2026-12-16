package fr.toolmap.photos

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.geo.Navigation
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.map.FoldableContent
import fr.toolmap.map.MenuIcons
import fr.toolmap.map.PanelBand
import fr.toolmap.map.PanelFold
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.PillButton
import fr.toolmap.ui.theme.toolMap
import java.util.Locale

/** Where the bearing of « Direction de la photo » comes from (§ 5, preview `02-direction-etats.png`). */
enum class DirectionState {
    /** « Suit la boussole du téléphone ». */
    COMPASS,

    /** « Boussole à calibrer : faites des huit avec le téléphone »: following a compass that is not precise. */
    COMPASS_ROUGH,

    /** « Réglée à la main »: a finger turned the cone; a touch puts it back on the compass. */
    BY_HAND,

    /** « Lue dans la photo »: the bearing of the EXIF, the cone fixed; a touch puts it on the compass. */
    FROM_EXIF,
}

/**
 * The panel of « Direction de la photo » (`docs/specs/waypoint-photos.md` § 5, previews `02-direction.png` and
 * `02-direction-etats.png`, Q20 A): the petrol band with ? and ✕, the thumbnail (96 × 72 dp), the bearing in large, the
 * line of [state], the help and « Garder la direction ». [bearingDeg] is `null` while the compass has not answered yet.
 * [onCompass] is the touch of the line of state when it is not on the compass.
 */
@Composable
fun PhotoDirectionPanel(
    photo: WaypointPhoto,
    bearingDeg: Double?,
    onKeep: () -> Unit,
    onClose: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    state: DirectionState = DirectionState.COMPASS,
    onCompass: () -> Unit = {},
    /** Reduced to its band, which says the bearing and where it comes from (question 9 of the test version). */
    fold: PanelFold? = null,
) {
    val fmt = LocalFormats.current
    val value =
        bearingDeg?.let {
            stringResource(R.string.photo_direction_value, fmt.bearing(it), Navigation.compassPoint(it))
        } ?: "—"
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp)),
        color = MaterialTheme.toolMap.panel,
        shadowElevation = 8.dp,
    ) {
        Column {
            val folded = fold?.folded == true
            PanelBand(
                title = stringResource(R.string.photo_direction_title),
                // « 45° NE · suit la boussole du téléphone ».
                fold =
                    fold?.copy(
                        subtitle = value + " · " + stateText(state).replaceFirstChar { it.lowercase(Locale.FRENCH) },
                    ),
                close = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.photo_direction_close))
                    }
                },
            ) {
                // « ? » goes with the panel and comes back with it.
                if (!folded) {
                    IconButton(onClick = onHelp) {
                        Icon(MenuIcons.Help, contentDescription = stringResource(R.string.menu_help))
                    }
                }
            }
            FoldableContent(folded) {
                Row(
                    Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Thumbnail(photo)
                    Spacer(Modifier.width(16.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            value,
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 36.sp, lineHeight = 44.sp),
                        )
                        StateLine(state, onCompass)
                    }
                }
                Text(
                    stringResource(R.string.photo_direction_help),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
                )
                PillButton(
                    onClick = onKeep,
                    enabled = bearingDeg != null,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 16.dp)
                            .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.photo_keep_direction))
                }
            }
        }
    }
}

/** The line of state under the bearing: its icon, its text, and for the hand and the EXIF a touch to the compass. */
@Composable
private fun StateLine(
    state: DirectionState,
    onCompass: () -> Unit,
) {
    val grey = MaterialTheme.colorScheme.onSurfaceVariant
    val rough = if (MaterialTheme.colorScheme.surface.luminance() < HALF) ROUGH_DARK else ROUGH_LIGHT
    val (icon: ImageVector, tint: Color) =
        when (state) {
            // A turquoise disc whose needle lets the panel show through (preview `02-direction.png`).
            DirectionState.COMPASS -> PhotoIcons.Explore to MaterialTheme.toolMap.accent

            DirectionState.COMPASS_ROUGH -> PhotoIcons.CompassCalibration to rough

            DirectionState.BY_HAND -> PhotoIcons.TouchApp to grey

            DirectionState.FROM_EXIF -> PhotoIcons.Image to grey
        }
    val text = stateText(state)
    val touchable = state == DirectionState.BY_HAND || state == DirectionState.FROM_EXIF
    val back = stringResource(R.string.photo_back_to_compass)
    Row(
        modifier =
            if (touchable) {
                Modifier.clickable(onClickLabel = back, role = Role.Button, onClick = onCompass)
            } else {
                Modifier
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (state == DirectionState.COMPASS_ROUGH) rough else grey,
        )
    }
}

/** « Suit la boussole du téléphone », « Réglée à la main »…: where the bearing comes from. */
@Composable
private fun stateText(state: DirectionState): String =
    stringResource(
        when (state) {
            DirectionState.COMPASS -> R.string.photo_follows_compass
            DirectionState.COMPASS_ROUGH -> R.string.photo_compass_rough
            DirectionState.BY_HAND -> R.string.photo_set_by_hand
            DirectionState.FROM_EXIF -> R.string.photo_from_exif
        },
    )

/** The dark yellow of « Boussole à calibrer » (preview `02-direction-etats.png`), and its light form in dark theme. */
private val ROUGH_LIGHT = Color(0xFF9A6A00)
private val ROUGH_DARK = Color(0xFFE6BC5C)
private const val HALF = 0.5f

@Composable
private fun Thumbnail(photo: WaypointPhoto) {
    val px = with(LocalDensity.current) { 96.dp.roundToPx() }
    val image by rememberThumbnail(photo, px)
    Box(
        Modifier
            .size(width = 96.dp, height = 72.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.toolMap.tile),
    ) {
        image?.let {
            Image(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
    }
}
