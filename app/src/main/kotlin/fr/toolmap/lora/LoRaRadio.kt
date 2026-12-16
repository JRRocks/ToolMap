package fr.toolmap.lora

import android.Manifest
import android.companion.CompanionDeviceManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.toolmap.core.eventlog.EventLog
import fr.toolmap.core.meshcore.MeshCoreChannel
import fr.toolmap.core.meshcore.MeshCoreSession
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.share.RadioChannel
import fr.toolmap.share.RadioPrefs
import fr.toolmap.share.RadioSendMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/** How the radio is doing, as « Radio LoRa » shows it (`img/i1-1b.png`, `img/i1-4.png`). */
enum class RadioLink {
    /** No group open: the radio is let go. */
    IDLE,
    CONNECTING,
    CONNECTED,

    /** Off, out of reach of the Bluetooth, or held by the app of MeshCore: tried again later. */
    NOT_CONNECTED,

    /** « Appareils à proximité » refused (Android 12 and later). */
    NO_PERMISSION,

    /** The firmware is older than 1.15.0. */
    TOO_OLD,

    /** Every channel slot of the radio is taken. */
    NO_SLOT,
}

/** The radio of this phone, for the screens. */
data class RadioState(
    val prefs: RadioPrefs = RadioPrefs(),
    /** The Bluetooth name, « MeshCore-C3F2A91B07D4 ». */
    val btName: String? = null,
    /** The model the radio gives (« T1000-E »), kept from its last connection. */
    val model: String? = null,
    val link: RadioLink = RadioLink.IDLE,
    val batteryPercent: Int? = null,
    /** « EU/UK (Narrow) » when the radio is on a known preset. */
    val preset: String? = null,
    val version: String? = null,
) {
    /** « T1000-E », else the Bluetooth name. */
    val title: String? get() = model ?: btName
}

/**
 * The LoRa radio associated with this phone (P41.11): the Bluetooth pipe ([BleUartLink]), the conversation with the
 * radio ([MeshCoreSession]) on one thread, reconnection with growing waits, and its settings (of the phone, out of the
 * backup, like the alert by SMS).
 */
