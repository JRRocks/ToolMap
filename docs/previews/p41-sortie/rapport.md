# P41.6, P41.7, P41.8 — Sortie : rapport de la conception

Session cloud `p41-sortie`, 2026-12-08, branche `claude/gifted-bell-dgm6e5` (partie de
`conception/groupes-hierarchiques`, marqueur `.conception-privee` gardé). Consigne : `docs/BRIEF-p41-sortie.md` ;
propositions d'origine : `docs/plan-propositions-2026-12.md` § 3.4 (N4, A8, N8). Aucun code de l'application n'est
écrit : spécification, aperçus, questions, et des tests de rendu (`src/test`) qui ne servent qu'aux aperçus.

## 1. Ce que j'ai fait

| Fichier | Contenu |
|---|---|
| `docs/specs/sortie.md` | La spécification : ce qui existe (lu dans le code), allure apprise, heure de la nuit, calcul et états de l'heure de demi-tour, retour par le même chemin, sortie confiée (feuille, veilleur, alarme, « Que faire », texte du 112), trame `OUTING`, cas limites, autorisations, vie privée, vérifications |
| `docs/previews/p41-sortie/index.html` et `img/01…25-*.png` | 25 aperçus : état actuel, proposé, variantes. PNG d'un téléphone de 402 px CSS, dessinés à ×2 |
| `docs/previews/p41-sortie/rendus/` | 8 rendus du code d'aujourd'hui (Robolectric), montrés tels quels ou découpés |
| `docs/previews/p41-sortie/carte.svg` | La carte inventée des aperçus (courbes de niveau, lacs, forêts, sentier, parking) |
| `docs/previews/p41-sortie/questions.md` | 14 questions, recommandation en premier, image à regarder |
| `app/src/test/kotlin/fr/toolmap/navigate/GuidanceRenderTest.kt` | Rendus des pastilles « Vers … » (`TargetHud`) et « Suivi : … » (`FollowHud`), de jour et de nuit, en français |
| `app/src/test/kotlin/fr/toolmap/settings/OutingBeforeRenderTest.kt` | Rendus en français de Réglages ▸ Alertes, de la puce d'enregistrement ouverte, de la fenêtre « Enregistrer une trace », du menu Position pendant une marche et de l'écran du partage dans un groupe |
| `tools/sortie/demi_tour.py` | Prototype du calcul : allure DIN ou apprise, soleil (algorithme de la NOAA), heure de demi-tour par dichotomie |
| `tools/sortie/carte.py` | Générateur de `carte.svg` |
| `tools/sortie/captures.cjs` | Captures PNG de chaque téléphone de `index.html` (Playwright) |

Rien n'est touché dans les sources de l'application (`app/src/main`, `core/`, `data/`, `p2p/`, `engine/`), ni dans
Gradle, `version.properties`, le journal, le plan ou les décisions. Les deux tests de rendu sont sautés sans
`-Ptoolmap.renders=<dossier>` : dans `./gradlew check`, ils ne font que compiler.

