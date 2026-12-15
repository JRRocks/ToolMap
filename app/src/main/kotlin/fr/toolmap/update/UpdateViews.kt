package fr.toolmap.update

import android.content.Context
import android.os.Build
import android.text.format.DateFormat
import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.update.AndroidVersions
import fr.toolmap.core.update.AppVersion
import fr.toolmap.core.update.OfferChanges
import fr.toolmap.core.update.PublishedApk
import fr.toolmap.core.update.UnfitCause
import fr.toolmap.core.update.UnfitVersion
import fr.toolmap.core.update.UpdateDecision
import fr.toolmap.ui.MapPill
import fr.toolmap.ui.theme.AlertDialog
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.Switch
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Date
import java.util.Locale

/*
 * The screens of the update (P31), as validated on 2026-10-29 in `docs/previews/p31-mise-a-jour.html`: variant D for the
 * message (a banner over the map at launch, a red dot on « Menu », the row « Mises à jour » under « Plus »), variant B
 * for the progress (a dialog, then Android's confirmation), and the dialogs common to all variants.
 */

/** The banner of the map at launch (variant D): the new version, the one installed and the size; closes by itself. */
@Composable
fun UpdateBanner(
    ui: UpdateUi,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val apk = ui.available ?: return
    val context = LocalContext.current
    MapPill(modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EmojiIcon(stringResource(R.string.update_emoji_offer))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.update_banner_title, apk.version.toString()),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    stringResource(R.string.update_banner_sub, ui.installed, fileSize(context, apk.sizeBytes)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onUpdate) { Text(stringResource(R.string.update_action)) }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close))
            }
        }
    }
}

/** The second line of the row « Mises à jour » of the menu. */
@Composable
fun updateMenuSubtitle(ui: UpdateUi): String {
    val context = LocalContext.current
    val available = ui.available
    val checkedAt = ui.checkedAtMillis
    return when {
        available != null -> {
            stringResource(R.string.menu_updates_available, available.version.toString())
        }

        ui.checking -> {
            stringResource(R.string.menu_updates_checking, ui.installed)
        }

        checkedAt != null && !ui.unreachable -> {
            stringResource(R.string.menu_updates_up_to_date, ui.installed, timeOfDay(context, checkedAt))
        }

        else -> {
            stringResource(R.string.menu_version, ui.installed)
        }
    }
}

/**
 * « Mises à jour » (P31; P41.18, aperçus 22 and 28): « 📱 Vous avez la … », the version offered and « Ce qui change »,
 * or « 📵 » for a newer version this phone cannot take; the check at launch, a check or the update now. The texts of
 * the three states without a preview (searching, GitHub silent, up to date) are kept as they were until their preview
 * is validated (P41.18.7).
 */
@Composable
fun UpdatesDialog(
    ui: UpdateUi,
    onCheck: () -> Unit,
    onUpdate: () -> Unit,
    onCheckOnLaunch: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.updates_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EmojiLine(
                    stringResource(R.string.update_emoji_yours),
                    labelled(stringResource(R.string.updates_you_have), ui.installed),
                )
                val latest = ui.latest
                val available = ui.available
                val unfit = ui.unfit
                when {
                    // The three states of the aperçus 45, 47 and 49 (P41.18.7, validated on 2026-12-13).
                    ui.checking -> {
                        EmojiLine(
                            stringResource(R.string.update_emoji_searching),
                            AnnotatedString(stringResource(R.string.updates_searching)),
                        )
                    }

                    available != null -> {
                        EmojiLine(
                            stringResource(R.string.update_emoji_offer),
                            offerLine(
                                stringResource(R.string.updates_offer_head),
                                available.version.toString(),
                                stringResource(R.string.updates_offer_tail),
                                day(available),
                                fileSize(context, available.sizeBytes),
                            ),
                        )
                        ui.changes?.let { ChangesSection(it) }
                    }

                    unfit != null -> {
                        EmojiLine(stringResource(R.string.update_emoji_unfit), AnnotatedString(unfitLine(ui, unfit)))
                    }

                    ui.unreachable -> {
                        EmojiLine(
                            stringResource(R.string.update_emoji_unreachable),
                            AnnotatedString(stringResource(R.string.updates_unreachable)),
                        )
                    }

                    // The newest version is the one installed (a newer one left out, without its line, says nothing).
                    latest != null && AppVersion.parse(ui.installed)?.let { latest.version <= it } != false -> {
                        EmojiLine(
                            stringResource(R.string.update_emoji_latest),
                            AnnotatedString(stringResource(R.string.updates_is_latest)),
                        )
                    }
                }
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .toggleable(ui.checkOnLaunch, role = Role.Switch, onValueChange = onCheckOnLaunch),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // 12 dp between the text and the switch, as in the validated aperçu (`.swrow`, gap 12 px).
                    Text(
                        stringResource(R.string.updates_on_launch),
                        modifier = Modifier.weight(1f).padding(end = 12.dp),
                    )
                    Switch(
                        checked = ui.checkOnLaunch,
                        onCheckedChange = null,
                        modifier = Modifier.testTag(UPDATES_ON_LAUNCH_SWITCH_TAG),
                    )
                }
            }
        },
        confirmButton = {
            if (ui.available != null) {
                Button(onClick = onUpdate) { Text(stringResource(R.string.update_action)) }
            } else {
                Button(onClick = onCheck, enabled = !ui.checking) { Text(stringResource(R.string.updates_check)) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } },
    )
}

