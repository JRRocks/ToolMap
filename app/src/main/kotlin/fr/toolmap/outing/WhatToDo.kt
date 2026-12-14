package fr.toolmap.outing

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.geo.CoordinateFormat
import fr.toolmap.core.geo.LonLat
import fr.toolmap.core.p2p.OutingWay
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.record.TrackActivity
import fr.toolmap.core.sortie.RescueFacts
import fr.toolmap.core.sortie.RescueInfo
import fr.toolmap.core.sortie.RescueScript
import fr.toolmap.map.MenuIcons
import fr.toolmap.ui.GroupBlock
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.OutlinedButton
import fr.toolmap.ui.theme.TextButton
import kotlin.math.cos

/** What « Que faire » writes (image 25), from what the watcher's phone received. */
data class WhatToDoTexts(
    /** « Retour prévu 17:00 · alarme 17:30 », under the title. */
    val subtitle: String,
    /** « 16:42, il y a 49 min », `null` without a position. */
    val lastAt: String?,
    /** « 45.92824, 6.87491 », each coordinate on one line. */
    val lastPosition: String?,
    /** « Précision ±8 m · altitude 1108 m · batterie 4 % », the values received only. */
    val lastDetails: String?,
    /** « Prévu : … », `null` without a way. */
    val planned: String?,
    /** The walker's phone number, when given. */
    val phone: String?,
    /** « Quoi dire au 112 ». */
    val script: String,
)

fun whatToDoTexts(
    resources: Resources,
    w: Watched,
    nowMs: Long,
): WhatToDoTexts {
    val o = w.outing
    val fix = w.lastFix
    val rescue = RescueInfo.unpack(o.rescueText)
    val target = (o.way as? OutingWay.Target)?.at
    val minutes = fix?.let { ((nowMs / MS_PER_S - it.timeSec).coerceAtLeast(0) / 60).toInt() }
    val details =
        fix?.let {
            listOfNotNull(
                it.accuracyM?.let { a -> resources.getString(R.string.outing_todo_accuracy, a) },
                it.altM?.let { a -> resources.getString(R.string.outing_todo_altitude, a) },
                it.battery?.let { b -> resources.getString(R.string.outing_todo_battery, b) },
            ).joinToString(" · ").ifEmpty { null }
        }
    val plannedParts =
        listOfNotNull(
            target?.let { resources.getString(R.string.outing_todo_target, RescueScript.both(it.lat, it.lon)) },
            o.wayText.takeIf { it.isNotBlank() }?.let { "« ${it.trim()} »" },
        )
    val activity = TrackActivity.entries.getOrNull(o.activity - 1)
    val script =
        RescueScript.write(
            RescueFacts(
                persons = o.persons.takeIf { it > 0 },
                activity = activity,
                returnAt = clock(o.returnSec * MS_PER_S),
                startPlace =
                    o.startName.takeIf {
                        it.isNotBlank()
                    }?.let { resources.getString(R.string.turn_at_named, it) },
                startLat = o.startLat,
                startLon = o.startLon,
                lastAt = fix?.let { clock(it.timeSec * MS_PER_S) },
                lastLat = fix?.lat,
                lastLon = fix?.lon,
                lastEle = fix?.altM?.toDouble(),
                target =
                    target?.let {
                        resources.getString(R.string.outing_todo_target_point, RescueScript.both(it.lat, it.lon))
                    },
                sameWayBack = target != null,
                vehicle = rescue.vehicle.takeIf { it.isNotBlank() },
                equipment = rescue.equipment.takeIf { it.isNotBlank() },
            ),
        )
    return WhatToDoTexts(
        subtitle =
            resources.getString(
                R.string.outing_todo_subtitle,
                clock(o.returnSec * MS_PER_S),
                clock(w.ringSec * MS_PER_S),
            ),
        lastAt =
            fix?.let {
                resources.getString(
                    R.string.outing_todo_last_at,
                    clock(it.timeSec * MS_PER_S),
                    age(
                        resources,
                        minutes ?: 0,
                    ),
                )
            },
        lastPosition = fix?.let { unbroken(CoordinateFormat.decimalDegrees(it.lat, it.lon)) },
        lastDetails = details,
        planned =
            plannedParts.takeIf {
                it.isNotEmpty()
            }?.let { resources.getString(R.string.outing_todo_planned, it.joinToString(" ; ")) },
        phone = rescue.phone.takeIf { it.isNotBlank() },
        script = script,
    )
}

/** « il y a 49 min », « il y a 2 h 05 ». */
private fun age(
    resources: Resources,
    minutes: Int,
): String =
    if (minutes < 60) {
        resources.getString(R.string.outing_todo_age_min, minutes)
    } else {
        resources.getString(R.string.outing_todo_age_h, minutes / 60, minutes % 60)
    }

