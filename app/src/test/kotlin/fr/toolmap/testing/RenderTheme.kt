package fr.toolmap.testing

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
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
    ToolMapTheme(darkTheme = true) { LargeFont(content = content) }
}

/**
 * [content] at the font scale [scale], as with « Taille de la police » in the phone's settings. A dialog or a bottom
 * sheet has its own window, which reads the scale from the resources, not from the screen's [LocalDensity]: both are
 * set, the resources before any such window opens.
 */
@Composable
fun LargeFont(
    scale: Float = DARK_CHECK_FONT_SCALE,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val current = LocalConfiguration.current
    val applied =
        remember(scale) {
            val resources = context.resources
            val configuration = Configuration(current).apply { fontScale = scale }
            @Suppress("DEPRECATION")
            resources.updateConfiguration(configuration, resources.displayMetrics)
            scale
        }
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = applied), content = content)
}
