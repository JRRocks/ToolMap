package fr.toolmap.core.avalanche

import fr.toolmap.core.problem.Problems
import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.core.xml.SafeSax
import fr.toolmap.core.xml.XmlReadException
import org.xml.sax.Attributes
import org.xml.sax.helpers.DefaultHandler
import java.time.LocalDateTime
import java.time.format.DateTimeParseException

/**
 * Reads the XML of a Météo-France avalanche bulletin (API « Données Publiques BRA », `format=xml`; spec
 * `slope-zone-maps.md` § 5.1). The names follow the open readers of this XML (the official description could not be
 * read when this was written): root attributes `ID` (massif number), `MASSIF` (its name), `DATEBULLETIN`,
 * `DATEECHEANCE`, `DATEVALIDITE`, `DATEDIFFUSION`, `AMENDEMENT`; `CARTOUCHERISQUE` with `RISQUE`, `PENTE`,
 * `NATUREL`, `ACCIDENTEL`, `RESUME`, `AVIS`; `STABILITE` with `TITRE`, `TEXTE`, `SitAvalTyp`; `ENNEIGEMENT` with
 * `NIVEAU`. Unknown elements are skipped. A lone `<message>` is the answer out of season; anything else that is not a
 * bulletin is reported (`Problems.report`), as the format may have changed.
 */
object BulletinReader {
    private val ASPECT_BITS =
        listOf(
            "N" to TerrainMask.N,
            "NE" to TerrainMask.NE,
            "E" to TerrainMask.E,
            "SE" to TerrainMask.SE,
            "S" to TerrainMask.S,
            "SW" to TerrainMask.SW,
            "W" to TerrainMask.W,
            "NW" to TerrainMask.NW,
        )

    fun read(xml: ByteArray): BulletinRead {
        val handler = Handler()
        try {
            SafeSax.parse(xml, handler)
        } catch (e: XmlReadException) {
            Problems.report("avalanche.bulletin.xml", e, "bytes" to xml.size)
            return BulletinRead.Unreadable
        }
        handler.message?.let { return BulletinRead.NoBulletin(it.trim()) }
        return try {
            BulletinRead.Read(handler.bulletin())
        } catch (e: BulletinFormatException) {
            Problems.report("avalanche.bulletin.format", e, "root" to handler.root)
            BulletinRead.Unreadable
        }
    }

    /** A bulletin without what every bulletin has (massif, date), or with a value of the wrong kind. */
    class BulletinFormatException(
        message: String,
        cause: Throwable? = null,
    ) : Exception(message, cause)

    private class Handler : DefaultHandler() {
        var root: String? = null
        var message: String? = null
        private var rootAttributes: Map<String, String> = emptyMap()
        private var risk: Map<String, String> = emptyMap()
        private var slopes: Map<String, String> = emptyMap()
        private var snow: Map<String, String>? = null
        private val levels = ArrayList<Map<String, String>>()
        private val situations = ArrayList<Int>()
        private val texts = HashMap<String, String>()
        private val path = ArrayList<String>()
        private val text = StringBuilder()

        override fun startElement(
            uri: String?,
            localName: String?,
            qName: String,
            attributes: Attributes,
        ) {
            val name = localName?.takeIf { it.isNotEmpty() } ?: qName
            if (path.isEmpty()) {
                root = name
                rootAttributes = attributes.toMap()
            }
            val parent = path.lastOrNull()
            when {
                name == "RISQUE" && parent == "CARTOUCHERISQUE" -> {
                    risk = attributes.toMap()
                }

                name == "PENTE" && parent == "CARTOUCHERISQUE" -> {
                    slopes = attributes.toMap()
                }

                name == "ENNEIGEMENT" -> {
                    snow = attributes.toMap()
                }

                name == "NIVEAU" && parent == "ENNEIGEMENT" -> {
                    levels += attributes.toMap()
                }

                name == "SitAvalTyp" -> {
                    listOf("SAT1", "SAT2").mapNotNullTo(situations) { attributes.getValue(it)?.trim()?.toIntOrNull() }
                }
            }
            path += name
            text.setLength(0)
        }

        override fun characters(
            ch: CharArray,
            start: Int,
            length: Int,
        ) {
            text.append(ch, start, length)
        }

        override fun endElement(
            uri: String?,
            localName: String?,
            qName: String,
        ) {
            val name = path.removeAt(path.size - 1)
            val parent = path.lastOrNull()
            val key =
                when {
                    path.isEmpty() && name.equals("message", ignoreCase = true) -> {
                        message = text.toString()
                        null
                    }

                    parent == "CARTOUCHERISQUE" && name in CARTOUCHE_TEXTS -> {
                        name
                    }

                    parent == "STABILITE" && name in STABILITY_TEXTS -> {
                        "STABILITE/$name"
                    }

                    else -> {
                        null
                    }
                }
            if (key != null) texts[key] = text.toString().trim()
            text.setLength(0)
        }

