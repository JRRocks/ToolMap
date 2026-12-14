# Photos des waypoints (P41.14, proposition A10)

Statut : **conception du 2026-12-08 ; choix de l'utilisateur du 2026-12-09 (Q1 à Q16) et du 2026-12-12 (Q17 à Q20)
appliqués**. Rien n'est codé. Aperçus, questions et rapport : `docs/previews/p41-waypoints/` (`index.html`,
`questions.md`, `rapport.md`). Les numéros « Q1 », « Q2 »… de ce document renvoient à `questions.md` ; la variante
écrite ici est la variante choisie. Les aperçus redessinés le 2026-12-12 pour ces choix, et ceux des états qu'ils
rendent réels, attendent d'être validés (question V2 de `questions.md`). Les deux gestes de la bibliothèque (A13) sont
dans `docs/specs/library-create-purge.md`.

Les aperçus sont dessinés sur les captures de l'application réelle (APK 0.4.293, émulateur, 411 × 914 dp, en français :
`docs/previews/p41-captures/`) et suivent une seule histoire : votre position au centre de Chamonix (position de
l'émulateur), le waypoint « Aiguille du Midi » (3842 m) et ses trois photos, un point « Crevasse ouverte » envoyé au
groupe par le téléphone « Pixel 8 ». Les nombres de l'interface s'écrivent comme l'application les écrit (`formatBytes` :
virgule décimale, « Ko » = 1000 octets, entier) ; les coordonnées gardent le point (5 décimales dans la fiche, 6 dans le
dialogue). Les limites du code sont en Kio (1024 octets) : elles ne s'affichent jamais.

Paroles de l'utilisateur (2026-12-08, `docs/plan-propositions-2026-12.md` § 3.7) : « Et pouvoir partager le waypoints la
photo ».

Réponses de l'utilisateur du 2026-12-09, transmises par la session maître, recopiées telles quelles : Q1 « a, bande de
vignettes » ; Q2 « b, appareil du téléphone » ; Q3 « b, l’original, 3 à 12 Mo » ; Q4 « pas de choix — Prise avec l'app
photo du téléphone, donc dossier dans la gallerie » ; Q5 « a, pastille, cônes au toucher — Les côtes apparaise à un
certain zoom, 17 » ; Q6 « a, lieu de prise de vue » ; Q7 « a, feuille à quatre lignes » ; Q8 « a, fichier KMZ avec les
photos » ; Q9 « a, petite photo dans le point » ; Q10 « a, 10 par membre » ; Q11 « a, ligne « Photos » à part » ; Q12
« a, oui, avec leur position » ; Q13 à Q16 : `library-create-purge.md`. Ma lecture de la note de Q5 : les cônes
apparaissent à partir du zoom 17 (Q18).

Réponses de l'utilisateur du 2026-12-12 (3e page de choix), transmises par la session maître, recopiées telles quelles :
Q17 « b, rien que le lien » ; Q17 bis « a, album « ToolMap » » ; Q18 « a, au toucher, dès le zoom 17 » ; Q19 « a, rien
d’autre que la photo » ; Q20 « a, l’écran après chaque photo » ; pour les images refaites après le 9 décembre, « a, oui,
c’est bon ». Q17 B n'est pas la variante que je recommandais (une copie réduite, A) : ce document en tire les
conséquences (§ 3, 4, 6, 7, 9 à 14).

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
  déclarée. Les photos des waypoints passent par l'appareil photo du téléphone (Q2 B), pas par CameraX ; mais une
  application qui déclare `CAMERA` sans l'avoir obtenue se voit refuser `ACTION_IMAGE_CAPTURE` (`SecurityException`) :
  § 5.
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

1. Joindre des photos à un waypoint : prises avec **l'appareil photo du téléphone**, rangées dans la galerie (album
   « ToolMap », Q17 bis A), leur direction donnée **au retour** dans ToolMap (écran « Direction de la photo », Q20 A) ;
   ou choisies dans la galerie (Q2 B, Q4). ToolMap n'en garde que le lien (Q17 B).
2. Les montrer : bande de vignettes dans la fiche (Q1 A), visionneuse plein écran.
3. Dessiner la direction en **cône** sur la carte (Q5 A, Q6 A), à partir du zoom 17, quand on touche le waypoint
   (Q18 A).
4. Les partager : hors de ToolMap, les originaux par la feuille d'Android (Q7 A, Q8 A, Q12 A), et avec le groupe,
   réduites dans le point (Q9 A, Q10 A).
5. Les sauvegarder et les restaurer (Q11 A), les exporter et les importer (KMZ).
6. Montrer enfin les liens d'un GPX dans la fiche.

## 3. Modèle

`:core`, `fr.toolmap.core.track.WaypointPhoto` (logique pure, testée sur la JVM) :

| Champ | Type | Sens |
|---|---|---|
| `id` | `Long` | clé |
| `waypointId` | `Long` | waypoint propriétaire |
| `order` | `Int` | rang dans la bande ; 0 = première photo (celle envoyée au groupe par défaut) |
| `galleryUri` | `String?` | l'original dans la galerie (`content://media/…`, ou l'adresse que rend le sélecteur de photos, § 6) ; `null` pour une image qui n'a jamais été dans la galerie (reçue du groupe, importée d'un KMZ), ou dont l'adresse ne vaut plus (sauvegarde d'une autre galerie, § 11) |
| `galleryName` | `String?` | nom de l'original dans la galerie (`DISPLAY_NAME`) : la visionneuse le montre quand ToolMap ne lit plus l'original (§ 11) ; sur Android 8 et 9, sert avec `bytes` à reconnaître l'original après une restauration (§ 11) |
| `galleryAccess` | `enum` | ce que ToolMap peut faire de l'original : `OWNED` (entrée créée par ToolMap pour une photo prise depuis ToolMap : il la lit sans permission, ménage des entrées en attente, § 12 ; il n'y écrit rien d'autre, Q19 A, § 4.4), `GRANTED` (photo choisie dans la galerie : lue par un droit gardé, § 6), `LOST` (il ne la lit plus : lien rendu par une restauration, ou droit retiré par Android ; « Dans la galerie », § 11), `GONE` (l'original a quitté la galerie ; « Effacée », § 4.3), `NONE` (pas d'original dans la galerie) |
| `file` | `String?` | image gardée par ToolMap dans `filesDir/photos/` (UUID et l'extension de l'image), **seulement quand il n'y a pas d'original lisible dans la galerie** : photo reçue du groupe (480 px, `.webp`), image d'un KMZ importé, original rendu par une restauration (§ 11) ; `null` pour une photo de la galerie, dont ToolMap ne garde que le lien (Q17 B, § 4.2) |
| `widthPx`, `heightPx`, `bytes` | `Int`, `Int`, `Long` | de l'original (de l'image gardée quand il n'y a qu'elle), lus à l'ajout |
| `takenAtMillis` | `Long?` | prise de vue (EXIF `DateTimeOriginal`, sinon date de la galerie) |
| `originLat`, `originLon` | `Double?` | lieu de la prise de vue, s'il est connu (Q6, § 5) |
| `bearingDeg` | `Double?` | direction de prise de vue, degrés **vrais** (nord géographique), sens horaire ; `null` inconnue |
| `bearingQuality` | `enum` | `AIMED` (visée avec le téléphone au retour), `AIMED_ROUGH` (boussole à calibrer), `SET_BY_HAND`, `FROM_EXIF` |
| `fovDeg` | `Double?` | angle de champ du côté horizontal de la photo : EXIF `FocalLengthIn35mmFilm` (équivalence par la diagonale de 43,3 mm : 26 mm donnent 67° sur la largeur d'une photo 4:3, 53° sur celle d'une photo en hauteur), sinon 60° |
| `source` | `enum` | `PHONE_CAMERA`, `GALLERY`, `IMPORT`, `GROUP` |

