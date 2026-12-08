# P41.1 et P41.2 — Pente, avalanche (BERA), zone et saison : questions

Aperçus : `index.html` (toutes les images, à ouvrir dans un navigateur), une image PNG par écran dans ce dossier et
son HTML dans `ecrans/`. Spécification : `docs/specs/slope-zone-maps.md`. Rapport : `rapport.md`.

Chaque question a ses choix en lettres ; **le premier est ma recommandation**. Les bulletins montrés sont des
**exemples** (3 au-dessus de 2200 m, 2 en dessous, versants NO à E, massif du Mont-Blanc), pas de vrais bulletins.
Les cartes sont calculées sur le vrai relief ; le fond et IGN Pentes sont reconstitués (serveurs de l'IGN fermés à la
session).

**Votre note sur N1 s'arrête sur « jeux de couleur pour les risques de 1 à 5 ou ».** En attendant la suite, la
question 2 propose cinq jeux de couleurs. Si la suite décrit autre chose (un autre jeu, une autre façon de montrer le
risque), je le dessine dès qu'elle m'arrive.

## Le panneau

**1. Où ranger les nouvelles conditions (pente, orientation, zone, saison, bulletin) dans le panneau « Conditions
d'affichage » ?** Images `01-actuel-conditions`, `02-A-panneau`, `02-A-ajout`, `03-B-panneau`, `04-C-panneau`.

- **A. Une ligne par condition ajoutée** (recommandé) : Zoom et Altitude restent comme aujourd'hui ; « + Ajouter une
  condition » ajoute Pente, Orientation, Zone, Saison ou Bulletin ; ✕ en retire une. Le panneau reste court tant qu'on
  n'ajoute rien.
- **B. Toutes les lignes, toujours** : les sept conditions affichées, réglées ou non. Rien à chercher, mais le panneau
  couvre presque toute la carte et défile.
- **C. Une puce par condition** : les conditions en puces résumées, une seule réglée à la fois en dessous. Panneau
  court, mais deux gestes pour changer une valeur, et Zoom et Altitude changent de place.

## La couche « Risque d'avalanche »

**2. Quelles couleurs pour les niveaux 1 à 5 ?** Images `05-A-couleurs` à `05-E-couleurs` (même lieu, même bulletin).

- **B. Échelle chaude, sans vert** (recommandé) : crème, jaune, orange, rouge, violet sombre. Aucun vert, donc rien qui
  dise « vas-y » ; la couleur fonce du 1 au 5, lisible par les daltoniens et en gris.
- **A. Échelle européenne (EAWS)** : vert-jaune, jaune, orange, rouge, damier rouge et noir, les couleurs du bulletin.
  Le 1 vert se lit « sans danger » ; le jaune pur se voit mal sur la neige.
- **C. Une seule couleur** : rouge de plus en plus opaque. Deux niveaux voisins se distinguent mal.
- **D. Pas de couche : IGN Pentes selon le bulletin** (voir question 3). Le niveau n'est que dans la légende.
- **E. Méthode de réduction** : rouge seulement au-delà de la pente limite du niveau. Déconseillé : tout ce qui n'est
  pas rouge paraît permis.

