package fr.toolmap.outing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.p2p.MemberView
import fr.toolmap.core.p2p.PeerState
import fr.toolmap.core.record.TrackActivity
import fr.toolmap.core.sortie.OutingPlan
import fr.toolmap.core.sortie.WalkerView
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.navigate.TurnTone
import fr.toolmap.navigate.turnColors
import fr.toolmap.operation.OperationIcons
import fr.toolmap.record.labelRes
import fr.toolmap.settings.ChosenTimeDialog
import fr.toolmap.settings.SettingRow
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.share.MemberBadge
import fr.toolmap.share.ageText
import fr.toolmap.share.peerStateLabel
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.OutlinedButton
import fr.toolmap.ui.theme.Switch
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.cos

private val HHMM: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/** « 17:00 » in the phone's time zone. */
internal fun clock(
    ms: Long,
    zone: ZoneId = ZoneId.systemDefault(),
): String = HHMM.format(Instant.ofEpochMilli(ms).atZone(zone))

/** The row of the Position menu: « Confier ma sortie », then « Ma sortie · retour prévu 17:00 » (images 17, 21a). */
data class OutingLine(
    val title: String,
    val subtitle: String,
    /** After a refusal: the row in amber. */
    val warning: Boolean = false,
)

/** What the row of the Position menu says; `null` when there is no group to entrust an outing to. */
@Composable
fun outingLine(
    mine: MyOuting?,
    canEntrust: Boolean,
): OutingLine? {
    if (mine == null) {
        if (!canEntrust) return null
        return OutingLine(stringResource(R.string.outing_entrust), stringResource(R.string.outing_entrust_sub))
    }
    val title = stringResource(R.string.outing_mine, clock(mine.outing.returnSec * MS_PER_S))
    return OutingLine(title, status(mine, inSheet = false), warning = mine.view == WalkerView.Declined)
}

/** The state of the outing in the row (« Confiée à … · alarme à 17:30 ») or in the sheet (« …, reçue à 09:08 »). */
@Composable
private fun status(
    mine: MyOuting,
    inSheet: Boolean,
): String =
    when (val v = mine.view) {
        WalkerView.Waiting -> {
            stringResource(R.string.outing_waiting)
        }

        WalkerView.NoAnswer -> {
            stringResource(R.string.outing_no_answer)
        }

        is WalkerView.Confirmed -> {
            when {
                inSheet && v.receivedSec > 0 -> {
                    stringResource(R.string.outing_received, mine.watcherName, clock(v.receivedSec * MS_PER_S))
                }

                v.approximate -> {
                    stringResource(R.string.outing_confirmed_approx, mine.watcherName, clock(v.alarmSec * MS_PER_S))
                }

                else -> {
                    stringResource(R.string.outing_confirmed, mine.watcherName, clock(v.alarmSec * MS_PER_S))
                }
            }
        }

        is WalkerView.ChangePending -> {
            stringResource(R.string.outing_change_pending, clock(v.oldAlarmSec * MS_PER_S))
        }

        WalkerView.Declined -> {
            stringResource(R.string.outing_declined, mine.watcherName)
        }

        WalkerView.Closed -> {
            ""
        }
    }

