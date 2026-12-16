# P41.1 et P41.2 — Pente, avalanche (BERA), zone et saison : questions

Aperçus : `index.html` (toutes les images, à ouvrir dans un navigateur), une image PNG par écran dans ce dossier et
son HTML dans `ecrans/`. Spécification : `docs/specs/slope-zone-maps.md`. Rapport : `rapport.md`.

**Quinzième version** (2026-12-13), après vos réponses de la cinquième page de choix (2026-12-12) : la question 20,
les icônes vers le lien du bulletin, a votre réponse (B, la phrase dans un cadre), et la question 21, que la session
principale a posée d'après ma proposition sur le bandeau d'IGN Pentes, aussi (A, comme le risque). Toutes les
questions ont maintenant leur réponse, notée sous chacune avec les choix qui ne sont pas retenus ; sur les images,
les uns et les autres sont marqués. Les réponses aux questions 19 à 21 de la session des couches, qui touchent la
couche de risque, sont suivies ; toutes les pentes sont en degrés (question 2). Vos réponses mot pour mot : sections
« Vos réponses », à la fin. Aucune image ne montre IGN SCAN 25 Touristique (règle du 2026-12-09, ci-dessous).
Détail : `rapport.md`, § 26 ; les versions précédentes : § 15 à 25. Captures de l'application 0.4.293, 411 × 914 dp.

Les étiquettes de chaque image suivent une seule règle, dans cet ordre (`preview_screens.py check` la vérifie) :

1. **Aujourd'hui** (l'écran réel) ou **Proposé** (un écran nouveau, dessiné à sa vraie taille sur l'écran réel,
   ou une planche hors de l'écran : **Dessiné : planche**, ci-dessous).
2. Les choix qu'elle montre, toujours avec leur lettre (« Q1-A ») : ceux des questions qui la nomment, dans leur
   liste « Images » ou dans un de leurs choix. Toutes les questions ont votre réponse (1 à 21) : après **Retenu**,
   votre réponse ; après **Non retenu**, les autres choix, gardés pour mémoire (avant votre réponse, **Recommandé**
   marquait ce que je recommandais, son premier choix, et **Variante** les autres). Une capture d'aujourd'hui ne
   porte un choix que s'il est « comme aujourd'hui » (Q6-C, Q7-B, Q8-C, Q15-B, tous non retenus). Un choix de la
   session des couches que montre une image porte « Couches » devant son numéro, avec votre réponse :
   **Couches Q21-A** (un seul groupe, « Données ouvertes », retenu : la page du catalogue sous les dialogues de 16)
   et **Couches Q21-B** (deux groupes, dont « Calculées par ToolMap », non retenu : `17-catalogue`).
3. Comment elle est faite : **Capture**, **Approché : carte**, **Dessiné : cartes**, **Dessiné : planche**,
   **Exemple** (ci-dessous) ; **Déconseillé** sur `05-E-couleurs`. Sans aucune de ces étiquettes, un écran
   **Proposé** est dessiné sur une capture, sans carte calculée.

**Cartes libres seulement** (votre règle du 2026-12-09) : aucune image nouvelle ne montre IGN SCAN 25 Touristique.
Les quinze captures qui le montraient (dont huit des « rando-hiver-* ») sont retirées de la branche, l'historique
les garde ; une légende qui en nomme une le dit (« capture retirée le 2026-12-09 »). Les aperçus en gardent les
mesures et ce qui n'est pas la carte (pastilles, anneau, + − ⇄, barre du bas, découpés avec leur opacité exacte).
Dans les aperçus, le fond de « Rando Hiver » est OpenStreetMap, comme dans la capture
`cartes-et-calques-rando-hiver-modifie`. SnowBase Map, qui couvre tout ce qui est dessous, vient de la capture où
elle est réglée à toutes les altitudes ; là où une image montre sa limite (1550 m, ou la neige du bulletin), la
carte du dessous est laissée blanche : la session ne peut pas charger les tuiles d'OpenStreetMap. **Les écrans
proposés montrent donc SnowBase Map à toutes les altitudes** (`02` à `08`, `12-zone-massif`, `13-zone-forme`, `14`,
`15` et `20`), et non au-dessus de la neige du bulletin comme le veut votre réponse à la question 7 (seul
`09-neige-propose` la montre, blanc dessous) : ils seront refaits sur les captures sur OpenStreetMap
(`osm-z14-…`), arrivées sur la branche le 2026-12-09, que je n'ai pas encore employées.

**Cartes** (crédits de `builtin-sources.aqx`, tels que l'application les écrit) : SnowBase Map et Pistes Layer,
« OpenStreetMap contributors (CC-BY-SA) » ; OpenStreetMap, « (c) OpenStreetMap contributors » ; IGN Pentes
(montagne), « IGN » ; Traces_ski_yeti_api, « PETZL » ; relief (Terrarium), « Mapzen, AWS Open Data Terrain Tiles ».
Massifs des bulletins : EAWS (CC0) ; frontières des pays : « © contributeurs OpenStreetMap (ODbL) », la forme de
l'application (question 11).

- **Capture** : l'écran réel, tel quel. Avec **Approché : carte** (`01-actuel-conditions`, `01-actuel-fiche`,
  `09-neige-actuel`), seule la carte, au-dessus du panneau ou de la fiche, est refaite sur des cartes libres.
- Sur un écran **Proposé**, tout ce qui ne change pas vient d'une capture : sur les cartes, les pastilles, l'anneau
  du centre, + − ⇄ et la barre du bas sont ceux de la capture au même zoom (14, 11 ou 10 ; captures retirées le
  2026-12-09), découpés avec leur opacité exacte (la capture en mode nuit, retirée le 2026-12-09, assombrit la
  carte et pas eux) ; en thème sombre, pastilles, anneau et + − ⇄ de la capture conditions-zoom-altitude-sombre
  (capture retirée le 2026-12-09) et barre du bas de la capture carte-sombre (#133443, plus
  sombre que le #163A4A du thème clair) ; là où l'application remonte la barre et + − ⇄ au-dessus d'un panneau, ce
  sont ceux de la capture, déplacés. Le catalogue (16, 17), le menu rapide (19), Réglages (07) et le favori modifié
  (15) sont posés sur leurs captures.
- **Ce qui est nouveau sur un écran d'aujourd'hui est marqué en vert**, pour l'aperçu seulement (l'application ne
  dessine pas ce vert) : fond vert pâle et filet vert à gauche pour une ligne (panneau, fiche, liste des calques) ;
  contour vert pour un bouton (« Ajouter une condition »), une puce (04-C) ou un mot (19). Ne sont pas marqués les
  éléments entièrement nouveaux qui se voient seuls : bandeaux de la carte, feuille du bulletin, page du bulletin
  complet, onglet Réglages ▸ Avalanche, feuilles « Zone du calque », dialogues « Pente du calque », « Pente
  minimale », « Saison du calque » et « Risque d'avalanche » (ses icônes comprises, question 20), liste
  d'« Ajouter une condition », groupes du catalogue (« Données ouvertes » sous les dialogues de 16, « Calculées par
  ToolMap » dans 17, comme les groupes nouveaux de la session des couches) ; leur étiquette « Proposé » et leur
  titre ou leur légende le disent.
