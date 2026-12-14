package fr.toolmap.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.toolmap.R
import fr.toolmap.core.geo.Bounds
import fr.toolmap.core.geo.LonLat
import fr.toolmap.core.search.CoordinateQuery
import fr.toolmap.core.search.LibraryItem
import fr.toolmap.core.search.LibraryKind
import fr.toolmap.core.search.LocalSearch
import fr.toolmap.core.search.SearchResult
import fr.toolmap.core.search.SearchSource
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.core.track.Waypoint
import fr.toolmap.core.track.WaypointNames
import fr.toolmap.data.elevation.ElevationCompleter
import fr.toolmap.data.search.Geocoder
import fr.toolmap.data.search.ProviderFailure
import fr.toolmap.data.tiles.OfflineMode
import fr.toolmap.data.tracks.TrackLibrary
import fr.toolmap.data.tracks.TrackRepository
import fr.toolmap.map.UiMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

/** What « Nouveau waypoint » opens with, for a place found by the search or received in a text (P41.10). */
data class WaypointPrefill(
    val lat: Double,
    val lon: Double,
    val name: String,
    val description: String,
    /** Metres, when the text gave it; otherwise the dialog asks the terrain. */
    val altitude: Double?,
)

/** What the search screen shows. */
data class SearchUi(
    val query: String = "",
    /** A typed position, then the user's own items: instant, nothing leaves the phone. */
    val here: List<SearchResult> = emptyList(),
    /** What the geocoders found for the text last submitted. */
    val online: List<SearchResult> = emptyList(),
    val searching: Boolean = false,
    /** The text was submitted and the answer is in (found or not). */
    val searched: Boolean = false,
    /** The text was submitted in offline mode: nothing was sent. */
    val skippedOffline: Boolean = false,
    val failures: List<ProviderFailure> = emptyList(),
)

/**
 * Search for a place (feature P9.1): a position typed in the box, the user's own tracks, routes and waypoints (live,
 * as the text changes), and the geocoders (only when the user submits: never while typing, never in offline mode).
 */
@HiltViewModel
class SearchViewModel
    @Inject
    constructor(
        private val repository: TrackRepository,
        private val geocoder: Geocoder,
        private val offline: OfflineMode,
        private val completer: ElevationCompleter,
    ) : ViewModel() {
        private val mutableUi = MutableStateFlow(SearchUi())
        val ui: StateFlow<SearchUi> = mutableUi.asStateFlow()

        private val mutableMessages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 4)
        val messages: SharedFlow<UiMessage> = mutableMessages.asSharedFlow()

        private val mutableCenter = MutableStateFlow<Pair<Double, Double>?>(null)

        /** The map centre when the screen opened (latitude, longitude), for the distance shown on each result. */
        val center: StateFlow<Pair<Double, Double>?> = mutableCenter.asStateFlow()

        private val mutableHere = MutableStateFlow<Pair<Double, Double>?>(null)

        /** The user's position when the screen opened, if known: the distance of a position typed or pasted (a4-2d). */
        val here: StateFlow<Pair<Double, Double>?> = mutableHere.asStateFlow()

        private var items: List<LibraryItem> = emptyList()
        private var near: LonLat? = null
        private var job: Job? = null

        init {
            viewModelScope.launch {
                repository.library.collect { library ->
                    items = library.toItems()
                    refreshHere()
                }
            }
        }

        /** The screen opens: the map centre favours the places close to it. */
        fun open(
            lat: Double,
            lon: Double,
            here: Pair<Double, Double>? = null,
        ) {
            near = LonLat(lon, lat)
            mutableCenter.value = lat to lon
            mutableHere.value = here
        }

        fun onQueryChange(text: String) {
            job?.cancel()
            mutableUi.update { SearchUi(query = text) }
            refreshHere()
        }

        /** The user asked for the geocoders (keyboard "search"). */
        fun submit() {
            val text = mutableUi.value.query.trim()
            if (text.isEmpty()) return
            job?.cancel()
            if (offline.isOffline()) {
                mutableUi.update {
                    it.copy(online = emptyList(), searching = false, searched = false, skippedOffline = true)
                }
                return
            }
            mutableUi.update {
                it.copy(
                    searching = true,
                    searched = false,
                    skippedOffline = false,
                    failures = emptyList(),
                    online = emptyList(),
                )
            }
            job =
                viewModelScope.launch {
                    val outcome = geocoder.search(text, near, Locale.getDefault().language)
                    mutableUi.update {
                        if (it.query.trim() != text) {
                            it
                        } else {
                            it.copy(
                                online = outcome.results,
                                failures = outcome.failures,
                                searching = false,
                                searched = true,
                            )
                        }
                    }
                }
        }

        /**
         * What « Enregistrer comme waypoint… » fills in « Nouveau waypoint » (P41.10.3, question 16 A): the name from
         * the text (« parking ») or from the result, else the next « Waypoint N »; the text in the description for a
         * position found in a sentence, the result's own words for a place; the altitude the text gives, if any.
         */
        fun draftFor(
            result: SearchResult,
            prefix: String,
            numbered: (prefix: String, number: Int) -> String,
        ): WaypointPrefill {
            val name =
                result.title.takeIf { it.isNotBlank() }
                    ?: numbered(
                        prefix,
                        WaypointNames.nextNumber(
                            items.filter {
                                it.kind == LibraryKind.WAYPOINT
                            }.map { it.name },
                            prefix,
                        ),
                    )
            val description =
                when {
                    result.inText != null -> mutableUi.value.query.trim()
                    result.source == SearchSource.COORDINATES -> ""
                    else -> result.subtitle
                }
            return WaypointPrefill(result.lat, result.lon, name, description, result.inText?.altitude)
        }

        suspend fun terrainElevation(
            lat: Double,
            lon: Double,
        ): Double? = completer.fill(listOf(listOf(TrackPoint(lat, lon)))).segments[0][0].ele

        /** Keeps the waypoint filled in « Nouveau waypoint » in the library. */
        fun saveWaypoint(waypoint: Waypoint) {
            viewModelScope.launch {
                repository.createWaypoint(waypoint)
                mutableMessages.tryEmit(UiMessage(R.string.waypoint_saved))
            }
        }

        private fun refreshHere() {
            val query = mutableUi.value.query
            val positions = CoordinateQuery.resolveAll(query)
            val found = LocalSearch.search(query, items)
            // The library may answer from another thread: what was found for a text since changed is dropped.
            mutableUi.update { if (it.query == query) it.copy(here = positions + found) else it }
        }

        private fun TrackLibrary.toItems(): List<LibraryItem> =
            tracks.map {
                LibraryItem(
                    LibraryKind.TRACK,
                    it.id,
                    it.name,
                    listOfNotNull(it.cmt, it.desc).joinToString("\n"),
                    (it.minLat + it.maxLat) / 2,
                    (it.minLon + it.maxLon) / 2,
                    Bounds(it.minLon, it.minLat, it.maxLon, it.maxLat),
                )
            } +
                routes.map {
                    LibraryItem(
                        LibraryKind.ROUTE,
                        it.id,
                        it.name,
                        listOfNotNull(it.cmt, it.desc).joinToString("\n"),
                        (it.minLat + it.maxLat) / 2,
                        (it.minLon + it.maxLon) / 2,
                        Bounds(it.minLon, it.minLat, it.maxLon, it.maxLat),
                    )
                } +
                waypoints.map {
                    LibraryItem(
                        LibraryKind.WAYPOINT,
                        it.id,
                        it.name,
                        listOfNotNull(it.cmt, it.desc).joinToString("\n"),
                        it.lat,
                        it.lon,
                    )
                }
    }
