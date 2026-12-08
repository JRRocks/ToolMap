# P41.1 / P41.2 : prototype de pente, d'orientation, de risque et de zone

Prototype de conception, **hors de l'application** (rien ici n'entre dans l'APK ni dans l'empreinte de version) :
il sert la spécification `docs/specs/slope-zone-maps.md` et les aperçus de `docs/previews/p41-pente-zone/`.

| Fichier | Rôle |
|---|---|
| `fetch-dem.sh` | télécharge les tuiles d'altitudes Terrarium des exemples (vallée de Chamonix au zoom 13 et 12, Chamonix–Zermatt au zoom 10) dans `~/.cache/toolmap/terrarium` |
| `fetch-zones.sh` | télécharge les contours : massifs des bulletins (EAWS, CC0) et pays (OpenStreetMap, ODbL) dans `~/.cache/toolmap/zones` |
| `slope_proto.py` | le calcul proposé (numpy) : gradient de Horn 3 × 3, pente et orientation sans trigonométrie par pixel, couleurs du risque, masques de zone ; commandes `stats`, `bench-data`, `images` |
| `preview_images.py` | les cartes des aperçus (`slope_proto.py images <dossier>`) |
| `preview_screens.py` | les écrans des aperçus : un HTML par écran dans `docs/previews/p41-pente-zone/ecrans/` (style des panneaux de l'application), les cartes en JPEG, la page `index.html` ; `pack` passe les PNG en 256 couleurs |
| `capture.js` | les PNG des écrans (Playwright, Chromium, largeur 400 px CSS, échelle 2) |
| `bench-java/SlopeBench.java` | le travail d'une tuile sur la JVM, comme le ferait la référence Kotlin de `:core` ; masque de zone |
| `bench-rust/` | le même travail en Rust, comme le ferait le moteur `:engine` ; doit afficher les mêmes empreintes que Java |

```bash
bash tools/p41-pente/fetch-dem.sh
bash tools/p41-pente/fetch-zones.sh
python3 tools/p41-pente/slope_proto.py stats
python3 tools/p41-pente/slope_proto.py bench-data /tmp/p41-bench
java tools/p41-pente/bench-java/SlopeBench.java /tmp/p41-bench
cargo run --release --manifest-path tools/p41-pente/bench-rust/Cargo.toml -- /tmp/p41-bench
python3 tools/p41-pente/slope_proto.py images /tmp/p41-images
python3 tools/p41-pente/preview_screens.py write /tmp/p41-images <dossier des rendus de MapsPanelRenderTest>
node tools/p41-pente/capture.js docs/previews/p41-pente-zone/ecrans docs/previews/p41-pente-zone
python3 tools/p41-pente/preview_screens.py pack
```

Le rendu de l'état actuel (`conditions-day.png`) vient de
`./gradlew :app:testDebugUnitTest --tests '*MapsPanelRenderTest*' -Ptoolmap.renders=<dossier>`.

Dépendances : Python 3 avec numpy et Pillow, un JDK 17 ou plus récent (programme Java lancé sans compilation),
Rust (n'importe quelle version récente, aucune dépendance de crate), Node.js avec Playwright et Chromium pour les PNG.

Les fonds de carte des images sont dessinés à partir des mêmes altitudes : les serveurs de cartes (IGN, OpenSnowMap,
swisstopo…) n'étaient pas joignables depuis la session de conception. Les bulletins sont des exemples, pas de vrais
bulletins. Attributions : altitudes « Mapzen, AWS Terrain Tiles » ; massifs « EAWS » (CC0) ; frontières
« © les contributeurs d'OpenStreetMap » (ODbL), paquet `@geo-maps/countries-maritime-100m`.
