package fr.toolmap.datalayers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.geo.NavTarget
import fr.toolmap.core.geo.Navigation
import fr.toolmap.core.network.AntennaSite
import fr.toolmap.core.network.AntennaSummary
import fr.toolmap.draw.RouteIcons
import fr.toolmap.map.ActionTile
import fr.toolmap.map.ActionTiles
import fr.toolmap.map.AntennaLayers
import fr.toolmap.map.MenuIcons
import fr.toolmap.map.PANEL_INSET
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.tracks.BearingReading
import fr.toolmap.ui.LocalFormats
import java.time.LocalDate

/** What the sheet of an antenna says (aperçu 06-fiche-antenne), also the description of a waypoint made from it. */
data class AntennaText(
    val title: String,
    /** « Free : 4G, 5G », one line per group of operators. */
    val operators: List<String>,
    /** « Hauteur 21 m · 3 secteurs : 200°, 240°, 340° », or `null` when the ANFR gives neither. */
    val figures: String?,
    /** The dates of service, the number of the support and the date of the file, in small. */
    val notes: List<String>,
) {
    /** The text a waypoint made from the antenna keeps (« Créer un waypoint »). */
    val description: String get() = (operators + listOfNotNull(figures) + notes).joinToString("\n")
}

/** The texts of the sheet of [site], the operator [shown] first; [fileDate] is the date of the file of the ANFR. */
@Composable
fun antennaText(
    site: AntennaSite,
    shown: NetworkParams.Operator,
    fileDate: LocalDate?,
): AntennaText {
    val first = shown.takeIf { it != NetworkParams.Operator.ALL }
    val and = stringResource(R.string.antenna_and)
    val generation = stringResource(R.string.antenna_generation)
    val operators =
        AntennaSummary.groups(site, first).map { g ->
            stringResource(
                R.string.antenna_generations,
                joined(g.operators.map { operatorName(it) }, and),
                g.generations.joinToString(", ") { generation.format(it) },
            )
        }
    val height = site.heightMeters?.let { stringResource(R.string.antenna_height, LocalFormats.current.elevation(it)) }
    val sectors = AntennaSummary.sectors(site)
    val sectorText =
        sectors.takeIf { it.isNotEmpty() }?.let {
            pluralStringResource(R.plurals.antenna_sectors, it.size, it.size, it.joinToString(", ") { a -> "$a°" })
        }
    val since =
        AntennaSummary.since(site, first).mapIndexed { i, (operator, day) ->
            stringResource(
                if (i == 0) R.string.antenna_since_first else R.string.antenna_since_next,
                operatorName(operator),
                date(day),
            )
        }
    val support =
        listOfNotNull(
            stringResource(R.string.antenna_support, site.supportId),
            fileDate?.let { stringResource(R.string.antenna_file, date(it)) },
        ).joinToString(" · ")
    val place = site.place.trim()
    return AntennaText(
        title =
            if (place.isEmpty()) {
                stringResource(
                    R.string.antenna,
                )
            } else {
                stringResource(R.string.antenna_title, place)
            },
        operators = operators,
        figures = listOfNotNull(height, sectorText).joinToString(" · ").ifEmpty { null },
        notes = listOfNotNull(since.joinToString(", ").ifEmpty { null }, support),
    )
}

/** « Bouygues Telecom et SFR », « Orange, SFR et Free ». */
private fun joined(
    names: List<String>,
    and: String,
): String = if (names.size < 2) names.joinToString() else names.dropLast(1).joinToString(", ") + " $and " + names.last()

/**
 * The sheet of an antenna tapped on the map (P41.12.5, spec § 4.7, aperçu 06-fiche-antenne): the sheet of a waypoint,
 * turquoise disc and antenna, « Antenne · <lieu-dit> » and its coordinates; in place of the description, what the ANFR
 * says; the distance and the bearing from the position, « Aller vers ce point », « Alerte de proximité » and « Créer un
 * waypoint » (in place of « Modifier »: an antenna of the ANFR is not edited).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AntennaSheet(
    site: AntennaSite,
    text: AntennaText,
    /** The position of the user, when known. */
    from: Pair<Double, Double>?,
    onGoTo: () -> Unit,
    onWatch: () -> Unit,
    onCreateWaypoint: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        AntennaSheetContent(site, text, from, onGoTo, onWatch, onCreateWaypoint)
    }
}

/** What [AntennaSheet] holds, apart from the sheet itself (shown alone by the tests). */
@Composable
internal fun AntennaSheetContent(
    site: AntennaSite,
    text: AntennaText,
    from: Pair<Double, Double>?,
    onGoTo: () -> Unit,
    onWatch: () -> Unit,
    onCreateWaypoint: () -> Unit,
) {
    val fmt = LocalFormats.current
    val inset = Modifier.padding(horizontal = PANEL_INSET + 4.dp)
    Column(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = PANEL_INSET + 4.dp, end = 4.dp, top = 2.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Color(AntennaLayers.TEAL)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    DataLayerIcons.Antenna,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    fmt.position(site.lat, site.lon).text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        text.operators.forEach { Text(it, style = MaterialTheme.typography.bodyLarge, modifier = inset) }
        text.figures?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = inset,
            )
        }
        text.notes.forEach {
            Text(
                it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = inset,
            )
        }
        if (from != null) {
            Spacer(Modifier.size(4.dp))
            BearingReading(Navigation.guide(from.first, from.second, NavTarget(site.lat, site.lon)))
        }
        Button(
            onClick = onGoTo,
            modifier =
                Modifier.fillMaxWidth().padding(
                    horizontal = PANEL_INSET,
                    vertical = 4.dp,
                ).heightIn(min = 48.dp),
        ) {
            Icon(SettingsIcons.NearMe, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(stringResource(R.string.tracks_go_to), modifier = Modifier.padding(start = 8.dp))
        }
        ActionTiles {
            ActionTile(MenuIcons.Bell, stringResource(R.string.tracks_watch), onClick = onWatch)
            ActionTile(
                RouteIcons.AddLocationAlt,
                stringResource(R.string.antenna_create_waypoint),
                onClick = onCreateWaypoint,
            )
        }
    }
}
