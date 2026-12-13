package fr.toolmap.tutorial

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.tutorial.TutorialAssets
import fr.toolmap.core.tutorial.TutorialFlow
import fr.toolmap.core.tutorial.TutorialStep
import fr.toolmap.core.tutorial.WelcomeCountry
import fr.toolmap.core.tutorial.WelcomeMap
import kotlinx.coroutines.delay

/** What the welcome shows and does (§ 3.3). */
internal class WelcomeState(
    val country: WelcomeCountry,
    val chosen: WelcomeMap,
    val onChoose: (WelcomeMap) -> Unit,
    val onChangeCountry: () -> Unit,
    /** The top of the card in the window, in pixels: the map frames a chosen country above it. */
    val onTop: (Float) -> Unit = {},
)

/** How long a step waits for its targets (panel opened, animation over) before it shows without them (§ 3.2). */
private const val TARGET_WAIT_MILLIS = 2_000L

/** The test tag of the bubble, which keeps the same height at each step (§ 3.2). */
internal const val BUBBLE_TAG = "tutorial-bubble"

/** The bubble keeps this much away from the targets it would otherwise cover. */
private val TARGET_GAP = 8.dp

/**
 * The tutorial over the whole screen (P41.17.3): the welcome on its light veil, or a step on the veil pierced at its
 * targets with its bubble. [onFlow] gets the next state, `null` when the tutorial closes; [onGuide] goes back to the
 * list of the guide from one of its lines. [bottomPadding] keeps the welcome and the end above the bar.
 */
@Composable
internal fun TutorialLayer(
    flow: TutorialFlow,
    targets: TutorialTargets,
    bottomPadding: Dp,
    welcome: WelcomeState,
    pictureOf: (TutorialStep) -> StepPicture,
    onNoRoom: (TutorialStep) -> Unit,
    onFlow: (TutorialFlow?) -> Unit,
    onGuide: () -> Unit,
) {
    // Composed after the panels, again at each step: Back belongs to the tutorial while it shows (§ 3.2 « Gestes »).
    key(flow.index, flow.single) {
        BackHandler {
            val back = flow.back()
            if (back == null && flow.single) onGuide() else onFlow(back)
        }
    }
    val step = flow.step
    if (step == null) {
        TutorialVeil(holes = emptyList(), alpha = WELCOME_VEIL, onHole = null)
        Box(
            Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp).padding(bottom = bottomPadding),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(Modifier.onGloballyPositioned { welcome.onTop(it.boundsInWindow().top) }) {
                WelcomeCard(
                    steps = flow.count,
                    country = welcome.country,
                    chosen = welcome.chosen,
                    onChoose = welcome.onChoose,
                    onChangeCountry = welcome.onChangeCountry,
                    onSkip = { onFlow(null) },
                    onTour = { onFlow(flow.next()) },
                )
            }
        }
        return
    }
    var waitedOut by remember(step, flow.single) { mutableStateOf(false) }
    var pictureWaitedOut by remember(step, flow.single) { mutableStateOf(false) }
    val holes = step.targets.mapNotNull { targets.bounds[it] }
    val complete = holes.size == step.targets.size
    LaunchedEffect(step, flow.single) {
        delay(TARGET_WAIT_MILLIS)
        val missing = step.targets.filter { it !in targets.bounds }
        if (missing.isNotEmpty()) {
            // The step shows without its holes, its path in the bubble (§ 3.2 « Cibles »).
            Problems.unexpected("tutorial.target", "target not found", "step" to step.name, "targets" to missing)
        }
        waitedOut = true
    }
    LaunchedEffect(step, flow.single) {
        delay(TutorialAssets.STEP_WAIT_MILLIS)
        pictureWaitedOut = true
    }
    val ready = complete || waitedOut
    val next = { onFlow(flow.next()) }
    TutorialVeil(holes = if (ready) holes else emptyList(), alpha = STEP_VEIL, onHole = if (ready) next else null)
    if (!ready) return
    val onTop = bubbleOnTop(step)
    val picture = pictureOf(step).let { if (it == StepPicture.Coming && pictureWaitedOut) StepPicture.None else it }
    val density = LocalDensity.current
    Box(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(12.dp)
            .padding(bottom = if (onTop) 0.dp else bottomPadding),
        contentAlignment = if (onTop) Alignment.TopCenter else Alignment.BottomCenter,
    ) {
        TutorialBubble(
            flow = flow,
            picture = picture,
            onNext = next,
            onSkip = { onFlow(null) },
            onGuide = onGuide,
            modifier =
                Modifier.testTag(BUBBLE_TAG).onGloballyPositioned { bubble ->
                    // A bubble that does not fit over its targets loses its picture (mode gants, large text, § 3.2).
                    val top = holes.minOfOrNull { it.top } ?: return@onGloballyPositioned
                    val gap = with(density) { TARGET_GAP.toPx() }
                    if (onTop && picture != StepPicture.None && bubble.boundsInWindow().bottom > top - gap) {
                        onNoRoom(step)
                    }
                },
        )
    }
}
