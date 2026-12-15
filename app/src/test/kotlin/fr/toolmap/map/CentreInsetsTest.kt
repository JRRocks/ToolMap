package fr.toolmap.map

import org.junit.Test
import kotlin.test.assertEquals

/**
 * The room of the centre given to the camera (essai du 2026-12-15, R1): after a change of theme or of text size, the
 * screen is made anew and the panel of a tool (« Soleil et vue ») is measured two images later; the new map, often ready
 * before that, used to open without that room and slide there in 300 ms, up to 100 dp. The room it had before stands
 * for it meanwhile, kept with the state of the screen.
 */
class CentreInsetsTest {
    private val kept = intArrayOf(310, 742)

    @Test
    fun `until the panel of the tool is measured the room kept from before stands for it`() {
        // The first images of a screen made anew: nothing measured, no centre shift computed yet.
        assertEquals(310 to 742, centreInsets(measured = false, shifted = false, top = 0, bottom = 0, kept = kept))
    }

    @Test
    fun `once measured the room of the panel is given, or none`() {
        assertEquals(320 to 760, centreInsets(measured = true, shifted = true, top = 320, bottom = 760, kept = kept))
        // A tool that does not move the centre (the confirmation of a print), or a map too short for it.
        assertEquals(0 to 0, centreInsets(measured = true, shifted = false, top = 320, bottom = 760, kept = kept))
    }

    @Test
    fun `without a tool the room kept is never read`() {
        // A first tool opened: its panel not measured yet, the room kept is that of the map without a tool, none.
        assertEquals(
            0 to 0,
            centreInsets(measured = false, shifted = false, top = 0, bottom = 0, kept = intArrayOf(0, 0)),
        )
    }
}
