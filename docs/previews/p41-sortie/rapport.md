# P41.6, P41.7, P41.8 — Sortie : rapport de la conception

Session cloud `p41-sortie`, 2026-12-08, branche `claude/gifted-bell-dgm6e5` (partie de
`conception/groupes-hierarchiques`, marqueur `.conception-privee` gardé). Consigne : `docs/BRIEF-p41-sortie.md` ;
propositions d'origine : `docs/plan-propositions-2026-12.md` § 3.4 (N4, A8, N8). Aucun code de l'application n'est
écrit : spécification, aperçus, questions, et des tests de rendu (`src/test`) qui ne servent qu'aux aperçus.

**Deuxième version.** La session maître a contrôlé la première (c671569) sur l'émulateur et relevé 23 défauts, avec
des captures réelles (commit 41cde6e). Les aperçus ne sont plus des dessins : ce sont des rendus du code de
l'application à la taille du téléphone de l'essai, où ce qui est proposé est dessiné avec les pièces de l'application.
La correspondance des 23 points est au § 5.

**Puis, le même jour, mise d'accord avec le choix de l'utilisateur** transmis par la session maître : l'heure à ne pas
dépasser pour l'alerte de demi-tour est **le dernier soleil derrière les crêtes au point d'arrivée** (question 6 de
`p41-relief`, réponse c ; 16:06 dans l'exemple). La spécification dit ce que fait l'alerte quand les altitudes de ce
point manquent (§ 2.3 : repli sur le coucher du soleil, toujours dit ; image 7b, question 15). Ce qui a changé : § 5 bis.

**Troisième version (2026-12-09).** La session maître a fait le contre-essai de la deuxième (11c8fdd à 4c55dd9) :
22 des 23 défauts corrigés, le 22 en partie, et 16 points nouveaux (le 22, N1 à N15, et un nombre de ce rapport). Ce
que j'en ai fait, point par point : § 12.

**Choix de l'utilisateur (2026-12-09).** Ses réponses aux 15 questions et la règle des licences des cartes, transmises
par la session maître ; ce que j'en ai fait : § 15. La conception est arrêtée, en attente du feu vert pour le code.

**Contre-essai des choix (2026-12-09).** La session maître a contre-essayé ce travail : six points, une image
manquante (la feuille de départ d'office) et une proposition à poser en question. Ce que j'en ai fait : § 16, avec
deux questions nouvelles (16 et 17). La conception est prête, en attente des choix.

**Deuxième contre-essai des choix (2026-12-09).** La session maître a contre-essayé b2abbea et 7880eb1 : six défauts
de texte, une remarque pour la tâche P41.6.5, et la question 17 à montrer. Ce que j'en ai fait : § 17, avec trois
images de plus, « Enregistrer une zone » aujourd'hui et avec la ligne « Altitudes (soleil, vue) » cochée ou non (7c à
7e). La conception est prête, en attente des choix.

**Troisième contre-essai des choix (2026-12-09).** La session maître a contre-essayé 69a40f4, 432da0a et d3ae078, et
la fusion : six défauts, dont la durée coupée dans la pastille, à montrer corrigée. Ce que j'en ai fait : § 18, avec
une image de plus, 3b (l'image 3 avec la durée d'un bloc). La conception est prête, en attente des choix.

**Troisième et quatrième pages de choix (2026-12-12).** Les réponses de l'utilisateur, transmises par la session
maître : 16 A (le menu par-dessus la pastille), 3 b A (la durée d'un bloc), V A (les images refaites après le 9
décembre) et 17 A (la ligne « Altitudes (soleil, vue) » cochée avec l'heure de demi-tour) ; avec les réponses 10 a et 11
a de la session relief, cette ligne compte ce qu'elle ajoute (62 tuiles et 7,9 Mo pour la zone des images, 607 tuiles et
22,6 Mo en tout). Ce que j'en ai fait : § 19. Toutes les questions ont leur réponse : la conception est prête, choix
reçus.

## 1. Ce que j'ai fait

| Fichier | Contenu |
|---|---|
| `docs/specs/sortie.md` | La spécification : ce qui existe (lu dans le code et vu sur les captures), allure apprise, heure à ne pas dépasser (le dernier soleil derrière les crêtes, et sans altitudes le coucher du soleil), calcul et états de l'heure de demi-tour, retour par le même chemin (et le défaut d'arrivée à reproduire), sortie confiée (feuille, veilleur, alarme, « Que faire », texte du 112), trame `OUTING`, cas limites, autorisations, vie privée, vérifications |
| `docs/previews/p41-sortie/index.html` | La galerie : les 61 images dans l'ordre, clair et sombre côte à côte, avec ce que chacune montre, la question qu'elle sert et vos choix (Retenu, Non retenu, Validée) |
| `docs/previews/p41-sortie/img/` | 61 PNG de 822 × 1828 px (411 × 914 dp à ×2) : images 1 à 25, avec 1b, 1c, 1d, 3b, 5a, 5b, 7b, 7c, 7d, 7e, 9a, 9b, 9c, 14a, 14b, 21a, 21b, 21c et 22b (44 images), et une version sombre (`-nuit`) de 1d, 3, 3b, 4, 5, 5a, 6, 7, 7c, 7d, 7e, 21, 21a, 21b, 21c, 22 et 23 (17 images ; 5b et 22b n'en ont pas) |
| `docs/previews/p41-sortie/questions.md` | Vos réponses, mot pour mot : les 15 du 2026-12-09, puis celles des 3e et 4e pages de choix (2026-12-12 : 16, 3 b, V et 17) ; les 17 questions telles que posées, recommandation en premier, images à regarder, et votre choix sous chacune |
| `docs/previews/p41-sortie/carte.svg` | La carte inventée des aperçus (courbes de niveau, lacs, forêts, sentier, parking), posée sur Chamonix |
| `docs/previews/p41-sortie/carte-zone.svg` | La même région vue de plus haut (zoom 10,4), pour « Enregistrer une zone » (images 7c à 7e) : `carte.svg` réduite au centre, et autour d'autres sommets, un lac, des forêts et la route de la vallée |
| `app/src/test/kotlin/fr/toolmap/outing/OutingSceneRenderTest.kt` | 83 tests Robolectric : chaque écran à 411 × 914 dp (`w411dp-h914dp-xhdpi`), avec le vrai code d'aujourd'hui (`MapTopChrome`, `MapInfoBoxes`, `RecordingChip`, `TargetHud`, `FollowHud`, `GoToStartSheet`, `PositionMenuPanel`, `RecordStartDialog`, `SettingsScreen`, `MainPage` du partage, `MapBottomBar`, `SaveAreaPanel` et `SaveAreaOverlay` avec un vrai `MapsViewModel`…), et les morceaux proposés ; les popups et les fenêtres sont rendus à part avec leur place à l'écran et une marge transparente de 24 dp, pour que le cadre « NOUVEAU » et son étiquette ne soient jamais coupés |
| `app/src/test/kotlin/fr/toolmap/outing/OutingParts.kt` | Les morceaux proposés, faits des composants de l'application (`MapPill`, `GroupBlock`, `SettingRow`, `SwitchRow`, boutons et thème de ToolMap) : bande et puce de demi-tour, durée d'un bloc dans la ligne des chiffres de la pastille (image 3b), bandeau de la carte, feuille et frise, ligne de la feuille de départ, blocs « Ma sortie » et « Vous veillez », feuille « Confier ma sortie », écran d'alarme, « Que faire » (avec le jeton estompé du membre sur sa petite carte) ; l'écran verrouillé et ses notifications à la manière d'Android 16 (icône du lanceur, chevron) ; le cadre « NOUVEAU » (pointillé autour de l'élément, étiquette contrastée), dessiné par-dessus tout l'écran (`MarkLayer`) ; la scène « Enregistrer une zone » (`ZoneScene`, avec le vrai panneau) et `ReliefLabelResources`, qui ne fait que donner son nom à la ligne « Altitudes (soleil, vue) » |
| `tools/sortie/scenes.py` | La carte de chaque scène : `carte.svg` avec ce que ToolMap dessine par-dessus à ce moment (trace en cours, traînée, trace suivie, chemin d'« Aller vers », cible, position) |
| `tools/sortie/rasterise.cjs` | Ces cartes en PNG (Playwright), à la taille de l'écran |
| `tools/sortie/assemble.py` | L'assemblage : chaque morceau proposé posé dans son écran (une ligne insérée dans un panneau, une bande sous des chiffres, un bloc dans une page qui défile), les popups et les fenêtres à leur place, avec leur marge (le cadre « NOUVEAU » déborde sur l'écran autour), l'assombrissement derrière une feuille, la barre d'état posée dessus et la poignée de la zone des gestes |
| `tools/sortie/rendus.sh` | Tout refaire en une commande (§ 9) |
| `tools/sortie/demi_tour.py` | Prototype du calcul : allure DIN ou apprise, soleil (algorithme de la NOAA ; le dernier soleil derrière les crêtes repris de `p41-relief`), heure de demi-tour par dichotomie (avec les marges de 15 et 30 min), et les chiffres de chaque image, avec et sans les altitudes du parking, et ceux de l'exemple à part du crochet du Lac Vert (`detour_story`, images 14a et 14b) |
| `tools/sortie/carte.py`, `tools/sortie/trace.json` | Générateur de `carte.svg` ; le sentier en dp, sa longueur et ses repères, lus par `scenes.py` et par les tests |
| `tools/sortie/carte_zone.py`, `tools/sortie/zone.json` | Générateur de `carte-zone.svg` ; l'échelle, la place du parking, le centre de l'écran et les bords de la zone de 10 × 10 km, lus par les tests |

Retirés de la première version : `GuidanceRenderTest`, `OutingBeforeRenderTest`, `tools/sortie/captures.cjs` et
`docs/previews/p41-sortie/rendus/` (remplacés par `OutingSceneRenderTest`), et les dessins HTML de `index.html`.

Rien n'est touché dans les sources de l'application (`app/src/main`, `core/`, `data/`, `p2p/`, `engine/`), ni dans
Gradle, `version.properties`, le journal, le plan ou les décisions (vérifié par `git diff` contre
`origin/conception/groupes-hierarchiques`). `OutingSceneRenderTest` est sauté sans `-Ptoolmap.renders=<dossier>` :
dans `./gradlew check`, il ne fait que compiler.

**Commits** (préfixe `[P41.6–8]`) de cette version : aperçus refaits à 411 dp avec le vrai code de l'écran (11c8fdd) ;
spécification refaite sur l'exemple de Chamonix et marge avant la nuit (65502b1) ; questions, galerie et rapport
(0b5e813, 88542a5) ; mise d'accord avec le dernier soleil derrière les crêtes (e93ddb6, § 5 bis) ; résultat de la CI et
fin du rapport (4c55dd9, `[skip ci]`, § 11). Troisième version : les 16 points du contre-essai (c5d752c, § 12), puis
résultat de la CI et fin du rapport (dernier commit, `[skip ci]`).

## 2. Sources consultées

**Code de ToolMap** (lu le 2026-12-08) :
- temps de marche : `core/src/main/kotlin/fr/toolmap/core/track/TrackStats.kt` (`estimateWalkMillis`, règle
  DIN 33466) ;
- « Aller vers » : `core/src/main/kotlin/fr/toolmap/core/route/GoTo.kt`,
  `app/src/main/kotlin/fr/toolmap/navigate/TargetHud.kt` (pastille et feuille de départ `GoToStartSheet`),
  `app/src/main/kotlin/fr/toolmap/navigate/GoToService.kt` ;
- suivi de trace et alertes : `core/src/main/kotlin/fr/toolmap/core/alert/AlertState.kt` (`FollowRef`),
  `core/src/main/kotlin/fr/toolmap/core/alert/TrackFollower.kt`,
  `core/src/main/kotlin/fr/toolmap/core/alert/AlertEngine.kt`,
  `app/src/main/kotlin/fr/toolmap/alert/AlertController.kt`, `app/src/main/kotlin/fr/toolmap/alert/FollowHud.kt`,
  `app/src/main/kotlin/fr/toolmap/alert/AndroidAlertNotifier.kt` ;
- enregistrement : `app/src/main/kotlin/fr/toolmap/record/RecordingController.kt`,
  `app/src/main/kotlin/fr/toolmap/record/RecordingPanel.kt` (`RecordingChip`),
  `app/src/main/kotlin/fr/toolmap/record/RecordStartDialog.kt` ;
- écran de la carte : `app/src/main/kotlin/fr/toolmap/map/` (`MapTopChrome`, `MapInfoBoxes`, `MapBottomBar`,
  `PositionMenu.kt`) ;
- réglages : `app/src/main/kotlin/fr/toolmap/settings/` (Alertes, Repères ▸ Aller vers un point, Enregistreur) et
  `app/src/main/res/values/strings.xml` (« Y aller », « Définir comme cible », « Partir », « Inverser le sens »,
  « Avertissement de perte de signal », « Mode tableau de bord ») ;
- coordonnées : `core/src/main/kotlin/fr/toolmap/core/geo/CoordinateFormat.kt` (format du texte du 112) ;
- partage : `app/src/main/kotlin/fr/toolmap/share/` (`MainPage`, `ShareComponents.kt`),
  `core/src/main/kotlin/fr/toolmap/core/p2p/Wire.kt` (`MsgType`),
  `core/src/main/kotlin/fr/toolmap/core/p2p/GroupShape.kt` (tracé d'un point du groupe), le manifeste (autorisations
  déjà demandées) ;
- spécifications : `docs/specs/routing.md` § 8 bis, `docs/specs/p2p-sharing.md`, `docs/specs/firebase-relay.md`,
  `docs/specs/problems.md`, `docs/specs/release.md`.

**Contrôle sur émulateur de la session maître** (2026-12-08, Android 16, 1080 × 2400, 411 dp de large, APK de debug
0.4.293, en français) : les 23 défauts (§ 5) et les captures réelles de `docs/previews/p41-captures/` (branche
`conception/groupes-hierarchiques`, commit 41cde6e) : `aller-vers-feuille-depart.jpg`, `aller-vers-pastille.jpg` et
sa version sombre, `aller-vers-enregistrement-hors-chemin.jpg`, `suivi-hors-de-la-trace.jpg`,
`suivi-sens-inverse-arrive.jpg`, `position-panneau-enregistrement.jpg`, `enregistrement-panneau-ouvert.jpg`,
`enregistrer-une-trace-dialogue.jpg`, `reglages-alertes-sombre.jpg`, `reglages-enregistreur.jpg`,
`reglages-reperes-aller-vers.jpg`, `trace-fiche.jpg`, `alpe-*.jpg`.

**Library** : https://github.com/JRRocks/Library (`INDEX.md`), et la brique `astro-soleil-lune`
(https://github.com/JRRocks/Library/blob/main/moteurs/astro-soleil-lune/README.md, 🟡, 13 tests) :
`SolarCalculator.calculate(date, latitude, longitude, zone)` → lever, coucher, midi solaire, jour et nuit polaires,
algorithme de la NOAA, zénith 90,833°. **Ce qu'elle a donné** : l'interface convient ; il lui manque le crépuscule
(zénith 96°). La session `p41-relief` la reprend, itérée, dans `fr.toolmap.core.sun` (`SunDay`, avec le crépuscule
civil) : P41.6 s'en servira au lieu d'en faire une deuxième copie. Le prototype `tools/sortie/demi_tour.py` refait le
même calcul en Python pour l'exemple.

**Choix de l'utilisateur** (transmis par la session maître le 2026-12-08, mot pour mot) : « 6. l'heure de la nuit pour
le demi-tour : c, dernier soleil derrière les crêtes », la variante c étant « Le dernier soleil derrière les crêtes au
point d'arrivée (16:06) : c'est « rentrer au soleil » (froid, neige qui regèle), pas « rentrer de jour » ; il faut les
altitudes autour de ce point. » ; la question 7 du relief (les altitudes hors ligne) reste sans réponse (annoté le
2026-12-09 : tranchée depuis, réponse a, § 15).

**Autres sessions** (branches lues le 2026-12-08) : `p41-relief` (branche `claude/wizardly-curie-wtp8y9`),
`docs/specs/relief-soleil-vue.md` § 4.1 (bandes d'altitudes de l'horizon jusqu'à 60 km), § 5 (horizon,
`TerrainSun.lastDirectSun`, coût), § 9 (hors ligne : « rien n'est inventé », horizon arrêté à la dernière bande lue,
`relief.dem.missing`) et § 11.1, et ses questions 6 (tranchée : c) et 7 (ouverte) ; `p41-interface`, `rapport.md` § 10 (une seule brique du soleil dans `:core`) ;
`p41-sans-reseau` (rien sur la sortie confiée à ce jour).

**Documentation Android** (lue le 2026-12-08) :
- https://developer.android.com/develop/background-work/services/alarms/schedule : `setAlarmClock()` est une alarme
  exacte ; une application qui vise Android 12 ou plus doit déclarer une autorisation « Alarmes et rappels », sinon
  `SecurityException` ; « The system identifies these alarms as the most critical ones and leaves low-power modes if
  necessary to deliver the alarms » ; toutes les alarmes sont annulées à l'extinction (à régler de nouveau au
  `BOOT_COMPLETED`) ; `USE_EXACT_ALARM` est réservée à des cas limités et soumise à une règle de Google Play.
- https://developer.android.com/about/versions/14/behavior-changes-all (« Schedule exact alarms are denied by
  default ») : depuis Android 14, `SCHEDULE_EXACT_ALARM` n'est plus accordée d'office à la plupart des applications
  nouvellement installées qui visent Android 13 ou plus.
- https://developer.android.com/about/versions/14/behavior-changes-14 (« Secure full-screen Intent notifications ») :
  pour une application qui vise Android 14, `USE_FULL_SCREEN_INTENT` est limitée aux appels et aux réveils ; Google
  Play la retire aux autres ; `NotificationManager.canUseFullScreenIntent()` la vérifie,
  `ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT` ouvre le réglage.

Ces pages confirment la spécification (§ 4.7) : autorisation d'alarme exacte avec repli approché, plein écran vérifié
avec repli sur une notification insistante. **Non trouvé** dans ces pages : l'effacement des alarmes par un arrêt forcé
(cas limite du § 4.6), à vérifier sur l'émulateur.

**Cité sans avoir été relu ici** : la norme DIN 33466 (payante) ; la formule vient du code de ToolMap.

## 3. Mesures

**Prototype** (`python3 -I tools/sortie/demi_tour.py`) : centre de Chamonix (45.9237, 6.8694), mardi 8 décembre
2026, coucher 16:48, fin du crépuscule civil 17:22, soleil derrière les crêtes 16:06 (repris de `p41-relief`) ; départ
du parking (1041 m) à 09:07 ; à 12:05, 5,20 km, ↑ 520 m et ↓ 50 m faits (1511 m) ; sommet (1932 m) à 3,06 km et
↑ 421 m.

| Allure | Sommet | Au parking par le sommet | Revenir tout de suite |
|---|---|---|---|
| Règle DIN 33466 | 13:52 (1 h 47) | 16:58 (3 h 05 de descente) | 1 h 54, au parking à 13:59 |
| Apprise : plat 4,2 km/h, montée 330 m/h, descente 480 m/h, pauses 12 %, rythme du jour 1,152 (« 15 % plus lent ») | 14:12 (2 h 07) | 18:11 (3 h 59) | 2 h 23, au parking à 14:28 |

| Heure à ne pas dépasser | Demi-tour, règle DIN | Demi-tour, allure apprise |
|---|---|---|
| **Dernier soleil derrière les crêtes, 16:06** (choix de l'utilisateur) | 13:20 (calcul 13:21), à 2,2 km d'ici, vers 1810 m | **13:00** (calcul 13:00), à 1,3 km d'ici, vers 1696 m |
| Le même, marge 15 min (15:51) | 13:10 (calcul 13:12), à 1,9 km, vers 1775 m | 12:50 (calcul 12:52), à 1,1 km, vers 1667 m |
| Le même, marge 30 min (15:36) | 13:00 (calcul 13:03), à 1,7 km, vers 1740 m | 12:40 (calcul 12:43), à 0,9 km, vers 1639 m |
| Coucher, 16:48 (repli sans altitudes, question 15 A) | 13:45 (calcul 13:46), à 2,9 km, vers 1908 m | 13:20 (calcul 13:24), à 1,9 km, vers 1774 m |
| Coucher moins 30 min, 16:18 (question 15 B) | 13:25 (calcul 13:28), à 2,4 km, vers 1838 m | 13:05 (calcul 13:07), à 1,5 km, vers 1718 m |
| Fin du crépuscule, 17:22 | quitter le sommet avant 14:15 (calcul 14:16) | 13:40 (calcul 13:43), à 2,4 km, vers 1839 m |

Les chiffres des images en viennent : feuille de départ à 09:07, 8,26 km, ↑ 941 m, 4 h 16 et arrivée 13:23 (DIN),
4 h 25 et 13:32 à l'allure habituelle, au parking vers 17:00, après le dernier soleil, demi-tour avant 13:00 (calcul
13:01), à 7,41 km du parking (image 1c) ; à 12:30, 5,80 km du parking, 1594 m, sommet à 2,46 km, ↑ 338 m, 1 h 42
(image 5) ; à 13:00, 6,53 km du parking, 1694 m, sommet à 1,73 km, ↑ 238 m, 1 h 12, et en revenant tout de suite
6,53 km à refaire en 3 h 05, au parking à 16:05 (image 6) ; à 13:55, 1,82 km parcourus et 4,71 km restants (part
faite 0,278), vers 1467 m, toujours 16:05, enregistrement 4 h 48, 8,35 km, ↑ 707 m, ↓ 282 m (image 14) ; images 14a et
14b, un exemple à part (l'aller passé par le Lac Vert, 0,64 km, 12 min ; `detour_story`) : A, demi-tour avant 13:05 à
6,36 km, à 14:00 4,52 km restants (0,289), vers 1450 m, au parking à 16:05, enregistrement 4 h 53, 8,84 km, ↑ 687 m,
↓ 278 m ; B, demi-tour avant 12:55 (calcul 12:58) à 6,12 km, à 13:51 (56 min après le demi-tour, une de plus qu'en A,
pour que les chiffres arrondis s'additionnent) 1,91 km faits et 4,85 km restants (0,282), vers 1422 m, au parking à
15:59, enregistrement 4 h 44, 8,67 km, ↑ 656 m, ↓ 276 m ; sans les altitudes du parking, demi-tour avant
13:20, au parking à 16:40 (image 7b). Samedi 12 décembre (P41.8) : coucher 16:47, fin du crépuscule 17:22 ; départ 09:07,
sommet 13:32, au parking 17:00 ; dernière position à 16:42, à 0,74 km du parking, vers 1108 m.

**Trame `OUTING`**, calculée sur la table de la spécification (§ 4.5 ; rien n'est codé, donc rien n'est mesuré) :
86 octets de champs fixes, **247 octets** avant scellement pour la sortie de l'exemple (54 octets de description, 99
d'informations pour les secours, 8 pour la cible, un point), 894 au plus avec un point ; la case du serveur en accepte
17000 caractères.

**Tuiles d'altitude** (bandes de la spécification du relief, § 9 : zoom 13 jusqu'à 3 km, 12 jusqu'à 6 km, 11 jusqu'à
12 km, 10 jusqu'à 30 km, 9 jusqu'à 60 km ; 124 Kio par tuile ; 4000 places tirées au hasard entre 45,5° et 46,5° N,
comptées comme `TilePlanner`) : un point, 30 à 59 tuiles, 43 en moyenne (3,8 à 7,5 Mo) ; une zone de 5 × 5 km, 52 à 82
tuiles (6,6 à 10,4 Mo) ; 10 × 10 km, 68 à 109 (8,6 à 13,8 Mo ; 90 tuiles et 11,4 Mo pour la zone des images 7c à 7e,
dont la ligne « Altitudes (soleil, vue) » n'ajoute que 62 tuiles et 7,9 Mo : les 28 autres sont déjà comptées par
« Altitudes (pour IGN Pentes) », réponse 10 a de la session relief) ; 20 × 20 km, 130 à 174 (16,5 à 22,1 Mo) ;
40 × 40 km, 321 à 383 (40,8 à 48,6 Mo). D'où « jusqu'à environ 60 tuiles et 8 Mo (une quarantaine en général) » pour un
point ; les tailles de zone de la question 17 (15, 12, 24 et 51 Mo pour 10 × 10, 5 × 5, 20 × 20 et 40 × 40 km, celles de
la spécification du relief, en Mo de 10⁶ octets) sont un peu au-dessus de ces fourchettes : elles comptent le poids
moyen des tuiles de montagne à chaque zoom (124 à 149 Kio), pour une zone mal placée dans la grille des tuiles, quand
mes fourchettes comptent 124 Kio la tuile.

**Rendus** (mesurés le 2026-12-09, § 18) : `bash tools/sortie/rendus.sh` complet (10 cartes de scène, dont celle de la
zone, 83 tests, 88 rendus bruts avec 52 fichiers de place, assemblage des 61 images) en 51 s, démon Gradle chaud
(Gradle 34 s). Relancé sur un dossier neuf, il redonne les 61 images du dépôt octet pour octet (heures des membres
fixées dans le test). **Aperçus** : 61 PNG, 15,0 Mo.

**Non mesuré** (à mesurer dans les tâches) : le coût du calcul de l'heure de demi-tour (attendu : quelques
millisecondes, une dichotomie de 40 pas sur des lignes de quelques centaines de points), celui de l'apprentissage de
l'allure, la lecture des altitudes et le calcul de l'horizon d'un point au départ (d'après les bandes de `p41-relief`,
sa spécification § 9 : jusqu'à environ 60 tuiles d'altitude et 8 Mo pour un seul point, une quarantaine en général ; le
calcul, ≈ 520000 altitudes, y est mesuré à 28 à 36 ms en Python), et le coût en batterie de la position toutes les
5 min.

