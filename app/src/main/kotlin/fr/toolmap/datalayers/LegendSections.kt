package fr.toolmap.datalayers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.avalanche.LevelCases
import fr.toolmap.avalanche.RISK_DAY
import fr.toolmap.avalanche.RISK_TIME
import fr.toolmap.avalanche.SlopeCases
import fr.toolmap.avalanche.levelsLine
import fr.toolmap.avalanche.slopesLine
import fr.toolmap.avalanche.sourceLine
import fr.toolmap.core.avalanche.MassifNames
import fr.toolmap.core.avalanche.RiskSummary
import fr.toolmap.data.avalanche.RiskBulletins
import fr.toolmap.data.relief.ReliefTiles
import fr.toolmap.ui.theme.toolMap
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * « Ombre du soleil » (layers spec § 3.6, relief spec § 13, aperçu `15-legende`): « Ombre du relief à 13:00 » and « Soleil
 * de face » on one line; at night « Soleil couché » alone; without altitudes « Altitudes manquantes ici ».
 */
@Composable
internal fun SunSection(sun: SunFacts) {
    LegendSectionFrame(stringResource(R.string.legend_sun_title)) {
        when {
            !sun.up -> {
                LegendLine(stringResource(R.string.relief_sun_down))
            }

            sun.missing -> {
                LegendLine(stringResource(R.string.legend_sun_missing))
            }

            else -> {
                LegendEntries(
                    listOf(
                        Swatch.Solid(SwatchColors.SUN_SHADOW) to
                            stringResource(R.string.legend_sun_shadow, SUN_TIME.format(sun.time)),
                        Swatch.Solid(SwatchColors.SUN_AHEAD) to stringResource(R.string.relief_legend_sun),
                    ),
                )
            }
        }
    }
}

/**
 * « Risque d'avalanche · Mont-Blanc » (slope spec § 5.12, aperçu `15-legende`): the lines of the banner of the risk,
 * which gives way to this section while the « Légende » pill is on screen (choice 19 a), and its action « Bulletin »;
 * without a valid bulletin, the grey entry and the lines of the grey banner, and its action.
 */
@Composable
internal fun RiskSection(
    centre: RiskBulletins.Centre,
    minSlope: Int,
    actions: LegendActions,
) {
    val summary = centre.summary
    if (summary != null) {
        LegendSectionFrame(
            title = stringResource(R.string.risk_banner_title, summary.name),
            action = stringResource(R.string.risk_banner_action),
            onAction = { actions.onBulletin(summary.massif) },
        ) {
            LevelCases(summary.levels)
            LegendLine(levelsLine(summary))
            LegendSource(sourceLine(summary, minSlope))
        }
        return
    }
    val grey = greyLines(centre, minSlope) ?: return
    val name = MassifNames.of(centre.massif)
    LegendSectionFrame(
        title =
            name?.let { stringResource(R.string.risk_banner_title, it) } ?: stringResource(R.string.risk_intro_title),
        action = stringResource(if (grey.settings) R.string.risk_banner_settings else R.string.risk_banner_retry),
        onAction = { if (grey.settings) actions.onSettings() else actions.onRetry(centre.massif) },
    ) {
        LegendLine(grey.title)
        GreyEntry(grey.line)
        LegendSource(grey.hint)
    }
}

/**
 * IGN Pentes « selon le bulletin » (slope spec § 5.9, § 5.12, answer « Pente 21 » a): as the risk, the lines of its
 * banner, the four slope classes of IGN, the opacities the bulletin gives, the source, and « Bulletin ».
 */
@Composable
internal fun SlopesSection(
    summary: RiskSummary,
    /** The layer's own opacity (%), that of the slopes the bulletin does not mark. */
    opacity: Int,
    actions: LegendActions,
) {
    LegendSectionFrame(
        title = stringResource(R.string.slopes_banner_title, summary.name),
        action = stringResource(R.string.risk_banner_action),
        onAction = { actions.onBulletin(summary.massif) },
    ) {
        SlopeCases()
        LegendLine(slopesLine(summary, opacity))
        LegendSource(
            stringResource(
                R.string.slopes_banner_source,
                RISK_DAY.format(summary.issued),
                RISK_TIME.format(summary.issued),
            ),
        )
    }
}

/** The lines of a grey banner of the risk (slope spec § 5.12), and whether its action opens the settings. */
private data class GreyLines(
    val title: String,
    val line: String,
    val hint: String,
    val settings: Boolean,
)

