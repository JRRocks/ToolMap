package fr.toolmap.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.weather.ChartSpan
import fr.toolmap.core.weather.PressureCurves
import fr.toolmap.core.weather.TendencyWord
import fr.toolmap.core.weather.WeatherReading
import fr.toolmap.data.weather.WeatherStatus
import fr.toolmap.map.MenuIcons
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.ToolMapTopBar
import fr.toolmap.ui.screenInsets
import fr.toolmap.ui.theme.toolMap
import java.time.ZoneId

/*
 * The « Baromètre » screen (P41.3.5, `docs/specs/barometer-weather.md` § 9.2, previews 06 and 09), opened from the
 * « Pression » row of the positioning panel: the sea-level pressure in large type and its tendency on a pill, « 24 h |
 * 3 jours », the curve, then the last measure, the pressure read and the alert threshold (which opens Réglages ▸
 * Alertes), and the note that a tendency is not a forecast. The sizes are those of the previews (411 × 914 dp).
 */

/**
 * The screen, from [status] (the history of the weather barometer) and the alert threshold [thresholdHpa]; [nowMinute]
 * says which day the last measure is compared with (its time alone when it is of the day).
 */
@Composable
fun BarometerScreen(
    status: WeatherStatus,
    thresholdHpa: Double,
    onBack: () -> Unit,
    onOpenAlerts: () -> Unit,
    zone: ZoneId = ZoneId.systemDefault(),
    nowMinute: Long = System.currentTimeMillis() / MILLIS_PER_MINUTE,
) {
    val fmt = LocalFormats.current
    val scheme = MaterialTheme.colorScheme
    val reading = remember(status.points, thresholdHpa) { WeatherReading.of(status.points, thresholdHpa) }
    var span by rememberSaveable { mutableStateOf(ChartSpan.DAY) }
    val curve = remember(status.points, span, fmt.pressure) { PressureCurves.of(status.points, span, fmt.pressure) }
    Scaffold(
        modifier = Modifier.windowInsetsPadding(screenInsets()),
        topBar = { ToolMapTopBar(title = stringResource(R.string.barometer_title), onBack = onBack) },
        containerColor = MaterialTheme.toolMap.panel,
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
            if (reading == null) NoMeasure() else Figure(reading)
            if (curve != null) {
                SpanChoice(span) { span = it }
                PressureChart(
                    curve = curve,
                    points = status.points,
                    alertMinute = status.lastAlertMinute,
                    thresholdHpa = thresholdHpa,
                    zone = zone,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
            HorizontalDivider(color = scheme.outlineVariant)
            if (reading != null) {
                InfoRow(
                    icon = WeatherIcons.Schedule,
                    title = stringResource(R.string.barometer_last),
                    subtitle = lastMeasureText(PressureCurves.stamp(reading.minute, nowMinute, zone), reading.state),
                )
                val pressure = reading.pressureHpa
                val altitude = reading.altitudeMeters
                if (pressure != null && altitude != null) {
                    InfoRow(
                        icon = MenuIcons.Gauge,
                        title = stringResource(R.string.barometer_measured),
                        subtitle =
                            stringResource(
                                R.string.barometer_measured_at,
                                fmt.pressure(pressure),
                                fmt.elevation(altitude),
                            ),
                    )
                }
            }
            InfoRow(
                icon = WeatherIcons.Bell,
                title = stringResource(R.string.barometer_threshold),
                subtitle = thresholdText(thresholdHpa),
                onClick = onOpenAlerts,
            )
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = scheme.outlineVariant)
            Note()
        }
    }
}

/** « Pression au niveau de la mer », the pressure in large type, and its tendency on a pill (preview 06). */
@Composable
private fun Figure(reading: WeatherReading) {
    val fmt = LocalFormats.current
    val scheme = MaterialTheme.colorScheme
    // Read in one go by TalkBack: « Pression au niveau de la mer, 1010 hPa, −4,4 hPa en 3 h · baisse rapide ».
    Box(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        Text(
            stringResource(R.string.barometer_sea_level),
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp).paddingFromBaseline(top = LABEL_BASELINE),
        )
        Row(Modifier.padding(start = 16.dp)) {
            Text(
                fmt.seaLevelNumber(reading.seaLevelHpa),
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 44.sp, letterSpacing = 0.sp),
                color = scheme.onSurface,
                modifier = Modifier.alignByBaseline().paddingFromBaseline(top = FIGURE_BASELINE),
            )
            Text(
                fmt.pressureSymbol,
                style =
                    MaterialTheme.typography.titleLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = 0.sp,
                    ),
                color = scheme.onSurfaceVariant,
                modifier = Modifier.alignByBaseline().padding(start = 6.dp),
            )
        }
        TendencyPill(reading, Modifier.padding(start = 16.dp, end = 16.dp, top = PILL_TOP))
    }
}

