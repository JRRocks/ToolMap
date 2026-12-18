package fr.toolmap.waypoints

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.track.IconZoom
import fr.toolmap.ui.theme.AlertDialog

/** What a setting of [IconZoom] reads as on a button: « comme le dossier », « toujours pleine », « zoom 14 ». */
@Composable
fun iconZoomShort(
    value: Int?,
    folder: Boolean,
): String =
    when (value) {
        null -> {
            stringResource(
                if (folder) R.string.icon_zoom_short_inherit_folder else R.string.icon_zoom_short_inherit,
            )
        }

        IconZoom.NEVER -> {
            stringResource(R.string.icon_zoom_short_never)
        }

        else -> {
            stringResource(R.string.icon_zoom_short_level, value)
        }
    }

/**
 * « Taille de l'icône au dézoom » (2026-12-18): the zoom down to which a waypoint icon ([folder] false) or the icons of a
 * folder's waypoints ([folder] true) keep their full size. `null` takes the folder's (the parent folder's).
 */
@Composable
fun IconZoomDialog(
    title: String,
    current: Int?,
    folder: Boolean,
    onPick: (Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    val choices: List<Int?> = listOf(null, IconZoom.NEVER) + IconZoom.ZOOMS.toList()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.icon_zoom_explain),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(choices) { value ->
                        val label =
                            when (value) {
                                null -> {
                                    stringResource(
                                        if (folder) R.string.icon_zoom_inherit_folder else R.string.icon_zoom_inherit,
                                    )
                                }

                                IconZoom.NEVER -> {
                                    stringResource(R.string.icon_zoom_never)
                                }

                                else -> {
                                    stringResource(R.string.icon_zoom_level, value)
                                }
                            }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(selected = value == current, role = Role.RadioButton) { onPick(value) },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = value == current, onClick = null)
                            Text(label, modifier = Modifier.padding(start = 8.dp, top = 10.dp, bottom = 10.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