/** The sheet « Confier ma sortie » over the map (images 19 and 20). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntrustSheet(
    initial: EntrustDraft,
    watchers: List<MemberView>,
    nowMs: Long,
    serverUp: Boolean,
    withReturn: (EntrustDraft, Long) -> EntrustDraft,
    onSend: (EntrustDraft) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf(initial) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        EntrustSheetContent(
            draft = draft,
            watchers = watchers,
            nowMs = nowMs,
            serverUp = serverUp,
            onChange = { draft = it },
            onReturn = { draft = withReturn(draft, it) },
            onSend = { onSend(draft) },
            scroll = rememberScrollState(),
            modifier = Modifier.navigationBarsPadding(),
        )
    }
}

/** The body of [EntrustSheet], also drawn by the render tests; the button stays at the bottom while it scrolls. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EntrustSheetContent(
    draft: EntrustDraft,
    watchers: List<MemberView>,
    nowMs: Long,
    serverUp: Boolean,
    onChange: (EntrustDraft) -> Unit,
    onReturn: (Long) -> Unit,
    onSend: () -> Unit,
    scroll: ScrollState,
    modifier: Modifier = Modifier,
) {
    val watcher = watchers.firstOrNull { it.id == draft.watcher } ?: watchers.firstOrNull()
    val name = watcher?.name.orEmpty()
    var pickTime by remember { mutableStateOf(false) }
    Column(modifier.padding(bottom = 16.dp)) {
        Column(Modifier.weight(1f, fill = false).verticalScroll(scroll)) {
            Text(
                stringResource(R.string.outing_entrust),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Text(
                stringResource(R.string.outing_sheet_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 8.dp),
            )
            SheetCaption(stringResource(R.string.outing_watcher))
            if (watcher != null) {
                WatcherRow(watcher, watchers, nowMs, serverUp) { onChange(draft.copy(watcher = it)) }
                if (PeerState.of(watcher, nowMs, serverUp) != PeerState.ONLINE &&
                    nowMs - watcher.lastHeardMs > OutingPlan.OFFLINE_WARN_MS
                ) {
                    Warning(stringResource(R.string.outing_watcher_offline))
                }
            }
            SheetCaption(stringResource(R.string.outing_return))
            val night = draft.nightMs
            val late = night != null && draft.returnMs > night
            val returnDay = Instant.ofEpochMilli(draft.returnMs).atZone(ZoneId.systemDefault()).toLocalDate()
            val today = Instant.ofEpochMilli(nowMs).atZone(ZoneId.systemDefault()).toLocalDate()
            val dayText =
                if (returnDay == today) {
                    stringResource(R.string.outing_today_at, clock(draft.returnMs))
                } else {
                    stringResource(R.string.outing_tomorrow_at, clock(draft.returnMs))
                }
            val subtitle =
                listOfNotNull(
                    draft.proposedFrom?.let { stringResource(R.string.outing_from_goto, it) },
                    night?.let { nightLine(late, it) },
                ).joinToString(" · ").takeIf { it.isNotEmpty() }
            val amber = turnColors(TurnTone.SOON).second
            SettingRow(
                SettingsIcons.Bedtime,
                dayText,
                subtitle = subtitle,
                iconTint = if (late) amber else MaterialTheme.colorScheme.onSurfaceVariant,
                trailing = {
                    TextButton(onClick = {
                        pickTime = true
                    }, shape = ButtonDefaults.textShape) { Text(stringResource(R.string.outing_change)) }
                },
            )
            if (late) Warning(stringResource(R.string.outing_night_note))
            SheetCaption(stringResource(R.string.outing_margin))
            FlowRow(
                Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (m in OutingPlan.MARGINS) {
                    FilterChip(
                        selected = draft.marginMinutes == m,
                        onClick = { onChange(draft.copy(marginMinutes = m)) },
                        label = {
                            Text(
                                if (m < 60) {
                                    stringResource(R.string.outing_margin_min, m)
                                } else {
                                    stringResource(R.string.outing_margin_h, m / 60)
                                },
                            )
                        },
                    )
                }
            }
            Text(
                stringResource(R.string.outing_alarm_at, clock(draft.alarmMs)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 24.dp, top = 2.dp),
            )
            SheetCaption(stringResource(R.string.outing_way))
            if (draft.wayTitle != null) {
                Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    WayPicture(draft.wayPoints)
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(
                            stringResource(R.string.outing_goto_title, draft.wayTitle),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        draft.wayLeg?.let { leg ->
                            val fmt = LocalFormats.current
                            Text(
                                stringResource(
                                    R.string.outing_way_figures,
                                    fmt.distance(leg.meters),
                                    fmt.elevation(leg.ascent),
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            Field(
                value = draft.wayText,
                hint = stringResource(R.string.outing_way_text),
                onValue = { onChange(draft.copy(wayText = it.take(WAY_TEXT_CHARS))) },
                modifier =
                    Modifier
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
            )
            SheetCaption(stringResource(R.string.outing_rescue))
            Labeled(stringResource(R.string.outing_persons)) {
                Field(
                    value = if (draft.persons > 0) draft.persons.toString() else "",
                    hint = "",
                    keyboard = KeyboardType.Number,
                    onValue = { text ->
                        val n = text.filter(Char::isDigit).take(2).toIntOrNull() ?: 0
                        onChange(draft.copy(persons = n.coerceAtMost(MAX_PERSONS)))
                    },
                )
            }
            Labeled(stringResource(R.string.outing_activity)) {
                ActivityChoice(draft.activity) { onChange(draft.copy(activity = it)) }
            }
            Labeled(stringResource(R.string.outing_phone)) {
                Field(
                    value = draft.rescue.phone,
                    hint = stringResource(R.string.outing_phone_hint),
                    keyboard = KeyboardType.Phone,
                    onValue = { onChange(draft.copy(rescue = draft.rescue.copy(phone = it.take(PHONE_CHARS)))) },
                )
            }
            Labeled(stringResource(R.string.outing_vehicle)) {
                Field(
                    value = draft.rescue.vehicle,
                    hint = "",
                    onValue = { v -> onChange(draft.copy(rescue = draft.rescue.copy(vehicle = v.take(FIELD_CHARS)))) },
                )
            }
            Labeled(stringResource(R.string.outing_equipment)) {
                Field(
                    value = draft.rescue.equipment,
                    hint = "",
                    onValue = { onChange(draft.copy(rescue = draft.rescue.copy(equipment = it.take(FIELD_CHARS)))) },
                )
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            SwitchLine(
                stringResource(R.string.outing_send_position),
                stringResource(R.string.outing_send_position_sub),
                draft.sendPosition,
            ) { onChange(draft.copy(sendPosition = it)) }
            SwitchLine(
                stringResource(R.string.outing_warn_group, name),
                stringResource(R.string.outing_warn_group_sub),
                draft.warnGroup,
            ) { onChange(draft.copy(warnGroup = it)) }
            // Who can read the outing (spec § 4.8, choice 11 A), said before sending (user's answer of 2026-12-14).
            Text(
                stringResource(R.string.outing_privacy),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp),
            )
        }
        Button(
            onClick = onSend,
            shape = ButtonDefaults.shape,
            enabled = watcher != null,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp)
                    .heightIn(min = 48.dp),
        ) {
            Icon(OperationIcons.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.outing_send, name))
        }
    }
    if (pickTime) {
        val zoned = Instant.ofEpochMilli(draft.returnMs).atZone(ZoneId.systemDefault())
        ChosenTimeDialog(
            minute = zoned.hour * 60 + zoned.minute,
            onDismiss = { pickTime = false },
            onPick = { minute ->
                pickTime = false
                onReturn(nextAt(nowMs, minute))
            },
        )
    }
}

@Composable
private fun nightLine(
    late: Boolean,
    night: Long,
) = stringResource(if (late) R.string.outing_after_night else R.string.outing_before_night, clock(night))

/** The next time [minuteOfDay] comes after [nowMs]: today, or tomorrow when it is already past. */
internal fun nextAt(
    nowMs: Long,
    minuteOfDay: Int,
    zone: ZoneId = ZoneId.systemDefault(),
): Long {
    val now = Instant.ofEpochMilli(nowMs).atZone(zone)
    val today = now.toLocalDate().atStartOfDay(zone).plusMinutes(minuteOfDay.toLong())
    return (if (today.isAfter(now)) today else today.plusDays(1)).toInstant().toEpochMilli()
}

