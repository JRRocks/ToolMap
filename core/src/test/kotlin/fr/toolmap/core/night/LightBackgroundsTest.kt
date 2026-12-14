package fr.toolmap.core.night

import java.io.File
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * No light colour written in the code is used as a background outside of `ui/theme` (P41.17, report § 32.4): the
 * phone of the user is in the dark theme, and a light background written in the code under a text that follows the
 * theme (light in the dark theme) cannot be read. A background follows the theme (`MaterialTheme.colorScheme`,
 * `MaterialTheme.toolMap`) or is in [ALLOWED] with its reason.
 *
 * What it reads: `Color(0x…)`, the light named colours of Compose (`Color.White`…) and the constants written
 * `val Name = Color(0x…)` (a name with a capital: a constant) in any file (other branches name their colours), whose relative luminance (WCAG) is above
 * [LIGHT]; used in `.background(…)`, `containerColor = …` or the `color = …` of a `Surface(…)`, unless their alpha is
 * below one half or they are a `.copy(alpha = …)` whose alpha is not a number of one half or more (a veil, not a
 * background).
 *
 * **Its limit**: it does not see a colour computed (`lerp`, a parameter, a function), a background drawn on a canvas,
 * nor where the text is: a light background under a text of fixed dark colour is right, and only the list of
 * exceptions says so. It guards the most common case, it does not prove a contrast.
 */
class LightBackgroundsTest {
    @Test
    fun `the checker finds a light background and leaves the theme, the veils and the dark colours alone`() {
        fun found(text: String) = LightBackgrounds.check("a.kt", text, emptyMap()).size

        assertEquals(1, found("Box(Modifier.background(Color(0xFFF5F5F5)))"))
        assertEquals(1, found("Box(Modifier.background(Color.White, CircleShape))"))
        assertEquals(1, found("colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3C4)),"))
        assertEquals(1, found("Surface(\n  shape = RoundedCornerShape(8.dp),\n  color = Color(0xFFEFEFEF),\n) {"))
        assertEquals(1, found(".background(if (hollow) Color.White else color)"))
        assertEquals(0, found("Box(Modifier.background(Color(0xFF163A4A)))"))
        assertEquals(0, found("Box(Modifier.background(MaterialTheme.colorScheme.surface))"))
        assertEquals(0, found("Box(Modifier.background(Color(0x66FFFFFF)))"))
        assertEquals(0, found("Box(Modifier.background(Color.White.copy(alpha = 0.3f)))"))
        assertEquals(0, found("Box(Modifier.background(Color.White.copy(alpha = FILL_ALPHA)))"))
        assertEquals(1, found("Box(Modifier.background(Color.White.copy(alpha = 0.9f)))"))
        assertEquals(0, found("Text(\"a\", color = Color.White)"))
        assertEquals(0, found("Surface(color = MaterialTheme.toolMap.panel) { Text(\"a\", color = Color.White) }"))
        val constants = LightBackgrounds.constants("private val PAPER = Color(0xFFFAF6EC)\nval INK = Color(0xFF222222)")
        assertEquals(setOf("PAPER"), constants.keys)
        assertEquals(1, LightBackgrounds.check("a.kt", "Modifier.background(PAPER)", constants).size)
        assertEquals(0, LightBackgrounds.check("a.kt", "Modifier.background(INK)", constants).size)
        assertEquals(0, LightBackgrounds.check("a.kt", "Modifier.background(PAPER_DARK)", constants).size)
        assertEquals(emptyMap(), LightBackgrounds.constants("val fill = Color.White"))
    }

    @Test
    fun `no light background is written in the code outside of the theme`() {
        val files = sources()
        val theme = "ui${File.separator}theme${File.separator}"
        val constants =
            files.fold(emptyMap<String, String>()) { all, f ->
                all +
                    LightBackgrounds.constants(f.readText())
            }
        val problems =
            files
                .filterNot { theme in it.path }
                .flatMap { LightBackgrounds.check(it.path, it.readText(), constants) }
                .filterNot { problem -> ALLOWED.any { (where, what) -> where in problem && what in problem } }
        assertTrue(
            problems.isEmpty(),
            "${problems.size} light backgrounds written in the code (follow the theme, or add to ALLOWED " +
                "with a reason):\n" + problems.joinToString("\n"),
        )
    }

    private fun sources(): List<File> {
        val dirs = requireNotNull(System.getProperty("main.sources")) { "main.sources not set by Gradle" }
        return dirs
            .split(File.pathSeparator)
            .map(::File)
            .filter { it.isDirectory }
            .flatMap { dir -> dir.walkTopDown().filter { it.extension == "kt" }.toList() }
            .also { assertTrue(it.size >= MIN_FILES, "only ${it.size} source files found") }
    }

    private companion object {
        const val MIN_FILES = 300

        /**
         * The light backgrounds that are wanted: (part of the path, colour as written), and why. A light background
         * belongs here only when what is on it has a fixed dark colour, or is not a text.
         */
        val ALLOWED =
            listOf(
                // White dots and handles on the map, with a coloured border or a coloured icon on them, in any theme.
                "OperationComponents.kt" to "Color.White",
                "RouteControls.kt" to "Color.White",
                "RecordingPanel.kt" to "Color.White",
                // The QR code: black modules on white, whatever the theme, or a camera could not read it.
                "ShareComponents.kt" to "Color.White",
                // The paper of a sketch's thumbnail, under strokes of their own colours; no text on it.
                "SketchPanel.kt" to "THUMB_PAPER",
                // The white ring of the « photos » badge of a waypoint's icon, around its coloured disc; no text on it
                // (P41 test version, relieved by the session of the interface).
                "TracksScreen.kt" to "Color.White",
                // The dot of the current page under the photo viewer, on its black background; no text on it (same).
                "PhotoViewer.kt" to "Color.White",
            )
    }
}

