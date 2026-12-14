package fr.toolmap.core.geo

/**
 * The positions carried by the map links of a text, read offline (docs/specs/sans-reseau.md § 2.2, step 1): `geo:`
 * (RFC 5870), Google Maps, Apple Plans, OpenStreetMap (with its short links), OsmAnd, Organic Maps and MAPS.ME (ge0
 * codes), Waze and the ToolMap page. Shortened links (`maps.app.goo.gl`, `goo.gl/maps`, `maps.apple/p`) carry no
 * position: they are returned as [UnresolvedLink], to be opened in the browser on request. No network access.
 */
object MapLinks {
    data class Found(
        val positions: List<FoundPosition>,
        val unresolved: UnresolvedLink?,
    )

    /** The ToolMap page that reads a position from its fragment (§ 3.3). */
    const val PAGE = "https://jrrocks.github.io/ToolMap/p"

    /** Any link: blanked by [PositionExtractor] before it looks for written coordinates. */
    internal val LINK =
        Regex(
            """(?:https?://|geo:|toolmap://|www\.|""" +
                """(?:maps\.app\.goo\.gl|goo\.gl/maps|osm\.org/go|omaps\.app|ge0\.me)/)""" +
                """[^\s<>"«»]+""",
            RegexOption.IGNORE_CASE,
        )
    private val PAIR =
        Regex("""^\s*([-+]?\d{1,3}(?:\.\d+)?)\s*,\s*([-+]?\d{1,3}(?:\.\d+)?)(?:\s*,\s*([-+]?\d+(?:\.\d+)?))?""")
    private val PIN = Regex("""!3d([-+]?\d{1,3}(?:\.\d+)?)!4d([-+]?\d{1,3}(?:\.\d+)?)""")
    private val AT = Regex("""@([-+]?\d{1,3}(?:\.\d+)?),([-+]?\d{1,3}(?:\.\d+)?)""")
    private val MAP_HASH = Regex("""map=\d{1,2}(?:\.\d+)?/([-+]?\d{1,3}(?:\.\d+)?)/([-+]?\d{1,3}(?:\.\d+)?)""")
    private val ZOOM_HASH = Regex("""^#?\d{1,2}(?:\.\d+)?/([-+]?\d{1,3}(?:\.\d+)?)/([-+]?\d{1,3}(?:\.\d+)?)""")
    private val LABEL_IN_BRACKETS = Regex("""\(([^)]*)\)\s*$""")
    private val PLACE = Regex("""/maps/place/([^/@?#]+)""")

    fun find(text: String): Found {
        val positions = ArrayList<FoundPosition>()
        var unresolved: UnresolvedLink? = null
        for (m in LINK.findAll(text)) {
            val link = trimEnd(m.value)
            val start = m.range.first
            val end = start + link.length
            when (val r = read(link)) {
                is Reading.Position -> positions += r.toFound(start, end)
                is Reading.Unresolved -> if (unresolved == null) unresolved = UnresolvedLink(link, r.query)
                null -> Unit
            }
        }
        return Found(positions, unresolved)
    }

    /** Drops the punctuation that ends a sentence after a link, and a closing bracket that opens nowhere in it. */
    private fun trimEnd(link: String): String {
        var s = link
        while (s.isNotEmpty()) {
            val c = s.last()
            val strip = c in ".,;:!?'’" || (c == ')' && s.count { it == '(' } < s.count { it == ')' })
            if (!strip) break
            s = s.dropLast(1)
        }
        return s
    }

    private sealed interface Reading {
        data class Position(
            val lat: Double,
            val lon: Double,
            val form: PositionForm,
            val label: String? = null,
            val altitude: Double? = null,
            val accuracy: Double? = null,
            val time: Long? = null,
        ) : Reading {
            fun toFound(
                start: Int,
                end: Int,
            ) = FoundPosition(lat, lon, form, start, end, label?.takeIf { it.isNotBlank() }, altitude, accuracy, time)
        }

