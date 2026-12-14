package fr.toolmap.core.avalanche

import fr.toolmap.core.problem.ProblemScrubber
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.settings.AppSettingsCodec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AvalancheSettingsTest {
    @Test
    fun `200, 401 and 403 give their status, anything else none`() {
        assertEquals(KeyStatus.VALID, KeyStatus.ofHttp(200))
        assertEquals(KeyStatus.REFUSED, KeyStatus.ofHttp(401))
        assertEquals(KeyStatus.NO_SUBSCRIPTION, KeyStatus.ofHttp(403))
        for (code in listOf(301, 404, 429, 500, 503)) assertNull(KeyStatus.ofHttp(code))
    }

    @Test
    fun `a new key forgets the answer about the old one`() {
        val checked = AvalancheSettings(apiKey = KEY, keyCheck = KeyCheck(KeyStatus.VALID, 1L))
        assertEquals(checked, checked.withKey(KEY))
        val other = checked.withKey(KEY + "x")
        assertEquals(KEY + "x", other.apiKey)
        assertNull(other.keyCheck)
    }

    @Test
    fun `the key is never in the text of the settings`() {
        val settings = AppSettings(avalanche = AvalancheSettings(apiKey = KEY))
        assertFalse(settings.toString().contains(KEY))
        assertTrue(settings.avalanche.toString().contains("<clé>"))
        assertTrue(AvalancheSettings().toString().contains("<aucune>"))
    }

    @Test
    fun `a key quoted in a message is removed from the tickets`() {
        assertFalse(ProblemScrubber.message("HTTP 401 for apikey $KEY").contains(KEY))
        assertFalse(ProblemScrubber.message("Unexpected char in header value: $KEY").contains(KEY))
    }

    @Test
    fun `the key is saved with the settings and read back`() {
        val settings =
            AppSettings(
                avalanche =
                    AvalancheSettings(apiKey = KEY, keyCheck = KeyCheck(KeyStatus.NO_SUBSCRIPTION, 42L), keepDays = 7),
            )
        assertEquals(settings, AppSettingsCodec.decodeOrDefault(AppSettingsCodec.encode(settings)))
    }

    @Test
    fun `settings written before the bulletins read with the defaults`() {
        val old =
            AppSettingsCodec.encode(
                AppSettings(),
            ).replace(Regex(""""avalanche":\s*\{[^\}]*\{?[^\}]*\}?[^\}]*\},?"""), "")
        assertFalse(old.contains("avalanche"))
        assertEquals(AvalancheSettings(), AppSettingsCodec.decodeOrDefault(old).avalanche)
    }

    @Test
    fun `the defaults keep the key and its check`() {
        val check = KeyCheck(KeyStatus.VALID, 7L)
        val changed =
            AppSettings(
                gloves = true,
                avalanche = AvalancheSettings(enabled = false, apiKey = KEY, keyCheck = check, dailyDownload = false),
            )
        val reset = changed.defaults()
        assertFalse(reset.gloves)
        assertEquals(AvalancheSettings(apiKey = KEY, keyCheck = check), reset.avalanche)
    }

    @Test
    fun `the minimum slope stays within 25 to 35 degrees, 30 by default`() {
        assertEquals(30, AvalancheSettings().slope)
        assertEquals(28, AvalancheSettings(minSlope = 28).slope)
        assertEquals(25, AvalancheSettings(minSlope = 5).slope)
        assertEquals(35, AvalancheSettings(minSlope = 60).slope)
        val kept = AppSettings(avalanche = AvalancheSettings(minSlope = 27))
        assertEquals(27, AppSettingsCodec.decodeOrDefault(AppSettingsCodec.encode(kept)).avalanche.slope)
    }

    @Test
    fun `the window of the first activation is shown until Afficher, and kept in the file`() {
        assertFalse(AvalancheSettings().introSeen)
        val seen = AppSettings(avalanche = AvalancheSettings(introSeen = true))
        assertTrue(AppSettingsCodec.decodeOrDefault(AppSettingsCodec.encode(seen)).avalanche.introSeen)
    }

    private companion object {
        /** A made-up key, of the shape of the real ones. */
        const val KEY = "eyJ0ZXN0IjoidG9vbG1hcCJ9.c2FtcGxlS2V5Rm9yVGVzdHM3ZjlhMTIz"
    }
}
