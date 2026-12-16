package fr.toolmap.received

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.geo.FoundPosition
import fr.toolmap.core.geo.NavTarget
import fr.toolmap.core.geo.Navigation
import fr.toolmap.core.geo.ReceivedWords
import fr.toolmap.core.geo.UnresolvedLink
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.Waypoint
import fr.toolmap.download.DownloadIcons
import fr.toolmap.draw.RouteIcons
import fr.toolmap.map.ActionTile
import fr.toolmap.map.ActionTiles
import fr.toolmap.map.MenuIcons
import fr.toolmap.map.PANEL_INSET
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.tracks.BearingReading
import fr.toolmap.tracks.PrimaryAction
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.AlertDialog
import fr.toolmap.ui.theme.DropdownMenu
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * What a received text shows over the map (P41.10.5, docs/specs/sans-reseau.md § 2.3): the sheet of one position
 * (question 1 A, `img/a4-3a.png`, `img/n12-5.png`), the numbered list of several (question 3 A, `img/a4-4a.png`), or
 * « Aucune position dans ce texte » (`img/a4-4b.png`).
 */
@Composable
fun ReceivedOverlay(
    received: ReceivedText,
    /** The position of the user, when known: distance and bearing. */
    from: Pair<Double, Double>?,
    terrainElevation: suspend (lat: Double, lon: Double) -> Double?,
    onSelect: (Int?) -> Unit,
    onGoTo: (NavTarget) -> Unit,
    onSave: (WaypointPrefillFromText) -> Unit,
    onSaveAll: (List<Waypoint>) -> Unit,
    onCopy: (FoundPosition) -> Unit,
    onOpenWith: (FoundPosition) -> Unit,
    onOpenLink: (String) -> Unit,
    onSearch: (String) -> Unit,
    onDismiss: () -> Unit,
    /** The card « Ouvrir par défaut » over the sheet of a position (question 24 B), when it is offered. */
    banner: (@Composable () -> Unit)? = null,
    /** The height of the open sheet, in pixels, for the framing of the markers above it. */
    onSheetHeight: (Int) -> Unit = {},
) {
    val positions = received.found.positions
    val selected = received.selected
    when {
        positions.isEmpty() -> {
            NoPositionDialog(received.text, received.found.unresolved, onOpenLink, onSearch, onDismiss)
        }

        selected != null && selected in positions.indices -> {
            val title = positions[selected].label ?: stringResource(R.string.received_title)
            ReceivedPositionSheet(
                banner = banner,
                onSheetHeight = onSheetHeight,
                text = received.text,
                position = positions[selected],
                title = title,
                from = from,
                terrainElevation = terrainElevation,
                onGoTo = onGoTo,
                onSave = onSave,
                onCopy = onCopy,
                onOpenWith = onOpenWith,
                // From the list, the sheet goes back to it; a single position closes with its marker.
                onDismiss = if (positions.size > 1) ({ onSelect(null) }) else onDismiss,
            )
        }

        else -> {
            ReceivedListSheet(received, from, onSelect, onSaveAll, onDismiss, onSheetHeight)
        }
    }
}

/**
 * The sheets drawn in the screen instead of their own window: Robolectric does not draw the window of a sheet, and the
 * renders of the tests need it (`DarkLargeFontRenderTest`). Never set by the app.
 */
internal val LocalSheetsInPlace = staticCompositionLocalOf { false }

