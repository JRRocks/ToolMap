package fr.toolmap.weather

import android.app.NotificationManager
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.toolmap.alert.AndroidAlertNotifier
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.settings.AlertSettings
import fr.toolmap.core.settings.PressureUnit
import fr.toolmap.core.weather.DropAlert
import fr.toolmap.core.weather.PressureTendency
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.weather.WatchSensors
import fr.toolmap.data.weather.WeatherService
import fr.toolmap.data.weather.WeatherStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import java.io.PrintWriter
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale
import javax.inject.Inject

/**
 * `adb shell dumpsys activity fr.toolmap/.MainActivity weather <command> [value]`: the testing tools of the weather
 * barometer (P41.3.7, `BuildConfig.DEV_TOOLS` only, `docs/specs/barometer-weather.md` § 11.2), for
 * `tools/emulator/baro.sh` and for a trial by hand. Each command answers on one line, `weather <command> …`:
 *
 * - `story`: the 72 hours of the previews in place of the history, their last point now, their alert already given
 *   2 h 05 min before (the bell);
 * - `drop [hPa]`: the last 3 hours rebuilt into a drop of that much (the alert threshold + 1 hPa by default), the last
 *   point taken as a measure's would be: the notification and the banner when the alert is armed (once per episode);
 * - `rise [hPa]`: the same, up by 1 hPa by default: the alert is armed again;
 * - `clear`: no history, the alert armed, no bell;
 * - `status`: the history and the state of its last point, the tendency, the alert (armed, the bell, the notification
 *   and the banner shown) and the settings of the barometer;
 * - `unit hpa|mmhg|inhg`, `alert on|off`, `watch on|off`: the settings « Unité de pression », « Alerte de chute de
 *   pression » and « Mesurer aussi GPS éteint »;
 * - `sensor`: the median pressure the barometer reads over 2 s (on an emulator, `adb emu sensor set pressure …`).
 *
 * The history of the phone is lost: the commands replace it. The dump runs on the main thread: it waits for the weather
 * service, which works on its own threads, at most [ANSWER_MILLIS] (Android gives a dump 5 s).
 */
