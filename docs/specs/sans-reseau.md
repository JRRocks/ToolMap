# Sans réseau : position reçue, position par SMS, radios LoRa (P41.9 à P41.11)

> Conception du 2026-12-08 (session cloud `p41-sans-reseau`), corrigée le même jour après l'essai sur émulateur de la
> session principale, **en attente des choix de l'utilisateur** : `docs/previews/p41-sans-reseau/questions.md`
> (17 questions). Aucun code de l'application n'est écrit. Aperçus : `docs/previews/p41-sans-reseau/index.html` (PNG
> dans `img/`, faits sur les captures de l'émulateur, `docs/previews/p41-captures/`). Mesures :
> `tools/sans-reseau/longueurs.py` (SMS) et `tools/sans-reseau/temps-antenne.py` (radio).
> Rapport de la session : `docs/previews/p41-sans-reseau/rapport.md` (corrections après l'essai : § 10).

## 0. En bref

| Proposition | Ce que fait ToolMap | Autorisation | Effort |
|---|---|---|---|
| **A4** (P41.10) | Une position reçue (SMS, message, lien de carte, texte) s'ouvre dans ToolMap : « Partager », « Ouvrir avec » un lien `geo:`, menu d'un texte sélectionné, et « Recherche » qui lit une phrase. Fiche du point reçu : « Aller vers ce point », « Enregistrer comme waypoint ». | aucune | petit |
| **N12 simple** (P41.9) | « Ma position par SMS » : ToolMap écrit le message (heure, coordonnées, altitude, précision, lien), l'application SMS du téléphone l'envoie. | aucune | petit |
| **N12 automatique** (P41.9) | « Secours par SMS » d'un groupe : quand le serveur ne répond plus, ToolMap envoie lui-même la position, **chiffrée avec la clé du groupe**, aux membres qui ont donné leur numéro ; à la réception, la position du membre se met à jour. | SMS (bloquée par défaut depuis Android 15 pour un APK installé à la main) | moyen |
| **I1** (P41.11) | Une petite radio LoRa Meshtastic, reliée en Bluetooth, porte les positions du groupe à quelques kilomètres sans aucun réseau. | Bluetooth (« Appareils à proximité ») | gros |

Les deux transports nouveaux (SMS automatique, radio) entrent dans le protocole du partage comme des **liaisons lentes** de
`MeshNode` (§ 5) : mêmes trames scellées que le serveur et le mode direct, sans PING, avec un débit et des types de messages
limités.

## 1. Ce qui existe déjà (code lu le 2026-12-08)

- **Lecture de coordonnées** : `CoordinateParser.parse(text)` (`:core`, `fr.toolmap.core.geo`) lit les degrés décimaux, degrés-minutes et
  degrés-minutes-secondes, avec N/S/E/O ou W et la virgule décimale française ; `GridReference.parse` lit UTM, MGRS et
  Lambert 93 (`L93 E … N …`). Les deux exigent que **tout le texte** soit une coordonnée : une phrase qui en contient une
  échoue (`Reason.SYNTAX`). « Recherche » avec une phrase collée : `img/actuel-recherche-phrase.png` (capture
  retouchée ; le résultat, rien sur le téléphone, est celui que vérifie `ReceivedTextRenderTest`).
- **Recherche** (P29.10 ; onglet Traces ▸ champ « Lieu, trace ou waypoint ») : `CoordinateQuery.resolve(query)` place
  la position tapée en tête de « Sur mon téléphone » (« Position · à 112,0 km ») ; son ⋮ propose Voir sur la carte,
  Aller vers, Enregistrer comme waypoint (`SearchScreen`, `SearchViewModel`). « Enregistrer comme waypoint » enregistre
  **tout de suite** (`SearchViewModel.saveAsWaypoint`) : nom du résultat (« Sans nom » pour des coordonnées), sans
  altitude, message « Waypoint enregistré. » (`img/actuel-recherche-coordonnees.png` ; question 16).
- **« Waypoint ici »** (P29.4 ; onglet Traces) : enregistre **tout de suite** un waypoint au centre de la carte, nommé
  « Waypoint N » (`WaypointNames.nextNumber`), avec l'altitude du relief, puis le message « « Waypoint 1 » enregistré ·
  1843 m » (`waypoint_quick_saved`) avec « Modifier », qui ouvre la fenêtre du waypoint (`MapScreen`,
  `MenuAction.WAYPOINT` ; capture `p41-captures/waypoint-ici-message.jpg`). C'est déjà la façon B de la question 16 ;
  la façon A ne le change pas.
- **Fiche d'un waypoint** (`TappedItemSheet`) : sous-titre altitude d'abord, puis la position dans le format choisi
  (« 3842 m · 45.87861, 6.88750 », `p41-captures/waypoint-fiche-sombre.jpg`).
- **Coordonnées partagées en texte** (`img/actuel-pastille-coordonnees.png`, `img/actuel-menu-point-central.png`) : la
  boîte des coordonnées (en haut à gauche de la carte) a un menu « Copier les coordonnées », « Partager cette position »
  et « Format suivant » (« DD ▸ DM ») (`MapInfoBoxes`, `MapScreen`) ; « Partager cette position » envoie le texte
  « 45.95600, 6.81020 » dans le format de position choisi, sans altitude ni lien. Le menu du point central a de même
  Copier, Partager (`CenterQuickMenu.shareText`) et Ouvrir avec.
- **Liens sortants** : `PointLinks.geo(lat, lon)` (`geo:lat,lon?q=lat,lon`) et Waze (ADR-044).
- **Unités** : Réglages ▸ Unités : « Format de position » (degrés décimaux, degrés et minutes décimales, degrés minutes
  secondes, UTM, MGRS, Lambert 93 ; `CoordinateFormat`), « Format de position secondaire », « Unité de distance »
  (métrique, impériale), surface, cap, pente, pression, nord. Les fiches (distance, cap) les suivent.
- **Thème** : Réglages ▸ Affichage ▸ « Thème » (Celui du système, Clair, Sombre) ; couleurs de nuit dans `Theme.kt`, orange des
  cartes d'alerte du partage dans `ShareAlerts.kt` (`img/actuel-positionnement-sombre.png`).
- **Partage quand le serveur ne répond plus** (`img/actuel-partage-groupe.png`, `img/actuel-carte-partage.png`) :
  « Serveur injoignable (réseau coupé ?) » en rouge à côté de « Membres » (`share_server_unreachable`), membres
  « Synchronisation perdue », pastille de la carte « Partage actif · 0 connecté(s) » (`share_hud_sharing` ; orange
  seulement à cause d'une autre alerte, ici la batterie), notification « Position partagée · 0 membre connecté »
  (`background_sharing`). Aucune carte d'alerte ne parle du serveur.
- **Liens entrants** (`AndroidManifest.xml`) : `toolmap://pair`, `toolmap://join`, `toolmap://operation`, et les fichiers
  `.aqx`, `.toolmap`, `.gpx`, `.kml`, `.kmz`, `.geojson` (VIEW et SEND). **Ni `geo:`, ni texte partagé, ni
  `PROCESS_TEXT`.** `MainActivity` est `singleTask` ; `handleIntent` ignore une intention rejouée depuis l'historique
  (`IncomingIntent.isReplay`).
- **Altitude du relief** : `TerrainElevation.at(…)` (`:data`, tuiles Terrarium hors ligne), déjà utilisée par la fenêtre
  « Nouveau waypoint » (« 1824 m · relief » à 45.09210, 6.07030, `img/actuel-nouveau-waypoint.png`, capture
  `alpe-nouveau-waypoint-clavier.jpg` ; le menu du point central l'écrit de même, `alpe-menu-point-central.jpg`).
- **Partage de position** (`docs/specs/p2p-sharing.md`) : trames `type(1)|ttl(1)|nonce(12)|AES-256-GCM(charge)|tag(16)`,
  clé dérivée par HKDF-SHA256 de la clé du groupe ; une position (`POS`) fait **63 octets** scellée. `MeshNode` parle à
  des `MeshLink` (`send`, `close`, `isBroadcastMedium`) ; `relay()` repasse une trame reçue à tous les voisins **sauf aux
  liaisons « diffusion »** (la salle du serveur), parce que l'auteur y a déjà parlé à tout le monde. PING toutes les 15 s,
  membre perdu après 45 s. `ServerState` : `NONE`, `CONNECTING`, `ONLINE`, `UNREACHABLE`, `REFUSED`. Le partage tourne dans
  le service de premier plan `ShareService`.
- **Cible Android** : `targetSdk = 36` (`gradle/libs.versions.toml`).

## 2. A4 — une position reçue s'ouvre dans ToolMap (P41.10)

### 2.1 Les portes d'entrée (question 2)

| Porte | Déclaration | D'où | Aperçu |
|---|---|---|---|
| Partager un texte | `ACTION_SEND`, `text/plain`, libellé « Voir la position » | toute application : message (appui long ▸ Partager), navigateur (lien d'une carte), notes… | `img/a4-2a.png` |
| Ouvrir avec | `ACTION_VIEW`, schéma `geo`, catégories `DEFAULT` et `BROWSABLE` | agenda, sites, autres applications de cartes, page ToolMap (§ 3.3) | `img/a4-2b.png` |
| Texte sélectionné | `ACTION_PROCESS_TEXT`, `text/plain`, libellé « Voir dans ToolMap » (Android 6+) | applications qui laissent sélectionner un morceau de texte | `img/a4-2c.png` |
| Recherche | aucune : `CoordinateQuery` passe par l'analyse du § 2.2 | coller dans « Recherche » | `img/a4-2d.png` |
| Page ToolMap | `toolmap://p?ll=…` (bouton de la page), et `https://jrrocks.github.io/ToolMap/p` si le lien est approuvé (§ 3.3) | SMS de la version simple | `img/n12-4.png` |

- Les applications de messages **ne rendent pas cliquables** les liens `geo:` ni les schémas maison (`toolmap://`) : seul
  `https://` l'est (rapport de recherche, § 9). D'où « Partager » comme porte principale pour un SMS reçu.
- `PROCESS_TEXT` arrive dans une petite activité relais (exportée, sans écran) qui passe le texte à `MainActivity` et se
  ferme : l'application d'origine attend un résultat, elle n'en reçoit pas (texte inchangé). Toutes les applications de
  messages ne permettent pas de sélectionner un morceau de bulle (Google Messages sélectionne le message entier).
- **Pas** de lecture automatique du presse-papiers (Android 12+ l'affiche par un message, et ce serait lire sans qu'on le
  demande) ; pas d'autorisation SMS pour A4.
- Le texte reçu vient de l'extérieur : longueur limitée (10 000 caractères analysés, le reste ignoré et signalé), analyse
  hors du fil principal, aucune requête réseau, échecs par `Problems.expected("intent.position", e)` (aucune erreur
  silencieuse, ADR-116). Une intention rejouée depuis l'historique reste ignorée (`isReplay`).

### 2.2 L'analyse du texte (`PositionExtractor`, `:core`)

Entrée : un texte. Sortie : la liste ordonnée des positions trouvées, chacune avec sa latitude et sa longitude (WGS 84),
son altitude si le texte la donne, sa forme (degrés décimaux, DMS, UTM, lien Google Maps…), l'emplacement dans le texte
et une étiquette (le mot qui la précède ou le nom porté par le lien). Plus un éventuel « lien raccourci » ou une adresse
`geo:0,0?q=…` sans coordonnées, pour proposer la suite.

1. **Les liens d'abord** (les plus sûrs), décodés sans réseau :
   - `geo:lat,lon[,alt][;u=…]` (RFC 5870), `geo:lat,lon?z=…`, `geo:0,0?q=lat,lon(étiquette)` ; `geo:0,0?q=adresse` donne une
     adresse à chercher (« Chercher ce lieu ») ;
   - Google Maps : `q=`, `ll=`, `query=`, `destination=`, `@lat,lon,z`, et `!3dLAT!4dLON` (l'épingle, préférée à `@`,
     qui est le centre de la vue) ; les liens raccourcis `maps.app.goo.gl/…` et `goo.gl/maps/…` ne portent pas la
     position (« Lien raccourci », il faut Internet pour l'ouvrir, `img/a4-4b.png`) ;
   - Apple Plans : `ll=`, `coordinate=`, `sll=` ; `maps.apple/p/…` est un lien raccourci ;
   - OpenStreetMap : `mlat`/`mlon`, puis `#map=z/lat/lon` ; liens courts `osm.org/go/<code>` décodés hors ligne
     (algorithme du wiki OpenStreetMap, § 9) ;
   - OsmAnd : `osmand.net/go?lat=…&lon=…`, `osmand.net/map?pin=lat,lon` ;
   - Organic Maps et MAPS.ME : `omaps.app/<code>`, `ge0.me/<code>`, code « ge0 » décodé hors ligne (format publié, § 9 ;
     code écrit à neuf, sans dépendance) ;
   - Waze : `ll=lat,lon` (aussi `%2C`) ;
   - page ToolMap : `…/ToolMap/p#lat,lon[,alt[,précision[,heure Unix]]]` (§ 3.2, forme A).
2. **Puis les coordonnées écrites**, dans le texte dont les liens ont été blanchis (les positions dans le texte restent
   justes) : des expressions régulières **trouvent des candidats** (paire décimale, DMS ou DDM avec °, ', ", ′, ″ et
   lettres d'hémisphère, UTM `31T 452482 5011717`, MGRS `31T DQ 52482 11717`, Lambert 93 précédé de « L93 » ou
   « Lambert 93 », paires étiquetées « lat … lon … »), puis **les analyseurs existants les valident**
   (`CoordinateParser.parse`, `GridReference.parse`) : une seule logique de lecture dans l'application.
3. **Pas de faux positifs** : une paire de nombres décimaux sans « ° », sans lettre d'hémisphère et sans étiquette doit
   avoir **au moins 4 décimales** de chaque côté (≈ 10 m) ; un nombre collé à d'autres chiffres, points ou barres (date
   `08.12.2026`, version `2.4.1`, adresse IP) ne compte pas ; latitude ≤ 90, longitude ≤ 180, (0, 0) refusé. Ainsi
   « 14.30 », « 12,50 € », un numéro de téléphone (« 06 •• •• •• 78 ») ou « 1.5, 2.5 » ne donnent rien. Les expressions régulières sont écrites
   sans répétitions imbriquées (durée linéaire) et échappent toutes les accolades (`RegexPortabilityTest`).
4. **Étiquette** : jusqu'à trois mots juste avant la position, en s'arrêtant à un petit mot (« au », « le », « à ») ou
   à une ponctuation : « Rdv au parking 45.0921, 6.0703 » donne « parking » (`img/a4-2d.png`, `img/a4-3c.png`) ; le
   texte de `img/a4-4a.png` donne « Parking », « télésiège » et « lac » ; pour un lien, son nom (`(Parking)`, `q=`).
5. **Doublons** : deux résultats à moins de 2 m (le texte et le lien d'un même SMS) n'en font qu'un.
6. **Altitude** : celle du texte (`geo:` à trois nombres, page ToolMap), sinon le relief hors ligne (`TerrainElevation`).
   Celle du relief s'écrit « 1824 m · relief », sans parenthèses, comme dans « Nouveau waypoint » (fenêtres B et C,
   `img/a4-3b.png`, `img/a4-3c.png`). La fiche (§ 2.3, `img/a4-3a.png`, `img/n12-5.png`) n'ajoute pas « relief » :
   « 1824 m · 45.09210, 6.07030 », comme la fiche d'un waypoint.
7. Au plus 20 positions par texte.

### 2.3 Les écrans

- **Une position** : la carte s'ouvre centrée sur le point, avec un **repère provisoire** ; rien n'est enregistré sans
  demande. Trois variantes (question 1) : A, une fiche en bas de la carte comme celle d'un waypoint (`img/a4-3a.png`,
  recommandée) ; B, une fenêtre (`img/a4-3b.png`) ; C, la fenêtre « Nouveau waypoint » remplie (`img/a4-3c.png`).
  Fiche A : icône, « Position reçue » (ou l'étiquette), sous-titre altitude puis coordonnées dans le format choisi
  (« 1824 m · 45.09210, 6.07030 », comme la fiche d'un waypoint ; l'altitude vient du texte ou du relief, sans le mot
  « relief »), extrait du
  texte, distance et cap depuis ma position (« 112,0 km », « cap 211° SW », dans les unités de Réglages ▸ Unités,
  comme la fiche d'un waypoint), « Aller vers ce point » (le même guidage que pour un waypoint), « Enregistrer comme
  waypoint » (ouvre « Nouveau waypoint » rempli : nom tiré du texte, altitude, le texte en description), « Copier les
  coordonnées » ; ⋮ : Partager, Ouvrir avec une autre application (`PointLinks.geo`). Glisser la fiche vers le bas
  retire le repère. Le repère provisoire est un disque sarcelle cerclé de blanc avec un halo clair (pas encore un
  waypoint).
- **Plusieurs positions** : liste numérotée comme les repères de la carte ; un appui ouvre la fiche du point ; « Tout
  enregistrer » crée un waypoint par position, nommé par son étiquette (`img/a4-4a.png`, question 3).
- **Aucune position** : « Aucune position dans ce texte », « Chercher « <mots> » » (ici « Chercher « Pic Blanc » »)
  ouvre « Recherche » avec les mots du texte (rien ne part en ligne avant « Valider ») ; un lien raccourci propose
  « Ouvrir le lien » dans le navigateur (`img/a4-4b.png`).
- **Recherche** : la position trouvée dans une phrase apparaît sous « Sur mon téléphone », sous-titre « Dans le texte :
  parking · à 112,0 km » (`img/a4-2d.png`). Son ⋮ garde ses trois actions ; « Enregistrer comme waypoint… » ouvre
  « Nouveau waypoint » rempli, comme la fiche (question 16, A), au lieu d'enregistrer tout de suite un « Sans nom » sans
  altitude. Les points de suspension disent qu'une fenêtre s'ouvre, comme « Créer un waypoint… » dans l'application ;
  le menu s'élargit d'autant (≈ 10 dp).
- **Thème sombre** : la fiche prend les couleurs de nuit de `Theme.kt` (`img/n12-5-sombre.png`) ; la carte ne change
  pas.

### 2.4 Tests

- `:core` : un corpus de textes positifs (formats du § 2.2, liens de chaque application, SMS réalistes) et négatifs
  (heures, prix, dates, numéros, versions, adresses IP, textes sans chiffres), dans `fixtures/positions/` ; chaque
  position attendue à 10⁻⁶ ° près, aucun faux positif ; un texte de 10 000 caractères analysé en moins de 50 ms sur la
  JVM.
- Rendus Robolectric des écrans (fiche, liste, aucune position), comparés aux aperçus validés.
- Émulateur (`smoke.sh` ou essai à la main) : `adb shell am start -a android.intent.action.VIEW -d "geo:45.0921,6.0703"`,
  `adb shell am start -a android.intent.action.SEND -t text/plain --es android.intent.extra.TEXT "Rdv au parking 45.0921, 6.0703 à 8h"`,
  et `PROCESS_TEXT` de même : la carte s'ouvre sur le point ; une intention rejouée ne rouvre rien.

## 3. N12 — ma position par SMS (P41.9)

### 3.1 Pourquoi le SMS, et ses limites

- En bord de couverture, un SMS (quelques dizaines d'octets, gardé et réessayé par l'opérateur) passe souvent quand une
  connexion de données échoue. La carte de l'ARCEP a pour la voix et les SMS un niveau « couverture limitée » (« appels et
  SMS à l'extérieur dans la plupart des cas ») que les cartes de données n'ont pas. **Aucune mesure publiée** ne compare
  SMS et données en limite de couverture : c'est à vérifier sur le terrain (§ 7).
- Fin de la 2G en France : Orange depuis le 20 octobre 2026, SFR du 16 novembre au 15 décembre 2026, Bouygues du 1er au
  15 décembre 2026. La 3G suit (Orange 2028, SFR fin 2028, Bouygues fin 2029). En 4G, le SMS passe par l'IMS : un
  téléphone **sans VoLTE** n'envoie plus de SMS en 4G seule. En Suisse, la 2G et la 3G de Swisscom et Sunrise sont
  éteintes : un téléphone français y a besoin de la VoLTE en itinérance.
- Coût : souvent compris dans les forfaits en France ; à l'étranger, de quelques centimes à plus d'un euro le SMS selon
  l'opérateur (en Suisse : compris chez certains, 0,66 € à 1,58 € annoncés chez d'autres, sources discordantes).
- Jeu de caractères : un SMS de 160 caractères GSM 7 bits (153 par morceau d'un SMS long), ou de 70 en Unicode (67) dès
  qu'**un** caractère sort de la table GSM 03.38. « à », « é », « è », « ù », « - », « _ », « . », « : », « / », « # »,
  « ' » y sont ; « ~ » compte double ; **« ° », « ’ », « · », « ê », « ± » n'y sont pas**, « ç » est ambigu : le message
  de ToolMap n'en contient aucun.

### 3.2 Version simple (aucune autorisation)

- **Où** (question 6) : une ligne « Ma position par SMS » (« Quand les données ne passent plus ») dans le panneau
  « Positionnement », sous « Partage de position » ; le panneau monte d'une ligne (`img/n12-1.png`). Dans un groupe dont
  le serveur ne répond plus, la carte « Serveur injoignable » du partage (nouvelle, § 3.4) propose aussi « Envoyer ma
  position par SMS » (`img/n12-7a.png`). Variantes : « Partager cette position » (boîte des coordonnées) et « Partager »
  (point central) envoient le message complet (coordonnées, altitude, lien) au lieu des coordonnées seules, l'application
  SMS se choisissant dans le partage d'Android (`img/n12-1b.png`), en plus de la ligne (B) ou à sa place (C).
- **Écran** (`img/n12-2.png`) : la position du moment (« 45.09210, 6.07030 », « ± 5 m · alt. 1824 m · GPS + baromètre ·
  il y a 20 s ») ; le message tel qu'il partira, avec « 140 caractères · 1 SMS » et « Lien ToolMap ▾ » (forme du lien,
  question 4) ; les destinataires déjà utilisés (nom, numéro masqué « 06 •• •• •• 78 », gardés sur ce téléphone
  seulement, oubliables par appui long) et « Choisir dans les contacts » ; « Ouvrir l'application SMS » ; le rappel du
  coût.
  - Sans position récente (plus de 2 min) : « Position en attente… », puis « Envoyer la dernière position connue (il y a
    12 min) ». GPS coupé : « Activer la position ».
  - « Choisir dans les contacts » passe par le sélecteur d'Android (`ACTION_PICK` sur les numéros) : ToolMap ne reçoit
    que le contact choisi, **sans l'autorisation Contacts**.
  - L'envoi : `ACTION_SENDTO`, `smsto:<numéros séparés par « ; »>`, avec `sms_body` ; l'application SMS s'ouvre, texte
    prêt, et l'utilisateur appuie sur « Envoyer ». Sans application SMS (tablette) : « Partager » d'Android.
  - Les destinataires récents ne vont pas dans la sauvegarde (P9.6) : ce sont des numéros de tiers.
- **Le message** (`SmsText`, `:core`) : `Ma position à 14h32 : 45.09210, 6.07030 (alt. 1824 m, précision 5 m). <lien>`
  (140 unités avec le lien A, `img/n12-2.png`).
  L'heure dit de quand date la position (la date s'y ajoute si elle n'est pas du jour : « le 08/12 à 14h32 ») ;
  altitude et précision s'omettent quand elles manquent ; 5 décimales (≈ 1 m). `SmsText` compte les unités GSM 7 bits
  et le nombre de SMS (même table que `longueurs.py`) et garantit qu'aucun caractère hors table n'y entre.
- **Heures** : « 14h32 » dans le texte d'un SMS, comme on l'écrit en français dans un message ; « 14:32 » partout
  ailleurs, comme les autres heures de l'application : la page du lien (« relevée à 14:32 »), la fiche de ToolMap, les
  cartes et la notification du partage.
- **Unités** (question 17) : recommandé, le SMS est toujours en degrés décimaux et en mètres, quels que soient les
  réglages de l'expéditeur ; la fiche du destinataire suit ses propres réglages. Le texte dans le format choisi
  coûterait : degrés et minutes « 45° 05.526' N, 6° 04.218' E », 150 unités en Unicode à cause du « ° », 3 SMS ; UTM
  « 32T 269465 E 4997358 N », 145, 1 SMS ; pieds « alt. 5984 ft, précision 16 ft », 143, 1 SMS ; degrés décimaux plus
  UTM, 169, 2 SMS (`longueurs.py`).
- **La forme du lien** (question 4), mesurée par `tools/sans-reseau/longueurs.py` (cas courant / pire cas : position au
  sud-ouest, altitude à 4 chiffres, précision à 3 chiffres) :

| Forme (lettres de la question 4 et de `img/n12-3.png`) | Exemple de lien | Unités (courant / pire) | SMS | Cliquable dans un SMS | Sans ToolMap |
|---|---|---|---|---|---|
| **A · page, avec altitude, précision et heure** | `…/p#45.09210,6.07030,1824,5,1796736720` | 140 / 152 | 1 | oui | page : application de cartes, copier, OpenStreetMap ; avec l'heure et la précision |
| B · page ToolMap, coordonnées seules | `https://jrrocks.github.io/ToolMap/p#45.09210,6.07030` | 122 / 132 | 1 | oui | idem, sans heure ni précision |
| C · `geo:` | `geo:45.09210,6.07030` | 90 / 100 | 1 | **non** | texte à copier |
| D · OpenStreetMap | `https://www.openstreetmap.org/?mlat=…&mlon=…#map=15/…` | 151 / 165 | 1 ou **2** | oui | carte OpenStreetMap (la position part au serveur d'OSM) |
| E · texte seul | — | 69 / 75 | 1 | rien à toucher | lecture seule |
| écarté · `toolmap://` | `toolmap://p?ll=45.09210,6.07030` | 101 / 111 | 1 | **non** | rien |

  Recommandation : **A**, cliquable partout, utile à qui n'a pas ToolMap, la position ne part à aucun serveur (§ 3.3), et
  le lien garde l'altitude, la précision et l'heure du relevé (secondes Unix ; 1796736720 = 2026-12-08 à 14:32, heure de
  Paris) : la page et ToolMap les affichent même si le texte devant le lien est perdu (lien transféré seul). « Lien
  ToolMap ▾ » laisse choisir E (texte seul).

### 3.3 La page du lien

- Une page statique servie par **GitHub Pages** depuis le dépôt public : `https://jrrocks.github.io/ToolMap/p` (question 5).
  GitHub Pages n'est pas activé sur le dépôt (`has_pages: false` le 2026-12-08) : l'activer (Réglages ▸ Pages ▸ source
  « GitHub Actions ») et publier par un workflow **le seul dossier de la page** (pas `docs/`, qui porte le journal). La
  position est dans le **fragment** (`#45.09210,6.07030`) : un navigateur n'envoie jamais le fragment au serveur (RFC 3986,
  § 3.5) ; GitHub ne voit qu'une visite de `/ToolMap/p`. La page lit le fragment en JavaScript, sans requête.
- Contenu (`img/n12-4.png`) : coordonnées, puis altitude, heure du relevé et précision quand le lien les porte
  (« 1824 m · relevée à 14:32 · ± 5 m ») : les mêmes informations que la fiche de ToolMap (`img/n12-5.png`), avec la même
  heure ; la fiche les range autrement, l'altitude devant les coordonnées comme sur la fiche d'un waypoint (« 1824 m ·
  45.09210, 6.07030 », puis « relevée à 14:32 · ± 5 m ») ;
  « Ouvrir dans une application de cartes » (lien `geo:`, qui marche depuis le navigateur au toucher) ; « Ouvrir dans
  ToolMap » ;
  « Copier les coordonnées » ; « Voir sur OpenStreetMap » (lien explicite : la position part alors à OSM). **Pas de
  carte** dans la page : l'afficher enverrait la position au serveur des tuiles.
- « Ouvrir dans ToolMap » : `intent://p?ll=45.09210,6.07030#Intent;scheme=toolmap;package=fr.toolmap;S.browser_fallback_url=<page de téléchargement>;end`.
  Chrome ouvre l'application au toucher (pas sur un minuteur), et va à la page de repli si elle n'est pas installée.
  ToolMap ajoute `toolmap://p` à ses liens (catégorie `BROWSABLE`).
- **Ouverture directe** du lien `https://` dans ToolMap (question 5) :
  - *Lien approuvé par l'utilisateur* : ToolMap déclare `https://jrrocks.github.io/ToolMap/p` sans vérification ; Android
    12+ l'ouvre dans le navigateur, sauf si l'utilisateur l'ajoute dans Réglages ▸ Applications ▸ ToolMap ▸ « Ouvrir par
    défaut » ▸ « Ajouter un lien » ; ToolMap y mène (`ACTION_APP_OPEN_BY_DEFAULT_SETTINGS`, API 31) ;
  - *Lien vérifié (App Links)* : le fichier `assetlinks.json` doit être servi à la racine de l'hôte,
    `https://jrrocks.github.io/.well-known/assetlinks.json` : il faut le dépôt de site personnel `JRRocks/jrrocks.github.io`
    (qui couvre alors tous les sites Pages du compte, avec `.nojekyll` pour servir un dossier commençant par un point), ou
    un nom de domaine à soi. Le fichier porte l'empreinte SHA-256 du certificat de publication (publique) ;
  - *Rien* : la page et son bouton suffisent (un toucher de plus).
- La page de la version automatique (`/ToolMap/g`, § 3.4) dit seulement « Position chiffrée d'un groupe ToolMap » et
  propose « Ouvrir dans ToolMap ».

### 3.4 Version automatique : « Secours par SMS » d'un groupe (question 7)

**Réglages** (`img/n12-6b.png` ; aujourd'hui `img/actuel-reglages-partage.png`) : un bloc « SMS et radio » sous les
réglages du partage d'aujourd'hui : « Secours par SMS » (éteint par défaut ; déplié : « Après » 2, 5, 10 ou 30 min,
« Toutes les » 10, 15, 30 min ou 1 h, « Envoyer à » parmi les membres qui ont donné leur numéro, « Lire les SMS de
position du groupe », le coût estimé) ; « Alerte au groupe aussi par SMS », réglage à part (question 10) ; « Radio LoRa
(Meshtastic) » (§ 4.6).

**Déclenchement.** Partage actif dans un groupe, réglage « Secours par SMS » allumé, au moins un destinataire, et le
serveur injoignable (`UNREACHABLE`, ou `CONNECTING` sans aboutir) **depuis N minutes** (2, 5, 10 ou 30 ; 5 par défaut).
Arrêt dès que le serveur répond depuis 1 minute, quand le partage s'arrête, ou par « Arrêter les SMS ». En mode direct
(sans serveur), le déclenchement est « aucun membre joint depuis N minutes ».

**Rythme.** Une position toutes les 10, 15, 30 ou 60 min (15 par défaut), seulement si l'on a bougé de plus de 50 m
depuis le dernier SMS, et au moins une par heure (signe de vie). Au plus 100 SMS par jour (puis arrêt et notification).
Le premier SMS part dès le déclenchement. Mesures de coût (`longueurs.py`, 1 SMS par envoi) :

| Rythme | SMS par heure et par destinataire | 8 h, 1 destinataire | 8 h, 3 destinataires |
|---|---|---|---|
| 10 min | 6 | 48 | 144 |
| 15 min | 4 | 32 | 96 |
| 30 min | 2 | 16 | 48 |
| 60 min | 1 | 8 | 24 |

**Destinataires** (question 8). Recommandé : les **membres du groupe qui ont donné leur numéro** (facultatif : champ
« Numéro de téléphone (facultatif) » sous « Votre nom », dans « Ce que les autres voient », `img/n12-6c.png` ; le numéro
circule **scellé** dans le groupe, comme le nom et la photo : nouveau message `PHONE`, répandu comme `AVATAR` ; une
version qui ne le connaît pas l'ignore). Chaque membre coche ceux à qui il envoie ; un membre sans numéro reste dans le
groupe (« Galaxy A54 · sans numéro »), sans SMS. Autre choix : des contacts du téléphone (comme la version simple) ;
ceux-là reçoivent une position **en clair** (forme A), pas la trame du groupe, qu'ils ne sauraient pas lire.

**Contenu.** La trame `POS` scellée du groupe (63 octets) en base64url (84 caractères), derrière un préfixe court :
`ToolMap : https://jrrocks.github.io/ToolMap/g#<84 caractères>` = **130 unités, 1 SMS**. Une alerte :
`ALERTE ToolMap : https://jrrocks.github.io/ToolMap/g#<88>` = 141 unités, 1 SMS (2 SMS avec un texte de 40 octets) ; sa
fin : 1 SMS. Mesures (`longueurs.py`) :

| Trame | Octets scellés | base64url | Phrase longue + page | « ToolMap : » + page | « ToolMap : » + `toolmap://g?d=` |
|---|---|---|---|---|---|
| POS | 63 | 84 | 164 (2 SMS) | **130 (1)** | 108 (1) |
| SOS sans texte | 66 | 88 | 168 (2) | 134 (1) | 112 (1) |
| SOS + 40 octets de texte | 106 | 142 | 222 (2) | 188 (2) | 166 (2) |
| SOS_END | 42 | 56 | 136 (1) | 102 (1) | 80 (1) |
| MSG de 40 octets | 84 | 112 | 192 (2) | 158 (1) | 136 (1) |

Le lien `https://` reste cliquable (réception sans autorisation, ci-dessous) ; `toolmap://` ne le serait pas. Le chiffrement
est celui du serveur : un tiers qui lit le SMS ne voit ni la position ni le nom ; un membre du groupe la lit avec la clé.
Une trame rejouée est écartée par la liste des `(membre, numéro)` déjà vus (`MeshNode.seen`) ; une position plus ancienne
que celle qu'on a (SMS en retard) n'efface pas la plus récente (comparaison de l'heure du relevé).

**SMS texte, pas SMS de données.** Un SMS « de données » (adressé à un port) n'irait pas dans la messagerie, mais
demande les mêmes autorisations, n'est pas garanti par les opérateurs et n'est pas lu par un iPhone : écarté. Le jeton
`createAppSpecificSmsToken` ne sert qu'une fois : écarté pour une réception répétée.

**Envoi.** `SmsManager` (abonnement SMS par défaut, double SIM comprise) depuis `ShareService` ; accusé d'envoi par
`PendingIntent` : un échec (`RESULT_ERROR_NO_SERVICE`…) est réessayé au tour suivant et dit dans la carte du partage. Android écrit
les SMS envoyés dans l'historique de la messagerie (ToolMap n'est pas l'application SMS par défaut) : l'utilisateur voit ce
qui est parti. Plafond d'Android : 30 SMS par minute avant confirmation, très au-dessus du rythme.

**Autorisation** (`img/n12-8a.png`, `img/n12-8b.png`). `SEND_SMS`, et `RECEIVE_SMS` pour la lecture automatique, sont des
autorisations « restreintes » : depuis **Android 15**, une application installée depuis le navigateur ou un gestionnaire de
fichiers (installateur non « par session ») ne peut pas les obtenir tant que l'utilisateur n'a pas fait Infos sur l'appli ▸
⋮ ▸ « Autoriser les paramètres restreints » ; le menu n'apparaît qu'après un premier refus, et manque sur certains
téléphones Samsung et Xiaomi (rapports d'utilisateurs). ToolMap explique avant la demande, puis, si Android bloque, donne
les trois gestes et un bouton vers la page d'Android. Si l'autorisation reste impossible (menu absent), la carte du
partage propose l'envoi à la demande (« Au groupe », comme la réponse B de la question 7 : un toucher par envoi).
Inconnu : si une mise à jour de ToolMap par lui-même (session de `PackageInstaller`) lève la restriction (à vérifier sur
un téléphone, § 7). La fenêtre d'explication fait 320 dp, comme les autres fenêtres de l'application, sur un voile de
60 % qui couvre aussi la barre du haut.

**Réception** (question 9).
- *Sans autorisation* (toujours) : toucher le lien du SMS ouvre la page `g`, puis « Ouvrir dans ToolMap »
  (`toolmap://g?d=<base64url>`) ; ToolMap ouvre la trame avec la clé du groupe en cours et la passe à `MeshNode` comme
  venant de la liaison SMS.
- *Automatique* (réglage « Lire les SMS de position du groupe », autorisation `RECEIVE_SMS`) : un récepteur déclaré
  `SMS_RECEIVED` (exempté des limites des diffusions implicites) ne garde que les SMS contenant `/ToolMap/g#`, d'un
  numéro connu d'un membre, et les ouvre ; le SMS reste aussi dans la messagerie (Android ne permet plus de le retirer).
  Android 17 retient 3 h les SMS « contenant un code à usage unique » pour les applications qui ciblent l'API 37 : pas
  ToolMap aujourd'hui (cible 36), à vérifier avant de passer à 37 (§ 7).

**Affichage.** Aujourd'hui, rien ne dit en grand que le serveur ne répond plus (§ 1). Nouveau : une carte orange
« Serveur injoignable depuis 7 min », mise avec les autres cartes d'alerte du partage (comme « Batterie de ToolMap
optimisée »), en premier, aux mêmes couleurs et marges. Ce qu'elle propose dépend de la question 7 :
- *C, version simple seulement* (`img/n12-7a.png`) : « Les autres membres ne reçoivent plus votre position. »,
  « Envoyer ma position par SMS » (ouvre l'écran du § 3.2) ;
- *B, à la demande* (`img/n12-7c.png`) : « Au groupe » ouvre l'application SMS avec les numéros des membres et la trame
  chiffrée (`ACTION_SENDTO`, `smsto:` avec les numéros séparés par « ; », texte `ToolMap : https://…/g#…`) : un toucher
  sur « Envoyer », aucune autorisation ; « À un contact » ouvre l'écran du § 3.2. Avec plusieurs destinataires,
  certaines applications SMS envoient un message de groupe en MMS : à vérifier (§ 7) ;
- *A, automatique* (`img/n12-7b.png`) : « Secours par SMS actif », « Serveur injoignable depuis 12 min. Position
  envoyée par SMS à 14:32 à Paul et Léa ; prochaine vers 14:47. », « Arrêter les SMS », « Envoyer maintenant ». Le
  sous-titre du haut devient « Partage actif · secours SMS », votre ligne « Secours par SMS » ; la pastille de la carte
  dit « Partage actif · secours SMS » au lieu de « 0 connecté(s) » (orange seulement pour une autre alerte, comme
  aujourd'hui) ; la notification du partage dit « Position partagée · secours par SMS, prochain vers 14:47 », avec
  « Arrêter les SMS » (`img/n12-7d.png`, notification schématique).

Un membre dont la dernière position est venue par SMS a l'état « Par SMS · il y a 4 minutes », avec une icône orange à
bulle ; un membre sans numéro reste « Synchronisation perdue ». Sur la carte, son repère reste, avec l'âge. Thème sombre :
la carte orange devient brun foncé à texte ambre, comme la carte « Batterie » la nuit (`img/n12-7b-sombre.png`).

**Alerte au groupe par SMS** (question 10). Réglage à part, « Alerte au groupe aussi par SMS » (`img/n12-6b.png`),
**indépendant du secours par SMS** : il marche même secours éteint ; éteint par défaut, il demande la même autorisation.
L'alerte (`SOS`) part aussi par SMS, **tout de suite**, quel que soit l'état du serveur, aux membres qui ont donné leur
numéro, puis à chaque position du rythme tant qu'elle dure ; sa fin part aussi.

### 3.5 Limites

- Coût hors forfait (étranger) ; le message de ToolMap le rappelle (`img/n12-2.png`, `img/n12-6b.png`).
- Un SMS n'est pas garanti ni immédiat : retards de plusieurs minutes possibles (d'où l'heure du relevé partout).
- Google Messages peut avertir ou bloquer les liens d'un numéro inconnu jugé suspect ; le « Blocage automatique » de
  Samsung en mode maximal bloque les liens : le texte avant le lien reste lisible.
- Un destinataire sur iPhone : la version simple marche (lien `https://`, page) ; la version automatique ne sert qu'à des
  membres ToolMap (Android).
- Hors couverture totale (ni données ni SMS), seule la radio (I1) porte la position.

## 4. I1 — radios LoRa Meshtastic (P41.11)

### 4.1 Où en est Meshtastic (recherche du 2026-12-08, sources § 9)

- **Plus d'accès par l'application Meshtastic.** La version 2.7.14 de l'application Android (3 juin 2026) a fermé son service
  aux autres applications (`exported="false"`) ; la demande d'intégration n° 5586, fusionnée le 4 juin 2026 dans la
  branche 2.8.0, a retiré l'interface AIDL, les diffusions et la publication de la bibliothèque ; la 2.8.0 (29 juillet
  2026) est la première version sans elle ; la demande n° 5947 qui voulait la rétablir a été fermée le jour même
  (25 juin 2026). Dernière version : 2.8.5 (27 novembre 2026). **La phrase du plan (« depuis juin 2026 ») est exacte** :
  fermé en juin, retiré en juillet.
- **Pas de remplaçant utilisable** : le serveur TAK local de l'application (`127.0.0.1:8089`, TLS mutuel, messages CoT,
  pour ATAK) est fait pour les applications TAK (transfert de messages quelconques non vérifié) ; les « App Functions »
  (≤ 228 octets, ≤ 5 par minute) sont réservées aux assistants du système (`EXECUTE_APP_FUNCTIONS`) ; le kit
  `meshtastic-sdk` (Kotlin multiplateforme, Bluetooth, TCP, USB, minSdk 26, v0.7.0 du 3 décembre 2026, avant 1.0) est
  sous **GPL-3.0-or-later**.
- **Un seul client à la fois** : une radio n'accepte qu'une connexion Bluetooth. Quand ToolMap y est relié, l'application
  Meshtastic ne l'est pas (et réciproquement).
- **Micrologiciel** : 2.7.26 est la version « bêta, dernière » (24 juin 2026), la 2.8 est en alpha (2.8.3, 30 novembre
  2026). En 2.8 : diffusions de position et de télémétrie coupées par défaut, diffusions signées (XEdDSA, + 66 octets) si
  elles tiennent, numéro de nœud tiré de la clé publique, module « Traffic Management » qui limite les paquets relayés par
  source.
- Mise en garde : l'application RetAlert a quitté Meshtastic le 3 octobre 2026 (latence de 7 à 10 s, occupation du canal
  passée de 5 % à 55 %). Le rythme de ToolMap doit rester modeste (§ 4.4).

### 4.2 Le protocole entre le téléphone et la radio (Bluetooth basse consommation)

- Service `6ba1b218-15a8-461f-9fa8-5dcae273eafd` ; `ToRadio` (écriture) `f75c76d2-129e-4dad-a1dd-7866124401e7` ;
  `FromRadio` (lecture) `2c55e69e-4993-11ed-b878-0242ac120002` ; `FromNum` (notification)
  `ed9da18c-a800-4f66-a670-aa7547e34453` ; journal `5a3d6e49-06e6-4423-9944-e9de8cdf9547`.
- Ouverture, à chaque connexion : écrire `ToRadio{want_config_id = n}`, lire `FromRadio` jusqu'à ce qu'il soit vide
  (`my_info`, nœuds, configuration, canaux…) ; la suite finit par `config_complete_id = n`. Ensuite, à chaque notification
  `FromNum`, lire `FromRadio` jusqu'au vide. Les valeurs 69420 et 69421 séparent configuration et liste des nœuds (on peut
  sauter la seconde). Trames de 512 octets au plus (MTU 512), signe de vie toutes les 30 s.
- Envoyer : `ToRadio{packet = MeshPacket{to = diffusion, channel = canal ToolMap, decoded = Data{portnum = PRIVATE_APP (256),
  payload = trame scellée de ToolMap}, hop_limit = 3}}`. Recevoir : `FromRadio{packet}` de port 256 → la charge passe à
  `MeshNode` comme venant de la liaison radio. Les ports 256 à 511 sont libres pour un usage privé.
- Code d'association : aléatoire affiché sur une radio à écran, fixe `123456` sur une radio sans écran (T1000-E), ou
  aucun. Sur les cartes ESP32, le Bluetooth s'éteint quand le Wi-Fi est allumé.
- Côté Android : association par **`CompanionDeviceManager`** (liste d'appareils du système filtrée sur le service
  Meshtastic, `img/i1-2.png`) : pas d'autorisation de localisation ni de recherche ; puis `BLUETOOTH_CONNECT`
  (« Appareils à proximité », Android 12+). La connexion vit dans `ShareService` pendant le partage (type de service de
  premier plan `connectedDevice` en plus), reconnexion avec attente croissante.
- **Codec** : le format binaire des protobufs est simple (entiers variables, champs préfixés par leur longueur). ToolMap
  lit et écrit à la main le sous-ensemble utile (`ToRadio`, `FromRadio`, `MeshPacket`, `Data`, `MyNodeInfo`, `Channel`,
  réglages LoRa, message d'administration `set_channel`), en ignorant les champs inconnus, **sans les fichiers `.proto` de
  Meshtastic ni code généré** (§ 4.3).

### 4.3 Licence (question 11)

- Tout le code officiel est sous **GPL-3.0**, sans exception : schéma du protocole (`protobufs`), micrologiciel,
  application Android, bibliothèques Python et JavaScript, `meshtastic-sdk`. La décision n° 4 du kit (2026-04-17) écrit :
  « The protocol schema (`meshtastic/protobufs`) is GPL-3.0, with the explicit understanding that the wire protocol itself
  is not copyrightable » et « Any application linking this SDK… becomes a derived work ».
- Selon la FSF, du code généré à partir de fichiers `.proto` sous GPL est sous GPL ; la Cour de justice de l'UE
  (C-406/10, 2012) juge que les fonctionnalités et les formats de données ne sont pas protégés en tant que tels.
- ToolMap n'a pas de licence choisie (« tous droits réservés ») et n'embarque que du code sous licences permissives
  (`docs/specs/release.md` § 5). Voies :
  - **A, codec écrit à neuf** (recommandée) : quelques centaines de lignes de Kotlin, d'après la documentation du
    protocole, sans copier de code ni de schéma ; ToolMap garde sa licence. À faire confirmer par un juriste.
  - **B, ToolMap sous GPL-3.0** et le kit officiel : le plus simple techniquement et juridiquement net, mais la licence de
    toute l'application change (ses bibliothèques, Apache-2.0, MIT, BSD, restent compatibles) ; le kit est avant 1.0.
  - **C, MeshCore** au lieu de Meshtastic : micrologiciel et `meshcore.js` sous MIT, protocole « compagnon » publié
    (Bluetooth Nordic UART, datagrammes de 165 octets au plus) ; mais les radios « compagnons » ne relaient pas (il faut un
    répéteur), les radios sont à reflasher, l'application officielle n'est pas libre.
  - **D, attendre.**
  - Reticulum est écarté : licence MIT plus des interdictions d'usage (pas libre au sens de l'OSI), micrologiciel RNode
    sous GPL-3.0.

### 4.4 Taille, temps d'antenne, chiffrement

- Une trame LoRa fait 255 octets au plus, dont 16 d'en-tête : 233 octets de charge (`DATA_PAYLOAD_LEN`), moins 12 avec le
  chiffrement à clé publique ou AEAD ; en 2.8, une diffusion est signée (+ 66 octets) seulement si elle tient, donc pas
  au-delà de ≈ 173 octets de charge. Une position de ToolMap (63 octets scellés) fait ≈ 91 octets à l'antenne (157 signée).
- **Europe, bande 869,40–869,65 MHz** : 500 mW PAR (27 dBm, gain d'antenne compris) et 10 % du temps d'émission au plus ;
  le micrologiciel compte le temps d'émission sur une heure glissante et **refuse d'émettre** au-delà (`DUTY_CYCLE_LIMIT`) ;
  le trafic « poli » n'en a que la moitié et attend quand le canal est occupé à plus de 25 % (40 % : refus). Tous les
  réglages à 250 kHz partagent la même fréquence (869,525 MHz). La 2.8 ajoute `EU_866` (2,5 % pour un appareil mobile) et
  `EU_N_868`.
- Temps d'antenne d'une trame (formule de Semtech, préambule de 16 symboles ; `tools/sans-reseau/temps-antenne.py`) :

| Charge LoRa | LongFast (SF11, 250 kHz, défaut) | MediumFast (SF9) | ShortFast (SF7) |
|---|---|---|---|
| 60 octets | 682 ms | 201 ms | 61 ms |
| 91 octets (position ToolMap) | 928 ms | 273 ms | 84 ms |
| 157 octets (la même, signée en 2.8) | 1 419 ms | 426 ms | 132 ms |

- **Rythme** : ce qui le borne est le **canal partagé**, pas la limite de 10 % d'une radio. À une position toutes les
  2 min en LongFast, une radio émet 27,8 s par heure pour ses propres positions (30 trames de 0,93 s : 0,77 % de
  l'heure, loin des 10 %) ; mais pour 5 radios dont chaque trame est émise jusqu'à 5 fois (auteur et relais), le canal
  est alors occupé à 19,3 %, près des 25 % au-delà desquels les radios retardent leurs envois « polis » (40 % :
  refus). Rythme le plus rapide sous 25 % pour 5 radios : **2 min** en LongFast (3 min si signée), 30 s en MediumFast
  (1 min), 15 s en ShortFast (`temps-antenne.py`). En champ libre, MediumFast porte à ≈ 0,56 fois la distance de
  LongFast (presque moitié moins loin), ShortFast à ≈ 0,32 fois. ToolMap lit le réglage de la radio et propose 2, 5 ou
  10 min en LongFast (2 min par défaut ; 30 s, 1 et 2 min en MediumFast), n'envoie que si l'on a bougé de plus de 25 m
  (et au moins toutes les 10 min), et l'explique sur la page de la radio (`img/i1-4.png`) : « Votre radio émet ≈ 1 %
  de l'heure (limite : 10 %). Le canal est partagé : plus souvent que toutes les 2 min, un groupe de 5 radios
  dépasserait 25 % du canal, et les radios retarderaient leurs envois. »
- **Relais** : 3 sauts par défaut (7 au plus) ; en mode `ALL` (défaut), une radio relaie les trames des autres réseaux qui
  ont les mêmes réglages radio, même sans pouvoir les lire : les radios des autres randonneurs portent aussi celles de
  ToolMap (et les comptent dans leur propre temps d'antenne). `LOCAL_ONLY` et `KNOWN_ONLY` ne relaient pas ce qu'elles ne
  lisent pas ; `CORE_PORTNUMS_ONLY` ignore le port 256.
- **Chiffrement** : un canal Meshtastic chiffre en AES-CTR **sans authentifier** (qui a la clé peut se faire passer pour un
  autre), la clé du canal public (`AQ==`) est connue ; l'AEAD (2.8.1) est expérimental. ToolMap garde donc sa couche
  AES-GCM du groupe (intégrité, et rien de lisible par la radio ni par qui connaît la clé du canal), pour 28 octets sur 233.
  Reste visible : l'en-tête (numéro du nœud, stable en 2.8 car tiré de la clé publique, ce qui permet de suivre une radio).
- **Canal** (question 14) : ToolMap ajoute sur la radio un canal secondaire « ToolMap » dont la clé (32 octets) est tirée de
  celle du groupe (HKDF-SHA256, étiquette `toolmap-lora-psk-v1`) par un message d'administration à la radio locale ; il
  le retire quand on quitte le groupe ou qu'on oublie la radio. Les radios des membres l'ont toutes sans rien échanger de
  plus ; les autres radios relaient sans lire. À vérifier sur une radio : l'administration locale par Bluetooth sans clé
  de session (§ 7). Le canal public par défaut est écarté : le micrologiciel y limite ses propres diffusions (position
  toutes les 60 min au plus, modification n° 9236 fusionnée le 2026-01-10) ; d'après son code, les trames du port 256 n'y
  sont pas soumises, mais ce n'est pas vérifié.
- **Messages** : un texte de 140 octets au plus passe (trame `MSG` scellée de 184 octets : sous 233, mais non signée en
  2.8) ; avec des accents (2 octets en UTF-8), moins de 140 caractères.

### 4.5 Place dans le code

- `MeshtasticCodec` (Kotlin pur, testable sur la JVM) et `LoRaTransport` (`:p2p`, Bluetooth d'Android) donnent une
  **liaison radio** à `MeshNode`, à côté du serveur et du WebRTC, derrière les mêmes interfaces (`MeshLink`, l'idée
  ancienne `PeerTransport` de P8.9) : profil *radio* du § 5, diffusion (`isBroadcastMedium = true`), pas de PING, `POS`,
  `SOS`, `SOS_END`, `MSG` court.
- Un membre entendu par radio n'a pas besoin de négociation : une trame que la clé du groupe ouvre vient d'un membre.
- Radio → serveur : repassée une fois (§ 5). Serveur → radio : seulement mes propres trames (une « passerelle » qui
  porterait à la radio les positions du serveur n'est pas dans la première version).
- Échecs : Bluetooth et données de la radio par `Problems.expected("lora.…", e)` ; une erreur de programmation par
  `Problems.report`.

### 4.6 Écrans

Sur les captures de l'émulateur, comme le reste ; les fenêtres d'Android sont des schémas, et l'image le dit.
- `img/i1-1.png` : Réglages du partage ▸ bloc « SMS et radio », la ligne « Radio LoRa (Meshtastic) » dépliée, sans
  radio : à quoi elle sert, ce qu'il faut (radio Meshtastic 868 MHz, micrologiciel 2.7 ou plus récent, région
  « EU_868 », la radio déconnectée de l'application Meshtastic), « Associer une radio ». Une fois la radio associée, la
  ligne dit son nom et son état (« T1000-E · connectée ») et ouvre la page « Radio LoRa ».
- `img/i1-2.png` : la page « Associer une radio » de ToolMap, qui montre le code (« 123456 », « Radio sans écran ;
  sinon, celui qu'elle affiche ») et les trois étapes, sous la liste d'Android (association d'un appareil compagnon) :
  seulement les radios Meshtastic proches, par leur nom Bluetooth (« Meshtastic_3f2a »).
- `img/i1-3.png` : la fenêtre du code et le clavier d'Android ; leur aide « Généralement 0000 ou 1234 » ne vaut pas pour
  Meshtastic, d'où le rappel de ToolMap, en haut de la page.
- Sous les fenêtres d'Android (`i1-2`, `i1-3`), le rappel reste à sa place, non caché, mais **voilé par Android** : avec
  le voile des fenêtres de ToolMap (60 % de noir), le seul qu'on ait mesuré, « 123456 » se lit à 3,0:1 (tout juste le
  minimum pour un texte de 24 sp) et ses deux lignes grises à 2,25:1 (sous le minimum). Le rappel ne se lit bien que
  quand aucune fenêtre d'Android n'est ouverte par-dessus ; le voile qu'Android met sous ses fenêtres d'association est à
  vérifier sur un téléphone (§ 7).
- `img/i1-4.png` : la page « Radio LoRa » : « T1000-E · Meshtastic_3f2a », « Connectée · batterie 82 % · EU_868 ·
  LongFast » ; canal « ToolMap » du groupe ; radios du groupe entendues ; « Envoyer ma position par la radio » :
  « Toujours » (par défaut) ou « Sans serveur » (question 13, A), « Toutes les 2 min », la phrase du temps d'antenne
  (§ 4.4) ; « Passer au serveur ce que la radio entend » ; « Oublier cette radio ».
- `img/i1-5.png` : le partage, réseau coupé, avec la radio (question 13, A et B) : carte bleue « Radio LoRa reliée »
  (« T1000-E : position envoyée par la radio à 14:31 ; Paul et Galaxy A54 entendus par la radio. », « Réglages de la
  radio ») en tête, comme la carte orange du SMS ; sous-titre « Partage actif · par la radio », votre ligne « Par la
  radio » ; les membres entendus ont l'état « Par la radio · il y a 1 minute » (icône bleu-vert à antenne), Léa, sans
  radio, reste « Synchronisation perdue ». `img/i1-5c.png` (question 13, C) : « Envoyer par la radio » et « Réglages ».
  Thème sombre : carte bleue sur le conteneur pétrole de la nuit, texte bleu très clair (`img/i1-5-sombre.png`).

### 4.7 Matériel d'essai (question 12)

| Radio (868 MHz) | Processeur / radio | GPS | Écran | Prix indicatif |
|---|---|---|---|---|
| **Seeed SenseCAP T1000-E** (700 mAh, IP65) | nRF52840 / LR1110 | oui | non | 40 à 55 € |
| RAK WisBlock, kit de départ (RAK19007 + RAK4631) | nRF52840 / SX1262 | option | option | 35 à 45 € + batterie |
| Heltec T114 | nRF52840 / SX1262 | option | option | 16 à 30 € |
| Heltec LoRa32 V3 / V4 | ESP32-S3 / SX1262 | non / prise | OLED | 16 à 25 € |
| LilyGO T-Echo | nRF52840 / SX1262 | oui | encre électronique | ≈ 105 € |
| Seeed XIAO nRF52840 + Wio-SX1262 | nRF52840 / SX1262 | non | non | 12 à 16 € |

Les nRF52 consomment moins que les ESP32 ; un T1000-E a tenu 51 à 64 h dans un essai d'utilisateur. **Le plus simple :
deux T1000-E (≈ 90 €, rien à monter) et deux téléphones Android.** Prix relevés dans des résumés de recherche, taxes
comprises ou non selon la source.

### 4.8 Portée

Records de sommet à sommet : 331 km (868 MHz, SF12, 62,5 kHz), 166 km (868 MHz, SF12, 125 kHz), 254 km en LongFast
(915 MHz). Radios tenues à la main : liaisons stables sur un versant dégagé, pertes en forêt et au fond des vallées ; un
essai de 31 km passait par un relais sur une colline. Aucun essai rigoureux en montagne trouvé : à mesurer (§ 7).

## 5. Les liaisons lentes dans `MeshNode` (SMS automatique et radio)

Aujourd'hui toutes les liaisons de `MeshNode` sont rapides (serveur, WebRTC) : PING toutes les 15 s, relais de tout ce qui
arrive. Le SMS et la radio ne le supportent pas (coût, débit, temps d'antenne). Proposition (décision d'architecture,
§ 8) :

- `MeshLink` reçoit un **profil** (`LinkProfile`) : taille maximale d'une trame, intervalle minimal entre deux envois,
  types de messages admis, « relaie ou non », « diffusion ou non », PING ou non. Profils : *rapide* (aujourd'hui, inchangé),
  *SMS* (trames ≤ 85 octets pour tenir dans 1 SMS avec le préfixe, `POS`, `SOS`, `SOS_END` seulement, au rythme réglé,
  jamais de relais, pas de PING, point à point), *radio* (§ 4 ; diffusion, `POS`, `SOS`, `SOS_END`, `MSG` court, temps
  d'antenne compté).
- **Pas de PING** sur une liaison lente : un membre entendu par SMS ou radio n'est pas « perdu » après 45 s ; son état
  devient « Par SMS » ou « Par la radio », avec l'âge de sa position (« il y a 4 minutes »), jusqu'à la position
  suivante.
- **File d'attente** : sur une liaison lente, une nouvelle position remplace celle qui attend encore (on n'envoie jamais
  une position périmée) ; une alerte passe devant.
- **Relais** : une trame reçue d'une liaison lente est repassée **une fois** au serveur par un membre qui l'a (la règle
  actuelle « jamais vers une liaison de diffusion » ne vaut que pour une trame venue de cette même diffusion) ; pour éviter
  que tous la repassent, chacun attend un délai tiré au hasard (0 à 10 s) et renonce s'il la voit arriver du serveur
  (`seen`). Jamais de relais **vers** le SMS (coût) ; vers la radio, seulement les trames du membre lui-même, sauf réglage
  « passerelle » (§ 4).
- Chaque position garde **par où elle est venue** (`via` : serveur, direct, SMS, radio) pour l'état de chaque membre à
  l'écran (« Par SMS », « Par la radio », § 3.4 et § 4.6).

## 6. Découpage proposé et critères d'acceptation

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
| P41.10.4 | Portes d'entrée : `geo:` (VIEW), texte partagé (SEND), texte sélectionné (PROCESS_TEXT, activité relais), `toolmap://p` | sur l'émulateur, `am start` des trois intentions (§ 2.4) ouvre la carte sur le point ; une intention rejouée n'ouvre rien ; `smoke.sh` vert |
| P41.10.5 | Écran du point reçu (variante choisie), plusieurs positions, aucune position, lien raccourci | rendus Robolectric conformes aux aperçus validés ; captures de l'émulateur à côté des aperçus |

**P41.9 — ma position par SMS**

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.9.1 | `SmsText` (`:core`) : table GSM 03.38, compte des unités et des SMS, message de la version simple (formes A, B, E de la question 4) | longueurs identiques à `tools/sans-reseau/longueurs.py` sur ses cas ; aucun caractère hors table dans un message produit (test sur des positions tirées au hasard) |
| P41.9.2 | Pages `p` et `g` (GitHub Pages), liens `toolmap://p` et `toolmap://g` | test Playwright de la page : fragment lu, aucune requête ne contient la position (journal réseau), boutons `geo:` et `intent://` justes ; émulateur : `am start -d "toolmap://p?ll=45.0921,6.0703"` ouvre le point |
| P41.9.3 | Version simple : ligne de « Positionnement », écran « Ma position par SMS », sélecteur de contacts, destinataires récents | émulateur : « Ouvrir l'application SMS » ouvre la messagerie avec le texte (capture) ; aucune autorisation demandée ; rendus conformes aux aperçus |
| P41.9.4 | Numéro de téléphone du membre, facultatif, scellé (`PHONE`) | tests de `MeshNode` : le numéro arrive aux membres, pas au serveur en clair ; une version sans `PHONE` ignore la trame |
| P41.9.5 | Liaisons lentes dans `MeshNode` (§ 5) : profils, pas de PING, file, relais lent → serveur une fois, `via` | tests JVM : une position venue d'une liaison lente met à jour le membre (`via`) ; aucun PING envoyé ; repassée une seule fois au serveur ; jamais relayée vers le SMS |
| P41.9.6 | Liaison SMS et secours automatique : trame en `…/g#`, envoi par `SmsManager` dans `ShareService`, déclenchement, rythme, plafonds, carte « Serveur injoignable », pastille de la carte, notification | tests JVM du déclenchement et du rythme (horloge simulée) ; émulateur : un SMS envoyé au numéro de l'émulateur lui-même revient et met à jour le membre |
| P41.9.7 | Autorisation SMS : explication, blocage d'Android 15+, page d'infos de l'application | rendus conformes ; essai sur un téléphone Android 15+ avec l'APK installé depuis le navigateur (§ 7) |
| P41.9.8 | Réception automatique (`RECEIVE_SMS`) et alerte par SMS | émulateur : `adb emu sms send <numéro> "ToolMap : https://jrrocks.github.io/ToolMap/g#…"` met à jour le membre ; une alerte part par SMS sans attendre |

**P41.11 — radios LoRa**

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.11.1 | `MeshtasticCodec` écrit à neuf (sous-ensemble du § 4.2) | tests JVM : aller-retour de chaque message, lecture d'une suite `FromRadio` construite d'après la documentation ; aucun fichier ni code de Meshtastic dans le dépôt |
| P41.11.2 | Essai Bluetooth (outil d'essai, `BuildConfig.DEV_TOOLS`) : association, code, ouverture, lecture de la configuration, envoi et réception d'un paquet de port 256 | deux radios, deux téléphones : une trame envoyée par l'un arrive à l'autre en moins de 10 s en LongFast (journal) |
| P41.11.3 | Canal « ToolMap » du groupe (clé tirée de celle du groupe), retiré à l'oubli | les deux radios ont le même canal ; une troisième radio sans ce canal relaie sans que son téléphone lise la charge |
| P41.11.4 | Liaison radio dans `MeshNode` (profil radio), relais radio → serveur | tests JVM comme P41.9.5, pour la radio |
| P41.11.5 | Rythme selon le réglage de la radio, estimation du temps d'antenne | temps d'antenne calculé égal au tableau du § 4.4 à 2 % près ; jamais plus d'une position en attente |
| P41.11.6 | Écrans (aperçus validés), service `connectedDevice` | rendus conformes ; essai sur téléphone écran éteint (§ 7) |
| P41.11.7 | Essais de terrain | rapport au journal : portée à la main, autonomie, latence, occupation du canal |

## 7. Ce que seul un téléphone (ou le terrain) vérifie

- **SMS (N12)** : que le SMS passe là où les données ne passent plus (noter lieux, opérateur, 4G avec ou sans VoLTE, 3G) ;
  que Google Messages et Samsung Messages rendent le lien `https://` cliquable et ne le signalent pas ; l'autorisation SMS
  sur Android 15 ou 16 pour l'APK installé depuis le navigateur, et si une mise à jour de ToolMap par lui-même lève la
  restriction ; l'envoi par `ShareService` écran éteint ; les retards de réception ; un téléphone à deux SIM ; la
  réception automatique ; avant de cibler l'API 37, la retenue des SMS « à code » d'Android 17 ; l'envoi « Au groupe »
  à plusieurs numéros (question 7, B) : SMS séparés ou message de groupe en MMS selon l'application SMS.
- **Position reçue (A4)** : quelles applications de messages de l'utilisateur proposent « Partager » sur un message, et la
  sélection d'un morceau de texte ; l'ouverture d'un lien `geo:` venu d'autres applications.
- **Radio (I1)** : le code d'association de la radio achetée, l'association par la liste d'Android, la tenue de la
  connexion écran éteint, la batterie du téléphone et de la radio, la portée à la main en montagne, la latence,
  l'administration locale de la radio (canal « ToolMap ») sans clé de session, le comportement en 2.7 et en 2.8 (signature,
  « Traffic Management »), la coexistence avec l'application Meshtastic ; le voile qu'Android met sous ses fenêtres
  d'association (liste des appareils compagnons, code) et ce qu'on lit dessous du rappel du code (les aperçus prennent
  le voile des fenêtres de ToolMap, 60 % de noir : « 123456 » à 3,0:1, ses deux lignes à 2,25:1).
- L'émulateur ne fait ni Bluetooth ni GPS réel ; il sait recevoir un SMS (`adb emu sms send`) et ouvrir des intentions.

## 8. Décisions d'architecture proposées (sans numéro, à numéroter par la session maître)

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

## 9. Sources

Recherches du 2026-12-08 (deux agents de recherche de cette session). Partie Android et SMS : les pages n'ont pu être
lues que par les extraits du moteur de recherche (`support.google.com` et `androidauthority.com` fermés à la session,
code d'AOSP refusé par git, lu par des copies de ses commits). Partie Meshtastic : documentation lue dans ses sources
GitHub (`meshtastic.org` et `www.gnu.org` fermés à la session) ; prix lus dans des extraits (taxes comprises ou non).

**Android, SMS et liens**
- Autorisations restreintes : https://developer.android.com/reference/android/Manifest.permission ;
  https://source.android.com/docs/core/permissions/runtime_perms
- Paramètres restreints d'Android 13, 14 et 15 : https://www.esper.io/blog/android-13-sideloading-restriction-harder-malware-abuse-accessibility-apis ;
  https://9to5google.com/2024/09/12/android-15-sideloaded-apps-restrictions/ ;
  https://www.androidauthority.com/android-15-restricted-settings-sideloading-3481098/ ;
  https://www.androidauthority.com/android-15-enhanced-confirmation-mode-3436697/ ;
  https://support.google.com/android/answer/12623953 ; témoignages : https://discuss.grapheneos.org/d/16741-unable-to-set-sms-permission-or-default-sms-app ,
  https://textbee.dev/blog/android-15-send-sms-permission-guide , https://us.community.samsung.com/t5/Discussions/Restricted-Settings-missing/m-p/3125819
- Android 17, SMS à code retenus : https://developer.android.com/about/versions/17/behavior-changes-all
- `SmsManager` (SMS de données, jetons) : https://developer.android.com/reference/android/telephony/SmsManager ;
  diffusions exemptées : https://developer.android.com/guide/components/broadcast-exceptions ;
  historique des SMS envoyés : https://android-developers.googleblog.com/2013/10/getting-your-sms-apps-ready-for-kitkat.html ;
  plafond de 30 SMS par minute : https://android.googlesource.com/platform/frameworks/opt/telephony/+/e7fd4f7%5E%21/
- Liens `geo:` non cliquables : https://gitlab.com/LineageOS/issues/android/-/issues/7167 ;
  https://wiki.openstreetmap.org/wiki/Geo_URI_scheme ; https://www.openstreetmap.org/user/Marcos%20Dione/diary/397765
- Liens dans Google Messages et Samsung : https://security.googleblog.com/2024/10/5-new-protections-on-google-messages.html ;
  https://www.samsung.com/ae/support/mobile-devices/how-can-i-access-urls-and-preview-links-in-the-messages-app-on-fold6-and-flip6-if-i-encounter-issues/
- App Links : https://developer.android.com/training/app-links/troubleshoot ;
  https://developer.android.com/training/app-links/configure-assetlinks ;
  https://developer.android.com/about/versions/12/web-intent-resolution ;
  https://developer.android.com/training/app-links/verify-applinks ; Chrome et `intent://` :
  https://developer.chrome.com/docs/android/intents ; Jekyll et dossiers à point :
  https://github.blog/news-insights/the-library/bypassing-jekyll-on-github-pages/
- Fragment d'une adresse : https://www.rfc-editor.org/rfc/rfc3986#section-3.5 ; `geo:` : https://www.rfc-editor.org/rfc/rfc5870 ;
  https://developer.android.com/guide/components/google-maps-intents
- Formes des liens de cartes : https://f-droid.org/packages/page.ooooo.geoshare/ ;
  https://developer.apple.com/documentation/mapkit/unified-map-urls ; https://wiki.openstreetmap.org/wiki/Browsing ;
  https://wiki.openstreetmap.org/wiki/Shortlink ; https://osmand.net/docs/user/web/web-map ;
  https://awesome.ecosyste.ms/projects/github.com%2Forganicmaps%2Furl-processor
- GSM 03.38 : https://en.wikipedia.org/wiki/GSM_03.38 ; https://www.twilio.com/docs/glossary/what-sms-character-limit ;
  https://en.wikipedia.org/wiki/Concatenated_SMS
- Réseaux : https://www.arcep.fr/mes-demarches-et-services/consommateurs/fiches-pratiques/extinction-reseaux-mobiles-2g-3g.html ;
  https://www.arcep.fr/nos-sujets/la-couverture-mobile.html ; https://www.comcom.admin.ch/en/mobile-coverage ;
  https://www.swisscom.ch/fr/about/reseau/5g/abloesung-3g.html
- Prix en Suisse (sources discordantes) : https://boutique.orange.fr/informations/roaming-orange/ ;
  https://selectra.info/telecom/international/appeler-suisse ; https://www.jechange.fr/telecom/sfr/forfait-international

**Meshtastic**
- Application Android : https://github.com/meshtastic/Meshtastic-Android/pull/5586 ;
  https://github.com/meshtastic/Meshtastic-Android/pull/5947 ; https://github.com/meshtastic/Meshtastic-Android/releases ;
  https://github.com/meshtastic/ATAK-Plugin/issues/111 ;
  https://github.com/meshtastic/meshtastic/blob/master/docs/software/android/user/tak.md ;
  https://github.com/meshtastic/meshtastic/blob/master/docs/software/android/user/app-functions.md
- Kit et protocole : https://github.com/meshtastic/meshtastic-sdk ;
  https://github.com/meshtastic/meshtastic-sdk/blob/main/docs/protocol.md ;
  https://github.com/meshtastic/meshtastic-sdk/blob/main/docs/decisions/004-licensing.md ;
  https://github.com/meshtastic/meshtastic/blob/master/docs/development/device/client-api.mdx ;
  https://github.com/meshtastic/firmware/blob/develop/src/BluetoothCommon.h ;
  https://github.com/meshtastic/meshtastic/blob/master/docs/configuration/radio/bluetooth.mdx ;
  https://github.com/meshtastic/pluginmeshtastic (« BLE allows only one client »)
- Licences : https://github.com/meshtastic/protobufs/blob/master/LICENSE ;
  https://github.com/meshtastic/meshtastic/blob/master/docs/legal/licensing-and-trademark.mdx ;
  https://en.wikipedia.org/wiki/SAS_Institute_Inc_v_World_Programming_Ltd ; MeshCore :
  https://github.com/meshcore-dev/MeshCore , https://github.com/meshcore-dev/MeshCore/blob/main/docs/companion_protocol.md ;
  Reticulum : https://github.com/markqvist/Reticulum/blob/master/LICENSE
- Taille, temps d'antenne, relais : https://github.com/meshtastic/firmware/blob/develop/src/mesh/RadioInterface.h ;
  https://github.com/meshtastic/firmware/blob/develop/src/mesh/RadioInterface.cpp ;
  https://github.com/meshtastic/firmware/blob/develop/src/mesh/Router.cpp ;
  https://github.com/meshtastic/firmware/blob/develop/src/airtime.cpp ;
  https://github.com/meshtastic/firmware/pull/9236 ;
  https://github.com/meshtastic/meshtastic/blob/master/docs/configuration/radio/lora.mdx ;
  https://github.com/meshtastic/meshtastic/blob/master/docs/configuration/radio/device.mdx ;
  https://github.com/meshtastic/protobufs/blob/master/meshtastic/portnums.proto ;
  https://github.com/meshtastic/meshtastic/blob/master/blog/2026/October/lets-talk-about-2-8.mdx ;
  https://github.com/meshtastic/firmware/releases
- Chiffrement : https://github.com/meshtastic/meshtastic/blob/master/docs/about/overview/encryption/index.mdx ;
  https://github.com/meshtastic/meshtastic/blob/master/docs/about/overview/encryption/limitations.mdx ;
  https://github.com/meshtastic/meshtastic/blob/master/docs/configuration/radio/channels.mdx
- Matériel et portée : https://github.com/meshtastic/meshtastic/blob/master/docs/hardware/devices/index.mdx ;
  https://github.com/meshtastic/meshtastic/blob/master/docs/about/overview/range-test.mdx ;
  https://harukitoreda.github.io/Meshtastic-Experiments/Battery-Runtime-Tests ;
  https://www.thethingsnetwork.org/docs/lorawan/regional-limitations-of-rf-use/
- Mise en garde sur l'occupation du canal : https://github.com/idan2025/RetAlert/pull/12
