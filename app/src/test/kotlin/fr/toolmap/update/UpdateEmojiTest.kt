package fr.toolmap.update

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Every emoji of the texts of the update (and of « Partager l'app ») is one Android 8 shows (P41.18.11,
 * docs/specs/app-update.md § 3.5 and § 6): the oldest phones of ToolMap read these texts too.
 */
class UpdateEmojiTest {
    @Test
    fun `the texts of the update use only emojis Android 8 shows`() {
        val xml = File("src/main/res/values/strings.xml").readText(Charsets.UTF_8)
        val strings = Regex("""<string name="((?:update|updates|share_app|menu_update)[^"]*)">(.*?)</string>""")
        var seen = 0
        strings.findAll(xml).forEach { match ->
            emojis(match.groupValues[2]).forEach { emoji ->
                seen++
                assertTrue(
                    emoji in ANDROID_8_EMOJIS,
                    "${match.groupValues[1]}: $emoji is not in the list Android 8 shows",
                )
            }
        }
        assertTrue(seen > 0, "no emoji found: the string names changed?")
    }

    /** The emojis of [text]: a pictographic code point, with the variation selector that follows it. */
    private fun emojis(text: String): List<String> {
        val out = mutableListOf<String>()
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val size = Character.charCount(cp)
            if (cp >= FIRST_SYMBOL && Character.getType(cp) == Character.OTHER_SYMBOL.toInt()) {
                val selector = i + size < text.length && text[i + size] == VARIATION
                out += text.substring(i, i + size + if (selector) 1 else 0)
                i += if (selector) 1 else 0
            }
            i += size
        }
        return out
    }

    private companion object {
        const val FIRST_SYMBOL = 0x2190
        const val VARIATION = '️'
    }
}