/** « Ce qui change »: the lines of the new version the installed one lacks (§ 3.5, aperçu 22). */
@Composable
private fun ChangesSection(changes: OfferChanges) {
    Spacer(Modifier.height(8.dp))
    Text(
        stringResource(R.string.updates_changes),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
    )
    if (changes.lines.isEmpty()) {
        EmojiLine(
            stringResource(R.string.update_emoji_fixes),
            AnnotatedString(stringResource(R.string.updates_changes_none)),
        )
    } else {
        changes.lines.forEach { EmojiLine(it.emoji, AnnotatedString(it.text)) }
        if (changes.more) Text(stringResource(R.string.updates_changes_more))
    }
}

/** « La 0.5.0 demande Android 9. Ce téléphone a Android 8.1 : … » or the processor (§ 3.8, aperçu 28). */
@Composable
private fun unfitLine(
    ui: UpdateUi,
    unfit: UnfitVersion,
): String {
    val version = unfit.apk.version.toString()
    val minSdk = unfit.apk.requirements?.minSdk
    return if (unfit.cause == UnfitCause.ANDROID_TOO_OLD && minSdk != null) {
        stringResource(
            R.string.updates_unfit_android,
            version,
            AndroidVersions.name(minSdk),
            Build.VERSION.RELEASE,
            ui.installed,
        )
    } else {
        stringResource(R.string.updates_unfit_abi, version, ui.installed)
    }
}

/** « 🔓 Autoriser les mises à jour » (P41.18.1, aperçu 34): before the download, the right to install. */
@Composable
fun UpdatePermissionDialog(
    onLater: () -> Unit,
    onSettings: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onLater,
        icon = { EmojiIcon(stringResource(R.string.update_emoji_permission)) },
        title = { Text(stringResource(R.string.update_permission_title)) },
        text = {
            Text(
                buildAnnotatedString {
                    append(stringResource(R.string.update_permission_head))
                    append(' ')
                    withStyle(SpanStyle(fontWeight = FontWeight.Medium)) {
                        append(stringResource(R.string.update_permission_source))
                    }
                    append(stringResource(R.string.update_permission_tail))
                },
            )
        },
        confirmButton = { Button(onClick = onSettings) { Text(stringResource(R.string.update_open_settings)) } },
        dismissButton = { TextButton(onClick = onLater) { Text(stringResource(R.string.update_later)) } },
    )
}

/**
 * « 📦 La 0.4.293 est prête » (P41.18.4, aperçu 26): an installation would stop a recording, a sharing or a guidance;
 * once it ended, « ToolMap va se fermer pour s'installer. Rouvrez-le ensuite. » with « Plus tard ».
 */
@Composable
fun UpdateHeldDialog(
    held: HeldInstall,
    onLater: () -> Unit,
    onInstall: () -> Unit,
) {
    val (text, later) =
        when (held.hold) {
            UpdateHold.RECORDING -> R.string.update_held_recording to R.string.update_held_recording_later
            UpdateHold.SHARING -> R.string.update_held_sharing to R.string.update_held_sharing_later
            UpdateHold.GUIDING -> R.string.update_held_guiding to R.string.update_held_guiding_later
            UpdateHold.NONE -> R.string.update_closes to R.string.update_later
        }
    AlertDialog(
        onDismissRequest = onLater,
        title = {
            val emoji = stringResource(R.string.update_emoji_ready)
            Text("$emoji ${stringResource(R.string.update_held_title, held.version)}")
        },
        text = { Text(stringResource(text)) },
        confirmButton = { TextButton(onClick = onInstall) { Text(stringResource(R.string.update_install)) } },
        dismissButton = { TextButton(onClick = onLater) { Text(stringResource(later)) } },
    )
}

