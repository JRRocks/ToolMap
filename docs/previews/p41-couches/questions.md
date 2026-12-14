# P41.12 et P41.13 — Réseau mobile et zones de quiétude de la faune : questions

Conception du 2026-12-08 (session cloud `p41-couches`), reprise le 2026-12-09 sur vos réponses aux questions 1 à 15 et
aux licences des cartes (question 16), puis le 2026-12-12 sur vos réponses aux questions 17 à 21 et aux trois écrans
nouveaux nés de vos notes 8, 9 et 10, transmises mot pour mot par la session principale, et le 2026-12-14 sur vos
réponses aux questions 22 à 27 (textes de l'itinéraire, mois et pratiques). **Aucune question n'attend
plus de réponse** : ci-dessous, vos réponses, les plus récentes d'abord, ce qui en a été fait et les variantes non
retenues.

Aperçus : `index.html` (à ouvrir dans un navigateur) et `img/` (un PNG par écran proposé). Chaque écran part d'une
capture réelle de l'application (`docs/previews/p41-captures`, émulateur 1080 × 2400). **Aucune image ne montre plus
le SCAN 25** ni une autre carte de la clé `ign_scan_ws` : les fonds sont OpenStreetMap (Chamonix, L'Alpe d'Huez) et
« Rando Hiver » sur OpenStreetMap au Tour (IGN Pentes, SnowBase Map, pistes, traces de ski). Le réseau est calculé
pour de vrai (antennes de l'ANFR, relief) ; l'ombre du soleil et le risque d'avalanche sont calculés sur le même
relief, avec les couleurs et le bulletin d'exemple des sessions p41-relief et p41-pente-zone ; les zones de quiétude,
l'itinéraire et les membres du groupe sont inventés. Sous chaque image, en italique, la source de la carte et des
données. Spec : `docs/specs/calques-donnees.md` ; sources, mesures et tâches : `rapport.md` (§ 15 à § 19 pour la
reprise du 2026-12-09, § 20 pour celle du 2026-12-12).

## Votre réponse du 2026-12-14 (question 28, fiche d'une antenne)

Transmise mot pour mot par la session principale : « Couches 28. fiche d'une antenne : trois écarts : a, garder les
trois ».

| Écart (rapport § 21.14) | Ce qui en est fait |
|---|---|
| « Aller vers ce point » en pilule, comme la fiche d'un waypoint | Gardé tel que codé (`f13a8a14`) |
| Icône d'antenne du panneau « Réseau affiché » dans le disque | Gardé tel que codé |
| « Alerte de proximité » qui enregistre l'antenne comme waypoint une fois le rayon confirmé | Gardé tel que codé |

La question de la couleur de la barre des mois (rapport § 21.17) attend la prochaine page de choix.

## Vos réponses du 2026-12-14 (questions 22 à 27, planche `img/questions-textes-itineraire.png`)

Transmises mot pour mot par la session principale :

| Question | Votre réponse | Ce qui en est fait |
|---|---|---|
| 22. Zone réglementée seule (cas 1) | a, garder | Texte de l'encart gardé tel quel |
| 23. Zone d'espèce et zone réglementée (cas 2) | a, garder | Texte gardé tel quel |
| 24. « Éviter » n'a rien changé (cas 3) | a, garder | Texte gardé tel quel |
| 25. Zone évitée, détour pas encore mesuré (cas 4) | a, garder | Texte gardé tel quel |
| 26. Le mois qui compte | a, le mois en cours | Déjà ainsi : l'itinéraire est comparé aux zones en vigueur au mois du jour (`DrawViewModel`, `LocalDate.now().monthValue`), pas au mois choisi dans le calque |
| 27. Les pratiques qui comptent | a, Terrestre | Déjà ainsi : seules les zones de la pratique « Terrestre » de Biodiv'Sports (ou sans pratique donnée) comptent, les zones réglementaires toujours (`ZoneCrossing.PRACTICE_LAND`, ADR-174, point 4) |

Aucun code à changer : les six réponses gardent ce qui était codé dans `1ee6ff02`.

## Vos réponses du 2026-12-12 (questions 17 à 21, notes 8, 9 et 10)

Chaque réponse est citée mot pour mot, telle que la session principale l'a transmise (sur sa page de choix, ces
questions portaient « Couches » devant leur numéro : la session p41-pente-zone avait aussi des questions 17 à 19) ;
puis ce qui est fait, les images à voir (dans `img/`) et, en une ligne, les variantes non retenues (leurs images,
`16-ombre-B` et `18-bandeau-B`, sont dans le commit `5fefe49` et restent dans l'historique du dépôt). Détail :
`rapport.md` § 20.

17. **Heure de l’ombre du relief** : « a, l’ombre de maintenant ». Hors de l'outil « Soleil et vue », le calque du
    soleil de la session p41-relief (« Ombre du soleil ») montre l'ombre de maintenant, à la date et à l'heure du
    téléphone, recalculée au pas de 5 minutes tant que la carte est à l'écran ; la légende dit l'heure (« Ombre du
    relief à 13:55 ») et, la nuit, « Soleil couché ». Outil ouvert, c'est le même calque, à l'heure de son curseur ;
    il revient à maintenant quand l'outil se ferme. C'est la proposition de la spec du relief (§ 13). Images
    `16-ombre-A`, `16-ombre-A-nuit` et, à 13:00, `15-legende` ; spec § 3.7 ; retirée : `16-ombre-B`.

    Non retenu : B, l'heure choisie dans l'outil gardée après sa fermeture, et « Maintenant » pour revenir à l'heure
    qu'il est.

18. **L’interrupteur « Couverture » hors ligne** : « a, renommer en « Zones enregistrées » ». L'interrupteur du
    panneau « Hors ligne… » devient « Zones enregistrées », son sous-titre ne change pas ; l'aide de « Cartes et
    calques » change avec lui : « Zones enregistrées, les montre sur la carte ». « Couverture » ne nomme plus que le
    favori. Image `17-hors-ligne-zones-enregistrees` ; spec § 3.7.

    Non retenu : B, garder les deux « Couverture ».

19. **Bandeau du risque d’avalanche** : « a, le risque dans la légende ». Quand la pastille « Légende » est là, le
    bandeau de la couche « Risque d'avalanche » ne se montre pas : ses lignes et son action « Bulletin » sont dans la
    section du risque de la légende, qu'un appui sur la pastille ouvre. Seul calque de données à l'écran (par
    exemple ajouté à « Rando Hiver »), le risque garde son bandeau, sans pastille, comme dans les aperçus de sa
    session. Images `18-bandeau-A` et `15-legende` ; spec § 3.6 ; retirée : `18-bandeau-B`. À accorder avec la
    session p41-pente-zone, dont la spec (§ 5.12) laissait ce point à cette session-ci.

    Non retenu : B, le bandeau gardé sous la pastille.

20. **Zones ou risque au-dessus** : « pas de choix — Selon l'ordre des calques, comme tout les cartes / calques ».
    Aucun ordre imposé : les zones de quiétude et le risque d'avalanche se placent selon l'ordre de la pile, que vous
    réglez comme pour toute carte ou tout calque (« Ordre » ▸ ↑ ↓ dans la fiche du calque, ou la poignée de sa ligne,
    glissée, dans « Cartes et calques »). L'ordre du favori « Couverture » n'est qu'un **ordre de départ** : l'ombre
    sur tout (votre réponse « b, tout au-dessus » à la session relief), puis les zones de quiétude, le risque
    d'avalanche, le réseau mobile et OpenStreetMap ; changé, le favori est modifié (« Ordre des cartes changé »,
    « Mettre à jour », « Nouveau… »), comme tout favori. Un calque ajouté par « Cartes disponibles » va en haut de la
    pile, comme toute carte, sous l'ombre du soleil quand elle est là. La carte, la légende et les crédits suivent la
    pile. Images `14-favori-couverture-carte` (l'ordre de départ) et `19-ordre-change` (l'ancienne `19-ordre-B` : le
    risque monté au-dessus des zones par l'utilisateur) ; spec § 3.1, § 3.6 et § 3.7.

    Les deux ordres de ma question (A, les zones au-dessus du risque ; B, le risque au-dessus des zones) restent
    possibles : c'est vous qui choisissez, calque par calque.

21. **Un groupe ou deux** : « a, un seul groupe ». « Données ouvertes » réunit les quatre calques que ToolMap
    dessine : le réseau mobile, les zones de quiétude, le risque d'avalanche et l'ombre du soleil (nom accordé depuis
    par la spec du relief, rapport § 20) ; sous le titre, toutes leurs sources, puis « dessinées par ToolMap » ; le
    risque et l'ombre ont leur troisième ligne, « Calculée sur le téléphone ». Tant que le risque et l'ombre ne sont
    pas dans l'application, le groupe n'a que les deux lignes de cette conception. Images
    `02-cartes-disponibles-un-groupe`, `02-cartes-disponibles-A` et `-sombre` ; spec § 3.1. La spec de la pente, qui
    rangeait le risque dans un groupe « Calculées par ToolMap » (§ 5.6), est à aligner (rapport § 20).

    Non retenu : B, deux groupes, « Données ouvertes » pour le réseau et les zones, « Calculées par ToolMap » pour le
    risque et l'ombre.

Les trois écrans nouveaux, dessinés chacun à côté de l'écran d'aujourd'hui (bandes 2, 3 et 6 de la page), sont
validés avec les choix faits pour les dessiner :

- **Favori « Couverture » à valider** (note 8) : « a, oui, c’est bon ». Le troisième favori fourni, après « Rando
  été » et « Rando Hiver » : le fond **OpenStreetMap**, le réseau mobile, le risque d'avalanche, les zones de quiétude
  et l'ombre du soleil, avec les réglages du tableau de la page (zones : le mois en cours, toutes les pratiques,
  alerte éteinte ; réseau : Auto, l'opérateur de la carte SIM, appels et SMS ; risque : pentes de 30° et plus ;
  ombre : celle de maintenant, réponse 17) ; la règle **« toutes les nouveautés »** (une conception future qui ajoute
  un calque de données l'ajoute au favori, et sa spec le dit ; un favori que vous avez modifié garde vos
  changements) ; la vignette de la puce, comme pour toute puce, la plus haute carte de la pile qui n'est pas un
  calque, ici OpenStreetMap ; son ordre de départ (réponse 20). Images `14-favori-couverture-liste`,
  `14-favori-couverture-carte` et `-sombre` ; spec § 3.7. L'ADR-069 n'admet que deux favoris fournis : un ADR nouveau
  est à écrire par la session principale (rapport § 15.3).
- **Pastille « Légende » à valider** (note 9) : « a, oui, c’est bon ». Une seule pastille « Légende », sous les
  boîtes, en dernier (après « Partage actif » et « Aller vers » quand ils sont là), sans nombre ni couleur ; un appui
  ouvre le panneau « Légende », une section par calque de données dessiné, dans l'ordre de la pile (réponse 20) ;
  **un calque caché n'a pas de section** (ni un calque que le zoom de la carte ne dessine pas) ; le panneau ne règle
  rien, les réglages restent dans la fiche de chaque calque. Images `15-legende` et `-sombre`, et la pastille sur
  toutes les cartes des aperçus, sauf les deux images 09 ; spec § 3.6.
- **Ligne du réseau à valider** (note 10) : « a, oui, c’est bon ». Au point central, une ligne de plus dans le bloc
  du haut du menu, sous le relief, avec ▾ comme « DD ▾ », sans rangée de plus ; un appui ouvre trois options :
  « Réseau le plus proche » (votre demande), **« Tous les opérateurs ici »** (une ligne par opérateur) et « Réseau
  affiché… » (le panneau du calque) ; avant tout calcul à cet endroit, « Réseau pas encore calculé ici » et
  « Calculer ici » avec le poids (réponse 7). Images `05-point-central-ligne`, `05-point-central-options` et
  `05-point-central-pas-calcule` ; spec § 4.8.

## Vos réponses du 2026-12-09 (questions 1 à 16)

Chaque réponse est citée mot pour mot, telle que la session principale l'a transmise ; puis ce qui est fait, les
images à voir (dans `img/`) et, en une ligne, les variantes non retenues (leurs images sont dans le commit `5f8a337`
et restent dans l'historique du dépôt). Détail image par image : `rapport.md` § 15.

1. **Un ou deux calques de réseau** : « a, un calque, deux modes ». Un seul calque « Réseau mobile » ; la ligne
   « Réseau affiché » de sa fiche ouvre le choix du mode : **Auto** d'office (réponse 14), Calculé ou Carte ARCEP.
   Images `02-cartes-disponibles-A`, `04-fiche-reseau-A`, `04-reseau-affiche`, `04-reseau-affiche-arcep` ; retirée :
   `02-cartes-disponibles-B`.

   Non retenu : B, deux calques, « Réseau mobile calculé » et « Couverture ARCEP », chacun sa ligne, sa fiche et son
   œil.

2. **Couleurs du réseau sur la carte** : « a, bleus et hachures rouges ». Images `03-reseau-carte-A-osm` et
   `03-reseau-carte-A-osm-sombre` (Chamonix, où tout est « bon ») et, nouvelle, `03-reseau-carte-A-montagne` (« Rando
   Hiver » sur OpenStreetMap au Tour : les quatre classes) ; retirées : `03-reseau-carte-A`, `-B`, `-C` et
   `03-reseau-sans-legende` (SCAN 25).

   Non retenus : B, feu tricolore en aplats (vert, jaune, orange, rouge) ; C, rien là où l'on capte, des hachures
   orange (faible) et rouges (aucun) seulement.

3. **Quel opérateur afficher d’office** : « a, celui de la carte SIM ». Image `04-reseau-operateur`, refaite sur
   OpenStreetMap.

   Non retenus : B, toujours « Tous les réseaux » d'abord ; C, ToolMap demande l'opérateur au premier ajout du calque.

4. **Zones de quiétude hors période** : « a, contour gris pointillé ». Image `07-quietude-carte-A`, refaite sur
   OpenStreetMap à Chamonix ; retirées : `07-quietude-carte-B`, `-C`.

   Non retenus : B, les zones hors période cachées ; C, dessinées comme les zones actives.

5. **Mois des zones de quiétude** : « a, mois en cours, réglable ». Images `08-zones-affichees` et
   `08-fiche-calque-quietude`, refaites.

   Non retenu : B, toujours le mois en cours, sans réglage.

6. **Itinéraire qui traverse une zone** : « a, alerte avec « Éviter » ». Images `09-itineraire-A` et
   `09-itineraire-A-evite` ; retirées : `09-itineraire-B`, `-C`. Elles gardent les deux pastilles d'avant la
   réponse 9 : les refaire demande une capture de l'éditeur d'itinéraire avec BRouter (rapport § 15.4).

   Non retenus : B, l'avertissement seul (« Voir »), le détour à la main ; C, les zones actives toujours contournées.

7. **Réseau hors des zones enregistrées** : « a, à la demande, avec le poids ». Images `04-fiche-reseau-calculer-ici`,
   `05-point-central-pas-calcule`, `04-reseau-affiche-arcep`, `10-enregistrer-zone-A` et `-sombre` ; poids recalculés
   sur les nouveaux fonds (rapport § 15.1).

   Non retenus : B, en ligne, le calcul (ou la carte de l'ARCEP) fait tout seul pour l'écran ; C, le réseau seulement
   dans les zones enregistrées.

8. **Où ajouter les deux calques** : « a, groupe « Données ouvertes » — Crée moi un nouveau groupe de carte en favorie
   en plus de été et hiver, et nomme le couverture, il prendra en compte tout les nouveautés mis en place ». Le groupe
   « Données ouvertes » de « Cartes disponibles ▸ Calques » (images `02-cartes-disponibles-A` et `-sombre` ; un seul
   groupe avec le risque d'avalanche et l'ombre : réponse 21, plus haut), et un **troisième favori fourni,
   « Couverture »**, écran nouveau, **validé** le 2026-12-12 (note 8, plus haut) : OpenStreetMap, le réseau mobile, le
   risque d'avalanche, les zones de quiétude et l'ombre du soleil, avec leurs réglages et leurs conditions d'affichage
   (images `14-favori-couverture-liste`, `14-favori-couverture-carte` et `-sombre` ; spec § 3.7). Son ordre n'est
   qu'un ordre de départ, que vous changez comme celui de toute pile (réponse 20, plus haut). L'ADR-069 n'admet que
   deux favoris fournis : un ADR nouveau est à écrire (rapport § 15.3). D'ici viennent les questions 17, 18, 20 et
   21.

   Non retenu : B, ailleurs, par exemple dans « Hors ligne… », comme la couverture des tuiles enregistrées.

9. **Pastille de légende sur la carte** : « a, une pastille sous les boîtes — nous avons plusieurs carte, couverture
   réseau, risque avalanche, ombre soleil, wone quiétude, donc 1 pastile nommé "légende" qui ouvre la légende de toute
   les couverture ». Une seule pastille « Légende » sous les boîtes, sur toutes les cartes sauf les deux images 09 ;
   un appui ouvre le panneau « Légende » : une section par calque de données affiché, dans l'ordre de la pile
   (réponse 20, plus haut), avec les couleurs et les mots des specs du relief (§ 13) et de la pente (§ 5.12) (images
   `15-legende` et `-sombre` ; spec § 3.6). Écran nouveau, **validé** le 2026-12-12 (note 9, plus haut). D'ici vient
   la question 19.

   Non retenu : B, pas de pastille, la légende dans la fiche du calque ; et, de A, une pastille par calque (« Réseau
   Free · appels et SMS », « Quiétude · décembre »), remplacées par la seule « Légende ».

10. **Réseau le plus proche** : « b, la ligne du réseau seule — cliquable pour plus d'option comme réseau le plus
    proche ». La ligne du réseau au point central, avec ▾ ; un appui ouvre ses options : « Réseau le plus proche »,
    « Tous les opérateurs ici », « Réseau affiché… » (images `05-point-central-ligne` et `05-point-central-options`) ;
    écran nouveau, **validé** le 2026-12-12 (note 10, plus haut) ; retirées : `05-point-central-A`, `-B`.

    Non retenu : A, « Réseau le plus proche » en rangée du menu, sous la ligne du réseau.

11. **Membre silencieux sans réseau** : « a, dire « sans réseau » ». Image `11-membre-sans-reseau` ; retirée :
    `11-membre-sans-reseau-B`.

    Non retenu : B, rien : « Hors ligne » seul.

12. **Alerte à l’entrée d’une zone** : « a, option, éteinte d’office ». L'option du panneau « Zones affichées » (image
    `08-zones-affichees`) ; le texte du bandeau d'alerte est dans la spec (§ 5.4). L'image du bandeau,
    `12-alerte-entree`, était sur le SCAN 25 : retirée ; la page montre le bandeau réel de l'application, son modèle
    (capture `alerte-bandeau.jpg`), et une capture pour la refaire est demandée (rapport § 15.4).

    Non retenu : B, pas d'alerte.

13. **Source des données du réseau** : « a, GitHub prépare les données ». Images `13-calage-arcep` et
    `04-reseau-affiche-arcep` ; spec § 2.1.

    Non retenus : B, le téléphone interroge le site de l'ANFR pour chaque zone, sans mode Carte ARCEP ; C, comme B, et
    le mode Carte ARCEP abandonné.

14. **Mode du réseau à l’ajout** : « a, ARCEP si enregistrée, sinon calcul ». Le mode **« Auto »**, d'office : la
    carte de l'ARCEP là où elle est enregistrée, le calcul ailleurs ; la fiche dit lequel est dessiné (« Auto ·
    calculé ici »). Images `04-reseau-affiche`, `04-fiche-reseau-A`, `13-calage-arcep`, `13-calage-calcul`,
    `13-calage-accord`.

    Non retenus : B, toujours le calcul ; C, toujours la carte de l'ARCEP.

15. **Accord ou licence de Biodiv’Sports** : « b, publier en citant la source » ; et la consigne de la session
    principale : sans demander d'accord, écrire dans la spec le crédit exact et où il s'affiche. Fait : spec § 5.5
    (crédits de la carte, fiche du calque, panneau « Zones affichées », légende, fiche d'une zone, « Plus ▸ Détails »,
    impression, « Aide et à propos ») ; images `08-fiche-zone`, `08-fiche-zone-menu`, `08-zones-affichees`,
    `15-legende`.

    Non retenus : A, demander l'accord écrit de Biodiv'Sports avant la première release ; C, seulement les zones
    réglementaires de l'INPN, sans les zones d'espèces.

16. **Les images au SCAN 25** (licences des cartes, réponse pour toutes les conceptions) : « 1. les images avec le
    SCAN 25 : a, retirer, refaire sur cartes libres ». Des 18 PNG au SCAN 25, 9 sont refaites sur des cartes libres et
    9 retirées ; les 5 fonds composés d'`assets/` qui le montraient sont retirés (liste : rapport § 15.2). Les deux
    autres points : « 2. le SCAN 25 dans l’application : pas de choix — les clés sont ouvert depuis 2025, revérifie »
    (la session principale le revérifie elle-même ; rapport § 15.5) ; « 3. OpenSnowMap : pas de choix — ne change
    rien » (SnowBase Map et Pistes Layer restent, dans les images de « Rando Hiver » comme dans l'application).

    Non retenus (les variantes de ma question 16) : A, demander à l'IGN la Licence de Reproduction Graphique, les
    images existantes gardées ; B, les garder avec le crédit « © IGN ».
