package fr.toolmap.datalayers

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import fr.toolmap.core.problem.catchExpected
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Whether the phone has a network now (Wi-Fi or mobile data), followed for the whole life of the app: « Calculer ici »
 * and « Télécharger » are greyed without it, as with the offline mode of ToolMap (spec § 3.5, essai du 2026-12-14).
 */
class DeviceNetwork(
    val online: StateFlow<Boolean>,
) {
    companion object {
        /** The default network of Android, from a callback registered once. */
        fun of(context: Context): DeviceNetwork {
            val connectivity =
                context.getSystemService(ConnectivityManager::class.java)
                    ?: return DeviceNetwork(MutableStateFlow(true))
            val state = MutableStateFlow(connectivity.activeNetwork != null)
            val callback =
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        state.value = true
                    }

                    override fun onLost(network: Network) {
                        state.value = connectivity.activeNetwork.let { it != null && it != network }
                    }
                }
            // A refusal of the system leaves the state read at the start (and the offline mode of ToolMap).
            catchExpected("donnees.reseau.connexion", SecurityException::class) {
                connectivity.registerDefaultNetworkCallback(callback)
            }
            return DeviceNetwork(state.asStateFlow())
        }
    }
}
