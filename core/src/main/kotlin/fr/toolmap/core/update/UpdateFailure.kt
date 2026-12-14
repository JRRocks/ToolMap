package fr.toolmap.core.update

/*
 * The failures of an update on a phone, each followed in GitHub (P41.18.12, docs/specs/app-update.md § 3.10): a version
 * left out at the check, or refused by Android's package installer. The installer gives a status (EXTRA_STATUS) and a
 * message whose head is Android's own code: its name (`INSTALL_FAILED_OLDER_SDK: …`) or, for ten codes that
 * `PackageManager.installStatusToString` does not name, the number (`-126: …`).
 */

/** The cause of a failure, as the ticket names it (§ 3.10). */
enum class UpdateFailureCause {
    ANDROID_TOO_OLD,
    NO_MATCHING_ABI,
    REFUSED_INCOMPATIBLE,
    REFUSED_CONFLICT,
    REFUSED_INVALID,
    REFUSED_VERIFICATION,
    REFUSED_BLOCKED,
    REFUSED_OTHER,
}

/** What the screen shows after Android refused the APK (§ 3.6, § 3.8). */
enum class RefusalScreen {
    /** « Installation refusée »: another signing key, the only case left (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). */
    OTHER_KEY,

    /** « 📵 Pas pour ce téléphone »: the version is kept aside and no longer offered (answers 11 and 11 bis, A). */
    NOT_FOR_THIS_PHONE,

    /** « Pas assez de place ». */
    NO_SPACE,

    /** « Téléchargement interrompu ». */
    FAILED,

    /** Nothing said: Android's dialog was cancelled, or the verifier refused (the offer stays). */
    NOTHING,
}

/** Android's answer to an installation, read: the status, the code at the head of its message, and what follows. */
data class InstallRefusal(
    val status: Int,
    /** `INSTALL_FAILED_…`, `INSTALL_PARSE_FAILED_…`, or a negative number (`-126`); `null` when the message has none. */
    val code: String?,
    /** The rest of the message, as Android wrote it (scrubbed before it goes into a report). */
    val detail: String,
) {
    /** The name of a numeric [code] Android does not name itself (`-126` → `INSTALL_FAILED_DUPLICATE_PERMISSION_GROUP`). */
    val codeName: String? get() = code?.let { NUMERIC_CODES[it] }

    /** The cause of the ticket; `null` when the failure makes no report (room, cancel, success, waiting). */
    val cause: UpdateFailureCause?
        get() =
            when (status) {
                InstallStatus.FAILURE_INCOMPATIBLE -> {
                    UpdateFailureCause.REFUSED_INCOMPATIBLE
                }

                InstallStatus.FAILURE_CONFLICT -> {
                    UpdateFailureCause.REFUSED_CONFLICT
                }

                InstallStatus.FAILURE_INVALID -> {
                    UpdateFailureCause.REFUSED_INVALID
                }

                InstallStatus.FAILURE_BLOCKED -> {
                    UpdateFailureCause.REFUSED_BLOCKED
                }

                InstallStatus.FAILURE_ABORTED -> {
                    when (code) {
                        "INSTALL_FAILED_ABORTED" -> {
                            null
                        }

                        "INSTALL_FAILED_VERIFICATION_FAILURE", "INSTALL_FAILED_VERIFICATION_TIMEOUT" -> {
                            UpdateFailureCause.REFUSED_VERIFICATION
                        }

                        else -> {
                            UpdateFailureCause.REFUSED_OTHER
                        }
                    }
                }

                InstallStatus.FAILURE_STORAGE, InstallStatus.SUCCESS, InstallStatus.PENDING_USER_ACTION -> {
                    null
                }

                else -> {
                    UpdateFailureCause.REFUSED_OTHER
                }
            }

    /** The screen this answer leads to (§ 3.6). */
    val screen: RefusalScreen
        get() =
            when (status) {
                InstallStatus.FAILURE_INCOMPATIBLE -> {
                    RefusalScreen.NOT_FOR_THIS_PHONE
                }

                InstallStatus.FAILURE_CONFLICT -> {
                    if (code == OTHER_KEY) RefusalScreen.OTHER_KEY else RefusalScreen.NOT_FOR_THIS_PHONE
                }

                InstallStatus.FAILURE_STORAGE -> {
                    RefusalScreen.NO_SPACE
                }

                InstallStatus.FAILURE_ABORTED -> {
                    RefusalScreen.NOTHING
                }

                else -> {
                    RefusalScreen.FAILED
                }
            }

    /** Whether the refused version is kept aside (`update_incompatible`) and no longer offered (§ 3.8). */
    val keepsVersionAside: Boolean get() = screen == RefusalScreen.NOT_FOR_THIS_PHONE

    /** The name of [status] in the ticket (`STATUS_FAILURE_INCOMPATIBLE`). */
    val statusName: String get() = InstallStatus.name(status)

    companion object {
        const val OTHER_KEY = "INSTALL_FAILED_UPDATE_INCOMPATIBLE"

        private val HEAD =
            Regex("""^\s*(INSTALL_(?:PARSE_)?FAILED_[A-Z0-9_]+|INSTALL_[A-Z_]+|-\d{1,4})\s*:?\s*([\s\S]*)$""")

        /** The ten codes Android writes as a number, the same in Android 14, 15 and 16 (§ 3.10). */
        val NUMERIC_CODES =
            mapOf(
                "-26" to "INSTALL_FAILED_PERMISSION_MODEL_DOWNGRADE",
                "-27" to "INSTALL_FAILED_SANDBOX_VERSION_DOWNGRADE",
                "-119" to "INSTALL_FAILED_OTHER_STAGED_SESSION_IN_PROGRESS",
                "-120" to "INSTALL_FAILED_MULTIPACKAGE_INCONSISTENCY",
                "-124" to "INSTALL_PARSE_FAILED_RESOURCES_ARSC_COMPRESSED",
                "-125" to "INSTALL_PARSE_FAILED_SKIPPED",
                "-126" to "INSTALL_FAILED_DUPLICATE_PERMISSION_GROUP",
                "-127" to "INSTALL_FAILED_BAD_PERMISSION_GROUP",
                "-128" to "INSTALL_ACTIVATION_FAILED",
                "-129" to "INSTALL_FAILED_PRE_APPROVAL_NOT_AVAILABLE",
            )

        /** Reads [message] (EXTRA_STATUS_MESSAGE) for the answer [status]. */
        fun of(
            status: Int,
            message: String?,
        ): InstallRefusal {
            val text = message.orEmpty()
            val match = HEAD.matchEntire(text) ?: return InstallRefusal(status, null, text.trim())
            return InstallRefusal(status, match.groupValues[1], match.groupValues[2].trim())
        }
    }
}

