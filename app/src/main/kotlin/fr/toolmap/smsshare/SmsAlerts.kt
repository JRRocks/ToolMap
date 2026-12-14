package fr.toolmap.smsshare

import android.Manifest
import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.toolmap.core.eventlog.EventLog
import fr.toolmap.core.p2p.PeerFix
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.sms.SmsAlertCancel
import fr.toolmap.core.sms.SmsAlertContact
import fr.toolmap.core.sms.SmsAlertFix
import fr.toolmap.core.sms.SmsAlertLine
import fr.toolmap.core.sms.SmsAlertPlan
import fr.toolmap.core.sms.SmsAlertResult
import fr.toolmap.core.sms.SmsAlertSend
import fr.toolmap.core.sms.SmsRecipient
import fr.toolmap.core.sms.SmsRecipients
import fr.toolmap.core.sms.SmsText
import fr.toolmap.share.SmsAlertChannel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/** The setting « Alerte au groupe aussi par SMS » (§ 3.4): off by default, its contacts ticked. */
data class SmsAlertSettings(
    val on: Boolean = false,
    val contacts: List<SmsRecipient> = emptyList(),
) {
    /** The contacts the alert goes to: none while the setting is off. */
    val active: List<SmsRecipient> get() = if (on) contacts else emptyList()
}

/**
 * The setting of the phone (not of the group): kept on this phone only, out of the backup (P9.6), like the recipients
 * of « Partager ma position », which it offers unticked.
 */
@Singleton
class SmsAlertStore
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        private val mutableState =
            MutableStateFlow(
                SmsAlertSettings(
                    prefs.getBoolean(KEY_ON, false),
                    SmsRecipients.decode(prefs.getString(KEY_CONTACTS, null)),
                ),
            )
        val state: StateFlow<SmsAlertSettings> = mutableState.asStateFlow()

        /** The recipients of « Partager ma position » not chosen here, offered unticked. */
        fun recent(): List<SmsRecipient> {
            val chosen = state.value.contacts.mapTo(HashSet()) { SmsRecipients.key(it.number) }
            val shared = context.getSharedPreferences(SharePositionViewModel.PREFS, Context.MODE_PRIVATE)
            return SmsRecipients
                .decode(shared.getString(SharePositionViewModel.KEY, null))
                .filter { SmsRecipients.key(it.number) !in chosen }
        }

        fun setOn(on: Boolean) = save(state.value.copy(on = on))

        /** Ticks a contact (from the picker or the recent ones). */
        fun add(
            name: String,
            number: String,
        ) = save(state.value.copy(contacts = SmsRecipients.add(state.value.contacts, SmsRecipient(name, number, null))))

        /** Unticks a contact; without any left, the setting goes off. */
        fun remove(number: String) {
            val left = SmsRecipients.remove(state.value.contacts, number)
            save(state.value.copy(contacts = left, on = state.value.on && left.isNotEmpty()))
        }

        private fun save(next: SmsAlertSettings) {
            mutableState.value = next
            prefs.edit {
                putBoolean(KEY_ON, next.on)
                putString(KEY_CONTACTS, SmsRecipients.encode(next.contacts))
            }
        }

        private companion object {
            const val PREFS = "toolmap_sms_alert"
            const val KEY_ON = "on"
            const val KEY_CONTACTS = "contacts"
        }
    }

/**
 * Sends the SMS of an alert itself (`SmsManager`, § 3.4): one SMS per contact, never a group MMS; the result of each
 * comes back by its `sentIntent`. What to send and when is [SmsAlertPlan]; nothing goes without the permission.
 */
