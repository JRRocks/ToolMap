package fr.toolmap.data.weather

import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.weather.PressureHistory
import fr.toolmap.core.weather.PressureHistoryCodec
import fr.toolmap.core.weather.PressurePoint
import fr.toolmap.core.weather.WeatherState
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PressureHistoryStoreTest {
    @get:Rule
    val temp = TemporaryFolder()

    private val previousSink = Problems.sink
    private val problems = mutableListOf<Problem>()

    @Before
    fun setUp() {
        Problems.sink = Problems.Sink { synchronized(problems) { problems.add(it) } }
    }

    @After
    fun tearDown() {
        Problems.sink = previousSink
    }

    private val file: File get() = File(temp.root, "barometer/history.bin")

    /** Pressures in eighths of a hectopascal: the same once written at 0.1 Pa and read back. */
    private fun point(minute: Long) = PressurePoint(minute, 1013.0 - (minute % 64) * 0.125, 850.0, WeatherState.REST)

    /** Writes [points] one by one, as the service does, keeping the history in memory as [PressureHistory] does. */
    private fun PressureHistoryStore.writeEach(
        history: PressureHistory,
        points: List<PressurePoint>,
    ) {
        points.forEach {
            history.add(it)
            write(history.points)
        }
    }

    private fun onDisk() = PressureHistoryCodec.decode(file.readBytes())

    @Test
    fun `no file gives no point, and the first write makes it`() {
        val store = PressureHistoryStore(file)
        assertTrue(store.load().isEmpty())
        store.writeEach(PressureHistory(), listOf(point(1_000)))
        assertEquals(listOf(point(1_000)), onDisk().points)
        assertTrue(problems.isEmpty())
    }

    @Test
    fun `points written one by one are read back, and appended to the end of the file`() {
        val store = PressureHistoryStore(file)
        store.load()
        val history = PressureHistory()
        store.writeEach(history, (0 until 20).map { point(1_000L + it * 5) })
        val again = PressureHistoryStore(file)
        assertEquals(history.points, again.load())
        val sizeBefore = file.length()
        again.writeEach(PressureHistory(history.points), listOf(point(1_100)))
        assertEquals(sizeBefore + PressureHistoryCodec.POINT_SIZE, file.length(), "one point appended, nothing else")
        assertEquals(21, onDisk().points.size)
    }

    @Test
    fun `a point cut by the phone stopping is left out and the next write repairs the file`() {
        val history = PressureHistory()
        PressureHistoryStore(file).writeEach(history, (0 until 3).map { point(2_000L + it * 10) })
        file.appendBytes(PressureHistoryCodec.encode(point(2_030)).copyOf(7))
        val store = PressureHistoryStore(file)
        assertEquals(history.points, store.load())
        assertEquals("weather.history.read", problems.single().where)
        assertTrue(problems.single().expected)
        store.writeEach(history, listOf(point(2_040)))
        val decoded = onDisk()
        assertEquals(0, decoded.ignoredBytes)
        assertEquals(history.points, decoded.points)
    }

    @Test
    fun `the file is written again with the last 72 hours once it spans twice as long`() {
        val keep = PressureHistory.KEEP_MINUTES
        val store = PressureHistoryStore(file)
        store.load()
        val history = PressureHistory()
        val hourly = (0..(2 * keep / 60 + 10)).map { point(10_000L + it * 60) }
        var longest = 0L
        hourly.forEach {
            store.writeEach(history, listOf(it))
            val points = onDisk().points
            longest = maxOf(longest, points.last().minute - points.first().minute)
        }
        assertTrue(longest <= 2 * keep, "the file never spans more than twice 72 h: $longest min")
        val points = onDisk().points
        assertTrue(points.last().minute - points.first().minute < 2 * keep)
        assertEquals(history.points, points.takeLast(history.points.size))
        assertEquals(listOf("history.bin"), file.parentFile!!.list()!!.toList(), "no temporary file left")
    }

    @Test
    fun `a file of another kind is logged, and replaced at the next write`() {
        file.parentFile!!.mkdirs()
        file.writeText("not a history at all")
        val store = PressureHistoryStore(file)
        assertTrue(store.load().isEmpty())
        assertEquals("weather.history.read", problems.single().where)
        assertTrue(problems.single().expected)
        store.writeEach(PressureHistory(), listOf(point(3_000)))
        assertEquals(listOf(point(3_000)), onDisk().points)
    }

    @Test
    fun `a file removed meanwhile is made again whole, never without its header`() {
        val store = PressureHistoryStore(file)
        store.load()
        val history = PressureHistory()
        store.writeEach(history, listOf(point(4_000), point(4_005)))
        file.delete()
        store.writeEach(history, listOf(point(4_010)))
        assertEquals(history.points, onDisk().points)
    }

    @Test
    fun `a history put in place of the file replaces it whole, and the next points go to its end`() {
        val store = PressureHistoryStore(file)
        store.load()
        store.writeEach(PressureHistory(), (0 until 10).map { point(6_000L + it * 5) })
        // The testing tools (P41.3.7): another history, older than the one of the file.
        val other = PressureHistory((0 until 4).map { point(1_000L + it * 10) })
        store.replace(other.points)
        assertEquals(other.points, onDisk().points)
        val sizeBefore = file.length()
        store.writeEach(other, listOf(point(1_040)))
        assertEquals(sizeBefore + PressureHistoryCodec.POINT_SIZE, file.length(), "one point appended, nothing else")
        assertEquals(other.points, PressureHistoryStore(file).load())
        // An empty history leaves a file without points, and the next point starts it again.
        store.replace(emptyList())
        assertTrue(onDisk().points.isEmpty())
        assertTrue(PressureHistoryStore(file).load().isEmpty())
        store.writeEach(PressureHistory(), listOf(point(7_000)))
        assertEquals(listOf(point(7_000)), onDisk().points)
        assertTrue(problems.isEmpty(), "$problems")
    }

    @Test
    fun `a write that fails is logged and the next one writes the whole history`() {
        val store = PressureHistoryStore(file)
        store.load()
        val history = PressureHistory()
        store.writeEach(history, listOf(point(5_000)))
        // A folder where the file should be: the write fails.
        file.delete()
        file.mkdirs()
        store.writeEach(history, listOf(point(5_005)))
        assertEquals("weather.history.write", problems.single().where)
        assertTrue(problems.single().expected)
        file.delete()
        store.writeEach(history, listOf(point(5_010)))
        assertEquals(history.points, onDisk().points)
    }
}
