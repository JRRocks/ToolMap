# P41.14 et P41.15 — Rapport de la session de conception `p41-waypoints`

Session cloud du 8 décembre 2026, consigne `docs/BRIEF-p41-waypoints.md` (branche `conception/groupes-hierarchiques`).
Sujet : photos des waypoints et leur partage (P41.14, proposition A10) ; créer depuis la bibliothèque et effacer les
tuiles d'une zone (P41.15, proposition A13) ; § 3.7 de `docs/plan-propositions-2026-12.md`. Mots de l'utilisateur :
« Et pouvoir partager le waypoints la photo ».

Deuxième version : la première (commit 0d504c5) a été essayée sur l'émulateur par la session principale contre
l'application réelle, qui a relevé 18 points (§ 2). Tous les aperçus ont été refaits sur les captures de l'émulateur.
Troisième version : la deuxième (commit cdcb11e) a été contre-essayée par la session principale, qui a relevé 13
défauts ; ce que j'en ai fait est au § 12. Quatrième version : la troisième (commit b287b80) a été contre-essayée à son
tour ; ses 7 points et ce que j'en ai fait sont au § 13. Cinquième et sixième versions : les contre-essais du 6fb5d96 (5
points, § 14) et du 8e6f98f (4 points, § 15). Septième version : les choix de l'utilisateur du 9 décembre, Q1 à Q16
(§ 16, commits e26915a à 7ab9381). Huitième version : le contre-essai de ces choix par la session principale, onze
points et une question Q17 bis (§ 17). Neuvième version : le contre-essai de la huitième et de la fusion, cinq défauts
(§ 18). Dixième version : les choix de l'utilisateur du 12 décembre, Q17 à Q20 et Q17 bis (§ 19).

## 1. Ce que j'ai fait

- Branche `claude/adoring-brown-uijdij`, partie de `conception/groupes-hierarchiques` par avance rapide ; les captures
  `docs/previews/p41-captures/` (commit 81fba63 de cette branche) y ont été reprises telles quelles. Le marqueur
  `.conception-privee` est resté à la racine. Aucun fichier de l'application, aucun fichier Gradle, ni le journal, ni le
  plan, ni les décisions, ni `version.properties` n'ont été touchés.
- Étude du code et des documents (§ 6), puis deux spécifications, refaites après l'essai :
  - `docs/specs/waypoint-photos.md` : modèle et base de données, fichiers et poids, appareil photo et direction,
    galerie, fiche, visionneuse, cône sur la carte, partage hors de ToolMap et KMZ, photo dans le groupe, sauvegarde,
    ménage et erreurs, tests, ce qui reste à vérifier sur un téléphone ;
  - `docs/specs/library-create-purge.md` : création depuis la bibliothèque, effacement des tuiles d'une zone.
- Aperçus : `docs/previews/p41-waypoints/index.html` (s'ouvre tel quel dans un navigateur ; 15 sections, une par sujet)
  et **87 PNG** dans `img/`, un par écran, de 411 × 914 dp comme l'écran de l'émulateur, rendus au facteur 2
  (822 × 1828 px). Les 43 PNG de la première version (360 dp) sont remplacés ou supprimés, comme le fond de carte IGN
  (`assets/carte-ign.jpg`) et les images d'essai de la première mesure (`fusee-*`, `herbe-*`).
- Mesures : photo gardée (Q3 A, puis Q17 A, non retenues) et photo envoyée au groupe, sur deux vraies photos de paysage
  (§ 3).
- `questions.md` : **21 questions** et une validation d'images (V2), la recommandation en premier, les images à regarder
  pour chacune. Q1 à Q12 pour les photos et Q13 à Q16 pour la bibliothèque, répondues le 9 décembre (§ 16) ; Q16 était
  nouvelle à la deuxième version : la couleur d'« Effacer une zone » (pétrole ou rouge), posée en choix comme le
  demandaient les points 2 et 8 de l'essai. Cinq posées depuis, Q17, Q17 bis, Q18, Q19 et Q20 (§ 16 et 17), répondues le
  12 décembre (§ 19) ; reste V2, l'avis de l'utilisateur sur les images redessinées ce jour-là.

## 2. Les 18 points de l'essai du 0d504c5

1. **Virgule décimale.** Tout nombre visible est écrit comme le fait l'application en français (`formatBytes` : Ko
   entiers, Mo et Go à une décimale) : « 5,21 km », « 7,2 Mo », « 2,6 Go », « 1,0 Mo » ; les coordonnées gardent le
   point (5 décimales dans la fiche, 6 dans le dialogue). Les specs aussi (« 1,0 Mo », « 2,0 Mo », « 9,4 Mo »…). Les
   écrans « actuel » ne sont plus des rendus Robolectric mais les captures ; les tests de rendu que prévoient les specs
   tournent en `fr-FR`.
2. **Cadre d'« Effacer une zone ».** Refait sur `enregistrer-une-zone.jpg` : ses quatre poignées rondes, l'extérieur
   voilé, les boîtes de la carte et le + − (qui remontent avec la feuille dans la variante B). Cadre et bouton pétrole
   comme « Enregistrer la zone » (Q16 A) ; le rouge est montré comme un choix (`12-purge-A-rouge.png`, Q16 B).
3. **Noms de fonctions.** « Partager un des miens… » puis le sélecteur « Partager dans le groupe » (spec photos § 1) ;
   « Exporter » de la fiche ouvre une feuille KMZ ou GPX (`05-exporter.png`) ; dans la bibliothèque, « Exporter en
   GPX… » reste et « Exporter en KMZ… » s'ajoute, pour les lignes et les dossiers (`09-bibliotheque-ligne.png`,
   `09-bibliotheque-dossier.png`) ; « Envoyer au groupe » est une ligne de la feuille « Partager » (Q7 A), une entrée du
   ⋮ (Q7 B), et le chemin d'aujourd'hui par l'écran du partage reste dans les trois cas ; « Nouveau tracé · Dessiné sur
   la carte » ; Q15 B s'appelle « Zone hors ligne » partout, et l'entrée de la page Hors ligne est dessinée avant et
   après (`12-hors-ligne-actuel.png`, `12-hors-ligne-B.png`).
4. **Chiffres qui se suivent.** Un seul jeu de valeurs (§ 4) pour la sauvegarde, le stockage, l'effacement et les
   téléchargements : l'effacement prend 36 tuiles (1,0 Mo) à OpenStreetMap, qui passe de 7,2 à 6,2 Mo, et les tuiles de
   ToolMap de 7,9 à 6,9 Mo ; la sauvegarde compte les mêmes 7,2 Mo de cartes.
5. **Écrans « actuel » dans leur contexte.** Ce sont les captures : fiche sur la carte voilée avec barre d'état et
   boîtes ; dialogue centré sur la carte et la barre voilées ; « Envoyer au groupe » sur son sélecteur ; « Enregistrer
   une zone » avec carte, cadre, poignées et + − ; bibliothèque, stockage et sauvegarde avec barre d'état et barre de
   gestes ; sauvegarde avec les vignettes des cartes ; tout à 411 dp (la puce « Waypoints » est entière). Un seul écran
   n'a pas de capture et est redessiné d'après le code sur le fond et la barre de captures voisines, ce que dit sa
   légende : la feuille d'un point reçu (`GroupItemSheet`). « Téléchargements » et la page « Hors ligne » partent
   maintenant de leurs captures (`telechargements-menu.jpg`, `hors-ligne-clair.jpg`, § 12).
6. **Voile sous les fiches.** Toutes les fiches proposées sont posées sur la carte voilée, comme la vraie (la carte y
   garde 0,68 de sa lumière, mesuré) ; les cônes de Q5 A sont dessinés sous ce voile.
7. **⋮ de la fiche.** `05-partage-actuel.png` est la capture ; `05-partage-B.png` ouvre le ⋮ vers le haut, collé au bord
   droit, comme elle.
8. **Style destructif.** La confirmation d'effacement suit `stockage-tout-effacer-confirmation.jpg` : le nom de la carte
   en titre (« OpenStreetMap »), aligné à gauche, sans icône, Annuler et Confirmer en pétrole. Le ⋮ de la visionneuse
   est en texte seul. Le rouge ne reste que dans le choix Q16 B et dans « Retirer du groupe », rouge dans le code
   d'aujourd'hui (`GroupItemSheet`).
9. **Habillage de la carte.** Plus de fond IGN : toutes les cartes viennent des captures (OpenStreetMap, échelle
   « 1:10,527 », coordonnées en DD, boîte GPS, + −, barre du bas).
10. **Taille des waypoints.** Disque rouge de 23,4 dp bordé de blanc, mesuré sur `waypoint-sur-la-carte.jpg` et comparé
    au pixel (§ 5) ; pastille photo de 15 dp. Le nom à droite du disque (`MapLabels`, 13 sp) n'apparaît pas sur cette
    capture : les aperçus la suivent (§ 11).
11. **Couleur des photos.** Une seule, le tertiaire du thème (#9A5B1E), dans la sauvegarde et dans le stockage ; jauge à
    trois parts dans `08-sauvegarde-A.png`.
12. **Incohérences.** Une seule histoire (§ 4) : la pastille photo partout où « Aiguille du Midi » est sur la carte ;
    trois photos partout (le viseur prend la 4e : « 3 photos » avant, « Photo 4 de « Aiguille du Midi » » après) ;
    directions 240° et 344°, loin du cap de la fiche (164°) ; le point du groupe, « Crevasse ouverte », vient de
    « Pixel 8 » et n'est pas un waypoint à soi ; la bibliothèque a les waypoints de la carte (« Séracs », « Abri
    Simond ») et son compteur suit (10 waypoints, 11 après « Waypoint 1 ») ; à l'écran tout est en Ko (« 10 Ko »), les
    limites du code s'écrivent en octets dans les specs (11 776, 12 288).
13. **Photo gardée, photo du groupe.** `07-qualite.png` montre deux vraies photos de paysage de 3840 px (un lac sous la
    neige, une plantation de thé), gardées en 2048 px (482 Ko, 652 Ko) et réduites pour le groupe (480 × 360 · 10 Ko ;
    480 × 320 · 11 Ko), avec le même détail agrandi côte à côte. La plantation remplace la forêt de cette version, dont
    la page source dit « CC BY » (§ 13, point 1).
14. **Viseur.** Le flash est dans la spec (automatique, forcé, coupé : `ImageCapture.setFlashMode`) ; « Boussole à
    calibrer » et « Reprendre » / « Garder » sont dessinés (`02-viseur-calibrer.png`, `02-viseur-garder.png`).
15. **Clavier.** `02-dialogue-clavier.png` et les `10-waypoint-liste*.png` ont le clavier sorti, repris de
    `nouveau-waypoint-clavier.jpg` ; le dialogue tient au-dessus, ses boutons visibles.
16. **Thème sombre.** `01-fiche-sombre.png` (sur `waypoint-fiche-sombre.jpg`) et `09-bibliotheque-sombre.png` (sur
    `bibliotheque-sombre.jpg`), chacun à côté de sa capture.
17. **Décrit mais non dessiné.** Dessinés : le repli du bouton en (+) (`09-bibliotheque-A-replie.png`), la marge de fin
    de liste (`09-bibliotheque-A-fin.png`), la liste vide, « Waypoint enregistré. » et « Voir sur la carte »,
    l'effacement, le compactage et la fin (`12-purge-effacement.png`, `-compactage`, `-fin`), Q14 B et C, Q7 C
    (`05-partage-C.png`). Reste non dessiné : l'écran « Régler la direction » (§ 7).
