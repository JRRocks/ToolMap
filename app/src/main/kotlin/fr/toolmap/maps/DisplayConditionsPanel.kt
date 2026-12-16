package fr.toolmap.maps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.geo.Navigation
import fr.toolmap.core.layers.ElevationBar
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.LayerElevation
import fr.toolmap.core.layers.LayerZoom
import fr.toolmap.core.layers.RangeLogic
import fr.toolmap.core.layers.Season
import fr.toolmap.core.layers.ZoomBar
import fr.toolmap.core.terrain.AspectRose
import fr.toolmap.core.terrain.SlopeBar
import fr.toolmap.core.terrain.TerrainPoint
import fr.toolmap.core.zone.ZoneCondition
import fr.toolmap.layers.RangeBar
import fr.toolmap.map.FoldableContent
import fr.toolmap.map.PanelBand
import fr.toolmap.map.PanelFold
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.ui.EntryField
import fr.toolmap.ui.ValueDialog
import fr.toolmap.ui.ValuePill
import fr.toolmap.ui.theme.DropdownMenu
import fr.toolmap.ui.theme.toolMap
import kotlin.math.roundToInt

private val LOGIC_WIDTH = 168.dp
private val LABEL_WIDTH = 116.dp

// The row under a bar (EndsRow): where its ends start and stop, as in the aperçus; the track of the bar between the
// handles' room (16 dp of the row, the label, 4 dp, then 18 dp of the bar; 4 + 48 + 18 dp at the other end); 16 dp of
// the panel's edge at most, and 6 dp between two words.
private val ENDS_START = LABEL_WIDTH + 27.dp
private val ENDS_END = 59.dp
private val TRACK_START = LABEL_WIDTH + 38.dp
private val TRACK_END = 70.dp
private val ENDS_EDGE = 16.dp
private val ENDS_GAP = 6.dp

/**
 * « Conditions d'affichage » of a layer (P20, variant A validated on 2026-10-23), compact since P29.3 (« Strates »): a
 * panel at the bottom of the map, which stays visible and usable above it, under the petrol band (its ✕ and Back come
 * back to the maps panel, the line of the layer still unfolded). The zoom range and the elevation band are bars in line
 * with their label; ET / OU and its sentence show only when both are set. A bar applies its range when the finger lifts
 * (the map is redrawn then); the choice ET / OU and the resets apply at once. Since P41.1 (variant A, preview
 * `02-A-panneau`), « Ajouter une condition » adds a slope line (bar 0 to « 60° et + ») or an aspect line (rose of 8
 * sectors), each with ✕ to take it away; ET / OU then joins the zoom range to all the other conditions.
 */
