package fr.toolmap.weather

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.settings.PressureFormat
import fr.toolmap.core.weather.ChartSpan
import fr.toolmap.core.weather.CurvePoint
import fr.toolmap.core.weather.DropAlert
import fr.toolmap.core.weather.PressureCurve
import fr.toolmap.core.weather.PressureCurves
import fr.toolmap.core.weather.PressurePoint
import fr.toolmap.core.weather.PressureTendency
import fr.toolmap.core.weather.TendencyWord
import fr.toolmap.core.weather.TimeMark
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.toolMap
import java.time.ZoneId

/*
 * The curve of the « Baromètre » screen (P41.3.5, `docs/specs/barometer-weather.md` § 9.2, previews 06 and 09, the
 * bubble of 07): the sea-level pressure of the last 24 hours or 3 days in one colour, the hectopascals on the right,
 * the hours or the days under it, the last 3 hours on a pink band, a hole where nothing was measured, a red dot and a
 * bell at the time of the alert, a dot at the last measure. A touch (or a finger moved along) gives the time, the
 * pressure and the tendency of the nearest point in a bubble; a second touch on it takes it away.
 */

/** The colours of the curve (spec § 9.3), by day and by night. */
@Immutable
private data class ChartColors(
    val line: Color,
    val grid: Color,
    val axis: Color,
    val label: Color,
    val strong: Color,
    val band: Color,
    val bandText: Color,
    val alert: Color,
    val ring: Color,
    val tipBackground: Color,
    val tipText: Color,
    val tipAlert: Color,
    val cursor: Color,
)

@Composable
private fun chartColors(): ChartColors {
    val scheme = MaterialTheme.colorScheme
    val panel = MaterialTheme.toolMap.panel
    val dark = panel.luminance() < HALF
    return ChartColors(
        line = scheme.primary,
        grid = if (dark) Color(0xFF22363F) else Color(0xFFE3EAED),
        axis = if (dark) Color(0xFF3B525C) else Color(0xFFB9C5CA),
        label = scheme.onSurfaceVariant,
        strong = scheme.onSurface,
        band = scheme.error.copy(alpha = if (dark) BAND_ALPHA_NIGHT else BAND_ALPHA_DAY),
        bandText = if (dark) Color(0xFFF2B8B5) else Color(0xFF8C1D18),
        alert = scheme.error,
        ring = panel,
        tipBackground = if (dark) Color(0xFFDDE7EA) else Color(0xFF163A4A),
        tipText = if (dark) Color(0xFF0C1A20) else Color.White,
        tipAlert = if (dark) Color(0xFFB3261E) else Color(0xFFFFB4AB),
        cursor = scheme.onSurfaceVariant,
    )
}

/** What the bubble says of the point under the finger. */
private data class Bubble(
    val point: CurvePoint,
    val value: String,
    val tendency: String?,
    val falling: Boolean,
)

/**
 * The curve of [curve], 224 dp high, the full width of the screen. [points] are those of the history (for the
 * tendency under the finger), [alertMinute] the minute of the last alert (its bell, when it is in the window).
 */
