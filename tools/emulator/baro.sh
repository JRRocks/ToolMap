#!/usr/bin/env bash
# The weather barometer on an emulator, or a phone without a lock code (the locked screen is taken, then dismissed)
# (P41.3.7, docs/specs/barometer-weather.md § 11.2), ToolMap installed (an APK with the testing tools: debug) and
# started:
#
#   bash tools/emulator/baro.sh [output folder]
#
# Asks the running app (`dumpsys activity … weather …`, testing tools only: debug) to put the story of the previews in
# place of its history (72 h ending now, the alert of 04:25 given 2 h 05 before), then takes the screens of the
# barometer, one PNG each in <output folder>/barometer/, named after the retained preview they are to be compared with
# (06-barometre-24h.png ↔ docs/previews/p41-barometre/img/06…), by day, by night and in mmHg; then injects drops and
# rises of the pressure and checks the alert: one notification per episode (channel « Chute de pression »), the banner
# on the map, « Compris » that takes both away, « Voir la courbe » that opens the « Baromètre » screen; last, the
# settings of the alert and the alarm of the watch (« Mesurer aussi GPS éteint », option B). The texts of each screen go
# to the log (the job log of the CI can be read where its artifacts cannot).
#
# The history of the device is replaced, then left empty; the watch, the alert, the unit and the theme are left as they
# are by default (on, on, hPa, day). Fails when the app crashes (Java or native), freezes (ANR), shows its crash report
# or leaves the front, when the screen of the barometer does not show, or when the alert does not behave (no
# notification or banner after a drop, two in one episode, not taken away by « Compris »). The alarm of the watch, the
# texts of the values and the taps in the shade are reported, not checked: they are for the person who compares. An APK
# that does not answer (a release) is skipped. Called by smoke.sh for the debug APK.
set -euo pipefail
# Git Bash (the Windows workstation) rewrites the paths of the device (/sdcard/…) given to adb into paths of Windows:
# the dump of the screen went to « C:/Program Files/Git/sdcard/… » and came back empty. Arguments are left as written;
# a local path given to adb is written for Windows by winpath, as brouter-setup.sh does. Nothing changes on Linux (CI).
export MSYS_NO_PATHCONV=1
winpath() { if command -v cygpath > /dev/null; then cygpath -w "$1"; else echo "$1"; fi; }

out="${1:-emulator-check}"
pkg="fr.toolmap"
dir="$out/barometer"
mkdir -p "$dir"

# The defaults, whatever happened: the person's emulator or phone goes on as before.
restore() {
  adb shell cmd statusbar collapse > /dev/null 2>&1 || true
  adb shell cmd locale set-app-locales "$pkg" --user 0 > /dev/null 2>&1 || true
  adb shell cmd notification set_dnd off > /dev/null 2>&1 || true
  adb shell cmd uimode night no > /dev/null 2>&1 || true
  ask unit hpa > /dev/null 2>&1 || true
  ask alert on > /dev/null 2>&1 || true
  ask watch on > /dev/null 2>&1 || true
}

fail() {
  echo "::error::$1"
  echo "FAILED: $1" > "$dir/result.txt"
  adb logcat -d > "$dir/logcat.txt" 2>/dev/null || true
  adb exec-out screencap -p > "$dir/failed.png" 2>/dev/null || true
  restore
  exit 1
}

warn() {
  echo "::warning::$1"
  warnings=$((warnings + 1))
}
warnings=0

# Asks the testing tools; their one line (« weather <command> … »), or else all that dumpsys said.
ask() {
  local all
  all="$(adb shell dumpsys activity "$pkg/.MainActivity" weather "$@" 2>&1 | tr -d '\r')"
  grep -E '^weather ' <<< "$all" || printf '%s\n' "$all"
}

# The value of $1 in the answer $2 (`key=value`).
field() {
  grep -oE "(^| )$1=[^ ]+" <<< "$2" | head -n 1 | sed -E "s/^ ?$1=//" || true
}

