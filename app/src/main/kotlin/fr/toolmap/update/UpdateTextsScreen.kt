package fr.toolmap.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.update.ApkRequirements
import fr.toolmap.core.update.AppVersion
import fr.toolmap.core.update.OfferChanges
import fr.toolmap.core.update.PublishedApk
import fr.toolmap.core.update.UnfitCause
import fr.toolmap.core.update.UnfitVersion
import fr.toolmap.core.update.WhatsNew
import fr.toolmap.ui.ToolMapTopBar
import fr.toolmap.ui.screenInsets
import java.io.IOException

/*
 * « Textes de la mise à jour » (P41.18.11, debug APK only, BuildConfig.DEV_TOOLS): every banner, dialog and
 * notification of the update with its emoji, drawn by the same composables as the app on made-up versions, and the
 * lines of nouveautes.md. The user looks at them on the phone, whose emoji font is not the one of the previews (R76 of
 * docs/RECETTE.md), before the first release that carries these texts. A debug tool: no preview (CLAUDE.md).
 */

private const val SAMPLE_BYTES = 34_308_638L

internal enum class SampleDialog {
    OFFER,
    CHECKING,
    UNREACHABLE,
    UP_TO_DATE,
    UNFIT,
    PERMISSION,
    CUT,
    INSTALLING,
    HELD,
    NOT_FOR_PHONE,
    REFUSED,
}

@Composable
internal fun UpdateTextsScreen(
    onBack: () -> Unit,
    shown: SampleDialog? = null,
) {
    val context = LocalContext.current
    val installed = "0.4.292"
    val offer = remember { sample("0.4.293", 26) }
    val newer = remember { sample("0.5.0", 28) }
    val lines =
        remember {
            val text =
                catchExpected("updatetexts.read", IOException::class) {
                    context.assets.open(UpdateController.WHATS_NEW_ASSET).bufferedReader(Charsets.UTF_8).use {
                        it.readText()
                    }
                }.getOrNull()
            WhatsNew.parse(text)
        }
    val base = UpdateUi(installed = installed, checkedAtMillis = 0L)
    val offerUi =
        base.copy(
            latest = offer,
            available = offer,
            changes = OfferChanges(lines.firstOrNull()?.lines.orEmpty(), more = false),
        )
    val unfitUi = base.copy(latest = newer, unfit = UnfitVersion(newer, UnfitCause.ANDROID_TOO_OLD))
    var dialog by rememberSaveable { mutableStateOf(shown) }
    Scaffold(
        modifier = Modifier.windowInsetsPadding(screenInsets()),
        topBar = { ToolMapTopBar(title = "Textes de la mise à jour", onBack = onBack) },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Bandeaux", style = MaterialTheme.typography.titleMedium)
            UpdateBanner(offerUi, onUpdate = {}, onDismiss = {})
            UpdateUnfitBanner(unfitUi, onDismiss = {})
            UpdateInstalledBanner("0.4.293", onWhatsNew = {}, onDismiss = {})
            HorizontalDivider()
            Text("Fenêtres", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SampleDialog.entries.forEach { OutlinedButton(onClick = { dialog = it }) { Text(it.name.lowercase()) } }
            }
            HorizontalDivider()
            Text("Notifications", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    UpdateNotifications.progress(context, "0.4.293", 12_000_000, SAMPLE_BYTES)
                }) {
                    Text("téléchargement")
                }
                OutlinedButton(onClick = { UpdateNotifications.waiting(context, 21_000_000, SAMPLE_BYTES) }) {
                    Text("attente")
                }
                OutlinedButton(onClick = { UpdateNotifications.ready(context, "0.4.293") }) { Text("prête") }
                OutlinedButton(onClick = { UpdateNotifications.done(context, "0.4.293") }) { Text("à jour") }
                OutlinedButton(onClick = {
                    UpdateNotifications.cancel(context)
                    UpdateNotifications.cancelProgress(context)
                }) { Text("retirer") }
            }
            HorizontalDivider()
            Text("Nouveautés (nouveautes.md)", style = MaterialTheme.typography.titleMedium)
            lines.forEach { section ->
                Text(section.date.toString(), color = MaterialTheme.colorScheme.primary)
                section.lines.forEach { EmojiLine(it.emoji, AnnotatedString(it.text)) }
            }
        }
    }
    val close = { dialog = null }
    when (dialog) {
        SampleDialog.OFFER -> {
            UpdatesDialog(offerUi, {}, {}, {}, close)
        }

        SampleDialog.CHECKING -> {
            UpdatesDialog(base.copy(checking = true), {}, {}, {}, close)
        }

        SampleDialog.UNREACHABLE -> {
            UpdatesDialog(base.copy(unreachable = true), {}, {}, {}, close)
        }

        SampleDialog.UP_TO_DATE -> {
            UpdatesDialog(base.copy(latest = sample(installed, 26)), {}, {}, {}, close)
        }

        SampleDialog.UNFIT -> {
            UpdatesDialog(unfitUi, {}, {}, {}, close)
        }

        SampleDialog.PERMISSION -> {
            UpdatePermissionDialog(onLater = close, onSettings = close)
        }

        SampleDialog.CUT -> {
            UpdateProgressDialog(
                UpdateDownload("0.4.293", 21_000_000, SAMPLE_BYTES),
                failed = false,
                noSpace = false,
                interrupted = true,
                installing = false,
                onHide = close,
                onCancel = close,
                onRetry = close,
                onDismissFailed = close,
            )
        }

        SampleDialog.INSTALLING -> {
            UpdateProgressDialog(
                UpdateDownload("0.4.293", SAMPLE_BYTES, SAMPLE_BYTES),
                failed = false,
                noSpace = false,
                interrupted = false,
                installing = true,
                onHide = close,
                onCancel = close,
                onRetry = close,
                onDismissFailed = close,
            )
        }

        SampleDialog.HELD -> {
            UpdateHeldDialog(
                HeldInstall("0.4.293", UpdateHold.RECORDING, shown = true),
                onLater = close,
                onInstall = close,
            )
        }

        SampleDialog.NOT_FOR_PHONE -> {
            UpdateNotForPhoneDialog("0.5.0", installed, onDismiss = close)
        }

        SampleDialog.REFUSED -> {
            UpdateRefusedDialog("0.4.293", onDismiss = close)
        }

        null -> {
            Unit
        }
    }
}

private fun sample(
    version: String,
    minSdk: Int,
): PublishedApk =
    PublishedApk(
        version = requireNotNull(AppVersion.parse(version)),
        url = "https://example.invalid/ToolMap-release-$version.apk",
        sizeBytes = SAMPLE_BYTES,
        publishedAt = "2026-12-15T10:00:00Z",
        requirements = ApkRequirements(minSdk, listOf("arm64-v8a", "armeabi-v7a", "x86_64")),
    )
