# P41.14 et P41.15 — Questions pour l'utilisateur

Conception du 8 décembre 2026 : photos des waypoints et leur partage (A10), deux gestes de la bibliothèque (A13).
Rien n'est codé. Les images sont dans `docs/previews/p41-waypoints/img/` (largeur d'un téléphone, 360 dp) ; la page
`docs/previews/p41-waypoints/index.html` les montre toutes, rangées comme ci-dessous. Spécifications :
`docs/specs/waypoint-photos.md` et `docs/specs/library-create-purge.md`.

Pour chaque question, la première réponse est celle que je recommande. Une réponse peut être courte : « Q1 A, Q2 C… ».

---

## Photos des waypoints

### Q1. Où montrer les photos dans la fiche d'un waypoint ?

À regarder : `01-fiche-actuel.png`, `01-fiche-A.png`, `01-fiche-A-sans-photo.png`, `01-fiche-B.png`, `01-fiche-C.png`.

- **A (recommandée)** : une bande de vignettes sous le nom (trois photos et « Ajouter » tiennent sur l'écran, la bande
  défile au-delà), la direction de prise de vue écrite sur chaque vignette. Sans photo, la fiche garde sa hauteur et
  gagne une tuile « Photo » à côté d'« Alerte de proximité » et « Modifier ».
- **B** : une grande photo en tête de la fiche (« 1 / 3 », glisser pour la suivante) : plus belle, mais la fiche monte
  jusqu'au tiers de l'écran et cache la carte.
- **C** : une tuile « Photos · 3 » seulement : la fiche ne grandit pas, mais on ne voit aucune photo sans la toucher.

Dans les trois cas, les liens d'un GPX importé (« Page du sommet », gardés mais jamais montrés aujourd'hui) s'affichent
enfin dans la fiche, sous la description (visible sur `01-fiche-A-sans-photo.png`).

### Q2. Quel appareil photo ?

À regarder : `02-ajout.png`, `02-viseur.png`, `02-dialogue.png`.

- **A (recommandée)** : l'appareil photo **dans ToolMap**. Il lit la boussole et note la direction de prise de vue au
  moment où l'on appuie : c'est ce qui permet de dessiner le cône sur la carte. Il est déjà dans l'application (lecture
  des QR codes) : rien à ajouter. Les photos peuvent être un peu moins belles que celles de l'appareil photo du
  téléphone (modes nuit et HDR propres à chaque fabricant).
- **B** : l'appareil photo **du téléphone** : ses meilleures photos, mais **pas de direction** (elle ne pourrait être
  lue qu'au retour dans ToolMap, une fois le téléphone baissé : elle serait fausse). La direction se règle alors à la
  main, photo par photo.
- **C** : les deux : celui de ToolMap par défaut, et « Appareil photo du téléphone » en plus dans la feuille
  « Ajouter une photo ».

Dans tous les cas, « Choisir dans la galerie » est là aussi (jusqu'à 10 photos d'un coup, aucune permission demandée) ;
une photo de la galerie n'a de direction que si elle en porte une.

### Q3. Quelle taille pour les photos gardées par ToolMap ?

À regarder : rien (poids seulement).

- **A (recommandée)** : réduites à **2048 px** de grand côté (JPEG de bonne qualité) : environ 0,5 Mo par photo,
  100 photos ≈ 50 Mo. Assez pour zoomer sur un panneau ou une trace d'animal.
- **B** : **l'original**, tel quel : 3 à 12 Mo par photo selon le téléphone, 100 photos ≈ 0,5 à 1 Go ; pleine qualité
  pour imprimer.
- **C** : **1280 px** : environ 0,2 Mo par photo, plus léger, moins de détail quand on zoome.

### Q4. Les photos vont-elles aussi dans la galerie du téléphone ?

À regarder : `03-visionneuse.png`, `03-visionneuse-menu.png`.

- **A (recommandée)** : **non**, elles restent dans ToolMap (dossier privé de l'application, compris dans la sauvegarde
  de ToolMap) ; « Enregistrer dans la galerie » dans le menu de la visionneuse en copie une quand on le veut.
- **B** : **toujours** : chaque photo prise est aussi copiée dans la galerie (album « ToolMap ») ; elle profite de la
  sauvegarde en ligne du téléphone, mais existe en deux exemplaires, et supprimer l'une ne supprime pas l'autre.

### Q5. Quand dessiner la direction des photos (le cône) sur la carte ?

