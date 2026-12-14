# Sans réseau : position reçue, position par SMS, radios LoRa (P41.9 à P41.11)

> Conception du 2026-12-08 (session cloud `p41-sans-reseau`), corrigée le même jour après l'essai sur émulateur de la
> session principale. **Choix de l'utilisateur du 2026-12-09** reportés tels quels dans
> `docs/previews/p41-sans-reseau/questions.md` (§ « Choix de l'utilisateur du 2026-12-09 ») ; la partie radio est
> refaite pour **MeshCore** (§ 4) ; **questions nouvelles** 18 et suivantes, en attente. Aucun code de l'application
> n'est écrit. Aperçus : `docs/previews/p41-sans-reseau/index.html` (PNG
> dans `img/`, faits sur les captures de l'émulateur, `docs/previews/p41-captures/`). Mesures :
> `tools/sans-reseau/longueurs.py` (SMS) et `tools/sans-reseau/temps-antenne.py` (radio).
> Rapport de la session : `docs/previews/p41-sans-reseau/rapport.md` (corrections après l'essai : § 10 ; choix du
> 2026-12-09 : § 15 ; l'alerte par SMS aux contacts choisis : § 16).

## 0. En bref

| Proposition | Ce que fait ToolMap | Autorisation | Effort |
|---|---|---|---|
| **A4** (P41.10) | Une position reçue (SMS, message, lien de carte, texte) s'ouvre dans ToolMap : « Partager », « Ouvrir avec » un lien `geo:`, menu d'un texte sélectionné, et « Recherche » qui lit une phrase. Fiche du point reçu : « Aller vers ce point », « Enregistrer comme waypoint » (fenêtre remplie). Retenu le 2026-12-09 : 1 A, 2 A, 3 A, 16 A. | aucune | petit |
| **N12 simple** (P41.9) | « Partager ma position », dans le menu de la boîte des coordonnées (note de la question 6 ; réponse 19 du 2026-12-12, lue par la question 23 : A, un seul point d'entrée ; « Ma position par SMS » jusque-là) : ToolMap écrit le message, **le lien de la page seul** (70 caractères, note de la question 17) ; l'application SMS du téléphone l'envoie à des contacts choisis, ou une autre application (partage d'Android). Retenu le 2026-12-09 : 4 A, 5 A, 8 B, 9 B ; le 2026-12-12 : 18 A. | aucune | petit |
| ~~N12 automatique~~ | « Secours par SMS » d'un groupe : **non retenu** le 2026-12-09 (question 7, C). | — | — |
| **Alerte par SMS** (P41.9) | L'alerte au groupe part aussi par SMS, tout de suite, même si le serveur répond, vers des **contacts choisis** du téléphone, en clair, puis sa fin (question 10, A, et réponse du 2026-12-09 : « aux contacts choisis ») ; pendant l'alerte, une nouvelle position par SMS si l'on a bougé de plus de 100 m, au plus toutes les 15 min (question 22, A, 2026-12-12). Réglage éteint par défaut. | SMS (bloquée par défaut depuis Android 15 pour un APK installé à la main) | petit |
| **I1** (P41.11) | Une petite radio LoRa **MeshCore** (question 11, C), reliée en Bluetooth, porte les positions du groupe à quelques kilomètres sans aucun réseau ; au-delà de la portée directe, il faut un **relais fixe** (§ 4). Retenu le 2026-12-12 : les positions automatiques sans relais, l'alerte par les relais (question 21, A) ; pour essayer, deux T1000-E sans relais (question 20, A). | Bluetooth (« Appareils à proximité ») | gros |

Le seul transport nouveau de `MeshNode` est la radio : une **liaison lente** (§ 5), mêmes trames scellées que le serveur
et le mode direct, sans PING, avec un débit et des types de messages limités. Le secours automatique par SMS, qui en était
une autre, n'est pas retenu.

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

**Choix du 2026-12-09 : A**, les quatre portes.

| Porte | Déclaration | D'où | Aperçu |
|---|---|---|---|
| Partager un texte | `ACTION_SEND`, `text/plain`, libellé « Voir la position » | toute application : message (appui long ▸ Partager), navigateur (lien d'une carte), notes… | `img/a4-2a.png` |
| Ouvrir avec | `ACTION_VIEW`, schéma `geo`, catégories `DEFAULT` et `BROWSABLE` | agenda, sites, autres applications de cartes, page ToolMap (§ 3.3) | `img/a4-2b.png` |
| Texte sélectionné | `ACTION_PROCESS_TEXT`, `text/plain`, libellé « Voir dans ToolMap » (Android 6+) | applications qui laissent sélectionner un morceau de texte | `img/a4-2c.png` |
| Recherche | aucune : `CoordinateQuery` passe par l'analyse du § 2.2 | coller dans « Recherche » | `img/a4-2d.png` |
| Page ToolMap | `toolmap://p?d=…` (bouton de la page, mêmes champs que le lien), et `https://jrrocks.github.io/ToolMap/p` si le lien est approuvé (§ 3.3) | SMS de la version simple | `img/n12-4.png` |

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
   « Lambert 93 », paires étiquetées « lat … lon … », Plus Code complet `8FQ833RC+R4` décodé par `PlusCode`, ajouté le
   2026-12-13 ; un Plus Code court `33RC+R4 Grenoble` demande un lieu et n'est pas lu), puis **les analyseurs existants les valident**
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
  demande. **Choix du 2026-12-09 (question 1) : A**, une fiche en bas de la carte comme celle d'un waypoint
  (`img/a4-3a.png`) ; non retenues : B, une fenêtre (`img/a4-3b.png`) ; C, la fenêtre « Nouveau waypoint » remplie
  (`img/a4-3c.png`, qui reste la fenêtre qu'ouvre « Enregistrer comme waypoint »).
  Fiche A : icône, « Position reçue » (ou l'étiquette), sous-titre altitude puis coordonnées dans le format choisi
  (« 1824 m · 45.09210, 6.07030 », comme la fiche d'un waypoint ; l'altitude vient du texte ou du relief, sans le mot
  « relief »), extrait du texte, distance et cap depuis ma position (« 112,0 km », « cap 211° SW », dans les unités de
  Réglages ▸ Unités, comme la fiche d'un waypoint), « Aller vers ce point » (le même guidage que pour un waypoint),
  « Enregistrer comme waypoint » (ouvre « Nouveau waypoint » rempli : nom tiré du texte, altitude, le texte en
  description), « Copier les coordonnées » ; ⋮ : Ouvrir avec une autre application (`PointLinks.geo`) ; pas de
  « Partager » (question 23, A : un seul point d'entrée, « Partager ma position »). Glisser la fiche vers le bas retire
  le repère. Le repère provisoire est un disque sarcelle cerclé de blanc avec un halo clair (pas encore un waypoint).
- **Plusieurs positions** : liste numérotée comme les repères de la carte ; un appui ouvre la fiche du point ; « Tout
  enregistrer » crée un waypoint par position, nommé par son étiquette (`img/a4-4a.png` ; question 3, choix du
  2026-12-09 : A).
- **Aucune position** : « Aucune position dans ce texte », « Chercher « <mots> » » (ici « Chercher « Pic Blanc » »)
  ouvre « Recherche » avec les mots du texte (rien ne part en ligne avant « Valider ») ; un lien raccourci propose
  « Ouvrir le lien » dans le navigateur (`img/a4-4b.png`).
- **Recherche** : la position trouvée dans une phrase apparaît sous « Sur mon téléphone », sous-titre « Dans le texte :
  parking · à 112,0 km » (`img/a4-2d.png`). Son ⋮ garde ses trois actions ; « Enregistrer comme waypoint… » ouvre
  « Nouveau waypoint » rempli, comme la fiche (question 16, choix du 2026-12-09 : A), au lieu d'enregistrer tout de suite un « Sans nom » sans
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

- **Où** (question 6 ; note de l'utilisateur du 2026-12-09 : « Partage depuis le bouton en haut à gauche de l'écran
  uniquement, rien depuis le menu "position" » ; question 19, réponse du 2026-12-12 : « intégré à "partager ma
  position" ») : dans le menu de la **boîte des coordonnées** (en haut à gauche de la carte), une seule ligne pour
  partager, **« Partager ma position »**, à la place de « Partager cette position » ; elle réunit cette ligne et « Ma
  position par SMS », proposée le 2026-12-09 sous elle (`img/n12-1c.png`, remplacée). Le menu garde ses trois lignes et
  sa taille d'aujourd'hui (`img/n12-1f.png` ; aujourd'hui `img/actuel-pastille-coordonnees.png`) : même icône de
  partage, mêmes marges, même police et mêmes couleurs (`PositionMenu`, `MapInfoBoxes.kt`). La ligne ouvre l'écran
  « Partager ma position » avec la position du **GPS**, pas le centre de la carte qu'affiche la boîte ; « Copier les
  coordonnées » copie toujours le centre de la carte. **Un seul point d'entrée** (question 23, A, retenue le
  2026-12-12) : « Partager » quitte aussi le menu du point central (`CenterQuickMenu.kt`), où « Copier » et « Ouvrir
  avec » se partagent la rangée (`img/n12-1g.png`) : on ne partage plus un point de la carte, seulement sa position. La
  fiche d'une position reçue n'a pas de « Partager » non plus (§ 2.3). Non retenues (question 23) : la lecture B, où
  « Partager » du point central restait et ouvrait le même écran pour le point touché (« Partager ce point », écran non
  dessiné), et la troisième, l'envoi rangé dans l'écran du partage avec le groupe. « Partager ma position » reste aussi
  le nom de la ligne du partage avec le groupe (écran « Partage de position », chaîne `share_sharing`) : c'était dit
  dans la question 23, aucun changement n'est proposé. Le panneau « Positionnement » (le menu « position ») ne change
  pas (`img/actuel-positionnement.png`). La carte « Serveur injoignable » dit où trouver l'envoi (question 18, A,
  retenue le 2026-12-12 ; § 3.4). Non retenus : la ligne du panneau (`img/n12-1.png`), les deux « Partager » qui
  envoyaient le message (`img/n12-1b.png`), et les réponses proposées à la question 19 (A, inchangés,
  `img/actuel-partage-android.png` ; B, le lien du point seul, `img/n12-1e.png` ; C, « Ma position par SMS » à la place
  de « Partager cette position », `img/n12-1d.png`).
- **Écran « Partager ma position »** (`img/n12-2b.png`, retenu le 2026-12-12, question 23, A ; « Ma position par SMS »,
  validé le 2026-12-12 : `img/n12-2.png` ; proposé le 2026-12-08 : `img/n12-2-avant.png`) : la position du moment
  (« 45.09210, 6.07030 », « ± 5 m · alt. 1824 m · GPS + baromètre · il y a 20 s ») ; le message tel qu'il partira, **le
  lien seul**, avec « Position, altitude, précision et heure sont dans le lien : le destinataire le touche pour les
  voir. » et « 70 caractères · 1 SMS » ; sous « Envoyer par SMS à », les destinataires déjà utilisés (nom, numéro masqué
  « 06 •• •• •• 78 », gardés sur ce téléphone seulement, oubliables par appui long ; « ouvert dans Messages
  aujourd'hui », « hier », « le 12/12 » : ToolMap ne sait pas si le SMS est parti, réponse du 2026-12-14) et « Choisir dans les contacts » ;
  « Ouvrir l'application SMS » ; le rappel du coût ; puis **« Autre application »** (bouton à contour, icône de
  partage), qui donne le même lien au partage d'Android (`img/n12-1h.png`) : ce que faisaient les deux « Partager ».
  « Ouvrir l'application SMS » monte de 64 dp pour lui faire place. « Lien ToolMap ▾ » disparaît (forme A retenue,
  question 4). Un mot s'ajoute, si l'on veut, dans l'application SMS avant d'envoyer.
  - Sans position récente (plus de 2 min) : « Position en attente… », puis « Envoyer la dernière position connue (il y a
    12 min) ». GPS coupé : « Activer la position ».
  - « Choisir dans les contacts » passe par le sélecteur d'Android (`ACTION_PICK` sur les numéros) : ToolMap ne reçoit
    que le contact choisi, **sans l'autorisation Contacts**.
  - L'envoi : `ACTION_SENDTO`, `smsto:<numéros séparés par « ; »>`, avec `sms_body` ; l'application SMS s'ouvre, texte
    prêt, et l'utilisateur appuie sur « Envoyer ». Sans application SMS (tablette) : « Ouvrir l'application SMS » est
    grisé, « Autre application » reste.
  - « Autre application » : `ACTION_SEND` (`text/plain`), le lien seul, par le sélecteur d'Android
    (`Intent.createChooser`, comme `shareText` aujourd'hui) ; les contacts cochés ne servent qu'au SMS.
  - Les destinataires récents ne vont pas dans la sauvegarde (P9.6) : ce sont des numéros de tiers.
- **Le message** (`SmsText`, `:core`) : le lien de la page, seul (question 4, A ; note de la question 17 : « Le format le
  plus court en caractères pour la légèreté de transfer, l'application réadapte ensuit au format utilisateur ») :
  `https://jrrocks.github.io/ToolMap/p#45.09210,6.07030,1824,5,1796736720`, **70 caractères (76 au pire), 1 SMS**.
  Champs, dans l'ordre : latitude et longitude en degrés décimaux à 5 décimales (≈ 1 m), altitude en mètres entiers,
  précision en mètres entiers, heure du relevé en secondes Unix ; un champ qui manque reste vide
  (`…,6.07030,,5,1796736720`), les derniers vides s'omettent (`…/p#45.09210,6.07030`). Le même quels que soient les
  réglages de l'expéditeur. `SmsText` compte les unités GSM 7 bits et le nombre de SMS (même table que `longueurs.py`) ;
  le lien n'a que des caractères de la table de base.
- **Heures** : le SMS n'en écrit plus (l'heure du relevé est dans le lien). La page et la fiche de ToolMap disent
  « relevée à 14:32 » (« relevée le 08/12 à 14:32 » si ce n'est pas du jour), comme les autres heures de l'application,
  dans le fuseau du téléphone qui l'ouvre.
- **Unités** (question 17, note du 2026-12-09) : le lien est en degrés décimaux et en mètres ; le destinataire qui a
  ToolMap voit la fiche dans **ses propres** réglages (Réglages ▸ Unités : format de position, unité de distance) ; la
  page, en degrés décimaux et en mètres. Un contact sans ToolMap (question 8, B) lit dans le SMS les deux nombres du lien
  (« 45.09210,6.07030 ») ; en le touchant (avec des données), la page (`img/n12-3b.png`, `img/n12-4.png`) ; sans
  données, il lui reste les deux nombres, à recopier dans une application de cartes. Mesures (`longueurs.py`, section
  « Message le plus court », cas courant / pire) : phrase et lien (proposés le 2026-12-08) 140 / 152 ; « Ma position : »
  et lien 84 / 90 ; **lien seul 70 / 76** ; lien sans « https:// » 62 / 68, cliquable ou non selon l'application (à
  essayer, § 7) : la proposition garde « https:// ». Les variantes d'unités du 2026-12-08 (degrés et minutes : 150 unités
  en Unicode, 3 SMS ; UTM 145 ; pieds 143 ; degrés décimaux plus UTM 169, 2 SMS) ne servent plus.
- **La forme du lien** (question 4) : **choix du 2026-12-09 : A**, la page ToolMap avec heure et altitude. Mesures du
  2026-12-08 (`longueurs.py`), le message étant alors la phrase et le lien (cas courant / pire cas : position au
  sud-ouest, altitude à 4 chiffres, précision à 3 chiffres) :

| Forme (lettres de la question 4 et de `img/n12-3.png`) | Exemple de lien | Unités du message du 2026-12-08 (courant / pire) | SMS | Cliquable dans un SMS | Sans ToolMap |
|---|---|---|---|---|---|
| **A · page, avec altitude, précision et heure (retenue)** | `…/p#45.09210,6.07030,1824,5,1796736720` | 140 / 152 | 1 | oui | page : application de cartes, copier, OpenStreetMap ; avec l'heure et la précision |
| B · page ToolMap, coordonnées seules | `https://jrrocks.github.io/ToolMap/p#45.09210,6.07030` | 122 / 132 | 1 | oui | idem, sans heure ni précision |
| C · `geo:` | `geo:45.09210,6.07030` | 90 / 100 | 1 | **non** | texte à copier |
| D · OpenStreetMap | `https://www.openstreetmap.org/?mlat=…&mlon=…#map=15/…` | 151 / 165 | 1 ou **2** | oui | carte OpenStreetMap (la position part au serveur d'OSM) |
| E · texte seul | — | 69 / 75 | 1 | rien à toucher | lecture seule |
| écarté · `toolmap://` | `toolmap://p?ll=45.09210,6.07030` | 101 / 111 | 1 | **non** | rien |

  Avec la note de la question 17, le message n'est plus que le lien A : 70 / 76 unités, 1 SMS. Il est cliquable partout,
  utile à qui n'a pas ToolMap, la position ne part à aucun serveur (§ 3.3), et il garde l'altitude, la précision et
  l'heure du relevé (secondes Unix ; 1796736720 = 2026-12-08 à 14:32, heure de Paris) : la page et ToolMap les
  affichent.

### 3.3 La page du lien

- **Choix du 2026-12-09 (question 5) : A**, la page et son bouton « Ouvrir dans ToolMap » ; ToolMap propose en plus, une
  fois, d'ajouter le lien dans « Ouvrir par défaut » (lien approuvé par l'utilisateur, ci-dessous). Non retenus : le lien
  vérifié (B) et le nom de domaine à soi (C).
- Une page statique servie par **GitHub Pages** depuis le dépôt public : `https://jrrocks.github.io/ToolMap/p`.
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
- « Ouvrir dans ToolMap » : `intent://p?d=45.09210,6.07030,1824,5,1796736720#Intent;scheme=toolmap;package=fr.toolmap;S.browser_fallback_url=<page de téléchargement>;end`
  (`toolmap://p?d=…`, mêmes champs que le lien : la fiche montre l'altitude, la précision et l'heure).
  Chrome ouvre l'application au toucher (pas sur un minuteur), et va à la page de repli si elle n'est pas installée.
  ToolMap ajoute `toolmap://p` à ses liens (catégorie `BROWSABLE`).
- **Ouverture directe** du lien `https://` dans ToolMap (question 5) :
  - *Lien approuvé par l'utilisateur* (retenu, 5 A) : ToolMap déclare `https://jrrocks.github.io/ToolMap/p` sans vérification ; Android
    12+ l'ouvre dans le navigateur, sauf si l'utilisateur l'ajoute dans Réglages ▸ Applications ▸ ToolMap ▸ « Ouvrir par
    défaut » ▸ « Ajouter un lien » ; ToolMap y mène (`ACTION_APP_OPEN_BY_DEFAULT_SETTINGS`, API 31) ;
  - *Lien vérifié (App Links)* (non retenu, 5 B) : le fichier `assetlinks.json` doit être servi à la racine de l'hôte,
    `https://jrrocks.github.io/.well-known/assetlinks.json` : il faut le dépôt de site personnel `JRRocks/jrrocks.github.io`
    (qui couvre alors tous les sites Pages du compte, avec `.nojekyll` pour servir un dossier commençant par un point), ou
    un nom de domaine à soi. Le fichier porte l'empreinte SHA-256 du certificat de publication (publique) ;
  - *Rien de plus* : la page et son bouton suffisent (un toucher de plus) ; c'est le cas tant que le lien n'est pas
    approuvé.
- Pas de page `g` : le secours automatique par SMS n'est pas retenu (question 7, C).

### 3.4 Secours automatique par SMS non retenu (question 7, C), alerte par SMS (question 10)

**Choix du 2026-12-09** : question 7, **C**, « non, la version simple suffit » ; question 8, **B**, contacts choisis du
téléphone ; question 9, **B**, toucher le lien seulement. Ce que ces choix retirent de la conception du 2026-12-08 :
- pas d'envoi par ToolMap quand le serveur ne répond plus : ni réglage « Secours par SMS » (`img/n12-6b.png`), ni rythme
  ni plafonds, ni trame scellée en SMS (`…/g#`, 130 unités), ni page `g`, ni état « Par SMS » des membres, ni pastille ou
  notification « secours SMS » (`img/n12-7b.png`, `img/n12-7b-sombre.png`, `img/n12-7c.png`, `img/n12-7d.png`), ni
  liaison SMS dans `MeshNode` (§ 5) ; ces aperçus restent, marqués « Non retenu » ;
- pas de numéro de téléphone des membres : ni champ dans « Ce que les autres voient » (`img/n12-6c.png`, non retenu), ni
  message `PHONE` ; les SMS vont à des contacts choisis du téléphone, en clair (le lien de la version simple, § 3.2) ;
- ToolMap ne lit jamais les SMS : pas d'autorisation `RECEIVE_SMS`, pas de récepteur `SMS_RECEIVED` ; un SMS reçu s'ouvre
  en touchant son lien (la page, puis « Ouvrir dans ToolMap »), ou par « Partager » (A4, § 2.1).

La conception du 2026-12-08 (déclenchement, rythme, coût, trames, autorisation, réception) reste dans l'historique du
dépôt (ce fichier au commit `37cc12f`).

**Ce qui reste : la carte « Serveur injoignable »** (nouvelle). Aujourd'hui, rien ne dit en grand que le serveur ne
répond plus (§ 1). Une carte orange « Serveur injoignable depuis 7 min », mise avec les autres cartes d'alerte du
partage (comme « Batterie de ToolMap optimisée »), en premier, aux mêmes couleurs et marges, dit « Les autres membres ne
reçoivent plus votre position. ». Ce qu'elle dit du SMS : question 18, **A, retenue le 2026-12-12** : « Pour l'envoyer
par SMS : touchez les coordonnées en haut à gauche de la carte. », sans bouton (`img/n12-7e.png`, carte de 107 dp) ; sa
phrase ne nomme pas la ligne du menu et vaut aussi avec « Partager ma position » (§ 3.2). Non retenus : le bouton
« Envoyer ma position par SMS » (l'ancienne B, `img/n12-7a.png`, retirée le 2026-12-09) et la carte sans rien sur le SMS
(C, `img/n12-7f.png`). Un membre perdu reste « Synchronisation perdue ». Thème sombre : brun foncé à texte ambre, comme
la carte « Batterie » la nuit.

**L'alerte au groupe aussi par SMS, aux contacts choisis (question 10).** Choix du 2026-12-09 : A, « réglage à part,
tout de suite » ; la réponse A envoyait l'alerte « aux membres qui ont donné leur numéro », et avec 8 B personne ne le
donne : à la question de la session maître, le même jour, « a, aux contacts choisis ». Écran 10 de `index.html`.
- **Le réglage** (`img/n12-8.png`) : Réglages du partage ▸ bloc « Sans réseau », **au-dessus de la radio** (§ 4.6), la
  ligne « Alerte au groupe aussi par SMS » (« Désactivé », ou « À Maison et Gardien du refuge »), qui se déplie comme
  celle de la radio : à quoi il sert, l'interrupteur « Envoyer aussi l'alerte par SMS », **éteint par défaut**,
  « Envoyer à » (les contacts choisis, cochés ; décocher retire), « Choisir dans les contacts », un exemple du SMS et
  son coût (« Par contact : 1 SMS pour l'alerte (2 si le message est long), 1 par nouvelle position si vous bougez (au
  plus toutes les 15 min), 1 pour la fin. Coût selon votre forfait. », phrase de la question 22, A, retenue). Un réglage
  du téléphone, pas du groupe : il vaut pour tous les groupes ; il ne dépend d'aucun autre (pas de secours par SMS,
  question 7, C).
- **Les contacts** : choisis un par un par le sélecteur d'Android (`ACTION_PICK` sur les numéros,
  `ContactsContract.CommonDataKinds.Phone.CONTENT_URI`, comme au § 3.2) : ToolMap ne reçoit que la ligne touchée (nom et
  numéro), sans `READ_CONTACTS`, et garde ce nom et ce numéro sur ce téléphone seulement, hors de la sauvegarde (P9.6),
  comme au § 3.2 : ce sont des numéros de tiers. Les derniers destinataires des SMS de « Partager ma position » (§ 3.2)
  sont proposés, décochés. Sans contact choisi, l'interrupteur reste éteint et « Choisissez au moins un contact »
  s'écrit sous lui, dans la couleur d'erreur du thème (`img/n12-8-sans-contact.png`) ; cocher un contact efface la
  phrase. Les numéros sont masqués à l'écran comme au § 3.2 (« 06 •• •• •• 78 »).
- **L'autorisation** `SEND_SMS`, demandée en allumant l'interrupteur, après une fenêtre de ToolMap qui dit ce qui
  partira et que rien d'autre ne part tout seul (`img/n12-8a.png`). Elle est « restreinte » : depuis **Android 15**, une
  application installée depuis le navigateur ou un gestionnaire de fichiers ne peut l'obtenir qu'après Infos sur l'appli
  ▸ ⋮ ▸ « Autoriser les paramètres restreints » (le menu n'apparaît qu'après un premier refus, et manque sur certains
  téléphones Samsung et Xiaomi, d'après des rapports d'utilisateurs) ; ToolMap donne alors les trois gestes et un bouton
  vers la page d'Android (`img/n12-8b.png`). Sans elle, l'interrupteur reste éteint, l'alerte part au groupe seulement,
  et « Partager ma position » (§ 3.2, sans autorisation) marche toujours (dernière phrase de `img/n12-8b.png`, « Ma
  position par SMS » jusqu'au 2026-12-12). Inconnu : si une mise à jour de ToolMap par lui-même (session de
  `PackageInstaller`) lève la restriction (§ 7). Refusée deux fois par l'utilisateur hors de ce cas (boutique, `adb`), Android ne la
  demande plus : « Autorisation SMS refusée », « Ouvrir les infos » puis Autorisations ▸ SMS ▸ **Autoriser**
  (`img/q-sms-refus-definitif.png`, validé le 2026-12-14). C'est la seule fonction de ToolMap qui demande cette autorisation ;
  ToolMap ne lit jamais les SMS (9 B).
- **L'envoi** : ToolMap envoie lui-même (`SmsManager`, sans toucher : c'est ce qui la distingue de la version simple),
  au moment où l'alerte part au groupe, même si le serveur répond, un SMS à chaque contact choisi (un envoi par numéro,
  jamais un message de groupe MMS) ; Android garde les SMS envoyés dans l'historique de la messagerie. Les textes, en
  clair, sans nom (le contact connaît le numéro qui écrit) :
  - l'alerte : `ALERTE ToolMap : <message> <lien>`, ou `ALERTE ToolMap : <lien>` sans message ; le lien de la page
    (§ 3.3, question 4, A) porte la position que l'alerte envoie au groupe (la dernière connue, avec son heure) ;
  - une nouvelle position (question 22, A) : `ALERTE ToolMap, nouvelle position : <lien>` ;
  - la fin : `Alerte ToolMap levée.`, quand on annule l'alerte ; la fenêtre « Annuler l'alerte ? » le dit (« Maison et
    Gardien du refuge recevront « Alerte ToolMap levée. » par SMS. », `img/n12-8f.png`) ;
  - chez le contact (`img/n12-8d.png`, schéma), le lien ouvre la page (§ 3.3) ; avec ToolMap, la fiche du point reçu.
- **Le message sans les lettres hors de l'alphabet des SMS** : â ê î ô û ë ï ÿ ç œ, Â Ê Î Ô Û Ë Ï Ÿ Œ et À È Ù
  deviennent a e i o u e i y c oe, A E I O U E I Y OE et A E U ; ’ ‘ « » “ ” … – — et les espaces insécables, ' " ... -
  et une espace ; é è à ù ì ò Ç É Ä Ö Ü ñ ß restent (ils sont dans l'alphabet GSM 03.38) ; tout autre signe (émoji…)
  devient « ? » (table `GSM_PLAIN` de `tools/sans-reseau/longueurs.py`). Sinon tout le SMS passerait en Unicode
  (UCS-2) : le même message avec un « ê » ferait 3 SMS au lieu d'1 (note de la question 17 : le plus court). Seul le SMS
  change : le groupe reçoit le message tel quel.
- **Longueurs** (`tools/sans-reseau/longueurs.py`, cas courant / pire) : alerte sans message 87 / 93 unités ; avec
  « Cheville tordue, on redescend doucement. » 128 / 134 ; nouvelle position 106 / 112 ; fin 21 : 1 SMS chacun. Place
  pour le message dans 1 SMS : 72 caractères (66 au pire). Le message le plus long qu'accepte la feuille
  (200 caractères) fait 294 unités au pire : 2 SMS (306 unités en 2 parties de 153 ; chaque signe de l'extension GSM, €
  [ ] { } ~ ^ | \, compte double, et 12 de ces signes suffiraient à passer à 3).
- **Sans réseau mobile, ou un échec** : `SmsManager` rend le résultat de chaque envoi (`sentIntent`). Sans service
  (`RESULT_ERROR_NO_SERVICE`, `RESULT_ERROR_RADIO_OFF`), le SMS attend et part dès que le téléphone retrouve le réseau
  mobile, tant que l'alerte dure (jusqu'à « Annuler l'alerte ») ; un autre échec est réessayé après 1 min, 5 min, puis
  15 min. Une alerte annulée avant que son SMS soit parti n'envoie rien, ni l'alerte ni sa fin, et « Annuler
  l'alerte ? » le dit : « Le SMS de l'alerte n'est pas encore parti : il ne partira pas. » (`img/n12-8f-attente.png`).
  Chaque contact reçoit la suite de ce qu'il a reçu : si Maison a reçu l'alerte et que le SMS à Gardien du refuge attend
  son nouvel essai, l'annulation envoie la fin à Maison et rien à Gardien du refuge, et la fenêtre dit : « Maison
  recevra « Alerte ToolMap levée. » par SMS. Le SMS de l'alerte à Gardien du refuge n'est pas encore parti : il ne
  partira pas. » (`img/n12-8f-echec.png`). Une nouvelle position en attente remplace la précédente (il n'en part qu'une,
  la plus récente). Le service du partage fait l'envoi, écran éteint compris. En montagne, sans réseau mobile, le
  serveur ne répond plus non plus : la page est celle de l'écran 9, membres en « Synchronisation perdue », et la carte
  « Serveur injoignable » vient sous celle de l'alerte, avant celle de la batterie (`img/n12-8e-attente.png`,
  `img/n12-8f-attente.png`) ; l'alerte au groupe attend elle aussi et part dès qu'un lien s'ouvre (`MeshNode.startSos`).
  Dans un refuge, avec du Wi-Fi sans réseau mobile, le serveur répond : le groupe reçoit l'alerte et seule la ligne du
  SMS attend (sauf si l'opérateur fait passer les SMS par le Wi-Fi, avec les appels Wi-Fi : ils partent alors tout de
  suite).
- **Ce que l'écran en dit** : une ligne de plus, sans rien d'autre de changé ; sur la feuille d'envoi, « Aussi par SMS à
  Maison et Gardien du refuge » quand le réglage est allumé (`img/n12-8c.png`) ; sur la carte de l'alerte en cours,
  16 dp de plus (130 au lieu de 114, aux marges de `GroupAlert.kt` : 12 dp en haut, 8 en bas, 6 au-dessus du bouton), ce
  que sont devenus les SMS : « SMS envoyé à Maison et Gardien du refuge » (`img/n12-8e.png`), puis « Position envoyée
  par SMS à 14:47 » (question 22, A ; `img/n12-8f.png`, derrière la fenêtre), ou « SMS en attente du réseau mobile »
  (`img/n12-8e-attente.png`, sans serveur), ou « SMS non envoyé à Gardien du refuge · nouvel essai »
  (`img/n12-8e-echec.png`) ; une phrase de plus dans « Annuler l'alerte ? » (`img/n12-8f.png`, `img/n12-8f-attente.png`,
  `img/n12-8f-echec.png`). Les aperçus « Actuel » sont les captures de P22 (2026-10-29,
  `docs/previews/p22-alerte-emulateur.html`). Thème sombre (écran 15) : `img/n12-8-sombre.png`, `img/n12-8a-sombre.png`,
  `img/n12-8b-sombre.png`, `img/n12-8c-sombre.png`, `img/n12-8e-sombre.png`, `img/n12-8f-sombre.png` ; la carte de
  l'alerte prend `errorContainer` (#8C1D18, texte #F9DEDC la nuit : valeurs par défaut de Material 3, que `Theme.kt` ne
  change pas).
