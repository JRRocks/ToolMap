#!/usr/bin/env bash
# P41 design prototype (docs/specs/slope-zone-maps.md): downloads the outlines that preview_images.py draws, into a
# cache outside the repository (nothing is downloaded again).
#   EAWS micro-regions (the massifs of the bulletins: FR-01 to FR-74 are the Météo-France massifs), CC0 1.0,
#   gitlab.com/eaws/eaws-regions;
#   countries with their maritime part at 100 m, derived from OpenStreetMap (ODbL 1.0, « © contributeurs
#   OpenStreetMap (ODbL) », as the app writes it), npm package @geo-maps/countries-maritime-100m 0.6.0.
set -euo pipefail
cache="${TOOLMAP_ZONE_CACHE:-$HOME/.cache/toolmap/zones}"
mkdir -p "$cache"
raw=https://gitlab.com/eaws/eaws-regions/-/raw/master/public
for f in micro-regions/FR_micro-regions.geojson.json micro-regions/CH_micro-regions.geojson.json \
         micro-regions/IT-23_micro-regions.geojson.json micro-regions_names/fr.json; do
  out="$cache/eaws-$(basename "$f")"
  [ -s "$out" ] || curl -sf --retry 3 --max-time 60 -o "$out" "$raw/$f"
done
countries="$cache/countries-maritime-100m.geo.json"
if [ ! -s "$countries" ]; then
  tmp=$(mktemp -d)
  curl -sf --retry 3 --max-time 120 -o "$tmp/p.tgz" \
    https://registry.npmjs.org/@geo-maps/countries-maritime-100m/-/countries-maritime-100m-0.6.0.tgz
  tar -xzf "$tmp/p.tgz" -C "$tmp" package/map.geo.json
  mv "$tmp/package/map.geo.json" "$countries"
  rm -rf "$tmp"
fi
ls -la "$cache"
