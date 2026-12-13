package fr.toolmap.core.sms

import fr.toolmap.core.geo.PositionExtractor
import fr.toolmap.core.geo.PositionForm
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Lengths compared with `tools/sans-reseau/longueurs.py` (docs/specs/sans-reseau.md § 3.2 and § 3.4). */
class SmsTextTest {
    private val stamp = 1_796_736_720L
    private val usual = SmsText.link(45.0921, 6.0703, 1824.0, 5.0, stamp)
    private val worst = SmsText.link(-89.99999, -179.99999, 4808.0, 999.0, stamp)

    @Test
    fun `the link alone is 70 units in the usual case and 76 at worst, one SMS`() {
        assertEquals("https://jrrocks.github.io/ToolMap/p#45.09210,6.07030,1824,5,1796736720", usual)
        assertEquals(SmsCost(true, 70, 1), SmsText.cost(usual))
        assertEquals(SmsCost(true, 76, 1), SmsText.cost(worst))
    }

    @Test
    fun `missing fields stay empty and the trailing ones are left out`() {
        assertEquals("${SmsText.PAGE}#45.09210,6.07030,,5,1796736720", SmsText.link(45.0921, 6.0703, null, 5.0, stamp))
        assertEquals("${SmsText.PAGE}#45.09210,6.07030", SmsText.link(45.0921, 6.0703))
        assertEquals("${SmsText.PAGE}#45.09210,6.07030,1824", SmsText.link(45.0921, 6.0703, 1824.0))
        assertEquals("${SmsText.PAGE}#0.00000,-0.10000", SmsText.link(-0.000001, -0.1))
        assertEquals("45.09210,6.07030,1824,5,1796736720", SmsText.fields(45.0921, 6.0703, 1824.4, 4.6, stamp))
    }

    @Test
    fun `the alert texts have the lengths of longueurs py`() {
        assertEquals(87, SmsText.cost(SmsText.alert(null, usual)).units)
        assertEquals(128, SmsText.cost(SmsText.alert("Cheville tordue, on redescend doucement.", usual)).units)
        assertEquals(106, SmsText.cost(SmsText.alertMoved(usual)).units)
        assertEquals(21, SmsText.cost(SmsText.ALERT_END).units)
        assertEquals(93, SmsText.cost(SmsText.alert(null, worst)).units)
        assertEquals(134, SmsText.cost(SmsText.alert("Cheville tordue, on redescend doucement.", worst)).units)
        assertEquals(112, SmsText.cost(SmsText.alertMoved(worst)).units)
        val accented = SmsText.alert("Genou bloqué, on attend sous la tête du télésiège.", usual)
        assertEquals(SmsCost(true, 138, 1), SmsText.cost(accented))
        assertEquals(
            SmsCost(false, 138, 3),
            SmsText.cost("ALERTE ToolMap : Genou bloqué, on attend sous la tête du télésiège. $usual"),
        )
    }

    @Test
    fun `letters outside the alphabet are made plain, the others kept, the rest a question mark`() {
        assertEquals("tete foret coeur \"oui\" l'eau - ... ", SmsText.gsmPlain("tête forêt cœur «oui» l’eau – …\u00a0"))
        assertEquals("é è à ù Ç É Ä Ö Ü ñ ß", SmsText.gsmPlain("é è à ù Ç É Ä Ö Ü ñ ß"))
        assertEquals("ok ? ?", SmsText.gsmPlain("ok 😀 °"))
        // The longest message the sheet accepts (200 characters): 294 units at worst, 2 SMS.
        assertEquals(SmsCost(true, 294, 2), SmsText.cost(SmsText.alert("a".repeat(200), worst)))
    }

    @Test
    fun `no produced message has a character outside the GSM tables, and the extractor reads it back`() {
        val random = Random(41_9_1)
        repeat(2_000) {
            val lat = random.nextDouble(-90.0, 90.0)
            val lon = random.nextDouble(-180.0, 180.0)
            val alt = if (random.nextBoolean()) random.nextDouble(-400.0, 8_900.0) else null
            val acc = if (random.nextBoolean()) random.nextDouble(0.0, 5_000.0) else null
            val link =
                SmsText.link(
                    lat,
                    lon,
                    alt,
                    acc,
                    if (random.nextBoolean()) random.nextLong(1, 4_102_444_799) else null,
                )
            for (text in listOf(
                link,
                SmsText.alert("Message « tête » … — ok", link),
                SmsText.alertMoved(link),
                SmsText.ALERT_END,
            )) {
                assertTrue(text.all(SmsText::isGsm), text)
                assertEquals(1, SmsText.cost(text).messages, text)
            }
            val back = PositionExtractor.extract(link).positions.single()
            assertEquals(PositionForm.TOOLMAP, back.form)
            assertEquals(lat, back.lat, 0.000005 + 1e-9)
            assertEquals(lon, back.lon, 0.000005 + 1e-9)
        }
    }
}
