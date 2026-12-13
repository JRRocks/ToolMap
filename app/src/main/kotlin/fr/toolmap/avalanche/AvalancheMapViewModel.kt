package fr.toolmap.avalanche

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.toolmap.core.avalanche.MassifLabels
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.data.avalanche.RiskBulletins
import fr.toolmap.data.settings.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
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
        private val settings: SettingsStore,
    ) : ViewModel() {
        /** The `bra=` of the risk layer's tiles: new bulletins, new tiles. */
        val stamp: StateFlow<Long> = bulletins.stamp

        /** « Pente minimale » of the risk layer (P41.1.7.5.4): the `min=` of its tiles, the banners, the sheet. */
        val minSlope: StateFlow<Int> =
            settings.settings
                .map { it.avalanche.slope }
                .stateIn(viewModelScope, SharingStarted.Eagerly, settings.settings.value.avalanche.slope)

        /** OK of the window « Pente minimale »: the layer is drawn again with its new `min=`. */
        fun setMinSlope(degrees: Int) {
            val slope = degrees.coerceIn(RiskLayer.MIN_SLOPES)
            settings.update { it.copy(avalanche = it.avalanche.copy(minSlope = slope)) }
        }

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

        /** The massif whose bulletin sheet is open (« Bulletin », a tap on a massif), null when none is. */
        val bulletinOf: StateFlow<Int?> = mutableBulletinOf.asStateFlow()

        private val mutableSheet = MutableStateFlow<RiskBulletins.Sheet?>(null)

        /** What the open sheet shows (P41.1.7.5.1); null while it is read or when the massif has no bulletin kept. */
        val sheet: StateFlow<RiskBulletins.Sheet?> = mutableSheet.asStateFlow()

        private val mutableFromSheet = MutableStateFlow(false)

        /** The open sheet came from the line « Bulletin du … » of the sheet of the layer: ← goes back to it. */
        val bulletinFromSheet: StateFlow<Boolean> = mutableFromSheet.asStateFlow()

        fun openBulletin(
            massif: Int,
            fromSheet: Boolean = false,
        ) {
            mutableBulletinOf.value = massif
            mutableFromSheet.value = fromSheet
            mutableSheet.value = null
            viewModelScope.launch { readSheet(massif) }
        }

        /** A tap on the map, out of every item: the bulletin of the massif under the finger, if any. */
        fun openBulletinAt(
            lat: Double,
            lon: Double,
        ) {
            viewModelScope.launch {
                val massif = withContext(Dispatchers.IO) { bulletins.massifAt(lat, lon) } ?: return@launch
                openBulletin(massif)
            }
        }

        /** « Mettre à jour » of the sheet: the bulletin asked now, then the sheet read again. */
        fun updateBulletin(massif: Int) {
            viewModelScope.launch {
                bulletins.retry(massif)
                readSheet(massif)
            }
        }

        fun closeBulletin() {
            mutableBulletinOf.value = null
            mutableFromSheet.value = false
            mutableSheet.value = null
        }

        private suspend fun readSheet(massif: Int) {
            val sheet = withContext(Dispatchers.IO) { bulletins.sheet(massif) }
            if (mutableBulletinOf.value == massif) mutableSheet.value = sheet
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
