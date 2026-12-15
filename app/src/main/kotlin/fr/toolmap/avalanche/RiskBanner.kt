package fr.toolmap.avalanche

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.avalanche.BannerHiding
import fr.toolmap.core.avalanche.BulletinTargets
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.avalanche.RiskSummary
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.core.terrain.BulletinOpacity
import fr.toolmap.core.terrain.RiskStyle
import fr.toolmap.data.avalanche.RiskBulletins
import fr.toolmap.maps.aspectShort
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.toolMap
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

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
    /** The ✕ at the end of the line of the levels (answer « Pente 35 », b): the banner goes into « Légende ». */
    onHide: (() -> Unit)? = null,
) {
    BannerShell(
        container = MaterialTheme.colorScheme.secondaryContainer,
        title = stringResource(R.string.risk_banner_title, summary.name),
        action = stringResource(R.string.risk_banner_action),
        onAction = onBulletin,
        modifier = modifier,
    ) {
        CasesWithHide(onHide) { LevelCases(summary.levels, Modifier.padding(top = 5.dp, bottom = 4.dp)) }
        BannerLine(levelsLine(summary))
        SourceLine(sourceLine(summary, minSlope))
    }
}

/**
 * The banner under the pills, 8 dp below the third (spec § 5.6, § 5.9): one only, that of the highest visible layer of
 * the stack that has one (aperçu `15-calques-A-modifie`): the risk layer (with a valid bulletin at the centre, or the
 * grey one of an expired bulletin) or IGN Pentes « selon le bulletin » (P41.1.8.4, aperçu `08-ign-bulletin`); nothing
 * outside every massif, nor for IGN Pentes without a valid bulletin.
 */
@Composable
fun BulletinBanner(
    stack: LayerStack,
    centre: RiskBulletins.Centre?,
    minSlope: Int,
    onBulletin: (massif: Int) -> Unit,
    onRetry: (massif: Int) -> Unit,
    modifier: Modifier = Modifier,
    onSettings: () -> Unit = {},
    /** The banners put away by their ✕, and what the ✕ and the level that rises do (answer « Pente 35 », b). */
    hidden: BannersHidden = BannersHidden(),
    onHide: (slopes: Boolean, level: Int?) -> Unit = { _, _ -> },
    onShow: (slopes: Boolean) -> Unit = {},
) {
    val summary = centre?.summary
    // The last layer of the stack is drawn on top.
    val top =
        stack.layers.lastOrNull {
            val slopes = it.bulletinOpacity && it.sourceId == BulletinTargets.IGN_SLOPES
            it.visible && (it.sourceId == RiskLayer.SOURCE_ID || slopes)
        } ?: return
    if (top.sourceId == RiskLayer.SOURCE_ID) {
        val expired = centre?.expired
        val missing = centre?.missing
        when {
            summary != null -> {
                SummaryBanner(summary, hidden.risk, slopes = false, onHide, onShow) { hide ->
                    RiskBanner(summary, minSlope, { onBulletin(summary.massif) }, modifier, hide)
                }
            }

            // P41.1.7.4.4: the newest bulletin kept has expired; its slopes are grey.
            expired != null -> {
                RiskBannerExpired(expired, minSlope, { onRetry(centre.massif) }, modifier)
            }

            // No bulletin at all (answers « Pente 26 » and « Pente 27 », a): why, and what to do.
            missing != null -> {
                RiskBannerMissing(missing, minSlope, { onRetry(centre.massif) }, onSettings, modifier)
            }
        }
    } else if (summary != null) {
        SummaryBanner(summary, hidden.slopes, slopes = true, onHide, onShow) { hide ->
            SlopesBanner(summary, (top.opacity * PERCENT).roundToInt(), { onBulletin(summary.massif) }, modifier, hide)
        }
    }
}

/**
 * A banner with the levels of a bulletin, unless its ✕ put it away ([hiddenAt], [BannerHiding]); a level at the centre
 * above that of the ✕ shows it again, once. The grey banners, without a level, have no ✕ and are always shown.
 */
@Composable
private fun SummaryBanner(
    summary: RiskSummary,
    hiddenAt: Int,
    slopes: Boolean,
    onHide: (slopes: Boolean, level: Int?) -> Unit,
    onShow: (slopes: Boolean) -> Unit,
    banner: @Composable (onHide: () -> Unit) -> Unit,
) {
    val level = summary.levels.maxOrNull()
    if (BannerHiding.reopens(hiddenAt, level)) {
        LaunchedEffect(slopes, hiddenAt, level) { onShow(slopes) }
    }
    if (!BannerHiding.hidden(hiddenAt, level)) banner { onHide(slopes, level) }
}

