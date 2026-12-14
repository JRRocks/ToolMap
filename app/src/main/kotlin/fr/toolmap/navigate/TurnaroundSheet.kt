package fr.toolmap.navigate

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.settings.AlertSettings
import fr.toolmap.core.sortie.LimitSource
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.core.sortie.ReturnMode
import fr.toolmap.core.sortie.TurnaroundPhase
import fr.toolmap.core.sortie.TurnaroundResult
import fr.toolmap.core.sortie.TurnaroundState
import fr.toolmap.operation.OperationIcons
import fr.toolmap.settings.ChoiceRow
import fr.toolmap.settings.ChosenTimeDialog
import fr.toolmap.settings.SettingRow
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.settings.TURN_SOURCES
import fr.toolmap.settings.turnSourceIcon
import fr.toolmap.settings.turnSourceLabel
import fr.toolmap.ui.theme.toolMap
import java.time.Instant
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.roundToInt

/** What the sheet changes: the choices of the limit, kept for the next outings (§ 2.6). */
data class TurnChoices(
    val source: LimitSource,
    val chosenMinute: Int?,
    val marginMinutes: Int,
    val oneWay: Boolean,
) {
    companion object {
        fun of(a: AlertSettings) =
            TurnChoices(a.turnaroundLimit, a.turnaroundChosenMinute, a.turnaroundMarginMinutes, a.turnaroundOneWay)
    }
}

/**
 * « Heure de demi-tour » (P41.6.7, images 7 and 7b of docs/previews/p41-sortie), opened by the band or the
 * notification: where the time comes from, the time line of the two ways back, and the choices for the outing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TurnaroundSheet(
    turn: TurnaroundUi,
    choices: TurnChoices,
    pace: PaceModel,
    onChange: (TurnChoices) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        TurnaroundSheetContent(turn, choices, pace, onChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TurnaroundSheetContent(
    turn: TurnaroundUi,
    choices: TurnChoices,
    pace: PaceModel,
    onChange: (TurnChoices) -> Unit,
    modifier: Modifier = Modifier,
) {
    val texts = TurnaroundTexts(LocalResources.current)
    val state = turn.state
    var asking by remember { mutableStateOf(false) }
    var paceOpen by remember { mutableStateOf(false) }
    Column(
        modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(bottom = 8.dp),
    ) {
        Column(Modifier.padding(horizontal = 24.dp)) {
            Text(stringResource(R.string.turn_sheet_title), style = MaterialTheme.typography.titleLarge)
            Text(
                texts.header(state),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            TurnChart(state, turn.nowMs, texts)
        }
        Spacer(Modifier.height(8.dp))
        SettingRow(
            turnSourceIcon(
                state.limit.source.takeIf {
                    state.limit.fallback == null
                } ?: choices.source,
            ),
            stringResource(R.string.settings_turnaround_limit),
            subtitle = texts.limitRow(state.limit),
        )
        FlowRow(Modifier.padding(start = 56.dp, end = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (source in TURN_SOURCES) {
                FilterChip(
                    selected = source == choices.source,
                    onClick = {
                        if (source == LimitSource.CHOSEN) asking = true else onChange(choices.copy(source = source))
                    },
                    label = { Text(turnSourceLabel(source)) },
                )
            }
        }
        texts.noReliefNote(state.limit, state.startName)?.let {
            TurnSheetLine(
                TurnTone.SOON,
                it,
                Modifier.padding(start = 56.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
                icon = SettingsIcons.Terrain,
            )
        }
        ChoiceRow(
            icon = OperationIcons.Hourglass,
            title = stringResource(R.string.turn_margin),
            options = MARGINS,
            selected = choices.marginMinutes,
            label = {
                if (it ==
                    0
                ) {
                    stringResource(R.string.turn_margin_none)
                } else {
                    stringResource(R.string.turn_margin_minutes, it)
                }
            },
            onSelect = { onChange(choices.copy(marginMinutes = it)) },
            value = {
                if (it ==
                    0
                ) {
                    stringResource(R.string.turn_margin_none_value)
                } else {
                    stringResource(R.string.turn_margin_value, it)
                }
            },
        )
        if (state.mode != ReturnMode.LOOP) {
            ChoiceRow(
                icon = SettingsIcons.AltRoute,
                title = stringResource(R.string.turn_mode),
                options = listOf(false, true),
                selected = choices.oneWay,
                label = { stringResource(if (it) R.string.turn_mode_one_way else R.string.turn_mode_round) },
                onSelect = { onChange(choices.copy(oneWay = it)) },
                value = {
                    stringResource(if (it) R.string.turn_mode_one_way_value else R.string.turn_mode_round_value)
                },
            )
        }
        SettingRow(
            SettingsIcons.Hiking,
            stringResource(R.string.turn_pace),
            modifier = Modifier.clickable { paceOpen = !paceOpen },
            subtitle = if (paceOpen) paceLine(pace) + "\n" + paceDetail(pace) else paceLine(pace),
        )
    }
    if (asking) {
        ChosenTimeDialog(choices.chosenMinute, onDismiss = { asking = false }) { m ->
            asking = false
            onChange(choices.copy(source = LimitSource.CHOSEN, chosenMinute = m))
        }
    }
}

/** « Apprise sur 8 traces de randonnée · aujourd'hui 15 % plus lent que d'habitude », or the DIN rule and why. */
@Composable
private fun paceLine(pace: PaceModel): String {
    if (pace.isDin) return stringResource(R.string.turn_pace_din)
    val learned = pluralStringResource(R.plurals.turn_pace_learned, pace.learnedFrom, pace.learnedFrom)
    val percent = ((pace.dayFactor - 1.0) * 100).roundToInt()
    val day =
        when {
            percent > 0 -> stringResource(R.string.turn_pace_day_slower, percent)
            percent < 0 -> stringResource(R.string.turn_pace_day_faster, abs(percent))
            else -> null
        }
    return listOfNotNull(learned, day).joinToString(" · ")
}