Room : table `waypoint_photos`, clé étrangère vers `waypoints` (`CASCADE`), index `waypointId` ; base **version 4**,
`AutoMigration(3, 4)` (table ajoutée seulement). `Waypoint` ne change pas : GPX, partage et tests existants restent
identiques ; `TrackRepository` gagne `photos(waypointId)`, `addPhoto`, `removePhoto`, `movePhoto`, et un nombre de photos
par waypoint pour la liste et la carte (pastille, § 8).

## 4. Où sont les photos, ce qu'elles pèsent

### 4.1 L'original, dans la galerie (Q3 B, note de Q4, Q17 bis A)

- Une photo prise depuis ToolMap est écrite par l'appareil photo du téléphone dans une entrée de la galerie **créée par
  ToolMap** (§ 5) : `MediaStore.Images`, `RELATIVE_PATH = DCIM/ToolMap`, nom `ToolMap_AAAAMMJJ_HHMMSS.jpg`. C'est
  l'album « **ToolMap** » de la galerie (aperçu `14-galerie.png`, schéma : la galerie change d'un téléphone à l'autre).
  Elle y reste à sa pleine qualité (3 à 12 Mo ; les aperçus prennent l'exemple de 4000 × 3000 · 3,6 Mo), visible des
  autres applications et des sauvegardes du téléphone, et y reste si ToolMap est désinstallé.
- Une photo choisie dans la galerie reste où elle était (« Appareil photo » pour le panneau des aperçus).
- Le dossier, **Q17 bis A** (réponse du 2026-12-12 : « a, album « ToolMap » ») : l'album « ToolMap » (`DCIM/ToolMap`),
  où l'on retrouve d'un coup d'œil les photos des waypoints (aujourd'hui ToolMap ne met rien dans la galerie :
  `14-galerie-actuel.png`). La note de Q4, « dossier dans la gallerie », se lisait aussi « le dossier de l'appareil
  photo » (`DCIM/Camera`, B, aperçu `14-galerie-B.png`) : non retenu. C'est ToolMap qui choisit le dossier
  (`EXTRA_OUTPUT`). Une application de sauvegarde en ligne peut ne prendre d'office que le dossier de l'appareil photo
  (Google Photos sauvegarde les autres dossiers quand on les coche) : l'album « ToolMap » est peut-être à cocher ; à
  vérifier (§ 14).
- Permissions : dès Android 10, créer une entrée de la galerie, puis la lire et la changer, ne demande aucune permission
  à l'application qui l'a créée ; **Android 8 et 9** (`minSdk` 26) demandent `WRITE_EXTERNAL_STORAGE`
  (`maxSdkVersion="28"`), demandée au premier ajout, qui donne aussi la lecture de toute la galerie. Après une
  réinstallation (Android 11 et plus), ToolMap ne possède plus les entrées qu'il avait créées et ne les lit plus sans
  `READ_MEDIA_IMAGES`, qu'il ne demande pas ; comme il n'en garde aucune copie (Q17 B), ce qu'il montre alors est au
  § 11 ; « Ouvrir dans la galerie » marche encore (c'est la galerie qui lit). À vérifier sur téléphone.

### 4.2 Ce que ToolMap garde : rien que le lien (Q17 B)

- Réponse du 2026-12-12 : « b, rien que le lien ». D'une photo de la galerie, ToolMap ne garde **que le lien**
  (`galleryUri`) et ce qu'il en sait (direction, lieu, date, taille, poids : § 3) : **aucune copie**, aucune place prise
  en double sur le téléphone. Il lit l'original chaque fois qu'il en a besoin : vignettes, visionneuse, partage, KMZ,
  photo envoyée au groupe, sauvegarde (aperçus `14-galerie-effacee-B.png`, `14-sauvegarde-originaux.png`). Non
  retenues : une copie réduite de 2048 px, que je recommandais (A, aperçu `14-galerie-effacee-A.png`), et une copie
  entière (C).
- Ce qu'il en coûte (la question le disait, sauf la limite du nombre de droits, § 6) :
  - un original effacé de la galerie, ou retiré du téléphone par une application de sauvegarde en ligne, est perdu pour
    ToolMap : la vignette dit « Effacée » (§ 4.3) ;
  - une photo choisie dans la galerie n'est lue que par un droit qu'Android garde pour ToolMap, en nombre limité (§ 6) ;
  - après une réinstallation, ToolMap ne lit plus les originaux : sa sauvegarde les lui rend, dans son dossier privé, où
    ils prennent une seconde fois leur place, sinon il faut les choisir de nouveau dans la galerie (§ 11) ;
  - la sauvegarde de ToolMap contient les originaux, 3 à 12 Mo chacun (§ 11).
- Le dossier **privé** `filesDir/photos/` ne garde que les images **sans original lisible dans la galerie** : photos
  reçues du groupe (480 px, WebP, § 10), images d'un KMZ importé (§ 9.1), originaux rendus par une restauration (§ 11) ;
  elles ne vont jamais dans la galerie (Q19 A, § 4.4). Il est exclu des sauvegardes d'Android comme le reste
  (`allowBackup=false`) et effacé avec l'application.
- **EXIF** : l'appareil photo écrit la date, souvent la position (selon son réglage), presque jamais la direction
  (certaines applications d'appareil photo écrivent `GPSImgDirection`, que ToolMap lit : § 5). ToolMap n'écrit rien dans
  l'original (Q19 A, § 4.4).
- Vignettes : décodage réduit de l'original (`ContentResolver.loadThumbnail` dès Android 10, qui profite des vignettes
  de la galerie, sinon `inSampleSize`) ou de l'image gardée, cache mémoire (`LruCache`, 8 Mo).
- Limites : 20 photos par waypoint ; une photo de plus de 64 Mpx ou illisible est refusée avec un message (« Cette image
  n'a pas pu être lue. »), comme pour la photo du profil.
- Le poids des images gardées par ToolMap (`file`) s'affiche dans « Stockage hors ligne », sous la jauge du téléphone :
  une part de la jauge et une ligne de légende sous « Tuiles de ToolMap : 7,9 Mo · 4 cartes », par exemple « **Photos
  des waypoints : 22 Ko · 2 photos** » pour deux photos reçues du groupe et gardées ; pas de ligne quand ToolMap n'en
  garde aucune, et pas de gestion à cet endroit. Les originaux de la galerie n'y comptent pas : dans l'histoire des
  aperçus, les 4 photos sont dans la galerie, et la ligne n'y est pas (aperçu `11-stockage-menu.png`, redessiné le
  2026-12-12). **Couleur des photos** dans toutes les jauges (stockage, sauvegarde) : la couleur tertiaire du thème
  (`colorScheme.tertiary`, brun `#9A5B1E` en clair), jamais le turquoise des cartes hors ligne.

### 4.3 Quand l'original quitte la galerie

Effacé à la main, ou retiré du téléphone par une application de sauvegarde en ligne qui « libère de l'espace » (la photo
n'est plus qu'en ligne). ToolMap le voit quand il montre la photo (fiche, visionneuse) et au ménage du démarrage
(§ 12) : `ContentResolver.query` sur `galleryUri` ne rend rien. Il ne le vérifie que pour les originaux qu'il lit
(`OWNED`, `GRANTED`) : un original qu'il ne lit plus (`LOST`, § 11) ne se voit pas, et ne passe donc jamais pour effacé.
Alors (Q17 B, aperçus `14-galerie-effacee-B.png` et `14-galerie-effacee-B-visionneuse.png`) :