- **La position pendant l'alerte : question 22, A, retenue le 2026-12-12.** La réponse 10 A disait « puis avec chaque
  position tant qu'elle dure », écrit pour des membres du groupe ; vers des contacts, chaque position du partage (toutes
  les 30 s) ferait 120 SMS par heure et par contact. Retenu : une nouvelle position si l'on a bougé de plus de 100 m
  depuis le dernier SMS, au plus toutes les 15 min, pendant 8 h au plus (immobile, rien ne part ; une heure de marche :
  4 SMS par contact). Les aperçus de l'écran 10 la suivent, sur une même histoire : l'alerte à 14:32 ; à 14:47, à 240 m,
  une position part ; arrêtée à 14:52 à 318 m (à 78 m du point de 14:47), plus rien ; la fin à 15:40 : 3 SMS par contact
  (`img/n12-8d.png`). Non retenus : B, l'alerte et sa fin seulement (`img/n12-8-22b.png`, `img/n12-8d-22b.png`) ; C,
  toutes les 15 min, même sans bouger (`img/n12-8-22c.png`, `img/n12-8d-22c.png`).

### 3.5 Limites

- Coût hors forfait (étranger) ; l'écran « Partager ma position » le rappelle (`img/n12-2b.png`).
- Un SMS n'est pas garanti ni immédiat : retards de plusieurs minutes possibles (d'où l'heure du relevé dans le lien).
- Google Messages peut avertir ou bloquer les liens d'un numéro inconnu jugé suspect ; le « Blocage automatique » de
  Samsung en mode maximal bloque les liens : les deux nombres du lien restent lisibles dans le texte du SMS (à vérifier,
  § 7).