@Composable
fun DisplayConditionsPanel(
    layer: LayerConfig,
    name: String,
    currentZoom: Double,
    /** Ground elevation at the centre of the map, marked on the elevation bar; `null` while unknown. */
    centerElevation: Double?,
    /** Slope and aspect of the ground at the centre, marked on the slope bar and the rose; `null` while unknown. */
    centerTerrain: TerrainPoint?,
    onZoomRange: (min: Int?, max: Int?) -> Unit,
    onElevationRange: (min: Int?, max: Int?, logic: RangeLogic) -> Unit,
    onSlopeRange: (min: Int?, max: Int?) -> Unit,
    onAspects: (aspects: Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    /** « Neige du bulletin » is offered by « Ajouter une condition »: the bulletins are on (P41.1.8.3, spec § 4.4). */
    snowOffered: Boolean = false,
    /** The bulletin of the massif at the centre, said under « Neige du bulletin »; null without a valid one. */
    snowBulletin: SnowBulletin? = null,
    onSnowLine: (on: Boolean) -> Unit = {},
    /** « Zone » (P41.2.3): opens the sheet « Zone du calque » in place of the panel. */
    onOpenZone: () -> Unit = {},
    onZone: (ZoneCondition?) -> Unit = {},
    /** « Saison » (P41.2.4): `null` for all year. */
    onSeason: (Season?) -> Unit = {},
    /**
     * Reduced to its band, which says the layer and its conditions as the line « Conditions d'affichage » of its sheet,
     * on two lines at most (question 9 of the test version, answer A).
     */
    fold: PanelFold? = null,
) {
    var seasonOpen by remember { mutableStateOf(false) }
    // What the bars show while a finger moves them; the layer itself changes when it lifts.
    val zoomBar = ZoomBar.rangeOf(layer.displayMinZoom, layer.displayMaxZoom)
    val bandBar = ElevationBar.rangeOf(layer.displayMinElevation, layer.displayMaxElevation)
    var zoomDraft by remember(layer.displayMinZoom, layer.displayMaxZoom) { mutableStateOf(zoomBar) }
    var bandDraft by remember(layer.displayMinElevation, layer.displayMaxElevation) { mutableStateOf(bandBar) }
    // A handle that does not move keeps its bound, even one typed beyond the bar or between two steps (P23).
    val (zoomMin, zoomMax) =
        ZoomBar.keptBounds(layer.displayMinZoom to layer.displayMaxZoom, zoomBar, zoomDraft, ZoomBar::toBounds)
    val (bandMin, bandMax) =
        ZoomBar.keptBounds(
            layer.displayMinElevation to layer.displayMaxElevation,
            bandBar,
            bandDraft,
            ElevationBar::toBounds,
        )
    val slopeBar = SlopeBar.rangeOf(layer.displayMinSlope, layer.displayMaxSlope)
    var slopeDraft by remember(layer.displayMinSlope, layer.displayMaxSlope) { mutableStateOf(slopeBar) }
    val (slopeMin, slopeMax) =
        ZoomBar.keptBounds(layer.displayMinSlope to layer.displayMaxSlope, slopeBar, slopeDraft, SlopeBar::toBounds)
    var typing by remember { mutableStateOf<Typed?>(null) }
    // Lines added by « Ajouter une condition » and not set yet (full range, all 8 aspects): kept while the panel is open.
    var added by remember(layer.id) { mutableStateOf(emptySet<Added>()) }
    val showSlope = layer.hasSlopeRange || Added.SLOPE in added
    val showAspects = layer.hasAspects || Added.ASPECTS in added
    val draft =
        layer.copy(
            displayMinZoom = zoomMin,
            displayMaxZoom = zoomMax,
            displayMinElevation = bandMin,
            displayMaxElevation = bandMax,
            displayMinSlope = slopeMin,
            displayMaxSlope = slopeMax,
        )
    val drawnNow = LayerElevation.isDrawnAt(draft, currentZoom)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp)),
        color = MaterialTheme.toolMap.panel,
        shadowElevation = 8.dp,
    ) {
        Column {
            PanelBand(
                title = stringResource(R.string.maps_layer_conditions),
                subtitle = name,
                fold = fold?.copy(subtitle = "$name · ${conditionsSummary(layer)}", subtitleLines = 2),
                close = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close))
                    }
                },
            )
            FoldableContent(fold?.folded == true) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 4.dp, bottom = 8.dp)) {
                    val zoomSummary = zoomSummary(zoomMin, zoomMax)
                    val zoomLabel = stringResource(R.string.cond_section_zoom)
                    BarRow(
                        label = zoomLabel,
                        value = {
                            ValuePill(zoomShort(zoomMin, zoomMax), zoomLabel, onClick = { typing = Typed.ZOOM })
                        },
                        onReset = { onZoomRange(null, null) }.takeIf { layer.hasZoomRange },
                    ) {
                        RangeBar(
                            range = zoomDraft,
                            max = ZoomBar.MAX,
                            cursor = currentZoom,
                            activeNow = drawnNow,
                            description = stringResource(R.string.layers_display_bar),
                            stateText = zoomSummary,
                            onChange = { zoomDraft = it },
                            onRelease = {
                                val (low, high) =
                                    ZoomBar.keptBounds(
                                        layer.displayMinZoom to layer.displayMaxZoom,
                                        zoomBar,
                                        zoomDraft,
                                        ZoomBar::toBounds,
                                    )
                                if (low != layer.displayMinZoom || high != layer.displayMaxZoom) onZoomRange(low, high)
                            },
                            beyondEnd = ZoomBar.isBeyond(zoomMax),
                        )
                    }
                    if (ZoomBar.isBeyond(zoomMax)) BeyondLine(stringResource(R.string.cond_beyond_zoom, zoomMax ?: 0))
                    val bandSummary = bandSummary(bandMin, bandMax)
                    val bandLabel = stringResource(R.string.cond_section_elevation)
                    BarRow(
                        label = bandLabel,
                        value = {
                            ValuePill(bandPill(bandMin, bandMax), bandLabel, onClick = { typing = Typed.ELEVATION })
                        },
                        onReset = { onElevationRange(null, null, layer.rangeLogic) }.takeIf { layer.hasElevationRange },
                    ) {
                        RangeBar(
                            range = bandDraft,
                            max = ElevationBar.STEPS,
                            cursor = centerElevation?.let(ElevationBar::positionOf),
                            activeNow = drawnNow,
                            description = stringResource(R.string.cond_elevation_bar),
                            stateText = bandSummary,
                            onChange = { bandDraft = it },
                            onRelease = {
                                val (low, high) =
                                    ZoomBar.keptBounds(
                                        layer.displayMinElevation to layer.displayMaxElevation,
                                        bandBar,
                                        bandDraft,
                                        ElevationBar::toBounds,
                                    )
                                if (low != layer.displayMinElevation || high != layer.displayMaxElevation) {
                                    onElevationRange(low, high, layer.rangeLogic)
                                }
                            },
                            belowStart = ElevationBar.isBelow(bandMin),
                            beyondEnd = ElevationBar.isBeyond(bandMax),
                        )
                    }
                    if (ElevationBar.isBelow(bandMin)) BeyondLine(stringResource(R.string.cond_below_alt, bandMin ?: 0))
                    if (ElevationBar.isBeyond(
                            bandMax,
                        )
                    ) {
                        BeyondLine(stringResource(R.string.cond_beyond_alt, bandMax ?: 0))
                    }
                    EndsRow(
                        start = stringResource(R.string.cond_alt_start),
                        centre = centerElevation?.let { stringResource(R.string.cond_alt_center, it.roundToInt()) },
                        end = stringResource(R.string.cond_alt_end, ElevationBar.MAX_METERS),
                        cursor = centerElevation?.let { (ElevationBar.positionOf(it) / ElevationBar.STEPS).toFloat() },
                    )
                    if (showSlope) {
                        val slopeLabel = stringResource(R.string.cond_section_slope)
                        BarRow(
                            label = slopeLabel,
                            value = {
                                ValuePill(slopeShort(slopeMin, slopeMax), slopeLabel, onClick = {
                                    typing = Typed.SLOPE
                                })
                            },
                            onReset = null,
                            onRemove = {
                                added = added - Added.SLOPE
                                if (layer.displayMinSlope != null ||
                                    layer.displayMaxSlope != null
                                ) {
                                    onSlopeRange(null, null)
                                }
                            },
                            removeLabel = slopeLabel,
                        ) {
                            RangeBar(
                                range = slopeDraft,
                                max = SlopeBar.MAX,
                                cursor = centerTerrain?.slope?.toDouble(),
                                activeNow = drawnNow,
                                description = stringResource(R.string.cond_slope_bar),
                                stateText = slopeSummary(slopeMin, slopeMax),
                                onChange = { slopeDraft = it },
                                onRelease = {
                                    val (low, high) =
                                        ZoomBar.keptBounds(
                                            layer.displayMinSlope to layer.displayMaxSlope,
                                            slopeBar,
                                            slopeDraft,
                                            SlopeBar::toBounds,
                                        )
                                    if (low != layer.displayMinSlope || high != layer.displayMaxSlope) {
                                        onSlopeRange(low, high)
                                    }
                                },
                            )
                        }
                        EndsRow(
                            start = stringResource(R.string.cond_slope_start),
                            centre = centerTerrain?.let { stringResource(R.string.cond_slope_center, it.slope) },
                            end = stringResource(R.string.cond_slope_end, SlopeBar.MAX),
                            cursor = centerTerrain?.let { it.slope.toFloat() / SlopeBar.MAX },
                        )
                        if (LayerZoom.shownZoom(currentZoom) < SlopeBar.SHARP_ZOOM) {
                            Text(
                                stringResource(R.string.cond_slope_soft, SlopeBar.SHARP_ZOOM),
                                style = MaterialTheme.typography.labelSmall,
                                color = muted,
                                modifier = Modifier.padding(start = 16.dp + LABEL_WIDTH + 4.dp + 18.dp, bottom = 2.dp),
                            )
                        }
                    }
                    if (showAspects) {
                        val aspectLabel = stringResource(R.string.cond_section_aspect)
                        val aspectText = aspectShort(layer.displayAspects)
                        val centreIndex = centerTerrain?.let { AspectRose.indexOf(it.aspect) } ?: -1
                        BarRow(
                            label = aspectLabel,
                            value = {
                                // The rose is the way to change the aspects: the pill only names them, with no pencil and
                                // nothing behind it (« Pente 22 », answer a, 2026-12-13).
                                ValuePill(aspectText, aspectLabel, onClick = null)
                                if (centreIndex >= 0) {
                                    Text(
                                        stringResource(R.string.cond_aspect_center, Navigation.POINTS[centreIndex]),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.tertiary,
                                    )
                                }
                            },
                            onReset = null,
                            onRemove = {
                                added = added - Added.ASPECTS
                                if (layer.displayAspects != 0) onAspects(0)
                            },
                            removeLabel = aspectLabel,
                        ) {
                            Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                AspectRoseView(
                                    aspects = layer.displayAspects,
                                    centre = centreIndex,
                                    stateText = aspectText,
                                    onToggle = { onAspects(AspectRose.toggled(layer.displayAspects, it)) },
                                )
                            }
                        }
                    }
                    layer.displayZone?.let { zone -> ZoneLine(zone, onOpen = onOpenZone, onRemove = { onZone(null) }) }
                    layer.displaySeason?.let { season ->
                        SeasonLine(season, onOpen = { seasonOpen = true }, onRemove = { onSeason(null) })
                    }
                    if (layer.displaySnowLine) SnowLine(layer, snowBulletin, onRemove = { onSnowLine(false) })
                    val offerSnow = snowOffered && !layer.displaySnowLine
                    val offerZone = layer.displayZone == null
                    val offerSeason = layer.displaySeason == null
                    if (!showSlope || !showAspects || offerZone || offerSeason || offerSnow) {
                        AddCondition(
                            slope = !showSlope,
                            aspects = !showAspects,
                            zone = offerZone,
                            season = offerSeason,
                            snow = offerSnow,
                            onAdd = {
                                when (it) {
                                    Added.SNOW -> onSnowLine(true)
                                    Added.ZONE -> onOpenZone()
                                    Added.SEASON -> seasonOpen = true
                                    else -> added = added + it
                                }
                            },
                        )
                    }
                    // ET / OU changes the drawing only when both a zoom range and another condition are set.
                    if (layer.hasZoomRange && layer.hasDisplayConditions) {
                        LogicChoice(
                            selected = layer.rangeLogic,
                            onSelect = { onElevationRange(layer.displayMinElevation, layer.displayMaxElevation, it) },
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp, bottom = 4.dp),
                        )
                        Text(
                            explanation(draft),
                            style = MaterialTheme.typography.bodySmall,
                            color = muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }
    }
    if (seasonOpen) SeasonDialog(layer.displaySeason, onDone = onSeason, onDismiss = { seasonOpen = false })
    when (typing) {
        Typed.ZOOM -> {
            RangeDialog(
                title = stringResource(R.string.cond_zoom_title),
                low = layer.displayMinZoom,
                high = layer.displayMaxZoom,
                min = 0,
                max = ZoomBar.MAX_TYPED,
                suffix = null,
                onDone = { low, high -> onZoomRange(low, high) },
                onDismiss = { typing = null },
            )
        }

        Typed.ELEVATION -> {
            RangeDialog(
                title = stringResource(R.string.cond_elevation_title),
                low = layer.displayMinElevation,
                high = layer.displayMaxElevation,
                min = ElevationBar.MIN_TYPED,
                max = ElevationBar.MAX_TYPED,
                suffix = stringResource(R.string.value_unit_m),
                onDone = { low, high -> onElevationRange(low, high, layer.rangeLogic) },
                onDismiss = { typing = null },
            )
        }

        Typed.SLOPE -> {
            RangeDialog(
                title = stringResource(R.string.cond_slope_title),
                low = layer.displayMinSlope,
                high = layer.displayMaxSlope,
                min = 0,
                max = SlopeBar.MAX,
                suffix = null,
                limitsUnit = stringResource(R.string.cond_slope_unit),
                onDone = { low, high -> onSlopeRange(low, high) },
                onDismiss = { typing = null },
            )
        }

        null -> {
            Unit
        }
    }
}