# Nothing of the app went wrong since the log was last cleared, and it is still in front.
healthy() {
  local what="$1" front
  adb logcat -d > "$dir/logcat-last.txt" 2>/dev/null || true
  if grep -A1 'FATAL EXCEPTION' "$dir/logcat-last.txt" | grep "Process: $pkg" > /dev/null; then
    cp "$dir/logcat-last.txt" "$dir/logcat.txt"
    fail "Java crash of $pkg at $what (see barometer/logcat.txt)"
  fi
  if grep ">>> $pkg" "$dir/logcat-last.txt" > /dev/null; then
    cp "$dir/logcat-last.txt" "$dir/logcat.txt"
    fail "native crash of $pkg at $what (see barometer/logcat.txt)"
  fi
  if grep "ANR in $pkg" "$dir/logcat-last.txt" > /dev/null; then
    cp "$dir/logcat-last.txt" "$dir/logcat.txt"
    fail "ANR of $pkg at $what (see barometer/logcat.txt)"
  fi
  front="$(adb shell dumpsys window | tr -d '\r' | grep -E 'mCurrentFocus|mFocusedApp' || true)"
  if [[ "$front" == *CrashActivity* ]]; then fail "the crash report screen is in front after $what"; fi
  if [[ "$front" != *"$pkg/"* ]]; then fail "ToolMap is not in front after $what: $front"; fi
}

# The window as text, in $dir/ui.xml.
dump_ui() {
  rm -f "$dir/ui.xml"
  adb shell uiautomator dump /sdcard/toolmap-baro.xml > /dev/null 2>&1 &&
    adb pull /sdcard/toolmap-baro.xml "$(winpath "$dir/ui.xml")" > /dev/null 2>&1 || true
  [ -s "$dir/ui.xml" ] || : > "$dir/ui.xml"
  # « Seuil d'alerte » as it is written, whatever the escaping of the dump.
  sed -i "s/&apos;/'/g; s/&#39;/'/g; s/&amp;/\&/g" "$dir/ui.xml"
}

texts() {
  grep -oE '(text|content-desc)="[^"]+"' "$dir/ui.xml" | sed -E 's/^[a-z-]+="//; s/"$//' | awk '!seen[$0]++' |
    head -n 60 | sed 's/^/  /' || true
}

# Whether the window shows a text (or a description) that contains $1.
shows() {
  grep -F -- "$1" "$dir/ui.xml" > /dev/null
}

# The bounds "x1 y1 x2 y2" of the lowest node whose text or description matches the regular expression $1 (the whole
# value), from the last dump; nothing when there is none.
bounds() {
  sed 's/<node /\n<node /g' "$dir/ui.xml" | grep -E "(text|content-desc)=\"$1\"" |
    grep -oE 'bounds="\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]"' |
    sed -E 's/bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\1 \2 \3 \4/' |
    sort -k2 -n | tail -n 1 || true
}

# Taps the middle of the node whose text or description is $1 (a regular expression), or else begins with it (a
# clickable row reads its title and its line under it as one); false when there is none.
tap() {
  local b
  dump_ui
  b="$(bounds "$1")"
  [ -n "$b" ] || b="$(bounds "$1[^\"]*")"
  [ -n "$b" ] || return 1
  read -r x1 y1 x2 y2 <<< "$b"
  adb shell input tap $(((x1 + x2) / 2)) $(((y1 + y2) / 2))
  sleep 2
}

# Takes the screen as $1.png, with its texts in the log.
captured=0
# The bottoms of the screens are taken only when the first capture does not show it all (the CI: 320 × 640 dp; a
# screen like the previews', 411 × 914 dp, shows it all): 17 captures on the CI, 15 on such a screen. The ones not
# needed are named in the result, so that the count explains itself.
unneeded=""
capture() {
  local file="$1"
  sleep 1.5
  adb exec-out screencap -p > "$dir/$file.png" || fail "no screenshot of $file"
  dump_ui
  echo "== $file.png"
  texts
  captured=$((captured + 1))
}

# The alarms of the watch waiting in Android: the pending ones only, not the statistics of the past ones.
watch_alarms() {
  adb shell dumpsys alarm | tr -d '\r' | awk '/Past-due|Top Alarms|Alarm Stats/ { exit } { print }' |
    grep -c 'fr.toolmap.weather.WATCH' || true
}

# Waits up to 10 s for the alarm of the watch to be there ($1 = yes) or gone (no); reports what Android shows.
expect_alarm() {
  local want="$1" what="$2" n=0
  for _ in $(seq 1 10); do
    n="$(watch_alarms)"
    if { [ "$want" = yes ] && [ "$n" -gt 0 ]; } || { [ "$want" = no ] && [ "$n" -eq 0 ]; }; then
      echo "Alarm of the watch, $what: $([ "$n" -gt 0 ] && echo pending || echo none) (as expected)"
      return 0
    fi
    sleep 1
  done
  warn "alarm of the watch, $what: $([ "$n" -gt 0 ] && echo pending || echo none), expected $want (dumpsys alarm)"
}

# The map: its bottom bar is there (« Ma position »). Back closes the screens over it, never the map itself.
on_map() {
  dump_ui
  shows 'content-desc="Ma position"'
}

