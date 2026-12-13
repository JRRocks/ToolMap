package fr.toolmap.datalayers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.download.formatBytes
import fr.toolmap.maps.DataAreaFigures
import fr.toolmap.maps.DataAreaRow
import fr.toolmap.maps.SaveAreaUi
import fr.toolmap.ui.CheckRow
import java.time.Instant
import java.time.ZoneId

/**
 * « Données » of « Enregistrer une zone » (P41.13.3, aperçu 10-enregistrer-zone-A, spec § 6): under « Cartes », a line
 * folded like it (« Zones de quiétude de la faune · 1 sur 1 ») that unfolds one row per data layer of the stack, checked
 * by default, written like a map's (what will be kept, then the weight), without a zoom strip: the data do not depend
 * on the zoom. Nothing when the stack has no data layer.
 */
@Composable
fun SaveAreaData(
    ui: SaveAreaUi,
    onChecked: (DataAreaRow, Boolean) -> Unit,
) {
    if (ui.dataRows.isEmpty()) return
    var unfolded by rememberSaveable { mutableStateOf(false) }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    DataLine(ui.dataRows, unfolded) { unfolded = !unfolded }
    if (!unfolded) return
    ui.dataRows.forEachIndexed { index, row ->
        if (index > 0) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(start = 52.dp, end = 16.dp),
            )
        }
        CheckRow(
            checked = row.checked,
            onCheckedChange = { onChecked(row, it) },
            modifier = Modifier.padding(start = 4.dp, end = 16.dp, top = 2.dp, bottom = 6.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    row.name,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    dataDetail(row, ui.dataFigures[row.set] ?: DataAreaFigures.Computing),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DataLine(
    rows: List<DataAreaRow>,
    unfolded: Boolean,
    onToggle: () -> Unit,
) {
    val checked = rows.filter { it.checked }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .toggleable(value = unfolded, role = Role.Button, onValueChange = { onToggle() })
                .padding(start = 16.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(DataLayerIcons.Database, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
        Column(Modifier.weight(1f).padding(start = 20.dp)) {
            Text(stringResource(R.string.sa_data), style = MaterialTheme.typography.bodyLarge)
            Text(
                listOfNotNull(
                    checked.joinToString(", ") { it.name }.ifEmpty { null },
                    pluralStringResource(R.plurals.sa_maps_count, rows.size, checked.size, rows.size),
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

/** « 4 zones · 9 Ko · Biodiv'Sports du 08/12/2026 », « Aucune zone ici · Biodiv'Sports du 08/12/2026 » (spec § 6). */
@Composable
private fun dataDetail(
    row: DataAreaRow,
    figures: DataAreaFigures,
): String {
    if (!row.checked) return stringResource(R.string.sa_row_unchecked)
    return when (figures) {
        DataAreaFigures.Computing -> {
            stringResource(R.string.sa_data_computing)
        }

        DataAreaFigures.TooWide -> {
            stringResource(R.string.sa_data_too_wide)
        }

        DataAreaFigures.NoAnswer -> {
            stringResource(R.string.sa_data_no_answer)
        }

        is DataAreaFigures.Quiet -> {
            val day = date(Instant.ofEpochMilli(figures.figures.dataTime).atZone(ZoneId.systemDefault()).toLocalDate())
            val zones = figures.figures.zones
            if (zones == 0) {
                stringResource(R.string.sa_data_quiet_none, day)
            } else {
                pluralStringResource(R.plurals.sa_data_quiet, zones, zones, formatBytes(figures.figures.bytes), day)
            }
        }
    }
}
