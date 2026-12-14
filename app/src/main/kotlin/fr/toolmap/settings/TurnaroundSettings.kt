package fr.toolmap.settings

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import fr.toolmap.R
import fr.toolmap.core.sortie.LimitSource
import fr.toolmap.download.DownloadIcons
import fr.toolmap.ui.theme.TextButton

/** The four sources « Rentrer avant » offers, in the order of images 7 and 9 (never the watcher's time). */
val TURN_SOURCES = listOf(LimitSource.LAST_SUN, LimitSource.SUNSET, LimitSource.CIVIL_DUSK, LimitSource.CHOSEN)

/** The icon of « Rentrer avant » follows its source: the setting sun, the moon, a clock (docs/specs/sortie.md § 2.3). */
fun turnSourceIcon(source: LimitSource): ImageVector =
    when (source) {
        LimitSource.LAST_SUN, LimitSource.SUNSET -> SettingsIcons.WbTwilight
        LimitSource.CIVIL_DUSK -> SettingsIcons.Bedtime
        LimitSource.CHOSEN, LimitSource.WATCHER -> DownloadIcons.Schedule
    }

/** « Dernier soleil », « Coucher du soleil », « Fin du crépuscule », « Heure choisie ». */
@Composable
fun turnSourceLabel(source: LimitSource): String =
    stringResource(
        when (source) {
            LimitSource.LAST_SUN -> R.string.turn_source_last_sun
            LimitSource.SUNSET -> R.string.turn_source_sunset
            LimitSource.CIVIL_DUSK -> R.string.turn_source_dusk
            LimitSource.CHOSEN, LimitSource.WATCHER -> R.string.turn_source_chosen
        },
    )

/** « 16:30 » for minutes after midnight. */
fun minuteOfDay(minutes: Int): String = "%02d:%02d".format(minutes / 60, minutes % 60)

/**
 * « Rentrer avant » of Réglages ▸ Alertes (image 9): the four choices, without a time, since there is no arrival point
 * yet; « Heure choisie » asks for the time.
 */
@Composable
internal fun TurnLimitRow(
    source: LimitSource,
    chosenMinute: Int?,
    onChoose: (LimitSource, Int?) -> Unit,
) {
    var asking by remember { mutableStateOf(false) }
    ChoiceRow(
        icon = turnSourceIcon(source),
        title = stringResource(R.string.settings_turnaround_limit),
        options = TURN_SOURCES,
        selected = source,
        label = { turnSourceLabel(it) },
        onSelect = { s -> if (s == LimitSource.CHOSEN) asking = true else onChoose(s, chosenMinute) },
        value = {
            when (it) {
                LimitSource.LAST_SUN -> {
                    stringResource(R.string.settings_turnaround_limit_last_sun)
                }

                LimitSource.SUNSET -> {
                    stringResource(R.string.settings_turnaround_limit_sunset)
                }

                LimitSource.CIVIL_DUSK -> {
                    stringResource(R.string.settings_turnaround_limit_dusk)
                }

                else -> {
                    chosenMinute?.let { m -> stringResource(R.string.settings_turnaround_limit_chosen, minuteOfDay(m)) }
                        ?: stringResource(R.string.turn_source_chosen)
                }
            }
        },
    )
    if (asking) {
        ChosenTimeDialog(chosenMinute, onDismiss = { asking = false }) { m ->
            asking = false
            onChoose(LimitSource.CHOSEN, m)
        }
    }
}

/** The time of « Heure choisie » (last bus, hut closing), with the clock of Material. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChosenTimeDialog(
    minute: Int?,
    onDismiss: () -> Unit,
    onPick: (Int) -> Unit,
) {
    val start = minute ?: DEFAULT_CHOSEN_MINUTE
    val state = rememberTimePickerState(initialHour = start / 60, initialMinute = start % 60, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.turn_source_chosen)) },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(onClick = {
                onPick(state.hour * 60 + state.minute)
            }) { Text(stringResource(android.R.string.ok)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) } },
    )
}

/** 16:30 offered first: the end of an afternoon in winter. */
private const val DEFAULT_CHOSEN_MINUTE = 16 * 60 + 30
