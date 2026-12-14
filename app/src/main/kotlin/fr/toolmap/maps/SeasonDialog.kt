package fr.toolmap.maps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.layers.Season
import fr.toolmap.settings.SettingsIcons
import java.time.Instant
import java.time.LocalDate
import java.time.MonthDay
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * « Saison du calque » (P41.2.4, preview `14-saison`, spec § 7), on the model of « Zoom du calque »: « Du » and « Au »
 * without keyboard (touching one opens Material's calendar, of which only the day and the month are kept), « chaque
 * année · vide = toute l'année », the presets as chips, Annuler / OK. [onDone] gets `null` for both fields empty (all
 * year: the condition goes); OK stays greyed while only one field is set.
 */
@Composable
internal fun SeasonDialog(
    season: Season?,
    onDone: (Season?) -> Unit,
    onDismiss: () -> Unit,
) {
    var from by remember { mutableStateOf(season?.from) }
    var to by remember { mutableStateOf(season?.to) }
    var picking by remember { mutableStateOf<Bound?>(null) }
    val ok = (from == null) == (to == null)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.cond_season_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DayField(stringResource(R.string.cond_season_from), from, Modifier.weight(1f)) {
                        picking = Bound.FROM
                    }
                    DayField(stringResource(R.string.cond_season_to), to, Modifier.weight(1f)) { picking = Bound.TO }
                }
                Text(
                    stringResource(R.string.cond_season_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                // Two rows, as in the preview: Hiver, Été, then Saison des bulletins, Toute l'année. Each chip keeps its
                // 48 dp touch area, so the rows touch: 16 dp between the outlines (8 dp in the preview).
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    PRESETS.chunked(2).forEach { row ->
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (label, preset) ->
                                PresetChip(stringResource(label), from == preset?.from && to == preset?.to) {
                                    from = preset?.from
                                    to = preset?.to
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDone(from?.let { f -> to?.let { t -> Season(f, t) } })
                    onDismiss()
                },
                enabled = ok,
            ) { Text(stringResource(R.string.action_ok)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
    picking?.let { bound ->
        DayPicker(
            initial = if (bound == Bound.FROM) from else to,
            onPick = { day -> if (bound == Bound.FROM) from = day else to = day },
            onDismiss = { picking = null },
        )
    }
}

private enum class Bound { FROM, TO }

/**
 * A preset, sized as in the preview (32 dp high, 12 dp on each side of the label, 8 dp corners, letters not spaced):
 * Material's FilterChip has 16 dp on each side, and in the 320 dp dialog of a phone « Toute l'année » went alone to a
 * third row. The label in the text colour, the outline of the fields around it; selected, the secondary container.
 */
@Composable
private fun PresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) colors.secondaryContainer else Color.Transparent,
        contentColor = if (selected) colors.onSecondaryContainer else colors.onSurface,
        border = if (selected) null else BorderStroke(1.dp, colors.outline),
    ) {
        Box(Modifier.height(32.dp).padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.sp), maxLines = 1)
        }
    }
}

/** The presets, in the order of the preview: Hiver, Été, Saison des bulletins, Toute l'année (both fields empty). */
private val PRESETS =
    listOf(
        R.string.cond_season_winter to Season.WINTER,
        R.string.cond_season_summer to Season.SUMMER,
        R.string.cond_season_bulletins to Season.BULLETINS,
        R.string.cond_season_all to null,
    )

/** One of « Du » / « Au »: an outlined field showing « 1 déc. » with the calendar icon; touching it opens the calendar. */
@Composable
private fun DayField(
    label: String,
    day: Int?,
    modifier: Modifier,
    onPick: () -> Unit,
) {
    // State-based, as in the value dialogs: a value-based field in a dialog is laid out again and again in the tests.
    val text = SeasonText.short(day).orEmpty()
    val state = rememberTextFieldState(text)
    LaunchedEffect(text) { state.setTextAndPlaceCursorAtEnd(text) }
    // A screen reader reads one button, « Du : 1er décembre » (« Du : aucun jour » when empty), not the field.
    val spoken =
        stringResource(
            R.string.cond_season_day_spoken,
            label,
            day?.let(SeasonText::long) ?: stringResource(R.string.cond_season_day_none),
        )
    Box(
        modifier.clearAndSetSemantics {
            contentDescription = spoken
            role = Role.Button
            onClick(label = label) {
                onPick()
                true
            }
        },
    ) {
        OutlinedTextField(
            state = state,
            readOnly = true,
            // A field's own style, as in the preview (16 sp): inside the dialog's text, it would take its 14 sp.
            textStyle = MaterialTheme.typography.bodyLarge,
            label = { Text(label) },
            trailingIcon = { Icon(SettingsIcons.Event, contentDescription = null) },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        // The whole field opens the calendar: no keyboard (spec § 7).
        Box(
            Modifier
                .matchParentSize()
                .clickable(role = Role.Button, onClickLabel = label, onClick = onPick),
        )
    }
}

/** Material's calendar; only the day and the month of the day touched are kept, the year never counts. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayPicker(
    initial: Int?,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initial?.let(SeasonText::millisOf))
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    state.selectedDateMillis?.let { onPick(SeasonText.dayOf(it)) }
                    onDismiss()
                },
                enabled = state.selectedDateMillis != null,
            ) { Text(stringResource(R.string.action_ok)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    ) {
        DatePicker(state = state)
    }
}

/** The days of a season in words, in French like the rest of the app: « 1 déc. », « 1er décembre ». */
object SeasonText {
    private val SHORT = DateTimeFormatter.ofPattern("d MMM", Locale.FRENCH)
    private val LONG = DateTimeFormatter.ofPattern("d MMMM", Locale.FRENCH)
    private val MONTH = DateTimeFormatter.ofPattern("MMMM", Locale.FRENCH)

    /** A leap year, so that 29 February can be shown and picked. */
    private const val LEAP_YEAR = 2028

    private fun monthDay(day: Int): MonthDay = MonthDay.of(day / 100, day % 100)

    /** « 1 déc. », « 30 avr. » (the fields and the pill), `null` for an empty field. */
    fun short(day: Int?): String? = day?.let { monthDay(it).format(SHORT) }

    /** « 1er décembre », « 30 avril » (the sentence of the panel). */
    fun long(day: Int): String {
        val md = monthDay(day)
        return if (md.dayOfMonth == 1) "1er ${md.format(MONTH)}" else md.format(LONG)
    }

    /** The calendar opens on the day of the field, this year (a leap year for 29 February). */
    fun millisOf(day: Int): Long {
        val md = monthDay(day)
        val year = LocalDate.now().year.takeIf { md.isValidYear(it) } ?: LEAP_YEAR
        return md.atYear(year).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    /** The day touched in the calendar (UTC midnight), as `month × 100 + day`. */
    fun dayOf(millis: Long): Int {
        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
        return date.monthValue * 100 + date.dayOfMonth
    }
}
