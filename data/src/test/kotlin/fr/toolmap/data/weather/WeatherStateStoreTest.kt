package fr.toolmap.data.weather

import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.weather.WeatherSnapshot
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WeatherStateStoreTest {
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

    private val file: File get() = File(temp.root, "barometer/state.json")

    private val snapshot =
        WeatherSnapshot(
            seaLevelHpa = 1012.437,
            varianceHpa2 = 0.0123,
            filterMillis = 1_782_900_000_000L,
            rejections = 1,
            lastReferenceMillis = mapOf("REST" to 1_782_899_880_000L, "GPS_MSL" to 1_782_899_000_000L),
            state = 1,
            restAltitudeMeters = 1412.5,
            restSinceMillis = 1_782_890_000_000L,
            lastMeasureMillis = 1_782_900_000_000L,
            lastMeasureHpa = 862.31,
            lastPointMillis = 1_782_900_000_000L,
            alertArmed = false,
            lastAlertMinute = 29_715_000L,
        )

    @Test
    fun `no file means no state, and a state written is read back as it was`() {
        val store = WeatherStateStore(file)
        assertNull(store.load())
        store.save(snapshot)
        assertEquals(snapshot, WeatherStateStore(file).load())
        store.save(snapshot.copy(seaLevelHpa = 1011.9))
        assertEquals(1011.9, WeatherStateStore(file).load()?.seaLevelHpa)
        assertEquals(listOf("state.json"), file.parentFile!!.list()!!.toList(), "no temporary file left")
        assertTrue(problems.isEmpty())
    }

    @Test
    fun `a damaged file is logged and the barometer starts afresh`() {
        file.parentFile!!.mkdirs()
        file.writeText("{\"seaLevelHpa\": 1012.4, \"varianceHpa2\": ")
        assertNull(WeatherStateStore(file).load())
        assertEquals("weather.state.decode", problems.single().where)
    }

    @Test
    fun `a write that fails is logged, and the next one writes again`() {
        val store = WeatherStateStore(file)
        // A folder in the way of the file: the write fails.
        File(file, "in the way").apply {
            parentFile!!.mkdirs()
            writeText("x")
        }
        store.save(snapshot)
        assertEquals("weather.state.write", problems.single().where)
        assertTrue(problems.single().expected)
        assertFalse(file.parentFile!!.list()!!.any { it.endsWith(".tmp") }, "no temporary file left")
        file.deleteRecursively()
        store.save(snapshot)
        assertEquals(snapshot, store.load())
    }
}
