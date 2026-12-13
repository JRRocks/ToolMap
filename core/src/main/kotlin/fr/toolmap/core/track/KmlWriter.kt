package fr.toolmap.core.track

import fr.toolmap.core.xml.XmlText
import java.io.StringWriter
import java.io.Writer
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Writes the `doc.kml` of a KMZ (P41.14.5, `docs/specs/waypoint-photos.md` § 9.1): a `Placemark` per waypoint, whose
 * `description` shows its photos from inside the archive (`<img src="files/…" width="480"/>`) and whose `ExtendedData`
 * gives their bearings (`toolmap:photoBearing`); tracks and routes as `LineString`. [KmlReader] reads it back to the
 * same waypoints, photos and bearings.
 */
object KmlWriter {
    const val NS_KML = "http://www.opengis.net/kml/2.2"

    fun toBytes(
        document: TrackDocument,
        photos: Map<Int, List<KmzPhoto>> = document.waypointPhotos,
    ): ByteArray = toString(document, photos).toByteArray(Charsets.UTF_8)

    fun toString(
        document: TrackDocument,
        photos: Map<Int, List<KmzPhoto>> = document.waypointPhotos,
    ): String = StringWriter().also { write(document, it, photos) }.toString()

    fun write(
        document: TrackDocument,
        out: Writer,
        photos: Map<Int, List<KmzPhoto>> = document.waypointPhotos,
    ) {
        out.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
        out.append("<kml xmlns=\"").append(NS_KML).append("\">\n<Document>\n")
        document.name?.let { out.append("  ").append(leaf("name", it)).append('\n') }
        document.description?.let { out.append("  ").append(leaf("description", it)).append('\n') }
        // Items grouped by their folder, in the order the folders first appear; those without one stay at the top.
        val groups = LinkedHashMap<String?, MutableList<String>>()
        groups[null] = ArrayList()
        document.waypoints.forEachIndexed { i, w ->
            groups.getOrPut(w.folder) { ArrayList() } += waypoint(w, photos[i].orEmpty())
        }
        for (t in document.tracks) groups.getOrPut(t.folder) { ArrayList() } += track(t)
        for (r in document.routes) groups.getOrPut(r.folder) { ArrayList() } += route(r)
        for ((folder, items) in groups) {
            if (folder == null) {
                items.forEach { out.append(it) }
                continue
            }
            out.append("  <Folder>\n    ").append(leaf("name", folder)).append('\n')
            items.forEach { out.append(it) }
            out.append("  </Folder>\n")
        }
        out.append("</Document>\n</kml>\n")
    }

    private fun waypoint(
        w: Waypoint,
        photos: List<KmzPhoto>,
    ): String =
        buildString {
            append("  <Placemark>\n")
            w.name?.let { append("    ").append(leaf("name", it)).append('\n') }
            val description = KmlPhotos.join(w.desc, photos)
            description?.let { append("    <description>").append(cdata(it)).append("</description>\n") }
            w.timeMillis?.let {
                append("    <TimeStamp>").append(leaf("when", TrackTime.format(it))).append("</TimeStamp>\n")
            }
            if (photos.isNotEmpty()) {
                append("    <ExtendedData><Data name=\"").append(KmlPhotos.BEARING_DATA).append("\"><value>")
                append(XmlText.text(KmlPhotos.bearings(photos)))
                append("</value></Data></ExtendedData>\n")
            }
            append("    <Point><coordinates>").append(tuple(w.lat, w.lon, w.ele)).append("</coordinates></Point>\n")
            append("  </Placemark>\n")
        }

    private fun track(t: Track): String =
        line(
            t.name,
            t.desc,
            t.style,
            t.segments.filter { it.isNotEmpty() }.map { s ->
                s.map { Triple(it.lat, it.lon, it.ele) }
            },
        )

    private fun route(r: Route): String =
        line(
            r.name,
            r.desc,
            r.style,
            listOf(
                r.points.map {
                    Triple(it.lat, it.lon, it.ele)
                },
            ).filter { it.isNotEmpty() },
        )

