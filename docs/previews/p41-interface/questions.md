# Mode nuit rouge (A7) et premier lancement guidé (A12) : vos choix

Conception du 2026-12-08, **en attente de vos choix**. Rien n'est codé.

Vos mots du 2026-12-08 : « A7 Mode nuit rouge : à faire » ; « A12 Premier lancement guidé : à faire — Avec auto
suppressions du tuto poir garder de la place ».

Aperçus : `nuit-rouge.html` et `accueil.html` (à ouvrir dans un navigateur ; `#q1-a`, `#q6-a-3`… à la fin de l'adresse
n'en montrent qu'un) et les images de `img/`. Les écrans « actuel » sont des **captures de l'application réelle** (0.4.293
sur l'émulateur, 411 dp de large, à Chamonix ou au centre de la France par défaut, selon la capture : liste dans
`rapport.md`, § 13, point 15) ; les écrans proposés sont posés sur ces captures, à la même taille. Seule
la trace d'exemple des images `q1-*` est ajoutée, dessinée comme ToolMap dessine une trace. Les images `rendu-*` sont des
rendus du code (360 dp de large, sans carte), gardés pour mémoire.

Pour chaque question, la réponse recommandée est la première (a). Répondre « tout en a » suffit si elle vous convient.

## Sans question

- Le rouge couvre tout ce que dessine ToolMap : carte, traces, point de position, menus, boîtes de dialogue, icônes,
  images. Il ne peut pas toucher ce que dessine le téléphone lui-même : clavier, notifications, fenêtres d'autorisation,
  feuille de partage d'Android, choix des fichiers (question 4 pour les barres du haut et du bas).
- Pendant le rouge, ToolMap prend ses couleurs sombres, même si le téléphone est en thème clair : sous le rouge, le blanc
  des menus deviendrait le rouge le plus vif (images `q2-actuel-clair`, aujourd'hui en thème clair, et `q2-piege-clair`).
  Le rouge éteint, votre thème revient.
- « Garder l'écran allumé sur la carte » et « Afficher par-dessus l'écran verrouillé » (Réglages ▸ Affichage) restent
  tels quels ; ils servent aussi la nuit, et l'aide du mode les cite.
- L'accueil ne s'impose jamais : « Passer » le ferme d'un toucher à chaque étape, et chaque étape peut rester sans choix.
  Les autorisations restent aussi demandées au moment où une fonction en a besoin, comme aujourd'hui.

## Mode nuit rouge

**1. Comment la carte passe en rouge**
- **a (recommandé) : la carte reste assombrie sous le rouge (votre réglage actuel, 60 %), et les traces passent en trait
  clair bordé de noir.** Le relief se lit à l'endroit, l'écran éclaire peu (image `q1-a`). Sans l'éclaircissement, la
  trace rouge par défaut devient aussi sombre que la carte et disparaît presque (image `q1-piege`).
- b : la carte en négatif : fond sombre et traits clairs, comme une carte du ciel ; mais l'ombrage du relief s'inverse,
  les versants éclairés deviennent sombres (image `q1-b`).
- c : la carte pleine : la plus lisible, mais c'est elle qui éclaire le plus les yeux (image `q1-c`).

Aujourd'hui : image `q1-actuel` (capture, « Mode nuit » à 60 %, avec la trace d'exemple).

> **Votre réponse du 2026-12-08, mot pour mot :** la carte en rouge : B, carte en négatif

Retenu : **b**, la carte en négatif. La spec et les aperçus suivent ce choix ; `q1-a` et `q1-c` restent, marqués « non retenu ».

**2. Comment allumer et éteindre le rouge**
- **a (recommandé) : le même interrupteur « Mode nuit » du menu ; ce qu'il fait (« Carte sombre » ou « Tout en rouge »)
  se choisit une fois dans Réglages ▸ Affichage, « Tout en rouge » par défaut.** Le menu ne grandit pas (images `q2-a`
  rouge allumé, `q2-a-off` éteint, `q2-reglages`).
- b : trois choix dans la ligne du menu, « Non · Rouge · Carte sombre », d'un toucher ; la ligne passe de 56 à 84 dp
  (image `q2-b`). « Carte sombre » y tient de justesse : avec « Mode gants » (texte agrandi de 20 %), il serait coupé.
- c : une deuxième ligne « Écran rouge » (« Garde la vision de nuit ») dans le menu, avec son interrupteur ; le menu
  grandit d'une ligne (image `q2-c`).