- la photo passe à `GONE` ; sa vignette dit « **Effacée** » (icône `broken_image`), son cône disparaît ; sa direction,
  son lieu et sa date restent dans la base ;
- la visionneuse montre, à la place de la photo, « Photo effacée de la galerie », et dessous « Choisir de nouveau dans
  la galerie… » (la même photo, remise sur le téléphone depuis la sauvegarde en ligne, ou une autre : elle reprend la
  direction, le lieu et la date gardés) et « Retirer du waypoint » ; son ⋮ perd « Partager cette photo » et « Ouvrir
  dans la galerie » ;
- partage, KMZ et envoi au groupe ne comptent et n'emportent que les photos lisibles (« Avec les 2 photos · 7,2 Mo ») ;
  le dialogue d'envoi au groupe ne la propose pas (§ 10) ;
- `GONE` se revérifie à chaque affichage : une photo remise de la corbeille de la galerie redevient visible si elle a
  gardé son adresse (à vérifier, § 14).

La copie réduite de Q17 A, non retenue, aurait pris le relais (aperçu `14-galerie-effacee-A.png`).

### 4.4 Ce que ToolMap écrit dans la galerie : rien d'autre que la photo (Q19 A)

Réponse du 2026-12-12 : « a, rien d’autre que la photo » (aperçu `15-ecrit-A.png` ; aujourd'hui, ToolMap n'écrit rien
dans la galerie : `14-galerie-actuel.png`). Dans la galerie, ToolMap n'écrit que la photo prise, que l'appareil photo
écrit lui-même dans l'entrée créée par ToolMap (note de Q4) :

- ToolMap ne touche jamais à l'original : la direction et le lieu de la prise de vue restent dans sa base (`bearingDeg`,
  `originLat`, `originLon`) et ne sont écrits que dans les copies qu'il partage ou exporte (`cache/exports/`, KMZ : § 9,
  Q12 A). Une photo partagée depuis la galerie, hors de ToolMap, ne porte que ce que l'appareil photo y a mis, selon son
  propre réglage de position.
- Les images d'un KMZ importé et les originaux rendus par une restauration restent dans le dossier privé de ToolMap
  (`filesDir/photos/`, image entière) : après une réinstallation, une photo prise depuis ToolMap peut donc être à la
  fois dans la galerie et dans ce dossier (§ 11).
- Jamais rien dans une photo choisie dans la galerie, et rien dans le groupe (§ 10 : la photo y est réencodée, sans
  EXIF).

Non retenues : B, les images d'un KMZ importé et les photos restaurées mises dans l'album (aperçu `15-ecrit-B.png`) ; C,
comme B, avec la direction et le lieu écrits dans l'original (aperçu `15-ecrit-C.png`).

## 5. Prendre une photo (Q2 B : l'appareil photo du téléphone)

