# Photos des waypoints (P41.14, proposition A10)

Statut : **conception du 2026-12-08, en attente des choix de l'utilisateur**. Rien n'est codé. Aperçus, questions et
rapport : `docs/previews/p41-waypoints/` (`index.html`, `questions.md`, `rapport.md`). Les numéros « Q1 », « Q2 »… de ce
document renvoient à `questions.md` ; la variante écrite ici est chaque fois celle que je recommande, à corriger selon
les réponses. Les deux gestes de la bibliothèque (A13) sont dans `docs/specs/library-create-purge.md`.

Paroles de l'utilisateur (2026-12-08, `docs/plan-propositions-2026-12.md` § 3.7) : « Et pouvoir partager le waypoints la
photo ».

## 1. Ce qui existe

- `Waypoint` (`core/…/track/TrackModel.kt`) : nom, `cmt`, `desc`, `src`, `links: List<GpxLink>`, symbole, dossier.
  Table Room `waypoints` (`TrackEntities.kt`, base `TrackDatabase` version 3).
- La **description existe déjà** : « + Ajouter une description » dans le dialogue du waypoint, texte montré par la fiche.
  Le « Un waypoint n'a ni photo ni note » du § 3.7 est donc vrai pour la photo, plus pour la note.
- Les **liens d'un GPX** (`<link href>`) sont lus, gardés (`linksJson`) et réécrits par `GpxWriter`, jamais montrés.
- Fiche d'un waypoint (`tracks/TappedItemSheet.kt`) : icône, nom, « 1020 m · 45.49000, 5.99000 », ⋮ (Partager, Exporter,
  Masquer, Supprimer), description, distance et cap, **Aller vers ce point**, tuiles « Alerte de proximité » et
  « Modifier ». Rendu actuel : `docs/previews/p41-waypoints/img/01-fiche-actuel.png`.
- « Partager » d'un waypoint : un fichier GPX dans la feuille d'Android (`TrackSharing.share`, `MapScreen.kt`).
  L'envoi au groupe passe par l'écran du partage (« Partager dans le groupe » ▸ « Un de mes waypoints ») et
  `SendToGroupDialog` (`share/GroupShares.kt`).
- Appareil photo : **CameraX 1.6.2 est déjà dans l'application** (lecture des QR codes) et la permission `CAMERA` déjà
  déclarée. Aucune dépendance nouvelle pour photographier.
- Boussole : `map/HeadingSensor.kt` (capteur de rotation, azimut magnétique du **haut** du téléphone) et
  `map/NorthOffsets.kt` (déclinaison par `GeomagneticField`).