/** « Plat 4,2 km/h, montée 330 m/h, descente 480 m/h, pauses 12 % ; règle DIN : … ». */
@Composable
private fun paceDetail(pace: PaceModel): String {
    val p = pace.pace
    val flat = "%.1f".format(java.util.Locale.FRANCE, p.flatMetersPerHour / 1000.0)
    return stringResource(
        R.string.turn_pace_detail,
        flat,
        p.upMetersPerHour.roundToInt(),
        p.downMetersPerHour.roundToInt(),
        (p.pauseRatio * 100).roundToInt(),
    )
}

/**
 * The time line of the sheet: now, the two ways back (turning at the time, or by the objective), the time after the
 * limit and the night (from the end of the civil dusk), named by the key under the axis.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TurnChart(
    state: TurnaroundState,
    nowMs: Long,
    texts: TurnaroundTexts,
) {
    val measurer = rememberTextMeasurer()
    val scheme = MaterialTheme.colorScheme
    val accent = MaterialTheme.toolMap.accent
    val panel = MaterialTheme.toolMap.panel
    val dark = 0.2126f * panel.red + 0.7152f * panel.green + 0.0722f * panel.blue < 0.5f
    val label = MaterialTheme.typography.labelSmall.copy(color = scheme.onSurfaceVariant)
    val strong = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurface)
    val shadeColor = if (dark) Color(0xFF637183) else Color(0xFF7B8798)
    val nightColor = if (dark) Color(0xFFC5CFDA) else Color(0xFF2E3B4E)
    val sheet = scheme.surfaceContainerLow
    val limit = state.limit
    val night = limit.night
    val shadeFrom = limit.time?.takeIf { limit.source != LimitSource.CIVIL_DUSK && (night == null || it < night) }
    val bars = bars(state, nowMs, texts)
    val zone = ZoneId.systemDefault()
    val lastMs = listOfNotNull(night, shadeFrom, bars.maxOfOrNull { it.home }).max()
    val fromHour = Instant.ofEpochMilli(nowMs).atZone(zone).hour
    val startMs =
        Instant.ofEpochMilli(
            nowMs,
        ).atZone(zone).withMinute(0).withSecond(0).withNano(0).toInstant().toEpochMilli()
    val endMs = maxOf(lastMs + 20 * 60_000L, startMs + 3 * 3_600_000L)
    val hours = ((endMs - startMs) / 3_600_000L).toInt()
    Column(Modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height((44 + 56 * bars.size).dp)) {
            fun x(ms: Long) = ((ms - startMs).toFloat() / (endMs - startMs)) * size.width
            val axisY = size.height - 22.dp.toPx()
            val nightX = night?.let(::x) ?: size.width
            shadeFrom?.let { drawRect(shadeColor, Offset(x(it), 0f), Size(nightX - x(it), axisY)) }
            if (night != null) drawRect(nightColor, Offset(nightX, 0f), Size(size.width - nightX, axisY))
            val shadedX = shadeFrom?.let(::x) ?: nightX
            drawLine(
                scheme.outline,
                Offset(x(nowMs), 0f),
                Offset(x(nowMs), axisY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())),
            )
            bars.forEachIndexed { i, bar ->
                val y = (28 + 56 * i).dp.toPx()
                val h = 10.dp.toPx()
                val casing = 2.dp.toPx()
                val x0 = x(nowMs)
                drawRoundRect(
                    sheet,
                    Offset(x0 - casing, y - casing),
                    Size(x(bar.home) - x0 + 2 * casing, h + 2 * casing),
                    CornerRadius(h / 2 + casing),
                )
                if (bar.turn >
                    nowMs
                ) {
                    drawRoundRect(accent, Offset(x0, y), Size(x(bar.turn) - x0, h), CornerRadius(h / 2))
                }
                drawRoundRect(
                    if (bar.late) scheme.error else scheme.primary,
                    Offset(x(bar.turn), y),
                    Size(x(bar.home) - x(bar.turn), h),
                    CornerRadius(h / 2),
                )
                drawCircle(Color.White, h * 0.45f, Offset(x(bar.turn), y + h / 2))
                val t = measurer.measure(bar.title, strong)
                val title = Offset(x0.coerceAtMost(size.width - t.size.width), y - t.size.height - 3.dp.toPx())
                // Choice Demi-tour 25 B (2026-12-14): a title over the time after the limit or over the night sits on
                // the colour of the sheet, as the « au départ … » labels, by day, in red night and in the dark theme.
                if (title.x + t.size.width > shadedX) {
                    val pad = 3.dp.toPx()
                    drawRoundRect(
                        sheet,
                        Offset(title.x - pad, title.y - 1.dp.toPx()),
                        Size(t.size.width + 2 * pad, t.size.height + 2.dp.toPx()),
                        CornerRadius(4.dp.toPx()),
                    )
                }
                drawText(t, topLeft = title)
                val probe = measurer.measure(bar.end, label)
                val ex =
                    (
                        minOf(
                            x(bar.home),
                            nightX - 4.dp.toPx(),
                        ) - probe.size.width
                    ).coerceAtLeast(x(bar.turn) + 4.dp.toPx())
                val ey = y + h + 3.dp.toPx()
                val pad = 3.dp.toPx()
                drawRoundRect(
                    sheet,
                    Offset(ex - pad, ey - 1.dp.toPx()),
                    Size(
                        probe.size.width + 2 * pad,
                        probe.size.height + 2.dp.toPx(),
                    ),
                    CornerRadius(4.dp.toPx()),
                )
                drawText(
                    measurer.measure(bar.end, label.copy(color = if (bar.late) scheme.error else scheme.onSurface)),
                    topLeft = Offset(ex, ey),
                )
            }
            drawLine(scheme.outlineVariant, Offset(0f, axisY), Offset(size.width, axisY), strokeWidth = 1.dp.toPx())
            for (k in 0..hours) {
                val ms = startMs + k * 3_600_000L
                val tx = x(ms)
                drawLine(scheme.outline, Offset(tx, axisY), Offset(tx, axisY + 4.dp.toPx()), strokeWidth = 1.dp.toPx())
                if ((fromHour + k) % 2 == 0) {
                    val text = measurer.measure(texts.time(ms), label)
                    drawText(
                        text,
                        topLeft =
                            Offset(
                                (tx - text.size.width / 2f).coerceIn(
                                    0f,
                                    size.width - text.size.width,
                                ),
                                axisY + 6.dp.toPx(),
                            ),
                    )
                }
            }
        }
        // A key goes whole to the next line when the text is large, never its words away from its square.
        FlowRow(
            Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            val keys =
                listOfNotNull(
                    shadeFrom?.let { shadeColor to texts.after(limit.copy(night = null), it) },
                    night?.let { nightColor to stringResource(R.string.turn_chart_night, texts.time(it)) },
                )
            for ((color, text) in keys) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(color)
                            .border(1.dp, scheme.outline.copy(alpha = 0.5f), RoundedCornerShape(3.dp)),
                    )
                    Text(text, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                }
            }
        }
    }
}

/** A way of the chart: out until [turn], back until [home]. */
private data class Bar(
    val title: String,
    val turn: Long,
    val home: Long,
    val end: String,
    val late: Boolean,
)

