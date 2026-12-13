package fr.toolmap.core.sms

import fr.toolmap.core.track.Geodesy

/** A contact the alert also goes to by SMS (§ 3.4): chosen in the phone, kept on it only. */
data class SmsAlertContact(
    val name: String,
    val number: String,
)

/** A position the SMS carry: its link already written ([SmsText.link]). */
data class SmsAlertFix(
    val lat: Double,
    val lon: Double,
    val link: String,
)

/** What a SMS says. */
enum class SmsAlertKind { ALERT, MOVED, END }

/** One SMS to send now: [id] comes back with its result ([SmsAlertPlan.onResult]). */
data class SmsAlertSend(
    val id: Long,
    val contact: SmsAlertContact,
    val kind: SmsAlertKind,
    val text: String,
)

/** What came of a SMS, from the `sentIntent` of `SmsManager`. */
enum class SmsAlertResult {
    SENT,

    /** No mobile network (`RESULT_ERROR_NO_SERVICE`, `RESULT_ERROR_RADIO_OFF`): it waits for the network. */
    NO_SERVICE,

    /** Any other failure: tried again after 1 min, 5 min, then every 15 min. */
    FAILED,
}

/** What the card of the alert in progress says of the SMS (`img/n12-8e*.png`, `img/n12-8f.png`). */
sealed interface SmsAlertLine {
    /** « SMS envoyé à Maison et Gardien du refuge ». */
    data class Sent(
        val names: List<String>,
    ) : SmsAlertLine

    /** « Position envoyée par SMS à 14:47 ». */
    data class PositionSent(
        val atMs: Long,
    ) : SmsAlertLine

    /** « SMS en attente du réseau mobile ». */
    data object WaitingNetwork : SmsAlertLine

    /** « SMS non envoyé à Gardien du refuge · nouvel essai ». */
    data class Failed(
        val names: List<String>,
    ) : SmsAlertLine
}

/** What « Annuler l'alerte ? » says (`img/n12-8f*.png`): who will get the end, whose alert will never go. */
data class SmsAlertCancel(
    val endTo: List<String>,
    val notSent: List<String>,
)

/**
 * The SMS of one alert to the chosen contacts (docs/specs/sans-reseau.md § 3.4, question 10 A and 22 A), without any
 * Android: what to send, when, and what the screens say of it. The alert goes to each contact as the alert starts; a new
 * position after a move of more than [MOVE_METERS] since the last position sent, at most every [MOVE_EVERY_MS], for
 * [MOVE_FOR_MS] at most; the end, on cancel, only to the contacts who got the alert. Without mobile network a SMS waits
 * (tried again every [NETWORK_RETRY_MS], which costs nothing without service); another failure is tried again after
 * [RETRY_MS]. One position waits at most per contact: a newer one replaces it.
 */