## 4. Ce que je n'ai pas pu vérifier

**Sans émulateur** (pas de KVM dans le conteneur) : rien n'a tourné sur un écran Android. Les images sont des rendus
Robolectric du vrai code, aux dimensions du téléphone de l'essai ; les polices et les coupures de ligne suivent celles
de l'émulateur (même coupure de la durée dans la pastille : « 1 h » / « 47 » sur l'image 1, « 4 h » / « 04 » sur la
capture réelle `aller-vers-pastille.jpg`, § 10). Les morceaux proposés sont des composants écrits pour les aperçus :
le vrai code pourra les disposer un peu autrement. L'écran verrouillé et les notifications (images 5b, 22b, 24) et le
fond de l'écran d'alarme (23) sont dessinés par Android, pas par ToolMap : ils sont reproduits à la manière
d'Android 16 et changent d'un fabricant à l'autre ; chaque image le dit en bas ou en haut de l'écran. Sur la petite
carte de « Que faire » (25), le jeton et le nom du membre sont posés par le test comme MapLibre les pose (même image,
`MemberMarkerBitmap`, même opacité, même écart et même taille de texte) : la police du nom peut différer un peu.

**À vérifier sur de vrais téléphones** (par l'utilisateur, tâche P41.8.7) :
1. l'alarme du veilleur après des heures écran éteint (veille profonde d'Android), avec l'économiseur de batterie du
   fabricant (Samsung, Xiaomi : leurs mises en veille vont plus loin que celle d'Android) ;
2. la demande « Alarmes et rappels » sur Android 14 et plus, et le retard réel d'une alarme approchée sans elle ;
3. le plein écran sur Android 14 et plus : ToolMap est installé depuis l'APK de GitHub, pas depuis Google Play, qui
   est celui qui retire l'autorisation ; ce que fait le téléphone de l'utilisateur est à voir, le repli aussi ;
4. la sonnerie d'alarme en mode silencieux et en « Ne pas déranger », selon le fabricant ;
5. le coût en batterie de la position toutes les 5 min quand le partage est coupé (choix 9 A), et son retard avec
   l'économiseur de batterie allumé chez le randonneur ;
6. deux téléphones par le vrai serveur de coordination : délai de la sortie, réponse « alarme réglée », veilleur hors
   réseau ou « À l'écoute » qui revient ;
7. la justesse de l'allure apprise sur de vraies traces de l'utilisateur (aucune ici : elles sont privées) ;
8. le dernier soleil derrière les crêtes à un vrai point d'arrivée (après P41.4). Le 16:06 de l'exemple est celui
   que `p41-relief` a calculé sur le relief réel de Chamonix : je l'ai repris sans le recalculer ;
9. au parking, avec le réseau du jour, le temps de lecture des altitudes autour du point d'arrivée au lancement
   d'« Aller vers » (jusqu'à environ 60 tuiles et 8 Mo, une quarantaine en général, spécification du relief § 9).

**Non vérifiable** : l'usage du texte « Quoi dire au 112 » par un opérateur ; aucun appel n'a été fait, évidemment.

## 5. Contrôle sur émulateur de la première version : les 23 points

