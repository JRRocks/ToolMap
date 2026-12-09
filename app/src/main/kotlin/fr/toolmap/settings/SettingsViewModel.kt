package fr.toolmap.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.data.altitude.PressureSource
import fr.toolmap.data.settings.SettingsStore
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/** The settings and the way to change them; the store saves and publishes every change. */
@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val store: SettingsStore,
        pressure: PressureSource,
    ) : ViewModel() {
        val settings: StateFlow<AppSettings> = store.settings

        /** The phone has a barometer: the pressure alert exists only then (P41.3.5, greyed out otherwise). */
        val barometerAvailable: Boolean = pressure.available

        /**
         * The page was opened from another screen (« Seuil d'alerte » of the « Baromètre » screen): Back goes back
         * there, not to the list of the categories.
         */
        var openedAt by mutableStateOf<SettingsCategory?>(null)

        /**
         * The category open on its page, null on the list (P29.9). Kept here, with the search, so that Back from
         * « Sauvegarde et restauration » or from « Cartes multi-zoom » comes back to the page they were opened from.
         */
        var category by mutableStateOf<SettingsCategory?>(null)

        /** What is typed in « Rechercher un réglage ». */
        var query by mutableStateOf("")

        fun update(transform: (AppSettings) -> AppSettings) = store.update(transform)

        /** The list of the categories, with no search: where « Réglages… » of the menu opens. */
        fun openList() {
            category = null
            query = ""
            openedAt = null
        }

        /** The page of [page], opened from another screen, which Back goes back to. */
        fun openPage(page: SettingsCategory) {
            category = page
            query = ""
            openedAt = page
        }
    }
