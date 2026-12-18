package fr.toolmap.waypoints

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.geo.CoordinateFormat
import fr.toolmap.core.geo.CoordinateParser
import fr.toolmap.core.geo.CoordinateSystem
import fr.toolmap.core.geo.ParsedCoordinate
import fr.toolmap.core.track.Waypoint
import fr.toolmap.core.track.WaypointInk
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.core.track.WaypointSymbols
import fr.toolmap.map.MenuIcons
import fr.toolmap.maps.MapsIcons
import fr.toolmap.photos.DialogPhotoBlock
import fr.toolmap.photos.PhotoIcons
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.share.ColorWheelDialog
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.AlertDialog
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.DropdownMenu
import fr.toolmap.ui.theme.FilledTonalButton
import fr.toolmap.ui.theme.OutlinedButton
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap
import kotlinx.coroutines.delay
import java.util.Locale

/** The coordinates in [system]; degrees keep six decimals so that nothing is lost. */
private fun written(
    system: CoordinateSystem,
    lat: Double,
    lon: Double,
): String =
    if (system == CoordinateSystem.DD) {
        CoordinateFormat.decimalDegrees(lat, lon, decimals = 6)
    } else {
        CoordinateFormat.format(system, lat, lon).text
    }

/** Each format with its full name (menu) and short name (button). */
internal val FORMATS =
    listOf(
        Triple(CoordinateSystem.DD, R.string.waypoint_format_dd, R.string.waypoint_format_short_dd),
        Triple(CoordinateSystem.DDM, R.string.waypoint_format_ddm, R.string.waypoint_format_short_ddm),
        Triple(CoordinateSystem.DMS, R.string.waypoint_format_dms, R.string.waypoint_format_short_dms),
        Triple(CoordinateSystem.UTM, R.string.waypoint_format_utm, R.string.waypoint_format_utm),
        Triple(CoordinateSystem.MGRS, R.string.waypoint_format_mgrs, R.string.waypoint_format_mgrs),
        Triple(CoordinateSystem.LAMBERT93, R.string.waypoint_format_lambert, R.string.waypoint_format_short_lambert),
    )

/** Below this background luminance the theme is the night one. */
private const val NIGHT_LUMINANCE = 0.5f

/** Waits this long after the last keystroke in the coordinates before asking the terrain for an altitude. */
private const val TERRAIN_DEBOUNCE_MILLIS = 400L

/** Narrower than Material's 24 dp sides, so that Cancel, Go there and Save fit on one row of a phone dialog. */
private val COMPACT_BUTTON = PaddingValues(horizontal = 14.dp, vertical = 8.dp)

private fun errorText(reason: ParsedCoordinate.Reason): Int =
    when (reason) {
        ParsedCoordinate.Reason.SYNTAX -> R.string.waypoint_error_syntax
        ParsedCoordinate.Reason.RANGE -> R.string.waypoint_error_range
        ParsedCoordinate.Reason.SEXAGESIMAL -> R.string.waypoint_error_sexagesimal
        ParsedCoordinate.Reason.AXES -> R.string.waypoint_error_axes
        ParsedCoordinate.Reason.GRID -> R.string.waypoint_error_grid
    }

/**
 * Creates or edits a waypoint. Only what serves every time is shown: symbol, name (a new waypoint gets [defaultName],
 * selected so that typing replaces it), the position on one line and its altitude (read from the terrain for a new
 * waypoint). The pencil opens the coordinates typed in any common format and the altitude; the description opens on
 * request. [center] is where the map is looking, to move an existing waypoint there. A position received in a text
 * (P41.10, question 16 A) opens a new waypoint filled: its label as [defaultName], the text as [initialDescription]
 * and, when the text gives one, [initialAltitude] (otherwise the terrain's).
 */
