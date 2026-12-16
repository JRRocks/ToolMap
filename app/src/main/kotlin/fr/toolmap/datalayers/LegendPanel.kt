package fr.toolmap.datalayers

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.LegendKind
import fr.toolmap.core.datalayer.LegendSection
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.datalayer.QuietParams
import fr.toolmap.data.avalanche.RiskBulletins
import fr.toolmap.map.FoldableContent
import fr.toolmap.map.PanelBand
import fr.toolmap.map.PanelFold
import fr.toolmap.ui.theme.toolMap
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

/**
 * What the data on the device says for the legend (dates of the data, whether the network is computed here). Until the
 * data sets are downloaded (P41.12.2 and the following tasks), nothing is known: the network says « Pas encore calculé
 * ici » and the zones have no source line.
 */
data class LegendFacts(
    val antennasDate: LocalDate? = null,
    val arcepDate: LocalDate? = null,
    /** True when the centre of the screen is computed. */
    val networkHere: Boolean = false,
    /** True when an ARCEP map is stored under the centre of the screen: drawn there in the Auto and ARCEP modes. */
    val arcepHere: Boolean = false,
    val quietDate: LocalDate? = null,
    /** The operator of the SIM card: the network shown by default (choice 3 a). */
    val sim: NetworkParams.Operator = NetworkParams.Operator.ALL,
    /** The current month, 1 to 12: the zones shown by default (choice 5 a). */
    val month: Int = LocalDate.now().monthValue,
    /**
     * The bulletin of the massif at the centre of the screen, for the avalanche risk and IGN Pentes « selon le
     * bulletin » (slope spec § 5.12); null outside every massif, as for their banner.
     */
    val riskCentre: RiskBulletins.Centre? = null,
    /** The minimum slope of the risk layer, in degrees (slope spec § 5.6). */
    val minSlope: Int = RiskLayer.DEFAULT_MIN_SLOPE,
    /** The shadow the sun layer draws (relief spec § 13); null while unknown. */
    val sun: SunFacts? = null,
)

/**
 * The shadow of the sun layer « Ombre du soleil » (relief spec § 13): that of [time], now on its step of 5 minutes;
 * [up] false at night, when nothing is drawn (« Soleil couché »); [missing] when the altitudes are missing here, where
 * nothing is drawn either (« Altitudes manquantes ici »).
 */
data class SunFacts(
    val time: LocalTime,
    val up: Boolean = true,
    val missing: Boolean = false,
)

/** What the actions of the sections do (slope spec § 5.12): « Bulletin », « Réessayer » and « Réglages » of the risk. */
data class LegendActions(
    val onBulletin: (massif: Int) -> Unit = {},
    val onRetry: (massif: Int) -> Unit = {},
    val onSettings: () -> Unit = {},
)

/**
 * Whether [section] has something to say: like their banner, the risk says nothing outside every massif, IGN Pentes
 * « selon le bulletin » nothing without a valid bulletin (it keeps its own opacity everywhere).
 */
fun LegendFacts.shows(section: LegendSection): Boolean =
    when (section.kind) {
        LegendKind.RISK -> riskCentre != null
        LegendKind.SLOPES -> riskCentre?.summary != null
        LegendKind.SUN -> sun != null
        LegendKind.NETWORK, LegendKind.QUIET_ZONES -> true
    }

/**
 * The « Légende » panel (spec § 3.6, aperçus 15-legende and 15-legende-sombre, validated on 2026-12-12): at the bottom
 * of the map like « Conditions d'affichage », one section per data layer drawn, from the top of the stack down. It sets
 * nothing: the settings stay in the sheet of each layer.
 */
