# P41.12 et P41.13 — Réseau mobile et zones de quiétude de la faune : questions

Conception du 2026-12-08 (session cloud `p41-couches`), reprise le 2026-12-09 sur vos réponses aux questions 1 à 15 et
aux licences des cartes (question 16), transmises mot pour mot par la session principale. En tête, **cinq questions
nouvelles** (17 à 21) ; puis **trois écrans nouveaux, à valider**, nés de vos notes 8, 9 et 10 ; enfin vos réponses,
ce qui en a été fait et les variantes non retenues.

Aperçus : `index.html` (à ouvrir dans un navigateur) et `img/` (un PNG par écran proposé). Chaque écran part d'une
capture réelle de l'application (`docs/previews/p41-captures`, émulateur 1080 × 2400). **Aucune image ne montre plus
le SCAN 25** ni une autre carte de la clé `ign_scan_ws` : les fonds sont OpenStreetMap (Chamonix, L'Alpe d'Huez) et
« Rando Hiver » sur OpenStreetMap au Tour (IGN Pentes, SnowBase Map, pistes, traces de ski). Le réseau est calculé
pour de vrai (antennes de l'ANFR, relief) ; l'ombre du soleil et le risque d'avalanche sont calculés sur le même
relief, avec les couleurs et le bulletin d'exemple des sessions p41-relief et p41-pente-zone ; les zones de quiétude,
l'itinéraire et les membres du groupe sont inventés. Sous chaque image, en italique, la source de la carte et des
données. Spec : `docs/specs/calques-donnees.md` ; sources, mesures et tâches : `rapport.md` (§ 15 à § 17 pour cette
reprise).

Pour chaque question, la réponse **A** est ma recommandation. Répondre par exemple « 17 A, 18 A, 19 B, 20 A, 21 A »,
ou « tout comme recommandé » ; une réponse libre est possible. Pour les trois écrans : « 8, 9 et 10 validés », ou ce
qui est à changer. Sur la page des choix de la session principale, ces questions portent « Couches » devant leur
numéro (« Couches 17 » à « Couches 21 ») : la session p41-pente-zone a aussi des questions 17 à 19 ; puis viennent
les notes 8, 9 et 10 à valider.

## À répondre : questions 17 à 21

### 17. L'heure de l'ombre du relief dans le favori « Couverture »

Images : `img/16-ombre-A.png` (à 13:55), `img/16-ombre-A-nuit.png`, `img/16-ombre-B.png` ; à 13:00 :
`img/15-legende.png`. Pas d'image « Aujourd'hui » : l'application n'a ni ombre du relief, ni outil « Soleil et vue »,
ni favori « Couverture » ; sa carte d'aujourd'hui, sans aucun de ces calques, est la capture
`../p41-captures/carte-position-eteinte.jpg` (« Note 9 », plus bas).

Le « calque du soleil » de la session p41-relief (ici « Ombre du soleil », nom proposé : question 21) montre l'ombre à
une heure donnée ; dans l'outil « Soleil et vue », c'est l'heure de son curseur. Dans le favori « Couverture »,
l'outil fermé, laquelle ?
- **A (recommandé ; la proposition de la session relief, sa spec § 13)** : **maintenant**, à la date et à l'heure du
  téléphone, recalculée au pas de 5 minutes tant que la carte est à l'écran ; l'entrée de la légende dit l'heure
  (« Ombre du relief à 13:55 »). La nuit, rien sur la carte et « Soleil couché » dans la légende. Outil ouvert, c'est
  le même calque, à l'heure du curseur ; il revient à maintenant quand l'outil se ferme. Le visible depuis un point
  n'entre pas dans le favori : il dépend d'un point.
- **B** : l'heure choisie dans l'outil reste après sa fermeture, pour préparer une sortie (la veille au soir, l'ombre
  de demain 10:00) ; la légende dit l'heure et le jour, et **« Maintenant »** revient à l'ombre de l'heure qu'il est.
  Risque : oublier que l'ombre affichée n'est pas celle de maintenant.

### 18. Deux « Couverture » : l'interrupteur du panneau « Hors ligne… »

Images : aujourd'hui, `../p41-captures/hors-ligne-clair.jpg` ; proposé, `img/17-hors-ligne-zones-enregistrees.png`.

Le panneau « Hors ligne… » a déjà un interrupteur « Couverture » (« Ce qui est stocké, sur la carte ») qui montre les
zones enregistrées. Avec le favori « Couverture » de votre note 8, le même mot dirait deux choses à deux gestes
d'écart.
- **A (recommandé)** : l'interrupteur devient « Zones enregistrées », son sous-titre ne change pas ; l'aide de
  « Cartes et calques », qui dit aujourd'hui « Couverture, montre sur la carte les zones enregistrées », change avec
  lui : « Zones enregistrées, les montre sur la carte ».
- **B** : garder les deux « Couverture » (non dessiné).

### 19. Le bandeau du risque d'avalanche à côté de la pastille « Légende »

Images : `img/18-bandeau-A.png`, `img/18-bandeau-B.png` ; la légende : `img/15-legende.png`. Pas d'image
« Aujourd'hui » : ni la couche du risque d'avalanche, ni son bandeau, ni la pastille n'existent dans l'application ;
sa carte sans pastille est la capture `../p41-captures/carte-position-eteinte.jpg` (« Note 9 », plus bas).

La couche « Risque d'avalanche » de la session p41-pente-zone a sa légende dans un bandeau sous les boîtes (niveaux du
jour, source, action « Bulletin ») ; sa spec laisse à cette session-ci ce que devient la pastille à côté de lui. Votre
note 9 demande une seule pastille pour la légende de toutes les couches.
- **A (recommandé)** : quand la pastille « Légende » est là, le bandeau ne se montre pas ; ses lignes et « Bulletin »
  sont dans la section « Risque d'avalanche » de la légende, qu'un appui sur la pastille ouvre. Quand le risque
  d'avalanche est le seul calque de données à l'écran (par exemple ajouté à « Rando Hiver »), il garde son bandeau,
  sans pastille, comme dans les aperçus de sa session.
