package fr.toolmap.data.photos

import android.media.ExifInterface
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.track.KmlWriter
import fr.toolmap.core.track.KmzPhoto
import fr.toolmap.core.track.PhotoSource
import fr.toolmap.core.track.TrackDocument
import fr.toolmap.core.track.TrackImporter
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.data.tracks.ImportSummary
import fr.toolmap.data.tracks.TrackRepository
import fr.toolmap.data.tracks.TrackSelection
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * The KMZ of the library with the photos of its waypoints (P41.14.5, `docs/specs/waypoint-photos.md` § 9.1): `doc.kml`
 * then `files/<waypoint>-<n>.jpg`, copies of the originals in which the position and the bearing are written (never
 * in the original, Q19 A); and, the other way, the images of an imported KMZ joined to its waypoints (`IMPORT`).
 */
class KmzFiles(
    private val repository: TrackRepository,
    private val store: PhotoStore,
    /** Where the copies wait while the archive is written (the cache). */
    private val workDir: File,
    /** Writes the position and the bearing into the copy of a JPEG. */
    private val tagger: PhotoTagger = PhotoTagger.None,
    /** Width and height of an image that came in, `null` when it is not one. */
    private val imageSize: (ByteArray) -> Pair<Int, Int>? = { null },
) {
    /** The photos of the waypoints of [selection], by their index in its document. */
    suspend fun photosOf(selection: TrackSelection): Pair<TrackDocument, Map<Int, List<WaypointPhoto>>> {
        val (document, ids) = repository.documentWithIds(selection)
        val photos = HashMap<Int, List<WaypointPhoto>>()
        ids.forEachIndexed { i, id ->
            val list = id?.let { repository.photos(it) }.orEmpty().filter { it.readable }
            if (list.isNotEmpty()) photos[i] = list
        }
        return document to photos
    }

    /** What the photos of the KMZ of [selection] weigh, to show on the sheet: their originals. */
    suspend fun photoBytes(selection: TrackSelection): Long =
        photosOf(selection).second.values.flatten().sumOf { it.bytes }

    /** Writes the KMZ of [selection] to [out]; returns the number of photos it holds. */
    suspend fun export(
        out: OutputStream,
        selection: TrackSelection,
    ): Int {
        val (document, photos) = photosOf(selection)
        return write(out, document, photos)
    }

    /** Writes [document] and the [photos] of its waypoints (by index) as a KMZ; returns the number of photos written. */
    fun write(
        out: OutputStream,
        document: TrackDocument,
        photos: Map<Int, List<WaypointPhoto>>,
    ): Int {
        if (!workDir.isDirectory && !workDir.mkdirs()) throw IOException("KMZ work folder not created")
        val staged = ArrayList<Pair<String, File>>()
        try {
            val names = HashSet<String>()
            val refs = HashMap<Int, List<KmzPhoto>>()
            for ((index, list) in photos.toSortedMap()) {
                val waypoint = document.waypoints.getOrNull(index) ?: continue
                val base = fileBase(waypoint.name)
                val written = ArrayList<KmzPhoto>()
                for (photo in list) {
                    val input = store.open(photo) ?: continue
                    val temp = File.createTempFile("kmz", ".img", workDir)
                    staged += "" to temp
                    input.use { source -> temp.outputStream().use { source.copyTo(it) } }
                    // A KMZ holds JPEG, PNG or WebP (an HEIC original is left out).
                    val extension = extensionOf(temp) ?: continue
                    var n = written.size + 1
                    var path: String
                    do {
                        path = "$FOLDER/$base-$n.$extension"
                        n++
                    } while (!names.add(path.lowercase()))
                    if (extension == "jpg") {
                        tagger.tag(
                            temp,
                            photo.originLat ?: waypoint.lat,
                            photo.originLon ?: waypoint.lon,
                            photo.bearingDeg,
                        )
                    }
                    staged[staged.size - 1] = path to temp
                    written += KmzPhoto(path, photo.bearingDeg)
                }
                if (written.isNotEmpty()) refs[index] = written
            }
            ZipOutputStream(out).let { zip ->
                zip.putNextEntry(ZipEntry(KML))
                zip.write(KmlWriter.toBytes(document, refs))
                zip.closeEntry()
                for ((path, file) in staged) {
                    if (path.isEmpty()) continue
                    // Already compressed: stored as they are.
                    zip.putNextEntry(storedEntry(path, file))
                    file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
                zip.finish()
            }
            return refs.values.sumOf { it.size }
        } finally {
            staged.forEach { (_, file) -> file.delete() }
        }
    }

    /**
     * « Photos et position » (§ 9): copies of the readable photos of a waypoint in [dir], named after it
     * (`Aiguille_du_Midi-1.jpg`), the position and the bearing written into those of JPEG. An HEIC original goes as it
     * is. Returns the files, in the order of the strip.
     */
    suspend fun photoCopies(
        dir: File,
        waypointId: Long,
    ): List<File> {
        val waypoint = repository.loadWaypoint(waypointId) ?: return emptyList()
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("share folder not created")
        val base = fileBase(waypoint.name)
        val files = ArrayList<File>()
        for (photo in repository.photos(waypointId).filter { it.readable }) {
            val input = store.open(photo) ?: continue
            val temp = File(dir, "$base-${files.size + 1}.tmp")
            input.use { source -> temp.outputStream().use { source.copyTo(it) } }
            val extension =
                extensionOf(temp)
                    ?: photo.galleryName?.substringAfterLast('.', "")?.lowercase()?.takeIf { it.isNotEmpty() }
                    ?: "jpg"
            val file = File(dir, "$base-${files.size + 1}.$extension")
            if (!temp.renameTo(file)) {
                temp.delete()
                throw IOException("share copy not renamed")
            }
            if (extension == "jpg") {
                tagger.tag(file, photo.originLat ?: waypoint.lat, photo.originLon ?: waypoint.lon, photo.bearingDeg)
            }
            files += file
        }
        return files
    }

    /**
     * Joins the images of the KMZ [bytes] to the waypoints [summary] imported from its [document]: kept whole in the
     * private folder, with their bearings. Returns the number of photos joined; an image missing, refused or not an
     * image is left out (and noted).
     */
    suspend fun importPhotos(
        bytes: ByteArray,
        document: TrackDocument,
        summary: ImportSummary,
    ): Int {
        val wanted = document.waypointPhotos.filterKeys { it in summary.waypointIds }
        if (wanted.isEmpty()) return 0
        val images = HashMap<String, ByteArray>()
        val missing =
            TrackImporter.readKmzImages(bytes, wanted.values.flatten().mapTo(HashSet()) { it.path }) { path, image ->
                images[path] = image
            }
        if (missing.isNotEmpty()) {
            Problems.expected(
                "tracks.import.kmz_photos",
                IOException("images missing"),
                "count" to missing.size,
            )
        }
        var joined = 0
        for ((index, refs) in wanted.toSortedMap()) {
            val waypointId = summary.waypointIds[index] ?: continue
            for (ref in refs) {
                val image = images[ref.path] ?: continue
                val size = imageSize(image) ?: continue
                val extension = extensionOf(image) ?: continue
                val (name, length) = store.keep(extension, ByteArrayInputStream(image))
                val photo =
                    WaypointPhoto(
                        waypointId = waypointId,
                        order = 0,
                        file = name,
                        widthPx = size.first,
                        heightPx = size.second,
                        bytes = length,
                        bearingDeg = ref.bearingDeg,
                        source = PhotoSource.IMPORT,
                    )
                if (repository.addPhoto(photo) != null) joined++
            }
        }
        return joined
    }

    private fun storedEntry(
        path: String,
        file: File,
    ): ZipEntry {
        val crc = CRC32()
        file.inputStream().use { input ->
            val buffer = ByteArray(BUFFER)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                crc.update(buffer, 0, n)
            }
        }
        return ZipEntry(path).apply {
            method = ZipEntry.STORED
            size = file.length()
            compressedSize = file.length()
            this.crc = crc.value
        }
    }

    private fun extensionOf(file: File): String? {
        val head = ByteArray(HEADER)
        var n = 0
        file.inputStream().use { input ->
            while (n < HEADER) {
                val read = input.read(head, n, HEADER - n)
                if (read < 0) break
                n += read
            }
        }
        return extensionOf(head.copyOf(n))
    }

    companion object {
        const val KML = "doc.kml"
        const val FOLDER = "files"
        const val MIME = "application/vnd.google-earth.kmz"
        private const val BUFFER = 64 * 1024
        private const val HEADER = 12
        private const val MAX_BASE = 60
        private val UNSAFE = Regex("[^\\p{L}\\p{N}._-]+")

        /** The start of the file names of a waypoint's photos: `Aiguille_du_Midi`. */
        fun fileBase(name: String?): String =
            (name ?: "").replace(UNSAFE, "_").trim('_', '.').take(MAX_BASE).ifEmpty { "photo" }

        /** `jpg`, `png` or `webp` from the first bytes of an image; `null` for anything else. */
        fun extensionOf(head: ByteArray): String? =
            when {
                head.size >= 3 && head[0] == 0xFF.toByte() && head[1] == 0xD8.toByte() &&
                    head[2] == 0xFF.toByte() -> "jpg"

                head.size >= 8 && head[0] == 0x89.toByte() && String(head, 1, 3, Charsets.US_ASCII) == "PNG" -> "png"

                head.size >= 12 && String(head, 0, 4, Charsets.US_ASCII) == "RIFF" &&
                    String(head, 8, 4, Charsets.US_ASCII) == "WEBP" -> "webp"

                else -> null
            }
    }
}