- Sur une ligne de calque, le turquoise de l'application (#14918C) garde son sens d'aujourd'hui : ce qui diffère du
  favori (« Ajoutée depuis le favori », `15-calques-A-modifie`) ; les lignes nouvelles (« selon le bulletin »)
  sont grises (#506169), comme « inactif à ce zoom ».
- **Approché : carte** : la carte est calculée sur des cartes libres, comme l'application la dessinerait. SnowBase
  Map : la capture où elle couvre toutes les altitudes ; IGN Pentes à une opacité donnée : sa couverture et ses
  couleurs, tirées des captures sans elle et à 100 % (retirées le 2026-12-09), posées pixel par pixel sur SnowBase
  Map ; SnowBase Map au-dessus d'une limite : blanc dessous, avec les traces et les pistes (au-dessus de 1550 m, le
  calcul redonne la capture de référence, retirée le 2026-12-09, au pixel près) ; mode nuit : la carte × 0,40
  (mesuré). Ce qui est nouveau (pente, versant, couche de risque, zone) est tiré du relief Terrarium, pas de celui
  de l'application : juste aux pentes près, pas au pixel près.
- **Dessiné : cartes** : les cartes suisse et italienne de l'exemple Chamonix – Zermatt n'existent pas dans
  l'application : elles sont dessinées d'après le relief, avec OpenStreetMap en France (aux couleurs de son style
  standard), sous le cadre réel de la capture au zoom 10.
- **Dessiné : planche** : une planche, hors de l'écran, sans téléphone ni rien d'une capture : les cases des
  niveaux à leur taille dans le bandeau (`05-cases`) et les lettres des versants sur deux roses
  (`18-points-cardinaux`).
- **Exemple** : les bulletins (3 au-dessus de 2200 m, 2 en dessous, versants NW à E, massif du Mont-Blanc), le texte
  du bulletin complet et les cartes suisse et italienne de Chamonix – Zermatt ne sont pas réels.

Chaque question a ses choix en lettres ; le premier est ma recommandation. Votre réponse est sous les choix
(« Réponse », avec la date de la page de choix), avec vos mots.

**Votre note sur N1 s'arrête sur « jeux de couleur pour les risques de 1 à 5 ou »**, et elle n'a pas de suite
(« Rien », votre réponse du 2026-12-09) : les jeux de couleurs sont choisis à la question 3.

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

**Réponse (2026-12-09) : A.** « a, une ligne par condition ». Non retenus : B (toutes les lignes, toujours),
C (une puce par condition).

**2. En quelle unité écrire les pentes ?** Images `02-A-panneau` et `02-A-dialogue` (en degrés), `02-A-pourcents`
(en pourcents). Toutes les autres images sont en degrés.

- **A. Suivre le réglage, partout** (recommandé) : Réglages ▸ Unités ▸ « Unité de pente », Pourcents (%) d'office,
  aurait valu pour la pastille, la barre, la saisie, la phrase, les légendes, le menu rapide et l'impression
  (`02-A-pourcents` : « dès 70 % », 35° = 70 %).
- **B. Toujours en degrés** pour la pente, l'orientation et l'avalanche, quel que soit le réglage (qui garde les
  profils et les itinéraires) : `02-A-panneau`, `02-A-dialogue`.
- **C. Le réglage, et les degrés entre parenthèses** quand il est sur Pourcents : « dès 70 % (35°) ». Plus long dans
  les pastilles.

**Réponse (2026-12-09) : B.** « b, toujours en degrés ». Non retenus : A (suivre le réglage, partout), C (le
réglage, et les degrés entre parenthèses). La pente se tape en degrés entiers, de 0 à 60 (« 60° et + »
au bout de la barre, sans borne), la barre avance de 1° ; elle est gardée telle quelle, en degrés (spec, § 4.1).
Partout : panneau, saisie, phrase, légende de la couche de risque (« Pentes de 30° et plus »), classes d'IGN Pentes
(30-35°, 35-40°, 40-45°, 45° et +), pente minimale, menu rapide (« pente 5° S »), impression.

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
- **E. Méthode de réduction** : rouge seulement au-delà de la pente limite du niveau (2 : 40°, 3 : 35°, 4 : 30° sur
  les versants signalés, 5° de plus ailleurs). Déconseillé : tout ce qui n'est pas rouge paraît permis.

**Réponse (2026-12-09) : B.** « b, échelle chaude sans vert ». Non retenus : A (échelle européenne), C (une
seule couleur), D (pas de couche : IGN Pentes selon le bulletin), E (méthode de réduction).

