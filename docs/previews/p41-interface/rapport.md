# Rapport de la session `p41-interface` : mode nuit rouge (A7) et premier lancement guidé (A12)

> Session cloud du 2026-12-08 : P41.16 et P41.17, `docs/plan-propositions-2026-12.md` § 3.8. Branche
> `claude/wonderful-sagan-hkhxqz`, partie de `conception/groupes-hierarchiques` (c28eaa1), `.conception-privee` gardé.
> Conception seule : aucun fichier de l'application n'a changé, ni le journal, le plan, les décisions, `ui-index.md`,
> `CLAUDE.md` ou `version.properties`. Les choix de l'utilisateur sont attendus dans `questions.md` (11 questions).

## 1. Ce qui a été fait

| Fichier | Contenu |
|---|---|
| `nuit-rouge.html` ; `img/q1-*`, `img/q2-*`, `img/q4-*` (14 images) | A7 : l'écran actuel (« Mode nuit » à 60 %), trois rendus de la carte sous le rouge, la trace qui disparaît sans éclaircissement, trois façons d'allumer le rouge, Réglages ▸ Affichage actuel et proposé, les barres du téléphone masquées ou non |
| `img/rendu-menu-jour.png`, `rendu-menu-nuit.png`, `rendu-reglages-affichage-nuit.png` | Rendus réels du code de la 0.4.293 : tests `MainMenuRenderTest` et `SettingsRenderTest` du dépôt, lancés avec `-Ptoolmap.renders=<dossier>` |
| `accueil.html` ; `img/q6-*`, `img/q11-a.png` (9 images) | A12 : le premier lancement actuel, trois formes d'accueil (trois panneaux sur la carte, trois pages, une page), « Revoir l'accueil » dans « Plus » |
| `questions.md` | 11 questions (1 à 5 : A7 ; 6 à 11 : A12), dont la réponse à « auto suppressions du tuto poir garder de la place » (question 10, place mesurée) |
| `docs/specs/red-night-mode.md` | Spec A7 : la transformation, les solutions T1 à T4, les fenêtres à filtrer, les limites, la carte et les traces sous le rouge, la luminosité, l'allumage et la sortie, les réglages, les textes, les tâches P41.16.1 à P41.16.7, 3 décisions proposées |
| `docs/specs/first-launch.md` | Spec A12 : la forme, les trois étapes, les cartes par pays, les autorisations, la zone autour de soi, qui voit l'accueil, l'auto-suppression, les tâches P41.17.1 à P41.17.6, 4 décisions proposées, un constat sur « Enregistrer une zone » |

Commits : 58976f5 (aperçus A7), bd91ef3 (aperçus A12), 44426b1 (specs et questions), 6c25f9d (corrections après
contrôle, § 4), puis celui de ce rapport.

Comment les aperçus sont faits :

- les écrans sont reconstitués en HTML d'après le code Compose de la 0.4.293 (textes, tailles, couleurs du thème) et
  comparés aux rendus réels `img/rendu-*` ; ce ne sont pas des captures d'écran (pas d'émulateur dans le conteneur) ;