@Composable
fun PressureChart(
    curve: PressureCurve,
    points: List<PressurePoint>,
    alertMinute: Long?,
    thresholdHpa: Double,
    zone: ZoneId,
    modifier: Modifier = Modifier,
) {
    val colors = chartColors()
    val fmt = LocalFormats.current
    val measurer = rememberTextMeasurer()
    val bell = rememberVectorPainter(WeatherIcons.Bell)
    val axisStyle =
        MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.3.sp,
        )
    val endStyle = axisStyle.copy(fontWeight = FontWeight.Medium)
    val tipStyle = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, letterSpacing = 0.35.sp)
    var selected by remember(curve) { mutableStateOf<Long?>(null) }
    val bubble =
        selected?.let { minute -> curve.nearest(minute) }?.let { point ->
            val change = PressureTendency.change(points, point.minute)
            // Over 3 days, the day of a point that is not that of the last measure.
            val time =
                if (curve.span == ChartSpan.DAY) {
                    PressureCurves.time(point.minute, zone)
                } else {
                    PressureCurves.stamp(point.minute, curve.endMinute, zone)
                }
            Bubble(
                point = point,
                value = stringResource(R.string.barometer_bubble, time, fmt.curvePressure(point.hpa)),
                tendency = change?.let { stringResource(R.string.pressure_in_3h, fmt.pressureChange(it)) },
                falling =
                    change != null &&
                        PressureTendency.word(change, DropAlert.clampThreshold(thresholdHpa)) ==
                        TendencyWord.FALLING_FAST,
            )
        }
    val alert = alertMinute?.takeIf { it in curve.startMinute..curve.endMinute }?.let { curve.nearest(it) }
    val alertTime = alertMinute?.let { PressureCurves.time(it, zone) }
    val endTime = PressureCurves.time(curve.endMinute, zone)
    val marks = remember(curve, zone) { PressureCurves.timeMarks(curve.startMinute, curve.endMinute, curve.span, zone) }
    val description = chartDescription(curve, alert?.let { alertTime })
    val bandLabel = stringResource(R.string.barometer_band)
    Canvas(
        modifier =
            modifier
                .fillMaxWidth()
                .height(CHART_HEIGHT)
                .semantics { contentDescription = description }
                .pointerInput(curve) {
                    detectTapGestures { offset ->
                        val minute = minuteAt(curve, offset.x, size.width.toFloat(), this)
                        val shown = selected?.let { curve.nearest(it) }
                        selected = if (shown != null && shown == curve.nearest(minute)) null else minute
                    }
                }.pointerInput(curve) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset -> selected = minuteAt(curve, offset.x, size.width.toFloat(), this) },
                    ) { change, _ ->
                        change.consume()
                        selected = minuteAt(curve, change.position.x, size.width.toFloat(), this)
                    }
                },
    ) {
        val frame = Frame(this, curve)
        // The last 3 hours, then the lines of the hectopascals with their labels on the right.
        drawRect(
            colors.band,
            topLeft = Offset(frame.x(curve.endMinute - BAND_MINUTES), frame.top),
            size = Size(frame.right - frame.x(curve.endMinute - BAND_MINUTES), frame.bottom - frame.top),
        )
        for (line in curve.scale.lines) {
            val y = frame.y(line.value)
            drawLine(colors.grid, Offset(frame.left, y), Offset(frame.right, y), strokeWidth = 1.dp.toPx())
            if (line.labelled) {
                val text = measurer.measure(PressureFormat.axis(line.value, curve.unit), axisStyle)
                drawAt(text, colors.label, frame.right + LABEL_GAP.toPx(), y + LABEL_DROP.toPx())
            }
        }
        if (curve.span == ChartSpan.THREE_DAYS) {
            for (mark in marks) {
                val x = frame.x(mark.minute)
                drawLine(colors.grid, Offset(x, frame.top), Offset(x, frame.bottom), strokeWidth = 1.dp.toPx())
            }
        }
        drawLine(colors.axis, Offset(frame.left, frame.bottom), Offset(frame.right, frame.bottom), 1.dp.toPx())
        drawTimeAxis(
            frame = frame,
            curve = curve,
            marks = marks,
            end = if (curve.span == ChartSpan.DAY) endTime else null,
            colors = colors,
            measurer = measurer,
            style = axisStyle,
            endStyle = endStyle,
        )
        // « 3 h » over the band, when it is wide enough to hold it (over 24 h).
        val bandWidth = frame.right - frame.x(curve.endMinute - BAND_MINUTES)
        if (bandWidth > BAND_LABEL_MIN.toPx()) {
            val text = measurer.measure(bandLabel, axisStyle)
            val x = frame.x(curve.endMinute - BAND_MINUTES / 2) - text.size.width / 2f
            drawAt(text, colors.bandText, x, frame.top + BAND_LABEL_BASELINE.toPx())
        }
        drawCurve(frame, curve, colors.line)
        if (alert != null && alertTime != null) {
            val x = frame.x(alert.minute)
            val y = frame.y(alert.value)
            drawDot(colors.ring, colors.alert, x, y)
            val text = measurer.measure(alertTime, axisStyle)
            val iconSize = BELL_SIZE.toPx()
            val textRight = x - BELL_GAP.toPx()
            val leftOfDot = textRight - text.size.width - BELL_TEXT_GAP.toPx() - iconSize >= frame.left
            val textX =
                if (leftOfDot) textRight - text.size.width else x + BELL_GAP.toPx() + iconSize + BELL_TEXT_GAP.toPx()
            val iconX = if (leftOfDot) textX - BELL_TEXT_GAP.toPx() - iconSize else x + BELL_GAP.toPx()
            val below = y + BELL_TEXT_BASELINE.toPx() + text.size.height / 2f <= frame.bottom
            val baseline = if (below) y + BELL_TEXT_BASELINE.toPx() else y - BELL_ABOVE.toPx()
            translate(iconX, baseline + BELL_ICON_TOP.toPx()) {
                with(bell) { draw(Size(iconSize, iconSize), colorFilter = ColorFilter.tint(colors.alert)) }
            }
            drawAt(text, colors.strong, textX, baseline)
        }
        curve.points.lastOrNull()?.let { last ->
            drawDot(colors.ring, colors.line, frame.x(last.minute), frame.y(last.value))
        }
        bubble?.let { drawBubble(frame, it, colors, measurer, tipStyle) }
    }
}