Entrées : vignette « Ajouter » de la fiche, tuile « Photo » d'une fiche sans photo, bloc « Photos » ou ligne « Ajouter
une photo » du dialogue du waypoint (création ou modification), « **Prendre une photo** · Appareil photo du téléphone,
puis la direction » de la feuille « Ajouter une photo » (aperçu `02-ajout.png`). La photo d'un waypoint nouveau attend
« Enregistrer » (réponse de l'utilisateur du 2026-12-13, « Waypoints 22 : a ») : elle reste dans le fichier de ToolMap
et n'est versée dans l'album qu'à « Enregistrer » ; « Annuler » l'efface, rien ne reste dans la galerie.

1. **Permission** : ToolMap déclare déjà `CAMERA` (QR codes) ; Android refuse alors `ACTION_IMAGE_CAPTURE` tant qu'elle
   n'est pas accordée. ToolMap la demande d'abord, comme pour les QR codes ; refusée : « Sans l'appareil photo, ajoutez
   une photo de la galerie. » (`Problems.expected`).
2. ToolMap prépare un fichier à lui (`cache/camera/`, donné par un `FileProvider`) et lance l'appareil photo du
   téléphone (`ActivityResultContracts.TakePicture`, c'est-à-dire `MediaStore.ACTION_IMAGE_CAPTURE` avec
   `EXTRA_OUTPUT` = ce fichier et le droit d'y écrire). L'application d'appareil photo est celle du téléphone : ses
   réglages, son zoom, son flash, ses modes (choix de l'utilisateur : les meilleures photos du téléphone). Une entrée
   de la galerie en attente n'est jamais confiée à l'appareil photo (§ 14, essai du 2026-12-13).
3. Retour : fichier non vide, ToolMap le verse dans la galerie (entrée de l'album « ToolMap » créée avec
   `IS_PENDING = 1`, octets copiés, `IS_PENDING = 0`, fichier effacé) : la photo est dans la galerie ; un appareil
   photo qui a écrit la photo mais répond « annulé » la donne quand même. Fichier vide et annulé : le fichier est
   effacé, la fiche revient telle quelle. Réussi mais fichier vide (une application qui n'honore pas `EXTRA_OUTPUT`),
   ou galerie qui refuse l'entrée : « L'appareil photo n'a pas enregistré de photo. » (`Problems.expected`).
4. ToolMap lit l'EXIF (date, position, orientation, `FocalLengthIn35mmFilm`, `GPSImgDirection` s'il y est), lit la
   taille et le poids de l'original (Q17 B : pas de copie), puis ouvre « **Direction de la photo** » (Q20 A).

**Direction de la photo** : un outil sur la carte, comme « Enregistrer une zone » (son bandeau, son bouton principal,
ses + et − 12 dp au-dessus de la feuille). C'est un écran nouveau, choisi le 2026-12-12 (Q20 A : « a, l’écran après
chaque photo ») : le texte de Q2 B, choisi, disait que la direction lue au retour « serait fausse » et qu'elle « se
règle alors à la main, photo par photo ». Cet écran ne note pas la direction d'office, une fois le téléphone baissé : il
suit la boussole dès qu'il s'ouvre, mais on vise de nouveau, exprès, et seul « Garder la direction » la note.

- Il s'ouvre après chaque photo prise (aperçu `02-direction.png`) ; ✕ le ferme. Non retenue : Q20 B, pas d'écran après
  la photo, qui revenait sans direction (aperçu `02-retour-B.png`). « Régler la direction » (⋮ de la visionneuse, aperçu
  `03-visionneuse-menu.png`) ouvre aussi cet écran plus tard (dernier point ci-dessous).

L'écran :

- La carte, centrée sur le **lieu de la prise de vue** : la position de l'EXIF si elle y est, sinon votre position si
  elle a moins de 30 s et une précision meilleure que 50 m, sinon le waypoint ; au zoom où elle était si la carte y dit
  17 ou plus, sinon au zoom 17 (caméra à `mapping.toCameraZoom(17.0)`, le mapping de la carte, § 8). L'écran dessine le
  cône de la photo **à tout zoom**, même si l'on dézoome ensuite : c'est l'outil, pas la couche des cônes du § 8. Le
  cône de la photo en foncé, et, à plus de 30 m du waypoint, le pointillé et le petit rond du lieu de la prise de vue
  (Q6 A). L'aperçu montre une photo 4 d'« Aiguille du Midi », prise au centre de la carte des captures (45.87754,
  6.88596, 3760 m), vers le sommet : 45° NE.
- Bandeau « Direction de la photo », ? (aide) et ✕ ; dessous la vignette (96 × 72 dp), la direction en grand (« 45° NE »
  dans l'aperçu, points cardinaux de l'application), une ligne d'état (« Suit la boussole du téléphone », icône de
  boussole), l'aide « Visez ce que montre la photo, comme pour la prendre, puis touchez « Garder la direction ». Ou
  tournez le cône d'un doigt ; ✕ garde la photo sans direction. », et le bouton « **Garder la direction** ».
- Le cône **suit la boussole** : l'axe de l'objectif arrière quand le téléphone est tenu droit (matrice de rotation
  remappée par `SensorManager.remapCoordinateSystem(AXIS_X, AXIS_Z)`, selon la rotation de l'écran), le haut du
  téléphone quand il est tenu à plat (incliné de moins de 45°), plus la déclinaison (`NorthOffsets.declinationDegrees`),
  moyenne circulaire de la dernière demi-seconde (`map/HeadingSensor.kt`). On vise ce que montre la photo, quelques
  secondes après l'avoir prise, au même endroit.
- Boussole imprécise (`SENSOR_STATUS_ACCURACY_LOW` ou `UNRELIABLE`) : la ligne d'état devient « Boussole à calibrer :
  faites des huit avec le téléphone » (icône `compass_calibration`, jaune) ; gardée ainsi, `bearingQuality =
  AIMED_ROUGH`.
- Un doigt qui tourne autour du lieu de la prise de vue fait tourner le cône : il ne suit plus la boussole, la ligne
  d'état dit « Réglée à la main » ; la toucher le remet sur la boussole.
- « Garder la direction » : `AIMED` (ou `AIMED_ROUGH`, `SET_BY_HAND`), gardée par ToolMap, jamais écrite dans l'original
  (Q19 A, § 4.4), retour à la fiche. ✕ ou retour d'Android : la photo est gardée **sans direction** (pas de cône ;
  « Régler la direction » plus tard).
- Une photo dont l'EXIF porte déjà une direction (rare) : l'écran s'ouvre sur elle, « Lue dans la photo »
  (`FROM_EXIF`), le cône fixe ; toucher la ligne d'état le met sur la boussole.
- « Régler la direction » (⋮ de la visionneuse) ouvre le même écran pour une photo déjà gardée, le cône à sa direction
  et réglé à la main : la boussole n'a de sens que sur le lieu de la prise de vue.

L'appareil photo dans ToolMap (variante A de Q2 : viseur, direction notée au déclenchement, aperçus `02-viseur*.png`)
et la variante C (les deux appareils, `02-ajout-C.png`) ne sont pas retenus.

## 6. Choisir dans la galerie

Sélecteur de photos d'Android (`PickMultipleVisualMedia`, aucune permission, jusqu'à 10 photos d'un coup, rétroporté
jusqu'à Android 8 par les services Google Play ou par `ACTION_OPEN_DOCUMENT`). Ligne de la feuille « Ajouter une
photo » : « Choisir dans la galerie · Jusqu'à 10 photos ; leur direction est souvent inconnue ». L'original reste où il
est ; ToolMap garde le droit de le relire (`takePersistableUriPermission`, `galleryAccess = GRANTED`) : c'est par ce
droit seul qu'il le montre ensuite (Q17 B, pas de copie). Android limite le nombre de ces droits gardés par une
application (128 jusqu'à Android 10, 512 ensuite, pour les documents ; le sélecteur de photos peut avoir sa propre
règle : à vérifier, § 14) et retire les plus anciens au-delà : la photo passe alors « Dans la galerie » (`LOST`, § 11),
et « Choisir de nouveau dans la galerie… » la relie. Les photos prises depuis ToolMap ne prennent aucun de ces droits
(`OWNED`). Date, lieu et direction viennent de l'EXIF s'ils y sont (`GPSImgDirection`, `FROM_EXIF`) ; **Android efface
la position et la direction des images choisies** par une application sans `ACCESS_MEDIA_LOCATION` (vu sur l'émulateur le
2026-12-14 : direction 0 sans référence, position 0, 0), et ToolMap ne la demande pas (réponse de l'utilisateur du
2026-12-14, « Waypoints 23 : a ») : ces valeurs effacées comptent comme absentes. Pas d'écran de direction (la photo
peut être ancienne et prise ailleurs) : sans direction, la photo n'a pas de cône ; « Régler la direction » (visionneuse)
la donne à la main.

## 7. Fiche, dialogue, visionneuse

- **Fiche** (Q1 A, aperçu `01-fiche-A.png`, sombre `01-fiche-sombre.png`) : la fiche reste **modale, sur la carte
  voilée** comme aujourd'hui ; les cônes du waypoint sont dessinés sur la carte, sous le voile, à partir du zoom 17
  (§ 8). Sous la ligne du nom, une **bande de vignettes** de 72 dp, à 8 dp l'une de l'autre (coins de 12 dp ; trois
  photos et « Ajouter » tiennent sur un écran de 411 dp, la bande défile au-delà), la première à gauche, la direction en
  petit sur chaque vignette (flèche et « 240° », rien pour une photo sans direction), une vignette « Ajouter » (icône
  `add_a_photo`) en dernier ; la photo dont le cône est foncé sur la carte a un liseré pétrole ; toucher une vignette
  ouvre la visionneuse. Sans photo (aperçu `01-fiche-A-sans-photo.png`), la fiche gagne une 3e tuile « Photo » à côté
  d'« Alerte de proximité » et « Modifier » : sa hauteur ne change pas.
