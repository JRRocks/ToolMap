package fr.toolmap.core.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UpdateFailureTest {
    private fun of(
        status: Int,
        message: String?,
    ) = InstallRefusal.of(status, message)

    @Test
    fun `the code at the head of Android's message is read, a name or a number`() {
        val named = of(InstallStatus.FAILURE_INCOMPATIBLE, "INSTALL_FAILED_OLDER_SDK: Requires newer sdk version #28")
        assertEquals("INSTALL_FAILED_OLDER_SDK", named.code)
        assertEquals("Requires newer sdk version #28", named.detail)
        val number = of(InstallStatus.FAILURE, "-126: Package fr.toolmap attempting to redeclare permission group x")
        assertEquals("-126", number.code)
        assertEquals("INSTALL_FAILED_DUPLICATE_PERMISSION_GROUP", number.codeName)
        val parse = of(InstallStatus.FAILURE_INVALID, "INSTALL_PARSE_FAILED_NOT_APK: Failed to parse")
        assertEquals("INSTALL_PARSE_FAILED_NOT_APK", parse.code)
        assertNull(of(InstallStatus.FAILURE, "Session was abandoned").code)
        assertNull(of(InstallStatus.FAILURE, null).code)
    }

    @Test
    fun `only another key shows « Installation refusée », every other conflict « Pas pour ce téléphone »`() {
        val key = of(InstallStatus.FAILURE_CONFLICT, "INSTALL_FAILED_UPDATE_INCOMPATIBLE: signatures do not match")
        assertEquals(RefusalScreen.OTHER_KEY, key.screen)
        assertFalse(key.keepsVersionAside)
        for (message in listOf(
            "INSTALL_FAILED_CONFLICTING_PROVIDER: provider already used",
            "INSTALL_FAILED_DUPLICATE_PERMISSION: already owned",
            "INSTALL_FAILED_ALREADY_EXISTS: x",
            null,
        )) {
            val refusal = of(InstallStatus.FAILURE_CONFLICT, message)
            assertEquals(RefusalScreen.NOT_FOR_THIS_PHONE, refusal.screen, message)
            assertTrue(refusal.keepsVersionAside)
            assertEquals(UpdateFailureCause.REFUSED_CONFLICT, refusal.cause)
        }
        val old = of(InstallStatus.FAILURE_INCOMPATIBLE, "INSTALL_FAILED_OLDER_SDK: x")
        assertEquals(RefusalScreen.NOT_FOR_THIS_PHONE, old.screen)
        assertTrue(old.keepsVersionAside)
    }

    @Test
    fun `the cause comes from the status and the code`() {
        assertEquals(
            UpdateFailureCause.REFUSED_INCOMPATIBLE,
            of(InstallStatus.FAILURE_INCOMPATIBLE, "INSTALL_FAILED_USER_RESTRICTED: x").cause,
        )
        assertEquals(
            UpdateFailureCause.REFUSED_VERIFICATION,
            of(InstallStatus.FAILURE_ABORTED, "INSTALL_FAILED_VERIFICATION_FAILURE: x").cause,
        )
        assertEquals(
            UpdateFailureCause.REFUSED_VERIFICATION,
            of(InstallStatus.FAILURE_ABORTED, "INSTALL_FAILED_VERIFICATION_TIMEOUT: x").cause,
        )
        assertNull(of(InstallStatus.FAILURE_ABORTED, "INSTALL_FAILED_ABORTED: User rejected permissions").cause)
        assertEquals(UpdateFailureCause.REFUSED_OTHER, of(InstallStatus.FAILURE_ABORTED, "odd").cause)
        assertEquals(UpdateFailureCause.REFUSED_BLOCKED, of(InstallStatus.FAILURE_BLOCKED, "-129: x").cause)
        assertEquals(UpdateFailureCause.REFUSED_OTHER, of(InstallStatus.FAILURE, "-124: x").cause)
        assertEquals("-124", of(InstallStatus.FAILURE, "-124: x").code)
        assertNull(of(InstallStatus.FAILURE_STORAGE, "INSTALL_FAILED_INSUFFICIENT_STORAGE").cause)
        assertEquals(RefusalScreen.NO_SPACE, of(InstallStatus.FAILURE_STORAGE, null).screen)
        assertEquals(RefusalScreen.NOTHING, of(InstallStatus.FAILURE_ABORTED, null).screen)
        assertEquals(RefusalScreen.FAILED, of(InstallStatus.FAILURE_INVALID, null).screen)
    }

    @Test
    fun `names of other apps become paquet, fr toolmap stays`() {
        assertEquals(
            "Can't install because provider name fr.toolmap.files (in package fr.toolmap) is already used by <paquet>",
            PackageNames.scrub(
                "Can't install because provider name fr.toolmap.files (in package fr.toolmap) is already used by com.example.other",
            ),
        )
    }

    @Test
    fun `a failure is remembered once, twenty at most`() {
        val first = ReportedFailure("0.5.0", UpdateFailureCause.ANDROID_TOO_OLD)
        val memory = ReportedFailure.remember(emptyList(), first)!!
        assertNull(ReportedFailure.remember(memory, first))
        assertEquals(first, ReportedFailure.decode(first.encode()))
        assertNull(ReportedFailure.decode("0.5.0:NOPE"))
        var many = memory
        for (i in 1..30) {
            many =
                ReportedFailure.remember(many, ReportedFailure("0.5.$i", UpdateFailureCause.REFUSED_OTHER))!!
        }
        assertEquals(ReportedFailure.MAX, many.size)
        assertEquals("0.5.30", many.last().version)
    }
}
