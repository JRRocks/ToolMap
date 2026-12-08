# P41.14 et P41.15 — Rapport de la session de conception `p41-waypoints`

Session cloud du 8 décembre 2026, consigne `docs/BRIEF-p41-waypoints.md` (branche `conception/groupes-hierarchiques`).
Sujet : photos des waypoints et leur partage (P41.14, proposition A10) ; créer depuis la bibliothèque et effacer les
tuiles d'une zone (P41.15, proposition A13) ; § 3.7 de `docs/plan-propositions-2026-12.md`. Mots de l'utilisateur :
« Et pouvoir partager le waypoints la photo ».

## 1. Ce que j'ai fait

- Branche `claude/adoring-brown-uijdij`, partie de `conception/groupes-hierarchiques` par avance rapide. Le marqueur
  `.conception-privee` est resté à la racine. Aucun fichier de l'application, aucun fichier Gradle, ni le journal, ni le
  plan, ni les décisions, ni `version.properties` n'ont été touchés.
- Étude du code et des documents (§ 2), puis deux spécifications :
  - `docs/specs/waypoint-photos.md` : modèle et base de données, fichiers et poids, appareil photo et direction,
    galerie, fiche, visionneuse, cône sur la carte, partage hors de ToolMap et KMZ, photo dans le groupe, sauvegarde,
    ménage et erreurs, tests, ce qui reste à vérifier sur un téléphone ;
  - `docs/specs/library-create-purge.md` : création depuis la bibliothèque, effacement des tuiles d'une zone.