/** The statuses of `PackageInstaller` (their values never change: public API), readable on the JVM. */
object InstallStatus {
    const val PENDING_USER_ACTION = -1
    const val SUCCESS = 0
    const val FAILURE = 1
    const val FAILURE_BLOCKED = 2
    const val FAILURE_ABORTED = 3
    const val FAILURE_INVALID = 4
    const val FAILURE_CONFLICT = 5
    const val FAILURE_STORAGE = 6
    const val FAILURE_INCOMPATIBLE = 7
    const val FAILURE_TIMEOUT = 8

    private val NAMES =
        mapOf(
            PENDING_USER_ACTION to "STATUS_PENDING_USER_ACTION",
            SUCCESS to "STATUS_SUCCESS",
            FAILURE to "STATUS_FAILURE",
            FAILURE_BLOCKED to "STATUS_FAILURE_BLOCKED",
            FAILURE_ABORTED to "STATUS_FAILURE_ABORTED",
            FAILURE_INVALID to "STATUS_FAILURE_INVALID",
            FAILURE_CONFLICT to "STATUS_FAILURE_CONFLICT",
            FAILURE_STORAGE to "STATUS_FAILURE_STORAGE",
            FAILURE_INCOMPATIBLE to "STATUS_FAILURE_INCOMPATIBLE",
            FAILURE_TIMEOUT to "STATUS_FAILURE_TIMEOUT",
        )

    /** The statuses a report may carry: a fixed list (§ 3.10). */
    val KNOWN_NAMES: Collection<String> get() = NAMES.values

    fun name(status: Int): String = NAMES[status] ?: "STATUS_$status"
}

/** Removes the names of other apps from Android's message (§ 3.10): `com.example.other` → `<paquet>`. */
object PackageNames {
    private val NAME = Regex("""\b[a-zA-Z][a-zA-Z0-9_]*(?:\.[a-zA-Z0-9_]+)+\b""")

    fun scrub(text: String): String =
        NAME.replace(text) { m ->
            val name = m.value
            if (name == "fr.toolmap" || name.startsWith("fr.toolmap.")) name else "<paquet>"
        }
}

/** One failure already reported on this phone: a version and a cause (memory `update_failures_reported`). */
data class ReportedFailure(
    val version: String,
    val cause: UpdateFailureCause,
) {
    fun encode(): String = "$version:${cause.name}"

    companion object {
        const val MAX = 20

        fun decode(text: String): ReportedFailure? {
            val version = text.substringBefore(':', "")
            val cause = UpdateFailureCause.entries.firstOrNull { it.name == text.substringAfter(':', "") }
            return if (version.isEmpty() || cause == null) null else ReportedFailure(version, cause)
        }

        /** [memory] with [failure] added at its end, the [MAX] latest kept; `null` when it was already there. */
        fun remember(
            memory: List<ReportedFailure>,
            failure: ReportedFailure,
        ): List<ReportedFailure>? = if (failure in memory) null else (memory + failure).takeLast(MAX)
    }
}
