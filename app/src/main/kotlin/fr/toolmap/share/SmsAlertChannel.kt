package fr.toolmap.share

import fr.toolmap.core.p2p.PeerFix
import fr.toolmap.core.sms.SmsAlertCancel
import fr.toolmap.core.sms.SmsAlertLine
import kotlinx.coroutines.flow.StateFlow

/**
 * The alert to the group also by SMS to the chosen contacts (P41.9.5, docs/specs/sans-reseau.md § 3.4): told by the
 * [ShareController] as the alert starts, as the position moves and as the alert is cancelled.
 */
interface SmsAlertChannel {
    /** What the card of the alert in progress says of the SMS; `null`: nothing to say. */
    val line: StateFlow<SmsAlertLine?>

    /** The names of the contacts the next alert goes to by SMS; empty while the setting is off or not allowed. */
    fun recipients(): List<String>

    /** The alert starts, with the last known position (`null`: it goes with the first one). */
    fun start(
        message: String,
        fix: PeerFix?,
    )

    /** A new position of this device while sharing. */
    fun position(fix: PeerFix)

    /** What « Annuler l'alerte ? » says of the SMS, `null` without SMS. */
    fun cancelPreview(): SmsAlertCancel?

    /** « Annuler l'alerte »: the end goes to the contacts who got the alert. */
    fun cancel()
}
