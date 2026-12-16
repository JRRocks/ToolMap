package fr.toolmap.lora

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.meshcore.LoRaAirtime
import fr.toolmap.core.meshcore.RadioRhythm
import fr.toolmap.core.p2p.MemberView
import fr.toolmap.share.FoldCard
import fr.toolmap.share.RadioSendMode
import fr.toolmap.share.RadioView
import fr.toolmap.share.ageText
import fr.toolmap.ui.GroupBlock
import fr.toolmap.ui.theme.AlertDialog
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.OutlinedButton
import fr.toolmap.ui.theme.Switch
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/** Material Symbols of the radio missing from `material-icons-core`, from their paths. */
object LoRaIcons {
    /** « settings_input_antenna »: the radio (`img/i1-4.png`, `img/i1-5.png`). */
    val Radio: ImageVector by lazy {
        icon(
            "Radio",
            "M12 5c-3.87 0-7 3.13-7 7h2c0-2.76 2.24-5 5-5s5 2.24 5 5h2c0-3.87-3.13-7-7-7zm1 9.29c.88-.39 1.5-1.26 " +
                "1.5-2.29 0-1.38-1.12-2.5-2.5-2.5S9.5 10.62 9.5 12c0 1.02.62 1.9 1.5 2.29v3.3L7.59 21 9 22.41l3-3 " +
                "3 3L16.41 21 13 17.59v-3.3zM12 1C5.93 1 1 5.93 1 12h2c0-4.97 4.03-9 9-9s9 4.03 9 9h2c0-6.07-4.93-11-11-11z",
        )
    }

    val Bluetooth: ImageVector by lazy {
        icon(
            "Bluetooth",
            "M17.71 7.71L12 2h-1v7.59L6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 11 14.41V22h1l5.71-5.71-4.3-4.29 " +
                "4.3-4.29zM13 5.83l1.88 1.88L13 9.59V5.83zm1.88 10.46L13 18.17v-3.76l1.88 1.88z",
        )
    }

    /** « adjust »: the radios of the group heard. */
    val Heard: ImageVector by lazy {
        icon(
            "Heard",
            "M12 2C6.49 2 2 6.49 2 12s4.49 10 10 10 10-4.49 10-10S17.51 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 " +
                "8-8 8 3.59 8 8-3.59 8-8 8zm3-8c0 1.66-1.34 3-3 3s-3-1.34-3-3 1.34-3 3-3 3 1.34 3 3z",
        )
    }

    /** « send »: « Envoyer par les relais ». */
    val Send: ImageVector by lazy { icon("Send", "M2.01 21L23 12 2.01 3 2 10l15 2-15 2z") }

    private fun icon(
        name: String,
        path: String,
    ): ImageVector =
        ImageVector
            .Builder(name, 24.dp, 24.dp, 24f, 24f)
            .addPath(addPathNodes(path), fill = SolidColor(Color.Black))
            .build()
}

/** The words of the radio's state after its name, « T1000-E · connectée » (`img/i1-1b.png`). */
@Composable
private fun linkWord(link: RadioLink): String =
    stringResource(
        when (link) {
            RadioLink.CONNECTED -> R.string.lora_link_connected
            RadioLink.CONNECTING -> R.string.lora_link_connecting
            RadioLink.NOT_CONNECTED -> R.string.lora_link_not_connected
            RadioLink.IDLE -> R.string.lora_link_idle
            RadioLink.NO_PERMISSION -> R.string.lora_link_permission
            RadioLink.TOO_OLD -> R.string.lora_link_too_old
            RadioLink.NO_SLOT -> R.string.lora_link_no_slot
        },
    )

@Composable
private fun radioName(state: RadioState): String = state.title ?: stringResource(R.string.lora_radio_default)

/**
 * « Radio LoRa (MeshCore) », the second row of the block « Sans réseau » of the sharing settings. Without a radio
 * (`img/i1-1.png`) it opens on what the radio is for, what it needs and « Associer une radio »; with one
 * (`img/i1-1b.png`) it says its name and state, and its › opens the page « Radio LoRa ».
 */
