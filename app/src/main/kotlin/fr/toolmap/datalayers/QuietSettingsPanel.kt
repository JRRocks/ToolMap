package fr.toolmap.datalayers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.QuietParams
import fr.toolmap.core.quiet.QuietPractice
import fr.toolmap.map.FoldableContent
import fr.toolmap.map.PanelBand
import fr.toolmap.map.PanelFold
import fr.toolmap.ui.theme.DropdownMenu
import fr.toolmap.ui.theme.Switch
import fr.toolmap.ui.theme.toolMap
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

/**
 * « Zones affichées » of a quiet zones layer (P41.13.2, spec § 5.2; aperçu 08-zones-affichees, validated): at the
 * bottom of the map like « Conditions d'affichage »: the month shown (this month by default, choice 5 a), the practices
 * kept (« Toutes » by default), the alert on entering a zone (off by default, choice 12 a), the legend and the source.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuietSettingsPanel(
    params: DataParams,
    practices: List<QuietPractice>,
    dataDate: LocalDate?,
    onParams: (DataParams) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    currentMonth: Int = LocalDate.now().monthValue,
    /** Reduced to its band, which says the month shown, as the legend's title (question 9 of the test version). */
    fold: PanelFold? = null,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp)),
        color = MaterialTheme.toolMap.panel,
        shadowElevation = 8.dp,
    ) {
        Column {
            PanelBand(
                title = stringResource(R.string.quiet_settings_title),
                subtitle = stringResource(R.string.quiet_settings_subtitle),
                fold = fold?.copy(subtitle = quietTitle(params, currentMonth)),
                close = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close))
                    }
                },
            )
            FoldableContent(fold?.folded == true) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        stringResource(R.string.quiet_settings_month),
                        style = MaterialTheme.typography.labelLarge,
                        color = muted,
                    )
                    MonthChoice(QuietParams.month(params), currentMonth) { month ->
                        onParams(params.with(QuietParams.MONTH, month?.toString()))
                    }
                    Text(
                        stringResource(R.string.quiet_settings_practices),
                        style = MaterialTheme.typography.labelLarge,
                        color = muted,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    val kept = QuietParams.practices(params)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PracticeChip(stringResource(R.string.quiet_settings_all), kept.isEmpty()) {
                            onParams(params.with(QuietParams.PRACTICES, null))
                        }
                        practices.forEach { practice ->
                            val id = practice.id.toString()
                            PracticeChip(practice.name, id in kept) {
                                val next = if (id in kept) kept - id else kept + id
                                onParams(
                                    params.with(
                                        QuietParams.PRACTICES,
                                        next.sorted().joinToString(",").ifEmpty {
                                            null
                                        },
                                    ),
                                )
                            }
                        }
                    }
                    // The whole row turns the alert on or off, its words as well as the switch (essai du 2026-12-13).
                    val alert = QuietParams.alert(params)
                    val toggleAlert = { on: Boolean -> onParams(params.with(QuietParams.ALERT, if (on) "1" else null)) }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .toggleable(value = alert, role = Role.Switch, onValueChange = toggleAlert)
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // A gap before the switch, also with a larger text (essai de la version d'essai, 2026-12-14).
                        Column(Modifier.weight(1f).padding(end = 16.dp)) {
                            Text(
                                stringResource(R.string.quiet_settings_alert),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                stringResource(R.string.quiet_settings_alert_sound),
                                style = MaterialTheme.typography.bodyMedium,
                                color = muted,
                            )
                        }
                        // The row takes the touch: the switch only shows the state.
                        Switch(checked = alert, onCheckedChange = null)
                    }
                    val dark = MaterialTheme.toolMap.panel.luminance() < HALF
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        listOf(
                            Swatch.Dots to R.string.quiet_class_active,
                            Swatch.Dashed to R.string.quiet_class_off,
                            Swatch.Rule to R.string.quiet_class_rule,
                        ).forEach { (swatch, word) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                LegendSwatch(swatch, dark)
                                Text(stringResource(word), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    dataDate?.let {
                        Text(
                            stringResource(R.string.quiet_settings_source, date(it)),
                            style = MaterialTheme.typography.bodySmall,
                            color = muted,
                            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

/** The month shown: « Décembre (ce mois-ci) » and its menu of the twelve months. */
@Composable
private fun MonthChoice(
    month: Int?,
    current: Int,
    onMonth: (Int?) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { open = true }) {
            Icon(Icons.Filled.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(monthLabel(month ?: current, current), modifier = Modifier.padding(horizontal = 8.dp))
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            for (m in 1..MONTHS) {
                DropdownMenuItem(
                    text = { Text(monthLabel(m, current)) },
                    onClick = {
                        open = false
                        // The current month is the default: it follows the calendar, not a month kept.
                        onMonth(m.takeIf { it != current })
                    },
                )
            }
        }
    }
}

@Composable
private fun monthLabel(
    month: Int,
    current: Int,
): String {
    val name =
        Month.of(month).getDisplayName(TextStyle.FULL, Locale.FRENCH).replaceFirstChar {
            it.titlecase(Locale.FRENCH)
        }
    return if (month == current) stringResource(R.string.quiet_settings_this_month, name) else name
}

@Composable
private fun PracticeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon =
            if (selected) {
                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
            } else {
                null
            },
    )
}

/** « Toutes les pratiques · décembre · alerte éteinte »: the line « Zones affichées » of the sheet of the layer. */
@Composable
fun quietSummary(
    params: DataParams,
    practices: List<QuietPractice>,
    currentMonth: Int = LocalDate.now().monthValue,
): String {
    val kept = QuietParams.practices(params)
    val names = practices.filter { it.id.toString() in kept }.map { it.name }
    val practicesText =
        if (kept.isEmpty() ||
            names.isEmpty()
        ) {
            stringResource(R.string.quiet_settings_all_practices)
        } else {
            names.joinToString(", ")
        }
    val month = Month.of(QuietParams.month(params) ?: currentMonth).getDisplayName(TextStyle.FULL, Locale.FRENCH)
    val alert =
        stringResource(
            if (QuietParams.alert(params)) R.string.quiet_settings_alert_on else R.string.quiet_settings_alert_off,
        )
    return listOf(practicesText, month, alert).joinToString(" · ")
}

private const val MONTHS = 12
private const val HALF = 0.5f
