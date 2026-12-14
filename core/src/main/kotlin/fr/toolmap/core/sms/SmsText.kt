package fr.toolmap.core.sms

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

/** How a text travels as SMS: its alphabet, its length in units, and the number of SMS it takes. */
data class SmsCost(
    /** Whether every character is in the GSM 03.38 tables; otherwise the whole text goes as UCS-2 (Unicode). */
    val gsm7: Boolean,
    /** Septets for GSM-7 (two for a character of the extension table), UTF-16 units for UCS-2. */
    val units: Int,
    val messages: Int,
)

/**
 * The texts ToolMap writes for SMS (docs/specs/sans-reseau.md § 3.2 and § 3.4, P41.9): the link of the ToolMap page
 * alone (question 4 A, note of question 17: the shortest form), the alert to the chosen contacts, and the count of
 * units and SMS, with the same tables as `tools/sans-reseau/longueurs.py`.
 */
object SmsText {
    /** The page that reads the position from its fragment (§ 3.3); the fragment never reaches the server. */
    const val PAGE = "https://jrrocks.github.io/ToolMap/p"

    /** GSM 03.38 basic table: one septet each (the escape character included, as in `longueurs.py`). */
    private const val BASIC =
        "@£\$¥èéùìòÇ\nØø\rÅåΔ_ΦΓΛΩΠΨΣΘΞ\u001BÆæßÉ !\"#¤%&'()*+,-./0123456789:;<=>?" +
            "¡ABCDEFGHIJKLMNOPQRSTUVWXYZÄÖÑÜ§¿abcdefghijklmnopqrstuvwxyzäöñüà"

    /** GSM 03.38 extension table: escape plus one septet, two units each. */
    private const val EXTENSION = "^{}\\[~]|€\u000C"

    private const val SINGLE_GSM = 160
    private const val PART_GSM = 153
    private const val SINGLE_UCS2 = 70
    private const val PART_UCS2 = 67

    /** Letters outside the GSM alphabet and what they become (`GSM_PLAIN` of `longueurs.py`, § 3.4). */
    private val PLAIN =
        mapOf(
            'â' to "a",
            'ê' to "e",
            'î' to "i",
            'ô' to "o",
            'û' to "u",
            'ë' to "e",
            'ï' to "i",
            'ÿ' to "y",
            'ç' to "c",
            'œ' to "oe",
            'À' to "A",
            'Â' to "A",
            'È' to "E",
            'Ê' to "E",
            'Ë' to "E",
            'Î' to "I",
            'Ï' to "I",
            'Ô' to "O",
            'Û' to "U",
            'Ù' to "U",
            'Ÿ' to "Y",
            'Œ' to "OE",
            '’' to "'",
            '‘' to "'",
            '«' to "\"",
            '»' to "\"",
            '“' to "\"",
            '”' to "\"",
            ' ' to " ",
            ' ' to " ",
            '…' to "...",
            '–' to "-",
            '—' to "-",
        )

    fun isGsm(c: Char): Boolean = c in BASIC || c in EXTENSION

    fun cost(text: String): SmsCost {
        if (text.all(::isGsm)) {
            val units = text.sumOf { if (it in EXTENSION) 2 else 1 }
            return SmsCost(true, units, if (units <= SINGLE_GSM) 1 else ceilDiv(units, PART_GSM))
        }
        val units = text.length
        return SmsCost(false, units, if (units <= SINGLE_UCS2) 1 else ceilDiv(units, PART_UCS2))
    }

    private fun ceilDiv(
        a: Int,
        b: Int,
    ) = (a + b - 1) / b

    /**
     * [text] in the GSM alphabet: accents outside it dropped, typographic quotes and dashes made plain, anything else
     * (an emoji…) as « ? ». A surrogate pair counts as one sign. Only the SMS changes: the group gets the text as is.
     */
    fun gsmPlain(text: String): String {
        val out = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                c.isHighSurrogate() && i + 1 < text.length && text[i + 1].isLowSurrogate() -> {
                    out.append('?')
                    i++
                }

                PLAIN.containsKey(c) -> {
                    out.append(PLAIN.getValue(c))
                }

                isGsm(c) -> {
                    out.append(c)
                }

                else -> {
                    out.append('?')
                }
            }
            i++
        }
        return out.toString()
    }

    /**
     * The link of the page with the position in its fragment: `…/p#45.09210,6.07030,1824,5,1796736720`. Latitude and
     * longitude with 5 decimals, altitude and accuracy in whole metres, time in Unix seconds; a missing field stays
     * empty and the trailing empty ones are left out. The same whatever the sender's settings.
     */
    fun link(
        lat: Double,
        lon: Double,
        altitude: Double? = null,
        accuracy: Double? = null,
        timeSeconds: Long? = null,
    ): String = "$PAGE#${fields(lat, lon, altitude, accuracy, timeSeconds)}"

    /** The fields of [link], also the `d` of `toolmap://p?d=…` (the page's « Ouvrir dans ToolMap »). */
    fun fields(
        lat: Double,
        lon: Double,
        altitude: Double? = null,
        accuracy: Double? = null,
        timeSeconds: Long? = null,
    ): String {
        val parts =
            mutableListOf(
                degrees(lat),
                degrees(lon),
                altitude?.takeIf { it.isFinite() }?.roundToLong()?.toString().orEmpty(),
                accuracy?.takeIf { it.isFinite() && it >= 0 }?.roundToLong()?.toString().orEmpty(),
                timeSeconds?.takeIf { it > 0 }?.toString().orEmpty(),
            )
        while (parts.size > 2 && parts.last().isEmpty()) parts.removeAt(parts.size - 1)
        return parts.joinToString(",")
    }

    private fun degrees(value: Double): String {
        val s = String.format(Locale.ROOT, "%.5f", value)
        return if (abs(value) < 0.000005 && s.startsWith("-")) s.substring(1) else s
    }

    /** The alert to the chosen contacts (§ 3.4): `ALERTE ToolMap : <message> <link>`, the message made GSM. */
    fun alert(
        message: String?,
        link: String,
    ): String {
        val text = message?.trim()?.takeIf { it.isNotEmpty() }?.let(::gsmPlain)
        return if (text == null) "ALERTE ToolMap : $link" else "ALERTE ToolMap : $text $link"
    }

    /** A new position during the alert, after a move of more than 100 m (question 22, A). */
    fun alertMoved(link: String): String = "ALERTE ToolMap, nouvelle position : $link"

    /** The end of the alert. */
    const val ALERT_END = "Alerte ToolMap levée."
}
