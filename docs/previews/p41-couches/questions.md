# P41.12 et P41.13 — Réseau mobile et zones de quiétude de la faune : questions

Conception du 2026-12-08 (session cloud `p41-couches`). Deux calques nouveaux, dessinés par ToolMap à partir de
données ouvertes et enregistrés avec les zones hors ligne :
- **N15** (P41.12) : **réseau mobile**, avec deux modes, comme vous l'avez demandé : « Calculé » d'après la position
  des antennes (ANFR) et le relief, et « Carte ARCEP » (les cartes de couverture publiées) ;
- **N16** (P41.13) : **zones de quiétude de la faune** (Biodiv'Sports), affichées selon le mois, et signalées quand
  un itinéraire en traverse une.

Aperçus : `index.html` (à ouvrir dans un navigateur) et `img/` (un PNG par écran proposé). Ils ont été **refaits le
même jour** après le contrôle sur émulateur de la session principale, puis corrigés le 2026-12-09 après ses
deux contre-essais : chaque écran part d'une **capture réelle** de l'application (dossier `docs/previews/p41-captures`,
émulateur 1080 × 2400, version 0.4.293). « Aujourd'hui » montre la capture telle quelle, en clair et en sombre ;
« Proposé » la retouche : ce qui change est dessiné à la taille réelle, le reste est la capture. Le réseau est
**calculé pour de vrai** à partir des antennes réelles de l'ANFR et du relief, pour une carte SIM Free, sur les vraies
cartes : « Rando Hiver » au zoom 14 au-dessus d'Argentière (SCAN 25 de l'IGN, IGN Pentes, traces, glaciers) et
OpenStreetMap à Chamonix. Les zones de quiétude, l'itinéraire et les membres du groupe sont **inventés**. Sous chaque
image, une ligne dit d'où viennent la carte et les données. Spec : `docs/specs/calques-donnees.md`. Sources, licences,
mesures, tâches et corrections : `rapport.md`.

Pour chaque question, la réponse **A** est ma recommandation. Répondre par exemple « 1 A, 2 A, 3 B… », ou « tout
comme recommandé » ; une réponse libre est possible.

## Les deux calques

### 1. Un calque « Réseau mobile » avec deux modes, ou deux calques ?

Images : `img/02-cartes-disponibles-A.png`, `img/02-cartes-disponibles-B.png`, `img/04-fiche-reseau-A.png`,
`img/04-reseau-affiche.png`, `img/04-reseau-affiche-arcep.png` ; mesure : `img/13-calage-accord.png`.

- **A (recommandé)** : un seul calque « Réseau mobile » ; la ligne « Réseau affiché » de sa fiche ouvre un panneau avec
  le choix **Calculé / Carte ARCEP**, le même opérateur, le même usage et la même légende : on compare les deux d'un
  geste.
- **B** : deux calques, « Réseau mobile calculé » et « Couverture ARCEP », chacun sa ligne, sa fiche et son œil ; on
  peut les superposer (avec l'opacité).

### 2. Les couleurs du réseau sur la carte

Images : `img/03-reseau-carte-A.png`, `img/03-reseau-carte-B.png`, `img/03-reseau-carte-C.png` ; A sur OpenStreetMap :
`img/03-reseau-carte-A-osm.png`, `img/03-reseau-carte-A-osm-sombre.png`.

- **A (recommandé)** : des bleus, du plus foncé (bon) au plus clair (faible), et des hachures rouges là où rien ne passe
  (le motif « Interdit » des croquis). Sur la carte « Rando Hiver », où les glaciers, l'eau et les traces sont déjà
  bleus : à juger sur l'image. Les hachures sont des traits : elles se distinguent des plages unies rouge-orangé
  d'IGN Pentes. Les bleus sont pâles : sous le plus foncé, les noms de la carte gardent 87 à 96 % de leur contraste
  à la taille de l'écran, et en ville, où tout est « bon », ils restent lisibles. Les PNG, réduits à 256 couleurs, en
  montrent un peu moins (74 % pour le nom le plus touché) ; `index.html` montre les couleurs pleines (rapport § 13,
  point 4, et § 14, point 6).
- **B** : feu tricolore (vert, jaune, orange, rouge), en aplats : plus parlant seul, mais un aplat n'a ni bord ni
  motif : le vert se perd dans les forêts, l'orange et le rouge dans les pentes de l'IGN. (Les zones de quiétude sont
  vertes elles aussi, mais avec un contour foncé et des points.)
- **C** : rien là où l'on capte ; hachures orange (faible) et rouges (aucun) seulement. Carte nette, mais on ne voit
  plus où le signal est bon.

### 3. L'opérateur affiché d'office

Image : `img/04-reseau-operateur.png`.

- **A (recommandé)** : celui de la carte SIM du téléphone (lu sans permission : « Free · votre carte SIM ») ; sans
  carte SIM ou à l'étranger : « Tous les réseaux » (là où l'un des quatre passe : ce qui compte pour le 112). Les
  autres se choisissent dans le menu « Opérateur » du panneau « Réseau affiché ».
