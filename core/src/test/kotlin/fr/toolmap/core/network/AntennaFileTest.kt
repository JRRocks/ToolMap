package fr.toolmap.core.network

import fr.toolmap.core.datalayer.NetworkParams.Operator
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/** The France file of the antennas (P41.12.2): the lines written by tools/data/anfr_compact.py (its test, same lines). */
class AntennaFileTest {
    @Test
    fun `the header gives the date of the data`() {
        assertEquals(LocalDate.of(2026, 12, 3), AntennaFile.header("toolmap-anfr\t1\t2026-12-03"))
        assertFailsWith<AntennaFormatException> { AntennaFile.header("id;adm_lb_nom;sup_id") }
        assertFailsWith<AntennaFormatException> { AntennaFile.header("toolmap-anfr\t2\t2026-12-03") }
        assertFailsWith<AntennaFormatException> { AntennaFile.header(null) }
    }

    @Test
    fun `a support with two operators, their systems and azimuths`() {
        val site =
            AntennaFile.site(
                "1722557\t45.87861\t6.88722\t21.5\tAiguille du Midi\t" +
                    "free|2024-05-31|5G NR 3500/200.240.340,LTE 700/200.240.340;sfr|2017-07-18|GSM 900/",
            )!!
        assertEquals(1722557L, site.supportId)
        assertEquals(45.87861, site.lat)
        assertEquals(21.5, site.heightMeters)
        assertEquals("Aiguille du Midi", site.place)
        assertEquals(listOf(Operator.FREE, Operator.SFR), site.operators.map { it.operator })
        assertEquals(LocalDate.of(2024, 5, 31), site.operators[0].since)
        assertEquals(AntennaSystem("5G NR 3500", listOf(200, 240, 340)), site.operators[0].systems[0])
        assertEquals(AntennaSystem("GSM 900", emptyList()), site.operators[1].systems.single())
    }

    @Test
    fun `no height and no date are allowed`() {
        val site = AntennaFile.site("900126\t45.30000\t5.70000\t\tSans hauteur\torange||LTE 1800/10")!!
        assertNull(site.heightMeters)
        assertNull(site.operators.single().since)
    }

    @Test
    fun `a line that does not read is left out`() {
        listOf(
            "",
            "1\t45\t6\t20\tx",
            "x\t45\t6\t20\tLieu\tfree||LTE 700/0",
            "1\t95\t6\t20\tLieu\tfree||LTE 700/0",
            "1\t45\t6\tdix\tLieu\tfree||LTE 700/0",
            "1\t45\t6\t20\tLieu\ttdf||FM/0",
            "1\t45\t6\t20\tLieu\ttous||LTE 700/0",
            "1\t45\t6\t20\tLieu\tfree|31/05/2024|LTE 700/0",
            "1\t45\t6\t20\tLieu\tfree||LTE 700/400",
            "1\t45\t6\t20\tLieu\tfree||",
            "1\t45\t6\t20\tLieu\t",
        ).forEach { assertNull(AntennaFile.site(it), it) }
    }
}