internal object LightBackgrounds {
    /** Above it a colour is light: the relative luminance of #BDBDBD. */
    private const val LIGHT = 0.5

    private val NAMED = mapOf("White" to "FFFFFF", "LightGray" to "CCCCCC", "Yellow" to "FFFF00", "Cyan" to "00FFFF")
    private val LITERAL = Regex("""Color\(0x([0-9A-Fa-f]{6,8})L?\)""")
    private val CONSTANT =
        Regex("""\bval\s+([A-Z]\w*)\s*(?::\s*Color\s*)?=\s*(Color(?:\(0x[0-9A-Fa-f]{6,8}L?\)|\.\w+))""")
    private val COLOUR = Regex("""Color\(0x([0-9A-Fa-f]{6,8})L?\)|Color\.(\w+)|\b([A-Za-z_]\w*)\b""")
    private val VEIL = Regex("""^\s*\.copy\(\s*alpha\s*=\s*([\w.]+)""")
    private val BACKGROUND = Regex("""\.background\(|\bcontainerColor\s*=|\bSurface\(""")

    /** The constants of a file whose colour is light: name to colour as written. */
    fun constants(text: String): Map<String, String> =
        CONSTANT.findAll(text)
            .filter { light(it.groupValues[2]) }
            .associate { it.groupValues[1] to it.groupValues[2] }

    fun check(
        path: String,
        text: String,
        constants: Map<String, String>,
    ): List<String> =
        BACKGROUND.findAll(text).flatMap { use ->
            val expression =
                when {
                    use.value.startsWith("Surface") -> surfaceColour(text, use.range.last + 1)
                    use.value.startsWith(".") -> argument(text, use.range.last + 1)
                    else -> argument(text, use.range.last + 1)
                } ?: return@flatMap emptySequence()
            val line = text.substring(0, use.range.first).count { it == '\n' } + 1
            lightIn(expression, constants).map { "$path:$line: ${it.trim()}" }
        }.toList()

    /** The first argument after [start], up to a comma or the closing parenthesis at its depth. */
    private fun argument(
        text: String,
        start: Int,
    ): String? {
        var depth = 0
        for (i in start until text.length) {
            when (text[i]) {
                '(', '{', '[' -> depth++
                ')', '}', ']' -> if (depth == 0) return text.substring(start, i) else depth--
                ',' -> if (depth == 0) return text.substring(start, i)
            }
        }
        return null
    }

    /** The `color = …` argument of the `Surface(` whose arguments start at [start], if it has one. */
    private fun surfaceColour(
        text: String,
        start: Int,
    ): String? {
        var depth = 0
        var i = start
        while (i < text.length) {
            val c = text[i]
            if (depth == 0 && c == ')') return null
            if (c == '(' || c == '{' || c == '[') depth++
            if (c == ')' || c == '}' || c == ']') depth--
            if (depth == 0 && text.startsWith("color", i) && (i == start || !text[i - 1].isLetterOrDigit())) {
                val after = text.substring(i + "color".length).trimStart()
                if (after.startsWith("=") && !after.startsWith("==")) {
                    val from = text.indexOf('=', i) + 1
                    return argument(text, from)
                }
            }
            i++
        }
        return null
    }

    /** The light colours written in [expression], each with what follows it. */
    private fun lightIn(
        expression: String,
        constants: Map<String, String>,
    ): Sequence<String> =
        COLOUR.findAll(expression).mapNotNull { match ->
            val written =
                when {
                    match.groupValues[1].isNotEmpty() || match.groupValues[2].isNotEmpty() -> match.value
                    else -> constants[match.groupValues[3]] ?: return@mapNotNull null
                }
            // A lighter copy is a veil, unless its alpha is a number of one half or more.
            val veil = VEIL.find(expression.substring(match.range.last + 1))?.groupValues?.get(1)
            val opaque = veil == null || (veil.removeSuffix("f").toDoubleOrNull() ?: 0.0) >= 0.5
            if (!light(written) || !opaque) null else match.value
        }

    /** Whether the colour written (`Color(0x…)` or `Color.Name`) is light and at least half opaque. */
    private fun light(written: String): Boolean {
        // Color(0xRRGGBB) has an alpha of zero: only the eight digits of Color(0xAARRGGBB) are opaque.
        val hex =
            LITERAL.find(written)?.groupValues?.get(1)?.takeIf { it.length == 8 }
                ?: NAMED[written.removePrefix("Color.")]?.let { "FF$it" }
                ?: return false
        if (hex.substring(0, 2).toInt(16) < 0x80) return false
        val rgb = hex.takeLast(6)
        val (r, g, b) = (0..2).map { linear(rgb.substring(it * 2, it * 2 + 2).toInt(16) / 255.0) }
        return 0.2126 * r + 0.7152 * g + 0.0722 * b > LIGHT
    }

    private fun linear(c: Double): Double = if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
}
