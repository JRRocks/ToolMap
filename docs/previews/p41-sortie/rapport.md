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

## 1. Ce que j'ai fait

| Fichier | Contenu |
|---|---|
| `docs/specs/sortie.md` | La spécification : ce qui existe (lu dans le code et vu sur les captures), allure apprise, heure à ne pas dépasser (le dernier soleil derrière les crêtes, et sans altitudes le coucher du soleil), calcul et états de l'heure de demi-tour, retour par le même chemin (et le défaut d'arrivée à reproduire), sortie confiée (feuille, veilleur, alarme, « Que faire », texte du 112), trame `OUTING`, cas limites, autorisations, vie privée, vérifications |
| `docs/previews/p41-sortie/index.html` | La galerie : les 42 images dans l'ordre, clair et sombre côte à côte, avec ce que chacune montre et la question qu'elle sert |
| `docs/previews/p41-sortie/img/` | 42 PNG de 822 × 1828 px (411 × 914 dp à ×2) : images 1 à 25, avec 1b, 1c, 5b, 7b, 9b, 9c, 14a, 14b et 22b, et une version sombre (`-nuit`) de 3 à 7 et de 21 à 23 |
| `docs/previews/p41-sortie/questions.md` | 15 questions, recommandation en premier, images à regarder |
| `docs/previews/p41-sortie/carte.svg` | La carte inventée des aperçus (courbes de niveau, lacs, forêts, sentier, parking), posée sur Chamonix |
| `app/src/test/kotlin/fr/toolmap/outing/OutingSceneRenderTest.kt` | 52 tests Robolectric : chaque écran à 411 × 914 dp (`w411dp-h914dp-xhdpi`), avec le vrai code d'aujourd'hui (`MapTopChrome`, `MapInfoBoxes`, `RecordingChip`, `TargetHud`, `FollowHud`, `GoToStartSheet`, `PositionMenuPanel`, `RecordStartDialog`, `SettingsScreen`, `MainPage` du partage, `MapBottomBar`…), et les morceaux proposés ; les popups et les fenêtres sont rendus à part avec leur place à l'écran |
| `app/src/test/kotlin/fr/toolmap/outing/OutingParts.kt` | Les morceaux proposés, faits des composants de l'application (`MapPill`, `GroupBlock`, `SettingRow`, `SwitchRow`, boutons et thème de ToolMap) : bande et puce de demi-tour, bandeau de la carte, feuille et frise, ligne de la feuille de départ, blocs « Ma sortie » et « Vous veillez », feuille « Confier ma sortie », écran d'alarme, « Que faire » ; l'écran verrouillé et ses notifications à la manière d'Android 16 ; le pointillé « NOUVEAU » |
| `tools/sortie/scenes.py` | La carte de chaque scène : `carte.svg` avec ce que ToolMap dessine par-dessus à ce moment (trace en cours, traînée, trace suivie, chemin d'« Aller vers », cible, position) |
| `tools/sortie/rasterise.cjs` | Ces cartes en PNG (Playwright), à la taille de l'écran |
| `tools/sortie/assemble.py` | L'assemblage : chaque morceau proposé posé dans son écran (une ligne insérée dans un panneau, une bande sous des chiffres, un bloc dans une page qui défile), les popups et les fenêtres à leur place, l'assombrissement derrière une feuille |
| `tools/sortie/rendus.sh` | Tout refaire en une commande (§ 9) |
| `tools/sortie/demi_tour.py` | Prototype du calcul : allure DIN ou apprise, soleil (algorithme de la NOAA ; le dernier soleil derrière les crêtes repris de `p41-relief`), heure de demi-tour par dichotomie (avec les marges de 15 et 30 min), et les chiffres de chaque image, avec et sans les altitudes du parking |
| `tools/sortie/carte.py`, `tools/sortie/trace.json` | Générateur de `carte.svg` ; le sentier en dp, sa longueur et ses repères, lus par `scenes.py` et par les tests |

Retirés de la première version : `GuidanceRenderTest`, `OutingBeforeRenderTest`, `tools/sortie/captures.cjs` et
`docs/previews/p41-sortie/rendus/` (remplacés par `OutingSceneRenderTest`), et les dessins HTML de `index.html`.

Rien n'est touché dans les sources de l'application (`app/src/main`, `core/`, `data/`, `p2p/`, `engine/`), ni dans
Gradle, `version.properties`, le journal, le plan ou les décisions (vérifié par `git diff` contre
`origin/conception/groupes-hierarchiques`). `OutingSceneRenderTest` est sauté sans `-Ptoolmap.renders=<dossier>` :
dans `./gradlew check`, il ne fait que compiler.

**Commits** (préfixe `[P41.6–8]`) de cette version : aperçus refaits à 411 dp avec le vrai code de l'écran (11c8fdd) ;
spécification refaite sur l'exemple de Chamonix et marge avant la nuit (65502b1) ; questions, galerie et rapport
(0b5e813, 88542a5) ; mise d'accord avec le dernier soleil derrière les crêtes (e93ddb6, § 5 bis) ; résultat de la CI et
fin du rapport (dernier commit, `[skip ci]`, § 11).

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
altitudes autour de ce point. » ; la question 7 du relief (les altitudes hors ligne) reste sans réponse.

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
faite 0,278), vers 1467 m, toujours 16:05, enregistrement 4 h 48, 8,35 km, ↑ 707 m, ↓ 282 m (image 14) ; avec le
crochet du Lac Vert, 5,35 km restants (0,254) et 16:14 (image 14b) ; sans les altitudes du parking, demi-tour avant
13:20, au parking à 16:40 (image 7b). Samedi 12 décembre (P41.8) : coucher 16:47, fin du crépuscule 17:22 ; départ 09:07,
sommet 13:32, au parking 17:00 ; dernière position à 16:42, à 0,74 km du parking, vers 1108 m.

