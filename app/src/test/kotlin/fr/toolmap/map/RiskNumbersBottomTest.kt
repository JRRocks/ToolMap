package fr.toolmap.map

import kotlin.test.Test
import kotlin.test.assertEquals

/** Where the free map of the numbers of the massifs ends at the bottom (P41.1.7.4.2). */
class RiskNumbersBottomTest {
    @Test
    fun `without a tool panel, the free map ends at the top of the bar`() {
        assertEquals(1700f, riskNumbersBottom(barTop = 1700, toolTop = null, fallback = 1828f))
    }

    @Test
    fun `before the bar is measured, the free map ends at the fallback`() {
        assertEquals(1828f, riskNumbersBottom(barTop = 0, toolTop = null, fallback = 1828f))
    }

    @Test
    fun `with a tool panel shown above the bar, the free map ends at the top of the panel`() {
        assertEquals(1200f, riskNumbersBottom(barTop = 1700, toolTop = 1200, fallback = 1828f))
        assertEquals(1200f, riskNumbersBottom(barTop = 0, toolTop = 1200, fallback = 1828f))
    }

    @Test
    fun `a panel lower than the bar does not lower the free map`() {
        assertEquals(1700f, riskNumbersBottom(barTop = 1700, toolTop = 1750, fallback = 1828f))
    }
}