À regarder : `04-cone-A.png`, `04-cone-A-choisi.png`, `04-cone-B.png`, `04-cone-C.png`.

- **A (recommandée)** : une petite **pastille d'appareil photo** sur les waypoints qui ont des photos ; leurs **cônes
  apparaissent quand on touche le waypoint** (celui de la photo affichée plus foncé).
- **B** : les cônes **toujours** dessinés : tout se voit d'un coup d'œil, mais la carte se charge vite.
- **C** : **rien** tant qu'on ne touche pas le waypoint : rien ne dit qu'il a des photos.

Le cône garde la même taille à l'écran à tous les zooms ; son angle est celui de l'objectif.

### Q6. D'où part le cône ?

À regarder : `04-origine-A.png`, `04-origine-B.png` (une photo du sommet prise depuis la vallée).

- **A (recommandée)** : du **lieu où la photo a été prise**, quand le GPS le connaît ; un pointillé le relie au
  waypoint s'il en est à plus de 30 m. Sans ce lieu, le cône part du waypoint.
- **B** : **toujours du waypoint** : plus simple, mais une photo prise de loin pointe alors à côté de ce qu'elle montre.

### Q7. Comment partager un waypoint et ses photos hors de ToolMap ?

À regarder : `05-partage-actuel.png`, `05-partage-A.png`, `05-partage-B.png`.

