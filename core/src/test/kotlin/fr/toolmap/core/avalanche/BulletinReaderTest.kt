package fr.toolmap.core.avalanche

import fr.toolmap.core.problem.Problems
import fr.toolmap.core.terrain.TerrainMask
import java.time.LocalDateTime
import java.time.ZonedDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Bulletins written after the names of spec § 5.1 (the open readers of the Météo-France XML): no real bulletin could
 * be fetched when this was written; the official description is to be checked against them (rapport § 31).
 */
class BulletinReaderTest {
    private val reported = ArrayList<String>()
    private val previousSink = Problems.sink

    @BeforeTest
    fun listen() {
        Problems.sink = Problems.Sink { if (!it.expected) reported += it.where }
    }

    @AfterTest
    fun stop() {
        Problems.sink = previousSink
    }

    private fun read(xml: String) = BulletinReader.read(xml.toByteArray(Charsets.UTF_8))

    @Test
    fun `a bulletin split by altitude is read whole`() {
        val read = assertIs<BulletinRead.Read>(read(MONT_BLANC))
        val b = read.bulletin
        assertEquals(3, b.massif)
        assertEquals("FR-03", b.eawsRegion)
        assertEquals("MONT-BLANC", b.massifName)
        assertEquals(LocalDateTime.of(2026, 12, 8, 16, 0), b.issued)
        assertEquals(LocalDateTime.of(2026, 12, 9, 16, 0), b.validUntil)
        assertFalse(b.amended)
        assertEquals(
            Risk(2, null, "<2200", 3, null, ">2200", 2200, 3, "Risque marqué au-dessus de 2200 m.", 3, null),
            b.risk.copy(tomorrow = null),
        )
        assertEquals(LocalDateTime.of(2026, 12, 10, 0, 0), b.risk.tomorrow)
        assertEquals(TerrainMask.NW or TerrainMask.N or TerrainMask.NE or TerrainMask.E, b.aspects)
        assertEquals("Plaques à vent.", b.accidental)
        assertEquals("Départs spontanés possibles.", b.natural)
        assertEquals("", b.notice)
        assertEquals("Neige ventée", b.stabilityTitle)
        assertEquals(listOf(2, 4), b.situations)
        assertEquals(SnowCover(1100, 1400, listOf(SnowLevel(1500, 40, 20), SnowLevel(2500, 120, 90))), b.snow)
        assertTrue(reported.isEmpty())
    }

    @Test
    fun `validity follows the French time and a bulletin without one ends with the day after its issue`() {
        val b = assertIs<BulletinRead.Read>(read(MONT_BLANC)).bulletin
        // 16:00 in Paris in winter is 15:00 UTC.
        assertFalse(b.isExpiredAt(ZonedDateTime.parse("2026-12-09T14:59:00Z")))
        assertTrue(b.isExpiredAt(ZonedDateTime.parse("2026-12-09T15:01:00Z")))
        val undated =
            MONT_BLANC.replace(
                " DATEVALIDITE=\"2026-12-09T16:00:00\"",
                "",
            ).replace(" DATEECHEANCE=\"2026-12-09T16:00:00\"", "")
        val open = assertIs<BulletinRead.Read>(read(undated)).bulletin
        assertNull(open.validUntil)
        // Issued on 8 December at 16:00: usable until the end of 9 December in Paris (23:00 UTC), never after.
        assertFalse(open.isExpiredAt(ZonedDateTime.parse("2026-12-09T22:59:00Z")))
        assertTrue(open.isExpiredAt(ZonedDateTime.parse("2026-12-09T23:00:00Z")))
    }

    @Test
    fun `empty levels are not given, an amended bulletin says so, no snow cover is no limit`() {
        val xml =
            """<?xml version="1.0" encoding="UTF-8"?>
            <BULLETINS_NEIGE_AVALANCHE TYPEBULLETIN="BRA" ID="12" MASSIF="QUEYRAS" DATEBULLETIN="2026-12-08T16:00:00"
                AMENDEMENT="true">
              <CARTOUCHERISQUE>
                <RISQUE RISQUE1="1" EVOLURISQUE1="" LOC1="" RISQUE2="" EVOLURISQUE2="" LOC2="" ALTITUDE=""
                    RISQUEMAXI="1" COMMENTAIRE="" RISQUEMAXIJ2="" DATE_RISQUE_J2=""/>
                <PENTE N="false" NE="false" E="false" SE="false" S="false" SW="false" W="false" NW="false"/>
              </CARTOUCHERISQUE>
              <ENNEIGEMENT LimiteNord="-1" LimiteSud="-1"/>
            </BULLETINS_NEIGE_AVALANCHE>"""
        val b = assertIs<BulletinRead.Read>(read(xml)).bulletin
        assertTrue(b.amended)
        assertEquals(1, b.risk.level1)
        assertNull(b.risk.level2)
        assertNull(b.risk.altitude)
        assertEquals(0, b.aspects)
        assertEquals(SnowCover(null, null, emptyList()), b.snow)
        assertEquals(emptyList(), b.situations)
    }

