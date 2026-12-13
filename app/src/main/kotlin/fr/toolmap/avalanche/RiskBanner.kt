package fr.toolmap.avalanche

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.avalanche.RiskSummary
import fr.toolmap.core.terrain.RiskStyle
import fr.toolmap.maps.aspectShort
import fr.toolmap.ui.LocalFormats
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The banner of the risk layer under the three pills (P41.1.7.4.3, spec § 5.6 and § 5.12, aperçu `05-B-couleurs`), at
 * the place and in the style of the alert banner: « Risque d'avalanche · Mont-Blanc », the levels 1 to 5 (those of
 * the bulletin ringed), the levels of the day, the source and the minimum slope, and « Bulletin ». Its colours are
 * those of the theme (aperçus `20-sombre`, `20-nuit`).
 */
@Composable
fun RiskBanner(
    summary: RiskSummary,
    minSlope: Int,
    onBulletin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.secondaryContainer,
        contentColor = colors.onSurface,
        shadowElevation = 1.dp,
    ) {
        Box(Modifier.padding(start = 16.dp, end = 14.dp, top = 9.dp, bottom = 10.dp)) {
            Column {
                Text(
                    stringResource(R.string.risk_banner_title, summary.name),
                    fontSize = 16.5.sp,
                    letterSpacing = 0.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = ACTION_ROOM),
                )
                LevelCases(summary.levels, Modifier.padding(top = 5.dp, bottom = 4.dp))
                Text(
                    levelsLine(summary),
                    fontSize = 14.5.sp,
                    letterSpacing = 0.sp,
                    lineHeight = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    sourceLine(summary, minSlope),
                    fontSize = 13.5.sp,
                    letterSpacing = 0.sp,
                    lineHeight = 18.sp,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            // « Bulletin » at the top right, in a touch target of 48 dp centred on its line.
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = (-13).dp)
                    .sizeIn(minHeight = 48.dp)
                    .clickable(role = Role.Button, onClick = onBulletin)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(R.string.risk_banner_action),
                    fontSize = 16.sp,
                    letterSpacing = 0.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.primary,
                )
            }
        }
    }
}

/** The five cases of the levels (34 × 19 dp, § 5.10): those of the bulletin full and ringed, the others faded. */
@Composable
internal fun LevelCases(
    present: Set<Int>,
    modifier: Modifier = Modifier,
) {
    val ring = MaterialTheme.colorScheme.onSurface
    val description = stringResource(R.string.risk_banner_levels_desc, present.sorted().joinToString(", "))
    Row(
        modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (level in 1..LEVELS) {
            val on = level in present
            val shape = RoundedCornerShape(4.dp)
            val base = Color(0xFF000000.toInt() or RiskStyle.B.colors[level])
            Box(
                Modifier
                    .size(34.dp, 19.dp)
                    .background(if (on) base else faded(base), shape)
                    .border(if (on) 2.dp else 1.dp, if (on) ring else DIM_EDGE, shape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    level.toString(),
                    fontSize = 12.5.sp,
                    letterSpacing = 0.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (on && level >= FIRST_WHITE_LEVEL) Color.White else INK,
                )
            }
        }
    }
}

@Composable
private fun levelsLine(summary: RiskSummary): String {
    val fmt = LocalFormats.current
    val levels =
        when (val split = summary.split) {
            is RiskSummary.Split.Altitude -> {
                stringResource(
                    R.string.risk_banner_altitude,
                    split.above,
                    fmt.elevation(split.altitude.toDouble()),
                    split.below,
                )
            }

            is RiskSummary.Split.Halves -> {
                stringResource(
                    R.string.risk_banner_halves,
                    split.first,
                    split.firstHalf.toString(),
                    split.second,
                    split.secondHalf.toString(),
                )
            }

            is RiskSummary.Split.One -> {
                stringResource(R.string.risk_banner_one, split.level)
            }
        }
    return if (summary.aspects == 0) {
        levels
    } else {
        stringResource(R.string.risk_banner_aspects, levels, aspectShort(summary.aspects))
    }
}

@Composable
private fun sourceLine(
    summary: RiskSummary,
    minSlope: Int,
): String =
    stringResource(
        R.string.risk_banner_source,
        DAY.format(summary.issued),
        TIME.format(summary.issued),
        minSlope,
    )

/** A level absent from the bulletin: its colour mixed with 62 % of white (§ 5.10). */
private fun faded(color: Color): Color =
    Color(
        red = color.red + (1f - color.red) * FADE,
        green = color.green + (1f - color.green) * FADE,
        blue = color.blue + (1f - color.blue) * FADE,
    )

private val ACTION_ROOM = 80.dp
private val INK = Color(0xFF122027)
private val DIM_EDGE = Color(0x1F000000) // black at 12 %
private val DAY = DateTimeFormatter.ofPattern("d MMM", Locale.FRENCH)
private val TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.FRENCH)
private const val FADE = 0.62f
private const val LEVELS = 5

/** Level 4 and 5 of scale B: white digit (#122027 makes 3.27:1 and less there, § 5.10). */
private const val FIRST_WHITE_LEVEL = 4
