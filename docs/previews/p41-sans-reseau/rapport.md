# Rapport — conception « Sans réseau » : position reçue, position par SMS, radios LoRa (P41.9 à P41.11)

Session cloud `p41-sans-reseau`, 2026-12-08. Consigne : `docs/BRIEF-p41-sans-reseau.md` (branche
`conception/groupes-hierarchiques`) ; règles : `docs/plan-propositions-2026-12.md` §§ 2 et 3.5. Branche de travail :
`claude/nifty-fermi-ho7om1`, partie de `main` et avancée sur `origin/conception/groupes-hierarchiques` (avance rapide
réussie) ; marqueur `.conception-privee` gardé.

À lire avec : `questions.md` (23 questions), `index.html` et `img/` (aperçus), `docs/specs/sans-reseau.md` (spec).
Corrigé le même jour après l'essai des aperçus sur émulateur par la session principale : § 10. Choix de l'utilisateur du
2026-12-09, radio refaite pour MeshCore et questions 18 à 21 : § 15 ; images du SCAN 25 retirées et alerte par SMS aux
contacts choisis (question 22) : § 16 ; relecture de la session maître du 2026-12-09 (variantes dessinées, alerte par
SMS accordée à 22 A, ses états et son thème sombre, questions 18 à 22 pour la page de choix) : § 17 ; suite : § 18 ;
réponses du 2026-12-12 et lecture de la réponse 19 (question 23) : § 19 ; réponse à la question 23 : § 20. Les §§ 3,
4.2, 6 et 7 décrivent la conception du 2026-12-08, la spec est à jour.

## 1. Ce que j'ai fait

1. **Lu** `CLAUDE.md`, `docs/plan-propositions-2026-12.md` (§§ 2 et 3.5), `docs/PLAN.md` (P41), `docs/DECISIONS.md`,
   `docs/specs/p2p-sharing.md`, `docs/specs/firebase-relay.md`, et le code concerné : lecture des coordonnées
   (`CoordinateParser`, `GridReference`, `CoordinateQuery`, `SearchScreen`, `SearchViewModel`), liens (`PointLinks`,
   `CenterQuickMenu`, `AndroidManifest.xml`, `MainActivity`, `IncomingIntent`), partage (`Wire`, `MeshNode`, `Relay`,
   `ShareService`, `ShareScreen`), altitude (`TerrainElevation`), thème (`Theme.kt`, `Controls.kt`, `Grouped.kt`).
   Constat de départ : spec § 1.
2. **Cherché**, avec deux agents de recherche : (a) Android, SMS et liens (autorisations SMS d'une application installée
   hors boutique, liens cliquables dans les messageries, App Links, liens des applications de cartes, alphabet GSM, fin de
   la 2G et de la 3G, prix) ; (b) Meshtastic (accès par l'application, protocole Bluetooth, licences, taille des trames,
   temps d'antenne, chiffrement, matériel, portée). Synthèse : spec §§ 3 et 4 ; sources : § 3 ci-dessous et spec § 9.
3. **Mesuré** : longueur des SMS et taille des trames scellées (`tools/sans-reseau/longueurs.py`), temps d'antenne et
   rythme de la radio (`tools/sans-reseau/temps-antenne.py`), mesures des écrans sur les captures de l'émulateur (§ 4).
4. **Dessiné** 15 bandes d'aperçus (`index.html`), 43 écrans le 2026-12-08 (80 le 2026-12-12, § 2) : 11 « actuel »
   (captures de l'application sur l'émulateur, `docs/previews/p41-captures/`, dont une retouchée : la phrase tapée dans
   « Recherche ») et 32 proposés, dont des variantes pour l'écran du point reçu, le SMS reçu, la carte « Serveur
   injoignable » et l'envoi par la radio, et 3 en thème sombre. Écrans de 411 × 914 dp (PNG de 822 × 1828 px), faits sur
   les captures par `tools/sans-reseau/fonds.py` et `tools/sans-reseau/apercus.cjs` (Playwright et le Chromium du
   conteneur) : **le Master n'a pas d'image à faire**. Première version, le matin : 360 × 760 dp sur un fond de carte
   inventé et des rendus Robolectric, remplacée après l'essai sur émulateur (§ 10).
5. **Écrit** la spec `docs/specs/sans-reseau.md`, `questions.md` et ce rapport.

Rien d'autre n'a changé : ni code de l'application (le seul fichier sous `app/` est un test, hors de l'empreinte de
version), ni journal, plan, décisions, `version.properties` ou fichiers Gradle.

## 2. Fichiers livrés

État du 2026-12-13 (§ 20).

| Fichier | Contenu |
|---|---|
| `docs/specs/sans-reseau.md` | la spec : A4 (§ 2), N12 (§ 3), I1 (§ 4), liaisons lentes de `MeshNode` (§ 5), découpage (§ 6), vérifications sur téléphone (§ 7), décisions proposées (§ 8), sources (§ 9) |
| `docs/previews/p41-sans-reseau/index.html` | les aperçus et leurs explications |
| `docs/previews/p41-sans-reseau/img/` | 80 PNG de 822 × 1828 px, un par écran de `index.html` : `actuel-*` (15 : aujourd'hui, captures de l'émulateur et de P22, dont une en thème sombre ; `actuel-partage-android`, la feuille de partage d'Android, en schéma), `a4-*` (9), `n12-*` (39), `i1-*` (8) (proposés, variantes et non retenus), `*-sombre` (9 de plus, thème sombre) |
| `docs/previews/p41-sans-reseau/fonds/` | les fonds tirés des captures par `fonds.py` : la barre d'état sous le voile d'une fenêtre, sans son heure, et ses deux icônes de notification à part ; la barre d'état de la fiche d'un waypoint sans son heure, en clair et en sombre, et son bouclier noir et blanc (les captures centrées sur le point, `p41-captures/alpe-*.jpg`, servent telles quelles) ; la barre d'état du thème sombre, seule, sous le voile d'une fenêtre et sous celui d'une feuille ; la barre d'état sous le voile d'une feuille, en clair ; les heures repeintes (`heure-*.png`) ; les trois captures de l'alerte de P22 (`p22-alerte-*.jpg`) |
| `docs/previews/p41-sans-reseau/questions.md` | 23 questions : 1 à 17, avec les choix de l'utilisateur du 2026-12-09 ; 18 à 22, avec ses réponses du 2026-12-12 (la 21 posée avant la 20) ; 23, la lecture de la réponse 19, avec la réponse du 2026-12-12 (A) ; aucune question ouverte ; choix en lettres, recommandation en premier, images à regarder pour aujourd'hui et chaque variante |
| `docs/previews/p41-sans-reseau/rapport.md` | ce rapport |
| `tools/sans-reseau/longueurs.py` | longueur des SMS proposés, taille des trames scellées, coût d'une sortie |
| `tools/sans-reseau/temps-antenne.py` | temps d'antenne LoRa et rythme possible d'un groupe de radios |
| `tools/sans-reseau/fonds.py` | les fonds de `fonds/`, depuis les captures de l'émulateur |
| `tools/sans-reseau/apercus.cjs` | export des PNG depuis `index.html` |
| `app/src/test/kotlin/fr/toolmap/search/ReceivedTextRenderTest.kt` | rendu de « Recherche » avec des coordonnées seules, puis avec un message reçu ; sauté sans `-Ptoolmap.renders` |

## 3. Ce que propose la conception, et les sources principales

- **A4, une position reçue** (P41.10) : une seule analyse, dans `:core` (`PositionExtractor`), trouve les positions d'un
  texte (coordonnées écrites ; liens `geo:`, Google Maps, Apple Plans, OpenStreetMap, OsmAnd, Organic Maps, Waze et page
  ToolMap, décodés sans réseau) et laisse les analyseurs existants les valider ; quatre portes d'entrée (Partager, `geo:`,
  texte sélectionné, Recherche) ; une fiche « Position reçue » avec « Aller vers ce point » et « Enregistrer comme
  waypoint ». Aucune autorisation.