- **La carte sous la fiche** : aujourd'hui, toucher un waypoint ne bouge pas la carte (`TracksViewModel.onMapTap`) ; une
  fiche plus haute cacherait plus souvent le waypoint et ses cônes. À l'ouverture de la fiche, la carte glisse donc
  (animation courte, même zoom) pour mettre le waypoint au milieu de la bande visible entre les boîtes du haut et le
  haut de la fiche ; quand ses cônes sont dessinés (zoom 17), c'est le cadre du waypoint et de ses cônes, lieu de la
  prise compris, qui se met au milieu de la bande, s'il y tient (sinon le waypoint seul) ; la boîte des coordonnées suit le centre de la carte, comme aujourd'hui. Les aperçus `01-fiche-*`,
  `02-retour-B.png`, `04-cone-A-choisi.png`, `04-cone-17-toucher.png` et `04-origine-A.png` sont dessinés ainsi.
- **Liens** (GPX) : sous la description, une ligne par lien `http(s)` : icône de lien, texte du lien (sinon adresse) en
  pétrole, domaine en petit, icône `open_in_new` (« Fiche de l'abri · refuges.info » sur l'aperçu) ; le toucher ouvre le
  navigateur. Les autres schémas ne sont pas montrés.
- **Dialogue du waypoint** (aperçu `02-dialogue.png`) : bloc « Photos » sous la position, au-dessus de la description :
  libellé « Photos », vignettes de 56 dp et une case d'ajout (icône `add_a_photo`) qui ouvre la feuille « Ajouter une
  photo » (Prendre une photo · Choisir dans la galerie). Sans photo, une ligne « Ajouter une photo » (icône
  `add_a_photo`) au-dessus d'« Ajouter une description », du même style (aperçu `10-waypoint-liste.png`). Le dialogue
  s'ouvre clavier sorti (champ Nom choisi) comme aujourd'hui : il se raccourcit au-dessus du clavier, son contenu défile
  et les boutons Annuler, Y aller, Enregistrer restent visibles (aperçu `02-dialogue-clavier.png`, capture
  `nouveau-waypoint-clavier.jpg`).
- **Visionneuse** (aperçu `03-visionneuse.png`) : fond noir, photo entière (l'original, ou l'image gardée par ToolMap
  pour une photo reçue, importée ou restaurée), glisser pour passer à la suivante (points sous la photo), pincer pour
  zoomer ; en haut ←, le nom du waypoint et « Photo 1 sur 3 » dessous, ⋮ ; en bas la date (« 8 déc. à 10:42 », année
  seulement si ce n'est pas l'année en cours, comme ailleurs) et l'appareil (« Appareil photo du téléphone », « Photo de
  la galerie », « Reçue du groupe », « Importée d'un KMZ »), la direction (« Direction 240° SW » ; dessous « Visée avec
  le téléphone », « Visée avec le téléphone · boussole imprécise », « Réglée à la main » ou « Lue dans la photo » selon
  `bearingQuality`), le lieu de la prise de vue s'il est à plus de 30 m du waypoint (« Prise à 180 m du waypoint », ses
  coordonnées dessous), la **place de l'original** (« Dans la galerie · Album ToolMap · 4000 × 3000 · 3,6 Mo » ; parti :
  § 4.3 ; illisible : § 11), et **Voir sur la carte** (bouton tonal), qui ferme la visionneuse sur le cône de cette
  photo (la carte disant 17 au moins, pour qu'il se voie, § 8).
- ⋮ de la visionneuse (aperçu `03-visionneuse-menu.png`), **texte seul** comme tous les menus de l'application :
  Partager cette photo (l'original, ou l'image gardée ; absent quand ToolMap ne lit pas la photo), Ouvrir dans la
  galerie (`ACTION_VIEW` sur `galleryUri` ; absent quand l'original est parti ou qu'il n'y en a pas), Mettre en premier,
  Régler la direction (§ 5), Retirer du waypoint. « Retirer du waypoint » demande confirmation au style de l'application
  (titre : le nom du waypoint, aligné à gauche, sans icône ; « Retirer la photo 1 sur 3 du waypoint ? Elle reste dans la
  galerie. » ; Annuler · Confirmer, en pétrole) : elle retire le lien (et l'image gardée par ToolMap, s'il y en a une),
  **jamais l'original** de la galerie ; une photo choisie dans la galerie rend son droit
  (`releasePersistableUriPermission`).
- **Photo que ToolMap ne lit pas** : « Effacée » (§ 4.3, aperçus `14-galerie-effacee-B.png`,
  `14-galerie-effacee-B-visionneuse.png`), « Dans la galerie » (§ 11, aperçus `14-reinstallee.png`,
  `14-reinstallee-visionneuse.png`) ou « Absente » (§ 11). Sa vignette, sur le fond des cases de la bande, porte une
  icône et ce mot ; la visionneuse montre à la place de la photo la même icône, ce qui est arrivé, et les gestes qui y
  remédient.
- Suppression d'un waypoint : la question existante dit aussi « et ses 3 photos (elles restent dans la galerie) ».
- Thème sombre : mêmes écrans aux couleurs sombres de l'application (fiche : `01-fiche-sombre.png`, d'après
  `waypoint-fiche-sombre.jpg`) ; la visionneuse est noire dans les deux thèmes.

## 8. Cône sur la carte (Q5, Q6, Q18)

- Un waypoint sur la carte est un **disque de 23,4 dp** de sa couleur, bord blanc (`map/TrackOverlay.kt`, capture
  `waypoint-sur-la-carte.jpg`). Q5 A (aperçus `04-cone-A.png`, `04-cone-A-choisi.png`) : une **pastille d'appareil
  photo** (disque pétrole de 15 dp, bord blanc, en haut à droite du disque) sur un waypoint qui a des photos ; ses cônes
  apparaissent quand il est touché (fiche ouverte), celui de la photo affichée plus foncé. La même pastille est sur
  l'icône du waypoint dans la liste de la bibliothèque.
- **Zoom 17** (note de Q5) : « 17 » au sens de l'application, le zoom que dit la pastille d'échelle : le zoom affiché
  (tuiles de 256 px, `fr.toolmap.core.geo.ZoomMapping`) arrondi (`LayerZoom.shownZoom`, ADR-123), donc de 16,5 inclus à
  17,5 exclu, soit de 1:19 444 à 1:9 722 à la latitude des captures (la capture est à 1:10 527, zoom affiché 17,4). Tant
  que la carte dit 16 ou moins, **aucun cône** : la pastille seule, et la fiche s'ouvre sans cône (ses vignettes portent
  la direction). Dès qu'elle dit 17, les cônes d'un waypoint **quand on le touche**, les siens seulement (Q18 A, réponse
  du 2026-12-12 : « a, au toucher, dès le zoom 17 » ; aperçu `04-cone-17-toucher.png`) ; au repos, la carte de
  `04-cone-A.png`. Non retenue : Q18 B, tous les cônes dessinés sans toucher la carte dès le zoom 17 (aperçu
  `04-cone-17-office.png`). Couche des cônes : `minZoom(LayerZoom.cameraRange(17, null, mapping).minZoom)`, la règle des
  plages de zoom des calques, avec le `mapping` **de la carte**, `ZoomMapping.forScreen(density, tileMagnification)`
  (`map/MapScreen.kt`), celui que `StackToStyle` et `map/StyleApplier.kt` passent déjà à `LayerZoom.cameraRange` pour
  les calques et la couverture ; plus un filtre sur le waypoint touché (Q18 A). Le seuil vaut alors
  `mapping.toCameraZoom(16.5)` : MapLibre compte ses zooms autrement (zoom de sa caméra = zoom affiché −
  `mapping.offset`). Deux erreurs à éviter : `toCameraZoom(17.0)` laisserait un demi-zoom où la carte dit 17 sans aucun
  cône (de 1:19 444 à 1:13 749) ; le `ZoomMapping.STANDARD` que `cameraRange` prend par défaut (décalage 1) ne vaut que
  pour la taille Android des tuiles : avec la netteté par défaut, « Nette, comme AlpineQuest » (`TileSharpness.SHARP`),
  sur l'émulateur (densité 2,625 ; tuiles de 256 px déclarées en 98 dp, décalage log2(512 / 98) ≈ 2,385), les cônes ne
  viendraient qu'au zoom affiché 17,89, quand la pastille dit déjà 18.
