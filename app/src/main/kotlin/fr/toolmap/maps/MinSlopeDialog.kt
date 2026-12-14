package fr.toolmap.maps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.ui.theme.AlertDialog
import fr.toolmap.ui.theme.TextButton
import kotlin.math.roundToInt

/**
 * The window « Pente minimale » of the risk layer (P41.1.7.5.4, aperçu `06-pente-minimale`, question 17, answer a): the
 * value in large, Material's slider from 25° to 35° with a tick at each degree, its ends under it, and Annuler / OK.
 * OK gives the value to [onDone], Annuler leaves it.
 */
@Composable
internal fun MinSlopeDialog(
    degrees: Int,
    onDone: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val range = RiskLayer.MIN_SLOPES
    var value by remember { mutableIntStateOf(degrees.coerceIn(range)) }
    val shown = stringResource(R.string.min_slope_value, value)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.maps_min_slope)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.min_slope_text))
                Text(
                    shown,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 34.sp,
                )
                Slider(
                    value = value.toFloat(),
                    onValueChange = { value = it.roundToInt().coerceIn(range) },
                    valueRange = range.first.toFloat()..range.last.toFloat(),
                    steps = range.last - range.first - 1,
                    modifier = Modifier.semantics { stateDescription = shown },
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        stringResource(R.string.min_slope_value, range.first),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        stringResource(R.string.min_slope_value, range.last),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Text(
                    stringResource(R.string.min_slope_help, RiskLayer.DEFAULT_MIN_SLOPE),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
        confirmButton = { TextButton(onClick = { onDone(value) }) { Text(stringResource(R.string.action_ok)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
