# P41.6, P41.7, P41.8 — Sortie : rapport de la conception

Session cloud `p41-sortie`, 2026-12-08, branche `claude/gifted-bell-dgm6e5` (partie de
`conception/groupes-hierarchiques`, marqueur `.conception-privee` gardé). Consigne : `docs/BRIEF-p41-sortie.md` ;
propositions d'origine : `docs/plan-propositions-2026-12.md` § 3.4 (N4, A8, N8). Aucun code de l'application n'est
écrit : spécification, aperçus, questions, et des tests de rendu (`src/test`) qui ne servent qu'aux aperçus.

**Deuxième version.** La session maître a contrôlé la première (c671569) sur l'émulateur et relevé 23 défauts, avec
des captures réelles (commit 41cde6e). Les aperçus ne sont plus des dessins : ce sont des rendus du code de
l'application à la taille du téléphone de l'essai, où ce qui est proposé est dessiné avec les pièces de l'application.
La correspondance des 23 points est au § 5.

## 1. Ce que j'ai fait

| Fichier | Contenu |
|---|---|
| `docs/specs/sortie.md` | La spécification : ce qui existe (lu dans le code et vu sur les captures), allure apprise, heure de la nuit, calcul et états de l'heure de demi-tour, retour par le même chemin (et le défaut d'arrivée à reproduire), sortie confiée (feuille, veilleur, alarme, « Que faire », texte du 112), trame `OUTING`, cas limites, autorisations, vie privée, vérifications |
| `docs/previews/p41-sortie/index.html` | La galerie : les 41 images dans l'ordre, clair et sombre côte à côte, avec ce que chacune montre et la question qu'elle sert |
| `docs/previews/p41-sortie/img/` | 41 PNG de 822 × 1828 px (411 × 914 dp à ×2) : images 1 à 25, avec 1b, 1c, 5b, 9b, 9c, 14a, 14b et 22b, et une version sombre (`-nuit`) de 3 à 7 et de 21 à 23 |
| `docs/previews/p41-sortie/questions.md` | 14 questions, recommandation en premier, images à regarder |
| `docs/previews/p41-sortie/carte.svg` | La carte inventée des aperçus (courbes de niveau, lacs, forêts, sentier, parking), posée sur Chamonix |
| `app/src/test/kotlin/fr/toolmap/outing/OutingSceneRenderTest.kt` | 51 tests Robolectric : chaque écran à 411 × 914 dp (`w411dp-h914dp-xhdpi`), avec le vrai code d'aujourd'hui (`MapTopChrome`, `MapInfoBoxes`, `RecordingChip`, `TargetHud`, `FollowHud`, `GoToStartSheet`, `PositionMenuPanel`, `RecordStartDialog`, `SettingsScreen`, `MainPage` du partage, `MapBottomBar`…), et les morceaux proposés ; les popups et les fenêtres sont rendus à part avec leur place à l'écran |
| `app/src/test/kotlin/fr/toolmap/outing/OutingParts.kt` | Les morceaux proposés, faits des composants de l'application (`MapPill`, `GroupBlock`, `SettingRow`, `SwitchRow`, boutons et thème de ToolMap) : bande et puce de demi-tour, bandeau de la carte, feuille et frise, ligne de la feuille de départ, blocs « Ma sortie » et « Vous veillez », feuille « Confier ma sortie », écran d'alarme, « Que faire » ; l'écran verrouillé et ses notifications à la manière d'Android 16 ; le pointillé « NOUVEAU » |
| `tools/sortie/scenes.py` | La carte de chaque scène : `carte.svg` avec ce que ToolMap dessine par-dessus à ce moment (trace en cours, traînée, trace suivie, chemin d'« Aller vers », cible, position) |
| `tools/sortie/rasterise.cjs` | Ces cartes en PNG (Playwright), à la taille de l'écran |
| `tools/sortie/assemble.py` | L'assemblage : chaque morceau proposé posé dans son écran (une ligne insérée dans un panneau, une bande sous des chiffres, un bloc dans une page qui défile), les popups et les fenêtres à leur place, l'assombrissement derrière une feuille |
| `tools/sortie/rendus.sh` | Tout refaire en une commande (§ 9) |
| `tools/sortie/demi_tour.py` | Prototype du calcul : allure DIN ou apprise, soleil (algorithme de la NOAA), heure de demi-tour par dichotomie (avec les marges de 15 et 30 min), et les chiffres de chaque image |
| `tools/sortie/carte.py`, `tools/sortie/trace.json` | Générateur de `carte.svg` ; le sentier en dp, sa longueur et ses repères, lus par `scenes.py` et par les tests |

Retirés de la première version : `GuidanceRenderTest`, `OutingBeforeRenderTest`, `tools/sortie/captures.cjs` et
`docs/previews/p41-sortie/rendus/` (remplacés par `OutingSceneRenderTest`), et les dessins HTML de `index.html`.

Rien n'est touché dans les sources de l'application (`app/src/main`, `core/`, `data/`, `p2p/`, `engine/`), ni dans
Gradle, `version.properties`, le journal, le plan ou les décisions (vérifié par `git diff` contre
`origin/conception/groupes-hierarchiques`). `OutingSceneRenderTest` est sauté sans `-Ptoolmap.renders=<dossier>` :
dans `./gradlew check`, il ne fait que compiler.

**Commits** (préfixe `[P41.6–8]`) de cette version : aperçus refaits à 411 dp avec le vrai code de l'écran (11c8fdd) ;
spécification refaite sur l'exemple de Chamonix et marge avant la nuit (65502b1) ; questions, galerie et rapport.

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

**Autres sessions** (branches lues le 2026-12-08) : `p41-relief`, `docs/specs/relief-soleil-vue.md` § 11.1 et sa
question 6 (la nuit : fin du crépuscule civil 17:22 recommandée, coucher 16:48, crêtes 16:06), dont ma question 2 ne
reprend plus que la marge ; `p41-interface`, `rapport.md` § 10 (une seule brique du soleil dans `:core`) ;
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

| Nuit visée | Demi-tour, règle DIN | Demi-tour, allure apprise |
|---|---|---|
| Fin du crépuscule, 17:22 | quitter le sommet avant 14:15 (calcul 14:16) | **13:40** (calcul 13:43), à 2,4 km d'ici, vers 1839 m |
| La même, marge 15 min (17:07) | quitter le sommet avant 14:00 (calcul 14:01) | 13:35 (calcul 13:35), à 2,2 km, vers 1811 m |
| La même, marge 30 min (16:52) | 13:45 (calcul 13:48), à 3,0 km, vers 1918 m | 13:25 (calcul 13:26), à 2,0 km, vers 1782 m |
| Coucher, 16:48 | 13:45 (calcul 13:46), à 2,9 km, vers 1908 m | 13:20 (calcul 13:24), à 1,9 km, vers 1774 m |
| Derrière les crêtes, 16:06 | 13:20 (calcul 13:21), à 2,2 km, vers 1810 m | 13:00 (calcul 13:00), à 1,3 km, vers 1696 m |

Les chiffres des images en viennent : feuille de départ à 09:07, 8,26 km, ↑ 941 m, 4 h 16 et arrivée 13:23 (DIN),
4 h 25 et 13:32 à l'allure habituelle, au parking vers 17:00 (image 1c) ; à 13:10, sommet à 1,49 km, ↑ 205 m, 1 h 02
(image 5) ; à 13:40, sommet à 770 m, ↑ 105 m, 32 min, et en revenant tout de suite 7,49 km à refaire, au parking à
17:15 (image 6) ; à 14:30, 1,59 km parcourus et 5,90 km restants, toujours 17:15 (image 14) ; avec le crochet du Lac
Vert, 6,54 km et 17:27 (image 14b). Samedi 12 décembre (P41.8) : coucher 16:47, fin du crépuscule 17:22 ; départ 09:07,
sommet 13:32, au parking 17:00 ; dernière position à 16:42, à 0,74 km du parking, vers 1108 m.

**Trame `OUTING`**, calculée sur la table de la spécification (§ 4.5 ; rien n'est codé, donc rien n'est mesuré) :
86 octets de champs fixes, **247 octets** avant scellement pour la sortie de l'exemple (54 octets de description, 99
d'informations pour les secours, 8 pour la cible, un point), 894 au plus avec un point ; la case du serveur en accepte
17000 caractères.

**Rendus** : `bash tools/sortie/rendus.sh` complet (16 cartes, 51 tests et 71 rendus bruts, assemblage des 41 images)
en 33 s, démon Gradle chaud (Gradle 23 s). Relancé sur un dossier neuf, il redonne les 41 images du dépôt octet pour
octet (heures des membres fixées dans le test). **Aperçus** : 41 PNG, 8,7 Mo.

**Non mesuré** (à mesurer dans les tâches) : le coût du calcul de l'heure de demi-tour (attendu : quelques
millisecondes, une dichotomie de 40 pas sur des lignes de quelques centaines de points), celui de l'apprentissage de
l'allure, et le coût en batterie de la position toutes les 5 min.

