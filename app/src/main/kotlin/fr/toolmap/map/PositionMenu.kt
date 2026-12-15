package fr.toolmap.map

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.track.TrackFormat
import fr.toolmap.core.tutorial.TutorialTarget
import fr.toolmap.core.weather.WeatherReading
import fr.toolmap.navigate.TurnTone
import fr.toolmap.navigate.turnColors
import fr.toolmap.operation.OperationIcons
import fr.toolmap.outing.OutingLine
import fr.toolmap.tutorial.ROW_HOLE_INSET
import fr.toolmap.tutorial.tutorialTarget
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.Switch
import fr.toolmap.ui.theme.toolMap
import fr.toolmap.weather.WeatherIcons
import fr.toolmap.weather.panelTendencyText

/** How the map follows the position: the four choices of « La carte suit » (R4). */
enum class FollowChoice {
    /** The position is shown, the map stays where it is put. */
    FREE,

    /** The map follows the position, north up. */
    FOLLOW,

    /** The map follows the position and turns with the compass, flat. */
    COMPASS,

    /** The compass, and the map tilted into perspective (the explorer mode of AlpineQuest). */
    EXPLORER,
}

/** What the positioning panel shows, read from the screen each time it is composed. */
data class PositionMenuState(
    /** The position is shown. */
    val realTime: Boolean,
    /** How the map follows the position; `null` while the position is off. */
    val follow: FollowChoice?,
    /** A recording is running or paused. */
    val recording: Boolean,
    val recordingPaused: Boolean = false,
    val recordedMeters: Double = 0.0,
    val recordedMillis: Long = 0,
    /** « Vers le départ · 5,20 km · 2 h 23 »: a recording with 2 points and 50 m at least can be walked back (P41.7). */
    val returnLine: String? = null,
    /** « Confier ma sortie » or « Ma sortie · retour prévu 17:00 » (P41.8.2): the last row; `null` out of a group. */
    val outingLine: OutingLine? = null,
    /** The position is shared with a group. */
    val sharing: Boolean = false,
    /** The members of the group, this phone included; 0 out of a group. */
    val groupMembers: Int = 0,
    /** The phone has a barometer: the row is shown only then. */
    val barometerAvailable: Boolean = false,
    /** The barometer gives the altitude (any mode but GPS only). */
    val barometer: Boolean = false,
    /** Horizontal accuracy of the last position, in meters, when known. */
    val accuracyMeters: Double? = null,
    /** Altitude of the last position, when known, and whether the barometer gave it. */
    val altitudeMeters: Double? = null,
    val altitudeFromBarometer: Boolean = false,
    /** The satellites the receiver sees while it waits for a first position, when it says. */
    val satellitesSeen: Int? = null,
    /** The barometer has been calibrated on a known altitude. */
    val barometerCalibrated: Boolean = false,
    /** The last measure of the weather barometer and its tendency (P41.3.5); `null` before the first one. */
    val weather: WeatherReading? = null,
)

/*
 * The positioning panel, opened from the position button of the bar, as the « Positioning » menu of AlpineQuest (P11.9,
 * ADR-037). Since P14.10: a tinted block for the real-time position, which says how good it is; under it, « La carte
 * suit » with its four choices (free, following, compass, explorer), which were only reachable by a long press before
 * (R4: the long press stays, as a shortcut); then the recorder, the barometer on a phone that has one (P16.2, ADR-053)
 * and the sharing, each saying where it stands. The other settings are in « Réglages » only (P11.11, ADR-039). The rows
 * do not close the panel, but « Partage de position », which opens its screen; the « ? » opens the help. Since P29.5
 * (« Sentier »): a help line says what the chosen way to follow does; the recorder takes the turquoise and the red dot
 * of its chip, the time before the distance; « Caler l'altitude… » sits under the barometer.
 */
