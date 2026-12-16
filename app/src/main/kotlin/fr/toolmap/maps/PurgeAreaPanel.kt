package fr.toolmap.maps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.download.formatBytes
import fr.toolmap.map.FoldableContent
import fr.toolmap.map.MenuIcons
import fr.toolmap.map.PanelBand
import fr.toolmap.map.PanelFold
import fr.toolmap.ui.CheckRow
import fr.toolmap.ui.theme.AlertDialog
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap
import kotlin.math.roundToInt

private val ROWS_MAX_HEIGHT = 216.dp

/**
 * The sheet of « Effacer une zone » (`docs/specs/library-create-purge.md` § 2, Q15 A, Q16 A, preview `12-purge-A.png`):
 * the same form as « Enregistrer une zone »: what the frame holds in large with the room left on the phone, « 36 tuiles
 * à effacer », the zooms on a slider with two ends, the maps folded in one line, and « Effacer la zone » in petrol. While
 * erasing, the button is the progress (`12-purge-effacement.png`, `12-purge-compactage.png`).
 */
@Composable
fun PurgeAreaPanel(
    ui: PurgeAreaUi,
    freeBytes: Long?,
    onZooms: (IntRange) -> Unit,
    onChecked: (String, Boolean) -> Unit,
    onErase: () -> Unit,
    onClose: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
    /** Reduced to its band, which says what the frame holds (question 9 of the test version, answer A). */
    fold: PanelFold? = null,
) {
    var unfolded by rememberSaveable { mutableStateOf(false) }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp)),
        color = MaterialTheme.toolMap.panel,
        shadowElevation = 8.dp,
    ) {
        Column {
            val folded = fold?.folded == true
            PanelBand(
                title = stringResource(R.string.purge_band),
                fold = fold?.copy(subtitle = purgeSummary(ui)),
                close = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.purge_close))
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
                PurgeWeight(ui, freeBytes)
                ZoomsRow(ui, onZooms)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PurgeMapsLine(ui, unfolded) { unfolded = !unfolded }
                if (unfolded) {
                    Column(Modifier.heightIn(max = ROWS_MAX_HEIGHT).verticalScroll(rememberScrollState())) {
                        ui.shownRows().forEachIndexed { index, row ->
                            if (index > 0) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                                )
                            }
                            PurgeMapRow(row, enabled = ui.progress == null) { onChecked(row.storageId, it) }
                        }
                    }
                }
                val modifierButton =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp)
                        .heightIn(min = 48.dp)
                val progress = ui.progress
                if (progress == null) {
                    Button(onClick = onErase, enabled = ui.canErase, modifier = modifierButton) {
                        Text(stringResource(R.string.purge_erase))
                    }
                } else {
                    PurgeProgressButton(progress.done, progress.total, progress.compacting, modifierButton)
                }
            }
        }
    }
}

/**
 * « 1,0 Mo · 36 tuiles à effacer »: the large figure of the panel and the line under it (or « Calcul… », « Aucune tuile
 * stockée… »), which its band says once reduced (question 9 of the test version, answer A).
 */
@Composable
private fun purgeSummary(ui: PurgeAreaUi): String {
    val figures = ui.figures
    return when {
        figures == null -> {
            stringResource(R.string.purge_counting)
        }

        figures.tiles == 0L -> {
            stringResource(R.string.purge_nothing)
        }

        else -> {
            formatBytes(figures.bytes) + " · " +
                stringResource(R.string.purge_to_erase, tilesText(LocalResources.current, figures.tiles))
        }
    }
}

