# P41.14 et P41.15 — Questions pour l'utilisateur

Conception du 8 décembre 2026 : photos des waypoints et leur partage (A10), deux gestes de la bibliothèque (A13). Rien
n'est codé. Les images sont dans `docs/previews/p41-waypoints/img/` : écran de 411 × 914 dp, comme celui de l'émulateur,
dessiné sur les captures de l'application réelle (`docs/previews/p41-captures/`) ; « actuel » = l'écran d'aujourd'hui.
La page `docs/previews/p41-waypoints/index.html` les montre toutes, rangées par sujet (sections 1 à 15).
Spécifications : `docs/specs/waypoint-photos.md` et `docs/specs/library-create-purge.md`.

Pour chaque question, la première réponse est celle que je recommande. Une réponse peut être courte : « Q1 A, Q2 C… ».

**Choix du 9 décembre 2026** (transmis par la session maître) : Q1 à Q16 sont répondues. **Choix du 12 décembre 2026**
(3e page de choix) : Q17, Q17 bis, Q18, Q19 et Q20 le sont aussi ; vos réponses sont recopiées juste dessous. Sous
chaque question, la réponse est citée mot pour mot (« Réponse transmise ») et chaque variante est marquée « choisie » ou
« non retenue », comme dans `index.html` ; « (recommandée) » reste où je l'avais mis ; les notes datées disent ce qui a
changé depuis. Les aperçus et les spécifications suivent les réponses. V2, votre avis sur les images redessinées le 12
décembre pour ces choix (juste dessous), est répondue le même jour, sur la 5e page de choix : il ne reste aucune
question.

---

## Vos réponses du 2026-12-12

Transmises par la session maître, mot pour mot :

> Photos des waypoints, bibliothèque (A10, A13)\
> 17. ce que ToolMap garde : b, rien que le lien\
> 17 bis. dossier dans la galerie : a, album « ToolMap »\
> 18. cônes à partir du zoom 17 : a, au toucher, dès le zoom 17\
> 19. ce qu’écrit ToolMap dans la galerie : a, rien d’autre que la photo\
> 20. écran « Direction de la photo » : a, l’écran après chaque photo\
> V. images refaites après le 9 décembre : a, oui, c’est bon

Puis, sur la 5e page de choix, transmise de même :

> Waypoints V2. images redessinées pour 17 b : a, oui, c’est bon

Ce que j'en retiens (`docs/specs/waypoint-photos.md` suit ces choix) :

- Q17 : **B**, ToolMap ne garde que le lien vers l'original de la galerie, aucune copie. Je recommandais A, une copie
  réduite ; ce que B change au-delà de ce que disait la question est dans la note du 12 décembre, sous Q17.
- Q17 bis : **A**, l'album « ToolMap » (`DCIM/ToolMap`).
- Q18 : **A**, les cônes d'un waypoint quand on le touche, à partir du zoom 17 que dit l'application.
- Q19 : **A**, rien d'autre que la photo prise : ToolMap ne modifie jamais l'original.
- Q20 : **A**, l'écran « Direction de la photo » après chaque photo de l'appareil photo du téléphone.
- V : les 20 images refaites après le 9 décembre, jusqu'au commit d99b651, sont validées le 12 décembre. Deux d'entre
  elles ont changé depuis pour Q17 B, `07-qualite.png` et `14-sauvegarde-originaux.png` : elles reviennent dans V2.
- V2 : **A**, les images redessinées ou nouvelles du 12 décembre sont validées le même jour.

### V2. Les images redessinées le 12 décembre pour ces choix : bonnes ?

**Choix du 12 décembre : A.** Réponse transmise (5e page de choix) : « a, oui, c’est bon ».

À regarder dans `index.html`, sections 7, 8, 11, 12 et 14 (légendes « Changée le 12 décembre » et « Nouvelle le 12
décembre ») :

