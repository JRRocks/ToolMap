package fr.toolmap.core.datalayer

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DataAgeTest {
    private val today = LocalDate.of(2026, 12, 16)

    @Test
    fun quietZonesTurnOldPastSixMonths() {
        // Aperçu 21-mise-a-jour-6-mois: data of 08/05/2026, « il y a 7 mois ».
        val may = LocalDate.of(2026, 5, 8)
        assertTrue(DataAge.isOld(may, today, DataAge.QUIET_MONTHS))
        assertEquals(7, DataAge.months(may, today))
        assertFalse(DataAge.isOld(LocalDate.of(2026, 6, 16), today, DataAge.QUIET_MONTHS))
    }

    @Test
    fun theNetworkTurnsOldPastThreeMonths() {
        assertTrue(DataAge.isOld(LocalDate.of(2026, 9, 15), today, DataAge.NETWORK_MONTHS))
        assertFalse(DataAge.isOld(LocalDate.of(2026, 9, 16), today, DataAge.NETWORK_MONTHS))
        assertEquals(0, DataAge.months(LocalDate.of(2026, 12, 20), today))
    }
}