@Composable
fun PositionMenuPanel(
    state: PositionMenuState,
    onFollow: (FollowChoice) -> Unit,
    onRealTime: (Boolean) -> Unit,
    onRecorder: (Boolean) -> Unit,
    onShare: () -> Unit,
    onHelp: () -> Unit,
    maxHeight: Dp,
    modifier: Modifier = Modifier,
    onBarometer: (Boolean) -> Unit = {},
    onCalibrate: () -> Unit = {},
    onOpenBarometer: () -> Unit = {},
    onReturn: () -> Unit = {},
    onOuting: () -> Unit = {},
) {
    val fmt = LocalFormats.current
    BarPanel(
        maxHeight = maxHeight,
        modifier = modifier,
        header = { PanelHeader(stringResource(R.string.position_title), onHelp = onHelp) },
    ) {
        val quality =
            listOfNotNull(
                state.accuracyMeters?.let { stringResource(R.string.position_accuracy, fmt.distance(it)) },
                state.altitudeMeters?.let { stringResource(R.string.position_altitude, fmt.elevation(it)) },
                if (state.altitudeMeters != null) {
                    val baro = state.altitudeFromBarometer
                    val source = if (baro) R.string.position_source_baro else R.string.position_source_gps
                    stringResource(source)
                } else {
                    null
                },
            ).joinToString(" · ")
        StateCard(
            title = stringResource(R.string.position_real_time),
            subtitle =
                when {
                    !state.realTime -> {
                        stringResource(R.string.position_off)
                    }

                    quality.isEmpty() -> {
                        val seen = state.satellitesSeen?.takeIf { it > 0 }
                        val waiting = stringResource(R.string.position_waiting)
                        if (seen == null) {
                            waiting
                        } else {
                            waiting + " · " + pluralStringResource(R.plurals.position_satellites_seen, seen, seen)
                        }
                    }

                    else -> {
                        quality
                    }
                },
            leading = { StateIcon(MenuIcons.MyLocation, on = state.realTime) },
            trailing = { Switch(checked = state.realTime, onCheckedChange = null, modifier = Modifier.padding(8.dp)) },
            onClick = { onRealTime(!state.realTime) },
        )
        PanelCaption(stringResource(R.string.position_follow))
        FollowChoices(selected = state.follow, onSelect = onFollow)
        Text(
            stringResource(followHelp(state.follow)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 8.dp),
        )
        MenuRow(
            stringResource(R.string.position_recorder),
            icon = MenuIcons.RecordTrack,
            // The turquoise of the recording chip, and its red dot before the figures (P29.5).
            iconTint = if (state.recording) MaterialTheme.toolMap.accent else null,
            subtitle =
                when {
                    !state.recording -> {
                        stringResource(R.string.position_recorder_off)
                    }

                    else -> {
                        stringResource(
                            if (state.recordingPaused) {
                                R.string.position_recorder_paused
                            } else {
                                R.string.position_recorder_on
                            },
                            TrackFormat.duration(state.recordedMillis),
                            fmt.distance(state.recordedMeters),
                        )
                    }
                },
            subtitleDot = if (state.recording && !state.recordingPaused) RECORDING_DOT else null,
            trailing = { PanelSwitch(checked = state.recording) },
        ) {
            onRecorder(!state.recording)
        }
        // « Revenir par le même chemin » (P41.7, choice 5 A, image 11), under the recorder as the calibration under
        // the barometer; it closes the panel and starts the way back.
        state.returnLine?.let { line ->
            MenuRow(
                stringResource(R.string.position_return),
                subtitle = line,
                trailing = { PanelChevron() },
                onClick = onReturn,
            )
        }
        // The same choice as « Altitude » in the settings, which stays the one place that picks the barometer alone
        // (ADR-053): ticked from « GPS seulement » it gives the automatic mode, cleared it gives GPS.
        if (state.barometerAvailable) {
            MenuRow(
                stringResource(R.string.position_barometer),
                icon = MenuIcons.Gauge,
                subtitle =
                    stringResource(
                        if (state.barometer && state.barometerCalibrated) {
                            R.string.position_barometer_calibrated
                        } else {
                            R.string.position_barometer_sub
                        },
                    ),
                trailing = { PanelSwitch(checked = state.barometer) },
            ) {
                onBarometer(!state.barometer)
            }
            // The calibration, found where the barometer is (it was only in the detail of the GPS chip); the sensor
            // runs only with the position on.
            if (state.barometer) {
                MenuRow(
                    stringResource(R.string.position_calibrate),
                    enabled = state.realTime,
                    subtitle =
                        stringResource(
                            if (state.realTime) R.string.position_calibrate_sub else R.string.position_calibrate_off,
                        ),
                    trailing = { PanelChevron() },
                    onClick = onCalibrate,
                )
            }
            // The weather (P41.3.5, spec § 9.1, preview 01): the sea-level pressure and its tendency over 3 hours, in
            // the red of the errors when the drop reaches the alert threshold. It opens the « Baromètre » screen.
            val weather = state.weather
            MenuRow(
                if (weather == null) {
                    stringResource(R.string.position_pressure_title)
                } else {
                    stringResource(R.string.position_pressure, fmt.seaLevel(weather.seaLevelHpa))
                },
                icon = WeatherIcons.Cloud,
                subtitle = panelTendencyText(weather),
                subtitleColor = if (weather?.falling == true) MaterialTheme.colorScheme.error else null,
                trailing = { PanelChevron() },
                onClick = onOpenBarometer,
            )
        }
        // Opens the sharing screen, where a group is created or joined: a chevron, not a switch that would not switch.
        MenuRow(
            stringResource(R.string.share_title),
            icon = Icons.Filled.Share,
            subtitle =
                when {
                    state.groupMembers == 0 -> {
                        stringResource(R.string.position_share_none)
                    }

                    else -> {
                        val members =
                            pluralStringResource(
                                R.plurals.position_share_members,
                                state.groupMembers,
                                state.groupMembers,
                            )
                        if (state.sharing) stringResource(R.string.position_share_on, members) else members
                    }
                },
            trailing = { PanelChevron() },
            modifier = Modifier.tutorialTarget(TutorialTarget.POSITION_SHARE, inset = ROW_HOLE_INSET),
        ) {
            onShare()
        }
        // Under « Partage de position » (choice 7 B, images 17 and 21a); amber after a refusal.
        state.outingLine?.let { line ->
            MenuRow(
                line.title,
                icon = OperationIcons.Shield,
                subtitle = line.subtitle,
                iconTint = if (line.warning) turnColors(TurnTone.SOON).second else null,
                trailing = { PanelChevron() },
                onClick = onOuting,
            )
        }
    }
}

