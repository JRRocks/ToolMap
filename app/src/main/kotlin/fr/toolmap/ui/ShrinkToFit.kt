package fr.toolmap.ui

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import kotlin.math.floor
import kotlin.math.max

/**
 * The size of a text of one line that gets smaller just enough to hold whole (the numbers of « Traces et waypoints »,
 * question 8 of the test version, answer B; the titles of the bands that reduce, question 15, answer a): [largest],
 * the size of its style, when it holds, else the largest of the sizes one [step] apart below it that holds, down to
 * [smallest], with « … » below. Like [TextAutoSize.StepBased], but the steps are counted down from the size chosen in
 * Android, in sp: those of Compose are counted up from the smallest size, in pixels, and with the larger text sizes of
 * Android 14, scaled less than in proportion, a title that held stopped a little short of its size (« Mesure » at
 * × 1,3: 146,5 px wide for 148,5 px).
 */
internal data class ShrinkToFit(
    private val smallest: TextUnit,
    private val largest: TextUnit,
    private val step: TextUnit,
) : TextAutoSize {
    init {
        require(smallest.isSp && largest.isSp && step.isSp && step.value > 0f) { "sizes in sp, a step above 0" }
    }

    override fun TextAutoSizeLayoutScope.getFontSize(
        constraints: Constraints,
        text: AnnotatedString,
    ): TextUnit {
        fun size(down: Int): TextUnit = (largest.value - down * step.value).sp

        fun holds(down: Int): Boolean = !performLayout(constraints, text, size(down)).overflows()

        if (holds(0)) return largest
        // The fewest steps down at which the text holds: it does not above `low`; it does at `high`, or `high` is the
        // smallest size.
        var low = 1
        var high = max(0, floor((largest.value - smallest.value) / step.value).toInt())
        while (low < high) {
            val middle = (low + high) / 2
            if (holds(middle)) high = middle else low = middle + 1
        }
        return size(high)
    }
}

/** Whether the text does not hold whole, read as [TextAutoSize.StepBased] reads it. */
private fun TextLayoutResult.overflows(): Boolean =
    when (layoutInput.overflow) {
        TextOverflow.Ellipsis -> lineCount > 0 && isLineEllipsized(lineCount - 1)
        else -> didOverflowWidth || didOverflowHeight
    }
