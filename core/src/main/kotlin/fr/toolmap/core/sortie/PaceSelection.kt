package fr.toolmap.core.sortie

/** What the list of tracks says of one track, enough to choose the ones to learn from. */
data class PaceCandidate(
    val id: Long,
    val startMillis: Long?,
    val endMillis: Long?,
    val distanceMeters: Double,
    val pointCount: Int,
)

/**
 * Chooses the tracks [PaceLearner] reads, per [PaceGroup] (ADR-194). A track recorded by ToolMap with an activity
 * belongs to that activity's group; one recorded with an activity that keeps the DIN rule never counts. Any other
 * track with timed points (imported, or recorded before the activity was kept) counts for walking when its average
 * speed, pauses included, is a walker's.
 */
object PaceSelection {
    /** 7 km/h: faster on average, pauses included, is not a walk. */
    const val WALK_MAX_AVERAGE_MPS = 7000.0 / 3600.0

    /** More tracks than the learner keeps, since some fall under its 30 minutes of walking. */
    const val CANDIDATES_PER_GROUP = 2 * PaceLearner.MAX_TRACKS

    fun candidates(
        tracks: List<PaceCandidate>,
        file: PaceFile,
        nowMillis: Long,
    ): Map<PaceGroup, List<UsedTrack>> =
        tracks
            .asSequence()
            .filter { it.startMillis != null && it.endMillis != null && it.endMillis > it.startMillis }
            .filter { nowMillis - it.endMillis!! <= PaceLearner.MAX_AGE_MILLIS }
            .mapNotNull { t -> groupOf(t, file)?.let { it to t } }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, list) ->
                list
                    .sortedByDescending { it.endMillis }
                    .take(CANDIDATES_PER_GROUP)
                    .map { UsedTrack(it.id, it.endMillis!!, it.pointCount) }
            }

    private fun groupOf(
        t: PaceCandidate,
        file: PaceFile,
    ): PaceGroup? {
        file.recorded[t.id]?.let { return it }
        if (t.id in file.other) return null
        val seconds = (t.endMillis!! - t.startMillis!!) / 1000.0
        return if (t.distanceMeters / seconds <= WALK_MAX_AVERAGE_MPS) PaceGroup.HIKE else null
    }
}
