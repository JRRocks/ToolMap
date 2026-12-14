package fr.toolmap.core.datalayer

import fr.toolmap.core.avalanche.BulletinTargets
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.layers.BlendMode
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.LayerSeason
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.core.source.LevelDef
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.source.ZoomSet
import java.time.LocalDate

/**
 * The data sets the app draws itself as map layers (« Données ouvertes », P41.12 and P41.13, ADR-171): their tiles
 * come from data stored on the device, never from a tile server, and are never stored.
 */
enum class DataSet(
    /** The `<set>` of `toolmap-data:<set>` and of the data folder (`datasets/<set>.db`). */
    val key: String,
    /** The id of its built-in source. */
    val sourceId: String,
) {
    /** Mobile network coverage (P41.12): computed from the ANFR antennas, or the ARCEP maps. */
    NETWORK("reseau", "donnees-reseau"),

    /** Quiet zones for wildlife (P41.13), from Biodiv'Sports. */
    QUIET_ZONES("quietude", "donnees-quietude"),
    ;

    companion object {
        fun fromKey(key: String?): DataSet? = entries.firstOrNull { it.key == key }

        fun fromSourceId(sourceId: String?): DataSet? = entries.firstOrNull { it.sourceId == sourceId }
    }
}

/** The settings of the mobile network layer (spec § 4.1, § 4.6): a key left out takes its default. */
object NetworkParams {
    const val MODE = "mode"
    const val OPERATOR = "op"
    const val USE = "use"
    const val ANTENNAS = "ant"

    enum class Mode(
        val key: String,
    ) {
        /** The ARCEP map where it is stored, the computation elsewhere (default, choice 14 a). */
        AUTO("auto"),
        CALCULATED("calc"),
        ARCEP("arcep"),
    }

    /** The operators, in the order of the « Opérateur » menu after the SIM card's (spec § 4.6). */
    enum class Operator(
        val key: String,
    ) {
        ORANGE("orange"),
        SFR("sfr"),
        BOUYGUES("bouygues"),
        FREE("free"),

        /** The best of the four: what matters for a call to 112 (spec § 4.2). */
        ALL("tous"),
    }

    enum class Use(
        val key: String,
    ) {
        /** Calls and SMS: the best of 2G, 3G, 4G, 5G (default). */
        CALLS("voix"),

        /** Internet: 4G and 5G. */
        INTERNET("data"),
    }

    fun mode(params: DataParams): Mode = Mode.entries.firstOrNull { it.key == params[MODE] } ?: Mode.AUTO

    /** The chosen operator, or `null` for the default: that of the SIM card (choice 3 a). */
    fun operator(params: DataParams): Operator? = Operator.entries.firstOrNull { it.key == params[OPERATOR] }

    fun use(params: DataParams): Use = Use.entries.firstOrNull { it.key == params[USE] } ?: Use.CALLS

    /**
     * The operator of the SIM card from its network code (`TelephonyManager.getSimOperator()`, « 20815 »), spec
     * § 4.6: Orange 208 01/02, SFR 208 10/11/13, Free 208 15/16, Bouygues Telecom 208 20/21/88; without a SIM card,
     * out of France or an unknown network, « Tous les réseaux » (choice 3 a).
     */
    fun operatorOfSim(mccMnc: String?): Operator =
        when (mccMnc?.trim()) {
            "20801", "20802" -> Operator.ORANGE
            "20810", "20811", "20813" -> Operator.SFR
            "20815", "20816" -> Operator.FREE
            "20820", "20821", "20888" -> Operator.BOUYGUES
            else -> Operator.ALL
        }

    /** The operator drawn: the one chosen, else that of the SIM card. */
    fun operatorShown(
        params: DataParams,
        sim: Operator,
    ): Operator = operator(params) ?: sim

    /** Antennas on the map from zoom 13 (default on, always off in the ARCEP mode). */
    fun antennas(params: DataParams): Boolean = params[ANTENNAS] != "0" && mode(params) != Mode.ARCEP
}

/** The settings of the quiet zones layer (spec § 5.2): a key left out takes its default. */
object QuietParams {
    const val MONTH = "mois"
    const val PRACTICES = "prat"
    const val ALERT = "alerte"

    /** The month shown, 1 to 12, or `null` for the current month (default, choice 5 a). */
    fun month(params: DataParams): Int? = params[MONTH]?.toIntOrNull()?.takeIf { it in 1..MONTHS }

    /** The practices kept, or an empty set for « Toutes » (default). */
    fun practices(params: DataParams): Set<String> =
        params[PRACTICES]?.split(',')?.filter { it.isNotBlank() }?.toSet().orEmpty()

    /** The alert on entering a zone (choice 12 a): off by default. */
    fun alert(params: DataParams): Boolean = params[ALERT] == "1"

    private const val MONTHS = 12
}

object DataLayers {
    /** Zooms of the data layers: « Zooms 0 à 19 » in the catalogue (aperçu 02). */
    private val ZOOMS = ZoomSet.range(0, 19)

    /** Built-in sources of the data layers, in the order of the « Données ouvertes » group. */
    val sources: List<TileSource> =
        listOf(
            source(DataSet.NETWORK, "Réseau mobile", "ANFR"),
            source(DataSet.QUIET_ZONES, "Zones de quiétude de la faune", "Biodiv'Sports"),
        )

    private fun source(
        set: DataSet,
        name: String,
        copyright: String,
    ) = TileSource(
        id = set.sourceId,
        name = name,
        type = TYPE,
        isLayer = true,
        copyright = copyright,
        region = "FRA",
        levels = listOf(LevelDef(zooms = ZOOMS, servers = listOf(LevelDef.DATA_PREFIX + set.key))),
    )

    const val TYPE = "data"

