package fr.toolmap.relief

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import fr.toolmap.core.relief.ReliefSampler
import fr.toolmap.data.relief.ReliefTiles
import fr.toolmap.data.relief.SunParam
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.tracks.TrackDatabase
import fr.toolmap.data.tracks.TrackRepository
import fr.toolmap.map.LocationMode
import fr.toolmap.map.MapBottomBar
import fr.toolmap.ui.theme.ToolMapTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sinh
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The « Soleil et vue » tool (P41.4.5, P41.5.3) on a synthetic valley running south-west to north-east, like the one of
 * Chamonix: what the map is given in each tab, the sheet of a point, the view and the line of sight. The renders of the
 * panels, for the comparison with the validated previews where no emulator is at hand, are made on request:
 * `./gradlew :app:testDebugUnitTest --tests '*ReliefToolTest*' -Ptoolmap.renders=<folder>`.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w360dp-h760dp-xxhdpi")
class ReliefToolTest {
    @get:Rule
    val rule = createComposeRule()

    private lateinit var db: TrackDatabase
    private lateinit var vm: ReliefViewModel
    private lateinit var settings: SettingsStore
    private lateinit var tiles: ReliefTiles
    private var zone: TimeZone = TimeZone.getDefault()
    private var locale: Locale = Locale.getDefault()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Paris"))
        Locale.setDefault(Locale.FRANCE)
        db = TrackDatabase.inMemory(RuntimeEnvironment.getApplication())
        settings = SettingsStore(File(RuntimeEnvironment.getApplication().filesDir, "settings.json").apply { delete() })
        tiles = ReliefTiles(encode = { _, _ -> ByteArray(0) })
        vm =
            ReliefViewModel(
                Valley,
                tiles,
                TrackRepository(db),
                settings,
            )
    }

    @After
    fun tearDown() {
        vm.close()
        Dispatchers.resetMain()
        TimeZone.setDefault(zone)
        Locale.setDefault(locale)
        db.close()
    }

    /** The tool on the valley floor, 8 December 2026 at 10:30, the sheet computed. */
    private fun openAtChamonix() {
        vm.open(ReliefOrigin(LAT, LON))
        // « Enregistrer une zone » now offers « Altitudes (soleil, vue) » checked (spec § 9).
        assertTrue(settings.settings.value.maps.reliefUsed)
        val today = vm.ui.value.date
        vm.shiftDay(
            java.time.temporal.ChronoUnit.DAYS
                .between(today, LocalDate.of(2026, 12, 8)),
        )
        vm.drag(10 * 60 + 30)
        vm.release()
        waitFor { vm.ui.value.sheet?.sheet != null }
    }

    @Test
    fun sunTabDrawsTheShadowOfTheTimeChosen() {
        openAtChamonix()
        val ui = vm.ui.value
        assertEquals(ReliefTab.SUN, ui.tab)
        assertEquals(630, ui.minute)
        val overlay = vm.overlay.value
        val template = assertNotNull(overlay.shadowTemplate)
        assertTrue(template.startsWith("https://tiles.toolmap.local/relief-shadow/{z}/{x}/{y}?sun="))
        assertNull(overlay.viewTemplate)
        assertTrue("\"kind\":\"pin\"" in overlay.marksGeoJson.orEmpty())
        // Dragging keeps the shadow; letting go changes it.
        vm.drag(14 * 60)
        assertEquals(template, vm.overlay.value.shadowTemplate)
        vm.release()
        assertTrue(template != vm.overlay.value.shadowTemplate)
        // At night the map is greyed and nothing is computed.
        vm.drag(22 * 60)
        vm.release()
        assertNull(vm.overlay.value.shadowTemplate)
        assertTrue(vm.overlay.value.night)
    }

    @Test
    fun missingElevationsAreSaidForTheTilesShownOnly() {
        // Essai du 2026-12-13: « Altitudes manquantes ici » stayed after « Maintenant », another day, another tab.
        openAtChamonix()
        assertTrue(!vm.ui.value.missing)
        val sun = assertNotNull(SunParam.parse(vm.overlay.value.shadowTemplate!!.substringAfter("sun=")))
        tiles.shadow(13, 4252, 2930, sun, ReliefSampler { _, _, _ -> null })
        waitFor { vm.ui.value.missing }
        vm.shiftDay(1)
        assertTrue(!vm.ui.value.missing)
        // The marks of the map name their image.
        assertTrue("\"img\":\"tm-relief-pin\"" in vm.overlay.value.marksGeoJson.orEmpty())
        vm.setTab(ReliefTab.VIEW)
        assertTrue("\"img\":\"tm-relief-eye\"" in vm.overlay.value.marksGeoJson.orEmpty())
        assertTrue("\"kind\":\"radius\"" in vm.overlay.value.radiusGeoJson.orEmpty())
        org.json.JSONObject(vm.overlay.value.radiusGeoJson!!)
        org.json.JSONObject(vm.overlay.value.marksGeoJson!!)
    }

    @Test
    fun theTouchedPointStaysPinnedAndBecomesTheEyeAndA() {
        // Choices of 2026-12-14: the pin stays with the sheet closed; the point touched is also the eye and A.
        openAtChamonix()
        vm.closeSheet()
        assertTrue("\"kind\":\"pin\"" in vm.overlay.value.marksGeoJson.orEmpty())
        val lat = LAT + 0.01
        val lon = LON + 0.01
        vm.touch(lat, lon)
        assertEquals(lat, vm.ui.value.origin.lat)
        assertEquals(lat, vm.ui.value.line.a?.lat)
        assertEquals(lat, vm.ui.value.sheet?.lat)
        vm.closeSheet()
        assertTrue("[$lon,$lat]" in vm.overlay.value.marksGeoJson.orEmpty().replace(" ", ""))
        vm.setTab(ReliefTab.VIEW)
        assertTrue("\"kind\":\"pin\"" !in vm.overlay.value.marksGeoJson.orEmpty())
        assertTrue("[$lon,$lat]" in vm.overlay.value.marksGeoJson.orEmpty().replace(" ", ""))
        // Folded, then a tab chosen: the panel opens again; the map keeps its marks while folded.
        vm.fold(true)
        assertTrue(vm.ui.value.folded)
        assertTrue("tm-relief-eye" in vm.overlay.value.marksGeoJson.orEmpty())
        vm.setTab(ReliefTab.LINE)
        assertTrue(!vm.ui.value.folded)
    }

    @Test
    fun sheetSaysTheSunBehindTheRidges() {
        openAtChamonix()
        val sheet = assertNotNull(vm.ui.value.sheet?.sheet)
        val first = assertNotNull(sheet.firstSunMs)
        val last = assertNotNull(sheet.lastSunMs)
        val day = sheet.day
        // The south-east ridge hides the morning; the sun sets down the valley, in the south-west.
        assertTrue(first > day.sunrise!! + 60 * 60_000L)
        assertTrue(last <= day.sunset!! && last > day.sunset!! - 30 * 60_000L)
        // Another day keeps the horizon and recomputes the sun.
        val horizon = vm.ui.value.sheet?.horizon
        vm.shiftDay(1)
        waitFor { vm.ui.value.sheet?.sheet?.day?.noon != day.noon }
        assertTrue(horizon === vm.ui.value.sheet?.horizon)
    }

    @Test
    fun viewAndLineOfSight() {
        openAtChamonix()
        vm.setTab(ReliefTab.VIEW)
        assertNull(vm.ui.value.sheet)
        waitFor { vm.ui.value.view.share != null }
        val share = vm.ui.value.view.share!!
        assertTrue(share in 0.05..0.95, "share $share")
        assertTrue(vm.overlay.value.viewTemplate!!.contains("radius=5000"))
        assertNull(vm.overlay.value.shadowTemplate)
        vm.setTab(ReliefTab.LINE)
        // Along the valley floor, B is seen; across the ridge, it is not.
        vm.aimB(LAT + 0.02, LON + 0.03)
        waitFor { vm.ui.value.line.result != null && !vm.ui.value.line.computing }
        assertTrue(vm.ui.value.line.result!!.visible)
        vm.aimB(LAT - 0.05, LON + 0.05)
        waitFor { !vm.ui.value.line.computing && vm.ui.value.line.b?.lat == LAT - 0.05 }
        assertTrue(!vm.ui.value.line.result!!.visible)
        // The map is published just after the state, on the computing thread here (Main is unconfined in this test):
        // on a loaded machine the overlay could still be the one of the first B (version d'essai, 0.4.1216).
        waitFor { "\"kind\":\"ab-hidden\"" in vm.overlay.value.marksGeoJson.orEmpty() }
        assertTrue("\"kind\":\"ab\"" in vm.overlay.value.marksGeoJson.orEmpty())
        // The obstacle on the map, as in aperçu 14.
        assertTrue("\"img\":\"tm-relief-obstacle\"" in vm.overlay.value.marksGeoJson.orEmpty())
        // Seen up to the obstacle, hidden after it (red, dashed).
        assertTrue("\"kind\":\"ab\"" in vm.overlay.value.marksGeoJson.orEmpty())
        assertTrue("\"kind\":\"ab-hidden\"" in vm.overlay.value.marksGeoJson.orEmpty())
    }

    @Test
    fun renders() {
        val out = folder()
        openAtChamonix()
        vm.closeSheet()
        render(out, "relief-sun")
        vm.fold(true)
        render(out, "relief-sun-reduit")
        vm.fold(false)
        vm.openSheet(LAT, LON)
        waitFor { vm.ui.value.sheet?.sheet != null }
        render(out, "relief-sheet")
        vm.setTab(ReliefTab.VIEW)
        waitFor { vm.ui.value.view.share != null }
        render(out, "relief-view")
        vm.setTab(ReliefTab.LINE)
        vm.aimB(LAT - 0.02, LON + 0.04)
        waitFor { vm.ui.value.line.result != null && !vm.ui.value.line.computing }
        render(out, "relief-line")
        // The panel reduced to its band (aperçu 42, variant A).
        vm.fold(true)
        render(out, "relief-reduit")
        vm.fold(false)
        // The buttons at the foot of the Line tab, scrolled to, with the large text.
        night = true
        fontScale = 1.3f
        rule.waitForIdle()
        rule.onNodeWithText("Échanger A\u00A0et\u00A0B").performScrollTo()
        rule.waitForIdle()
        save(out, "relief-line-sombre-1.3-bas")
        night = false
        fontScale = 1f
    }

    /** The Sun tab at the width of the test phone (411 dp), for the previews of the playback (2026-12-15). */
    @Test
    @Config(qualifiers = "fr-rFR-w411dp-h914dp-xxhdpi")
    fun rendersTheSunTabAt411() {
        val out = folder()
        openAtChamonix()
        vm.closeSheet()
        render(out, "relief-sun-411")
    }

    /**
     * At 360 dp with the text 1,3 times larger (essai du 2026-12-15): the three segments keep one height, the ✓ of
     * « Ligne de vue » on two lines stays clear of the divider, and the sheet's hours keep their end hour.
     */
    @Test
    fun keepsTheSegmentsEvenAndTheHoursWholeAt360WithLargeText() {
        openAtChamonix()
        vm.setTab(ReliefTab.LINE)
        night = true
        fontScale = 1.3f
        show()
        val tabs = (0..2).map { rule.onNodeWithTag("relief-tab-$it").fetchSemanticsNode().boundsInRoot }
        val dp = rule.density.density
        tabs.forEach { assertEquals(tabs[0].height, it.height, 0.5f, "Segment heights: $tabs") }
        val label = rule.onNodeWithText("Ligne de vue", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        // The ✓ (18 dp) and its gap (8 dp) lie between the segment's left edge and its label.
        assertTrue(label.left - tabs[2].left >= 26 * dp, "Label ${label.left} in segment ${tabs[2]}")
        assertTrue(label.right <= tabs[2].right - 8 * dp + 0.5f, "Label ${label.right} in segment ${tabs[2]}")
        vm.setTab(ReliefTab.SUN)
        vm.touch(LAT, LON)
        waitFor { vm.ui.value.sheet?.sheet != null }
        rule.waitForIdle()
        val hours = rule.onNodeWithTag("relief-sheet-hours").fetchSemanticsNode()
        System.getProperty("toolmap.renders").orEmpty().takeIf { it.isNotEmpty() }?.let {
            save(File(it), "relief-fiche-360-sombre-1.3")
        }
        val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        hours.config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        val l = layouts.single()
        assertTrue(l.layoutInput.text.text.contains("→\u00A0"), "Hours: ${l.layoutInput.text}")
        // The whole « 12:18 → 16:19 » on its line, not « 12:18 → » with the end hour wrapped away.
        assertEquals(l.layoutInput.text.length, l.getLineEnd(0), "Hours cut: ${l.layoutInput.text}")
        assertTrue(l.getLineRight(0) <= l.size.width + 0.5f, "Hours cut: ${l.layoutInput.text}")
        night = false
        fontScale = 1f
    }

    /**
     * The day row (essai du 2026-12-15): the date keeps a visible margin from the discs of its arrows, « Maintenant »
     * stays clear of the touch area of « › » (4 dp beyond its disc), and the date reads whole, on one line or as the
     * day of the week then the day with its month, with ▶ and the round « Maintenant » in the row (Soleil 17 a and 20 c,
     * chosen on 2026-12-15), at 360 dp with the text 1,3 times larger too.
     */
    @Test
    fun keepsTheDateClearOfItsArrows() = checkTheDayRow(listOf(1f, 1.3f))

    @Test
    @Config(qualifiers = "fr-rFR-w411dp-h914dp-xxhdpi")
    fun keepsTheDateClearOfItsArrowsAt411() = checkTheDayRow(listOf(1f, 1.3f))

    /** At 360 dp ×1,3 too, « 30 septembre » holds beside ▶ and the round « Maintenant » (Soleil 23 A, 2026-12-16). */
    private fun checkTheDayRow(scales: List<Float>) {
        openAtChamonix()
        vm.closeSheet()
        val dp = rule.density.density
        for (scale in scales) {
            for (date in listOf(LocalDate.of(2026, 9, 30), LocalDate.of(2026, 12, 15))) {
                vm.shiftDay(java.time.temporal.ChronoUnit.DAYS.between(vm.ui.value.date, date))
                fontScale = scale
                show()
                val previous = rule.onNodeWithContentDescription("Jour précédent").fetchSemanticsNode().boundsInRoot
                val next = rule.onNodeWithContentDescription("Jour suivant").fetchSemanticsNode().boundsInRoot
                val play = rule.onNodeWithTag("relief-play").fetchSemanticsNode().boundsInRoot
                val now = rule.onNodeWithTag("relief-now").fetchSemanticsNode().boundsInRoot
                val node = rule.onNodeWithTag("relief-date", useUnmergedTree = true).fetchSemanticsNode()
                val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
                node.config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
                val l = layouts.single()
                val text = l.layoutInput.text.text
                val left = node.boundsInRoot.left
                val ink = (0 until l.lineCount).map { left + l.getLineLeft(it) to left + l.getLineRight(it) }
                ink.forEach { (a, b) ->
                    assertTrue(
                        a >= previous.right + 4 * dp - 0.5f,
                        "$scale $text: ${a / dp} by ‹ ${previous.right / dp}",
                    )
                    assertTrue(b <= next.left - 4 * dp + 0.5f, "$scale $text: ${b / dp} by › ${next.left / dp}")
                }
                // Each button clear of the touch area of its neighbour (4 dp beyond a disc of 40 dp, 2 beyond 44).
                assertTrue(play.left >= next.right + 4 * dp - 0.5f, "$scale ▶ in the touch area of ›")
                assertTrue(now.left >= play.right + 4 * dp - 0.5f, "$scale « Maintenant » in the touch area of ▶")
                assertTrue(
                    now.right <= rule.onRoot().fetchSemanticsNode().boundsInRoot.right,
                    "$scale « Maintenant » cut",
                )
                val lines = (0 until l.lineCount).map { text.substring(l.getLineStart(it), l.getLineEnd(it)).trim() }
                // Whole: every letter on a line shown, on one line, or as the day of the week then the day and month.
                assertEquals(text.length, l.getLineEnd(l.lineCount - 1), "$scale $text cut: $lines")
                assertTrue(!l.hasVisualOverflow || l.lineCount <= 2, "$scale $text cut: $lines")
                assertTrue(lines == listOf(text) || lines == text.split(' ', limit = 2), "$scale $text: $lines")
            }
        }
        fontScale = 1f
    }

    /**
     * ▶ (Soleil 17 a and 18 a, chosen on 2026-12-15): a minute of the day each second from the cursor, the shadow by
     * its steps of 5 minutes, the stop at sunset, the start at sunrise when the sun is down, and what pauses it.
     */
    @Test
    fun playsTheDayAMinuteEachSecond() {
        openAtChamonix()
        vm.closeSheet()
        vm.togglePlay()
        assertTrue(vm.ui.value.playing)
        assertEquals(630, vm.ui.value.shownMinute)
        val first = vm.overlay.value.shadowTemplate
        repeat(4) { vm.playStep() }
        assertEquals(634, vm.ui.value.shownMinute)
        assertEquals(630, vm.ui.value.minute)
        assertEquals(first, vm.overlay.value.shadowTemplate, "The shadow keeps its step of 5 minutes")
        vm.playStep()
        assertEquals(635, vm.ui.value.minute)
        assertTrue(vm.overlay.value.shadowTemplate != first, "The shadow follows at each step")
        // Reduced to its band, it goes on.
        vm.fold(true)
        vm.playStep()
        assertEquals(636, vm.ui.value.shownMinute)
        assertTrue(vm.ui.value.playing)
        vm.fold(false)
        // ‖ stops it where it is.
        vm.togglePlay()
        assertTrue(!vm.ui.value.playing)
        assertEquals(636, vm.ui.value.shownMinute)
        // To sunset (16:47 on 8 December at the valley floor), where it stops and stays.
        vm.togglePlay()
        repeat(DAY) { vm.playStep() }
        val day = assertNotNull(vm.ui.value.day)
        val set = ((day.sunset!! - vm.instantOf(vm.ui.value.date, 0)) / 60_000).toInt()
        assertTrue(!vm.ui.value.playing)
        assertEquals(set, vm.ui.value.shownMinute)
        // ▶ at sunset starts again at sunrise.
        vm.togglePlay()
        val rise = kotlin.math.ceil((day.sunrise!! - vm.instantOf(vm.ui.value.date, 0)) / 60_000.0).toInt()
        assertEquals(rise, vm.ui.value.shownMinute)
        // Touching the cursor pauses it and gives the time back to the finger.
        vm.drag(900)
        assertTrue(!vm.ui.value.playing)
        vm.release()
        assertEquals(900, vm.ui.value.shownMinute)
        // From a time with the sun down: from sunrise.
        vm.drag(20 * 60)
        vm.release()
        vm.togglePlay()
        assertEquals(rise, vm.ui.value.shownMinute)
        // A touch on the map, another tab, another day: pause.
        vm.touch(LAT, LON)
        assertTrue(!vm.ui.value.playing)
        vm.closeSheet()
        vm.togglePlay()
        vm.setTab(ReliefTab.VIEW)
        assertTrue(!vm.ui.value.playing)
        vm.setTab(ReliefTab.SUN)
        vm.togglePlay()
        vm.shiftDay(1)
        assertTrue(!vm.ui.value.playing)
        assertNull(vm.ui.value.playMinute)
    }

    /** ▶ and the band reduced while it plays, for the comparison with aperçus 45 to 47 (411 dp, then 360 dp ×1,3). */
    @Test
    @Config(qualifiers = "fr-rFR-w411dp-h914dp-xxhdpi")
    fun rendersThePlaybackAt411() = renderThePlayback("411")

    @Test
    fun rendersThePlaybackAt360() = renderThePlayback("360")

    private fun renderThePlayback(width: String) {
        val out = folder()
        openAtChamonix()
        vm.closeSheet()
        render(out, "relief-lecture-arret-$width")
        vm.togglePlay()
        repeat(114) { vm.playStep() }
        render(out, "relief-lecture-$width")
        vm.fold(true)
        render(out, "relief-lecture-reduit-$width")
        vm.fold(false)
        vm.togglePlay()
        // The longest date, at 1,3 in both themes, as aperçus 48 and 49.
        vm.shiftDay(java.time.temporal.ChronoUnit.DAYS.between(vm.ui.value.date, LocalDate.of(2026, 9, 30)))
        for ((theme, dark) in listOf("clair" to false, "sombre" to true)) {
            night = dark
            fontScale = 1.3f
            rule.waitForIdle()
            save(out, "relief-lecture-30-sept-arret-$width-$theme-1.3")
            vm.togglePlay()
            repeat(60) { vm.playStep() }
            rule.waitForIdle()
            save(out, "relief-lecture-30-sept-$width-$theme-1.3")
            vm.togglePlay()
        }
        night = false
        fontScale = 1f
    }

    private fun show() {
        if (!content) {
            rule.setContent {
                val ui by vm.ui.collectAsState()
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                    ToolMapTheme(darkTheme = night) {
                        OnMap { ReliefPanel(ui = ui, vm = vm, center = { LAT to LON }, maxHeight = 600.dp) }
                    }
                }
            }
            content = true
        }
        rule.waitForIdle()
    }

    private var content = false

    /** Light, then dark, then dark with the text 1.3 times larger (essai du 2026-12-14 on a phone in dark theme). */
    private var night by mutableStateOf(false)
    private var fontScale by mutableStateOf(1f)

    private fun render(
        out: File,
        name: String,
    ) {
        show()
        for ((suffix, dark, scale) in listOf(
            Triple("", false, 1f),
            Triple("-sombre", true, 1f),
            Triple("-sombre-1.3", true, 1.3f),
        )) {
            night = dark
            fontScale = scale
            rule.waitForIdle()
            save(out, name + suffix)
        }
        night = false
        fontScale = 1f
        rule.waitForIdle()
    }

    private fun waitFor(condition: () -> Boolean) {
        val end = System.currentTimeMillis() + TIMEOUT_MS
        while (!condition()) {
            check(System.currentTimeMillis() < end) { "Timed out" }
            Thread.sleep(POLL_MS)
        }
    }

    private fun folder(): File {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        return File(folder).apply { mkdirs() }
    }

    private fun save(
        out: File,
        name: String,
    ) {
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** A valley 1040 m high running south-west to north-east through ([LAT], [LON]), ridges of 3 000 m on each side. */
    private object Valley : ReliefSampler {
        override fun tile(
            z: Int,
            x: Int,
            y: Int,
        ): FloatArray {
            val size = ReliefSampler.TILE_SIZE
            val n = (1 shl z) * size.toDouble()
            val cosLat = cos(LAT * PI / 180)
            return FloatArray(size * size) { i ->
                val px = x * size + i % size + 0.5
                val py = y * size + i / size + 0.5
                val lon = px / n * 360.0 - 180.0
                val lat = atan(sinh(PI * (1 - 2 * py / n))) * 180 / PI
                val east = (lon - LON) * 111_320.0 * cosLat
                val north = (lat - LAT) * 111_320.0
                // Distance across the valley's axis (towards 45°, north-east).
                val across = (east - north) / Math.sqrt(2.0)
                (1040.0 + 2400.0 * (1 - exp(-(across / 2800.0) * (across / 2800.0)))).toFloat()
            }
        }
    }

    private companion object {
        private const val DAY = 24 * 60
        const val LAT = 45.9237
        const val LON = 6.8694
        const val TIMEOUT_MS = 60_000L
        const val POLL_MS = 20L
    }
}

private val MAP = Color(0xFFE4EBCF)

@Composable
private fun OnMap(panel: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(MAP)) {
        Column(Modifier.align(Alignment.BottomCenter)) {
            Box(Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp)) { panel() }
            MapBottomBar(
                locationMode = LocationMode.FREE,
                tracksOpen = false,
                positionOpen = false,
                onMenu = {},
                onMaps = {},
                onTracks = {},
                onPosition = {},
                onPositionLongPress = {},
            )
        }
    }
}
