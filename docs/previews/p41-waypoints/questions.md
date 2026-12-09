# P41.14 et P41.15 — Questions pour l'utilisateur

Conception du 8 décembre 2026 : photos des waypoints et leur partage (A10), deux gestes de la bibliothèque (A13).
Rien n'est codé. Les images sont dans `docs/previews/p41-waypoints/img/` : écran de 411 × 914 dp, comme celui de
l'émulateur, dessiné sur les captures de l'application réelle (`docs/previews/p41-captures/`) ; « actuel » = l'écran
d'aujourd'hui. La page `docs/previews/p41-waypoints/index.html` les montre toutes, rangées comme ci-dessous.
Spécifications : `docs/specs/waypoint-photos.md` et `docs/specs/library-create-purge.md`.

Pour chaque question, la première réponse est celle que je recommande. Une réponse peut être courte : « Q1 A, Q2 C… ».

**Choix du 9 décembre 2026** (transmis par la session maître) : Q1 à Q16 sont répondues ; chaque réponse est écrite
sous sa question, les aperçus et les spécifications la suivent (`index.html` : « choisie », « non retenue »). Elles
laissent **deux questions, Q17 et Q18**, juste dessous.

---

## À trancher après les choix du 9 décembre

### Q17. Une photo de la galerie : que garde ToolMap de son côté ?

À regarder : `14-galerie.png`, `03-visionneuse.png`, `14-galerie-effacee-A.png`, `14-galerie-effacee-B.png`,
`07-qualite.png`, `08-sauvegarde-A.png`, `14-sauvegarde-originaux.png`.

Votre réponse à Q4 : « Prise avec l'app photo du téléphone, donc dossier dans la gallerie ». La photo prise depuis
ToolMap est rangée dans la galerie, album « ToolMap », à sa pleine qualité (Q3 B ; dans les aperçus, l'exemple de
4000 × 3000 · 3,6 Mo, 3 à 12 Mo selon le téléphone). Elle peut en partir : effacée à la main, ou retirée du téléphone
par une application de sauvegarde en ligne qui « libère de l'espace ». « Retirer du waypoint » ne l'efface jamais de la
galerie.

- **A (recommandée)** : une **copie réduite** dans ToolMap (2048 px, 0,5 à 0,7 Mo : colonne « Copie de ToolMap » de
  `07-qualite.png`). Si l'original quitte la galerie, le waypoint garde sa photo, un peu moins nette
  (`14-galerie-effacee-A.png`). La sauvegarde de ToolMap prend les copies : légère, 2,0 Mo pour 4 photos
  (`08-sauvegarde-A.png`).
- **B** : **rien** que le lien vers la galerie : aucune place prise en double. Si l'original quitte la galerie, la
  vignette dit « Effacée » et le cône disparaît (`14-galerie-effacee-B.png`). La sauvegarde de ToolMap copie les
  originaux : 14,4 Mo pour 4 photos au lieu de 2,0 (`14-sauvegarde-originaux.png`).
- **C** : une **copie entière** : rien ne se perd, mais chaque photo prend deux fois sa place sur le téléphone ;
  sauvegarde de 14,4 Mo.

Le dossier : l'album « ToolMap » (`DCIM/ToolMap`), où l'on retrouve d'un coup d'œil les photos des waypoints. Dites-le
s'il faut plutôt les mêler aux autres, dans le dossier de l'appareil photo.

### Q18. Les cônes « à un certain zoom, 17 » : dessinés d'office, ou au toucher ?

À regarder : `04-cone-A.png`, `04-cone-A-choisi.png`, `04-cone-17-office.png`, `04-cone-17-toucher.png`.

Votre réponse à Q5 : « a, pastille, cônes au toucher », avec « Les côtes apparaise à un certain zoom, 17 », lu « les
cônes apparaissent à un certain zoom, 17 ». Dans les deux lectures, au-dessous du zoom 17 il n'y a aucun cône : la
pastille seule, et la fiche s'ouvre sans cône (ses vignettes donnent la direction). Les images sont au zoom 17, celui
des captures (1:10 527) ; le zoom est celui des curseurs de zoom de l'application.

- **A (recommandée)** : à partir du zoom 17, **tous les cônes sont dessinés d'office**, sans toucher la carte
  (`04-cone-17-office.png`) ; toucher un waypoint fonce le cône de la photo choisie. À ce zoom, l'écran couvre moins
  d'un kilomètre de large : peu de waypoints, les cônes ne chargent pas la carte.