        data class Unresolved(
            val query: String?,
        ) : Reading
    }

    private fun read(link: String): Reading? {
        val lower = link.lowercase()
        val reading =
            when {
                lower.startsWith("geo:") -> geo(link)
                lower.startsWith("toolmap://p") -> toolmapApp(link)
                else -> web(link, lower)
            }
        return if (reading is Reading.Position &&
            !PositionExtractor.plausible(reading.lat, reading.lon)
        ) {
            null
        } else {
            reading
        }
    }

    /** `geo:lat,lon[,alt][;u=…][?z=…]`, `geo:0,0?q=lat,lon(label)`, `geo:0,0?q=address` (RFC 5870 and Android's `q`). */
    private fun geo(link: String): Reading? {
        val body = link.substring(4)
        val path = body.substringBefore('?')
        val q = query(body)["q"]
        if (q != null) {
            val label = LABEL_IN_BRACKETS.find(q)?.groupValues?.get(1)
            val coordinates = LABEL_IN_BRACKETS.replace(q, "")
            pair(coordinates)?.let { (lat, lon, alt) ->
                return Reading.Position(lat, lon, PositionForm.GEO_URI, label, alt)
            }
            val at = pair(path.substringBefore(';'))
            if (at == null || (at.first == 0.0 && at.second == 0.0)) {
                return q.takeIf { it.isNotBlank() }?.let { Reading.Unresolved(it.trim()) }
            }
        }
        val (lat, lon, alt) = pair(path.substringBefore(';')) ?: return null
        return Reading.Position(lat, lon, PositionForm.GEO_URI, null, alt)
    }

    /** `toolmap://p?d=lat,lon,alt,accuracy,time`: the « Ouvrir dans ToolMap » button of the page (§ 3.3). */
    private fun toolmapApp(link: String): Reading? = pageFields(query(link.substringAfter("://"))["d"] ?: return null)

    private fun web(
        link: String,
        lower: String,
    ): Reading? {
        val withoutScheme = lower.removePrefix("https://").removePrefix("http://")
        val host = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        val path = withoutScheme.substring(host.length)
        val original = link.substring(link.length - withoutScheme.length)
        val params = query(original)
        val fragment = original.substringAfter('#', "")
        return when {
            host == "jrrocks.github.io" && path.startsWith("/toolmap/p") -> {
                pageFields(decode(fragment))
            }

            host == "maps.app.goo.gl" || (host == "goo.gl" && path.startsWith("/maps")) -> {
                Reading.Unresolved(null)
            }

            host == "maps.apple" || (host == "maps.apple.com" && path.startsWith("/p/")) -> {
                Reading.Unresolved(null)
            }

            host.endsWith("maps.apple.com") -> {
                val p = sequenceOf("ll", "coordinate", "sll").firstNotNullOfOrNull { params[it]?.let(::pair) }
                p?.let {
                    Reading.Position(it.first, it.second, PositionForm.APPLE_MAPS, params["q"]?.takeUnless(::isPair))
                }
            }

            isGoogle(host, path) -> {
                google(original, params)
            }

            host == "osm.org" && path.startsWith("/go/") -> {
                osmShort(original.substring(original.indexOf("/go/") + 4))
            }

            host.endsWith("openstreetmap.org") || host == "osm.org" -> {
                val lat = params["mlat"]?.toDoubleOrNull()
                val lon = params["mlon"]?.toDoubleOrNull()
                if (lat != null && lon != null) {
                    Reading.Position(lat, lon, PositionForm.OPENSTREETMAP)
                } else {
                    MAP_HASH.find(fragment)?.let { pos(it, PositionForm.OPENSTREETMAP) }
                }
            }

            host.endsWith("osmand.net") -> {
                val lat = params["lat"]?.toDoubleOrNull()
                val lon = params["lon"]?.toDoubleOrNull()
                when {
                    lat != null && lon != null -> {
                        Reading.Position(lat, lon, PositionForm.OSMAND, params["name"])
                    }

                    params["pin"] != null -> {
                        pair(params["pin"]!!)?.let {
                            Reading.Position(it.first, it.second, PositionForm.OSMAND)
                        }
                    }

                    else -> {
                        ZOOM_HASH.find(fragment)?.let { pos(it, PositionForm.OSMAND) }
                    }
                }
            }

            host == "omaps.app" || host == "ge0.me" -> {
                ge0(original.substringAfter('/', ""))
            }

            host.endsWith("waze.com") -> {
                params["ll"]?.let(::pair)?.let { Reading.Position(it.first, it.second, PositionForm.WAZE) }
            }

            else -> {
                null
            }
        }
    }

