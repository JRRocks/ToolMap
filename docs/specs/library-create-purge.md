# Bibliothèque : créer depuis la liste, effacer les tuiles d'une zone (P41.15, proposition A13)

Statut : **conception du 2026-12-08, en attente des choix de l'utilisateur**. Rien n'est codé. Aperçus, questions et
rapport : `docs/previews/p41-waypoints/`. « Q13 »… renvoient à `questions.md` ; la variante écrite ici est celle que je
recommande. Les photos des waypoints (A10) sont dans `docs/specs/waypoint-photos.md`.

Écarts relevés dans `docs/specs/ui-index.md` : « Nouvelle trace / nouvel itinéraire / nouveau waypoint depuis la
liste : 🕳️ (seulement depuis la carte) » ; « STORAGE … 🕳️ purge par zone (annoncée en P2.5) ».

## 1. Créer depuis la bibliothèque (Q13, Q14)

### Ce qui existe

- Écran « Traces et waypoints » (`tracks/TracksScreen.kt`) : barre du haut (recherche, import), tri et filtres, bouton
  texte « + Nouveau dossier », dossiers dépliables avec ⋮ (Renommer, Nouveau sous-dossier, Déplacer vers…, Exporter en
  GPX…, Partager, Supprimer), puis les éléments. Rendu actuel : `docs/previews/p41-waypoints/img/09-bibliotheque-actuel.png`.
- Créer n'existe que depuis la carte : tuiles « Waypoint ici », « Croquis », « Dessiner un itinéraire » du panneau
  Traces, et « Dessiner un itinéraire sur la carte » de la liste vide. Le dessin sait déjà commencer une trace à la main
  (`DrawViewModel.startNewTrack`) ou un itinéraire (`startNewRoute`) ; le dialogue du waypoint (`WaypointDialog`) s'ouvre
  déjà par-dessus la liste pour « Modifier… ».

### Ce que l'on fait

- Variante A de Q13 (aperçus `09-bibliotheque-A.png`, `09-bibliotheque-A-menu.png`) : un **bouton flottant
  « Nouveau »** en bas à droite de la liste, comme « Nouvelle zone » des Téléchargements. Il ouvre une feuille
  « Créer » :

  | Ligne | Sous-titre | Geste |
  |---|---|---|
  | **Waypoint** | « À votre position ou au centre de la carte » | dialogue du waypoint par-dessus la liste (Q14) |
  | **Trace dessinée** | « Tracée à la main sur la carte » | carte, `startNewTrack()` |
  | **Itinéraire** | « Calculé sur les chemins, étape par étape » | carte, `startNewRoute()` |
  | **Dossier** | « Pour ranger vos traces et waypoints » | dialogue « Nouveau dossier » d'aujourd'hui |

  Le bouton texte « + Nouveau dossier » quitte le haut de la liste (il passe dans la feuille) : une ligne de liste de
  plus à l'écran. Le bouton se replie en rond (+) quand on fait défiler la liste vers le bas, comme Material 3 le
  prévoit, pour ne pas cacher le ⋮ de la dernière ligne.
- Dans un dossier : le « Nouveau sous-dossier » du ⋮ devient **« Créer dans ce dossier… »**, qui ouvre la même feuille ;
  ce qui est créé va dans ce dossier (`folderId`), y compris une trace ou un itinéraire dessinés sur la carte (le dessin
  garde le dossier visé jusqu'à l'enregistrement).
- **Waypoint depuis la liste** (Q14, variante A, aperçu `10-waypoint-liste.png`) : la position est **votre position**
  si le GPS en a une de moins de 2 minutes, sinon **le centre de la carte** ; une puce sous les coordonnées le dit
  (« Votre position · ± 8 m » ou « Centre de la carte ») et se touche pour passer de l'un à l'autre ; « Modifier les
  coordonnées et l'altitude » reste là pour une saisie. Enregistrer laisse sur la liste, l'élément nouveau en vue,
  avec « Waypoint enregistré · Voir sur la carte ».
- Trace et itinéraire : la carte s'ouvre sur sa dernière vue, en mode dessin ; une fois enregistrés, ils sont sur la
  carte comme aujourd'hui (on ne revient pas à la liste).
- La liste vide garde son texte ; le bouton « Nouveau » y est aussi.

### Tests

Robolectric : rendu de la liste avec le bouton, feuille « Créer », dialogue du waypoint ouvert depuis la liste (les deux
positions) ; tests de `TracksViewModel` : l'élément créé dans un dossier y reste, la trace dessinée commencée depuis un
dossier y est enregistrée.

## 2. Effacer les tuiles d'une zone (Q15)

### Ce qui existe

