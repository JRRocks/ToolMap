package fr.toolmap.core.geo

import fr.toolmap.core.track.Geodesy
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail

/** The corpus of `fixtures/positions/` (docs/specs/sans-reseau.md § 2.4), and the limits of the extractor. */
class PositionExtractorTest {
    private val dir = File(requireNotNull(System.getProperty("fixtures.dir")), "positions")

    private class Expected(
        val lat: Double,
        val lon: Double,
        val grid: Boolean,
        val label: String?,
        val noLabel: Boolean,
    ) {
        var altitude: Double? = null
        var accuracy: Double? = null
        var time: Long? = null
    }

    private class Case(
        val text: String,
        val expected: List<Expected>,
        val unresolved: String?,
    )

    private fun cases(name: String): List<Case> {
        val cases = ArrayList<Case>()
        val text = ArrayList<String>()
        val expected = ArrayList<Expected>()
        var unresolved: String? = null

        fun close() {
            if (text.isNotEmpty()) cases += Case(text.joinToString("\n"), expected.toList(), unresolved)
            text.clear()
            expected.clear()
            unresolved = null
        }
        for (line in File(dir, name).readLines()) {
            when {
                line.isBlank() -> {
                    close()
                }

                line.startsWith("#") -> {
                    Unit
                }

                line.startsWith("> ") || line == ">" -> {
                    text += line.removePrefix(">").removePrefix(" ")
                }

                line.startsWith("=") || line.startsWith("~") -> {
                    val noLabel = line.startsWith("=-")
                    val parts = line.removePrefix("=-").drop(if (noLabel) 0 else 1).trim().split(' ', limit = 3)
                    // A grid reference line is followed by a decimal one when its label is checked too: keep one.
                    val e =
                        Expected(
                            parts[0].toDouble(),
                            parts[1].toDouble(),
                            grid = line.startsWith("~"),
                            label = parts.getOrNull(2),
                            noLabel = noLabel,
                        )
                    val last = expected.lastOrNull()
                    if (last != null && last.grid && !e.grid && last.lat == e.lat && last.lon == e.lon) {
                        expected[expected.size - 1] = Expected(e.lat, e.lon, true, e.label, e.noLabel)
                    } else {
                        expected += e
                    }
                }

                line.startsWith("+alt ") -> {
                    expected.last().altitude = line.substring(5).toDouble()
                }

                line.startsWith("+acc ") -> {
                    expected.last().accuracy = line.substring(5).toDouble()
                }

                line.startsWith("+time ") -> {
                    expected.last().time = line.substring(6).toLong()
                }

                line.startsWith("!unresolved ") -> {
                    unresolved = line.substring(12)
                }

                else -> {
                    fail("$name: unreadable line '$line'")
                }
            }
        }
        close()
        return cases
    }

    @Test
    fun `every position of the corpus is found, in order, with its label`() {
        val all = cases("positives.txt")
        assertTrue(all.size >= 20, "corpus of ${all.size} texts")
        for (case in all) {
            val result = PositionExtractor.extract(case.text)
            val got = result.positions
            assertEquals(case.expected.size, got.size, "'${case.text}' -> $got")
            for ((e, g) in case.expected.zip(got)) {
                if (e.grid) {
                    val d = Geodesy.distance(e.lat, e.lon, g.lat, g.lon)
                    assertTrue(d <= 1.5, "'${case.text}': ${"%.2f".format(d)} m from (${e.lat}, ${e.lon})")
                } else {
                    assertEquals(e.lat, g.lat, 1e-6, "lat in '${case.text}'")
                    assertEquals(e.lon, g.lon, 1e-6, "lon in '${case.text}'")
                }
                if (e.label != null) assertEquals(e.label, g.label, "label in '${case.text}'")
                if (e.noLabel) assertNull(g.label, "no label in '${case.text}'")
                e.altitude?.let { assertEquals(it, g.altitude, "altitude in '${case.text}'") }
                e.accuracy?.let { assertEquals(it, g.accuracy, "accuracy in '${case.text}'") }
                e.time?.let { assertEquals(it, g.time, "time in '${case.text}'") }
                assertTrue(g.start in 0 until g.end && g.end <= case.text.length, "range of $g")
            }
            when (case.unresolved) {
                null -> assertNull(result.unresolved, "'${case.text}'")
                "-" -> assertNull(result.unresolved?.query, "'${case.text}' -> ${result.unresolved}")
                else -> assertEquals(case.unresolved, result.unresolved?.query, "'${case.text}'")
            }
            if (case.unresolved == "-") assertTrue(result.unresolved != null, "'${case.text}': a shortened link")
        }
    }

