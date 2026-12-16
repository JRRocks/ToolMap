# Rapport de la session `p41-interface` : mode nuit rouge (A7) et premier lancement guidé (A12)

> Session cloud du 2026-12-08 : P41.16 et P41.17, `docs/plan-propositions-2026-12.md` § 3.8. Branche
> `claude/wonderful-sagan-hkhxqz`, partie de `conception/groupes-hierarchiques` (c28eaa1), `.conception-privee` gardé.
> Conception seule : aucun fichier de l'application n'a changé, ni le journal, le plan, les décisions, `ui-index.md`,
> `CLAUDE.md` ou `version.properties`. Les choix de l'utilisateur se lisent dans `questions.md`, écrits mot pour mot :
> réponses du 2026-12-08 aux questions 1 à 12, du 2026-12-09 aux questions 13 à 18 et du 2026-12-12 à la question 19
> et aux étapes refaites. La conception, arrêtée le 2026-12-09 (§ 19), est rouverte le même jour par une question 19,
> l'exemple de l'étape 3 du tuto (§ 20 et § 21) ; tous les choix sont reçus le 2026-12-12 (§ 22). Après
> l'essai sur émulateur de la session principale (sur 28534d3), les aperçus sont refaits sur des captures de
> l'application réelle : corrections défaut par défaut au § 13 ; après le contre-essai de la 2e version (f37b4b7), point
> par point au § 14 ; après celui de la 3e version (e90ef6e, c2e18a3), au § 15. Après les choix du 2026-12-08 : mode
> rouge retenu et tuto du premier lancement, au § 16 ; les § 1, 2, 4 à 12 sont mis à jour en conséquence. Après les deux
> contre-essais du 2026-12-09 : § 17 et § 18. Après les choix du 2026-12-09 et la règle 11 du plan (aucune image
> nouvelle ne montre le SCAN 25 de l'IGN) : § 19. Après le contre-essai de 2f9dfa8 : § 20 ; après celui de 26a3933 et
> 2991e85 : § 21 ; après les choix du 2026-12-12 : § 22.

## 1. Ce qui a été fait

| Fichier | Contenu |
|---|---|
| `nuit-rouge.html` ; `img/q1-*`, `img/q2-*`, `img/q4-*`, `img/q12-*` (19 images) | A7 : la carte en « Mode nuit » à 60 % aujourd'hui, trois rendus de la carte sous le rouge, la trace qui disparaît sans éclaircissement, le menu aujourd'hui en thème sombre et en thème clair, le piège du thème clair sous le rouge, trois façons d'allumer le rouge, Réglages ▸ Affichage actuel et retenu (« Tout en rouge », « Carte sombre »), les barres du téléphone masquées ou non, les textes en rouge éclaircis ou tels quels ; chaque variante marquée « choisi le 2026-12-08 » ou « non retenu » |
| `accueil.html` ; `img/q6-*`, `img/q11-a.png`, `img/q16-a.png`, `img/q16-b.png` (13 images) | A12, première conception : le premier lancement actuel (thème clair et sombre), trois formes d'accueil (non retenues, question 6), la ligne du guide dans « Plus » (11 a) sous ses trois noms : « Guide des fonctions » (choisi, 16 a), « Revoir le guide » et « Revoir l'accueil » (non retenus) |
| `tuto.html` ; `img/t0.png`, `t0-seul`, `t1-a`, `t2`, `t3`, `t3-b`, `t4` à `t7`, `g-a`, `g-a-seul`, `g-a-2`, `g-b`, `illus-libres` (15 images) ; `img/illus-*.webp` (les 6 illustrations, sur cartes libres, et le schéma des pentes de la question 19) | A12, conception arrêtée (§ 16 à § 19 ; l'exemple de l'étape 3, question 19, § 20 et § 21, répondu le 2026-12-12, § 22) : le tuto du premier lancement (accueil, six étapes en surbrillance, fin), la phrase d'accueil (13 a ; la variante « seul », non retenue), le petit guide « Où est quoi » (15 a ; le tour sans illustrations, 15 b, non retenu, reste comme tuto sans images), les six illustrations téléchargées, sur cartes libres (17 a), avec le crédit de leurs cartes ; l'étape 3 avec « les pentes » (19 a, `t3`, choisie) ou « la neige » (19 b, `t3-b`, non retenue) dès 1550 m ; les étapes refaites (`t1-a`, `t3`, `t4`, `t5`, `t7`) validées le 2026-12-12 |
| `img/menu-carte.jpg`, `img/menu-dessus.png` | La carte de `premier-lancement-sombre` sans + − ni boîtes ni barre du bas, rebouchée : la carte en négatif sous le menu de `q2-a` et `q12-b` (§ 16.2) ; posés dessus sans inversion, l'ombre du panneau du menu, le « − » et son ombre (§ 17) |
| `img/z11-carte.jpg`, `img/z11-ombres.png`, `img/z11-dessus.png`, `img/q12-textes-a.png`, `img/q12-textes-b.png`, `img/barre-etat.png`, `img/barre-gestes.png` | Pièces faites à partir des captures par des outils de la session, pour les deux pages : la carte de `carte-mode-nuit-60` seule, à pleine luminosité ; l'ombre de + et − ; ce que l'application dessine par-dessus (boîtes, anneau et flèche, + −, barre) ; les textes et icônes du menu de `menu-mode-nuit-sombre` reposés aux couleurs exactes, éclaircis (12 a) ou du thème (12 b) ; l'heure et les icônes du téléphone ; le trait du bas |
| `img/rendu-menu-clair.png`, `rendu-menu-sombre.png`, `rendu-reglages-affichage-sombre.png` | Rendus du code de la 0.4.293 : tests `MainMenuRenderTest` et `SettingsRenderTest` du dépôt, lancés avec `-Ptoolmap.renders=<dossier>` ; 360 dp de large, sans carte, « Mode nuit » éteint. Gardés pour mémoire : les captures font foi |
| `questions.md` | 19 questions, chacune avec la réponse de l'utilisateur écrite mot pour mot dessous et ce qui est retenu : 1 à 5 et 12 (A7) et 6 à 11 (A12), réponses du 2026-12-08 ; 13 à 17 (le tuto) et 18 (deux images refaites de Réglages ▸ Affichage), réponses du 2026-12-09 ; 19 (l'exemple de l'étape 3 du tuto), posée le 2026-12-09, réponse du 2026-12-12 ; la section « Vos réponses du 2026-12-12 » reprend cette 3e page de choix, avec la réponse sur les étapes refaites (V a). La réponse à « auto suppressions du tuto poir garder de la place » est la question 10 (place mesurée) |
| `docs/specs/red-night-mode.md` | Spec A7, conception retenue (1 b, 2 a, 3 d, 4 a, 5 a, 12 b) : la transformation, les solutions T1 à T4, les fenêtres à filtrer, les limites, la carte en négatif et les traces sous le rouge, la luminosité, l'allumage, le thème clair, les réglages, les textes, les contrastes des textes en rouge, les tâches P41.16.1 à P41.16.7 (P41.16.6 retirée), 5 décisions proposées ; `q2-reglages` et `q2-reglages-carte-sombre` validées (18 a) |
| `docs/specs/first-launch.md` | Spec A12, conception arrêtée (réponses 6 à 11, 13 à 17 et 19) : le tuto du premier lancement (déroulé, bulle et mise en avant, cartes conseillées France d'office, illustrations téléchargées puis effacées, qui le voit), le petit guide permanent, ce qui n'est plus prévu, les tâches P41.17.1 à P41.17.6, 5 décisions proposées, un constat sur « Enregistrer une zone », les licences des fonds des illustrations (vérifiées par la session principale, § 18 ; des cartes libres partout, 17 a, § 19) ; l'exemple de l'étape 3 retenu (19 a) et les aperçus auxquels se compare chaque écran codé (§ 22) |

Commits : 58976f5 (aperçus A7), bd91ef3 (aperçus A12), 44426b1 (specs et questions), 6c25f9d (corrections après
contrôle, § 5), 28534d3 (rapport) ; puis, après l'essai sur émulateur : a4bbfb6 (aperçus refaits sur les captures),
308b086 (specs, questions, rapport), f37b4b7 (captures copiées de la branche de base) ; après le contre-essai de
f37b4b7 : e90ef6e (images et pages) et c2e18a3 (specs, questions, rapport ; 12 a et 12 b échangés pour que la réponse
conseillée soit la première) ; après le contre-essai de c2e18a3 : f76cdb1 (images, pages, specs, questions, rapport :
§ 15) ; après les choix du 2026-12-08 : f15ea49 (mode rouge retenu : spec, page, images, questions), 3497345 (tuto :
aperçus, illustrations, questions 13 à 15), 4bd4729 (spec du premier lancement) et a8ca6e3 (rapport, § 16) ; après le
contre-essai de a8ca6e3 : 6298aca (mode rouge : bas du « − », joint, couleurs du thème), 9d6353b (tuto : aperçus et
illustrations refaits) et 00c37b3 (specs, questions, rapport : § 17) ; après le deuxième contre-essai : d967012 (images
refaites) et 0d94793 (licences, questions 13 et 17, rapport : § 18) ; après les choix du 2026-12-09 : 2f9dfa8 (images
sorties du dépôt et refaites, specs, questions, rapport : § 19) ; après le contre-essai de 2f9dfa8 : 26a3933 (légendes
et textes) et 2991e85 (question 19 ; `t3`, `t4`, `t5` sur les captures : § 20) ; après le contre-essai de 26a3933 et
2991e85 : 0f04d77 (question 19 complétée, planche `illus-libres`, légende de `t3-b` : § 21), b011223 (fusion de la
branche de base, demandée par la session principale : § 21.4) et 8c2a0db (la fusion notée) ; après les choix du
2026-12-12 : celui de ce rapport (réponses 19 a et V a : questions, spec, légendes, § 22).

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
- les aperçus du tuto (`tuto.html`) sont faits de la même façon, en thème clair ; la mise en avant, la bulle et le
  petit guide sont dessinés par la page avec les mesures des captures, et les six illustrations sont faites à part
  (§ 16.3) ;
- PNG : Chromium (Playwright) à 411 px CSS, échelle 2 (822 px de large), chaque section seule, puis palette de 256
  couleurs, sauf `q12-a` et `q12-b`, gardées en couleurs pleines (tous les niveaux de rouge) pour que leurs contrastes
  se mesurent sur les fichiers livrés. Les pages HTML lisent les captures dans `../p41-captures/`, copié de la branche
  de base sur cette branche
  (`git checkout origin/conception/groupes-hierarchiques -- docs/previews/p41-captures`, en dernier à 1283e43, avec
  les captures de 4fde72b) ; les PNG de `img/` se suffisent à eux-mêmes. Le dossier, `README.md` compris, est le même
  des deux côtés (§ 20.4) ; avant cette reprise, les deux branches avaient chacune leur README (§ 19.2, § 20.1).

## 2. « Auto suppressions du tuto poir garder de la place » : la réponse courte

Un APK installé ne peut pas être modifié par l'application : ce qu'il contient y reste jusqu'à la mise à jour suivante.
Google Play sait installer un module puis le retirer (« your app can request to uninstall features at a later time »,
page Play Feature Delivery, § 3), mais seulement pour une application distribuée par le Play Store ; ToolMap l'est par
GitHub. Mesuré : l'accueil dessiné par le code pèserait 40 à 80 Ko, soit 0,05 à 0,1 % de l'APK de 83,2 Mo, le poids de 2
à 4 tuiles de carte. La place qui compte est celle de la zone hors ligne de l'étape 3 (≈ 34 Mo pour 10 km de côté), que
l'utilisateur choisit et voit avant de l'enregistrer. Proposé (question 10 a) : un accueil sans image ni téléchargement,
qui ne laisse qu'une case « accueil vu » dans les réglages : il n'y a rien à supprimer.

Choisi le 2026-12-08 : **10 c** pour un tuto plus élaboré au premier lancement, ses illustrations téléchargées puis
effacées (six images, ≈ 472 Ko, sur cartes libres depuis la réponse 17 a, le schéma des pentes pour l'étape 3 depuis la
réponse 19 a, jamais dans l'APK), et **10 a** pour un petit guide permanent dessiné par le code (§ 16). La zone de
l'accueil n'est plus prévue (réponse 8).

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
arrivée depuis (81fba63), pour l'icône d'un waypoint ; `fiche-rando-ete-ign-pentes` et `traces-panneau-osm`
(4fde72b, 2026-12-09), pour les étapes 3 à 5 du tuto, et `osm-z14-ign-pentes-100`, pour les couleurs d'IGN Pentes
(§ 20.3).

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

Sources ajoutées après les choix du 2026-12-08 (README de BRouter, `ci.yml`, `AppUpdate.kt`, ADR-137, nouvelles
captures de la branche de base, Library relue) : § 16.7.

## 4. Mesures

### 4.1 La place en jeu (question 10)

| Mesure | Résultat | Comment |
|---|---|---|
| APK de release 0.4.292 | 83 175 838 octets | API des releases GitHub |
| Code compilé d'écrans comparables | « Partager l'app » 22 360 o ; explication des notifications 16 724 o ; menu principal 60 600 o ; « Enregistrer une zone » 94 756 o ; tout `:app` (2 110 classes) 5 978 008 o | `d8` 36.0.0 `--release --min-api 26` sur les classes de la 0.4.293 (`transformDebugClassesWithAsm`), sans R8 : des majorants |
| Accueil, estimé | ≈ 40 à 80 Ko de code et ≈ 3 Ko de textes | 2 à 4 fois « Partager l'app » ; textes des aperçus |
| Illustrations de 1 080 × 720 px | dessin plat : 16 Ko en WebP q80 (11 Ko en q60, 63 Ko en PNG) ; capture de carte : 174 Ko en WebP q80 (126 Ko en q60, 219 Ko en JPEG, 1 565 Ko en PNG) | images faites pour la mesure (Pillow) |
| Les six illustrations du tuto (§ 16.3), 1 080 × 480 px, WebP q80, celle du mode rouge sans perte, toutes sur cartes libres (17 a) | imprimer 22 894 o ; partage 61 894 o ; altitude (le schéma des pentes, 19 a) 77 318 o ; couleurs 66 810 o ; croquis 59 864 o ; rouge 183 518 o ; **472 298 o en tout (≈ 472 Ko)** ; avec le schéma de la neige (69 796 o ; 19 b, non retenu), 464 776 o. Les premières versions de l'impression, de l'altitude et des couleurs (53 762, 124 478 et 67 850 o ; 551 366 o en tout avec elles) sont sorties du dépôt (§ 19) | fichiers livrés dans `img/` (2026-12-09, § 17 à § 20) |

Si l'APK passe à 35 à 45 Mo (proposition A2, session `p41-mise-a-jour`), l'accueil en représenterait 0,1 à 0,2 % :
toujours négligeable.

### 4.2 La zone de l'accueil (question 8)

Sans objet depuis la réponse 8 (« A passer ») : la mesure reste pour le constat du § 5 sur « Enregistrer une zone ».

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
« taille par défaut grisée : la plus grande permise » de l'ancien accueil (sans objet depuis la réponse 8).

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
chiffres calculés à 0,01 près pour les textes reposés ; « ToolMap » et les mots de la barre du bas, gardés de la
capture JPEG, à 0,04 près (4,66 à 4,72:1 pour 4,70:1 calculés, § 17).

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
  Hors de la demande A12 : à montrer en aperçu et à décider à part (`docs/specs/first-launch.md` § 7).
- **Les réglages n'existent qu'après le premier changement** (fichier JSON de `SettingsStore`) : leur absence ne prouve
  pas une première installation ; d'où `firstInstallTime == lastUpdateTime`.
- **La carte écrit les crédits en abrégé** (`Credits.short`, variante E de `p19-reticule.html`) : « (c) OpenStreetMap
  contributors » y devient « © OSM », sans « contributors » ni licence entre parenthèses. Si cette forme courte
  suffit aux règles d'attribution d'OpenStreetMap n'a pas pu être vérifié (pages non joignables depuis la session) ;
  les illustrations du tuto écrivent la chaîne entière (§ 17, point 8). Hors de la demande : à regarder à part.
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
| `q1-a`, `q1-piege` | `carte-mode-nuit-60` | la trace (claire en 1 a), le filtre rouge ; 1 a non retenu |
| `q1-b`, `q1-c` | `carte-mode-nuit-60` | la carte seule à son éclat (`img/z11-carte.jpg`, trou de l'anneau gardé de la capture), en négatif en 1 b ; la trace ; l'ombre de + − et ce que dessine l'application, reposés dessus ; le filtre rouge ; 1 b choisi, 1 c non retenu |
| `q2-actuel`, `q2-actuel-clair` | `menu-mode-nuit-sombre`, `menu-mode-nuit-clair` | rien |
| `q2-piege-clair` | `menu-mode-nuit-clair` | le filtre rouge seul |
| `q2-a` (choisi) | `menu-mode-nuit-sombre` ; autour du menu, `img/menu-carte.jpg` | la carte en négatif autour du menu (1 b), le sous-titre (cadre orange), le filtre rouge |
| `q2-a-off`, `q2-b`, `q2-c` | `menu` (thème clair, « Mode nuit » éteint) | la ligne « Mode nuit » ; en 2 b et 2 c (non retenus), le haut du menu remonté de 28 ou 56 dp |
| `q2-reglages-actuel` | `reglages-affichage-sombre` | rien |
| `q2-reglages`, `q4-a`, `q4-b` | `reglages-affichage-sombre` | le bloc « Mode nuit » retenu, de 194 dp au lieu de 128 (titre, « Carte sombre · Tout en rouge », un seul curseur : la luminosité au maximum, pouce centré sur le dernier cran du curseur de la capture, à 385,1 dp), le reste descendu de 66 dp ; en 4 a et 4 b, le filtre rouge et les barres (4 a choisi, 4 b non retenu) |
| `q2-reglages-carte-sombre` | `reglages-affichage-sombre` | le même bloc, « Carte sombre » choisi : le curseur de la capture (60 %) à la place de celui de la luminosité ; le reste descendu de 66 dp |
| `q12-a` (non retenu) | `menu-mode-nuit-sombre`, textes et icônes reposés éclaircis (`img/q12-textes-a.png`) | les encres des textes et des icônes, le sous-titre, le filtre rouge |
| `q12-b` (choisi) | `menu-mode-nuit-sombre`, textes et icônes reposés aux couleurs du thème (`img/q12-textes-b.png`) ; autour du menu, `img/menu-carte.jpg` | la carte en négatif, le sous-titre, le filtre rouge (comme `q2-a`, sans cadre) ; textes et icônes sans les débords du JPEG |
| `q6-actuel`, `q6-actuel-sombre` | `premier-lancement-clair`, `premier-lancement-sombre` | rien |
| `q6-a-1`, `q6-a-1-clair`, `q6-a-2` (non retenus) | `premier-lancement-sombre`, `premier-lancement-clair` | le panneau d'accueil, posé comme celui d'« Enregistrer une zone » (`enregistrer-une-zone`) |
| `q6-a-3` (non retenu) | `carte-mode-nuit-60`, en couches comme `q1-c` | le carré voilé autour, son étiquette au-dessus, le panneau |
| `q6-b-*`, `q6-c` (non retenus) | barres du téléphone de `reglages-affichage-sombre` | pages nouvelles |
| `q11-a` (11 a ; son nom, 16 c, non retenu) | `menu-plus`, avec le sous-titre de « Mode nuit » de `q2-a-off` | la ligne « Revoir l'accueil » (sous-titre « Impression, partage, altitude, croquis… ») ; « Signaler une erreur » et « Mises à jour » descendues d'une ligne, à la place de « Diagnostic des tuiles » (APK de debug seulement) |
| `q16-a` (choisi), `q16-b` (non retenu) | `menu-plus`, avec le sous-titre de « Mode nuit » de `q2-a-off` | la ligne de `q11-a` nommée « Guide des fonctions » (icône de livre, 16 a) ou « Revoir le guide » (16 b) |
| `t0`, `t0-seul` | `premier-lancement-clair` | voile à 40 %, la bulle d'accueil : cartes conseillées pour la France, « Changer », « Passer le tuto », « Faire le tour » ; la phrase « ce que ToolMap ajoute » (13 a, choisie), en `t0-seul` « ce que ToolMap est seul à faire » (variante « seul », non retenue) |
| `t1-a` | `menu`, avec le sous-titre de « Mode nuit » de `q2-a-off` | la bulle de l'étape 1 avec son illustration (`illus-imprimer-libre`) ; le voile à 60 % percé sur l'onglet et la tuile, anneaux et pastilles (14 a). `t1-b` (deux flèches) et `t1-c` (la bande et le trait jaunes), non retenues, sont sorties du dépôt (§ 19) |
| `t2` | `position-panneau` | la bulle, le voile percé sur l'onglet et la ligne « Partage de position » |
| `t3`, `t3-b`, `t4` | `fiche-rando-ete-ign-pentes` (2026-12-09 : la fiche de la première carte de « Rando été », au zoom 7, où seules IGN Pentes et OpenStreetMap sont dessinées) | la bulle (illustrations `illus-altitude-pentes`, 19 a, choisie ; `illus-altitude-libre`, 19 b, non retenue ; `illus-couleurs-libre`), le voile percé sur l'onglet et la ligne « Conditions d'affichage » ou « Couleurs » |
| `t5` | `traces-panneau-osm` (2026-12-09 : le panneau « Traces et waypoints » sur OpenStreetMap seule) | la bulle, le voile percé sur l'onglet et la tuile « Croquis » |
| `t6` | `menu`, avec le sous-titre de « Mode nuit » de `q2-a-off` | la bulle, le voile percé sur l'onglet et la ligne « Mode nuit » |
| `t7` | `menu-plus`, avec la ligne « Guide des fonctions » de `q16-a` et le sous-titre de « Mode nuit » de `q2-a-off` (sous la bulle) | la bulle de fin, le voile percé sur l'onglet, « Plus » et « Guide des fonctions » |
| `g-a`, `g-a-seul` | `menu`, avec le sous-titre de « Mode nuit » de `q2-a-off` | le panneau du guide posé à la place du menu, sous-titré « Où trouver ce que ToolMap ajoute » (15 a et 13 a, choisis) ; en `g-a-seul`, « Où sont les fonctions propres à ToolMap » (variante « seul », non retenue) |
| `g-a-2`, `g-b` | `menu`, avec le sous-titre de « Mode nuit » de `q2-a-off` | le voile percé de l'étape 1 et sa bulle sans illustration : « Guide » et « OK » en 15 a, « Passer le tuto » et « Suivant » en 15 b |
| `illus-libres` | aucune : une planche | les trois illustrations sur cartes libres (17 a, choisie), chacune avec son crédit |

CI de la branche : chaque push relance le run « CI » et annule le précédent ; aucune source de l'application n'a changé.
Runs de 28534d3 : 48087375883, de f37b4b7 : 48126242609, de c2e18a3 : 48141207292 et de f76cdb1 : 48151438748,
verts ; ceux de f15ea49 et 3497345, annulés par le push suivant ; les derniers : § 16.8.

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
  - la lecture du pays (réseau simulé de l'émulateur) : sans objet depuis la réponse 9 c (la France d'office) ;
  - le poids réel des tuiles (pour l'ancienne zone de l'accueil, sans objet depuis la réponse 8, et le constat du § 5) :
    les serveurs IGN et OpenTopoMap sont fermés au conteneur ; les poids sont estimés à
    20 Ko la tuile, alors que `ZoneEstimator` prend la taille moyenne des tuiles stockées dès qu'il en a 20
    (`MIN_SAMPLE`) : 17,6 Mo pour 529 tuiles, soit 33 Ko la tuile, dans la capture `enregistrer-une-zone`. Les comptes
    de tuiles viennent d'un calcul de la session (tuiles Web Mercator, zooms 6 à 16), pas d'un outil figé du dépôt ;
  - la largeur des textes sur Android : les aperçus sont rendus par Chromium en Roboto (Google Fonts), aux tailles de
    Material 3, bulles du tuto comprises. « Carte sombre » tient dans son bouton segmenté (`q2-reglages`), « Mode
    gants » agrandit le texte de 20 % ;
  - la sortie au lever du soleil (sans objet depuis la réponse 3 d) et la place libre réelle de l'ancienne zone de
    l'accueil (« 5,7 Go libres » était un exemple ; sans objet depuis la réponse 8) ;
  - les contrastes à l'écran : ceux du § 3.6 de la spec sont calculés depuis les couleurs du thème et vérifiés sur des
    images ; sur un vrai écran, de nuit, rien n'est mesuré ;
  - la détection de la première installation sur un téléphone (l'émulateur seul l'a montrée) ; les gestes du tuto
    (« Passer le tuto », Retour, toucher dans une zone mise en avant), TalkBack, et la place de la bulle sur un petit
    écran, avec « Mode gants » ou un grand texte (la règle « l'illustration est retirée de l'étape » n'est pas
    essayée) ;
  - le tuto codé lui-même : aucune bulle ni mise en avant n'existe dans l'application ; les aperçus sont dessinés sur
    des captures, avec les bornes mesurées des cibles ;
  - le téléchargement des illustrations : la publication `tuto-1` n'existe pas (la session qui code la crée,
    `first-launch.md` § 3.4) ; le délai de 10 s, l'attente de 5 s, le contrôle par SHA-256 et l'effacement sont
    décrits, pas essayés ; le passage par les serveurs de fichiers de GitHub (redirection depuis `github.com`) non plus ;
  - les conditions de réutilisation des cartes des illustrations : les pages des licences ne sont pas joignables
    depuis la session ; la session principale les a vérifiées le 2026-12-09 (SCAN 25, IGN Pentes, OpenSnowMap,
    OpenStreetMap ; `first-launch.md` § 3.4, § 18) ; le Plan IGN et OpenTopoMap ne l'ont pas été. L'utilisateur a
    choisi des cartes libres partout (17 a) : aucune illustration ne garde l'IGN (hors IGN Pentes) ni OpenSnowMap
    (§ 19) ;
  - l'absence dans AlpineQuest des cartes selon l'altitude (P20), des modes de fusion (P26), du croquis (P28) et du
    mode nuit rouge (P41.16) : pas d'AlpineQuest dans la session ; seules l'impression, le partage et les plages de zoom
    sont dans les « Nouveautés absentes d'AlpineQuest » de `docs/PLAN.md` (N4, N1, N3 ; question 13, § 16.4) ;
  - les étapes 3 à 5 (`t3` à `t5`) reposaient sur des montages (une fiche ou un panneau d'une capture, posé sur
    OpenStreetMap, § 19.3) : refaites le 2026-12-09 sur deux captures prises par la session principale sur des cartes
    libres (§ 20.4) ;
  - la légende d'IGN Pentes (les pentes de chaque couleur) : le schéma des pentes (question 19 a) en prend les couleurs,
    relevées sur une capture, mais ses classes (30, 35, 40, 45°) sont celles du schéma (§ 20.3).
- **Ce qui demande le téléphone de l'utilisateur, de nuit** (P41.16.7) : lisibilité du rouge et de la carte assombrie,
  éblouissement, adaptation des yeux, luminosité minimale réelle (écran OLED ou LCD), batterie sur 30 min ; et pour
  A12, l'installation par « Partager l'app » sur un autre téléphone, puis le tuto parcouru avec et sans réseau, et le
  petit guide rouvert (P41.17.6).
- **Le gain de R8** : le code est mesuré sans R8 ; les poids donnés sont des majorants.
- **La brique `astro-soleil-lune`** est 🟡 : 13 tests verts contre des éphémérides publiées, à 4 à 6 min près, aucun
  retour terrain. Elle ne sert plus au rouge (réponse 3 d).

## 8. Découpage proposé

Mis à jour après les choix du 2026-12-08 (§ 16), du 2026-12-09 (§ 19) et du 2026-12-12 (§ 22). Détail des contenus et
des critères : `docs/specs/red-night-mode.md` § 4 et `docs/specs/first-launch.md` § 6. Aucune tâche ne commence avant le
feu vert de la session principale (« Pas de code avant mon ordre », 2026-12-09) ; la colonne « Attend » dit ce qui
manque encore au-delà.

| Tâche | Contenu | Critères d'acceptation | Attend |
|---|---|---|---|
| P41.16.1 | `:core` : réglages `nightKind` (`DARK_MAP`, `RED`) et `redBrightness`, matrice rouge, règle des traces en rouge, carte en négatif dans `StackToStyle.desired` | Tests JVM verts ; un ancien fichier de réglages se relit ; en rouge, chaque calque raster reçoit `raster-brightness-min` 1 et `-max` 0, quel que soit `nightPercent` ; hors du rouge, l'assombrissement d'aujourd'hui inchangé | — |
| P41.16.2 | `:app` : filtre de la fenêtre de l'activité, `MapView` en TextureView pendant le rouge, palette sombre imposée pendant le rouge, luminosité de la fenêtre, barres masquées | Captures de l'émulateur en rouge, thème sombre puis clair : aucun pixel de l'application avec un vert ou un bleu au-dessus de 8, les mêmes menus sombres dans les deux thèmes, contrastes des textes égaux à 0,1 près à ceux de la spec (§ 3.6) ; 20 allers-retours sans plantage ni carte vide ; `smoke.sh` vert | — |
| P41.16.3 | Fenêtres secondaires : `AlertDialog`, `DropdownMenu` (dont les 4 écrans du mode « Opération »), enveloppe des `ModalBottomSheet` (17 fichiers), `Dialog`, `Popup`, aperçu de l'appareil photo, `Toast` de `PointApps` | Captures d'une boîte de dialogue, d'un menu et d'une feuille en rouge (même contrôle) ; test qui refuse une fenêtre de Compose appelée hors des enveloppes de `ui/theme` | — |
| P41.16.4 | Carte en négatif pendant le rouge, traces éclaircies | Capture en rouge sur OpenStreetMap : le blanc de la carte sous 30 sur 255, ses écritures noires au-dessus de 200, fond noir sans tuile, trait de la trace au moins deux fois plus lumineux que le fond autour | — |
| P41.16.5 | Menu et Réglages ▸ Affichage (2 a, 5 a, 12 b), aide du mode, espaces insécables, `ui-index.md` | Captures à côté des aperçus validés (`q2-a`, `q2-a-off`, `q2-reglages`, `q2-reglages-carte-sombre`) ; aucun « % » ni « : » seul en début de ligne | — (`q2-reglages` et `q2-reglages-carte-sombre` validées le 2026-12-09, 18 a) |
| ~~P41.16.6~~ | ~~Sortie au lever du soleil~~ : retirée (réponse 3 d) | — | — |
| P41.16.7 | Mesures (images par seconde avec et sans rouge, émulateur), puis essai de nuit sur le téléphone | Écarts consignés au journal ; si la TextureView coûte trop (seuil à fixer avec l'utilisateur), T3 par un nouvel ADR | — |
| P41.17.1 | `:core` : `RecommendedMaps` (France d'office), `TutorialSteps`, `TutorialAssets` (noms, tailles, SHA-256), drapeau `welcomeSeen` | Tests JVM : la France donne « Rando été » d'abord, un pays de « Changer » sa carte conseillée ; sans le mode rouge, cinq étapes et « cinq étapes » dans le texte ; un ancien fichier de réglages se relit | — (19 a : « les pentes dès 1550 m ») |
| P41.17.2 | `:app` : détection de la première installation, accueil du tuto (cartes, « Changer », « Passer le tuto », « Faire le tour ») | Montré après une première installation, pas après une mise à jour (Robolectric) ; « Passer le tuto » garde la carte affichée ; captures à côté de l'accueil validé | — (13 a : `t0`, sans « seul ») |
| P41.17.3 | Tuto : voile et trous (surbrillance, 14 a), bulle de hauteur fixe, `Modifier.tutorialTarget`, panneaux ouverts et refermés, Retour, « Passer le tuto » | Chaque étape ouvre son panneau et trouve ses cibles (Robolectric) ; « Passer le tuto » ferme depuis chaque étape ; même hauteur de bulle à chaque étape ; un chemin ne se coupe pas à « ▸ » ; aperçu en thème sombre validé ; captures à côté des aperçus validés | un aperçu en thème sombre (`t1-a`, `t3`, `t4`, `t5`, `t7` validées le 2026-12-12) |
| P41.17.4 | Illustrations : les six images refaites (19 a) sur l'application codée (émulateur en français, cartes libres, 17 a et règle 11, crédit des cartes, règle à l'échelle de la page) ; puis, après le « oui » de l'utilisateur sur ces images et son feu vert pour la publication, `tuto-1` (`--prerelease --latest=false`) ; téléchargement, contrôle, affichage, effacement | Images acceptées avant la publication (journal) ; tests avec `MockWebServer` : ordre, empreinte fausse refusée et signalée, échec réseau sans message, dossier effacé à la fin, à « Passer le tuto » et au lancement suivant ; la recherche de mises à jour trouve l'APK quand `tuto-1` est la plus récente des publications ; après publication, `releases/latest/download/ToolMap.apk` donne toujours l'APK | le « oui » sur les illustrations refaites et le feu vert pour publier |
| P41.17.5 | Petit guide (la page « Où est quoi », 15 a), sa ligne « Guide des fonctions » dans « Plus » (16 a), `ui-index.md`, Nouveautés | Captures à côté des aperçus validés | — |
| P41.17.6 | Essai par l'utilisateur : installation par « Partager l'app », tuto avec et sans réseau, guide rouvert | Consigné au journal | — |

Ordre conseillé : A7 d'abord (P41.16.1, P41.16.2, tout de suite la mesure sur l'émulateur de P41.16.7, puis P41.16.3 à
P41.16.5, l'essai de nuit en dernier), pour que le tuto ait son étape « Mode nuit rouge » ; puis P41.17.1 à P41.17.6
dans l'ordre. Effort estimé : 2 sessions pour A7 (une tâche de moins qu'avant la réponse 3 d), 2 à 3 sessions pour A12
(la mise en avant sur les vrais écrans et le téléchargement contrôlé sont nouveaux dans ToolMap).

## 9. Décisions d'architecture proposées (sans numéro)

Mises à jour après les choix du 2026-12-08 ; mêmes textes que `red-night-mode.md` § 5 et `first-launch.md` § 8.

1. Le rouge est un filtre de couleur posé sur toutes les fenêtres de l'application, et MapLibre passe en TextureView
   pendant le rouge seulement (T1), plutôt qu'un thème et des tuiles recolorées (T2). Repli prévu : T3 (tuiles
   recolorées par le moteur natif), par un nouvel ADR si la mesure de P41.16.7 le demande.
2. Les fenêtres de Compose (`AlertDialog`, `DropdownMenu`, `ModalBottomSheet`, `Dialog`, `Popup`) ne s'appellent plus
   que par des enveloppes de `ui/theme` ; un test le vérifie.
3. Pendant le rouge, les cartes raster passent en négatif (`raster-brightness-min` 1, `-max` 0, à la place de
   l'assombrissement), et les traces sont dessinées en trait clair sur bordure sombre ; leurs couleurs ne se lisent plus.
4. Pendant le rouge, l'application prend la palette sombre, quel que soit le thème choisi ; ses couleurs ne changent pas
   (réponse 12 b).
5. Le rouge ne change jamais seul : ni l'heure ni le soleil ne l'allument ou ne l'éteignent (réponse 3 d).
6. Le tuto est dessiné par Compose par-dessus les vrais écrans : il ouvre lui-même les panneaux par l'état de navigation
   existant, et les éléments montrés se déclarent par un modificateur (`tutorialTarget`) ; aucun écran nouveau.
7. Les illustrations du tuto ne sont pas dans l'APK : publication GitHub fixe `tuto-1` (pré-publication, jamais
   « dernière », ignorée par la recherche de mises à jour), fichiers contrôlés par taille et SHA-256 écrits dans le code,
   gardés dans `cacheDir/tuto` le temps du tuto, puis effacés.
8. Le tuto n'est montré qu'après une première installation (`firstInstallTime == lastUpdateTime`) et tant que
   `welcomeSeen` est faux ; `welcomeSeen` passe à vrai dès l'accueil.
9. Les cartes conseillées partent de la France, sans détection du pays ; les autres pays sont sous « Changer ».
10. Le petit guide permanent est dessiné par le code, sans image ni téléchargement, et partage les textes du tuto.

## 10. Avec les autres sessions P41

- **Le calcul du soleil** ne sert plus au rouge (réponse 3 d : P41.16.6 retirée) ; il reste pour l'ombre du relief
  (P41.4, session `p41-relief`, qui doit l'étendre à la hauteur et l'azimut) et l'heure de la nuit (P41.6, session
  `p41-sortie`) : une seule copie de `astro-soleil-lune` dans `:core`, apportée par la première de ces tâches codée.
- **`p41-pente-zone` (N2)** : « Enregistrer une zone », qui ignore déjà les plages d'affichage (§ 5), ignorerait aussi
  les conditions de zone et de saison. (La question 9 b, pays de la position, n'est pas retenue : 9 c.)
- **`p41-mise-a-jour`** : A2 (APK plus léger, R8) réduit encore la part du tuto et du guide (§ 4.1) ; A1 récrit les
  « Nouveautés », sous lesquelles la réponse 11 a place la ligne du guide, « Guide des fonctions » (16 a) ; A14 remet `ui-index.md` à jour :
  P41.16.5 et P41.17.5 le complètent après lui. Si A1 ou A2 change la recherche des mises à jour ou le lien de
  « Partager l'app », la publication `tuto-1` doit rester ignorée : étiquette hors de `APK_TAGS` (`android-`, `debug-`),
  pré-publication jamais « dernière » (`first-launch.md` § 3.4).
- **Toutes les sessions qui ajoutent une fonction propre à ToolMap** : le tuto et le petit guide en font la liste
  (`TutorialSteps`) ; une fonction ajoutée plus tard n'y entre que par une nouvelle étape, avec son aperçu.

## 11. Domaines réseau

- Fermés : `data.geopf.fr` (tuiles IGN) et `a.tile.opentopomap.org`, refusés par le proxy (403) ; `repo1.maven.org` a
  répondu 429 pour `android-all-instrumented` de Robolectric, contourné par
  `maven-central.storage-download.googleapis.com` (méthode de la Library) ; `gh api` vers `JRRocks/Library` est refusé
  (hors du périmètre de la session), lu par `raw.githubusercontent.com`.
- Ouverts : `github.com` (API, et `git fetch` des captures de la branche de base), `raw.githubusercontent.com` (dont,
  le 2026-12-08 au soir, l'`INDEX.md` de la Library et le README de BRouter, `abrensch/brouter`), `developer.android.com`,
  `fonts.googleapis.com` (police Roboto des aperçus).

## 12. Briques de la Library

- **`android-en-session-cloud`** (méthode, § 2) : le 429 de Maven Central sur `android-all-instrumented` se contourne en
  préchargeant le fichier depuis le miroir de Google. Cela a débloqué les tests de rendu Robolectric du dépôt, donc les
  rendus du code `img/rendu-*`.
- **`astro-soleil-lune`** (🟡) : retenue pour la sortie au lever (P41.16.6), puis laissée de côté après la réponse 3 d
  (jamais d'automatisme) ; pas reprise. Elle avait donné l'API
  (`SolarCalculator.calculate(date, latitude, longitude, zone)`, drapeaux de jour et de nuit polaires), sa précision
  vérifiée (4 à 6 min, qui fixe le critère de P41.16.1) et la marche à suivre (copier `SolarCalculator` et `SunTimes`
  avec leurs tests, package renommé).
- **`captures-compose-robolectric`** (méthode) : non lue ; le dépôt a déjà ses propres tests de rendu, utilisés tels
  quels.
- Rien dans la Library pour un écran d'accueil, les autorisations expliquées ou un filtre de couleur ; ni, relu le
  2026-12-08 au soir pour le tuto, pour une visite guidée, une mise en avant par voile percé, une bulle d'aide ou un
  téléchargement de fichiers contrôlé par empreinte.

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
     méthode du contre-essai, elles redonnent à 0,01 près les chiffres calculés des textes reposés (tableau
     ci-dessous ; la barre du bas, gardée de la capture, à part : § 17) ; vert et bleu à 0 ;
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
   | barre du bas : « Cartes » (capture, non reposée ; calculé : 4,70) | 253 | 46 | 4,64 (cadre décalé de 16 dp ; au bon endroit, 4,68 : § 17) |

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

## 16. Après les choix du 2026-12-08 : mode rouge retenu, tuto du premier lancement

Message de la session principale (le Master), le 2026-12-08 au soir : les réponses de l'utilisateur aux questions 1 à
12, et la demande d'aligner le mode rouge sur 1 b, 2 a, 3 d, 4 a, 5 a et 12 b, d'écrire chaque réponse mot pour mot
sous sa question, puis de concevoir le tuto du premier lancement : illustrations téléchargées puis effacées (10 c),
« Passer » toujours possible, simple surbrillance, flèche ou surlignement, les fonctions propres à ToolMap (impression,
partage, cartes selon l'altitude, et les autres jugées uniques, listées ici avec leurs raisons), un petit guide
permanent dessiné par le code (10 a), rouvert par « Revoir l'accueil » (11 a) ; la question 8 n'est pas reposée
(aucune étape n'enregistre de zone) et 9 c (la France d'office) vaut toujours ; aperçus de l'état actuel et de chaque
écran proposé, avec des variantes de mise en avant ; questions dans `questions.md`. « Dans la spec, la variante choisie
devient la conception retenue. » « Ne codez rien. » Rien n'est codé.

### 16.1 Les réponses et ce qu'elles changent

Chaque réponse est écrite mot pour mot sous sa question dans `questions.md`, suivie d'une ligne « Retenu ».

| Question | Réponse | Ce qui change |
|---|---|---|
| 1. la carte sous le rouge | b, carte en négatif | `red-night-mode.md` § 3.5 récrit (§ 16.2) ; `q1-b` choisi, `q1-a` et `q1-c` non retenus ; la carte en négatif aussi autour du menu (`q2-a`, `q12-b`) |
| 2. allumer et éteindre | a, le même interrupteur, choix dans Réglages | § 3.7 ; Réglages ▸ Affichage refait : un seul curseur, celui du genre choisi (`q2-reglages`, `q2-reglages-carte-sombre`) |
| 3. sortir du rouge tout seul | d, jamais d'automatisme | sortie au lever retirée : réglages `redOffAtSunrise` et `redSince`, interrupteur de Réglages, P41.16.6, brique `astro-soleil-lune` |
| 4. les barres du téléphone | a, masquées pendant le rouge | rien (`q4-a`, posé sur le nouveau bloc de Réglages) |
| 5. la luminosité | a, celle du téléphone, curseur pour baisser | `redBrightness` (`null` : celle du téléphone) |
| 12. les textes en rouge | b, couleurs telles quelles | rien n'est éclairci ; contrastes du thème sombre sous la matrice (§ 3.6), critère de P41.16.2 |
| 6. la forme de l'accueil | pas de choix : un petit tuto des grandes fonctions, avec « l'option skip tout », surbrillance, flèche ou surlignement, ce qui est unique à ToolMap | le tuto (§ 16.3 à 16.6), questions 13 et 14 |
| 7. l'ordre des écrans | pas de choix | le tuto ne demande aucune autorisation |
| 8. la zone autour de soi | pas de choix, « A passer » | aucune zone enregistrée ; question non reposée |
| 9. les cartes par pays | c, la France d'office | accueil `t0`, `first-launch.md` § 3.3 |
| 10. l'accueil qui s'efface | c pour le tuto du lancement, a pour un petit guide permanent | illustrations téléchargées puis effacées (§ 16.3) ; petit guide (question 15) |
| 11. qui voit l'accueil | a, première installation, avec « Revoir l'accueil » | « Revoir l'accueil » rouvre le petit guide (`t7`, `q11-a`) ; son nom est reposé à la question 16 (§ 17) |

### 16.2 Le mode rouge retenu (commit f15ea49)

- **Spec** (`docs/specs/red-night-mode.md`) : l'en-tête donne les choix ; chaque section décrit la variante retenue et
  nomme celles qui ne le sont pas. La carte en négatif (§ 3.5) : chaque calque raster prend `raster-brightness-min` 1 et
  `-max` 0 à la place de l'assombrissement, ce qui donne `1 − c` sur chaque canal ; sous la matrice, la luminosité
  devient `1 − luminosité`, ce que font les aperçus (`invert(1)`, puis la matrice) ; le fond du style passe en noir ;
  `nightPercent` ne joue pas en rouge ; les cartes vectorielles sont à vérifier par la session qui code ; repli : le
  négatif fait par le moteur natif, comme T3. Les traces restent éclaircies. Réglages (§ 3.8) : `nightKind` et
  `redBrightness` seulement ; le bloc « Mode nuit » de Réglages ▸ Affichage n'a qu'un curseur à la fois, la luminosité
  en rouge (la carte en négatif n'est pas assombrie), l'assombrissement avec « Carte sombre » (hors du rouge, la
  luminosité reste celle du téléphone). Tâches : P41.16.6 retirée, critères de P41.16.1, P41.16.2, P41.16.4 et
  P41.16.5 récrits ; décisions 3 à 5 récrites (§ 9).
- **Images** : chaque légende dit « choisi le 2026-12-08 » ou « non retenu ». `q2-reglages` est refaite (plus
  d'interrupteur du lever, un seul curseur, le reste de la page descendu de 66 dp au lieu de 194) et
  `q2-reglages-carte-sombre` ajoutée : **ces deux images sont à montrer à l'utilisateur avant le code**, car aucune
  des deux n'était montrée au moment du choix (question 18, § 17) ; validées le 2026-12-09 (18 a, § 19). `q4-a` et `q4-b` sont posées sur le nouveau bloc.
- **La carte en négatif autour du menu** (`q2-a`, `q12-b`) : `img/menu-carte.jpg` est la carte de
  `premier-lancement-sombre`, la même vue que `menu-mode-nuit-sombre` à pleine luminosité (la carte de cette capture en
  est le produit par 0,4 : vérifié, rapport mesuré 2,499, écart moyen 4,5 sur 255) ; ses + et − sont recouverts de la
  mer unie sur laquelle ils sont posés, ses deux boîtes et 1,5 dp autour rebouchées à partir de la carte voisine. La page
  l'inverse et la coupe à ce que l'écran du menu laisse voir de la carte (classe `negmenu` : les deux boîtes, le panneau
  et la barre, mesurés sur la capture, découpés avec 0,25 dp de marge, coins de 12,25 et 16 dp).
- **Contrôles refaits sur les fichiers livrés** (2026-12-08, après f15ea49) : `q12-b` redonne à 0,01 près les
  contrastes de `red-night-mode.md` § 3.6 pour les textes reposés (titres 4,09:1, deuxièmes lignes 2,85:1,
  « Version » 3,00:1, tuiles 3,78:1, boîtes 4,07 à 4,08:1 et 2,83:1) ; la barre du bas, gardée de la capture, y
  mesurait 4,64:1 dans un cadre décalé de 16 dp, et mesure 4,66 à 4,72:1 au bon endroit, « ToolMap » compris, pour
  4,70:1 calculés (§ 17) ; aucun pixel avec un vert ou un bleu au-dessus de 8 sous la légende de
  `q1-b`, `q4-a` et `q12-b` ; dans `q2-a`, seul le cadre orange (lignes 655 à 707,5 dp) ; dans `q4-b`, seules les
  lignes 0 à 18,5 dp et 900,5 à 904 dp, dessinées par le téléphone.

### 16.3 Les illustrations du tuto (réponse 10 c)

Six images de 1080 × 480 px (le rapport de la place de l'image dans la bulle, 387 × 172 dp), WebP qualité 80 (Pillow),
sauf celle du mode rouge, sans perte (§ 18), faites pour les aperçus à partir d'images du dépôt, par une page HTML de la
session rendue par Chromium à l'échelle 1 ; **551 366 octets en tout (≈ 551 Ko)**, refaites le 2026-12-09 (§ 17 et
§ 18). Depuis la réponse 17 a, les six retenues sont sur des cartes libres, et depuis la réponse 19 a l'étape 3 prend le
schéma des pentes : **472 298 octets (≈ 472 Ko)**. Les trois premières versions marquées « sortie » ci-dessous ont
quitté le dépôt (règle 11, § 19). Chacune porte en bas à droite le crédit de ses cartes, la chaîne `copyright` de leur
source dans `builtin-sources.aqx` (« (c) » écrit « © »), dans une pastille comme celle des crédits de la carte (en rouge
sur noir dans l'illustration du mode rouge, comme ce mode la dessine : lettres en R 229). Aucun nom de personne : les
membres du groupe sont des lettres.

| Fichier | Fait à partir de | Ajouté par la session | Crédit | Octets |
|---|---|---|---|---|
| `illus-imprimer.webp` (sortie, § 19) | `docs/previews/p24-images/emulateur-0.4.76-pdf-jonction.jpg` : une page PDF faite par ToolMap (essai de P24.4 : A4 au 1:25 000, carte IGN, grille MGRS, cartouche ; émulateur en anglais, date « 10/26/26 ») | la page sur un fond uni, avec son ombre ; une règle de 15 cm à l'échelle de la page (21 cm pour 410 px : 19,52 px par cm), posée de biais ; l'étiquette « PDF à 1:25 000 · 1 cm = 250 m » | « © IGN » | 53 762 |
| `illus-partage.webp` | la capture `carte.jpg` de `p41-captures` (Chamonix), recadrée | trois membres A, B et C, chacun avec son chemin en pointillés (celui de B entre par le bord droit, au-dessus du crédit) ; l'étiquette « Groupe · 3 en ligne » (dessin de la session, pas le rendu de ToolMap) | « © OpenStreetMap contributors » | 61 894 |
| `illus-altitude.webp` (sortie, § 19) | `docs/previews/p20-images/impression-sortie-ski-avant-apres.jpg` : le PDF « après » de P20.8, fait avec le favori « Sortie Ski », aujourd'hui « Rando Hiver » (A4 paysage au 1:25 000, position fictive de l'émulateur : l'IGN 25 sous 1550 m, OpenSnowMap au-dessus), recadré | les étiquettes « IGN sous 1550 m » et « Carte de neige au-dessus » | « © IGN · OpenStreetMap contributors (CC-BY-SA) » | 124 478 |
| `illus-couleurs.webp` (sortie, § 19) | `docs/previews/p26/map-ign-scan25.jpg` et `map-ign-plan.jpg` (le même endroit, images des tests du moteur natif) | à gauche le SCAN 25 seul, à droite le Plan IGN posé dessus en « Produit », calculé par la session (cb × cs, la formule du W3C) ; les étiquettes « Normal » et « Fusion : Produit » | « © IGN » | 67 850 |
| `illus-croquis.webp` | `img/z11-carte.jpg` (la carte d'OpenStreetMap au zoom 11 autour de Chamonix, à pleine luminosité, § 1), lignes 1290 à 1770 : sous l'anneau du centre, là où rien n'a été rebouché | trois traits à main levée (une ligne rouge, une zone bleue, une flèche orange), bouts ronds ; l'étiquette « Croquis » | « © OpenStreetMap contributors » | 59 864 |
| `illus-rouge.webp` | l'aperçu `q1-b` (carte en négatif sous le rouge, trace éclaircie), rendu à la densité du téléphone (1080 px de large) | recadré ; le crédit ; vert et bleu mis à 0 (6 au plus, venus de la capture) ; enregistrée sans perte | « © OpenStreetMap contributors », rouge (R 229) sur noir | 183 518 |

Variantes sur cartes libres (question 17 ; planche `illus-libres`), faites de même ; retenues le 2026-12-09 (17 a) :

| Fichier | Fait à partir de | Ajouté par la session | Crédit | Octets |
|---|---|---|---|---|
| `illus-imprimer-libre.webp` | `docs/previews/p37/p37-qgis-ensemble.jpg` : la page OpenStreetMap imprimée par ToolMap pour P37 (essai du PDF géoréférencé), vue dans QGIS à 60 % d'opacité sur les tuiles d'OpenStreetMap, avec la trace GPX (`print-pdf.md` § 9.6) ; la trace d'exemple est celle de la fixture publique `fixtures/gpx/korita-zbevnica.gpx` ; émulateur en anglais, date « 11/10/26 » | la page découpée (x 51 à 1749, y 0 à 1200 : 29,7 × 21 cm), ses marges rendues blanches, traces laissées par QGIS comprises (§ 18), le cadre de la carte laissé tel que QGIS le montre ; la règle de 15 cm à l'échelle de la page et l'étiquette de `illus-imprimer` | « © OpenStreetMap contributors » | 22 894 |
| `illus-altitude-libre.webp` | rien : un schéma dessiné par la session (versant en carte topographique sous 1550 m, en carte de neige au-dessus, courbe de 1550 m en tirets ; route et rivière dans la vallée, deux pistes et une remontée sur la neige) | les étiquettes « Carte topo sous 1550 m », « Carte de neige au-dessus » et « 1550 m » | « Schéma, sans données de carte » | 69 796 |
| `illus-couleurs-libre.webp` | la capture `carte.jpg` de `p41-captures` (OpenStreetMap, x 271 à 809, y 640 à 1120) | à droite, la même carte teintée en orange à 50 % par la formule de « Teinter » (`Blend.tintReference`, orange #FB8C00, intensité par défaut) ; les étiquettes « Normal » et « Teinter : orange · 50 % » | « © OpenStreetMap contributors » | 66 810 |

Question 19 (§ 20.3) : `illus-altitude-pentes.webp`, le schéma des pentes (le même versant, IGN Pentes au-dessus de
1550 m, aux couleurs relevées sur la capture `osm-z14-ign-pentes-100`), 77 318 octets ; retenu le 2026-12-12 (19 a), à
la place du schéma de la neige : ≈ 472 Ko.

Avec les variantes libres et le schéma des pentes (19 a), les six fichiers retenus pèsent 472 298 octets (≈ 472 Ko). La
licence de chaque fond est dans `first-launch.md` § 3.4, vérifiée par la session principale le 2026-12-09 (§ 18).

Les vraies illustrations seront refaites sur l'application codée (les six, réponse 19 a ; captures de l'émulateur réglé
en français, même format, crédit des cartes, règle à l'échelle de la page) et montrées à l'utilisateur ; `tuto-1` n'est
créée qu'après son « oui » sur ces images et son feu vert pour la publication (P41.17.4). Pour la question 10, la place
reste celle mesurée au § 4.1 : rien dans l'APK ; ≈ 472 Ko téléchargés au premier lancement (cartes libres, 17 a ; schéma
des pentes, 19 a), puis effacés.

### 16.4 Les fonctions du tuto (question 13) : ce qui est jugé propre à ToolMap, et pourquoi

Critère : une fonction que l'on ne trouve pas, d'après les documents du dépôt, dans AlpineQuest, que ToolMap recrée, et
utile dès le premier jour. Sources : `docs/PLAN.md` § 1 (« Parité AlpineQuest » et « Nouveautés absentes d'AlpineQuest »,
N1 à N6) et `docs/comparaison-alpinequest-toolmap.md` (relevé d'AlpineQuest sur émulateur). Pas d'AlpineQuest dans
cette session : quand aucun document ne le dit, l'absence n'est **pas vérifiée**, et la question le dit.

Retenues (réponse conseillée 13 a), dans l'ordre du tuto :

1. **Imprimer à l'échelle** (P17, P37) : N4 du plan ; nommée par l'utilisateur. Elle sert avant même la sortie.
2. **Partager sa position** (P13, avec l'alerte du groupe, P22, et les waypoints du groupe, P27) : N1 du plan ; nommée
   par l'utilisateur. Une seule étape pour tout le partage : ses fonctions sont dans le même panneau.
3. **Cartes selon l'altitude** (P20) : nommée par l'utilisateur. Les plages de zoom par calque sont N3 du plan ; la
   condition d'altitude est venue ensuite : absence dans AlpineQuest non vérifiée.
4. **Mélanger les cartes** (P26 : 16 modes de fusion, teinte, contraste) : le plan dit qu'AlpineQuest a des « réglages
   de couleur » des calques (parité n° 2) ; les modes de fusion vont au-delà, mais leur absence dans AlpineQuest n'est
   pas vérifiée. C'est la plus discutable des six.
5. **Croquis** (P28, dessin à main levée) : absence dans AlpineQuest non vérifiée ; dans la comparaison, le panneau du
   drapeau d'AlpineQuest n'a que « Create a placemark » pour créer, mais ce relevé ne cherchait pas le dessin.
6. **Mode nuit rouge** (P41.16) : nouveau dans P41 ; absence dans AlpineQuest non vérifiée ; étape montrée seulement si
   le rouge est codé avant le tuto.

Laissées de côté, une par une :

| Fonction | Raison |
|---|---|
| Itinéraires calculés avec BRouter (P19) | BRouter est une application à part, déjà moteur d'itinéraires hors ligne d'autres applications de cartes (Locus Map et OsmAnd, d'après son [README](https://github.com/abrensch/brouter#readme)) ; ToolMap l'appelle (ADR-064). Au premier jour, il faut encore l'installer (« BRouter n'est pas installé », capture `itineraire-vide` de la branche de base) |
| Cartes hors ligne (cache, zones) | parité n° 3 du plan : AlpineQuest le fait |
| Traces GPX (enregistrement, import, export) | parité n° 4 : AlpineQuest le fait (« Track recorder » dans son panneau de position, comparaison) |
| Grilles UTM et MGRS (P24) | AlpineQuest a des grilles (« Grids density and style » dans ses réglages, comparaison) ; celles de ToolMap sont plus soignées à la jonction des zones, mais c'est un réglage d'expert |
| Baromètre | AlpineQuest a son interrupteur « Barometer » dans le panneau de position (comparaison) |
| Recherche de lieu | AlpineQuest a « Search a location » (comparaison) |
| Assistant d'ajout de carte (N2) | absent d'AlpineQuest d'après le plan, mais il sert le jour où l'on veut une carte de plus, pas au premier contact : « Rando été » et le catalogue suffisent d'abord. Proposé en 13 c |
| Tuiles partagées et cartes multi-zoom (N5) | absentes d'AlpineQuest d'après le plan, mais invisibles : « Rando été » est déjà un favori multi-zoom, on en profite sans rien toucher |
| Menu du point central et ouverture dans une autre application (N6) | absent d'AlpineQuest d'après le plan ; il s'ouvre d'un appui sur l'anneau du centre (G12 de `ui-index.md`) et regroupe beaucoup d'actions : une étape de plus pour peu |
| Mode gants | absent des réglages d'affichage d'AlpineQuest relevés dans la comparaison ; un réglage utile seulement avec des gants, sans rien à montrer sur la carte |

### 16.5 Le tuto conçu (questions 13 et 14)

Détail : `docs/specs/first-launch.md` § 3 ; aperçus `tuto.html`. En bref :

- **Accueil** (`t0`) : « Bienvenue dans ToolMap », les cartes conseillées pour la France (« Rando été » choisie,
  « Changer » pour un autre pays), « Passer le tuto » ou « Faire le tour ». « Passer le tuto » garde la carte
  affichée. La phrase d'accueil : « ce que ToolMap ajoute » (`t0`, réponse 13 a, sans « seul ») ; la variante
  `t0-seul` n'est pas retenue (§ 19).
- **Six étapes** (`t1-a` à `t6`) : à chaque étape, le tuto ouvre lui-même le bon panneau (menu, Position, la fiche de
  la première carte, Traces) ; une bulle en haut donne le chemin, le titre, une phrase et l'illustration ; « Passer le
  tuto » et « Suivant » au pied. Les textes exacts sont dans la spec (§ 3.1) et dans la page.
- **Fin** (`t7`) : Menu ▸ Plus ▸ Guide des fonctions (réponse 16 a), trois touchers numérotés ; « Terminer », qui
  efface les illustrations.
- **Où est quoi** (question 14), trois formes proposées sur la même étape : surbrillance (`t1-a`, **choisie le
  2026-12-09**, 14 a : voile noir à 60 % percé d'un trou arrondi par cible, anneau turquoise de 3 dp, pastilles
  numérotées de 22 dp dans l'ordre des touchers), flèches et surlignement (14 b et 14 c, non retenus ; leurs images
  `t1-b` et `t1-c` sont sorties du dépôt, § 19). Les étapes 2 à 6 et la fin sont faites en surbrillance.
- **Où sont les cibles** : bornes mesurées sur les captures, au centième de dp (commentaire en tête de `tuto.html`) ;
  dans l'application, chaque cible se déclare par `Modifier.tutorialTarget` (spec § 3.2).
- **Sans question** (dans `questions.md`) : « Passer le tuto » et Retour ; « Passer le tuto » garde la carte ; aucune
  autorisation ni zone ; les six illustrations téléchargées puis effacées, et le tuto sans images sans réseau (`g-b`).

### 16.6 Le petit guide permanent (question 15)

Rouvert par Menu ▸ Plus ▸ Guide des fonctions (réponses 11 a et 16 a), dessiné par le code, sans image ni
téléchargement :

- 15 a, **choisie le 2026-12-09** : une page « Où est quoi » à la place du menu (`g-a`) ; une ligne touchée ouvre le bon panneau et
  montre l'endroit, bulle sans image avec « Guide » (retour à la liste) et « OK » (`g-a-2`) ;
- 15 b, non retenu : le tour du premier lancement, refait sans illustrations (`g-b`) ; l'image reste, c'est aussi le
  tuto quand les illustrations n'ont pas pu se télécharger.

### 16.7 Vérifié pour cette étape (sources)

- `.github/workflows/ci.yml`, étape « Publish the Android release » : sautée quand `.conception-privee` existe ;
  sinon elle publie `android-<version>`, « dernière » seulement si c'est la plus haute, et n'efface que des
  publications `android-` (les plus anciennes au-delà des deux plus hautes, jamais la passerelle `android-0.4.231`) ;
  une publication `tuto-1` n'y est jamais touchée.
- `core/src/main/kotlin/fr/toolmap/core/update/AppUpdate.kt`, objet `GitHubReleases` : `API_URL` (les dix
  publications les plus récentes, `per_page=10`), `LATEST_APK_LINK` (`releases/latest/download/ToolMap.apk`,
  ADR-137), `latestApk` (garde les publications qui ne sont pas des brouillons et dont l'étiquette commence par une
  de `APK_TAGS` : `android-`, `debug-`). D'où `--prerelease --latest=false` pour `tuto-1` : sans eux, GitHub pourrait
  en faire la « dernière » publication et le lien de « Partager l'app » ne trouverait plus l'APK ; et une `tuto-N` à
  la fois : dix publications plus récentes que la dernière `android-` la sortiraient de la liste lue
  (`first-launch.md` § 3.4).
- `gradle/libs.versions.toml` (`okhttp-mockwebserver`) et onze fichiers de tests qui s'en servent déjà (dont
  `SourceWizardViewModelTest`, `TileProbeTest`, `ZoneDownloaderTest`) : les critères de P41.17.4 sont faisables avec
  les outils du dépôt.
- `docs/PLAN.md` § 1, `docs/comparaison-alpinequest-toolmap.md`, `docs/specs/ui-index.md` (G12) : § 16.4.
- [README de BRouter](https://github.com/abrensch/brouter#readme) (lu le 2026-12-08) : moteur d'itinéraires hors ligne
  de Locus Map et d'OsmAnd.
- [INDEX.md de la Library](https://github.com/JRRocks/Library/blob/main/INDEX.md), relu le 2026-12-08 au soir : rien
  pour une visite guidée, une mise en avant, une bulle d'aide ou un téléchargement contrôlé par empreinte (§ 12).
- `docs/previews/p41-captures/README.md` de la branche de base (3ca00ec) : 49 captures ajoutées depuis la copie de
  cette branche (f37b4b7), aucune du panneau Traces ; `t5` reste sur la capture de P28 (§ 7).

### 16.8 Fichiers, rendus, CI

- Commits : f15ea49 (mode rouge retenu : `red-night-mode.md`, `nuit-rouge.html`, 15 images dont `menu-carte.jpg`,
  `questions.md`), 3497345 (`tuto.html`, 13 images et 6 illustrations, `accueil.html` et ses 9 images aux légendes
  « non retenu » ou « choisi », `questions.md` : questions 13 à 15), 4bd4729 (`first-launch.md` récrite), puis celui
  de ce rapport (a8ca6e3), avec `t3` refaite : sa légende nommait « Rando Hiver » pour le PDF de l'illustration, qui a
  été fait avec « Sortie Ski » (journal, P20.8) ; seule la légende change.
- Rendus : chaque section de `tuto.html` rendue seule (Chromium, 411 px CSS, échelle 2, palette de 256 couleurs) ;
  légendes tenues dans leurs 78 px ; espaces insécables du français vérifiés dans le source des pages.
  Les images de `accueil.html` refaites pour leurs légendes ne changent que dans la légende (ailleurs, l'arrondi de la
  palette, 1 niveau au plus). L'état actuel du premier lancement est la même capture dans `accueil.html` et
  `tuto.html` (`q6-actuel`) : pas d'image en double.
- CI : chaque push relance le run « CI » et annule le précédent. Runs de f15ea49 (48168377993) et de 3497345
  (48173390753) annulés par le push suivant ; celui de 4bd4729 (48174182896) tournait encore à l'écriture de ce
  rapport, que son push annule à son tour : le dernier run de la conception est celui du commit de ce rapport.
  `.conception-privee` est gardé : la CI ne publie rien.

## 17. Après le contre-essai du 2026-12-09

Message de la session principale, le 2026-12-09 (renvoyé à l'identique après un redémarrage de cette session) :
contre-essai de a8ca6e3 en treize points, puis « Après correction : poussez, ajoutez au rapport un § 17 qui dit ce que
vous avez fait de ces points, puis terminez le rapport par « Conception prête, en attente des choix ». » Elle portera à
l'utilisateur les questions 13 à 16, avec `q2-reglages` (refaite) et `q2-reglages-carte-sombre` (nouvelle) présentées
« à valider » : c'est la question 18. La question 17 (les cartes des illustrations) vient du point 8. « Ne codez
rien » : rien n'est codé.

### 17.1 Les treize points

| Point | Demande | Ce qui est fait | Où, commit |
|---|---|---|---|
| 1 | le sous-titre de la ligne de `q11-a` | « Impression, partage, altitude, croquis… », celui de `t7`, dans le cadre orange | `accueil.html`, `q11-a` ; 9d6353b |
| 2 | le bas du « − » et le joint à 1807 px (825,5 dp) dans `q2-a` et `q12-b` | la barre du bas de la capture est retirée de `img/menu-carte.jpg`, remplacée par la carte en miroir : inversée, elle débordait sur la dernière ligne de carte à la réduction (joint de rouge 135 à 140) ; l'ombre du panneau du menu, le « − » et son ombre sont reposés sans inversion par `img/menu-dessus.png` (modèles d'ombre ajustés sur les captures) : le bas du « − » revient sous le coin du panneau, rouge 25 des deux côtés, comme sur la capture | `nuit-rouge.html`, `q2-a`, `q12-b`, `menu-carte.jpg`, `menu-dessus.png` ; 6298aca |
| 3 | le croquis posé sur le rebouchage, au centre | la carte est prise de `img/z11-carte.jpg` à partir de la ligne 1290, sous l'anneau du centre, où rien n'a été rebouché ; les traits gardent leur dessin | `illus-croquis.webp` ; 9d6353b |
| 4 | « Met tout l'écran en rouge » dans `t1-a`, `t1-b`, `t1-c`, `g-a-2`, `g-b` | le menu de ces aperçus, et celui de `g-a` et `g-a-ajoute`, porte le sous-titre retenu (2 a), comme `t6` | `tuto.html`, 7 images ; 9d6353b |
| 5 | « Rando été » : la première carte est IGN Pentes à 31 % | `first-launch.md` § 3.1 : les étapes 3 et 4 ouvrent la fiche de la première carte comptée depuis le haut (`LayerSheet`), IGN Pentes, d'où « Rando été · 1re carte sur 6 » ; OpenStreetMap n'y est jamais en premier ; l'aperçu, fait sur « Rando Hiver » (« 1re carte sur 5 »), a aussi IGN Pentes en haut | spec |
| 6 | la question 16, le nom de la ligne | a (conseillé) « Guide des fonctions », icône de livre ; b « Revoir le guide » ; c garder « Revoir l'accueil » ; un aperçu par variante | `q16-a`, `q16-b`, `q11-a` (9d6353b) ; `questions.md` ; spec § 3.5 |
| 7 | une phrase d'accueil sans « seul » (question 13) | d'office, « ce que ToolMap ajoute » à l'accueil et « Où trouver ce que ToolMap ajoute » en tête du guide ; « est seul à faire » suppose que l'utilisateur confirme que ces fonctions manquent à AlpineQuest (réponse « 13 a, seul ») | `t0-ajoute`, `g-a-ajoute` (9d6353b) ; `questions.md` ; spec § 3.1 et § 4 |
| 8 | licences et crédits | le crédit des cartes sur chaque illustration, en bas à droite (chaîne `copyright` de `builtin-sources.aqx`), lu aussi par TalkBack ; la licence de chaque fond au § 16.3 et dans `first-launch.md` § 3.4, marquée « à vérifier » (pages des licences non joignables d'ici) ; les variantes sur cartes libres des trois illustrations faites sur le SCAN 25, le Plan IGN ou OpenSnowMap (planche `illus-libres`) ; la question 17 (a, conseillé : des cartes libres partout ; b : garder l'IGN et OpenSnowMap si leurs conditions le permettent) | 9 illustrations, `illus-libres` (9d6353b) ; spec § 3.4 ; `questions.md` |
| 9 | `tuto-1` | spec § 3.4 et P41.17.4 : `tuto-1` n'est créée qu'après le « oui » de l'utilisateur sur les six images refaites et son feu vert pour la publication ; `--prerelease --latest=false` ; l'étape « Publish the Android release » de `ci.yml` citée par son nom ; l'accumulation des `tuto-N` expliquée (§ 17.2) ; critère ajouté : la recherche de mises à jour trouve l'APK quand `tuto-1` est la plus récente des publications | spec § 3.4, § 6, § 8 ; § 8 et § 16.7 de ce rapport |
| 10 | les vraies illustrations | P41.17.4 : émulateur réglé en français (les pages des aperçus portent la date à l'anglaise, « 10/26/26 » et « 11/10/26 »), règle à l'échelle de la page ; dans les aperçus, la règle y est déjà : 15 cm à 19,52 px par cm, la page A4 paysage faisant 410 px de haut | spec § 6 ; `illus-imprimer`, `illus-imprimer-libre` (9d6353b) |
| 11 | les couleurs du thème | `nuit-rouge.html` : textes et commandes redessinés aux couleurs de `Theme.kt` (`onSurface`, `onSurfaceVariant` #A9BAC1 en thème sombre, `outline`, `onSecondaryContainer`, `primary`, `shell`) et non plus à celles lues sur les JPEG (ce que le § 15 en disait ne vaut plus) ; `tuto.html` : sous-titres du menu en #506169, `onSurfaceVariant` du thème clair | `q2-a`, `q2-a-off`, `q2-b`, `q2-c`, `q2-reglages`, `q2-reglages-carte-sombre`, `q4-a`, `q4-b`, `q12-b` (6298aca) ; images du tuto (9d6353b) |
| 12 | l'espace de « 1:25 000 » | espace insécable dans la bulle de l'étape 1 et dans les illustrations (aussi « 250 m », « 1550 m ») ; la spec demande ` ` dans `strings.xml`, comme l'écrit `PrintFormat.scale` | `tuto.html`, illustrations (9d6353b) ; spec § 3.1 |
| 13 | petites corrections | une par une, ci-dessous | |

Point 13 :

- **`t4`** : sous une bulle plus courte, la bande de la fiche se voyait à moitié. Les bulles des étapes ont maintenant
  toutes la même hauteur (trois lignes de texte réservées) et la spec le demande (`minLines = 3`, § 3.2, critère de
  P41.17.3) : les boutons ne bougent plus d'une étape à l'autre.
- **« ▸ »** : espace insécable de chaque côté, dans les pages (« Réglages ▸ Affichage » ne se coupe plus à la flèche) et
  dans la spec (§ 3.1, ` ` dans `strings.xml` ; critère de P41.17.3 en mode gants).
- **Légende de `g-a`** : « g-a-2 » ne se coupe plus au trait d'union.
- **« À 0,01 près »** : vrai pour les textes reposés seulement. Le cadre de « Cartes » du contrôle était décalé de
  16 dp (120 à 165 dp au lieu de 136 à 171,5 dp). Au bon endroit, sur `q12-a` comme sur `q12-b` : « Menu » 4,67,
  « Cartes » 4,68, « Traces » 4,66, « Position » 4,69 et « ToolMap » 4,72:1, cœurs de 253 à 255 et fonds de 45 à 46,
  pour 4,70:1 calculés : ces mots viennent tels quels de la capture JPEG. Corrigé au § 4.3, au § 15 (ligne de la
  barre), au § 16.2, dans la question 12 et dans `red-night-mode.md` § 3.6.
- **Question 3 a** : elle renvoyait à l'interrupteur du lever dans `q2-reglages`, retiré depuis la réponse 3 d ; elle le
  dit maintenant.
- **Légende de `t0`** : avec « Rando été », IGN Pentes à 31 % s'ajoute à OpenStreetMap à ce zoom (la capture n'a
  qu'OpenStreetMap).
- **Légende de `t3`** : « Sortie Ski » (aujourd'hui « Rando Hiver »).
- **« Passer »** devient **« Passer le tuto »** : le libellé dit qu'il ferme tout le tuto (« l'option skip tout » de la
  réponse 6), et les légendes le disent ; de même dans la spec, les questions et ce rapport.

Pour information, « Mode gants » qui coupe « 20 / % » dans la capture de Réglages : rien de fait, comme demandé (le
constat est au § 5).

### 17.2 `tuto-1` et les `tuto-N` qui s'accumulent

La recherche de mises à jour lit les dix publications les plus récentes (`GitHubReleases.API_URL`, `per_page=10`), puis
n'en garde que les `android-` et `debug-` ; la CI n'efface aucune `tuto-N`. Chaque nouvelle version publiée par la CI
passe devant les `tuto-N` déjà là : une `tuto-N` ne précède l'APK que de sa création à la version suivante, et il en
faudrait dix créées d'affilée pour sortir la dernière `android-` de la liste lue. Règles écrites dans la spec (§ 3.4) :
une `tuto-N` à la fois, créée dans la session qui pousse le code qui la lit ; une `tuto-N` qu'aucune des versions
gardées par la CI ne lit plus peut s'effacer ; une version plus ancienne installée ensuite (archive du Drive, par
exemple) fait alors son tuto sans images, et l'échec se signale comme prévu (`tutorial.download`).

### 17.3 Ce qui a changé dans les textes

- `questions.md` : en-tête (questions 13 à 18 en attente) ; « Passer le tuto », crédits et `tuto-1` dans « Sans
  question » ; question 2 (« à valider : question 18 ») ; question 3 a ; question 12 (« à 0,01 près ») ; aperçu du tuto
  (sous-titre du menu, nom de la ligne) ; question 13 (la phrase) ; questions 16, 17 et 18, nouvelles ; tableau des
  images (`t0-ajoute`, `g-a-ajoute`, `q16-a`, `q16-b`, `illus-libres` et les variantes libres ; `q2-reglages` et
  `q2-reglages-carte-sombre` « à valider »).
- `docs/specs/first-launch.md` : en-tête (questions 13 à 17) ; § 1 ; § 3.1 (phrase, « Rando été », textes) ; § 3.2
  (« Passer le tuto », bulle de hauteur fixe, crédit lu par TalkBack) ; § 3.3 ; § 3.4 (poids, crédit, licences, fonds
  libres, accord avant `tuto-1`, étape « Publish the Android release », accumulation des `tuto-N`, effacement) ; § 3.5
  (question 16) ; § 4 (sous-titre du guide) ; § 6 (P41.17.2 à P41.17.5) ; § 8 (décision 2).
- `docs/specs/red-night-mode.md` § 3.6 : « à 0,01 près » pour les textes reposés ; « ToolMap » et la barre, 4,66 à
  4,72:1 pour 4,70:1 calculés.
- Ce rapport : § 1, § 4.1, § 4.3, § 5 (les crédits abrégés de la carte, constat), § 6, § 7 (licences non vérifiées),
  § 8, § 16.1 à § 16.7, et ce § 17.

### 17.4 Rendus, contrôles, CI

- Rendus : les sections refaites de `tuto.html` (`t0`, `t0-ajoute`, `t1-a`, `t1-b`, `t1-c`, `t2` à `t7`, `g-a`,
  `g-a-ajoute`, `g-a-2`, `g-b`, `illus-libres`), de `accueil.html` (`q11-a`, `q16-a`, `q16-b`) et de `nuit-rouge.html`
  (`q2-a`, `q2-a-off`, `q2-b`, `q2-c`, `q2-reglages`, `q2-reglages-carte-sombre`, `q4-a`, `q4-b`, `q12-b`), par
  Chromium, 411 px CSS à l'échelle 2 ; légendes tenues dans leurs 78 px ; espaces insécables vérifiés dans le source des
  pages ; illustrations à 1080 × 480 px, WebP 80.
- Contrôles sur les fichiers livrés : contrastes de `q12-a` et `q12-b` (point 13) ; vert et bleu au-dessus de 8,
  seulement dans le cadre orange de `q2-a` et les barres du téléphone de `q4-b`.
- CI : le run de 6298aca (48218572033) a été annulé par le push de 9d6353b ; celui de 9d6353b (48222210068) tournait
  encore à l'écriture de ce rapport, et le push de ce rapport l'annule s'il n'est pas fini : le dernier run de la
  conception est celui du commit de ce rapport. `.conception-privee` est gardé : la CI ne publie rien.

## 18. Après le deuxième contre-essai du 2026-12-09

Message de la session principale, le 2026-12-09 : contre-essai de 00c37b3 ; ce qui est conforme (sous-titre de `q11-a`,
« − » et joint, ni vert ni bleu, contrastes de `q12-b`, croquis, sous-titre du menu dans `t1-*`, `g-a-2`, `g-b` et `t6`,
« Rando été · 1re carte sur 6 », questions 16 à 18, crédits pris de `builtin-sources.aqx`, `tuto-1` et `ci.yml`, règle,
couleurs du thème, 1:25 000 dans les images, bulles de hauteur fixe, « Passer le tuto », rien de cassé, rien de privé),
neuf points à corriger, les licences vérifiées, puis « Après correction : poussez, ajoutez au rapport un § 18 qui dit ce
que vous avez fait de ces points, puis terminez le rapport par « Conception prête, en attente des choix ». » Rien n'est
codé dans l'application.

### 18.1 Les neuf points

| # | Remarque | Fait |
|---|---|---|
| 1 | `illus-imprimer-libre` : trait gris en diagonale au coin bas gauche de la page, (250,423)–(262,433) sur 1080 × 480, reste de QGIS | les marges de la page rendues blanches hors du cadre de la carte, des étiquettes de la grille, des cartouches et du crédit : le trait du coin bas gauche, et d'autres traces de QGIS à peine visibles le long des quatre bords (6 473 pixels en tout) ; l'illustration et la planche `illus-libres` refaites |
| 2 | `illus-rouge` (dans `t6`) : crédit à 2,9:1 au cœur des lettres (3,4:1 au plus), abîmé par la compression (vert jusqu'à 45, bleu jusqu'à 53) | lettres en R 229 (#E50000), la valeur d'`onSurface` sous la matrice ; vert et bleu mis à 0 dans toute l'image (6 au plus, venus de la capture) ; enregistrée **sans perte** : 183 518 octets au lieu de 27 710. Mesuré dans le fichier livré (méthode du § 17) : cœur des lettres R 229, fond R 5, **4,30:1** ; vert et bleu à 0 partout. Un texte en R 229 ne dépasse pas 4,33:1, même sur du noir : c'est le contraste des textes `onSurface` du mode rouge, gardé par le choix 12 b (4,06 à 4,10:1 sur les boîtes de la carte, `red-night-mode.md` § 3.6). `t6` refaite |
| 3 | les images « conseillées » portent la phrase « seul » : `g-a` (« Où sont les fonctions propres à ToolMap ») ; la légende de `t0` ne dit pas que sa phrase est la variante | contenus échangés : `t0` et `g-a` portent la phrase d'office (« ce que ToolMap ajoute », « Où trouver ce que ToolMap ajoute ») ; la variante passe dans `t0-seul` et `g-a-seul`, qui remplacent `t0-ajoute` et `g-a-ajoute` (effacés), avec « variante « seul », question 13 » dans leur légende. Question 13, liste du tuto et tableau des images de `questions.md`, `first-launch.md` (§ 3.1, § 4) et ce rapport (§ 1, § 6, § 16.5) suivent |
| 4 | crédit d'`illus-partage` en haut à droite, alors que `questions.md`, `first-launch.md` et ce rapport (deux fois) disent « en bas à droite » | crédit descendu en bas à droite ; le chemin de B entre maintenant par le bord droit, au-dessus du crédit, au lieu de partir du bas ; `t2` refaite. Les quatre endroits cités disent juste, et l'exception est retirée du tableau du § 16.3 |
| 5 | `q11-a`, `q16-a` et `q16-b` gardent l'ancien sous-titre « Assombrit la carte à 60 % » | « Met tout l'écran en rouge » (#506169) redessiné dans les trois images, comme le modèle `menu-rouge` de `tuto.html` ; aussi dans le modèle `menu-plus-revoir` de `t7`, où la bulle le cache (image inchangée). Liste de `first-launch.md` § 3.1 complétée : `t1-*`, `t6`, `t7`, `g-a`, `g-a-seul`, `g-a-2`, `g-b`, `q11-a`, `q16-a`, `q16-b` |
| 6 | `illus-couleurs-libre` ne montre qu'une carte, alors que `t4` dit « Superposez deux cartes » | dit dans la question 17 a, sur la planche (texte de l'étape 4) et dans la spec (§ 3.4, P41.17.4) : la variante à deux cartes libres en « Produit », OpenStreetMap et IGN Pentes, se fera sur l'application codée. Pas d'image à deux cartes ici : les serveurs de tuiles (data.geopf.fr, tile.openstreetmap.org, OpenTopoMap) ne répondent pas depuis la session (revérifié ce jour), et le dépôt n'a pas de seconde carte libre du même endroit |
| 7 | espaces insécables manquantes dans les sources | `tuto.html` : « 1550 m » de la bulle de `t3` écrit `1550&nbsp;m` (sa légende avait déjà l'espace insécable) ; `nuit-rouge.html` et `accueil.html` : le script de la page met une espace insécable de chaque côté de « ▸ », comme celui de `tuto.html` ; les trois scripts : aussi entre un nombre et son unité (m, km, dp, sp, px, Ko, Mo, Go) et dans « 25 000 » ; `questions.md` : « 1:25 000 », deux fois ; `first-launch.md` § 3.1 : la règle dit aussi « entre un nombre et son unité », et note que `route_zone_resize_hint` (« 50 m à 2 km ») ne le fait pas : l'application n'est pas touchée. Toutes les sections des trois pages rendues de nouveau : aucune autre image ne change, les coupures de ligne restent les mêmes |
| 8 | titre de la planche | « 17 a (conseillé) · illustrations sur cartes libres » |
| 9 | goutte de « Écran rouge » de `q2-c` en #0E1C21 | #122027, comme les autres icônes du menu ; `q2-c` refaite |

### 18.2 Les licences vérifiées

Reportées dans `first-launch.md` § 3.4 à la place de « à vérifier », avec les sources données par la session
principale : le SCAN 25 de l'IGN n'est pas libre (« Licence de Reproduction Graphique », « Conditions de licences » du
21 juillet 2021 modifiées le 26 mars 2026 ; barème annexé à la décision n° 2021-295 du 30 juin 2021 ; tolérance de la
FAQ de l'IGN, écrite pour cartes.gouv.fr) ; IGN Pentes est libre (Licence Ouverte Etalab 2.0, décision n° 2021-295,
article 1 ; son crédit doit gagner la date de mise à jour des données) ; OpenSnowMap ne permet ses tuiles de pistes que
sur un site, ne partage pas son fond de carte, et le style des pistes est sous CC BY-NC-SA 4.0 ; OpenStreetMap est sous
ODbL (« © OpenStreetMap », mention de l'ODbL et lien vers openstreetmap.org/copyright). La question 17 les résume ; 17 b
dit la conséquence : sans l'accord de l'IGN ou de l'auteur d'OpenSnowMap, les illustrations sur le SCAN 25 ou sur le
fond d'OpenSnowMap ne peuvent pas être publiées dans `tuto-1`. Les variantes libres se feront sur OpenStreetMap et IGN
Pentes ; OpenTopoMap, non vérifiée, n'y est plus proposée. Les crédits de `builtin-sources.aqx` (OpenSnowMap non nommé,
IGN Pentes sans date) relèvent de la question des licences de toute l'application, posée par la session principale à
l'utilisateur.

### 18.3 Ce qui a changé dans les textes

- `questions.md` : « Sans question » (poids, illustration du mode rouge sans perte) ; question 8 et liste de la question
  13 (« 1:25 000 ») ; liste du tuto (`t0`, `t0-seul`) ; question 13 (images de la phrase) ; question 17 (conditions
  vérifiées ; 17 a : altitude sur OpenStreetMap et IGN Pentes, une seule carte à l'étape 4 dans la planche ; 17 b : la
  conséquence) ; tableau des images.
- `docs/specs/first-launch.md` : en-tête ; § 3.1 (accueil, phrase, sous-titre du mode nuit, règle des espaces
  insécables) ; § 3.4 (poids, illustration du mode rouge sans perte, crédit rouge, licences vérifiées et conséquence,
  fonds libres) ; § 4 (sous-titre du guide) ; § 6 (P41.17.4).
- Ce rapport : § 1, § 2, § 4.1, § 6, § 7 (licences), § 8 (P41.17.2), § 16.3, § 16.5, et ce § 18. Les § 13 à § 17 restent
  tels quels : ils racontent les contre-essais précédents, avec les noms de fichiers de l'époque (`t0-ajoute`,
  `g-a-ajoute`).

### 18.4 Rendus, contrôles, CI

- Rendus : les 48 sections de `tuto.html`, `nuit-rouge.html` et `accueil.html`, par Chromium, 411 px CSS à l'échelle 2,
  comparées aux images livrées après la palette de 256 couleurs : changent `t0`, `t0-seul`, `g-a`, `g-a-seul`, `t2`,
  `t6`, `illus-libres`, `q11-a`, `q16-a`, `q16-b` et `q2-c` ; les autres sont identiques au pixel près. Légendes tenues
  dans leurs 78 px dans les trois pages. Illustrations refaites à 1080 × 480 px : `illus-imprimer-libre` et
  `illus-partage` en WebP 80, `illus-rouge` sans perte.
- Commits : d967012 (images et pages), puis celui de ce rapport (textes). `.conception-privee` est gardé : la CI ne
  publie rien.
- CI : le run de 00c37b3 (48224478739) a fini vert, contrôle sur l'émulateur compris, publication sautée ; celui de
  d967012 (48246621229) tournait encore à l'écriture de ce rapport, et le push de ce rapport l'annule s'il n'est pas
  fini : le dernier run de la conception est celui du commit de ce rapport.

Conception prête, en attente des choix

## 19. Après les choix du 2026-12-09 : conception arrêtée

Message de la session principale du 2026-12-09 : les réponses de l'utilisateur aux questions 13 à 18 et aux questions
des licences des cartes, la règle 11 du plan (`docs/plan-propositions-2026-12.md`, § 2, ae2e726 sur la branche de base :
« Aucune image nouvelle ne montre le SCAN 25 de l'IGN : les aperçus se font sur des cartes libres (OpenStreetMap, IGN
Pentes), captures de l'application comprises, et les fichiers qui le montrent sortent du dépôt (l'historique les
garde) »), puis : « Retire de ta branche (git rm) les images qui le montrent, refais sur des cartes libres
(OpenStreetMap, IGN Pentes) celles qui restent utiles, et liste-les dans rapport.md » ; « tes illustrations provisoires
faites sur le SCAN 25 (impression, altitude, couleurs) et les écrans qui les montrent sortent de ta branche ; garde la
planche des illustrations libres » ; « s'il te faut des captures de l'application sur des cartes libres, demande-les
dans rapport.md, je les prends sur l'émulateur » ; « Suite : aligne la spec et les aperçus, pousse, et termine
rapport.md par « Conception arrêtée, en attente du feu vert pour le code ». Pas de code avant mon ordre. » Rien n'est
codé dans l'application.

### 19.1 Les réponses et ce qu'elles changent

| Question | Réponse, mot pour mot | Ce qui change |
|---|---|---|
| 13. les fonctions du tuto | « a, les six, environ une minute » ; la session principale précise : « Pas de « seul » dans la précision de la 13 : l'accueil garde « ce que ToolMap ajoute » et le guide « Où trouver ce que ToolMap ajoute » » | les six étapes `t1-a` à `t6` ; `t0` et `g-a` retenues ; `t0-seul` et `g-a-seul` marquées « non retenue » |
| 14. comment montrer où est quoi | « a, surbrillance, le reste assombri » | `t1-a` retenue ; `t1-b` et `t1-c` sorties du dépôt (§ 19.2) |
| 15. le petit guide permanent | « a, la page « Où est quoi » » | `g-a` et `g-a-2` retenues ; `g-b` reste : c'est le tuto sans images |
| 16. la ligne du guide dans « Plus » | « a, « Guide des fonctions » » | `q16-a` retenue ; `t7` refaite (§ 19.3) ; `q11-a` et `q16-b` marquées « non retenu » |
| 17. les cartes des illustrations | « a, cartes libres partout » | les trois illustrations libres remplacent les premières versions (§ 19.2, § 19.3) |
| 18. les réglages du mode nuit | « a, les deux images conviennent » | `q2-reglages` et `q2-reglages-carte-sombre` validées ; P41.16.5 n'attend plus d'aperçu |
| licences, 1 | « 1. les images avec le SCAN 25 : a, retirer, refaire sur cartes libres » | § 19.2 et § 19.3 |
| licences, 2 | « 2. le SCAN 25 dans l’application : pas de choix — les clés sont ouvert depuis 2025, revérifie » | rien dans cette conception : la carte reste dans l'application, la session principale revérifie les conditions de l'IGN (`first-launch.md` § 3.4) |
| licences, 3 | « 3. OpenSnowMap : pas de choix — ne change rien » | « SnowBase Map » ne change pas dans l'application ; aucune illustration ne la montre plus |

### 19.2 Les images sorties du dépôt (`git rm`)

Relevées image par image : les illustrations d'après leurs sources (§ 16.3), les aperçus d'après les fichiers qu'ils
chargent, les captures de `p41-captures` une à une.

| Fichier | Ce qu'il montrait | Remplacé par |
|---|---|---|
| `p41-interface/img/illus-imprimer.webp` | une page PDF au 1:25 000 sur la carte de l'IGN (le SCAN 25 à cette échelle), « © IGN » | `illus-imprimer-libre.webp` : la page OpenStreetMap imprimée par ToolMap pour P37 |
| `img/illus-altitude.webp` | le SCAN 25 sous 1550 m, le fond d'OpenSnowMap au-dessus | `illus-altitude-libre.webp`, un schéma ; la vraie image, sur OpenStreetMap et IGN Pentes, à P41.17.4 |
| `img/illus-couleurs.webp` | le SCAN 25, et le Plan IGN posé dessus en « Produit » | `illus-couleurs-libre.webp` : OpenStreetMap, puis teintée ; deux cartes libres en « Produit » à P41.17.4 |
| `img/t1-b.png`, `img/t1-c.png` | les flèches (14 b) et le surlignement (14 c), avec `illus-imprimer` dans la bulle | rien : non retenues |
| `p41-captures/fiche-ign-pentes.jpg` | la fiche du calque « IGN Pentes (montagne) » de « Rando Hiver », le SCAN 25 autour | fond de `t3` et `t4` : `img/fiche-calque-osm.jpg` (§ 19.3) ; capture neuve demandée (§ 19.4) |
| `p41-captures/rando-hiver-z14.jpg` | la carte avec « Rando Hiver » au zoom 14, près d'Argentière | rien : aucun aperçu ne la charge (la même vue que la fiche, sans elle : elle a servi à vérifier l'ombre du panneau, § 19.3) |
| `p41-captures/cartes-et-calques-rando-hiver.jpg`, `conditions-zoom-altitude-et-ou.jpg`, `conditions-snowbase.jpg`, `dialogue-zoom-du-calque.jpg`, `croquis-forme-zone.jpg` | Cartes et calques, Conditions d'affichage (deux fois), la fenêtre « Zoom du calque », l'outil Forme du croquis, avec « Rando Hiver » : le SCAN 25 derrière ou autour | rien : aucun aperçu ne les charge |

Les captures de `p41-captures` ont été ajoutées à cette branche par f37b4b7 (copiées de la branche de base) : par
rapport au point de départ (c28eaa1), cette branche les ajoute. Restées ici, une fusion dans
`conception/groupes-hierarchiques` les remettrait, alors que la session principale les y a retirées (8554efb, avec huit
autres captures que cette branche n'a pas) ; elles sortent donc d'ici aussi. Les 37 autres captures du dossier ne
montrent pas le SCAN 25 : revues ici une à une, et gardées aussi par la session principale (8554efb). À 2f9dfa8, le
`README.md` du dossier n'était pas touché ici : les deux branches l'avaient ajouté chacune de leur côté, avec des
contenus différents, et celui de cette branche décrivait encore les sept captures retirées ; à la fusion, la session
principale devait garder le README de la branche de conception (mis à jour par 8554efb). Depuis 2991e85, le dossier est
repris tel quel de la branche de base, README compris (§ 20.4).

Hors du dossier de cette session, 8554efb a aussi retiré de la branche de base les images plus anciennes qui servaient
ici (liste complète : `docs/previews/IMAGES-RETIREES.md` de la branche de base) : `p28/emu-tuile.jpg` (une carte de
l'IGN autour du panneau Traces ; `t5` n'en garde que le panneau, § 19.3) et les sources des premières illustrations,
`p24-images/emulateur-0.4.76-pdf-jonction.jpg`, `p20-images/impression-sortie-ski-avant-apres.jpg` et
`p26/map-ign-scan25.jpg`. Cette branche, partie de c28eaa1, les avait encore sans y toucher ; elle ne les a plus depuis
la fusion de la branche de base (b011223, § 21.4). Aucune page de cette session ne les charge. `p26/map-ign-plan.jpg`
(le Plan IGN, compté parmi les cartes libres dans cette liste, « IGN Plan v2 ») reste.

### 19.3 Les images refaites

| Image | Avant | Maintenant |
|---|---|---|
| `t1-a` | la bulle avec `illus-imprimer` (une page de l'IGN) | la bulle avec `illus-imprimer-libre` |
| `t3` | fond `fiche-ign-pentes` (le SCAN 25 autour de la fiche), `illus-altitude` | fond `img/fiche-calque-osm.jpg`, `illus-altitude-libre` |
| `t4` | le même fond, `illus-couleurs` | fond `img/fiche-calque-osm.jpg`, `illus-couleurs-libre` |
| `t5` | fond `p28/emu-tuile.jpg` (une carte de l'IGN autour du panneau) | fond `img/traces-panneau-osm.jpg` |
| `t7` | « Revoir l'accueil », flèche de relecture | « Guide des fonctions », icône de livre (le modèle `menu-plus-guide` de `tuto.html`, avec le symbole de `q16-a`) |

Légendes seules (choisi, non retenu, nom de la ligne) : `t0`, `t0-seul`, `g-a`, `g-a-seul`, `g-a-2`, `g-b` et
`illus-libres` (`tuto.html`) ; `q11-a`, `q16-a` et `q16-b` (`accueil.html`) ; `q2-reglages` et
`q2-reglages-carte-sombre` (`nuit-rouge.html`). La nouvelle légende, ramenée à la palette de l'ancienne image, est
posée sur ses 78 px (156 lignes à l'échelle 2) : dessous, les pixels sont ceux de l'image d'avant, sans un écart.
Inchangées : `q6-actuel`, `t2`, `t6`, et les autres images de `nuit-rouge.html` et d'`accueil.html`.

Comment sont faits les deux fonds (outil de la session) : le panneau de la capture (la fiche du calque ; le panneau
Traces de P28) est découpé à son bord, coins arrondis compris (couverture calculée sur 6 × 6 points par pixel ; au
bord, couleurs reprises des pixels intérieurs voisins), puis posé sur la capture `carte.jpg` (OpenStreetMap à
Chamonix, avec ce que l'application dessine sur la carte ; ramenée à 450 × 1000 px pour le panneau de P28). Autour, la
carte est assombrie par l'ombre du panneau, refaite par le modèle mesuré sur le panneau du menu : deux copies floues du
panneau, décalées vers le bas (5,8 % d'opacité, 0,08 dp, flou de 2,05 dp ; 20,1 %, 10,95 dp, 6,77 dp), vérifié sur la
paire `fiche-ign-pentes` / `rando-hiver-z14` (la même vue, avec et sans la fiche). La barre du bas est celle de la
capture ; le « − » qui dépasse sous le coin de la fiche est celui de `carte.jpg`. JPEG qualité 90, sans
sous-échantillonnage des couleurs. Les légendes de `t3`, `t4` et `t5` le disent.

### 19.4 Captures demandées à la session principale

Pour remplacer les deux fonds composés par de vraies captures sur cartes libres (thème clair, 0.4.293 ou plus,
1080 × 2400 px, comme les autres captures de `p41-captures`) :

1. **La fiche de la première carte de « Rando été »** (IGN Pentes, « Rando été · 1re carte sur 6 »), ouverte depuis
   Cartes, les lignes « Conditions d'affichage » et « Couleurs » visibles comme dans `fiche-ign-pentes` : à la vue du
   premier lancement (France, 46,5° N, 2,5° E, zoom 5), où « Rando été » ne montre qu'OpenStreetMap et IGN Pentes, ou
   ailleurs au zoom 8 au plus (`Workspaces.randoEte` : OpenTopoMap aux zooms 9 à 11, non vérifiée ; le SCAN 25 aux
   zooms 12 à 17). C'est aussi la fiche qu'ouvriront les étapes 3 et 4 du tuto (`first-launch.md` § 3.1). Pour `t3` et
   `t4`.
2. **Le panneau Traces** (onglet Traces), la tuile « Croquis » visible, sur OpenStreetMap (la vue de `carte.jpg`, par
   exemple). Pour `t5`, à la place du panneau de P28 (§ 7).

Une fois ces captures dans `p41-captures`, `t3`, `t4` et `t5` se refont dessus (cibles mesurées de nouveau) ; d'ici
là, les fonds composés du § 19.3 en tiennent lieu. Captures prises le 2026-12-09 (4fde72b) : § 20.4.

### 19.5 Ce qui a changé dans les textes

- `questions.md` : en-tête ; « Sans question » (poids, crédits) ; question 2 (images validées) ; réponses du 2026-12-09
  aux questions 13 à 18 et aux questions des licences, mot pour mot, chacune avec ce qui est retenu ; question 11 (le
  nom de la ligne) ; liste du tuto ; tableau des images.
- `docs/specs/first-launch.md` : en-tête (conception arrêtée) ; § 1 (réponses du 2026-12-09) ; § 3.1 (accueil sans
  « seul », fin « Guide des fonctions », illustrations libres, fond des étapes 3 et 4) ; § 3.2 (14 a) ; § 3.4 (poids,
  licences : ce que chaque fond garde après 17 a) ; § 3.5 (« Guide des fonctions », icône de livre `menu_book`) ; § 4
  (15 a) ; § 6 (P41.17.1, P41.17.3, P41.17.4, P41.17.5).
- `docs/specs/red-night-mode.md` : en-tête, § 3.8 et P41.16.5 : `q2-reglages` et `q2-reglages-carte-sombre` validées
  (18 a).
- Les pages : `tuto.html` (en-tête, symbole du livre, modèle `menu-plus-guide`, sections `t1-b` et `t1-c` retirées,
  fonds de `t3`, `t4` et `t5`, illustrations libres, légendes) ; `accueil.html` et `nuit-rouge.html` (en-tête,
  légendes).
- Ce rapport : en-tête, § 1, § 2, § 4.1, § 6, § 7, § 8, § 10, § 16.2, § 16.3, § 16.5, § 16.6, et ce § 19. Les § 13 à
  § 15, § 17 et § 18 restent tels quels : ils racontent les contre-essais, avec les noms et les choix de l'époque.

### 19.6 Rendus, contrôles, CI

- Rendus par Chromium (411 px CSS, échelle 2), puis palette de 256 couleurs : `t1-a`, `t3`, `t4`, `t5` et `t7` ; les
  légendes seules comme dit au § 19.3. Les 47 sections des trois pages (15 dans `tuto.html`, 13 dans `accueil.html`,
  19 dans `nuit-rouge.html`) gardent leur légende dans ses 78 px ; chaque image qu'une page charge existe, et aucune ne
  charge un fichier sorti du dépôt.
- Commit : 2f9dfa8 (images sorties du dépôt et refaites, pages, specs, questions, rapport).
  `.conception-privee` est gardé : la CI ne publie rien.
- CI : le run de 0d94793 (48247611897) a fini vert, contrôle sur l'émulateur compris (« Check the APK on an
  emulator »), publication sautée (« Publish the Android release » : skipped) ; celui de 2f9dfa8 (48306072155) de
  même.

À 2f9dfa8, ce rapport se terminait par « Conception arrêtée, en attente du feu vert pour le code » ; le contre-essai
de ce commit a rouvert la conception (§ 20).

## 20. Après le contre-essai de 2f9dfa8 : légendes, question 19, captures

Message de la session principale du 2026-12-09, après son contre-essai de 2f9dfa8 : rien à redire aux réponses 13 à
18 (mot pour mot et appliquées), à l'absence de « seul » dans ce qui est retenu, aux 47 légendes, aux licences (plus
de SCAN 25 ni d'« IGN Cartes »), aux liens, aux images refaites (seul ce qui était annoncé a changé), aux montages
(présentés comme tels) ni à la vie privée ; huit points à reprendre, et deux captures prises sur l'émulateur pour
refaire `t3`, `t4` et `t5` (§ 19.4) : « le montage d'aujourd'hui a un défaut (fiche-calque-osm.jpg : la fiche dit
« IGN Pentes (montagne) · Actif au zoom 14 · Opacité 30 % » alors que la carte dessous est OpenStreetMap seule, sans
IGN Pentes, à 1:42,071, soit un niveau de zoom d'écart) qui partira avec ». Puis : « Suite : corrige 1 à 8 tout de
suite ; refais t3, t4 et t5 quand je t'ai donné le commit des captures ; puis pousse et termine rapport.md par
« Conception prête, en attente des choix » […]. Pas de code avant mon ordre ». Rien n'est codé dans l'application.

### 20.1 Les huit points

| Point | Constat de la session principale | Fait |
|---|---|---|
| 1 | `p41-captures/README.md` : chacune des deux branches l'a ajouté, avec des contenus différents, et celui de cette branche décrit encore les sept captures retirées ; le § 1 et le § 19.2 disaient « fichiers identiques, donc rien à fusionner » | le § 1 et le § 19.2 l'ont dit ainsi (26a3933) : les mêmes captures, deux README ; à la fusion, la session principale garde celui de la branche de conception. Puis, avec les captures de 4fde72b, le dossier est repris tel quel de la branche de base, README compris (§ 20.4) : il ne diverge plus |
| 2 | étape 3 : la bulle dit « la neige dès 1550 m », mais l'image prévue met OpenStreetMap sous 1550 m et IGN Pentes au-dessus, qui n'est pas une carte de neige, et le schéma dit « Carte de neige au-dessus » | la question 19, avec un aperçu par variante (§ 20.3) |
| 3 | `q2-reglages` : la date de la légende coupée en fin de ligne (« validé le 2026- » / « 12-09 (18 a) ») | dans les trois pages, le script de la page met chaque date (aaaa-mm-jj) dans un `span` insécable (`white-space: nowrap`) ; légende de `q2-reglages` refaite : « 2026-12-09 (18 a) » passe entière à la ligne suivante |
| 4 | la réponse 2 des licences citée avec une apostrophe droite (« dans l'application ») | ’ (U+2019), comme dans le message, aux trois endroits : `questions.md`, `first-launch.md` § 1, ce rapport § 19.1 |
| 5 | le retrait de `t1-b` et `t1-c` n'était dit que dans un commentaire de `tuto.html` | légende de `t1-a` : « 14 b et 14 c, non retenues, retirées » ; pour tenir dans ses 78 px, la phrase « « Passer le tuto » ferme tout le tuto. » en sort (`t0` le dit toujours) ; seule la légende de l'image change |
| 6 | le bandeau de légende passé du blanc au gris-bleu sur neuf images (`t0`, `t0-seul`, `g-a`, `g-a-seul`, `g-a-2`, `g-b`, `q11-a`, `q16-a`, `q16-b`), sans que le rapport l'annonce | bandeaux refaits sur leur blanc (§ 20.2) |
| 7 | les textes des questions 14, 15 et 17 décrivent des images retirées ou refaites | sans réécrire le texte posé, une note datée en italique : sous 14 b et 14 c (« Image `t1-b` retirée le 2026-12-09 (règle 11). », de même pour `t1-c`), sous l'introduction de la 15 (`t7` refaite : « Guide des fonctions »), sous l'introduction de la 17 (les trois illustrations retirées ; `t1-a`, `t3` et `t4` refaites avec les illustrations libres, le fond de `t3` et `t4` sur OpenStreetMap) et sous 17 b (`t1-a`, `t3` et `t4` ne montrent plus l'IGN ni OpenSnowMap) |
| 8 | § 16.3 : « ≈ 0,47 Mo » pour 464 776 octets | « ≈ 465 Ko », comme ailleurs |

### 20.2 Les neuf bandeaux sur leur blanc

Cause : au § 19.3, la nouvelle légende de chaque image, rendue sur le fond de la page (#F2F5F6), a été ramenée à la
palette de l'ancienne image couleur par couleur, au plus proche. Le blanc de l'ancienne légende (#FCFDFD pour sept
d'entre elles, #FAFBFC pour `g-a-2`, #FBFBFC pour `g-b`) n'est pas le fond de la page : c'est une couleur de la palette
de l'image, partagée avec les panneaux clairs de l'écran (plus de 230 000 pixels sous la légende). Plus près du fond de
la page, une couleur gris-bleu de l'écran (#EDF1F2 pour `t0` et `t0-seul`, #EBF4F6 ou #EBF4F5 pour `g-a`, `g-a-seul`,
`q11-a`, `q16-a` et `q16-b`, #ECF2F3 pour `g-a-2` et `g-b`) a pris le bandeau.

Refait : la légende est rendue sur le blanc de l'ancienne image, puis ramenée à sa palette ; le bandeau tombe
exactement sur l'ancienne couleur, les lettres sur leurs couleurs les plus proches, comme avant. Sous la légende (à
partir de la ligne 156), pas un pixel ne change. Mesuré sur les fichiers livrés : la couleur la plus fréquente des
156 premières lignes est, pour les neuf, celle de l'image avant 2f9dfa8. `t1-a`, dont la légende change (point 5),
garde son blanc (#FBFCFC) ; `q2-reglages` (point 3) garde le sien, le fond de la page (#F2F5F6), comme avant 2f9dfa8.
Les autres bandeaux n'ont pas changé : un blanc (#FAFBFC à #FCFDFD) ou une couleur proche du fond de la page (#F1F4F5
à #F5F7F7), selon la palette de chaque image.

### 20.3 Question 19 : l'exemple de l'étape 3

Le point 2 touche un texte visible du tuto : il revient à l'utilisateur (question 19 de `questions.md`, la réponse
conseillée en premier, un aperçu par variante). Une carte libre qui montre vraiment la neige a été cherchée parmi les
cartes fournies avec ToolMap (`builtin-sources.aqx`) : aucune.

| Carte | Ce qu'elle montre | Pour une illustration |
|---|---|---|
| « SnowBase Map », « Pistes Layer » (OpenSnowMap) | le fond d'hiver et les pistes | pas permise (question 17, `first-launch.md` § 3.4) |
| « Traces_ski_yeti_api » (Yeti, de Petzl, servi par l'ENSG) | des itinéraires de ski de randonnée, pas l'enneigement | conditions d'usage inconnues (crédit « PETZL ») |
| OpenStreetMap, OpenTopoMap | pas d'enneigement | libres (OpenTopoMap non vérifiée) |
| « IGN Photographies aériennes » | le terrain du jour de la prise de vue, pas une carte de la neige | comptée parmi les cartes libres (`docs/previews/IMAGES-RETIREES.md` de la branche de base) |
| « IGN Pentes (montagne) » | les pentes raides, pas la neige | libre (Licence Ouverte Etalab 2.0) |

Les deux variantes, sur la même fiche (§ 20.4) :

- **19 a (conseillée) : « les pentes dès 1550 m »** (image `t3`). Le texte et l'illustration suivent l'image prévue à
  P41.17.4 (OpenStreetMap partout, IGN Pentes par-dessus au-dessus de 1550 m). Illustration nouvelle,
  `illus-altitude-pentes.webp` (77 318 octets) : le même versant que le schéma de la neige (même relief, même tirage),
  en carte topographique partout, avec par-dessus, au-dessus de 1550 m seulement, des classes de pente aux couleurs
  d'IGN Pentes telles que ToolMap la dessine, relevées sur la capture `osm-z14-ign-pentes-100` de 4fde72b : jaune
  (242, 230, 10), orange (250, 110, 34), rouge (250, 2, 2), violet (204, 132, 188), à 50 %, l'opacité d'office de la
  source. Les classes du schéma commencent à 30, 35, 40 et 45° (la légende d'IGN Pentes n'a pas été vérifiée), sur une
  pente adoucie et accentuée pour que toutes se voient : une montagne imaginaire. Étiquettes « Carte topo sous 1550 m »,
  « Pentes au-dessus » et « 1550 m » ; crédit « Schéma, sans données de carte » ; route et rivière dans la vallée, sans
  piste.
- **19 b : « la neige dès 1550 m »** (image `t3-b`) : le texte d'aujourd'hui, avec le schéma de la neige
  (`illus-altitude-libre`, inchangé), qui resterait l'illustration finale, faute de carte libre de ToolMap qui montre la
  neige : rien à refaire à P41.17.4 pour cette étape.

Avec 19 a, les six illustrations des aperçus pèsent 464 776 − 69 796 + 77 318 = 472 298 octets (≈ 472 Ko) ; avec 19 b,
≈ 465 Ko, comme aujourd'hui.

### 20.4 `t3`, `t4` et `t5` sur les captures de la session principale

Message de la session principale : les deux captures du § 19.4 sont au commit 4fde72b de la branche de conception
(« Thème clair, 1080 × 2400, sans barre d'état, JPEG sans métadonnées, aucune carte de la clé IGN ») ; « Refais t3, t4
et t5 dessus (cibles mesurées de nouveau), retire les montages fiche-calque-osm.jpg et traces-panneau-osm composé s'ils
ne servent plus, et dis-le dans les légendes (« refaite sur une capture réelle le 2026-12-09 ») ».

- Le dossier `p41-captures` est repris de la branche de base, comme elle le demande
  (`git checkout origin/conception/groupes-hierarchiques -- docs/previews/p41-captures`, à 1283e43) : il est
  maintenant le même des deux côtés, `README.md` compris, avec les captures ajoutées depuis à la branche de base. Le
  README ne diverge plus (point 1).
- `fiche-rando-ete-ign-pentes.jpg` (`t3`, `t3-b`, `t4`) : « Rando été » à la vue du premier lancement (France,
  zoom 7, « 1:10,657,802 »), où seules IGN Pentes et OpenStreetMap sont dessinées ; la fiche « IGN Pentes (montagne) —
  Rando été · 1re carte sur 6 », « Actif au zoom 7 — Visible à tous les zooms », 31 %. Mesuré : les filets de la fiche
  sont aux mêmes places que sur l'ancienne capture `fiche-ign-pentes` (577,14, 634,29, 691,43 et 748,57 dp), la fiche
  va de 12,19 à 398,86 dp et la barre du bas commence à 825,9 dp : les trous ne bougent pas (« Conditions
  d'affichage », 579 à 633,5 dp ; « Couleurs », 636 à 690,6 dp ; l'onglet Cartes). La fiche et la carte dessous
  s'accordent : le défaut du montage (une fiche « Actif au zoom 14 · Opacité 30 % » sur OpenStreetMap seule, à
  1:42,071) part avec lui.
- `traces-panneau-osm.jpg` (`t5`) : OpenStreetMap seule à Chamonix, zoom 14, le panneau « Traces et waypoints » à sa
  vraie définition (le panneau de P28 était à 450 × 1000 px). Mesuré : la tuile « Croquis » de 148,19 à 263,62 dp sur
  552,76 à 622,86 dp, coins de 12 dp ; le trou, à 3 dp autour, devient [145,19 ; 549,76 ; 121,43 × 76,1 ; rayon 15]
  (sur le panneau de P28 : [146 ; 550,1 ; 120,3 × 75,5]). L'onglet Traces ne bouge pas.
- Les montages `img/fiche-calque-osm.jpg` et `img/traces-panneau-osm.jpg` ne servent plus : sortis du dépôt
  (`git rm`).
- Légendes : `t3`, `t4` et `t5` disent « Refaite sur une capture réelle le 2026-12-09 » ; `t3-b`, nouvelle, « Même
  capture réelle que t3 (2026-12-09) ».

### 20.5 Ce qui a changé dans les textes

- `questions.md` : en-tête (question 19 posée), aperçus et fonds des étapes 3 à 5 ; notes datées sous les questions
  14, 15 et 17 (point 7) et sous le « Retenu » de la 17 (`t3`, `t4`, `t5` refaites sur des captures réelles) ;
  apostrophe ’ (point 4) ; la précision de la question 13 dite de la session principale, qui l'a écrite (« Précision de
  la session principale, transmise avec elle ») ; la question 19 ; le tableau des images (`t3-b`,
  `illus-altitude-pentes`, la planche).
- `docs/specs/first-launch.md` : en-tête (question 19, rapport § 20) ; § 1 (apostrophe ’, la précision de la 13
  attribuée de même) ; § 3.1 (étape 3 : les deux textes possibles ; l'aperçu sur la fiche réelle de « Rando été ») ;
  § 3.4 (poids avec 19 a ; les deux schémas ; le Plan IGN compté parmi les cartes libres par la session principale) ;
  § 6 (P41.17.4 : en 19 b, cinq images refaites).
- `tuto.html` : en-tête ; dates insécables ; légende de `t1-a` ; `t3` (19 a) et `t3-b` (19 b) ; fonds, cibles et
  légendes de `t3`, `t4` et `t5` ; légende de la planche `illus-libres`. `accueil.html` et `nuit-rouge.html` : dates
  insécables.
- Ce rapport : en-tête ; § 1 ; § 3 ; § 6 ; § 7 ; § 16.3 (point 8 ; le schéma des pentes) ; § 19.1 (’) ; § 19.2
  (README) ; § 19.4 et § 19.6 (une ligne chacun) ; ce § 20. Les § 13 à § 19 restent, pour le reste, tels quels.

### 20.6 Rendus, contrôles, CI

- Rendus par Chromium (411 px CSS, échelle 2), puis palette de 256 couleurs : `t3`, `t3-b`, `t4`, `t5`. Légendes
  seules, sur leurs 156 premières lignes : `t1-a` et `q2-reglages` (points 3 et 5), les neuf images du point 6
  (§ 20.2) et la planche `illus-libres` ; dessous, pas un pixel ne change. `illus-altitude-pentes.webp` : page des
  illustrations de la session, échelle 1, WebP qualité 80.
- Contrôles : les 48 sections des trois pages (16 dans `tuto.html`, 13 dans `accueil.html`, 19 dans
  `nuit-rouge.html`) gardent leur légende dans ses 78 px ; chaque image qu'une page charge existe ; aucune image de
  `p41-interface` ne montre le SCAN 25 ni une autre carte de la clé `ign_scan_ws`.
- Fichiers : `.conception-privee` gardé ; aucun fichier de l'application, ni le journal, le plan, les décisions,
  `ui-index.md`, `CLAUDE.md` ou `version.properties`.
- Commits : 26a3933 (légendes et textes : points 1 et 3 à 8) ; celui de ce rapport (question 19 ; `t3`, `t4`, `t5`
  sur les captures ; dossier `p41-captures` repris de la branche de base).
- CI : le run de 2f9dfa8 (48306072155) a fini vert, contrôle sur l'émulateur compris, publication sautée (« Publish
  the Android release » : skipped, `.conception-privee`) ; celui de 26a3933 (48314792291) était en cours à ce commit.

Conception prête, en attente des choix

## 21. Après le contre-essai de 26a3933 et 2991e85 : la question 19 et la planche

Message de la session principale du 2026-12-09, après son contre-essai de 26a3933 et 2991e85 : les neuf points du § 20
sont traités (« t3, t4 et t5 bien posées sur les captures réelles, cibles justes à 0,4 dp près ; dates insécables ;
apostrophes ; couleurs des bandeaux ; notes datées ; 465 Ko ») ; « Six défauts à reprendre avant la page de choix,
presque tous autour de la question 19 », et un petit défaut. Vérifié sans défaut : aucune carte interdite, bulles de
`t4`, `t5` et `t3-b` identiques aux anciennes, les 48 sections et toutes les images chargées, le schéma des pentes,
les tailles en octets, les faits de la question 19, les réponses et licences citées, le dossier `p41-captures`, rien
de privé. La page de choix montrera la question 19 (19 a : `t3` et `illus-altitude-pentes` ; 19 b : `t3-b` et
`illus-altitude-libre` ; l'état actuel), puis `t1-a`, `t3`, `t3-b`, `t4`, `t5` et `t7`. Puis : « Suite : corrige,
pousse, et termine rapport.md par « Conception prête, en attente des choix ». Pas de code avant mon ordre. » Rien
n'est codé dans l'application.

### 21.1 Les six points et le petit défaut

| Point | Constat de la session principale | Fait |
|---|---|---|
| 1 | `illus-libres` : sous le schéma de la neige, « la vraie image se fera sur l'émulateur avec des cartes libres (P41.17.4) », alors que la légende de la planche le rattache à `t3-b` (19 b), où ce schéma resterait l'illustration finale | sous le schéma : « Un schéma, sans données de carte : la neige (19 b), qui resterait l'image de l'étape ; en 19 a, les pentes (t3), refaites sur l'émulateur (P41.17.4). » C'est la phrase proposée, sans « dessiné » : avec ce mot, le texte passait sur trois lignes et l'image de l'étape 3 descendait de 16 px ; sans lui, deux lignes, comme avant. La légende de la planche, juste, ne change pas ; dans l'image, seul ce texte change (§ 21.2) |
| 2 | la question 19 ne dit pas que « la neige dès 1550 m » est le réglage d'office de « Rando Hiver », ni qu'aucun favori ne règle IGN Pentes à partir de 1550 m | vérifié dans `core/src/main/kotlin/fr/toolmap/core/layers/Workspace.kt` : `randoHiver` a `WorkspaceLayer("OSMSNOWM", displayMinElevation = 1550)` ; `ign-pentes` est dans `randoEte` à 31 %, sans condition d'altitude ni de zoom, et dans `randoHiver` à 30 % dès le zoom 13, sans condition d'altitude. La phrase proposée, mot pour mot, suit les deux réponses de la question 19. Dans la spec (P41.17.4), l'image de 19 a se fait « sur un réglage posé pour l'image, aucun favori ne réglant IGN Pentes ainsi » |
| 3 | « aucune carte libre ne la montre » est trop large : la recherche n'a porté que sur `builtin-sources.aqx` | « aucune carte libre de ToolMap » dans la légende de `t3-b` (seules ses deux dernières lignes changent dans l'image, § 21.2), la spec (§ 3.4, les illustrations des aperçus) et le commentaire d'en-tête de `tuto.html` ; même défaut, corrigé de même : la réponse b de la question 19 (« faute de carte libre de ToolMap qui montre la neige ») et le § 20.3 |
| 4 | OpenStreetMap « sous 1550 m » à certains endroits, « partout » à d'autres | « OpenStreetMap partout, IGN Pentes par-dessus au-dessus de 1550 m » : question 19 (introduction et réponse a), spec § 3.1 (étape 3, où « OpenStreetMap et IGN Pentes au-dessus de 1550 m » se lisait aussi des deux cartes) et § 3.4 (avec « en 19 a » et, pour 19 b, « le schéma de la neige reste »), § 20.3. Inchangés : le texte posé et répondu de la question 17 (« l'altitude sur OpenStreetMap sous l'altitude et IGN Pentes au-dessus »), la légende de `t3`, qui dit en bref « (OpenStreetMap, IGN Pentes au-dessus) », et les étiquettes du schéma des pentes (« Carte topo sous 1550 m », « Pentes au-dessus »), qui nomment chacune une zone de l'image |
| 5 | « six images refaites » ne vaut pas en 19 b | « les images refaites (six en 19 a ; cinq en 19 b, le schéma de la neige gardé) » aux trois endroits : spec § 3.4 (« Où ») et § 6 (P41.17.4, qui disait aussi « cinq images seulement sont refaites » : retiré, la parenthèse le dit), rapport § 8 (P41.17.4). Même défaut, corrigé de même : `questions.md` (« Sans question » : le « oui » avant `tuto-1` ; tableau des images : « les vraies illustrations seront refaites ») et le § 16.3 (avec, pour la question 10, ≈ 472 Ko en 19 a) |
| 6 | `questions.md`, question 17 : la note datée suit « § 3.4) : » sans ligne vide et devient, une fois affichée, ce qu'annoncent les deux-points | « § 3.4) : » est de nouveau suivi d'une ligne vide, puis de la liste des conditions (comme avant 26a3933, qui avait ajouté la note) ; la note, inchangée, vient après cette liste, entre deux lignes vides |
| petit défaut | § 19.2 au présent (« n'est pas touché ici », « décrit encore les sept captures retirées »), faux depuis 2991e85 | à l'imparfait : « À 2f9dfa8, le `README.md` du dossier n'était pas touché ici : […] celui de cette branche décrivait encore les sept captures retirées ; à la fusion, la session principale devait garder le README de la branche de conception […]. Depuis 2991e85, le dossier est repris tel quel de la branche de base » |

En passant, § 8 (colonne « Attend ») : P41.17.3 attendait encore « pour `t3`, `t4` et `t5`, les captures neuves du
§ 19.4 », faites depuis 2991e85 : retiré ; P41.17.1 (texte et illustration de l'étape 3) et P41.17.4 attendent
maintenant « la réponse 19 ».

### 21.2 Les deux images

- `illus-libres` : la planche rendue par Chromium (échelle 2) avec le nouveau texte ; seul le rectangle de ce texte
  (lignes 776 à 841, colonnes 22 à 789 de l'image de 822 × 1984 px) remplace celui de l'image, chaque pixel ramené à sa
  palette. Mesuré : 13 527 pixels changent, tous dans ce rectangle ; le texte tient sur deux lignes, l'image de
  l'étape 3 ne bouge pas, la légende et le reste de la planche gardent chaque pixel. 263 549 octets (262 101 avant).
- `t3-b` : la légende rendue sur le blanc de son bandeau, (251, 252, 252), puis seules ses deux dernières lignes
  (lignes 93 à 155 de l'image) remplacent les anciennes, ramenées à la palette. Mesuré : 9 016 pixels changent, tous
  entre les lignes 95 et 151 ; le bandeau garde son blanc ; sous la légende, pas un pixel ne change. 179 540 octets
  (178 665 avant). Un premier essai, la légende rendue sur le fond de la page, faisait passer le bandeau au gris-bleu
  (236, 242, 247), le défaut du point 6 du § 20 : écarté.

### 21.3 Ce qui a changé dans les textes

- `questions.md` : question 19 (introduction, réponses a et b, la phrase du point 2) ; question 17 (la note datée
  déplacée) ; « Sans question » (le « oui » avant `tuto-1`) ; tableau des images (`illus-*`).
- `docs/specs/first-launch.md` : § 3.1 (étape 3), § 3.4 (réponse 17 a, illustrations des aperçus, « Où ») et § 6
  (P41.17.4).
- `tuto.html` : texte de la planche sous le schéma de la neige, légende de `t3-b`, commentaire d'en-tête.
- Ce rapport : en-tête ; § 1 (commits) ; § 8 (P41.17.1, P41.17.3, P41.17.4) ; § 16.3 ; § 19.2 ; § 20.3 (points 3
  et 4) ; ce § 21. Les paragraphes touchés sont recoupés à 120 caractères par ligne, sans autre mot changé.

### 21.4 Contrôles, commits, CI

- Contrôles : les 48 sections des trois pages gardent leur légende dans ses 78 px ; les 27 images qu'elles chargent
  existent, avant et après la fusion ; `.conception-privee` gardé ; 0f04d77 ne touche rien hors de
  `docs/previews/p41-interface/` et de `docs/specs/first-launch.md` (ni l'application, ni le journal, le plan, les
  décisions, `ui-index.md`, `CLAUDE.md` ou `version.properties`).
- Branche de base : son dernier commit, bb88484 (images de cartes IGN intégrées aux anciennes pages de
  `docs/previews/`), ne touche aucun fichier de cette session, et le dossier `p41-captures` est le même des deux côtés.
  À la demande de la session principale (« à ta prochaine poussée, fusionne la branche de conception dans la tienne »),
  elle est fusionnée dans cette branche : b011223, sans conflit. La fusion retire d'ici les 65 images aux cartes de la
  clé `ign_scan_ws` qui y restaient (`design-images` 12, `p17-format-sans-place` 11, `p20-images` 1, `p24-images` 12,
  `p26` 7, `p28` 7, `p39-groupes` 15 ; les 80 images de la liste de `docs/previews/IMAGES-RETIREES.md` sont toutes
  absentes) et remplace les 44 anciennes pages dont les images intégrées les montraient. Elle apporte les autres
  fichiers de la branche de base tels quels (journal, plan, CI, outils de l'émulateur, `CLAUDE.md`), sans que cette
  session y change rien : par rapport à la branche de base, cette branche n'ajoute que `docs/previews/p41-interface/`,
  `docs/specs/first-launch.md` et `docs/specs/red-night-mode.md`. `.conception-privee` est gardé ; `version.properties`
  (0.4.293) et les sources de l'application ne changent pas.
- Commits : 0f04d77 (§ 21.1 à § 21.3) ; b011223, la fusion de la branche de base ; celui de ce rapport (la fusion notée
  au § 1, au § 19.2 et ici).
- CI : le run de 26a3933 (48314792291) a été arrêté par le push de 2991e85 (le plus récent remplace l'autre sur la
  branche) ; celui de 2991e85 (48316342898) a fini vert, contrôle sur l'émulateur compris, publication sautée (« Publish
  the Android release » : skipped, `.conception-privee`) ; celui de 0f04d77 (48323009406) tournait encore quand la
  fusion a été poussée, ce qui l'arrête s'il n'est pas fini : le dernier run de la conception est celui du commit de ce
  rapport.

Conception prête, en attente des choix

## 22. Après les choix du 2026-12-12 : choix reçus

Message de la session principale du 2026-12-12 : « voici les réponses de l'utilisateur (3e page de choix), mot pour
mot : »

> Tuto et nuit rouge, suite (A7, A12)
>
> 19. l’exemple de l’étape 3 : a, les pentes dès 1550 m
>
> V. étapes refaites après le 9 décembre : a, oui, c’est bon

Puis : « Mets la conception à jour (spec, questions.md avec la section « Vos réponses », rapport). Pousse, et termine
rapport.md par « Conception prête, choix reçus » (ou par la question qui bloque). Pas de code avant mon ordre. » Rien
n'est codé dans l'application, et aucune question ne reste ouverte.

### 22.1 Les réponses et ce qu'elles changent

| Réponse | Retenu | Ce qui change |
|---|---|---|
| 19 a | l'étape 3 dit « Une carte peut ne s'afficher qu'au-dessus d'une altitude, les pentes dès 1550 m par exemple, ou qu'à certains zooms. » ; son illustration est le schéma des pentes (`illus-altitude-pentes`) dans les aperçus, puis, à P41.17.4, une image faite sur l'application codée : OpenStreetMap partout, IGN Pentes par-dessus au-dessus de 1550 m, sur un réglage posé pour elle (aucun favori ne règle IGN Pentes ainsi) | `t3` « choisi le 2026-12-12 », `t3-b` « non retenu » ; sur la planche `illus-libres`, le schéma de la neige devient « 19 b, non retenue » ; les six illustrations retenues pèsent 472 298 octets (≈ 472 Ko) ; à P41.17.4, les six images sont refaites sur l'application codée |
| V a | les étapes du tuto refaites après les réponses du 2026-12-09 : `t1-a` et `t7` (§ 19.3), `t3`, `t4` et `t5` (§ 20.4) | leurs légendes disent « validée le 2026-12-12 » ; la spec (§ 3.1) donne les aperçus auxquels se compare chaque écran codé ; P41.17.1 à P41.17.5 n'attendent plus aucun choix (§ 8) |

Ce que couvre V : la page de choix devait montrer, après la question 19, `t1-a`, `t3`, `t3-b`, `t4`, `t5` et `t7`
(message de la session principale, § 21), c'est-à-dire les étapes refaites ici depuis les réponses du 2026-12-09
(§ 19.3, § 20.4) et `t3-b`, la variante non retenue de la question 19. La validation vaut donc pour `t1-a`, `t3`, `t4`,
`t5` et `t7`. Cette session n'a pas vu la page elle-même : si elle montrait autre chose, la session principale le dira.

Ce qui reste avant le code, sans être un choix : le feu vert de la session principale (« Pas de code avant mon
ordre ») ; pour P41.17.3, l'aperçu en thème sombre (spec § 3.2) ; pour P41.17.4, le « oui » de l'utilisateur sur les
vraies illustrations et son feu vert pour publier `tuto-1`.

### 22.2 Les images

Seuls des textes changent : six légendes et un texte de la planche. Chaque section est rendue par Chromium (échelle 2)
sur le blanc de son bandeau (§ 20.2), puis seules les lignes de texte qui changent remplacent celles de l'image, chaque
pixel ramené à la palette de l'image (comme au § 21.2) ; les autres lignes de la légende et tout le reste de l'image
gardent chaque pixel. Sous les bandeaux, les rendus ne diffèrent des images que de 2 à 3 niveaux en moyenne (la
palette) : ce sont bien les mêmes sections.

| Image | Ce qui change | Lignes collées | Pixels changés | Octets (avant) |
|---|---|---|---|---|
| `t1-a` | fin de la légende : « Refaite le 2026-12-09 sur carte libre (17 a), validée le 2026-12-12 ; 14 b et 14 c sont retirées. », au lieu de « Illustration sur carte libre (17 a). 14 b et 14 c, non retenues, retirées. » (« non retenues » tombe, faute de place sur trois lignes) | 90 à 155 | 9 572 | 115 623 (114 748) |
| `t3` | titre « Tuto · 3 · 19 a · choisi le 2026-12-12 : les pentes », au lieu de « 19 a (conseillé) » ; fin de la légende : « Refaite le 2026-12-09 sur la fiche de « Rando été », validée le 2026-12-12. » | 14 à 56, 90 à 155 | 15 655 | 206 076 (204 529) |
| `t3-b` | titre « Tuto · 3 · 19 b · non retenu : la neige » ; légende : « La bulle de t3 avec « la neige dès 1550 m » et le schéma de la neige (aucune carte libre de ToolMap ne la montre). Votre réponse 19 a (2026-12-12) : l'étape dit « les pentes dès 1550 m » (t3). » | 0 à 155 | 24 927 | 180 937 (179 540) |
| `t4` | fin de la légende : « …le 2026-12-09, validée le 2026-12-12. » | 123 à 155 | 3 021 | 201 766 (200 671) |
| `t5` | légende : « Le tuto ouvre « Traces » : tuile « Croquis ». Refaite le 2026-12-09 sur une capture réelle, le panneau « Traces et waypoints » sur OpenStreetMap seule ; validée le 2026-12-12. » | 57 à 155 | 14 351 | 199 063 (197 732) |
| `t7` | fin de la légende : « …nommée à la réponse 16 a ; refaite le 2026-12-09, validée le 2026-12-12. « Terminer » ferme le tuto et efface les illustrations. » | 90 à 155 | 11 644 | 110 082 (108 386) |
| `illus-libres` | sous le schéma de la neige : « Un schéma, sans données de carte : la neige (19 b, non retenue). L'étape montrera les pentes (19 a, t3), refaites sur l'émulateur (P41.17.4). » ; la légende de la planche ne change pas | 776 à 841, colonnes 20 à 799 | 9 786 | 263 149 (263 549) |

Mesuré : chaque bandeau garde sa couleur, (251, 252, 252) pour `t1-a`, `t3`, `t3-b` et `t4`, (250, 251, 252) pour `t5`
et (252, 252, 252) pour `t7` ; aucun pixel ne change hors des lignes collées ; les six légendes tiennent dans leurs
78 px ; le texte de la planche reste sur deux lignes (de 388 à 420 px du haut de la section, l'image de l'étape 3 à
428 px, comme avant).

### 22.3 Ce qui a changé dans les textes

- `questions.md` : en-tête ; nouvelle section « Vos réponses du 2026-12-12 (3e page de choix) », juste après lui : les
  réponses mot pour mot, ce qui est retenu et « Plus aucune question n'attend de réponse » ; « Sans question »
  (≈ 472 Ko, « les six images refaites ») ; question 17 (note datée : les étapes validées) ; question 19 (la réponse mot
  pour mot et ce qui est retenu) ; tableau des images (`t1-a`, `t2` à `t6`, `t7`, `illus-*`, `illus-libres`).
- `docs/specs/first-launch.md` : en-tête ; § 1 (les réponses du 2026-12-12, mot pour mot) ; § 3.1 (étape 3 : le texte et
  l'illustration retenus ; nouvel alinéa « Aperçus auxquels se compare chaque écran codé ») ; § 3.4 (poids, licences,
  réponse 17 a, illustrations des aperçus, « Où ») ; § 6 (P41.17.1, P41.17.4).
- `tuto.html` : légendes de `t1-a`, `t3`, `t3-b`, `t4`, `t5` et `t7` ; texte de la planche sous le schéma de la neige ;
  commentaire d'en-tête.
- Ce rapport : en-tête ; § 1 (fichiers, commits) ; § 2 et § 4.1 (≈ 472 Ko) ; § 6 (la ligne de `t3`, `t3-b` et `t4`) ;
  § 8 (P41.17.1, P41.17.3, P41.17.4) ; § 16.3 ; ce § 22. Les paragraphes touchés sont recoupés à 120 caractères par
  ligne, sans couper un nombre de son unité.
- `docs/specs/red-night-mode.md` et `nuit-rouge.html` ne changent pas : ces réponses ne touchent pas le mode rouge.

### 22.4 Contrôles, commit, CI

- Contrôles de ce commit : les 48 sections des trois pages gardent leur légende dans ses 78 px ; les 27 images qu'elles
  chargent existent ; `.conception-privee` gardé ; rien ne change hors de `docs/previews/p41-interface/` et de
  `docs/specs/first-launch.md` (ni l'application, ni le journal, le plan, les décisions, `ui-index.md`, `CLAUDE.md` ou
  `version.properties`, toujours 0.4.293).
- Branche de base : depuis la fusion b011223, elle n'a gagné que 3317c4d, une ligne du journal (`[skip ci]`), qui ne
  touche aucun fichier de cette session : pas de nouvelle fusion, puisqu'elle n'est pas demandée.
- Commit : celui de ce rapport (réponses 19 a et V a : questions, spec, page, légendes, rapport).
- CI : le run de 8c2a0db (48324370279) a fini vert, contrôle sur l'émulateur compris, publication sautée (« Publish the
  Android release » : skipped, `.conception-privee`) ; le run de ce commit est le dernier de la conception.

Conception prête, choix reçus

## 23. Code, 2026-12-13 : P41.16, le mode nuit rouge

Session de codage (consigne `docs/BRIEF-code-p41-interface.md`), branche `claude/amazing-wright-zbaqpk`, partie de cette
branche de conception (9eb4197) ; `.conception-privee` gardé : rien n'est publié. Versions 0.4.1000 et suivantes,
ADR-220 à ADR-224.

### 23.1 Ce qui marche

- **P41.16.1** (`:core`) : `NightKind` (« Carte sombre », « Tout en rouge », par défaut « Tout en rouge »),
  `redBrightness` (vide = celle du téléphone), `MapDisplaySettings.redNight` ; l'assombrissement ne joue qu'avec
  « Carte sombre » ; `RedNight` (matrice § 3.2, luminosité de la fenêtre, couleurs des traces et du fond) ;
  `StackToStyle.desired(…, negative)` met chaque calque en négatif (plage de luminosité retournée).
- **P41.16.2** : le filtre rouge sur la fenêtre de l'activité, la palette sombre imposée pendant le rouge (réponse 12 b),
  la luminosité de la fenêtre, les barres du téléphone masquées sur tous les écrans (réponse 4 a) ; la carte en
  TextureView pendant le rouge seulement, recréée au changement (caméra et position gardées).
- **P41.16.3** : chaque fenêtre (dialogues, menus déroulants, feuilles, `Dialog`, `Popup`) passe par une enveloppe de
  `ui/theme` qui pose le filtre ; 17 fichiers à feuilles, les 4 écrans du mode « Opération », le partage et les
  bulles de la carte y sont passés ; `WindowWrappersTest` refuse un oubli ; l'aperçu de l'appareil photo du scanner
  prend le filtre ; le message « Ouvrir avec » passe par le bandeau de bas d'écran pendant le rouge (un `Toast` est
  dessiné par le système, hors du filtre).
- **P41.16.4** : fond noir, traces en blanc sur bordure noire à 55 % (réponse 1 b).
- **P41.16.5** : menu (« Met tout l'écran en rouge », « Tout l'écran en rouge ») ; bloc « Mode nuit » de Réglages ▸
  Affichage fidèle à `q2-reglages` et `q2-reglages-carte-sombre` (réponse 18 a) ; aide (À propos ▸ Limites : ce que
  dessine le système reste hors du rouge) ; espaces insécables du § 3.9 ; `ui-index.md`.

### 23.2 Comment c'est vérifié

- `./gradlew :core:test` : `RedNightTest` (matrice, blanc → rouge 255, luminosité, négatif de chaque plage),
  `WindowWrappersTest`, `AppSettingsTest` (ancien fichier relu, « Carte sombre » seule assombrit) ;
  `./gradlew :app:testDebugUnitTest` : `MainMenuPanelTest` (sous-titres, espaces insécables), tests des réglages.
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : vert ; `CI=true ./gradlew help` : numéro
  conforme aux sources.
- CI « CI » : le run de dafe151 (49103145008) a été annulé par le push suivant ; celui de 2a09478 (49104777305), qui
  contient tout P41.16, a fini vert, contrôle sur l'émulateur compris (APK de release puis de debug lancés, carte
  affichée, aucun plantage ni ANR, moteur natif aux commandes ; « Texts on the screen » : la carte, ses boutons et
  l'échelle, mode nuit éteint par défaut), publication sautée (`.conception-privee`).

### 23.3 Ce qui reste

- Captures de l'émulateur à côté des aperçus validés (`q2-*`, menu, carte en négatif, thème clair et sombre),
  20 allers-retours du rouge sans fuite, mesure de la couche hors écran : essai par la session maître (pas d'émulateur
  dans le conteneur cloud).
- P41.16.7 : mesures sur le téléphone et essai de nuit par l'utilisateur.

Code prêt pour l'essai : P41.16.1 à P41.16.5 (2a09478)

## 24. Code, 2026-12-13 : P41.17, la base du tuto et le guide des fonctions

### 24.1 Ce qui marche

- **P41.17.1** (`:core`) : `RecommendedMaps` (France d'office, « Rando été » d'abord ; une carte conseillée par pays de
  « Changer »), `TutorialSteps` (les six étapes de la réponse 13 a, cinq quand l'appareil n'a pas le rouge ; panneau à ouvrir, cibles, illustration), `TutorialAssets` (tag `tuto-1`, liste vide
  tant que les images ne sont pas acceptées), `FirstLaunch`, drapeau `welcomeSeen` (un ancien fichier se relit).
- **P41.17.2, partie sans écran** : `TutorialLaunch` dit si le tuto se montre (première installation : les deux dates
  du paquet égales, `welcomeSeen` faux) ; tout lancement qui ne le montre pas efface ce qu'un tuto interrompu a laissé.
- **P41.17.4, partie sans image** : `TutorialDownloader` prend les fichiers dans l'ordre, contrôle taille et SHA-256,
  signale une empreinte fausse comme bogue, ne dit rien d'un échec réseau ou d'un fichier tronqué (signalés comme prévus), efface le dossier.
- **P41.17.5** : « Guide des fonctions » sous « Nouveautés » dans « Plus » (réponse 16 a) ; panneau « Guide » (`g-a`,
  `g-a-2` : bandeau, sous-titre « Où trouver ce que ToolMap ajoute », une ligne par fonction avec icône, titre, chemin
  et chevron, pied « Touchez une ligne… ») ; une ligne ferme le guide et ouvre le panneau de sa fonction ; textes
  `tuto_*` partagés avec le tuto ; `ui-index.md` (P12).

### 24.2 Comment c'est vérifié

- `./gradlew :core:test` : `TutorialTest` (France, pays de « Changer », cinq étapes sans le rouge, première
  installation contre mise à jour, ancien fichier de réglages relu).
- `./gradlew :data:testDebugUnitTest` : `TutorialDownloaderTest` (`MockWebServer` : ordre des fichiers, empreinte
  fausse refusée et signalée, échec réseau signalé comme prévu, dossier effacé).
- `./gradlew :app:testDebugUnitTest` : `TutorialLaunchTest` (Robolectric : première installation montrée une fois,
  mise à jour non, restes effacés), `GuidePanelTest` (lignes, chemins, sans le rouge), `MainMenuPanelTest` (la ligne
  sous « Nouveautés »).
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : vert ; CI « CI » de 2a09478 (49104777305) : verte, contrôle
  sur l'émulateur compris (aucun tuto ni accueil n'apparaît : ils ne sont pas codés).

### 24.3 Ce qui attend un aperçu (règle 1 de la consigne)

La spécification demande un aperçu en thème sombre avant le code de la bulle (§ 3.2 et P41.17.3) ; les aperçus validés
(`t0` à `t7`) sont en thème clair. Je n'ai donc codé ni l'accueil, ni la bulle, ni le voile et la mise en avant (ni
celle d'une ligne du guide, qui ouvre seulement le panneau pour l'instant). Aperçus proposés, tirés des aperçus
validés avec les couleurs du thème sombre de l'application (bulle `popup` #1A2F38, texte clair, bouton et liens
#7FD6D1, contour de mise en avant #7FD6D1 ; carte OpenStreetMap) :

- `img/code-t0-sombre.png` : l'accueil en thème sombre ;
- `img/code-t1-sombre.png` : la bulle de l'étape 1 et la mise en avant en thème sombre.

La liste qu'ouvre « Changer » n'a pas d'aperçu validé : je propose `img/code-pays.png`, un dialogue « Crête » comme
les autres (« Cartes conseillées pour » : la France, la Suisse, l'Allemagne, les États-Unis, le Royaume-Uni, un autre
pays ; « Annuler ») ; choisir un pays ferme le dialogue et met à jour la liste de l'accueil.

Reste aussi, sans question : les six images refaites sur l'émulateur réglé en français (cartes libres), à montrer à
l'utilisateur ; la publication `tuto-1` seulement après son « oui » et son feu vert.

Code prêt pour l'essai : P41.17.1, P41.17.5 et les parties sans écran de P41.17.2 et P41.17.4 (2a09478)

Les aperçus `img/code-t0-sombre.png` et `img/code-t1-sombre.png` (accueil et bulle du tuto en thème sombre) et
`img/code-pays.png` (liste de « Changer ») vous conviennent-ils ? Ma recommandation : oui pour les trois, ce sont les
aperçus validés avec les seules couleurs du thème sombre déjà dans l'application, et la liste prend la forme des
autres dialogues.

Question pour l'utilisateur

## 25. 2026-12-13 — Accueil, bulle, voile et liste des pays (P41.17.2, P41.17.3, mise en avant du guide)

Réponse de l'utilisateur, relayée par la session maître, mot pour mot : « Tuto 20. accueil, bulle et liste des pays :
a, oui pour les trois ». Les aperçus `img/code-t0-sombre.png`, `img/code-t1-sombre.png` et `img/code-pays.png` sont
validés (2026-12-13) ; le code les suit, avec `t0`, `t1-a`, `t7` et `g-b` pour le thème clair.

### 25.1 Ce qui marche

- **Accueil** (première installation seulement) : « Bienvenue dans ToolMap », le pays, les cartes conseillées cochées
  (France d'office : Rando été, Rando Hiver, IGN Cartes, OpenStreetMap), « Changer » ouvre la liste des pays de
  `code-pays`, « Faire le tour » et « Passer ». Les cartes cochées s'affichent seules au départ. La carte défile sur un
  petit écran.
- **Étapes** : six (cinq sans le rouge). Le tuto ouvre le panneau de l'étape ; le voile est percé sur les boutons à
  toucher, entourés d'un anneau, avec des pastilles numérotées ; la bulle dit « n sur 6 · chemin », le titre et le
  texte, avec « Passer le tuto » et « Suivant », puis « Terminer » à la fin (bulle en bas). Toucher dans un trou passe à
  l'étape suivante ; ailleurs, rien ; le retour arrière revient à l'étape précédente.
- **Guide** : une ligne touchée ouvre le panneau de sa fonction et montre de même où toucher, bulle « Guide » / « OK ».
- Thèmes clair et sombre ; le mode nuit rouge passe aussi sur le tuto (filtre de la fenêtre, P41.16).
- Un bouton visé qui n'apparaît pas dans les 2 s : l'étape s'affiche quand même et c'est signalé (`Problems`).

### 25.2 Comment c'est vérifié

- `./gradlew :core:test` : `TutorialFlowTest` (ordre, retour, numéros, mode « une seule ligne »).
- `./gradlew :app:testDebugUnitTest` : `TutorialLayerTest` (Robolectric : accueil, « Passer », « Faire le tour »,
  étapes et « Terminer », retour, ligne du guide, liste des pays) et `TutorialRenderTest` (rendus ci-dessous).
- Rendus Robolectric (écran 411 × 891 dp) comparés aux aperçus validés :

| Rendu du code | Aperçu validé |
|---|---|
| `img/code-rendu-tuto-welcome-day.png` | `img/t0.png` |
| `img/code-rendu-tuto-welcome-night.png` | `img/code-t0-sombre.png` |
| `img/code-rendu-tuto-step1-day.png` | `img/t1-a.png`, `img/g-b.png` |
| `img/code-rendu-tuto-step1-night.png` | `img/code-t1-sombre.png` |
| `img/code-rendu-tuto-end-day.png` | `img/t7.png` |

  Place de la bulle, trous, anneaux #5CC9C2, pastilles et couleurs : conformes. Le dialogue des pays se rend mal sous
  Robolectric (collé en haut) : pas de rendu, à voir sur l'émulateur.
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : vert ; CI « CI » de c24ce5c (49122958182) : verte,
  contrôle sur l'émulateur compris ; sur cette installation neuve, les textes de l'écran relevés par `smoke.sh` montrent
  l'accueil (« Bienvenue dans ToolMap », « Cartes conseillées pour la France · Changer », Rando été « Conseillée »,
  Rando Hiver, IGN Cartes…) au-dessus de la carte, sans plantage ni ANR.
- Les tests de l'application entière (`NavigationBackTest`, `TracksFoldersScreenTest`) démarrent comme une première
  installation : ils touchent d'abord « Passer le tuto » (`SkipWelcome.kt`).

### 25.3 Écarts et choix faits ici

- Sous-titres des cartes hors de France, sans aperçu, écrits sur le modèle de ceux de la France : Swisstopo « La carte
  nationale suisse », BKG TopPlusOpen « La carte topographique allemande », USGS Topo « La carte topographique des
  États-Unis », Ordnance Survey Outdoor « La carte de randonnée britannique, clé à saisir », CyclOSM « OpenStreetMap
  pour le vélo », OpenTopoMap « Le monde entier, avec le relief ».
- Pastilles placées à 28 dp du bord gauche du trou, comme dans les aperçus ; anneau des lignes de panneau rentré de
  4 dp, celui des onglets de 10 dp, pour rester dans l'écran.
- Code du tuto hors de `MapScreen` (`tutorial/MapTutorial.kt`, ADR-229) : sans effet visible.

### 25.4 Ce qui reste

- Essai sur l'émulateur par la session maître, sur une installation neuve (`adb uninstall fr.toolmap`, puis
  installation) : accueil, « Changer », six étapes, retour, « Terminer », puis une ligne du guide.
- P41.17.4 : les six images refaites sur l'émulateur (cartes libres), à montrer ; publication `tuto-1` seulement après
  le « oui » de l'utilisateur.
- P41.17.6 : essai par l'utilisateur ; P41.16.7 : mesures.

Code prêt pour l'essai : P41.16.1 à P41.16.5, P41.17.1, P41.17.2, P41.17.3, P41.17.5 et la partie sans image de P41.17.4 (c24ce5c)

## 26. 2026-12-13 — Corrections après l'essai sur l'émulateur de c24ce5c

La session maître a passé c24ce5c (0.4.1003) sur l'émulateur du poste : tuto clair et sombre, liste des pays, mode
nuit rouge et comportements conformes ; huit défauts relevés. Ce qui en est fait :

1. **« … texte agrandi de 20 % »** (Réglages ▸ Affichage, P41.16.5) : espace insécable avant « % », qui ne passe plus
   seul à la ligne, en clair comme en rouge.
2. **« Rétablir » puis « Annuler »** : la logique est juste. Un test (`SettingsScreenTest`) éteint le rouge par
   « Rétablir », touche « Annuler » : le rouge revient et « Afficher par-dessus l'écran verrouillé » reste éteint.
   Cause probable de ce qui a été vu : le bandeau ne reste que 4 s, et éteindre le rouge fait revenir les barres du
   système, ce qui déplace l'écran ; un toucher aux coordonnées relevées avant tombe alors sur la ligne d'en dessous
   (l'interrupteur de l'écran verrouillé), sans toucher « Annuler ». À refaire en lisant l'écran (`uiautomator dump`)
   juste avant de toucher.
3. **Liste des pays** : 24 dp des bords de l'écran (88 % de la largeur sur 411 dp), lignes de 48 dp, « Annuler » juste
   sous la liste, comme `img/code-pays.png`.
4. **Hauteur de la bulle** : la spécification (§ 3.2) demande que la bulle des étapes garde la même hauteur
   (`minLines = 3`) pour que les boutons ne bougent pas d'une étape à l'autre : le vide sous un texte de deux lignes
   (t1) en vient, il reste. La bulle de fin et celle d'une ligne du guide, qui n'ont pas d'étape suivante, s'ajustent
   maintenant à leur texte (t7) ; test : la bulle de fin est plus basse que celle des étapes.
5. **Barre du bas sous l'accueil en thème sombre** : question ci-dessous.
6. **« Changer » ▸ un pays** : la carte cadre le pays choisi dans la partie laissée au-dessus de l'accueil (Suisse,
   Allemagne, États-Unis, Royaume-Uni, France ; « un autre pays » garde la vue). Test : `TutorialTest`.
7. **« OK » en rouge** : vrai pour tout bouton plein dans le mode nuit rouge (« Suivant », « Terminer », « OK »…) : le
   filtre ne garde que la luminance, en rouge ; #7FD6D1 sur #003734 donne 3,0 : 1. Aperçu `img/code-rouge-bouton.png`
   (a actuel, b fond presque noir et texte blanc avec contour, 5,1 : 1, c texte blanc seul, 4,8 : 1) : question
   ci-dessous.
8. **TalkBack** : « C'est tout ! » est lu sans point en plus (pas de point après un titre qui finit déjà une phrase).

Vérifications : `TutorialTest`, `TutorialFlowTest`, `TutorialLayerTest`, `TutorialRenderTest`, `SettingsScreenTest` ;
`./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : vert ; CI « CI » de 60e3ca3 (49156900605) : verte, contrôle
sur l'émulateur compris.

À refaire sur l'émulateur : la liste des pays (largeur, « Annuler »), Suisse (Swisstopo cadré), la bulle de fin, « 20 % »,
« Rétablir » puis « Annuler ».

Code prêt pour l'essai : corrections 1, 3, 4, 6 et 8 de l'essai de c24ce5c (60e3ca3)

Deux choix : 5) sous l'accueil en thème sombre, la barre du bas doit-elle être voilée comme dans `img/t0.png` (ce que
fait l'application : l'accueil occupe l'écran, les onglets ne répondent pas pendant qu'il est ouvert) ou vive comme
dans `img/code-t0-sombre.png` ? Ma recommandation : voilée, comme `t0`. 7) Dans le mode nuit rouge, les boutons pleins
prennent-ils la variante b de `img/code-rouge-bouton.png` (fond presque noir, texte blanc, contour) ? Ma recommandation :
b, seul choix au-dessus de 4,5 : 1 qui garde la forme d'un bouton, appliqué à tous les boutons pleins en rouge.

Question pour l'utilisateur

## 27. 2026-12-14 — Retour du deuxième essai (60e3ca3)

La session maître a essayé 60e3ca3 (0.4.1004) sur l'émulateur du poste : la liste des pays (88 %), la Suisse cadrée,
la bulle de fin, « 20 % » et « Rétablir » puis « Annuler » sont conformes, sans plantage ni ANR. Pour « Annuler », la
cause était bien le toucher fait après le déplacement de l'écran.

Le rectangle gris en bas à gauche de la vue de la Suisse est sans doute une tuile hors de l'emprise de Swisstopo. La
couche `ch.swisstopo.pixelkarte-farbe` ne couvre que les environs de la Suisse, et le catalogue (`online-catalog.aqx`,
`cat-swisstopo-color`) ne lui donne pas de limites. La vue qui cadre le pays au-dessus de l'accueil prend aussi le
sud-ouest (Lyon, Turin), où le serveur ne rend rien. C'est le rendu de Swisstopo partout dans l'application, pas
celui du tuto. Ce conteneur ne joint pas `wmts.geo.admin.ch`, je n'ai donc pas pu le vérifier. Vérification sur
l'émulateur : afficher Swisstopo seul hors du tuto, se déplacer vers Lyon au même zoom : le même gris doit apparaître.
Je ne change rien sans réponse. Les choix possibles sont : laisser ainsi, ce que je recommande ; serrer le cadre sur la
Suisse, au prix du pays entier ; ou donner à la favorite Swisstopo un fond OpenTopoMap, mais c'est un changement
visible qui demande un aperçu.

Code prêt pour l'essai : rien de nouveau (60e3ca3) ; les questions 5 et 7 du § 26 attendent l'utilisateur.

## 28. 2026-12-14 — Boutons pleins du mode nuit rouge (réponse 7 b)

Réponse de l'utilisateur, relayée par la session maître le 2026-12-14, mot pour mot : « Recommandations ».

- 5 a : sous l'accueil en thème sombre, la barre du bas reste voilée. Rien à changer.
- 7 b : dans le mode nuit rouge, chaque bouton plein prend la variante b de `img/code-rouge-bouton.png` (validée le
  2026-12-14).

Ce qui est fait :

- Dans le mode nuit rouge, `Button` (`ui/theme`) a un fond #0B1A20, un texte blanc et un contour de 1,5 dp à la
  couleur principale. Sous le filtre, cela donne un fond presque noir, un texte et un contour rouge vif.
- `PillButton` garde la forme ronde de Material. Il sert à la bulle du tuto et du guide (« Suivant », « Terminer »,
  « OK ») et aux écrans « Opération », qui ne changent pas de forme.
- Hors du rouge, rien ne change.

Vérifications :

- `RedNightButtonTest` : hors du rouge, le fond reste #7FD6D1 ; en rouge, il passe à #0B1A20, pour le bouton rond
  comme pour le bouton carré.
- Rendu de la bulle de l'étape 1 en rouge, filtre appliqué : `img/code-rendu-rouge-bouton.png`, conforme à la
  variante b. L'aperçu écrivait « Suivant » en gras ; le code garde la police des boutons.
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : vert.
- CI « CI » de e1674ce (49240743880) : verte, contrôle sur l'émulateur compris.

À essayer sur l'émulateur, dans le mode nuit rouge : la bulle du tuto et celle du guide, un dialogue avec un bouton
plein, l'écran « Opération ».

Code prêt pour l'essai : boutons pleins du mode nuit rouge, réponse 7 b (e1674ce)

## 29. 2026-12-14 — Réponses après l'essai de e1674ce

La session maître a essayé e1674ce (0.4.1005) en mode nuit rouge : la bulle du guide et un dialogue à bouton plein
sont conformes à la variante 7 b, et le thème normal ne change pas. Réponses à ses questions :

- **La bulle de la visite et celle du guide sont un seul composant** (`TutorialBubble`, `tutorial/TutorialOverlay.kt`).
  Seuls les boutons changent : « Passer le tuto » et « Suivant » pour la visite, « Terminer » à la fin, « Guide » et
  « OK » pour une ligne du guide. Tous sont des `PillButton`. « Suivant » et « Terminer » en rouge sont donc couverts
  par l'essai du « OK », et `RedNightButtonTest` les vérifie aussi.
- **Relancer la visite pour un essai** : `adb shell pm clear fr.toolmap`. Les réglages sont effacés, `welcomeSeen`
  avec eux, et les dates d'installation ne changent pas : l'accueil revient au lancement suivant. Une désinstallation
  suivie d'une installation fait de même.
- **Une ligne « Refaire le tour »** : je n'en propose pas. L'utilisateur l'a déjà écartée : réponses 11 a et 16 a
  (spécification `docs/specs/first-launch.md` § 3.5). La ligne retenue est « Guide des fonctions » ; « Revoir
  l'accueil » (16 c, `q11-a`) et « Revoir le guide » (16 b, `q16-b`) n'ont pas été retenus, et la fin du tuto renvoie
  au guide. Si l'utilisateur veut revenir sur ce choix, l'aperçu `q11-a` existe déjà.
- **Étape 6 : toucher « Mode nuit » avance sans allumer le mode** : c'est ce que demande la spécification (§ 3.2,
  « Gestes ») : un toucher dans une zone mise en avant passe à l'étape suivante, sans lancer la fonction. La visite
  montre où sont les choses, elle ne change aucun réglage.

Aucun code nouveau.

## 30. 2026-12-14 — Enveloppes du mode nuit rouge, lignes « Nouveautés »

Demande de la session maître après la version d'essai 0.4.1200, qui réunit les neuf branches P41 : 13 feuilles,
dialogues et menus d'autres branches échappaient au rouge.

### 30.1 Les enveloppes

- Elles sont décrites dans `docs/specs/red-night-mode.md` § 3.3.1. Sept enveloppes de `fr.toolmap.ui.theme` :
  `ModalBottomSheet`, `Dialog`, `Popup`, `AlertDialog`, `DropdownMenu`, `Button` et `PillButton`. Le tableau donne leur
  fichier, ce qu'elles remplacent et ce qu'elles font dans le rouge, puis les briques pour une autre fenêtre
  (`LocalRedNight`, `RedNightWindow()`, `RedNightFilter`). Leurs noms et leur signature ne changent pas sans un
  nouvel ADR.
- `RedNightWindowsTest` (`:app`, dans `./gradlew check`) : le § 3.3 de la spécification le promettait, il n'avait
  jamais été écrit. Hors de `ui/theme`, il refuse tout import ou appel complet d'une fenêtre ou d'un bouton plein de
  Material ou de Compose. Il vérifie aussi que chaque enveloppe pose le filtre. Essayé avec une feuille de Material
  ajoutée exprès : le test échoue et donne le fichier et la ligne. Une réunion de branches qui apporte une fenêtre
  hors des enveloppes échoue donc à `check`. À reprendre dans la version d'essai.
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : vert.
- CI « CI » de 3290880 (49321980289) : verte, contrôle sur l'émulateur compris.

### 30.2 Nouveautés

Au format de `docs/specs/app-update.md` § 3.5 (branche `claude/eager-fermi-sh7zkz`), pour `nouveautes.md`, que je ne
crée pas : la version d'essai réunit les lignes.

```markdown
## 2026-12-14
- 🌙 Mode nuit rouge : tout l'écran en rouge, dans Menu ▸ Mode nuit
- 👋 Un tour guidé de ToolMap au premier lancement, à passer d'un geste
- 📖 Menu ▸ Plus ▸ Guide des fonctions : où trouver chaque outil
```

- Longueurs : 62, 66 et 59 caractères après l'émoji.
- Aucune ponctuation finale.
- Émojis hors de la liste fermée des sujets qui reviennent, chacun d'Emoji 1.0 : 🌙 croissant de lune, 👋 main qui
  salue, 📖 livre ouvert.

Code prêt pour l'essai : rien de nouveau à l'écran ; `RedNightWindowsTest` à reprendre dans la version d'essai (3290880)

## 31. 2026-12-14 — Sélecteurs de date et d'heure gardés ; correction du § 30

La session maître a signalé un défaut de la version d'essai 0.4.1201 : le calendrier de « Saison du calque » (pente)
restait aux couleurs du thème sombre en plein rouge. C'est un `DatePickerDialog` de Material appelé directement, et le
test de garde ne le voyait pas.

**Correction du § 30.** Le § 30 dit que le test de garde du § 3.3 « n'avait jamais été écrit » : c'est faux. Il existe
depuis P41.16.3 : `WindowWrappersTest`, dans `:core`, ADR-218 (§ 23 de ce rapport). `RedNightWindowsTest` le doublait :
je l'ai retiré, et ses vérifications du bouton plein sont reprises dans `WindowWrappersTest`. La version d'essai n'a
qu'un test à reprendre : `WindowWrappersTest`.

### 31.1 Ce que le test refuse maintenant

Hors de `ui/theme`, `WindowWrappersTest` refuse :

- tout import, renommé ou non, et tout appel par le nom complet de ces fonctions de Material : `ModalBottomSheet`,
  `AlertDialog`, `BasicAlertDialog`, `DropdownMenu`, `DatePickerDialog`, `TimePickerDialog`, `TooltipBox`,
  `ModalWideNavigationRail`, `ExpandedFullScreenSearchBar`, `ExpandedDockedSearchBar` et `Button` ;
- de même, `Dialog` et `Popup` de Compose ;
- les imports en étoile de `androidx.compose.material3` et de `androidx.compose.ui.window`, qui les cacheraient ;
- l'appel de `ExposedDropdownMenu(`, le menu d'une liste déroulante : il ouvre sa fenêtre sans qu'aucun import le montre.

La liste vient des fonctions de Material 1.4 qui ouvrent leur propre fenêtre, relevées dans la bibliothèque.
`DatePicker` et `TimePicker` restent permis : ils ne sont pas des fenêtres et se dessinent dans le dialogue qui les
contient. Le test vérifie aussi que chaque enveloppe de fenêtre appelle `RedNightWindow()`, et que `Button` lit
`LocalRedNight`.

### 31.2 Les nouvelles enveloppes

`DatePickerDialog` et `TimePickerDialog` (`ui/theme/Windows.kt`) reprennent la signature de Material 1.4 et posent le
filtre sur leur fenêtre. Une branche y passe en ne changeant que son import. Aucun écran de cette branche ne s'en
sert : rien ne change à l'écran. `ExposedDropdownMenu` n'a pas d'enveloppe, faute d'usage aujourd'hui : le test le
refuse, et une fonction qui en a besoin en demandera une.

Les neuf enveloppes sont décrites dans la spécification (`docs/specs/red-night-mode.md` § 3.3.1).

### 31.3 Vérifications

- `WindowWrappersTest`, essayé avec un `DatePickerDialog` de Material ajouté exprès : il échoue et donne le fichier
  et la ligne.
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : vert.
- CI « CI » de 7288c5b (49355467670) : verte, contrôle sur l'émulateur compris.

Code prêt pour l'essai : rien de nouveau à l'écran ; `WindowWrappersTest` et les enveloppes `DatePickerDialog` et `TimePickerDialog` à reprendre dans la version d'essai (7288c5b)

## 32. Thème sombre et police à 1,3 (2026-12-14)

Demande de la session maître : le téléphone de l'utilisateur est en thème sombre ; rendre chaque écran de cette branche
en thème sombre et avec une police à 1,3, et corriger ce qui est illisible ou coupé. Aucune place de panneau n'a été
touchée par rapport à la barre des menus.

### 32.1 Écrans vérifiés (sombre, police à 1,3)

Rendus Robolectric (`DarkLargeRenderTest`, et des cas `…NightLarge` dans `TutorialRenderTest`) :

| Écran | Rendu | État |
|---|---|---|
| Accueil du tour | `img/dark13-tuto-welcome.png` | lisible |
| Bulle d'une étape (anneau, pastille, tuiles du menu) | `img/dark13-tuto-step1.png` | corrigé (pastilles, « Verrouiller ») |
| Fin du tour | `img/dark13-tuto-end.png` | lisible |
| Ligne du guide (Guide / OK) | `img/dark13-tuto-guide-line.png` | lisible |
| Liste des pays | `img/dark13-country-list.png` | corrigé (« Changer ») |
| Panneau « Guide des fonctions » | `img/dark13-guide.png` | lisible |
| Réglages ▸ Affichage (mode nuit, luminosité, conseil des gants) | `img/dark13-settings-display.png` | lisible |
| Réglages ▸ Carte | `img/dark13-settings-canvas.png` | lisible |

J'ai aussi relu les enveloppes de `ui/theme` avec le thème sombre et le rouge éteint : le bouton plein garde les couleurs
du thème (#7FD6D1 sur #003734), et les fenêtres prennent `toolMap.popup`. Les contrastes passent AA.

### 32.2 Corrigé

- **Liste des pays** : à 1,3, un nom de pays long écrasait « Changer » en lettres empilées. Le nom prend maintenant la
  place qui reste, et « Changer » reste sur sa ligne.
- **Pastilles numérotées** : le chiffre a une taille fixe (13 dp), qui ne suit plus la police. À 1,3, il débordait du
  rond de 22 dp.
- **Noms des tuiles du menu principal** : à 1,3, « Verrouiller » se coupait en « Verrouille / r ». Le nom se réduit
  maintenant juste assez pour que son mot le plus long tienne dans la tuile, et seulement quand il ne tient pas :
  rien ne change à une police normale.

Aucune couleur n'a changé. Les seules couleurs écrites en dur dans le code de cette branche sont celles de l'anneau
(#5CC9C2) et du chiffre de la pastille (#163A4A), à environ 6:1 dans les deux thèmes. Aucun fond clair écrit en dur ne
se trouve sous un texte qui suit le thème.

### 32.3 À choisir

Rien : aucun défaut de cette branche ne demande un choix de couleur.

### 32.4 Une garde automatique contre les fonds clairs écrits en dur ?

Oui, c'est faisable : un test de source dans `:core`, sur le modèle de `WindowWrappersTest`. Il ferait trois choses :

- relever les couleurs écrites en dur (`Color(0x…)`, constantes `val NOM = Color(0x…)` comprises, puisque d'autres
  branches nomment leurs couleurs) dont la luminance dépasse 0,5 ;
- signaler leur emploi comme fond (`background(`, `containerColor =`, `color =` d'une `Surface`) hors de `ui/theme` ;
- garder une liste des exceptions voulues (fond clair avec un texte à couleur fixe).

Sa limite : il ne voit pas une couleur calculée ni un texte posé ailleurs que là où le fond est déclaré. C'est une
garde contre le cas le plus courant, pas une preuve de contraste. Je peux l'écrire si la session maître le veut.

### 32.5 Vérifications

- Rendus en sombre à 1,3 refaits après chaque correction (lus un par un).
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : vert ; `CI=true ./gradlew help` : vert.
- CI « CI » de edabc4e (49381759175) : verte, contrôle sur l'émulateur compris.

Code prêt pour l'essai : thème sombre et police à 1,3 (« Changer » de la liste des pays, chiffre des pastilles, noms des tuiles du menu) ; aucune couleur changée, rien à choisir (edabc4e)

## 33. Garde contre les fonds clairs écrits en dur (2026-12-14)

Demande de la session maître, en réponse au § 32.4 : écrire la garde, avec sa liste d'exceptions et sa limite, puis la
passer sur la version d'essai sans rien y committer. C'est un outil de vérification : rien ne change à l'écran.

### 33.1 Le test

`LightBackgroundsTest` (`core/src/test/kotlin/fr/toolmap/core/night/`), sur le modèle de `WindowWrappersTest`, lit le
code de l'application hors de `ui/theme`. Il relève :

- les couleurs claires écrites en dur, si leur luminance relative (WCAG) dépasse 0,5, c'est-à-dire plus clair que
  #BDBDBD ;
  - `Color(0xAARRGGBB)` ;
  - `Color.White`, `LightGray`, `Yellow` et `Cyan` ;
  - les constantes `val Nom = Color(…)` de tous les fichiers (nom à majuscule), puisque d'autres branches nomment leurs
    couleurs ;
- employées comme fond : `.background(…)`, `containerColor = …` ou le `color = …` d'une `Surface(…)`.

Il laisse passer :

- les voiles : un alpha sous un demi, ou un `.copy(alpha = …)` dont l'alpha n'est pas un nombre d'au moins un demi ;
- `Color(0xRRGGBB)` à six chiffres, d'alpha nul dans Compose ;
- les exceptions voulues, chacune avec sa raison :
  - les points blancs de la carte (`OperationComponents.kt`, `RouteControls.kt`) et l'anneau blanc du point
    d'enregistrement (`RecordingPanel.kt`) : rien n'y est écrit ;
  - le QR code (`ShareComponents.kt`) : noir sur blanc dans tous les thèmes, sinon un appareil photo ne le lit pas ;
  - le papier de la vignette d'un croquis (`SketchPanel.kt`, `THUMB_PAPER`) : traits de leurs propres couleurs, sans
    texte.

Sa limite, écrite dans le test : il ne voit ni une couleur calculée (`lerp`, paramètre, fonction, `Color(CONSTANTE_INT)`),
ni un fond dessiné sur un `Canvas`, ni la couleur du texte posé sur le fond. Un fond clair sous un texte de couleur fixe
sombre est juste, et seule la liste des exceptions le dit. Le test garde le cas le plus courant ; il ne prouve pas un
contraste.

Sur cette branche, il passe vert.

### 33.2 Ce qu'il relève sur la version d'essai

Branche `claude/determined-bell-eysbyw`, commit e9bfd7e9 (0.4.1205). Le test a été copié dans une copie de travail à
part et passé là, puis la copie a été supprimée : rien n'a été committé ni poussé sur cette branche.

| Fichier : ligne | Couleur | Emploi | Thème sombre | Branche d'origine probable |
|---|---|---|---|---|
| `relief/ReliefPanel.kt:328` | `Color(0xFFD4EEEC)` | fond de la pastille de durée de la fiche du point (« Soleil et vue »), sous un texte `toolMap.onTile` | **illisible** : #CDEBF3 sur #D4EEEC, 1,03:1 | P41.4.5 / P41.5.3, outil « Soleil et vue » |
| `relief/ReliefPanel.kt:676` | `Color(0xFFDDF1EF)` | fond de la carte du verdict « visible » (onglet Ligne de vue), sous des textes de la couleur du contenu | **illisible** : #DDE7EA sur #DDF1EF, 1,07:1 | même session |
| `relief/ReliefPanel.kt:676` | `Color(0xFFFBE5E3)` | fond de la même carte, verdict « caché » | **illisible** : #DDE7EA sur #FBE5E3, 1,04:1 | même session |
| `tracks/TracksScreen.kt:1363` | `Color.White` | anneau blanc de la pastille « photos » d'une icône de waypoint, sans texte | juste : exception à ajouter | P41.14.5, photos des waypoints |
| `photos/PhotoViewer.kt:197` | `Color.White` | point de la page en cours, sous la visionneuse, sans texte | juste : exception à ajouter | P41.14.2, photos des waypoints |

Pour les trois premiers, les couleurs du texte viennent de `Theme.kt` (`onTile` sombre #CDEBF3 ; `onSurface` sombre
#DDE7EA). En thème clair, les mêmes fonds sont lisibles : c'est le cas que la session maître a vu sur le téléphone de
l'utilisateur. La correction revient à la session de « Soleil et vue » : couleur du thème, ou deux couleurs par thème
avec un aperçu si c'est un vrai choix.

### 33.3 Vérifications

- `LightBackgroundsTest` : vert sur cette branche. Son test du détecteur couvre un fond clair, `Color.White`,
  `containerColor`, une `Surface` sur plusieurs lignes, un `if`, une constante, le thème, les voiles et les couleurs
  sombres.
- Sur la version d'essai (e9bfd7e9) : 5 relevés, ci-dessus. Je les ai vérifiés à la main dans le code, contrastes
  calculés.
- `docs/specs/red-night-mode.md` § 3.4 : le sélecteur de photos et l'appareil photo des waypoints sont ajoutés aux écrans
  du système qui restent hors du rouge (f3d6aa0).
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : vert ; `CI=true ./gradlew help` : vert.
- CI « CI » de b47f676 (49396317253) : verte, contrôle sur l'émulateur compris.

Code prêt pour l'essai : rien de nouveau à l'écran ; `LightBackgroundsTest` à reprendre dans la version d'essai, avec ses 5 relevés (3 à corriger dans « Soleil et vue », 2 exceptions à ajouter) (b47f676)

## 34. 2026-12-16 — Changement de méthode : tout est codé

Demande de l'utilisateur du 2026-12-16, transmise par la session maître : coder jusqu'au bout sans poser de question,
chaque question ouverte prenant ma recommandation, puis ajouter à la fin du rapport une liste de ce qui a changé.

### 34.1 Où en sont mes tâches

- **P41.16, mode nuit rouge** : P41.16.1 à P41.16.5 sont codés. Il reste P41.16.7 (mesures et essai de nuit), qui se
  fait sur le téléphone.
- **P41.17, tuto du premier lancement et guide** : P41.17.1, P41.17.2, P41.17.3 et P41.17.5 sont codés, ainsi que le
  téléchargement contrôlé et l'effacement des images de P41.17.4. Il reste P41.17.6, l'essai par l'utilisateur.
- **Questions ouvertes** : aucune. Les questions 1 à 19, « Tuto 20 », 5 a et 7 b ont toutes leur réponse, et elles
  sont codées.
- **Essai de edabc4e (0.4.1008)** par la session maître, en clair, en sombre, à × 1,3 et en rouge : conforme, aucun
  plantage.

### 34.2 Ce qui ne peut pas se faire ici

Les six illustrations du tour (P41.17.4) se refont sur l'application, sur un émulateur, avec des cartes libres. Le
conteneur de cette session n'a pas d'émulateur. Elles seraient ensuite publiées dans la release `tuto-1` du dépôt
public, qui attend l'accord de l'utilisateur (règle 5 : rien de public).

**Choix par défaut** : d'ici là, le tour s'affiche sans images. C'est déjà le comportement du code, puisque
`TutorialAssets.published` est vide. Rien n'est téléchargé, rien n'est publié, et chaque étape montre sa bulle et sa
mise en avant sans illustration.

### 34.3 Vérifications

Rien n'est nouveau dans le code depuis b47f676 : vert en local et en CI, contrôle sur l'émulateur compris. Ce commit
ne touche que le journal et le rapport.

- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : vert ; `CI=true ./gradlew help` : vert.
- CI « CI » de c0c90cc (49734691984) : verte, contrôle sur l'émulateur compris. L'APK de debug de ce run est
  l'artefact `toolmap-debug-apk` (16971162082). Aucune release : la branche reste privée.

## Pour l'utilisateur : ce qui a changé

Sur le téléphone :

- **Mode nuit rouge** : l'interrupteur « Mode nuit » du menu met maintenant tout l'écran en rouge sombre (cartes,
  menus, fenêtres, sélecteurs de date et d'heure) pour garder la vue de nuit. Il reste tel qu'on l'a laissé d'un
  lancement à l'autre, sans s'allumer ni s'éteindre seul.
- **Réglages ▸ Affichage ▸ « Mode nuit »** choisit ce que fait l'interrupteur : « Tout en rouge » (par défaut) ou
  « Carte sombre » (l'ancien mode). En rouge, un curseur règle la luminosité de l'écran, de celle du téléphone jusqu'au
  plus bas.
- **Les cartes en rouge** sont en négatif : fond sombre, traits et écritures clairs.
- **Les barres du système** (heure, navigation) sont masquées tant que le rouge est allumé.
- **Les boutons pleins en rouge** ont un fond presque noir, un texte clair et un bord rouge, pour être lisibles.
- **« Rétablir les réglages par défaut »** éteint aussi le rouge ; le bandeau propose « Annuler » pendant quelques
  secondes.
- **Ce qui reste hors du rouge** : ce que dessine Android lui-même (clavier, notifications, partage, choix d'un
  fichier, sélecteur de photos, appareil photo, écran de verrouillage).
- **Premier lancement** : un petit tour guidé présente les six grandes fonctions, avec une bulle et la fonction mise
  en avant. « Passer le tuto » l'arrête à tout moment, et la carte reste telle quelle.
- **L'accueil du tour** propose des cartes conseillées pour la France. « Changer » ouvre la liste des pays (France,
  Suisse, Allemagne, États-Unis, Royaume-Uni, autre), et la carte se centre sur le pays choisi.
- **Le tour s'affiche sans images** pour l'instant : les six illustrations attendent d'être refaites et votre accord
  pour leur mise en ligne (choix par défaut).
- **« Guide des fonctions »**, dans le menu « Plus », rouvre à tout moment un petit guide « Où est quoi ». Toucher une
  ligne montre la fonction sur l'écran.
- **Thème sombre et grands textes** : au réglage de police du téléphone à 130 %, les noms des tuiles du menu
  (« Verrouiller »…) se réduisent juste assez pour ne plus être coupés (choix par défaut).
- **Grands textes encore** : « Changer » reste sur sa ligne dans la liste des pays, et les chiffres des pastilles du
  tour restent dans leur rond (choix par défaut).

Code prêt pour l'essai : P41.16.1 à P41.16.5, P41.17.1 à P41.17.5 (sans les six images du tour, attendues avec votre accord), garde des fonds clairs ; liste ci-dessus (c0c90cc)

## État à l'arrêt (16/12/2026)

Arrêt demandé par l'utilisateur le 16/12/2026, transmis par la session maître : « Wrap up tout les sous session, nous
allons passer à 1 seul session. Ne fini pas les projets, écrit juste ou chaqu'un en est. » Aucun travail n'était en
cours à l'arrêt : le dossier de travail était propre, tout est committé et poussé.

### Fini et vérifié

- **P41.16.1 à P41.16.5, mode nuit rouge** :
  - filtre de couleur sur la fenêtre (`RedNightWindow`, `LocalRedNight`) et carte en négatif ;
  - barres du système masquées, luminosité réglable, boutons pleins lisibles en rouge (réponse 7 b) ;
  - enveloppes des fenêtres dans `ui/theme` (`Windows.kt`, `Controls.kt`, spec § 3.3.1) ;
  - réglages (`nightKind`, `redBrightness`) ;
  - ADR-220 à ADR-224.
- **P41.17.1, P41.17.2, P41.17.3 et P41.17.5, tour du premier lancement et « Guide des fonctions »** :
  - `fr.toolmap.tutorial` : `TutorialOverlay`, `MapTutorial`, `TutorialLayer` ;
  - `:core` `fr.toolmap.core.tutorial` ;
  - liste des pays, guide dans « Plus » ;
  - ADR-225 à ADR-229.
- **P41.17.4, partie sans image** : téléchargement contrôlé (taille et SHA-256) et effacement des illustrations
  (`TutorialAssets`, `TutorialDownloader`).
- **Gardes** : `WindowWrappersTest` (fenêtres et bouton hors des enveloppes) et `LightBackgroundsTest` (fonds clairs
  écrits en dur), dans `core/src/test/kotlin/fr/toolmap/core/night/`.
- **Thème sombre et police à 1,3** : corrigé, puis conforme à l'essai de edabc4e par la session maître sur l'émulateur
  (clair, sombre, × 1,3, rouge allumé puis éteint, aucun plantage).

### Commencé et non fini

Rien : aucun fichier modifié hors commit.

### Reste à faire

- **P41.17.4, les six illustrations du tour** : les refaire sur un émulateur réglé en français, sur cartes libres
  (spec `docs/specs/first-launch.md` § 3.4), les montrer à l'utilisateur, puis, après son « oui » et son feu vert, les
  publier. Ensuite, remplir `TutorialAssets.published` (nom, taille, SHA-256, crédit).
- **P41.16.7** : mesures et essai de nuit sur le téléphone.
- **P41.17.6** : essai du tour par l'utilisateur sur le téléphone.
- **Statuts de `docs/PLAN.md`** : P41.16 et P41.17 restent 🔄 jusqu'à ces essais.

### Bloqué, et pourquoi

- **Les six images du tour** : pas d'émulateur dans un conteneur cloud.
- **La release `tuto-1`** : elle serait sur le dépôt public, ce qui demande l'accord de l'utilisateur (rien de public
  sans lui). D'ici là, `TutorialAssets.published` reste vide et le tour s'affiche sans images, sans rien télécharger.

### Dernier commit et CI

- **Dernier commit de code et de rapport avant cette section** : eacd3bd (0.4.1010). CI « CI » 49738579931 verte,
  contrôle sur l'émulateur compris. Run précédent : c0c90cc, 49734691984, vert, artefact `toolmap-debug-apk`
  16971162082.
- **Ce commit** : rapport seul, `[skip ci]`.
- **Branche** : `claude/amazing-wright-zbaqpk`, privée (`.conception-privee` à la racine), aucune release.

### Pièges à connaître pour reprendre

- **Ordre des commandes** : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug`, puis
  `CI=true ./gradlew help`. Lancées ensemble, l'empreinte de `version.properties` ne correspond plus aux sources.
- **Locale** : lancer Gradle avec `LANG=C.UTF-8 LC_ALL=C.UTF-8`, à cause des textes français des tests.
- **Fenêtres et boutons** : passer par les enveloppes de `fr.toolmap.ui.theme`. Une fenêtre ou un `Button` de Material
  appelé directement reste hors du rouge, et `WindowWrappersTest` le refuse. Pour un `ExposedDropdownMenu`, il faut
  d'abord écrire son enveloppe.
- **Couleurs de fond** : un fond clair écrit en dur fait échouer `LightBackgroundsTest`. Prendre la couleur du thème,
  ou ajouter une exception avec sa raison, seulement si aucun texte du thème n'est posé dessus.
- **Rendus Robolectric** : `-Ptoolmap.renders=<dossier>` (`TutorialRenderTest`, `DarkLargeRenderTest`) ; police par
  `RuntimeEnvironment.setFontScale`. L'écran par défaut de Robolectric est petit : dans un test de l'application
  entière, « Passer le tuto » est sous le bas de l'écran (`performScrollTo`, `SkipWelcome.kt`).
- **Noms des tuiles** (`TileLabel`, `PanelParts.kt`) : ils se réduisent avec une marge de 5 %. Sans cette marge,
  l'arrondi de la mise en page coupait encore « Verrouiller ».
- **Bulles du tour** : `minLines = 3` seulement pour les étapes numérotées. La spec demande une hauteur fixe d'une étape
  à l'autre, mais pas pour la fin ni pour une ligne du guide.
- **Essai du rouge sur l'émulateur** : le bandeau « Annuler » ne reste que 4 s, et éteindre le rouge fait revenir les
  barres, ce qui déplace l'écran. Relire l'écran (`uiautomator dump`) juste avant de toucher.
- **Messages vers la session maître** : ils échouent depuis cette session (HTTP 401) ; le rapport servait de canal.

Code prêt pour l'essai : P41.16.1 à P41.16.5, P41.17.1 à P41.17.5 (sans les six images du tour, attendues avec l'accord de l'utilisateur), gardes des fenêtres et des fonds clairs ; arrêt du 16/12/2026, rien en cours (eacd3bd)