/** « 📵 Pas pour ce téléphone » (P41.18.9, aperçu 29): Android refused the version; it is no longer offered. */
@Composable
fun UpdateNotForPhoneDialog(
    version: String,
    installed: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { EmojiIcon(stringResource(R.string.update_emoji_unfit)) },
        title = { Text(stringResource(R.string.update_not_for_phone_title)) },
        text = { Text(stringResource(R.string.update_not_for_phone, version, installed)) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } },
    )
}

/** « 🎉 ToolMap 0.4.293 installée · Voir ce qui a changé · Nouveautés » (P41.18.5, aperçu 25). */
@Composable
fun UpdateInstalledBanner(
    version: String,
    onWhatsNew: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) = BannerPill(
    emoji = stringResource(R.string.update_emoji_installed),
    title = stringResource(R.string.update_installed_title, version),
    sub = stringResource(R.string.update_installed_sub),
    action = stringResource(R.string.update_installed_action),
    onAction = onWhatsNew,
    onDismiss = onDismiss,
    modifier = modifier,
)

/** « 📵 La 0.5.0 ne va pas sur ce téléphone · Il faut Android 9 · vous gardez la 0.4.293 » (answer 9, aperçu 27). */
@Composable
fun UpdateUnfitBanner(
    ui: UpdateUi,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unfit = ui.unfit ?: return
    val minSdk = unfit.apk.requirements?.minSdk ?: return
    if (unfit.cause != UnfitCause.ANDROID_TOO_OLD) return
    BannerPill(
        emoji = stringResource(R.string.update_emoji_unfit),
        title = stringResource(R.string.update_unfit_title, unfit.apk.version.toString()),
        sub = stringResource(R.string.update_unfit_sub_android, AndroidVersions.name(minSdk), ui.installed),
        action = null,
        onAction = {},
        onDismiss = onDismiss,
        modifier = modifier,
    )
}

/** A banner of the map like the one of the offer: an emoji in place of the icon, two lines, an action, ✕. */
@Composable
private fun BannerPill(
    emoji: String,
    title: String,
    sub: String,
    action: String?,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MapPill(modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EmojiIcon(emoji)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (action != null) TextButton(onClick = onAction) { Text(action) }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.action_close))
            }
        }
    }
}

/** An emoji in place of a 24 dp icon: 20 sp, about 22 dp drawn (§ 6). */
@Composable
fun EmojiIcon(emoji: String) {
    Text(emoji, fontSize = 20.sp, lineHeight = 24.sp)
}

/**
 * A line led by an emoji: when it runs onto a second line, the text lines up under the text, not under the emoji
 * (hanging indent, § 3.5); in the dialogs, the text keeps Material's colour.
 */
@Composable
fun EmojiLine(
    emoji: String,
    text: AnnotatedString,
    style: TextStyle = LocalTextStyle.current,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(emoji, style = style)
        Text(text, style = style, modifier = Modifier.weight(1f))
    }
}

/**
 * The download (variant B): its bar and its figures, « Annuler ». Closed, the download goes on in the notification.
 * After a cut, « 📶 Réseau coupé à 21 Mo sur 34… » (P41.18.2, aperçu 35); at its end « 📦 Installation… » (P41.18.4,
 * aperçu 37). After an error that is not a cut, the same dialog says so and offers to try again; a phone without room
 * gets its own text, « Pas assez de place » (variant A of 2026-10-29).
 */