/** Which value window of the panel is open. */
private enum class Typed { ZOOM, ELEVATION, SLOPE }

/** A condition line added by « Ajouter une condition » (P41.1). */
private enum class Added { SLOPE, ASPECTS, ZONE, SEASON, SNOW }

/**
 * What the bulletin of the massif at the centre of the map says of the snow (P41.1.8.3, aperçu `09-neige-propose`):
 * [massif] (« Mont-Blanc »), the [day] it was issued (« 8 déc. ») and its snow lines, north and south (m, `null` when
 * not given).
 */
class SnowBulletin(
    val massif: String,
    val day: String,
    val north: Int?,
    val south: Int?,
)

/**
 * « Zone » (P41.2.3, spec § 4.4): its name, the pill naming the zone (« Suisse », « Hors de Suisse », « Mont-Blanc »,
 * « Croquis du 8 déc. · zone 1 »), which opens « Zone du calque », and ✕. Laid out as « Neige du bulletin »: a long
 * name of Croquis needs the width of the panel.
 */
@Composable
private fun ZoneLine(
    zone: ZoneCondition,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    val label = stringResource(R.string.cond_section_zone)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = muted)
        Row(verticalAlignment = Alignment.CenterVertically) {
            // A long name takes the width up to ✕, which stays at the end like the ✕ of the other lines.
            Box(Modifier.weight(1f)) { ValuePill(zoneShort(zone), label, onClick = onOpen) }
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cond_remove, label), tint = muted)
            }
        }
    }
}

