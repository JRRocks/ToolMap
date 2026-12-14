package fr.toolmap.core.problem

import fr.toolmap.core.update.AndroidVersions
import fr.toolmap.core.update.AppVersion
import fr.toolmap.core.update.InstallRefusal
import fr.toolmap.core.update.KNOWN_ABIS
import fr.toolmap.core.update.PackageNames
import fr.toolmap.core.update.UpdateFailureCause
import kotlinx.serialization.Serializable

/**
 * The block of a report [ProblemKind.UPDATE] (P41.18.12, docs/specs/app-update.md § 3.10): an update that failed on a
 * phone, a version left out at the check or refused by Android. Only fixed lists, versions and Android's code: the one
 * free text, Android's message, is scrubbed by [ProblemScrubber], then the names of other apps become `<paquet>`.
 */
@Serializable
data class UpdateFailureBlock(
    /** The versions refused for this cause, highest first (at most [MAX_VERSIONS] once merged). */
    val versions: List<String>,
    val cause: UpdateFailureCause,
    /** The lowest Android the version asks for (API level), when its release says it. */
    val minSdk: Int? = null,
    /** The same in plain words (« 9 »). */
    val android: String? = null,
    val versionAbis: List<String> = emptyList(),
    val phoneAbis: List<String> = emptyList(),
    /** Refusals only: the status of the installer (`STATUS_FAILURE_INCOMPATIBLE`) and Android's code. */
    val status: String? = null,
    val code: String? = null,
    val codeName: String? = null,
) {
    /** This block with the versions of [other] added, without doubles, the [MAX_VERSIONS] highest kept. */
    fun mergedWith(other: UpdateFailureBlock): UpdateFailureBlock =
        copy(
            versions =
                (versions + other.versions)
                    .distinct()
                    .sortedWith(compareByDescending<String> { AppVersion.parse(it) ?: AppVersion(emptyList()) })
                    .take(MAX_VERSIONS),
        )

    companion object {
        const val MAX_VERSIONS = 10
    }
}

/** Builds the reports of update failures. */
object UpdateReports {
    /** A version left out at the check ([UpdateFailureCause.ANDROID_TOO_OLD] or [UpdateFailureCause.NO_MATCHING_ABI]). */
    fun unfit(
        version: String,
        cause: UpdateFailureCause,
        minSdk: Int?,
        versionAbis: List<String>,
        phoneAbis: List<String>,
        device: ProblemDevice,
        atMs: Long,
    ): ProblemReport =
        build(
            UpdateFailureBlock(
                versions = listOf(version),
                cause = cause,
                minSdk = minSdk,
                android = minSdk?.let(AndroidVersions::name),
                versionAbis = versionAbis.filter { it in KNOWN_ABIS },
                phoneAbis = phoneAbis.filter { it in KNOWN_ABIS },
            ),
            message = "",
            device = device,
            atMs = atMs,
        )

    /** A version Android refused ([refusal] must have a cause). */
    fun refused(
        version: String,
        refusal: InstallRefusal,
        minSdk: Int?,
        versionAbis: List<String>,
        phoneAbis: List<String>,
        device: ProblemDevice,
        atMs: Long,
    ): ProblemReport {
        val cause = requireNotNull(refusal.cause) { "a refusal without a report" }
        return build(
            UpdateFailureBlock(
                versions = listOf(version),
                cause = cause,
                minSdk = minSdk,
                android = minSdk?.let(AndroidVersions::name),
                versionAbis = versionAbis.filter { it in KNOWN_ABIS },
                phoneAbis = phoneAbis.filter { it in KNOWN_ABIS },
                status = refusal.statusName,
                code = refusal.code,
                codeName = refusal.codeName,
            ),
            message = message(refusal.detail),
            device = device,
            atMs = atMs,
        )
    }

    /** Android's message, scrubbed, then without the names of other apps (§ 3.10). */
    fun message(detail: String?): String = PackageNames.scrub(ProblemScrubber.message(detail))

    private fun build(
        block: UpdateFailureBlock,
        message: String,
        device: ProblemDevice,
        atMs: Long,
    ): ProblemReport =
        ProblemReport(
            fp = ProblemFingerprint.update(block),
            kind = ProblemKind.UPDATE,
            where = "update",
            error = block.cause.name,
            message = message,
            stack = "",
            thread = "update",
            device = device,
            update = block,
            firstMs = atMs,
        )
}
