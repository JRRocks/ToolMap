package fr.toolmap.outing

import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import fr.toolmap.R
import fr.toolmap.core.geo.ZoomMapping
import fr.toolmap.core.p2p.MemberLook
import fr.toolmap.core.route.GoTo
import fr.toolmap.core.state.CameraState
import fr.toolmap.core.track.TrackFormat
import fr.toolmap.data.altitude.AltitudeStatus
import fr.toolmap.draw.profileIcon
import fr.toolmap.map.CenterPoint
import fr.toolmap.map.LocationMode
import fr.toolmap.map.MapBottomBar
import fr.toolmap.map.MapBottomChrome
import fr.toolmap.map.MapInfoBoxes
import fr.toolmap.map.MapTopChrome
import fr.toolmap.map.MapZoomButtons
import fr.toolmap.map.MenuIcons
import fr.toolmap.map.bleed
import fr.toolmap.maps.MapsViewModel
import fr.toolmap.maps.SaveAreaOverlay
import fr.toolmap.maps.SaveAreaPanel
import fr.toolmap.maps.SaveAreaUi
import fr.toolmap.navigate.GoToUi
import fr.toolmap.navigate.arrivalOf
import fr.toolmap.navigate.mainLine
import fr.toolmap.operation.OperationIcons
import fr.toolmap.record.RecordingChip
import fr.toolmap.record.RecordingUi
import fr.toolmap.settings.SettingRow
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.share.MemberBadge
import fr.toolmap.share.ShareIcons
import fr.toolmap.ui.Formats
import fr.toolmap.ui.GroupBlock
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.MapPill
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.OutlinedButton
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.ToolMapTheme
import fr.toolmap.ui.theme.toolMap
import java.io.File
import kotlin.math.max
import kotlin.math.min

// The parts of the previews of P41.6 to P41.8 (docs/previews/p41-sortie/), session p41-sortie: the map screen put
// together as MapScreen does with the real chrome, and what the proposals add, drawn with the app's own pieces
// (MapPill, the banner of FollowHud, MenuRow, SettingRow, GroupBlock, the buttons of the theme). Not app code.

/** The colour of the dashed outline that marks what a proposal adds. */
val NEW_MARK = Color(0xFF00A99D)

/** The words of the « NOUVEAU » tag, on NEW_MARK: 5.9:1 (white would give 2.9:1). */
val NEW_MARK_TEXT = Color(0xFF00201D)

/** An element marked as new: where it is in the window, and how its outline is drawn (pixels). */
class MarkedArea(
    val bounds: Rect,
    val outset: Rect,
    val tag: Boolean,
    val corner: Float,
)

/** The marks of a render, drawn by [MarkLayer]. */
class MarkBoard {
    val marks = mutableStateMapOf<Any, MarkedArea>()
}

val LocalMarkBoard = staticCompositionLocalOf<MarkBoard?> { null }

/**
 * Draws the marks of [content] over everything: the clip of a pill, a panel or a sheet does not cut them, and in a
 * part, its margin gives them room. An outline stays 2 dp inside the layer (the screen, or the part with its margin),
 * so that its four sides show; the tag stays inside too.
 */
@Composable
fun MarkLayer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val board = remember { MarkBoard() }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val measurer = rememberTextMeasurer()
    val style =
        TextStyle(color = NEW_MARK_TEXT, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
    CompositionLocalProvider(LocalMarkBoard provides board) {
        Box(modifier.onGloballyPositioned { origin = it.localToRoot(Offset.Zero) }) {
            content()
            Canvas(Modifier.matchParentSize()) {
                for (mark in board.marks.values) drawMark(mark, origin, measurer.measure("NOUVEAU", style))
            }
        }
    }
}

private fun DrawScope.drawMark(
    mark: MarkedArea,
    origin: Offset,
    text: TextLayoutResult,
) {
    val edge = 2.dp.toPx()
    val stroke = 2.dp.toPx()
    val box = mark.bounds.translate(-origin)
    val wide =
        Rect(
            box.left - mark.outset.left,
            box.top - mark.outset.top,
            box.right + mark.outset.right,
            box.bottom + mark.outset.bottom,
        )
    val r =
        Rect(
            max(wide.left, edge),
            max(wide.top, edge),
            min(wide.right, size.width - edge),
            min(wide.bottom, size.height - edge),
        )
    drawRoundRect(
        NEW_MARK,
        topLeft = Offset(r.left + stroke / 2, r.top + stroke / 2),
        size = Size(r.width - stroke, r.height - stroke),
        cornerRadius = CornerRadius(mark.corner),
        style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
    )
    if (mark.tag) {
        val padX = 6.dp.toPx()
        val padY = 1.dp.toPx()
        val w = text.size.width + 2 * padX
        val h = text.size.height + 2 * padY
        val x = min(r.right - w - 12.dp.toPx(), size.width - w - 1.dp.toPx())
        val y = max(r.top - h / 2, 1.dp.toPx())
        drawRoundRect(NEW_MARK, Offset(x, y), Size(w, h), CornerRadius(h / 2))
        drawText(text, topLeft = Offset(x + padX, y + padY))
    }
}

/**
 * The dashed outline of what is new, [outset] outside the bounds (inside when negative), with « NOUVEAU » on its top
 * edge, at the right, when [tag]. Drawn by the [MarkLayer] of the render. The 2 dp line lies on the inner side of the
 * outline: with the 4 dp default, 2 dp of space show between the line and the element. [across] (left and right) and
 * [below] change one side: a button whose bounds hold its touch margin, or a title right above a bar.
 */
@Composable
fun Modifier.newMark(
    outset: Dp = 4.dp,
    tag: Boolean = true,
    corner: Dp = 12.dp,
    across: Dp = outset,
    below: Dp = outset,
): Modifier {
    val board = checkNotNull(LocalMarkBoard.current) { "newMark outside a MarkLayer" }
    val key = remember { Any() }
    DisposableEffect(board, key) { onDispose { board.marks.remove(key) } }
    val density = LocalDensity.current
    return onGloballyPositioned { c ->
        val bounds = Rect(c.localToRoot(Offset.Zero), c.size.toSize())
        board.marks[key] =
            with(density) {
                MarkedArea(bounds, Rect(across.toPx(), outset.toPx(), across.toPx(), below.toPx()), tag, corner.toPx())
            }
    }
}