Aujourd'hui, captures : `q2-actuel` (le menu, « Mode nuit » allumé, thème sombre), `q2-actuel-clair` (le même menu en
thème clair) et `q2-reglages-actuel` (Réglages ▸ Affichage).

> **Votre réponse du 2026-12-08, mot pour mot :** allumer et éteindre le rouge : A, le même interrupteur, choix dans Réglages

Retenu : **a**. L'image `q2-reglages` est refaite selon les réponses 1 et 3 : sans la sortie au lever du soleil, et un seul curseur à la fois (§ « Ce que montre chaque image »).

**3. Sortir du rouge tout seul**
- **a (recommandé) : le rouge s'éteint au lever du soleil qui suit son allumage, là où vous êtes ; réglage « Quitter le
  rouge au lever du soleil », allumé d'office** (image `q2-reglages`). Sinon, un rouge oublié la veille donne au matin un
  écran rouge et sombre, illisible en plein jour. Un rouge allumé en plein jour (dans une tente, par exemple) reste allumé
  jusqu'au lever suivant.
- b : la même chose, mais le réglage est éteint d'office.
- c : en plus, le rouge s'allume tout seul au coucher du soleil (s'il était choisi la veille).
- d : jamais d'automatisme.

> **Votre réponse du 2026-12-08, mot pour mot :** sortir du rouge tout seul : D, jamais d’automatisme

Retenu : **d**. Le rouge ne s'allume ni ne s'éteint jamais seul ; le réglage « Quitter le rouge au lever du soleil » est retiré de la conception.

**4. Les barres du téléphone (heure, batterie en haut, trait ou boutons en bas)**
ToolMap ne peut pas les mettre en rouge : leurs icônes gardent leurs couleurs.
- **a (recommandé) : elles sont masquées sur tous les écrans tant que le rouge est allumé** (aujourd'hui, seulement sur la
  carte, par vos réglages) ; un balayage depuis le bord les rappelle un instant (image `q4-a`).
- b : laissées comme aujourd'hui : sur Réglages, les listes, etc., l'heure, les icônes et le trait du bas gardent leurs
  couleurs (image `q4-b`).

> **Votre réponse du 2026-12-08, mot pour mot :** les barres du téléphone : A, masquées pendant le rouge

Retenu : **a**.

**5. La luminosité de l'écran pendant le rouge**
- **a (recommandé) : celle du téléphone par défaut, avec un curseur dans Réglages ▸ Affichage pour la baisser jusqu'au
  minimum du téléphone** (image `q2-reglages`).
- b : toujours au minimum du téléphone pendant le rouge.
- c : pas de réglage : celle du téléphone.

> **Votre réponse du 2026-12-08, mot pour mot :** la luminosité pendant le rouge : A, celle du téléphone, curseur pour baisser

Retenu : **a**.

**12. Les textes pendant le rouge** (ajoutée après coup : elle garde son numéro pour ne pas changer les autres)
Sous le rouge, un texte ne garde que sa luminosité : sur le fond sombre des menus, le rouge le plus vif plafonne à
4,96:1 de contraste ; le repère pour un texte courant est 4,5:1. Chiffres calculés depuis les couleurs du thème sombre
(`Theme.kt`) passées par la matrice, et retrouvés à 0,01 près sur les images `q12-a` et `q12-b`. Aujourd'hui, sur le
fond du menu, les titres sont à 4,10:1 et les deuxièmes lignes (« Position, échelle, GPS ») à 2,85:1 ; « Version », sur
le bandeau du haut, à 3,0:1 ; les tuiles à 3,8:1 ; dans les boîtes de la carte, 4,1:1 pour les valeurs et 2,8:1 pour
« 100 km » ou « ↑ 990 m ». Sans le rouge, ces deuxièmes lignes sont à 8:1.
- **a (recommandé) : pendant le rouge, titres, icônes et tuiles en blanc, deuxièmes lignes en #F2F2F2 : 4,96:1 et
  4,51:1 sur le fond du menu.** Les deuxièmes textes posés sur un fond plus clair restent un peu sous 4,5:1 :
  « Version » sur le bandeau à 4,28:1, « 100 km » à 4,49:1 et « ↑ 990 m » à 4,47:1 dans les boîtes. Seuls les textes
  et les icônes s'éclaircissent ; la carte, le turquoise et les fonds ne changent pas (image `q12-a`).
