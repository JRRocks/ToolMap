package fr.toolmap.datalayers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.geo.NavTarget
import fr.toolmap.core.geo.Navigation
import fr.toolmap.core.quiet.QuietGeometry
import fr.toolmap.core.quiet.QuietPeriod
import fr.toolmap.core.quiet.QuietZone
import fr.toolmap.map.PANEL_INSET
import fr.toolmap.tracks.BearingReading
import fr.toolmap.ui.theme.DropdownMenu
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/** What the sheet of a quiet zone shows beside the zone itself (spec § 5.3). */
data class QuietZoneFacts(
    /** The month shown by the layer, 1 to 12 (the current one by default): marked under the bar of the months. */
    val month: Int,
    /** The names of the practices of the service, by id (« Ski de rando », « Raquettes »…). */
    val practiceNames: Map<Int, String> = emptyMap(),
    /** The date of the data under the zone (« Données Biodiv'Sports du … »). */
    val dataDate: LocalDate? = null,
    /** The position of the user, when known. */
    val from: Pair<Double, Double>? = null,
)

/**
 * The sheet of a quiet zone tapped on the map (P41.13.2, spec § 5.3; aperçus 08-fiche-zone and 08-fiche-zone-menu):
 * the sheet of a waypoint, with the distance and the bearing to the nearest point of its edge (or « Vous êtes dans
 * cette zone »), its period and the bar of the twelve months, its practices, its recommendations, who entered it and
 * the date of the data. No « Aller vers ce point »: a zone to be left in peace is not a place to reach. Its ⋮ opens the
 * page of the zone given by Biodiv'Sports.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuietZoneSheet(
    zone: QuietZone,
    facts: QuietZoneFacts,
    onOpenPage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) { QuietZoneSheetContent(zone, facts, onOpenPage) }
}

/** What [QuietZoneSheet] holds, apart from the sheet itself (shown alone by the renders). */
@Composable
internal fun QuietZoneSheetContent(
    zone: QuietZone,
    facts: QuietZoneFacts,
    onOpenPage: (String) -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    val inset = Modifier.padding(horizontal = PANEL_INSET + 4.dp)
    run {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(start = PANEL_INSET + 4.dp, end = 4.dp, top = 2.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(if (zone.isRegulatory) RULE else GREEN),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        DataLayerIcons.Pets,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        // Whole, on as many lines as it needs (choice Couches 33 a).
                        zone.name,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        if (zone.isRegulatory) {
                            stringResource(R.string.quiet_zone_kind_rule)
                        } else {
                            stringResource(R.string.quiet_zone_kind, zone.name.lowercase(Locale.FRENCH))
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val page = zone.infoUrl
                if (page != null) {
                    Box {
                        IconButton(onClick = { menu = true }) {
                            Icon(
                                Icons.Filled.MoreVert,
                                contentDescription = stringResource(R.string.menu),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.quiet_zone_page)) },
                                onClick = {
                                    menu = false
                                    onOpenPage(page)
                                },
                            )
                        }
                    }
                }
            }
            val from = facts.from
            if (from != null) {
                if (zone.shape.contains(from.second, from.first)) {
                    Text(
                        stringResource(R.string.quiet_zone_inside),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = inset.padding(vertical = 10.dp),
                    )
                } else {
                    QuietGeometry.nearestEdge(zone, from.first, from.second)?.let { (lat, lon) ->
                        BearingReading(Navigation.guide(from.first, from.second, NavTarget(lat, lon)))
                    }
                }
            }
            Text(
                periodText(zone.months),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = inset.padding(top = 4.dp),
            )
            MonthBar(
                zone.months,
                facts.month,
                if (zone.isRegulatory) RULE else MONTH_GREEN,
                inset.padding(vertical = 4.dp),
            )
            val practices = zone.practices.mapNotNull { facts.practiceNames[it] }
            if (practices.isNotEmpty()) {
                Text(practices.joinToString(" · "), style = MaterialTheme.typography.bodyLarge, modifier = inset)
            }
            val notes = (zone.rules + zone.description).filter { it.isNotBlank() }
            notes.forEach {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = inset,
                )
            }
            val small = MaterialTheme.typography.bodySmall
            val updated = zone.updated?.let(::parseDay)?.let(::date)
            val structure = zone.structure
            when {
                structure != null && updated != null -> {
                    stringResource(
                        R.string.quiet_zone_entered_by,
                        structure,
                        updated,
                    )
                }

                updated != null -> {
                    stringResource(R.string.quiet_zone_updated, updated)
                }

                else -> {
                    null
                }
            }?.let { Text(it, style = small, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = inset) }
            facts.dataDate?.let {
                Text(
                    stringResource(R.string.quiet_source, date(it)),
                    style = small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = inset,
                )
            }
        }
    }
}

