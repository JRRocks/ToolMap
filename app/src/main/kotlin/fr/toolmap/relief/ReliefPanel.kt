package fr.toolmap.relief

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import fr.toolmap.R
import fr.toolmap.core.relief.AltitudeSource
import fr.toolmap.core.relief.Viewshed
import fr.toolmap.core.settings.BearingFormat
import fr.toolmap.core.sun.SheetSpan
import fr.toolmap.core.sun.SunDay
import fr.toolmap.core.track.TrackFormat
import fr.toolmap.map.MenuIcons
import fr.toolmap.map.PANEL_INSET
import fr.toolmap.map.PanelFold
import fr.toolmap.map.ToolPanel
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.FilledTonalButton
import fr.toolmap.ui.theme.OutlinedButton
import fr.toolmap.ui.theme.toolMap
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/** The colours of the legend (spec § 13): the squares are a little stronger than on the map. */
internal val SHADOW_SQUARE = Color(0x7523395B)
internal val SUN_SQUARE = Color(0x99F5B041)
internal val VISIBLE_SQUARE = Color(0x8C14918C)

/**
 * The panel of the « Soleil et vue » tool (P41.4.5, P41.5.3; aperçus 8, 9, 11, 14): a panel of the bar, its petrol
 * band « Soleil et vue », the tabs Soleil | Vue | Ligne de vue. In the Sun tab, the sheet of a point takes its place
 * while it is open. [center] is the crosshair, for « Viser B ici ».
 */
