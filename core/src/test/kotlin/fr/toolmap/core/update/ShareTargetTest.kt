package fr.toolmap.core.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ShareTargetTest {
    @Test
    fun `the line of « Partager l'app »`() {
        // No check yet: nothing is known.
        assertNull(ShareTarget.line(null, null, true, "0.4.293", 26))
        // ToolMap is the newest version: its own requirement, even when the release has no line.
        assertEquals(ShareLine(26), ShareTarget.line("0.4.293", null, true, "0.4.293", 26))
        assertEquals(ShareLine(26), ShareTarget.line("0.4.292", 28, true, "0.4.293", 26))
        // A newer version: what it asks for.
        assertEquals(ShareLine(26), ShareTarget.line("0.4.294", 26, true, "0.4.293", 26))
        // A newer version without its line: unknown.
        assertNull(ShareTarget.line("0.4.294", null, true, "0.4.293", 26))
        // A newer version that does not go on this phone: « Ce lien donne la 0.5.0, pour Android 9 ou plus ».
        assertEquals(ShareLine(28, "0.5.0"), ShareTarget.line("0.5.0", 28, false, "0.4.293", 26))
        // A version name that cannot be read: nothing.
        assertNull(ShareTarget.line("latest", 26, true, "0.4.293", 26))
    }
}