@Composable
fun WaypointDialog(
    initial: Waypoint?,
    start: Pair<Double, Double>,
    defaultName: String,
    center: () -> Pair<Double, Double>,
    terrainElevation: suspend (lat: Double, lon: Double) -> Double?,
    onSave: (Waypoint) -> Unit,
    onSaveAndGo: (Waypoint) -> Unit,
    onDismiss: () -> Unit,
    initialDescription: String = "",
    initialAltitude: Double? = null,
    /** Its photos (P41.14.2), `null` where the dialog does not show them; touching one opens the viewer. */
    photos: List<WaypointPhoto>? = null,
    onAddPhoto: () -> Unit = {},
    onOpenPhoto: (Int) -> Unit = {},
    /** A new waypoint of the library (P41.15.1, Q14 A): the chip under the position, which swaps it for the other. */
    origin: WaypointOrigin? = null,
    /** The fields of a new waypoint made from something on the map (an antenna, P41.12.5); `null`: empty. */
    prefill: Waypoint? = null,
) {
    val creating = initial == null
    val seed = initial ?: prefill
    val fmt = LocalFormats.current
    var name by remember {
        val text = seed?.name ?: defaultName
        mutableStateOf(
            TextFieldValue(text, selection = if (creating) TextRange(0, text.length) else TextRange(text.length)),
        )
    }
    var description by remember { mutableStateOf(seed?.desc ?: initialDescription) }
    var describing by remember { mutableStateOf(description.isNotEmpty()) }
    var symbol by remember { mutableStateOf(WaypointSymbols.canonical(seed?.sym)) }
    var picking by remember { mutableStateOf(false) }
    var color by remember { mutableStateOf(seed?.colorArgb) }
    var wheel by remember { mutableStateOf(false) }
    var iconZoom by remember { mutableStateOf(seed?.fullSizeZoom) }
    var zoomPicking by remember { mutableStateOf(false) }
    var system by remember { mutableStateOf(fmt.coordinates) }
    var formatMenu by remember { mutableStateOf(false) }
    var coordinates by remember {
        mutableStateOf(written(system, initial?.lat ?: start.first, initial?.lon ?: start.second))
    }
    var editing by remember { mutableStateOf(false) }
    var atPosition by remember { mutableStateOf(origin?.position != null) }
    var altitude by remember {
        mutableStateOf((initial?.ele ?: initialAltitude)?.let { String.format(Locale.ROOT, "%.0f", it) }.orEmpty())
    }
    // The altitude comes from the terrain until the user types one; only a new waypoint asks the terrain, and not when
    // the received text gave one.
    var altitudeTyped by remember { mutableStateOf(!creating || initialAltitude != null) }
    var fromTerrain by remember { mutableStateOf(false) }
    var lookingUp by remember { mutableStateOf(false) }

    val parsed = CoordinateParser.parse(coordinates)
    val position = parsed as? ParsedCoordinate.Success
    val altitudeValue = altitude.trim().replace(',', '.').toDoubleOrNull()
    val altitudeOk = altitude.isBlank() || altitudeValue != null

    LaunchedEffect(position?.lat, position?.lon) {
        if (altitudeTyped || position == null) return@LaunchedEffect
        if (editing) delay(TERRAIN_DEBOUNCE_MILLIS)
        lookingUp = true
        val ele =
            try {
                terrainElevation(position.lat, position.lon)
            } finally {
                lookingUp = false
            }
        if (!altitudeTyped) {
            altitude = ele?.let { String.format(Locale.ROOT, "%.0f", it) }.orEmpty()
            fromTerrain = ele != null
        }
    }

    fun build(): Waypoint? {
        if (position == null || !altitudeOk) return null
        return (initial ?: Waypoint(position.lat, position.lon)).copy(
            lat = position.lat,
            lon = position.lon,
            ele = altitudeValue,
            name = name.text.trim().takeIf { it.isNotEmpty() },
            desc = description.trim().takeIf { it.isNotEmpty() },
            sym = symbol,
            colorArgb = color,
            fullSizeZoom = iconZoom,
        )
    }

    if (wheel) {
        ColorWheelDialog(
            title = stringResource(R.string.waypoint_color_title),
            badge = { WaypointIconBadge(WaypointSymbols.iconOf(symbol), 40.dp, it) },
            initial = color ?: WaypointSymbols.iconOf(symbol).colorArgb,
            palette = WaypointInk.PALETTE,
            onPick = {
                color = it
                wheel = false
            },
            onDismiss = { wheel = false },
        )
    }

    if (zoomPicking) {
        IconZoomDialog(
            title = stringResource(R.string.icon_zoom_title_waypoint),
            current = iconZoom,
            folder = false,
            onPick = {
                iconZoom = it
                zoomPicking = false
            },
            onDismiss = { zoomPicking = false },
        )
    }

    if (picking) {
        WaypointIconPicker(
            selectedId = WaypointSymbols.iconOf(symbol).id,
            onSelect = {
                symbol = it.key
                picking = false
            },
            onDismiss = { picking = false },
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = dialogColor(),
        title = {
            Text(stringResource(if (creating) R.string.waypoint_title_new else R.string.waypoint_title_edit))
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val nameFocus = remember { FocusRequester() }
                if (creating) LaunchedEffect(Unit) { nameFocus.requestFocus() }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SymbolButton(symbol, color, onClick = { picking = true })
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.waypoint_name)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f).focusRequester(nameFocus),
                    )
                }
                // Its own colour (2026-12-17): the wheel of the members' icons; « Couleur de l'icône » gives it back.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(onClick = { wheel = true }) {
                        Box(
                            Modifier
                                .size(18.dp)
                                .background(Color(color ?: WaypointSymbols.iconOf(symbol).colorArgb), CircleShape),
                        )
                        Text(stringResource(R.string.waypoint_color), modifier = Modifier.padding(start = 8.dp))
                    }
                    if (color != null) {
                        TextButton(onClick = { color = null }) { Text(stringResource(R.string.waypoint_color_reset)) }
                    }
                }
                // How far out its icon keeps its size (2026-12-18); « comme le dossier » by default.
                OutlinedButton(onClick = { zoomPicking = true }) {
                    Text(stringResource(R.string.icon_zoom_button, iconZoomShort(iconZoom, folder = false)))
                }
                if (editing) {
                    OutlinedTextField(
                        value = coordinates,
                        onValueChange = { coordinates = it },
                        label = { Text(stringResource(R.string.waypoint_coordinates)) },
                        placeholder = { Text(stringResource(R.string.waypoint_coordinates_hint)) },
                        isError = parsed is ParsedCoordinate.Failure,
                        supportingText = {
                            (parsed as? ParsedCoordinate.Failure)?.let { Text(stringResource(errorText(it.reason))) }
                        },
                        trailingIcon = {
                            FormatButton(
                                system = system,
                                expanded = formatMenu,
                                onExpand = { formatMenu = it },
                                onSelect = {
                                    system = it
                                    position?.let { p -> coordinates = written(it, p.lat, p.lon) }
                                },
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = altitude,
                        onValueChange = {
                            altitude = it
                            altitudeTyped = true
                            fromTerrain = false
                        },
                        label = { Text(stringResource(R.string.waypoint_altitude)) },
                        isError = !altitudeOk,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!creating) {
                        TextButton(
                            onClick = {
                                val (lat, lon) = center()
                                coordinates = written(system, lat, lon)
                            },
                        ) { Text(stringResource(R.string.waypoint_use_center)) }
                    }
                } else {
                    PositionSummary(
                        coordinates = position?.let { written(system, it.lat, it.lon) } ?: coordinates,
                        altitude =
                            when {
                                lookingUp -> {
                                    stringResource(R.string.waypoint_altitude_pending)
                                }

                                altitudeValue == null -> {
                                    stringResource(R.string.waypoint_altitude_unknown)
                                }

                                fromTerrain -> {
                                    fmt.elevation(altitudeValue) + " · " +
                                        stringResource(R.string.waypoint_altitude_terrain)
                                }

                                else -> {
                                    fmt.elevation(altitudeValue)
                                }
                            },
                        format = {
                            FormatButton(
                                system = system,
                                expanded = formatMenu,
                                onExpand = { formatMenu = it },
                                onSelect = {
                                    system = it
                                    position?.let { p -> coordinates = written(it, p.lat, p.lon) }
                                },
                            )
                        },
                        onEdit = { editing = true },
                        origin =
                            origin?.let { o ->
                                {
                                    OriginChip(o, atPosition) {
                                        val there = if (atPosition) o.center else o.position ?: o.center
                                        atPosition = !atPosition && o.position != null
                                        coordinates = written(system, there.first, there.second)
                                    }
                                }
                            },
                    )
                }
                if (photos != null && photos.isNotEmpty()) {
                    DialogPhotoBlock(photos, onOpen = onOpenPhoto, onAdd = onAddPhoto)
                } else if (photos != null) {
                    TextButton(onClick = onAddPhoto) {
                        Icon(PhotoIcons.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.photo_dialog_add))
                    }
                }
                if (describing) {
                    val descriptionFocus = remember { FocusRequester() }
                    LaunchedEffect(Unit) { if (description.isEmpty()) descriptionFocus.requestFocus() }
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(stringResource(R.string.waypoint_description)) },
                        modifier = Modifier.fillMaxWidth().focusRequester(descriptionFocus),
                    )
                } else {
                    TextButton(onClick = { describing = true }) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.waypoint_add_description))
                    }
                }
            }
        },
        // The three actions share one row (the dialog's own slots wrap "Cancel" onto a second line on a phone); one
        // under the other when they do not fit (large font, narrow phone: Waypoints 24 b, `16-actions-13-B.png`).
        confirmButton = {
            DialogActions(
                cancel = {
                    TextButton(onClick = onDismiss, contentPadding = COMPACT_BUTTON) {
                        Text(stringResource(R.string.action_cancel))
                    }
                },
                goTo = {
                    FilledTonalButton(
                        enabled = build() != null,
                        onClick = { build()?.let(onSaveAndGo) },
                        contentPadding = COMPACT_BUTTON,
                    ) { Text(stringResource(R.string.waypoint_go_to), maxLines = 1) }
                },
                save = {
                    Button(
                        enabled = build() != null,
                        onClick = { build()?.let(onSave) },
                        contentPadding = COMPACT_BUTTON,
                    ) { Text(stringResource(R.string.waypoint_save), maxLines = 1) }
                },
            )
        },
    )
}

