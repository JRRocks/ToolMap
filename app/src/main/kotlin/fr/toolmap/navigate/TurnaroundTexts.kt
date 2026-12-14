package fr.toolmap.navigate

import android.content.res.Resources
import fr.toolmap.R
import fr.toolmap.core.sortie.LimitFallback
import fr.toolmap.core.sortie.LimitSource
import fr.toolmap.core.sortie.ReturnLimitResult
import fr.toolmap.core.sortie.ReturnMode
import fr.toolmap.core.sortie.TurnaroundPhase
import fr.toolmap.core.sortie.TurnaroundResult
import fr.toolmap.core.sortie.TurnaroundState
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** The colour of the band, the start-sheet line and the alerts: grey, amber, red (choice 1 A). */
enum class TurnTone { CALM, SOON, NOW }

/**
 * The words of the turnaround time (docs/specs/sortie.md § 2.5): they follow the source of the limit (« dernier soleil
 * 16:06 », « coucher 16:48 »…), and the night stays said when an arrival passes it, whatever the source.
 */
class TurnaroundTexts(
    private val res: Resources,
    private val zone: ZoneId = ZoneId.systemDefault(),
) {
    fun time(ms: Long): String = HHMM.format(Instant.ofEpochMilli(ms).atZone(zone))

    /** « dernier soleil 16:06 », « coucher 16:48 », « nuit 17:22 », « limite 16:30 », « retour prévu 17:00 ». */
    fun limitShort(limit: ReturnLimitResult): String {
        val t = time(limit.time ?: return "")
        return when (limit.source) {
            LimitSource.LAST_SUN -> res.getString(R.string.turn_limit_last_sun, t)
            LimitSource.SUNSET -> res.getString(R.string.turn_limit_sunset, t)
            LimitSource.CIVIL_DUSK -> res.getString(R.string.turn_limit_dusk, t)
            LimitSource.CHOSEN -> res.getString(R.string.turn_limit_chosen, t)
            LimitSource.WATCHER -> res.getString(R.string.turn_limit_watcher, t)
        }
    }

    /** « après le dernier soleil (16:06) », or « de nuit (17:22) » when [arrivalMs] passes the night. */
    fun after(
        limit: ReturnLimitResult,
        arrivalMs: Long,
    ): String {
        val night = limit.night
        if (night != null && arrivalMs > night) return res.getString(R.string.turn_after_night, time(night))
        val t = time(limit.time ?: return "")
        return when (limit.source) {
            LimitSource.LAST_SUN -> res.getString(R.string.turn_after_last_sun, t)
            LimitSource.SUNSET -> res.getString(R.string.turn_after_sunset, t)
            LimitSource.CIVIL_DUSK -> res.getString(R.string.turn_after_night, t)
            LimitSource.CHOSEN -> res.getString(R.string.turn_after_chosen, t)
            LimitSource.WATCHER -> res.getString(R.string.turn_after_watcher, t)
        }
    }

    /**
     * A late arrival as it is written next to [after]: never at or before the time it is said to come after. The clock
     * drops the seconds, so an arrival a few seconds past 16:10 would read « vers 16:10, après 16:10 »: it reads 16:11.
     */
    fun lateTime(
        limit: ReturnLimitResult,
        arrivalMs: Long,
    ): String {
        val night = limit.night
        val ref = if (night != null && arrivalMs > night) night else limit.time ?: return time(arrivalMs)
        val refMinute = Math.floorDiv(ref, MINUTE_MS)
        val arrivalMinute = Math.floorDiv(arrivalMs, MINUTE_MS)
        // Only within the minute of the limit: an earlier arrival (before a margin's deadline) keeps its own time.
        return time(if (arrivalMs > ref && arrivalMinute == refMinute) (refMinute + 1) * MINUTE_MS else arrivalMs)
    }

    /** An arrival on the chart of the sheet: late ones as [lateTime], like the head of the sheet next to it. */
    fun chartTime(
        limit: ReturnLimitResult,
        arrivalMs: Long,
    ): String {
        val deadline = limit.deadline
        return if (deadline != null && arrivalMs > deadline) lateTime(limit, arrivalMs) else time(arrivalMs)
    }

    /** « pour rentrer au soleil », « pour rentrer avant le coucher du soleil »… */
    fun goal(limit: ReturnLimitResult): String =
        when (limit.source) {
            LimitSource.LAST_SUN -> res.getString(R.string.turn_goal_last_sun)
            LimitSource.SUNSET -> res.getString(R.string.turn_goal_sunset)
            LimitSource.CIVIL_DUSK -> res.getString(R.string.turn_goal_dusk)
            LimitSource.CHOSEN -> res.getString(R.string.turn_goal_chosen, time(limit.time ?: 0L))
            LimitSource.WATCHER -> res.getString(R.string.turn_goal_watcher)
        }

    /** The colour of [state] in the pill. */
    fun tone(state: TurnaroundState): TurnTone =
        when (state.phase) {
            TurnaroundPhase.LARGE -> TurnTone.CALM
            TurnaroundPhase.SOON -> TurnTone.SOON
            TurnaroundPhase.NOW, TurnaroundPhase.TOO_LATE -> TurnTone.NOW
            TurnaroundPhase.RETURNING -> if (late(state)) TurnTone.SOON else TurnTone.CALM
        }

    private fun late(state: TurnaroundState): Boolean {
        val deadline = state.limit.deadline ?: return false
        return state.homeIfNow > deadline
    }

    /** The band at the bottom of the guidance pill (images 3, 5a and 6), the start named by a near waypoint (question 18). */
    fun band(state: TurnaroundState): String = named(bandText(state), state.startName)

    /** The line of the start sheet, the start named as in [band]. */
    fun sheetLine(state: TurnaroundState): Pair<TurnTone, String> =
        sheetText(state).let { (tone, line) -> tone to named(line, state.startName) }

    /**
     * « au départ » becomes « à « Parking des Granges » » (and « du départ », « de « … » ») when the start has a name: the user's nearest waypoint within
     * 200 m (user's answer of 2026-12-14 to question 18); unchanged otherwise.
     */
    fun named(
        text: String,
        startName: String?,
    ): String {
        if (startName.isNullOrBlank()) return text
        return text
            .replace(res.getString(R.string.turn_at_start_cap), res.getString(R.string.turn_at_named_cap, startName))
            .replace(res.getString(R.string.turn_at_start), res.getString(R.string.turn_at_named, startName))
            .replace(res.getString(R.string.turn_of_start), res.getString(R.string.turn_of_named, startName))
    }

    private fun bandText(state: TurnaroundState): String {
        val limit = state.limit
        val short = limitShort(limit)
        val r = state.result
        if (state.silenced && state.phase == TurnaroundPhase.NOW) {
            val via = r.viaTarget() ?: return res.getString(R.string.turn_band_now, short)
            return viaTarget(limit, via)
        }
        return when (state.phase) {
            TurnaroundPhase.NOW -> {
                res.getString(R.string.turn_band_now, short)
            }

            TurnaroundPhase.RETURNING -> {
                arrivalLine(limit, state.homeIfNow, late(state))
            }

            else -> {
                when (r) {
                    is TurnaroundResult.TurnBefore -> {
                        res.getString(R.string.turn_band_turn_by, time(r.turnBy), short)
                    }

                    is TurnaroundResult.ReachTarget -> {
                        res.getString(R.string.turn_band_leave_by, time(r.leaveBy), short)
                    }

                    is TurnaroundResult.TooLate -> {
                        res.getString(
                            R.string.turn_band_home_late,
                            lateTime(limit, r.homeIfNow),
                            after(limit, r.homeIfNow),
                        )
                    }

                    is TurnaroundResult.Arrival -> {
                        if (r.late) {
                            res.getString(
                                R.string.turn_band_arrival_late,
                                lateTime(limit, r.arrival),
                                after(limit, r.arrival),
                            )
                        } else {
                            res.getString(R.string.turn_band_arrival, time(r.arrival), short)
                        }
                    }
                }
            }
        }
    }

    private fun arrivalLine(
        limit: ReturnLimitResult,
        home: Long,
        late: Boolean,
    ): String =
        if (late) {
            res.getString(R.string.turn_band_home_late, lateTime(limit, home), after(limit, home))
        } else {
            res.getString(R.string.turn_band_home_ok, time(home), limitShort(limit))
        }

    private fun viaTarget(
        limit: ReturnLimitResult,
        home: Long,
    ): String {
        val deadline = limit.deadline
        return if (deadline != null && home > deadline) {
            res.getString(R.string.turn_band_via_target, lateTime(limit, home), after(limit, home))
        } else {
            res.getString(R.string.turn_band_via_target_ok, time(home), limitShort(limit))
        }
    }

    /**
     * The line of the start sheet (image 1c): grey when the outing ends before the limit, amber when it ends after,
     * with the turnaround time; without elevations around the start, the note of the sunset follows (§ 2.3).
     */
    private fun sheetText(state: TurnaroundState): Pair<TurnTone, String> {
        val limit = state.limit
        val r = state.result
        val (tone, line) =
            if (state.mode == ReturnMode.ONE_WAY) {
                val arrival = (r as? TurnaroundResult.Arrival)?.arrival ?: r.targetArrival
                val late = (r as? TurnaroundResult.Arrival)?.late == true
                if (late) {
                    TurnTone.SOON to
                        res.getString(R.string.turn_sheet_one_way_late, lateTime(limit, arrival), after(limit, arrival))
                } else {
                    TurnTone.CALM to res.getString(R.string.turn_sheet_one_way_ok, time(arrival), limitShort(limit))
                }
            } else {
                val home = r.viaTarget() ?: state.homeIfNow
                when (r) {
                    is TurnaroundResult.TurnBefore -> {
                        TurnTone.SOON to
                            res.getString(
                                R.string.turn_sheet_round_late,
                                lateTime(limit, home),
                                after(limit, home),
                                time(r.turnBy),
                                goal(limit),
                            )
                    }

                    is TurnaroundResult.TooLate -> {
                        TurnTone.NOW to
                            res.getString(
                                R.string.turn_band_home_late,
                                lateTime(limit, r.homeIfNow),
                                after(limit, r.homeIfNow),
                            )
                    }

                    else -> {
                        TurnTone.CALM to res.getString(R.string.turn_sheet_round_ok, time(home), limitShort(limit))
                    }
                }
            }
        return tone to listOfNotNull(line, noReliefNote(limit)).joinToString(" ")
    }

    /** « Il est 13:00 : faites demi-tour » and « En revenant maintenant, au départ vers 16:05. » (image 6). */
    fun nowBanner(
        state: TurnaroundState,
        nowMs: Long,
    ): Pair<String, String> =
        res.getString(R.string.turn_now_title, time(nowMs)) to
            named(res.getString(R.string.turn_now_body, time(state.homeIfNow)), state.startName)

    /** A notification: its title and its text (§ 2.5, image 5b); `null` for a state that is not notified. */
    fun notification(
        state: TurnaroundState,
        phase: TurnaroundPhase,
        nowMs: Long,
    ): Pair<String, String>? = notificationText(state, phase, nowMs)?.let { (t, b) -> t to named(b, state.startName) }

    private fun notificationText(
        state: TurnaroundState,
        phase: TurnaroundPhase,
        nowMs: Long,
    ): Pair<String, String>? {
        val r = state.result
        return when (phase) {
            TurnaroundPhase.SOON -> {
                val h = turnTime(r) ?: return null
                val via = r.viaTarget()
                val parts =
                    listOfNotNull(
                        reason(state.limit),
                        via?.let { res.getString(R.string.turn_reason_via_target, time(r.targetArrival), time(it)) },
                    )
                res.getString(R.string.turn_notify_soon_title, time(h)) to parts.joinToString(" ")
            }

            TurnaroundPhase.NOW -> {
                nowBanner(state, nowMs)
            }

            TurnaroundPhase.TOO_LATE -> {
                res.getString(R.string.turn_too_late_title) to
                    res.getString(
                        R.string.turn_too_late_body,
                        lateTime(state.limit, state.homeIfNow),
                        after(state.limit, state.homeIfNow),
                    )
            }

            else -> {
                null
            }
        }
    }

    /** « Pour rentrer au départ au soleil (jusqu'à 16:06). », and the like for the other sources. */
    fun reason(limit: ReturnLimitResult): String {
        val t = time(limit.time ?: return "")
        return when (limit.source) {
            LimitSource.LAST_SUN -> res.getString(R.string.turn_reason_last_sun, t)
            LimitSource.SUNSET -> res.getString(R.string.turn_reason_sunset, t)
            LimitSource.CIVIL_DUSK -> res.getString(R.string.turn_reason_dusk, t)
            LimitSource.CHOSEN -> res.getString(R.string.turn_reason_chosen, t)
            LimitSource.WATCHER -> res.getString(R.string.turn_reason_watcher, t)
        }
    }

    /** « Vers Pointe de la Combe · 3,06 km · arrivée 14:12 · demi-tour 13:00 », with the screen off. */
    fun background(
        line: String,
        state: TurnaroundState?,
    ): String {
        val h = state?.let { turnTime(it.result) } ?: return line
        return res.getString(R.string.turn_background, line, time(h))
    }

    /** H: the turnaround time, or the time to leave the objective; `null` when there is none to say. */
    fun turnTime(r: TurnaroundResult): Long? =
        when (r) {
            is TurnaroundResult.TurnBefore -> r.turnBy
            is TurnaroundResult.ReachTarget -> r.leaveBy
            else -> null
        }

    /** The head of the sheet (image 7): « Demi-tour avant 13:00 pour rentrer au départ au soleil (jusqu'à 16:06), … ». */
    fun header(state: TurnaroundState): String = named(headerText(state), state.startName)

    private fun headerText(state: TurnaroundState): String {
        // On the way back, what the band of « Retour au départ » says: the objective is behind.
        if (state.phase == TurnaroundPhase.RETURNING) return bandText(state)
        val r = state.result
        val goal = reason(state.limit).trimEnd('.').replaceFirstChar { it.lowercase() }
        return when (r) {
            is TurnaroundResult.TurnBefore -> {
                res.getString(R.string.turn_sheet_header_turn, time(r.turnBy), goal)
            }

            is TurnaroundResult.ReachTarget -> {
                res.getString(R.string.turn_sheet_header_leave, time(r.leaveBy), goal)
            }

            is TurnaroundResult.TooLate -> {
                res.getString(
                    R.string.turn_too_late_body,
                    lateTime(state.limit, r.homeIfNow),
                    after(state.limit, r.homeIfNow),
                )
            }

            is TurnaroundResult.Arrival -> {
                band(state.copy(phase = TurnaroundPhase.LARGE, silenced = false))
            }
        }
    }

    /** « Rentrer avant » in the sheet: the source with its time, or why it fell back (§ 2.3). */
    fun limitRow(limit: ReturnLimitResult): String {
        val t = limit.time?.let(::time)
        return when (limit.fallback) {
            LimitFallback.NO_RELIEF -> {
                res.getString(R.string.turn_limit_row_unknown)
            }

            LimitFallback.NO_SUN_TODAY -> {
                res.getString(R.string.turn_limit_row_no_sun, t.orEmpty())
            }

            LimitFallback.SUN_ALREADY_GONE -> {
                res.getString(R.string.turn_limit_row_gone, time(limit.sunGoneAt ?: 0L), t.orEmpty())
            }

            LimitFallback.POLAR_DAY -> {
                res.getString(R.string.turn_limit_row_polar_day)
            }

            LimitFallback.POLAR_NIGHT -> {
                res.getString(R.string.turn_limit_row_polar_night)
            }

            else -> {
                when (limit.source) {
                    LimitSource.LAST_SUN -> {
                        res.getString(R.string.turn_limit_row_last_sun, t.orEmpty())
                    }

                    LimitSource.SUNSET -> {
                        res.getString(R.string.turn_limit_row_sunset, t.orEmpty())
                    }

                    LimitSource.CIVIL_DUSK -> {
                        res.getString(R.string.turn_limit_row_dusk, t.orEmpty())
                    }

                    LimitSource.CHOSEN, LimitSource.WATCHER -> {
                        res.getString(
                            R.string.turn_limit_row_chosen,
                            t.orEmpty(),
                        )
                    }
                }
            }
        }
    }

    /** The amber note under the choices when the elevations around the start are missing (image 7b). */
    fun noReliefNote(
        limit: ReturnLimitResult,
        startName: String? = null,
    ): String? =
        if (limit.fallback == LimitFallback.NO_RELIEF && limit.time != null) {
            named(res.getString(R.string.turn_no_relief_note, time(limit.time ?: 0L)), startName)
        } else {
            null
        }

    private fun TurnaroundResult.viaTarget(): Long? =
        when (this) {
            is TurnaroundResult.TurnBefore -> homeViaTarget
            is TurnaroundResult.ReachTarget -> homeViaTarget
            is TurnaroundResult.TooLate -> homeViaTarget
            is TurnaroundResult.Arrival -> null
        }

    private companion object {
        const val MINUTE_MS = 60_000L
        val HHMM: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    }
}