- **B** : à partir du zoom 17, les cônes d'un waypoint **seulement quand on le touche** (`04-cone-17-toucher.png` :
  « Séracs » touché, « Aiguille du Midi » garde sa pastille) ; au repos, la carte de `04-cone-A.png`.

---

## Photos des waypoints

### Q1. Où montrer les photos dans la fiche d'un waypoint ?

**Choix du 9 décembre : A** (bande de vignettes).

À regarder : `01-fiche-actuel.png`, `01-fiche-A.png`, `01-fiche-A-sans-photo.png`, `01-fiche-B.png`, `01-fiche-C.png`,
`01-fiche-sombre.png` (A en thème sombre).

- **A (recommandée)** : une bande de vignettes sous le nom (trois photos et « Ajouter » tiennent sur l'écran, la bande
  défile au-delà), la direction de prise de vue écrite sur chaque vignette. Sans photo, la fiche garde sa hauteur et
  gagne une tuile « Photo » à côté d'« Alerte de proximité » et « Modifier ».
- **B** : une grande photo en tête de la fiche (« 1 / 3 », glisser pour la suivante) : plus belle, mais la fiche monte
  et cache la carte.
- **C** : une tuile « Photos · 3 » seulement : la fiche ne grandit pas, mais on ne voit aucune photo sans la toucher.

Dans les trois cas, la fiche reste posée sur la carte voilée, comme aujourd'hui, et la carte glisse pour garder le
waypoint et ses cônes visibles au-dessus de la fiche (aujourd'hui elle ne bouge pas) ; les liens d'un GPX importé
(« Fiche de l'abri », gardés mais jamais montrés aujourd'hui) s'affichent enfin, sous la description
(`01-fiche-A-sans-photo.png`).

### Q2. Quel appareil photo ?

**Choix du 9 décembre : B** (appareil photo du téléphone). La direction se donne au retour dans ToolMap : on vise de
nouveau ce que montre la photo, avec le téléphone, ou on tourne le cône d'un doigt (`02-direction.png`) ; sans ce
geste, la photo n'a pas de direction. L'appareil photo dans ToolMap (A) et C ne sont pas retenus.

À regarder : `02-ajout.png`, `02-ajout-C.png`, `02-viseur.png`, `02-viseur-calibrer.png`, `02-viseur-garder.png`,
`02-dialogue-actuel.png`, `02-dialogue.png`, `02-dialogue-clavier.png`.

- **A (recommandée)** : l'appareil photo **dans ToolMap**. Il lit la boussole et note la direction de prise de vue au
  moment où l'on appuie : c'est ce qui permet de dessiner le cône sur la carte. Il est déjà dans l'application (lecture
  des QR codes) : rien à ajouter. Flash automatique, forcé ou coupé ; « Boussole à calibrer » quand elle est imprécise ;
  « Reprendre » ou « Garder » après chaque photo. Les photos peuvent être un peu moins belles que celles de l'appareil
  photo du téléphone (modes nuit et HDR propres à chaque fabricant).
- **B** : l'appareil photo **du téléphone** : ses meilleures photos, mais **pas de direction** (elle ne pourrait être
  lue qu'au retour dans ToolMap, une fois le téléphone baissé : elle serait fausse). La direction se règle alors à la
  main, photo par photo.
- **C** : les deux : celui de ToolMap par défaut, et « Appareil photo du téléphone » en plus dans la feuille
  « Ajouter une photo » (`02-ajout-C.png`).

Dans tous les cas, « Choisir dans la galerie » est là aussi (jusqu'à 10 photos d'un coup, aucune permission demandée) ;
une photo de la galerie n'a de direction que si elle en porte une. Le dialogue du waypoint gagne un bloc « Photos » ;
il s'ouvre clavier sorti, comme aujourd'hui, et ses boutons restent visibles (`02-dialogue-clavier.png`).

### Q3. Quelle taille pour les photos gardées par ToolMap ?