/** « 1 déc. au 30 avr. »: the season in its pill and in the line of the sheet. */
@Composable
internal fun seasonPill(season: Season): String =
    stringResource(
        R.string.cond_season_pill,
        SeasonText.short(season.from).orEmpty(),
        SeasonText.short(season.to).orEmpty(),
    )

/** « Saison » (preview `14-saison`): its name, the pill « 1 déc. au 30 avr. » that opens « Saison du calque », ✕. */
@Composable
private fun SeasonLine(
    season: Season,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    val label = stringResource(R.string.cond_section_season)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = muted)
        Row(verticalAlignment = Alignment.CenterVertically) {
            ValuePill(seasonPill(season), label, onClick = onOpen)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cond_remove, label), tint = muted)
            }
        }
    }
}

/**
 * « Neige du bulletin » (aperçu `09-neige-propose`): its name, the pill « limite du jour » (no pencil: nothing is typed,
 * as for the aspects, « Pente 22 »), ✕, then what the bulletin at the centre says and what stands in for it without one.
 */
@Composable
private fun SnowLine(
    layer: LayerConfig,
    bulletin: SnowBulletin?,
    onRemove: () -> Unit,
) {
    val label = stringResource(R.string.cond_section_snow)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 8.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = muted)
        Row(verticalAlignment = Alignment.CenterVertically) {
            ValuePill(stringResource(R.string.cond_snow_pill), label, onClick = null)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cond_remove, label),
                    tint = muted,
                )
            }
        }
        Text(
            snowText(layer, bulletin),
            // The size of the aperçu: no letter spacing, 17 sp a line.
            style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 0.sp, lineHeight = 17.sp),
            color = muted,
            modifier = Modifier.padding(end = 12.dp),
        )
    }
}

