package fr.toolmap.navigate

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import fr.toolmap.MainActivity
import fr.toolmap.R
import fr.toolmap.alert.AlertController
import fr.toolmap.alert.AndroidAlertNotifier
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.sortie.TurnaroundPhase
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.record.RecordingController
import fr.toolmap.service.BackgroundNotification
import fr.toolmap.service.ServiceWakeLock
import fr.toolmap.ui.Formats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/**
 * Keeps « Aller vers un point » going with the screen off (P30.3, ADR-093): foreground (service type `location`, like
 * the alerts) with a partial wake lock, and its line in ToolMap's notification, « Vers Refuge du Pré · 3,1 km ·
 * arrivée 15:20 » with « Arrêter ». The navigation itself is [GoToController]'s; the service stops with it.
 */
@AndroidEntryPoint
class GoToService : Service() {
    @Inject
    lateinit var controller: GoToController

    @Inject
    lateinit var settings: SettingsStore

    @Inject
    lateinit var turnaround: TurnaroundController

    @Inject
    lateinit var recording: RecordingController

    @Inject
    lateinit var alerts: AlertController

    private val notifier by lazy { AndroidAlertNotifier(this, settings) }
    private val turnTexts by lazy { TurnaroundTexts(resources) }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observer: Job? = null
    private val wakeLock by lazy { ServiceWakeLock(this, "ToolMap:goto") }
    private var lastText = ""
    private val notice = TurnNotice()
    private val clock = DateTimeFormatter.ofPattern("HH:mm")

    override fun onBind(intent: Intent?): IBinder? = null

