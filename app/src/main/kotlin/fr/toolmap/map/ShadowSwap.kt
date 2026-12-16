package fr.toolmap.map

/**
 * Which shadow of « Soleil et vue » the map draws (essai 19 of 2026-12-16): a new time of the sun keeps the shadow drawn
 * until the new one is ready, never an empty map between the two. The new tiles load in a second layer, drawn faintly
 * (MapLibre loads no tile for a layer of opacity 0), and take the place of the old ones once the map is idle, every tile
 * loaded. While they load, a newer time only replaces the wanted one: during the playback, a slow phone skips steps
 * rather than show none of them, and no more than two shadows are asked at once.
 *
 * Pure bookkeeping: [ReliefLayers] applies the [Step]s to the style.
 */
class ShadowSwap {
    /** A layer of the shadow: [slot] 0 or 1 names its source and layer, [template] the address of its tiles. */
    data class Slot(
        val slot: Int,
        val template: String,
    )

    sealed interface Step {
        /** Adds [layer]: [faint] while its tiles load under the shadow drawn, else at once. */
        data class Add(
            val layer: Slot,
            val faint: Boolean,
        ) : Step

        /** Draws [layer] fully: its tiles are loaded. */
        data class Reveal(
            val layer: Slot,
        ) : Step

        data class Remove(
            val layer: Slot,
        ) : Step
    }

    var shown: Slot? = null
        private set
    var loading: Slot? = null
        private set
    private var wanted: String? = null

    /** The style was made anew: no layer of the shadow left in it. */
    fun reset() {
        shown = null
        loading = null
        wanted = null
    }

    /** The map should show the shadow of [template], none when `null`. */
    fun want(template: String?): List<Step> {
        wanted = template
        val steps = ArrayList<Step>()
        if (template == null) {
            loading?.let { steps += Step.Remove(it) }
            shown?.let { steps += Step.Remove(it) }
            loading = null
            shown = null
            return steps
        }
        val drawn = shown
        when {
            // Nothing to keep on the map: at once.
            drawn == null -> {
                loading?.let { steps += Step.Remove(it) }
                loading = null
                val slot = Slot(0, template)
                shown = slot
                steps += Step.Add(slot, faint = false)
            }

            // Back to the shadow drawn (a slider moved and brought back): the one loading is no longer wanted.
            drawn.template == template -> {
                loading?.let { steps += Step.Remove(it) }
                loading = null
            }

            // Still loading: the wanted one follows once it is drawn (idle).
            loading != null -> {}

            else -> {
                steps += startLoading(drawn, template)
            }
        }
        return steps
    }

    /** The map is idle, every tile loaded: the layer loading takes the place of the one drawn. */
    fun idle(): List<Step> {
        val ready = loading ?: return emptyList()
        val steps = ArrayList<Step>()
        steps += Step.Reveal(ready)
        shown?.let { steps += Step.Remove(it) }
        shown = ready
        loading = null
        val next = wanted
        if (next != null && next != ready.template) steps += startLoading(ready, next)
        return steps
    }

    private fun startLoading(
        drawn: Slot,
        template: String,
    ): Step {
        val slot = Slot(1 - drawn.slot, template)
        loading = slot
        return Step.Add(slot, faint = true)
    }
}
