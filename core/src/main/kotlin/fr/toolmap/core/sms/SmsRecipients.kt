package fr.toolmap.core.sms

/** A person the position was sent to by SMS (P41.9.3): kept on this phone only, never in a backup (third party). */
data class SmsRecipient(
    val name: String,
    /** As the contacts gave it; compared by its digits ([SmsRecipients.key]). */
    val number: String,
    /** When « Ouvrir l'application SMS » last took it, Unix milliseconds. */
    val lastSentMillis: Long? = null,
)

/**
 * The recent recipients of « Partager ma position » (docs/specs/sans-reseau.md § 3.2): masked number (« 06 •• •• •• 78 »),
 * the most recent first, at most [MAX], written as one line each for the phone's preferences.
 */
object SmsRecipients {
    const val MAX = 8
    private const val SEPARATOR = '\t'
    private const val HIDDEN = "••"
    private const val SHOWN = 2

    /** The digits of [number], with its leading « + »: two ways of writing the same number are one recipient. */
    fun key(number: String): String {
        val digits = number.filter { it.isDigit() }
        return if (number.trimStart().startsWith("+")) "+$digits" else digits
    }

    /** « 06 •• •• •• 78 »: the first two and the last two digits, the others hidden in pairs. */
    fun mask(number: String): String {
        val key = key(number)
        val digits = key.removePrefix("+")
        if (digits.length <= 2 * SHOWN) return key
        val hiddenPairs = (digits.length - 2 * SHOWN + 1) / 2
        val head = (if (key.startsWith("+")) "+" else "") + digits.take(SHOWN)
        return (listOf(head) + List(hiddenPairs) { HIDDEN } + digits.takeLast(SHOWN)).joinToString(" ")
    }

    /** [list] with [recipient] added or renamed (same number), the most recently sent first, at most [MAX]. */
    fun add(
        list: List<SmsRecipient>,
        recipient: SmsRecipient,
    ): List<SmsRecipient> {
        val old = list.firstOrNull { key(it.number) == key(recipient.number) }
        val merged = recipient.copy(lastSentMillis = recipient.lastSentMillis ?: old?.lastSentMillis)
        return order(list.filterNot { key(it.number) == key(recipient.number) } + merged)
    }

    fun remove(
        list: List<SmsRecipient>,
        number: String,
    ): List<SmsRecipient> = list.filterNot { key(it.number) == key(number) }

    /** The recipients of [numbers] sent to at [nowMillis]. */
    fun sent(
        list: List<SmsRecipient>,
        numbers: Collection<String>,
        nowMillis: Long,
    ): List<SmsRecipient> {
        val keys = numbers.map(::key).toSet()
        return order(list.map { if (key(it.number) in keys) it.copy(lastSentMillis = nowMillis) else it })
    }

    /** The `smsto:` address of [numbers], separated by « ; » as the SMS apps read it. */
    fun smsto(numbers: Collection<String>): String = "smsto:" + numbers.joinToString(";") { key(it) }

    fun encode(list: List<SmsRecipient>): String =
        list.joinToString("\n") { r ->
            listOf(
                clean(r.name),
                clean(r.number),
                r.lastSentMillis?.toString().orEmpty(),
            ).joinToString(SEPARATOR.toString())
        }

    /** Reads [encode]; a damaged line is left out. */
    fun decode(text: String?): List<SmsRecipient> =
        text
            .orEmpty()
            .lines()
            .mapNotNull { line ->
                val parts = line.split(SEPARATOR)
                if (parts.size != 3 || key(parts[1]).removePrefix("+").isEmpty()) return@mapNotNull null
                SmsRecipient(parts[0], parts[1], parts[2].toLongOrNull())
            }.let(::order)

    private fun order(list: List<SmsRecipient>): List<SmsRecipient> =
        list.sortedByDescending { it.lastSentMillis ?: Long.MIN_VALUE }.take(MAX)

    private fun clean(text: String): String = text.replace(SEPARATOR, ' ').replace('\n', ' ').replace('\r', ' ').trim()
}
