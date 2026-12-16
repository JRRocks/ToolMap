package fr.toolmap.smsshare

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import fr.toolmap.R
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.sms.SmsRecipient
import fr.toolmap.core.sms.SmsRecipients
import fr.toolmap.core.sms.SmsText
import fr.toolmap.share.FoldCard
import fr.toolmap.share.alertColors
import fr.toolmap.ui.theme.AlertDialog
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.Switch
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap

/** What the card of the setting needs from the screen. */
class SmsAlertActions(
    val recent: () -> List<SmsRecipient>,
    val setOn: (Boolean) -> Unit,
    val add: (name: String, number: String) -> Unit,
    val remove: (number: String) -> Unit,
)

/** « Maison et Gardien du refuge », « Maison, Paul et Gardien du refuge ». */
@Composable
internal fun namesList(names: List<String>): String {
    val and = stringResource(R.string.sms_alert_and)
    return if (names.size <= 1) names.joinToString() else names.dropLast(1).joinToString(", ") + " $and " + names.last()
}

/**
 * « Alerte au groupe aussi par SMS » (P41.9.5, `img/n12-8.png`): in the settings of the sharing, block « Sans réseau ».
 * A setting of the phone, off by default; it stays off without a contact (`img/n12-8-sans-contact.png`) and without
 * the permission « SMS », asked after a window that says what will go (`img/n12-8a.png`); when Android blocks it (a
 * restricted setting since Android 15), the three gestures that lift the protection (`img/n12-8b.png`).
 */