/**
 * White by day, as the dialogs of the « Crête » previews, so that the position block in the colour of the tiles stands
 * out (P29.4); the theme's dialog colour by night.
 */
@Composable
private fun dialogColor() =
    if (MaterialTheme.colorScheme.background.luminance() < NIGHT_LUMINANCE) {
        MaterialTheme.colorScheme.surfaceContainerHigh
    } else {
        MaterialTheme.toolMap.panel
    }

/** The symbol as it looks on the map, with a small pencil: touching it opens the picker. */
@Composable
private fun SymbolButton(
    symbol: String,
    colorArgb: Int?,
    onClick: () -> Unit,
) {
    val label = stringResource(R.string.waypoint_icon_change)
    Box(
        modifier = Modifier.clip(CircleShape).clickable(onClickLabel = label, role = Role.Button, onClick = onClick),
    ) {
        WaypointIconBadge(WaypointSymbols.iconOf(symbol), 48.dp, colorArgb)
        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(dialogColor()),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Edit, contentDescription = label, modifier = Modifier.size(12.dp))
        }
    }
}

/**
 * The position on one line, its altitude on the next, and the pencil that opens both for typing. Since P29.4 the block
 * takes the colour of the tiles and the altitude the Material « terrain » icon, not the summit of the waypoints.
 */
