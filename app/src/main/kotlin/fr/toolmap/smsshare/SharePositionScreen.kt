package fr.toolmap.smsshare

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.toolmap.R
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.sms.SmsRecipient
import fr.toolmap.core.sms.SmsRecipients
import fr.toolmap.core.sms.SmsText
import fr.toolmap.map.MenuIcons
import fr.toolmap.map.shareText
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.ToolMapTopBar
import fr.toolmap.ui.screenInsets
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.OutlinedButton
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * The screen « Partager ma position » (P41.9.3, `img/n12-2b.png`, question 23 A): the position of the GPS, the link
 * alone as it will go, the recent recipients and « Choisir dans les contacts » (the picker of Android: no Contacts
 * permission), « Ouvrir l'application SMS » (the text ready, the user sends it) and « Autre application » (the share
 * sheet of Android, the same link). No permission is asked.
 */
@Composable
fun SharePositionScreen(
    vm: SharePositionViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val ui by vm.ui.collectAsStateWithLifecycle()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(TICK_MS)
            now = System.currentTimeMillis()
        }
    }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val uri = result.data?.data
            if (result.resultCode == Activity.RESULT_OK && uri != null) {
                readContact(context, uri)?.let { (name, number) -> vm.pick(name, number) }
            }
        }
    val fix = ui.fix
    val stale = fix != null && now - fix.timeMillis > STALE_MS
    val title = stringResource(R.string.sms_share_title)
    val smsApp =
        remember { Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).resolveActivity(context.packageManager) != null }
    Scaffold(
        modifier = Modifier.windowInsetsPadding(screenInsets()),
        topBar = { ToolMapTopBar(title = title, onBack = onBack) },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PositionCard(ui, stale, now, onEnable = vm::requestLocation)
                if (fix != null) {
                    Caption(stringResource(R.string.sms_share_message))
                    MessageCard(fix.link)
                }
                Caption(stringResource(R.string.sms_share_to))
                Card {
                    ui.recipients.forEach { r ->
                        RecipientRow(r, SmsRecipients.key(r.number) in ui.checked, now, vm::toggle, vm::forget)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .combinedClickable(onClick = {
                                val phones = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
                                val pick = Intent(Intent.ACTION_PICK, phones)
                                catchExpected("sms.contacts", ActivityNotFoundException::class) { picker.launch(pick) }
                            })
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(SmsShareIcons.Contacts, contentDescription = null, tint = MaterialTheme.toolMap.onTile)
                        Spacer(Modifier.width(24.dp))
                        Text(
                            stringResource(R.string.sms_share_pick),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.toolMap.onTile,
                        )
                    }
                }
            }
            Column(
                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val age = fix?.let { age(now - it.timeMillis) }
                Button(
                    onClick = {
                        val f = fix ?: return@Button
                        val numbers = vm.sendingTo(System.currentTimeMillis())
                        openSms(context, numbers, f.link)
                    },
                    enabled = fix != null && smsApp,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Icon(SmsShareIcons.Sms, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text(
                        if (stale && age != null) {
                            stringResource(R.string.sms_share_send_last, age)
                        } else {
                            stringResource(R.string.sms_share_open_sms)
                        },
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                Text(
                    stringResource(R.string.sms_share_cost),
                    style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 0.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                OutlinedButton(
                    onClick = { fix?.let { shareText(context, title, it.link) } },
                    enabled = fix != null,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text(stringResource(R.string.sms_share_other_app), modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun PositionCard(
    ui: SharePositionUi,
    stale: Boolean,
    now: Long,
    onEnable: () -> Unit,
) {
    val fmt = LocalFormats.current
    val fix = ui.fix
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.toolMap.tile)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.toolMap.shell),
            contentAlignment = Alignment.Center,
        ) {
            Icon(MenuIcons.MyLocation, contentDescription = null, tint = MaterialTheme.toolMap.onShell)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            val title =
                when {
                    // Off, even right after a fix: the title says so, the last fix stays below it (validated state, 25 A).
                    ui.locationOff -> stringResource(R.string.sms_share_location_off)

                    fix == null || stale -> stringResource(R.string.sms_share_waiting)

                    else -> fmt.position(fix.lat, fix.lon).text
                }
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (fix != null) {
                val details =
                    listOfNotNull(
                        fix.accuracyMeters?.let { stringResource(R.string.position_accuracy, fmt.distance(it)) },
                        fix.altitudeMeters?.let { stringResource(R.string.position_altitude, fmt.elevation(it)) },
                        fix.altitudeMeters?.let {
                            stringResource(
                                if (fix.altitudeFromBarometer) {
                                    R.string.position_source_baro
                                } else {
                                    R.string.position_source_gps
                                },
                            )
                        },
                        age(now - fix.timeMillis),
                    )
                Text(
                    (if (stale || ui.locationOff) listOf(fmt.position(fix.lat, fix.lon).text) + details else details)
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (ui.locationOff) {
                TextButton(onClick = onEnable) { Text(stringResource(R.string.sms_share_enable)) }
            }
        }
    }
}

@Composable
private fun MessageCard(link: String) {
    val cost = remember(link) { SmsText.cost(link) }
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                link,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.toolMap.strongAccent,
                textDecoration = TextDecoration.Underline,
            )
            Text(
                stringResource(R.string.sms_share_link_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                pluralStringResource(R.plurals.sms_share_length, cost.units, cost.units) + " · " +
                    pluralStringResource(R.plurals.sms_share_count, cost.messages, cost.messages),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RecipientRow(
    recipient: SmsRecipient,
    checked: Boolean,
    now: Long,
    onToggle: (String) -> Unit,
    onForget: (String) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .combinedClickable(
                onClick = { onToggle(recipient.number) },
                onLongClick = { onForget(recipient.number) },
            ).padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null, modifier = Modifier.padding(horizontal = 12.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(recipient.name, style = MaterialTheme.typography.titleMedium)
            val sent = recipient.lastSentMillis?.let { lastSent(it, now) }
            Text(
                listOfNotNull(SmsRecipients.mask(recipient.number), sent).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.toolMap.popup),
    ) { content() }
}

@Composable
private fun Caption(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp),
    )
}

/** « il y a 20 s », « il y a 12 min ». */
@Composable
private fun age(millis: Long): String {
    val seconds = (millis / MILLIS).coerceAtLeast(0)
    return if (seconds < MINUTE) {
        stringResource(R.string.sms_share_age_seconds, seconds)
    } else {
        stringResource(R.string.sms_share_age_minutes, seconds / MINUTE)
    }
}

/** « dernier envoi aujourd'hui », « dernier envoi hier », « dernier envoi le 08/12 ». */
@Composable
private fun lastSent(
    millis: Long,
    now: Long,
): String {
    val zone = ZoneId.systemDefault()
    val day = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    return when (day) {
        today -> stringResource(R.string.sms_share_sent_today)
        today.minusDays(1) -> stringResource(R.string.sms_share_sent_yesterday)
        else -> stringResource(R.string.sms_share_sent_day, day.format(DateTimeFormatter.ofPattern("dd/MM")))
    }
}

/** The SMS app, with the numbers ticked and the link as its text: the user presses « Envoyer ». */
private fun openSms(
    context: Context,
    numbers: List<String>,
    link: String,
) {
    val intent =
        Intent(Intent.ACTION_SENDTO, Uri.parse(SmsRecipients.smsto(numbers)))
            .putExtra("sms_body", link)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // No SMS app (the button is greyed out then): nothing opens.
        Problems.expected("sms.open", e)
    }
}

/** The name and the number of the contact picked in the contacts of Android (granted for this one URI only). */
internal fun readContact(
    context: Context,
    uri: Uri,
): Pair<String, String>? =
    catchExpected("sms.contacts", SecurityException::class, IllegalArgumentException::class) {
        val columns =
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
            )
        context.contentResolver.query(uri, columns, null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0).orEmpty() to c.getString(1).orEmpty() else null
        }
    }.getOrNull()

private const val TICK_MS = 1_000L
private const val STALE_MS = 2 * 60_000L
private const val MILLIS = 1_000L
private const val MINUTE = 60L
