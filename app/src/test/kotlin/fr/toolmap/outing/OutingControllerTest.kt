package fr.toolmap.outing

import fr.toolmap.core.geo.LonLat
import fr.toolmap.core.p2p.AlarmKind
import fr.toolmap.core.p2p.MemberStatus
import fr.toolmap.core.p2p.MemberView
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.OutingWay
import fr.toolmap.core.p2p.WalkerState
import fr.toolmap.core.p2p.WatcherState
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.core.sortie.WalkerView
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.navigate.GoToUi
import fr.toolmap.record.RecordingUi
import fr.toolmap.share.ShareUi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import org.junit.After
import java.io.File
import java.nio.file.Files
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * « Confier ma sortie » on the walker's phone (P41.8.2), with a fake group: what is sent is merged into the state as
 * the mesh would, nothing goes to the coordination server.
 */
class OutingControllerTest {
    private val zone = ZoneId.of("Europe/Paris")
    private val dir: File = Files.createTempDirectory("outing").toFile()
    private val settings = SettingsStore(File(dir, "settings.json"))
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private var now = ZonedDateTime.of(2026, 12, 12, 9, 5, 0, 0, zone).toInstant().toEpochMilli()

    private fun member(
        id: Long,
        name: String,
        status: MemberStatus,
        self: Boolean = false,
    ) = MemberView(id, name, 0, status, self, now, null, emptyList())

    private val share =
        MutableStateFlow(
            ShareUi(
                inGroup = true,
                selfId = 1L,
                members =
                    listOf(
                        member(1L, "Pixel 7", MemberStatus.DIRECT, self = true),
                        member(2L, "Galaxy A54", MemberStatus.DIRECT),
                        member(3L, "Moto G", MemberStatus.LOST),
                    ),
            ),
        )
    private val sent = ArrayList<Outing>()
    private var ids = 0x1234L

    private fun send(o: Outing): Outing {
        sent += o
        share.update { ui ->
            val known = ui.outings.firstOrNull { it.id == o.id }
            val merged = known?.let { Outing.merge(it, o) } ?: o
            ui.copy(outings = ui.outings.filter { it.id != o.id } + merged)
        }
        return share.value.outings.first { it.id == o.id }
    }

    private val recording = MutableStateFlow(RecordingUi())
    private val told = ArrayList<String>()
    private val notifier =
        object : OutingNotifier {
            override fun line(returnMs: Long?) {
                told += "line ${returnMs?.let { (it - now) / 60_000 }}"
            }

            override fun schedule(atMs: Long?) {
                told += "alarm ${atMs != null}"
            }

            override fun ask(
                reminder: OutingReminder,
                returnMs: Long,
            ) {
                told += "ask $reminder"
            }

            override fun clearAsk() {
                told += "clear"
            }

            override fun declined(watcherName: String) {
                told += "declined $watcherName"
            }
        }

    private val controller =
        OutingController(
            share = share,
            send = ::send,
            goTo = MutableStateFlow(GoToUi()),
            recording = recording,
            settings = settings,
            pace = { PaceModel.DIN },
            firstPoint = { null },
            scope = scope,
            clock = { now },
            zone = { zone },
            random = { ++ids },
            notifier = notifier,
            outingPosition = { positions += it },
            startPlace = { _, _ -> "Parking des Granges" },
        )

    /** What the controller asked of the outing position (P41.8.6), in order. */
    private val positions = ArrayList<Boolean>()

    private val carPark = LonLat(6.8694, 45.9237)

    @After
    fun tearDown() {
        scope.cancel()
        dir.deleteRecursively()
    }

    /** The watcher's phone sets the alarm, as P41.8.3 will. */
    private fun watcherAnswers(edit: (Outing) -> Outing) {
        val o = share.value.outings.single { it.walkerState == WalkerState.ONGOING }
        send(edit(o.copy(watcherRev = o.watcherRev + 1)))
    }

