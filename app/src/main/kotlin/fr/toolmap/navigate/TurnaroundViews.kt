package fr.toolmap.navigate

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.operation.OperationIcons
import fr.toolmap.ui.MapPill
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap

/** Background and content colours of the band, the start-sheet line and the alerts (images 3, 5a, 6; day and night). */
@Composable
fun turnColors(tone: TurnTone): Pair<Color, Color> {
    val panel = MaterialTheme.toolMap.panel
    val night = 0.2126f * panel.red + 0.7152f * panel.green + 0.0722f * panel.blue < 0.5f
    val scheme = MaterialTheme.colorScheme
    return when (tone) {
        TurnTone.CALM -> scheme.surfaceVariant to scheme.onSurfaceVariant
        TurnTone.SOON -> if (night) Color(0xFF4D3812) to Color(0xFFFFD99B) else Color(0xFFFFE6BF) to Color(0xFF6A4300)
        TurnTone.NOW -> scheme.errorContainer to scheme.onErrorContainer
    }
}

/**
 * « Demi-tour avant 13:00 · dernier soleil 16:06 »: the band at the bottom of the guidance pill (choice 1 A); a touch
 * opens the sheet of the turnaround time.
 */
@Composable
fun TurnBand(
    tone: TurnTone,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (background, content) = turnColors(tone)
    Row(
        modifier
            .fillMaxWidth()
            .background(background)
            .clickable(onClickLabel = stringResource(R.string.turn_details), onClick = onClick)
            .padding(start = 12.dp, end = 8.dp, top = 7.dp, bottom = 7.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(OperationIcons.HourglassTop, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
        val style = MaterialTheme.typography.labelLarge
        // Choice Demi-tour 21 C (2026-12-14): a text too long for one line breaks before its « · », never at random.
        Layout(
            content = {
                Text(text, style = style, color = content, maxLines = 1, softWrap = false)
                Text(bandLines(text), style = style, color = content)
            },
            // One text for TalkBack and the tests, whichever of the two is shown.
            modifier = Modifier.weight(1f).clearAndSetSemantics { this.text = AnnotatedString(text) },
        ) { measurables, constraints ->
            val line = measurables[0].measure(Constraints())
            val shown = if (line.width <= constraints.maxWidth) line else measurables[1].measure(constraints)
            layout(constraints.constrainWidth(shown.width), constraints.constrainHeight(shown.height)) {
                shown.placeRelative(0, 0)
            }
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** [text] on two lines, cut before its last « · », which goes: « À « X » vers 16:12 », then « coucher 16:47 ». */
fun bandLines(text: String): String {
    val dot = text.lastIndexOf(" · ")
    return if (dot < 0) text else text.substring(0, dot) + "\n" + text.substring(dot + 3)
}

/** The way back in the start sheet of « Aller vers » (image 1c): a flat line of the sheet, grey or amber. */
@Composable
fun TurnSheetLine(
    tone: TurnTone,
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = OperationIcons.HourglassTop,
) {
    val (background, content) = turnColors(tone)
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = content)
    }
}

/**
 * « Il est 13:00 : faites demi-tour » (image 6): under the pill, in the style of the banners of FollowHud, with
 * « Continuer » and « Revenir par le même chemin » instead of « Compris ».
 */
@Composable
fun TurnNowBanner(
    title: String,
    body: String,
    onContinue: () -> Unit,
    onReturn: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    MapPill(
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Assertive },
        color = colors.errorContainer,
    ) {
        Column {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(body, style = MaterialTheme.typography.bodySmall)
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onContinue) { Text(stringResource(R.string.turn_continue)) }
                if (onReturn != null) {
                    TextButton(onClick = onReturn) { Text(stringResource(R.string.turn_return_same_way)) }
                }
            }
        }
    }
}
