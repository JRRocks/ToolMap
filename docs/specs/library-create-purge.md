# Bibliothèque : créer depuis la liste, effacer les tuiles d'une zone (P41.15, proposition A13)

Statut : **conception du 2026-12-08, choix de l'utilisateur du 2026-12-09 appliqués** : Q13 A, Q14 A, Q15 A, Q16 A.
Réponses transmises par la session maître, recopiées telles quelles : Q13 « a, bouton « Nouveau » + feuille » ; Q14 « a,
position, sinon centre » ; Q15 « a, deux entrées » ; Q16 « a, pétrole, comme le reste ». Rien n'est codé. Aperçus,
questions et rapport : `docs/previews/p41-waypoints/`. « Q13 »… renvoient à `questions.md` ; la variante écrite ici est
la variante choisie, les autres restent décrites, marquées « non retenue ». Les photos des waypoints (A10) sont dans
`docs/specs/waypoint-photos.md`.

Les aperçus sont dessinés sur les captures de l'application réelle (APK 0.4.293, émulateur, 411 × 914 dp, en français :
`docs/previews/p41-captures/`). Les nombres s'écrivent comme l'application les écrit (`formatBytes` : « 7,2 Mo »,
« 296 Ko » ; « %d tuiles », sans espace dans le nombre) et suivent un seul jeu de valeurs pour la sauvegarde, le
stockage, l'effacement et les téléchargements (`rapport.md`, « Une seule histoire »).

Écarts relevés dans `docs/specs/ui-index.md` : « Nouvelle trace / nouvel itinéraire / nouveau waypoint depuis la
liste : 🕳️ (seulement depuis la carte) » ; « STORAGE … 🕳️ purge par zone (annoncée en P2.5) ».

## 1. Créer depuis la bibliothèque (Q13, Q14)

### Ce qui existe

- Écran « Traces et waypoints » (`tracks/TracksScreen.kt`, captures `bibliotheque-ligne-menu.jpg`,
  `bibliotheque-dossier-menu.jpg`, `bibliotheque-sombre.jpg`) : barre du haut (titre et compteurs, « 7 traces · aucun
  itinéraire · 10 waypoints » dans les aperçus, recherche, import), tri et filtres en puces, bouton texte « + Nouveau dossier », dossiers
  dépliables, puis les éléments. ⋮ d'un dossier : Renommer, Nouveau sous-dossier, Déplacer vers…, Exporter en GPX…,
  Partager, Supprimer. ⋮ d'une ligne : Modifier…, Afficher sur la carte, Renommer, Déplacer vers…, Exporter en GPX…,
  Partager, Supprimer. Menus en texte seul, ouverts sous leur ⋮ (au-dessus quand la place manque dessous). Aperçu
  actuel : `img/09-bibliotheque-actuel.png`.
- Créer n'existe que depuis la carte : tuiles « Waypoint ici », « Croquis », « Dessiner un itinéraire » du panneau
  Traces, et « Dessiner un itinéraire sur la carte » de la liste vide. Le dessin sait déjà commencer une trace
  (`DrawViewModel.startNewTrack`) ou un itinéraire (`startNewRoute`) ; le dialogue du waypoint (`WaypointDialog`) s'ouvre
  déjà par-dessus la liste pour « Modifier… », clavier sorti (capture `nouveau-waypoint-clavier.jpg`).

### Ce que l'on fait

- Q13 A, choisie (aperçus `09-bibliotheque-A.png`, `09-bibliotheque-A-creer.png`) : un **bouton flottant
  « Nouveau »** (étendu, pétrole, 56 dp, coins de 14 dp, à 16 dp du bord droit, au-dessus de la barre de gestes), comme
  « Nouvelle zone » des Téléchargements. Il ouvre une feuille « Créer » (lignes de 64 dp, icônes en
  `onSurfaceVariant` comme les feuilles de l'application) :

  | Ligne | Sous-titre | Geste |
  |---|---|---|
  | **Nouveau waypoint** | « À votre position ou au centre de la carte » | dialogue du waypoint par-dessus la liste (Q14) |
  | **Nouveau tracé** | « Dessiné sur la carte » | carte, `startNewTrack()` |
  | **Nouvel itinéraire** | « Calculé sur les chemins, étape par étape » | carte, `startNewRoute()` |
  | **Nouveau dossier** | « Pour ranger traces et waypoints » | dialogue « Nouveau dossier » d'aujourd'hui |

  « Nouveau tracé » reprend le nom de l'application pour une trace dessinée (et non « à la main », qui fait penser au
  croquis « Au stylo »).
