#!/usr/bin/env bash
# P41 design prototype (docs/specs/slope-zone-maps.md): downloads the Terrarium elevation tiles that slope_proto.py
# and the benches read, into a cache outside the repository (nothing is downloaded again).
#   zoom 13: the Chamonix valley, Aiguilles Rouges and Col de Balme (France / Switzerland border);
#   zoom 12: the same place;
#   zoom 11: the massif image (Chablais to Valle d'Aosta);
#   zoom 10: Chamonix to Zermatt (the « one continuous map » example of N2).
# Tiles: AWS Open Data Terrain Tiles (Mapzen), attribution required: « Altitudes : Mapzen, AWS Terrain Tiles ».
set -euo pipefail
cache="${TOOLMAP_DEM_CACHE:-$HOME/.cache/toolmap/terrarium}"
mkdir -p "$cache"
fetch() {
  local z=$1 x=$2 y=$3 file="$cache/$1-$2-$3.png"
  [ -s "$file" ] && return 0
  curl -sf --retry 3 --max-time 30 -o "$file" "https://s3.amazonaws.com/elevation-tiles-prod/terrarium/$z/$x/$y.png"
}
for x in $(seq 4249 4257); do for y in $(seq 2910 2920); do fetch 13 "$x" "$y"; done; done
for x in $(seq 2124 2129); do for y in $(seq 1452 1460); do fetch 12 "$x" "$y"; done; done
for x in $(seq 1060 1067); do for y in $(seq 722 735); do fetch 11 "$x" "$y"; done; done
for x in $(seq 528 537); do for y in $(seq 358 370); do fetch 10 "$x" "$y"; done; done
# zoom 13 around the point of the capture menu-point-central (45.09524, 6.07193): the slope line of the quick menu.
for x in $(seq 4231 4235); do for y in $(seq 2940 2944); do fetch 13 "$x" "$y"; done; done
echo "$(ls "$cache" | wc -l) tiles in $cache"
