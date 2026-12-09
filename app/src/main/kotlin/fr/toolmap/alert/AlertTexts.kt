package fr.toolmap.alert

import android.content.res.Resources
import fr.toolmap.R
import fr.toolmap.core.alert.AlertEvent
import fr.toolmap.ui.Formats

/** What an alert says, on the notification and on the map. */
data class AlertText(
    val title: String,
    val body: String,
    /** The text of the banner on the map, when it is shorter than that of the notification. */
    val brief: String = body,
)

object AlertTexts {
    fun of(
        resources: Resources,
        formats: Formats,
        event: AlertEvent,
    ): AlertText =
        when (event) {
            is AlertEvent.Proximity -> {
                val name =
                    event.place.name?.takeIf { it.isNotBlank() } ?: resources.getString(R.string.alert_unnamed_place)
                AlertText(
                    resources.getString(R.string.alert_proximity_title, name),
                    resources.getString(R.string.alert_proximity_text, formats.distance(event.distanceMeters)),
                )
            }

            is AlertEvent.OffTrack -> {
                AlertText(
                    resources.getString(R.string.alert_off_title),
                    resources.getString(
                        R.string.alert_off_text,
                        formats.distance(event.distanceMeters),
                        formats.distance(event.limitMeters),
                    ),
                )
            }

            AlertEvent.BackOnTrack -> {
                AlertText(resources.getString(R.string.alert_back_title), resources.getString(R.string.alert_back_text))
            }

            AlertEvent.Arrived -> {
                AlertText(
                    resources.getString(R.string.alert_arrived_title),
                    resources.getString(R.string.alert_arrived_text),
                )
            }

            // « −3,2 hPa en 3 h (1014 hPa). Le temps peut se dégrader… », in the unit of Réglages ▸ Unités (P41.3.6).
            is AlertEvent.PressureDrop -> {
                val change = formats.pressureChange(event.changeHpa)
                val level = formats.seaLevel(event.seaLevelHpa)
                AlertText(
                    resources.getString(R.string.alert_pressure_title),
                    resources.getString(R.string.alert_pressure_text, change, level),
                    resources.getString(R.string.alert_pressure_banner, change, level),
                )
            }
        }
}