/** « Mont-Blanc, 8 déc. : dès 1400 m au nord, … Sans bulletin valable : l'altitude ci-dessus, dès 1550 m. » */
@Composable
internal fun snowText(
    layer: LayerConfig,
    bulletin: SnowBulletin?,
): AnnotatedString {
    val fallback =
        layer.displayMinElevation?.let { stringResource(R.string.cond_snow_fallback, it) }
            ?: stringResource(R.string.cond_snow_fallback_all)
    if (bulletin == null) return AnnotatedString(stringResource(R.string.cond_snow_no_bulletin) + " " + fallback)
    val north = bulletin.north
    val south = bulletin.south
    val limits =
        when {
            north != null && south != null -> {
                stringResource(R.string.cond_snow_both, north, south, ((north + south) / 2.0).roundToInt())
            }

            north != null || south != null -> {
                stringResource(R.string.cond_snow_one, north ?: south ?: 0)
            }

            else -> {
                stringResource(R.string.cond_snow_none)
            }
        }
    val head = stringResource(R.string.cond_snow_head, bulletin.massif, bulletin.day)
    return buildAnnotatedString {
        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)) {
            append(head)
        }
        append(" ")
        append(limits)
        append(" ")
        append(fallback)
    }
}

/**
 * « Ajouter une condition » and its menu anchored on it (preview `02-A-ajout`): the conditions not shown yet; Neige du
 * bulletin only while the bulletins are on (P41.1.8.3); Zone opens its sheet (P41.2.3), Saison its dialog (P41.2.4).
 */
@Composable
private fun AddCondition(
    slope: Boolean,
    aspects: Boolean,
    zone: Boolean,
    season: Boolean,
    snow: Boolean,
    onAdd: (Added) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box(Modifier.padding(start = 8.dp, top = 4.dp)) {
        TextButton(onClick = { open = true }) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.cond_add))
        }
        // The menu opens 16 dp from the edge, as in the preview: the button sits 8 dp in, the menu 8 dp further.
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, offset = DpOffset(8.dp, 0.dp)) {
            if (slope) {
                AddItem(
                    title = stringResource(R.string.cond_section_slope),
                    subtitle = stringResource(R.string.cond_add_slope_sub),
                    icon = { Icon(SettingsIcons.Terrain, contentDescription = null) },
                ) {
                    open = false
                    onAdd(Added.SLOPE)
                }
            }
            if (aspects) {
                AddItem(
                    title = stringResource(R.string.cond_section_aspect),
                    subtitle = stringResource(R.string.cond_add_aspect_sub),
                    icon = { Icon(SettingsIcons.Explore, contentDescription = null) },
                ) {
                    open = false
                    onAdd(Added.ASPECTS)
                }
            }
            if (zone) {
                AddItem(
                    title = stringResource(R.string.cond_section_zone),
                    subtitle = stringResource(R.string.cond_add_zone_sub),
                    icon = { Icon(SettingsIcons.Public, contentDescription = null) },
                ) {
                    open = false
                    onAdd(Added.ZONE)
                }
            }
            if (season) {
                AddItem(
                    title = stringResource(R.string.cond_section_season),
                    subtitle = stringResource(R.string.cond_add_season_sub),
                    icon = { Icon(SettingsIcons.Event, contentDescription = null) },
                ) {
                    open = false
                    onAdd(Added.SEASON)
                }
            }
            if (snow) {
                AddItem(
                    title = stringResource(R.string.cond_section_snow),
                    subtitle = stringResource(R.string.cond_add_snow_sub),
                    icon = { Icon(SettingsIcons.AcUnit, contentDescription = null) },
                ) {
                    open = false
                    onAdd(Added.SNOW)
                }
            }
        }
    }
}

