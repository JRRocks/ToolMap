package fr.toolmap.core.problem

import android.os.DeadSystemException
import android.os.DeadSystemRuntimeException
import org.junit.Test
import java.io.IOException
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DeadSystemTest {
    @Test
    fun `the death of the system server is found, alone or wrapped`() {
        assertTrue(DeadSystem.isIn(DeadSystemRuntimeException()))
        assertTrue(DeadSystem.isIn(DeadSystemException()))
        // Before Android 12L: RemoteException.rethrowFromSystemServer wraps it in a plain RuntimeException.
        assertTrue(DeadSystem.isIn(RuntimeException(DeadSystemException())))
        assertTrue(DeadSystem.isIn(IllegalStateException(RuntimeException(DeadSystemException()))))
    }

    @Test
    fun `other failures are not a death of the system`() {
        assertFalse(DeadSystem.isIn(RuntimeException("boom")))
        assertFalse(DeadSystem.isIn(IOException(IllegalStateException())))
        assertFalse(DeadSystem.isIn(SecurityException()))
    }

    @Test
    fun `a cycle of causes ends`() {
        val a = RuntimeException("a")
        val b = IllegalStateException("b", a)
        a.initCause(b)
        assertFalse(DeadSystem.isIn(a))
    }
}
