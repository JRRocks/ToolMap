package fr.toolmap.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.toolmap.core.avalanche.KeyCheck
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.data.avalanche.BraClient
import fr.toolmap.data.altitude.PressureSource
import fr.toolmap.data.settings.SettingsStore
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The settings and the way to change them; the store saves and publishes every change. */
@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val store: SettingsStore,
        private val bra: BraClient,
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

        /**
         * True when [category] was opened from the map (« Afficher » of a layer that needs the key, P41.1.5): one Back
         * then goes back to where it was opened, not to the list of the categories.
         */
        var direct by mutableStateOf(false)

        /** What is typed in « Rechercher un réglage ». */
        var query by mutableStateOf("")

        /** True while « Vérifier » waits for Météo-France (P41.1.5): the button is then disabled. */
        var checkingKey by mutableStateOf(false)
            private set

        fun update(transform: (AppSettings) -> AppSettings) = store.update(transform)

        /** The list of the categories, with no search: where « Réglages… » of the menu opens. */
        fun openList() {
            category = null
            direct = false
            query = ""
            openedAt = null
        }

        /** The page of [page], opened from another screen, which Back goes back to. */
        fun openPage(page: SettingsCategory) {
            category = page
            query = ""
            openedAt = page
        }

        /** The page of [category], with no search: where « Afficher » of a layer that needs the key leads (P41.1.5). */
        fun open(category: SettingsCategory) {
            query = ""
            this.category = category
            direct = true
        }

        /** The Météo-France key, as typed or pasted (spaces and line breaks of a paste dropped). */
        fun setAvalancheKey(key: String) {
            val clean = key.filterNot { it.isWhitespace() }
            update { it.copy(avalanche = it.avalanche.withKey(clean)) }
        }

        /**
         * « Vérifier »: asks Météo-France about the key and keeps its answer with the time. No answer about the key (no
         * network, server down) leaves the last one shown; the client logged why.
         */
        fun checkAvalancheKey(now: () -> Long = System::currentTimeMillis) {
            val key = settings.value.avalanche.apiKey
            if (checkingKey || key.isEmpty()) return
            checkingKey = true
            viewModelScope.launch {
                try {
                    val status = bra.checkKey(key) ?: return@launch
                    // The key may have changed while waiting: the answer belongs to the key that was sent.
                    update {
                        if (it.avalanche.apiKey !=
                            key
                        ) {
                            it
                        } else {
                            it.copy(avalanche = it.avalanche.copy(keyCheck = KeyCheck(status, now())))
                        }
                    }
                } finally {
                    checkingKey = false
                }
            }
        }
    }
