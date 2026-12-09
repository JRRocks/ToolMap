# Photos des waypoints (P41.14, proposition A10)

Statut : **conception du 2026-12-08, en attente des choix de l'utilisateur**. Rien n'est codé. Aperçus, questions et
rapport : `docs/previews/p41-waypoints/` (`index.html`, `questions.md`, `rapport.md`). Les numéros « Q1 », « Q2 »… de ce
document renvoient à `questions.md` ; la variante écrite ici est chaque fois celle que je recommande, à corriger selon
les réponses. Les deux gestes de la bibliothèque (A13) sont dans `docs/specs/library-create-purge.md`.

Les aperçus sont dessinés sur les captures de l'application réelle (APK 0.4.293, émulateur, 411 × 914 dp, en français :
`docs/previews/p41-captures/`) et suivent une seule histoire : votre position au centre de Chamonix (position de
l'émulateur), le waypoint « Aiguille du Midi » (3842 m) et ses trois photos, un point « Crevasse ouverte » envoyé au
groupe par le téléphone « Pixel 8 ». Les nombres de l'interface s'écrivent comme l'application les écrit (`formatBytes` :
virgule décimale, « Ko » = 1000 octets, entier) ; les coordonnées gardent le point (5 décimales dans la fiche, 6 dans le
dialogue). Les limites du code sont en Kio (1024 octets) : elles ne s'affichent jamais.

Paroles de l'utilisateur (2026-12-08, `docs/plan-propositions-2026-12.md` § 3.7) : « Et pouvoir partager le waypoints la
photo ».

## 1. Ce qui existe

- `Waypoint` (`core/…/track/TrackModel.kt`) : nom, `cmt`, `desc`, `src`, `links: List<GpxLink>`, symbole, dossier.
  Table Room `waypoints` (`TrackEntities.kt`, base `TrackDatabase` version 3).
- La **description existe déjà** : « + Ajouter une description » dans le dialogue du waypoint, texte montré par la fiche.
  Le « Un waypoint n'a ni photo ni note » du § 3.7 est donc vrai pour la photo, plus pour la note.
- Les **liens d'un GPX** (`<link href>`) sont lus, gardés (`linksJson`) et réécrits par `GpxWriter`, jamais montrés.
- Fiche d'un waypoint (`tracks/TappedItemSheet.kt`, feuille modale sur la carte voilée) : icône, nom, « 3842 m ·
  45.87861, 6.88750 », ⋮ (Partager, Exporter, Masquer, Supprimer : texte seul, menu ouvert vers le haut, collé au bord
  droit), description, distance et cap (« 5,21 km », « cap 164° S »), **Aller vers ce point**, tuiles « Alerte de
  proximité » et « Modifier ». Captures : `fiche-waypoint.jpg`, `waypoint-fiche-menu.jpg`, `waypoint-fiche-sombre.jpg` ;
  aperçu `img/01-fiche-actuel.png`.
- « Partager » d'un waypoint : un fichier GPX dans la feuille d'Android (`TrackSharing.share`, `MapScreen.kt`).
  « Exporter » : un fichier GPX enregistré là où on le choisit. Dans la bibliothèque, le ⋮ d'une ligne et celui d'un
  dossier ont « Exporter en GPX… » et « Partager ».
- L'envoi au groupe ne part pas de la fiche : écran du partage, « **Partager un des miens…** » (« Waypoint, trace ou
  croquis »), qui ouvre le sélecteur « **Partager dans le groupe** » (`groupe-partager-dans-le-groupe.jpg`), puis le
  dialogue « **Envoyer au groupe** » (`SendToGroupDialog`, `share/GroupShares.kt`, `groupe-envoyer-un-waypoint.jpg`).
- Appareil photo : **CameraX 1.6.2 est déjà dans l'application** (lecture des QR codes) et la permission `CAMERA` déjà
  déclarée. Aucune dépendance nouvelle pour photographier.
- Boussole : `map/HeadingSensor.kt` (capteur de rotation, azimut magnétique du **haut** du téléphone) et
  `map/NorthOffsets.kt` (déclinaison par `GeomagneticField`).
