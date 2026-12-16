package fr.toolmap.lora

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.le.ScanResult
import android.companion.AssociationInfo
import android.companion.AssociationRequest
import android.companion.BluetoothLeDeviceFilter
import android.companion.CompanionDeviceManager
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.IntentCompat
import fr.toolmap.core.eventlog.EventLog
import fr.toolmap.core.problem.catchExpected
import java.util.regex.Pattern

/** How a search for a radio ended, when it found none. */
enum class AssociationProblem { NONE_FOUND, UNAVAILABLE }

/**
 * « Chercher la radio » (`img/i1-2.png`): the list of Android (association of a companion device) with only the radios
 * whose Bluetooth name starts with « MeshCore- », no location asked; then « Appareils à proximité » (Android 12 and
 * later), asked once a radio is chosen; [onAssociated] gets its address and name. Returns what starts the search.
 */
@Composable
fun rememberRadioAssociation(
    onAssociated: (address: String, name: String?) -> Unit,
    onProblem: (AssociationProblem) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val associated by rememberUpdatedState(onAssociated)
    val problem by rememberUpdatedState(onProblem)
    var chosen by remember { mutableStateOf<Pair<String, String?>?>(null) }
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
            // Refused: the radio is kept, its page says so and asks again (« Autoriser »).
            chosen?.let { (address, name) -> associated(address, name) }
            chosen = null
        }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            val device = result.data?.let(::readDevice)
            if (device == null) {
                EventLog.event("lora.associate.none", "code" to result.resultCode)
                return@rememberLauncherForActivityResult
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                chosen = device
                permission.launch(Manifest.permission.BLUETOOTH_CONNECT)
            } else {
                associated(device.first, device.second)
            }
        }
    return {
        val launched =
            associate(context, onFailure = { problem(AssociationProblem.NONE_FOUND) }) { sender ->
                picker.launch(IntentSenderRequest.Builder(sender).build())
            }
        if (!launched) problem(AssociationProblem.UNAVAILABLE)
    }
}

/** Asks Android for the list; `false` when this phone cannot associate a companion device. */
private fun associate(
    context: Context,
    onFailure: () -> Unit,
    show: (IntentSender) -> Unit,
): Boolean {
    val cdm = context.getSystemService(CompanionDeviceManager::class.java) ?: return false
    val filter = BluetoothLeDeviceFilter.Builder().setNamePattern(Pattern.compile(NAME_PATTERN)).build()
    val request = AssociationRequest.Builder().addDeviceFilter(filter).setSingleDevice(false).build()
    val callback =
        object : CompanionDeviceManager.Callback() {
            @Deprecated("Android 12 and earlier")
            override fun onDeviceFound(sender: IntentSender) = show(sender)

            override fun onAssociationPending(sender: IntentSender) = show(sender)

            override fun onAssociationCreated(info: AssociationInfo) {
                EventLog.event("lora.associate.created")
            }

            override fun onFailure(error: CharSequence?) {
                EventLog.event("lora.associate.failed", "why" to error?.toString())
                onFailure()
            }
        }
    return catchExpected("lora.associate", IllegalStateException::class, SecurityException::class) {
        @Suppress("DEPRECATION")
        cdm.associate(request, callback, null)
    }.isSuccess
}

/** The address and Bluetooth name of the radio chosen in the list. */
@SuppressLint("MissingPermission")
private fun readDevice(data: Intent): Pair<String, String?>? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val info =
            IntentCompat.getParcelableExtra(
                data,
                CompanionDeviceManager.EXTRA_ASSOCIATION,
                AssociationInfo::class.java,
            )
        val address = info?.deviceMacAddress?.toString()?.uppercase()
        if (address != null) return address to info.displayName?.toString()
    }
    @Suppress("DEPRECATION")
    val extra = CompanionDeviceManager.EXTRA_DEVICE
    IntentCompat.getParcelableExtra(data, extra, ScanResult::class.java)?.let {
        return it.device.address to it.scanRecord?.deviceName
    }
    IntentCompat.getParcelableExtra(data, extra, BluetoothDevice::class.java)?.let { return it.address to null }
    return null
}

/** The radios of MeshCore name themselves « MeshCore- » and their name (§ 4.2). */
private const val NAME_PATTERN = "MeshCore-.*"
