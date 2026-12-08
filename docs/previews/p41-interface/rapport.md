# Rapport de la session `p41-interface` : mode nuit rouge (A7) et premier lancement guidé (A12)

> Session cloud du 2026-12-08 : P41.16 et P41.17, `docs/plan-propositions-2026-12.md` § 3.8. Branche
> `claude/wonderful-sagan-hkhxqz`, partie de `conception/groupes-hierarchiques` (c28eaa1), `.conception-privee` gardé.
> Conception seule : aucun fichier de l'application n'a changé, ni le journal, le plan, les décisions, `ui-index.md`,
> `CLAUDE.md` ou `version.properties`. Les choix de l'utilisateur sont attendus dans `questions.md` (12 questions).
> Après l'essai sur émulateur de la session principale (sur 28534d3), les aperçus sont refaits sur des captures de
> l'application réelle : corrections défaut par défaut au § 13 ; après le contre-essai de la 2e version (f37b4b7),
> point par point au § 14 ; après celui de la 3e version (e90ef6e, c2e18a3), au § 15.

## 1. Ce qui a été fait

| Fichier | Contenu |
|---|---|
| `nuit-rouge.html` ; `img/q1-*`, `img/q2-*`, `img/q4-*`, `img/q12-*` (18 images) | A7 : la carte en « Mode nuit » à 60 % aujourd'hui, trois rendus de la carte sous le rouge, la trace qui disparaît sans éclaircissement, le menu aujourd'hui en thème sombre et en thème clair, le piège du thème clair sous le rouge, trois façons d'allumer le rouge, Réglages ▸ Affichage actuel et proposé, les barres du téléphone masquées ou non, les textes en rouge éclaircis ou tels quels |
| `accueil.html` ; `img/q6-*`, `img/q11-a.png` (11 images) | A12 : le premier lancement actuel (thème clair et sombre), trois formes d'accueil (trois panneaux sur la carte, en thème sombre et clair ; trois pages ; une page), « Revoir l'accueil » dans « Plus » |
| `img/z11-carte.jpg`, `img/z11-ombres.png`, `img/z11-dessus.png`, `img/q12-textes-a.png`, `img/q12-textes-b.png`, `img/barre-etat.png`, `img/barre-gestes.png` | Pièces faites à partir des captures par des outils de la session, pour les deux pages : la carte de `carte-mode-nuit-60` seule, à pleine luminosité ; l'ombre de + et − ; ce que l'application dessine par-dessus (boîtes, anneau et flèche, + −, barre) ; les textes et icônes du menu de `menu-mode-nuit-sombre` reposés aux couleurs exactes, éclaircis (12 a) ou du thème (12 b) ; l'heure et les icônes du téléphone ; le trait du bas |
| `img/rendu-menu-clair.png`, `rendu-menu-sombre.png`, `rendu-reglages-affichage-sombre.png` | Rendus du code de la 0.4.293 : tests `MainMenuRenderTest` et `SettingsRenderTest` du dépôt, lancés avec `-Ptoolmap.renders=<dossier>` ; 360 dp de large, sans carte, « Mode nuit » éteint. Gardés pour mémoire : les captures font foi |
| `questions.md` | 12 questions (1 à 5 et 12 : A7 ; 6 à 11 : A12), dont la réponse à « auto suppressions du tuto poir garder de la place » (question 10, place mesurée) |
| `docs/specs/red-night-mode.md` | Spec A7 : la transformation, les solutions T1 à T4, les fenêtres à filtrer, les limites, la carte et les traces sous le rouge, la luminosité, l'allumage et la sortie, le thème clair, les réglages, les textes, les contrastes des textes en rouge, les tâches P41.16.1 à P41.16.7, 4 décisions proposées |
| `docs/specs/first-launch.md` | Spec A12 : la forme, les trois étapes, les cartes par pays, les autorisations, la zone autour de soi et la limite des serveurs communautaires, qui voit l'accueil, l'auto-suppression, les tâches P41.17.1 à P41.17.6, 4 décisions proposées, un constat sur « Enregistrer une zone » |

Commits : 58976f5 (aperçus A7), bd91ef3 (aperçus A12), 44426b1 (specs et questions), 6c25f9d (corrections après
contrôle, § 5), 28534d3 (rapport) ; puis, après l'essai sur émulateur : a4bbfb6 (aperçus refaits sur les captures),
308b086 (specs, questions, rapport), f37b4b7 (captures copiées de la branche de base) ; après le contre-essai de
f37b4b7 : e90ef6e (images et pages) et c2e18a3 (specs, questions, rapport ; 12 a et 12 b échangés pour que la
réponse conseillée soit la première) ; après le contre-essai de c2e18a3 : celui de ce rapport (images, pages, specs,
questions, rapport : § 15).

Comment les aperçus sont faits :

- chaque écran part d'une **capture de l'application réelle**, prise par la session principale : 0.4.293 sur
  l'émulateur, 1080 × 2400 px à 420 dpi, soit 411 × 914 dp, à Chamonix (lieu public) ou au centre de la France par
  défaut (46.50000, 2.50000), selon la capture (liste au § 13, point 15) ; fichiers `docs/previews/p41-captures/` de la
  branche `conception/groupes-hierarchiques`. Dans les pages, 1 dp = 1 px CSS ;
- ce qui change est posé sur la capture : bandes de la capture déplacées, textes nouveaux posés sur leur ligne de base
  (Roboto, tailles de Material 3, espacement des lettres mesuré sur les captures), panneaux dessinés avec les mesures du
  code (`SaveAreaPanel`, `PanelBand`, couleurs de `Theme.kt`), contrôlés sur la capture d'« Enregistrer une zone » ;
- la carte pleine (`q1-b`, `q1-c`, `q6-a-3`) se pose en trois couches tirées de `carte-mode-nuit-60` (OpenStreetMap au
  zoom 11, assombrie à 60 %) : `img/z11-carte.jpg`, la carte seule (capture × 2,5, l'inverse de ce que fait
  l'application, l'ombre des boutons divisée, et sous chaque élément et 1 dp autour la carte rebouchée à partir de ses
  voisines, sauf dans le trou de l'anneau, où l'application laisse voir la carte : celle de la capture y est gardée,
  jusqu'à 1 px du bord) ; `img/z11-ombres.png`, l'ombre de + et −, mesurée sur `premier-lancement-sombre` où ces boutons
  sont posés sur la mer ; `img/z11-dessus.png`, ce que l'application dessine, bords tirés des formes mesurées (cercles,
  pilules, bord de la barre) et de la couleur de chaque élément. Rien de la carte assombrie ne reste dans les bords : la
  carte peut s'inverser (`q1-b`) sans liseré. Recomposée assombrie, la pile redonne la capture à 0,6 près en moyenne
  (sur 255). La flèche blanche au centre est celle de la capture ;
- `q12-a` et `q12-b` partent de `menu-mode-nuit-sombre` avec, par-dessus, ses textes et ses icônes reposés par un
  outil de la session (`img/q12-textes-a.png`, `img/q12-textes-b.png` : 2 px par dp, opaques seulement autour d'eux).
  Chaque texte ou icône est pris dans une zone, sur son fond uni (menu, bandeau, tuile, boîte), avec la couleur que lui
  donne le code (`MenuRow` : titre et icône `onSurface`, deuxième ligne et chevron `onSurfaceVariant` ; `PanelBand` :
  version `onShellVariant` ; `ActionTile` : `onTile` ; `InfoChip` : valeur `onSurface`, `chipText` `onSurfaceVariant`).
  Chaque pixel de la capture y vaut « fond + a × (encre − fond) » : a est sa projection sur l'encre, bornée à 0..1 (les
  débords du JPEG partent), moyennée à 2 px par dp ; il devient « fond + a × (nouvelle encre − fond) ». 12 b : les
  encres du thème ; 12 a : blanc pour les titres, les icônes et les tuiles, #F2F2F2 pour les deuxièmes lignes.
  Turquoise, interrupteurs, filets, barre et carte sont ceux de la capture ;
- **seule la trace d'exemple de `q1-*` est inventée** (Chamonix, Plan de l'Aiguille, Montenvers), dessinée comme
  `TrackOverlay` dessine une trace : trait de 4 dp #E53935 sur une bordure blanche de 7 dp à 55 % ;