@Composable
fun SmsAlertCard(
    settings: SmsAlertSettings,
    actions: SmsAlertActions,
) {
    val context = LocalContext.current
    var needContact by rememberSaveable { mutableStateOf(false) }
    var asking by rememberSaveable { mutableStateOf(false) }
    var blocked by rememberSaveable { mutableStateOf(false) }
    var refused by rememberSaveable { mutableStateOf(false) }
    // Whether the user had already refused once when the window was asked for (Android then shows it once more).
    var refusedBefore by rememberSaveable { mutableStateOf(false) }
    val recent = remember(settings) { actions.recent() }
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                RefusedForever.set(context, false)
                actions.setOn(true)
            } else if (Build.VERSION.SDK_INT >= RESTRICTED_SDK && !rationale(context) && restrictedInstall(context)) {
                // Refused without a window, for an app installed from the browser or a file: Android blocks it
                // (restricted setting).
                blocked = true
            } else if (!rationale(context) && refusedBefore) {
                // Refused twice: Android no longer asks (`img/q-sms-refus-definitif.png`, validated 2026-12-14).
                RefusedForever.set(context, true)
                refused = true
            }
        }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val uri = result.data?.data
            if (result.resultCode == Activity.RESULT_OK && uri != null) {
                readContact(context, uri)?.let { (name, number) ->
                    if (number.isNotBlank()) {
                        actions.add(name.ifBlank { number }, number)
                        needContact = false
                    }
                }
            }
        }
    val names = settings.contacts.map { it.name }
    FoldCard(
        title = stringResource(R.string.sms_alert_title),
        titleStyle = MaterialTheme.typography.titleMedium,
        summary =
            if (settings.on && names.isNotEmpty()) {
                stringResource(R.string.sms_alert_summary_on, namesList(names))
            } else {
                stringResource(R.string.sms_alert_summary_off)
            },
    ) {
        Text(stringResource(R.string.sms_alert_text), style = MaterialTheme.typography.bodyLarge)
        Column {
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.sms_alert_switch),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = settings.on,
                    onCheckedChange = { on ->
                        when {
                            !on -> actions.setOn(false)
                            settings.contacts.isEmpty() -> needContact = true
                            granted(context) -> actions.setOn(true)
                            else -> asking = true
                        }
                    },
                )
            }
            if (needContact && settings.contacts.isEmpty()) {
                Text(
                    stringResource(R.string.sms_alert_need_contact),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        Text(
            stringResource(R.string.sms_alert_to),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 4.dp),
        )
        Column {
            for (contact in settings.contacts) {
                ContactRow(contact, checked = true) { actions.remove(contact.number) }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            for (contact in recent) {
                ContactRow(contact, checked = false) {
                    actions.add(contact.name, contact.number)
                    needContact = false
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable {
                        catchExpected("sms.alert.contacts", ActivityNotFoundException::class) {
                            val phones = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
                            picker.launch(Intent(Intent.ACTION_PICK, phones))
                        }
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(SmsShareIcons.Contacts, contentDescription = null, modifier = Modifier.padding(start = 4.dp))
                Spacer(Modifier.width(ROW_GAP))
                Text(
                    stringResource(R.string.sms_share_pick),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Text(
            stringResource(R.string.sms_alert_example),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 4.dp),
        )
        Example()
        Text(
            stringResource(R.string.sms_alert_cost),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    if (asking) {
        AskDialog(
            names = namesList(names),
            onLater = { asking = false },
            onContinue = {
                asking = false
                refusedBefore = rationale(context) || RefusedForever.get(context)
                permission.launch(Manifest.permission.SEND_SMS)
            },
        )
    }
    if (blocked || refused) {
        BlockedDialog(
            restricted = blocked,
            onClose = {
                blocked = false
                refused = false
            },
            onOpen = {
                blocked = false
                refused = false
                catchExpected("sms.alert.app.info", ActivityNotFoundException::class) {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:${context.packageName}"),
                        ),
                    )
                }
            },
        )
    }
}

@Composable
private fun ContactRow(
    contact: SmsRecipient,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable(onClick = onToggle),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null, modifier = Modifier.padding(start = 4.dp))
        Spacer(Modifier.width(ROW_GAP))
        Column {
            Text(contact.name, style = MaterialTheme.typography.titleMedium)
            Text(
                SmsRecipients.mask(contact.number),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** The link of the example by day: #107A76 two steps darker in green, 4.55:1 on #E8EFF2 and 5.30:1 on white. */
private const val EXAMPLE_LINK_LIGHT = 0xFF107875

private const val HALF_LUMINANCE = 0.5f

/** « ALERTE ToolMap : votre message » and the link of the drawn example (the position of the previews). */
@Composable
private fun Example() {
    val message = stringResource(R.string.sms_alert_example_message)
    val box = MaterialTheme.colorScheme.surfaceContainerHigh
    // On the grey of the box, by day, the strong accent is a step darker for 4.5:1 (#107A76 gives 4.44:1 there).
    val accent =
        if (box.luminance() >=
            HALF_LUMINANCE
        ) {
            Color(EXAMPLE_LINK_LIGHT)
        } else {
            MaterialTheme.toolMap.strongAccent
        }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val text =
        buildAnnotatedString {
            append("ALERTE ToolMap : ")
            withStyle(SpanStyle(color = muted)) { append(message) }
            append("\n")
            withStyle(SpanStyle(color = accent, textDecoration = TextDecoration.Underline)) { append(EXAMPLE_LINK) }
        }
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(box)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun DialogHead(
    icon: ImageVector,
    tint: Color,
    background: Color,
    title: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(background), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        }
        Text(title)
    }
}

/** `img/n12-8a.png`: what will go, before Android asks for the permission « SMS ». */
@Composable
private fun AskDialog(
    names: String,
    onLater: () -> Unit,
    onContinue: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onLater,
        title = {
            DialogHead(
                SmsShareIcons.Sms,
                MaterialTheme.toolMap.accent,
                MaterialTheme.toolMap.accent.copy(alpha = ICON_BG_ALPHA),
                stringResource(R.string.sms_alert_ask_title),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    stringResource(R.string.sms_alert_ask_text, names),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(stringResource(R.string.sms_alert_ask_note))
            }
        },
        confirmButton = { Button(onClick = onContinue) { Text(stringResource(R.string.sms_alert_continue)) } },
        dismissButton = { TextButton(onClick = onLater) { Text(stringResource(R.string.sms_alert_later)) } },
    )
}

/**
 * `img/n12-8b.png`: Android blocked the permission ([restricted]); the three gestures that lift the protection. Else
 * `img/q-sms-refus-definitif.png`: the user refused it twice, Android no longer asks; the two gestures that grant it.
 */
@Composable
private fun BlockedDialog(
    restricted: Boolean,
    onClose: () -> Unit,
    onOpen: () -> Unit,
) {
    val steps =
        listOfNotNull(
            stringResource(R.string.sms_alert_blocked_step1) to null,
            (
                stringResource(R.string.sms_alert_blocked_step2) to
                    stringResource(R.string.sms_alert_blocked_step2_bold)
            ).takeIf { restricted },
            stringResource(R.string.sms_alert_blocked_step3) to stringResource(R.string.sms_alert_blocked_step3_bold),
        )
    // Amber disc and lock of the theme: light on `n12-8b.png`, dark on `n12-8b-sombre.png`.
    val amber = alertColors(now = false)
    AlertDialog(
        onDismissRequest = onClose,
        title = {
            DialogHead(
                SettingsLock,
                amber.button,
                amber.container,
                stringResource(if (restricted) R.string.sms_alert_blocked_title else R.string.sms_alert_refused_title),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    stringResource(
                        if (restricted) R.string.sms_alert_blocked_text else R.string.sms_alert_refused_text,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Column(Modifier.padding(start = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    steps.forEachIndexed { i, (plain, bold) ->
                        Row {
                            Text("${i + 1}. ", color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                buildAnnotatedString {
                                    append(plain)
                                    if (bold !=
                                        null
                                    ) {
                                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(bold) }
                                    }
                                },
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
                Text(
                    stringResource(
                        if (restricted) R.string.sms_alert_blocked_note else R.string.sms_alert_refused_note,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = {
            Button(onClick = onOpen) {
                Icon(SmsShareIcons.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.sms_alert_open_info))
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.action_close)) } },
    )
}

/** Whether the user refused the permission twice, kept so that a later try shows the window again at once. */
private object RefusedForever {
    private const val PREFS = "toolmap_sms_alert"
    private const val KEY = "refused_forever"

    fun get(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY, false)

    fun set(
        context: Context,
        on: Boolean,
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { putBoolean(KEY, on) }
    }
}

private val SettingsLock: ImageVector get() = fr.toolmap.settings.SettingsIcons.Lock

private fun granted(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED

/**
 * Whether Android holds back restricted settings from this install: an APK opened from the browser or a file manager
 * (docs/specs/sans-reseau.md § 3.4). A store, `adb` or an unknown source are not held back.
 */
private fun restrictedInstall(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
    val source =
        catchExpected("sms.alert.install.source", PackageManager.NameNotFoundException::class) {
            context.packageManager.getInstallSourceInfo(context.packageName).packageSource
        }.getOrNull() ?: return false
    return source == PackageInstaller.PACKAGE_SOURCE_DOWNLOADED_FILE ||
        source == PackageInstaller.PACKAGE_SOURCE_LOCAL_FILE
}

private fun rationale(context: Context): Boolean {
    var c: Context? = context
    while (c is ContextWrapper && c !is Activity) c = c.baseContext
    return (c as? Activity)?.let {
        ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.SEND_SMS)
    } ==
        true
}

/** The link of the drawn example: the position of the previews (14:32 on 2026-12-08, Alpe d'Huez), not a real one. */
private val EXAMPLE_LINK = SmsText.link(45.0921, 6.0703, 1824.0, 5.0, 1_796_736_720L)
private val ROW_GAP = 20.dp
private const val ICON_BG_ALPHA = 0.16f
private const val RESTRICTED_SDK = 35
