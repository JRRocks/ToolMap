package fr.toolmap.core.problem

import fr.toolmap.core.update.InstallRefusal
import fr.toolmap.core.update.InstallStatus
import fr.toolmap.core.update.UpdateFailureCause
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class UpdateReportTest {
    private val phone = ProblemDevice("0.4.293 (400293)", "abc1234", "8.1.0", 27, "samsung SM-J530F", "armeabi-v7a")
    private val other = phone.copy(device = "motorola moto e5")
    private val versionAbis = listOf("arm64-v8a", "armeabi-v7a", "x86_64")
    private val phoneAbis = listOf("armeabi-v7a", "armeabi", "mips")

    private fun tooOld(
        version: String,
        minSdk: Int = 28,
        device: ProblemDevice = phone,
    ) = UpdateReports.unfit(version, UpdateFailureCause.ANDROID_TOO_OLD, minSdk, versionAbis, phoneAbis, device, 1L)

    @Test
    fun `a version left out makes a report UPDATE without a stack, families from the fixed list`() {
        val report = tooOld("0.5.0")
        assertEquals(ProblemKind.UPDATE, report.kind)
        assertEquals("", report.stack)
        assertEquals("9", report.update!!.android)
        assertEquals(listOf("armeabi-v7a", "armeabi"), report.update!!.phoneAbis)
        assertEquals(report, ProblemReport.fromJson(report.toJson()))
    }

    @Test
    fun `one fingerprint per cause and requirement, whatever the version or the phone`() {
        assertEquals(tooOld("0.5.0").fp, tooOld("0.5.1").fp)
        assertEquals(tooOld("0.5.0").fp, tooOld("0.5.0", device = other).fp)
        assertNotEquals(tooOld("0.5.0").fp, tooOld("0.5.0", minSdk = 29).fp)
        val abi =
            UpdateReports.unfit(
                "0.5.0",
                UpdateFailureCause.NO_MATCHING_ABI,
                26,
                versionAbis,
                phoneAbis,
                phone,
                1L,
            )
        assertNotEquals(tooOld("0.5.0").fp, abi.fp)
    }

    @Test
    fun `a refusal keeps Android's status and code, the message without other apps' names`() {
        val messages =
            listOf(
                "INSTALL_FAILED_CONFLICTING_PROVIDER: Can't install because provider name fr.toolmap.files " +
                    "(in package fr.toolmap) is already used by com.example.other",
                "INSTALL_FAILED_DUPLICATE_PERMISSION: Package fr.toolmap attempting to redeclare permission " +
                    "fr.toolmap.X already owned by com.example.other",
                "-126: Package fr.toolmap attempting to redeclare permission group g already owned by com.example.other",
            )
        for (message in messages) {
            val status = if (message.startsWith("-")) InstallStatus.FAILURE else InstallStatus.FAILURE_CONFLICT
            val report =
                UpdateReports.refused(
                    "0.5.0",
                    InstallRefusal.of(status, message),
                    26,
                    versionAbis,
                    phoneAbis,
                    phone,
                    1L,
                )
            assertFalse(report.message.contains("com.example"), report.message)
            assertTrue(report.message.contains("<paquet>"), report.message)
            assertTrue(report.message.contains("fr.toolmap"), report.message)
        }
        val numeric =
            UpdateReports.refused(
                "0.5.0",
                InstallRefusal.of(InstallStatus.FAILURE, messages[2]),
                26,
                versionAbis,
                phoneAbis,
                phone,
                1L,
            )
        assertEquals("-126", numeric.update!!.code)
        assertEquals("INSTALL_FAILED_DUPLICATE_PERMISSION_GROUP", numeric.update!!.codeName)
        assertEquals("STATUS_FAILURE", numeric.update!!.status)
        assertEquals(UpdateFailureCause.REFUSED_OTHER, numeric.update!!.cause)
    }

    @Test
    fun `merged blocks keep every refused version, the ten highest`() {
        var block = tooOld("0.5.0").update!!
        block = block.mergedWith(tooOld("0.5.1").update!!).mergedWith(tooOld("0.5.0").update!!)
        assertEquals(listOf("0.5.1", "0.5.0"), block.versions)
        for (i in 2..20) block = block.mergedWith(tooOld("0.5.$i").update!!)
        assertEquals(10, block.versions.size)
        assertEquals("0.5.20", block.versions.first())
    }

    @Test
    fun `the fingerprint is the one the import script computes`() {
        // Same parts as tools/problems/reports.mjs updateFingerprint: UPDATE|ANDROID_TOO_OLD|minSdk=28.
        val expected =
            java.security.MessageDigest
                .getInstance("SHA-256")
                .digest("UPDATE|ANDROID_TOO_OLD|minSdk=28".toByteArray())
                .joinToString("") { "%02x".format(it) }
                .take(16)
        assertEquals(expected, tooOld("0.5.0").fp)
    }
}
