package fr.toolmap.core.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppUpdateTest {
    @Test
    fun `versions compare number by number, not as text`() {
        val v = { s: String -> AppVersion.parse(s)!! }
        assertTrue(v("0.4.131") > v("0.4.126"))
        assertTrue(v("0.4.100") > v("0.4.99"))
        assertTrue(v("0.5.0") > v("0.4.999"))
        assertTrue(v("1.0.0") > v("0.9.9"))
        assertEquals(0, v("0.4").compareTo(v("0.4.0")))
        assertEquals("0.4.126", v(" 0.4.126 ").toString())
    }

    @Test
    fun `a version with a suffix or an empty part is not read`() {
        assertNull(AppVersion.parse("0.4.126-debug"))
        assertNull(AppVersion.parse("0..1"))
        assertNull(AppVersion.parse(""))
        assertNull(AppVersion.parse("+1.2.3"))
        assertNull(AppVersion.parse("1.2.3.4.5"))
    }

    @Test
    fun `the highest debug APK of the releases is kept`() {
        val apk = GitHubReleases.latestApk(RELEASES)!!
        assertEquals("0.4.131", apk.version.toString())
        assertEquals(
            "https://github.com/JRRocks/ToolMap/releases/download/debug-abc1234/ToolMap-debug-0.4.131.apk",
            apk.url,
        )
        assertEquals(87_205_946L, apk.sizeBytes)
        assertEquals("2026-10-29T10:17:37Z", apk.publishedAt)
    }

    @Test
    fun `an Android release of a work branch counts as much as the debug pre-release of main`() {
        val body =
            """
            [
              {"tag_name":"ios-0.2.1","draft":false,"prerelease":true,"assets":[{"name":"ToolMap-ios-simulator-0.2.1.zip","browser_download_url":"https://x/ios.zip","size":1}]},
              {"tag_name":"android-0.4.145","draft":false,"prerelease":false,"published_at":"2026-10-29T21:21:03Z","assets":[{"name":"ToolMap-debug-0.4.145.apk","browser_download_url":"https://github.com/JRRocks/ToolMap/releases/download/android-0.4.145/ToolMap-debug-0.4.145.apk","size":87360074}]},
              {"tag_name":"android-0.4.144","draft":false,"prerelease":false,"assets":[{"name":"ToolMap-debug-0.4.144.apk","browser_download_url":"https://x/144.apk","size":1}]},
              {"tag_name":"debug-6fa0aec","draft":false,"prerelease":true,"assets":[{"name":"ToolMap-debug-0.4.134.apk","browser_download_url":"https://x/134.apk","size":1}]}
            ]
            """.trimIndent()
        val apk = GitHubReleases.latestApk(body)!!
        assertEquals("0.4.145", apk.version.toString())
        assertEquals(
            "https://github.com/JRRocks/ToolMap/releases/download/android-0.4.145/ToolMap-debug-0.4.145.apk",
            apk.url,
        )
        assertEquals(apk, UpdateDecision.offer("0.4.144", apk))
        assertNull(UpdateDecision.offer("0.4.145", apk))
    }

    @Test
    fun `the copy ToolMap apk of a release is not read as a version`() {
        // ADR-137: every release android-<version> also carries ToolMap.apk, the target of the fixed link.
        val body =
            """
            [
              {"tag_name":"android-0.4.270","draft":false,"assets":[{"name":"ToolMap.apk","browser_download_url":"https://x/latest.apk","size":45000000},{"name":"ToolMap-release-0.4.270.apk","browser_download_url":"https://x/270.apk","size":45000000}]}
            ]
            """.trimIndent()
        val apk = GitHubReleases.latestApk(body)!!
        assertEquals("0.4.270", apk.version.toString())
        assertEquals("https://x/270.apk", apk.url)
        assertEquals(
            "https://github.com/JRRocks/ToolMap/releases/latest/download/ToolMap.apk",
            GitHubReleases.LATEST_APK_LINK,
        )
    }

    @Test
    fun `drafts, other tags and other files are left out`() {
        val body =
            """
            [
              {"tag_name":"debug-1111111","draft":true,"assets":[{"name":"ToolMap-debug-0.9.0.apk","browser_download_url":"https://x/a.apk","size":1}]},
              {"tag_name":"v0.8.0","draft":false,"assets":[{"name":"ToolMap-debug-0.8.0.apk","browser_download_url":"https://x/b.apk","size":1}]},
              {"tag_name":"debug-2222222","draft":false,"assets":[{"name":"ToolMap-benchmark-0.7.0.apk","browser_download_url":"https://x/c.apk","size":1},{"name":"notes.txt","browser_download_url":"https://x/d","size":1}]}
            ]
            """.trimIndent()
        assertNull(GitHubReleases.latestApk(body))
    }

    @Test
    fun `the release APK of an Android release is read, above an older debug one`() {
        // ADR-121: releases carry ToolMap-release-<version>.apk; those published before carried the debug APK.
        val body =
            """
            [
              {"tag_name":"android-0.4.231","draft":false,"assets":[{"name":"ToolMap-release-0.4.231.apk","browser_download_url":"https://x/231.apk","size":45000000}]},
              {"tag_name":"android-0.4.230","draft":false,"assets":[{"name":"ToolMap-debug-0.4.230.apk","browser_download_url":"https://x/230.apk","size":1}]}
            ]
            """.trimIndent()
        val apk = GitHubReleases.latestApk(body)!!
        assertEquals("0.4.231", apk.version.toString())
        assertEquals("https://x/231.apk", apk.url)
        assertEquals(apk, UpdateDecision.offer("0.4.230", apk))
    }

    @Test
    fun `an answer that is not a list of releases gives nothing`() {
        assertNull(GitHubReleases.latestApk("""{"message":"API rate limit exceeded"}"""))
        assertNull(GitHubReleases.latestApk("<html>"))
        assertNull(GitHubReleases.latestApk("[]"))
    }

    @Test
    fun `only a strictly higher version over https is offered`() {
        val apk = GitHubReleases.latestApk(RELEASES)!!
        assertEquals(apk, UpdateDecision.offer("0.4.126", apk))
        assertNull(UpdateDecision.offer("0.4.131", apk))
        assertNull(UpdateDecision.offer("0.4.140", apk))
        assertNull(UpdateDecision.offer("local", apk))
        assertNull(UpdateDecision.offer("0.4.126", apk.copy(url = "http://example.org/a.apk")))
        assertNull(UpdateDecision.offer("0.4.126", null))
    }

    @Test
    fun `the room asked for is the APK rounded up to 10 MB`() {
        assertEquals(90_000_000L, UpdateDecision.roomFor(87_205_946))
        assertEquals(90_000_000L, UpdateDecision.roomFor(90_000_000))
        assertEquals(100_000_000L, UpdateDecision.roomFor(90_000_001))
        assertEquals(10_000_000L, UpdateDecision.roomFor(0))
    }

    private companion object {
        val RELEASES =
            """
            [
              {
                "tag_name": "debug-abc1234",
                "name": "ToolMap debug 0.4.131 (abc1234)",
                "draft": false,
                "prerelease": true,
                "published_at": "2026-10-29T10:17:37Z",
                "assets": [
                  {
                    "name": "ToolMap-debug-0.4.131.apk",
                    "size": 87205946,
                    "browser_download_url": "https://github.com/JRRocks/ToolMap/releases/download/debug-abc1234/ToolMap-debug-0.4.131.apk"
                  }
                ]
              },
              {
                "tag_name": "debug-0000000",
                "draft": false,
                "prerelease": true,
                "published_at": "2026-10-28T09:00:00Z",
                "assets": [
                  {"name": "ToolMap-debug-0.4.99.apk", "size": 1, "browser_download_url": "https://x/old.apk"}
                ]
              }
            ]
            """.trimIndent()
    }

    @Test
    fun `an update needs twice the APK, or what is left plus the APK once part of it is written`() {
        assertEquals(68_600_000L, UpdateDecision.neededBytes(34_300_000))
        assertEquals(34_300_000L + 13_300_000L, UpdateDecision.neededBytes(34_300_000, 21_000_000))
        assertEquals(34_300_000L, UpdateDecision.neededBytes(34_300_000, 40_000_000))
        assertEquals(0L, UpdateDecision.neededBytes(0))
        assertEquals(70_000_000L, UpdateDecision.roomFor(UpdateDecision.neededBytes(34_300_000)))
    }
}
