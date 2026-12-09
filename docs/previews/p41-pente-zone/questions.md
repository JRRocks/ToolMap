# P41.1 et P41.2 — Pente, avalanche (BERA), zone et saison : questions

Aperçus : `index.html` (toutes les images, à ouvrir dans un navigateur), une image PNG par écran dans ce dossier et
son HTML dans `ecrans/`. Spécification : `docs/specs/slope-zone-maps.md`. Rapport : `rapport.md`.

**Huitième version** (2026-12-09), après le contre-essai de la septième (83aa8a3) : noms d'image jamais coupés à
leur tiret dans les légendes, contrastes de la question 3 donnés pour chaque échelle, avec l'exception du 5 de A,
étiquette « Dessiné : planche » définie ci-dessous, pour `05-cases` et `18-points-cardinaux` (détail :
`rapport.md`, § 19 ; les versions précédentes : § 15 à 18). Captures de l'application 0.4.293, 411 × 914 dp.

Les étiquettes de chaque image suivent une seule règle, dans cet ordre (`preview_screens.py check` la vérifie) :

1. **Aujourd'hui** (l'écran réel) ou **Proposé** (un écran nouveau, dessiné à sa vraie taille sur l'écran réel,
   ou une planche hors de l'écran : **Dessiné : planche**, ci-dessous).
2. Les choix qu'elle montre, toujours avec leur lettre (« Q1-A ») : ceux des questions qui la nomment, dans leur
   liste « Images » ou dans un de leurs choix. Après **Recommandé**, ceux que je recommande (le premier choix de leur
   question) ; après **Variante**, les autres (`08-ign-bulletin` et `18-points-cardinaux` ont les deux). Une capture
   d'aujourd'hui ne porte un choix que s'il est « comme aujourd'hui » (Q6-C, Q7-B, Q8-C, Q15-B).
3. Comment elle est faite : **Capture**, **Approché : carte**, **Dessiné : cartes**, **Dessiné : planche**,
   **Exemple** (ci-dessous) ; **Déconseillé** sur `05-E-couleurs`. Sans aucune de ces étiquettes, un écran
   **Proposé** est dessiné sur une capture, sans carte calculée.

- **Capture** : l'écran réel, tel quel.
- Sur un écran **Proposé**, tout ce qui ne change pas vient d'une capture : sur les cartes, les pastilles, l'anneau
  du centre, + − ⇄ et la barre du bas sont ceux de la capture au même zoom (14, 11 ou 10), découpés avec leur
  opacité exacte (la capture en mode nuit assombrit la carte et pas eux) ; en thème sombre, pastilles, anneau et
  + − ⇄ de la capture conditions-zoom-altitude-sombre et barre du bas de la capture carte-sombre (#133443, plus
  sombre que le #163A4A du thème clair) ; là où l'application remonte la barre et + − ⇄ au-dessus d'un panneau, ce
  sont ceux de la capture, déplacés. Le catalogue (16, 17), le menu rapide (19), Réglages (07) et le favori modifié
  (15) sont posés sur leurs captures.
- **Ce qui est nouveau sur un écran d'aujourd'hui est marqué en vert**, pour l'aperçu seulement (l'application ne
  dessine pas ce vert) : fond vert pâle et filet vert à gauche pour une ligne (panneau, fiche, liste des calques) ou
  un groupe (groupe « Calculées par ToolMap » du catalogue : 16, 17) ; contour vert pour un bouton (« Ajouter une
  condition »), une puce (04-C) ou un mot (19). Ne sont pas marqués les éléments entièrement nouveaux qui se voient
  seuls : bandeaux de la carte, feuille du bulletin, onglet Réglages ▸ Avalanche, feuilles « Zone du calque »,
  dialogues « Pente du calque », « Saison du calque » et « Risque d'avalanche », liste d'« Ajouter une condition » ;
  leur étiquette « Proposé » et leur titre le disent.
- Sur une ligne de calque, le turquoise de l'application (#14918C) garde son sens d'aujourd'hui : ce qui diffère du
  favori (« Ajoutée depuis le favori », `15-calques-A-modifie`) ; les lignes nouvelles (« selon le bulletin »)
  sont grises (#506169), comme « inactif à ce zoom ».
- **Approché : carte** : la carte est calculée sur les captures, comme l'application la dessinerait. IGN Pentes à une
  opacité donnée : pixel par pixel entre la capture sans IGN Pentes et celle à 100 % (à 30 %, l'écart moyen avec la
  capture de référence est de 2,6 / 255) ; SnowBase Map au-dessus d'une limite : la capture sans SnowBase Map dessous,
  celle de SnowBase Map partout dessus (0,1 / 255 à 1550 m) ; les deux à la fois (`15-*`) : la seconde, plus l'opacité
  d'IGN Pentes au-delà de 30 % tirée de la première ; mode nuit : la carte × 0,40 (mesuré). Ce qui est nouveau (pente,
  versant, couche de risque, zone) est tiré du relief Terrarium, pas de celui de l'application : juste aux pentes
  près, pas au pixel près.
- **Dessiné : cartes** : les cartes suisse et italienne de l'exemple Chamonix – Zermatt n'existent pas dans
  l'application : elles sont dessinées d'après le relief, sous le cadre réel de la capture au zoom 10.
- **Dessiné : planche** : une planche, hors de l'écran, sans téléphone ni rien d'une capture : les cases des
  niveaux à leur taille dans le bandeau (`05-cases`) et les lettres des versants sur deux roses
  (`18-points-cardinaux`).
- **Exemple** : les bulletins (3 au-dessus de 2200 m, 2 en dessous, versants NW à E, massif du Mont-Blanc) et les
  cartes suisse et italienne de Chamonix – Zermatt ne sont pas réels.

Chaque question a ses choix en lettres ; **le premier est ma recommandation**.

**Votre note sur N1 s'arrête sur « jeux de couleur pour les risques de 1 à 5 ou »**, et elle n'a pas de suite
(« Rien », votre réponse du 2026-12-09) : les jeux de couleurs sont à choisir à la question 3, sur les aperçus.

## Le panneau « Conditions d'affichage »

**1. Où ranger les nouvelles conditions (pente, orientation, zone, saison, neige du bulletin) ?** Images
`01-actuel-conditions` (aujourd'hui), `02-A-ajout`, `02-A-panneau`, `02-A-dialogue`, `02-A-pourcents`, `03-B-panneau`,
`04-C-panneau` (mêmes réglages et même carte dans A, B et C).

- **A. Une ligne par condition ajoutée** (recommandé) : Zoom et Altitude restent comme aujourd'hui ; « Ajouter une
  condition » ajoute Pente, Orientation, Zone, Saison ou Neige du bulletin ; ✕ en retire une. Le panneau reste court
  tant qu'on n'ajoute rien. La pente se saisit dans la même fenêtre que « Zoom du calque ».
- **B. Toutes les lignes, toujours** : les sept conditions affichées, réglées ou non. Rien à chercher, mais le panneau
  monte presque jusqu'aux pastilles et défile.
- **C. Une puce par condition** : les conditions en puces résumées, une seule ouverte à la fois en dessous. Panneau
  court, mais deux gestes pour changer une valeur, et Zoom et Altitude quittent leur place.

**2. En quelle unité écrire les pentes ?** Images `02-A-pourcents` (en pourcents), `02-A-panneau` (en degrés).
Réglages ▸ Unités ▸ « Unité de pente » vaut d'office Pourcents (%), au choix Degrés. 30° = 58 %, 35° = 70 %,
40° = 84 %, 45° = 100 %, 60° = 173 %. Sont dessinés en pourcents, le réglage par défaut : 02-A-dialogue,
02-A-pourcents, la couche de risque (05-A, 05-B, 05-C, 05-Q4B, 05-Q5B, 05-Q5C, 06-fiche-risque, 06-bulletin,
06-sans-bulletin, 10-massifs, 15-calques-B, 15-calques-A-modifie), IGN Pentes (08-ign-bulletin, 15-calques-A,
15-fiche), 16-premiere-fois et 19-menu-rapide. Sont en degrés : le panneau (02-A-ajout, 02-A-panneau, 03-B, 04-C),
05-E et les exemples en degrés de la question 13 (20-nuit, 20-sombre) ; la légende de chacun redonne en pourcents
chaque pente que l'écran écrit en degrés (`preview_screens.py check` le vérifie, comme ces deux listes).

Quel que soit le choix, la pente est **gardée en millièmes de tangente** (70 % → 700, 35° → 700) : on tape un nombre
entier dans l'unité du réglage, et chaque unité relit ce qu'on y a tapé ; l'autre unité montre la valeur arrondie
(71 % se lit « 35° »), et changer d'unité ne change rien à la carte. La barre avance d'un pas de l'unité : 1 % de 0 à
« 173 % et + », ou 1° de 0 à « 60° et + » (spec, § 4.1).

- **A. Suivre le réglage, partout** (recommandé) : pastille, barre, saisie, phrase, légendes de la couche de risque et
  d'IGN Pentes, menu rapide, impression. Un seul réglage pour toutes les pentes de l'application ; qui pense en
  degrés (la culture de l'avalanche : « pentes de 30° », légende d'IGN Pentes) passe le réglage sur Degrés.
- **B. Toujours en degrés** pour la pente, l'orientation et l'avalanche, quel que soit le réglage (qui garde les
  profils et les itinéraires).
- **C. Le réglage, et les degrés entre parenthèses** quand il est sur Pourcents : « dès 70 % (35°) ». Plus long dans
  les pastilles.

## La couche « Risque d'avalanche »

**3. Quelles couleurs pour les niveaux 1 à 5 ?** Images `05-B-couleurs`, `05-A-couleurs`, `05-C-couleurs`,
`08-ign-bulletin`, `05-E-couleurs` (même lieu, même bulletin) et la planche des cases `05-cases`. Dans la
légende, les niveaux du bulletin ont leur couleur pleine, un anneau et un chiffre sombre, blanc ou noir selon la
case (4,5:1 au moins, sauf le 5 de A : chiffre blanc cerné de noir, 4,00:1 contre ses carrés rouges) ; les niveaux
absents, leur couleur pâlie (mêlée à 62 % de blanc), un fin filet et un chiffre sombre. En thème clair, les cases
absentes se voient à peine sur le fond #D3EEEC du bandeau : celles de l'exemple (1, 4 et 5) y font 1,14 à 1,84:1
pour l'échelle B, et le filet du 1 1,16:1 ; de 1,01 à 1,84:1 selon l'échelle, 2,20:1 pour le gris du 5 de A. En
sombre, elles se voient (planche `05-cases` : chaque niveau au bulletin puis absent, en clair et en sombre, pour B,
A et C).

- **B. Échelle chaude, sans vert** (recommandé) : crème, jaune, orange, rouge, violet sombre. Aucun vert, donc rien qui
  dise « vas-y » ; la couleur fonce du 1 au 5, lisible par les daltoniens et en gris.
- **A. Échelle européenne (EAWS)** : vert-jaune, jaune, orange, rouge, rouge et noir, les couleurs du bulletin. Le 1
  vert se lit « sans danger » ; le jaune pur se voit mal sur la neige.
- **C. Une seule couleur** : un rouge de plus en plus fort. Deux niveaux voisins se distinguent mal ; dans la
  légende, un niveau absent pâli prend la couleur d'un niveau plus bas (le 5 absent celle du 2 présent, le 4 absent
  presque), et seul l'anneau les distingue.
- **D. Pas de couche : IGN Pentes selon le bulletin** (question 6). Le niveau n'est que dans la légende.
- **E. Méthode de réduction** : rouge seulement au-delà de la pente limite du niveau (2 : 40° (84 %), 3 : 35°
  (70 %), 4 : 30° (58 %) sur les versants signalés, 5° de plus ailleurs). Déconseillé : tout ce qui n'est pas rouge
  paraît permis.

Où va la légende : **sous les trois pastilles**, à la place et dans le style du bandeau d'alerte (« Arrivée …
Compris »), avec le résumé du bulletin ; + − ⇄ et le bas de la carte restent libres (images `05-…`). Sa hauteur
suit son texte (127 dp le plus souvent) ; son action « Détails » ouvre le bulletin du massif (`06-bulletin`).
Aucune feuille ne le déplace. Une feuille qui reste sous lui le laisse voir en entier (`06-bulletin`,
`15-calques-A`, `15-calques-B`) ; une feuille qui monte plus haut (la fiche de la couche, une longue liste de
« Cartes et calques ») se dessine par-dessus, comme l'application le fait aujourd'hui avec les bandeaux du haut de
la carte, et n'en laisse voir que le haut (`06-fiche-risque`, `15-fiche`, `15-calques-A-modifie`) ; il revient en
entier quand elle se ferme. Avec la couche de
risque et IGN Pentes selon le bulletin, un seul bandeau : celui de la plus haute des deux dans la pile
(`15-calques-B`). Sous le zoom 12, la couche montre le niveau de chaque massif, teinte et chiffre (`10-massifs`).

