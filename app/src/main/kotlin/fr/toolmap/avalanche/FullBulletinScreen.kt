package fr.toolmap.avalanche

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.avalanche.AvalancheSettings
import fr.toolmap.core.avalanche.BulletinPage
import fr.toolmap.core.avalanche.RiskSummary
import fr.toolmap.core.problem.Problems
import fr.toolmap.data.avalanche.RiskBulletins
import fr.toolmap.map.MenuRow
import fr.toolmap.maps.MapsIcons
import fr.toolmap.maps.aspectShort
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.ui.ToolMapTopBar
import fr.toolmap.ui.screenInsets
import fr.toolmap.ui.theme.toolMap

/**
 * The full bulletin (P41.1.7.5.2, spec § 5.6, aperçu `06-bulletin-complet`): a whole page like Réglages, opened by
 * « Bulletin complet » of the sheet; ← goes back to it. The levels, the exposed slopes and the highest of the day, then
 * the texts of the bulletin kept on the phone in the order of its XML (read offline), « Sur meteofrance.com » and the
 * source.
 */
@Composable
fun FullBulletinScreen(
    sheet: RiskBulletins.Sheet,
    onBack: () -> Unit,
    keepDays: Int = AvalancheSettings.KEEP_DAYS,
) {
    val context = LocalContext.current
    val details = sheet.details
    val summary = details.summary
    Scaffold(
        modifier = Modifier.windowInsetsPadding(screenInsets()),
        containerColor = MaterialTheme.toolMap.panel,
        topBar = {
            ToolMapTopBar(
                title = stringResource(R.string.bulletin_sheet_title, RiskSummary.ofMassif(summary.name)),
                subtitle = stringResource(R.string.bulletin_full_subtitle),
                onBack = onBack,
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp)) {
                LevelsLine(summary)
                headLine(sheet)?.let {
                    Text(
                        it,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        letterSpacing = 0.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                val bulletin = sheet.bulletin
                val stability = bulletin?.stabilityText?.ifBlank { bulletin.stabilityTitle }.orEmpty()
                val trend =
                    tomorrowLine(details.tomorrow)?.let { line ->
                        bulletin?.risk?.tomorrow?.let {
                            stringResource(R.string.bulletin_full_trend_date, RISK_DAY.format(it), line)
                        } ?: line
                    }
                Section(stringResource(R.string.bulletin_full_natural), bulletin?.natural.orEmpty())
                Section(stringResource(R.string.bulletin_full_accidental), bulletin?.accidental.orEmpty())
                Section(stringResource(R.string.bulletin_full_stability), stability)
                Section(
                    stringResource(R.string.bulletin_full_snow),
                    snowLine(details.snow)?.replaceFirstChar { it.titlecase() }.orEmpty(),
                )
                Section(stringResource(R.string.bulletin_full_trend), trend.orEmpty())
            }
            HorizontalDivider(Modifier.padding(top = 16.dp))
            MenuRow(
                label = stringResource(R.string.bulletin_full_site),
                icon = SettingsIcons.Public,
                subtitle = stringResource(R.string.bulletin_full_site_sub),
                trailing = {
                    Icon(
                        MapsIcons.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.padding(horizontal = 4.dp).size(24.dp),
                    )
                },
                onClick = { openPage(context, BulletinPage.url(summary.massif)) },
            )
            Text(
                sourceLine(sheet, keepDays),
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            )
        }
    }
}

/** The cases and where they apply, on one line when it fits: « 3 au-dessus de 2200 m   2 en dessous ». */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LevelsLine(summary: RiskSummary) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for ((level, where) in levelRows(summary.split)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LevelCase(level, on = true, Modifier.sizeIn(minWidth = 30.dp, minHeight = 22.dp), 14.sp)
                Text(
                    where,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 0.sp,
                    modifier = Modifier.padding(start = 11.dp),
                )
            }
        }
    }
}

/** A text of the bulletin under its title; nothing when the bulletin leaves it empty. */
@Composable
private fun Section(
    title: String,
    text: String,
) {
    if (text.isBlank()) return
    Column(Modifier.padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            title,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            letterSpacing = 0.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text.trim(), fontSize = 15.sp, lineHeight = 21.sp, letterSpacing = 0.sp)
    }
}

/** « Pentes les plus exposées : NW à E · le plus fort de la journée : 3, l'après-midi ». */
@Composable
private fun headLine(sheet: RiskBulletins.Sheet): String? {
    val details = sheet.details
    val parts = mutableListOf<String>()
    if (details.summary.aspects != 0) {
        parts += stringResource(R.string.bulletin_sheet_exposed, aspectShort(details.summary.aspects))
    }
    val rise = details.dayChanges.firstOrNull { it.afternoon == details.dayHighest || it.morning == details.dayHighest }
    if (rise != null) {
        val moment =
            if (rise.afternoon == details.dayHighest) {
                stringResource(R.string.bulletin_full_afternoon)
            } else {
                stringResource(R.string.bulletin_full_morning)
            }
        parts += stringResource(R.string.bulletin_full_day_highest, details.dayHighest, moment)
    }
    return parts.joinToString(" · ").ifEmpty { null }?.replaceFirstChar { it.titlecase() }
}

@Composable
private fun sourceLine(
    sheet: RiskBulletins.Sheet,
    keepDays: Int,
): String {
    val issued = sheet.details.summary.issued
    val received = sheet.received
    return if (received.toLocalDate() == issued.toLocalDate()) {
        stringResource(
            R.string.bulletin_full_source,
            RISK_DAY.format(issued),
            RISK_TIME.format(issued),
            RISK_TIME.format(received),
            keepDays,
        )
    } else {
        stringResource(
            R.string.bulletin_full_source_later,
            RISK_DAY.format(issued),
            RISK_TIME.format(issued),
            RISK_DAY.format(received),
            RISK_TIME.format(received),
            keepDays,
        )
    }
}

/** The page of Météo-France in the browser; none on the phone opens it: noted, nothing else. */
internal fun openPage(
    context: Context,
    url: String,
) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: ActivityNotFoundException) {
        Problems.expected("avalanche.bulletin.page", e)
    }
}
