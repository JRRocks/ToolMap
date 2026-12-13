package fr.toolmap.navigate

import fr.toolmap.core.geo.NavTarget
import fr.toolmap.core.record.Fix
import fr.toolmap.core.route.GoToWay
import fr.toolmap.core.route.RoutingProfiles
import fr.toolmap.core.sortie.LimitSource
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.core.sortie.ReturnMode
import fr.toolmap.core.sortie.TurnaroundPhase
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.record.RecordingUi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import java.io.File
import java.nio.file.Files
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** « Heure de demi-tour » during « Aller vers » (P41.6.6): off by default nothing shows; on, the line and the band. */
class TurnaroundControllerTest {
    private val zone = ZoneId.of("Europe/Paris")
    private val dir: File = Files.createTempDirectory("turn").toFile()
    private val settings = SettingsStore(File(dir, "settings.json"))
    private val goTo = MutableStateFlow(GoToUi())
    private val recording = MutableStateFlow(RecordingUi())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private var now = ZonedDateTime.of(2026, 12, 8, 9, 7, 0, 0, zone).toInstant().toEpochMilli()
    private val controller =
        TurnaroundController(goTo, recording, settings, { PaceModel.DIN }, { null }, scope, { now }, { zone })
    private val peak = NavTarget(45.97616, 6.90824, "Pointe de la Combe", "summit")

    /** 8 km north, climbing 900 m, a point every 100 m. */
    private val points =
        List(81) { TrackPoint(45.9 + it * 100.0 / 111_195.0, 6.9, 1041.0 + it * 900.0 / 80) }

    private fun ui(previewing: Boolean) =
        GoToUi(
            target = peak,
            previewing = previewing,
            routed = true,
            profile = RoutingProfiles.HIKING,
            position = Fix(points[0].lat, points[0].lon, timeMillis = now),
            way = GoToWay(points, RoutingProfiles.HIKING, null, now),
            remaining = points,
            nowMillis = now,
        )

    @After
    fun tearDown() {
        scope.cancel()
        dir.deleteRecursively()
    }

    @Test
    fun `off by default, neither the start-sheet line nor the band`() {
        controller.start()
        goTo.value = ui(previewing = true)
        assertNull(controller.preview.value)
        goTo.value = ui(previewing = false)
        assertNull(controller.ui.value)
    }

    @Test
    fun `on, the start sheet gets its line and the walk its band`() {
        settings.update { it.copy(alerts = it.alerts.copy(turnaroundEnabled = true)) }
        controller.start()
        goTo.value = ui(previewing = true)
        val preview = assertNotNull(controller.preview.value)
        assertEquals(ReturnMode.ROUND_TRIP, preview.mode)
        assertEquals(LimitSource.SUNSET, preview.limit.source)
        assertNull(controller.ui.value)

        goTo.value = ui(previewing = false)
        assertNull(controller.preview.value)
        val walk = assertNotNull(controller.ui.value)
        assertEquals(TurnaroundPhase.LARGE, walk.state.phase)
        assertEquals(false, walk.recording)

        // Another profile than walking: no turnaround time (§ 2.4).
        goTo.value = ui(previewing = false).copy(profile = RoutingProfiles.BIKE)
        assertNull(controller.ui.value)

        // « Aller vers » stopped.
        goTo.value = GoToUi()
        assertNull(controller.ui.value)
    }
}