@Composable
private fun AddItem(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = {
            Column(Modifier.padding(vertical = 6.dp)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        leadingIcon = icon,
        onClick = onClick,
    )
}

/**
 * Under a bar: its two ends and, between them, the centre in the brown of its mark when it is known. On one line while
 * the three fit, the centre in the middle of the room the ends leave (6 dp at least on each side); else the centre goes
 * to a second line, under the brown mark of the bar ([cursor], 0 to 1 along it; answer « Pente 32 », b). The ends stay
 * whole on their line, pushed outward only if they would touch.
 */
@Composable
private fun EndsRow(
    start: String,
    centre: String?,
    end: String,
    cursor: Float? = null,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val style = MaterialTheme.typography.labelSmall
    Layout(
        content = {
            Text(start, style = style, color = muted, maxLines = 1, softWrap = false)
            Text(end, style = style, color = muted, maxLines = 1, softWrap = false)
            if (centre != null) {
                Text(centre, style = style, color = MaterialTheme.colorScheme.tertiary, maxLines = 1, softWrap = false)
            }
        },
        modifier = Modifier.fillMaxWidth(),
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val first = measurables[0].measure(loose)
        val last = measurables[1].measure(loose)
        val middle = measurables.getOrNull(2)?.measure(loose)
        val width = constraints.maxWidth
        val edge = ENDS_EDGE.roundToPx()
        val gap = ENDS_GAP.roundToPx()
        var firstX = ENDS_START.roundToPx()
        var lastX = width - ENDS_END.roundToPx() - last.width
        if (firstX + first.width + gap > lastX) lastX = minOf(width - edge - last.width, firstX + first.width + gap)
        if (firstX + first.width + gap > lastX) firstX = maxOf(edge, lastX - gap - first.width)
        val line = maxOf(first.height, last.height)
        val oneLine = middle == null || middle.width <= lastX - gap - (firstX + first.width + gap)
        layout(width, if (oneLine) line else line + middle!!.height) {
            first.placeRelative(firstX, 0)
            last.placeRelative(lastX, 0)
            if (middle != null) {
                if (oneLine) {
                    middle.placeRelative((firstX + first.width + lastX - middle.width) / 2, 0)
                } else {
                    val trackStart = TRACK_START.roundToPx()
                    val trackEnd = width - TRACK_END.roundToPx()
                    val mark =
                        cursor?.let { trackStart + ((trackEnd - trackStart) * it.coerceIn(0f, 1f)).roundToInt() }
                            ?: ((trackStart + trackEnd) / 2)
                    val x = (mark - middle.width / 2).coerceIn(edge, maxOf(edge, width - edge - middle.width))
                    middle.placeRelative(x, line)
                }
            }
        }
    }
}

/** « De » and « À », each optional (empty = no limit), within [min]..[max]. */
@Composable
private fun RangeDialog(
    title: String,
    low: Int?,
    high: Int?,
    min: Int,
    max: Int,
    suffix: String?,
    onDone: (Int?, Int?) -> Unit,
    onDismiss: () -> Unit,
    limitsUnit: String? = null,
) {
    ValueDialog(
        title = title,
        fields =
            listOf(
                EntryField(
                    stringResource(R.string.value_from),
                    low,
                    min,
                    max,
                    suffix,
                    optional = true,
                    limitsUnit = limitsUnit,
                ),
                EntryField(
                    stringResource(R.string.value_to),
                    high,
                    min,
                    max,
                    suffix,
                    optional = true,
                    limitsUnit = limitsUnit,
                ),
            ),
        onDone = { values ->
            onDone(values[0], values[1])
            onDismiss()
        },
        onDismiss = onDismiss,
        sideBySide = true,
    )
}

/** Under a bar: the exact bound typed beyond its end, the handle staying there with its arrow. */
@Composable
private fun BeyondLine(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.toolMap.accent,
        modifier = Modifier.padding(start = 16.dp + LABEL_WIDTH + 4.dp + 18.dp, bottom = 2.dp),
    )
}

/**
 * A condition in one line: its name and value on the left, its bar, « Réinitialiser » as an icon at the end, or ✕ for
 * a line that « Ajouter une condition » added ([onRemove], named by [removeLabel]).
 */
@Composable
private fun BarRow(
    label: String,
    value: @Composable () -> Unit,
    onReset: (() -> Unit)?,
    onRemove: (() -> Unit)? = null,
    removeLabel: String = label,
    bar: @Composable () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.width(LABEL_WIDTH)) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            value()
        }
        Box(Modifier.weight(1f).padding(start = 4.dp)) { bar() }
        if (onRemove != null) {
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cond_remove, removeLabel),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else if (onReset != null) {
            IconButton(onClick = onReset) {
                Icon(
                    MapsIcons.RestartAlt,
                    contentDescription = stringResource(R.string.cond_reset),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        } else {
            Spacer(Modifier.size(48.dp))
        }
    }
}

/** « 12 à 17 », « tous »: the zoom range in the label column. */
@Composable
private fun zoomShort(
    min: Int?,
    max: Int?,
): String =
    when {
        min == null && max == null -> stringResource(R.string.cond_short_zoom_all)
        max == null -> stringResource(R.string.cond_short_zoom_from, min ?: 0)
        min == null -> stringResource(R.string.cond_short_zoom_until, max)
        min == max -> stringResource(R.string.cond_short_zoom_single, min)
        else -> stringResource(R.string.cond_short_zoom_between, min, max)
    }

/** « toutes », « dès 1500 m »: the elevation band in the label column. */
@Composable
private fun bandShort(
    min: Int?,
    max: Int?,
): String =
    when {
        min == null && max == null -> stringResource(R.string.cond_short_alt_all)
        max == null -> stringResource(R.string.cond_short_alt_above, min ?: 0)
        min == null -> stringResource(R.string.cond_short_alt_below, max)
        else -> stringResource(R.string.cond_short_alt_between, min, max)
    }

/** The elevation band in its pill: « 1500 à 6200 » without the unit, which the bar ends say (P23, variant A). */
@Composable
private fun bandPill(
    min: Int?,
    max: Int?,
): String =
    if (min != null && max != null) stringResource(R.string.cond_pill_alt_between, min, max) else bandShort(min, max)