| # | Relevé par la session maître | Corrigé |
|---|---|---|
| 1 | Pastilles pas à la vraie hauteur de l'écran ; la puce de la variante B à mettre là où s'affiche « Hors du chemin » ; image 6 trop haute | Écran de la carte rendu avec son vrai haut (`MapTopChrome`, boîtes, puce d'enregistrement) ; puce B sous la pastille (image 4) ; bandeaux des images 5 et 6 sous la pastille |
| 2 | Aperçus à 360 dp ; le téléphone de l'essai fait 411 dp | Tout à 411 × 914 dp |
| 3 | Fenêtre « Enregistrer une trace » (image 18) : 320 dp de large, centrée sur le panneau Position assombri, nom sur deux lignes, heure de l'exemple | Rendue par `RecordStartDialog` à 320 dp, posée sur le menu Position assombri (image 18) |
| 4 | Couleurs des traces : trace en cours rouge, violette sur sa fin ; une trace suivie garde sa couleur | Cartes des scènes refaites (`scenes.py`) : trace en cours rouge et traînée violette, trace suivie bleue (image 2) |
| 5 | Image 12 sans le vrai haut de l'écran | Rendue avec le vrai haut, le détail de la puce à sa place |
| 6 | Écran du partage : la page défile, seul « Inviter » flotte ; images 16, 21, 22 et légende de 16 fausses | Blocs insérés dans la page qui défile (16, 21, 22), « Inviter » seul flottant ; légende de 16 refaite (galerie) |
| 7 | Versions sombres manquantes | 3 à 7 et 21 à 23 en sombre |
| 8 | Suivre la trace en cours affiche « Arrivée » tout de suite, et « Arrivé » à 45 % après « Sens inverse » | Noté « à reproduire » (spécification § 1 et § 3.4) ; tâche P41.7.0 ; P41.7 suit une copie figée avec un état d'arrivée neuf |
| 9 | La question 2 doublait la question 6 de `p41-relief` | La question 2 ne porte plus que sur la marge (aucune, 15 ou 30 min) ; la nuit est celle de `p41-relief` |
| 10 | Image 19 : retour prévu après la nuit | Retour prévu 17:00, avant la nuit (17:22) |
| 11 | Carte de l'économiseur de batterie de trop dans l'image 21 | Retirée ; l'économiseur est traité en cas limite (spécification § 4.3 et § 4.6) |
| 12 | « Vous veillez » à la place de « Ma sortie » ; pas de notification posée sur « Partager ma position » | Bloc du veilleur à la place de « Ma sortie » (image 22) ; la notification est sur l'écran verrouillé (image 22b) |
| 13 | Pas de séparateur de milliers (« 1932 m ») | Images, spécification, questions et rapport sans séparateur |
| 14 | Coordonnées au format de `CoordinateFormat` | « 45.92824, 6.87491 » et « 45° 55' 41.7" N, 6° 52' 29.7" E » (image 25, spécification § 4.4) |
| 15 | Coordonnées en Isère au lieu de Chamonix | Exemple posé sur Chamonix partout |
| 16 | Images 10, 11 et 17 avec d'autres chiffres que l'exemple | Chiffres de l'exemple (« 2 h 58 · 5,20 km », « 5,20 km · 2 h 23 ») |
| 17 | Mots : libellés différents entre 7 et 9 ; « ≈ » ; « De retour » | Mêmes mots dans 7 et 9 (« Rentrer avant », le dernier soleil derrière les crêtes, depuis la mise d'accord du § 5 bis) ; plus de « ≈ » ; « Terminer la sortie » et « Sortie terminée » |
| 18 | Question 1 B : l'argument « pastille repliée » est faux | Retiré |
| 19 | Question 6 : une image par choix | 14a (A) et 14b (B) |
| 20 | Réglages et entrées oubliés : vibration et profil de Repères, allure à côté du profil, avertissement de nuit dans la feuille de départ et « Partir », « Mode tableau de bord », « Avertissement de perte de signal », « Inverser le sens » qui efface les heures, « Y aller » et « Définir comme cible », « À l'écoute », « Silencieux / Alerte » | Images 1c (ligne avant « Partir »), 9b et 9c (« Allure de marche » sous « Profil ») ; spécification § 1, § 2.2, § 2.5, § 2.6, § 3.2, § 4.1 et § 4.6 ; § 11 ci-dessous |
| 21 | Bandeau de l'image 6 pas dans le style des vrais bandeaux | Style des bandeaux de `FollowHud` (titre, une ligne, rose pâle) ; seule la rangée de boutons est nouvelle |
| 22 | Notifications pas dans le style d'Android | Écran verrouillé et notification à la manière d'Android 16 : icône, titre, heure « maintenant » (en français, comme sur un téléphone réglé en français), actions en mots (5b, 22b, 24) |
| 23 | Étiquettes de la frise (image 7) illisibles | Étiquettes gardées à gauche de la nuit, en rouge quand on arrive après ; les zones (après le dernier soleil, nuit) nommées sous l'axe, lisibles en clair et en sombre |

Ce que la session maître a jugé juste est gardé : les six lignes de l'image 8, les noms des canaux et des alertes, le
contenu des pastilles, le panneau d'enregistrement, le panneau Position, la notification unique en arrière-plan, les
formats des nombres, pas de barre d'état sur la carte, la barre du bas, l'ordre de l'image 15, la chronologie de
l'exemple, des questions qui citent les images, la spécification § 1 et le tableau de l'essai (§ 11).

## 5 bis. Mise d'accord avec le dernier soleil derrière les crêtes (choix de l'utilisateur, 2026-12-08)

| Où | Ce qui change |
|---|---|
| Spécification § 2.3 | Réécrite : `ReturnLimit` (au lieu de `NightClock`) ; par défaut, le dernier soleil derrière les crêtes au point d'arrivée (`TerrainSun.lastDirectSun` sur `Horizon.of`, P41.4), horizon calculé une fois par sortie, en ligne au départ ou depuis la zone enregistrée ; **sans altitudes** (ou avant P41.4) : repli sur le coucher du soleil, dit partout (bande, feuille avec une note, notifications, feuille de départ), jamais de marge inventée ; horizon partiel : dernier soleil sur ce qui est lu, dit ; altitudes arrivées en cours de route : passage au dernier soleil ; pas de soleil au point d'arrivée, ou soleil déjà passé au départ : coucher, dit |
| Spécification § 0, 2.1, 2.4 à 2.6 | Chiffres de l'exemple (demi-tour avant 13:00, à 1,3 km ; 12:30, 13:00, 13:55) ; table des allures avec le dernier soleil en premier ; mots qui suivent la source (« dernier soleil 16:06 », « coucher 16:48 », « nuit 17:22 »…) ; la nuit reste dite quand une arrivée la passe ; ligne « Rentrer avant » et ses quatre choix ; « Marge » |
| Spécification § 3.2, 3.3, 4.2, 5, 6 | Retour : 4,71 km restants à 13:55, au parking vers 16:05 (crochet : 5,35 km, 16:14, remplacé par un exemple à part, § 12, N3) ; la sortie confiée garde la **nuit** (17:22) pour sa mise en garde sur la lampe ; liens avec `p41-relief` (question 6 tranchée, question 7 ouverte) ; `ReturnLimitTest` |
| Images | Refaites : 1c (ambre : retour après le dernier soleil), 3 à 7 et leurs versions sombres, 5b, 9, 14, 14a, 14b ; **nouvelle** : 7b (sans altitudes) ; icône du soleil couchant pour « Rentrer avant » ; frise avec la zone après le dernier soleil et la nuit, nommées sous l'axe ; « maintenant » dans les notifications (5b, 22b, 24). L'image 2 ne change que par le tremblé aléatoire de la trace dessinée |
| Questions | Introduction (choix fait), 1 à 4 et 6 (nouvelles heures), 2 (marge avant le dernier soleil), **15 (nouvelle)** : le repli sans altitudes |
| Prototype | `demi_tour.py` : le dernier soleil et ses marges en premier, les chiffres des images pour le dernier soleil et pour le repli ; `carte.py`, `scenes.py` : repères et scènes à 12:30, 13:00 et 13:55 |

## 6. Tâches proposées

L'ordre suit les dépendances. Toute tâche qui touche l'écran commence par l'aperçu validé (les images de ce dossier
après les choix), et finit par la capture de l'émulateur à côté de lui (règle du projet), prise sur une carte libre
(OpenStreetMap, IGN Pentes), jamais sur le SCAN 25 de l'IGN (règle 11 du plan des propositions, § 2). `OutingSceneRenderTest`
peut servir de point de départ aux rendus des tâches.

### P41.6 — Heure limite de demi-tour

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.6.1 | `PaceLearner` et `PaceModel` (`:core`) : tronçons de 200 m, classes de pente, médiane pondérée par le temps, pauses, rythme du jour, bornes, repli DIN (spécification § 2.2) | `PaceLearnerTest` : les vitesses d'une trace synthétique retrouvées à 2 % près ; une pause de 20 min sort du temps de déplacement ; une classe sous 20 min garde la vitesse DIN ; un tronçon à 60 km/h ne change pas la médiane ; une trace sans heures (sens inversé) ignorée ; rythme du jour borné entre 0,7 et 1,6 |
| P41.6.2 | Allure rangée dans `files/pace.json` (`:data`), recalculée en arrière-plan à la fin d'un enregistrement et quand la liste des traces change | Fichier absent ou abîmé : règle DIN, signalé par `Problems.expected` ; 10 traces de 5000 points apprises en moins de 200 ms sur la JVM (mesure consignée au journal) |
| P41.6.3 | `ReturnLimit` (`:core`) : par défaut le dernier soleil derrière les crêtes au point d'arrivée (choix de l'utilisateur), sinon coucher, fin du crépuscule, heure choisie ; heure confiée (P41.8) ; marge (aucune d'office, choix 2 A) ; la plus tôt ; repli sans altitudes sur le coucher du soleil, dit partout (choix 15 A), horizon partiel, pas de soleil au point d'arrivée ; jour et nuit polaires ; minuit (spécification § 2.3). Utilise `SunDay` (P41.4.1), ou pose `fr.toolmap.core.sun` selon `docs/specs/relief-soleil-vue.md` si P41.6 passe avant ; l'horizon vient de P41.6.8 | `ReturnLimitTest` (spécification § 6) ; Chamonix le 8 décembre 2026 : coucher 16:48 et fin du crépuscule 17:22 ; dernier soleil sur un horizon synthétique (une crête de hauteur connue à l'ouest, heure vérifiée à la main) ; sans horizon : le coucher et la mention |
| P41.6.4 | `Turnaround` (`:core`) : heure de demi-tour par dichotomie, aller et retour, boucle, aller seulement, arrondi aux 5 min, états, hystérésis de 10 min (sauf changement de source), chemin sans altitudes | `TurnaroundTest` : l'exemple du § 2.4 avec le dernier soleil (16:06) donne 13:00 (calcul 13:00), « à 1,3 km d'ici, vers 1696 m » à l'allure apprise, 12:50 et 12:40 avec 15 et 30 min de marge, 13:20 (calcul 13:21) à la règle DIN ; avec le coucher (repli), 13:20 (calcul 13:24) ; « trop tard » ; boucle ; moins de 5 ms par calcul sur une ligne de 2000 points (JVM) |
| P41.6.5 | L'allure apprise dans les écrans (choix 4 A : partout, rythme du jour compris, que « Heure de demi-tour » soit allumée ou non) : feuille de départ et pastille d'« Aller vers », résumé d'itinéraire, fiche d'une trace ; texte du repli DIN ; ligne « Allure de marche » de Réglages ▸ Repères ▸ Aller vers un point (image 9c) ; dans la pastille, des espaces insécables dans la durée (« 2 h 07 », « 45 min » d'un bloc), de chaque côté du « h » : une seule déplacerait la coupure entre « 2 » et « h » (`TrackFormat.duration` met aujourd'hui des espaces simples, et la ligne de `TargetHud` se coupe en fin de ligne dans toutes les images où elle se voit : liste au § 2.6 de la spécification ; image 3b, l'image 3 avec la durée d'un bloc, validée le 2026-12-12 : choix 3 b A) | Même durée sur les écrans pour une même ligne (test) ; la durée de la pastille ne se coupe pas, à 411 dp et à la plus grande taille de police (rendus) ; rendus à côté des aperçus 1c, 1d, 3, 3b et 9c validés |
| P41.6.6 | La bande en bas de la pastille (choix 1 A : grise, ambre, rouge) ; ligne de retour de la feuille de départ (image 1c) ; bandeau « Maintenant » sous la pastille, dans le style de ceux du suivi ; notifications (canal des alertes, une fois par état, Réglages ▸ Alertes ▸ Vibration et Son) ; ligne de la notification « ToolMap est actif en arrière-plan » ; rien de tout cela quand « Heure de demi-tour » est coupée (son état d'office, choix 14 B) | Rendus des trois couleurs de la bande, de la feuille de départ et du bandeau à côté des aperçus 1c, 3, 5a, 5b et 6 validés ; réglage coupé : feuille de départ de l'image 1d (celle de 1b, à votre allure) et pastille sans bande (test) ; sur l'émulateur, « Aller vers » avec des positions simulées (`adb emu geo fix`) : la notification part une fois à H − 30 min et une fois à H (journal), capture |
| P41.6.7 | Feuille « Heure de demi-tour » (image 7 : rentrer avant, marge, compter le retour, allure ; image 7b sans altitudes) et Réglages ▸ Alertes (« Heure de demi-tour » coupée d'office, choix 14 B : image 9a ; « Rentrer avant » une fois allumée : image 9) ; icône du soleil couchant dans `SettingsIcons` ; choix retenus d'une sortie à l'autre | Rendus à côté des aperçus 7, 7b, 9a et 9 validés ; d'anciens réglages sans ces champs se lisent avec les valeurs par défaut, interrupteur coupé (test) |
| P41.6.8 | L'horizon du point d'arrivée (après P41.4 et P41.4.6 : `Horizon.of`, `TerrainSun.lastDirectSun`, et la ligne « Altitudes (soleil, vue) » d'« Enregistrer une zone ») : calculé une fois au lancement d'« Aller vers » ou du suivi, altitudes lues en ligne par l'intercepteur ou dans une zone enregistrée avec sa ligne « Altitudes (soleil, vue) » (réponse 7 a de `p41-relief`) ; cette ligne cochée d'office aussi quand « Heure de demi-tour » est allumée (choix 17 A, image 7d), elle qui compte ce qu'elle ajoute et que le résumé de « Cartes » nomme (réponses 10 a et 11 a de `p41-relief`, posées par P41.4.6) ; repli sur le coucher, dit partout (choix 15 A) ; passage au dernier soleil quand les altitudes arrivent ; `Problems.expected("sortie.limit.relief", …)` | Test avec un relief synthétique absent, partiel, puis arrivé en cours de sortie (mots de la bande et de la feuille, alerte du nouvel état) ; « Enregistrer une zone » : la ligne cochée à l'ouverture quand « Heure de demi-tour » est allumée, même si l'outil « Soleil et vue » n'a pas servi, décochée quand elle est coupée et que l'outil n'a pas servi, décochable dans les deux cas (test), rendu à côté de l'aperçu 7d et des images 28 et 30 de `p41-relief` ; sur l'émulateur, « Aller vers » hors ligne sans altitudes : la bande dit « coucher », capture à côté de l'aperçu 7b ; lecture et calcul de l'horizon d'un point mesurés et consignés au journal |

### P41.7 — Revenir par le même chemin

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.7.0 | Reproduire le défaut du suivi sur la trace en cours (spécification § 3.4) : « Arrivée » tout de suite, « Arrivé » à 45 % après « Sens inverse » | Sur l'émulateur, enregistrement avec des positions simulées puis « Suivre cette trace » sur la trace en cours, avant et après « Sens inverse » : reproduit ou non, cause trouvée et consignée au journal ; test de `TrackFollower` ou d'`AlertEngine` qui échoue avant la correction ; correction décidée avec l'utilisateur |
| P41.7.1 | `FollowRef.untilMillis` (`:core`) ; au chargement (`AlertController.loadFollow`), seuls les points d'heure ≤ `untilMillis` ; état d'arrivée neuf | `FollowRefTest` : champ lu et écrit, ancien JSON sans le champ lu comme avant ; test du filtrage ; pas d'arrivée annoncée au lancement ; état retrouvé après l'arrêt du processus |
| P41.7.2 | Entrée : la ligne du menu Position (choix 5 A), et le bouton de l'alerte de demi-tour quand elle est allumée ; « Aller vers » arrêté, autre suivi remplacé (message) ; pastille « Retour au départ » sans « Sens inverse », avec l'heure de retour (P41.6) quand « Heure de demi-tour » est allumée ; jamais « Inverser le sens » | Rendus à côté des aperçus 11, 14 et 21a validés ; sur l'émulateur, enregistrement de positions simulées, « Revenir par le même chemin » : écart signalé à 50 m, arrivée au départ, l'enregistrement continue ; captures |
| P41.7.3 | `SpurCutter` (choix 6 A : culs-de-sac seulement, aller puis retour à moins de 15 m, en sens contraires ; ni lacets ni boucles coupés), pour le guidage du retour et pour le chemin du retour de l'heure de demi-tour | `SpurCutterTest` : le crochet du Lac Vert sauté (4,52 km restants à 14:00, comme l'image 14a), des lacets serrés et une boucle jamais coupés |

### P41.8 — Heure de retour confiée à un veilleur

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.8.1 | Trame `OUTING` (17) dans `:core` : codec, fusion des deux moitiés, états définitifs ; gardée dans `b/w/p<id>` et rejouée (`MeshNode`) ; effacée 24 h après la clôture (7 jours au plus après une alarme) ; jetée sans ticket par une version qui ne la connaît pas | `OutingWireTest`, `MeshNodeOutingTest` ; l'exemple tient en 247 octets avant scellement (mesuré par le test) ; règles du serveur inchangées, vérifié avec l'émulateur Firebase (`scripts/firebase-emulator-test.sh`) |
| P41.8.2 | Chez le randonneur : ligne « Confier ma sortie » du menu Position (choix 7 B, image 17), qui devient « Ma sortie » pendant la sortie (image 21a) ; pendant « Aller vers », le menu par-dessus le bas de la pastille (choix 16 A, image 21a : rien à changer) ; feuille « Confier ma sortie » par-dessus la carte (images 19 et 20) ; feuille « Ma sortie » (image 21b : « Terminer la sortie », « Changer l'heure », ⋮ « Annuler la sortie ») ; ligne et feuille en ambre après un refus, « Choisir un autre veilleur » ; action « Terminer la sortie » de la notification, rappels locaux ; tournures neutres (choix 13 A), fin de sortie seulement à la main (choix 12 A) ; l'écran du partage du randonneur ne change pas | Rendus à côté des aperçus 17, 19, 20, 21a et 21b validés ; entre deux émulateurs : la ligne dit « Envoyée · en attente de son téléphone » puis « Confiée à Galaxy A54 · alarme à … », la feuille « ✓ Confiée à Galaxy A54, reçue à … » |
| P41.8.3 | Chez le veilleur (même « À l'écoute ») : réception et notification (image 22b), alarme `setAlarmClock` (repli `setAndAllowWhileIdle` sans l'autorisation, signalé au randonneur), réglée de nouveau au démarrage, après une mise à jour et au changement d'heure ; bloc « Vous veillez sur … » sous « Envoyer une alerte au groupe » de l'écran du partage (image 22) ; « Je ne peux pas » | `OutingAlarmTest` (Robolectric, `ShadowAlarmManager`) : alarme à retour + marge, de nouveau après `BOOT_COMPLETED`, approchée sans l'autorisation ; sur l'émulateur, l'alarme sonne écran verrouillé (capture) ; arrêt forcé : comportement constaté et consigné |
| P41.8.4 | L'alarme (choix 10 A) : canal « Veille des sorties » (`USAGE_ALARM`), plein écran si `canUseFullScreenIntent()`, sinon notification insistante (`FLAG_INSISTENT`) ; « Je m'en occupe », « Sortie terminée », « Reporter 30 min » ; indépendante du choix « Silencieux / Alerte » | Rendus des images 23 et 24 ; émulateur Android 14 ou plus, avec et sans l'autorisation de plein écran ; la sonnerie s'arrête au premier bouton touché |
| P41.8.5 | « Que faire » (image 25) et texte du 112 (`RescueScript`, `:core`, coordonnées par `CoordinateFormat` : degrés décimaux puis degrés, minutes, secondes ; champs absents omis) ; `ACTION_DIAL` | `RescueScriptTest` : l'exemple de l'image 25 au caractère près, sans téléphone, sans dernière position ; le manifeste ne demande pas `CALL_PHONE` (test) |
| P41.8.6 | Le groupe (choix 11 A : les autres sonnent 15 min après le veilleur) et la position pendant la sortie (choix 9 A : toutes les 5 min, partage coupé ou non) | `MeshNodeOutingTest` : les autres membres sonnent 15 min après le veilleur, pas si « Je m'en occupe » ou « Sortie terminée » est reçu avant ; position envoyée toutes les 5 min partage coupé (test du service) |
| P41.8.7 | Essai par l'utilisateur sur deux téléphones (§ 4, points 1 à 6) | Consigné au journal : alarme après une nuit écran éteint, économiseur du fabricant, silencieux et « Ne pas déranger », autorisations Android 14 et plus, batterie |

## 7. Décisions d'architecture proposées (sans numéro)

1. **Allure de marche apprise.** La forme de la règle DIN 33466 est gardée ; ses trois vitesses deviennent
   personnelles, par activité (médiane pondérée par le temps des rapports « temps réel / temps DIN » de tronçons de
   200 m), avec les pauses habituelles et le rythme du jour. Une seule allure pour tous les temps de marche de
   ToolMap (choix 4 A), réglée à côté du profil d'« Aller vers », repli DIN dit à l'écran. Écarté : un
   modèle plus riche (régression sur la pente) : moins lisible, et dix traces ne le nourrissent pas.
2. **Heure à ne pas dépasser.** `ReturnLimit` (`:core`) vise par défaut le dernier soleil derrière les crêtes au
   point d'arrivée (choix de l'utilisateur du 2026-12-08 ; `Horizon` et `TerrainSun` de P41.4, horizon calculé une fois
   par sortie), sinon le coucher ou la fin du crépuscule (`SunDay`, P41.4.1), une heure choisie, l'heure confiée au
   veilleur, moins une marge. Sans altitudes autour du point d'arrivée : le coucher du soleil, toujours dit (choix
   15 A). Une seule brique du soleil dans `fr.toolmap.core.sun`, partagée avec P41.4 et P41.16. Écartés : une marge fixe
   retranchée du coucher pour « deviner » le relief (fausse d'une vallée à l'autre) ; recalculer l'horizon à chaque
   position (le point d'arrivée ne bouge pas).
3. **Retour par le même chemin = le suivi de trace d'aujourd'hui sur un instantané** (`FollowRef.untilMillis`), et non
   un nouveau guidage, ni une copie, ni « Inverser le sens » : rien de plus à stocker, heures gardées, état retrouvé
   après l'arrêt du processus, alertes d'écart et d'arrivée reprises telles quelles avec un état neuf.
4. **Sortie confiée.** Nouveau type de trame `OUTING` (17), gardé sur le serveur de coordination dans `b/w/p<id>`
   (règles publiées inchangées), à deux auteurs dont les révisions sont séparées ; l'alarme est réglée **dans le
   téléphone du veilleur**. Écartés : un minuteur sur le serveur (fonction Cloud : coût, dépendance, et le serveur
   devrait lire la sortie) ; un SMS automatique (P41.9 pourra porter l'état court).
5. **Autorisations de l'alarme.** `SCHEDULE_EXACT_ALARM` (pas `USE_EXACT_ALARM`, que Google Play réserve aux réveils
   et aux agendas) avec repli approché signalé ; `USE_FULL_SCREEN_INTENT` vérifiée par `canUseFullScreenIntent()`,
   repli `FLAG_INSISTENT` ; canal en `USAGE_ALARM` ; jamais `CALL_PHONE` (`ACTION_DIAL`).

## 8. Domaines réseau fermés

- **repo1.maven.org** : Robolectric télécharge lui-même son jar Android (`android-all-instrumented`, 200 Mo) au
  premier test ; ce téléchargement est refusé. Je l'ai pris sur le miroir de Maven Central de Google
  (`maven-central.storage-download.googleapis.com`, déjà utilisé par le hook de session pour Gradle) et j'ai lancé les
  tests avec `robolectric.offline=true` et `robolectric.dependency.dir`, par un script d'initialisation de Gradle
  hors du dépôt (§ 9). La session `p41-relief` a rencontré le même refus.
- Joignables : github.com (Library, autres branches, CI), developer.android.com. La galerie n'utilise plus aucune
  ressource en ligne (polices du système).

## 9. Pour refaire les images

```bash
export ANDROID_HOME=$HOME/android-sdk
bash tools/sortie/rendus.sh /tmp/rendus
```

Le script fait les cartes des scènes (`scenes.py`, `rasterise.cjs`), les rendus (`OutingSceneRenderTest`), puis
l'assemblage dans `docs/previews/p41-sortie/img/`. Il faut Python avec Pillow, Node avec Playwright et le SDK Android.
En session cloud, Robolectric doit trouver son jar hors ligne : un script d'initialisation de Gradle qui donne aux
tâches `Test` les propriétés `robolectric.offline=true` et `robolectric.dependency.dir=<dossier du jar>`, passé par
`RENDUS_INIT=<script> bash tools/sortie/rendus.sh /tmp/rendus`.

Le fond de carte n'est pas refait par le script : après un changement de `tools/sortie/carte.py` (ses noms, son
relief), lancer d'abord `python3 -I tools/sortie/carte.py`, qui réécrit `docs/previews/p41-sortie/carte.svg` et
`tools/sortie/trace.json`, puis `python3 -I tools/sortie/carte_zone.py`, qui reprend son relief et réécrit
`docs/previews/p41-sortie/carte-zone.svg` et `tools/sortie/zone.json` (images 7c à 7e). Donner au script un dossier
neuf à chaque fois : avec le même dossier, Gradle tient les tests de rendu pour à jour et ne refait pas les rendus.

## 10. Vu en passant (code d'aujourd'hui)

- **Durée coupée en deux dans la pastille d'« Aller vers »** : « 3,06 km par les chemins · ↑ 421 m · 1 h » puis « 47 » à
  la ligne (image 1), comme sur la capture réelle `aller-vers-pastille.jpg` (« 4 h » / « 04 »). `TrackFormat.duration`
  écrit les durées avec des espaces simples, et la pastille (`TargetHud`) les reprend telles quelles. Depuis le § 17, la
  correction entre dans la tâche P41.6.5 (remarque de la session maître) : des espaces insécables dans la durée
  (« 2 h 07 », « 45 min » d'un bloc), de chaque côté du « h », car une seule déplacerait la coupure entre « 2 » et « h »
  (§ 18). Même coupure dans toutes les images où la ligne se voit, faites avec ce code (liste : spécification, § 2.6) ;
  l'image 3b montre l'image 3 corrigée, validée le 2026-12-12 (choix 3 b A).
- **Arrivée du suivi sur la trace en cours** : point 8, tâche P41.7.0.
- **Taille des tuiles d'altitude sous-estimée dans « Enregistrer une zone »** (vu le 2026-12-09, image 7c) : tant que
  moins de 20 tuiles d'une source sont enregistrées, `ZoneEstimator` compte 20 Ko par tuile
  (`TilePlanner.DEFAULT_TILE_BYTES`), alors qu'une tuile d'altitude de montagne pèse de 124 à 149 Kio (spécification du
  relief, § 9). La ligne « Altitudes (pour IGN Pentes (montagne)) » annonce ainsi 720 Ko pour 36 tuiles, au lieu de 4,6
  à 5,5 Mo, et le total de la zone en est faussé d'autant. La tâche P41.4.6 de la session relief le corrige (124 Kio par
  tuile d'altitude tant que moins de 20 sont enregistrées : spécification du relief, § 9) ; signalé au § 17.

## 11. Pour l'essai sur l'émulateur (session maître)

**CI** : deux runs verts pour cette version, chacun avec le style, Lint, les tests, les APK de debug et de release,
puis le contrôle sur émulateur ; aucune release publiée (`.conception-privee`, étape « Publish the Android release »
sautée) :

- run 48160529526, commit 65502b1 (`OutingSceneRenderTest` et `OutingParts` à 411 dp), 32 min ;
- run 48168955538, commit e93ddb6 (mise d'accord avec le dernier soleil : `OutingParts`, `OutingSceneRenderTest`,
  prototype), 32 min.

Les autres commits ne changent que la documentation (`[skip ci]`). Le run 48098011706 de la première version
(c671569, rapport seulement) avait échoué en 28 s avant toute compilation : le plugin Kotlin 2.4.20 introuvable dans
les dépôts depuis le runner (incident de réseau) ; le run d'avant, même code, était vert (48091510808).

**État actuel à comparer aux écrans de l'application** (`docs/plan-propositions-2026-12.md` § 4) : la carte, les
chiffres, les noms et les heures sont ceux de l'exemple ; la disposition et les textes fixes doivent correspondre.

| Image | Écran | Comment l'ouvrir |
|---|---|---|
| 1 | Pastille « Vers … » (`TargetHud`) | après « Partir » dans la feuille de départ |
| 1b | Feuille de départ d'« Aller vers » (`GoToStartSheet`), « Partir » | fiche d'un waypoint ▸ « Y aller », ou menu du point central ▸ « Définir comme cible » |
| 2 | Pastille « Suivi : … » (`FollowHud`) | fiche d'une trace ▸ « Suivre cette trace » |
| 8 | Réglages ▸ Alertes, réglages par défaut | menu principal ▸ Réglages ▸ Alertes |
| 9b | Réglages ▸ Repères, section « Aller vers un point » | menu principal ▸ Réglages ▸ Repères |
| 10 | Panneau « Positionnement » pendant un enregistrement (lignes du baromètre : seulement si le téléphone a le capteur) | bouton « Position » de la barre du bas |
| 12 | Détail de la puce d'enregistrement | Positionnement ▸ Enregistreur de trace ▸ « Démarrer », puis toucher la puce en haut à droite |
| 15 | Partage de position, dans un groupe | Positionnement ▸ Partage de position |
| 18 (sans la ligne « Veilleur ») | Fenêtre « Enregistrer une trace » sur le panneau Position | Positionnement ▸ Enregistreur de trace |

Les autres images sont des propositions : rien à comparer avant le code, sinon le haut de l'écran, les panneaux et la
barre du bas qui les entourent.

## 12. Contre-essai de la deuxième version : les 16 points

Contre-essai de la session maître sur 11c8fdd à 4c55dd9. Les 22 défauts du § 5 qu'elle a trouvés corrigés le
restent ; le 22, corrigé en partie, est fini ici (première ligne).

| # | Relevé par la session maître | Fait |
|---|---|---|
| 22 | Notifications (5b, 22b, 24) : l'icône du lanceur (les calques, en couleur) sur un disque clair, et le chevron qui déplie | L'icône de l'application (`ic_launcher_background` et `ic_launcher_foreground`, découpées comme Android découpe une icône adaptative) dans un disque de 36 dp ; le chevron dans sa pastille de 26 × 18 dp, à 16 dp du haut et de la droite de la carte, le texte à 72 dp du bord de la carte, mesurés sur `notification-aller-vers.jpg` |
| N1 | Cartes sans marge pour la zone des gestes (`bottomInset = 0`) : la barre du bas commence à 825,9 dp et fait 88,4 dp ; revoir 10, 11 et 17 | `MapScene` sans marge (`GESTURE_INSET` retiré) : la barre commence à 826,0 dp sur toutes les cartes. Mesuré sur 10, 11 et 17 : 12,0 dp de carte sous le panneau, le bouton rond du coin à sa place. 10 posée à côté de `position-panneau-enregistrement.jpg` : même haut du panneau, même barre |
| N2 | 01b, 01c : barre d'état sombre au-dessus de l'assombrissement ; poignée #636564, 3,8 × 108 dp | La barre d'état est rendue à part sur la carte assombrie, icônes noires comme sur `aller-vers-feuille-depart.jpg` (rendu `01-statut`), puis posée sur 01b et 01c par `assemble.py` ; poignée #636564 (#ECEDEF en sombre), 108 × 3,8 dp, au milieu de la bande de 24 dp, dessinée à ×4 puis réduite pour des bords nets |
| N3 | Crochet du Lac Vert : un exemple à part, avec ses chiffres, dit dans les légendes, chiffres vérifiés avec l'outil | L'exemple de l'image 14 reste sans crochet (4,71 km restants à 13:55, au parking vers 16:05). 14a et 14b deviennent un exemple à part, dit dans leurs légendes : l'aller est passé par le Lac Vert (0,64 km, 12 min). Chaque variante a son heure de demi-tour, sa position, sa trace et ses chiffres, calculés par `demi_tour.py` (`detour_story`) et dessinés par `scenes.py` (scènes `return-detour-a` et `return-detour-b`). A, crochet sauté : demi-tour avant 13:05 à 6,36 km ; à 14:00, 4,52 km restants, au parking à 16:05. B, crochet suivi : demi-tour avant 12:55, car le crochet compte dans le retour ; à 13:50, 4,89 km restants, au parking à 15:59 (depuis le § 13, point 7 : à 13:51, 4,85 km restants). Repris dans la question 6, la spécification (§ 2.4, § 2.5, § 3.3) et le § 3 |
| N4 | Étiquettes « NOUVEAU » entières, avec de la place au-dessus (09, 09c, 11, 16, 17, 21, 21-nuit, 22, 22-nuit) | Le cadre et son étiquette sont dessinés après tout l'écran, par une couche au-dessus de lui (`MarkLayer`), et non plus par l'élément : aucun parent ne les coupe. Les morceaux rendus à part ont une marge transparente de 24 dp, posée avec eux sur l'écran : l'étiquette déborde sur ce qui les entoure. Les neuf images revues : étiquettes entières |
| N5 | Cadres dessinés dehors, à quelques dp, les quatre côtés visibles (01c ; 18 « Veilleur : aucun » ; 14 « Retour au départ », qui demande aussi une étiquette) | Cadre à 4 dp autour de l'élément (au plus près, 2 dp en dedans du bord de l'écran) ; 01c, 18 et 14 revues : quatre côtés visibles ; 14 a son étiquette (depuis le § 13, points 2 et 3 : en 14, 14a et 14b, le cadre du titre s'arrête à 3 dp au-dessus de la barre ; en 13, il est à 4 dp du contour du bouton) |
| N6 | « Schéma …, pas une capture : son aspect dépend du téléphone et de la version d'Android » sur 05b, 22b, 23, 23-nuit et 24 | Mention en bas de l'écran verrouillé (05b, 22b, 24) et en haut de l'écran d'alarme (23, 23-nuit) : « Schéma de l'écran verrouillé » ou « Schéma de l'écran d'alarme », « pas une capture : son aspect dépend du téléphone et de la version d'Android » ; dite aussi dans les légendes |
| N7 | « La sonnerie continue… » hors de l'écran 24 | Retirée de l'image ; elle reste dans la légende de 24 (la spécification § 4.4 dit la sonnerie en boucle) |
| N8 | 19 : le jeton du veilleur (la pieuvre sur un disque de sa couleur) et « En ligne », pas « direct » ; aligner la spécification | Ligne du veilleur comme dans la liste des membres : `MemberBadge` de 40 dp, « Galaxy A54 », « En ligne · Il y a 1 minute ». Spécification § 4.2 : « En ligne · Il y a 1 minute », « À l'écoute », « Hors ligne · Il y a 14 minutes » ; légende de 19 (le relevé cité à gauche dit « disque », mot du 2e tour ; depuis le § 13, point 6 : « la pieuvre orange dans son anneau orange ») |
| N9 | 22 : le menu ⋮ « Je ne peux pas », et dire où il mène (ou le retirer de la spécification) | ⋮ sur le bloc « Vous veillez sur Pixel 7 ». Spécification § 4.4 : une confirmation ; le refus part au groupe ; l'alarme du veilleur reste réglée tant que le téléphone du randonneur ne l'a pas reçu ; chez le randonneur, le bloc « Ma sortie » passe en ambre avec « Choisir un autre veilleur » (rouvre la feuille 19) et une notification. Aussi au § 4.6 et dans la légende de 22 |
| N10 | 25 : la dernière position de Pixel 7 est son jeton estompé, « Pixel 7 » à droite (`ShareLayers`, `MemberMarkerBitmap`, 32 dp) ; chaque coordonnée du texte du 112 sur une ligne | Jeton de `MemberMarkerBitmap` (le renard bleu dans son anneau bleu, sur un disque blanc), 32 dp, opacité 0,45 comme une position ancienne dans `ShareLayers` ; « Pixel 7 » à 20 dp du centre, 13 dp, #1f1f1f, halo blanc de 1,6 dp (`MapLabels`). Le point bleu est retiré : il serait la position du veilleur. La petite carte est recadrée pour centrer le jeton. Texte du 112 : espaces insécables dans chaque coordonnée, la ligne ne se coupe qu'après la virgule entre latitude et longitude. Spécification § 4.4, légende de 25 |
| N11 | Anneau de la cible à 30 dp ; nom du sommet lisible en entier | Anneau de `NavLayers` : rayon 12 dp, trait de 3 dp dehors, 30 dp de diamètre (`scenes.py`). « Pointe de la Combe » et « 1932 m » centrés au-dessus du sommet (`carte.py`) : ni coupés par le bord ni cachés par l'anneau |
| N12 | Étiquettes : contraste d'au moins 4,5:1, lettres plus grandes | Texte #00201D sur #00A99D : 5,85:1 (le blanc donnait 2,93:1) ; 11 sp en gras au lieu de 8 sp |
| N13 | Légende de 19 : pourquoi la nuit (17:22) et pas le dernier soleil | Ajouté : l'heure de retour règle l'alarme du veilleur et la mise en garde porte sur la lampe ; l'alerte de demi-tour garde le dernier soleil, ou l'heure confiée si elle est plus tôt (la spécification § 4.2 le disait déjà) |
| N14 | « Hors du chemin » avec la puce B ou le bandeau de 6 : une image, ou au moins une phrase dans les légendes de 4 et 6 | Une phrase dans chaque légende et dans la spécification (§ 2.5 : variante B et ligne « Maintenant ») : la pastille, la puce, puis « Hors du chemin » ; à 13:00, le bandeau de demi-tour d'abord, « Hors du chemin » dessous |
| N15 | Zones de la frise (7) : au moins 3:1 contre le fond, les deux zones, les deux thèmes | Feuille claire : après le dernier soleil #7B8798 (3,45:1), nuit #2E3B4E (10,74:1). Feuille sombre : #6A7A8E (3,72:1) et #A3B1C2 (7,48:1) (depuis le § 13, point 9 : #637183 et #C5CFDA, 3,15:1 entre elles), la nuit plus claire pour ressortir le plus, comme en clair où elle est la plus foncée. Les barres ont un liseré de 2 dp de la couleur de la feuille, et l'heure d'arrivée un fond, pour rester lisibles sur les zones |
| Texte | Rapport, § 3 : le nombre d'altitudes avec un séparateur de milliers | Écrit sans séparateur (« ≈ 520000 altitudes ») |

**Vérifié** : rendus refaits sur un dossier neuf (`rendus.sh`, 42 images identiques octet pour octet à celles du
rendu précédent) ; chaque image citée regardée, en clair et en sombre ; `./gradlew spotlessCheck` vert ; deux
imports inutilisés retirés des tests de rendu. Rien n'est codé dans l'application : tout est dans les tests de rendu
(`src/test`), `tools/sortie/` et la documentation.

**CI** : run 48223437766, commit c5d752c, vert en 32 min : style, Lint, tests, APK de debug et de release, puis le
contrôle sur émulateur ; aucune release publiée (`.conception-privee`, étape « Publish the Android release » sautée).
Le commit qui suit ne change que ce rapport (`[skip ci]`).

## 13. Contre-essai de la troisième version : les 10 points

Contre-essai de la session maître sur c5d752c et 728edab. Ce qu'elle a trouvé conforme (l'icône et le chevron des
notifications, N1 à N15 hors des points 2 et 3 ci-dessous, rien de cassé ailleurs, le choix c de la question 6, rien de
privé) n'a pas bougé (sauf, sans que je l'aie vu, le bruit GPS de la trace de l'image 2 : § 14, point 2).

| # | Relevé par la session maître | Fait |
|---|---|---|
| 1 | 5b : le titre de la notification coupé sans « … » ; le même texte dans la spécification et dans la légende de 5 | Titre « Demi-tour à 13:00 » : l'heure, et non « dans 30 min », qui vieillirait sur l'écran verrouillé. Il tient en entier devant « • maintenant » ; plus long, il serait coupé par « … », comme Android dessine ce titre (une ligne, `TextOverflow.Ellipsis`). Le bandeau de l'image 5 prend le même titre. Spécification (§ 2.5, ligne « Bientôt ») et légendes de 5 et 5b |
| 2 | 14, 14a, 14b : le bas du cadre « Retour au départ » posé sur la barre de progression | Le cadre ne descend plus que de 1 dp sous le titre (`newMark(below = 1.dp)`) : son trait va de 155,0 à 157,0 dp, la barre commence à 160,0 dp, soit 3 dp de vide, mesuré sur les trois images. Le jambage du « p » de « départ » reste à 2 dp au-dessus du trait |
| 3 | 13 : le cadre de « Revenir par le même chemin » touche le bouton à gauche et à droite | Le bouton Material 3 a 4 dp de marge de toucher au-dessus et au-dessous de son contour, pas sur les côtés : le cadre est à 6 dp de ses limites sur les côtés et à 2 dp en haut et en bas (`newMark(outset = 2.dp, across = 6.dp)`), donc à 4 dp du contour dessiné sur les quatre côtés. Mesuré : 8 px de blanc (4 dp à ×2) à gauche, à droite, en haut et en bas |
| 4 | 5 et 5-nuit : « Le Grand Mont » à moitié sous le bandeau C et barré par le cadre | L'étiquette du sommet descend (`carte.py`) : avec son halo, le nom et l'altitude occupent 319 à 337 dp (depuis le § 14, point 1 : le triangle au sommet, le nom à côté, entre 274 et 293 dp). Entiers en 5 et 5-nuit (le cadre du bandeau finit à 300 dp) et en 14, 14a, 14b (292 dp) ; cachés en entier en 10, sous le panneau « Positionnement », qui commence à 315 dp. Un premier déplacement, de 14 dp, laissait « 2186 m » sous ce panneau en 10 : vu en revoyant les 42 images, corrigé avant de pousser. Seule l'étiquette bouge : la trace et ses chiffres restent les mêmes (`trace.json` inchangé ; mais le bruit GPS de l'image 2 avait changé, § 14, point 2) |
| 5 | Spécification, ligne « Au retour » | « gris (images 14 et 14a ; « Au parking vers 15:59 » en 14b) » (§ 2.5) |
| 6 | Les jetons sont des anneaux, pas des disques | Légendes : « la pieuvre orange dans son anneau orange » (19), « le renard bleu dans son anneau bleu » (25). Spécification § 4.2 : « l'icône qu'il a choisie, de sa couleur, sur un disque clair cerclé de sa couleur ; le disque est presque noir pour une couleur claire » (`MemberLook.backdrop`). Repris au § 12, ligne N10 |
| 7 | 14b : 6,12 + 0,64 + 1,87 = 8,63, pas 8,64 | L'image est prise à 13:51, 56 min après le demi-tour (une de plus qu'en 14a), chiffres recalculés par `demi_tour.py` : 1,91 km parcourus, 4,85 km restants, vers 1422 m, enregistrement 4 h 44 · 8,67 km. 6,12 + 0,64 + 1,91 = 8,67, et 1,91 + 4,85 = 6,76, la longueur de l'aller. Dit dans la légende de 14b ; repris dans la spécification (§ 2.4, § 3.3), la question 6 et le § 3 |
| 8 | Spécification § 4.4 : « l' » sans antécédent | « … jusqu'à ce que son téléphone ait reçu votre réponse. » |
| 9 | 7-nuit : les deux zones à 2,01:1 l'une de l'autre | Feuille sombre (#11222A) : après le dernier soleil #637183, nuit #C5CFDA ; 3,15:1 entre elles, 3,28:1 et 10,35:1 contre la feuille. Feuille claire (#F7F9FA), inchangée : #7B8798 et #2E3B4E ; 3,11:1 entre elles, 3,45:1 et 10,74:1. Dans les deux thèmes, plus la zone est tardive, plus elle s'écarte du fond |
| 10 | 17 : une encoche au bord du panneau Position, à la jonction avec « Confier ma sortie » | La ligne ajoutée porte le bas du panneau, arrondi de 18 dp en bas seulement, et le panneau du dessus garde ses bords droits jusqu'à elle (`assemble.py`) : un seul panneau, sans encoche : bords droits à 12,0 et 399,0 dp jusqu'à 797 dp, jonction comprise, puis l'arrondi jusqu'au bas du panneau, à 814 dp |

**Vérifié** : les 42 images refaites (`rendus.sh`) et regardées une à une, en clair et en sombre ; les mesures
ci-dessus sont prises sur les PNG ; relancé sur un dossier neuf, le rendu redonne les 42 images octet pour octet ;
`./gradlew spotlessCheck` vert. Rien n'est codé dans l'application : tout est dans les tests de rendu (`src/test`),
`tools/sortie/` et la documentation.

**CI** : run 48247451931, commit 1392285, vert en 32 min : style, Lint, tests, APK de debug et de release, puis le
contrôle sur émulateur ; aucune release publiée (`.conception-privee`, étape « Publish the Android release » sautée).
Les commits qui suivent ne changent que ce rapport (`[skip ci]`).

## 14. Contre-essai de la quatrième version : deux défauts et une remarque

Contre-essai de la session maître sur 1392285 à 41ba3e9 : les 10 points du § 13 sont conformes. Restaient deux défauts
mineurs, venus de mes corrections, et une remarque.

| # | Relevé par la session maître | Fait |
|---|---|---|
| 1 | Le triangle du Grand Mont n'est plus au sommet : descendu avec le nom (321 à 329 dp), il sort de l'anneau de 2100 m (2066 m), alors que l'étiquette dit « 2186 m » ; le remettre dans l'anneau et ne descendre que le nom, ou descendre le relief avec lui | Le triangle revient au sommet, et le nom avec lui, à côté (`carte.py`). Le triangle occupe 276 à 284 dp en x = 40, soit 2141 à 2146 m dans le relief dessiné, dont le haut est à 2148 m en (42,5 ; 268). Le triangle et le nom tiennent entre 274 et 293 dp, une bande que chaque scène montre en entier ou cache en entier : entiers en 1, 1b, 1c, 2, 3, 3-nuit, 4, 4-nuit, 10, 12 et 13 ; cachés en entier en 5 et 5-nuit (le bandeau couvre la carte jusqu'à 296 dp), en 14, 14a et 14b (le panneau, jusqu'à 294 dp), en 6, 11 et 17 ; en 18, seul le triangle se voit, à gauche de la fenêtre, comme au 2e tour. Mesuré sur les PNG : l'étiquette entière, au pixel près, là où elle se voit ; aucun de ses pixels ailleurs. Ne descendre que le nom ne suffisait pas : le triangle, à 293 à 301 dp, est coupé par le cadre du bandeau en 5 et par le bas du panneau en 14. Descendre le relief l'aurait posé sur le Lac du Mont et aurait changé les courbes de toutes les cartes |
| 2 | Image 2 : le bruit GPS de la trace change sans être annoncé (une seule graine pour toutes les scènes, tirées dans l'ordre : 14b a deux points de plus, et la scène de 2, qui vient après, reçoit un autre bruit) | Chaque scène tire son bruit d'un générateur à elle, `random.Random(<nom de la scène>)`, créé par `scenes.py` avant de la dessiner. Essayé : avec 14b arrêté à 4,25 km au lieu de 4,21, seule la carte de 14b change ; les huit autres restent identiques octet pour octet. Ce changement donne une fois pour toutes un autre bruit, de même taille (±0,6 dp sur chaque axe), aux traces enregistrées des images 1, 2, 3, 3-nuit, 4, 4-nuit, 5, 5-nuit, 6, 6-nuit, 12, 13, 14, 14a et 14b. Le § 13 aurait dû dire que celui de l'image 2 avait changé : ses deux phrases sont annotées |
| Remarque | § 12, ligne N8 : « la pieuvre sur un disque de sa couleur », mot du 2e tour | Annoté : « anneau » depuis le § 13, point 6 |

**Images** : 20 changées, 22 identiques octet pour octet. L'étiquette seule : 1b, 1c, 10, 18 et la vignette de la
carte en 19. Le bruit seul : 6 et 6-nuit. L'étiquette et le bruit : 1, 2, 3, 3-nuit, 4, 4-nuit, 5, 5-nuit, 12, 13, 14,
14a et 14b (en 5 et 14, l'étiquette n'est plus sous le cadre, elle est cachée en entier). Identiques : 5b, 7, 7-nuit,
7b, 8, 9, 9b, 9c, 11, 15, 16, 17, 20, 21, 21-nuit, 22, 22-nuit, 22b, 23, 23-nuit, 24 et 25.

**Vérifié** : les 20 images changées regardées une à une ; rendus refaits sur un dossier neuf : les 42 images et les
9 cartes des scènes identiques octet pour octet ; `trace.json` inchangé. Rien n'est codé dans l'application : seuls
`tools/sortie/carte.py`, `tools/sortie/scenes.py`, la carte, les images et ce rapport changent.

**CI** : run 48256944225, commit 4e2cac1, vert en 31 min : style, Lint, tests, APK de debug et de release, puis le
contrôle sur émulateur ; aucune release publiée (`.conception-privee`, étape « Publish the Android release » sautée).
Le commit qui suit ne change que ce rapport (`[skip ci]`).

Conception prête, en attente des choix

## 15. Les choix de l'utilisateur (2026-12-09) : conception arrêtée

Transmis par la session maître, mot pour mot en tête de `questions.md` : 1 A, 2 A, 3 A, 4 A, 5 A, 6 A, **7 B**, 8 A,
9 A, 10 A, 11 A, 12 A, 13 A, **14 B**, 15 A. Les réponses 7 et 14 ne suivent pas ma recommandation ; la 15 suit la
réponse 7 a de `p41-relief` (« les altitudes hors ligne : a, ligne Altitudes dans Enregistrer une zone »). Avec, la
règle des licences des cartes (règle 11 du § 2 de `docs/plan-propositions-2026-12.md`, commit ae2e726 de
`conception/groupes-hierarchiques`) : aucune image nouvelle ne montre le SCAN 25 de l'IGN.

**Ce que j'ai aligné**

- `docs/specs/sortie.md` : le statut, le § 0, et chaque endroit qui renvoyait à une question ; les variantes non
  retenues restent nommées, marquées « non retenue ». Sur le fond :
  - **7 B** (§ 4.2 à 4.4) : on confie sa sortie par une ligne du menu Position ; la feuille « Confier ma sortie »
    s'ouvre par-dessus la carte. Pendant la sortie, la ligne devient « Ma sortie » et ouvre une feuille « Ma
    sortie », qui reprend tels quels les mots et les boutons du bloc de la variante A ; l'écran du partage du
    randonneur ne change pas. Le bloc du veilleur, lui, reste sur l'écran du partage, sous « Envoyer une alerte au
    groupe » : la question 7 portait sur l'endroit d'où l'on confie sa sortie, et la notification reçue par le
    veilleur mène à cet écran. Après un refus du veilleur, la ligne et la feuille passent en ambre (sans image, comme
    le bloc avant).
  - **14 B** (§ 2.5, 2.6, 4.3) : « Heure de demi-tour » arrive coupée. Coupée, rien du demi-tour ne se montre : ni
    ligne du retour dans la feuille de départ, ni bande, ni alerte, ni mention dans la notification de ToolMap, même
    pour une sortie confiée, dont l'heure de retour ne l'allume pas. L'allure apprise (4 A) et « Revenir par le même
    chemin » (5 A) ne dépendent pas d'elle. Rien ne propose de l'allumer ailleurs que dans Réglages ▸ Alertes, comme
    le disait la réponse B.
  - **1 A** (§ 2.5, 2.6) : la bande dit chaque état ; plus de bandeau sur la carte une demi-heure avant (celui de la
    C).
  - **§ 2.3 et § 5** : la question 7 de `p41-relief` est tranchée. Le nombre de tuiles d'altitude pour l'horizon d'un
    point est celui de la spec du relief (environ 60 tuiles, 8 Mo, son § 9) au lieu de ma première estimation (une
    quarantaine).
- `index.html` : une étiquette « Retenu » ou « Non retenu » sur chaque image, avec la réponse qui en décide (« 1 A ») ;
  un tableau des choix ; les légendes de 1c, 3, 5b, 7, 7b, 9, 11, 13, 15, 17, 19, 20, 21, 22 et 24 suivent les choix.
- `questions.md` : les réponses mot pour mot en tête, et sous chaque question une ligne « Votre choix (2026-12-09) ».
  Le texte des questions n'est pas touché.
- Ce rapport : les tâches du § 6 (entrées uniques de P41.7.2 et P41.8.2, `SpurCutter` seul en P41.7.3, réglage coupé
  d'office en P41.6.6 et P41.6.7, repli de P41.6.8, aperçus nouveaux dans les critères) et les décisions du § 7.

**Images nouvelles ou refaites**, à valider avec le feu vert : aucune ne répondait à une question ; elles montrent ce
que les choix demandent et qu'aucune image ne montrait.

| Image | Pourquoi | Ce qu'elle montre |
|---|---|---|
| 5a, et sombre | 1 A : l'état « Bientôt » de la bande retenue n'avait pas d'image (l'image 5 montrait le bandeau de la C) | 12:30 : la bande en ambre, « Demi-tour avant 13:00 · dernier soleil 16:06 » ; texte brun sur ambre clair, 7,2:1 (8,3:1 en sombre) |
| 9a | 14 B : le réglage tel que ToolMap arrive | « Heure de demi-tour » coupée, sans « Rentrer avant » (qui n'apparaît qu'allumée, image 9) |
| 19 et 20, refaites | 7 B : la feuille s'ouvre depuis le menu Position, donc par-dessus la carte, et non plus sur l'écran du partage de la variante A | la même feuille, sur la carte au parking (09:05), assombrie, sous la barre d'état, comme les feuilles 1b et 7 |
| 21a, et sombre | 7 B : la ligne « Ma sortie » pendant la sortie | le menu Position à 12:05 : « Revenir par le même chemin » (5 A) sous « Enregistreur de trace », et en bas « Ma sortie · retour prévu 17:00 », « Confiée à Galaxy A54 · alarme à 17:30 » |
| 21b, et sombre | 7 B et 12 A : la feuille « Ma sortie » | les mots et les boutons du bloc de l'image 21 ; coche verte 3,6:1 sur le fond de la feuille (8,2:1 en sombre) |

Sur l'image 21a, avec ses deux lignes de plus, le menu passe sur le bas de la pastille d'« Aller vers », et le haut
de l'icône du marcheur dépasse au-dessus de « Positionnement ». C'est le code d'aujourd'hui (`MapScreen` laisse monter
le menu jusqu'à 96 dp du haut de l'écran ; depuis le § 16 : sa hauteur est limitée à l'écran moins la barre et 96 dp,
il monte donc jusqu'à 72 dp du haut de l'écran) ; le rendu le suit, et je ne propose pas de le changer (depuis le § 16,
c'est la question 16, avec l'image 21c). L'image 11 garde la
pastille d'aujourd'hui (règle DIN, 1 h 47), comme l'image 10, pour que seule la ligne nouvelle change entre les deux :
sa légende le dit.

**Non retenues**, marquées dans `index.html` et gardées dans le dossier pour montrer ce qui a été écarté : 4 (1 B),
5 et 5-nuit (1 C), 13 (5 B), 14b (6 B), 16 (7 A), 18 (7 C), 21 et 21-nuit (le bloc de la variante A). L'image 24 est
retenue comme repli de 10 A (Android sans plein écran). Les images « aujourd'hui » (1, 1b, 2, 8, 9b, 10, 12, 15)
restent les références.

**Licences des cartes (règle 11)**

- Aucune image de ce dossier ne montre le SCAN 25 de l'IGN, ni aucune autre carte : toutes sont des rendus du code de
  l'application, posés sur une carte inventée, dessinée par `tools/sortie/carte.py` (collines, courbes tous les 50 m,
  forêts, lacs, sentier ; rien n'y est le vrai lieu). Je n'ai donc rien retiré de la branche, et rien refait pour
  cette raison : **aucune image à lister**.
- Ma branche n'a jamais porté `docs/previews/p41-captures/`. Les captures de la session maître que j'ai lues (§ 2,
  commit 41cde6e de `conception/groupes-hierarchiques`) n'ont servi qu'à copier l'apparence de l'application ; aucune
  n'entre dans une image. Le § 2 de ce rapport et le § 3.4 de la spécification les citent par leur nom : quand elles
  sortiront de la branche de conception, l'historique les garde.
- **Je ne demande aucune capture pour l'instant** : les images nouvelles sont des rendus, comme les autres. Les
  captures de l'émulateur que demandent les tâches (§ 6) se prendront sur des cartes libres (OpenStreetMap, IGN
  Pentes), jamais sur le SCAN 25 ; c'est écrit au § 6 de ce rapport et au § 6 de la spécification.

**Point à régler avec `p41-relief`** (spécification, § 5) : cocher aussi la ligne « Altitudes (soleil, vue) »
d'« Enregistrer une zone » quand « Heure de demi-tour » est allumée (≈ 15 Mo pour une zone de 10 × 10 km), ou compter
sur le réseau au départ. Je propose de la cocher : l'alerte arrive coupée, elle n'est donc allumée que par qui la veut,
et c'est hors réseau qu'elle sert le plus. C'est un changement de l'écran « Enregistrer une zone » : il passe par
l'aperçu de sa tâche P41.4.6. (Depuis le § 16 : c'est la question 17, posée à l'utilisateur ; réponse A le 2026-12-12,
§ 19.)