- **B** : toujours « Tous les réseaux » d'abord.
- **C** : ToolMap demande l'opérateur la première fois qu'on ajoute le calque.

### 4. Les zones de quiétude hors de leur période

Images : `img/07-quietude-carte-A.png`, `img/07-quietude-carte-B.png`, `img/07-quietude-carte-C.png`.

- **A (recommandé)** : contour gris pointillé, sans remplissage : on voit qu'une zone existe pour une autre saison. Les
  zones actives ce mois-ci sont en vert à points (le motif « À préserver » des croquis), pas en orange, couleur des
  itinéraires ; les zones réglementaires en hachures violettes.
- **B** : cachées : seulement ce qui compte ce mois-ci.
- **C** : dessinées comme les actives, quelle que soit la période ; la fiche de chaque zone dit ses mois.

### 5. Le mois des zones de quiétude

Images : `img/08-zones-affichees.png`, `img/08-fiche-calque-quietude.png`.

- **A (recommandé)** : le mois en cours d'office, et un choix « Mois » dans le panneau « Zones affichées » de la fiche
  du calque pour préparer une sortie à une autre saison ; la pastille de légende rappelle le mois.
- **B** : toujours le mois en cours.

### 6. Quand un itinéraire traverse une zone de quiétude active

Images : `img/09-itineraire-A.png`, `img/09-itineraire-A-evite.png`, `img/09-itineraire-B.png`,
`img/09-itineraire-C.png`.

- **A (recommandé)** : l'encart des alertes du panneau « Itinéraire » le dit (« Traverse 1 zone de quiétude active »,
  « Chamois, à préserver jusqu'au 31 mars (74 m). »), avec « Éviter » et « Voir ». « Éviter » fait de la zone une
  **« Zone à éviter » de l'éditeur**, la même que « Outils ▸ Éviter une zone », à son contour, et recalcule (BRouter
  la contourne s'il existe un autre chemin : ici 48 m et 1 min de plus) ; le viseur dans la zone donne « Retirer la
  zone », qui revient au tracé d'avant. L'avertissement vient même si le calque est caché, dès que les zones sont sur
  le téléphone.
- **B** : l'avertissement seul (« Voir ») ; on contourne à la main (Outils ▸ Éviter une zone).
- **C** : les zones actives sont toujours contournées ; l'encart dit seulement le détour (« Contourne 1 zone de
  quiétude active », « Chamois : détour de 48 m, 1 min de plus. »).

### 7. Le calcul du réseau hors des zones enregistrées

Images : `img/04-fiche-reseau-calculer-ici.png`, `img/05-point-central-pas-calcule.png`,
`img/04-reseau-affiche-arcep.png`, `img/10-enregistrer-zone-A.png`.

