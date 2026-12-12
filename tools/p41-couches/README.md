# Prototypes de conception P41.12 et P41.13 (réseau mobile, zones de quiétude)

Scripts de la session de conception `p41-couches` (2026-12-08, repris le 2026-12-09 après les contre-essais de la
session principale, rapport § 12 à § 14, puis sur les réponses de l'utilisateur, § 15). Ils ont servi aux mesures de
`docs/previews/p41-couches/rapport.md` (§ 4) et à fabriquer les aperçus de `docs/previews/p41-couches/`. Ce n'est
**pas** du code de l'application : la référence Kotlin et le moteur Rust du mode Calculé (tâches P41.12.3 et P41.12.4
du rapport) les remplaceront. Ils en donnent les constantes de départ (`reseau2.py`, en tête du fichier).

Les aperçus partent des **captures réelles** de l'application (`docs/previews/p41-captures`, émulateur 1080 × 2400 à
420 dpi, version 0.4.293, faites par la session principale) : le réseau est calculé sur la vue de chaque capture, puis
dessiné sous son habillage (boîtes, boutons, barres, feuilles) ; ce qui change à l'écran est dessiné en HTML dans les
pixels de la capture.

| Fichier | Rôle |
|---|---|
| `dem.py` | Tuiles d'altitude Terrarium (données ouvertes, hébergées par AWS), mosaïque en Web Mercator, cache local |
| `reseau2.py` | Modèle radio du mode Calculé : rayons depuis chaque site, horizon (k = 4/3), diffraction en lame de couteau (UIT-R P.526), Okumura-Hata en terrain dégagé, diagramme de secteur (3GPP), PIRE et seuils par technologie |
| `extract_anfr.py` | Sites d'un rectangle du fichier « observatoire » de l'ANFR : un point par support, systèmes et azimuts par opérateur |
| `build_captures.py` | Réseau calculé sur la vue d'une capture, géoréférencée par ses boîtes d'échelle et de coordonnées : une grille de scores par opérateur et usage. Vues : `chamonix` (OpenStreetMap au centre de Chamonix : carte, zone, itinéraire, favori « Couverture »), `midi` (fiche du waypoint « Aiguille du Midi »), `letour` (« Rando Hiver » sur OpenStreetMap au zoom 14, au-dessus d'Argentière et du Tour), `alpemenu` (menu du point central à L'Alpe d'Huez, avec l'extrait des antennes de L'Alpe d'Huez) ; `alpe` (fiche d'un waypoint à L'Alpe d'Huez) et `carte42` (OpenStreetMap à Chamonix au 1:42 071) ne sont que géoréférencées ; `sommet` ne sert plus |
| `capgeo.py` | Outils communs : géoréférence d'une capture, lecture des grilles, masques de l'habillage de la carte |
| `terrain_layers.py` | Les deux calques des autres conceptions que le favori « Couverture » réunit avec le réseau et les zones, calculés sur la vue d'une capture aux règles de leurs specs : « Risque d'avalanche » (pentes de 30° et plus aux couleurs des niveaux du bulletin, 78 % sur les versants du bulletin et 30 % ailleurs ; `slope-zone-maps.md` § 5.6) et « Ombre du soleil » (position du soleil, ombre portée du relief, soleil de face ; `relief-soleil-vue.md` § 6) ; relief Terrarium au zoom 13, bulletin d'exemple des aperçus de p41-pente-zone |
| `route_zones.py` | Zones de quiétude **inventées** (sur « Rando Hiver », à Chamonix, à L'Alpe d'Huez), itinéraire d'exemple et son détour sur la carte de `itineraire-vide.jpg`, trace de l'aperçu 12, tracés en pixels sur les captures : coordonnées, longueurs, dénivelés (relief Terrarium), temps de marche DIN 33466, longueur dans chaque zone, distance et cap jusqu'au bord d'une zone (`route.json`) |
| `compose_captures.py` | Fonds des aperçus : le réseau calculé posé sous l'habillage de l'application (boîtes, boutons, leur ombre), en mode « Produit » ; jamais de miroir : là où l'habillage change, la carte vient d'une autre capture du même lieu ; vignettes des calques (le réseau, dont les classes couvrent toute la tuile ; le risque et l'ombre sur le gris #E2ECEF que l'application pose sous chaque vignette) ; carte du favori « Couverture » (réseau, risque d'avalanche ; l'ombre du soleil à part, en PNG transparents `ombre-1300.png` et `ombre-1355.png`, que la page pose au-dessus des zones de quiétude ; le risque d'avalanche seul aussi, en PNG transparent `risque-avalanche.png`, que la page pose au-dessus des zones pour un ordre changé par l'utilisateur, image 19-ordre-change) ; « Rando Hiver » sur OpenStreetMap au Tour ; `figures.json` (valeurs au point central, réseau le plus proche, antennes à l'écran, cadre et poids d'une zone, poids des tuiles de classes, poids de « Calculer ici » par écran (`calc_weight`), soleil, ombre et pentes du favori) |
| `pages_core.py`, `make_pages.py` | Assemblent `docs/previews/p41-couches/index.html` (textes Roboto aux tailles de Material 3, icônes Material Symbols) ; écrivent aussi dans `assets/` la capture « Zone à éviter » de P30 (reprise telle quelle de `docs/previews/p30-itineraires-emulateur.html`) et, si `$P41_CALIB` est donné, les images du calage ; sous chaque image, la ligne de crédits de ce qu'elle montre (rapport § 2.8), sans coupure de ligne après « © » ni entre un nombre et son unité (`nb()`) ; ils ne font que lire les deux morceaux d'interface `ui-fiche-calque.png` et `ui-conditions.png`, qu'aucun script ne produit (plus bas) |
| `render.js`, `shrink.py` | Un PNG par écran (Playwright, échelle 2), puis réduction à 256 couleurs qui garde exactement les couleurs unies de l'interface (cartes, panneaux, pages), celles des légendes (remplissages, fonds, hachures, points, bords des pastilles, aussi sous le voile d'une fiche) et celles des petites marques (points, traits, icônes) ; le reste est tramé sur une palette affinée par k-moyennes, puis comparé au rendu comme l'œil le voit (flou de 1,2 px, blocs de 6 × 6 px) : un bloc trop écarté reçoit la couleur qui lui manque ; s'il l'est encore (la trame a porté une erreur d'une zone à l'autre), ses pixels et ceux de ses voisins prennent la couleur la plus proche, sans trame, là où cela le rapproche du rendu ; `--check` le vérifie |
| `calib_cervieres.py`, `calib_fig.py` | Calage du calcul contre la carte de l'ARCEP à Cervières (Hautes-Alpes), images 13 des aperçus |
| `fond2.py`, `build_reseau.py` | Premiers aperçus (fond de relief et calque calculé d'un écran du Vercors) : gardés pour la mesure du rapport (§ 4.2 : 268 sites, 57 s) |

## Refaire les mesures et les aperçus

Python 3 avec `numpy` et `Pillow` (`matplotlib` en plus pour `fond2.py`) ; Node et Playwright pour les PNG (polices
prises sur fonts.googleapis.com). Lancer Python avec `-I` : les fichiers téléchargés ne sont que des données. Le
dossier de travail est `$P41_WORK` (par défaut `~/.cache/toolmap/p41-couches`), hors du dépôt ; les tuiles d'altitude
vont dans `$DEM_CACHE` (par défaut `~/.cache/toolmap/terrarium`). Les commandes se lancent depuis la racine du dépôt.

```bash
export P41_WORK="${P41_WORK:-$HOME/.cache/toolmap/p41-couches}"
```

```bash
mkdir -p "$P41_WORK/data" "$P41_WORK/captures"
```

1. Fichier de l'ANFR : l'export « observatoire » du 03/12/2026
   (`20261203000000_observatoireod_20261203_data.gouv.csv`), pris sur data.anfr.fr ou sur sa copie publique (rapport,
   source [9]), décompressé (7z). Sites autour des captures (arguments : sud, nord, ouest, est) :

```bash
python3 -I tools/p41-couches/extract_anfr.py <fichier.csv> "$P41_WORK/data/anfr-chamonix.json" 45.55 46.35 6.45 7.40
```

   Et autour de L'Alpe d'Huez, hors du premier rectangle :

```bash
python3 -I tools/p41-couches/extract_anfr.py <fichier.csv> "$P41_WORK/data/anfr-alpe.json" 44.80 45.40 5.70 6.50
```

2. Réseau calculé sur les quatre vues des captures (≈ 20 s, ≈ 5 s, ≈ 60 s et ≈ 18 s de calcul, ≈ 105 s en tout avec
   les tuiles en cache ; la première fois, au plus ≈ 60 Mo de tuiles d'altitude téléchargées, 110, 100, 121 et
   100 tuiles, celles des trois premières se recouvrant en partie) :

```bash
python3 -I tools/p41-couches/build_captures.py "$P41_WORK/data/anfr-chamonix.json" "$P41_WORK/captures" chamonix
```

```bash
python3 -I tools/p41-couches/build_captures.py "$P41_WORK/data/anfr-chamonix.json" "$P41_WORK/captures" midi
```

```bash
python3 -I tools/p41-couches/build_captures.py "$P41_WORK/data/anfr-chamonix.json" "$P41_WORK/captures" letour
```

```bash
python3 -I tools/p41-couches/build_captures.py "$P41_WORK/data/anfr-alpe.json" "$P41_WORK/captures" alpemenu
```

3. Zones inventées et itinéraire, puis fonds des aperçus (écrits dans `docs/previews/p41-couches/assets/` ; ≈ 20 s,
   dont le relief du favori « Couverture », 35 tuiles Terrarium au zoom 13, 4,5 Mo la première fois) :

```bash
python3 -I tools/p41-couches/route_zones.py "$P41_WORK/captures"
```

```bash
python3 -I tools/p41-couches/compose_captures.py "$P41_WORK/captures" "$P41_WORK/data/anfr-chamonix.json"
```

4. Calage de Cervières (≈ 3 min), facultatif : copier `analysed_area.geojson` et `no_network.geojson` du projet
   tracesblanches (`fixtures/data/out/cervieres/coverage/`, rapport, source [15]) dans `$P41_TB` (par défaut
   `$P41_WORK/tracesblanches-cervieres`), puis :

```bash
python3 -I tools/p41-couches/extract_anfr.py <fichier.csv> "$P41_WORK/data/anfr-cervieres.json" 44.47 45.22 6.23 7.29
```

```bash
python3 -I tools/p41-couches/calib_cervieres.py "$P41_WORK/calib"
```

```bash
python3 -I tools/p41-couches/calib_fig.py "$P41_WORK/calib"
```

5. La page, puis un PNG par écran (`P41_CALIB` seulement si l'étape 4 a été faite ; sans lui, les images du calage
   déjà dans `assets/` restent) :

```bash
P41_CALIB="$P41_WORK/calib" python3 -I tools/p41-couches/make_pages.py "$P41_WORK/captures/figures.json" "$P41_WORK/captures/route.json"
```

```bash
node tools/p41-couches/render.js docs/previews/p41-couches/index.html docs/previews/p41-couches/img
```

```bash
python3 -I tools/p41-couches/shrink.py docs/previews/p41-couches/img --check
```

   Un troisième argument de `render.js` (expression régulière, par exemple `"^09-"`) ne refait que les écrans dont
   le nom lui correspond.

   `--check` dit, pour chaque PNG, combien de couleurs sont gardées telles quelles (dont celles des légendes et des
   marques) et combien de leurs pixels ont changé de couleur (0 attendu), combien de couleurs ont été ajoutées pour
   des blocs et l'écart moyen du pire bloc de 6 × 6 px (6 au plus visé). La réduction prend 3 à 7 min pour les 39
   images (de 249 à 387 s mesurés pour 41 images le 2026-12-09, de 219 à 354 s pour 39 le 2026-12-12 ; un cœur ; les
   k-moyennes et les tramages répétés en prennent l'essentiel). Un PNG déjà réduit est laissé tel quel : après un
   rendu partiel, la réduction ne touche que les images tout juste rendues.

Vérifié le 2026-12-09, pour la reprise sur les réponses de l'utilisateur puis pour ses trois contre-essais (rapport
§ 15.1 et § 16 à § 18), et le 2026-12-12, pour la reprise sur ses réponses de la 4e page de choix (§ 20) : relancées
de zéro (tuiles d'altitude en cache), les étapes 2, 3 et 5 redonnent `index.html`, les 16 fichiers d'`assets/`
qu'elles écrivent (15 par `compose_captures.py`, la capture de P30 par `make_pages.py`) et les PNG de `img/` (41, puis
39) à l'octet près ; seul le temps de calcul noté dans les grilles change. Les images du calage (sans `P41_CALIB`) et
les deux morceaux d'interface restent tels quels.

**Deux fichiers d'`assets/` qu'aucun script ne produit** : `ui-fiche-calque.png` (l'habillage d'une fiche de calque)
et `ui-conditions.png` (celui du panneau « Conditions d'affichage », avec les boutons de la carte), posés par la page
sur les fonds composés. Ils ont été découpés à la main le 2026-12-09 (commit `daf5a35`) dans les captures
`fiche-ign-pentes.jpg` et `conditions-zoom-altitude-et-ou.jpg`, retirées depuis de `p41-captures` parce qu'elles
montraient le SCAN 25, la carte rendue transparente ; `make_pages.py` ne fait que les lire. Repris le même jour après
le contre-essai du commit `d006d20` : les coins droits du bouton ⇄, qui gardaient le bleu de la carte, refaits sur le
reflet de ses coins gauches, et, sur 3 px depuis la partie transparente, chaque pixel recoloré d'après l'interface à
l'intérieur (l'ombre de la feuille en noir), alpha inchangé. Les refaire demanderait des captures des mêmes écrans sur
une carte libre.

6. Premiers aperçus du Vercors (mesure du rapport, § 4.2) :

```bash
python3 -I tools/p41-couches/extract_anfr.py <fichier.csv> "$P41_WORK/data/anfr-vercors.json" 44.35 45.25 5.05 6.05
```

```bash
python3 -I tools/p41-couches/build_reseau.py "$P41_WORK/out-vercors" "$P41_WORK/data/anfr-vercors.json" 5.53 44.875
```

Les noms de lieux et les sites d'antennes sont ceux du fichier public de l'ANFR ; les vues sont celles des captures de
l'émulateur (positions simulées : Chamonix, Argentière, L'Alpe d'Huez) ; les zones de quiétude, l'itinéraire et les
membres du groupe des aperçus sont inventés, et le bulletin d'avalanche du favori est l'exemple des aperçus de
p41-pente-zone.