- redessinées pour Q17 B : `07-qualite.png` (à gauche, l'original de la galerie, 3840 px, au lieu de la copie de
  2048 px), `08-sauvegarde-A.png` et `14-sauvegarde-originaux.png` (la même image : la ligne « Photos » avec les
  originaux, 14,4 Mo ; 21,8 Mo en tout), `11-stockage-menu.png` et `12-purge-fin.png` (plus de ligne « Photos des
  waypoints » sous la jauge : dans l'histoire des aperçus, ToolMap ne garde lui-même aucune photo) ;
- nouvelles, des états que Q17 B rend réels : `14-galerie-effacee-B-visionneuse.png` (la visionneuse d'une photo effacée
  de la galerie : « Choisir de nouveau dans la galerie… », « Retirer du waypoint »), `14-reinstallee.png` (la fiche
  après une réinstallation de ToolMap, sauvegarde restaurée sans la ligne « Photos » : vignettes « Dans la galerie ») et
  `14-reinstallee-visionneuse.png` (sa visionneuse : « Ouvrir dans la galerie », « Choisir de nouveau dans la
  galerie… »).

Votre avis, sur toutes ensemble ou une à une :

- **A (recommandée) · choisie** : **oui, c'est bon** ; le code des écrans qu'elles montrent les suivra (visionneuse,
  sauvegarde, stockage : tâches P41.14.2 et P41.14.7 du rapport).
- **B · non retenue** : **à reprendre** : dites lesquelles, et ce qui ne va pas.

---

## Posées après les choix du 9 décembre, choisies le 12 décembre

### Q17. Une photo de la galerie : que garde ToolMap de son côté ?

**Choix du 12 décembre : B.** Réponse transmise : « b, rien que le lien ». Quand la question a été posée,
`07-qualite.png` et `08-sauvegarde-A.png` montraient la copie de A ; redessinées le 12 décembre, elles montrent
l'original (B).

À regarder : aujourd'hui, `08-sauvegarde-actuel.png` (la sauvegarde de ToolMap, sans photos) ; A :
`14-galerie-effacee-A.png`, `07-qualite.png` (colonne « Copie de ToolMap »), `08-sauvegarde-A.png` ; B :
`14-galerie-effacee-B.png`, `14-sauvegarde-originaux.png` ; C : `14-sauvegarde-originaux.png`,
`14-galerie-effacee-A.png` (pas d'image à part : voir C) ; pour toutes : `14-galerie.png`, `03-visionneuse.png`.

Votre réponse à Q4 : « pas de choix — Prise avec l'app photo du téléphone, donc dossier dans la gallerie ». La photo
prise depuis ToolMap est rangée dans la galerie (son dossier : Q17 bis), à sa pleine qualité : c'est l'original de votre
réponse à Q3, « b, l’original, 3 à 12 Mo » (dans les aperçus, 4000 × 3000 · 3,6 Mo). Tant qu'il est dans la galerie,
c'est lui que ToolMap montre en grand, partage et exporte, quelle que soit la réponse. Il peut en partir : effacé à la
main, ou retiré du téléphone par une application de sauvegarde en ligne qui « libère de l'espace ». « Retirer du
waypoint » ne l'efface jamais de la galerie.

- **A (recommandée) · non retenue** : une **copie réduite** dans ToolMap, 2048 px, 0,5 à 0,7 Mo (colonne « Copie de
  ToolMap » de `07-qualite.png`). C'est la taille de Q3 A, que vous n'avez pas choisie : la copie ne remplace pas
  l'original, elle sert aux vignettes, à la photo envoyée au groupe et en secours. Si l'original quitte la galerie, le
  waypoint garde sa photo, un peu moins nette (`14-galerie-effacee-A.png`). La sauvegarde de ToolMap ne contient **que
  ces copies**, jamais les originaux : 2,0 Mo pour 4 photos (`08-sauvegarde-A.png`) ; les originaux se sauvegardent avec
  la galerie (sauvegarde du téléphone, en ligne…). Je la recommande parce que le waypoint ne perd jamais sa photo et que
  la sauvegarde de ToolMap reste légère ; si vous voulez les originaux dans la sauvegarde de ToolMap, c'est B ou C.
- **B · choisie** : **rien** que le lien vers la galerie : aucune place prise en double. Si l'original quitte la
  galerie, la vignette dit « Effacée » et le cône disparaît (`14-galerie-effacee-B.png`). La sauvegarde de ToolMap lit
  les originaux dans la galerie : 14,4 Mo pour 4 photos au lieu de 2,0 (`14-sauvegarde-originaux.png`). Après une
  réinstallation de ToolMap, il ne lit plus ces originaux (il ne demande pas l'accès à toutes les photos du téléphone)
  et n'en a aucune copie : restaurée avec sa ligne « Photos », sa sauvegarde les lui rend, mais en Q19 A dans son
  dossier privé, alors que l'original est encore dans la galerie : chaque photo prend alors deux fois sa place, comme en
  C ; sinon, chaque vignette dit « Dans la galerie », sans la photo, le cône reste, et la visionneuse propose « Ouvrir
  dans la galerie » et « Choisir de nouveau dans la galerie… ».
- **C · non retenue** : une **copie entière** : rien ne se perd, mais chaque photo prend deux fois sa place sur le
  téléphone (3,6 Mo dans la galerie et 3,6 Mo chez ToolMap, dans les aperçus). Pas d'image à part, ses écrans sont déjà
  dessinés : la sauvegarde de ToolMap est celle de `14-sauvegarde-originaux.png`, 14,4 Mo pour 4 photos (21,8 Mo en
  tout), sa ligne « Photos » disant « 4 photos des waypoints », car elle lit les copies ; tant que l'original est dans
  la galerie, la visionneuse est `03-visionneuse.png`, comme en A et B ; s'il en part, c'est `14-galerie-effacee-A.png`
  avec une copie de 4000 × 3000 au lieu de 2048 × 1536, aussi nette que l'original ; après une réinstallation, rien ne
  manque.

*Note du 12 décembre* : B n'est pas la variante que je recommandais (A). Ce qu'elle change au-delà de ce que disait la
question (spécification, § 4.2, 4.3, 6, 7 et 11) :

- une photo choisie dans la galerie ne se lit que par un droit qu'Android garde pour ToolMap, en nombre limité (128
  jusqu'à Android 10, 512 ensuite ; le sélecteur de photos peut avoir sa propre règle, à vérifier) : au-delà, les plus
  anciennes passent « Dans la galerie », et « Choisir de nouveau dans la galerie… » les relie ; la question ne le disait
  pas ;
- une photo effacée de la galerie : sa visionneuse est dessinée (`14-galerie-effacee-B-visionneuse.png`), avec « Choisir
  de nouveau dans la galerie… » (elle reprend sa direction) et « Retirer du waypoint » ; partage, KMZ et groupe
  n'emportent que les photos que ToolMap lit encore ;
- après une réinstallation, sauvegarde restaurée sans la ligne « Photos » : les vignettes « Dans la galerie » et la
  visionneuse sont dessinées (`14-reinstallee.png`, `14-reinstallee-visionneuse.png`) ; une sauvegarde restaurée sur un
  autre téléphone ne retrouve pas la galerie : sans la ligne « Photos », la photo y est « Absente » ;
- la ligne « Photos » de la sauvegarde contient les originaux et reste cochée par défaut (Q11 A) : 14,4 Mo pour les 4
  photos des aperçus, 0,5 à 1 Go pour 100 photos ; la décocher donne une sauvegarde légère ;
- « Stockage hors ligne » ne compte que les images que ToolMap garde lui-même (photos reçues du groupe, images d'un KMZ
  importé, originaux restaurés) : dans l'histoire des aperçus, il n'en garde aucune, et la ligne « Photos des
  waypoints » quitte `11-stockage-menu.png` et `12-purge-fin.png`.

Ces images, redessinées ou nouvelles, attendent votre avis : V2, plus haut.

### Q17 bis. Les photos prises depuis ToolMap : dans quel dossier de la galerie ?

**Choix du 12 décembre : A.** Réponse transmise : « a, album « ToolMap » ».

À regarder : aujourd'hui, `14-galerie-actuel.png` (ToolMap ne met aucune photo dans la galerie) ; A : `14-galerie.png` ;
B : `14-galerie-B.png`.

Votre réponse à Q4 dit « dossier dans la gallerie », sans dire lequel, et se lit de deux façons : un dossier à part dans
la galerie (A), ou le dossier où l'appareil photo range ses photos (B). C'est ToolMap qui le choisit quand il prépare le
fichier que l'appareil photo remplit. Une photo choisie dans la galerie reste toujours où elle était (le panneau, dans
« Appareil photo »). Les schémas montrent la photo la plus récente d'abord, comme la galerie d'un téléphone.

- **A (recommandée) · choisie** : un album à elles, **« ToolMap »** (`DCIM/ToolMap`, `14-galerie.png`) : on retrouve
  d'un coup d'œil les photos des waypoints, sans les chercher parmi les autres. Selon l'application de sauvegarde en
  ligne, ce dossier peut être à cocher dans ses réglages : Google Photos, par exemple, prend d'office le dossier de
  l'appareil photo, les autres quand on les coche.
- **B · non retenue** : le dossier de **l'appareil photo** (`DCIM/Camera`, `14-galerie-B.png`) : les photos s'y mêlent
  aux autres, comme si on les avait prises hors de ToolMap, et partent avec elles dans la sauvegarde en ligne.

### Q18. Les cônes « à un certain zoom, 17 » : au toucher, ou dessinés d'office ?

**Choix du 12 décembre : A.** Réponse transmise : « a, au toucher, dès le zoom 17 ».

À regarder : aujourd'hui, `04-carte-actuel.png` (un waypoint est un disque, sans pastille ni cône) ; au-dessous du
zoom 17, dans les deux variantes : `04-cone-A.png` ; A : `04-cone-17-toucher.png`, `04-cone-A-choisi.png` ; B :
`04-cone-17-office.png`, à comparer à `04-cone-B.png`.

Votre réponse à Q5 : « a, pastille, cônes au toucher — Les côtes apparaise à un certain zoom, 17 », que je lis « les
cônes apparaissent à un certain zoom, 17 ». Au-dessous du zoom 17, dans les deux variantes, aucun cône : la pastille
seule, et la fiche s'ouvre sans cône (ses vignettes donnent la direction). « Zoom 17 » est celui que dit l'application
(la pastille d'échelle, touchée, l'écrit ; les curseurs de zoom des calques le comptent ainsi) : la carte dit 17 de 16,5
à 17,5, soit, à cette latitude, de 1:19 444 à 1:9 722 ; les cônes apparaissent donc dès 1:19 444. Les images sont à
1:10 527, l'échelle des captures (zoom 17).

- **A (recommandée) · choisie** : à partir du zoom 17, les cônes d'un waypoint **seulement quand on le touche**
  (`04-cone-17-toucher.png` : « Séracs » touché, « Aiguille du Midi » garde sa pastille) ; au repos, la carte de
  `04-cone-A.png`. C'est la lettre de votre réponse, « cônes au toucher », avec le zoom 17 en plus : la carte reste
  aussi lisible qu'aujourd'hui, et un cône ne se voit qu'avec la fiche de son waypoint, qui dit de quelle photo il
  s'agit.
- **B · non retenue** : à partir du zoom 17, **tous les cônes dessinés d'office**, sans toucher la carte
  (`04-cone-17-office.png`) ; toucher un waypoint fonce le cône de la photo choisie. C'est Q5 B, que vous n'avez pas
  retenue, à partir du zoom 17 seulement : l'image ne diffère de `04-cone-B.png` que par les deux pastilles et
  l'étiquette orange (qui n'est pas dans l'application). À ce zoom, l'écran couvre de 0,6 à 1,3 km de large : peu de
  waypoints, les cônes chargent peu la carte.

*Note du 9 décembre* : lettres inversées depuis la version précédente de cette question (commit 7ab9381), qui
recommandait les cônes d'office, en A.

### Q19. Ce que ToolMap écrit dans la galerie

**Choix du 12 décembre : A.** Réponse transmise : « a, rien d’autre que la photo ».

À regarder : aujourd'hui, `14-galerie-actuel.png` (ToolMap n'écrit rien dans la galerie) ; A : `15-ecrit-A.png` ; B :
`15-ecrit-B.png` ; C : `15-ecrit-C.png` (l'album « ToolMap » ouvert, et les détails de la photo 1, prise par un appareil
photo réglé pour ne pas noter le lieu, comme une galerie les montre). Cadres orange : ce que ToolMap ajoute ; notes
orange : les explications de l'aperçu, pas des textes de la galerie.

Au-delà de la photo prise, que l'appareil photo du téléphone écrit lui-même dans la galerie (Q4), ToolMap pourrait y
écrire trois choses que vos réponses ne disent pas :

1. dans l'original, la **direction et le lieu** de la prise de vue (données EXIF) : l'appareil photo n'écrit presque
   jamais la direction (certaines applications d'appareil photo l'écrivent), et le lieu seulement si son réglage le
   permet ;
2. dans l'album, les **images d'un KMZ importé** (dans les aperçus : celle du « Refuge du Requin », un point d'un KMZ
   importé avant la marche) ;
3. dans l'album, avec Q17 B, les **originaux rendus par une restauration** de la sauvegarde de ToolMap.

- **A (recommandée) · choisie** : **rien d'autre** que la photo prise (`15-ecrit-A.png`). L'original reste tel que
  l'appareil photo l'a écrit ; la direction et le lieu restent dans ToolMap, qui les écrit seulement dans les copies
  qu'il partage (Q12 A : « Photos et position », KMZ, « Partager cette photo »). Les images d'un KMZ importé et les
  photos restaurées restent dans le dossier privé de ToolMap. Ainsi, une photo partagée depuis la galerie, par une
  messagerie, ne dit où elle a été prise que si l'appareil photo l'a noté, selon votre réglage.
- **B · non retenue** : l'original intact, mais les images d'un KMZ importé et les photos restaurées **entrent dans
  l'album** (`15-ecrit-B.png` : l'image du « Refuge du Requin », en bas) : la galerie, ses autres applications et la
  sauvegarde en ligne les voient. Après une réinstallation, ToolMap ne voit plus ce qu'il avait mis dans l'album : une
  restauration y mettrait des doubles.
