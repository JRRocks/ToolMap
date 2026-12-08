# P41.1 et P41.2 — Pente, avalanche (BERA), zone et saison : questions

Aperçus : `index.html` (toutes les images, à ouvrir dans un navigateur), une image PNG par écran dans ce dossier et
son HTML dans `ecrans/`. Spécification : `docs/specs/slope-zone-maps.md`. Rapport : `rapport.md`.

**Deuxième version** (2026-12-08), refaite sur les captures de l'application réelle (0.4.293, 411 × 914 dp) après
l'essai du Master sur l'émulateur. Sur chaque image, une étiquette dit ce qu'elle est :

- **Aujourd'hui · Capture** : l'écran réel, tel quel.
- **Proposé** et **Variante** : le nouveau dessiné à sa vraie taille sur l'écran réel ; les pastilles, l'anneau du
  centre, + − ⇄ et la barre du bas sont ceux de la capture.
- **Approché : carte** : la carte est la capture de « Rando Hiver » changée par calcul (IGN Pentes retirée, renforcée
  ou découpée sur le relief, comme l'application le ferait) : juste aux pentes près, mais pas au pixel près.
- **Dessiné : fond** : aucune capture à ce zoom ou de ces cartes : le fond est dessiné d'après le relief.
- **Exemple** : les bulletins (3 au-dessus de 2200 m, 2 en dessous, versants NW à E, massif du Mont-Blanc) et les
  cartes suisse et italienne de Chamonix – Zermatt ne sont pas réels.

Chaque question a ses choix en lettres ; **le premier est ma recommandation**.

**Votre note sur N1 s'arrête sur « jeux de couleur pour les risques de 1 à 5 ou ».** En attendant la suite, la
question 3 propose plusieurs jeux de couleurs. Si la suite décrit autre chose (un autre jeu, une autre façon de
montrer le risque), je la dessine dès qu'elle m'arrive.

## Le panneau « Conditions d'affichage »

**1. Où ranger les nouvelles conditions (pente, orientation, zone, saison, neige du bulletin) ?** Images
`01-actuel-conditions` (aujourd'hui), `02-A-ajout`, `02-A-panneau`, `02-A-dialogue`, `03-B-panneau`, `04-C-panneau`
(mêmes réglages et même carte dans A, B et C).

- **A. Une ligne par condition ajoutée** (recommandé) : Zoom et Altitude restent comme aujourd'hui ; « Ajouter une
  condition » ajoute Pente, Orientation, Zone, Saison ou Neige du bulletin ; ✕ en retire une. Le panneau reste court
  tant qu'on n'ajoute rien. La pente se saisit dans la même fenêtre que « Zoom du calque ».
- **B. Toutes les lignes, toujours** : les sept conditions affichées, réglées ou non. Rien à chercher, mais le panneau
  monte presque jusqu'aux pastilles et défile.
- **C. Une puce par condition** : les conditions en puces résumées, une seule ouverte à la fois en dessous. Panneau
  court, mais deux gestes pour changer une valeur, et Zoom et Altitude quittent leur place.

**2. En quelle unité écrire les pentes ?** Images `02-A-pourcents` (en pourcents), `02-A-panneau` (en degrés).
Réglages ▸ Unités ▸ « Unité de pente » vaut d'office Pourcents (%), au choix Degrés. 30° = 58 %, 35° = 70 %,
40° = 84 %, 45° = 100 %, 60° = 173 %.

- **A. Suivre le réglage, partout** (recommandé) : pastille, barre, saisie, phrase, légendes de la couche de risque et
  d'IGN Pentes, menu rapide. Un seul réglage pour toutes les pentes de l'application ; qui pense en degrés (la culture
  de l'avalanche : « pentes de 30° », légende d'IGN Pentes) passe le réglage sur Degrés. Les autres aperçus sont
  dessinés avec ce réglage sur Degrés.
- **B. Toujours en degrés** pour la pente, l'orientation et l'avalanche, quel que soit le réglage (qui garde les
  profils et les itinéraires).
- **C. Le réglage, et les degrés entre parenthèses** quand il est sur Pourcents : « dès 70 % (35°) ». Plus long dans
  les pastilles.

## La couche « Risque d'avalanche »

**3. Quelles couleurs pour les niveaux 1 à 5 ?** Images `05-B-couleurs`, `05-A-couleurs`, `05-C-couleurs`,
`08-ign-bulletin`, `05-E-couleurs` (même lieu, même bulletin).

- **B. Échelle chaude, sans vert** (recommandé) : crème, jaune, orange, rouge, violet sombre. Aucun vert, donc rien qui
  dise « vas-y » ; la couleur fonce du 1 au 5, lisible par les daltoniens et en gris.
- **A. Échelle européenne (EAWS)** : vert-jaune, jaune, orange, rouge, rouge et noir, les couleurs du bulletin. Le 1
  vert se lit « sans danger » ; le jaune pur se voit mal sur la neige.
- **C. Une seule couleur** : un rouge de plus en plus fort. Deux niveaux voisins se distinguent mal.
- **D. Pas de couche : IGN Pentes selon le bulletin** (question 6). Le niveau n'est que dans la légende.
- **E. Méthode de réduction** : rouge seulement au-delà de la pente limite du niveau. Déconseillé : tout ce qui n'est
  pas rouge paraît permis.

Où va la légende : **sous les trois pastilles**, à la place et dans le style du bandeau d'alerte (« Arrivée …
Compris »), avec le résumé du bulletin ; + − ⇄ et le bas de la carte restent libres (images `05-…`).

**4. Quelles pentes colorer ?** Images `05-B-couleurs`, `05-F-versants`, `06-fiche-risque`.

- **A. Toutes les pentes de 30° et plus, fort sur les versants du bulletin, pâle sur les autres** (recommandé) :
  « taux de risque selon versant » sans laisser croire qu'un versant non signalé est sans danger.
- **B. Seulement les versants signalés par le bulletin** (`05-F-versants`) : plus lisible, mais les autres versants
  raides restent sans couleur.
- **C. Comme A, avec la pente minimale réglable** (25° à 35°, 30° par défaut) : ligne « Pente minimale » de la fiche
  (`06-fiche-risque`).

**5. Quand le niveau change dans la journée, que montre la carte ?** Image `06-bulletin`.

- **A. Le niveau le plus fort de la journée, le détail dans le bulletin** (recommandé).
- **B. Le niveau de l'heure** : la carte change à midi quand le bulletin donne une évolution.
- **C. Le niveau du matin**, l'évolution seulement dans le bulletin.

## IGN Pentes, SnowBase Map et « Rando Hiver »

**6. Comment « adapter IGN Pentes » au bulletin ?** Images `01-actuel-carte` (aujourd'hui), `08-ign-bulletin`,
`08-B-ign-niveaux`, `15-fiche`.

- **A. IGN Pentes garde ses couleurs, le bulletin règle son opacité** (recommandé) : 75 % sur les versants signalés
  dans la bande du niveau le plus fort, 55 % sur ces versants dans l'autre bande, 30 % (comme aujourd'hui) ailleurs.
  Ses couleurs gardent leur sens (la pente). Interrupteur « Selon le bulletin » dans sa fiche.
- **B. IGN Pentes recolorée aux couleurs du niveau** (`08-B-ign-niveaux`) : les mêmes couleurs voudraient dire tantôt
  la pente, tantôt le risque.
- **C. IGN Pentes inchangée** (`01-actuel-carte`) : seule la couche « Risque d'avalanche » suit le bulletin.

**7. Comment « adapter OpenSnowMap » au bulletin ?** Images `09-neige-actuel` (aujourd'hui), `09-neige-propose`.

- **A. SnowBase Map au-dessus de la neige du bulletin** (recommandé) : condition « Neige du bulletin » ; nord et sud
  chacun à sa limite, est et ouest à mi-chemin ; sans bulletin valable, l'altitude réglée à la main (1550 m dans
  « Rando Hiver »).
- **B. Rien ne change** : SnowBase Map reste au-dessus de 1550 m.

(Recolorer la Pistes Layer selon le risque, proposé dans la première version, est retiré : les pistes des domaines
sont sécurisées, les colorer ferait croire le contraire.)

**8. Le favori « Rando Hiver » suit-il le bulletin ?** Images `15-calques-A`, `15-calques-B`, `08-ign-bulletin`,
`09-neige-propose`.

- **A. Oui, dès que les bulletins sont réglés** (recommandé) : IGN Pentes « selon le bulletin », SnowBase Map
  « au-dessus de la neige du bulletin » ; sans bulletin, les réglages d'aujourd'hui. La couche de risque s'ajoute à
  la main (le favori devient « Rando Hiver (modifié) »).
- **B. A, et la couche « Risque d'avalanche » dans le favori fourni** (six cartes).
- **C. Non** : chacun règle ses calques lui-même.

## Le bulletin

**9. D'où viennent les bulletins ?** Images `07-cle`, `17-catalogue`, `16-premiere-fois`.

- **A. De Météo-France, avec la clé gratuite de chaque utilisateur** (recommandé) : API « Données Publiques BRA » ;
  chacun crée son compte et colle sa clé dans un nouvel onglet Réglages ▸ Avalanche ; aucune clé dans ToolMap,
  aucun serveur entre le téléphone et Météo-France. Puis, sans clé, les bulletins européens (Suisse, Italie,
  Autriche…) dans une tâche à part.
- **B. Par l'API de camptocamp** (bulletins déjà convertis au format européen) : rien à régler pour l'utilisateur,
  mais ToolMap dépendrait d'un service tiers dont les conditions d'usage restent à demander.
- **C. Par un relais ToolMap** (serveur de coordination Firebase) qui garde une clé : rien à régler, mais une clé et
  un service à tenir pour tous les utilisateurs, et des conditions d'usage à vérifier.

La couche se trouve dans Cartes disponibles ▸ Calques, groupe nouveau « Calculées par ToolMap » (`17-catalogue`).

## Zone et saison

**10. Quelles zones ?** Images `12-zone-pays`, `12-zone-massif`, `13-zone-forme`, `10-massifs`.

- **A. Pays, massifs et zones de Croquis** (recommandé) : trois onglets ; une zone se trace avec l'outil Forme ▸ Zone
  de Traces ▸ Croquis, et la condition garde une copie de son contour.
- **B. Pays et massifs seulement** : les mêmes feuilles sans l'onglet Croquis.

(Un éditeur de forme propre au panneau, proposé dans la première version, est retiré : il referait l'outil Forme de
Croquis.)

**11. Quels contours de pays ?** Images `11-pays-actuel`, `11-pays-propose`, `12-zone-pays`.

- **A. Le monde à 100 m, tiré d'OpenStreetMap, dans l'application** (recommandé) : 2,0 Mo, rien à télécharger,
  mention « © OpenStreetMap contributors ».
- **B. L'Europe seule à 100 m** : 345 Ko.
- **C. Natural Earth au 1:10 000 000** : ≈ 1 Mo, domaine public, mais une carte peut déborder ou manquer d'un
  kilomètre le long d'une frontière.
- **D. Pas de pays** : massifs et zones de Croquis seulement.

**12. Comment régler la saison ?** Images `14-saison`, `14-B-mois`, `14-C-prereglages`.

- **A. Du jour au jour, chaque année, avec des préréglages** (recommandé) : Hiver, Été, Saison des bulletins, Toute
  l'année.
- **B. Par mois entiers.**
- **C. Les préréglages seulement.**

## Textes et petites décisions

**13. Les phrases de mise en garde vous conviennent-elles ?** Images `16-premiere-fois`, `05-B-couleurs`,
`06-sans-bulletin`, `20-nuit`, `20-sombre`. (« Pentes de 30° et plus. Une pente sans couleur n'est pas sûre. » ;
« Une pente sans couleur n'est pas sûre : le bulletin ne voit ni les plaques locales ni la neige du jour, et le relief
est calculé au pas de 30 m. » ; « Bulletin du 7 déc. expiré » ; « Pentes de 30° et plus en gris : aucun niveau sans
bulletin valable. »)

- **A. Oui.**
- **B. À revoir** : dites lesquelles.

**14. Quelles lettres pour les versants ?** Image `18-points-cardinaux`.

- **A. Celles de l'application : N, NE, E, SE, S, SW, W, NW** (recommandé) : le cap s'écrit déjà « 265° W ».
- **B. En français partout : N, NE, E, SE, S, SO, O, NO**, le cap compris.

**15. Le menu rapide du centre doit-il dire la pente et le versant ?** Images `19-menu-rapide-actuel`,
`19-menu-rapide`.

- **A. Oui** (recommandé) : « 1854 m · pente 35° SW · relief », tirés du même relief que l'altitude.
- **B. Non** : « 1854 m · relief » comme aujourd'hui.

**16. Dans quel ordre coder ?**

- **A. Pente et orientation d'abord** (recommandé) : utiles tout de suite, sans clé ; puis le bulletin et la couche
  « Risque d'avalanche », IGN Pentes et SnowBase Map selon le bulletin, la zone, la saison, et enfin les bulletins des
  autres pays.
- **B. Le bulletin et la couche de risque d'abord**, les conditions de pente et d'orientation ensuite.
