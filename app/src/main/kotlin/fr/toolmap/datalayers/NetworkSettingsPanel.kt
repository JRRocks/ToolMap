package fr.toolmap.datalayers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.map.FoldableContent
import fr.toolmap.map.PanelBand
import fr.toolmap.map.PanelFold
import fr.toolmap.ui.theme.DropdownMenu
import fr.toolmap.ui.theme.Switch
import fr.toolmap.ui.theme.toolMap
import java.time.LocalDate

/** What the network layer has at the centre of the screen (spec § 4.1), as the panel and the sheet say it. */
data class NetworkFacts(
    /** Levels are computed for the tile under the centre. */
    val computedHere: Boolean = false,
    /** An ARCEP map is stored for the tile under the centre. */
    val arcepHere: Boolean = false,
    /** Date of the ANFR file the levels were computed from (or of the file on the device). */
    val antennasDate: LocalDate? = null,
    /** End of the quarter of the ARCEP maps on the device. */
    val arcepDate: LocalDate? = null,
) {
    /** What is drawn at the centre in [mode]: from the ARCEP map, computed, or nothing. */
    fun shownHere(mode: NetworkParams.Mode): Shown =
        when (mode) {
            NetworkParams.Mode.ARCEP -> {
                if (arcepHere) Shown.ARCEP else Shown.NOTHING
            }

            NetworkParams.Mode.CALCULATED -> {
                if (computedHere) Shown.CALCULATED else Shown.NOTHING
            }

            NetworkParams.Mode.AUTO -> {
                when {
                    arcepHere -> Shown.ARCEP
                    computedHere -> Shown.CALCULATED
                    else -> Shown.NOTHING
                }
            }
        }

    enum class Shown { ARCEP, CALCULATED, NOTHING }
}

/**
 * « Réseau affiché » of a mobile network layer (P41.12.5, spec § 4.6; aperçus 04-reseau-affiche and
 * 04-reseau-operateur, validated): at the bottom of the map like « Conditions d'affichage »: the mode (Auto by default,
 * choice 14 a, and under it what is shown here), the operator (that of the SIM card by default, choice 3 a), the use,
 * the antennas on the map, the legend and the source. The map stays visible above.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NetworkSettingsPanel(
    params: DataParams,
    sim: NetworkParams.Operator,
    facts: NetworkFacts,
    onParams: (DataParams) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    /** « Pas de carte de l'ARCEP ici » and « Télécharger », above the source (aperçu 04-reseau-affiche-arcep). */
    arcepNotice: (@Composable () -> Unit)? = null,
    /** Reduced to its band, which says what is shown, as the legend's title (question 9 of the test version). */
    fold: PanelFold? = null,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val mode = NetworkParams.mode(params)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp)),
        color = MaterialTheme.toolMap.panel,
        shadowElevation = 8.dp,
    ) {
        Column {
            PanelBand(
                title = stringResource(R.string.network_settings_title),
                subtitle = stringResource(R.string.network_settings_subtitle),
                fold = fold?.copy(subtitle = networkTitle(params, sim)),
                close = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close))
                    }
                },
            )
            FoldableContent(fold?.folded == true) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Label(R.string.network_settings_mode)
                    Segments(
                        listOf(
                            NetworkParams.Mode.AUTO to stringResource(R.string.network_mode_auto),
                            NetworkParams.Mode.CALCULATED to stringResource(R.string.network_mode_calculated),
                            NetworkParams.Mode.ARCEP to stringResource(R.string.network_mode_arcep),
                        ),
                        mode,
                    ) {
                        onParams(
                            params.with(
                                NetworkParams.MODE,
                                it.key.takeIf { _ ->
                                    it != NetworkParams.Mode.AUTO
                                },
                            ),
                        )
                    }
                    if (mode == NetworkParams.Mode.AUTO) {
                        Text(hereText(facts), style = MaterialTheme.typography.bodySmall, color = muted)
                    }
                    Label(R.string.network_settings_operator, top = 6)
                    OperatorChoice(NetworkParams.operator(params), sim) { chosen ->
                        // The operator of the SIM card is the default: it follows the card, not an operator kept.
                        onParams(params.with(NetworkParams.OPERATOR, chosen?.takeIf { it != sim }?.key))
                    }
                    Label(R.string.network_settings_use, top = 6)
                    Segments(
                        listOf(
                            NetworkParams.Use.CALLS to stringResource(R.string.network_settings_calls),
                            NetworkParams.Use.INTERNET to stringResource(R.string.network_settings_internet),
                        ),
                        NetworkParams.use(params),
                    ) { onParams(params.with(NetworkParams.USE, it.key.takeIf { _ -> it != NetworkParams.Use.CALLS })) }
                    AntennasRow(params, mode, onParams)
                    LegendRow(arcep = facts.shownHere(mode) == NetworkFacts.Shown.ARCEP)
                    if (arcepNotice != null && mode == NetworkParams.Mode.ARCEP) {
                        Box(Modifier.padding(top = 8.dp)) { arcepNotice() }
                    }
                    sourceText(mode, facts)?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = muted,
                            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Label(
    text: Int,
    top: Int = 0,
) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = top.dp),
    )
}

