# P41.1 / P41.2 : prototype de pente, d'orientation, de risque et de zone

Prototype de conception, **hors de l'application** (rien ici n'entre dans l'APK ni dans l'empreinte de version) :
il sert la spécification `docs/specs/slope-zone-maps.md` et les aperçus de `docs/previews/p41-pente-zone/`.

| Fichier | Rôle |
|---|---|
| `fetch-dem.sh` | télécharge les tuiles d'altitudes Terrarium des exemples (vallée de Chamonix au zoom 13 et 12, Chamonix–Zermatt au zoom 10) dans `~/.cache/toolmap/terrarium` |
| `fetch-zones.sh` | télécharge les contours : massifs des bulletins (EAWS, CC0) et pays (OpenStreetMap, ODbL) dans `~/.cache/toolmap/zones` |
| `slope_proto.py` | le calcul proposé (numpy) : gradient de Horn 3 × 3, pente et orientation sans trigonométrie par pixel, couleurs du risque, masques de zone ; commandes `stats`, `bench-data`, `images` |
| `preview_images.py` | les couches calculées des aperçus (risque, IGN Pentes reconstituée, réduction) et les fonds dessinés d'après le relief |
| `real_maps.py` | les cartes des aperçus à partir des captures de l'application (`docs/previews/p41-captures/`) : IGN Pentes retirée, renforcée ou découpée par calcul sur « Rando Hiver », couche de risque géoréférencée sur la capture (13,27 m par dp), pièces de l'habillage (pastilles, anneau, + − ⇄, barre du bas), fonds des autres zooms et étiquettes des massifs ; écrit dans `docs/previews/p41-pente-zone/ecrans/img/` |
| `preview_screens.py` | les 42 écrans : un HTML de 411 × 914 px CSS (un px par dp) par écran dans `docs/previews/p41-pente-zone/ecrans/`, `ecran.css`, la page `index.html` ; `pack` passe les PNG en 256 couleurs (couleurs de l'interface exactes) ; `calibrate` et `compare` contrôlent les mesures contre les captures |
| `md_icons.py` | les icônes Material utilisées par les écrans (tracés SVG) |
| `capture.js` | les PNG des écrans (Playwright, Chromium, carte de 451 px CSS, échelle 2) ; avec `--phone <échelle>`, le seul téléphone des pages `_calib-…` à l'échelle des captures |
| `bench-java/SlopeBench.java` | le travail d'une tuile sur la JVM, comme le ferait la référence Kotlin de `:core` ; masque de zone |
| `bench-rust/` | le même travail en Rust, comme le ferait le moteur `:engine` ; doit afficher les mêmes empreintes que Java |

```bash
bash tools/p41-pente/fetch-dem.sh
bash tools/p41-pente/fetch-zones.sh
python3 tools/p41-pente/slope_proto.py stats
python3 tools/p41-pente/slope_proto.py bench-data /tmp/p41-bench
java tools/p41-pente/bench-java/SlopeBench.java /tmp/p41-bench
cargo run --release --manifest-path tools/p41-pente/bench-rust/Cargo.toml -- /tmp/p41-bench
# aperçus (depuis tools/p41-pente/)
python3 real_maps.py ../../docs/previews/p41-pente-zone/ecrans/img all
python3 preview_screens.py write
node capture.js ../../docs/previews/p41-pente-zone/ecrans ../../docs/previews/p41-pente-zone
python3 preview_screens.py pack
# contrôle des mesures contre les captures
python3 preview_screens.py calibrate
node capture.js ../../docs/previews/p41-pente-zone/ecrans /tmp/p41-calib --phone 2.625
python3 preview_screens.py compare /tmp/p41-calib
```

Les écrans « Aujourd'hui » sont les captures de l'émulateur (0.4.293, 1080 × 2400 px, 420 dpi, soit 2,625 px par
dp) ; les écrans proposés sont dessinés à leur vraie taille sur ces captures, mesures relevées au pixel (barres de
154,1 à 341,1 dp, texte des pastilles à 13,1 dp, etc.) et contrôlées par `calibrate` / `compare`.

Dépendances : Python 3 avec numpy, SciPy et Pillow, un JDK 17 ou plus récent (programme Java lancé sans compilation),
Rust (n'importe quelle version récente, aucune dépendance de crate), Node.js avec Playwright et Chromium pour les PNG.

Les cartes de « Rando Hiver » partent de la capture ; les autres fonds (zooms 10 et 11, Chamonix – Zermatt) sont
dessinés à partir des mêmes altitudes : les serveurs de cartes (IGN, OpenSnowMap, swisstopo…) n'étaient pas
joignables depuis la session de conception. Les bulletins sont des exemples, pas de vrais
bulletins. Attributions : altitudes « Mapzen, AWS Terrain Tiles » ; massifs « EAWS » (CC0) ; frontières
« © les contributeurs d'OpenStreetMap » (ODbL), paquet `@geo-maps/countries-maritime-100m`.