- Un destinataire sur iPhone : le lien `https://` et la page marchent.
- Hors couverture totale (ni données ni SMS), seule la radio (I1) porte la position.

## 4. I1 — radios LoRa MeshCore (P41.11)

Refait le 2026-12-09 pour **MeshCore** (question 11, C : « MeshCore au lieu de Meshtastic »). La version Meshtastic du
2026-12-08 reste dans l'historique du dépôt (ce fichier au commit `37cc12f`). Sources lues le 2026-12-09 par deux agents
de recherche de cette session : le code et la documentation de MeshCore (dépôt `meshcore-dev/MeshCore`, `main` b407b58
du 2026-12-08, qui ne diffère du tag `companion-v1.19.0` que par un fichier de documentation), son flasher, les sources du
wiki de Seeed ; quelques pages seulement par les extraits du moteur de recherche, signalées « extrait » (§ 9).

### 4.1 MeshCore en bref

- **Licence MIT** : micrologiciel (« Copyright (c) 2025 Scott Powell / rippleradios.com », `license.txt`), bibliothèques
  `meshcore.js` (Liam Cottle), `meshcore_py` et `meshcore-cli` (fdlamotte). L'application officielle est fermée, en
  « freemium » (FAQ : « Everything is open source except the T-Deck firmware and Liam's native mobile apps ») ; un client
  Android libre existe (MeshCore Open, MIT). Un différend sur le nom est en cours (billet « Why The Split? »,
  2026-04-23) : sans effet sur le protocole ni sur la licence. ToolMap écrit son propre client du protocole
  « compagnon » en Kotlin ; la licence MIT permettrait aussi de reprendre du code en gardant son avis de copyright,
  ce qui n'est pas nécessaire.
- **Rôles** d'une radio, selon son micrologiciel : compagnon (relié à un téléphone par Bluetooth, USB ou Wi-Fi), répéteur
  (le relais), « room server », capteur. Dernière version : 1.19.0 (3 décembre 2026).
- **Les compagnons ne relaient pas** (FAQ : « MeshCore clients do not repeat… This is to avoid devices flooding the
  airwaves and create endless collisions ») ; les répéteurs relaient. Depuis 1.13.0 (2026-02-15), le code a un mode
  « client repeat / off-grid », éteint par défaut, accepté seulement sur 433,000, 869,495 et 918,000 MHz : un compagnon
  ainsi réglé relaie tout ce qu'il entend (§ 4.4 ; la FAQ n'en parle pas encore).