@Composable
private fun LogicChoice(
    selected: RangeLogic,
    onSelect: (RangeLogic) -> Unit,
    modifier: Modifier = Modifier,
) {
    val labels = listOf(RangeLogic.AND to R.string.cond_and, RangeLogic.OR to R.string.cond_or)
    SingleChoiceSegmentedButtonRow(modifier.width(LOGIC_WIDTH)) {
        labels.forEachIndexed { index, (logic, label) ->
            SegmentedButton(
                selected = logic == selected,
                onClick = { onSelect(logic) },
                shape = SegmentedButtonDefaults.itemShape(index, labels.size),
                icon = {},
                label = { Text(stringResource(label)) },
            )
        }
    }
}

/** "Visible at zooms 12 to 17" for a layer display range (`null` = unbounded on that side). */
@Composable
fun zoomRangeText(
    min: Int?,
    max: Int?,
): String =
    when {
        min == null && max == null -> stringResource(R.string.layers_display_all)
        max == null -> stringResource(R.string.layers_display_from, min ?: 0)
        min == null -> stringResource(R.string.layers_display_until, max)
        min == max -> stringResource(R.string.layers_display_single, min)
        else -> stringResource(R.string.layers_display_between, min, max)
    }

/** "zooms 8 à 16": the zoom range inside a line (`null` = unbounded on that side). */
@Composable
internal fun zoomLineText(
    min: Int?,
    max: Int?,
): String =
    when {
        min == null && max == null -> stringResource(R.string.cond_line_zoom_all)
        max == null -> stringResource(R.string.cond_line_zoom_from, min ?: 0)
        min == null -> stringResource(R.string.cond_line_zoom_until, max)
        min == max -> stringResource(R.string.cond_line_zoom_single, min)
        else -> stringResource(R.string.cond_line_zoom_between, min, max)
    }

/** "Zooms 8 à 16": the zoom range as the panel says it. */
@Composable
internal fun zoomSummary(
    min: Int?,
    max: Int?,
): String =
    when {
        min == null && max == null -> stringResource(R.string.cond_zoom_all)
        max == null -> stringResource(R.string.cond_zoom_from, min ?: 0)
        min == null -> stringResource(R.string.cond_zoom_until, max)
        min == max -> stringResource(R.string.cond_zoom_single, min)
        else -> stringResource(R.string.cond_zoom_between, min, max)
    }

/** "Au-dessus de 1500 m": the elevation band as the panel says it. */
@Composable
private fun bandSummary(
    min: Int?,
    max: Int?,
): String =
    when {
        min == null && max == null -> stringResource(R.string.cond_alt_all)
        max == null -> stringResource(R.string.cond_alt_above, min ?: 0)
        min == null -> stringResource(R.string.cond_alt_below, max)
        else -> stringResource(R.string.cond_alt_between, min, max)
    }

/** "au-dessus de 1500 m", inside a sentence; the band is set. */
@Composable
private fun bandPhrase(
    min: Int?,
    max: Int?,
): String =
    when {
        max == null -> stringResource(R.string.cond_band_above, min ?: 0)
        min == null -> stringResource(R.string.cond_band_below, max)
        else -> stringResource(R.string.cond_band_between, min, max)
    }

/** « dès 35° », « toutes »: the slope band in its pill (whole degrees, spec § 4.1). */
@Composable
private fun slopeShort(
    min: Int?,
    max: Int?,
): String {
    val low = min?.takeIf { it > 0 }
    return when {
        low == null && max == null -> stringResource(R.string.cond_short_slope_all)
        max == null -> stringResource(R.string.cond_short_slope_from, low ?: 0)
        low == null -> stringResource(R.string.cond_short_slope_until, max)
        else -> stringResource(R.string.cond_short_slope_between, low, max)
    }
}

/** « Pentes dès 35° »: the slope band as the bar says it to TalkBack. */
@Composable
private fun slopeSummary(
    min: Int?,
    max: Int?,
): String {
    val low = min?.takeIf { it > 0 }
    return when {
        low == null && max == null -> stringResource(R.string.cond_slope_all)
        max == null -> stringResource(R.string.cond_slope_from, low ?: 0)
        low == null -> stringResource(R.string.cond_slope_until, max)
        else -> stringResource(R.string.cond_slope_between, low, max)
    }
}

/** « sur les pentes dès 35° », inside a sentence; `null` without a slope band. */
@Composable
private fun slopePhrase(layer: LayerConfig): String? {
    if (!layer.hasSlopeRange) return null
    val low = layer.displayMinSlope?.takeIf { it > 0 }
    val high = layer.displayMaxSlope
    return when {
        high == null -> stringResource(R.string.cond_terrain_slope_from, low ?: 0)
        low == null -> stringResource(R.string.cond_terrain_slope_until, high)
        else -> stringResource(R.string.cond_terrain_slope_between, low, high)
    }
}

/** « pentes dès 35° », in the line of the layer sheet; `null` without a slope band. */
@Composable
private fun slopeLine(layer: LayerConfig): String? {
    if (!layer.hasSlopeRange) return null
    val low = layer.displayMinSlope?.takeIf { it > 0 }
    val high = layer.displayMaxSlope
    return when {
        high == null -> stringResource(R.string.cond_line_slope_from, low ?: 0)
        low == null -> stringResource(R.string.cond_line_slope_until, high)
        else -> stringResource(R.string.cond_line_slope_between, low, high)
    }
}