- Dessin : couche `SymbolLayer` sous les icônes des waypoints, une image de cône (secteur de l'angle de champ, 64 dp de
  long, couleur du symbole du waypoint à 30 %, bord à 70 % ; 50 % et 95 % pour la photo affichée),
  `iconRotationAlignment(MAP)` et `iconPitchAlignment(MAP)` comme les flèches des traces (`map/TrackOverlay.kt`),
  rotation = direction. Taille fixe à l'écran : le cône garde la même longueur à tous les zooms. Trois images préparées
  (40°, 60°, 80°) suffisent.
- La fiche reste modale : quand elle est ouverte, la carte, le waypoint et ses cônes sont sous son voile (aperçus
  `01-fiche-*`, `04-cone-A-choisi.png`) ; on les voit à travers.
- Origine (Q6 A, aperçu `04-origine-A.png`) : le **lieu de la prise de vue**, s'il est connu, sinon le waypoint. À plus
  de 30 m du waypoint, un trait pointillé relie l'origine au waypoint et un petit rond marque le lieu de la prise de vue
  (photo du sommet prise depuis l'arête, 180 m plus loin).
- Les points du groupe qui portent une photo avec une direction ont la même pastille et le même cône.
- Une photo « Effacée » ou « Absente » n'a pas de cône ; une photo « Dans la galerie » garde le sien : sa direction est
  dans la base, et l'original, sans doute encore là (§ 11).

## 9. Partager hors de ToolMap (Q7 A, Q8 A, Q12 A)

« Partager » (⋮ de la fiche, menu d'une ligne de la bibliothèque) ouvre une feuille « Partager « Aiguille du Midi » »
· « Waypoint et 3 photos » (aperçu `05-partage-A.png`) :

| Ligne | Sous-titre | Ce qui part |
|---|---|---|
| **Photos et position** | « Pour une messagerie : 3 photos, nom et coordonnées » | `ACTION_SEND_MULTIPLE`, `image/jpeg` : les **originaux** lus dans la galerie (ou les images gardées par ToolMap ; une photo que ToolMap ne lit pas est sautée, § 4.3, § 11), copiés dans `cache/exports/` sous des noms tirés du waypoint (`Aiguille_du_Midi-1.jpg`) ; texte : nom, coordonnées au format choisi, altitude, description |
| **Fichier KMZ** | « Pour une application de cartes, photos comprises · 10,8 Mo » | `doc.kml` + `files/*.jpg`, les originaux : 3 × 3,6 Mo dans l'exemple (§ 9.1) |
| **Fichier GPX** | « Sans les photos, comme aujourd'hui » | ce qui part aujourd'hui |
| **Envoyer au groupe** | « Avec une photo réduite (10 Ko) ; dans un groupe seulement » | dialogue « Envoyer au groupe » (§ 10) ; ligne absente hors d'un groupe |

Un waypoint sans photo garde le geste d'aujourd'hui (GPX directement) hors d'un groupe ; dans un groupe, la feuille
n'a que « Fichier GPX » et « Envoyer au groupe ».

**Où va « Envoyer au groupe »** (aujourd'hui seulement par l'écran du partage, § 1) : dans cette feuille « Partager »
(Q7 A). Non retenus : le ⋮ de la fiche (B, aperçu `05-partage-B.png`) et un seul envoi de tout par la feuille d'Android
(C, aperçu `05-partage-C.png`). Le chemin d'aujourd'hui reste : écran du partage, « Partager un des miens… », sélecteur
« Partager dans le groupe », dialogue « Envoyer au groupe » (aperçu `06-groupe-A.png`).

Les photos qui sortent de ToolMap gardent leur position (Q12 A) : un waypoint partagé dit déjà où il est. ToolMap écrit
la position et la direction dans ces copies, jamais dans l'original de la galerie (Q19 A, § 4.4).

### 9.1 KMZ

- `KmlWriter` nouveau dans `:core` (il n'existe qu'un lecteur, `KmlReader`) : un `Placemark` par waypoint, `description`
  en `CDATA` avec la description et `<img src="files/<nom>.jpg" width="480"/>` par photo, `ExtendedData`
  `toolmap:photoBearing` (« 240 ») ; la direction et la position sont aussi écrites dans l'EXIF des photos du KMZ, des
  copies (§ 4.4, Q12 A). Les photos sont les originaux (ou les images gardées par ToolMap) : 10,8 Mo pour les 3 photos
  d'« Aiguille du Midi ». Les traces et itinéraires d'un dossier exporté y sont des `LineString`.
- « Exporter » (⋮ de la fiche) : quand le waypoint a des photos, une feuille « Exporter « Aiguille du Midi » » · « Le
  fichier est enregistré là où vous le choisissez » propose « Fichier KMZ · Avec les 3 photos · 10,8 Mo » et « Fichier
  GPX · Sans les photos » (aperçu `05-exporter.png`) ; sans photo, le GPX d'aujourd'hui.
- Bibliothèque : le ⋮ d'une ligne et celui d'un dossier gardent « Exporter en GPX… » et gagnent « **Exporter en
  KMZ…** » juste dessous (aperçus `09-bibliotheque-ligne.png`, `09-bibliotheque-dossier.png`) ; le KMZ d'un dossier
  contient ses waypoints, leurs photos, ses traces et ses itinéraires.
- Import d'un KMZ : `TrackImporter` lit déjà le KML du KMZ en flux ; il lit en plus les images que les `<img src>`
  désignent (chemin relatif dans l'archive, sans `..`, JPEG, PNG ou WebP, 20 Mo par image, 200 Mo en tout) et les joint
  au waypoint (`source = IMPORT`) : l'image reste dans le dossier privé de ToolMap, entière (Q19 A : jamais dans la
  galerie). Aller-retour testé : export ToolMap ▸ import ToolMap = mêmes photos et directions.
- Le GPX accompagné des photos dans un `.zip` (variante B de Q8) n'est pas retenu.

## 10. Partager avec le groupe (Q9 A, Q10 A)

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

- Image, tirée de l'original (Q17 B ; de l'image gardée pour une photo reçue, importée ou restaurée) : **WebP avec
  perte**, sans EXIF (`Bitmap.CompressFormat.WEBP_LOSSY` dès Android 11, `WEBP` avant), grand côté 480 px puis 400, 320,
  240, qualité de 60 à 20, jusqu'à tenir dans **11 776 octets** (11,5 Kio : place gardée pour l'en-tête et des champs
  futurs, sous les 12 288 octets de `GroupShape.MAX_BYTES`). Mesures (`tools/photos/group-photo-size.py`, rapport § 3,
  aperçu `07-qualite.png`) sur deux vraies photos de paysage, réduites depuis leurs originaux de 3840 px, comme le fera
  ToolMap : lac sous la neige **480 × 360, qualité 50, 10 588 octets** (« 10 Ko ») ; plantation de thé, dont le
  feuillage pèse plus lourd, **480 × 320, qualité 40, 11 652 octets** (« 11 Ko »). Une texture plus fine (herbe,
  gravier) tombe à 240 px (mesure de la première session). L'AVIF ferait mieux, mais `Bitmap.CompressFormat` n'a pas
  d'AVIF et Android ne le décode qu'à partir de la version 12.
