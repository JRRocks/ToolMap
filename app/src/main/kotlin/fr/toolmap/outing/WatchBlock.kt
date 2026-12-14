package fr.toolmap.outing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.p2p.AlarmKind
import fr.toolmap.navigate.TurnTone
import fr.toolmap.navigate.turnColors
import fr.toolmap.operation.OperationIcons
import fr.toolmap.ui.GroupBlock
import fr.toolmap.ui.theme.AlertDialog
import fr.toolmap.ui.theme.OutlinedButton
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap

/**
 * « Vous veillez sur Pixel 7 » (P41.8.3, image 22), under « Envoyer une alerte au groupe » on the sharing screen:
 * the return time and the alarm, the alarm set on this phone, the last position received; « Sortie terminée », « Voir
 * sur la carte », ⋮ « Je ne peux pas » with its confirmation.
 */
@Composable
fun WatchBlock(
    watched: Watched,
    onFinish: () -> Unit,
    onShow: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menu by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    val o = watched.outing
    GroupBlock(
        modifier = modifier,
        rows =
            listOf({
                Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            OperationIcons.Visibility,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            stringResource(R.string.outing_watch_title, watched.walkerName),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f).padding(start = 20.dp),
                        )
                        if (!watched.declineSent) {
                            Box {
                                IconButton(onClick = { menu = true }) {
                                    Icon(
                                        Icons.Filled.MoreVert,
                                        contentDescription = stringResource(R.string.outing_more),
                                    )
                                }
                                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.outing_watch_decline)) },
                                        onClick = {
                                            menu = false
                                            confirm = true
                                        },
                                    )
                                }
                            }
                        }
                    }
                    Column(Modifier.padding(start = 44.dp, end = 12.dp, top = 2.dp)) {
                        Line(
                            stringResource(
                                R.string.outing_watch_times,
                                clock(o.returnSec * MS_PER_S),
                                clock(watched.ringSec * MS_PER_S),
                            ),
                        )
                        when {
                            watched.declineSent -> {
                                Text(
                                    stringResource(R.string.outing_watch_decline_sent, watched.walkerName),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = turnColors(TurnTone.SOON).second,
                                )
                            }

                            watched.alarm == AlarmKind.APPROXIMATE -> {
                                Line(stringResource(R.string.outing_watch_alarm_approx))
                            }

                            watched.alarm == AlarmKind.EXACT -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.toolMap.accent,
                                        modifier = Modifier.size(16.dp).padding(end = 2.dp),
                                    )
                                    Line(stringResource(R.string.outing_watch_alarm_set))
                                }
                            }
                        }
                        Line(
                            watched.lastFixSec?.let {
                                stringResource(R.string.outing_watch_last_fix, clock(it * MS_PER_S))
                            } ?: stringResource(R.string.outing_watch_no_fix),
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(end = 12.dp, top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(onClick = onFinish) { Text(stringResource(R.string.outing_watch_finished)) }
                        TextButton(onClick = onShow) { Text(stringResource(R.string.outing_watch_show)) }
                    }
                }
            }),
    )
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.outing_watch_decline_title, watched.walkerName)) },
            text = { Text(stringResource(R.string.outing_watch_decline_text)) },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    onDecline()
                }) { Text(stringResource(R.string.outing_watch_decline_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun Line(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private const val MS_PER_S = 1_000L
