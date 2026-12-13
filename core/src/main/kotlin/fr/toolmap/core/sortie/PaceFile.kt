package fr.toolmap.core.sortie

import fr.toolmap.core.problem.catchExpected
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** One learned pace as `files/pace.json` keeps it. */
@Serializable
data class StoredPace(
    val flat: Double,
    val up: Double,
    val down: Double,
    val pauses: Double,
    val tracks: Int,
    val flatLearned: Boolean,
    val upLearned: Boolean,
    val downLearned: Boolean,
) {
    fun learned(): LearnedPace = LearnedPace(Pace(flat, up, down, pauses), tracks, flatLearned, upLearned, downLearned)

    companion object {
        fun of(p: LearnedPace) =
            StoredPace(
                flat = p.pace.flatMetersPerHour,
                up = p.pace.upMetersPerHour,
                down = p.pace.downMetersPerHour,
                pauses = p.pace.pauseRatio,
                tracks = p.trackCount,
                flatLearned = p.flatLearned,
                upLearned = p.upLearned,
                downLearned = p.downLearned,
            )
    }
}

/**
 * A track offered to the learning, with what tells that it changed (its end and its number of points): the pace is
 * learned again when the offered tracks change.
 */
@Serializable
data class UsedTrack(
    val id: Long,
    val end: Long,
    val points: Int,
)

/**
 * `files/pace.json` (docs/specs/sortie.md § 2.2): the learned pace of each [PaceGroup], the tracks it came from,
 * and the activity chosen when ToolMap recorded a track (the activity only names the track otherwise).
 */
@Serializable
data class PaceFile(
    val version: Int = VERSION,
    val learned: Map<PaceGroup, StoredPace> = emptyMap(),
    val used: Map<PaceGroup, List<UsedTrack>> = emptyMap(),
    /** Track id → group, written when a recording starts with an activity that learns its pace. */
    val recorded: Map<Long, PaceGroup> = emptyMap(),
    /** Track ids recorded with an activity that keeps the DIN rule (cycling, driving…): never learned from. */
    val other: Set<Long> = emptySet(),
) {
    fun learned(group: PaceGroup?): LearnedPace = group?.let { learned[it]?.learned() } ?: LearnedPace.DIN

    companion object {
        const val VERSION = 1
        private val json =
            Json {
                ignoreUnknownKeys = true
                encodeDefaults = false
                allowStructuredMapKeys = true
            }

        fun encode(file: PaceFile): String = json.encodeToString(serializer(), file)

        /** `null` for a damaged file: the DIN rule then, and the debugger is told (`Problems.expected`). */
        fun decodeOrNull(text: String): PaceFile? =
            catchExpected("sortie.pace.decode", SerializationException::class, IllegalArgumentException::class) {
                json.decodeFromString(serializer(), text)
            }.getOrNull()
    }
}
