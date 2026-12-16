package fr.toolmap.map

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.geo.CoordinateFormat
import fr.toolmap.core.geo.Navigation
import fr.toolmap.core.network.CoverageClass
import fr.toolmap.core.terrain.AspectRose
import fr.toolmap.core.terrain.TerrainPoint
import fr.toolmap.datalayers.DataLayerIcons
import fr.toolmap.datalayers.operatorName
import fr.toolmap.download.formatBytes
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.DropdownMenu
import fr.toolmap.ui.theme.toolMap
import fr.toolmap.waypoints.FormatButton

/**
 * The quick menu of the centre point (F1, ADR-043), as the menu of a point in AlpineQuest. Since P14.10 it starts with
 * the point itself, in the tinted block of the waypoint dialog: its coordinates in a format chosen on the spot, and the
 * altitude of the relief there; a touch on the block copies the coordinates. Then four commands for the point (« Soleil et vue d'ici » since P41.4.5), and
 * three icons: copy, share and « Ouvrir avec » (ADR-044). A small arrow under the menu points at the centre. The
 * commands use the engines of the long press and of the main menu, so that the ways to reach them do the same thing.
 */
@Composable
fun CenterQuickMenu(
    lat: Double,
    lon: Double,
    terrainElevation: suspend (lat: Double, lon: Double) -> Double?,
    /** The slope and aspect there, from the same relief (P41.1, Q15): « 1844 m · pente 5° S · relief ». */
    terrainSlope: suspend (lat: Double, lon: Double) -> TerrainPoint?,
    onTarget: () -> Unit,
    onWaypoint: () -> Unit,
    onMeasure: () -> Unit,
    /** « Soleil et vue d'ici » (P41.4.5, question 1 b): the tool on this point. */
    onRelief: () -> Unit,
    onCopy: (String) -> Unit,
    onOpenWith: () -> Unit,
    /** The line of the network (P41.12.8, spec § 4.8), when the layer is in the stack. */
    network: CenterNetwork? = null,
) {
    val fmt = LocalFormats.current
    var system by remember { mutableStateOf(fmt.coordinates) }
    var formats by remember { mutableStateOf(false) }
    val coordinates = CoordinateFormat.format(system, lat, lon).text
    // (false, null) while the relief is asked; then true with its altitude, or with nothing when it does not know.
    val relief by produceState<Pair<Boolean, Double?>>(false to null, lat, lon) {
        value = true to terrainElevation(lat, lon)
    }
    val slope by produceState<TerrainPoint?>(null, lat, lon) { value = terrainSlope(lat, lon) }
    val color = MaterialTheme.toolMap.panel
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.widthIn(min = 260.dp, max = 320.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = color,
            shadowElevation = 8.dp,
        ) {
            Column(Modifier.padding(vertical = 8.dp)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.toolMap.tile)
                        .clickable(role = Role.Button) { onCopy(coordinates) }
                        .padding(start = 12.dp, top = 4.dp, bottom = 8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Place, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            coordinates,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        FormatButton(system = system, expanded = formats, onExpand = { formats = it }) {
                            system = it
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painterResource(R.drawable.ic_wp_peak),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        val (asked, meters) = relief
                        Text(
                            when {
                                !asked -> {
                                    stringResource(R.string.waypoint_altitude_pending)
                                }

                                meters == null -> {
                                    stringResource(R.string.waypoint_altitude_unknown)
                                }

                                else -> {
                                    listOfNotNull(
                                        fmt.elevation(meters),
                                        slope?.let { slopeText(it) },
                                        stringResource(R.string.waypoint_altitude_terrain),
                                    ).joinToString(" · ")
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (network != null) NetworkLine(network, lat, lon)
                }
                MenuRow(stringResource(R.string.point_target), icon = MenuIcons.Target, onClick = onTarget)
                MenuRow(stringResource(R.string.point_waypoint), icon = MenuIcons.AddLocation, onClick = onWaypoint)
                MenuRow(stringResource(R.string.point_measure), icon = MenuIcons.Measure, onClick = onMeasure)
                MenuRow(
                    stringResource(R.string.point_relief),
                    icon = MenuIcons.SunMountain,
                    trailing = {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    onClick = onRelief,
                )
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                    PointIcon(MenuIcons.Copy, stringResource(R.string.point_copy)) { onCopy(coordinates) }
                    PointIcon(MenuIcons.OpenWith, stringResource(R.string.point_open_with), onOpenWith)
                }
            }
        }
        // The tip that points at the centre point, under the menu.
        Canvas(Modifier.size(width = 18.dp, height = 8.dp)) {
            val tip =
                Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width / 2, size.height)
                    close()
                }
            drawPath(tip, color)
        }
    }
}

/** An icon with its name under it, for the row of icons of the quick menu: the icons share the width of the row. */
@Composable
private fun RowScope.PointIcon(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        Modifier.weight(1f).clickable(role = Role.Button, onClick = onClick).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 1)
    }
}

