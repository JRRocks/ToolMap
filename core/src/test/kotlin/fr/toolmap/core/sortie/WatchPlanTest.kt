package fr.toolmap.core.sortie

import fr.toolmap.core.p2p.AlarmKind
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.WalkerState
import fr.toolmap.core.p2p.WatcherState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The watcher's side of an outing (P41.8.3): what this phone watches, when it rings, what it answers. */
class WatchPlanTest {
    private val me = 22L
    private val outing =
        Outing(
            id = 1L,
            walker = 11L,
            watcher = me,
            walkerRev = 1,
            createdSec = 1_000,
            startSec = 1_000,
            returnSec = 30_000,
            marginMin = 30,
            startLat = 45.9237,
            startLon = 6.8694,
        )

    @Test
    fun `only the outings entrusted to this phone and still on`() {
        val others =
            listOf(
                outing,
                outing.copy(id = 2, watcher = 33L),
                outing.copy(id = 3, walkerState = WalkerState.FINISHED),
                outing.copy(id = 4, watcherState = WatcherState.FINISHED),
                outing.copy(id = 5, walker = me),
            )
        assertEquals(listOf(1L), WatchPlan.watched(others, me, emptyMap()).map { it.id })
    }

    @Test
    fun `the alarm is set for the time, then answered once`() {
        val answer = assertNotNull(WatchPlan.answer(outing, AlarmKind.EXACT, nowSec = 1_010))
        assertEquals(30_000L + 30 * 60, answer.alarmSec)
        assertEquals(AlarmKind.EXACT, answer.alarmKind)
        assertEquals(1_010L, answer.watcherStateSec)
        assertEquals(1L, answer.watcherRev)
        assertNull(WatchPlan.answer(answer, AlarmKind.EXACT, nowSec = 1_020))

        // A new time from the walker: answered again; a postponed alarm rings later, never earlier.
        val changed = answer.copy(walkerRev = 2, returnSec = 33_600)
        assertEquals(33_600L + 1_800, WatchPlan.answer(changed, AlarmKind.EXACT, 1_030)?.alarmSec)
        assertEquals(31_800L, WatchPlan.ringSec(answer, postponedToSec = null))
        assertEquals(33_600L, WatchPlan.ringSec(answer, postponedToSec = 33_600))
        assertEquals(31_800L, WatchPlan.ringSec(answer, postponedToSec = 10))
    }

    @Test
    fun `a refusal keeps the alarm until the walker's phone wrote after it`() {
        val declined = WatchPlan.decline(outing, nowSec = 1_100)
        assertEquals(WatcherState.DECLINED, declined.watcherState)
        assertNull(WatchPlan.answer(declined, AlarmKind.EXACT, 1_110))
        val atRev = mapOf(1L to declined.walkerRev)
        // Not yet received (or nothing remembered of the refusal): still watched.
        assertEquals(1, WatchPlan.watched(listOf(declined), me, atRev).size)
        assertEquals(1, WatchPlan.watched(listOf(declined.copy(walkerRev = 2)), me, emptyMap()).size)
        // The walker's phone wrote a later revision: it has the refusal.
        assertTrue(WatchPlan.declineReceived(declined.copy(walkerRev = 2), atRev))
        assertEquals(0, WatchPlan.watched(listOf(declined.copy(walkerRev = 2)), me, atRev).size)
    }

    @Test
    fun `« Sortie terminée » from the watcher closes the outing`() {
        assertTrue(WatchPlan.finish(outing, 2_000).closed)
    }
}