/** Each coordinate on one line: no-break spaces inside it, a break allowed only after the comma. */
private fun unbroken(coordinates: String) = coordinates.split(", ").joinToString(", ") { it.replace(' ', ' ') }

/**
 * « Que faire » (P41.8.4, image 25), opened by « Je m'en occupe »: the last position received and the planned way,
 * « Appeler le 112 » (the dialer opens, nothing is called without you), « Appeler Pixel 7 » when a number was given,
 * and « Quoi dire au 112 » with « Copier ». Without network, it shows what the phone received.
 */
@Composable
fun WhatToDoScreen(
    w: Watched,
    texts: WhatToDoTexts,
    onCall: (String) -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier
            .fillMaxSize()
            .background(scheme.surfaceContainerLow)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
    ) {
        GroupBlock(
            rows =
                listOf {
                    Column {
                        LastPositionPicture(w)
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            Text(
                                stringResource(R.string.outing_todo_last),
                                style = MaterialTheme.typography.labelLarge,
                                color = scheme.primary,
                            )
                            Text(
                                texts.lastAt ?: stringResource(R.string.outing_watch_no_fix),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            texts.lastPosition?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
                            texts.lastDetails?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                            }
                            texts.planned?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                        }
                    }
                },
        )
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onCall(EMERGENCY) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.outing_todo_call_112))
            }
            texts.phone?.let { phone ->
                OutlinedButton(onClick = { onCall(phone) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.outing_todo_call, w.walkerName))
                }
            }
        }
        GroupBlock(
            rows =
                listOf {
                    Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text(
                                stringResource(R.string.outing_todo_script),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = { onCopy(texts.script) }) {
                                Icon(MenuIcons.Copy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.outing_todo_copy))
                            }
                        }
                        Text(
                            texts.script,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(end = 8.dp, bottom = 10.dp),
                        )
                    }
                },
        )
    }
}

/**
 * The small picture of « Que faire »: the planned way (a line, or the objective) from the start, the start, and the
 * last position received, faded as an old position on the map. Drawn without a map behind it.
 */
@Composable
private fun LastPositionPicture(w: Watched) {
    val o = w.outing
    val way: List<LonLat> =
        when (val v = o.way) {
            is OutingWay.Line -> v.segments().flatten()
            is OutingWay.Target -> listOf(LonLat(o.startLon, o.startLat), v.at)
            OutingWay.None -> emptyList()
        }
    val fix = w.lastFix?.let { LonLat(it.lon, it.lat) }
    val all = way + listOfNotNull(LonLat(o.startLon, o.startLat), fix)
    val line = MaterialTheme.colorScheme.tertiary
    val start = MaterialTheme.colorScheme.primary
    val member = MaterialTheme.colorScheme.error
    Canvas(Modifier.fillMaxWidth().height(PICTURE).background(MaterialTheme.colorScheme.surfaceVariant)) {
        if (all.size < 2) return@Canvas
        val k = cos(Math.toRadians(all.map { it.lat }.average()))
        val xs = all.map { it.lon * k }
        val ys = all.map { it.lat }
        val span = maxOf(xs.max() - xs.min(), ys.max() - ys.min()).takeIf { it > 0 } ?: 1e-4
        val pad = 24.dp.toPx()
        val scale = minOf((size.width - 2 * pad) / span, (size.height - 2 * pad) / span)
        val cx = (xs.max() + xs.min()) / 2
        val cy = (ys.max() + ys.min()) / 2

        fun at(p: LonLat) =
            Offset(
                (size.width / 2 + (p.lon * k - cx) * scale).toFloat(),
                (size.height / 2 - (p.lat - cy) * scale).toFloat(),
            )
        if (way.size >= 2) {
            val path = Path()
            way.forEachIndexed { i, p ->
                at(p).let {
                    if (i ==
                        0
                    ) {
                        path.moveTo(it.x, it.y)
                    } else {
                        path.lineTo(it.x, it.y)
                    }
                }
            }
            drawPath(path, line, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        drawCircle(start, 6.dp.toPx(), at(LonLat(o.startLon, o.startLat)))
        fix?.let {
            drawCircle(member.copy(alpha = FADED), 12.dp.toPx(), at(it))
            drawCircle(Color.White, 12.dp.toPx(), at(it), style = Stroke(2.dp.toPx()))
        }
    }
}

/** Opens the dialer with [number]: nothing is called without the watcher (`ACTION_DIAL`, no `CALL_PHONE`). */
fun dial(
    context: Context,
    number: String,
) {
    catchExpected("outing.todo.dial", android.content.ActivityNotFoundException::class) {
        context.startActivity(
            Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

/** « Copier »: the text of « Quoi dire au 112 » to the clipboard. */
fun copy(
    context: Context,
    text: String,
) {
    context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("112", text))
}

private const val EMERGENCY = "112"
private const val FADED = 0.45f
private val PICTURE = 150.dp
private const val MS_PER_S = 1_000L