/** ToolMap's theme and formats, by day or by night. */
@Composable
fun Themed(
    night: Boolean,
    content: @Composable () -> Unit,
) {
    // A check of the dark theme and of a larger text (asked by the master session, 2026-12-14): a file `theme.txt` in
    // the folder of the renders, « dark 1.3 », renders every screen dark with the text 1.3 times larger.
    val forced = renderTheme()
    ToolMapTheme(darkTheme = night || forced.first) {
        val density = LocalDensity.current
        // As inside the Scaffold or Surface of a screen of the app: text without a colour of its own takes the colour
        // of the theme, not the black of Compose (dark text on the dark pages otherwise).
        CompositionLocalProvider(
            LocalFormats provides Formats(),
            LocalContentColor provides MaterialTheme.colorScheme.onSurface,
            LocalDensity provides Density(density.density, density.fontScale * forced.second),
            content = content,
        )
    }
}

/** The theme forced by `theme.txt` in the folder of the renders: dark or not, and the scale of the text. */
private fun renderTheme(): Pair<Boolean, Float> {
    val folder = System.getProperty("toolmap.renders").orEmpty()
    val file = File(folder, "theme.txt")
    if (folder.isEmpty() || !file.exists()) return false to 1f
    val words = file.readText().trim().split(" ")
    return (words.firstOrNull() == "dark") to (words.getOrNull(1)?.toFloatOrNull() ?: 1f)
}

/** A picture read from the folder of the renders (the maps of tools/sortie/scenes.py). */
fun picture(file: File): ImageBitmap = BitmapFactory.decodeFile(file.path).asImageBitmap()

/**
 * The map screen as MapScreen puts it together (P29, V2): the map, the centre point, the boxes and the recording chip
 * of the top, the panels under them, the bar and the zoom buttons of the bottom; no status bar on the map. [topInset]
 * is the status bar, shown while a sheet is open. The system bars are hidden on the map, so the bar of the bottom runs
 * to the edge of the screen ([bottomInset] 0: on the emulator its top is at 825.9 dp, 88.4 dp high with its bleed).
 * [barTop] gets the top of the bar, for the panels of the bar. [mapShift] moves the map alone, down when positive: the
 * map of a scene seen a few dp further, so that a name falls whole beside a sheet that would cut it.
 */
@Composable
fun MapScene(
    map: ImageBitmap,
    camera: CameraState,
    gps: AltitudeStatus?,
    recording: RecordingUi?,
    modifier: Modifier = Modifier,
    targetMeters: Double? = null,
    topInset: Dp = 0.dp,
    bottomInset: Dp = 0.dp,
    positionOpen: Boolean = false,
    mapShift: Dp = 0.dp,
    barTop: (Float) -> Unit = {},
    panels: @Composable () -> Unit = {},
) {
    val density = LocalDensity.current.density.toDouble()
    val mapping = remember(density) { ZoomMapping.forScreen(density, 1.0) }
    Box(modifier.fillMaxSize()) {
        Image(
            map,
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize().offset(y = mapShift),
        )
        CenterPoint(
            menuEnabled = true,
            menuOpen = false,
            onTap = { _, _ -> },
            onMenu = {},
            onDismiss = {},
            menu = {},
            modifier = Modifier.align(Alignment.Center),
        )
        Box(Modifier.fillMaxSize().padding(top = topInset, bottom = bottomInset).padding(12.dp)) {
            MapTopChrome(
                boxes = {
                    MapInfoBoxes(
                        camera = camera,
                        grid = null,
                        mapping = mapping,
                        baseMaxZoom = null,
                        gps = gps,
                        satellites = null,
                        targetMeters = targetMeters,
                        onAltitudeClick = {},
                    )
                },
                panels = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) { panels() }
                },
                corner = { if (recording != null) RecordingChip(recording, onPause = {}, onResume = {}, onStop = {}) },
            )
            MapBottomChrome(
                attribution = {},
                bar = {
                    MapBottomBar(
                        locationMode = LocationMode.FREE,
                        tracksOpen = false,
                        positionOpen = positionOpen,
                        onMenu = {},
                        onMaps = {},
                        onTracks = {},
                        onPosition = {},
                        onPositionLongPress = {},
                        bottomBleed = bottomInset + 12.dp,
                        modifier =
                            Modifier
                                .onGloballyPositioned { barTop(it.positionInRootTop()) }
                                .bleed(start = 12.dp, end = 12.dp, bottom = bottomInset + 12.dp),
                    )
                },
                end = {
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MapZoomButtons(onZoomIn = {}, onZoomOut = {})
                    }
                },
            )
        }
    }
}

private fun androidx.compose.ui.layout.LayoutCoordinates.positionInRootTop(): Float = localToRoot(Offset.Zero).y

// ---- P41.6: the turnaround time -------------------------------------------------------------------------------------

/**
 * The sun going down behind the horizon (Material « wb_twilight »), for « Rentrer avant » when the time not to pass is
 * the last sun or the sunset; the night keeps the moon of « Bedtime ». The proposal adds it to SettingsIcons.
 */
val TwilightIcon: ImageVector by lazy {
    ImageVector
        .Builder("WbTwilight", 24.dp, 24.dp, 24f, 24f)
        .addPath(
            addPathNodes(
                "M16.95 8.66l2.12-2.12 1.41 1.41-2.12 2.12-1.41-1.41zM2 18h20v2H2v-2zm9-14h2v3h-2V4z" +
                    "M3.54 7.93l1.41-1.41 2.12 2.12-1.41 1.41-2.12-2.12zM5 16h14c0-3.87-3.13-7-7-7s-7 3.13-7 7z",
            ),
            fill = SolidColor(Color.Black),
        ).build()
}

/** Where the turnaround time stands: more than 30 min left, the last 30 min, the time is up. */
enum class Turn { CALM, SOON, NOW }

/** Whether the panels are dark (the theme of the night). */
@Composable
private fun darkPanels(): Boolean = MaterialTheme.toolMap.panel.luminance() < 0.5f

