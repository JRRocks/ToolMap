#!/usr/bin/env bash
# Remakes the images of docs/previews/p41-sortie/img/ (session p41-sortie): the maps of the scenes, the renders of the
# real code (OutingSceneRenderTest, Robolectric, 411 x 914 dp like the phone of the emulator check), then the
# assembly of the proposals into them.
#
#   bash tools/sortie/rendus.sh [folder]        (folder of the work files; default: a new temporary folder)
#
# Needs python3 with Pillow, node with Playwright (for the maps) and the Android SDK. In a cloud session where
# Robolectric cannot download its Android jar, give a Gradle init script that sets robolectric.offline:
#   RENDUS_INIT=/path/to/robolectric-offline.init.gradle bash tools/sortie/rendus.sh
set -euo pipefail

root=$(cd "$(dirname "$0")/../.." && pwd)
work=${1:-$(mktemp -d)}
mkdir -p "$work"
cd "$root"

python3 -I tools/sortie/scenes.py "$work"
node tools/sortie/rasterise.cjs "$work"

init=()
if [ -n "${RENDUS_INIT:-}" ]; then init=(--init-script "$RENDUS_INIT"); fi
./gradlew :app:testDebugUnitTest --tests '*OutingSceneRenderTest*' -Ptoolmap.renders="$work" "${init[@]}"

python3 -I tools/sortie/assemble.py "$work/r" docs/previews/p41-sortie/img
echo "Images: docs/previews/p41-sortie/img ($(ls docs/previews/p41-sortie/img | wc -l) fichiers) ; rendus bruts : $work/r"