**Choix du 9 décembre : B** (« l'original, 3 à 12 Mo »). L'original reste dans la galerie (Q4) ; ce que ToolMap en
garde de son côté : Q17.

À regarder : `07-qualite.png` (colonne « Gardée par ToolMap »).

- **A (recommandée)** : réduites à **2048 px** de grand côté (JPEG de bonne qualité) : 0,5 à 0,7 Mo par photo (482 Ko
  et 652 Ko pour les deux photos de l'image), 100 photos ≈ 50 à 70 Mo. Assez pour zoomer sur un panneau ou une trace
  d'animal.
- **B** : **l'original**, tel quel : 3 à 12 Mo par photo selon le téléphone, 100 photos ≈ 0,5 à 1 Go ; pleine qualité
  pour imprimer.
- **C** : **1280 px** : environ 0,2 à 0,4 Mo par photo, plus léger, moins de détail quand on zoome.

### Q4. Les photos vont-elles aussi dans la galerie du téléphone ?

**Réponse du 9 décembre, sans choix** : « Prise avec l'app photo du téléphone, donc dossier dans la gallerie ». La
photo est rangée dans l'album « ToolMap » de la galerie (`14-galerie.png`) ; la visionneuse le dit et l'ouvre
(`03-visionneuse-menu.png` : « Ouvrir dans la galerie » remplace « Enregistrer dans la galerie »). Reste Q17.

À regarder : `03-visionneuse.png`, `03-visionneuse-menu.png`.

- **A (recommandée)** : **non**, elles restent dans ToolMap (dossier privé de l'application, compris dans la sauvegarde
  de ToolMap) ; « Enregistrer dans la galerie » dans le menu de la visionneuse en copie une quand on le veut.
- **B** : **toujours** : chaque photo prise est aussi copiée dans la galerie (album « ToolMap ») ; elle profite de la
  sauvegarde en ligne du téléphone, mais existe en deux exemplaires, et supprimer l'une ne supprime pas l'autre.

### Q5. Quand dessiner la direction des photos (le cône) sur la carte ?

**Choix du 9 décembre : A** (pastille, cônes au toucher), avec la note « Les côtes apparaise à un certain zoom, 17 » :
Q18.

À regarder : `04-cone-A.png`, `04-cone-A-choisi.png`, `04-cone-B.png`, `04-cone-C.png`.

- **A (recommandée)** : une petite **pastille d'appareil photo** sur les waypoints qui ont des photos ; leurs **cônes
  apparaissent quand on touche le waypoint** (celui de la photo affichée plus foncé), sous le voile de la fiche.
- **B** : les cônes **toujours** dessinés : tout se voit d'un coup d'œil, mais la carte se charge vite.
- **C** : **rien** tant qu'on ne touche pas le waypoint : rien ne dit qu'il a des photos.

Le cône garde la même taille à l'écran à tous les zooms ; son angle est celui de l'objectif.

### Q6. D'où part le cône ?

**Choix du 9 décembre : A.** Le lieu de la prise de vue est celui de l'EXIF, sinon votre position au retour de
l'appareil photo.

À regarder : `04-origine-A.png`, `04-origine-B.png` (photo du sommet prise depuis l'arête, à 180 m du waypoint).

- **A (recommandée)** : du **lieu où la photo a été prise**, quand le GPS le connaît ; un pointillé le relie au
  waypoint s'il en est à plus de 30 m. Sans ce lieu, le cône part du waypoint.
- **B** : **toujours du waypoint** : plus simple, mais une photo prise de loin pointe alors à côté de ce qu'elle montre.

### Q7. Comment partager un waypoint et ses photos hors de ToolMap ?

**Choix du 9 décembre : A** (la feuille à quatre lignes). Les photos qui partent sont les originaux (Q3 B).

À regarder : `05-partage-actuel.png`, `05-partage-A.png`, `05-partage-B.png`, `05-partage-C.png`.

- **A (recommandée)** : « Partager » ouvre une feuille à quatre lignes : **Photos et position** (pour une messagerie :
  les photos, le nom et les coordonnées en texte), **Fichier KMZ** (pour une application de cartes, avec les photos),
  **Fichier GPX** (sans les photos, comme aujourd'hui), **Envoyer au groupe** (seulement dans un groupe). Un waypoint
  sans photo garde le geste d'aujourd'hui.
- **B** : des entrées dans le ⋮ de la fiche : « Partager (GPX) », « Partager les photos » et, dans un groupe,
  « Envoyer au groupe ».
- **C** : un seul envoi qui contient tout (les photos, le GPX et un texte) par la feuille d'Android ; chaque
  application en garde ce qu'elle sait lire, d'une façon qui change de l'une à l'autre.

Aujourd'hui, « Envoyer au groupe » n'existe que depuis l'écran du partage (« Partager un des miens… », puis le
sélecteur « Partager dans le groupe ») : ce chemin reste dans les trois cas.

### Q8. Quel fichier pour un waypoint avec ses photos ?

**Choix du 9 décembre : A** (KMZ avec les photos) : 10,8 Mo pour les 3 originaux d'« Aiguille du Midi ».

À regarder : `05-partage-A.png` (ligne « Fichier KMZ »), `05-exporter.png`, `09-bibliotheque-ligne.png`.

- **A (recommandée)** : **KMZ** (Google Earth et la plupart des applications de cartes ouvrent ce format ; les photos
  sont dans le fichier et s'affichent dans la bulle du point). ToolMap relit ses propres KMZ avec les photos et leur
  direction. « Exporter » de la fiche propose KMZ ou GPX quand il y a des photos ; dans la bibliothèque, le ⋮ des
  lignes et des dossiers garde « Exporter en GPX… » et gagne « Exporter en KMZ… ».
- **B** : **GPX + photos dans un .zip** : le GPX est lu partout, mais presque aucune application ne suit ses liens vers
  les photos.
- **C** : les deux, au choix au moment d'exporter.

### Q9. Avec le groupe : quelle photo envoyer ?

**Choix du 9 décembre : A** (la petite photo dans le point).

À regarder : `06-groupe-actuel.png`, `06-groupe-A.png`, `06-groupe-B.png`, `06-groupe-recu-actuel.png`,
`06-groupe-recu.png`, `07-qualite.png` (deux vraies photos de paysage réduites par la règle de l'application).

- **A (recommandée)** : une **photo réduite**, dans le point lui-même (moins de 12 Ko) : 480 px pour les deux photos,
  en qualité 40 au lieu de 50 pour le feuillage de la plantation de thé (une texture plus fine, de l'herbe, descend à
  240 px) ; assez pour reconnaître un lieu ou un obstacle, pas pour lire un panneau de loin. Rien à changer sur le serveur ; un membre qui
  n'a pas encore mis ToolMap à jour voit le waypoint sans la photo. « Garder dans mes waypoints » garde la photo (et le
  symbole, que l'on perd aujourd'hui).
- **B** : une photo de **bonne qualité** (1280 px, ≈ 115 Ko pour le lac, 186 Ko pour la plantation de thé) envoyée en
  10 à 16 messages : nouveau type de message, invisible pour les membres qui n'ont pas mis ToolMap à jour, et 10 à
  16 fois plus de données relues par chaque téléphone à chaque connexion.
- **C** : **pas de photo** dans le groupe : seulement le partage hors de ToolMap (Q7).

### Q10. Combien de waypoints avec photo chaque membre peut-il avoir dans le groupe ?

**Choix du 9 décembre : A** (10 par membre).

À regarder : rien (limite technique). Chaque point avec photo pèse ≈ 17 Ko sur le serveur, relus par tous les
téléphones à chaque connexion ; au-delà de 8 Mo en tout, le groupe ne se lit plus (vers 480 points avec photo).

- **A (recommandée)** : **10 par membre** à la fois (20 membres × 10 = 3,4 Mo). Au-delà : « Déjà 10 photos dans le
  groupe : retirez-en une, ou envoyez sans photo. »
- **B** : **5 par membre** : plus léger sur un réseau faible, vite atteint pendant une sortie.
- **C** : pas de limite par membre, **200 pour tout le groupe** : un seul membre peut tout prendre.

### Q11. Les photos dans la sauvegarde de ToolMap ?

**Choix du 9 décembre : A** (une ligne « Photos » à part) ; ce qu'elle contient dépend de Q17.

À regarder : `08-sauvegarde-actuel.png`, `08-sauvegarde-A.png`, `08-sauvegarde-B.png`.

- **A (recommandée)** : une ligne **« Photos »** à part dans « Données et réglages », cochée : on peut la décocher pour
  une sauvegarde légère. La jauge montre leur part, de la même couleur que dans « Stockage hors ligne ».
- **B** : les photos comptent dans « Traces et waypoints » : pas de ligne en plus, mais pas de sauvegarde légère
  possible.

Dans les deux cas, une version d'avant qui ouvre une sauvegarde avec des photos demande de mettre l'application à jour
au lieu de dire que le fichier n'est pas une sauvegarde ToolMap.

### Q12. Les photos partagées hors de ToolMap gardent-elles leur position ?

**Choix du 9 décembre : A** (oui, avec leur position). « Enregistrer dans la galerie » n'existe plus : la photo y
est déjà (Q4).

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

**Choix du 9 décembre : A** (le bouton « Nouveau » et sa feuille).

À regarder : `09-bibliotheque-actuel.png`, `09-bibliotheque-A.png`, `09-bibliotheque-A-creer.png`,
`09-bibliotheque-A-replie.png`, `09-bibliotheque-A-fin.png`, `09-bibliotheque-dossier-actuel.png`,
`09-bibliotheque-dossier.png`, `09-bibliotheque-dossier-creer.png`, `09-bibliotheque-ligne-actuel.png`,
`09-bibliotheque-ligne.png`, `09-bibliotheque-vide.png`, `09-bibliotheque-sombre-actuel.png`,
`09-bibliotheque-sombre.png`, `09-bibliotheque-B.png`, `09-bibliotheque-C.png`.

- **A (recommandée)** : un bouton **« Nouveau »** en bas à droite, comme « Nouvelle zone » des Téléchargements ; il
  ouvre une feuille « Créer » : Nouveau waypoint, Nouveau tracé (dessiné sur la carte), Nouvel itinéraire, Nouveau
  dossier. « + Nouveau dossier » passe dans cette feuille. Comme tout bouton flottant, il passe sur la ligne du bas ;
  il se replie en (+) dès qu'on fait défiler la liste, et la fin de la liste remonte au-dessus de lui : chaque ligne,
  son œil et son ⋮ peuvent venir au-dessus du bouton. Dans le ⋮ d'un dossier, « Nouveau sous-dossier » devient
  « Créer dans ce dossier… » (même feuille, ce qui est créé va dans le dossier).
- **B** : un **« + »** dans la barre du haut : rien ne bouge dans la liste, mais les compteurs du titre se coupent.
- **C** : « + Nouveau dossier » devient **« + Nouveau… »** : rien ne bouge, mais il disparaît quand on fait défiler la
  liste.

Une trace ou un itinéraire s'ouvrent sur la carte, en mode dessin, comme aujourd'hui depuis la carte.

### Q14. Un waypoint créé depuis la liste : à quelle position ?

**Choix du 9 décembre : A** (votre position, sinon le centre de la carte).

À regarder : `10-waypoint-liste.png`, `10-waypoint-liste-centre.png`, `10-waypoint-liste-B.png`,
`10-waypoint-liste-C.png`, `10-waypoint-enregistre.png`.

- **A (recommandée)** : **votre position** si le GPS en a une récente (moins de 2 minutes), sinon **le centre de la
  carte** ; une pastille le dit et se touche pour passer de l'une à l'autre. Les coordonnées restent modifiables.
- **B** : toujours **le centre de la carte** (sa dernière vue).
- **C** : toujours **votre position** ; sans GPS, on attend la position ou on saisit les coordonnées.

Dans les trois cas, « Enregistrer » laisse sur la liste, le waypoint nouveau en vue, avec « Waypoint enregistré. » et
« Voir sur la carte ».

### Q15. Effacer les tuiles enregistrées d'une zone précise : par où ?

**Choix du 9 décembre : A** (deux entrées).

À regarder : `11-stockage-actuel.png`, `11-stockage-menu.png`, `12-zone-actuel.png`, `12-purge-A.png`,
`12-purge-confirmation.png`, `12-purge-effacement.png`, `12-purge-compactage.png`, `12-purge-fin.png`,
`12-hors-ligne-actuel.png`, `12-purge-B.png`, `12-hors-ligne-B.png`, `13-telechargements-actuel.png`,
`13-telechargements-menu.png`.

- **A (recommandée)** : **deux entrées**. Dans « Stockage hors ligne », le ⋮ d'une carte gagne « Effacer une zone… » :
  on cadre la zone sur la carte (même cadre qu'« Enregistrer une zone »), la feuille dit le poids et le nombre de
  tuiles, les zooms et les cartes touchées, puis on confirme ; l'effacement se suit sur le bouton. Dans
  « Téléchargements », le ⋮ d'une zone terminée gagne « Effacer ses tuiles » : pas de cadre à régler ; les tuiles d'une
  autre zone terminée restent. L'outil de la page Hors ligne garde son nom, « Enregistrer une zone ».
- **B** : **un seul outil** nommé « Zone hors ligne », avec un choix Enregistrer | Effacer sous son bandeau ; l'entrée
  de la page Hors ligne devient « Zone hors ligne · Enregistrer ou effacer les tuiles d'une zone ».
- **C** : **A et B**.

Des cartes qui partagent les mêmes tuiles les perdent ensemble : la feuille et la confirmation le disent.

### Q16. Effacer une zone : de quelle couleur, le cadre et le bouton ?

**Choix du 9 décembre : A** (pétrole).

À regarder : `12-purge-A.png`, `12-purge-A-rouge.png`, `12-purge-confirmation.png`.

- **A (recommandée)** : **pétrole**, comme « Enregistrer la zone » et toutes les confirmations de l'application (y
  compris « Tout effacer ») : la confirmation, qui dit ce qui part, suffit à prévenir.
- **B** : **rouge** : cadre, poignées, curseur et bouton en rouge, pour qu'on ne confonde pas avec « Enregistrer une
  zone » ; ce serait le premier bouton rouge de l'application.