@Singleton
class LoRaRadio
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : RadioChannel {
        private val prefsFile = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        private val mutableState = MutableStateFlow(read())
        val state: StateFlow<RadioState> = mutableState.asStateFlow()

        override val prefs: RadioPrefs get() = state.value.prefs

        @Volatile
        override var ready: Boolean = false
            private set

        @Volatile
        override var busy: Boolean = false
            private set

        private val handler: Handler by lazy { Handler(HandlerThread("lora").apply { start() }.looper) }

        // Owned by the handler's thread.
        private var groupKey: ByteArray? = null
        private var onFrame: (ByteArray) -> Unit = {}
        private var onChange: () -> Unit = {}
        private var link: BleUartLink? = null
        private var session: MeshCoreSession? = null
        private var retryMs = FIRST_RETRY_MS
        private var generation = 0

        /** « Oublier cette radio » is taking the channel off: the radio is let go after it, not before. */
        private var forgetting = false

        override fun open(
            groupKey: ByteArray?,
            onFrame: (frame: ByteArray) -> Unit,
            onChange: () -> Unit,
        ) {
            handler.post {
                this.onFrame = onFrame
                this.onChange = onChange
                val same = groupKey != null && this.groupKey?.contentEquals(groupKey) == true && link != null
                this.groupKey = groupKey
                if (!same && !forgetting) reconnect()
            }
        }

        override fun send(
            frame: ByteArray,
            flood: Boolean,
        ): Boolean {
            if (!ready || busy) return false
            busy = true
            handler.post {
                val s = session
                if (s == null || !s.send(frame, flood)) busy = false
            }
            return true
        }

        /** The radio chosen in the list of Android (« Associer une radio »). */
        fun associate(
            address: String,
            btName: String?,
        ) {
            EventLog.event("lora.associate")
            prefsFile.edit {
                putString(KEY_ADDRESS, address)
                putString(KEY_NAME, btName)
                remove(KEY_MODEL)
            }
            mutableState.update { it.copy(prefs = it.prefs.copy(associated = true), btName = btName, model = null) }
            bond(address)
            handler.post { reconnect() }
        }

        /** « Oublier cette radio »: the channel is taken off the radio when it is connected, then the radio let go. */
        fun forget() {
            EventLog.event("lora.forget")
            val address = prefsFile.getString(KEY_ADDRESS, null)
            prefsFile.edit {
                remove(KEY_ADDRESS)
                remove(KEY_NAME)
                remove(KEY_MODEL)
            }
            mutableState.update { RadioState(prefs = it.prefs.copy(associated = false)) }
            handler.post {
                forgetting = true
                val cleared = session?.forgetChannel() == true
                handler.postDelayed({
                    forgetting = false
                    disconnect(RadioLink.IDLE)
                }, if (cleared) FORGET_WAIT_MS else 0L)
            }
            if (address != null) disassociate(address)
        }

        fun setMode(mode: RadioSendMode) = savePrefs(prefs.copy(mode = mode))

        fun setInterval(minutes: Int) = savePrefs(prefs.copy(intervalMin = minutes))

        fun setUplink(on: Boolean) = savePrefs(prefs.copy(uplink = on))

        /** The permission « Appareils à proximité » was given: try at once. */
        fun permissionGiven() = handler.post { reconnect() }

        private fun savePrefs(next: RadioPrefs) {
            prefsFile.edit {
                putString(KEY_MODE, next.mode.name)
                putInt(KEY_INTERVAL, next.intervalMin)
                putBoolean(KEY_UPLINK, next.uplink)
            }
            mutableState.update { it.copy(prefs = next) }
            handler.post { onChange() }
        }

        private fun read(): RadioState {
            val address = prefsFile.getString(KEY_ADDRESS, null)
            val mode =
                RadioSendMode.entries.firstOrNull { it.name == prefsFile.getString(KEY_MODE, null) }
                    ?: RadioSendMode.ALWAYS
            return RadioState(
                prefs =
                    RadioPrefs(
                        associated = address != null,
                        mode = mode,
                        intervalMin = prefsFile.getInt(KEY_INTERVAL, DEFAULT_INTERVAL_MIN),
                        uplink = prefsFile.getBoolean(KEY_UPLINK, true),
                    ),
                btName = prefsFile.getString(KEY_NAME, null),
                model = prefsFile.getString(KEY_MODEL, null),
            )
        }

        // ---- on the handler's thread ----------------------------------------------------------------------------

        private fun reconnect() {
            disconnect(RadioLink.IDLE)
            retryMs = FIRST_RETRY_MS
            connect()
        }

        private fun connect() {
            val key = groupKey
            val address = prefsFile.getString(KEY_ADDRESS, null)
            if (key == null || address == null) return setLink(RadioLink.IDLE)
            if (!permitted()) return setLink(RadioLink.NO_PERMISSION)
            val gen = ++generation
            setLink(RadioLink.CONNECTING)
            lateinit var pipe: BleUartLink
            val s =
                MeshCoreSession(
                    write = { bytes -> pipe.write(bytes) },
                    channelKey = MeshCoreChannel.key(key),
                    clockMs = System::currentTimeMillis,
                    listener = sessionListener(gen),
                )
            pipe =
                BleUartLink(
                    context,
                    address,
                    handler,
                    object : BleUartLink.Events {
                        override fun onOpen() {
                            if (gen == generation) s.start()
                        }

                        override fun onFrame(bytes: ByteArray) {
                            if (gen == generation) s.onFrame(bytes)
                        }

                        override fun onClosed(why: String) {
                            if (gen == generation) lost()
                        }
                    },
                )
            session = s
            link = pipe
            pipe.open()
            handler.postDelayed(ticker(gen), TICK_MS)
        }

        private fun ticker(gen: Int): Runnable =
            object : Runnable {
                private var sinceBattery = 0L

                override fun run() {
                    if (gen != generation) return
                    session?.tick()
                    sinceBattery += TICK_MS
                    if (sinceBattery >= BATTERY_EVERY_MS) {
                        sinceBattery = 0
                        session?.refreshBattery()
                    }
                    handler.postDelayed(this, TICK_MS)
                }
            }

        private fun sessionListener(gen: Int) =
            object : MeshCoreSession.Listener {
                override fun onState(state: MeshCoreSession.State) {
                    if (gen != generation) return
                    EventLog.event("lora.state", "state" to state::class.simpleName)
                    when (state) {
                        is MeshCoreSession.State.Ready -> {
                            retryMs = FIRST_RETRY_MS
                            val info = state.info
                            info.model?.let { prefsFile.edit { putString(KEY_MODEL, it) } }
                            ready = true
                            busy = false
                            mutableState.update {
                                it.copy(
                                    link = RadioLink.CONNECTED,
                                    model = info.model ?: it.model,
                                    batteryPercent = info.batteryMv?.let(::batteryPercent),
                                    preset = info.preset,
                                    version = info.version,
                                )
                            }
                            onChange()
                        }

                        is MeshCoreSession.State.TooOld -> {
                            mutableState.update { it.copy(version = state.version) }
                            disconnect(RadioLink.TOO_OLD)
                        }

                        is MeshCoreSession.State.NoSlot -> {
                            disconnect(RadioLink.NO_SLOT)
                        }

                        is MeshCoreSession.State.Failed -> {
                            lost()
                        }

                        MeshCoreSession.State.Opening -> {
                            Unit
                        }
                    }
                }

                override fun onData(
                    payload: ByteArray,
                    direct: Boolean,
                    hops: Int,
                ) {
                    if (gen != generation) return
                    EventLog.event("lora.data.in", "bytes" to payload.size, "direct" to direct, "hops" to hops)
                    onFrame(payload)
                }

                override fun onSent(ok: Boolean) {
                    if (gen != generation) return
                    EventLog.event("lora.sent", "ok" to ok)
                    busy = false
                    onChange()
                }
            }

        /** The pipe closed or the radio stopped answering: tried again after a wait that grows (5 s to 2 min). */
        private fun lost() {
            val wait = retryMs
            disconnect(RadioLink.NOT_CONNECTED)
            retryMs = (retryMs * 2).coerceAtMost(MAX_RETRY_MS)
            val gen = generation
            handler.postDelayed({ if (gen == generation) connect() }, wait)
        }

        private fun disconnect(next: RadioLink) {
            generation++
            link?.close()
            link = null
            session = null
            val was = ready
            ready = false
            busy = false
            setLink(next)
            if (was) onChange()
        }

        private fun setLink(next: RadioLink) {
            if (state.value.link == next) return
            mutableState.update { it.copy(link = next) }
            onChange()
        }

        private fun permitted(): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED

        /** Asks Android to pair with the radio, which shows the window of the code (`img/i1-3.png`). */
        @android.annotation.SuppressLint("MissingPermission")
        private fun bond(address: String) {
            if (!permitted()) return
            val adapter = context.getSystemService(android.bluetooth.BluetoothManager::class.java)?.adapter ?: return
            catchExpected("lora.bond", IllegalArgumentException::class, SecurityException::class) {
                val device = adapter.getRemoteDevice(address)
                if (device.bondState == android.bluetooth.BluetoothDevice.BOND_NONE) device.createBond()
            }
        }

        private fun disassociate(address: String) {
            val cdm = context.getSystemService(CompanionDeviceManager::class.java) ?: return
            catchExpected("lora.disassociate", IllegalArgumentException::class, SecurityException::class) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    cdm.myAssociations
                        .filter { it.deviceMacAddress?.toString().equals(address, ignoreCase = true) }
                        .forEach { cdm.disassociate(it.id) }
                } else {
                    @Suppress("DEPRECATION")
                    cdm.disassociate(address)
                }
            }
        }

        companion object {
            private const val PREFS = "toolmap_lora"
            private const val KEY_ADDRESS = "address"
            private const val KEY_NAME = "name"
            private const val KEY_MODEL = "model"
            private const val KEY_MODE = "mode"
            private const val KEY_INTERVAL = "interval"
            private const val KEY_UPLINK = "uplink"
            const val DEFAULT_INTERVAL_MIN = 2
            private const val FIRST_RETRY_MS = 5_000L
            private const val MAX_RETRY_MS = 120_000L
            private const val FORGET_WAIT_MS = 2_000L
            private const val TICK_MS = 1_000L
            private const val BATTERY_EVERY_MS = 300_000L
            private const val EMPTY_MV = 3_300
            private const val FULL_MV = 4_200
            private const val PERCENT = 100

            /** A lithium cell read straight: 3.3 V empty, 4.2 V full (a rough guide, as the app of MeshCore). */
            fun batteryPercent(mv: Int): Int = ((mv - EMPTY_MV) * PERCENT / (FULL_MV - EMPTY_MV)).coerceIn(0, PERCENT)
        }
    }