/** Puts [text] on the clipboard, for « Copier » of the coordinates. */
internal fun copyToClipboard(
    context: Context,
    text: String,
) {
    context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText(null, text))
}

/** Hands [text] to the system share sheet, under [title]. */
internal fun shareText(
    context: Context,
    title: String,
    text: String,
) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

/**
 * « pente 5° S »: the slope of the ground in whole degrees, without a sign (not the format of the elevation profile,
 * spec P41 § 4.1), and its aspect; « pente 2° » on flat ground (under 5°, no aspect).
 */
@Composable
private fun slopeText(point: TerrainPoint): String {
    val index = AspectRose.indexOf(point.aspect)
    return if (index < 0) {
        stringResource(R.string.point_slope, point.slope)
    } else {
        stringResource(R.string.point_slope_aspect, point.slope, Navigation.POINTS[index])
    }
}

/** What the network line of the centre point reads (P41.12.8): the classes of the computed levels under it. */
data class CenterNetworkFacts(
    /** The operator shown by the layer (chosen, else that of the SIM card). */
    val operator: NetworkParams.Operator,
    /** The class of each operator and of « tous les réseaux » here, `null` where nothing was computed. */
    val classes: Map<NetworkParams.Operator, CoverageClass?>,
) {
    val computed: Boolean get() = classes[operator] != null
}

/** The network line of the centre point and its options (P41.12.8, aperçus 05-point-central-ligne, -options). */
class CenterNetwork(
    val facts: suspend (lat: Double, lon: Double) -> CenterNetworkFacts,
    /** The elevations « Calculer ici » fetches, for « ≈ 4,4 Mo ». */
    val computeBytes: Long,
    /** Offline or a computation under way: « Calculer ici » is greyed. */
    val computeEnabled: Boolean,
    /** Goes up when levels were computed: the line reads them again. */
    val generation: Long,
    val onNearest: () -> Unit,
    val onCompute: () -> Unit,
    val onSettings: () -> Unit,
)

@Composable
private fun NetworkLine(
    network: CenterNetwork,
    lat: Double,
    lon: Double,
) {
    val facts by produceState<CenterNetworkFacts?>(null, lat, lon, network.generation) {
        value = network.facts(lat, lon)
    }
    var options by remember { mutableStateOf(false) }
    var everyOperator by remember { mutableStateOf(false) }
    val known = facts ?: return
    Box {
        Column(Modifier.clickable(role = Role.Button) { options = true }) {
            val lines =
                when {
                    !known.computed -> {
                        listOf(stringResource(R.string.network_compute_title))
                    }

                    everyOperator -> {
                        NetworkParams.Operator.entries
                            .filter { it != NetworkParams.Operator.ALL }
                            .map { operatorName(it) + " : " + className(known.classes[it]) }
                    }

                    known.operator == NetworkParams.Operator.ALL -> {
                        listOf(operatorName(known.operator) + " : " + className(known.classes[known.operator]))
                    }

                    else -> {
                        listOf(
                            operatorName(known.operator) + " : " + className(known.classes[known.operator]) + " · " +
                                operatorName(NetworkParams.Operator.ALL) + " : " +
                                className(known.classes[NetworkParams.Operator.ALL]),
                        )
                    }
                }
            lines.forEachIndexed { i, text ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (i == 0) {
                        Icon(DataLayerIcons.Antenna, contentDescription = null, modifier = Modifier.size(18.dp))
                    } else {
                        Spacer(Modifier.width(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (i == 0) {
                        Icon(
                            Icons.Filled.ArrowDropDown,
                            contentDescription = stringResource(R.string.center_network_options),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
        DropdownMenu(expanded = options, onDismissRequest = { options = false }) {
            fun close(action: () -> Unit): () -> Unit =
                {
                    options = false
                    action()
                }
            if (known.computed) {
                OptionItem(
                    MenuIcons.Navigation,
                    stringResource(R.string.center_network_nearest),
                    onClick = close(network.onNearest),
                )
                OptionItem(
                    MenuIcons.Bars,
                    stringResource(R.string.center_network_all),
                    onClick =
                        close {
                            everyOperator =
                                true
                        },
                )
            } else {
                OptionItem(
                    MenuIcons.Calculate,
                    stringResource(R.string.center_network_compute, formatBytes(network.computeBytes)),
                    enabled = network.computeEnabled,
                    onClick = close(network.onCompute),
                )
            }
            OptionItem(
                MenuIcons.Tune,
                stringResource(R.string.center_network_settings),
                onClick = close(network.onSettings),
            )
        }
    }
}

@Composable
private fun OptionItem(
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        enabled = enabled,
        onClick = onClick,
    )
}

/** « bon », « moyen », « faible », « aucun » (the words of the legend). */
@Composable
private fun className(cls: CoverageClass?): String =
    stringResource(
        when (cls) {
            CoverageClass.GOOD -> R.string.network_class_good
            CoverageClass.FAIR -> R.string.network_class_medium
            CoverageClass.WEAK -> R.string.network_class_weak
            CoverageClass.NONE, null -> R.string.network_class_none
        },
    )
