package fr.toolmap.relief

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.core.relief.Horizon
import fr.toolmap.core.relief.HorizonBand
import fr.toolmap.core.relief.LineOfSightResult
import fr.toolmap.core.relief.TerrainSun
import fr.toolmap.core.sun.SunDay
import fr.toolmap.ui.Formats
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min

private val NIGHT = Color(0xFF22303C)
private val GOLDEN = Color(0xFFF2C46D)
private val DAYLIGHT = Color(0xFFF7E2A4)
private val NAVY = Color(0xFF16303F)
private val SKY = Color(0xFFEAF1F4)
private val GRID = Color(0xFFCBD7DD)
private val RELIEF = Color(0xFF7F8E83)
private val GRID_ON_RELIEF = Color(0x59FFFFFF)
private val SUN_LINE = Color(0xFFF0A81A)
private val LABEL = Color(0xFF4A5560)
private val PROFILE_FILL = Color(0xFFB7CBAE)
private val PROFILE_EDGE = Color(0xFF6C8C5E)
private val OBSTACLE = Color(0xFFD2643C)

/** The colour of the slider at a height of the sun: night, the golden of sunrise and sunset, the pale of the day. */
internal fun skyColour(elevationDeg: Double): Color =
    when {
        elevationDeg <= SunDay.CIVIL_DEG -> NIGHT
        elevationDeg <= SunDay.SUNRISE_DEG -> lerp(NIGHT, GOLDEN, ((elevationDeg - SunDay.CIVIL_DEG) / 5.167).toFloat())
        elevationDeg <= SunDay.GOLDEN_END_DEG -> GOLDEN
        elevationDeg <= 12.0 -> lerp(GOLDEN, DAYLIGHT, ((elevationDeg - SunDay.GOLDEN_END_DEG) / 6.0).toFloat())
        else -> DAYLIGHT
    }

/**
 * The time slider of the Sun tab (aperçu 8): the day from 00:00 to 24:00 coloured by the height of the sun at the
 * tool's point, the time over the thumb, the sunrise, noon and sunset marks under it. Steps of 5 minutes; the time
 * follows the finger and [onRelease] is called when it is let go (the shadow is computed then, spec § 6.2).
 */
@Composable
internal fun TimeSlider(
    date: LocalDate,
    minute: Int,
    day: SunDay?,
    elevationAt: (Int) -> Double,
    onDrag: (Int) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val zone = ZoneId.systemDefault()
    val stops =
        remember(date, day) {
            (0..STOPS).map { i ->
                i.toFloat() / STOPS to skyColour(elevationAt(i * DAY_MINUTES / STOPS))
            }.toTypedArray()
        }
    val marks =
        remember(day) {
            listOfNotNull(day?.sunrise, day?.noon, day?.sunset).map { ms ->
                val t = Instant.ofEpochMilli(ms + 30_000L).atZone(zone)
                t.hour * 60 + t.minute
            }
        }
    val onSurface = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Box(modifier.fillMaxWidth().height(96.dp)) {
        val density = LocalDensity.current
        val inset = with(density) { 14.dp.toPx() }

        fun minuteAt(
            x: Float,
            width: Float,
        ): Int = ReliefViewModel.snap(((x - inset) / (width - 2 * inset) * DAY_MINUTES).toInt())
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(96.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        onDrag(minuteAt(offset.x, size.width.toFloat()))
                        onRelease()
                    }
                }.pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset -> onDrag(minuteAt(offset.x, size.width.toFloat())) },
                        onDragEnd = onRelease,
                        onDragCancel = onRelease,
                    ) { change, _ -> onDrag(minuteAt(change.position.x, size.width.toFloat())) }
                },
        ) {
            val w = size.width - 2 * inset
            val trackTop = 44.dp.toPx()
            val trackH = 14.dp.toPx()
            drawRoundRect(
                Brush.horizontalGradient(*stops, startX = inset, endX = inset + w),
                topLeft = Offset(inset, trackTop),
                size = Size(w, trackH),
                cornerRadius = CornerRadius(trackH / 2),
            )
            val xOf = { m: Int -> inset + w * m / DAY_MINUTES }
            val small = TextStyle(fontSize = 13.sp, color = onSurface)
            val labelY = trackTop + trackH + 18.dp.toPx()
            val markBoxes = mutableListOf<ClosedFloatingPointRange<Float>>()
            for (m in marks) {
                val x = xOf(m)
                drawLine(
                    onSurface,
                    Offset(x, trackTop + trackH + 2.dp.toPx()),
                    Offset(
                        x,
                        trackTop + trackH + 10.dp.toPx(),
                    ),
                    1.5.dp.toPx(),
                )
                centred(measurer, hhmm(m), small, x, labelY)?.let(markBoxes::add)
            }
            val grey = TextStyle(fontSize = 13.sp, color = muted)
            // The ends of the day give way to the label of a mark that they would touch, at any text size
            // (« 19:1524:00 » at 360 dp, ×1,3, essai du 2026-12-15).
            centred(measurer, "00:00", grey, inset + 14.dp.toPx(), labelY, avoid = markBoxes)
            centred(measurer, "24:00", grey, inset + w - 14.dp.toPx(), labelY, avoid = markBoxes)
            val x = xOf(minute)
            val r = 13.dp.toPx()
            drawCircle(Color.White, r + 2.dp.toPx(), Offset(x, trackTop + trackH / 2))
            drawCircle(NAVY, r, Offset(x, trackTop + trackH / 2))
            // The time over the thumb, in a navy pill.
            val chip =
                measurer.measure(
                    hhmm(minute),
                    TextStyle(fontSize = 17.sp, color = Color.White, fontWeight = FontWeight.Medium),
                )
            val cw = chip.size.width + 22.dp.toPx()
            val ch = chip.size.height + 6.dp.toPx()
            val left = (x - cw / 2).coerceIn(0f, size.width - cw)
            drawRoundRect(NAVY, Offset(left, 2.dp.toPx()), Size(cw, ch), CornerRadius(ch / 2))
            drawText(chip, topLeft = Offset(left + (cw - chip.size.width) / 2, 2.dp.toPx() + 3.dp.toPx()))
        }
    }
}

