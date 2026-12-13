package fr.toolmap.draw

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.share.alertColors
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.TextButton
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * The quiet zones of the route (P41.13.4, spec `calques-donnees.md` § 5.4), under « Suivre les chemins »: the sand card
 * of the alerts of the sharing page (aperçus 09-itineraire-A and 09-itineraire-A-evite). « Éviter » only while the
 * route follows the ways, since only BRouter can go round a zone.
 */
@Composable
fun RouteQuietCard(
    quiet: RouteQuiet,
    routing: Boolean,
    onAvoid: () -> Unit,
    onShow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = alertColors(now = false)
    val title: String
    val lines = ArrayList<String>()
    var avoid = false
    when {
        quiet.crossed.isNotEmpty() -> {
            title = pluralStringResource(R.plurals.route_quiet_crosses, quiet.crossed.size, quiet.crossed.size)
            lines += passes(quiet.crossed)
            avoid = routing
        }

        quiet.stillCrossed.isNotEmpty() -> {
            title =
                pluralStringResource(R.plurals.route_quiet_crosses, quiet.stillCrossed.size, quiet.stillCrossed.size)
            lines += stringResource(R.string.route_quiet_no_other_way, passes(quiet.stillCrossed))
        }

        quiet.avoided.isNotEmpty() -> {
            title = pluralStringResource(R.plurals.route_quiet_avoids, quiet.avoided.size, quiet.avoided.size)
            lines += detour(quiet)
        }

        else -> {
            val n = quiet.rules.size
            title = pluralStringResource(R.plurals.route_quiet_rules, n, n)
            lines += pluralStringResource(R.plurals.route_quiet_rules_text, n, meters(quiet.rules.sumOf { it.meters }))
        }
    }
    // A regulated area crossed besides zones of species: one line more, without « Éviter ».
    if (quiet.rules.isNotEmpty() &&
        (quiet.crossed.isNotEmpty() || quiet.stillCrossed.isNotEmpty() || quiet.avoided.isNotEmpty())
    ) {
        val n = quiet.rules.size
        lines += pluralStringResource(R.plurals.route_quiet_rules_also, n, n, meters(quiet.rules.sumOf { it.meters }))
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = colors.container, contentColor = colors.content),
        modifier = modifier.fillMaxWidth(),
    ) {
        // Compact, as in the aperçus (≈ 95 dp for a title, a line and a button: titleSmall, bodySmall without its
        // letter spacing, 34 dp pills): the panel stays low over the map.
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(painterResource(R.drawable.ic_wp_animal), contentDescription = null, modifier = Modifier.size(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                for (line in lines) {
                    Text(
                        line,
                        style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 0.sp),
                        maxLines = LINE_MAX,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (avoid) {
                        Button(
                            onClick = onAvoid,
                            modifier = Modifier.heightIn(min = BUTTON_HEIGHT),
                            shape = CircleShape,
                            contentPadding = PILL_PADDING,
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = colors.button,
                                    contentColor = colors.onButton,
                                ),
                        ) {
                            Text(stringResource(R.string.route_quiet_avoid))
                        }
                        TextButton(
                            onClick = onShow,
                            modifier = Modifier.heightIn(min = BUTTON_HEIGHT),
                            shape = CircleShape,
                            contentPadding = PILL_PADDING,
                        ) {
                            Text(stringResource(R.string.route_quiet_show), color = colors.button)
                        }
                    } else {
                        // Alone, « Voir » takes the filled button (aperçu 09-itineraire-A-evite).
                        Button(
                            onClick = onShow,
                            modifier = Modifier.heightIn(min = BUTTON_HEIGHT),
                            shape = CircleShape,
                            contentPadding = PILL_PADDING,
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = colors.button,
                                    contentColor = colors.onButton,
                                ),
                        ) {
                            Text(stringResource(R.string.route_quiet_show))
                        }
                    }
                }
            }
        }
    }
}

/** « Chamois, à préserver jusqu'au 31 mars (378 m). », the zones one after the other. */
@Composable
private fun passes(list: List<QuietPass>): String =
    list
        .map { p ->
            val until = p.untilMonth
            if (until == null) {
                stringResource(R.string.route_quiet_pass_all_year, p.name, meters(p.meters))
            } else {
                stringResource(R.string.route_quiet_pass, p.name, dayOf(until), meters(p.meters))
            }
        }.joinToString(" ")

/** « Chamois : détour de 318 m, 5 min de plus. » */
@Composable
private fun detour(quiet: RouteQuiet): String {
    val names = quiet.avoided.joinToString(", ")
    val m = quiet.detourMeters ?: return stringResource(R.string.route_quiet_avoided, names)
    val minutes = ((quiet.detourMillis ?: 0L) / MINUTE.toDouble()).roundToLong()
    return when {
        meters(m) == 0 && minutes == 0L -> stringResource(R.string.route_quiet_no_detour, names)
        minutes == 0L -> stringResource(R.string.route_quiet_detour_short, names, meters(m))
        else -> stringResource(R.string.route_quiet_detour, names, meters(m), minutes.toInt())
    }
}

/** Lengths to the meter, as the app writes them (« %d m », spec § 5.4). */
private fun meters(value: Double): Int = value.roundToInt()

/** « 31 mars »: the last day of [month]. */
private fun dayOf(month: Int): String =
    "${YearMonth.of(NON_LEAP_YEAR, month).lengthOfMonth()} " +
        Month.of(month).getDisplayName(TextStyle.FULL, Locale.FRENCH)

/** The buttons are pills (aperçus 09-itineraire-A and -A-evite), 34 dp high as in the aperçus. */
private val BUTTON_HEIGHT = 34.dp
private val PILL_PADDING = PaddingValues(horizontal = 20.dp, vertical = 4.dp)
private const val LINE_MAX = 3

private const val NON_LEAP_YEAR = 2025
private const val MINUTE = 60_000L