18. **Détails.** Plus de nom inventé sur la carte ; « 36 tuiles » (le nombre suit `%d`, sans espace au-delà de 999) ;
    le ⋮ du stockage en texte seul, à la largeur de ses entrées ; « OpenStreetMap · 1 sur 1 » sur une ligne, celle de
    la capture ; « IGN Cartes + relief » retiré des questions (la spec parle de « cartes qui partagent les mêmes
    tuiles ») ; nouveau waypoint à votre position (45.923700, 6.869400, centre de Chamonix, la position de l'émulateur)
    ou au centre de la carte (45.877540, 6.885960, 3760 m, sous l'Aiguille du Midi, hors de tout village).

Ce que l'essai a trouvé juste est resté : fiche et ⋮, dialogues, bibliothèque, bouton « Nouveau » (pétrole, 56 dp),
structure du stockage et feuille d'effacement, téléchargements, structure de la sauvegarde, dates sans année et heures
sur 24 h, boussole du viseur et directions des cônes, CameraX, liens GPX, recommandation en premier.

## 3. Mesures

### Photo gardée (Q3)

Plus rien à réduire depuis le 12 décembre : ToolMap ne garde que le lien vers l'original (Q17 B), et Q3 A, la même
taille, n'était pas retenue non plus. Ces mesures restent pour mémoire.

Règle de la spécification d'alors : JPEG, grand côté 2048 px, qualité 85 (Pillow 13, réduction Lanczos, `optimize`).
Deux photos de 3840 px sous CC0 (§ 6) :

| Photo | Origine | Gardée (2048 px, qualité 85) | qualité 80 | qualité 90 |
|---|---|---|---|---|
| lac sous la neige | 3840 × 2880, 2,2 Mo | 2048 × 1536, **482 215 o (482 Ko)** | 397 831 o | 634 586 o |
| plantation de thé | 3840 × 2560, 1,4 Mo | 2048 × 1365, **652 825 o (652 Ko)** | 537 969 o | 851 985 o |

Lecture : 0,5 à 0,7 Mo par photo gardée, 100 photos ≈ 50 à 70 Mo. Une photo de téléphone (12 à 50 Mpx, 3 à 12 Mo)
donnera des poids voisins une fois réduite, le feuillage et l'herbe en haut de la fourchette ou au-dessus : à remesurer
sur le téléphone.

### Photo réduite pour le groupe (Q9)

Budget : 11 776 octets d'image dans la forme d'un point (12 288 octets au plus, `GroupShape.MAX_BYTES`), le reste pour
l'en-tête du bloc photo. Règle de la spécification : WebP avec perte, grand côté 480 px, puis 400, 320, 240, qualité 60
à 20, la première combinaison qui tient. Pillow 13 (libwebp, libjpeg-turbo, comme Skia sur Android : poids proches, pas
identiques). `tools/photos/group-photo-size.py` sur les deux photos :

| Photo | Règle de l'appli (WebP) | WebP, plus grand côté | JPEG, plus grand côté | AVIF, plus grand côté | WebP 480 px q50 fixe | JPEG 1280 px q80 |
|---|---|---|---|---|---|---|
| lac | **480 × 360 q50, 10 588 o** | 640 × 480 q30, 11 696 o | 640 × 480 q20, 11 631 o | 640 × 480 q40, 10 010 o | 10 588 o | 156 115 o |
| plantation de thé | **480 × 320 q40, 11 652 o** | 560 × 373 q25, 10 906 o | 560 × 373 q20, 10 731 o | 640 × 427 q35, 9 629 o | 14 228 o | 209 432 o |

Première mesure, sur sept images de scikit-image 0.26.0 (640 px au plus, domaine public ou CC0) : une photo ordinaire
part à 450 ou 480 px ; une texture fine tombe à 240 px :

| Image | Règle de l'appli (WebP) | WebP, plus grand côté | JPEG, plus grand côté | AVIF, plus grand côté | WebP 480 px q50 fixe |
|---|---|---|---|---|---|
| fusée (`rocket.jpg`, 640 × 427) | 480 × 320 q60, 9 050 o | 640 × 427 q40, 11 472 o | 640 × 427 q25, 10 342 o | 640 × 427 q40, 9 755 o | 7 774 o |
| astronaute (512 × 512) | 480 × 480 q20, 11 000 o | 480 × 480 q20, 11 000 o | 400 × 400 q20, 10 922 o | 512 × 512 q30, 11 076 o | 17 400 o |
| chat (451 × 300) | 451 × 300 q60, 11 134 o | 451 × 300 q60, 11 134 o | 451 × 300 q40, 11 098 o | 451 × 300 q45, 10 544 o | 9 786 o |
| café (600 × 400) | 480 × 320 q30, 10 840 o | 560 × 373 q20, 11 070 o | 512 × 341 q20, 10 374 o | 600 × 400 q40, 11 302 o | 15 318 o |
| briques (512 × 512) | 480 × 480 q60, 8 930 o | 512 × 512 q70, 10 864 o | 512 × 512 q25, 11 560 o | 512 × 512 q60, 10 123 o | 8 016 o |
| gravier (512 × 512) | **240 × 240 q20**, 9 938 o | 240 × 240 q25, 10 966 o | 280 × 280 q25, 11 599 o | 512 × 512 q25, 10 424 o | 41 018 o |
| herbe (512 × 512) | **240 × 240 q20**, 10 590 o | 240 × 240 q20, 10 590 o | 280 × 280 q25, 11 567 o | 512 × 512 q20, 10 255 o | 55 208 o |

Lecture : une qualité fixe (« WebP 480 px q50 ») dépasserait le budget jusqu'à près de cinq fois (l'herbe : 55 208 o ;
la plantation de thé : 14 228 o), d'où la règle qui s'adapte. L'AVIF ferait mieux, mais Android ne l'encode pas par `Bitmap.compress` et ne le décode qu'à partir de
la version 12 (l'application démarre à Android 8) : écarté. Relancer :

```bash
python3 -I tools/photos/group-photo-size.py <image> [<image> …] [--out <dossier>]
```

Variante B de Q9 (photo de bonne qualité), WebP de 1280 px : lac 67 790 o (qualité 50) à 115 672 o (qualité 80),
plantation de thé 98 358 o à 186 480 o, soit 6 à 10 messages de 11 776 octets pour le lac, 9 à 16 pour la plantation.
`06-groupe-B.png` écrit « 1280 × 960 · 115 Ko » et « 10 messages » (le lac, qualité 80).

### Poids sur le serveur du groupe

La photo reste dans la forme de 12 288 octets d'un point (ADR-113) : un point avec photo pèse au plus ≈ 17 Ko une fois
chiffré et encodé, ce qui tient dans l'emplacement d'un point (`rooms/<pièce>/b/w/p<id>`, 17 000 caractères au plus
d'après `firebase/database.rules.json`) : aucune règle du serveur à changer. À chaque connexion, tout le nœud
`rooms/<pièce>/b` (positions et points) arrive dans un seul événement du flux (`FirebaseRelay`), lu jusqu'à 8 Mio
(`ServerSentEvents.MAX_EVENT_BYTES`) : vers 480 points avec photo, la pièce ne se lirait plus. D'où la limite de Q10 :
à 10 points avec photo par membre, un groupe de la taille visée (10 membres, `docs/specs/p2p-sharing.md`) pèse au plus
≈ 1,7 Mo, un groupe de 20 membres ≈ 3,4 Mo ; les 8 Mio ne seraient atteints que vers 49 membres.

## 4. Une seule histoire

Tous les écrans racontent la même sortie, avec les mêmes valeurs d'un écran à l'autre.

| Quoi | Valeur |
|---|---|
| Téléphone | celui des captures : émulateur, 411 × 914 dp, ToolMap 0.4.293 en français |
| Votre position | centre de Chamonix (45.9237, 6.8694, 1035 m, lieu public) : la position de l'émulateur des captures |
| Waypoint « Aiguille du Midi » | 45.87861, 6.88750, 3842 m, « Gare du telepherique » ; depuis votre position : 5,21 km, cap 164° S |
| Ses photos | 1 : l'arête, 240° SW, prise avec l'appareil photo du téléphone le 8 déc. à 10:42, à 45.87942, 6.88951 (180 m du waypoint), direction visée au retour ; 2 : la vallée, 344° N, 11:05, direction réglée à la main ; 3 : un panneau, choisi dans la galerie, sans direction, 11:20. Originaux dans la galerie : album « ToolMap » (1, 2 et la photo de « Séracs »), « Appareil photo » (3) ; exemple de 4000 × 3000 · 3,6 Mo chacun (3 à 12 Mo selon le téléphone). `02-direction` : une photo 4, prise au centre de la carte des captures (45.87754, 6.88596, 3760 m), à 168 m de la gare, vers le sommet, 45° NE (§ 17, point 6) ; on y est encore : la boîte GPS dit « ↑ 3760 m » (§ 18, point 5 f). Galeries des schémas : la plus récente d'abord ; « Séracs », photographié à la descente, est la plus récente |
| Autres waypoints | « Séracs » (1 photo, 200°) ; « Abri Simond » (importé d'un GPX, lien « Fiche de l'abri · refuges.info ») |
| KMZ importé avant la marche | un point, « Refuge du Requin », et son image (une cabane sur le glacier, skis plantés) : seulement dans `15-ecrit-B` et `15-ecrit-C`, où elle entre dans l'album (§ 18, point 2) |
| Bibliothèque | le dossier du GPX de démonstration (7 traces, 7 waypoints), puis « Séracs », « Aiguille du Midi », « Abri Simond », du plus récent au plus ancien comme la liste les range : « 7 traces · aucun itinéraire · 10 waypoints », 11 après « Waypoint 1 » ; les captures disent 8 waypoints : les quatre « actuel » sont retouchés et le disent (§ 12, point 4) |
| Photos des waypoints | 4 photos : originaux 14,4 Mo, dans la galerie ; ToolMap n'en garde que le lien (Q17 B) ; KMZ d'« Aiguille du Midi » et ses 3 originaux : 10,8 Mo (1,5 Mo avec des copies, avant le choix de Q3 B) |
| Groupe | « Pixel 8 » ; son point « Crevasse ouverte », encore 1 h 40 ; photo envoyée : 480 × 360 · 10 Ko (Q9 A) |
| Nouveau waypoint | « Waypoint 1 » : votre position (± 5 m, 1035 m · relief) ou le centre de la carte (45.877540, 6.885960, 3760 m · relief) |
| Cartes hors ligne | OpenStreetMap 7,2 Mo · 247 tuiles · zooms 7 à 17 ; Terrarium (altitudes) 296 Ko · 2 tuiles · zoom 13 ; SnowBase Map 192 Ko · 1 tuile · zoom 12 ; IGN Photographies aériennes 156 Ko · 1 tuile · zoom 12 |
| Stockage | 2,6 Go utilisés sur 8,3 Go ; tuiles de ToolMap 7,9 Mo · 4 cartes ; 5,7 Go libres |
| Effacer une zone | dans le cadre : 36 tuiles · 1,0 Mo · zooms 13 à 17 (une tuile fait 3,4 km au zoom 13, le cadre 7,7 × 8,2 km) ; après : OpenStreetMap 6,2 Mo · 211 tuiles, tuiles de ToolMap 6,9 Mo |
| Téléchargements | « Zone du 8 déc. 2026 à 18:11 » : 19 tuiles · 299 Ko · OpenStreetMap · le 8 déc. (captures `telechargements.jpg` et `telechargements-menu.jpg`) |
| Sauvegarde | données 149 Ko ; photos 14,4 Mo (les originaux, Q17 B, ligne « Photos » cochée) ; cartes hors ligne 7,2 Mo (OpenStreetMap cochée) ; 21,8 Mo en tout (7,4 Mo aujourd'hui, sans photos) ; « Sans les cartes hors ligne : 14,5 Mo » |

Les photos des waypoints sont des **dessins** (une arête, une vallée, un panneau, des séracs, une crevasse) : ni lieu ni
personne réels. Seul `07-qualite.png` montre de vraies photos.

## 5. Méthode

- **Captures** : 15 captures de `docs/previews/p41-captures/` servent de fond (carte, fiche claire et sombre, dialogue,
  clavier, bibliothèque claire avec le ⋮ d'une ligne et celui d'un dossier, bibliothèque sombre, stockage, sauvegarde,
  envoi au groupe, partage, zone, page « Hors ligne », ⋮ d'une zone dans « Téléchargements ») ; la bibliothèque
  claire sans menu et les barres d'état des fiches en sont tirées par deux scripts (`outils/`, § 12, points 5 et 10) ; trois autres servent de modèle (`groupe-partager-dans-le-groupe.jpg`,
  `stockage-tout-effacer-confirmation.jpg`, `fiche-waypoint.jpg`). Un écran proposé reprend des parties de captures
  (barres, cartes, lignes de liste) et pose ce qui est nouveau à la taille, à la place et aux couleurs mesurées sur
  elles : 1 px CSS = 1 dp, 2,625 px de capture par dp.
- **Parties redessinées d'après le code** (feuille du waypoint, dialogue, boîtes de la carte, disque du waypoint,
  feuilles, menus, boutons : tailles de Compose, échelle de texte de Material 3, couleurs de `ui/theme/Theme.kt`),
  vérifiées sur un banc d'essai : chacune est rendue à 2,625 px par dp sur sa propre capture, puis comparée au pixel.
  Écart moyen sur la région de la partie (0 à 255) : fiche 4,7 (2,5 % des pixels à plus de 40), fiche sombre 3,8
  (2,4 %), dialogue 4,4 (2,9 %) ; les écarts sont aux bords des lettres et des icônes (lissage de Chromium contre celui
  d'Android). Boîtes de la carte et disque du waypoint : mêmes places et mêmes tailles, l'anneau blanc du disque à 1 px
  près.
- **Texte** : Roboto variable (paquet `@fontsource-variable/roboto` 5.3.1, la police de Google Fonts), toutes les
  graisses ; l'espacement des lettres de chaque style est réglé pour que les lignes de Chromium aient la longueur de
  celles des captures (Android les dessine 1 à 3 % plus étroites avec les valeurs de Material 3).
- **PNG** : Chromium (Playwright), facteur 2, recompressés par Pillow (`optimize`). Les PNG (87 aujourd'hui) ont été
  regardés sur des planches, puis un à un ceux dont un détail le demandait.
- **Page** : `index.html` charge les scripts de `assets/` (`icones.js`, `kit.js`, `p41.js`, `p41-ui.js`,
  `p41-ecrans.js`) et Roboto depuis Google Fonts ; hors ligne, elle prend la police du système : les PNG font
  référence. `index.html?shot=<écran>` montre un écran seul, à sa taille.

## 6. Sources consultées

Dans le dépôt :

- `CLAUDE.md` ; `docs/plan-propositions-2026-12.md` (§ 2 et § 3.7) ; `docs/PLAN.md` (P25, P27, P41) ;
  `docs/DECISIONS.md` : ADR-031 (tuiles stockées par jeu de tuiles, partagées entre cartes), ADR-112, ADR-113 et ADR-115
  (points du groupe, forme de 12 288 octets au plus, favoris dans le message `POINT`), ADR-116 (aucune erreur
  silencieuse), ADR-124 (conception privée) ; `docs/specs/backup-format.md` ; `docs/comparaison-alpinequest-toolmap.md` ;
  `docs/specs/ui-index.md` (écarts « création depuis la liste » et « purge par zone ») ; `docs/specs/p2p-sharing.md`,
  `docs/specs/firebase-relay.md` ; `docs/previews/p41-captures/README.md` et ses captures.
- Code : `core/…/track/TrackModel.kt`, `KmlReader.kt`, `GpxWriter.kt`, `TrackImporter.kt` ;
  `core/…/p2p/GroupPoint.kt`, `GroupShape.kt` ; `core/…/settings/AppSettings.kt` ; `data/…/tracks/TrackEntities.kt`,
  `TrackDatabase.kt` ; `data/…/storage/StorageManager.kt`, `data/…/tiles/MbTilesFile.kt` ;
  `core/…/backup/BackupModel.kt`, `data/…/backup/BackupLocations.kt` ; `app/…/tracks/TappedItemSheet.kt`,
  `TracksScreen.kt`, `TrackSharing.kt` ; `app/…/waypoints/WaypointDialog.kt` ; `app/…/share/GroupShares.kt`,
  `MemberPicture.kt`, `ShareViewModel.kt` ; `app/…/map/HeadingSensor.kt`, `NorthOffsets.kt`, `TrackOverlay.kt`,
  `MapLabels.kt`, `MapInfoBoxes.kt` ; `app/…/storage/StorageScreen.kt` ; `app/…/download/DownloadScreen.kt`
  (`formatBytes`) ; `app/…/backup/BackupScreen.kt` ; `app/…/ui/theme/Theme.kt`, `Controls.kt` ;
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
- Photos de `07-qualite.png` et de la mesure : deux paquets Ubuntu 24.04 (noble). Le nom d'auteur que portent les noms
  de fichiers, les lignes `Copyright:` et une adresse est remplacé par `<auteur>` ou `<masqué>` (règle du dépôt public :
  aucun nom de personne) ; tout le reste est mot pour mot.
  - **Lac** : `/usr/share/backgrounds/budgie/trakking-by-<auteur>.jpg` du paquet `budgie-wallpapers-groovy`, de la
    source `budgie-wallpapers` **24.04** (première ligne du `changelog.gz` : « budgie-wallpapers (24.04) noble »),
    3840 × 2880, SHA-256 `be6318bbcedb77a0b134d84434e0a96f1aeabd4f7a48936b5188a3b6c31c4604`. Bloc des lignes 1089 à
    1092 de `/usr/share/doc/budgie-wallpapers-groovy/copyright` :

    ```
    Files: trakking-by-<auteur>.jpg
    Copyright: <masqué>
    Comment: https://skitterphoto.com/photos/8323/trakking
    License: CC0
    ```

    Le premier bloc de ce fichier, `Files: *`, donne CC-BY-SA-3.0 « Unless otherwise indicated » ; dans le format
    `copyright` 1.0 de Debian, le dernier bloc `Files:` qui désigne un fichier l'emporte, ici celui ci-dessus : **CC0**.
    Le fichier sous CC-BY-SA-4.0 qu'a relevé la session maître sur la branche principale du projet amont,
    `mountain-lake_by_<auteur>.jpg` (lignes 1019 à 1022, `License: CC-BY-SA-4.0`), est une autre photo, qui n'est pas
    utilisée ici. La page citée en `Comment:` n'a pas pu être ouverte depuis cette session (site fermé, § 10) ; la
    session maître a gardé le lac au contre-essai du b287b80.
  - **Plantation de thé** (remplace la forêt, retirée : § 13, point 1) : `/usr/share/backgrounds/budgie/tea-gardens.jpg`
    du paquet `budgie-backgrounds` **3.0-1** (noble, universe ; première ligne de `changelog.Debian.gz` :
    « budgie-backgrounds (3.0-1) unstable; urgency=medium »), 3840 × 2560, 1 406 234 o, SHA-256
    `1d7377e9903b29a3e983f1184a3112e50a6b45e65382c491f5c02e20e2861e20` ; titre dans `data/budgie-backgrounds.xml.in` :
    « Amidst the Tea Gardens ». Lignes 6 à 14 de `/usr/share/doc/budgie-backgrounds/copyright` (le seul autre bloc,
    `Files: debian/*`, ne couvre que l'empaquetage) :

    ```
    Files: *
    Copyright: 2022-2024, Budgie Desktop Developers
    License: CC0-1.0
     To the extent possible under law, the author(s) have dedicated all copyright
     and related and neighboring rights to this software to the public domain
     worldwide. This software is distributed without any warranty.
     .
     You should have received a copy of the CC0 Public Domain Dedication along with
     this software. If not, see <http://creativecommons.org/publicdomain/zero/1.0/>.
    ```

    Le même fichier nomme la source à sa ligne 4 : `Source: https://github.com/buddiesofbudgie/budgie-backgrounds`.
  - **Pages lues en ligne le 2026-12-09** pour la plantation : le fichier `copyright` que publie Ubuntu pour ce paquet,
    https://changelogs.ubuntu.com/changelogs/pool/universe/b/budgie-backgrounds/budgie-backgrounds_3.0-1/copyright ,
    identique octet pour octet à celui du paquet (SHA-256 `77fec75248196d2c9caa5f033e6ce637e6f003e41f0400930b3357afbfa5f3e9`),
    et ceux des versions suivantes, `budgie-backgrounds_3.0-2/copyright` et `budgie-backgrounds_4.2-1/copyright` au même
    endroit : même bloc `Files: *`, `License: CC0-1.0`.
  - **Projet amont**, tel qu'il a publié la version 3.0 : l'archive `budgie-backgrounds_3.0.orig.tar.xz` du paquet source
    Ubuntu (SHA-256 `536e966bb20873ffd8e5921fb046fb6ac978fca5e26772df54959d3122d9a482`), dont la signature
    `budgie-backgrounds_3.0.orig.tar.xz.asc` est **bonne** (`gpgv`) pour la clé que fournit le paquet source,
    `debian/upstream/signing-key.asc` (clé RSA `8A59B135826B2DA453B9707408AD7343E6BD4B56`). Son `README.md`, mot pour
    mot : conditions d'entrée d'une image, ligne 16 : « Must be licensed under CC0 or Public Domain. Specify which license
    the artwork is under. » ; ligne 18 : « If you are not the original author, you must provide the source: URL to the
    webpage hosting the image, direct download (if possible) to the image, name of author. » ; § « License », ligne 38 :
    « Budgie Backgrounds is licensed under the CC0-1.0 license, which waives all copyright and dedicates its contents to
    the public domain. All images contained within this repository have been manually reviewed and confirmed to be
    compliant with this license. » Son `LICENSE` est le texte complet de CC0 1.0 Universal. Le `tea-gardens.jpg` de
    l'archive (1 604 871 o, SHA-256 `85eeef1f155d97fa6350b610df3297aae0508c8c51387a6193f3330b03825597`) est le même
    cliché, de mêmes dimensions et mêmes métadonnées XMP ; le fichier installé est la sortie du script du projet
    `scripts/optimizeImage.sh` (`mogrify`, qualité 90 au plus, `jhead`), d'où d'autres octets.
  - La page du projet sur GitHub n'a pas été ouverte : l'accès de cette session à GitHub se limite au dépôt du projet
    ToolMap (§ 10). Les métadonnées XMP de la photo ne nomment ni auteur ni droits (pas de `dc:creator`, `dc:rights`,
    `xmpRights`, `photoshop:Credit` : seulement l'outil, les dates et les réglages de développement) ; les fichiers
    d'`assets/` qui en sont tirés (`plantation-vue.jpg`, `plantation-detail.jpg`, `plantation-groupe.webp`) n'ont aucune
    métadonnée.
- Images de la première mesure : paquet scikit-image 0.26.0 (https://pypi.org/project/scikit-image/), notes de licence
  de `skimage/data/_fetchers.py` (domaine public ou CC0).
- Police : `@fontsource-variable/roboto` 5.3.1 (npm), licence OFL ; elle ne sert qu'au rendu des PNG (pas versée).

Library (règle 7) : l'`INDEX.md` de https://github.com/JRRocks/Library n'a **pas pu être consulté** : le rattachement de
ce dépôt à la session a été refusé par la vérification automatique des permissions de la session, et je ne l'ai pas
contourné. Aucune brique reprise.

## 7. Ce que je n'ai pas pu vérifier

- **Sur un vrai téléphone** (rien de cela ne se voit sur l'émulateur) : justesse de la direction visée au retour de
  l'appareil photo, sur l'écran « Direction de la photo » (téléphone tenu droit, en paysage, près d'une voiture ou d'un
  sac métallique) ; applications d'appareil photo de plusieurs marques avec `EXTRA_OUTPUT` (photo écrite dans l'entrée
  de ToolMap, pas de double dans « Appareil photo », position notée ou non) ; entrée de la galerie en attente
  (`IS_PENDING`) confiée à l'appareil photo, risque et repli au § 14 de la spécification (essai sur l'émulateur prévu
  par la session maître) ; applications de sauvegarde en ligne : dossiers pris d'office ou à cocher (Q17 bis), « libérer
  de l'espace » (original parti, § 4.3 de la spécification) ; liens vers la galerie après une réinstallation, et version
  de la galerie (`MediaStore.getVersion`) inchangée par elle ; nombre de droits gardés pour les photos du sélecteur ;
  photo remise de la corbeille de la galerie ; poids réels des originaux de 12 à 50 Mpx dans la sauvegarde ; poids et
  rendu des WebP faits par Android plutôt que par Pillow ; position retirée ou non des images passées par le sélecteur
  de photos ; comportement des messageries avec plusieurs photos et un texte ; KMZ ouvert par d'autres applications de
  cartes (AlpineQuest, Google Earth) ; envoi et réception d'une photo dans un groupe réel, sur un réseau faible ; durée
  du compactage (`VACUUM`) d'un fichier de tuiles de plusieurs Go, carte SD comprise.
- **Pas d'émulateur dans ce conteneur** (pas de KVM) : aucun écran proposé n'a tourné. Les fonds sont les captures de la
  session principale ; un seul écran « actuel » de ToolMap est sans capture et redessiné d'après le code, la feuille
  d'un point reçu (§ 2, point 5) ; `04-carte-actuel` est une capture retouchée (deux waypoints ajoutés, dessinés comme
  celui de la capture), `14-galerie-actuel` un schéma de la galerie du téléphone, une autre application.
- Les deux photos de la mesure font 3840 px (8 à 11 Mpx), pas 12 à 50 Mpx.
- Les conventions du KMZ (`doc.kml` à la racine, images dans `files/`, chemins relatifs dans `<img src>`) n'ont pas pu
  être relues dans la documentation de Google (domaine fermé, § 10).
- Pas dessinés, à montrer en aperçu avant d'être codés : les autres états de l'écran « Direction de la photo », « Réglée
  à la main », « Boussole à calibrer » et « Lue dans la photo » (seul « Suit la boussole du téléphone » est dessiné,
  `02-direction.png` ; « Régler la direction » ouvre ce même écran) ; la vignette et la visionneuse d'une photo
  « Absente » (sauvegarde restaurée sur un autre téléphone, Q17 B : celles d'une photo effacée, avec leur propre
  texte) ; la permission `CAMERA` demandée avant la première photo.
- L'`INDEX.md` de Library (§ 6).

## 8. Découpage proposé

Chaque tâche suit la règle des aperçus (rendu comparé à l'aperçu validé, capture de l'émulateur) et se termine par
`./gradlew check assembleDebug` vert et le contrôle sur émulateur de la CI. Les tâches suivent les choix du 9 et du 12
décembre ; les écrans redessinés ou nouveaux du 12 décembre attendent la validation V2 (P41.14.2, P41.14.7).

### P41.14 — Photos des waypoints

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| **P41.14.1** Modèle, liens, base | `WaypointPhoto` (`:core` : lien vers l'original de la galerie, son nom, son poids et l'état de son accès (`galleryAccess`), l'image gardée s'il y en a une, la direction et sa provenance, le lieu de la prise de vue, l'angle de champ, la source) ; table `waypoint_photos`, base version 4 (`AutoMigration(3, 4)`) ; dossier privé `photos/`, pour les seules images sans original lisible (Q17 B : aucune copie) ; droit gardé des photos choisies dans la galerie, rendu au retrait ; lecture de l'EXIF ; ménage au démarrage : fichiers sans ligne, entrées de la galerie restées en attente plus de 24 h, originaux partis de la galerie (`GONE`), droits perdus (`LOST`) (§ 4.3 et 12 de la spécification) ; `TrackRepository` (ajouter, retirer, ordonner, compter) | migration testée (Robolectric) sur une base version 3 : données gardées ; retirer une photo efface sa ligne et l'image gardée s'il y en a une, et rend son droit, jamais l'original de la galerie ; supprimer un waypoint efface ses lignes et ses images gardées, les originaux restent ; un fichier sans ligne de plus de 24 h est effacé ; un original effacé de la galerie passe à `GONE`, une photo dont le droit a disparu à `LOST` (Q17 B) ; aucune erreur silencieuse (`SilentFailureTest`) |
| **P41.14.2** Galerie, fiche, dialogue, visionneuse | sélecteur de photos (10 au plus, droit de relire gardé) ; bande de vignettes et tuile « Photo » (Q1 A), thèmes clair et sombre ; bloc « Photos » du dialogue ; visionneuse (glisser, pincer ; ⋮ en texte seul : Partager cette photo, Ouvrir dans la galerie, Mettre en premier, Régler la direction, Retirer du waypoint) ; photo que ToolMap ne lit pas (« Effacée », « Dans la galerie », « Absente ») ; liens du GPX montrés ; « … et ses 3 photos (elles restent dans la galerie) » à la suppression | rendus Robolectric en `fr-FR` de la fiche (claire, sombre), du dialogue (clavier sorti compris) et de la visionneuse (original lu, effacé, illisible après une réinstallation) conformes aux aperçus validés (V2 pour les états de Q17 B) ; sur l'émulateur : 3 photos choisies dans la galerie apparaissent dans l'ordre, « Mettre en premier » change l'ordre, « Ouvrir dans la galerie » ouvre la photo dans la galerie, « Retirer du waypoint » l'y laisse ; un lien d'un GPX importé s'ouvre dans le navigateur |
| **P41.14.3** Appareil photo du téléphone, direction | permission `CAMERA` demandée d'abord, `WRITE_EXTERNAL_STORAGE` sur Android 8 et 9 ; entrée de la galerie créée par ToolMap (`DCIM/ToolMap`, Q17 bis A ; `IS_PENDING`), `ACTION_IMAGE_CAPTURE` avec `EXTRA_OUTPUT`, retour annulé ou sans photo ; repli par un fichier de ToolMap si l'appareil photo ne peut pas écrire l'entrée en attente (§ 14 de la spécification) ; écran « Direction de la photo » après chaque photo (Q20 A ; ses états autres que « Suit la boussole du téléphone » montrés en aperçu d'abord) : boussole selon l'axe de l'objectif, déclinaison, moyenne de la dernière demi-seconde, « Boussole à calibrer », cône tourné au doigt, « Lue dans la photo » ; « Régler la direction » ; angle de champ ; lieu de la prise de vue | tests JVM : téléphone droit tourné vers l'est = 90°, moyenne de 350° et 10° = 0°, 26 mm = 67° sur la largeur d'une photo 4:3 ; Robolectric : entrée créée, confirmée, effacée à l'annulation ; sur l'émulateur (caméra simulée, capteurs virtuels réglés) : la photo est dans l'album « ToolMap », sans double dans « Appareil photo », sa direction gardée à 2° près de celle donnée aux capteurs, et l'appareil photo de l'émulateur écrit bien l'entrée en attente (sinon le repli) ; sur le téléphone de l'utilisateur : à 10° près d'un repère connu, avec l'appareil photo du fabricant |
| **P41.14.4** Cône sur la carte | couche des cônes de taille fixe à l'écran, tournés avec la carte, sous le voile de la fiche ; pastille (Q5 A) ; cônes à partir du zoom 17 que dit l'application, `LayerZoom.cameraRange(17, null, mapping).minZoom` avec le mapping de la carte, `ZoomMapping.forScreen(density, tileMagnification)` (Q18) ; ceux du waypoint touché seulement (Q18 A), aucun pour une photo « Effacée » ou « Absente » ; cône foncé de la photo affichée ; origine et pointillé (Q6 A) ; mêmes cônes pour les points du groupe | test JVM du seuil, avec `ZoomMapping.STANDARD` et avec `ZoomMapping.forScreen(2.625, 1.0)` (l'émulateur) : un cône au zoom affiché 16,5, aucun à 16,49 ; captures de l'émulateur aux zooms 16, 17 et 18 : pastilles seules au 16, puis cônes de même taille à l'écran, conformes aux aperçus `04-*` ; mesure de la carte (protocole de `docs/specs/performance.md`) sans écart notable avec 100 waypoints à photos |
| **P41.14.5** Partage hors de ToolMap, KMZ | feuille « Partager » (Q7 A) ; originaux copiés dans `cache/exports/`, position et direction écrites dans ces copies (Q12 A), jamais dans l'original de la galerie (Q19 A) ; une photo que ToolMap ne lit plus ne part pas (« Avec les 2 photos ») ; `KmlWriter` ; export KMZ (fiche ; « Exporter en KMZ… » du ⋮ des lignes et des dossiers) et import des images d'un KMZ, gardées dans le dossier privé (Q8 A, Q19 A) | tests JVM : aller-retour KMZ (mêmes photos, ordre et directions), chemins `..` ou absolus refusés, image de plus de 20 Mo et archive de plus de 200 Mo refusées ; la copie partagée porte la position et la direction, l'original de la galerie reste identique octet pour octet ; sur l'émulateur : la feuille d'Android reçoit les photos et le texte ; un KMZ exporté puis réimporté donne le même waypoint |
| **P41.14.6** Photo dans le groupe | bloc photo dans la forme du point, tiré de l'original (Q17 B), réduit à 11 776 octets (Q9 A) ; dialogue d'envoi (interrupteur, choix de la photo) ; feuille du point reçu et son cône ; « Garder dans mes waypoints » avec la photo **et le symbole** ; limite par membre (Q10 A) | tests JVM du bloc (écriture, lecture, bloc tronqué, version inconnue, image vide) et de la réduction (une photo ordinaire et une image de feuillage tiennent) ; un point avec photo tient dans 17 000 caractères une fois chiffré ; le lecteur d'aujourd'hui lit ce point et ignore la photo (test de non-régression) ; `firebase/database.rules.json` inchangé ; essai à deux émulateurs, puis sur deux téléphones par l'utilisateur |
| **P41.14.7** Sauvegarde et stockage | rubrique `photos` et format 3, ligne « Photos » à part (Q11 A), qui contient les originaux lus dans la galerie et les images gardées (Q17 B) ; version de la galerie dans le manifeste ; `photos` restaurée seulement avec `database` ; tri des liens restaurés : lisible, illisible dans la même galerie (original de la sauvegarde dans le dossier privé, sinon « Dans la galerie »), autre galerie (« Absente » sans la ligne « Photos ») ; jauge à trois parts et total de la sauvegarde ; poids des images gardées dans la jauge et la légende du stockage, même couleur ; `docs/specs/backup-format.md` complété | tests JVM : manifeste du format 3 (version de la galerie comprise), restauration de `photos` sans `database` refusée, tri des liens restaurés ; sur l'émulateur : sauvegarde avec photos, ToolMap désinstallé puis réinstallé, restauration avec la ligne « Photos » : photos revenues (dans le dossier privé), « Ouvrir dans la galerie » marche encore ; sans elle : vignettes « Dans la galerie », et « Choisir de nouveau dans la galerie… » relie la photo ; une version d'aujourd'hui (format 2 au plus) qui ouvre ce fichier dit « Cette sauvegarde vient d'une version plus récente de ToolMap : mettez l'application à jour. » |

### P41.15 — Bibliothèque

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| **P41.15.1** Créer depuis la bibliothèque | bouton « Nouveau », replié en (+) au défilement, marge de 88 dp en fin de liste ; feuille « Créer » (Q13) ; « Créer dans ce dossier… » ; waypoint depuis la liste, position et pastille (Q14), « Waypoint enregistré. » ; trace et itinéraire enregistrés dans le dossier visé | rendus en `fr-FR` conformes aux aperçus `09-*` et `10-*` ; tests de `TracksViewModel` : un élément créé dans un dossier y est, une trace commencée depuis un dossier y est enregistrée ; sur l'émulateur : waypoint, trace, itinéraire et dossier créés depuis la liste ; le bouton ne cache ni l'œil ni le ⋮ de la dernière ligne |
| **P41.15.2** Effacer une zone depuis le stockage | « Effacer une zone… » ; cadre d'« Enregistrer une zone », feuille (poids, tuiles, zooms par défaut, cartes, stockage partagé), confirmation titrée du nom de la carte, couleur selon Q16 (Q15) ; travail en arrière-plan, progression sur le bouton ; compactage sauté faute de place ; téléchargement du même stockage mis en pause | tests JVM : tuiles par zoom d'un cadre, zoom par défaut (2 × 2 tuiles) ; test sur un `.mbtiles` de test : seules les tuiles du cadre partent, la place est rendue, le compactage est sauté sans place ; sur l'émulateur, en mode avion : la zone effacée n'a plus de tuiles, le reste de la carte si |
| **P41.15.3** Effacer les tuiles d'un téléchargement | « Effacer ses tuiles » : les tuiles du téléchargement moins celles des autres zones terminées ; la zone quitte la liste | tests JVM : rectangle, polygone, couloir autour d'une trace ; deux zones qui se recouvrent : la part commune reste ; sur l'émulateur : deux zones, l'une effacée, l'autre intacte |

Ordre conseillé : P41.14.1, P41.14.2, P41.14.3, P41.14.4, P41.14.7, P41.14.5, P41.14.6 ; P41.15 est indépendant (petit
effort) et peut passer avant.

## 9. Décisions d'architecture proposées (sans numéro)

1. **Photos des waypoints** : l'original reste dans la galerie du téléphone, dans une entrée créée par ToolMap
   (`DCIM/ToolMap`, Q17 bis A) ; ToolMap n'en garde que le lien (Q17 B), dans une table Room `waypoint_photos` (base
   version 4), avec ce qu'il en sait et l'état de son accès (`galleryAccess`) ; un dossier privé ne garde que les images
   sans original lisible (photos du groupe, images d'un KMZ, originaux restaurés) ; le modèle `Waypoint` et le GPX ne
   changent pas.
2. **Direction de prise de vue** : l'appareil photo du téléphone (Q2 B) n'en écrit presque jamais (ToolMap la lit quand
   elle y est) ; ToolMap la demande après la photo, sur l'écran « Direction de la photo » (Q20 A) : boussole selon l'axe
   de l'objectif (`remapCoordinateSystem(AXIS_X, AXIS_Z)`), en degrés vrais (déclinaison ajoutée), visée exprès :
   l'écran suit la boussole dès qu'il s'ouvre, mais seul « Garder la direction » la note, jamais d'office ; aucune
   direction plutôt qu'une direction notée sans viser. CameraX reste à la lecture des QR codes.
3. **Ce que ToolMap écrit dans la galerie** : la photo prise, rien d'autre (Q19 A) ; l'original n'est jamais modifié, la
   position et la direction ne sont écrites que dans les copies que ToolMap partage ou exporte (Q12 A).
4. **Photo d'un point du groupe** : dans la forme du message `POINT` d'un waypoint (WebP de 11 776 octets au plus, bloc
   versionné), sans nouveau message ni règle du serveur ; nombre de points avec photo limité par membre. Complète
   ADR-113.
5. **Sauvegarde format 3** : rubrique `photos` (les originaux lus dans la galerie et les images gardées, Q17 B),
   restaurée seulement avec la base ; le manifeste note la version de la galerie, qui trie les liens restaurés. Complète
   `docs/specs/backup-format.md`.
6. **KMZ pour un export avec photos** : `KmlWriter` dans `:core` ; import des images d'un KMZ avec des bornes de taille
   et de chemin.
7. **Effacement de tuiles par zone** : `StorageManager.purgeArea` dans un travail en arrière-plan, compactage seulement
   s'il y a la place ; pour un téléchargement, ses tuiles moins celles des autres zones terminées.
8. **Seuil des cônes** : `LayerZoom.cameraRange(17, null, mapping)`, avec le mapping de la carte
   (`ZoomMapping.forScreen(density, tileMagnification)`, comme les calques), la règle des plages de zoom des calques
   (ADR-123), pour que « zoom 17 » soit celui que dit l'application, quelle que soit la netteté choisie.

## 10. Domaines réseau fermés et refus

- `developers.google.com` : refusé par le proxy (403) ; documentation KML et KMZ non relue.
- `commons.wikimedia.org` : refusé par le proxy (403) ; photos prises dans des paquets Ubuntu à la place (§ 6).
- `repo1.maven.org` : trop de demandes (429) pendant la première version (rendus Robolectric, abandonnés depuis pour les
  captures) ; contourné alors par le miroir de Maven Central de Google, par un script d'initialisation de Gradle
  temporaire, hors du dépôt.
- `github.com/JRRocks/Library` : pas un refus du réseau, mais le rattachement du dépôt refusé (§ 6).
- Pages des photos (`skitterphoto.com`, `magdeleine.co`) : refusées par le proxy (403) ou introuvables (« ENOTFOUND »)
  pour l'outil de lecture des pages ; de même `sources.debian.org`, `packages.ubuntu.com`, `snapshot.debian.org`,
  `tracker.debian.org` et `metadata.ftp-master.debian.org` (403 ou pas de réponse). Ouverts : `changelogs.ubuntu.com`
  et `launchpad.net` (fichiers `copyright` lus en ligne, § 6), et les paquets d'Ubuntu par `apt`.
- `github.com/buddiesofbudgie/budgie-backgrounds` : pas essayé, l'accès de la session à GitHub se limitant au dépôt du
  projet ToolMap ; sa version 3.0 est lue dans l'archive signée du paquet source (§ 6).
- L'installation de `pyoxipng` (compression sans perte des PNG) a été refusée par la vérification automatique des
  permissions ; je ne l'ai pas contournée : les PNG sont recompressés par Pillow seul.

## 11. Remarques pour la session principale

- Sur `waypoint-sur-la-carte.jpg`, le disque d'« Aiguille du Midi » n'a **pas de nom à sa droite**, alors que le code en
  écrit un (`MapLabels`, 13 sp) et que le réglage des noms (`placemarks.labels`) est allumé par défaut. Les aperçus
  suivent la capture. À regarder sur l'émulateur : défaut de l'application (police des noms non servie ?) ou réglage
  éteint sur l'émulateur.
- L'échelle s'écrit « 1:10,527 » : en français, la virgule se lit comme un séparateur décimal (« 1:10,5 »). Hors du
  sujet de cette conception, non changé dans les aperçus.
- Le « Un waypoint n'a ni photo ni note » du § 3.7 n'est plus vrai pour la note : la description existe (« + Ajouter
  une description »). Seules les photos manquent.
- Défaut trouvé : « Garder dans mes waypoints » d'un point du groupe **perd son symbole** (`ShareViewModel.keepShare`
  crée le waypoint sans `sym`, alors que `GroupPoint` le porte). Corrigé par P41.14.6 dans la variante choisie (Q9 A) ;
  à corriger de toute façon, même sans photos.
- Les spécifications décrivent les variantes choisies le 9 et le 12 décembre ; aucune question n'y reste ouverte.
- Pour le nouvel essai : `index.html` montre les 87 écrans en 15 sections, une par sujet ; chaque légende dit d'où vient
  l'écran (capture, capture retouchée, redessiné d'après le code, proposé) et la marque de sa variante (choisie, non
  retenue) ; les variantes non retenues restent, à la fin de leur section.

## 12. Les 13 points du contre-essai du cdcb11e

Les 70 PNG ont tous été rendus de nouveau : 44 changent, les 26 autres sont identiques à ceux de cdcb11e, octet pour
octet. Ce sont les écrans qu'aucun point ne touchait, ou ceux dont seule la légende change (04-cone-A, B et C, les
« actuel » de la bibliothèque tirés d'une capture).

1. **Licence des photos de `07-qualite`.** Je l'ai établie sur les paquets 24.04 eux-mêmes (§ 6). Le lac est
   `trakking-by-<auteur>.jpg`, du paquet `budgie-wallpapers-groovy` : **CC0** d'après son bloc `Files:` / `License:`,
   copié au § 6. La forêt était `forest_road_by_<auteur>.jpg`, du paquet `budgie-wallpapers-kinetic`, que son bloc
   donnait aussi sous CC0 ; je n'avais pas ouvert la page citée dans ce bloc, et le contre-essai du b287b80 y a lu
   « CC BY ». **Corrigé au § 13, point 1** : la forêt est retirée, remplacée par une plantation de thé sous CC0. Le
   fichier sous CC-BY-SA-4.0 relevé sur la branche principale du projet amont, `mountain-lake_by_<auteur>.jpg`, est une
   autre photo ; aucun aperçu ne l'utilise. Le bas de l'image dit « Photos sous CC0 : paquets Ubuntu budgie-wallpapers
   24.04 et budgie-backgrounds 3.0 », comme l'introduction de la section 7 d'`index.html`.
2. **Téléchargements.** `13-telechargements-actuel.png` est la capture `telechargements-menu.jpg` telle quelle : la
   barre n'a aucune action, et la zone s'appelle « Zone du 8 déc. 2026 à 18:11 » (19 tuiles · 299 Ko ·
   OpenStreetMap). `13-telechargements-menu.png` part de la même capture, avec un menu plus long d'une ligne de 48 dp
   (cette version disait 44,5 dp, à tort : § 13, point 17) :
   - le bas du menu et son ombre descendent, et le fond est blanc entre les deux ;
   - les bords sont des copies d'un morceau droit des bords de la capture, en recouvrement, sans raccord visible ;
   - « Effacer ses tuiles · 299 Ko ; les autres zones restent » se place comme la ligne du dessus (icône à x 157,1 dp,
     textes à x 193,1 dp, les mesures des lettres de la capture).

   Le nom de la zone est le même dans les images, dans `library-create-purge.md` (§ 2) et au § 4.
3. **Page « Hors ligne ».** `12-hors-ligne-actuel.png` est la capture `hors-ligne-clair.jpg` telle quelle :
   interrupteurs éteints en #506169, lignes de 64 dp, panneau de 356,6 dp qui commence à 456,8 dp.
   `12-hors-ligne-B.png` est la même capture, où seuls les deux textes de la 3e entrée changent : « Zone hors ligne » et
   « Enregistrer ou effacer les tuiles d'une zone ». Ils sont écrits à la place de ceux de la capture, à 0,2 dp près ;
   l'icône et le chevron restent. Un cadre orange (#F57C00, 2 dp) entoure cette entrée, et la légende dit qu'il n'est pas
   dans l'application.
4. **Bibliothèque « actuel ».** Les images gardent « 10 waypoints », le compte de l'histoire commune (§ 4) et de la
   carte. Les quatre légendes (`09-bibliotheque-actuel`, `-ligne-actuel`, `-dossier-actuel`, `-sombre-actuel`) disent
   « Capture retouchée : 10 waypoints dans le titre (8 sur la capture) ». Celle de `09-bibliotheque-actuel` dit aussi que
   le ⋮ ouvert de la capture est effacé (point 10).
5. **Haut des fiches proposées.** Les 14 écrans cités ont la barre d'état de leur capture :
   - « 6:07 » avec l'icône de localisation, celle de `waypoint-fiche-menu.jpg` ;
   - « 6:19 » pour `01-fiche-sombre`, celle de `waypoint-fiche-sombre.jpg`.

   Le script `outils/fichebar.py` (vert de la batterie corrigé au § 13, point 15) découpe les seules icônes de ces deux
   barres en PNG transparents
   (`assets/barre-etat-fiche.png`, `barre-etat-fiche-sombre.png`). Il estime le fond de chaque colonne au-dessus et
   au-dessous des icônes, puis sépare chaque pixel de ce fond. Recomposé sur ce fond, l'écart à la capture dans la zone des
   icônes est de 2,7 à 2,8 en moyenne, de 19 à 25 au plus (sur 0 à 255). La barre est posée sur la carte déplacée et
   voilée, comme sur la capture : Android la dessine transparente. Sur le voile d'une feuille (02-ajout, 05-…), les
   icônes restent au-dessus du voile.

   La carte est celle de `waypoint-sur-la-carte.jpg` (le waypoint à x 277, y 385 dp), remontée de 90 dp pour A, de
   154 dp pour B, de 84 dp pour C et de 296 dp pour « Abri Simond ». Elle n'est pas centrée sur le waypoint comme sur la
   capture de la fiche : centré à y 457 dp, il serait sous la fiche plus haute de A et de B. Elle remonte d'au moins
   84 dp pour que ses propres boîtes sortent de l'écran (C). La boîte des coordonnées donne le centre de
   cette carte déplacée (45.87619, 6.88596 pour A) ; celles de l'échelle et du GPS sont celles de la capture de la
   fiche. Les 14 légendes le disent : « Carte de la capture « waypoint sur la carte » remontée de N dp : le waypoint
   reste au-dessus de la fiche ». En plus : le viseur et la visionneuse (02-viseur…, 03-visionneuse…), qui s'ouvrent
   depuis cette fiche, ont la même barre « 6:07 » en icônes blanches (`assets/barre-etat-fiche-blanche.png`, du même
   script).
6. **Viseur.** « Aiguille du Midi · 3 photos » dans `02-viseur.png` et `02-viseur-calibrer.png`, avec la 3e photo (le
   panneau) en vignette. « Photo 4 de « Aiguille du Midi » · direction 344° N » dans `02-viseur-garder.png`. La spec
   (`waypoint-photos.md`, § 5) dit la même chose.
7. **État du membre.** « Pixel 8 · En ligne · il y a 1 minute » (`06-groupe-recu-actuel.png`), comme
   `peerStateLabel`. Les deux écrans partagent ce code ; dans `06-groupe-recu.png`, la feuille plus haute cache la ligne.
8. **Feuille de partage d'Android.** `05-partage-C.png` porte une étiquette orange au-dessus de la feuille :
   « Schéma de la feuille de partage d'Android ». C'est la couleur des marques d'aperçu, comme le cadre du point 3. La
   légende le dit aussi.
9. **Cartes de la sauvegarde.** La liste triée est maintenant un seul bloc, comme sur `sauvegarde-carte-cochee.jpg` :
   - le bloc vient de la capture : lignes, traits qui commencent après la vignette, coins arrondis sous la dernière
     ligne seulement ;
   - dans chaque ligne, seuls la vignette, le nom et la barre de la carte qui vient là sont déplacés (x 24 à 292 dp, à
     8 dp des traits) ;
   - les cases restent à leur place, les poids sont réécrits.

   Un trait par séparation, à 57,14 dp l'un de l'autre, dans les trois écrans (vérifié au pixel). La légende de
   `08-sauvegarde-actuel` dit que l'ordre change avec les poids : « Terrarium (altitudes) » passe en 2e.
10. **Traits de la bibliothèque.** Les écrans clairs partent d'une capture sans menu, `assets/bibliotheque-sans-menu.jpg`,
    faite par `outils/libclean.py` à la résolution de la capture (1080 × 2400). Les lignes de la liste sont à 150 px
    exactement l'une de l'autre. Une ligne recopiée d'une autre, à un nombre entier de lignes, garde donc son trait sur
    les mêmes pixels :
    - à droite de x 250 dp : l'œil, le ⋮ et le trait de la ligne 8 ;
    - de x 200 à 250 dp (le bord de l'ombre du menu) : du blanc, et le trait de la même ligne pris de x 100 à 150 dp ;
    - les lignes 6 et 7 : `bibliotheque-dossier-menu.jpg`, les mêmes lignes sans menu.

    Vérifié par un script qui compare, pour chaque trait, son profil vertical à x 160, 200, 225, 250, 320 et 380 dp :
    aucun écart dans les 15 écrans de la bibliothèque, hors du bouton « Nouveau » ou (+) et de son ombre. Ce contrôle ne
    voyait pas un trait trop épais d'un bout à l'autre : il en restait quatre, corrigés au § 13, point 14.
11. **Bulle du viseur.** Elle a la largeur de sa plus longue ligne, centrée, à 24 dp au moins de chaque bord. Son texte
    tient sur deux lignes : « Faites des huit avec le téléphone ; / la photo sera notée « direction imprécise » ».
12. **Reprendre / Garder.** Ce sont les boutons de l'application : 40 dp de haut, coins de 12 dp
    (`MaterialTheme.shapes.small`). « Reprendre » est à contour blanc, « Garder » tonal. La légende et la spec
    (`waypoint-photos.md`, § 5) le disent ; l'image dessinait pourtant un contour gris (§ 13, point 18).
13. **Boîte GPS des 04-cone.** Gardée, et dite : les légendes de 04-cone-A, B et C finissent par « Boîte GPS ajoutée à
    la capture de la carte, comme sur la fiche ».

Autres changements de cette version :
- les apostrophes des textes ajoutés sont droites (« n'a pas », « d'une zone »), comme celles de `strings.xml` ;
- `P.clipCap` copie une partie d'une capture en déplaçant la capture entière, coupée au bord (`clip-path`). La copie
  tombe ainsi sur la grille de `P.cap` ; avec `P.patch`, elle était décalée de 0,4 px environ.

Vérifications :
- `index.html` charge les 70 écrans sans erreur, chacun une fois ;
- les 70 PNG ont été relus sur 12 planches, et les menus, les traits et la sauvegarde au pixel ;
- aucune métadonnée dans les PNG et les JPEG ;
- aucune adresse, aucun nom, aucun chemin du poste dans les fichiers changés ;
- relancés, les deux scripts redonnent les fichiers d'`assets/` à l'octet près.


## 13. Les 7 points du contre-essai du b287b80

Les 70 PNG ont été rendus de nouveau : 41 changent, les 29 autres sont identiques à ceux de b287b80, pixel pour pixel,
et n'ont pas été réécrits. Les 41 : les 26 barres d'état du point 15 (dont `02-viseur-garder`, aussi au point 18, et
`07-qualite`, aussi au point 1), `02-dialogue-clavier` (point 16), `13-telechargements-menu` (point 17), les trois
`08-sauvegarde` (point 19) et dix écrans de la liste (point 14 : `09-bibliotheque-A`, `-A-fin`, `-A-replie`, `-B`,
`-C`, `-actuel`, `-dossier`, `-ligne`, `-sombre`, `10-waypoint-enregistre`).

**1. Forêt de `07-qualite`** (commits 7e2dbc8 et 6fb5d96).
- Retirée : `assets/foret-vue.jpg`, `foret-detail.jpg` et `foret-groupe.webp` sont supprimés par le 7e2dbc8 ;
  `img/07-qualite.png`, qui la montrait encore dans le 7e2dbc8, est refaite par le 6fb5d96 ; aucun fichier ne la
  montre ni ne la cite plus, hors de ce rapport (et, depuis le § 14, du crédit de `README.md`). Elle reste dans
  l'historique de cette branche (fichiers `assets/foret-*` des commits f108181, cdcb11e et b287b80 ; image
  `img/07-qualite.png` des commits cdcb11e, b287b80 et 7e2dbc8), jamais dans `conception/groupes-hierarchiques` :
  fusionnée en un seul commit (« squash »), cette branche la laisse hors de l'historique de la branche de conception et
  de `main`. (Versions corrigées au § 15, point 2.)
- Remplacée par une plantation de thé, `tea-gardens.jpg` du paquet Ubuntu `budgie-backgrounds` 3.0-1, sous
  **CC0-1.0** (§ 6) :
  - le bloc `Files: *` du fichier `copyright` du paquet ;
  - les fichiers `copyright` que publie Ubuntu en ligne pour 3.0-1 (identique à l'octet), 3.0-2 et 4.2-1, lus le
    2026-12-09 : même bloc, même licence ;
  - la version 3.0 du projet amont, à la signature bonne pour la clé du projet : son `README.md` n'admet que CC0 ou le
    domaine public, exige la source d'une image dont le contributeur n'est pas l'auteur, et dit toutes les images revues
    et conformes ; son `LICENSE` est CC0 1.0.

  La phrase fausse de l'ancien § 6 (« Les deux sites cités en Comment: publient leurs photos sous CC0 ») est retirée ;
  chaque photo y est citée avec ce qui a été vérifié et ce qui ne l'a pas été.
- **Limite** : la page propre de cette photo n'a pas pu être lue. La version 3.0 n'a pas de crédits image par image :
  l'auteur, la licence et la source d'une image se donnent dans la demande de fusion qui l'ajoute (modèle
  `.github/PULL_REQUEST_TEMPLATE.md` : « Author », « License: (Must be CC0 or Public Domain) », « Source: (If any) »),
  sur GitHub, que cette session ne lit que pour le dépôt ToolMap ; les sites de photos sont refusés par le proxy (§ 10).
  Les métadonnées de la photo amont ne nomment ni auteur ni droits (un Canon EOS 60D, développée dans Lightroom 6.7 en
  2016). À vérifier si la session principale peut ouvrir GitHub : la demande de fusion qui a ajouté
  `backgrounds/tea-gardens.jpg` à `buddiesofbudgie/budgie-backgrounds`, et la page qu'elle donne pour source s'il y en
  a une. Si cette page dit autre chose que CC0 : garder le lac seul (« Le lac peut rester »), ou une autre image du même
  paquet après la même vérification.
- L'exemple « la photo descend à 400 px » ne reste pas. La plantation reste à 480 px, c'est sa qualité qui descend, à
  40 (le lac reste à 50) ; le titre de la section devient « Plantation de thé (feuillage : la qualité descend à 40) ».
  Une image qui descend de taille reste montrée par la première mesure (§ 3 : herbe et gravier, 240 px).
- Valeurs refaites : gardée 2048 × 1365 · 652 Ko ; envoyée 480 × 320 · 11 Ko (11 652 o, qualité 40) ; variante B
  (1280 px) 98 358 à 186 480 o. Dans ce rapport (§ 2 point 13, § 3, § 6, § 12 point 1), `waypoint-photos.md`
  (l. 90-92 et 271-273), `questions.md` (l. 56-57 et 124-126, Q3 et Q9) et `index.html` (l. 101-102).
- Remarque pour le code de P41.14 : la même photo telle que la publie le projet (1 604 871 o, avant le
  `scripts/optimizeImage.sh` du paquet) pèse 11 810 o en qualité 40, 34 octets de trop ; la règle prend alors la
  qualité 30, 9 234 o. Avec des pas de 10, une photo trop lourde de 0,3 % perd 22 % de ses octets. Des pas de 5 (ceux
  des colonnes de comparaison de `tools/photos/group-photo-size.py`) ou une recherche par dichotomie garderaient plus
  de détail. Sans effet sur les questions.

**14. Traits doublés.**
- Cause : le moteur qui rend les PNG (Chromium) pose chaque bord d'une boîte sur un dp entier, avant de doubler (essai :
  une boîte placée à 10,5 dp tombe sur les rangées 22 et 23). Un trait de 1,14 dp posé entre deux dp devenait un trait de
  1 ou de 2 dp. Là où une ligne dessinée suit une ligne recopiée de la capture, les deux traits se touchaient : 4 px.
- Correction (`p41-ecrans.js`, `library()` et `libRow()`) : la liste est décalée d'un nombre entier de dp (son décalage
  et le haut de sa découpe sont arrondis) ; chaque trait dessiné fait 1 dp, posé sur un dp entier ; la première ligne
  ajoutée commence 1 dp plus haut, et son fond couvre le trait de la capture à cet endroit.
- Résultat : un seul trait de 1 dp (deux rangées de #D9DDE0) aux quatre raccords cités : y 1536-1537 de
  `09-bibliotheque-A-replie`, y 1260-1261 de `09-bibliotheque-A-fin` et de `09-bibliotheque-ligne`, y 1140-1141 de
  `10-waypoint-enregistre`. Sept autres traits de 3 px aux raccords des mêmes listes ont disparu aussi (y 1649-1651 de
  `09-bibliotheque-A`, `-B`, `-dossier` et `-sombre`, y 1745-1747 de `-C` et `-actuel`, y 683-685 de
  `10-waypoint-enregistre`).
- Contrôle de chaque trait de chaque image, par deux scripts, avant et après :
  - les traits aux couleurs des séparateurs (liste, `outlineVariant`, `outline`, feuille d'Android, gris des
    captures) : toute suite d'au moins 150 px de long, rangée par rangée ; ceux de 3 px ou plus passent de 68 à 57. Les
    57 restants ne sont pas des séparateurs : barres des cartes (sauvegarde, stockage) et jauge du stockage ; ombres des
    menus, des boutons flottants (« Nouveau », « Nouvelle zone ») et du message en bas ; bouton grisé « Enregistrer » de
    `10-waypoint-liste-C` ; barre de gestes ; contenu des photos et des cartes ; traits des captures elles-mêmes, que le
    passage de 2,625 à 2 px par dp étale sur 3 rangées (le poids d'un trait de 2 px) ;
  - tous les traits, de toute couleur (une suite d'au moins 120 px d'une couleur qui tranche à 4 px au-dessus et
    au-dessous) : les seuls nouveaux traits épais sont le contour de « Reprendre » (3 px, point 18) et des rangs de la
    plantation ; les quatre traits doublés ont disparu ; dans `09-bibliotheque-A-fin` et `-ligne`, les traits des lignes
    recopiées de la capture montent de 1 dp avec leur part de la liste (décalage arrondi) ;
  - les traits verticaux, par le premier script sur les images tournées : aucun séparateur, seulement le bord droit des
    ombres des menus et le contenu des captures.

  Dans les listes, l'écart entre deux séparateurs voisins va de 114 à 115,3 px, mesuré au centre pondéré de chaque
  trait : 114,2 à 114,4 px entre deux traits de la capture (ses 150 px), toujours 114,0 px (57 dp) entre deux traits
  dessinés, chacun sur le dp entier le plus proche de la place du trait de la capture, 115,2 à 115,3 px au raccord des
  deux (115,23 dans `-sombre`, 115,27 dans les listes claires). Chaque trait pèse 1,8 à 2,1 px. (Phrase corrigée au
  § 14, point 3.)

**15. Vert de la batterie.** `outils/fichebar.py` écrit maintenant le vert des captures, **#18CC47** (24, 204, 71), au
lieu de #27C44F. `outils/statusbar.py`, ajouté, est le script qui fait `assets/barre-etat-noire.png` et
`barre-etat-blanche.png` : il était resté hors du dépôt ; il écrit aussi #18CC47. Relancés, les deux scripts redonnent
les cinq barres d'`assets/` à l'octet près. Les 26 images citées sont refaites. Le corps de la batterie est #18CC47 dans
les 53 images qui en montrent une ; à 3 près de #27C44F sur chaque canal, il reste 0 à 49 pixels de bord, comme les
20 des captures (`01-fiche-actuel`, `05-partage-actuel`) : des bords anticrénelés, où le vert se mêle au fond. (Phrase
corrigée au § 14, point 2.)

**16. Dialogue avec le clavier.** `02-dialogue-clavier` part maintenant de la carte de `02-dialogue`
(`waypoint-modifier-dialogue.jpg`, sous son voile), comme le fait l'application (`nouveau-waypoint-clavier.jpg`) : la
carte raccourcit en gardant son centre, donc remonte de la moitié de ce qu'elle perd, (825,9 − 489,5) / 2 = 168,2 dp.
Les trois boîtes restent en haut avec leurs textes, dont « 45.87861, 6.88750 », comme dans `02-dialogue` et
`02-dialogue-actuel`. Le + et le − remontent avec la barre de l'application (336,4 dp), au-dessus du clavier. Sur la
capture, un nom de route longe le bord du + : le + prend le bord et l'ombre du −, et de son propre disque seulement
l'intérieur.

**17. Menu des téléchargements.** J'ai gardé 48 dp, et corrigé le rapport (§ 12, point 2). Sur
`telechargements-menu.jpg`, je mesure le menu d'une ligne à 168 px, pas 160 : son bord haut entre les rangées 489 et 490
(186,5 dp), son bord bas entre 657 et 658 (250,5 dp), aux colonnes x 200, 300 et 380 dp, soit **64 dp = 8 + 48 + 8**.
C'est le menu de Material 3 : `DownloadScreen.kt` y met un `DropdownMenuItem` de `androidx.compose.material3`, haut de
48 dp au moins (`MenuTokens.ListItemContainerHeight`), dans un menu de 8 dp de marge en haut et en bas ; ses deux lignes
de texte font 36 dp. Une 2e ligne allonge donc le menu de 48 dp. L'image le faisait déjà (bord du bas déplacé de 238,7 à
286,7 dp) ; ce qui était faux : le fond blanc ajouté (44,5 dp), le rapport, et « Effacer ses tuiles » posé 97 px sous
« Retirer de la liste ». Maintenant : fond blanc de 48 dp ; icône et deux lignes de texte exactement 48 dp (96 px) sous
celles de la 1re ligne (mesuré sur l'image : lettres aux rangées 410-430 et 447-469, puis 506-526 et 543-563). Les
boîtes de texte sont décalées d'un demi-dp, parce que le moteur pose une boîte de texte sur un dp entier.

**18. Contour de « Reprendre ».** L'image dessine maintenant un contour **blanc de 1,5 dp** (3 px), l'épaisseur des
boutons à contour de l'application (`Controls.kt`, `outlinedBorder` : `BorderStroke(1.5.dp, primary)`), blanc parce que
le viseur est noir. La spec le dit (`waypoint-photos.md` l. 127 : « contour blanc de 1,5 dp, l'épaisseur des boutons à
contour de l'application »). Dans `p41-ui.js`, le contour est une ombre intérieure : un bord CSS de 1,5 px est dessiné
large de 1 dp par le moteur, et il élargissait le bouton de 2 dp, ce que le contour de Compose ne fait pas. « Reprendre »
est le seul bouton à contour des aperçus.

**19. Barre de Terrarium.** 296 Ko sur 7 230 Ko font 4,09 %, soit 4,91 dp des 120 dp de la barre, au lieu des 3,6 dp
(3 %) de la capture. Dans les trois `08-sauvegarde`, le remplissage de la capture, couleur `outline` (#B7C6CC, celle
d'une carte non cochée), s'arrête à 79,6 dp (x 209 px de la capture) ; il est prolongé jusqu'à 80,9 dp par ses propres
colonnes pleines (x 204 à 209 px de la capture), recopiées juste après lui et coupées à 80,9 dp, sur les rangées de la
barre de la capture (rangées 1384-1392 de `-actuel`, 1538-1546 de `-A`, 1398-1406 de `-B`), avec ses rangées de bord.
(Refait au § 14, point 4 : la première version, un aplat, avait des bords plus clairs.) Il couvre maintenant x 152 à
161 px, contre 152 à 158 pour SnowBase (192 Ko, 2,7 %) et IGN (156 Ko, 2,2 %), qui restent au minimum de 3 %.

Vérifications :
- `index.html` charge les 70 écrans sans erreur, chacun une fois ;
- les 70 PNG sont en RGB, 822 × 1828, sans métadonnée ; les 41 PNG changés ont été relus en planches, et les quatre
  raccords, le menu, le contour et les barres au pixel ;
- aucune adresse, aucun nom, aucun chemin du poste dans les fichiers changés ;
- aucun fichier hors de `docs/previews/p41-waypoints/` et de `docs/specs/waypoint-photos.md` n'a changé dans cette
  version ; `.conception-privee` est toujours à la racine.

Remarque pour la session principale : `conception/groupes-hierarchiques` a avancé depuis le départ de cette branche
(c28eaa1) : journal, plan, nouvelles captures (dernière vue : 4d0fc78). Cette branche n'en a rien repris. Ses
captures (`docs/previews/p41-captures/`, copiées au commit 81fba63) sont celles de la branche de conception, sauf
`notification-aller-vers.jpg` et la ligne du `README.md` qui la décrit, ajoutées depuis là-bas.

## 14. Les 5 points du contre-essai du 6fb5d96

**1. Lignes dessinées de la bibliothèque : chaque ligne bouge d'un seul bloc.**
- Cause, confirmée : dans `libRow()`, chaque partie d'une ligne dessinée avait sa propre place à partir du haut de la
  ligne, un nombre de dp avec des décimales (y + 9,15 pour le titre, y + 13,33 pour le disque, y + 16,1 pour l'icône
  d'une trace, y + 16,57 pour l'œil et le ⋮, y + 34 pour le sous-titre), et le moteur arrondissait chacune au dp entier
  de son côté, le trait étant posé à part
  (§ 13, point 14). Selon les décimales de chaque ligne, une partie tombait 1 dp plus haut ou plus bas que sa voisine :
  ce sont les déplacements relevés par le contre-essai.
- Correction (`p41-ecrans.js`, `libRow()`) : chaque ligne est une boîte posée sur le dp entier de son trait, et toutes
  ses parties y sont posées à un écart fixe de ce trait (table `RG`), le même dans toutes les lignes et toutes les
  images. Un demi-dp, quand il le faut, est un pixel du PNG donné par `translateY`, que le moteur n'arrondit pas. La
  pastille photo, absente des captures (elle est nouvelle), est à sa place dessinée contre son disque : son bord haut
  1,5 dp au-dessus de celui du disque, au lieu de 1 dp dans le b287b80 et de 2 dp dans le 6fb5d96, où les deux étaient
  arrondis chacun de son côté. Le drapeau reste centré dans son disque.
- Écarts pris sur la capture : `assets/bibliotheque-sans-menu.jpg` et `p41-captures/bibliotheque-sombre.jpg`, à
  2,625 px par dp, 6 lignes de waypoint et 5 lignes de trace dans chacune, mesurés depuis le centre pondéré du trait de
  la ligne (les deux captures donnent les mêmes valeurs à 0,02 dp près). Les lignes dessinées, mesurées de la même façon
  sur les PNG, sont à 0,2 dp au plus de la capture :

  | depuis le centre du trait | capture | lignes dessinées |
  |---|---|---|
  | centre du disque | 28,83 dp | 29,0 dp |
  | centre de l'icône d'une trace (son encre) | 28,82 | 29,0 |
  | ligne de base du titre | 26,15 | 26,0 |
  | ligne de base du sous-titre d'un waypoint | 44,44 | 44,5 |
  | ligne de base du sous-titre d'une trace | 45,20 | 45,0 |
  | centre de l'œil | 28,83 | 29,0 |
  | centre du ⋮ | 29,01 | 29,0 |

  Sur la capture, le sous-titre d'une trace est 0,76 dp plus bas que celui d'un waypoint : la flèche « ↑ » de ses
  chiffres vient d'une autre police, qui abaisse la ligne. Les lignes dessinées le reprennent (0,5 dp). Écarts internes :
  du titre au sous-titre, 18,29 dp (waypoint) et 19,05 dp (trace) sur la capture, 18,5 et 19,0 dessinés ; du centre du
  disque à la ligne de base du titre, 2,68 dp sur la capture, 3,0 dessinés.
- En pixels du PNG, depuis la première rangée du trait, dans toutes les lignes dessinées des 10 images de listes
  changées : icône d'une trace +37 ; disque +27 ; drapeau +44, centré (mêmes marges en haut et en bas) ; pastille +24
  (son bord blanc ; son pétrole à +26) ; titre +30 (+29 quand une hampe ou un accent monte plus haut que les capitales :
  Séracs, Aiguille du Midi, Abri Simond) ; sous-titre +73 (trace) ou +72 (waypoint) ; œil +44 ; ⋮ +43.
- Ce qui bouge :
  - le plus grand déplacement : le sous-titre des waypoints dessinés monte de 4 px (2 dp) depuis le b287b80 (2 px dans
    `-A-replie`), de 2 ou 4 px depuis le 6fb5d96. Il était trop bas : 20 dp sous le titre, contre 18,3 sur la capture ;
  - le sous-titre des traces monte de 1 px depuis le 6fb5d96 (de 3 px depuis le b287b80 pour ACTIVE LOG #2 dans
    `-A-fin` et `-ligne`) ;
  - la pastille photo monte de 2 px depuis le b287b80 et ne bouge pas depuis le 6fb5d96 : c'est son disque qui monte
    de 1 px, d'où les 1,5 dp dits plus haut ;
  - les autres parties bougent de 1 px (un demi-dp), sauf le drapeau d'Abri Simond (point suivant) et dans
    `09-bibliotheque-A-replie`, où le trait des deux premières lignes dessinées est descendu de 2 px au § 13 (point 14) :
    l'œil et le ⋮ y sont à +3 px du b287b80, +1 du 6fb5d96 ;
  - le drapeau d'Abri Simond, centré dans son disque depuis le 6fb5d96 (18 rangées au-dessus et 18 au-dessous, au lieu
    de 20 et 16 dans le b287b80), le reste : c'est un mieux. Tous les drapeaux des lignes dessinées ont maintenant ces
    18 et 18 rangées (comptées depuis la première et la dernière rangée du disque jusqu'aux rangées qui ont un pixel
    plus clair que 230 sur chaque canal : la mesure qui redonne les 20 et 16 du contre-essai), et chacun bouge avec son
    disque ;
  - les traits ne bougent pas depuis le 6fb5d96. Depuis le b287b80, ceux qui ont bougé au § 13 (point 14), mesurés à
    x = 30 px (rangées de la couleur d'un trait, à 3 près sur chaque canal) :
    - dans `09-bibliotheque-A-fin`, `-ligne` et `10-waypoint-enregistre`, les traits d'Aiguille du Midi et d'Abri
      Simond montent de 2 px ; celui de Séracs, un trait doublé de 4 rangées dans le b287b80 (1260-1263 dans `-A-fin`
      et `-ligne`, 1140-1143 dans `-enregistre`), ne garde que ses 2 rangées du haut ;
    - dans `09-bibliotheque-A-replie`, celui d'ACTIVE LOG #3 descend de 2 px (1420-1421 à 1422-1423) ; celui d'ACTIVE
      LOG #2, doublé (1534-1537), ne garde que ses 2 rangées du bas ;
    - dans `10-waypoint-enregistre`, `09-bibliotheque-A`, `-B`, `-dossier`, `-sombre`, `-actuel` et `-C`, celui
      d'ACTIVE LOG #3, au raccord avec la capture, perd sa rangée du haut, qui avait la couleur du trait de la capture
      (683-685 à 684-685 dans `-enregistre`, 1649-1651 à 1650-1651 dans les quatre suivantes, 1745-1747 à 1746-1747
      dans `-actuel` et `-C`) ;
    - les autres ne bougent pas.

    (Corrigé au § 15, point 1 : ce paragraphe disait 3 rangées pour le trait de Séracs, 2 px pour celui d'ACTIVE LOG
    #2 de `-A-replie`, et ne disait le trait d'ACTIVE LOG #3 que pour `-sombre`.)

  Chaque déplacement qui reste, partie par partie : rangées de la partie dans le PNG de cette version (première et
  dernière rangée qui porte de l'encre ; pour le trait, rangées de sa couleur à x = 30 px), puis son déplacement depuis
  le b287b80 ; depuis le 6fb5d96, en px (« −1/0 » : le haut bouge de −1, le bas ne bouge pas). La pastille : son disque
  pétrole, sans son bord blanc (2 px plus haut). Une case vide : partie absente, ou sous le pied de la liste. Mesuré
  sur des rendus des trois versions faits sans les boutons « + » et « Nouveau » ni le menu posés sur la liste (eux ne
  bougent pas) ; dans les images, ils cachent les parties dites sous chaque tableau. Le trait, lui, est mesuré sur les
  images elles-mêmes.

  `09-bibliotheque-A-fin` et `-ligne` (dans `-ligne`, le menu cache l'œil et le ⋮ des lignes d'ACTIVE LOG #3 à
  Séracs, et la fin du sous-titre d'ACTIVE LOG #2 ; le reste est le même) :

  | ligne | trait | icône / disque | drapeau | pastille | titre | sous-titre | œil | ⋮ |
  |---|---|---|---|---|---|---|---|---|
  | ACTIVE LOG #3 | 918-919 (0 ; 0) | 955-998 (−1 ; +1) |  |  | 948-971 (−1 ; +1) | 991-1009 (−1 ; −1) | 962-991 (+1 ; +1) | 961-992 (+1 ; +1) |
  | ACTIVE LOG #2 | 1032-1033 (0 ; 0) | 1069-1112 (−1 ; +1) |  |  | 1062-1085 (−1 ; +1) | 1105-1125 (−3 ; −1) | 1076-1105 (+1 ; +1) | 1075-1106 (+1 ; +1) |
  | 001 | 1146-1147 (0 ; 0) | 1173-1236 (−1 ; −1) | 1190-1218 (−1 ; −1) |  | 1176-1199 (−1 ; +1) | 1218-1235 (−4 ; −2) | 1190-1219 (+1 ; +1) | 1189-1220 (+1 ; +1) |
  | Séracs | 1260-1261 (0/−2 ; 0) | 1287-1350 (−1 ; −1) | 1304-1333 (−1 ; −1) | 1286-1311 (−2 ; 0) | 1289-1313 (−1 ; −1) | 1332-1349 (−4 ; −2) | 1304-1333 (+1 ; +1) | 1303-1334 (+1 ; +1) |
  | Aiguille du Midi | 1374-1375 (−2 ; 0) | 1401-1464 (−1 ; −1) | 1418-1447 (−1 ; −1) | 1400-1425 (−2 ; 0) | 1403-1433 (−1 ; −1) | 1446-1463 (−4 ; −4) | 1418-1447 (−1 ; +1) | 1417-1448 (−1 ; +1) |
  | Abri Simond | 1488-1489 (−2 ; 0) | 1515-1578 (−1 ; −1) | 1532-1561 (−3 ; −1) |  | 1517-1541 (−1 ; −1) | 1560-1577 (−4 ; −4) | 1532-1561 (−1 ; +1) | 1531-1562 (−1 ; +1) |

  `10-waypoint-enregistre` :

  | ligne | trait | icône / disque | drapeau | pastille | titre | sous-titre | œil | ⋮ |
  |---|---|---|---|---|---|---|---|---|
  | ACTIVE LOG #3 | 684-685 (+1/0 ; 0) | 721-764 (+1 ; +1) |  |  | 714-737 (+1 ; +1) | 757-775 (−1 ; −1) | 728-757 (+1 ; +1) | 727-758 (+1 ; +1) |
  | ACTIVE LOG #2 | 798-799 (0 ; 0) | 835-878 (−1 ; +1) |  |  | 828-851 (−1 ; +1) | 871-891 (−1 ; −1) | 842-871 (+1 ; +1) | 841-872 (+1 ; +1) |
  | 001 | 912-913 (0 ; 0) | 939-1002 (−1 ; −1) | 956-984 (−1 ; −1) |  | 942-965 (−1 ; +1) | 984-1001 (−4 ; −2) | 956-985 (+1 ; +1) | 955-986 (+1 ; +1) |
  | Waypoint 1 | 1026-1027 (0 ; 0) | 1053-1116 (−1 ; −1) | 1070-1099 (−1 ; −1) |  | 1056-1085 (−1 ; −1) | 1098-1116 (−4 ; −2) | 1070-1099 (+1 ; +1) | 1069-1100 (+1 ; +1) |
  | Séracs | 1140-1141 (0/−2 ; 0) | 1167-1230 (−1 ; −1) | 1184-1213 (−1 ; −1) | 1166-1191 (−2 ; 0) | 1169-1193 (−1 ; −1) | 1212-1229 (−4 ; −4) | 1184-1213 (+1 ; +1) | 1183-1214 (+1 ; +1) |
  | Aiguille du Midi | 1254-1255 (−2 ; 0) | 1281-1344 (−1 ; −1) | 1298-1327 (−1 ; −1) | 1280-1305 (−2 ; 0) | 1283-1313 (−1 ; −1) | 1326-1343 (−4 ; −4) | 1298-1327 (−1 ; +1) | 1297-1328 (−1 ; +1) |
  | Abri Simond | 1368-1369 (−2 ; 0) | 1395-1458 (−1 ; −1) | 1412-1441 (−3 ; −1) |  | 1397-1421 (−1 ; −1) | 1440-1457 (−4 ; −4) | 1412-1441 (−1 ; +1) | 1411-1442 (−1 ; +1) |

  `09-bibliotheque-A-replie` (le bouton « + » cache le ⋮ de 001 ; la ligne de Séracs n'y montre que son trait,
  1764-1765, immobile) :

  | ligne | trait | icône / disque | drapeau | pastille | titre | sous-titre | œil | ⋮ |
  |---|---|---|---|---|---|---|---|---|
  | ACTIVE LOG #3 | 1422-1423 (+2 ; 0) | 1459-1502 (+1 ; +1) |  |  | 1452-1475 (+1 ; +1) | 1495-1513 (−1 ; −1) | 1466-1495 (+3 ; +1) | 1465-1496 (+3 ; +1) |
  | ACTIVE LOG #2 | 1536-1537 (+2/0 ; 0) | 1573-1616 (+1 ; +1) |  |  | 1566-1589 (+1 ; +1) | 1609-1629 (−1 ; −1) | 1580-1609 (+3 ; +1) | 1579-1610 (+3 ; +1) |
  | 001 | 1650-1651 (0 ; 0) | 1677-1740 (+1 ; −1) | 1694-1722 (+1 ; −1) |  | 1680-1703 (+1 ; +1) | 1722-1739 (−2 ; −2) | 1694-1723 (+1 ; +1) | 1693-1724 (+1 ; +1) |

  `09-bibliotheque-A`, `-B`, `-dossier` et `-sombre` (le bouton « Nouveau » cache l'œil et le ⋮ dans `-A`, `-dossier`
  et `-sombre`, pas dans `-B` ; la ligne d'ACTIVE LOG #2 n'y montre que son trait, 1764-1765, immobile ; dans
  `-sombre`, le titre et le sous-titre, clairs, finissent une rangée plus haut, 1702 et 1740, avec les mêmes
  déplacements, et le halo gris de l'icône de la trace ne bouge pas, rangées 1684-1733 dans les trois versions : seul
  le bleu de l'icône descend d'une rangée, 1686-1729 à 1687-1730, et le halo l'entoure maintenant de 3 rangées en haut
  et en bas, au lieu de 2 et 4, comme il est dessiné, centré sur l'icône. C'est un mieux ; ajouté au § 15,
  point 4) :

  | ligne | trait | icône / disque | drapeau | pastille | titre | sous-titre | œil | ⋮ |
  |---|---|---|---|---|---|---|---|---|
  | ACTIVE LOG #3 | 1650-1651 (+1/0 ; 0) | 1687-1730 (+1 ; +1) |  |  | 1680-1703 (+1 ; +1) | 1723-1741 (−1 ; −1) | 1694-1723 (+1 ; +1) | 1693-1724 (+1 ; +1) |

  `09-bibliotheque-actuel` et `-C` : seuls le trait d'ACTIVE LOG #3 (1746-1747 : +1/0 depuis le b287b80, immobile
  depuis le 6fb5d96) et le haut de son titre (1776-1779, +1/0 depuis les deux versions) sont au-dessus du pied.
  `09-bibliotheque-A-creer` et `-dossier-creer` ne changent pas : la feuille « Créer » cache ces lignes.

**2. Vert de la batterie.** Phrase du § 13, point 15, corrigée : à 3 près de #27C44F sur chaque canal, il reste 0 à 49
pixels de bord, comme les 20 des captures. Recompté sur les 53 PNG de cette version qui montrent une batterie : 49 dans
`01-fiche-C`, 45 dans `01-fiche-sombre`, 43 dans `01-fiche-A`, `04-cone-A-choisi`, `04-origine-A`, `04-origine-B` et
`05-partage-B`, 37 dans `01-fiche-B`, 27 dans `01-fiche-A-sans-photo`, 20 dans `01-fiche-actuel` et
`05-partage-actuel` (captures), 4 dans les trois `06-groupe`, 1 dans 22 images, 0 dans 17. Ce sont des bords
anticrénelés : la couleur est juste.

**3. Écart des séparateurs.** Phrase du § 13, point 14, corrigée : « de 114 à 115,3 px », au centre pondéré de chaque
trait ; aucun écart de 116 px. Le contre-essai proposait « 115,2 » ; au raccord je mesure 115,23 px dans `-sombre` et
115,27 px dans les listes claires (115,3 à un chiffre après la virgule), d'où « 115,3 ». Les traits n'ont pas bougé
dans cette version (point 1 : seules les parties des lignes bougent), et je retrouve les mêmes valeurs : 114,2 à
114,4 px entre deux traits de la capture, 114,0 px entre deux traits dessinés. Une liste n'a jamais plus de 6 écarts entre
traits dessinés, et 57,14 dp posés sur des dp entiers ne donnent un pas de 58 dp qu'une fois sur 7 : il n'en tombe
aucun dans ces images.

**4. Barre de Terrarium.** Refaite : le prolongement n'est plus un aplat, c'est le remplissage de la capture lui-même.
Celui-ci s'arrête à x 209 px de la capture (79,6 dp, ses 3 %) ; ses colonnes pleines, x 204 à 209 px, sont recopiées
juste après lui (à partir de 79 dp, où le moteur pose la boîte) et coupées à 80,91 dp par un `clip-path`. La bande ne
couvre que les 9 rangées de la barre et lit les mêmes rangées de la capture que la ligne recopiée, à la même phase :
ses rangées de bord sont celles du remplissage. Valeurs de R, rangée du haut (1384 de `-actuel`, 1538 de `-A`, 1398 de
`-B`) : 210 et 211 sous le prolongement (x 159-160), 211 et 210 sous le remplissage de la capture (x 156-157) ; rangée
du bas (1392, 1546, 1406) : 193 et 193, contre 194 et 192. La colonne du bout, x 161, couverte à 77 %, vaut 215 en
haut et 200 en bas. Le bout reste à 161,8 px (fin pondérée par la couverture : 161,77). Depuis le b287b80, seules
changent les 9 rangées de la barre aux colonnes x 158 à 161 (36 px par image) ; depuis le 6fb5d96, les colonnes x 156
à 161 (54 px) : x 156 et 157 redeviennent celles de la capture.

**5. Crédit de la forêt.** Nouveau `README.md` dans `docs/previews/p41-waypoints/` (le dossier n'en avait pas) : ce
que contient le dossier, la source des deux photos d'aujourd'hui (CC0), et le crédit de la forêt pour les versions qui
la contiennent : fichiers `assets/foret-*` des commits `f108181`, `cdcb11e` et `b287b80`, image `img/07-qualite.png`
des commits `cdcb11e`, `b287b80` et `7e2dbc8` ; fichiers retirés par `7e2dbc8`, image remplacée par `6fb5d96`, le
2026-12-09. (Versions corrigées au § 15, point 2 : la première version donnait `f108181`, `cdcb11e` et `b287b80` pour
les fichiers comme pour l'image.) Le crédit donne :
- la photo : n° 1640 de magdeleine.co. « Forest road » n'est que le nom de son fichier dans le paquet
  (`forest_road_by_<auteur>.jpg`) ; la page est titrée « Free Stock Photo by <auteur> n.1640 - Magdeleine » (corrigé au
  § 15, point 3 : la première version donnait « Forest road » pour titre et disait que la page n'avait pas été lue) ;
- l'auteur et la source, par un lien : l'adresse de la page de la photo contient le nom de son auteur, et la règle 8 du
  plan (aucun nom de personne dans le dépôt public) interdit de l'écrire, même dans une adresse. Le crédit renvoie donc
  au fichier `copyright` que publie Ubuntu pour le paquet source `budgie-wallpapers` 24.04, d'où vient
  `budgie-wallpapers-kinetic`,
  `https://changelogs.ubuntu.com/changelogs/pool/universe/b/budgie-wallpapers/budgie-wallpapers_24.04/copyright`
  (adresse sans nom ; relu le 2026-12-09), dont les lignes 1264 à 1267 donnent le fichier, l'auteur (`Copyright:`),
  l'adresse de la page (`Comment:`) et la licence que dit le paquet. La CC BY 4.0 admet ce renvoi (§ 3(a)(2) : un lien
  vers une ressource qui porte les informations demandées) ;
- la licence, CC BY 4.0, avec son lien `https://creativecommons.org/licenses/by/4.0/` ; le README dit aussi que le
  paquet la donne à tort sous CC0 ;
- les modifications : réduite à 640 × 426 px (`foret-vue.jpg`), un détail recadré de 488 × 289 px
  (`foret-detail.jpg`), réduite à 400 × 266 px et recompressée en WebP, 9 468 octets (`foret-groupe.webp`), les trois
  posées dans `07-qualite.png` (ces trois fichiers sont les mêmes dans les trois versions qui les ont ; ils sont entrés
  au `f108181`, dont l'image `07-qualite.png` est encore celle du `0d504c5`, sans la forêt ; aucune version d'avant ne
  montre cette photo).

La page de la photo n'a pas pu être ouverte depuis cette session : son site est hors du réseau permis à la session (la
demande a échoué, je n'ai pas élargi l'accès). Ce que le README en dit (badge « CC BY », qui renvoie à
creativecommons.org/licenses/by/4.0) vient du contre-essai du b287b80, et son titre, du contre-essai du 8e6f98f, qui
l'a ouverte depuis le poste (§ 15, point 3). Si l'utilisateur veut l'adresse de la page ou le nom de l'auteur écrits
dans le dépôt, c'est une exception à la règle 8, à décider par lui.

Vérifications :
- `index.html` charge les 70 écrans sans erreur, chacun une fois ;
- 13 PNG changent : les trois `08-sauvegarde`, `09-bibliotheque-A`, `-A-fin`, `-A-replie`, `-B`, `-C`, `-actuel`,
  `-dossier`, `-ligne` et `-sombre`, et `10-waypoint-enregistre`, chacun seulement dans la barre (point 4) ou dans
  ses lignes dessinées (point 1) ; enregistrés en RGB, 822 × 1828, sans métadonnée. Les 57 autres sont identiques au
  pixel près (deux d'entre eux, `07-qualite` et `12-zone-actuel`, étaient sortis incomplets d'un premier rendu, images
  pas encore décodées ; rendus de nouveau, ils sont identiques) ;
- traits : les 57 traits de 3 px ou plus aux couleurs des séparateurs sont les mêmes qu'avant sur les 70 images, et le
  second script trouve les mêmes 145 traits d'une autre épaisseur que 1 dp dans les 13 images changées, avant et
  après ; changé depuis le 6fb5d96 : 54 px par image `08` (x 156 à 161 des 9 rangées de la barre) ; dans les `09` et
  le `10`, seulement des rangées des lignes dessinées, entre x 58 et 755 ;
- aucun nom de personne, aucune adresse, aucun chemin du poste dans les fichiers changés ; rien n'a changé hors de
  `docs/previews/p41-waypoints/` ; `.conception-privee` est toujours à la racine.

## 15. Les 4 points du contre-essai du 8e6f98f

Le contre-essai trouve les images justes ; ses 4 points sont dans le texte. Cette version ne change que `rapport.md` et
`README.md` : les 70 PNG et les scripts sont ceux du 8e6f98f.

**1. Déplacements des traits depuis le b287b80.** Le contre-essai a raison. Remesurés à x = 30 px sur les PNG des
trois versions, en comptant les rangées de la couleur d'un trait à 3 près sur chaque canal (#D9DDE0 des traits
dessinés, #2D4047 dans `-sombre`, #D7DDDD de la rangée de la capture qui touchait le trait d'ACTIVE LOG #3) :
- Séracs : 1140-1143 à 1140-1141 dans `10-waypoint-enregistre`, 1260-1263 à 1260-1261 dans `09-bibliotheque-A-fin` et
  `-ligne`, soit « 0/−2 » ;
- ACTIVE LOG #2 de `09-bibliotheque-A-replie` : 1534-1537 à 1536-1537, soit « +2/0 » ;
- ACTIVE LOG #3 : 683-685 à 684-685 dans `10-waypoint-enregistre`, 1649-1651 à 1650-1651 dans `09-bibliotheque-A`,
  `-B`, `-dossier` et `-sombre`, 1745-1747 à 1746-1747 dans `-actuel` et `-C`, soit « +1/0 » dans ces sept images ;
- les autres traits sont ceux que donnaient les tableaux : Aiguille du Midi et Abri Simond −2 dans `-A-fin`, `-ligne`
  et `10-waypoint-enregistre`, ACTIVE LOG #3 de `-A-replie` +2, les autres 0 ; aucun ne bouge depuis le 6fb5d96.

Cause : le script des tableaux reconnaissait un trait à ses rangées à 2 près de #D9DDE0 (de #2D4047 dans `-sombre`) et
n'en comptait pas plus de trois. Il manquait la quatrième rangée des traits doublés (Séracs, ACTIVE LOG #2 de
`-A-replie`) et la rangée #D7DDDD du haut d'ACTIVE LOG #3, qu'il ne voyait que dans `-sombre`, où cette rangée a la
couleur du trait dessiné. Le § 13 (point 14) donnait déjà ces traits justes. Corrigés au § 14 : les cinq cases des
tableaux (Séracs dans deux tableaux, ACTIVE LOG #2 de `-A-replie`, ACTIVE LOG #3 dans deux tableaux), le texte de
`-actuel` et `-C` (« +1/0 depuis le b287b80 » au lieu de « immobile »), et la liste des traits qui ont bougé, récrite
avec ces rangées.

**2. Versions qui montrent la forêt.** Le contre-essai a raison ; vérifié sur les blobs de git et sur les images :
- `img/07-qualite.png` : même blob `049d3eadee` dans le `0d504c5` et le `f108181` (fusée et herbe de scikit-image, sans
  la forêt) ; `12ab117efe` dans le `cdcb11e`, `0f23684f34` dans le `b287b80` et le `7e2dbc8`, avec la forêt ;
  `5beced8eca` depuis le `6fb5d96`, avec la plantation de thé ;
- `assets/foret-vue.jpg`, `foret-detail.jpg` et `foret-groupe.webp` : ajoutés par le `f108181`, les mêmes dans le
  `cdcb11e` et le `b287b80`, retirés par le `7e2dbc8`.

Corrigés : `README.md` (« les fichiers `assets/foret-*` des commits `f108181`, `cdcb11e` et `b287b80`, et l'image
`img/07-qualite.png` des commits `cdcb11e`, `b287b80` et `7e2dbc8` ; fichiers retirés par `7e2dbc8`, image remplacée
par `6fb5d96` », avec les dates), le § 13 (point 1 : le 7e2dbc8 retire les fichiers, le 6fb5d96 refait l'image) et le
§ 14 (point 5).

**3. Titre de la photo.** Je ne peux toujours pas ouvrir la page depuis cette session (son site est hors du réseau
permis) : je reprends ce qu'en dit le contre-essai, qui l'a ouverte depuis le poste, à l'adresse de la ligne
`Comment:` du fichier `copyright`. La page est titrée « Free Stock Photo by <auteur> n.1640 - Magdeleine » (nom de
l'auteur masqué ici), sans titre « Forest road » ; sa licence est CC BY 4.0, et la mention « CC BY-ND » de la page est
celle d'une vignette voisine. Corrigés : `README.md` nomme la photo « n° 1640 du site magdeleine.co », donne ce titre
de page sans le nom de l'auteur, ne donne « Forest road » que comme nom de son fichier dans le paquet
(`forest_road_by_<auteur>.jpg`) et dit la vignette voisine ; le § 14 (point 5) ne dit plus que le titre de la page n'a
pas été lu.

**4. Halo de l'icône de la trace dans `-sombre`.** Vérifié : le halo d'ACTIVE LOG #3 couvre les rangées 1684-1733
dans les trois versions ; le bleu de l'icône passe de 1686-1729 à 1687-1730 ; le halo l'entoure donc de 3 rangées en
haut et en bas, au lieu de 2 et 4. Il est maintenant centré sur l'icône, comme il est dessiné (une boîte de 29 dp
autour de celle de 26 dp de l'icône). C'est un mieux, écrit au § 14 avec les autres changements de `-sombre`.

Vérifications :
- seuls `rapport.md` et `README.md` changent depuis le 8e6f98f ;
- les rangées des traits du § 14 sont celles de la mesure du point 1, dans les trois versions ;
- aucun nom de personne, aucune adresse de la page de la photo, aucun chemin du poste dans les deux fichiers : le nom
  de l'auteur et l'adresse de sa page, lus dans le fichier `copyright`, n'y figurent pas (recherche faite sans les
  écrire) ; `.conception-privee` est toujours à la racine.

## 16. Les choix du 9 décembre

Message de la session maître du 9 décembre : les réponses de l'utilisateur à Q1 à Q16, deux notes à dessiner (Q4 et
Q5), et la règle 11 du plan (aucune image nouvelle ne montre le SCAN 25 de l'IGN). Commits `e26915a` (aperçus, captures
retirées) et suivant (spécifications, questions, ce rapport).

### Les réponses et ce qu'elles changent

| Question | Réponse | Ce qui change |
|---|---|---|
| Q1 | « a, bande de vignettes » | rien à redessiner ; B et C marquées « non retenue » |
| Q2 | « b, appareil du téléphone » | `02-ajout` : « Prendre une photo · Appareil photo du téléphone, puis la direction » ; nouvel écran `02-direction` ; `02-viseur*` et `02-ajout-C` non retenus ; spécification § 5 réécrite |
| Q3 | « b, l’original, 3 à 12 Mo » | l'original reste dans la galerie ; les photos qui sortent de ToolMap sont les originaux : KMZ de 10,8 Mo au lieu de 1,5 (`05-partage-A`, `05-exporter`) ; `07-qualite` parle de la copie de ToolMap et donne les originaux |
| Q4 | « pas de choix — Prise avec l'app photo du téléphone, donc dossier dans la gallerie » | album « ToolMap » (`DCIM/ToolMap`) ; visionneuse : « Dans la galerie · Album ToolMap · 4000 × 3000 · 3,6 Mo », ⋮ « Ouvrir dans la galerie » et « Retirer du waypoint » ; la note dessinée en section 14 ; reste **Q17** |
| Q5 | « a, pastille, cônes au toucher — Les côtes apparaise à un certain zoom, 17 » | `04-cone-17-office` et `04-cone-17-toucher` ; **Q18** |
| Q6 à Q16 | Q6 « a, lieu de prise de vue » ; Q7 « a, feuille à quatre lignes » ; Q8 « a, fichier KMZ avec les photos » ; Q9 « a, petite photo dans le point » ; Q10 « a, 10 par membre » ; Q11 « a, ligne « Photos » à part » ; Q12 « a, oui, avec leur position » ; Q13 « a, bouton « Nouveau » + feuille » ; Q14 « a, position, sinon centre » ; Q15 « a, deux entrées » ; Q16 « a, pétrole, comme le reste » | variantes A marquées « choisie », les autres « non retenue », pâlies dans `index.html` et rangées en fin de section ; spécifications au même pas |

Réponses citées mot pour mot depuis le contre-essai (§ 17, point 7) ; ce tableau les résumait d'abord.

Q2 B disait « pas de direction (elle ne pourrait être lue qu'au retour dans ToolMap, une fois le téléphone baissé : elle
serait fausse) ». Avec ce choix, la direction se donne au retour par un geste voulu, jamais notée d'office : on vise de
nouveau ce que montre la photo, quelques secondes après, au même endroit, ou on tourne le cône d'un doigt ; ✕ garde la
photo sans direction. C'est l'écran `02-direction`, un outil sur la carte construit comme « Enregistrer une zone ». Cet
écran n'était pas dans le texte de Q2 B : il est posé depuis en question, Q20 (§ 17, point 4).

Deux contraintes d'Android trouvées en écrivant le § 5 de la spécification : ToolMap déclare déjà la permission
`CAMERA` (QR codes), et Android refuse alors `ACTION_IMAGE_CAPTURE` tant qu'elle n'est pas accordée : ToolMap doit la
demander d'abord ; et sur Android 8 et 9, écrire dans la galerie demande `WRITE_EXTERNAL_STORAGE`.

### La note de Q4 dessinée (section 14 de `index.html`)

| Ce que demande la note | Image |
|---|---|
| Où la photo est rangée | `14-galerie.png` : schéma de la galerie (elle change d'un téléphone à l'autre), l'album « ToolMap » et ses 3 photos, le panneau resté dans « Appareil photo », le fichier `ToolMap_20261208_104212.jpg` (4000 × 3000 · 3,6 Mo) ; `03-visionneuse.png` dit où est l'original |
| Ce que ToolMap garde | Q17 : copie de 2048 px (A, recommandée), rien (B), copie entière (C) ; `07-qualite.png` montre la copie |
| Si elle est effacée de la galerie | `14-galerie-effacee-A.png` (la copie prend le relais) ; `14-galerie-effacee-B.png` (« Effacée », le cône disparaît) |
| La sauvegarde (Q11) | `08-sauvegarde-A.png` : les copies, 2,0 Mo ; `14-sauvegarde-originaux.png` : les originaux, 14,4 Mo, 21,8 Mo en tout |
| La question qui resterait | Q17, en tête de `questions.md` |

### La note de Q5 dessinée (section 4)

La capture `waypoint-sur-la-carte.jpg` est au zoom 17 de l'application (1:10 527 ; le zoom affiché est celui des tuiles
de 256 px, `fr.toolmap.core.geo.ZoomMapping`, et MapLibre compte autrement : la couche des cônes prendra
`minZoom(mapping.toCameraZoom(17.0))`). Les deux images sont donc à ce zoom : `04-cone-17-office.png` (tous les cônes
dessinés d'office, A, recommandée) et `04-cone-17-toucher.png` (« Séracs » touché, ses cônes seulement, B). Au-dessous
du zoom 17, les deux lectures donnent la même carte, la pastille seule : il faudrait une capture au zoom 16 pour la
dessiner (demandée plus bas). Q18, en tête de `questions.md`, pose le choix. Corrigé au § 17 (points 1 et 5) et au § 18
(point 1) : le seuil est `LayerZoom.cameraRange(17, null, mapping).minZoom`, avec le mapping de la carte, et les lettres
de Q18 sont inversées (A : au toucher, recommandée).

### Les captures du SCAN 25

Retirées de la branche (`git rm`, commit `e26915a`) : 15 captures de `docs/previews/p41-captures/`, trouvées en regardant
les 92 captures une à une et en lisant leur légende dans le `README.md` de ce dossier :

`cartes-et-calques-rando-hiver.jpg`, `conditions-snowbase.jpg`, `conditions-zoom-altitude-et-ou.jpg`,
`conditions-zoom-altitude-sombre.jpg`, `croquis-forme-zone.jpg`, `dialogue-zoom-du-calque.jpg`, `fiche-ign-pentes.jpg`,
`rando-hiver-z10-chamonix-zermatt.jpg`, `rando-hiver-z11-chamonix.jpg`, `rando-hiver-z14.jpg`,
`rando-hiver-z14-reference.jpg`, `rando-hiver-z14-sans-ign-pentes.jpg`, `rando-hiver-z14-ign-pentes-100.jpg`,
`rando-hiver-z14-sans-snowbase.jpg`, `rando-hiver-z14-mode-nuit.jpg`.

- Le message en comptait seize. Deux autres sont au bord et restent : `rando-hiver-z14-snowbase-toutes-altitudes.jpg`
  (SnowBase Map à toutes les altitudes : la vallée est dessinée par SnowBase, IGN Pentes et les traces par-dessus, pas
  de SCAN 25) et `cartes-et-calques-rando-hiver-modifie.jpg` (la liste de « Rando Hiver (modifié) » n'a pas le SCAN 25 :
  IGN Pentes, Traces_ski_yeti_api, Pistes Layer, SnowBase Map, OpenStreetMap ; la carte au-dessus est OpenStreetMap).
  Si la seizième est une autre capture, son nom suffit : je la retire.
- Le `README.md` de `p41-captures` (le vôtre) décrit encore les 15 : je n'y ai pas touché.
- Aucun aperçu de `p41-waypoints` ne se servait de ces captures (aucun script ne les nomme) : rien à refaire. Les
  aperçus sont dessinés sur des captures d'OpenStreetMap (`waypoint-sur-la-carte.jpg`, `enregistrer-une-zone.jpg`…) ;
  `README.md` et l'introduction de `index.html` donnent le crédit d'OpenStreetMap (© les contributeurs
  d'OpenStreetMap, ODbL).
- Pas de carte nouvelle : `tile.openstreetmap.org` est refusé par le réseau de cette session (le mandataire répond 403) ;
  je n'ai pas cherché à le contourner.

### Captures demandées sur l'émulateur

1. « Aiguille du Midi » au **zoom 16**, centrée comme `waypoint-sur-la-carte.jpg` (45.87754, 6.88596), sur
   OpenStreetMap, sans fiche ouverte : pour dessiner la carte au-dessous du zoom 17, la même dans les deux lectures de
   Q18 (pastilles seules).
2. Facultatif : la même carte au zoom 18, si l'on veut voir les cônes de près avant de trancher Q18.

### Images

- Nouvelles (7) : `02-direction`, `04-cone-17-office`, `04-cone-17-toucher`, `14-galerie`, `14-galerie-effacee-A`,
  `14-galerie-effacee-B`, `14-sauvegarde-originaux`.
- Changées (6) : `02-ajout`, `03-visionneuse`, `03-visionneuse-menu`, `05-partage-A`, `05-exporter`, `07-qualite`.
- Les 64 autres, rendues de nouveau, sont identiques au pixel près aux PNG d'avant (comparaison des 77 rendus).
- Mesures de `02-direction` : bandeau de 56 dp aux coins de 18 dp, pris sur `enregistrer-une-zone.jpg` (bord supérieur à
  y 584, bas à 640 ; ? et ✕ copiés de la capture) ; + et − : disques de 43,4 dp centrés en x 377,14, y 743,62 et 795,9
  sur `waypoint-sur-la-carte.jpg`, à 52,28 dp l'un de l'autre, posés 12,24 dp au-dessus de la feuille comme sur la
  capture de la zone (le disque du − finit à y 571,76, la feuille commence à y 584) ; feuille à y 600, bouton à y 850,29
  comme celui de la zone ; le cône à 240° part du lieu de la prise de vue (45.87942, 6.88951).
- Les cadres et étiquettes orange (`14-galerie`, `14-galerie-effacee-A`, `14-galerie-effacee-B`, `04-cone-17-office`)
  montrent ce qui change ou disent ce qu'est l'image : ils ne sont pas dans l'application.

### Spécifications

- `docs/specs/waypoint-photos.md` : statut et choix ; § 1 (permission `CAMERA` et `ACTION_IMAGE_CAPTURE`) ; § 2 ; § 3,
  modèle (`galleryUri`, `galleryName`, `galleryOwned`, `file` selon Q17, `copyBytes`, `AIMED`, `AIMED_ROUGH`,
  `SET_BY_HAND`, `FROM_EXIF`, angle de champ tiré de la focale équivalente, `PHONE_CAMERA`) ; § 4 réécrit (l'original
  dans la galerie et les permissions ; ce que ToolMap garde, Q17 ; la direction écrite dans l'EXIF des originaux créés
  par ToolMap ; l'original qui quitte la galerie) ; § 5 réécrit (appareil photo du téléphone, « Direction de la
  photo ») ; § 6 (droit de relire une photo de la galerie) ; § 7 (visionneuse, ⋮, « Retirer du waypoint ») ; § 8 (zoom
  17, Q18) ; § 9 (originaux, 10,8 Mo, variantes non retenues) ; § 10 ; § 11 (sauvegarde selon Q17, restauration) ;
  §§ 12 à 14.
- `docs/specs/library-create-purge.md` : statut ; Q13 à Q16 A « choisie », les autres « non retenue ».

### Vérifications

- `index.html` : 77 écrans, chacun une fois, aucune erreur de page (script de contrôle de l'index).
- Les 77 écrans rendus à 2 px par dp ; 64 identiques aux PNG d'avant, 6 changés, 7 nouveaux, chacun regardé.
- Rien de privé dans les fichiers changés : ni adresse électronique, ni nom de personne, ni chemin du poste (recherche
  sur le diff) ; la galerie du schéma a des noms génériques.
- `.conception-privee` est toujours à la racine ; seuls changent `docs/previews/p41-waypoints/`, les deux
  spécifications et, par le `git rm`, les 15 captures ; ni code, ni `version.properties`, ni journal, plan ou décisions.

## 17. Le contre-essai du 7ab9381 (choix du 9 décembre)

Message de la session maître du 9 décembre (8e message) : onze points, une question à poser (Q17 bis) et la page de
choix. Commits 803d286 (spécifications, aperçus, `index.html`), 24874f3 (questions) et suivant (ce rapport).

### Les points et ce que j'en ai fait

1. **Q18 : sa variante d'office, c'est Q5 B.** Dit dans la question et dans la légende : `04-cone-17-office` ne diffère
   de `04-cone-B` que par les deux pastilles et l'étiquette orange. Recommandation changée : les cônes au toucher, la
   lettre de la réponse (« cônes au toucher »), avec le zoom 17 en plus. Les lettres sont inversées pour garder la
   recommandée en premier (A : au toucher, `04-cone-17-toucher` ; B : d'office), et la question le dit.
2. **Q17.** A dit qu'elle reprend la taille de Q3 A, non choisie (« b, l’original, 3 à 12 Mo »), qu'elle ne remplace pas
   l'original, et que la sauvegarde de ToolMap ne contient alors que ces copies. B dit ce que ToolMap montre après une
   réinstallation, sans `READ_MEDIA_IMAGES` ni copie : sa sauvegarde, restaurée avec la ligne « Photos », lui rend les
   originaux ; sinon chaque vignette dit « Dans la galerie », sans la photo, le cône reste, et la visionneuse propose
   « Ouvrir dans la galerie » et « Choisir de nouveau dans la galerie… » (spécification § 4.1 et § 11).
   `08-sauvegarde-actuel` est dans les images de Q17 : l'état d'aujourd'hui.
3. **Ce que ToolMap écrit dans la galerie : Q19.** Trois écritures, (1) la direction et le lieu dans l'original, (2) les
   images d'un KMZ importé, (3) les originaux d'une restauration (avec Q17 B). A, recommandée comme le proposait la
   session maître : rien d'autre que la photo prise ; la direction et le lieu ne sont écrits que dans les copies que
   ToolMap partage (Q12 A). B : (2) et (3) dans l'album ; C : B et (1). Les trois se choisissent aussi une à une. Images
   nouvelles `15-ecrit-A`, `15-ecrit-B` et `15-ecrit-C` (l'album « ToolMap » ouvert et les détails de la photo 1) ;
   aujourd'hui : `14-galerie-actuel`. Spécification : § 4.4 (nouveau), § 3 (`galleryOwned`, `file`), § 9, § 9.1 et § 11.
4. **L'écran « Direction de la photo » : Q20.** A, recommandée : l'écran après chaque photo (`02-direction`) ; B : la
   lettre de Q2 B, pas d'écran, la photo revient sans direction ni cône (`02-retour-B`, nouvelle), sa direction réglée
   plus tard par ⋮ ▸ « Régler la direction » (`03-visionneuse-menu`). Aujourd'hui : `01-fiche-actuel` (un waypoint n'a
   pas de photo). Ce qui justifie A : l'écran ne note pas la direction d'office (il suit la boussole dès qu'il s'ouvre,
   « Garder la direction » la note), on vise exprès, la vue encore sous les yeux ; sans lui, une photo de l'appareil
   photo du téléphone n'a presque jamais de cône tant qu'on ne la règle pas à la main. Spécification § 5.
5. **Seuil du zoom 17.** La couche des cônes prend `LayerZoom.cameraRange(17, null, mapping).minZoom`, avec le mapping
   de la carte (formule complétée au § 18, point 1), c'est-à-dire `mapping.toCameraZoom(16.5)`, la règle des plages de
   zoom des calques (ADR-123) : la carte dit 17 dès le zoom affiché 16,5 (`LayerZoom.shownZoom` arrondit), et
   `toCameraZoom(17.0)` laissait un demi-zoom, de 1:19 444 à 1:13 749, où elle disait 17 sans aucun cône. Échelles
   tirées de `ScaleBar.denominator` à la latitude des captures et à la densité de l'émulateur (2,625) : 1:19 444 au zoom
   affiché 16,5, 1:13 749 à 17,0, 1:9 722 à 17,5. Spécification § 8 et § 13 (test, avec `ZoomMapping.STANDARD` et avec
   `ZoomMapping.forScreen(2.625, 1.0)` : un cône au zoom affiché 16,5, aucun à 16,49) ; Q18 et la section 4
   d'`index.html` disent « de 1:19 444 à 1:9 722 ».
6. **`02-direction` recentré.** La spécification veut la carte centrée sur le lieu de la prise de vue. Recentrer sur
   celui de la photo 1 (45.87942, 6.88951) demandait de la carte au-delà du bord droit de la capture, et les tuiles
   d'OpenStreetMap sont fermées à cette session (§ 10). L'aperçu montre donc une photo 4 prise au centre de la carte des
   captures (45.87754, 6.88596, 3760 m, à 168 m de la gare), vers le sommet, 45° NE : la boîte des coordonnées dit bien
   le lieu de la prise de vue, le pointillé va au waypoint, le petit rond marque le lieu. « Au zoom où elle était » :
   l'écran garde ce zoom si la carte y dit 17 ou plus, sinon il passe au zoom 17, et il dessine le cône de la photo à
   tout zoom (c'est l'outil, pas la couche des cônes) ; écrit au § 5 de la spécification et dans la légende. Si
   `02-direction` doit montrer la photo 1, une capture suffit (demandée plus bas).
7. **Réponses mot pour mot.** Citées telles que transmises (lettre, tiret, apostrophes) sous chaque question de
   `questions.md`, dans le statut des deux spécifications et au tableau du § 16 ; « l’original » avec son apostrophe.
8. **Citations d'`index.html`.** Section 14 : « pas de choix — Prise avec l'app photo du téléphone, donc dossier dans la
   gallerie » ; section 4 : « a, pastille, cônes au toucher — Les côtes apparaise à un certain zoom, 17 », et ma lecture
   à part.
9. **Marques dans `questions.md`.** Chaque variante de Q1 à Q16 est marquée « choisie » ou « non retenue » (43
   marques) ; « (recommandée) » reste où il était ; notes datées : Q3 (colonne « Copie de ToolMap » ; la taille de A
   revient en Q17 A), Q4 (A contredit la réponse ; B non retenue telle qu'écrite), Q8 (le KMZ passe de 1,5 à 10,8 Mo),
   Q12 (« Enregistrer dans la galerie » retiré ; ce que l'appareil photo du téléphone écrit dans l'EXIF). Les questions
   elles-mêmes ne sont pas réécrites.
10. **Ce rapport.** En-tête (huit versions), § 1 (84 PNG, 15 sections, 21 questions), § 4 (la photo 4), § 5, § 7 (ce qui
    reste à vérifier et à dessiner), § 8 et § 9 réécrits selon les choix (entrée de la galerie, permissions d'Android 8
    et 9, écran de direction, Q17, seuil de Q18, original parti, Q19), § 11, § 16 (réponses citées, renvois ici) ; ce
    § 17.
11. **Entrée en attente confiée à l'appareil photo.** Écrit au § 14 de la spécification, avec le repli : l'appareil
    photo écrit dans un fichier de ToolMap (`cache/camera/`, par un `FileProvider`), que ToolMap verse ensuite dans la
    galerie (`IS_PENDING` à 1 le temps de la copie, puis à 0). À essayer sur l'émulateur au moment du code, comme vous
    l'avez prévu.

**Q17 bis.** Le « Dites-le s'il faut… » de Q17 décidait à la place de l'utilisateur : c'est maintenant une question. A,
recommandée : l'album « ToolMap » (`DCIM/ToolMap`, `14-galerie`) ; B : le dossier de l'appareil photo (`DCIM/Camera`,
`14-galerie-B`, nouvelle) ; aujourd'hui : `14-galerie-actuel` (nouvelle). Ajouté en l'écrivant : une application de
sauvegarde en ligne peut ne prendre d'office que le dossier de l'appareil photo (Google Photos sauvegarde les autres
dossiers quand on les coche) ; dit dans la question, la légende et la spécification (§ 4.1, § 14), à vérifier sur un
téléphone. Depuis le § 18 (point 5 d), la question présente les deux lectures de la note de Q4 : un dossier à part (A),
ou le dossier de l'appareil photo (B).

**Page de choix** (`index.html`) : Q20 (section 2), Q18 (section 4), Q17 et Q17 bis (section 14), Q19 (section 15,
nouvelle), chacune avec l'état d'aujourd'hui (« Actuel ») et une image par variante, la recommandée en premier ;
l'introduction les nomme. Les images changées que l'utilisateur n'a pas vues le disent dans leur légende (« Changée le 9
décembre ») : `02-ajout`, `03-visionneuse`, `03-visionneuse-menu`, `05-partage-A` et `05-exporter` (le KMZ passe de 1,5
à 10,8 Mo avec les originaux), `07-qualite`, `14-galerie`.

### L'ordre des photos dans les galeries

En dessinant `14-galerie-B`, j'ai vu que les schémas rangeaient les photos dans un ordre qui changeait de l'un à
l'autre. Ils suivent maintenant la galerie d'un téléphone : la plus récente d'abord, et en couverture de l'album.
`14-galerie` change donc (album « ToolMap » : les séracs, photographiés à la descente, puis la vallée et l'arête ; en
couverture, les séracs), et sa légende le dit ; dans `15-ecrit-B` et `15-ecrit-C`, l'image du KMZ, importé avant la
marche, vient en dernier.

### Images

- Nouvelles (7) : `02-retour-B`, `04-carte-actuel`, `14-galerie-actuel`, `14-galerie-B`, `15-ecrit-A`, `15-ecrit-B`,
  `15-ecrit-C`.
- Changées (2) : `02-direction` (la photo 4 au centre, 45° NE), `14-galerie` (l'ordre de la galerie).
- Les 75 autres, rendues de nouveau : 74 identiques au pixel près aux PNG d'avant ; `07-qualite` en diffère de 186
  pixels, au lissage des coins arrondis des deux photos (rendu de Chromium), sans changement voulu : son PNG d'avant est
  gardé.
- `02-direction` : le lieu de la prise de vue est le centre de la carte (205,71 ; 457,14 dp), le waypoint à (277,22 ;
  385,16 dp) : 168 m au 45°, la direction de la photo 4 ; le reste de l'écran (bandeau, feuille, + et −, bouton) n'a pas
  bougé depuis le § 16.
- `04-carte-actuel` : la capture `waypoint-sur-la-carte.jpg` et sa boîte GPS, « Séracs » et « Abri Simond » dessinés
  comme la capture dessine « Aiguille du Midi », sans pastille ni cône.

### Captures demandées sur l'émulateur

1. Facultatif : la carte centrée sur le lieu de la photo 1 (45.87942, 6.88951) au zoom 17, sur OpenStreetMap, sans fiche
   ouverte, si `02-direction` doit montrer la photo 1 plutôt qu'une photo 4.
2. Toujours utiles : celles du § 16 (zoom 16 ; zoom 18, facultatif).

### Vérifications

- `index.html` : 84 écrans, chacun une fois, aucune erreur de page (script de contrôle de l'index).
- Les 84 écrans rendus à 2 px par dp ; les 9 nouveaux ou changés regardés un à un.
- `questions.md` : 43 marques « choisie » ou « non retenue » ; les seize réponses citées comme la session maître les a
  transmises (comparées une à une).
- Rien de privé dans les fichiers changés : ni adresse électronique, ni nom de personne, ni chemin du poste (recherche
  sur le diff) ; la galerie des schémas a des noms génériques.
- `.conception-privee` est toujours à la racine ; mes commits ne changent que `docs/previews/p41-waypoints/` et les deux
  spécifications (ni code, ni `version.properties`, ni journal, plan ou décisions) ; la fusion ci-dessous apporte ce qui
  a changé sur la branche de conception.

### Fusion de la branche de conception

Demandée par la session maître après ce contre-essai : `origin/conception/groupes-hierarchiques` (bb88484) fusionnée
dans cette branche (commit 178eb4e). Elle retire les 65 images aux cartes de la clé `ign_scan_ws` qui restaient au bout
de la branche (design-images, p17, p20, p24, p26, p28, p39-groupes) et remplace les anciennes pages dont les images
intégrées montraient ces cartes (`docs/previews/IMAGES-RETIREES.md`). Seul conflit,
`docs/previews/p41-captures/README.md` (ajouté des deux côtés) : pris tel qu'il est sur la branche de conception. Les
captures communes sont les mêmes fichiers des deux côtés ; les 15 captures du SCAN 25 retirées au § 16 n'y sont pas non
plus ; 7 captures nouvelles arrivent. Rien ne change dans `p41-waypoints/` ni dans les deux spécifications ;
`.conception-privee` reste à la racine, `version.properties` est inchangé.

## 18. Le contre-essai du 803d286, du 24874f3, du 0a94325 et de la fusion

La session maître a contre-essayé les trois commits du § 17 et la fusion de la branche de conception : conformes, les
onze points et les trois questions traités, les réponses mot pour mot vérifiées par script, 84 écrans et 84 PNG, les
comparaisons au pixel justes. Cinq défauts, dont le premier venait de sa propre formule du message précédent.

### Les points et ce que j'en ai fait

1. **Seuil du zoom 17 : le mapping de la carte.** Lu dans le code : la carte prend
   `ZoomMapping.forScreen(density, tileMagnification)` (`map/MapScreen.kt`), qu'elle passe à `StackToStyle.desired` (les
   calques) et, par `MapController`, à `StyleApplier.setCoverage` (la couverture), qui le donnent à
   `LayerZoom.cameraRange` ; sans lui, `cameraRange` prend `ZoomMapping.STANDARD`. La couche des cônes prend donc
   `LayerZoom.cameraRange(17, null, mapping).minZoom` avec ce mapping, soit `mapping.toCameraZoom(16.5)`. Sur
   l'émulateur (densité 2,625, netteté par défaut « Nette, comme AlpineQuest », `TileSharpness.SHARP`), les tuiles de
   256 px sont déclarées en 98 dp (256 / 2,625, arrondi) : décalage log2(512 / 98) ≈ 2,385 ; seuil de la caméra 14,115,
   soit le zoom affiché 16,5. Avec `STANDARD` (décalage 1), le seuil de la caméra serait 15,5, soit le zoom affiché
   15,5 + 2,385 ≈ 17,89 : les cônes ne viendraient que quand la pastille dit déjà 18. Écrit dans la spécification (§ 8 :
   la formule, le mapping, les deux erreurs à éviter ; § 5 : la caméra de « Direction de la photo » à
   `mapping.toCameraZoom(17.0)` ; § 13 : le test avec `ZoomMapping.STANDARD` et avec
   `ZoomMapping.forScreen(2.625, 1.0)`, comme `LayerZoomTest` le fait pour les calques) et dans ce rapport (§ 8, ligne
   P41.14.4 ; § 9, décision 8 ; § 16, note de Q5 ; § 17, point 5).
2. **L'image du KMZ : un autre point.** « Abri Simond » vient d'un GPX, sans photo, dans tous les autres aperçus.
   L'image du KMZ importé avant la marche est maintenant celle du « Refuge du Requin », un point qui n'est dans aucun
   autre aperçu (le même dessin : une cabane sur le glacier, skis plantés). Dans `questions.md` (Q19 : point 2 et B),
   `index.html` (légende de `15-ecrit-B`), `15-ecrit-B` et `15-ecrit-C` (la note à côté de l'image), la spécification
   (§ 4.4) et le § 4 de ce rapport (ligne nouvelle « KMZ importé avant la marche »).
3. **« 45° NE ».** Spécification § 5 : la direction en grand de l'écran est « 45° NE » dans l'aperçu, comme
   `02-direction` (photo 4).
4. **Q17 C.** Pas d'image à part, et la question dit pourquoi : ses écrans sont déjà dessinés. La sauvegarde est celle
   de `14-sauvegarde-originaux` (14,4 Mo pour 4 photos, 21,8 Mo en tout), sa ligne « Photos » disant « 4 photos des
   waypoints » puisqu'elle lit les copies ; tant que l'original est dans la galerie, la visionneuse est
   `03-visionneuse`, comme en A et B ; s'il en part, c'est `14-galerie-effacee-A` avec une copie de 4000 × 3000 au lieu
   de 2048 × 1536 ; après une réinstallation, rien ne manque. Dans `questions.md` (« À regarder » et C) et la légende de
   `14-sauvegarde-originaux`.
5. **Retouches.**
   - a) « Presque jamais » : certaines applications d'appareil photo écrivent `GPSImgDirection`, que ToolMap lit (« Lue
     dans la photo », spécification § 5). Dans `questions.md` (Q19, point 1 ; note de Q12 ; Q20 A : « sauf la rare
     application d'appareil photo qui l'écrit »), la spécification (§ 4.2 ; § 5 : étape 4 et Q20 B, la photo revient
     sans direction, sauf celle de l'appareil photo) et ce rapport (§ 9, décision 2 ; § 17, point 4).
   - b) Galeries et annotations : en Q19 C, la galerie montre le lieu ; les galeries courantes ne montrent pas la
     direction, qui reste dans le fichier (Q19 C, spécification § 4.4, légende de `15-ecrit-C`). Les trois schémas
     `15-ecrit-*` sont redessinés : la carte « Détails » ne montre que ce qu'une galerie montre (la date, le fichier, et
     en C le lieu, dans un cadre orange) ; les explications sont des notes, blanc sur orange comme l'étiquette « Schéma
     de la galerie du téléphone » : « Pas de lieu : l'appareil photo est réglé pour ne pas en noter, et ToolMap n'écrit
     rien dans l'original » (A, B) ; « Cadre orange : le lieu de la prise de vue, écrit par ToolMap dans l'original. Il
     y écrit aussi la direction, 240° SW : les galeries courantes ne la montrent pas » (C) ; à côté de l'image du KMZ
     (B, C), « L'image du « Refuge du Requin », un point d'un KMZ importé avant la marche, mise dans l'album par
     ToolMap ». `15-ecrit-A` change aussi : sa ligne « Aucun lieu · L'appareil photo n'en a pas noté (son réglage) »
     était une explication de la même sorte. Q19 et la section 15 d'`index.html` disent ce que sont les cadres et les
     notes.
   - c) Q20 : l'écran « ne note pas la direction d'office » ; il suit la boussole dès qu'il s'ouvre, et « Garder la
     direction » la note. Même chose dans la spécification (§ 5), la légende de `02-direction` et ce rapport (§ 9,
     décision 2 ; § 16 ; § 17, point 4).
   - d) Q17 bis : la note de Q4, « dossier dans la gallerie », se lit de deux façons, un dossier à part dans la galerie
     (A) ou le dossier où l'appareil photo range ses photos (B), et la question les présente toutes deux. La phrase qui
     rapprochait A de la note est retirée de la question, de la spécification (§ 4.1), de la légende de `14-galerie` et
     du § 17 de ce rapport ; la section 14 d'`index.html`, la légende de `14-galerie-B` et Q4 nomment l'autre lecture. A
     reste recommandée pour ce qu'elle fait : les photos des waypoints d'un coup d'œil, sans les chercher parmi les
     autres.
   - e) Q17 B après une réinstallation : avec Q19 A, la sauvegarde rend les originaux dans le dossier privé de ToolMap
     alors que l'original est encore dans la galerie ; chaque photo prend alors deux fois sa place, comme en C. Dans
     Q17 B, la spécification (§ 4.2 et § 11) et la légende de `14-galerie-effacee-B`.
   - f) `02-direction` : la boîte GPS, reprise de la capture, disait « ↑ 984 m », l'altitude de l'émulateur des
     captures, dans la vallée ; elle dit « ↑ 3760 m », celle du lieu de la prise de vue, où l'on est encore. La boîte
     s'élargit d'un chiffre (7,4 dp), comme l'application la taille à son texte : mesuré sur l'image, le « m » finit à
     133,0 dp au lieu de 125,5, le bord de la boîte à 144,5 dp au lieu de 136,6 ; rien d'autre ne change dans l'image
     (différence limitée à x 86 à 145 dp, y 88 à 120 dp). Le repère de position, au même lieu (dans `alpe-carte.jpg`, un
     petit disque bleu pâle au centre de l'anneau), serait caché sous le petit rond du lieu de la prise de vue : il
     n'est pas dessiné. Dans la légende de `02-direction` et le § 4 de ce rapport.

### Images

- Changées (4) : `02-direction` (la boîte GPS), `15-ecrit-A`, `15-ecrit-B` et `15-ecrit-C` (la carte « Détails » et les
  notes ; différences entre y 244 et 697 dp).
- Toujours 84 écrans et 84 PNG, 15 sections.

### Vérifications

- `index.html` : 84 écrans, chacun une fois, aucune erreur de page (script de contrôle de l'index).
- Les 84 écrans rendus de nouveau à 2 px par dp et comparés au pixel aux PNG de la branche : identiques, les quatre
  changés compris ; ces quatre regardés un à un et comparés à ceux du commit précédent.
- Calculs refaits : round(256 / 2,625) = 98 ; log2(512 / 98) = 2,3853 ; 16,5 − 2,3853 = 14,1147 ;
  15,5 + 2,3853 = 17,8853.
- `questions.md` : 43 marques « choisie » ou « non retenue », comme avant ; les réponses citées n'ont pas changé.
- Hors de ce § 18, plus aucune phrase des fichiers de la conception ne dit que l'appareil photo n'écrit jamais la
  direction, ni « à l'insu », ni « la galerie les montre », ni « au plus près du « dossier dans la gallerie » » ; le nom
  « Abri Simond » n'y désigne plus que le waypoint importé d'un GPX.
- Rien de privé dans les fichiers changés (recherche sur le diff) ; `.conception-privee` est à la racine ; seuls
  `docs/previews/p41-waypoints/` et `docs/specs/waypoint-photos.md` changent.


## 19. Les choix du 12 décembre

Message de la session principale : la 3e page de choix de l'utilisateur, mot pour mot, recopiée aussi dans
`questions.md` (section « Vos réponses du 2026-12-12 ») :

> Photos des waypoints, bibliothèque (A10, A13)\
> 17. ce que ToolMap garde : b, rien que le lien\
> 17 bis. dossier dans la galerie : a, album « ToolMap »\
> 18. cônes à partir du zoom 17 : a, au toucher, dès le zoom 17\
> 19. ce qu’écrit ToolMap dans la galerie : a, rien d’autre que la photo\
> 20. écran « Direction de la photo » : a, l’écran après chaque photo\
> V. images refaites après le 9 décembre : a, oui, c’est bon

Elle notait que 17 b n'est pas ma recommandation (A, une copie réduite) et demandait : la conception mise à jour selon
ces réponses (spécification, `questions.md` avec la section « Vos réponses », rapport), les images que 17 b change
redessinées, toute contradiction ou question qui bloque écrite ici, puis la ligne « Conception prête, choix reçus » (ou
la question qui bloque) à la fin de ce rapport.

### Les réponses et ce qu'elles changent

- **Q17 B, rien que le lien** : ToolMap ne garde aucune copie et lit l'original chaque fois qu'il en a besoin.
  `waypoint-photos.md` en tire les conséquences :
  - § 3 : `galleryOwned` laisse la place à `galleryAccess`, en cinq états : `OWNED` (entrée créée par ToolMap, lue sans
    permission), `GRANTED` (photo choisie dans la galerie, droit gardé), `LOST` (illisible : droit perdu, ou ToolMap
    réinstallé), `GONE` (original parti de la galerie), `NONE` (pas d'original dans la galerie : photo reçue du groupe,
    image d'un KMZ, lien d'une autre galerie) ; `file` ne sert plus qu'aux images sans original lisible ; la ligne
    `copyBytes` disparaît ;
  - § 4.2 : ce qu'il en coûte, dont une limite que la question ne disait pas : le nombre de droits qu'Android garde pour
    les photos choisies dans la galerie (128 jusqu'à Android 10, 512 ensuite ; le sélecteur de photos peut avoir sa
    propre règle, à vérifier) ; au-delà, les plus anciennes passent « Dans la galerie ». La légende du stockage ne
    compte plus que les images gardées par ToolMap ;
  - § 4.3 : une photo effacée de la galerie (`GONE`) : vignette « Effacée », plus de cône, visionneuse avec « Choisir de
    nouveau dans la galerie… » et « Retirer du waypoint » ; partage, KMZ et groupe ne comptent que les photos lisibles
    (« Avec les 2 photos · 7,2 Mo ») ;
  - § 6 et 7 : le droit gardé, rendu quand la photo est retirée (`releasePersistableUriPermission`) ; les trois états
    d'une photo que ToolMap ne lit pas, « Effacée », « Dans la galerie » et « Absente » ;
  - § 11 : la sauvegarde contient les originaux (14,4 Mo pour les 4 photos des aperçus ; « 21,8 Mo » en tout, « Sans les
    cartes hors ligne : 14,5 Mo ») ; le manifeste note la version de la galerie (`MediaStore.getVersion`), qui trie les
    liens à la restauration : lisible, rien ne change ; illisible dans la même galerie (réinstallation), l'original de
    la sauvegarde revient dans le dossier privé si la ligne « Photos » était cochée (la photo prend alors deux fois sa
    place : Q17 B le disait), sinon « Dans la galerie » ; autre galerie, le lien est effacé, et sans la ligne « Photos »
    la photo est « Absente » ;
  - § 9, 10 et 12 à 14 : originaux partagés et exportés ; photo du groupe tirée de l'original (les mesures de
    `07-qualite.png` en partaient déjà, `tools/photos/group-photo-size.py` sur les photos de 3840 px) ; ménage des
    droits perdus ; tests (états, tri à la restauration, réinstallation sur l'émulateur) ; à vérifier sur un téléphone
    (version de la galerie après une réinstallation, nombre de droits, corbeille de la galerie, poids des originaux).
- **Q17 bis A, Q18 A, Q19 A et Q20 A** : mes recommandations, déjà écrites dans la spécification ; elles y passent de
  « recommandée » à « choisie » (§ 2, 4.1, 4.4, 5 et 8), et les autres variantes y sont dites non retenues.
- **V, « a, oui, c’est bon »** : les 20 images refaites après le 9 décembre, jusqu'au commit d99b651 (5 changées, 15
  nouvelles), sont validées le 12 décembre ; à consigner au journal par la session principale, avec cette date. Deux
  d'entre elles ont changé depuis pour Q17 B, `07-qualite.png` et `14-sauvegarde-originaux.png` : elles reviennent dans
  V2.

### Contradictions et questions

Aucune réponse n'en contredit une autre :

- Q17 B et Q19 A : après une réinstallation, une photo rendue par la sauvegarde revient dans le dossier privé alors que
  l'original est encore dans l'album, et prend deux fois sa place : le texte de Q17 B le disait ;
- Q17 B et Q11 A : la ligne « Photos », cochée par défaut, porte les originaux, 3 à 12 Mo chacun (100 photos ≈ 0,5 à
  1 Go) : le texte de Q17 B le disait (« 14,4 Mo pour 4 photos au lieu de 2,0 ») ;
- Q17 B avec Q3 B, Q9 A et Q12 A : l'original est montré, partagé, réduit pour le groupe ; une photo que ToolMap ne lit
  plus ne part pas ;
- Q20 A et Q2 B : Q20 proposait la lettre de Q2 B en B ; A la complète sans la contredire.

Ce que la question ne disait pas, sans bloquer : la limite du nombre de droits gardés (§ 4.2 et 6 de la spécification) ;
une sauvegarde restaurée sur un autre téléphone, sans la ligne « Photos », y laisse les photos « Absentes » (le texte de
Q17 B ne parlait que d'une réinstallation) ; retrouver les originaux par leur nom après une réinstallation demanderait
`READ_MEDIA_IMAGES`, l'accès à toutes les photos du téléphone, que B écartait (« il ne demande pas l'accès à toutes les
photos du téléphone ») : pas dans cette version.

Une seule question reste, **V2** (`questions.md`) : la validation des images redessinées ou nouvelles du 12 décembre.
Elle ne bloque ni la conception ni les autres tâches, seulement le code des écrans qu'elle montre (visionneuse d'une
photo illisible, sauvegarde, stockage : P41.14.2 et P41.14.7), selon la règle des aperçus. **À poser : V2.**

### Images

- Redessinées pour Q17 B (5 PNG, 4 images) : `07-qualite` (l'original de 3840 px, 2,2 Mo et 1,4 Mo, au lieu de la copie
  de 2048 px ; les détails agrandis recoupés dans les originaux, aux mêmes endroits : `assets/lac-detail.jpg`,
  `assets/plantation-detail.jpg`) ; `08-sauvegarde-A` et `14-sauvegarde-originaux`, identiques au pixel (la ligne
  « Photos » avec les originaux, 14,4 Mo ; 21,8 Mo en tout) ; `11-stockage-menu` et `12-purge-fin` (plus de part ni de
  ligne de légende pour les photos : dans l'histoire, ToolMap n'en garde aucune).
- Nouvelles (3), section 14 : `14-galerie-effacee-B-visionneuse` (« Photo effacée de la galerie »), `14-reinstallee` (la
  fiche après une réinstallation, sauvegarde restaurée sans la ligne « Photos » : vignettes « Dans la galerie », cadre
  et note orange de l'aperçu) et `14-reinstallee-visionneuse` (« Photo dans la galerie, que ToolMap ne lit plus depuis
  sa réinstallation », le nom du fichier).
- `08-sauvegarde-B` (Q11 B, non retenue) garde les copies de Q17 A : sa légende le dit.
- `index.html` : intro (choix du 12 décembre, V2) ; marques des variantes (Q17 B, Q17 bis A, Q18 A, Q19 A et Q20 A
  choisies, les autres non retenues, à la fin de leur section) ; section 7 renommée « L'original et la photo du
  groupe » ; légendes « Changée le 12 décembre » et « Nouvelle le 12 décembre » ; celle de `14-galerie-effacee-A` ne
  renvoie plus aux sections 7 et 8, qui ne montrent plus la copie. 87 écrans, 87 PNG, 15 sections.

### Spécifications

- `waypoint-photos.md` : statut (choix du 12 décembre appliqués, V2), réponses recopiées, § 2 à 14 comme ci-dessus.
- `library-create-purge.md` : inchangée (la légende des photos du stockage n'y est pas).

### Branche de conception

`origin/conception/groupes-hierarchiques` a trois commits de plus que ma dernière fusion : 3317c4d, 33e07eb et e6f69f4,
qui ne changent que `docs/JOURNAL.md` et `docs/plan-propositions-2026-12.md` (ces réponses et celles d'une 4e page, pour
d'autres sujets). Pas fusionnés : ils ne touchent aucun fichier de cette conception, et la fusion n'était pas demandée.

### Vérifications

- `index.html` : 87 écrans, chacun une fois, aucune erreur de page (script de contrôle de l'index).
- Les 87 écrans rendus de nouveau à 2 px par dp et comparés au pixel aux PNG de la branche : 79 identiques, 5 changés
  (ceux de la liste), 3 nouveaux, aucun PNG sans écran ; changés et nouveaux regardés un à un.
- `questions.md` : 55 marques « choisie » ou « non retenue » (43 avant, plus 12 pour Q17 à Q20) ; les réponses du 9
  décembre citées n'ont pas changé ; celles du 12 décembre sont recopiées telles que la session principale les a
  transmises (apostrophes typographiques comprises).
- Les lignes ajoutées ou changées font 120 caractères au plus (hors tableaux) ; les plus longues qui restent, quatre
  dans la spécification et dix-huit dans ce rapport, n'ont pas changé.
- Rien de privé dans les fichiers changés (recherche sur le diff) ; `.conception-privee` est à la racine ; seuls
  `docs/previews/p41-waypoints/` et `docs/specs/waypoint-photos.md` changent.

Conception prête, choix reçus

## 20. Code, 2026-12-13 (session de code, branche `claude/brave-lamport-0fusmm`)

Consigne : `docs/BRIEF-code-p41-waypoints.md` de `conception/groupes-hierarchiques`. Branche partie de
`origin/claude/adoring-brown-uijdij` ; versions 0.4.900 et plus, ADR-210 à 219 ; `.conception-privee` gardé.

### P41.14.1 — Modèle, liens, base (commit 6047602)

- Ce qui marche : `WaypointPhoto` (`:core`), table `waypoint_photos`, base version 4 (`AutoMigration(3, 4)`) ;
  ajouter (20 au plus), ordonner, retirer (image gardée effacée, droit rendu, jamais l'original), suppression d'un
  waypoint ou d'un dossier ; ménage au démarrage (fichiers orphelins de plus de 24 h, entrées en attente de l'album
  « ToolMap », `GONE`, `LOST`) ; lecture de l'EXIF. ADR-210.
- Vérifié : 8 tests JVM (`WaypointPhotoTest`) et 9 tests Robolectric (`WaypointPhotoRepositoryTest`, dont la migration
  d'une base version 3 bâtie sur `3.json`) ; `./gradlew check assembleDebug` vert.
- Reste : rien de visible dans cette tâche.

### P41.14.2 — Galerie, fiche, dialogue, visionneuse

- Ce qui marche : bande de vignettes de la fiche et tuile « Photo » ; liens du GPX ; feuille « Ajouter une photo »
  (« Choisir dans la galerie » seulement) ; sélecteur de photos (10 au plus, droit gardé) ; bloc « Photos » du
  dialogue (aussi pour un waypoint nouveau) ; visionneuse et son ⋮ (sans « Régler la direction ») ; états « Effacée »,
  « Dans la galerie », « Absente » ; question de suppression avec le nombre de photos.
- Vérifié : rendus Robolectric en `fr-FR` (`PhotosRenderTest`, photos dessinées par le test), comparés aux aperçus
  validés : `code/photos-sheet-day.png` ↔ `img/01-fiche-A.png`, `code/photos-sheet-none.png` ↔
  `img/01-fiche-A-sans-photo.png`, `code/photos-dialog-day.png` ↔ `img/02-dialogue.png`, `code/photos-viewer.png` ↔
  `img/03-visionneuse.png`, `code/photos-viewer-deleted.png` ↔ `img/14-galerie-effacee-B-visionneuse.png`,
  `code/photos-viewer-lost.png` ↔ `img/14-reinstallee-visionneuse.png`, `code/photos-add.png` ↔ `img/02-ajout.png`
  (sans la ligne « Prendre une photo »). Écarts relevés : le liseré et les cônes de la carte attendent P41.14.4.
- À essayer sur l'émulateur (session maître) : 3 photos choisies dans la galerie apparaissent dans l'ordre ; « Mettre
  en premier » ; « Ouvrir dans la galerie » ; « Retirer du waypoint » laisse la photo dans la galerie ; un lien d'un
  GPX importé s'ouvre dans le navigateur ; la photo effacée dans la galerie devient « Effacée » à la réouverture de la
  fiche.
- Reste : « Prendre une photo » et « Régler la direction » (P41.14.3) ; la carte qui glisse à l'ouverture de la fiche
  (§ 7) ; les photos dans le dialogue « Modifier… » de la bibliothèque.
- Choix faits sans aperçu, à confirmer : la question de suppression d'un waypoint à photos devient « Supprimer
  « Aiguille du Midi » et ses 3 photos (elles restent dans la galerie) ? » (titre de la question d'aujourd'hui, la
  ligne « Cette action est définitive. » reste dessous) ; une photo gardée par ToolMap (reçue, importée) n'a pas
  encore de ligne « place de l'original » dans la visionneuse (elle n'existe qu'avec P41.14.5 à 7).

### P41.14.3 — Appareil photo du téléphone, « Direction de la photo » (en partie)

- Ce qui marche : « Prendre une photo » dans la feuille « Ajouter une photo » (fiche et dialogue) ; permission
  `CAMERA` demandée d'abord (et `WRITE_EXTERNAL_STORAGE` sur Android 8 et 9), refus : « Sans l'appareil photo,
  ajoutez une photo de la galerie. » ; entrée de l'album « ToolMap » créée en attente (`IS_PENDING = 1`), confiée à
  l'appareil photo du téléphone (`TakePicture`), publiée au retour, effacée à l'annulation ; retour sans photo :
  « L'appareil photo n'a pas enregistré de photo. », et la photo suivante passe par le repli du § 14 (fichier
  `cache/camera/` donné par le `FileProvider`, versé ensuite dans l'album) ; EXIF lu, lieu de la prise de vue = EXIF,
  sinon la position de moins de 30 s et meilleure que 50 m, sinon le waypoint. Puis l'écran « Direction de la photo »
  (aperçu `img/02-direction.png`) : carte centrée sur le lieu de la prise de vue au zoom 17 au moins, cône foncé de la
  couleur du waypoint dessiné à tout zoom (secteur de l'angle de champ, 64 dp), pointillé et pastille du lieu à plus de
  30 m ; le cône suit la boussole (axe de l'objectif, à plat le haut de l'écran, déclinaison, moyenne de la dernière
  demi-seconde) ; « Garder la direction » note `AIMED` ou, boussole imprécise, `AIMED_ROUGH` ; ✕ et Retour gardent la
  photo sans direction ; ? ouvre l'aide (la boîte d'aide de « Enregistrer une zone », avec le texte du panneau).
- Vérifié : tests JVM `PhotoCompassTest` (téléphone droit tourné vers l'est = 90°, vers le nord = 0°, à plat, en
  paysage, incliné de 30°, moyenne de 350° et 10° = 0°, fenêtre d'une demi-seconde ; 26 mm = 67° était déjà vérifié) ;
  Robolectric `CameraCaptureTest` (entrée créée en attente dans `DCIM/ToolMap/`, publiée, effacée vide ou annulée,
  fichier vide non versé) ; rendu `code/photos-direction.png` ↔ `img/02-direction.png` (même panneau ; la carte du
  rendu est un fond uni) ; `./gradlew check assembleDebug` vert.
- À essayer sur l'émulateur (session maître) : prendre une photo avec la caméra simulée depuis la fiche d'un waypoint ;
  la photo est dans l'album « ToolMap », sans double dans « Appareil photo » ; l'appareil photo de l'émulateur écrit-il
  l'entrée en attente (sinon le message, puis la photo suivante par le repli) ; capteurs virtuels réglés à une
  direction connue : direction gardée à 2° près ; ✕ garde la photo sans cône.
- Écarts, faits ainsi en attendant :
  - Un waypoint nouveau : la photo prise attend son enregistrement (comme celles de la galerie), au lieu d'enregistrer
    le waypoint au retour (§ 5) ; puis « Direction de la photo » s'ouvre. De même, depuis le dialogue d'un waypoint
    existant, l'écran s'ouvre quand le dialogue est fermé (sinon les champs en cours seraient perdus).
  - Une photo dont l'EXIF porte une direction la garde (« Lue dans la photo ») sans ouvrir l'écran.
  - Pas encore codés, faute d'aperçu validé : cône tourné au doigt (« Réglée à la main »), ligne « Boussole à
    calibrer », état « Lue dans la photo », et « Régler la direction » du ⋮ de la visionneuse (il ouvre l'écran réglé
    à la main). Aperçu proposé : `img/02-direction-etats.png` (l'état codé à gauche, puis A, B, C).

### P41.14.4 — Pastille et cônes sur la carte (en partie)

- Ce qui marche : pastille d'appareil photo en haut à droite de chaque waypoint qui a des photos, à tout zoom ; cônes
  du waypoint touché dès que la carte dit 17 (seuil `LayerZoom.cameraRange(17, null, mapping)` avec le mapping de la
  carte), la première photo à cône plus foncée, pointillé et pastille du lieu au-delà de 30 m.
- Vérifié : `PhotoConesTest` (cône au zoom affiché 16,5, aucun à 16,49, avec `ZoomMapping.STANDARD` et
  `ZoomMapping.forScreen(2.625, 1.0)`), `PhotoConeLayersTest` (GeoJSON) ; la couche MapLibre ne se rend pas sous
  Robolectric : à voir sur l'émulateur ; `./gradlew check assembleDebug` vert.
- À essayer sur l'émulateur (session maître) : un waypoint à photos porte la pastille ; touché au zoom 16, aucun cône ;
  au zoom 17, ses cônes, comparés à `img/04-cone-17-toucher.png` ; une photo prise à plus de 30 m : pointillé et
  pastille du lieu (`img/04-origine-A.png`).
- Reste : la pastille sur l'icône du waypoint dans la liste de la bibliothèque (aucun aperçu ne la dessine : à
  montrer) ; la carte qui glisse pour garder le waypoint et ses cônes au-dessus de la fiche (§ 7).

### P41.14.7 — Sauvegarde format 3 avec les photos

- Ce qui marche : ligne « Photos » (« 4 photos des waypoints ») sous « Traces et waypoints », jauge en trois parts
  (données, photos, cartes hors ligne) ; les originaux de la galerie que ToolMap lit encore et les images qu'il garde
  vont dans `photos/` de l'archive, non compressés ; manifeste au format 3 avec la version de la galerie. Sans aucune
  photo, la rubrique n'est pas couverte et le format reste 1 ou 2 (§ 11). À la restauration, « Photos » est grisée sans
  « Traces et waypoints » ; au démarrage suivant, chaque photo de la galerie est relue (même galerie et lisible : rien
  ne change ; illisible : « Dans la galerie », montrée depuis la copie de la sauvegarde ; autre galerie : lien effacé).
- Vérifié : `BackupServiceTest` (format 3, version de la galerie, entrées non compressées, photo disparue sautée,
  chemin hors de `photos/` refusé, photos jamais sans la base), `WaypointPhotoRepositoryTest` (tri après
  restauration : même galerie, autre galerie, version non notée, sans marqueur), `BackupModelTest`,
  `WaypointPhotoRestoreTest` ; rendu `code/photos-backup.png` à côté de `img/08-sauvegarde-A.png` : conforme (21,7 Mo
  au lieu de 21,8 : les données du rendu pèsent 148 Ko au lieu de 149).
- À essayer sur l'émulateur (session maître) : sauvegarde avec deux photos (une prise, une de la galerie), puis
  restauration ; restauration avec « Traces et waypoints » décochée : « Photos » grisée.

### P41.14.5 — Partager et exporter un waypoint avec ses photos, KMZ

- Ce qui marche : « Exporter en KMZ… » sous « Exporter en GPX… » dans le ⋮ des traces, itinéraires, waypoints et
  dossiers de la bibliothèque (rendu `code/library-kmz-menu.png` à côté de `img/09-bibliotheque-ligne.png`) ;
  le KMZ contient `doc.kml` (un `Placemark` par waypoint, ses photos en `<img src="files/…" width="480"/>`, leurs
  directions dans `toolmap:photoBearing`, les traces et itinéraires en `LineString`) et les copies des originaux,
  non compressées, dans lesquelles ToolMap écrit la position et la direction (JPEG ; jamais dans l'original).
  L'import d'un KMZ joint ses images aux waypoints (`IMPORT`, dossier privé, image entière).
- Fait au passage : la pastille d'appareil photo sur l'icône des waypoints de la liste (P41.14.4) : l'aperçu
  `img/09-bibliotheque-ligne.png` la dessine bien (mon rapport du P41.14.4 disait le contraire) ; rendu
  `code/library-badge.png`.
- Bogue corrigé : le nom des images que ToolMap garde n'était jamais reconnu (`\{36\}`, des accolades littérales,
  au lieu du quantificateur `{36}`) : ces images n'auraient été ni effacées ni sauvegardées.
- Vérifié : `KmlWriterTest` (aller-retour waypoints, photos, directions, traces, couleurs ; images du web et chemins
  qui sortent de l'archive laissés dans le texte ; limites de 20 Mo par image), `KmzFilesTest` (export puis import
  dans la bibliothèque : mêmes photos et directions, copies non compressées, seul le JPEG marqué, photo illisible ou
  HEIC sautée), `./gradlew check assembleDebug` vert.
- Écarts, faits ainsi en attendant :
  - Une photo HEIC (format de certains téléphones) ne part pas dans le KMZ : les applications de cartes ne la lisent
    pas, et l'import n'accepte que JPEG, PNG et WebP (§ 9.1).
  - Un KMZ de plus de 64 Mo reste refusé à l'import, comme tout fichier aujourd'hui (le § 9.1 dit 200 Mo d'images) :
    le lire par morceaux depuis le fichier demanderait de revoir l'import.
- Feuilles « Partager » (⋮ de la fiche et menu d'une ligne de la bibliothèque) et « Exporter » (⋮ de la fiche) d'un
  waypoint qui a des photos lisibles : « Photos et position » (copies nommées `Aiguille_du_Midi-1.jpg`, position et
  direction écrites dans les JPEG, texte : nom, coordonnées au format choisi, altitude, description), « Fichier KMZ »
  (avec le poids des originaux), « Fichier GPX » (le geste d'avant). Sans photo lisible, le GPX d'avant. Rendus
  `code/photos-share.png` et `code/photos-export.png` à côté de `img/05-partage-A.png` et `img/05-exporter.png` :
  conformes ; pour que « … photos comprises · 10,8 Mo » tienne sur une ligne comme dans l'aperçu, la marge de droite
  de ces lignes est de 8 dp et le sous-titre un peu plus serré.
- Pas encore : la ligne « Envoyer au groupe » de la feuille « Partager » (« dans un groupe seulement ») vient avec
  P41.14.6 (photo réduite pour le groupe).
- À essayer sur l'émulateur (session maître) : ⋮ de la fiche d'un waypoint à photos ▸ Partager ▸ Photos et position
  (la feuille d'Android propose les images et le texte) ; ▸ Exporter ▸ Fichier KMZ, puis l'importer : mêmes photos et
  directions ; bibliothèque ▸ ⋮ d'un dossier ▸ Exporter en KMZ….

CI verte du 9162b3f (2026-12-13), qui porte aussi les commits c87a5db et 39dba94.

Code prêt pour l'essai : P41.14.1, P41.14.2, P41.14.3, P41.14.4, P41.14.7 (9162b3f)

CI verte du bcda10a (2026-12-13).

Code prêt pour l'essai : P41.14.5 (bcda10a)

### P41.14.6 — Photo des waypoints envoyés au groupe

- Bloc photo dans la forme du point (`GroupPhoto`, `GroupPhotos` de `:core`, § 10) : version, drapeaux, direction en
  dixièmes de degré, angle de champ, origine × 1e7, prise de vue, puis le WebP ; le genre reste `WAYPOINT`, une
  version d'avant montre le waypoint sans photo ; un bloc illisible donne un waypoint sans photo
  (`Problems.expected("group.point.photo", e)`).
- Image tirée de l'original ou de l'image gardée, droite (EXIF d'orientation lu), WebP avec perte sans EXIF
  (`WEBP_LOSSY` dès Android 11, `WEBP` avant), 480 px puis 400, 320, 240, qualité 60 à 20, jusqu'à 11 776 octets.
- Dialogue « Envoyer au groupe » d'un seul waypoint (écran du partage ▸ « Partager un des miens… », et la nouvelle
  ligne « Envoyer au groupe » de la feuille « Partager ») : « Joindre une photo · Réduite, dans le point lui-même »,
  vignette avec sa direction, « Photo 1 sur 3 », « 480 × 360 · 10 Ko » (mesuré sur l'image réduite qui partira),
  « Autre photo… ». Seules les photos lisibles sont proposées ; sans photo lisible, l'interrupteur est éteint et
  grisé. Rendu `code/group-send.png` à côté de `img/06-groupe-A.png` : conforme.
- Limite de 10 points avec photo par membre : la phrase du § 10 s'écrit sous l'interrupteur et « Envoyer » attend
  qu'on l'éteigne (rendu `code/group-send-full.png`).
- Feuille d'un point reçu : la photo en haut, sous la ligne du point, sa direction écrite dessus ; « Garder dans mes
  waypoints · Une copie à vous, avec sa photo, qui reste après le groupe » garde la photo (`.webp` du dossier privé,
  `source = GROUP`, direction, angle, origine et date) et le symbole. Rendu `code/group-received.png` à côté de
  `img/06-groupe-recu.png` : conforme.
- Feuille « Partager » : ligne « Envoyer au groupe · Avec une photo réduite (10 Ko) ; dans un groupe seulement »
  (dans un groupe seulement), rendu `code/photos-share.png` à côté de `img/05-partage-A.png`.
- Vérifié : `GroupPhotoTest` (aller-retour du bloc, refus d'une autre version, d'une direction hors plage, d'une
  image qui n'est pas un WebP, d'une origine hors plage ; ajustement côté et qualité ; compte des 10 par membre),
  `GroupPhotoRenderTest` (WebP sous 11 776 octets, 480 px de grand côté, direction, angle et date gardés, image
  relue de même taille ; petite image non agrandie ; interrupteur et limite), `./gradlew check assembleDebug` vert.
- Écarts, faits ainsi en attendant :
  - « Autre photo… » passe à la photo lisible suivante (puis revient à la première) : le § 10 ne dit pas comment
    choisir ; un sélecteur de vignettes demanderait un aperçu.
  - Waypoint sans photo, dans un groupe : la feuille « Partager » a « Fichier GPX » et « Envoyer au groupe » comme le
    dit le § 9 ; son sous-titre est « Waypoint » et celui de « Envoyer au groupe » est « Le point seul ; dans un
    groupe seulement » (textes que les aperçus ne montrent pas).
  - Le rendu du dialogue montre la partie photo dans une carte de la taille du dialogue : sous Robolectric, le
    dialogue entier ne se stabilise pas (son champ « Nom » relance sans fin la mise en page de la fenêtre). L'essai
    sur l'émulateur montrera le dialogue entier.
- À essayer sur l'émulateur (session maître), deux appareils dans un même groupe : un waypoint à photos ▸ Partager ▸
  Envoyer au groupe ▸ Envoyer ; sur l'autre, toucher le point : la photo et sa direction ; « Garder dans mes
  waypoints » : le waypoint garde la photo (fiche) et son symbole.

### P41.15.1 — Créer depuis la bibliothèque

- Bouton flottant « Nouveau » (étendu, pétrole, coins de 14 dp) sur « Traces et waypoints », liste vide comprise ; il
  se replie en (+) quand la liste défile vers le bas et reprend « Nouveau » quand elle remonte ; la liste garde 88 dp
  sous sa dernière ligne (148 dp le temps du message « Waypoint enregistré. »). Le bouton texte « + Nouveau dossier »
  quitte le haut de la liste. Rendus `code/library-new.png` et `code/library-new-folded.png` à côté de
  `img/09-bibliotheque-A.png` et `img/09-bibliotheque-A-replie.png` : conformes.
- Feuille « Créer » (lignes de 64 dp) : Nouveau waypoint, Nouveau tracé, Nouvel itinéraire, Nouveau dossier, avec les
  sous-titres du § 1. Rendu `code/library-create.png` à côté de `img/09-bibliotheque-A-creer.png` : conforme.
- ⋮ d'un dossier : « Nouveau sous-dossier » devient « Créer dans ce dossier… », qui ouvre la feuille titrée
  « Créer dans « Chartreuse » » ; le waypoint, le dossier, et la trace ou l'itinéraire dessinés sur la carte vont dans
  ce dossier (`DrawViewModel` garde le dossier visé jusqu'à l'enregistrement). Rendus `code/library-folder-menu.png`,
  `code/library-create-folder.png` à côté de `img/09-bibliotheque-dossier.png` et `img/09-bibliotheque-dossier-creer.png`.
- Nouveau waypoint : dialogue par-dessus la liste, « Waypoint 1 » choisi ; votre position si le GPS en a une de moins
  de 2 minutes, sinon le centre de la dernière vue de la carte ; puce « Votre position · ± 5 m » / « Centre de la
  carte » sous les coordonnées, qui se touche pour passer de l'un à l'autre, l'altitude suit. Enregistrer laisse sur la
  liste, l'élément déplié, en vue et surligné deux secondes (`secondaryContainer`), avec « Waypoint enregistré. » et
  « Voir sur la carte ». Rendus `code/library-waypoint-position.png`, `code/library-waypoint-center.png` (la puce
  touchée) à côté de `img/10-waypoint-liste.png` et `img/10-waypoint-liste-centre.png` : conformes.
- Vérifié : `DrawViewModelTest` (une trace et un itinéraire commencés depuis un dossier y sont enregistrés),
  `TracksViewModelTest` (un waypoint créé dans un dossier y reste), `LibraryCreateRenderTest`,
  `./gradlew check assembleDebug` vert.
- Écart, fait ainsi en attendant : sans position du GPS, la puce dit « Centre de la carte » sans l'icône d'échange
  (il n'y a pas de position vers laquelle passer ; rendu `code/library-waypoint-no-position.png`).
- À essayer sur l'émulateur (session maître) : Traces et waypoints ▸ Nouveau ▸ chaque ligne ; ⋮ d'un dossier ▸ Créer
  dans ce dossier… ▸ Nouveau tracé, dessiner, enregistrer : la trace est dans le dossier ; Nouveau waypoint avec et
  sans position, puce touchée, Enregistrer ▸ Voir sur la carte.

CI verte du 412e719 (2026-12-13).

Code prêt pour l'essai : P41.14.6 (412e719)

### P41.14.3 (suite) — Les trois états de « Direction de la photo »

Réponses de l'utilisateur transmises par la session maître (2026-12-13) : « Waypoints 21. trois états de « Direction
de la photo » : a, oui, tels quels » ; « Waypoints 22. photo d'un waypoint nouveau : a, à « Enregistrer » » (la photo
d'un waypoint nouveau attend « Enregistrer », comme c'était codé : l'écart du § 5 devient la règle).

- A « Réglée à la main » : un doigt posé dans un cercle de 176 dp autour du lieu de la prise de vue tourne le cône
  (direction du lieu vers le doigt, plus la rotation de la carte) ; icône de main, gris ; « Garder la direction » note
  `SET_BY_HAND`. Le reste de la carte se déplace comme avant.
- B « Boussole à calibrer : faites des huit avec le téléphone » : boussole imprécise, icône `compass_calibration` et
  texte jaune foncé (#9A6A00, clair en thème sombre) ; gardée ainsi, `AIMED_ROUGH` (déjà codé).
- C « Lue dans la photo » : une photo de l'appareil photo dont l'EXIF porte une direction ouvre maintenant l'écran sur
  elle, cône fixe, icône d'image ; « Garder la direction » garde `FROM_EXIF`.
- Toucher la ligne d'état en A ou en C remet le cône sur la boussole.
- « Régler la direction » du ⋮ de la visionneuse ouvre l'écran pour une photo déjà gardée, réglé à la main à sa
  direction (ou sur la boussole si elle n'en a pas, ou « Lue dans la photo » si elle vient de l'EXIF) ; ✕ laisse la
  direction qu'elle avait.
- Rendus `code/photos-direction-hand.png`, `code/photos-direction-rough.png`, `code/photos-direction-exif.png` à côté
  de `img/02-direction-etats.png` : conformes. Écart : la direction s'écrit avec les 8 points cardinaux de
  l'application (« 120° SE »), l'aperçu montrait « 120° ESE ».
- Vérifié : `PhotosRenderTest` (les trois états ; toucher la ligne d'état en A et en C), `./gradlew check
  assembleDebug` vert.
- À essayer sur l'émulateur (session maître) : tourner le cône d'un doigt, toucher « Réglée à la main » ; capteurs
  virtuels en précision basse : ligne jaune ; visionneuse ▸ ⋮ ▸ Régler la direction.

CI verte du 9aab819 (2026-12-13), qui porte aussi le commit 51bcbd9 (son propre run a été annulé par le push
suivant) ; contrôle sur émulateur : écran de carte, moteur natif aux commandes.

Code prêt pour l'essai : P41.15.1, P41.14.3 (9aab819)

### P41.15.2 — Effacer une zone depuis le stockage

- « Stockage hors ligne », ⋮ d'une carte : « Effacer une zone… » entre « Effacer les tuiles de plus de 30 j » et « Tout
  effacer ». La carte s'ouvre avec le cadre d'« Enregistrer une zone » (mêmes poignées, extérieur voilé) et la feuille
  « Effacer une zone » : poids en grand, place libre, « 36 tuiles à effacer » (recompté quand le cadre bouge), « Zooms
  13 à 17 » sur un curseur à deux bouts (par défaut du premier zoom stocké où le cadre couvre 2 × 2 tuiles jusqu'au
  plus grand zoom stocké, `PurgeZooms`), « Cartes » pliée (les stockages qui ont des tuiles dans le cadre, celui d'où
  l'on vient coché ; un stockage partagé le dit), « Effacer la zone » en pétrole.
- Confirmation « OpenStreetMap » · « Effacer 36 tuiles (1,0 Mo) de « OpenStreetMap » dans le cadre, zooms 13 à 17 ?
  Elles ne seront plus disponibles hors ligne. », plus « Les 2 cartes qui partagent ces tuiles les perdent aussi. »
  pour un stockage partagé ; Annuler · Confirmer.
- L'effacement tourne dans un `CoroutineWorker` (`TilePurgeWorker`) : bande de 4 colonnes de tuiles par transaction,
  le bouton devient la progression (« Effacement… 24 sur 36 tuiles », qui se remplit), puis « Compactage du
  fichier… » (barre sans fin) ; sans place libre au moins égale au fichier, le compactage est sauté. Un téléchargement
  en cours dans le même stockage est mis en pause, puis repris. Fin : retour au stockage, « Tuiles effacées : 36 ·
  1,0 Mo libérés » (ou « … · La place sera rendue au prochain compactage »).
- Rendus `code/purge-sheet.png`, `code/purge-sheet-unfolded.png`, `code/purge-erasing.png`,
  `code/purge-compacting.png`, `code/purge-confirmation.png`, `code/purge-confirmation-shared.png` à côté de
  `img/12-purge-A.png`, `img/12-purge-effacement.png`, `img/12-purge-compactage.png`, `img/12-purge-confirmation.png` :
  conformes (la carte du rendu est un fond uni).
- Vérifié : `PurgeZoomsTest` (2 × 2 tuiles, zooms stockés, cadre minuscule), `StorageManagerTest` (compte et poids
  d'un cadre, effacement avec sa progression, compactage sauté sans place, liste de tuiles, stockage absent),
  `PurgeAreaRenderTest` (zooms par défaut, compte, carte voisine proposée non cochée, moins de zooms, rien de coché),
  `StorageScreenTest` (place de « Effacer une zone… » dans le menu, stockage transmis), `./gradlew check
  assembleDebug` vert.
- Écarts, faits ainsi en attendant :
  - Le cadre s'ouvre sur la vue de la carte, comme « Enregistrer une zone » (la spec ne dit pas où) : on va vers la
    zone avant de régler le cadre.
  - « Cartes » liste des stockages (une ligne par fichier de tuiles, nommée par les cartes qui le montrent), comme
    l'écran du stockage.
  - Si la feuille est fermée pendant l'effacement, il continue ; le message attend l'écran du stockage.
  - Pas de notification pendant l'effacement (la spec n'en montre pas).
- `MapScreen` dépassait la taille maximale d'une méthode Java : la feuille « Enregistrer une zone » et la liste de
  la fenêtre « Quitter » sont sorties dans leurs propres fonctions (aucun changement visible).
- À essayer sur l'émulateur (session maître) : une zone enregistrée, Stockage ▸ ⋮ ▸ Effacer une zone…, déplacer le
  cadre (le compte suit), régler les zooms, Effacer la zone ▸ Confirmer : progression, compactage, retour au stockage
  et son message ; la carte n'affiche plus ces tuiles hors ligne.

### P41.15.3 — « Effacer ses tuiles » d'un téléchargement

- « Téléchargements », ⋮ d'une zone terminée : « Effacer ses tuiles » sous « Retirer de la liste », icône
  `layers_clear`, « 299 Ko ; les autres zones restent » (le poids de la ligne de la zone ; « Les autres zones
  restent » seul si elle n'a rien téléchargé). Absent des zones en cours, en attente ou en pause.
- Confirmation au style du stockage : le nom de la zone en titre, « Effacer les tuiles de « Zone du 8 déc. 2026 à
  18:11 » (299 Ko) ? Celles qu'une autre zone de la liste utilise restent. Elles ne seront plus disponibles hors ligne,
  et la zone quitte la liste. », Annuler · Confirmer.
- Les tuiles sont recalculées par le planificateur du téléchargement (`ZoneDownloader.tilesOnlyIn` : mêmes cartes,
  mêmes zooms, rectangle, polygone ou couloir), moins celles de chaque autre zone terminée de la liste. L'effacement
  passe par le même `TilePurgeWorker` que « Effacer une zone » (pause du téléchargement du même stockage, compactage
  si la place le permet) ; la zone quitte ensuite la liste et l'écran dit « Tuiles effacées : 19 · 299 Ko libérés ».
- Rendus `code/downloads-erase-menu.png` (à côté de `img/13-telechargements-menu.png` : conforme) et
  `code/downloads-erase-confirmation.png`.
- Vérifié : `ZoneDownloaderTest` (tuiles d'un téléchargement moins celles d'une autre zone, en rectangle, polygone et
  couloir ; un zoom absent de l'autre zone part en entier ; sans autre zone, tout part), `DownloadScreenTest` (le menu
  d'une zone en pause n'a pas l'entrée ; poids dans le sous-titre ; Annuler ne lance rien ; Confirmer lance
  l'effacement), `./gradlew check assembleDebug` vert.
- Écarts, faits ainsi en attendant :
  - La confirmation n'était pas dessinée (« comme ci-dessus ») : son texte est celui-ci, à valider.
  - Le poids montré est celui du téléchargement ; les tuiles gardées pour une autre zone le réduisent, le message de
    fin donne le poids réellement libéré.
  - Pendant l'effacement, la zone reste dans la liste sans indication ; elle disparaît à la fin.
- À essayer sur l'émulateur (session maître) : deux zones qui se chevauchent, « Effacer ses tuiles » de l'une : la
  zone quitte la liste, le message s'affiche, l'autre zone s'affiche toujours hors ligne en entier.

### P41.14.4 (suite) — La carte glisse au-dessus de la fiche

- À l'ouverture de la fiche d'un waypoint, la carte glisse (250 ms, même zoom) pour mettre le waypoint au milieu de la
  bande visible entre les boîtes du haut et le haut de la fiche, poignée comprise (§ 7) ; une fois par waypoint
  touché (la fiche qui grandit quand ses photos arrivent ne relance pas le glissement). La boîte des coordonnées suit
  le centre de la carte, comme avant.
- Vérifié : `RouteSheetTest` (la fiche donne sa hauteur, poignée comprise) ; le mouvement de MapLibre ne se joue pas
  sous Robolectric : à voir sur l'émulateur ; `./gradlew check assembleDebug` vert.
- `MapScreen` dépassait de nouveau la taille maximale d'une méthode Java : le dialogue du waypoint est sorti dans sa
  propre fonction (aucun changement visible).
- À essayer sur l'émulateur (session maître) : toucher un waypoint au bas de l'écran : la carte le remonte au-dessus
  de la fiche, comme sur `img/01-fiche-A.png` et `img/04-cone-17-toucher.png`.

CI verte du ba4fccf (2026-12-13), qui porte aussi les commits 6e0b5bd et b933472 (leurs runs ont été annulés par le
push suivant) ; contrôle sur émulateur : écran de carte, moteur natif aux commandes.

Code prêt pour l'essai : P41.15.2, P41.15.3, P41.14.4 (ba4fccf)

### Corrections après l'essai sur l'émulateur du 2026-12-14 (session maître, ba4fccf)

- **Les photos de la galerie n'étaient jamais gardées** (waypoint nouveau ou existant, sans message). Cause :
  `PhotoInfoReader` lit la taille d'une image avec `BitmapFactory` en mode « taille seule », qui ne rend jamais
  d'image ; le code prenait ce `null` pour un échec, et toute photo passait pour illisible. Le lecteur ne regarde plus
  que la taille lue, et chaque refus passe par `Problems` (`photos.info.open`, `photos.info.decode`,
  `photos.add.unreadable`). Les photos de l'appareil photo passaient par le même lecteur : elles en profitent.
- **« Prendre une photo » échouait toujours** : l'appareil photo de l'émulateur plantait en écrivant dans l'entrée
  `IS_PENDING = 1` de ToolMap. L'appareil photo écrit maintenant toujours dans un fichier de ToolMap (`cache/camera/`,
  `FileProvider`), que ToolMap verse ensuite dans l'album « ToolMap » ; une entrée en attente n'est plus jamais
  confiée à une autre application. Un appareil photo qui a écrit la photo mais répond « annulé » la donne quand même.
  `docs/specs/waypoint-photos.md` § 5 et § 14 mis à jour.
- Test de bout en bout `PhotosSaveTest` (Robolectric, vrai décodeur d'images, vrai `ContentResolver`, vraie base) :
  photos choisies pour un waypoint enregistré (taille, ordre), photos d'un waypoint nouveau gardées à « Enregistrer »,
  appareil photo lancé sur un fichier de ToolMap. Avec l'ancien lecteur, les deux premiers tests échouent (« 0 of 2 »,
  « 0 of 1 ») ; avec la correction, ils passent. Le versement dans la galerie (MediaStore) ne se joue pas sous
  Robolectric : à voir sur l'émulateur.
- À refaire sur l'émulateur (session maître) : Prendre une photo (waypoint nouveau et existant), photos de la galerie
  par la tuile « Photo » et par « Modifier » ; puis ce qui n'avait pu être essayé : « Direction de la photo » et ses
  trois états, pastille, cônes au zoom 17, visionneuse, album « ToolMap », sauvegarde et restauration avec photos.

CI verte du a7e1802 (2026-12-14) ; contrôle sur émulateur compris.

Code prêt pour l'essai : P41.14.3, P41.14.2 (photos de la galerie et de l'appareil photo) (a7e1802)

### Corrections après le second essai sur l'émulateur (2026-12-14, session maître, a7e1802)

Conformes à l'essai : prendre une photo (waypoint nouveau et existant), photos de la galerie, « Direction de la photo »
(boussole, état A, aide), pastille et cônes à partir du zoom 17, visionneuse et son menu, album DCIM/ToolMap,
sauvegarde et restauration avec photos. Non essayés faute de moyen sur l'émulateur : état B (boussole à calibrer),
état C par l'appareil photo.

1. **Annuler un waypoint nouveau laissait la photo dans l'album.** La photo d'un waypoint nouveau reste maintenant dans
   le fichier de ToolMap (`cache/camera/`) jusqu'à « Enregistrer », qui la verse dans l'album et la joint ; « Annuler »
   efface le fichier (réponse 22 du 2026-12-13). Spec § 5 mise à jour. Un arrêt brutal pendant le dialogue laisse le
   fichier dans le cache, qu'Android vide de lui-même.
2. **Direction EXIF d'une photo de la galerie lue à 0°.** Android efface les balises GPS d'une photo choisie par une
   application sans `ACCESS_MEDIA_LOCATION` : direction 0 sans référence, position 0, 0. Une direction 0 sans
   référence « T » ou « M » compte maintenant comme absente, une position 0, 0 aussi (`PhotoExif.isBlankedDirection`,
   `PhotoInfoReader`). La photo n'a alors pas de cône tant qu'on ne règle pas sa direction.
3. **« 102.jpg » sous « Dans la galerie » après une restauration.** Le sélecteur de photos nomme une photo par son
   numéro de la galerie ; la visionneuse montre maintenant la taille et le poids (« 1200 × 900 · 21 Ko ») quand elle
   les connaît, et le nom seulement sinon.
4. **« Voir sur la carte » sortait de l'écran avec quatre lignes d'informations.** Le bouton est sorti de la partie
   qui défile : il reste en bas de l'écran, les informations défilent au-dessus (comme sur `img/03-visionneuse.png`).
5. **Un cône éloigné restait sous la fiche.** Le glissement cadre maintenant le waypoint et ses cônes (64 dp autour de
   chaque lieu de la prise), au milieu de la bande visible quand le cadre y tient, sinon le waypoint seul comme avant ;
   il se refait quand les cônes arrivent (`SlideFrame` dans `:core`).

- Vérifié : `SlideFrameTest`, `WaypointPhotoTest` (direction effacée), `PhotosSaveTest` (photo d'un waypoint nouveau
  gardée dans le fichier puis effacée à « Annuler »), `PhotosRenderTest`, `./gradlew check assembleDebug` vert.
- À refaire sur l'émulateur (session maître) : waypoint nouveau, Prendre une photo, Annuler (rien dans DCIM/ToolMap),
  puis Enregistrer (la photo y est) ; photo de la galerie à `GPSImgDirection` = 135° (pas de « 0° N », pas de cône) ;
  visionneuse d'une photo restaurée et d'une photo d'appareil photo (bouton visible) ; fiche d'un waypoint à photo prise
  à 127 m (cône entier au-dessus de la fiche).

CI verte du 37f31f9 (2026-12-14) ; contrôle sur émulateur compris.

Code prêt pour l'essai : P41.14.3, P41.14.4 (37f31f9)

Troisième essai sur l'émulateur (session maître, 2026-12-14, 37f31f9) : les cinq corrections sont conformes (rien dans
DCIM/ToolMap après « Annuler », photo gardée à « Enregistrer » ; photo de la galerie à 135° sans « 0° N » ni cône,
cône après réglage à la main ; « 1200 × 900 · 21 Ko » après restauration ; « Voir sur la carte » visible ; cône d'une
photo prise à 128 m entier au-dessus de la fiche ; aucun plantage ni ANR). Restent non essayés : état B (boussole à
calibrer) et état C par l'appareil photo, à voir sur un téléphone. La question « Waypoints 23 » est posée à
l'utilisateur par la session maître ; a) reste en place d'ici sa réponse.

**`ACCESS_MEDIA_LOCATION`, à décider par l'utilisateur.** Sans elle, ToolMap ne lit ni la position ni la direction
écrites dans une photo choisie dans la galerie (Android les efface) ; la photo reste au waypoint, sans cône, jusqu'au
réglage de sa direction à la main. Avec elle, ToolMap lirait la position et la direction de la photo (état C « Lue dans
la photo » pour une photo de la galerie). C'est une autorisation de plus : Android la demande par sa propre fenêtre,
dont le texte et le moment (à l'installation, ou au premier choix d'une photo) restent à vérifier sur l'émulateur avant
d'en faire un aperçu ; on ne sait pas non plus si le sélecteur de photos d'Android rend les balises GPS même avec elle.
Choix proposés : a) ne pas la demander (état actuel : direction à régler à la main pour les photos de la galerie) ;
b) la demander au premier choix d'une photo dans la galerie, après un aperçu de la fenêtre d'Android pris sur
l'émulateur. En attendant, a) est en place.

Réponse de l'utilisateur (2026-12-14, 7e page de choix, transmise par la session maître) : « Waypoints 23. autorisation
« position des photos » : a, ne pas demander ». ToolMap ne demande pas `ACCESS_MEDIA_LOCATION` : ce qui est en place
reste tel quel (direction et position effacées par Android comptées comme absentes, direction d'une photo de la galerie
à régler à la main). Spec § 6 mise à jour.

### Nouveautés

Lignes pour `app/src/main/assets/nouveautes.md` (format de `docs/specs/app-update.md` § 3.5, branche
`claude/eager-fermi-sh7zkz`), à réunir avec celles des autres branches ; fichier non créé ici. Émojis de la liste fermée :
📍 points, 👥 partage et groupes, 🚶 traces, 🗺️ cartes ; 70 caractères au plus.

```markdown
## 2026-12-14
- 📍 Ajoutez des photos à vos points, avec la direction de la prise de vue
- 👥 Les photos de vos points partent aussi avec le groupe
- 🚶 Créez trace, itinéraire ou point depuis « Traces et waypoints »
- 🗺️ Effacez les tuiles d'une zone dans « Stockage » ou « Téléchargements »
```

Non retenus faute de place (quatre lignes au plus par date) : partage et export KMZ d'un point avec ses photos,
sauvegarde des photos ; à ajouter si le Master préfère une autre répartition.

Fichier égaré retiré (2026-12-14, demande de la session maître) : `` ebp)(\\.tmp)?""")|X| `` à la racine, venu de
bcda10a (une ligne de Kotlin écrite hors de son fichier par une commande du shell ; le vrai `SAFE_NAME` de
`PhotoFiles.kt` est intact). Son nom portait `"`, `?` et `|`, refusés par Windows. Aucun autre nom de ce genre dans la
branche (caractères `"<>|?*:\`, espace ou point final, noms réservés de Windows).


### Thème sombre et police à 1,3 (2026-12-14, demande de la session maître)

Chaque écran de ce chantier est rendu de nuit à une échelle de police de 1,3 par les tests de rendu
(`-Ptoolmap.renders=<dossier> -Ptoolmap.renders.dark=true`, nouveau `RenderTheme` des tests) ; extraits dans
`code/sombre/` (moitié de la taille). Contrastes mesurés sur les pixels des rendus.

- **Vérifiés, lisibles et entiers** :
  - « Direction de la photo » dans ses quatre états (boussole, A « Réglée à la main », B « Boussole à calibrer »,
    C « Lue dans la photo ») : tout suit le thème ; le jaune de « Boussole à calibrer » passe en `#E6BC5C` de nuit
    (9,1:1 sur le fond du panneau ; `#9A6A00` de jour, 4,7:1) ; textes entiers à 1,3 (le texte d'état passe sur
    deux ou trois lignes, rien n'est coupé).
  - Fiche d'un waypoint avec photos (vignettes, « Effacée », « Ajouter »), feuille « Ajouter une photo »,
    « Partager », « Exporter », fenêtre « Modifier le waypoint » avec ses photos, visionneuse (toujours sur fond noir,
    dans les deux thèmes, comme l'aperçu validé ; états « effacée » et « dans la galerie »), page « Sauvegarder ».
  - Bibliothèque : bouton « Nouveau », feuille « Créer », menu d'un dossier, « Nouveau waypoint » (position et centre
    de la carte).
  - Effacer une zone : feuille repliée et dépliée, confirmation, compactage ; « Téléchargements » : menu « Effacer ses
    tuiles » et confirmation ; « Stockage hors ligne ».
  - Vignettes et pastilles de direction : texte blanc sur fond sombre écrit en dur, le même dans les deux thèmes, voulu.
  - Cônes sur la carte : dessinés dans la couleur du waypoint sur la carte, qui ne change pas avec le thème (rien à
    rendre ici : MapLibre ne dessine pas sous Robolectric ; essai sur l'émulateur).
- **Corrigé** : la progression « Effacement… 24 sur 36 tuiles » (bouton qui se remplit) passait juste sous AA de jour
  (4,38:1 sur la partie remplie). Remplissage un peu plus léger (`primary` à 18 % au lieu de 22 %) : 4,72:1 de jour,
  5,19:1 de nuit, la partie remplie reste visible. Même aspect que l'aperçu validé.
- **À choisir** : rien.
- **Hors de ce chantier, vu en passant** : à 1,3, le sous-titre de l'en-tête de « Traces et waypoints » (« 3 traces ·
  1 itinéraire · 13 waypoi… ») est coupé par des points de suspension quand la liste est longue ; en-tête commun, non
  touché ici (la mise en page commune change dans la version d'essai).

Code prêt pour l'essai : thème sombre et police à 1,3 des écrans de P41.14 et P41.15 (f4be421, CI 49382388281 verte)

### Boutons pleins par le thème (2026-12-14, demande de la session maître)

Relevé de la version d'essai (son rapport, § 5, point 7) : la garde du mode nuit rouge refuse le `Button` de Material.
Seul bouton plein de ce chantier qui l'appelait encore : « Garder la direction » (« Direction de la photo »). Il passe
par `PillButton` de `fr.toolmap.ui.theme`, ajouté ici à `Controls.kt` avec le même texte que dans la version d'essai
(forme de pilule de Material, sans changement à l'écran). Les autres boutons pleins de P41.14 et P41.15 (« Effacer la
zone », « Aller vers ce point », « Voir sur la carte », « Enregistrer », « Nouveau », « Créer une sauvegarde… »)
passaient déjà par les boutons du thème. Tout nouveau bouton plein de ce chantier passera par eux.

Restent sur Material, non pleins : le bouton à contour de la visionneuse (« Ouvrir dans la galerie »,
`OutlinedButton` à forme de pilule, sur fond noir) et le bouton texte de la section photo du groupe. La progression
« Effacement… » est une boîte dessinée (couleurs `secondaryContainer` et `primary` du thème), pas un `Button`.

Code prêt pour l'essai : boutons pleins par le thème (f22213d, CI 49394343846 verte)

### Essai de f22213d : grande police et thème changé (2026-12-14, demande de la session maître)

**Correction de la vérification précédente.** Les rendus à × 1,3 de la section « Thème sombre et police à 1,3 »
n'agrandissaient pas le texte des feuilles du bas ni des fenêtres : elles ont leur propre fenêtre, qui relit la taille
de la police dans les ressources du téléphone. `LargeFont` (tests) règle désormais les deux. Rendus refaits :
`code/sombre/`.

1. **« Ajouter une photo »** : le sous-titre de chaque ligne passe sur deux lignes au lieu d'être coupé (« …leur
   direction est souven… ») ; à la taille normale, rien ne change. Même défaut et même correction dans « Partager »
   (« Pour une messagerie… », « Pour une application de cartes… », « Avec une photo réduite… »). `SheetRow` gagne
   `summaryWraps` (les autres feuilles qui l'utilisent ne changent pas). Test : `LargeFontTest`, qui échoue sans la
   correction (« 46 caractères visibles sur 55 »).
2. **« Nouveau waypoint »**, deux défauts à × 1,3 :
   - la puce « Votre position · ± 5 m ⇄ » perdait « ⇄ » sur un écran étroit : son texte passe sur deux lignes
     (« ± 5 m » reste ensemble) et « ⇄ » reste à sa place. Corrigé, testé (`LargeFontTest`, qui échoue sans la
     correction).
   - « Enregi » : **non corrigé, choix à faire** (question ci-dessous). Une police réduite sur cette seule ligne a été
     essayée (même disposition) : sur un écran de 320 dp, « Enregistrer » reste coupé (9 lettres sur 11) même à la plus
     petite taille lisible. Il faut donc changer la disposition, quand la ligne ne tient pas. Code retiré, rien de cet
     essai n'est poussé.
3. **Bogue `map.overlay.photos`** : quand on change le thème ou la taille du texte, l'écran est recréé ; la carte est
   détruite d'abord, MapLibre vide son style, puis « Direction de la photo » se ferme et demande d'effacer son cône sur
   ce style vidé : `getSourceAs` lève `IllegalStateException`. `MapController` n'utilise plus que le style tant que la
   carte le tient (`isFullyLoaded`), pour toutes ses couches (les tracés, la mesure, les croquis… avaient le même
   risque) ; ce qui est demandé entre-temps est gardé et dessiné sur la carte suivante. Test :
   `PhotoDirectionRecreateTest` (panneau ouvert, style vidé comme par MapLibre, écran recréé : aucun problème
   signalé ; il vérifie d'abord que le style vidé lève bien l'exception).

**Question « Waypoints 24 »**, les boutons de « Nouveau waypoint » (et « Modifier le waypoint ») quand la police est
grande et que « Annuler », « Y aller » et « Enregistrer » ne tiennent pas sur une ligne (× 1,3, écran étroit). À la
taille normale, rien ne change : une seule ligne, comme validé. Aperçus à × 1,3 sur 320 dp, thème sombre :

- actuel : `img/16-actions-13-actuel.png` (« Enregi ») ;
- **a) (recommandée)** `img/16-actions-13-A.png` : « Y aller » et « Enregistrer » à droite sur la première ligne,
  « Annuler » en dessous, à droite (la règle de Material quand les boutons d'une fenêtre ne tiennent pas) ;
- b) `img/16-actions-13-B.png` : les trois l'un sous l'autre, sur toute la largeur : « Enregistrer », « Y aller »,
  puis « Annuler » centré.

### Essai de 5a6d9fa : carte détruite, « Partager », précision de la puce (2026-12-15, demande de la session maître)

Corrigé dans 211bd89 (0.4.924, CI 49485643994 verte).

1. **Carte détruite appelée sans fin** : la cause exacte n'a pas pu être reproduite ici (pas d'émulateur dans le
   conteneur). Ce que le code montre : les appels viennent du composant de position de MapLibre (rayon de précision à
   chaque position reçue, puis la caméra en « Suivi » : `jumpTo`, `getCameraValues`, `cancelTransitions`), que rien
   n'éteignait quand la vue était détruite ; le contrôleur gardait aussi la carte détruite. Désormais, juste avant la
   destruction de la vue, `MapController.detach()` éteint le composant de position, oublie la carte et son style, et
   ignore un rappel de MapLibre arrivé après ; la vue recréée rattache le contrôleur comme avant. Rien de visible ne
   change. Test : `MapViewTeardownTest` (le contrôleur est détaché avant que la vue soit détruite, une seule fois ;
   détaché, il ne donne plus ni position ni zone visible). La recette (densité 480 puis 420) est à refaire sur
   l'émulateur : 0 ligne attendue.
2. **« Partager » à moitié ouvert** : les feuilles « Partager », « Partager le waypoint », « Ajouter une photo » et
   « Nouvelle bibliothèque » s'ouvrent maintenant en entier, comme les autres feuilles de l'application (points, aller
   au départ, teinte, opérations). Le contenu et sa disposition ne changent pas : c'est la feuille des aperçus, ouverte
   jusqu'en haut quand elle est plus haute que la moitié de l'écran. Test : `LargeFontTest` (320 dp, × 1,3 : la
   dernière ligne finit au moins 48 dp au-dessus du bas ; il échoue sans la correction, la ligne finissait au bord de
   l'écran).
3. **Précision de la puce** : la puce lisait la dernière position du composant de position de MapLibre, qui peut être
   une position du réseau (± 75, ± 100 m) et qui vieillit pendant que la carte est couverte par la bibliothèque (au-delà
   de 2 min, la puce passe à « Centre de la carte »). Elle lit maintenant la dernière position reçue par l'application,
   celle dont la puce « ± » de la carte affiche la précision (`AltitudeService.lastFix`) ; celle du composant de
   MapLibre ne sert plus que de repli. Les photos prises sans position dans le fichier lisent la même. Test :
   `AltitudeServiceTest`.
4. **Carte noire puis la France entière après un changement de police** : non reproduit ici. C'est probablement lié au
   point 1 : la carte recréée démarrait pendant que l'ancienne recevait encore la caméra du « Suivi ». À revoir après
   la recette du point 1 sur l'émulateur, et à comparer avec 0.4.292 comme prévu.

### « Aller vers ce point » avec une autre application (2026-12-15, demande de l'utilisateur par la session maître)

Demande, mot pour mot : « Depuis le menu d'un waypoint, en sous choix de "Aller vers ce point" permet de choisir entre la
fonction Brouteur sur Toolmap ou une autre application (Google map, Waze, . . . .) Comme avec l'option "Ouvrir avec" ».
Aperçus seulement : aucun code avant le « oui » de l'utilisateur.

**Comment les aperçus sont faits.** Ce sont des rendus des vrais écrans de l'application (Robolectric, 411 dp, 2 px par
dp) : la fiche du waypoint, sa feuille de départ, les boutons, menus et textes du thème. Pour les variantes, un code
d'essai a été posé le temps des rendus, puis retiré : rien n'est poussé. Waypoint inventé (« Refuge du Pré ») ; la
position de départ est celle des autres rendus de ce dossier, aucune position réelle. La carte est un fond uni. Les
applications du menu (Google Maps, OsmAnd, Waze) sont écrites, sans leur logo ; sur le téléphone, la liste est celle
des applications installées qui savent ouvrir une position (`pointApps`, le code de « Ouvrir avec »).

**Barre des quatre menus.** La fiche et la feuille de départ couvrent aujourd'hui la barre, comme toute feuille qui
s'ouvre par-dessus la carte : rien ne passe dessous, et aucune variante n'y change rien. Les menus proposés s'ouvrent
au-dessus du bouton, dans la fiche.

Images (`img/`) ; chacune existe en `-jour`, `-nuit`, `-jour-13` et `-nuit-13` (texte × 1,3) :

- actuel : `17-aller-actuel-*.png` (la fiche) et `17-aller-actuel-depart-*.png` (la feuille de départ, ouverte par
  « Aller vers ce point ») ;
- **A (recommandée)**, bouton partagé : `17-aller-A-*.png`. « Aller vers ce point » reste le bouton de ToolMap : un
  toucher ouvre la feuille de départ, comme aujourd'hui. À sa droite, une petite flèche ▾ ouvre « Aller vers ce point
  avec » : ToolMap (par les chemins avec BRouter, ou à vol d'oiseau), puis les applications installées, puis « Autre
  application… » (la liste du téléphone, comme « Ouvrir avec »). Le choix vaut pour cette fois.
- **B**, dans la feuille de départ : `17-aller-B-*.png`. La fiche ne change pas. Sous « Partir », une ligne « Ouvrir
  dans une autre application » envoie le point comme « Ouvrir avec » (l'application retenue dans les réglages, sinon la
  liste du téléphone). Il faut deux touchers au lieu d'un, et BRouter calcule un chemin qui ne servira pas.
- **C**, menu au toucher : `17-aller-C-*.png`. Un toucher sur « Aller vers ce point » ouvre le même menu qu'en A, avec
  « Toujours ce choix » en bas. Coché, le bouton va droit à ce choix et le dit (« Aller vers ce point · Waze »,
  `17-aller-C-toujours.png`) ; un appui long rouvre le menu, et le réglage le défait. Sans « Toujours », ToolMap demande
  un toucher de plus qu'aujourd'hui.

Cas particuliers :

| | A (recommandée) | B | C |
|---|---|---|---|
| Une application est retenue dans « Ouvrir les positions avec » | Elle passe en tête du menu, « Retenue dans les réglages » (`17-aller-A-retenue.png`) ; le bouton reste celui de ToolMap | La ligne devient « Ouvrir dans Waze » (`17-aller-B-retenue.png`) | Elle passe en tête du menu ; « Toujours » retient le choix d'« Aller vers », à part (question 27) |
| Aucune application installée | Pas de flèche : le bouton est celui d'aujourd'hui (`17-aller-A-aucune.png`) | Pas de ligne | Pas de menu : le toucher ouvre la feuille de départ |
| Sans réseau | Une ligne en haut du menu : « Sans réseau : une autre application ne vous guide que si elle a ses cartes hors ligne. » ; ToolMap guide toujours, BRouter et les cartes étant sur le téléphone (`17-aller-A-sans-reseau.png`) | La même phrase sous la ligne (`17-aller-B-sans-reseau.png`) | La même ligne dans le menu (`17-aller-C-sans-reseau.png`) |

**Le lien envoyé.** Aujourd'hui « Ouvrir avec » donne à Waze son lien de guidage, et aux autres le point (`geo:`), que
Google Maps montre comme une épingle : il faut encore toucher « Itinéraire ». Pour « Aller vers », le même code
(`openPoint` et `PointLinks`, aucun second code) donnerait le lien de guidage aux applications qui en ont un, Google Maps
compris ; les autres recevraient le point. Question 26.

**Les autres « Aller vers ».** « Y aller » de « Nouveau waypoint », « Aller vers » d'un résultat de recherche, du centre
de la carte et d'un favori, « Aller vers ce membre » d'un membre du groupe, « Aller vers » de la fiche « Position
reçue ». Recommandation : le même bouton partout où il y a un bouton plein « Aller vers » (fiche, résultat de
recherche, favori, membre), avec le même menu et le même code. « Y aller » de « Nouveau waypoint » reste tel quel : sa
ligne de boutons est déjà juste à × 1,3 (question Waypoints 24), et la fiche du waypoint créé a le bouton. Le centre de
la carte a déjà « Ouvrir avec » dans son menu rapide : rien à ajouter. **Fiche « Position reçue »** (session « Sans
réseau », je n'y touche pas) : il lui faudrait le même bouton partagé, qui envoie la position reçue ; un membre qui
bouge serait envoyé tel qu'il était au moment du toucher, l'autre application ne le suit pas. Question 28.

**Questions** (la recommandée en premier) :

- **Waypoints 25**, la façon de choisir : a) **A, bouton partagé** : ToolMap d'un toucher comme aujourd'hui, la
  flèche ▾ pour une autre application ; b) B, une ligne « Ouvrir dans une autre application » dans la feuille de
  départ ; c) C, un menu à chaque toucher, avec « Toujours ce choix ».
- **Waypoints 26**, ce que reçoit l'autre application : a) **le guidage quand elle en a un** (Waze comme aujourd'hui,
  Google Maps à pied), le point sinon ; b) le point seulement, comme « Ouvrir avec ».
- **Waypoints 27**, retenir une application pour « Aller vers » : a) **non** : le menu à chaque fois, l'application
  retenue de « Ouvrir avec » en tête ; b) oui, un réglage « Aller vers un point avec » à part (Réglages ▸ Carte), qui
  vaut pour la flèche ▾ ou « Toujours » ; c) oui, le même réglage que « Ouvrir les positions avec ».
- **Waypoints 28**, les autres « Aller vers » : a) **le même choix sur les boutons pleins** (fiche du waypoint, résultat
  de recherche, favori, membre du groupe, « Position reçue » par la session « Sans réseau »), pas sur « Y aller » ni
  sur le centre ; b) la fiche du waypoint seulement ; c) partout, « Y aller » compris.

### Réponses du 15 décembre : Waypoints 24 codée, variante d de « Aller vers ce point » en aperçu

Réponses de l'utilisateur, mot pour mot (transmises par la session maître) : « Waypoints 24. boutons de « Nouveau
waypoint » en grand texte : b, l'un sous l'autre / Waypoints 25. « Aller vers ce point » avec une autre application :
pas de choix — d, remplace 'modifier' par ouvrir avec, met modifier dans le menu à 3 petit point / Waypoints 26. ce que
reçoit l'autre application : a, le guidage / Waypoints 27. retenir une application : c, le même réglage /
Waypoints 28. les autres « Aller vers » : a, boutons pleins ».

**Waypoints 24 b, codée** (0d51147, 0.4.925) : quand « Annuler », « Y aller » et « Enregistrer » ne tiennent pas en
entier sur une ligne, ils passent l'un sous l'autre sur toute la largeur, « Enregistrer », « Y aller », puis
« Annuler » centré, 13 dp entre deux boutons comme `img/16-actions-13-B.png` (mesuré sur le rendu sombre × 1,3 à
320 dp) ; à la taille normale, une seule ligne comme avant. Vaut pour « Nouveau waypoint » et « Modifier le waypoint »
(même fenêtre). Test : `LargeFontTest` (× 1,3 : l'un sous l'autre, entiers, même largeur, « Annuler » centré ; × 1,0 :
une ligne).

**Variante d, aperçu seulement** (aucun code avant le « oui »). Rendus des vrais écrans comme pour les questions 25 à
28, code d'essai retiré. Chaque image existe en `-jour`, `-nuit`, `-jour-13`, `-nuit-13`, à 411 dp et à 360 dp
(`-411-`, `-360-`) :

- actuel : `18-actuel-*` (la fiche) et `18-actuel-menu-*` (son menu ⋮ : Partager, Exporter, Masquer, Supprimer) ;
- **d** : `18-d-*`. Tuiles « Alerte de proximité », « Ouvrir avec », « Photo » (cette dernière seulement sans photo,
  comme aujourd'hui) ; « Aller vers ce point » garde le guidage de ToolMap. Menu ⋮ ouvert : `18-d-menu-*`,
  « Modifier » en tête, puis Partager, Exporter, Masquer, Supprimer. Rien ne passe sous la barre des quatre menus : la
  fiche la couvre comme aujourd'hui, le menu s'ouvre au-dessus du ⋮.

Ce que fait « Ouvrir avec » de la fiche, selon les réponses 26 a et 27 c :

- **une application retenue** dans Réglages ▸ Carte ▸ « Ouvrir les positions avec » (le réglage du point central) :
  elle s'ouvre tout de suite, sur le guidage vers le waypoint. La tuile garde « Ouvrir avec » (`18-d-411-*`) ou dit
  « Ouvrir dans Waze » (`18-d-retenue-nom-411-jour.png`, `-nuit-13`) : question 29 ;
- **aucune retenue** (« Demander à chaque fois », le réglage d'origine) : la liste du téléphone, comme « Ouvrir avec »
  du point central (applications qui ouvrent une position, et Waze) ;
- **aucune application installée** : le message du point central, « Aucune application ne sait ouvrir une position sur
  ce téléphone. » (`18-d-aucune-411-jour.png`, le message dessiné où Android le place), ou la tuile retirée
  (`18-d-aucune-masquee-411-jour.png`) : question 30 ;
- **sans réseau** : rien ne change dans la fiche, aucune image de plus (elle serait celle de `18-d-411-jour.png`).
  L'autre application reçoit le guidage et dit elle-même si elle n'a pas ses cartes ; « Aller vers ce point » de
  ToolMap guide toujours (BRouter et les cartes sont sur le téléphone).

Le guidage (26 a) : Waze reçoit déjà son lien de guidage ; Google Maps recevrait son lien de navigation
(`google.navigation:`), à pied ou en voiture (question 32) ; une application sans lien de guidage connu reçoit le point
(`geo:`). Un seul code, celui de « Ouvrir avec » (`openPoint`, `PointLinks`).

**Les autres « Aller vers » (28 a)**, ce qu'ils deviennent :

- **membre du groupe** : « Aller vers ce membre » est une tuile, à côté de « Voir sur la carte » et « Enregistrer sa
  trace ». « Ouvrir avec » irait dans son menu ⋮, au-dessus de « Retirer du groupe » (`18-membre-d-411-*`,
  `18-membre-d-360-*` ; actuel : `18-membre-actuel-411-*`) ; une quatrième tuile ne tient pas à 360 dp × 1,3 ;
- **résultat de recherche** : « Aller vers » est dans son menu ⋮ ; « Ouvrir avec » viendrait juste dessous (pas
  d'image : même menu, une ligne de plus) ;
- **fiche « Position reçue »** (session « Sans réseau », je n'y touche pas) : comme la fiche du waypoint, « Ouvrir
  avec » en tuile à côté de ses autres tuiles, la position envoyée étant celle reçue au moment du toucher ;
- **favori** : les favoris de ToolMap sont des ensembles de cartes (« Favori appliqué »), sans « Aller vers » : rien à
  changer ;
- le centre de la carte a déjà « Ouvrir avec » : question 31 sur ce qu'il envoie.

**Questions** (la recommandée en premier) :

- **Waypoints 29**, la tuile quand une application est retenue : a) **« Ouvrir avec », toujours** (le même mot que le
  point central ; l'application retenue s'ouvre sans liste) ; b) son nom, « Ouvrir dans Waze »
  (`18-d-retenue-nom-*`).
- **Waypoints 30**, sans application installée : a) **la tuile reste, le toucher donne le message du point central**
  (`18-d-aucune-411-jour.png` ; la fiche garde sa disposition) ; b) la tuile est retirée
  (`18-d-aucune-masquee-411-jour.png`).
- **Waypoints 31**, « Ouvrir avec » du centre de la carte : a) **garde le point**, comme validé en P14.8 (on y regarde
  un lieu ; Waze guide déjà) ; b) donne le guidage aussi, comme la fiche.
- **Waypoints 32**, Google Maps reçoit le guidage : a) **à pied** ; b) en voiture (le choix de Google Maps).
- **Waypoints 33**, « Ouvrir avec » du membre du groupe et du résultat de recherche : a) **dans leur menu ⋮**
  (`18-membre-d-*`) ; b) en tuile ou en bouton à côté de « Aller vers ».

### Nouvelle méthode du 16 décembre : tout est codé

L'utilisateur, le 2026-12-16 (transmis par la session maître) : « Changement du plan de travail, arrête de me posé
systématiquement des questions pour une version de l'app, code jusqu'à la fin en passant par tout les procédés classique
jusqu'aux tests par émulateur. Délivre moi une version debuggable avec la liste de ce qui a été fait/changer. Je
testerai sur mon téléphone et t'indiquerai les changements à faire ». Les questions ouvertes prennent la
recommandation : V3 a (variante d), Waypoints 29 a à 33 a.

Codé dans 78724ce (0.4.926), puis 49998a9 (0.4.927) pour la CI :

- **Fiche d'un waypoint** (variante d, `img/18-d-*.png`) : tuile « Ouvrir avec » à la place de « Modifier » ;
  « Modifier » en tête du menu ⋮ (Modifier, Partager, Exporter, Masquer, Supprimer). La tuile dit toujours « Ouvrir
  avec » (29 a) et reste sans application installée (30 a).
- **« Ouvrir avec »** (ADR-211) : l'application de Réglages ▸ Carte ▸ « Ouvrir les positions avec » s'ouvre
  directement (27 c) ; sinon la liste du téléphone. Waze reçoit son lien de guidage, Google Maps son lien de
  navigation à pied (26 a, 32 a), les autres le point. Dans la liste du téléphone, Waze et Google Maps n'apparaissent
  qu'une fois, avec le guidage. Sans application : le message du point central (30 a). Le centre de la carte garde le
  point (31 a). Le manifeste déclare Google Maps et son lien, sinon Android 11 et plus ne le laisserait pas voir.
- **Membre du groupe** : « Ouvrir avec » dans son menu ⋮, au-dessus de « Retirer du groupe », avec sa dernière
  position (33 a). **Résultat de recherche** : « Ouvrir avec » dans son menu ⋮, sous « Aller vers » (33 a).
- **Bouton « Nouveau »** de la liste « Traces et waypoints » : replié en (+), il se lit « Nouveau » (TalkBack ne lisait
  rien, essai de la 0.4.1212). Rien de visible ne change.
- **CI** : le run 49736224377 (78724ce) a échoué sans défaut du code : caches expirés, Maven Central a répondu 429 au
  jar Android de Robolectric. Robolectric prend maintenant le miroir de Google, comme Gradle (ADR-212) ; vérifié en
  vidant son dossier dans la session.

Tests, chacun échoue sans sa correction : `PointLinksTest` (liens), `PointAppsTest` (application retenue, liste sans
doublon, message, centre inchangé), `TracksScreensTest` (tuile et menu de la fiche), `ShareScreensTest` (menu d'un
membre), `SearchScreenTest` (menu d'un résultat), `LibraryCreateRenderTest` (bouton replié). `./gradlew check
assembleDebug` vert.

À voir sur un téléphone seulement : le guidage de Waze et de Google Maps (l'émulateur n'a pas Waze, et Google Maps n'y
est pas connecté).

La fiche « Position reçue » (session « Sans réseau ») prendra le même appel : `rememberPointGuide()` de
`map/PointApps.kt`, une tuile « Ouvrir avec » à côté de ses autres tuiles.

## Pour l'utilisateur : ce qui a changé

Ce que vous verrez sur votre téléphone, depuis la version d'avant ces travaux :

- Fiche d'un waypoint : une bande de photos sous le nom ; sans photo, une tuile « Photo ».
- Ajouter une photo à un waypoint : prendre une photo avec l'appareil du téléphone, ou en choisir dans la galerie.
- « Direction de la photo » : la direction de la prise de vue, lue à la boussole, dans la photo, ou réglée à la main ;
  « Garder la direction ».
- Carte : une petite pastille sur les waypoints qui ont des photos, et un cône dans la direction de chaque photo.
- Visionneuse : les photos en grand, en les faisant glisser de l'une à l'autre.
- La carte glisse au-dessus de la fiche d'un waypoint : le point reste visible.
- « Partager » et « Exporter » un waypoint : avec ses photos (fichier KMZ) ou sans.
- Groupe : la photo part avec le point envoyé au groupe ; « Garder » garde aussi la photo.
- Sauvegarde et restauration : les photos des waypoints sont dedans.
- « Traces et waypoints » : bouton « Nouveau » pour créer un waypoint (à votre position ou au centre de la carte), une
  trace, un itinéraire ou un dossier ; « Créer dans ce dossier… » depuis le menu d'un dossier.
- « Stockage hors ligne » : « Effacer une zone… » efface les tuiles d'un cadre que vous tracez sur la carte.
- « Téléchargements » : « Effacer ses tuiles » d'une zone terminée.
- Grand texte : les sous-titres des feuilles de photos et de partage se lisent en entier ; dans « Nouveau waypoint »,
  les boutons passent l'un sous l'autre quand ils ne tiennent pas sur une ligne.
- Les feuilles « Partager » et « Ajouter une photo » s'ouvrent en entier, plus rien sous la barre de gestes.
- « Nouveau waypoint » : la précision affichée est celle de la carte (± 5 m), plus des valeurs qui changent.
- Fiche d'un waypoint : « Ouvrir avec » à la place de « Modifier » ; « Modifier » est en tête du menu ⋮.
- « Ouvrir avec » d'un waypoint ouvre l'application choisie dans Réglages ▸ Carte ▸ « Ouvrir les positions avec », ou
  vous laisse choisir ; Waze et Google Maps démarrent le guidage jusqu'au point.
- Google Maps guide à pied (choix par défaut).
- La tuile dit « Ouvrir avec » même quand une application est choisie dans les réglages (choix par défaut).
- Sans application de cartes sur le téléphone, la tuile reste et un message le dit (choix par défaut).
- « Ouvrir avec » du centre de la carte ne change pas : il montre le point, sans guidage (choix par défaut).
- « Ouvrir avec » aussi dans le menu ⋮ d'un membre du groupe et d'un résultat de recherche (choix par défaut).
- Avec TalkBack, le bouton « Nouveau » replié en (+) se lit « Nouveau » (choix par défaut).

Code prêt pour l'essai : P41.14 et P41.15, variante d de « Aller vers ce point », Waypoints 29 a à 33 a, bouton « Nouveau » (49998a9, 0.4.927 ; CI 49740357676 verte sur c8a9c84, contrôle sur émulateur compris).

## État à l'arrêt (16/12/2026)

Arrêt demandé par l'utilisateur le 16/12/2026 (« Wrap up tout les sous session… écrit juste ou chaqu'un en est »),
transmis par la session maître. Aucun travail en cours au moment de l'arrêt : l'arbre de travail est propre, tout est
poussé.

**Dernier commit de code** : 49998a9 (0.4.927, `version.properties`). **Dernier commit** : b19588d (rapport seul),
run « CI » 49745545768 vert ; run 49740357676 vert sur c8a9c84 (même code), contrôle sur émulateur compris. Branche
`claude/brave-lamport-0fusmm`, privée (`.conception-privee` gardé), aucune release, rien dans `main`.

**Fini et vérifié** (tests unitaires et rendus ; CI verte) :

- P41.14.1 à P41.14.7, photos des waypoints : modèle et base version 4 (ADR-210), galerie, fiche, dialogue,
  visionneuse, appareil photo et « Direction de la photo », pastille et cônes de la carte, carte qui glisse au-dessus de
  la fiche, KMZ avec les photos (« Partager », « Exporter »), photo réduite dans le point du groupe, sauvegarde format 3.
- P41.15.1 à P41.15.3 : bouton « Nouveau » et feuille « Créer », « Effacer une zone… » du stockage, « Effacer ses
  tuiles » d'une zone téléchargée.
- Essais sur émulateur de la session maître, conformes : f22213d, 5a6d9fa puis 211bd89 (carte détruite plus appelée,
  feuilles ouvertes en entier, précision de la puce), 24 b dans la 0.4.1212 (boutons de « Nouveau waypoint »).
- Codé le 16/12 avec la nouvelle méthode (recommandations prises par défaut) : variante d de « Aller vers ce point »
  (« Ouvrir avec » dans la fiche, « Modifier » dans le ⋮), guidage Waze / Google Maps à pied (ADR-211), « Ouvrir avec »
  du membre et de la recherche, description « Nouveau », miroir de Robolectric en CI (ADR-212). Tests verts, CI verte ;
  **pas encore essayé sur l'émulateur par la session maître**.

**Commencé et non fini** : rien dans le code. Dans `docs/PLAN.md`, P41.14 et P41.15 restent 🔄 : leurs sous-tâches sont
codées, il ne manque que les essais listés ci-dessous.

**Reste à faire** :

1. Essai sur l'émulateur du code du 16/12 (49998a9) : fiche d'un waypoint (tuile « Ouvrir avec », menu ⋮), message
   sans application, ⋮ d'un membre et d'un résultat de recherche, TalkBack sur « Nouveau » replié.
2. Essai sur téléphone : guidage de Waze et de Google Maps (pas de Waze sur l'émulateur), appareil photo et boussole
   réels, envoi d'une photo entre deux téléphones (P41.14.6), sauvegarde et restauration avec photos sur un vrai
   téléphone.
3. Fiche « Position reçue » (session « Sans réseau ») : y ajouter la tuile « Ouvrir avec » par `rememberPointGuide()`
   de `app/src/main/kotlin/fr/toolmap/map/PointApps.kt` (28 a).
4. Lignes « Nouveautés » (section « Nouveautés » plus haut) à réunir avec les autres branches dans
   `app/src/main/assets/nouveautes.md` ; à compléter d'une ligne pour « Ouvrir avec ».
5. Passer P41.14 et P41.15 à ✅ dans `docs/PLAN.md` une fois les essais consignés au journal.

**Points bloqués** : aucun dans le code. Le guidage des autres applications et les capteurs réels ne se vérifient que
sur le téléphone de l'utilisateur.

**Pièges pour reprendre** :

- Lancer `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug`, puis `CI=true ./gradlew help` ;
  `docs/JOURNAL.md` entre dans l'APK : écrire l'entrée avant le dernier build, sinon la version ne correspond plus.
- Deux pushes rapprochés : le second annule le run « CI » du premier (`cancelled`) ; attendre le run du dernier commit.
- Robolectric : une fenêtre avec un champ de texte ne se stabilise pas au-delà de 320 dp (`LargeFontTest`,
  `LibraryCreateRenderTest` testent le dialogue sur 320 dp) ; dialogues et feuilles lisent la taille de police des
  ressources : passer par `LargeFont` de `app/src/test/kotlin/fr/toolmap/testing/RenderTheme.kt`.
- `openPoint` doit être appelé depuis une activité (`FLAG_ACTIVITY_NEW_TASK` sinon) ; dans un test, déclarer chaque
  application avec son propre `ApplicationInfo` (`PointAppsTest`).
- Un nouveau paquet ou schéma pour « Ouvrir avec » se déclare aussi dans `<queries>` du manifeste, sinon Android 11 et
  plus ne le voit pas.
- `MapController.detach()` (avant la destruction de la vue) est ce qui empêche les appels à la carte détruite ;
  `MapViewTeardownTest` le garde.
- Le cache Robolectric de la CI peut expirer : le script `scripts/gradle-init/cloud-mirror.init.gradle` donne le
  miroir de Google à Robolectric (ADR-212) ; ne pas le retirer.

Code prêt pour l'essai : P41.14 et P41.15, variante d de « Aller vers ce point », Waypoints 29 a à 33 a, bouton « Nouveau » (49998a9, 0.4.927 ; CI 49740357676 verte sur c8a9c84).
