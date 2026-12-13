package fr.toolmap.avalanche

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.maps.MapsIcons
import fr.toolmap.ui.theme.AlertDialog
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap

/**
 * The first time the risk layer is turned on (P41.1.7.5.5, spec § 5.11, aperçu `16-icones-B`): what it colours, that a
 * slope without colour is not safe, and « Lisez le bulletin complet avant de partir. » in a frame that opens the full
 * bulletin ([onBulletin]); Annuler leaves the layer off, Afficher ([onShow]) turns it on.
 */
@Composable
fun RiskIntroDialog(
    minSlope: Int,
    onBulletin: () -> Unit,
    onShow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val link = MaterialTheme.colorScheme.primary
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.risk_intro_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    withBold(
                        stringResource(R.string.risk_intro_colours),
                        stringResource(R.string.risk_intro_colours_bold, minSlope),
                    ),
                )
                Text(
                    withBold(
                        stringResource(R.string.risk_intro_unsafe),
                        stringResource(R.string.risk_intro_unsafe_bold),
                    ),
                )
                BulletinFrame(link, onBulletin)
            }
        },
        confirmButton = { TextButton(onClick = onShow) { Text(stringResource(R.string.risk_intro_show)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** « Lisez le bulletin complet avant de partir. » on the grey of the thumbnails, the bulletin's icon and a chevron. */
@Composable
private fun BulletinFrame(
    link: Color,
    onBulletin: () -> Unit,
) {
    val text = stringResource(R.string.risk_intro_read)
    val words = stringResource(R.string.risk_intro_link)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.toolMap.tile)
            .clickable(role = Role.Button, onClick = onBulletin)
            .padding(start = 12.dp, end = 10.dp, top = 11.dp, bottom = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(MapsIcons.Article, contentDescription = null, tint = link, modifier = Modifier.size(20.dp))
        Text(
            withStyle(
                text,
                words,
                SpanStyle(color = link, fontWeight = FontWeight.Medium, textDecoration = TextDecoration.Underline),
            ),
            modifier = Modifier.weight(1f),
        )
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = link,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** [text], where `%1$s` stands for [bold], written in bold. */
private fun withBold(
    text: String,
    bold: String,
): AnnotatedString = withStyle(text, bold, SpanStyle(fontWeight = FontWeight.Bold))

private fun withStyle(
    text: String,
    part: String,
    style: SpanStyle,
): AnnotatedString =
    buildAnnotatedString {
        val at = text.indexOf(PLACE)
        if (at < 0) {
            append(text)
            return@buildAnnotatedString
        }
        append(text.substring(0, at))
        withStyle(style) { append(part) }
        append(text.substring(at + PLACE.length))
    }

private const val PLACE = "%1\$s"