- Image envoyée au groupe : `share/MemberPicture.kt` (photo du profil) réduit une image choisie, la tourne selon l'EXIF,
  l'encode sous une taille donnée en baissant la qualité, et décode prudemment l'image reçue (taille lue d'abord). Les
  photos des waypoints reprennent ces trois gestes.
- Points du groupe (P27, ADR-112, ADR-113, ADR-115) : message `POINT` avec un genre (`GroupItemKind`) et une forme
  (`GroupShape`, **12 Kio au plus**, `MAX_BYTES = 12 * 1024`), trame de 16 Kio, emplacement `rooms/<pièce>/b/w/p<id>`
  du serveur de 17 000 caractères (`firebase/database.rules.json`). Une version actuelle **lit un waypoint qui porte une
  forme et ignore la forme** (`GroupPoint.read` : refus au-delà de 12 Kio seulement ; `track()`, `sketch()`,
  `favoritesText()` rendent du vide pour un waypoint).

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
par waypoint pour la liste et la carte.

## 4. Fichiers et poids

- Dossier **privé** `filesDir/photos/` : exclu des sauvegardes d'Android comme le reste (`allowBackup=false`), effacé
  avec l'application, invisible des autres applications. Rien n'entre dans la galerie du téléphone sans geste de
  l'utilisateur (Q4 : « Enregistrer dans la galerie » dans la visionneuse).
- Photo gardée : **JPEG, grand côté 2048 px, qualité 85** (Q3), pixels tournés droits (EXIF `Orientation` = 1). Poids
  estimé 0,3 à 0,9 Mo (à mesurer sur téléphone : photos de 12 à 50 Mpx, 3 à 12 Mo à l'origine). 100 photos ≈ 50 Mo.
- EXIF écrit par ToolMap pour une photo de l'appareil photo : date, position (`GPSLatitude`…), altitude, direction
  (`GPSImgDirection`, `GPSImgDirectionRef = T`). Ces données partent avec la photo quand on la partage ou l'exporte (Q12,
  variante A : un waypoint partagé dit déjà où il est ; variante B : position retirée des copies qui sortent de
  ToolMap) ; jamais dans le groupe (§ 10 : la photo y est réencodée, sans EXIF).
- Vignettes : pas de fichier en plus ; décodage réduit (`inSampleSize` 8 : 256 px) et cache mémoire (`LruCache`, 8 Mo).
- Limites : 20 photos par waypoint ; une photo de plus de 64 Mpx ou illisible est refusée avec un message (« Cette image
  n'a pas pu être lue. »), comme pour la photo du profil.
- Le poids des photos s'affiche dans « Stockage hors ligne », sous la jauge (« Photos des waypoints : 48.0 Mo · 96 photos »,
  aperçu `11-stockage-menu.png`) ; pas de gestion à cet endroit.

## 5. Prendre une photo (Q2 : appareil photo dans ToolMap)

Entrées : vignette « + » de la fiche, ligne « Photos » du dialogue du waypoint (création ou modification), « Prendre une
photo » de la feuille « Ajouter une photo ». Un waypoint nouveau créé avec une photo est enregistré au retour du viseur.

Viseur plein écran (CameraX `Preview` + `ImageCapture`, aperçu `02-viseur.png`) :

- en haut : ✕, et la **direction** lue en continu (« 146° SE », flèche) ; si la boussole est imprécise
  (`SENSOR_STATUS_ACCURACY_LOW` ou `UNRELIABLE`) : « Boussole à calibrer : faites un 8 avec le téléphone » ;
- en bas : galerie, déclencheur, bascule avant / arrière ; après la prise : « Reprendre » · « Garder ».

Direction mesurée **au déclenchement** : moyenne circulaire des mesures de la dernière demi-seconde, axe de l'objectif
arrière (et non le haut du téléphone : matrice de rotation remappée par `SensorManager.remapCoordinateSystem(AXIS_X,
AXIS_Z)` pour un téléphone tenu droit, selon la rotation de l'écran en paysage), plus la déclinaison
(`NorthOffsets.declinationDegrees`). Objectif tourné de plus de 60° vers le sol ou le ciel : pas de direction (« vers le
sol ») — une photo de fleur n'a pas de cône. Objectif avant : pas de direction. Angle de champ : focale et taille du
capteur de la caméra choisie (`Camera2CameraInfo`), sinon 60°.

Lieu de la prise de vue : dernière position GPS si elle a moins de 30 s et une précision meilleure que 50 m, sinon
inconnu (le cône part alors du waypoint).

Appareil photo du téléphone (variante B de Q2) : `ACTION_IMAGE_CAPTURE` vers un fichier de ToolMap ; la direction ne
peut être lue qu'au retour, une fois le téléphone baissé : elle serait fausse, donc absente (`null`).

## 6. Choisir dans la galerie

Sélecteur de photos d'Android (`PickMultipleVisualMedia`, aucune permission, jusqu'à 10 photos d'un coup, rétroporté
jusqu'à Android 8 par les services Google Play ou par `ACTION_OPEN_DOCUMENT`). Chaque image est réduite et réencodée
comme au § 4. Date, lieu et direction viennent de l'EXIF s'ils y sont (`GPSImgDirection`) ; **Android retire souvent la
position des images passées par le sélecteur** : à vérifier sur téléphone. Sans direction, la photo n'a pas de cône ;
« Régler la direction » (visionneuse) la donne à la main (§ 7).

## 7. Fiche, dialogue, visionneuse

- **Fiche** (Q1, variante A, aperçu `01-fiche-A.png`) : sous la ligne du nom, une **bande de vignettes** de 76 dp
  (coins de 12 dp ; trois photos et « + » tiennent sur un écran de 360 dp, la bande défile au-delà), la première à
  gauche, la direction en petit sur chaque vignette (« 146° »), une vignette « + » en dernier ; toucher une vignette
  ouvre la visionneuse. Sans photo, la fiche gagne une 3e tuile « Photo » à côté
  d'« Alerte de proximité » et « Modifier » : sa hauteur ne change pas.
- **Liens** (GPX) : sous la description, une ligne par lien `http(s)` (texte du lien, sinon adresse ; domaine en
  dessous) ; le toucher ouvre le navigateur. Les autres schémas ne sont pas montrés.
- **Dialogue du waypoint** (aperçu `02-dialogue.png`) : ligne « Photos » sous la position, au-dessus de la
  description : vignettes de 56 dp et « + Ajouter une photo », qui ouvre la feuille « Ajouter une photo » (Prendre une
  photo · Choisir dans la galerie).
- **Visionneuse** (aperçu `03-visionneuse.png`) : fond noir, photo entière, glisser pour passer à la suivante, pincer
  pour zoomer ; en haut ←, le nom du waypoint et « Photo 1 sur 3 » dessous, ⋮ (Partager cette photo, Enregistrer dans
  la galerie, Mettre en premier, Régler la direction, Supprimer la photo) ; en bas la date (« 21 oct. 2026 à
  10:42 »), la direction (« Direction 146° SE », « Notée par la boussole · fiable ») et **Voir sur la carte**, qui
  ferme la visionneuse sur le cône de cette photo.
- « Régler la direction » : la carte centrée sur l'origine de la photo, le cône à faire tourner d'un doigt, ✓ pour
  garder (`bearingQuality = SET_BY_HAND`). **À montrer en aperçu avant d'être codé** (pas dessiné ici).
- Suppression d'un waypoint : la question existante dit aussi « et ses 3 photos ».

## 8. Cône sur la carte (Q5, Q6)

- Variante A (Q5) : une **pastille d'appareil photo** (14 dp) sur l'icône d'un waypoint qui a des photos ; les cônes de
  ses photos apparaissent quand le waypoint est choisi (fiche ouverte), celui de la photo affichée en plus foncé.
- Dessin : couche `SymbolLayer` sous les icônes des waypoints, une image de cône (secteur de l'angle de champ, 64 dp de
  long, couleur du symbole du waypoint à 35 %, bord à 70 %), `iconRotationAlignment(MAP)` et `iconPitchAlignment(MAP)`
  comme les flèches des traces (`map/TrackOverlay.kt`), rotation = direction. Taille fixe à l'écran : le cône garde la
  même longueur à tous les zooms. Trois images préparées (40°, 60°, 80°) suffisent.
- Origine (Q6, variante A) : le **lieu de la prise de vue**, s'il est connu, sinon le waypoint. À plus de 30 m du
  waypoint, un trait pointillé relie l'origine au waypoint (photo d'un sommet prise de la vallée).
- Les points du groupe qui portent une photo avec une direction ont la même pastille et le même cône.

## 9. Partager hors de ToolMap (Q7, Q8)

« Partager » (⋮ de la fiche, menu de la liste) ouvre une feuille (aperçu `05-partage-A.png`) :

| Ligne | Sous-titre | Ce qui part |
|---|---|---|
| **Photos et position** | « Pour une messagerie : les photos, le nom et les coordonnées » | `ACTION_SEND_MULTIPLE`, `image/jpeg`, copies dans `cache/exports/` nommées d'après le waypoint (`Les_Trois_Tetes-1.jpg`) ; texte : nom, coordonnées au format choisi, altitude, description |
| **Fichier KMZ** | « Pour une autre application de cartes, avec les photos » | `doc.kml` + `files/*.jpg` (§ 9.1) |
| **Fichier GPX** | « Sans les photos » | ce qui part aujourd'hui |
| **Envoyer au groupe** | « Le point et une photo réduite » | `SendToGroupDialog` (§ 10) ; seulement dans un groupe |

Un waypoint sans photo garde le geste d'aujourd'hui (GPX directement), avec « Envoyer au groupe » en plus dans un
groupe.

### 9.1 KMZ

- `KmlWriter` nouveau dans `:core` (il n'existe qu'un lecteur, `KmlReader`) : un `Placemark` par waypoint, `description`
  en `CDATA` avec la description et `<img src="files/<nom>.jpg" width="480"/>` par photo, `ExtendedData`
  `toolmap:photoBearing` (« 146 ») ; la direction est aussi dans l'EXIF de chaque JPEG.
- « Exporter » (⋮ de la fiche, export de dossier) propose GPX ou KMZ quand il y a des photos.
- Import d'un KMZ : `TrackImporter` lit déjà le KML du KMZ en flux ; il lit en plus les images que les `<img src>`
  désignent (chemin relatif dans l'archive, sans `..`, JPEG, PNG ou WebP, 20 Mo par image, 200 Mo en tout) et les joint
  au waypoint (`source = IMPORT`). Aller-retour testé : export ToolMap ▸ import ToolMap = mêmes photos et directions.
- GPX + photos dans un `.zip` (variante B de Q8) : liens relatifs `<link href="photos/…jpg"><type>image/jpeg</type>`.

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
  480 px puis 400, 320, 240, qualité de 60 à 20, jusqu'à tenir dans **11,5 Kio** (place gardée pour l'en-tête et des
  champs futurs, sous les 12 Kio de `GroupShape.MAX_BYTES`). Mesures (`tools/photos/group-photo-size.py`, rapport § 3) :
  avec cette règle, une photo ordinaire part à 450 ou 480 px (qualité 20 à 60), une photo d'herbe ou de gravier
  à 240 px seulement (aperçu `07-qualite.png`). L'AVIF ferait mieux (512 px pour l'herbe), mais `Bitmap.CompressFormat`
  n'a pas d'AVIF et Android ne le décode qu'à partir de la version 12.
