package fr.toolmap.update

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.os.storage.StorageManager
import android.provider.Settings
import androidx.core.content.edit
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import fr.toolmap.BuildConfig
import fr.toolmap.core.eventlog.EventLog
import fr.toolmap.core.problem.ProblemDevice
import fr.toolmap.core.problem.ProblemReport
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.UpdateReports
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.update.ApkRequirements
import fr.toolmap.core.update.AppVersion
import fr.toolmap.core.update.GitHubReleases
import fr.toolmap.core.update.InstallRefusal
import fr.toolmap.core.update.OfferChanges
import fr.toolmap.core.update.PhoneSpec
import fr.toolmap.core.update.PublishedApk
import fr.toolmap.core.update.RefusalScreen
import fr.toolmap.core.update.ReportedFailure
import fr.toolmap.core.update.ShareLine
import fr.toolmap.core.update.ShareTarget
import fr.toolmap.core.update.UnfitCause
import fr.toolmap.core.update.UnfitVersion
import fr.toolmap.core.update.UpdateCheck
import fr.toolmap.core.update.UpdateDecision
import fr.toolmap.core.update.UpdateFailureCause
import fr.toolmap.core.update.WhatsNew
import fr.toolmap.data.tiles.OfflineMode
import fr.toolmap.problem.AppProblems
import fr.toolmap.problem.ProblemQueue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/** A download of the new APK: what is done, and whether its dialog is on screen (closed, it goes on, P31 variant B). */
data class UpdateDownload(
    val version: String,
    val doneBytes: Long,
    val totalBytes: Long,
    val shown: Boolean = true,
)

/** What an installation would stop (P41.18.4, docs/specs/app-update.md § 3.3): it waits for its end. */
enum class UpdateHold {
    NONE,
    RECORDING,
    SHARING,
    GUIDING,
}

/** A verified APK waiting in its session for the end of [hold] (« 📦 La 0.4.293 est prête »). */
data class HeldInstall(
    val version: String,
    val hold: UpdateHold,
    val shown: Boolean,
)

/** Where the update of the app stands (P31, ADR-094; P41.18), read by the map, its menu and its dialogs. */
data class UpdateUi(
    /** The version of this APK (in debug builds, the one a test set in place of it). */
    val installed: String,
    /** The highest version published, newer or not; `null` before the first answer. */
    val latest: PublishedApk? = null,
    /** The highest newer version that goes on this phone: what is offered (P41.18.9). */
    val available: PublishedApk? = null,
    /** « Ce qui change » of [available] (P41.18.7); `null` when its release note has no block. */
    val changes: OfferChanges? = null,
    /** The highest newer version that does not go on this phone, said by « 📵 » (P41.18.9). */
    val unfit: UnfitVersion? = null,
    /** The banner « 📵 La 0.5.0 ne va pas sur ce téléphone », once per version (answer 9). */
    val unfitBanner: Boolean = false,
    val checkedAtMillis: Long? = null,
    val checking: Boolean = false,
    /** The last check got no usable answer (no network, GitHub refused or down). */
    val unreachable: Boolean = false,
    val checkOnLaunch: Boolean = true,
    /** The banner of the map (variant D): after a check at launch that found a version, until closed or 15 s. */
    val banner: Boolean = false,
    /** « 🎉 ToolMap 0.4.293 installée », at the first start of a new version (P41.18.5). */
    val installedBanner: String? = null,
    /** « 🔓 Autoriser les mises à jour »: ToolMap may not install yet (P41.18.1). */
    val permission: Boolean = false,
    val download: UpdateDownload? = null,
    /** The connection was cut: the session is kept, the rest comes by itself (P41.18.2, P41.18.3). */
    val interrupted: Boolean = false,
    /** The download stopped on an error that is not a cut. */
    val failed: Boolean = false,
    /** The error is a phone without room for the APK: « Pas assez de place » (variant A), not the connection. */
    val noSpace: Boolean = false,
    /** The APK is handed to Android: « 📦 Installation… » (P41.18.4). */
    val installing: Boolean = false,
    /** A verified APK waits for the end of a recording, a sharing or a guidance (P41.18.4). */
    val held: HeldInstall? = null,
    /** Android refused the APK, signed by another key: « Installation refusée ». */
    val refused: Boolean = false,
    /** Android refused [notForPhone]: « 📵 Pas pour ce téléphone » (P41.18.9). */
    val notForPhone: String? = null,
    /** Android's own confirmation, started by the screen as soon as it is shown. */
    val confirm: Intent? = null,
    /** What the newest release asks for (API level), for « Partager l'app » (P41.18.10); `null`: unknown. */
    val latestMinSdk: Int? = null,
    /** The newest version seen at the last check, kept between launches (P41.18.10). */
    val latestSeen: String? = null,
)

/**
 * The update of the app from GitHub (P31, ADR-094; P41.18, docs/specs/app-update.md § 3): at launch, reads the
 * releases, keeps the highest newer version that goes on this phone and offers it; asks first for the right to install;
 * downloads it by a WorkManager task straight into a session of Android's package installer, resumed where it stopped
 * when the network comes back; checks its SHA-256, then installs it without asking on Android 12 and more, unless a
 * recording, a sharing or a guidance would be stopped. Android's answer comes through [UpdateInstallReceiver]. One for
 * the whole process.
 */
