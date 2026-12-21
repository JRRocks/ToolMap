package fr.toolmap.problem

import android.app.Application
import android.os.DeadSystemException
import fr.toolmap.core.problem.Problem
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * When `system_server` dies (monkey du 2026-12-21, émulateur), every system call fails: `CrashReporter.device` was
 * reported as a bug (`crash.device.gles`, `DeadSystemRuntimeException`). Such a failure is logged as expected, without
 * an issue; any other stays a bug.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class DeadSystemProblemTest {
    @Test
    fun `a failure caused by the death of the system is expected, and says so`() {
        val error = RuntimeException(DeadSystemException())
        val taken = AppProblems.asTaken(Problem("crash.device.gles", error, expected = false, context = emptyList()))
        assertTrue(taken.expected)
        assertEquals("crash.device.gles", taken.where)
        assertSame(error, taken.error)
        assertEquals(listOf<Pair<String, Any?>>("deadSystem" to true), taken.context)
    }

    @Test
    fun `any other failure stays a bug, and an expected one stays as it is`() {
        val bug = Problem("crash.device.gles", IllegalStateException(), expected = false, context = emptyList())
        assertSame(bug, AppProblems.asTaken(bug))
        assertFalse(AppProblems.asTaken(bug).expected)
        val expected = Problem("tiles.fetch", RuntimeException(DeadSystemException()), true, emptyList())
        assertSame(expected, AppProblems.asTaken(expected))
    }
}
