package fr.toolmap.outing

import fr.toolmap.core.p2p.AlarmKind
import fr.toolmap.core.p2p.MemberStatus
import fr.toolmap.core.p2p.MemberView
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.PeerFix
import fr.toolmap.core.p2p.WalkerState
import fr.toolmap.core.p2p.WatcherState
import fr.toolmap.share.ShareUi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.junit.After
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The watcher's phone (P41.8.3), with a fake group and a fake platform: what is sent is merged into the state as the
 * mesh would, the alarms and notifications are written down, nothing goes to the coordination server.
 */
class WatchControllerTest {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private var now = 1_000_000L * 1_000

    private fun member(
        id: Long,
        name: String,
        self: Boolean = false,
        fix: PeerFix? = null,
    ) = MemberView(id, name, 0, MemberStatus.DIRECT, self, now, fix, emptyList())

    private val nowSec get() = now / 1_000
    private val outing =
        Outing(
            id = 0x51L,
            walker = 1L,
            watcher = 2L,
            walkerRev = 1,
            createdSec = 1_000_000,
            startSec = 1_000_000,
            returnSec = 1_000_000 + 8 * 3_600,
            marginMin = 30,
            startLat = 45.9237,
            startLon = 6.8694,
        )
    private val share =
        MutableStateFlow(
            ShareUi(
                inGroup = true,
                selfId = 2L,
                members =
                    listOf(
                        member(1L, "Pixel 7", fix = PeerFix(45.93, 6.87, timeSec = 1_000_000L)),
                        member(2L, "Galaxy A54", self = true),
                    ),
            ),
        )
    private val sent = ArrayList<Outing>()

    private fun send(o: Outing): Outing {
        sent += o
        arrive(o)
        return share.value.outings.first { it.id == o.id }
    }

    /** An outing (or a half of it) received from the group. */
    private fun arrive(o: Outing) =
        share.update { ui ->
            val known = ui.outings.firstOrNull { it.id == o.id }
            val merged = known?.let { Outing.merge(it, o) } ?: o
            ui.copy(outings = ui.outings.filter { it.id != o.id } + merged)
        }

    private val did = ArrayList<String>()
    private var kind = AlarmKind.EXACT
    private var memory = WatchMemory()
    private val platform =
        object : WatchPlatform {
            override fun set(
                o: Outing,
                ringMs: Long,
            ): AlarmKind {
                did += "set ${ringMs / 1_000 - o.returnSec}"
                return kind
            }

            override fun cancel(id: Long) {
                did += "cancel"
            }

            override fun received(
                o: Outing,
                walkerName: String,
                kind: AlarmKind,
            ) {
                did += "received $walkerName"
            }

            override fun returnPassed(
                o: Outing,
                walkerName: String,
            ) {
                did += "return $walkerName"
            }

            override fun ring(
                o: Outing,
                walkerName: String,
                lastFix: PeerFix?,
            ) {
                did += "ring $walkerName${lastFix?.let { " ${it.timeSec}" }.orEmpty()}"
            }

            override fun stopRing(id: Long) {
                did += "stop"
            }

            override fun read() = memory

            override fun write(memory: WatchMemory) {
                this@WatchControllerTest.memory = memory
            }
        }

    private fun controller() = WatchController(share, ::send, platform, scope, clock = { now })

    @After
    fun tearDown() = scope.cancel()

    @Test
    fun `the alarm is set on reception, and the walker told, without opening anything`() {
        controller().start()
        arrive(outing)
        // Set for the return time plus the margin, told once, answered once.
        assertEquals(listOf("set 1800", "received Pixel 7"), did)
        assertEquals(outing.alarmDueSec, sent.single().alarmSec)
        assertEquals(AlarmKind.EXACT, sent.single().alarmKind)
        assertEquals(nowSec, sent.single().watcherStateSec)
        did.clear()
        share.update { it.copy(members = it.members) }
        share.value = share.value.copy(onServer = !share.value.onServer)
        assertEquals(emptyList(), did)
        assertEquals(1, sent.size)

        // A new time from the walker: the alarm is moved and the new time answered.
        arrive(share.value.outings.single().copy(walkerRev = 2, returnSec = outing.returnSec + 3_600))
        assertEquals(listOf("set 1800"), did)
        assertEquals(outing.alarmDueSec + 3_600, sent.last().alarmSec)
    }

    @Test
    fun `without the exact alarm, the walker reads « alarme approchée »`() {
        kind = AlarmKind.APPROXIMATE
        val c = controller().also { it.start() }
        arrive(outing)
        assertEquals(AlarmKind.APPROXIMATE, sent.single().alarmKind)
        assertEquals(AlarmKind.APPROXIMATE, c.watched.value.single().alarm)
    }

    @Test
    fun `a refusal keeps the alarm until the walker's phone received it`() {
        val c = controller().also { it.start() }
        arrive(outing)
        did.clear()
        c.decline(outing.id)
        assertEquals(WatcherState.DECLINED, sent.last().watcherState)
        assertTrue(c.watched.value.single().declineSent)
        assertEquals(emptyList(), did)

        // The walker's phone answers by a new revision: the alarm goes, the block too.
        arrive(share.value.outings.single().copy(walkerRev = 2))
        assertEquals(listOf("cancel"), did)
        assertEquals(emptyList(), c.watched.value)
    }

