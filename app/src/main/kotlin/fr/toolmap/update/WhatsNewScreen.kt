package fr.toolmap.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import fr.toolmap.BuildConfig
import fr.toolmap.R
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.update.WhatsNew
import fr.toolmap.core.update.WhatsNewSection
import fr.toolmap.ui.ToolMapTopBar
import fr.toolmap.ui.screenInsets
import java.io.IOException
import java.time.format.DateTimeFormatter

/*
 * « Nouveautés » (P41.18.6, docs/specs/app-update.md § 3.5), a full page as « Partager l'app », faithful to the aperçu
 * 20 (docs/previews/p41-mise-a-jour/img/20-nouveautes-apres.png, retained 2026-12-08, answer 5 A): « 📱 Vous avez la
 * … », then the 5 latest dates of `assets/nouveautes.md`, each in plain words, one line per change, its emoji first.
 */

/** The page « Nouveautés »; ← and Back come back where it was opened from. */
@Composable
fun WhatsNewScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val sections =
        remember {
            val text =
                catchExpected("whatsnew.read", IOException::class) {
                    context.assets
                        .open(UpdateController.WHATS_NEW_ASSET)
                        .bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }
                }.getOrNull()
            WhatsNew.parse(text).take(WhatsNew.PAGE_DATES)
        }
    Scaffold(
        modifier = Modifier.windowInsetsPadding(screenInsets()),
        topBar = { ToolMapTopBar(title = stringResource(R.string.whats_new_title), onBack = onBack) },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EmojiLine(
                stringResource(R.string.update_emoji_yours),
                buildAnnotatedString {
                    append(stringResource(R.string.updates_you_have))
                    append(' ')
                    withStyle(SpanStyle(fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)) {
                        append(BuildConfig.VERSION_NAME)
                    }
                },
                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
            )
            if (sections.isEmpty()) {
                Text(stringResource(R.string.whats_new_empty), style = MaterialTheme.typography.bodyLarge)
            }
            sections.forEachIndexed { index, section ->
                if (index > 0) HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Section(section)
            }
        }
    }
}

@Composable
private fun Section(section: WhatsNewSection) {
    val locale = LocalConfiguration.current.locales[0]
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            section.date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale)),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 4.dp),
        )
        section.lines.forEach { line ->
            EmojiLine(
                line.emoji,
                AnnotatedString(line.text),
                style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
            )
        }
    }
}
