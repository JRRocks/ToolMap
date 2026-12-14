package fr.toolmap.navigate

import fr.toolmap.core.sortie.TurnaroundPhase

/**
 * Keeps the notification of the turnaround time true (essai of 0.4.717, point 3): each new state raises it once, with
 * its vibration and sound (§ 2.5); between two, the time computed again (after a gap of the GPS, a slower pace)
 * replaces its text without a sound, and a state that has nothing to say any more takes it away.
 */
class TurnNotice {
    /** What to do with the notification. */
    sealed interface Step {
        /** A new state: raised with the vibration and the sound. */
        data class Raise(
            val phase: TurnaroundPhase,
            val text: Pair<String, String>,
        ) : Step

        /** The same state, its time changed: the text replaced quietly. */
        data class Update(
            val phase: TurnaroundPhase,
            val text: Pair<String, String>,
        ) : Step

        /** The state has no notification any more (the time moved far enough away): it goes. */
        data object Clear : Step
    }

    private var shown: Pair<String, String>? = null

    /**
     * [notify] is the state to announce (once), [phase] the state now, [text] what the notification would say for it
     * (`null` for a state without notification); `null` when nothing changes.
     */
    fun next(
        notify: TurnaroundPhase?,
        phase: TurnaroundPhase,
        text: (TurnaroundPhase) -> Pair<String, String>?,
    ): Step? {
        if (notify != null) {
            val t = text(notify) ?: return null
            shown = t
            return Step.Raise(notify, t)
        }
        val before = shown ?: return null
        val t = text(phase)
        if (t == null) {
            shown = null
            return Step.Clear
        }
        if (t == before) return null
        shown = t
        return Step.Update(phase, t)
    }

    /** The notification was taken away (« Aller vers » over). */
    fun reset() {
        shown = null
    }
}