@Composable
fun LegendPanel(
    sections: List<LegendSection>,
    favoriteName: String?,
    facts: LegendFacts,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    actions: LegendActions = LegendActions(),
    /** Reduced to its band, which keeps its words (question 9 of the test version, answer A). */
    fold: PanelFold? = null,
) {
    val shown = sections.filter(facts::shows)
    val count = pluralStringResource(R.plurals.legend_layers, shown.size, shown.size)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp)),
        color = MaterialTheme.toolMap.panel,
        shadowElevation = 8.dp,
    ) {
        Column {
            PanelBand(
                title = stringResource(R.string.legend_title),
                subtitle = favoriteName?.let { stringResource(R.string.legend_subtitle_favorite, it, count) } ?: count,
                fold = fold,
                close = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close))
                    }
                },
            )
            FoldableContent(fold?.folded == true) {
                Column(
                    Modifier
                        .heightIn(max = MAX_BODY)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    shown.forEachIndexed { index, section ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        LegendSectionView(section, facts, actions)
                    }
                }
            }
        }
    }
}

private val MAX_BODY = 420.dp
private const val HALF = 0.5f
private const val PERCENT = 100f

private val SECTION_PADDING = 12.dp
private val ACTION_GAP = 8.dp
private val TOUCH = 48.dp

/** The words and squares of one data layer. */
private data class SectionText(
    val title: String,
    val entries: List<Pair<Swatch, String>>,
    val source: String?,
)

@Composable
private fun networkText(
    section: LegendSection,
    facts: LegendFacts,
): SectionText {
    val params = section.params
    val title = networkTitle(params, facts.sim)
    val mode = NetworkParams.mode(params)
    // The words of the ARCEP only where its map is drawn: forced without a map here, nothing is drawn (spec § 4.6),
    // and the classes keep the words of the panel « Réseau affiché » (essai du 2026-12-14).
    val arcep = mode != NetworkParams.Mode.CALCULATED && facts.arcepHere
    val words =
        if (arcep) {
            listOf(
                R.string.network_arcep_very_good,
                R.string.network_arcep_good,
                R.string.network_arcep_limited,
                R.string.network_arcep_none,
            )
        } else {
            listOf(
                R.string.network_class_good,
                R.string.network_class_medium,
                R.string.network_class_weak,
                R.string.network_class_none,
            )
        }
    val swatches =
        listOf(
            Swatch.Solid(SwatchColors.NETWORK_GOOD),
            Swatch.Solid(SwatchColors.NETWORK_MEDIUM),
            Swatch.Solid(SwatchColors.NETWORK_WEAK),
            Swatch.Hatched(SwatchColors.NETWORK_NONE, SwatchColors.NETWORK_NONE_HATCH),
        )
    val source =
        when {
            mode == NetworkParams.Mode.ARCEP && !facts.arcepHere -> stringResource(R.string.network_no_arcep)
            !arcep && !facts.networkHere -> stringResource(R.string.network_not_computed)
            arcep && facts.arcepDate != null -> stringResource(R.string.network_source_arcep, date(facts.arcepDate))
            facts.antennasDate != null -> stringResource(R.string.network_source_calculated, date(facts.antennasDate))
            else -> stringResource(R.string.network_not_computed)
        }
    return SectionText(title, swatches.zip(words.map { stringResource(it) }), source)
}

/**
 * « Réseau Free · appels et SMS »: the title of the section of a mobile network layer, which its panel « Réseau affiché »
 * also says once reduced to its band (question 9 of the test version).
 */
@Composable
fun networkTitle(
    params: DataParams,
    sim: NetworkParams.Operator,
): String {
    val use =
        stringResource(
            if (NetworkParams.use(params) == NetworkParams.Use.CALLS) {
                R.string.network_use_calls
            } else {
                R.string.network_use_internet
            },
        )
    val operator = NetworkParams.operatorShown(params, sim)
    return if (operator == NetworkParams.Operator.ALL) {
        stringResource(R.string.legend_network_all_title, use)
    } else {
        stringResource(R.string.legend_network_title, operatorName(operator), use)
    }
}

/**
 * « Zones de quiétude · décembre »: the title of the section of a quiet zones layer, the month chosen or [currentMonth];
 * its panel « Zones affichées » says it too once reduced to its band.
 */
@Composable
fun quietTitle(
    params: DataParams,
    currentMonth: Int,
): String {
    val month = QuietParams.month(params) ?: currentMonth
    val monthName = java.time.Month.of(month).getDisplayName(TextStyle.FULL, Locale.FRENCH)
    return stringResource(R.string.legend_quiet_title, monthName)
}

