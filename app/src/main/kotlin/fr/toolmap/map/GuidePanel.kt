package fr.toolmap.map

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.toolmap.R
import fr.toolmap.core.tutorial.TutorialStep
import fr.toolmap.core.tutorial.TutorialSteps
import fr.toolmap.maps.MapsIcons
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.sketch.SketchIcons

/**
 * « Guide », the page « Où est quoi » (P41.17.5, answer 15 a, aperçu `g-a`): opened by « Guide des fonctions » of
 * « Plus », a panel like the menu with one line per function ToolMap adds (icon, title, path, chevron). A line
 * touched closes the guide and plays its step ([onStep]). Drawn by the code: no picture, no download.
 */
@Composable
internal fun GuidePanel(
    maxHeight: Dp,
    onStep: (TutorialStep) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ToolPanel(
        title = stringResource(R.string.guide_title),
        subtitle = stringResource(R.string.guide_subtitle),
        maxHeight = maxHeight,
        modifier = modifier,
        onClose = onClose,
        footer = {
            Text(
                stringResource(R.string.guide_footer),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 6.dp, bottom = 14.dp),
            )
        },
    ) {
        for (step in TutorialSteps.guide()) {
            val texts = TutorialTexts.of(step)
            MenuRow(
                stringResource(texts.title),
                icon = guideIcon(step),
                subtitle = stringResource(texts.path),
                trailing = { PanelChevron() },
            ) { onStep(step) }
        }
    }
}

/** The icon of a function in the guide: the one of the place it shows (`g-a`). */
internal fun guideIcon(step: TutorialStep): ImageVector =
    when (step) {
        TutorialStep.PRINT -> MenuIcons.Print
        TutorialStep.SHARE -> Icons.Filled.Share
        TutorialStep.ELEVATION -> MapsIcons.Tune
        TutorialStep.COLOURS -> SettingsIcons.Palette
        TutorialStep.SKETCH -> SketchIcons.Draw
        TutorialStep.RED_NIGHT, TutorialStep.END -> SettingsIcons.Bedtime
    }

/** The texts of a step, shared by the tutorial and the guide (§ 4): its path, its title, its text. */
internal class TutorialTexts(
    val path: Int,
    val title: Int,
    val text: Int,
) {
    companion object {
        fun of(step: TutorialStep): TutorialTexts =
            when (step) {
                TutorialStep.PRINT -> {
                    TutorialTexts(R.string.tuto_print_path, R.string.tuto_print_title, R.string.tuto_print_text)
                }

                TutorialStep.SHARE -> {
                    TutorialTexts(R.string.tuto_share_path, R.string.tuto_share_title, R.string.tuto_share_text)
                }

                TutorialStep.ELEVATION -> {
                    TutorialTexts(
                        R.string.tuto_elevation_path,
                        R.string.tuto_elevation_title,
                        R.string.tuto_elevation_text,
                    )
                }

                TutorialStep.COLOURS -> {
                    TutorialTexts(R.string.tuto_colours_path, R.string.tuto_colours_title, R.string.tuto_colours_text)
                }

                TutorialStep.SKETCH -> {
                    TutorialTexts(R.string.tuto_sketch_path, R.string.tuto_sketch_title, R.string.tuto_sketch_text)
                }

                TutorialStep.RED_NIGHT -> {
                    TutorialTexts(R.string.tuto_red_path, R.string.tuto_red_title, R.string.tuto_red_text)
                }

                TutorialStep.END -> {
                    TutorialTexts(R.string.tuto_end_path, R.string.tuto_end_title, R.string.tuto_end_text)
                }
            }
    }
}
