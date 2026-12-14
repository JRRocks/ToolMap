package fr.toolmap.avalanche

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.avalanche.BulletinDetails
import fr.toolmap.core.avalanche.RiskSummary
import fr.toolmap.data.avalanche.RiskBulletins
import fr.toolmap.map.BarPanel
import fr.toolmap.map.MenuRow
import fr.toolmap.map.PanelBand
import fr.toolmap.map.PanelChevron
import fr.toolmap.maps.MapsIcons
import fr.toolmap.maps.aspectShort
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.toolMap
import java.time.LocalDateTime
import kotlin.math.cos
import kotlin.math.sin

/**
 * The sheet of a massif's bulletin (P41.1.7.5.1, spec § 5.6, aperçu `06-bulletin`): opened by « Bulletin » of the
 * banner or a tap on a massif, it floats above the bar like the panels of the bar and stops at 370 dp, under the
 * banner. The petrol band (« Bulletin du Mont-Blanc », ←, ✕), the dates, the rose of the exposed slopes and the levels,
 * the day, the snow and tomorrow in words, then « Bulletin complet » and « Mettre à jour ».
 */
@Composable
fun BulletinSheet(
    sheet: RiskBulletins.Sheet,
    maxHeight: Dp,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onFull: () -> Unit,
    onUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val details = sheet.details
    val summary = details.summary
    BarPanel(
        maxHeight = maxHeight,
        modifier = modifier,
        header = {
            PanelBand(
                title = stringResource(R.string.bulletin_sheet_title, RiskSummary.ofMassif(summary.name)),
                subtitle = stringResource(R.string.bulletin_sheet_subtitle),
                leading = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.toolMap.onShell,
                        )
                    }
                },
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close))
                }
            }
        },
    ) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text(
                publishedLine(summary.issued, details.validUntil),
                fontSize = 14.5.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
            Row(
                Modifier.padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AspectRose(details.markedAspects, Modifier.padding(start = 1.dp).size(ROSE))
                Spacer(Modifier.width(17.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for ((level, where) in levelRows(summary.split)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LevelCase(level, on = true, Modifier.sizeIn(minWidth = 30.dp, minHeight = 22.dp), 14.sp)
                            Text(
                                where,
                                fontSize = 17.sp,
                                lineHeight = 22.sp,
                                letterSpacing = 0.sp,
                                modifier = Modifier.padding(start = 11.dp),
                            )
                        }
                    }
                    if (summary.aspects != 0) {
                        Text(
                            stringResource(R.string.bulletin_sheet_exposed, aspectShort(summary.aspects)),
                            fontSize = 14.5.sp,
                            lineHeight = 20.sp,
                            letterSpacing = 0.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
            Column(
                Modifier.padding(top = 17.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                dayLine(details)?.let { Paragraph(stringResource(R.string.bulletin_sheet_day_label), it) }
                snowLine(details.snow)?.let { Paragraph(stringResource(R.string.bulletin_sheet_snow_label), it) }
                tomorrowLine(details.tomorrow)?.let {
                    Paragraph(stringResource(R.string.bulletin_sheet_tomorrow_label), it)
                }
            }
        }
        HorizontalDivider(Modifier.padding(start = 16.dp))
        MenuRow(
            label = stringResource(R.string.bulletin_sheet_full),
            icon = MapsIcons.Article,
            subtitle = stringResource(R.string.bulletin_sheet_full_sub),
            trailing = { PanelChevron() },
            onClick = onFull,
        )
        HorizontalDivider(Modifier.padding(start = 16.dp))
        MenuRow(
            label = stringResource(R.string.bulletin_sheet_update),
            icon = MapsIcons.Download,
            subtitle =
                stringResource(
                    R.string.bulletin_sheet_received,
                    RISK_DAY.format(sheet.received),
                    RISK_TIME.format(sheet.received),
                ),
            onClick = onUpdate,
        )
    }
}

/** A line in words: its [label] in bold (« Neige : »), then the [text]. */
@Composable
private fun Paragraph(
    label: String,
    text: String,
) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
                append(label)
            }
            append(' ')
            append(text)
        },
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 14.5.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp,
    )
}

/**
 * The rose of the exposed slopes: eight sectors, N at the top, those the bulletin marks ([aspects], TerrainMask bits
 * N = 1 … NW = 128) in `primary` with its name in `onPrimary`, the others in the grey of `surfaceVariant`.
 */
