package fr.toolmap.tutorial

import android.content.Context
import android.content.pm.PackageManager
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.tutorial.FirstLaunch
import fr.toolmap.data.tutorial.TutorialDownloader

/** What a start of the app does about the tutorial (P41.17.2, `docs/specs/first-launch.md` § 3.4 and § 3.5). */
object TutorialLaunch {
    /**
     * The tutorial shows after a first installation only (`firstInstallTime == lastUpdateTime`: an update changes the
     * second date), while the welcome was never shown.
     */
    fun showTutorial(
        context: Context,
        welcomeSeen: Boolean,
    ): Boolean {
        val info =
            catchExpected("tutorial.package", PackageManager.NameNotFoundException::class) {
                context.packageManager.getPackageInfo(context.packageName, 0)
            }.getOrNull() ?: return false
        return FirstLaunch.showTutorial(info.firstInstallTime, info.lastUpdateTime, welcomeSeen)
    }

    /** A start that does not show the tutorial deletes what an interrupted one left in the cache. */
    fun clearLeftovers(context: Context) = TutorialDownloader.clear(TutorialDownloader.folder(context.cacheDir))
}