- **C · non retenue** : comme B, et ToolMap **écrit dans l'original** la direction et le lieu de la prise de vue
  (`15-ecrit-C.png`), même quand l'appareil photo est réglé pour ne pas noter le lieu : la galerie montre le lieu (les
  galeries courantes ne montrent pas la direction, qui reste dans le fichier), et la position part alors avec toute
  photo partagée depuis la galerie, pas seulement avec celles que partage ToolMap (Q12 A ne parlait que de celles-là).

Les trois écritures se choisissent aussi une à une (par exemple « Q19 : 2 oui, 1 et 3 non »).

*Note du 12 décembre* : avec Q17 B, une photo prise depuis ToolMap et rendue par une restauration après une
réinstallation revient dans le dossier privé de ToolMap, alors que l'original est encore dans l'album : elle prend deux
fois sa place sur le téléphone (Q17 B le disait ; spécification, § 11).

### Q20. Après une photo de l'appareil photo du téléphone : l'écran « Direction de la photo » ?

**Choix du 12 décembre : A.** Réponse transmise : « a, l’écran après chaque photo ».

À regarder : aujourd'hui, `01-fiche-actuel.png` (un waypoint n'a pas de photo) ; A : `02-direction.png` ; B :
`02-retour-B.png`, `03-visionneuse-menu.png` (« Régler la direction »).