Où va la légende : **sous les trois pastilles**, à la place et dans le style du bandeau d'alerte (« Arrivée …
Compris »), avec le résumé du bulletin ; + − ⇄ et le bas de la carte restent libres (images `05-…`). Sa hauteur suit
son texte (127 dp le plus souvent) ; son action, « Bulletin » (« Détails » dans les aperçus jusqu'à la huitième
version : question 19), ouvre le bulletin du massif (`06-bulletin`). Aucune feuille ne le déplace. Une feuille qui
reste sous lui le laisse voir en entier (`06-bulletin`, `15-calques-A`, `15-calques-B`) ; une feuille qui monte plus
haut (la fiche de la couche, une longue liste de « Cartes et calques ») se dessine par-dessus, comme l'application
le fait aujourd'hui avec les bandeaux du haut de la carte, et n'en laisse voir que le haut (`06-fiche-risque`,
`15-fiche`, `15-calques-A-modifie`) ; il revient en entier quand elle se ferme. Avec la couche de risque et IGN
Pentes selon le bulletin, un seul bandeau : celui de la plus haute des deux dans la pile (`15-calques-B`). Sous le
zoom 12, la couche montre le niveau de chaque massif, teinte et chiffre (`10-massifs`).

**4. Quelles pentes colorer ?** Images `05-B-couleurs`, `05-Q4B-versants`, `06-fiche-risque`, `06-pente-minimale`.

- **A. Toutes les pentes de 30° et plus, fort sur les versants du bulletin, pâle sur les autres** (recommandé) :
  « taux de risque selon versant » sans laisser croire qu'un versant non signalé est sans danger.
- **B. Seulement les versants signalés par le bulletin** (`05-Q4B-versants`) : plus lisible, mais les autres
  versants raides restent sans couleur.
- **C. Comme A, avec la pente minimale réglable** de 25° à 35°, 30° par défaut (la carte de `05-B-couleurs`) :
  ligne « Pente minimale » de la fiche (`06-fiche-risque`), qui ouvre son réglage (`06-pente-minimale`).

**Réponse (2026-12-09) : C.** « c, comme a, pente minimale réglable ». Non retenus : A (la même couche, sans
réglage de la pente minimale), B (seulement les versants signalés). Le réglage est dessiné : question 17.

**5. Quand le niveau change dans la journée, que montre la carte ?** Images `06-bulletin`, `05-B-couleurs` (A),
`05-Q5B-heure`, `05-Q5C-matin`. Exemple : 2 le matin, 3 l'après-midi au-dessus de 2200 m.

- **A. Le niveau le plus fort de la journée, le détail dans le bulletin** (recommandé).
- **B. Le niveau de l'heure** (`05-Q5B-heure`, à 10:00) : la carte change à midi ; elle peut changer pendant la
  course sans qu'on la regarde.
- **C. Le niveau du matin** (`05-Q5C-matin`), l'évolution seulement dans le bandeau et le bulletin : la carte
  sous-estime le risque l'après-midi.

**Réponse (2026-12-09) : A.** « a, le plus fort de la journée ». Non retenus : B (le niveau de l'heure), C (le
niveau du matin).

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

**Réponse (2026-12-09) : A.** « a, opacité selon le bulletin ». Non retenus : B (IGN Pentes recolorée aux
couleurs du niveau), C (IGN Pentes inchangée).

**7. Comment « adapter OpenSnowMap » au bulletin ?** Images `09-neige-actuel` (aujourd'hui), `09-neige-propose`.

- **A. SnowBase Map au-dessus de la neige du bulletin** (recommandé) : condition « Neige du bulletin » ; nord et sud
  chacun à sa limite, est et ouest à mi-chemin ; sans bulletin valable, l'altitude réglée à la main (1550 m dans
  « Rando Hiver »).
- **B. Rien ne change** (`09-neige-actuel`) : SnowBase Map reste au-dessus de 1550 m.

**Réponse (2026-12-09) : A.** « a, au-dessus de la neige du bulletin ». Non retenu : B (rien ne change).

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

**Réponse (2026-12-09) : A.** « a, oui, calques selon le bulletin ». Non retenus : B (A, et la couche de risque
dans le favori fourni), C (non, chacun règle ses calques).

## Le bulletin

**9. D'où viennent les bulletins ?** Images `07-cle`, `07-Q9B-camptocamp`, `07-Q9C-relais`, `17-catalogue`,
`16-premiere-fois`.

- **A. De Météo-France, avec la clé gratuite de chaque utilisateur** (recommandé) : API « Données Publiques BRA » ;
  chacun crée son compte et colle sa clé dans un nouvel onglet Réglages ▸ Avalanche, comme la clé d'une carte du
  catalogue ; ToolMap n'en livre aucune, et aucun serveur n'est entre le téléphone et Météo-France. Puis, sans clé,
  les bulletins européens (Suisse, Italie, Autriche…) dans une tâche à part.
- **B. Par l'API de camptocamp** (`07-Q9B-camptocamp`, bulletins déjà convertis au format européen) : rien à régler
  pour l'utilisateur, mais ToolMap dépendrait d'un service tiers dont les conditions d'usage restent à demander.
- **C. Par un relais ToolMap** (`07-Q9C-relais`, serveur de coordination Firebase) qui garde une clé : rien à
  régler, mais une clé et un service à tenir pour tous les utilisateurs, et des conditions d'usage à vérifier.

**Réponse (2026-12-09) : A.** « a, Météo-France, clé personnelle ». Non retenus : B (l'API de camptocamp), C (un
relais ToolMap).

La couche se trouve dans Cartes disponibles ▸ Calques, dans le groupe « Données ouvertes », avec le réseau mobile,
les zones de quiétude de la faune et l'ombre du soleil : votre réponse à la question 21 de la session des couches, le
2026-12-12 (« a, un seul groupe » ; la page sous le dialogue de `16-premiere-fois`). Non retenu : le groupe nouveau
« Calculées par ToolMap », juste avant « Autres cartes » (B, `17-catalogue`), gardé pour mémoire.

## Zone et saison

**10. Quelles zones ?** Images `12-zone-pays`, `12-zone-massif`, `13-zone-forme`.

