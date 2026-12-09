package fr.toolmap.weather

/**
 * Whether ToolMap shows the settings that stop the weather barometer (Réglages ▸ Alertes, P41.3.5). Nothing may run on
 * the phone that the user cannot stop (rule of the main session, 2026-12-09): until these settings are on screen, the
 * weather barometer stays off whatever the settings say. No watch (an alarm set by an earlier version is cancelled), no
 * sensor for the weather alone, no file written. P41.3.5 turns it on with the rows of the settings.
 */
object WeatherRollout {
    const val SETTINGS_ON_SCREEN = false
}