/** Background and content colours of the band, the chip and the alerts of the turnaround time. */
@Composable
fun turnColors(turn: Turn): Pair<Color, Color> {
    val night = darkPanels()
    val scheme = MaterialTheme.colorScheme
    return when (turn) {
        Turn.CALM -> scheme.surfaceVariant to scheme.onSurfaceVariant
        Turn.SOON -> if (night) Color(0xFF4D3812) to Color(0xFFFFD99B) else Color(0xFFFFE6BF) to Color(0xFF6A4300)
        Turn.NOW -> scheme.errorContainer to scheme.onErrorContainer
    }
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

/**
 * « Demi-tour avant 13:00 · dernier soleil 16:06 »: the band at the bottom of a pill (variant A); a touch opens the
 * detail.
 */
@Composable
fun TurnBand(
    turn: Turn,
    text: String,
    modifier: Modifier = Modifier,
) {
    val (background, content) = turnColors(turn)
    Row(
        modifier.fillMaxWidth().background(background).padding(start = 12.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(OperationIcons.HourglassTop, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, color = content, modifier = Modifier.weight(1f))
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** The same, as a chip of its own under the pill (variant B). */
@Composable
fun TurnChip(
    turn: Turn,
    text: String,
    modifier: Modifier = Modifier,
) {
    val (background, content) = turnColors(turn)
    MapPill(modifier = modifier, color = background) {
        Row(
            Modifier.padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                OperationIcons.HourglassTop,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(16.dp),
            )
            Text(text, style = MaterialTheme.typography.labelLarge, color = content)
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * The way back in the start sheet of « Aller vers » (image 1c): a flat line of the sheet, not a pill of the map, in the
 * colour of the turnaround time (amber or red when the way back ends after the night).
 */
@Composable
fun SheetNote(
    turn: Turn,
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = OperationIcons.HourglassTop,
) {
    val (background, content) = turnColors(turn)
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = content)
    }
}

/**
 * The pill of « Aller vers » as TargetHud draws it (same rows, same strings), with [band] at its bottom: the only
 * change of variant A. With [durationInOneBlock], the duration of the figures line keeps its parts together, as
 * P41.6.5 asks (no-break spaces in « 2 h 07 »); without it, the line breaks where today's code lets it.
 */
@Composable
fun TargetPillWithBand(
    ui: GoToUi,
    durationInOneBlock: Boolean = false,
    band: @Composable () -> Unit,
) {
    val target = ui.target ?: return
    MapPill {
        Column {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Arrow(rotation = (ui.progress?.headingDegrees ?: 0.0).toFloat())
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.goto_title, target.name.orEmpty()),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(figuresLine(ui, durationInOneBlock), style = MaterialTheme.typography.bodyMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            statusLine(ui),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        IconButton(onClick = {}, modifier = Modifier.size(32.dp)) {
                            Icon(
                                profileIcon(ui.profile),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                TextButton(onClick = {}) { Text(stringResource(R.string.goto_stop)) }
            }
            band()
        }
    }
}

/**
 * TargetHud's figures line; with [oneBlock], the spaces of its final duration become no-break spaces, so that
 * « 2 h 07 » or « 45 min » moves to the next line whole (P41.6.5).
 */
@Composable
private fun figuresLine(
    ui: GoToUi,
    oneBlock: Boolean,
): String {
    val line = mainLine(ui)
    val duration = ui.progress?.remainingMillis?.let { TrackFormat.duration(it) }
    return if (oneBlock && duration != null && line.endsWith(duration)) {
        line.removeSuffix(duration) + duration.replace(' ', '\u00A0')
    } else {
        line
    }
}

/** « arrivée 14:12 · recalcul dans 1 min 40 », as TargetHud writes it. */
@Composable
private fun statusLine(ui: GoToUi): String {
    val arrival = arrivalOf(ui)?.let { stringResource(R.string.goto_arrival, it) }
    val next = ui.nextAtMillis?.let { (it - ui.nowMillis).coerceAtLeast(0) }
    val state = next?.let { stringResource(R.string.goto_next, GoTo.countdown(it)) }
    return listOfNotNull(arrival, state).joinToString(" · ")
}

/** The arrow of TargetHud. */
@Composable
private fun Arrow(rotation: Float) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier = Modifier.size(32.dp).rotate(rotation)) {
        val w = size.width
        val h = size.height
        val arrow =
            Path().apply {
                moveTo(w / 2, 0f)
                lineTo(w * 0.85f, h * 0.85f)
                lineTo(w / 2, h * 0.65f)
                lineTo(w * 0.15f, h * 0.85f)
                close()
            }
        drawPath(arrow, color)
        drawCircle(Color.White, radius = w * 0.05f, center = Offset(w / 2, h * 0.62f))
    }
}

/**
 * A banner of the map as FollowHud draws « Hors de la trace » or « Arrivée » (title, one line, « Compris »), in the
 * colour of an urgent alert or of a notice; [actions] replaces « Compris » by a row of buttons under the text.
 */
@Composable
fun MapBanner(
    title: String,
    body: String,
    urgent: Boolean,
    modifier: Modifier = Modifier,
    actions: (@Composable RowScope.() -> Unit)? = null,
    actionsModifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    MapPill(modifier = modifier, color = if (urgent) colors.errorContainer else colors.secondaryContainer) {
        Column {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    Text(body, style = MaterialTheme.typography.bodySmall)
                }
                if (actions == null) TextButton(onClick = {}) { Text(stringResource(R.string.follow_dismiss)) }
            }
            if (actions != null) {
                Row(
                    actionsModifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.End,
                    content = actions,
                )
            }
        }
    }
}

/**
 * « Retour au départ » (P41.7): the pill of FollowHud for the recorded track followed backwards, without « Sens
 * inverse »; [band] is the arrival time of P41.6.
 */
@Composable
fun ReturnPill(
    title: String,
    fraction: Float,
    progress: String,
    off: String,
    band: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
) {
    MapPill(modifier = modifier) {
        Column {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, modifier = titleModifier)
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                )
                Text(progress, style = MaterialTheme.typography.bodyMedium)
                Text(off, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {}) { Text(stringResource(R.string.follow_stop)) }
                }
            }
            band?.invoke()
        }
    }
}

/**
 * What the sheet of the turnaround time says: with the last sun behind the ridges (image 7, the default), or without the
 * altitudes around the car park, when the time falls back on the sunset and a note says so (image 7b).
 */