- Aperçus : `docs/previews/p41-waypoints/index.html` (autonome, s'ouvre tel quel dans un navigateur) et **43 PNG** dans
  `img/` (360 dp de large, facteur 2 : 720 × 1520 px ; les deux dialogues actuels dans une fenêtre de 320 dp). Trois
  sortes d'images, signalées sur la page :
  - **Actuel** : 9 rendus Robolectric du code d'aujourd'hui (`captureToImage`, infrastructure des tests de rendu
    existants, `-Ptoolmap.renders=<dossier>`) : fiche du waypoint, dialogue du waypoint, envoi au groupe, point reçu,
    sauvegarde, bibliothèque, stockage, « Enregistrer une zone », téléchargements. Robolectric ne dessine pas la carte
    (fond uni). Le test temporaire qui les a produits n'est pas versé (il ne sert qu'à ces images).
  - **Captures retouchées** : un rendu actuel dont des bandes sont déplacées et des lignes copiées comme gabarit (même
    case à cocher, même séparateur), textes et icônes posés aux positions mesurées sur le rendu : `05-partage-actuel`,
    `08-sauvegarde-A`, `09-bibliotheque-*`, `10-waypoint-liste`, `11-stockage-menu`, `13-telechargements-menu`. Les
    menus ⋮ reprennent les entrées du code (`TappedItemSheet.kt`, `TracksScreen.kt`, `StorageScreen.kt`,
    `DownloadScreen.kt`) et son style (`ui/theme/Controls.kt` : blanc, coins de 12 dp, entrées en Medium, comme sur la
    capture de l'APK 0.4.261 de `docs/previews/p39-groupes/tour6/`). La liste remontée de la bibliothèque laisse voir
    une 5e ligne de waypoint, « Point de vue », inventée sur le gabarit d'une ligne existante.
  - **Reconstitutions HTML** des écrans nouveaux, avec les outils des aperçus P29 (`assets/kit.js`, copie de celui de
    `docs/previews/`), fond de carte IGN de l'émulateur déjà employé par les aperçus précédents (position par défaut de
    l'émulateur). Les photos des waypoints sont des **dessins** (ni lieu ni personne réels) ; la section 7 montre deux
    vraies photos libres de droits.
  - PNG faits avec Chromium (Playwright), avec les graisses de Roboto que charge la page (400, 500 et 700 de Google
    Fonts, fermé ici : les mêmes fichiers en local), puis **regardés un à un** après le dernier rendu. Défauts
    corrigés en chemin : vignette « Ajouter » coupée (vignettes passées de 88 à 76 dp), flèches de direction
    illisibles à 13 px, textes masqués dans l'écran de mesure, retouche de la sauvegarde refaite à partir des mesures
    du rendu, point reçu caché sous la feuille, menu des téléchargements ancré sur la bonne zone, bande grise sous une
    ligne copiée de la liste, et tout le texte de graisse normale rendu en Medium (police locale mal nommée : tous les
    PNG refaits).
- Mesure du poids d'une photo envoyée au groupe : `tools/photos/group-photo-size.py` (§ 3).
- `questions.md` : **15 questions** (Q1 à Q12 pour les photos, Q13 à Q15 pour la bibliothèque), la recommandation en
  premier, les images à regarder.

## 2. Sources consultées

Dans le dépôt :

- `CLAUDE.md` ; `docs/plan-propositions-2026-12.md` (§ 2 et § 3.7) ; `docs/PLAN.md` (P25, P27, P41) ;
  `docs/DECISIONS.md` : ADR-031 (tuiles stockées par jeu de tuiles, partagées entre cartes), ADR-112, ADR-113 et ADR-115
  (points du groupe, forme de 12 Ko au plus, favoris dans le message `POINT`), ADR-116 (aucune erreur silencieuse),
  ADR-124 (conception privée) ; `docs/specs/backup-format.md` ; `docs/comparaison-alpinequest-toolmap.md` ;
  `docs/specs/ui-index.md` (écarts « création depuis la liste » et « purge par zone ») ; `docs/specs/p2p-sharing.md`,
  `docs/specs/firebase-relay.md` ; aperçus `docs/previews/design-*.html` et `docs/previews/p39-groupes/`.
- Code : `core/…/track/TrackModel.kt`, `KmlReader.kt`, `GpxWriter.kt`, `TrackImporter.kt` ;
  `core/…/p2p/GroupPoint.kt`, `GroupShape.kt` ; `data/…/tracks/TrackEntities.kt`, `TrackDatabase.kt` ;
  `data/…/storage/StorageManager.kt`, `data/…/tiles/MbTilesFile.kt` ; `core/…/backup/BackupModel.kt`,
  `data/…/backup/BackupLocations.kt` ; `app/…/tracks/TappedItemSheet.kt`, `TracksScreen.kt`, `TrackSharing.kt` ;
  `app/…/waypoints/WaypointDialog.kt` ; `app/…/share/GroupShares.kt`, `MemberPicture.kt`, `ShareViewModel.kt` ;
  `app/…/map/HeadingSensor.kt`, `NorthOffsets.kt`, `TrackOverlay.kt` ; `app/…/storage/StorageScreen.kt` ;
  `app/…/download/DownloadScreen.kt` (`formatBytes`) ; `app/…/ui/theme/Theme.kt`, `Controls.kt` ;
  `p2p/…/FirebaseRelay.kt`, `ServerSentEvents.kt` ; `firebase/database.rules.json` ; `gradle/libs.versions.toml`
  (CameraX 1.6.2) ; `app/src/main/res/values/strings.xml`.

En ligne :

- Formats d'image d'Android (AVIF décodé dès Android 12, encodé seulement par `MediaCodec` dès Android 14, pas par
  `Bitmap.compress`) : https://developer.android.com/media/platform/supported-formats
- `Bitmap.CompressFormat` (`WEBP` déprécié en API 30 au profit de `WEBP_LOSSY`) :
  https://developer.android.com/reference/android/graphics/Bitmap.CompressFormat
- Sélecteur de photos (`PickMultipleVisualMedia`, Android 11 et plus, version rétroportée par les services Google Play
  d'Android 4.4 à 10 avec une entrée du manifeste, sinon `ACTION_OPEN_DOCUMENT`, qui ignore le nombre maximal) :
  https://developer.android.com/training/data-storage/shared/photopicker
- `SensorManager.remapCoordinateSystem(inR, AXIS_X, AXIS_Z, outR)` pour l'axe de l'appareil photo :
  https://developer.android.com/reference/android/hardware/SensorManager
- Images libres de la mesure : paquet scikit-image 0.26.0 (https://pypi.org/project/scikit-image/), notes de licence
  de `skimage/data/_fetchers.py` : lancement de DSCOVR (SpaceX, domaine public), herbe, gravier et briques (CC0), chat
  et café (CC0), astronaute (NASA, domaine public).

Library (règle 7) : l'`INDEX.md` de https://github.com/JRRocks/Library n'a **pas pu être consulté** : le rattachement de
ce dépôt à la session a été refusé par la vérification automatique des permissions de la session, et je ne l'ai pas
contourné. Aucune brique reprise.

## 3. Mesures

### Photo réduite pour le groupe

Budget : 11 776 octets (11,5 Kio) d'image dans la forme d'un point (12 Kio au plus, `GroupShape.MAX_BYTES`), le reste
pour l'en-tête du bloc photo. Règle de la spécification : WebP avec perte, grand côté 480 px, puis 400, 320, 240,
qualité 60 à 20, la première combinaison qui tient. Pillow 13 (libwebp, libjpeg-turbo, comme Skia sur Android : poids
proches, pas identiques). Sept images libres de scikit-image (toutes de 640 px de large au plus) :

| Image | Règle de l'appli (WebP) | WebP, plus grand côté | JPEG, plus grand côté | AVIF, plus grand côté | WebP 480 px q50 fixe |
|---|---|---|---|---|---|
| fusée (`rocket.jpg`, 640 × 427) | 480 × 320 q60, 9 050 o | 640 × 427 q40, 11 472 o | 640 × 427 q25, 10 342 o | 640 × 427 q40, 9 755 o | 7 774 o |
| astronaute (512 × 512) | 480 × 480 q20, 11 000 o | 480 × 480 q20, 11 000 o | 400 × 400 q20, 10 922 o | 512 × 512 q30, 11 076 o | 17 400 o |
| chat (451 × 300) | 451 × 300 q60, 11 134 o | 451 × 300 q60, 11 134 o | 451 × 300 q40, 11 098 o | 451 × 300 q45, 10 544 o | 9 786 o |
| café (600 × 400) | 480 × 320 q30, 10 840 o | 560 × 373 q20, 11 070 o | 512 × 341 q20, 10 374 o | 600 × 400 q40, 11 302 o | 15 318 o |
| briques (512 × 512) | 480 × 480 q60, 8 930 o | 512 × 512 q70, 10 864 o | 512 × 512 q25, 11 560 o | 512 × 512 q60, 10 123 o | 8 016 o |
| gravier (512 × 512) | **240 × 240 q20**, 9 938 o | 240 × 240 q25, 10 966 o | 280 × 280 q25, 11 599 o | 512 × 512 q25, 10 424 o | 41 018 o |
| herbe (512 × 512) | **240 × 240 q20**, 10 590 o | 240 × 240 q20, 10 590 o | 280 × 280 q25, 11 567 o | 512 × 512 q20, 10 255 o | 55 208 o |

Lecture : une photo ordinaire part à 450 ou 480 px ; une texture fine (herbe, gravier, feuillage) tombe à 240 px. Une
qualité fixe (« WebP 480 px q50 ») dépasserait le budget jusqu'à cinq fois : d'où la règle qui s'adapte. L'AVIF ferait
mieux (512 px pour l'herbe) mais Android ne l'encode pas par `Bitmap.compress` et ne le décode qu'à partir de la
version 12 (l'application démarre à Android 8) : écarté. Relancer :

```bash
python3 -I tools/photos/group-photo-size.py <image> [<image> …] [--out <dossier>]
```

### Poids sur le serveur du groupe

La photo reste dans la forme de 12 Kio d'un point (ADR-113) : un point avec photo pèse au plus ≈ 17 Ko une fois
chiffré et encodé, ce qui tient dans l'emplacement d'un point (`rooms/<pièce>/b/w/p<id>`, 17 000 caractères au plus
d'après `firebase/database.rules.json`) : aucune règle du serveur à changer. À chaque connexion, tout le nœud
`rooms/<pièce>/b` (positions et points) arrive dans un seul événement du flux (`FirebaseRelay`), lu jusqu'à 8 Mio
(`ServerSentEvents.MAX_EVENT_BYTES`) : vers 480 points avec photo, la pièce ne se lirait plus. D'où la limite de Q10 :
à 10 points avec photo par membre, un groupe de la taille visée (10 membres, `docs/specs/p2p-sharing.md`) pèse au plus
≈ 1,7 Mo, un groupe de 20 membres ≈ 3,4 Mo ; les 8 Mio ne seraient atteints que vers 49 membres.

### Non mesuré

Le poids d'une photo gardée (JPEG de 2048 px, qualité 85 : 0,3 à 0,9 Mo estimés) demande de vraies photos de téléphone
(12 à 50 Mpx) : à mesurer sur le téléphone de l'utilisateur.

## 4. Ce que je n'ai pas pu vérifier

- **Sur un vrai téléphone** (rien de cela ne se voit sur l'émulateur) : justesse de la direction mesurée par la boussole
  (téléphone tenu droit, en paysage, près d'une voiture ou d'un sac métallique) ; viseur et prise de vue de CameraX sur
  plusieurs téléphones, et la qualité de ses photos face à l'appareil photo du fabricant (Q2) ; poids réels des JPEG de
  2048 px ; poids et rendu des WebP faits par Android plutôt que par Pillow ; position retirée ou non des images
  passées par le sélecteur de photos ; comportement des messageries avec plusieurs photos et un texte ; KMZ ouvert par
  d'autres applications de cartes (AlpineQuest, Google Earth) ; envoi et réception d'une photo dans un groupe réel, sur
  un réseau faible ; durée du compactage (`VACUUM`) d'un fichier de tuiles de plusieurs Go, carte SD comprise.
- **Pas d'émulateur dans ce conteneur** (pas de KVM) : aucun écran proposé n'a tourné ; les rendus « actuel » viennent
  de Robolectric, sans la carte.
- Les mesures de la photo réduite portent sur des images de 640 px au plus. Une photo de 12 Mpx réduite à 480 px garde
  plus de détail fin par pixel : elle tombera plus souvent à 400 ou 320 px. À refaire avec de vraies photos.
- Les conventions du KMZ (`doc.kml` à la racine, images dans `files/`, chemins relatifs dans `<img src>`) n'ont pas pu
  être relues dans la documentation de Google (domaine fermé, § 7).
- Pas dessinés, à montrer en aperçu avant d'être codés : l'écran « Régler la direction » (cône à tourner d'un doigt),
  le bouton « Nouveau » replié en rond pendant le défilement, la liste vide avec ce bouton, le thème sombre.
- L'`INDEX.md` de Library (§ 2).

## 5. Découpage proposé

Chaque tâche suit la règle des aperçus (rendu comparé à l'aperçu validé, capture de l'émulateur) et se termine par
`./gradlew check assembleDebug` vert et le contrôle sur émulateur de la CI.

### P41.14 — Photos des waypoints

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| **P41.14.1** Modèle, fichiers, base | `WaypointPhoto` (`:core`) ; table `waypoint_photos`, base version 4 (`AutoMigration(3, 4)`) ; dossier privé `photos/` ; réduction JPEG (Q3) et EXIF ; ménage au démarrage ; `TrackRepository` (ajouter, retirer, ordonner, compter) | migration testée (Robolectric) sur une base version 3 : données gardées ; ajouter puis retirer une photo efface fichier et ligne ; supprimer un waypoint efface ses photos et leurs fichiers ; un fichier sans ligne de plus de 24 h est effacé ; aucune erreur silencieuse (`SilentFailureTest`) |
| **P41.14.2** Galerie, fiche, dialogue, visionneuse | sélecteur de photos (10 au plus) ; bande de vignettes et tuile « Photo » (Q1) ; ligne « Photos » du dialogue ; visionneuse (glisser, pincer, ⋮) ; « Enregistrer dans la galerie » (Q4) ; liens du GPX montrés ; « … et ses 3 photos » à la suppression | rendus de la fiche, du dialogue et de la visionneuse conformes aux aperçus validés ; sur l'émulateur : 3 photos ajoutées depuis la galerie apparaissent dans l'ordre, « Mettre en premier » change l'ordre, « Enregistrer dans la galerie » crée l'image dans la galerie ; un lien d'un GPX importé s'ouvre dans le navigateur |
| **P41.14.3** Appareil photo et direction | viseur CameraX, prendre, reprendre, garder (Q2) ; direction au déclenchement : axe de l'objectif, déclinaison, moyenne de la dernière demi-seconde, aucune direction vers le sol ou le ciel ni avec l'objectif avant ; angle de champ ; lieu de la prise de vue ; « Boussole à calibrer » | tests JVM : téléphone droit tourné vers l'est = 90°, moyenne de 350° et 10° = 0°, objectif vers le sol = aucune direction ; sur l'émulateur (caméra simulée, capteurs virtuels réglés) : la photo garde la direction donnée aux capteurs à 2° près ; sur le téléphone de l'utilisateur : à 10° près d'un repère connu |
| **P41.14.4** Cône sur la carte | couche des cônes de taille fixe à l'écran, tournés avec la carte ; pastille (Q5) ; cône foncé de la photo affichée ; origine et pointillé (Q6) ; mêmes cônes pour les points du groupe | captures de l'émulateur à trois zooms : même taille à l'écran, conformes aux aperçus `04-*` ; mesure de la carte (protocole de `docs/specs/performance.md`) sans écart notable avec 100 waypoints à photos |
| **P41.14.5** Partage hors de ToolMap, KMZ | feuille « Partager » (Q7) ; envoi de plusieurs JPEG et d'un texte ; `KmlWriter` ; export KMZ (fiche, dossier) et import des images d'un KMZ (Q8) ; position dans les copies selon Q12 | tests JVM : aller-retour KMZ (mêmes photos, ordre et directions), chemins `..` ou absolus refusés, image de plus de 20 Mo et archive de plus de 200 Mo refusées ; sur l'émulateur : la feuille d'Android reçoit les photos et le texte ; un KMZ exporté puis réimporté donne le même waypoint |
| **P41.14.6** Photo dans le groupe | bloc photo dans la forme du point, réduction à 11,5 Kio (Q9) ; dialogue d'envoi (interrupteur, choix de la photo) ; feuille du point reçu et son cône ; « Garder dans mes waypoints » avec la photo **et le symbole** ; limite par membre (Q10) | tests JVM du bloc (écriture, lecture, bloc tronqué, version inconnue, image vide) et de la réduction (une photo ordinaire et une image d'herbe tiennent) ; un point avec photo tient dans 17 000 caractères une fois chiffré ; le lecteur d'aujourd'hui lit ce point et ignore la photo (test de non-régression) ; `firebase/database.rules.json` inchangé ; essai à deux émulateurs, puis sur deux téléphones par l'utilisateur |
| **P41.14.7** Sauvegarde et stockage | rubrique `photos` et format 3 (Q11) ; `photos` restaurée seulement avec `database` ; « Photo absente » ; jauge et total de la sauvegarde ; poids des photos sous la jauge du stockage ; `docs/specs/backup-format.md` complété | tests JVM : manifeste du format 3, restauration de `photos` sans `database` refusée ; sur l'émulateur : sauvegarde avec photos, données de l'application effacées, restauration : photos revenues ; une version d'aujourd'hui (format 2 au plus) qui ouvre ce fichier dit « Cette sauvegarde vient d'une version plus récente de ToolMap : mettez l'application à jour. » |

### P41.15 — Bibliothèque

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| **P41.15.1** Créer depuis la bibliothèque | bouton « Nouveau » et feuille « Créer » (Q13) ; « Créer dans ce dossier… » ; waypoint depuis la liste, position et pastille (Q14) ; trace et itinéraire enregistrés dans le dossier visé | rendus conformes aux aperçus `09-*` et `10-*` ; tests de `TracksViewModel` : un élément créé dans un dossier y est, une trace commencée depuis un dossier y est enregistrée ; sur l'émulateur : waypoint, trace, itinéraire et dossier créés depuis la liste |
| **P41.15.2** Effacer une zone depuis le stockage | « Effacer une zone… » ; cadre, feuille (poids, tuiles, zooms par défaut, cartes, stockage partagé), confirmation (Q15) ; travail en arrière-plan ; compactage sauté faute de place ; téléchargement du même stockage mis en pause | tests JVM : tuiles par zoom d'un cadre, zoom par défaut (2 × 2 tuiles) ; test sur un `.mbtiles` de test : seules les tuiles du cadre partent, la place est rendue, le compactage est sauté sans place ; sur l'émulateur, en mode avion : la zone effacée n'a plus de tuiles, le reste de la carte si |
| **P41.15.3** Effacer les tuiles d'un téléchargement | « Effacer ses tuiles » : les tuiles du téléchargement moins celles des autres zones terminées ; la zone quitte la liste | tests JVM : rectangle, polygone, couloir autour d'une trace ; deux zones qui se recouvrent : la part commune reste ; sur l'émulateur : deux zones, l'une effacée, l'autre intacte |

Ordre conseillé : P41.14.1, P41.14.2, P41.14.3, P41.14.4, P41.14.7, P41.14.5, P41.14.6 ; P41.15 est indépendant (petit
effort) et peut passer avant.

## 6. Décisions d'architecture proposées (sans numéro)

1. **Photos des waypoints** : fichiers JPEG réduits dans un dossier privé de l'application, une table Room
   `waypoint_photos` (base version 4) ; le modèle `Waypoint` et le GPX ne changent pas.
2. **Direction de prise de vue** (si Q2 = A ou C) : mesurée par l'appareil photo de ToolMap (CameraX) au déclenchement,
   selon l'axe de l'objectif (`remapCoordinateSystem(AXIS_X, AXIS_Z)`), en degrés vrais (déclinaison ajoutée) ; aucune
   direction plutôt qu'une direction fausse.
3. **Photo d'un point du groupe** : dans la forme du message `POINT` d'un waypoint (WebP de 11,5 Kio au plus, bloc
   versionné), sans nouveau message ni règle du serveur ; nombre de points avec photo limité par membre. Complète
   ADR-113.
4. **Sauvegarde format 3** : rubrique `photos`, restaurée seulement avec la base. Complète `docs/specs/backup-format.md`.
5. **KMZ pour un export avec photos** : `KmlWriter` dans `:core` ; import des images d'un KMZ avec des bornes de taille
   et de chemin.
6. **Effacement de tuiles par zone** : `StorageManager.purgeArea` dans un travail en arrière-plan, compactage seulement
   s'il y a la place ; pour un téléchargement, ses tuiles moins celles des autres zones terminées.

## 7. Domaines réseau fermés

- `developers.google.com` : refusé par le proxy (403) ; documentation KML et KMZ non relue.
- `commons.wikimedia.org` : refusé par le proxy (403) ; photos libres prises dans scikit-image (PyPI) à la place.
- `repo1.maven.org` : trop de demandes (429) pendant le téléchargement de la bibliothèque d'Android de Robolectric ;
  contourné par le miroir de Maven Central de Google (`maven-central.storage-download.googleapis.com`), par un script
  d'initialisation de Gradle temporaire, hors du dépôt.
- `github.com/JRRocks/Library` : pas un refus du réseau, mais le rattachement du dépôt refusé (§ 2).

## 8. Remarques pour la session principale

- Le « Un waypoint n'a ni photo ni note » du § 3.7 n'est plus vrai pour la note : la description existe (« + Ajouter
  une description »). Seules les photos manquent.
- Défaut trouvé : « Garder dans mes waypoints » d'un point du groupe **perd son symbole** (`ShareViewModel.keepShare`
  crée le waypoint sans `sym`, alors que `GroupPoint` le porte). Corrigé par P41.14.6 dans la variante recommandée ; à
  corriger de toute façon, même sans photos.
- Les spécifications décrivent chaque fois la variante recommandée ; les réponses aux questions peuvent changer les
  § 5 à 11 de `waypoint-photos.md` et les § 1 et 2 de `library-create-purge.md`.

Reprise en cours après l'essai sur l'émulateur du 0d504c5 (18 points) : aperçus refaits sur les captures réelles,
textes et images PNG pas encore à jour. Ne pas transmettre.