/**
 * The banner of IGN Pentes « selon le bulletin » (P41.1.8.4, spec § 5.9, aperçu `08-ign-bulletin`): « IGN Pentes ·
 * bulletin Mont-Blanc », the four slope classes of IGN in their colours, the opacities the bulletin gives (the layer
 * keeps its colours: they say the slope), the source, and « Bulletin ».
 */
@Composable
fun SlopesBanner(
    summary: RiskSummary,
    /** The layer's own opacity (%), that of the slopes the bulletin does not mark. */
    opacity: Int,
    onBulletin: () -> Unit,
    modifier: Modifier = Modifier,
    /** The same ✕ as on the banner of the risk layer, with a choice of its own. */
    onHide: (() -> Unit)? = null,
) {
    BannerShell(
        container = MaterialTheme.colorScheme.secondaryContainer,
        title = stringResource(R.string.slopes_banner_title, summary.name),
        action = stringResource(R.string.risk_banner_action),
        onAction = onBulletin,
        modifier = modifier,
    ) {
        CasesWithHide(onHide) { SlopeCases(Modifier.padding(top = 5.dp, bottom = 4.dp)) }
        BannerLine(slopesLine(summary, opacity))
        SourceLine(
            stringResource(
                R.string.slopes_banner_source,
                RISK_DAY.format(summary.issued),
                RISK_TIME.format(summary.issued),
            ),
        )
    }
}

/** The four slope classes of IGN Pentes (aperçu `08-ign-bulletin`): their colours, ringed, in degrees (Q2). */
@Composable
internal fun SlopeCases(modifier: Modifier = Modifier) {
    val labels = stringArrayResource(R.array.slopes_banner_classes)
    val description = stringResource(R.string.slopes_banner_classes_desc, labels.joinToString(", "))
    val shape = RoundedCornerShape(4.dp)
    Row(
        modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        labels.forEachIndexed { k, label ->
            Box(
                Modifier
                    .heightIn(min = 19.dp)
                    .background(SLOPE_CLASSES[k], shape)
                    .border(2.dp, MaterialTheme.colorScheme.onSurface, shape)
                    .padding(horizontal = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    fontSize = 12.5.sp,
                    letterSpacing = 0.sp,
                    // A tight line: 19 dp at the normal text size, taller with larger text, never cut.
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (k >= FIRST_WHITE_CLASS) Color.White else INK,
                )
            }
        }
    }
}

/**
 * « Opacité : 75 % sur les versants NW à E au-dessus de 2200 m (niveau 3), 55 % en dessous ; 30 % ailleurs »: where
 * the bulletin puts each opacity, as `BulletinRaster` draws it.
 */
@Composable
internal fun slopesLine(
    summary: RiskSummary,
    opacity: Int,
): String {
    val aspects =
        if (summary.aspects == 0) {
            stringResource(R.string.slopes_banner_all_aspects)
        } else {
            stringResource(R.string.slopes_banner_aspects, aspectShort(summary.aspects))
        }
    val marked = BulletinOpacity.MARKED
    val split = summary.split
    if (split is RiskSummary.Split.Altitude && split.above != split.below) {
        val altitude = LocalFormats.current.elevation(split.altitude.toDouble())
        val above = split.above > split.below
        return stringResource(
            if (above) R.string.slopes_banner_above else R.string.slopes_banner_below,
            marked,
            aspects,
            altitude,
            if (above) split.above else split.below,
            BulletinOpacity.OTHER,
            opacity,
        )
    }
    return stringResource(R.string.slopes_banner_one, marked, aspects, summary.levels.maxOrNull() ?: 0, opacity)
}

/**
 * The banner without a valid bulletin (P41.1.7.4.4, spec § 5.12, aperçu `06-sans-bulletin`): no level, no case, on the
 * grey of `surfaceVariant`: « Bulletin du 7 déc. expiré », the slopes in grey, « Connectez-vous pour le mettre à
 * jour. » and « Réessayer ».
 */
@Composable
fun RiskBannerExpired(
    issued: LocalDateTime,
    minSlope: Int,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RiskBannerGrey(
        title = stringResource(R.string.risk_banner_expired_title, RISK_DAY.format(issued)),
        line = stringResource(R.string.risk_banner_expired_grey, minSlope),
        source = stringResource(R.string.risk_banner_expired_connect),
        action = stringResource(R.string.risk_banner_retry),
        onAction = onRetry,
        modifier = modifier,
    )
}

