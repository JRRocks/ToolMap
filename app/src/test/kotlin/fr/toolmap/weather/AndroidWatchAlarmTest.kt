package fr.toolmap.weather

import android.app.AlarmManager
import android.app.Application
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

    @Test
    fun `one inexact alarm, allowed while the phone sleeps, on the time since it started, replaced then cancelled`() {
        val alarm = AndroidWatchAlarm(app)
        alarm.set(600_000L)
        val first = shadowOf(manager).scheduledAlarms.single()
        assertEquals(AlarmManager.ELAPSED_REALTIME_WAKEUP, first.type)
        assertEquals(600_000L, first.triggerAtMs)
        assertTrue(first.isAllowWhileIdle)
        alarm.set(1_200_000L)
        assertEquals(1_200_000L, shadowOf(manager).scheduledAlarms.single().triggerAtMs, "the new one replaces it")
        alarm.cancel()
        assertTrue(shadowOf(manager).scheduledAlarms.isEmpty())
    }

    @Test
    fun `the alarm goes to the barometer's receiver`() {
        AndroidWatchAlarm(app).set(600_000L)
        val intent = shadowOf(shadowOf(manager).scheduledAlarms.single().operation).savedIntent
        assertEquals(BarometerAlarmReceiver::class.java.name, intent.component?.className)
        assertEquals(AndroidWatchAlarm.ACTION, intent.action)
        assertTrue(shadowOf(shadowOf(manager).scheduledAlarms.single().operation).isBroadcast)
    }
}