/**
 * « ↘ −4,4 hPa en 3 h · baisse rapide » on the red of the errors when the drop reaches the threshold, the other
 * tendencies on the tiles' colour; « Tendance après 3 h de mesures » before 3 hours of measures.
 */
@Composable
private fun TendencyPill(
    reading: WeatherReading,
    modifier: Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val tendency = reading.tendency
    val background = if (reading.falling) scheme.errorContainer else MaterialTheme.toolMap.tile
    val content = if (reading.falling) scheme.onErrorContainer else scheme.onSurface
    Row(
        modifier
            .heightIn(min = PILL_HEIGHT)
            .background(background, RoundedCornerShape(8.dp))
            .padding(start = 12.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (tendency != null) {
            Icon(trendIcon(tendency.word), contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            if (tendency == null) stringResource(R.string.pressure_tendency_later) else pillText(tendency),
            style = MaterialTheme.typography.titleSmall,
            color = content,
        )
    }
}

private fun trendIcon(word: TendencyWord): ImageVector =
    when (word) {
        TendencyWord.FALLING, TendencyWord.FALLING_FAST -> WeatherIcons.TrendingDown
        TendencyWord.RISING, TendencyWord.RISING_FAST -> WeatherIcons.TrendingUp
        TendencyWord.STABLE -> WeatherIcons.TrendingFlat
    }

/** Before the first measure: the place of the figure says so, and there is no curve to draw. */
@Composable
private fun NoMeasure() {
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
        Text(
            stringResource(R.string.barometer_sea_level),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.paddingFromBaseline(top = LABEL_BASELINE),
        )
        Text(
            stringResource(R.string.pressure_none),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.paddingFromBaseline(top = 32.dp),
        )
    }
}

/** « 24 h | 3 jours »: segmented buttons of 40 dp, as « La carte suit », without the tick. */
@Composable
private fun SpanChoice(
    span: ChartSpan,
    onSelect: (ChartSpan) -> Unit,
) {
    val spans =
        listOf(
            ChartSpan.DAY to R.string.barometer_span_day,
            ChartSpan.THREE_DAYS to R.string.barometer_span_three_days,
        )
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
        spans.forEachIndexed { index, (choice, label) ->
            SegmentedButton(
                selected = choice == span,
                onClick = { onSelect(choice) },
                shape = SegmentedButtonDefaults.itemShape(index, spans.size),
                icon = {},
                label = { Text(stringResource(label), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
        }
    }
}

/** A row of 64 dp: an icon, a title and its value; a chevron when it opens another screen. */
@Composable
private fun InfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = ROW_HEIGHT)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
        Column(Modifier.weight(1f).padding(start = 16.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        }
        if (onClick != null) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
            )
        }
    }
}

/** « Une tendance, pas une prévision… », after a line. */
@Composable
private fun Note() {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 28.dp, bottom = 24.dp)) {
        Icon(
            WeatherIcons.Info,
            contentDescription = null,
            tint = color,
            modifier = Modifier.padding(top = 16.dp).size(20.dp),
        )
        Text(
            stringResource(R.string.barometer_note),
            style = MaterialTheme.typography.bodyMedium,
            color = color,
            modifier = Modifier.padding(start = 12.dp).paddingFromBaseline(top = 30.dp),
        )
    }
}

private val LABEL_BASELINE = 32.dp
private val FIGURE_BASELINE = 80.dp
private val PILL_TOP = 94.dp
private val PILL_HEIGHT = 32.dp
private val ROW_HEIGHT = 64.dp
private const val MILLIS_PER_MINUTE = 60_000L