**4. Quelles pentes colorer ?** Images `05-B-couleurs`, `05-Q4B-versants`, `06-fiche-risque`.

- **A. Toutes les pentes de 30° et plus, fort sur les versants du bulletin, pâle sur les autres** (recommandé) :
  « taux de risque selon versant » sans laisser croire qu'un versant non signalé est sans danger.
- **B. Seulement les versants signalés par le bulletin** (`05-Q4B-versants`) : plus lisible, mais les autres
  versants raides restent sans couleur.
- **C. Comme A, avec la pente minimale réglable** (25° à 35°, soit 47 % à 70 % ; 30° = 58 % par défaut) : ligne
  « Pente minimale » de la fiche (`06-fiche-risque`).

**5. Quand le niveau change dans la journée, que montre la carte ?** Images `06-bulletin`, `05-B-couleurs` (A),
`05-Q5B-heure`, `05-Q5C-matin`. Exemple : 2 le matin, 3 l'après-midi au-dessus de 2200 m.

- **A. Le niveau le plus fort de la journée, le détail dans le bulletin** (recommandé).
- **B. Le niveau de l'heure** (`05-Q5B-heure`, à 10:00) : la carte change à midi ; elle peut changer pendant la
  course sans qu'on la regarde.
- **C. Le niveau du matin** (`05-Q5C-matin`), l'évolution seulement dans le bandeau et le bulletin : la carte
  sous-estime le risque l'après-midi.