class WeatherTestTool
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val weather: WeatherService,
        private val settings: SettingsStore,
        private val alerts: PressureAlerts,
    ) {
        private val sensors: WatchSensors by lazy { AndroidWatchSensors(context) }

        /** Answers the command of [args] that follows [DUMP_ARGUMENT]; `false` when [args] are not for it. */
        fun dump(
            args: Array<out String>,
            writer: PrintWriter,
        ): Boolean {
            val at = args.indexOf(DUMP_ARGUMENT)
            if (at < 0) return false
            val command = args.getOrNull(at + 1).orEmpty()
            val value = args.getOrNull(at + 2)
            val answer =
                catchReported("weather.trial") {
                    runBlocking { withTimeoutOrNull(ANSWER_MILLIS) { answer(command, value) } } ?: "timeout"
                }.getOrElse { "failed ${it.javaClass.simpleName}" }
            writer.println("$DUMP_ARGUMENT $command $answer".replace("  ", " "))
            return true
        }

        private suspend fun answer(
            command: String,
            value: String?,
        ): String =
            when (command) {
                "story" -> story()
                "drop" -> amount(value, threshold() + 1.0)?.let { change(-it) } ?: USAGE
                "rise" -> amount(value, 1.0)?.let { change(it) } ?: USAGE
                "clear" -> clear()
                "status" -> status(loaded())
                "unit" -> unit(value)
                "alert" -> switch(value) { on -> alertSettings { it.copy(pressureDropEnabled = on) } }
                "watch" -> switch(value) { on -> alertSettings { it.copy(pressureWatchWithoutGps = on) } }
                "sensor" -> sensor()
                else -> USAGE
            }

        private suspend fun story(): String {
            val json =
                context.assets
                    .open(WeatherTrial.STORY_ASSET)
                    .bufferedReader()
                    .use { it.readText() }
            val story = WeatherTrial.story(json, minuteNow())
            weather.replaceHistory(story.points, alertArmed = false, lastAlertMinute = story.alertMinute)
            return "done ${status(weather.status.value)}"
        }

        private suspend fun change(deltaHpa: Double): String {
            val change = WeatherTrial.change(loaded().points, minuteNow(), deltaHpa)
            val update = weather.replaceHistory(change.history, then = change.last)
            val tendency = update?.tendency?.changeHpa?.let(::signed) ?: "-"
            return "change=$tendency alert=${yesNo(update?.alert == true)} ${status(weather.status.value)}"
        }

        private suspend fun clear(): String {
            weather.replaceHistory(emptyList(), alertArmed = true, lastAlertMinute = null)
            return "done ${status(weather.status.value)}"
        }

        private fun status(status: WeatherStatus): String {
            val points = status.points
            val last = points.lastOrNull()?.minute
            val chosen = settings.settings.value
            return listOf(
                "points=${points.size}",
                "from=${points.firstOrNull()?.minute?.let(::clock) ?: "-"}",
                "to=${last?.let(::clock) ?: "-"}",
                "state=${points.lastOrNull()?.state?.name?.lowercase(Locale.ROOT) ?: "-"}",
                "level=${last?.let { PressureTendency.level(points, it) }?.let(::hpa) ?: "-"}",
                "change=${last?.let { PressureTendency.change(points, it) }?.let(::signed) ?: "-"}",
                "armed=${yesNo(status.alertArmed)}",
                "bell=${status.lastAlertMinute?.let(::clock) ?: "-"}",
                "notification=${yesNo(notified())}",
                "banner=${yesNo(alerts.banner.value != null)}",
                "alert=${onOff(chosen.alerts.pressureDropEnabled)}",
                "threshold=${hpa(chosen.alerts.pressureDropHpa)}",
                "watch=${onOff(chosen.alerts.pressureWatchWithoutGps)}",
                "unit=${chosen.pressure.name.lowercase(Locale.ROOT)}",
            ).joinToString(" ")
        }

        /** The notification of a drop is in the shade (Android's own list, not the app's belief). */
        private fun notified(): Boolean =
            context
                .getSystemService(NotificationManager::class.java)
                ?.activeNotifications
                .orEmpty()
                .any {
                    it.tag == AndroidAlertNotifier.PRESSURE_TAG &&
                        it.id == AndroidAlertNotifier.PRESSURE_ID &&
                        it.notification.channelId == AndroidAlertNotifier.PRESSURE_CHANNEL_ID
                }

        private fun unit(value: String?): String {
            val unit = PressureUnit.entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: return USAGE
            settings.update { it.copy(pressure = unit) }
            return "unit=${unit.name.lowercase(Locale.ROOT)}"
        }

        private suspend fun sensor(): String {
            val reading = sensors.measure() ?: return "none"
            return "hpa=${hpa(reading.pressureHpa)} moved=${reading.moved?.let(::yesNo) ?: "-"}"
        }

        /** The history read from the files first, when nothing has been yet. */
        private suspend fun loaded(): WeatherStatus {
            if (!weather.status.value.loaded) weather.load()
            return weather.status.first { it.loaded }
        }

        private fun alertSettings(transform: (AlertSettings) -> AlertSettings) =
            settings.update { it.copy(alerts = transform(it.alerts)) }

        private fun switch(
            value: String?,
            apply: (Boolean) -> Unit,
        ): String {
            val on =
                when (value) {
                    "on" -> true
                    "off" -> false
                    else -> return USAGE
                }
            apply(on)
            return "${onOff(on)} ${status(weather.status.value)}"
        }

        private fun threshold() = DropAlert.clampThreshold(settings.settings.value.alerts.pressureDropHpa)

        companion object {
            /** The word of `dumpsys activity … weather <command>`. */
            const val DUMP_ARGUMENT = "weather"

            private const val ANSWER_MILLIS = 4_000L
            private const val USAGE =
                "usage: weather story | drop [hPa] | rise [hPa] | clear | status | unit hpa|mmhg|inhg | " +
                    "alert on|off | watch on|off | sensor"
            private const val MAX_HPA = 20.0
            private const val MILLIS_PER_MINUTE = 60_000L
            private const val SECONDS_PER_MINUTE = 60L

            /** A positive amount of hPa, [default] when not given; `null` when it is not one. */
            private fun amount(
                value: String?,
                default: Double,
            ): Double? = if (value == null) default else value.toDoubleOrNull()?.takeIf { it > 0.0 && it <= MAX_HPA }

            private fun minuteNow() = System.currentTimeMillis() / MILLIS_PER_MINUTE

            private fun clock(minute: Long): String =
                LocalDateTime
                    .ofInstant(Instant.ofEpochSecond(minute * SECONDS_PER_MINUTE), ZoneId.systemDefault())
                    .toString()

            private fun hpa(value: Double) = String.format(Locale.ROOT, "%.2f", value)

            private fun signed(value: Double) = String.format(Locale.ROOT, "%+.2f", value)

            private fun yesNo(value: Boolean) = if (value) "yes" else "no"

            private fun onOff(value: Boolean) = if (value) "on" else "off"
        }
    }