@Composable
private fun <T> Segments(
    choices: List<Pair<T, String>>,
    selected: T,
    onChoose: (T) -> Unit,
) {
    // The segments keep one height when one of them goes on two lines.
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        choices.forEachIndexed { index, (value, label) ->
            SegmentedButton(
                selected = value == selected,
                onClick = { onChoose(value) },
                shape = SegmentedButtonDefaults.itemShape(index, choices.size),
                modifier = Modifier.fillMaxHeight(),
                icon = {},
            ) {
                // On two lines rather than cut when the text of the phone is larger (« Carte ARCEP » at 130 %).
                Text(label, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            }
        }
    }
}

/** The operator: « Free · votre carte SIM » first, then the others and « Tous les réseaux » (aperçu 04-reseau-operateur). */
@Composable
private fun OperatorChoice(
    chosen: NetworkParams.Operator?,
    sim: NetworkParams.Operator,
    onChoose: (NetworkParams.Operator?) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val shown = chosen ?: sim
    val order = listOf(sim) + NetworkParams.Operator.entries.filter { it != sim }
    Box {
        OutlinedButton(
            onClick = { open = true },
            modifier = Modifier.height(OPERATOR_HEIGHT),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(start = 10.dp, end = 4.dp, top = 0.dp, bottom = 0.dp),
            // Black text in semi-bold and a sharp edge (aperçu 04-reseau-affiche).
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
            border = BorderStroke(1.dp, OPERATOR_EDGE),
        ) {
            Icon(DataLayerIcons.SimCard, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
                operatorLabel(shown, sim),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            order.forEach { operator ->
                DropdownMenuItem(
                    text = {
                        Text(
                            operatorLabel(operator, sim),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (operator == shown) FontWeight.Bold else null,
                        )
                    },
                    leadingIcon = {
                        if (operator == shown) {
                            Icon(Icons.Filled.Check, contentDescription = null)
                        } else {
                            Box(Modifier.width(24.dp))
                        }
                    },
                    onClick = {
                        open = false
                        onChoose(operator)
                    },
                )
            }
        }
    }
}

@Composable
private fun operatorLabel(
    operator: NetworkParams.Operator,
    sim: NetworkParams.Operator,
): String {
    val name =
        if (operator == NetworkParams.Operator.ALL) {
            stringResource(R.string.network_op_all)
        } else {
            operatorName(operator)
        }
    return if (operator == sim && sim != NetworkParams.Operator.ALL) {
        stringResource(R.string.network_operator_sim, name)
    } else {
        name
    }
}

/** « Antennes sur la carte · À partir du zoom 13 »: hidden in the ARCEP mode (spec § 4.7). */
@Composable
private fun AntennasRow(
    params: DataParams,
    mode: NetworkParams.Mode,
    onParams: (DataParams) -> Unit,
) {
    val enabled = mode != NetworkParams.Mode.ARCEP
    val on = NetworkParams.antennas(params)
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(
                value = on,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = { onParams(params.with(NetworkParams.ANTENNAS, if (it) null else "0")) },
            ).padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // A gap before the switch, also with a larger text (essai de la version d'essai, 2026-12-14).
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(stringResource(R.string.network_settings_antennas), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.network_settings_antennas_zoom),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // The row takes the touch: the switch only shows the state.
        Switch(checked = on, onCheckedChange = null, enabled = enabled)
    }
}