Votre réponse à Q2 : « b, appareil du téléphone ». Le texte de B disait : « pas de direction (elle ne pourrait être lue
qu'au retour dans ToolMap, une fois le téléphone baissé : elle serait fausse). La direction se règle alors à la main,
photo par photo ». L'écran « Direction de la photo » est nouveau : il ne note pas la direction d'office ; il suit la
boussole dès qu'il s'ouvre, on vise de nouveau, exprès, ce que montre la photo, quelques secondes après l'avoir prise,
au même endroit, et « Garder la direction » la note.

- **A (recommandée) · choisie** : après chaque photo, l'écran **« Direction de la photo »** s'ouvre
  (`02-direction.png`) : la carte centrée sur le lieu de la prise de vue, au zoom 17 au moins, et le cône qui suit la
  boussole du téléphone pointé vers ce que montre la photo ; « Garder la direction » la note, un doigt sur le cône la
  règle à la main, ✕ garde la photo sans direction. Sans cet écran, une photo de l'appareil photo du téléphone n'a pas
  de cône tant qu'on n'a pas réglé sa direction à la main (sauf la rare application d'appareil photo qui l'écrit) ; avec
  lui, c'est un geste de quelques secondes, la vue encore sous les yeux.
- **B · non retenue** : la lettre de Q2 B : **pas d'écran** après la photo (`02-retour-B.png` : retour à la fiche, la
  photo 4 au bout de la bande, sans direction ni cône). La direction se règle plus tard, à la main, photo par photo : ⋮
  de la visionneuse ▸ « Régler la direction » (`03-visionneuse-menu.png`), qui ouvre le même écran, cône à tourner au
  doigt.

Dans les deux cas, une photo choisie dans la galerie n'a pas cet écran : elle garde la direction qu'elle porte (c'est
rare), sinon elle n'en a pas, et « Régler la direction » la lui donne.

*Note du 12 décembre* : seul l'état « Suit la boussole du téléphone » de l'écran est dessiné (`02-direction.png`) ; les
autres, « Réglée à la main », « Boussole à calibrer » et « Lue dans la photo », seront montrés en aperçu avant d'être
codés (rapport, § 7).

