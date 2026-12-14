package fr.toolmap.outing

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import fr.toolmap.R
import fr.toolmap.core.eventlog.EventLog
import fr.toolmap.core.track.Geodesy
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.ui.Formats
import fr.toolmap.ui.ToolMapTopBar
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.OutlinedButton
import fr.toolmap.ui.theme.ToolMapTheme
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/** What the screen of the alarm says (image 23). */
data class AlarmTexts(
    val title: String,
    val body: String,
)

/**
 * « Pixel 7 n'est pas de retour », « Retour prévu à 17:00 (marge 30 min). Dernière position reçue à 16:42, à 0,74 km
 * du départ. » (image 23); without a position, the second sentence is left out.
 */
fun alarmTexts(
    resources: android.content.res.Resources,
    w: Watched,
    formats: Formats,
): AlarmTexts {
    val o = w.outing
    val returnLine = resources.getString(R.string.outing_alarm_return, clock(o.returnSec * MS_PER_S), o.marginMin)
    val fix = w.lastFix
    val body =
        if (fix == null) {
            returnLine
        } else {
            val meters = Geodesy.distance(fix.lat, fix.lon, o.startLat, o.startLon)
            val name = o.startName.takeIf { it.isNotBlank() }
            returnLine + "\n" +
                if (name == null) {
                    resources.getString(
                        R.string.outing_alarm_last_fix,
                        clock(fix.timeSec * MS_PER_S),
                        formats.distance(meters),
                    )
                } else {
                    resources.getString(
                        R.string.outing_alarm_last_fix_named,
                        clock(fix.timeSec * MS_PER_S),
                        formats.distance(meters),
                        name,
                    )
                }
        }
    return AlarmTexts(resources.getString(R.string.outing_watch_ring_title, w.walkerName), body)
}

/** The watcher's alarm in full screen, as an alarm clock (P41.8.4, image 23). */
@Composable
fun OutingAlarmScreen(
    nowMs: Long,
    texts: AlarmTexts,
    onHandle: () -> Unit,
    onFinished: () -> Unit,
    onPostpone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val time = Instant.ofEpochMilli(nowMs).atZone(ZoneId.systemDefault())
    val locale = LocalConfiguration.current.locales[0]
    Column(
        modifier.fillMaxSize().background(scheme.surface).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(72.dp))
        Text(HHMM.format(time), style = MaterialTheme.typography.displayLarge, color = scheme.onSurface)
        Text(
            DAY.withLocale(locale).format(time),
            style = MaterialTheme.typography.titleMedium,
            color = scheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(36.dp))
        Box(
            Modifier.size(88.dp).clip(CircleShape).background(scheme.errorContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                SettingsIcons.NotificationsActive,
                contentDescription = null,
                tint = scheme.onErrorContainer,
                modifier = Modifier.size(44.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(texts.title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            texts.body,
            style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        Spacer(Modifier.weight(1f))
        Button(onClick = onHandle, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(R.string.outing_alarm_handle), style = MaterialTheme.typography.titleMedium)
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 40.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(onClick = onFinished, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Text(stringResource(R.string.outing_watch_finished))
            }
            OutlinedButton(onClick = onPostpone, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Text(stringResource(R.string.outing_alarm_postpone))
            }
        }
    }
}

/**
 * The screen of the alarm (P41.8.4), shown over the lock screen by the full-screen notification when Android allows
 * it, else opened by a touch on the insistent notification. The first button stops the sound.
 */
@AndroidEntryPoint
class OutingAlarmActivity : ComponentActivity() {
    @Inject
    lateinit var watch: WatchController

    @Inject
    lateinit var settings: SettingsStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
        }
        val id = intent.getLongExtra(WatchActionReceiver.EXTRA_OUTING, 0L)
        // « Je m'en occupe » of the notification opens « Que faire » at once.
        val handledAtStart = intent.getBooleanExtra(EXTRA_HANDLE, false)
        if (handledAtStart && savedInstanceState == null) watch.handle(id)
        EventLog.event("outing.alarm.screen", "handle" to handledAtStart)
        setContent {
            val all by watch.alarms.collectAsStateWithLifecycle()
            val app by settings.settings.collectAsStateWithLifecycle()
            val w = all.firstOrNull { it.outing.id == id }
            var handled by rememberSaveable { mutableStateOf(handledAtStart) }
            var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(TICK_MS)
                    now = System.currentTimeMillis()
                }
            }
            // Closed meanwhile (the walker ended it, or another phone): nothing to show.
            LaunchedEffect(w == null) { if (w == null) finish() }
            ToolMapTheme {
                if (w != null && handled) {
                    Scaffold(
                        topBar = {
                            ToolMapTopBar(
                                title = stringResource(R.string.outing_watch_ring_title, w.walkerName),
                                subtitle = whatToDoTexts(resources, w, now).subtitle,
                                onBack = ::finish,
                            )
                        },
                    ) { inner ->
                        WhatToDoScreen(
                            w = w,
                            texts = whatToDoTexts(resources, w, now),
                            onCall = { dial(this, it) },
                            onCopy = { copy(this, it) },
                            modifier = Modifier.padding(inner),
                        )
                    }
                } else if (w != null) {
                    OutingAlarmScreen(
                        nowMs = now,
                        texts = alarmTexts(resources, w, Formats(app)),
                        onHandle = {
                            watch.handle(id)
                            handled = true
                        },
                        onFinished = {
                            watch.finish(id)
                            finish()
                        },
                        onPostpone = {
                            watch.postpone(id)
                            finish()
                        },
                        modifier = Modifier.safeDrawingPadding(),
                    )
                }
            }
        }
    }

    companion object {
        /** Opens « Que faire » at once: « Je m'en occupe » touched in the notification. */
        const val EXTRA_HANDLE = "handle"
        private const val TICK_MS = 10_000L
    }
}

private val HHMM: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val DAY: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE d MMMM")
private const val MS_PER_S = 1_000L