    @Test
    fun `entrusted, then confirmed, changed, finished`() =
        runBlocking {
            controller.start()
            assertTrue(controller.canEntrust())
            val draft = assertNotNull(controller.draft(carPark))
            // The first other member, 30 min of margin, 4 h from now without « Aller vers », rounded up.
            assertEquals(2L, draft.watcher)
            assertEquals(30, draft.marginMinutes)
            assertEquals(now + 4 * 3_600_000L + 10 * 60_000L, draft.returnMs)
            assertEquals(false, draft.proposed)

            val outing = assertNotNull(controller.entrust(draft.copy(wayText = " Par le Lac Vert ")))
            assertEquals(1L, outing.walker)
            assertEquals("Par le Lac Vert", outing.wayText)
            // The nearest waypoint names the start (question 18).
            assertEquals("Parking des Granges", outing.startName)
            assertEquals(OutingWay.None, outing.way)
            assertEquals(2L, settings.settings.value.outing.watcher)
            assertEquals(WalkerView.Waiting, controller.mine.value?.view)
            assertEquals("Galaxy A54", controller.mine.value?.watcherName)
            // The position every 5 min starts with the outing (choice 9 A).
            assertEquals(listOf(true), positions)

            // Linked for 2 min without « alarme réglée »: an older version, probably.
            now += 120_000L
            controller.refresh()
            assertEquals(WalkerView.NoAnswer, controller.mine.value?.view)

            watcherAnswers {
                it.copy(alarmSec = it.alarmDueSec, alarmKind = AlarmKind.EXACT, watcherStateSec = now / 1000)
            }
            assertIs<WalkerView.Confirmed>(controller.mine.value?.view)

            controller.changeReturn(draft.returnMs + 3_600_000L)
            assertIs<WalkerView.ChangePending>(controller.mine.value?.view)

            controller.finish()
            assertNull(controller.mine.value)
            assertEquals(WalkerState.FINISHED, sent.last().walkerState)
            assertEquals(3L, sent.last().walkerRev)
            assertEquals(listOf(true, false), positions)
        }

    @Test
    fun `a refusal is told, and a new watcher replaces it`() =
        runBlocking {
            controller.start()
            val draft = assertNotNull(controller.draft(carPark))
            controller.entrust(draft)
            watcherAnswers { it.copy(watcherState = WatcherState.DECLINED, watcherStateSec = now / 1000) }
            assertEquals(WalkerView.Declined, controller.mine.value?.view)

            // « Choisir un autre veilleur »: the refused outing is cancelled, the new one is sent.
            controller.entrust(draft.copy(watcher = 3L))
            assertEquals(WalkerState.CANCELLED, sent[sent.size - 2].walkerState)
            assertEquals(3L, controller.mine.value?.outing?.watcher)
        }

    @Test
    fun `alone in the group, nothing to entrust`() =
        runBlocking {
            share.update { it.copy(members = it.members.take(1)) }
            controller.start()
            assertEquals(false, controller.canEntrust())
            assertNull(controller.draft(carPark))
        }

    @Test
    fun `the phone asks by itself, and never ends the outing alone`() =
        runBlocking {
            controller.start()
            val draft = assertNotNull(controller.draft(carPark))
            controller.entrust(draft)
            // 13:15, 250 min from 09:05: the line of the notification and the alarm.
            assertEquals(listOf("line 250", "alarm true"), told)
            told.clear()

            // The alarm comes a little early: still asked; « +1 h » sends the new time.
            now = draft.returnMs - 30_000L
            controller.onReturnTime()
            controller.plusHour()
            assertEquals("ask RETURN_TIME", told.first())
            assertEquals(draft.returnMs / 1000 + 3_600, sent.last().returnSec)
            told.clear()

            // A kilometre north, then back within 200 m: asked once.
            val metre = 1.0 / 111_195.0

            fun at(m: Double) =
                RecordingUi(
                    phase = fr.toolmap.core.record.RecorderState.RECORDING,
                    trackId = 5L,
                    live =
                        fr.toolmap.core.record.LiveStats(
                            lastFix =
                                fr.toolmap.core.record.Fix(
                                    carPark.lat + m * metre,
                                    carPark.lon,
                                    timeMillis = now,
                                ),
                        ),
                )
            recording.value = at(1_100.0)
            recording.value = at(120.0)
            recording.value = at(60.0)
            assertEquals(listOf("ask BACK_AT_START"), told)
            told.clear()

            // The recording stopped near the start: the same question.
            recording.value = at(60.0).copy(phase = fr.toolmap.core.record.RecorderState.IDLE)
            assertEquals(listOf("ask STOPPED_NEAR_START"), told)
            assertEquals(WalkerState.ONGOING, sent.last().walkerState)

            told.clear()
            controller.finish()
            assertTrue("line null" in told && "alarm false" in told)
        }

    @Test
    fun `a refusal is answered, which tells the watcher's phone it was received`() =
        runBlocking {
            controller.start()
            val draft = assertNotNull(controller.draft(carPark))
            val own = assertNotNull(controller.entrust(draft))
            told.clear()
            send(own.copy(watcherRev = 1, watcherState = WatcherState.DECLINED, watcherStateSec = 1))
            assertEquals(listOf("declined Galaxy A54"), told)
            assertEquals(own.walkerRev + 1, sent.last().walkerRev)
            assertEquals(WalkerView.Declined, controller.mine.value?.view)
            // Once only.
            controller.refresh()
            assertEquals(own.walkerRev + 1, share.value.outings.single().walkerRev)
        }
}