@Composable
private fun bars(
    state: TurnaroundState,
    nowMs: Long,
    texts: TurnaroundTexts,
): List<Bar> {
    val r = state.result
    val deadline = state.limit.deadline ?: Long.MAX_VALUE

    @Composable
    fun home(ms: Long) = stringResource(R.string.turn_chart_home, texts.chartTime(state.limit, ms))

    @Composable
    fun summit(via: Long) =
        Bar(
            stringResource(R.string.turn_chart_summit, texts.time(r.targetArrival)),
            r.targetArrival,
            via,
            home(via),
            via > deadline,
        )
    // On the way back the objective is behind: only the arrival at the start, from now (essai of 0.4.717, point 5).
    if (state.phase == TurnaroundPhase.RETURNING) {
        val back = state.homeIfNow
        return listOf(
            Bar(
                stringResource(R.string.turn_chart_arrival, texts.chartTime(state.limit, back)),
                nowMs,
                back,
                home(back),
                back > deadline,
            ),
        )
    }
    return when (r) {
        is TurnaroundResult.TurnBefore -> {
            listOf(
                Bar(
                    stringResource(R.string.turn_chart_turn, texts.time(r.turnBy)),
                    r.turnByExact,
                    r.home,
                    home(r.home),
                    r.home > deadline,
                ),
                summit(r.homeViaTarget),
            )
        }

        is TurnaroundResult.ReachTarget -> {
            listOf(summit(r.homeViaTarget))
        }

        is TurnaroundResult.TooLate -> {
            listOf(
                Bar(stringResource(R.string.turn_chart_now), nowMs, r.homeIfNow, home(r.homeIfNow), true),
                summit(r.homeViaTarget),
            )
        }

        is TurnaroundResult.Arrival -> {
            listOf(
                Bar(
                    stringResource(R.string.turn_chart_arrival, texts.chartTime(state.limit, r.arrival)),
                    r.arrival,
                    r.arrival,
                    texts.chartTime(state.limit, r.arrival),
                    r.late,
                ),
            )
        }
    }
}

private val MARGINS = listOf(0, 15, 30)