    @Test
    fun `the alarm rings once at its time, then « a sonné » goes to the group`() {
        val c = controller().also { it.start() }
        arrive(outing)
        did.clear()
        now = (outing.returnSec + 60) * 1_000
        c.onReturnTime(outing.id)
        assertEquals(listOf("return Pixel 7"), did)
        did.clear()

        now = outing.alarmDueSec * 1_000
        c.onAlarm(outing.id)
        assertEquals(listOf("ring Pixel 7 1000000"), did)
        assertEquals(WatcherState.RANG, sent.last().watcherState)
        c.onAlarm(outing.id)
        assertEquals(listOf("ring Pixel 7 1000000"), did)
    }

    @Test
    fun `a time passed while the phone was off rings at the start`() {
        arrive(outing.copy(alarmSec = outing.alarmDueSec, alarmKind = AlarmKind.EXACT, watcherRev = 1))
        memory = WatchMemory(told = setOf(outing.id))
        now = (outing.alarmDueSec + 600) * 1_000
        controller().rearm()
        assertEquals(listOf("ring Pixel 7 1000000"), did)
        assertEquals(WatcherState.RANG, sent.last().watcherState)
    }

    @Test
    fun `« Sortie terminée » from the watcher, or the walker's end, takes the alarm away`() {
        val c = controller().also { it.start() }
        arrive(outing)
        did.clear()
        c.finish(outing.id)
        assertTrue(share.value.outings.single().closed)
        assertEquals(listOf("stop", "cancel"), did)

        did.clear()
        arrive(outing.copy(id = 0x52))
        did.clear()
        arrive(share.value.outings.first { it.id == 0x52L }.copy(walkerRev = 2, walkerState = WalkerState.FINISHED))
        assertEquals(listOf("cancel"), did)
    }

    @Test
    fun `« Je m en occupe » stops the sound and tells the group, « Reporter 30 min » rings again later`() {
        val c = controller().also { it.start() }
        arrive(outing)
        now = outing.alarmDueSec * 1_000
        c.onAlarm(outing.id)
        did.clear()

        c.postpone(outing.id)
        assertEquals(listOf("stop", "set 3600"), did)
        assertEquals(outing.alarmDueSec + 1_800, c.watched.value.single().ringSec)
        did.clear()
        now += 1_800 * 1_000
        c.onAlarm(outing.id)
        assertEquals(listOf("ring Pixel 7 1000000"), did)
        did.clear()

        c.handle(outing.id)
        assertEquals(listOf("stop"), did)
        assertEquals(WatcherState.HANDLING, sent.last().watcherState)
        // Still watched, without ringing again, until the outing is closed.
        c.onAlarm(outing.id)
        assertEquals(listOf("stop"), did)
        assertEquals(1, c.watched.value.size)
    }

    /** A member who is neither the walker nor the watcher: Galaxy A54 here, the watcher is 3. */
    private fun asOther() = share.update { it.copy(members = it.members + member(3L, "Moto G")) }

    @Test
    fun `the other members ring 15 min after the watcher, told of nothing before`() {
        asOther()
        val c = controller().also { it.start() }
        arrive(outing.copy(watcher = 3L))
        // Set for the watcher's alarm plus 15 min; nothing told, nothing answered, no block.
        assertEquals(listOf("set 2700"), did)
        assertEquals(emptyList(), sent)
        assertEquals(emptyList(), c.watched.value)
        did.clear()

        now = (outing.alarmDueSec + 15 * 60) * 1_000
        c.onAlarm(outing.id)
        assertEquals(listOf("ring Pixel 7 1000000"), did)
        // « A sonné » is the watcher's to say.
        assertEquals(emptyList(), sent)
        c.onAlarm(outing.id)
        assertEquals(1, did.count { it.startsWith("ring") })

        // Then the watcher answers « Je m'en occupe »: the ring goes.
        did.clear()
        arrive(share.value.outings.single().copy(watcherRev = 1, watcherState = WatcherState.HANDLING))
        assertEquals(listOf("cancel"), did)
    }

    @Test
    fun `no ring for the others when someone answered before, or when the walker did not ask it`() {
        asOther()
        val c = controller().also { it.start() }
        arrive(outing.copy(watcher = 3L))
        arrive(share.value.outings.single().copy(watcherRev = 1, watcherState = WatcherState.HANDLING))
        did.clear()
        now = (outing.alarmDueSec + 20 * 60) * 1_000
        c.rearm()
        assertEquals(emptyList(), did)

        arrive(outing.copy(id = 0x52, watcher = 3L, warnGroup = false))
        c.rearm()
        assertEquals(emptyList(), did)

        arrive(outing.copy(id = 0x53, watcher = 3L, watcherRev = 1, watcherState = WatcherState.FINISHED))
        c.rearm()
        assertEquals(emptyList(), did)
    }

    @Test
    fun `a member who rang does not ring again after a restart`() {
        asOther()
        arrive(outing.copy(watcher = 3L))
        now = (outing.alarmDueSec + 16 * 60) * 1_000
        controller().rearm()
        assertEquals(listOf("ring Pixel 7 1000000"), did)
        did.clear()
        controller().rearm()
        assertEquals(emptyList(), did)
    }
}