/** What the chosen way to follow does, or that choosing one turns the position on. */
private fun followHelp(choice: FollowChoice?): Int =
    when (choice) {
        null -> R.string.position_follow_help_off
        FollowChoice.FREE -> R.string.position_follow_help_free
        FollowChoice.FOLLOW -> R.string.position_follow_help_follow
        FollowChoice.COMPASS -> R.string.position_follow_help_compass
        FollowChoice.EXPLORER -> R.string.position_follow_help_explorer
    }

/** The red dot of a running recording, as on its chip of the map. */
private val RECORDING_DOT = Color(0xFFE53935)

/** The inner margins of the segments of « La carte suit » on one row (question 7, C: 4 dp instead of 12). */
private val ONE_ROW_PADDING = 4.dp

/**
 * « La carte suit »: four segments, none chosen while the position is off; choosing one turns it on. One row, its
 * segments with inner margins of 4 dp instead of 12, while the four names fit whole on it at the size of the text
 * chosen (they do up to × 1,3); else two rows of two (Libre · Suivi, Boussole · Explorer) with the usual margins
 * (question 7 of the test version, answer a, the recommended C, 2026-12-15: « deux rangées si besoin »).
 */
@Composable
private fun FollowChoices(
    selected: FollowChoice?,
    onSelect: (FollowChoice) -> Unit,
) {
    val labels =
        listOf(
            FollowChoice.FREE to R.string.position_follow_free,
            FollowChoice.FOLLOW to R.string.position_follow_follow,
            FollowChoice.COMPASS to R.string.position_follow_compass,
            FollowChoice.EXPLORER to R.string.position_follow_explorer,
        )
    // Tried again on a new width or text size: the row of four comes back when the names fit on it.
    var twoRows by remember(LocalConfiguration.current.screenWidthDp, LocalDensity.current.fontScale) {
        mutableStateOf(false)
    }
    if (!twoRows) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = PANEL_INSET, vertical = 4.dp)) {
            labels.forEachIndexed { index, (choice, label) ->
                SegmentedButton(
                    selected = choice == selected,
                    onClick = { onSelect(choice) },
                    shape = SegmentedButtonDefaults.itemShape(index, labels.size),
                    // No tick: it would take the room of the name, and the colour already says which one is chosen.
                    icon = {},
                    contentPadding = PaddingValues(horizontal = ONE_ROW_PADDING),
                    label = {
                        Text(
                            stringResource(label),
                            maxLines = 1,
                            softWrap = false,
                            onTextLayout = { if (it.hasVisualOverflow) twoRows = true },
                        )
                    },
                )
            }
        }
    } else {
        val base = SegmentedButtonDefaults.baseShape
        val square = CornerSize(0.dp)
        Column(Modifier.fillMaxWidth().padding(horizontal = PANEL_INSET, vertical = 4.dp)) {
            for (row in 0..1) {
                // The second row overlaps the first by the width of their border, as the segments of a row do.
                SingleChoiceSegmentedButtonRow(
                    Modifier.fillMaxWidth().then(if (row == 1) Modifier.offset(y = (-1).dp) else Modifier),
                ) {
                    for (column in 0..1) {
                        val index = row * 2 + column
                        val (choice, label) = labels[index]
                        // Only the four outer corners of the block are round.
                        val shape =
                            when (index) {
                                0 -> base.copy(topEnd = square, bottomEnd = square, bottomStart = square)
                                1 -> base.copy(topStart = square, bottomStart = square, bottomEnd = square)
                                2 -> base.copy(topStart = square, topEnd = square, bottomEnd = square)
                                else -> base.copy(topStart = square, topEnd = square, bottomStart = square)
                            }
                        SegmentedButton(
                            selected = choice == selected,
                            onClick = { onSelect(choice) },
                            shape = shape,
                            icon = {},
                            label = { Text(stringResource(label), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
            }
        }
    }
}
