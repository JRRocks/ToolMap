package fr.toolmap.smsshare

import android.content.Context
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.toolmap.core.sms.SmsRecipient
import fr.toolmap.core.sms.SmsRecipients
import fr.toolmap.core.sms.SmsText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** The position of the phone as the screen « Partager ma position » shows it: the GPS, never the map centre. */
data class SharedFix(
    val lat: Double,
    val lon: Double,
    val accuracyMeters: Double?,
    val altitudeMeters: Double?,
    val altitudeFromBarometer: Boolean,
    /** When the position was read, Unix milliseconds. */
    val timeMillis: Long,
) {
    /** The SMS: the link of the page alone (ADR-201). */
    val link: String
        get() = SmsText.link(lat, lon, altitudeMeters, accuracyMeters, timeMillis / MILLIS)

    private companion object {
        const val MILLIS = 1000L
    }
}

/** What the screen shows. */
data class SharePositionUi(
    /** The last position of the GPS, `null` before the first one. */
    val fix: SharedFix? = null,
    /** The real-time position is off: « Activer la position ». */
    val locationOff: Boolean = false,
    val recipients: List<SmsRecipient> = emptyList(),
    /** The numbers ticked for the SMS, as [SmsRecipients.key]. */
    val checked: Set<String> = emptySet(),
)

/**
 * « Partager ma position » (P41.9.3, docs/specs/sans-reseau.md § 3.2): the position of the GPS, the link that will go,
 * the recent recipients (kept on this phone only, in their own preferences, outside any backup: third-party numbers).
 * Nothing is sent from here: the SMS app opens with the text ready, and the user sends it.
 */
@HiltViewModel
class SharePositionViewModel
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : ViewModel() {
        private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        private val mutableUi = MutableStateFlow(SharePositionUi())
        val ui: StateFlow<SharePositionUi> = mutableUi.asStateFlow()

        /** Asked by « Activer la position »: the map turns the real-time position on. */
        private val mutableLocationRequests = MutableStateFlow(0)
        val locationRequests: StateFlow<Int> = mutableLocationRequests.asStateFlow()

        /** The screen opens: the recipients are read, and those of the last SMS are ticked again. */
        fun open() {
            val list = SmsRecipients.decode(prefs.getString(KEY, null))
            val last = list.firstOrNull()?.lastSentMillis
            val checked =
                list.filter { last != null && it.lastSentMillis == last }.map { SmsRecipients.key(it.number) }.toSet()
            mutableUi.update { it.copy(recipients = list, checked = checked) }
        }

        /** The GPS position (from the map, while the screen is open); `null` with [locationOff] when it is off. */
        fun update(
            fix: SharedFix?,
            locationOff: Boolean,
        ) {
            mutableUi.update { ui -> ui.copy(fix = fix ?: ui.fix.takeIf { !locationOff }, locationOff = locationOff) }
        }

        fun requestLocation() {
            mutableLocationRequests.value++
        }

        fun toggle(number: String) {
            val key = SmsRecipients.key(number)
            mutableUi.update { it.copy(checked = if (key in it.checked) it.checked - key else it.checked + key) }
        }

        /** A contact picked in the contacts of Android: added and ticked. */
        fun pick(
            name: String,
            number: String,
        ) {
            if (SmsRecipients.key(number).removePrefix("+").isEmpty()) return
            save(SmsRecipients.add(mutableUi.value.recipients, SmsRecipient(name.ifBlank { number }, number)))
            mutableUi.update { it.copy(checked = it.checked + SmsRecipients.key(number)) }
        }

        /** Long press: the recipient is forgotten on this phone. */
        fun forget(number: String) {
            save(SmsRecipients.remove(mutableUi.value.recipients, number))
            mutableUi.update { it.copy(checked = it.checked - SmsRecipients.key(number)) }
        }

        /** « Ouvrir l'application SMS »: the numbers ticked, and their date of last sending. */
        fun sendingTo(nowMillis: Long): List<String> {
            val ui = mutableUi.value
            val numbers = ui.recipients.filter { SmsRecipients.key(it.number) in ui.checked }.map { it.number }
            if (numbers.isNotEmpty()) save(SmsRecipients.sent(ui.recipients, numbers, nowMillis))
            return numbers
        }

        private fun save(list: List<SmsRecipient>) {
            prefs.edit { putString(KEY, SmsRecipients.encode(list)) }
            mutableUi.update { it.copy(recipients = list) }
        }

        internal companion object {
            const val PREFS = "toolmap_sms_recipients"
            const val KEY = "recipients"
        }
    }