@Composable
private fun AspectRose(
    aspects: Int,
    modifier: Modifier,
) {
    // `primary`: the petrol of the bands in the light theme (aperçu), a light teal in the dark one, where the petrol
    // would hardly differ from the grey of the other sectors.
    val marked = MaterialTheme.colorScheme.primary
    val onMarked = MaterialTheme.colorScheme.onPrimary
    val plain = MaterialTheme.colorScheme.surfaceVariant
    val onPlain = MaterialTheme.colorScheme.onSurface
    val gap = MaterialTheme.toolMap.panel
    val measurer = rememberTextMeasurer()
    val names = SECTOR_NAMES
    val description =
        if (aspects == 0) {
            stringResource(R.string.bulletin_sheet_rose_none)
        } else {
            stringResource(R.string.bulletin_sheet_rose_desc, aspectShort(aspects))
        }
    Canvas(modifier.clearAndSetSemantics { contentDescription = description }) {
        val radius = size.minDimension / 2f
        val centre = Offset(size.width / 2f, size.height / 2f)
        for (sector in 0 until SECTORS) {
            val on = aspects and (1 shl sector) != 0
            drawArc(
                color = if (on) marked else plain,
                startAngle = sector * SECTOR_DEGREES - QUARTER - SECTOR_DEGREES / 2f,
                sweepAngle = SECTOR_DEGREES,
                useCenter = true,
                topLeft = centre - Offset(radius, radius),
                size = Size(radius * 2f, radius * 2f),
            )
        }
        for (sector in 0 until SECTORS) {
            val angle = Math.toRadians((sector * SECTOR_DEGREES - QUARTER - SECTOR_DEGREES / 2f).toDouble())
            val edge = centre + Offset((cos(angle) * radius).toFloat(), (sin(angle) * radius).toFloat())
            drawLine(gap, centre, edge, strokeWidth = 1.5.dp.toPx())
        }
        drawCircle(gap, radius * INNER, centre)
        for (sector in 0 until SECTORS) {
            val on = aspects and (1 shl sector) != 0
            val angle = Math.toRadians((sector * SECTOR_DEGREES - QUARTER).toDouble())
            val at = centre + Offset((cos(angle) * radius * LABEL).toFloat(), (sin(angle) * radius * LABEL).toFloat())
            val text =
                measurer.measure(
                    names[sector],
                    TextStyle(
                        color = if (on) onMarked else onPlain,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.sp,
                    ),
                )
            drawText(text, topLeft = at - Offset(text.size.width / 2f, text.size.height / 2f))
        }
    }
}

@Composable
private fun publishedLine(
    issued: LocalDateTime,
    validUntil: LocalDateTime?,
): String =
    if (validUntil == null) {
        stringResource(R.string.bulletin_sheet_published_only, RISK_DAY.format(issued), RISK_TIME.format(issued))
    } else {
        stringResource(
            R.string.bulletin_sheet_published,
            RISK_DAY.format(issued),
            RISK_TIME.format(issued),
            RISK_DAY.format(validUntil),
            RISK_TIME.format(validUntil),
        )
    }

/** The rows of the levels: the case, then where (« au-dessus de 2200 m », « en dessous »). */
@Composable
internal fun levelRows(split: RiskSummary.Split): List<Pair<Int, String>> {
    val fmt = LocalFormats.current
    return when (split) {
        is RiskSummary.Split.Altitude -> {
            listOf(
                split.above to stringResource(R.string.bulletin_sheet_above, fmt.elevation(split.altitude.toDouble())),
                split.below to stringResource(R.string.bulletin_sheet_below),
            )
        }

        is RiskSummary.Split.Halves -> {
            listOf(
                split.first to stringResource(R.string.bulletin_sheet_half, split.firstHalf.toString()),
                split.second to stringResource(R.string.bulletin_sheet_half, split.secondHalf.toString()),
            )
        }

        is RiskSummary.Split.One -> {
            listOf(split.level to stringResource(R.string.bulletin_sheet_everywhere))
        }
    }
}

/** « 2 le matin, 3 l'après-midi au-dessus de 2200 m. La carte montre le plus fort de la journée, 3. » */
@Composable
private fun dayLine(details: BulletinDetails): String? {
    if (details.dayChanges.isEmpty()) return null
    val fmt = LocalFormats.current
    val changes =
        details.dayChanges.map { change ->
            val text = stringResource(R.string.bulletin_sheet_day_change, change.morning, change.afternoon)
            when (val zone = change.zone) {
                is BulletinDetails.Zone.Above -> {
                    stringResource(R.string.bulletin_sheet_day_above, text, fmt.elevation(zone.altitude.toDouble()))
                }

                is BulletinDetails.Zone.Below -> {
                    stringResource(R.string.bulletin_sheet_day_below, text, fmt.elevation(zone.altitude.toDouble()))
                }

                is BulletinDetails.Zone.Half -> {
                    stringResource(R.string.bulletin_sheet_day_half, text, zone.half.toString())
                }

                BulletinDetails.Zone.Everywhere -> {
                    text
                }
            }
        }
    return changes.joinToString(" ; ") + ". " + stringResource(R.string.bulletin_sheet_day_map, details.dayHighest)
}

/** « dès 1400 m au nord, 1800 m au sud. » */
@Composable
internal fun snowLine(snow: BulletinDetails.Snow?): String? {
    snow ?: return null
    val fmt = LocalFormats.current
    val north = snow.north
    val south = snow.south
    return when {
        north != null && south != null && north != south -> {
            stringResource(
                R.string.bulletin_sheet_snow_both,
                fmt.elevation(north.toDouble()),
                fmt.elevation(south.toDouble()),
            )
        }

        north != null && south != null -> {
            stringResource(R.string.bulletin_sheet_snow_same, fmt.elevation(north.toDouble()))
        }

        north != null -> {
            stringResource(R.string.bulletin_sheet_snow_north, fmt.elevation(north.toDouble()))
        }

        south != null -> {
            stringResource(R.string.bulletin_sheet_snow_south, fmt.elevation(south.toDouble()))
        }

        else -> {
            null
        }
    }
}

/** « 3, stable. » */
@Composable
internal fun tomorrowLine(tomorrow: BulletinDetails.Tomorrow?): String? {
    tomorrow ?: return null
    val id =
        when {
            tomorrow.trend > 0 -> R.string.bulletin_sheet_tomorrow_up
            tomorrow.trend < 0 -> R.string.bulletin_sheet_tomorrow_down
            else -> R.string.bulletin_sheet_tomorrow_same
        }
    return stringResource(id, tomorrow.level)
}

private val ROSE = 90.dp
private val SECTOR_NAMES = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
private const val SECTORS = 8
private const val SECTOR_DEGREES = 45f
private const val QUARTER = 90f
private const val INNER = 0.3f
private const val LABEL = 0.68f
