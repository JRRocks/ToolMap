#!/usr/bin/env bash
# A position received from another app (P41.10.4, docs/specs/sans-reseau.md § 2.4), checked on every APK:
#
#   bash tools/emulator/received-intents.sh [output folder]
#
# ToolMap installed and started. Sends the intents of § 2.4 and reads the screen after each: « Ouvrir avec » of a
# `geo:` link (the sheet « Position reçue »), the `toolmap://p` button of the page of the SMS link (time and accuracy),
# « Partager » of a text (the sheet named « parking »), « Voir dans ToolMap » of a selected text with three positions
# (the list), a text without position (« Aucune position dans ce texte », « Chercher « Pic Blanc » »), then the `geo:`
# link again as Android gives it back from the recent apps: nothing opens. Sample positions of the spec only, never a
# real one. Leaves one capture and one window dump a step in received/, and the texts of each screen in the log. Fails
# when a screen is missing, when the replayed link opens the sheet, or when the app crashes (Java or native), freezes
# (ANR) or leaves the front. Called by smoke.sh.
set -euo pipefail

out="${1:-emulator-check}/received"
pkg="fr.toolmap"
mkdir -p "$out"
export MSYS_NO_PATHCONV=1

fail() {
  echo "::error::$1"
  adb logcat -d > "$out/logcat.txt" 2>/dev/null || true
  adb exec-out screencap -p > "$out/failed.png" 2>/dev/null || true
  exit 1
}

# Waits until the screen holds every text given, then keeps its capture and its dump as <name>.png and <name>.xml.
wait_for() {
  local name="$1"
  shift
  local found=""
  for _ in $(seq 1 20); do
    sleep 1
    adb shell uiautomator dump /sdcard/toolmap-rcv.xml > /dev/null 2>&1 || continue
    adb pull /sdcard/toolmap-rcv.xml "$out/$name.xml" > /dev/null 2>&1 || continue
    # Non-breaking spaces (« 1,57 km », « ± 5 m » on one line) are read as spaces.
    sed -i 's/\xc2\xa0/ /g; s/&#160;/ /g' "$out/$name.xml"
    found="yes"
    for text in "$@"; do
      if ! grep -F -- "$text" "$out/$name.xml" > /dev/null; then
        found=""
        break
      fi
    done
    [ -n "$found" ] && break
  done
  adb exec-out screencap -p > "$out/$name.png" || true
  echo "Texts on the screen ($name):"
  grep -oE '(text|content-desc)="[^"]+"' "$out/$name.xml" 2>/dev/null | sed -E 's/^[a-z-]+="//; s/"$//' |
    awk '!seen[$0]++' | head -n 30 | sed 's/^/  /' || true
  [ -n "$found" ] || fail "the screen « $name » did not show: $*"
}

adb logcat -c || true

# « Ouvrir avec » of a geo: link: the sheet of the position, the map on it.
adb shell am start -W -a android.intent.action.VIEW -d 'geo:45.0921,6.0703' "$pkg" > /dev/null ||
  fail "the geo: link does not open ToolMap"
wait_for geo 'text="Position reçue"' '45.09210, 6.07030' 'text="Aller vers ce point"'
adb shell input keyevent KEYCODE_BACK
sleep 2

# « Ouvrir dans ToolMap » of the page of the SMS link (P41.9.2): altitude, time of the reading (2026-12-08, not of
# today: the day first) and accuracy.
adb shell am start -W -a android.intent.action.VIEW -c android.intent.category.BROWSABLE \
  -d 'toolmap://p?d=45.09210,6.07030,1824,5,1796736720' "$pkg" > /dev/null || fail "the toolmap://p link does not open ToolMap"
wait_for toolmap-p 'text="Position reçue"' '1824 m · 45.09210, 6.07030' 'relevée le 08/12 à ' '± 5 m'
# « Ouvrir par défaut » (question 24 B): offered once over this sheet, on a fresh install (the APK installed over the
# previous one keeps its answer). The same link again: the card never comes back.
if grep -F 'Ouvrir ces liens directement dans ToolMap' "$out/toolmap-p.xml" > /dev/null; then
  echo "The card « Ouvrir par défaut » is over the sheet of the page's position."
