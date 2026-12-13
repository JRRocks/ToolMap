package fr.toolmap.outing

import android.app.AlarmManager
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import fr.toolmap.core.p2p.AlarmKind
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.PeerFix
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The watcher's alarm on Android (P41.8.3, docs/specs/sortie.md § 4.4 and 4.7): `setAlarmClock` at the return time
 * plus the margin, the plain notification at the return time, an approximate alarm without « Alarmes et rappels »,
 * and what is remembered between two launches.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class OutingAlarmTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val platform = AndroidWatchPlatform(context)
    private val now = System.currentTimeMillis() / 1_000
    private val outing =
        Outing(
            id = 0x51L,
            walker = 1L,
            watcher = 2L,
            walkerRev = 1,
            createdSec = now,
            startSec = now,
            returnSec = now + 8 * 3_600,
            marginMin = 30,
            startLat = 45.9237,
            startLon = 6.8694,
        )

    @Test
    fun `an exact alarm at the return time plus the margin, the notification at the return time`() {
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        val ringMs = outing.alarmDueSec * 1_000
        assertEquals(AlarmKind.EXACT, platform.set(outing, ringMs))
        val scheduled = shadowOf(alarms).scheduledAlarms
        assertEquals(2, scheduled.size)
        val clock = assertNotNull(scheduled.firstOrNull { it.alarmClockInfo != null })
        assertEquals(ringMs, clock.triggerAtMs)
        assertEquals(ringMs, clock.alarmClockInfo?.triggerTime)
        assertEquals(outing.returnSec * 1_000, scheduled.first { it.alarmClockInfo == null }.triggerAtMs)

        // Set again (start of the phone, change of time): still two alarms, not four.
        platform.set(outing, ringMs)
        assertEquals(2, shadowOf(alarms).scheduledAlarms.size)
        platform.cancel(outing.id)
        assertEquals(0, shadowOf(alarms).scheduledAlarms.size)
    }

    @Test
    fun `without « Alarmes et rappels », an approximate alarm`() {
        ShadowAlarmManager.setCanScheduleExactAlarms(false)
        val ringMs = outing.alarmDueSec * 1_000
        assertEquals(AlarmKind.APPROXIMATE, platform.set(outing, ringMs))
        val ring = shadowOf(alarms).scheduledAlarms.filter { it.triggerAtMs == ringMs }
        assertEquals(1, ring.size)
        assertNull(ring.single().alarmClockInfo)
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
    }

    @Test
    fun `what the watcher's phone remembers survives a new launch`() {
        val memory =
            WatchMemory(
                told = setOf(0x51L, -2L),
                declinedAtRev = mapOf(0x51L to 3L),
                postponedToSec = mapOf(-2L to 1_000L),
            )
        platform.write(memory)
        assertEquals(memory, AndroidWatchPlatform(context).read())
    }

    @Test
    fun `the alarm rings on the alarm channel, insistent, in full screen only when Android allows it`() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        var allowed = true
        val platform = AndroidWatchPlatform(context) { allowed }
        platform.ring(outing, "Pixel 7", PeerFix(45.93, 6.87, timeSec = now))
        val n = shadowOf(manager).allNotifications.single()
        assertEquals("outing-alarm", n.channelId)
        assertTrue(n.flags and Notification.FLAG_INSISTENT != 0)
        assertNotNull(n.fullScreenIntent)
        assertEquals(2, n.actions.size)
        val channel = manager.getNotificationChannel("outing-alarm")
        assertEquals(AudioAttributes.USAGE_ALARM, channel.audioAttributes.usage)

        // The first button stops it.
        platform.stopRing(outing.id)
        assertEquals(0, shadowOf(manager).allNotifications.size)

        // Without the special access of Android 14: the insistent notification alone.
        allowed = false
        platform.ring(outing, "Pixel 7", null)
        val alone = shadowOf(manager).allNotifications.single()
        assertNull(alone.fullScreenIntent)
        assertTrue(alone.flags and Notification.FLAG_INSISTENT != 0)
    }
}
