package fr.toolmap.share

/** When the radio sends this device's position (13 A, `img/i1-4.png`). */
enum class RadioSendMode { ALWAYS, WITHOUT_SERVER }

/** The settings of the radio the group uses (P41.11.6): of the phone, kept out of the backup. */
data class RadioPrefs(
    /** A radio is associated (its Bluetooth address is known). */
    val associated: Boolean = false,
    val mode: RadioSendMode = RadioSendMode.ALWAYS,
    /** « Toutes les 2, 5 ou 10 min ». */
    val intervalMin: Int = 2,
    /** « Passer au serveur ce que la radio entend ». */
    val uplink: Boolean = true,
)

/**
 * The LoRa radio as the sharing sees it (P41.11, `docs/specs/sans-reseau.md` § 4): the controller opens it with the key
 * of the group while it is in one, gives it this device's frames one at a time and gets back the frames of the channel.
 * The Bluetooth and the conversation with the radio are behind it ([fr.toolmap.lora.LoRaRadio]).
 */
interface RadioChannel {
    val prefs: RadioPrefs

    /** The radio is connected and its channel is ready: [send] takes a frame. */
    val ready: Boolean

    /** A frame waits for the radio's answer: the next one waits too. */
    val busy: Boolean

    /**
     * Opens the radio for the group of [groupKey] (`null`: no group, the radio is let go); [onFrame] gets each frame
     * of the channel, on any thread; [onChange] is called when the state of the radio changes.
     */
    fun open(
        groupKey: ByteArray?,
        onFrame: (frame: ByteArray) -> Unit,
        onChange: () -> Unit,
    )

    /** Sends [frame] on the channel, « par les relais » when [flood]; `false` when not [ready]. */
    fun send(
        frame: ByteArray,
        flood: Boolean,
    ): Boolean
}

/** This device's last position sent by the radio. */
data class RadioSent(
    val atMs: Long,
    val lat: Double,
    val lon: Double,
    val byRelays: Boolean,
)

/** What the sharing shows of the radio (`img/i1-5.png`). */
data class RadioView(
    val ready: Boolean,
    val sent: RadioSent?,
    /** The members last heard by the radio, by name. */
    val heard: List<String>,
    /** The others are reached by the radio only: « Partage actif · par la radio », « (vous) · Par la radio ». */
    val selfByRadio: Boolean,
)
