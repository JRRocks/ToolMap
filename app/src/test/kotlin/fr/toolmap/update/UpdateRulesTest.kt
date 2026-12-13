package fr.toolmap.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The small rules of the update: the resumed range (P41.18.2) and the notification after an update (P41.18.5). */
class UpdateRulesTest {
    @Test
    fun `a content range is read, a malformed one is not`() {
        assertEquals(ContentRange(1000, 1999, 83_175_838), ContentRange.parse("bytes 1000-1999/83175838"))
        assertEquals(ContentRange(0, 9, 10), ContentRange.parse("  bytes 0-9/10 "))
        assertNull(ContentRange.parse(null))
        assertNull(ContentRange.parse("bytes */83175838"))
        assertNull(ContentRange.parse("bytes 1000-1999/*"))
        assertNull(ContentRange.parse("items 0-9/10"))
    }

    @Test
    fun `the notification after an update needs the noted version and less than a day`() {
        val hour = 3_600_000L
        assertTrue(AfterUpdate.notifies("0.4.1101", 0, "0.4.1101", hour))
        assertFalse(AfterUpdate.notifies(null, 0, "0.4.1101", hour), "no update started from ToolMap")
        assertFalse(AfterUpdate.notifies("0.4.1102", 0, "0.4.1101", hour), "another version installed (Play, adb)")
        assertFalse(AfterUpdate.notifies("0.4.1101", 0, "0.4.1101", 24 * hour), "a day later")
        assertFalse(AfterUpdate.notifies("0.4.1101", 2 * hour, "0.4.1101", hour), "a clock put back")
    }
}