        fun bulletin(): AvalancheBulletin {
            val massif =
                rootAttributes["ID"]?.trim()?.toIntOrNull()
                    ?: rootAttributes["MASSIF"]?.trim()?.toIntOrNull()
                    ?: throw BulletinFormatException("no massif number on <$root>")
            val name = rootAttributes["MASSIF"]?.trim()?.takeIf { it.toIntOrNull() == null }.orEmpty()
            val issued = date(rootAttributes["DATEBULLETIN"]) ?: throw BulletinFormatException("no DATEBULLETIN")
            return AvalancheBulletin(
                massif = massif,
                massifName = name,
                issued = issued,
                validUntil = date(rootAttributes["DATEVALIDITE"]) ?: date(rootAttributes["DATEECHEANCE"]),
                nextIssue = date(rootAttributes["DATEECHEANCE"]),
                published = date(rootAttributes["DATEDIFFUSION"]),
                amended = rootAttributes["AMENDEMENT"]?.trim().equals("true", ignoreCase = true),
                risk =
                    Risk(
                        level1 = level(risk["RISQUE1"]),
                        change1 = level(risk["EVOLURISQUE1"]),
                        zone1 = risk["LOC1"]?.trim().orEmpty(),
                        level2 = level(risk["RISQUE2"]),
                        change2 = level(risk["EVOLURISQUE2"]),
                        zone2 = risk["LOC2"]?.trim().orEmpty(),
                        altitude = number(risk["ALTITUDE"]),
                        highest = level(risk["RISQUEMAXI"]),
                        comment = risk["COMMENTAIRE"]?.trim().orEmpty(),
                        highestTomorrow = level(risk["RISQUEMAXIJ2"]),
                        tomorrow = date(risk["DATE_RISQUE_J2"]),
                    ),
                aspects =
                    ASPECT_BITS.fold(0) { bits, (key, bit) ->
                        if (slopes[key]?.trim().equals("true", ignoreCase = true)) bits or bit else bits
                    },
                aspectsComment = slopes["COMMENTAIRE"]?.trim().orEmpty(),
                natural = texts["NATUREL"].orEmpty(),
                accidental = texts["ACCIDENTEL"].orEmpty(),
                summary = texts["RESUME"].orEmpty(),
                notice = texts["AVIS"].orEmpty(),
                stabilityTitle = texts["STABILITE/TITRE"].orEmpty(),
                stabilityText = texts["STABILITE/TEXTE"].orEmpty(),
                situations = situations.toList(),
                snow =
                    snow?.let { cover ->
                        SnowCover(
                            northLimit = limit(cover["LimiteNord"]),
                            southLimit = limit(cover["LimiteSud"]),
                            levels =
                                levels.mapNotNull { level ->
                                    val altitude = number(level["ALTI"]) ?: return@mapNotNull null
                                    SnowLevel(altitude, number(level["N"]), number(level["S"]))
                                },
                        )
                    },
            )
        }

        /** A danger level 1 to 5; empty = not given; anything else is not a bulletin we know. */
        private fun level(value: String?): Int? {
            val text = value?.trim().orEmpty()
            if (text.isEmpty()) return null
            val level = text.toIntOrNull() ?: throw BulletinFormatException("danger level « $text »")
            if (level !in 1..MAX_LEVEL) throw BulletinFormatException("danger level $level")
            return level
        }

        private fun number(value: String?): Int? {
            val text = value?.trim().orEmpty()
            if (text.isEmpty()) return null
            return text.toIntOrNull() ?: throw BulletinFormatException("number « $text »")
        }

        /** A snow limit in metres; a negative value means no continuous snow cover: `null`. */
        private fun limit(value: String?): Int? = number(value)?.takeIf { it >= 0 }

        private fun date(value: String?): LocalDateTime? {
            val text = value?.trim().orEmpty()
            if (text.isEmpty()) return null
            return try {
                LocalDateTime.parse(text)
            } catch (e: DateTimeParseException) {
                throw BulletinFormatException("date « $text »", e)
            }
        }

        private fun Attributes.toMap(): Map<String, String> =
            (0 until length).associate {
                (getLocalName(it).takeIf { n -> n.isNotEmpty() } ?: getQName(it)) to
                    getValue(it)
            }
    }

    private const val MAX_LEVEL = 5
    private val CARTOUCHE_TEXTS = setOf("NATUREL", "ACCIDENTEL", "RESUME", "AVIS")
    private val STABILITY_TEXTS = setOf("TITRE", "TEXTE")
}