    fun dataSetOf(source: TileSource?): DataSet? = source?.dataSet?.let(DataSet::fromKey)

    /**
     * [config], a layer just added for [source], with the settings its data set starts with: the network in
     * « Produit » (spec § 4.6), so that the names and lines of the map stay dark under its colours.
     */
    fun initial(
        config: LayerConfig,
        source: TileSource?,
    ): LayerConfig =
        when (dataSetOf(source)) {
            DataSet.NETWORK -> config.copy(blend = BlendMode.MULTIPLY)
            DataSet.QUIET_ZONES, null -> config
        }

    /**
     * The short credit of [layer] in the credits of the map (spec § 3.1): « ARCEP » for the ARCEP map, « ANFR » for
     * what is computed from the antennas, the source's own copyright for anything else.
     */
    fun copyright(
        layer: LayerConfig,
        source: TileSource,
    ): String? =
        when (dataSetOf(source)) {
            DataSet.NETWORK -> {
                if (NetworkParams.mode(DataParams.parse(layer.dataParams)) == NetworkParams.Mode.ARCEP) {
                    "ARCEP"
                } else {
                    "ANFR"
                }
            }

            else -> {
                source.copyright
            }
        }
}

/**
 * What a section of the « Légende » panel shows (spec § 3.6): a data set of this spec, or a layer that another design
 * computes on the phone: the avalanche risk and IGN Pentes « selon le bulletin » (`slope-zone-maps.md` § 5.12), the sun
 * layer « Ombre du soleil » (`relief-soleil-vue.md` § 13).
 */
enum class LegendKind(
    /**
     * True for a layer that shows a banner of its own on the map (`slope-zone-maps.md` § 5.6, § 5.9): while the
     * « Légende » pill is on screen, the banner gives way to the section; when such layers are the only data layers
     * drawn, they keep their banner and there is no pill (choice 19 a, answer « Pente 21 » a).
     */
    val hasBanner: Boolean = false,
) {
    /** « Ombre du soleil »: the shadow of the relief now, and the sun ahead. */
    SUN,

    /** Mobile network coverage (P41.12). */
    NETWORK,

    /** Quiet zones for wildlife (P41.13). */
    QUIET_ZONES,

    /** « Risque d'avalanche »: the levels of the bulletin on the slopes. */
    RISK(hasBanner = true),

    /** IGN Pentes « selon le bulletin »: a layer of the user whose opacity follows the bulletin. */
    SLOPES(hasBanner = true),
}

/** One section of the « Légende » panel: a data layer of the stack drawn at the zoom of the map (spec § 3.6). */
data class LegendSection(
    val layerId: String,
    val kind: LegendKind,
    val params: DataParams,
    /** The opacity of the layer, 0 to 1: IGN Pentes « selon le bulletin » keeps it where the bulletin marks nothing. */
    val opacity: Float = 1f,
) {
    /** The data set of this spec the section shows; null for the layers of the other designs. */
    val dataSet: DataSet?
        get() =
            when (kind) {
                LegendKind.NETWORK -> DataSet.NETWORK
                LegendKind.QUIET_ZONES -> DataSet.QUIET_ZONES
                LegendKind.SUN, LegendKind.RISK, LegendKind.SLOPES -> null
            }
}

object DataLegend {
    /**
     * The source of the sun layer « Ombre du soleil » (`relief-soleil-vue.md` § 13), not in the catalogue yet: the id
     * of the shadow tiles of the relief (`ReliefTiles.SHADOW_SOURCE_ID`, kept equal to it by a test of `:data`).
     */
    const val SUN_SOURCE_ID = "relief-shadow"

    /**
     * The sections of the legend, from the top of the stack down (the order the user set, answer 20): one per data
     * layer that is visible and drawn at the displayed zoom [displayedZoom] on [today] (out of its season, P41.2.4, a
     * layer is not drawn; `null` = every layer in season). A hidden layer has none.
     */
    fun sections(
        stack: LayerStack,
        displayedZoom: Double,
        find: (String) -> TileSource?,
        today: LocalDate? = null,
    ): List<LegendSection> =
        stack.topToBottom().mapNotNull { layer ->
            val kind = kindOf(layer, find(layer.sourceId)) ?: return@mapNotNull null
            if (!layer.visible || !LayerSeason.isDrawnAt(layer, displayedZoom, today)) return@mapNotNull null
            LegendSection(layer.id, kind, DataParams.parse(layer.dataParams), layer.opacity)
        }

    /**
     * The kind of section of [layer], drawn from [source]; null for a layer without one: a map, a layer of the user,
     * IGN Pentes that does not follow the bulletin, a source missing from the catalogue.
     */
    fun kindOf(
        layer: LayerConfig,
        source: TileSource?,
    ): LegendKind? =
        when {
            source == null -> {
                null
            }

            source.id == RiskLayer.SOURCE_ID -> {
                LegendKind.RISK
            }

            source.id == BulletinTargets.IGN_SLOPES -> {
                if (layer.bulletinOpacity) LegendKind.SLOPES else null
            }

            source.id == SUN_SOURCE_ID -> {
                LegendKind.SUN
            }

            else -> {
                when (DataLayers.dataSetOf(source)) {
                    DataSet.NETWORK -> LegendKind.NETWORK
                    DataSet.QUIET_ZONES -> LegendKind.QUIET_ZONES
                    null -> null
                }
            }
        }

    /**
     * Whether the « Légende » pill shows: as soon as a section is that of a layer without a banner of its own; the
     * layers with one (the avalanche risk, IGN Pentes « selon le bulletin ») alone keep their banner and get no pill
     * (choice 19 a, answer « Pente 21 » a).
     */
    fun showsPill(sections: List<LegendSection>): Boolean = sections.any { !it.kind.hasBanner }
}
