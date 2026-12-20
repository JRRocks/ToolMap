package fr.toolmap.sketch

import android.app.Application
import androidx.lifecycle.viewModelScope
import fr.toolmap.core.geo.LonLat
import fr.toolmap.core.sketch.SketchFill
import fr.toolmap.core.sketch.SketchPalette
import fr.toolmap.core.sketch.SketchPath
import fr.toolmap.core.sketch.SketchScale
import fr.toolmap.core.sketch.SketchShape
import fr.toolmap.core.sketch.SketchStroke
import fr.toolmap.core.sketch.SketchStyle
import fr.toolmap.core.sketch.XY
import fr.toolmap.data.tracks.SketchRepository
import fr.toolmap.data.tracks.TrackDatabase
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
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Battery of P41 (2026-12-20) around the choice of a finished shape to change its pattern and colour (0.4.1227): edge
 * cases of [SketchViewModel.tapShape] and of the restyle, then long random sequences of gestures (fixed seed) checked
 * against the invariants of the selection.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class SketchSelectionTest {
    private lateinit var db: TrackDatabase
    private lateinit var repo: SketchRepository
    private val origin = XY.of(LonLat(5.95, 45.52))
    private val zoom = 15.0
    private val mpp = SketchScale.metersPerPixel(zoom)
    private val reach = 24 * mpp
    private val vms = mutableListOf<SketchViewModel>()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        db = TrackDatabase.inMemory(RuntimeEnvironment.getApplication())
        repo = SketchRepository(db)
    }

    @After
    fun tearDown() {
        runBlocking { vms.forEach { it.viewModelScope.coroutineContext.job.cancelAndJoin() } }
        Dispatchers.resetMain()
        db.close()
    }

    private fun newVm() = SketchViewModel(repo).also { vms += it }

    private fun px(
        x: Double,
        y: Double,
    ) = origin + XY(x * mpp, y * mpp)

    /** A triangle placed with Forme, then « Terminer ». */
    private fun SketchViewModel.triangle(
        dx: Double = 0.0,
        closed: Boolean = true,
    ) {
        setShapeClosed(closed)
        listOf(px(dx, 0.0), px(dx + 200, 0.0), px(dx + 100, 150.0)).forEach { tapShape(it, zoom, reach) }
        finishShape()
    }

    /** A saved sketch holding one zone in a colour the palette does not have, then opened in the Forme mode. */
    private fun openForeign(color: Int): SketchViewModel {
        val ring = listOf(px(0.0, 0.0), px(200.0, 0.0), px(200.0, 200.0), px(0.0, 200.0))
        val zone =
            SketchStroke(
                SketchStyle(color, 2.0, 2.0),
                SketchPath.through(ring, closed = true),
                SketchShape(true, SketchFill.TINT),
            )
        val id = runBlocking { repo.save(null, "Reçu", listOf(zone)) }
        val vm = newVm()
        vm.open(id)
        runBlocking { withTimeout(5_000) { vm.ui.first { it.active } } }
        vm.setMode(SketchMode.SHAPE)
        return vm
    }

    @Test
    fun `changing only the pattern of a chosen shape keeps its own colour, even one the palette lacks`() {
        // A colour from elsewhere (another version, a file): not one of the eight of the panel.
        val teal = 0xFF00897B.toInt()
        assertTrue(teal !in SketchPalette.COLORS)
        val vm = openForeign(teal)
        vm.setColor(0) // the panel was on red before the tap
        vm.tapShape(px(100.0, 100.0), zoom, reach)
        assertEquals(0, vm.ui.value.selected)
        vm.setFill(SketchFill.CROSS)
        val raw = vm.ui.value.strokes.single().raw
        assertEquals(SketchFill.CROSS, raw.shape?.fill)
        assertEquals(teal, raw.style.color, "the pattern changed, not the colour")
        vm.setShapeClosed(false)
        assertEquals(teal, vm.ui.value.strokes.single().raw.style.color, "Ligne / Zone does not change it either")
        vm.setShapeClosed(true)
        // A colour picked on purpose applies.
        vm.setColor(3)
        assertEquals(SketchPalette.COLORS[3], vm.ui.value.strokes.single().raw.style.color)
        // The next pattern keeps that colour.
        vm.setFill(SketchFill.DOTS)
        assertEquals(SketchPalette.COLORS[3], vm.ui.value.strokes.single().raw.style.color)
    }

    @Test
    fun `choosing another shape forgets the colour picked for the first one`() {
        val teal = 0xFF00897B.toInt()
        val vm = openForeign(teal)
        vm.triangle(dx = 600.0)
        vm.tapShape(px(700.0, 50.0), zoom, reach)
        assertEquals(1, vm.ui.value.selected)
        vm.setColor(5)
        vm.tapShape(px(100.0, 100.0), zoom, reach)
        assertEquals(0, vm.ui.value.selected)
        vm.setFill(SketchFill.WAVES)
        assertEquals(teal, vm.ui.value.strokes[0].raw.style.color, "the colour of the triangle does not follow")
        assertEquals(SketchPalette.COLORS[5], vm.ui.value.strokes[1].raw.style.color)
    }

    @Test
    fun `a chosen line of two points cannot become a zone, and stays as it was`() {
        val vm = newVm()
        vm.startNew("Croquis")
        vm.setMode(SketchMode.SHAPE)
        vm.setShapeClosed(false)
        listOf(px(0.0, 0.0), px(300.0, 0.0)).forEach { vm.tapShape(it, zoom, reach) }
        vm.finishShape()
        val before = vm.ui.value.strokes.single().raw
        vm.tapShape(px(150.0, 2.0), zoom, reach)
        assertEquals(0, vm.ui.value.selected)
        vm.setShapeClosed(true)
        assertNull(vm.ui.value.selected, "let go: a zone needs three points")
        assertEquals(before, vm.ui.value.strokes.single().raw)
    }

    @Test
    fun `a tap on the chosen shape lets it go, the next tap chooses it again, and no point is placed`() {
        val vm = newVm()
        vm.startNew("Croquis")
        vm.setMode(SketchMode.SHAPE)
        vm.triangle()
        val inside = px(100.0, 50.0)
        vm.tapShape(inside, zoom, reach)
        assertEquals(0, vm.ui.value.selected)
        vm.tapShape(inside, zoom, reach)
        assertNull(vm.ui.value.selected)
        vm.tapShape(inside, zoom, reach)
        assertEquals(0, vm.ui.value.selected)
        assertTrue(vm.ui.value.draft.isEmpty())
    }

    @Test
    fun `each restyle is one step to undo, and redo brings it back without a selection`() {
        val vm = newVm()
        vm.startNew("Croquis")
        vm.setMode(SketchMode.SHAPE)
        vm.triangle()
        vm.tapShape(px(100.0, 50.0), zoom, reach)
        val fills = listOf(SketchFill.DOTS, SketchFill.GRID, SketchFill.WAVES)
        fills.forEach(vm::setFill)
        // Setting the same pattern again is no step.
        vm.setFill(SketchFill.WAVES)
        assertEquals(SketchFill.WAVES, vm.ui.value.strokes.single().raw.shape?.fill)
        // Back through GRID and DOTS to the pattern the triangle was drawn with.
        for (expected in listOf(SketchFill.GRID, SketchFill.DOTS, SketchFill.HATCH)) {
            vm.undo()
            assertEquals(expected, vm.ui.value.strokes.single().raw.shape?.fill)
            assertNull(vm.ui.value.selected)
        }
        vm.redo()
        assertEquals(SketchFill.DOTS, vm.ui.value.strokes.single().raw.shape?.fill)
        assertNull(vm.ui.value.selected)
    }

    @Test
    fun `a chosen shape survives a save with its new pattern, and a chosen line saves without fill`() =
        runBlocking {
            val vm = newVm()
            vm.startNew("Croquis")
            vm.setMode(SketchMode.SHAPE)
            vm.triangle()
            vm.triangle(dx = 600.0, closed = false)
            vm.tapShape(px(100.0, 50.0), zoom, reach)
            vm.setFill(SketchFill.STRIPES)
            vm.tapShape(px(700.0, 1.0), zoom, reach)
            assertEquals(1, vm.ui.value.selected)
            vm.setFill(SketchFill.DOTS) // a line has no fill: kept for the panel only
            val done = CompletableDeferred<Long?>()
            vm.save { done.complete(it) }
            val id = assertNotNull(withTimeout(10_000) { done.await() })
            val back = assertNotNull(repo.load(id)).sketch.strokes
            assertEquals(SketchShape(true, SketchFill.STRIPES), back[0].shape)
            assertEquals(SketchShape(false, SketchFill.NONE), back[1].shape)
        }

    @Test
    fun `random gestures never leave a selection that points nowhere, or on a pen stroke, or beside a draft`() {
        val random = Random(1217)
        repeat(12) { run ->
            val vm = newVm()
            vm.startNew("Croquis $run")
            vm.setMode(SketchMode.SHAPE)
            repeat(250) { step ->
                when (random.nextInt(14)) {
                    0, 1, 2 -> {
                        vm.tapShape(px(random.nextDouble(-50.0, 900.0), random.nextDouble(-50.0, 400.0)), zoom, reach)
                    }

                    3 -> {
                        vm.finishShape()
                    }

                    4 -> {
                        vm.setFill(SketchFill.entries.random(random))
                    }

                    5 -> {
                        vm.setColor(random.nextInt(-2, SketchPalette.COLORS.size + 2))
                    }

                    6 -> {
                        vm.setShapeClosed(random.nextBoolean())
                    }

                    7 -> {
                        vm.undo()
                    }

                    8 -> {
                        vm.redo()
                    }

                    9 -> {
                        vm.setMode(SketchMode.entries.random(random)).also { vm.setMode(SketchMode.SHAPE) }
                    }

                    10 -> {
                        vm.triangle(dx = random.nextDouble(0.0, 700.0), closed = random.nextBoolean())
                    }

                    11 -> {
                        vm.beginErase()
                        vm.eraseAt(px(random.nextDouble(0.0, 900.0), random.nextDouble(0.0, 300.0)), 10 * mpp)
                        vm.endErase()
                    }

                    12 -> {
                        vm.addStroke(List(5) { px(random.nextDouble(0.0, 900.0), random.nextDouble(0.0, 300.0)) }, zoom)
                    }

                    else -> {
                        vm.commitShape()
                    }
                }
                val ui = vm.ui.value
                val where = "run $run, step $step"
                ui.selected?.let { index ->
                    assertTrue(index in ui.strokes.indices, "$where: selection $index of ${ui.strokes.size}")
                    assertNotNull(ui.strokes[index].raw.shape, "$where: a pen stroke is chosen")
                    assertTrue(ui.draft.isEmpty(), "$where: a draft beside a chosen shape")
                    assertEquals(ui.strokes[index], ui.selectedStroke)
                    // The panel shows the kind of the chosen shape.
                    assertEquals(ui.strokes[index].raw.shape!!.closed, ui.shapeClosed, "$where: Ligne / Zone")
                }
                for (s in ui.strokes) {
                    val shape = s.raw.shape ?: continue
                    if (shape.closed) {
                        assertTrue(
                            s.raw.points.size >= 3,
                            "$where: a zone of ${s.raw.points.size} points",
                        )
                    }
                    if (!shape.closed) assertEquals(SketchFill.NONE, shape.fill, "$where: a filled line")
                    assertTrue(s.raw.style.color in SketchPalette.COLORS, "$where: a colour out of the palette")
                }
                assertTrue(ui.colorIndex in SketchPalette.COLORS.indices)
            }
        }
    }
}
