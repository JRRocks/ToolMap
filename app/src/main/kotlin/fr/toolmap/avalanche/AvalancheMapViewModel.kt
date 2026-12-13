package fr.toolmap.avalanche

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.toolmap.core.avalanche.MassifLabels
import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.data.avalanche.RiskBulletins
import fr.toolmap.data.settings.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * The avalanche bulletins seen from the map (P41.1.7.3.3): the rounds when the map opens, comes back to the foreground
 * or shows new massifs, the `bra=` stamp of the risk layer's tiles, and the daily round kept after the settings.
 */
@HiltViewModel
class AvalancheMapViewModel
    @Inject
    constructor(
        @ApplicationContext context: Context,
        private val bulletins: RiskBulletins,
        settings: SettingsStore,
    ) : ViewModel() {
        /** The `bra=` of the risk layer's tiles: new bulletins, new tiles. */
        val stamp: StateFlow<Long> = bulletins.stamp

        init {
            viewModelScope.launch {
                settings.settings
                    .map { it.avalanche }
                    .distinctUntilChanged()
                    .collect { BulletinDaily.schedule(context, it) }
            }
        }

        /** The map came (back) to the foreground: the massifs on screen are asked again. */
        fun foreground(
            stack: LayerStack,
            area: ZoneShape.Rectangle?,
        ) {
            bulletins.forget()
            onScreen(stack, area)
        }

        /** The numbers of the massifs on [screen] (P41.1.7.4.2), as GeoJSON; read off the main thread. */
        suspend fun labels(
            screen: MassifLabels.Screen,
            free: MassifLabels.Free,
            density: Float,
        ): String = withContext(Dispatchers.IO) { bulletins.labels(screen, free, density) }

        /** The massif at the centre of the map and its bulletin, for the banner (P41.1.7.4.3); read off the main thread. */
        suspend fun centre(
            lat: Double,
            lon: Double,
        ): RiskBulletins.Centre? = withContext(Dispatchers.IO) { bulletins.centre(lat, lon) }

        /** « Réessayer » of the banner without a valid bulletin (P41.1.7.4.4): asks the massif again at once. */
        fun retry(massif: Int) {
            viewModelScope.launch { bulletins.retry(massif) }
        }

        private val mutableBulletinOf = MutableStateFlow<Int?>(null)

        /** The massif whose bulletin « Bulletin » asked for; its sheet comes with P41.1.7.5. */
        val bulletinOf: StateFlow<Int?> = mutableBulletinOf.asStateFlow()

        fun openBulletin(massif: Int) {
            mutableBulletinOf.value = massif
        }

        fun closeBulletin() {
            mutableBulletinOf.value = null
        }

        /** The camera stopped, or the stack changed: the massifs on screen not asked yet, if the risk layer shows. */
        fun onScreen(
            stack: LayerStack,
            area: ZoneShape.Rectangle?,
        ) {
            area ?: return
            viewModelScope.launch { bulletins.onScreen(stack, area.south, area.west, area.north, area.east) }
        }
    }