else
  echo "The card « Ouvrir par défaut » was offered before (APK installed over the previous one)."
fi
adb shell input keyevent KEYCODE_BACK
sleep 2
adb shell am start -W -a android.intent.action.VIEW -c android.intent.category.BROWSABLE \
  -d 'toolmap://p?d=45.09210,6.07030,1824,5,1796736720' "$pkg" > /dev/null || fail "the toolmap://p link does not open ToolMap"
wait_for toolmap-p-again 'text="Position reçue"' '± 5 m'
if grep -F 'Ouvrir ces liens directement dans ToolMap' "$out/toolmap-p-again.xml" > /dev/null; then
  fail "the card « Ouvrir par défaut » came back on the second link of the page"
fi
adb shell input keyevent KEYCODE_BACK
sleep 2

# « Partager » of a text: the sheet named by the word before the position, the text in quotes.
adb shell "am start -W -a android.intent.action.SEND -t text/plain --es android.intent.extra.TEXT 'Rdv au parking 45.0921, 6.0703 a 8h' $pkg" > /dev/null ||
  fail "the shared text does not open ToolMap"
wait_for send 'text="parking"' 'Rdv au parking 45.0921, 6.0703 a 8h' 'text="Enregistrer comme waypoint"'
adb shell input keyevent KEYCODE_BACK
sleep 2

# « Voir dans ToolMap » of a selected text: three positions, the numbered list.
adb shell "am start -W -a android.intent.action.PROCESS_TEXT -t text/plain --es android.intent.extra.PROCESS_TEXT 'Parking 45.0921, 6.0703 puis telesiege 45.0945, 6.0738 puis lac 45.0962, 6.0683' -n $pkg/.received.ProcessTextActivity" > /dev/null ||
  fail "the selected text does not open ToolMap"
wait_for process-text 'text="3 positions dans ce texte"' 'text="Parking"' 'text="Tout enregistrer"'
adb shell input keyevent KEYCODE_BACK
sleep 2

# A text without position, with a shortened link: what is left to do.
adb shell "am start -W -a android.intent.action.SEND -t text/plain --es android.intent.extra.TEXT 'Parking du Pic Blanc demain 8h https://maps.app.goo.gl/7Kq2wX' $pkg" > /dev/null ||
  fail "the text without position does not open ToolMap"
wait_for none 'text="Aucune position dans ce texte"' 'Chercher « Pic Blanc »' 'text="Ouvrir le lien"'
adb shell input keyevent KEYCODE_BACK
sleep 2

# The same geo: link given back from the recent apps (FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY): it was handled then.
adb shell am start -W -f 0x00100000 -a android.intent.action.VIEW -d 'geo:45.0921,6.0703' "$pkg" > /dev/null || true
sleep 5
adb shell uiautomator dump /sdcard/toolmap-rcv.xml > /dev/null 2>&1 &&
  adb pull /sdcard/toolmap-rcv.xml "$out/replay.xml" > /dev/null 2>&1 || true
adb exec-out screencap -p > "$out/replay.png" || true
if grep -F 'text="Position reçue"' "$out/replay.xml" > /dev/null 2>&1; then
  adb shell input keyevent KEYCODE_BACK
  fail "a link replayed from the recent apps opened the sheet again"
fi

adb logcat -d > "$out/logcat.txt" || true
if grep -A1 'FATAL EXCEPTION' "$out/logcat.txt" | grep "Process: $pkg" > /dev/null; then
  fail "Java crash of $pkg while a position was received (see received/logcat.txt)"
fi
if grep -q ">>> $pkg" "$out/logcat.txt"; then fail "native crash of $pkg"; fi
if grep -q "ANR in $pkg" "$out/logcat.txt"; then fail "ANR of $pkg"; fi
front="$(adb shell dumpsys window | tr -d '\r' | grep -E 'mCurrentFocus|mFocusedApp' || true)"
[[ "$front" == *"$pkg/"* ]] || fail "ToolMap is not in front: $front"
echo "A received position opens ToolMap: geo: link, shared text, selected text, no position; a replayed link does not."
