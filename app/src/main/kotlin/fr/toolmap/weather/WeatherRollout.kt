package fr.toolmap.weather

/**
 * Whether ToolMap shows the settings that stop the weather barometer (Réglages ▸ Alertes). Nothing may run on the
 * phone that the user cannot stop (rule of the main session, 2026-12-09): until these settings were on screen, the
 * weather barometer stayed off whatever the settings said (no watch, an alarm set by an earlier version cancelled, no
 * sensor for the weather alone, no file written). P41.3.5 put the rows on screen and turned it on.
 */
object WeatherRollout {
    const val SETTINGS_ON_SCREEN = true
}
