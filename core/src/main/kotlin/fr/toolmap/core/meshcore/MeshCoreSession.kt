package fr.toolmap.core.meshcore

/**
 * A conversation with a MeshCore radio in the « companion » role (P41.11, docs/specs/sans-reseau.md § 4.2), over any
 * pipe of whole frames (Bluetooth in the app, a fake radio in the tests): opening (`CMD_APP_START`, `CMD_DEVICE_QUERY`,
 * the clock, the channels), the « ToolMap » channel of the group in a free slot, the frames waiting in the radio, and
 * one command at a time. Not thread-safe: the caller feeds it from one thread.
 */
class MeshCoreSession(
    private val write: (ByteArray) -> Unit,
    private val channelKey: ByteArray,
    private val clockMs: () -> Long,
    private val listener: Listener,
    private val dataType: Int = MeshCoreCodec.DATA_TYPE_TOOLMAP_DEV,
) {
    /** What the session tells. */
    interface Listener {
        fun onState(state: State) {}

        /** A frame of ToolMap heard on the channel: without a relay when [direct], else through [hops] relays. */
        fun onData(
            payload: ByteArray,
            direct: Boolean,
            hops: Int,
        ) {}

        /** The radio took ([ok]) or refused a frame to send. */
        fun onSent(ok: Boolean) {}
    }

    /** What the radio says of itself (`SELF_INFO`, `DEVICE_INFO`, battery), shown, never changed. */
    data class RadioInfo(
        val name: String,
        val model: String?,
        val version: String?,
        val frequencyMhz: Double,
        val bandwidthKhz: Double,
        val spreadingFactor: Int,
        val codingRate: Int,
        val batteryMv: Int? = null,
        val slot: Int? = null,
    ) {
        /** The preset of MeshCore these settings are, when it is a known one (« EU/UK (Narrow) »). */
        val preset: String?
            get() =
                if (frequencyMhz in 869.6..869.64 && bandwidthKhz == 62.5 &&
                    spreadingFactor == 8
                ) {
                    "EU/UK (Narrow)"
                } else {
                    null
                }
    }

    sealed interface State {
        data object Opening : State

        data class Ready(
            val info: RadioInfo,
        ) : State

        /** The firmware is older than [MIN_VERSION] (no binary channel data). */
        data class TooOld(
            val version: String?,
        ) : State

        /** Every slot of the radio holds a channel: one is freed in the app of MeshCore. */
        data class NoSlot(
            val info: RadioInfo,
        ) : State

        /** The radio did not answer, or answered what it should not: the pipe is closed and opened again. */
        data class Failed(
            val why: String,
        ) : State
    }

    private enum class Kind {
        APP_START,
        DEVICE_QUERY,
        TIME,
        GET_CHANNEL,
        SET_CHANNEL,
        CLEAR_CHANNEL,
        BATTERY,
        SYNC,
        SEND,
    }

    private class Command(
        val kind: Kind,
        val bytes: ByteArray,
    )

    private val queue = ArrayDeque<Command>()
    private var pending: Command? = null
    private var pendingSinceMs = 0L
    private var info: RadioInfo? = null
    private var slots = 0
    private val channels = ArrayList<MeshCoreFrame.ChannelInfo>()
    private var syncing = false

    var state: State = State.Opening
        private set

    val isReady: Boolean get() = state is State.Ready

    /** `true` while a frame to send waits for the radio's answer: the next one waits too. */
    val isSending: Boolean get() = pending?.kind == Kind.SEND || queue.any { it.kind == Kind.SEND }

    /** Opens the conversation (the pipe is open). */
    fun start() {
        queue.clear()
        pending = null
        channels.clear()
        syncing = false
        set(State.Opening)
        enqueue(Kind.APP_START, MeshCoreCodec.appStart(APP_NAME))
    }

    /** Sends [payload] on the channel, « par les relais » when [flood]; `false` when not ready. */
    fun send(
        payload: ByteArray,
        flood: Boolean,
    ): Boolean {
        val slot = (state as? State.Ready)?.info?.slot ?: return false
        enqueue(Kind.SEND, MeshCoreCodec.sendChannelData(slot, flood, dataType, payload))
        return true
    }

    /** Asks the battery again (the page « Radio LoRa »). */
    fun refreshBattery() {
        if (isReady) enqueue(Kind.BATTERY, MeshCoreCodec.batteryAndStorage())
    }

    /** Empties the slot of the channel (« Oublier cette radio », leaving the group); `false` when not ready. */
    fun forgetChannel(): Boolean {
        val slot = (state as? State.Ready)?.info?.slot ?: return false
        enqueue(Kind.CLEAR_CHANNEL, MeshCoreCodec.clearChannel(slot))
        return true
    }

    /** Call about once a second: a radio that does not answer in [ANSWER_TIMEOUT_MS] fails the session. */
    fun tick() {
        if (pending != null && clockMs() - pendingSinceMs > ANSWER_TIMEOUT_MS) {
            val kind = pending?.kind
            pending = null
            queue.clear()
            set(State.Failed("timeout:$kind"))
        }
    }

    /** One frame from the radio. */
    fun onFrame(bytes: ByteArray) {
        val frame = MeshCoreCodec.read(bytes)
        if (frame == MeshCoreFrame.MessagesWaiting) {
            if (isReady) sync()
            return
        }
        val command = pending ?: return
        when (command.kind) {
            Kind.APP_START -> onSelfInfo(frame)
            Kind.DEVICE_QUERY -> onDeviceInfo(frame)
            Kind.TIME -> done()
            Kind.GET_CHANNEL -> onChannel(frame)
            Kind.SET_CHANNEL -> onChannelSet(frame)
            Kind.CLEAR_CHANNEL -> onChannelCleared()
            Kind.BATTERY -> onBattery(frame)
            Kind.SYNC -> onSynced(frame)
            Kind.SEND -> onSendAnswer(frame)
        }
    }

    private fun onSelfInfo(frame: MeshCoreFrame) {
        if (frame !is MeshCoreFrame.SelfInfo) return fail("app_start:$frame")
        info =
            RadioInfo(
                frame.name,
                null,
                null,
                frame.frequencyMhz,
                frame.bandwidthKhz,
                frame.spreadingFactor,
                frame.codingRate,
            )
        done()
        enqueue(Kind.DEVICE_QUERY, MeshCoreCodec.deviceQuery())
    }

    private fun onDeviceInfo(frame: MeshCoreFrame) {
        if (frame !is MeshCoreFrame.DeviceInfo) return fail("device_query:$frame")
        done()
        if (!supported(frame.version) || frame.maxChannels == null) {
            queue.clear()
            set(State.TooOld(frame.version))
            return
        }
        info = info?.copy(model = frame.model, version = frame.version)
        slots = frame.maxChannels
        enqueue(Kind.TIME, MeshCoreCodec.setDeviceTime(clockMs() / MS_PER_S))
        for (i in 0 until slots) enqueue(Kind.GET_CHANNEL, MeshCoreCodec.getChannel(i))
        if (slots == 0) placeChannel()
    }

    private fun onChannel(frame: MeshCoreFrame) {
        if (frame is MeshCoreFrame.ChannelInfo) channels += frame
        // The last slot read, before [done] takes the next command out of the queue.
        val last = queue.none { it.kind == Kind.GET_CHANNEL }
        done()
        if (last) placeChannel()
    }

    private fun placeChannel() {
        val radio = info ?: return fail("no_info")
        val slot = MeshCoreChannel.slot(channelKey, slots, channels)
        if (slot == null) {
            queue.clear()
            set(State.NoSlot(radio))
            return
        }
        info = radio.copy(slot = slot)
        val there =
            channels.any {
                it.index == slot && it.key.contentEquals(channelKey) &&
                    it.name == MeshCoreChannel.NAME
            }
        if (there) {
            enqueue(Kind.BATTERY, MeshCoreCodec.batteryAndStorage())
        } else {
            enqueue(Kind.SET_CHANNEL, MeshCoreCodec.setChannel(slot, MeshCoreChannel.NAME, channelKey))
        }
    }

    private fun onChannelSet(frame: MeshCoreFrame) {
        done()
        if (frame !is MeshCoreFrame.Ok) return fail("set_channel:$frame")
        enqueue(Kind.BATTERY, MeshCoreCodec.batteryAndStorage())
    }

    private fun onChannelCleared() {
        done()
        info = info?.copy(slot = null)
        set(State.Opening)
    }

    private fun onBattery(frame: MeshCoreFrame) {
        done()
        val radio = info ?: return
        info = if (frame is MeshCoreFrame.Battery) radio.copy(batteryMv = frame.millivolts) else radio
        val ready = info ?: return
        val wasReady = isReady
        set(State.Ready(ready))
        // What the radio heard while ToolMap was away waits in it.
        if (!wasReady) sync()
    }

    private fun sync() {
        if (syncing) return
        syncing = true
        enqueue(Kind.SYNC, MeshCoreCodec.syncNextMessage())
    }

    private fun onSynced(frame: MeshCoreFrame) {
        done()
        if (frame == MeshCoreFrame.NoMoreMessages || frame is MeshCoreFrame.Error) {
            syncing = false
            return
        }
        val slot = info?.slot
        if (frame is MeshCoreFrame.ChannelData && frame.channel == slot && frame.dataType == dataType) {
            listener.onData(frame.payload, frame.direct, frame.hops)
        }
        // Anything else (a text, an advert…) was taken out of the radio's queue too: on to the next one.
        enqueue(Kind.SYNC, MeshCoreCodec.syncNextMessage())
    }

    private fun onSendAnswer(frame: MeshCoreFrame) {
        done()
        listener.onSent(frame is MeshCoreFrame.Ok || frame == MeshCoreFrame.Sent)
    }

    private fun enqueue(
        kind: Kind,
        bytes: ByteArray,
    ) {
        queue.addLast(Command(kind, bytes))
        next()
    }

    private fun done() {
        pending = null
        next()
    }

    private fun next() {
        if (pending != null) return
        val command = queue.removeFirstOrNull() ?: return
        pending = command
        pendingSinceMs = clockMs()
        write(command.bytes)
    }

    private fun fail(why: String) {
        pending = null
        queue.clear()
        set(State.Failed(why))
    }

    private fun set(next: State) {
        if (next == state) return
        state = next
        listener.onState(next)
    }

    companion object {
        const val APP_NAME = "ToolMap"

        /** Binary channel data came with 1.15.0 (§ 4.2). */
        const val MIN_VERSION = "1.15.0"
        const val ANSWER_TIMEOUT_MS = 8_000L
        private const val MS_PER_S = 1000L

        /** Whether a firmware version (« v1.19.0 », « 1.15.2-abc ») is [MIN_VERSION] or later. */
        fun supported(version: String?): Boolean {
            val parts =
                Regex("(\\d+)\\.(\\d+)(?:\\.(\\d+))?").find(version ?: return false)?.groupValues ?: return false
            val v = listOf(parts[1].toInt(), parts[2].toInt(), parts[3].ifEmpty { "0" }.toInt())
            val min = MIN_VERSION.split('.').map(String::toInt)
            for (i in v.indices) if (v[i] != min[i]) return v[i] > min[i]
            return true
        }
    }
}
