package fr.toolmap.core.p2p

import fr.toolmap.core.geo.LonLat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class OutingWireTest {
    /** The outing of the example (docs/specs/sortie.md § 4.5): Saturday 12 December 2026, back at 17:00. */
    private val example =
        Outing(
            id = 0x1234_5678_9ABC_DEF0L,
            walker = 11L,
            watcher = 22L,
            walkerRev = 1,
            createdSec = 1_797_066_480L,
            startSec = 1_797_066_480L,
            returnSec = 1_797_091_200L,
            marginMin = 30,
            startLat = 45.9237,
            startLon = 6.8694,
            activity = 2,
            persons = 1,
            wayText = "Par le Lac Vert ; voiture grise au parking des Granges",
            way = OutingWay.Target(LonLat(6.8551, 45.9412)),
            rescueText = "1 personne · randonnée · tél. 06 00 00 00 00 · voiture grise · lampe, couverture de survie ·",
            startName = "Parking des Granges",
        )

    private val crypto = GroupCrypto(GroupCrypto.randomKey())

    private fun roundTrip(msg: Msg): Msg = Wire.decode(Wire.encode(msg, crypto), crypto).msg

    @Test
    fun `the example takes 268 bytes before sealing`() {
        assertEquals(54, example.wayText.toByteArray().size)
        assertEquals(99, example.rescueText.toByteArray().size)
        assertEquals(19, example.startName.toByteArray().size)
        val payload = Wire.payload(Msg.OutingMsg(33L, 7L, example)).size
        assertEquals(268, payload)
    }

    @Test
    fun `an outing goes and comes back unchanged`() {
        val msg = assertIs<Msg.OutingMsg>(roundTrip(Msg.OutingMsg(33L, 7L, example, replay = true)))
        assertEquals(example, msg.outing)
        assertEquals(33L, msg.memberId)
        assertEquals(7L, msg.seq)
        assertTrue(msg.replay)
        assertEquals(MsgType.OUTING, Wire.typeOf(Wire.encode(msg, crypto)))
    }

    @Test
    fun `a drawn line and the watcher's half survive the trip`() {
        val line =
            GroupShape.packTrack(
                listOf(listOf(LonLat(6.86, 45.92), LonLat(6.87, 45.93), LonLat(6.88, 45.935))),
            )!!
        val o =
            example.copy(
                way = OutingWay.Line(line),
                watcherRev = 3,
                alarmSec = example.alarmDueSec,
                alarmKind = AlarmKind.EXACT,
                watcherState = WatcherState.HANDLING,
                watcherStateSec = example.alarmDueSec + 60,
                warnGroup = false,
            )
        val back = assertIs<Msg.OutingMsg>(roundTrip(Msg.OutingMsg(22L, 8L, o))).outing
        assertEquals(o, back)
        assertEquals(3, (back.way as OutingWay.Line).segments().single().size)
    }

    @Test
    fun `each half is taken at its highest revision`() {
        val walkerNews = example.copy(walkerRev = 2, returnSec = example.returnSec + 3600)
        val watcherNews = example.copy(watcherRev = 1, alarmSec = example.alarmDueSec, alarmKind = AlarmKind.EXACT)
        val merged = Outing.merge(walkerNews, watcherNews)
        assertEquals(example.returnSec + 3600, merged.returnSec)
        assertEquals(AlarmKind.EXACT, merged.alarmKind)
        assertEquals(merged, Outing.merge(watcherNews, walkerNews))
    }

    @Test
    fun `finished and cancelled are final`() {
        val done = example.copy(watcherRev = 2, watcherState = WatcherState.FINISHED)
        val later = example.copy(watcherRev = 5, watcherState = WatcherState.RANG)
        assertEquals(WatcherState.FINISHED, Outing.merge(done, later).watcherState)
        assertTrue(Outing.merge(done, later).closed)
        val cancelled = example.copy(walkerRev = 2, walkerState = WalkerState.CANCELLED)
        val stale = example.copy(walkerRev = 3)
        assertEquals(WalkerState.CANCELLED, Outing.merge(stale, cancelled).walkerState)
    }

    @Test
    fun `kept 24 hours after closing, 7 days after an alarm that rang`() {
        assertEquals(1000L + 24 * 3600, example.forgetAtSec(1000L))
        assertEquals(null, example.forgetAtSec(null))
        val rang = example.copy(watcherState = WatcherState.RANG, watcherStateSec = 5000L)
        assertEquals(5000L + 7 * 24 * 3600, rang.forgetAtSec(null))
    }

    @Test
    fun `texts are cut at their limits`() {
        val long = example.copy(wayText = "é".repeat(400), rescueText = "x".repeat(400))
        val back = assertIs<Msg.OutingMsg>(roundTrip(Msg.OutingMsg(1L, 1L, long))).outing
        assertTrue(back.wayText.toByteArray().size <= Outing.MAX_WAY_TEXT)
        assertEquals(Outing.MAX_RESCUE_TEXT, back.rescueText.length)
    }
}