## IGN Pentes, SnowBase Map et « Rando Hiver »

**6. Comment « adapter IGN Pentes » au bulletin ?** Images `01-actuel-carte` et `01-actuel-fiche`
(aujourd'hui), `08-ign-bulletin`, `08-B-ign-niveaux`, `15-fiche`.

- **A. IGN Pentes garde ses couleurs, le bulletin règle son opacité** (recommandé) : 75 % sur les versants signalés
  dans la bande du niveau le plus fort, 55 % sur ces versants dans l'autre bande, 30 % (comme aujourd'hui) ailleurs.
  Ses couleurs gardent leur sens (la pente). Interrupteur « Selon le bulletin » dans sa fiche.
- **B. IGN Pentes recolorée aux couleurs du niveau** (`08-B-ign-niveaux`) : les mêmes couleurs voudraient dire tantôt
  la pente, tantôt le risque.
- **C. IGN Pentes inchangée** (`01-actuel-carte`, `01-actuel-fiche`) : seule la couche « Risque d'avalanche » suit
  le bulletin.

**7. Comment « adapter OpenSnowMap » au bulletin ?** Images `09-neige-actuel` (aujourd'hui), `09-neige-propose`.

- **A. SnowBase Map au-dessus de la neige du bulletin** (recommandé) : condition « Neige du bulletin » ; nord et sud
  chacun à sa limite, est et ouest à mi-chemin ; sans bulletin valable, l'altitude réglée à la main (1550 m dans
  « Rando Hiver »).