**3. Comment « adapter IGN Pentes » au bulletin ?** Images `08-ign-bulletin` (proposé), `01-actuel-carte` (aujourd'hui),
`05-D-couleurs`.

- **A. IGN Pentes garde ses couleurs, le bulletin règle son opacité** (recommandé) : forte sur les versants signalés dans
  la bande du niveau le plus fort, moyenne sur ces versants dans l'autre bande, pâle ailleurs. Les jaunes, oranges et
  rouges gardent leur sens (la pente).
- **B. IGN Pentes recolorée aux couleurs du niveau** : les mêmes couleurs voudraient dire tantôt la pente, tantôt le
  risque ; pas dessiné (je le dessine si vous le voulez).
- **C. IGN Pentes inchangée** : seule la nouvelle couche « Risque d'avalanche » suit le bulletin.

**4. Comment « adapter OpenSnowMap » au bulletin ?** Images `09-neige-actuel`, `09-neige-propose`.

- **A. SnowBase Map au-dessus de la limite de la neige du bulletin** (recommandé) : nord et sud chacun à sa limite,
  est et ouest à mi-chemin ; sans bulletin valable, l'altitude réglée à la main (1550 m dans « Rando Hiver »).
- **B. Rien ne change** : SnowBase Map reste au-dessus de 1550 m.
- **C. A, et la Pistes Layer recolorée selon le risque** : déconseillé, les pistes des domaines sont sécurisées, les
  colorer ferait croire le contraire.

**5. Quelles pentes colorer ?** Image `05-B-couleurs`.

- **A. Toutes les pentes de 30° et plus, fort sur les versants du bulletin, pâle sur les autres** (recommandé) :
  « taux de risque selon versant » sans laisser croire qu'un versant non signalé est sans danger.
- **B. Seulement les versants signalés par le bulletin** : plus lisible, mais les autres versants raides restent sans
  couleur.
- **C. Comme A, avec la pente minimale réglable** (25° à 35°, 30° par défaut) dans la fiche de la couche.

## Le bulletin

**6. D'où viennent les bulletins ?** Image `07-cle`.

- **A. De Météo-France, avec la clé gratuite de chaque utilisateur** (recommandé) : API « Données Publiques BRA » ; chacun
  crée son compte et colle sa clé dans les réglages ; aucune clé dans ToolMap, aucun serveur entre le téléphone et
  Météo-France. Puis, sans clé, les bulletins européens (Suisse, Italie, Autriche…) dans une tâche à part.
- **B. Par l'API de camptocamp** (bulletins déjà convertis au format européen) : rien à régler pour l'utilisateur, mais
  ToolMap dépendrait d'un service tiers dont les conditions d'usage restent à demander.
- **C. Par un relais ToolMap** (serveur de coordination Firebase) qui garde une clé : rien à régler, mais une clé et un
  service à tenir pour tous les utilisateurs, et des conditions d'usage à vérifier.

**7. Quand le niveau change dans la journée, que montre la carte ?** Image `06-bulletin`.

- **A. Le niveau le plus fort de la journée sur la carte, le détail dans la fiche** (recommandé).
- **B. Le niveau de l'heure** : la carte change à midi quand le bulletin donne une évolution.
- **C. Le niveau du matin**, l'évolution seulement dans la fiche.

**8. Le favori « Rando Hiver » suit-il le bulletin ?** Images `15-calques`, `08-ign-bulletin`, `09-neige-propose`.

- **A. Oui, dès qu'une clé est réglée** (recommandé) : IGN Pentes « selon le danger », SnowBase Map « au-dessus de la
  neige » ; sans clé ou sans bulletin, les réglages d'aujourd'hui.
- **B. A, et la couche « Risque d'avalanche » ajoutée au favori.**
- **C. Non** : chacun règle ses calques lui-même.

## Zone et saison

**9. Quelles zones ?** Images `12-zone-pays`, `13-zone-forme`, `10-massifs`.

- **A. Pays, massifs et formes « Zone » du mode Dessin** (recommandé) : une forme se dessine avec l'outil de P28 et la
  condition garde une copie de son contour.
- **B. Pays et massifs, et un éditeur de forme propre au panneau.**
- **C. Pays et massifs seulement.**

**10. Quels contours de pays ?** Images `11-pays-actuel`, `11-pays-propose`.

- **A. Le monde à 100 m, tiré d'OpenStreetMap, dans l'application** (recommandé) : 2,0 Mo, rien à télécharger, mention
  « © les contributeurs d'OpenStreetMap ».
- **B. L'Europe seule à 100 m** : 345 Ko.
- **C. Natural Earth au 1:10 000 000** : ≈ 1 Mo, domaine public, mais une carte peut déborder ou manquer d'un
  kilomètre le long d'une frontière.
- **D. Pas de pays** : massifs et formes seulement.

**11. Comment régler la saison ?** Image `14-saison`.

- **A. Du jour au jour, chaque année, avec des préréglages** (recommandé) : Hiver, Été, Saison des bulletins, Toute
  l'année.
- **B. Par mois entiers.**
- **C. Les préréglages seulement.**

## Textes et ordre du travail

**12. Les phrases de mise en garde vous conviennent-elles ?** Images `16-premiere-fois`, `05-B-couleurs`, `06-expire`.
(« Pentes de 30° et plus. Une pente sans couleur n'est pas sûre. » ; « Ce que montre cette couche » ; « Bulletin du
8 déc. expiré : connectez-vous pour le mettre à jour. »)

- **A. Oui.**
- **B. À revoir** : dites lesquelles.

**13. Dans quel ordre coder ?**

- **A. Pente et orientation d'abord** (recommandé) : utiles tout de suite, sans clé ; puis le bulletin et la couche
  « Risque d'avalanche », IGN Pentes et SnowBase Map selon le bulletin, la zone, la saison, et enfin les bulletins des
  autres pays.
- **B. Le bulletin et la couche de risque d'abord**, les conditions de pente et d'orientation ensuite.