@Composable
private fun quietText(
    section: LegendSection,
    facts: LegendFacts,
): SectionText =
    SectionText(
        title = quietTitle(section.params, facts.month),
        entries =
            listOf(
                Swatch.Dots to stringResource(R.string.quiet_class_active),
                Swatch.Dashed to stringResource(R.string.quiet_class_off),
                Swatch.Rule to stringResource(R.string.quiet_class_rule),
            ),
        source = facts.quietDate?.let { stringResource(R.string.quiet_source, date(it)) },
    )

@Composable
fun operatorName(operator: NetworkParams.Operator): String =
    stringResource(
        when (operator) {
            NetworkParams.Operator.ORANGE -> R.string.network_op_orange
            NetworkParams.Operator.SFR -> R.string.network_op_sfr
            NetworkParams.Operator.BOUYGUES -> R.string.network_op_bouygues
            NetworkParams.Operator.FREE -> R.string.network_op_free
            NetworkParams.Operator.ALL -> R.string.legend_network_all_short
        },
    )

private val DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRENCH)

/** A date of the data, as the legend writes it: « 03/12/2026 ». */
fun date(day: LocalDate): String = day.format(DATE)

/** One section, by what it shows (spec § 3.6; slope spec § 5.12; relief spec § 13). */
@Composable
private fun LegendSectionView(
    section: LegendSection,
    facts: LegendFacts,
    actions: LegendActions,
) {
    when (section.kind) {
        LegendKind.NETWORK -> {
            TextSection(networkText(section, facts))
        }

        LegendKind.QUIET_ZONES -> {
            TextSection(quietText(section, facts))
        }

        LegendKind.SUN -> {
            facts.sun?.let { SunSection(it) }
        }

        LegendKind.RISK -> {
            facts.riskCentre?.let { RiskSection(it, facts.minSlope, actions) }
        }

        LegendKind.SLOPES -> {
            facts.riskCentre?.summary?.let {
                SlopesSection(it, (section.opacity * PERCENT).roundToInt(), actions)
            }
        }
    }
}

@Composable
private fun TextSection(text: SectionText) {
    LegendSectionFrame(text.title) {
        LegendEntries(text.entries)
        text.source?.let { LegendSource(it) }
    }
}

/**
 * The frame of a section: its title in `titleMedium`, an action at its right in the colour of the actions (« Bulletin
 * »), then its [content], 6 dp apart.
 */
@Composable
internal fun LegendSectionFrame(
    title: String,
    action: String? = null,
    onAction: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val style = MaterialTheme.typography.titleMedium
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    // The title keeps the room of the action and a gap of 8 dp; the action takes no more.
    val room = action?.let { with(density) { measurer.measure(it, style).size.width.toDp() } + ACTION_GAP }
    Box(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = SECTION_PADDING),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, style = style, modifier = room?.let { Modifier.padding(end = it) } ?: Modifier)
            content()
        }
        if (action != null) {
            // The action at the right of the title, in a touch target of 48 dp centred on its first line.
            val line = if (style.lineHeight.isSp) with(density) { style.lineHeight.toDp() } else TOUCH / 2
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 8.dp, y = SECTION_PADDING + line / 2 - TOUCH / 2)
                    .sizeIn(minHeight = TOUCH)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(action, style = style, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

/** The squares of a section and their words, on lines (16 dp between two entries, 8 dp between square and word). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LegendEntries(entries: List<Pair<Swatch, String>>) {
    val dark = MaterialTheme.toolMap.panel.luminance() < HALF
    FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        entries.forEach { (swatch, word) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LegendSwatch(swatch, dark)
                Text(word, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** A line of a section in the words of its entries (« 3 au-dessus de 2200 m, 2 en dessous · surtout NW à E »). */
@Composable
internal fun LegendLine(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium)
}

/** The source line of a section, in `bodySmall` and grey. */
@Composable
internal fun LegendSource(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
