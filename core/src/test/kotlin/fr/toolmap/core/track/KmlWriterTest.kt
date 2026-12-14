package fr.toolmap.core.track

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The KMZ of the waypoints with their photos (P41.14.5, `docs/specs/waypoint-photos.md` § 9.1). */
class KmlWriterTest {
    private val photos =
        listOf(
            KmzPhoto("files/Aiguille_du_Midi-1.jpg", 240.0),
            KmzPhoto("files/Aiguille_du_Midi-2.jpg", null),
            KmzPhoto("files/Aiguille_du_Midi-3.jpg", 344.5),
        )

    private val document =
        TrackDocument(
            name = "Chamonix",
            waypoints =
                listOf(
                    Waypoint(
                        45.878611,
                        6.887222,
                        3842.0,
                        1_765_000_000_000L,
                        "Aiguille du Midi",
                        desc = "Vue sur <le> Mont-Blanc ]]> & co",
                    ),
                    Waypoint(45.9, 6.9, name = "Refuge", folder = "Jour 1"),
                    Waypoint(45.91, 6.91, name = "Lac", desc = null, folder = "Jour 1"),
                ),
            tracks =
                listOf(
                    Track(
                        name = "Montée",
                        segments =
                            listOf(
                                listOf(TrackPoint(45.0, 6.0, 1000.5), TrackPoint(45.001, 6.001, 1010.0)),
                                listOf(TrackPoint(45.002, 6.002)),
                            ),
                        style = PathStyle(colorArgb = 0xFF2196F3.toInt(), widthDp = 4f),
                    ),
                ),
            routes = listOf(Route(name = "Retour", points = listOf(Waypoint(45.1, 6.1), Waypoint(45.2, 6.2)))),
            waypointPhotos = mapOf(0 to photos, 2 to listOf(KmzPhoto("files/Lac-1.webp", 10.0))),
        )

    @Test
    fun `a KMZ written by ToolMap reads back to the same waypoints, photos and bearings`() {
        val read = KmlReader.read(KmlWriter.toBytes(document))
        assertEquals("Chamonix", read.name)
        assertEquals(3, read.waypoints.size)
        val midi = read.waypoints.single { it.name == "Aiguille du Midi" }
        assertEquals(45.878611, midi.lat)
        assertEquals(6.887222, midi.lon)
        assertEquals(3842.0, midi.ele)
        assertEquals(1_765_000_000_000L, midi.timeMillis)
        assertEquals("Vue sur <le> Mont-Blanc ]]> & co", midi.desc)
        val byName = read.waypoints.withIndex().associate { it.value.name to read.waypointPhotos[it.index] }
        assertEquals(photos, byName["Aiguille du Midi"])
        assertEquals(listOf(KmzPhoto("files/Lac-1.webp", 10.0)), byName["Lac"])
        assertNull(byName["Refuge"])
        assertNull(read.waypoints.single { it.name == "Lac" }.desc)
        assertEquals("Jour 1", read.waypoints.single { it.name == "Refuge" }.folder)
    }

    @Test
    fun `tracks and routes become lines, with their colour and width`() {
        val read = KmlReader.read(KmlWriter.toBytes(document))
        val track = read.tracks.single { it.name == "Montée" }
        val points = { t: Track -> t.segments.map { s -> s.map { Triple(it.lat, it.lon, it.ele) } } }
        assertEquals(points(document.tracks[0]), points(track))
        assertEquals(PathStyle(colorArgb = 0xFF2196F3.toInt(), widthDp = 4f), track.style)
        val route = read.tracks.single { it.name == "Retour" }
        assertEquals(listOf(45.1 to 6.1, 45.2 to 6.2), route.segments.single().map { it.lat to it.lon })
    }

    @Test
    fun `the description shows each photo at 480 pixels and the bearings are noted in order`() {
        val kml = KmlWriter.toString(document)
        assertTrue("<img src=\"files/Aiguille_du_Midi-1.jpg\" width=\"480\"/>" in kml)
        assertTrue("<Data name=\"toolmap:photoBearing\"><value>240,,344.5</value></Data>" in kml)
        assertEquals("240", KmlPhotos.bearings(listOf(KmzPhoto("a.jpg", 240.04))))
    }

    @Test
    fun `images from the web and paths that climb out stay in the text`() {
        val description =
            "Texte\n<img src=\"https://example.org/a.jpg\"/>\n<img src=\"../secret.jpg\"/>" +
                "\n<IMG width=\"10\" src='files/ok.PNG'>" +
                "\n<img src=\"files/notes.txt\"/>"
        val (text, found) = KmlPhotos.split(description, "-90")
        assertEquals(listOf(KmzPhoto("files/ok.PNG", 270.0)), found)
        assertEquals(
            "Texte\n<img src=\"https://example.org/a.jpg\"/>\n<img src=\"../secret.jpg\"/>" +
                "\n<img src=\"files/notes.txt\"/>",
            text,
        )
        listOf("/abs.jpg", "a/../b.jpg", "c:\\x.jpg", "a//b.jpg", "", "x.gif", "a\\b.jpg").forEach {
            assertFalse(KmlPhotos.isArchiveImage(it), it)
        }
        assertTrue(KmlPhotos.isArchiveImage("files/Aiguille_du_Midi-1.jpeg"))
    }

    @Test
    fun `the images of a KMZ come within their limits, the others are told missing`() {
        val big = ByteArray(TrackImporter.MAX_IMAGE_BYTES + 1)
        val kmz =
            zip(
                "doc.kml" to KmlWriter.toBytes(document),
                "files/Aiguille_du_Midi-1.jpg" to "JPEG1".toByteArray(),
                "files/Aiguille_du_Midi-3.jpg" to big,
                "files/Lac-1.webp" to "WEBP".toByteArray(),
                "files/other.jpg" to "OTHER".toByteArray(),
            )
        val read = TrackImporter.read(kmz)
        assertEquals(SourceFormat.KMZ, read.format)
        val wanted = read.waypointPhotos.values.flatten().mapTo(HashSet()) { it.path } + "../evil.jpg"
        val got = LinkedHashMap<String, String>()
        val missing = TrackImporter.readKmzImages(kmz, wanted) { path, bytes -> got[path] = String(bytes) }
        assertEquals(mapOf("files/Aiguille_du_Midi-1.jpg" to "JPEG1", "files/Lac-1.webp" to "WEBP"), got)
        assertEquals(setOf("files/Aiguille_du_Midi-2.jpg", "files/Aiguille_du_Midi-3.jpg", "../evil.jpg"), missing)
    }

    @Test
    fun `a damaged KMZ fails as a file that cannot be read`() {
        val kmz = zip("doc.kml" to KmlWriter.toBytes(document)).copyOf(40)
        assertFailsWith<TrackFormatException> { TrackImporter.readKmzImages(kmz, setOf("files/a.jpg")) { _, _ -> } }
    }

    private fun zip(vararg entries: Pair<String, ByteArray>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { z ->
            for ((name, bytes) in entries) {
                z.putNextEntry(ZipEntry(name))
                z.write(bytes)
                z.closeEntry()
            }
        }
        return out.toByteArray()
    }
}
