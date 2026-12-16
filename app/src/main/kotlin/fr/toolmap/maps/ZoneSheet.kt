package fr.toolmap.maps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.avalanche.MassifMap
import fr.toolmap.core.avalanche.MassifNames
import fr.toolmap.core.avalanche.RiskSummary
import fr.toolmap.core.sketch.SketchFill
import fr.toolmap.core.sketch.SketchPalette
import fr.toolmap.core.state.CameraState
import fr.toolmap.core.zone.CountryNames
import fr.toolmap.core.zone.ZoneCondition
import fr.toolmap.core.zone.ZoneForm
import fr.toolmap.core.zone.ZoneKind
import fr.toolmap.map.FoldableContent
import fr.toolmap.map.PanelBand
import fr.toolmap.map.PanelFold
import fr.toolmap.sketch.SketchPatterns
import fr.toolmap.sketch.fillNote
import fr.toolmap.ui.theme.toolMap

/** The sheet's height at most: the map stays in view above it (preview `12-zone-pays`). */
private val SHEET_MAX_HEIGHT = 440.dp
private val SEGMENT_WIDTH = 184.dp
private const val INDICATOR_SHARE = 0.56f

/**
 * « Zone du calque » (P41.2.3, spec § 6.1, previews `12-zone-pays`, `12-zone-massif` and `13-zone-forme`): it takes the
 * place of the conditions panel (← comes back to it, ✕ closes both) and applies at once, as the panel does. Dedans |
 * Dehors at the top; the tabs Pays (several countries, the [countries] in their order, nearest the centre of the map
 * first), Massif (the massifs of the bulletins) and Croquis (one zone of Croquis, its contour copied into the
 * condition). Unticking the last country or massif takes the condition away.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayerZoneSheet(
    zone: ZoneCondition?,
    name: String,
    countries: List<String>,
    countryNames: CountryNames,
    sketchZones: List<SketchZone>,
    onZone: (ZoneCondition?) -> Unit,
    onBack: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    /** Reduced to its band, which says the layer and its zone as the pill « Zone » (question 9 of the test version). */
    fold: PanelFold? = null,
) {
    BackHandler(onBack = onBack)
    // Dedans | Dehors before anything is ticked: kept for the first choice.
    var insideChoice by rememberSaveable { mutableStateOf(zone?.inside ?: true) }
    val inside = zone?.inside ?: insideChoice
    var tab by rememberSaveable { mutableStateOf(zone?.kind ?: ZoneKind.COUNTRY) }
    val tabs = listOf(ZoneKind.COUNTRY, ZoneKind.MASSIF, ZoneKind.FORM)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    fun toggled(
        kind: ZoneKind,
        id: String,
    ): ZoneCondition? {
        val ids = zone?.takeIf { it.kind == kind }?.ids.orEmpty()
        val next = if (id in ids) ids - id else ids + id
        return if (next.isEmpty()) null else ZoneCondition(kind, next, inside)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp)),
        color = MaterialTheme.toolMap.panel,
        shadowElevation = 8.dp,
    ) {
        Column(Modifier.heightIn(max = SHEET_MAX_HEIGHT)) {
            PanelBand(
                title = stringResource(R.string.zone_title),
                subtitle = name,
                leading = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.toolMap.onShell,
                        )
                    }
                },
                fold = fold?.copy(subtitle = zone?.let { "$name · ${zoneShort(it)}" } ?: name, subtitleLines = 2),
                close = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close))
                    }
                },
            )
            FoldableContent(fold?.folded == true) {
                Row(
                    Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val choices = listOf(true to R.string.zone_inside, false to R.string.zone_outside)
                    SingleChoiceSegmentedButtonRow(Modifier.width(SEGMENT_WIDTH)) {
                        choices.forEachIndexed { index, (value, label) ->
                            SegmentedButton(
                                selected = inside == value,
                                onClick = {
                                    insideChoice = value
                                    if (zone != null && zone.inside != value) onZone(zone.copy(inside = value))
                                },
                                shape = SegmentedButtonDefaults.itemShape(index, choices.size),
                                icon = {},
                                label = { Text(stringResource(label)) },
                            )
                        }
                    }
                    Text(stringResource(R.string.zone_applied), style = noteStyle(), color = muted)
                }
                ZoneTabs(tabs, tab, onSelect = { tab = it })
                when (tab) {
                    ZoneKind.COUNTRY -> {
                        val ticked = zone?.takeIf { it.kind == ZoneKind.COUNTRY }?.ids.orEmpty()
                        // The countries ticked when the list arrives come first (answer a, rapport § 56); a country ticked
                        // or unticked meanwhile stays where it is, under the finger.
                        val ordered = remember(countries) { tickedFirst(countries, ticked) }
                        CheckList(
                            hint = stringResource(R.string.zone_search_country),
                            entries = ordered,
                            label = countryNames::of,
                            matches = countryNames::matches,
                            ticked = ticked::contains,
                            onToggle = { onZone(toggled(ZoneKind.COUNTRY, it)) },
                            groups = emptyMap(),
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Credit(stringResource(R.string.zone_countries_credit))
                    }

                    ZoneKind.MASSIF -> {
                        val ticked = zone?.takeIf { it.kind == ZoneKind.MASSIF }?.ids.orEmpty()
                        val massifs = remember { MassifMap.FRANCE.massifs.sortedBy { it.number } }
                        val names =
                            remember(massifs) {
                                massifs.associate {
                                    it.region to
                                        (MassifNames.of(it.number) ?: it.region)
                                }
                            }
                        CheckList(
                            hint = stringResource(R.string.zone_search_massif),
                            entries = massifs.map { it.region },
                            label = { names[it] ?: it },
                            matches = { region, query ->
                                CountryNames.plain(names[region] ?: region).contains(CountryNames.plain(query.trim()))
                            },
                            ticked = ticked::contains,
                            onToggle = { onZone(toggled(ZoneKind.MASSIF, it)) },
                            groups = mapOf(0 to stringResource(R.string.zone_group_france)),
                            footer = stringResource(R.string.zone_group_swiss),
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Credit(stringResource(R.string.zone_massifs_credit))
                    }

                    ZoneKind.FORM -> {
                        FormList(
                            zones = sketchZones,
                            chosen = zone?.takeIf { it.kind == ZoneKind.FORM }?.form,
                            onChoose = { chosen, title ->
                                onZone(ZoneCondition(ZoneKind.FORM, listOf(chosen.id), inside, chosen.form, title))
                            },
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ZoneTabs(
    tabs: List<ZoneKind>,
    selected: ZoneKind,
    onSelect: (ZoneKind) -> Unit,
) {
    val index = tabs.indexOf(selected)
    val on = MaterialTheme.colorScheme.primary
    PrimaryTabRow(
        selectedTabIndex = index,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
        containerColor = MaterialTheme.toolMap.panel,
        contentColor = on,
        indicator = {
            Box(Modifier.tabIndicatorOffset(index, matchContentSize = false), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .fillMaxWidth(INDICATOR_SHARE)
                        .height(3.dp)
                        .background(on, RoundedCornerShape(2.dp)),
                )
            }
        },
        divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) },
    ) {
        tabs.forEach { kind ->
            val label =
                when (kind) {
                    ZoneKind.COUNTRY -> R.string.zone_tab_countries
                    ZoneKind.MASSIF -> R.string.zone_tab_massifs
                    ZoneKind.FORM -> R.string.zone_tab_forms
                }
            Tab(
                selected = kind == selected,
                onClick = { onSelect(kind) },
                modifier = Modifier.height(42.dp),
                selectedContentColor = on,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                text = {
                    Text(
                        stringResource(label),
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.5.sp),
                        fontWeight = FontWeight.Medium,
                    )
                },
            )
        }
    }
}

/**
 * A search field over a list of check boxes; [groups] puts a heading before the entry at that index of the list (none
 * while searching), [footer] a greyed heading after it (a group still to come).
 */
@Composable
private fun CheckList(
    hint: String,
    entries: List<String>,
    label: (String) -> String,
    matches: (String, String) -> Boolean,
    ticked: (String) -> Boolean,
    onToggle: (String) -> Unit,
    groups: Map<Int, String>,
    modifier: Modifier = Modifier,
    footer: String? = null,
) {
    var query by rememberSaveable(hint) { mutableStateOf("") }
    val shown = remember(entries, query) { entries.filter { matches(it, query) } }
    SearchRow(hint, query, onQuery = { query = it })
    LazyColumn(modifier) {
        shown.forEachIndexed { index, entry ->
            groups[index]?.takeIf { query.isBlank() }?.let { heading -> item(key = "g$index") { Heading(heading) } }
            item(key = entry) {
                val on = ticked(entry)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .toggleable(value = on, role = Role.Checkbox, onValueChange = { onToggle(entry) })
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Checkbox(
                        checked = on,
                        onCheckedChange = null,
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                    )
                    Text(label(entry), style = rowStyle())
                }
            }
        }
        if (footer != null && query.isBlank()) item(key = "footer") { Heading(footer, enabled = false) }
    }
}

@Composable
private fun SearchRow(
    hint: String,
    query: String,
    onQuery: (String) -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(Icons.Filled.Search, contentDescription = null, tint = muted, modifier = Modifier.size(20.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) Text(hint, style = rowStyle().copy(fontSize = 15.sp), color = muted)
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = rowStyle().copy(fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Heading(
    text: String,
    enabled: Boolean = true,
) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Medium,
        color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 2.dp),
    )
}

/** The zones of Croquis, one to choose; each under its name, its pattern and colour and its number of points. */
@Composable
private fun FormList(
    zones: List<SketchZone>,
    chosen: ZoneForm?,
    onChoose: (SketchZone, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    LazyColumn(modifier.padding(top = 4.dp)) {
        items(zones, key = { it.id }) { zone ->
            val title = stringResource(R.string.zone_form_title, zone.sketch, zone.number)
            val on = zone.form == chosen
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(selected = on, role = Role.RadioButton, onClick = { onChoose(zone, title) })
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RadioButton(
                    selected = on,
                    onClick = null,
                    colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary),
                )
                Column {
                    Text(title, style = rowStyle())
                    val fill =
                        fillNote(zone.fill, SketchPalette.COLORS.indexOf(zone.color).coerceAtLeast(0), zone.color)
                    val points = pluralStringResource(R.plurals.sketch_shape_points, zone.points, zone.points)
                    Text(
                        fill + AnnotatedString(" · $points"),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 17.sp),
                        color = muted,
                    )
                }
            }
        }
        item(key = "note") {
            Text(
                stringResource(R.string.zone_forms_note),
                style = noteStyle(),
                color = muted,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun Credit(text: String) {
    Text(
        text,
        style = noteStyle(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
    )
}

/**
 * The contour of the Croquis zone of the condition, drawn over the map while the sheet is open (spec § 6.1): with the
 * pattern and colour of [style] (the zone in Croquis), in the accent colour once the zone is gone from Croquis.
 * [camera] is read so that a move of the map draws it again.
 */
@Composable
fun ZoneFormOverlay(
    form: ZoneForm,
    style: SketchZone?,
    camera: CameraState,
    project: (lat: Double, lon: Double) -> Offset?,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val accent = MaterialTheme.toolMap.accent
    val color = style?.let { Color(it.color) } ?: accent
    val fill = style?.fill ?: SketchFill.NONE
    val tile =
        remember(fill, style?.color, density) {
            SketchPatterns.bitmap(fill, style?.color ?: 0, density)?.asImageBitmap()
        }
    // The camera is a key only: when it changes the map moved, and the contour is projected again.
    val rings =
        remember(form, camera) {
            form.rings.map { ring ->
                (0 until ring.size / 2).mapNotNull { i ->
                    project(
                        ring[2 * i + 1] / MICRO,
                        ring[2 * i] / MICRO,
                    )
                }
            }
        }
    if (rings.any { it.size < MIN_POINTS }) return
    Canvas(modifier.fillMaxSize()) {
        val path = Path().apply { fillType = PathFillType.EvenOdd }
        for (ring in rings) {
            path.moveTo(ring[0].x, ring[0].y)
            for (point in ring.drop(1)) path.lineTo(point.x, point.y)
            path.close()
        }
        when {
            fill == SketchFill.TINT -> drawPath(path, color.copy(alpha = fill.opacity.toFloat()))
            tile != null -> drawPath(path, ShaderBrush(ImageShader(tile, TileMode.Repeated, TileMode.Repeated)))
        }
        drawPath(path, color, style = Stroke(width = OUTLINE_DP * density))
    }
}

private const val MICRO = 1_000_000.0
private const val OUTLINE_DP = 3f
private const val MIN_POINTS = 3

/** [entries] with the [ticked] ones first, in the order of their ticking, then the others in their order. */
internal fun tickedFirst(
    entries: List<String>,
    ticked: List<String>,
): List<String> = (ticked + entries).distinct()

/** What a zone names, without Dedans / Dehors: « Suisse, Italie », « Mont-Blanc », « Croquis du 8 déc. · zone 1 ». */
@Composable
internal fun zoneNames(zone: ZoneCondition): String {
    val countries = remember { CountryNames() }
    return when (zone.kind) {
        ZoneKind.COUNTRY -> zone.ids.joinToString(", ") { countries.of(it) }
        ZoneKind.MASSIF -> zone.ids.joinToString(", ") { MassifNames.ofRegion(it) ?: it }
        ZoneKind.FORM -> zone.name ?: stringResource(R.string.zone_tab_forms)
    }
}

/**
 * The pill of the line Zone (spec § 4.4): the zone's names, or « Hors de Suisse », « Hors d'Italie », « Hors du
 * Mont-Blanc » for Dehors.
 */
@Composable
internal fun zoneShort(zone: ZoneCondition): String {
    val names = zoneNames(zone)
    return when {
        zone.inside -> {
            names
        }

        zone.kind == ZoneKind.MASSIF && zone.ids.size == 1 -> {
            stringResource(
                R.string.cond_zone_out_massif,
                RiskSummary.ofMassif(names),
            )
        }

        names.firstOrNull()?.lowercaseChar() in VOWELS -> {
            stringResource(R.string.cond_zone_out_vowel, names)
        }

        else -> {
            stringResource(R.string.cond_zone_out, names)
        }
    }
}

private val VOWELS = "aeiouyéèêàâîôûœ".toSet()

@Composable
private fun rowStyle() = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, letterSpacing = 0.sp)

@Composable
private fun noteStyle() = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 19.sp)
