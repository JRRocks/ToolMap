package fr.toolmap.core.geo

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** Vectors of the published Open Location Code test data (decoding.csv): the centre of each area. */
class PlusCodeTest {
    private fun assertCentre(
        code: String,
        lat: Double,
        lon: Double,
    ) {
        val (la, lo) = assertNotNull(PlusCode.decode(code), code)
        assertEquals(lat, la, 1e-9, code)
        assertEquals(lon, lo, 1e-9, code)
    }

    @Test
    fun `full codes give the centre of their area`() {
        assertCentre("7FG49QCJ+2V", (20.37 + 20.370125) / 2, (2.782125 + 2.78225) / 2)
        assertCentre("7FG49QCJ+2VX", (20.3701 + 20.370125) / 2, (2.78221875 + 2.78225) / 2)
        assertCentre("7fg49qcj+2v", (20.37 + 20.370125) / 2, (2.782125 + 2.78225) / 2)
    }

    @Test
    fun `short, odd and impossible codes give nothing`() {
        assertNull(PlusCode.decode("33RC+R4"))
        assertNull(PlusCode.decode("8FQ833RC+R"))
        assertNull(PlusCode.decode("FFQ833RC+R4"))
        assertNull(PlusCode.decode("8FQ833RA+R4"))
        assertNull(PlusCode.decode("8FQ833RC+R4+"))
    }
}