/** The four classes, with the words of the ARCEP when its map is shown here (spec § 4.5). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LegendRow(arcep: Boolean) {
    val dark = MaterialTheme.toolMap.panel.luminance() < HALF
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
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(top = 4.dp),
    ) {
        swatches.zip(words).forEach { (swatch, word) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LegendSwatch(swatch, dark)
                Text(stringResource(word), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** « Ici : calculé, pas de carte de l'ARCEP enregistrée » or « Ici : carte de l'ARCEP du 30/06/2026 » (spec § 4.1). */
@Composable
private fun hereText(facts: NetworkFacts): String =
    when (facts.shownHere(NetworkParams.Mode.AUTO)) {
        NetworkFacts.Shown.ARCEP -> {
            facts.arcepDate?.let { stringResource(R.string.network_here_arcep, date(it)) }
                ?: stringResource(R.string.network_here_arcep_undated)
        }

        NetworkFacts.Shown.CALCULATED -> {
            stringResource(R.string.network_here_calculated)
        }

        NetworkFacts.Shown.NOTHING -> {
            stringResource(R.string.network_here_nothing)
        }
    }

@Composable
private fun sourceText(
    mode: NetworkParams.Mode,
    facts: NetworkFacts,
): String? =
    when (facts.shownHere(mode)) {
        NetworkFacts.Shown.ARCEP -> {
            facts.arcepDate?.let { stringResource(R.string.network_source_arcep, date(it)) }
        }

        NetworkFacts.Shown.CALCULATED,
        NetworkFacts.Shown.NOTHING,
        -> {
            if (mode == NetworkParams.Mode.ARCEP) {
                // The source under « Télécharger » (aperçu 04-reseau-affiche-arcep), once the index is on the device.
                facts.arcepDate?.let { stringResource(R.string.network_source_arcep, date(it)) }
            } else {
                facts.antennasDate?.let { stringResource(R.string.network_settings_source, date(it)) }
            }
        }
    }

/**
 * « Auto · calculé ici · Free · appels et SMS », then « Antennes ANFR du 03/12/2026 »: the line « Réseau affiché » of
 * the sheet of the layer (aperçu 04-fiche-reseau-A).
 */
@Composable
fun networkSummary(
    params: DataParams,
    sim: NetworkParams.Operator,
    facts: NetworkFacts,
    /** Without the date of the antennas: too old, it is said apart, in red (spec § 6). */
    withDate: Boolean = true,
): String {
    val mode = NetworkParams.mode(params)
    val modeWord =
        stringResource(
            when (mode) {
                NetworkParams.Mode.AUTO -> R.string.network_mode_auto
                NetworkParams.Mode.CALCULATED -> R.string.network_mode_calculated
                NetworkParams.Mode.ARCEP -> R.string.network_mode_arcep
            },
        )
    val here =
        stringResource(
            when (facts.shownHere(mode)) {
                NetworkFacts.Shown.ARCEP -> {
                    R.string.network_summary_arcep_here
                }

                NetworkFacts.Shown.CALCULATED -> {
                    R.string.network_summary_calculated_here
                }

                NetworkFacts.Shown.NOTHING -> {
                    if (mode == NetworkParams.Mode.ARCEP) {
                        R.string.network_summary_no_arcep_here
                    } else {
                        R.string.network_summary_not_calculated_here
                    }
                }
            },
        )
    val operator = NetworkParams.operatorShown(params, sim)
    val use =
        stringResource(
            if (NetworkParams.use(params) == NetworkParams.Use.CALLS) {
                R.string.network_use_calls
            } else {
                R.string.network_use_internet
            },
        )
    val first = listOf(modeWord, here, operatorName(operator), use).joinToString(" · ")
    return facts.antennasDate?.takeIf { withDate }?.let {
        first + "\n" + stringResource(R.string.network_summary_antennas, date(it))
    } ?: first
}

private const val HALF = 0.5f
private val OPERATOR_HEIGHT = 32.dp

/** The edge of the operator button: the grey of aperçu 04-reseau-affiche, a little darker for 3 : 1 (choice Couches 30 b). */
private val OPERATOR_EDGE = Color(0xFF8B969A)