- **Un seul client à la fois** : quand ToolMap est relié à la radio, l'application MeshCore ne l'est pas (la radio
  arrête de s'annoncer à la connexion sur ESP32, et ne gère qu'une connexion sur nRF52).
- **Pas de partage de position périodique** dans le compagnon : il n'annonce sa position que quand l'utilisateur le
  demande (FAQ : « MeshCore clients only advertise themselves when the user initiates it »), et un répéteur s'annonce
  toutes les 47 h par défaut. Les positions de ToolMap passent par des données de canal (§ 4.2), au rythme de ToolMap.

### 4.2 Le protocole compagnon (Bluetooth basse consommation)

- Service UART Nordic `6E400001-B5A3-F393-E0A9-E50E24DCCA9E` : écriture `6E400002-…`, notifications `6E400003-…` ; une
  trame du protocole par écriture ou par notification ; 176 octets au plus (1.16+) : MTU d'au moins 179 à négocier (la
  documentation conseille `requestMtu(512)`).
- Ouverture : `CMD_APP_START` (0x01, 7 octets réservés, nom de l'application) → `SELF_INFO` (0x05 : puissance,
  clé publique, position, fréquence, largeur de bande, SF, CR, nom) ; `CMD_DEVICE_QUERY` (0x16, version de protocole 3)
  → `DEVICE_INFO` (0x0D : version, nombre d'emplacements de canaux) ; `CMD_SET_DEVICE_TIME` ; batterie par
  `CMD_GET_BATT_AND_STORAGE` (20). **Version minimale du micrologiciel : 1.15.0** (avril 2026 : données binaires de canal).
- **Canal** (question 14, A, retenu : « canal ToolMap du groupe ») : `CMD_SET_CHANNEL` (0x20,
  `[emplacement][nom, 32 octets][clé, 16 octets]`) écrit un canal « ToolMap » dans un emplacement libre (40 sur le
  T1000-E ; l'emplacement 0 est le canal public) ; clé de 16 octets tirée de celle du groupe (HKDF-SHA256, étiquette
  `toolmap-meshcore-channel-v1`) : même clé, donc même canal, sur la radio de chaque membre, sans rien échanger de plus ;
  la radio reconnaît le canal par le premier octet du SHA-256 de sa clé. Retiré (emplacement vidé) quand on quitte le
  groupe ou qu'on oublie la radio (à vérifier sur une radio, § 7).
- **Envoyer** : `CMD_SEND_CHANNEL_DATA` (0x3E, `[canal][longueur du chemin][chemin][type de données, 2 octets][trame]`),
  165 octets de données au plus. Longueur du chemin **0 : sans relais** (« zéro saut » : les radios à portée directe la
  reçoivent, aucun relais ne la répète ; lu dans le code : `BaseChatMesh::sendGroupData` envoie alors une trame
  « directe » au chemin vide, que `Mesh::onRecvPacket` déchiffre et que `Mesh::routeRecvPacket` ne répète jamais) ;
  **0xFF : par les relais** (« flood », avec la portée, « scope », par défaut de la radio). Réponse « OK » ou erreur,
  **sans accusé de réception** de l'autre radio.
- **Type de données** : 0xFF00 à 0xFFFE pendant le développement (sans inscription) ; ensuite, une valeur inscrite par une
  demande d'intégration dans `docs/number_allocations.md` de MeshCore, avec l'adresse du dépôt ToolMap comme contact
  (jamais une adresse e-mail personnelle).
- **Recevoir** : la radio garde les trames reçues (256 sur le T1000-E) et prévient (`PUSH_CODE_MSG_WAITING`, 0x83) ;
  ToolMap les lit par `CMD_SYNC_NEXT_MESSAGE` (0x0A) jusqu'à « plus rien » ; une trame de données arrive en
  `RESP_CODE_CHANNEL_DATA_RECV` (0x1B : SNR, canal, longueur du chemin, 0xFF si elle est venue sans relais, sinon le
  nombre de relais ; type ; données) et passe à `MeshNode` comme venant de la liaison radio. ToolMap ignore les types qui
  ne sont pas les siens.
- **Code d'association** : 123456, **fixe** sur le T1000-E (radio sans écran, `BLE_PIN_CODE=123456`) ; une radio à écran
  sans code choisi en tire un au hasard à chaque démarrage et l'affiche ; le code se change (`set pin`). Appairage avec
  protection contre l'interception et liaison chiffrée. Nom Bluetooth : « MeshCore- » suivi du nom de la radio ; sur le
  T1000-E, par défaut, les 12 chiffres hexadécimaux de son adresse Bluetooth (`MeshCore-C3F2A91B07D4` dans les aperçus,
  inventé).
- Côté Android, comme prévu le 2026-12-08 : association par **`CompanionDeviceManager`** (liste du système filtrée sur le
  service UART Nordic et le préfixe « MeshCore- », `img/i1-2.png`), sans autorisation de localisation ; puis
  `BLUETOOTH_CONNECT` (« Appareils à proximité », Android 12+) ; connexion tenue par `ShareService` pendant le partage
  (type de service de premier plan `connectedDevice` en plus), reconnexion avec attente croissante.
- **Codec** : `MeshCoreCodec` (Kotlin pur) lit et écrit les trames utiles (petites trames binaires, entiers en
  petit-boutiste) et ignore le reste.

### 4.3 Chiffrement, taille, temps d'antenne

- **Chiffrement d'un canal MeshCore** : AES-128 bloc par bloc (ECB), MAC de 2 octets (HMAC-SHA256 tronqué), **sans
  identité ni heure de l'émetteur** (« datagrams carry no built-in sender identity and no timestamp » ; « any channel-key
  holder can choose any sender name »). ToolMap garde donc sa trame scellée du groupe (AES-GCM : intégrité, auteur,
  `MeshNode.seen` contre les trames rejouées) à l'intérieur du canal : deux couches, comme prévu avec Meshtastic.
