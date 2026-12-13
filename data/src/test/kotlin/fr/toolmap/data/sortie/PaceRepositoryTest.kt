package fr.toolmap.data.sortie

import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.record.TrackActivity
import fr.toolmap.core.sortie.Pace
import fr.toolmap.core.sortie.PaceCandidate
import fr.toolmap.core.sortie.PaceFile
import fr.toolmap.core.sortie.PaceGroup
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PaceRepositoryTest {
    @get:Rule val temp = TemporaryFolder()

    private val now = 1_800_000_000_000L
    private val metersPerDegree = Math.PI * Geodesy.EARTH_RADIUS_METERS / 180.0
    private val walker = Pace(4200.0, 330.0, 480.0)
    private val problems = ArrayList<Problem>()
    private var previousSink: Problems.Sink? = null

    @Before
    fun catchProblems() {
        previousSink = Problems.sink
        Problems.sink = Problems.Sink { problems += it }
    }

    @After
    fun restore() {
        Problems.sink = previousSink!!
    }

    /** A walk east along the equator, one point every [step] meters, timed by [walker]: flat, climb, flat, descent. */
    private fun walk(
        start: Long,
        step: Double = 10.0,
    ): List<TrackPoint> {
        val points = ArrayList<TrackPoint>()
        var m = 0.0
        var ele = 1000.0
        var t = start
        points += TrackPoint(0.0, 0.0, ele, t)
        for ((length, slope) in listOf(3000.0 to 0.0, 2000.0 to 0.25, 2000.0 to 0.0, 2000.0 to -0.25)) {
            repeat((length / step).toInt()) {
                val dz = step * slope
                m += step
                ele += dz
                t += Math.round(walker.movingMillis(step, maxOf(dz, 0.0), maxOf(-dz, 0.0)))
                points += TrackPoint(0.0, m / metersPerDegree, ele, t)
            }
        }
        return points
    }

    private class Library(
        val tracks: MutableMap<Long, List<TrackPoint>>,
    ) {
        var loads = 0

        fun candidates() =
            tracks.map { (id, p) ->
                PaceCandidate(id, p.first().timeMillis, p.last().timeMillis, 9000.0, p.size)
            }
    }

    private fun repo(
        library: Library,
        file: java.io.File = temp.root.resolve("pace.json"),
    ) = PaceRepository(
        file = file,
        candidates = { library.candidates() },
        loadSegments = { id ->
            library.loads++
            library.tracks[id]?.let { listOf(it) }
        },
        clock = { now },
    )

    @Test
    fun `absent file is the DIN rule`() {
        val r = repo(Library(mutableMapOf()))
        assertTrue(r.pace(PaceGroup.HIKE).isDin)
        assertTrue(problems.isEmpty())
    }

    @Test
    fun `damaged file is the DIN rule and is told to the debugger`() {
        val file = temp.root.resolve("pace.json")
        file.writeText("{ not json")
        val r = repo(Library(mutableMapOf()), file)
        assertTrue(r.pace(PaceGroup.HIKE).isDin)
        assertEquals(listOf("sortie.pace.decode"), problems.map { it.where })
        assertTrue(problems.all { it.expected })
    }

    @Test
    fun `learns, keeps the file, and learns again only when the tracks change`() =
        runBlocking {
            val library = Library(mutableMapOf(1L to walk(now - 86_400_000L)))
            val file = temp.root.resolve("pace.json")
            val r = repo(library, file)
            r.relearn()
            val pace = r.pace(PaceGroup.HIKE)
            assertEquals(1, pace.trackCount)
            assertEquals(4200.0, pace.pace.flatMetersPerHour, 84.0)
            assertEquals(1, library.loads)
            r.relearn()
            assertEquals(1, library.loads, "nothing changed: not learned again")
            // A new file reader finds the same pace.
            assertEquals(pace, repo(library, file).pace(PaceGroup.HIKE))
            library.tracks[2L] = walk(now - 2 * 86_400_000L)
            r.relearn()
            assertEquals(3, library.loads)
            assertEquals(2, r.pace(PaceGroup.HIKE).trackCount)
        }

    @Test
    fun `the activity chosen at the start decides the group`() =
        runBlocking {
            val library = Library(mutableMapOf(1L to walk(now - 86_400_000L), 2L to walk(now - 86_400_000L)))
            val r = repo(library)
            r.recordingStarted(1L, TrackActivity.SNOWSHOE, cycling = false)
            r.recordingStarted(2L, TrackActivity.BICYCLE, cycling = false)
            r.relearn()
            assertEquals(1, r.pace(PaceGroup.SNOWSHOE).trackCount)
            assertTrue(r.pace(PaceGroup.HIKE).isDin)
            assertEquals(setOf(2L), r.paces.value.other)
        }

    @Test
    fun `ten tracks of 5000 points are learned in less than 200 ms`() =
        runBlocking {
            val tracks = (1L..10L).associateWith { walk(now - it * 86_400_000L, step = 1.8) }.toMutableMap()
            assertTrue(tracks.values.all { it.size >= 5000 })
            val library = Library(tracks)
            repeat(3) { repo(library, temp.root.resolve("warm$it.json")).relearn() }
            val r = repo(library)
            val start = System.nanoTime()
            r.relearn()
            val ms = (System.nanoTime() - start) / 1e6
            println("PaceRepository.relearn, 10 tracks of 5000 points: %.1f ms".format(ms))
            assertEquals(10, r.pace(PaceGroup.HIKE).trackCount)
            assertTrue(ms < 200, "$ms ms")
        }

    @Test
    fun `the file round-trips`() {
        val f = PaceFile(recorded = mapOf(3L to PaceGroup.RUN), other = setOf(4L))
        assertEquals(f, PaceFile.decodeOrNull(PaceFile.encode(f)))
    }
}