@Composable
fun RadioSettingsRow(
    state: RadioState,
    onAssociate: () -> Unit,
    onOpen: () -> Unit,
) {
    if (state.prefs.associated) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.lora_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.lora_summary, radioName(state), linkWord(state.link)),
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
        return
    }
    FoldCard(
        title = stringResource(R.string.lora_title),
        summary = stringResource(R.string.lora_none),
        titleStyle = MaterialTheme.typography.titleMedium,
        initiallyOpen = true,
    ) {
        Text(stringResource(R.string.lora_intro), style = MaterialTheme.typography.bodyLarge)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
            Point(Icons.Filled.Check, MaterialTheme.toolMap.strongAccent, stringResource(R.string.lora_need_firmware))
            Point(Icons.Filled.Check, MaterialTheme.toolMap.strongAccent, stringResource(R.string.lora_need_preset))
            Point(Icons.Filled.Info, MaterialTheme.colorScheme.onSurfaceVariant, stringResource(R.string.lora_reach))
            Point(Icons.Filled.Info, MaterialTheme.colorScheme.onSurfaceVariant, stringResource(R.string.lora_one_app))
        }
        Button(onClick = onAssociate, modifier = Modifier.padding(top = 8.dp)) {
            Icon(LoRaIcons.Bluetooth, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.lora_associate))
        }
    }
}

@Composable
private fun Point(
    icon: ImageVector,
    tint: Color,
    text: String,
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(top = 2.dp).size(20.dp))
        Spacer(Modifier.width(16.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** The head card of the two pages: a round icon, a title and a line, on the blue of the radio. */
@Composable
private fun HeadCard(
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(56.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), content = content)
        }
    }
}

/**
 * The page « Associer une radio » (`img/i1-2.png`, `img/i1-3.png`): the code first, as Android's window of the code
 * says « Généralement 0000 ou 1234 », which is not the code of a MeshCore radio; then the three steps and the button
 * that opens the list of Android.
 */
