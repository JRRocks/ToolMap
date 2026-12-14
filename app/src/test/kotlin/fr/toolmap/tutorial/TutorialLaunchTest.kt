package fr.toolmap.tutorial

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import fr.toolmap.data.tutorial.TutorialDownloader
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The tutorial after a first installation, not after an update (P41.17.2, § 3.5). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class TutorialLaunchTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun installed(
        first: Long,
        last: Long,
    ) {
        val info = shadowOf(app.packageManager).getInternalMutablePackageInfo(app.packageName)
        info.firstInstallTime = first
        info.lastUpdateTime = last
    }

    @Test
    fun `a first installation shows the tutorial, once`() {
        installed(1_000, 1_000)
        assertTrue(TutorialLaunch.showTutorial(app, welcomeSeen = false))
        assertFalse(TutorialLaunch.showTutorial(app, welcomeSeen = true))
    }

    @Test
    fun `an update does not show it`() {
        installed(1_000, 5_000)
        assertFalse(TutorialLaunch.showTutorial(app, welcomeSeen = false))
    }

    @Test
    fun `a start without the tutorial deletes what an interrupted one left`() {
        val dir = TutorialDownloader.folder(app.cacheDir)
        dir.mkdirs()
        dir.resolve("illus-rouge.webp").writeText("x")
        TutorialLaunch.clearLeftovers(app)
        assertFalse(dir.exists())
    }
}