**Trame `OUTING`**, calculée sur la table de la spécification (§ 4.5 ; rien n'est codé, donc rien n'est mesuré) :
86 octets de champs fixes, **247 octets** avant scellement pour la sortie de l'exemple (54 octets de description, 99
d'informations pour les secours, 8 pour la cible, un point), 894 au plus avec un point ; la case du serveur en accepte
17000 caractères.

**Rendus** : `bash tools/sortie/rendus.sh` complet (16 cartes, 52 tests et 72 rendus bruts, assemblage des 42 images)
en 28 s, démon Gradle chaud (Gradle 18 s). Relancé sur un dossier neuf, il redonne les 42 images du dépôt
octet pour octet (heures des membres fixées dans le test). **Aperçus** : 42 PNG, 8,8 Mo.

**Non mesuré** (à mesurer dans les tâches) : le coût du calcul de l'heure de demi-tour (attendu : quelques
millisecondes, une dichotomie de 40 pas sur des lignes de quelques centaines de points), celui de l'apprentissage de
l'allure, la lecture des altitudes et le calcul de l'horizon d'un point au départ (estimé d'après les bandes de
`p41-relief` à une quarantaine de tuiles d'altitude ; le calcul, ≈ 520 000 altitudes, y est mesuré à 28 à 36 ms en
Python), et le coût en batterie de la position toutes les 5 min.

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
8. le dernier soleil derrière les crêtes à un vrai point d'arrivée (après P41.4). Le 16:06 de l'exemple est celui
   que `p41-relief` a calculé sur le relief réel de Chamonix : je l'ai repris sans le recalculer ;
9. au parking, avec le réseau du jour, le temps de lecture des altitudes autour du point d'arrivée au lancement
   d'« Aller vers » (une quarantaine de tuiles, estimé).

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
| Spécification § 3.2, 3.3, 4.2, 5, 6 | Retour : 4,71 km restants à 13:55, au parking vers 16:05 (crochet : 5,35 km, 16:14) ; la sortie confiée garde la **nuit** (17:22) pour sa mise en garde sur la lampe ; liens avec `p41-relief` (question 6 tranchée, question 7 ouverte) ; `ReturnLimitTest` |
| Images | Refaites : 1c (ambre : retour après le dernier soleil), 3 à 7 et leurs versions sombres, 5b, 9, 14, 14a, 14b ; **nouvelle** : 7b (sans altitudes) ; icône du soleil couchant pour « Rentrer avant » ; frise avec la zone après le dernier soleil et la nuit, nommées sous l'axe ; « maintenant » dans les notifications (5b, 22b, 24). L'image 2 ne change que par le tremblé aléatoire de la trace dessinée |
| Questions | Introduction (choix fait), 1 à 4 et 6 (nouvelles heures), 2 (marge avant le dernier soleil), **15 (nouvelle)** : le repli sans altitudes |
| Prototype | `demi_tour.py` : le dernier soleil et ses marges en premier, les chiffres des images pour le dernier soleil et pour le repli ; `carte.py`, `scenes.py` : repères et scènes à 12:30, 13:00 et 13:55 |

