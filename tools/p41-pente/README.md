# P41.1 / P41.2 : prototype de pente, d'orientation, de risque et de zone

Prototype de conception, **hors de l'application** (rien ici n'entre dans l'APK ni dans l'empreinte de version) :
il sert la spécification `docs/specs/slope-zone-maps.md` et les aperçus de `docs/previews/p41-pente-zone/`.

| Fichier | Rôle |
|---|---|
| `fetch-dem.sh` | télécharge les tuiles d'altitudes Terrarium des exemples (vallée de Chamonix au zoom 13 et 12, Chamonix–Zermatt au zoom 10) dans `~/.cache/toolmap/terrarium` |
| `fetch-zones.sh` | télécharge les contours : massifs des bulletins (EAWS, CC0) et pays (OpenStreetMap, ODbL) dans `~/.cache/toolmap/zones` |
| `slope_proto.py` | le calcul proposé (numpy) : gradient de Horn 3 × 3, pente et orientation sans trigonométrie par pixel, couleurs du risque, masques de zone ; commandes `stats`, `bench-data`, `images` |
| `preview_images.py` | les couches calculées des aperçus (risque, IGN Pentes reconstituée, réduction) et les fonds dessinés d'après le relief |
| `real_maps.py` | les cartes des aperçus à partir des captures de l'application (`docs/previews/p41-captures/`) : habillage de la carte (pastilles, anneau, + − ⇄, barre du bas) découpé avec son opacité exacte grâce à la capture en mode nuit ; IGN Pentes à toute opacité entre les captures sans elle et à 100 % ; SnowBase Map au-dessus de toute limite entre les captures sans elle et partout ; les deux à la fois ; couche de risque, zones et massifs géoréférencés sur les captures (13,27 m par dp au zoom 14) ; captures aux zooms 11 et 10 et en thème sombre (pastilles, anneau et + − ⇄ de la capture `conditions-zoom-altitude-sombre`, barre du bas de `carte-sombre`) ; pièces des écrans (barre du bas, + − ⇄, clavier, barres des Réglages, barre de gestes, vignettes, puces et boutons du favori, page du catalogue avec un groupe de plus, barres du système sous le voile d'un dialogue : fond de la barre d'état assombri, heure et icônes intactes, poignée claire, mesurées sur `stockage-tout-effacer-confirmation`) ; frontière suisse tracée à la main (Douglas-Peucker, 212 points) pour `12-Q11D` ; écrit dans `docs/previews/p41-pente-zone/ecrans/img/` |
| `preview_screens.py` | les 49 écrans : un HTML de 411 × 914 px CSS (un px par dp) par écran dans `docs/previews/p41-pente-zone/ecrans/`, `ecran.css`, la page `index.html` ; `pack` recompresse les PNG en couleurs vraies (24 bits, sans perte), tous ou ceux qu'on lui nomme : chaque pixel reste celui que Chromium a dessiné (une palette de 256 couleurs perdait des teintes, avec ou sans tramage : anneau, icône GPS, pistes bleues, contours violets, vignettes ; rapport, § 16) ; `calibrate` et `compare` contrôlent les mesures contre les captures ; `check` contrôle les renvois entre écrans, `questions.md`, spec et rapport (images nommées, images sans question, pentes en ° et en %, bulletin d'exemple), la règle des étiquettes (« Aujourd'hui » ou « Proposé » d'abord, puis chaque choix avec sa lettre derrière « Recommandé » ou « Variante », les choix de chaque question qui nomme l'image ; toute autre étiquette définie en gras dans cette règle) et les unités (chaque pente écrite en degrés sur un écran ou dans sa légende est redonnée en pourcents dans sa légende ; un écart « 5° de plus » n'est pas une pente ; l'unité dans laquelle `questions.md` dit un écran dessiné, listes de la question 2 et « (en pourcents) » ou « (en degrés) » après un nom d'image, est celle de ses pentes) ; les titres et les légendes lient « » et les unités par des espaces insécables, une espace insécable précède un tiret demi-cadratin espacé, et les plages de nombres et les noms d'image sont tenus sur une ligne par un `<span class="tie">` qui ne se coupe pas (`white-space:nowrap`), avec le tiret ordinaire : le Roboto des pages n'a pas de tiret insécable U+2011, que Chromium dessinerait dans une autre police (`tie`, jamais dans les textes du téléphone) ; le chiffre de chaque case pleine d'un niveau est #122027, blanc ou noir, le premier qui y fait 4,5:1 (`digit_colour`, vérifié à la construction des cases) |
| `md_icons.py` | les icônes Material utilisées par les écrans (tracés SVG) |
| `capture.js` | les PNG des écrans (Playwright, Chromium, carte de 451 px CSS, échelle 2), tous ou ceux dont le nom contient un filtre ; avec `--phone <échelle>`, le seul téléphone des pages `_calib-…` à l'échelle des captures ; signale dans le titre et la légende de chaque écran un guillemet seul en fin ou en début de ligne, une citation courte (16 caractères au plus) coupée, un % ou un ° seul en début de ligne, une plage de nombres coupée à son tiret, un nom d'image coupé à l'un de ses tirets et un tiret demi-cadratin espacé en début de ligne, puis la même chose dans les titres de `index.html` (« typography: no problem » sinon) |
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
# (--boxes <fichier.json> : où sont les bandeaux et les feuilles de chaque écran, en dp)
python3 preview_screens.py pack
python3 preview_screens.py check
# un seul écran refait : node capture.js <ecrans> <dossier des PNG> 19-menu-rapide, puis pack 19-menu-rapide.png
# contrôle des mesures contre les captures
python3 preview_screens.py calibrate
node capture.js ../../docs/previews/p41-pente-zone/ecrans /tmp/p41-calib --phone 2.625
python3 preview_screens.py compare /tmp/p41-calib
```

Les écrans « Aujourd'hui » sont les captures de l'émulateur (0.4.293, 1080 × 2400 px, 420 dpi, soit 2,625 px par
dp) ; les écrans proposés sont dessinés à leur vraie taille sur ces captures, mesures relevées au pixel (barres de
154,1 à 341,1 dp, texte des pastilles à 13,1 dp, etc.) et contrôlées par `calibrate` / `compare`. Sur les cartes,
tout ce qui ne change pas vient d'une capture : écran = habillage + (1 − opacité) × carte, l'habillage et son
opacité tirés de la capture de référence et de la même vue en mode nuit (carte × 0,40, habillage intact).

Dépendances : Python 3 avec numpy, SciPy et Pillow, un JDK 17 ou plus récent (programme Java lancé sans compilation),
Rust (n'importe quelle version récente, aucune dépendance de crate), Node.js avec Playwright et Chromium pour les PNG.

Les cartes de « Rando Hiver » partent des captures (zooms 14, 11 et 10) ; seules les cartes suisse et italienne de
l'exemple Chamonix – Zermatt, que l'application n'a pas, sont dessinées à partir des altitudes : les serveurs de
cartes (IGN, OpenSnowMap, swisstopo…) n'étaient pas joignables depuis la session de conception. Les bulletins sont des exemples, pas de vrais
bulletins. Attributions : altitudes « Mapzen, AWS Terrain Tiles » ; massifs « EAWS » (CC0) ; frontières
« © contributeurs OpenStreetMap (ODbL) » (la forme de l'application), paquet `@geo-maps/countries-maritime-100m`.