- **N12, version simple** (P41.9) : ToolMap écrit le SMS (heure, coordonnées, altitude, précision, lien d'une page ToolMap
  où la position reste après le « # »), l'application SMS du téléphone l'envoie : 140 caractères, 1 SMS, aucune
  autorisation.
- **N12, secours par SMS** (P41.9) : quand le serveur du groupe ne répond plus, la trame `POS` scellée du groupe part en
  SMS (130 caractères, 1 SMS) aux membres qui ont donné leur numéro ; à la réception, la position du membre se met à jour.
  Obstacle principal : l'autorisation SMS, qu'Android 15+ refuse à une application installée depuis le navigateur tant que
  l'utilisateur n'a pas « autorisé les paramètres restreints ».
- **I1, radios LoRa** (P41.11) : l'application Meshtastic n'ouvre plus ses radios aux autres applications (fermeture en
  2.7.14, juin 2026 ; retrait en 2.8.0, juillet 2026) : ToolMap devrait parler lui-même à la radio en Bluetooth, avec un
  petit codec écrit à neuf pour garder sa licence (tout Meshtastic est sous GPL-3.0). Rythme borné par le temps d'antenne :
  une position toutes les 2 min en LongFast pour un groupe de 5 radios.
- **Commun** : le SMS et la radio entrent dans `MeshNode` comme des « liaisons lentes » (un profil par liaison, pas de
  PING, une seule position en attente, relais vers le serveur une fois).

Sources principales (liste complète, avec ce qui n'a été lu que par extraits : spec § 9) :
- autorisations restreintes et Android 15 : https://developer.android.com/reference/android/Manifest.permission ,
  https://9to5google.com/2024/09/12/android-15-sideloaded-apps-restrictions/ ,
  https://www.androidauthority.com/android-15-restricted-settings-sideloading-3481098/ ;
- liens et ouverture dans une application : https://developer.android.com/training/app-links/verify-applinks ,
  https://developer.android.com/about/versions/12/web-intent-resolution , https://developer.chrome.com/docs/android/intents ,
  https://www.rfc-editor.org/rfc/rfc3986#section-3.5 , https://www.rfc-editor.org/rfc/rfc5870 ,
  https://gitlab.com/LineageOS/issues/android/-/issues/7167 ;
- SMS : https://developer.android.com/reference/android/telephony/SmsManager , https://en.wikipedia.org/wiki/GSM_03.38 ,
  https://www.arcep.fr/mes-demarches-et-services/consommateurs/fiches-pratiques/extinction-reseaux-mobiles-2g-3g.html ,
  https://developer.android.com/about/versions/17/behavior-changes-all ;
- Meshtastic : https://github.com/meshtastic/Meshtastic-Android/pull/5586 ,
  https://github.com/meshtastic/Meshtastic-Android/pull/5947 , https://github.com/meshtastic/meshtastic-sdk ,
  https://github.com/meshtastic/meshtastic-sdk/blob/main/docs/decisions/004-licensing.md ,
  https://github.com/meshtastic/meshtastic/blob/master/docs/development/device/client-api.mdx ,
  https://github.com/meshtastic/firmware/blob/develop/src/mesh/RadioInterface.cpp ,
  https://github.com/meshtastic/firmware/blob/develop/src/airtime.cpp ,
  https://github.com/meshtastic/meshtastic/blob/master/docs/about/overview/encryption/limitations.mdx ,
  https://github.com/meshtastic/meshtastic/blob/master/docs/hardware/devices/index.mdx ,
  https://github.com/meshcore-dev/MeshCore/blob/main/docs/companion_protocol.md .

## 4. Mesures

### 4.1 SMS (`python3 tools/sans-reseau/longueurs.py`)

Version simple, unités GSM 7 bits (cas courant / pire cas : position au sud-ouest, altitude à 4 chiffres, précision à
3 chiffres ; un SMS = 160 unités). Lettres de la question 4 et de l'aperçu `n12-3` :

| Forme | Unités | SMS |
|---|---|---|
| **A, page avec altitude, précision et heure** (recommandée) | 140 / 152 | 1 / 1 |
| B, page ToolMap, coordonnées seules | 122 / 132 | 1 / 1 |
| C, lien `geo:` | 90 / 100 | 1 / 1 |
| D, lien OpenStreetMap | 151 / 165 | 1 / 2 |
| E, texte seul | 69 / 75 | 1 / 1 |
| écarté, lien `toolmap://` | 101 / 111 | 1 / 1 |

Unités du SMS (question 17), cas courant avec le lien A : degrés décimaux et mètres 140 unités, 1 SMS ; degrés et
minutes (« 45° 05.526' N, 6° 04.218' E ») 150 caractères en Unicode, 3 SMS ; UTM (« 32T 269465 E 4997358 N ») 145,
1 SMS ; pieds (« alt. 5984 ft, précision 16 ft ») 143, 1 SMS ; degrés décimaux plus UTM 169, 2 SMS. Le calcul UTM de
`longueurs.py` (série de Snyder) donne le même résultat au mètre près que la série de Krüger, calculée à part.

Un seul « ° », « ± », « · », « ’ », « ç », « ê », « â », « î », « ô », « û » ou « œ » fait passer tout le SMS en
Unicode (70 caractères) : le message proposé n'en contient aucun.

Secours par SMS : trame scellée (`Wire.kt`) en base64url derrière « ToolMap : https://jrrocks.github.io/ToolMap/g# ».
Position (63 octets) : 130 unités, 1 SMS ; alerte sans texte (66 octets) : 134 unités, 1 SMS (141 avec « ALERTE
ToolMap : ») ; alerte avec 40 octets de texte (106 octets) : 188 unités, 2 SMS ; fin d'alerte (42 octets) : 102 unités,
1 SMS. Coût : 6, 4, 2 ou 1 SMS par heure et par destinataire au rythme de 10, 15, 30 ou 60 min, soit 32 SMS pour 8 h et
un destinataire au rythme proposé (15 min).

### 4.2 Radio (`python3 tools/sans-reseau/temps-antenne.py`)

Temps d'antenne d'une trame (formule de Semtech, préambule de 16 symboles, codage 4/5) :

| Charge LoRa | LongFast (défaut) | MediumFast | ShortFast |
|---|---:|---:|---:|
| 60 octets | 682 ms | 201 ms | 61 ms |
| 91 octets (position ToolMap) | 928 ms | 273 ms | 84 ms |
| 157 octets (la même, signée en 2.8) | 1 419 ms | 426 ms | 132 ms |

Pour 5 radios dont chaque trame est émise 5 fois au pire (auteur et relais), rythme le plus rapide sous 25 %
d'occupation du canal : une position toutes les 2 min en LongFast (19,3 %), 3 min si elle est signée (19,7 %) ; 30 s en
MediumFast (22,7 %), 1 min signée (17,8 %) ; 15 s en ShortFast. À 2 min en LongFast, ses propres positions font émettre
une radio 27,8 s par heure, 0,77 % de l'heure (limite européenne : 10 %).

### 4.3 Rendus et contrôles (commandes lancées)

Première version (le matin, remplacée depuis par les captures de l'émulateur ; § 10) :

- `./gradlew :app:testDebugUnitTest --tests '*PositionRenderTest*' --tests '*SearchRenderTest*' --tests '*TracksRenderTest*' --tests '*ShareRenderTest*' --tests '*CenterQuickMenuRenderTest*' -Ptoolmap.renders=<dossier>` :
  rouge au premier essai (Robolectric ne pouvait pas télécharger `android-all-instrumented` : Maven Central répondait 429) ;
  vert au second, avec `-Drobolectric.dependency.repo.url=https://maven-central.storage-download.googleapis.com/maven2`
  dans `JAVA_TOOL_OPTIONS` (BUILD SUCCESSFUL in 50s). Rendus repris : fiche et fenêtre d'un waypoint (`TracksRenderTest`),
  panneau « Positionnement » (`PositionRenderTest`), partage d'un groupe (`ShareRenderTest`).
- `./gradlew :app:testDebugUnitTest --tests '*ReceivedTextRenderTest*' -Ptoolmap.renders=<dossier>` : 2 tests, 0 échec
  (relancé pour ce rapport : BUILD SUCCESSFUL in 20s). Rendus : `actuel-recherche-coordonnees.png` (« 45.0921, 6.0703 »
  est trouvé) et `actuel-recherche-phrase.png` (la phrase « Rdv au parking 45.0921, 6.0703 à 8h » ne donne rien).
- `./gradlew spotlessCheck` : vert (après l'ajout du test).
- Taille des PNG contrôlée : 720 × 1520 px, sauf `actuel-nouveau-waypoint.png` (une fenêtre, 640 × 1400 px).

Version corrigée (après l'essai sur émulateur) :
- `python3 tools/sans-reseau/fonds.py` puis `node tools/sans-reseau/apercus.cjs` : 43 PNG écrits (pngquant présent) ;
  taille contrôlée : 822 × 1828 px pour les 43 ; aucune image de `img/` sans renvoi depuis `index.html`,
  `questions.md`, ce rapport ou la spec, aucun renvoi vers une image absente (script de contrôle, résultat vide).
- Mesures sur les captures (2,625 px par dp) : place et taille des fenêtres (320 dp), du voile (60 %), des cartes
  d'alerte du partage, des lignes des membres, des titres (Roboto de Chrome : espacement des lettres de −0,4 px pour
  retrouver la largeur des titres d'Android, ligne de base recalée de 2,3 dp) ; les écrans comparés à leurs captures
  par des planches côte à côte.
- `python3 tools/sans-reseau/longueurs.py` et `python3 tools/sans-reseau/temps-antenne.py` : relancés, chiffres repris
  ci-dessus.
- CI de la branche : chaque push lance « CI », qui annule le run du push précédent ; le run du dernier push était en
  cours quand je me suis arrêté. Aucune release possible : `.conception-privee` est à la racine.

Deuxième contre-essai (§ 11) :
- `python3 tools/sans-reseau/fonds.py` : 7 fichiers dans `fonds/` (dont 5 nouveaux : `barre-fiche-claire.png`,
  `barre-fiche-sombre.png`, `bouclier-noir.png`, `bouclier-blanc.png`, `icones-notification.png`) ; deux lancements de
  suite donnent les mêmes octets.
- `node tools/sans-reseau/apercus.cjs` : 43 PNG, 822 × 1828 px ; même contrôle des renvois que ci-dessus, résultat vide.
- Mesures sur les captures (2,625 px par dp), avant et après chaque retouche, sur des rendus à la même échelle : pastille
  de la carte (192,8 à 225,1 dp, `carte-pastille-partage.jpg`), lignes de « (vous) », champ et menu de « Recherche »
  (texte à 68,6 dp, menu de 157,0 à 395,4 dp, lignes de 48 dp), coins du panneau « Positionnement » (arrondis à partir
  de 798 dp), couleurs de la barre d'état sous une fenêtre (pétrole 9, 24, 31 ; batterie 24, 204, 71) ; contraste de
  « Envoyer une alerte au groupe » calculé selon WCAG (3,28:1 sur #11222A).

Fonds centrés sur le point (§ 11, points 3, 5, 6 et 15 ; captures du commit `41cde6e`) :
- `python3 tools/sans-reseau/fonds.py` : 6 fichiers dans `fonds/` (`carte-alpe.jpg` retiré) ; deux lancements de suite
  donnent les mêmes octets. `python3 tools/sans-reseau/longueurs.py` : mêmes longueurs qu'avant (140 pour le SMS A) ;
  seuls changent les textes d'exemple (1824 m) et les pieds (5984 ft au lieu de 6050).
- `node tools/sans-reseau/apercus.cjs` : 43 PNG, 822 × 1828 px ; même contrôle des renvois, résultat vide.
- Mesures sur les captures (2,625 px par dp) : fenêtres d'Android sans clavier centrées à 457 dp (centres à 456,95,
  457,14 et 457,14 dp dans `waypoint-modifier-dialogue.jpg`, `stockage-tout-effacer-confirmation.jpg`,
  `enregistrer-une-trace-dialogue.jpg`) ; « Nouveau waypoint » au point de 84,57 à 493,33 dp (centre 288,95, au milieu
  de ce que laisse le clavier, qui commence à 578 dp) ; texte des champs en Roboto 14 sans espacement (capitales de
  9,9 dp ; « Waypoint 1 », « 45.092100, 6.070298 » et « Gare du telepherique » à moins de 1 dp de la largeur de Roboto
  14), étiquette « Description » en Roboto 12 (espacement 0,4), bord du champ #B7C6CC (`outline` de `Theme.kt`), coins
  de 12 dp (`ToolMapShapes`) ; chasse des chiffres 7,81 dp ; chiffres des boîtes du GPS aux mêmes pixels dans
  `alpe-carte.jpg` et `carte-pastille-partage.jpg`. Rendus de `a4-3c`, `n12-1`, `a4-3b`, `a4-4b`, `n12-1b` et `n12-7d`
  comparés à leurs captures sur des planches à la même échelle.

## 5. Ce que je n'ai pas pu vérifier

### 5.1 Demande un vrai téléphone, des radios ou le terrain (spec § 7)

- **SMS** : que le SMS passe là où les données ne passent plus (lieux, opérateur, 4G avec ou sans VoLTE, 3G) ; que
  Google Messages et Samsung Messages rendent le lien `https://` cliquable sans le signaler ; l'autorisation SMS sur
  Android 15 ou 16 pour l'APK installé depuis le navigateur ; l'envoi écran éteint ; les retards ; un téléphone à deux
  SIM ; la réception automatique.
- **Position reçue** : quelles applications de messages proposent « Partager » sur un message ou la sélection d'un
  morceau de texte ; l'ouverture d'un lien `geo:` venu d'autres applications.
- **Radio** : l'association et le code de la radio achetée, la connexion écran éteint, la batterie du téléphone et de la
  radio, la portée à la main en montagne, la latence, le réglage du canal « ToolMap » par Bluetooth, le comportement en
  2.7 et en 2.8, la coexistence avec l'application Meshtastic.
- Pas d'émulateur dans une session cloud ; aucun code de l'application n'a changé, donc rien à y essayer. Les aperçus
  ont été comparés à l'application sur l'émulateur par la session principale, d'où les corrections du § 10.

### 5.2 Restés ouverts dans les sources

Android et SMS :
1. la liste exacte, dans AOSP, des autorisations couvertes par les « paramètres restreints » ;
2. si une mise à jour de ToolMap installée par lui-même (session de `PackageInstaller`) lève la restriction ;
3. le caractère du code 0x09 de la table GSM sur Android (« Ç » ou « ç ») ;
4. si Google Messages et Samsung Messages rendent `geo:` cliquable (le contraire est rapporté) ; que les liens `https://`
   le soient repose sur la pratique, pas sur une documentation ;
5. la remise des SMS de données sur les réseaux français et vers un iPhone ;
6. comment Android 17 repère un code à usage unique dans un SMS (sans effet tant que ToolMap cible l'API 36) ;
7. le texte exact que partagent Google Maps et Google Messages, et celui d'une position WhatsApp transférée ;
8. la VoLTE en itinérance en Suisse et les prix actuels du SMS, opérateur par opérateur ;
9. une mesure montrant que le SMS passe là où les données ne passent pas (aucune trouvée).

Meshtastic :
1. si le serveur TAK local de l'application transmet n'importe quel message CoT ;
2. le niveau de protection de l'autorisation `EXECUTE_APP_FUNCTIONS` ;
3. les réglages par défaut du « Traffic Management » de la 2.8 ;
4. si les diffusions envoyées par le téléphone sont signées en 2.8 ;
5. si les trames relayées comptent dans le temps d'émission de la radio qui relaie ;
6. que les limites du canal public (modification n° 9236) épargnent le port 256, et la première version qui les
   contient ; les règles propres aux versions 2.5 et 2.6 ;
7. si un codec écrit à neuf est juridiquement sûr (avis de juriste) ;
8. l'autonomie et la portée à la main en montagne ;
9. l'année de certaines versions (les pages de versions de GitHub n'affichent que le jour et le mois : années déduites
   des demandes d'intégration datées) ; les noms exacts des intentions de l'ancienne interface (sans objet depuis son
   retrait).

### 5.3 Dans cette session

- **Library** : `INDEX.md` de https://github.com/JRRocks/Library non lu (accès refusé, § 8). Aucune brique reprise ni
  signalée. À regarder par le Master avant le code, pour : l'analyse de positions dans un texte, le compte des caractères
  GSM 7 bits, un codec protobuf minimal, un client Bluetooth basse consommation, une page statique sur GitHub Pages.
- **GitHub Pages** : seul `has_pages: false` a pu être lu (dépôt `JRRocks/ToolMap`) ; le détail de la configuration est
  refusé par le mandataire de la session.
- **Prix** du matériel et des SMS : lus dans des extraits de recherche, taxes comprises ou non selon la source.

## 6. Découpage proposé en tâches et critères d'acceptation

**État du 2026-12-08, remplacé par la spécification § 6 et § 8.** Repris de la spec (§ 6) le 2026-12-08.

Chaque tâche : un incrément, un build, ses critères vérifiés et consignés au journal. Les écrans attendent les aperçus
validés (CLAUDE.md, ordre aperçu → code). Ordre proposé (question 15) : P41.10, puis la version simple de P41.9
(P41.9.1 à P41.9.3), puis la version automatique (P41.9.4 à P41.9.8) ; P41.11 après l'achat des radios, en commençant par
l'essai P41.11.2, qui décide de la suite.

**P41.10 — une position reçue s'ouvre dans ToolMap**

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.10.1 | `PositionExtractor` (`:core`) : candidats dans le texte, validation par `CoordinateParser` et `GridReference`, filtres contre les faux positifs, étiquettes, doublons | corpus `fixtures/positions/` : chaque position attendue trouvée à 10⁻⁶ ° près, aucun faux positif sur le corpus négatif (heures, prix, dates, numéros, versions, adresses IP) ; 10 000 caractères en moins de 50 ms sur la JVM ; `RegexPortabilityTest` vert |
| P41.10.2 | Liens de cartes décodés hors ligne : `geo:`, Google Maps, Apple Plans, OpenStreetMap (et ses liens courts), OsmAnd, Organic Maps (ge0), Waze, page ToolMap ; liens raccourcis reconnus comme tels | un exemple réel de chaque forme dans le corpus, positions justes ; aucun accès réseau (test sans réseau) |
| P41.10.3 | « Recherche » lit une phrase | `ReceivedTextRenderTest` : le message « Rdv au parking 45.0921, 6.0703 à 8h » donne « 45.09210, 6.07030 · Trouvée dans le texte » |
| P41.10.4 | Portes d'entrée : `geo:` (VIEW), texte partagé (SEND), texte sélectionné (PROCESS_TEXT, activité relais), `toolmap://p` | sur l'émulateur, `am start` des trois intentions (spec § 2.4) ouvre la carte sur le point ; une intention rejouée n'ouvre rien ; `smoke.sh` vert |
| P41.10.5 | Écran du point reçu (variante choisie), plusieurs positions, aucune position, lien raccourci | rendus Robolectric conformes aux aperçus validés ; captures de l'émulateur à côté des aperçus |

**P41.9 — ma position par SMS**

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.9.1 | `SmsText` (`:core`) : table GSM 03.38, compte des unités et des SMS, message de la version simple (formes A, B, E de la question 4) | longueurs identiques à `tools/sans-reseau/longueurs.py` sur ses cas ; aucun caractère hors table dans un message produit (test sur des positions tirées au hasard) |
| P41.9.2 | Pages `p` et `g` (GitHub Pages), liens `toolmap://p` et `toolmap://g` | test Playwright de la page : fragment lu, aucune requête ne contient la position (journal réseau), boutons `geo:` et `intent://` justes ; émulateur : `am start -d "toolmap://p?ll=45.0921,6.0703"` ouvre le point |
| P41.9.3 | Version simple : ligne de « Positionnement », écran « Ma position par SMS », sélecteur de contacts, destinataires récents | émulateur : « Ouvrir l'application SMS » ouvre la messagerie avec le texte (capture) ; aucune autorisation demandée ; rendus conformes aux aperçus |
| P41.9.4 | Numéro de téléphone du membre, facultatif, scellé (`PHONE`) | tests de `MeshNode` : le numéro arrive aux membres, pas au serveur en clair ; une version sans `PHONE` ignore la trame |
| P41.9.5 | Liaisons lentes dans `MeshNode` (spec § 5) : profils, pas de PING, file, relais lent → serveur une fois, `via` | tests JVM : une position venue d'une liaison lente met à jour le membre (`via`) ; aucun PING envoyé ; repassée une seule fois au serveur ; jamais relayée vers le SMS |
| P41.9.6 | Liaison SMS et secours automatique : trame en `…/g#`, envoi par `SmsManager` dans `ShareService`, déclenchement, rythme, plafonds, carte « Serveur injoignable », pastille de la carte, notification | tests JVM du déclenchement et du rythme (horloge simulée) ; émulateur : un SMS envoyé au numéro de l'émulateur lui-même revient et met à jour le membre |
| P41.9.7 | Autorisation SMS : explication, blocage d'Android 15+, page d'infos de l'application | rendus conformes ; essai sur un téléphone Android 15+ avec l'APK installé depuis le navigateur (spec § 7) |
| P41.9.8 | Réception automatique (`RECEIVE_SMS`) et alerte par SMS | émulateur : `adb emu sms send <numéro> "ToolMap : https://jrrocks.github.io/ToolMap/g#…"` met à jour le membre ; une alerte part par SMS sans attendre |

**P41.11 — radios LoRa**

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.11.1 | `MeshtasticCodec` écrit à neuf (sous-ensemble décrit au § 4.2 de la spec) | tests JVM : aller-retour de chaque message, lecture d'une suite `FromRadio` construite d'après la documentation ; aucun fichier ni code de Meshtastic dans le dépôt |
| P41.11.2 | Essai Bluetooth (outil d'essai, `BuildConfig.DEV_TOOLS`) : association, code, ouverture, lecture de la configuration, envoi et réception d'un paquet de port 256 | deux radios, deux téléphones : une trame envoyée par l'un arrive à l'autre en moins de 10 s en LongFast (journal) |
| P41.11.3 | Canal « ToolMap » du groupe (clé tirée de celle du groupe), retiré à l'oubli | les deux radios ont le même canal ; une troisième radio sans ce canal relaie sans que son téléphone lise la charge |
| P41.11.4 | Liaison radio dans `MeshNode` (profil radio), relais radio → serveur | tests JVM comme P41.9.5, pour la radio |
| P41.11.5 | Rythme selon le réglage de la radio, estimation du temps d'antenne | temps d'antenne calculé égal au tableau de la spec (§ 4.4) à 2 % près ; jamais plus d'une position en attente |
| P41.11.6 | Écrans (aperçus validés), service `connectedDevice` | rendus conformes ; essai sur téléphone écran éteint (spec § 7) |
| P41.11.7 | Essais de terrain | rapport au journal : portée à la main, autonomie, latence, occupation du canal |

## 7. Décisions d'architecture proposées (sans numéro)

**État du 2026-12-08, remplacé par la spécification § 6 et § 8.** Reprises de la spec (§ 8) le 2026-12-08 ; le Master
les numérote.

1. **Positions venues d'ailleurs : une seule analyse, dans `:core`, sans réseau.** `PositionExtractor` trouve les
   candidats et laisse `CoordinateParser` et `GridReference` les valider ; les liens de cartes sont décodés hors ligne (liens
   courts d'OpenStreetMap et ge0 compris) ; un lien raccourci (Google, Apple) ne s'ouvre que sur demande, dans le
   navigateur. Partagée par les portes d'entrée et la recherche.
2. **Lien d'une position envoyée : une page `https://jrrocks.github.io/ToolMap/p`, la position dans le fragment.** Seul un
   lien `https://` est cliquable dans un SMS ; le fragment n'est jamais envoyé au serveur ; la page n'affiche pas de carte
   (elle enverrait la position au serveur des tuiles) ; ouverture dans ToolMap par `intent://` (et, au choix, lien approuvé
   ou vérifié).
3. **Liaisons lentes dans `MeshNode`.** Un profil par liaison (taille, intervalle, types admis, relais, diffusion, PING) ;
   pas de PING sur une liaison lente ; une seule position en attente ; une trame venue d'une liaison lente est repassée une
   fois au serveur (délai au hasard, abandon si elle y arrive d'abord), ce qui complète la règle « jamais de relais vers
   une diffusion » ; jamais de relais vers le SMS ; chaque position garde son chemin (`via`).
4. **Secours par SMS : la trame scellée du groupe, en SMS texte, derrière `https://…/g#`.** Pas de SMS de données (non
   garantis, mêmes autorisations, invisibles pour un iPhone) ; un SMS par envoi (préfixe court) ; déclenchement par l'état
   du serveur ; plafond quotidien ; autorisation guidée quand Android 15+ la bloque.
5. **Numéro de téléphone d'un membre : facultatif, scellé dans le groupe** (message `PHONE`, répandu comme `AVATAR`),
   jamais en clair sur le serveur, jamais dans un ticket ni un journal.
6. **Radios LoRa : ToolMap parle lui-même aux radios Meshtastic en Bluetooth**, avec un codec écrit à neuf, sans code ni
   schéma sous GPL (si la question 11 retient la voie A) ; la radio est une liaison lente de `MeshNode` ; un canal
   « ToolMap » tiré de la clé du groupe ; la couche AES-GCM du groupe reste.
7. **Association d'un appareil Bluetooth par `CompanionDeviceManager`** : liste du système, pas d'autorisation de
   localisation, connexion tenue en arrière-plan par le service du partage.

## 8. Domaines réseau qui m'ont été fermés

- `support.google.com` et `www.androidauthority.com` : hors de la liste des hôtes permis de la session (pages lues par
  les extraits du moteur de recherche) ;
- `android.googlesource.com` : lecture du code d'AOSP par git refusée (lu par des copies de ses commits) ;
- `meshtastic.org` et `www.gnu.org` : injoignables (documentation de Meshtastic lue dans ses sources GitHub) ;
- `raw.githubusercontent.com/JRRocks/Library/…` et l'ajout du dépôt `JRRocks/Library` à la session : refusés par le
  contrôle automatique de la session ;
- API GitHub `repos/JRRocks/ToolMap/pages` : chemin refusé par le mandataire de la session ;
- Maven Central : « 429 Too Many Requests » au premier rendu Robolectric ; passé par son miroir
  `maven-central.storage-download.googleapis.com`.

## 9. Pour la session principale

État du 2026-12-13 (§ 20 ; les états précédents sont dans l'historique du dépôt).
- Aucune réponse attendue : les 23 questions ont leur réponse (1 à 17 le 2026-12-09, 18 à 23 le 2026-12-12). Gestes de
  l'utilisateur : activer GitHub Pages sur le dépôt (5 A, retenu) ; acheter deux T1000-E « for MeshCore » (12 A et 20 A,
  retenus).
- Décisions proposées : spec § 8 (la 4 et la 5 retirées le 2026-12-09), à numéroter dans `docs/DECISIONS.md` ;
  découpage : spec § 6, à reporter dans `docs/PLAN.md`. Aucun code avant l'ordre de la session maître ; avant le code,
  les écrans touchés se comparent aux images retenues (CLAUDE.md).
- Rien de privé : les noms et numéros des aperçus et des exemples sont inventés (numéros masqués) ; les positions sont
  des lieux publics, celles des captures de l'émulateur.
- `docs/BRIEF-p41-sans-reseau.md` est à supprimer à la fin de la conception P41 (il le dit).

## 10. Corrections après l'essai sur émulateur

La session principale a comparé les aperçus du matin à l'application sur l'émulateur (APK de debug 0.4.293, en
français, Android 16, 411 × 914 dp) et relevé 13 défauts. Tous les aperçus sont refaits sur ses captures
(`docs/previews/p41-captures/`), à 411 × 914 dp. Défaut par défaut :

1. **États actuels en anglais, à 360 dp, carte plate.** Les images « actuel » sont maintenant les captures de
   l'émulateur, en français (11 écrans, dont « Réglages du partage » à la place de la reconstitution `n12-6a`, retirée).
   `n12-1` est refait sur le panneau « Positionnement » (au point depuis le § 11, `alpe-position-panneau.jpg`) : le
   panneau monte de 56 dp, une ligne est ajoutée (copie de « Partage de position », textes et icône changés).
2. **Fenêtres et voiles.** Fenêtres de 320 dp centrées (en hauteur aussi depuis le § 11) ; voile de 60 % mesuré sur `nouveau-waypoint-clavier.jpg`, sur
   la carte **et** la barre du bas (`a4-3b`, `a4-4b`), et sur la barre du haut (`n12-8a`, `n12-8b`) ; la barre d'état
   voilée garde ses icônes claires (`fonds/barre-etat-voilee.png`). `a4-3c` est refait sur la capture de « Nouveau
   waypoint » (au point depuis le § 11) : fenêtre de 320 dp, clavier sur « Nom », icône à crayon (« Changer le symbole »), boutons de la capture.
   Le chemin d'aujourd'hui est écrit : point central ▸ « Créer un waypoint… ».
3. **Écran du partage.** `n12-7a`, `n12-7b`, `n12-7c` et `i1-5` sont la capture `partage-groupe-serveur-injoignable.jpg`
   retouchée : initiales des membres comme dans l'application, « Envoyer une alerte au groupe », icônes d'état, icône
   « Messages » à lignes, « Inviter » avec son « + », « Partager dans le groupe », sous-titre « Partage actif ·
   0 connecté(s) », « Serveur injoignable (réseau coupé ?) » en rouge à droite de « Membres ». Chaque légende dit ce
   qui est copié de la capture et ce qui est ajouté ou repeint.
4. **La carte « Serveur injoignable » n'existe pas aujourd'hui.** L'écran 9 montre d'abord l'état actuel (texte rouge,
   pastille « ⚠ Partage actif · 0 connecté(s) » de `actuel-carte-partage`, notification « Position partagée · 0 membre
   connecté ») et présente la carte comme nouvelle. Ajoutés : la carte de la version simple (`n12-7a`, question 6, A, et
   question 7, C), la carte « à la demande » (`n12-7c`, question 7, B), la pastille et la notification pendant le
   secours (`n12-7d`). Spec § 3.4 et questions 6 et 7 réécrites.
5. **Altitude.** 1824 m partout, l'altitude du relief que donne l'application à 45.09210, 6.07030
   (`alpe-menu-point-central.jpg`, `alpe-nouveau-waypoint-clavier.jpg`), sans espace des milliers, « · relief » quand
   elle vient du relief ; le SMS garde 140 caractères. (J'avais d'abord écrit 1844 m, la valeur d'un autre point,
   présentée à tort comme celle-là : § 11, point 15.)
6. **Deux distances pour le même point.** Une seule position de l'utilisateur dans tous les aperçus, celle des
   captures : le point est à « 112,0 km », « cap 211° SW ».
7. **Lettres de `n12-3`.** Les bulles suivent les lettres de la question 4 (A à E), avec la bulle B ajoutée (page,
   coordonnées seules) ; la spec (§ 3.2) et `tools/sans-reseau/longueurs.py` prennent les mêmes lettres. La forme E
   (texte seul) mesure 69 caractères, sans la signature que comptait l'ancien outil.
8. **Ce qui existe déjà et manquait.** Spec § 1 : menu de la boîte des coordonnées (« Copier les coordonnées »,
   « Partager cette position », « Format suivant ») et du point central, Réglages ▸ Unités, « Enregistrer comme
   waypoint » de « Recherche » (tout de suite, « Sans nom », sans altitude), chemin vers « Recherche » (onglet Traces ▸
   champ « Lieu, trace ou waypoint »), thème sombre, état du partage sans serveur. Ajoutés : captures
   `actuel-pastille-coordonnees` et `actuel-menu-point-central` et variante `n12-1b` (question 6) ; question 16 (le même
   geste pour enregistrer, `a4-2d` montre la recherche proposée) ; question 17 (unités du SMS, mesurées) ; champ du
   numéro de téléphone (`n12-6c`, question 8) ; écran 15, thème sombre, avec le tableau des couleurs des éléments
   nouveaux et `actuel-positionnement-sombre`, `n12-5-sombre`, `n12-7b-sombre`, `i1-5-sombre`.
9. **Temps d'antenne de la radio.** La phrase de `i1-4` dit maintenant ce qui borne le rythme : « Votre radio émet
   ≈ 1 % de l'heure (limite : 10 %). Le canal est partagé : plus souvent que toutes les 2 min, un groupe de 5 radios
   dépasserait 25 % du canal, et les radios retarderaient leurs envois. » La question 13 reprend les mots de l'image
   (« Toujours » / « Sans serveur ») ; la réponse C a son image (`i1-5c`). Spec § 4.4 réécrite.
10. **Alerte par SMS.** « Alerte au groupe aussi par SMS » est une ligne à part du bloc « SMS et radio », hors de
    « Secours par SMS » (`n12-6b`) : elle ne dépend pas du secours, comme le dit la question 10, A.
11. **Heures.** « 14h32 » dans le texte d'un SMS, « 14:32 » dans ToolMap, sur la page, les cartes et la notification
    (spec § 3.2). La page `n12-4` donne les mêmes informations que la fiche `n12-5`, avec la même heure (« 1824 m ·
    relevée à 14:32 · ± 5 m ») ; la fiche les range autrement (corrigé au § 12, point 9). Les heures des barres d'état sont celles de l'histoire (21:20 le soir pour A4, 14:32 à 14:41 pour
    le SMS, 08:05 à 08:09 pour les réglages et l'association).
12. **Écrans d'Android schématiques.** Chaque écran d'Android ou d'une autre application porte sur l'image « Schéma… »
    (l'aspect dépend du téléphone) : `a4-2a` (feuille de partage d'Android 16 : texte avec un bouton pour le copier, puis
    contacts et applications), `a4-2b` (aujourd'hui un lien `geo:` s'ouvre directement dans Maps ; le choix n'apparaît
    que si ToolMap déclare `geo:` et qu'au moins deux applications le prennent), `a4-2c`, `n12-1b`, `n12-3`, `n12-4`,
    `n12-7d`, `i1-2` (sans force du signal inventée), `i1-3`.
13. **Numéro de téléphone dans la spec.** § 2.2 : « 06 •• •• •• 78 » au lieu d'un numéro complet.

Pour information, non corrigé (comme demandé) : l'échelle s'écrit « 1:10,674 » et le cap « 211° SW », comme
l'application les écrit.

Ce que je ne présente pas comme vérifié (repris dans le texte des aperçus et des questions) : que les liens `https://`
soient cliquables et les liens `geo:` non dans Google Messages et Samsung Messages ; le refus de l'autorisation SMS
depuis Android 15 pour un APK installé à la main (documentation d'Android, pas d'essai) ; l'aspect et les intitulés en
français des écrans d'Android ; tout ce qui touche au Bluetooth et aux radios ; les membres en ligne. Les écrans sombres
proposés sont reconstitués en HTML (aucune capture sombre de ces écrans n'existe), aux places mesurées sur les captures
claires.

Retirés : `img/n12-6a.png` (reconstitution remplacée par la capture), `img/n12-7.png` (remplacé par `n12-7a` à
`n12-7d`), `carte.svg` (fond de carte inventé, plus utilisé).


## 11. Deuxième contre-essai : corrections

La session principale a refait l'essai sur le commit `b4fcbef` : 7 défauts du § 10 corrigés, 6 en partie, 20 points
nouveaux. Les points 3, 5, 6 et 15 attendaient ses fonds centrés sur 45.09210, 6.07030 ; ils sont arrivés au commit
`41cde6e` (carte sans pastille en clair et en sombre, panneau « Positionnement » en clair et en sombre, menu du point
central, « Nouveau waypoint » avec le clavier), avec l'altitude qu'y donne l'application : 1824 m. Point par point :

1. **Barre d'état du thème sombre** (`n12-5-sombre`) : heure, bouclier et icônes du système en blanc, batterie verte,
   comme `waypoint-fiche-sombre.jpg` (l'application passe ses icônes en blanc la nuit, `MainActivity`). Fait par
   `tools/sans-reseau/fonds.py` à partir de la capture claire : chaque pixel noir devient blanc selon sa part de noir
   (`fonds/barre-fiche-sombre.png`, `fonds/bouclier-blanc.png`) ; un point de la ligne pointillée de la carte qui
   touche l'icône de position reste noir.
2. **Sous-titre de la fiche** : altitude d'abord, « 1824 m · 45.09210, 6.07030 » (`a4-3a`, `n12-5`, `n12-5-sombre`),
   comme `TappedItemSheet` ; « · relief » n'est plus sur la fiche (« Nouveau waypoint » le garde, comme
   l'application). Spec § 1 (fiche d'un waypoint) et § 2.3.
3. **`n12-1`, le téléphone de Camille** : refait sur `alpe-position-panneau.jpg`, le panneau au point ; plus aucun
   chiffre repeint (boîte des coordonnées, boîte du GPS et ligne du baromètre sont celles de la capture). L'état actuel
   (`actuel-positionnement`, et `actuel-positionnement-sombre`) passe sur la même capture : on compare le même
   téléphone au même moment. Le panneau affiche 1823 m : le baromètre, calé à 1824 m, bouge d'un mètre (point 15).
4. **Raccord de `n12-1`** : la découpe du panneau s'arrêtait 7 dp dans ses coins arrondis (ils s'arrondissent à partir
   de 798 dp sur la capture) ; ses bords droits (12,2 et 398,9 dp) continuent en blanc jusqu'à la ligne ajoutée.
5. **Fonds centrés sur le point, coordonnées de la capture** : `a4-3b`, `a4-4b` et `n12-1b` sont sur
   `alpe-carte.jpg`, dont la boîte écrit « 45.09210, 6.07030 » dans sa police et à sa taille ; plus rien n'y est repeint.
   Le téléphone du destinataire (`a4-3b`, `a4-4b`) garde l'altitude de son GPS, 1067 m (il est à Chamonix) : les
   quatre chiffres « 1067 » de la boîte du GPS et de la ligne du baromètre sont copiés de `carte-pastille-partage.jpg`,
   le même téléphone, aux mêmes pixels (les boîtes sont aux mêmes places et les chiffres de Roboto ont tous la même
   chasse) ; le repère de position de la capture (Camille est au point) est caché par la fenêtre, au centre.
   `a4-3c` est sur `alpe-nouveau-waypoint-clavier.jpg` : la fenêtre du point, recentrée au-dessus du clavier et 16 dp
   plus haute (le champ « Description », 8 dp pour son étiquette et 56 dp, au lieu du bouton « Ajouter une
   description » de 48 dp avec sa zone de toucher) ; elle s'allonge de 8 dp vers le haut et de 8 dp vers le bas, comme
   une fenêtre d'Android, toujours centrée (§ 4.3). Le haut et les boutons sont ceux de la capture ; le nom
   « parking » (sélectionné, couleur de sélection de l'application : pétrole à 40 %) et la description sont dessinés en
   Roboto 14, la taille mesurée des champs ; « 6.070298 » (le point touché) devient « 6.070300 » (le point reçu) avec
   des chiffres copiés des captures : les « 0 » de la même ligne et le « 3 » de `nouveau-waypoint-clavier.jpg`, même
   fenêtre, même place.
6. **`fonds/carte-alpe.jpg` retiré**, et sa fonction dans `fonds.py` : `a4-3b`, `a4-4b`, `n12-1b` et `n12-7d` sont
   sur `alpe-carte.jpg`, sans traînée. La pastille de `n12-7d` reste dessinée à la place et aux couleurs de celle de
   `carte-pastille-partage.jpg` (point 19), les boîtes étant aux mêmes places dans les deux captures.
7. **Heure de la barre d'état sur la carte, sans aplat** (`a4-3a`, `a4-4a`, `n12-5`, `n12-5-sombre`) : l'heure « 5:17 »
   et le bouclier de `fiche-waypoint.jpg` sont effacés trait par trait, chaque pixel rempli par ceux de la carte autour
   (`fonds/barre-fiche-claire.png`) ; l'heure de l'histoire et le bouclier (`fonds/bouclier-noir.png`, fond
   transparent) sont posés dessus, en noir comme dans la capture.
8. **Champ de « Recherche »** (`actuel-recherche-phrase`, `a4-2d`) : fond #F1F5F6, phrase alignée à gauche, à 68 dp
   comme « 45.0921, 6.0703 » dans `recherche-coordonnees.jpg` (chiffres à 0,4 dp près en hauteur).
9. **Barre d'état sous une fenêtre** (`n12-8a`, `n12-8b`, `i1-2`, `i1-3`) : seul le pétrole s'assombrit (9, 24, 31) ;
   heure, icônes et batterie (24, 204, 71) gardent leurs couleurs, comme `stockage-tout-effacer-confirmation.jpg`.
   L'heure de l'écran du dessous passe sous le voile : elle laissait un liseré d'un pixel autour des icônes.
10. **Ligne « (vous) »** repeinte, descendue de 4 dp (`n12-7b`, `i1-5`, `i1-5c`, `n12-7b-sombre`, `i1-5-sombre`) : ses
    deux lignes sont à 0,4 dp de celles de la capture.
11. **Étiquette de `n12-7d`** posée sur la carte, sous la notification ; toutes les étiquettes « Schéma… » sont
    opaques.
12. **Pas de numéro d'écran dans l'application** : `n12-7c` dit « À un contact : en clair, comme « Ma position par
    SMS ». » (la carte passe à trois lignes, 156 dp ; la suite de l'écran descend de 16 dp) ; `n12-8b` dit « … le
    secours par SMS reste alors indisponible ; « Ma position par SMS » marche toujours. »
13. **E · texte seul** : 69 caractères dans le texte de l'écran 7 (comme `longueurs.py` et la question 4).
14. **« Waypoint ici »** : la question 16 le dit : l'application a déjà la façon B (enregistrement tout de suite, nom
    numéroté, altitude, « « Waypoint 1 » enregistré · 1843 m » avec « Modifier », `waypoint-ici-message.jpg`) ; la
    façon A ne change pas « Waypoint ici ». Spec § 1 : une ligne « Waypoint ici ».
15. **1824 m partout**, l'altitude du relief que donne l'application à 45.09210, 6.07030 (`alpe-menu-point-central.jpg`,
    `alpe-nouveau-waypoint-clavier.jpg`) : fiches, fenêtres, page du lien, SMS et liens
    (`…/p#45.09210,6.07030,1824,5,1796736720`, toujours 140 caractères), `longueurs.py` (en pieds, 5984 ft au lieu de
    6050), questions 4, 16 et 17, spec, et la phrase du § 10, point 5. Sur les captures de Camille, la boîte du GPS et
    le panneau disent 1823 m (baromètre calé à 1824 m, qui bouge d'un mètre) ; l'écran 6 (`n12-2`), à 14:32, montre
    1824 m, la valeur que le message emporte, et l'introduction de l'écran 5 l'explique. « Waypoint ici » garde 1843 m
    (sa capture est à 45.09428, 6.07030). Les états actuels `actuel-menu-point-central` et `actuel-nouveau-waypoint`
    passent sur les captures du point : « 1824 m · relief ».
16. **Étape et bouton du même nom** (`n12-8b`) : « « Ouvrir les infos » ci-dessous », sans coupure dans
    « ci-dessous ».
17. **Interrupteurs sous la demande d'autorisation** (`n12-8a`, `n12-8b`) : « Envoyer ma position par SMS… » et
    « Alerte au groupe aussi par SMS » sont éteints, « Secours par SMS » dit « Désactivé » : les deux dépendent de
    l'autorisation et ne s'allument qu'après elle. La légende de `n12-8a` le dit.
18. **Menu ⋮ de `a4-2d`** : à la place, aux marges et aux tailles de celui de l'application (`recherche-menu-actions.jpg`
    : bord droit à 395,4 dp, lignes de 48 dp, icône à 12 dp du bord, texte à 14 dp), sans ligne en surbrillance. Il
    mesure 248 dp au lieu de 238 : « Enregistrer comme waypoint… » prend des points de suspension, parce que la ligne
    ouvre désormais une fenêtre, comme « Créer un waypoint… » dans l'application. La légende et la spec (§ 2.3) le
    disent.
19. **Pastille de `n12-7d`** remontée : de 192,7 à 225,1 dp, comme dans `carte-pastille-partage.jpg` (bords à 0,4 dp,
    texte à 0,4 dp).
20. **« il y a 1 minute »** (`i1-4`) : « Paul il y a 1 minute · Galaxy A54 il y a 3 minutes », comme
    `DateUtils.getRelativeTimeSpanString` dans les lignes des membres.

Vu en mesurant les fonds du point, corrigé aussi :
- **Fenêtres dessinées centrées en hauteur.** Une fenêtre d'Android sans clavier est centrée à 457 dp (trois captures,
  § 4.3) ; avec un clavier, au milieu de ce qui reste au-dessus (`alpe-nouveau-waypoint-clavier.jpg`). Les fenêtres
  dessinées étaient de 22 à 71 dp trop hautes : `a4-3b`, `a4-4b`, `n12-8a` et `n12-8b` sont maintenant centrées à
  457 dp, et le schéma de la fenêtre d'Android de `i1-3` au milieu de ce que laisse son pavé numérique (320 dp).
- **Barre d'état sur la carte.** ToolMap la masque sur la carte (réglage « Masquer la barre d'état », vrai par défaut ;
  `MainActivity`, `AppSettings`) ; une fenêtre ne la fait pas revenir (`alpe-nouveau-waypoint-clavier.jpg`), une fiche
  si (`fiche-waypoint.jpg`, `waypoint-fiche-sombre.jpg`). Les aperçus suivent les captures : pas d'heure sur `a4-3b`,
  `a4-3c`, `a4-4b`, `n12-1`, `n12-1b` et `n12-7d` ; l'heure de l'histoire sur les fiches (`a4-3a`, `a4-4a`, `n12-5`,
  `n12-5-sombre`). La légende de `a4-3b` le dit.

Des défauts du § 10 corrigés en partie : 1 (`n12-1` : points 3 et 4 ; `actuel-recherche-phrase` : point 8), 2
(batterie : point 9), 3 (point 10), 5 (point 15), 7 (point 13), 8 (points 2 et 14).

Pour information, non corrigé (hors de cette conception) : dans l'application, « Envoyer une alerte au groupe » est
rouge #D32F2F dans les deux thèmes (`GroupAlert.kt`, l. 88 à 92) ; la nuit, sur #11222A, le contraste n'est que de
3,3:1 (4,5:1 demandés pour un texte ; 5,0:1 sur fond blanc). C'est sans doute un défaut de l'application, à traiter à
part ; les aperçus sombres le montrent tel quel.

Non vérifié, à ne pas lire comme vérifié : la fenêtre `a4-3c` avec une description déjà remplie (sa hauteur vient du
code, `WaypointDialog`, et sa place de la règle des fenêtres centrées mesurée sur les captures ; l'application ne l'a
pas encore montrée ainsi) ; le bas des réglages `n12-6b` et `n12-6c` sous la barre de
gestes ; les écrans d'Android et des autres applications (feuille de partage, messages, navigateur) ; l'autorisation
SMS depuis Android 15 pour un APK installé à la main ; le Bluetooth et les radios ; les écrans sombres du partage
(reconstitués) ; ce que la spec range au § 7.


## 12. Troisième contre-essai : corrections

La session principale a refait l'essai sur le commit `158095e` : 12 points. Le § 11 ne citait pas les défauts 1, 4 et
6 : je n'avais mesuré ni la taille des heures dessinées, ni la poignée de la barre de gestes sous un voile, ni l'écart
au-dessus de « Membres ». Il rangeait aussi le bas des réglages parmi le « non vérifié », alors que les captures de
Réglages le montrent (point 3). Point par point, mesures faites sur les images exportées (2 px par dp, donc à 0,5 dp
près) sauf mention contraire :

1. **Heures de la barre d'état à la taille des captures.** Le navigateur n'écrit plus aucune heure :
   `tools/sans-reseau/fonds.py` les compose avec des chiffres découpés dans l'horloge des captures (« 0 » de
   `bibliotheque-dossier-menu.jpg`, « 1 » et « 6 » de `recherche-coordonnees.jpg`, « 2 », « 4 », « 5 » et « : » de
   `partage-groupe-serveur-injoignable.jpg`, « 3 » de `stockage-tout-effacer-confirmation.jpg`, « 7 » de
   `recherche-menu-actions.jpg`, « 8 » de `cartes-disponibles-calques.jpg`, « 9 » de `reglages-onglets-fin.jpg`), à
   leur chasse (21 px, soit 8 dp, par chiffre ; 9 px pour « : »), en blanc et en noir (`fonds/heure-<hhmm>-blanc.png`,
   `fonds/heure-<hhmm>-noir.png`). Les icônes qui suivent l'heure se décalent de 8 dp par chiffre en plus. 27 aperçus :
   `actuel-recherche-phrase`, `a4-2a` à `a4-2d`, `a4-3a`, `a4-4a`, `n12-2` à `n12-5`, `n12-6b`, `n12-6c`, `n12-7a`,
   `n12-7b`, `n12-7c`, `n12-8a`, `n12-8b`, `i1-1` à `i1-5c`, `n12-5-sombre`, `n12-7b-sombre`, `i1-5-sombre`.
   Mesuré : chiffres de 10,0 à 10,5 dp de haut (10,28 dp dans les captures). `actuel-recherche-phrase` affiche 21:20,
   l'heure de l'histoire, et sa légende le dit (« 21:20 au lieu de 5:16, faite des chiffres de l'horloge des
   captures »).
2. **`a4-2d` sans clavier.** Refait sur `recherche-menu-actions.jpg`, la capture du menu ⋮ ouvert : ni clavier ni
   curseur, comme dans la capture. Pour « Enregistrer comme waypoint… », le menu s'élargit de 10 dp vers la gauche (bord
   gauche à 147,0 dp au lieu de 156,95 ; bord droit sous le ⋮, à 395 dp, comme dans la capture) : sa partie gauche est
   recopiée 10 dp plus loin, ses coins arrondis de droite restent ceux de la capture. La spec (§ 2.3) dit « ≈ 10 dp »
   au lieu de « ≈ 11 dp ».
3. **Bas des réglages** (`n12-6b`, `n12-6c`, `n12-8a`, `n12-8b`, `i1-1`, `i1-4`) : le contenu s'arrête à 890 dp ;
   dessous, une bande #F1F5F6 et la poignée de la barre de gestes, comme les captures claires de Réglages
   (`reglages-alertes.jpg`, `reglages-onglets-fin.jpg`, `reglages-stockage.jpg`… : (241, 245, 246) à 893 dp, poignée
   (97, 99, 98)). Mesuré : bande (241, 245, 246) de 890 à 914 dp, poignée de 151 à 260 dp en largeur et
   de 900 à 904 dp en hauteur (151,6 à 259,8 et 900,7 à 904,5 dp dans les captures), cœur (93, 98, 99). Ce n'est plus du
   « non vérifié ».
4. **Poignée sous une fenêtre** (`n12-8a`, `n12-8b`, `i1-2`) : elle reste claire sous le voile, comme dans
   `stockage-tout-effacer-confirmation.jpg` (244, 244, 244) ; mesuré : (242, 243, 243) à (243, 244, 244), aux mêmes
   places qu'au point 3. Elle était voilée avec le reste.
5. **`i1-3`** : la fenêtre descend de 171 à 190 dp. Toute la tuile du rappel (« Code d'association de la radio »,
   « 123456 », « Radio sans écran ; sinon, celui qu'elle affiche ») reste visible : elle finit à 187,5 dp, la fenêtre
   commence à 190 dp. La légende (« le rappel de ToolMap, en haut, reste visible au-dessus de la fenêtre ») est
   vraie. La fenêtre n'est plus au milieu de ce que laisse le pavé numérique (§ 11) : c'est un schéma de la fenêtre
   d'Android, dont la forme varie d'un téléphone à l'autre, comme le dit l'image.
6. **« Membres » remonté** (`n12-7a`, `n12-7b`, `n12-7c`, `i1-5`, `i1-5c` et les versions sombres) : la carte de la
   batterie est copiée de `partage-groupe-serveur-injoignable.jpg` avec sa hauteur exacte (252,65 à 393,1 dp), puis la
   ligne de « Membres », copiée elle aussi, à la même distance que dans la capture (`spacedBy(12.dp)`). Mesuré : 16,0 dp
   du bas de la carte au haut des lettres (16,7 dp dans l'application) ; dans `n12-7b`, « Membres » commence à 561,5 dp
   au lieu de 564,8 dp, et l'étiquette rouge, les membres et Messages remontent d'autant.
7. **Écrans sombres du partage** (`n12-7b-sombre`, `i1-5-sombre`) : le navigateur ne redessine plus ce que la version
   claire copie de la capture. Les titres, les textes de la carte de la batterie et de son bouton, « Membres »,
   l'étiquette rouge, Messages et « Partager dans le groupe » sont découpés dans la capture claire, posés aux places
   qu'ils ont dans la version claire, puis recolorés par un filtre SVG (une fonction linéaire par canal, qui porte le
   fond et l'encre du thème clair sur ceux du thème sombre de `Theme.kt`) ; les fonds des cartes et des boutons sont des
   aplats aux mêmes places et aux mêmes tailles ; la barre d'état sombre vient de `fonds/barre-etat-sombre.png`. Ce que
   la version claire dessine déjà (bandeau du secours, membres, sous-titres) est dessiné de la même façon. Mesuré en
   clair et en sombre : « Partager ma position » 157,0 dp, titre « Partage de position » 185,5 dp, « Membres » à
   561,5 dp, ligne de Paul à 598,0 dp, Messages à 805,0 dp, dans les deux.
8. **« 1824 m · relief », sans parenthèses** : spec § 2.2, point 6, corrigée. Elle ajoute que la fiche (§ 2.3, `a4-3a`,
   `n12-5`) n'écrit pas « relief » (« 1824 m · 45.09210, 6.07030 », comme la fiche d'un waypoint), et le § 2.3 le redit.
9. **La page du lien et la fiche** : la légende de `n12-4`, la spec § 3.3, la question 4 et le § 10, point 11, disent
   « les mêmes informations » et ne parlent plus d'ordre : la page écrit les coordonnées, puis « 1824 m · relevée à
   14:32 · ± 5 m » ; la fiche met l'altitude devant les coordonnées (« 1824 m · 45.09210, 6.07030 », puis « relevée à
   14:32 · ± 5 m »), comme `waypoint-fiche-sombre.jpg`.
10. **Noms de `a4-4a`** : la question 3 cite « Parking », « télésiège » et « lac », les noms de l'image ; la spec
    (§ 2.2, point 4) aussi. Elle précise la règle de l'étiquette : jusqu'à trois mots juste avant la position, en
    s'arrêtant à un petit mot ou à une ponctuation ; « Rdv au parking 45.0921, 6.0703 » donne « parking », comme
    `a4-2d` et `a4-3c`.
11. **Numéros masqués** : « Maison » a le « 06 •• •• •• 78 » qu'annonce l'introduction (`n12-2`, spec § 3.2). Le
    « Gardien du refuge » garde « 04 •• •• •• 80 ».
12. **Espacement des lettres.**
    - Phrase de « Recherche » (`actuel-recherche-phrase`, `a4-2d`) : 16 sp, lettres espacées de 0,5 sp, comme le
      champ (`bodyLarge`) : « 45.0921, 6.0703 » fait 120,0 dp à mi-hauteur (120,5 dp en comptant tout pixel teinté)
      dans l'aperçu, et 121 dp dans `recherche-coordonnees.jpg` (120,9 à 121,1 dp à mi-hauteur selon la façon de
      compter le pixel du bord, 121,5 dp en comptant tout pixel teinté, JPEG compris) : l'aperçu est 1 dp plus étroit
      sur ces quinze caractères. La phrase entière (275,4 dp) dépasse d'un rien le champ (275 dp) : elle défile de
      3,5 dp, comme un champ d'une ligne de Compose qui garde visible le curseur au bout du texte (le défilement reste
      quand le menu de `a4-2d` est ouvert), et le « R » est un peu coupé à gauche ; les légendes le disent.
    - Bloc de `a4-3b` : refait comme `PositionSummary` (`WaypointDialog.kt`) : coins de 12 dp, marge de 12 dp à gauche,
      4 dp en haut et en bas, deux rangées de 48 dp, icônes de 18 dp puis 8 dp avant le texte, « DD ▾ » en bouton texte
      contre le bord droit. Texte et icônes en gris (#506169), la couleur du texte d'une fenêtre, comme dans la capture
      ((72, 86, 92) au plus sombre, JPEG compris) ; ils étaient en #122027, avec une épingle pétrole. Roboto 14, sans
      espacement des lettres : `bodyMedium` vaut 0,2 sp dans Material 3 1.4.0 (`TypeScaleTokens`), mais la capture
      montre 20 px par chiffre (7,62 dp), la chasse propre de Roboto, quand le navigateur en dessinerait 8,06 dp avec
      0,2 sp ; chaque espace prend 1 pixel de plus (0,38 dp), comme dans la capture. Mesuré contre
      `alpe-nouveau-waypoint-clavier.jpg` au pixel de l'écran (2,625 px par dp) : « 1824 m · relief » fait 88,76 dp
      dans les deux (91,4 dp avant), chaque lettre à 1 pixel près ; « 45.0921 », commun aux deux textes, a ses chiffres
      aux mêmes places à 1 pixel près ; les deux lignes, les deux icônes et « DD » sont à leur hauteur à 1 pixel près.
      La légende de `a4-3b` le dit.

Contrôles : `python3 tools/sans-reseau/fonds.py && node tools/sans-reseau/apercus.cjs` (les 43 images) ;
la page charge ses 17 fonds et toutes ses images sans erreur ; chaque fichier de `fonds/` sert ; aucun nom, adresse,
chemin du poste ni position réelle dans les fichiers modifiés. Les captures de `docs/previews/p41-captures/` ne
changent pas.

Non vérifié, à ne pas lire comme vérifié : la fenêtre `a4-3c` avec une description déjà remplie (sa hauteur vient du
code, `WaypointDialog`, et sa place de la règle des fenêtres centrées mesurée sur les captures) ; les écrans d'Android
et des autres applications (feuille de partage, messages, navigateur) ; l'autorisation SMS depuis Android 15 pour un
APK installé à la main ; le Bluetooth et les radios ; les écrans sombres du partage, faits de morceaux de la capture
claire aux couleurs de nuit de `Theme.kt`, qu'aucune capture sombre de cet écran ne confirme ; ce que la spec range
au § 7.

## 13. Quatrième contre-essai : corrections

La session principale a refait l'essai sur le commit `68a6dd0` : six points et trois phrases. Point par point, mesures
faites sur les images exportées (2 px par dp) sauf mention contraire :

1. **Rouge de l'alerte en thème sombre** (`n12-7b-sombre`, `i1-5-sombre`). Deux causes. La recoloration du § 12
   (point 7) était une fonction linéaire du pixel de la capture claire : elle amplifiait le bruit du JPEG (pente jusqu'à
   4,4) et ne tombait pas sur la couleur du thème. Et l'export réduisait chaque image à 256 couleurs (pngquant), ce qui
   déplaçait les couleurs justes (#D32F2F devenait #D32E2E, #F2B8B5 devenait #F0B6B4) et ajoutait des points de tramage.
   Désormais chaque morceau de la capture claire ne sert que de masque : pour chaque pixel, sa place entre le fond et
   l'encre de la capture (les deux mesurés sur elle) donne l'opacité d'une couleur exacte, posée sur un fond uni de
   la nuit ; et les trois écrans sombres sont exportés en couleurs pleines (attribut `data-exact-colours`, lu par
   `tools/sans-reseau/apercus.cjs`, qui le dit en tête). Mesuré dans chacun des deux écrans : 1484 pixels exactement
   #D32F2F pour le texte et l'icône de « Envoyer une alerte au groupe » (1488 dans l'image : les 4 autres sont dans
   l'anneau du badge « SD », venu de la capture). Les trois images pèsent 0,28 à 0,92 Mo au lieu de 0,10 à 0,35 Mo.
2. **Morceaux recolorés** (mêmes images) : même méthode pour les 13 morceaux de chaque écran (barre de titre,
   « Partager ma position », l'alerte, la carte de la batterie et son bouton, « Membres », l'étiquette rouge, Messages
   coupé à 518 dp en titre et sous-titre, la flèche de Messages, « Partager dans le groupe »), chacun dans sa couleur
   exacte (#FFFFFF, #DDE7EA, #A9BAC1, #D32F2F, #F2B8B5, #FAC775, #3D2E00, #7FD6D1) sur un fond uni : le panneau, la
   carte ou la page (#133442, #11222A, #3D2E00, #FAC775, #0C1A20). « Serveur injoignable (réseau coupé ?) » : 533 pixels
   exactement #F2B8B5. Contrôle : dans chacun des 26 morceaux, chaque pixel à plus de 1,5 dp des lettres est
   exactement la couleur du fond (0 pixel d'écart).
3. **Poignée de gestes en sombre** (`n12-5-sombre`, `n12-7b-sombre`, `i1-5-sombre`) : #ECEEF0, la couleur des
   captures (#ECEDEF à #EEEDEF sur #0C191F), à la même place et à la même taille ; mesuré : 1212 pixels #ECEEF0 au
   cœur de la poignée dans chacune des trois.
4. **Flèche de `a4-3b`** : la ligne « 112,0 km, flèche, cap 211° SW » est maintenant celle de la fiche, telle quelle
   (`TappedItemSheet.kt`) : distance en 28 sp, flèche fine `TracksIcons.Arrow` de 32 dp en pétrole (#163A4A), tournée
   de 211°, écarts de 12 dp, cap en 16 sp ; la même que dans `a4-3a` et `n12-5`. La pointe pleine d'« Aller vers »
   n'est plus dans la page. La ligne fait 36 dp au lieu de 28 : la fenêtre grandit de 8 dp et remonte de 4 dp pour
   rester centrée (280 à 634 dp, milieu à 457 dp, celui de l'écran). Les deux légendes le disent.
5. **Rappel du code voilé** (`i1-2`, `i1-3`) : les légendes disent que le rappel reste à sa place, non caché, mais
   voilé par Android : « 123456 » à 3,0:1 (tout juste le minimum pour un texte de 24 sp), ses deux lignes grises à
   2,25:1 (sous le minimum), mesures de la session principale sur l'image (2,98:1 et 2,31:1 calculés sur les
   couleurs) ; le voile dessiné est celui des fenêtres de ToolMap (60 % de noir), faute de connaître celui d'Android.
   Spec : § 4.6, la page « montre le code » (au lieu de « garde le code en vue ») et un paragraphe sur le rappel voilé ;
   § 7, le voile qu'Android met sous ses fenêtres d'association et ce qu'on lit dessous, à vérifier sur un téléphone.
   Les images ne changent pas.
6. **Surlignages de `a4-2`** : `a4-2a`, plus de fond ni de gras sous « Voir la position » (la légende dit que rien n'y
   est mis en avant, et qu'Android range les applications à sa façon) ; `a4-2c`, « Voir dans ToolMap » est une entrée
   comme « Traduire », sans fond, couleur, gras ni icône ; `a4-2b`, le surlignage reste, puisque c'est la ligne qu'on
   vient de toucher, et la légende le dit, mais dans le bleu du système (#D3E3FD, celui des bulles envoyées de
   `a4-2a`) au lieu du vert d'eau de ToolMap, et sans gras.

Les trois phrases :

- § 12, point 6 : il cite maintenant `n12-7a`.
- § 12, point 12 : « 45.0921, 6.0703 » fait 120,0 dp à mi-hauteur (120,5 dp en comptant tout pixel teinté) dans
  l'aperçu, et 121 dp dans `recherche-coordonnees.jpg` ; les 121 dp écrits d'abord étaient la chasse du texte de
  l'aperçu (121,97 dp, espacement après le dernier chiffre compris), pas l'encre.
- `index.html`, en tête du thème sombre : les écrans nouveaux n'ont pas de capture sombre, mais
  `waypoint-fiche-sombre.jpg` existe et confirme les couleurs de `n12-5-sombre` : fond #11222A, bouton #7FD6D0, tuiles
  #213742, poignée de la fiche #A9BAC1 (`Theme.kt` dit #7FD6D1 et #213842, à une unité près). La page la cite.

Contrôles : `python3 tools/sans-reseau/fonds.py && node tools/sans-reseau/apercus.cjs` (les 43 images, dont 3 en
couleurs pleines) ; la page charge ses 17 fonds et toutes ses images sans erreur ; `fonds/` ne change pas ; aucun nom,
adresse, chemin du poste ni position réelle dans les fichiers modifiés. Les captures de `docs/previews/p41-captures/`
ne changent pas.

Non vérifié, à ne pas lire comme vérifié : le voile qu'Android met sous ses fenêtres d'association, donc ce qu'on lit
vraiment du rappel du code (spec § 7) ; le reste comme au § 12.

## 14. Cinquième contre-essai : corrections

La session principale a refait l'essai sur le commit `6d40dc4` : deux points et trois mineurs. Point par point,
mesures faites sur les images exportées (2 px par dp) sauf mention contraire :

1. **« Enregistrer… » de `a4-3b`.** L'export réduisait une image à 256 couleurs dès la qualité 70 : sur une carte, la
   palette fondait l'encre du bouton (#0B5B57) dans un vert de la carte (#32594D). La règle change pour toutes les
   images (`tools/sans-reseau/apercus.cjs`, qui le dit en tête) : 256 couleurs seulement si la qualité 95 est atteinte,
   sinon couleurs pleines, ce qui vaut pour 4 images (`actuel-carte-partage`, `actuel-menu-point-central`,
   `actuel-pastille-coordonnees`, `n12-7d`), en plus des trois écrans sombres marqués `data-exact-colours`. Mesuré :
   « Enregistrer… » a 776 pixels à 2 près de #0B5B57 (0 dans `6d40dc4`). Contrôle sur les 43 images : chaque pixel qui,
   dans un rendu en couleurs pleines, a exactement une couleur écrite dans `index.html` est comparé à l'image
   exportée. Dans `6d40dc4`, 26 images avaient au moins une de ces couleurs dont la plupart des pixels bougeaient de
   plus de 2 (en médiane : 39 pour le bouton ; 22 à 28 pour le pétrole #163A4A du logo de ToolMap dans `a4-2a`,
   `a4-2b` et `i1-2` ; 7 pour #506169 dans `n12-8b` ; 6 pour le texte #122027 de `a4-4b`). Maintenant, 5 images, de 3
   ou 4 en médiane : la pastille grise #757575 de `a4-4a`, l'icône #1B2A33 de `n12-1`, des fonds et textes de
   `actuel-fiche-waypoint`, `actuel-positionnement` et `actuel-positionnement-sombre` ; toutes les autres couleurs de
   la page restent à 2 près. Le dossier `img/` passe de 9,0 à 13,9 Mo.
2. **Mesures de « 45.0921, 6.0703 »** (§ 12, point 12, et § 13, « Les trois phrases ») : elles étaient attribuées à
   l'envers. J'avais pris pour la capture la mesure de l'aperçu donnée au contre-essai précédent, et mesuré la capture
   en coupant une colonne trop tôt, avant le bout du « 3 ». Corrigé : 120,0 dp à mi-hauteur (120,5 dp en comptant tout
   pixel teinté) dans l'aperçu (`actuel-recherche-phrase`, `a4-2d`) ; 121 dp dans `recherche-coordonnees.jpg`, soit
   121,0 dp à mi-hauteur avec des bords interpolés, 121,1 dp en comptant les colonnes qui passent la mi-hauteur,
   121,5 dp en comptant tout pixel teinté (JPEG compris) ; la session principale y mesure 120,9 dp (121,0). L'aperçu
   est donc 1 dp plus étroit que la capture sur ces quinze caractères ; le § 12 le dit.
3. **Pixels rouges** (§ 13, point 1) : 1484 pixels exactement #D32F2F pour le texte et l'icône de l'alerte, dans
   chacun des deux écrans ; 1488 dans l'image, les 4 autres étant dans l'anneau du badge « SD », venu de la capture.
4. **Poids** (§ 13, point 1) : « au lieu de 0,10 à 0,35 Mo » (103 331, 105 788 et 346 666 octets dans `68a6dd0`).
5. **Lignes grises de `i1-2` et `i1-3`** : l'écart venait lui aussi de la palette. L'encre dessinée est la même dans
   les deux, #20272A (le gris #506169 sous le voile de 60 %), que l'export avait déplacée en #1F272A dans `i1-2` et en
   #22292C dans `i1-3`. Réexportées avec la nouvelle règle, les deux images ont #20272A sur #5A5E5F, soit 2,31:1 ;
   « 123456 » reste #070C0F, 3,00:1. Les légendes de `i1-2` et `i1-3` et la spec (§ 4.6 et § 7) disent « 2,3:1 ».

Contrôles : `python3 tools/sans-reseau/fonds.py && node tools/sans-reseau/apercus.cjs` (les 43 images : 36 en 256
couleurs, 7 en couleurs pleines) ; la page charge ses 17 fonds et toutes ses images sans erreur ; `fonds/` ne change
pas ; aucun nom, adresse, chemin du poste ni position réelle dans les fichiers modifiés. Les captures de
`docs/previews/p41-captures/` ne changent pas. Le dessin des écrans ne change pas : seules les légendes de `i1-2` et
`i1-3` changent dans `index.html`.

Non vérifié, à ne pas lire comme vérifié : comme au § 13.

## 15. Choix de l'utilisateur du 2026-12-09

La session maître a transmis les choix de l'utilisateur (page de choix du 2026-12-09) : 1 A, 2 A, 3 A, 4 A, 5 A, 6 une
note, 7 C, 8 B, 9 B, 10 A, 11 C, 12 A, 13 A, 14 A, 15 A, 16 A, 17 une note. Ils sont recopiés tels quels en tête de
`questions.md`, avec ce qu'ils retirent, et reportés dans la spec (§§ 0 à 8). Les images des variantes non retenues
restent dans `img/`, marquées « Non retenu » dans `index.html` et `questions.md` ; « En attente » pour la question 10.
Ce que j'en ai fait :

1. **A4 (1 A, 2 A, 3 A, 16 A)** : rien à redessiner. `a4-3a` (fiche en bas de la carte) est retenu, `a4-3b` et `a4-3c`
   non retenus (la fenêtre de `a4-3c` reste celle qu'ouvre « Enregistrer comme waypoint… », 16 A) ; spec § 2 : les
   quatre portes, la liste avec « Tout enregistrer », la fenêtre remplie partout.
2. **Le lien et la page (4 A, 5 A)** : `n12-4` (la page, avec l'heure et l'altitude) et `n12-5` (la position ouverte
   dans ToolMap) retenus ; spec § 3.3 : le bouton de la page ouvre ToolMap par `intent://p?d=…`, pas de page `g`.
3. **Note 6** (« Partage depuis le bouton en haut à gauche de l'écran uniquement, rien depuis le menu "position" ») :
   nouvel aperçu `n12-1c` : « Ma position par SMS » dans le menu de la boîte des coordonnées, en haut à gauche de la
   carte ; rien dans le panneau « Positionnement » (`actuel-positionnement`, « ne change pas »). `n12-1` (6 A) et
   `n12-1b` (6 B et C) non retenus. Deux points restent ouverts, posés en questions : la carte « Serveur injoignable »,
   qui proposait aussi l'envoi (question 18, `n12-7e` nouveau), et les deux « Partager » d'aujourd'hui, qui envoient un
   point de la carte et pas la position du GPS (question 19).
4. **Note 17** (« Le format le plus court en caractères… ») : le SMS n'est plus que le lien de la page, 70 caractères
   (76 au pire) au lieu de 140, toujours 1 SMS. Le lien porte toujours des degrés décimaux à 5 décimales, l'altitude et
   la précision en mètres, l'heure en secondes Unix ; ToolMap du destinataire réécrit dans ses propres réglages.
   `n12-2` refait, l'ancien message gardé à côté (`n12-2-avant`), `n12-3b` nouveau (le SMS reçu). Mesures
   (`longueurs.py`) : « Ma position : » et le lien, 84 caractères ; le lien sans « https:// », 62, pas retenu tant qu'on
   ne sait pas s'il reste cliquable dans toutes les applications de messages (à essayer sur un téléphone, spec § 7).
5. **Pas de secours automatique (7 C, 8 B, 9 B)** : retirés de la spec et des aperçus : le réglage « Secours par SMS »,
   l'envoi par ToolMap quand le serveur ne répond plus, l'état « Par SMS », sa pastille et sa notification, la liaison
   SMS de `MeshNode`, le numéro dans le groupe (message `PHONE`), la lecture des SMS (`RECEIVE_SMS`). Non retenus :
   `n12-6b`, `n12-6c`, `n12-7b`, `n12-7c`, `n12-7d`, `n12-7b-sombre` ; `n12-7a` devient la réponse B de la question 18.
   Décisions proposées 4 et 5 retirées (spec § 8) ; le dessin d'avant reste dans l'historique (commit `37cc12f`).
6. **L'alerte au groupe par SMS (10 A)** : en attente, comme l'a demandé la session maître, qui pose la question à
   l'utilisateur : elle partait « aux membres qui ont donné leur numéro », et avec 8 B personne ne le donne. Elle n'est
   pas redessinée ; `n12-8a` et `n12-8b` sont marqués « En attente · question 10 ». Si elle reste, c'est elle seule qui
   demande l'autorisation d'envoyer des SMS et son déblocage sous Android 15 (`n12-8b` ; spec § 3.4, tâche P41.9.5).
7. **MeshCore au lieu de Meshtastic (11 C)** : partie radio refaite (spec § 4 ; sources § 9 : code et documentation de
   MeshCore, wiki de Seeed, et des extraits de moteur de recherche, signalés « extrait ») :
   - **licence MIT** : ToolMap peut écrire ou reprendre le code qui parle aux radios sans changer de licence ;
   - **le T1000-E** est pris en charge : version « for MeshCore » de Seeed (39,90 $ hors taxes, extrait), ou une radio
     Meshtastic reprogrammée depuis un ordinateur (`flasher.meshcore.io`, rôle « Companion Bluetooth ») ; jamais la
     version LoRaWAN, que le flasher dit pouvoir rendre inutilisable ;
   - **le protocole « compagnon »** en Bluetooth (UART de Nordic) : ToolMap ajoute un canal à la radio
     (`CMD_SET_CHANNEL`) et y envoie ses trames en données binaires (`CMD_SEND_CHANNEL_DATA`), sans relais (« zéro
     saut ») ou par les relais (« flood ») ; un type de données propre à ToolMap sera à demander au projet MeshCore,
     avec l'adresse du dépôt comme contact (tâche P41.11.8) ;
   - **le canal (14 A, retenu)** : sa clé de 16 octets est tirée de celle du groupe (HKDF-SHA256). Le chiffrement du
     canal (AES-128, 2 octets d'authentification, sans identité de l'expéditeur) ne suffit pas : la trame scellée de
     ToolMap (AES-GCM) passe telle quelle ; une position fait 85 octets à l'antenne ;
   - **les relais** : les radios des randonneurs ne relaient pas ; au-delà de la portée directe (2 à 5 km d'après
     Seeed, plus loin à vue, rien derrière une crête), il faut un relais fixe en hauteur, public ou à soi. Ce que cela
     change sur le terrain : schéma `i1-6`, nouveau ;
   - **le temps d'antenne avec 13 A** (`temps-antenne.py`) : 0,63 s par position (0,90 s au réglage CR 4/8 des
     communautés française et suisse) ; une position toutes les 2 min, 19 s par heure, 0,5 % de l'heure (limite :
     10 %) ; tout par les relais, chaque relais qui entend un groupe de 5 radios émet 95 s par heure pour lui (26 % de
     ce qu'il peut émettre à 10 %) ;
   - **écrans** : `i1-1` (bloc « Sans réseau », ce qu'il faut), `i1-2` et `i1-3` (association, radios
     « MeshCore-… »), `i1-4` (page de la radio : réglage EU/UK (Narrow), canal, envoi, relais, temps d'antenne), `i1-5`
     et `i1-5-sombre` (carte bleue, « Envoyer par les relais ») refaits ; `i1-6` nouveau ; `i1-5c` (13 C, non retenu)
     ne change pas.
8. **Les questions radio qui changent de sens** : 12 A tient (le T1000-E est pris en charge), mais les relais posent la
   question 20 ; 13 A tient, mais ce que coûtent les positions aux relais pose la question 21 ; 14 A tient, son sens
   avec MeshCore est redit sous la question.
9. **Ordre (15 A)** : position reçue, SMS, puis radio ; c'est l'ordre du découpage (spec § 6 : P41.10, P41.9, P41.11).
   Le code viendra plus tard, sur ordre de la session maître : rien n'est codé ici.

**Questions nouvelles** (à la fin de `questions.md`, la recommandation en premier) :
- **18** (N12) La carte « Serveur injoignable » et le SMS : A, elle dit où trouver l'envoi, sans bouton (`n12-7e`) ;
  B, elle garde son bouton « Envoyer ma position par SMS » (`n12-7a`) ; C, elle ne parle pas du SMS.
- **19** (N12) Les deux « Partager » d'aujourd'hui (boîte des coordonnées et point central) : A, ils ne changent pas ;
  B, ils envoient le lien de la page ; C, « Partager cette position » quitte le menu de la boîte.
- **20** (I1) Le matériel pour essayer, avec MeshCore : A, deux T1000-E « for MeshCore », sans relais ; B, plus un
  relais solaire à soi (≈ 94 $) ; C, trois T1000-E, dont un reprogrammé en relais.
- **21** (I1) Par où passent les positions : A, les positions sans relais, l'alerte, sa fin et « Envoyer par les
  relais » par les relais ; B, tout par les relais ; C, « relais hors réseau » entre les radios du groupe.

Toujours en attente de l'utilisateur, par la session maître : la question 10.

Contrôles : `python3 tools/sans-reseau/fonds.py && node tools/sans-reseau/apercus.cjs` (les 48 images : 40 en 256
couleurs, 8 en couleurs pleines, dont `n12-1c`, qui n'atteint pas la qualité 95) ; chaque écran de la page a son
image et chaque image son écran ; la page charge ses 17 fonds sans erreur ; sur les 12 images nouvelles ou refaites,
aucune couleur écrite dans `index.html` ne bouge de plus de 2 à l'export ; `fonds/` et `docs/previews/p41-captures/` ne
changent pas ; aucun nom, adresse, chemin du poste ni position réelle dans les fichiers modifiés. Commit `8fde390`.

Non vérifié, à ne pas lire comme vérifié : que deux radios aux réglages CR 4/5 et CR 4/8 se comprennent (attendu,
l'en-tête LoRa portant le taux de codage) ; qu'une trame envoyée sans relais soit bien reçue et déchiffrée par un
compagnon à portée ; la portée entre un T1000-E et un relais de sommet ; la carte des relais (`map.meshcore.io`, non
joignable depuis la session) ; le voile qu'Android met sous ses fenêtres d'association ; tout ce qui demande un
téléphone, des radios ou le terrain (spec § 7).

## 16. Images du SCAN 25 retirées, alerte par SMS aux contacts choisis

Transmis par la session maître le 2026-12-09, tels quels. À sa question sur la réponse 10 (A envoyait l'alerte « aux
membres qui ont donné leur numéro », et avec 8 B personne ne le donne) : « 10. l’alerte par SMS, à qui : a, aux
contacts choisis ». Licences des cartes : « 1. les images avec le SCAN 25 : a, retirer, refaire sur cartes libres » ;
« 2. le SCAN 25 dans l’application : pas de choix — les clés sont ouvert depuis 2025, revérifie » (la session maître
revérifie les conditions de l'IGN) ; « 3. OpenSnowMap : pas de choix — ne change rien ». Consigne : rien d'autre ne
change avant sa relecture des questions 18 à 21 et de leurs images (commit `2b61a69`).

**Images du SCAN 25 (licences, 1 a)**
1. **Retirées de la branche** (`git rm`) : les 15 captures de `docs/previews/p41-captures/` qui montrent le SCAN 25
   Touristique, `cartes-et-calques-rando-hiver.jpg`, `conditions-snowbase.jpg`, `conditions-zoom-altitude-et-ou.jpg`,
   `conditions-zoom-altitude-sombre.jpg`, `croquis-forme-zone.jpg`, `dialogue-zoom-du-calque.jpg`,
   `fiche-ign-pentes.jpg`, `rando-hiver-z10-chamonix-zermatt.jpg`, `rando-hiver-z11-chamonix.jpg`,
   `rando-hiver-z14.jpg`, `rando-hiver-z14-ign-pentes-100.jpg`, `rando-hiver-z14-mode-nuit.jpg`,
   `rando-hiver-z14-reference.jpg`, `rando-hiver-z14-sans-ign-pentes.jpg` et `rando-hiver-z14-sans-snowbase.jpg`.
   L'historique du dépôt les garde.
2. **15 et non 16** : les 74 captures qui restent, regardées une à une, ne montrent aucune image du SCAN 25. Les deux
   plus proches sont gardées : `rando-hiver-z14-snowbase-toutes-altitudes.jpg`, où SnowBase dessinée à toutes les
   altitudes cache le SCAN 25 (relief gris, cotes olive, « Route du Tour » et « L'Arve » sont de SnowBase, vu à pleine
   résolution), et `cartes-disponibles-calques.jpg`, sans carte, dont le sous-titre nomme le fond (« Fond : IGN SCAN 25
   Touristique · 4 calques »). Si la seizième est l'une d'elles, la session maître la retire, ou me le dit.
3. **Rien à refaire** : aucune des 56 images de `img/` ni aucun fond de `fonds/` ne montre le SCAN 25. Les cartes des
   aperçus viennent des captures sur OpenStreetMap (`alpe-*`, `carte-pastille-partage`, `fiche-waypoint`,
   `nouveau-waypoint-clavier`, `pastille-coordonnees-menu`), les autres écrans sont sans carte ; aucun fichier de
   `docs/previews/p41-sans-reseau/`, de `tools/sans-reseau/` ni la spec ne cite une capture retirée. **Aucune capture à
   demander** sur des cartes libres.
4. `docs/previews/p41-captures/README.md` décrit encore les 15 captures retirées : laissé tel quel, c'est le fichier des
   captures de la session maître, à corriger quand elles sortiront de la branche de conception.

**L'alerte au groupe aussi par SMS, aux contacts choisis (question 10, a)** : écran 10 de `index.html`, refait (spec
§ 3.4, détail et règles).
1. **Le réglage** (`n12-8`, nouveau) : Réglages du partage ▸ « Sans réseau », au-dessus de la radio, « Alerte au groupe
   aussi par SMS », éteint par défaut ; « Envoyer à » Maison et Gardien du refuge (numéros masqués), « Choisir dans les
   contacts » (sélecteur d'Android, sans l'autorisation Contacts) ; le SMS en exemple et son coût par contact.
2. **L'autorisation** (`n12-8a`, `n12-8b`, refaites pour l'alerte : elles l'étaient pour le secours, non retenu) : la
   fenêtre de ToolMap avant la demande d'Android (ce qui partira, à qui, que rien d'autre ne part tout seul), puis, si
   Android bloque, les trois gestes du déblocage d'Android 15 ; sans lui, l'alerte part au groupe seulement.
3. **L'envoi et sa suite**, chacun à côté de sa capture « Actuel » : la feuille d'envoi a une ligne de plus, « Aussi par
   SMS à Maison et Gardien du refuge » (`n12-8c`) ; la carte de l'alerte en cours dit ce que sont devenus les SMS
   (`n12-8e`, 16 dp de plus) ; « Annuler l'alerte ? » dit que la fin part aussi par SMS (`n12-8f`). Chez le contact :
   l'alerte, une nouvelle position, la fin (`n12-8d`, schéma).
4. **Les captures « Actuel »** (`actuel-alerte-envoi`, `actuel-alerte-en-cours`, `actuel-alerte-annuler`) sont celles de
   P22 (2026-10-29, 0.4.124), tirées de `docs/previews/p22-alerte-emulateur.html` par `tools/sans-reseau/fonds.py`
   (`fonds/p22-alerte-*.jpg`, sans métadonnées) : 486 × 1080 px agrandis, plus flous que les autres. Les écrans proposés
   sont reconstitués d'après `GroupAlert.kt` et ces captures : haut de la feuille, voile de 32 %, icônes noires de la
   barre d'état sous la feuille (`fonds/barre-etat-feuille.png`, nouveau), champ arrondi à 12 dp, carte à 14 dp,
   couleurs mesurées (#F9DEDC, #410E0B, #B3261E), fenêtre d'annulation aux marges de la capture (24 dp, boutons de
   48 dp).
5. **Question 22** (nouvelle) : pendant l'alerte, la position suit-elle par SMS ? La réponse 10 A disait « avec chaque
   position », écrit pour des membres ; vers des contacts, ce serait 120 SMS par heure. Recommandé : A, si l'on a bougé
   de plus de 100 m, au plus toutes les 15 min, 8 h au plus.
6. **Longueurs** (`tools/sans-reseau/longueurs.py`, section nouvelle, cas courant / pire) : alerte sans message 87 / 93,
   avec un message de 40 caractères 128 / 134, nouvelle position 106 / 112, fin 21 : 1 SMS chacun ; 72 caractères de
   message tiennent dans 1 SMS (66 au pire) si les lettres hors de l'alphabet GSM (ê, ç, œ…) perdent leur accent ; un
   « ê » gardé ferait passer le SMS en Unicode, 3 SMS.
7. **Spec** : § 0, § 3.4 (réglage, contacts, autorisation, envoi, textes, alphabet, longueurs, attente du réseau mobile,
   écrans, question 22), § 4.6, § 6 (P41.9.5 et ses critères), § 7. `questions.md` : choix de la question 10 et ce qu'il
   retire, question 7 (images `n12-8a`, `n12-8b`), question 22.
8. **Non touché, comme demandé** : les questions 18 à 21 et leurs images. `i1-1` montre encore le bloc « Sans réseau »
   avec la radio seule (« sans l'alerte par SMS tant que la question 10 attend ») : à refaire après la relecture, la
   ligne de l'alerte au-dessus de la radio, comme dans `n12-8` (spec § 4.6). Le thème sombre des écrans de l'alerte
   n'est pas dessiné.
9. **Captures utiles, facultatives** : la feuille « Envoyer une alerte au groupe », l'alerte en cours et « Annuler
   l'alerte ? » sur la version d'aujourd'hui, en 1080 × 2400 : elles remplaceraient les captures de P22 agrandies, et
   `n12-8c`, `n12-8e`, `n12-8f` seraient retouchées au lieu d'être reconstituées. Les aperçus servent tels quels.

Contrôles : `python3 tools/sans-reseau/fonds.py && node tools/sans-reseau/apercus.cjs` : 56 images (48 en 256 couleurs,
8 en couleurs pleines) ; seules les 10 de l'écran 10 changent (`n12-8a`, `n12-8b` refaites, 8 nouvelles), les 46
autres sont identiques à l'octet près ; les fonds déjà là ne changent pas (7 nouveaux) ; la page charge ses 21 fonds
sans erreur ; sur les 7 écrans dessinés, aucune couleur écrite dans `index.html` ne bouge de plus de 2 à l'export (sur
`actuel-alerte-envoi`, des pixels noirs de la capture bougent de 6, invisibles) ; aucun nom, adresse, chemin du poste
ni position réelle dans les fichiers modifiés, aucune métadonnée dans les captures de P22.

Non vérifié, à ne pas lire comme vérifié : l'autorisation `SEND_SMS` et le menu « Autoriser les paramètres restreints »
sur un téléphone sous Android 15 ou 16 (Samsung et Xiaomi compris) ; les codes de résultat de `SmsManager` sans réseau
mobile et l'envoi quand il revient ; le rendu du SMS et de son lien chez le contact (spec § 7).

## 17. Huitième tour : relecture de la session maître du 2026-12-09

Treize points transmis par la session maître, tous faits ; aucun code avant son ordre.

1. **Apostrophes** : les dix « ’ » des citations de l'utilisateur sont rendus tels quels (`questions.md`, « Choix de
   l'utilisateur du 2026-12-09 » ; § 16 ci-dessus ; en-tête de l'écran 10).
2. **22 A dans les légendes** : celles de `n12-8`, `n12-8a`, `n12-8d` et `n12-8f` disent « dessiné pour 22 A ».
   `n12-8e` montre « SMS envoyé à Maison et Gardien du refuge » ; « Position envoyée par SMS à 14:47 » est sur la carte
   derrière la fenêtre de `n12-8f` ; `questions.md` l'attribuait à tort à `n12-8e`.
3. **Le SMS de position à 14:47, à 240 m** : une seule histoire, pour 22 A. L'alerte part à 14:32 ; à 14:47, premier
   moment permis (15 min), Camille est à 240 m : un SMS de position part. Arrêtée à 14:52 à 318 m, à 78 m du point de
   14:47, elle n'a plus bougé de 100 m : plus rien ne part. La fin à 15:40 : 3 SMS par contact (`n12-8d`). Distances
   recalculées par la formule de haversine : 240,0, 317,7 et 77,6 m. Mis à jour : `n12-8d`, `n12-8f`, leurs légendes,
   spec § 3.4, question 22.
4. **`i1-1` refaite** avec la ligne de l'alerte, comme `n12-8` : bloc « Sans réseau » à deux lignes, l'alerte repliée
   (« À Maison et Gardien du refuge »), la radio dépliée. La phrase sur la portée est écrite pour 21 A ; celles de B et
   de C sont dans la légende et dans la spec (§ 4.6).
5. **La 21 avant la 20** dans `questions.md` (numéros inchangés), et la 20 dit « avec 21 A ou B, les radios des
   randonneurs ne se relaient pas ». Même précision dans `i1-6` (« en A, les radios des randonneurs ne relaient pas »),
   sa légende, la note « Relais » de l'écran 14 et la spec (§ 0, § 4.4).
6. **Question 18 entre A et C** : B est retirée ; `n12-7a` reste dans `img/`, marquée « Retiré · 18 B ». Spec §§ 3.2,
   3.4 et 6 (critère de P41.9.4 : `n12-7e` ou `n12-7f`) ; questions 6 et 7 accordées.
7. **Les variantes qui n'avaient pas d'image** : 18 C, `n12-7f` (carte de 75 dp au lieu de 107) ; 19 A,
   `actuel-partage-android` (ce qu'envoie aujourd'hui « Partager cette position », « 45.09210, 6.07030 » : identique à
   aujourd'hui, la légende le dit) ; 19 B, `n12-1e` (le lien du point seul, 52 caractères) ; 19 C, `n12-1d` (le menu
   de la boîte sans « Partager cette position », de la même hauteur qu'aujourd'hui) ; 22 B, `n12-8-22b` et `n12-8d-22b`
   (2 SMS) ; 22 C, `n12-8-22c` et `n12-8d-22c` (positions à 14:47, 15:02, 15:17 et 15:32 : 6 SMS).
8. **Les états de l'alerte** : `n12-8-sans-contact` (« Choisissez au moins un contact », couleur d'erreur du thème),
   `n12-8e-attente` (« SMS en attente du réseau mobile »), `n12-8e-echec` (« SMS non envoyé à Gardien du refuge · nouvel
   essai »), `n12-8f-attente` (l'alerte annulée avant que son SMS soit parti : « Le SMS de l'alerte n'est pas encore
   parti : il ne partira pas. »). Les six écrans de l'alerte en thème sombre, écran 15 : `n12-8-sombre`,
   `n12-8a-sombre`, `n12-8b-sombre`, `n12-8c-sombre`, `n12-8e-sombre`, `n12-8f-sombre`. Le tableau des couleurs a huit
   lignes de plus.
9. **`n12-8e` aux marges de `GroupAlert.kt`** : 12 dp en haut, 8 en bas, 6 au-dessus du bouton (40 dp dans une boîte
   de 48) : la carte fait 130 dp, 16 de plus qu'aujourd'hui (114). Le fond de `n12-8f` aussi.
10. **Étiquette** de `n12-7b-sombre` : « Non retenu · 7 A, sombre » ; `questions.md` dit aussi 7 A.
11. **Question 15** : sous la question, inchangée, la note « 2026-12-09 : le découpage a changé, la partie SMS se réduit
    à P41.9.1 à P41.9.5 (version simple, carte, alerte par SMS) ».
12. **Rapport** : §§ 2 et 9 mis à jour (74 PNG, 22 questions, ordre de la page de choix) ; §§ 6 et 7 marqués « état du
    2026-12-08, remplacé par la spécification § 6 et § 8 ».
13. **`i1-6`** : dans le schéma « par un relais fixe », l'étiquette « Galaxy A54 » passe sous son point, la ligne du
    relais ne la traverse plus ; le mât a un pied et plus de barre (il ne se lit plus « A »). Le coût de `n12-8` s'écrit
    avec des espaces insécables (« 1 par », « 15 min »…).

**Pour la page de choix**, dans l'ordre 18, 19, 21, 20, 22 (aujourd'hui, puis chaque variante, la recommandation en
premier) :

| Question | Aujourd'hui | A (recommandé) | B | C |
|---|---|---|---|---|
| 18 | `actuel-partage-groupe` | `n12-7e` | retirée (`n12-7a`) | `n12-7f` |
| 19 | `actuel-pastille-coordonnees`, `actuel-menu-point-central` | `actuel-partage-android` (identique à aujourd'hui) ; `n12-1c` (le menu de la boîte avec « Ma position par SMS », note 6) | `n12-1e` | `n12-1d` |
| 21 | pas de radio | `i1-6` (premier schéma), `i1-1`, `i1-4`, `i1-5` | `i1-6` (deuxième schéma) | `i1-6` (troisième schéma) |
| 20 | pas de radio | `i1-6`, `i1-1` (ce qu'il faut) | du matériel, pas d'écran | du matériel, pas d'écran |
| 22 | `actuel-alerte-en-cours`, `actuel-alerte-annuler` | `n12-8`, `n12-8e`, `n12-8f`, `n12-8d` | `n12-8-22b`, `n12-8d-22b` | `n12-8-22c`, `n12-8d-22c` |

Et, déjà retenus : l'alerte par SMS (question 10) : `actuel-alerte-envoi` (aujourd'hui), `n12-8`, `n12-8a`, `n12-8b`,
`n12-8c`, `n12-8e`, `n12-8f`, `n12-8d`, ses quatre états et ses six écrans sombres ; le SMS réduit au lien (questions 4
A et 17) : `n12-2` (à côté de `n12-2-avant`), `n12-3b`, `n12-4`, `n12-5` ; MeshCore (question 11, C) : `i1-1` à `i1-6`
et `i1-5-sombre`.

**Une correction de plus, trouvée en dessinant les écrans sombres** : les filtres qui recolorent les morceaux des
captures claires comptaient les rangées transparentes de leur zone comme de l'encre pleine : une ligne #A9BAC1 en
travers de la page des réglages sombre. La couverture est maintenant multipliée par l'alpha de la source (les filtres de
l'écran 15 d'`index.html`) ; sur `i1-5-sombre` et `n12-7b-sombre`, déjà là, 9 270 pixels bougent d'une unité au plus,
sur chacune des deux images.

Contrôles :
- `python3 tools/sans-reseau/fonds.py && node tools/sans-reseau/apercus.cjs` : 74 images, 57 en 256 couleurs et 17 en
  couleurs pleines (les 9 écrans sombres dessinés et les 2 feuilles de partage de la question 19, marqués « couleurs
  exactes » ; 6 dont la palette n'atteint pas la qualité 95) ; un second export donne les mêmes fichiers à l'octet près.
  Par rapport au tour 7 : 18 images nouvelles, 10 changées (`i1-1`, `i1-6`, `n12-8`, `n12-8a` et `n12-8b` par la page
  sous la fenêtre, `n12-8d`, `n12-8e`, `n12-8f`, et les deux écrans sombres ci-dessus), 46 identiques à l'octet près ;
  3 fonds nouveaux (`barre-etat-sombre-voilee.png`, `barre-etat-sombre-feuille.png`, `heure-1433-blanc.png`), les
  autres identiques.
- La page charge ses 23 fonds sans erreur ; chaque écran de `index.html` a son image, et chaque image son écran (74).
- Sur les 19 écrans nouveaux ou changés exportés en 256 couleurs, aucune couleur écrite dans `index.html` ne bouge de plus
  de 2, sauf le gris #3C4043 de la feuille de partage d'Android (3, sur 99 pixels) : `actuel-partage-android` et `n12-1e`
  sont donc en couleurs pleines.
- Mesures dans la page : carte de `n12-8e` 130 dp ; carte de `n12-7f` 75 dp, de `n12-7e` 107 ; le réglage de
  `n12-8-sans-contact` finit à 830,5 dp, au-dessus de la barre du bas ; bloc de `i1-1` 456 dp ; les SMS de `n12-8d-22c`
  finissent au-dessus de l'étiquette du schéma (844 dp). Les écrans, réduits côte à côte, relus un par un.
- Rien de privé dans les fichiers modifiés (noms, numéros masqués et positions inventés ou publics) ; aucune métadonnée
  dans les PNG. `.conception-privee` gardé ; ni `version.properties`, ni code de l'application, ni journal, plan ou
  décisions touchés par ce tour.

Non vérifié, à ne pas lire comme vérifié : le rouge de la carte de l'alerte la nuit (#8C1D18, texte #F9DEDC, valeurs par
défaut de Material 3, que `Theme.kt` ne change pas d'après sa lecture) et les icônes de la barre d'état sous la feuille
d'envoi en thème sombre, dessinées blanches : à voir sur l'émulateur ; l'aspect de la feuille de partage d'Android
(`actuel-partage-android`, `n12-1e`, schémas) selon le téléphone ; tout ce que liste le § 16.

**Fusion de la branche de conception** (demandée par la session maître, commit `645afb1`) :
`origin/conception/groupes-hierarchiques` est fusionnée dans cette branche. Elle retire les 65 images aux cartes de la clé
`ign_scan_ws` encore au bout de la branche (`design-images`, `p17-format-sans-place`, `p20-images`, `p24-images`, `p26`,
`p28`, `p39-groupes`) et remplace les pages dont les images intégrées les montraient (`docs/previews/IMAGES-RETIREES.md`) ;
le journal, le plan et le reste viennent tels quels de la branche de conception. Seul conflit :
`docs/previews/p41-captures/README.md`, pris de la branche de conception. Aucun fichier de cette conception ne change, ni
`version.properties` ; aucune capture qu'utilisent les aperçus n'est modifiée (10 captures nouvelles, inutilisées ici) ;
la page charge toujours ses 23 fonds ; `.conception-privee` gardé.

## 18. Neuvième tour : relecture de la session maître du 2026-12-09, suite

La session maître a relu le tour 8 (§ 17) : six points et deux ajouts. Point par point :

1. **Sans réseau mobile, il n'y a pas de serveur non plus.** `n12-8e-attente` et `n12-8f-attente` montraient le groupe
   en ligne. En montagne, sans réseau mobile, le serveur ne répond plus : les deux écrans sont refaits sur la page de
   `n12-7e`, telle que la capture la donne (« Partage actif · 0 connecté(s) », « Hors ligne », « Serveur injoignable
   (réseau coupé ?) » en rouge à côté de « Membres »), avec les membres en « Synchronisation perdue · il y a
   7 minutes ». La carte « Serveur injoignable depuis 7 min » (question 18, A ; avec 18 C, celle de `n12-7f`, plus
   courte de 32 dp) vient **sous la carte de l'alerte**, à 12 dp, et avant celle de la batterie : `ShareScreen.kt` place
   la carte de l'alerte (`OwnAlertCard`) avant les cartes d'avertissement (`ShareAlertCards`, dont celle de la
   batterie), et celle du serveur sera la première de ces cartes. Les légendes le disent. Le refuge (du Wi-Fi sans
   réseau mobile) tient en une phrase au § 3.4 de la spec : le serveur répond, le groupe reçoit l'alerte, et seule la
   ligne du SMS attend (sauf si l'opérateur fait passer les SMS par le Wi-Fi). C'est ce que montraient les deux anciens
   dessins.
   Remarqué en dessinant, et écrit dans la légende de `n12-8e-attente` et au § 3.4 : sans lien, l'alerte au groupe
   attend elle aussi, et part dès qu'un lien s'ouvre (`MeshNode.startSos`) ; mais la carte compte ses 2 min de
   répétitions à partir de l'envoi (`GroupAlert.kt`), comme aujourd'hui : elle affiche « Répétée encore 1 min 40 s »
   alors que rien n'est parti. Je n'ai rien changé et je ne pose pas de question : à la session maître de dire s'il en
   faut une.
2. **Critères de P41.9.5** (spec § 6) : « 87, 128 et 21 unités au cas courant ; 106 unités et une seule position en
   attente : avec 22 A ou C » ; « rendus conformes aux images de la réponse choisie ; avec B ou C, les écrans dessinés
   pour A sont redessinés et validés avant le code », puis la liste des images. Au § 3.4 : « une nouvelle position en
   attente remplace la précédente (22 A ou C ; il n'en part qu'une, la plus récente) ».
3. **Légendes de `n12-8a-sombre` et de `n12-8b-sombre`** : « dessinée pour 22 A ».
4. **Questions 21 et 20** : « Aujourd'hui : ToolMap n'a pas de radio. » avant leurs images ; question 20 : « B et C
   n'ont pas d'image : ils changent du matériel, pas un écran. »
5. **Rapport, § 17** : « les filtres de l'écran 15 d'`index.html` » au lieu de `mask()` du générateur, et « 9 270 pixels
   bougent d'une unité au plus, sur chacune des deux images ». Recompté sur les images des commits `0af5a14~1` et
   `0af5a14` : 9 270 pixels changés sur chacune, d'une unité au plus.
6. **Spec § 4.6, mot pour mot** : pour `i1-4`, « Sans relais : seules les radios à portée directe (quelques km)
   reçoivent ces positions. L'alerte passe aussi par les relais. » ; pour `i1-5`, « T1000-E : position envoyée à 14:31,
   sans relais ; Paul et Galaxy A54 entendus par la radio. », votre ligne « sdk_gphone64_x86_64 (vous) · Par la radio »
   et l'âge de chaque membre comme sur l'image. La ligne « T1000-E · connectée » est maintenant **dessinée** : `i1-1b`
   (nouvelle, écran 12). C'est le bloc « Sans réseau » au retour de l'association : la ligne de la radio est repliée et
   dit « T1000-E · connectée », avec une flèche › qui ouvre la page « Radio LoRa » (`i1-4`, à côté). L'autre état,
   « T1000-E · non connectée » (radio éteinte, hors de portée du Bluetooth ou reliée à l'application MeshCore), est
   écrit dans la légende et dans la spec, pas dessiné.

Ajouts :
- **Le cas mixte** (spec § 3.4) : Maison a reçu l'alerte, le SMS à Gardien du refuge attend son nouvel essai, puis on
  annule. Chaque contact reçoit la suite de ce qu'il a reçu : la fin à Maison, rien à Gardien du refuge. La fenêtre
  dit : « Le groupe verra « Alerte levée par sdk_gphone64_x86_64 ». Maison recevra « Alerte ToolMap levée. » par SMS.
  Le SMS de l'alerte à Gardien du refuge n'est pas encore parti : il ne partira pas. » C'est écrit dans la spec et
  dessiné : `n12-8f-echec` (nouvelle, écran 10), sur `n12-8e-echec` à 14:33. Le critère de P41.9.5 le reprend : « après
  un envoi en partie refusé, sa fin ne part qu'aux contacts qui l'ont reçue ».
- **Crédit des fonds** : « Fonds de carte des captures : © les contributeurs d'OpenStreetMap » sous la page (lien vers
  https://www.openstreetmap.org/copyright) et dans la liste des aperçus, en tête de `questions.md`.

Contrôles :
- `python3 tools/sans-reseau/fonds.py && node tools/sans-reseau/apercus.cjs` : 76 images, 59 en 256 couleurs et 17 en
  couleurs pleines (les mêmes qu'au tour 8) ; un second export donne les mêmes fichiers à l'octet près. Par rapport au
  tour 8 : 2 images nouvelles (`i1-1b`, `n12-8f-echec`), 2 changées (`n12-8e-attente`, `n12-8f-attente`) et 72
  identiques à l'octet près ; les fonds sont identiques.
- La page charge ses 23 fonds sans erreur ; chaque écran de `index.html` a son image, et chaque image son écran (76).
- Sur les 4 images nouvelles ou changées, aucune couleur écrite dans `index.html` ne bouge de plus de 2 (l'export en
  256 couleurs comparé au rendu en couleurs pleines).
- Mesures dans la page : dans `n12-8e-attente`, la carte « Serveur injoignable » commence à 326,6 dp, 12,12 dp sous la
  carte de l'alerte (184,48 + 130), et fait 107 dp, comme dans `n12-7e`. Les quatre écrans de l'alerte (en ligne, sans
  serveur, `n12-7e`, le cas mixte), réduits côte à côte, relus un par un.
- Rien de privé dans les fichiers modifiés ; aucune métadonnée dans les PNG. `.conception-privee` est gardé ; ce tour ne
  touche ni `version.properties`, ni le code de l'application, ni le journal, le plan ou les décisions.

Non vérifié, à ne pas lire comme vérifié : la place de la carte « Serveur injoignable » est déduite de l'ordre du code
(`ShareScreen.kt`), pas vue sur l'émulateur, puisque cette carte n'existe pas encore. Les captures du partage et des
réglages ont été prises réseau coupé : l'icône du réseau mobile de leur barre d'état (barres grises et « ! ») reste
telle quelle, y compris sur les écrans dessinés en ligne ; elle n'est pas repeinte, faute de capture en ligne. Le
reste est listé au § 17.

## 19. Dixième tour : réponses du 2026-12-12 (troisième page de choix)

La session maître a transmis les réponses de l'utilisateur aux questions 18 à 22 et à V, recopiées telles quelles dans
`questions.md` (« Vos réponses du 2026-12-12 ») : 18 A, la carte « Serveur injoignable » dit où trouver l'envoi ; 19,
pas de choix, « intégré à "partager ma position" » ; 21 A, positions sans relais, alerte par les relais ; 20 A, deux
T1000-E, sans relais ; 22 A, une nouvelle position par SMS si l'on a bougé ; V, les images refaites après le 9 décembre
sont bonnes.

**La réponse 19, dessinée** (écran 5 d'`index.html`, à valider) : un seul point d'entrée, « Partager ma position »,
comme le demandait la session maître.
- `n12-1f` : le menu de la boîte des coordonnées n'a plus qu'une ligne pour partager, « Partager ma position », à la
  place de « Partager cette position », avec la même icône ; elle réunit cette ligne et « Ma position par SMS »
  (`n12-1c`, remplacée). Le menu garde ses trois lignes et sa taille d'aujourd'hui (sa largeur vient de « Format suivant
  DD ▸ DM ») ; « Copier les coordonnées » copie toujours le centre de la carte. Capture retouchée : le texte de la
  deuxième ligne repeint en blanc, le nouveau écrit aux mesures de `n12-1d` (60,3 dp, 118,9 dp, 14 sp).
- `n12-1g` : « Partager » quitte le menu du point central ; « Copier » et « Ouvrir avec » se partagent la rangée. Dans
  `CenterQuickMenu.kt`, chaque icône a le même poids dans une rangée à 8 dp de marge : avec deux icônes, chacune bouge
  d'un douzième de la rangée (302,9 dp), 25,2 dp. Capture retouchée : la rangée repeinte en blanc, les deux icônes de la
  capture, avec leur nom, rapprochées du milieu de 25,2 dp chacune.
- `n12-2b` : l'écran 6 devient « Partager ma position » : même position, même message (le lien), mêmes contacts, sous
  « Envoyer par SMS à » au lieu de « Envoyer à », puisque l'autre envoi n'a pas de contacts. Sous « Ouvrir l'application
  SMS » (monté de 64 dp, à 742 dp) et la phrase du coût, « Autre application » (bouton à contour, icône de partage, de
  830 à 878 dp : la fin de l'écran reste où elle était dans `n12-2`) ouvre le partage d'Android avec le même lien.
- `n12-1h` : ce qu'envoie « Autre application » : le lien de 70 caractères, avec la position du GPS, son altitude, sa
  précision et son heure, au lieu des coordonnées du centre de la carte qu'envoie aujourd'hui « Partager cette
  position » (`actuel-partage-android`).
- Ailleurs : la dernière phrase de `n12-8b` et de `n12-8b-sombre` disait « « Ma position par SMS » marche toujours » ;
  elle nomme maintenant « Partager ma position », et seule cette ligne change sur les deux images. La phrase de `n12-7e`
  (18 A) ne nomme pas la ligne (« touchez les coordonnées en haut à gauche de la carte ») : elle ne change pas.

**La note se lit de deux façons** (question 23, nouvelle, pour la session maître) :
- A, dessinée, que je recommande : un seul point d'entrée ; « Partager » quitte aussi le menu du point central. Ce
  qu'elle retire : on ne partage plus un point de la carte, seulement sa position (« Copier » reste, puis coller). Elle
  suit aussi la note de la question 6 : le partage depuis la boîte des coordonnées « uniquement ».
- B : « Partager » du point central reste et ouvre le même écran pour le point touché (« Partager ce point » : ses
  coordonnées, dans un lien de 52 caractères sans altitude, heure ni précision) : deux portes, un seul écran. Cet écran
  n'est pas dessiné : il le serait si B est choisie.
- Dans les deux lectures, le menu de la boîte (`n12-1f`) et l'écran (`n12-2b`) sont les mêmes.
- La fiche d'une position reçue (question 1, A, `a4-3a`, pas encore codée) a aussi « Partager » dans son ⋮ : avec A, il
  part et « Ouvrir avec » reste ; avec B, il ouvre le même écran pour la position reçue. Aucune image ne change (le ⋮ y
  est fermé) ; la légende de `a4-3a`, la question 23 et la spec (§ 2.3) le disent.
- À savoir : « Partager ma position » est déjà, dans l'application, le nom de la ligne du partage avec le groupe (écran
  « Partage de position », avec son interrupteur ; chaîne `share_sharing`) : deux lignes du même nom feraient deux
  choses différentes. Si la note visait cette ligne-là (l'envoi rangé dans l'écran du groupe), c'est une troisième
  lecture, que je n'ai pas dessinée, puisque la note de la question 6 met l'envoi dans la boîte des coordonnées
  « uniquement ».

**Les autres réponses, reportées** :
- Spec : § 0 (tableau), § 3.2 (où, l'écran, « Autre application »), § 3.4 (la carte, 18 A ; la position pendant
  l'alerte, 22 A ; le nom de la ligne), § 3.5, §§ 4.3 à 4.7 (21 A, 20 A), § 6 (P41.9 : 18 A, 22 A, note 19 ; critères de
  P41.9.3, P41.9.4 et P41.9.5 ramenés aux réponses retenues ; P41.11 : 21 A, 20 A), § 7 (le relais hors réseau retiré),
  § 8 (décision 6).
- `questions.md` : « Vos réponses du 2026-12-12 », telles quelles, puis ce qu'elles fixent ; la réponse en tête des
  questions 18 à 22 ; la question 23 ; la note du thème sombre.
- `index.html` : étiquettes « Retenu » (18 A, 21 A, 22 A), « Non retenu » (18 C, 19 B et C, 22 B et C ; 19 A, ne rien
  changer, le dit dans sa légende), « Remplacé » (`n12-1c`) et « Proposé · réponse 19, à valider » (les quatre écrans
  nouveaux) ; légendes accordées : les phrases de 21 B et C retirées de celle de `i1-1`, les variantes 18 C et 22 B ou C
  retirées des légendes de l'alerte, « Partager ma position » dans celles de `n12-8b` et `n12-8b-sombre`. Le schéma
  `i1-6` garde ses trois façons, qui montrent pourquoi un relais fixe compte ; « A · Sans relais (positions,
  recommandé) » y reste écrit : l'image n'est pas refaite pour un mot.

Contrôles :
- `python3 tools/sans-reseau/fonds.py && node tools/sans-reseau/apercus.cjs` : 80 images ; un second export donne les
  mêmes fichiers à l'octet près. Par rapport au tour 9 : 4 images nouvelles (`n12-1f`, `n12-1g`, `n12-1h`, `n12-2b`), 2
  changées (`n12-8b`, `n12-8b-sombre`), 74 identiques à l'octet près ; les fonds sont identiques. `n12-1f` et `n12-1g`
  sont en couleurs pleines (qualité 95 non atteinte, comme les autres retouches de ces deux captures), `n12-1h` en
  couleurs exactes, `n12-2b` en 256 couleurs.
- `n12-8b-sombre` : seuls les pixels de la phrase changent (79,5 à 301 dp, 592 à 604 dp). `n12-8b`, en 256 couleurs,
  change aussi de palette : hors de la phrase, des pixels de bord bougent (au plus de 22, sur le bord de la batterie de
  la barre d'état).
- Sur `n12-2b` et `n12-8b`, aucune couleur écrite dans `index.html` ne bouge de plus de 2 (l'export en 256 couleurs
  comparé au rendu en couleurs pleines).
- La page charge ses 23 fonds sans erreur ; chaque écran de `index.html` a son image, et chaque image son écran (80).
- Les quatre écrans nouveaux relus à pleine taille : le texte de `n12-1f` a la taille et la graisse des lignes de la
  capture ; la rangée de `n12-1g` ne garde aucune trace de « Partager ».
- Rien de privé dans les fichiers modifiés ; aucune métadonnée dans les PNG. `.conception-privee` est gardé ; ce tour ne
  touche ni `version.properties`, ni le code de l'application, ni le journal, le plan ou les décisions.

Non vérifié, à ne pas lire comme vérifié : la place des deux icônes de `n12-1g` est calculée d'après le code (poids
égaux), pas vue sur l'émulateur ; l'écran « Partager ce point » de la lecture B n'est pas dessiné. Le reste est listé au
§ 17.

## 20. Onzième tour : réponse à la question 23 (2026-12-13)

La session maître a transmis la réponse de l'utilisateur sur la cinquième page de choix (2026-12-12), telle quelle :
« Sans réseau 19. un seul « Partager ma position » : a, un seul point d’entrée ». La page numérotait 19 la question 23
de `questions.md` : c'est la lecture A, celle qui était dessinée.

Ce qu'elle fixe :
- un seul « Partager ma position », dans le menu de la boîte des coordonnées, à la place de « Partager cette position »
  et de « Ma position par SMS » (`n12-1f`) ;
- il ouvre l'écran « Partager ma position » : SMS aux contacts, ou « Autre application », avec le lien de la position du
  GPS (`n12-2b`, `n12-1h`) ;
- « Partager » quitte le menu du point central (`n12-1g`) et le ⋮ de la fiche d'une position reçue (`a4-3a`) ;
- non retenues : la lecture B (« Partager » du point central gardé, ouvrant l'écran pour le point) et la troisième
  (l'envoi rangé dans l'écran du partage avec le groupe). Le nom « Partager ma position », qui est aussi celui de la
  ligne du partage avec le groupe, était dit dans la question 23 : aucun changement n'est proposé.

Reporté :
- `questions.md` : « Votre réponse du 2026-12-12 (cinquième page) », telle quelle, puis ce qu'elle fixe ; la réponse en
  tête de la question 23, A « retenu », B « non retenu », la troisième lecture « non retenue » ; les renvois des
  questions 19 et V.
- Spec : § 0 (tableau), § 2.3 (le ⋮ de la fiche : « Ouvrir avec » seul), § 3.2 (un seul point d'entrée retenu, B et la
  troisième lecture non retenues, le nom), § 6 (titre de P41.9 ; P41.9.3 : « Partager » retiré du point central et de la
  fiche, critères sur les images retenues).
- `index.html` : les quatre écrans de la réponse 19 passent de « Proposé · réponse 19, à valider » à « Retenu · 23 A » ;
  en-têtes des écrans 5 et 6, encadré de l'écran 5 et légende de `a4-3a` accordés. Aucune image ne change.

Corrigé : au tour 10, en remettant en forme la spec, trois éléments de liste s'étaient collés au paragraphe d'avant
(« Délai » et « Messages » au § 4.3, la décision 7 au § 8). Ils sont de nouveau séparés ; les mots sont les mêmes (seuls
les blancs changent, vérifié en comparant les deux textes sans blancs).

Contrôles :
- `python3 tools/sans-reseau/fonds.py && node tools/sans-reseau/apercus.cjs` : les 80 images sont identiques à l'octet
  près à celles du tour 10 ; la page charge ses 23 fonds sans erreur ; `gen/build.sh` (outil de la session) refait la
  page à l'identique.
- Plus aucun « à valider » dans `index.html` ; la capture de l'écran 5 relue (étiquette « Retenu · 23 A »).
- Rien de privé ; `.conception-privee` gardé ; ni `version.properties`, ni le code de l'application, ni le journal, le
  plan ou les décisions. Commit marqué `[skip ci]` à la demande de la session maître (documents seuls).

Plus aucune question n'est ouverte. Non vérifié, comme au § 19 : la place des deux icônes de `n12-1g`, calculée d'après
le code.

Conception prête, choix reçus

## 21. Code, 2026-12-13 (session de codage « sans réseau »)

Branche `claude/sleepy-edison-ss1iyy`, versions 0.4.801 à 0.4.810. Détail et commandes : `docs/JOURNAL.md`, entrées
« Session P41 « sans réseau » (code…) » du 2026-12-13.

Ce qui marche (CI verte, contrôle sur émulateur compris, au commit `9164518`, puis `45ad9d8` pour P41.9.4 et P41.9.5) :
- **P41.10.1 à P41.10.3** : les positions sont trouvées dans un texte (liens Google Maps, Apple Plans, OpenStreetMap,
  `geo:`, page ToolMap, degrés décimaux, degrés minutes secondes, UTM, MGRS, Plus Codes complets), en recherche aussi
  (« Coller une position »), et un waypoint se remplit d'un texte collé.
- **P41.10.4 et P41.10.5** : « Ouvrir avec » d'un lien `geo:`, le bouton de la page ToolMap, « Partager » d'un texte
  (« Voir la position ») et le texte sélectionné (« Voir dans ToolMap ») ouvrent la carte et la fiche « Position
  reçue » (`a4-3a`), la liste de plusieurs positions (`a4-4a`) ou « Aucune position dans ce texte » (`a4-4b`, `n12-5`).
  Vérifié sur l'émulateur de la CI par `tools/emulator/received-intents.sh` (les quatre intentions, puis le lien
  rejoué depuis les applications récentes, qui n'ouvre rien) ; textes de chaque écran dans le journal du job.
- **P41.9.1 et P41.9.2** : le lien `https://jrrocks.github.io/ToolMap/p#…` et sa page `pages/p.html` (sans aucune
  requête ; `tools/pages/page-test.cjs`, 24 contrôles verts ; `img/code-page.png`).
- **P41.9.3** : « Partager ma position », seule entrée (question 23 A), ouvre l'écran du lien par SMS
  (`img/code-partager-ma-position.png`, `-sombre.png`, à comparer à `n12-2b`) ; « Partager » a quitté le menu du point
  central.
- **P41.9.4** : la carte « Serveur injoignable depuis 7 min » (`img/code-serveur-injoignable.png`, `-sombre.png`, à
  comparer à `n12-7e`), après une minute sans serveur, quand ce téléphone partage.
- **P41.9.5** : le réglage « Alerte au groupe aussi par SMS » (`img/code-alerte-sms-reglage.png`, `-sombre.png`, à
  comparer à `n12-8`), les fenêtres de l'autorisation (`n12-8a`, `n12-8b`), la ligne de la feuille d'envoi (`n12-8c`),
  celles de la carte de l'alerte (`img/code-alerte-sms-carte.png`, `n12-8e`) et de « Annuler l'alerte ? » (`n12-8f`) ;
  l'envoi par `SmsManager` et ses règles (100 m, 15 min, 8 h, une position en attente, nouveaux essais, fin seulement à
  qui a reçu l'alerte) sont couverts par les tests JVM de `SmsAlertPlan`.
- **P41.11.1** : `MeshCoreCodec`, trames du protocole compagnon de MeshCore, sans radio.

Choix faits faute de précision dans la spec (sans effet sur les écrans dessinés) :
- la carte « Serveur injoignable » paraît après **une minute** sans serveur (une coupure plus courte peut n'être qu'un
  changement de réseau) ;
- sans réseau mobile, un SMS de l'alerte est **retenté chaque minute** (rien ne part sans service ; écouter l'état du
  réseau mobile demanderait une autorisation de plus) ; un autre échec est réessayé après 1 min, 5 min, puis **toutes
  les 15 min** tant que l'alerte dure ;
- sans position connue au départ, l'alerte par SMS part avec la **première position** reçue.

Ce qui reste :
- comparer sur l'émulateur les fenêtres que Robolectric ne dessine pas (fiches, liste, `n12-8a`, `n12-8b`, `n12-8c`,
  `n12-8f`) avec les aperçus (session maître, `tools/emulator/branch-check.sh`) ;
- l'essai de P41.9.5 sur le modem de l'émulateur (un SMS par contact choisi, rien réglage éteint) : à écrire ;
- GitHub Pages à activer par l'utilisateur (Settings ▸ Pages ▸ Source : GitHub Actions) une fois le code dans `main` ;
- la ligne « Radio LoRa (MeshCore) » du bloc « Sans réseau » et P41.11.2 et suivantes attendent les radios.

À valider (non dessiné, non codé ou codé à l'identique d'un état voisin) :
- deux états de la page ToolMap ajoutés : « Ce lien ne contient pas de position. » et « Coordonnées copiées » pendant
  2 s (`img/code-page-sans-position.png`) ;
- l'état « Position désactivée » de l'écran « Partager ma position », avec « Activer la position » (même carte que
  « Position en attente… » de `n12-2b`) ;
- **« Ouvrir par défaut »** : pour que la page ToolMap s'ouvre dans ToolMap sans passer par le navigateur, Android
  demande d'ajouter le lien à la main (Infos sur l'appli ▸ Ouvrir par défaut ▸ Ajouter un lien), le lien n'étant pas
  vérifié (question 5 A). Deux façons de le proposer, non codées : A, une fenêtre au premier lien reçu
  (`img/q-ouvrir-defaut-a.png`) ; B, une carte au-dessus de la fiche « Position reçue », fermable
  (`img/q-ouvrir-defaut-b.png`). Recommandé : **B**, discrète et à l'endroit où le besoin se voit.

Questions, non bloquantes (le reste du code avance sans elles) : « Ouvrir par défaut » : A (fenêtre au premier lien
reçu) ou B (carte au-dessus de la fiche, recommandé) ? Et les deux états ajoutés de la page (« Ce lien ne contient pas
de position. », « Coordonnées copiées ») et « Position désactivée » vous conviennent-ils ?

Code prêt pour l'essai : P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1 (45ad9d8)

## 22. Code, 2026-12-13 : réponses 24 et 25

Réponses de l'utilisateur (sixième page de choix, transmises par la session maître, mot pour mot) : « Sans réseau 24.
« Ouvrir par défaut » : b, carte sur la fiche » ; « Sans réseau 25. trois états ajoutés : a, oui, les trois ».

- Codé : la carte « Ouvrir ces liens directement dans ToolMap » au-dessus de la fiche « Position reçue », fidèle à
  `img/q-ouvrir-defaut-b.png` (rendu de la carte : `img/code-ouvrir-defaut.png`). Une seule fois, pour une position
  venue de la page ToolMap, sur Android 12 et plus, tant que le lien n'est pas à ToolMap ; « Plus tard » la ferme,
  « Réglages » ouvre « Ouvrir par défaut » de ToolMap.
- Validés sans changement : « Ce lien ne contient pas de position. », « Coordonnées copiées », « Position désactivée ».
- Vérifié : tests Robolectric ; sur l'émulateur de la CI, le même lien de la page une seconde fois ne montre plus la
  carte (`received-intents.sh`). Reste : la carte posée sur la fiche, à comparer sur l'émulateur (Robolectric ne dessine
  pas la fenêtre).

- CI verte (run 49120961028, `aec82b5`), après le passage des jars Robolectric par le miroir de Maven Central (le run de
  `c08c7d8` avait échoué sur un « 429 », caches de la CI vidés). Texte de l'écran sur l'émulateur : la carte (titre,
  texte, « Plus tard », « Réglages ») au-dessus de « Position reçue » au premier lien de la page, plus au second.

Code prêt pour l'essai : P41.10.5 (carte « Ouvrir par défaut »), avec P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1 (aec82b5)

## 23. Code, 2026-12-13 : défauts relevés sur l'émulateur du poste (essai de `aec82b5`)

Corrigés dans `564df03` (0.4.813), CI verte (run 49133431886, contrôle sur émulateur compris) :
1. « Ouvrir l'application SMS » n'est plus grisé : `SENDTO smsto:` est déclaré dans `<queries>` (sans cela, Android 11+
   cachait l'application SMS). Le rendu `img/code-partager-ma-position.png` le montre toujours grisé : Robolectric n'a
   pas d'application SMS.
2. **Plus Codes** : mon § 21 les annonçait à tort, ils n'étaient pas codés. Ils le sont maintenant : un Plus Code complet
   (`8FQ833RC+R4`) se lit sans réseau, dans un texte partagé comme dans « Recherche » (spec § 2.2 complétée). Un code
   court (`33RC+R4 Grenoble`) demande un lieu, donc le réseau : il n'est pas lu. « Chercher « … » » ne prend plus les
   lettres collées à des chiffres.
3. « Activer la position » démarre le GPS sans quitter l'écran (l'écran a son propre GPS, la carte étant arrêtée sous
   lui). Localisation du téléphone coupée : l'écran dit « Position désactivée » avec « Activer la position », qui ouvre
   alors les réglages de localisation d'Android.
4. Avec la carte « Ouvrir par défaut », la fiche s'ouvre entière.
5. Les repères restent vifs et numérotés (1, 2, 3 cerclés de blanc ; pastille cerclée pour une seule position) : la
   carte est voilée par une couche sombre posée sous eux, à la place du voile de la fiche, qui les assombrissait. La
   carte cadre les repères au-dessus de la fiche.
6. n12-8b ne paraît que pour un APK installé depuis le navigateur ou un gestionnaire de fichiers (source d'installation
   donnée par Android 13+). Refusée deux fois par l'utilisateur, ou installée autrement (boutique, `adb`), l'autorisation
   laisse l'interrupteur éteint, comme après un premier refus. Espace rétablie après « ▸ ».
7. « Recherche » : une position tapée ou trouvée dans un texte est à « 112,0 km » de ma position, comme sur sa fiche ;
   les lieux et la bibliothèque restent mesurés depuis le centre de la carte, qui les classe.

Voulu : à la réouverture de « Partager ma position », seuls les destinataires du dernier SMS sont cochés de nouveau ;
« Maison », ajouté sans envoi, reste proposé, décoché.

À voir sur l'émulateur du poste : les repères et la fiche contre `a4-4a`, `a4-3a` et `q-ouvrir-defaut-b` ; les boîtes de
la carte (coordonnées, échelle) ne sont plus voilées sous une fiche de position reçue, à l'inverse des aperçus (voile de
la carte dessiné par MapLibre, sous les boîtes).

Questions (non codées, sans aperçu) :
- n12-8b, refus définitif hors paramètres restreints (APK d'une boutique ou d'`adb`, refusé deux fois) : rien ne dit
  comment rallumer. Recommandation : la même fenêtre sans les étapes des paramètres restreints, « Autorisation SMS
  refusée », « Autorisations ▸ SMS ▸ Autoriser » et « Ouvrir les infos ».

Code prêt pour l'essai : corrections 1 à 7, avec P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1 (564df03)

## 24. Code, 2026-12-13 : second essai sur l'émulateur du poste (essai de `564df03`)

Corrigés dans `b378ff1` (0.4.814), CI verte (run 49147317448, contrôle sur émulateur compris) :
- **a4-4a** : les numéros 1, 2, 3 sont des images dessinées par Android (disque, anneau blanc, chiffre blanc en gras),
  plus un texte de la carte, qui ne s'affichait pas. La carte cadre les repères entre les boîtes du haut (coordonnées,
  précision) et la feuille ; le cadrage ne laisse plus de marge sur la caméra après la fermeture de la feuille.
- **A** : localisation coupée juste après une position, le titre dit « Position désactivée », la dernière position reste
  dessous, avec « Activer la position ».

Réponses :
- **E** : oui, « 1824 m » est l'altitude du relief hors ligne. La fiche ne dit pas « relief », comme le demande la spec
  (§ 2.2, point 6 : « La fiche n'ajoute pas « relief » », `a4-3a`, `n12-5`) ; « Nouveau waypoint » l'écrit « 1824 m ·
  relief ». Si vous voulez « · relief » sur la fiche aussi, c'est un changement de l'aperçu validé.

Questions pour l'utilisateur (non codées) :
- **B, « dernier envoi aujourd'hui »** après « Ouvrir l'application SMS » puis un retour sans rien envoyer : ToolMap ne
  sait pas si le SMS est parti. Le texte vient de l'aperçu validé `n12-2b`. Recommandation : « ouvert dans Messages
  aujourd'hui » (de même « hier », « le 12/12 »), à la même place.
- **Refus définitif de l'autorisation SMS** (refusée deux fois, APK d'une boutique ou d'`adb`) : aperçu
  `img/q-sms-refus-definitif.png`, la fenêtre de `n12-8b` avec « Autorisation SMS refusée », « Android ne la demande plus
  après deux refus. Pour l'accorder : », « 1. « Ouvrir les infos » ci-dessous », « 2. Autorisations ▸ SMS ▸
  **Autoriser** », la note « Sans elle, l'alerte part au groupe seulement ; « Partager ma position » marche toujours. »,
  et « Fermer », « Ouvrir les infos ». Recommandation : oui.

Code prêt pour l'essai : a4-4a (numéros et cadrage) et « Position désactivée », avec P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1 (b378ff1)

## 25. Code, 2026-12-14 : réponses « Recommandations » et repères de la liste

CI verte sur `bb055b8` (0.4.817, run 49246127601, contrôle sur émulateur compris) :
- **B** (réponse du 2026-12-14) : la ligne d'un destinataire de « Partager ma position » dit « ouvert dans Messages
  aujourd'hui », « ouvert dans Messages hier », « ouvert dans Messages le 12/12 », à la place de « dernier envoi … ».
- **Refus définitif de l'autorisation SMS** (réponse du 2026-12-14, `img/q-sms-refus-definitif.png`) : refusée une
  deuxième fois hors des paramètres restreints, l'autorisation ouvre « Autorisation SMS refusée », « Android ne la demande
  plus après deux refus. Pour l'accorder : », « 1. « Ouvrir les infos » ci-dessous », « 2. Autorisations ▸ SMS ▸
  **Autoriser** », la note, « Fermer » et « Ouvrir les infos ». ToolMap s'en souvient : un essai suivant la rouvre aussitôt.
  Un APK installé depuis le navigateur garde `n12-8b`.
- **Repères de la liste (a4-4a)** : la cause des symboles absents était le rendu logiciel de l'émulateur (`-gpu
  swiftshader_indirect`), trouvée par la session maître. Choix : la couche de symboles de la carte, en images (disque
  bleu-vert, anneau blanc, chiffre blanc en gras, dessinés par Android), qui bouge avec la carte dans la même image,
  comme les autres repères ; le dessin par Compose (`5242cca`) suivait la caméra avec une image de retard et est retiré.
  Les captures de la CI (swiftshader) ne montrent pas ces repères : essai en `-gpu host`. Le cadrage compte la poignée
  de la feuille (le repère 1 ne la touche plus).
- « Partager ma position » : un appui simple sur la boîte des coordonnées ouvre son menu, dont la ligne ouvre l'écran.

Code prêt pour l'essai : repères de la liste, « ouvert dans Messages », refus définitif, avec P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1 (bb055b8)

## 26. Code, 2026-12-14 : essai de `bb055b8` conforme, halo, suite de P41.11

L'essai de `bb055b8` en `-gpu host` par la session maître est conforme (a4-4a de jour et de nuit, a4-3a, « ouvert dans
Messages », refus définitif, aucun plantage). Corrigé dans `2fea0d4` (0.4.818), CI verte (run 49263985163) :
- le halo des repères numérotés passe à 21 dp, soit 3 dp au-delà de l'anneau blanc, comme la lueur de `a4-4a` ; une
  position seule garde ses 24 dp (`a4-3a`).

Voulu : l'interrupteur « Alerte au groupe aussi par SMS » ne s'allume pas sans contact coché ; la ligne d'aide
« Choisissez au moins un contact » s'écrit alors sous lui, en couleur d'erreur (spec § 3.4,
`img/n12-8-sans-contact.png`).

**Où en est P41.11 (radios LoRa, MeshCore)** : le brief ne demandait que ce qui marche sans matériel.
- P41.11.1 est faite : `MeshCoreCodec` code et décode les messages, avec des tests JVM.
- P41.11.2 et les suivantes demandent les radios : appairage Bluetooth, envoi et réception réels, la ligne « Radio LoRa
  (MeshCore) » du bloc « Sans réseau », essais sur le terrain. Elles attendent que l'utilisateur ait ses radios.

Reste aussi de P41.9.5 : l'essai du modem de l'émulateur (un SMS par contact choisi, aucun SMS réglage éteint), qui demande
`adb emu` sur un émulateur.

Code prêt pour l'essai : halo des repères numérotés, avec P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1 (2fea0d4)

## 27. Code, 2026-12-14 : essai de `2fea0d4` conforme, test des contacts non cochés

L'essai de `2fea0d4` sur l'émulateur du poste est conforme : le halo dépasse de 3,0 dp l'anneau blanc, `a4-3a` n'a pas
changé, « Choisissez au moins un contact » s'affiche sans contact, sans plantage. Le cas « contacts proposés, aucun
coché », non essayé sur l'émulateur, est couvert par un test JVM (`SmsAlertSettingsTest`) dans `0ff400d` (0.4.819), CI
verte (run 49276917353) : l'interrupteur reste éteint, la ligne d'aide s'affiche, et cocher le contact l'ajoute. Aucun
code de l'application n'a changé.

Code prêt pour l'essai : P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1 (0ff400d)

## 28. Nouveautés (2026-12-14)

Lignes pour `app/src/main/assets/nouveautes.md` (format de `docs/specs/app-update.md` § 3.5 de la branche
`claude/eager-fermi-sh7zkz`), à réunir avec celles des autres branches ; fichier non créé sur cette branche :

```markdown
- 📤 Envoyez votre position par SMS depuis la boîte des coordonnées
- 📍 Une position reçue par SMS, lien ou texte collé s'ouvre sur la carte
- 👥 L'alerte au groupe part aussi par SMS, à activer dans les réglages
- 👥 Le partage vous dit quand le serveur ne répond plus
```

Quatre lignes, 51 à 68 caractères. 📤 : « Partager ma position » n'est pas le partage de groupe (👥), c'est un envoi ; 📍 : une
position (points). Hors de ces lignes, faute de place : les Plus Codes lus dans un texte ou en recherche, la carte
« Ouvrir ces liens directement dans ToolMap ».

`docs/specs/ui-index.md`, ligne G12 : la rangée d'icônes du point central est « Copier · Ouvrir avec ».

Code prêt pour l'essai : P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1 (0ff400d)

## 29. Code, 2026-12-14 : thème sombre et police à 1,3

Demande : le téléphone de l'utilisateur est en thème sombre ; chaque écran de cette session rendu en sombre avec une
police à 1,3 (360 dp de large), et ce qui est illisible ou coupé est corrigé sans changer l'aperçu validé ni la place
des panneaux. Test de rendu `DarkLargeFontRenderTest`
(`./gradlew :app:testDebugUnitTest --tests '*DarkLargeFontRenderTest*' -Ptoolmap.renders=<dossier>`), images dans
`img/sombre/`.

**Écrans vérifiés** (couleurs du thème partout, contraste lisible) :

- « Partager ma position » : position connue, « Position en attente… », « Position désactivée » (`share-fix-sombre-1-3.png`, `share-off-sombre-1-3.png`) ;
- réglage « Alerte au groupe aussi par SMS », activé et désactivé (`sms-setting-sombre-1-3.png`) ;
- cartes « Serveur injoignable » (ambre sombre du thème), « Ouvrir ces liens directement dans ToolMap », « Alerte en cours » avec les quatre états du SMS : envoyé, en attente du réseau, non envoyé, position envoyée (`cards-sombre-1-3.png`) ;
- panneau « Position reçue » d'une page ToolMap avec la carte « Ouvrir par défaut » au-dessus, panneau d'un texte, liste numérotée (`sheet-page-sombre-1-3.png`, `sheet-list-sombre-1-3.png`) ;
- fenêtres « Envoyer l'alerte aussi par SMS ? » et « Autorisation SMS bloquée / refusée » : Robolectric ne dessine pas les fenêtres, vérifiées par lecture du code.

**Corrigé** :

1. Fenêtre « Autorisation SMS bloquée » ou « refusée » : le disque ambre clair et le cadenas brun restaient tels quels en sombre. Ils prennent les couleurs ambre du thème, comme la carte « Serveur injoignable » : disque ambre sombre, cadenas ambre clair, ce que montre `img/n12-8b-sombre.png`. Rien ne change en clair.
2. Panneau d'une page ToolMap : « relevée le 08/12 à 13:32 · ± 5 m » était coupé après « · » ; la ligne passe sur deux lignes quand la police est grande (une seule à la taille normale, comme l'aperçu).
3. Liste des positions : « km » partait seul à la ligne ; distance et précision ne se coupent plus (espace insécable).

**À choisir** : rien ; aucune couleur nouvelle n'a été nécessaire.

Les panneaux se dessinent dans l'écran pour les tests seulement (`LocalSheetsInPlace`, jamais mis par l'application).

Essai sur émulateur de la CI (run 49386562992, vert) : le panneau d'une page ToolMap affiche « relevée le 08/12 à 13:32 ·
± 5 m » ; `received-intents.sh` lit désormais les espaces insécables comme des espaces (premier run, 49382503275, rouge
pour cette seule raison). Ligne G12 de `docs/specs/ui-index.md` : déjà à jour depuis `e7c7880` (« Copier · Ouvrir
avec », « Partager » retiré le 2026-12-13).

Code prêt pour l'essai : P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1, thème sombre et police 1,3 (878061a)

## 30. Code, 2026-12-15 : « Position reçue » ouverte en entier, contraste du turquoise

Essai de `878061a` (0.4.821) par la session maître : conformes la fenêtre « Autorisation SMS refusée », la page reçue
avec « Ouvrir par défaut », « ± 5 m », « km », les quatre états de « Partager ma position ».

**Corrigé** : sur 360 dp avec une police à 1,3, le panneau d'une position sans carte « Ouvrir par défaut » s'ouvrait à
mi-hauteur et coupait la rangée « Enregistrer comme waypoint · Copier les coordonnées ». Il s'ouvre maintenant à sa
pleine hauteur, comme la liste et le panneau sous la carte (`n12-5.png`). Test `ReceivedSheetHeightTest` (360 × 640 dp,
police 1,3, panneau d'un texte et panneau d'une page sous sa carte) : rouge sans la correction (bas de la rangée à
1376 px pour un écran de 1280 px), vert avec.

**Contraste en thème clair** : les pastilles numérotées de la liste et le lien du SMS sont du turquoise #14918C de
l'aperçu validé (`a4-4a.png`, `n12-2b.png` : même couleur au pixel près), 3,85:1 avec le blanc ; les pastilles de la
carte sont en #168F8B, 3,94:1. Rien n'a été changé. Avant / après : `img/q-contraste-turquoise.png` :

- A, actuel : #14918C, sous 4,5:1 ;
- B, proposé : #107A76 en thème clair pour les pastilles (liste et carte) et le lien, 5,16:1 avec le blanc et 4,70:1
  sur le fond de page ; le thème sombre ne change pas.

CI verte : run 49426039276 (contrôle sur émulateur compris).

Question pour l'utilisateur : en thème clair, garder le turquoise de l'aperçu (A, #14918C, 3,85:1) pour les pastilles
numérotées et le lien du SMS, ou prendre le turquoise plus foncé (B, #107A76, 5,16:1) ? (`img/q-contraste-turquoise.png`)

Code prêt pour l'essai : P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1, panneau « Position reçue » à pleine hauteur (3789b1d)

## 31. Code, 2026-12-15 : panneaux fermés à l'arrivée d'une position, carte « Ouvrir par défaut » une seule fois

Essai de `3789b1d` (0.4.822) par la session maître : la rangée d'actions de « Position reçue » est entière à 360 dp et
×1,3 (clair, sombre, avec ou sans la carte, position allumée ou éteinte), et l'écran suit `n12-5` à 411 dp et 1,0.

1. **Carte « Ouvrir par défaut » revenue au second lien** (`smoke.sh`, émulateur surchargé). Réponse à la question :
   fermer « Position reçue » par Retour ne change rien, la carte est notée « proposée » au moment où elle s'affiche
   (`OpenByDefault.offer`), quelle que soit la façon de fermer le panneau. Mais cette note s'écrivait en différé
   (`apply`) : un processus tué juste après (système bloqué, ANR, chien de garde) la perdait, et la carte revenait au
   lien suivant. Elle s'écrit maintenant tout de suite (`commit`). Les 2 installations sur 11 sans carte au premier
   lien ne s'expliquent pas par ce code (la carte n'est refusée que si elle a déjà été proposée, ou si le lien est déjà
   celui de ToolMap dans « Ouvrir par défaut ») : à revoir sur l'émulateur neuf.
2. **Lien reçu avec « Positionnement » ouvert** : la spécification ne le disait pas ; les aperçus validés (`n12-5.png`,
   `a4-3a.png`) montrent le panneau sur la carte seule. Une position reçue ferme maintenant le menu principal,
   « Positionnement », « Traces et waypoints », « Croquis » et le menu du point central, comme la carte le fait déjà
   derrière un écran plein. Pas de test automatique (écran de la carte) : à voir sur l'émulateur.

CI verte : run 49483873024 (contrôle sur émulateur compris).

La question du § 30 reste ouverte (turquoise du thème clair, `img/q-contraste-turquoise.png`).

Code prêt pour l'essai : P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1, panneaux fermés à l'arrivée d'une position (6929956)

## 32. Code, 2026-12-15 : la carte se place sur la position reçue, même en « Suivi »

Essai de `6929956` (0.4.823) par la session maître, émulateur démarré à froid : conforme (carte « Ouvrir par défaut » au
premier lien sur 4 installations neuves sur 4, jamais au second ; « Positionnement » fermé par un lien geo: comme par
un lien de page ; aucun plantage, ANR ni problème signalé).

Remarque vue une fois : au premier lien après l'installation, « Suivi » allumé, la carte derrière la feuille est restée
à l'échelle du monde. La spécification (§ 2.3) veut la carte « centrée sur le point ». Cause : en « Suivi », la caméra
suit la position. Au premier lancement, le suivi s'allume après le cadrage de la position reçue et l'annule ; sans
position encore, la carte reste où elle était. Ensuite, chaque nouvelle position ramènerait la carte sur l'utilisateur.

**Corrigé** : le cadrage d'une position reçue arrête le suivi, comme un glissé de la carte mais sans le retour
automatique ; le bouton de position le relance. Le cadrage se refait quand la position s'allume après lui. Ce qui se
voit : le bouton de position passe à l'état « libre », celui qu'il prend déjà après un glissé. Pas de test automatique
(MapLibre ne tourne pas sous Robolectric) : à voir sur l'émulateur, installation neuve, « Suivi » allumé.

CI verte : run 49499401900 (contrôle sur émulateur compris).

La question du § 30 reste ouverte (turquoise du thème clair, `img/q-contraste-turquoise.png`).

Code prêt pour l'essai : P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1, carte placée sur la position reçue en « Suivi » (dd4a05f)

## 33. Code, 2026-12-15 : zoom dans une bande étroite, feuille et sa trace, tuiles égales

Essai de `dd4a05f` (0.4.824) par la session maître : deux défauts, trois remarques. Corrigé en `bcab17a` (0.4.826),
trace de diagnostic en `270d65b` (0.4.827).

**1. Premier lien, carte « Ouvrir par défaut », « Suivi » : la carte restait à l'échelle du monde.** Cause trouvée : la
bande libre au-dessus de la carte (82 à 109 dp) est plus petite que la marge de cadrage (48 dp en haut et en bas).
MapLibre n'avait plus de place pour la boîte et rendait le zoom minimal, d'où l'échelle du monde. Le repère était bien
au milieu de la bande. Le zoom se calcule maintenant dans `:core` (`MapShift.fitZoom`), dans une bande dont la marge
se réduit au quart de sa hauteur (`MapShift.band`). Une bande de moins de 64 dp (la carte sur la boîte du centre, à
360 dp × 1,3) laisse les boîtes de côté et cadre entre le haut de la carte et la carte « Ouvrir par défaut ». Si la place
manque encore, elle garde 64 dp au-dessus de la feuille. Tests : `MapShiftTest` (boîte de 500 m dans 100 dp : zoom
de rue ; bandes étroite, couverte, presque pleine).

**2. Feuille revenue 90 dp plus bas après une recréation (une fois sur deux) : cause non trouvée.** Non reproduite sous
Robolectric avec la police du système et le rendu natif : contenu qui grandit avant, pendant et après l'ouverture,
état sauvé puis rendu. Le correctif est donc une garde, pas la réponse.

- **Ce que la garde protège** : la feuille « Position reçue » (avec ou sans la carte « Ouvrir par défaut ») et la liste.
  Quand la hauteur de son contenu change (la ligne « 1,57 km · cap » qui arrive avec la position après l'ouverture,
  l'une des deux causes possibles) ou quand les marges système de la fenêtre changent (marges arrivées après la
  première mise en page, l'autre cause possible), la feuille est renvoyée à sa pleine hauteur. Elle ne l'est pas
  pendant qu'on la tire vers le bas pour la fermer. Si la cause est ailleurs (rien ne change après la pose), la garde ne
  fait rien, et la trace le montrera.
- **La trace** : `adb logcat -s ToolMapSheet`, rien à l'écran. Chaque ligne : `#n` (ordre), `t=` (ms depuis le
  démarrage du téléphone), puis l'événement :
  - `screen.create recreated=true|false` : l'activité est (re)faite ;
  - `theme.applied dark=true|false` : le thème avec lequel l'écran se dessine ;
  - `map.ready` : la carte peut être cadrée ;
  - `sheet.content h=` et `sheet.window h=` : hauteurs en px du contenu de la feuille et de sa fenêtre, à chaque
    changement ;
  - `sheet.settled state= offset= expected= window= content= handle=` : la feuille s'est arrêtée. `offset` est le haut
    de la feuille dans sa fenêtre ; `expected` le haut à pleine hauteur (fenêtre − contenu − poignée de 48 dp). Les deux
    sont égaux quand c'est juste ; `offset` plus grand (de l'ordre de 237 px à 2,625 px/dp) quand la feuille est trop
    basse ;
  - `sheet.reexpand reason=content:<h>,insets:<haut>/<bas> state=` : la garde renvoie la feuille à pleine hauteur, et
    pourquoi.
- **Lecture** : une feuille trop basse se voit par un dernier `sheet.settled` avec `offset > expected`. Les lignes
  `sheet.content`, `sheet.window` et `sheet.reexpand` juste avant disent si le contenu ou la fenêtre ont changé après la
  pose. Leur ordre face à `theme.applied` et `map.ready` situe le moment. Dans les tests, la trace donne
  `offset=365 expected=365`.

**3. Tuiles de hauteurs différentes** : elles prennent la hauteur de la plus haute, comme sur `n12-5.png`. `ActionTiles`
et `ActionTile` reçoivent un `modifier` facultatif ; les autres écrans ne changent pas. Test reproduisant tes chiffres :
162 contre 140 px à 360 dp × 1,0 sans la correction, égales avec.

**4. « Positionnement » à 360 dp × 1,3 (« Bou… », « Expl… »)** : cette branche ne touche pas ce panneau. C'est déjà
ainsi dans le code de `main` ; je n'y touche pas.

**5. La carte « Ouvrir par défaut » ne revient pas après une recréation** : voulu. Elle est notée « proposée » dès
qu'elle paraît, une seule fois (question 24 B).

Pour la session qui tient le mode « Opération » : `OperationScreensTest` (« the rhythm of the positions… », ligne 250,
attente en temps réel) a échoué une fois pendant un `./gradlew check` complet ici, puis est passé seul et au lancement
suivant. Ce test n'est pas touché par cette branche ; il dépend du temps réel sous charge.

CI verte : run 49549671335 (`270d65b`, contrôle sur émulateur compris).

La question du § 30 reste ouverte (turquoise du thème clair, `img/q-contraste-turquoise.png`).

Code prêt pour l'essai : P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1, zoom dans une bande étroite, tuiles égales, trace de la feuille (270d65b)

## 34. Code, 2026-12-15 : causes trouvées par la trace, turquoise plus foncé (B)

Essai de `270d65b` (0.4.827) avec la trace par la session maître ; corrigé dans `1d9524a` (0.4.828), puis la réponse B
codée dans `e6ac4b6`.

**1. Point cadré 48 dp trop haut avec la carte « Ouvrir par défaut »** : cause, la carte ajoutait la poignée de 48 dp à
la hauteur de toute feuille, alors que la feuille sous la carte « Ouvrir par défaut » la dessine dans ce qu'elle mesure.
Chaque feuille donne maintenant sa hauteur entière, poignée comptée une fois. Test : le haut de la poignée est à
« écran − hauteur donnée à la carte », avec et sans la carte.

**2. Feuille basse ou cachée après une recréation, et 3. premier lien sans feuille** : même cause, lue dans ta trace.
Le contenu grandit pendant l'ouverture (709 puis 883 px). La garde lançait `expand()` dans un `LaunchedEffect` lié à la
hauteur : la hauteur suivante l'annulait, ce qui arrêtait l'animation à mi-chemin (feuille basse) ou avant son départ
(feuille cachée, `offset=2400`). `expand()` part maintenant de la portée de la composition, sans annulation. La garde
agit aussi quand la feuille s'arrête plus bas que sa pleine hauteur (`sheet.settled` avec `offset > expected`). Elle
laisse une feuille que l'utilisateur ferme. La croissance en deux temps ne se reproduit pas sous Robolectric : à revoir
sur l'émulateur avec la trace (gardée).

**Remarque, icônes des tuiles** : icône et nom alignés en haut dans les deux tuiles ; les icônes sont sur une ligne même
quand un seul nom tient sur deux lignes (test).

**Turquoise du thème clair, réponse B** (15/12/2026, « Sans réseau 26 ») : #107A76 en thème clair pour :

- les pastilles numérotées de la liste ;
- les marqueurs numérotés de la carte (redessinés quand le thème change) ;
- le lien du SMS de « Partager ma position » ;
- le lien de l'exemple de l'alerte par SMS (le même lien de SMS).

Le thème sombre ne change pas. La pastille du point unique et le reste du turquoise ne changent pas non plus.

Capture à côté de l'aperçu validé : `img/c-turquoise-b.png`. À gauche B de `q-contraste-turquoise.png`, à droite les
rendus de l'application en thème clair (`LightTurquoiseRenderTest` : liste, « Partager ma position », marqueurs). Le
#107A76 est relevé au pixel sur la pastille, le lien et le marqueur. La carte elle-même ne se rend pas sous Robolectric :
le marqueur est l'image que la carte reçoit.

CI verte : run 49640820557 (`e6ac4b6`, contrôle sur émulateur compris).

Code prêt pour l'essai : P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1, feuille à pleine hauteur sans annulation, hauteur donnée à la carte, turquoise plus foncé en thème clair (e6ac4b6)

## 35. Code, 2026-12-16 : point reçu hors des pastilles, lien de l'exemple d'alerte

Essai 18 de `e6ac4b6` (0.4.829) par la session maître. Conformes : les trois corrections de l'essai 16 et le turquoise
B. Corrigé dans `1dc05e6`.

**1. Point reçu sous les pastilles à 360 dp avec la carte « Ouvrir par défaut »** : cause, une bande de moins de 64 dp
entre les pastilles et la carte laissait les pastilles de côté. Le point prenait alors le milieu de tout le haut de la
carte, qui tombe sur elles. `MapShift.spot` choisit maintenant la place du point, dans cet ordre :

- au milieu de la bande entre les pastilles et la feuille, dès que 48 dp y tiennent (le halo du repère compris) :
  360 × 1,0, bande de 53 dp ;
- sinon à droite des pastilles, entre les barres du haut (barre d'état comprise) et la carte : 360 × 1,3, où la carte
  couvre la hauteur des pastilles ;
- sinon, si rien de cela ne tient, comme avant.

Le zoom ne change pas : l'échelle d'arrivée reste la même, seule la place du point change, donc pas d'aperçu. Le
deuxième cas suppose au moins 48 dp libres à droite des pastilles à 360 × 1,3 ; c'est à mesurer sur l'émulateur.
Pastilles masquées (« Afficher les coordonnées » éteint) : seules les barres du haut comptent. Tests : `MapShiftTest`.

**2. Lien de l'exemple d'alerte, thème clair** : #107875 au lieu de #107A76 (vert −2, bleu −1), le plus petit
changement qui passe. Il donne 4,55:1 sur le gris de l'encadré (#E8EFF2) et 5,30:1 sur blanc, à toute taille de
police. Le thème sombre ne change pas, ni les autres liens et pastilles (#107A76 sur blanc, 5,16:1). La différence ne
se voit pas à l'œil. Avant / après, rendus de l'application relevés au pixel : `img/c-lien-exemple-alerte.png`.

**Remarque (a), garde de la feuille** : l'écart de 64 px (411 dp) et 72 px (360 dp) est la barre de navigation (24 dp),
que la feuille garnit sous son contenu. La garde la compte maintenant (`bottom=` dans la ligne `sheet.settled`) : une
feuille arrêtée plus de 2 px trop bas est relevée. Elle ne relève qu'une fois par taille de contenu et de fenêtre, pour
ne jamais boucler si l'estimation était fausse. Attendu dans la trace : `offset` égal à `expected` à ±2 px.

**Remarque (b), liste recadrée sous les pastilles après un changement de thème** : après la recréation, le premier
cadrage partait avant que les pastilles soient posées, donc sans elles. La liste est maintenant recadrée quand le bas
des pastilles change. Leur largeur, qui varie quand la carte bouge, ne recadre pas.

CI verte : run 49679559364 (`1dc05e6`, contrôle sur émulateur compris).

Code prêt pour l'essai : P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1, point reçu hors des pastilles, lien de l'exemple d'alerte à 4,55:1 (1dc05e6)

## 36. Code, 2026-12-16 : arrêt du suivi au cadrage, test instable de la suite réunie

Deux points relevés par la version d'essai 0.4.1213 en réunissant `1dc05e6` (son rapport, § 5, points 21 et 23).
Corrigé dans `525b7adb`.

**1. Le cadrage d'une position reçue n'arrêtait plus le suivi** : retrait involontaire. En réécrivant le calcul du zoom
dans `bcab17a`, j'ai remplacé tout le corps de `fitBoundsBetween`, bloc d'arrêt du suivi (`dd4a05f`, § 32) compris ;
ni le commit ni le rapport ne le disaient. Le bloc revient, dans `stopFollowingForFrame`, appelé au début du cadrage. En
« Suivi » comme avec la boussole, la carte reste sur la position reçue et le bouton de position refait suivre ; la
documentation de la fonction est de nouveau juste. Test `FramingFollowTest` : rouge sans l'appel
(`FOLLOW expected:<FREE> but was:<FOLLOW>`), vert avec. Ce test change l'état de la carte hors de tout écran : sa
première version, qui l'écrivait directement, a laissé le répartiteur partagé bloqué et fait échouer `SearchScreenTest`
plus loin dans la suite. Il écrit maintenant dans `Snapshot.withMutableSnapshot`, comme la correction du point 2. La
suite complète de `:app` est passée deux fois de suite.

**2. « the sheet grown by the distance once open still shows its last row »** : la correction de la version d'essai
(`7a023ff`) est reprise telle quelle : la position est écrite dans `Snapshot.withMutableSnapshot`. Rien ne change dans
l'application.

CI verte : run 49700922846 (`525b7adb`, contrôle sur émulateur compris).

Code prêt pour l'essai : P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1, arrêt du suivi au cadrage rétabli, test de la feuille stable dans la suite réunie (525b7adb)

## 37. Code, 2026-12-16 : radio LoRa MeshCore, tout ce qui se code sans la radio

Changement de méthode demandé par l'utilisateur le 2026-12-16 : coder jusqu'au bout sans questions ; chaque question
ouverte prend ma recommandation, marquée « (choix par défaut) » dans la section suivante. Pour cette session : la radio
LoRa, sans le matériel. Commits `3f93039c`, `69f30cbc`, `2e2ac3a3`, `e0e33245`, `bde5f089`, `a8d144b3`, `6ddd8e6b` et
`fca4a978` ; décisions d'architecture ADR-202 et ADR-203.

**Dans `:core` (testé sur la JVM, sans radio)**

- `MeshCoreChannel` (P41.11.3) : canal « ToolMap », clé de 16 octets tirée de celle du groupe (HKDF-SHA256, étiquette
  `toolmap-meshcore-channel-v1`), premier emplacement libre (jamais l'emplacement 0, le canal public), même emplacement
  repris s'il porte déjà le canal du groupe.
- `RadioPlan` (P41.11.5) : temps d'antenne (formule de Semtech, préambule 32), égal au tableau du § 4.3 de la spec à
  2 % près ; file d'attente (une seule position, l'alerte devant) ; sans relais ou par les relais selon le type ;
  rythme (13 A).
- `MeshCoreSession` (P41.11.2, partie logicielle) : ouverture (`APP_START`, `DEVICE_QUERY`, heure), lecture des
  canaux, écriture du canal du groupe, trames en attente lues une à une, envoi une trame à la fois, délai de 8 s ;
  refuse un micrologiciel avant 1.15.0 ; dit quand toutes les places de canal sont prises. Testé avec une radio
  simulée.
- `MeshNode` (P41.11.4) : liaison radio à part : pas de PING, état « Par la radio » avec l'âge de la position,
  trame entendue repassée une fois aux autres liaisons (délai de 0 à 10 s, abandon si elle arrive d'abord par une
  liaison), interrupteur « Passer au serveur ce que la radio entend ».

**Dans l'application**

- `BleUartLink` : Bluetooth basse consommation, service UART Nordic, MTU 512, écritures une à une ; `LoRaRadio` :
  réglages de la radio (du téléphone, hors de la sauvegarde), reconnexion de 5 s à 2 min, appairage ; association
  par la liste d'Android filtrée sur « MeshCore-… » (sans autorisation de localisation), puis « Appareils à
  proximité ».
- Partage : la position part par la radio au rythme choisi ; « Envoyer par les relais » ; trames reçues données au
  groupe ; la radio est lâchée quand on quitte le groupe ; service de premier plan avec le type `connectedDevice`
  quand une radio est associée et l'autorisation donnée.
- Écrans, d'après les aperçus validés (rendus Robolectric à côté) :

| Aperçu validé | Rendu du code |
|---|---|
| `img/i1-1.png` | `img/c-radio-i1-1.png` |
| `img/i1-1b.png` | `img/c-radio-i1-1b.png` |
| `img/i1-2.png` (page sous la liste d'Android) | `img/c-radio-i1-2.png` |
| `img/i1-4.png` | `img/c-radio-i1-4.png` |
| `img/i1-5.png` (carte) | `img/c-radio-i1-5.png` |
| `img/i1-5-sombre.png` (carte) | `img/c-radio-i1-5-sombre.png` |

  Écarts : la page « Associer une radio » a un bouton « Chercher la radio » en bas, qui ouvre la liste d'Android (les
  aperçus montraient la liste déjà ouverte) ; ses trois étapes sont toutes numérotées (l'aperçu cochait la
  première). La carte « Radio LoRa reliée » met « Réglages » sous « Envoyer par les relais » sur un écran trop étroit
  pour les deux.

**Tests** : `MeshCoreChannelTest`, `RadioPlanTest`, `MeshCoreSessionTest`, `MeshNodeTest` (4 tests de la radio),
`ShareControllerTest` (rythme, par les relais, membre entendu, radio lâchée avec le groupe), `ShareServiceTypesTest`,
`RadioScreensRenderTest` (textes, boutons, rendus).

**En passant** : `MeasureViewModelTest` (« a line is kept as a route or as a track ») a échoué une fois dans la suite
complète. Cause : la route est dans la bibliothèque avant que l'enregistrement ferme l'outil, sur un autre fil ; le
test lisait l'état entre les deux. Il attend maintenant aussi la fermeture. L'application ne change pas.

**Pas vérifié** (pas de Bluetooth dans le conteneur ni sur l'émulateur) : tout ce qui touche une vraie radio
(association, code, canal écrit et retiré, trames échangées, relais, tenue écran éteint) ; c'est l'essai P41.11.2
avec deux T1000-E, puis le terrain (P41.11.7).

CI verte : run 49740587015 (`fca4a978`, contrôle sur émulateur compris : démarrage sans plantage ni ANR, moteur natif
aux commandes, écran du partage hors d'un groupe lu ; le contrôle n'ouvre pas les réglages du partage, où est la ligne de
la radio : à regarder à l'essai).

## 38. Pour l'utilisateur : ce qui a changé

Version d'essai 0.4.833 : APK de debug du run run 49740587015 (artefact `toolmap-debug-apk`), branche privée, rien de publié.

**Position reçue (P41.10)**

- Un lien `geo:`, un texte partagé vers ToolMap, un texte sélectionné (« ToolMap » dans le menu de la sélection) ou un
  lien `toolmap://p` ouvre la carte sur la position.
- « Recherche » lit une phrase entière (« Rdv au parking 45.0921, 6.0703 à 8h »).
- La fiche du point reçu : altitude, distance, « Y aller », « Enregistrer comme waypoint… » ; plusieurs positions :
  une liste numérotée et des points numérotés sur la carte ; aucune position : la fiche le dit.
- La carte se place sur la position reçue, même en « Suivi », et quitte le suivi ; le bouton de position refait
  suivre.
- Le point reçu n'est jamais caché par les pastilles du haut : il va entre les pastilles et la feuille, ou à droite
  des pastilles quand la bande est trop étroite (choix par défaut).

**Ma position par SMS (P41.9)**

- Boîte des coordonnées ▸ menu ▸ « Partager ma position » : SMS (lien seul, 1 SMS) ou « Autre application » ; les
  destinataires récents sont proposés.
- Le lien s'ouvre chez le destinataire, dans ToolMap s'il l'a, sinon sur une page qui donne la position.
- Partage : carte « Serveur injoignable » quand le serveur ne répond plus depuis quelques minutes.
- Réglages du partage ▸ « Sans réseau » ▸ « Alerte au groupe aussi par SMS » : l'alerte part aussi par SMS aux
  contacts cochés, avec une nouvelle position si l'on a bougé de plus de 100 m.
- L'exemple de SMS de ce réglage : lien en turquoise un peu plus foncé, lisible sur le gris (choix par défaut).

**Radio LoRa (P41.11)**

- Réglages du partage ▸ « Sans réseau » ▸ « Radio LoRa (MeshCore) » : sans radio, la ligne est ouverte et dit ce
  qu'il faut ; « Associer une radio » ouvre la page du code (123456) et « Chercher la radio » la liste d'Android.
- Une fois la radio associée, la ligne dit « T1000-E · connectée » (ou « non connectée ») et ouvre la page « Radio
  LoRa » : état et batterie, canal du groupe, radios entendues, « Toujours » ou « Sans serveur », toutes les 2, 5 ou
  10 min, temps d'antenne, « Passer au serveur ce que la radio entend », « Oublier cette radio ».
- Ma position part par la radio sans relais, toutes les 2 min par défaut si j'ai bougé de plus de 25 m, au moins
  toutes les 10 min.
- L'alerte au groupe et son annulation partent aussi par la radio, par les relais, une seule fois chacune (pas de
  répétition sur la radio, pour le temps d'antenne) (choix par défaut).
- Les messages courts du groupe partent aussi par la radio, sans relais (choix par défaut).
- Page du partage : carte « Radio LoRa reliée » (dernière position envoyée, membres entendus), « Envoyer par les
  relais » et « Réglages » ; sous-titre « Partage actif · par la radio » et « (vous) · Par la radio » quand seule la
  radio vous relie aux autres (choix par défaut : ni serveur joignable ni liaison directe ouverte).
- Un membre entendu par la radio a l'état « Par la radio » (pastille bleu-vert à antenne) et l'âge de sa position,
  jusqu'à sa position suivante, sans jamais passer à « Synchronisation perdue » (choix par défaut).
- « Passer au serveur ce que la radio entend » est allumé par défaut : ce que votre radio entend est repassé une fois
  au serveur (choix par défaut).
- La batterie de la radio est estimée de 3,3 V (0 %) à 4,2 V (100 %), relue toutes les 5 min (choix par défaut).
- Sans connexion, ToolMap réessaie après 5 s, puis 10, 20… jusqu'à 2 min entre deux essais (choix par défaut).
- La liste d'Android ne filtre que sur le nom « MeshCore-… », pas sur le service Bluetooth, pour ne manquer aucune
  radio (choix par défaut).
- Un membre jamais vu par le serveur ni par une liaison directe s'affiche « ? » tant qu'il n'est entendu que par la
  radio : son nom ne passe pas par la radio (limite connue).

**Pour essayer la radio, il faut**

- Deux radios Seeed SenseCAP T1000-E « for MeshCore » (≈ 40 $ HT chacune) ; surtout pas la version LoRaWAN (le
  micrologiciel MeshCore peut la rendre inutilisable). Une T1000-E Meshtastic se reprogramme.
- Sur chaque radio, le micrologiciel MeshCore « Companion Bluetooth », version 1.15 ou plus récente : par
  `https://flasher.meshcore.io` (Chrome ou Edge sur un ordinateur, ou Chrome sur Android), « Seeed Studio SenseCAP
  T1000-E », rôle « Companion Bluetooth », « Erase Flash » puis « Flash ».
- Le même réglage radio sur les deux : « EU/UK (Narrow) » en France et en Suisse (869,618 MHz, 62,5 kHz, SF 8), à
  régler une fois dans l'application MeshCore.
- Deux téléphones avec cette version, dans le même groupe de partage, Bluetooth allumé ; chaque radio associée à son
  téléphone (code 123456 quand Android le demande) ; l'autorisation « Appareils à proximité » donnée.
- La radio déconnectée de l'application MeshCore (elle ne parle qu'à une application à la fois).
- Pour l'essai « par les relais » : un relais MeshCore public proche (carte `https://map.meshcore.io`), s'il y en a
  un ; sinon l'essai se fait à portée directe.
- À regarder : la position de l'autre arrive en moins de 5 s à portée directe ; la page « Radio LoRa » dit
  « Connectée · batterie … · EU/UK (Narrow) » ; après « Oublier cette radio », l'application MeshCore ne montre plus le
  canal « ToolMap ».


## 39. Code, 2026-12-16 : les trois écarts de l'essai de 0.4.1214 (run 20)

Version 0.4.834, commits `10686e3a`, `f0673e2f`, `758cefd1` et `e685b9b6` ; CI 49753949383 verte (contrôle sur émulateur : « OK: ToolMap started, in front, no crash, no ANR », moteur natif aux commandes ; artefact `toolmap-debug-apk` 16980685298, APK de debug).

1. **C2-a, premier lien avec la carte « Ouvrir par défaut »** : la feuille était mesurée avant les pastilles ; la carte cadrait alors avec une droite des pastilles à 0 et ne recadrait plus. Elle recadre maintenant une fois quand cette droite (ou le bas des barres) devient connue, jamais pour un pixel de plus (`FrameReceived`). Test `FrameReceivedTest` : rouge avec l'ancien code (un seul cadrage, droite à 0), vert ensuite.
2. **Garde de la feuille (`sheet.settled`)** : avec la carte, le contenu porte déjà la barre de navigation ; la position attendue la retirait une seconde fois (+63 px à 411 dp, +72 px à 360 dp). `expectedSheetTop` ne la retire plus dans ce cas. Test `ExpectedSheetTopTest` : rouge avant (1237 au lieu de 1300), vert ensuite. Sans la carte, rien ne change.
3. **Police 2,0, « waypoint » coupé** : les deux tuiles de la feuille vont jusqu'à trois lignes, et la feuille défile quand l'écran est trop court pour elle (choix par défaut : rien n'est serré, aucun mot coupé). Test `ReceivedSheetHeightTest` « aucun mot coupé à la police 2,0 » (aucune ligne qui déborde, chaque ligne coupée à une espace) : rouge avant, vert ensuite.

Pour l'utilisateur : au premier lien avec « Ouvrir par défaut », le point arrive à droite des pastilles ; à très grande police, la feuille « Position reçue » se fait défiler du doigt quand elle dépasse l'écran.

Code prêt pour l'essai : P41.10.1 à P41.10.5, P41.9.1 à P41.9.5, P41.11.1 à P41.11.6 (sans radio réelle), et les trois écarts de l'essai de 0.4.1214 corrigés (e685b9b6)

## État à l'arrêt (16/12/2026)

Arrêt demandé par l'utilisateur le 16/12/2026 (passage à une seule session). Aucun travail en cours au moment de l'arrêt : tout est commité et poussé sur `claude/sleepy-edison-ss1iyy` (`.conception-privee` gardé, ADR-124 ; aucune release).

**Fini et vérifié** (tests unitaires, `./gradlew check assembleDebug`, CI verte avec contrôle sur émulateur)
- P41.10.1 à P41.10.3 : lecture des positions (`PositionExtractor`, `MapLinks`, corpus `fixtures/positions/`, ADR-200).
- P41.9.1 : texte du SMS (`SmsText`, ADR-201).
- P41.11.1 : `MeshCoreCodec`.
- Les trois écarts de l'essai de 0.4.1214 (§ 39) : cadrage au premier lien avec la carte, garde de la feuille, aucun mot coupé à la police 2,0.

**Codé, essayé sur émulateur par la session maître, pas encore déclaré ✅**
- P41.10.4 (portes d'entrée `geo:`, SEND, PROCESS_TEXT, `toolmap://p`, page ; `tools/emulator/received-intents.sh`) et P41.10.5 (fiche, liste, aucune position, carte « Ouvrir par défaut ») : il reste le nouvel essai des corrections du § 39 (premier lien avec la carte à 360 dp ×1,3, police 2,0), puis les captures à côté des aperçus validés.
- P41.9.2 à P41.9.5 : page `pages/p.html` (workflow `pages.yml`), « Partager ma position », carte « Serveur injoignable », alerte aussi par SMS aux contacts choisis.

**Codé sans matériel, jamais essayé avec une vraie radio**
- P41.11.2 à P41.11.6 (§ 37, ADR-202, ADR-203) : `MeshCoreChannel`, `RadioPlan`, `MeshCoreSession`, liaison radio de `MeshNode`, `BleUartLink`, `LoRaRadio`, `RadioAssociation` (CompanionDeviceManager), `ShareController` (rythme, « Envoyer par les relais »), écrans `RadioScreens.kt`.

**Reste à faire**
- Essai avec deux vraies radios MeshCore (deux T1000-E, micrologiciel compagnon BLE ≥ 1.15.0) et deux téléphones : association, canal « ToolMap », positions dans les deux sens, reconnexion, « Envoyer par les relais » (P41.11.2 à P41.11.6), puis le terrain (P41.11.7).
- P41.11.8 : inscrire le type de données chez MeshCore (aujourd'hui 0xFF54, celui du développement).
- P41.9.5 : essai de l'envoi par le modem de l'émulateur (`adb emu sms`/`gsm`), sans aucun SMS réel.
- Un membre entendu seulement par la radio, jamais vu par une autre liaison, n'a pas de nom (« ? ») : à décider.

**Bloqué**
- Essai radio : pas de Bluetooth dans le conteneur cloud ni sur l'émulateur ; il faut le matériel et l'utilisateur.
- GitHub Pages pour `pages/p.html` : à activer par l'utilisateur dans les réglages du dépôt.

**Dernier commit de code et sa CI** : `e685b9b6` (0.4.834), CI 49753949383 verte (« OK: ToolMap started, in front, no crash, no ANR », moteur natif aux commandes) ; APK de debug en artefact `toolmap-debug-apk` 16980685298. Rapport : `7a917cff` puis ce commit, `[skip ci]`.

**Pièges pour reprendre**
- Lancer `./gradlew spotlessApply` seul avant `./gradlew check assembleDebug`, puis `CI=true ./gradlew help` (empreinte de version).
- Tests Robolectric : `@Config(sdk = [35], application = Application::class)` ; changer l'état des tests dans `Snapshot.withMutableSnapshot`.
- La feuille avec la carte « Ouvrir par défaut » met les insets dans son contenu (`insetsInside = true`) : ne pas les retirer une seconde fois.
- `FrameReceived` ne recadre que quand la droite des pastilles / le bas des barres deviennent connus (`> 0`), pas à chaque pixel : la boîte des coordonnées s'élargit quand la carte bouge.
- `MeasureViewModelTest` : attendre la fermeture de l'outil (course corrigée), à ne pas réintroduire.
- Lint : sur API 33+, `writeCharacteristic` / `writeDescriptor` renvoient un `BluetoothStatusCodes`.
- Les messages vers la session maître échouaient (HTTP 401) : le rapport sert de passation.
- Plages réservées à cette session : versions 0.4.800 à 0.4.899, ADR-200 à 209 (ADR-200 à 203 utilisés).