- Une photo par point : la première, ou celle choisie dans le dialogue d'envoi (aperçu `06-groupe-A.png` : interrupteur
  « Joindre la photo », vignette, « Réduite pour le groupe · 480 × 360 · 11 Ko », « Choisir une autre photo »).
- **Compatibilité** : une version d'avant lit le point et ignore la forme d'un waypoint (§ 1) ; elle montre le
  waypoint sans photo. Aucune nouvelle règle du serveur (17 000 caractères suffisent). Un bloc illisible reçu donne un
  waypoint sans photo (`Problems.expected("group.point.photo", e)`).
- Réception : décodage prudent comme `MemberPicture.decode` (taille lue d'abord, image de plus de 1024 px décodée
  réduite) ; feuille du point (`GroupItemSheet`) avec la photo en haut (aperçu `06-groupe-recu.png`) ; « Garder dans mes
  waypoints » garde la photo (`source = GROUP`, fichier `.webp`) **et le symbole**, que `keepShare` oublie aujourd'hui.
- Limite (Q10, variante A) : **10 points avec photo par membre** à la fois ; au-delà, « Déjà 10 photos dans le groupe :
  retirez-en une, ou envoyez sans photo. » Raison : chaque point avec photo pèse ≈ 17 Ko sur le serveur, relus par
  chaque téléphone à chaque connexion (flux SSE de `rooms/<pièce>/b`), et un événement de plus de 8 Mo n'est pas lu
  (`ServerSentEvents.MAX_EVENT_BYTES`) : la pièce deviendrait illisible vers 480 points avec photo. 20 membres × 10 =
  200 points ≈ 3,4 Mo.