- Le bouton texte « + Nouveau dossier » quitte le haut de la liste (il passe dans la feuille) : une ligne de liste de
  plus à l'écran.
- Comme tout bouton flottant, il passe sur la ligne du bas ; pour en cacher le moins possible, il **se replie en
  bouton (+)** de 56 dp (coins de 14 dp, comme déplié) dès que la liste défile vers le bas (aperçu
  `09-bibliotheque-A-replie.png`) et reprend « Nouveau » quand elle remonte ; la liste garde **88 dp de marge sous sa
  dernière ligne**, pour que chaque ligne, la dernière comprise, son œil et son ⋮ puissent remonter au-dessus du
  bouton (aperçu `09-bibliotheque-A-fin.png`).
- Dans un dossier : le « Nouveau sous-dossier » du ⋮ devient **« Créer dans ce dossier… »** (aperçu
  `09-bibliotheque-dossier.png`), qui ouvre la même feuille titrée « Créer dans « cerknicko-jezero » » (aperçu
  `09-bibliotheque-dossier-creer.png`) ; ce qui est créé va dans ce dossier (`folderId`), y compris une trace ou un
  itinéraire dessinés sur la carte (le dessin garde le dossier visé jusqu'à l'enregistrement). « Nouveau dossier » de
  cette feuille crée le sous-dossier.
- Le ⋮ d'un dossier et celui d'une ligne gagnent aussi « Exporter en KMZ… » sous « Exporter en GPX… » (photos des
  waypoints, `waypoint-photos.md` § 9.1 ; aperçu `09-bibliotheque-ligne.png`, menu d'« Aiguille du Midi », près du
  bas de la liste, ouvert au-dessus de son ⋮ faute de place dessous).
- La liste vide garde son texte, « Importer un fichier… » et « Dessiner un itinéraire sur la carte » ; le bouton
  « Nouveau » y est aussi (aperçu `09-bibliotheque-vide.png`). Thème sombre : `09-bibliotheque-sombre.png` (bouton
  turquoise clair, texte sombre, comme les boutons pleins sombres de l'application).
- **Waypoint depuis la liste** (Q14 A, choisie, aperçus `10-waypoint-liste.png`, `10-waypoint-liste-centre.png`) : le
  dialogue « Nouveau waypoint » s'ouvre sur la liste, clavier sorti, nom « Waypoint 1 » choisi ; l'écran se raccourcit
  au-dessus du clavier et les boutons Annuler, Y aller, Enregistrer restent visibles. La position est **votre
  position** si le GPS en a une de moins de 2 minutes, sinon **le centre de la carte** (sa dernière vue) ; une puce sous
  les coordonnées le dit (« Votre position · ± 5 m » ou « Centre de la carte », icône d'échange) et se touche pour passer
  de l'un à l'autre ; l'altitude suit (« 1035 m · relief », crayon pour la changer) ; le menu « DD » des coordonnées et
  leur saisie restent là. Dessous : « Ajouter une photo », « Ajouter une description ».
- Non retenues : Q14 B (aperçu `10-waypoint-liste-B.png`), toujours le centre de la carte, puce sans échange ; Q14 C
  (aperçu `10-waypoint-liste-C.png`), toujours votre position ; sans position, « En attente de votre position… » et
  « Saisir les coordonnées », « Y aller » et « Enregistrer » grisés jusqu'à la première position.
- Enregistrer laisse sur la liste, l'élément nouveau en vue et surligné un instant (`secondaryContainer`), avec
  « Waypoint enregistré. » et l'action « **Voir sur la carte** » (chaîne `waypoint_saved` d'aujourd'hui ; aperçu
  `10-waypoint-enregistre.png`, bouton replié en (+) puisque la liste a défilé). Le temps du message, le bouton
  remonte au-dessus de lui (Scaffold) et la marge sous la dernière ligne grandit d'autant (148 dp au lieu de 88) : la
  dernière ligne, son œil et son ⋮ restent au-dessus du bouton.
- Trace et itinéraire : la carte s'ouvre sur sa dernière vue, en mode dessin ; une fois enregistrés, ils sont sur la
  carte comme aujourd'hui (on ne revient pas à la liste).
- Non retenues : Q13 B (aperçu `09-bibliotheque-B.png`), un « + » dans la barre du haut, à gauche de la recherche ; les
  compteurs se coupent (« 7 traces · aucun itinéraire · 10 way… »). Q13 C (aperçu `09-bibliotheque-C.png`) :
  « + Nouveau dossier » devient « + Nouveau… », qui ouvre la même feuille et défile avec la liste.

### Tests

Robolectric (en `fr-FR`) : rendu de la liste avec le bouton, déplié et replié, feuille « Créer », dialogue du waypoint
ouvert depuis la liste (les deux positions, clavier sorti) ; tests de `TracksViewModel` : l'élément créé dans un
dossier y reste, la trace dessinée commencée depuis un dossier y est enregistrée.

## 2. Effacer les tuiles d'une zone (Q15)

### Ce qui existe

- `StorageManager.purgeArea(sourceId, Bounds, IntRange)` (`data/…/storage/StorageManager.kt`) : efface les tuiles qui
  **touchent** un rectangle aux zooms donnés (`MbTilesFile.deleteInArea`), puis compacte le fichier (`VACUUM`). Testé,
  jamais appelé par l'interface. `MbTilesFile.countTiles` compte les tuiles d'une emprise.
- Un fichier `.mbtiles` par **stockage de tuiles**, partagé par les cartes qui ont les mêmes tuiles (ADR-031) : effacer
  dans un stockage l'efface pour toutes ces cartes (l'écran le dit déjà : « Tuiles partagées par 2 cartes »).