/**
 * The grey banners without any bulletin (rapport § 43 and § 48, answers « Pente 26 » and « Pente 27 », a): « Pas de
 * clé Météo-France » with « Réglages », « Pas de bulletin (hors saison) » and « Pas de bulletin valable » (none ever
 * received) with « Réessayer ».
 */
@Composable
fun RiskBannerMissing(
    missing: RiskBulletins.Missing,
    minSlope: Int,
    onRetry: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val noKey = missing == RiskBulletins.Missing.NO_KEY
    RiskBannerGrey(
        title =
            stringResource(
                when (missing) {
                    RiskBulletins.Missing.NO_KEY -> R.string.risk_banner_no_key_title
                    RiskBulletins.Missing.OUT_OF_SEASON -> R.string.risk_banner_season_title
                    RiskBulletins.Missing.NEVER -> R.string.risk_banner_never_title
                },
            ),
        line =
            if (noKey) {
                stringResource(R.string.risk_banner_no_key_grey, minSlope)
            } else {
                stringResource(R.string.risk_banner_expired_grey, minSlope)
            },
        source =
            stringResource(
                when (missing) {
                    RiskBulletins.Missing.NO_KEY -> R.string.risk_banner_no_key_hint
                    RiskBulletins.Missing.OUT_OF_SEASON -> R.string.risk_banner_season_hint
                    RiskBulletins.Missing.NEVER -> R.string.risk_banner_never_hint
                },
            ),
        action = stringResource(if (noKey) R.string.risk_banner_settings else R.string.risk_banner_retry),
        onAction = if (noKey) onSettings else onRetry,
        modifier = modifier,
    )
}

/** The grey banner of the slopes without a level: the expired bulletin, and those without any bulletin. */
@Composable
internal fun RiskBannerGrey(
    title: String,
    line: String,
    source: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BannerShell(
        container = MaterialTheme.colorScheme.surfaceVariant,
        title = title,
        action = action,
        onAction = onAction,
        modifier = modifier,
    ) {
        BannerLine(line)
        SourceLine(source)
    }
}

/** The frame, the title and the action of the banners of the risk layer, at the place of the alert banner. */
@Composable
private fun BannerShell(
    container: Color,
    title: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = container,
        contentColor = colors.onSurface,
        shadowElevation = 1.dp,
    ) {
        Box(Modifier.padding(start = 16.dp, end = 14.dp, top = 9.dp, bottom = 10.dp)) {
            Column {
                Text(
                    title,
                    fontSize = 16.5.sp,
                    letterSpacing = 0.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                    // One line at the normal text size; with larger text the name of the massif goes to a second
                    // line rather than being cut.
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = ACTION_ROOM),
                )
                content()
            }
            // The action at the top right, in a touch target of 48 dp centred on its line.
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = (-13).dp)
                    .sizeIn(minHeight = 48.dp)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    action,
                    fontSize = 16.sp,
                    letterSpacing = 0.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.primary,
                )
            }
        }
    }
}

/**
 * The cases of a banner, with the ✕ that puts it away at the end of their line (aperçu `66-B-ouvert-clair`): 24 dp,
 * centred on the cases, 10 dp from the edge of the banner; its touch area reaches 48 dp without moving the lines.
 */
@Composable
private fun CasesWithHide(
    onHide: (() -> Unit)?,
    cases: @Composable () -> Unit,
) {
    if (onHide == null) {
        cases()
        return
    }
    val description = stringResource(R.string.risk_banner_hide)
    Box(Modifier.fillMaxWidth()) {
        cases()
        Icon(
            Icons.Filled.Close,
            contentDescription = null,
            tint = MaterialTheme.toolMap.onInfo,
            modifier =
                Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = HIDE_OFFSET)
                    .size(24.dp)
                    .clickable(role = Role.Button, onClickLabel = description, onClick = onHide)
                    .semantics { contentDescription = description },
        )
    }
}

/** The second line of a banner: what the map shows. */
@Composable
private fun BannerLine(text: String) {
    Text(
        text,
        fontSize = 14.5.sp,
        letterSpacing = 0.sp,
        lineHeight = 20.sp,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

/** The last line of a banner, in grey: it carries the warning (« Une pente sans couleur n'est pas sûre. »), never cut. */
@Composable
private fun SourceLine(text: String) {
    Text(
        text,
        fontSize = 13.5.sp,
        letterSpacing = 0.sp,
        lineHeight = 18.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 2.dp),
    )
}

/** The five cases of the levels (34 × 19 dp, § 5.10): those of the bulletin full and ringed, the others faded. */
@Composable
internal fun LevelCases(
    present: Set<Int>,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.risk_banner_levels_desc, present.sorted().joinToString(", "))
    Row(
        modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (level in 1..LEVELS) {
            LevelCase(
                level,
                on = level in present,
                Modifier.sizeIn(minWidth = 34.dp, minHeight = 19.dp),
                12.5.sp,
            )
        }
    }
}

