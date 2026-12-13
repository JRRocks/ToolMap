package fr.toolmap.core.sortie

import fr.toolmap.core.p2p.AlarmKind
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.WalkerState
import fr.toolmap.core.p2p.WatcherState
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/** The walker's side of « Confier ma sortie » (P41.8.2): proposed time, rescue fields, the line « Ma sortie ». */
class OutingPlanTest {
    private val zone = ZoneId.of("Europe/Paris")

    private fun sat(
        h: Int,
        m: Int,
    ) = ZonedDateTime.of(2026, 12, 12, h, m, 0, 0, zone).toInstant().toEpochMilli()

    private val sent =
        Outing(
            id = 1L,
            walker = 11L,
            watcher = 22L,
            walkerRev = 1,
            createdSec = sat(9, 7) / 1000,
            startSec = sat(9, 7) / 1000,
            returnSec = sat(17, 0) / 1000,
            marginMin = 30,
            startLat = 45.9237,
            startLon = 6.8694,
        )

    @Test
    fun `the proposed time goes up to the quarter hour`() {
        assertEquals(sat(17, 0), OutingPlan.roundUp(sat(16, 58)))
        assertEquals(sat(17, 0), OutingPlan.roundUp(sat(17, 0)))
        assertEquals(sat(17, 15), OutingPlan.roundUp(sat(17, 0) + 1))
    }

    @Test
    fun `the proposed time is the way there and back at your pace, before the night`() {
        val ahead = Leg(8_260.0, 941.0, 0.0)
        val back = PaceModel.DIN.walkMillis(8_260.0, 941.0, 0.0) + PaceModel.DIN.walkMillis(8_260.0, 0.0, 941.0)
        assertEquals(
            OutingPlan.roundUp(sat(9, 5) + back),
            OutingPlan.proposedReturnMs(sat(9, 5), ahead, Leg.ZERO, PaceModel.DIN),
        )
        // Chamonix, Saturday 12 December 2026: the night at 17:22.
        val night = assertNotNull(OutingPlan.nightMs(sat(17, 0), 45.9237, 6.8694, zone))
        assertEquals(sat(17, 22), Math.round(night / 60_000.0) * 60_000L)
    }

    @Test
    fun `the rescue fields go one per line and come back`() {
        val info = RescueInfo("06 00 00 00 00", "Voiture grise,\nparking des Granges", "Lampe frontale")
        val back = RescueInfo.unpack(info.pack())
        assertEquals(RescueInfo("06 00 00 00 00", "Voiture grise, parking des Granges", "Lampe frontale"), back)
        assertEquals(RescueInfo(), RescueInfo.unpack(""))
    }

    @Test
    fun `the line of « Ma sortie » follows the watcher's answers`() {
        val sec = sat(9, 8) / 1000
        assertEquals(WalkerView.Waiting, WalkerView.of(sent, sec, watcherOnlineSinceSec = null))
        // Online for 2 min and no « alarme réglée »: an older version, probably.
        assertEquals(WalkerView.NoAnswer, WalkerView.of(sent, sent.createdSec + 120, sent.createdSec))
        assertEquals(WalkerView.Waiting, WalkerView.of(sent, sent.createdSec + 119, sent.createdSec))

        val set =
            sent.copy(
                watcherRev = 1,
                alarmSec = sent.alarmDueSec,
                alarmKind = AlarmKind.EXACT,
                watcherStateSec = sec,
            )
        assertEquals(WalkerView.Confirmed(sat(17, 30) / 1000, sec, approximate = false), WalkerView.of(set, sec, sec))

        // « Changer l'heure »: 18:00, not yet received; the old alarm stays.
        val moved = set.copy(walkerRev = 2, returnSec = sat(18, 0) / 1000)
        assertEquals(WalkerView.ChangePending(sat(17, 30) / 1000), WalkerView.of(moved, sec, sec))

        assertEquals(WalkerView.Declined, WalkerView.of(set.copy(watcherState = WatcherState.DECLINED), sec, sec))
        assertEquals(WalkerView.Closed, WalkerView.of(set.copy(walkerState = WalkerState.FINISHED), sec, sec))
        assertEquals(WalkerView.Closed, WalkerView.of(set.copy(watcherState = WatcherState.FINISHED), sec, sec))
    }

    @Test
    fun `an outing kept between launches reads back the same`() {
        assertEquals(sent, Outing.fromBytes(sent.toBytes()))
    }

    @Test
    fun `back at the start after a kilometre away, asked once`() {
        val watch = StartReturnWatch(45.9237, 6.8694)
        val metre = 1.0 / 111_195.0
        // Around the car park: not yet away, nothing asked.
        assertEquals(false, watch.update(45.9237 + 100 * metre, 6.8694))
        assertEquals(false, watch.update(45.9237 + 1_200 * metre, 6.8694))
        assertEquals(false, watch.update(45.9237 + 400 * metre, 6.8694))
        assertEquals(true, watch.update(45.9237 + 150 * metre, 6.8694))
        assertEquals(false, watch.update(45.9237 + 50 * metre, 6.8694))
        assertEquals(true, watch.near(45.9237 + 150 * metre, 6.8694))
        assertEquals(false, watch.near(45.9237 + 250 * metre, 6.8694))
    }
}
