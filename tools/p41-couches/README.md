# Prototypes de conception P41.12 et P41.13 (réseau mobile, zones de quiétude)

Scripts de la session de conception `p41-couches` (2026-12-08). Ils ont servi aux mesures de
`docs/previews/p41-couches/rapport.md` (§ 4) et à fabriquer les aperçus de `docs/previews/p41-couches/`. Ce n'est
**pas** du code de l'application : la référence Kotlin et le moteur Rust du mode Calculé (tâches P41.12.3 et P41.12.4
du rapport) les remplaceront. Ils en donnent les constantes de départ (`reseau2.py`, en tête du fichier).

| Fichier | Rôle |
|---|---|
| `dem.py` | Tuiles d'altitude Terrarium (données ouvertes, hébergées par AWS), mosaïque en Web Mercator, cache local |
| `reseau2.py` | Modèle radio du mode Calculé : rayons depuis chaque site, horizon (k = 4/3), diffraction en lame de couteau (UIT-R P.526), Okumura-Hata en terrain dégagé, diagramme de secteur (3GPP), PIRE et seuils par technologie |
| `extract_anfr.py` | Sites d'un rectangle du fichier « observatoire » de l'ANFR : un point par support, systèmes et azimuts par opérateur |
| `fond2.py`, `build_reseau.py` | Fond de relief, puis calque calculé d'un écran du Vercors avec ses trois palettes |
| `build_quietude.py` | Zones de quiétude dessinées pour les aperçus, itinéraire d'exemple (temps de marche DIN 33466 pas à pas, puis zone pondérée comme un polygone BRouter), textes du réseau au point central |
| `make_previews.py`, `index.tpl.html`, `pages.js` | Assemble `docs/previews/p41-couches/index.html` et `assets/`, calcule les poids d'une zone |
| `render.js`, `shrink.py` | Un PNG par téléphone (Playwright, échelle 2), puis réduction à 256 couleurs |
| `calib_cervieres.py`, `calib_fig.py` | Calage du calcul contre la carte de l'ARCEP à Cervières (Hautes-Alpes), images 13 des aperçus |

## Refaire les mesures et les aperçus

Python 3 avec `numpy` et `Pillow` ; Node et Playwright pour les PNG. Lancer Python avec `-I` : les fichiers
téléchargés ne sont que des données. Le dossier de travail est `$P41_WORK` (par défaut `~/.cache/toolmap/p41-couches`),
hors du dépôt ; les tuiles d'altitude vont dans `$DEM_CACHE` (par défaut `~/.cache/toolmap/terrarium`).

1. Fichier de l'ANFR : l'export « observatoire » du 03/12/2026
   (`20261203000000_observatoireod_20261203_data.gouv.csv`), pris sur data.anfr.fr ou sur sa copie publique (rapport,
   source [9]), décompressé (7z).
2. Sites (arguments : sud, nord, ouest, est) :

```bash
mkdir -p "${P41_WORK:-$HOME/.cache/toolmap/p41-couches}/data"
```

```bash
python3 -I tools/p41-couches/extract_anfr.py <fichier.csv> "${P41_WORK:-$HOME/.cache/toolmap/p41-couches}/data/anfr-vercors.json" 44.35 45.25 5.05 6.05
```

```bash
python3 -I tools/p41-couches/extract_anfr.py <fichier.csv> "${P41_WORK:-$HOME/.cache/toolmap/p41-couches}/data/anfr-cervieres.json" 44.47 45.22 6.23 7.29
```

3. Calque calculé d'un écran du Vercors (≈ 1 min ; la première fois, ≈ 14 Mo de tuiles d'altitude téléchargées) :

```bash
python3 -I tools/p41-couches/build_reseau.py "${P41_WORK:-$HOME/.cache/toolmap/p41-couches}/out-vercors" "${P41_WORK:-$HOME/.cache/toolmap/p41-couches}/data/anfr-vercors.json" 5.53 44.875
```

4. Calage de Cervières (≈ 3 min) : copier `analysed_area.geojson` et `no_network.geojson` du projet tracesblanches
   (`fixtures/data/out/cervieres/coverage/`, rapport, source [15]) dans `$P41_TB` (par défaut
   `$P41_WORK/tracesblanches-cervieres`), puis :

```bash
python3 -I tools/p41-couches/calib_cervieres.py "${P41_WORK:-$HOME/.cache/toolmap/p41-couches}/calib"
```

```bash
python3 -I tools/p41-couches/calib_fig.py "${P41_WORK:-$HOME/.cache/toolmap/p41-couches}/calib"
```

5. Aperçus. Les rendus « Aujourd'hui » viennent des tests de rendu de l'application (Robolectric) :

```bash
./gradlew :app:testDebugUnitTest --tests '*MapsPanelRenderTest*' --tests '*OfflineRenderTest*' --tests '*AvailableMapsRenderTest*' -Ptoolmap.renders=<dossier>
```

   Ceux qui servent sont déjà dans `docs/previews/p41-couches/assets/00-actuel-*.png` (`make_previews.py` y range
   tout fichier `img/00-actuel-*.png`). Puis :

```bash
python3 -I tools/p41-couches/build_quietude.py
```

```bash
python3 -I tools/p41-couches/make_previews.py
```

```bash
node tools/p41-couches/render.js docs/previews/p41-couches/index.html docs/previews/p41-couches/img
```

```bash
python3 -I tools/p41-couches/shrink.py docs/previews/p41-couches/img
```

Les noms de lieux et les sites d'antennes sont ceux du fichier public de l'ANFR ; les zones de quiétude, l'itinéraire
et les positions de personnes des aperçus sont inventés.
