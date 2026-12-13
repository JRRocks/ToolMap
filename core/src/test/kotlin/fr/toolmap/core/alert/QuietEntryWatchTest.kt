package fr.toolmap.core.alert

import fr.toolmap.core.quiet.Polygon
import fr.toolmap.core.quiet.QuietPeriod
import fr.toolmap.core.quiet.QuietZone
import fr.toolmap.core.quiet.Ring
import fr.toolmap.core.quiet.ZoneShape
import fr.toolmap.core.record.Fix
import kotlin.math.cos
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The entry into a quiet zone during an outing (P41.13.5): confirmation, hysteresis, once per outing, which zones. */
class QuietEntryWatchTest {
    private val perDegree = 111_320.0

    private fun lat(y: Double) = 45.0 + y / perDegree

    private fun lon(x: Double) = 6.0 + x / (perDegree * cos(Math.toRadians(45.0)))

    private var time = 0L

    private fun fix(
        x: Double,
        accuracy: Double = 5.0,
    ): Fix {
        time += 2_000
        return Fix(lat(0.0), lon(x), timeMillis = time, accuracyMeters = accuracy)
    }

    /** A zone from 0 to 200 m east, 200 m north and south. */
    private fun zone(
        id: Long = 1,
        months: Int = QuietPeriod.ALL_MONTHS,
        practices: List<Int> = listOf(1),
        species: Long? = 7,
    ): QuietZone {
        val ring =
            doubleArrayOf(lon(0.0), lat(-200.0), lon(200.0), lat(-200.0), lon(200.0), lat(200.0), lon(0.0), lat(200.0))
        return QuietZone(
            id,
            "Chamois",
            "",
            months,
            practices,
            species,
            null,
            null,
            null,
            emptyList(),
            ZoneShape(listOf(Polygon(listOf(Ring(ring))))),
        )
    }

    @Test
    fun `a zone is entered after two fixes inside, once per outing`() {
        val w = QuietEntryWatch()
        val zones = listOf(zone())
        assertTrue(w.onFix(fix(-50.0), zones, 7).isEmpty())
        assertTrue(w.onFix(fix(10.0), zones, 7).isEmpty(), "one fix inside is not enough")
        assertEquals(listOf(1L), w.onFix(fix(30.0), zones, 7).map { it.id })
        // Out and in again: the same outing says nothing more.
        w.onFix(fix(-100.0), zones, 7)
        w.onFix(fix(20.0), zones, 7)
        assertTrue(w.onFix(fix(30.0), zones, 7).isEmpty())
        w.reset()
        w.onFix(fix(20.0), zones, 7)
        assertEquals(1, w.onFix(fix(30.0), zones, 7).size, "a new outing announces it again")
    }

    @Test
    fun `a position wandering along the edge still counts, a real way out starts again, a vague fix is ignored`() {
        val w = QuietEntryWatch()
        val zones = listOf(zone())
        assertTrue(w.onFix(fix(5.0), zones, 7).isEmpty())
        // 10 m outside the edge: GPS jitter, the count is kept.
        assertTrue(w.onFix(fix(-10.0), zones, 7).isEmpty())
        assertEquals(1, w.onFix(fix(5.0), zones, 7).size)

        val other = QuietEntryWatch()
        other.onFix(fix(5.0), zones, 7)
        // 60 m out: the walker left, the count starts again.
        other.onFix(fix(-60.0), zones, 7)
        assertTrue(other.onFix(fix(5.0), zones, 7).isEmpty())
        assertTrue(other.onFix(fix(10.0, accuracy = 300.0), zones, 7).isEmpty(), "a vague fix is ignored")
        assertEquals(1, other.onFix(fix(10.0), zones, 7).size)
    }

    @Test
    fun `only zones in force that month and on land are watched`() {
        val winter = QuietPeriod.maskOf(List(12) { it < 3 || it == 11 })!!
        val zones =
            listOf(
                zone(1, months = winter),
                zone(2, practices = listOf(3)),
                zone(3, species = null),
                zone(4, practices = emptyList()),
            )
        val w = QuietEntryWatch()
        w.onFix(fix(10.0), zones, 7)
        assertEquals(listOf(4L), w.onFix(fix(20.0), zones, 7).map { it.id })
        val january = QuietEntryWatch()
        january.onFix(fix(10.0), zones, 1)
        assertEquals(listOf(1L, 4L), january.onFix(fix(20.0), zones, 1).map { it.id })
        assertEquals(3, QuietEntryWatch.untilMonth(zones[0], 1))
        assertNull(QuietEntryWatch.untilMonth(zones[3], 1))
    }
}
