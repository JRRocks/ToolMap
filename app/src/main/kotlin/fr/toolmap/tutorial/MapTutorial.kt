package fr.toolmap.tutorial

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import fr.toolmap.core.layers.Workspaces
import fr.toolmap.core.maps.CatalogEntry
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.tutorial.CountryArea
import fr.toolmap.core.tutorial.RecommendedMaps
import fr.toolmap.core.tutorial.TutorialAssets
import fr.toolmap.core.tutorial.TutorialFlow
import fr.toolmap.core.tutorial.TutorialPanel
import fr.toolmap.core.tutorial.TutorialStep
import fr.toolmap.core.tutorial.TutorialSteps
import fr.toolmap.core.tutorial.WelcomeCountry
import fr.toolmap.core.tutorial.WelcomeMap
import fr.toolmap.data.tutorial.TutorialDownloader
import fr.toolmap.map.MapViewModel
import fr.toolmap.maps.CatalogKeyDialog
import fr.toolmap.maps.MapsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import java.io.File

/** No tutorial shows. */
private const val NO_TUTORIAL = -2

/**
 * Where the tutorial of a first installation is, or which line of the guide plays alone (P41.17.2, P41.17.3); kept
 * across a rotation. The pictures downloaded for the steps live here while the tutorial shows (§ 3.4).
 */
@Stable
class TutorialState internal constructor(
    /** The tutorial shows at this start: a first installation whose welcome was never seen (§ 3.5). */
    val atStart: Boolean,
    private val index: MutableIntState,
    private val line: MutableState<String?>,
    country: MutableState<WelcomeCountry>,
    welcomeKey: MutableState<String>,
    started: MutableState<Boolean>,
) {
    internal var country by country
    internal var welcomeKey by welcomeKey
    internal var started by started
    internal val images = mutableStateMapOf<String, File>()
    internal var downloading by mutableStateOf(false)
    internal val noPicture = mutableStateListOf<TutorialStep>()

    /** What shows: the tour from its welcome, a line of the guide, or nothing. */
    val flow: TutorialFlow?
        get() =
            when {
                line.value != null -> TutorialFlow.line(TutorialStep.valueOf(line.value!!))
                index.intValue == NO_TUTORIAL -> null
                else -> TutorialFlow.tour().copy(index = index.intValue)
            }

    fun set(flow: TutorialFlow) {
        if (flow.single) {
            line.value = flow.step?.name
            index.intValue = NO_TUTORIAL
        } else {
            line.value = null
            index.intValue = flow.index
        }
    }

    internal fun clear() {
        line.value = null
        index.intValue = NO_TUTORIAL
        images.clear()
    }
}

@Composable
fun rememberTutorialState(welcomeSeen: Boolean): TutorialState {
    val context = LocalContext.current
    val atStart = rememberSaveable { TutorialLaunch.showTutorial(context, welcomeSeen) }
    val index = rememberSaveable { mutableIntStateOf(if (atStart) TutorialFlow.WELCOME else NO_TUTORIAL) }
    val line = rememberSaveable { mutableStateOf<String?>(null) }
    val country = rememberSaveable { mutableStateOf(RecommendedMaps.DEFAULT_COUNTRY) }
    val key = rememberSaveable { mutableStateOf(RecommendedMaps.recommended(RecommendedMaps.DEFAULT_COUNTRY).key) }
    val started = rememberSaveable { mutableStateOf(false) }
    return remember { TutorialState(atStart, index, line, country, key, started) }
}

/**
 * The tutorial on the map screen (P41.17.2, P41.17.3): the welcome and its maps, the steps over the panels that
 * [showPanel] opens, « Changer », the key of a map that needs one. [onGuide] reopens the list of the guide.
 */
