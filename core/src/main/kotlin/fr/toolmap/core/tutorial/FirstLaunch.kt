package fr.toolmap.core.tutorial

/** Who sees the tutorial (answer 11 a, § 3.5). */
object FirstLaunch {
    /**
     * Only after a first installation (the phone's two dates of the package are equal: an update changes the second
     * one), and while the welcome was never shown ([welcomeSeen] turns true as soon as it shows).
     */
    fun showTutorial(
        firstInstallTime: Long,
        lastUpdateTime: Long,
        welcomeSeen: Boolean,
    ): Boolean = !welcomeSeen && firstInstallTime == lastUpdateTime
}