## 4. Ce que je n'ai pas pu vérifier

**Sans émulateur** (pas de KVM dans le conteneur) : rien n'a tourné sur un écran Android. Les images sont des rendus
Robolectric du vrai code, aux dimensions du téléphone de l'essai ; les polices et les coupures de ligne suivent celles
de l'émulateur (même coupure de la durée dans la pastille : « 1 h » / « 47 » sur l'image 1, « 4 h » / « 04 » sur la
capture réelle `aller-vers-pastille.jpg`, § 10). Les morceaux proposés sont des composants écrits pour les aperçus :
le vrai code pourra les disposer un peu autrement. L'écran verrouillé et les notifications (images 5b, 22b, 24) et le
fond de l'écran d'alarme (23) sont dessinés par Android, pas par ToolMap : ils sont reproduits à la manière
d'Android 16 et changent d'un fabricant à l'autre.

**À vérifier sur de vrais téléphones** (par l'utilisateur, tâche P41.8.7) :
1. l'alarme du veilleur après des heures écran éteint (veille profonde d'Android), avec l'économiseur de batterie du
   fabricant (Samsung, Xiaomi : leurs mises en veille vont plus loin que celle d'Android) ;
2. la demande « Alarmes et rappels » sur Android 14 et plus, et le retard réel d'une alarme approchée sans elle ;
3. le plein écran sur Android 14 et plus : ToolMap est installé depuis l'APK de GitHub, pas depuis Google Play, qui
   est celui qui retire l'autorisation ; ce que fait le téléphone de l'utilisateur est à voir, le repli aussi ;
4. la sonnerie d'alarme en mode silencieux et en « Ne pas déranger », selon le fabricant ;
5. le coût en batterie de la position toutes les 5 min quand le partage est coupé (question 9), et son retard avec
   l'économiseur de batterie allumé chez le randonneur ;
6. deux téléphones par le vrai serveur de coordination : délai de la sortie, réponse « alarme réglée », veilleur hors
   réseau ou « À l'écoute » qui revient ;
7. la justesse de l'allure apprise sur de vraies traces de l'utilisateur (aucune ici : elles sont privées) ;
8. le dernier soleil derrière les crêtes à un vrai point d'arrivée (après P41.4).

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
| 17 | Mots : libellés différents entre 7 et 9 ; « ≈ » ; « De retour » | Mêmes mots dans 7 et 9 (« Fin du crépuscule · 17:22 aujourd'hui ») ; plus de « ≈ » ; « Terminer la sortie » et « Sortie terminée » |
| 18 | Question 1 B : l'argument « pastille repliée » est faux | Retiré |
| 19 | Question 6 : une image par choix | 14a (A) et 14b (B) |
| 20 | Réglages et entrées oubliés : vibration et profil de Repères, allure à côté du profil, avertissement de nuit dans la feuille de départ et « Partir », « Mode tableau de bord », « Avertissement de perte de signal », « Inverser le sens » qui efface les heures, « Y aller » et « Définir comme cible », « À l'écoute », « Silencieux / Alerte » | Images 1c (ligne avant « Partir »), 9b et 9c (« Allure de marche » sous « Profil ») ; spécification § 1, § 2.2, § 2.5, § 2.6, § 3.2, § 4.1 et § 4.6 ; § 11 ci-dessous |
| 21 | Bandeau de l'image 6 pas dans le style des vrais bandeaux | Style des bandeaux de `FollowHud` (titre, une ligne, rose pâle) ; seule la rangée de boutons est nouvelle |
| 22 | Notifications pas dans le style d'Android | Écran verrouillé et notification à la manière d'Android 16 : icône, titre, « now », actions en mots (5b, 22b, 24) |
| 23 | Étiquettes de la frise (image 7) illisibles | Étiquettes gardées à gauche de la nuit, en rouge quand on arrive après |

Ce que la session maître a jugé juste est gardé : les six lignes de l'image 8, les noms des canaux et des alertes, le
contenu des pastilles, le panneau d'enregistrement, le panneau Position, la notification unique en arrière-plan, les
formats des nombres, pas de barre d'état sur la carte, la barre du bas, l'ordre de l'image 15, la chronologie de
l'exemple, des questions qui citent les images, la spécification § 1 et le tableau de l'essai (§ 11).

## 6. Tâches proposées

L'ordre suit les dépendances. Toute tâche qui touche l'écran commence par l'aperçu validé (les images de ce dossier
après les choix), et finit par la capture de l'émulateur à côté de lui (règle du projet). `OutingSceneRenderTest`
peut servir de point de départ aux rendus des tâches.

### P41.6 — Heure limite de demi-tour

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.6.1 | `PaceLearner` et `PaceModel` (`:core`) : tronçons de 200 m, classes de pente, médiane pondérée par le temps, pauses, rythme du jour, bornes, repli DIN (spécification § 2.2) | `PaceLearnerTest` : les vitesses d'une trace synthétique retrouvées à 2 % près ; une pause de 20 min sort du temps de déplacement ; une classe sous 20 min garde la vitesse DIN ; un tronçon à 60 km/h ne change pas la médiane ; une trace sans heures (sens inversé) ignorée ; rythme du jour borné entre 0,7 et 1,6 |
| P41.6.2 | Allure rangée dans `files/pace.json` (`:data`), recalculée en arrière-plan à la fin d'un enregistrement et quand la liste des traces change | Fichier absent ou abîmé : règle DIN, signalé par `Problems.expected` ; 10 traces de 5000 points apprises en moins de 200 ms sur la JVM (mesure consignée au journal) |
| P41.6.3 | `NightClock` (`:core`) : la nuit choisie par la question 6 de `p41-relief` (fin du crépuscule, coucher), heure choisie, heure confiée (P41.8), marge (question 2), la plus tôt ; jour et nuit polaires ; minuit. Utilise `SunDay` (P41.4.1), ou pose `fr.toolmap.core.sun` selon `docs/specs/relief-soleil-vue.md` si P41.6 passe avant | `NightClockTest` (spécification § 6) ; Chamonix le 8 décembre 2026 : 16:48 et 17:22 |
| P41.6.4 | `Turnaround` (`:core`) : heure de demi-tour par dichotomie, aller et retour, boucle, aller seulement, arrondi aux 5 min, états, hystérésis de 10 min, sans altitude | `TurnaroundTest` : l'exemple du § 2.4 donne 13:40 (calcul 13:43), « à 2,4 km d'ici, vers 1839 m » à l'allure apprise, 13:35 et 13:25 avec 15 et 30 min de marge, et « quitter le sommet avant 14:15 » à la règle DIN ; « trop tard » ; boucle ; moins de 5 ms par calcul sur une ligne de 2000 points (JVM) |
| P41.6.5 | L'allure apprise dans les écrans (question 4) : feuille de départ et pastille d'« Aller vers », résumé d'itinéraire, fiche d'une trace ; texte du repli DIN ; ligne « Allure de marche » de Réglages ▸ Repères ▸ Aller vers un point (image 9c) | Même durée sur les écrans pour une même ligne (test) ; rendus à côté des aperçus 1c, 3 et 9c validés |
| P41.6.6 | Affichage (question 1) ; ligne de retour de la feuille de départ (image 1c) ; bandeau « Maintenant » sous la pastille, dans le style de ceux du suivi ; notifications (canal des alertes, une fois par état, Réglages ▸ Alertes ▸ Vibration et Son) ; ligne de la notification « ToolMap est actif en arrière-plan » | Rendus des trois couleurs, de la feuille de départ et du bandeau à côté des aperçus 1c et 3 à 6 validés ; sur l'émulateur, « Aller vers » avec des positions simulées (`adb emu geo fix`) : la notification part une fois à H − 30 min et une fois à H (journal), capture |
| P41.6.7 | Feuille « Heure de demi-tour » (image 7 : nuit, marge, compter le retour, allure) et Réglages ▸ Alertes (image 9, question 14) ; choix retenus d'une sortie à l'autre | Rendus ; d'anciens réglages sans ces champs se lisent avec les valeurs par défaut (test) |
| P41.6.8 | Source « Derrière les crêtes » (après P41.4 : `Horizon`, `TerrainSun.lastDirectSun`) ; repli sur le coucher sans altitudes, dit dans la feuille | Test avec un horizon synthétique ; sans altitudes, le coucher et la mention |

### P41.7 — Revenir par le même chemin

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.7.0 | Reproduire le défaut du suivi sur la trace en cours (spécification § 3.4) : « Arrivée » tout de suite, « Arrivé » à 45 % après « Sens inverse » | Sur l'émulateur, enregistrement avec des positions simulées puis « Suivre cette trace » sur la trace en cours, avant et après « Sens inverse » : reproduit ou non, cause trouvée et consignée au journal ; test de `TrackFollower` ou d'`AlertEngine` qui échoue avant la correction ; correction décidée avec l'utilisateur |
| P41.7.1 | `FollowRef.untilMillis` (`:core`) ; au chargement (`AlertController.loadFollow`), seuls les points d'heure ≤ `untilMillis` ; état d'arrivée neuf | `FollowRefTest` : champ lu et écrit, ancien JSON sans le champ lu comme avant ; test du filtrage ; pas d'arrivée annoncée au lancement ; état retrouvé après l'arrêt du processus |
| P41.7.2 | Entrée(s) selon la question 5, et depuis l'alerte de demi-tour ; « Aller vers » arrêté, autre suivi remplacé (message) ; pastille « Retour au départ » sans « Sens inverse », avec l'heure de retour (P41.6) ; jamais « Inverser le sens » | Rendus à côté des aperçus 11, 13 et 14 validés ; sur l'émulateur, enregistrement de positions simulées, « Revenir par le même chemin » : écart signalé à 50 m, arrivée au départ, l'enregistrement continue ; captures |
| P41.7.3 | Selon la question 6 : A, `SpurCutter` (culs-de-sac seulement : aller puis retour à moins de 15 m, en sens contraires) ; C, coupe des boucles ; B, rien | `SpurCutterTest` : le crochet du Lac Vert sauté (5,90 km au lieu de 6,54), des lacets serrés et une boucle jamais coupés |

### P41.8 — Heure de retour confiée à un veilleur

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.8.1 | Trame `OUTING` (17) dans `:core` : codec, fusion des deux moitiés, états définitifs ; gardée dans `b/w/p<id>` et rejouée (`MeshNode`) ; effacée 24 h après la clôture (7 jours au plus après une alarme) ; jetée sans ticket par une version qui ne la connaît pas | `OutingWireTest`, `MeshNodeOutingTest` ; l'exemple tient en 247 octets avant scellement (mesuré par le test) ; règles du serveur inchangées, vérifié avec l'émulateur Firebase (`scripts/firebase-emulator-test.sh`) |
| P41.8.2 | Chez le randonneur : feuille « Confier ma sortie » (images 19 et 20), entrée (question 7), bloc « Ma sortie » (image 21), action « Terminer la sortie » de la notification, rappels locaux, « Changer l'heure », « Annuler la sortie » ; mots selon la question 13, fin de sortie selon la question 12 | Rendus à côté des aperçus validés ; entre deux émulateurs : « Envoyé · en attente de son téléphone » puis « ✓ Confiée à Galaxy A54, reçue à … » |
| P41.8.3 | Chez le veilleur (même « À l'écoute ») : réception et notification (image 22b), alarme `setAlarmClock` (repli `setAndAllowWhileIdle` sans l'autorisation, signalé au randonneur), réglée de nouveau au démarrage, après une mise à jour et au changement d'heure ; bloc « Vous veillez sur … » à la place de « Ma sortie » (image 22) ; « Je ne peux pas » | `OutingAlarmTest` (Robolectric, `ShadowAlarmManager`) : alarme à retour + marge, de nouveau après `BOOT_COMPLETED`, approchée sans l'autorisation ; sur l'émulateur, l'alarme sonne écran verrouillé (capture) ; arrêt forcé : comportement constaté et consigné |
| P41.8.4 | L'alarme (question 10) : canal « Veille des sorties » (`USAGE_ALARM`), plein écran si `canUseFullScreenIntent()`, sinon notification insistante (`FLAG_INSISTENT`) ; « Je m'en occupe », « Sortie terminée », « Reporter 30 min » ; indépendante du choix « Silencieux / Alerte » | Rendus des images 23 et 24 ; émulateur Android 14 ou plus, avec et sans l'autorisation de plein écran ; la sonnerie s'arrête au premier bouton touché |
| P41.8.5 | « Que faire » (image 25) et texte du 112 (`RescueScript`, `:core`, coordonnées par `CoordinateFormat` : degrés décimaux puis degrés, minutes, secondes ; champs absents omis) ; `ACTION_DIAL` | `RescueScriptTest` : l'exemple de l'image 25 au caractère près, sans téléphone, sans dernière position ; le manifeste ne demande pas `CALL_PHONE` (test) |
| P41.8.6 | Le groupe (question 11) et la position pendant la sortie (question 9) | `MeshNodeOutingTest` : les autres membres sonnent 15 min après le veilleur, pas si « Je m'en occupe » ou « Sortie terminée » est reçu avant ; position envoyée toutes les 5 min partage coupé (test du service) |
| P41.8.7 | Essai par l'utilisateur sur deux téléphones (§ 4, points 1 à 6) | Consigné au journal : alarme après une nuit écran éteint, économiseur du fabricant, silencieux et « Ne pas déranger », autorisations Android 14 et plus, batterie |

## 7. Décisions d'architecture proposées (sans numéro)

1. **Allure de marche apprise.** La forme de la règle DIN 33466 est gardée ; ses trois vitesses deviennent
   personnelles, par activité (médiane pondérée par le temps des rapports « temps réel / temps DIN » de tronçons de
   200 m), avec les pauses habituelles et le rythme du jour. Une seule allure pour tous les temps de marche de
   ToolMap (selon la question 4), réglée à côté du profil d'« Aller vers », repli DIN dit à l'écran. Écarté : un
   modèle plus riche (régression sur la pente) : moins lisible, et dix traces ne le nourrissent pas.
2. **Heure de la nuit.** `NightClock` (`:core`) choisit entre la fin du crépuscule civil et le coucher (`SunDay`,
   P41.4.1 ; le choix par défaut est celui de la question 6 de `p41-relief`), une heure choisie, l'heure confiée au
   veilleur et, avec P41.4, le dernier soleil derrière les crêtes, moins une marge. Une seule brique du soleil dans
   `fr.toolmap.core.sun`, partagée avec P41.4 et P41.16.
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

## 10. Vu en passant (code d'aujourd'hui)

- **Durée coupée en deux dans la pastille d'« Aller vers »** : « 3,06 km par les chemins · ↑ 421 m · 1 h » puis
  « 47 » à la ligne (image 1), comme sur la capture réelle `aller-vers-pastille.jpg` (« 4 h » / « 04 »). Une espace
  insécable dans les durées l'éviterait ; c'est un changement visible, donc à montrer en aperçu d'abord (hors P41).
- **Arrivée du suivi sur la trace en cours** : point 8, tâche P41.7.0.

## 11. Pour l'essai sur l'émulateur (session maître)

**CI** : run 48160529526 (commit 65502b1, tout le code de la branche : `OutingSceneRenderTest` et `OutingParts`) en
cours au moment d'écrire. Les commits suivants ne changent que la documentation (`[skip ci]`). Le run 48098011706 de
la première version (c671569, rapport seulement) avait échoué en 28 s avant toute compilation : le plugin Kotlin
2.4.20 introuvable dans les dépôts depuis le runner (incident de réseau) ; le run d'avant, même code, était vert
(48091510808).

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
