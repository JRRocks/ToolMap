package fr.toolmap.core.track

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipException
import java.util.zip.ZipInputStream

/** Reads a track file whichever its format: the content decides, the file name is only a hint for the error. */
object TrackImporter {
    /** Largest file we read; a 50 000-point GPX is about 5 MB. */
    const val MAX_BYTES = 64 * 1024 * 1024

    private const val MAX_UNZIPPED = 128 * 1024 * 1024

    /**
     * Points one file may hold, all tracks, routes and waypoints together: twelve days recorded every second. The size
     * of the file does not bound them (a few kilobytes of KMZ unzip to millions of points), and each is an object:
     * without this, the import ran out of memory and the app stopped (P36 audit).
     */
    const val MAX_POINTS = 1_000_000

    /** The arrays of a GeoJSON file, so about its positions: its reader builds a tree of the whole text first. */
    const val MAX_GEOJSON_ARRAYS = 300_000
    private const val SNIFF_BYTES = 4096

    fun read(
        bytes: ByteArray,
        nameHint: String? = null,
    ): TrackDocument {
        if (bytes.size > MAX_BYTES) throw TrackFormatException("File too large: ${bytes.size} bytes")
        return when (detect(bytes)) {
            SourceFormat.GPX -> GpxReader.read(bytes)
            SourceFormat.KML -> KmlReader.read(bytes)
            SourceFormat.KMZ -> readKmz(bytes)
            SourceFormat.GEOJSON -> GeoJsonReader.read(String(bytes, Charsets.UTF_8).removePrefix(""))
            null -> throw TrackFormatException("Unknown file format${nameHint?.let { " ($it)" }.orEmpty()}")
        }
    }

    /** Looks at the first bytes: a ZIP, a JSON object, or the root element of an XML document. */
    fun detect(bytes: ByteArray): SourceFormat? {
        if (bytes.size >= 4 && bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte() &&
            bytes[2].toInt() == 3
        ) {
            return SourceFormat.KMZ
        }
        val head = String(bytes, 0, minOf(bytes.size, SNIFF_BYTES), Charsets.UTF_8).removePrefix("﻿").trimStart()
        if (head.startsWith("{")) return SourceFormat.GEOJSON
        val root = ROOT_ELEMENT.find(head)?.groupValues?.get(1)?.substringAfter(':') ?: return null
        return when (root) {
            "gpx" -> SourceFormat.GPX
            "kml" -> SourceFormat.KML
            else -> null
        }
    }

    /** First element that is not a declaration, comment or DOCTYPE. */
    private val ROOT_ELEMENT = Regex("""<([A-Za-z_][\w.:-]*)""")

    /**
     * The main KML of a KMZ, streamed to the parser and never held whole, at most [MAX_BYTES] like a KML file (P36
     * review: a small zip bomb made the import hold 128 MB of KML, then copy it, and the app ran out of memory).
     */
    private fun readKmz(bytes: ByteArray): TrackDocument =
        try {
            val index = kmlEntryIndex(bytes) ?: throw TrackFormatException("KMZ archive without a .kml file")
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                repeat(index + 1) { zip.next() ?: throw TrackFormatException("KMZ archive without a .kml file") }
                KmlReader.read(Bounded(zip, MAX_BYTES.toLong())).copy(format = SourceFormat.KMZ)
            }
        } catch (e: IOException) {
            // A download cut short, a damaged or password-protected archive: walking it fails outside the KML reader,
            // and the callers only know a file that cannot be read (P36 audit: such a file took the app down).
            throw TrackFormatException("Not a readable KMZ archive: ${e.message}", e)
        }

    /** The next entry; a name that is not text is a damaged archive (some Java versions say it another way). */
    private fun ZipInputStream.next(): ZipEntry? =
        try {
            nextEntry
        } catch (e: IllegalArgumentException) {
            throw ZipException("bad entry name: ${e.message}").apply { initCause(e) }
        }

    /**
     * The index of the main KML of a KMZ: `doc.kml` if present, else the first `.kml` entry. The entries before it are
     * read through (how a ZIP is walked) with one small buffer, counted against [MAX_UNZIPPED], and kept nowhere.
     */
    private fun kmlEntryIndex(bytes: ByteArray): Int? {
        var chosen: Int? = null
        var total = 0L
        val buffer = ByteArray(UNZIP_BUFFER)
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var index = 0
            while (true) {
                val entry = zip.next() ?: break
                val kml = !entry.isDirectory && entry.name.endsWith(".kml", ignoreCase = true)
                if (kml && entry.name.equals("doc.kml", ignoreCase = true)) return index
                if (kml && chosen == null) chosen = index
                while (true) {
                    val n = zip.read(buffer)
                    if (n < 0) break
                    total += n
                    if (total > MAX_UNZIPPED) throw TrackFormatException("KMZ archive too large once unzipped")
                }
                index++
            }
        }
        return chosen
    }

    /** Largest image a KMZ may bring to one waypoint photo (P41.14.5, § 9.1). */
    const val MAX_IMAGE_BYTES = 20 * 1024 * 1024

    /** All the images of one KMZ together. */
    const val MAX_IMAGES_BYTES = 200L * 1024 * 1024

    /**
     * The images of a KMZ that its waypoints show ([TrackDocument.waypointPhotos]), each read whole and given to [sink]
     * with its path in the archive, in the order of the archive. An image that is not one of [wanted], not a path
     * [KmlPhotos.isArchiveImage] accepts, larger than [MAX_IMAGE_BYTES], or past [MAX_IMAGES_BYTES] in all, is left
     * out. Returns the paths of [wanted] that did not come (missing or refused).
     */
    fun readKmzImages(
        bytes: ByteArray,
        wanted: Set<String>,
        sink: (path: String, image: ByteArray) -> Unit,
    ): Set<String> {
        val missing = wanted.filterTo(HashSet()) { KmlPhotos.isArchiveImage(it) }
        val got = HashSet<String>()
        if (missing.isEmpty()) return wanted
        var total = 0L
        val buffer = ByteArray(UNZIP_BUFFER)
        try {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                while (missing.isNotEmpty()) {
                    val entry = zip.next() ?: break
                    val path = entry.name.removePrefix("./")
                    if (entry.isDirectory || path !in missing) continue
                    val out = ByteArrayOutputStream()
                    var tooLarge = false
                    while (true) {
                        val n = zip.read(buffer)
                        if (n < 0) break
                        if (out.size() + n > MAX_IMAGE_BYTES || total + out.size() + n > MAX_IMAGES_BYTES) {
                            tooLarge = true
                            break
                        }
                        out.write(buffer, 0, n)
                    }
                    if (tooLarge) continue
                    total += out.size()
                    missing -= path
                    got += path
                    sink(path, out.toByteArray())
                }
            }
        } catch (e: IOException) {
            throw TrackFormatException("Not a readable KMZ archive: ${e.message}", e)
        }
        return wanted - got
    }

    /** The first [limit] bytes of [input]; reading past them fails, as for a KML file too large to import. */
    private class Bounded(
        input: InputStream,
        private val limit: Long,
    ) : FilterInputStream(input) {
        private var count = 0L

        override fun read(): Int = super.read().also { if (it >= 0) add(1) }

        override fun read(
            b: ByteArray,
            off: Int,
            len: Int,
        ): Int = super.read(b, off, len).also { if (it > 0) add(it.toLong()) }

        private fun add(n: Long) {
            count += n
            if (count > limit) throw IOException("KML too large once unzipped (more than $limit bytes)")
        }
    }

    private const val UNZIP_BUFFER = 16 * 1024
}