- « Stockage hors ligne » (`STORAGE`, capture `stockage-menu.jpg`) : jauge du téléphone (« 2,6 Go utilisés », « sur
  8,3 Go », « Tuiles de ToolMap : 7,9 Mo · 4 cartes »), puis les cartes de la plus lourde à la plus légère
  (OpenStreetMap 7,2 Mo · 247 tuiles · zooms 7 à 17 ; Terrarium (altitudes) 296 Ko ; SnowBase Map 192 Ko ; IGN
  Photographies aériennes 156 Ko) ; ⋮ de chaque carte (≈ 222 dp de large) : Exporter, Effacer les tuiles de plus de
  30 j, Tout effacer (ou Supprimer cette carte). Confirmation (capture `stockage-tout-effacer-confirmation.jpg`) : le
  nom de la carte en titre, aligné à gauche, sans icône ; « Effacer toutes les tuiles de « SnowBase Map » ? Elles ne
  seront plus disponibles hors ligne. » ; Annuler · Confirmer, en pétrole.
- « Téléchargements » (captures `telechargements.jpg`, `telechargements-menu.jpg`) : ⋮ d'une zone terminée :
  « Retirer de la liste » (icône, « Les tuiles restent sur le téléphone »). Aperçu actuel
  `13-telechargements-actuel.png` (zone « Zone du 8 déc. 2026 à 18:11 » : 19 tuiles · 299 Ko · OpenStreetMap ·
  le 8 déc.).
- « Enregistrer une zone » (capture `enregistrer-une-zone.jpg`, aperçu `12-zone-actuel.png`) : cadre à quatre poignées
  rondes, extérieur voilé, boîtes de la carte et + − ; feuille : bandeau (titre, aide, ✕), poids (« 17,6 Mo »),
  « 5,7 Go libres », « 529 tuiles à télécharger · 37 déjà stockées », « Zoom maximal 16 » et son curseur, « Cartes ·
  OpenStreetMap · 1 sur 1 », bouton pétrole « Enregistrer la zone ».
- Page « Hors ligne » du panneau Cartes (capture `hors-ligne-clair.jpg`, aperçu `12-hors-ligne-actuel.png`) : Mode
  hors ligne, Couverture, « **Enregistrer une zone · Pour l'utiliser hors ligne** », Téléchargements, Stockage.

### Ce que l'on fait (Q15 A, choisie : deux entrées)