/** Where the plot is in the canvas, and the minute and the pressure of a place. */
private class Frame(
    scope: DrawScope,
    private val curve: PressureCurve,
) {
    val left = with(scope) { PLOT_LEFT.toPx() }
    val right = scope.size.width - with(scope) { PLOT_RIGHT.toPx() }
    val top = with(scope) { PLOT_TOP.toPx() }
    val bottom = top + with(scope) { PLOT_HEIGHT.toPx() }

    fun x(minute: Long): Float =
        left + (minute - curve.startMinute).toFloat() / (curve.endMinute - curve.startMinute) * (right - left)

    fun y(value: Double): Float =
        top + ((curve.scale.max - value) / (curve.scale.max - curve.scale.min)).toFloat() * (bottom - top)
}

/** The minute under [x] (in pixels), within the window. */
private fun minuteAt(
    curve: PressureCurve,
    x: Float,
    width: Float,
    density: Density,
): Long {
    val left = with(density) { PLOT_LEFT.toPx() }
    val right = width - with(density) { PLOT_RIGHT.toPx() }
    val f = ((x - left) / (right - left)).coerceIn(0f, 1f)
    return curve.startMinute + Math.round(f * (curve.endMinute - curve.startMinute).toDouble())
}

/** A text whose first baseline is at [baseline]. */
private fun DrawScope.drawAt(
    text: TextLayoutResult,
    color: Color,
    x: Float,
    baseline: Float,
) {
    drawText(text, color, Offset(x, baseline - text.firstBaseline))
}

/**
 * The marks under the curve: over 24 h the hours, centred on their tick, and the time of the last measure in bold at
 * the right end ([end]); over 3 days the days, after their line. A label that would run into the next one, or out of
 * the canvas, is left out.
 */
private fun DrawScope.drawTimeAxis(
    frame: Frame,
    curve: PressureCurve,
    marks: List<TimeMark>,
    end: String?,
    colors: ChartColors,
    measurer: TextMeasurer,
    style: TextStyle,
    endStyle: TextStyle,
) {
    val baseline = frame.bottom + TIME_BASELINE.toPx()
    var limit = size.width
    if (end != null) {
        val text = measurer.measure(end, endStyle)
        val x = frame.right - text.size.width
        drawAt(text, colors.strong, x, baseline)
        limit = x - LABEL_SPACE.toPx()
    }
    val days = curve.span == ChartSpan.THREE_DAYS
    // From right to left, so that the latest marks keep their label when two would meet.
    for (mark in marks.reversed()) {
        val tick = frame.x(mark.minute)
        drawLine(colors.axis, Offset(tick, frame.bottom), Offset(tick, frame.bottom + TICK.toPx()), 1.dp.toPx())
        val text = measurer.measure(mark.label, style)
        val x = if (days) tick + DAY_LABEL_GAP.toPx() else tick - text.size.width / 2f
        if (x < 0f || x + text.size.width > limit) continue
        drawAt(text, colors.label, x, baseline)
        limit = x - LABEL_SPACE.toPx()
    }
}

