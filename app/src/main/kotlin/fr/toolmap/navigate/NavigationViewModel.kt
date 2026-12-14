package fr.toolmap.navigate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.toolmap.alert.AlertController
import fr.toolmap.core.geo.Guidance
import fr.toolmap.core.geo.NavTarget
import fr.toolmap.core.record.Fix
import fr.toolmap.core.sortie.TurnaroundState
import fr.toolmap.data.settings.SettingsStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * The place the user is walking to, and how to get there: the screen's side of [GoToController], which keeps the
 * navigation for the whole process (P30.3), with the screen off too.
 */
@HiltViewModel
class NavigationViewModel
    @Inject
    constructor(
        private val goTo: GoToController,
        private val turnaround: TurnaroundController,
        private val alerts: AlertController,
        private val settings: SettingsStore,
    ) : ViewModel() {
        /** « Détails » of a notification asked for the sheet of the turnaround time. */
        val turnSheetRequested: StateFlow<Boolean> = turnaround.sheetRequested

        fun turnSheetShown() = turnaround.sheetShown()

        /** A choice of the sheet « Heure de demi-tour », kept for the next outings. */
        fun setTurnChoices(c: TurnChoices) =
            settings.update {
                it.copy(
                    alerts =
                        it.alerts.copy(
                            turnaroundLimit = c.source,
                            turnaroundChosenMinute = c.chosenMinute,
                            turnaroundMarginMinutes = c.marginMinutes,
                            turnaroundOneWay = c.oneWay,
                        ),
                )
            }

        /** « Heure de demi-tour » during the walk (P41.6.6); `null` while it is off. */
        val turn: StateFlow<TurnaroundUi?> = turnaround.ui

        /** The line of the start sheet (image 1c); `null` while the alert is off. */
        val turnPreview: StateFlow<TurnaroundState?> = turnaround.preview

        /** The arrival of « Retour au départ » when « Heure de demi-tour » is on (P41.7, image 14). */
        val returnTurn: StateFlow<TurnaroundUi?> = turnaround.returnUi

        /** « Continuer » of the banner « Il est 13:00 : faites demi-tour ». */
        fun continueOuting() = turnaround.silence()

        /**
         * « Revenir par le même chemin » of the banner: « Aller vers » stops and the track being recorded is followed
         * back to its start (P41.7).
         */
        fun returnSameWay(trackId: Long) {
            goTo.stop()
            alerts.followBack(trackId)
        }

        /** The whole state of « Aller vers un point »: the way, what remains of it, the start sheet. */
        val ui: StateFlow<GoToUi> = goTo.ui

        val target: StateFlow<NavTarget?> = derived { it.target }

        /** The position while a target is set; `null` without one (the map's own position is then the one to use). */
        val position: StateFlow<Fix?> = derived { it.livePosition }

        /** The straight line to the target; `null` without a target or before the first position. */
        val guidance: StateFlow<Guidance?> = derived { it.guidance }

        /** The GPS could not be started: the target is shown but the distance cannot be computed. */
        val gpsFailed: StateFlow<Boolean> = derived { it.gpsFailed }

        /** « Aller vers » straight away, with the choices of the settings. */
        fun setTarget(target: NavTarget) = goTo.start(target)

        /** « Aller vers ce point » of a waypoint: the start sheet first (variant C). */
        fun askTarget(target: NavTarget) = goTo.preview(target)

        fun choose(
            routed: Boolean,
            profile: String,
            intervalMinutes: Int,
        ) = goTo.choose(routed, profile, intervalMinutes)

        /** « Partir » of the start sheet. */
        fun go() = goTo.go()

        /** The start sheet closed without « Partir ». */
        fun cancelStart() = goTo.cancelPreview()

        fun clearTarget() = goTo.stop()

        private fun <T> derived(pick: (GoToUi) -> T): StateFlow<T> =
            goTo.ui.map(pick).stateIn(viewModelScope, SharingStarted.Eagerly, pick(goTo.ui.value))
    }
