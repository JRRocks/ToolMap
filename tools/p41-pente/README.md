# P41.1 / P41.2 : prototype de pente, d'orientation, de risque et de zone

Prototype de conception, **hors de l'application** (rien ici n'entre dans l'APK ni dans l'empreinte de version) :
il sert la spécification `docs/specs/slope-zone-maps.md` et les aperçus de `docs/previews/p41-pente-zone/`.

| Fichier | Rôle |
|---|---|
| `fetch-dem.sh` | télécharge les tuiles d'altitudes Terrarium des exemples (vallée de Chamonix au zoom 13 et 12, Chamonix–Zermatt au zoom 10) dans `~/.cache/toolmap/terrarium` |
| `fetch-zones.sh` | télécharge les contours : massifs des bulletins (EAWS, CC0) et pays (OpenStreetMap, ODbL) dans `~/.cache/toolmap/zones` |
| `slope_proto.py` | le calcul proposé (numpy) : gradient de Horn 3 × 3, pente et orientation sans trigonométrie par pixel, couleurs du risque, masques de zone ; commandes `stats`, `bench-data`, `images` |
| `preview_images.py` | les couches calculées des aperçus (risque, IGN Pentes reconstituée, réduction) et les fonds dessinés d'après le relief ; `style_osm`, les couleurs du style standard d'OpenStreetMap en aplats, pour la France de l'exemple Chamonix – Zermatt |
| `real_maps.py` | les cartes des aperçus à partir des captures de l'application (`docs/previews/p41-captures/`), **sur des cartes libres seulement** (aucune image ne montre IGN SCAN 25 Touristique depuis le 2026-12-09) : les quinze captures qui le montraient sont retirées de la branche et lues dans l'historique (`git show b60d2b3:…`, gardées dans `~/.cache/toolmap/p41/captures`, `capture_path`), pour leurs mesures et ce qui n'est pas la carte ; habillage de la carte (pastilles, anneau, + − ⇄, barre du bas) découpé avec son opacité exacte grâce à la capture en mode nuit (près d'un bord, seules les parties pleines et le cercle de l'anneau gardent leur propre estimation : un nom sombre de la carte dans une ombre n'est pas un bord ; rapport, § 22) ; l'ombre des trois pastilles est leur profil médian par côté et par distance au bord, mis en commun, presque nul au-delà de 2 px : un nom de la carte entre deux pastilles ne passe plus pour de l'ombre (rapport, § 23) ; le fond des trois pastilles, où l'application laisse voir la carte à 6 % (pleines à 94 %, `InfoChip`), est un aplat de sa couleur médiane, textes et icônes gardés (`Shot.pill_fill` : la carte de la capture de référence n'y reste pas, rapport, § 24) ; `free_layers` sépare les couches libres du favori au zoom 14 (gardées dans `~/.cache/toolmap/p41/free-layers-z14-<empreinte>.npz`, l'empreinte de l'habillage : un habillage changé les refait, rapport, § 23) : SnowBase Map (la capture `rando-hiver-z14-snowbase-toutes-altitudes`, où elle couvre tout), traces et pistes sur le blanc de l'application (là où SnowBase Map est cachée : la carte du dessous, OpenStreetMap, n'a pas de tuiles dans la session), couverture et couleurs d'IGN Pentes (captures sans elle et à 100 %) ; `compose` les remet ensemble à toute opacité d'IGN Pentes et toute limite de SnowBase Map ; `scan_share` vérifie qu'aucun pixel ne garde le SCAN 25 ; les panneaux et la fiche d'aujourd'hui recomposés sur ces cartes (`rc-*.jpg`, `today_shots` ; là où la capture est la référence elle-même, au-dessus d'une feuille, l'habillage de la référence, `Shot.with_map`) ; zoom 11 blanc sous 1610 m ; couche de risque, zones et massifs géoréférencés sur les captures (13,27 m par dp au zoom 14) ; captures aux zooms 11 et 10 et en thème sombre (pastilles, anneau et + − ⇄ de la capture `conditions-zoom-altitude-sombre`, barre du bas de `carte-sombre`) ; pièces des écrans (barre du bas, + − ⇄, clavier, barres des Réglages, barre de gestes, vignettes (celle d'une couche calculée : la couche seule sur le gris clair #E2ECEF que l'application pose sous une vignette (`MaterialTheme.toolMap.tile`, `MapThumbnail`), visible sous un calque transparent), puces et boutons du favori, page du catalogue avec un groupe de plus juste avant « Autres cartes », sous la barre « Fond : OpenStreetMap · 4 calques » (variante B de la question 21 de la session des couches), barres du système sous le voile d'un dialogue : fond de la barre d'état assombri, heure et icônes intactes, poignée claire, mesurées sur `stockage-tout-effacer-confirmation`) ; frontière suisse tracée à la main (Douglas-Peucker, 212 points) pour `12-Q11D` ; écrit dans `docs/previews/p41-pente-zone/ecrans/img/` |
| `preview_screens.py` | les 53 écrans : un HTML de 411 × 914 px CSS (un px par dp) par écran dans `docs/previews/p41-pente-zone/ecrans/`, `ecran.css`, la page `index.html` ; `pack` recompresse les PNG en couleurs vraies (24 bits, sans perte), tous ou ceux qu'on lui nomme : chaque pixel reste celui que Chromium a dessiné (une palette de 256 couleurs perdait des teintes, avec ou sans tramage : anneau, icône GPS, pistes bleues, contours violets, vignettes ; rapport, § 16) ; `calibrate` et `compare` contrôlent les mesures contre les captures ; `check` contrôle les renvois entre écrans, `questions.md`, spec et rapport (images nommées, images sans question, pentes en ° et en %, bulletin d'exemple), la règle des étiquettes (« Aujourd'hui » ou « Proposé » d'abord, puis les choix de chaque question qui nomme l'image, avec leur lettre : derrière « Retenu » et « Non retenu » pour une question à laquelle l'utilisateur a répondu, réponse lue dans `questions.md` sur la ligne « **Réponse (2026-12-09) : X.** », derrière « Recommandé » et « Variante » sinon ; toute autre étiquette définie en gras dans cette règle) et les unités (toute pente en degrés, question 2, réponse b : une pente en pourcents, 9, 47, 58, 70, 84, 100 ou 173 %, n'est permise que sur `02-A-pourcents`, la variante non retenue, qui doit montrer « dès 70 % » ; « 100 % » juste après « Opacité » ne compte pas) et les captures retirées le 2026-12-09 (elles montraient IGN SCAN 25 Touristique) : une légende ou `questions.md` qui en nomme une écrit « retirée le 2026-12-09 » juste après son nom ; les titres et les légendes (et les paragraphes du haut de `index.html`) lient « » et les unités par des espaces insécables, une espace insécable précède un tiret demi-cadratin espacé, « : », « ; », « ? » et « ! », « SCAN 25 » et une multiplication (« × 0,40 ») se tiennent par des espaces insécables, et les plages de nombres et tout mot coupé de traits d'union (nom d'image ou de capture, date, mot composé) sont tenus sur une ligne par un `<span class="tie">` qui ne se coupe pas (`white-space:nowrap`), avec le tiret ordinaire : le Roboto des pages n'a pas de tiret insécable U+2011, que Chromium dessinerait dans une autre police (`tie`, jamais dans les textes du téléphone) ; le chiffre de chaque case pleine d'un niveau est #122027, blanc ou noir, le premier qui y fait 4,5:1 (`digit_colour`, vérifié à la construction des cases) |
| `md_icons.py` | les icônes Material utilisées par les écrans (tracés SVG) |
| `capture.js` | les PNG des écrans (Playwright, Chromium, carte de 451 px CSS, échelle 2), tous ou ceux dont le nom contient un filtre ; avec `--phone <échelle>`, le seul téléphone des pages `_calib-…` à l'échelle des captures ; signale dans le titre et la légende de chaque écran un guillemet seul en fin ou en début de ligne, une citation courte (16 caractères au plus) coupée, un % ou un ° seul en début de ligne, une plage de nombres coupée à son tiret, un mot coupé à l'un de ses traits d'union (nom d'image ou de capture, date, mot composé), un tiret demi-cadratin espacé, un « : », « ; », « ? » ou « ! » en début de ligne, « SCAN 25 » ou une multiplication (« × 0,40 ») coupés, puis la même chose dans les titres et les paragraphes de `index.html` (« typography: no problem » sinon) |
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

Les cartes de « Rando Hiver » partent des captures (zooms 14, 11 et 10), sur des cartes libres seulement (règle de
l'utilisateur du 2026-12-09 : aucune image ne montre IGN SCAN 25 Touristique) : SnowBase Map, IGN Pentes, les traces
et les pistes ; là où SnowBase Map s'arrête, du blanc, OpenStreetMap n'étant pas joignable. Seules les cartes suisse
et italienne de l'exemple Chamonix – Zermatt, que l'application n'a pas, sont dessinées à partir des altitudes, avec
OpenStreetMap en France : les serveurs de cartes (IGN, OpenStreetMap, OpenSnowMap, swisstopo…) n'étaient pas
joignables depuis la session de conception. Les bulletins sont des exemples, pas de vrais
bulletins. Attributions : altitudes « Mapzen, AWS Open Data Terrain Tiles » ; massifs « EAWS » (CC0) ; frontières
« © contributeurs OpenStreetMap (ODbL) » (la forme de l'application), paquet `@geo-maps/countries-maritime-100m`.