/** A sheet at the bottom of the screen, as [ModalBottomSheet] draws it, under its [banner]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InPlaceSheet(
    banner: (@Composable () -> Unit)?,
    content: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
        banner?.let { Box(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp)) { it() } }
        Surface(
            shape = BottomSheetDefaults.ExpandedShape,
            color = BottomSheetDefaults.ContainerColor,
            tonalElevation = BottomSheetDefaults.Elevation,
        ) {
            Column {
                BottomSheetDefaults.DragHandle(Modifier.align(Alignment.CenterHorizontally))
                content()
            }
        }
    }
}

/**
 * The state of a sheet open at its full height that stays so. Its content grows just after it opens (the altitude, the
 * distance « 1,57 km · cap » once the position is known, the screen made again): the opening animation of
 * [ModalBottomSheet] then ends at the old height, the sheet lower by what was added (90 dp seen after a change of
 * theme). So each new height or new insets of the window send it to its full height again, and so does a sheet that
 * stops lower than its full height. The call runs in the scope of the composition: a later height does not cancel it
 * half-way (which left the sheet low or hidden, the trace of 0.4.827). A sheet the user closes is left alone.
 * [height] is the height of the content in pixels, [windowHeight] that of the window of the sheet, [handlePx] the drag
 * handle the sheet draws above the content (0 when the content draws its own), [insetsInside] whether the content pads
 * the insets of the window itself (the sheet with its card).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun fullSheetState(
    height: Int,
    windowHeight: Int,
    handlePx: Int,
    insetsInside: Boolean = false,
): SheetState {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val insets = WindowInsets.safeDrawing
    val top = insets.getTop(density)
    val bottom = insets.getBottom(density)
    val closing = { state.currentValue == SheetValue.Expanded && state.targetValue == SheetValue.Hidden }
    val reexpand = { reason: String ->
        if (!closing()) {
            SheetTrace.log("sheet.reexpand", "reason=$reason state=${state.currentValue}")
            scope.launch { state.expand() }
        }
    }
    LaunchedEffect(height, windowHeight, top, bottom) {
        if (height > 0 && windowHeight > 0) reexpand("content:$height,window:$windowHeight,insets:$top/$bottom")
    }
    // The trace (SheetTrace): the sizes as they change, and each time the sheet stops moving, where it is in its window.
    LaunchedEffect(height) { if (height > 0) SheetTrace.log("sheet.content", "h=$height") }
    LaunchedEffect(windowHeight) { if (windowHeight > 0) SheetTrace.log("sheet.window", "h=$windowHeight") }
    val windowNow by rememberUpdatedState(windowHeight)
    val heightNow by rememberUpdatedState(height)
    val bottomNow by rememberUpdatedState(bottom)
    // Once for a content and a window: a guard that misjudged the full height never sends the sheet up in a loop.
    var raisedFor by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    LaunchedEffect(state) {
        snapshotFlow { state.isAnimationRunning to state.currentValue }
            .filter { !it.first }
            .collect { (_, value) ->
                val offset =
                    catchExpected("received.sheet.offset", IllegalStateException::class) { state.requireOffset() }
                        .getOrNull()
                        ?.toInt()
                val expected = expectedSheetTop(windowNow, heightNow, handlePx, bottomNow, insetsInside)
                SheetTrace.log(
                    "sheet.settled",
                    "state=$value offset=$offset expected=$expected window=$windowNow content=$heightNow " +
                        "handle=$handlePx bottom=$bottomNow",
                )
                // Stopped lower than its full height while open: up again.
                val low = offset != null && heightNow > 0 && windowNow > 0 && offset > expected + SETTLE_SLACK_PX
                val sizes = heightNow to windowNow
                if (value == SheetValue.Expanded && low && raisedFor != sizes) {
                    raisedFor = sizes
                    reexpand("settled-low:${offset!! - expected}")
                }
            }
    }
    return state
}

/**
 * Where the top of a sheet open at its full height stands in its window, in pixels. The sheet's window reaches under
 * the navigation bar, [bottom], which the sheet pads below [content] (24 dp seen on the emulator), except when the
 * content pads it itself, [insetsInside]: then it is already in [content] (the card « Ouvrir par défaut », whose guard
 * saw +63 px at 411 dp and +72 px at 360 dp, the essai of 0.4.1214).
 */
internal fun expectedSheetTop(
    window: Int,
    content: Int,
    handle: Int,
    bottom: Int,
    insetsInside: Boolean,
): Int = window - content - handle - if (insetsInside) 0 else bottom

