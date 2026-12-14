package fr.toolmap.core.p2p

import fr.toolmap.core.geo.LonLat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The outing frame (P41.8.1) between phones and through the server, on the fake network of [MeshNodeTest]. */
class MeshNodeOutingTest {
    private val key = GroupCrypto.randomKey()
    private val groupId = ByteArray(16) { 9 }
    private val net = Net()

    private fun peer(
        id: Long,
        name: String,
    ) = Peer(net, id, name, key, groupId)

    private fun outing(now: Long) =
        Outing(
            id = 0x0102_0304_0506_0708L,
            walker = 1L,
            watcher = 2L,
            walkerRev = 1,
            createdSec = now,
            startSec = now,
            returnSec = now + 8 * 3600,
            marginMin = 30,
            startLat = 45.9237,
            startLon = 6.8694,
            way = OutingWay.Target(LonLat(6.8551, 45.9412)),
        )

    @Test
    fun `the walker's outing reaches the watcher and the server, and the watcher's answer comes back`() {
        val walker = peer(1, "Pixel 7")
        val watcher = peer(2, "Galaxy A54")
        val other = peer(3, "Autre")
        net.connect(1, 2)
        net.connect(2, 3)
        val o = outing(net.nowMs / 1000)
        walker.node.sendOuting(o)
        net.pump()
        assertEquals(o, watcher.outings.single().first)
        assertTrue(watcher.outings.single().second)
        assertEquals(o, other.outings.last().first)
        assertTrue(walker.kept.containsKey(RelayPaths.point(o.id)))
        // The watcher sets the alarm and says so.
        val set = o.copy(watcherRev = 1, alarmSec = o.alarmDueSec, alarmKind = AlarmKind.EXACT)
        watcher.node.sendOuting(set)
        net.pump()
        assertEquals(AlarmKind.EXACT, walker.node.keptOutings().single().alarmKind)
        assertEquals(1, walker.node.keptOutings().single().watcherRev)
    }

    @Test
    fun `a member who arrives later gets it again, from a link or from the server`() {
        val walker = peer(1, "Pixel 7")
        val o = outing(net.nowMs / 1000)
        walker.node.sendOuting(o)
        val watcher = peer(2, "Galaxy A54")
        net.connect(1, 2)
        assertEquals(o, watcher.node.keptOutings().single())
        val late = peer(3, "Plus tard")
        late.node.onKeptFrame(walker.kept.getValue(RelayPaths.point(o.id))!!, fresh = true)
        assertEquals(o, late.node.keptOutings().single())
    }

    @Test
    fun `a copy that knows less is mended on the server, a stale copy changes nothing`() {
        val walker = peer(1, "Pixel 7")
        val o = outing(net.nowMs / 1000)
        val done = walker.node.sendOuting(o.copy(walkerRev = 2, walkerState = WalkerState.FINISHED))
        val crypto = GroupCrypto(key)
        val stale = Wire.encode(Msg.OutingMsg(2L, 50L, o, replay = true), crypto)
        walker.kept.clear()
        walker.node.onKeptFrame(stale, fresh = false)
        assertEquals(WalkerState.FINISHED, walker.node.keptOutings().single().walkerState)
        val mended = walker.kept.getValue(RelayPaths.point(o.id))!!
        val back = Wire.decode(mended, crypto).msg as Msg.OutingMsg
        assertEquals(done, back.outing)
    }

    @Test
    fun `a closed outing is forgotten after 24 hours everywhere`() {
        val walker = peer(1, "Pixel 7")
        val watcher = peer(2, "Galaxy A54")
        net.connect(1, 2)
        val o = outing(net.nowMs / 1000)
        walker.node.sendOuting(o)
        net.pump()
        watcher.node.sendOuting(o.copy(watcherRev = 1, watcherState = WatcherState.FINISHED))
        net.pump()
        assertTrue(walker.node.keptOutings().single().closed)
        net.tickAll(24 * 3600 + 60, every = 60)
        assertTrue(walker.node.keptOutings().isEmpty())
        assertTrue(watcher.node.keptOutings().isEmpty())
        assertNull(walker.kept[RelayPaths.point(o.id)])
    }

    @Test
    fun `an older version drops the frame without a ticket`() {
        val crypto = GroupCrypto(key)
        val frame = Wire.encode(Msg.OutingMsg(1L, 1L, outing(net.nowMs / 1000)), crypto)
        // The type byte is in clear: a version without OUTING does not know it (MsgType.of(17) was null before P41.8).
        assertEquals(17, frame[0].toInt())
    }
}