@Composable
private fun WatcherRow(
    watcher: MemberView,
    watchers: List<MemberView>,
    nowMs: Long,
    serverUp: Boolean,
    onPick: (Long) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // As in the list of the members of the sharing screen: badge, name, state and age of its position.
        MemberBadge(watcher.name, watcher.color, size = 40.dp, picture = watcher.picture)
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(watcher.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                memberState(watcher, nowMs, serverUp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box {
            TextButton(onClick = { open = true }, shape = ButtonDefaults.textShape) {
                Text(stringResource(R.string.outing_change))
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                for (m in watchers) {
                    DropdownMenuItem(
                        text = { Text(m.name) },
                        leadingIcon = { MemberBadge(m.name, m.color, size = 24.dp, picture = m.picture) },
                        onClick = {
                            open = false
                            onPick(m.id)
                        },
                    )
                }
            }
        }
    }
}

/** « En ligne · Il y a 1 minute », « À l'écoute », « Hors ligne · Il y a 14 minutes », as in the members list. */
@Composable
private fun memberState(
    m: MemberView,
    nowMs: Long,
    serverUp: Boolean,
): String {
    val state = PeerState.of(m, nowMs, serverUp)
    val listening = m.sharing == false && state == PeerState.ONLINE
    return listOfNotNull(
        if (listening) stringResource(R.string.share_peer_listening) else peerStateLabel(state),
        m.fix?.takeIf { !listening }?.let { ageText(it.timeSec * MS_PER_S, nowMs) },
    ).joinToString(" · ")
}

@Composable
private fun ActivityChoice(
    activity: TrackActivity?,
    onPick: (TrackActivity?) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        Text(
            activity?.let { stringResource(it.labelRes()) } ?: stringResource(R.string.outing_activity_none),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth().clickable { open = true },
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.outing_activity_none)) },
                onClick = {
                    open = false
                    onPick(null)
                },
            )
            for (a in TrackActivity.entries) {
                DropdownMenuItem(
                    text = { Text(stringResource(a.labelRes())) },
                    onClick = {
                        open = false
                        onPick(a)
                    },
                )
            }
        }
    }
}