---

## Photos des waypoints

### Q1. Où montrer les photos dans la fiche d'un waypoint ?

**Choix du 9 décembre : A.** Réponse transmise : « a, bande de vignettes ».

À regarder : `01-fiche-actuel.png`, `01-fiche-A.png`, `01-fiche-A-sans-photo.png`, `01-fiche-B.png`, `01-fiche-C.png`,
`01-fiche-sombre.png` (A en thème sombre).

- **A (recommandée) · choisie** : une bande de vignettes sous le nom (trois photos et « Ajouter » tiennent sur l'écran,
  la bande défile au-delà), la direction de prise de vue écrite sur chaque vignette. Sans photo, la fiche garde sa
  hauteur et gagne une tuile « Photo » à côté d'« Alerte de proximité » et « Modifier ».
- **B · non retenue** : une grande photo en tête de la fiche (« 1 / 3 », glisser pour la suivante) : plus belle, mais la
  fiche monte et cache la carte.
- **C · non retenue** : une tuile « Photos · 3 » seulement : la fiche ne grandit pas, mais on ne voit aucune photo sans
  la toucher.

Dans les trois cas, la fiche reste posée sur la carte voilée, comme aujourd'hui, et la carte glisse pour garder le
waypoint et ses cônes visibles au-dessus de la fiche (aujourd'hui elle ne bouge pas) ; les liens d'un GPX importé
(« Fiche de l'abri », gardés mais jamais montrés aujourd'hui) s'affichent enfin, sous la description
(`01-fiche-A-sans-photo.png`).

### Q2. Quel appareil photo ?

**Choix du 9 décembre : B.** Réponse transmise : « b, appareil du téléphone ». Ce que devient ensuite la direction de
ces photos est Q20, plus haut : l'écran « Direction de la photo », choisi le 12 décembre (Q20 A).

À regarder : `02-ajout.png`, `02-ajout-C.png`, `02-viseur.png`, `02-viseur-calibrer.png`, `02-viseur-garder.png`,
`02-dialogue-actuel.png`, `02-dialogue.png`, `02-dialogue-clavier.png`.

- **A (recommandée) · non retenue** : l'appareil photo **dans ToolMap**. Il lit la boussole et note la direction de
  prise de vue au moment où l'on appuie : c'est ce qui permet de dessiner le cône sur la carte. Il est déjà dans
  l'application (lecture des QR codes) : rien à ajouter. Flash automatique, forcé ou coupé ; « Boussole à calibrer »
  quand elle est imprécise ; « Reprendre » ou « Garder » après chaque photo. Les photos peuvent être un peu moins belles
  que celles de l'appareil photo du téléphone (modes nuit et HDR propres à chaque fabricant).
- **B · choisie** : l'appareil photo **du téléphone** : ses meilleures photos, mais **pas de direction** (elle ne
  pourrait être lue qu'au retour dans ToolMap, une fois le téléphone baissé : elle serait fausse). La direction se règle
  alors à la main, photo par photo.
- **C · non retenue** : les deux : celui de ToolMap par défaut, et « Appareil photo du téléphone » en plus dans la
  feuille « Ajouter une photo » (`02-ajout-C.png`).

Dans tous les cas, « Choisir dans la galerie » est là aussi (jusqu'à 10 photos d'un coup, aucune permission demandée) ;
une photo de la galerie n'a de direction que si elle en porte une. Le dialogue du waypoint gagne un bloc « Photos » ;
il s'ouvre clavier sorti, comme aujourd'hui, et ses boutons restent visibles (`02-dialogue-clavier.png`).

### Q3. Quelle taille pour les photos gardées par ToolMap ?

**Choix du 9 décembre : B.** Réponse transmise : « b, l’original, 3 à 12 Mo ». L'original reste dans la galerie (Q4) ;
ToolMap n'en garde que le lien (Q17 B, choix du 12 décembre).

À regarder : `07-qualite.png` (colonne « Gardée par ToolMap » quand la question a été posée, puis « Copie de ToolMap » ;
redessinée le 12 décembre pour Q17 B, elle montre l'original de la galerie).

- **A (recommandée) · non retenue** : réduites à **2048 px** de grand côté (JPEG de bonne qualité) : 0,5 à 0,7 Mo par
  photo (482 Ko et 652 Ko pour les deux photos de l'image), 100 photos ≈ 50 à 70 Mo. Assez pour zoomer sur un panneau ou
  une trace d'animal.
- **B · choisie** : **l'original**, tel quel : 3 à 12 Mo par photo selon le téléphone, 100 photos ≈ 0,5 à 1 Go ; pleine
  qualité pour imprimer.
- **C · non retenue** : **1280 px** : environ 0,2 à 0,4 Mo par photo, plus léger, moins de détail quand on zoome.

*Note du 9 décembre* : la taille de A revient en Q17 A, pour une copie de secours gardée par ToolMap ; l'original, lui,
reste dans la galerie.

*Note du 12 décembre* : Q17 A n'est pas retenue ; ToolMap ne garde aucune copie, la taille de A ne sert plus.

### Q4. Les photos vont-elles aussi dans la galerie du téléphone ?

**Réponse du 9 décembre, sans choix.** Réponse transmise : « pas de choix — Prise avec l'app photo du téléphone, donc
dossier dans la gallerie ». La photo est rangée dans l'album « ToolMap » de la galerie (Q17 bis A, choisie le 12
décembre, `14-galerie.png`) ; la visionneuse le dit et l'ouvre (`03-visionneuse-menu.png` : « Ouvrir dans la galerie »
remplace « Enregistrer dans la galerie »). Q17, Q17 bis et Q19 sont choisies depuis, le 12 décembre.

À regarder : `03-visionneuse.png`, `03-visionneuse-menu.png`.

- **A (recommandée) · non retenue** : **non**, elles restent dans ToolMap (dossier privé de l'application, compris dans
  la sauvegarde de ToolMap) ; « Enregistrer dans la galerie » dans le menu de la visionneuse en copie une quand on le
  veut.
- **B · non retenue telle qu'écrite** : **toujours** : chaque photo prise est aussi copiée dans la galerie (album
  « ToolMap ») ; elle profite de la sauvegarde en ligne du téléphone, mais existe en deux exemplaires, et supprimer
  l'une ne supprime pas l'autre.

