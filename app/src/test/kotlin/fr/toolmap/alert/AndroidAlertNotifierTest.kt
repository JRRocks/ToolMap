package fr.toolmap.alert

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Vibrator
import fr.toolmap.MainActivity
import fr.toolmap.R
import fr.toolmap.core.alert.AlertEvent
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.weather.PressureAlerts
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The notification of a pressure drop (P41.3.6, `docs/specs/barometer-weather.md` § 9.4, preview 10): its own
 * channel, ToolMap's icon, no « alarm » category, « Voir la courbe », the « Baromètre » screen when touched, one at a
 * time, and neither sound nor vibration in « Ne pas déranger » or when Android does not show it. The other alerts keep
 * theirs.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class AndroidAlertNotifierTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()
    private val manager: NotificationManager get() = context.getSystemService(NotificationManager::class.java)
    private val locale = Locale.getDefault()
    private lateinit var notifier: AndroidAlertNotifier

    @Before
    fun setUp() {
        // The decimal comma of the French phones the previews show (« −3,2 hPa »).
        Locale.setDefault(Locale.FRANCE)
        val settings = SettingsStore(File.createTempFile("settings", ".json").apply { delete() })
        // Robolectric has no ringtone to play: the sound is left out, the vibration stays.
        settings.update { it.copy(alerts = it.alerts.copy(vibrate = true, sound = false)) }
        notifier = AndroidAlertNotifier(context, settings)
    }

    @After
    fun tearDown() {
        Locale.setDefault(locale)
        manager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
    }

    @Test
    fun `a drop has a channel of its own, silent, that is not the one of the other alerts`() {
        notifier.raise(DROP)
        val channel = manager.getNotificationChannel(AndroidAlertNotifier.PRESSURE_CHANNEL_ID)
        assertNotNull(channel)
        assertEquals("Chute de pression", channel.name.toString())
        assertEquals(NotificationManager.IMPORTANCE_HIGH, channel.importance)
        assertNull(channel.sound)
        assertFalse(channel.shouldVibrate())
        assertNull(manager.getNotificationChannel("alerts"))
    }

    @Test
    fun `the notification of preview 10`() {
        notifier.raise(DROP)
        val notification =
            shadowOf(
                manager,
            ).getNotification(AndroidAlertNotifier.PRESSURE_TAG, AndroidAlertNotifier.PRESSURE_ID)
        assertNotNull(notification)
        assertEquals(AndroidAlertNotifier.PRESSURE_CHANNEL_ID, notification.channelId)
        assertEquals(R.drawable.ic_stat_toolmap, notification.smallIcon.resId)
        // Not an alarm: « Ne pas déranger » lets the alarms through.
        assertNull(notification.category)
        // Nothing private in it: it can be read on the locked screen.
        assertEquals(Notification.VISIBILITY_PUBLIC, notification.visibility)
        assertEquals("Pression en baisse rapide", notification.extras.getCharSequence(Notification.EXTRA_TITLE))
        assertEquals(
            "−3,2 hPa en 3 h (1014 hPa). Le temps peut se dégrader : c'est une tendance, pas une prévision.",
            notification.extras.getCharSequence(Notification.EXTRA_BIG_TEXT).toString(),
        )
        val action = notification.actions.single()
        assertEquals("Voir la courbe", action.title.toString())
        // Touched, or « Voir la courbe »: the « Baromètre » screen.
        for (intent in listOf(notification.contentIntent, action.actionIntent)) {
            val saved = shadowOf(intent).savedIntent
            assertEquals(PressureAlerts.ACTION_OPEN, saved.action)
            assertEquals(MainActivity::class.java.name, saved.component?.className)
        }
    }

    @Test
    fun `a new drop replaces the notification, « Compris » takes it away`() {
        notifier.raise(DROP)
        notifier.raise(AlertEvent.PressureDrop(-4.1, 1009.2))
        val shown = shadowOf(manager).allNotifications
        assertEquals(1, shown.size)
        assertEquals(
            "−4,1 hPa en 3 h (1009 hPa). Le temps peut se dégrader : c'est une tendance, pas une prévision.",
            shown.single().extras.getCharSequence(Notification.EXTRA_BIG_TEXT).toString(),
        )
        notifier.clearPressureDrop()
        assertNull(
            shadowOf(manager).getNotification(AndroidAlertNotifier.PRESSURE_TAG, AndroidAlertNotifier.PRESSURE_ID),
        )
    }

    @Test
    fun `the notification of a drop and those of the other functions never replace one another`() {
        // Another function under the same number, and under 4302, the number the time to turn back had too.
        for (id in listOf(AndroidAlertNotifier.PRESSURE_ID, 4302)) {
            manager.notify(id, Notification.Builder(context, "other").setContentTitle("other $id").build())
        }
        notifier.raise(DROP)
        notifier.raise(AlertEvent.Arrived)
        assertEquals(4, shadowOf(manager).allNotifications.size)
        notifier.clearPressureDrop()
        assertNull(
            shadowOf(manager).getNotification(AndroidAlertNotifier.PRESSURE_TAG, AndroidAlertNotifier.PRESSURE_ID),
        )
        assertEquals(3, shadowOf(manager).allNotifications.size)
        assertNotNull(shadowOf(manager).getNotification(AndroidAlertNotifier.PRESSURE_ID))
        assertNotNull(shadowOf(manager).getNotification(4302))
    }

    @Test
    fun `no vibration in « Ne pas déranger », the notification all the same`() {
        val vibrator = context.getSystemService(Vibrator::class.java)
        manager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        notifier.raise(DROP)
        assertNotNull(
            shadowOf(manager).getNotification(AndroidAlertNotifier.PRESSURE_TAG, AndroidAlertNotifier.PRESSURE_ID),
        )
        assertFalse(shadowOf(vibrator).isVibrating)
        manager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
        notifier.raise(DROP)
        assertTrue(shadowOf(vibrator).isVibrating)
    }

    @Test
    fun `no vibration when « Chute de pression » is switched off in Android`() {
        val vibrator = context.getSystemService(Vibrator::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                AndroidAlertNotifier.PRESSURE_CHANNEL_ID,
                "Chute de pression",
                NotificationManager.IMPORTANCE_NONE,
            ),
        )
        notifier.raise(DROP)
        assertFalse(shadowOf(vibrator).isVibrating)
    }

    @Test
    fun `no vibration when ToolMap may not notify`() {
        val vibrator = context.getSystemService(Vibrator::class.java)
        shadowOf(manager).setNotificationsEnabled(false)
        notifier.raise(DROP)
        assertFalse(shadowOf(vibrator).isVibrating)
    }

    @Test
    fun `sound and vibration only when every notification may sound`() {
        assertTrue(AndroidAlertNotifier.soundAllowed(NotificationManager.INTERRUPTION_FILTER_ALL))
        listOf(
            NotificationManager.INTERRUPTION_FILTER_PRIORITY,
            NotificationManager.INTERRUPTION_FILTER_ALARMS,
            NotificationManager.INTERRUPTION_FILTER_NONE,
            NotificationManager.INTERRUPTION_FILTER_UNKNOWN,
        ).forEach { assertFalse(AndroidAlertNotifier.soundAllowed(it), "filter $it") }
    }

    @Test
    fun `the alerts of a followed line keep their channel and the alarm category`() {
        notifier.raise(AlertEvent.Arrived)
        val notification = shadowOf(manager).allNotifications.single()
        assertEquals("alerts", notification.channelId)
        assertEquals(Notification.CATEGORY_ALARM, notification.category)
        assertNull(manager.getNotificationChannel(AndroidAlertNotifier.PRESSURE_CHANNEL_ID))
    }

    private companion object {
        val DROP = AlertEvent.PressureDrop(-3.2, 1013.68)
    }
}