/** The way to the objective in a small frame, as the map shows it: the line, the start and the objective. */
@Composable
private fun WayPicture(points: List<TrackPoint>) {
    val back = MaterialTheme.toolMap.panel
    Canvas(
        Modifier
            .size(width = 80.dp, height = 120.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, back, RoundedCornerShape(8.dp)),
    ) {
        if (points.size < 2) return@Canvas
        val k = cos(Math.toRadians(points.map { it.lat }.average()))
        val xs = points.map { it.lon * k }
        val ys = points.map { it.lat }
        val w = (xs.max() - xs.min()).coerceAtLeast(1e-9)
        val h = (ys.max() - ys.min()).coerceAtLeast(1e-9)
        val pad = 12.dp.toPx()
        val scale = minOf((size.width - 2 * pad) / w, (size.height - 2 * pad) / h).toFloat()
        val ox = (size.width - w.toFloat() * scale) / 2
        val oy = (size.height - h.toFloat() * scale) / 2

        fun at(i: Int) =
            Offset(ox + ((xs[i] - xs.min()) * scale).toFloat(), oy + ((ys.max() - ys[i]) * scale).toFloat())
        val path =
            Path().apply {
                points.indices.forEach { i ->
                    if (i ==
                        0
                    ) {
                        moveTo(at(i).x, at(i).y)
                    } else {
                        lineTo(at(i).x, at(i).y)
                    }
                }
            }
        drawPath(path, WAY_COLOR, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(START_COLOR, 3.dp.toPx(), at(0))
        drawCircle(WAY_COLOR, 4.dp.toPx(), at(points.lastIndex))
        drawCircle(Color.White, 4.dp.toPx(), at(points.lastIndex), style = Stroke(1.dp.toPx()))
    }
}

/** The sheet « Ma sortie » (image 21b), opened by its row of the Position menu. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyOutingSheet(
    mine: MyOuting,
    onFinish: () -> Unit,
    onChangeReturn: (Long) -> Unit,
    onCancel: () -> Unit,
    onOtherWatcher: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        MyOutingSheetContent(
            mine,
            System.currentTimeMillis(),
            onFinish,
            onChangeReturn,
            onCancel,
            onOtherWatcher,
            Modifier.navigationBarsPadding(),
        )
    }
}

/** The body of [MyOutingSheet], also drawn by the render tests. */
@Composable
fun MyOutingSheetContent(
    mine: MyOuting,
    nowMs: Long,
    onFinish: () -> Unit,
    onChangeReturn: (Long) -> Unit,
    onCancel: () -> Unit,
    onOtherWatcher: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menu by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    val declined = mine.view == WalkerView.Declined
    val (_, amber) = turnColors(TurnTone.SOON)
    Column(modifier.padding(bottom = 16.dp)) {
        Row(Modifier.padding(start = 24.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                OperationIcons.Shield,
                contentDescription = null,
                tint = if (declined) amber else MaterialTheme.colorScheme.primary,
            )
            Text(
                stringResource(R.string.outing_mine, clock(mine.outing.returnSec * MS_PER_S)),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f).padding(start = 20.dp),
            )
            Box {
                IconButton(onClick = { menu = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.outing_more))
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.outing_cancel)) },
                        onClick = {
                            menu = false
                            onCancel()
                        },
                    )
                }
            }
        }
        Column(Modifier.padding(start = 68.dp, end = 24.dp, top = 2.dp)) {
            val confirmed = mine.view is WalkerView.Confirmed
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (confirmed) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = MaterialTheme.toolMap.accent,
                        modifier = Modifier.size(16.dp).padding(end = 2.dp),
                    )
                }
                Text(
                    status(mine, inSheet = true),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (declined) amber else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!declined) {
                val alarm = (mine.view as? WalkerView.ChangePending)?.oldAlarmSec ?: mine.outing.alarmDueSec
                Text(
                    stringResource(R.string.outing_rings, clock(alarm * MS_PER_S)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (declined) {
                Button(onClick = onOtherWatcher, shape = ButtonDefaults.shape) {
                    Text(stringResource(R.string.outing_other_watcher))
                }
            } else {
                Button(onClick = onFinish, shape = ButtonDefaults.shape) {
                    Text(stringResource(R.string.outing_finish))
                }
                OutlinedButton(
                    onClick = { pickTime = true },
                    shape = ButtonDefaults.outlinedShape,
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true),
                ) { Text(stringResource(R.string.outing_change_time)) }
            }
        }
    }
    if (pickTime) {
        val zoned = Instant.ofEpochMilli(mine.outing.returnSec * MS_PER_S).atZone(ZoneId.systemDefault())
        ChosenTimeDialog(
            minute = zoned.hour * 60 + zoned.minute,
            onDismiss = { pickTime = false },
            onPick = { minute ->
                pickTime = false
                onChangeReturn(nextAt(nowMs, minute))
            },
        )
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
private fun Warning(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = turnColors(TurnTone.SOON).second,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 4.dp),
    )
}

@Composable
private fun Labeled(
    label: String,
    content: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        content()
    }
}

/** A field written in place, as the values of « Pour les secours » are shown (image 20). */
@Composable
private fun Field(
    value: String,
    hint: String,
    onValue: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboard: KeyboardType = KeyboardType.Text,
) {
    val style: TextStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface)
    BasicTextField(
        value = value,
        onValueChange = onValue,
        textStyle = style,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        modifier = modifier,
        decorationBox = { inner ->
            Box {
                if (value.isEmpty() && hint.isNotEmpty()) {
                    Text(hint, style = style.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                }
                inner()
            }
        },
    )
}

@Composable
private fun SwitchLine(
    title: String,
    hint: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clickable {
            onChecked(!checked)
        }.padding(start = 24.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

private const val MS_PER_S = 1_000L
private const val WAY_TEXT_CHARS = 250
private const val FIELD_CHARS = 80
private const val PHONE_CHARS = 30
private const val MAX_PERSONS = 99
private val WAY_COLOR = Color(0xFFB0124F)
private val START_COLOR = Color(0xFF1E6FD9)
