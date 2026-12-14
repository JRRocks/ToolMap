package fr.toolmap.core.network

import fr.toolmap.core.datalayer.NetworkParams.Operator
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** What the map and the sheet of an antenna say of a support (P41.12.5, aperçu 06-fiche-antenne). */
class AntennaSummaryTest {
    private val site =
        AntennaFile.site(
            "1722557\t45.87944\t6.88722\t21\tAiguille du Midi\t" +
                "free|2024-05-31|5G NR 3500/200.240.340,LTE 700/200.240.340;" +
                "sfr|2017-07-18|GSM 900/200,UMTS 2100/240,LTE 800/340,5G NR 3500/200;" +
                "bouygues|2000-02-22|GSM 900/200,UMTS 900/240,LTE 1800/340,5G NR 3500/200",
        )!!

    @Test
    fun `operators with the same generations share a line, the one drawn first`() {
        val groups = AntennaSummary.groups(site, Operator.FREE)
        assertEquals(
            listOf(
                AntennaSummary.Group(listOf(Operator.FREE), listOf(4, 5)),
                AntennaSummary.Group(listOf(Operator.BOUYGUES, Operator.SFR), listOf(2, 3, 4, 5)),
            ),
            groups,
        )
        assertEquals(listOf(Operator.BOUYGUES, Operator.SFR), AntennaSummary.groups(site, Operator.SFR)[0].operators)
        assertEquals(listOf(Operator.BOUYGUES, Operator.SFR), AntennaSummary.groups(site, null)[0].operators)
    }

    @Test
    fun `the sectors are the azimuths of every system, once each`() {
        assertEquals(listOf(200, 240, 340), AntennaSummary.sectors(site))
    }

    @Test
    fun `the dates of service, the operator drawn first, then the newest`() {
        assertEquals(
            listOf(
                Operator.FREE to LocalDate.of(2024, 5, 31),
                Operator.SFR to LocalDate.of(2017, 7, 18),
                Operator.BOUYGUES to LocalDate.of(2000, 2, 22),
            ),
            AntennaSummary.since(site, Operator.FREE),
        )
        assertEquals(Operator.BOUYGUES, AntennaSummary.since(site, Operator.BOUYGUES).first().first)
    }

    @Test
    fun `a point of the map is on when the support carries the operator drawn`() {
        assertTrue(AntennaSummary.carries(site, Operator.FREE))
        assertFalse(AntennaSummary.carries(site, Operator.ORANGE))
        assertTrue(AntennaSummary.carries(site, Operator.ALL))
        assertEquals(
            """{"type":"FeatureCollection","features":[{"type":"Feature","geometry":{"type":"Point",""" +
                """"coordinates":[6.887220,45.879440]},"properties":{"id":1722557,"on":false}}]}""",
            AntennaSummary.geoJson(listOf(site), Operator.ORANGE),
        )
        assertEquals(
            """{"type":"FeatureCollection","features":[]}""",
            AntennaSummary.geoJson(emptyList(), Operator.ALL),
        )
    }
}