class SmsAlertPlan(
    contacts: List<SmsAlertContact>,
    message: String?,
    fix: SmsAlertFix,
    private val startMs: Long,
) {
    private enum class State { DUE, SENDING, WAITING_NETWORK, RETRY, SENT, DROPPED }

    private inner class Item(
        val contact: SmsAlertContact,
        val kind: SmsAlertKind,
        var text: String,
    ) {
        var state = State.DUE
        var id = 0L
        var failures = 0
        var nextMs = 0L
    }

    private val message = message?.trim()?.takeIf { it.isNotEmpty() }
    private val contacts = contacts.distinctBy { SmsRecipients.key(it.number) }
    private val items = this.contacts.map { Item(it, SmsAlertKind.ALERT, SmsText.alert(this.message, fix.link)) }
    private val moved = HashMap<SmsAlertContact, Item>()
    private val ends = ArrayList<Item>()
    private var nextId = 1L
    private var lastFix = fix
    private var lastPositionMs = startMs
    private var positionSentMs: Long? = null

    /** « Annuler l'alerte » was touched: only the ends still go. */
    var cancelled = false
        private set

    /** The alert has a contact at all. */
    val isEmpty: Boolean get() = contacts.isEmpty()

    private fun all(): List<Item> = items + moved.values + ends

    private fun alertOf(contact: SmsAlertContact) = items.first { it.contact == contact }

    /** The SMS to send at [nowMs]: the new ones, and those whose retry time came. Each is marked as being sent. */
    fun due(nowMs: Long): List<SmsAlertSend> =
        all()
            .filter {
                it.state == State.DUE ||
                    ((it.state == State.RETRY || it.state == State.WAITING_NETWORK) && nowMs >= it.nextMs)
            }.map { item ->
                item.state = State.SENDING
                item.id = nextId++
                SmsAlertSend(item.id, item.contact, item.kind, item.text)
            }

    /** The earliest time a waiting SMS is tried again, `null` when none waits. */
    fun nextRetryMs(): Long? =
        all().filter { it.state == State.RETRY || it.state == State.WAITING_NETWORK }.minOfOrNull { it.nextMs }

    /** The result of the SMS [id]. */
    fun onResult(
        id: Long,
        result: SmsAlertResult,
        nowMs: Long,
    ) {
        val item = all().firstOrNull { it.id == id && it.state == State.SENDING } ?: return
        if (cancelled && item.kind != SmsAlertKind.END) {
            // Cancelled while it went: its end follows only if it reached the contact; otherwise nothing more goes.
            item.state = if (result == SmsAlertResult.SENT) State.SENT else State.DROPPED
            if (item.kind == SmsAlertKind.ALERT && result == SmsAlertResult.SENT) ends += endFor(item.contact)
            return
        }
        when (result) {
            SmsAlertResult.SENT -> {
                item.state = State.SENT
                if (item.kind == SmsAlertKind.MOVED) positionSentMs = nowMs
            }

            SmsAlertResult.NO_SERVICE -> {
                item.state = State.WAITING_NETWORK
                item.nextMs = nowMs + NETWORK_RETRY_MS
            }

            SmsAlertResult.FAILED -> {
                item.state = State.RETRY
                item.nextMs = nowMs + RETRY_MS[minOf(item.failures, RETRY_MS.lastIndex)]
                item.failures++
            }
        }
    }

    /** The mobile network is back: what waits for it is due at once. */
    fun onNetwork() {
        all().filter { it.state == State.WAITING_NETWORK }.forEach { it.state = State.DUE }
    }

    /**
     * A new position during the alert: a SMS « nouvelle position » to each contact once it is more than [MOVE_METERS]
     * from the last position sent, [MOVE_EVERY_MS] after it, within [MOVE_FOR_MS] of the start. A contact whose alert
     * has not gone yet gets the new position in its alert instead. Returns whether the position goes.
     */
    fun onPosition(
        fix: SmsAlertFix,
        nowMs: Long,
    ): Boolean {
        if (cancelled || nowMs - startMs > MOVE_FOR_MS || nowMs - lastPositionMs < MOVE_EVERY_MS) return false
        if (Geodesy.distance(lastFix.lat, lastFix.lon, fix.lat, fix.lon) <= MOVE_METERS) return false
        lastFix = fix
        lastPositionMs = nowMs
        for (contact in contacts) {
            val alert = alertOf(contact)
            if (alert.state != State.SENT) {
                if (alert.state != State.SENDING) alert.text = SmsText.alert(message, fix.link)
                continue
            }
            val waiting = moved[contact]
            if (waiting != null && waiting.state != State.SENT && waiting.state != State.SENDING) {
                waiting.text = SmsText.alertMoved(fix.link)
                waiting.state = State.DUE
            } else {
                moved[contact] = Item(contact, SmsAlertKind.MOVED, SmsText.alertMoved(fix.link))
            }
        }
        return true
    }

    /** What « Annuler l'alerte ? » says now. */
    fun cancelPreview(): SmsAlertCancel {
        val (sent, notSent) = items.partition { it.state == State.SENT }
        return SmsAlertCancel(sent.map { it.contact.name }, notSent.map { it.contact.name })
    }

    /**
     * « Annuler l'alerte »: what waits never goes; the end goes to the contacts who got the alert, and only to them.
     * A SMS being sent at this moment counts as sent if its result says so: its end then follows ([onResult]).
     */
    fun cancel(): SmsAlertCancel {
        if (cancelled) return SmsAlertCancel(emptyList(), emptyList())
        val preview = cancelPreview()
        cancelled = true
        for (item in items + moved.values) {
            if (item.state != State.SENT && item.state != State.SENDING) item.state = State.DROPPED
        }
        items.filter { it.state == State.SENT }.forEach { ends += endFor(it.contact) }
        return preview
    }

    private fun endFor(contact: SmsAlertContact) = Item(contact, SmsAlertKind.END, SmsText.ALERT_END)

    /** Cancelled, and nothing left to send: the plan can go. */
    val done: Boolean get() = cancelled && all().all { it.state == State.SENT || it.state == State.DROPPED }

    /** What the card of the alert in progress says of the SMS; `null` while the first SMS are on their way. */
    fun line(): SmsAlertLine? {
        if (contacts.isEmpty()) return null
        val failed = (items + moved.values).filter { it.state == State.RETRY }
        if (failed.isNotEmpty()) return SmsAlertLine.Failed(failed.map { it.contact.name }.distinct())
        if ((items + moved.values).any { it.state == State.WAITING_NETWORK }) return SmsAlertLine.WaitingNetwork
        positionSentMs?.let { return SmsAlertLine.PositionSent(it) }
        val sent = items.filter { it.state == State.SENT }
        return if (sent.isEmpty()) null else SmsAlertLine.Sent(sent.map { it.contact.name })
    }

    companion object {
        const val MOVE_METERS = 100.0
        const val MOVE_EVERY_MS = 15 * 60_000L
        const val MOVE_FOR_MS = 8 * 60 * 60_000L
        const val NETWORK_RETRY_MS = 60_000L
        val RETRY_MS = listOf(60_000L, 5 * 60_000L, 15 * 60_000L)
    }
}
