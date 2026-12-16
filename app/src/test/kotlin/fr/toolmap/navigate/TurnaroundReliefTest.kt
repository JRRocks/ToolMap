package fr.toolmap.navigate

import fr.toolmap.core.geo.NavTarget
import fr.toolmap.core.record.Fix
import fr.toolmap.core.relief.Horizon
import fr.toolmap.core.route.GoToWay
import fr.toolmap.core.route.RoutingProfiles
import fr.toolmap.core.sortie.LimitFallback
import fr.toolmap.core.sortie.LimitSource
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.core.sortie.ReturnLimit
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.record.RecordingUi
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import java.io.File
import java.nio.file.Files
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The last sun behind the ridges for the turnaround time (P41.6.8, `docs/specs/sortie.md` § 2.3): the horizon of the
 * arrival point, read once per outing; without elevations the sunset, said; elevations arriving during the outing.
 */
class TurnaroundReliefTest {
    private val zone = ZoneId.of("Europe/Paris")
    private val dir: File = Files.createTempDirectory("turn-relief").toFile()
    private val settings = SettingsStore(File(dir, "settings.json"))
    private val goTo = MutableStateFlow(GoToUi())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private var now = ZonedDateTime.of(2026, 12, 8, 9, 7, 0, 0, zone).toInstant().toEpochMilli()
    private val peak = NavTarget(45.97616, 6.90824, "Pointe de la Combe", "summit")
    private val points = List(81) { TrackPoint(45.9 + it * 100.0 / 111_195.0, 6.9, 1041.0 + it * 900.0 / 80) }
    private val asked = mutableListOf<Pair<Double, Double>>()

    /** Ridges 10° high all around (the sun of December gets to 21°): direct sun ends early in the afternoon. */
    private fun ridges(
        readToM: Double = 60_000.0,
        ground: Double = 1_041.0,
    ): Horizon {
        val rays = 720
        return Horizon(
            0.5,
            DoubleArray(rays) { 10.0 },
            DoubleArray(rays) { 2_000.0 },
            DoubleArray(rays) { 1_400.0 },
            BooleanArray(rays) { readToM >= 60_000.0 },
            DoubleArray(rays) { readToM },
            ground,
            ground + 1.7,
            60_000.0,
        )
    }

    private fun controller(horizonAt: (suspend (Double, Double) -> Horizon)?) =
        TurnaroundController(
            goTo,
            MutableStateFlow(RecordingUi()),
            settings,
            { PaceModel.DIN },
            { points[0] },
            scope,
            { now },
            { zone },
            horizonAt = horizonAt,
        )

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
    fun `with the relief, the start sheet and the band aim at the last sun, read once`() {
        settings.update { it.copy(alerts = it.alerts.copy(turnaroundEnabled = true)) }
        val c =
            controller { lat, lon ->
                asked += lat to lon
                ridges()
            }
        c.start()
        goTo.value = ui(previewing = true)
        val preview = assertNotNull(c.preview.value)
        assertEquals(LimitSource.LAST_SUN, preview.limit.source)
        assertNull(preview.limit.fallback)
        assertNull(preview.limit.reliefReachKm)
        val sunset =
            assertNotNull(ReturnLimit.sunDay(LocalDate.of(2026, 12, 8), zone, points[0].lat, points[0].lon).sunset)
        assertTrue(assertNotNull(preview.limit.time) < sunset - 60 * 60_000L)

        goTo.value = ui(previewing = false)
        val walk = assertNotNull(c.ui.value)
        assertEquals(LimitSource.LAST_SUN, walk.state.limit.source)
        now += TurnaroundController.RECOMPUTE_MILLIS + 1
        goTo.value = ui(previewing = false).copy(nowMillis = now)
        assertEquals(LimitSource.LAST_SUN, assertNotNull(c.ui.value).state.limit.source)
        // The parking does not move: its horizon is read once for the outing.
        assertEquals(listOf(points[0].lat to points[0].lon), asked)
    }

    @Test
    fun `without elevations the sunset, said, and without relief at all the same`() {
        settings.update { it.copy(alerts = it.alerts.copy(turnaroundEnabled = true)) }
        val none = controller { _, _ -> ridges(readToM = 0.0, ground = Double.NaN) }
        none.start()
        goTo.value = ui(previewing = false)
        val state = assertNotNull(none.ui.value).state
        assertEquals(LimitSource.SUNSET, state.limit.source)
        assertEquals(LimitFallback.NO_RELIEF, state.limit.fallback)

        val off = controller(null)
        off.start()
        goTo.value = ui(previewing = true)
        assertEquals(LimitFallback.NO_RELIEF, assertNotNull(off.preview.value).limit.fallback)
    }

    @Test
    fun `elevations up to 12 km only, the last sun on what was read, with its reach`() {
        settings.update { it.copy(alerts = it.alerts.copy(turnaroundEnabled = true)) }
        val c = controller { _, _ -> ridges(readToM = 12_000.0) }
        c.start()
        goTo.value = ui(previewing = false)
        val limit = assertNotNull(c.ui.value).state.limit
        assertEquals(LimitSource.LAST_SUN, limit.source)
        assertEquals(12.0, assertNotNull(limit.reliefReachKm), 1e-9)
    }

    @Test
    fun `the elevations arrive during the outing, the band goes from the sunset to the last sun at once`() {
        settings.update { it.copy(alerts = it.alerts.copy(turnaroundEnabled = true)) }
        val network = CompletableDeferred<Horizon>()
        val c = controller { _, _ -> network.await() }
        c.start()
        goTo.value = ui(previewing = false)
        val before = assertNotNull(c.ui.value).state.limit
        assertEquals(LimitFallback.NO_RELIEF, before.fallback)

        // Network found again: the horizon comes, without waiting for the next 30 s.
        network.complete(ridges())
        val after = assertNotNull(c.ui.value).state.limit
        assertEquals(LimitSource.LAST_SUN, after.source)
        assertNull(after.fallback)
        assertTrue(assertNotNull(after.time) < assertNotNull(before.time))
    }

    @Test
    fun `nothing read yet, tried again at the next recomputation, not before`() {
        settings.update { it.copy(alerts = it.alerts.copy(turnaroundEnabled = true)) }
        var reads = 0
        val c =
            controller { _, _ ->
                reads++
                if (reads == 1) ridges(readToM = 0.0, ground = Double.NaN) else ridges()
            }
        c.start()
        goTo.value = ui(previewing = false)
        assertEquals(LimitFallback.NO_RELIEF, assertNotNull(c.ui.value).state.limit.fallback)
        now += 10_000L
        goTo.value = ui(previewing = false).copy(nowMillis = now)
        assertEquals(1, reads)

        now += TurnaroundController.RECOMPUTE_MILLIS
        goTo.value = ui(previewing = false).copy(nowMillis = now)
        assertEquals(2, reads)
        assertEquals(LimitSource.LAST_SUN, assertNotNull(c.ui.value).state.limit.source)
    }
}