- Une photo par point : la première, ou celle choisie dans le dialogue d'envoi (aperçu `06-groupe-A.png`) : sous le nom
  et la ligne « Waypoint · 2 h · Silencieux » d'aujourd'hui, une ligne « Joindre une photo · Réduite, dans le point
  lui-même » avec un interrupteur (allumé si le waypoint a des photos), la vignette avec sa direction, « Photo 1 sur
  3 », « 480 × 360 · 10 Ko » et un bouton « Autre photo… ». Une photo que ToolMap ne lit pas (§ 4.3, § 11) ne se joint
  pas : le dialogue part de la première photo lisible et « Autre photo… » ne propose que celles-là ; sans photo lisible,
  l'interrupteur est éteint.
- **Compatibilité** : une version d'avant lit le point et ignore la forme d'un waypoint (§ 1) ; elle montre le
  waypoint sans photo. Aucune nouvelle règle du serveur (17 000 caractères suffisent). Un bloc illisible reçu donne un
  waypoint sans photo (`Problems.expected("group.point.photo", e)`).
- Réception : décodage prudent comme `MemberPicture.decode` (taille lue d'abord, image de plus de 1024 px décodée
  réduite) ; feuille du point (`GroupItemSheet`) avec la photo en haut, sous la ligne du point, sa direction écrite
  dessus (aperçu `06-groupe-recu.png`, actuel `06-groupe-recu-actuel.png`) ; « Garder dans mes waypoints · Une copie à
  vous, avec sa photo, qui reste après le groupe » garde la photo (`source = GROUP`, fichier `.webp`) **et le symbole**,
  que `keepShare` oublie aujourd'hui.
- Limite (Q10 A) : **10 points avec photo par membre** à la fois ; au-delà, « Déjà 10 photos dans le groupe :
  retirez-en une, ou envoyez sans photo. » Raison : chaque point avec photo pèse ≈ 17 Ko sur le serveur, relus par
  chaque téléphone à chaque connexion (flux SSE de `rooms/<pièce>/b`), et un événement de plus de 8 Mio n'est pas lu
  (`ServerSentEvents.MAX_EVENT_BYTES`) : la pièce deviendrait illisible vers 480 points avec photo. 20 membres × 10 =
  200 points ≈ 3,4 Mo.