- b : les couleurs du thème sombre telles quelles, comme sur toutes les autres images en rouge (image `q12-b`).
- c : tout en blanc : au moins 4,59:1 partout (les tuiles), bandeau et boîtes compris, mais plus de différence entre
  titres et deuxièmes lignes (pas d'aperçu).

> **Votre réponse du 2026-12-08, mot pour mot :** les textes pendant le rouge : B, couleurs telles quelles

Retenu : **b**. Rien n'est éclairci pendant le rouge : les textes gardent les couleurs du thème sombre (contrastes ci-dessus).

## Premier lancement guidé

**6. La forme de l'accueil**
- **a (recommandé) : trois panneaux sur la carte, posés comme celui d'« Enregistrer une zone ».** Le panneau prend la
  place de la barre du bas et des boutons + − ; les boîtes et l'anneau du centre restent. La carte choisie s'affiche
  aussitôt derrière, la position accordée amène la carte sur vous, et la zone à enregistrer se voit sur le terrain avant
  de la télécharger (images `q6-a-1` en thème sombre, `q6-a-1-clair` en thème clair, `q6-a-2`, `q6-a-3`).
- b : trois pages entières, comme beaucoup d'applications ; la carte n'apparaît qu'à la fin et la zone ne se voit pas
  (images `q6-b-1`, `q6-b-2`, `q6-b-3`).
- c : une seule page avec les trois sujets et un bouton « Commencer » ; plus dense (textes raccourcis), la zone ne se
  voit pas non plus (image `q6-c`).

Aujourd'hui, captures d'une installation neuve : `q6-actuel` (thème clair) et `q6-actuel-sombre` (thème sombre) : la
France sur OpenStreetMap, sans un mot.

> **Votre réponse du 2026-12-08, mot pour mot :** la forme de l’accueil : pas de choix — Prépare plutôt un petit tuto guider des grandes fonctionnalité, toujours avec l'option skip tout. Descriptif simple, juste de simple surbrillance/ flèche ou surlignement de où est quoi. L'impression de carte, le partage de position, les cartes selon l'altitude. Tout ce qui est unique à notre app

Aucune forme retenue : l'accueil devient un tuto guidé des fonctions propres à ToolMap (`tuto.html`, questions 13 à 16).

**7. L'ordre des écrans**
- **a (recommandé) : la carte, puis les autorisations, puis la zone autour de vous** (images `q6-a-1`, `q6-a-2`,
  `q6-a-3`, dans cet ordre). La zone se place sur votre position, qu'on vient d'autoriser.
- b : la carte, la zone, puis les autorisations (l'ordre de la proposition) : la position serait demandée au moment de
  la zone. Pas d'aperçu : les mêmes panneaux, le deuxième et le troisième échangés.

> **Votre réponse du 2026-12-08, mot pour mot :** l’ordre des écrans : pas de choix

Sans objet : le tuto ne demande aucune autorisation et n'enregistre aucune zone.

**8. La zone autour de vous**
- **a (recommandé) : un carré de 10 km de côté par défaut (5, 10 ou 20 km au choix), la carte choisie telle qu'elle
  s'affiche à chaque zoom, jusqu'au détail du 1:25 000 (zoom 16), pentes comprises : ≈ 34 Mo pour « Rando été »**
  (image `q6-a-3`).
- b : 5 km de côté par défaut (≈ 10 Mo).
- c : 20 km de côté par défaut (≈ 127 Mo).
- d : 10 km de côté, mais sans la couche des pentes (≈ 17 Mo).

Poids estimés à 20 Ko la tuile, pour un carré centré sur Chamonix : 10 km = 1698 tuiles. C'est l'estimation de ToolMap
tant que la carte a moins de 20 tuiles enregistrées ; ensuite, il prend leur taille moyenne (33 Ko la tuile dans la
capture d'« Enregistrer une zone ») : ces poids sont des ordres de grandeur. Le vrai poids s'affiche avant d'enregistrer,
avec la place libre du téléphone.

OpenStreetMap et OpenTopoMap limitent un téléchargement à 1500 tuiles (règle de leurs serveurs, déjà appliquée par
ToolMap) : une taille qui dépasse cette limite est grisée, avec la raison écrite dessous. Avec OpenStreetMap seul,
20 km font 3172 tuiles : grisé (image `q6-a-3`). Avec « Rando été », 20 km reste permis : OpenStreetMap et OpenTopoMap
n'y donnent que les petits zooms (9 tuiles), et l'IGN n'a pas de limite. Hors de France, la carte conseillée est souvent
OpenTopoMap (question 9) : 20 km y est grisé, 5 et 10 km restent permis.

> **Votre réponse du 2026-12-08, mot pour mot :** la zone autour de toi : pas de choix — A passer

Sans objet : le tuto n'enregistre aucune zone ; la question n'est donc pas reposée.

**9. Les cartes conseillées selon le pays**
- **a (recommandé) : le pays du réseau mobile, sinon de la carte SIM, sinon de la langue du téléphone, sans aucune
  autorisation ; « Changer » toujours visible** (image `q6-a-1`).
- b : le pays de la position, une fois la position autorisée (exact, mais seulement après l'étape des autorisations).
- c : pas de détection : la France d'office, les autres pays sous « Changer ».

Cartes conseillées proposées :

| Pays | Conseillée | Autres choix |
|---|---|---|
| France | Rando été | Rando Hiver, IGN Cartes, OpenStreetMap |
| Suisse | Swisstopo Carte nationale (couleur) | OpenTopoMap, OpenStreetMap |
| Allemagne | BKG TopPlusOpen | OpenTopoMap, OpenStreetMap |
| États-Unis | USGS Topo | OpenTopoMap, OpenStreetMap |
| Royaume-Uni | OpenTopoMap | Ordnance Survey Outdoor (clé à saisir), OpenStreetMap |
| Autres pays | OpenTopoMap | OpenStreetMap, CyclOSM |

> **Votre réponse du 2026-12-08, mot pour mot :** les cartes conseillées selon le pays : C, la France d’office

Retenu : **c**. La première étape du tuto pose « Rando été », la carte conseillée pour la France, avec « Changer » pour un autre pays (image `t0`).

**10. « Auto-suppression du tuto » pour garder de la place**

Ce qui est possible : un APK installé ne peut pas être modifié par l'application. Tout ce qu'il contient y reste jusqu'à
la mise à jour suivante, qui le remplace en entier. Seul ce que ToolMap télécharge ou crée après l'installation peut
s'effacer. (Les modules qu'on installe puis retire à la demande n'existent que pour les applications du Play Store ;
ToolMap est distribué par GitHub.)

Ce qui est en jeu, mesuré le 2026-12-08 :

| | Poids |
|---|---|
| APK de release 0.4.292 | 83,2 Mo |
| Accueil dessiné par le code (mesuré sur des écrans comparables : « Partager l'app » 22 Ko, menu principal 61 Ko) | ≈ 40 à 80 Ko de code + ≈ 3 Ko de textes, soit 0,05 à 0,1 % de l'APK, le poids de 2 à 4 tuiles de carte |
| Trois illustrations (1080 × 720 px, WebP) | 50 Ko (dessins simples, 16 Ko l'un) à 520 Ko (captures d'écran, 174 Ko l'une) |
| La zone hors ligne de l'étape 3 | ≈ 34 Mo (question 8) : c'est elle qui compte |

- **a (recommandé) : l'accueil dessiné par le code, avec les icônes de ToolMap et la vraie carte, sans image ni
  téléchargement.** Il n'y a rien à supprimer : une fois vu, il ne revient plus de lui-même et ne laisse qu'une case
  « accueil vu » dans les réglages (images `q6-a-*` : elles n'utilisent aucune illustration).
- b : avec trois illustrations dans l'APK : 50 à 520 Ko de plus, qu'on ne pourra jamais effacer.
- c : illustrations téléchargées au premier lancement, puis effacées : l'APK ne grossit pas, mais il faut du réseau au
  premier lancement (pas toujours en montagne), un fichier à publier et un peu plus de code ; on ne gagne que ces 50 à
  520 Ko.
- d : pas d'accueil.

Si « garder de la place » voulait dire la place à l'écran : l'accueil ne laisse rien dans les menus, sauf, au choix, une
ligne « Revoir l'accueil » rangée dans « Plus » (question 11).

> **Votre réponse du 2026-12-08, mot pour mot :** l’accueil qui s’efface : C, illustrations téléchargées puis effacées — Fait un tuto plus élaborer au lancement de l'app puisque l'application est générallement lancé juste après avoir été télécharger (soit pendant qu'on est dans une zone couvert de réseau). Et garde la réponse A pour un petit guide permanent comme rappel pour ceux qui aurait oublié

Retenu : **c** pour le tuto du premier lancement (illustrations téléchargées, puis effacées), **a** pour le petit guide permanent (dessiné par le code, sans image) : `tuto.html`, questions 13 à 16.

**11. Qui voit l'accueil**
- **a (recommandé) : seulement après une première installation (par exemple par « Partager l'app ») ; une ligne « Revoir
  l'accueil » dans « Plus », sous « Nouveautés »** (image `q11-a`).
- b : aussi une fois aux personnes qui ont déjà ToolMap, à la prochaine mise à jour.
- c : seulement après une première installation, sans « Revoir l'accueil ».

> **Votre réponse du 2026-12-08, mot pour mot :** qui voit l’accueil : A, première installation, avec « Revoir l’accueil »

Retenu : **a** : le tuto après une première installation, et « Revoir l'accueil » dans « Plus » rouvre le petit guide (image `t7`).

## Ce que montre chaque image

| Image | Ce qu'elle montre |
|---|---|
| `q1-actuel` | Aujourd'hui (capture, thème sombre, zoom 11 à Chamonix, et la trace d'exemple) : « Mode nuit » à 60 % ; seules les cartes s'assombrissent (trace, boîtes, anneau, + − et barre gardent leur éclat). |
| `q1-a` | 1 a, non retenu : tout en rouge, carte assombrie dessous, trace en trait clair bordé de noir. |
| `q1-b` | 1 b, **choisi le 2026-12-08** : tout en rouge, carte en négatif, trace en trait clair bordé de noir. |
| `q1-c` | 1 c, non retenu : tout en rouge, carte pleine. |
| `q1-piege` | Pourquoi éclaircir les traces : la trace rouge par défaut, sous le rouge, sur la carte assombrie de 1 a ; la règle reste en 1 b. |
| `q2-actuel` | Aujourd'hui (capture) : le menu, « Mode nuit » allumé, thème sombre. |
| `q2-actuel-clair` | Aujourd'hui (capture) : le même menu en thème clair. |
| `q2-piege-clair` | Ce que ferait le rouge seul sur le thème clair : des aplats rouge vif. D'où la palette sombre pendant le rouge. |
| `q2-a` | 2 a, **choisi** : le même menu, rouge allumé, la carte en négatif au-dessus (1 b) ; le cadre orange en pointillés ne sert qu'à l'aperçu : il montre ce qui change. |
| `q2-a-off` | 2 a, **choisi** : le même menu, rouge éteint (sous-titre « Met tout l'écran en rouge »). |
| `q2-b` | 2 b, non retenu : trois choix dans la ligne « Mode nuit », rouge éteint. |
| `q2-c` | 2 c, non retenu : une deuxième ligne « Écran rouge », rouge éteint. |
| `q2-reglages-actuel` | Aujourd'hui (capture) : Réglages ▸ Affichage, thème sombre. |
| `q2-reglages` | 2 a et 5 a, **choisis** : Réglages ▸ Affichage, bloc « Mode nuit » retenu, « Tout en rouge » choisi. **Refaite après vos réponses 1 b et 3 d** : plus d'interrupteur « Quitter le rouge au lever du soleil », et un seul curseur, celui de la luminosité (en rouge, la carte en négatif n'est pas assombrie). |
| `q2-reglages-carte-sombre` | Nouvelle : le même bloc avec « Carte sombre » choisi : le curseur de l'assombrissement (réglage actuel, 60 %) à la place de celui de la luminosité. |
| `q4-a` | 4 a, **choisi** : Réglages en rouge, barres du téléphone masquées. |
| `q4-b` | 4 b, non retenu : Réglages en rouge, barres visibles (l'heure, les icônes et le trait du bas gardent leurs couleurs). |
| `q12-a` | 12 a, non retenu : le menu en rouge, textes éclaircis (titres 4,96:1, deuxièmes lignes 4,51:1, « Version » 4,28:1). Enregistrée sans palette, pour la mesure. |
| `q12-b` | 12 b, **choisi** : le même menu, couleurs du thème sombre telles quelles (titres 4,10:1, deuxièmes lignes 2,85:1), comme les autres images en rouge ; la carte en négatif au-dessus (1 b). Enregistrée sans palette. |
| `q6-actuel`, `q6-actuel-sombre` | Aujourd'hui (captures) : le premier lancement, thème clair et thème sombre. |
| `q6-a-1`, `q6-a-1-clair` | 6 a, 1 sur 3 : la carte conseillée, thème sombre et thème clair. |
| `q6-a-2`, `q6-a-3` | 6 a, 2 et 3 sur 3 : les autorisations, la zone autour de vous. |
| `q6-b-1`, `q6-b-2`, `q6-b-3` | 6 b : les trois pages entières. |
| `q6-c` | 6 c : la page unique. |
| `q11-a` | 11 a : « Revoir l'accueil » dans « Plus » (capture du menu, une ligne de plus). |
| `rendu-menu-sombre`, `rendu-menu-clair`, `rendu-reglages-affichage-sombre` | Rendus du code de la 0.4.293 (tests Robolectric du dépôt) : 360 dp de large, sans carte, « Mode nuit » éteint. Gardés pour mémoire : les captures font foi. |