    @Test
    fun `no position comes out of the negative corpus`() {
        val lines = File(dir, "negatives.txt").readLines().filter { it.isNotBlank() && !it.startsWith("#") }
        assertTrue(lines.size >= 20)
        for (line in lines) {
            val text = line.replace("\\n", "\n")
            assertEquals(emptyList(), PositionExtractor.extract(text).positions, "'$text'")
        }
    }

    @Test
    fun `a text of ten thousand characters is read in under 50 ms`() {
        val filler = "Rdv à 14.30, 12,50 € le 08.12.2026, v2.4.1 au 06 12 34 56 78. "
        val text =
            buildString {
                var i = 0
                while (length < PositionExtractor.MAX_LENGTH) {
                    append(filler)
                    if (i++ % 20 == 0) append("Parking 45.09").append(i % 10).append("1, 6.0703 ")
                }
            }.take(PositionExtractor.MAX_LENGTH)
        repeat(20) { PositionExtractor.extract(text) }
        val runs = 10
        val start = System.nanoTime()
        repeat(runs) { PositionExtractor.extract(text) }
        val ms = (System.nanoTime() - start) / 1e6 / runs
        assertTrue(ms < 50.0, "${"%.1f".format(ms)} ms for ${text.length} characters")
    }

    @Test
    fun `a longer text is cut and said so, and at most twenty positions are kept`() {
        val many = (0 until 30).joinToString(" · ") { "p$it 45.${1000 + it * 10}, 6.0703" }
        assertEquals(PositionExtractor.MAX_POSITIONS, PositionExtractor.extract(many).positions.size)
        val long = "x".repeat(PositionExtractor.MAX_LENGTH) + " 45.0921, 6.0703"
        val r = PositionExtractor.extract(long)
        assertTrue(r.truncated)
        assertEquals(emptyList(), r.positions)
        assertTrue(!PositionExtractor.extract("45.0921, 6.0703").truncated)
    }

    @Test
    fun `every form of map link of the corpus is there`() {
        val text = File(dir, "positives.txt").readText()
        for (marker in listOf(
            "geo:",
            "google.",
            "maps.apple",
            "openstreetmap.org",
            "osm.org/go",
            "osmand.net",
            "omaps.app",
            "ge0.me",
            "waze.com",
            "ToolMap/p#",
            "toolmap://p",
            "maps.app.goo.gl",
        )) {
            assertTrue(marker in text, marker)
        }
        val forms =
            cases("positives.txt").flatMap {
                PositionExtractor.extract(it.text).positions.map { p ->
                    p.form
                }
            }.toSet()
        assertEquals(PositionForm.entries.toSet(), forms)
    }

    @Test
    fun `the extractor and the link reader never touch the network`() {
        val sources = requireNotNull(System.getProperty("main.sources")).split(File.pathSeparator).map(::File)
        val files =
            sources.flatMap { root ->
                listOf("PositionExtractor.kt", "MapLinks.kt").map { File(root, "kotlin/fr/toolmap/core/geo/$it") }
            }
                .filter { it.isFile }
        assertEquals(2, files.size, "sources found: $files")
        for (f in files) {
            val code = f.readText()
            for (word in listOf("java.net", "URL(", "Socket", "HttpURLConnection", "okhttp", "openConnection")) {
                assertTrue(word !in code, "${f.name} uses $word")
            }
        }
    }
}