- Variante B de Q9 (aperçu `06-groupe-B.png` : « En bonne qualité · 1280 × 960 · 115 Ko », « Envoyée en 10 messages ;
  un membre qui n'a pas mis ToolMap à jour ne la voit pas. ») : nouveau genre de message, ignoré par les versions
  d'avant, plusieurs emplacements du serveur par photo, et 70 à 120 Ko relus à chaque connexion par photo ordinaire,
  100 à 190 Ko pour du feuillage (WebP de 1280 px, qualité 50 à 80, mesuré sur les photos de `07-qualite.png`) : non
  retenue.

## 11. Sauvegarde (Q11 A, Q17 B)

- Rubrique nouvelle **`photos`** : chemins `photos/*.jpg`, `photos/*.png` et `photos/*.webp` (un niveau de dossier,
  règle actuelle), emplacement `filesDir/photos/`, entrées non compressées (images déjà compressées). Ligne à part dans
  « Données et réglages », sous « Traces et waypoints » : « **Photos** · 4 photos des waypoints · 14,4 Mo », cochée par
  défaut (aperçu `08-sauvegarde-A.png`, redessiné le 2026-12-12 ; c'est aussi `14-sauvegarde-originaux.png`).
- Elle contient les **originaux** des photos de la galerie que ToolMap lit (`OWNED`, `GRANTED`), lus dans la galerie au
  moment de la sauvegarde, et les images qu'il garde lui-même (`file`) ; une photo qu'il ne lit pas (`LOST`, `GONE`) n'y
  est pas. Dans l'archive, chaque image prend le nom de sa ligne (UUID et extension).
- La jauge a **trois parts** (Données 149 Ko · Photos 14,4 Mo · Cartes hors ligne 7,2 Mo, photos en couleur tertiaire,
  § 4.2) et le total les compte (`dataBytes + tilesBytes` d'aujourd'hui, plus les photos) : « 21,8 Mo » au lieu de
  « 7,4 Mo » (aperçu `08-sauvegarde-actuel.png`) ; « Sans les cartes hors ligne : 14,5 Mo ». Les originaux pèsent ce que
  disait Q3 B, 3 à 12 Mo chacun (100 photos ≈ 0,5 à 1 Go) ; décocher la ligne donne une sauvegarde légère.
- Le manifeste note la **version de la galerie** (`MediaStore.getVersion`, une chaîne opaque, dès Android 10), qui ne
  change pas quand ToolMap est réinstallé mais change avec la galerie (autre téléphone, téléphone remis à zéro) : à
  vérifier (§ 14).
- Restaurée, la base garde ses liens vers la galerie, et chaque photo de la galerie est relue :
  - **lisible** (même installation de ToolMap ; ou Android 8 et 9, où ToolMap lit toute la galerie, § 4.1, si l'entrée a
    le nom et le poids notés) : rien ne change, et l'original de la sauvegarde n'est pas gardé ;
  - **illisible, même galerie** (réinstallation sur le même téléphone : ToolMap ne possède plus les entrées qu'il avait
    créées et a perdu les droits des photos choisies, § 4.1, § 6) :
    - ligne « Photos » cochée à la sauvegarde : l'original qu'elle contient revient dans le dossier privé de ToolMap
      (`file`, Q19 A) et se montre, alors que l'original est encore dans la galerie : la photo prend deux fois sa place
      sur le téléphone (la question le disait) ; « Ouvrir dans la galerie » reste ;
    - ligne décochée : `LOST`. La vignette dit « **Dans la galerie** » sur une icône (`image`), sans la photo ; le cône
      reste (la direction est dans la base) ; la visionneuse montre, à la place de la photo, « Photo dans la galerie,
      que ToolMap ne lit plus depuis sa réinstallation », le nom du fichier (`galleryName`), et propose « Ouvrir dans la
      galerie » et « Choisir de nouveau dans la galerie… » : le sélecteur de photos d'Android rend le droit de la lire,
      sans permission (§ 6), et la photo garde sa direction, son lieu et sa date (aperçus `14-reinstallee.png`,
      `14-reinstallee-visionneuse.png`) ;
  - **autre galerie** (version différente, ou absente du manifeste) : l'adresse ne vaut plus, `galleryUri` est effacé
    (`NONE`) ; la photo se montre depuis l'original de la sauvegarde si la ligne « Photos » était cochée, sinon elle est
    « **Absente** » (icône `broken_image`, « Photo absente de ce téléphone » ; « Choisir de nouveau dans la galerie… »
    la relie, « Retirer du waypoint » la retire, comme pour une photo effacée, § 4.3). Retrouver les originaux par leur
    nom dans la galerie demanderait `READ_MEDIA_IMAGES` : pas dans cette version.
- La variante B de Q11 (les photos comptées dans « Traces et waypoints », aperçu `08-sauvegarde-B.png`) n'est pas
  retenue.
- **Format 3** pour une sauvegarde qui couvre `photos` : une version d'avant lit une rubrique inconnue comme « Ce
  fichier n'est pas une sauvegarde ToolMap » ; le format 3 lui fait dire « … mettez l'application à jour ». Sans photos,
  le format reste 1 ou 2.
- `photos` ne se restaure qu'avec `database` (case grisée sinon) : des fichiers sans leur ligne seraient effacés.
  `database` restaurée sans `photos` : une photo reçue, importée ou restaurée dont le fichier manque est « Absente » ;
  les photos de la galerie suivent la règle ci-dessus, comme si la ligne « Photos » avait été décochée.
- `docs/specs/backup-format.md` § 1 à 3 est à compléter au moment du code (rubrique `photos`, format 3, version de la
  galerie dans le manifeste).

## 12. Ménage et erreurs

- Fichier sans ligne de plus de 24 h dans `photos/` : effacé au démarrage (photo abandonnée, restauration partielle).
- Entrée de la galerie encore en attente (`IS_PENDING = 1`) de plus de 24 h, laissée par un arrêt brutal pendant que
  l'appareil photo était ouvert : effacée au démarrage. Au même moment, les originaux que ToolMap lit sont vérifiés
  (§ 4.3), et les droits des photos choisies dans la galerie (`getPersistedUriPermissions`) : une photo dont le droit a
  disparu passe à `LOST` (§ 6).
- Écriture d'une image gardée (photo reçue, image de KMZ, original restauré) : fichier temporaire, puis renommage, puis
  ligne Room ; un échec efface le temporaire.
- Échecs prévus (`Problems.expected`) : image illisible, place pleine, permission refusée, appareil photo annulé ou sans
  photo, original introuvable, droit de lecture perdu, sélecteur annulé, image de KMZ trop grande ; tout le reste est un
  bogue (`Problems.report`). Jamais de nom de fichier, de coordonnée ou de nom de waypoint dans un rapport
  (`ProblemScrubber`).

## 13. Tests

- JVM (`:core`) : bloc photo du groupe (écriture, lecture, bloc tronqué, version inconnue, image vide), réduction
  jusqu'au budget (sur une image de test), moyenne circulaire des directions (passage par 0°/360°), remappage des axes
  (tenu droit, à plat), angle de champ tiré de la focale équivalente, seuil des cônes
  (`LayerZoom.cameraRange(17, null, mapping)` avec `ZoomMapping.STANDARD` et avec `ZoomMapping.forScreen(2.625, 1.0)`,
  le mapping de l'émulateur : pour chacun, un cône au zoom affiché 16,5, aucun à 16,49, comme `LayerZoomTest` le vérifie
  pour les calques), `KmlWriter` et import KMZ (aller-retour, chemins refusés, tailles), sauvegarde format 3 (manifeste
  et version de la galerie, rubrique `photos`, restauration sans `database` refusée), états d'une photo de la galerie
  (`OWNED`, `GRANTED`, `LOST`, `GONE`, `NONE`) et tri à la restauration (lisible, même galerie, autre galerie, avec et
  sans la ligne « Photos »).
- Robolectric (en `fr-FR`, virgule décimale) : migration Room 3 → 4 ; entrée de la galerie créée, confirmée, effacée à
  l'annulation (`ShadowContentResolver`) ; rendus de la fiche, du dialogue (clavier sorti compris), de « Direction de la
  photo », de la visionneuse (original présent, effacé, illisible après une réinstallation, absent), de la feuille de
  partage et du dialogue d'envoi au groupe, clairs et sombres, à comparer aux aperçus validés.
- Émulateur (CI, `smoke.sh`) : l'application démarre ; à la main sur l'émulateur du poste : prendre une photo avec
  l'appareil photo de l'émulateur (caméra simulée), la retrouver dans l'album « ToolMap » de la galerie, régler sa
  direction, la voir, la partager, l'exporter en KMZ, l'effacer de la galerie (§ 4.3), restaurer une sauvegarde après
  une réinstallation, avec et sans la ligne « Photos » (§ 11).

## 14. À vérifier sur un téléphone

Direction visée au retour de l'appareil photo (justesse, téléphone tenu droit ou à plat, en paysage, près d'une
voiture) ; applications d'appareil photo de plusieurs marques avec `EXTRA_OUTPUT` (photo bien écrite dans l'entrée de
ToolMap, pas de double dans « Appareil photo », position écrite ou non) ; permissions `CAMERA` et, sur Android 8 et 9,
`WRITE_EXTERNAL_STORAGE` ; photo effacée de la galerie, et application de sauvegarde en ligne qui libère de l'espace
(§ 4.3) ou qui ne prend pas d'office l'album « ToolMap » (Q17 bis A, § 4.1) ; liens vers la galerie après une
réinstallation (entrées créées par ToolMap illisibles, `MediaStore.getVersion` inchangé, « Ouvrir dans la galerie ») ;
nombre de droits gardés pour les photos choisies dans la galerie (`takePersistableUriPermission`, sélecteur de photos)
et ce qu'Android fait au-delà ; photo remise de la corbeille de la galerie (garde-t-elle son adresse ?) ; vignettes et
visionneuse lues dans des originaux de 3 à 12 Mo (temps d'ouverture) ; poids réels des originaux ; poids et rendu des
WebP d'Android (Skia) par rapport à Pillow ; position retirée ou non par le sélecteur de photos ; comportement des
messageries avec plusieurs photos et un texte ; KMZ ouvert par d'autres applications de cartes (dont AlpineQuest) ;
envoi et réception d'une photo dans un groupe réel.

**Entrée en attente confiée à l'appareil photo** (risque vérifié, § 5, point 2). Essai sur l'émulateur du 2026-12-13 :
l'appareil photo d'Android (`com.android.camera2`) plante en écrivant dans l'entrée `IS_PENDING = 1` créée par ToolMap
(« Only owner is able to interact with pending/trashed item ») : le droit d'écriture donné avec l'intention ne suffit
pas. Depuis, l'appareil photo écrit toujours dans un fichier de ToolMap, que ToolMap verse ensuite dans la galerie ; le
drapeau ne sert plus qu'à ToolMap, son usage prévu. À essayer encore avec des applications d'appareil photo de
plusieurs marques.