- fonds de carte : captures déjà dans le dépôt (`docs/previews/p24-images/emulateur-0.4.72-z11.png` pour A7,
  `emulateur-0.4.74-dezoom.jpg`, réticule effacé, pour la zone d'A12) ; la France au zoom 5 de `q6-actuel` est dessinée
  d'après Natural Earth (domaine public), aux couleurs d'OpenStreetMap ; la trace, le point de position et le waypoint
  sont inventés : aucune position réelle ;
- le rouge est la matrice exacte de la spec, appliquée en sRGB par `feColorMatrix` à l'écran reconstitué ; la carte
  assombrie à 60 % est `brightness(.4)`, ce que fait aujourd'hui `raster-brightness-max × (1 − 0,6)` ;
- PNG : Chromium (Playwright) à 412 px CSS, échelle 2 (824 px de large), chaque section seule, puis palette de 256
  couleurs (32 à 630 Ko l'image).

## 2. « Auto suppressions du tuto poir garder de la place » : la réponse courte

Un APK installé ne peut pas être modifié par l'application : ce qu'il contient y reste jusqu'à la mise à jour suivante.
Google Play sait installer un module puis le retirer (« your app can request to uninstall features at a later time »,
page Play Feature Delivery, § 3), mais seulement pour une application distribuée par le Play Store ; ToolMap l'est par
GitHub. Mesuré : l'accueil dessiné par le code pèserait 40 à 80 Ko, soit 0,05 à 0,1 % de l'APK de 83,2 Mo, le poids de 2
à 4 tuiles de carte. La place qui compte est celle de la zone hors ligne de l'étape 3 (≈ 34 Mo pour 10 km), que
l'utilisateur choisit et voit avant de l'enregistrer. Proposé (question 10 a) : un accueil sans image ni téléchargement,
qui ne laisse qu'une case « accueil vu » dans les réglages : il n'y a rien à supprimer.

## 3. Sources consultées

Code de la base (0.4.293) :

- mode nuit : `core/src/main/kotlin/fr/toolmap/core/settings/AppSettings.kt` (`MapDisplaySettings`, ligne 148,
  `nightPercent`, `darkening`), `core/src/main/kotlin/fr/toolmap/core/layers/StackToStyle.kt`,
  `app/src/main/kotlin/fr/toolmap/map/MainMenu.kt`, `app/src/main/kotlin/fr/toolmap/settings/SettingsEntries.kt` ;
- carte : `app/src/main/kotlin/fr/toolmap/map/MapViewLifecycle.kt:21` (`MapView(context)`, donc SurfaceView),
  `map/MapController.kt:187` (logo et attribution de MapLibre masqués), `map/TrackOverlay.kt` (`CASING_LAYER`),
  `core/src/main/kotlin/fr/toolmap/core/track/TrackModel.kt:85` (`PathStyle.DEFAULT_COLOR` = #E53935) ;
- fenêtres : `app/src/main/kotlin/fr/toolmap/ui/theme/Controls.kt:191` et `:218`, `share/ShareScreen.kt:1545`,
  `map/MapOverlays.kt:245`, `share/QrScanner.kt:43`, `map/PointApps.kt:55`, les 4 écrans de `operation/` ;
- premier lancement : `core/src/main/kotlin/fr/toolmap/core/state/WorkState.kt`,
  `core/src/main/kotlin/fr/toolmap/core/layers/Workspace.kt` (`Workspaces.randoEte`, `randoHiver`),
  `core/src/main/resources/builtin-sources.aqx` et `online-catalog.aqx`, `data/src/main/kotlin/fr/toolmap/data/settings/SettingsStore.kt` ;
- autorisations : `app/src/main/kotlin/fr/toolmap/map/MapScreen.kt` (`withLocationPermission`, ligne 981),
  `ui/NotificationAsk.kt`, `download/DownloadScreen.kt`, `share/ShareAlerts.kt` ;
- zone : `app/src/main/kotlin/fr/toolmap/maps/MapsViewModel.kt` (`areaRows`), `maps/SaveAreaPanel.kt`,
  `core/src/main/kotlin/fr/toolmap/core/maps/SaveArea.kt` (`ZoneStrips`, ligne 104),
  `core/src/main/kotlin/fr/toolmap/core/tiles/TilePlanner.kt:342` (`DEFAULT_TILE_BYTES`), `download/ZoneEstimator.kt`,
  `data/src/main/kotlin/fr/toolmap/data/download/ZoneDownloader.kt`, `BulkPolicy.kt` ;
- panneaux : `app/src/main/kotlin/fr/toolmap/map/PanelParts.kt:78` (`BarPanel`).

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
- [Natural Earth](https://github.com/nvkelso/natural-earth-vector) (domaine public) : pays, frontières, fleuves, lacs et
  villes du fond de `q6-actuel` ;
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

Carré centré à 45,2° N ; tuiles de chaque zoom qui couvrent le carré (formules des tuiles Web Mercator, calcul de cette
session) ; « ce que montre Rando été » d'après `Workspaces.randoEte` (OSM 1–8, OpenTopoMap 9–11, SCAN 25 12–17, pentes
à tous les zooms) borné aux zooms 6 à 16.

| Côté | OSM z6–8 | OpenTopoMap z9–11 | SCAN 25 z12–16 | Pentes z6–16 | Total | À 20 Ko la tuile | « Enregistrer une zone » actuel, curseur à 16 |
|---|---|---|---|---|---|---|---|
| 5 km | 3 | 4 | 242 | 249 | 498 | ≈ 10 Mo | 1 268 tuiles, ≈ 25 Mo |
| **10 km** | 3 | 6 | 840 | 849 | **1 698** | **≈ 34 Mo** | 4 268 tuiles, ≈ 85 Mo |
| 20 km | 3 | 9 | 3 006 | 3 018 | 6 036 | ≈ 120 Mo | 15 113 tuiles, ≈ 300 Mo |

20 Ko = `TilePlanner.DEFAULT_TILE_BYTES`, l'estimation de ToolMap tant qu'aucune tuile de la carte n'est stockée : les
vrais poids n'ont pas pu être relevés (serveurs fermés, § 7).

### 4.3 Le rouge (A7)

Le piège de la trace : la couleur par défaut #E53935 donne sous la matrice R' = 0,2126 × 229 + 0,7152 × 57 + 0,0722 × 53
= 93 (luminosité 0,37) ; le blanc de la carte assombrie à 60 % donne 255 × 0,40 = 102 (0,40). Mesuré sur les aperçus
(valeur du rouge, sur 255) :

| Aperçu | Trait de la trace | Carte autour |
|---|---|---|
| `q1-piege` : trace actuelle, carte à 60 % | 87 | 87 à 99 : la trace disparaît |
| `q1-a` : trait clair bordé de noir | 254 | 87 à 99 : 2,6 fois plus lumineux (critère de P41.16.4 : 2 fois) |
| `q1-b` : carte en négatif | 250 | 6 à 42 |
| `q1-c` : carte pleine | 87 | 214 à 248 (trait sombre sur fond clair) |
| `q1-actuel` : aujourd'hui | (228, 57, 53) | (99, 100, 99) et (85, 87, 71) |

Aucun vert ni bleu : dans les aperçus en rouge (`q1-a`, `q1-b`, `q1-c`, `q1-piege`, `q2-a`, `q4-a`), aucun pixel sous la
légende n'a un vert ou un bleu au-dessus de 8 ; dans `q4-b`, seuls l'heure, les icônes et le trait du bas (dessinés par
le téléphone) restent blancs, comme voulu. C'est le contrôle proposé pour les captures de l'émulateur (P41.16.2).

Ce que le filtre doit couvrir (comptes du 2026-12-08 sur la 0.4.293) : 49 couleurs écrites en dur dans 20 fichiers hors
du thème, 367 dessins vectoriels, 76 `AlertDialog` (37 fichiers) et 27 `DropdownMenu`, presque tous par les enveloppes
de `ui/theme/Controls.kt`, 19 `ModalBottomSheet` dans 17 fichiers (sans enveloppe), 1 `Dialog` et 1 `Popup` nus,
3 `Toast` (dont un seul dans l'usage normal).

## 5. Constats en passant

- **La carte est une SurfaceView** (`MapView(context)`) : un filtre posé sur les vues ne l'atteint pas ; d'où la
  TextureView pendant le rouge (T1), ou le repli T3.
- **La trace rouge par défaut disparaît sous le rouge** sur une carte assombrie (§ 4.3) : pendant le rouge, trait clair
  sur bordure sombre (P41.16.4).
- **Les écrans du mode « Opération » (P39) contournent les enveloppes du thème** : `operation/OperationScreen.kt`,
  `OperationAdmin.kt`, `OperationLeave.kt` et `OperationEntry.kt` importent `AlertDialog` (12 appels) et `DropdownMenu`
  (1 appel) de Material, pas ceux de `ui/theme` ; ils échappent donc au style « Crête » (P29.10) et échapperaient au
  rouge. Ajouté à P41.16.3.
- **« Enregistrer une zone » ignore les plages d'affichage d'un favori** : avec « Rando été », chaque carte visible part
  de son premier zoom jusqu'au zoom choisi (4 268 tuiles au lieu de 1 698 pour un carré de 10 km). Hors de la demande
  A12 : à montrer en aperçu et à décider à part (`docs/specs/first-launch.md` § 5).
- **Les réglages n'existent qu'après le premier changement** (fichier JSON de `SettingsStore`) : leur absence ne prouve
  pas une première installation ; d'où `firstInstallTime == lastUpdateTime`.
- **Les barres du téléphone ne sont masquées que sur la carte** (réglages « Masquer la barre d'état » et « … de
  navigation », allumés d'office) : en rouge, l'heure et les icônes blanches des autres écrans resteraient (question 4).

Corrections faites pendant la session, en relisant les sources (commit 6c25f9d et ce commit) : les aperçus `q4-a` et
`q4-b` laissaient le fond de Réglages hors du filtre (bleu-gris) ; `q2-b` et `q2-c` montraient le rouge choisi sur un
écran qui n'était pas rouge (ils sont maintenant « rouge éteint ») ; la sortie au lever vise le premier lever qui suit
l'allumage (sinon un rouge allumé de jour s'éteindrait aussitôt) ; la précision de la brique solaire (4 à 6 min) fixe le
critère de P41.16.1 ; le compte des `AlertDialog` est 76, pas 80.

## 6. Pour l'essai sur l'émulateur (règle du 2026-12-08)

Rien n'est codé : l'APK de la branche est celui de la base. Les aperçus de l'état actuel se comparent ainsi (thème sombre
du téléphone : `adb shell cmd uimode night yes`) :

| Aperçu actuel | Écran à ouvrir | Différences voulues |
|---|---|---|
| `q6-actuel` | premier lancement après `adb shell pm clear fr.toolmap` : la France sur OpenStreetMap, zoom 5 | fond redessiné d'après Natural Earth, pas les tuiles d'OSM |
| `q1-actuel` | la carte, Menu ▸ « Mode nuit » allumé (60 %) | fond IGN (capture du dépôt) ; trace, position et waypoint inventés |
| `q2-actuel` (et `rendu-menu-nuit`) | Menu, « Mode nuit » allumé | fond de carte |
| `q2-reglages-actuel` (et `rendu-reglages-affichage-nuit`) | Réglages ▸ Affichage | aucune |
| `q11-a` | Menu ▸ « Plus » déplié | seule la ligne du cadre orange est nouvelle |

CI de la branche : chaque push relance le run « CI » et annule le précédent ; aucune source de l'application n'a changé,
le résultat attendu est celui de la base (run 48074905911 de c28eaa1, vert). Le run du dernier commit tournait encore à
l'écriture de ce rapport.

## 7. Ce que je n'ai pas pu vérifier

- **Rien n'a tourné sur un émulateur** (pas de KVM dans le conteneur) : le filtre de couche sur la fenêtre de
  l'activité et sur celles des boîtes de dialogue, menus et feuilles de Compose (documenté par Android, jamais essayé
  dans ToolMap) ; MapLibre en TextureView (fluidité, coût, défauts éventuels du mode texture, temps de recréation de la
  carte, ≈ 1 s estimé) ; `firstInstallTime == lastUpdateTime` après une installation neuve, et différent après une mise
  à jour ; la lecture du pays (réseau simulé de l'émulateur).
- **Ce qui demande le téléphone de l'utilisateur, de nuit** (P41.16.7) : lisibilité du rouge et de la carte assombrie,
  éblouissement, adaptation des yeux, luminosité minimale réelle (écran OLED ou LCD), batterie sur 30 min ; et pour
  A12, une vraie carte SIM (en itinérance, le réseau donne le pays où l'on est : c'est voulu), l'installation par
  « Partager l'app » sur un autre téléphone (P41.17.6).
- **Les poids réels des tuiles** : les serveurs IGN et OpenTopoMap sont fermés au conteneur ; les poids sont estimés à
  20 Ko la tuile, comme le fait ToolMap avant d'avoir des tuiles.
- **Le gain de R8** : le code est mesuré sans R8 ; les poids donnés sont des majorants.
- **Les aperçus** sont des reconstitutions, sauf `rendu-*` : l'essai du § 6 les compare aux écrans réels.
- **La brique `astro-soleil-lune`** est 🟡 : 13 tests verts contre des éphémérides publiées, à 4 à 6 min près, aucun
  retour terrain.

## 8. Découpage proposé

Détail des contenus : `docs/specs/red-night-mode.md` § 4 et `docs/specs/first-launch.md` § 4. Aucune tâche ne commence
avant le « oui » de l'utilisateur sur les aperçus.

| Tâche | Contenu | Critères d'acceptation | Attend |
|---|---|---|---|
| P41.16.1 | `:core` : réglages (`nightKind`, `redBrightness`, `redOffAtSunrise`, `redSince`), matrice rouge, règle des traces en rouge, « un lever a-t-il eu lieu depuis l'allumage ? » (brique `astro-soleil-lune`) | Tests JVM verts ; un ancien fichier de réglages se relit ; lever et coucher à 6 min près des éphémérides publiées sur 3 cas (45° N au solstice d'été et à l'équinoxe, nuit polaire à 70° N en décembre) | questions 2, 3, 5 |
| P41.16.2 | `:app` : filtre de la fenêtre de l'activité, `MapView` en TextureView pendant le rouge (recréée, caméra et style gardés), luminosité de la fenêtre, barres masquées | Capture de l'émulateur en rouge : aucun pixel de l'application avec un vert ou un bleu au-dessus de 8 ; 20 allers-retours sans plantage ni carte vide ; `smoke.sh` vert | questions 4, 5 |
| P41.16.3 | Fenêtres secondaires : `AlertDialog`, `DropdownMenu` (dont les 4 écrans du mode « Opération »), enveloppe des `ModalBottomSheet` (17 fichiers), `Dialog`, `Popup`, aperçu de l'appareil photo, `Toast` de `PointApps` | Captures d'une boîte de dialogue, d'un menu et d'une feuille en rouge (même contrôle) ; test qui refuse une fenêtre de Compose appelée hors des enveloppes de `ui/theme` | — |
| P41.16.4 | Traces éclaircies pendant le rouge, rendu de la carte choisi | Capture : trait de la trace au moins 2 fois plus lumineux que la carte qui l'entoure | question 1 |
| P41.16.5 | Menu et Réglages ▸ Affichage, aide du mode, `ui-index.md` | Captures de l'émulateur à côté des aperçus validés | questions 2, 3, 5 |
| P41.16.6 | Sortie au lever du soleil | Tests à horloge simulée : allumé à 22 h, éteint au lever du lendemain ; allumé à 10 h, encore allumé à 18 h ; nuit polaire, toujours allumé ; sur l'émulateur (position et heure simulées), le rouge s'éteint au lever | question 3 |
| P41.16.7 | Mesures : images par seconde avec et sans rouge (émulateur, `tools/perf`), puis essai de nuit sur le téléphone | Écarts consignés au journal ; si la TextureView coûte trop (seuil à fixer avec l'utilisateur), passage à T3 par un nouvel ADR | — |
| P41.17.1 | `:core` : `RecommendedMaps`, choix du pays (réseau, SIM, langue), plan « ce que montre le favori » (zooms 6 à 16), drapeau `welcomeSeen` | Tests JVM : France → « Rando été », Suisse → swisstopo, pays inconnu → OpenTopoMap ; « Rando été » sur 10 km à 45,2° N = 1 698 tuiles ; un ancien fichier de réglages se relit | questions 8, 9 |
| P41.17.2 | `:app` : l'accueil dans la forme choisie, étape 1 (pays lu sur le téléphone), « Passer », Retour, glissement | Montré après une première installation, pas après une mise à jour (test Robolectric) ; appareil sans téléphonie : pays de la langue, aucune exception ; « Passer » ferme tout depuis chaque étape ; captures à côté des aperçus validés | questions 6, 9, 10 |
| P41.17.3 | Étape 2 : les demandes d'autorisation existantes, états « Accordée » et « Réglages », Notifications cachée avant Android 13 | Sur l'émulateur (API 34) : chaque bouton ouvre la fenêtre du système, l'état suit au retour | question 7 |
| P41.17.4 | Étape 3 : carte sur la position, carré, tailles, estimation, téléchargement existant, cas sans position | Travail de téléchargement créé avec le plan attendu (test) ; sur l'émulateur, une zone de 1 km se télécharge et s'affiche hors ligne | question 8 |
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
4. L'accueil est dessiné par le code (Compose, icônes de l'application, vraie carte), sans image ni contenu
   téléchargé ; seul un drapeau `welcomeSeen` reste dans les réglages.
5. L'accueil n'est montré qu'après une première installation (`firstInstallTime == lastUpdateTime`), jamais après une
   mise à jour.
6. Les cartes conseillées viennent d'une table par pays dans `:core` ; le pays se lit sans autorisation (réseau mobile,
   SIM, langue), en testant d'abord les fonctions de téléphonie de l'appareil.
7. La zone de l'accueil enregistre ce que montre la carte choisie à chaque zoom (plages d'affichage du favori), zooms 6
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
- Ouverts : `github.com` (API), `raw.githubusercontent.com`, `developer.android.com`, `fonts.googleapis.com` (police
  Roboto des aperçus).

## 12. Briques de la Library

- **`android-en-session-cloud`** (méthode, § 2) : le 429 de Maven Central sur `android-all-instrumented` se contourne en
  préchargeant le fichier depuis le miroir de Google. Cela a débloqué les tests de rendu Robolectric du dépôt, donc les
  rendus réels `img/rendu-*`.
- **`astro-soleil-lune`** (🟡) : retenue pour la sortie au lever (P41.16.6), pas encore reprise. Elle a donné l'API
  (`SolarCalculator.calculate(date, latitude, longitude, zone)`, drapeaux de jour et de nuit polaires), sa précision
  vérifiée (4 à 6 min, qui fixe le critère de P41.16.1) et la marche à suivre (copier `SolarCalculator` et `SunTimes`
  avec leurs tests, package renommé).
- **`captures-compose-robolectric`** (méthode) : non lue ; le dépôt a déjà ses propres tests de rendu, utilisés tels
  quels.
- Rien dans la Library pour un écran d'accueil, les autorisations expliquées ou un filtre de couleur.

Conception prête, en attente des choix