    private fun locationServiceType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION else 0

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        if (intent?.action == ACTION_STOP) {
            controller.stop()
            stopSelf()
            return START_NOT_STICKY
        }
        // « Continuer » and « Revenir par le même chemin » of a notification of the turnaround time (P41.6.6).
        if (intent?.action == ACTION_CONTINUE) {
            turnaround.silence()
            notifier.clearTurnaround()
            return START_NOT_STICKY
        }
        if (intent?.action == ACTION_RETURN) {
            notifier.clearTurnaround()
            recording.state.value.trackId?.let { id ->
                controller.stop()
                alerts.followBack(id)
            }
            return START_NOT_STICKY
        }
        try {
            ServiceCompat.startForeground(
                this,
                BackgroundNotification.NOTIFICATION_ID,
                BackgroundNotification.put(this, BackgroundNotification.Part.GOTO, line()),
                locationServiceType(),
            )
        } catch (e: SecurityException) {
            // No location permission: the navigation stays on screen only.
            Problems.expected("goto.service.foreground", e)
            stopSelf()
            return START_NOT_STICKY
        }
        wakeLock.hold()
        observe()
        return START_NOT_STICKY
    }

    private fun observe() {
        if (observer != null) return
        observer =
            scope.launch {
                launch { turnaround.ui.collect { turn -> catchReported("goto.turn.notify") { onTurn(turn) } } }
                controller.ui.combine(turnaround.ui) { ui, turn -> ui to turn }.collect { (ui, turn) ->
                    if (ui.target == null || ui.previewing) {
                        notice.reset()
                        notifier.clearTurnaround()
                        stopSelf()
                        return@collect
                    }
                    wakeLock.hold()
                    val text = turnTexts.background(textFor(ui), turn?.state)
                    if (text != lastText) {
                        lastText = text
                        BackgroundNotification.update(this@GoToService, BackgroundNotification.Part.GOTO, line())
                    }
                }
            }
    }

    /** The notification of a new state of the turnaround time, once per state and per outing (§ 2.5). */
    private fun onTurn(turn: TurnaroundUi?) {
        if (turn == null || turn.state.silenced) {
            notice.reset()
            return
        }
        val step =
            notice.next(turn.state.notify, turn.state.phase) {
                turnTexts.notification(turn.state, it, turn.nowMs)
            }
        when (step) {
            null -> {
                return
            }

            is TurnNotice.Step.Raise -> {
                notifier.raiseTurnaround(step.text.first, step.text.second, turnActions(turn, step.phase))
            }

            is TurnNotice.Step.Update -> {
                // Only the one still on the screen: one the walker swiped away stays away.
                if (notifier.turnaroundShown()) {
                    notifier.raiseTurnaround(
                        step.text.first,
                        step.text.second,
                        turnActions(turn, step.phase),
                        quiet = true,
                    )
                }
            }

            TurnNotice.Step.Clear -> {
                notifier.clearTurnaround()
            }
        }
    }

    private fun turnActions(
        turn: TurnaroundUi,
        phase: TurnaroundPhase,
    ): List<NotificationCompat.Action> =
        buildList {
            if (phase == TurnaroundPhase.NOW) add(action(ACTION_CONTINUE, R.string.turn_continue))
            if (turn.recording) add(action(ACTION_RETURN, R.string.turn_return_same_way))
            if (phase != TurnaroundPhase.NOW) add(openAction())
        }

    private fun action(
        name: String,
        label: Int,
    ): NotificationCompat.Action =
        NotificationCompat.Action(
            0,
            getString(label),
            PendingIntent.getService(
                this,
                name.hashCode(),
                Intent(this, GoToService::class.java).setAction(name),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            ),
        )

    /** « Détails »: the sheet « Heure de demi-tour » over the map (P41.6.7). */
    private fun openAction(): NotificationCompat.Action =
        NotificationCompat.Action(
            0,
            getString(R.string.turn_notify_details),
            PendingIntent.getActivity(
                this,
                ACTION_DETAILS.hashCode(),
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    .putExtra(TurnaroundController.EXTRA_DETAILS, true),
                PendingIntent.FLAG_IMMUTABLE,
            ),
        )

    private fun textFor(ui: GoToUi): String {
        val name = ui.target?.name ?: getString(R.string.target_unnamed)
        val formats = Formats(settings.settings.value)
        val progress = ui.progress
        val left = progress?.remainingMeters ?: ui.guidance?.distanceMeters
        val eta = progress?.remainingMillis?.let { clock.format(Instant.ofEpochMilli(ui.nowMillis + it).atZone(ZONE)) }
        return when {
            ui.arrived -> getString(R.string.goto_background_arrived, name)
            left == null -> getString(R.string.goto_background_waiting, name)
            eta != null -> getString(R.string.goto_background_eta, name, formats.distance(left), eta)
            else -> getString(R.string.goto_background, name, formats.distance(left))
        }
    }

    /** The navigation's line in ToolMap's notification; its button stops it. */
    private fun line(): BackgroundNotification.Line {
        val stop =
            PendingIntent.getService(
                this,
                ACTION_STOP.hashCode(),
                Intent(this, GoToService::class.java).setAction(ACTION_STOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        return BackgroundNotification.Line(
            lastText.ifEmpty { turnTexts.background(textFor(controller.ui.value), turnaround.ui.value?.state) },
            getString(R.string.goto_stop),
            stop,
        )
    }

    override fun onDestroy() {
        wakeLock.release()
        scope.cancel()
        BackgroundNotification.remove(this, BackgroundNotification.Part.GOTO)
        super.onDestroy()
    }

    companion object {
        private const val ACTION_STOP = "fr.toolmap.navigate.STOP"
        private const val ACTION_CONTINUE = "fr.toolmap.navigate.TURN_CONTINUE"
        private const val ACTION_RETURN = "fr.toolmap.navigate.TURN_RETURN"
        private const val ACTION_DETAILS = "fr.toolmap.navigate.TURN_DETAILS"
        private val ZONE: ZoneId = ZoneId.systemDefault()
    }
}

/** The service and the vibration of [GoToController], on Android. */
class AndroidGoToPlatform(
    private val context: Context,
) : GoToPlatform {
    /** A refusal (the app is not in the foreground) keeps the navigation on screen only. */
    override fun startService() {
        // ForegroundServiceStartNotAllowedException (Android 12+) is an IllegalStateException.
        catchExpected("goto.service.start", IllegalStateException::class, SecurityException::class) {
            ContextCompat.startForegroundService(context, Intent(context, GoToService::class.java))
        }
    }

    override fun stopService() {
        // Stopping the app's own service is not refused: a failure is a bug.
        catchReported("goto.service.stop") { context.stopService(Intent(context, GoToService::class.java)) }
    }

    override fun vibrate() {
        val vibrator =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ContextCompat.getSystemService(context, VibratorManager::class.java)?.defaultVibrator
            } else {
                ContextCompat.getSystemService(context, Vibrator::class.java)
            }
        if (vibrator?.hasVibrator() == true) {
            // The permission is in the manifest and the pattern fixed: a failure is a bug.
            catchReported("goto.vibrate") {
                vibrator.vibrate(VibrationEffect.createWaveform(OFF_ROUTE_PATTERN, NO_REPEAT))
            }
        }
    }

    private companion object {
        /** Two short pulses: « vous quittez le chemin ». */
        val OFF_ROUTE_PATTERN = longArrayOf(0, 180, 120, 180)
        const val NO_REPEAT = -1
    }
}