@Composable
fun ReliefPanel(
    ui: ReliefUi,
    vm: ReliefViewModel,
    center: () -> Pair<Double, Double>,
    maxHeight: Dp,
    modifier: Modifier = Modifier,
    backEnabled: Boolean = true,
) {
    val fmt = LocalFormats.current
    val sheet = ui.sheet
    BackHandler(enabled = backEnabled) { if (sheet != null) vm.closeSheet() else vm.close() }
    // Screen off or the application in the background: the playback stops, and does not start again by itself.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { vm.pause() }
    if (sheet != null && ui.tab == ReliefTab.SUN) {
        SunSheetPanel(ui, sheet, vm, maxHeight, modifier)
        return
    }
    val subtitle =
        when (ui.tab) {
            ReliefTab.SUN -> {
                stringResource(R.string.relief_band_sun, ui.date.format(pattern("EEE d\u00A0MMM yyyy")))
            }

            ReliefTab.VIEW -> {
                val name = ui.origin.name ?: stringResource(R.string.relief_this_point)
                val altitude = eyeBase(ui)
                if (altitude ==
                    null
                ) {
                    name
                } else {
                    stringResource(R.string.relief_band_view, name, nb(fmt.elevation(altitude)))
                }
            }

            ReliefTab.LINE -> {
                ui.line.result?.let { stringResource(R.string.relief_band_line, nb(fmt.distance(it.lengthM))) }
                    ?: stringResource(R.string.relief_band_line_empty)
            }
        }
    // Reduced, the band says the tab and what matters in it (aperçu 42, variant A).
    val foldedTitle =
        when (ui.tab) {
            ReliefTab.SUN -> {
                stringResource(
                    R.string.relief_folded,
                    stringResource(R.string.relief_tab_sun),
                    String.format(Locale.ROOT, "%02d:%02d", ui.shownMinute / 60, ui.shownMinute % 60),
                )
            }

            ReliefTab.VIEW -> {
                val share = ui.view.share
                if (share == null) {
                    stringResource(R.string.relief_tab_view)
                } else {
                    stringResource(
                        R.string.relief_folded,
                        stringResource(R.string.relief_tab_view),
                        stringResource(R.string.relief_visible_share, "${(share * 100).roundToInt()}\u00A0%"),
                    )
                }
            }

            ReliefTab.LINE -> {
                stringResource(R.string.relief_tab_line)
            }
        }
    ToolPanel(
        title = stringResource(R.string.relief_title),
        subtitle = subtitle,
        maxHeight = maxHeight,
        modifier = modifier,
        fold =
            PanelFold(
                ui.folded,
                vm::fold,
                title = foldedTitle,
                // While the time runs, ‖ stays in the reduced band (aperçus 45 to 47, variant A).
                extra =
                    if (ui.playing) {
                        {
                            IconButton(
                                onClick = vm::togglePlay,
                                colors =
                                    IconButtonDefaults.iconButtonColors(
                                        containerColor = Color.White.copy(alpha = 0.15f),
                                        contentColor = Color.White,
                                    ),
                                modifier = Modifier.size(40.dp).testTag("relief-band-pause"),
                            ) {
                                Icon(MenuIcons.Pause, contentDescription = stringResource(R.string.relief_pause))
                            }
                        }
                    } else {
                        null
                    },
            ),
        // With the chevron, at a large text size the date goes to a second line rather than losing its year.
        subtitleLines = 2,
        leading = { Icon(MenuIcons.SunMountain, contentDescription = null, tint = MaterialTheme.toolMap.onShell) },
        onClose = vm::close,
    ) {
        val tabs =
            listOf(
                ReliefTab.SUN to R.string.relief_tab_sun,
                ReliefTab.VIEW to R.string.relief_tab_view,
                ReliefTab.LINE to R.string.relief_tab_line,
            )
        // The three segments keep one height when a label takes two lines (essai du 2026-12-15).
        SingleChoiceSegmentedButtonRow(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(horizontal = PANEL_INSET, vertical = 4.dp),
        ) {
            tabs.forEachIndexed { index, (tab, label) ->
                val selected = ui.tab == tab
                SegmentedButton(
                    selected = selected,
                    onClick = { vm.setTab(tab) },
                    shape = SegmentedButtonDefaults.itemShape(index, tabs.size),
                    modifier = Modifier.fillMaxHeight().testTag("relief-tab-$index"),
                    // Narrow inner sides, where the segments meet by a straight divider, so that a two-line label
                    // keeps room for its ✓ (essai du 2026-12-15, 360 dp, ×1,3). The rounded ends keep the
                    // selector's own padding, plus SEGMENT_END_PAD below.
                    contentPadding =
                        PaddingValues(
                            start = if (index == 0) SEGMENT_OUTER_PAD else SEGMENT_INNER_PAD,
                            end = if (index == tabs.lastIndex) SEGMENT_OUTER_PAD else SEGMENT_INNER_PAD,
                        ),
                    // The ✓ is drawn in the label's row so that the label's width leaves room for it: the
                    // selector's own icon slot lets a two-line label run under it (essai du 2026-12-15).
                    icon = {},
                    label = {
                        Row(
                            // Clear of the rounded ends of the selector, at 1,3 as at 1,0 (essai du 2026-12-15:
                            // « ✓ Ligne de vue » had its last letter cut by the outline).
                            modifier =
                                Modifier.padding(
                                    start = if (index == 0) SEGMENT_END_PAD else 0.dp,
                                    end = if (index == tabs.lastIndex) SEGMENT_END_PAD else 0.dp,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(SegmentedButtonDefaults.IconSize),
                                )
                                Spacer(Modifier.width(SEGMENT_ICON_GAP))
                            }
                            Text(
                                stringResource(label),
                                // Two lines at a large text size rather than a cut word (essai du 2026-12-14).
                                maxLines = 2,
                                textAlign = TextAlign.Center,
                                style =
                                    MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, letterSpacing = 0.sp),
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    },
                )
            }
        }
        when (ui.tab) {
            ReliefTab.SUN -> SunTab(ui, vm, fmt)
            ReliefTab.VIEW -> ViewTab(ui, vm, fmt)
            ReliefTab.LINE -> LineTab(ui, vm, fmt, center)
        }
    }
}

/**
 * The accent disc of the playback: ▶, or ‖ while the time runs (aperçus 45 to 47, variant A). 40 dp as the arrows and
 * the round « Maintenant » (Soleil 23 A, 2026-12-16).
 */
@Composable
private fun PlayButton(
    playing: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        colors =
            IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.toolMap.accent,
                contentColor = MaterialTheme.toolMap.onAccent,
            ),
        modifier = Modifier.size(DAY_BUTTON).testTag("relief-play"),
    ) {
        Icon(
            if (playing) MenuIcons.Pause else Icons.Filled.PlayArrow,
            contentDescription = stringResource(if (playing) R.string.relief_pause else R.string.relief_play),
        )
    }
}