- Image envoyée au groupe : `share/MemberPicture.kt` (photo du profil) réduit une image choisie, la tourne selon l'EXIF,
  l'encode sous une taille donnée en baissant la qualité, et décode prudemment l'image reçue (taille lue d'abord). Les
  photos des waypoints reprennent ces trois gestes.
- Points du groupe (P27, ADR-112, ADR-113, ADR-115) : message `POINT` avec un genre (`GroupItemKind`) et une forme
  (`GroupShape`, **12 288 octets au plus**, `MAX_BYTES = 12 * 1024`), trame de 16 Kio, emplacement
  `rooms/<pièce>/b/w/p<id>` du serveur de 17 000 caractères (`firebase/database.rules.json`). Une version actuelle **lit
  un waypoint qui porte une forme et ignore la forme** (`GroupPoint.read` : refus au-delà de 12 288 octets seulement ;
  `track()`, `sketch()`, `favoritesText()` rendent du vide pour un waypoint).
- Feuille d'un point du groupe (`GroupItemSheet`) : Voir sur la carte, Garder dans mes waypoints (« Une copie à vous, qui
  reste après le groupe »), Retirer du groupe (texte rouge, `colorScheme.error` : c'est le seul rouge des feuilles de
  l'application) ; icônes des lignes en `onSurfaceVariant`.

## 2. Ce que l'on fait

1. Joindre des photos à un waypoint : appareil photo **dans ToolMap**, qui note la direction de prise de vue, ou galerie
   du téléphone (Q2).
2. Les montrer : bande de vignettes dans la fiche (Q1), visionneuse plein écran.
3. Dessiner la direction en **cône** sur la carte (Q5, Q6).
4. Les partager : hors de ToolMap par la feuille d'Android (Q7, Q8), et avec le groupe, réduites dans le point (Q9, Q10).
5. Les sauvegarder et les restaurer (Q11), les exporter et les importer (KMZ).
6. Montrer enfin les liens d'un GPX dans la fiche.

## 3. Modèle

`:core`, `fr.toolmap.core.track.WaypointPhoto` (logique pure, testée sur la JVM) :

| Champ | Type | Sens |
|---|---|---|
| `id` | `Long` | clé |
| `waypointId` | `Long` | waypoint propriétaire |
| `order` | `Int` | rang dans la bande ; 0 = première photo (celle envoyée au groupe par défaut) |
| `file` | `String` | nom du fichier dans `filesDir/photos/` : UUID + `.jpg` (ou `.webp` pour une photo reçue du groupe) |
| `widthPx`, `heightPx`, `bytes` | `Int`, `Int`, `Long` | du fichier gardé |
| `takenAtMillis` | `Long?` | prise de vue (horloge, ou EXIF `DateTimeOriginal`) |
| `originLat`, `originLon` | `Double?` | lieu de la prise de vue, s'il est connu (Q6) |
| `bearingDeg` | `Double?` | direction de prise de vue, degrés **vrais** (nord géographique), sens horaire ; `null` inconnue |
| `bearingQuality` | `enum` | `GOOD`, `ROUGH` (boussole à calibrer), `SET_BY_HAND`, `FROM_EXIF` |
| `fovDeg` | `Double?` | angle de champ horizontal de l'objectif (CameraX), 60° par défaut |
| `source` | `enum` | `CAMERA`, `GALLERY`, `IMPORT`, `GROUP` |

Room : table `waypoint_photos`, clé étrangère vers `waypoints` (`CASCADE`), index `waypointId` ; base **version 4**,
`AutoMigration(3, 4)` (table ajoutée seulement). `Waypoint` ne change pas : GPX, partage et tests existants restent
identiques ; `TrackRepository` gagne `photos(waypointId)`, `addPhoto`, `removePhoto`, `movePhoto`, et un nombre de photos
par waypoint pour la liste et la carte (pastille, § 8).

## 4. Fichiers et poids

- Dossier **privé** `filesDir/photos/` : exclu des sauvegardes d'Android comme le reste (`allowBackup=false`), effacé
  avec l'application, invisible des autres applications. Rien n'entre dans la galerie du téléphone sans geste de
  l'utilisateur (Q4 : « Enregistrer dans la galerie » dans la visionneuse).
- Photo gardée : **JPEG, grand côté 2048 px, qualité 85** (Q3), pixels tournés droits (EXIF `Orientation` = 1). Mesuré
  sur deux photos libres de 3840 px (rapport § 3) : **482 Ko** (lac sous la neige, 2048 × 1536) et **652 Ko**
  (plantation de thé, 2048 × 1365) ; 100 photos ≈ 50 à 70 Mo. À remesurer sur le téléphone (photos de 12 à 50 Mpx, 3 à
  12 Mo à l'origine).
- EXIF écrit par ToolMap pour une photo de l'appareil photo : date, position (`GPSLatitude`…), altitude, direction
  (`GPSImgDirection`, `GPSImgDirectionRef = T`). Ces données partent avec la photo quand on la partage ou l'exporte (Q12,
  variante A : un waypoint partagé dit déjà où il est ; variante B : position retirée des copies qui sortent de
  ToolMap) ; jamais dans le groupe (§ 10 : la photo y est réencodée, sans EXIF).
- Vignettes : pas de fichier en plus ; décodage réduit (`inSampleSize` 8 : 256 px) et cache mémoire (`LruCache`, 8 Mo).
- Limites : 20 photos par waypoint ; une photo de plus de 64 Mpx ou illisible est refusée avec un message (« Cette image
  n'a pas pu être lue. »), comme pour la photo du profil.
- Le poids des photos s'affiche dans « Stockage hors ligne », sous la jauge du téléphone : une part de la jauge et une
  ligne de légende « **Photos des waypoints : 2,0 Mo · 4 photos** » sous « Tuiles de ToolMap : 7,9 Mo · 4 cartes »
  (aperçu `11-stockage-menu.png`) ; pas de gestion à cet endroit. **Couleur des photos** dans toutes les jauges (stockage,
  sauvegarde) : la couleur tertiaire du thème (`colorScheme.tertiary`, brun `#9A5B1E` en clair), jamais le turquoise
  des cartes hors ligne.

## 5. Prendre une photo (Q2 : appareil photo dans ToolMap)

Entrées : vignette « Ajouter » de la fiche, tuile « Photo » d'une fiche sans photo, bloc « Photos » ou ligne « Ajouter
une photo » du dialogue du waypoint (création ou modification), « Prendre une photo » de la feuille « Ajouter une
photo » (aperçu `02-ajout.png`). Un waypoint nouveau créé avec une photo est enregistré au retour du viseur.

Viseur plein écran (CameraX `Preview` + `ImageCapture`, aperçu `02-viseur.png`), fond noir, barre d'état blanche :

- en haut : ✕ (quitter), au milieu la **direction** lue en continu dans une pastille (« 344° N », icône de boussole)
  au-dessus d'une règle graduée tous les 5° (points cardinaux et nombres tous les 15°, repère jaune au milieu), à droite
  le **flash** : automatique, forcé ou coupé (`ImageCapture.setFlashMode`, le dernier choix est gardé ; icônes
  `flash_auto`, `flash_on`, `flash_off`) ;
- en bas : le nom du waypoint et ses photos (« Aiguille du Midi · 3 photos »), à gauche la dernière photo du waypoint
  (la toucher ouvre la visionneuse), au milieu le déclencheur. **Pas de bascule vers l'objectif avant** : une photo de
  waypoint montre ce qu'on a devant soi, et l'objectif avant n'aurait pas de direction ;
- boussole imprécise (`SENSOR_STATUS_ACCURACY_LOW` ou `UNRELIABLE`, aperçu `02-viseur-calibrer.png`) : la pastille
  devient jaune, « **Boussole à calibrer** », la règle pâlit, une bulle dit « Faites des huit avec le téléphone ; la
  photo sera notée « direction imprécise » ». Une photo prise alors garde sa direction avec `bearingQuality = ROUGH` ;
- après la prise (aperçu `02-viseur-garder.png`) : la photo figée, la pastille « 344° N · notée », la ligne « Photo 4
  de « Aiguille du Midi » · direction 344° N », et deux boutons de l'application (40 dp, coins de 12 dp) :
  « **Reprendre** » (contour blanc de 1,5 dp, l'épaisseur des boutons à contour de l'application, à gauche) et
  « **Garder** » (tonal, à droite). Garder enregistre et revient au viseur pour la suivante ; ✕ revient à la fiche.

Direction mesurée **au déclenchement** : moyenne circulaire des mesures de la dernière demi-seconde, axe de l'objectif
arrière (et non le haut du téléphone : matrice de rotation remappée par `SensorManager.remapCoordinateSystem(AXIS_X,
AXIS_Z)` pour un téléphone tenu droit, selon la rotation de l'écran en paysage), plus la déclinaison
(`NorthOffsets.declinationDegrees`). Objectif tourné de plus de 60° vers le sol ou le ciel : pas de direction (« vers le
sol ») — une photo de fleur n'a pas de cône. Angle de champ : focale et taille du capteur de la caméra choisie
(`Camera2CameraInfo`), sinon 60°.

Lieu de la prise de vue : dernière position GPS si elle a moins de 30 s et une précision meilleure que 50 m, sinon
inconnu (le cône part alors du waypoint).

Appareil photo du téléphone (variantes B et C de Q2, aperçu `02-ajout-C.png` pour C : ligne « Appareil photo du
téléphone · Ses meilleures photos, sans la direction ») : `ACTION_IMAGE_CAPTURE` vers un fichier de ToolMap ; la
direction ne peut être lue qu'au retour, une fois le téléphone baissé : elle serait fausse, donc absente (`null`).

## 6. Choisir dans la galerie

Sélecteur de photos d'Android (`PickMultipleVisualMedia`, aucune permission, jusqu'à 10 photos d'un coup, rétroporté
jusqu'à Android 8 par les services Google Play ou par `ACTION_OPEN_DOCUMENT`). Ligne de la feuille « Ajouter une
photo » : « Choisir dans la galerie · Jusqu'à 10 photos ; leur direction est souvent inconnue ». Chaque image est
réduite et réencodée comme au § 4. Date, lieu et direction viennent de l'EXIF s'ils y sont (`GPSImgDirection`) ;
**Android retire souvent la position des images passées par le sélecteur** : à vérifier sur téléphone. Sans direction,
la photo n'a pas de cône ; « Régler la direction » (visionneuse) la donne à la main (§ 7).

## 7. Fiche, dialogue, visionneuse

- **Fiche** (Q1, variante A, aperçu `01-fiche-A.png`, sombre `01-fiche-sombre.png`) : la fiche reste **modale, sur la
  carte voilée** comme aujourd'hui ; les cônes du waypoint sont dessinés sur la carte, sous le voile (§ 8). Sous la
  ligne du nom, une **bande de vignettes** de 72 dp, à 8 dp l'une de l'autre (coins de 12 dp ; trois photos et
  « Ajouter » tiennent sur un écran de 411 dp, la bande défile au-delà), la première à gauche, la direction en petit sur
  chaque vignette (flèche et « 240° », rien pour une photo sans direction), une vignette « Ajouter » (icône
  `add_a_photo`) en dernier ; la photo dont le cône est foncé sur la carte a un liseré pétrole ; toucher une vignette
  ouvre la visionneuse. Sans photo (aperçu `01-fiche-A-sans-photo.png`), la fiche gagne une 3e tuile « Photo » à côté
  d'« Alerte de proximité » et « Modifier » : sa hauteur ne change pas.
- **La carte sous la fiche** : aujourd'hui, toucher un waypoint ne bouge pas la carte (`TracksViewModel.onMapTap`) ; une
  fiche plus haute cacherait plus souvent le waypoint et ses cônes. À l'ouverture de la fiche, la carte glisse donc
  (animation courte, même zoom) pour mettre le waypoint au milieu de la bande visible entre les boîtes du haut et le
  haut de la fiche ; la boîte des coordonnées suit le centre de la carte, comme aujourd'hui. Les aperçus `01-fiche-*`,
  `04-cone-A-choisi.png` et `04-origine-*.png` sont dessinés ainsi.
- **Liens** (GPX) : sous la description, une ligne par lien `http(s)` : icône de lien, texte du lien (sinon adresse) en
  pétrole, domaine en petit, icône `open_in_new` (« Fiche de l'abri · refuges.info » sur l'aperçu) ; le toucher ouvre le
  navigateur. Les autres schémas ne sont pas montrés.
- **Dialogue du waypoint** (aperçu `02-dialogue.png`) : bloc « Photos » sous la position, au-dessus de la description :
  libellé « Photos », vignettes de 56 dp et une case d'ajout (icône `add_a_photo`) qui ouvre la feuille « Ajouter une
  photo » (Prendre une photo · Choisir dans la galerie). Sans photo, une ligne « Ajouter une photo » (icône `add_a_photo`) au-dessus
  d'« Ajouter une description », du même style (aperçu `10-waypoint-liste.png`). Le dialogue s'ouvre clavier sorti
  (champ Nom choisi) comme aujourd'hui : il se raccourcit au-dessus du clavier, son contenu défile et les boutons
  Annuler, Y aller, Enregistrer restent visibles (aperçu `02-dialogue-clavier.png`, capture
  `nouveau-waypoint-clavier.jpg`).
- **Visionneuse** (aperçu `03-visionneuse.png`) : fond noir, photo entière, glisser pour passer à la suivante (points
  sous la photo), pincer pour zoomer ; en haut ←, le nom du waypoint et « Photo 1 sur 3 » dessous, ⋮ ; en bas la date
  (« 8 déc. à 10:42 », année seulement si ce n'est pas l'année en cours, comme ailleurs) et « Prise avec ToolMap » (ou
  « Photo de la galerie »), la direction (« Direction 240° SW », « Notée par la boussole · fiable » ; « Boussole à
  calibrer : direction imprécise », « Réglée à la main », « Lue dans la photo » selon `bearingQuality`), le lieu de la
  prise de vue s'il est à plus de 30 m du waypoint (« Prise à 180 m du waypoint », ses coordonnées dessous), et **Voir
  sur la carte** (bouton tonal), qui ferme la visionneuse sur le cône de cette photo.
- ⋮ de la visionneuse (aperçu `03-visionneuse-menu.png`), **texte seul** comme tous les menus de l'application :
  Partager cette photo, Enregistrer dans la galerie, Mettre en premier, Régler la direction, Supprimer la photo.
  « Supprimer la photo » demande confirmation au style de l'application (titre : le nom du waypoint, aligné à gauche,
  sans icône ; « Supprimer la photo 1 sur 3 ? » ; Annuler · Confirmer, en pétrole).
- « Régler la direction » : la carte centrée sur l'origine de la photo, le cône à faire tourner d'un doigt, ✓ pour
  garder (`bearingQuality = SET_BY_HAND`). **À montrer en aperçu avant d'être codé** (pas dessiné ici).
- Suppression d'un waypoint : la question existante dit aussi « et ses 3 photos ».
- Thème sombre : mêmes écrans aux couleurs sombres de l'application (fiche : `01-fiche-sombre.png`, d'après
  `waypoint-fiche-sombre.jpg`) ; le viseur et la visionneuse sont noirs dans les deux thèmes.

## 8. Cône sur la carte (Q5, Q6)

- Un waypoint sur la carte est un **disque de 23,4 dp** de sa couleur, bord blanc (`map/TrackOverlay.kt`, capture
  `waypoint-sur-la-carte.jpg`). Variante A (Q5, aperçus `04-cone-A.png`, `04-cone-A-choisi.png`) : une **pastille
  d'appareil photo** (disque pétrole de 15 dp, bord blanc, en haut à droite du disque) sur un waypoint qui a des photos ;
  ses cônes apparaissent quand il est choisi (fiche ouverte), celui de la photo affichée plus foncé. La même pastille
  est sur l'icône du waypoint dans la liste de la bibliothèque.
- Dessin : couche `SymbolLayer` sous les icônes des waypoints, une image de cône (secteur de l'angle de champ, 64 dp de
  long, couleur du symbole du waypoint à 30 %, bord à 70 % ; 50 % et 95 % pour la photo affichée),
  `iconRotationAlignment(MAP)` et `iconPitchAlignment(MAP)` comme les flèches des traces (`map/TrackOverlay.kt`),
  rotation = direction. Taille fixe à l'écran : le cône garde la même longueur à tous les zooms. Trois images préparées
  (40°, 60°, 80°) suffisent.
- La fiche reste modale : quand elle est ouverte, la carte, le waypoint et ses cônes sont sous son voile (aperçus
  `01-fiche-*`, `04-cone-A-choisi.png`) ; on les voit à travers.
- Origine (Q6, variante A, aperçu `04-origine-A.png`) : le **lieu de la prise de vue**, s'il est connu, sinon le
  waypoint. À plus de 30 m du waypoint, un trait pointillé relie l'origine au waypoint et un petit rond marque le lieu
  de la prise de vue (photo du sommet prise depuis l'arête, 180 m plus loin). Variante B : `04-origine-B.png`.
- Les points du groupe qui portent une photo avec une direction ont la même pastille et le même cône.

## 9. Partager hors de ToolMap (Q7, Q8)

« Partager » (⋮ de la fiche, menu d'une ligne de la bibliothèque) ouvre une feuille « Partager « Aiguille du Midi » »
· « Waypoint et 3 photos » (aperçu `05-partage-A.png`) :

| Ligne | Sous-titre | Ce qui part |
|---|---|---|
| **Photos et position** | « Pour une messagerie : 3 photos, nom et coordonnées » | `ACTION_SEND_MULTIPLE`, `image/jpeg`, copies dans `cache/exports/` nommées d'après le waypoint (`Aiguille_du_Midi-1.jpg`) ; texte : nom, coordonnées au format choisi, altitude, description |
| **Fichier KMZ** | « Pour une application de cartes, photos comprises · 1,5 Mo » | `doc.kml` + `files/*.jpg` (§ 9.1) |
| **Fichier GPX** | « Sans les photos, comme aujourd'hui » | ce qui part aujourd'hui |
| **Envoyer au groupe** | « Avec une photo réduite (10 Ko) ; dans un groupe seulement » | dialogue « Envoyer au groupe » (§ 10) ; ligne absente hors d'un groupe |

Un waypoint sans photo garde le geste d'aujourd'hui (GPX directement) hors d'un groupe ; dans un groupe, la feuille
n'a que « Fichier GPX » et « Envoyer au groupe ».

**Où va « Envoyer au groupe »** (aujourd'hui seulement par l'écran du partage, § 1) : variante A, dans cette feuille
« Partager » ; variante B (aperçu `05-partage-B.png`), dans le ⋮ de la fiche, entre « Partager les photos » et
« Exporter » (⋮ : Partager (GPX), Partager les photos, Envoyer au groupe, Exporter, Masquer, Supprimer), seulement dans
un groupe ; variante C (aperçu `05-partage-C.png` : un seul envoi, 3 photos + GPX + texte, par la feuille d'Android),
pas d'entrée nouvelle. Dans les trois cas, le chemin d'aujourd'hui reste : écran du partage, « Partager un des
miens… », sélecteur « Partager dans le groupe », dialogue « Envoyer au groupe » (aperçu `06-groupe-A.png`).

### 9.1 KMZ

- `KmlWriter` nouveau dans `:core` (il n'existe qu'un lecteur, `KmlReader`) : un `Placemark` par waypoint, `description`
  en `CDATA` avec la description et `<img src="files/<nom>.jpg" width="480"/>` par photo, `ExtendedData`
  `toolmap:photoBearing` (« 240 ») ; la direction est aussi dans l'EXIF de chaque JPEG. Les traces et itinéraires
  d'un dossier exporté y sont des `LineString`.
- « Exporter » (⋮ de la fiche) : quand le waypoint a des photos, une feuille « Exporter « Aiguille du Midi » » · « Le
  fichier est enregistré là où vous le choisissez » propose « Fichier KMZ · Avec les 3 photos · 1,5 Mo » et « Fichier
  GPX · Sans les photos » (aperçu `05-exporter.png`) ; sans photo, le GPX d'aujourd'hui.
- Bibliothèque : le ⋮ d'une ligne et celui d'un dossier gardent « Exporter en GPX… » et gagnent « **Exporter en
  KMZ…** » juste dessous (aperçus `09-bibliotheque-ligne.png`, `09-bibliotheque-dossier.png`) ; le KMZ d'un dossier
  contient ses waypoints, leurs photos, ses traces et ses itinéraires.
- Import d'un KMZ : `TrackImporter` lit déjà le KML du KMZ en flux ; il lit en plus les images que les `<img src>`
  désignent (chemin relatif dans l'archive, sans `..`, JPEG, PNG ou WebP, 20 Mo par image, 200 Mo en tout) et les joint
  au waypoint (`source = IMPORT`). Aller-retour testé : export ToolMap ▸ import ToolMap = mêmes photos et directions.
- GPX + photos dans un `.zip` (variante B de Q8) : liens relatifs `<link href="photos/…jpg"><type>image/jpeg</type>` ;
  l'entrée de la bibliothèque serait alors « Exporter en GPX et photos (.zip)… ».

## 10. Partager avec le groupe (Q9, Q10)

- La photo part **dans la forme du point** du waypoint (genre `WAYPOINT` inchangé). Bloc :

  | Octets | Champ |
  |---|---|
  | 1 | version du bloc = 1 |
  | 1 | drapeaux : direction présente, origine présente |
  | 2 | direction en dixièmes de degré (0 à 3599) |
  | 1 | angle de champ en degrés |
  | 8 | origine : latitude et longitude × 1e7 (`i32`) |
  | 4 | prise de vue, secondes |
  | reste | image WebP |

- Image : **WebP avec perte**, sans EXIF (`Bitmap.CompressFormat.WEBP_LOSSY` dès Android 11, `WEBP` avant), grand côté
  480 px puis 400, 320, 240, qualité de 60 à 20, jusqu'à tenir dans **11 776 octets** (11,5 Kio : place gardée pour
  l'en-tête et des champs futurs, sous les 12 288 octets de `GroupShape.MAX_BYTES`). Mesures
  (`tools/photos/group-photo-size.py`, rapport § 3, aperçu `07-qualite.png`) sur deux vraies photos de paysage :
  lac sous la neige **480 × 360, qualité 50, 10 588 octets** (« 10 Ko ») ; plantation de thé, dont le feuillage pèse
  plus lourd, **480 × 320, qualité 40, 11 652 octets** (« 11 Ko »). Une texture plus fine (herbe, gravier) tombe à
  240 px (mesure de la première session). L'AVIF ferait mieux, mais `Bitmap.CompressFormat` n'a pas d'AVIF et Android
  ne le décode qu'à partir de la version 12.
- Une photo par point : la première, ou celle choisie dans le dialogue d'envoi (aperçu `06-groupe-A.png`) : sous le nom
  et la ligne « Waypoint · 2 h · Silencieux » d'aujourd'hui, une ligne « Joindre une photo · Réduite, dans le point
  lui-même » avec un interrupteur (allumé si le waypoint a des photos), la vignette avec sa direction, « Photo 1 sur 3 »,
  « 480 × 360 · 10 Ko » et un bouton « Autre photo… ».
- **Compatibilité** : une version d'avant lit le point et ignore la forme d'un waypoint (§ 1) ; elle montre le
  waypoint sans photo. Aucune nouvelle règle du serveur (17 000 caractères suffisent). Un bloc illisible reçu donne un
  waypoint sans photo (`Problems.expected("group.point.photo", e)`).
- Réception : décodage prudent comme `MemberPicture.decode` (taille lue d'abord, image de plus de 1024 px décodée
  réduite) ; feuille du point (`GroupItemSheet`) avec la photo en haut, sous la ligne du point, sa direction écrite
  dessus (aperçu `06-groupe-recu.png`, actuel `06-groupe-recu-actuel.png`) ; « Garder dans mes waypoints · Une copie à
  vous, avec sa photo, qui reste après le groupe » garde la photo (`source = GROUP`, fichier `.webp`) **et le symbole**,
  que `keepShare` oublie aujourd'hui.
- Limite (Q10, variante A) : **10 points avec photo par membre** à la fois ; au-delà, « Déjà 10 photos dans le groupe :
  retirez-en une, ou envoyez sans photo. » Raison : chaque point avec photo pèse ≈ 17 Ko sur le serveur, relus par
  chaque téléphone à chaque connexion (flux SSE de `rooms/<pièce>/b`), et un événement de plus de 8 Mio n'est pas lu
  (`ServerSentEvents.MAX_EVENT_BYTES`) : la pièce deviendrait illisible vers 480 points avec photo. 20 membres × 10 =
  200 points ≈ 3,4 Mo.
- Variante B de Q9 (aperçu `06-groupe-B.png` : « En bonne qualité · 1280 × 960 · 115 Ko », « Envoyée en 10 messages ;
  un membre qui n'a pas mis ToolMap à jour ne la voit pas. ») : nouveau genre de message, ignoré par les versions
  d'avant, plusieurs emplacements du serveur par photo, et 70 à 120 Ko relus à chaque connexion par photo ordinaire,
  100 à 190 Ko pour du feuillage (WebP de 1280 px, qualité 50 à 80, mesuré sur les photos de `07-qualite.png`) :
  déconseillé.

## 11. Sauvegarde (Q11)

- Rubrique nouvelle **`photos`** : chemins `photos/*.jpg` et `photos/*.webp` (un niveau de dossier, règle actuelle),
  emplacement `filesDir/photos/`, entrées non compressées (déjà du JPEG). Ligne à part dans « Données et réglages »,
  sous « Traces et waypoints » : « **Photos** · 4 photos des waypoints · 2,0 Mo », cochée par défaut (aperçu
  `08-sauvegarde-A.png`). La jauge a alors **trois parts** (Données 149 Ko · Photos 2,0 Mo · Cartes hors ligne 7,2 Mo,
  photos en couleur tertiaire, § 4) et le total les compte (`dataBytes + tilesBytes` d'aujourd'hui, plus les photos :
  « 9,4 Mo » au lieu de « 7,4 Mo », aperçu `08-sauvegarde-actuel.png`). « Sans les cartes hors ligne : 2,1 Mo ».
- Variante B (aperçu `08-sauvegarde-B.png`) : les photos comptent dans « Traces et waypoints » (« 2,1 Mo », « dont 4
  photos (2,0 Mo) » sous son nom) ; pas de sauvegarde légère sans photos.
- **Format 3** pour une sauvegarde qui couvre `photos` : une version d'avant lit une rubrique inconnue comme « Ce fichier
  n'est pas une sauvegarde ToolMap » ; le format 3 lui fait dire « … mettez l'application à jour ». Sans photos, le
  format reste 1 ou 2.
- `photos` ne se restaure qu'avec `database` (case grisée sinon) : des fichiers sans leur ligne seraient effacés.
  `database` restaurée sans `photos` : les lignes dont le fichier manque montrent « Photo absente » (icône
  `broken_image`) et se suppriment à la main.
- `docs/specs/backup-format.md` § 1 à 3 est à compléter au moment du code.

## 12. Ménage et erreurs

- Fichier sans ligne de plus de 24 h dans `photos/` : effacé au démarrage (photo abandonnée, restauration partielle).
- Écriture d'une photo : fichier temporaire, puis renommage, puis ligne Room ; un échec efface le temporaire.
- Échecs prévus (`Problems.expected`) : image illisible, place pleine, appareil photo refusé ou occupé, sélecteur
  annulé, image de KMZ trop grande ; tout le reste est un bogue (`Problems.report`). Jamais de nom de fichier, de
  coordonnée ou de nom de waypoint dans un rapport (`ProblemScrubber`).

## 13. Tests

- JVM (`:core`) : bloc photo du groupe (écriture, lecture, bloc tronqué, version inconnue, image vide), réduction
  jusqu'au budget (sur une image de test), moyenne circulaire des directions (passage par 0°/360°), remappage des axes,
  `KmlWriter` et import KMZ (aller-retour, chemins refusés, tailles), sauvegarde format 3 (manifeste, rubrique
  `photos`, restauration sans `database` refusée).
- Robolectric (en `fr-FR`, virgule décimale) : migration Room 3 → 4 ; rendus de la fiche, du dialogue (clavier sorti
  compris), du viseur, de la visionneuse, de la feuille de partage et du dialogue d'envoi au groupe, clairs et sombres, à
  comparer aux aperçus validés.
- Émulateur (CI, `smoke.sh`) : l'application démarre ; à la main sur l'émulateur du poste : prendre une photo (caméra
  simulée), la voir, la partager, l'exporter en KMZ, la restaurer.

## 14. À vérifier sur un téléphone

Direction mesurée par la boussole (justesse, téléphone tenu droit, paysage, près d'une voiture), viseur, flash et prise
de vue sur plusieurs téléphones, poids réels des JPEG de 2048 px, poids et rendu des WebP d'Android (Skia) par rapport à
Pillow, position retirée ou non par le sélecteur de photos, comportement des messageries avec plusieurs photos et un
texte, KMZ ouvert par d'autres applications de cartes (dont AlpineQuest), envoi et réception d'une photo dans un groupe
réel.