**Vérifié** : rendus refaits sur un dossier neuf (`bash tools/sortie/rendus.sh`) : 49 images, dont 40 identiques
octet pour octet à la version précédente, 19 et 20 changées, 7 nouvelles ; les 9 regardées une à une ; contrastes
calculés sur les couleurs du code (formule du WCAG) ; le nom « Le Grand Mont » entier ou caché en entier sur chaque
image nouvelle. `index.html` : 38 figures et 49 images, chaque lien et chaque fichier présents, balises équilibrées.
`./gradlew spotlessCheck` vert. Rien n'est codé dans l'application : seuls les tests de rendu (`src/test`),
`tools/sortie/assemble.py`, les images et la documentation changent.

**CI** : run 48305568990, commit 8c543f9, vert en 28 min : style, Lint, tests, APK de debug et de release, puis le
contrôle sur émulateur (les deux APK lancés, sans plantage ni ANR, moteur natif aux commandes) ; aucune release
publiée (`.conception-privee`, étape « Publish the Android release » sautée). Les commits qui suivent ne changent que
`questions.md` (un titre) et ce rapport (`[skip ci]`).

Conception arrêtée, en attente du feu vert pour le code

## 16. Contre-essai des choix (2026-12-09) : conception prête, en attente des choix

La session maître a contre-essayé 8c543f9 et 67e7d74. Elle a trouvé justes les 15 réponses (à une apostrophe près),
7 B, 14 B et 15 A appliqués, les variantes non retenues marquées, les 9 images nouvelles ou changées, les licences,
rien de privé et la CI verte ; elle a relevé six points, une image manquante et une proposition à poser en question.
Ce que j'en ai fait :

| Point | Relevé | Fait |
|---|---|---|
| 1 | Réponse 14 pas mot pour mot : « coupée d'office », apostrophe droite, dans `questions.md` (sa ligne « Votre choix ») et `index.html` (le tableau) | « coupée d’office » (U+2019) aux deux endroits. Vérifié par un script : les 15 réponses du tableau de `index.html` et les 15 lignes « Votre choix » de `questions.md` sont identiques, octet pour octet, aux réponses en tête de `questions.md` |
| 2 | 21a et 21a-nuit : le menu Position recouvre le bas de la pastille d'« Aller vers », sans question posée | **Question 16**, recommandation en premier : A, garder le recouvrement, comme l'application aujourd'hui pour tout menu long (image 21a) ; B, arrêter le menu sous la pastille, **image 21c** nouvelle, jour et nuit. En 21c, la pastille finit à 232 dp et le menu va de 240 à 814 dp ; ce qui ne tient pas défile : 36 dp, soit la moitié basse de « Ma sortie » (28 dp sur 56) et le bas du menu. Dessinée avec le panneau du code (`PositionMenuPanel`) rendu à cette hauteur, les deux lignes de 21a posées dedans par `assemble.py`, et le bas coupé dans les coins arrondis du panneau (18 dp), comme Compose le coupe. La limite d'aujourd'hui est dite juste : la hauteur du menu est l'écran moins la barre et 96 dp, il monte donc jusqu'à 72 dp du haut de l'écran ; j'avais écrit « jusqu'à 96 dp du haut » (légende de 21a, spécification § 3.1, § 15 de ce rapport) |
| 3 | 21b et 21b-nuit : « Bois des Fayes » coupé par le haut de la feuille | La carte de 21b remonte de 10 dp (paramètre `mapShift` de `MapScene`, dans le test de rendu seulement ; la légende le dit) : le nom, de 682 à 693 dp sur la carte avec son halo, finit 5 dp au-dessus de la feuille (688 dp), entier. « Le Grand Mont » reste entier sous la pastille. Sur les autres images, une feuille ou un panneau cache ce nom en entier (vérifié sur chaque PNG) |
| 4 | « Une quarantaine de tuiles » au § 3 et au § 4, point 9 | « Environ 60 tuiles et 8 Mo » (spécification du relief, § 9), comme la spécification et le § 15 |
| 5 | Comptes du § 1 et du § 3 périmés (42 images, 53 tests) | § 1 : 53 images (40, et 13 sombres), 75 tests, les deux questions nouvelles ; § 3 : rendus remesurés (ci-dessous) |
| 6 | « Au parking vers 16:05 · dernier soleil 16:06 » sans condition : légende de 14, spécification § 3.2, P41.7.2 | « quand « Heure de demi-tour » est allumée » aux trois endroits ; de même dans les légendes de 14a et 14b, qui donnaient leur heure d'arrivée sans condition. La légende de 14 dit aussi que, coupée, la pastille finit au bouton « Arrêter », sans la bande du bas (corrigé au § 17 ; elle disait « s'arrête à « Écart : 6 m » », or « Arrêter » vient sous « Écart : 6 m ») |
| Image | L'état d'office n'avait pas d'image | **Image 1d**, jour et nuit, « Ce que ToolMap montre d'office » : la feuille de 1b aux chiffres de votre allure (8,26 km, ↑ 941 m, 4 h 25, arrivée 13:32), sans ligne du retour. La nuit, barre d'état aux icônes claires et poignée claire (`assemble.py` choisit la poignée selon la couleur de la feuille, comme `GestureStrip`). Citée par la légende de 1c, la question 14, la spécification (§ 2.6) et les tâches P41.6.5 et P41.6.6 |
| Question | Cocher la ligne « Altitudes (soleil, vue) » d'« Enregistrer une zone » quand l'alerte est allumée | **Question 17**, recommandation en premier : A, la cocher (≈ 15 Mo pour une zone de 10 × 10 km ; 12 Mo pour 5 × 5 km, 24 Mo pour 20 × 20 km, 51 Mo pour 40 × 40 km ; décochable) ; B, la règle de `p41-relief` telle quelle. Sans image : aucun aperçu de `p41-relief` ne montre cette ligne (lu sur sa branche, commit 1997260 : ses 15 images montrent le menu d'un point, le menu principal, la carte, l'ombre, la fiche, la vue et la mesure) ; elle se dessinera avec sa tâche P41.4.6. La question le dit, et que la ligne ressemble à celle d'aujourd'hui pour les cartes selon l'altitude. Spécification § 5 |

**Les deux questions nouvelles** sont en bas de `questions.md`, dans le tableau de `index.html` (« à choisir ») et
dans la spécification (en-tête, § 3.1 et § 5). La tâche P41.8.2 suit la réponse 16 ; la réponse 17 ira à
`p41-relief` par la session maître.

**Rendus** : 53 images, dont 47 identiques octet pour octet à la version précédente ; 21b et 21b-nuit changées
(la carte) ; 1d, 1d-nuit, 21c et 21c-nuit nouvelles. Nouveau dans le test de rendu : la feuille de départ et la
barre d'état de nuit, le menu de 21c à la hauteur de la variante B (la pastille mesurée pendant le rendu), la ligne
« Ma sortie » sans le bas du panneau ; dans `assemble.py`, la poignée claire sur une feuille sombre et le masque des
coins du bas d'un panneau.

**Vérifié** : rendus refaits sur un dossier neuf (`bash tools/sortie/rendus.sh`, 43 s, Gradle 27 s), puis une
seconde fois sur un autre dossier neuf : les 53 images identiques octet pour octet. Les six images regardées une à
une, et au pixel près là où un bord touche un nom : « Bois des Fayes » en 21b (entier, 5 dp au-dessus de la feuille),
« Le Grand Mont » en 21b (entier), « Tête des Fayes » en 1d (entier au-dessus de la feuille, comme en 1b), les coins
du bas du panneau en 21c. `index.html` : 40 figures et 53 images, chaque lien et chaque fichier présents, balises
équilibrées. `./gradlew spotlessCheck` vert. Rien de privé dans les fichiers changés, et pas de métadonnées dans les
PNG. Rien n'est codé dans l'application : seuls les tests de rendu (`src/test`), `tools/sortie/assemble.py`, les
images et la documentation changent.

**CI** : run 48315225582, commit 7880eb1, vert en 28 min : style, Lint, tests, APK de debug et de release, puis le
contrôle sur émulateur (les deux APK lancés, sans plantage ni ANR, moteur natif aux commandes) ; aucune release
publiée (`.conception-privee`, étape « Publish the Android release » sautée). Le commit qui suit ne change que ce
rapport (`[skip ci]`).

Conception prête, en attente des choix

## 17. Deuxième contre-essai des choix (2026-12-09) : conception prête, en attente des choix

La session maître a contre-essayé b2abbea et 7880eb1. Elle a relevé six défauts, fait une remarque pour la tâche
P41.6.5, et demandé de rendre la question 17 avec le banc de rendu, sur le vrai panneau « Enregistrer une zone ». Ce
que j'en ai fait :

| Point | Relevé | Fait |
|---|---|---|
| 1 | Pastille coupée : la légende de 14, la spécification (§ 3.2) et le § 16 disaient qu'elle « s'arrête à « Écart : 6 m » », or « Arrêter » vient dessous | « coupée, la pastille finit au bouton « Arrêter », sans la bande du bas », aux trois endroits |
| 2 | Question 16 B : la règle vaut pour cinq panneaux, pas trois | « (Menu, Cartes, Traces et Croquis, Position) » dans `questions.md` et dans la légende de 21c, et de même dans la spécification (§ 3.1) et la tâche P41.8.2. Vérifié dans `MapScreen.kt` : `maxHeight = menuMaxHeight` sert à `MainMenuPanel`, `MapsRootPanel`, `TracksMenuPanel`, `SketchSpacePanel` et `PositionMenuPanel` |
| 3 | Question 16 : l'état d'aujourd'hui n'était pas montré | « aujourd'hui : image 10 » dans `questions.md` (« À regarder ») et dans le tableau d'`index.html` |
| 4 | Question 17 à rendre : « Enregistrer une zone » aujourd'hui, avec sa ligne « Altitudes (pour …) », puis la ligne « Altitudes (soleil, vue) » sur son modèle, cochée (A) et décochée (B), de jour et de nuit | **Images 7c, 7d et 7e**, de jour et de nuit (six PNG), ci-dessous. Elles remplacent « Sans image » dans `questions.md`, la spécification (§ 5) et le tableau d'`index.html`, avec la légende demandée : le dessin définitif de la ligne viendra de la session relief (sa tâche P41.4.6, avant le code) ; seule la case change selon la réponse |
| 5 | « Environ 60 tuiles et 8 Mo » : écrire « jusqu'à environ 60 tuiles et 8 Mo (une quarantaine en général) », sans « était trop basse » | La tournure dans la spécification (§ 2.3, où « ma première estimation, une quarantaine, était trop basse » est retiré), au § 3 et au § 4 (point 9) de ce rapport, et dans la question 17. Mes comptes la confirment (§ 3) : 30 à 59 tuiles pour un point, 43 en moyenne. Les tailles de zone de la question 17 (12, 14, 23 et 49 Mo) restent celles de la spécification du relief, en haut de mes fourchettes ; la question dit « jusqu'à environ 14 Mo » pour 10 × 10 km et donne les 11,4 Mo de l'image 7d |
| 6 | Deux renvois à l'image 1b pour la feuille d'office : légende de 9a, question 4 (« Votre choix ») | « image 1d » aux deux endroits (un lien dans la légende de 9a). Les autres renvois à 1b parlent de la feuille d'aujourd'hui ou de sa mise en page (légendes de 1c et de 19, question 4 « À regarder ») : gardés |
| Remarque | P41.6.5 : la pastille coupe la durée en fin de ligne, « 2 h » puis « 07 » en 21a et 21c, « 1 h » puis « 47 » dans le code d'aujourd'hui (image 10) | Une espace insécable dans la durée, dans la tâche P41.6.5 (§ 6), avec un critère : la durée de la pastille ne se coupe pas, à 411 dp et à la plus grande taille de police. La cause est dite dans la spécification (§ 2.6) et au § 10 : `TrackFormat.duration` écrit « 2 h 07 » avec une espace simple, que la pastille (`TargetHud`) reprend telle quelle |