    private fun line(
        name: String?,
        desc: String?,
        style: PathStyle?,
        lines: List<List<Triple<Double, Double, Double?>>>,
    ): String =
        buildString {
            append("  <Placemark>\n")
            name?.let { append("    ").append(leaf("name", it)).append('\n') }
            desc?.let { append("    ").append(leaf("description", it)).append('\n') }
            style?.let {
                append("    <Style><LineStyle><color>").append(kmlColor(it.colorArgb)).append("</color><width>")
                append(number(it.widthDp.toDouble())).append("</width></LineStyle></Style>\n")
            }
            val multi = lines.size > 1
            if (multi) append("    <MultiGeometry>\n")
            for (points in lines) {
                append(if (multi) "      " else "    ").append("<LineString><coordinates>")
                points.joinTo(this, " ") { (lat, lon, ele) -> tuple(lat, lon, ele) }
                append("</coordinates></LineString>\n")
            }
            if (multi) append("    </MultiGeometry>\n")
            append("  </Placemark>\n")
        }

    /** KML writes `lon,lat[,alt]`, each number as it was (exact round trip). */
    private fun tuple(
        lat: Double,
        lon: Double,
        ele: Double?,
    ): String =
        buildString {
            append(number(lon)).append(',').append(number(lat))
            ele?.let { append(',').append(number(it)) }
        }

    private fun number(value: Double): String = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()

    /** `aabbggrr`, the order of KML. */
    private fun kmlColor(argb: Int): String {
        fun hex(shift: Int) = "%02x".format((argb ushr shift) and 0xFF)
        return hex(24) + hex(0) + hex(8) + hex(16)
    }

    private fun leaf(
        tag: String,
        value: String,
    ) = "<$tag>${XmlText.text(value)}</$tag>"

    /** A CDATA section; a `]]>` in the text is split across two sections. */
    private fun cdata(text: String) = "<![CDATA[" + text.replace("]]>", "]]]]><![CDATA[>") + "]]>"
}

/** The photos in the description of a KML placemark: how [KmlWriter] writes them and how [KmlReader] takes them out. */
object KmlPhotos {
    const val BEARING_DATA = "toolmap:photoBearing"

    /** The width the images are shown at in the balloon of an application of maps. */
    const val IMAGE_WIDTH = 480

    /** Images a KMZ may bring: JPEG, PNG or WebP. */
    private val EXTENSIONS = listOf(".jpg", ".jpeg", ".png", ".webp")
    private const val MAX_PATH = 200

    private val IMG = Regex("""\s*<img\s[^>]*?\bsrc\s*=\s*["']([^"']*)["'][^>]*>""", RegexOption.IGNORE_CASE)

    /** The description written: the text, then one image per line. */
    fun join(
        text: String?,
        photos: List<KmzPhoto>,
    ): String? {
        if (photos.isEmpty()) return text
        val images = photos.joinToString("\n") { "<img src=\"${XmlText.attribute(it.path)}\" width=\"$IMAGE_WIDTH\"/>" }
        return if (text.isNullOrEmpty()) images else text + "\n" + images
    }

    /** The bearings, one per photo in order, empty when unknown: `240,,344`. */
    fun bearings(photos: List<KmzPhoto>): String =
        photos.joinToString(",") { p ->
            p.bearingDeg?.let {
                BigDecimal.valueOf(it).setScale(1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
            }
                .orEmpty()
        }

    /**
     * The text of a description without the images that come from inside the archive ([isArchiveImage]), and those
     * images with their bearings ([bearings] as [KmlPhotos.bearings] wrote them). Images from the web stay in the text.
     */
    fun split(
        description: String,
        bearings: String?,
    ): Pair<String?, List<KmzPhoto>> {
        val angles = bearings?.split(',')?.map { it.trim().toDoubleOrNull()?.takeIf { a -> a.isFinite() } }.orEmpty()
        val photos = ArrayList<KmzPhoto>()
        val text =
            IMG.replace(description) { match ->
                val path = match.groupValues[1].trim()
                if (isArchiveImage(path)) {
                    photos += KmzPhoto(path, angles.getOrNull(photos.size)?.let { ((it % 360.0) + 360.0) % 360.0 })
                    ""
                } else {
                    match.value
                }
            }.trim()
        return text.ifEmpty { null } to photos
    }

    /** A relative path inside the archive to a JPEG, PNG or WebP image: no scheme, no `..`, no absolute path. */
    fun isArchiveImage(path: String): Boolean {
        if (path.isEmpty() || path.length > MAX_PATH) return false
        if (path.startsWith("/") || '\\' in path || ':' in path || path.any { it.code < 0x20 }) return false
        if (path.split('/').any { it.isEmpty() || it == "." || it == ".." }) return false
        return EXTENSIONS.any { path.endsWith(it, ignoreCase = true) }
    }
}
