package fr.toolmap.weather

import fr.toolmap.alert.AlertNotifier
import fr.toolmap.core.alert.AlertEvent
import fr.toolmap.data.weather.PressureDrop
import fr.toolmap.data.weather.PressureDropListener
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * The drop alerts of the weather barometer (P41.3.6, `docs/specs/barometer-weather.md` § 9.4): the notification
 * always, and the banner of the map when ToolMap is on screen at that moment (the notification goes all the same: the
 * screen can go off). [onPressureDrop] is called by the coroutine of the weather service, one episode of drop at a time
 * (§ 6.3).
 */
class PressureAlerts(
    private val notifier: AlertNotifier,
) : PressureDropListener {
    @Volatile private var onScreen = false

    private val mutableBanner = MutableStateFlow<AlertEvent.PressureDrop?>(null)

    /** The drop the banner of the map shows, until « Compris ». */
    val banner: StateFlow<AlertEvent.PressureDrop?> = mutableBanner.asStateFlow()

    /** Kept until the screens read it: the request can come before they start (ToolMap opened by the notification). */
    private val openChannel = Channel<Unit>(Channel.CONFLATED)

    /** The notification, or its « Voir la courbe », was touched: the « Baromètre » screen should show. */
    val openRequests: Flow<Unit> = openChannel.receiveAsFlow()

    override fun onPressureDrop(drop: PressureDrop) {
        val event = AlertEvent.PressureDrop(drop.changeHpa, drop.seaLevelHpa)
        notifier.raise(event)
        if (onScreen) mutableBanner.value = event
    }

    /** ToolMap came on screen ([shown]), or left it. */
    fun onScreen(shown: Boolean) {
        onScreen = shown
    }

    /** « Compris »: the banner closes and the notification goes. */
    fun dismiss() {
        mutableBanner.value = null
        notifier.clearPressureDrop()
    }

    /** The notification was touched ([ACTION_OPEN]): it goes (« Voir la courbe » leaves it), and the curve shows. */
    fun requestOpen() {
        notifier.clearPressureDrop()
        openChannel.trySend(Unit)
    }

    companion object {
        /** The action of the intent of the notification: opens the « Baromètre » screen. */
        const val ACTION_OPEN = "fr.toolmap.weather.OPEN"
    }
}