- Variante B de Q9 (photo meilleure en plusieurs messages) : nouveau genre de message, ignoré par les versions
  d'avant, plusieurs emplacements du serveur par photo, et 60 à 150 Ko relus à chaque connexion par photo : déconseillé.

## 11. Sauvegarde (Q11)

- Rubrique nouvelle **`photos`** : chemins `photos/*.jpg` et `photos/*.webp` (un niveau de dossier, règle actuelle),
  emplacement `filesDir/photos/`, entrées non compressées (déjà du JPEG). Ligne à part dans « Données et réglages »,
  sous « Traces et waypoints » : « Photos · 48.0 Mo », cochée par défaut (aperçu `08-sauvegarde-A.png` ; « Photos des
  waypoints » ne tient pas sur une ligne à côté du poids). La jauge et le total comptent les photos (« Données 3.3 Mo ·
  Photos 48.0 Mo »).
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
- Robolectric : migration Room 3 → 4 ; rendus de la fiche, du dialogue, de la visionneuse, de la feuille de partage et
  du dialogue d'envoi au groupe, à comparer aux aperçus validés.
- Émulateur (CI, `smoke.sh`) : l'application démarre ; à la main sur l'émulateur du poste : prendre une photo (caméra
  simulée), la voir, la partager, l'exporter en KMZ, la restaurer.

## 14. À vérifier sur un téléphone

Direction mesurée par la boussole (justesse, téléphone tenu droit, paysage, près d'une voiture), viseur et prise de vue
sur plusieurs téléphones, poids réels des JPEG de 2048 px, poids et rendu des WebP d'Android (Skia) par rapport à Pillow,
position retirée ou non par le sélecteur de photos, comportement des messageries avec plusieurs photos et un texte, KMZ
ouvert par d'autres applications de cartes (dont AlpineQuest), envoi et réception d'une photo dans un groupe réel.