data class TurnLimit(
    val header: String =
        "Demi-tour avant 13:00 pour rentrer au parking des Granges au soleil (jusqu'à 16:06), " +
            "par le même chemin et à votre allure.",
    val limit: String = "Le dernier soleil, derrière les crêtes · 16:06",
    val note: String? = null,
    val turnAt: Int = 13 * 60,
    val homeAt: Int = 16 * 60 + 5,
    val shadeFrom: Int = 16 * 60 + 6,
    val shadeKey: String = "après le dernier soleil (16:06)",
)

/** Image 7b: no altitudes around the car park, so the last sun behind the ridges is not known. */
val TURN_WITHOUT_RELIEF =
    TurnLimit(
        header =
            "Demi-tour avant 13:20 pour être au parking des Granges avant le coucher du soleil (16:48), " +
                "par le même chemin et à votre allure.",
        limit = "Le dernier soleil, derrière les crêtes · pas connu ici",
        note =
            "Sans les altitudes autour du parking, le dernier soleil derrière les crêtes n'est pas connu : l'heure " +
                "suit le coucher du soleil (16:48), qui vient plus tard. Pour le connaître hors ligne, enregistrez " +
                "la zone avec ses altitudes.",
        turnAt = 13 * 60 + 20,
        homeAt = 16 * 60 + 40,
        shadeFrom = 16 * 60 + 48,
        shadeKey = "après le coucher du soleil (16:48)",
    )

private fun hhmm(minutes: Int) = "%02d:%02d".format(minutes / 60, minutes % 60)

/** The bottom sheet of the turnaround time (image 7): from where the time comes, and the choices for this outing. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TurnSheet(
    modifier: Modifier = Modifier,
    limit: TurnLimit = TurnLimit(),
    noteModifier: Modifier = Modifier,
    chart: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(bottom = 8.dp)) {
            Box(
                Modifier
                    .padding(top = 16.dp, bottom = 12.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                    .align(Alignment.CenterHorizontally),
            )
            Column(Modifier.padding(horizontal = 24.dp)) {
                Text("Heure de demi-tour", style = MaterialTheme.typography.titleLarge)
                Text(
                    limit.header,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                )
                chart()
            }
            Spacer(Modifier.height(8.dp))
            SettingRow(TwilightIcon, "Rentrer avant", subtitle = limit.limit)
            FlowRow(
                Modifier.padding(start = 56.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for ((label, on) in listOf(
                    "Dernier soleil" to true,
                    "Coucher du soleil" to false,
                    "Fin du crépuscule" to false,
                    "Heure choisie" to false,
                )) {
                    FilterChip(selected = on, onClick = {}, label = { Text(label) })
                }
            }
            limit.note?.let {
                SheetNote(
                    Turn.SOON,
                    it,
                    noteModifier.padding(start = 56.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
                    icon = SettingsIcons.Terrain,
                )
            }
            SettingRow(OperationIcons.Hourglass, "Marge", subtitle = "Aucune · 15 ou 30 min pour cette sortie")
            SettingRow(SettingsIcons.AltRoute, "Compter le retour", subtitle = "Aller et retour par le même chemin")
            SettingRow(
                SettingsIcons.Hiking,
                "Votre allure",
                subtitle = "Apprise sur 8 traces de randonnée · aujourd'hui 15 % plus lent que d'habitude",
            )
        }
    }
}

/**
 * The time line of the sheet: now, the two ways back (turning at the time, or by the summit), the time without sun once
 * it has gone behind the ridges (16:06; without altitudes, after the sunset, 16:48), then the night (17:22), named by
 * the key under the axis. Labels are centred on their ticks (image 7 of the first round had them off to the left).
 */