/** « NW à E » for neighbouring aspects, « N, S » otherwise, « tous » for all 8 (letters of Q14, preview `18`). */
@Composable
internal fun aspectShort(aspects: Int): String =
    when (val text = AspectRose.text(aspects)) {
        AspectRose.Text.All -> {
            stringResource(R.string.cond_short_aspect_all)
        }

        is AspectRose.Text.Run -> {
            stringResource(R.string.cond_aspect_run, Navigation.POINTS[text.from], Navigation.POINTS[text.to])
        }

        is AspectRose.Text.Each -> {
            text.indices.joinToString(", ") { Navigation.POINTS[it] }
        }
    }

/**
 * Where the layer is drawn besides its zoom range, inside a sentence: « au-dessus de 1500 m, sur les pentes dès 35°
 * des versants NW à E »; `null` without any such condition.
 */
@Composable
private fun terrainPhrase(layer: LayerConfig): String? {
    val band =
        if (layer.hasElevationRange) bandPhrase(layer.displayMinElevation, layer.displayMaxElevation) else null
    val slope = slopePhrase(layer)
    val aspects = if (layer.hasAspects) aspectShort(layer.displayAspects) else null
    val ground =
        when {
            slope != null && aspects != null -> stringResource(R.string.cond_terrain_slope_aspect, slope, aspects)
            slope != null -> slope
            aspects != null -> stringResource(R.string.cond_terrain_aspect, aspects)
            else -> null
        }
    val zone =
        layer.displayZone?.let {
            stringResource(
                if (it.inside) R.string.cond_terrain_zone_in else R.string.cond_terrain_zone_out,
                zoneNames(it),
            )
        }
    val season =
        layer.displaySeason?.let {
            stringResource(R.string.cond_terrain_season, SeasonText.long(it.from), SeasonText.long(it.to))
        }
    return listOfNotNull(band, ground, zone, season).reduceOrNull { a, b ->
        stringResource(R.string.cond_join, a, b)
    }
}

/** The sentence under ET / OU saying where the layer is drawn, whole or under its other conditions. */
@Composable
private fun explanation(layer: LayerConfig): String {
    val zoomMin = layer.displayMinZoom
    val zoomMax = layer.displayMaxZoom
    val terrain =
        terrainPhrase(layer) ?: return stringResource(
            R.string.cond_explain_zoom_only,
            zoomRangeText(zoomMin, zoomMax),
        )
    return when {
        layer.rangeLogic == RangeLogic.AND -> {
            stringResource(R.string.cond_explain_and, zoomRangeText(zoomMin, zoomMax), terrain)
        }

        !layer.hasZoomRange -> {
            stringResource(R.string.cond_explain_or_no_zoom)
        }

        else -> {
            val zooms =
                when {
                    zoomMax == null -> stringResource(R.string.cond_at_from, zoomMin ?: 0)
                    zoomMin == null -> stringResource(R.string.cond_at_until, zoomMax)
                    zoomMin == zoomMax -> stringResource(R.string.cond_at_single, zoomMin)
                    else -> stringResource(R.string.cond_at_between, zoomMin, zoomMax)
                }
            stringResource(R.string.cond_explain_or, zooms, terrain)
        }
    }
}

/**
 * The conditions other than the zoom range, in the order of the panel: « Au-dessus de 1500 m · pentes dès 35° · NW à
 * E » (the first one capitalised unless [capitalize] is false); `null` without any.
 */
@Composable
internal fun terrainLineText(
    layer: LayerConfig,
    capitalize: Boolean = true,
): String? {
    val parts =
        listOfNotNull(
            if (layer.hasElevationRange) bandSummary(layer.displayMinElevation, layer.displayMaxElevation) else null,
            // « Neige du bulletin » after the band it stands in for while a bulletin is valid (§ 5.9).
            if (layer.displaySnowLine) stringResource(R.string.maps_layer_line_snow) else null,
            slopeLine(layer),
            if (layer.hasAspects) aspectShort(layer.displayAspects) else null,
            layer.displayZone?.let { zoneShort(it) },
            layer.displaySeason?.let { seasonPill(it) },
        )
    if (parts.isEmpty()) return null
    val line = parts.joinToString(" · ")
    return if (capitalize) line.replaceFirstChar { it.titlecase() } else line
}

/**
 * The conditions part of a layer line in « Cartes affichées »: "Au-dessus de 1500 m · zooms 8 à 16" (ET) or
 * "Au-dessus de 1500 m ou zooms 8 à 16" (OU), with the slope and the aspects after the elevation (P41.1); `null` for a
 * layer without any condition but its zoom range (its line is unchanged).
 */
@Composable
fun conditionsLineText(layer: LayerConfig): String? {
    val terrain = terrainLineText(layer) ?: return null
    if (!layer.hasZoomRange) return terrain
    val zooms = zoomLineText(layer.displayMinZoom, layer.displayMaxZoom)
    return if (layer.rangeLogic == RangeLogic.OR) {
        stringResource(R.string.cond_line_or, terrain, zooms)
    } else {
        "$terrain · $zooms"
    }
}
