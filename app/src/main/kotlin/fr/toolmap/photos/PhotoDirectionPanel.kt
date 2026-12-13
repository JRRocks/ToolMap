package fr.toolmap.photos

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.geo.Navigation
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.map.MenuIcons
import fr.toolmap.map.PanelBand
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.toolMap

/**
 * The panel of « Direction de la photo » (`docs/specs/waypoint-photos.md` § 5, preview `02-direction.png`, Q20 A): the
 * petrol band with ? and ✕, the thumbnail (96 × 72 dp), the bearing in large, « Suit la boussole du téléphone », the help and
 * « Garder la direction ». [bearingDeg] is `null` while the compass has not answered yet.
 */
@Composable
fun PhotoDirectionPanel(
    photo: WaypointPhoto,
    bearingDeg: Double?,
    onKeep: () -> Unit,
    onClose: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fmt = LocalFormats.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp)),
        color = MaterialTheme.toolMap.panel,
        shadowElevation = 8.dp,
    ) {
        Column {
            PanelBand(title = stringResource(R.string.photo_direction_title)) {
                IconButton(onClick = onHelp) {
                    Icon(MenuIcons.Help, contentDescription = stringResource(R.string.menu_help))
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.photo_direction_close))
                }
            }
            Row(
                Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Thumbnail(photo)
                Spacer(Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        bearingDeg?.let {
                            stringResource(R.string.photo_direction_value, fmt.bearing(it), Navigation.compassPoint(it))
                        } ?: "—",
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 36.sp, lineHeight = 44.sp),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // A turquoise disc whose needle lets the panel show through (preview `02-direction.png`).
                        Icon(
                            PhotoIcons.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.toolMap.accent,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.photo_follows_compass),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Text(
                stringResource(R.string.photo_direction_help),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
            )
            Button(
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
