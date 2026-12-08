# P41.12 et P41.13 — Réseau mobile et zones de quiétude de la faune : questions

Conception du 2026-12-08 (session cloud `p41-couches`). Deux calques nouveaux, dessinés par ToolMap à partir de
données ouvertes et enregistrés avec les zones hors ligne :
- **N15** (P41.12) : **réseau mobile**, avec deux modes, comme vous l'avez demandé : « Calculé » d'après la position
  des antennes (ANFR) et le relief, et « Carte ARCEP » (les cartes de couverture publiées) ;
- **N16** (P41.13) : **zones de quiétude de la faune** (Biodiv'Sports), affichées selon le mois, et signalées quand
  un itinéraire en traverse une.

Aperçus : `index.html` (à ouvrir dans un navigateur ; bouton Jour / Nuit) et `img/` (un PNG par écran, téléphone de
360 × 760 dp). « Aujourd'hui » : rendu du code actuel (version 0.4.293) par les tests Robolectric. « Proposé » :
dessin en HTML aux couleurs de ToolMap, sur un fond de relief dessiné à partir des altitudes (les cartes IGN ne sont
pas joignables depuis la session). Le réseau des aperçus est **calculé pour de vrai** à partir des antennes réelles
de l'ANFR (Hauts-Plateaux du Vercors) ; les zones de quiétude, l'itinéraire, les noms et les positions de personnes
sont **inventés**. Spec : `docs/specs/calques-donnees.md`. Sources, mesures, tâches : `rapport.md`.

Pour chaque question, la réponse **A** est ma recommandation. Répondre par exemple « 1 A, 2 A, 3 B… », ou « tout
comme recommandé » ; une réponse libre est possible.

## Les deux calques

### 1. Un calque « Réseau mobile » avec deux modes, ou deux calques ?

Images : `img/02-cartes-disponibles-A.png`, `img/02-cartes-disponibles-B.png`, `img/04-fiche-reseau-A.png`,
`img/04-fiche-reseau-arcep.png` ; mesure : `img/13-calage-accord.png`.

- **A (recommandé)** : un seul calque « Réseau mobile » ; sa fiche a un choix **Calculé / Carte ARCEP**, avec le même
  opérateur, le même usage et la même légende : on compare les deux d'un geste.
- **B** : deux calques, « Réseau mobile calculé » et « Couverture ARCEP », chacun sa ligne, sa fiche et son œil ; on
  peut les superposer (avec l'opacité).

### 2. Les couleurs du réseau sur la carte

Images : `img/03-reseau-carte-A.png`, `img/03-reseau-carte-B.png`, `img/03-reseau-carte-C.png`.

- **A (recommandé)** : des bleus, du plus foncé (bon) au plus clair (faible), et des hachures rouges là où rien ne passe
  (le motif « Interdit » des croquis). Se lit sur une carte en couleurs sans se confondre avec les forêts ni les
  itinéraires.
- **B** : feu tricolore (vert, jaune, orange, rouge) : plus parlant seul, mais il se confond avec les forêts, les
  pentes de l'IGN et les tracés.
- **C** : rien là où l'on capte ; hachures orange (faible) et rouges (aucun) seulement. Carte nette, mais on ne voit
  plus où le signal est bon.

### 3. L'opérateur affiché d'office

Image : `img/04-fiche-reseau-operateur.png`.

- **A (recommandé)** : celui de la carte SIM du téléphone (lu sans permission) ; sans carte SIM ou à l'étranger :
  « Tous les réseaux ». Les autres se choisissent dans le menu « Opérateur » de la fiche.
- **B** : toujours « Tous les réseaux (appel d'urgence 112) » d'abord.
- **C** : ToolMap demande l'opérateur la première fois qu'on ajoute le calque.

### 4. Les zones de quiétude hors de leur période

Images : `img/07-quietude-carte-A.png`, `img/07-quietude-carte-B.png`, `img/07-quietude-carte-C.png`.

- **A (recommandé)** : contour gris pointillé, sans remplissage : on voit qu'une zone existe pour une autre saison. Les
  zones actives ce mois-ci sont en vert à points (le motif « À préserver » des croquis), pas en orange, couleur des
  itinéraires ; les zones réglementaires en hachures violettes.
- **B** : cachées : seulement ce qui compte ce mois-ci.
- **C** : dessinées comme les actives, quelle que soit la période ; la fiche de chaque zone dit ses mois.

### 5. Le mois des zones de quiétude

Image : `img/08-fiche-calque-quietude.png`.

- **A (recommandé)** : le mois en cours d'office, et un choix « Mois » dans la fiche du calque pour préparer une sortie
  à une autre saison ; la pastille de légende rappelle le mois.
- **B** : toujours le mois en cours.

### 6. Quand un itinéraire traverse une zone de quiétude active

Images : `img/09-itineraire-A.png`, `img/09-itineraire-A-evite.png`, `img/09-itineraire-B.png`,
`img/09-itineraire-C.png`.

- **A (recommandé)** : le panneau de l'itinéraire le dit, avec « Voir » et « Éviter » ; « Éviter » recalcule avec la
  zone comme zone à éviter (BRouter la contourne s'il existe un autre chemin) ; « Annuler » revient au tracé d'avant.
  L'avertissement vient même si le calque est caché, dès que les zones sont sur le téléphone.
- **B** : l'avertissement seul ; on modifie l'itinéraire à la main.
- **C** : les zones actives sont toujours évitées, sans le dire.

### 7. Le calcul du réseau hors des zones enregistrées

Image : `img/04-fiche-reseau-calculer-ici.png`.

Le calcul demande les altitudes de l'écran et de 30 km autour (≈ 4,6 Mo, effacées après le calcul).
- **A (recommandé)** : rien ne se télécharge tout seul ; la fiche du calque et le point central proposent « Calculer
  ici · ≈ 4,6 Mo ». Dans une zone enregistrée, le calcul se fait au téléchargement de la zone.
- **B** : en ligne, le calcul se lance tout seul pour l'écran (plus simple, mais des Mo à chaque déplacement).
- **C** : seulement dans les zones enregistrées.

### 8. Où l'on ajoute ces calques

Images : `img/02-cartes-disponibles-A.png` ; aujourd'hui : `img/01-actuel-cartes-disponibles.png`.

- **A (recommandé)** : dans « Cartes disponibles ▸ Calques », un groupe « Données ouvertes » après les cartes IGN, comme
  n'importe quel calque.
- **B** : ailleurs, par exemple dans la page « Hors ligne » comme la couverture des tuiles enregistrées.

### 9. La légende sur la carte

Images : `img/03-reseau-carte-A.png` (avec), `img/03-reseau-sans-legende.png` (sans).

- **A (recommandé)** : une pastille en bas à gauche (« Réseau SFR · appels » et les quatre couleurs ; « Quiétude ·
  décembre » pour l'autre calque) ; un appui ouvre la fiche du calque.
- **B** : pas de pastille ; la légende et l'opérateur se lisent dans la fiche du calque.

### 10. « Réseau le plus proche » au point central

Images : `img/05-point-central-A.png`, `img/05-reseau-le-plus-proche.png`, `img/05-point-central-B.png`.

- **A (recommandé)** : le menu du point central dit le réseau au point (« SFR : bon · tous réseaux : bon ») et propose
  « Réseau le plus proche » : la case la plus proche où l'opérateur passe au moins « moyen », avec distance, direction,
  dénivelé et « Cible ».
- **B** : seulement la ligne du réseau au point.

### 11. Un membre du groupe silencieux dans une zone sans réseau

Image : `img/11-membre-sans-reseau.png`.

- **A (recommandé)** : dans la liste des membres du partage, « Dernière position sans réseau (calcul) » sous un membre
  dont la dernière position tombe là où aucun réseau ne passe (« Tous les réseaux ») : on comprend pourquoi il ne
  répond pas.
- **B** : rien.

### 12. Alerte à l'entrée d'une zone de quiétude active

Image : `img/12-alerte-entree.png`.

- **A (recommandé)** : une option de la fiche du calque, éteinte d'office : pendant l'enregistrement ou le suivi d'une
  trace, une alerte comme celles du suivi existant quand on entre dans une zone active.
- **B** : pas d'alerte.

## Les données

### 13. D'où ToolMap prend les données du réseau

Images : `img/04-fiche-reseau-arcep.png`, `img/13-calage-arcep.png`.

L'ARCEP ne publie ses cartes qu'en gros fichiers (4G seule : 1,3 Go compressés), sans service de tuiles ; le
fichier des antennes de l'ANFR fait 192 Mo pour la France, mais 2,5 Mo une fois réduit à ce qui sert.
- **A (recommandé)** : la CI de ToolMap prépare les données et les publie dans une release du dépôt public : chaque
  mois le fichier France des antennes (2,5 Mo, téléchargé une fois par le téléphone, puis partout hors ligne) ;
  chaque trimestre les cartes ARCEP découpées en tuiles (le téléphone ne prend que celles de la zone). Deux workflows
  de plus, aucun serveur.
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

Image : `img/08-fiche-zone.png`.

Ni mentions légales, ni conditions d'usage, ni licence dans l'API ; d'autres services l'utilisent déjà (Camptocamp,
Visorando, Geotrek…).
- **A (recommandé)** : demander l'accord écrit de Biodiv'Sports (LPO Auvergne-Rhône-Alpes) avant la première release
  qui contient le calque ; d'ici là, il n'existe que dans l'APK de debug. Un message type est dans `rapport.md` § 2.4.
- **B** : publier en citant la source, comme les services qui l'utilisent déjà.
- **C** : se limiter aux zones réglementaires de l'INPN (Licence Ouverte), sans les zones d'espèces.