# Back only when the window was read and is not the map: Back on the map itself would leave the app.
back_to_map() {
  for _ in 1 2 3 4; do
    if on_map; then return 0; fi
    if [ -s "$dir/ui.xml" ]; then
      adb shell input keyevent KEYCODE_BACK
    fi
    sleep 1.5
  done
}

open_barometer() {
  adb shell am start -n "$pkg/.MainActivity" -a fr.toolmap.weather.OPEN > /dev/null ||
    fail "the « Baromètre » screen cannot be asked"
  sleep 3
  dump_ui
  shows 'Pression au niveau de la mer' || shows 'Pas encore de mesure' ||
    fail "the « Baromètre » screen does not show"
}

# Scrolls the screen by half its height: « down » shows what is below, « up » goes back. A short screen needs it (the
# emulator of the CI: 320 × 640 dp; the previews: 411 × 914 dp).
scroll() {
  local size w h
  size="$(adb shell wm size | tr -d '\r' | grep -oE '[0-9]+x[0-9]+' | tail -n 1)"
  w="${size%x*}"
  h="${size#*x}"
  if [ "$1" = down ]; then
    adb shell input swipe $((w / 2)) $((h * 3 / 4)) $((w / 2)) $((h / 4)) 400
  else
    adb shell input swipe $((w / 2)) $((h / 4)) $((w / 2)) $((h * 3 / 4)) 400
  fi
  sleep 1.5
}

# The app afresh, by day, on the map, in French as the previews (the CI emulator is in English: « 46.50000 »).
adb shell am force-stop "$pkg" || true
if adb shell cmd locale set-app-locales "$pkg" --user 0 --locales fr-FR > /dev/null 2>&1; then
  echo "Language of ToolMap: fr-FR, as the previews."
else
  echo "The language of ToolMap cannot be set (Android 12 or older): the numbers follow the device."
fi
adb shell cmd uimode night no > /dev/null 2>&1 || true
adb logcat -c || true
adb shell monkey -p "$pkg" -c android.intent.category.LAUNCHER 1 > /dev/null || fail "the app does not start"
for _ in $(seq 1 30); do
  front="$(adb shell dumpsys window | tr -d '\r' | grep -E 'mCurrentFocus|mFocusedApp' || true)"
  [[ "$front" == *"$pkg/"* ]] && break
  sleep 1
done
sleep 5

answer="$(ask status || true)"
if ! grep '^weather status ' > /dev/null <<< "$answer"; then
  echo "The testing tools of the barometer are not offered by this APK (no answer to dumpsys)."
  exit 0
fi
echo "Barometer before: $answer"

# The barometer of the emulator (spec § 11.2: the syntax of the console and its unit, to confirm).
if emu="$(adb emu sensor set pressure 763.38 2>&1 | tr -d '\r' | tr '\n' ' ')"; then
  echo "adb emu sensor set pressure 763.38: ${emu:-no answer}"
else
  echo "adb emu sensor set pressure 763.38: refused (${emu:-no answer}; not an emulator?)"
fi
echo "Read by ToolMap: $(ask sensor)"

# No measure of the watch while the screens are taken: the history stays that of the story.
ask watch off > /dev/null
ask alert on > /dev/null
ask unit hpa > /dev/null

# 1. The story of the previews.
story="$(ask story)"
echo "$story"
[ "$(field points "$story")" = 562 ] || fail "the story was not put in place: $story"
open_barometer
capture 06-barometre-24h
healthy "the « Baromètre » screen"
cp "$dir/ui.xml" "$dir/ui-06.xml"
# Preview 07: the finger on the curve one hour before the end (05:30 of the story), inside its plot: 16 dp from the
# left of the curve, 59 dp from its right (PressureChart: PLOT_LEFT, PLOT_RIGHT), 24 h across.
b="$(bounds 'Courbe des dernières 24 h[^"]*')"
dpi="$(adb shell wm density | tr -d '\r' | grep -oE '[0-9]+' | tail -n 1)"
if [ -n "$b" ] && [ -n "$dpi" ]; then
  read -r x1 y1 x2 y2 <<< "$b"
  left=$((x1 + 16 * dpi / 160))
  right=$((x2 - 59 * dpi / 160))
  finger=$((left + (right - left) * 23 / 24))
  adb shell input tap "$finger" $(((y1 + y2) / 2))
  # The bubble is drawn on the curve, not described: the capture shows it.
  capture 07-barometre-bulle
  adb shell input tap "$finger" $(((y1 + y2) / 2))
else
  warn "the curve has no description (or the screen no density): no bubble taken"
