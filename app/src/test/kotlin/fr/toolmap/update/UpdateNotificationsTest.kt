package fr.toolmap.update

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import fr.toolmap.R
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * On a fresh install, the « app-update » channel does not exist yet: each notification makes it itself, whatever was
 * called before (seen on the emulator with the debug screen « Textes de la mise à jour », 2026-12-13).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class UpdateNotificationsTest {
    private val app: Application = RuntimeEnvironment.getApplication()
    private val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    @Before
    fun grant() = shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

    private fun posted(): List<Notification> = shadowOf(manager).allNotifications

    @Test
    fun readyMakesItsChannelWithTheMountainInTheStatusBar() {
        assertNull(manager.getNotificationChannel("app-update-ready"))
        UpdateNotifications.ready(app, "0.4.293")
        val channel = assertNotNull(manager.getNotificationChannel("app-update-ready"))
        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, channel.importance)
        assertNull(channel.sound)
        val ready = posted().single()
        assertEquals("app-update-ready", ready.channelId)
        assertEquals(R.drawable.ic_stat_toolmap, ready.smallIcon.resId)
    }

    @Test
    fun waitingMakesItsChannel() {
        UpdateNotifications.waiting(app, 21_000_000, 34_000_000)
        assertNotNull(manager.getNotificationChannel("app-update"))
        assertEquals(1, posted().size)
    }

    @Test
    fun progressMakesItsChannel() {
        UpdateNotifications.progress(app, "0.4.293", 21_000_000, 34_000_000)
        assertNotNull(manager.getNotificationChannel("app-update"))
        assertEquals(1, posted().size)
    }

    @Test
    fun waitingReplacesTheProgressAndShowsItsBar() {
        UpdateNotifications.progress(app, "0.4.293", 12_000_000, 34_000_000)
        UpdateNotifications.waiting(app, 21_000_000, 34_000_000)
        val waiting = posted().single()
        assertEquals(61, waiting.extras.getInt(Notification.EXTRA_PROGRESS))
        assertEquals(1, waiting.actions.size)
        UpdateNotifications.progress(app, "0.4.293", 22_000_000, 34_000_000)
        assertEquals(UpdateNotifications.PROGRESS_ID, shadowOf(manager).activeNotifications.single().id)
    }

    @Test
    fun readyReplacesTheProgress() {
        UpdateNotifications.progress(app, "0.4.293", 34_000_000, 34_000_000)
        UpdateNotifications.ready(app, "0.4.293")
        assertEquals(1, posted().size)
    }

    @Test
    fun doneHasTheMonochromeSmallIcon() {
        UpdateNotifications.done(app, "0.4.293")
        assertEquals(R.drawable.ic_stat_toolmap, posted().single().smallIcon.resId)
    }
}