@Singleton
class AndroidSmsAlerts
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val store: SmsAlertStore,
    ) : SmsAlertChannel {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        private val mutableLine = MutableStateFlow<SmsAlertLine?>(null)
        override val line: StateFlow<SmsAlertLine?> = mutableLine.asStateFlow()
        private var plan: SmsAlertPlan? = null
        private var waitingFix: String? = null
        private var timer: Job? = null

        /** The parts still out for each SMS, and whether one failed and how. */
        private val parts = HashMap<Long, Int>()
        private val worst = HashMap<Long, SmsAlertResult>()

        private val receiver =
            object : BroadcastReceiver() {
                override fun onReceive(
                    context: Context,
                    intent: Intent,
                ) {
                    val id = intent.getLongExtra(EXTRA_ID, -1L)
                    result(id, resultOf(resultCode))
                }
            }

        /** The receiver of the results, registered at the first SMS only (nothing at the start of the app). */
        private var listening = false

        private fun listen(): Boolean {
            if (!listening) {
                listening =
                    catchReported("sms.alert.register") {
                        ContextCompat.registerReceiver(
                            context,
                            receiver,
                            IntentFilter(ACTION_SENT),
                            ContextCompat.RECEIVER_NOT_EXPORTED,
                        )
                    }.isSuccess
            }
            return listening
        }

        override fun recipients(): List<String> =
            if (allowed()) {
                store.state.value.active.map {
                    it.name
                }
            } else {
                emptyList()
            }

        override fun start(
            message: String,
            fix: PeerFix?,
        ) {
            // Told from the sharing's thread: everything of the plan happens on the main thread.
            scope.launch { startNow(message, fix) }
        }

        private fun startNow(
            message: String,
            fix: PeerFix?,
        ) {
            plan = null
            waitingFix = null
            mutableLine.value = null
            if (recipients().isEmpty()) return
            if (fix == null) {
                // No position yet: the alert goes with the first one.
                waitingFix = message
                return
            }
            begin(message, fix)
        }

        private fun begin(
            message: String,
            fix: PeerFix,
        ) {
            val contacts = store.state.value.active.map { SmsAlertContact(it.name, it.number) }
            plan = SmsAlertPlan(contacts, message, fixOf(fix), System.currentTimeMillis())
            EventLog.event("sms.alert.start", "contacts" to contacts.size)
            pump()
        }

        override fun position(fix: PeerFix) {
            scope.launch { positionNow(fix) }
        }

        private fun positionNow(fix: PeerFix) {
            waitingFix?.let {
                waitingFix = null
                begin(it, fix)
                return
            }
            val p = plan ?: return
            if (p.onPosition(fixOf(fix), System.currentTimeMillis())) pump()
        }

        override fun cancelPreview(): SmsAlertCancel? = plan?.cancelPreview()

        override fun cancel() {
            scope.launch { cancelNow() }
        }

        private fun cancelNow() {
            waitingFix = null
            val p = plan ?: return
            val told = p.cancel()
            EventLog.event("sms.alert.cancel", "ends" to told.endTo.size, "dropped" to told.notSent.size)
            mutableLine.value = null
            pump()
        }

        private fun fixOf(fix: PeerFix) =
            SmsAlertFix(
                fix.lat,
                fix.lon,
                SmsText.link(fix.lat, fix.lon, fix.altM?.toDouble(), fix.accuracyM?.toDouble(), fix.timeSec),
            )

        private fun allowed(): Boolean =
            ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) ==
                PackageManager.PERMISSION_GRANTED

        /** Sends what is due, then waits for the next retry. */
        private fun pump() {
            val p = plan ?: return
            val now = System.currentTimeMillis()
            p.due(now).forEach(::send)
            if (!p.cancelled) mutableLine.value = p.line()
            if (p.done) plan = null
            timer?.cancel()
            val next = p.nextRetryMs() ?: return
            timer =
                scope.launch {
                    delay((next - System.currentTimeMillis()).coerceAtLeast(0L))
                    pump()
                }
        }

        private fun send(sms: SmsAlertSend) {
            if (!listen()) {
                result(sms.id, SmsAlertResult.FAILED)
                return
            }
            if (!allowed()) {
                Problems.expected("sms.alert.permission", SecurityException("SEND_SMS not granted"))
                result(sms.id, SmsAlertResult.FAILED)
                return
            }
            val sent =
                catchExpected("sms.alert.send", SecurityException::class, IllegalArgumentException::class) {
                    val manager = smsManager()
                    val texts = manager.divideMessage(sms.text)
                    parts[sms.id] = texts.size
                    val intents =
                        ArrayList(
                            texts.indices.map { part ->
                                PendingIntent.getBroadcast(
                                    context,
                                    (sms.id * MAX_PARTS + part).toInt(),
                                    Intent(ACTION_SENT).setPackage(context.packageName).putExtra(EXTRA_ID, sms.id),
                                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT,
                                )
                            },
                        )
                    manager.sendMultipartTextMessage(SmsRecipients.key(sms.contact.number), null, texts, intents, null)
                }.isSuccess
            EventLog.event("sms.alert.send", "kind" to sms.kind.name, "ok" to sent)
            if (!sent) result(sms.id, SmsAlertResult.FAILED)
        }

        private fun smsManager(): SmsManager =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }

        /** One part came back: the SMS is told once all its parts did, with the worst result. */
        private fun result(
            id: Long,
            result: SmsAlertResult,
        ) {
            if (id < 0) return
            if (result != SmsAlertResult.SENT && worst[id] != SmsAlertResult.FAILED) worst[id] = result
            val left = (parts[id] ?: 1) - 1
            if (left > 0) {
                parts[id] = left
                return
            }
            parts.remove(id)
            val final = worst.remove(id) ?: SmsAlertResult.SENT
            EventLog.event("sms.alert.result", "result" to final.name)
            plan?.onResult(id, final, System.currentTimeMillis())
            pump()
        }

        private fun resultOf(code: Int): SmsAlertResult =
            when (code) {
                Activity.RESULT_OK -> SmsAlertResult.SENT
                SmsManager.RESULT_ERROR_NO_SERVICE, SmsManager.RESULT_ERROR_RADIO_OFF -> SmsAlertResult.NO_SERVICE
                else -> SmsAlertResult.FAILED
            }

        private companion object {
            const val ACTION_SENT = "fr.toolmap.SMS_ALERT_SENT"
            const val EXTRA_ID = "id"
            const val MAX_PARTS = 8
        }
    }
