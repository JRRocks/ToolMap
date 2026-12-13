package fr.toolmap.update

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.BuildConfig
import fr.toolmap.R
import fr.toolmap.core.update.AndroidVersions
import fr.toolmap.core.update.GitHubReleases
import fr.toolmap.core.update.ShareLine
import fr.toolmap.map.shareText
import fr.toolmap.share.QrImage
import fr.toolmap.ui.ToolMapTopBar
import fr.toolmap.ui.screenInsets
import java.io.File

/*
 * « Partager l'app » (P40.1, ADR-137), the row of the main menu that took the place of « Quitter »: a full page, as
 * « Réglages… », faithful to `docs/previews/partager-app/img/03-A-page.png` (validated on 2026-11-19, « Tout en a »).
 * The QR code of the fixed link of the newest release, the launcher icon in its middle; the link under it, and the
 * round button that hands « ToolMap pour Android : <link> » to the share sheet. Nothing here needs the network.
 */

/**
 * The page « Partager l'app »; ← and Back come back to the main menu (the map opens it again). Under the link, for which
 * phones it is ([line], P41.18.10, aperçus 30 et 31); when the newest version does not go on this phone, the card
 * « 📲 Envoyer ma version » shares the installed APK ([ApkProvider]).
 */
@Composable
fun ShareAppScreen(
    onBack: () -> Unit,
    line: ShareLine? = null,
) {
    val context = LocalContext.current
    val title = stringResource(R.string.menu_share_app)
    val link = GitHubReleases.LATEST_APK_LINK
    val message =
        if (line != null) {
            stringResource(R.string.share_app_message_for, AndroidVersions.name(line.minSdk), link)
        } else {
            stringResource(R.string.share_app_message, link)
        }
    Scaffold(
        modifier = Modifier.windowInsetsPadding(screenInsets()),
        topBar = { ToolMapTopBar(title = title, onBack = onBack) },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(R.string.share_app_hint),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 16.sp,
                lineHeight = 21.6.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))
            QrImage(
                GitHubReleases.LATEST_APK_LINK,
                // 320 dp, as drawn; narrower on a phone whose page is narrower.
                modifier =
                    Modifier
                        .widthIn(max = QR_SIDE)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .testTag(SHARE_APP_QR_TAG),
                logo = true,
            )
            Spacer(Modifier.height(26.dp))
            LinkBox(
                link = GitHubReleases.LATEST_APK_LINK,
                onShare = { shareText(context, title, message) },
            )
            if (line != null) {
                Spacer(Modifier.height(18.dp))
                val other = line.otherVersion
                val text =
                    if (other == null) {
                        stringResource(R.string.share_app_for, AndroidVersions.name(line.minSdk))
                    } else {
                        stringResource(R.string.share_app_link_gives, other, AndroidVersions.name(line.minSdk))
                    }
                Text(
                    "${stringResource(R.string.update_emoji_yours)} $text",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                if (other != null) {
                    Spacer(Modifier.height(24.dp))
                    MineCard(onClick = { ApkProvider.share(context, title) })
                }
            }
        }
    }
}

/** The link in its frame, cut only after its « / », and the small round share button at its end. */
@Composable
private fun LinkBox(
    link: String,
    onShare: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(start = 16.dp, top = 10.dp, end = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // One piece per « / », laid out as words: Android cuts a link before its « / » and its dots, the maquette after.
        FlowRow(
            modifier = Modifier.weight(1f).clearAndSetSemantics { contentDescription = link },
        ) {
            linkPieces(link).forEach { piece ->
                Text(
                    piece,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 15.sp,
                    lineHeight = 20.7.sp,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
        IconButton(
            onClick = onShare,
            modifier = Modifier.size(44.dp),
            colors =
                IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
        ) {
            Icon(
                Icons.Filled.Share,
                contentDescription = stringResource(R.string.share_app_send),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/** « 📲 Envoyer ma version (0.4.293) · Le fichier de l'app pour Android 8 ou plus, 34 Mo, par Quick Share ou Bluetooth ». */
@Composable
private fun MineCard(onClick: () -> Unit) {
    val context = LocalContext.current
    val size =
        remember {
            Formatter.formatShortFileSize(context, context.applicationInfo.sourceDir?.let { File(it).length() } ?: 0L)
        }
    val android = AndroidVersions.name(context.applicationInfo.minSdkVersion)
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .border(1.dp, MaterialTheme.colorScheme.outline, shape)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        EmojiIcon(stringResource(R.string.share_app_emoji_mine))
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.share_app_mine_title, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                stringResource(R.string.share_app_mine_text, android, size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** [link] cut after each « / » of its path, where alone a line may end: `https://github.com/`, `JRRocks/`, … */
internal fun linkPieces(link: String): List<String> {
    val scheme = link.substringBefore("://", missingDelimiterValue = "")
    val path = if (scheme.isEmpty()) link else link.substringAfter("://")
    val pieces = Regex("[^/]*/|[^/]+$").findAll(path).map { it.value }.toMutableList()
    if (scheme.isNotEmpty() && pieces.isNotEmpty()) pieces[0] = "$scheme://" + pieces[0]
    return pieces
}

private val QR_SIDE = 320.dp

/** The QR code of the page, for the tests. */
internal const val SHARE_APP_QR_TAG = "shareAppQr"
