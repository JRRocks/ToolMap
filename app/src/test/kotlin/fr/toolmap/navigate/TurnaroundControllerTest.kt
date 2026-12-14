package fr.toolmap.navigate

import fr.toolmap.alert.AlertUi
import fr.toolmap.alert.FollowUi
import fr.toolmap.core.alert.FollowKind
import fr.toolmap.core.alert.FollowStatus
import fr.toolmap.core.geo.NavTarget
import fr.toolmap.core.record.Fix
import fr.toolmap.core.record.LiveStats
import fr.toolmap.core.route.GoToWay
import fr.toolmap.core.route.RoutingProfiles
import fr.toolmap.core.sortie.Leg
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
    private val alerts = MutableStateFlow(AlertUi())
    private val controller =
        TurnaroundController(
            goTo,
            recording,
            settings,
            { PaceModel.DIN },
            { points[0] },
            scope,
            { now },
            { zone },
            alerts,
        )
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

    @Test
    fun `after a gap of the GPS, the way back is the one followed back, not the new segment`() {
        settings.update { it.copy(alerts = it.alerts.copy(turnaroundEnabled = true)) }
        controller.start()
        // 5 km done since the start; the GPS was lost for 9 min, and « Réinitialiser les statistiques du segment »
        // (on by default) started the panel's figures again: 185 m since the gap.
        recording.value =
            RecordingUi(
                trackId = 7L,
                live = LiveStats(pointCount = 12, distanceMeters = 185.0, ascentMeters = 20.0),
                whole = LiveStats(pointCount = 50, distanceMeters = 5_000.0, ascentMeters = 560.0),
                wayBack = Leg(5_000.0, 560.0, 0.0),
            )
        goTo.value = ui(previewing = false)
        val walk = assertNotNull(controller.ui.value)
        assertEquals(true, walk.recording)
        assertEquals(now + PaceModel.DIN.walkMillis(5_000.0, 0.0, 560.0), walk.state.homeIfNow)
    }

    @Test
    fun `on the way back, the band gives the arrival at the start`() {
        controller.start()
        val back = FollowUi(FollowKind.TRACK, 7L, "Sortie", reversed = true, returning = true)
        recording.value =
            RecordingUi(
                trackId = 7L,
                whole = LiveStats(pointCount = 50, distanceMeters = 5_000.0, ascentMeters = 560.0),
                wayBack = Leg(5_000.0, 560.0, 0.0),
            )
        alerts.value = AlertUi(follow = back.copy(status = FollowStatus(5.0, 0.0, 5_000.0, 5_000.0, false, false)))
        // Off: nothing.
        assertNull(controller.returnUi.value)

        settings.update { it.copy(alerts = it.alerts.copy(turnaroundEnabled = true)) }
        val first = assertNotNull(controller.returnUi.value)
        assertEquals(TurnaroundPhase.RETURNING, first.state.phase)
        // 5 km down 560 m at DIN: 1 h 15 on the flat, 1 h 52 down, the larger plus half the smaller.
        val walk = PaceModel.DIN.walkMillis(5_000.0, 0.0, 560.0)
        assertEquals(now + walk, first.state.homeIfNow)

        // Half the way back done, 31 min later: half of it left.
        now += 31 * 60_000L
        alerts.value = AlertUi(follow = back.copy(status = FollowStatus(5.0, 2_500.0, 2_500.0, 5_000.0, false, false)))
        val half = assertNotNull(controller.returnUi.value)
        assertEquals(now + PaceModel.DIN.walkMillis(2_500.0, 0.0, 280.0), half.state.homeIfNow)

        // A follow that is not the way back: no band.
        alerts.value = AlertUi(follow = back.copy(returning = false))
        assertNull(controller.returnUi.value)
    }
}
