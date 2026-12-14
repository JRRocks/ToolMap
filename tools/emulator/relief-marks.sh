#!/usr/bin/env bash
# The marks of « Soleil et vue » on the map (P41.4.5, P41.5.3; essai of 2026-12-13: no pin, no circle, no A or B on
# the emulator). Asks the running app (`dumpsys activity`, only adb and the system may) to open the tool at the Tour
# and go through its tabs; prints, for each tab, the layers of the style and how many marks MapLibre has drawn
# (ReliefMarksCheck, tag ToolMapRelief), with a capture of each tab. A measure, not a check: it never fails the job.
# With `-gpu swiftshader_indirect` (the CI) MapLibre draws no symbol (icons, text, dashes): placed is not seen, and the
# captures show none; what is seen is checked with `-gpu host`.
# An APK without the testing tools (a release) does not answer and is skipped.
#
#   bash tools/emulator/relief-marks.sh [output folder]
set -uo pipefail

out="${1:-emulator-check}"
pkg="fr.toolmap"
mkdir -p "$out/relief"
adb logcat -c || true
adb shell dumpsys activity "$pkg/.MainActivity" relief-marks > "$out/relief/ask.txt" 2>&1 || true
if ! grep 'relief-marks started' "$out/relief/ask.txt" > /dev/null; then
  echo "The check of the relief marks is not offered by this APK."
  exit 0
fi
seen=""
for _ in $(seq 1 90); do
  sleep 1
  for step in open sun view line; do
    if [[ "$seen" != *"$step"* ]] && adb logcat -d -s ToolMapRelief:I | grep -q "step $step"; then
      sleep 5
      adb exec-out screencap -p > "$out/relief/$step.png" 2>/dev/null || true
      seen="$seen $step"
    fi
  done
  if adb logcat -d -s ToolMapRelief:I | grep -q ' done'; then break; fi
done
adb logcat -d -s ToolMapRelief:I > "$out/relief/logcat.txt" || true
echo "Marks of « Soleil et vue » on the map (layers, and features drawn by MapLibre):"
echo "  OpenGL of the emulator: $(adb shell dumpsys SurfaceFlinger 2>/dev/null | grep -m1 -i 'GLES' | tr -d '\r')"
grep -oE 'ToolMapRelief *: .*' "$out/relief/logcat.txt" | sed -E 's/^ToolMapRelief *: /  /' | cut -c1-2000
exit 0
