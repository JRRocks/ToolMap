package fr.toolmap.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.password
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.avalanche.AvalancheSettings
import fr.toolmap.core.avalanche.KeyCheck
import fr.toolmap.core.avalanche.KeyStatus
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.ui.theme.FilledTonalButton
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The « Avalanche » tab (P41.1.5, aperçu `07`, spec § 5.3): the bulletins on or off, their source, the user's own
 * Météo-France key with « Vérifier », the daily download, how long a bulletin is kept, and the other countries, greyed
 * until their step (P41.1.9).
 */
@Composable
internal fun avalancheEntries(
    settings: AppSettings,
    vm: SettingsViewModel,
): List<SettingEntry> {
    val avalanche = settings.avalanche
    val bulletins = stringResource(R.string.settings_avalanche_bulletins)
    val bulletinsHint = stringResource(R.string.settings_avalanche_bulletins_hint)
    val source = stringResource(R.string.settings_avalanche_source)
    val sourceValue = stringResource(R.string.settings_avalanche_source_value)
    val key = stringResource(R.string.settings_avalanche_key)
    val keyHint = stringResource(R.string.settings_avalanche_key_hint)
    val daily = stringResource(R.string.settings_avalanche_daily)
    val dailyHint = stringResource(R.string.settings_avalanche_daily_hint)
    val keep = stringResource(R.string.settings_avalanche_keep)
    val keepValue = stringResource(R.string.settings_avalanche_keep_value, avalanche.keepDays)
    val others = stringResource(R.string.settings_avalanche_other)
    val othersValue = stringResource(R.string.settings_avalanche_other_value)
    return listOf(
        SettingEntry(R.string.settings_avalanche_bulletins, listOf(bulletins, bulletinsHint)) {
            SwitchRow(SettingsIcons.Warning, bulletins, bulletinsHint, avalanche.enabled) { on ->
                vm.update { it.copy(avalanche = it.avalanche.copy(enabled = on)) }
            }
        },
        SettingEntry(R.string.settings_avalanche_source, listOf(source, sourceValue)) {
            SettingRow(icon = SettingsIcons.Public, title = source, subtitle = sourceValue)
        },
        SettingEntry(R.string.settings_avalanche_key, listOf(key, keyHint)) {
            KeyRow(avalanche, vm.checkingKey, key, keyHint, vm::setAvalancheKey, vm::checkAvalancheKey)
        },
        SettingEntry(R.string.settings_avalanche_daily, listOf(daily, dailyHint)) {
            SwitchRow(SettingsIcons.FileDownload, daily, dailyHint, avalanche.dailyDownload) { on ->
                vm.update { it.copy(avalanche = it.avalanche.copy(dailyDownload = on)) }
            }
        },
        SettingEntry(R.string.settings_avalanche_keep, listOf(keep, keepValue)) {
            SettingRow(icon = SettingsIcons.History, title = keep, subtitle = keepValue)
        },
        SettingEntry(R.string.settings_avalanche_other, listOf(others, othersValue)) {
            // The second step (CAAML of the other services, P41.1.9): shown greyed, so that nobody looks for it elsewhere.
            SettingRow(
                icon = SettingsIcons.Public,
                title = others,
                subtitle = othersValue,
                modifier = Modifier.alpha(DIMMED),
            )
        },
    )
}

/**
 * « Clé d'API Météo-France »: the steps to get one, the masked field, « Vérifier » and the last answer. The key is saved
 * as it is typed (as every setting), the answer of the old key forgotten at the first change.
 */
@Composable
private fun KeyRow(
    avalanche: AvalancheSettings,
    checking: Boolean,
    title: String,
    hint: String,
    onKey: (String) -> Unit,
    onCheck: () -> Unit,
) {
    // As on the preview, the icon is centred on the name and the steps; the field and « Vérifier » come under them.
    Column {
        SettingRow(icon = SettingsIcons.VpnKey, title = title, subtitle = hint, bottomPadding = 0.dp)
        Column(modifier = Modifier.padding(start = 56.dp, end = 16.dp, bottom = 8.dp)) {
            OutlinedTextField(
                value = avalanche.apiKey,
                onValueChange = onKey,
                label = { Text(stringResource(R.string.settings_avalanche_key_label)) },
                singleLine = true,
                visualTransformation = KeyMask,
                keyboardOptions =
                    KeyboardOptions(
                        autoCorrectEnabled = false,
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                // Read as a password by the accessibility services, which do not speak it.
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).semantics { password() },
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 10.dp),
            ) {
                FilledTonalButton(onClick = onCheck, enabled = avalanche.hasKey && !checking) {
                    Text(stringResource(R.string.settings_avalanche_check))
                }
                avalanche.keyCheck?.let { CheckAnswer(it) }
            }
        }
    }
}

/** The answer of the last « Vérifier »: « Valable · vérifiée le 8 déc. à 16:12 » in green, a refusal in red. */
@Composable
private fun CheckAnswer(check: KeyCheck) {
    val valid = check.status == KeyStatus.VALID
    val color = if (valid) validColor() else MaterialTheme.colorScheme.error
    val text =
        when (check.status) {
            KeyStatus.VALID -> stringResource(R.string.settings_avalanche_key_valid, checkedAt(check.atMillis))
            KeyStatus.REFUSED -> stringResource(R.string.settings_avalanche_key_refused)
            KeyStatus.NO_SUBSCRIPTION -> stringResource(R.string.settings_avalanche_key_no_subscription)
        }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            if (valid) SettingsIcons.Check else SettingsIcons.Warning,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(4.dp))
        // Without the letter spacing of bodyMedium, as on the preview: the date then holds on one line.
        Text(text, style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 0.sp), color = color)
    }
}

/** The green of « Valable » (#1B7F4B of the preview, 5,2:1 on white); lighter on a dark page. */
@Composable
private fun validColor(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() < DARK_SURFACE) VALID_ON_DARK else VALID_ON_LIGHT

/** « 8 déc. à 16:12 », in the phone's time zone. */
private fun checkedAt(millis: Long): String =
    DateTimeFormatter
        .ofPattern("d MMM 'à' HH:mm", Locale.FRENCH)
        .format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

/**
 * The key shown as 16 bullets and its last 4 characters (« ••••••••••••••••3f9a »), whatever its length: enough to know
 * which key is set, never enough to read it over a shoulder or on a screenshot.
 */
internal object KeyMask : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val key = text.text
        val end = AvalancheSettings.VISIBLE_END
        if (key.length <=
            end
        ) {
            return TransformedText(AnnotatedString(BULLET.repeat(key.length)), OffsetMapping.Identity)
        }
        val hidden = key.length - end
        val bullets = AvalancheSettings.MASK_BULLETS
        val shown = BULLET.repeat(bullets) + key.takeLast(end)
        val mapping =
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int =
                    if (offset >= hidden) bullets + (offset - hidden) else offset * bullets / hidden

                override fun transformedToOriginal(offset: Int): Int =
                    if (offset >= bullets) hidden + (offset - bullets) else offset * hidden / bullets
            }
        return TransformedText(AnnotatedString(shown), mapping)
    }
}

private const val BULLET = "•"
private const val DIMMED = 0.55f
private const val DARK_SURFACE = 0.5f
private val VALID_ON_LIGHT = Color(0xFF1B7F4B)
private val VALID_ON_DARK = Color(0xFF7DD3A2)