@Composable
fun TurnChart(
    modifier: Modifier = Modifier,
    limit: TurnLimit = TurnLimit(),
) {
    val measurer = rememberTextMeasurer()
    val scheme = MaterialTheme.colorScheme
    val tm = MaterialTheme.toolMap
    val label = MaterialTheme.typography.labelSmall.copy(color = scheme.onSurfaceVariant)
    val strong = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurface)
    // Each zone stands at 3:1 at least against the sheet (WCAG 1.4.11), and departs further from it as the light goes:
    // by day a blue-grey (3.5:1) then a dark navy (10.7:1), 3.1:1 between them; by night, on a sheet near black
    // already, a blue-grey (3.3:1) then a light one (10.4:1), 3.1:1 between them, so that the border between the two
    // zones reads too. The bars have a casing and the words a patch of the sheet's colour, so that they read over the
    // zones.
    val dark = darkPanels()
    val shadeColor = if (dark) Color(0xFF637183) else Color(0xFF7B8798)
    val nightColor = if (dark) Color(0xFFC5CFDA) else Color(0xFF2E3B4E)
    val sheet = scheme.surfaceContainerLow
    Column(modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(150.dp)) {
            val from = 12 * 60f
            val to = 18 * 60f + 30
            val left = 0f
            val right = size.width

            fun x(minutes: Float) = left + (minutes - from) / (to - from) * (right - left)
            val axisY = size.height - 22.dp.toPx()
            // Without sun from the last sun behind the ridges, then the night from the end of the civil dusk.
            val sunX = x(limit.shadeFrom.toFloat())
            val nightX = x(17 * 60f + 22)
            drawRect(shadeColor, topLeft = Offset(sunX, 0f), size = Size(nightX - sunX, axisY))
            drawRect(nightColor, topLeft = Offset(nightX, 0f), size = Size(right - nightX, axisY))
            // Now.
            drawLine(
                scheme.outline,
                Offset(x(12 * 60f + 5), 0f),
                Offset(x(12 * 60f + 5), axisY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())),
            )

            // The two ways: out in the accent, back in the primary colour.
            fun bar(
                y: Float,
                turnAt: Float,
                homeAt: Float,
                title: String,
                end: String,
                late: Boolean,
            ) {
                val h = 10.dp.toPx()
                val casing = 2.dp.toPx()
                drawRoundRect(
                    sheet,
                    Offset(x(12 * 60f + 5) - casing, y - casing),
                    Size(x(homeAt) - x(12 * 60f + 5) + 2 * casing, h + 2 * casing),
                    CornerRadius(h / 2 + casing),
                )
                drawRoundRect(
                    tm.accent,
                    Offset(x(12 * 60f + 5), y),
                    Size(x(turnAt) - x(12 * 60f + 5), h),
                    CornerRadius(h / 2),
                )
                drawRoundRect(
                    if (late) scheme.error else scheme.primary,
                    Offset(x(turnAt), y),
                    Size(x(homeAt) - x(turnAt), h),
                    CornerRadius(h / 2),
                )
                drawCircle(Color.White, h * 0.45f, Offset(x(turnAt), y + h / 2))
                val t = measurer.measure(title, strong)
                drawText(t, topLeft = Offset(x(12 * 60f + 5), y - t.size.height - 3.dp.toPx()))
                // Right-aligned on the end of the bar, but never into the night, where they would not read.
                val probe = measurer.measure(end, label)
                val ex =
                    (minOf(x(homeAt), nightX - 4.dp.toPx()) - probe.size.width)
                        .coerceAtLeast(x(turnAt) + 4.dp.toPx())
                val ink = if (late) scheme.error else scheme.onSurface
                val ey = y + h + 3.dp.toPx()
                val pad = 3.dp.toPx()
                drawRoundRect(
                    sheet,
                    Offset(ex - pad, ey - 1.dp.toPx()),
                    Size(probe.size.width + 2 * pad, probe.size.height + 2.dp.toPx()),
                    CornerRadius(4.dp.toPx()),
                )
                drawText(measurer.measure(end, label.copy(color = ink)), topLeft = Offset(ex, ey))
            }
            bar(
                28.dp.toPx(),
                limit.turnAt.toFloat(),
                limit.homeAt.toFloat(),
                "Demi-tour à ${hhmm(limit.turnAt)}",
                "au parking ${hhmm(limit.homeAt)}",
                late = false,
            )
            bar(84.dp.toPx(), 14 * 60f + 12, 18 * 60f + 11, "Par le sommet (14:12)", "au parking 18:11", late = true)
            // The axis, labels centred on the ticks.
            drawLine(scheme.outlineVariant, Offset(left, axisY), Offset(right, axisY), strokeWidth = 1.dp.toPx())
            for (hour in 12..18) {
                val tx = x(hour * 60f)
                drawLine(scheme.outline, Offset(tx, axisY), Offset(tx, axisY + 4.dp.toPx()), strokeWidth = 1.dp.toPx())
                if (hour % 2 == 0) {
                    val text = measurer.measure("%02d:00".format(hour), label)
                    drawText(text, topLeft = Offset(tx - text.size.width / 2f, axisY + 6.dp.toPx()))
                }
            }
        }
        // The key of the two shades.
        Row(
            Modifier.padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for ((color, text) in listOf(shadeColor to limit.shadeKey, nightColor to "nuit (17:22)")) {
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(color)
                        .border(1.dp, scheme.outline.copy(alpha = 0.5f), RoundedCornerShape(3.dp)),
                )
                Text(text, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                Spacer(Modifier.width(6.dp))
            }
        }
    }
}

// ---- P41.8: the return time entrusted to a watcher ------------------------------------------------------------------

/** The red of « Envoyer une alerte au groupe » (GroupAlert.kt). */
val ALERT_RED = Color(0xFFD32F2F)

/** « Confier ma sortie », a line of its own block under the alert of the group (variant A of question 7). */
@Composable
fun EntrustLine(modifier: Modifier = Modifier) {
    GroupBlock(
        modifier = modifier,
        rows =
            listOf {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(OperationIcons.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f).padding(start = 20.dp)) {
                        Text("Confier ma sortie", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Un membre du groupe est prévenu si vous ne rentrez pas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
    )
}

/** A card of the sharing screen for an outing: the hiker's « Ma sortie » or the watcher's « Vous veillez ». */
@Composable
fun OutingCard(
    icon: ImageVector,
    title: String,
    lines: List<Pair<String, Boolean>>,
    modifier: Modifier = Modifier,
    menu: Boolean = false,
    buttons: @Composable RowScope.() -> Unit,
) {
    GroupBlock(
        modifier = modifier,
        rows =
            listOf {
                Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            title,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f).padding(start = 20.dp),
                        )
                        if (menu) {
                            IconButton(onClick = {}) { Icon(Icons.Filled.MoreVert, contentDescription = null) }
                        }
                    }
                    Column(Modifier.padding(start = 44.dp, end = 12.dp, top = 2.dp)) {
                        for ((text, ok) in lines) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (ok) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.toolMap.accent,
                                        modifier = Modifier.size(16.dp).padding(end = 2.dp),
                                    )
                                }
                                Text(
                                    text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(end = 12.dp, top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        content = buttons,
                    )
                }
            },
    )
}

