package fr.toolmap.core.sms

import kotlin.test.Test
import kotlin.test.assertEquals

/** Invented numbers only (« 06 00 00 00 78 » style). */
class SmsRecipientsTest {
    @Test
    fun `numbers are masked and compared by their digits`() {
        assertEquals("06 •• •• •• 78", SmsRecipients.mask("06 00 00 00 78"))
        assertEquals("+33 •• •• •• •• 78", SmsRecipients.mask("+33 6 00 00 00 78"))
        assertEquals("112", SmsRecipients.mask("112"))
        assertEquals(SmsRecipients.key("06.00.00.00.78"), SmsRecipients.key("0600000078"))
        assertEquals("smsto:0600000078;0400000080", SmsRecipients.smsto(listOf("06 00 00 00 78", "04-00-00-00-80")))
    }

    @Test
    fun `the list keeps the most recent first and survives its writing`() {
        var list = emptyList<SmsRecipient>()
        list = SmsRecipients.add(list, SmsRecipient("Maison", "06 00 00 00 78"))
        list = SmsRecipients.add(list, SmsRecipient("Gardien\tdu refuge", "04 00 00 00 80"))
        list = SmsRecipients.sent(list, listOf("0600000078"), 1_000L)
        assertEquals(listOf("Maison", "Gardien\tdu refuge"), list.map { it.name })
        list = SmsRecipients.add(list, SmsRecipient("Maison bis", "06.00.00.00.78"))
        assertEquals(2, list.size)
        assertEquals(1_000L, list.first().lastSentMillis)
        val back = SmsRecipients.decode(SmsRecipients.encode(list) + "\nbroken line")
        assertEquals(listOf("Maison bis", "Gardien du refuge"), back.map { it.name })
        assertEquals(1, SmsRecipients.remove(back, "0400000080").size)
        repeat(12) { list = SmsRecipients.add(list, SmsRecipient("P$it", "0611111${10 + it}")) }
        assertEquals(SmsRecipients.MAX, list.size)
    }
}
