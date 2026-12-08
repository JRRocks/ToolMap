# Rapport — conception « Sans réseau » : position reçue, position par SMS, radios LoRa (P41.9 à P41.11)

Session cloud `p41-sans-reseau`, 2026-12-08. Consigne : `docs/BRIEF-p41-sans-reseau.md` (branche
`conception/groupes-hierarchiques`) ; règles : `docs/plan-propositions-2026-12.md` §§ 2 et 3.5. Branche de travail :
`claude/nifty-fermi-ho7om1`, partie de `main` et avancée sur `origin/conception/groupes-hierarchiques` (avance rapide
réussie) ; marqueur `.conception-privee` gardé.

À lire avec : `questions.md` (15 questions), `index.html` et `img/` (aperçus), `docs/specs/sans-reseau.md` (spec).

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
   rythme de la radio (`tools/sans-reseau/temps-antenne.py`), rendus de l'état actuel (§ 4).
4. **Dessiné** 14 bandes d'aperçus (`index.html`) : 6 rendus de l'écran actuel par des tests Robolectric,
   1 reconstitution de l'écran actuel d'après le code (« Réglages du partage », qui n'a pas de test de rendu), 23 écrans
   proposés, dont des variantes pour l'écran du point reçu et pour le SMS reçu. PNG à 360 × 760 dp (720 × 1520 px), faits
   par `tools/sans-reseau/apercus.cjs` (Playwright et le Chromium du conteneur) : **le Master n'a pas d'image à faire**.
5. **Écrit** la spec `docs/specs/sans-reseau.md`, `questions.md` et ce rapport.

Rien d'autre n'a changé : ni code de l'application (le seul fichier sous `app/` est un test, hors de l'empreinte de
version), ni journal, plan, décisions, `version.properties` ou fichiers Gradle.

## 2. Fichiers livrés

| Fichier | Contenu |
|---|---|
| `docs/specs/sans-reseau.md` | la spec : A4 (§ 2), N12 (§ 3), I1 (§ 4), liaisons lentes de `MeshNode` (§ 5), découpage (§ 6), vérifications sur téléphone (§ 7), décisions proposées (§ 8), sources (§ 9) |
| `docs/previews/p41-sans-reseau/index.html` | les aperçus et leurs explications |
| `docs/previews/p41-sans-reseau/img/` | 30 PNG : `actuel-*` (6 rendus du code actuel), `n12-6a` (reconstitution de l'actuel), `a4-*`, `n12-*`, `i1-*` (proposés) |
| `docs/previews/p41-sans-reseau/carte.svg` | fond de carte inventé des aperçus (copie de celui de `docs/previews/partager-app/`) |
| `docs/previews/p41-sans-reseau/questions.md` | 15 questions, choix en lettres, recommandation en premier, images à regarder |
| `docs/previews/p41-sans-reseau/rapport.md` | ce rapport |
| `tools/sans-reseau/longueurs.py` | longueur des SMS proposés, taille des trames scellées, coût d'une sortie |
| `tools/sans-reseau/temps-antenne.py` | temps d'antenne LoRa et rythme possible d'un groupe de radios |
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
3 chiffres ; un SMS = 160 unités) :

| Forme | Unités | SMS |
|---|---|---|
| A, page ToolMap | 122 / 132 | 1 / 1 |
| **A′, page avec altitude, précision et heure** (recommandée) | 140 / 152 | 1 / 1 |
| B, lien `geo:` | 90 / 100 | 1 / 1 |
| C, lien OpenStreetMap | 151 / 165 | 1 / 2 |
| D, texte seul | 90 / 96 | 1 / 1 |
| E, lien `toolmap://` | 101 / 111 | 1 / 1 |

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
- CI de la branche : chaque push lance « CI », qui annule le run du push précédent ; le run du dernier push était en
  cours quand je me suis arrêté. Aucune release possible : `.conception-privee` est à la racine.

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
- Pas d'émulateur dans une session cloud ; aucun code de l'application n'a changé, donc rien à y essayer.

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

Repris de la spec (§ 6).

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
| P41.9.1 | `SmsText` (`:core`) : table GSM 03.38, compte des unités et des SMS, message de la version simple (formes A′, A, D) | longueurs identiques à `tools/sans-reseau/longueurs.py` sur ses cas ; aucun caractère hors table dans un message produit (test sur des positions tirées au hasard) |
| P41.9.2 | Pages `p` et `g` (GitHub Pages), liens `toolmap://p` et `toolmap://g` | test Playwright de la page : fragment lu, aucune requête ne contient la position (journal réseau), boutons `geo:` et `intent://` justes ; émulateur : `am start -d "toolmap://p?ll=45.0921,6.0703"` ouvre le point |
| P41.9.3 | Version simple : ligne de « Positionnement », écran « Ma position par SMS », sélecteur de contacts, destinataires récents | émulateur : « Ouvrir l'application SMS » ouvre la messagerie avec le texte (capture) ; aucune autorisation demandée ; rendus conformes aux aperçus |
| P41.9.4 | Numéro de téléphone du membre, facultatif, scellé (`PHONE`) | tests de `MeshNode` : le numéro arrive aux membres, pas au serveur en clair ; une version sans `PHONE` ignore la trame |
| P41.9.5 | Liaisons lentes dans `MeshNode` (spec § 5) : profils, pas de PING, file, relais lent → serveur une fois, `via` | tests JVM : une position venue d'une liaison lente met à jour le membre (`via`) ; aucun PING envoyé ; repassée une seule fois au serveur ; jamais relayée vers le SMS |
| P41.9.6 | Liaison SMS et secours automatique : trame en `…/g#`, envoi par `SmsManager` dans `ShareService`, déclenchement, rythme, plafonds, bandeau, notification | tests JVM du déclenchement et du rythme (horloge simulée) ; émulateur : un SMS envoyé au numéro de l'émulateur lui-même revient et met à jour le membre |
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

Reprises de la spec (§ 8) ; le Master les numérote.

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

- Réponses attendues : questions 1 à 15. Certaines demandent un geste de l'utilisateur : activer GitHub Pages sur le
  dépôt (question 5 ; en B, créer aussi le dépôt `JRRocks/jrrocks.github.io`), acheter deux radios (question 12),
  demander un avis juridique (question 11).
- Décisions 1 à 7 (§ 7) à numéroter dans `docs/DECISIONS.md`, découpage (§ 6) à reporter dans `docs/PLAN.md`, une fois
  les réponses connues ; je mettrai la spec et les aperçus à jour selon les réponses.
- Rien de privé : les positions, noms et numéros des aperçus et des exemples sont inventés.
- `docs/BRIEF-p41-sans-reseau.md` est à supprimer à la fin de la conception P41 (il le dit).

Conception prête, en attente des choix
