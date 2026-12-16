package fr.toolmap.received

import kotlin.test.Test
import kotlin.test.assertEquals

/** The guard of the sheet (`sheet.settled`): where a sheet open at its full height stands, with its card or without. */
class ExpectedSheetTopTest {
    @Test
    fun `without the card the sheet pads the navigation bar under its content`() {
        assertEquals(2400 - 900 - 58 - 63, expectedSheetTop(2400, 900, 58, 63, insetsInside = false))
    }

    @Test
    fun `with the card the navigation bar is already in the content`() {
        // Essai of 0.4.1214 at 411 dp: the sheet with the card stopped 63 px above the old guess, at its full height.
        assertEquals(2400 - 1100, expectedSheetTop(2400, 1100, 0, 63, insetsInside = true))
    }
}