/**
 * The sheet « Confier ma sortie » (images 19 and 20): the watcher, the return time, the margin, the route; then for the
 * emergency services, the position and the other members. [part] 1 is its top, 2 the rest once scrolled.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EntrustSheet(
    part: Int,
    route: ImageBitmap,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(bottom = 16.dp)) {
            Box(
                Modifier
                    .padding(top = 16.dp, bottom = 12.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                    .align(Alignment.CenterHorizontally),
            )
            if (part == 1) {
                Text(
                    "Confier ma sortie",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
                Text(
                    "Si vous n'êtes pas de retour à l'heure, son téléphone sonne, même sans nouvelles du vôtre.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 8.dp),
                )
                SheetCaption("Veilleur")
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // As in the list of the members (ShareScreen): its badge, its name, its state and the age of
                    // its position.
                    MemberBadge(
                        "Galaxy A54",
                        MemberLook.pack(MemberLook.ICONS.indexOf("octopus"), 0xFFEF6C00.toInt()),
                        size = 40.dp,
                    )
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text("Galaxy A54", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "En ligne · Il y a 1 minute",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = {}) { Text("Changer") }
                }
                SheetCaption("Retour prévu")
                SettingRow(
                    SettingsIcons.Bedtime,
                    "Aujourd'hui à 17:00",
                    subtitle = "D'après « Aller vers » Pointe de la Combe et votre allure · avant la nuit (17:22)",
                    trailing = { TextButton(onClick = {}) { Text("Changer") } },
                )
                SheetCaption("Marge avant l'alarme")
                FlowRow(
                    Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for ((label, on) in listOf("15 min" to false, "30 min" to true, "1 h" to false, "2 h" to false)) {
                        FilterChip(selected = on, onClick = {}, label = { Text(label) })
                    }
                }
                Text(
                    "Son téléphone sonnera à 17:30.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 24.dp, top = 2.dp),
                )
                SheetCaption("Itinéraire")
                Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        route,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = BiasAlignment(0f, 0.25f),
                        modifier = Modifier.size(width = 80.dp, height = 120.dp).clip(RoundedCornerShape(8.dp)),
                    )
                    Column(Modifier.padding(start = 12.dp)) {
                        Text("Aller vers Pointe de la Combe", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "8,26 km · ↑ 941 m · retour par le même chemin",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Box(
                    Modifier
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        "Par le Lac Vert ; voiture grise au parking des Granges",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            } else {
                SheetCaption("Pour les secours (facultatif, gardé pour les sorties suivantes)")
                for ((label, value) in listOf(
                    "Personnes" to "1",
                    "Activité" to "Randonnée",
                    "Mon téléphone" to "à saisir, lu au veilleur s'il appelle le 112",
                    "Véhicule" to "Voiture grise, parking des Granges",
                    "Équipement" to "Lampe frontale, couverture de survie",
                )) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp)) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(value, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                SwitchLine(
                    "Ma position pendant la sortie",
                    "Envoyée toutes les 5 min au groupe, même si « Partager ma position » est coupé",
                )
                SwitchLine(
                    "Si Galaxy A54 ne réagit pas",
                    "Les autres membres sonnent 15 min après lui, sauf si quelqu'un a répondu",
                )
            }
            Button(
                onClick = {},
                modifier =
                    Modifier.fillMaxWidth().padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                    ).heightIn(min = 48.dp),
            ) {
                Icon(OperationIcons.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Confier à Galaxy A54")
            }
        }
    }
}

/**
 * The sheet « Ma sortie » (image 21b), opened by the row of the Position menu once the outing is entrusted (question
 * 7, B): the block that variant A put on the sharing screen (image 21), with the same words and buttons, in a sheet.
 */
@Composable
fun OutingSheet(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(bottom = 16.dp)) {
            Box(
                Modifier
                    .padding(top = 16.dp, bottom = 12.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                    .align(Alignment.CenterHorizontally),
            )
            Row(Modifier.padding(start = 24.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(OperationIcons.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    "Ma sortie · retour prévu 17:00",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f).padding(start = 20.dp),
                )
                // ⋮ « Annuler la sortie » (spec § 4.3).
                IconButton(onClick = {}) { Icon(Icons.Filled.MoreVert, contentDescription = null) }
            }
            Column(Modifier.padding(start = 68.dp, end = 24.dp, top = 2.dp)) {
                for ((text, ok) in listOf(
                    "Confiée à Galaxy A54, reçue à 09:08" to true,
                    "Son téléphone sonnera à 17:30 sans nouvelles" to false,
                )) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (ok) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.toolMap.accent,
                                modifier = Modifier.size(16.dp).padding(end = 2.dp),
                            )
                        }
                        Text(
                            text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(onClick = {}) { Text("Terminer la sortie") }
                OutlinedButton(onClick = {}) { Text("Changer l'heure") }
            }
        }
    }
}

@Composable
private fun SheetCaption(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun SwitchLine(
    title: String,
    hint: String,
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        fr.toolmap.ui.theme.Switch(checked = true, onCheckedChange = null)
    }
}

/** The watcher's alarm in full screen, as an alarm clock (image 23). */
@Composable
fun AlarmScreen(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxSize().background(scheme.surface).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(72.dp))
        Text("17:30", style = MaterialTheme.typography.displayLarge, color = scheme.onSurface)
        Text("samedi 12 décembre", style = MaterialTheme.typography.titleMedium, color = scheme.onSurfaceVariant)
        Spacer(Modifier.height(36.dp))
        Box(
            Modifier.size(88.dp).clip(CircleShape).background(scheme.errorContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                SettingsIcons.NotificationsActive,
                contentDescription = null,
                tint = scheme.onErrorContainer,
                modifier = Modifier.size(44.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "Pixel 7 n'est pas de retour",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            "Retour prévu à 17:00 (marge 30 min).\nDernière position reçue à 16:42, à 0,74 km du parking des Granges.",
            style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        Spacer(Modifier.weight(1f))
        Button(onClick = {}, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text("Je m'en occupe", style = MaterialTheme.typography.titleMedium)
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 40.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(onClick = {}, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Text("Sortie terminée")
            }
            OutlinedButton(onClick = {}, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Text("Reporter 30 min")
            }
        }
    }
}

/**
 * « Que faire » (image 25): the last position received with its map, the planned route, the calls, and what to tell
 * the 112, ready to read. [position] and [dms] are written by the app's CoordinateFormat.
 */
@Composable
fun WhatToDoScreen(
    map: ImageBitmap,
    mark: Offset,
    token: ImageBitmap,
    name: String,
    position: String,
    dms: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val latLon = unbroken(position)
    val written = unbroken(dms)
    Column(modifier.fillMaxSize().background(scheme.surfaceContainerLow).padding(12.dp)) {
        GroupBlock(
            rows =
                listOf {
                    Column {
                        LastPositionMap(map, mark, token, name)
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            Text(
                                "Dernière position reçue",
                                style = MaterialTheme.typography.labelLarge,
                                color = scheme.primary,
                            )
                            Text("16:42, il y a 49 min", style = MaterialTheme.typography.titleMedium)
                            Text(latLon, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Précision ±8 m · altitude 1108 m · batterie 4 %",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                            Text(
                                "Prévu : aller vers Pointe de la Combe, retour par le même chemin ; " +
                                    "« Par le Lac Vert ; voiture grise au parking des Granges »",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                },
        )
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {}, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Appeler le 112")
            }
            OutlinedButton(onClick = {}, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Text("Appeler Pixel 7")
            }
        }
        GroupBlock(
            rows =
                listOf {
                    Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Quoi dire au 112",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = {}) {
                                Icon(MenuIcons.Copy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copier")
                            }
                        }
                        Text(
                            "Une personne seule n'est pas rentrée d'une randonnée. " +
                                "Elle devait être de retour à 17:00 " +
                                "au parking des Granges, à Chamonix. Sa dernière position connue, à 16:42 : " +
                                "$latLon, soit $written, altitude 1108 m. Elle allait vers la Pointe de la Combe, " +
                                "retour par le même chemin, par le Lac Vert. Voiture grise au parking. " +
                                "Équipement : lampe frontale, couverture de survie.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(end = 8.dp, bottom = 10.dp),
                        )
                    }
                },
        )
    }
}

