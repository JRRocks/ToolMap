package fr.toolmap.core.quiet

import fr.toolmap.core.problem.Problems
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull

/** A zone read, with its feature as the service sent it (kept as is in the store, read again from there). */
class ParsedZone(
    val zone: QuietZone,
    val json: String,
)

/** One page of the zones of a rectangle, as the service sends them. */
data class QuietPage(
    val zones: List<ParsedZone>,
    /** The address of the next page, or `null` on the last one. */
    val next: String?,
    /** Features left out: no geometry, no period, a broken shape (each one reported as expected). */
    val skipped: Int = 0,
)

/** A practice of the service: id and name (« Terrestre », « Vertical »…). */
data class QuietPractice(
    val id: Int,
    val name: String,
)

/** The answer of the service is not what ToolMap knows how to read (format changed, error page…). */
class QuietFormatException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

/**
 * Reads the answers of Biodiv'Sports (API v2 of Geotrek-admin, module « sensitivity », P41.13.1, spec § 5.1):
 * `sensitivearea/?format=geojson` (a FeatureCollection with `next`), and `sensitivearea_practice/`. A feature that
 * cannot be read is left out and reported as expected; an answer that is not a collection throws
 * [QuietFormatException], which the caller reports.
 */
object BiodivSportsParser {
    private val json = Json { ignoreUnknownKeys = true }

    /** @throws QuietFormatException when [text] is not a FeatureCollection. */
    fun parseZones(text: String): QuietPage {
        val root = parseRoot(text) as? JsonObject ?: throw QuietFormatException("not an object")
        if ((root["type"] as? JsonPrimitive)?.content != "FeatureCollection") {
            throw QuietFormatException("not a FeatureCollection")
        }
        val features = root["features"] as? JsonArray ?: throw QuietFormatException("no features")
        var skipped = 0
        val zones =
            features.mapNotNull { element ->
                try {
                    val feature = element as? JsonObject ?: throw QuietFormatException("feature is not an object")
                    ParsedZone(zone(feature), feature.toString())
                } catch (e: QuietFormatException) {
                    skipped++
                    Problems.expected("donnees.quietude.zone", e)
                    null
                }
            }
        val next = (root["next"] as? JsonPrimitive)?.takeIf { it !is JsonNull && it.isString }?.content
        return QuietPage(zones, next?.takeIf { it.isNotBlank() }, skipped)
    }

    /** One feature kept in the store (`ParsedZone.json`). @throws QuietFormatException when it cannot be read. */
    fun parseZone(json: String): QuietZone =
        zone(parseRoot(json) as? JsonObject ?: throw QuietFormatException("feature is not an object"))

    /** The practices, from a page of `sensitivearea_practice/` (`results`) or a plain list. */
    fun parsePractices(text: String): List<QuietPractice> {
        val root = parseRoot(text)
        val list =
            when (root) {
                is JsonArray -> root
                is JsonObject -> root["results"] as? JsonArray ?: throw QuietFormatException("no results")
                else -> throw QuietFormatException("not a list")
            }
        return list.mapNotNull { element ->
            val o = element as? JsonObject ?: return@mapNotNull null
            val id = (o["id"] as? JsonPrimitive)?.intOrNull ?: return@mapNotNull null
            val name = text(o["name"]) ?: return@mapNotNull null
            QuietPractice(id, name)
        }
    }

    private fun parseRoot(text: String): JsonElement =
        try {
            json.parseToJsonElement(text)
        } catch (e: SerializationException) {
            throw QuietFormatException("not JSON", e)
        } catch (e: IllegalArgumentException) {
            throw QuietFormatException("not JSON", e)
        }

    private fun zone(feature: JsonObject): QuietZone {
        val props = feature["properties"] as? JsonObject ?: feature
        val id =
            (feature["id"] as? JsonPrimitive)?.longOrNull
                ?: (props["id"] as? JsonPrimitive)?.longOrNull
                ?: throw QuietFormatException("no id")
        val shape = shape(feature["geometry"] ?: props["geometry"])
        val period = (props["period"] as? JsonArray)?.map { (it as? JsonPrimitive)?.booleanOrNull ?: false }
        val months = period?.let(QuietPeriod::maskOf) ?: throw QuietFormatException("no period of 12 months")
        val practices = (props["practices"] as? JsonArray)?.mapNotNull { practiceId(it) }.orEmpty()
        return QuietZone(
            id = id,
            name = text(props["name"]) ?: "",
            description = Html.toText(text(props["description"]).orEmpty()),
            months = months,
            practices = practices,
            speciesId = (props["species_id"] as? JsonPrimitive)?.longOrNull,
            structure = structureName(props["structure"]),
            infoUrl = text(props["info_url"])?.takeIf { it.startsWith("https://") || it.startsWith("http://") },
            updated = text(props["update_datetime"])?.takeIf { it.length >= DATE_LENGTH }?.substring(0, DATE_LENGTH),
            rules =
                (props["rules"] as? JsonArray)
                    ?.mapNotNull { (it as? JsonObject)?.let { r -> text(r["name"]) } }
                    .orEmpty(),
            shape = shape,
        )
    }