- le rouge est la matrice exacte de la spec, appliquée en sRGB par `feColorMatrix` ; ce que dessine le téléphone
  (heure, icônes, trait du bas) est posé hors du filtre ;
- PNG : Chromium (Playwright) à 411 px CSS, échelle 2 (822 px de large), chaque section seule, puis palette de 256
  couleurs, sauf `q12-a` et `q12-b`, gardées en couleurs pleines (tous les niveaux de rouge) pour que leurs contrastes
  se mesurent sur les fichiers livrés. Les pages HTML lisent les captures dans `../p41-captures/`, copié tel quel de la
  branche de base sur cette branche
  (`git checkout origin/conception/groupes-hierarchiques -- docs/previews/p41-captures`, comme le dit son README :
  fichiers identiques, donc rien à fusionner) ; les PNG de `img/` se suffisent à eux-mêmes.

## 2. « Auto suppressions du tuto poir garder de la place » : la réponse courte

Un APK installé ne peut pas être modifié par l'application : ce qu'il contient y reste jusqu'à la mise à jour suivante.
Google Play sait installer un module puis le retirer (« your app can request to uninstall features at a later time »,
page Play Feature Delivery, § 3), mais seulement pour une application distribuée par le Play Store ; ToolMap l'est par
GitHub. Mesuré : l'accueil dessiné par le code pèserait 40 à 80 Ko, soit 0,05 à 0,1 % de l'APK de 83,2 Mo, le poids de 2
à 4 tuiles de carte. La place qui compte est celle de la zone hors ligne de l'étape 3 (≈ 34 Mo pour 10 km de côté), que
l'utilisateur choisit et voit avant de l'enregistrer. Proposé (question 10 a) : un accueil sans image ni téléchargement,
qui ne laisse qu'une case « accueil vu » dans les réglages : il n'y a rien à supprimer.

## 3. Sources consultées

Code de la base (0.4.293) :

- mode nuit : `core/src/main/kotlin/fr/toolmap/core/settings/AppSettings.kt` (`MapDisplaySettings`, ligne 148,
  `nightPercent`, `darkening`), `core/src/main/kotlin/fr/toolmap/core/layers/StackToStyle.kt`,
  `app/src/main/kotlin/fr/toolmap/map/MainMenu.kt`, `app/src/main/kotlin/fr/toolmap/settings/SettingsEntries.kt`,
  `app/src/main/res/values/strings.xml` (`settings_gloves_hint`, `settings_night_intensity`, `menu_night_mode_sub`,
  `menu_night_mode_sub_off`) ;
