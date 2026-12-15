package fr.toolmap.datalayers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.download.formatBytes
import fr.toolmap.maps.MapsIcons
import fr.toolmap.share.alertColors
import fr.toolmap.ui.theme.Button

/**
 * « Réseau pas encore calculé ici » under the state of the layer (P41.12.6, spec § 4.6, aperçu
 * 04-fiche-reseau-calculer-ici): the elevations a computation of the screen fetches, and « Calculer ici », greyed
 * offline (spec § 3.5). While it runs, the button waits and a bar says how far it is.
 */
@Composable
fun ComputeHereNotice(
    bytes: Long,
    offline: Boolean,
    running: NetworkWork.Running?,
    onCompute: () -> Unit,
    modifier: Modifier = Modifier,
    failure: NetworkWork.Failure? = null,
) {
    DataNotice(
        icon = DataLayerIcons.Antenna,
        title = stringResource(R.string.network_compute_title),
        text = stringResource(R.string.network_compute_text, weight(bytes)),
        failure = failure?.let { stringResource(failureText(it)) },
        action = stringResource(if (failure != null) R.string.network_retry else R.string.network_compute_action),
        enabled = !offline && running == null,
        running = running?.takeIf { it.kind == NetworkWork.Kind.COMPUTE },
        onAction = onCompute,
        modifier = modifier,
    )
}

/**
 * « Pas de carte de l'ARCEP ici » in « Réseau affiché » in the ARCEP mode (P41.12.6, spec § 4.6, aperçu
 * 04-reseau-affiche-arcep): the tiles of the screen, their weight, and « Télécharger », greyed offline.
 */
@Composable
fun ArcepDownloadNotice(
    tiles: Int,
    bytes: Long,
    offline: Boolean,
    running: NetworkWork.Running?,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier,
    failure: NetworkWork.Failure? = null,
) {
    DataNotice(
        icon = MapsIcons.Download,
        title = stringResource(R.string.network_no_arcep),
        text = pluralStringResource(R.plurals.network_arcep_download_text, tiles, tiles, weight(bytes)),
        failure = failure?.let { stringResource(failureText(it)) },
        action =
            stringResource(
                if (failure !=
                    null
                ) {
                    R.string.network_retry
                } else {
                    R.string.network_arcep_download_action
                },
            ),
        enabled = !offline && running == null,
        running = running?.takeIf { it.kind == NetworkWork.Kind.ARCEP },
        onAction = onDownload,
        modifier = modifier,
    )
}

/** What could not be fetched (choice Couches 32 a, `img/echec-variantes-clair.png`). */
private fun failureText(failure: NetworkWork.Failure): Int =
    when (failure) {
        NetworkWork.Failure.ANTENNAS -> R.string.network_failure_antennas
        NetworkWork.Failure.ARCEP -> R.string.network_failure_arcep
    }

/** « 5,3 Mo » with a non-breaking space: the number and its unit never part at the end of a line (essai du 2026-12-14). */
internal fun weight(bytes: Long): String = formatBytes(bytes).replace(' ', '\u00A0')

/** The sand card of the aperçus: an icon, a title, a line, a filled pill. */
@Composable
private fun DataNotice(
    icon: ImageVector,
    title: String,
    text: String,
    failure: String?,
    action: String,
    enabled: Boolean,
    running: NetworkWork.Running?,
    onAction: () -> Unit,
    modifier: Modifier,
) {
    val colors = alertColors(now = false)
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colors.container, contentColor = colors.content),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(text, style = MaterialTheme.typography.bodyMedium)
                if (failure != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(failure, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (running != null) {
                    if (running.total > 0) {
                        LinearProgressIndicator(
                            progress = { running.done / running.total.toFloat() },
                            color = colors.button,
                            trackColor = colors.button.copy(alpha = TRACK_ALPHA),
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        )
                    } else {
                        LinearProgressIndicator(
                            color = colors.button,
                            trackColor = colors.button.copy(alpha = TRACK_ALPHA),
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        )
                    }
                }
                Button(
                    onClick = onAction,
                    enabled = enabled,
                    modifier = Modifier.padding(top = 6.dp).heightIn(min = BUTTON_HEIGHT),
                    shape = CircleShape,
                    contentPadding = PILL_PADDING,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = colors.button,
                            contentColor = colors.onButton,
                        ),
                ) {
                    Text(action, style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

private val BUTTON_HEIGHT = 36.dp
private val PILL_PADDING = PaddingValues(horizontal = 20.dp, vertical = 4.dp)
private const val TRACK_ALPHA = 0.24f
