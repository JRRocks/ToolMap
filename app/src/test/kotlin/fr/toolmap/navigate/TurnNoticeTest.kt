package fr.toolmap.navigate

import fr.toolmap.core.sortie.TurnaroundPhase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TurnNoticeTest {
    private var turnAt = "15:50"

    private fun text(phase: TurnaroundPhase): Pair<String, String>? =
        when (phase) {
            TurnaroundPhase.SOON -> "Demi-tour à $turnAt" to "Pour rentrer au départ avant 16:05."
            TurnaroundPhase.NOW -> "Il est $turnAt : faites demi-tour" to ""
            else -> null
        }

    @Test
    fun `the notification follows the time computed again, quietly, and goes when there is nothing to say`() {
        val notice = TurnNotice()
        // Nothing raised yet: nothing to keep true.
        assertNull(notice.next(null, TurnaroundPhase.LARGE, ::text))
        assertEquals(
            TurnNotice.Step.Raise(TurnaroundPhase.SOON, "Demi-tour à 15:50" to "Pour rentrer au départ avant 16:05."),
            notice.next(TurnaroundPhase.SOON, TurnaroundPhase.SOON, ::text),
        )
        // Recomputed with the same time: nothing.
        assertNull(notice.next(null, TurnaroundPhase.SOON, ::text))
        // After the gap of the GPS, 15:55 (essai of 0.4.717, point 3): the text is replaced without a sound.
        turnAt = "15:55"
        assertEquals(
            TurnNotice.Step.Update(TurnaroundPhase.SOON, "Demi-tour à 15:55" to "Pour rentrer au départ avant 16:05."),
            notice.next(null, TurnaroundPhase.SOON, ::text),
        )
        // The time moved more than 30 min away: the notification goes.
        assertEquals(TurnNotice.Step.Clear, notice.next(null, TurnaroundPhase.LARGE, ::text))
        assertNull(notice.next(null, TurnaroundPhase.LARGE, ::text))
    }
}