    /** A practice is an id, or an object with an id. */
    private fun practiceId(element: JsonElement): Int? =
        when (element) {
            is JsonPrimitive -> element.intOrNull
            is JsonObject -> (element["id"] as? JsonPrimitive)?.intOrNull
            else -> null
        }

    /** The structure is a name, an object with a name, or only an id (then nothing to say). */
    private fun structureName(element: JsonElement?): String? =
        when (element) {
            is JsonPrimitive -> element.takeIf { it.isString }?.content?.takeIf { it.isNotBlank() }
            is JsonObject -> text(element["name"])
            else -> null
        }

    /** A text field, or a translated one (`{"fr": "…"}`), `null` when empty. */
    private fun text(element: JsonElement?): String? =
        when (element) {
            is JsonPrimitive -> {
                element.takeIf { it.isString }?.content
            }

            is JsonObject -> {
                (element["fr"] as? JsonPrimitive)?.content
                    ?: element.values.firstNotNullOfOrNull {
                        (it as? JsonPrimitive)?.takeIf { p ->
                            p.isString
                        }?.content
                    }
            }

            else -> {
                null
            }
        }?.trim()?.takeIf { it.isNotEmpty() }

    private fun shape(geometry: JsonElement?): ZoneShape {
        val g = geometry as? JsonObject ?: throw QuietFormatException("no geometry")
        val coords = g["coordinates"] as? JsonArray ?: throw QuietFormatException("no coordinates")
        val polygons =
            when ((g["type"] as? JsonPrimitive)?.content) {
                "Polygon" -> {
                    listOf(polygon(coords))
                }

                "MultiPolygon" -> {
                    coords.map { polygon(it as? JsonArray ?: throw QuietFormatException("bad multipolygon")) }
                }

                else -> {
                    throw QuietFormatException("geometry is not a polygon")
                }
            }
        return ZoneShape(polygons)
    }

    private fun polygon(rings: JsonArray): Polygon {
        val list =
            rings.map { ring ->
                val points = ring as? JsonArray ?: throw QuietFormatException("bad ring")
                val out = DoubleArray(points.size * 2)
                points.forEachIndexed { i, point ->
                    val p = point as? JsonArray ?: throw QuietFormatException("bad point")
                    val lon = (p.getOrNull(0) as? JsonPrimitive)?.doubleOrNull
                    val lat = (p.getOrNull(1) as? JsonPrimitive)?.doubleOrNull
                    if (lon == null || lat == null || lon !in -180.0..180.0 || lat !in -90.0..90.0) {
                        throw QuietFormatException("bad point")
                    }
                    out[2 * i] = lon
                    out[2 * i + 1] = lat
                }
                Ring(out)
            }
        if (list.isEmpty() || list[0].size < MIN_RING) throw QuietFormatException("ring too short")
        return Polygon(list.filter { it.size >= MIN_RING })
    }

    private const val DATE_LENGTH = 10
    private const val MIN_RING = 3
}

/** HTML of the service as plain text: tags dropped, paragraphs and line breaks kept, common entities read. */
object Html {
    fun toText(html: String): String {
        if (html.isBlank()) return ""
        var s = html.replace(BREAK, "\n").replace(BLOCK_END, "\n").replace(TAG, "")
        for ((entity, char) in ENTITIES) s = s.replace(entity, char)
        s = s.replace(NUMERIC) { m -> m.groupValues[1].toIntOrNull()?.let { String(Character.toChars(it)) } ?: "" }
        return s.lines().map { it.replace(SPACES, " ").trim() }.filter { it.isNotEmpty() }.joinToString("\n")
    }

    private val BREAK = Regex("(?i)<br\\s*/?>")
    private val BLOCK_END = Regex("(?i)</(p|div|li|h[1-6])>")
    private val TAG = Regex("<[^>]*>")
    private val NUMERIC = Regex("&#(\\d{1,6});")
    private val SPACES = Regex("[ \\t\\u00A0]+")
    private val ENTITIES =
        listOf(
            "&nbsp;" to " ",
            "&lt;" to "<",
            "&gt;" to ">",
            "&quot;" to "\"",
            "&#39;" to "'",
            "&apos;" to "'",
            "&rsquo;" to "’",
            "&eacute;" to "é",
            "&egrave;" to "è",
            "&agrave;" to "à",
            "&ccedil;" to "ç",
            "&ecirc;" to "ê",
            "&amp;" to "&",
        )
}