- **B. Rien ne change** (`09-neige-actuel`) : SnowBase Map reste au-dessus de 1550 m.

(Recolorer la Pistes Layer selon le risque, proposé dans la première version, est retiré : les pistes des domaines
sont sécurisées, les colorer ferait croire le contraire.)

**8. Le favori « Rando Hiver » suit-il le bulletin ?** Images `01-actuel-calques` (aujourd'hui),
`15-calques-A`, `15-calques-A-modifie`, `15-calques-B`, `15-fiche`. Chaque calque seul : `08-ign-bulletin` (IGN
Pentes, question 6) et `09-neige-propose` (SnowBase Map, question 7).

- **A. Oui, dès que les bulletins sont réglés** (recommandé) : IGN Pentes « selon le bulletin », SnowBase Map
  « au-dessus de la neige du bulletin » ; sans bulletin, les réglages d'aujourd'hui. La couche de risque s'ajoute à
  la main (le favori devient « Rando Hiver (modifié) », comme aujourd'hui quand on ajoute une carte :
  `15-calques-A-modifie`).
- **B. A, et la couche « Risque d'avalanche » dans le favori fourni** (six cartes).
- **C. Non** (`01-actuel-calques`) : chacun règle ses calques lui-même.

## Le bulletin

**9. D'où viennent les bulletins ?** Images `07-cle`, `07-Q9B-camptocamp`, `07-Q9C-relais`, `17-catalogue`,
`16-premiere-fois`.

- **A. De Météo-France, avec la clé gratuite de chaque utilisateur** (recommandé) : API « Données Publiques BRA » ;
  chacun crée son compte et colle sa clé dans un nouvel onglet Réglages ▸ Avalanche, comme la clé d'une carte du
  catalogue ; ToolMap n'en livre aucune, et aucun serveur n'est entre le téléphone et Météo-France. Puis, sans clé, les bulletins européens (Suisse, Italie,
  Autriche…) dans une tâche à part.
- **B. Par l'API de camptocamp** (`07-Q9B-camptocamp`, bulletins déjà convertis au format européen) : rien à régler
  pour l'utilisateur, mais ToolMap dépendrait d'un service tiers dont les conditions d'usage restent à demander.
- **C. Par un relais ToolMap** (`07-Q9C-relais`, serveur de coordination Firebase) qui garde une clé : rien à
  régler, mais une clé et un service à tenir pour tous les utilisateurs, et des conditions d'usage à vérifier.

La couche se trouve dans Cartes disponibles ▸ Calques, groupe nouveau « Calculées par ToolMap » (`17-catalogue`).

## Zone et saison

**10. Quelles zones ?** Images `12-zone-pays`, `12-zone-massif`, `13-zone-forme`.

- **A. Pays, massifs et zones de Croquis** (recommandé) : trois onglets ; une zone se trace avec l'outil Forme ▸ Zone
  de Traces ▸ Croquis, et la condition garde une copie de son contour.
- **B. Pays et massifs seulement** : les mêmes feuilles sans l'onglet Croquis.

(Un éditeur de forme propre au panneau, proposé dans la première version, est retiré : il referait l'outil Forme de
Croquis.)

**11. Quels contours de pays ?** Images `11-pays-actuel`, `11-pays-propose`, `12-zone-pays`, `12-Q11D-sans-pays`.

- **A. Le monde à 100 m, tiré d'OpenStreetMap, dans l'application** (recommandé) : 2,0 Mo, rien à télécharger,
  mention « © contributeurs OpenStreetMap (ODbL) », la forme que l'application écrit déjà.
- **B. L'Europe seule à 100 m** : 345 Ko. En Europe, les mêmes images que A ; hors d'Europe, l'onglet Pays est vide.
- **C. Natural Earth au 1:10 000 000** : ≈ 1 Mo, domaine public, mais une carte peut déborder ou manquer d'un
  kilomètre le long d'une frontière : à peine 5 dp au zoom 10 de l'image 11-pays-propose, mais jusqu'à 75 dp au zoom 14
  (pas d'image : il faudrait une carte suisse au zoom 14).
- **D. Pas de pays** (`12-Q11D-sans-pays`) : massifs et zones de Croquis seulement ; une frontière se trace à la
  main.

**12. Comment régler la saison ?** Images `14-saison`, `14-B-mois`, `14-C-prereglages`.

- **A. Du jour au jour, chaque année, avec des préréglages** (recommandé) : Hiver, Été, Saison des bulletins, Toute
  l'année. « Du » et « Au » s'ouvrent sur le calendrier de Material ; seuls le jour et le mois sont gardés.
- **B. Par mois entiers.**
- **C. Les préréglages seulement.**

## Textes et petites décisions

**13. Les phrases de mise en garde vous conviennent-elles ?** Images `16-premiere-fois`, `05-B-couleurs` et
`06-sans-bulletin` (en pourcents), `20-nuit` et `20-sombre` (en degrés). Chaque phrase suit l'unité de pente, en
pourcents par défaut :

| En pourcents (par défaut) | En degrés |
|---|---|
| « Pentes de 58 % et plus. Une pente sans couleur n'est pas sûre. » | « Pentes de 30° et plus. Une pente sans couleur n'est pas sûre. » |
| « Cette couche colore les pentes de 58 % et plus selon le bulletin de Météo-France de leur massif et de leur altitude. » | « … les pentes de 30° et plus … » |
| « Une pente sans couleur n'est pas sûre : le bulletin ne voit ni les plaques locales ni la neige du jour, et le relief est calculé au pas de 30 m. » | (la même) |
| « Lisez le bulletin complet avant de partir. » | (la même) |
| « Bulletin du 7 déc. expiré » | (la même) |
| « Pentes de 58 % et plus en gris : aucun niveau sans bulletin valable. » | « Pentes de 30° et plus en gris : aucun niveau sans bulletin valable. » |

- **A. Oui.**
- **B. À revoir** : dites lesquelles.

**14. Quelles lettres pour les versants ?** Image `18-points-cardinaux`.

- **A. Celles de l'application : N, NE, E, SE, S, SW, W, NW** (recommandé) : le cap s'écrit déjà « 265° W ».
- **B. En français partout : N, NE, E, SE, S, SO, O, NO**, le cap compris.

**15. Le menu rapide du centre doit-il dire la pente et le versant ?** Images `19-menu-rapide-actuel`,
`19-menu-rapide`.

- **A. Oui** (recommandé) : « 1844 m · pente 9 % S · relief » au point de la capture (en degrés : « pente 5° S »),
  tirés du même relief que l'altitude.
- **B. Non** : « 1844 m · relief » comme aujourd'hui (`19-menu-rapide-actuel`, la capture).

**16. Dans quel ordre coder ?**

- **A. Pente et orientation d'abord** (recommandé) : utiles tout de suite, sans clé ; puis le bulletin et la couche
  « Risque d'avalanche », IGN Pentes et SnowBase Map selon le bulletin, la zone, la saison, et enfin les bulletins des
  autres pays.
- **B. Le bulletin et la couche de risque d'abord**, les conditions de pente et d'orientation ensuite.
