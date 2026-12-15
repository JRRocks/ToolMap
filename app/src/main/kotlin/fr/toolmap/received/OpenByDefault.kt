package fr.toolmap.received

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.verify.domain.DomainVerificationManager
import android.content.pm.verify.domain.DomainVerificationUserState
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import fr.toolmap.R
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.sms.SmsText
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap

/**
 * « Ouvrir ces liens directement dans ToolMap » (question 24 B, 2026-12-13, `img/q-ouvrir-defaut-b.png`): the link of
 * the ToolMap page is not verified (question 5 A), so Android opens it in the browser until the user adds it in « Ouvrir
 * par défaut ». Offered once, over the sheet of a position that came through the page, on Android 12 and later, while
 * the link is not ToolMap's yet.
 */
object OpenByDefault {
    private const val PREFS = "toolmap_open_by_default"
    private const val KEY_OFFERED = "offered"
    private val HOST = Uri.parse(SmsText.PAGE).host.orEmpty()

    /** The received [text] came through the page (its link, or its « Ouvrir dans ToolMap » button). */
    fun cameThroughPage(text: String): Boolean {
        val lower = text.trim().lowercase()
        return lower.startsWith(SmsText.PAGE.lowercase()) || lower.startsWith("toolmap://p?") || lower == "toolmap://p"
    }

    /** Whether to offer the card for [text]; counted as offered at once, so that it is never offered again. */
    fun offer(
        context: Context,
        text: String,
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !cameThroughPage(text)) return false
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_OFFERED, false) || isDefault(context)) return false
        // Written at once (commit): a process killed just after the card (a busy phone) must not offer it again.
        prefs.edit(commit = true) { putBoolean(KEY_OFFERED, true) }
        return true
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun isDefault(context: Context): Boolean {
        val manager = context.getSystemService(DomainVerificationManager::class.java) ?: return false
        val state =
            catchExpected("received.default.state", PackageManager.NameNotFoundException::class) {
                manager.getDomainVerificationUserState(context.packageName)
            }.getOrNull() ?: return false
        val host = state.hostToStateMap[HOST]
        return host == DomainVerificationUserState.DOMAIN_STATE_SELECTED ||
            host == DomainVerificationUserState.DOMAIN_STATE_VERIFIED
    }

    /** « Réglages »: the page « Ouvrir par défaut » of ToolMap, else its app info. */
    fun openSettings(context: Context) {
        val uri = Uri.parse("package:${context.packageName}")
        val intents =
            listOfNotNull(
                if (Build.VERSION.SDK_INT >=
                    Build.VERSION_CODES.S
                ) {
                    Intent(Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS, uri)
                } else {
                    null
                },
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri),
            )
        intents.firstOrNull { intent ->
            catchExpected("received.default.settings", ActivityNotFoundException::class) {
                context.startActivity(intent)
            }.isSuccess
        }
    }
}

/** The card itself, over the sheet: a title, why, « Plus tard » and « Réglages ». */
@Composable
internal fun OpenByDefaultCard(
    onLater: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.toolMap.popup,
        shadowElevation = 3.dp,
    ) {
        Column(
            Modifier.padding(start = 16.dp, end = 8.dp, top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(stringResource(R.string.received_default_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.received_default_text),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 8.dp),
            )
            Row(Modifier.align(androidx.compose.ui.Alignment.End)) {
                TextButton(onClick = onLater) { Text(stringResource(R.string.received_default_later)) }
                TextButton(onClick = onSettings) { Text(stringResource(R.string.received_default_settings)) }
            }
        }
    }
}