- `StorageManager.purgeArea(sourceId, Bounds, IntRange)` (`data/…/storage/StorageManager.kt`) : efface les tuiles qui
  **touchent** un rectangle aux zooms donnés (`MbTilesFile.deleteInArea`), puis compacte le fichier (`VACUUM`). Testé,
  jamais appelé par l'interface. `MbTilesFile.countTiles` compte les tuiles d'une emprise.
- Un fichier `.mbtiles` par **stockage de tuiles**, partagé par les cartes qui ont les mêmes tuiles (ADR-031) : effacer
  dans un stockage l'efface pour toutes ces cartes.
- « Stockage hors ligne » (`STORAGE`) : ⋮ de chaque stockage : Exporter, Effacer les tuiles de plus de 30 j, Tout
  effacer (ou Supprimer cette carte). Rendu actuel : `11-stockage-actuel.png`.
- « Téléchargements » : ⋮ d'une zone terminée : « Retirer de la liste » (« Les tuiles restent sur le téléphone »).
- « Enregistrer une zone » : cadre à l'écran, feuille avec poids, zoom maximal, cartes ; rendu actuel :
  `12-zone-actuel.png`.

### Ce que l'on fait (Q15, variante A : deux entrées)

1. **Stockage hors ligne**, ⋮ d'un stockage : « **Effacer une zone…** » entre « Effacer les tuiles de plus de 30 j » et
   « Tout effacer » (aperçu `11-stockage-menu.png`). La carte s'ouvre avec le **cadre** d'« Enregistrer une zone »
   (même poignée de taille) et une feuille « Effacer une zone » (aperçu `12-purge-A.png`) :
   - en grand « 38.2 Mo » (nombres écrits comme dans le reste de l'application), dessous « 2 340 tuiles à
     effacer » (comptées dans le cadre, recomptées quand il bouge) ;
   - « Zooms » : curseur à deux bouts, **par défaut du premier zoom où le cadre couvre au moins 2 × 2 tuiles jusqu'au
     plus grand zoom stocké** ; plus bas, une tuile déborde largement du cadre : on la garde (peu de tuiles, légères) ;
   - « Cartes » : les stockages qui ont des tuiles dans le cadre, cochables, celui d'où l'on vient coché ; un stockage
     partagé le dit (« IGN Cartes · aussi IGN Cartes + relief ») ;
   - bouton **Effacer la zone** (couleur d'erreur), puis confirmation « Effacer cette zone ? » : « 2 340 tuiles
     (38.2 Mo) de « IGN Cartes » dans le cadre, zooms 12 à 17. Elles ne seront plus disponibles hors ligne. », et pour
     un stockage partagé « « IGN Cartes + relief », qui partage ces tuiles, les perd aussi. » · Annuler · Effacer
     (aperçu `12-purge-confirmation.png`).
2. **Téléchargements**, ⋮ d'une zone terminée : « **Effacer ses tuiles** » (aperçu `13-telechargements-menu.png`) :
   pas de cadre à régler, la zone est connue (rectangle, polygone ou couloir autour d'une trace, mêmes zooms). Les tuiles
   effacées sont exactement celles de ce téléchargement (recalculées par le même planificateur), **moins celles d'une
   autre zone terminée de la liste**, qui restent. Confirmation comme ci-dessus ; la zone quitte ensuite la liste.

Pendant l'effacement : barre « Effacement… », puis « Compactage du fichier… » (le `VACUUM` d'un fichier de plusieurs Go
peut durer une minute et demande autant de place libre que le fichier : sans cette place, le compactage est sauté et le
dit, « La place sera rendue au prochain compactage »). Résultat : « Tuiles effacées : 2 340 · 38.2 Mo libérés ». Tout
se fait dans un `CoroutineWorker` (l'écran peut se fermer) ; un téléchargement en cours dans le même stockage est mis en
pause pendant l'effacement.

Variante B de Q15 (aperçu `12-purge-B.png`) : un seul outil de zone, « Enregistrer une zone », avec en tête un choix
« Enregistrer | Effacer ». Variante C : A et B.

### Tests

JVM : nombre de tuiles par zoom pour un cadre, zoom par défaut (2 × 2 tuiles), tuiles d'un téléchargement moins celles
des autres zones (rectangle, polygone, couloir). `data` (Robolectric) : effacement dans un `.mbtiles` de test, place
rendue, compactage sauté faute de place. Rendus de la feuille, du menu et de la confirmation.

## 3. À vérifier

Sur l'émulateur du poste : le cadre et le compte de tuiles sur une vraie carte stockée ; sur un téléphone : durée du
compactage d'un gros fichier (plusieurs Go), sur carte SD comprise.