- **A (recommandée)** : « Partager » ouvre une feuille à quatre lignes : **Photos et position** (pour une messagerie :
  les photos, le nom et les coordonnées en texte), **Fichier KMZ** (pour une autre application de cartes, avec les
  photos), **Fichier GPX** (sans les photos, comme aujourd'hui), **Envoyer au groupe**. Un waypoint sans photo garde le
  geste d'aujourd'hui.
- **B** : deux entrées dans le ⋮ de la fiche : « Partager (GPX) » et « Partager les photos ».
- **C** (pas d'image) : un seul envoi qui contient tout (photos, GPX et texte) ; chaque application en garde ce qu'elle
  sait lire, d'une façon qui change de l'une à l'autre.

### Q8. Quel fichier pour un waypoint avec ses photos ?

À regarder : `05-partage-A.png` (ligne « Fichier KMZ »).

- **A (recommandée)** : **KMZ** (Google Earth et la plupart des applications de cartes ouvrent ce format ; les photos
  sont dans le fichier et s'affichent dans la bulle du point). ToolMap relit ses propres KMZ avec les photos et leur
  direction.
- **B** : **GPX + photos dans un .zip** : le GPX est lu partout, mais presque aucune application ne suit ses liens vers
  les photos.
- **C** : les deux, au choix au moment d'exporter.

### Q9. Avec le groupe : quelle photo envoyer ?

À regarder : `06-groupe-actuel.png`, `06-groupe-A.png`, `06-groupe-B.png`, `06-groupe-recu-actuel.png`,
`06-groupe-recu.png`, `07-qualite.png` (deux vraies photos réduites par la règle de l'application).

- **A (recommandée)** : une **photo réduite**, dans le point lui-même (11 Ko au plus) : 480 px pour une photo
  ordinaire, 240 px pour de l'herbe ou du feuillage (assez pour reconnaître un lieu ou un obstacle, pas pour lire un
  panneau de loin). Rien à changer sur le serveur ; un membre qui n'a pas encore mis ToolMap à jour voit le waypoint
  sans la photo. « Garder dans mes waypoints » garde la photo (et le symbole, que l'on perd aujourd'hui).
- **B** : une photo de **bonne qualité** (≈ 120 Ko) envoyée en une dizaine de messages : nouveau type de message,
  invisible pour les membres qui n'ont pas mis ToolMap à jour, et dix fois plus de données relues par chaque téléphone
  à chaque connexion.
- **C** : **pas de photo** dans le groupe : seulement le partage hors de ToolMap (Q7).

### Q10. Combien de waypoints avec photo chaque membre peut-il avoir dans le groupe ?

À regarder : rien (limite technique). Chaque point avec photo pèse ≈ 17 Ko sur le serveur, relus par tous les
téléphones à chaque connexion ; au-delà de 8 Mo en tout, le groupe ne se lit plus (vers 480 points avec photo).

- **A (recommandée)** : **10 par membre** à la fois (20 membres × 10 = 3,4 Mo). Au-delà : « Déjà 10 photos dans le
  groupe : retirez-en une, ou envoyez sans photo. »
- **B** : **5 par membre** : plus léger sur un réseau faible, vite atteint pendant une sortie.
- **C** : pas de limite par membre, **200 pour tout le groupe** : un seul membre peut tout prendre.

### Q11. Les photos dans la sauvegarde de ToolMap ?

À regarder : `08-sauvegarde-actuel.png`, `08-sauvegarde-A.png`.

- **A (recommandée)** : une ligne **« Photos »** à part dans « Données et réglages », cochée : on peut la décocher pour
  une sauvegarde légère. La jauge montre leur poids.
- **B** : les photos comptent dans « Traces et waypoints » : pas de ligne en plus, mais pas de sauvegarde légère
  possible.

Dans les deux cas, une version d'avant qui ouvre une sauvegarde avec des photos demande de mettre l'application à jour
au lieu de dire que le fichier n'est pas une sauvegarde ToolMap.

### Q12. Les photos partagées hors de ToolMap gardent-elles leur position ?

À regarder : rien. Une photo prise par ToolMap porte, dans le fichier, la date, la position et la direction
(données EXIF, que lisent les galeries et les applications de cartes).

- **A (recommandée)** : **oui**, dans « Photos et position », le KMZ, « Partager cette photo » et « Enregistrer dans la
  galerie » : la photo d'un waypoint sert à dire où il est, et le waypoint partagé le dit déjà. Jamais dans le groupe
  (la photo y est réencodée, sans ces données).
- **B** : **retirée** des photos qui sortent de ToolMap ; la position ne part que dans le texte ou le fichier du
  waypoint.

---

## Bibliothèque

### Q13. Comment créer une trace, un itinéraire ou un waypoint depuis la bibliothèque ?

À regarder : `09-bibliotheque-actuel.png`, `09-bibliotheque-A.png`, `09-bibliotheque-A-menu.png`,
`09-bibliotheque-dossier.png`, `09-bibliotheque-B.png`, `09-bibliotheque-C.png`.

- **A (recommandée)** : un bouton **« Nouveau »** en bas à droite, comme « Nouvelle zone » des Téléchargements ; il
  ouvre une feuille « Créer » : Waypoint, Trace dessinée, Itinéraire, Dossier. « + Nouveau dossier » passe dans cette
  feuille. Dans le ⋮ d'un dossier, « Nouveau sous-dossier » devient « Créer dans ce dossier… » (même feuille, ce qui est
  créé va dans le dossier).
- **B** : un **« + »** dans la barre du haut : rien ne bouge dans la liste, mais le titre se coupe.
- **C** : « + Nouveau dossier » devient **« + Nouveau… »** : rien ne bouge, mais il disparaît quand on fait défiler la
  liste.

Une trace ou un itinéraire s'ouvrent sur la carte, en mode dessin, comme aujourd'hui depuis la carte.

### Q14. Un waypoint créé depuis la liste : à quelle position ?

À regarder : `10-waypoint-liste.png`.

- **A (recommandée)** : **votre position** si le GPS en a une récente (moins de 2 minutes), sinon **le centre de la
  carte** ; une pastille le dit et se touche pour passer de l'une à l'autre. Les coordonnées restent modifiables.
- **B** : toujours **le centre de la carte** (sa dernière vue).
- **C** : toujours **votre position** ; sans GPS, les coordonnées sont à saisir.

### Q15. Effacer les tuiles enregistrées d'une zone précise : par où ?

À regarder : `11-stockage-actuel.png`, `11-stockage-menu.png`, `12-zone-actuel.png`, `12-purge-A.png`,
`12-purge-confirmation.png`, `12-purge-B.png`, `13-telechargements-actuel.png`, `13-telechargements-menu.png`.

- **A (recommandée)** : **deux entrées**. Dans « Stockage hors ligne », le ⋮ d'une carte gagne « Effacer une zone… » :
  on cadre la zone sur la carte (même cadre qu'« Enregistrer une zone »), la feuille dit le poids et le nombre de
  tuiles, les zooms et les cartes touchées, puis on confirme. Dans « Téléchargements », le ⋮ d'une zone terminée gagne
  « Effacer ses tuiles » : pas de cadre à régler ; les tuiles d'une autre zone terminée restent.
- **B** : **un seul outil** « Zone hors ligne » : Enregistrer | Effacer, en tête de l'outil de zone d'aujourd'hui.
- **C** : **A et B**.

Les cartes qui partagent les mêmes tuiles (par exemple « IGN Cartes » et « IGN Cartes + relief ») les perdent
ensemble : la feuille et la confirmation le disent.
