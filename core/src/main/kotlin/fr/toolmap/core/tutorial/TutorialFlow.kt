package fr.toolmap.core.tutorial

/**
 * Where the tutorial is (P41.17.3, `docs/specs/first-launch.md` § 3.2): the welcome, then the numbered steps of
 * [steps] and the end. A [single] flow is one line of the guide played alone (§ 4): its bubble has « Guide » and
 * « OK », and nothing comes after it.
 */
data class TutorialFlow(
    val steps: List<TutorialStep>,
    /** [WELCOME], or the index of the step in [steps]. */
    val index: Int = WELCOME,
    val single: Boolean = false,
) {
    /** The step shown, `null` at the welcome. */
    val step: TutorialStep? get() = steps.getOrNull(index)

    val atWelcome: Boolean get() = index == WELCOME

    /** The number of the step for « N sur M », `null` for the welcome, the end and a line of the guide. */
    val number: Int? get() = step?.takeIf { !single && it != TutorialStep.END }?.let { index + 1 }

    /** How many numbered steps: six with the red night mode, five without it. */
    val count: Int get() = steps.count { it != TutorialStep.END }

    /** « Suivant », « Faire le tour », or a touch in a highlighted zone; `null` once the tutorial is over. */
    fun next(): TutorialFlow? = if (single || index >= steps.lastIndex) null else copy(index = index + 1)

    /** Back: the step before; `null` from the welcome (the tutorial closes) and from a line of the guide. */
    fun back(): TutorialFlow? =
        when {
            single || atWelcome -> null
            else -> copy(index = index - 1)
        }

    companion object {
        const val WELCOME = -1

        /** The tour of a first installation, from its welcome. */
        fun tour(redNight: Boolean = true): TutorialFlow = TutorialFlow(TutorialSteps.all(redNight))

        /** One line of the guide, played alone. */
        fun line(step: TutorialStep): TutorialFlow = TutorialFlow(listOf(step), index = 0, single = true)
    }
}