private fun DrawScope.centred(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    x: Float,
    top: Float,
    avoid: List<ClosedFloatingPointRange<Float>> = emptyList(),
): ClosedFloatingPointRange<Float>? {
    val layout = measurer.measure(text, style)
    val left = (x - layout.size.width / 2).coerceIn(0f, size.width - layout.size.width)
    val right = left + layout.size.width
    // Gives way to a label that it would touch, with a gap of 8 dp.
    val gap = 8.dp.toPx()
    if (avoid.any { it.start < right + gap && it.endInclusive > left - gap }) return null
    drawText(layout, topLeft = Offset(left, top - layout.size.height / 2))
    return left..right
}

private fun hhmm(minute: Int): String = "%02d:%02d".format(minute / 60, minute % 60)

private const val STOPS = 96
private const val DAY_MINUTES = 24 * 60

/** The horizon band of the sheet (aperçus 9 and 15), laid out by [HorizonBand]. */
@Composable
internal fun HorizonBandView(
    horizon: Horizon,
    lat: Double,
    lon: Double,
    date: LocalDate,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val zone = ZoneId.systemDefault()
    val labelStyle = TextStyle(fontSize = 12.sp, color = LABEL)
    val labelOnRelief = TextStyle(fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
    val directionStyle = TextStyle(fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
    Canvas(modifier) {
        val directionsH = 22.dp.toPx()
        val bandH = size.height - directionsH
        val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val band =
            HorizonBand.layout(
                horizon,
                lat,
                lon,
                start,
                end,
                size.width,
                bandH,
                density,
                lit = { TerrainSun.isLit(horizon, lat, lon, it) },
                hourOf = { t ->
                    Instant.ofEpochMilli(t).atZone(zone).let {
                        it.hour + it.minute / 60.0 +
                            it.second / 3600.0
                    }
                },
                textSize = { s ->
                    measurer.measure(s, labelStyle).size.let { it.width.toFloat() to it.height.toFloat() }
                },
            )
        drawRect(SKY, size = Size(size.width, bandH))
        for (y in band.lines) drawLine(GRID, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        val ground = Path()
        band.horizon.forEachIndexed { i, p -> if (i == 0) ground.moveTo(p.x, p.y) else ground.lineTo(p.x, p.y) }
        ground.close()
        drawPath(ground, RELIEF)
        // The lines go on over the relief, light, so that high ridges do not hide them (essai du 2026-12-13).
        clipPath(ground) {
            for (y in band.lines) drawLine(GRID_ON_RELIEF, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        }
        for (t in band.lineLabels) {
            drawText(measurer, t.text, Offset(t.at.x, t.at.y), if (t.overGround) labelOnRelief else labelStyle)
        }
        for (stroke in band.strokes) {
            val path = Path()
            stroke.points.forEachIndexed { i, p -> if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y) }
            drawPath(
                path,
                SUN_LINE,
                style =
                    if (stroke.lit) {
                        Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    } else {
                        Stroke(
                            2.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 5.dp.toPx())),
                        )
                    },
            )
        }
        for (mark in band.marks) {
            val c = Offset(mark.at.x, mark.at.y)
            drawCircle(if (mark.lit) SUN_LINE else Color.White, 4.dp.toPx(), c)
            drawCircle(Color(0xFFC07F00), 4.dp.toPx(), c, style = Stroke(1.2.dp.toPx()))
            // Over the relief written light, as the labels of the lines (third essai: « 8 h » grey on the grey relief).
            mark.label?.let {
                drawText(
                    measurer,
                    "${mark.hour} h",
                    Offset(it.x, it.y),
                    if (mark.overGround) labelOnRelief else labelStyle,
                )
            }
        }
        for (d in band.directions) {
            val layout: TextLayoutResult = measurer.measure(d.text, directionStyle)
            drawText(
                layout,
                topLeft =
                    Offset(
                        d.at.x - layout.size.width / 2,
                        bandH + (directionsH - layout.size.height) / 2,
                    ),
            )
        }
    }
}

/** The profile of the line of sight (aperçu 14): the ground, the line from A's eye to B, the obstacle. */
@Composable
internal fun LineProfileView(
    result: LineOfSightResult,
    fmt: Formats,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val label = TextStyle(fontSize = 13.sp, color = LABEL)
    // Under the profile, on the panel itself: the theme's text colour, readable by night (essai du 2026-12-14).
    val axis = TextStyle(fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    val red = TextStyle(fontSize = 13.sp, color = OBSTACLE)
    val badge = TextStyle(fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
    Box(modifier) {
        Canvas(Modifier.fillMaxWidth().height(PROFILE_HEIGHT)) {
            val axisH = 20.dp.toPx()
            val pad = 16.dp.toPx()
            val plotW = size.width - 2 * pad
            // Room above the highest ground for the obstacle's pin and altitude (essai du 2026-12-13: cut at the top).
            val plotTop = if (!result.visible && result.obstacleIndex >= 0) 34.dp.toPx() else 10.dp.toPx()
            val plotBottom = size.height - axisH
            drawRect(SKY, Offset(pad, 0f), Size(plotW, plotBottom))
            val values = (result.groundM.filter { !it.isNaN() } + result.lineM.filter { !it.isNaN() })
            if (values.isEmpty() || result.lengthM <= 0.0) return@Canvas
            val lo = values.min()
            val hi = values.max()
            val span = max(hi - lo, 10.0)
            val xOf = { d: Double -> (pad + d / result.lengthM * plotW).toFloat() }
            // A and B stand clear of the axis and of the top.
            val floor = plotBottom - 14.dp.toPx()
            val yOf = { z: Double -> (floor - (z - lo) / span * (floor - plotTop - 8.dp.toPx())).toFloat() }
            val ground = Path()
            ground.moveTo(xOf(0.0), plotBottom)
            for (i in result.distancesM.indices) {
                val g = result.groundM[i]
                if (!g.isNaN()) ground.lineTo(xOf(result.distancesM[i]), yOf(g))
            }
            ground.lineTo(xOf(result.lengthM), plotBottom)
            ground.close()
            drawPath(ground, PROFILE_FILL)
            drawPath(ground, PROFILE_EDGE, style = Stroke(1.5.dp.toPx()))
            val n = result.distancesM.size
            val a = Offset(xOf(0.0), yOf(result.lineM.first()))
            val b = Offset(xOf(result.lengthM), yOf(result.lineM[n - 1]))
            drawLine(
                NAVY,
                a,
                b,
                2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())),
            )
            // A's altitude first: the obstacle's label then takes a place that never covers it (essai du 2026-12-14).
            val altA = result.eyeA.baseM
            var aBox: Rect? = null
            if (!altA.isNaN()) {
                // Above A and clear of the line of sight, as « 2525 m » in aperçu 14.
                val t = measurer.measure(fmt.elevation(altA), label)
                // Above the ground and the line wherever the text stands, never crossed by them (essai du 2026-12-13).
                val left = a.x + 12.dp.toPx()
                val right = left + t.size.width
                var highest = a.y
                for (k in result.distancesM.indices) {
                    val x = xOf(result.distancesM[k])
                    if (x < left || x > right) continue
                    val g = result.groundM[k]
                    val l = result.lineM[k]
                    if (!g.isNaN()) highest = min(highest, yOf(g))
                    if (!l.isNaN()) highest = min(highest, yOf(l))
                }
                val top = max(0f, min(a.y - 22.dp.toPx(), highest - 6.dp.toPx()) - t.size.height)
                drawText(t, topLeft = Offset(left, top))
                aBox = Rect(Offset(left, top), Size(t.size.width.toFloat(), t.size.height.toFloat()))
            }
            val i = result.obstacleIndex
            if (!result.visible && i >= 0) {
                val o = Offset(xOf(result.distancesM[i]), yOf(result.groundM[i]))
                drawLine(OBSTACLE, o, o.copy(y = o.y - 10.dp.toPx()), 2.dp.toPx())
                drawCircle(OBSTACLE, 5.dp.toPx(), o.copy(y = o.y - 12.dp.toPx()))
                val t = measurer.measure(fmt.elevation(result.groundM[i]), red)
                val head = o.copy(y = o.y - 12.dp.toPx())
                val badgeR = 12.dp.toPx()
                val gap = 4.dp.toPx()
                val avoid =
                    listOfNotNull(
                        aBox?.inflate(gap),
                        Rect(a, badgeR),
                        Rect(b, badgeR),
                    )
                val placed =
                    obstacleLabelPlace(
                        head = head,
                        foot = o,
                        width = t.size.width.toFloat(),
                        height = t.size.height.toFloat(),
                        side = 9.dp.toPx(),
                        canvas = Size(size.width, plotBottom),
                        avoid = avoid,
                    )
                drawText(t, topLeft = placed)
            }
            for ((p, letter) in listOf(a to "A", b to "B")) {
                drawCircle(Color.White, 11.dp.toPx(), p)
                drawCircle(NAVY, 9.5.dp.toPx(), p)
                val t = measurer.measure(letter, badge)
                drawText(t, topLeft = Offset(p.x - t.size.width / 2, p.y - t.size.height / 2))
            }
            drawText(measurer, "0", Offset(pad, plotBottom + 2.dp.toPx()), axis)
            val len = measurer.measure(fmt.distance(result.lengthM), axis)
            drawText(len, topLeft = Offset(size.width - pad - len.size.width, plotBottom + 2.dp.toPx()))
        }
    }
}

/**
 * Where the obstacle's altitude goes: above its pin as aperçu 14, else beside it towards the middle, then the other
 * side, then under the ground point; the first place inside the canvas that touches none of [avoid] (A's altitude,
 * the A and B badges). With none free, the place that covers them least.
 */
internal fun obstacleLabelPlace(
    head: Offset,
    foot: Offset,
    width: Float,
    height: Float,
    side: Float,
    canvas: Size,
    avoid: List<Rect>,
): Offset {
    val above = head.y - side - height
    val centred = min(max(0f, head.x - width / 2), canvas.width - width)
    val right = head.x + side
    val left = head.x - side - width
    val besideY = max(0f, head.y - height / 2)
    val towardsMiddle = if (head.x < canvas.width / 2) listOf(right, left) else listOf(left, right)
    val candidates =
        buildList {
            add(Offset(centred, above))
            // Above, slid clear of whatever stands there.
            for (r in avoid) {
                add(Offset(r.right, above))
                add(Offset(r.left - width, above))
            }
            for (x in towardsMiddle) add(Offset(x, besideY))
            for (x in towardsMiddle) add(Offset(x, max(0f, above)))
            add(Offset(centred, foot.y + side / 2))
        }

    fun inside(p: Offset) = p.x >= 0f && p.y >= 0f && p.x + width <= canvas.width && p.y + height <= canvas.height

    fun overlap(p: Offset): Float {
        val box = Rect(p, Size(width, height))
        return avoid.sumOf { r ->
            val o = box.intersect(r)
            if (o.width > 0f && o.height > 0f) (o.width * o.height).toDouble() else 0.0
        }.toFloat()
    }

    // None of the usual places: the free place nearest the pin, in steps of half a line.
    fun nearest(): Offset? {
        val step = max(1f, height / 2)
        val xs =
            (listOf(centred, right, left) + avoid.flatMap { listOf(it.right, it.left - width) })
                .map { min(max(0f, it), canvas.width - width) }
        val ys = generateSequence(0f) { it + step }.takeWhile { it + height <= canvas.height }.toList()
        val centre = Offset(head.x - width / 2, head.y - height / 2)
        return xs
            .flatMap { x -> ys.map { y -> Offset(x, y) } }
            .filter { overlap(it) == 0f }
            .minByOrNull { (it - centre).getDistanceSquared() }
    }
    return candidates.firstOrNull { inside(it) && overlap(it) == 0f }
        ?: nearest()
        ?: candidates.filter(::inside).minByOrNull(::overlap)
        ?: Offset(centred, max(0f, besideY))
}
