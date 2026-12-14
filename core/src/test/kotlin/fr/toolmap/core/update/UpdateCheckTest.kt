package fr.toolmap.core.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UpdateCheckTest {
    private val phone = PhoneSpec(sdkInt = 27, abis = listOf("armeabi-v7a", "armeabi"))
    private val all = listOf("arm64-v8a", "armeabi-v7a", "x86_64")

    private fun apk(
        version: String,
        minSdk: Int? = 26,
        abis: List<String> = all,
    ) = PublishedApk(
        version = AppVersion.parse(version)!!,
        url = "https://github.com/x/$version.apk",
        sizeBytes = 34_000_000,
        publishedAt = null,
        requirements = minSdk?.let { ApkRequirements(it, abis) },
    )

    @Test
    fun `the line of the release note is read, and nothing else`() {
        val note = "Texte\n<!-- toolmap: minSdk=26 abis=arm64-v8a,armeabi-v7a,x86_64 -->\nfin"
        assertEquals(ApkRequirements(26, all), ApkRequirements.fromNote(note))
        assertEquals(note.lines()[1], ApkRequirements(26, all).toNoteLine())
        assertNull(ApkRequirements.fromNote("sans ligne"))
        assertNull(ApkRequirements.fromNote("<!-- toolmap: minSdk=x abis=arm64-v8a -->"))
        assertNull(ApkRequirements.fromNote("<!-- toolmap: minSdk=26 abis=mips -->"), "unknown family only")
        assertNull(ApkRequirements.fromNote(null))
    }

    @Test
    fun `a version that asks for a newer Android is not offered, with the minimum`() {
        val choice = UpdateCheck.choose("0.4.293", listOf(apk("0.5.0", minSdk = 28)), phone)
        assertNull(choice.offer)
        assertEquals(UnfitCause.ANDROID_TOO_OLD, choice.unfit!!.cause)
        assertEquals(28, choice.unfit!!.apk.requirements!!.minSdk)
    }

    @Test
    fun `a version without a processor family of the phone is not offered`() {
        val choice = UpdateCheck.choose("0.4.293", listOf(apk("0.5.0", abis = listOf("arm64-v8a"))), phone)
        assertNull(choice.offer)
        assertEquals(UnfitCause.NO_MATCHING_ABI, choice.unfit!!.cause)
    }

    @Test
    fun `the highest version that goes is offered when the newest does not`() {
        val choice =
            UpdateCheck.choose("0.4.293", listOf(apk("0.5.0", minSdk = 28), apk("0.4.300"), apk("0.4.290")), phone)
        assertEquals("0.4.300", choice.offer!!.version.toString())
        assertEquals("0.5.0", choice.unfit!!.apk.version.toString())
    }

    @Test
    fun `a release without the line is never offered, and not shown to the user`() {
        val choice = UpdateCheck.choose("0.4.293", listOf(apk("0.4.301", minSdk = null), apk("0.4.300")), phone)
        assertEquals("0.4.300", choice.offer!!.version.toString())
        assertNull(choice.unfit)
        assertEquals(UnfitCause.NO_REQUIREMENTS, choice.leftOut.single().cause)
        assertNull(UpdateCheck.choose("0.4.293", listOf(apk("0.4.301", minSdk = null)), phone).offer)
    }

    @Test
    fun `a version refused before is no longer offered, a higher one is`() {
        val refused = setOf("0.4.300")
        assertNull(UpdateCheck.choose("0.4.293", listOf(apk("0.4.300")), phone, refused).offer)
        val next = UpdateCheck.choose("0.4.293", listOf(apk("0.4.300"), apk("0.4.301")), phone, refused)
        assertEquals("0.4.301", next.offer!!.version.toString())
    }

    @Test
    fun `nothing above the installed version, nothing offered`() {
        val choice = UpdateCheck.choose("0.4.293", listOf(apk("0.4.293"), apk("0.4.200")), phone)
        assertNull(choice.offer)
        assertNull(choice.unfit)
        assertNull(UpdateCheck.choose("dev", listOf(apk("0.5.0")), phone).offer)
    }

    @Test
    fun `Android versions are said in plain words`() {
        val expected =
            mapOf(
                26 to "8",
                27 to "8.1",
                28 to "9",
                29 to "10",
                30 to "11",
                31 to "12",
                32 to "12L",
                33 to "13",
                34 to "14",
                35 to "15",
                36 to "16",
                37 to "17",
            )
        expected.forEach { (api, name) -> assertEquals(name, AndroidVersions.name(api), "API $api") }
        assertEquals("API 40", AndroidVersions.name(40))
    }

    @Test
    fun `the releases of the API give their digest, their requirements and their note`() {
        val body =
            """
            [{"tag_name":"android-0.4.300","draft":false,"published_at":"2026-12-15T08:00:00Z",
              "body":"<!-- nouveautes -->\n## 2026-12-15\n- 📦 34 Mo à télécharger au lieu de 83\n<!-- /nouveautes -->\n<!-- toolmap: minSdk=26 abis=arm64-v8a,armeabi-v7a,x86_64 -->",
              "assets":[{"name":"ToolMap-release-0.4.300.apk","browser_download_url":"https://github.com/a/ToolMap-release-0.4.300.apk","size":34300000,
                         "digest":"sha256:ABCDEF0123456789abcdef0123456789abcdef0123456789abcdef0123456789"},
                        {"name":"ToolMap.apk","browser_download_url":"https://github.com/a/ToolMap.apk","size":34300000}]}]
            """.trimIndent()
        val apk = GitHubReleases.apks(body).single()
        assertEquals("abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789", apk.sha256)
        assertEquals(ApkRequirements(26, all), apk.requirements)
        assertEquals("📦 34 Mo à télécharger au lieu de 83", WhatsNew.linesOfNote(apk.note)!!.single().toString())
    }
}