**D'où viennent les images** (dit aussi sous chacune) :
- **rendus du code** d'aujourd'hui : images 1 et 2 (pastilles), 8 (Réglages ▸ Alertes), 10 (menu Position), 12 (puce
  d'enregistrement ouverte), 15 (écran du partage) ; ils servent aussi de fond aux images 9, 11, 13 et 16 à 23 ;
- **reconstitutions** d'après le code Compose : la carte, la barre du bas, la puce d'enregistrement fermée (d'après
  son rendu), l'écran du partage vu du veilleur (image 22) ;
- **proposé** : dessins HTML et SVG posés sur ces fonds.

Les rendus des tests existants `ShareRenderTest` et `PositionRenderTest` sortaient en partie en anglais (« 4 minutes
ago », « 4.82 km » : langue par défaut de Robolectric). `OutingBeforeRenderTest` refait ces deux écrans avec leurs
exemples, en français ; la comparaison pixel à pixel montre que seuls ces textes changent.

**Commits** (préfixe `[P41.6–8]`, `[P41.6]` ou `[P41.8]`) : spécification, prototype et rendu des pastilles ; aperçus
des 25 écrans ; spécification alignée sur les aperçus ; textes neutres pour le retour ; questions ; heure de la nuit
alignée sur `p41-relief` ; rapport.

## 2. Sources consultées

**Code de ToolMap** (lu le 2026-12-08) :
- temps de marche : `core/src/main/kotlin/fr/toolmap/core/track/TrackStats.kt` (`estimateWalkMillis`, règle
  DIN 33466) ;
- « Aller vers » : `core/src/main/kotlin/fr/toolmap/core/route/GoTo.kt`,
  `app/src/main/kotlin/fr/toolmap/navigate/TargetHud.kt`, `app/src/main/kotlin/fr/toolmap/navigate/GoToService.kt` ;
- suivi de trace et alertes : `core/src/main/kotlin/fr/toolmap/core/alert/AlertState.kt` (`FollowRef`),
  `core/src/main/kotlin/fr/toolmap/core/alert/TrackFollower.kt`,
  `core/src/main/kotlin/fr/toolmap/core/alert/AlertEngine.kt`,
  `app/src/main/kotlin/fr/toolmap/alert/AlertController.kt`, `app/src/main/kotlin/fr/toolmap/alert/FollowHud.kt`,
  `app/src/main/kotlin/fr/toolmap/alert/AndroidAlertNotifier.kt` ;
- enregistrement : `app/src/main/kotlin/fr/toolmap/record/RecordingController.kt`,
  `app/src/main/kotlin/fr/toolmap/record/RecordingPanel.kt` (`RecordingChip`),
  `app/src/main/kotlin/fr/toolmap/record/RecordStartDialog.kt` ;
- menu Position : `app/src/main/kotlin/fr/toolmap/map/PositionMenu.kt` ;
- partage : `app/src/main/kotlin/fr/toolmap/share/ShareScreen.kt`,
  `app/src/main/kotlin/fr/toolmap/share/ShareComponents.kt`, `core/src/main/kotlin/fr/toolmap/core/p2p/Wire.kt`
  (`MsgType`), le manifeste (autorisations déjà demandées) ;
- spécifications : `docs/specs/routing.md` § 8 bis, `docs/specs/p2p-sharing.md`, `docs/specs/firebase-relay.md`,
  `docs/specs/problems.md`, `docs/specs/release.md`.

**Library** : https://github.com/JRRocks/Library (`INDEX.md`), et la brique `astro-soleil-lune`
(https://github.com/JRRocks/Library/blob/main/moteurs/astro-soleil-lune/README.md, 🟡, 13 tests) :
`SolarCalculator.calculate(date, latitude, longitude, zone)` → lever, coucher, midi solaire, jour et nuit polaires,
algorithme de la NOAA, zénith 90,833°. **Ce qu'elle a donné** : l'interface convient ; il lui manque le crépuscule
(zénith 96°). La session `p41-relief` la reprend, itérée, dans `fr.toolmap.core.sun` (`SunDay`, avec le crépuscule
civil) : P41.6 s'en servira au lieu d'en faire une deuxième copie. Le prototype `tools/sortie/demi_tour.py` refait le
même calcul en Python pour l'exemple.

**Autres sessions** (branches lues le 2026-12-08) : `p41-relief`, `docs/specs/relief-soleil-vue.md` § 11.1 et sa
question 6 (même question que ma question 2) ; `p41-interface`, `rapport.md` § 10 (une seule brique du soleil dans
`:core`) ; `p41-sans-reseau` (rien sur la sortie confiée à ce jour).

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

**Prototype** (`python3 tools/sortie/demi_tour.py`, sortie inventée : 45° N 6° E, 8 décembre 2026, il est 12:05,
5,2 km et 520 m de montée faits, sommet à 3,06 km et 421 m de montée) :

| | Sommet | Retour au parking par le sommet | Demi-tour (coucher 16:54) | Demi-tour (crépuscule 17:27) |
|---|---|---|---|---|
| Règle DIN 33466 | 1 h 47 (13:52) | 3 h 00 (16:52) | quitter le sommet avant 13:50 (calcul 13:53) | 14:25 (calcul 14:27) |
| Allure apprise (plat 4,2 km/h, montée 330 m/h, descente 480 m/h, pauses 12 %, 15 % plus lent ce jour) | 2 h 07 (14:11) | 3 h 48 (17:59) | **13:30** (calcul 13:33), à 2,1 km d'ici, vers 1 945 m | 13:50 (calcul 13:53), à 2,6 km, vers 2 010 m |

Les heures des aperçus en viennent, à la minute près : demi-tour 13:30, sommet 14:12 (12:05 + 2 h 07 affichés ; le
calcul donne 14:11), retour vers 16:50 en repartant à 13:30, 18:00 par le sommet. La session `p41-relief` trouve 16:48
et 17:22 pour le coucher et le crépuscule au centre de Chamonix le même jour, cohérent avec 16:54 et 17:27 à 45° N 6° E.

**Rendus** : `OutingBeforeRenderTest` (5 tests, 6 images) en 17 à 24 s, démon Gradle chaud. **Aperçus** : 25 PNG,
9,3 Mo pour tout le dossier.

**Trame `OUTING`**, calculée sur la table de la spécification (§ 4.5 ; rien n'est codé, donc rien n'est mesuré) :
86 octets de champs fixes, ≈ 245 octets pour la sortie de l'exemple, 886 au plus sans tracé ; la case du serveur en
accepte 17 000 caractères.

**Non mesuré** (à mesurer dans les tâches) : le coût du calcul de l'heure de demi-tour (attendu : quelques
millisecondes, une dichotomie de 40 pas sur des lignes de quelques centaines de points), celui de l'apprentissage de
l'allure, et le coût en batterie de la position toutes les 5 min.

**CI de la branche** : run 48081896715 (commit 09919fe, avec `GuidanceRenderTest`) vert en 31 min : compilation,
tests, contrôle sur émulateur, sans publication (marqueur `.conception-privee`). Les runs suivants ont été annulés par
le push suivant ; état du dernier : § 9.

## 4. Ce que je n'ai pas pu vérifier

**Sans émulateur** (pas de KVM dans le conteneur) : rien n'a tourné sur un écran Android ; les aperçus sont des
rendus Robolectric, des reconstitutions et des dessins. Les rendus Robolectric approchent les polices et la densité
d'un téléphone ; l'heure du nom proposé dans la fenêtre « Enregistrer une trace » (image 18) est celle du rendu.

**À vérifier sur de vrais téléphones** (par l'utilisateur, tâche P41.8.7) :
1. l'alarme du veilleur après des heures écran éteint (veille profonde d'Android), avec l'économiseur de batterie du
   fabricant (Samsung, Xiaomi : leurs mises en veille vont plus loin que celle d'Android) ;
2. la demande « Alarmes et rappels » sur Android 14 et plus, et le retard réel d'une alarme approchée sans elle ;
3. le plein écran sur Android 14 et plus : ToolMap est installé depuis l'APK de GitHub, pas depuis Google Play, qui
   est celui qui retire l'autorisation ; ce que fait le téléphone de l'utilisateur est à voir, le repli aussi ;
4. la sonnerie d'alarme en mode silencieux et en « Ne pas déranger », selon le fabricant ;
5. le coût en batterie de la position toutes les 5 min quand le partage est coupé (question 9) ;
6. deux téléphones par le vrai serveur de coordination : délai de la sortie, réponse « alarme réglée », veilleur hors
   réseau qui revient ;
7. la justesse de l'allure apprise sur de vraies traces de l'utilisateur (aucune ici : elles sont privées) ;
8. le dernier soleil derrière les crêtes à un vrai point d'arrivée (après P41.4).

**Non vérifiable** : l'usage du texte « Quoi dire au 112 » par un opérateur ; aucun appel n'a été fait, évidemment.

## 5. Tâches proposées

L'ordre suit les dépendances. Toute tâche qui touche l'écran commence par l'aperçu validé (les images de ce dossier
après les choix), et finit par la capture de l'émulateur à côté de lui (règle du projet).

### P41.6 — Heure limite de demi-tour

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.6.1 | `PaceLearner` et `PaceModel` (`:core`) : tronçons de 200 m, classes de pente, médiane pondérée par le temps, pauses, rythme du jour, bornes, repli DIN (spec § 2.2) | `PaceLearnerTest` : les vitesses d'une trace synthétique retrouvées à 2 % près ; une pause de 20 min sort du temps de déplacement ; une classe sous 20 min garde la vitesse DIN ; un tronçon à 60 km/h ne change pas la médiane ; rythme du jour borné entre 0,7 et 1,6 |
| P41.6.2 | Allure rangée dans `files/pace.json` (`:data`), recalculée en arrière-plan à la fin d'un enregistrement et quand la liste des traces change | Fichier absent ou abîmé : règle DIN, signalé par `Problems.expected` ; 10 traces de 5 000 points apprises en moins de 200 ms sur la JVM (mesure consignée au journal) |
| P41.6.3 | `NightClock` (`:core`) : coucher, crépuscule civil, heure choisie, heure confiée (P41.8), marge, la plus tôt ; jour et nuit polaires ; minuit. Utilise `SunDay` (P41.4.1), ou pose `fr.toolmap.core.sun` selon `docs/specs/relief-soleil-vue.md` si P41.6 passe avant | `NightClockTest` (spec § 6) |
| P41.6.4 | `Turnaround` (`:core`) : heure de demi-tour par dichotomie, aller et retour, boucle, aller seulement, arrondi aux 5 min, états, hystérésis de 10 min, sans altitude | `TurnaroundTest` : l'exemple du § 2.4 donne 13:30 (calcul 13:33), « à 2,1 km d'ici, vers 1 945 m » à l'allure apprise et « quitter le sommet avant 13:50 » à la règle DIN ; « trop tard » ; boucle ; moins de 5 ms par calcul sur une ligne de 2 000 points (JVM) |
| P41.6.5 | L'allure apprise dans les écrans (question 4) : pastille d'« Aller vers », résumé d'itinéraire, fiche d'une trace ; texte du repli DIN | Même durée sur les trois écrans pour une même ligne (test) ; rendus à côté des aperçus validés |
| P41.6.6 | Affichage (question 1), bandeau « Maintenant », notifications (canal des alertes, une fois par état), ligne de la notification écran éteint | Rendus des trois couleurs et du bandeau à côté des aperçus 3 à 6 validés ; sur l'émulateur, « Aller vers » avec des positions simulées (`adb emu geo fix`) : la notification part une fois à H − 30 min et une fois à H (journal), capture |
| P41.6.7 | Détail « Heure de demi-tour » (image 7) et Réglages ▸ Alertes (image 9, question 14) ; choix retenus d'une sortie à l'autre | Rendus ; d'anciens réglages sans ces champs se lisent avec les valeurs par défaut (test) |
| P41.6.8 | Source « Dernier soleil, derrière les crêtes » (après P41.4 : `Horizon`, `TerrainSun.lastDirectSun`) ; repli sur le coucher sans altitudes, dit dans le détail | Test avec un horizon synthétique ; sans altitudes, le coucher et la mention |

### P41.7 — Revenir par le même chemin

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.7.1 | `FollowRef.untilMillis` (`:core`) ; au chargement (`AlertController.loadFollow`), seuls les points d'heure ≤ `untilMillis` | `FollowRefTest` : champ lu et écrit, ancien JSON sans le champ lu comme avant ; test du filtrage ; état retrouvé après l'arrêt du processus |
| P41.7.2 | Entrée(s) selon la question 5, et depuis l'alerte de demi-tour ; « Aller vers » arrêté, autre suivi remplacé (message) ; pastille « Retour au départ » sans « Sens inverse », avec l'heure de retour (P41.6) | Rendus à côté des aperçus 11, 13 et 14 validés ; sur l'émulateur, enregistrement de positions simulées, « Revenir par le même chemin » : écart signalé à 50 m, arrivée au départ, l'enregistrement continue ; captures |
| P41.7.3 | Seulement si la question 6 est B : coupe des boucles où la trace se recroise à moins de 15 m | `LoopCutterTest` : une trace avec un aller-retour vers un point de vue et une boucle |

### P41.8 — Heure de retour confiée à un veilleur

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.8.1 | Trame `OUTING` (17) dans `:core` : codec, fusion des deux moitiés, états définitifs ; gardée dans `b/w/p<id>` et rejouée (`MeshNode`) ; effacée 24 h après la clôture (7 jours au plus après une alarme) ; jetée sans ticket par une version qui ne la connaît pas | `OutingWireTest`, `MeshNodeOutingTest` ; l'exemple tient en ≈ 245 octets avant scellement (mesuré par le test) ; règles du serveur inchangées, vérifié avec l'émulateur Firebase (`scripts/firebase-emulator-test.sh`) |
| P41.8.2 | Chez le randonneur : feuille « Confier ma sortie » (images 19 et 20), entrée (question 7), carte « Ma sortie » (image 21), action de la notification, rappels locaux, « Changer l'heure », « Annuler la sortie » ; mots selon la question 13, retour annoncé selon la question 12 | Rendus à côté des aperçus validés ; entre deux émulateurs : « Envoyé · en attente de son téléphone » puis « ✓ Alarme réglée » |
| P41.8.3 | Chez le veilleur : réception, alarme `setAlarmClock` (repli `setAndAllowWhileIdle` sans l'autorisation, signalé au randonneur), réglée de nouveau au démarrage, après une mise à jour et au changement d'heure ; carte « Vous veillez » (image 22) ; « Je ne peux pas » | `OutingAlarmTest` (Robolectric, `ShadowAlarmManager`) : alarme à retour + marge, de nouveau après `BOOT_COMPLETED`, approchée sans l'autorisation ; sur l'émulateur, l'alarme sonne écran verrouillé (capture) ; arrêt forcé : comportement constaté et consigné |
| P41.8.4 | L'alarme (question 10) : canal « Veille des sorties » (`USAGE_ALARM`), plein écran si `canUseFullScreenIntent()`, sinon notification insistante (`FLAG_INSISTENT`) ; « Je m'en occupe », « De retour », « Reporter de 30 min » | Rendus des images 23 et 24 ; émulateur Android 14 ou plus, avec et sans l'autorisation de plein écran ; la sonnerie s'arrête au premier bouton touché |
| P41.8.5 | « Que faire » (image 25) et texte du 112 (`RescueScript`, `:core` : degrés décimaux et degrés-minutes-secondes, champs absents omis) ; `ACTION_DIAL` | `RescueScriptTest` : l'exemple de l'image 25 au caractère près, sans téléphone, sans dernière position ; le manifeste ne demande pas `CALL_PHONE` (test) |
| P41.8.6 | Le groupe (question 11) et la position pendant la sortie (question 9) | `MeshNodeOutingTest` : les autres membres sonnent 15 min après le veilleur, pas si « Je m'en occupe » ou « De retour » est reçu avant ; position envoyée toutes les 5 min partage coupé (test du service) |
| P41.8.7 | Essai par l'utilisateur sur deux téléphones (§ 4, points 1 à 6) | Consigné au journal : alarme après une nuit écran éteint, économiseur du fabricant, silencieux et « Ne pas déranger », autorisations Android 14 et plus, batterie |

## 6. Décisions d'architecture proposées (sans numéro)

1. **Allure de marche apprise.** La forme de la règle DIN 33466 est gardée ; ses trois vitesses deviennent
   personnelles, par activité (médiane pondérée par le temps des rapports « temps réel / temps DIN » de tronçons de
   200 m), avec les pauses habituelles et le rythme du jour. Une seule allure pour tous les temps de marche de
   ToolMap (selon la question 4), repli DIN dit à l'écran. Écarté : un modèle plus riche (régression sur la pente) :
   moins lisible, et dix traces ne le nourrissent pas.
2. **Heure de la nuit.** `NightClock` (`:core`) choisit entre le coucher et le crépuscule civil (`SunDay`, P41.4.1),
   une heure choisie, l'heure confiée au veilleur et, avec P41.4, le dernier soleil derrière les crêtes. Une seule
   brique du soleil dans `fr.toolmap.core.sun`, partagée avec P41.4 et P41.16.
3. **Retour par le même chemin = le suivi de trace d'aujourd'hui sur un instantané** (`FollowRef.untilMillis`), et non
   un nouveau guidage ni une copie de la trace : rien de plus à stocker, état retrouvé après l'arrêt du processus,
   alertes d'écart et d'arrivée reprises telles quelles.
4. **Sortie confiée.** Nouveau type de trame `OUTING` (17), gardé sur le serveur de coordination dans `b/w/p<id>`
   (règles publiées inchangées), à deux auteurs dont les révisions sont séparées ; l'alarme est réglée **dans le
   téléphone du veilleur**. Écartés : un minuteur sur le serveur (fonction Cloud : coût, dépendance, et le serveur
   devrait lire la sortie) ; un SMS automatique (P41.9 pourra porter l'état court).
5. **Autorisations de l'alarme.** `SCHEDULE_EXACT_ALARM` (pas `USE_EXACT_ALARM`, que Google Play réserve aux réveils
   et aux agendas) avec repli approché signalé ; `USE_FULL_SCREEN_INTENT` vérifiée par `canUseFullScreenIntent()`,
   repli `FLAG_INSISTENT` ; canal en `USAGE_ALARM` ; jamais `CALL_PHONE` (`ACTION_DIAL`).

## 7. Domaines réseau fermés

- **repo1.maven.org** : Robolectric télécharge lui-même son jar Android (`android-all-instrumented`, 200 Mo) au
  premier test ; ce téléchargement a échoué. Je l'ai pris sur le miroir de Maven Central de Google
  (`maven-central.storage-download.googleapis.com`, déjà utilisé par le hook de session pour Gradle) et j'ai lancé les
  tests avec `robolectric.offline=true` et `robolectric.dependency.dir` (script d'initialisation de Gradle hors du
  dépôt). La session `p41-relief` a rencontré le même refus.
- Joignables : github.com (Library, autres branches), developer.android.com, fonts.googleapis.com (Roboto des
  captures).

## 8. Pour refaire les images

```bash
export ANDROID_HOME=$HOME/android-sdk
./gradlew :app:testDebugUnitTest --tests '*OutingBeforeRenderTest*' --tests '*GuidanceRenderTest*' \
  -Ptoolmap.renders=/tmp/rendus
python3 -I tools/sortie/carte.py
node tools/sortie/captures.cjs
```

Les rendus vont ensuite dans `docs/previews/p41-sortie/rendus/` (mêmes noms). En session cloud, Robolectric a besoin du
jar hors ligne (§ 7). `captures.cjs` prend des préfixes pour ne refaire que quelques images (`node
tools/sortie/captures.cjs 21 25`).

## 9. Pour l'essai sur l'émulateur (session maître)

**CI** : run 48091510808 (commit ae2b419) vert en 31 min : style, lint, tests unitaires, APK de debug et de release,
contrôle sur émulateur ; publication sautée (`.conception-privee`). Ce commit contient tout le code de la branche (les
deux tests de rendu) ; les suivants ne changent que la documentation.

**État actuel à comparer aux écrans de l'application** (`docs/plan-propositions-2026-12.md` § 4) : la carte, les
chiffres, les noms et les heures des aperçus sont inventés ; la disposition et les textes fixes doivent correspondre.

| Image | Écran | Comment l'ouvrir |
|---|---|---|
| 1 | Pastille « Vers … » (`TargetHud`) | fiche d'un waypoint ▸ « Aller vers ce point » |
| 2 | Pastille « Suivi : … » (`FollowHud`) | fiche d'une trace ▸ « Suivre cette trace » |
| 8 | Réglages ▸ Alertes, réglages par défaut | menu principal ▸ Réglages ▸ Alertes |
| 10 | Panneau « Positionnement » pendant un enregistrement, dans un groupe (lignes du baromètre : seulement si le téléphone a le capteur) | bouton position de la barre du bas |
| 12 | Menu de la puce d'enregistrement | Positionnement ▸ Enregistreur de trace ▸ « Démarrer », puis toucher la puce en haut à droite |
| 15 | Partage de position, dans un groupe | Positionnement ▸ Partage de position |
| 18 (fond) | Fenêtre « Enregistrer une trace » (« Demander l'activité » allumé) | Positionnement ▸ Enregistreur de trace |

Les autres images sont des propositions : rien à comparer avant le code.

Conception prête, en attente des choix