    private fun isGoogle(
        host: String,
        path: String,
    ): Boolean =
        host.startsWith("maps.google.") ||
            ((host.startsWith("www.google.") || host.startsWith("google.")) && path.startsWith("/maps"))

    /** The pin (`!3d…!4d…`) first, then `q`, `ll`, `query`, `destination`, then the centre of the view (`@lat,lon`). */
    private fun google(
        link: String,
        params: Map<String, String>,
    ): Reading? {
        val place = PLACE.find(link)?.groupValues?.get(1)?.let { decode(it.replace('+', ' ')) }
        PIN.find(link)?.let { return pos(it, PositionForm.GOOGLE_MAPS, place) }
        for (key in listOf("q", "ll", "query", "destination", "daddr")) {
            val value = params[key] ?: continue
            val label = LABEL_IN_BRACKETS.find(value)?.groupValues?.get(1) ?: place
            pair(LABEL_IN_BRACKETS.replace(value, ""))?.let {
                return Reading.Position(it.first, it.second, PositionForm.GOOGLE_MAPS, label)
            }
        }
        return AT.find(link)?.let { pos(it, PositionForm.GOOGLE_MAPS, place) }
    }

    /** `lat,lon,altitude,accuracy,unix seconds`, empty fields allowed, trailing ones omitted (§ 3.2, form A). */
    private fun pageFields(fields: String): Reading? {
        val parts = fields.split(',')
        if (parts.size < 2) return null
        val lat = parts[0].trim().toDoubleOrNull() ?: return null
        val lon = parts[1].trim().toDoubleOrNull() ?: return null
        return Reading.Position(
            lat,
            lon,
            PositionForm.TOOLMAP,
            altitude = parts.getOrNull(2)?.trim()?.toDoubleOrNull(),
            accuracy = parts.getOrNull(3)?.trim()?.toDoubleOrNull(),
            time = parts.getOrNull(4)?.trim()?.toLongOrNull(),
        )
    }

    private fun pos(
        m: MatchResult,
        form: PositionForm,
        label: String? = null,
    ): Reading.Position? {
        val lat = m.groupValues[1].toDoubleOrNull() ?: return null
        val lon = m.groupValues[2].toDoubleOrNull() ?: return null
        return Reading.Position(lat, lon, form, label)
    }

    private fun isPair(text: String): Boolean = pair(text) != null

    /** `lat,lon` or `lat,lon,alt`, once decoded (`%2C` is a comma). */
    private fun pair(text: String): Triple<Double, Double, Double?>? {
        val m = PAIR.find(decode(text)) ?: return null
        val lat = m.groupValues[1].toDoubleOrNull() ?: return null
        val lon = m.groupValues[2].toDoubleOrNull() ?: return null
        return Triple(lat, lon, m.groupValues[3].takeIf { it.isNotEmpty() }?.toDoubleOrNull())
    }

    /** The query parameters, decoded; the fragment is left out. */
    private fun query(link: String): Map<String, String> {
        val q = link.substringAfter('?', "").substringBefore('#')
        if (q.isEmpty()) return emptyMap()
        return q
            .split('&')
            .mapNotNull { part ->
                val key = part.substringBefore('=').lowercase()
                if (key.isEmpty() || '=' !in part) null else key to decode(part.substringAfter('=').replace('+', ' '))
            }.toMap()
    }