/** The texts of `RiskBannerExpired` and `RiskBannerMissing`, in the same cases. */
@Composable
private fun greyLines(
    centre: RiskBulletins.Centre,
    minSlope: Int,
): GreyLines? {
    val expired = centre.expired
    if (expired != null) {
        return GreyLines(
            title = stringResource(R.string.risk_banner_expired_title, RISK_DAY.format(expired)),
            line = stringResource(R.string.risk_banner_expired_grey, minSlope),
            hint = stringResource(R.string.risk_banner_expired_connect),
            settings = false,
        )
    }
    return when (centre.missing) {
        RiskBulletins.Missing.NO_KEY -> {
            GreyLines(
                title = stringResource(R.string.risk_banner_no_key_title),
                line = stringResource(R.string.risk_banner_no_key_grey, minSlope),
                hint = stringResource(R.string.risk_banner_no_key_hint),
                settings = true,
            )
        }

        RiskBulletins.Missing.OUT_OF_SEASON -> {
            GreyLines(
                title = stringResource(R.string.risk_banner_season_title),
                line = stringResource(R.string.risk_banner_expired_grey, minSlope),
                hint = stringResource(R.string.risk_banner_season_hint),
                settings = false,
            )
        }

        RiskBulletins.Missing.NEVER -> {
            GreyLines(
                title = stringResource(R.string.risk_banner_never_title),
                line = stringResource(R.string.risk_banner_expired_grey, minSlope),
                hint = stringResource(R.string.risk_banner_never_hint),
                settings = false,
            )
        }

        null -> {
            null
        }
    }
}

/** The single grey entry of the slopes without a valid bulletin: its square on the first line of its words. */
@Composable
private fun GreyEntry(text: String) {
    val dark = MaterialTheme.toolMap.panel.luminance() < HALF_LUMINANCE
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LegendSwatch(Swatch.Solid(SwatchColors.RISK_GREY), dark, Modifier.padding(top = 2.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

/**
 * The shadow of the sun layer while [shown]: that of now, on its step of 5 minutes, seen from ([lat], [lon]), the
 * centre of the map (relief spec § 13), again at each step. [missingHere]: the shadow tile at the centre was left
 * undrawn for want of elevations (`ReliefTiles.missingAt`), « Altitudes manquantes ici ».
 */
@Composable
internal fun rememberSunFacts(
    shown: Boolean,
    lat: Double,
    lon: Double,
    missingHere: Boolean = false,
): SunFacts? {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(shown) {
        while (shown) {
            delay(ReliefTiles.STEP_MS - Math.floorMod(System.currentTimeMillis(), ReliefTiles.STEP_MS))
            now = System.currentTimeMillis()
        }
    }
    return if (shown) sunFacts(now, lat, lon).copy(missing = missingHere) else null
}

/**
 * The query of the shadow of « now » that the sun layer « Ombre du soleil » draws while [shown] (relief spec § 13,
 * `ReliefTiles.nowQuery`): the sun of the current step of 5 minutes, seen from ([lat], [lon]), the centre of the map
 * when the step began or the layer came on; read again at each step, with the timer of [rememberSunFacts], not at
 * each move of the map, which would ask for all its tiles again. `null` at night, or while not [shown].
 */
@Composable
internal fun rememberSunQuery(
    shown: Boolean,
    lat: Double,
    lon: Double,
    clock: () -> Long = System::currentTimeMillis,
): String? {
    // Read when the layer comes on, in the same composition: the layer may come on long after the map was opened, and
    // a shadow of then, even for one frame, would have all its tiles computed for nothing.
    var now by remember(shown) { mutableLongStateOf(clock()) }
    LaunchedEffect(shown) {
        while (shown) {
            delay(ReliefTiles.STEP_MS - Math.floorMod(clock(), ReliefTiles.STEP_MS))
            now = clock()
        }
    }
    val step = Math.floorDiv(now, ReliefTiles.STEP_MS)
    return remember(shown, step) { if (shown) ReliefTiles.nowQuery(now, lat, lon) else null }
}

/** The shadow of the sun layer at [epochMs], seen from ([lat], [lon]): its time on the 5-minute step, the sun up. */
internal fun sunFacts(
    epochMs: Long,
    lat: Double,
    lon: Double,
): SunFacts {
    val step = Math.floorDiv(epochMs, ReliefTiles.STEP_MS) * ReliefTiles.STEP_MS
    return SunFacts(
        time = Instant.ofEpochMilli(step).atZone(ZoneId.systemDefault()).toLocalTime(),
        up = ReliefTiles.sunAt(epochMs, lat, lon).isUp,
    )
}

/** « 13:00 »: the time of the shadow. */
private val SUN_TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.FRENCH)
private const val HALF_LUMINANCE = 0.5f
