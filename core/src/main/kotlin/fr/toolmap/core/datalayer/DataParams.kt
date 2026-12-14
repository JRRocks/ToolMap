package fr.toolmap.core.datalayer

import java.io.ByteArrayOutputStream
import java.util.Locale

/**
 * The settings of a data layer (P41.12, ADR-171): an ordered list of `key=value` pairs, written as a URL query
 * (`mode=calc&op=sfr&use=voix`). They are kept in [fr.toolmap.core.layers.LayerConfig.dataParams] (workspace,
 * favorites, backup) and travel in the URL of the layer's tiles, so that a changed setting is a new source whose tiles
 * the map asks for again. A key left out takes the default of its data set.
 */
class DataParams private constructor(
    private val pairs: List<Pair<String, String>>,
) {
    val isEmpty: Boolean get() = pairs.isEmpty()

    operator fun get(key: String): String? = pairs.firstOrNull { it.first == key }?.second

    /** A copy with [key] set to [value], or removed when [value] is `null`; the other keys keep their place. */
    fun with(
        key: String,
        value: String?,
    ): DataParams {
        val kept = pairs.filterNot { it.first == key }
        if (value == null) return DataParams(kept)
        val at = pairs.indexOfFirst { it.first == key }.takeIf { it >= 0 } ?: kept.size
        return DataParams(kept.toMutableList().apply { add(at.coerceAtMost(size), key to value) })
    }

    /** The query form, keys and values escaped, or `null` when there is nothing to keep. */
    fun encode(): String? =
        pairs.takeIf { it.isNotEmpty() }?.joinToString("&") { (k, v) -> escape(k) + "=" + escape(v) }

    override fun equals(other: Any?): Boolean = other is DataParams && other.pairs == pairs

    override fun hashCode(): Int = pairs.hashCode()

    override fun toString(): String = encode() ?: ""

    companion object {
        val EMPTY = DataParams(emptyList())

        fun of(vararg pairs: Pair<String, String>): DataParams = DataParams(pairs.toList().distinctBy { it.first })

        /**
         * The settings in [text] (as kept or as sent), or [EMPTY] for `null` or blank text. A pair without `=` or
         * with an empty key, or a broken escape, is left out: a damaged setting falls back to its default.
         */
        fun parse(text: String?): DataParams {
            if (text.isNullOrBlank()) return EMPTY
            val pairs =
                text.split('&').mapNotNull { part ->
                    val eq = part.indexOf('=')
                    if (eq <= 0) return@mapNotNull null
                    val key = unescape(part.substring(0, eq)) ?: return@mapNotNull null
                    val value = unescape(part.substring(eq + 1)) ?: return@mapNotNull null
                    key to value
                }
            return DataParams(pairs.distinctBy { it.first })
        }

        /** [text] with `%XX` for anything but ASCII letters, digits, `-`, `_` and `.`: safe in a URL and a query. */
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

        /** The text [escape] made, or `null` when an escape is broken. */
        fun unescape(text: String): String? {
            val bytes = ByteArrayOutputStream()
            var i = 0
            while (i < text.length) {
                val c = text[i]
                if (c == '%') {
                    val hex = text.substring(i + 1, (i + 3).coerceAtMost(text.length))
                    if (hex.length != 2 || !hex.all { it in HEX_DIGITS }) return null
                    val value = hex.toIntOrNull(HEX) ?: return null
                    bytes.write(value)
                    i += 3
                } else {
                    bytes.write(c.toString().toByteArray(Charsets.UTF_8))
                    i++
                }
            }
            return bytes.toString(Charsets.UTF_8.name())
        }

        private const val BYTE = 0xFF
        private const val ASCII = 128
        private const val HEX = 16
        private const val HEX_DIGITS = "0123456789abcdefABCDEF"
    }
}
