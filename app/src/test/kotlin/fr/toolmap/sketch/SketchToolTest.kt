package fr.toolmap.sketch

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import com.sun.management.OperatingSystemMXBean
import fr.toolmap.core.geo.LonLat
import fr.toolmap.core.sketch.RawStroke
import fr.toolmap.core.sketch.Sketch
import fr.toolmap.core.sketch.SketchFill
import fr.toolmap.core.sketch.SketchPalette
import fr.toolmap.core.sketch.SketchPath
import fr.toolmap.core.sketch.SketchScale
import fr.toolmap.core.sketch.SketchShape
import fr.toolmap.core.sketch.SketchSmoothing
import fr.toolmap.core.sketch.SketchStroke
import fr.toolmap.core.sketch.SketchStyle
import fr.toolmap.core.sketch.XY
import fr.toolmap.data.tracks.SavedSketch
import fr.toolmap.data.tracks.SketchRepository
import fr.toolmap.data.tracks.TrackDatabase
import fr.toolmap.map.MapController
import fr.toolmap.ui.theme.ToolMapTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.lang.management.ManagementFactory
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The sketch tool of P28: the pen, the eraser, undo, « Enregistrer », the layer of the map and the two panels. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w412dp-h900dp")
class SketchToolTest {
    @get:Rule
    val rule = createComposeRule()