/** Writes where and towards where a photo was taken into a copy of a JPEG (never into the original, § 4.4). */
fun interface PhotoTagger {
    fun tag(
        file: File,
        lat: Double,
        lon: Double,
        bearingDeg: Double?,
    )

    companion object {
        val None = PhotoTagger { _, _, _, _ -> }
    }
}

/** [PhotoTagger] with the EXIF of Android: `GPSLatitude`, `GPSLongitude`, `GPSImgDirection` (true north). */
object ExifPhotoTagger : PhotoTagger {
    override fun tag(
        file: File,
        lat: Double,
        lon: Double,
        bearingDeg: Double?,
    ) {
        catchExpected("photos.share.exif", IOException::class, IllegalArgumentException::class) {
            val exif = ExifInterface(file.path)
            exif.setAttribute(ExifInterface.TAG_GPS_LATITUDE, dms(lat))
            exif.setAttribute(ExifInterface.TAG_GPS_LATITUDE_REF, if (lat < 0) "S" else "N")
            exif.setAttribute(ExifInterface.TAG_GPS_LONGITUDE, dms(lon))
            exif.setAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF, if (lon < 0) "W" else "E")
            bearingDeg?.let {
                exif.setAttribute(ExifInterface.TAG_GPS_IMG_DIRECTION, "${Math.round(it * 100)}/100")
                exif.setAttribute(ExifInterface.TAG_GPS_IMG_DIRECTION_REF, "T")
            }
            exif.saveAttributes()
        }
    }

    /** Degrees, minutes and seconds as three rationals, the form of EXIF (`45/1,52/1,43000/1000`). */
    fun dms(value: Double): String {
        val totalMillis = Math.round(Math.abs(value) * 3_600_000)
        val degrees = totalMillis / 3_600_000
        val minutes = totalMillis % 3_600_000 / 60_000
        val millis = totalMillis % 60_000
        return "$degrees/1,$minutes/1,$millis/1000"
    }
}