@Composable
private fun PositionSummary(
    coordinates: String,
    altitude: String,
    format: @Composable () -> Unit,
    onEdit: () -> Unit,
    origin: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.toolMap.tile)
                .padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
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
            format()
        }
        origin?.invoke()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(SettingsIcons.Terrain, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                altitude,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.waypoint_edit_position))
            }
        }
    }
}

/**
 * Where a new waypoint of the library starts (P41.15.1, Q14 A): [position], the phone's when it has one of less than
 * two minutes (with its [accuracyMeters]), else [center], the last view of the map.
 */
class WaypointOrigin(
    val position: Pair<Double, Double>?,
    val accuracyMeters: Double?,
    val center: Pair<Double, Double>,
) {
    /** Where the dialog opens. */
    val start: Pair<Double, Double> get() = position ?: center
}

/** No-break space, between « ± », the number and its unit. */
private const val NO_BREAK_SPACE = '\u00A0'

/** « Votre position · ± 5 m ⇄ » or « Centre de la carte ⇄ »: touching it swaps one for the other. */
@Composable
private fun OriginChip(
    origin: WaypointOrigin,
    atPosition: Boolean,
    onSwap: () -> Unit,
) {
    val fmt = LocalFormats.current
    val label =
        when {
            !atPosition -> {
                stringResource(R.string.waypoint_origin_center)
            }

            origin.accuracyMeters != null -> {
                // « ± 5 m » kept together when the label goes on two lines.
                stringResource(
                    R.string.waypoint_origin_position,
                    fmt.distance(origin.accuracyMeters).replace(' ', NO_BREAK_SPACE),
                ).replace("± ", "±$NO_BREAK_SPACE")
            }

            else -> {
                stringResource(R.string.waypoint_origin_position_plain)
            }
        }
    val swappable = origin.position != null
    val color = MaterialTheme.colorScheme.primary
    Row(
        Modifier
            .padding(start = 26.dp, top = 2.dp, bottom = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .clickable(
                enabled = swappable,
                onClickLabel = stringResource(R.string.waypoint_origin_swap),
                onClick = onSwap,
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (atPosition) MenuIcons.MyLocation else MapsIcons.CropFree,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        // On two lines rather than losing ⇄ with a large font (essai du 2026-12-14).
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = color,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (swappable) {
            Spacer(Modifier.width(8.dp))
            Icon(MenuIcons.SwapHoriz, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        }
    }
}

/** The short name of the format shown; touching it lists the six formats, and choosing one rewrites the position. */
@Composable
internal fun FormatButton(
    system: CoordinateSystem,
    expanded: Boolean,
    onExpand: (Boolean) -> Unit,
    onSelect: (CoordinateSystem) -> Unit,
) {
    val short = FORMATS.first { it.first == system }.third
    val menuLabel = stringResource(R.string.waypoint_format_menu)
    Box {
        TextButton(onClick = { onExpand(true) }) {
            Text(stringResource(short))
            Icon(Icons.Filled.ArrowDropDown, contentDescription = menuLabel, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { onExpand(false) }) {
            for ((s, full, _) in FORMATS) {
                DropdownMenuItem(
                    text = {
                        Text(
                            stringResource(full),
                            color =
                                if (s ==
                                    system
                                ) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                        )
                    },
                    onClick = {
                        onExpand(false)
                        onSelect(s)
                    },
                )
            }
        }
    }
}

/**
 * « Annuler » on the left, « Y aller » and « Enregistrer » on the right, on one row. When the three do not fit whole
 * (large font, narrow phone), they go one under the other, the whole width: « Enregistrer », « Y aller », then
 * « Annuler » centred (Waypoints 24 b, `docs/previews/p41-waypoints/img/16-actions-13-B.png`).
 */
@Composable
private fun DialogActions(
    cancel: @Composable () -> Unit,
    goTo: @Composable () -> Unit,
    save: @Composable () -> Unit,
) {
    Layout(contents = listOf(cancel, goTo, save), modifier = Modifier.fillMaxWidth()) { measurables, constraints ->
        val (cancelM, goM, saveM) = measurables.map { it.first() }
        val gap = ACTIONS_GAP.roundToPx()
        val width = constraints.maxWidth
        val wanted = listOf(cancelM, goM, saveM).sumOf { it.maxIntrinsicWidth(Constraints.Infinity) } + gap
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        if (wanted <= width) {
            val c = cancelM.measure(loose)
            val g = goM.measure(loose)
            val sv = saveM.measure(loose)
            val height = maxOf(c.height, g.height, sv.height)
            layout(width, height) {
                c.placeRelative(0, (height - c.height) / 2)
                sv.placeRelative(width - sv.width, (height - sv.height) / 2)
                g.placeRelative(width - sv.width - gap - g.width, (height - g.height) / 2)
            }
        } else {
            val whole = loose.copy(minWidth = width, maxWidth = width)
            val sv = saveM.measure(whole)
            val g = goM.measure(whole)
            val c = cancelM.measure(loose)
            val stackGap = ACTIONS_STACK_GAP.roundToPx()
            val height = sv.height + g.height + c.height + 2 * stackGap
            layout(width, height) {
                sv.placeRelative(0, 0)
                g.placeRelative(0, sv.height + stackGap)
                c.placeRelative((width - c.width) / 2, sv.height + g.height + 2 * stackGap)
            }
        }
    }
}

private val ACTIONS_GAP = 8.dp

// Between two buttons one under the other: 13 dp apart with the touch area around them, as in the preview.
private val ACTIONS_STACK_GAP = 8.dp