- carte : `app/src/main/kotlin/fr/toolmap/map/MapViewLifecycle.kt:21` (`MapView(context)`, donc SurfaceView),
  `map/MapController.kt:187` (logo et attribution de MapLibre masqués), `map/TrackOverlay.kt` (`CASING_LAYER`),
  `core/src/main/kotlin/fr/toolmap/core/track/TrackModel.kt:85` (`PathStyle.DEFAULT_COLOR` = #E53935) ;
- fenêtres : `app/src/main/kotlin/fr/toolmap/ui/theme/Controls.kt:191` et `:218`, `share/ShareScreen.kt:1545`,
  `map/MapOverlays.kt:245`, `share/QrScanner.kt:43`, `map/PointApps.kt:55`, les 4 écrans de `operation/` ; couleurs :
  `ui/theme/Theme.kt` ;
- premier lancement : `core/src/main/kotlin/fr/toolmap/core/state/WorkState.kt`,
  `core/src/main/kotlin/fr/toolmap/core/layers/Workspace.kt` (`Workspaces.randoEte`, `randoHiver`),
  `core/src/main/resources/builtin-sources.aqx` et `online-catalog.aqx`, `data/src/main/kotlin/fr/toolmap/data/settings/SettingsStore.kt` ;
- autorisations : `app/src/main/kotlin/fr/toolmap/map/MapScreen.kt` (`withLocationPermission`, ligne 981),
  `ui/NotificationAsk.kt`, `download/DownloadScreen.kt`, `share/ShareAlerts.kt` ;
- zone : `app/src/main/kotlin/fr/toolmap/maps/MapsViewModel.kt` (`areaRows`), `maps/SaveAreaPanel.kt`
  (`SaveAreaPanel`, `SaveAreaOverlay`), `core/src/main/kotlin/fr/toolmap/core/maps/SaveArea.kt` (`ZoneStrips`, ligne
  104), `core/src/main/kotlin/fr/toolmap/core/tiles/TilePlanner.kt:342` (`DEFAULT_TILE_BYTES`),
  `download/ZoneEstimator.kt`, `data/src/main/kotlin/fr/toolmap/data/download/ZoneDownloader.kt` (`restrictedIn`),
  `BulkPolicy.kt` (1500 tuiles pour openstreetmap.org, openstreetmap.fr et opentopomap.org) ;
- panneaux : `app/src/main/kotlin/fr/toolmap/map/PanelParts.kt:78` (`BarPanel`, `PanelBand`).

Captures de l'application réelle (`docs/previews/p41-captures/` de `conception/groupes-hierarchiques`, README) :
`premier-lancement-clair`, `premier-lancement-sombre`, `carte-mode-nuit-60`, `menu`, `menu-mode-nuit-sombre`,
`menu-mode-nuit-clair`, `menu-plus`, `reglages-affichage-sombre`, `enregistrer-une-zone` ; et `waypoint-sur-la-carte`,
arrivée depuis (81fba63), pour l'icône d'un waypoint.

Documents du dépôt : `docs/plan-propositions-2026-12.md` (§ 2, § 3.8, § 4), `CLAUDE.md`, `docs/DECISIONS.md` (ADR-059,
ADR-063, ADR-067, ADR-107, ADR-111, ADR-119, ADR-121, ADR-124), `docs/specs/native-engine.md` § 4.3 ter (coût de la
matrice de couleur du moteur, cité pour T3), `docs/specs/blend-modes.md` § 5, `docs/specs/performance.md` § 4,
`docs/plan-design-2026-10.md`, `docs/specs/ui-index.md` (lu seulement).

MapLibre Android 13.6.1 (`org.maplibre.gl:android-sdk-opengl`, AAR du cache Gradle, lu avec `javap`) :
`MapLibreMapOptions.textureMode(boolean)`, `translucentTextureSurface(boolean)`, constructeur
`MapView(Context, MapLibreMapOptions)`.

Documentation Android (lue le 2026-12-08) :

- [`View.setLayerType(int, Paint)`](https://developer.android.com/reference/android/view/View#setLayerType(int,%20android.graphics.Paint)) :
  le filtre de couleur du `Paint` est appliqué quand la couche est composée ;
- [`TextureView`](https://developer.android.com/reference/android/view/TextureView) : « Unlike SurfaceView, TextureView
  does not create a separate window but behaves as a regular View » ;
- [`WindowManager.LayoutParams.screenBrightness`](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#screenBrightness) :
  moins de 0 = luminosité du téléphone, 0 à 1 = du plus sombre au plus clair ;
- [`Toast`](https://developer.android.com/reference/android/widget/Toast) : depuis Android 11, « text toasts are not
  rendered by the app anymore » ;
- [`PackageInfo.firstInstallTime` et `lastUpdateTime`](https://developer.android.com/reference/android/content/pm/PackageInfo) ;
- [`TelephonyManager.getNetworkCountryIso()` et `getSimCountryIso()`](https://developer.android.com/reference/android/telephony/TelephonyManager) :
  sans autorisation, mais `UnsupportedOperationException` sans `FEATURE_TELEPHONY_RADIO_ACCESS` (ajouté à la spec) ;
- [Play Feature Delivery](https://developer.android.com/guide/playcore/feature-delivery) : modules installés puis retirés
  à la demande, par Google Play seulement.

Ailleurs :

- Library : [INDEX.md](https://github.com/JRRocks/Library/blob/main/INDEX.md),
  [`docs/methodes/android-en-session-cloud.md`](https://github.com/JRRocks/Library/blob/main/docs/methodes/android-en-session-cloud.md),
  [`moteurs/astro-soleil-lune/README.md`](https://github.com/JRRocks/Library/blob/main/moteurs/astro-soleil-lune/README.md) ;
- API des releases GitHub de `JRRocks/ToolMap` (taille de l'APK `android-0.4.292`).

## 4. Mesures

### 4.1 La place en jeu (question 10)

| Mesure | Résultat | Comment |
|---|---|---|
| APK de release 0.4.292 | 83 175 838 octets | API des releases GitHub |
| Code compilé d'écrans comparables | « Partager l'app » 22 360 o ; explication des notifications 16 724 o ; menu principal 60 600 o ; « Enregistrer une zone » 94 756 o ; tout `:app` (2 110 classes) 5 978 008 o | `d8` 36.0.0 `--release --min-api 26` sur les classes de la 0.4.293 (`transformDebugClassesWithAsm`), sans R8 : des majorants |
| Accueil, estimé | ≈ 40 à 80 Ko de code et ≈ 3 Ko de textes | 2 à 4 fois « Partager l'app » ; textes des aperçus |
| Illustrations de 1 080 × 720 px | dessin plat : 16 Ko en WebP q80 (11 Ko en q60, 63 Ko en PNG) ; capture de carte : 174 Ko en WebP q80 (126 Ko en q60, 219 Ko en JPEG, 1 565 Ko en PNG) | images faites pour la mesure (Pillow) |

Si l'APK passe à 35 à 45 Mo (proposition A2, session `p41-mise-a-jour`), l'accueil en représenterait 0,1 à 0,2 % :
toujours négligeable.

### 4.2 La zone de l'accueil (question 8)

Carré centré sur Chamonix (45,92° N, 6,87° E, lieu public, la position de `carte-mode-nuit-60`) ; tuiles de chaque zoom
qui couvrent le carré (formules des tuiles Web Mercator, calcul de cette session) ; « ce que montre Rando été » d'après
`Workspaces.randoEte` (OSM 1–8, OpenTopoMap 9–11, SCAN 25 12–17, OSM 18, photos aériennes dès 19, pentes à tous les
zooms), borné aux zooms 6 à 16. Les comptes s'écrivent sans séparateur des milliers, comme dans l'application.

| Côté | OSM z6–8 | OpenTopoMap z9–11 | SCAN 25 z12–16 | Pentes z6–16 | Total | À 20 Ko la tuile | OSM ou OpenTopoMap seuls, z6–16 | « Enregistrer une zone » actuel, curseur à 16 |
|---|---|---|---|---|---|---|---|---|
| 5 km | 3 | 4 | 242 | 249 | 498 | ≈ 10 Mo | 249 | 1268 tuiles, ≈ 25 Mo |
| **10 km** | 3 | 6 | 840 | 849 | **1698** | **≈ 34 Mo** | 849 | 4268 tuiles, ≈ 85 Mo |
| 20 km | 3 | 6 | 3163 | 3172 | 6344 | ≈ 127 Mo | 3172 : plus que 1500 | 15883 tuiles, ≈ 318 Mo |

20 Ko = `TilePlanner.DEFAULT_TILE_BYTES`, l'estimation de ToolMap tant qu'aucune tuile de la carte n'est stockée : les
vrais poids n'ont pas pu être relevés (serveurs fermés, § 7). Les poids des aperçus sont écrits comme `formatBytes` les
écrit (849 tuiles : « 17,0 Mo » ; 6344 : « 126,9 Mo »).

Limite de 1500 tuiles des serveurs communautaires (`BulkPolicy`) : les tuiles rapetissent vers les pôles, donc un carré
de 10 km d'OpenStreetMap ou d'OpenTopoMap (zooms 6 à 16) fait en moyenne 816 tuiles à 45° N, 970 à 50°, 1216 à 55°,
1538 à 60° et 2016 à 64° (40 positions par latitude) : au-delà d'environ 60° N, 10 km dépasse la limite, d'où la règle
« taille par défaut grisée : la plus grande permise » (`first-launch.md` § 3.4).

### 4.3 Le rouge (A7)

Le piège de la trace : la couleur par défaut #E53935 donne sous la matrice R' = 0,2126 × 229 + 0,7152 × 57 + 0,0722 × 53
= 93 (luminosité 0,37) ; le blanc de la carte assombrie à 60 % donne 255 × 0,40 = 102 (0,40), la forêt autour de
Chamonix ≈ 87. Mesuré sur les aperçus refaits (valeur du rouge sur 255 ; trait : médiane du milieu du trait ; carte :
10e et 90e centiles entre 8 et 12 dp du trait ; palette de 256 couleurs, à 4 près) :

| Aperçu | Trait de la trace | Carte autour |
|---|---|---|
| `q1-piege` : trace actuelle, carte à 60 % | 89 | 76 à 89 : la trace disparaît |
| `q1-a` : trait clair bordé de noir | 253 | 76 à 89 : 2,8 fois plus lumineux (critère de P41.16.4 : 2 fois) |
| `q1-b` : carte en négatif | 252 | 25 à 56 |
| `q1-c` : carte pleine | 90 | 198 à 229 (trait sombre sur fond clair) |
| `q1-actuel` : aujourd'hui | (228, 57, 53) | (82, 90, 72) en médiane |

Aucun vert ni bleu : dans les aperçus en rouge (`q1-a`, `q1-b`, `q1-c`, `q1-piege`, `q2-a`, `q2-piege-clair`, `q4-a`,
`q12-a`, `q12-b`), aucun pixel sous la légende n'a un vert ou un bleu au-dessus de 8 (0 partout, palette comprise),
hors du cadre orange de `q2-a`, posé hors du filtre comme une annotation ; dans `q4-b`, seules les lignes 0 à 18 dp (heure et
icônes) et 900 à 904 dp (trait du bas), dessinées par le téléphone, gardent leurs couleurs, comme voulu. C'est le
contrôle proposé pour les captures de l'émulateur (P41.16.2).

Contrastes des textes en rouge (question 12) : tableau dans `red-night-mode.md` § 3.6, calculé depuis les couleurs de
`Theme.kt` et les fonds mesurés sur les captures. Mesure de contrôle sur les fichiers livrés `q12-a` et `q12-b` (sans
palette) : sur chaque ligne de texte, valeur du rouge au cœur des lettres (99,5e centile dans le cadre de la ligne)
contre le fond (médiane des 30 % les plus sombres), luminance relative et contraste de WCAG. Résultats au § 15 : les
chiffres calculés à 0,01 près.

Ce que le filtre doit couvrir (comptes du 2026-12-08 sur la 0.4.293) : 49 couleurs écrites en dur dans 20 fichiers hors
du thème, 367 dessins vectoriels, 76 `AlertDialog` (37 fichiers) et 27 `DropdownMenu`, presque tous par les enveloppes
de `ui/theme/Controls.kt`, 19 `ModalBottomSheet` dans 17 fichiers (sans enveloppe), 1 `Dialog` et 1 `Popup` nus,
3 `Toast` (dont un seul dans l'usage normal) ; hors des fenêtres de l'application, 8 feuilles de partage
(`Intent.createChooser`) et 13 choix de fichiers du système.

## 5. Constats en passant

- **La carte est une SurfaceView** (`MapView(context)`) : un filtre posé sur les vues ne l'atteint pas ; d'où la
  TextureView pendant le rouge (T1), ou le repli T3.
- **La trace rouge par défaut disparaît sous le rouge** sur une carte assombrie (§ 4.3) : pendant le rouge, trait clair
  sur bordure sombre (P41.16.4).
- **Le mode nuit ne dépend pas du thème** : en thème clair, menus, boîtes et Réglages restent blancs pendant le mode
  nuit (capture `menu-mode-nuit-clair`) ; sous la matrice, ce blanc deviendrait le rouge le plus vif. D'où la règle
  « le rouge impose la palette sombre » (`red-night-mode.md` § 3.8).
- **Des chaînes de l'application ont une espace ordinaire avant « % »** : « Boutons plus grands et texte agrandi de
  20 % » (Mode gants) laisse « % » seul sur sa ligne (capture `reglages-affichage-sombre`) ; « Intensité : %1$d %% »,
  « Carte assombrie à %1$d %% » et « Assombrit la carte à %1$d %% » aussi. Les textes nouveaux prennent l'espace
  insécable (`red-night-mode.md` § 3.9) ; corriger les anciennes est un petit travail à part, à décider.
- **Les écrans du mode « Opération » (P39) contournent les enveloppes du thème** : `operation/OperationScreen.kt`,
  `OperationAdmin.kt`, `OperationLeave.kt` et `OperationEntry.kt` importent `AlertDialog` (12 appels) et `DropdownMenu`
  (1 appel) de Material, pas ceux de `ui/theme` ; ils échappent donc au style « Crête » (P29.10) et échapperaient au
  rouge. Ajouté à P41.16.3.
- **« Enregistrer une zone » ignore les plages d'affichage d'un favori** : avec « Rando été », chaque carte visible part
  de son premier zoom jusqu'au zoom choisi (4268 tuiles au lieu de 1698 pour un carré de 10 km de côté à Chamonix).
  Hors de la demande A12 : à montrer en aperçu et à décider à part (`docs/specs/first-launch.md` § 5).
- **Les réglages n'existent qu'après le premier changement** (fichier JSON de `SettingsStore`) : leur absence ne prouve
  pas une première installation ; d'où `firstInstallTime == lastUpdateTime`.
- **Les barres du téléphone ne sont masquées que sur la carte** (réglages « Masquer la barre d'état » et « … de
  navigation », allumés d'office) : en rouge, l'heure et les icônes des autres écrans garderaient leurs couleurs
  (question 4).

Corrections faites pendant la session, en relisant les sources (commit 6c25f9d et 28534d3) : les aperçus `q4-a` et
`q4-b` laissaient le fond de Réglages hors du filtre (bleu-gris) ; `q2-b` et `q2-c` montraient le rouge choisi sur un
écran qui n'était pas rouge (ils sont maintenant « rouge éteint ») ; la sortie au lever vise le premier lever qui suit
l'allumage (sinon un rouge allumé de jour s'éteindrait aussitôt) ; la précision de la brique solaire (4 à 6 min) fixe le
critère de P41.16.1 ; le compte des `AlertDialog` est 76, pas 80. Corrections après l'essai sur émulateur : § 13.

## 6. Pour l'essai sur l'émulateur (règle du 2026-12-08)

Rien n'est codé : l'APK de la branche est celui de la base. Chaque aperçu part d'une capture ; ce qui en diffère est
dans le cadre orange en pointillés ou dit dans la légende :

| Aperçu | Capture d'origine | Ce qui change |
|---|---|---|
| `q1-actuel` | `carte-mode-nuit-60` | la trace d'exemple, ajoutée |
| `q1-a`, `q1-piege` | `carte-mode-nuit-60` | la trace (claire en 1 a), le filtre rouge |
| `q1-b`, `q1-c` | `carte-mode-nuit-60` | la carte seule à son éclat (`img/z11-carte.jpg`, trou de l'anneau gardé de la capture), en négatif en 1 b ; la trace ; l'ombre de + − et ce que dessine l'application, reposés dessus ; le filtre rouge |
| `q2-actuel`, `q2-actuel-clair` | `menu-mode-nuit-sombre`, `menu-mode-nuit-clair` | rien |
| `q2-piege-clair` | `menu-mode-nuit-clair` | le filtre rouge seul |
| `q2-a` | `menu-mode-nuit-sombre` | le sous-titre (cadre orange), le filtre rouge |
| `q2-a-off`, `q2-b`, `q2-c` | `menu` (thème clair, « Mode nuit » éteint) | la ligne « Mode nuit » ; en 2 b et 2 c, le haut du menu remonté de 28 ou 56 dp |
| `q2-reglages-actuel` | `reglages-affichage-sombre` | rien |
| `q2-reglages`, `q4-a`, `q4-b` | `reglages-affichage-sombre` | le bloc « Mode nuit » (interrupteur allumé découpé dans « Masquer la barre d'état » ; pouce du 2e curseur, au maximum, centré sur le dernier cran du premier, à 385,1 dp), le reste descendu de 194 dp ; en 4 a et 4 b, le filtre rouge et les barres |
| `q12-a` | `menu-mode-nuit-sombre`, textes et icônes reposés éclaircis (`img/q12-textes-a.png`) | les encres des textes et des icônes, le sous-titre, le filtre rouge |
| `q12-b` | `menu-mode-nuit-sombre`, textes et icônes reposés aux couleurs du thème (`img/q12-textes-b.png`) | le sous-titre, le filtre rouge (comme `q2-a`, sans cadre) ; textes et icônes sans les débords du JPEG |
| `q6-actuel`, `q6-actuel-sombre` | `premier-lancement-clair`, `premier-lancement-sombre` | rien |
| `q6-a-1`, `q6-a-1-clair`, `q6-a-2` | `premier-lancement-sombre`, `premier-lancement-clair` | le panneau d'accueil, posé comme celui d'« Enregistrer une zone » (`enregistrer-une-zone`) |
| `q6-a-3` | `carte-mode-nuit-60`, en couches comme `q1-c` | le carré voilé autour, son étiquette au-dessus, le panneau |
| `q6-b-*`, `q6-c` | barres du téléphone de `reglages-affichage-sombre` | pages nouvelles |
| `q11-a` | `menu-plus` | la ligne « Revoir l'accueil » ; « Signaler une erreur » et « Mises à jour » descendues d'une ligne, à la place de « Diagnostic des tuiles » (APK de debug seulement) |

CI de la branche : chaque push relance le run « CI » et annule le précédent ; aucune source de l'application n'a changé.
Runs de 28534d3 : 48087375883, de f37b4b7 : 48126242609, et de c2e18a3 : 48141207292, verts. Le run du dernier
commit tournait encore à l'écriture de ce rapport.

## 7. Ce que je n'ai pas pu vérifier

- **Rien n'a tourné sur un émulateur dans cette session** (pas de KVM dans le conteneur). La session principale a fait
  l'essai sur 28534d3 (§ 13) et vérifié, entre autres, que `firstInstallTime == lastUpdateTime` après une installation
  neuve et que seule `lastUpdateTime` change après une mise à jour.
- **Non vérifiable, à ne pas tenir pour vérifié** (liste de la session principale) :
  - le rouge lui-même : le filtre de couche sur la fenêtre de l'activité et sur celles des boîtes de dialogue, menus et
    feuilles de Compose (documenté par Android, jamais essayé dans ToolMap), MapLibre en TextureView (fluidité, coût,
    défauts éventuels du mode texture, temps de recréation de la carte, ≈ 1 s estimé), la luminosité, la lisibilité de
    nuit, la batterie. Les aperçus en rouge appliquent la matrice à une capture : ils montrent la couleur, pas ce que
    fera le téléphone ;
  - le repère de position par défaut : flèche blanche vue sur l'émulateur, puis plus de repère après un enregistrement,
    non tranché. Les aperçus ne montrent que la flèche de la capture `carte-mode-nuit-60` ;
  - l'icône d'un waypoint sous le rouge : la capture `waypoint-sur-la-carte`, arrivée depuis (81fba63), montre l'icône
    d'aujourd'hui, un disque rouge cerclé de blanc (ce que dit `red-night-mode.md` § 3.5) ; aucun aperçu n'en dessine ;
  - la lecture du pays (réseau simulé de l'émulateur) ;
  - le poids réel des tuiles : les serveurs IGN et OpenTopoMap sont fermés au conteneur ; les poids sont estimés à
    20 Ko la tuile, alors que `ZoneEstimator` prend la taille moyenne des tuiles stockées dès qu'il en a 20
    (`MIN_SAMPLE`) : 17,6 Mo pour 529 tuiles, soit 33 Ko la tuile, dans la capture `enregistrer-une-zone`. Les comptes
    de tuiles viennent d'un calcul de la session (tuiles Web Mercator, zooms 6 à 16), pas d'un outil figé du dépôt ;
  - la largeur des textes sur Android : les aperçus sont rendus par Chromium en Roboto (Google Fonts), aux tailles de
    Material 3. « Carte sombre » n'a qu'environ 4 dp de marge dans son bouton en 2 b ; « Mode gants » agrandit le texte
    de 20 % ;
  - la sortie au lever du soleil (heure et position simulées : P41.16.6) et la place libre réelle (« 5,7 Go libres »
    est un exemple) ;
  - les contrastes à l'écran : ceux du § 3.6 de la spec sont calculés depuis les couleurs du thème et vérifiés sur des
    images ; sur un vrai écran, de nuit, rien n'est mesuré ;
  - la détection de la première installation sur un téléphone (l'émulateur seul l'a montrée), les gestes de l'accueil
    (« Passer », balayage) et les fenêtres d'autorisation du système en français (l'émulateur est en anglais).
- **Ce qui demande le téléphone de l'utilisateur, de nuit** (P41.16.7) : lisibilité du rouge et de la carte assombrie,
  éblouissement, adaptation des yeux, luminosité minimale réelle (écran OLED ou LCD), batterie sur 30 min ; et pour
  A12, une vraie carte SIM (en itinérance, le réseau donne le pays où l'on est : c'est voulu), l'installation par
  « Partager l'app » sur un autre téléphone (P41.17.6).
- **Le gain de R8** : le code est mesuré sans R8 ; les poids donnés sont des majorants.
- **La brique `astro-soleil-lune`** est 🟡 : 13 tests verts contre des éphémérides publiées, à 4 à 6 min près, aucun
  retour terrain.

## 8. Découpage proposé

Détail des contenus : `docs/specs/red-night-mode.md` § 4 et `docs/specs/first-launch.md` § 4. Aucune tâche ne commence
avant le « oui » de l'utilisateur sur les aperçus.

| Tâche | Contenu | Critères d'acceptation | Attend |
|---|---|---|---|
| P41.16.1 | `:core` : réglages (`nightKind`, `redBrightness`, `redOffAtSunrise`, `redSince`), matrice rouge, règle des traces en rouge, « un lever a-t-il eu lieu depuis l'allumage ? » (brique `astro-soleil-lune`) | Tests JVM verts ; un ancien fichier de réglages se relit ; lever et coucher à 6 min près des éphémérides publiées sur 3 cas (45° N au solstice d'été et à l'équinoxe, nuit polaire à 70° N en décembre) | questions 2, 3, 5 |
| P41.16.2 | `:app` : filtre de la fenêtre de l'activité, `MapView` en TextureView pendant le rouge (recréée, caméra et style gardés), palette sombre imposée pendant le rouge, luminosité de la fenêtre, barres masquées | Captures de l'émulateur en rouge, en thème sombre puis clair : aucun pixel de l'application avec un vert ou un bleu au-dessus de 8, les mêmes menus sombres dans les deux thèmes ; 20 allers-retours sans plantage ni carte vide ; `smoke.sh` vert | questions 4, 5 |
| P41.16.3 | Fenêtres secondaires : `AlertDialog`, `DropdownMenu` (dont les 4 écrans du mode « Opération »), enveloppe des `ModalBottomSheet` (17 fichiers), `Dialog`, `Popup`, aperçu de l'appareil photo, `Toast` de `PointApps` | Captures d'une boîte de dialogue, d'un menu et d'une feuille en rouge (même contrôle) ; test qui refuse une fenêtre de Compose appelée hors des enveloppes de `ui/theme` | — |
| P41.16.4 | Traces éclaircies pendant le rouge, rendu de la carte choisi | Capture : trait de la trace au moins 2 fois plus lumineux que la carte qui l'entoure | question 1 |
| P41.16.5 | Menu et Réglages ▸ Affichage, aide du mode, espaces insécables des textes nouveaux, `ui-index.md` | Captures de l'émulateur à côté des aperçus validés ; aucun « % » ni « : » seul en début de ligne | questions 2, 3, 5 |
| P41.16.6 | Sortie au lever du soleil | Tests à horloge simulée : allumé à 22 h, éteint au lever du lendemain ; allumé à 10 h, encore allumé à 18 h ; nuit polaire, toujours allumé ; sur l'émulateur (position et heure simulées), le rouge s'éteint au lever | question 3 |
| P41.16.7 | Mesures : images par seconde avec et sans rouge (émulateur, `tools/perf`), puis essai de nuit sur le téléphone | Écarts consignés au journal ; si la TextureView coûte trop (seuil à fixer avec l'utilisateur), passage à T3 par un nouvel ADR | — |
| P41.17.1 | `:core` : `RecommendedMaps`, choix du pays (réseau, SIM, langue), plan « ce que montre le favori » (zooms 6 à 16), drapeau `welcomeSeen` | Tests JVM : France → « Rando été », Suisse → swisstopo, pays inconnu → OpenTopoMap ; « Rando été » sur 10 km de côté au centre de Chamonix = 1698 tuiles, OpenStreetMap seul sur 20 km = 3172 tuiles, au-delà de la limite ; un ancien fichier de réglages se relit | questions 8, 9 |
| P41.17.2 | `:app` : l'accueil dans la forme choisie, étape 1 (pays lu sur le téléphone), « Passer », Retour, glissement | Montré après une première installation, pas après une mise à jour (test Robolectric) ; appareil sans téléphonie : pays de la langue, aucune exception ; « Passer » ferme tout depuis chaque étape ; captures à côté des aperçus validés | questions 6, 9, 10 |
| P41.17.3 | Étape 2 : les demandes d'autorisation existantes, états « Accordée » et « Réglages », Notifications cachée avant Android 13 | Sur l'émulateur (API 34) : chaque bouton ouvre la fenêtre du système, l'état suit au retour | question 7 |
| P41.17.4 | Étape 3 : carte sur la position, carré, tailles (grisées au-delà de la limite d'un serveur communautaire), estimation, téléchargement existant, cas sans position | Travail de téléchargement créé avec le plan attendu (test) ; taille au-delà de la limite grisée avec sa raison (test) ; sur l'émulateur, une zone de 1 km se télécharge et s'affiche hors ligne | question 8 |
| P41.17.5 | « Revoir l'accueil » dans « Plus », `ui-index.md`, Nouveautés | Capture à côté de l'aperçu validé | question 11 |
| P41.17.6 | Essai par l'utilisateur : installation par « Partager l'app » sur un autre téléphone | Consigné au journal | — |

Ordre conseillé : P41.16.1, P41.16.2, puis tout de suite la mesure sur l'émulateur de P41.16.7 (le risque de T1 est la
TextureView : mieux vaut le savoir avant de faire le reste), P41.16.3 à P41.16.6, l'essai de nuit en dernier. Pour A12 :
P41.17.1 à P41.17.6 dans l'ordre. Effort estimé : 2 à 3 sessions pour A7 (« petit » dans la proposition : un peu plus, à
cause de la TextureView et des 17 feuilles à envelopper), 2 à 3 sessions pour A12.

## 9. Décisions d'architecture proposées (sans numéro)

1. Le rouge est un filtre de couleur posé sur toutes les fenêtres de l'application, et MapLibre passe en TextureView
   pendant le rouge seulement (T1), plutôt qu'un thème et des tuiles recolorées (T2). Repli prévu : T3 (tuiles recolorées
   par le moteur natif), par un nouvel ADR si la mesure de P41.16.7 le demande.
2. Les fenêtres de Compose (`AlertDialog`, `DropdownMenu`, `ModalBottomSheet`, `Dialog`, `Popup`) ne s'appellent plus
   que par des enveloppes de `ui/theme` ; un test le vérifie.
3. Pendant le rouge, les traces sont dessinées en trait clair sur bordure sombre ; leur couleur ne se lit plus.
4. Pendant le rouge, l'application prend la palette sombre, quel que soit le thème choisi.
5. L'accueil est dessiné par le code (Compose, icônes de l'application, vraie carte), sans image ni contenu
   téléchargé ; seul un drapeau `welcomeSeen` reste dans les réglages.
6. L'accueil n'est montré qu'après une première installation (`firstInstallTime == lastUpdateTime`), jamais après une
   mise à jour.
7. Les cartes conseillées viennent d'une table par pays dans `:core` ; le pays se lit sans autorisation (réseau mobile,
   SIM, langue), en testant d'abord les fonctions de téléphonie de l'appareil.
8. La zone de l'accueil enregistre ce que montre la carte choisie à chaque zoom (plages d'affichage du favori), zooms 6
   à 16.

## 10. Avec les autres sessions P41

- **Le calcul du soleil** sert à trois tâches : la sortie du rouge (P41.16.6), l'ombre du relief (P41.4, session
  `p41-relief`, qui doit l'étendre à la hauteur et l'azimut) et l'heure de la nuit (P41.6, session `p41-sortie`). Une
  seule copie de `astro-soleil-lune` dans `:core`, apportée par la première tâche codée et reprise par les autres.
- **`p41-pente-zone` (N2)** : si les contours des pays entrent dans ToolMap, la question 9 b (pays de la position)
  devient possible sans réseau ; et « Enregistrer une zone », qui ignore déjà les plages d'affichage (§ 5), ignorerait
  aussi les conditions de zone et de saison.
- **`p41-mise-a-jour`** : A2 (APK plus léger, R8) réduit encore la part de l'accueil (§ 4.1) ; A1 récrit les
  « Nouveautés », à côté desquelles la question 11 place « Revoir l'accueil » ; A14 remet `ui-index.md` à jour :
  P41.16.5 et P41.17.5 le complètent après lui.

## 11. Domaines réseau

- Fermés : `data.geopf.fr` (tuiles IGN) et `a.tile.opentopomap.org`, refusés par le proxy (403) ; `repo1.maven.org` a
  répondu 429 pour `android-all-instrumented` de Robolectric, contourné par
  `maven-central.storage-download.googleapis.com` (méthode de la Library) ; `gh api` vers `JRRocks/Library` est refusé
  (hors du périmètre de la session), lu par `raw.githubusercontent.com`.
- Ouverts : `github.com` (API, et `git fetch` des captures de la branche de base), `raw.githubusercontent.com`,
  `developer.android.com`, `fonts.googleapis.com` (police Roboto des aperçus).

## 12. Briques de la Library

- **`android-en-session-cloud`** (méthode, § 2) : le 429 de Maven Central sur `android-all-instrumented` se contourne en
  préchargeant le fichier depuis le miroir de Google. Cela a débloqué les tests de rendu Robolectric du dépôt, donc les
  rendus du code `img/rendu-*`.
- **`astro-soleil-lune`** (🟡) : retenue pour la sortie au lever (P41.16.6), pas encore reprise. Elle a donné l'API
  (`SolarCalculator.calculate(date, latitude, longitude, zone)`, drapeaux de jour et de nuit polaires), sa précision
  vérifiée (4 à 6 min, qui fixe le critère de P41.16.1) et la marche à suivre (copier `SolarCalculator` et `SunTimes`
  avec leurs tests, package renommé).
- **`captures-compose-robolectric`** (méthode) : non lue ; le dépôt a déjà ses propres tests de rendu, utilisés tels
  quels.
- Rien dans la Library pour un écran d'accueil, les autorisations expliquées ou un filtre de couleur.

## 13. Corrections après l'essai sur émulateur

Essai de la session principale sur 28534d3 (APK de debug 0.4.293 de la CI, émulateur Android 16 à 411 × 914 dp, thèmes
clair et sombre, installation neuve) : 15 défauts. Corrigés par a4bbfb6 (aperçus) et par le commit de ce rapport
(specs, questions, rapport).

1. **Le rouge sur le thème clair n'était ni prévu ni montré.** Règle ajoutée : pendant le rouge, l'application prend la
   palette sombre, quel que soit le thème (`ToolMapTheme(darkTheme = thème sombre || rouge allumé)` ;
   `red-night-mode.md` § 3.1 et § 3.8, décision 4, critère de P41.16.2 en thème clair). Aperçus : `q2-actuel-clair`
   (aujourd'hui en thème clair, capture), `q2-piege-clair` (la matrice seule sur le thème clair), `q2-a` (légende : thème
   clair ou sombre, palette sombre) ; question 2 et « Sans question ».
2. **Écrans environ 15 % trop grands.** Tous les aperçus sont refaits à 411 dp (1 dp = 1 px CSS) sur les captures de
   l'émulateur : plus aucun écran n'est redessiné aux proportions des rendus Robolectric. La ligne « Mode nuit » mesure
   56 dp sur la capture ; en 2 b, elle passe à 84 dp (« grandit d'environ un tiers » retiré).
3. **`q2-reglages-actuel` n'était pas l'écran réel.** C'est maintenant la capture `reglages-affichage-sombre` (pas de
   coche, points du curseur, barre d'état, textes sur une ligne, page jusqu'à « Confirmer la sortie », onglets coupés
   « Po… ») ; `q2-reglages`, `q4-a` et `q4-b` sont posés dessus, avec barre d'état et trait de navigation. Le § 6 dit,
   pour chaque aperçu, ce qui diffère de sa capture.
4. **`q11-a` : lignes du menu manquantes.** Posé sur la capture `menu-plus` : « Réglages… », « Informations à l'écran »,
   « Mode nuit » et la ligne d'état de « Mises à jour » restent ; seule la ligne « Revoir l'accueil » est ajoutée,
   « Diagnostic des tuiles » (APK de debug seulement) laissant sa place. Légende : « Plus » déplié.
5. **`rendu-menu-nuit` cité à tort comme « Mode nuit » allumé.** Rendus renommés `rendu-menu-sombre`,
   `rendu-reglages-affichage-sombre` (et `rendu-menu-clair`), décrits comme rendus du code à 360 dp sans carte,
   « Mode nuit » éteint ; l'état allumé est `q2-actuel`, capture `menu-mode-nuit-sombre`. `questions.md` (question 2,
   tableau des images) et § 6 corrigés.
6. **`q6-actuel` ne ressemblait pas au vrai premier lancement.** `q6-actuel` et `q6-actuel-sombre` sont les captures
   `premier-lancement-clair` et `premier-lancement-sombre` (OpenStreetMap, anneau, échelle « 1:10,657,802 »). Le fond
   redessiné d'après Natural Earth est retiré.
7. **Restes de la capture 0.4.72 dans `q1-*` et `q2-*`.** Les `q1-*` sont refaites sur `carte-mode-nuit-60` (Chamonix,
   degrés décimaux, sans grille MGRS), les `q2-*` sur les captures du menu et de Réglages (`menu-mode-nuit-sombre`,
   `menu-mode-nuit-clair`, `menu`, `reglages-affichage-sombre`) : dans les `q1-*`, l'anneau du centre et ce que
   l'application dessine par-dessus la carte gardent leur éclat dans `q1-actuel`, sont remis à leur éclat dans `q1-b`
   et `q1-c`. Aucun repère de position n'est dessiné : seule
   la flèche blanche de la capture reste (repère par défaut non tranché, § 7).
8. **`q6-a-3` contredisait la spec.** Refait sur la carte d'OpenStreetMap de `carte-mode-nuit-60` rendue à son éclat :
   extérieur voilé à 45 %, bord de 2 dp, sans grille ni couture ni réticule ; l'exemple est « OpenStreetMap » (le seul
   fond capturé à ce zoom), avec ses propres nombres, ceux de « Rando été » dans la légende. Sans poignées : la taille se
   choisit par les boutons (`first-launch.md` § 3.4).
9. **« Autour de moi » contre « de côté ».** Partout « 10 km de côté » (`q6-a-3`, `q6-b-3`, `q6-c`, spec, questions) ;
   « Enregistrer autour de moi » ne porte plus de distance.
10. **20 km et la limite de 1500 tuiles.** `first-launch.md` § 3.4 : une taille dont le plan dépasse la limite d'un
    serveur communautaire est grisée, avec sa raison sous les boutons (« 20 km : plus que la limite d'OpenStreetMap,
    1500 tuiles. »), jamais réduite en silence ; taille par défaut grisée (au-delà d'environ 60° N) : la plus grande
    permise. Montré dans `q6-a-3` ; nombres au § 4.2 ; critères de P41.17.1 et P41.17.4.
11. **La question 7 n'avait pas d'image.** Elle renvoie à `q6-a-1`, `q6-a-2`, `q6-a-3` pour a et dit que b n'a pas
    d'aperçu.
12. **Petits écarts de style.** Boutons segmentés sans coche (`q2-b`, `q2-reglages`, `q6-a-3`) ; 2 b « Non · Rouge ·
    Carte sombre » ; 2 c avec l'icône de la goutte (pas l'œil, qui dit « afficher ou masquer » dans Cartes et Traces :
    § 14, point 11).
13. **Textes et nombres.** « 1698 », « 849 », « 1500 » sans séparateur des milliers, comme l'application ;
    « 5,7 Go libres » ; la spec dit que le panneau couvre + − et la barre du bas, et que les boîtes et l'anneau restent
    (`first-launch.md` § 3.1) ; « Quitter le rouge au lever du soleil » ; espace insécable avant « % » et les autres
    signes (`red-night-mode.md` § 3.9, critère de P41.16.5) ; aucune ligne de légende ne commence par « ; ».
14. **Oublis.** « Garder l'écran allumé sur la carte » et « Afficher par-dessus l'écran verrouillé » : `red-night-mode.md`
    § 2, § 3.6 et l'aide du mode (§ 3.9) ; la feuille de partage d'Android (8 appels) et le choix des fichiers (13
    appels) ajoutés aux limites (§ 3.4).
15. **Positions.** Plus aucune position inventée ni point d'essai : chaque image garde la position de sa capture.
    Chamonix (45.92370, 6.86940) pour `q1-*` et `q6-a-3` (`carte-mode-nuit-60`) et pour `q2-a-off`, `q2-b`, `q2-c`,
    `q11-a` (`menu`, `menu-plus`) ; le centre de la France par défaut (46.50000, 2.50000, au 1:10,657,802) pour
    `q2-actuel`, `q2-a`, `q12-*` (`menu-mode-nuit-sombre`) et `q6-actuel`, `q6-actuel-sombre`, `q6-a-1`, `q6-a-1-clair`,
    `q6-a-2` (`premier-lancement-*`) ; 45.88871, 6.89957 pour `q2-actuel-clair` et `q2-piege-clair`
    (`menu-mode-nuit-clair`). Les comptes de tuiles sont recalculés pour un carré centré sur Chamonix (§ 4.2).

Pour info, non corrigé : l'échelle s'écrit avec des virgules (« 1:10,657,802 », `ScaleBar.ratioText`) ; les aperçus la
montrent ainsi, puisqu'ils partent des captures.

## 14. Corrections après le contre-essai de la 2e version

Contre-essai de la session principale sur f37b4b7 : 11 remarques corrigées, 4 en partie, 12 points nouveaux. Corrigés par
e90ef6e (images et pages) et par le commit de ce rapport (specs, questions, rapport). Les quatre remarques « en partie »
renvoient aux points nouveaux : 7 (bords de découpe, phrase sur `q2-*`) aux points 4, 5 et 12 ; 8 (anneau cerné,
étiquette dans le carré) aux points 5 et 7 ; 12 (l'œil) au point 11 ; 15 (« tout est à Chamonix ») au point 12.

1. **L'interrupteur « Quitter le rouge au lever du soleil » était éteint.** Il est découpé maintenant dans « Masquer la
   barre d'état », allumé sur la capture (piste turquoise, pouce foncé à droite) : `q2-reglages`, `q4-a`, `q4-b`.
2. **`q2-a` sans cadre.** Cadre orange sur la ligne « Mode nuit », posé hors du filtre rouge comme une annotation, et
   légende « Seul le sous-titre change (cadre orange) » ; le tableau de `questions.md` est d'accord.
3. **Bloc « Mode nuit » décalé de 3 dp.** Le bloc est reposé comme `SettingsRows.kt` pose ses lignes
   (`red-night-mode.md` § 3.8) : textes à x 56 dp. Début de l'encre mesuré dans `q2-reglages` : 57,0 dp pour « Mode
   nuit », « Ce que fait… », « Carte assombrie… », « Luminosité… », « Quitter… », comme « Mode gants » et « Celui du
   système » (57,0) ; « Selon l'heure… » et « Thème » 56,5 (lettres à l'approche plus courte). Ce que cette mise en page
   imposait aussi : boutons segmentés de la largeur de la ligne (16 dp de chaque côté) comme « Thème », icône centrée
   sur les deux lignes comme dans `SegmentedRow`, écarts verticaux de `SegmentedRow`, `SliderRow` et `SwitchRow` ; le
   bloc fait 322 dp, les lignes suivantes descendent de 194 dp au lieu de 200.
4. **Bords de découpe autour de + − et des boîtes.** Nouvelle découpe (§ 1, « Comment les aperçus sont faits ») : la
   carte seule à pleine luminosité, l'ombre des boutons divisée puis reposée à part, la carte rebouchée sous chaque
   élément et 1 dp autour ; les bords des éléments viennent de leurs formes mesurées, dans leur propre couleur. Vu à 3
   et 4 fois la taille : plus d'anneau autour de + − dans `q1-c`, plus d'anneau clair ni de liseré autour des boîtes
   dans `q1-b`.
5. **Anneau du centre cerné de gris.** Même cause, même correction : l'anneau est redessiné de ses deux cercles
   mesurés (rayons 10,49 et 5,51 dp), halo blanc jusqu'au bord. Dans `q6-a-3`, ligne y 1071, le pixel x 389 passe de
   (104, 105, 102) à (198, 196, 194), fondu dans le halo ; dans la bande d'1 dp autour de l'anneau, 35 pixels sur 347
   restent sous 140 de moyenne (202 avant) : ce sont les lettres de « Chamonix » sur la carte.
6. **Texte rouge secondaire peu contrasté.** Mesures écrites dans `red-night-mode.md` § 3.6, à côté de celles du
   contre-essai ; question 12 nouvelle, avec deux images : `q12-a` (conseillé : textes éclaircis pendant le rouge,
   titres 4,9:1, deuxièmes lignes 4,5:1 sur le fond du menu) et `q12-b` (couleurs telles quelles : 4,2:1 et 2,9:1).
   Une variante « tout en blanc » (au moins 4,6:1 partout) est décrite sans image. Critère ajouté à P41.16.2. (Ces
   chiffres, mesurés avant la palette sur des lettres de JPEG, sont remplacés au § 15 par des chiffres calculés et
   retrouvés sur les images livrées.)
7. **Étiquette « 10 km de côté » dans le carré.** Posée au-dessus du bord haut, à 8 dp (`q6-a-3`) ;
   `first-launch.md` § 3.4 le dit.
8. **Légende de `q6-actuel-sombre`.** Elle dit maintenant toutes les différences avec `q6-actuel`, relevées sur les
   deux captures : boîtes et + − sombres, anneau d'un turquoise plus clair, pas de pastille « © OSM » ; la carte et la
   barre du bas sont les mêmes.
9. **Phrase de plus dans `q6-b-2`.** « Vous pourrez changer d'avis dans les réglages du téléphone. » est retirée ; la
   phrase d'en-tête « ToolMap ne demande que ce qui sert. », présente dans `q6-a-2` et `q6-b-2`, est ajoutée à
   `first-launch.md` § 3.3.
10. **Deux rédactions de « Batterie sans restriction ».** Une seule : « Facultatif : le partage de position continue
    écran éteint. » (`first-launch.md` § 3.3, `q6-a-2`, `q6-b-2`). La page unique de 6 c raccourcit toutes ses lignes
    (« Facultatif, pour le partage. ») : sa légende et la question 6 le disent maintenant.
11. **« L'œil étant pris par « Masquer » ».** Faux : « Masquer » porte les quatre coins (`MenuIcons.Fullscreen`) et le
    menu n'a aucun œil. La raison écrite (`red-night-mode.md` § 3.7) : dans Cartes et Traces, l'œil dit « afficher ou
    masquer » (`MapsIcons.Visibility`, dans `AvailableMapsScreen`, `StackRows`, `TracksScreen`, `TracksMenu`) ; la
    goutte reste.
    § 13, point 12, corrigé.
12. **§ 13, points 7 et 15.** Phrases corrigées : les `q1-*` sont faites sur `carte-mode-nuit-60`, les `q2-*` sur les
    captures du menu et de Réglages ; chaque image garde la position de sa capture, liste complète au point 15 (en plus
    du relevé du contre-essai : `menu` et `menu-plus`, donc `q2-a-off`, `q2-b`, `q2-c` et `q11-a`, montrent Chamonix).

Aussi :
- les espaces devant « ; », « : », « % », « ? », « ! », « » » et après « « » sont des espaces insécables dans le source
  même des deux pages (41 et 45). Le script des pages les mettait déjà au rendu : les images n'en changent pas ;
- dans e90ef6e, `q12-a` et `q12-b` étaient dans l'autre ordre ; ils sont échangés dans le commit de ce rapport pour que
  la réponse conseillée soit la première, comme pour les autres questions ;
- non vérifié, ajouté au § 7 : la largeur des textes sur Android (« Carte sombre » en 2 b, « Mode gants »), le poids
  des tuiles selon `ZoneEstimator`, la sortie au lever du soleil, la place libre réelle.

Rendus : les 29 sections des deux pages refaites et comparées aux images d'avant ; seules changent `q1-b`, `q1-c`,
`q2-a`, `q2-reglages`, `q4-a`, `q4-b`, `q6-a-3`, `q6-actuel-sombre`, `q6-b-2`, `q6-c`, et `q12-a`, `q12-b` s'ajoutent
(le reste ne diffère que par le tramage de la palette). Toutes les légendes tiennent dans leurs 78 px.

## 15. Corrections après le contre-essai de la 3e version

Contre-essai de la session principale sur e90ef6e et c2e18a3, fait sur dossier : 14 points justes, 2 en partie,
6 défauts nouveaux. Tous corrigés par le commit de ce rapport.

En partie :

- **A. « Tout est à Chamonix ».** `questions.md` (paragraphe des aperçus) et le § 1 (« Comment les aperçus sont
  faits ») disent maintenant « à Chamonix ou au centre de la France par défaut, selon la capture (liste au § 13,
  point 15) ». Deux autres phrases le laissaient croire, corrigées aussi : le § 4.2 (« la position des captures ») et
  `first-launch.md` § 3.4 (« lieu public des captures ») renvoient à `carte-mode-nuit-60`.
- **B. Chiffres de la question 12.** Voir le point 3.

Défauts :

1. **Lettres inventées dans le trou de l'anneau.** `img/z11-carte.jpg` rebouchait la carte jusqu'à 1 dp à l'intérieur
   du trou. Refaite : dans le trou (rayon 5,51 dp), la carte de la capture × 2,5 est gardée jusqu'à 1 px du bord
   (573 pixels de la capture) ; seuls la couronne, la flèche et 1 dp autour sont rebouchés. `z11-dessus.png` et
   `z11-ombres.png` ressortent identiques. Vu à × 6 dans `q1-b`, `q1-c` et `q6-a-3` : le trou montre « amo », comme
   `carte-mode-nuit-60` (en négatif dans `q1-b`). Ces trois images ne changent qu'autour du trou (x 399 à 417,
   y 1065 à 1076 px).
2. **Icônes tachées dans `q12-a`.** L'outil d'avant décidait pixel par pixel (titre ou deuxième ligne) d'après le plus
   fort écart voisin : des morceaux d'icônes tombaient du mauvais côté. Le nouvel outil (§ 1) traite chaque icône et
   chaque ligne de texte comme une zone, avec la couleur que lui donne le code. Les icônes des lignes du menu ont celle
   des titres (`MenuRow` : `tint = color`, soit `onSurface`) : en 12 a, elles passent en blanc, pleines, et non en
   #F2F2F2 comme le disait la 2e version ; les chevrons (`onSurfaceVariant`) passent en #F2F2F2. Vu à × 6 dans `q12-a`
   et `q12-b` : « Informations à l'écran », la lune, le cadenas, l'imprimante, la roue et le chevron sont unis.
3. **Chiffres de la question 12.** Deux causes : la palette de 256 couleurs (le blanc y ressortait à 249, #F2F2F2 à 232
   ou 249) et les débords du JPEG de la capture (les cœurs des lettres de `q12-b` dépassaient l'encre du thème : 4,2:1
   pour 4,10). Corrigé :
   - les chiffres de `red-night-mode.md` § 3.6, de la question 12 et des légendes sont **calculés** depuis `Theme.kt`
     et les fonds mesurés, dans un tableau par rôle de couleur, pour 12 b et 12 a ;
   - `q12-a` et `q12-b` sont enregistrées sans palette, leurs textes reposés aux encres exactes. Mesurées avec la
     méthode du contre-essai, elles redonnent les chiffres calculés à 0,01 près (tableau ci-dessous) ; vert et bleu
     à 0 ;
   - ligne « boîtes » de 12 b : 4,06 à 4,08:1 pour les valeurs, 2,82 à 2,83:1 pour les mots (calculés). Sur les
     images à palette `q1-*`, le contre-essai mesure 3,94 à 3,99:1 et 2,70 à 2,77:1 : le § 3.6 donne les deux. Le fond
     des boîtes est un rouge de 32 à 34 (`panel` à 94 %, `InfoBoxBackground.TRANSLUCENT`, sur la carte assombrie),
     mesuré sur les captures `menu-mode-nuit-sombre` et `carte-mode-nuit-60`, et non 43 ;
   - la question 12 dit qu'avec 12 a, les deuxièmes textes sur un fond plus clair restent sous 4,5:1 : « Version » à
     4,28:1, « 100 km » à 4,49:1 et « ↑ 990 m » à 4,47:1. « 100 km » est bien un deuxième texte (`chipText`, en
     `onSurfaceVariant`) ; les valeurs des boîtes (`onSurface`) passent en blanc, à 4,92 à 4,94:1 ;
   - toutes les deuxièmes lignes de `q12-a` ont le même cœur, 242 : « Nouveautés, signaler une erreur », « Position,
     échelle, GPS » et « Tout l'écran en rouge » (texte de la page) sont à 4,51:1 ;
   - le critère de P41.16.2 compare les mesures de l'émulateur aux chiffres calculés du § 3.6, à 0,1 près.

   | Ligne (`q12-a` ; `q12-b`) | Cœur | Fond | Contraste |
   |---|---|---|---|
   | titres : « Plus », « Partager l'app », « Réglages… », « Informations à l'écran », « Mode nuit » | 255 ; 229 | 31 | 4,96 ; 4,09 |
   | deuxièmes lignes : « Nouveautés… », « Position, échelle, GPS », « Tout l'écran en rouge » | 242 ; 183 | 31 | 4,51 ; 2,85 |
   | « Version 0.4.293 », sur le bandeau | 242 ; 196 | 46 | 4,28 ; 3,00 |
   | tuiles « Masquer », « Verrouiller » | 255 ; 229 | 52 | 4,58 ; 3,78 |
   | boîtes : « 46.50000, 2.50000 », « 1:10,657,802 » | 255 ; 229 | 32 à 33 | 4,93 à 4,95 ; 4,07 à 4,08 |
   | boîtes : « 100 km » | 242 ; 183 | 33 | 4,49 ; 2,83 |
   | barre du bas : « Cartes » (capture, non reposée) | 253 | 46 | 4,64 |

4. **En-tête de `red-night-mode.md`.** « questions 1 à 5 et 12 », images `img/q12-*` ajoutées.
5. **`LayerSheet`.** Au § 14, point 11, `LayerSheet` (qui n'emploie que `VisibilityOff`) est remplacé par
   `AvailableMapsScreen` (ligne 901, `MapsIcons.Visibility`). Liste revérifiée : `AvailableMapsScreen`, `StackRows`,
   `TracksScreen`, `TracksMenu`.
6. **Pouce du 2e curseur.** Crans du curseur de la capture mesurés au centième de dp : tous les 45,6 dp, de 65,9 à
   385,1 ; son pouce, à 60 %, est sur le cinquième. Le pouce du 2e curseur, au maximum, est maintenant centré sur le
   dernier cran, à 385,1 dp (385,0 mesuré sur le rendu), et la partie active s'arrête 6 dp avant lui, comme sur la
   capture. `q2-reglages`, `q4-a` et `q4-b` ne changent qu'autour du pouce.

Aussi :

- `img/menu-textes-eclaircis.jpg` est retiré, remplacé par `img/q12-textes-a.png` et `img/q12-textes-b.png` ;
- dans `q12-b`, le sous-titre « Tout l'écran en rouge » est posé en #A9BAC1, la couleur de `Theme.kt`, comme les
  textes reposés autour de lui. Dans `q2-a` et le bloc de Réglages, les textes nouveaux gardent les couleurs lues sur
  leur capture (#ADBEC6, #AEBFC7, #E0ECF1 : cœurs des lettres du JPEG, un peu plus clairs que le thème), pour ressembler
  aux textes de la capture qui les entourent ;
- au § 7, ajoutés : les contrastes sur un vrai écran, la détection de la première installation sur un téléphone, les
  gestes de l'accueil.

Rendus : les huit sections touchées refaites (`q1-b`, `q1-c`, `q6-a-3`, `q2-reglages`, `q4-a`, `q4-b`, `q12-a`,
`q12-b`) et comparées aux images d'avant : elles ne changent qu'aux endroits dits. Toutes les légendes tiennent dans
leurs 78 px. Dans le source des pages, les espaces des nouvelles légendes devant « : » et « ; » sont insécables.

Conception prête, en attente des choix