/**
 * The sheet, with [banner] over it when there is one (« Ouvrir par défaut », `img/q-ouvrir-defaut-b.png`): the sheet's
 * window then shows a card above the sheet itself, out of the scrim, and both go together.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetWithBanner(
    banner: (@Composable () -> Unit)?,
    onDismiss: () -> Unit,
    onSheetHeight: (Int) -> Unit,
    content: @Composable () -> Unit,
) {
    if (LocalSheetsInPlace.current) {
        val handle = with(LocalDensity.current) { SHEET_HANDLE.roundToPx() }
        InPlaceSheet(banner) { Column(Modifier.onSizeChanged { onSheetHeight(it.height + handle) }) { content() } }
        return
    }
    var height by remember { mutableIntStateOf(0) }
    var windowHeight by remember { mutableIntStateOf(0) }
    // The sheet without its card draws its drag handle above the content; the one with the card draws it inside.
    val handlePx = if (banner == null) with(LocalDensity.current) { SHEET_HANDLE.roundToPx() } else 0
    val measured =
        Modifier
            .onSizeChanged {
                height = it.height
                // The whole height of the sheet, its handle included: the map frames the positions above it.
                onSheetHeight(it.height + handlePx)
            }.onGloballyPositioned { windowHeight = it.findRootCoordinates().size.height }
    if (banner == null) {
        // At its full height from the start: half open, a short screen or a large font cuts the row « Enregistrer
        // comme waypoint · Copier les coordonnées » (as on `n12-5.png`, the sheet shows it whole).
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = fullSheetState(height, windowHeight, handlePx),
            scrimColor = Color.Transparent,
        ) {
            Column(measured) { content() }
        }
        return
    }
    // The whole sheet under its card, as on `q-ouvrir-defaut-b.png`: never half open. The insets go inside the sheet,
    // whose window is transparent, so that no gap shows the map under it.
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = fullSheetState(height, windowHeight, handlePx, insetsInside = true),
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        shape = RectangleShape,
        dragHandle = null,
        scrimColor = Color.Transparent,
        contentWindowInsets = { WindowInsets(0) },
    ) {
        Column(measured) {
            Box(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp)) { banner() }
            Surface(
                shape = BottomSheetDefaults.ExpandedShape,
                color = BottomSheetDefaults.ContainerColor,
                tonalElevation = BottomSheetDefaults.Elevation,
            ) {
                Column(Modifier.windowInsetsPadding(BottomSheetDefaults.windowInsets)) {
                    BottomSheetDefaults.DragHandle(Modifier.align(Alignment.CenterHorizontally))
                    content()
                }
            }
        }
    }
}

/** What « Enregistrer comme waypoint » of the sheet fills in « Nouveau waypoint ». */
data class WaypointPrefillFromText(
    val lat: Double,
    val lon: Double,
    /** The label of the position, or `null` for the next « Waypoint N ». */
    val name: String?,
    val description: String,
    val altitude: Double?,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceivedPositionSheet(
    text: String,
    position: FoundPosition,
    title: String,
    from: Pair<Double, Double>?,
    terrainElevation: suspend (lat: Double, lon: Double) -> Double?,
    onGoTo: (NavTarget) -> Unit,
    onSave: (WaypointPrefillFromText) -> Unit,
    onCopy: (FoundPosition) -> Unit,
    onOpenWith: (FoundPosition) -> Unit,
    onDismiss: () -> Unit,
    banner: (@Composable () -> Unit)? = null,
    onSheetHeight: (Int) -> Unit = {},
) {
    val fmt = LocalFormats.current
    var menu by remember { mutableStateOf(false) }
    // The altitude of the text, else of the offline relief, without the word « relief » (§ 2.2, point 6).
    val altitude by produceState(position.altitude, position) {
        if (position.altitude == null) value = terrainElevation(position.lat, position.lon)
    }
    val figures = listOfNotNull(altitude?.let(fmt::elevation), fmt.position(position.lat, position.lon).text)
    val guide = from?.let { Navigation.guide(it.first, it.second, NavTarget(position.lat, position.lon)) }
    SheetWithBanner(banner, onDismiss, onSheetHeight) {
        // Scrolls when the screen is too short for it (large font): its last row is never squeezed, no word cut.
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(start = PANEL_INSET + 4.dp, end = 4.dp, top = 2.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Disc { Icon(Icons.Filled.Place, contentDescription = null, modifier = Modifier.size(22.dp)) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        figures.joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box {
                    IconButton(onClick = { menu = true }) {
                        Icon(
                            Icons.Filled.MoreVert,
                            contentDescription = stringResource(R.string.menu),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    // No « Partager » (question 23 A): « Partager ma position » is the one way in.
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.received_open_other)) },
                            onClick = {
                                menu = false
                                onOpenWith(position)
                            },
                        )
                    }
                }
            }
            ReadingChip(text, position)
            guide?.let { BearingReading(it) } ?: Spacer(Modifier.size(8.dp))
            PrimaryAction(SettingsIcons.NearMe, stringResource(R.string.tracks_go_to), tonal = false) {
                onGoTo(NavTarget(position.lat, position.lon, position.label))
            }
            // Both tiles as high as the higher one, their icons on one line, as on `n12-5.png`, when one name takes two lines.
            ActionTiles(Modifier.height(IntrinsicSize.Min)) {
                ActionTile(
                    RouteIcons.AddLocationAlt,
                    stringResource(R.string.received_save),
                    modifier = Modifier.fillMaxHeight(),
                    alignTop = true,
                    // At the font 2.0, three lines (« Enregistrer / comme / waypoint »): no word cut.
                    maxLines = TILE_MAX_LINES,
                ) {
                    onSave(WaypointPrefillFromText(position.lat, position.lon, position.label, text, altitude))
                }
                ActionTile(
                    MenuIcons.Copy,
                    stringResource(R.string.position_box_copy),
                    modifier = Modifier.fillMaxHeight(),
                    alignTop = true,
                    maxLines = TILE_MAX_LINES,
                ) {
                    onCopy(position)
                }
            }
        }
    }
}