- **A. Pays, massifs et zones de Croquis** (recommandé) : trois onglets ; une zone se trace avec l'outil Forme ▸ Zone
  de Traces ▸ Croquis, et la condition garde une copie de son contour.
- **B. Pays et massifs seulement** : les mêmes feuilles sans l'onglet Croquis.

**Réponse (2026-12-09) : A.** « a, pays, massifs, Croquis ». Non retenu : B (pays et massifs seulement).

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

**Réponse (2026-12-09) : A.** « a, monde à 100 m, OpenStreetMap ». Non retenus : B (l'Europe seule), C (Natural
Earth), D (pas de pays).

**12. Comment régler la saison ?** Images `14-saison`, `14-B-mois`, `14-C-prereglages`.

- **A. Du jour au jour, chaque année, avec des préréglages** (recommandé) : Hiver, Été, Saison des bulletins, Toute
  l'année. « Du » et « Au » s'ouvrent sur le calendrier de Material ; seuls le jour et le mois sont gardés.
- **B. Par mois entiers.**
- **C. Les préréglages seulement.**

**Réponse (2026-12-09) : A.** « a, jour au jour, préréglages ». Non retenus : B (par mois entiers), C (les
préréglages seulement).

## Textes et petites décisions

**13. Les phrases de mise en garde vous conviennent-elles ?** Images `16-premiere-fois`, `05-B-couleurs`,
`06-sans-bulletin`, `20-nuit`, `20-sombre`. Toutes en degrés (question 2) :

| Phrase | Où |
|---|---|
| « Pentes de 30° et plus. Une pente sans couleur n'est pas sûre. » | bandeau de la couche |
| « Cette couche colore les pentes de 30° et plus selon le bulletin de Météo-France de leur massif et de leur altitude. » | première activation |
| « Une pente sans couleur n'est pas sûre : le bulletin ne voit ni les plaques locales ni la neige du jour, et le relief est calculé au pas de 30 m. » | première activation |
| « Lisez le bulletin complet avant de partir. » | première activation ; « bulletin complet » est le lien du bulletin (question 18) |
| « Bulletin du 7 déc. expiré » | bandeau sans bulletin valable |
| « Pentes de 30° et plus en gris : aucun niveau sans bulletin valable. » | bandeau sans bulletin valable |

- **A. Oui.**
- **B. À revoir** : dites lesquelles.

**Réponse (2026-12-09) : A.** « a, oui, telles quelles — Avec lien du bulletin ». Non retenu : B (à revoir). Le
lien est dessiné : question 18.

**14. Quelles lettres pour les versants ?** Image `18-points-cardinaux`.

- **A. Celles de l'application : N, NE, E, SE, S, SW, W, NW** (recommandé) : le cap s'écrit déjà « 265° W ».
- **B. En français partout : N, NE, E, SE, S, SO, O, NO**, le cap compris.

**Réponse (2026-12-09) : A.** « a, lettres de l’application ». Non retenu : B (en français partout).

**15. Le menu rapide du centre doit-il dire la pente et le versant ?** Images `19-menu-rapide-actuel`,
`19-menu-rapide`.

- **A. Oui** (recommandé) : « 1844 m · pente 5° S · relief » au point de la capture, tirés du même relief que
  l'altitude.
- **B. Non** : « 1844 m · relief » comme aujourd'hui (`19-menu-rapide-actuel`, la capture).