@Composable
fun MapTutorial(
    state: TutorialState,
    vm: MapViewModel,
    maps: MapsViewModel,
    covered: Boolean,
    bottomPadding: Dp,
    showPanel: (TutorialPanel) -> Unit,
    onGuide: () -> Unit,
    showArea: (area: CountryArea, bottomPx: Int) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val targets = LocalTutorialTargets.current ?: remember { TutorialTargets() }
    var askCountry by remember { mutableStateOf(false) }
    val windowHeight = LocalView.current.rootView.height
    var welcomeTop by remember { mutableFloatStateOf(0f) }
    var keyEntry by remember { mutableStateOf<Pair<CatalogEntry, WelcomeMap>?>(null) }

    // « Terminer », « Passer le tuto », « OK », Back from the welcome: what the tutorial opened closes, and its pictures
    // go (§ 3.4).
    fun end() {
        state.clear()
        showPanel(TutorialPanel.NONE)
        scope.launch(Dispatchers.IO) { TutorialDownloader.clear(TutorialDownloader.folder(context.cacheDir)) }
    }

    // A map of the welcome shows at once behind it (§ 3.3): a favorite applied, or one map of the catalogue alone.
    fun choose(map: WelcomeMap) {
        when (map) {
            is WelcomeMap.Favorite -> {
                Workspaces.builtin.firstOrNull {
                    it.id == map.workspaceId
                }?.let { vm.applyWorkspace(it, announce = false) }
                state.welcomeKey = map.key
            }

            is WelcomeMap.Source -> {
                val known = vm.sources.value.any { it.id == map.sourceId }
                val entry = maps.onlineCatalog.flatMap { it.entries }.firstOrNull { it.source.id == map.sourceId }
                when {
                    known -> {
                        vm.showOnlyMap(map.sourceId)
                        state.welcomeKey = map.key
                    }

                    entry == null -> {
                        Problems.unexpected("tutorial.welcome.map", "map not found", "map" to map.sourceId)
                    }

                    entry.keyParams.isEmpty() -> {
                        maps.addFromCatalog(entry, emptyMap())
                        vm.showOnlyMap(map.sourceId)
                        state.welcomeKey = map.key
                    }

                    else -> {
                        keyEntry = entry to map
                    }
                }
            }
        }
    }

    LaunchedEffect(state.atStart) {
        if (!state.atStart || state.started) return@LaunchedEffect
        state.started = true
        // Seen as soon as it shows: an interrupted tutorial does not come back (§ 3.5).
        vm.updateSettings { it.copy(welcomeSeen = true) }
        choose(RecommendedMaps.recommended(state.country))
        val queue = TutorialAssets.queue(TutorialSteps.all())
        if (queue.isNotEmpty()) {
            state.downloading = true
            withContext(Dispatchers.IO) {
                val downloader = TutorialDownloader(OkHttpClient(), TutorialDownloader.folder(context.cacheDir))
                for (asset in queue) {
                    val file = downloader.fetch(asset) ?: continue
                    withContext(Dispatchers.Main) { state.images[asset.name] = file }
                }
            }
            state.downloading = false
        }
    }
    val flow = state.flow
    LaunchedEffect(flow?.step, flow?.single, flow?.atWelcome) {
        if (flow != null) showPanel(flow.step?.panel ?: TutorialPanel.NONE)
    }
    if (flow != null && !covered) {
        TutorialLayer(
            flow = flow,
            targets = targets,
            bottomPadding = bottomPadding,
            welcome =
                WelcomeState(
                    country = state.country,
                    chosen =
                        RecommendedMaps.all.firstOrNull {
                            it.key == state.welcomeKey
                        } ?: RecommendedMaps.RANDO_ETE,
                    onChoose = ::choose,
                    onChangeCountry = { askCountry = true },
                    onTop = { welcomeTop = it },
                ),
            pictureOf = { step ->
                val asset = step.illustration?.let(TutorialAssets.published::get)
                val file = asset?.let { state.images[it.name] }
                when {
                    flow.single || asset == null || step in state.noPicture -> StepPicture.None
                    file != null -> StepPicture.Ready(file, asset.credit)
                    state.downloading -> StepPicture.Coming
                    else -> StepPicture.None
                }
            },
            onNoRoom = { step -> if (step !in state.noPicture) state.noPicture += step },
            onFlow = { next -> if (next == null) end() else state.set(next) },
            onGuide = {
                end()
                onGuide()
            },
        )
    }
    if (askCountry) {
        CountryDialog(
            current = state.country,
            onChoose = { country ->
                askCountry = false
                state.country = country
                choose(RecommendedMaps.recommended(country))
                // The maps of the country show behind the welcome, in the part of the map left above it.
                RecommendedMaps.area(country)?.let {
                    showArea(it, (windowHeight - welcomeTop).toInt().coerceAtLeast(0))
                }
            },
            onDismiss = { askCountry = false },
        )
    }
    keyEntry?.let { (entry, map) ->
        CatalogKeyDialog(
            entry = entry,
            onConfirm = { keys ->
                keyEntry = null
                maps.addFromCatalog(entry, keys)
                vm.showOnlyMap(entry.source.id)
                state.welcomeKey = map.key
            },
            onDismiss = { keyEntry = null },
        )
    }
}
