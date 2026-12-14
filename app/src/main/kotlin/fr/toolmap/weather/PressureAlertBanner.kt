package fr.toolmap.weather

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import fr.toolmap.R
import fr.toolmap.alert.AlertTexts
import fr.toolmap.alert.MapAlertBanner
import fr.toolmap.core.alert.AlertEvent
import fr.toolmap.ui.LocalFormats

/**
 * The banner of a pressure drop over the map (P41.3.6, `docs/specs/barometer-weather.md` § 9.4, preview 11), under
 * the boxes, as those of a followed line: « −3,2 hPa en 3 h (1014 hPa) » in the unit of the settings, « Compris »
 * ([onDismiss]), and the curve when its text is touched ([onOpen]).
 */
@Composable
fun PressureAlertBanner(
    drop: AlertEvent.PressureDrop,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val text = AlertTexts.of(LocalResources.current, LocalFormats.current, drop)
    MapAlertBanner(
        title = text.title,
        text = text.brief,
        onDismiss = onDismiss,
        modifier = modifier,
        onOpen = onOpen,
        openLabel = stringResource(R.string.alert_pressure_action),
    )
}