**Réponse (2026-12-09) : A.** « a, oui, pente et versant ». Non retenu : B (non, comme aujourd'hui).

**16. Dans quel ordre coder ?**

- **A. Pente et orientation d'abord** (recommandé) : utiles tout de suite, sans clé ; puis le bulletin et la couche
  « Risque d'avalanche », IGN Pentes et SnowBase Map selon le bulletin, la zone, la saison, et enfin les bulletins des
  autres pays.
- **B. Le bulletin et la couche de risque d'abord**, les conditions de pente et d'orientation ensuite.

**Réponse (2026-12-09) : A.** « a, pente et orientation d’abord ». Non retenu : B (le bulletin et la couche de
risque d'abord).

## Questions 17 à 19, après vos réponses du 2026-12-09

**17. Le réglage de la pente minimale vous convient-il ?** Images `06-pente-minimale` et, pour B, `06-Q17B-champ`.
Pas d'image d'aujourd'hui : la fonction est nouvelle. Votre réponse c à la question 4 ajoute ce réglage à la couche
de risque : la ligne « Pente minimale » de sa fiche (`06-fiche-risque`) ouvre une fenêtre à curseur, de 25° à 35°,
une coche par degré, la valeur en grand au-dessus, 30° par défaut ; OK l'applique, Annuler la laisse. Les pentes
plus douces restent sans couleur, et la légende le redit (« Pentes de 28° et plus » si l'on choisit 28°).

- **A. Oui** (recommandé).
- **B. À revoir** : dites quoi, par exemple un champ à taper, comme « Zoom du calque » (`06-Q17B-champ` : « Dès »
  30, au clavier, de 25 à 35°), ou d'autres bornes.

**Réponse (2026-12-12) : A.** « a, oui, le curseur convient ». Non retenu : B (à revoir ; le champ à taper de
`06-Q17B-champ`).

**18. Le lien du bulletin vous convient-il ?** Images `16-premiere-fois`, `06-bulletin-complet`, `06-bulletin`.
Pas d'image d'aujourd'hui : la fonction est nouvelle. Votre réponse à la question 13, « Avec lien du bulletin », en
deux points :

1. Dans la fenêtre de première activation, la phrase « Lisez le bulletin complet avant de partir. » reste telle
   quelle ; « bulletin complet », souligné, est le lien (`16-premiere-fois`).
2. Il ouvre le bulletin complet du massif du centre (`06-bulletin-complet`) : le texte de Météo-France, gardé sur le
   téléphone avec le bulletin, lisible hors ligne pendant 7 jours, et en bas « Sur meteofrance.com », la page du
   bulletin chez Météo-France, dans le navigateur (réseau nécessaire). Sans bulletin sur le téléphone (pas encore de
   clé, ou pas de réseau depuis), le lien mène droit à cette page. Le bulletin complet (`06-bulletin-complet`)
   s'ouvre aussi par la ligne « Bulletin complet » du bulletin du massif (`06-bulletin`).

- **A. Oui, les deux** (recommandé).
- **B. À revoir** (pas d'image) : vous dites quoi changer, et pour lequel des deux points.

**Réponse (2026-12-12) : A.** « a, oui, les deux — Rajoute quelque icône pour guidé le regard mais le text doit
rester defacto au bulletin ». Non retenu : B (à revoir). Le texte et le lien restent tels quels ; les icônes :
question 20 (réponse B, la phrase dans un cadre).

**19. Comment nommer l'action du bandeau ?** Images `05-B-couleurs` et `05-Q19B-details`. Pas d'image d'aujourd'hui :
la fonction est nouvelle, le bandeau n'existe pas encore dans l'application. C'est ma proposition, pas une de vos
réponses : l'action du bandeau de la carte ouvre le bulletin du massif (`06-bulletin`) ; elle s'appelait « Détails »
dans les aperçus jusqu'à la huitième version ; puisque c'est le bulletin qu'elle ouvre, je propose de l'appeler
« Bulletin ». La spécification gardait les deux noms jusqu'à votre choix.

- **A. « Bulletin »** (recommandé, `05-B-couleurs`) : le mot dit ce qui s'ouvre, et ne se confond pas avec « Plus ▸
  Détails » de la fiche du calque, qui garde son sens d'aujourd'hui (les détails de la carte) ; toutes les autres
  images du bandeau le portent.
- **B. « Détails »**, son nom dans les aperçus jusqu'à la huitième version (`05-Q19B-details`, redessinée sur des
  cartes libres).

**Réponse (2026-12-12) : A.** « a, nommée « Bulletin » ». Non retenu : B (« Détails »). La spécification ne garde
que « Bulletin ».

## Questions 20 et 21, après vos réponses du 2026-12-12 (quatrième page de choix)

**20. Quelles icônes pour guider le regard vers le lien du bulletin ?** Images `16-icones-A`, `16-icones-B`,
`16-icones-C`. Sans icône, tel que vous l'avez validé à la question 18 : `16-premiere-fois`. Pas d'image
d'aujourd'hui : le dialogue est nouveau. Votre réponse à la question 18 : « Rajoute quelque icône pour guidé le
regard mais le text doit rester defacto au bulletin ». Dans les trois choix, les phrases et le lien « bulletin
complet » restent tels quels ; l'icône du bulletin est celle de la ligne « Bulletin complet » du bulletin du massif
(`06-bulletin`), dans la couleur du lien (#163A4A).

- **A. Une icône devant chaque phrase** (recommandé, `16-icones-A`) : la pente, l'alerte et le bulletin, en colonne à
  gauche du texte ; seule celle du bulletin a la couleur du lien : le regard descend la colonne et s'arrête sur elle.
  Le texte, 34 dp plus étroit, prend une ligne de plus par phrase ; le dialogue grandit de 63 dp.
- **B. La phrase du bulletin dans un cadre** (`16-icones-B`) : sur le gris des vignettes, l'icône du bulletin devant,
  un chevron derrière ; tout le cadre ouvre le bulletin complet, comme le lien. Le plus visible, mais un élément de
  plus dans le dialogue, qui grandit de 47 dp.
- **C. Une seule icône, devant le lien** (`16-icones-C`) : dans la phrase, juste devant « bulletin complet », de la
  couleur du lien et partie du lien. Le plus discret : seule la dernière phrase passe sur deux lignes ; le dialogue
  grandit de 21 dp.

**Réponse (2026-12-12) : B.** « b, la phrase dans un cadre ». Non retenus : A (une icône devant chaque phrase, que je
recommandais), C (une seule icône, devant le lien). La spécification (§ 5.11) suit B : `16-icones-B` est la forme
retenue du dialogue de première activation.

**21. Le bandeau d'IGN Pentes selon le bulletin laisse-t-il, lui aussi, la place à la légende ?** Pas d'image :
aucune ne montre la pastille « Légende » de la session des couches. C'est ma proposition du § 5.12 de la
spécification (quatorzième version), que la session principale a mise sur la cinquième page de choix : votre réponse
à la question 19 de la session des couches (« a, le risque dans la légende ») cache le bandeau de la couche de risque
quand la pastille « Légende » est à l'écran ; le bandeau d'IGN Pentes selon le bulletin (`08-ign-bulletin`), à la
même place et selon les mêmes règles (§ 5.9), ferait de même, par la même raison.

- **A. Oui, comme le risque** (recommandé, ma proposition) : quand la pastille « Légende » est à l'écran, le bandeau
  d'IGN Pentes ne se montre pas ; ses lignes (les quatre classes, l'opacité, la source) sont dans sa section de la
  légende.
- **B. Non** : le bandeau d'IGN Pentes reste à l'écran, avec la pastille.

**Réponse (2026-12-12) : A.** « a, oui, comme le risque ». Non retenu : B (le bandeau reste avec la pastille).
Spécification, § 5.9 et 5.12.

## Vos réponses du 2026-12-12 (quatrième page de choix)

Mot pour mot, telles que la session principale me les a transmises le jour même, et ce que chacune change.

- « Pente 17. le réglage de la pente minimale : a, oui, le curseur convient » : la fenêtre à curseur reste
  (`06-pente-minimale`) ; le champ à taper (`06-Q17B-champ`) n'est pas retenu.
- « Pente 18. le lien vers le bulletin : a, oui, les deux — Rajoute quelque icône pour guidé le regard mais le text
  doit rester defacto au bulletin » : le lien et le bulletin complet restent tels quels ; les icônes sont la question
  20, ci-dessus, avec trois images à valider.
- « Pente 19. le nom de l’action du bandeau : a, nommée « Bulletin » » : la spécification ne garde que « Bulletin » ;
  `05-Q19B-details` n'est pas retenue.
- « Couches 19. bandeau du risque d’avalanche : a, le risque dans la légende » (question 19 de la session des
  couches) : quand la pastille « Légende » est là, le bandeau ne se montre pas ; ses lignes et « Bulletin » sont dans
  la section « Risque d'avalanche » de la légende, qu'un appui sur la pastille ouvre. Quand la couche de risque est
  le seul calque de données à l'écran (ajoutée à « Rando Hiver », comme dans les aperçus d'ici), elle garde son
  bandeau, sans pastille : aucune image d'ici ne change. Spécification, § 5.12.
- « Couches 20. zones ou risque au-dessus : pas de choix — Selon l'ordre des calques, comme tout les cartes /
  calques » : aucun ordre n'est imposé entre la couche de risque et les autres ; l'ordre est celui de la pile, que
  vous réglez comme pour toute carte ou tout calque (Ordre ▸ ↑ ↓ de la fiche). L'ordre que donnait la spécification
  (les couches du relief en haut, puis le risque, puis IGN Pentes) n'est plus que l'ordre de départ, celui des ajouts
  (§ 5.13).
- « Couches 21. un groupe ou deux : a, un seul groupe » : la couche est dans le groupe « Données ouvertes » du
  catalogue (spécification, § 5.6) ; les dialogues de 16 sont refaits sur cette page ; `17-catalogue` (B, le groupe
  « Calculées par ToolMap ») n'est pas retenu, gardé pour mémoire.

Sur la même page, « Couches note 9. pastille « Légende » à valider : a, oui, c’est bon » valide la pastille commune
de la session des couches ; la légende de la couche, qu'elle montre, est au § 5.12 de la spécification.

## Vos réponses du 2026-12-12 (cinquième page de choix)

Mot pour mot, telles que la session principale me les a transmises, et ce que chacune change.

- « Pente 20. icônes autour du lien bulletin : b, la phrase dans un cadre » : la phrase du bulletin va dans un cadre
  gris (#E2ECEF), l'icône du bulletin devant, un chevron derrière ; tout le cadre ouvre le bulletin complet
  (`16-icones-B`, la forme retenue du dialogue de première activation ; spécification, § 5.11). `16-icones-A` et
  `16-icones-C` ne sont pas retenues, gardées pour mémoire.
- « Pente 21. bandeau d’IGN Pentes et légende : a, oui, comme le risque » : quand la pastille « Légende » est à
  l'écran, le bandeau d'IGN Pentes selon le bulletin ne se montre pas, comme celui de la couche de risque ; ses
  lignes sont dans la légende (spécification, § 5.9 et 5.12). Aucune image ne change : aucune ne montre la pastille.

Toutes les questions ont maintenant leur réponse.

## Vos réponses du 2026-12-14 (septième page de choix)

Mot pour mot, telles que la session principale me les a transmises, et ce que chacune change (rapport, § 60).

- « Pente 23. bulletins des autres pays : c, plus tard » : rien sur les bulletins des autres pays pour l'instant ;
  l'ancienne tâche P41.1.9 sort du plan, l'idée va dans `docs/idees-futur.md` (spécification, § 5.8).
- « Pente 24. contour de « + Ajouter une condition » : a, sans contour » : le bouton texte en pilule d'aujourd'hui,
  déjà codé ; rien ne change.
- « Pente 25. bandeau, deux autres formes du bulletin : b, partout / au nord, au sud » : « Niveau 2 partout » et
  « 3 au nord, 2 au sud » (« à l'est », « à l'ouest » pour un bulletin coupé est / ouest) ; ce n'était pas ma
  recommandation (A), la spécification (§ 5.6) et le code suivent B.
- « Pente 26. massif sans aucun bulletin reçu : a, pas de bulletin valable » : bandeau gris « Pas de bulletin
  valable » ; « Connectez-vous pour le recevoir. » ; « Réessayer » (`rendus/60-jamais-recu.png`).
- « Pente 27. bandeau sans clé et hors saison : a, les deux bandeaux » : « Pas de clé Météo-France » avec l'action
  « Réglages », et « Pas de bulletin (hors saison) » avec « Réessayer » (`rendus/60-sans-cle.png`,
  `rendus/60-hors-saison.png`).
- « Pente 28. pastille « limite du jour » : a, sans crayon » : déjà codé ainsi (P41.1.8.3) ; rien ne change.
- « Pente 29. sources dans « Aide et à propos » : a, les deux lignes » : « Contours des pays » et « Massifs des
  bulletins » en fin de « Cartes et données » (aperçu `rendus/55-a-propos-credits.png`).
- « Pente 30. ordre des pays de « Zone du calque » : a, cochés, proches, puis alphabétique » : déjà codé ainsi
  (P41.2.3) ; rien ne change.
- « Pente 31. ligne « Zone » du panneau : a, ainsi » : déjà codée ainsi (P41.2.3, ✕ remis au bout de la ligne le
  2026-12-14) ; rien ne change.

Toutes les questions ont maintenant leur réponse.

## Question 32, après l'essai de la version d'essai au texte agrandi (2026-12-14)

**32. Sous les barres d'altitude et de pente, où va « centre 1854 m » quand les trois repères ne tiennent pas sur une
ligne ?** Images `rendus/64-reperes-411.png` (écran de 411 dp, avec les marges de 12 dp de la version d'essai) et
`rendus/64-reperes-etroits.png` (360 et 320 dp). Chaque planche montre d'abord la version d'essai et la 0.4.292 publique
(fd589a1) : les mots se collent, « 4800 m et + » se coupe lettre par lettre à × 2. Puis la branche d'aujourd'hui
(3de1532) : le centre se coupe à son tour. Avec le texte à × 1 sur un écran de 411 dp, rien ne change dans aucun choix :
les trois repères tiennent sur une ligne, comme dans l'aperçu validé. Dans les trois choix, quand la place manque :

- « 0 m » et « 4800 m et + » restent entiers sur une ligne, chacun sous son bout de la barre, poussé vers le bord
  seulement s'il le faut (à × 2 sur 320 dp, « 0 m » passe sous la colonne du nom) ;
- les deux repères de la barre de pente (« 0° », « centre 35° », « 70° et + ») suivent la même règle.

Les trois choix :

- **A. Le centre sur une deuxième ligne, au milieu** : sous les deux bornes, centré sous la barre.
- **B. Le centre sur une deuxième ligne, sous le repère brun** (recommandé) : sous les deux bornes, centré sous le
  trait brun de la barre, qu'il nomme (sans dépasser le panneau). Le lien entre le chiffre et le trait reste visible.
- **C. Le centre sous la valeur, à gauche** : sous la pastille « toutes », comme « centre SO » sous la pastille de
  l'orientation. La ligne grandit vers le haut ; à × 2, le centre y passe sur deux lignes.

**Réponse (2026-12-15) : B.** « b, sous le repère brun ». Non retenus : A (au milieu) et C (sous la valeur). Codé
(rapport, § 69) : `rendus/67-code-reperes-etroits.png` montre l'aperçu et le code côte à côte.

## Questions 33 et 34, après l'essai de la version d'essai 0.4.1205 (2026-12-14)

**33. « Saison du calque » sur un écran de 320 dp : garder la fenêtre d'un bord à l'autre ?** Image
`rendus/65-saison-320-marges.png`. Sur un écran de 411 dp, la fenêtre fait 320 dp, avec une marge de 45 dp de chaque côté,
comme dans l'aperçu validé `14-saison`. C'est Android qui choisit ces 320 dp, pour toute fenêtre de l'application dont le
contenu prend toute la largeur. Sur un écran de 320 dp, la même règle donne une fenêtre d'un bord à l'autre, comme pour
les autres fenêtres de valeurs de l'application (« Zoom du calque », « Altitude », « Pente »). L'aperçu ne dessinait pas
d'écran de 320 dp.

- **A. Ainsi** (recommandé) : comme les autres fenêtres de valeurs ; les puces tiennent sur deux rangées.
- **B. Des marges de 16 dp** : la fenêtre fait 288 dp ; « Toute l'année » passe sur une troisième rangée, et « 30 avr. »
  perd son point, faute de place dans le champ. Pour être cohérente, la règle irait aussi aux autres fenêtres de valeurs,
  dont le code est commun à toute l'application.

**Réponse (2026-12-15) : A.** « a, ainsi ». Non retenu : B (des marges de 16 dp). Rien ne change dans le code.

**34. La pastille de valeur (« toutes », « dès 13 », « dès 35° ») : quelle couleur en thème clair ?** Image
`rendus/65-pastilles-contraste.png`. Aujourd'hui, son texte, son crayon et son contour sont du turquoise du thème
(#14918C) : 3,85:1 sur blanc, sous le minimum de 4,5:1 pour un texte (WCAG AA). Déjà ainsi dans la 0.4.292. Le thème a un
turquoise foncé, celui du texte d'une puce choisie (« Hiver ») : #0B5B57, 7,9:1. La pastille est commune à l'application
(aussi dans « Partage » et dans l'opacité et les couleurs des calques de « Cartes et calques ») : le choix vaut pour toutes. En thème sombre, rien ne change.

- **A. Ainsi** : tout en turquoise #14918C.
- **B. Texte et crayon en #0B5B57, contour turquoise** (recommandé) : le texte se lit à 7,9:1 ; le contour garde la
  couleur de l'application (3,85:1, au-dessus des 3:1 d'un contour).
- **C. Tout en #0B5B57** : texte, crayon et contour foncés ; la pastille se distingue moins du reste du panneau.

**Réponse (2026-12-15) : B.** « b, texte et crayon foncés ». Non retenus : A (tout turquoise) et C (tout foncé). Codé
pour toute l'application (rapport, § 69) : `rendus/67-code-pastille-clair.png`.

## Questions 35 et 36, le bandeau du risque qui reste à l'écran (2026-12-15)

Votre demande du 2026-12-15 : « Permet de caché la légende risque avalanche, qui est persistent ». Quand la couche de
risque est le seul calque de données à l'écran, son bandeau reste sous les pastilles du haut, sans pastille « Légende »
(spécification, § 5.12) : rien ne le cache, sauf éteindre la couche. Images `66-actuel-clair`, `66-actuel-sombre`,
`66-actuel-sombre-13`.

**35. Comment masquer le bandeau du risque ?** Images `66-A-ouvert-clair`, `66-A-replie-clair`, `66-A-replie-sombre`,
`66-A-ouvert-sombre-13`, `66-A-replie-sombre-13`, `66-B-ouvert-clair`, `66-B-range-clair`, `66-B-range-sombre`,
`66-B-ouvert-sombre-13`, `66-B-range-sombre-13`, `66-C-replie-clair`, `66-C-replie-sombre`, `66-C-replie-sombre-13`.

- **A. Un chevron, puis une bande d'une ligne** (recommandé) : un chevron ⌃ au bout de la ligne des niveaux replie le
  bandeau en une bande d'une ligne, à la même place : les niveaux du bulletin, le massif et un chevron ⌄. La toucher
  rouvre le bandeau. C'est le geste « la bande et un chevron » que vous avez choisi pour les panneaux (réponses
  Soleil 15 et 16), et les niveaux restent visibles sur la carte.
- **B. Un ✕, puis la pastille « Légende »** : un ✕ au même endroit range le bandeau dans la pastille « Légende » des
  couches, sous les autres pastilles. La toucher ouvre la légende, avec la section du risque. Les niveaux ne se voient
  plus sur la carte.
- **C. Un chevron, puis une pastille du risque** : le chevron de A ; replié, le bandeau devient une pastille de la forme
  des autres, sous elles : les niveaux, le massif et un chevron ⌄. Elle cache moins de carte que la bande de A.

Dans les trois cas :

- au prochain lancement, le bandeau reste replié ou rangé : le choix est gardé ;
- au changement de massif et à l'arrivée d'un nouveau bulletin, il reste replié ou rangé ; la bande ou la pastille de
  A et C disent le massif et les niveaux du moment, la légende de B suit ;
- quand le niveau monte (le plus haut niveau du massif du centre dépasse celui du moment où vous l'avez replié), le
  bandeau se rouvre seul, une fois ;
- le bandeau d'IGN Pentes selon le bulletin a le même geste et les mêmes règles (réponse Pente 21 : « comme le
  risque »), avec son propre choix gardé.

**Réponse (2026-12-15) : B.** « b, dans la pastille « Légende » — et mettre legend en haut à droite pour libérer de
l'espace au centre de l'écran ». Non retenus : A (le chevron et la bande) et C (le chevron et la pastille du risque).
Le ✕ et ses règles sont codés (rapport, § 69) : `rendus/67-code-bandeau-clair.png`,
`rendus/67-code-bandeau-sombre-13.png`. La place de la pastille « Légende » (en haut à droite) passera d'abord par un
aperçu, avec la session d'essai : la pastille n'est pas dans cette branche.

**36. Au texte agrandi (× 1,3), comment se présente le titre du bandeau ?** Images `66-A-ouvert-sombre-13`,
`66-B-ouvert-sombre-13` et `66-titre-B-sombre-13`. Aujourd'hui (version d'essai 0.4.1206), il est coupé :
« Risque d'avalanche · Mont-… » (`66-actuel-sombre-13`). À la taille normale, rien ne change dans aucun choix.

- **A. Sur deux lignes** (recommandé) : « Risque d'avalanche · » puis « Mont-Blanc », le nom du massif entier. C'est
  déjà ainsi dans la branche depuis le commit 3de1532 (demande de la session principale du 2026-12-14 : « corrige ce
  qui est coupé ») ; il reste à votre choix.
- **B. Le massif sur la ligne des niveaux** : le titre ne dit que « Risque d'avalanche », et la ligne suivante commence
  par le massif : « Mont-Blanc · 3 au-dessus de 2200 m… ».

**Réponse (2026-12-15) : A.** « a, sur deux lignes ». Non retenu : B (le massif sur la ligne des niveaux). Déjà codé
(3de1532) ; rien ne change.

## Vos réponses du 2026-12-15 (neuvième page de choix)

Mot pour mot, telles que la session principale me les a transmises, et ce que chacune change (rapport, § 69).

- « Pente 32. « centre » sous les barres quand la place manque : b, sous le repère brun » : quand les trois repères
  ne tiennent pas sur une ligne, « centre 1854 m » (ou « centre 35° ») passe sur une deuxième ligne, centré sous le
  trait brun de la barre, sans sortir du panneau ; les bornes restent entières sur la première.
- « Pente 33. « Saison du calque » sur un écran étroit : a, ainsi » : rien ne change.
- « Pente 34. couleur de la pastille de valeur en thème clair : b, texte et crayon foncés » : texte et crayon en
  #0B5B57, contour turquoise, dans toute l'application ; en thème sombre, rien ne change.
- « Pente 35. masquer le bandeau du risque : b, dans la pastille « Légende » — et mettre legend en haut à droite pour
  libérer de l'espace au centre de l'écran » : un ✕ au bout de la ligne des niveaux range le bandeau (risque et
  IGN Pentes, chacun son choix gardé) ; il se rouvre seul quand le niveau monte. La pastille en haut à droite passera
  d'abord par un aperçu, avec la session d'essai.
- « Pente 36. titre du bandeau à votre taille de texte : a, sur deux lignes » : déjà ainsi ; rien ne change.

Toutes les questions ont maintenant leur réponse.

## Question 37, après l'essai de la version d'essai 0.4.1212 (2026-12-16)

**37. « Zone du calque » sur un écran étroit au texte agrandi : où va « appliqué tout de suite » quand la place
manque ?** Images `72-zone-mots-clair` et `72-zone-mots-sombre` (colonnes : aujourd'hui, A, B ; lignes : 411 dp
× 1,0, 320 dp × 1,3, 260 dp × 1,3 et 320 dp × 2,0). Aujourd'hui, la note se met à droite de Dedans | Dehors, dans la
place qui reste. Sur l'émulateur, à 320 dp et au texte 1,3 fois plus grand, cette place est trop étroite : la note est
coupée au milieu d'un mot (« appliqu / é tout / de suite »). La police des images est un peu plus étroite que celle de
l'émulateur : la coupure y apparaît plus loin, à 260 dp. Les noms des onglets (« Massi / f », « Croqu / is ») ne sont
déjà plus coupés : leur marge est réduite, sans rien changer à l'aspect (rapport, § 72).

- **A. Sous les boutons s'il le faut** (recommandé) : la note reste à droite de Dedans | Dehors quand son mot le plus
  long y tient, comme dans l'aperçu validé ; sinon elle passe sur la ligne suivante, sous les boutons, alignée à
  gauche. À 411 dp, rien ne change.
- **B. Toujours sous les boutons** : la note est sous Dedans | Dehors sur tous les écrans, à 411 dp aussi.

Dans les deux cas, Dedans et Dehors gardent leur largeur ; ils s'élargissent seulement quand leur nom ne tient plus
(texte 2 fois plus grand), pour ne pas le couper.

**Au texte 2 fois plus grand, à 320 dp, le nom de l'onglet « Croquis » reste coupé (« Croqui »), dans les deux choix
comme aujourd'hui** : il faudrait des onglets plus petits ou défilants, à voir à part si vous le souhaitez.

**Réponse (2026-12-16) : A, choix par défaut.** Nouvelle méthode demandée par l'utilisateur le 2026-12-16 (« arrête
de me poser systématiquement des questions… code jusqu'à la fin ») : la recommandation est codée sans attendre
(rapport, § 73). Non retenu : B (toujours sous les boutons). Capture du code : `rendus/73-code-zone-mots-clair.png`.
Les noms des onglets au texte 2 fois plus grand sont aussi corrigés, par défaut : ils sont juste assez réduits pour
tenir, plutôt que coupés.
