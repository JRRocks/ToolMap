#!/usr/bin/env bash
# Emulator check of the work of another session, on the Windows workstation (Git Bash). User's request of 2026-12-08:
# « Lorsque les sessions cloud ont fini une tâche, passe les tests sur emulateur dans la foulé et remonte tout problème
# à la session concerné » (CLAUDE.md, « Aucune version publiée sans passage sur un émulateur »).
#
#   bash tools/emulator/branch-check.sh apk <branch> <folder>        debug APK of the last green CI run of the branch;
#                                                                    when that artifact is gone (each CI run deletes the
#                                                                    older ones, docs/specs/release.md § 1), a local
#                                                                    build of the branch
#   bash tools/emulator/branch-check.sh start                        boots the emulator, without a window
#   bash tools/emulator/branch-check.sh smoke <APK or folder> <out>  tools/emulator/smoke.sh on that emulator
#   bash tools/emulator/branch-check.sh stop                         closes it: the emulator only runs during a test
#
# Between start and stop, `export ANDROID_SERIAL=emulator-5584` sends adb (input, uiautomator, screencap) to it. No
# window: the mouse, the keyboard and the screen stay free for the user and the other sessions. AVD: TOOLMAP_AVD, by
# default ToolMap_Essai (8 GB of data, same Android image as Medium_Phone, which has no room left for the APK).
set -euo pipefail

sdk="${ANDROID_HOME:-$(cygpath -u "$LOCALAPPDATA")/Android/Sdk}"
export PATH="$sdk/platform-tools:$PATH"
serial="emulator-5584"
avd="${TOOLMAP_AVD:-ToolMap_Essai}"
here="$(cd "$(dirname "$0")" && pwd)"
repo="$(cd "$here/../.." && pwd)"

case "${1:-}" in
  apk)
    branch="${2:?branch}"
    dir="${3:?folder}"
    mkdir -p "$dir"
    gh run list --branch "$branch" --event push --workflow ci.yml --limit 1 --json databaseId,headSha,conclusion \
      --jq '.[0] | "last CI run: \(.databaseId), commit \(.headSha[0:7]), \(.conclusion)"'
    run="$(gh run list --branch "$branch" --event push --workflow ci.yml --status success --limit 1 \
      --json databaseId --jq '.[0].databaseId // empty')"
    if [ -n "$run" ] && gh run download "$run" -n toolmap-debug-apk -D "$dir" > /dev/null 2>&1; then
      echo "APK of the green run $run:"
      ls "$dir"/*.apk
      exit 0
    fi
    echo "No artifact to download: local build of origin/$branch."
    export JAVA_HOME="${JAVA_HOME:-$(cygpath -u "$PROGRAMFILES")/Android/Android Studio/jbr}"
    git -C "$repo" fetch -q origin "$branch"
    wt="$(mktemp -d)/toolmap"
    git -C "$repo" worktree add -q --detach "$wt" "origin/$branch"
    cp "$repo/local.properties" "$wt/"
    (cd "$wt" && ./gradlew -q assembleDebug && ./gradlew -q --stop)
    cp "$wt"/app/build/outputs/apk/debug/*.apk "$dir/"
    git -C "$repo" worktree remove --force "$wt"
    ls "$dir"/*.apk
    ;;
  start)
    if adb devices | grep -q "^$serial"; then
      echo "$serial already runs"
      exit 0
    fi
    free_kb="$(powershell -NoProfile -Command '(Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory' | tr -d '\r')"
    if [ "$free_kb" -lt 3000000 ]; then
      echo "Only $((free_kb / 1024)) MB of memory free: no emulator now."
      exit 1
    fi
    # Started by Windows, hidden and detached: it outlives this shell, and opens no console nor emulator window.
    # -gpu host stays windowless (headless qemu) and renders MapLibre symbol layers; swiftshader_indirect drops
    # every symbol layer (icons, labels, position arrow), seen 2026-12-14. TOOLMAP_GPU overrides it.
    powershell -NoProfile -Command "Start-Process -WindowStyle Hidden -FilePath '$(cygpath -w "$sdk/emulator/emulator.exe")' \
      -ArgumentList '-avd $avd -port ${serial#emulator-} -no-window -no-audio -no-boot-anim -no-snapshot-save -gpu ${TOOLMAP_GPU:-host}'"
    timeout 180 adb -s "$serial" wait-for-device || { echo "$serial did not appear"; exit 1; }
    for _ in $(seq 1 150); do
      if [ "$(adb -s "$serial" shell getprop sys.boot_completed 2> /dev/null | tr -d '\r')" = "1" ]; then
        echo "$serial ready ($avd, Android $(adb -s "$serial" shell getprop ro.build.version.release | tr -d '\r'))"
        exit 0
      fi
      sleep 2
    done
    echo "$serial did not finish booting"
    exit 1
    ;;
  smoke)
    ANDROID_SERIAL="$serial" bash "$here/smoke.sh" "${2:?APK or folder}" "${3:?output folder}"
    ;;
  stop)
    adb -s "$serial" emu kill > /dev/null 2>&1 || true
    for _ in $(seq 1 30); do
      if ! adb devices | grep -q "^$serial"; then
        echo "$serial closed"
        exit 0
      fi
      sleep 1
    done
    echo "$serial is still listed"
    exit 1
    ;;
  *)
    sed -n '2,16p' "$0"
    exit 2
    ;;
esac