Le calcul demande les altitudes de l'écran et de 30 km autour (≈ 5,0 Mo pour l'écran de l'image, effacées après le
calcul) ; la carte de l'ARCEP, ses tuiles (≈ 0,2 Mo pour le même écran).
- **A (recommandé)** : rien du réseau ne se télécharge tout seul (seules les zones de quiétude de l'écran, quelques
  Ko). La fiche du calque et le menu du point central disent « Réseau pas encore calculé ici » et proposent
  « Calculer ici » avec le poids ; en mode Carte ARCEP, la fiche propose « Télécharger ». Dans une zone enregistrée,
  tout se fait au téléchargement de la zone (ligne « Données » d'« Enregistrer une zone »).
- **B** : en ligne, le calcul (ou la carte de l'ARCEP) se fait tout seul pour l'écran (plus simple, mais des Mo à
  chaque déplacement).
- **C** : seulement dans les zones enregistrées.

### 8. Où l'on ajoute ces calques

Images : `img/02-cartes-disponibles-A.png`, `img/02-cartes-disponibles-A-sombre.png` ; aujourd'hui :
`../p41-captures/cartes-disponibles-calques.jpg`.

- **A (recommandé)** : dans « Cartes disponibles ▸ Calques », un groupe « Données ouvertes » après les cartes IGN, comme
  n'importe quel calque.
- **B** : ailleurs, par exemple dans la page « Hors ligne » comme la couverture des tuiles enregistrées.

### 9. La légende sur la carte

Images : `img/03-reseau-carte-A.png` (avec), `img/03-reseau-sans-legende.png` (sans).

- **A (recommandé)** : une pastille sous les boîtes de la carte, là où l'application met déjà la pastille « Partage
  actif » (« Réseau Free · appels et SMS » et les quatre couleurs ; « Quiétude · décembre » pour l'autre calque) ; un
  appui ouvre la fiche du calque.
- **B** : pas de pastille ; la légende et l'opérateur se lisent dans la fiche du calque.

### 10. « Réseau le plus proche » au point central

Images : `img/05-point-central-A.png`, `img/05-point-central-B.png`.

- **A (recommandé)** : le menu du point central dit le réseau au point (« Free : faible · tous les réseaux : bon ») et
  propose « Réseau le plus proche » : **à partir du point central** (le centre de l'écran, pas la position GPS), la
  case la plus proche où l'opérateur passe au moins « moyen », avec distance, cap et dénivelé (« Free moyen à 137 m,
  cap 42° NE, +113 m ») ; un appui en fait la cible du guidage existant.
- **B** : seulement la ligne du réseau au point.

### 11. Un membre du groupe silencieux dans une zone sans réseau

Images : `img/11-membre-sans-reseau.png`, `img/11-membre-sans-reseau-B.png`.

- **A (recommandé)** : dans la liste des membres de la page Partage, sous un membre « Hors ligne », « Dernière
  position sans réseau (calcul) » quand sa dernière position tombe là où aucun réseau ne passe (« Tous les
  réseaux ») : on comprend pourquoi il ne répond plus. Aujourd'hui, « Hors ligne · il y a 47 minutes » dit l'état,
  pas la raison.
- **B** : rien ; « Hors ligne » seul.

### 12. Alerte à l'entrée d'une zone de quiétude active

Images : `img/12-alerte-entree.png`, `img/08-zones-affichees.png`.

- **A (recommandé)** : une option du panneau « Zones affichées », éteinte d'office : pendant l'enregistrement ou le
  suivi d'une trace, le bandeau d'alerte de l'application (« Compris ») quand on entre dans une zone active ;
  vibration et son suivent Réglages ▸ Alertes.
- **B** : pas d'alerte.

## Les données

### 13. D'où ToolMap prend les données du réseau

Images : `img/04-reseau-affiche-arcep.png`, `img/13-calage-arcep.png`.

L'ARCEP ne publie ses cartes qu'en gros fichiers (4G seule : 1,3 Go compressés), sans service de tuiles ; le
fichier des antennes de l'ANFR fait 192 Mo pour la France, mais 2,5 Mo une fois réduit à ce qui sert.
- **A (recommandé)** : la CI de ToolMap prépare les données et les publie dans une release du dépôt public : chaque
  mois le fichier France des antennes (2,5 Mo, téléchargé une fois par le téléphone, puis partout hors ligne) ;
  chaque trimestre les cartes ARCEP découpées en tuiles (le téléphone ne prend que celles de la zone : ≈ 40 Ko par
  carré de 6,8 km avec ses 10 couches, 0,4 à 0,6 Mo pour une zone de 20 × 20 km). Deux workflows de plus, aucun
  serveur.
- **B** : le téléphone interroge directement le site de l'ANFR pour chaque zone ; pas de mode Carte ARCEP tant que
  l'ARCEP n'offre pas de service de tuiles.
- **C** : comme B, et le mode Carte ARCEP abandonné.

### 14. Le mode du réseau quand on ajoute le calque

Images : `img/13-calage-arcep.png`, `img/13-calage-calcul.png`, `img/13-calage-accord.png`.

Mesure à Cervières : le calcul et la carte de l'ARCEP classent pareil 80 % de la zone, mais le calcul est trop
optimiste (17,5 % sans réseau contre 23,6 % pour l'ARCEP) tant qu'il n'est pas calé (tâche prévue).
- **A (recommandé)** : la carte ARCEP là où elle est enregistrée, le calcul ailleurs ; la fiche dit lequel est
  affiché.
- **B** : toujours le calcul (il voit le relief au vallon près et les antennes du mois).
- **C** : toujours la carte ARCEP.

### 15. Biodiv'Sports n'affiche aucune licence

Images : `img/08-fiche-zone.png`, `img/08-fiche-zone-menu.png`, `img/07-quietude-carte-A.png` (crédits de la carte).

Ni mentions légales, ni conditions d'usage, ni licence dans l'API ; d'autres services l'utilisent déjà (Camptocamp,
Visorando, Geotrek…).
- **A (recommandé)** : demander l'accord écrit de Biodiv'Sports (LPO Auvergne-Rhône-Alpes) avant la première release
  qui contient le calque ; d'ici là, il n'existe que dans l'APK de debug. Un message type est dans `rapport.md` § 2.4.
- **B** : publier en citant la source, comme les services qui l'utilisent déjà.
- **C** : se limiter aux zones réglementaires de l'INPN (Licence Ouverte), sans les zones d'espèces.

## Le dépôt public

### 16. Les captures de la carte SCAN 25 de l'IGN dans le dépôt public

Images : les 18 PNG sur « Rando Hiver » (03-A, B, C et sans légende ; 04 sauf 04-plus-donnees ; 05 ; 07 ;
08-fiche-calque-quietude, 08-zones-affichees ; 12) ; les 5 cartes composées d'`assets/` dont ils sont faits
(`letour-free-A.jpg`, `letour-free-B.jpg`, `letour-free-C.jpg`, `fiche-free-A.jpg`, `reference-free-A.jpg`) ; 4
captures de `p41-captures` que la page montre ou reprend (`rando-hiver-z14-sans-snowbase.jpg`,
`rando-hiver-z14-reference.jpg`, `fiche-ign-pentes.jpg`, `conditions-zoom-altitude-et-ou.jpg`). Détail, image par
image, dans `rapport.md` § 2.8.

La session principale vous a posé cette question pour toutes les conceptions à la fois : votre réponse vaut aussi ici.
Faits relevés (rapport § 2.8, d'après les textes officiels lus par la session principale le 2026-12-09) :
OpenStreetMap, IGN Pentes (Licence Ouverte 2.0), les pistes d'OpenSnowMap, les traces de ski de randonnée de la
Fondation Petzl (Licence Ouverte), le relief, l'ARCEP et l'ANFR peuvent figurer dans des images publiques avec leur
crédit, écrit sous chaque image. Le **SCAN 25** de l'IGN, non : il n'est « pas libre de droit », et le montrer en
image demande la **Licence de Reproduction Graphique** de l'IGN, avec « © IGN – année d'édition » et « Copie et
reproduction interdite » ; elle est gratuite pour les impressions de moins de 100000 dm² (barème de l'IGN), mais se
demande quand même. La tolérance de la FAQ de l'IGN (images d'au plus 1000 × 1000 pixels, sans coordonnées, pour un
usage documentaire sans but lucratif, écrite pour cartes.gouv.fr) ne couvre pas ces captures : 1080 × 2400 pixels,
coordonnées dans la boîte du haut. Le SCAN 25 est aussi dans les autres captures « Rando Hiver » de `p41-captures` et
dans des aperçus plus anciens du dépôt (P14, P20, P23, P25, P26, pages « design »).
- **A (recommandé)** : demander à l'IGN la Licence de Reproduction Graphique pour les aperçus ; d'ici là, les nouveaux
  aperçus publics se font sur OpenStreetMap, IGN Pentes ou une autre carte libre, et ceux qui existent restent.
- **B** : continuer comme aujourd'hui, avec le crédit « © IGN » sous chaque image.
- **C** : refaire ces aperçus sur OpenStreetMap et retirer du dépôt les images au SCAN 25 (elles restent dans
  l'historique git).
