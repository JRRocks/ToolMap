package fr.toolmap.record

import fr.toolmap.core.sortie.PaceFile
import fr.toolmap.core.sortie.PaceGroup
import fr.toolmap.core.sortie.StoredPace
import fr.toolmap.core.track.TrackPoint
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SortieDumpTest {
    private val zone = ZoneId.of("Europe/Paris")

    /** 6 km to the north from Chamonix, 900 m up: the trial way of the dump. */
    private val points =
        (0..60).map { i ->
            TrackPoint(45.9237 + i * 9.0e-4, 6.8694, 1041.0 + i * 15.0, 1_797_000_000_000L + i * 60_000L)
        }

    @Test
    fun `the dump gives the learned pace and the turnaround with each pace`() {
        val now = ZonedDateTime.of(2026, 12, 8, 11, 0, 0, 0, zone).toInstant().toEpochMilli()
        val learned =
            StoredPace(5000.0, 400.0, 600.0, 0.1, 6, flatLearned = true, upLearned = true, downLearned = false)
        val file = PaceFile(learned = mapOf(PaceGroup.HIKE to learned), recorded = mapOf(1L to PaceGroup.HIKE))
        val lines = SortieDump.lines(file, 7L to points, now, zone)
        assertTrue(
            lines.any {
                it.startsWith("sortie pace HIKE: flat=5.00 km/h (learned) up=400 m/h (learned)")
            },
            lines.joinToString("\n"),
        )
        assertTrue(lines.any { it.startsWith("sortie pace SNOWSHOE: flat=4.00 km/h (DIN)") })
        // No relief in the dump: the sunset at the start (16:47 there, 16:48 at the point of SunTest), fallback said.
        assertTrue(
            lines.any {
                it.startsWith("sortie limit: track=7 source=SUNSET fallback=NO_RELIEF time=16:4")
            },
            lines.joinToString("\n"),
        )
        assertEquals(1, lines.count { it.startsWith("sortie turnaround din: ") })
        assertEquals(1, lines.count { it.startsWith("sortie turnaround learned: ") })
        assertTrue(lines.none { "45.9" in it || "6.86" in it }, "no coordinate in the dump")
    }

    @Test
    fun `without a timed track the dump says so`() {
        val lines = SortieDump.lines(PaceFile(), null, 0L, zone)
        assertEquals("sortie turnaround: no timed track", lines.last())
    }
}