## 6. Tâches proposées

L'ordre suit les dépendances. Toute tâche qui touche l'écran commence par l'aperçu validé (les images de ce dossier
après les choix), et finit par la capture de l'émulateur à côté de lui (règle du projet). `OutingSceneRenderTest`
peut servir de point de départ aux rendus des tâches.

### P41.6 — Heure limite de demi-tour

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.6.1 | `PaceLearner` et `PaceModel` (`:core`) : tronçons de 200 m, classes de pente, médiane pondérée par le temps, pauses, rythme du jour, bornes, repli DIN (spécification § 2.2) | `PaceLearnerTest` : les vitesses d'une trace synthétique retrouvées à 2 % près ; une pause de 20 min sort du temps de déplacement ; une classe sous 20 min garde la vitesse DIN ; un tronçon à 60 km/h ne change pas la médiane ; une trace sans heures (sens inversé) ignorée ; rythme du jour borné entre 0,7 et 1,6 |
| P41.6.2 | Allure rangée dans `files/pace.json` (`:data`), recalculée en arrière-plan à la fin d'un enregistrement et quand la liste des traces change | Fichier absent ou abîmé : règle DIN, signalé par `Problems.expected` ; 10 traces de 5000 points apprises en moins de 200 ms sur la JVM (mesure consignée au journal) |
| P41.6.3 | `ReturnLimit` (`:core`) : par défaut le dernier soleil derrière les crêtes au point d'arrivée (choix de l'utilisateur), sinon coucher, fin du crépuscule, heure choisie ; heure confiée (P41.8) ; marge (question 2) ; la plus tôt ; repli sans altitudes selon la question 15, horizon partiel, pas de soleil au point d'arrivée ; jour et nuit polaires ; minuit (spécification § 2.3). Utilise `SunDay` (P41.4.1), ou pose `fr.toolmap.core.sun` selon `docs/specs/relief-soleil-vue.md` si P41.6 passe avant ; l'horizon vient de P41.6.8 | `ReturnLimitTest` (spécification § 6) ; Chamonix le 8 décembre 2026 : coucher 16:48 et fin du crépuscule 17:22 ; dernier soleil sur un horizon synthétique (une crête de hauteur connue à l'ouest, heure vérifiée à la main) ; sans horizon : le coucher et la mention |
| P41.6.4 | `Turnaround` (`:core`) : heure de demi-tour par dichotomie, aller et retour, boucle, aller seulement, arrondi aux 5 min, états, hystérésis de 10 min (sauf changement de source), chemin sans altitudes | `TurnaroundTest` : l'exemple du § 2.4 avec le dernier soleil (16:06) donne 13:00 (calcul 13:00), « à 1,3 km d'ici, vers 1696 m » à l'allure apprise, 12:50 et 12:40 avec 15 et 30 min de marge, 13:20 (calcul 13:21) à la règle DIN ; avec le coucher (repli), 13:20 (calcul 13:24) ; « trop tard » ; boucle ; moins de 5 ms par calcul sur une ligne de 2000 points (JVM) |
| P41.6.5 | L'allure apprise dans les écrans (question 4) : feuille de départ et pastille d'« Aller vers », résumé d'itinéraire, fiche d'une trace ; texte du repli DIN ; ligne « Allure de marche » de Réglages ▸ Repères ▸ Aller vers un point (image 9c) | Même durée sur les écrans pour une même ligne (test) ; rendus à côté des aperçus 1c, 3 et 9c validés |
| P41.6.6 | Affichage (question 1) ; ligne de retour de la feuille de départ (image 1c) ; bandeau « Maintenant » sous la pastille, dans le style de ceux du suivi ; notifications (canal des alertes, une fois par état, Réglages ▸ Alertes ▸ Vibration et Son) ; ligne de la notification « ToolMap est actif en arrière-plan » | Rendus des trois couleurs, de la feuille de départ et du bandeau à côté des aperçus 1c et 3 à 6 validés ; sur l'émulateur, « Aller vers » avec des positions simulées (`adb emu geo fix`) : la notification part une fois à H − 30 min et une fois à H (journal), capture |
| P41.6.7 | Feuille « Heure de demi-tour » (image 7 : rentrer avant, marge, compter le retour, allure ; image 7b sans altitudes) et Réglages ▸ Alertes (image 9, question 14) ; icône du soleil couchant dans `SettingsIcons` ; choix retenus d'une sortie à l'autre | Rendus à côté des aperçus 7, 7b et 9 validés ; d'anciens réglages sans ces champs se lisent avec les valeurs par défaut (test) |
| P41.6.8 | L'horizon du point d'arrivée (après P41.4 : `Horizon.of`, `TerrainSun.lastDirectSun`) : calculé une fois au lancement d'« Aller vers » ou du suivi, altitudes lues en ligne par l'intercepteur ou dans la zone enregistrée (question 7 de `p41-relief`) ; repli selon la question 15, dit partout ; passage au dernier soleil quand les altitudes arrivent ; `Problems.expected("sortie.limit.relief", …)` | Test avec un relief synthétique absent, partiel, puis arrivé en cours de sortie (mots de la bande et de la feuille, alerte du nouvel état) ; sur l'émulateur, « Aller vers » hors ligne sans altitudes : la bande dit « coucher », capture à côté de l'aperçu 7b ; lecture et calcul de l'horizon d'un point mesurés et consignés au journal |

### P41.7 — Revenir par le même chemin

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.7.0 | Reproduire le défaut du suivi sur la trace en cours (spécification § 3.4) : « Arrivée » tout de suite, « Arrivé » à 45 % après « Sens inverse » | Sur l'émulateur, enregistrement avec des positions simulées puis « Suivre cette trace » sur la trace en cours, avant et après « Sens inverse » : reproduit ou non, cause trouvée et consignée au journal ; test de `TrackFollower` ou d'`AlertEngine` qui échoue avant la correction ; correction décidée avec l'utilisateur |
| P41.7.1 | `FollowRef.untilMillis` (`:core`) ; au chargement (`AlertController.loadFollow`), seuls les points d'heure ≤ `untilMillis` ; état d'arrivée neuf | `FollowRefTest` : champ lu et écrit, ancien JSON sans le champ lu comme avant ; test du filtrage ; pas d'arrivée annoncée au lancement ; état retrouvé après l'arrêt du processus |
| P41.7.2 | Entrée(s) selon la question 5, et depuis l'alerte de demi-tour ; « Aller vers » arrêté, autre suivi remplacé (message) ; pastille « Retour au départ » sans « Sens inverse », avec l'heure de retour (P41.6) ; jamais « Inverser le sens » | Rendus à côté des aperçus 11, 13 et 14 validés ; sur l'émulateur, enregistrement de positions simulées, « Revenir par le même chemin » : écart signalé à 50 m, arrivée au départ, l'enregistrement continue ; captures |
| P41.7.3 | Selon la question 6 : A, `SpurCutter` (culs-de-sac seulement : aller puis retour à moins de 15 m, en sens contraires) ; C, coupe des boucles ; B, rien | `SpurCutterTest` : le crochet du Lac Vert sauté (4,71 km restants à 13:55 au lieu de 5,35), des lacets serrés et une boucle jamais coupés |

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
2. **Heure à ne pas dépasser.** `ReturnLimit` (`:core`) vise par défaut le dernier soleil derrière les crêtes au
   point d'arrivée (choix de l'utilisateur du 2026-12-08 ; `Horizon` et `TerrainSun` de P41.4, horizon calculé une fois
   par sortie), sinon le coucher ou la fin du crépuscule (`SunDay`, P41.4.1), une heure choisie, l'heure confiée au
   veilleur, moins une marge. Sans altitudes autour du point d'arrivée : le coucher du soleil, toujours dit (question
   15). Une seule brique du soleil dans `fr.toolmap.core.sun`, partagée avec P41.4 et P41.16. Écartés : une marge fixe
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

## 10. Vu en passant (code d'aujourd'hui)

- **Durée coupée en deux dans la pastille d'« Aller vers »** : « 3,06 km par les chemins · ↑ 421 m · 1 h » puis
  « 47 » à la ligne (image 1), comme sur la capture réelle `aller-vers-pastille.jpg` (« 4 h » / « 04 »). Une espace
  insécable dans les durées l'éviterait ; c'est un changement visible, donc à montrer en aperçu d'abord (hors P41).
- **Arrivée du suivi sur la trace en cours** : point 8, tâche P41.7.0.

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

Conception prête, en attente des choix