@Composable
fun RadioPairContent(
    onSearch: () -> Unit,
    problem: String?,
) {
    HeadCard(Icons.Filled.Lock) {
        Text(
            stringResource(R.string.lora_pair_code_label),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            PAIR_CODE,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 4.sp),
        )
        Text(
            stringResource(R.string.lora_pair_code_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    GroupBlock(
        rows =
            listOf({
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Step(1, stringResource(R.string.lora_pair_step1))
                    Step(2, stringResource(R.string.lora_pair_step2))
                    Step(3, stringResource(R.string.lora_pair_step3))
                }
            }),
    )
    Text(
        stringResource(R.string.lora_pair_note),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 8.dp),
    )
    if (problem != null) {
        Text(
            problem,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
    Button(onClick = onSearch, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Icon(LoRaIcons.Bluetooth, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(stringResource(R.string.lora_pair_search))
    }
}

@Composable
private fun Step(
    n: Int,
    text: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text("$n", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleSmall)
        }
        Spacer(Modifier.width(16.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

/** What the page « Radio LoRa » does. */
class RadioPageActions(
    val setMode: (RadioSendMode) -> Unit,
    val setInterval: (Int) -> Unit,
    val setUplink: (Boolean) -> Unit,
    val forget: () -> Unit,
    val allow: () -> Unit,
)

/**
 * The page « Radio LoRa » (`img/i1-4.png`): the radio and its state; the channel of the group; the radios heard; when
 * the radio sends this device's position (13 A) and how far it goes (21 A), with its time on the air; « Passer au
 * serveur ce que la radio entend »; « Oublier cette radio ».
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun RadioPageContent(
    state: RadioState,
    heard: List<MemberView>,
    nowMs: Long,
    actions: RadioPageActions,
) {
    var forgetting by rememberSaveable { mutableStateOf(false) }
    HeadCard(LoRaIcons.Radio) {
        Text(
            listOfNotNull(state.model, state.btName).distinct().joinToString(" · ").ifEmpty {
                stringResource(R.string.lora_radio_default)
            },
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            stateLine(state),
            style = MaterialTheme.typography.bodySmall,
            color =
                if (state.link == RadioLink.CONNECTED) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.error
                },
        )
        if (state.link == RadioLink.NO_PERMISSION) {
            TextButton(onClick = actions.allow) { Text(stringResource(R.string.lora_allow)) }
        }
    }
    GroupBlock(
        rows =
            listOf(
                {
                    InfoRow(
                        Icons.Filled.Lock,
                        stringResource(R.string.lora_channel_title),
                        stringResource(
                            if (state.link ==
                                RadioLink.CONNECTED
                            ) {
                                R.string.lora_channel_on
                            } else {
                                R.string.lora_channel_off
                            },
                        ),
                    )
                },
                {
                    InfoRow(
                        LoRaIcons.Heard,
                        stringResource(R.string.lora_heard_title),
                        heard
                            .joinToString(" · ") { m ->
                                val age =
                                    m.fix?.let {
                                        ageText(it.timeSec * MS_PER_S, nowMs).replaceFirstChar(Char::lowercaseChar)
                                    }
                                if (age == null) m.name else "${m.name} $age"
                            }.ifEmpty { stringResource(R.string.lora_heard_none) },
                    )
                },
            ),
    )
    Text(
        stringResource(R.string.lora_send_title),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, top = 8.dp),
    )
    GroupBlock(
        rows =
            listOf({
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        val modes = listOf(RadioSendMode.ALWAYS, RadioSendMode.WITHOUT_SERVER)
                        modes.forEachIndexed { i, mode ->
                            SegmentedButton(
                                selected = state.prefs.mode == mode,
                                onClick = { actions.setMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(i, modes.size),
                                icon = {},
                            ) {
                                Text(
                                    stringResource(
                                        if (mode == RadioSendMode.ALWAYS) {
                                            R.string.lora_mode_always
                                        } else {
                                            R.string.lora_mode_without_server
                                        },
                                    ),
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.lora_every), style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.width(16.dp))
                        SingleChoiceSegmentedButtonRow(Modifier.weight(1f)) {
                            val choices = RadioRhythm.INTERVALS_MIN
                            choices.forEachIndexed { i, minutes ->
                                SegmentedButton(
                                    selected = state.prefs.intervalMin == minutes,
                                    onClick = { actions.setInterval(minutes) },
                                    shape = SegmentedButtonDefaults.itemShape(i, choices.size),
                                    icon = {},
                                ) { Text(stringResource(R.string.lora_minutes, minutes)) }
                            }
                        }
                    }
                    val small = MaterialTheme.typography.bodyMedium
                    val muted = MaterialTheme.colorScheme.onSurfaceVariant
                    if (state.prefs.mode == RadioSendMode.WITHOUT_SERVER) {
                        Text(stringResource(R.string.lora_without_server_hint), style = small, color = muted)
                    }
                    Text(stringResource(R.string.lora_rhythm), style = small, color = muted)
                    val bold = stringResource(R.string.lora_no_relays_bold)
                    val rest = stringResource(R.string.lora_no_relays)
                    Text(
                        buildAnnotatedString {
                            withStyle(
                                SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface),
                            ) {
                                append(bold)
                            }
                            append(rest)
                        },
                        style = small,
                        color = muted,
                    )
                    Text(airtimeText(state), style = small, color = muted)
                }
            }),
    )
    GroupBlock(
        rows =
            listOf(
                {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.lora_uplink_title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                stringResource(R.string.lora_uplink_text),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(checked = state.prefs.uplink, onCheckedChange = actions.setUplink)
                    }
                },
                {
                    Text(
                        stringResource(R.string.lora_forget),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { forgetting = true }
                                .padding(16.dp),
                    )
                },
            ),
    )
    if (forgetting) {
        AlertDialog(
            onDismissRequest = { forgetting = false },
            title = { Text(stringResource(R.string.lora_forget_title)) },
            text = { Text(stringResource(R.string.lora_forget_text)) },
            confirmButton = {
                TextButton(onClick = {
                    forgetting = false
                    actions.forget()
                }) { Text(stringResource(R.string.lora_forget)) }
            },
            dismissButton = {
                TextButton(onClick = { forgetting = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun stateLine(state: RadioState): String =
    when (state.link) {
        RadioLink.CONNECTED -> {
            listOfNotNull(
                stringResource(R.string.lora_state_connected),
                state.batteryPercent?.let { stringResource(R.string.lora_battery, it) },
                state.preset,
            ).joinToString(" · ")
        }

        RadioLink.NOT_CONNECTED -> {
            stringResource(R.string.lora_state_not_connected)
        }

        RadioLink.CONNECTING -> {
            stringResource(R.string.lora_state_connecting)
        }

        RadioLink.IDLE -> {
            stringResource(R.string.lora_state_idle)
        }

        RadioLink.NO_PERMISSION -> {
            stringResource(R.string.lora_state_permission)
        }

        RadioLink.TOO_OLD -> {
            stringResource(R.string.lora_state_too_old, state.version ?: "?")
        }

        RadioLink.NO_SLOT -> {
            stringResource(R.string.lora_state_no_slot)
        }
    }

/** « Une position dure 0,6 s à l'antenne : toutes les 2 min, votre radio émet 19 s par heure, 0,5 % de l'heure ». */
@Composable
private fun airtimeText(state: RadioState): String {
    val interval = state.prefs.intervalMin
    val one = LoRaAirtime.seconds(LoRaAirtime.packetBytes(POS_SEALED, flood = false), SF, BANDWIDTH_KHZ, CR)
    val perHour = LoRaAirtime.secondsPerHour(interval, POS_SEALED, SF, BANDWIDTH_KHZ, CR)
    val decimal = DecimalFormat("0.0", DecimalFormatSymbols(Locale.FRANCE))
    return stringResource(
        R.string.lora_airtime,
        decimal.format(one),
        interval,
        perHour.roundToInt(),
        decimal.format(perHour / SECONDS_PER_HOUR * PERCENT),
    )
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    title: String,
    line: String,
) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(24.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * « Radio LoRa reliée » on the page of the sharing (`img/i1-5.png`, `img/i1-5-sombre.png`): what the radio sent last
 * and whom it heard; « Envoyer par les relais » and « Réglages ».
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RadioShareCard(
    view: RadioView,
    name: String?,
    onRelays: () -> Unit,
    onSettings: () -> Unit,
) {
    val radio = name ?: stringResource(R.string.lora_radio_default)
    val line =
        if (!view.ready) {
            stringResource(R.string.lora_card_not_connected, radio)
        } else {
            val first =
                view.sent?.let {
                    val at = Instant.ofEpochMilli(it.atMs).atZone(ZoneId.systemDefault()).format(HOUR)
                    val how =
                        stringResource(if (it.byRelays) R.string.lora_card_by_relays else R.string.lora_card_no_relays)
                    stringResource(R.string.lora_card_sent, radio, at, how)
                } ?: stringResource(R.string.lora_card_none_sent, radio)
            val heard = heardNames(view.heard)
            first +
                when {
                    heard == null -> stringResource(R.string.lora_card_end)
                    view.heard.size == 1 -> stringResource(R.string.lora_card_heard_one, heard)
                    else -> stringResource(R.string.lora_card_heard, heard)
                }
        }
    Card(
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(LoRaIcons.Radio, contentDescription = null, modifier = Modifier.size(28.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(if (view.ready) R.string.lora_card_title else R.string.lora_card_title_off),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(line, style = MaterialTheme.typography.bodyMedium)
                // On a narrow screen « Réglages » goes under, whole.
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(onClick = onRelays, enabled = view.ready, contentPadding = CARD_BUTTON_PADDING) {
                        Icon(LoRaIcons.Send, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.lora_card_relays), maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = onSettings,
                        contentPadding = CARD_BUTTON_PADDING,
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                    ) {
                        Text(stringResource(R.string.lora_card_settings), maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

/** « Paul et Galaxy A54 », « Paul, Léa et Galaxy A54 »; `null` for none. */
@Composable
private fun heardNames(names: List<String>): String? {
    if (names.isEmpty()) return null
    val and = stringResource(R.string.sms_alert_and)
    return if (names.size == 1) names.single() else names.dropLast(1).joinToString(", ") + " $and " + names.last()
}

private val CARD_BUTTON_PADDING = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/** The fixed code of the radios without a screen (T1000-E, `BLE_PIN_CODE`). */
const val PAIR_CODE = "123456"

/** A position sealed for the group (§ 4.3) and the preset « EU/UK (Narrow) »: SF 8, 62.5 kHz, CR 4/5. */
private const val POS_SEALED = 63
private const val SF = 8
private const val BANDWIDTH_KHZ = 62.5
private const val CR = 5
private const val SECONDS_PER_HOUR = 3600.0
private const val PERCENT = 100.0
private const val MS_PER_S = 1000L
private val HOUR: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
