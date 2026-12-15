package fr.toolmap.avalanche

import fr.toolmap.core.avalanche.BannerHiding
import fr.toolmap.core.avalanche.BulletinTargets
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.datalayer.DataLegend
import fr.toolmap.core.datalayer.LegendSection
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.data.avalanche.RiskBulletins

/**
 * The id of the layer whose banner [BulletinBanner] keeps put away by its ✕ (answer « Pente 35 », b, aperçu
 * `66-B-range`); null when it shows one, or none. The « Légende » pill shows itself for that layer, even when it is the
 * only data layer on screen, and its section holds what the banner said (spec § 5.12).
 *
 * The same layer as the banner: the highest visible one of [stack] that has one (the risk layer, or IGN Pentes « selon
 * le bulletin »). Only a banner with the levels of a bulletin at the centre has a ✕; the grey ones stay on screen. A
 * level at the centre above that of the ✕ takes the banner out again ([BannerHiding.reopens]): then this is null, so
 * that the banner, composed again, keeps the choice of the user up to date.
 */
fun putAwayBanner(
    stack: LayerStack,
    centre: RiskBulletins.Centre?,
    hidden: BannersHidden,
): String? {
    val summary = centre?.summary ?: return null
    // The last layer of the stack is drawn on top, as in BulletinBanner.
    val top =
        stack.layers.lastOrNull {
            val slopes = it.bulletinOpacity && it.sourceId == BulletinTargets.IGN_SLOPES
            it.visible && (it.sourceId == RiskLayer.SOURCE_ID || slopes)
        } ?: return null
    val hiddenAt = if (top.sourceId == RiskLayer.SOURCE_ID) hidden.risk else hidden.slopes
    return top.id.takeIf { BannerHiding.hidden(hiddenAt, summary.levels.maxOrNull()) }
}

/**
 * Whether the « Légende » pill shows: for a data layer without a banner of its own (choice 19 a), or for the layer of a
 * banner put away by its ✕ ([putAwayBanner]) whose section is in the legend, drawn at the zoom of the map.
 */
fun showsLegendPill(
    sections: List<LegendSection>,
    bannerAway: String?,
): Boolean = DataLegend.showsPill(sections) || (bannerAway != null && sections.any { it.layerId == bannerAway })