**Les images de la question 17.** Le vrai panneau `SaveAreaPanel`, posé sur l'écran comme dans `MapScreen` en mode
« Enregistrer une zone » (`SaveAreaOverlay` et ses poignées, boîtes du haut, boutons de zoom remontés au-dessus du
panneau), avec un vrai `MapsViewModel` : deux cartes libres intégrées, IGN Pentes, montrée au-dessus de 1500 m
seulement (une carte selon l'altitude), et OpenTopoMap ; la zone de 10 × 10 km tracée en tirant deux coins, comme au
doigt ; l'estimation faite par le vrai `ZoneEstimator`, « 5,0 Go libres ». La carte est une carte inventée de plus,
`carte-zone.svg` (`tools/sortie/carte_zone.py`) : la région de `carte.svg` vue de plus haut (zoom 10,4), pour que la
zone tienne entre les boîtes du haut et le panneau.

- **7c, aujourd'hui** : la ligne « Altitudes (pour IGN Pentes (montagne)) », 36 tuiles, 720 Ko ; 545 tuiles et
  10,9 Mo en tout.
- **7d, A** : la ligne « Altitudes (soleil, vue) » ajoutée sur le modèle de celle d'aujourd'hui (même source
  d'altitudes, zooms 9 à 13), cochée : 90 tuiles et 11,4 Mo, comptées comme la spécification du relief (§ 9, 124 Kio par
  tuile) ; 635 tuiles et 22,3 Mo en tout. Ce total compte 28 tuiles deux fois : les deux lignes d'altitudes lisent la
  même source (Terrarium), et 28 des 36 tuiles de « Altitudes (pour IGN Pentes (montagne)) » sont parmi les 90 (le banc
  de rendu donne à la ligne nouvelle une source à part) ; il y a 607 tuiles distinctes, pas 635 (§ 18). Le banc de rendu
  ne lui donne que son nom (`ReliefLabelResources`, qui répond « Altitudes (soleil, vue) » à `sa_elevation_row`) et ses
  chiffres ; tout le reste est le panneau d'aujourd'hui. Cadre « NOUVEAU » autour de la ligne.
- **7e, B** : la même ligne, « Non cochée » ; 10,9 Mo en tout.
- Avec une ligne de plus, la liste des cartes, limitée à 216 dp, défile (7d et 7e) : IGN Pentes passe au-dessus, et le
  petit trait rouge sous « 2 sur 2 » est le bas de son repère de zoom. C'est ce que montrerait l'application une fois la
  liste défilée ; la légende et la question le disent.
- **Vu en le faisant** (§ 10) : la ligne d'aujourd'hui sous-estime ses tuiles. Tant que moins de 20 tuiles d'une
  source sont enregistrées, `ZoneEstimator` compte 20 Ko par tuile, et une tuile d'altitude de montagne pèse de 124 à
  149 Kio : ses 36 tuiles font 4,6 à 5,5 Mo, pas 720 Ko. Pour la session relief, à régler avec P41.4.6 ; la légende de
  7c et la question 17 le disent, sans que cela change la question.

**Pour la page de choix**, les images à montrer :

- question 16 : A, `21a-ma-sortie-menu.png` et `21a-ma-sortie-menu-nuit.png` ; B, `21c-menu-sous-pastille.png` et
  `21c-menu-sous-pastille-nuit.png` ; aujourd'hui, `10-position-actuel.png` ;
- question 17 : aujourd'hui, `07c-zone-actuel.png` et `07c-zone-actuel-nuit.png` ; A, `07d-zone-altitudes-A.png` et
  `07d-zone-altitudes-A-nuit.png` ; B, `07e-zone-altitudes-B.png` et `07e-zone-altitudes-B-nuit.png` ; l'heure sans
  les altitudes, `07b-feuille-sans-altitudes.png` ;
- les 13 images que l'utilisateur n'a pas encore vues : `01d-depart-office`, `05a-demi-tour-A-bientot`,
  `21a-ma-sortie-menu`, `21b-ma-sortie-feuille` et `21c-menu-sous-pastille`, de jour et de nuit (`-nuit`), puis
  `09a-reglages-coupee`, `19-confier-feuille` et `20-confier-feuille-suite`.

Toutes sont dans `docs/previews/p41-sortie/img/`, et dans `index.html` avec leur légende.

**Fusion de `conception/groupes-hierarchiques`** (demande de la session maître) : faite avant de pousser, sans
conflit (bb88484). Elle retire de ma branche les 65 images aux cartes de la clé `ign_scan_ws` (`design-images`,
`p17-format-sans-place`, `p20-images`, `p24-images`, `p26`, `p28`, `p39-groupes`) et remplace les anciennes pages qui
les intégraient (`docs/previews/IMAGES-RETIREES.md`) ; elle apporte aussi `docs/previews/p41-captures/` (les captures
de la session maître, avec leur README) et les changements de la branche de conception (journal, plan, décisions,
CI). Rien de mes fichiers n'y change ; `.conception-privee` reste à la racine.

**Rendus** : 59 images, dont les 53 d'avant identiques octet pour octet ; 7c, 7c-nuit, 7d, 7d-nuit, 7e et 7e-nuit
nouvelles. Nouveau dans le test de rendu : la scène « Enregistrer une zone » (`ZoneScene`, `ZoneFrame`, six tests) ;
dans `scenes.py`, la carte de la zone ; dans `assemble.py`, les six rendus nouveaux, posés tels quels.

**Vérifié** : rendus refaits sur un dossier neuf (`bash tools/sortie/rendus.sh`, 49 s, Gradle 31 s), puis une
seconde fois sur un autre dossier neuf : les 59 images identiques octet pour octet ; `carte_zone.py` relancé, mêmes
fichiers. Les six images regardées une à une, de jour et de nuit : la zone entre les boîtes du haut et le panneau,
« Mont Brûlé », « Pointe Noire » et « Lac Long » entiers, les chiffres du panneau ceux de l'estimation. Le modèle de
comptage du § 3 redonne les 90 tuiles du test pour la zone de l'image. `index.html` : 43 figures et 59 images, chaque
lien et chaque fichier présents, balises équilibrées, rendu de la page regardé (tableau, légendes de 7c à 7e).
`./gradlew spotlessCheck` vert. Rien de privé dans les fichiers changés, et pas de métadonnées dans les PNG. Rien
n'est codé dans l'application : seuls les tests de rendu (`src/test`), `tools/sortie/`, les images et la
documentation changent.

**CI** : run 48328566364, commit 4eb3b7d (la fusion, qui porte 69a40f4), vert en 26 min : style, Lint, tests, APK de
debug et de release, puis le contrôle sur émulateur (les deux APK lancés, sans plantage ni ANR, moteur natif aux
commandes) ; aucune release publiée (`.conception-privee`, étape « Publish the Android release » sautée). Le workflow
« Opération, bout en bout » (run 48328566543), lancé par les changements de `tools/emulator/` que la fusion apporte,
vert lui aussi en 16 min (deux émulateurs, vrai serveur). Les commits qui suivent ne changent que du texte : l'en-tête
de la spécification et le résumé de `questions.md` (les images 7c à 7e, 432da0a), puis ce rapport, en `[skip ci]`.

Conception prête, en attente des choix

## 18. Troisième contre-essai des choix (2026-12-09) : conception prête, en attente des choix

La session maître a contre-essayé 69a40f4, 432da0a et d3ae078, et la fusion (conforme) : les six points du § 17 sont
traités, les chiffres recomptés sont justes (545 tuiles et 10,9 Mo ; 90 tuiles et 11,4 Mo ; 43,5 tuiles en moyenne),
et 7c est fidèle aux captures réelles. Restaient six défauts :

| # | Défaut | Ce que j'ai fait |
|---|---|---|
| 1 | La ligne « Altitudes (soleil, vue) » est hors de vue à l'ouverture du panneau, et rien ne le dit (7d, 7e, question 17) : « Cartes » est repliée à l'ouverture, son sous-titre ne cite que les cartes ; dépliée, la liste, limitée à 216 dp, repart du haut, et ses trois premières lignes prennent environ 212 dp ; c'est le banc de rendu qui l'a fait défiler | Vérifié dans le code (`SaveAreaPanel` : `unfolded` faux à l'ouverture, `MapsLine` ne nomme que les cartes, `ROWS_MAX_HEIGHT` de 216 dp) et sur 7c (les trois lignes : 423 px, soit 212 dp sur 216). Écrit dans les légendes de 7c à 7e et dans la question 17 : « « Cartes » dépliée, repliée à l'ouverture ; en 7d et 7e, liste défilée jusqu'en bas : à l'ouverture, la ligne nouvelle est hors de vue », avec le sous-titre, les 212 dp, et ce que cela fait avec A (ses 11,4 Mo s'ajoutent au total sans que la ligne se voie). Dans A : « la ligne reste décochable en dépliant « Cartes » puis en faisant défiler », de même dans la spécification (§ 5) ; au § 17 : « C'est ce que montrerait l'application une fois la liste défilée » |
| 2 | Durée coupée dans la pastille, pas seulement en 21a et 21c, et aucune légende ne le dit ; elle vient du code d'aujourd'hui (`TrackFormat.duration`, espaces simples, repris tels quels par `TargetHud`), et une seule espace insécable déplacerait la coupure entre « 2 » et « h » | Images relevées une à une : la coupure est, de jour, dans 1, 3, 4, 5, 5a, 6, 7, 10, 11, 12, 13, 17, 20, 21a, 21b et 21c, et de nuit, dans 3, 4, 5, 5a, 6, 7, 21a, 21b et 21c (25 images ; pas dans 1b à 1d, où la ligne de la feuille tient, ni dans 7b et 19, où la feuille couvre la pastille). Spécification (§ 2.6) : « des espaces insécables dans la durée (« 2 h 07 », « 45 min » d'un bloc) », de chaque côté du « h », avec la liste des images ; de même dans la tâche P41.6.5 (§ 6) et au § 10. Introduction d'`index.html` et de `questions.md` : « la durée coupée en fin de ligne vient du code d'aujourd'hui ; P41.6.5 la garde d'un bloc », et la légende de l'image 3 renvoie à 3b. **Image 3b, nouvelle**, de jour et de nuit : l'image 3 avec la durée d'un bloc, juste après l'image 3 dans `index.html`, « Nouveau, à valider » |
| 3 | Double compte dans le total de 7d : les deux lignes lisent la même source Terrarium, mais le banc donne à la ligne nouvelle une source à part ; 28 des 36 tuiles de « Altitudes (pour IGN Pentes) » sont parmi les 90 : 607 tuiles distinctes, pas 635 | Dit en une phrase dans la légende de 7d, la question 17, la spécification (§ 5) et le § 17 : « Ce total compte 28 tuiles deux fois : … ; il y a 607 tuiles distinctes, pas 635. » Compter sur l'union changerait la ligne d'aujourd'hui (le total du panneau est la somme des lignes) : c'est à la session relief d'en décider avec P41.4.6, à qui la session maître transmet ce point et le premier |
| 4 | § 17 : « les 13 images que la session maître n'a pas vues » | « que l'utilisateur n'a pas encore vues » |
| 5 | « Dessins » n'est pas le mot de l'application : le panneau s'appelle « Croquis » (`sketch_title`) et s'ouvre depuis « Traces » | « (Menu, Cartes, Traces et Croquis, Position) » dans la question 16, la légende de 21c, la spécification (§ 3.1), la tâche P41.8.2 et le § 17 |
| 6 | En-tête de la spécification : « une version sombre de 1d, de 3 à 7, … et de 21 à 23 », alors que 5b et 22b n'en ont pas | Liste écrite une à une, avec 3b : 1d, 3, 3b, 4, 5, 5a, 6, 7, 7c, 7d, 7e, 21, 21a, 21b, 21c, 22 et 23 (17 images ; 5b et 22b n'en ont pas), dans la spécification, le § 1, l'introduction d'`index.html` et le résumé de `questions.md`, qui donnaient aussi des plages |

**Image 3b.** La pièce de la pastille du test de rendu (`TargetPillWithBand`) prend une option `durationInOneBlock` :
la durée qui finit la ligne des chiffres, celle de `TrackFormat.duration`, y reçoit des espaces insécables
(`figuresLine`). Le reste de l'image est celui de l'image 3 : même bande, mêmes chiffres, même hauteur de pastille.
La ligne se coupe après « ↑ 421 m · », et « 2 h 07 » passe entier à la ligne, de jour comme de nuit.

**Pour la page de choix**, en plus des images du § 17 : `03b-demi-tour-A-duree.png` et
`03b-demi-tour-A-duree-nuit.png`, à montrer à côté de `03-demi-tour-A.png` et `03-demi-tour-A-nuit.png` avant le code
de P41.6.5.

**Rendus** : 61 images, dont les 59 d'avant identiques octet pour octet ; 3b et 3b-nuit nouvelles. Deux tests de
rendu de plus (83) ; dans `assemble.py`, les deux rendus nouveaux, posés tels quels.

**Vérifié** : rendus refaits sur un dossier neuf (`bash tools/sortie/rendus.sh`), puis une seconde fois sur un autre
dossier neuf (51 s, Gradle 34 s) : les 61 images identiques octet pour octet, et les 59 d'avant inchangées. 3b et
3b-nuit regardées à côté de 3 et 3-nuit : seule la coupure de la ligne des chiffres change. La coupure relevée image
par image, sur des planches de la pastille de toutes les images, de jour et de nuit. `index.html` : 44 figures et
61 images, chaque lien et chaque fichier présents, balises équilibrées, rendu de la page regardé (3, 3b, 7c à 7e).
`./gradlew spotlessCheck` vert. Rien de privé dans les fichiers changés, et pas de métadonnées dans les PNG. Rien
n'est codé dans l'application : seuls les tests de rendu (`src/test`), `tools/sortie/assemble.py`, les images et la
documentation changent.

**CI** : run 48343364974, commit f6dac54, vert en 32 min : style, Lint, tests, APK de debug et de release, puis le
contrôle sur émulateur (les deux APK lancés, sans plantage ni ANR, moteur natif aux commandes) ; aucune release
publiée (`.conception-privee`, étape « Publish the Android release » sautée). La session maître a contre-essayé
f6dac54 : conforme. Les commits qui suivent ne changent que du texte, en `[skip ci]` : l'introduction d'`index.html`
(« Après le premier et le second contre-essai… », c79d283, demandé à ce contre-essai), puis cette ligne.

## 19. Troisième et quatrième pages de choix (2026-12-12) : conception prête, choix reçus

**Depuis le § 18**, deux retouches de texte demandées par la session maître, en `[skip ci]` : « sous le résumé » dans la
question 17 et la légende de 7d (44e678a) ; les tailles de zone de la question 17 en Mo de 10⁶ octets, comme
l'application, 15, 12, 24 et 51 Mo au lieu de 14, 12, 23 et 49 (des Mio écrits Mo), dans `questions.md` et la
spécification (1359cf2).

**Les réponses**, transmises par la session maître, mot pour mot (en tête de `questions.md`). 3e page, « Demi-tour, même
chemin, veilleur (N4, A8, N8) » : « 16. le menu Position et la pastille : a, menu par-dessus la pastille » ; « 3 b.
durée d’un bloc dans la pastille : a, oui, c’est bon » ; « V. images refaites après le 9 décembre : a, oui, c’est bon ».
4e page : « Demi-tour 17. altitudes du demi-tour, hors réseau : a, cochée avec l’heure de demi-tour » ; et, pour la
session relief, sur la même ligne : « Soleil 10. les deux lignes « Altitudes » : a, deux lignes, chacune sa case » ;
« Soleil 11. les altitudes, « Cartes » repliée : a, le résumé nomme les altitudes ».

| Réponse | Ce qu'elle décide | Ce que j'ai changé |
|---|---|---|
| 16 A | Pendant « Aller vers », le menu Position passe par-dessus le bas de la pastille, comme aujourd'hui tout menu long (image 21a) | Rien à coder pour cela ; 21c non retenue. La tâche P41.8.2 perd sa branche B (`menuMaxHeight` pris sous la pastille, pour les cinq panneaux de la barre) ; spécification § 3.1 et § 4.3 |
| 3 b A | La durée de la pastille d'« Aller vers » reste d'un bloc (image 3b) | La tâche P41.6.5 telle qu'écrite ; les autres images où la durée se coupe ne sont pas refaites, la règle valant pour toutes les durées de la pastille (spécification § 2.6, § 10 de ce rapport) |
| V A | Les 13 images faites ou refaites après les choix du 2026-12-09 (§ 17) sont bonnes | 1d, 5a, 9a, 19, 20, 21a et 21b validées, avec les versions sombres de 1d, 5a, 21a et 21b (11 images) ; 21c et 21c-nuit, la réponse B de la question 16, non retenues |
| 17 A | La ligne « Altitudes (soleil, vue) » d'« Enregistrer une zone » est cochée d'office aussi quand « Heure de demi-tour » est allumée (image 7d) | 7e non retenue ; tâche P41.6.8 : la case cochée d'office avec l'alerte, après la tâche P41.4.6 de la session relief, qui pose la ligne ; spécification § 2.3 et § 5 |
| Soleil 10 a et 11 a (`p41-relief`) | La ligne est à part, sous « Altitudes (pour IGN Pentes) », avec sa case, et compte ce qu'elle ajoute, à 124 Kio la tuile ; « Cartes » repliée, le résumé nomme les altitudes et leur poids | Mes chiffres accordés avec ceux de la session relief (sa spécification § 9 et sa question 10, relues sur sa branche, 22204111) : pour la zone des images 7c à 7e, 62 tuiles et 7,9 Mo ajoutés (90 tuiles et 11,4 Mo quand « Altitudes (pour IGN Pentes) » est décochée), 607 tuiles et 22,6 Mo en tout (545 tuiles et 14,8 Mo sans la ligne), résumé « IGN Pentes (montagne), OpenTopoMap · 2 sur 2 · altitudes 12,4 Mo » ; dans `questions.md` (en tête et sous la question 17), les légendes de 7c, 7d et 7e, la spécification (§ 5) et le § 3 |

**Les images ne changent pas.** 7d et 7e restent comme elles sont, à la demande de la session maître : elles comptent la
ligne à part (90 tuiles et 11,4 Mo ; 635 tuiles et 22,3 Mo en tout) et leur résumé ne nomme que les cartes. Leurs
légendes le disent, et renvoient aux images 28 et 30 de la session relief, qui montrent la ligne telle qu'elle sera
codée. Rendus non relancés : les 61 images sont celles du § 18.

**Ce qui change, fichier par fichier :**

- `questions.md` : section « Vos réponses (3e et 4e pages de choix, 2026-12-12) » en tête, mot pour mot, avec ce qui en
  découle ; « Votre choix (2026-12-12) » sous les questions 16 et 17 ; sous les réponses du 2026-12-09, un point qui
  renvoie aux nouvelles ; l'introduction des deux questions nouvelles, et la phrase sur la durée (3b validée).
- `index.html` : étiquettes « Validée · V A » (1d, 5a, 9a, 21a, 21b), « Refaite, validée · V A » (19, 20),
  « Validée · 3 b A » (3b), « Retenu · 7 B, 16 A » (21a), « Retenu · 17 A » (7d), « Non retenu · 16 B » (21c) et
  « Non retenu · 17 B » (7e) ; plus aucune étiquette « Nouveau, à valider », « Refaite sur la carte » ni « recommandé »
  (leurs styles sont retirés) ; dans l'introduction, un paragraphe pour les réponses du 2026-12-12 ; la légende des
  étiquettes ; le tableau (16 et 17 répondues, lignes 3 b et V, en-tête « Votre choix (2026-12-09, sauf mention) ») ;
  les légendes de 3b, 7c, 7d, 7e, 21a et 21c.
- `docs/specs/sortie.md` : en-tête (choix du 2026-12-12, « Conception prête, choix reçus »), § 2.3 (la ligne cochée
  d'office avec l'alerte), § 2.6 (3b validée), § 3.1 (choix 16 A), § 4.3, § 5 (choix 17 A et la ligne accordée avec la
  session relief), § 6 (les aperçus validés).
- ce rapport : l'introduction, le § 1, le § 3 (tailles en Mo de 10⁶ octets, 62 tuiles ajoutées), le § 6 (P41.6.5,
  P41.6.8 et P41.8.2), le § 10 (le poids des tuiles d'altitude, que corrige la tâche P41.4.6 de la session relief), les
  tailles du § 15 et du § 16 (15, 12, 24 et 51 Mo au lieu de 14, 12, 23 et 49), et ce paragraphe.

**Vérifié** : les réponses citées dans `questions.md`, `index.html` et ce rapport sont, octet pour octet, celles des
messages de la session maître (apostrophes courbes comprises), et les chiffres de la ligne ceux de la spécification et
de la question 10 de la session relief (62 tuiles, 7,9 Mo ; 90 tuiles, 11,4 Mo ; 607 tuiles, 22,6 Mo ; 545 tuiles,
14,8 Mo ; 12,4 Mo) ; `index.html` : 44 figures et 61 images, chaque lien et chaque fichier présents, balises
équilibrées, plus d'étiquette ni de style d'une question ouverte, page regardée (introduction et tableau, 3b, 7d, 21a,
21c) ; les 61 images inchangées (sommes de contrôle du § 18) ; aucune ligne nouvelle de plus de 120 caractères ; rien de
privé dans les fichiers changés. Rien n'est codé dans l'application : seuls ces quatre fichiers changent.

**CI** : pas de run, seul du texte change, en `[skip ci]` ; le dernier run vert est le 48343364974 (f6dac54, § 18),
contre-essayé conforme par la session maître.

**Ce qui reste** : aucune question. Le code attend l'ordre de la session maître ; les tâches sont au § 6, dans l'ordre
de leurs dépendances (P41.6.8 après P41.4 et P41.4.6 de la session relief).

Conception prête, choix reçus

## 20. Code (2026-12-13) : les calculs de P41.6, P41.7 et P41.8, sans écran

Session de codage, branche `claude/charming-albattani-nkz5by` (partie de cette branche de conception, plage 0.4.700 à
0.4.799, ADR-190 à ADR-194 posés). Rien n'est publié (`.conception-privee`). Un commit par tâche.

**Ce qui marche** (tout dans `:core`, sauf mention) :

- **P41.6.1** (8f16543) : `PaceLearner` et `PaceModel`, l'allure de marche apprise (ADR-190 : médiane reprise en
  passes, sans quoi la vitesse de descente s'écartait de 2 % sur 25 %).
- **P41.6.2** (e1062a7) : `files/pace.json` (`PaceFile`, `PaceSelection` ; `PaceRepository` dans `:data`),
  `PaceController` dans `:app`, démarré au lancement : l'activité choisie au départ d'un enregistrement est notée
  dans le fichier (une trace ne la garde pas), l'allure est apprise de nouveau à la fin d'un enregistrement et quand la
  liste des traces reste 5 s sans changer (ADR-194). Les écrans ne la lisent pas encore (P41.6.5).
- **P41.6.3** (f4c9414) : `fr.toolmap.core.sun` posé ici avec l'interface de la spécification du relief (ADR-191 : à
  la fusion avec `p41-relief`, garder sa version), et `ReturnLimit`.
- **P41.6.4** (423c067) : `Turnaround` et `TurnaroundAlert`.
- **P41.7.1** (d0d993e) et **P41.7.3** (9c616b8) : `FollowRef.untilMillis`, `FollowLine`, `SpurCutter`,
  `AlertController.followBack` (ADR-193), sans entrée à l'écran (P41.7.2).
- **P41.8.1** (ed2f066) : trame `OUTING` (17), fusion des deux moitiés, gardée et rejouée par `MeshNode` (ADR-192).
- **P41.8.5** (79d7396) : `RescueScript`, le texte de l'image 25.

**Comment c'est vérifié** : `./gradlew check assembleDebug` vert (0.4.701) ; tests de la spécification § 6 :
`SunTest` (Chamonix le 8 décembre 2026 : coucher 16:48, fin du crépuscule 17:22), `ReturnLimitTest` (une crête à
l'ouest : 16:25, refait à la main), `TurnaroundTest` (13:00, « à 1,3 km, vers 1696 m » ; 12:50 et 12:40 avec les
marges ; 13:20 à la règle DIN, calcul 13:21 ; 13:20 au coucher, calcul 13:24 ; moins de 5 ms sur 2000 points),
`SpurCutterTest` (le crochet du Lac Vert sauté, lacets et boucle gardés), `FollowRefTest` (champ lu et écrit, ancien
JSON, filtrage, pas d'arrivée au départ du retour), `OutingWireTest` (247 octets avant scellement, mesuré),
`MeshNodeOutingTest`, `RescueScriptTest` (l'image 25 au caractère près, sans téléphone, sans dernière position),
`PaceRepositoryTest` (fichier absent ou abîmé : règle DIN ; 10 traces de 5000 points en 16,3 ms). Émulateur Firebase
dans le conteneur (`scripts/firebase-emulator-test.sh`) : une sortie gardée par le serveur est rendue au veilleur qui
arrive après le départ du randonneur, règles inchangées. Aucun envoi au vrai serveur de coordination.

**Ce qui reste** : les écrans, chacun selon son aperçu validé, avec la capture de l'émulateur à côté (P41.6.5 à
P41.6.7, P41.7.2, P41.8.2 à P41.8.4, P41.8.6) ; P41.6.8 attend P41.4 et P41.4.6 de la session relief ; P41.7.0 demande
un émulateur (session maître) ; le test du manifeste sans `CALL_PHONE` vient avec l'écran « Que faire » (P41.8.5).

Question non bloquante (pour l'écran « Que faire », P41.8.5) : le texte de l'image 25 dit « au parking des Granges, à
Chamonix », mais la spécification ne dit pas d'où vient ce nom de lieu. `RescueScript` le reçoit tout fait, et
la feuille « Confier ma sortie » (§ 4.3) n'a pas de ligne pour lui. Je recommande le nom du point de l'utilisateur
(waypoint) le plus proche du départ, à moins de 200 m, et sinon aucun nom : la phrase dit alors « de retour à 17:00 au
point de départ », suivie de ses coordonnées (le format prévu par la spécification pour le départ). Ni recherche en
ligne, ni champ de plus.

Code prêt pour l'essai : P41.6.1, P41.6.2, P41.6.3, P41.6.4, P41.7.1, P41.7.3, P41.8.1, P41.8.5 (e1062a7)

## 21. Outil d'essai des calculs (2026-12-13), à la demande de la session maître

La session maître a essayé e1062a7 (0.4.701) sur l'émulateur du poste : conforme, mais les calculs ne se voient nulle
part. Ajouté (80fabca, 0.4.702, APK de debug seulement, `BuildConfig.DEV_TOOLS`) :

```bash
adb shell dumpsys activity fr.toolmap/.MainActivity sortie relearn
```

(`relearn` facultatif : apprend de nouveau d'abord.) Lignes écrites : `sortie pace.json` (registre des activités),
`sortie pace <GROUPE>` (trois vitesses, « learned » ou « DIN », pauses, nombre de traces), puis, sur la trace à heures
la plus récente prise comme chemin à faire depuis maintenant (premier point au départ, dernier point pour objectif,
retour par le même chemin), `sortie limit` (coucher du soleil au départ, `fallback=NO_RELIEF` : le relief vient avec
P41.6.8) et `sortie turnaround din` / `sortie turnaround learned` (heure de demi-tour, arrondie et exacte, distance et
altitude du point de demi-tour, retour). Aucune coordonnée écrite.

**Vérifié** : `SortieDumpTest` (2 tests) ; `./gradlew check assembleDebug` vert ; CI 49115991420 verte, contrôle sur
émulateur compris.

**Pour l'essai** : enregistrer avec des positions simulées une trace de plus de 30 min de marche (sinon l'allure reste
celle de la règle DIN, « tracks=0 »), l'arrêter, puis lancer la commande : la ligne `pace HIKE` doit montrer des
vitesses « learned », et la ligne `turnaround learned` différer de `turnaround din`.

Code prêt pour l'essai : P41.6.1, P41.6.2, P41.6.3, P41.6.4, P41.7.1, P41.7.3, P41.8.1, P41.8.5, outil `dumpsys … sortie` (80fabca)

### 21 bis. Essai de la session maître sur 80fabca (2026-12-13)

Conforme, sans défaut (émulateur du poste, outil `dumpsys … sortie`) : sans trace, règle DIN partout ; deux traces
importées (allers-retours de 6 km, +500 m) : trace lente apprise à 362 m/h en montée et 747 m/h en descente pour 364
et 750 attendus par un calcul indépendant (0,5 % d'écart, critère : 2 %) ; trace rapide aux bornes (600 et 1000 m/h,
deux fois la règle DIN) ; temps recalculés à 1 ou 2 min près ; coucher 16:47, nuit 17:21 ; allure réapprise 5 s
après un import, revenue à la règle DIN après la suppression de la trace ; aucune coordonnée écrite.

Remarques, sans changement de code :
- Dans l'outil, l'objectif est le dernier point de la trace : sur un aller-retour enregistré, c'est le départ, et le
  « chemin à faire » couvre toute la boucle. C'est un essai : dans l'application, l'objectif sera celui d'« Aller
  vers » ou de la trace suivie (P41.6.5 et suivantes).
- Une trace importée ne reçoit pas d'activité (registered=0) : elle compte pour la randonnée si sa vitesse moyenne ne
  dépasse pas 7 km/h. C'est la règle d'ADR-194 (`PaceSelection`) ; le registre ne note que les traces enregistrées
  par ToolMap.

Reste à essayer : un enregistrement en direct avec une activité choisie, la médiane sur plusieurs traces, les autres
groupes, le relief (P41.6.8).

Code prêt pour l'essai : P41.6.1, P41.6.2, P41.6.3, P41.6.4, P41.7.1, P41.7.3, P41.8.1, P41.8.5, outil `dumpsys … sortie` (80fabca)

### 22. P41.6.5 codé : l'allure apprise dans tous les temps de marche (2026-12-13)

**Ce qui marche** : un seul temps de marche partout, celui de l'allure apprise sur vos traces de randonnée (le rythme
du jour compris pendant un enregistrement) : feuille de départ et pastille d'« Aller vers », résumé d'un itinéraire
dessiné, fiche d'une trace ou d'un itinéraire enregistré. Réglages ▸ Repères ▸ Aller vers un point gagne « Allure de
marche » sous « Profil » (« Apprise sur mes traces » ; Apprise · Règle DIN). Les durées de la pastille sont d'un bloc
(« 2 h 07 », « 1 min 40 » : espaces insécables), même à la police la plus grande d'Android.

**Vérifié** : `WalkTimeAgreementTest` (le même temps par « Aller vers », le résumé et la fiche d'une trace, appris et
DIN ; la règle DIN donne l'ancien calcul ; anciens réglages lus en « Apprise »), `GoToTest` ; rendus du vrai code à
côté des aperçus validés : `code/01d-apercu-code.png` (feuille de départ, 4 h 25 · arrivée 13:32),
`code/03b-apercu-code.png` (pastille, police 100 % et 200 % : « 2 h 07 » entier à la ligne),
`code/09c-apercu-code.png` (Réglages ▸ Repères) ; `./gradlew check assembleDebug` vert (0.4.703) ; CI 49123591594
(e668d145) verte, contrôle sur émulateur compris.

**Écarts et choix** :
- Le facteur du jour s'applique à tous les temps de marche, fiche d'une trace comprise (un seul temps pour une même
  ligne, choix 4 A).
- Le texte du repli DIN (« Règle DIN, pas encore assez de traces de randonnée ») n'a pas de place dans les aperçus de
  P41.6.5 : il se lit dans la ligne « Votre allure » de la feuille « Heure de demi-tour » (P41.6.7, image 7).
- L'arrivée dans la pastille du suivi (« Arrivée vers 16:20 ») vient avec la bande du suivi (P41.7.2).

**Pour l'essai** : avec au moins une trace de randonnée de plus de 30 min, « Aller vers » un waypoint : la feuille
de départ et la pastille donnent le même temps que `dumpsys … sortie` (ligne `turnaround learned`) ; Réglages ▸
Repères ▸ « Allure de marche » ▸ « Règle DIN » : les temps reviennent à ceux d'avant.

Code prêt pour l'essai : P41.6.5 (e668d145)

### 23. P41.6.6 codé : l'heure de demi-tour pendant « Aller vers » (2026-12-13)

**Ce qui marche** (« Heure de demi-tour » allumée dans Réglages ▸ Alertes, à pied par les chemins) :
- la bande au bas de la pastille d'« Aller vers » : « Demi-tour avant 13:00 · dernier soleil 16:06 », grise, ambre dans
  les 30 dernières minutes, rouge à l'heure (« Demi-tour maintenant ») ;
- à l'heure, le bandeau rose sous la pastille : « Il est 13:00 : faites demi-tour », « En revenant maintenant, au départ
  vers 16:05. », avec **Continuer** (plus de notification ; la bande dit alors « Par le sommet : au départ vers … ») et
  **Revenir par le même chemin** (suit la trace en cours à l'envers) ;
- les notifications, une par état, sur le canal des alertes, avec leurs boutons ;
- « · demi-tour 13:00 » dans la notification d'arrière-plan ;
- la ligne du retour dans la feuille de départ : « Aller et retour : au départ vers 17:00, après le dernier soleil
  (16:06). Demi-tour avant 13:00 pour rentrer au soleil. ».

Le calcul se refait à chaque nouveau chemin et au plus toutes les 30 s. Le départ est le premier point de
l'enregistrement, sinon la position au moment de partir.

**Vérifié** :
- tests `TurnaroundOutingTest`, `TurnaroundControllerTest` (coupée d'office, rien ne s'affiche ; allumée, la ligne puis
  la bande ; rien pour un autre profil que la marche) et `TurnaroundTextsTest` ;
- rendus du vrai code à côté des aperçus validés : `code/01c-apercu-code.png`, `code/03-apercu-code.png`,
  `code/05a-apercu-code.png` et `code/06-apercu-code.png` ;
- `./gradlew check assembleDebug` vert (0.4.704) ;
- CI 49126618044 (c12553ac) verte, contrôle sur émulateur compris.

**Écarts** :
- **« au départ » au lieu de « au parking »** : aucune source ne donne le nom du lieu de départ. Même question que pour
  le texte du 112 (§ 20). Recommandation : le waypoint le plus proche du départ à moins de 200 m (« au parking des
  Granges »), sinon « au départ ».
- « Quitter le sommet avant 14:15 » s'écrit aussi pour une cible qui n'est pas un sommet (« quitter le sommet » reste
  compréhensible ; « quitter <nom> » serait possible).
- Le titre de la notification trop tard est « Demi-tour maintenant ».

**Pour l'essai** : avec des positions simulées sur l'émulateur, c'est-à-dire un « Aller vers » à pied, « Heure de
demi-tour » allumée et l'horloge avancée, voir la bande changer de couleur, puis le bandeau et les notifications (essai
laissé à la session maître).

Question pour l'utilisateur : pour « au départ vers 16:05 », faut-il nommer le départ par le waypoint le plus proche à
moins de 200 m (« au parking des Granges »), et sinon garder « au départ » ? (recommandé : oui)

Code prêt pour l'essai : P41.6.6 (c12553ac)

### 24. P41.6.7 codé : la feuille « Heure de demi-tour » et Réglages ▸ Alertes (2026-12-13)

**Ce qui marche** :
- la feuille « Heure de demi-tour », ouverte par la bande de la pastille ou par « Détails » de la notification :
  - d'où vient l'heure ;
  - la frise des deux retours (par le même chemin, par le sommet), avec ses bornes selon l'heure, la nuit et les
    retours ; une seule barre pour un aller simple, « Demi-tour maintenant » quand il est trop tard ;
  - « Rentrer avant », « Marge », « Compter le retour », « Votre allure » ;
- dans Réglages ▸ Alertes, l'interrupteur « Heure de demi-tour » (coupé d'office) et, quand il est allumé, « Rentrer
  avant » : dernier soleil, nuit, ou « Heure choisie » ;
- les choix sont gardés, et la pastille en tient compte tout de suite.

**Vérifié** :
- tests `TurnaroundTextsTest` (en-tête, ligne de la limite, note sans altitudes) et `TurnaroundOutingTest` (d'anciens
  réglages se lisent avec l'interrupteur coupé) ;
- rendus du vrai code à côté des aperçus validés : `code/07-apercu-code.png`, `code/07b-apercu-code.png`,
  `code/09a-apercu-code.png` et `code/09-apercu-code.png` ;
- `./gradlew check assembleDebug` vert (0.4.705) ;
- CI 49129437880 (c82acd1d, qui contient 72234f63) verte, contrôle sur émulateur compris.

**Écarts** :
- **La fenêtre d'« Heure choisie » n'a pas d'aperçu** : c'est l'horloge standard de Material, sans changement.
  Recommandation : la garder.
- « au départ » au lieu de « au parking » : même question qu'au § 23.

Code prêt pour l'essai : P41.6.7 (72234f63)

### 25. P41.7.2 codé : « Revenir par le même chemin » dans le menu Position (2026-12-13)

**Ce qui marche** (pendant un enregistrement d'au moins 2 points et 50 m) :
- la ligne « Revenir par le même chemin » sous l'enregistreur du menu Position, avec le temps du retour (allure des
  temps de marche, montées et descentes échangées) ;
- la toucher suit la trace en cours, à l'envers et figée, avec la pastille « Retour au départ » (sans « Sens
  inverse ») ; si un autre suivi était en cours, il est remplacé, et le message le dit ;
- heure de demi-tour allumée, la bande en bas de la pastille dit « Au départ vers 16:05 · dernier soleil 16:06 » et ouvre
  la feuille « Heure de demi-tour » ; le calcul repart de ce qui reste de la trace.

**Vérifié** :
- `TurnaroundControllerTest` : la bande du retour est absente sans le réglage ; l'heure d'arrivée est juste au point de
  départ puis à mi-chemin ; rien ne s'affiche pour un suivi ordinaire ;
- rendus du vrai code à côté des aperçus validés : `code/11-apercu-code.png` et `code/14-apercu-code.png` ;
- `./gradlew check assembleDebug` vert (0.4.706) ;
- CI 49129437880 (c82acd1d) verte, contrôle sur émulateur compris.

**Écarts** :
- « Au départ » au lieu de « Au parking » : même question qu'au § 23.
- L'heure d'arrivée dans la pastille d'un suivi ordinaire, annoncée au § 22, n'est pas faite : seul le retour la
  montre, par la bande. Recommandation : la laisser au retour.

**Pour l'essai** : sur l'émulateur, avec des positions simulées, enregistrer un peu plus de 50 m, puis appuyer sur la
pastille de position ▸ « Revenir par le même chemin » (essai laissé à la session maître).

Code prêt pour l'essai : P41.7.2 (c82acd1d)

### 26. P41.8.2 codé : « Confier ma sortie » dans le menu Position (2026-12-13)

**Ce qui marche** (dans un groupe d'au moins deux membres) :
- la ligne **Confier ma sortie** sous « Partage de position » du menu Position (image 17) ;
- elle ouvre la feuille « Confier ma sortie » (images 19 et 20) :
  - le veilleur, avec « Changer » ;
  - l'heure de retour, proposée d'après « Aller vers » et votre allure, au quart d'heure, avec « avant la nuit (17:22) », ou en ambre « après la nuit » ;
  - la marge (15 min, 30 min, 1 h, 2 h) ;
  - l'itinéraire, avec une petite image du chemin et sa description ;
  - les informations pour les secours, gardées pour les sorties suivantes ;
  - « Ma position pendant la sortie » et « Si … ne réagit pas » ;
  - le bouton « Confier à … », toujours visible en bas ;
- une fois la sortie confiée, la ligne devient « Ma sortie · retour prévu 17:00 » (image 21a), avec l'état :
  - en attente ;
  - confiée, alarme à … ;
  - pas encore reçu (après « Changer l'heure ») ;
  - pas de réponse au bout de 2 min en ligne ;
  - en ambre, le refus du veilleur ;
- sa feuille « Ma sortie » (image 21b) : **Terminer la sortie**, **Changer l'heure**, ⋮ **Annuler la sortie** ; après un refus, **Choisir un autre veilleur** ;
- la sortie est gardée d'un lancement à l'autre (`ShareStore`).

**Vérifié** :
- tests `OutingPlanTest` (heure au quart d'heure, nuit, champs pour les secours, état de la ligne) et `OutingControllerTest` (faux groupe : proposition, envoi, fin, changement d'heure, refus ; rien ne part vers le serveur) ;
- rendus du vrai code à côté des aperçus validés : `code/17-apercu-code.png`, `code/19-apercu-code.png`, `code/20-apercu-code.png`, `code/21a-apercu-code.png` et `code/21b-apercu-code.png` ;
- `./gradlew check assembleDebug` vert (0.4.707) ;
- CI 49133444479 (165dcaa0, qui contient a7a5dbdf) verte, contrôle sur émulateur compris.

**Écarts** :
- **La petite image de l'itinéraire n'a pas de fond de carte** : le trait seul, sur le fond de la feuille. Dessiner la carte demanderait une carte de plus dans la feuille. Recommandation : garder le trait seul.
- **Sans « Aller vers », 4 h sont proposées** (l'aperçu ne montre que le cas avec « Aller vers »). Recommandation : garder.
- **« Changer » le veilleur ouvre une petite liste** des membres sous la ligne, qui n'a pas d'aperçu. Recommandation : la garder.
- La trace suivie n'est pas encore envoyée comme itinéraire : seule la cible d'« Aller vers » part.
- La phrase sur la vie privée (§ 4.8 de la spec : « les membres du groupe peuvent lire la sortie ») n'est pas dans la feuille. Recommandation : l'ajouter sous « Si … ne réagit pas » ; je le ferai après accord.

Question pour l'utilisateur : faut-il ajouter sous « Si … ne réagit pas », dans la feuille « Confier ma sortie », la phrase « Les membres du groupe peuvent lire cette sortie » ? (recommandé : oui)

Code prêt pour l'essai : P41.8.2, ligne et feuilles (a7a5dbdf)

### 27. P41.8.2, suite : notification d'arrière-plan et rappels de la sortie (2026-12-13)

**Ce qui marche** (sur le téléphone du randonneur, sans réseau) :
- la notification « ToolMap est actif en arrière-plan » gagne « Sortie confiée · retour 17:00 », avec le bouton **Terminer la sortie** ;
- à l'heure de retour, « Il est 17:00 : la sortie est-elle terminée ? », avec **Terminer la sortie** et **+1 h** (la nouvelle heure part au veilleur) ;
- « De nouveau au départ : terminer la sortie ? » quand on revient à moins de 200 m du départ après s'en être éloigné de plus de 1 km, ou quand on arrête l'enregistrement près du départ ;
- le téléphone ne termine jamais la sortie tout seul (choix 12 A).

**Vérifié** :
- tests `OutingPlanTest` (retour au départ, une seule fois) et `OutingControllerTest` (faux notificateur : ligne, alarme, rappels, « +1 h ») ;
- `./gradlew check assembleDebug` vert (0.4.708) ;
- CI 49133444479 (165dcaa0) verte, contrôle sur émulateur compris.

**Écarts** :
- L'alarme de l'heure de retour est approchée (pas d'autorisation d'alarme exacte chez le randonneur) : la question peut venir quelques minutes en retard.
- Les deux notifications de rappel n'ont pas d'aperçu dessiné : leurs textes sont ceux de la spec (§ 4.3).

**Pour l'essai** : sur l'émulateur, confier une sortie dont l'heure de retour est dans 2 minutes, puis attendre la question (essai laissé à la session maître).

Code prêt pour l'essai : P41.8.2, notification et rappels (165dcaa0)


### 28. P41.8.3 codé : chez le veilleur, l'alarme réglée dès la réception (2026-12-13)

**Ce qui marche** :
- dès que la sortie arrive chez le veilleur, son téléphone règle l'alarme à l'heure de retour plus la marge, sans que le veilleur ouvre quoi que ce soit (`setAlarmClock`), et répond « alarme réglée pour 17:30 » au randonneur ;
- la notification « Pixel 7 vous confie sa sortie », « Retour prévu 17:00. Sans nouvelles à 17:30, ce téléphone sonnera. » (image 22b), sur le canal « Veille des sorties » ; la toucher ouvre l'écran du partage ;
- dans l'écran du partage, sous « Envoyer une alerte au groupe », le bloc « Vous veillez sur Pixel 7 » (image 22), avec **Sortie terminée**, **Voir sur la carte** et ⋮ **Je ne peux pas** ;
- « Je ne peux pas » demande d'abord confirmation (« Prévenir Pixel 7 que vous ne pouvez pas veiller ? ») :
  - ensuite le bloc dit, en ambre, « Refus envoyé · votre alarme reste réglée tant que Pixel 7 ne l'a pas reçu » ;
  - le téléphone du randonneur répond au refus, puis l'alarme et le bloc disparaissent ;
  - chez le randonneur : la ligne « Ma sortie » passe en ambre, avec la notification « Galaxy A54 ne peut pas veiller sur votre sortie » ;
- une nouvelle heure de retour déplace l'alarme ;
- à l'heure de retour, la notification « Pixel 7 devait être de retour à 17:00 · alarme à 17:30 » ;
- l'alarme est réglée de nouveau après un redémarrage, une mise à jour de ToolMap, ou un changement d'heure ou de fuseau. Une échéance passée téléphone éteint sonne au démarrage, une seule fois ;
- sans « Alarmes et rappels » (Android 14 et plus), l'alarme est approchée et le randonneur le voit ; la notification du veilleur le dit et ouvre ce réglage.

**Vérifié** :
- tests :
  - `WatchPlanTest` ;
  - `WatchControllerTest` (faux groupe et fausse plateforme : rien ne part vers le serveur) ;
  - `OutingAlarmTest` (Robolectric, `ShadowAlarmManager` : alarme exacte à l'heure de retour plus la marge, réglée de nouveau sans doublon, alarme approchée sans l'autorisation, mémoire gardée entre deux lancements) ;
  - `OutingControllerTest` (refus reçu, puis répondu) ;
- rendu du vrai code à côté de l'aperçu validé : `code/22-apercu-code.png` ;
- `./gradlew check assembleDebug` vert (0.4.709) ;
- CI 49137202952 (b2775b29) verte, contrôle sur émulateur compris.

**Écarts** :
- **Une alarme approchée se dit dans le bloc** (« Alarme approchée sur ce téléphone (quelques minutes de retard possibles) ») et dans la notification de réception (« Alarme approchée : touchez pour autoriser les alarmes exactes. »). Ni l'une ni l'autre n'a d'aperçu. Recommandation : garder.
- La confirmation avant de quitter le groupe pendant une veille (§ 4.6 de la spec) n'est pas faite.

**Pour l'essai** : sur deux émulateurs du même groupe, confier une sortie de l'un à l'autre, avec un retour dans 3 min et une marge de 15 min. Voir chez le veilleur la notification, le bloc, puis le réveil dans la barre d'état. Ensuite, redémarrer le veilleur et vérifier que l'alarme est toujours réglée (essai laissé à la session maître).

Code prêt pour l'essai : P41.8.3 (b2775b29)

### 29. P41.8.4 codé : l'alarme du veilleur sonne, plein écran (2026-12-13)

**Ce qui marche** :
- à l'heure de retour plus la marge, sans « Je suis rentré » reçu, le téléphone du veilleur sonne : son d'alarme (canal « Alarme des sorties », usage alarme, vibration, passe le mode « Ne pas déranger » quand Android le permet), répété tant que personne n'y touche ;
- écran verrouillé, l'écran d'alarme s'ouvre en plein écran (image 23) : « Pixel 7 n'est pas rentré », « Retour prévu 17:00 », la dernière position reçue et son âge, puis **Je m'en occupe** et **Reporter 30 min** ;
- téléphone déverrouillé, la notification porte les mêmes boutons, plus **Sortie terminée** ;
- « Je m'en occupe » coupe la sonnerie, dit au randonneur et aux autres que quelqu'un s'en occupe (état « s'en occupe »), et ouvre « Que faire » ;
- « Reporter 30 min » coupe la sonnerie et la refait sonner 30 min plus tard ; rien n'est envoyé ;
- « Sortie terminée », chez le randonneur ou chez le veilleur, coupe la sonnerie partout ;
- sans l'autorisation du plein écran (Android 14 et plus), la notification sonne quand même, sans ouvrir l'écran.

**Vérifié** :
- tests : `WatchControllerTest` (sonne une fois à l'échéance, « Je m'en occupe », reporté) ; `OutingAlarmTest` (Robolectric : canal d'alarme, notification insistante avec ses actions, plein écran seulement s'il est permis) ;
- rendu du vrai code à côté de l'aperçu validé : `code/23-apercu-code.png` ;
- `./gradlew check assembleDebug` vert (0.4.711) ; CI : § 31.

**Écarts** :
- La carte de la dernière position, sur l'écran d'alarme, n'a pas de fond de carte : un point et l'itinéraire seulement. Recommandation : garder pour cette étape ; un fond de carte demanderait MapLibre dans un écran qui s'ouvre verrouillé.
- Le mode silencieux et « Ne pas déranger » se vérifient sur un vrai téléphone : l'émulateur ne dit pas si le son passe.

**Pour l'essai** : sur deux émulateurs, confier une sortie de 3 min avec 15 min de marge, verrouiller le veilleur et attendre l'alarme. Puis « Reporter 30 min », et « Je m'en occupe » à la sonnerie suivante.

### 30. P41.8.5 codé : l'écran « Que faire » (2026-12-13)

**Ce qui marche** :
- après « Je m'en occupe », l'écran « Que faire » (image 25) : la dernière position reçue (âge, précision, altitude, batterie), « Prévu : … », une petite image de l'itinéraire, du départ et de la dernière position ;
- « Appeler le 112 » et « Appeler Pixel 7 » ouvrent le composeur avec le numéro : ToolMap n'appelle personne lui-même, et ne demande ni `CALL_PHONE` ni l'accès aux contacts ;
- « Quoi dire au 112 » : le texte de `RescueScript` rempli avec ce que le téléphone a reçu, et **Copier**.

**Vérifié** :
- tests : `WhatToDoTest` (3, Robolectric : textes avec et sans position ni numéro ; le manifeste ne demande ni `CALL_PHONE`, ni contacts, ni `USE_EXACT_ALARM`) ;
- rendu du vrai code à côté de l'aperçu validé : `code/25-apercu-code.png` ;
- `./gradlew check assembleDebug` vert (0.4.712) ; CI : § 31.

**Écarts** :
- Pas de fond de carte dans la petite image (même raison qu'au § 29).
- Le nom de la cible (« la Pointe de la Combe ») ne voyage pas dans la sortie : le texte dit « le point 45.92370, 6.86940 ». Le départ s'écrit aussi en coordonnées (question « au départ » ou « au parking » du § 23).

### 31. P41.8.6 codé : les autres membres sonnent 15 min après, position toutes les 5 min (2026-12-13)

**Ce qui marche** :
- quand « Si Galaxy A54 ne réagit pas » est allumé dans la feuille (image 20), les autres membres du groupe voient la sortie et leur téléphone sonne 15 min après celui du veilleur, avec le même écran d'alarme ;
- « Je m'en occupe » ou « Sortie terminée » reçu avant annule leur alarme ; « Reporter 30 min » chez le veilleur la repousse d'autant ; elle est retenue après un redémarrage ;
- quand « Ma position pendant la sortie » est allumé (choix 9 A), le téléphone du randonneur envoie sa position au groupe toutes les 5 min pendant la sortie, même si « Partager ma position » est coupé ; allumer le partage reprend son propre rythme ; la fin de la sortie arrête l'envoi.

**Vérifié** :
- tests : `WatchControllerTest` (les autres sonnent 15 min après ; pas après « Je m'en occupe » ; reporté) ; `OutingControllerTest` (position allumée au départ, éteinte à la fin) ; `ShareControllerTest` (un point toutes les 5 min partage coupé, rien après la fin) ;
- `./gradlew check assembleDebug` vert (0.4.713) ;
- CI 49140559456 (af24ed02) verte, contrôle sur émulateur compris (elle couvre P41.8.4, P41.8.5 et P41.8.6).

**Écarts** :
- **Un membre qui touche « Je m'en occupe »** écrit l'état « s'en occupe » à la place du veilleur (la trame n'a qu'une moitié pour la veille). Le randonneur voit « Galaxy A54 s'en occupe » même si c'est un autre membre. Recommandation : garder pour cette étape, et ajouter le nom de qui s'en occupe dans une prochaine version de la trame.
- **Après un redémarrage du processus en arrière-plan** (Android a fermé ToolMap), Android ne rend pas au service le droit de position en arrière-plan : la position reprend à la prochaine ouverture de ToolMap. Le veilleur voit l'âge de la dernière position.
- `MeshNodeOutingTest`, prévu au rapport § 6, est remplacé par `WatchControllerTest` et `ShareControllerTest`, qui passent par le même chemin.

**Pour l'essai** : sur trois émulateurs du même groupe, confier une sortie avec « Si Galaxy A54 ne réagit pas » allumé, laisser sonner le veilleur sans toucher, et vérifier que le troisième sonne 15 min plus tard. Partage coupé chez le randonneur, vérifier qu'un point arrive chez le veilleur toutes les 5 min (essai laissé à la session maître).

Code prêt pour l'essai : P41.8.4 (0ed92220), P41.8.5 (b1c20c75), P41.8.6 (af24ed02)

### 32. Essai du veilleur sur les téléphones : points à vérifier (2026-12-13)

À la demande de la session maître, l'utilisateur a choisi le 2026-12-13 d'essayer le veilleur (P41.8.3 à P41.8.6) sur ses téléphones, et non sur deux émulateurs. Voici la liste à reprendre dans la recette du téléphone. Pour l'essai, prendre l'APK de debug du run 49140559456 ou plus récent (0.4.713 et suite), le même sur chaque téléphone.

**Ce qu'il faut** :
- **R** (randonneur) et **V** (veilleur), deux téléphones du même groupe de partage, tous deux en ligne ;
- pour l'étape 8 (relance des autres membres) seulement, un troisième téléphone **M** du même groupe. Avec deux téléphones, cette étape ne peut pas s'essayer : le randonneur et le veilleur ne sonnent jamais en « autre membre ».

**Réglages avant l'essai** :
1. Sur V, Android 14 et plus : Paramètres ▸ Applications ▸ ToolMap ▸ « Alarmes et rappels » **autorisé**. Sans ce droit, l'alarme est seulement approchée : le bloc et la notification de réception le disent, et l'étape 3 vérifie ce texte.
2. Sur V (et M), Android 14 et plus : « Notifications en plein écran » **autorisé** pour ToolMap. Sans ce droit, l'alarme sonne quand même, mais sans ouvrir l'écran d'alarme.
3. Notifications de ToolMap autorisées sur les trois téléphones, canaux « Veille des sorties » et « Alarme des sorties » laissés actifs.
4. Économiseur de batterie : faire l'essai une fois sans, puis une fois avec sur R (la position toutes les 5 min peut alors partir en retard, rien ne change chez V).
5. Sur R, « Partager ma position » **coupé**, pour vérifier que la position part quand même pendant la sortie.

**Durées courtes** : dans la feuille, retour prévu dans 3 min (heure choisie à la minute, au moins une minute plus tard que l'heure actuelle, sinon elle passe au lendemain), marge **15 min**, la plus courte. L'alarme de V sonne donc environ 18 min après l'envoi ; celle de M environ 33 min après.

**Étapes et ce qui doit se voir** (heures pour un envoi à 14:00, retour 14:03, alarme 14:18) :

1. **Confier** : sur R, Position ▸ « Confier ma sortie ». La feuille montre V comme veilleur, « Retour prévu Aujourd'hui à 14:03 », « Marge avant l'alarme » 15 min, « Son téléphone sonnera à 14:18. », et les interrupteurs « Ma position pendant la sortie » et « Si V ne réagit pas » allumés. Toucher « Confier à V ».
2. **Chez R** : la ligne « Ma sortie · retour prévu 14:03 » du menu Position dit d'abord « Envoyée · en attente de son téléphone », puis quelques secondes après « Confiée à V · alarme à 14:18 ». Une notification de fond « Sortie confiée · retour 14:03 » reste affichée. Après 2 min sans réponse, la ligne dit « Son téléphone ne répond pas : version de ToolMap trop ancienne ? » : c'est un défaut à signaler si V est bien en ligne avec la même version.
3. **Chez V, sans rien ouvrir** : la notification « R vous confie sa sortie », « Retour prévu 14:03. Sans nouvelles à 14:18, ce téléphone sonnera. » ; l'icône du réveil apparaît dans la barre d'état (alarme exacte). La toucher ouvre l'écran du partage : sous « Envoyer une alerte au groupe », le bloc « Vous veillez sur R », « Retour prévu 14:03 · alarme à 14:18 », « Alarme réglée sur ce téléphone », avec « Sortie terminée », « Voir sur la carte » et ⋮.
4. **Position toutes les 5 min** : dans le bloc de V, « Dernière position reçue à … » change environ toutes les 5 min, le partage de R restant coupé. « Voir sur la carte » montre R. Sur M, la sortie se voit aussi.
5. **Heure de retour** (14:03) : sur R, la notification « Il est 14:03 : la sortie est-elle terminée ? » ; sur V, « R devait être de retour à 14:03 · alarme à 14:18 ». Ne rien toucher.
6. **Alarme** (14:18), V **verrouillé** : l'écran s'allume et l'écran d'alarme s'ouvre en plein écran, son d'alarme répété et vibration : « R n'est pas de retour », « Retour prévu à 14:03 (marge 15 min). », « Dernière position reçue à …, à … du départ. », boutons « Je m'en occupe » et « Reporter 30 min ». À refaire V **déverrouillé** : une notification qui sonne sans s'arrêter, avec « Je m'en occupe » et « Sortie terminée ». À refaire en mode silencieux puis en « Ne pas déranger » : noter si le son passe (point laissé ouvert au rapport § 29).
7. **« Reporter 30 min »** : la sonnerie s'arrête et revient 30 min plus tard. R ne voit rien changer.
8. **Relance des autres membres** (avec M, sans toucher l'alarme de V) : 15 min après l'alarme de V (14:33), M sonne avec le même écran. À refaire en touchant « Je m'en occupe » sur V avant 14:33 : M ne doit **pas** sonner. Si V a reporté de 30 min, M sonne 15 min après la nouvelle heure.
9. **« Je m'en occupe »** : la sonnerie s'arrête sur V (et sur M s'il sonnait) ; l'écran « Que faire » s'ouvre : dernière position reçue avec son âge, précision, altitude et batterie ; « Prévu : … » ; la petite image de l'itinéraire, du départ et de la dernière position (sans fond de carte, rapport § 30) ; « Appeler le 112 » et « Appeler R » ouvrent le composeur avec le numéro **sans appeler** ; « Quoi dire au 112 » avec « Copier » (coller le texte ailleurs pour vérifier). **Ne jamais appeler réellement le 112 pendant l'essai.**
10. **Fin de la sortie** : sur R, « Terminer la sortie ». Chez V, le bloc disparaît, l'alarme et une sonnerie en cours s'arrêtent ; chez M aussi. L'icône du réveil disparaît de la barre d'état de V. Sur R, la notification de fond disparaît et la position ne part plus (partage toujours coupé).

**Variantes à faire une fois** :
- **« Je ne peux pas »** sur V (⋮ du bloc) : confirmation « Prévenir R que vous ne pouvez pas veiller ? », puis le bloc dit en ambre « Refus envoyé · votre alarme reste réglée tant que R ne l'a pas reçu », puis disparaît. Sur R, la notification « V ne peut pas veiller sur votre sortie » et la ligne en ambre « V ne peut pas veiller : choisir un autre veilleur ».
- **« Changer l'heure »** sur R pendant la sortie : chez V, l'heure du bloc et le réveil de la barre d'état suivent la nouvelle heure.
- **Redémarrage de V** pendant la sortie (avant l'alarme) : l'alarme est toujours réglée après le démarrage, sans ouvrir ToolMap. V éteint au moment de l'alarme : elle sonne une seule fois au démarrage.
- **R hors réseau** (mode avion) au moment de l'alarme : V sonne quand même, à l'heure (l'alarme ne dépend pas du réseau).
- **Point connu** (rapport § 31) : si Android ferme ToolMap en arrière-plan sur R, la position toutes les 5 min ne reprend qu'à la réouverture de ToolMap. Le noter si l'âge de la dernière position dépasse nettement 5 min chez V.

À relever pour chaque étape : ce qui s'est vu, l'heure, et une capture en cas d'écart. Retirer des captures les positions réelles et les métadonnées avant de les mettre dans le dépôt.

### 33. Réponses du 2026-12-14 appliquées : départ nommé, phrase sur la vie privée, écarts gardés (2026-12-14)

Réponses de l'utilisateur à la 7e page de choix, transmises par la session maître le 2026-12-14 :
- **Demi-tour 18. Nom du lieu de départ : a, waypoint proche.**
- **Demi-tour 19. Phrase sur la vie privée : a, oui.**
- **Demi-tour 20. Les trois écarts de « Confier ma sortie » : a, garder les trois.** Ce sont la petite image sans fond de carte, les 4 h proposées sans « Aller vers » et la petite liste de « Changer » (§ 26). Ils restent tels quels.

**Ce qui marche** :
- **Départ nommé (18)** : le waypoint de l'utilisateur le plus proche du départ, à 200 m au plus, nomme le départ. Sans waypoint à cette distance, rien ne change (« au départ »). Il n'y a pas de recherche en ligne.
  - Heure de demi-tour : « À « Parking des Granges » vers 16:05 · dernier soleil 16:06 », « En revenant maintenant, à « Parking des Granges » vers 16:05. », de même dans la feuille de départ, les notifications, la tête de la feuille « Heure de demi-tour » et la bande du retour (P41.7.2).
  - Sortie confiée : le nom part avec la sortie (nouveau champ de la trame `OUTING`, 60 octets au plus, spec § 4.5). Chez le veilleur, l'alarme dit « Dernière position reçue à 16:42, à 740 m de « Parking des Granges ». ». Le texte du 112 dit « Elle devait être de retour à 17:00 à « Parking des Granges ». », puis toujours « Son point de départ : » et ses coordonnées.
- **Vie privée (19)** : « Les membres du groupe peuvent lire cette sortie. » sous « Si Galaxy A54 ne réagit pas », dans la feuille « Confier ma sortie » (rendu à côté de l'aperçu 20 : `code/20-apercu-code.png`).

**Vérifié** :
- tests : `StartPlaceTest` (le plus proche à 200 m au plus, rien au-delà, nom coupé à 60 caractères), `OutingWireTest` (268 octets pour l'exemple, nom compris), `RescueScriptTest` (départ nommé, coordonnées gardées), `TurnaroundTextsTest` (départ nommé, rien sans nom), `OutingControllerTest` (le nom part avec la sortie) ;
- `./gradlew check assembleDebug` vert (0.4.714) ;
- CI 49293548320 (661964d1) verte, contrôle sur émulateur compris.

**Écarts** :
- **Le nom s'écrit entre guillemets** (« à « Parking des Granges » ») et non avec son article (« au parking des Granges ») : l'article dépend du nom (« au », « à la », « aux »…) et ToolMap ne peut pas le deviner pour un nom choisi par l'utilisateur. Recommandation : garder les guillemets.
- **Le texte du 112 garde les coordonnées du départ** même quand il est nommé : un nom de waypoint de l'utilisateur (« Voiture », « P1 ») peut ne rien dire aux secours. Recommandation : garder.
- La petite courbe de la feuille « Heure de demi-tour » garde « au départ 16:05 », faute de place.

Code prêt pour l'essai : départ nommé et phrase sur la vie privée (661964d1)

### 34. Numéros de notification et « Nouveautés » (2026-12-14)

Demandes de la session maître du 2026-12-14, après la version d'essai 0.4.1200 qui réunit les neuf branches P41.

**1. Numéros de notification.** Avant, l'heure de demi-tour (4302) avait le même numéro que la baisse de pression du baromètre. Les notifications de P41 « sortie » ont maintenant la plage **41600 à 41699**, qu'aucune autre fonction ne prend :

| Notification | Avant | Maintenant |
|---|---|---|
| Heure de demi-tour (`AndroidAlertNotifier.TURNAROUND_ID`) | 4302 | **41601** |
| Ma sortie : rappels, refus du veilleur (`AndroidAlertNotifier.OUTING_ID`) | 4303 | **41602** |
| Veilleur : sortie reçue (`AndroidWatchPlatform.RECEIVED_ID`) | 4310 | **41610** |
| Veilleur : heure de retour passée (`RETURN_ID`) | 4311 | **41611** |
| Veilleur : alarme (`RING_ID`) | 4312 | **41612** |

Les notifications du veilleur portent aussi une étiquette par sortie (`outing-<id>`). La notification de fond « Sortie confiée · retour … » passe par celle de ToolMap (`BackgroundNotification`, 4100), comme l'enregistrement : elle n'a pas de numéro à elle.

**2. Mode nuit rouge.** J'attends les écarts relevés sur l'émulateur par la session maître.

**3. « Nouveautés »** : lignes proposées, au format de `docs/specs/app-update.md` § 3.5 (branche `claude/eager-fermi-sh7zkz`). Le fichier `nouveautes.md` n'est pas créé sur cette branche.

```markdown
## 2026-12-14
- 🚶 Les temps de marche suivent votre allure, apprise de vos traces
- ⏰ Heure de demi-tour avec « Aller vers » : à activer dans Alertes
- 🔙 « Revenir par le même chemin » dans le menu Position
- 👥 « Confier ma sortie » : un membre est alerté si vous ne rentrez pas
```

Choix des émojis :
- 🚶 traces, liste fermée : l'allure est apprise des traces enregistrées ;
- 👥 groupes, liste fermée : la sortie se confie à un membre du groupe ;
- ⏰ et 🔙 : sujets hors de la liste, l'émoji montre ce qui change.

Les quatre émojis sont d'Emoji 1.0 ou plus anciens. Chaque texte fait 70 caractères au plus, sans ponctuation finale.

L'heure de demi-tour est coupée d'office (choix 14 B) : d'où « à activer dans Alertes », c'est-à-dire Réglages ▸ Alertes.

**Vérifié** :
- `./gradlew check assembleDebug` vert (0.4.715) ;
- CI 49326570508 (4c05423c, qui contient 2cc41a74 ; le run de 2cc41a74 a été annulé par le push suivant) verte, contrôle sur émulateur compris.

Code prêt pour l'essai : numéros de notification 41601 à 41612 (2cc41a74)

### 35. Après l'essai de 661964d1 sur l'émulateur : « trop tard », note sans altitudes, bande du retour (2026-12-14)

La session maître a essayé 661964d1 (0.4.714) sur l'émulateur du PC.
- **Conforme** : le départ nommé à 74 m du waypoint, « au départ » partout à 387 m de tout waypoint, et la non-régression.
- **Relevé** : deux défauts et un écart.

**1. « Trop tard » qui se contredisait (corrigé).**
- **Le défaut** : au moment où l'état passait à « trop tard », l'arrivée tombait dans la minute de la limite. La notification, envoyée une seule fois, disait « … vers 16:10, après 16:10. ». L'heure s'écrit sans les secondes.
- **Correction** :
  - une arrivée dite en retard qui tombe dans la minute de la limite (ou de la nuit, pour « de nuit ») s'écrit à la minute suivante : « vers 16:11, après 16:10 » ;
  - cela vaut pour la bande, la feuille de départ, la notification et le bandeau « trop tard », et la tête de la feuille ;
  - une arrivée plus tardive garde son heure ; les textes validés ne changent pas.
- **Pourquoi l'affichage et pas l'état** : j'ai arrondi l'affichage plutôt que de retarder l'état d'une minute. L'état reste juste à la seconde, et la notification part à temps.
- **Test** : `TurnaroundTextsTest`, cas « trop tard » 20 s après la limite, qui lit 16:07 et non 16:06.

**2. Bande du retour sur deux lignes avec un nom long (non codé, choix à faire).**
- « À « Parking des Granges » vers 16:12 · coucher 16:47 » ne tient pas sur une ligne ; l'aperçu 14 en tient une.
- Variantes rendues avec le vrai code, à côté de l'aperçu 14 : `code/14-variantes-bande.png`.

| Variante | Bande | Pour | Contre |
|---|---|---|---|
| A | actuel : le texte passe à la ligne où il peut, « 16:47 » seul en bas | rien à changer | coupure au hasard, l'heure de la limite séparée de son mot |
| B | nom raccourci par « … » pour tenir sur une ligne : « À « Parking des… » vers 16:12 · coucher 16:47 » | une ligne, comme l'aperçu | le nom tronqué ; la coupe dépend de la largeur de l'écran et de la taille du texte |
| C | coupure avant « · » : « À « Parking des Granges » vers 16:12 » puis « coucher 16:47 » | nom entier, deux morceaux qui se lisent chacun ; tient avec un grand texte | deux lignes, la bande plus haute que dans l'aperçu |
| D | « Au départ vers 16:12 · coucher 16:47 » dans la bande seulement ; le nom reste dans la feuille, le bandeau et les notifications | une ligne, comme l'aperçu | le nom manque là où l'on regarde le plus |

Recommandation : **C**. Elle garde le nom entier et coupe à un endroit qui a du sens. Elle tient aussi avec la plus grande taille de texte, où même B passerait sur deux lignes. La coupure ne se ferait que si le texte ne tient pas sur une ligne : sans nom, la bande reste celle de l'aperçu 14.

**3. « départ » qui restait.**
- **Note sans altitudes (corrigée)** : l'aperçu 07b et la spec disent « Sans les altitudes autour du parking ». La note passe maintenant par le nom du départ : « Sans les altitudes autour de « Parking des Granges », … ». Sans waypoint, elle reste « autour du départ ».
- **Laissés tels quels** : ce sont des titres qui disent où va le suivi, pas un lieu.
  - « Retour au départ » (titre de la pastille) : l'aperçu 14, validé, l'écrit ainsi ;
  - « Vers le départ · 116 m · 2 min » (menu Position) : l'image 11, validée, l'écrit ainsi.
- **Relu dans les aperçus validés** : chaque « au parking » d'une heure de retour (images 1b, 1c, 3 à 7b, 14 à 14b) passe par le nom, et rien d'autre.

**Vérifié** :
- `./gradlew check assembleDebug` vert (0.4.716) ;
- CI 49326570508 (4c05423c) verte, contrôle sur émulateur compris.

Question pour l'utilisateur : la bande du retour, quand le nom du départ la fait passer sur deux lignes : A (laisser couper), B (nom raccourci par « … »), C (coupure avant « · », recommandé) ou D (« Au départ » dans la bande seulement) ?

Code prêt pour l'essai : « trop tard » et note sans altitudes (4c05423c)

### 36. Frise de la feuille « Heure de demi-tour » quand on part de nuit : variantes (2026-12-14)

**Le défaut**, relevé par la session maître dans la version d'essai 0.4.1201 (cette branche à 661964d1) :
- quand on part de nuit (exemple : départ 18:02, nuit 17:21), la frise est presque toute dans la zone « nuit » (#2E3B4E) ;
- les titres des barres, « Demi-tour maintenant » et « Par le sommet (21:00) », restent en texte sombre (#122027) dessus : contraste 1,47:1 de jour, 1,2:1 en mode nuit rouge ;
- les pastilles « au départ … » restent lisibles, car elles ont un fond clair.

Aucun aperçu validé ne montre ce cas : les aperçus 07 et 07b partent de jour. **Rien n'est codé.**

**Rendu** : `code/07n-variantes-nuit.png`.
- Ce sont les vrais composants, avec une variante choisie par un réglage provisoire qui n'est pas dans le commit.
- Le cas : départ 18:02, nuit 17:22, retour à 19:40 en revenant tout de suite, 23:35 par le sommet.
- La colonne « nuit rouge » est une **simulation** : la luminance passe dans le canal rouge, inversée, réglée sur les couleurs relevées par la session maître (#E50000 sur #CE0000 pour la variante A). Le vrai mode nuit rouge est celui de la version d'essai : à vérifier sur l'émulateur une fois codé.

| Variante | Ce qui change | Contraste du titre, jour | Nuit rouge (simulation) |
|---|---|---|---|
| A — actuel | rien | 1,5:1 | 1,2:1 |
| B — fond clair sous le titre | le titre a le même fond arrondi que les pastilles « au départ … » | 15,8:1 | 3,9:1 |
| C — titre clair sur la nuit | le titre passe en clair (#F4F6F8) quand il est sur la zone « nuit » | 10,5:1 | 3,2:1 |
| D — nuit plus claire | la zone « nuit » est dessinée plus claire (30 %), le titre reste sombre | 9,1:1 | 3,0:1 |

Le rouge seul ne peut pas dépasser 5,25:1 (rouge pur sur noir) : les contrastes de la nuit rouge se comparent entre eux.

**Recommandation : B.**
- Les titres prennent l'habit des pastilles « au départ … », déjà lisibles sur la nuit : un seul dessin pour toutes les étiquettes de la frise.
- C'est la meilleure lecture, de jour comme en nuit rouge.
- Une frise de jour ne change presque pas : un fond clair sur la feuille claire ne se voit pas.
- C change de couleur selon l'endroit où tombe le titre. Un titre à cheval sur le bord de la nuit serait à moitié illisible.
- D affaiblit la zone « nuit », qui doit rester bien visible, et sa légende devrait suivre.

Question pour l'utilisateur : pour les titres de la frise « Heure de demi-tour » quand on part de nuit : B (fond clair sous le titre, comme les pastilles, recommandé), C (titre clair sur la nuit) ou D (zone « nuit » plus claire) ?

### 37. Après l'essai de 4c05423c : coupure du GPS et courbe de la feuille (2026-12-14)

La session maître a essayé 4c05423c (0.4.716) sur l'émulateur : les cinq points du § 35 sont conformes. Elle a relevé un défaut important et un écart mineur.

**B. Défaut important corrigé : après une coupure du GPS, le retour ne comptait que la fin du chemin.**
- **Ce qui se passait** : après une coupure d'environ 9 min, l'heure de demi-tour ne comptait que les 185 m d'après la coupure, au lieu d'environ 301 m. « Faites demi-tour … vers 15:55 » arrivait alors qu'il restait environ 2 min 25 de marche, et « trop tard » arrivait environ 2 min 20 après le vrai moment. Le menu Position disait de même « Vers le départ · 185 m » quand « Retour au départ » en comptait 309.
- **Cause** :
  - une coupure de plus de 5 min ouvre un nouveau segment de la trace (`RecorderCore.gapNewSegmentMillis`) ;
  - le réglage « Réinitialiser les statistiques du segment » (Réglages ▸ Enregistreur, allumé d'office) remet alors à zéro les chiffres de l'enregistrement (`RecordingUi.live`) ;
  - l'heure de demi-tour, sa bande du retour, la ligne « Vers le départ » et l'heure de retour proposée par « Confier ma sortie » lisaient ces chiffres-là.
  - « Retour au départ » était juste : il mesure la trace elle-même, tous segments compris.
- **Correction** :
  - `RecordingUi.whole` donne tout l'enregistrement depuis le départ, jamais remis à zéro ;
  - les quatre calculs le lisent ;
  - ce que montre l'enregistrement (pastille, panneau, notification) ne change pas.
- **Tests** :
  - `RecordingControllerTest` : une coupure de 9 min au milieu de la sortie remet à zéro les chiffres du segment, mais tout l'enregistrement garde chaque mètre ;
  - `TurnaroundControllerTest` : après une coupure, l'arrivée au départ compte les 5 km faits depuis le départ et non les 185 m du nouveau segment.

**Question 2, la remise à zéro de la pastille après une coupure** : je ne l'ai pas changée.
- **Elle existe dans la 0.4.292 publique** (branche `main`) : même code (`RecordingController.segmentBase`), même réglage allumé d'office (`RecorderSettings.resetStatsOnSegment = true`). La pastille, le panneau et la notification de l'enregistrement y lisent les mêmes chiffres.
- **Elle est voulue** :
  - c'est l'option « Reset stats on new segment » d'AlpineQuest, cochée d'office chez lui, reprise telle quelle (`docs/comparaison-alpinequest-toolmap.md`, ligne « Enregistreur ») ;
  - elle est dans Réglages ▸ Enregistreur, « Réinitialiser les statistiques du segment » : « Au nouveau segment, les statistiques « fait jusqu'ici » repartent de zéro. » ;
  - elle vaut aussi après une pause, voulu de même.
- **Ce qui surprend** : une coupure du GPS (tunnel, forêt dense, téléphone en poche) ouvre un segment comme une pause, sans que l'utilisateur l'ait demandé. La remise à zéro de la pastille passe alors pour une perte.

**A. Écart mineur corrigé : la courbe de la feuille.**
- Elle écrit une arrivée en retard comme la tête de la feuille, « au départ 16:06 » à côté de « après 16:05 », par `TurnaroundTexts.chartTime`, qui passe par `lateTime`.
- Test : `TurnaroundTextsTest`.
- Le nom dans la courbe reste « au départ » (question Demi-tour 24).

**Non touchés** : la bande du retour (Demi-tour 21) et les titres de la frise de nuit (Demi-tour 25), en attente des réponses.

**Vérifié** :
- `./gradlew check assembleDebug` vert (0.4.717) ;
- CI 49368439604 (91622a8c) verte, contrôle sur émulateur compris.

**Pour l'essai** : refaire la coupure du GPS d'environ 9 min.
- La pastille repart de zéro, comme avant.
- « Faites demi-tour », « trop tard » et « Vers le départ · … » comptent le chemin depuis le départ : la même distance que « Retour au départ ».

Code prêt pour l'essai : retour après une coupure du GPS et courbe de la feuille (91622a8c)

## 38. 2026-12-14 — Thème sombre et texte 1,3 : relecture de mes écrans

**Demande de la session maître** : rendre chaque écran en thème sombre avec un texte 1,3 fois plus grand, chercher les fonds clairs écrits en dur, les textes coupés, les contrastes sous AA, et corriger sans s'écarter des aperçus validés.

**Écrans relus** (27 rendus, thème sombre forcé, texte × 1,3) :
- départ « Aller vers » avec la ligne de demi-tour ;
- bande du retour (calme, bientôt, maintenant), pastille, ligne de retour et bandeau ;
- feuille « Heure de demi-tour », avec et sans altitudes (note ambre, courbe, puces de « Rentrer avant ») ;
- Réglages ▸ Alertes (coupé et allumé) et Réglages ▸ Repères ;
- panneau Positionnement, avec et sans sortie confiée ;
- « Confier ma sortie » (haut et bas), « Ma sortie », écran du veilleur, alarme, « Que faire ».

**Constats** :
- **Aucun fond clair écrit en dur.** Toutes les couleurs propres à la sortie ont leur variante sombre : note ambre (texte sur fond 8,3:1), bande « bientôt » (8,3:1), nuit de la courbe sur la feuille (10,4:1), zone après la limite (3,3:1, une surface sans texte : le seuil de 3:1 suffit).
- **Un seul texte coupé, corrigé** : sous la courbe de la feuille « Heure de demi-tour », « nuit (17:22) » se coupait sur deux lignes à côté de sa pastille. La légende passe maintenant entière à la ligne. À la taille normale, le rendu reste identique au pixel près. Image avant / après : `code/07s-sombre-legende.png`.
- **Rien d'autre de coupé** :
  - « Voiture », coupé au bord de la feuille de départ, est dans une rangée qui défile (comme avant) ;
  - à 1,3, les boutons « Changer l'heure », « Appeler le 112 », « Sortie terminée » et « Reporter 30 min » passent sur deux lignes, lisibles en entier.
- **Hors de mon code** :
  - dans le rendu, la date de l'alarme sort en anglais (« Saturday 12 December »). Seul le rendu est en cause : la date suit la langue du téléphone ;
  - à 1,3, le panneau Positionnement recouvre en partie les pastilles du haut. C'est la place du panneau d'avant P41 : je ne l'ai pas déplacé.

**Aussi touchés en sombre, toujours en attente** :
- **Bande du retour (Demi-tour 21)** : en sombre à 1,3 elle passe sur deux lignes, lisibles. La question ne change pas.
- **Titres de la frise de nuit (Demi-tour 25)** : les titres des lignes de la courbe n'ont pas de fond. Sur la nuit, ils deviennent illisibles en clair comme en sombre (en sombre, texte clair sur nuit claire, environ 1,2:1). Les variantes B, C et D de `code/07n-variantes-nuit.png` règlent les deux thèmes.

**Vérifié** :
- `./gradlew check assembleDebug` vert (0.4.718) ;
- CI 49381802786 (00fafe5e) verte, contrôle sur émulateur compris.

**Pour l'essai** : téléphone en thème sombre, taille du texte au plus grand, ouvrir la feuille « Heure de demi-tour » : la légende sous la courbe ne se coupe plus loin de sa pastille.

Code prêt pour l'essai : thème sombre et grand texte, légende de la courbe (00fafe5e)

## 39. 2026-12-14 — Réponses de la 8e page : codées

Réponses de l'utilisateur du 14/12, transmises par la session maître : Demi-tour 21 C, 22 A, 23 A, 24 A, 25 B, Défaut 1 A, Enregistrement 1 A.

**Demi-tour 22, 23 et 24** : déjà dans le code (nom entre guillemets, texte du 112 avec le nom et les coordonnées, « au départ » gardé sur la courbe). Rien à changer.

**Demi-tour 21 C, bande du retour sur deux lignes (codé).**
- La bande mesure son texte sur une ligne. S'il ne tient pas, elle le coupe avant son dernier « · », qui disparaît :
  - « À « Parking des Granges » vers 16:05 »,
  - puis « dernier soleil 16:06 ».
- Un texte qui tient garde sa ligne : sans nom, la bande reste celle de l'aperçu 14.
- Une arrivée en retard (« …, après le dernier soleil (16:06) ») n'a pas de « · » : elle passe à la ligne comme avant.
- TalkBack lit un seul texte.

**Demi-tour 25 B, frise quand on part de nuit (codé).**
- Un titre de ligne de la courbe (« Demi-tour maintenant », « Par le sommet (21:00) ») qui passe sur la zone après la limite ou sur la nuit a sous lui la couleur de la feuille, comme les « au départ … ».
- Cela vaut de jour, en nuit rouge et en thème sombre. Sur la partie claire de la courbe, rien ne change.

**Défaut 1, distance et cap figés sur la fiche d'un waypoint (corrigé).**
- **Cause** : après « Arrêter », « Aller vers » gardait sa dernière position. L'écran de la carte la préférait à la position de la carte : la fiche d'un waypoint donnait la distance et le cap depuis cet endroit, même rouverte, jusqu'au redémarrage.
- **Correction** : l'écran ne lit plus la position d'« Aller vers » qu'une fois une cible choisie (`GoToUi.livePosition`). Sans cible, il prend la position de la carte. La position gardée sert encore au prochain « Aller vers », qui part ainsi tout de suite.
- **Même correction** pour l'endroit de départ proposé par « Confier ma sortie ».
- **Test** : `GoToControllerTest`. Après « Arrêter », plus de position, même si le GPS en envoie une.

**Enregistrement 1, compteur après une coupure du GPS (codé).**
- Une coupure de plus de 5 min ouvre toujours une nouvelle partie de trace (la coupure n'est pas tracée comme une ligne). Elle ne remet plus à zéro les chiffres de la pastille, du panneau et de la notification.
- Une pause faite par l'utilisateur (ou « Reprendre » après un arrêt) les remet à zéro comme avant, quand « Réinitialiser les statistiques du segment » est allumé.
- **Tests** : `RecorderCoreTest` et `RecordingControllerTest`. Après une coupure de 9 min, les 7 points sont comptés ; après une pause, le compteur repart à 2.
- **Reste** : le texte du réglage dit encore « Au nouveau segment, les statistiques « fait jusqu'ici » repartent de zéro. ». Il n'est plus exact pour une coupure. Le changer demande un aperçu : je ne l'ai pas touché.

**Rendus du vrai code**, à côté des variantes choisies : `code/21-25-code.png`.
- 25 B de jour, en nuit rouge (simulation) et en sombre avec un texte × 1,3 ;
- 21 C de jour et en sombre avec un texte × 1,3.

**Vérifié** :
- `./gradlew check assembleDebug` vert (0.4.719) ;
- CI 49390081198 (cf2397cc) verte, contrôle sur émulateur compris.

**Pour l'essai** :
1. « Aller vers » un waypoint, puis « Arrêter ». Se déplacer, puis ouvrir la fiche du waypoint : la distance et le cap suivent la position.
2. Enregistrement, puis coupure du GPS de plus de 5 min. La pastille garde son compteur ; après une pause et la reprise, il repart de zéro.
3. Retour au départ nommé « Parking des Granges » : la bande se coupe avant « · ».
4. Feuille « Heure de demi-tour » ouverte après la nuit : les titres de la courbe restent lisibles.

Code prêt pour l'essai : Demi-tour 21 C et 25 B, Défaut 1, Enregistrement 1 (cf2397cc)

## 40. 2026-12-14 — Essai de 0.4.717 : les cinq défauts

Relevés par la session maître sur l'émulateur avec 91622a8c : coupure des positions de 9 min, heure choisie 16:05. Corrigés par-dessus cf2397cc.

**1. Deux distances pour le même retour (corrigé).**
- **Cause** : ce n'était pas le même chemin.
  - « Retour au départ » suit la trace bout à bout. Il parcourt aussi le trait droit au-dessus de la coupure (9 m ici), et retire les culs-de-sac.
  - Le menu Position additionnait les deux parties enregistrées sans ce trait : 116 + 203 = 319 m, contre 328 m.
- **Correction** : un seul chemin du retour, `ReturnWay` (`:core`). C'est la ligne que suit « Retour au départ » (`FollowLine`). L'enregistrement le mesure toutes les 30 s et ajoute les mètres marchés depuis (`RecordingUi.wayBack`).
- Il est lu par trois écrans : le menu Position, l'heure de demi-tour (« Revenir par le même chemin ») et l'heure proposée de « Confier ma sortie ».
- **Test** : `ReturnWayTest`. Le cas 116 + 9 + 203 m donne la même longueur que la ligne suivie, au millionième de mètre près. `RecordingControllerTest` : après une coupure, le chemin du retour égale la ligne suivie et dépasse les parties enregistrées.
- **Reste** : entre deux mesures (30 s), un cul-de-sac tout juste parcouru reste compté dans le menu jusqu'à la mesure suivante.

**2. Étiquettes de la courbe (déjà corrigé dans cf2397cc).**
- C'est la réponse Demi-tour 25 B, validée par l'utilisateur : un titre qui passe sur la zone après la limite ou sur la nuit a sous lui le fond de la feuille, comme « au départ 16:06 ».
- Cela vaut en clair (#122027 sur la couleur de la feuille, au lieu de 1,47:1 sur #2E3B4E), en sombre (au lieu de 3,96:1 sur #637183) et avec un texte × 1,3.
- Sur la partie claire de la courbe, rien ne change. Image : `code/21-25-code.png`.

**3. Notification restée à l'ancienne heure (corrigé).**
- Chaque nouvel état sonne une fois, comme avant.
- Entre deux états, l'heure recalculée remplace le texte de la notification encore affichée : « Demi-tour à 15:50 » devient « Demi-tour à 15:55 ». Il n'y a ni son ni vibration (`setSilent`).
- Une notification balayée par l'utilisateur ne revient pas. Si l'état n'a plus rien à dire (heure repartie à plus de 30 min), la notification est retirée.
- **Test** : `TurnNoticeTest`.

**4. Menu Position pendant le retour (corrigé).**
- « Vers le départ » dit ce qui reste le long du chemin suivi, comme le panneau du retour : 249 m dans le cas relevé, et non 397 m. Le temps compte les montées en proportion.
- **Test** : `ReturnWayTest`.

**5. « Par le sommet (16:02) » pendant le retour (corrigé).**
- Pendant le retour, la courbe ne montre que l'arrivée au départ, depuis maintenant : « Arrivée (16:08) » et « au départ 16:08 ». L'objectif, derrière, n'y est plus.
- La tête de la feuille dit la ligne de la bande du retour (« Au départ vers 16:08, après le dernier soleil (16:06) ») au lieu de l'heure de demi-tour de l'aller.
- **Rendu** : `code-07r-feuille-retour`. **Test** : `TurnaroundTextsTest`.

**Aussi dans cette version** : à la demande de la session maître, les boutons de `OutingSheets.kt` (« Confier à … », « Terminer la sortie », « Changer l'heure », « Changer ») passent par les boutons du thème (`fr.toolmap.ui.theme`), avec la forme et le bord de Material. Les rendus 19, 20 et 21b restent identiques au pixel près.

**Non touché** : la place des feuilles par rapport à la barre des quatre menus (choix en cours chez l'utilisateur).

**Vérifié** :
- `./gradlew check assembleDebug` vert (0.4.721) ;
- CI 49397564501 (5c7b89f3) verte, contrôle sur émulateur compris.

**Pour l'essai** : refaire la coupure de 9 min.
- Le menu Position et « Retour au départ » donnent la même distance.
- La notification passe à la nouvelle heure sans sonner.
- Pendant le retour : le menu dit ce qui reste, et la feuille ne montre que l'arrivée au départ.

Code prêt pour l'essai : les cinq défauts de l'essai de 0.4.717 et les boutons du thème (5c7b89f3)

## 41. 2026-12-14 — Deux aperçus pour l'utilisateur (sans code)

Demandés par la session maître pour la prochaine page de choix. Rien n'est codé : seuls les rendus ont été faits, avec une copie temporaire du test de rendu, retirée ensuite.

**Enregistrement 2. Texte du réglage « Réinitialiser les statistiques du segment ».**
- **Ce qui change** : depuis Enregistrement 1 A, une coupure du GPS ne remet plus le compteur à zéro. Le texte d'aujourd'hui, « Au nouveau segment, les statistiques « fait jusqu'ici » repartent de zéro. », n'est donc plus exact : une coupure ouvre aussi un nouveau segment.
- **Image** : `code/enr1-reglage-variantes.png`, Réglages ▸ Enregistreur. En haut le thème clair, en bas le thème sombre avec un texte × 1,3.

| Variante | Titre | Texte |
|---|---|---|
| Actuel | Réinitialiser les statistiques du segment | Au nouveau segment, les statistiques « fait jusqu'ici » repartent de zéro. |
| **A (recommandée)** | Réinitialiser les statistiques du segment | Après une pause, les statistiques « fait jusqu'ici » repartent de zéro (pas après une coupure du GPS). |
| B | Remettre à zéro après une pause | Les statistiques « fait jusqu'ici » repartent de zéro à la reprise ; une coupure du GPS ne les remet pas à zéro. |
| C | Réinitialiser les statistiques du segment | À la reprise après une pause, les statistiques « fait jusqu'ici » repartent de zéro. |

- **A** garde le titre d'AlpineQuest (« Reset stats on new segment ») et dit les deux cas.
- **B** change le titre : il dit mieux ce que fait le réglage, mais il s'écarte d'AlpineQuest. C'est le texte le plus long (quatre lignes à 1,3).
- **C** est la plus courte, mais ne parle pas de la coupure.

**Demi-tour 26. La feuille « Heure de demi-tour » pendant le retour.**
- **Contexte** : cet état est nouveau, l'utilisateur ne l'a pas encore vu (§ 40, point 5). Avant, pendant « Retour au départ », la feuille gardait la courbe de l'aller : « Par le sommet (16:02) », une heure déjà passée.
- **Image** : `code/07r-retour-variantes.png`. À gauche, la feuille de l'aller validée (aperçu 7) ; puis les deux présentations du retour.
- **Ce qui change dans les deux** :
  - la tête dit la ligne de la bande du retour, « Au départ vers 16:08, après le dernier soleil (16:06) » ;
  - la courbe n'a plus qu'une ligne, de maintenant à l'arrivée au départ ;
  - le reste de la feuille (« Rentrer avant », « Marge », « Compter le retour ») ne change pas.
- **B (recommandée)** : la ligne s'appelle « Retour au départ », comme le panneau du retour ; l'heure n'est dite qu'une fois, dans « au départ 16:08 ».
- **A (codé dans 5c7b89f3)** : la ligne s'appelle « Arrivée (16:08) », titre déjà validé pour la fin d'une boucle ; l'heure est dite deux fois.

Question pour l'utilisateur : Enregistrement 2, le texte du réglage « Réinitialiser les statistiques du segment » : A (recommandé : titre gardé, « Après une pause, … (pas après une coupure du GPS) »), B (titre « Remettre à zéro après une pause ») ou C (« À la reprise après une pause, … ») ? Demi-tour 26, la feuille « Heure de demi-tour » pendant le retour : B (recommandé : une ligne « Retour au départ ») ou A (une ligne « Arrivée (16:08) », comme codé) ?

## 42. 2026-12-15 — Réponses de la 9e page codées (0.4.722, ab89af89)

Réponses de l'utilisateur du 2026-12-15 : « Enregistrement 2 … : a, titre gardé » ; « Demi-tour 26 … : b, « Retour au départ » ».

- **Enregistrement 2 A** : le titre « Réinitialiser les statistiques du segment » est gardé. Le texte devient « Après une pause, les statistiques « fait jusqu'ici » repartent de zéro (pas après une coupure du GPS). »
  - Comparaison : `code/enr2-reglage-code.png`. À gauche l'aperçu validé, puis Réglages ▸ Enregistreur tel que codé, en clair et en sombre × 1,3.
- **Demi-tour 26 B** : pendant le retour, la seule ligne de la frise s'appelle « Retour au départ » (chaîne `turn_chart_return`).
  - Comparaison : `code/07r-retour-code.png`. À gauche l'aperçu validé, puis le rendu codé en clair et en sombre × 1,3.
  - En clair, le rendu codé est identique au pixel près à l'aperçu B.
- **Vérifications** :
  - `./gradlew spotlessApply`, puis `./gradlew check assembleDebug` : vert en local (0.4.722).
  - `CI=true ./gradlew help` : passé.
  - CI 49639926463 verte, avec le contrôle sur émulateur : 2 fois « OK: ToolMap started ».
- **Captures** : ce sont des rendus Robolectric de l'application. Une session cloud n'a pas d'émulateur ; l'essai sur l'émulateur revient à la session maître.

Code prêt pour l'essai : Enregistrement 2 A et Demi-tour 26 B (ab89af89)

## 43. 2026-12-16 — Nouvelle méthode : fin du codage de P41.6, P41.7 et P41.8

Demande de l'utilisateur du 2026-12-16, transmise par la session maître : coder jusqu'au bout. Chaque question ouverte prend ma recommandation, sans nouvel aperçu à faire valider.

**État des tâches** :
- **P41.6.1 à P41.6.7** : codées, essayées par la session maître, défauts corrigés (§ 35 à § 42).
- **P41.6.8** : toujours en attente. Elle demande le calcul de l'horizon de la session relief (P41.4 et P41.4.6), sur une autre branche que je ne peux pas fusionner. D'ici là, l'heure se calcule sur le coucher du soleil quand l'horizon manque, et la feuille le dit (« pas connu ici »).
- **P41.7.0** (choix par défaut, ce commit) : la cause « Arrivée tout de suite » est reproduite par un test, puis corrigée.
  - L'arrivée d'un suivi n'est plus annoncée tant qu'on n'a pas été à plus de 30 m de la fin depuis le début du suivi.
  - « Suivre cette trace » sur la trace en cours d'enregistrement lance « Retour au départ », comme « Revenir par le même chemin ».
  - Le « Arrivé » à 45 % après « Sens inverse » n'est pas reproduit sans émulateur. Cause probable : une trace très courte, de moins de 70 m. « Sens inverse » n'est plus proposé sur la trace en cours.
- **P41.7.1 à P41.7.3** : codées et essayées.
- **P41.8.1 à P41.8.6** : codées. **P41.8.7** est l'essai de l'utilisateur sur ses téléphones (voir plus bas).
- **Questions ouvertes** : aucune. Elles ont toutes été tranchées par l'utilisateur (8e et 9e pages) ou suivent ma recommandation. Les deux écarts gardés du § 31 restent :
  - (choix par défaut) « Je m'en occupe » touché par un autre membre s'affiche au nom du veilleur ;
  - la position toutes les 5 min ne reprend qu'à la réouverture de ToolMap si Android l'a fermé. C'est une limite d'Android : il faudrait le droit de position « toujours », que ToolMap ne demande pas.

**Vérifié** :
- `AlertEngineTest` : rouge avant la correction, vert après.
- `AlertControllerTest` : la trace en cours est suivie à l'envers ; une autre trace est suivie comme avant.
- `./gradlew spotlessApply`, puis `./gradlew check assembleDebug` : vert (0.4.723) ; `CI=true ./gradlew help` passé.
- CI 49735392922 verte, avec le contrôle sur émulateur : 2 fois « OK: ToolMap started ».

## Pour l'utilisateur : ce qui a changé

APK à installer : l'APK de debug du run 49735392922 (artefact `toolmap-debug-apk`, version 0.4.723), le même sur chaque téléphone.

**Heure de demi-tour** (Réglages ▸ Alertes ▸ « Heure de demi-tour », coupée d'office) :
- En marchant vers un point avec « Aller vers », une bande au bas de la pastille dit « Demi-tour avant 13:00 · dernier soleil 16:06 ». Elle passe à l'ambre 30 min avant l'heure, puis au rouge à l'heure.
- À l'heure, un bandeau « Il est 13:00 : faites demi-tour » propose « Continuer » ou « Revenir par le même chemin ». Une notification sonne une fois par changement d'état ; si l'heure est recalculée, son texte suit sans sonner de nouveau.
- Toucher la bande ouvre la feuille « Heure de demi-tour » : d'où vient l'heure, la courbe des retours, « Rentrer avant », « Marge », « Compter le retour », « Votre allure ».
- Pendant le retour, la feuille ne montre plus qu'une ligne, « Retour au départ ».
- La feuille de départ d'« Aller vers » dit « Aller et retour : au départ vers 17:00, après le dernier soleil (16:06)… ». Le départ porte le nom du waypoint le plus proche à moins de 200 m.
- Le dernier soleil derrière les crêtes ne viendra qu'avec le relief. En attendant, c'est le coucher du soleil, et la feuille le dit.

**Allure apprise** :
- Tous les temps de marche (« Aller vers », itinéraire dessiné, fiche d'une trace) se calculent sur votre allure, apprise sur vos traces de randonnée.
- Réglages ▸ Repères ▸ « Allure de marche » permet de revenir à la règle DIN.

**Revenir par le même chemin** :
- Pendant un enregistrement, le menu Position propose « Revenir par le même chemin · Vers le départ · 5,20 km · 2 h 23 ». La pastille « Retour au départ » vous guide sur votre trace à l'envers, sans les culs-de-sac, avec l'alerte d'écart.
- Le menu Position et la pastille donnent la même distance, même après une coupure du GPS.
- (choix par défaut) « Suivre cette trace » sur la trace en cours d'enregistrement lance aussi « Retour au départ », et l'arrivée n'est plus annoncée dès le départ.
- Le réglage « Réinitialiser les statistiques du segment » dit maintenant : « Après une pause, les statistiques « fait jusqu'ici » repartent de zéro (pas après une coupure du GPS). » Une coupure du GPS ne les remet plus à zéro.

**Confier ma sortie (le veilleur)** :
- Dans un groupe d'au moins deux membres, le menu Position propose « Confier ma sortie ». Vous y choisissez le veilleur, l'heure de retour et la marge.
- Le téléphone du veilleur règle une alarme. Sans « Terminer la sortie » de votre part, il sonne à l'heure prévue plus la marge, en plein écran, avec « Je m'en occupe » et « Reporter 30 min ».
- « Je m'en occupe » ouvre « Que faire » : dernière position, itinéraire, « Appeler le 112 », et le texte à dire au 112.
- (choix par défaut) Si un autre membre touche « Je m'en occupe », vous voyez le nom du veilleur et non le sien.

**Essayer le veilleur sur deux téléphones** (R qui part, V qui veille, dans le même groupe, tous deux en ligne) :
1. Sur V (Android 14 et plus), autoriser pour ToolMap « Alarmes et rappels » et « Notifications en plein écran ».
2. Sur R : Position ▸ « Confier ma sortie ». Choisir V, un retour prévu **3 min** plus tard (heure choisie à la minute) et la marge la plus courte, **15 min**. Toucher « Confier à V ».
3. Sur R, la ligne passe de « Envoyée · en attente de son téléphone » à « Confiée à V · alarme à … ». Sur V arrivent la notification « R vous confie sa sortie » et l'icône du réveil.
4. À l'heure prévue (environ 3 min), R reçoit « la sortie est-elle terminée ? ». Ne rien toucher.
5. Environ **18 min** après l'envoi, V sonne. Essayer téléphone verrouillé, puis déverrouillé. Essayer « Reporter 30 min », puis « Je m'en occupe » (ne jamais appeler réellement le 112).
6. Sur R, « Terminer la sortie » : chez V, le bloc, l'alarme et l'icône du réveil disparaissent.
7. Avec un troisième téléphone du groupe, il sonne 15 min après V, sauf si V a touché « Je m'en occupe » avant.

Le détail des étapes et des variantes (refus, changement d'heure, redémarrage, mode avion) est au § 32.

Code prêt pour l'essai : P41.6.1 à P41.6.7, P41.7.0 à P41.7.3, P41.8.1 à P41.8.6 (cbb9c535)

## État à l'arrêt (16/12/2026)

Arrêt demandé par l'utilisateur le 16/12/2026, transmis par la session maître : rien n'est commencé après le § 43. La branche est propre, sans travail en cours hors commit.

**Fini et vérifié** (tests JVM et Robolectric, `./gradlew check assembleDebug` vert, CI verte avec le contrôle sur émulateur) :
- **P41.6.1 à P41.6.7** : allure apprise, calculs de l'heure de demi-tour, bande, bandeau, notifications, feuille « Heure de demi-tour », Réglages ▸ Alertes. Essayées par la session maître sur l'émulateur, défauts corrigés (§ 35 à § 42).
- **P41.7.0 à P41.7.3** : « Revenir par le même chemin », un seul chemin du retour (`ReturnWay`), culs-de-sac retirés, suivi de la trace en cours. P41.7.0 n'a pas encore été essayé sur l'émulateur.
- **P41.8.1 à P41.8.6** : trame `OUTING`, « Confier ma sortie », alarme du veilleur, « Que faire », relance des autres membres, position toutes les 5 min. Vérifiés seulement sur la JVM et par les rendus : aucun essai sur un appareil.

**Commencé et non fini** : rien.

**Reste à faire** :
- **Essai sur l'émulateur** des derniers commits par la session maître : 5c7b89f3, ab89af89 et cbb9c535 (P41.7.0).
- **P41.8.7, essai du veilleur sur deux téléphones** du même groupe, par l'utilisateur : la marche à suivre courte est au § 43, le détail et les variantes au § 32. Points à relever :
  - l'alarme après une nuit écran éteint, avec l'économiseur du fabricant ;
  - la sonnerie en mode silencieux et en « Ne pas déranger » ;
  - les autorisations d'Android 14 et plus ;
  - la batterie ;
  - le vrai serveur de coordination.
- **P41.7.0** : vérifier sur l'émulateur que le « Arrivé » à 45 % après « Sens inverse » ne revient pas (non reproduit sur la JVM).

**Bloqué** :
- **P41.6.8, l'horizon du point d'arrivée** : il demande P41.4 et P41.4.6 de la session relief (`Horizon.of`, `TerrainSun.lastDirectSun`, la ligne « Altitudes (soleil, vue) » d'« Enregistrer une zone »), sur une autre branche que cette session ne pouvait pas fusionner. En attendant, l'heure se calcule sur le coucher du soleil, et la feuille le dit.

**Limites connues, gardées** (§ 31) :
- « Je m'en occupe » touché par un autre membre s'affiche au nom du veilleur : la trame n'a qu'une moitié pour la veille.
- Si Android ferme ToolMap, la position toutes les 5 min ne reprend qu'à la réouverture : ToolMap n'a pas le droit de position « toujours ».

**Dernier commit de code** : cbb9c535 (0.4.723), CI 49735392922 verte, contrôle sur émulateur compris (2 fois « OK: ToolMap started »). L'APK de debug est dans l'artefact `toolmap-debug-apk` de ce run. Les commits suivants ne touchent que le rapport (`[skip ci]`).

**Pièges pour reprendre** :
- Branche `claude/charming-albattani-nkz5by`, partie de `claude/gifted-bell-dgm6e5`. Garder `.conception-privee`. Plage de versions 0.4.700 à 0.4.799 et d'ADR 190 à 199 (aucun ADR écrit).
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug`. Écrire le journal avant le dernier build (la version monte d'elle-même), puis vérifier par `CI=true ./gradlew help`.
- Tests : `export LC_ALL=C.UTF-8 LANG=C.UTF-8`, sinon les textes accentués échouent.
- Rendus : `./gradlew :app:testDebugUnitTest --tests '*OutingSceneRenderTest.code*' -Ptoolmap.renders=<dossier>`. Un fichier `theme.txt` contenant « dark 1.3 » dans ce dossier donne le thème sombre avec le texte à 1,3.
- La CI annule le run précédent de la branche (`cancel-in-progress`) : attendre la fin d'une CI avant de pousser du code ; les commits du rapport seul se poussent en `[skip ci]`.
- Le moteur des alertes attend maintenant qu'on se soit éloigné de plus de 30 m de la fin avant d'annoncer une arrivée (`AlertEngine.awayFromEnd`).
- Le chemin du retour se mesure à un seul endroit : `ReturnWay` dans `:core`. Le menu Position, l'heure de demi-tour, « Confier ma sortie » et la ligne suivie doivent continuer à passer par lui.
- Les essais du veilleur n'envoient jamais rien au vrai serveur de coordination : les tests passent par un faux transport.
