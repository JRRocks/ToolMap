package fr.toolmap.ui.theme

import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalView
import fr.toolmap.core.night.RedNight

/** The whole screen is red (P41.16, `docs/specs/red-night-mode.md`): every window of the app takes the filter. */
val LocalRedNight = compositionLocalOf { false }

/**
 * Puts the red filter on the window this is composed in, or takes it off (§ 3.3): called once in the content of
 * each kind of window (the activity, the dialogs, the menus, the sheets, the popups), so that nothing the app draws
 * there keeps a green or a blue.
 */
@Composable
fun RedNightWindow() {
    val red = LocalRedNight.current
    val root = LocalView.current.rootView
    DisposableEffect(red, root) {
        RedNightFilter.apply(root, red)
        onDispose { RedNightFilter.apply(root, false) }
    }
}

/** The hardware layer with the colour matrix of [RedNight] that turns a view and all it holds red. */
object RedNightFilter {
    fun apply(
        view: View,
        on: Boolean,
    ) {
        if (on) {
            val paint = Paint().apply { colorFilter = ColorMatrixColorFilter(RedNight.MATRIX) }
            view.setLayerType(View.LAYER_TYPE_HARDWARE, paint)
        } else if (view.layerType != View.LAYER_TYPE_NONE) {
            view.setLayerType(View.LAYER_TYPE_NONE, null)
        }
    }
}