/** Each coordinate of [coordinates] on one line: no-break spaces inside it, a break allowed only after the comma. */
private fun unbroken(coordinates: String) = coordinates.split(", ").joinToString(", ") { it.replace(' ', '\u00A0') }

/** The height of the small map of « Que faire », and where its crop sits in the picture of the scene (BiasAlignment). */
private val LAST_MAP = 150.dp
private const val LAST_BIAS = 0.78f

/** The scene maps are pictures of the whole screen of the emulator: 411 x 914 dp. */
private val SCENE_WIDTH = 411.dp
private val SCENE_HEIGHT = 914.dp

/** ShareLayers: an old position is drawn at this opacity (FADED); MemberMarkerBitmap: a 32 dp token. */
private const val FADED_TOKEN = 0.45f
private val TOKEN = 32.dp

/**
 * The small map of « Que faire »: the picture of the scene cropped as ContentScale.Crop does it, then the member's token
 * where MapLibre draws it (ShareLayers: faded when old) with its name on the right (MapLabels: 4 dp after the 16 dp
 * radius, 13 dp, #1f1f1f, a 1.6 dp white halo). [mark] is the last position in dp of the picture.
 */
@Composable
private fun LastPositionMap(
    map: ImageBitmap,
    mark: Offset,
    token: ImageBitmap,
    name: String,
) {
    BoxWithConstraints(Modifier.fillMaxWidth().height(LAST_MAP).clipToBounds()) {
        Image(
            map,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(0f, LAST_BIAS),
            modifier = Modifier.matchParentSize(),
        )
        // Crop scales the picture to the width (the height has room to spare), then moves it up by the share of the
        // overflow that the bias gives: (1 + bias) / 2.
        val scale = maxWidth / SCENE_WIDTH
        val top = (SCENE_HEIGHT * scale - LAST_MAP) * ((1 + LAST_BIAS) / 2)
        val x = (mark.x * scale).dp
        val y = (mark.y * scale).dp - top
        Image(
            token,
            contentDescription = null,
            alpha = FADED_TOKEN,
            modifier = Modifier.offset(x - TOKEN / 2, y - TOKEN / 2).size(TOKEN),
        )
        MapLabel(name, Modifier.offset(x + TOKEN / 2 + 4.dp, y - 12.dp).height(24.dp))
    }
}

/** A name on the map as MapLabels writes it: 13 dp, #1f1f1f, over a white halo of 1.6 dp. */
@Composable
private fun MapLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    val halo = with(LocalDensity.current) { 3.2.dp.toPx() }
    val ink = TextStyle(fontSize = 13.sp, color = Color(0xFF1F1F1F))
    Box(modifier, contentAlignment = Alignment.CenterStart) {
        Text(
            text,
            style = ink.copy(color = Color.White, drawStyle = Stroke(halo, join = StrokeJoin.Round)),
            maxLines = 1,
        )
        Text(text, style = ink, maxLines = 1)
    }
}

/**
 * A notification as Android draws it on the emulator of the check (notification-aller-vers.jpg): the launcher icon of
 * ToolMap in its disc, the title followed by « • now », the text under it, the chevron that unfolds it at the top right,
 * then its buttons as words in the colour of the app (Android's own look, not the app's: only the words are ToolMap's).
 */
