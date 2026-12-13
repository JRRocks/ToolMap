package fr.toolmap.core.update

/*
 * Whether a published version goes on this phone, before it is offered (P41.18.9, docs/specs/app-update.md § 3.8):
 * the CI writes in the note of each release `android-<version>` a hidden line read from the APK it built,
 * `<!-- toolmap: minSdk=26 abis=arm64-v8a,armeabi-v7a,x86_64 -->`; the app compares it with the phone. A release without
 * that line is never offered: nothing is downloaded that was not checked first (answer 7 of the user).
 */

/** What a published APK asks of the phone: its lowest Android (API level) and its processor families. */
data class ApkRequirements(
    val minSdk: Int,
    val abis: List<String>,
) {
    /** The line the CI writes in the note of the release (docs/specs/app-update.md § 3.8). */
    fun toNoteLine(): String = "<!-- toolmap: minSdk=$minSdk abis=${abis.joinToString(",")} -->"

    companion object {
        private val LINE = Regex("""<!--\s*toolmap:\s*minSdk=(\d{1,3})\s+abis=([a-z0-9_,-]+)\s*-->""")

        /** The requirements written in a release [note]; `null` when the line is missing or malformed. */
        fun fromNote(note: String?): ApkRequirements? {
            val match = LINE.find(note ?: return null) ?: return null
            val minSdk = match.groupValues[1].toIntOrNull() ?: return null
            val abis = match.groupValues[2].split(',').filter { it in KNOWN_ABIS }.distinct()
            if (abis.isEmpty()) return null
            return ApkRequirements(minSdk, abis)
        }
    }
}

/** The processor families Android knows: the only ones a report or a note may name (§ 3.10). */
val KNOWN_ABIS = listOf("arm64-v8a", "armeabi-v7a", "armeabi", "x86_64", "x86", "riscv64")

/** Why a published version is not offered to this phone (§ 3.8, § 3.10). */
enum class UnfitCause {
    /** The version asks for a newer Android than the phone's. */
    ANDROID_TOO_OLD,

    /** The phone has none of the processor families of the version. */
    NO_MATCHING_ABI,

    /** The note of the release has no `toolmap:` line: nothing says the version goes (a publication fault). */
    NO_REQUIREMENTS,

    /** Android already refused this version on this phone (`update_incompatible`). */
    REFUSED_BEFORE,
}

/** A version above the installed one that is not offered, and why. */
data class UnfitVersion(
    val apk: PublishedApk,
    val cause: UnfitCause,
)

/** What a check gives: the version to offer, if any, and the highest newer version left out, if any. */
data class UpdateChoice(
    val offer: PublishedApk?,
    /** The highest version above both the installed one and [offer] that does not go on this phone. */
    val unfit: UnfitVersion?,
    /** Every newer version left out, highest first (for the reports and the event log). */
    val leftOut: List<UnfitVersion> = emptyList(),
)

/** The phone as the check sees it. */
data class PhoneSpec(
    val sdkInt: Int,
    val abis: List<String>,
)

object UpdateCheck {
    /**
     * The highest of [published] above [installed] that goes on [phone] and was not refused before ([refused], version
     * names); a version without requirements is never offered.
     */
    fun choose(
        installed: String,
        published: List<PublishedApk>,
        phone: PhoneSpec,
        refused: Set<String> = emptySet(),
    ): UpdateChoice {
        val own = AppVersion.parse(installed) ?: return UpdateChoice(null, null)
        val newer =
            published
                .filter { it.version > own && it.url.startsWith("https://") }
                .distinctBy { it.version }
                .sortedByDescending { it.version }
        val leftOut = mutableListOf<UnfitVersion>()
        var offer: PublishedApk? = null
        for (apk in newer) {
            val cause = causeOf(apk, phone, refused)
            if (cause == null) {
                offer = apk
                break
            }
            leftOut += UnfitVersion(apk, cause)
        }
        // What the user is told about: a version the phone cannot take, not a release with a malformed note.
        val shown =
            leftOut.firstOrNull {
                it.cause == UnfitCause.ANDROID_TOO_OLD ||
                    it.cause == UnfitCause.NO_MATCHING_ABI
            }
        return UpdateChoice(offer, shown, leftOut)
    }

    /** Why [apk] does not go on [phone]; `null` when it does. */
    fun causeOf(
        apk: PublishedApk,
        phone: PhoneSpec,
        refused: Set<String> = emptySet(),
    ): UnfitCause? {
        if (apk.version.toString() in refused) return UnfitCause.REFUSED_BEFORE
        val needs = apk.requirements ?: return UnfitCause.NO_REQUIREMENTS
        if (phone.sdkInt < needs.minSdk) return UnfitCause.ANDROID_TOO_OLD
        if (needs.abis.none { it in phone.abis }) return UnfitCause.NO_MATCHING_ABI
        return null
    }
}

/** Android versions in plain words, from their API level (§ 3.8): 27 → « 8.1 », 28 → « 9 ». */
object AndroidVersions {
    private val NAMES =
        mapOf(
            21 to "5",
            22 to "5.1",
            23 to "6",
            24 to "7",
            25 to "7.1",
            26 to "8",
            27 to "8.1",
            28 to "9",
            29 to "10",
            30 to "11",
            31 to "12",
            32 to "12L",
            33 to "13",
            34 to "14",
            35 to "15",
            36 to "16",
            37 to "17",
        )

    /** « 9 » for 28; an unknown level is said as itself, « API 40 ». */
    fun name(api: Int): String = NAMES[api] ?: "API $api"
}