fi
# The bottom of the screen when it does not show it all (« Seuil d'alerte » last); the values checked on both.
if ! grep -F -- "Seuil d'alerte" "$dir/ui-06.xml" > /dev/null; then
  scroll down
  capture 06-barometre-24h-bas
  cat "$dir/ui.xml" >> "$dir/ui-06.xml"
  scroll up
else
  unneeded="$unneeded 06-barometre-24h-bas"
fi
for value in '1010' '4,4 hPa en 3 h' 'Dernière mesure' '763,38 hPa à 2300 m' "Seuil d'alerte"; do
  grep -F -- "$value" "$dir/ui-06.xml" > /dev/null || warn "« $value » is not on the « Baromètre » screen"
done
tap '3 jours' || fail "no « 3 jours » on the « Baromètre » screen"
capture 09-barometre-3-jours
healthy "« 3 jours »"
tap '24 h' || warn "no « 24 h » on the « Baromètre » screen"
ask unit mmhg > /dev/null
capture 06-barometre-24h-mmhg
shows 'mmHg' || warn "the « Baromètre » screen does not follow the unit (mmHg)"
ask unit hpa > /dev/null
adb shell cmd uimode night yes > /dev/null 2>&1 || fail "the emulator does not switch to the night theme"
sleep 4
capture 06-barometre-24h-nuit
healthy "the « Baromètre » screen by night"
if tap '3 jours'; then
  capture 09-barometre-3-jours-nuit
else
  warn "no « 3 jours » on the « Baromètre » screen by night: 09-barometre-3-jours-nuit not taken"
fi
tap '24 h' || true
adb shell cmd uimode night no > /dev/null 2>&1 || true
sleep 4

# Preview 01: the « Pression » line of the « Positionnement » panel.
back_to_map
tap 'Ma position' || fail "no « Ma position » button on the map"
capture 01-positionnement
shows 'Pression · 1010' || warn "« Pression · 1010 hPa » is not in the « Positionnement » panel"
healthy "the « Positionnement » panel"
adb shell cmd uimode night yes > /dev/null 2>&1 || true
sleep 4
dump_ui
shows 'Positionnement' || tap 'Ma position' || true
capture 01-positionnement-nuit
adb shell cmd uimode night no > /dev/null 2>&1 || true
sleep 4
# The theme recreates the screen: the panel may be closed already; Back closes it when it is open.
dump_ui
if shows 'Positionnement'; then
  adb shell input keyevent KEYCODE_BACK
  sleep 1.5
fi
back_to_map
healthy "the map"

# 2. The alert (spec § 6.3, § 9.4): the alert of the story is given, so a rise arms it first.
rise="$(ask rise)"
echo "$rise"
[ "$(field armed "$rise")" = yes ] || fail "a rise does not arm the alert again: $rise"
drop="$(ask drop)"
echo "$drop"
[ "$(field alert "$drop")" = yes ] || fail "the drop did not alert: $drop"
sleep 2
status="$(ask status)"
[ "$(field notification "$status")" = yes ] || fail "no notification in the shade after the drop: $status"
[ "$(field banner "$status")" = yes ] || fail "no banner after the drop, ToolMap on screen: $status"
adb shell dumpsys notification --noredact | tr -d '\r' | grep -E "pkg=$pkg .*id=5302" | head -n 2 |
  sed 's/^ */  /' || true
capture 11-bandeau
shows 'Pression en baisse rapide' || fail "the banner « Pression en baisse rapide » is not on the map"
shows 'Compris' || fail "the banner has no « Compris »"
healthy "the banner"
ask unit mmhg > /dev/null
capture 11-bandeau-mmhg
ask unit hpa > /dev/null
adb shell cmd uimode night yes > /dev/null 2>&1 || true
sleep 4
capture 11-bandeau-nuit
adb shell cmd uimode night no > /dev/null 2>&1 || true
sleep 4

# One per episode: the same drop again does not alert.
again="$(ask drop)"
[ "$(field alert "$again")" = no ] || fail "a second alert in the same episode: $again"
echo "The same drop again: no alert (one per episode)."

# Preview 10: the shade.
adb shell cmd statusbar expand-notifications > /dev/null 2>&1 || true
sleep 2
capture 10-volet
shows 'Pression en baisse rapide' || warn "« Pression en baisse rapide » is not in the shade"
adb shell cmd statusbar collapse > /dev/null 2>&1 || true
sleep 1.5

