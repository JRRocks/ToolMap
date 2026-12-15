package fr.toolmap.avalanche

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.toolmap.core.avalanche.AvalancheSettings
import fr.toolmap.core.avalanche.BannerHiding
import fr.toolmap.core.avalanche.BulletinPage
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

        /**
         * « Bulletins d'avalanche » is on (P41.1.8.3): « Selon le bulletin » and « Neige du bulletin » are offered on the
         * layers of the user, with or without a key (spec § 5.3).
         */
        val enabled: StateFlow<Boolean> =
            settings.settings
                .map { it.avalanche.enabled }
                .stateIn(viewModelScope, SharingStarted.Eagerly, settings.settings.value.avalanche.enabled)

        /**
         * The banners put away by their ✕ (answer « Pente 35 », b): the level at the centre of then, for the risk layer
         * and for IGN Pentes « selon le bulletin » ([BannerHiding]). The « Légende » pill of the layers shows itself for
         * a banner put away, even with the risk layer as the only data layer.
         */
        val bannersHidden: StateFlow<BannersHidden> =
            settings.settings
                .map { BannersHidden.of(it.avalanche) }
                .stateIn(viewModelScope, SharingStarted.Eagerly, BannersHidden.of(settings.settings.value.avalanche))

        /** The ✕ of a banner: put away while the level at the centre stays at most [level]. */
        fun hideBanner(
            slopes: Boolean,
            level: Int?,
        ) {
            val at = BannerHiding.hiddenAt(level)
            settings.update {
                val avalanche =
                    if (slopes) {
                        it.avalanche.copy(slopesBannerHiddenAt = at)
                    } else {
                        it.avalanche.copy(riskBannerHiddenAt = at)
                    }
                it.copy(avalanche = avalanche)
            }
        }

        /** The level at the centre rose above that of the ✕: the banner is shown again, once. */
        fun showBanner(slopes: Boolean) {
            settings.update {
                val avalanche =
                    if (slopes) {
                        it.avalanche.copy(slopesBannerHiddenAt = BannerHiding.SHOWN)
                    } else {
                        it.avalanche.copy(riskBannerHiddenAt = BannerHiding.SHOWN)
                    }
                it.copy(avalanche = avalanche)
            }
        }

        /** A key is set: without one, turning on a setting that follows the bulletin opens Réglages ▸ Avalanche. */
        val hasKey: Boolean get() = settings.settings.value.avalanche.hasKey

        private val mutableIntro = MutableStateFlow(false)

        /** The window of the first activation of the risk layer is open (P41.1.7.5.5); kept while its bulletin is read. */
        val intro: StateFlow<Boolean> = mutableIntro.asStateFlow()

        /** The risk layer is being turned on: true when its window of the first activation opens instead. */
        fun askIntro(): Boolean {
            if (settings.settings.value.avalanche.introSeen) return false
            mutableIntro.value = true
            return true
        }

        fun cancelIntro() {
            mutableIntro.value = false
        }

        /** « Afficher »: never asked again; true when a key is set, else Réglages ▸ Avalanche comes first. */
        fun acceptIntro(): Boolean {
            mutableIntro.value = false
            settings.update { it.copy(avalanche = it.avalanche.copy(introSeen = true)) }
            return settings.settings.value.avalanche.hasKey
        }

        private val mutableFromIntro = MutableStateFlow(false)

        /** The full bulletin open on top of the window of the first activation: ← goes back to it, not to the map. */
        val bulletinFromIntro: StateFlow<Boolean> = mutableFromIntro.asStateFlow()

        /**
         * « bulletin complet » of the window of the first activation: the massif at [lat], [lon] when its bulletin is
         * kept (its sheet is then ready for the full bulletin), else null; [page] is the page of Météo-France to open
         * instead, that of the massif or, out of every massif, the general one.
         */
        suspend fun introBulletin(
            lat: Double,
            lon: Double,
        ): IntroBulletin {
            val massif = withContext(Dispatchers.IO) { bulletins.massifAt(lat, lon) }
            val sheet = massif?.let { withContext(Dispatchers.IO) { bulletins.sheet(it) } }
            if (massif == null || sheet == null) {
                return IntroBulletin(shown = false, page = massif?.let(BulletinPage::url) ?: BulletinPage.GENERAL)
            }
            mutableBulletinOf.value = massif
            mutableFromSheet.value = false
            mutableFromIntro.value = true
            mutableSheet.value = sheet
            return IntroBulletin(shown = true, page = BulletinPage.url(massif))
        }

        /** What « bulletin complet » of the window of the first activation opens. */
        class IntroBulletin(
            val shown: Boolean,
            val page: String,
        )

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
            mutableFromIntro.value = false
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

/** The banners put away by their ✕: the level of then, [BannerHiding.SHOWN] for a banner shown. */
data class BannersHidden(
    val risk: Int = BannerHiding.SHOWN,
    val slopes: Int = BannerHiding.SHOWN,
) {
    companion object {
        fun of(settings: AvalancheSettings): BannersHidden =
            BannersHidden(settings.riskBannerHiddenAt, settings.slopesBannerHiddenAt)
    }
}