/** « À préserver du 1er décembre au 30 juin », the runs of the period joined (spec § 5.3). */
@Composable
private fun periodText(months: Int): String {
    val runs = QuietPeriod.runs(months)
    if (runs.size == 1 && runs[0].first == 1 &&
        runs[0].last == MONTHS
    ) {
        return stringResource(R.string.quiet_zone_all_year)
    }
    var text: String? = null
    for (run in runs) {
        val first = stringResource(R.string.quiet_zone_first_day, monthName(run.first))
        val last = "${YearMonth.of(NON_LEAP_YEAR, run.last).lengthOfMonth()} ${monthName(run.last)}"
        text =
            if (text == null) {
                stringResource(R.string.quiet_zone_period, first, last)
            } else {
                stringResource(R.string.quiet_zone_period_and, text, first, last)
            }
    }
    return text.orEmpty()
}

/** The twelve months, those of the period in [color], the month shown underlined (aperçu 08-fiche-zone). */
@Composable
private fun MonthBar(
    months: Int,
    shown: Int,
    color: Color,
    modifier: Modifier,
) {
    val described = stringResource(R.string.quiet_zone_current_month, monthName(shown))
    Row(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = described }) {
        for (m in 1..MONTHS) {
            val inPeriod = QuietPeriod.contains(months, m)
            val shape =
                when (m) {
                    1 -> RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)
                    MONTHS -> RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp)
                    else -> RoundedCornerShape(0.dp)
                }
            Column(Modifier.weight(1f).padding(horizontal = 1.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .clip(shape)
                        .background(if (inPeriod) color else MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        Month.of(m).getDisplayName(TextStyle.NARROW, Locale.FRENCH).uppercase(Locale.FRENCH),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (inPeriod) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                Box(
                    Modifier
                        .padding(top = 3.dp)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(if (m == shown) MaterialTheme.colorScheme.onSurface else Color.Transparent),
                )
            }
        }
    }
}

private fun monthName(month: Int): String = Month.of(month).getDisplayName(TextStyle.FULL, Locale.FRENCH)

/** The day of an ISO date or date-time of the service (« 2026-11-04T10:21:33+01:00 »), or `null`. */
private fun parseDay(text: String): LocalDate? =
    text.take(ISO_DAY).takeIf { it.length == ISO_DAY }?.let {
        try {
            LocalDate.parse(it)
        } catch (e: java.time.format.DateTimeParseException) {
            // A date the service writes another way: the line says nothing rather than a wrong date.
            fr.toolmap.core.problem.Problems.expected("donnees.quietude.date", e)
            null
        }
    }

private const val MONTHS = 12
private const val NON_LEAP_YEAR = 2025
private const val ISO_DAY = 10
private val GREEN = Color(0xFF43A047)

/** The months of the bar: the dark green of the edge of the zones, white letters at 5,1 : 1 (choice Couches 29 b). */
private val MONTH_GREEN = Color(0xFF2E7D32)
private val RULE = Color(0xFF8E24AA)
