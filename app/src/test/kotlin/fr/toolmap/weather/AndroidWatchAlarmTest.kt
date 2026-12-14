package fr.toolmap.weather

import android.app.AlarmManager
import android.app.Application
import android.os.Build
import android.os.SystemClock
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 35], application = Application::class)
class AndroidWatchAlarmTest {
    private val app: Application = RuntimeEnvironment.getApplication()
    private val manager = app.getSystemService(AlarmManager::class.java)

    /** Android 12 and later: asked at 4/7 of the delay; before: at the time given. */
    private fun asked(
        now: Long,
        delay: Long,
    ): Long = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) now + delay * 4 / 7 else now + delay

    @Test
    fun `one inexact alarm, allowed while the phone sleeps, on the time since it started, replaced then cancelled`() {
        val alarm = AndroidWatchAlarm(app)
        val now = SystemClock.elapsedRealtime()
        alarm.set(now + 600_000L)
        val first = shadowOf(manager).scheduledAlarms.single()
        assertEquals(AlarmManager.ELAPSED_REALTIME_WAKEUP, first.getType())
        assertEquals(asked(now, 600_000L), first.triggerAtMs)
        assertTrue(first.isAllowWhileIdle)
        alarm.set(now + 1_200_000L)
        assertEquals(
            asked(now, 1_200_000L),
            shadowOf(manager).scheduledAlarms.single().triggerAtMs,
            "the new one replaces it",
        )
        alarm.cancel()
        assertTrue(shadowOf(manager).scheduledAlarms.isEmpty())
    }

    @Test
    fun `from Android 12 the alarm is asked early enough for its window to end at the time given`() {
        val now = 3_600_000L
        val latest = now + 600_000L
        val trigger = AndroidWatchAlarm.triggerFor(now, latest, Build.VERSION_CODES.S)
        assertEquals(now + 342_857L, trigger, "5 min 43 s after the measure")
        // What Android makes of it (AlarmManagerService.maxTriggerTime): the window ends 75 % of the delay later.
        val windowEnd = trigger + (0.75 * (trigger - now)).toLong()
        assertTrue(windowEnd in latest - 2..latest, "the window ends ${latest - windowEnd} ms before the 10 min")
        assertEquals(
            latest,
            AndroidWatchAlarm.triggerFor(now, latest, Build.VERSION_CODES.R),
            "Android 11: at the start",
        )
        assertEquals(now, AndroidWatchAlarm.triggerFor(now, now, Build.VERSION_CODES.S), "already due: at once")
    }

    // Robolectric 4.17 gives the alarm's PendingIntent only by a deprecated field.
    @Suppress("DEPRECATION")
    @Test
    fun `the alarm goes to the barometer's receiver`() {
        AndroidWatchAlarm(app).set(SystemClock.elapsedRealtime() + 600_000L)
        val operation = shadowOf(manager).scheduledAlarms.single().operation
        val intent = shadowOf(operation).savedIntent
        assertEquals(BarometerAlarmReceiver::class.java.name, intent.component?.className)
        assertEquals(AndroidWatchAlarm.ACTION, intent.action)
        assertTrue(shadowOf(operation).isBroadcast)
    }
}