/**
 * One case of a level (§ 5.10): full and ringed by the text colour when the bulletin gives it ([on]), faded with a thin
 * edge otherwise; its digit white on 4 and 5. In the banner (34 × 19 dp), the sheet and the full page (30 × 22 dp): sizes
 * at least, a larger text makes the case taller rather than cutting its digit.
 */
@Composable
internal fun LevelCase(
    level: Int,
    on: Boolean,
    modifier: Modifier,
    fontSize: TextUnit,
) {
    val shape = RoundedCornerShape(4.dp)
    val base = Color(0xFF000000.toInt() or RiskStyle.B.colors[level])
    Box(
        modifier
            .background(if (on) base else faded(base), shape)
            .border(if (on) 2.dp else 1.dp, if (on) MaterialTheme.colorScheme.onSurface else DIM_EDGE, shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            level.toString(),
            fontSize = fontSize,
            letterSpacing = 0.sp,
            // A tight line, so that the case keeps its size at the normal text size and grows with larger text.
            lineHeight = fontSize * LINE_RATIO,
            fontWeight = FontWeight.Bold,
            color = if (on && level >= FIRST_WHITE_LEVEL) Color.White else INK,
        )
    }
}

@Composable
internal fun levelsLine(summary: RiskSummary): String {
    val levels = riskLevelsText(summary.split)
    return if (summary.aspects == 0) {
        levels
    } else {
        stringResource(R.string.risk_banner_aspects, levels, aspectShort(summary.aspects))
    }
}

/**
 * « 3 au-dessus de 2200 m, 2 en dessous », « Niveau 2 partout », « 3 au nord, 2 au sud » (answer « Pente 25 », b): the
 * levels of the day in words.
 */
@Composable
internal fun riskLevelsText(split: RiskSummary.Split): String {
    val fmt = LocalFormats.current
    return when (split) {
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
                halfText(split.firstHalf),
                split.second,
                halfText(split.secondHalf),
            )
        }

        is RiskSummary.Split.One -> {
            stringResource(R.string.risk_banner_one, split.level)
        }
    }
}

/** « au nord », « au sud », « à l'est », « à l'ouest »: a half of the compass ([RiskSummary.Split.Halves]). */
@Composable
private fun halfText(half: Char): String =
    stringResource(
        when (half) {
            'N' -> R.string.risk_banner_half_n
            'S' -> R.string.risk_banner_half_s
            'E' -> R.string.risk_banner_half_e
            else -> R.string.risk_banner_half_w
        },
    )

@Composable
internal fun sourceLine(
    summary: RiskSummary,
    minSlope: Int,
): String =
    stringResource(
        R.string.risk_banner_source,
        RISK_DAY.format(summary.issued),
        RISK_TIME.format(summary.issued),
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

/** The ✕ 10 dp from the edge of the banner, whose text stops 14 dp from it (aperçu `66-B-ouvert-clair`). */
private val HIDE_OFFSET = 4.dp
private val INK = Color(0xFF122027)

/** Line height of a digit in its case, from its size. */
private const val LINE_RATIO = 1.2f
private val DIM_EDGE = Color(0x1F000000) // black at 12 %
internal val RISK_DAY = DateTimeFormatter.ofPattern("d MMM", Locale.FRENCH)
internal val RISK_TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.FRENCH)
private const val FADE = 0.62f
private const val PERCENT = 100f

/** The classes of IGN Pentes (aperçu `08-ign-bulletin`): 30-35°, 35-40°, 40-45°, 45° and more. */
private val SLOPE_CLASSES = listOf(Color(0xFFFAE128), Color(0xFFF0A523), Color(0xFFCD2323), Color(0xFFA02878))

/** 40-45° and 45° and more: white digits, as in the aperçu. */
private const val FIRST_WHITE_CLASS = 2
private const val LEVELS = 5

/** Level 4 and 5 of scale B: white digit (#122027 makes 3.27:1 and less there, § 5.10). */
private const val FIRST_WHITE_LEVEL = 4
