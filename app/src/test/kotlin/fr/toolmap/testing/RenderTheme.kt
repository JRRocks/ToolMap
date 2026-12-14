package fr.toolmap.testing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import fr.toolmap.ui.theme.ToolMapTheme

/** Font scale of the dark check (`-Ptoolmap.renders.dark=true`): the largest the common rules ask to keep legible. */
const val DARK_CHECK_FONT_SCALE = 1.3f

/** True when the renders are asked by night at a font scale of 1.3 (`-Ptoolmap.renders.dark=true`). */
val darkCheck: Boolean get() = System.getProperty("toolmap.renders.dark").toBoolean()

/**
 * The theme of a render: [night] as the test asks, or by night at a font scale of 1.3 for the whole render when the
 * dark check is asked, so that every screen already rendered by day can be checked by night without a new test.
 */
@Composable
fun RenderTheme(
    night: Boolean,
    content: @Composable () -> Unit,
) {
    if (!darkCheck) {
        ToolMapTheme(darkTheme = night, content = content)
        return
    }
    val density = LocalDensity.current
    ToolMapTheme(darkTheme = true) {
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, fontScale = DARK_CHECK_FONT_SCALE),
            content = content,
        )
    }
}
