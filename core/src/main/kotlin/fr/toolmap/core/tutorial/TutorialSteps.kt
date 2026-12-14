package fr.toolmap.core.tutorial

/** The panels the tutorial opens itself, by the navigation state that exists (§ 3.1). */
enum class TutorialPanel { NONE, MENU, POSITION, FIRST_LAYER, TRACKS, MENU_MORE }

/**
 * The elements a step shows (`Modifier.tutorialTarget`), in the order of the touches: the tab of the bar first.
 */
enum class TutorialTarget {
    TAB_MENU,
    MENU_PRINT,
    TAB_POSITION,
    POSITION_SHARE,
    TAB_MAPS,
    LAYER_CONDITIONS,
    LAYER_COLOURS,
    TAB_TRACKS,
    TRACKS_SKETCH,
    MENU_NIGHT,
    MENU_MORE,
    MORE_GUIDE,
}

/**
 * One step of the tutorial (answer 13 a: the six functions ToolMap adds, in this order), and the end. [key] names its
 * texts in the app (path, title, text), [illustration] its picture of the `tuto-N` release, if any.
 */
enum class TutorialStep(
    val key: String,
    val panel: TutorialPanel,
    val targets: List<TutorialTarget>,
    val illustration: String?,
) {
    PRINT(
        "print",
        TutorialPanel.MENU,
        listOf(TutorialTarget.TAB_MENU, TutorialTarget.MENU_PRINT),
        "illus-imprimer.webp",
    ),
    SHARE(
        "share",
        TutorialPanel.POSITION,
        listOf(TutorialTarget.TAB_POSITION, TutorialTarget.POSITION_SHARE),
        "illus-partage.webp",
    ),
    ELEVATION(
        "elevation",
        TutorialPanel.FIRST_LAYER,
        listOf(TutorialTarget.TAB_MAPS, TutorialTarget.LAYER_CONDITIONS),
        "illus-altitude.webp",
    ),
    COLOURS(
        "colours",
        TutorialPanel.FIRST_LAYER,
        listOf(TutorialTarget.TAB_MAPS, TutorialTarget.LAYER_COLOURS),
        "illus-couleurs.webp",
    ),
    SKETCH(
        "sketch",
        TutorialPanel.TRACKS,
        listOf(TutorialTarget.TAB_TRACKS, TutorialTarget.TRACKS_SKETCH),
        "illus-croquis.webp",
    ),
    RED_NIGHT(
        "red_night",
        TutorialPanel.MENU,
        listOf(TutorialTarget.TAB_MENU, TutorialTarget.MENU_NIGHT),
        "illus-rouge.webp",
    ),
    END(
        "end",
        TutorialPanel.MENU_MORE,
        listOf(TutorialTarget.TAB_MENU, TutorialTarget.MENU_MORE, TutorialTarget.MORE_GUIDE),
        null,
    ),
}

object TutorialSteps {
    /**
     * The numbered steps of the tour, without the end: six with the red night mode (P41.16), five without it (§ 3.1).
     */
    fun tour(redNight: Boolean = true): List<TutorialStep> =
        TutorialStep.entries.filter { it != TutorialStep.END && (redNight || it != TutorialStep.RED_NIGHT) }

    /** The whole tour: the numbered steps, then the end. */
    fun all(redNight: Boolean = true): List<TutorialStep> = tour(redNight) + TutorialStep.END

    /** The lines of the guide « Où est quoi » (answer 15 a): the same functions, without the end. */
    fun guide(redNight: Boolean = true): List<TutorialStep> = tour(redNight)
}