/** « 1,0 Mo » in large with « 5,7 Go libres », then « 36 tuiles à effacer »; « Calcul… » while counted. */
@Composable
private fun PurgeWeight(
    ui: PurgeAreaUi,
    freeBytes: Long?,
) {
    val resources = LocalResources.current
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val figures = ui.figures
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Box(Modifier.weight(1f)) {
                when {
                    figures == null -> {
                        Text(
                            stringResource(R.string.purge_counting),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }

                    figures.tiles == 0L -> {
                        Text(
                            stringResource(R.string.purge_nothing),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }

                    else -> {
                        Text(
                            formatBytes(figures.bytes),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
            if (freeBytes != null && freeBytes > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
                ) {
                    Icon(
                        MapsIcons.PhoneAndroid,
                        contentDescription = null,
                        tint = muted,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        stringResource(R.string.sa_free, formatBytes(freeBytes)),
                        style = MaterialTheme.typography.bodySmall,
                        color = muted,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
        }
        if (figures != null && figures.tiles > 0L) {
            Text(
                stringResource(R.string.purge_to_erase, tilesText(resources, figures.tiles)),
                style = MaterialTheme.typography.bodyMedium,
                color = muted,
            )
        }
    }
}

/** « Zooms » and « 13 à 17 », then the slider with two ends over the stored zooms. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ZoomsRow(
    ui: PurgeAreaUi,
    onZooms: (IntRange) -> Unit,
) {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.purge_zooms),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                if (ui.zooms.first == ui.zooms.last) {
                    "${ui.zooms.first}"
                } else {
                    stringResource(R.string.purge_zoom_range, ui.zooms.first, ui.zooms.last)
                },
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (ui.zoomCeiling > ui.zoomFloor) {
            RangeSlider(
                value = ui.zooms.first.toFloat()..ui.zooms.last.toFloat(),
                onValueChange = { onZooms(it.start.roundToInt()..it.endInclusive.roundToInt()) },
                valueRange = ui.zoomFloor.toFloat()..ui.zoomCeiling.toFloat(),
                steps = (ui.zoomCeiling - ui.zoomFloor - 1).coerceAtLeast(0),
            )
        }
    }
}

/** « Cartes » folded: the names of the maps checked and how many of the maps offered they are. */
@Composable
private fun PurgeMapsLine(
    ui: PurgeAreaUi,
    unfolded: Boolean,
    onToggle: () -> Unit,
) {
    val shown = ui.shownRows()
    val checked = shown.filter { it.checked }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .toggleable(value = unfolded, role = Role.Button, onValueChange = { onToggle() })
                .padding(start = 16.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(MapsIcons.Layers, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
        Column(Modifier.weight(1f).padding(start = 20.dp)) {
            Text(stringResource(R.string.sa_maps), style = MaterialTheme.typography.bodyLarge)
            Text(
                listOfNotNull(
                    checked.joinToString(", ") { it.name }.ifEmpty { null },
                    pluralStringResource(R.plurals.sa_maps_count, shown.size, checked.size, shown.size),
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            if (unfolded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
            contentDescription = stringResource(if (unfolded) R.string.am_collapse else R.string.am_expand),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PurgeMapRow(
    row: PurgeRow,
    enabled: Boolean,
    onChecked: (Boolean) -> Unit,
) {
    val resources = LocalResources.current
    val figures = row.figures
    CheckRow(
        checked = row.checked,
        onCheckedChange = { if (enabled) onChecked(it) },
        modifier = Modifier.padding(start = 4.dp, end = 16.dp, top = 2.dp, bottom = 6.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(row.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                listOfNotNull(
                    when {
                        figures == null -> {
                            stringResource(R.string.purge_counting)
                        }

                        figures.tiles == 0L -> {
                            stringResource(R.string.purge_row_none)
                        }

                        else -> {
                            stringResource(
                                R.string.purge_row,
                                tilesText(resources, figures.tiles),
                                formatBytes(figures.bytes),
                            )
                        }
                    },
                    if (row.sharedBy >
                        1
                    ) {
                        pluralStringResource(R.plurals.storage_shared, row.sharedBy, row.sharedBy)
                    } else {
                        null
                    },
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * The button turned into the progress: tonal, filling as the tiles go (« Effacement… 24 sur 36 tuiles »), then a bar
 * without end for « Compactage du fichier… ».
 */
@Composable
private fun PurgeProgressButton(
    done: Int,
    total: Int,
    compacting: Boolean,
    modifier: Modifier,
) {
    val tonal = MaterialTheme.colorScheme.secondaryContainer
    val fill = MaterialTheme.colorScheme.primary.copy(alpha = FILL_ALPHA)
    val fraction = if (total > 0) done.toFloat() / total else 0f
    Box(
        modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(tonal)
            .drawBehind { if (!compacting) drawRect(fill, size = size.copy(width = size.width * fraction)) },
        contentAlignment = Alignment.Center,
    ) {
        if (compacting) {
            LinearProgressIndicator(
                modifier = Modifier.matchParentSize(),
                color = fill,
                trackColor = tonal,
                gapSize = 0.dp,
            )
        }
        Text(
            if (compacting) {
                stringResource(R.string.purge_compacting)
            } else {
                stringResource(R.string.purge_erasing, done, total)
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(vertical = 14.dp),
        )
    }
}

private const val FILL_ALPHA = 0.18f

/**
 * The confirmation (preview `12-purge-confirmation.png`): the map in title, « Effacer 36 tuiles (1,0 Mo) de
 * « OpenStreetMap » dans le cadre, zooms 13 à 17 ? … », a sentence more for a shared storage; Annuler · Confirmer.
 */
@Composable
fun PurgeConfirmDialog(
    ui: PurgeAreaUi,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val resources = LocalResources.current
    val names = ui.checked.map { it.name }
    val figures = ui.figures ?: return
    val text =
        buildString {
            append(
                stringResource(
                    R.string.purge_confirm,
                    tilesText(resources, figures.tiles),
                    formatBytes(figures.bytes),
                    names.joinToString(", ") { "« $it »" },
                    ui.zooms.first,
                    ui.zooms.last,
                ),
            )
            if (ui.sharedBy > 1) {
                append(" ")
                append(pluralStringResource(R.plurals.purge_confirm_shared, ui.sharedBy, ui.sharedBy))
            }
        }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(names.joinToString(", ")) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.storage_confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