1. **Stockage hors ligne**, ⋮ d'une carte : « **Effacer une zone…** » entre « Effacer les tuiles de plus de 30 j » et
   « Tout effacer » (aperçu `11-stockage-menu.png`). La carte s'ouvre avec le **cadre** d'« Enregistrer une zone »
   (mêmes poignées, extérieur voilé, boîtes et + −) et une feuille « Effacer une zone » de la même forme (aperçu
   `12-purge-A.png`) :
   - en grand « 1,0 Mo », à droite « 5,7 Go libres », dessous « 36 tuiles à effacer » (tuiles stockées dans le cadre,
     recomptées quand il bouge) ;
   - « Zooms » et « 13 à 17 » : curseur à deux bouts, **par défaut du premier zoom où le cadre couvre au moins 2 × 2
     tuiles jusqu'au plus grand zoom stocké** ; plus bas, une tuile déborde largement du cadre : on la garde (peu de
     tuiles, légères) ;
   - « Cartes · OpenStreetMap · 1 sur 1 » : les cartes qui ont des tuiles dans le cadre, cochables, celle d'où l'on
     vient cochée ; un stockage partagé le dit, comme l'écran du stockage ;
   - bouton **Effacer la zone**, **pétrole** comme « Enregistrer la zone » (Q16 A, choisie) : l'application n'a pas de
     bouton rouge. Non retenu : cadre, poignées, curseur et bouton en couleur d'erreur (Q16 B, aperçu
     `12-purge-A-rouge.png`) ;
   - confirmation au style de l'application (aperçu `12-purge-confirmation.png`) : titre « OpenStreetMap », « Effacer
     36 tuiles (1,0 Mo) de « OpenStreetMap » dans le cadre, zooms 13 à 17 ? Elles ne seront plus disponibles hors
     ligne. », Annuler · Confirmer ; pour un stockage partagé, une phrase de plus, par exemple « Les 2 cartes qui
     partagent ces tuiles les perdent aussi. ».
2. **Téléchargements**, ⋮ d'une zone terminée : « **Effacer ses tuiles** » sous « Retirer de la liste », même style
   (icône `layers_clear`, « 299 Ko ; les autres zones restent » ; aperçu `13-telechargements-menu.png`) : pas de
   cadre à régler, la zone est connue (rectangle, polygone ou couloir autour d'une trace, mêmes zooms). Les tuiles
   effacées sont exactement celles de ce téléchargement (recalculées par le même planificateur), **moins celles d'une
   autre zone terminée de la liste**, qui restent. Confirmation comme ci-dessus ; la zone quitte ensuite la liste.

Pendant l'effacement, le bouton de la feuille devient la progression (tonal, qui se remplit) : « Effacement… 24 sur 36
tuiles » (aperçu `12-purge-effacement.png`), puis « Compactage du fichier… » (barre sans fin, aperçu
`12-purge-compactage.png`) ; le `VACUUM` d'un fichier de plusieurs Go peut durer une minute et demande autant de place
libre que le fichier : sans cette place, le compactage est sauté et le dit, « La place sera rendue au prochain
compactage ». La feuille peut se fermer : tout se fait dans un `CoroutineWorker` ; un téléchargement en cours dans le
même stockage est mis en pause pendant l'effacement. Résultat (aperçu `12-purge-fin.png`) : retour au stockage,
OpenStreetMap à 6,2 Mo · 211 tuiles, « Tuiles de ToolMap : 6,9 Mo », et « Tuiles effacées : 36 · 1,0 Mo libérés »
(chaîne `storage_purged_count` d'aujourd'hui, poids ajouté).

Non retenue : Q15 B (aperçus `12-purge-B.png`, `12-hors-ligne-B.png`), un seul outil de zone, nommé « **Zone hors
ligne** » : le bandeau porte ce nom, un choix « Enregistrer | Effacer » se place sous lui (la feuille grandit de 56 dp,
les + − montent avec elle), puis vient la feuille de l'action choisie ; l'entrée de la page Hors ligne devient « Zone
hors ligne · Enregistrer ou effacer les tuiles d'une zone ». Avec Q15 A, le bandeau et l'entrée gardent
« Enregistrer une zone · Pour l'utiliser hors ligne », et l'effacement passe par le stockage et les téléchargements.
Q15 C (A et B) n'est pas retenue non plus.

### Tests

JVM : nombre de tuiles par zoom pour un cadre, zoom par défaut (2 × 2 tuiles), tuiles d'un téléchargement moins celles
des autres zones (rectangle, polygone, couloir). `data` (Robolectric) : effacement dans un `.mbtiles` de test, place
rendue, compactage sauté faute de place. Rendus (en `fr-FR`) de la feuille, de sa progression, du menu et de la
confirmation.

## 3. À vérifier

Sur l'émulateur du poste : le cadre et le compte de tuiles sur une vraie carte stockée ; sur un téléphone : durée du
compactage d'un gros fichier (plusieurs Go), sur carte SD comprise.