# « Compris »: the banner and the notification go.
back_to_map
tap 'Compris' || fail "no « Compris » to tap on the banner"
status="$(ask status)"
[ "$(field banner "$status")" = no ] || fail "the banner is still there after « Compris »: $status"
[ "$(field notification "$status")" = no ] || fail "the notification is still there after « Compris »: $status"
echo "« Compris »: the banner and the notification are gone."
healthy "« Compris »"

# A new episode: a rise, then a drop; « Voir la courbe » in the shade opens the « Baromètre » screen.
ask rise > /dev/null
drop="$(ask drop)"
[ "$(field alert "$drop")" = yes ] || fail "no alert after a rise and a new drop: $drop"
sleep 2
adb shell cmd statusbar expand-notifications > /dev/null 2>&1 || true
sleep 2
if tap 'Voir la courbe' || tap 'Pression en baisse rapide'; then
  sleep 2
  dump_ui
  if shows 'Pression au niveau de la mer'; then
    echo "The notification touched: the « Baromètre » screen."
    capture 10-voir-la-courbe
  else
    warn "the notification touched, the « Baromètre » screen is not in front"
  fi
  status="$(ask status)"
  [ "$(field notification "$status")" = no ] || warn "the notification is still there once touched: $status"
else
  warn "neither « Voir la courbe » nor the notification found in the shade"
fi
adb shell cmd statusbar collapse > /dev/null 2>&1 || true
sleep 1
back_to_map
dump_ui
shows 'Pression en baisse rapide' ||
  warn "the banner is gone once the notification touched (it should stay until « Compris »)"
tap 'Compris' || true

# « Ne pas déranger »: the notification without sound or vibration (reported: the vibrator is read by the person).
ask rise > /dev/null
adb shell cmd notification set_dnd priority > /dev/null 2>&1 || true
drop="$(ask drop)"
echo "Do not disturb: $(field alert "$drop") alert, notification $(field notification "$(ask status)")"
adb shell dumpsys vibrator_manager 2>/dev/null | tr -d '\r' | grep -i "$pkg" | tail -n 3 |
  sed 's/^ */  vibrator: /' || true
adb shell cmd notification set_dnd off > /dev/null 2>&1 || true

# Preview 10: the locked screen (when the device has one).
adb shell input keyevent KEYCODE_SLEEP || true
sleep 1
adb shell input keyevent KEYCODE_WAKEUP || true
sleep 2
adb exec-out screencap -p > "$dir/10-verrouille.png" || true
captured=$((captured + 1))
adb shell wm dismiss-keyguard > /dev/null 2>&1 || true
sleep 2
adb shell monkey -p "$pkg" -c android.intent.category.LAUNCHER 1 > /dev/null || true
sleep 3
back_to_map
tap 'Compris' || true
healthy "the locked screen"

# 3. Preview 12: Réglages ▸ Alertes, opened from « Seuil d'alerte »; the watch on again.
ask watch on > /dev/null
open_barometer
shows "Seuil d'alerte" || scroll down
tap "Seuil d[^\"]{1,6}alerte" || fail "no « Seuil d'alerte » on the « Baromètre » screen"
capture 12-reglages-alertes
if ! shows 'Mesurer aussi GPS'; then
  scroll down
  capture 12-reglages-alertes-bas
else
  unneeded="$unneeded 12-reglages-alertes-bas"
fi
for value in 'Alerte de chute de pression' 'Mesurer aussi GPS éteint'; do
  shows "$value" || warn "« $value » is not in Réglages ▸ Alertes"
done
healthy "Réglages ▸ Alertes"
adb shell input keyevent KEYCODE_BACK
sleep 1.5
dump_ui
shows 'text="Baromètre"' || warn "Back from Réglages does not show the « Baromètre » screen"
back_to_map

# Option B (spec § 7.3): the alarm of the watch follows « Mesurer aussi GPS éteint » and the alert.
expect_alarm yes "watch on"
ask watch off > /dev/null
expect_alarm no "« Mesurer aussi GPS éteint » off"
ask watch on > /dev/null
expect_alarm yes "« Mesurer aussi GPS éteint » on again"
ask alert off > /dev/null
expect_alarm no "« Alerte de chute de pression » off"
ask alert on > /dev/null
expect_alarm yes "« Alerte de chute de pression » on again"
healthy "the settings of the watch"

# The history left empty, the settings by default.
echo "$(ask clear)"
restore
shown="${unneeded:+ (not needed, the screen shows it all:$unneeded)}"
echo "OK: $captured screens of the barometer taken in barometer/$shown, the alert checked ($warnings warnings)." |
  tee "$dir/result.txt"
rm -f "$dir/ui.xml" "$dir/ui-06.xml" "$dir/logcat-last.txt"