    /** Percent-decoding that never fails: a malformed escape is kept as it is. UTF-8. */
    internal fun decode(text: String): String {
        if ('%' !in text) return text
        val bytes = java.io.ByteArrayOutputStream()
        var i = 0
        while (i < text.length) {
            val c = text[i]
            val hex = if (c == '%' && i + 2 < text.length) text.substring(i + 1, i + 3).toIntOrNull(16) else null
            if (hex != null) {
                bytes.write(hex)
                i += 3
            } else {
                bytes.write(c.toString().toByteArray(Charsets.UTF_8))
                i++
            }
        }
        return bytes.toString(Charsets.UTF_8.name())
    }

    private const val OSM_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_~"

    /** OpenStreetMap short link (`osm.org/go/<code>`), as the wiki and the site's code decode it. */
    private fun osmShort(code: String): Reading.Position? {
        var x = 0L
        var y = 0L
        var z = 0
        for (raw in code.substringBefore('?').substringBefore('#')) {
            val c = if (raw == '@') '~' else raw
            val t0 = OSM_ALPHABET.indexOf(c)
            if (t0 < 0) {
                if (c == '-' || c == '=') continue
                break
            }
            var t = t0
            repeat(3) {
                x = (x shl 1) or (if (t and 32 != 0) 1L else 0L)
                t = t shl 1
                y = (y shl 1) or (if (t and 32 != 0) 1L else 0L)
                t = t shl 1
            }
            z += 3
            if (z > 32) return null
        }
        if (z == 0) return null
        x = x shl (32 - z)
        y = y shl (32 - z)
        val lon = x * 360.0 / TWO_32 - 180.0
        val lat = y * 180.0 / TWO_32 - 90.0
        return Reading.Position(lat, lon, PositionForm.OPENSTREETMAP)
    }

    private const val TWO_32 = 4_294_967_296.0
    private const val GE0_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"
    private const val GE0_POINT_BYTES = 10
    private const val GE0_COORD_BITS = GE0_POINT_BYTES * 3

    /**
     * Organic Maps / MAPS.ME code (`omaps.app/<zoom><9 coordinate chars>/<name>`), as the published ge0 parser reads
     * it: each base64 character carries 3 bits of latitude and 3 of longitude, interleaved; the centre of the last
     * square is taken.
     */
    private fun ge0(rest: String): Reading.Position? {
        val code = rest.substringBefore('/').substringBefore('?').substringBefore('#')
        if (code.length < 2 || GE0_ALPHABET.indexOf(code[0]) < 0) return null
        val coordinates = code.substring(1).take(GE0_POINT_BYTES - 1)
        var lat = 0L
        var lon = 0L
        var shift = GE0_COORD_BITS - 3
        var count = 0
        for (c in coordinates) {
            val a = GE0_ALPHABET.indexOf(c)
            if (a < 0) break
            val lat1 = ((a shr 5) and 1) shl 2 or (((a shr 3) and 1) shl 1) or ((a shr 1) and 1)
            val lon1 = ((a shr 4) and 1) shl 2 or (((a shr 2) and 1) shl 1) or (a and 1)
            lat = lat or (lat1.toLong() shl shift)
            lon = lon or (lon1.toLong() shl shift)
            shift -= 3
            count++
        }
        if (count == 0) return null
        val middle = 1L shl (3 * (GE0_POINT_BYTES - count) - 1)
        lat += middle
        lon += middle
        val max = (1L shl GE0_COORD_BITS) - 1
        val latDeg = lat.toDouble() / max * 180.0 - 90.0
        val lonDeg = lon.toDouble() / (max + 1.0) * 360.0 - 180.0
        val name =
            rest
                .substringAfter('/', "")
                .substringBefore('?')
                .substringBefore('#')
                .let { decode(it.replace('_', ' ')) }
                .takeIf { it.isNotBlank() }
        return Reading.Position(latDeg.coerceIn(-90.0, 90.0), lonDeg, PositionForm.ORGANIC_MAPS, name)
    }
}