- **B** : le bandeau reste sous la pastille : les niveaux du jour se lisent sans appui, mais il cache 127 dp du haut
  de la carte, et le risque se lit à deux endroits.

### 20. Les zones de quiétude ou le risque d'avalanche au-dessus ?

Images : `img/14-favori-couverture-carte.png` (A), `img/19-ordre-B.png` (B) ; aujourd'hui, une pile de « Cartes et
calques » : `../p41-captures/cartes-et-calques-calque-masque.jpg`.

En montagne, les deux calques se recouvrent : les zones de quiétude (points verts, bords, pointillés) et le risque
d'avalanche (la couleur du niveau du bulletin, à 78 % sur ses versants et 30 % ailleurs, dès 30° de pente). Dans les
deux cas, l'ombre du soleil reste au-dessus de tout (votre réponse 9 b à la session relief : « b, tout au-dessus ») et
la légende suit l'ordre de la pile.
- **A (recommandé)** : les zones de quiétude au-dessus du risque. Elles sont petites et rares ; le risque, à 78 %,
  cacherait leurs points et leurs bords. Ordre du favori « Couverture » : ombre, zones, risque, réseau,
  OpenStreetMap ; crédits de la carte « © OSM · ANFR · Météo-France · Mapzen · Biodiv'Sports ».
- **B** : le risque au-dessus des zones, l'ordre de la spec de p41-pente-zone (§ 5.13 : à l'ajout, sous les couches du
  relief et au-dessus de toutes les autres). Sur l'image, le jaune du risque couvre les points et le bord de la zone
  active là où les pentes dépassent 30°, et le pointillé d'une zone d'une autre saison se perd dans la pente ; les
  crédits suivent la pile : « © OSM · ANFR · Biodiv'Sports · Météo-France · Mapzen ».

Dans les deux cas, un calque ajouté ensuite par « Cartes disponibles » se place en haut de la pile, sous les couches
du relief, et vous changez l'ordre comme celui de toute pile (Ordre ▸ ↑ ↓ de la fiche du calque).

### 21. Un groupe ou deux dans « Cartes disponibles ▸ Calques » ?

Images : `img/02-cartes-disponibles-un-groupe.png` (A) ; `img/02-cartes-disponibles-A.png` et, pour l'autre groupe,
`docs/previews/p41-pente-zone/17-catalogue.png` de la session p41-pente-zone, sur sa branche
`claude/modest-albattani-z1ltvt` (B) ; aujourd'hui : `../p41-captures/cartes-disponibles-calques.jpg`.