*Note du 9 décembre* : A contredit votre réponse, puisque la photo prise est dans la galerie. B non plus n'est pas
retenue telle qu'écrite : la photo est bien dans la galerie, mais c'est l'appareil photo qui l'y écrit, une seule fois,
et non une copie de celle de ToolMap ; ce que ToolMap en garde de son côté est Q17, son dossier Q17 bis.

### Q5. Quand dessiner la direction des photos (le cône) sur la carte ?

**Choix du 9 décembre : A.** Réponse transmise : « a, pastille, cônes au toucher — Les côtes apparaise à un certain
zoom, 17 » ; la note est Q18, plus haut (choix du 12 décembre : A, au toucher, dès le zoom 17).

À regarder : `04-cone-A.png`, `04-cone-A-choisi.png`, `04-cone-B.png`, `04-cone-C.png`.

- **A (recommandée) · choisie** : une petite **pastille d'appareil photo** sur les waypoints qui ont des photos ; leurs
  **cônes apparaissent quand on touche le waypoint** (celui de la photo affichée plus foncé), sous le voile de la fiche.
- **B · non retenue** : les cônes **toujours** dessinés : tout se voit d'un coup d'œil, mais la carte se charge vite.
- **C · non retenue** : **rien** tant qu'on ne touche pas le waypoint : rien ne dit qu'il a des photos.

Le cône garde la même taille à l'écran à tous les zooms ; son angle est celui de l'objectif.

### Q6. D'où part le cône ?

**Choix du 9 décembre : A.** Réponse transmise : « a, lieu de prise de vue ». Le lieu de la prise de vue est celui de
l'EXIF, sinon votre position au retour de l'appareil photo.