/** Each stretch without a hole as one line of 2 dp; a lone point as a dot. */
private fun DrawScope.drawCurve(
    frame: Frame,
    curve: PressureCurve,
    color: Color,
) {
    val width = LINE_WIDTH.toPx()
    for (piece in curve.pieces) {
        if (piece.size == 1) {
            drawCircle(color, LONE_POINT.toPx(), Offset(frame.x(piece[0].minute), frame.y(piece[0].value)))
            continue
        }
        val path = Path()
        piece.forEachIndexed { i, p ->
            val x = frame.x(p.minute)
            val y = frame.y(p.value)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** A dot of 8 dp in a ring of the panel's colour (12 dp), as in the previews. */
private fun DrawScope.drawDot(
    ring: Color,
    color: Color,
    x: Float,
    y: Float,
) {
    drawCircle(ring, DOT_RING.toPx(), Offset(x, y))
    drawCircle(color, DOT.toPx(), Offset(x, y))
}

/** The line, the dot and the bubble of the value under the finger (preview 07): left of the point when it fits. */
private fun DrawScope.drawBubble(
    frame: Frame,
    bubble: Bubble,
    colors: ChartColors,
    measurer: TextMeasurer,
    style: TextStyle,
) {
    val x = frame.x(bubble.point.minute)
    val y = frame.y(bubble.point.value)
    drawLine(colors.cursor, Offset(x, frame.top), Offset(x, frame.bottom), 1.dp.toPx())
    drawDot(colors.ring, colors.strong, x, y)
    val first = measurer.measure(bubble.value, style)
    val second = bubble.tendency?.let { measurer.measure(it, style) }
    val pad = TIP_PAD.toPx()
    val width = maxOf(first.size.width, second?.size?.width ?: 0) + 2 * pad
    val height = if (second == null) TIP_HEIGHT_ONE.toPx() else TIP_HEIGHT.toPx()
    val bx = if (x - TIP_OFFSET.toPx() - width >= frame.left) x - TIP_OFFSET.toPx() - width else x + TIP_OFFSET.toPx()
    val by = if (y + TIP_BELOW.toPx() + height <= frame.bottom) y + TIP_BELOW.toPx() else y - TIP_BELOW.toPx() - height
    drawRoundRect(colors.tipBackground, Offset(bx, by), Size(width, height), CornerRadius(TIP_RADIUS.toPx()))
    drawAt(first, colors.tipText, bx + pad, by + TIP_FIRST.toPx())
    if (second != null) {
        drawAt(second, if (bubble.falling) colors.tipAlert else colors.tipText, bx + pad, by + TIP_SECOND.toPx())
    }
}

/** What TalkBack says of the curve: its span, its first and last values, its lowest and highest, the alert. */
@Composable
private fun chartDescription(
    curve: PressureCurve,
    alertTime: String?,
): String {
    val fmt = LocalFormats.current
    val points = curve.points
    if (points.isEmpty()) return ""
    val name =
        stringResource(
            if (curve.span == ChartSpan.DAY) R.string.barometer_chart_day else R.string.barometer_chart_three_days,
        )
    val values =
        stringResource(
            R.string.barometer_chart_values,
            name,
            fmt.seaLevel(points.first().hpa),
            fmt.seaLevel(points.last().hpa),
            fmt.seaLevel(points.minOf { it.hpa }),
            fmt.seaLevel(points.maxOf { it.hpa }),
        )
    return if (alertTime == null) values else values + " " + stringResource(R.string.barometer_chart_alert, alertTime)
}

private val CHART_HEIGHT = 224.dp
private val PLOT_LEFT = 16.dp
private val PLOT_RIGHT = 59.dp
private val PLOT_TOP = 6.dp
private val PLOT_HEIGHT = 196.dp
private val LABEL_GAP = 6.dp
private val LABEL_DROP = 4.dp
private val TIME_BASELINE = 16.dp
private val TICK = 4.dp
private val DAY_LABEL_GAP = 4.dp
private val LABEL_SPACE = 4.dp
private val BAND_LABEL_MIN = 30.dp
private val BAND_LABEL_BASELINE = 13.dp
private val LINE_WIDTH = 2.dp
private val LONE_POINT = 1.5.dp
private val DOT = 4.dp
private val DOT_RING = 6.dp
private val BELL_SIZE = 14.dp
private val BELL_GAP = 9.dp
private val BELL_TEXT_GAP = 3.dp
private val BELL_TEXT_BASELINE = 17.dp

/** The top of the bell, from the baseline of its time. */
private val BELL_ICON_TOP = (-11).dp
private val BELL_ABOVE = 9.dp
private val TIP_PAD = 10.dp
private val TIP_HEIGHT = 46.dp
private val TIP_HEIGHT_ONE = 29.dp
private val TIP_OFFSET = 10.dp
private val TIP_BELOW = 12.dp
private val TIP_RADIUS = 8.dp
private val TIP_FIRST = 19.dp
private val TIP_SECOND = 36.dp
private const val BAND_MINUTES = 180L
private const val BAND_ALPHA_DAY = 0.075f
private const val BAND_ALPHA_NIGHT = 0.11f
private const val HALF = 0.5f