/**
 * Under the title: « relevée à 14:32 · ± 5 m » for a position of a ToolMap page (`img/n12-5.png`), else the received
 * text in quotes (`img/a4-3a.png`).
 */
@Composable
private fun ReadingChip(
    text: String,
    position: FoundPosition,
) {
    val fmt = LocalFormats.current
    val reading =
        if (position.time == null && position.accuracy == null) {
            null
        } else {
            listOfNotNull(
                position.time?.let {
                    // « relevée à 14:32 », or « relevée le 08/12 à 14:32 » when not of today (§ 3.2, « Heures »).
                    val zone = ZoneId.systemDefault()
                    val at = Instant.ofEpochSecond(it).atZone(zone)
                    val clock = at.format(DateTimeFormatter.ofPattern("HH:mm"))
                    if (at.toLocalDate() == LocalDate.now(zone)) {
                        stringResource(R.string.received_taken, clock)
                    } else {
                        stringResource(
                            R.string.received_taken_day,
                            at.format(DateTimeFormatter.ofPattern("dd/MM")),
                            clock,
                        )
                    }
                },
                position.accuracy?.let { stringResource(R.string.received_accuracy, fmt.distance(it)).unbroken() },
            ).joinToString(" · ")
        }
    if (reading != null) {
        // On two lines with a large font, rather than an accuracy cut.
        Chip(DownloadIcons.Schedule, reading, Modifier.padding(horizontal = PANEL_INSET + 4.dp), maxLines = 2)
    } else {
        Chip(ReceivedIcons.FormatQuote, oneLine(text), Modifier.padding(horizontal = PANEL_INSET + 4.dp), maxLines = 2)
    }
}

