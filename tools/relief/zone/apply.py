"""Puts the renders of images 26 to 32 (questions 10 and 11, « Enregistrer une zone ») into a scratch copy of the
branch of the session « sortie », whose render test draws the real panel over its made-up map (images 07c to 07e).

    git worktree add --detach <copy> d3ae078        (branch claude/gifted-bell-dgm6e5)
    python3 -I tools/relief/zone/apply.py <copy>

Then, in the copy, the maps of its scenes and the renders (tools/relief/README.md). Four changes, never pushed:
  1. the tag of a mark may say something else than « NOUVEAU », and stand beside its outline or above its right end;
     the outline of words in a line of small text is 1.5 dp thick instead of 2, to stay 2 dp clear of the line above
     (OutingParts.kt);
  2. variant 10 b: the label of an elevation row may take two lines (SaveAreaPanel.kt, `maxLines`);
  3. answer 11 a when the summary of « Cartes » does not hold in two lines (image 32): the names of the maps are cut
     first, « 4 sur 4 » and the mention stay whole (SaveAreaPanel.kt, `P41SummaryText`, only when a test asks for it);
     the app today cuts the end of the summary (`maxLines = 2`, `TextOverflow.Ellipsis`), the mention with it;
  4. the tests of panel_renders.kt, put before `zone(` in OutingSceneRenderTest.kt, with their imports.
"""

SUMMARY_TODAY = """            Text(
                listOfNotNull(
                    checked.joinToString(", ") { it.source.name }.ifEmpty { null },
                    pluralStringResource(R.plurals.sa_maps_count, maps.size, checked.size, maps.size),
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
"""

SUMMARY_CUT = """
/** p41-relief, image 32 (a render, never pushed): the summary of « Cartes » cuts the names of the maps first. */
internal object P41Summary {
    var keepTail = false
}

/** [names] cut with « … » until « [names] · [tail] » holds in two lines: « 4 sur 4 » and the mention stay whole. */
@Composable
private fun P41SummaryText(
    names: String,
    tail: String,
) {
    val style = LocalTextStyle.current.merge(MaterialTheme.typography.bodySmall)
    val measurer = rememberTextMeasurer()
    BoxWithConstraints {
        val width = constraints.maxWidth
        val text =
            remember(names, tail, width, style) {
                fun fits(s: String) =
                    !measurer
                        .measure(s, style, maxLines = 2, constraints = Constraints(maxWidth = width))
                        .hasVisualOverflow

                fun cut(keep: Int) = names.take(keep).trimEnd(' ', ',') + "… · " + tail
                val whole = if (names.isEmpty()) tail else "$names · $tail"
                if (names.isEmpty() || fits(whole)) {
                    whole
                } else {
                    var keep = 0
                    var high = names.length
                    while (keep < high) {
                        val mid = (keep + high + 1) / 2
                        if (fits(cut(mid))) keep = mid else high = mid - 1
                    }
                    cut(keep)
                }
            }
        Text(
            text,
            style = style,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
"""

import io
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))


def sub_once(path, old, new):
    with io.open(path, encoding="utf-8") as f:
        text = f.read()
    assert text.count(old) == 1, (path, old[:60], text.count(old))
    with io.open(path, "w", encoding="utf-8") as f:
        f.write(text.replace(old, new))


def main(copy):
    parts = os.path.join(copy, "app/src/test/kotlin/fr/toolmap/outing/OutingParts.kt")
    sub_once(parts, "    val tag: Boolean,\n    val corner: Float,\n)",
             "    val tag: Boolean,\n    val corner: Float,\n    val text: String = \"NOUVEAU\",\n"
             "    val beside: Boolean = false,\n    val above: Boolean = false,\n    val thin: Boolean = false,\n)")
    sub_once(parts, "    val stroke = 2.dp.toPx()\n    val box = mark.bounds",
             "    val stroke = (if (mark.thin) 1.5.dp else 2.dp).toPx()\n    val box = mark.bounds")
    sub_once(parts, "drawMark(mark, origin, measurer.measure(\"NOUVEAU\", style))",
             "drawMark(mark, origin, measurer.measure(mark.text, style))")
    sub_once(parts, """        val x = min(r.right - w - 12.dp.toPx(), size.width - w - 1.dp.toPx())
        val y = max(r.top - h / 2, 1.dp.toPx())""", """        val x = if (mark.beside) r.right + 6.dp.toPx() else min(r.right - w - 12.dp.toPx(), size.width - w - 1.dp.toPx())
        val y = if (mark.beside) r.center.y - h / 2 else if (mark.above) r.top - h else max(r.top - h / 2, 1.dp.toPx())""")

    panel = os.path.join(copy, "app/src/main/kotlin/fr/toolmap/maps/SaveAreaPanel.kt")
    sub_once(panel, """                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            // In words, 12 sp""", """                style = MaterialTheme.typography.bodyLarge,
                maxLines = if (row.isElevation) 2 else 1,
                overflow = TextOverflow.Ellipsis,
            )
            // In words, 12 sp""")

    today = SUMMARY_TODAY
    sub_once(panel, today + "        }\n", """            if (P41Summary.keepTail) {
                P41SummaryText(
                    checked.joinToString(", ") { it.source.name },
                    pluralStringResource(R.plurals.sa_maps_count, maps.size, checked.size, maps.size),
                )
            } else {
""" + today + """            }
        }
""")
    with io.open(panel, encoding="utf-8") as f:
        text = f.read()
    for line in [
        "import androidx.compose.foundation.layout.BoxWithConstraints",
        "import androidx.compose.material3.LocalTextStyle",
        "import androidx.compose.ui.text.rememberTextMeasurer",
        "import androidx.compose.ui.unit.Constraints",
    ]:
        if line + "\n" not in text:
            first = text.index("\nimport ")
            text = text[:first] + "\n" + line + text[first:]
    with io.open(panel, "w", encoding="utf-8") as f:
        f.write(text + SUMMARY_CUT)

    test = os.path.join(copy, "app/src/test/kotlin/fr/toolmap/outing/OutingSceneRenderTest.kt")
    with io.open(os.path.join(HERE, "panel_renders.kt"), encoding="utf-8") as f:
        code = f.read()
    sub_once(test, "    private fun zone(\n        name: String,\n", code + "\n    private fun zone(\n        name: String,\n")
    with io.open(test, encoding="utf-8") as f:
        text = f.read()
    imports = [
        "import android.content.res.Resources",
        "import fr.toolmap.R",
        "import androidx.compose.ui.text.TextLayoutResult",
        "import androidx.compose.ui.semantics.SemanticsActions",
        "import androidx.compose.ui.semantics.getOrNull",
        "import fr.toolmap.core.tiles.TileId",
        "import fr.toolmap.download.formatBytes",
        "import fr.toolmap.maps.P41Summary",
    ]
    first = text.index("\nimport ")
    added = "".join("\n" + line for line in imports if line + "\n" not in text)
    with io.open(test, "w", encoding="utf-8") as f:
        f.write(text[:first] + added + text[first:])
    print("renders of questions 10 and 11 put into", copy)


if __name__ == "__main__":
    main(sys.argv[1])
