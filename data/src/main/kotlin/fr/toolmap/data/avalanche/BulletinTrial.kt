package fr.toolmap.data.avalanche

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * A made-up bulletin of the Mont-Blanc (massif 3), for trying on an emulator the screens that need one (banners,
 * « Bulletin », figures of the massifs, « Rando Hiver » following the bulletin) without a key or a network: testing
 * tools only (`dumpsys … avalanche-trial`, debug builds). Written after the names of spec § 5.1, as the reader's tests:
 * level 2 below 2200 m and 3 above, slopes NW to E, snow from 1100 m north and 1400 m south. Issued an hour before
 * [now] (French time), valid 24 hours.
 */
object BulletinTrial {
    const val DUMP_ARGUMENT = "avalanche-trial"
    const val MASSIF = 3

    private val TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

    fun xml(now: LocalDateTime): ByteArray {
        val issued = now.truncatedTo(ChronoUnit.HOURS).minusHours(1)
        val until = issued.plusDays(1)
        val day2 = issued.toLocalDate().plusDays(2).atStartOfDay()
        return """<?xml version="1.0" encoding="UTF-8"?>
<BULLETINS_NEIGE_AVALANCHE TYPEBULLETIN="BRA" ID="$MASSIF" MASSIF="MONT-BLANC" DATEBULLETIN="${TIME.format(issued)}"
    DATEECHEANCE="${TIME.format(until)}" DATEVALIDITE="${TIME.format(until)}"
    DATEDIFFUSION="${TIME.format(issued.plusMinutes(5))}" AMENDEMENT="false">
  <CARTOUCHERISQUE>
    <RISQUE RISQUE1="2" EVOLURISQUE1="" LOC1="&lt;2200" RISQUE2="3" EVOLURISQUE2="" LOC2="&gt;2200"
        ALTITUDE="2200" RISQUEMAXI="3" COMMENTAIRE="Bulletin d'essai : risque marqué au-dessus de 2200 m."
        RISQUEMAXIJ2="3" DATE_RISQUE_J2="${TIME.format(day2)}"/>
    <PENTE N="true" NE="true" E="true" SE="false" S="false" SW="false" W="false" NW="true" COMMENTAIRE="Pentes nord"/>
    <NATUREL>Bulletin d'essai : départs spontanés possibles.</NATUREL>
    <ACCIDENTEL>Bulletin d'essai : plaques à vent.</ACCIDENTEL>
    <RESUME>Bulletin d'essai : risque marqué en altitude.</RESUME>
    <AVIS/>
  </CARTOUCHERISQUE>
  <STABILITE>
    <TITRE>Neige ventée</TITRE>
    <TEXTE>Bulletin d'essai, écrit par les outils d'essai de ToolMap : ce n'est pas un bulletin de Météo-France.</TEXTE>
    <SitAvalTyp SAT1="2" SAT2="4"/>
  </STABILITE>
  <ENNEIGEMENT LimiteNord="1100" LimiteSud="1400">
    <NIVEAU ALTI="1500" N="40" S="20"/>
    <NIVEAU ALTI="2500" N="120" S="90"/>
  </ENNEIGEMENT>
  <METEO><ECHEANCE DATE="${TIME.format(issued.plusHours(14))}"/></METEO>
</BULLETINS_NEIGE_AVALANCHE>
""".toByteArray(Charsets.UTF_8)
    }
}