    @Test
    fun `out of season the answer is a lone message, not a problem`() {
        val read = read("""<?xml version="1.0" encoding="UTF-8"?><message>Pas de bulletin disponible</message>""")
        assertEquals(BulletinRead.NoBulletin("Pas de bulletin disponible"), read)
        assertTrue(reported.isEmpty())
    }

    @Test
    fun `unreadable XML or a bulletin we do not know is reported`() {
        assertEquals(BulletinRead.Unreadable, read("<BULLETINS_NEIGE_AVALANCHE ID=\"3\""))
        assertEquals(listOf("avalanche.bulletin.xml"), reported)
        reported.clear()
        assertEquals(BulletinRead.Unreadable, read("<html><body>Maintenance</body></html>"))
        assertEquals(BulletinRead.Unreadable, read(MONT_BLANC.replace("RISQUE2=\"3\"", "RISQUE2=\"fort\"")))
        assertEquals(BulletinRead.Unreadable, read(MONT_BLANC.replace("RISQUE2=\"3\"", "RISQUE2=\"6\"")))
        assertEquals(BulletinRead.Unreadable, read(MONT_BLANC.replace("2026-12-08T16:00:00", "8 décembre")))
        assertEquals(List(4) { "avalanche.bulletin.format" }, reported)
    }

    @Test
    fun `a document type with entities is refused before reading`() {
        val bomb =
            """<?xml version="1.0"?><!DOCTYPE m [<!ENTITY a "aaaa"><!ENTITY b "&a;&a;&a;">]><message>&b;</message>"""
        assertEquals(BulletinRead.Unreadable, read(bomb))
    }

    private companion object {
        val MONT_BLANC =
            """<?xml version="1.0" encoding="UTF-8"?>
            <BULLETINS_NEIGE_AVALANCHE TYPEBULLETIN="BRA" ID="3" MASSIF="MONT-BLANC" DATEBULLETIN="2026-12-08T16:00:00"
                DATEECHEANCE="2026-12-09T16:00:00" DATEVALIDITE="2026-12-09T16:00:00"
                DATEDIFFUSION="2026-12-08T16:05:00" AMENDEMENT="false">
              <CARTOUCHERISQUE>
                <RISQUE RISQUE1="2" EVOLURISQUE1="" LOC1="&lt;2200" RISQUE2="3" EVOLURISQUE2="" LOC2="&gt;2200"
                    ALTITUDE="2200" RISQUEMAXI="3" COMMENTAIRE="Risque marqué au-dessus de 2200 m." RISQUEMAXIJ2="3"
                    DATE_RISQUE_J2="2026-12-10T00:00:00"/>
                <PENTE N="true" NE="true" E="true" SE="false" S="false" SW="false" W="false" NW="true"
                    COMMENTAIRE="Pentes nord"/>
                <NATUREL>Départs spontanés possibles.</NATUREL>
                <ACCIDENTEL>Plaques à vent.</ACCIDENTEL>
                <RESUME>Risque marqué en altitude.</RESUME>
                <AVIS/>
              </CARTOUCHERISQUE>
              <STABILITE>
                <TITRE>Neige ventée</TITRE>
                <TEXTE>Des plaques récentes reposent sur une neige sans cohésion.</TEXTE>
                <SitAvalTyp SAT1="2" SAT2="4"/>
              </STABILITE>
              <ENNEIGEMENT LimiteNord="1100" LimiteSud="1400">
                <NIVEAU ALTI="1500" N="40" S="20"/>
                <NIVEAU ALTI="2500" N="120" S="90"/>
              </ENNEIGEMENT>
              <METEO><ECHEANCE DATE="2026-12-09T06:00:00"/></METEO>
            </BULLETINS_NEIGE_AVALANCHE>"""
    }
}