    private lateinit var db: TrackDatabase
    private lateinit var repo: SketchRepository
    private val origin = XY.of(LonLat(5.95, 45.52))
    private val zoom = 15.0
    private val mpp = SketchScale.metersPerPixel(zoom)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        db = TrackDatabase.inMemory(RuntimeEnvironment.getApplication())
        repo = SketchRepository(db)
    }

    private val vms = mutableListOf<SketchViewModel>()

    private fun newVm() = SketchViewModel(repo).also { vms += it }

    @After
    fun tearDown() {
        // The list of the sketches is read until the view model ends: it must end before the database closes. Cancelling
        // is not enough: a query already running on Room's thread goes on, so wait for it.
        runBlocking { vms.forEach { it.viewModelScope.coroutineContext.job.cancelAndJoin() } }
        Dispatchers.resetMain()
        db.close()
    }

    /** A straight line of [n] points, one pixel apart at [zoom], from [dy] pixels under the origin. */
    private fun line(
        n: Int = 101,
        dy: Double = 0.0,
    ) = (0 until n).map { origin + XY(it * mpp, dy * mpp) }

    @Test
    fun penUndoRedoAndSave() =
        runBlocking {
            val vm = newVm()
            vm.startNew("Croquis du 3 nov.")
            vm.addStroke(line(), zoom)
            vm.addStroke(line(dy = 40.0), zoom)
            assertEquals(2, vm.ui.value.strokes.size)
            // 6 px at zoom 15 in map meters, and a straight line smoothed into a single curve.
            assertEquals(6 * mpp, vm.ui.value.strokes[0].raw.style.widthMeters, 1e-9)
            assertEquals(1, vm.ui.value.strokes[0].smooth.curves.size)
            vm.undo()
            assertEquals(1, vm.ui.value.strokes.size)
            assertTrue(vm.ui.value.canRedo)
            vm.redo()
            assertEquals(2, vm.ui.value.strokes.size)
            val saved = vm.saveNow()
            assertFalse(vm.ui.value.active)
            val all = repo.sketches.first()
            assertEquals(listOf(saved), all.map { it.id })
            assertEquals("Croquis du 3 nov.", all[0].sketch.name)
            assertEquals(2, all[0].sketch.strokes.size)
        }

    @Test
    fun eraserCutsAStrokeAndAnEmptyGestureLeavesNoStep() {
        val vm = newVm()
        vm.startNew("Croquis")
        vm.addStroke(line(), zoom)
        // Erasing beside the stroke changes nothing, and adds nothing to undo past the stroke itself.
        vm.beginErase()
        vm.eraseAt(origin + XY(50 * mpp, 200 * mpp), 16 * mpp)
        vm.endErase()
        vm.undo()
        assertEquals(0, vm.ui.value.strokes.size)
        vm.redo()
        // Erasing its middle leaves two pieces, put back together by one undo.
        vm.beginErase()
        vm.eraseAt(origin + XY(50 * mpp, 0.0), 16 * mpp)
        vm.endErase()
        assertEquals(2, vm.ui.value.strokes.size)
        vm.undo()
        assertEquals(1, vm.ui.value.strokes.size)
    }

    @Test
    fun reopenedSketchLeftEmptyIsDeleted() =
        runBlocking {
            val vm = newVm()
            vm.startNew("Croquis")
            vm.addStroke(line(), zoom)
            val id = vm.saveNow()!!
            vm.open(id)
            withTimeout(5_000) { vm.ui.first { it.active } }
            assertEquals(1, vm.ui.value.strokes.size)
            assertEquals(id, vm.ui.value.editingId)
            vm.beginErase()
            for (i in 0..100 step 5) vm.eraseAt(origin + XY(i * mpp, 0.0), 16 * mpp)
            vm.endErase()
            assertEquals(0, vm.ui.value.strokes.size)
            val after = vm.saveNow()
            assertNull(after)
            assertTrue(repo.sketches.first().isEmpty())
        }

    /**
     * « Enregistrer », waited for at most 5 s. The save usually answers in a few milliseconds; it once missed the 5 s
     * (2026-11-14, local check) and could not be made to again, even under load. If it happens again, the failure says
     * what the JVM did meanwhile: whether it ran (CPU time), collected (GC time) or stood still, and where each thread was.
     */
    private suspend fun SketchViewModel.saveNow(): Long? {
        val done = CompletableDeferred<Long?>()
        val before = JvmClock.now()
        save { done.complete(it) }
        withTimeoutOrNull(5_000) { done.await() }
        if (!done.isCompleted) {
            throw AssertionError(
                "The save did not answer within 5 s: ${JvmClock.now().since(before)}",
            )
        }
        return done.await()
    }

    /** Wall, GC and process CPU times at one moment, to tell a busy, collecting or frozen JVM apart. */
    private class JvmClock(
        val wallNanos: Long,
        val gcMillis: Long,
        val cpuNanos: Long,
    ) {
        fun since(start: JvmClock): String {
            val runtime = Runtime.getRuntime()
            val threads =
                ManagementFactory.getThreadMXBean().dumpAllThreads(true, true).joinToString("") { it.toString() }
            val waitedMs = (wallNanos - start.wallNanos) / 1_000_000
            val cpuMs = (cpuNanos - start.cpuNanos) / 1_000_000
            val usedMb = (runtime.totalMemory() - runtime.freeMemory()) shr 20
            return "waited $waitedMs ms; GC ${gcMillis - start.gcMillis} ms; " +
                "process CPU $cpuMs ms on ${runtime.availableProcessors()} cores; " +
                "heap $usedMb of ${runtime.maxMemory() shr 20} MB\n" + threads
        }

        companion object {
            fun now() =
                JvmClock(
                    System.nanoTime(),
                    ManagementFactory.getGarbageCollectorMXBeans().sumOf { it.collectionTime.coerceAtLeast(0) },
                    (ManagementFactory.getOperatingSystemMXBean() as? OperatingSystemMXBean)?.processCpuTime ?: 0,
                )
        }
    }

    private fun saved(
        id: Long,
        widthMeters: Double,
        visible: Boolean = true,
        dot: Boolean = false,
    ): SavedSketch {
        val path = if (dot) SketchPath(origin) else SketchPath.parse("M ${origin.x} ${origin.y} l 100 0")
        val stroke = SketchStroke(SketchStyle(0xFFE53935.toInt(), widthMeters, 1.0), path)
        return SavedSketch(id, visible, 0, 0, Sketch("Croquis $id", listOf(stroke)))
    }

    @Test
    fun mapLayerLeavesOutHiddenEditedAndTooThinSketches() {
        val sketches =
            listOf(
                saved(1, widthMeters = 6 * mpp),
                saved(2, widthMeters = 6 * mpp, visible = false),
                saved(3, widthMeters = 6 * mpp, dot = true),
                saved(4, widthMeters = 6 * mpp),
            )
        val json = JSONObject(SketchLayers.geoJson(sketches, zoom, skipId = 4))
        val features = json.getJSONArray("features")
        assertEquals(2, features.length())
        val line = features.getJSONObject(0)
        assertEquals("LineString", line.getJSONObject("geometry").getString("type"))
        assertEquals("#E53935", line.getJSONObject("properties").getString("color"))
        // 6 px at zoom 15: w0 × 2^15.
        assertEquals(6.0, line.getJSONObject("properties").getDouble("w0") * Math.pow(2.0, zoom), 1e-6)
        assertEquals("Point", features.getJSONObject(1).getJSONObject("geometry").getString("type"))
        // Three levels out, 6 px become 0.75 px: hidden.
        assertEquals(0, JSONObject(SketchLayers.geoJson(sketches, zoom - 3, null)).getJSONArray("features").length())
        // While a print is framed they stay, at least 1.5 px wide.
        val framed =
            JSONObject(
                SketchLayers.geoJson(sketches, zoom - 3, null, minPixels = 1.5),
            ).getJSONArray("features")
        assertEquals(3, framed.length())
        assertEquals(1.5, framed.getJSONObject(0).getJSONObject("properties").getDouble("min"), 1e-9)
    }

    @Test
    fun shapesArePlacedPointByPointClosedOnTheFirstPointAndSaved() =
        runBlocking {
            val vm = newVm()
            vm.startNew("Croquis")
            vm.setMode(SketchMode.SHAPE)
            val corners = listOf(origin, origin + XY(200 * mpp, 0.0), origin + XY(100 * mpp, 150 * mpp))
            corners.forEach { vm.addShapePoint(it, zoom, reach = 24 * mpp) }
            assertEquals(corners, vm.ui.value.draft)
            assertTrue(vm.ui.value.draftComplete)
            // One step back takes the last point off, and it comes back.
            vm.undo()
            assertEquals(2, vm.ui.value.draft.size)
            vm.redo()
            // A tap beside the first point closes the zone, in the colour and pattern chosen.
            vm.addShapePoint(origin + XY(10 * mpp, 5 * mpp), zoom, reach = 24 * mpp)
            val zone = vm.ui.value.strokes.single()
            assertEquals(SketchShape(closed = true, fill = SketchFill.HATCH), zone.raw.shape)
            assertEquals(corners, zone.raw.points)
            assertEquals(6 * mpp, zone.raw.style.widthMeters, 1e-9)
            assertTrue(vm.ui.value.draft.isEmpty())
            // A line of two points is kept when the mode changes; one of a single point is dropped.
            vm.setShapeClosed(false)
            vm.addShapePoint(origin + XY(0.0, 300 * mpp), zoom)
            vm.addShapePoint(origin + XY(300 * mpp, 300 * mpp), zoom)
            vm.setMode(SketchMode.HAND)
            assertEquals(SketchShape(closed = false), vm.ui.value.strokes.last().raw.shape)
            vm.setMode(SketchMode.SHAPE)
            vm.addShapePoint(origin + XY(0.0, 500 * mpp), zoom)
            vm.setMode(SketchMode.PEN)
            assertEquals(2, vm.ui.value.strokes.size)
            assertTrue(vm.ui.value.draft.isEmpty())
            // The eraser takes a shape it touches as a whole.
            vm.beginErase()
            vm.eraseAt(origin + XY(100 * mpp, 0.0), 8 * mpp)
            vm.endErase()
            assertEquals(listOf(false), vm.ui.value.strokes.map { it.raw.shape?.closed })
            vm.undo()
            val id = vm.saveNow()!!
            val back = repo.load(id)!!.sketch.strokes
            assertEquals(listOf(true, false), back.map { it.shape?.closed })
            assertEquals(SketchFill.HATCH, back[0].shape?.fill)
        }

    @Test
    fun aZoneConvertedFromARouteTakesEveryPatternAndColourAgain() =
        runBlocking {
            // « Convertir en croquis » of a route: a closed zone of many vertices, tinted.
            val ring =
                (0 until 720).map { i ->
                    val a = Math.toRadians(i / 2.0)
                    (origin + XY(400 * mpp * kotlin.math.cos(a), 400 * mpp * kotlin.math.sin(a))).toLonLat()
                }
            val zone = fr.toolmap.core.sketch.SketchFromLine.zone(ring, 0xFF1565C0.toInt())!!
            val id = repo.save(null, "Itinéraire", listOf(zone))
            for (fill in SketchFill.entries) {
                val vm = newVm()
                vm.open(id)
                withTimeout(5_000) { vm.ui.first { it.active } }
                vm.setMode(SketchMode.SHAPE)
                val inside = origin + XY(10 * mpp, 10 * mpp)
                vm.tapShape(inside, zoom, reach = 24 * mpp)
                assertEquals(0, vm.ui.value.selected)
                assertTrue(vm.ui.value.draft.isEmpty(), "a tap on a finished zone places no point")
                vm.setFill(fill)
                vm.setColor(fill.ordinal % SketchPalette.COLORS.size)
                val edited = vm.ui.value.strokes.single().raw
                assertEquals(SketchShape(closed = true, fill = fill), edited.shape)
                assertEquals(SketchPalette.COLORS[fill.ordinal % SketchPalette.COLORS.size], edited.style.color)
                // « Terminer » lets the zone go; « Enregistrer » keeps the pattern.
                vm.finishShape()
                assertNull(vm.ui.value.selected)
                assertEquals(id, vm.saveNow())
                val back = repo.load(id)!!
                assertEquals(SketchShape(closed = true, fill = fill), back.sketch.strokes.single().shape)
                val props =
                    JSONObject(SketchLayers.geoJson(listOf(back), zoom, null))
                        .getJSONArray("features")
                        .getJSONObject(0)
                        .getJSONObject("properties")
                if (fill == SketchFill.NONE) {
                    assertFalse(props.has("fill"))
                } else {
                    assertEquals(fill.code, props.getString("fill"))
                    assertEquals(fill.patterned, props.has("pattern"))
                }
            }
        }

    @Test
    fun aChosenShapeChangesInOneStepAndATapBesideLetsItGo() {
        val vm = newVm()
        vm.startNew("Croquis")
        vm.setMode(SketchMode.SHAPE)
        val corners = listOf(origin, origin + XY(200 * mpp, 0.0), origin + XY(100 * mpp, 150 * mpp))
        corners.forEach { vm.tapShape(it, zoom, reach = 24 * mpp) }
        vm.finishShape()
        assertEquals(SketchFill.HATCH, vm.ui.value.strokes.single().raw.shape?.fill)
        vm.setFill(SketchFill.DOTS)
        vm.tapShape(origin + XY(100 * mpp, 50 * mpp), zoom, reach = 24 * mpp)
        assertEquals(0, vm.ui.value.selected)
        assertEquals(SketchFill.HATCH, vm.ui.value.fill, "the panel shows the pattern of the chosen zone")
        vm.setFill(SketchFill.WAVES)
        assertEquals(SketchFill.WAVES, vm.ui.value.strokes.single().raw.shape?.fill)
        vm.undo()
        assertEquals(SketchFill.HATCH, vm.ui.value.strokes.single().raw.shape?.fill)
        assertNull(vm.ui.value.selected)
        // A tap beside a chosen zone lets it go without placing a point; the next one places a point.
        vm.tapShape(origin + XY(100 * mpp, 50 * mpp), zoom, reach = 24 * mpp)
        vm.tapShape(origin + XY(0.0, 800 * mpp), zoom, reach = 24 * mpp)
        assertNull(vm.ui.value.selected)
        assertTrue(vm.ui.value.draft.isEmpty())
        vm.tapShape(origin + XY(0.0, 800 * mpp), zoom, reach = 24 * mpp)
        assertEquals(1, vm.ui.value.draft.size)
    }

    @Test
    fun mapLayerFillsAZoneUnderItsOutline() {
        val corners = listOf(origin, origin + XY(200 * mpp, 0.0), origin + XY(100 * mpp, 150 * mpp))
        val style = SketchStyle(SketchPalette.COLORS[0], 6 * mpp, 6 * mpp)
        val hatched = RawStroke(style, corners, SketchShape(true, SketchFill.HATCH)).smoothed()
        val tinted = RawStroke(style, corners, SketchShape(true, SketchFill.TINT)).smoothed()
        val line = RawStroke(style, corners, SketchShape(false)).smoothed()
        val sketch = SavedSketch(1, true, 0, 0, Sketch("Zones", listOf(hatched, tinted, line)))
        val features = JSONObject(SketchLayers.geoJson(listOf(sketch), zoom, null)).getJSONArray("features")
        val kinds =
            (0 until features.length()).map {
                features.getJSONObject(it).getJSONObject("geometry").getString("type")
            }
        assertEquals(listOf("Polygon", "LineString", "Polygon", "LineString", "LineString"), kinds)
        val fill = features.getJSONObject(0).getJSONObject("properties")
        assertEquals("hatch", fill.getString("fill"))
        assertEquals(SketchPatterns.id(SketchFill.HATCH, SketchPalette.COLORS[0]), fill.getString("pattern"))
        assertFalse(features.getJSONObject(2).getJSONObject("properties").has("pattern"))
        val ring = features.getJSONObject(0).getJSONObject("geometry").getJSONArray("coordinates").getJSONArray(0)
        assertEquals(ring.getJSONArray(0).toString(), ring.getJSONArray(ring.length() - 1).toString())
    }

    @Test
    fun shapeTierShowsLineOrZonePatternsAndTheNameOfAKnownCombination() {
        val vm = newVm()
        vm.startNew("Croquis du 4 nov.")
        vm.setMode(SketchMode.SHAPE)
        val controller = MapController(RuntimeEnvironment.getApplication())
        rule.setContent {
            ToolMapTheme {
                val ui by vm.ui.collectAsState()
                SketchTool(ui = ui, vm = vm, controller = controller, onSaved = {})
            }
        }
        rule.onNodeWithText("Forme").assertIsDisplayed()
        rule.onNodeWithText("Motif").assertIsDisplayed()
        rule.onNodeWithText("Hachures rouges : Interdit").assertIsDisplayed()
        rule.onNodeWithContentDescription("Hachures").assertIsSelected()
        rule.onNodeWithText("Ajouter ici").assertIsDisplayed()
        rule.onNodeWithText("Terminer").assertIsDisplayed()
        rule.onNodeWithContentDescription("Points").performClick()
        assertEquals(SketchFill.DOTS, vm.ui.value.fill)
        rule.onNodeWithContentDescription("orange").performClick()
        rule.onNodeWithText("Points orange").assertIsDisplayed()
        vm.addShapePoint(origin, zoom)
        rule.onNodeWithText("2 traits", substring = true).assertDoesNotExist()
        rule.onNodeWithText("1 forme en cours").assertIsDisplayed()
        rule.onNodeWithText("Ligne").performClick()
        assertFalse(vm.ui.value.shapeClosed)
        rule.onAllNodesWithText("Motif").assertCountEquals(0)
        rule.onNodeWithText("Lissage moyen").assertDoesNotExist()
    }

    @Test
    fun spaceListsSketchesAndCreatesOne() {
        var created = false
        rule.setContent {
            ToolMapTheme {
                SketchSpacePanel(
                    rows = listOf(SketchRow(saved(7, 6 * mpp), hiddenHere = true, visibleFromZoom = 13)),
                    onBack = {},
                    onHelp = {},
                    onNew = { created = true },
                    onOpen = {},
                    onShow = { _, _ -> },
                    onRename = { _, _ -> },
                    onDelete = {},
                    maxHeight = 700.dp,
                )
            }
        }
        rule.onNodeWithText("Croquis 7").assertExists()
        rule.onNodeWithText("1 trait", substring = true).assertExists()
        rule.onNodeWithText("visible dès le zoom 13", substring = true).assertExists()
        rule.onNodeWithText("1 croquis · aucun affiché à ce zoom").assertExists()
        rule.onNodeWithText("Nouveau croquis").performClick()
        assertTrue(created)
    }

    @Test
    fun toolShowsBandAndTwoTiers() {
        val vm = newVm()
        vm.startNew("Croquis du 3 nov.")
        val controller = MapController(RuntimeEnvironment.getApplication())
        rule.setContent {
            ToolMapTheme {
                val ui by vm.ui.collectAsState()
                SketchTool(ui = ui, vm = vm, controller = controller, onSaved = {})
            }
        }
        rule.onNodeWithText("Croquis du 3 nov.").assertExists()
        rule.onNodeWithText("aucun trait").assertExists()
        rule.onNodeWithText("Enregistrer").assertExists()
        rule.onNodeWithText("6 px").assertExists()
        rule.onNodeWithText("Lissage moyen").assertExists()
        rule.onNodeWithText("Main").assertExists()
        rule.onNodeWithText("Stylo").performClick()
        assertEquals(SketchMode.PEN, vm.ui.value.mode)
        rule.onNodeWithContentDescription("bleu").performClick()
        assertEquals(4, vm.ui.value.colorIndex)
        rule.onNodeWithContentDescription("bleu").assertIsSelected()
        rule.onNodeWithText("Lissage moyen").performClick()
        rule.onNodeWithText("Lissage fort").performClick()
        assertEquals(SketchSmoothing.HIGH, vm.ui.value.smoothing)
        // The eraser has its own tier (variant A of p28-gomme.html): its size, the pen's settings hidden under it.
        rule.onNodeWithText("Gomme").performClick()
        rule.onNodeWithText("Taille de la gomme").assertIsDisplayed()
        rule.onNodeWithText("32 px").assertIsDisplayed()
        rule.onAllNodesWithText("Lissage fort").assertCountEquals(0)
        rule.onNodeWithContentDescription("Taille de la gomme").performSemanticsAction(SemanticsActions.SetProgress) {
            it(64f)
        }
        assertEquals(64, vm.ui.value.eraserPx)
        rule.onNodeWithText("Stylo").performClick()
        rule.onNodeWithText("Lissage fort").assertIsDisplayed()
    }
}