À regarder : `04-origine-A.png`, `04-origine-B.png` (photo du sommet prise depuis l'arête, à 180 m du waypoint).

- **A (recommandée) · choisie** : du **lieu où la photo a été prise**, quand le GPS le connaît ; un pointillé le relie
  au waypoint s'il en est à plus de 30 m. Sans ce lieu, le cône part du waypoint.
- **B · non retenue** : **toujours du waypoint** : plus simple, mais une photo prise de loin pointe alors à côté de ce
  qu'elle montre.

### Q7. Comment partager un waypoint et ses photos hors de ToolMap ?

**Choix du 9 décembre : A.** Réponse transmise : « a, feuille à quatre lignes ». Les photos qui partent sont les
originaux (Q3 B) ; une photo que ToolMap ne lit plus ne part pas (Q17 B).

À regarder : `05-partage-actuel.png`, `05-partage-A.png`, `05-partage-B.png`, `05-partage-C.png`.

- **A (recommandée) · choisie** : « Partager » ouvre une feuille à quatre lignes : **Photos et position** (pour une
  messagerie : les photos, le nom et les coordonnées en texte), **Fichier KMZ** (pour une application de cartes, avec
  les photos), **Fichier GPX** (sans les photos, comme aujourd'hui), **Envoyer au groupe** (seulement dans un groupe).
  Un waypoint sans photo garde le geste d'aujourd'hui.
- **B · non retenue** : des entrées dans le ⋮ de la fiche : « Partager (GPX) », « Partager les photos » et, dans un
  groupe, « Envoyer au groupe ».
- **C · non retenue** : un seul envoi qui contient tout (les photos, le GPX et un texte) par la feuille d'Android ;
  chaque application en garde ce qu'elle sait lire, d'une façon qui change de l'une à l'autre.

Aujourd'hui, « Envoyer au groupe » n'existe que depuis l'écran du partage (« Partager un des miens… », puis le
sélecteur « Partager dans le groupe ») : ce chemin reste dans les trois cas.

### Q8. Quel fichier pour un waypoint avec ses photos ?

**Choix du 9 décembre : A.** Réponse transmise : « a, fichier KMZ avec les photos ». Le KMZ pèse 10,8 Mo pour les
3 originaux d'« Aiguille du Midi » ; `05-partage-A.png` et `05-exporter.png` disaient 1,5 Mo quand la question a été
posée (des copies réduites, avant Q3 B).

À regarder : `05-partage-A.png` (ligne « Fichier KMZ »), `05-exporter.png`, `09-bibliotheque-ligne.png`.

- **A (recommandée) · choisie** : **KMZ** (Google Earth et la plupart des applications de cartes ouvrent ce format ; les
  photos sont dans le fichier et s'affichent dans la bulle du point). ToolMap relit ses propres KMZ avec les photos et
  leur direction. « Exporter » de la fiche propose KMZ ou GPX quand il y a des photos ; dans la bibliothèque, le ⋮ des
  lignes et des dossiers garde « Exporter en GPX… » et gagne « Exporter en KMZ… ».
- **B · non retenue** : **GPX + photos dans un .zip** : le GPX est lu partout, mais presque aucune application ne suit
  ses liens vers les photos.
- **C · non retenue** : les deux, au choix au moment d'exporter.

### Q9. Avec le groupe : quelle photo envoyer ?

**Choix du 9 décembre : A.** Réponse transmise : « a, petite photo dans le point ». La photo envoyée est tirée de
l'original (Q17 B) ; les mesures de `07-qualite.png` en partaient déjà.

À regarder : `06-groupe-actuel.png`, `06-groupe-A.png`, `06-groupe-B.png`, `06-groupe-recu-actuel.png`,
`06-groupe-recu.png`, `07-qualite.png` (deux vraies photos de paysage réduites par la règle de l'application).

- **A (recommandée) · choisie** : une **photo réduite**, dans le point lui-même (moins de 12 Ko) : 480 px pour les deux
  photos, en qualité 40 au lieu de 50 pour le feuillage de la plantation de thé (une texture plus fine, de l'herbe,
  descend à 240 px) ; assez pour reconnaître un lieu ou un obstacle, pas pour lire un panneau de loin. Rien à changer
  sur le serveur ; un membre qui n'a pas encore mis ToolMap à jour voit le waypoint sans la photo. « Garder dans mes
  waypoints » garde la photo (et le symbole, que l'on perd aujourd'hui).
- **B · non retenue** : une photo de **bonne qualité** (1280 px, ≈ 115 Ko pour le lac, 186 Ko pour la plantation de thé)
  envoyée en 10 à 16 messages : nouveau type de message, invisible pour les membres qui n'ont pas mis ToolMap à jour, et
  10 à 16 fois plus de données relues par chaque téléphone à chaque connexion.
- **C · non retenue** : **pas de photo** dans le groupe : seulement le partage hors de ToolMap (Q7).

### Q10. Combien de waypoints avec photo chaque membre peut-il avoir dans le groupe ?

**Choix du 9 décembre : A.** Réponse transmise : « a, 10 par membre ».

À regarder : rien (limite technique). Chaque point avec photo pèse ≈ 17 Ko sur le serveur, relus par tous les
téléphones à chaque connexion ; au-delà de 8 Mo en tout, le groupe ne se lit plus (vers 480 points avec photo).

- **A (recommandée) · choisie** : **10 par membre** à la fois (20 membres × 10 = 3,4 Mo). Au-delà : « Déjà 10 photos
  dans le groupe : retirez-en une, ou envoyez sans photo. »
- **B · non retenue** : **5 par membre** : plus léger sur un réseau faible, vite atteint pendant une sortie.
- **C · non retenue** : pas de limite par membre, **200 pour tout le groupe** : un seul membre peut tout prendre.

### Q11. Les photos dans la sauvegarde de ToolMap ?

**Choix du 9 décembre : A.** Réponse transmise : « a, ligne « Photos » à part » ; avec Q17 B, elle contient les
originaux (14,4 Mo pour 4 photos, `08-sauvegarde-A.png`, redessinée le 12 décembre).

À regarder : `08-sauvegarde-actuel.png`, `08-sauvegarde-A.png`, `08-sauvegarde-B.png`.

- **A (recommandée) · choisie** : une ligne **« Photos »** à part dans « Données et réglages », cochée : on peut la
  décocher pour une sauvegarde légère. La jauge montre leur part, de la même couleur que dans « Stockage hors ligne ».
- **B · non retenue** : les photos comptent dans « Traces et waypoints » : pas de ligne en plus, mais pas de sauvegarde
  légère possible.

Dans les deux cas, une version d'avant qui ouvre une sauvegarde avec des photos demande de mettre l'application à jour
au lieu de dire que le fichier n'est pas une sauvegarde ToolMap.

### Q12. Les photos partagées hors de ToolMap gardent-elles leur position ?

**Choix du 9 décembre : A.** Réponse transmise : « a, oui, avec leur position ». « Enregistrer dans la galerie »
n'existe plus : la photo y est déjà (Q4).

À regarder : rien. Une photo prise par ToolMap porte, dans le fichier, la date, la position et la direction
(données EXIF, que lisent les galeries et les applications de cartes).

- **A (recommandée) · choisie** : **oui**, dans « Photos et position », le KMZ, « Partager cette photo » et
  « Enregistrer dans la galerie » : la photo d'un waypoint sert à dire où il est, et le waypoint partagé le dit déjà.
  Jamais dans le groupe (la photo y est réencodée, sans ces données).
- **B · non retenue** : **retirée** des photos qui sortent de ToolMap ; la position ne part que dans le texte ou le
  fichier du waypoint.

*Note du 9 décembre* : A cite encore « Enregistrer dans la galerie », retiré depuis (Q4). Et la photo est maintenant
prise par l'appareil photo du téléphone (Q2 B) : son fichier porte la date, la position selon le réglage de l'appareil
photo, presque jamais la direction ; ToolMap écrit la position et la direction dans les copies qu'il partage (« Photos
et position », KMZ, « Partager cette photo »), et dans l'original de la galerie seulement en Q19 C.

*Note du 12 décembre* : Q19 A est choisie ; ToolMap n'écrit jamais dans l'original de la galerie.

---

## Bibliothèque

### Q13. Comment créer une trace, un itinéraire ou un waypoint depuis la bibliothèque ?

**Choix du 9 décembre : A.** Réponse transmise : « a, bouton « Nouveau » + feuille ».

À regarder : `09-bibliotheque-actuel.png`, `09-bibliotheque-A.png`, `09-bibliotheque-A-creer.png`,
`09-bibliotheque-A-replie.png`, `09-bibliotheque-A-fin.png`, `09-bibliotheque-dossier-actuel.png`,
`09-bibliotheque-dossier.png`, `09-bibliotheque-dossier-creer.png`, `09-bibliotheque-ligne-actuel.png`,
`09-bibliotheque-ligne.png`, `09-bibliotheque-vide.png`, `09-bibliotheque-sombre-actuel.png`,
`09-bibliotheque-sombre.png`, `09-bibliotheque-B.png`, `09-bibliotheque-C.png`.

- **A (recommandée) · choisie** : un bouton **« Nouveau »** en bas à droite, comme « Nouvelle zone » des
  Téléchargements ; il ouvre une feuille « Créer » : Nouveau waypoint, Nouveau tracé (dessiné sur la carte), Nouvel
  itinéraire, Nouveau dossier. « + Nouveau dossier » passe dans cette feuille. Comme tout bouton flottant, il passe sur
  la ligne du bas ; il se replie en (+) dès qu'on fait défiler la liste, et la fin de la liste remonte au-dessus de
  lui : chaque ligne, son œil et son ⋮ peuvent venir au-dessus du bouton. Dans le ⋮ d'un dossier, « Nouveau
  sous-dossier » devient « Créer dans ce dossier… » (même feuille, ce qui est créé va dans le dossier).
- **B · non retenue** : un **« + »** dans la barre du haut : rien ne bouge dans la liste, mais les compteurs du titre se
  coupent.
- **C · non retenue** : « + Nouveau dossier » devient **« + Nouveau… »** : rien ne bouge, mais il disparaît quand on
  fait défiler la liste.

Une trace ou un itinéraire s'ouvrent sur la carte, en mode dessin, comme aujourd'hui depuis la carte.

### Q14. Un waypoint créé depuis la liste : à quelle position ?

**Choix du 9 décembre : A.** Réponse transmise : « a, position, sinon centre ».

À regarder : `10-waypoint-liste.png`, `10-waypoint-liste-centre.png`, `10-waypoint-liste-B.png`,
`10-waypoint-liste-C.png`, `10-waypoint-enregistre.png`.

- **A (recommandée) · choisie** : **votre position** si le GPS en a une récente (moins de 2 minutes), sinon **le centre
  de la carte** ; une pastille le dit et se touche pour passer de l'une à l'autre. Les coordonnées restent modifiables.
- **B · non retenue** : toujours **le centre de la carte** (sa dernière vue).
- **C · non retenue** : toujours **votre position** ; sans GPS, on attend la position ou on saisit les coordonnées.

Dans les trois cas, « Enregistrer » laisse sur la liste, le waypoint nouveau en vue, avec « Waypoint enregistré. » et
« Voir sur la carte ».

### Q15. Effacer les tuiles enregistrées d'une zone précise : par où ?

**Choix du 9 décembre : A.** Réponse transmise : « a, deux entrées ».

À regarder : `11-stockage-actuel.png`, `11-stockage-menu.png`, `12-zone-actuel.png`, `12-purge-A.png`,
`12-purge-confirmation.png`, `12-purge-effacement.png`, `12-purge-compactage.png`, `12-purge-fin.png`,
`12-hors-ligne-actuel.png`, `12-purge-B.png`, `12-hors-ligne-B.png`, `13-telechargements-actuel.png`,
`13-telechargements-menu.png`.

- **A (recommandée) · choisie** : **deux entrées**. Dans « Stockage hors ligne », le ⋮ d'une carte gagne « Effacer une
  zone… » : on cadre la zone sur la carte (même cadre qu'« Enregistrer une zone »), la feuille dit le poids et le nombre
  de tuiles, les zooms et les cartes touchées, puis on confirme ; l'effacement se suit sur le bouton. Dans
  « Téléchargements », le ⋮ d'une zone terminée gagne « Effacer ses tuiles » : pas de cadre à régler ; les tuiles d'une
  autre zone terminée restent. L'outil de la page Hors ligne garde son nom, « Enregistrer une zone ».
- **B · non retenue** : **un seul outil** nommé « Zone hors ligne », avec un choix Enregistrer | Effacer sous son
  bandeau ; l'entrée de la page Hors ligne devient « Zone hors ligne · Enregistrer ou effacer les tuiles d'une zone ».
- **C · non retenue** : **A et B**.

Des cartes qui partagent les mêmes tuiles les perdent ensemble : la feuille et la confirmation le disent.

### Q16. Effacer une zone : de quelle couleur, le cadre et le bouton ?

**Choix du 9 décembre : A.** Réponse transmise : « a, pétrole, comme le reste ».

À regarder : `12-purge-A.png`, `12-purge-A-rouge.png`, `12-purge-confirmation.png`.

- **A (recommandée) · choisie** : **pétrole**, comme « Enregistrer la zone » et toutes les confirmations de
  l'application (y compris « Tout effacer ») : la confirmation, qui dit ce qui part, suffit à prévenir.
- **B · non retenue** : **rouge** : cadre, poignées, curseur et bouton en rouge, pour qu'on ne confonde pas avec
  « Enregistrer une zone » ; ce serait le premier bouton rouge de l'application.
