package fr.toolmap.tutorial

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.toolmap.core.tutorial.TutorialTarget

/** Where the elements the tutorial shows are on the screen, in the window (P41.17.3, § 3.2 « Cibles »). */
class TutorialTargets {
    val bounds = mutableStateMapOf<TutorialTarget, Rect>()
}

/** The registry of the screen, `null` where no tutorial can show (the element then records nothing). */
val LocalTutorialTargets = staticCompositionLocalOf<TutorialTargets?> { null }

/**
 * Records the bounds of this element as [target] while it is on the screen, [inset] inside its edges (the items of the
 * bar fill it from edge to edge: their hole stands inside them, `t1-a`).
 */
fun Modifier.tutorialTarget(
    target: TutorialTarget,
    inset: Dp = 0.dp,
): Modifier =
    this.then(
        Modifier.composed {
            val registry = LocalTutorialTargets.current
            if (registry == null) {
                Modifier
            } else {
                val inner = with(LocalDensity.current) { inset.toPx() }
                DisposableEffect(registry, target) { onDispose { registry.bounds.remove(target) } }
                Modifier.onGloballyPositioned { registry.bounds[target] = it.boundsInWindow().deflate(inner) }
            }
        },
    )

/** A row of a panel spans its width: its hole follows the row, its ring at the panel's edges (`t7`). */
val ROW_HOLE_INSET = 4.dp