class UpdateController(
    private val context: Context,
    private val offline: OfflineMode,
    private val scope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // Built at the first look for an update, off the main thread, not with the activity (P36 audit).
    private val client by lazy {
        OkHttpClient
            .Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }
    private val mutableUi =
        MutableStateFlow(
            UpdateUi(
                installed = installedVersion(),
                checkOnLaunch = prefs.getBoolean(KEY_CHECK_ON_LAUNCH, true),
                latestMinSdk = prefs.getInt(KEY_LATEST_MIN_SDK, 0).takeIf { it > 0 },
                latestSeen = prefs.getString(KEY_LATEST_SEEN, null),
            ),
        )
    val ui: StateFlow<UpdateUi> = mutableUi.asStateFlow()
    private var checkJob: Job? = null

    /** What an installation would stop now; set by the map, which sees the recording, the sharing and the guidance. */
    @Volatile
    var hold: UpdateHold = UpdateHold.NONE
        private set

    /** Whether ToolMap is on screen (between onStart and onStop of the activity). */
    @Volatile
    private var onScreen = false

    /** The text of `nouveautes.md` of this APK, for « Ce qui change ». */
    private val installedNotes: String? by lazy {
        catchExpected("update.whatsnew.read", IOException::class) {
            context.assets.open(WHATS_NEW_ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrNull()
    }

    init {
        restoreSession()
        noteNewVersion()
    }

    /** The check of a new start of the app, unless the user switched it off or the app is in offline mode. */
    fun checkAtLaunch() {
        if (!ui.value.checkOnLaunch || offline.isOffline()) return
        check(atLaunch = true)
    }

    /** Asks GitHub for the published versions; [atLaunch] shows the banner of the map when one is offered. */
    fun check(atLaunch: Boolean = false) {
        if (checkJob?.isActive == true) return
        mutableUi.update { it.copy(checking = true) }
        checkJob =
            scope.launch {
                val published = withContext(Dispatchers.IO) { fetchReleases() }
                if (published == null) {
                    mutableUi.update { it.copy(checking = false, unreachable = true) }
                    return@launch
                }
                applyCheck(published, atLaunch)
            }
    }

    private fun applyCheck(
        published: List<PublishedApk>,
        atLaunch: Boolean,
    ) {
        val phone = PhoneSpec(Build.VERSION.SDK_INT, Build.SUPPORTED_ABIS.toList())
        val choice = UpdateCheck.choose(ui.value.installed, published, phone, incompatible())
        val latest = published.maxByOrNull { it.version }
        EventLog.event(
            "update.check",
            "installed" to ui.value.installed,
            "latest" to latest?.version?.toString(),
            "offer" to choice.offer?.version?.toString(),
            "launch" to atLaunch,
        )
        choice.leftOut.forEach { onLeftOut(it, phone) }
        val unfit = choice.unfit
        val unfitVersion = unfit?.apk?.version?.toString()
        val unfitBanner = atLaunch && unfitVersion != null && prefs.getString(KEY_UNFIT_BANNER, null) != unfitVersion
        if (unfitBanner) prefs.edit { putString(KEY_UNFIT_BANNER, unfitVersion) }
        // What the link of « Partager l'app » gives: the newest release, and what it asks for (§ 3.9).
        val latestMinSdk = latest?.requirements?.minSdk
        val latestSeen = latest?.version?.toString()
        prefs.edit {
            if (latestMinSdk != null) putInt(KEY_LATEST_MIN_SDK, latestMinSdk) else remove(KEY_LATEST_MIN_SDK)
            if (latestSeen != null) putString(KEY_LATEST_SEEN, latestSeen) else remove(KEY_LATEST_SEEN)
        }
        val offer = choice.offer
        mutableUi.update {
            it.copy(
                checking = false,
                unreachable = false,
                latest = latest,
                available = offer,
                changes = offer?.let { apk -> WhatsNew.changes(apk.note, installedNotes) },
                unfit = unfit,
                unfitBanner = it.unfitBanner || unfitBanner,
                checkedAtMillis = clock(),
                banner = it.banner || (atLaunch && offer != null && it.held == null),
                latestMinSdk = latestMinSdk,
                latestSeen = latestSeen,
            )
        }
        // A newer version than the one being downloaded: the old one is not finished (§ 3.7).
        val running = prefs.getString(KEY_SESSION_VERSION, null)?.let(AppVersion::parse)
        if (running != null && offer != null && offer.version > running) {
            EventLog.event("update.superseded", "old" to running.toString(), "new" to offer.version.toString())
            dropSession(cancelWork = true)
            mutableUi.update { it.copy(download = null, held = null, interrupted = false) }
        }
        // Back from Android's settings after Android stopped ToolMap: the same version, the right given (§ 3.1).
        val pending = prefs.getString(KEY_PENDING_PERMISSION, null)
        if (pending != null && pending == offer?.version?.toString() && canInstall()) {
            prefs.edit { remove(KEY_PENDING_PERMISSION) }
            EventLog.event("update.permission", "granted" to true, "version" to pending, "relaunch" to true)
            startDownload()
        }
    }

    fun setCheckOnLaunch(on: Boolean) {
        prefs.edit { putBoolean(KEY_CHECK_ON_LAUNCH, on) }
        mutableUi.update { it.copy(checkOnLaunch = on) }
    }

    fun dismissBanner() = mutableUi.update { it.copy(banner = false) }

    fun dismissUnfitBanner() = mutableUi.update { it.copy(unfitBanner = false) }

    fun dismissInstalledBanner() = mutableUi.update { it.copy(installedBanner = null) }

    /**
     * « Mettre à jour »: first the right to install (P41.18.1), then the download by the task of [UpdateDownloadWorker];
     * a second call while it runs shows its dialog again, and a held APK shows its dialog.
     */
    fun startDownload() {
        val held = ui.value.held
        if (held != null) {
            mutableUi.update { it.copy(held = held.copy(shown = true), banner = false) }
            return
        }
        val apk = ui.value.available ?: return
        if (!canInstall()) {
            EventLog.event("update.permission", "asked" to true, "version" to apk.version.toString())
            mutableUi.update { it.copy(permission = true, banner = false) }
            return
        }
        val version = apk.version.toString()
        val sameVersion = prefs.getString(KEY_SESSION_VERSION, null) == version
        if (sameVersion && ui.value.download != null && !ui.value.interrupted && !ui.value.failed) {
            mutableUi.update { it.copy(download = it.download?.copy(shown = true), banner = false) }
            return
        }
        if (!sameVersion) {
            prefs.edit {
                putString(KEY_SESSION_VERSION, version)
                putString(KEY_SESSION_URL, apk.url)
                putLong(KEY_SESSION_SIZE, apk.sizeBytes)
                putString(KEY_SESSION_SHA256, apk.sha256)
                putInt(KEY_SESSION_MIN_SDK, apk.requirements?.minSdk ?: 0)
                putString(KEY_SESSION_ABIS, apk.requirements?.abis?.joinToString(","))
                remove(KEY_SESSION_READY)
                remove(KEY_DIGEST_RETRIED)
            }
        }
        mutableUi.update {
            it.copy(
                banner = false,
                failed = false,
                noSpace = false,
                refused = false,
                interrupted = false,
                download = UpdateDownload(version, it.download?.doneBytes ?: 0, apk.sizeBytes),
            )
        }
        UpdateNotifications.ensureChannel(context)
        enqueue()
    }

    /** « Plus tard » of « 🔓 Autoriser les mises à jour »: the offer stays. */
    fun dismissPermission() = mutableUi.update { it.copy(permission = false) }

    /**
     * « Ouvrir les réglages »: notes the version wanted and gives Android's page « Installer des applis inconnues » of
     * ToolMap; back with the right given, the download starts by itself ([onShown], or the next check).
     */
    fun permissionSettings(): Intent {
        ui.value.available?.let { prefs.edit { putString(KEY_PENDING_PERMISSION, it.version.toString()) } }
        mutableUi.update { it.copy(permission = false) }
        return Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
    }

    /** ToolMap is on screen again (onStart): back from the settings, or a held APK whose activity ended meanwhile. */
    fun onShown() {
        onScreen = true
        val pending = prefs.getString(KEY_PENDING_PERMISSION, null)
        if (pending != null && pending == ui.value.available?.version?.toString()) {
            val granted = canInstall()
            EventLog.event("update.permission", "granted" to granted, "version" to pending)
            if (granted) {
                prefs.edit { remove(KEY_PENDING_PERMISSION) }
                startDownload()
            }
        }
        val held = ui.value.held
        if (held != null && hold == UpdateHold.NONE && held.hold != UpdateHold.NONE) {
            mutableUi.update { it.copy(held = held.copy(hold = UpdateHold.NONE, shown = true)) }
        }
    }

    fun onHidden() {
        onScreen = false
    }

    /** What an installation would stop now (the map); its end brings back a held APK (§ 3.3). */
    fun setHold(now: UpdateHold) {
        val before = hold
        hold = now
        val held = ui.value.held ?: return
        if (now == UpdateHold.NONE && before != UpdateHold.NONE) {
            if (onScreen) {
                mutableUi.update { it.copy(held = held.copy(hold = UpdateHold.NONE, shown = true)) }
            } else {
                mutableUi.update { it.copy(held = held.copy(hold = UpdateHold.NONE, shown = false)) }
                UpdateNotifications.ready(context, held.version)
            }
        }
    }

    /** « Installer » of a held APK. */
    fun installHeld() {
        val held = ui.value.held ?: return
        mutableUi.update { it.copy(held = null) }
        UpdateNotifications.cancel(context)
        scope.launch {
            val id = prefs.getInt(KEY_SESSION_ID, NO_SESSION)
            val installer = context.packageManager.packageInstaller
            val alive = withContext(Dispatchers.IO) { sessionAlive(installer, id) }
            if (!alive) {
                // Gone meanwhile (3 days, storage cleared): downloaded again.
                Problems.expected("update.session.gone", IllegalStateException("held session gone"))
                prefs.edit {
                    remove(KEY_SESSION_ID)
                    remove(KEY_SESSION_READY)
                }
                startDownload()
                return@launch
            }
            mutableUi.update { it.copy(download = UpdateDownload(held.version, 0, 0)) }
            withContext(Dispatchers.IO) { commit(installer, id, held.version) }
        }
    }

    /** « Après l'enregistrement » (or « Plus tard »): the session stays ready, the dialog comes back at the end. */
    fun postponeHeld() = mutableUi.update { it.copy(held = it.held?.copy(shown = false)) }

    /** The dialog of the download is closed: the download goes on, its notification stays. */
    fun hideProgress() = mutableUi.update { it.copy(download = it.download?.copy(shown = false)) }

    /** « Annuler » or « Annuler la mise à jour »: the task stops and the session is dropped. */
    fun cancelDownload() {
        EventLog.event("update.cancel", "version" to ui.value.download?.version)
        dropSession(cancelWork = true)
        mutableUi.update { it.copy(download = null, failed = false, noSpace = false, interrupted = false) }
    }

    fun dismissFailed() {
        mutableUi.update { it.copy(download = null, failed = false, noSpace = false) }
    }

    fun dismissRefused() = mutableUi.update { it.copy(refused = false) }

    fun dismissNotForPhone() = mutableUi.update { it.copy(notForPhone = null) }

    /** The screen started Android's confirmation: it is not started twice. */
    fun confirmStarted() = mutableUi.update { it.copy(confirm = null) }

    /** What the task of [UpdateDownloadWorker] tells WorkManager. */
    enum class Outcome {
        DONE,
        RETRY,
        FAILED,
    }

    /**
     * The download of the version noted by [startDownload], run by [UpdateDownloadWorker]: resumes the session of the
     * package installer where it stopped (HTTP range), checks the SHA-256 of GitHub, then installs or holds the APK.
     */
    suspend fun runDownload(stopped: () -> Boolean): Outcome =
        withContext(Dispatchers.IO) {
            val target = savedTarget() ?: return@withContext Outcome.DONE
            if (prefs.getBoolean(KEY_SESSION_READY, false)) return@withContext Outcome.DONE
            val installer = context.packageManager.packageInstaller
            mutableUi.update {
                it.copy(
                    interrupted = false,
                    failed = false,
                    noSpace = false,
                    download =
                        UpdateDownload(
                            target.version,
                            it.download?.doneBytes ?: 0,
                            target.size,
                            it.download?.shown ?: false,
                        ),
                )
            }
            try {
                download(installer, target)
            } catch (e: NoRoom) {
                dropSession(cancelWork = false)
                EventLog.event("update.failed", "version" to target.version, "noSpace" to true)
                Problems.expected("update.download", e, "noSpace" to true)
                failed(noSpace = true)
                Outcome.FAILED
            } catch (e: NotACut) {
                dropSession(cancelWork = false)
                EventLog.event("update.failed", "version" to target.version, "error" to e.toString())
                Problems.expected("update.download", e)
                failed(noSpace = false)
                Outcome.FAILED
            } catch (e: IOException) {
                if (stopped()) {
                    Problems.expected("update.download.stopped", e)
                    return@withContext Outcome.RETRY
                }
                // A cut: the session is kept, WorkManager runs the task again once the network is back (§ 3.2).
                EventLog.event("update.cut", "version" to target.version, "error" to e.toString())
                Problems.expected("update.download.cut", e)
                mutableUi.update { it.copy(interrupted = true) }
                UpdateNotifications.cancelProgress(context)
                UpdateNotifications.waiting(context, ui.value.download?.doneBytes ?: 0, target.size)
                Outcome.RETRY
            }
        }

    private suspend fun download(
        installer: PackageInstaller,
        target: Target,
    ): Outcome {
        var id = prefs.getInt(KEY_SESSION_ID, NO_SESSION)
        if (!sessionAlive(installer, id)) {
            if (id != NO_SESSION) Problems.expected("update.session.gone", IllegalStateException("session gone"))
            id = installer.createSession(sessionParams(target.size))
            prefs.edit { putInt(KEY_SESSION_ID, id) }
        }
        val digest = MessageDigest.getInstance("SHA-256")
        var written = readSession(installer, id, target.name, digest)
        if (target.size in 1 until written) written = restart(digest)
        if (lacksRoomFor(UpdateDecision.neededBytes(target.size, written))) throw NoRoom()
        if (written > 0) EventLog.event("update.resume", "version" to target.version, "offset" to written)
        // Already whole (the task stopped between the download and the installation): nothing left to fetch.
        val total =
            if (target.size > 0 &&
                written == target.size
            ) {
                written
            } else {
                fetchInto(installer, id, target, written, digest)
            }
        if (target.size > 0 && total != target.size) throw IOException("incomplete: $total of ${target.size}")
        val sha = digest.digest().joinToString("") { "%02x".format(it) }
        val expected = target.sha256
        if (expected != null && sha != expected) {
            // Another file than GitHub's: one new try from zero, then « Téléchargement interrompu » (§ 3.2, point 5).
            val again = prefs.getString(KEY_DIGEST_RETRIED, null) != target.version
            Problems.expected("update.digest", IOException("digest differs"), "again" to again)
            if (again) {
                abandon(installer, id)
                prefs.edit {
                    remove(KEY_SESSION_ID)
                    putString(KEY_DIGEST_RETRIED, target.version)
                }
                return download(installer, target)
            }
            dropSession(cancelWork = false)
            failed(noSpace = false)
            return Outcome.FAILED
        }
        UpdateNotifications.cancelProgress(context)
        val now = hold
        if (now != UpdateHold.NONE) {
            // Ready, but an installation would stop a recording, a sharing or a guidance (answer 3, A).
            prefs.edit { putBoolean(KEY_SESSION_READY, true) }
            EventLog.event("update.held", "version" to target.version, "hold" to now.name)
            mutableUi.update {
                it.copy(download = null, held = HeldInstall(target.version, now, shown = onScreen))
            }
            if (!onScreen) UpdateNotifications.ready(context, target.version)
            return Outcome.DONE
        }
        commit(installer, id, target.version)
        return Outcome.DONE
    }

    private fun restart(digest: MessageDigest): Long {
        digest.reset()
        return 0
    }

    /** Writes the rest of the APK after [from] bytes into the session [id]; returns the size of the file. */
    private suspend fun fetchInto(
        installer: PackageInstaller,
        id: Int,
        target: Target,
        from: Long,
        digest: MessageDigest,
    ): Long {
        val request =
            Request
                .Builder()
                .url(target.url)
                .header("User-Agent", USER_AGENT)
                .apply { if (from > 0) header("Range", "bytes=$from-") }
                .build()
        client.newCall(request).execute().use { response ->
            val body = response.body ?: throw IOException("no body")
            var offset = from
            when (val code = response.code) {
                HTTP_PARTIAL -> {
                    val range = ContentRange.parse(response.header("Content-Range"))
                    if (range == null || range.start != from || (target.size > 0 && range.total != target.size)) {
                        // Another file behind the link: a new session, a new download (§ 3.2, point 4).
                        return replaced(installer, target, digest, "range")
                    }
                }

                HTTP_OK -> {
                    if (from > 0) {
                        EventLog.event("update.resume", "version" to target.version, "offset" to 0, "ignored" to from)
                        offset = restart(digest)
                    }
                }

                HTTP_RANGE_NOT_SATISFIABLE -> {
                    return replaced(installer, target, digest, "416")
                }

                in HTTP_CLIENT_ERRORS -> {
                    throw NotACut("HTTP $code")
                }

                else -> {
                    throw IOException("HTTP $code")
                }
            }
            val size = if (target.size > 0) target.size else offset + body.contentLength()
            installer.openSession(id).use { session ->
                session.openWrite(target.name, offset, (size - offset).coerceAtLeast(-1)).use { output ->
                    var shown = offset
                    body.byteStream().use { input ->
                        val buffer = ByteArray(BUFFER_BYTES)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            offset += read
                            if (offset - shown >= STEP_BYTES) {
                                shown = offset
                                progress(offset, size)
                            }
                        }
                    }
                    session.fsync(output)
                }
            }
            progress(offset, size)
            EventLog.event("update.downloaded", "version" to target.version, "bytes" to offset)
            return offset
        }
    }

    /** The file behind the link changed: the session is dropped and the download starts again in a new one. */
    private suspend fun replaced(
        installer: PackageInstaller,
        target: Target,
        digest: MessageDigest,
        why: String,
    ): Long {
        Problems.expected("update.range", IOException(why))
        abandon(installer, prefs.getInt(KEY_SESSION_ID, NO_SESSION))
        val id = installer.createSession(sessionParams(target.size))
        prefs.edit { putInt(KEY_SESSION_ID, id) }
        return fetchInto(installer, id, target, restart(digest), digest)
    }

    /** Reads what the session [id] already holds of [name] into [digest]; returns its length (0 when none). */
    private fun readSession(
        installer: PackageInstaller,
        id: Int,
        name: String,
        digest: MessageDigest,
    ): Long =
        catchExpected("update.session.read", IOException::class, SecurityException::class) {
            installer.openSession(id).use { session ->
                if (name !in session.names) return@use 0L
                var count = 0L
                session.openRead(name).use { input ->
                    val buffer = ByteArray(BUFFER_BYTES)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        digest.update(buffer, 0, read)
                        count += read
                    }
                }
                count
            }
        }.getOrElse {
            digest.reset()
            0L
        }

    /** Hands the session [id] to Android; its answer comes through [UpdateInstallReceiver]. */
    private fun commit(
        installer: PackageInstaller,
        id: Int,
        version: String,
    ) {
        // Read by AppUpdatedReceiver in the new version: « ✅ ToolMap est à jour » (P41.18.5).
        prefs.edit {
            putString(KEY_STARTED_VERSION, version)
            putLong(KEY_STARTED_AT, clock())
            remove(KEY_SESSION_READY)
        }
        mutableUi.update { it.copy(installing = true) }
        EventLog.event(
            "update.commit",
            "version" to version,
            "silent" to (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S),
        )
        val mutable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        val answer =
            PendingIntent.getBroadcast(
                context,
                id,
                Intent(context, UpdateInstallReceiver::class.java).setAction(UpdateInstallReceiver.ACTION),
                PendingIntent.FLAG_UPDATE_CURRENT or mutable,
            )
        catchExpected("update.commit", IOException::class, SecurityException::class) {
            installer.openSession(id).use { it.commit(answer.intentSender) }
        }.onFailure {
            dropSession(cancelWork = false)
            failed(noSpace = false)
        }
    }

    /** The answer of the package installer to the session of [commit] (through [UpdateInstallReceiver]). */
    fun onInstallStatus(
        status: Int,
        confirm: Intent?,
        message: String?,
    ) {
        EventLog.event("update.install", "status" to status, "message" to message)
        val version = prefs.getString(KEY_SESSION_VERSION, null) ?: ui.value.available?.version?.toString().orEmpty()
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            // Android asks (Android 8 to 11, or a rule of § 3.3 not met): its confirmation, as before.
            EventLog.event("update.silent", "refused" to true, "sdk" to Build.VERSION.SDK_INT)
            if (confirm != null) {
                mutableUi.update {
                    it.copy(confirm = confirm, installing = false, download = it.download?.copy(shown = false))
                }
                UpdateNotifications.ready(context, version)
            }
            return
        }
        if (status == PackageInstaller.STATUS_SUCCESS) {
            EventLog.event("update.done", "version" to version)
            clearSession()
            UpdateNotifications.cancel(context)
            mutableUi.update { it.copy(download = null, confirm = null, installing = false) }
            return
        }
        val refusal = InstallRefusal.of(status, message)
        val minSdk = prefs.getInt(KEY_SESSION_MIN_SDK, 0).takeIf { it > 0 }
        val abis =
            prefs
                .getString(KEY_SESSION_ABIS, null)
                ?.split(',')
                ?.filter { it.isNotEmpty() }
                .orEmpty()
        // Android drops a session whose commit failed: nothing to resume.
        clearSession()
        UpdateNotifications.cancel(context)
        refusal.cause?.let { cause ->
            val expectedOnDebug = BuildConfig.DEV_TOOLS && refusal.code == InstallRefusal.OTHER_KEY
            if (!expectedOnDebug) {
                reportOnce(version, cause) { device ->
                    UpdateReports.refused(
                        version,
                        refusal,
                        minSdk,
                        abis,
                        Build.SUPPORTED_ABIS.toList(),
                        device,
                        clock(),
                    )
                }
            }
        }
        mutableUi.update { it.copy(confirm = null, installing = false) }
        when (refusal.screen) {
            RefusalScreen.OTHER_KEY -> {
                mutableUi.update { it.copy(download = null, refused = true) }
            }

            RefusalScreen.NOT_FOR_THIS_PHONE -> {
                // Kept aside: no longer offered nor downloaded, the red dot goes out; a higher one is checked (§ 3.8).
                prefs.edit { putStringSet(KEY_INCOMPATIBLE, incompatible() + version) }
                mutableUi.update {
                    it.copy(
                        download = null,
                        notForPhone = version,
                        available = if (it.available?.version?.toString() == version) null else it.available,
                        banner = false,
                    )
                }
            }

            RefusalScreen.NO_SPACE -> {
                failed(noSpace = true)
            }

            RefusalScreen.FAILED -> {
                failed(noSpace = false)
            }

            RefusalScreen.NOTHING -> {
                mutableUi.update { it.copy(download = null) }
            }
        }
    }

    /** A newer version left out at the check: the event log always, a report once per version and cause (§ 3.10). */
    private fun onLeftOut(
        unfit: UnfitVersion,
        phone: PhoneSpec,
    ) {
        val version = unfit.apk.version.toString()
        val needs = unfit.apk.requirements
        EventLog.event(
            "update.unfit",
            "version" to version,
            "cause" to unfit.cause.name,
            "minSdk" to needs?.minSdk,
            "abis" to needs?.abis?.joinToString(","),
            "phoneAbis" to phone.abis.joinToString(","),
        )
        when (unfit.cause) {
            UnfitCause.NO_REQUIREMENTS -> {
                // A publication fault, the same for every phone: a bug ticket, except from a test setting.
                if (testSetting()) {
                    Problems.expected("update.requirements", IllegalStateException("release without its toolmap line"))
                } else {
                    Problems.unexpected("update.requirements", "release without its toolmap line")
                }
            }

            UnfitCause.ANDROID_TOO_OLD, UnfitCause.NO_MATCHING_ABI -> {
                val cause =
                    if (unfit.cause == UnfitCause.ANDROID_TOO_OLD) {
                        UpdateFailureCause.ANDROID_TOO_OLD
                    } else {
                        UpdateFailureCause.NO_MATCHING_ABI
                    }
                reportOnce(version, cause) { device ->
                    UpdateReports.unfit(
                        version,
                        cause,
                        needs?.minSdk,
                        needs?.abis.orEmpty(),
                        phone.abis,
                        device,
                        clock(),
                    )
                }
            }

            UnfitCause.REFUSED_BEFORE -> {
                Unit
            }
        }
    }

    /** Queues the report of a failure once per version and cause (`update_failures_reported`, 20 at most). */
    private fun reportOnce(
        version: String,
        cause: UpdateFailureCause,
        report: (ProblemDevice) -> ProblemReport,
    ) {
        val memory =
            prefs
                .getString(KEY_FAILURES_REPORTED, null)
                .orEmpty()
                .lines()
                .mapNotNull(ReportedFailure::decode)
        val next = ReportedFailure.remember(memory, ReportedFailure(version, cause)) ?: return
        prefs.edit { putString(KEY_FAILURES_REPORTED, next.joinToString("\n") { it.encode() }) }
        if (testSetting()) {
            // A report born of a test setting goes to a queue of its own, never sent (§ 3.10).
            val device = AppProblems.device() ?: return
            catchExpected("update.report.test", IOException::class) {
                ProblemQueue(context.filesDir, ProblemQueue.TEST_FOLDER).add(report(device))
            }
        } else {
            AppProblems.record(report)
        }
    }

    /** Whether a test setting of the debug APK is in force (`installed_override`, `note_override`). */
    private fun testSetting(): Boolean =
        BuildConfig.DEV_TOOLS && (prefs.contains(KEY_INSTALLED_OVERRIDE) || prefs.contains(KEY_NOTE_OVERRIDE))

    private fun failed(noSpace: Boolean) {
        UpdateNotifications.cancel(context)
        mutableUi.update {
            it.copy(
                download = it.download?.copy(shown = true),
                failed = true,
                noSpace = noSpace,
                interrupted = false,
                installing = false,
            )
        }
    }

    private fun fetchReleases(): List<PublishedApk>? =
        try {
            val request =
                Request
                    .Builder()
                    .url(GitHubReleases.API_URL)
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", USER_AGENT)
                    .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string()
                if (response.isSuccessful && body != null) withTestNote(GitHubReleases.apks(body)) else null
            }
        } catch (e: IOException) {
            EventLog.event("update.unreachable", "error" to e.toString())
            Problems.expected("update.latest.fetch", e)
            null
        }

    /** The debug APK may give every release a test note (`note_override`): `minSdk=99`, or none at all (§ 5). */
    private fun withTestNote(apks: List<PublishedApk>): List<PublishedApk> {
        if (!BuildConfig.DEV_TOOLS) return apks
        val note = prefs.getString(KEY_NOTE_OVERRIDE, null) ?: return apks
        return apks.map { it.copy(note = note, requirements = ApkRequirements.fromNote(note)) }
    }

    private fun enqueue() {
        val request =
            OneTimeWorkRequestBuilder<UpdateDownloadWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setBackoffCriteria(BackoffPolicy.LINEAR, BACKOFF_SECONDS, TimeUnit.SECONDS)
                .build()
        WorkManager.getInstance(
            context,
        ).enqueueUniqueWork(UpdateDownloadWorker.NAME, ExistingWorkPolicy.REPLACE, request)
    }

    private fun sessionParams(size: Long) =
        PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(context.packageName)
            if (size > 0) setSize(size)
            // Android 12 and more install an update of the app by itself without asking, with the permission
            // UPDATE_PACKAGES_WITHOUT_USER_ACTION (P41.18.4, § 3.3); otherwise it answers STATUS_PENDING_USER_ACTION.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
            }
        }

    private fun sessionAlive(
        installer: PackageInstaller,
        id: Int,
    ): Boolean = id != NO_SESSION && installer.mySessions.any { it.sessionId == id }

    private fun progress(
        done: Long,
        total: Long,
    ) {
        mutableUi.update { it.copy(download = it.download?.copy(doneBytes = done, totalBytes = total)) }
        UpdateNotifications.progress(context, ui.value.download?.version.orEmpty(), done, total)
    }

    /**
     * Whether Android cannot set aside [bytes] where it writes its sessions (the app data volume), clearable caches
     * counted; a size unknown or a storage that does not answer is not taken for a full phone.
     */
    private fun lacksRoomFor(bytes: Long): Boolean {
        if (bytes <= 0) return false
        val storage = context.getSystemService(StorageManager::class.java) ?: return false
        return catchExpected("update.room", IOException::class) {
            storage.getAllocatableBytes(StorageManager.UUID_DEFAULT) < bytes
        }.getOrDefault(false)
    }

    /** Drops the session of a download (cancelled, failed, superseded) and forgets it. */
    private fun dropSession(cancelWork: Boolean) {
        if (cancelWork) WorkManager.getInstance(context).cancelUniqueWork(UpdateDownloadWorker.NAME)
        abandon(context.packageManager.packageInstaller, prefs.getInt(KEY_SESSION_ID, NO_SESSION))
        clearSession()
        UpdateNotifications.cancel(context)
    }

    private fun clearSession() =
        prefs.edit {
            listOf(
                KEY_SESSION_ID,
                KEY_SESSION_VERSION,
                KEY_SESSION_URL,
                KEY_SESSION_SIZE,
                KEY_SESSION_SHA256,
                KEY_SESSION_MIN_SDK,
                KEY_SESSION_ABIS,
                KEY_SESSION_READY,
                KEY_DIGEST_RETRIED,
            ).forEach(::remove)
        }

    private fun abandon(
        installer: PackageInstaller,
        id: Int,
    ) {
        if (id == NO_SESSION) return
        // Best effort: Android refuses a session that is already gone.
        catchExpected("update.session.abandon", SecurityException::class) { installer.abandonSession(id) }
    }

    /** A download that was going on when the process died: its dialog closed, the task goes on with WorkManager. */
    private fun restoreSession() {
        val target = savedTarget() ?: return
        if (prefs.getBoolean(KEY_SESSION_READY, false)) {
            mutableUi.update { it.copy(held = HeldInstall(target.version, UpdateHold.NONE, shown = false)) }
        } else {
            mutableUi.update { it.copy(download = UpdateDownload(target.version, 0, target.size, shown = false)) }
        }
    }

    /** The first start of a new version: « 🎉 … installée » on the map (P41.18.5), also after an install by hand. */
    private fun noteNewVersion() {
        val current = BuildConfig.VERSION_NAME
        val seen = prefs.getString(KEY_LAST_SEEN, null)
        if (seen != current) {
            prefs.edit { putString(KEY_LAST_SEEN, current) }
            if (seen != null) mutableUi.update { it.copy(installedBanner = current) }
        }
    }

    private fun savedTarget(): Target? {
        val version = prefs.getString(KEY_SESSION_VERSION, null) ?: return null
        val url = prefs.getString(KEY_SESSION_URL, null) ?: return null
        return Target(version, url, prefs.getLong(KEY_SESSION_SIZE, 0), prefs.getString(KEY_SESSION_SHA256, null))
    }

    private fun incompatible(): Set<String> = prefs.getStringSet(KEY_INCOMPATIBLE, emptySet()).orEmpty()

    private fun canInstall(): Boolean = context.packageManager.canRequestPackageInstalls()

    /** This APK's version; a debug build reads the one a test wrote in its preferences (`installed_override`). */
    private fun installedVersion(): String =
        (if (BuildConfig.DEV_TOOLS) prefs.getString(KEY_INSTALLED_OVERRIDE, null) else null) ?: BuildConfig.VERSION_NAME

    /** The version being downloaded, as noted at its start. */
    private data class Target(
        val version: String,
        val url: String,
        val size: Long,
        val sha256: String?,
    ) {
        val name: String get() = "ToolMap-$version.apk"
    }

    /** Not enough room for the rest of the APK and its libraries. */
    private class NoRoom : IOException("no room")

    /** An error that is not a cut (the file is gone, refused): the session is dropped. */
    private class NotACut(
        message: String,
    ) : IOException(message)

    /** The line of « Partager l'app » (P41.18.10, § 3.9): what the link gives, and for which phones. */
    fun shareLine(ui: UpdateUi): ShareLine? {
        val latest = ui.latestSeen
        val minSdk = ui.latestMinSdk
        val fits = (minSdk == null || minSdk <= Build.VERSION.SDK_INT) && ui.unfit?.apk?.version?.toString() != latest
        return ShareTarget.line(latest, minSdk, fits, ui.installed, context.applicationInfo.minSdkVersion)
    }

    companion object {
        const val PREFS = "updates"
        const val KEY_STARTED_VERSION = "update_started_version"
        const val KEY_STARTED_AT = "update_started_at"
        const val WHATS_NEW_ASSET = "nouveautes.md"
        private const val KEY_CHECK_ON_LAUNCH = "check_on_launch"
        private const val KEY_INSTALLED_OVERRIDE = "installed_override"
        private const val KEY_NOTE_OVERRIDE = "note_override"
        private const val KEY_PENDING_PERMISSION = "pending_permission"
        private const val KEY_SESSION_ID = "session_id"
        private const val KEY_SESSION_VERSION = "session_version"
        private const val KEY_SESSION_URL = "session_url"
        private const val KEY_SESSION_SIZE = "session_size"
        private const val KEY_SESSION_SHA256 = "session_sha256"
        private const val KEY_SESSION_MIN_SDK = "session_min_sdk"
        private const val KEY_SESSION_ABIS = "session_abis"
        private const val KEY_SESSION_READY = "session_ready"
        private const val KEY_DIGEST_RETRIED = "digest_retried"
        private const val KEY_INCOMPATIBLE = "update_incompatible"
        private const val KEY_FAILURES_REPORTED = "update_failures_reported"
        private const val KEY_UNFIT_BANNER = "unfit_banner_shown"
        private const val KEY_LAST_SEEN = "last_seen_version"
        private const val KEY_LATEST_MIN_SDK = "latest_min_sdk"
        private const val KEY_LATEST_SEEN = "latest_seen"
        private const val NO_SESSION = -1
        private const val TIMEOUT_SECONDS = 30L
        private const val BACKOFF_SECONDS = 10L
        private const val BUFFER_BYTES = 64 * 1024
        private const val STEP_BYTES = 512 * 1024L
        private const val HTTP_OK = 200
        private const val HTTP_PARTIAL = 206
        private const val HTTP_RANGE_NOT_SATISFIABLE = 416
        private val HTTP_CLIENT_ERRORS = 400..499
        private val USER_AGENT = "ToolMap/${BuildConfig.VERSION_NAME} (Android)"
    }
}

/** `Content-Range: bytes 1000-1999/83175838`, read. */
internal data class ContentRange(
    val start: Long,
    val end: Long,
    val total: Long,
) {
    companion object {
        private val FORM = Regex("""^\s*bytes\s+(\d+)-(\d+)/(\d+)\s*$""")

        fun parse(header: String?): ContentRange? {
            val match = FORM.matchEntire(header ?: return null) ?: return null
            val (start, end, total) = match.destructured
            return ContentRange(start.toLong(), end.toLong(), total.toLong())
        }
    }
}