- **Réglage radio** : celui de la radio ; ToolMap le lit et l'affiche sans le changer (le relais hors réseau, 21 C, qui
  l'aurait changé, n'est pas retenu). Par défaut depuis 1.14.0 (mars 2026) : « EU/UK (Narrow) », 869,618 MHz, 62,5 kHz,
  SF8, CR 4/5 ; les communautés française et suisse règlent CR 4/8 (meshcore.bzh, meshcore.ch, extraits) ; préambule de
  32 symboles (1.16+). Fréquence, largeur de bande et SF doivent être les mêmes dans tout le groupe : ToolMap les
  compare entre membres (dans l'état scellé du membre) et prévient. Le codage (CR) est écrit dans l'en-tête de chaque
  trame LoRa (en-tête explicite) : une radio en CR 4/5 devrait lire une trame en CR 4/8, à vérifier sur deux radios (§
  7).
- **Taille et temps d'antenne** (`tools/sans-reseau/temps-antenne.py`, formule de Semtech) : une trame de ToolMap entre
  dans un paquet `GRP_DATA` : 2 octets d'en-tête, 4 de portée quand elle passe par les relais, 1 par relais, 3 de canal et
  de MAC, puis type, longueur et trame chiffrés par blocs de 16.

| Trame de ToolMap | Octets scellés | À l'antenne, sans relais | CR 4/5 (défaut) | CR 4/8 (communautés) |
|---|---|---|---|---|
| `POS` (position) | 63 | 85 | 632 ms | 902 ms |
| `SOS` (alerte) | 66 | 85 | 632 ms | 902 ms |
| `SOS` avec 40 octets de texte | 106 | 117 | 796 ms | 1 164 ms |
| `SOS_END` (fin d'alerte) | 42 | 53 | 468 ms | 640 ms |
| `MSG` de 40 octets | 84 | 101 | 714 ms | 1 033 ms |
| le plus grand possible | 165 | 181 | 1 123 ms | 1 689 ms |

- **Limite légale** : bande 869,40–869,65 MHz, 500 mW PAR et 10 % du temps d'émission (décision 2006/771/CE modifiée
  par la décision 2019/1345, ligne 54 ; ERC/REC 70-03 : « ≤ 10 % duty cycle or … LBT+AFA », extraits) ; 869,618 MHz
  ± 31,25 kHz y tient. MeshCore compte le temps d'émission sur une heure pour tous les rôles depuis 1.14.1, mais en
  permet **50 % par défaut** (`set dutycycle`, 1.15+) : les communautés règlent leurs relais à 10 %. Le T1000-E émet à
  22 dBm (`LORA_TX_POWER=22`), antenne intégrée.
- **Rythme** (question 13, A, retenu : la radio envoie toute seule, « Toujours » ou « Sans serveur », toutes les 2, 5 ou
  10 min si l'on a bougé de plus de 25 m, au moins toutes les 10 min) : une position toutes les 2 min, c'est 19,0 s
  d'émission par heure pour sa radio (0,53 % de l'heure ; 27,1 s et 0,75 % en CR 4/8), loin des 10 %. Ce qui compte,
  c'est **qui répète** la trame (question 21, A, retenue le 2026-12-12) :

| Un groupe de 5 radios, une position toutes les 2 min chacune | CR 4/5 | CR 4/8 |
|---|---|---|
| A · positions sans relais : occupation du canal près du groupe | 2,6 % | 3,8 % |
| C (non retenu) · relais hors réseau (chaque radio du groupe répète une fois) : au pire | 13,2 % | 18,8 % |
| B (non retenu) · par les relais : émission de **chaque** relais qui entend le groupe, par heure | 95 s | 135 s |
| B (non retenu) · la même, en part de ce qu'un relais réglé à 10 % peut émettre (360 s par heure) | 26 % | 38 % |

  Par les relais (l'alerte, sa fin et « Envoyer par les relais » en A), le « flood » va ensuite de relais en relais,
  sans limite fixée par l'expéditeur (64 sauts au plus), sauf portée (« scope ») réglée sur la radio et reconnue par les
  relais.
- **Délai** : un relais attend au hasard jusqu'à 2,5 fois le temps d'antenne avant de répéter (`getRetransmitDelay`) :
  au plus 2,2 s par relais en CR 4/5 (3,2 s en CR 4/8), plus le temps de lire la file de la radio.
- **Messages** : 165 octets de données au plus, soit environ 120 octets de texte une fois la trame `MSG` scellée (44
  octets de plus que le texte) ; moins avec des accents (2 octets en UTF-8).

### 4.4 Relais et terrain (question 21)

- **Les radios des randonneurs ne relaient pas** (compagnons, § 4.1), sauf réglées en « relais hors réseau » (21 C, non
  retenu, plus bas) : deux T1000-E se reçoivent à portée directe (Seeed : « 2 to 5km (depending on antenna,
  installation, and environments) » ; deux T1000-E au sol à 6,3 km, NodakMesh, extrait), plus loin à vue, **rien
  derrière une crête** ou au fond d'une vallée. Au-delà, il faut un **relais fixe** en hauteur : sommet, refuge, toit
  (`img/i1-6.png`).
- **Réseau public** : des relais posés par des particuliers. France : 1 237 à 1 406 relais recensés fin novembre et
  début décembre 2026 (meshfrance.org ; meshcore.fr, qui précise « ce n'est pas un recensement »), dont 268 en
  Auvergne-Rhône-Alpes ; Suisse : 2,3 relais pour 1 000 km² dans les Grisons, « Uri und Nidwalden haben aktuell gar keinen
  aktiven Repeater » (juin 2026), le Valais parmi les cantons les moins couverts (extraits). Carte officielle :
  map.meshcore.io (non joignable depuis la session). En montagne, la couverture se regarde sur la carte avant une sortie.
- **Relais à soi** : un T1000-E en micrologiciel « Repeater » (plus de Bluetooth ensuite : « You can't connect to a device
  running repeater firmware via Bluetooth » ; réglage par câble USB ou à distance par LoRa), ou un petit relais solaire
  (Seeed SenseCAP Solar Node P1-Pro « for MeshCore », 93,90 $ dans un kit ; WisMesh Repeater Mini, 107 € ; extraits).
  Consommation d'un relais en écoute, relevée dans des discussions du projet : 6 à 12 mA (nRF52), ≈ 45 mA (ESP32, Heltec
  V3) ; aucun chiffre officiel.
- **Relais hors réseau** (non retenu, question 21, C ; mode « client repeat / off-grid », 1.13+) : un compagnon relaie
  s'il est sur 869,495 MHz (Europe ; 869,464 à 869,526 MHz en 62,5 kHz, dans la bande) ; les radios du groupe se
  relaient alors entre elles, à l'écart du réseau public (869,618 MHz) : une chaîne de randonneurs porte plus loin, mais
  aucun relais public n'entend le groupe ni ne l'aide. La radio relaie tout ce qu'elle entend sur cette fréquence (son
  temps d'antenne compte, § 4.3) ; ToolMap devrait changer son réglage (`CMD_SET_RADIO_PARAMS`, avec l'octet « repeat »)
  et le rétablir en oubliant la radio, et la limiter à 10 % (`set dutycycle 10`, commande de 1.19 :
  `CMD_RUN_CLI_COMMAND`).
- **Ce que ToolMap envoie par où** (question 21, **A, retenue le 2026-12-12**) : les positions automatiques sans relais
  (zéro saut : rien sur le réseau public, qui n'a pas de partage de position périodique) ; l'alerte, sa fin et « Envoyer
  par les relais » (à la demande, sur la carte de la radio, `img/i1-5.png`) par les relais. Non retenus : B, tout par
  les relais ; C, relais hors réseau, tout dans la chaîne du groupe.
- **Portée en montagne** : aucune mesure documentée entre un T1000-E et un relais de sommet ; un relais de radioamateur
  au Belzberg annonce « ca. 64 km Luftlinie », sans dire avec quelle radio (extrait) : à mesurer (§ 7).

### 4.5 Le T1000-E sous MeshCore (questions 12 et 20)

- **Pris en charge** : six micrologiciels dans le dépôt (`variants/t1000-e`), dont « Companion Bluetooth »
  (`t1000e_companion_radio_ble`) et « Repeater » ; Seeed vend une version « for MeshCore » (39,90 $ hors taxes, fiche du
  2026-11-27, extrait) et documente MeshCore (« Get Started with MeshCore », mise à jour le 2026-10-26). Même matériel
  que la version Meshtastic (référence 114993369).
- **Caractéristiques** (Seeed) : LR1110, nRF52840, GPS AG3335, batterie de 700 mAh, IP65, 85 × 55 × 6,5 mm, 32 g, une
  LED, un vibreur sonore, un bouton, antenne intégrée, câble USB magnétique ; pas d'écran. Bouton sous MeshCore : 3 s
  marche ou arrêt, double clic : s'annoncer, triple clic : vibreur, quadruple clic : GPS. GPS de la radio éteint par défaut
  (ToolMap envoie la position du téléphone). Autonomie annoncée : ≈ 2 jours (Seeed) ; « Mit GPS hält der Akku etwa einen
  Tag, ohne GPS 1,5 bis 3 Tage » (HanseMesh, extrait).
- **Reprogrammer** (une radio Meshtastic, ou pour mettre à jour) : flasher `https://flasher.meshcore.io` (Chrome ou Edge sur
  un ordinateur ; Chrome sur Android par WebUSB depuis le 2026-09-26), « Seeed Studio SenseCAP T1000-E », rôle « Companion
  Bluetooth » : « Enter DFU Mode », port série « nRF… » ou « TinyUSB », « Erase Flash », puis « Flash ». Sans le flasher
  (Seeed) : bouton enfoncé, brancher **vite** deux fois le câble (LED verte fixe ; « You may need to try multiple
  times ») ; un disque « T1000-E » apparaît après 10 à 15 s ; y glisser le fichier UF2 d'effacement (la radio ne
  redémarre pas), puis celui du micrologiciel (elle redémarre). Retour à Meshtastic : `https://flasher.meshtastic.org`, même
  geste, effacer d'abord ; « Please `don't use NRF-OTA` to update the firmware ». **Mise en garde** du flasher : « Please do
  not flash MeshCore firmware to LoRaWAN version of the t1000e, it can permantently brick the device » : n'acheter que la
  version MeshCore ou Meshtastic.
- **Pour l'essai** : deux T1000-E « for MeshCore » suffisent pour tout le code de ToolMap (association, canal,
  positions, alerte) : un relais ne change rien au code, il change la portée. Question 20, **A, retenue le
  2026-12-12** : deux T1000-E « for MeshCore », sans relais pour commencer ; un relais public proche, s'il y en a un
  (carte map.meshcore.io), sert à l'essai par les relais. Non retenus : B, un relais solaire à soi (SenseCAP Solar Node
  P1-Pro, ≈ 94 $ en kit) ; C, un troisième T1000-E reprogrammé en relais.

### 4.6 Écrans

Sur les captures de l'émulateur, comme le reste ; les fenêtres d'Android et le terrain sont des schémas, et l'image le dit.
- `img/i1-1.png` (refaite le 2026-12-09) : Réglages du partage ▸ bloc « Sans réseau » (« SMS et radio » le 2026-12-08),
  deux lignes, comme `img/n12-8.png` : au-dessus, l'alerte par SMS (§ 3.4), repliée (« À Maison et Gardien du
  refuge ») ; dessous, « Radio LoRa (MeshCore) », dépliée, sans radio : à quoi elle sert (« Une petite radio reliée en
  Bluetooth porte la position des membres sans réseau ni SMS. ») ; ce qu'il faut (radio MeshCore 868 MHz, micrologiciel
  « Companion Bluetooth » 1.15 ou plus récent ; le même réglage radio dans tout le groupe) ; jusqu'où va la position,
  phrase de la question 21, A, retenue (« Les positions vont aux radios à portée directe, à quelques kilomètres ;
  l'alerte va plus loin par les relais fixes, là où il y en a. ») ; la radio déconnectée de l'application MeshCore ;
  « Associer une radio ». Une fois la radio associée (`img/i1-1b.png`), la ligne se replie et dit le nom de la radio et
  son état, « T1000-E · connectée » (« T1000-E · non connectée » quand la radio est éteinte, hors de portée du Bluetooth
  ou reliée à l'application MeshCore) ; sa flèche › ouvre la page « Radio LoRa ».
- `img/i1-2.png` : la page « Associer une radio » (code « 123456 », trois étapes) sous la liste d'Android (association
  d'un appareil compagnon) : seulement les radios MeshCore proches (« MeshCore-C3F2A91B07D4 »).
- `img/i1-3.png` : la fenêtre du code et le clavier d'Android ; leur aide « Généralement 0000 ou 1234 » ne vaut pas pour
  MeshCore, d'où le rappel de ToolMap, en haut de la page.
- Sous les fenêtres d'Android (`i1-2`, `i1-3`), le rappel reste à sa place, non caché, mais **voilé par Android** : avec
  le voile des fenêtres de ToolMap (60 % de noir), le seul qu'on ait mesuré, « 123456 » se lit à 3,0:1 (tout juste le
  minimum pour un texte de 24 sp) et ses deux lignes grises à 2,3:1 (sous le minimum) ; le voile d'Android est à vérifier
  sur un téléphone (§ 7).
- `img/i1-4.png` : la page « Radio LoRa » : « T1000-E · MeshCore-C3F2A91B07D4 », « Connectée · batterie 82 % · EU/UK
  (Narrow) » ; canal « ToolMap » du groupe ; radios du groupe entendues ; « Envoyer ma position par la radio » :
  « Toujours » (par défaut) ou « Sans serveur », « Toutes les 2 min » (13 A), « Sans relais : seules les radios à portée
  directe (quelques km) reçoivent ces positions. L'alerte passe aussi par les relais. » (21 A), le temps d'antenne ;
  « Passer au serveur ce que la radio entend » ; « Oublier cette radio ».
- `img/i1-5.png` : le partage, réseau coupé, avec la radio (13 A, 21 A) : carte bleue « Radio LoRa reliée » (« T1000-E :
  position envoyée à 14:31, sans relais ; Paul et Galaxy A54 entendus par la radio. »), « Envoyer par les relais » et
  « Réglages » ; sous-titre « Partage actif · par la radio », votre ligne « sdk_gphone64_x86_64 (vous) · Par la
  radio » ; les membres entendus ont l'état « Par la radio » et l'âge de leur position, Paul « Par la radio · il y a
  1 minute », Galaxy A54 « Par la radio · il y a 3 minutes » (icône bleu-vert à antenne) ; Léa, sans radio, reste
  « Synchronisation perdue · il y a 9 minutes ». Thème sombre : carte bleue sur le conteneur pétrole de la nuit, texte
  bleu très clair (`img/i1-5-sombre.png`). `img/i1-5c.png` (13 C, envoi à la demande) : non retenu.
- `img/i1-6.png` (schéma, nouveau) : le terrain : sans relais, par un relais fixe, relais hors réseau (question 21 : A
  retenue ; B et C restent sur le schéma, qui montre aussi pourquoi un relais fixe compte).

### 4.7 Place dans le code

- `MeshCoreCodec` (Kotlin pur, testable sur la JVM) et `LoRaTransport` (`:p2p`, Bluetooth d'Android) donnent une
  **liaison radio** à `MeshNode`, à côté du serveur et du WebRTC, derrière les mêmes interfaces (`MeshLink`) : profil
  *radio* (§ 5), diffusion, pas de PING, `POS`, `SOS`, `SOS_END`, `MSG` court ; « sans relais » ou « par les relais »
  selon le type de trame (question 21, A).
- Un membre entendu par radio n'a pas besoin de négociation : une trame que la clé du groupe ouvre vient d'un membre.
- Radio → serveur : repassée une fois (§ 5). Serveur → radio : seulement mes propres trames (pas de « passerelle » dans la
  première version).
- Échecs : Bluetooth et données de la radio par `Problems.expected("lora.…", e)` ; une erreur de programmation par
  `Problems.report`.

## 5. La liaison lente de `MeshNode` (radio)

Aujourd'hui toutes les liaisons de `MeshNode` sont rapides (serveur, WebRTC) : PING toutes les 15 s, relais de tout ce qui
arrive. La radio ne le supporte pas (temps d'antenne). Le SMS n'entre pas dans `MeshNode` : le secours automatique n'est
pas retenu (question 7, C). Proposition (décision d'architecture, § 8) :

- `MeshLink` reçoit un **profil** (`LinkProfile`) : taille maximale d'une trame, intervalle minimal entre deux envois,
  types de messages admis, « relaie ou non », « diffusion ou non », PING ou non. Profils : *rapide* (aujourd'hui,
  inchangé) et *radio* (§ 4 : diffusion, trames de 165 octets au plus, `POS`, `SOS`, `SOS_END`, `MSG` court, temps
  d'antenne compté, « sans relais » ou « par les relais » selon le type).
- **Pas de PING** sur la radio : un membre entendu par radio n'est pas « perdu » après 45 s ; son état devient « Par la
  radio », avec l'âge de sa position (« il y a 4 minutes »), jusqu'à la position suivante.
- **File d'attente** : une nouvelle position remplace celle qui attend encore (on n'envoie jamais une position
  périmée) ; une alerte passe devant.
- **Relais** : une trame reçue par radio est repassée **une fois** au serveur par un membre qui l'a (la règle actuelle
  « jamais vers une liaison de diffusion » ne vaut que pour une trame venue de cette même diffusion) ; pour éviter que tous
  la repassent, chacun attend un délai tiré au hasard (0 à 10 s) et renonce s'il la voit arriver du serveur (`seen`). Vers
  la radio, seulement les trames du membre lui-même.
- Chaque position garde **par où elle est venue** (`via` : serveur, direct, radio) pour l'état de chaque membre à
  l'écran (« Par la radio », § 4.6).

## 6. Découpage proposé et critères d'acceptation

Chaque tâche : un incrément, un build, ses critères vérifiés et consignés au journal. Les écrans attendent les aperçus
validés (CLAUDE.md, ordre aperçu → code). **Ordre retenu le 2026-12-09 (question 15, A)** : la position reçue (P41.10),
puis le SMS (P41.9), puis la radio (P41.11), en commençant par l'essai P41.11.2, qui décide de la suite. Ce sera l'ordre
du code, plus tard, sur ordre de la session maître.

**P41.10 — une position reçue s'ouvre dans ToolMap** (choix du 2026-12-09 : 1 A, 2 A, 3 A, 16 A)

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.10.1 | `PositionExtractor` (`:core`) : candidats dans le texte, validation par `CoordinateParser` et `GridReference`, filtres contre les faux positifs, étiquettes, doublons | corpus `fixtures/positions/` : chaque position attendue trouvée à 10⁻⁶ ° près, aucun faux positif sur le corpus négatif (heures, prix, dates, numéros, versions, adresses IP) ; 10 000 caractères en moins de 50 ms sur la JVM ; `RegexPortabilityTest` vert |
| P41.10.2 | Liens de cartes décodés hors ligne : `geo:`, Google Maps, Apple Plans, OpenStreetMap (et ses liens courts), OsmAnd, Organic Maps (ge0), Waze, page ToolMap ; liens raccourcis reconnus comme tels | un exemple réel de chaque forme dans le corpus, positions justes ; aucun accès réseau (test sans réseau) |
| P41.10.3 | « Recherche » lit une phrase ; « Enregistrer comme waypoint… » ouvre « Nouveau waypoint » rempli (16 A) | `ReceivedTextRenderTest` : le message « Rdv au parking 45.0921, 6.0703 à 8h » donne « 45.09210, 6.07030 · Trouvée dans le texte » ; rendu de la fenêtre remplie conforme à `img/a4-3c.png` |
| P41.10.4 | Portes d'entrée : `geo:` (VIEW), texte partagé (SEND), texte sélectionné (PROCESS_TEXT, activité relais), `toolmap://p` | sur l'émulateur, `am start` des trois intentions (§ 2.4) ouvre la carte sur le point ; une intention rejouée n'ouvre rien ; `smoke.sh` vert |
| P41.10.5 | Fiche du point reçu (1 A), plusieurs positions (3 A), aucune position, lien raccourci | rendus Robolectric conformes aux aperçus validés ; captures de l'émulateur à côté des aperçus |

**P41.9 — ma position par SMS** (choix du 2026-12-09 : 4 A, 5 A, notes 6 et 17, 7 C, 8 B, 9 B, 10 A aux contacts
choisis ; du 2026-12-12 : 18 A, 22 A, note 19 lue par la question 23 : A)

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.9.1 | `SmsText` (`:core`) : table GSM 03.38, compte des unités et des SMS, le lien seul (forme A) | longueurs identiques à `tools/sans-reseau/longueurs.py` sur ses cas (70 et 76 unités) ; champs vides et omis justes ; aucun caractère hors table dans un message produit (test sur des positions tirées au hasard) |
| P41.9.2 | Page `p` (GitHub Pages), lien `toolmap://p?d=…`, proposition « Ouvrir par défaut » (5 A) | test Playwright de la page : fragment lu, aucune requête ne contient la position (journal réseau), boutons `geo:` et `intent://` justes ; émulateur : `am start -d "toolmap://p?d=45.09210,6.07030,1824,5,1796736720"` ouvre la fiche (altitude, heure, précision) |
| P41.9.3 | Version simple : ligne « Partager ma position » du menu de la boîte des coordonnées (notes 6 et 19), écran « Partager ma position » (SMS et « Autre application »), sélecteur de contacts, destinataires récents ; « Partager » retiré du menu du point central et de la fiche d'une position reçue (question 23, A) | émulateur : « Ouvrir l'application SMS » ouvre la messagerie avec le lien (capture) ; « Autre application » ouvre le partage d'Android avec le même lien ; aucune autorisation demandée ; rendus conformes aux images retenues (question 23, A : `img/n12-1f.png`, `img/n12-1g.png`, `img/n12-2b.png`, `img/n12-1h.png`) |
| P41.9.4 | Carte « Serveur injoignable » du partage (question 18, A) | rendu conforme à `img/n12-7e.png` ; tests de `ShareService` : la carte paraît après N minutes sans serveur et disparaît quand il répond |
| P41.9.5 | Alerte par SMS aux contacts choisis (question 10, A ; § 3.4) : réglage « Alerte au groupe aussi par SMS », contacts par le sélecteur d'Android, autorisation `SEND_SMS` et déblocage d'Android 15+, envoi par `SmsManager` depuis le service du partage, lettres ramenées à l'alphabet GSM, attente du réseau mobile, lignes de la feuille, de la carte et de la fenêtre d'annulation ; pendant l'alerte, une nouvelle position par SMS si l'on a bougé de plus de 100 m (question 22, A) | tests JVM : textes et longueurs identiques à `tools/sans-reseau/longueurs.py` (87, 128, 106 et 21 unités au cas courant), une seule position en attente, une nouvelle position seulement après 100 m, au plus toutes les 15 min, pendant 8 h au plus, aucun caractère hors de l'alphabet GSM dans un SMS produit, une alerte annulée avant l'envoi n'envoie rien, et après un envoi en partie refusé, sa fin ne part qu'aux contacts qui l'ont reçue ; émulateur : alerte avec le réglage allumé, un SMS par contact choisi dans le journal du modem (`adb emu`), aucun SMS réglage éteint ; aucune autorisation demandée tant que l'interrupteur reste éteint ; rendus conformes aux images, dessinées pour 22 A : `img/n12-8.png`, `img/n12-8a.png`, `img/n12-8b.png`, `img/n12-8c.png`, `img/n12-8e.png`, `img/n12-8f.png`, les états `img/n12-8-sans-contact.png`, `img/n12-8e-attente.png`, `img/n12-8e-echec.png`, `img/n12-8f-attente.png`, `img/n12-8f-echec.png`, chez le contact `img/n12-8d.png` et, en thème sombre, les six `img/n12-8*-sombre.png` |

**P41.11 — radios LoRa MeshCore** (choix du 2026-12-09 : 11 C, 12 A, 13 A, 14 A ; du 2026-12-12 : 21 A, 20 A)

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.11.1 | `MeshCoreCodec` écrit à neuf (§ 4.2) | tests JVM : aller-retour de chaque trame, lecture d'une suite de réponses construite d'après `companion_protocol.md` ; aucune trame inconnue ne fait d'erreur |
| P41.11.2 | Essai Bluetooth (outil d'essai, `BuildConfig.DEV_TOOLS`) : association, code, ouverture, lecture de `SELF_INFO` et `DEVICE_INFO`, canal, envoi et réception de données de canal sans relais et par les relais | deux T1000-E, deux téléphones : une trame sans relais arrive en moins de 5 s (journal) ; la longueur du chemin reçue dit « sans relais » ; un relais (public et proche, s'il y en a un : question 20, A) répète une trame « par les relais » et pas une trame « sans relais » |
| P41.11.3 | Canal « ToolMap » du groupe (clé tirée de celle du groupe), retiré à l'oubli | les deux radios ont le même canal, dans un emplacement libre ; après « Oublier cette radio », l'emplacement est vide ; l'application MeshCore ne voit pas les trames de ToolMap |
| P41.11.4 | Liaison radio dans `MeshNode` (profil radio), relais radio → serveur | tests JVM : une position venue de la radio met à jour le membre (`via`) ; aucun PING ; repassée une seule fois au serveur |
| P41.11.5 | Rythme (13 A), temps d'antenne, « sans relais » ou « par les relais » selon le type (question 21, A) | temps d'antenne calculé égal au tableau du § 4.3 à 2 % près ; jamais plus d'une position en attente ; envoi « par les relais » seulement pour les types prévus |
| P41.11.6 | Écrans (aperçus validés), service `connectedDevice` | rendus conformes ; essai sur téléphone écran éteint (§ 7) |
| P41.11.7 | Essais de terrain | rapport au journal : portée directe à la main, par un relais, latence, autonomie de la radio et du téléphone, occupation du canal |
| P41.11.8 | Type de données inscrit chez MeshCore (demande d'intégration à `docs/number_allocations.md`) | avant la première version publiée qui envoie par la radio ; contact : l'adresse du dépôt, aucune adresse e-mail personnelle |

## 7. Ce que seul un téléphone (ou le terrain) vérifie

- **SMS (N12)** : que le SMS passe là où les données ne passent plus (noter lieux, opérateur, 4G avec ou sans VoLTE, 3G) ;
  que Google Messages et Samsung Messages rendent le lien `https://` cliquable et ne le signalent pas, et ce qu'ils font
  d'un lien sans « https:// » ; ce que montre un téléphone qui bloque les liens (les deux nombres restent-ils lisibles ?) ;
  un téléphone à deux SIM ; pour l'alerte par SMS (question 10) : l'autorisation `SEND_SMS` sur Android 15 ou 16 pour
  l'APK installé depuis le navigateur (le menu ⋮ « Autoriser les paramètres restreints », Samsung et Xiaomi compris), et
  si une mise à jour de ToolMap par lui-même lève la restriction ; l'envoi par `ShareService` écran éteint ; l'attente
  du réseau mobile puis l'envoi quand il revient ; ce que reçoit le contact (un SMS par alerte, lien cliquable).
- **Position reçue (A4)** : quelles applications de messages de l'utilisateur proposent « Partager » sur un message, et la
  sélection d'un morceau de texte ; l'ouverture d'un lien `geo:` venu d'autres applications.
- **Radio (I1)** : le code 123456 du T1000-E, l'association par la liste d'Android filtrée sur « MeshCore- », la tenue
  de la connexion écran éteint, la batterie du téléphone et de la radio ; une trame de données de canal **sans relais**
  (longueur de chemin 0) reçue par l'autre radio et pas répétée par un relais ; l'écriture et le retrait du canal
  « ToolMap » ; une radio en CR 4/5 qui lit une trame en CR 4/8 ; la portée à la main en montagne, directe et par un
  relais ; la latence ; la coexistence avec l'application MeshCore (un seul client) ; les gestes pour reprogrammer ; le
  voile qu'Android met sous ses fenêtres d'association et ce qu'on lit dessous du rappel du code (les aperçus prennent
  le voile des fenêtres de ToolMap, 60 % de noir : « 123456 » à 3,0:1, ses deux lignes à 2,3:1).
- L'émulateur ne fait ni Bluetooth ni GPS réel ; il sait recevoir un SMS (`adb emu sms send`) et ouvrir des intentions.

## 8. Décisions d'architecture proposées (sans numéro, à numéroter par la session maître)

1. **Positions venues d'ailleurs : une seule analyse, dans `:core`, sans réseau.** `PositionExtractor` trouve les
   candidats et laisse `CoordinateParser` et `GridReference` les valider ; les liens de cartes sont décodés hors ligne (liens
   courts d'OpenStreetMap et ge0 compris) ; un lien raccourci (Google, Apple) ne s'ouvre que sur demande, dans le
   navigateur. Partagée par les portes d'entrée et la recherche.
2. **Position envoyée par SMS : le lien de la page `https://jrrocks.github.io/ToolMap/p`, seul, la position dans le
   fragment** (questions 4 A et 17). Seul un lien `https://` est cliquable dans un SMS ; le fragment n'est jamais envoyé
   au serveur ; latitude, longitude, altitude, précision et heure dans le lien, le même quels que soient les réglages de
   l'expéditeur, écrit par ToolMap dans les réglages du destinataire ; la page n'affiche pas de carte (elle enverrait la
   position au serveur des tuiles) ; ouverture dans ToolMap par `intent://` et, au choix de l'utilisateur, lien approuvé
   (question 5 A).
3. **La radio, liaison lente de `MeshNode`.** Un profil par liaison (taille, intervalle, types admis, relais, diffusion,
   PING) ; pas de PING sur la radio ; une seule position en attente ; une trame venue de la radio est repassée une fois au
   serveur (délai au hasard, abandon si elle y arrive d'abord), ce qui complète la règle « jamais de relais vers une
   diffusion » ; chaque position garde son chemin (`via`).
4. ~~Secours par SMS~~ : retirée le 2026-12-09 (question 7, C).
5. ~~Numéro de téléphone d'un membre~~ : retirée le 2026-12-09 (question 8, B).
6. **Radios LoRa : ToolMap parle lui-même aux radios MeshCore** (protocole compagnon, licence MIT) en Bluetooth, avec
   son propre codec ; un canal « ToolMap » tiré de la clé du groupe ; la trame scellée du groupe dans des données de
   canal (`GRP_DATA`), la couche AES-GCM du groupe gardée ; positions automatiques sans relais, alerte par les relais
   (question 21, A) ; type de données inscrit chez MeshCore.
7. **Association d'un appareil Bluetooth par `CompanionDeviceManager`** : liste du système, pas d'autorisation de
   localisation, connexion tenue en arrière-plan par le service du partage.

## 9. Sources

Recherches du 2026-12-08 (deux agents de recherche de cette session), puis du 2026-12-09 pour MeshCore (deux autres).
Partie Android et SMS : les pages n'ont pu être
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

**MeshCore et T1000-E** (recherches du 2026-12-09 ; code lu dans des clones git, `api.github.com`, `api.meshcore.nz`,
`blog.meshcore.io`, `flasher.meshcore.co.uk`, `wiki.seeedstudio.com`, `wiki.k-space.ee` et `m7spi.co.uk` fermés à la
session ; « extrait » : lu dans un extrait du moteur de recherche, page non ouverte)
- Dépôt et licence : https://github.com/meshcore-dev/MeshCore (tag `companion-v1.19.0`, `main` b407b58) : `license.txt`,
  `README.md`, `docs/faq.md`, `docs/companion_protocol.md`, `docs/packet_format.md`, `docs/payloads.md`,
  `docs/cli_commands.md`, `docs/companion_cli.md`, `docs/number_allocations.md`, `docs/radio_presets.md` ;
  `examples/companion_radio/MyMesh.cpp` (commandes, `CMD_SEND_CHANNEL_DATA`, réglages par défaut, délais) ;
  `src/helpers/BaseChatMesh.cpp` (`sendGroupData`) ; `src/Mesh.cpp` (`onRecvPacket`, `routeRecvPacket`, `sendDirect`,
  `sendZeroHop`, `createGroupDatagram`) ; `src/MeshCore.h`, `src/Packet.h`, `src/Utils.cpp` ;
  `src/helpers/esp32/SerialBLEInterface.cpp`, `src/helpers/nrf52/SerialBLEInterface.cpp` ;
  `examples/simple_repeater/MyMesh.cpp` ; `variants/t1000-e/platformio.ini`, `variants/t1000-e/target.cpp`
- Réglage par défaut « EU/UK (Narrow) » : https://github.com/meshcore-dev/MeshCore/commit/b777a7c635e2c3ed329f82d45cf27919f949f7f7 ;
  versions : https://github.com/meshcore-dev/MeshCore/releases/tag/companion-v1.19.0 ; billets du blog (dépôt
  https://github.com/meshcore-dev/blog.meshcore.io, `_posts`) : versions 1.14.1 à 1.19.0, « off-grid client repeat
  mode », « region filtering », « default scope », « the split »
- Bibliothèques et clients : https://github.com/meshcore-dev/meshcore.js ; https://github.com/meshcore-dev/meshcore_py ;
  https://github.com/meshcore-dev/meshcore-cli ; https://github.com/zjs81/meshcore-open ;
  https://github.com/liamcottle/meshcore-web
- Flasher : https://github.com/meshcore-dev/flasher.meshcore.io (`config.json`, `js/app.js`, `js/serial.js`) ; carte :
  https://github.com/meshcore-dev/map.meshcore.io
- Seeed (sources du wiki, https://github.com/Seeed-Studio/wiki-documents, `sites/en/docs/Network/Mesh_Network/`) :
  `T1000-E/MeshCore_Network/sensecap_t1000_e_meshcore.md`, `T1000-E/t1000_e_intro.md`,
  `T1000-E/Meshtastic_Network/sensecap_t1000_e.md`,
  `T1000-E/MeshCore_Network/Application/t1000e_meshcore_contact_sharing_companion_repeat.md`,
  `Solar_Node/MeshCore_Network/get_started_with_meshcore_solar_node.md`
- Consommation des relais : https://github.com/meshcore-dev/MeshCore/pull/1238 , `/pull/1353` , `/pull/1687` ;
  https://github.com/IoTThinks/EasySkyMesh/wiki/PowerSaving
- Extraits : https://www.seeedstudio.com/SenseCAP-Card-Tracker-T1000-E-for-MeshCore-p-7048.html ;
  https://www.passion-radio.com/lora-mesh/114993369-3198.html ; https://eu.robotshop.com ; https://hansemesh.de/anleitungen/t1000-e/ ;
  https://meshcore.fr ; https://meshfrance.org ; https://meshcore.bzh ; https://meshcore.ch/settings ;
  https://meshcore.hb9vqq.ch ; https://nodakmesh.org ; https://amateurfunk.de/meshcore/repeater.php ;
  https://hexaspot.com ; https://shop.inhero.de
- Réglementation (extraits) : décision 2006/771/CE modifiée par la décision 2019/1345 (EUR-Lex, CELEX 32019D1345) ;
  ERC/REC 70-03 (https://docdb.cept.org/download/4167 , `/2996`)

**Meshtastic** (2026-12-08 ; non retenu le 2026-12-09, question 11 C)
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