@Composable
fun UpdateProgressDialog(
    download: UpdateDownload,
    failed: Boolean,
    noSpace: Boolean,
    interrupted: Boolean,
    installing: Boolean,
    onHide: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onDismissFailed: () -> Unit,
) {
    val context = LocalContext.current
    if (installing && !failed) {
        AlertDialog(
            onDismissRequest = onHide,
            title = {
                val emoji = stringResource(R.string.update_emoji_ready)
                Text("$emoji ${stringResource(R.string.update_installing_title)}")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        color = MaterialTheme.toolMap.accent,
                    )
                    Text(stringResource(R.string.update_closes))
                }
            },
            confirmButton = {},
        )
        return
    }
    AlertDialog(
        onDismissRequest = if (failed) onDismissFailed else onHide,
        title = {
            Text(
                if (failed && noSpace) {
                    stringResource(R.string.update_no_space_title)
                } else {
                    stringResource(R.string.update_progress_title, download.version)
                },
            )
        },
        text = {
            if (failed && noSpace) {
                val needed = UpdateDecision.neededBytes(download.totalBytes, download.doneBytes)
                val room = fileSize(context, UpdateDecision.roomFor(needed))
                Text(stringResource(R.string.update_no_space, room, download.version))
            } else if (failed) {
                Text(stringResource(R.string.update_failed))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val total = download.totalBytes
                    val scheme = MaterialTheme.colorScheme
                    LinearProgressIndicator(
                        progress = { if (total > 0) (download.doneBytes.toFloat() / total).coerceIn(0f, 1f) else 0f },
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        color = if (interrupted) scheme.onSurfaceVariant else MaterialTheme.toolMap.accent,
                    )
                    if (interrupted) {
                        EmojiLine(
                            stringResource(R.string.update_emoji_cut),
                            AnnotatedString(
                                stringResource(
                                    R.string.update_cut,
                                    megabytes(download.doneBytes),
                                    megabytes(total),
                                ),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    } else {
                        Text(
                            stringResource(
                                R.string.update_progress_bytes,
                                fileSize(context, download.doneBytes),
                                fileSize(context, total),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        },
        confirmButton = {
            when {
                failed -> TextButton(onClick = onRetry) { Text(stringResource(R.string.update_retry)) }
                interrupted -> TextButton(onClick = onHide) { Text(stringResource(R.string.action_close)) }
                else -> TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
            }
        },
        dismissButton =
            when {
                failed -> {
                    { TextButton(onClick = onDismissFailed) { Text(stringResource(R.string.action_close)) } }
                }

                interrupted -> {
                    { TextButton(onClick = onCancel) { Text(stringResource(R.string.update_cancel_update)) } }
                }

                else -> {
                    null
                }
            },
    )
}

/** Whole megabytes, as the aperçu 35 writes them (« 21 Mo sur 34 »). */
private fun megabytes(bytes: Long): Int = (bytes / MEGABYTE).toInt()

private const val MEGABYTE = 1_000_000L

/** « Installation refusée » (common to variants B to E): Android would not replace the app; why, and what to do. */
@Composable
fun UpdateRefusedDialog(
    version: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = WARNING) },
        title = { Text(stringResource(R.string.update_refused_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.update_refused_why, version))
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Medium)) {
                            append(stringResource(R.string.update_refused_once))
                        }
                        append(' ')
                        append(stringResource(R.string.update_refused_steps, version))
                    },
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } },
    )
}

/** « La **0.4.293** est là (15 déc.) · 34 Mo » (aperçu 22). */
private fun offerLine(
    head: String,
    version: String,
    tail: String,
    day: String?,
    size: String,
): AnnotatedString =
    buildAnnotatedString {
        append(head)
        append(' ')
        withStyle(SpanStyle(fontWeight = FontWeight.Medium)) { append(version) }
        append(' ')
        append(tail)
        if (day != null) append(" ($day)")
        append(" · ")
        append(size)
    }

/** « Label : value », the value in bold, and a note after it in brackets. */
private fun labelled(
    label: String,
    value: String,
    note: String? = null,
): AnnotatedString =
    buildAnnotatedString {
        append(label)
        append(' ')
        withStyle(SpanStyle(fontWeight = FontWeight.Medium)) { append(value) }
        if (note != null) append(" ($note)")
    }

/** The day a version was published, « 29 oct. »; empty when GitHub did not give it. */
private fun day(apk: PublishedApk): String? =
    apk.publishedAt?.let { text ->
        // The date comes from GitHub: one it would give in another form is left out.
        catchExpected("update.published_day", DateTimeParseException::class) {
            Instant
                .parse(text)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
        }.getOrNull()
    }

private fun timeOfDay(
    context: Context,
    millis: Long,
): String = DateFormat.getTimeFormat(context).format(Date(millis))

private fun fileSize(
    context: Context,
    bytes: Long,
): String = Formatter.formatShortFileSize(context, bytes)

/** The amber of the warnings (« Installation refusée »), as in the previews. */
private val WARNING = Color(0xFFB26A00)

internal const val UPDATES_ON_LAUNCH_SWITCH_TAG = "updates-on-launch-switch"
