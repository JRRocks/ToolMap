package fr.toolmap.received

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.toolmap.core.eventlog.EventLog
import fr.toolmap.core.geo.ExtractedPositions
import fr.toolmap.core.geo.PositionExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** A text received from another app, and the positions found in it (P41.10). */
data class ReceivedText(
    /** The text as received (shortened to what was read), for the quote of the sheet and the waypoint description. */
    val text: String,
    val found: ExtractedPositions,
    /** The position whose sheet is open, when the text has several; always 0 for a single position. */
    val selected: Int? = if (found.positions.size == 1) 0 else null,
    /** Grows with each text, so that the map moves to every new one, even the same text again. */
    val serial: Long,
    /** Pixels of the screen under the open sheet (its card and drag handle included): the map frames the markers above. */
    val sheetPx: Int = 0,
)

/**
 * The position received from another app (P41.10.4, docs/specs/sans-reseau.md § 2): « Partager » a text, « Ouvrir avec »
 * a `geo:` link, the selected text of an app, the ToolMap page and its `toolmap://p` button. The text is read off the
 * main thread, without any network access (ADR-200); nothing is saved until the user asks.
 */
@HiltViewModel
class ReceivedViewModel
    @Inject
    constructor() : ViewModel() {
        private val mutableState = MutableStateFlow<ReceivedText?>(null)
        val state: StateFlow<ReceivedText?> = mutableState.asStateFlow()
        private var serial = 0L

        fun receive(text: String) {
            val next = ++serial
            viewModelScope.launch {
                val shown = text.take(PositionExtractor.MAX_LENGTH)
                val found = withContext(Dispatchers.Default) { PositionExtractor.extract(text) }
                // The rest of a longer text is not read, and said so in the log (never the text: it is private).
                EventLog.event(
                    "intent.position",
                    "found" to found.positions.size,
                    "truncated" to found.truncated,
                    "unresolved" to (found.unresolved != null),
                )
                if (next == serial) mutableState.value = ReceivedText(shown, found, serial = next)
            }
        }

        /** Opens the sheet of position [index] of the list (several positions, question 3 A). */
        fun select(index: Int?) {
            mutableState.update { it?.copy(selected = index) }
        }

        /** The height of the open sheet, measured once drawn. */
        fun sheetHeight(px: Int) {
            mutableState.update { if (it == null || it.sheetPx == px) it else it.copy(sheetPx = px) }
        }

        /** The sheet is closed: the provisional marker goes with it. */
        fun dismiss() {
            mutableState.value = null
        }
    }