/** The altitude the eye stands on: the waypoint's or the position's when above the relief, else the relief. */
private fun eyeBase(ui: ReliefUi): Double? {
    val known = ui.origin.knownAltitudeM
    val relief = ui.view.reliefM
    return when {
        known != null && (relief == null || known > relief) -> known
        else -> relief
    }
}

@Composable
private fun SunTab(
    ui: ReliefUi,
    vm: ReliefViewModel,
    fmt: Formats,
) {
    val tile = MaterialTheme.toolMap.tile
    // The row of the day drawn tighter (Soleil 23 A, 2026-12-16): 8 dp from the edges, 6 dp between the buttons, so
    // that « 30 septembre » holds at 360 dp with text ×1,3.
    Row(
        Modifier.fillMaxWidth().padding(horizontal = DAY_ROW_INSET, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = { vm.shiftDay(-1) },
            colors = IconButtonDefaults.iconButtonColors(containerColor = tile),
            modifier = Modifier.size(40.dp),
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.relief_previous_day))
        }
        Text(
            ui.date.format(pattern("EEEE d\u00A0MMMM")),
            style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.sp),
            textAlign = TextAlign.Center,
            // A visible margin from the arrows' discs (essai du 2026-12-15).
            modifier = Modifier.weight(1f).padding(horizontal = DATE_ARROW_GAP).testTag("relief-date"),
            maxLines = 2,
        )
        IconButton(
            onClick = { vm.shiftDay(1) },
            colors = IconButtonDefaults.iconButtonColors(containerColor = tile),
            modifier = Modifier.size(40.dp),
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.relief_next_day))
        }
        // Clear of the arrow's touch area, which reaches 4 dp beyond its 40 dp disc (essai du 2026-12-15).
        Spacer(Modifier.width(DAY_BUTTON_GAP))
        // ▶ makes the time run, ‖ stops it (aperçus 45 to 47, variant A, chosen on 2026-12-15).
        PlayButton(ui.playing, enabled = ui.day?.polar != SunDay.Polar.NIGHT, onClick = vm::togglePlay)
        Spacer(Modifier.width(DAY_BUTTON_GAP))
        // « Maintenant » as a round button with an icon, on every screen (aperçus 48 and 49, variant C, chosen on
        // 2026-12-15).
        OutlinedIconButton(onClick = vm::now, modifier = Modifier.testTag("relief-now")) {
            Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.relief_now))
        }
    }
    TimeSlider(
        date = ui.date,
        minute = ui.shownMinute,
        day = ui.day,
        elevationAt = { minute -> vm.elevationAt(minute) },
        onDrag = vm::drag,
        onRelease = vm::release,
        modifier = Modifier.padding(horizontal = PANEL_INSET),
    )
    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val sun = vm.sunShown()
        if (sun.elevationDeg <= 0.0) {
            Text(stringResource(R.string.relief_sun_down), style = MaterialTheme.typography.bodyLarge)
        } else {
            Text(
                stringResource(
                    R.string.relief_sun_figures,
                    "${sun.elevationDeg.roundToInt()}°",
                    "${nb(fmt.bearing(BearingFormat.normalize(sun.azimuthDeg)))} (${compass16(sun.azimuthDeg)})",
                ),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, letterSpacing = 0.sp),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            LegendSquare(SHADOW_SQUARE)
            Text(stringResource(R.string.relief_legend_shadow), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(20.dp))
            LegendSquare(SUN_SQUARE)
            Text(stringResource(R.string.relief_legend_sun), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (ui.missing) {
            Text(
                stringResource(R.string.relief_missing),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Text(
            stringResource(R.string.relief_hint_tap),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun LegendSquare(color: Color) {
    // By night the dark shadow square gets the outline of the theme, else it melts into the panel (essai du 2026-12-14).
    val night = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    Box(
        Modifier
            .size(16.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(color)
            .then(
                if (night) {
                    Modifier.border(
                        1.dp,
                        MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(4.dp),
                    )
                } else {
                    Modifier
                },
            ),
    )
    Spacer(Modifier.width(10.dp))
}

/** The sheet of a point (aperçus 9 and 15): the direct sun behind the ridges, the horizon band, the hours. */
@Composable
private fun SunSheetPanel(
    ui: ReliefUi,
    sheet: SunSheetUi,
    vm: ReliefViewModel,
    maxHeight: Dp,
    modifier: Modifier,
) {
    val fmt = LocalFormats.current
    val horizon = sheet.horizon
    val facts = sheet.sheet
    val known = ui.origin.knownAltitudeM?.takeIf { sheet.lat == ui.origin.lat && sheet.lon == ui.origin.lon }
    val ground = known ?: horizon?.groundM?.takeIf { !it.isNaN() }
    // No elevation at the point (offline, outside the saved zones): nothing to compute, and the sheet says so.
    val unknown = horizon != null && ground == null
    val subtitle =
        if (unknown) {
            stringResource(R.string.relief_missing)
        } else if (horizon == null || ground == null) {
            stringResource(R.string.relief_sheet_loading)
        } else {
            // The bands end on round distances (« 60 km », « 12 km »).
            val reach =
                nb(
                    fmt.size(
                        ((horizon.reachM / 1000).roundToInt() * 1000).coerceAtLeast(1000),
                    ),
                )
            if (horizon.allComplete) {
                stringResource(R.string.relief_sheet_reach, nb(fmt.elevation(ground)), reach)
            } else {
                stringResource(R.string.relief_sheet_reach_missing, nb(fmt.elevation(ground)), reach)
            }
        }
    ToolPanel(
        title = stringResource(R.string.relief_sheet_title, ui.date.format(pattern("EEE d\u00A0MMM"))),
        subtitle = subtitle,
        maxHeight = maxHeight,
        modifier = modifier,
        leading = { Icon(MenuIcons.Sun, contentDescription = null, tint = MaterialTheme.toolMap.onShell) },
        onClose = vm::closeSheet,
        subtitleLines = 2,
        // Reduced with the panel: a touch on the map opens the sheet without opening the panel again.
        fold = PanelFold(ui.folded, vm::fold),
    ) {
        if (unknown) {
            Text(
                stringResource(R.string.relief_missing),
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.error,
            )
            return@ToolPanel
        }
        if (horizon == null || facts == null) {
            Text(
                stringResource(R.string.relief_sheet_loading),
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@ToolPanel
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            val first = facts.firstSunMs
            val last = facts.lastSunMs
            // The pill goes under the hours when both do not fit on one line, rather than the end hour being
            // dropped (essai du 2026-12-15, 360 dp, ×1,3).
            FlowRow(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    if (first != null && last != null) "${hm(first)}\u00A0→\u00A0${hm(last)}" else "—",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.padding(end = 8.dp).testTag("relief-sheet-hours"),
                )
                if (first != null) {
                    Text(
                        stringResource(R.string.relief_sheet_total, nb(TrackFormat.duration(facts.directMs))),
                        style = MaterialTheme.typography.titleMedium,
                        color = onChosenTint(),
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(chosenTint())
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                stringResource(if (first != null) R.string.relief_sheet_direct else R.string.relief_sheet_no_sun),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(8.dp))
            HorizonBandView(
                horizon = horizon,
                lat = sheet.lat,
                lon = sheet.lon,
                date = ui.date,
                modifier = Modifier.fillMaxWidth().height(HORIZON_BAND_HEIGHT),
            )
            val day = facts.day
            SheetRow(
                stringResource(R.string.relief_sheet_rise_set),
                when (day.polar) {
                    SunDay.Polar.DAY -> stringResource(R.string.relief_polar_day)
                    SunDay.Polar.NIGHT -> stringResource(R.string.relief_polar_night)
                    SunDay.Polar.NONE -> "${hmOr(day.sunrise)} · ${hmOr(day.sunset)}"
                },
            )
            SheetRow(
                stringResource(R.string.relief_sheet_noon),
                "${hm(day.noon)} · ${day.noonElevationDeg.roundToInt()}°",
            )
            SpanRow(stringResource(R.string.relief_sheet_golden), facts.goldenMorning, facts.goldenEvening)
            SpanRow(stringResource(R.string.relief_sheet_blue), facts.blueMorning, facts.blueEvening)
            day.civilDusk?.let { SheetRow(stringResource(R.string.relief_sheet_night), hm(it)) }
        }
    }
}

@Composable
private fun SheetRow(
    label: String,
    value: String,
) {
    HorizontalDivider()
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = SHEET_TEXT, modifier = Modifier.weight(1f))
        Text(
            value,
            style = SHEET_TEXT,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
        )
    }
}

/** A golden or blue hour row: each span in bold, or greyed with « caché » when the ridges hide it all along. */
@Composable
private fun SpanRow(
    label: String,
    morning: SheetSpan?,
    evening: SheetSpan?,
) {
    if (morning == null && evening == null) return
    HorizontalDivider()
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        // On one line, as aperçu 9: the hours take the room they need, the label keeps its words together.
        Text(label, style = SHEET_TEXT, maxLines = 1, softWrap = false)
        // At a large text size the evening goes under the morning, at the end, never cut (essai du 2026-12-14).
        FlowRow(
            Modifier.weight(1f).padding(start = 8.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            listOfNotNull(morning, evening).forEachIndexed { index, span ->
                if (index > 0) Text(" · ", style = SHEET_TEXT)
                SpanText(span)
            }
        }
    }
}

@Composable
private fun SpanText(span: SheetSpan) {
    val litStart = span.litStartMs
    val litEnd = span.litEndMs
    if (span.hidden || litStart == null || litEnd == null) {
        Text(
            "${hm(span.startMs)}–${hm(span.endMs)} ${stringResource(R.string.relief_hidden)}",
            style = SHEET_TEXT,
            maxLines = 1,
            // The grey without transparency, 6,45:1 by day and 8,15:1 by night (aperçu 51, chosen on 2026-12-15).
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        Text(
            "${hm(litStart)}–${hm(litEnd)}",
            style = SHEET_TEXT,
            maxLines = 1,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun ViewTab(
    ui: ReliefUi,
    vm: ReliefViewModel,
    fmt: Formats,
) {
    val view = ui.view
    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val relief = view.reliefM
        Text(
            when {
                ui.origin.source == AltitudeSource.WAYPOINT && relief != null &&
                    (ui.origin.knownAltitudeM ?: 0.0) > relief -> {
                    stringResource(R.string.relief_view_alt_waypoint, nb(fmt.elevation(relief)))
                }

                ui.origin.source == AltitudeSource.POSITION && relief != null &&
                    (ui.origin.knownAltitudeM ?: 0.0) > relief -> {
                    stringResource(R.string.relief_view_alt_position, nb(fmt.elevation(relief)))
                }

                ui.origin.knownAltitudeM == null -> {
                    stringResource(R.string.relief_view_alt_none)
                }

                else -> {
                    stringResource(R.string.relief_view_alt_relief)
                }
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.relief_eye),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            val tile = MaterialTheme.toolMap.tile
            val less = stringResource(R.string.relief_eye_less)
            IconButton(
                onClick = { vm.setEye(view.eyeM - ReliefViewModel.EYE_STEP_M) },
                colors = IconButtonDefaults.iconButtonColors(containerColor = tile),
                modifier = Modifier.semantics { contentDescription = less },
            ) { Text("−", style = MaterialTheme.typography.titleLarge) }
            Text(
                metres(view.eyeM),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(72.dp),
            )
            IconButton(
                onClick = { vm.setEye(view.eyeM + ReliefViewModel.EYE_STEP_M) },
                colors = IconButtonDefaults.iconButtonColors(containerColor = tile),
            ) { Icon(Icons.Filled.Add, stringResource(R.string.relief_eye_more)) }
        }
        ChoiceRow(stringResource(R.string.relief_see), 8.dp) {
            Choice(stringResource(R.string.relief_see_ground), view.seeGround) { vm.setSeeGround(true) }
            Choice(stringResource(R.string.relief_see_person), !view.seeGround) { vm.setSeeGround(false) }
        }
        ChoiceRow(stringResource(R.string.relief_radius), 6.dp) {
            for (r in Viewshed.RADII_M) {
                Choice(nb(fmt.size(r.toInt())), view.radiusM == r) { vm.setRadius(r) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            LegendSquare(VISIBLE_SQUARE)
            Text(
                stringResource(R.string.relief_legend_visible),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            val share = view.share
            Text(
                when {
                    view.computing -> stringResource(R.string.relief_computing)
                    share == null -> ""
                    else -> stringResource(R.string.relief_visible_share, "${(share * 100).roundToInt()}\u00A0%")
                },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
        }
        if (ui.missing || (!view.computing && view.share == null)) {
            Text(
                stringResource(R.string.relief_missing),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

/**
 * A label and its choices on one line as aperçu 11; at a large text size the label keeps its word whole and the
 * choices go on a second line, at the end (essai du 2026-12-14).
 */
@Composable
private fun ChoiceRow(
    label: String,
    spacing: Dp,
    choices: @Composable () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, softWrap = false)
        FlowRow(
            Modifier.weight(1f).padding(start = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) { choices() }
    }
}

/** The light teal of a chosen item (aperçu 11) by day; by night a deep teal, under light text (essai du 2026-12-14). */
@Composable
private fun chosenTint(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) Color(0xFF1E4A48) else Color(0xFFD4EEEC)

@Composable
private fun onChosenTint(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) Color(0xFFD4EEEC) else MaterialTheme.toolMap.onTile

/** A compact choice of the View tab (aperçu 11): outlined, or tinted with a check when chosen. */
@Composable
private fun Choice(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tint = chosenTint()
    val onTint = onChosenTint()
    Row(
        Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (selected) {
                    Modifier.background(tint)
                } else {
                    Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                },
            ).selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = onTint,
            )
            Spacer(Modifier.width(4.dp))
        }
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) onTint else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun LineTab(
    ui: ReliefUi,
    vm: ReliefViewModel,
    fmt: Formats,
    center: () -> Pair<Double, Double>,
) {
    val line = ui.line
    val result = line.result
    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when {
            line.b == null -> {
                Text(
                    stringResource(R.string.relief_line_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            result == null -> {
                Text(stringResource(R.string.relief_computing), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            else -> {
                VerdictCard(result, fmt)
                LineProfileView(result, fmt, Modifier.fillMaxWidth().height(PROFILE_HEIGHT))
                val a = line.a
                if (a != null) {
                    val altitude = result.eyeA.baseM
                    val source =
                        stringResource(
                            when (result.eyeA.source) {
                                AltitudeSource.WAYPOINT -> R.string.relief_alt_waypoint
                                AltitudeSource.POSITION -> R.string.relief_alt_position
                                AltitudeSource.RELIEF -> R.string.relief_alt_relief
                            },
                        )
                    Text(
                        stringResource(
                            R.string.relief_line_a,
                            a.name ?: stringResource(R.string.relief_this_point),
                            if (altitude.isNaN()) "—" else nb(fmt.elevation(altitude)),
                            source,
                            metres(ui.view.eyeM),
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Text(
                    if (ui.view.seeGround) {
                        stringResource(R.string.relief_line_b_ground)
                    } else {
                        stringResource(R.string.relief_line_b_person, metres(Viewshed.PERSON_M))
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (result.anyMissing || ui.missing) {
                    Text(
                        stringResource(R.string.relief_missing),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
        // Both buttons keep one height when one label takes two lines (essai du 2026-12-15).
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledTonalButton(
                onClick = {
                    val (lat, lon) = center()
                    vm.aimB(lat, lon)
                },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentPadding = BUTTON_PADDING,
            ) {
                Icon(Icons.Filled.Place, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(R.string.relief_line_aim),
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            FilledTonalButton(
                onClick = vm::swap,
                enabled = line.b != null,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentPadding = BUTTON_PADDING,
            ) {
                Icon(MenuIcons.SwapHoriz, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(R.string.relief_line_swap),
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun VerdictCard(
    result: fr.toolmap.core.relief.LineOfSightResult,
    fmt: Formats,
) {
    val visible = result.visible
    val colours = verdictColours(visible, MaterialTheme.colorScheme.surface.luminance() < 0.5f)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colours.background)
            .then(
                colours.border?.let { Modifier.border(1.dp, it, RoundedCornerShape(16.dp)) } ?: Modifier,
            ).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (visible) MenuIcons.Visibility else MenuIcons.VisibilityOff,
            contentDescription = null,
            tint = colours.icon,
            modifier = Modifier.size(32.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column {
            Text(
                stringResource(if (visible) R.string.relief_line_visible else R.string.relief_line_hidden),
                style = MaterialTheme.typography.titleMedium,
                color = colours.title,
            )
            Text(
                if (visible) {
                    val margin = if (result.obstacleIndex >= 0) -result.obstacleGapM else result.clearanceM
                    stringResource(R.string.relief_line_visible_detail, nb(fmt.distance(margin.coerceAtLeast(0.0))))
                } else {
                    stringResource(
                        R.string.relief_line_hidden_detail,
                        nb(fmt.distance(result.obstacleDistanceM)),
                        nb(fmt.elevation(result.obstacleGroundM)),
                        nb(fmt.distance(result.obstacleGapM)),
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colours.detail,
            )
        }
    }
}

/** The colours of the verdict of the line of sight. */
internal data class VerdictColours(
    val background: Color,
    val border: Color?,
    val icon: Color,
    val title: Color,
    val detail: Color,
)

/**
 * By day the light cards of aperçu 14; by night a dark tinted card, its outline and icon in colour, its text light
 * (aperçu 41, variant A, chosen on 2026-12-14: title 11,4:1 and 9,7:1, detail 9,4:1 and 7,8:1).
 */
internal fun verdictColours(
    visible: Boolean,
    night: Boolean,
): VerdictColours =
    when {
        night && visible -> {
            VerdictColours(
                Color(0xFF103E3B),
                Color(0xFF5CC9C2),
                Color(0xFF5CC9C2),
                Color(0xFFCDEFEA),
                Color(0xFFA9DCD6),
            )
        }

        night -> {
            VerdictColours(
                Color(0xFF3D201C),
                Color(0xFFFF8F70),
                Color(0xFFFF8F70),
                Color(0xFFFFDAD4),
                Color(0xFFF3C3BB),
            )
        }

        visible -> {
            VerdictColours(Color(0xFFDDF1EF), null, Color(0xFF14918C), DAY_TEXT, DAY_TEXT)
        }

        else -> {
            VerdictColours(Color(0xFFFBE5E3), null, Color(0xFFD2643C), DAY_TEXT, DAY_TEXT)
        }
    }

/** The text of the light cards: the theme's text by day (onSurface of the light theme). */
private val DAY_TEXT = Color(0xFF122027)

/** The rows of the sheet: 13 sp, as aperçu 9, so that « Heure dorée » and its two spans hold on one line. */
private val SHEET_TEXT = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp)

private val BUTTON_PADDING = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
private val BUTTON_TEXT = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)

/** The room kept between a label and the rounded end of the tab selector. */
private val SEGMENT_END_PAD = 8.dp

/** Between the date and the discs of its arrows. */
private val DATE_ARROW_GAP = 4.dp
private val DAY_BUTTON = 40.dp
private val DAY_BUTTON_GAP = 6.dp
private val DAY_ROW_INSET = 8.dp

/** Between the ✓ and its label. */
private val SEGMENT_ICON_GAP = 6.dp

/** The selector's own padding, at its rounded ends. */
private val SEGMENT_OUTER_PAD = 12.dp

/** Where two segments meet by a straight divider. */
private val SEGMENT_INNER_PAD = 4.dp

internal val HORIZON_BAND_HEIGHT = 150.dp
internal val PROFILE_HEIGHT = 170.dp

/** The dates of the tool in French, as the rest of the app writes them (« mar. 8 déc. 2026 »). */
internal fun pattern(text: String): DateTimeFormatter = DateTimeFormatter.ofPattern(text, Locale.FRENCH)

/** An instant as « 17:22 » in the phone's time zone, rounded to the nearest minute. */
internal fun hm(ms: Long): String =
    Instant
        .ofEpochMilli(ms + 30_000L)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
        .let { String.format(Locale.ROOT, "%02d:%02d", it.hour, it.minute) }

private fun hmOr(ms: Long?): String = ms?.let(::hm) ?: "—"

/**
 * A number and its unit kept together (« 21 m », « 3,81 km », « 4 h 01 »): never « 21 » at the end of a line and « m. »
 * at the start of the next, with a large text (essai du 2026-12-15).
 */
internal fun nb(text: String): String = text.replace(' ', '\u00A0')

/** « 1,7 m »: one decimal, the decimal separator of the phone, the unit kept with the number. */
internal fun metres(m: Double): String = String.format(Locale.getDefault(), "%.1f\u00A0m", m)

private val COMPASS16 =
    // The letters of the application (Soleil 19 a, chosen on 2026-12-15), as `Navigation`: SW, W, NW.
    listOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")

/** The direction of the sun in 16 points (« SSE »). */
internal fun compass16(azimuthDeg: Double): String {
    val a = (azimuthDeg % 360.0 + 360.0) % 360.0
    return COMPASS16[((a + 11.25) / 22.5).toInt() % 16]
}
