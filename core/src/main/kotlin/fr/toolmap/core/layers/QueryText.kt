package fr.toolmap.core.layers

import java.util.Locale

/**
 * Text put in the query of a tile URL as it is sent: letters, digits, `-`, `_` and `.` stay, every other byte of its
 * UTF-8 form becomes `%XX`. Used for the maps of a blend recipe (P26) and the settings of a data layer (P41.12).
 */
internal object QueryText {
    fun escape(text: String): String =
        buildString {
            for (byte in text.toByteArray(Charsets.UTF_8)) {
                val c = (byte.toInt() and BYTE).toChar()
                if ((c.isLetterOrDigit() && c.code < ASCII) || c == '-' || c == '_' || c == '.') {
                    append(c)
                } else {
                    append('%').append("%02X".format(Locale.ROOT, byte.toInt() and BYTE))
                }
            }
        }

    /** The text [escape] wrote, or `null` for a broken `%XX`. */
    fun unescape(text: String): String? {
        val bytes = java.io.ByteArrayOutputStream()
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (c == '%') {
                if (i + 2 >= text.length) return null
                val hex = text.substring(i + 1, i + 3)
                bytes.write(hex.toIntOrNull(HEX) ?: return null)
                i += 3
            } else {
                bytes.write(c.code)
                i++
            }
        }
        return bytes.toString(Charsets.UTF_8.name())
    }

    private const val BYTE = 0xFF
    private const val ASCII = 128
    private const val HEX = 16
}
