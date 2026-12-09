"""Puts the renders of images 26 to 31 (questions 10 and 11, « Enregistrer une zone ») into a scratch copy of the
branch of the session « sortie », whose render test draws the real panel over its made-up map (images 07c to 07e).

    git worktree add --detach <copy> d3ae078        (branch claude/gifted-bell-dgm6e5)
    python3 -I tools/relief/zone/apply.py <copy>

Then, in the copy, the maps of its scenes and the renders (tools/relief/README.md). Three changes, never pushed:
  1. the tag of a mark may say something else than « NOUVEAU », and stand beside its outline (OutingParts.kt);
  2. variant 10 b: the label of an elevation row may take two lines (SaveAreaPanel.kt, `maxLines`);
  3. the tests of panel_renders.kt, put before `zone(` in OutingSceneRenderTest.kt, with their imports.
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
             "    val beside: Boolean = false,\n)")
    sub_once(parts, "drawMark(mark, origin, measurer.measure(\"NOUVEAU\", style))",
             "drawMark(mark, origin, measurer.measure(mark.text, style))")
    sub_once(parts, """        val x = min(r.right - w - 12.dp.toPx(), size.width - w - 1.dp.toPx())
        val y = max(r.top - h / 2, 1.dp.toPx())""", """        val x = if (mark.beside) r.right + 6.dp.toPx() else min(r.right - w - 12.dp.toPx(), size.width - w - 1.dp.toPx())
        val y = if (mark.beside) r.center.y - h / 2 else max(r.top - h / 2, 1.dp.toPx())""")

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
    ]
    first = text.index("\nimport ")
    added = "".join("\n" + line for line in imports if line + "\n" not in text)
    with io.open(test, "w", encoding="utf-8") as f:
        f.write(text[:first] + added + text[first:])
    print("renders of questions 10 and 11 put into", copy)


if __name__ == "__main__":
    main(sys.argv[1])