Votre réponse 8 a met le réseau mobile et les zones de quiétude dans un groupe « Données ouvertes ». La session
p41-pente-zone range sa couche « Risque d'avalanche » dans un groupe nouveau, « Calculées par ToolMap » ; la session
p41-relief ne met son calque du soleil dans aucun groupe (il vient avec l'outil « Soleil et vue »). Proposé ici : le
calque du soleil a aussi sa ligne au catalogue, pour le remettre dans une pile d'où on l'a ôté, sous le nom « Ombre du
soleil » (celui de votre note 9 ; à accorder avec p41-relief).
- **A (recommandé)** : un seul groupe, « Données ouvertes », pour les quatre calques ; sous le titre, toutes leurs
  sources (« ANFR · ARCEP · Biodiv'Sports · Météo-France · relief Mapzen ») puis « dessinées par ToolMap ». Pourquoi :
  un groupe de moins à ouvrir ; quatre calques que ToolMap dessine de la même façon à partir de données ouvertes (le
  mot de votre réponse 8 a, que l'en-tête dit déjà) ; et votre mot sur le relief, « il faudra travail sur les menus
  pour ne pas encombré les options ».
- **B** : deux groupes : « Données ouvertes » pour le réseau et les zones (image `02-cartes-disponibles-A`),
  « Calculées par ToolMap » pour le risque et, sous lui, l'ombre, chacun sur trois lignes avec « Calculée sur le
  téléphone » (image `17-catalogue` de p41-pente-zone).

Dans les deux cas (accords entre les sessions, transmis par la session principale) : le risque garde sa troisième
ligne, « Calculée sur le téléphone », qui tient la place du poids sur l'appareil, qu'une couche calculée n'a pas ;
l'ombre, calculée elle aussi, a la même (proposé ici, par la même règle) ; la vignette du risque montre la couche
seule sur le gris des vignettes (#E2ECEF en thème clair) ; les groupes nouveaux viennent juste avant « Autres
cartes », qui reste le dernier. Dans l'image A, la liste est défilée d'une ligne, pour que « Ombre du soleil » soit
entière au-dessus du bouton « Ajouter une carte ».

## À valider : trois écrans nouveaux (notes 8, 9 et 10)

Vos notes aux questions 8, 9 et 10 demandent trois écrans que vous n'avez pas encore vus. Chacun est dessiné à côté de
l'écran d'aujourd'hui, sur la page (bandes 2, 3 et 6) ; les choix faits pour le dessiner sont à valider avec lui.

### Note 8 : le favori « Couverture »

Images : aujourd'hui, `../p41-captures/cartes-et-calques-calque-masque.jpg` (les deux favoris fournis) ; proposé,
`img/14-favori-couverture-liste.png`, `img/14-favori-couverture-carte.png` et `-sombre` ; tableau de son contenu sur
la page (bande 2) ; spec § 3.7.

Un troisième favori fourni, après « Rando été » et « Rando Hiver » : OpenStreetMap, le réseau mobile, le risque
d'avalanche, les zones de quiétude et l'ombre du soleil, avec leurs réglages et leurs conditions d'affichage. Choix à
valider :
- le fond **OpenStreetMap** ;
- la règle **« toutes les nouveautés »** : une conception future qui ajoute un calque de données l'ajoute au favori,
  et sa spec le dit ; un favori que vous avez modifié garde vos changements ;
- les réglages du tableau (zones : le mois en cours, toutes les pratiques, alerte éteinte ; réseau : Auto, l'opérateur
  de la carte SIM, appels et SMS ; risque : pentes de 30° et plus ; ombre : celle de maintenant, question 17) ;
- la vignette de la puce, comme pour toute puce : la plus haute carte de la pile qui n'est pas un calque, ici
  OpenStreetMap ;
- l'ordre de la pile : question 20.

L'ADR-069 n'admet que deux favoris fournis : un ADR nouveau est à écrire (rapport § 15.3).

### Note 9 : la pastille et le panneau « Légende »

Images : aujourd'hui, `../p41-captures/carte-position-eteinte.jpg` (la carte, sans pastille) ; proposé,
`img/15-legende.png` et `-sombre`, et la pastille sur toutes les cartes des aperçus, sauf les deux images 09 ; spec
§ 3.6.

Une seule pastille « Légende », sous les boîtes ; un appui ouvre le panneau « Légende » : une section par calque de
données dessiné, avec les couleurs et les mots des specs du relief (§ 13) et de la pente (§ 5.12). Choix à valider :
- la pastille sous les boîtes, en dernier (après « Partage actif » et « Aller vers » quand ils sont là), sans nombre
  ni couleur ;
- **un calque caché n'a pas de section** (ni un calque que le zoom de la carte ne dessine pas) ;
- les sections dans l'ordre de la pile (question 20) ;
- le panneau ne règle rien : les réglages restent dans la fiche de chaque calque.

### Note 10 : la ligne du réseau au point central

Images : aujourd'hui, `../p41-captures/menu-point-central.jpg` (le menu, sans ligne du réseau) ; proposé,
`img/05-point-central-ligne.png`, `img/05-point-central-options.png` et `img/05-point-central-pas-calcule.png` ; spec
§ 4.8.

Une ligne de plus dans le bloc du haut du menu, sous le relief : le réseau au point central (« Free : bon · tous les
réseaux : bon »), avec ▾ ; un appui ouvre ses options. Choix à valider :
- la ligne dans le bloc du haut, avec ▾ comme « DD ▾ », sans rangée de plus dans le menu ;
- trois options : « Réseau le plus proche » (votre demande), **« Tous les opérateurs ici »** (une ligne par opérateur,
  au lieu de l'opérateur choisi et de tous les réseaux) et « Réseau affiché… » (le panneau du calque) ;
- avant tout calcul à cet endroit, « Réseau pas encore calculé ici » et « Calculer ici » avec le poids (réponse 7).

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
   « Données ouvertes » de « Cartes disponibles ▸ Calques » (images `02-cartes-disponibles-A` et `-sombre` ; un groupe
   ou deux avec le risque d'avalanche et l'ombre : question 21), et un **troisième favori fourni, « Couverture »**,
   écran nouveau **à valider** (plus haut) : OpenStreetMap, le réseau mobile, le risque d'avalanche, les zones de
   quiétude et l'ombre du soleil, avec leurs réglages et leurs conditions d'affichage (images
   `14-favori-couverture-liste`, `14-favori-couverture-carte` et `-sombre` ; spec § 3.7). Son ordre est proposé, pas
   décidé : l'ombre au-dessus de tout (votre réponse « b, tout au-dessus » à la session relief), puis, recommandé, les
   zones de quiétude au-dessus du risque d'avalanche (question 20). L'ADR-069 n'admet que deux favoris fournis : un
   ADR nouveau est à écrire (rapport § 15.3). D'ici viennent les questions 17, 18, 20 et 21.

   Non retenu : B, ailleurs, par exemple dans « Hors ligne… », comme la couverture des tuiles enregistrées.

9. **Pastille de légende sur la carte** : « a, une pastille sous les boîtes — nous avons plusieurs carte, couverture
   réseau, risque avalanche, ombre soleil, wone quiétude, donc 1 pastile nommé "légende" qui ouvre la légende de toute
   les couverture ». Une seule pastille « Légende » sous les boîtes, sur toutes les cartes sauf les deux images 09 ;
   un appui ouvre le panneau « Légende » : une section par calque de données affiché, dans l'ordre de la pile
   (proposé : question 20), avec les couleurs et les mots des specs du relief (§ 13) et de la pente (§ 5.12) (images
   `15-legende` et `-sombre` ; spec § 3.6). Écran nouveau, **à valider** (plus haut). D'ici vient la question 19.

   Non retenu : B, pas de pastille, la légende dans la fiche du calque ; et, de A, une pastille par calque (« Réseau
   Free · appels et SMS », « Quiétude · décembre »), remplacées par la seule « Légende ».

10. **Réseau le plus proche** : « b, la ligne du réseau seule — cliquable pour plus d'option comme réseau le plus
    proche ». La ligne du réseau au point central, avec ▾ ; un appui ouvre ses options : « Réseau le plus proche »,
    « Tous les opérateurs ici », « Réseau affiché… » (images `05-point-central-ligne` et `05-point-central-options`) ;
    écran nouveau, **à valider** (plus haut) ; retirées : `05-point-central-A`, `-B`.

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