@Composable
private fun Chip(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.toolMap.tile,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The teal disc of a received position: the icon of its sheet, the numbers of the list. */
@Composable
private fun Disc(
    size: Int = 40,
    /** The numbered discs of a list take the strong accent, for their white figure (q-contraste-turquoise, B). */
    color: Color = MaterialTheme.toolMap.accent,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.size(size.dp),
        shape = CircleShape,
        color = color,
        contentColor = MaterialTheme.toolMap.onAccent,
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceivedListSheet(
    received: ReceivedText,
    from: Pair<Double, Double>?,
    onSelect: (Int?) -> Unit,
    onSaveAll: (List<Waypoint>) -> Unit,
    onDismiss: () -> Unit,
    onSheetHeight: (Int) -> Unit,
) {
    val fmt = LocalFormats.current
    val resources = LocalResources.current
    val positions = received.found.positions
    // Open in full, as drawn (a4-4a): half open, a short screen hides « Tout enregistrer » under the fold. The map is
    // dimmed under its markers instead of by a scrim, which would dim them too (ReceivedLayers).
    var listHeight by remember { mutableIntStateOf(0) }
    var listWindow by remember { mutableIntStateOf(0) }
    val listHandle = with(LocalDensity.current) { SHEET_HANDLE.roundToPx() }
    val sheet: @Composable (@Composable () -> Unit) -> Unit =
        if (LocalSheetsInPlace.current) {
            { InPlaceSheet(null, it) }
        } else {
            {
                ModalBottomSheet(
                    onDismissRequest = onDismiss,
                    sheetState = fullSheetState(listHeight, listWindow, listHandle),
                    scrimColor = Color.Transparent,
                ) { it() }
            }
        }
    sheet {
        Column(
            Modifier
                .fillMaxWidth()
                .onSizeChanged {
                    listHeight = it.height
                    onSheetHeight(it.height + listHandle)
                }.onGloballyPositioned { listWindow = it.findRootCoordinates().size.height }
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
        ) {
            Column(Modifier.padding(horizontal = PANEL_INSET + 4.dp)) {
                Text(
                    pluralStringResource(R.plurals.received_list_title, positions.size, positions.size),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    oneLine(received.text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.size(8.dp))
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                positions.forEachIndexed { i, p ->
                    val coordinates = fmt.position(p.lat, p.lon).text
                    val subtitle =
                        from?.let {
                            val d = Geodesy.distance(it.first, it.second, p.lat, p.lon)
                            // « 1,57 km » on one line, even with a large font.
                            stringResource(R.string.received_list_distance, coordinates, fmt.distance(d).unbroken())
                        } ?: coordinates
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .clickable { onSelect(i) }
                            .padding(horizontal = PANEL_INSET + 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Disc(color = MaterialTheme.toolMap.strongAccent) {
                            Text((i + 1).toString(), style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                p.label ?: stringResource(R.string.received_numbered, i + 1),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            RouteIcons.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.size(8.dp))
            PrimaryAction(RouteIcons.AddLocationAlt, stringResource(R.string.received_save_all), tonal = true) {
                // One waypoint a position, named by its label (question 3 A); the text as description.
                onSaveAll(
                    positions.mapIndexed { i, p ->
                        Waypoint(
                            lat = p.lat,
                            lon = p.lon,
                            ele = p.altitude,
                            name = p.label ?: resources.getString(R.string.received_numbered, i + 1),
                            desc = received.text,
                        )
                    },
                )
            }
        }
    }
}

/**
 * « Aucune position dans ce texte » (`img/a4-4b.png`): the text in quotes, why a shortened link cannot be read, and what
 * is left: open the link in the browser, search the words of the text (nothing goes online before « Valider »), close.
 */
@Composable
private fun NoPositionDialog(
    text: String,
    unresolved: UnresolvedLink?,
    onOpenLink: (String) -> Unit,
    onSearch: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val words = remember(text, unresolved) { ReceivedWords.of(text, unresolved) }
    val shortLink = unresolved?.takeIf { it.query == null }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.received_none_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (text.isNotBlank()) Chip(ReceivedIcons.FormatQuote, text.trim(), maxLines = 4)
                shortLink?.let {
                    val app = ReceivedWords.shortLinkApp(it.text)
                    Text(
                        if (app != null) {
                            stringResource(R.string.received_short_link, app)
                        } else {
                            stringResource(R.string.received_short_link_any)
                        },
                    )
                }
            }
        },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                shortLink?.let {
                    TextButton(onClick = { onOpenLink(it.text) }) { Text(stringResource(R.string.received_open_link)) }
                }
                words?.let {
                    TextButton(onClick = { onSearch(it) }) { Text(stringResource(R.string.received_search, it)) }
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
            }
        },
    )
}

/** No line break inside « 1,57 km » or « ± 5 m ». */
private fun String.unbroken(): String = replace(' ', '\u00A0')

/** The drag handle of [ModalBottomSheet], above its content. */
private val SHEET_HANDLE = 48.dp

/** A sheet stopped this much lower than its full height is put back (rounding of the offset). */
private const val SETTLE_SLACK_PX = 2

/** The text on one line, for a subtitle or a quote. */
private fun oneLine(text: String): String = text.trim().replace(Regex("""\s+"""), " ")

private const val TILE_MAX_LINES = 3