@Composable
fun NotificationCard(
    time: String,
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    actions: List<String> = emptyList(),
    dark: Boolean = false,
) {
    val surface = if (dark) Color(0xFF2B2D31) else Color(0xFFF2F3F7)
    val onSurface = if (dark) Color(0xFFE6E7EB) else Color(0xFF1B1C1F)
    val dim = if (dark) Color(0xFFB9BBC2) else Color(0xFF5C5E66)
    val accent = if (dark) Color(0xFF9ED0D9) else Color(0xFF1C5B66)
    val pill = if (dark) Color(0xFF44464F) else Color(0xFFD0D2E1)
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(surface)
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = if (actions.isEmpty()) 16.dp else 4.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            LauncherDisc()
            Column(Modifier.weight(1f).padding(start = 20.dp, end = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // One line cut by « … », as Android draws the title of a notification (never a word dropped).
                    Text(
                        title,
                        style = MaterialTheme.typography.titleSmall,
                        color = onSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Text(" • $time", style = MaterialTheme.typography.labelMedium, color = dim, maxLines = 1)
                }
                Text(text, style = MaterialTheme.typography.bodyMedium, color = dim)
            }
            Box(
                Modifier.size(width = 26.dp, height = 18.dp).clip(RoundedCornerShape(9.dp)).background(pill),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = onSurface,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        if (actions.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().padding(start = 48.dp, top = 4.dp)) {
                for (action in actions) {
                    Text(
                        action,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

/** The locked screen of the phone: the clock, the date, the notifications on the wallpaper. */
@Composable
fun Shade(
    clock: String,
    date: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Spacer(Modifier.height(28.dp))
        Text(
            clock,
            style = MaterialTheme.typography.displayMedium,
            color = Color.White,
            modifier = Modifier.padding(start = 8.dp),
        )
        Text(
            date,
            style = MaterialTheme.typography.titleSmall,
            color = Color(0xFFCBD0D6),
            modifier = Modifier.padding(start = 8.dp, bottom = 12.dp),
        )
        content()
    }
}

/** The text of the recording chip and of the Position panel: « 2 h 58 · 5,20 km ». */
fun recordingText(
    millis: Long,
    meters: Double,
): String = TrackFormat.duration(millis) + " · " + Formats().distance(meters)

/** Scratch state so that a test can read where a part of the screen fell, in pixels. */
class Probe {
    var top by mutableIntStateOf(0)
}

/** The small offset helper of the scenes: moves a part by dp. */
fun Modifier.shift(
    x: Dp,
    y: Dp,
): Modifier = offset(x, y)

/**
 * The launcher icon of ToolMap as Android puts it in a notification: the adaptive icon (its paper background and its
 * three maps, mipmap-anydpi/ic_launcher.xml) cut to a 36 dp disc, which shows the middle 72 of its 108 dp.
 */
@Composable
fun LauncherDisc() {
    Box(Modifier.size(36.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.ic_launcher_background), null, Modifier.requiredSize(54.dp))
        Image(painterResource(R.drawable.ic_launcher_foreground), null, Modifier.requiredSize(54.dp))
    }
}

/**
 * The mention of the drawings of Android's own screens, as in the other sessions (`.schema`): white on #122027, with a
 * light edge so that it shows on a dark screen too.
 */
@Composable
fun SchemaNote(
    text: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(10.dp)
    Text(
        text,
        color = Color.White,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        textAlign = TextAlign.Center,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .clip(shape)
                .background(Color(0xFF122027))
                .border(1.dp, Color(0xFF8FA3AD), shape)
                .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

const val SCHEMA_LOCK =
    "Schéma de l'écran verrouillé, pas une capture : son aspect dépend du téléphone et de la version d'Android"

const val SCHEMA_ALARM =
    "Schéma de l'écran d'alarme, pas une capture : son aspect dépend du téléphone et de la version d'Android"

// ---- Question 17: « Enregistrer une zone » --------------------------------------------------------------------------

/**
 * Where the map of tools/sortie/carte_zone.py puts the ground (tools/sortie/zone.json): the same flat projection about
 * the car park as tools/sortie/carte.py, [metersPerDp] at its zoom, in pixels of a screen of [density].
 */
class ZoneFrame(
    private val parkX: Double,
    private val parkY: Double,
    private val parkLat: Double,
    private val parkLon: Double,
    private val metersPerDp: Double,
    private val density: Float,
) {
    private val metersPerDegreeEast = 111_320.0 * kotlin.math.cos(Math.toRadians(parkLat))

    fun project(
        lat: Double,
        lon: Double,
    ): Offset =
        Offset(
            ((parkX + (lon - parkLon) * metersPerDegreeEast / metersPerDp) * density).toFloat(),
            ((parkY - (lat - parkLat) * METERS_PER_DEGREE_NORTH / metersPerDp) * density).toFloat(),
        )

    /** Latitude and longitude of a point of the screen, in dp. */
    fun ground(
        x: Double,
        y: Double,
    ): Pair<Double, Double> =
        parkLat + (parkY - y) * metersPerDp / METERS_PER_DEGREE_NORTH to
            parkLon + (x - parkX) * metersPerDp / metersPerDegreeEast

    private companion object {
        const val METERS_PER_DEGREE_NORTH = 111_132.0
    }
}

/**
 * « Enregistrer une zone » as MapScreen shows it (P29.7, MapsPage.SAVE_AREA): the map with the rectangle of the zone
 * (SaveAreaOverlay: the outside dimmed and the frame under the boxes of the top, the four handles over them), the
 * centre point, the boxes of the top, the zoom buttons 12 dp above the panel, no bar, and SaveAreaPanel at the bottom
 * of the screen, the system bars being hidden on the map. [resources] stand in for the app's own around the panel.
 */
@Composable
fun ZoneScene(
    map: ImageBitmap,
    camera: CameraState,
    frame: ZoneFrame,
    ui: SaveAreaUi,
    maps: MapsViewModel,
    resources: Resources? = null,
) {
    val density = LocalDensity.current
    val mapping = remember(density) { ZoomMapping.forScreen(density.density.toDouble(), 1.0) }
    var panel by remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize()) {
        Image(map, contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
        SaveAreaOverlay(
            selection = ui.selection,
            camera = camera,
            project = frame::project,
            unproject = { _, _ -> null },
            onDrag = { _, _, _ -> },
            handles = false,
        )
        CenterPoint(
            menuEnabled = false,
            menuOpen = false,
            onTap = { _, _ -> },
            onMenu = {},
            onDismiss = {},
            menu = {},
            modifier = Modifier.align(Alignment.Center),
        )
        Box(Modifier.fillMaxSize().padding(12.dp)) {
            MapTopChrome(
                boxes = {
                    MapInfoBoxes(
                        camera = camera,
                        grid = null,
                        mapping = mapping,
                        baseMaxZoom = null,
                        gps = null,
                        satellites = null,
                        targetMeters = null,
                        onAltitudeClick = {},
                    )
                },
                panels = {},
            )
            MapBottomChrome(
                modifier = Modifier.padding(bottom = with(density) { panel.toDp() }),
                attribution = {},
                bar = {},
                end = {
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MapZoomButtons(onZoomIn = {}, onZoomOut = {})
                    }
                },
            )
        }
        SaveAreaOverlay(
            selection = ui.selection,
            camera = camera,
            project = frame::project,
            unproject = { _, _ -> null },
            onDrag = { _, _, _ -> },
            shade = false,
        )
        val own = LocalResources.current
        CompositionLocalProvider(LocalResources provides (resources ?: own)) {
            SaveAreaPanel(
                ui = ui,
                currentTileZoom = mapping.toTileZoom(camera.zoom),
                maps = maps,
                onSave = {},
                onClose = {},
                onHelp = {},
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .onSizeChanged { panel = it.height }
                        .testTag("panneau"),
            )
        }
    }
}

/** What the « Altitudes » row of the relief tools gives to its label (`sa_elevation_row`) instead of map names. */
const val RELIEF_FOR = "soleil, vue"

/**
 * The resources of the app, but the row « Altitudes » asked by the relief tools reads « Altitudes (soleil, vue) », the
 * label of the spec of p41-relief (§ 9), where the row of a map drawn in an elevation band reads « Altitudes (pour
 * IGN Pentes (montagne)) »: so the real panel draws the row of question 17. Every other text is the app's.
 */
class ReliefLabelResources(
    base: Resources,
) : Resources(base.assets, base.displayMetrics, base.configuration) {
    override fun getString(
        id: Int,
        vararg formatArgs: Any?,
    ): String =
        if (id == R.string.sa_elevation_row && formatArgs.singleOrNull() == RELIEF_FOR) {
            "Altitudes ($RELIEF_FOR)"
        } else {
            super.getString(id, *formatArgs)
        }
}

/** The share icons, kept here so that the scenes read alike. */
val EMERGENCY_ICON = ShareIcons.EmergencyShare

/** Unused warning silencer for the map helpers kept for later scenes. */
@Suppress("unused")
private val keep: List<Any> = listOf(BoxScope::class, CameraState::class)
