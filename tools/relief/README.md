# Prototype : soleil, ombre du relief et champ de vision (P41.4, P41.5)

Prototype de conception de la session `p41-relief` (2026-12-08). Il a servi à choisir les calculs décrits dans
`docs/specs/relief-soleil-vue.md` et à mesurer leur précision et leur coût. **Ce n'est pas du code de
l'application** : rien ici n'est compilé par Gradle ni livré dans l'APK.

| Fichier | Rôle |
|---|---|
| `sun.py` | Position du soleil à tout instant (élévation, azimut, réfraction) et heures du jour (lever, coucher, crépuscules, heure dorée, heure bleue) : l'algorithme NOAA de la brique `astro-soleil-lune` de la Library, étendu. Écrit pour être porté tel quel en Kotlin. |
| `dem.py` | Lecture des tuiles d'altitude Terrarium (plusieurs zooms), interpolation bilinéaire, chute apparente due à la courbure de la Terre et à la réfraction. |
| `horizon.py` | Horizon d'un point par rayons (pas de 0,5°, bandes de distance : z13 jusqu'à 2,5 km, puis z12, z11, z10, z9 jusqu'à 60 km) et heures de soleil direct derrière les crêtes. |
| `shadow.py` | Ombre portée du relief pour une direction du soleil : balayage sur une grille tournée (référence : lancer de rayons par pixel). |
| `view.py` | Champ de vision (rayons, bandes de distance, premier hectomètre au mètre, œil sur l'altitude connue quand elle dépasse le relief) et ligne de vue, partagés par les aperçus et les tests ; les règles du voisinage de l'œil mesurées et non retenues (nœuds de la grille, une maille ignorée, sol plus bas que l'œil ignoré) y sont en option. |
| `test_view.py` | Test du champ de vision et de la ligne de vue : orientation sur un relief de synthèse (un mur dans six directions), tuiles d'altitude (sommets connus), même verdict des deux calculs sur des points tirés au hasard ; partie 4, le sommet arrondi : chaque règle près de l'œil depuis le haut du relief au Brévent (part visible, Chamonix vu ou non, accord avec la ligne de vue, temps), puis le waypoint du Brévent à 2 525 m doit voir Chamonix. Code de sortie 1 en cas d'échec. |
| `near_field.py` | Les mêmes règles et l'altitude connue contre un relief plus fin : autour d'Innsbruck (relief à 10 m), une copie lissée comme le SRTM (10, 20 ou 30 m) comparée au relief fin depuis 9 sommets et 20 points tirés au hasard ; puis un point de crête d'où le relief fin ne voit pas la vieille ville. Télécharge lui-même ses tuiles (≈ 19 Mo). |
| `make_previews.py`, `shoot.js`, `jpeg444.py` | Fonds de carte et chiffres des aperçus (`docs/previews/p41-relief/carte/`), puis leurs images (Playwright, 412 px CSS à l'échelle 2 ; PNG, et pour celles posées sur une capture JPEG sans sous-échantillonnage de la couleur, 4:4:4, par `jpeg444.py` : en 4:2:0, la couleur des traits fins débordait sur leurs voisins). Un écran absent de la page est nommé et sauté. |
| `slope_layers.py`, `colour.py` | Question 9 : l'ombre, l'orange et le visible sur une couche de pentes, posés sur des captures de l'application entières, sur OpenStreetMap (IGN Pentes à 100 % et à 30 %, recalées sur le relief ; ce que la couche couvre, lu entre les captures avec et sans elle) ; mesure les trois variantes (b retenue ; a et c, non retenues) et l'écart de couleur qu'elles font, sur les plages, leurs bords et la carte sous l'orange (CIEDE2000, vérifié sur les paires de Sharma) ; dessine les fonds de l'état actuel et de b, et écrit `pentes.js` (mesures, géométrie de l'écran) et `boutons.png` (la colonne ⇄ + −, relevée par la page au-dessus du panneau). Captures : ci-dessous. |
| `bench/` | Les mêmes calculs en Rust, sans dépendance, pour le coût (le langage du moteur natif, ADR-119) ; à la fin, les règles près de l'œil et l'altitude connue, à 5 km, mesurées tour à tour. |
| `jbench/Bench.java` | Les mêmes calculs sur la JVM, pour approcher le coût du repli Kotlin. |
| `validate_sun.py`, `validate_library.py` | Comparaison avec l'algorithme SPA du NREL (bibliothèque `pvlib`). |
| `run_horizon.py`, `run_shadow.py`, `measure_multires.py` | Les mesures reprises dans la spécification. |
| `fetch_dem.py`, `export_grid.py` | Téléchargement des tuiles Terrarium (données ouvertes AWS) et export d'une grille pour les bancs d'essai. |

## Lancer

Aucune tuile d'altitude n'est dans le dépôt : `fetch_dem.py` les télécharge (≈ 22 Mo pour la zone d'essai de
Chamonix, lieu public choisi pour son relief) depuis `s3.amazonaws.com/elevation-tiles-prod/terrarium`.

```bash
python3 -m venv venv && venv/bin/pip install numpy pillow pvlib pandas scipy
venv/bin/python -I tools/relief/fetch_dem.py 45.9237 6.8694 cache/cham 13:4 12:2 11:2 10:2 9:1
venv/bin/python -I tools/relief/validate_sun.py tools/relief
venv/bin/python -I tools/relief/run_horizon.py tools/relief cache/cham hor.npy
venv/bin/python -I tools/relief/run_shadow.py tools/relief cache/cham
venv/bin/python -I tools/relief/measure_multires.py cache/cham
venv/bin/python -I tools/relief/export_grid.py tools/relief cache/cham 45.9237 6.8694 768 cham_z13.f32
cargo run --release --manifest-path tools/relief/bench/Cargo.toml -- cham_z13.f32 1536 13.2927
java tools/relief/jbench/Bench.java cham_z13.f32 1536 13.2927
venv/bin/python -I tools/relief/test_view.py cache/cham
venv/bin/python -I tools/relief/near_field.py cache/ibk 20 10 30
venv/bin/python -I tools/relief/make_previews.py cache/cham docs/previews/p41-relief/carte
# cap/ : les captures sur OpenStreetMap, IGN Pentes à 100 %, masquée et à 30 % (ci-dessous)
mkdir -p cap && for f in osm-z14-ign-pentes-100 osm-z14-sans-ign-pentes osm-z14-ign-pentes-30; do git show 4fde72b:docs/previews/p41-captures/$f.jpg > cap/$f.jpg; done
venv/bin/python -I tools/relief/slope_layers.py cap/osm-z14-ign-pentes-100.jpg cache/cham docs/previews/p41-relief/carte cap/osm-z14-sans-ign-pentes.jpg cap/osm-z14-ign-pentes-30.jpg
PYTHON=venv/bin/python node tools/relief/shoot.js docs/previews/p41-relief
```

**Captures de la question 9.** Depuis le 2026-12-09 : `osm-z14-ign-pentes-100.jpg`, `osm-z14-ign-pentes-30.jpg` et
`osm-z14-sans-ign-pentes.jpg` de `docs/previews/p41-captures/` (branche `conception/groupes-hierarchiques`, commit
4fde72b), « Rando Hiver » au-dessus du Tour avec OpenStreetMap à la place du SCAN 25, même cadrage et même écran que les
précédentes (boîtes, boutons et repères au même pixel). Celles du 2026-12-08 (`rando-hiver-z14-*.jpg`) montraient le
SCAN 25 de l'IGN sous la couche : elles sont sorties du dépôt (règle 11 de `docs/plan-propositions-2026-12.md` § 2), et
aucune image ne doit plus en être tirée. `slope_layers.py` écrit les fonds de l'état actuel et de b (`carte/pentes.jpg`,
`pentes-soleil-b.jpg`, `pentes-vue-b.jpg`, `pentes30.jpg`, `pentes30-soleil-b.jpg`), `boutons.png` et `pentes.js` ; il
mesure aussi a et c, non retenues, sans les dessiner. `shoot.js` rend les aperçus que la page montre (16, 18, 21, 23 et
25) ; les mesures de la spécification (§ 10) viennent de ces captures.

**Images 26 à 32 (questions 10 et 11, « Enregistrer une zone »).** `zone_tiles.py` compte les tuiles d'altitude d'une
zone comme `TilePlanner.count` : celles d'« Altitudes (pour IGN Pentes) » (zooms 1 à 13 sur la zone), celles de l'outil
(zooms 9 à 13 sur la zone et ses marges), les communes et leur union ; sans argument, sur la zone de la session
« sortie » (36, 90, 28 et 98), avec les totaux du panneau en Mo de 10^6 octets, comme l'application : aujourd'hui (545
tuiles, 10,9 Mo), l'image 07d de la session « sortie » (635, 22,3 Mo), puis avec P41.4.6, la tuile d'altitude à
124 Kio, sans la ligne de l'outil (545, 14,8 Mo) et avec elle (607, 22,6 Mo), et ce qui sépare 07d de la question 10
(+3,85 Mo et −3,56 Mo). Avec `--draw`, le tirage de la spécification (§ 9) : 400 zones de 10 × 10 km et 400 points
pris au hasard dans les Alpes (graines 1 et 2). Les images sont des rendus du vrai panneau par le test de la session
« sortie » (`OutingSceneRenderTest`, Robolectric, 411 × 914 dp), sur sa carte dessinée (lieux inventés), dans une
copie de travail de sa branche au commit d3ae078 : `zone/apply.py` y met les tests de `zone/panel_renders.kt` et trois
retouches, jamais poussées (l'étiquette d'un cadre qui dit « MODIFIÉE », se place à côté ou au-dessus, et le trait de
1,5 dp autour de mots ; le libellé d'une ligne d'altitudes sur deux lignes, variante 10 b ; le résumé de « Cartes » qui
coupe d'abord les noms des cartes, image 32). Refaits depuis une copie neuve, les sept rendus sont identiques à
l'octet ; le rendu de 27 l'est aussi à l'image 07c de la session « sortie ».

```bash
python3 -I tools/relief/zone_tiles.py
python3 -I tools/relief/zone_tiles.py --draw
git fetch origin claude/gifted-bell-dgm6e5 && git worktree add --detach ../sortie d3ae078
python3 -I tools/relief/zone/apply.py ../sortie
(cd ../sortie && python3 -I tools/sortie/scenes.py ../zone && node tools/sortie/rasterise.cjs ../zone \
  && ./gradlew :app:testDebugUnitTest --tests '*OutingSceneRenderTest.p41*' -Ptoolmap.renders="$(cd .. && pwd)/zone")
venv/bin/python -I -c "import glob, os; from PIL import Image; [Image.open(f).convert('RGB').save('docs/previews/p41-relief/rendus/' + os.path.basename(f)[3:], optimize=True) for f in glob.glob('../zone/r/*-zone-*.png')]"
PYTHON=venv/bin/python node tools/relief/shoot.js docs/previews/p41-relief s26 s27 s28 s29 s30 s31 s32
```

`validate_library.py` prend en premier argument le dossier de `sun.py` (comme les autres) ; il refait le calcul
de la brique de la Library (déclinaison prise à midi) pour mesurer son écart.

Les résultats obtenus le 2026-12-08 (conteneur cloud, Xeon 2,1 GHz, un cœur) sont dans
`docs/specs/relief-soleil-vue.md` § 10 et dans `docs/previews/p41-relief/rapport.md` (§ 3, § 11 et § 12).
