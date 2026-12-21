package fr.toolmap.core.problem

/**
 * The death of Android's system server (`system_server`): every call to the system then fails with
 * `android.os.DeadSystemException`, wrapped by the framework in a `RuntimeException` or, from Android 12L, in
 * `android.os.DeadSystemRuntimeException`. It is not a bug of the app: the app's sink logs such a failure as expected,
 * without an issue (monkey du 2026-12-21 : `system_server` figé puis mort, `CrashReporter.device` signalé en bogue).
 *
 * Read by class name, so that `:core` stays free of Android and the check works on the JVM.
 */
object DeadSystem {
    private val NAMES = setOf("android.os.DeadSystemException", "android.os.DeadSystemRuntimeException")

    /** Causes followed at most: a cycle of causes must not loop. */
    private const val MAX_DEPTH = 16

    /** True when [error] or one of its causes is a death of the system server. */
    fun isIn(error: Throwable): Boolean {
        var e: Throwable? = error
        var depth = 0
        while (e != null && depth < MAX_DEPTH) {
            if (e.javaClass.name in NAMES) return true
            e = e.cause?.takeIf { it !== e }
            depth++
        }
        return false
    }
}
