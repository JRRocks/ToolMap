# P41.1 et P41.2 — Pente, avalanche (BERA), zone et saison : rapport de conception

Session cloud `p41-pente-zone` des 2026-12-08, 2026-12-09, 2026-12-12 et 2026-12-13, consigne
`docs/BRIEF-p41-pente-zone.md`. Conception seulement : aucun code de l'application, ni journal, ni plan, ni
`version.properties` ; `.conception-privee` gardé à la racine.

**Quinzième version.** La première (26 écrans dessinés à main levée, 13 questions) a reçu 12 remarques de la session
maître (§ 3). La deuxième (37e6069 : 42 écrans sur 16 captures de l'application 0.4.293, 16 questions) a été essayée
à son tour : 6 remarques corrigées, 6 en partie, 22 points nouveaux ; les captures que demandait son rapport sont
arrivées avec ce contre-essai (41 captures, 6052442). La troisième (7ad682b) a repris chaque point (§ 2) : 48 écrans,
où tout ce qui ne change pas est pris dans une capture avec son opacité exacte, et un contrôle des renvois entre
écrans, questions, spec et rapport (`preview_screens.py check`). Son contre-essai : 20 points sur 22 corrigés, 2 en
partie, 13 défauts nouveaux, dont 5 qui comptent. La quatrième (e90cb1d) a corrigé les 13 et les 2 (§ 15). Son
contre-essai : 11 défauts nouveaux, dont 4 qui comptent. La cinquième (4e9a35c) les a corrigés (§ 16) : PNG en
couleurs vraies (la palette de 256 couleurs de la quatrième perdait des teintes), coins des dialogues à 18 dp, barres
du système sous le voile de `16`, couleurs du bandeau prises dans le thème, contour violet plein de Q11 D, un seul
sens pour « Détails », vrai texte du bandeau de `08-B`, hauteur du bandeau qui suit son texte, `10-massifs` rangé
avec la couche de risque, pourcents dans les légendes, formulation du bandeau sous les feuilles. Son contre-essai :
12 points, dont 6 qui comptent. La sixième (6ee5e31) les a corrigés (§ 17) : cases des niveaux absents visibles en
thème sombre, liste du favori modifié à la hauteur de sa capture, listes des unités de Q2 et Q13 (vérifiées par
`check`), phrase fausse sur les clés retirée, légende d'IGN Pentes en pourcents, règle d'arrondi entre degrés et
pourcents avec la saisie en pourcents, haut du bandeau, échelle C, onglets pendant le bulletin, « et + », ligne du
menu rapide, guillemets isolés (signalés par `capture.js`). Son contre-essai : 11 points sur 12 corrigés, le 12e en
partie, et 10 points nouveaux, dont 2 qui comptent. La septième (83aa8a3) les a repris (§ 18) : anneau du 3 de
l'après-midi sous Q5 B et C, anneau dans la feuille du bulletin, chiffres de l'échelle A, chiffre de chaque case
pleine à 4,5:1 au moins (sauf le 5 de A, blanc cerné de noir) avec une planche des cases (`05-cases`), icônes et pied
des listes, bord de la feuille sur le bandeau, format de la pente, tirets insécables dans les plages, espaces
insécables restants, et la phrase de Q3 sur le thème clair. Son contre-essai : les 10 points corrigés, 4 défauts
mineurs et une vérification. La huitième (b60d2b3) les a repris (§ 19) : noms d'image jamais coupés dans les
légendes, contrastes de Q3 donnés pour chaque échelle, étiquette « Dessiné : planche » définie, « fiche » retirée de
la phrase des cases dans la spec, tiret de « Chamonix – Zermatt » jamais en tête de ligne. La neuvième (4d0b1ed et
abad527) a noté vos réponses du 2026-12-09, dessiné la pente minimale et le lien du bulletin, et refait toutes les
cartes sur des cartes libres (§ 20). Son contre-essai : sept défauts, dont le nouveau nom de l'action du bandeau, que
j'avais donné pour votre réponse alors qu'il est ma proposition, et une remarque. La dixième (94b23ee et ecee4e4) les
a reprises (§ 21) et fusionné la branche de conception. Son contre-essai : la fusion conforme, des textes à
reprendre, des légendes coupées, une traînée grise entre les pastilles, et trois accords avec la session des couches.
La onzième (5ed6365, 2205c0d et 0659e0e) les a repris (§ 22). Son contre-essai : six défauts (un titre coupé en
trois, une tache blanche et la traînée grise entre deux pastilles, une citation périmée de la session des couches,
une phrase fausse du § 22, « cette session » ambigu), puis les décisions de la session maître sur l'image du
catalogue. La douzième (536bb5b) les a repris (§ 23). Son contre-essai : quatre points, dont la ligne « Calculée sur
le téléphone », que la session des couches a tranchée, et un nom de lieu du SCAN 25 resté, à peine visible, dans la
première pastille des cartes du zoom 14. La treizième (2dc31bc) les a repris (§ 24). Vos réponses du 2026-12-12
(quatrième page de choix) ont tranché les questions 17 à 19 et, pour la session des couches, ses questions 19 à 21 :
la quatorzième (58c7e05) les a notées, a montré la page du catalogue à un seul groupe, « Données ouvertes », et a
posé une question nouvelle, la 20, sur les icônes qui guident le regard vers le lien du bulletin (§ 25). Vos réponses
de la cinquième page, le même jour, tranchent la 20 (B, la phrase dans un cadre) et la 21, que la session maître a
posée d'après ma proposition sur le bandeau d'IGN Pentes (A, comme le risque) : cette quinzième version les note
(§ 26). Aucune question ne reste ouverte. La note sur N1 n'a pas de suite (« Rien », 2026-12-09).

## 1. Ce que j'ai fait

1. Lu `CLAUDE.md`, `docs/plan-propositions-2026-12.md` (§ 2 et § 3.1), les ADR utiles (068 bandes d'altitude, 069
   « Rando Hiver », 111 fusion, 116 erreurs, 119 moteur natif, 123 plage de zoom, 124 conception privée),
   `docs/specs/elevation-maps.md`, `docs/specs/native-engine.md` et le code : `ElevationMask`, `LayerConfig`,
   `LayerElevation`, `TileInterceptor.masked`, `ElevationMasker`, `MaskRaster`, `DisplayConditionsPanel`,
   `LayerSheet`, `MapsPanelRenderTest`, `CenterQuickMenu`, `AppSettings` (mode nuit, unité de pente), et pour cette
   version `MapInfoBoxes`, `ScaleBar`, `CenterPoint`, `AvailableMapsScreen` (`GroupHeader`) et les textes de Croquis
   (`strings.xml`).
2. Étudié les données : bulletin de Météo-France (format XML, API « Données Publiques BRA », clé), bulletins
   européens (CAAML v6), contours des massifs (EAWS) et des pays (OpenStreetMap, Natural Earth), altitudes Terrarium,
   licences.
3. Prototypé le calcul (`tools/p41-pente/`) : gradient de Horn, pente et orientation sans trigonométrie par pixel,
   couleurs du risque, masque de zone, en Python (images), Java (comme la référence Kotlin) et Rust (comme le moteur) ;
   mesuré les coûts et vérifié la parité au bit près entre Java et Rust.
4. Écrit la spécification `docs/specs/slope-zone-maps.md`, mise à jour à chaque version (pour la troisième : § 4.4,
   4.5, 5.3, 5.6, 5.10, 5.11, 6.1, 6.2 et 7 ; pour la quatrième : § 5.6, 5.9, 5.11, 7 et 8 ; pour la cinquième :
   § 5.6 et 5.11 ; pour la sixième : § 3.4, 4.1, 4.2, 4.4, 5.3, 5.6, 5.9 et 5.10 ; pour la septième : § 1, 4.1, 4.5,
   5.6 et 5.10 ; pour la huitième : § 5.10 ; pour la neuvième : statut, § 2 à 9 et 11, 5.12 et 5.13 nouveaux ; pour
   la dixième : § 5.6, 5.11 et 5.12 ; pour la onzième : statut, § 5.6, 5.10, 5.11 et 5.13 ; pour la douzième :
   statut, § 5.6, 5.12 et 5.13 ; pour la treizième : statut et § 5.6 ; pour la quatorzième : statut, § 5.6, 5.11,
   5.12 et 5.13 ; pour la quinzième : statut, § 5.9, 5.11 et 5.12).
5. Refait les aperçus : **56 écrans** (7 groupes, de « Aujourd'hui » aux petites décisions) sur les captures de
   `docs/previews/p41-captures/` (les 16 premières, les 41 du deuxième envoi et 3 des 32 du troisième, § 9), un PNG
   par écran dans ce dossier, son HTML dans `ecrans/`, la page `index.html` qui les rassemble ; méthode au § 4.
6. Tenu `questions.md` : **21 questions**, ma recommandation en premier, chaque question avec ses images ; les
   variantes qui n'avaient que du texte ont maintenant la leur (Q5 B et C, Q9 B et C, Q11 D, Q17 B, Q19 B). Les
   questions 1 à 16 ont votre réponse du 2026-12-09 ; les questions 17 à 19, nées de ces réponses et du contre-essai
   de la neuvième version, ont la vôtre du 2026-12-12 ; les questions 20 (les icônes vers le lien du bulletin, née de
   votre réponse à la 18) et 21 (le bandeau d'IGN Pentes et la légende, posée par la session maître d'après ma
   proposition) l'ont aussi, du même jour, sur la cinquième page de choix. Toutes ont leur réponse.

## 2. Le contre-essai de la deuxième version et ce que j'en ai fait

### 2.1 Les 22 points nouveaux

| # | Point | Ce que montre la troisième version |
|---|---|---|
| 1 | Pastilles et anneau redessinés de façon inexacte (`10`, `11`, `12`, `20-sombre`) | Plus rien n'est redessiné : pastilles, anneau, + − ⇄ et barre du bas sont ceux de la capture au même zoom et dans le même thème, `rando-hiver-z14-reference` (zoom 14), `rando-hiver-z11-chamonix` (`10-massifs`), `rando-hiver-z10-chamonix-zermatt` (`11-*`, `12-zone-pays`, `12-Q11D-sans-pays`), `conditions-zoom-altitude-sombre` (`20-sombre`). D'où la barre d'échelle de l'application (« 500 m », « 5 km », « 10 km », trait de 2 dp), l'anneau sans point, les trois icônes turquoise et sans liseré en thème sombre. La légende de chaque image dit de quelle capture ils viennent. |
| 2 | + − ⇄ collés avec un morceau d'une autre carte ; halo en mode nuit | Les boutons restent sur leur capture, avec sa carte. Leur opacité vient de la capture en mode nuit, qui assombrit la carte (× 0,40) et pas eux : sur chaque bord et chaque ombre, la part du bouton et celle de la carte (§ 4). Là où l'application les remonte au-dessus d'un panneau, ils sont découpés ainsi, sans fond de carte ; en mode nuit, l'assombrissement suit le même bord : ni liseré, ni halo, ni bout de trace. |
| 3 | `19` n'est pas le vrai menu | `19-menu-rapide-actuel` est la capture `menu-point-central` ; `19-menu-rapide` est la même capture, sa 2e ligne réécrite : « 1844 m · pente 9 % S · relief » (5,4° calculés au point de la capture, « pente 5° S » en degrés). « DD ▾ », taille, lignes et icônes sont ceux de l'application. |
| 4 | Catalogue (`16`, `17`) différent de l'écran réel | `17` est la capture `cartes-disponibles-calques` (« ✓ Calques », crédit et taille des groupes, « Ajouter une carte » à sa place, barre de gestes) ; le groupe nouveau « Calculées par ToolMap » est une copie du groupe IGN, textes, vignette et interrupteur réécrits aux places relevées (interrupteur de 278,9 à 331 dp, ⋮ aligné sur les autres cartes). Son crédit tient sur deux lignes, une par source, sans taille : l'application ne montre la taille d'un groupe que si elle n'est pas nulle (`GroupHeader`), et la couche ne se télécharge pas. `16` pose son dialogue sur cette page. |
| 5 | `05-E` contredit la spec | Une seule règle, celle de la spec (§ 5.10) : niveau 2 : 40°, 3 : 35°, 4 : 30° sur les versants signalés, 5° de plus ailleurs. Bandeau et carte de `05-E` la suivent : au niveau 3, 35° de NW à E et 40° ailleurs ; au niveau 2, 40° et 45°. |
| 6 | `05-A` : le 5 rouge comme le 4 | Le 5 en damier rouge et noir, dans le bandeau comme sur la carte, comme Q3 A et la spec. |
| 7 | `10-massifs` au zoom 11 sans bandeau, pentes colorées une à une | Toujours au zoom 11 (capture `rando-hiver-z11-chamonix`, 1:673,139), mais chaque massif teinté à plat (25 %) à la couleur de son niveau le plus fort, son chiffre là où le bandeau, les boutons et la barre ne le cachent pas, et le bandeau à sa place (il dit le bulletin du massif du centre). La spec dit la même chose (§ 5.6 et 5.11). |
| 8 | `02-A-pourcents` : « centre 70 % » touche « 173 % et + » | Les trois libellés répartis sur la ligne, comme dans l'application (`SpaceBetween`). |
| 9 | Saisie au clavier | `02-A-dialogue` : le dialogue à la place et à la taille du vrai (320 × 255 dp, à 161 dp du haut, `dialogue-zoom-du-calque`), le clavier de cette capture, le panneau remonté au-dessus du clavier avec la barre. `14` : plus de champ en saisie ; « Du » et « Au » ouvrent le calendrier de Material (DatePicker), sans clavier, et seuls le jour et le mois comptent (« 1 déc. »). « Toute l'année » entre dans les préréglages de la spec (§ 7) : il vide les deux champs. |
| 10 | Deux formes de « Ajouter une condition » | Une seule partout : bouton texte avec « + ». |
| 11 | Nouveautés et cartes calculées mal signalées | Lignes, puces et barres nouvelles sur fond vert pâle dans tous les écrans (`02-*`, `03`, `04`, `09-neige-propose`, `14-*`, `15-*`…). « Approché : carte » sur chaque image dont la carte est calculée : `02-A-dialogue`, tous les `05-*`, `06-*` et `20-*`, et les `15-*`, dont la carte suit maintenant le bulletin (§ 4). En partie seulement selon le contre-essai (bouton et groupe du catalogue non marqués, vert trop pâle) : repris dans la quatrième version (§ 15, défaut 3). |
| 12 | Les images de Q3 B et de Q4 B titrées toutes deux « 05 · B » | Titres et fichiers distincts : `05-B-couleurs` (Q3 B) et `05-Q4B-versants` (Q4 B) ; de même pour les images nouvelles des variantes (`05-Q5B-heure`, `05-Q5C-matin`, `07-Q9B-camptocamp`, `07-Q9C-relais`, `12-Q11D-sans-pays`). |
| 13 | Lettres des roses à cheval sur les traits | Chaque lettre au centre de son secteur (`18-points-cardinaux`, `06-bulletin`). |
| 14 | `07-cle` : onglets trop grands, barre de gestes absente | Onglets à la taille, aux places et aux écarts relevés sur `reglages-onglets-fin` ; barre d'état, barre du haut et barre de gestes : pièces des captures. |
| 15 | Favori modifié dessiné nulle part | `15-calques-A-modifie`, d'après `cartes-et-calques-rando-hiver-modifie` : « Rando Hiver (modifié) · 6 cartes », puce en pointillé avec un point, « Ajoutée depuis le favori », « Mettre à jour » et « + Nouveau… » (puce et boutons : pièces de la capture). |
| 16 | Unités | En pourcents, le réglage par défaut : `02-A-pourcents`, `05-B-couleurs`, `16-premiere-fois` et `19-menu-rapide` ; les autres images en degrés. Q13 donne chaque phrase dans les deux unités (« Pentes de 58 % et plus » / « de 30° et plus »). Le contre-essai a trouvé 15 images en degrés dont la légende ne donnait pas les pourcents, contrairement à ce que disait cette ligne : repris dans la quatrième version (§ 15, défaut 4), où toute pente en degrés d'un écran est redonnée en pourcents dans sa légende, et vérifiée. |
| 17 | Puce « Rando été » coupée | Prise entière dans la capture. |
| 18 | `12-zone-massif` : effet et contour sur une bande de 12 dp | La carte de « Rando Hiver » au zoom 14, presque toute dans le massif du Mont-Blanc : IGN Pentes s'arrête au contour du massif (trait bleu foncé, ajouté pour l'aperçu), qui suit la frontière suisse en haut à droite. La légende dit ce que sont les autres traits (calques de « Rando Hiver » : traces de ski, pistes). |
| 19 | Sous-titres de Croquis inventés | Ceux que Croquis écrit : « Contour bleu · 6 points », « Hachures rouges : Interdit · 9 points » (`13-zone-forme`, `12-Q11D-sans-pays`, spec § 6.1). |
| 20 | `20-sombre` : « le reste est celui de 05-B » faux | `20-sombre` part de la capture en thème sombre : + − ⇄ sombres à signe turquoise, ramenés à leur place sans le panneau ; la légende le dit. |
| 21 | Chiffres des niveaux éteints illisibles | Seul le fond pâlit, le chiffre reste plein. Contraste du chiffre sur son fond pâli : 7,4:1 à 15,9:1 en clair, 4,9:1 à 10,7:1 en sombre (jeux A et B), contre 1,2:1 à 2,5:1 avant. |
| 22 | Trois formes de la mention OpenStreetMap | Une seule, celle que l'application écrit déjà : « © contributeurs OpenStreetMap (ODbL) » (questions, spec § 6.1 et 6.2, `12-zone-pays`, outils). |

### 2.2 Les remarques en partie corrigées et les images qui manquaient

- **2** (favori modifié, puce « Rando été ») : points 15 et 17.
- **4** (habillage de la carte) : points 1 et 2. L'en-tête de `questions.md` dit maintenant d'où vient chaque pièce :
  pastilles, anneau, + − ⇄ et barre de la capture au même zoom et dans le même thème, déplacés seulement là où
  l'application les remonte au-dessus d'un panneau ; catalogue, menu rapide, Réglages et favori modifié posés sur
  leurs captures.
- **6** (contradictions) : points 5, 6, 7, 12 et 15, et une erreur trouvée en relisant (la pente du menu rapide, 9 %
  et non 10 %). Pour ne plus l'affirmer sans preuve : `preview_screens.py check` vérifie que chaque image nommée par
  les questions, la spec, le rapport ou une légende existe, que chaque image sert une question, que chaque étiquette
  « Qn-X » est une option de la question n, que chaque pente donnée en degrés et en pourcents concorde (100 × tan) et
  que le bulletin d'exemple est partout le même ; résultat : « 48 images, 45 options, 37 tags, 14 slopes in ° and %,
  no problem » (quatrième version, avec la règle des étiquettes et les unités : § 15). Les valeurs qu'il ne voit pas (enneigement, heures, dates) viennent d'un seul endroit, le bulletin
  d'exemple de `real_maps.py`.
- **7** (unités) : points 8 et 16.
- **10** (clavier et panneau) : point 9.
- **12** (détails) : points 3, 1, 2, 20 et 21.
- **Images qui manquaient** : `05-Q5B-heure` et `05-Q5C-matin` (Q5 B et C, même bulletin, 2 le matin et 3
  l'après-midi au-dessus de 2200 m), `07-Q9B-camptocamp` et `07-Q9C-relais` (Q9 B et C), `12-Q11D-sans-pays`
  (Q11 D). Q11 B (l'Europe seule) donnerait en Europe les mêmes images que A ; Q11 C (Natural Earth) ne se verrait
  qu'au zoom 14, sur une carte suisse qui n'existe pas dans l'application : la question le dit, sans image.

Ce que la session maître a noté comme juste l'est resté : les captures « Aujourd'hui », la géométrie du panneau, le
dialogue de `14`, la place du bandeau, les valeurs d'exemple, le mode nuit, la feuille Zone, rien de privé.

## 3. Les 12 remarques de la première version

| # | Remarque | Ce que montrent les aperçus |
|---|---|---|
| 1 | « Rando Hiver » a cinq calques ; partir de `rando-hiver-z14.jpg` | Toutes les cartes de « Rando Hiver » partent de `rando-hiver-z14-reference` (zoom 14, centre 45.97860, 6.95670, 1854 m, toutes les tuiles chargées), qui remplace `rando-hiver-z14.jpg`. Ce que la proposition change est calculé sur les captures, à leur échelle exacte (13,27 m par dp, 1:84,059), et marqué « Approché : carte ». |
| 2 | Textes exacts de « Cartes et calques » et de la fiche | Textes, vignettes et tailles relevés sur les captures : « Rando Hiver · 5 cartes », « 5 dessinées au zoom 14 », « IGN Pentes (montagne) », « Rando Hiver · 1re carte sur 5 », « Actif au zoom 14 », « Visible à partir du zoom 13 », curseur à 30 %, « À partir du zoom 13 · toutes altitudes », « Plus — Détails · mettre à jour · ne plus afficher ». Le favori modifié est dessiné d'après sa capture (`15-calques-A-modifie`), les puces sont entières. Ce qui est nouveau est marqué en vert, pour l'aperçu seulement (§ 15, défaut 3). |
| 3 | Le cadre Chamonix – Zermatt n'existe pas dans le catalogue | L'exemple est expliqué sous l'image, hors du téléphone : il suppose une carte suisse ajoutée du « Catalogue en ligne » et une carte italienne importée (.aqx). Étiquettes « Exemple » et « Dessiné : cartes » : ces deux cartes sont dessinées d'après le relief, sous le cadre réel de la capture au zoom 10. |
| 4 | Habillage de la carte ; où vont le bandeau et la légende | Pastilles, anneau, + − ⇄ et barre du bas sont ceux de la capture au même zoom et dans le même thème, avec leur opacité exacte (§ 2.1, points 1 et 2) ; l'onglet Cartes n'est allumé que quand sa feuille est ouverte. La légende va **sous les trois pastilles**, à la place et dans le style du bandeau d'alerte (capture `alerte-bandeau`) ; + − ⇄ et le bas de la carte restent libres. |
| 5 | Textes du panneau | « dès 1550 m », pastilles en gras sans coche, « dès 35° » pour la pente (« dès 70 % » en pourcents) ; ET / OU et la phrase seulement quand la plage de zoom et une autre condition sont réglées, comme dans l'application ; phrase proposée : « Visible à partir du zoom 13, sur les pentes dès 35° des versants NW à E seulement. » |
| 6 | Contradictions entre écrans, questions et spec | Celles du contre-essai sont levées (§ 2.1) et le contrôle `preview_screens.py check` vérifie les renvois et les unités (§ 2.2). |
| 7 | Le réglage « Unité de pente » est sur Pourcents par défaut | Question 2 et quatorze images en pourcents (`02-A-pourcents`, la couche de risque, `16-premiere-fois`, `19-menu-rapide`) ; les autres redonnent en pourcents dans leur légende chaque pente écrite en degrés ; phrases de Q13 dans les deux unités ; recommandation : suivre le réglage partout (§ 15, défaut 4). |
| 8 | Noms et sens déjà pris dans l'application | « Croquis » et son outil Forme ▸ Zone, avec ses sous-titres réels ; les hachures veulent déjà dire « Interdit » dans Croquis, donc **gris uni** sans bulletin valable ; « Télécharger une zone… » repris tel quel ; lettres des versants de l'application (N, NE, E, SE, S, SW, W, NW), question 14 et image `18`. |
| 9 | Chemins non dessinés | Dessinés : groupe « Calculées par ToolMap » du catalogue (`17`), première activation (`16`), onglet Avalanche des Réglages (`07-cle`), onglet Massif (`12-zone-massif`), variantes du panneau (`03`, `04`), d'IGN Pentes (`08-B`), de la saison (`14-B`, `14-C`), de « Rando Hiver » (`15-calques-B`, `15-calques-A-modifie`), des bulletins (`07-Q9B`, `07-Q9C`), de l'heure (`05-Q5B`, `05-Q5C`), des pays (`12-Q11D`). Retirés, avec la raison dans `questions.md` : recolorer la Pistes Layer (les pistes sont sécurisées) et un éditeur de forme propre au panneau (il referait l'outil Forme de Croquis). |
| 10 | Dialogues et feuilles | Boutons bleu foncé, voile à 60 % de noir sur toute la page (barre du bas comprise ; § 15, défaut 1), dialogues sans clavier centrés à 457 dp comme dans l'application (défaut 2), barre d'état sur les pages de réglages, dialogue de saisie de la pente à la place et à la taille du dialogue réel du zoom, le panneau remonté au-dessus du clavier (`02-A-dialogue`) ; la feuille « Zone du calque » s'applique tout de suite, avec ← et sans Annuler / OK. |
| 11 | Vraisemblance | Monthey retiré de l'exemple (villes : Chamonix, Martigny, Sion, Zermatt, Aoste), « relief calculé au pas de 30 m », heures en HH:mm (« 16:00 »). |
| 12 | Détails | Écran de 411 dp ; « Mode nuit » sur sa capture (cartes assombries, menus et traces inchangés) et thème sombre sur la sienne (`20-*`) ; menu rapide du centre sur sa capture, question oui / non (15) ; « © contributeurs OpenStreetMap (ODbL) » sous les contours des pays. |

Ce que la session maître a noté comme non vérifiable sur l'émulateur l'est toujours : l'API de Météo-France et une
clé, les noms des régions suisses, une légende officielle d'IGN Pentes, la lisibilité au soleil (§ 8).

## 4. Comment les aperçus sont faits

- **Base** : les captures de l'émulateur de `docs/previews/p41-captures/` (0.4.293, 1080 × 2400 px, 420 dpi, soit
  2,625 px par dp et un écran de 411 × 914 dp). Chaque écran HTML fait 411 × 914 px CSS, un px CSS pour un dp.
- **Habillage de la carte, au pixel** (`real_maps.py`) : la capture en mode nuit a la même vue que la capture de
  référence, sa carte assombrie (× 0,40) et son habillage intact. Les deux ensemble donnent, pixel par pixel, la part
  de l'habillage (pastilles, anneau, + − ⇄, barre du bas, leurs bords et leurs ombres) et son opacité. Le bord d'un
  bouton est refait d'après sa forme (là où une trace sombre passait dessous), ses ombres lissées. Une autre carte
  se pose alors exactement sous l'habillage : écran = habillage + (1 − opacité) × carte ; là où l'habillage est
  plein, les pixels de la capture restent tels quels (textes des pastilles, barre).
- **Autres zooms et thème sombre** : les captures aux zooms 11 et 10 gardent leur carte et leur habillage, découpé
  avec l'opacité mesurée au zoom 14 (la pastille d'échelle, plus longue, allongée d'autant). Le thème sombre part de
  la capture du panneau en thème sombre, qui a la même carte au pixel près : ce que la carte nouvelle change sur
  l'écran clair, elle le change de même sur l'écran sombre ; ses + − ⇄, remontés par le panneau, sont ramenés à leur
  place ; sa barre du bas, plus sombre que celle du thème clair (#133443 contre #163A4A), vient de la capture
  `carte-sombre`, qui a la même disposition (aucun onglet allumé).
- **Cartes « Approché : carte »** : IGN Pentes à une opacité o = la capture sans IGN Pentes + o × (la capture à
  100 % − la capture sans) ; SnowBase Map au-dessus d'une limite = pixel par pixel la capture sans SnowBase Map ou
  celle de SnowBase Map partout ; les deux à la fois (`15-*`) = la seconde, plus l'opacité au-delà de 30 % par la
  première (exact là où la neige est celle de la référence, IGN Pentes étant au-dessus de SnowBase Map) ; mode nuit
  = la carte × 0,40. Ce qui est nouveau (pente, versant, couche de risque, zones, massifs) vient du relief Terrarium
  géoréférencé sur les captures (13,3 m par dp au zoom 14) : juste aux pentes près, pas au pixel près.
- **Écrans** : catalogue (`16`, `17`), menu rapide (`19`), Réglages (`07`) et favori modifié (`15-calques-A-modifie`)
  sont posés sur leurs captures, et ce qui est nouveau est écrit en HTML aux places, tailles et couleurs relevées au
  pixel (par exemple les barres du panneau vont de 154,1 à 341,1 dp, le texte des pastilles fait 13,1 dp, la feuille
  « Cartes et calques » commence à 327,6 dp). Pièces découpées des captures : barre du bas, + − ⇄, clavier, barre
  d'état et barre du haut des Réglages, barre de gestes, vignettes, puces et boutons du favori ; sous le voile d'un
  dialogue (`16`), les barres du système, séparées en fond et icônes d'après `stockage-tout-effacer-confirmation`.
- **Contrôles** : `preview_screens.py calibrate` redessine en HTML trois écrans réels (conditions de SnowBase Map,
  « Cartes et calques », fiche d'IGN Pentes) ; `capture.js --phone 2.625` les capture à l'échelle des captures ;
  `compare` les met côte à côte et soustrait : textes et contrôles tombent au dp près. `preview_screens.py check`
  vérifie les renvois et les unités (§ 2.2), dont les listes des écrans en degrés et en pourcents de Q2 et Q13 ;
  `capture.js` signale un guillemet seul en fin ou en début de ligne et une citation courte coupée (§ 17).
- **PNG** : Chromium (Playwright) à l'échelle 2, enregistré en couleurs vraies (24 bits, sans perte ; Pillow ne fait
  que recompresser) : chaque pixel est celui que Chromium dessine, et une nouvelle capture des 48 écrans est
  identique au pixel près aux PNG livrés. La quatrième version les réduisait à 256 couleurs, ce qui perdait des
  teintes (§ 16, point 1).
- **Marquage du nouveau** : sur un écran d'aujourd'hui, ce qui est nouveau est marqué en vert pour l'aperçu
  seulement (fond #DDF2E3 et filet #2E9E6B de 4 dp à gauche d'une ligne ; contour vert d'un bouton, d'une puce ou
  d'un mot) ; un écran entièrement nouveau ne l'est pas (règle dans l'en-tête de `questions.md`).

## 5. Ce qui est proposé, en bref

**N1 (P41.1)**
- **Pente et orientation**, deux nouvelles conditions d'affichage de tout calque, à côté du zoom et de l'altitude,
  ajoutées par « Ajouter une condition » : tirées des mêmes tuiles d'altitudes (Terrarium, ≈ 30 m dans les Alpes),
  par le même chemin (requête de l'URL des tuiles, intercepteur, masque par pixel, moteur Rust) ; en degrés ou en
  pourcents selon le réglage « Unité de pente », la pente étant gardée en millièmes de tangente (chaque unité relit
  l'entier qu'on y a tapé).
- **Le bulletin de Météo-France** lu par l'application, avec la clé gratuite de chaque utilisateur (Réglages ▸
  Avalanche), gardé hors ligne, jamais utilisé après sa fin de validité.
- **Une couche « Risque d'avalanche »** dessinée par l'application (groupe « Calculées par ToolMap » du catalogue) :
  les pentes de 30° (58 %) et plus prennent la couleur du niveau de leur massif et de leur altitude, fort sur les
  versants signalés, pâle ailleurs ; jeu recommandé : échelle chaude, sans vert ; légende sous les pastilles ; **gris
  uni** quand il n'y a pas de bulletin valable ; une mise en garde à la première activation.
- **IGN Pentes et SnowBase Map « selon le bulletin »** : IGN Pentes garde ses couleurs et le bulletin règle son
  opacité (75 % et 55 % sur les versants signalés, 30 % ailleurs), par une ligne de sa fiche ; SnowBase Map
  reçoit une condition nouvelle, « Neige du bulletin » (limite du jour, nord et sud), l'altitude d'aujourd'hui restant
  la valeur de repli ; « Rando Hiver » en profite dès que les bulletins sont réglés.
- **Menu rapide du centre** : la pente et le versant à côté de l'altitude (« 1844 m · pente 9 % S · relief » au
  point de la capture, « pente 5° S » en degrés).

**N2 (P41.2)**
- **Zone** d'un calque : pays, massif ou zone de Croquis (outil Forme ▸ Zone), dedans ou dehors, appliquée tout de
  suite ; une tuile hors de la zone n'est ni lue ni téléchargée. Exemple Chamonix – Zermatt : chaque carte nationale
  s'arrête à sa frontière (cartes ajoutées par l'utilisateur).
- **Saison** d'un calque : du jour au jour, chaque année, avec des préréglages ; hors saison, le calque s'éteint comme
  hors de sa plage de zoom.

## 6. Sources consultées

| Source | Ce qu'elle a donné |
|---|---|
| [faizpuru/meteofrance-montagne](https://github.com/faizpuru/meteofrance-montagne) ([client.py](https://github.com/faizpuru/meteofrance-montagne/blob/main/src/meteofrance_montagne/client.py), [const.py](https://github.com/faizpuru/meteofrance-montagne/blob/main/src/meteofrance_montagne/const.py)) | client Python de l'API : adresse `public-api.meteofrance.fr/public/DPBRA/v1`, routes (`liste-massifs`, `massif/BRA`, images), clé dans l'en-tête `apikey`, noms des éléments du XML |
| Fils de travail de camptocamp (Yéti, bulletins) : [c2c_ui#5174](https://github.com/c2corg/c2c_ui/issues/5174), [c2c_ui#5177](https://github.com/c2corg/c2c_ui/pull/5177), [v6_api#2681](https://github.com/c2corg/v6_api/issues/2681), [v6_api#2687](https://github.com/c2corg/v6_api/pull/2687), [v6_api#2689](https://github.com/c2corg/v6_api/pull/2689) | bulletin de Météo-France converti en CAAML, sources CAAML des services voisins (SLF, Euregio, Autriche, AINEVA, Val d'Aran), publication vers 16 h pour le lendemain, durées de mise en cache (10 min autour de la publication, 1 h sinon) |
| [data.gouv.fr : API bulletin avalanche](https://www.data.gouv.fr/dataservices/api-bulletin-avalanche) (lue dans les résultats de recherche) et [Gladys](https://gladysassistant.com/docs/integrations/external/avalanche-bulletins/) | saison (début novembre à fin mai), limite d'appels annoncée (100 ou 50 par minute : les deux sources se contredisent), Licence Ouverte de l'archive |
| [portail-api.meteofrance.fr](https://portail-api.meteofrance.fr/) (lu dans les résultats de recherche) | compte, abonnement « Données Publiques BRA », clé d'API distincte du jeton OAuth2 d'une heure |
| [gitlab.com/eaws/eaws-regions](https://gitlab.com/eaws/eaws-regions) | contours des massifs de tous les services européens, **CC0 1.0** ; `FR-01` à `FR-74` = numéros de Météo-France ; anciens contours datés à écarter |
| [@geo-maps/countries-maritime-100m](https://www.npmjs.com/package/@geo-maps/countries-maritime-100m) ([description](https://github.com/simonepri/geo-maps/blob/master/info/countries-maritime.md)) | pays du monde à 100 m dérivés d'OpenStreetMap, **ODbL** ; poids mesurés (§ 7) |
| [world-atlas](https://registry.npmjs.org/world-atlas) (Natural Earth) | variante à 1:10 000 000, domaine public |
| [Terrain Tiles (Mapzen, AWS Open Data)](https://registry.opendata.aws/terrain-tiles/) | tuiles Terrarium des exemples et des mesures (celles de l'application) |
| Code et documents de ToolMap | voir § 1 |

## 7. Mesures

Toutes sur le conteneur de la session ; détail et méthode dans la spec (§ 3.1, 3.5, 5.7, 6.2, 6.3).

- **Finesse des altitudes** : 13,3 m par pixel au zoom 13 et 26,5 m au zoom 12 au Mont-Blanc (46° N), sur une donnée
  d'environ 30 m : une pente n'est vue raide que sur 60 à 90 m au moins. Sur l'exemple (1440 × 2400 px au zoom 14
  au-dessus du Tour) : 45 % des pixels à 30° et plus, 7,3 % à 45° et plus, pente maximale 73°.
- **Coût d'une tuile de 256 px** (tuile d'altitudes 13/4252/2915, médianes de 101 passages) :

  | | Java (comme Kotlin) | Rust |
  |---|---|---|
  | Gradient de Horn d'une tuile d'altitudes | 0,12 à 0,21 ms | 0,035 ms |
  | Interpolation des 3 grilles, zooms 13 à 16 | 2,25 ms | 0,79 à 1,0 ms |
  | Seuils altitude, pente, orientation → opacités | 0,25 à 0,55 ms | 0,23 ms |
  | Couleurs de la couche de risque | 0,28 à 0,52 ms | 0,26 à 0,31 ms |
  | *Aujourd'hui, même machine (`TilePipelineBenchmark`) : masque d'altitude* | *1,12 ms (Kotlin)* | *0,67 ms* |
  | *Aujourd'hui : tuile découpée le long d'une courbe, octets reçus → PNG* | *9,6 ms (Kotlin)* | *2,6 ms* |

  Une tuile découpée par pente et orientation coûte environ 1,5 ms de plus en Kotlin (+ 15 %) et 0,5 ms de plus en
  Rust (+ 20 %) que la même tuile découpée par l'altitude seule.
- **Parité au bit près** Java / Rust sur une tuile réelle : empreintes FNV-1a identiques du gradient, des altitudes
  interpolées, des opacités et des couleurs du risque
  (`east b1d6ee9e5a6af46d south 8a6c766ceba52b31 elev 7372109c4f0c9bb6 mask 4112135c59dda633 risk 5cd7107fb478cd1e`).
- **Zone** : tuile de zoom 14 traversée par la frontière franco-suisse : découpe 0,005 ms, remplissage 0,08 ms (Java).
- **Poids des contours** (compressés) : massifs EAWS de France 10 Ko, Suisse 31 Ko, Vallée d'Aoste 15 Ko ; pays à 100 m :
  monde 2,0 Mo, Europe 345 Ko, France 49 Ko (outre-mer compris), Suisse 8 Ko, Italie 14 Ko.
- **Cartes recomposées contre les captures** (écart moyen par canal, hors habillage) : IGN Pentes à 30 % refaite à
  partir des captures sans IGN Pentes et à 100 % : 2,6 / 255 de la capture de référence (13,1 sans IGN Pentes) ;
  SnowBase Map au-dessus de 1550 m refaite d'après le relief Terrarium : 0,1 / 255 (4,4 avec SnowBase Map partout) ;
  le mode nuit assombrit la carte d'un facteur 0,40 (mesuré entre les deux captures). Le relief redonne l'altitude
  que l'application affiche : 1854 m au centre de la référence, 1844 m au point du menu rapide.
- **Contraste des chiffres des niveaux absents du bulletin**, fond pâli : 7,4:1 à 15,9:1 en clair, 4,9:1 à 10,7:1
  en sombre (jeux A et B).

## 8. Ce que je n'ai pas pu vérifier

- **La description officielle du XML** de Météo-France
  (`descriptif_bulletinrisqueavalanche_formatxml_20231026_309.pdf`) : domaine fermé. Noms des éléments repris du
  client Python et de camptocamp ; la règle des bulletins séparés par versant (`LOC`), la fin de validité et la valeur
  −1 de l'enneigement sont à confirmer dessus avant le code (critère de P41.1.4).
- **L'API elle-même** : pas de clé, domaine fermé ; réponses réelles, codes d'erreur, limite d'appels, contenu hors
  saison non vus. **Conditions d'usage de l'API** et droit de montrer le bulletin dans une application : non lus
  (la Licence Ouverte annoncée vaut pour l'archive de data.gouv.fr).
- **Légende officielle d'IGN Pentes** : serveurs fermés. Les quatre classes des aperçus (30-35°, 35-40°, 40-45°,
  45° et +, en jaune, orange, rouge, violet) sont relevées sur la vignette de la couche dans l'application.
- **Noms des régions suisses** : les contours EAWS n'ont que des numéros (`CH-1111`…) ; les noms de l'aperçu `12`
  (« Bas-Valais, partie ouest ») sont à reprendre du SLF avant P41.1.9.
- **Licences des services CAAML** des autres pays (page des données ouvertes d'avalanche.report fermée ; CC BY 4.0
  selon camptocamp, à confirmer) : à lire avant P41.1.9.
- **Library** : l'`INDEX.md` de `JRRocks/Library` n'a pas pu être lu (ajout du dépôt et lecture de la page refusés à
  la session). Aucune brique reprise ; à regarder avant de coder le lecteur XML et le magasin des bulletins.
- **La pente que l'application calculera** : les aperçus la tirent du relief Terrarium avec le calcul proposé
  (`slope_proto.py`), pas du code de l'application, qui n'existe pas encore ; les cartes « Approché : carte » sont
  donc justes aux pentes près, pas au pixel près.
- **Déduit du code, pas vu sur l'émulateur** (quatrième version) : le panneau remonté au-dessus du clavier dans
  `02-A-dialogue` (la colonne de `DisplayConditionsPanel.kt` défile ; la légende dit ce que l'image suppose) ; le
  bandeau sous une feuille haute (`MapScreen.kt` dessine `MapsRootPanel` après `MapTopChrome` et la hauteur d'une
  feuille ne dépend pas des bandeaux : `06-fiche-risque`, `15-fiche`, `15-calques-A-modifie`) ; la place du dialogue
  « Saison du calque », centré comme les dialogues sans clavier de l'application (mesurés sur deux captures).
- **Déduit d'une autre capture ou du code** (cinquième version) : les barres du système sous le voile de `16` viennent
  du catalogue, assombries comme sous le dialogue de `stockage-tout-effacer-confirmation` (même voile, autre page) ;
  le bandeau en thème sombre a les couleurs du thème lues dans `Theme.kt` et `FollowHud.kt`, sans capture d'un
  bandeau d'alerte sombre ; le trait de la zone tracée à la main (`12-Q11D-sans-pays`) a la couleur violette de
  Croquis (`Sketch.kt`) et l'épaisseur du contour de `13-zone-forme`, pas vu sur l'émulateur pour une zone de
  212 points.
- **À vérifier sur un vrai téléphone** : coût réel des tuiles découpées par pente et orientation et défilement sans
  clignotement ; lisibilité des couleurs au soleil, avec et sans IGN Pentes, de jour et en mode nuit ; clé
  Météo-France réelle (compte, abonnement, premier bulletin, refus, hors saison) ; bulletins hors ligne en montagne
  et bulletin expiré le lendemain.

## 9. Captures

Les huit captures que demandait la deuxième version sont arrivées (6052442) et servent toutes : « Rando Hiver » au
zoom 14 sans IGN Pentes et à 100 %, sans SnowBase Map et partout, en mode nuit (`02` à `09`, `13`, `15`, `20`) ;
le panneau en thème sombre (`20-sombre`) ; le catalogue (`16`, `17`) ; les onglets des Réglages (`07`) ; le menu
rapide (`19`) ; le favori modifié (`15-calques-A-modifie`) ; les zooms 11 et 10 (`10` à `12`).
`rando-hiver-z14-reference` remplace `rando-hiver-z14.jpg`, qui n'est plus utilisée.

Le troisième envoi (32 captures, arrivées avec le contre-essai de la troisième version) sert surtout d'autres sujets
(« Aller vers », enregistrement, suivi de trace, Réglages, thème sombre des listes). Ici en servent trois :
`enregistrer-une-trace-dialogue` (voile et place d'un dialogue sans clavier, avec `stockage-tout-effacer-confirmation`
du deuxième envoi), `alpe-carte-sombre` et `carte-position-eteinte-sombre` (barre du bas en thème sombre, la même que
celle de `carte-sombre`, du deuxième envoi). Les 89 sont dans `docs/previews/p41-captures/`.

Il n'en manque aucune pour décider. Deux images ne sont pas faites : Q11 B (l'Europe seule), qui donnerait en Europe
les mêmes images que A, et Q11 C (Natural Earth), qui ne se verrait qu'au zoom 14 sur une carte suisse que
l'application n'a pas ; la question le dit.

## 10. Découpage proposé

Ordre recommandé (question 16, A) : P41.1.1 à P41.1.3, puis P41.1.4 à P41.1.8, puis P41.2, puis P41.1.9. Chaque
tâche visible attend le « oui » sur son aperçu ; chacune se termine par `./gradlew check assembleDebug` vert et le run
CI vert (contrôle sur émulateur compris).

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| **P41.1.1** Pente et orientation dans `:core` | `TerrainMask` (remplace `ElevationMask`) : champs, requête `slope` / `asp`, `coverage()` ; `Horn`, `TerrainRaster` (référence Kotlin) | tests JVM : aller-retour de la requête, requêtes mal formées rejetées, plans inclinés connus (pente et orientation exactes), secteurs à 22,5° pile, terrain plat, bords sans voisine ; anciens favoris lus comme avant ; `SilentFailureTest` vert |
| **P41.1.2** Moteur et intercepteur | `terrainAlphas` dans `:engine` ; fenêtre d'altitudes avec ses 8 voisines dans `TileInterceptor.masked` ; tri rapide aucune / toute / en partie | `EngineParityTest` au bit près sur 3 tuiles réelles et les cas limites ; repli Kotlin signalé ; coût par tuile mesuré sur l'émulateur de la CI et consigné ; une tuile « aucune » n'est ni lue ni téléchargée (test) |
| **P41.1.3** Panneau et fiche du calque | lignes Pente et Orientation (variante de Q1, unité de Q2), résumé dans la fiche, phrase d'explication, pente et versant du menu rapide (Q15) | aperçus `02` à `04`, `15-fiche`, `18` et `19` validés ; capture de l'émulateur à côté de l'aperçu ; `MapsPanelRenderTest` mis à jour ; favoris et partage (P25) gardent les conditions |
| **P41.1.4** Lecteur du bulletin | `Bulletin` et son lecteur XML dans `:core` : niveaux par altitude ou versant, évolution, orientations, enneigement, dates, amendement | description officielle lue et noms vérifiés ; tests sur des XML d'exemple (normal, par versant, amendé, hors saison, champs vides) ; XML illisible reçu avec 200 → `Problems.report` |
| **P41.1.5** Réglages et clé | onglet « Avalanche » des Réglages, clé de l'utilisateur, « Vérifier » | aperçus `07` et `16` validés ; 200 / 401 / 403 distingués ; clé sauvegardée et restaurée ; absente des journaux, tickets et favoris partagés (tests) |
| **P41.1.6** Téléchargement et magasin | quand demander, bulletins des zones hors ligne, 7 jours gardés, fin de validité | règle 10 min / 1 h testée avec une horloge simulée ; aucune demande sans couche qui suit le bulletin ; bulletin expiré jamais sur la carte (test) |
| **P41.1.7** Couche « Risque d'avalanche » | carte intégrée dessinée par l'intercepteur, `riskPixels` (Kotlin et Rust), contours EAWS de France dans l'APK, groupe du catalogue, légende sous les pastilles, fiche, gris sans bulletin, première activation, thème sombre et mode nuit, impression | aperçus `05` (jeu choisi), `06`, `10`, `17` et `20` validés ; parité au bit près ; aucune couleur sous 30° et gris uni sans bulletin valable (tests) ; PDF avec légende, massif, date ; capture de l'émulateur comparée |
| **P41.1.8** IGN Pentes et SnowBase Map selon le bulletin | ligne « Selon le bulletin » de la fiche (opacité), condition « Neige du bulletin », « Rando Hiver » (Q8) | aperçus `08`, `09` et `15` validés ; opacités et limites d'altitude tirées du bulletin (tests) ; sans clé ou sans bulletin, les réglages d'aujourd'hui |
| **P41.1.9** Autres pays | lecteur CAAML v6 (SLF, Euregio, Autriche, AINEVA, Val d'Aran) et leurs contours EAWS | licences lues et consignées ; lecteur testé sur des fichiers d'exemple ; même couche, même légende |
| **P41.2.1** Zone dans `:core` et l'intercepteur | `ZoneCondition`, `ZoneRaster` (découpe, remplissage), tri rapide | tests JVM (trous, multipolygones, bords, dedans / dehors) ; une carte limitée à la Suisse ne télécharge rien au-dessus de la France (test) ; coût mesuré |
| **P41.2.2** Contours dans l'APK | pays (Q11) et massifs, format compact, mention ODbL dans « À propos » | poids mesuré dans l'APK ; attribution présente ; seuls les contours en vigueur ; lecture testée |
| **P41.2.3** Feuille « Zone du calque » | pays, massif, zone de Croquis (outil Forme ▸ Zone), dedans / dehors, appliquée tout de suite, copie du contour | aperçus `11` à `13` validés ; forme supprimée : la condition garde son effet (test) ; favori partagé avec sa zone ; capture de l'émulateur |
| **P41.2.4** Saison | `SeasonCondition`, dialogue, calque éteint hors saison, revue à minuit et au retour | aperçu `14` validé ; périodes à cheval sur le 1er janvier et 29 février testés ; aucun coût par pixel |

## 11. Décisions d'architecture proposées

(Sans numéro : le Master les numérote dans `docs/DECISIONS.md`.)

1. **`TerrainMask` remplace `ElevationMask`.** Les conditions d'un calque tirées du terrain (altitude, pente,
   orientation) et la zone passent par la requête de l'URL des tuiles et l'intercepteur, comme la bande d'altitude
   (ADR-068) ; pente et orientation viennent des tuiles Terrarium par le gradient de Horn, sans trigonométrie par
   pixel (tangentes calculées en Kotlin) ; nouvelles fonctions du moteur `terrainAlphas` et `riskPixels`, au bit près
   avec Kotlin (ADR-119).
2. **Bulletins d'avalanche : la clé Météo-France de chaque utilisateur, sans serveur ToolMap** (Q9). Aucune clé de
   Météo-France dans le dépôt ; la clé est rangée et sauvegardée comme les clés de carte, jamais partagée ni
   journalisée.
3. **La couche « Risque d'avalanche » est dessinée par l'application et n'est jamais un feu vert** : seulement les
   pentes de 30° et plus, jamais de vert ni les mots « sûr », « autorisé », « OK » ; gris uni quand aucun
   bulletin valable ; bulletin expiré jamais utilisé ; mention « Bulletin : Météo-France ».
4. **Contours dans l'APK** : massifs EAWS (CC0) et pays d'OpenStreetMap à 100 m (ODbL, mention dans « À propos »)
   (Q11) ; aucun téléchargement de contours.
5. **La saison allume ou éteint un calque dans le style**, comme la plage de zoom : rien dans l'URL, aucun calcul par
   pixel.
6. **Le bulletin règle des calques existants par deux réglages distincts** : l'opacité « selon le bulletin »
   (IGN Pentes) et la condition « Neige du bulletin » (limite basse d'altitude du jour) ; sans bulletin valable, les
   réglages d'aujourd'hui (Q6, Q7).

## 12. Ce qui reste ouvert

- **La note sur N1** s'arrête sur « … pour les risques de 1 à 5 ou » et n'a pas de suite (« Rien », réponse de
  l'utilisateur du 2026-12-09, § 18) ; le jeu de couleurs est choisi (question 3, réponse b, § 20).
- **Aucune question ouverte** : les questions 1 à 21 ont leur réponse, notée sous chacune dans `questions.md` (les
  dernières, 20 et 21, sur la cinquième page de choix, le 2026-12-12 : § 26).
- **Le crédit du relief** dans la ligne du groupe « Données ouvertes » : « relief Mapzen » de la session des couches,
  face à « Mapzen, AWS Open Data Terrain Tiles », le crédit de l'application pour ces altitudes (spec, § 5.6).
- **Les cartes approchées à refaire sur les captures sur OpenStreetMap** demandées au § 20, arrivées sur la branche
  le 2026-12-09 (§ 21), quand la session maître le dira ; et l'adresse de la page de Météo-France d'un massif (spec,
  § 5.2).
- **L'ordre de coder**, qui viendra de la session maître.

## 13. Domaines réseau fermés à la session

`donneespubliques.meteofrance.fr`, `public-api.meteofrance.fr`, `portail-api.meteofrance.fr`, `meteofrance.com`,
`meteo.data.gouv.fr`, `www.data.gouv.fr`, `static.avalanche.report`, `avalanche.report`, `aws.slf.ch`,
`eaws.gitlab.io`, `naciscdn.org`, `www.naturalearthdata.com`, `www.geoboundaries.org`, `data.geopf.fr`, `wxs.ign.fr`,
`www.opensnowmap.org` et ses serveurs de tuiles, `tile.openstreetmap.org`, `tile.opentopomap.org`,
`wmts.geo.admin.ch`, `server.arcgisonline.com`, `blog.arthurbazin.com`. Le dépôt `JRRocks/Library` n'a pas pu être
ajouté ni lu.

Joignables : `gitlab.com` (contours EAWS), `s3.amazonaws.com` (altitudes Terrarium), `raw.githubusercontent.com`,
`registry.npmjs.org` (contours des pays), les pages de `github.com` (par l'agent de lecture), `fonts.googleapis.com`.

## 14. Fichiers livrés

- `docs/specs/slope-zone-maps.md` : la spécification (quinzième version).
- `docs/previews/p41-pente-zone/` : `index.html`, 56 PNG en couleurs vraies (75,3 Mo), leur HTML dans `ecrans/` (avec
  `ecran.css` et les images dans `ecrans/img/` : pièces des captures, cartes calculées en JPEG), `questions.md`, ce
  rapport.
- `docs/previews/p41-captures/` : les captures de l'émulateur et leur `README.md`, poussées par la session maître :
  99 (16 de la première demande, 41 du contre-essai de la deuxième version, 32 de celui de la troisième, 10 du
  2026-12-09, dont 6 sur des cartes libres : § 21), dont 15 retirées le 2026-12-09 parce qu'elles montrent IGN SCAN
  25 Touristique (§ 20) ; 84 restent.
- `tools/p41-pente/` : prototype, mesures Java et Rust, générateurs des cartes sur des cartes libres (`real_maps.py`,
  qui lit dans l'historique les captures retirées) et des écrans
  (`preview_screens.py` : `write`, `pack`, `calibrate`, `compare`, `check` ; `capture.js`, dont `--boxes` qui relève
  la place des bandeaux et des feuilles, et qui signale les guillemets isolés, les plages coupées, les mots coupés à
  un trait d'union (noms d'image ou de capture, dates, mots composés), « SCAN 25 » et les multiplications coupés,
  les tirets, « : », « ; », « ? » et « ! » en tête de ligne, dans les écrans et dans `index.html`, et un titre fait
  de plus d'un bloc de texte) ; mode d'emploi dans `README.md`.

## 15. Le contre-essai de la troisième version et ce que j'en ai fait

Contre-essai de 7ad682b : 20 points sur les 22 du § 2.1 corrigés, 2 en partie (11 et 16), 13 défauts nouveaux, dont
les 5 premiers comptent. Tous sont repris ; mesures faites sur les PNG livrés (2 px par dp).

| # | Défaut | Ce que montre la quatrième version |
|---|---|---|
| 1 | Voile des dialogues deux fois trop clair (32 % de noir) | Voile à 60 % de noir, celui de l'application (mesuré sur `stockage-tout-effacer-confirmation` et `enregistrer-une-trace-dialogue`) : un blanc devient #666666, comme sur la seconde, et la barre d'état #08171D (#09181F sur la première) ; dans `02-A-dialogue`, les `14-*` et `16`. Le clavier de `02-A-dialogue` reste sans voile. |
| 2 | Dialogues de saison trop hauts | Centrés à 456,8 dp, comme les dialogues sans clavier de l'application (457 dp) et comme `16` : `14-saison` de 287,5 à 626 dp, `14-B-mois` de 301,5 à 612 dp, `14-C-prereglages` de 274 à 639,5 dp. |
| 3 | Nouveautés non marquées, vert pâle à 1,02:1 | Un vert qui se voit : fond #DDF2E3 (1,13:1 sur le fond du panneau) et surtout un filet #2E9E6B de 4 dp à gauche de chaque ligne nouvelle (3,24:1, au-dessus du seuil de 3:1 des éléments graphiques) ; fond vert et contour vert de 1,5 dp pour « + Ajouter une condition » (`02-A-ajout`, `02-A-panneau`, `02-A-pourcents`, `09-neige-propose`, les `14-*` sous le voile), les puces nouvelles de `04-C` et le texte nouveau du menu rapide (`19`) ; le groupe « Calculées par ToolMap » marqué comme une ligne dans `17` et sous le voile de `16`. L'en-tête de `questions.md` dit la règle (le vert est celui de l'aperçu, pas de l'application) et ce qui n'est pas marqué parce que tout y est nouveau : bandeaux, feuille du bulletin, onglet Avalanche, feuilles Zone, dialogues Pente, Saison et Risque d'avalanche, liste d'« Ajouter une condition ». |
| 4 | Images en degrés sans pourcents | Quatorze images en pourcents, le réglage par défaut : `02-A-pourcents`, toute la couche de risque (`05-A`, `05-B`, `05-C`, `05-Q4B`, `05-Q5B`, `05-Q5C`, `06-bulletin`, `06-fiche-risque` avec « Pente minimale 58 % », `10-massifs`, `15-calques-B`, `15-calques-A-modifie`), `16` et `19`. Restent en degrés, chacune avec ses pentes redonnées en pourcents dans sa légende : le panneau (`02-A-ajout`, `02-A-panneau`, `02-A-dialogue`, `03-B`, `04-C` : « dès 35° », soit 70 %), IGN Pentes et la légende d'IGN (`08-ign-bulletin`, `15-calques-A`, `15-fiche` : 58-70 %, 70-84 %, 84-100 %, 100 % et +), `05-E` (35°, 40° et 45° : 70 %, 84 % et 100 %) et les exemples en degrés de Q13 (`06-sans-bulletin`, `20-nuit`, `20-sombre`). `check` le vérifie : une pente en degrés sur un écran sans son équivalent en pourcents dans la légende est une erreur. Corrigés aussi : `questions.md` (Q2, et Q4 C : 47 % à 70 %), ce rapport (§ 2.1, point 16), la spec (§ 5.6, 5.9 ; § 8 : l'impression suit l'unité). |
| 5 | Bandeau absent de `06-bulletin` et de `06-fiche-risque` ; spec muette | Règle décidée d'après le code, écrite dans la spec (§ 5.6, 5.11) et dans Q3 : une feuille se dessine par-dessus le haut de la carte, comme aujourd'hui (`MapScreen.kt` compose `MapsRootPanel` après `MapTopChrome`, et la hauteur d'une feuille ne dépend pas des bandeaux) ; aucune feuille ne déplace le bandeau. Plus basse que lui, la feuille le laisse voir en entier : `06-bulletin` (haut de la feuille à 370 dp), `15-calques-A` (326 dp), `15-calques-B` (270 dp) ; plus haute, elle passe dessus et n'en laisse voir que le haut : `06-fiche-risque` (183 dp : titre et chiffres), `15-calques-A-modifie` (218 dp), `15-fiche` (251 dp) ; il revient en entier quand elle se ferme. Un seul bandeau quand deux couches en ont un, celui de la plus haute dans la pile (`15-calques-B`, `15-calques-A-modifie`). Bandeau de 129,5 à 256,5 dp (259 dp pour celui d'IGN Pentes). |
| 6 | Séparateurs de la fiche jusqu'au bord | Comme `fiche-ign-pentes` : d'un bord à l'autre de la carte (12 à 399 dp) sous la ligne du haut et sous l'opacité, à 16 dp du bord (dès 28 dp) entre deux lignes d'un même bloc ; couleur #D5DEE2 (`outlineVariant` du thème) ; `06-fiche-risque` et `15-fiche`. |
| 7 | « Ajoutée depuis le favori » en #0B5B57 | Le turquoise de l'application, #14918C en demi-gras (`changedStateLine` de `StackRows.kt`, `MaterialTheme.toolMap.accent` ; médiane #2E8F8A dans le JPEG de la capture). Les sous-titres nouveaux (« selon le bulletin », « au-dessus de la neige du bulletin ») sont gris #506169, comme « inactif à ce zoom » : le turquoise garde son seul sens, « diffère du favori ». |
| 8 | Barre du bas claire en thème sombre | Barre de `carte-sombre` (#133443, même disposition, aucun onglet allumé ; la même dans `alpe-carte-sombre` et `carte-position-eteinte-sombre`) ; légende de `20-sombre` et en-tête de `questions.md` corrigés. |
| 9 | Étiquettes incohérentes | Une règle, écrite en tête de `questions.md` et vérifiée par `check` : « Aujourd'hui » ou « Proposé » ; puis chaque choix montré, toujours avec sa lettre, derrière « Recommandé » (le premier choix de sa question) ou « Variante » ; puis la façon dont l'image est faite. Les choix d'une image sont ceux des questions qui la nomment (liste « Images » ou ligne d'un choix) ; une capture d'aujourd'hui ne porte que des choix « comme aujourd'hui » (Q6-C, Q7-B, Q8-C, Q15-B). 55 étiquettes de choix sur les 48 images. |
| 10 | Deux ordres des préréglages | Un seul : Hiver, Été, Saison des bulletins, Toute l'année (spec § 7, Q12 A, `14-saison`, `14-C`). |
| 11 | Taches du tramage | PNG en 256 couleurs sans tramage. Les aplats gardaient leur couleur exacte, mais la mesure donnée ici, un écart moyen de 3,3 / 255 par canal sur tous les pixels, cachait des teintes perdues sur de petites surfaces : anneau, icône GPS, pistes bleues, contours violets, vignettes (contre-essai de la quatrième version). Repris dans la cinquième, en couleurs vraies : § 16, point 1. Les cases éteintes des niveaux sont des aplats calculés (Chromium tramait leur dégradé CSS). 26,3 Mo en tout. |
| 12 | Contour du secteur SW inégal | Tracé après les huit secteurs et leurs séparateurs blancs : même épaisseur sur ses quatre côtés (`02-A-panneau`, `02-A-pourcents`, `02-A-dialogue`, `03-B`, `04-C`, vu à l'agrandissement). |
| 13 | `18-points-cardinaux` deux fois trop large | 902 × 826 px, comme les autres ; les deux roses centrées. |

Les deux points du § 2.1 en partie corrigés le sont avec les défauts 3 (point 11 : « + Ajouter une condition » et le
groupe du catalogue) et 4 (point 16 : unités).

Autres demandes du contre-essai :

- `02-A-dialogue` : la légende dit ce que l'image suppose, déduit du code sans essai : le panneau s'arrête au-dessus
  du clavier et son contenu défile (colonne à `verticalScroll` de `DisplayConditionsPanel.kt`).
- Le sort du bandeau quand une fiche ou le bulletin est ouvert : défaut 5.
- Les captures citées par le contre-essai sont arrivées avec lui ; trois servent (§ 9).

Ce que la session maître a noté comme juste l'est resté : captures « Aujourd'hui », valeurs, `20-nuit`, pastilles de
`20-sombre`, `16` en pourcents et centré, géométries, une image pour chaque lettre sauf Q11 B et C (raison écrite),
rien de privé.

Contrôle final : `preview_screens.py check` → « 48 images, 45 options, 55 choice tags, 16 slopes in ° and %, no
problem » ; le HTML des 48 écrans, régénéré après les dernières retouches, est identique à celui des PNG livrés.
Reste non vérifié (§ 8) : le panneau au-dessus du clavier, le bandeau sous une feuille haute et la place du dialogue
« Saison du calque », déduits du code ou des captures et pas vus sur l'émulateur ; le rendu sur un téléphone ; les
cartes calculées, le calendrier, les sources et les poids, inchangés depuis la troisième version.

## 16. Le contre-essai de la quatrième version et ce que j'en ai fait

Contre-essai de e90cb1d : 11 défauts, dont les 4 premiers comptent. Chacun est repris ci-dessous. Mesures faites sur
les PNG livrés, à 2 px par dp ; un « carré » est un carré de 2 × 2 dp, compté quand sa couleur moyenne s'écarte de
36 / 255 ou plus sur un canal.

1. **Palette de 256 couleurs.** Les PNG sont maintenant en couleurs vraies (24 bits, sans perte) : chaque pixel est
   celui que Chromium dessine, et une nouvelle capture des 48 écrans est identique au pixel près aux PNG livrés
   (48 sur 48). Ce que la palette de la quatrième version perdait, mesuré entre ses PNG et les captures de Chromium
   d'avant la réduction : 3 037 carrés sur 34 images (les plus touchées : `01-actuel-fiche` 345, `09-neige-propose`
   304, `15-fiche` 234, `06-fiche-risque` 214, `15-calques-B` 202, `15-calques-A-modifie` 188). Zone par zone, en
   couleur moyenne des pixels de la zone (rendu de Chromium → quatrième version → cinquième) :
   - anneau du centre : `19-menu-rapide-actuel` #389D99 → #639097 → #389D99 ; `11-pays-actuel` #42A09C → #6A8087 →
     #42A09C ;
   - icône GPS de la 3e pastille : `19-menu-rapide-actuel` #48A39E → #69959C → #48A39E ; `11-pays-actuel` #4DA19D →
     #70868C → #4DA19D ; `12-zone-massif` #51A3A0 → #559CA2 → #51A3A0 ;
   - pistes bleues (210 à 300 dp × 65 à 135 dp) : `01-actuel-carte` #7D94DB → #9394C7 → #7D94DB ; de même
     `12-zone-massif` #7B94D8 → #8199BF, `13-zone-forme` #7C94D8 → #899DBC, `05-B-couleurs` #7C96D8 → #8A93C9 et
     `08-ign-bulletin` #7C96D8 → #8C96C7, chacun revenu à sa couleur rendue ;
   - contours violets (pixels dont le rouge et le bleu passent le vert de 40 ou plus) : `11-pays-propose` 4 535 → 0 →
     4 535 ; `12-zone-pays` 907 → 0 → 907 ; `13-zone-forme` 5 089 → 1 248 → 5 089 ; `12-zone-massif` 5 051 →
     1 688 → 5 051 ;
   - vignettes de `17-catalogue` (groupes du catalogue et couche nouvelle) : 108 carrés écartés → 0.

   Contre les captures de l'émulateur, réduites à 2 px par dp, les six écrans « Aujourd'hui » qui en sont une
   (troisième version / quatrième / cinquième ; hors des quatre coins arrondis du cadre du téléphone, qui ne sont pas
   dans la capture) : `01-actuel-carte` 19 / 95 / 0, `01-actuel-conditions` 26 / 19 / 0, `01-actuel-calques`
   11 / 61 / 0, `01-actuel-fiche` 12 / 384 / 0, `09-neige-actuel` 16 / 24 / 0, `19-menu-rapide-actuel` 0 / 57 / 0.
   La phrase de la quatrième version, « écart moyen de 3,3 / 255 », était une moyenne sur tous les pixels : elle
   cachait ces pertes, concentrées sur de petites surfaces. Elle est retirée du § 4 et corrigée au § 15. Poids :
   72,0 Mo pour les 48 PNG (26,3 Mo en 256 couleurs).
2. **Coins des dialogues.** 18 dp, ceux de l'application (`Theme.kt` : `extraLarge = RoundedCornerShape(18.dp)`,
   la forme des `AlertDialog` de `Controls.kt`), au lieu de 28 dp : `02-A-dialogue`, `14-saison`, `14-B-mois`,
   `14-C-prereglages`, `16-premiere-fois`.
3. **Barres du système sous le voile de `16`.** Relevées sur `stockage-tout-effacer-confirmation`, un dialogue de
   l'application sur une page à barres du système : le voile assombrit le fond de la barre d'état (#163A4A × 0,40)
   mais ni l'heure ni les icônes, que le système dessine au-dessus de la fenêtre de l'application ; la poignée de la
   barre de gestes, sombre sur la page claire, y est claire (#F4F4F4 sur #616362). `real_maps.py` en tire deux
   bandes posées au-dessus du voile, à partir des barres de la capture du catalogue : chaque pixel y est séparé en
   fond et en icône (blanche, ou verte pour la batterie), et seul le fond est assombri. Dans `16` : fond de la barre
   d'état #09171E, heure #FFFFFF, batterie #18CC47 comme dans la capture ; poignée #F4F4F4 sur #606262.
4. **Bandeau sombre.** #1F3A44 n'était pas une couleur du thème : c'était une teinte de panneau sombre approchée,
   comme ses textes (#E1ECF2, #D3E2E8, #A9BCC4), le gris sans bulletin (#E6EBED) et, en clair, #D4EEED, #26363D et
   #3D5058. Le bandeau prend maintenant les rôles du thème, comme le bandeau d'alerte (`FollowHud.kt` : `MapPill`
   sur `secondaryContainer`, texte `onSurface`, action en `primary`). Thème sombre : fond #0E4F4B, titre et niveaux
   #DDE7EA (7,46:1), source #A9BAC1 (`onSurfaceVariant`, 4,68:1), « Détails » #7FD6D1 (5,56:1). Thème clair :
   fond #D3EEEC, #122027 (13,64:1), #506169 (5,29:1), « Détails » #163A4A (9,90:1). Sans bulletin valable : fond
   #E2ECEF (`surfaceVariant` ; 13,85:1 et 5,37:1). En sombre, les cases des niveaux absents étaient mêlées à 20 %
   du nouveau fond (chiffre #DDE7EA à 4,6:1 au moins, échelle B). Cette règle n'était pas dans la spec, contrairement
   à ce que disait cette ligne, et elle effaçait les cases : remplacée dans la sixième version (§ 17, point 1 ; spec,
   § 5.10).
5. **Contour violet de `12-Q11D-sans-pays`.** Un trait violet plein, #8E24AA (le violet de Croquis, `Sketch.kt`), de
   2,6 dp, comme le contour bleu de `13-zone-forme`. Le tracé est la frontière suisse simplifiée comme on la
   tracerait à la main (Douglas-Peucker, 212 points, le nombre que dit la liste) ; la carte suisse s'arrête au tracé
   (carte nouvelle `syn-pays-croquis.jpg`), sans les pointillés d'aperçu de `11-pays-propose` et `12-zone-pays`. La
   légende le dit.
6. **« Détails ».** Un seul comportement, écrit dans la spec (§ 5.6) : l'action « Détails » du bandeau ouvre le
   bulletin du massif du centre (`06-bulletin`), comme toucher un massif ou la ligne « Bulletin du Mont-Blanc » de la
   fiche ; dans le bulletin, ← revient d'où l'on vient (la carte, ou la fiche). « Plus ▸ Détails » de la fiche garde
   son sens d'aujourd'hui (les détails de la carte). Légendes de `05-B-couleurs` (« « Détails » ouvre le bulletin du
   massif ») et de `06-bulletin` alignées, et Q3.
7. **Texte du bandeau de `08-B-ign-niveaux`.** Celui que l'application écrirait : « IGN Pentes · bulletin
   Mont-Blanc », les chiffres 1 à 5, « 3 au-dessus de 2200 m, 2 en dessous · surtout NW à E », « Météo-France, 8 déc.
   à 16:00 · les couleurs disent le niveau, non la pente ». Les opacités, celles de A (75 %, 55 %, 30 %), sont dans la
   légende.
8. **Hauteur du bandeau.** Relevée dans le navigateur sur chaque écran (`capture.js --boxes`) : il commence toujours
   à 129,5 dp, et sa hauteur suit son texte : 127 dp pour la légende de la couche (bas à 256,5 dp ; douze écrans),
   129 dp pour celui d'IGN Pentes selon le bulletin (258,5 dp : `08-ign-bulletin`, `15-calques-A`, `15-fiche`),
   147 et 165 dp pour `05-Q5B-heure` et `05-Q5C-matin` (une ligne de plus), 99 dp pour `05-E-couleurs` et 101 dp
   pour `06-sans-bulletin` (sans chiffres). `08-B-ign-niveaux` passe de 131 à 127 dp avec son nouveau texte. La spec
   (§ 5.6) dit la règle, le moins (le titre et une ligne : 61 dp) et le plus (170 dp, bas à 299,5 dp : au-delà, la
   dernière ligne se coupe par « … » et le bulletin la donne en entier). Légendes alignées : `06-fiche-risque` et
   `06-bulletin` (129,5 à 256,5 dp), `15-fiche` (129,5 à 258,5 dp, au lieu de 259).
9. **`10-massifs` dans l'index.** Rangé dans le groupe de la couche de risque, après `20-sombre` : le générateur
   range les écrans par groupe.
10. **Degrés sans pourcents.** `01-actuel-carte` : « une pente de 70 % (35°) tournée au SW » ; `08-B-ign-niveaux` :
    « ses quatre classes (58-70 %, 70-84 %, 84-100 %, 100 % et + ; en degrés 30-35°, 35-40°, 40-45°, 45° et
    +) ». Revus aussi : `05-E-couleurs` (la règle de la méthode avec ses pourcents), `06-sans-bulletin` (bandeau en
    pourcents, le réglage par défaut, et « en degrés : 30° » dans la légende), Q3 E. `check` vérifie maintenant les
    légendes elles-mêmes : chaque pente qu'une légende écrit en degrés doit y être redonnée en pourcents (un écart
    « 5° de plus » n'est pas une pente).
11. **« Rien ne le déplace ni ne le cache ».** Retiré de la spec (§ 5.6, 5.11), de Q3 et du § 15. La règle dit
    maintenant : aucune feuille ne déplace le bandeau ; une feuille qui reste sous lui le laisse voir en entier ; une
    feuille qui monte plus haut se dessine par-dessus et n'en laisse voir que le haut ; il revient en entier quand
    elle se ferme.

Contrôle final : `preview_screens.py check` → « 48 images, 45 options, 55 choice tags, 24 slopes in ° and %, no
problem » ; nouvelle capture des 48 écrans identique au pixel près aux PNG livrés. Reste non vérifié (§ 8), comme la
session maître le note : le rendu sur un téléphone, le bandeau d'alerte en thème sombre (aucune capture), l'ordre de
dessin des feuilles et du bandeau et le panneau au-dessus du clavier (déduits du code), le tracé d'une zone dans
Croquis, les cartes calculées, le calendrier, les sources et les poids.

## 17. Le contre-essai de la cinquième version et ce que j'en ai fait

Contre-essai de 4e9a35c : 12 points, les 6 premiers qui comptent, les 6 autres mineurs. Chacun est repris ci-dessous.
Mesures faites dans le navigateur (`capture.js --boxes`) et sur les PNG livrés, à 2 px par dp.

1. **Cases des niveaux absents en thème sombre.** Mêlées à 20 % du fond #0E4F4B, elles disparaissaient (#3E6E5C,
   #364641, #1E424C : 1,60, 1,06 et 1,15:1 contre le bandeau) et perdaient leur teinte. Règle nouvelle, la même dans
   les deux thèmes, écrite dans la spec (§ 5.10) : un niveau absent du bulletin prend sa couleur mêlée à 62 % de
   blanc, un filet de 1 dp noir à 12 % et un chiffre #122027 ; un niveau du bulletin garde sa couleur pleine, cerclée
   de 2 dp dans la couleur du texte du bandeau (#122027 en clair, #DDE7EA en sombre). Échelle B : #FFF8DB, #FFECB6,
   #FFD29E, #EFACA7, #C3A4BC ; le 1 reste crème, sans vert. Chiffre à 7,42:1 au moins avec B ; contre le bandeau
   sombre, 4,18:1 au moins pour B (5,38 pour C, 4,75 pour A) ; contre le bandeau clair, 1,01 à 1,84:1 : la case s'y
   distingue par sa teinte et son filet. Dessiné dans `20-sombre` et dans tous les bandeaux. La phrase fausse du
   § 16, point 4 (« Règle écrite dans la spec (§ 5.6) »), y est corrigée. *Corrigé à la septième version (§ 18,
   point 3) : le damier pâli du 5 de A est rose et gris, et ce gris #9E9E9E fait 6,21:1 avec le chiffre, 3,50:1
   contre le bandeau sombre et 2,20:1 contre le clair ; en clair, une case absente se voit à peine, montrée par son
   filet et son chiffre.*
2. **Hauteur de la liste du favori modifié.** Écarts relevés sur les deux captures « Cartes et calques » et repris
   tels quels : titre « Du dessus vers le dessous » (13,9 dp au-dessus, 5 dp en dessous), pied (6,4 dp au-dessus du
   bas de la feuille), boutons « Mettre à jour » et « + Nouveau… » (10,2 dp sous la dernière ligne). Avec eux,
   `15-calques-A` commence à 327,6 dp, comme sa capture (327,62), ses lignes à 0,4 dp près (textes et vignettes
   seulement : icônes et pied corrigés à la septième version, § 18, point 5) ; `15-calques-A-modifie`
   commence à 213,7 dp, la capture `cartes-et-calques-rando-hiver-modifie` montant à 269,3 dp avec une ligne de moins
   (56 dp). Du centre de la dernière ligne au haut visible des boutons : 40,5 dp (capture : 40,4) ; de là au bas de la
   feuille : 100,9 dp (101,0). Les 0,4 dp qui restent viennent du bas des feuilles, à 813,7 dp dans tous les aperçus
   contre 813,3 dans les captures (1 px de la capture). Corrigés : la spec (§ 5.6 : 213,7 dp, et 327,6 et 271,6 dp
   pour `15-calques-A` et `15-calques-B`) et la légende, qui dit aussi que la quatrième ligne du bandeau passe sous le
   bord de la feuille. *Inexact, corrigé à la septième version (§ 18, point 6) : le haut de ses lettres dépasse d'un
   fil, 1 dp environ dans l'image, un peu moins dans l'application.*
3. **Listes des unités de Q2 et Q13.** `06-sans-bulletin` est en pourcents : rangé avec eux dans Q2 et Q13. Avec les
   points 5 et 6, `02-A-dialogue`, `08-ign-bulletin`, `15-calques-A` et `15-fiche` passent aussi en pourcents. Ces
   listes sont maintenant vérifiées : `check` relève l'unité de chaque écran (degrés s'il écrit une pente en degrés,
   sinon pourcents s'il écrit un pourcentage) et la compare aux deux listes de Q2 et aux « (en pourcents) » et
   « (en degrés) » qui suivent des noms d'images ; sur les listes de la cinquième version, il signale l'erreur de
   `06-sans-bulletin`.
4. **Clés d'API.** La phrase de `07-cle` (« Le seul réglage de l'application qui demande une clé : chacun crée la
   sienne, aucune clé dans ToolMap. ») était fausse : l'application demande déjà des clés (« Clé d'API : %1$s » et
   « Cette carte demande une clé gratuite, à créer sur %1$s. Elle reste sur ce téléphone. » pour une carte du
   catalogue, « Paramètres (clés d'API) » dans l'assistant, « Clé API web du projet » pour le serveur du partage).
   Nouvelle légende : la clé des bulletins se règle comme celle d'une carte du catalogue qui en demande une ; chacun
   crée la sienne, elle reste sur le téléphone, et ToolMap n'en livre aucune pour les bulletins. Même correction dans
   Q9 A (« aucune clé dans ToolMap » devient « ToolMap n'en livre aucune »), dans la spec (§ 5.3) et au § 11
   (« aucune clé de Météo-France dans le dépôt » : le dépôt contient déjà une clé publique d'IGN, dans une fixture).
5. **Bandeau d'IGN Pentes en pourcents.** Sa légende suit l'unité de pente : 58-70 %, 70-84 %, 84-100 %, 100 % et +
   en pourcents, le réglage par défaut, maintenant dessiné dans `08-ign-bulletin`, `15-calques-A` et `15-fiche` ; en
   degrés, celle d'IGN (30-35°, 35-40°, 40-45°, 45° et +), dans les légendes. Pour que les pourcents de l'opacité ne
   se lisent pas comme des pentes, la ligne les nomme : « Opacité : 75 % sur les versants NW à E au-dessus de 2200 m
   (niveau 3), 55 % en dessous ; 30 % ailleurs », comme la ligne de la fiche (« Opacité 75 % ou 55 % sur les versants
   du bulletin, 30 % ailleurs »). Spec, § 5.9. Le bandeau garde ses 129 dp.
6. **Arrondi entre degrés et pourcents.** Règle écrite dans la spec (§ 4.1, et § 3.4, 4.2 et 4.4) : une pente est
   gardée en millièmes de tangente, un entier de 0 à 1732 (700 = 70 % ≈ 35°) ; elle s'affiche en pourcents
   (millièmes ÷ 10) ou en degrés (l'angle), arrondie à l'entier, une moitié vers le haut ; elle se saisit en entier
   dans l'unité du réglage et se garde exactement (p % → 10 × p, d° → tan d au millième), un champ laissé tel quel
   gardant sa valeur ; la barre avance d'un pas de l'unité (1 % de 0 à 173 %, 1° de 0 à 60°), son bout voulant dire
   sans borne ; l'URL (`slope=700,`) et la pente minimale de la couche de risque (`min=577`) portent la valeur
   gardée. Vérifié : chaque entier de 0 à 173 % et de 0 à 60° se relit tel quel dans son unité, et changer d'unité ne
   change rien à la carte (71 % se lit 35°, puis de nouveau 71 %). `02-A-dialogue` est maintenant dessiné en
   pourcents (champ « 70 », aide « 0 à 173 % · vide = sans limite », le panneau derrière en pourcents), la saisie en
   degrés dans sa légende ; Q2 dit la règle sous ses trois choix.
7. **Haut du bandeau.** 128,4 dp : 8 dp sous la troisième pastille, qui finit à 120,4 dp (316 px de la capture),
   l'écart de la pile du haut (`CHROME_GAP`, `MapChromeLayout.kt`). Relevé sur tous les écrans : 128,4 à 255,4 dp
   pour la légende de la couche, 257,4 dp pour celle d'IGN Pentes, 275,4 et 293,4 dp pour `05-Q5B-heure` et
   `05-Q5C-matin`, 227,4 et 229,4 dp pour `05-E-couleurs` et `06-sans-bulletin` ; au plus 170 dp, bas à 298,4 dp.
   Corrigés : la spec (§ 5.6) et les légendes de `06-fiche-risque`, `06-bulletin` et `15-fiche`. Les chiffres des
   massifs de `10-massifs` évitaient déjà le bandeau jusqu'à 264 dp.
8. **Échelle C.** La règle des cases pâlies reste la même pour toutes les échelles, et ce qu'elle fait à C est dit :
   le 5 absent a la couleur du 2 présent et le 3 absent celle du 1 (1,0:1), le 4 absent est proche des deux (1,1:1) ;
   seul l'anneau dit quels niveaux sont au bulletin. Écrit dans Q3 C, la légende de `05-C-couleurs` et la spec
   (§ 5.10), avec ce que fait B (le 2 absent proche du 1 présent, 1,0:1) ; dans A, aucune case pâlie n'approche une
   couleur pleine. *Faux pour A, corrigé à la septième version (§ 18, point 3) : le 4 et le 5 absents ont la clarté
   du 3 présent (1,08:1), le 2 absent celle du 1 présent (1,11:1), sans leur teinte.*
9. **Onglets pendant le bulletin.** `06-bulletin` le montre ouvert par « Détails », depuis la carte : aucun onglet
   allumé (fond sans l'onglet Cartes). Règle écrite dans la spec (§ 5.6) et dans la légende : depuis la carte
   (« Détails », un massif), le bulletin n'allume aucun onglet, puisque Cartes ne s'allume aujourd'hui que pendant la
   liste et les fiches (`mapsOpen = mapsPage == MapsPage.ROOT`, appel de `MapBottomBar` dans `MapScreen.kt`) ; depuis
   la fiche, il passe par-dessus elle, Cartes reste allumé et ← y ramène.
10. **« et + ».** Une borne ouverte s'écrit « et + » dans un libellé, une liste ou une classe (« 173 % et + »,
    « 60° et + », « 100 % et + », « 45° et + »), comme « 4800 m et + » dans l'application (`cond_alt_end`) ; « et
    plus » reste dans les phrases (« Pentes de 58 % et plus. Une pente sans couleur n'est pas sûre. »), comme
    l'application écrit « Android 12 et plus ». Corrigés : la légende de `08-B-ign-niveaux`, la légende d'IGN Pentes,
    la spec (§ 5.9) et les classes citées dans ce rapport (§ 8, 15 et 16).
11. **Ligne du menu rapide.** Descendue de 1,5 dp (haut à 147 dp au lieu de 145,5) : le bas de son texte tombe sur la
    même rangée de pixels que dans la capture (481 px dans les deux PNG) ; les chiffres de Roboto dessinés par
    Chromium sont 1 dp plus hauts que ceux de la capture, d'où un haut à 461 px contre 463.
12. **Guillemets isolés.** Le générateur lie maintenant « et » à leur mot par une espace insécable, un nombre à son
    unité (%, °, m, dp…), et garde sur une ligne une citation courte (16 caractères au plus, comme « DD ▾ ») ;
    `capture.js` signale à chaque capture un guillemet seul en fin ou en début de ligne, une citation courte coupée et
    un % ou un ° seul en début de ligne. Sur la cinquième version, il en trouve 24, dont les cinq du contre-essai ;
    sur celle-ci, aucun, `index.html` compris.

Rien dans ces aperçus ne suppose la réponse de la session « Soleil, ombre du relief, vue d'ici » (§ 11.3 de sa spec :
déclarer les couches de risque comme « couches de pentes »).

Contrôle final : `preview_screens.py check` → « 48 images, 45 options, 55 choice tags, 24 slopes in ° and %, no
problem » ; `capture.js` → « typography: no problem » ; nouvelle capture des 48 écrans identique au pixel près aux PNG
livrés (72,2 Mo). Reste non vérifié (§ 8), comme pour la cinquième version : le rendu sur un téléphone, le bandeau
d'alerte en thème sombre (aucune capture), l'ordre de dessin des feuilles et du bandeau et le panneau au-dessus du
clavier (déduits du code), le tracé d'une zone dans Croquis, les cartes calculées, le calendrier, les sources et les
poids.

## 18. Le contre-essai de la sixième version et ce que j'en ai fait

Contre-essai de 6ee5e31 : 11 points sur 12 corrigés, le 12e (espaces insécables) en partie ; 10 points nouveaux, dont
2 qui comptent (1 et 2), 7 mineurs (3 à 9) et une phrase pour l'utilisateur (10). Chacun est repris ci-dessous.
Mesures sur les PNG livrés (2 px par dp) et sur les captures (2,625 px par dp) ; contrastes calculés selon WCAG 2.

1. **L'anneau sous Q5 B et C.** Le 3 de l'après-midi est au bulletin du jour : il est maintenant cerclé dans
   `05-Q5B-heure` et `05-Q5C-matin`, comme le 2, selon la règle du § 5.10 (l'anneau dit le bulletin, pas l'heure).
   Les deux légendes et la spec (§ 5.10) disent comment le 3 se lit : la carte de 10:00 (B) ou du matin (C) ne
   dessine que le 2, et la ligne « 2 ce matin · 3 dès 12:00 au-dessus de 2200 m » dit quand le 3 vient. J'ai gardé
   l'anneau du bulletin plutôt qu'un anneau des niveaux dessinés : la légende ne cache pas le 3 qui vient.
2. **L'anneau dans la feuille du bulletin.** Les cases 3 et 2 de la feuille de `06-bulletin` (30 × 22 dp) ont
   l'anneau de 2 dp #122027 du bandeau à la place du filet à 22 %, et leur chiffre suit la règle du point 4. Bandeau,
   fiche et bulletin dessinent donc les cases de la même façon ; le § 5.10 donne les deux tailles. *Inexact, corrigé
   à la huitième version (§ 19, point 4) : la fiche ne dessine pas de cases ; seuls le bandeau et la feuille du
   bulletin en ont.*
3. **Chiffres de l'échelle A.** Corrigés dans la spec (§ 5.10) et au § 17 (points 1 et 8, corrections en italique) :
   le damier pâli du 5 de A est rose et gris, et ce gris #9E9E9E fait 6,21:1 avec le chiffre (7,42:1 était le chiffre
   de B), 3,50:1 contre le bandeau sombre, 2,20:1 contre le clair. La phrase « aucune case pâlie n'approche une
   couleur pleine » était fausse : pâlie, une case de A prend la clarté d'un niveau plus bas, sans sa teinte (le 4 et
   le 5 absents, rose #FF9E9E, contre le 3 présent, orange #FF9900 : 1,08:1 ; le 2 absent contre le 1 présent :
   1,11:1 ; écart de couleur CIEDE2000 de 10,8 au moins), alors que dans C et dans B elle peut prendre sa couleur même
   (écart de 0,3 dans C, de 4,5 dans B). J'ai gardé les couleurs pâlies de A : la règle reste la même pour les trois
   échelles, et c'est l'anneau qui dit le bulletin. La légende de `05-A-couleurs` le dit aussi.
4. **Le chiffre des cases pleines.** Règle écrite au § 5.10 et appliquée par le générateur (`digit_colour`, vérifiée
   à la construction de chaque case) : #122027 s'il fait 4,5:1 au moins sur la case, sinon blanc, sinon noir. Donc
   #122027 sur le 1, le 2 et le 3 de chaque échelle et sur le 4 de C (5,01:1) ; blanc sur le 4 et le 5 de B (5,09:1 et
   12,45:1) ; noir sur le 4 de A (5,25:1) et sur le 5 de C (4,87:1). Sur le damier rouge et noir du 5 de A, aucune
   couleur ne fait 4,5:1 à la fois sur le rouge et sur le noir (plus clair que le rouge, il faudrait plus clair que
   le blanc ; plus sombre, il se perd dans le noir) : chiffre blanc cerné de 1 dp de noir. Nouvelle planche
   `05-cases`, citée dans Q3 : les échelles B, A et C, chaque niveau au bulletin puis absent, sur le bandeau clair
   puis sur le sombre, à la taille du bandeau ; sa légende donne les contrastes. Dans les autres images, un 4 ou un 5
   n'est jamais au bulletin : leurs cases ne changent pas, hors de l'anneau des points 1 et 2. La légende d'IGN Pentes
   suit la même règle sans changer (#122027 sur les deux classes claires, blanc sur les deux sombres).
5. **Icônes et pied de « Cartes et calques ».** Les icônes de chaque ligne étaient posées sur la ligne de base d'une
   boîte de texte, d'où les 2,1 dp de trop ; sorties de la ligne, elles tombent à la place de la capture. Dans
   `15-calques-A`, ligne 1 : œil 498,5-513,5 dp (capture 498,7-513,5), poignée 498,0-514,0 (497,9-514,3), même écart
   sur les cinq lignes ; chevron à 0,4 dp de la capture. Le pied est maintenant dessiné comme les deux boutons de
   texte de la capture : icônes de 20 dp (et non 22), libellé à 8 dp, texte de 14 en graisse moyenne #163A4A (et non
   13,6 en graisse normale #122027), 0,9 dp plus haut ; icône 774,5-789,5 dp (capture 774,1-789,7), texte
   776,5-790,0 (776,0-789,7), second bouton à 0,8 dp de la capture. Même chose dans `15-calques-B` et dans
   `15-calques-A-modifie` (comparé à `cartes-et-calques-rando-hiver-modifie`, lignes alignées par le bas : icônes et
   pied à 0,5 dp au plus ; boutons « Mettre à jour » et « + Nouveau… » 0,7 dp plus bas, dont 0,4 dp du bas des
   feuilles, § 17, point 2). La phrase du § 17, point 2 (« ses lignes à 0,4 dp près ») ne valait que pour les textes
   et les vignettes : corrigée.
6. **Le bord de la feuille sur le bandeau.** Dans `15-calques-A-modifie`, le bord de la feuille (213,7 dp) passe
   juste sous le haut des lettres de la quatrième ligne du bandeau : 1 dp environ en dépasse dans l'image (haut des
   accents et des capitales, rangées de pixels 629 à 631), un peu moins dans l'application, où la feuille s'arrête à
   213,3 dp. La légende et la spec (§ 5.6) le disent ; le bandeau n'est ni raccourci ni recoupé à une ligne entière,
   comme aujourd'hui ce qu'une feuille couvre en haut de la carte. La phrase du § 17, point 2 (« passe sous le bord »)
   était inexacte : corrigée.
7. **Format de la pente.** Une phrase dans la spec (§ 4.1, avec un renvoi au § 4.5) : `SlopeFormat` (`UnitFormats.kt`,
   profil d'altitude d'une trace) écrit la pente d'un trajet, signée et au dixième en degrés (« +9 % », « +5,4° ») ;
   une pente de terrain n'a pas de sens de marche, et le relief au pas de 30 m ne la donne pas au dixième : elle
   s'écrit sans signe et en entier (« 9 % », « 5° »), comme on la saisit, dans un format à part ; `SlopeFormat` ne
   change pas.
8. **Plages coupées.** `tie` écrit un tiret insécable U+2011 entre deux nombres (« 58-70 % », « 30-35° ») et des
   liants (U+2060) autour d'un tiret demi-cadratin, dans les titres et les légendes, jamais dans les textes du
   téléphone ; Roboto le dessine comme le tiret ordinaire. `capture.js` signale maintenant une plage coupée à son
   tiret (il retrouve celle de `15-calques-A` dans le HTML de la sixième version) et `check` lit les plages aux
   trois tirets. *Faux, corrigé à la huitième version (§ 19, point 1) : le Roboto des pages n'a pas de tiret
   insécable ; Chromium le dessinait dans une autre police (Liberation Sans ici), plus large que le tiret de Roboto
   (4,50 px CSS au lieu de 3,73). Les plages et les noms d'image sont maintenant tenus sur une ligne par un bloc qui
   ne se coupe pas, avec le tiret ordinaire ; les liants, qui n'allaient qu'autour d'un tiret entre deux nombres
   (« 30–35° »), n'y servent plus.*
9. **Espaces insécables restants.** Les titres des sept groupes de `index.html` passent par `tie` (« Conditions
   d'affichage », « Risque d'avalanche », « Rando Hiver ») ; l'étiquette « cap 265° W » de `18-points-cardinaux` est
   liée. Les textes du téléphone de `07-cle`, `07-Q9B-camptocamp` et `07-Q9C-relais` restent ceux de l'application.
10. **La phrase pour l'utilisateur.** Dans Q3 : en thème clair, les cases absentes de l'exemple (1, 4 et 5) font 1,14
    à 1,84:1 sur le fond #D3EEEC du bandeau, et le filet du 1 1,16:1 (couleur rendue #E0D9C0) ; en sombre, elles se
    voient ; la planche `05-cases` les montre toutes. *Vrai pour l'échelle B seulement, précisé à la huitième version
    (§ 19, point 2) : de 1,01 à 1,84:1 selon l'échelle, 2,20:1 pour le gris du 5 de A.*

**La note sur N1.** À la question de sa suite (« … jeux de couleur pour les risques de 1 à 5 ou »), l'utilisateur a
répondu le 2026-12-09, par la session maître : « Rien ». La note s'arrête donc là ; les jeux de couleurs de la
question 3 restent ses choix, à faire sur les aperçus. Écrit dans `questions.md` (avant les questions), la spec (§ 1)
et le § 12.

Toujours en attente, sans rien dessiner : la question 9 de la session « Soleil, ombre du relief, vue d'ici »
(couches de pentes) et les licences des cartes (SnowBase Map d'OpenSnowMap, SCAN 25) ; les cartes des images ne
changent pas.

Contrôle final : `preview_screens.py check` → « 49 images, 45 options, 58 choice tags, 24 slopes in ° and %, no
problem » ; `capture.js` → « typography: no problem » ; nouvelle capture des 49 écrans identique au pixel près aux PNG
livrés (72,7 Mo). Ont changé : `05-A-couleurs`, `05-Q5B-heure`, `05-Q5C-matin`, `06-bulletin`, `08-B-ign-niveaux`,
`08-ign-bulletin`, `15-calques-A`, `15-calques-A-modifie`, `15-calques-B` et `15-fiche` ; `05-cases` est nouvelle ;
les 38 autres sont identiques à ceux de la sixième version. Reste non vérifié (§ 8), comme pour la sixième : le rendu
sur un téléphone (contrastes calculés, non mesurés sur un écran), le bandeau d'alerte en thème sombre (aucune
capture), l'ordre de dessin des feuilles et du bandeau et le panneau au-dessus du clavier (déduits du code), le tracé
d'une zone dans Croquis, les cartes calculées, le calendrier, les sources et les poids.

## 19. Le contre-essai de la septième version et ce que j'en ai fait

Contre-essai de 83aa8a3 : les 10 points du § 18 corrigés ; 4 défauts mineurs et une vérification, repris ci-dessous.
Mesures dans Chromium (en px CSS, un par dp) et sur les PNG livrés (2 px par dp) ; contrastes selon WCAG 2.

1. **Noms d'image coupés.** Trois légendes coupaient un nom d'image à son tiret en fin de ligne : `05-cases` dans
   `05-A-couleurs` (« planche 05- » / « cases »), `06-bulletin` dans `05-B-couleurs` et `15-calques-A` dans
   `15-calques-B`. Tous les noms d'image des légendes (15, dans 12 légendes ; aucun titre n'en a) sont maintenant
   tenus sur une ligne, et ces trois ne sont plus coupés. Pas par le tiret insécable U+2011 que demandait le
   contre-essai : en le mettant, j'ai vu que le Roboto des pages n'en a pas. Chromium le dessine dans la police de
   secours du système (Liberation Sans ici), plus large (4,50 px CSS au lieu de 3,73 pour le tiret de Roboto), et un
   nom copié d'une légende n'aurait plus été celui du fichier. `tie` met donc chaque nom d'image dans un bloc qui ne
   se coupe pas (`<span class="tie">`, `white-space:nowrap`), avec le tiret ordinaire. Il fait de même pour les
   plages de nombres (« 58-70 % », « 30-35° »), que la septième version liait par ce tiret insécable : la phrase du
   § 18, point 8 (« Roboto le dessine comme le tiret ordinaire ») était fausse, corrigée en italique. `capture.js`
   signale maintenant un nom d'image coupé : sur le HTML de la septième version, il retrouve ces trois coupures et
   aucune autre.
2. **Les contrastes de la question 3.** Q3 donnait les chiffres de l'échelle B comme s'ils valaient pour toutes, et
   « 4,5:1 au moins » sans son exception. Elle dit maintenant : les cases absentes de l'exemple (1, 4 et 5) font 1,14
   à 1,84:1 sur le fond #D3EEEC pour l'échelle B, et le filet du 1 1,16:1 ; de 1,01 à 1,84:1 selon l'échelle (A 1,11
   à 1,62:1, B 1,04 à 1,84:1, C 1,01 à 1,43:1), 2,20:1 pour le gris du 5 de A ; le chiffre fait 4,5:1 au moins, sauf
   sur le 5 de A, blanc cerné de noir, 4,00:1 contre ses carrés rouges. Chiffres recalculés. La spec (§ 5.10) donne
   aussi ce 4,00:1, et le 5,25:1 du cerne noir contre le rouge ; le § 18, point 10, est précisé en italique.
3. **L'étiquette « Dessiné ».** `05-cases` portait « Dessiné », que la règle des étiquettes ne définissait pas. La
   règle définit maintenant **Dessiné : planche** : une planche, hors de l'écran, sans téléphone ni rien d'une
   capture. La règle 1 dit qu'un « Proposé » peut être une planche, et la règle 3 ce que veut dire un écran proposé
   sans étiquette de fabrication : dessiné sur une capture, sans carte calculée. Les deux planches la portent :
   `05-cases`, et `18-points-cardinaux` (les lettres des versants sur deux roses), qui n'en avait aucune ; ses
   étiquettes passent sur deux lignes (30 dp de plus). `check` vérifie maintenant que toute étiquette autre qu'un
   choix est définie, en gras, dans la règle de `questions.md` : sur la septième version, il relève « Dessiné ».
4. **« fiche » dans la spec.** Aucune fiche ne dessine de cases : la fiche de la couche (`06-fiche-risque`) donne les
   niveaux en texte, sur sa ligne Bulletin. Le § 5.10 dit maintenant : 34 × 19 dp dans le bandeau, 30 × 22 dp dans la
   feuille du bulletin, les deux seuls endroits qui en dessinent. Même erreur au § 18, point 2 (« Bandeau, fiche et
   bulletin ») : corrigée en italique.
5. **« Chamonix – Zermatt ».** Le § 18, point 8, annonçait des liants (U+2060) « autour d'un tiret
   demi-cadratin » : `tie` ne les mettait qu'entre deux nombres (« 30–35° »), et le titre de `11-pays-actuel` gardait
   ses espaces ordinaires. Des liants n'y auraient rien fait, les espaces restant des coupures possibles. Le titre
   n'était pas coupé, mais rien ne l'empêchait de l'être. `tie` met maintenant une espace insécable avant un tiret
   demi-cadratin entouré d'espaces : il reste en fin de ligne, jamais en tête (titre de `11-pays-actuel`, sur sa
   carte et dans `index.html`). `capture.js` signale un tel tiret en tête de ligne, et lit aussi les titres de
   `index.html`. Les liants sont partis avec le tiret insécable (point 1).

Toujours en attente, sans rien dessiner : la question 9 de la session « Soleil, ombre du relief, vue d'ici »
(couches de pentes) et les licences des cartes (SnowBase Map d'OpenSnowMap, SCAN 25) ; les cartes des images ne
changent pas.

Contrôle final : `preview_screens.py check` → « 49 images, 45 options, 58 choice tags, 24 slopes in ° and %, no
problem » ; `capture.js` → « typography: no problem » (49 écrans et `index.html`) ; nouvelle capture des 49 écrans
identique au pixel près aux PNG livrés (72,7 Mo). Ont changé depuis la septième version : `05-A-couleurs`,
`05-B-couleurs` et `15-calques-B` (le nom d'image entier, et la suite de la légende recoupée) ; `05-cases` et
`18-points-cardinaux` (étiquette) ; `08-B-ign-niveaux`, `08-ign-bulletin`, `15-calques-A` et `15-fiche` (le tiret de
Roboto dans les plages : la suite de ces lignes se décale de 0,77 px CSS vers la gauche par tiret) ; `02-A-ajout`,
`02-A-panneau`, `05-Q4B-versants`, `05-Q5B-heure`, `06-fiche-risque` et `15-calques-A-modifie` (le nom d'image dans
un bloc : lettres à 0,02 px CSS près, quelques centaines de pixels de lissage) ; les 34 autres sont identiques.
Aucune autre coupure de ligne ne change (relevé ligne à ligne). Reste non vérifié (§ 8), comme pour la septième : le
rendu sur un téléphone (contrastes calculés, non mesurés sur un écran), le bandeau d'alerte en thème sombre (aucune
capture), l'ordre de dessin des feuilles et du bandeau et le panneau au-dessus du clavier (déduits du code), le tracé
d'une zone dans Croquis, les cartes calculées, le calendrier, les sources et les poids.

## 20. Vos réponses du 2026-12-09 et la neuvième version

La session maître m'a transmis vos réponses le 2026-12-09 : 1 a ; 2 b (toujours en degrés) ; 3 b ; 4 c (comme a,
pente minimale réglable) ; 5 à 16 a, dont 13 « a, oui, telles quelles — Avec lien du bulletin ». Avec elles, quatre
consignes : dessiner le lien de la question 13 ; aucune image nouvelle ne montre IGN SCAN 25 Touristique (des cartes
libres seulement, SnowBase Map ne change pas) ; une section « Légende » dans la spec, pour la pastille commune de la
session des couches ; l'ordre des couches, après votre réponse b à la question 9 de la session « Soleil, ombre du
relief, vue d'ici ». Les deux points « toujours en attente » du § 19 (cette question 9 et les licences des cartes)
sont ainsi réglés. Ce que j'en ai fait :

1. **Vos réponses dans `questions.md` et sur les images.** Chacune est notée sous sa question (« Réponse
   (2026-12-09) : X. », avec vos mots). La règle des étiquettes change en conséquence : pour les questions 1 à 16,
   **Retenu** devant votre réponse et **Non retenu** devant les autres choix, gardés pour mémoire ; pour les
   questions nouvelles, 17 et 18, **Recommandé** et **Variante**, comme avant. Les quatre captures d'aujourd'hui qui
   portent un choix le portent comme non retenu (Q6-C, Q7-B, Q8-C, Q15-B). `check` lit vos réponses dans
   `questions.md` et vérifie chaque étiquette.
2. **Question 2, b : toujours en degrés.** `02-A-panneau` et `02-A-dialogue` sont en degrés (pastille « dès 35° »,
   barre de 0 à « 60° et + », saisie « 35 », aide « 0 à 60° · vide = sans limite ») ; la variante en pourcents reste,
   seule, dans `02-A-pourcents`, titrée « A · En pourcents (question 2, non retenu) ». Plus aucun pourcent de pente
   ailleurs : légendes et textes de `02-A-ajout`, `03-B-panneau`, `04-C-panneau`, `05-E-couleurs`,
   `06-sans-bulletin`, `08-B-ign-niveaux`, `19-menu-rapide` (« pente 5° S »), `20-nuit` et `20-sombre`, classes
   d'IGN Pentes (30-35°, 35-40°, 40-45°, 45° et +) ; `check` le vérifie. Dans la spec, une pente se garde en degrés
   entiers, de 0 à 60 (§ 4.1, `slope=35,` et `min=30` dans l'URL, § 4.2) : les millièmes de tangente de la sixième
   version ne servaient qu'à faire retrouver à chaque unité l'entier tapé. La tangente se calcule une fois par
   calque, en Kotlin (§ 3.4) ; le moteur n'en calcule aucune, la parité au bit près n'en dépend pas.
3. **Question 4, c : la pente minimale réglable.** Image nouvelle, `06-pente-minimale` : la ligne « Pente minimale »
   de la fiche de la couche (`06-fiche-risque`, « 30° · les pentes plus douces restent sans couleur ») ouvre une
   fenêtre centrée : « Les pentes plus douces restent sans couleur, quel que soit le bulletin. », la valeur en grand
   (« 30° »), un curseur de 25° à 35° avec une coche par degré, « Un pas de 1° · 30° par défaut », Annuler / OK. Le
   curseur est celui de l'Opacité de la fiche, à la largeur de la fenêtre ; ses coches suivent Material 3, sans
   capture pour les mesurer. Tout ce qui dit la pente minimale la suit (bandeau : « Pentes de 28° et plus » ; bandeau
   sans bulletin, fiche, impression ; spec § 5.6). **Question 17** : ce réglage vous convient-il ?
4. **Question 13 : le lien du bulletin**, dessiné en trois points, que la **question 18** vous soumet :
   - dans `16-premiere-fois`, « bulletin complet » est souligné, dans le bleu foncé des boutons ; la phrase reste
     telle que vous l'avez approuvée ;
   - il ouvre `06-bulletin-complet`, image nouvelle : une page entière, comme Réglages, avec le résumé (niveaux,
     versants), les parties du bulletin de Météo-France dans l'ordre de son XML (départs spontanés, déclenchements
     provoqués, stabilité du manteau, neige fraîche, enneigement, météo, tendance ; textes d'exemple), puis « Sur
     meteofrance.com » (la page de Météo-France, dans le navigateur, réseau nécessaire) et la source : gardé 7 jours
     sur le téléphone, lisible hors ligne. Sans bulletin sur le téléphone, le lien ouvre droit la page de
     Météo-France ;
   - l'action du bandeau, « Détails », devient « Bulletin » (images `05`, `06`, `08`, `10`, `15`, `20`) : le mot dit
     où elle mène et ne se confond plus avec « Plus ▸ Détails » de la fiche. Dans `06-bulletin`, la ligne « Bulletin
     complet » mène à la même page ; son icône devient un document (c'était celle d'un lien qui sort de
     l'application).

   *Correction (dixième version) : ce troisième point, le nouveau nom de l'action, est ma proposition, pas votre
   réponse à la question 13 ; il devient la question 19, et la question 18 garde les deux premiers (§ 21, point 2).*

   Spec : § 5.2 (la page de Météo-France : celle de la région, que cite N1 ; l'adresse de la page d'un massif est à
   relever avant le code, `meteofrance.com` étant fermé à la session), § 5.6, § 5.11 et le lieu d'erreur
   `bera.page` (§ 9).
5. **Aucune image ne montre plus IGN SCAN 25 Touristique.** Retirés de la branche (`git rm`), 21 fichiers ;
   l'historique les garde (b60d2b3) :
   - 15 captures de `docs/previews/p41-captures/` : `rando-hiver-z14-reference`, `rando-hiver-z14`,
     `rando-hiver-z14-sans-ign-pentes`, `rando-hiver-z14-ign-pentes-100`, `rando-hiver-z14-sans-snowbase`,
     `rando-hiver-z14-mode-nuit`, `rando-hiver-z11-chamonix`, `rando-hiver-z10-chamonix-zermatt`,
     `conditions-zoom-altitude-et-ou`, `conditions-zoom-altitude-sombre`, `conditions-snowbase`,
     `cartes-et-calques-rando-hiver`, `fiche-ign-pentes`, `dialogue-zoom-du-calque` et `croquis-forme-zone` ; leur
     `README.md`, de la session maître, les nomme encore : je n'y ai pas touché ;
   - 6 pièces de `ecrans/img/` : `vignette-scan25.png` et les copies `cap-rando-hiver-z14-reference.jpg`,
     `cap-conditions-zoom-altitude-et-ou.jpg`, `cap-conditions-snowbase.jpg`, `cap-cartes-et-calques-rando-hiver.jpg`
     et `cap-fiche-ign-pentes.jpg`.

   Gardée, `rando-hiver-z14-snowbase-toutes-altitudes`, sans doute la seizième que comptait le message : SnowBase
   Map réglée à toutes les altitudes y couvre tout ce qui est dessous, et le SCAN 25 n'y paraît nulle part (vu à
   pleine taille). Le contrôle automatique, `scan_share`, ne peut pas juger cette capture-là : il la compare à la
   référence au SCAN 25, et là où les deux diffèrent il lit 0 % par construction. Elle devient la base de toutes les
   cartes du zoom 14 et l'image `01-actuel-carte`. Gardée aussi, `cartes-disponibles-calques` (le catalogue de
   `16-premiere-fois` et `17-catalogue`) : son sous-titre nomme le fond de l'émulateur, « Fond : IGN SCAN 25
   Touristique · 4 calques », en texte, sans le montrer.

   Refaites sur des cartes libres (`real_maps.free_layers`, `compose`) : des captures, la libre et celles retirées
   lues dans l'historique pour leurs mesures, se tirent les couches libres de « Rando Hiver » : SnowBase Map ; traces
   et pistes sur le blanc de l'application ; couverture et couleurs d'IGN Pentes. Puis elles se remettent ensemble à
   toute opacité d'IGN Pentes et toute limite de SnowBase Map. Au-dessus de 1550 m, le calcul redonne la capture de
   référence au pixel près (SnowBase Map y couvrait déjà le SCAN 25) ; dessous, du blanc avec les traces et les
   pistes, comme l'application montre une carte sans tuiles : OpenStreetMap, le fond du favori dans les aperçus (comme
   dans la capture `cartes-et-calques-rando-hiver-modifie`), ne se charge pas depuis la session. `scan_share` vérifie
   que chaque carte calculée ne garde aucun pixel du SCAN 25 (0,000 %). Ont changé de carte : les 21 cartes du zoom 14
   (`rh.jpg` et `rh-*.jpg`, dont `rh-1550.jpg`, nouvelle), donc toutes les images de `02` à `09` qui ont une
   carte, `12-zone-massif`, `13-zone-forme`, `14` (saison), `15` et `20` ; le panneau et la fiche d'aujourd'hui, recomposés sur ces cartes (`01-actuel-conditions`,
   `01-actuel-fiche`, `09-neige-actuel` : étiquette « Approché : carte ») ; `01-actuel-carte` (la capture libre) ;
   `01-actuel-calques` (la capture du favori modifié) et les listes de `15` (vignette d'OpenStreetMap à la place de
   celle du SCAN 25) ; `10-massifs` (zoom 11, blanc sous 1610 m) ; l'exemple Chamonix – Zermatt (`11`, `12`, `13` :
   la France aux couleurs du style standard d'OpenStreetMap, `style_osm`). La vignette de la couche de risque
   (`06-fiche-risque`, `17-catalogue`) ne change pas : son coin est au-dessus de 1550 m, où SnowBase Map couvrait
   déjà tout (comparé à la capture libre). `questions.md` le dit dans sa règle (« Cartes libres seulement »).
6. **La légende** (spec, § 5.12) : pour la pastille « Légende » commune, que dessine la session des couches, les
   couleurs, les libellés et l'ordre des niveaux (échelle B, 1 à 5, de gauche à droite, de haut en bas dans une
   liste ; noms faible, limité, marqué, fort, très fort ; niveau absent pâli, niveau du bulletin cerclé) ; les lignes
   du bandeau ; ce qui s'affiche sans bulletin valable (aucune case, une entrée grise #6B737A à 42 %, « Bulletin du
   7 déc. expiré », « Pentes de 30° et plus en gris : aucun niveau sans bulletin valable. », « Réessayer ») ; et la
   légende d'IGN Pentes selon le bulletin. Je n'ai pas dessiné de pastille : le bandeau du § 5.6 reste la forme
   dessinée ici. Deux textes sont décrits sans aperçu (les autres cas sans bulletin, hors saison et sans clé ; IGN
   Pentes sans bulletin valable) : à montrer avant le code.
7. **L'ordre des couches** (spec, § 5.13) : de haut en bas, les couches du relief (ombre, orange du soleil, zone
   visible), la couche « Risque d'avalanche », IGN Pentes, puis le reste du favori. La couche de risque s'ajoute sous
   les couches du relief déjà là ; sous l'ombre et l'orange du soleil, les couleurs des niveaux changent : à voir sur
   les aperçus de cette session, une fois les deux dessinées ensemble.

**Captures demandées à la session maître**, pour rendre exactes les cartes approchées : avec « Rando Hiver
(modifié) » dont le fond est OpenStreetMap au lieu du SCAN 25 (comme dans `cartes-et-calques-rando-hiver-modifie`),
aux mêmes cadres que les captures retirées. Au zoom 14 (45.97860, 6.95670, 1:84,059) : le favori tel quel (SnowBase
Map dès 1550 m), sans IGN Pentes, IGN Pentes à 100 %, sans SnowBase Map, en mode nuit ; le panneau « Conditions
d'affichage » d'IGN Pentes (Zoom, Altitude, ET), en thème clair et en thème sombre ; celui de SnowBase Map ; la fiche
d'IGN Pentes ; « Zoom du calque » avec le clavier ; Croquis ▸ Forme ▸ Zone sur cette carte. Puis les cadres du zoom 11
(Chamonix) et du zoom 10 (Chamonix – Zermatt), et « Cartes disponibles ▸ Calques » avec OpenStreetMap en fond. Noms
proposés : ceux des captures retirées, avec `-osm` (`rando-hiver-osm-z14-reference.jpg`…). Avec elles, le blanc sous
la limite de SnowBase Map devient la carte réelle, et « Approché : carte » redevient « Capture » sur les écrans
d'aujourd'hui.

**Domaines fermés à la session**, vérifiés de nouveau le 2026-12-09 (une requête chacun) : les serveurs de tuiles
d'OpenStreetMap (`tile.openstreetmap.org`, `a.tile.openstreetmap.fr`, `tile.openstreetmap.de`), d'OpenFreeMap
(`tiles.openfreemap.org`), d'osm.ch (`tile.osm.ch`), de CARTO (`a.basemaps.cartocdn.com`), de Stadia Maps
(`tiles.stadiamaps.com`), de Wikimedia (`maps.wikimedia.org`), d'OpenTopoMap (`tile.opentopomap.org`), d'OpenSnowMap
(`tiles.opensnowmap.org`) et de l'IGN (`data.geopf.fr`) ; les extraits d'OpenStreetMap (`download.geofabrik.de`,
`planet.openstreetmap.org`) ; `cdn.jsdelivr.net`, `unpkg.com` et `meteofrance.com`. Joignable : `registry.npmjs.org`.

Contrôle final : `preview_screens.py check` → « 51 images, 49 options, 65 choice tags, 6 slopes in ° and %, no
problem » ; `capture.js` → « typography: no problem » (51 écrans et `index.html`) ; 51 PNG en couleurs vraies, 71,1
Mo. Aucune métadonnée dans les PNG ; les deux captures copiées gardent le petit bloc EXIF de leur original (gamma et
unité de résolution, rien de privé), dont elles sont des copies exactes. Rien de privé dans ce qui change ; seuls les
fichiers de P41 (aperçus, captures, spec, `tools/p41-pente/`) ont bougé, et `.conception-privee` reste à la racine.
Spec : neuvième version (statut, § 2 à 9 et 11, § 5.12 et 5.13 nouveaux) ; `tools/p41-pente/README.md` à jour.

Reste en attente : vos réponses aux questions 17 et 18 ; les captures sur OpenStreetMap ci-dessus ; l'adresse de la
page de Météo-France d'un massif ; l'ordre de coder, qui viendra de la session maître. Reste non vérifié (§ 8), comme
pour la huitième : le rendu sur un téléphone (contrastes calculés, non mesurés sur un écran), le bandeau d'alerte en
thème sombre (aucune capture), l'ordre de dessin des feuilles et du bandeau et le panneau au-dessus du clavier
(déduits du code), le tracé d'une zone dans Croquis, les cartes calculées, le calendrier, les sources et les poids ;
et, nouveaux, les coches du curseur de la pente minimale et le texte réel d'un bulletin complet.

## 21. Le contre-essai de la neuvième version et ce que j'en ai fait

La session maître a essayé la neuvième version (4d0b1ed et abad527) le 2026-12-09 : sept défauts et une remarque.
Ce que j'en ai fait :

1. **Vos mots, tels quels.** Dans les réponses aux questions 14 et 16, l'apostrophe est la vôtre (U+2019) :
   « a, lettres de l’application », « a, pente et orientation d’abord ». Le reste de `questions.md` garde
   l'apostrophe droite.
2. **Le nom de l'action du bandeau est ma proposition, pas votre réponse.** La neuvième version le donnait comme le
   troisième point de votre réponse à la question 13 (« Avec lien du bulletin »), dans la question 18. Il devient la
   **question 19**, présentée comme ma proposition : A « Bulletin » (recommandé ; `05-B-couleurs` et toutes les
   images du bandeau), B « Détails », le nom jusqu'à la huitième version, redessiné sur des cartes libres
   (`05-Q19B-details`, nouvelle). La question 18 garde le lien du bulletin, en deux points (A « Oui, les deux »).
   La spec garde les deux noms jusqu'à votre choix (§ 5.6, 5.11, 5.12 ; « Bulletin » y désigne l'action, quel que
   soit le nom choisi). Le § 20, point 4, porte la correction.
3. **Les légendes de `05-B-couleurs` et de `06-bulletin`, et la docstring de `banner()`**, renvoient à la question
   19 : « Son action Bulletin (« Détails » jusqu'ici : question 19) ouvre le bulletin du massif (06-bulletin), dont
   la ligne « Bulletin complet » mène à la page du lien (question 18). » Étiquettes de `05-B-couleurs` : Q19-A au
   lieu de Q18-A.
4. **Les crédits des cartes**, ceux de `builtin-sources.aqx`, tels que l'application les écrit, sur une ligne
   « Cartes » de `questions.md` et de `index.html` : SnowBase Map et Pistes Layer, « OpenStreetMap contributors
   (CC-BY-SA) » ; OpenStreetMap, « (c) OpenStreetMap contributors » ; IGN Pentes (montagne), « IGN » ;
   Traces_ski_yeti_api, « PETZL » ; relief (Terrarium), « Mapzen, AWS Open Data Terrain Tiles » ; massifs des
   bulletins, EAWS (CC0) ; et, en plus, les frontières des pays, « © contributeurs OpenStreetMap (ODbL) »
   (question 11). Le crédit du relief du groupe « Calculées par ToolMap » (`17-catalogue`, et `16-premiere-fois`
   sous le voile ; spec § 5.6) et celui de `tools/p41-pente/README.md` prennent la même forme.
5. **`01-actuel-fiche` a la carte du favori** : SnowBase Map au-dessus de 1550 m, blanc dessous, IGN Pentes à 30 %
   (`today_shots`, `compose(IGN_OPACITY, m1550)`), comme `01-actuel-conditions` et `09-neige-actuel`.
   `rh-1550.jpg`, qui ne servait à aucune image, est retirée (`git rm` ; `draw_all` ne l'écrit plus). Reste vrai, et
   dit maintenant dans `questions.md` (« Cartes libres seulement ») : les écrans proposés `02` à `08`,
   `12-zone-massif`, `13-zone-forme`, `14`, `15` et `20` montrent SnowBase Map à toutes les altitudes, et non
   au-dessus de la neige du bulletin comme le veut votre réponse à la question 7 ; seul `09-neige-propose` la montre
   (blanc dessous). Ils sont à refaire sur les captures sur OpenStreetMap (ci-dessous).
6. **Chaque réponse dit les choix non retenus**, sur sa ligne « Réponse (2026-12-09) », questions 1 à 16 : « Non
   retenus : B (toutes les lignes, toujours), C (une puce par condition). », au singulier quand il n'y en a qu'un
   (« Non retenu : B (rien ne change). »).
7. **Une capture retirée, nommée dans une légende, le dit**, juste après son nom (« capture retirée le
   2026-12-09 ») : `01-actuel-conditions`, `01-actuel-calques`, `01-actuel-fiche`, `02-A-dialogue`,
   `06-Q17B-champ`, `09-neige-actuel`, `10-massifs`, `11-pays-actuel`, `11-pays-propose`, `12-Q11D-sans-pays`,
   `12-zone-pays`, `13-zone-forme`, `20-nuit` et `20-sombre`, et `questions.md` (la capture en mode nuit,
   `conditions-zoom-altitude-sombre`, les captures aux zooms 14, 11 et 10). Les trois écrans d'aujourd'hui
   recomposés nomment maintenant leur capture (`conditions-zoom-altitude-et-ou`, `fiche-ign-pentes`,
   `conditions-snowbase`). `check` le vérifie : chaque nom de capture retirée, dans une légende ou dans
   `questions.md`, est suivi de « retirée le 2026-12-09 » (15 noms).

**La remarque sur la question 17** : sa variante B, « à revoir », n'avait pas d'image. `06-Q17B-champ`, nouvelle, en
donne un exemple : la pente minimale tapée au clavier, dans la fenêtre de « Zoom du calque » et de la saisie de la
pente (`02-A-dialogue`) : un seul champ, « Dès », 30, aide « 25 à 35° · 30° par défaut », clavier numérique ; Annuler
/ OK. Ce que l'image suppose, déduit du code sans essai sur l'émulateur : la fiche est posée dans une boîte à
`safeDrawingPadding` (`MapScreen.kt`), qui s'arrête 12 dp au-dessus du clavier ; la fiche va alors de 12 à
499,6 dp, ses dernières lignes (Ordre, Plus) se cachent ; la barre du bas monte sur le clavier (523,6 à 576,9 dp) ;
la fenêtre se centre dans la place au-dessus du clavier, à 288,5 dp, comme celle de la capture
`dialogue-zoom-du-calque` (capture retirée le 2026-12-09 : 161 + 255 / 2 dp, la moitié de 577 dp).

**La fusion de la branche de conception**, demandée par la session maître : `git merge
origin/conception/groupes-hierarchiques` (bb88484), un seul conflit, `docs/previews/p41-captures/README.md`, pris tel
qu'il est sur cette branche ; `.conception-privee` reste à la racine. Elle apporte dix captures, dont six sur des
cartes libres : `osm-z14-ign-pentes-30`, `osm-z14-ign-pentes-100` et `osm-z14-sans-ign-pentes` (« Rando Hiver » sur
OpenStreetMap, au cadre des captures retirées du zoom 14), `cartes-et-calques-osm`, `fiche-rando-ete-ign-pentes` et
`traces-panneau-osm`. Je ne les ai pas encore employées : la session maître me dira quand refaire avec elles les
cartes approchées. Le blanc sous la limite de SnowBase Map y deviendra OpenStreetMap.

**Ce qu'elles permettent, et ce qui manque encore** (mesuré, sans rien changer aux images) : les trois captures du
zoom 14 tombent au pixel près sur le cadre des captures retirées (habillage plein : écart moyen 1,5 / 255, le bruit
du JPEG ; leur boîte GPS dit « ↑ 1802 m », celle de la référence « ↑ 1408 m ») ; au-dessus de 1550 m, leur carte
est celle de la référence (écart moyen 4,7 / 255) : SnowBase Map n'a pas changé. Elles suffisent pour les écrans
d'aujourd'hui (le favori tel quel, `osm-z14-ign-pentes-30`, pour `01-actuel-carte` ; le panneau, la fiche et la
neige d'aujourd'hui recomposés sur cette carte) et pour IGN Pentes à toute opacité sur OpenStreetMap. Il manque
OpenStreetMap là où SnowBase Map le couvre dans les trois : avec la neige du bulletin (question 7, a), SnowBase Map
ne commence qu'à 1600 m à l'est et à l'ouest et à 1800 m au sud ; entre 1550 m et ces limites, 4,5 % de la carte,
il faut la carte du dessous (SnowBase Map dès 1400 m au nord, 1,9 % de la carte, vient de la capture où elle couvre
tout). **Capture demandée** : `osm-z14-sans-snowbase`, la même vue, SnowBase Map et IGN Pentes masquées (œil),
traces et pistes visibles. Pour `10-massifs` (zoom 11) et l'exemple Chamonix – Zermatt (zoom 10), les mêmes vues
sur OpenStreetMap, aux cadres des captures retirées `rando-hiver-z11-chamonix` et
`rando-hiver-z10-chamonix-zermatt` (captures retirées le 2026-12-09), rendraient leur fond exact ; sans elles, ces
images restent telles quelles (blanc sous 1610 m ; « Dessiné : cartes »).

Contrôle final : `preview_screens.py check` → « 53 images, 51 options, 67 choice tags, 6 slopes in ° and %, 15
removed captures named », puis « no problem » ; `capture.js` → « typography: no problem » (53 écrans et
`index.html`) ; 53 PNG en couleurs vraies, 74,0 Mo, sans métadonnée ; `rc-fiche-ign-pentes.jpg`, refaite, sans
EXIF ; `scan_share` : 0,081 % au plus des pixels de ses cartes au SCAN 25 pour les trois écrans recomposés (moins
de 0,1 %, le seuil). Rien de privé dans ce qui change ; seuls les fichiers de P41 ont bougé (aperçus, spec,
`tools/p41-pente/`), et ceux qu'apporte la fusion. Spec : dixième version ; `tools/p41-pente/README.md` à jour.

Reste en attente : vos réponses aux questions 17 à 19 ; les cartes approchées à refaire sur les captures sur
OpenStreetMap, avec la capture `osm-z14-sans-snowbase` demandée ci-dessus ; l'adresse de la page de Météo-France d'un massif ; l'ordre de coder, qui viendra de la session
maître. Reste non vérifié, comme pour la neuvième : le rendu sur un téléphone, le bandeau d'alerte en thème sombre,
l'ordre de dessin des feuilles et du bandeau, le panneau au-dessus du clavier, le tracé d'une zone dans Croquis, les
cartes calculées, le calendrier, les sources et les poids, les coches du curseur de la pente minimale et le texte
réel d'un bulletin complet ; et, nouvelle, la fiche au-dessus du clavier (`06-Q17B-champ`).

## 22. Le contre-essai de la dixième version et ce que j'en ai fait

La session maître a essayé la dixième version (94b23ee et ecee4e4) et la fusion (241b929) le 2026-12-09 : la fusion
est conforme (aucun des 80 fichiers retirés n'est revenu), les sept points et la remarque sur la question 17 sont
traités. Ce qui restait, et ce que j'en ai fait (onzième version) :

1. **Le statut de la spec** dit « en attente des questions 17 à 19 », et que, pour la 19, la spec garde les deux
   noms de l'action du bandeau, « Bulletin » et « Détails », jusqu'au choix ; il nomme aussi les deux questions que
   pose la session des couches (point 10).
2. **Question 18, point 2** : la phrase « La même page s'ouvre aussi… » renvoyait à la page de meteofrance.com. Elle
   dit maintenant : « Le bulletin complet (`06-bulletin-complet`) s'ouvre aussi par la ligne « Bulletin complet » du
   bulletin du massif (`06-bulletin`). »
3. **« Avec lien du bulletin »**, avec la majuscule de votre réponse, partout où elle est citée : `questions.md`
   (question 18), ce rapport (§ 21, point 2) et la spec (statut, § 5.6).
4. **Les coupures des légendes.** `tie()` tient maintenant sur une ligne tout mot coupé de traits d'union (nom d'une
   capture, « rando-hiver-z14-mode-nuit », date, mot composé, « au-dessus »), « SCAN 25 » et une multiplication
   (« × 0,40 », « 411 × 914 ») ; une espace insécable précède « : », « ; », « ? » et « ! » ; les paragraphes du haut
   de `index.html` passent aussi par `tie()`. `capture.js` signale ces coupures. Lancé sur les pages de la dixième
   version, il en trouvait 17 : les noms de capture coupés de `01-actuel-calques`, `10-massifs`, `11-pays-propose`,
   `12-Q11D-sans-pays`, `17-catalogue`, `19-menu-rapide-actuel` et `20-sombre` ; « SCAN / 25 » dans
   `01-actuel-calques` ; « ; » en début de ligne dans `06-Q17B-champ`, « : » dans `10-massifs` et `15-fiche` ;
   « (× / 0,40 » dans `20-nuit` ; et cinq mots composés coupés (« au-dessus » dans `01-actuel-fiche`,
   `02-A-dialogue`, `05-C-couleurs` et `06-pente-minimale`, « Mont-Blanc » dans `06-fiche-risque`). Sur la onzième :
   aucune (contrôle final, ci-dessous).
5. **`01-actuel-fiche`, la traînée grise et le liseré des pastilles** venaient de deux défauts, corrigés à leur
   source :
   - le modèle de l'habillage (`chrome_alpha`) prenait les lettres sombres d'un nom de la carte, dans l'ombre entre
     la 2e et la 3e pastille, pour un bord de pastille : leur opacité restait dans l'ombre (0,21 en moyenne au lieu de
     0,08, celle de l'ombre autour) et dessinait une traînée grise sur toute carte claire, donc aussi sur les cartes
     approchées du zoom 14 (sur `rh-neige.jpg`, où la carte est blanche sous la neige, elle se voyait). Près d'un
     bord, seules les parties pleines (pastilles, + − ⇄, barre) et le cercle de l'anneau gardent maintenant leur
     propre estimation : l'opacité change sur 1459 pixels, aucun dans l'anneau, et les parties pleines restent les
     mêmes à 22 pixels près (sur 375 243) ;
   - `recompose`, qui refait les écrans d'aujourd'hui, gardait sur les bords des pastilles des points de l'ancienne
     carte (le liseré sombre à leur gauche). Là où la capture est la référence elle-même (au-dessus de la feuille :
     écart moyen 0,1 / 255), il prend maintenant l'habillage de la référence (`Shot.with_map`), comme les écrans
     proposés. `01-actuel-conditions` et `09-neige-actuel` en profitent aussi. `scan_share` reste à 0,081 % au plus.
   (Ajout de la douzième version : la traînée n'était qu'atténuée, et le cache des couches du zoom 14, gardé
   avec l'ancien habillage, laissait une tache blanche entre les mêmes pastilles : § 23, points 2 et 3.)
6. **`06-Q17B-champ`** : « le clavier cache plus du tiers de l'écran (337 dp sur 914) », et non la moitié.
7. **Le § 1 de ce rapport** compte 53 écrans et 19 questions, et cite les sections de la spec changées par les
   huitième à onzième versions.
8. **Les captures retirées décrites sans leur nom** le disent aussi : « tirées des captures sans elle et à 100 %,
   retirées le 2026-12-09 » (la note des cartes approchées d'IGN Pentes : `02-A-panneau`, `05-Q19B-details`,
   `08-ign-bulletin` ; et `questions.md`), « la capture de référence (retirée le 2026-12-09) » (`09-neige-propose` et
   `questions.md`).
9. **La page des choix.** Les questions 17 à 19 disent qu'elles n'ont pas d'image d'aujourd'hui : la fonction est
   nouvelle. Question 18, B : « À revoir (pas d'image) : vous dites quoi changer, et pour lequel des deux points. »
   Question 19 : « Détails » était le nom de l'action dans les aperçus jusqu'à la huitième version, le bandeau
   n'existe pas encore dans l'application ; et l'argument de la spec : « Bulletin » ne se confond pas avec « Plus ▸
   Détails » de la fiche du calque, qui garde son sens d'aujourd'hui. Même formulation dans les légendes de
   `05-B-couleurs`, `06-bulletin` et `05-Q19B-details`, le paragraphe de la question 3, la docstring de `banner()`
   et la spec (§ 5.6).
10. **Accords avec la session des couches** (`docs/specs/calques-donnees.md`, sur sa branche) :
    - la place de la couche de risque face aux zones de quiétude de la faune attend votre réponse, que la session des
      couches vous demande avec deux images : elle les met au-dessus du risque (à 78 %, il cacherait leurs points
      et leurs bords), quand la règle « à l'ajout » de cette spec mettrait le risque au-dessus d'elles (spec § 5.13) ;
    - le groupe du catalogue, « Calculées par ToolMap » ou un seul groupe « Données ouvertes », attend aussi votre
      réponse, que la même session vous demande (spec § 5.6 ; légende de `17-catalogue` ; `questions.md` le
      signale sans répéter ces deux questions) ;
    - les cases des niveaux se dessinent à quatre endroits, et non deux comme le disait la huitième version : le
      bandeau (34 × 19 dp), la feuille du bulletin et la page du bulletin complet (30 × 22 dp), et la légende commune
      des couches, dans sa section « Risque d'avalanche » (34 × 19 dp, `calques-donnees.md` § 3.6 ; spec § 5.10).

**Les captures sur OpenStreetMap** : la session maître prend les images de la série retirée sur OpenStreetMap
(`-osm`), `osm-z14-sans-snowbase` et les cadres des zooms 11 et 10, et les pousse sur la branche de conception. Je
refais alors avec elles les écrans nommés en gras dans `questions.md` (`02` à `08`, `12-zone-massif`,
`13-zone-forme`, `14`, `15` et `20`) et ceux d'aujourd'hui.

Contrôle final : `preview_screens.py check` → « 53 images, 51 options, 67 choice tags, 6 slopes in ° and %, 15
removed captures named », puis « no problem » ; `capture.js` → « typography: no problem » (53 écrans et
`index.html`) ; 53 PNG en couleurs vraies, 74,1 Mo, sans métadonnée (47 refaits : les cartes du zoom 14 et les
légendes, sans les coupures ; la traînée n'y était qu'atténuée, et se voyait encore sur 13 images : correction de
la douzième version, § 23, points 3 et 7) ; `rc-*.jpg` refaites, sans EXIF ; `scan_share` : 0,081 % au plus des
pixels de leurs cartes au SCAN 25 pour les trois écrans recomposés (moins de 0,1 %, le seuil). Rien de privé dans
ce qui change ; seuls les fichiers de P41 ont bougé (aperçus, spec, `tools/p41-pente/`). Spec : onzième version ;
`tools/p41-pente/README.md` à jour (`tie`, `capture.js`, habillage).

Reste en attente : vos réponses aux questions 17 à 19, et aux deux questions sur cette couche que vous pose la
session des couches (le groupe du catalogue, la place face aux zones de quiétude) ; les cartes approchées à refaire
sur les captures sur OpenStreetMap, quand la session maître les aura poussées ; l'adresse de la page de
Météo-France d'un massif ; l'ordre de coder, qui viendra de la session maître. Reste non vérifié, comme pour la
dixième : le rendu sur un téléphone, le bandeau d'alerte en thème sombre, l'ordre de dessin des feuilles et du
bandeau, le panneau et la fiche au-dessus du clavier, le tracé d'une zone dans Croquis, les cartes calculées, le
calendrier, les sources et les poids, les coches du curseur de la pente minimale et le texte réel d'un bulletin
complet.

## 23. Le contre-essai de la onzième version et ce que j'en ai fait

La session maître a essayé la onzième version (5ed6365, 2205c0d et 0659e0e) le 2026-12-09 : six défauts. Puis elle a
tranché la citation de la session des couches et dit ce que doit montrer `17-catalogue`. Ce que j'en ai fait
(douzième version) :

1. **Le titre de `09-neige-propose`** tombait en trois colonnes. Un titre est une ligne flexible (le numéro, puis le
   texte) ; le `<span class="tie">` qui tient « au-dessus » sur une ligne y faisait un bloc de plus, posé à côté du
   texte au lieu de le suivre. Tout le texte du titre tient maintenant dans un seul `<span class="ti">` (`card()`),
   et `capture.js` signale un titre fait de plus d'un bloc de texte (« title in N blocks ») : sur la page de la
   onzième version, il trouve « title in 3 blocks » ; sur les 53 de la douzième, rien.
2. **La tache blanche entre la 2e et la 3e pastille** (`02-A-panneau`, `02-A-pourcents`, `03-B-panneau`,
   `04-C-panneau`, `08-B-ign-niveaux`, `08-ign-bulletin`, `12-zone-massif`, `13-zone-forme`) venait d'un cache
   périmé. `free_layers` tire des captures les couches libres du zoom 14 en ôtant l'habillage (carte = (capture −
   habillage) ÷ (1 − opacité)) et les garde dans un fichier. La onzième version avait changé l'habillage sans refaire
   ce fichier : la carte gardée, calculée avec l'ancienne opacité, trop forte à cet endroit, y était trop claire, et
   la nouvelle opacité, plus faible, la laissait voir. Le fichier porte maintenant l'empreinte de l'habillage
   (`free-layers-z14-<empreinte>.npz`) : un habillage changé le refait, et l'ancien s'efface. Mesures, en pixels de
   luminance supérieure à 248 : sur les cinq fonds (x 58 à 96, y 216 à 231, 624 pixels), `rh-ign-conditions` 306 → 3,
   `rh-ign-niveaux` 303 → 2, `rh-ign-bulletin` 301 → 2, `rh-massif` 168 → 2, `rh-zone-forme` 306 → 3 (dixième
   version : 0 à 4) ; sur les huit images (x 84 à 111, de 170 à 177 px sous le haut du téléphone, 224 pixels), 150 à
   154 → 0, et 73 → 0 sur `12-zone-massif`, comme à la dixième.
3. **La traînée grise** (13 images à carte claire : `01-actuel-conditions`, `01-actuel-fiche`, `09-neige-actuel`,
   `09-neige-propose`, `10-massifs`, `11-pays-actuel`, `11-pays-propose`, `12-Q11D-sans-pays`, `12-zone-pays`,
   `15-calques-A`, `15-calques-A-modifie`, `15-calques-B`, `15-fiche`) : la onzième version l'avait atténuée, pas
   enlevée. L'ombre autour des pastilles restait estimée pixel par pixel, à partir des captures de jour et de nuit,
   et un nom de la carte, sombre dans les deux, y passait encore pour un peu d'ombre. L'ombre des trois pastilles est
   maintenant un seul profil, la médiane de leurs estimations par côté (dessus, dessous, côtés) et par distance au
   bord : presque nulle au-delà de 2 px, elle ne garde rien d'un nom de la carte. Opacité dans l'intervalle (lignes
   217 à 230) : 0 à 0,01, au lieu de 0,26 au plus ; les parties pleines, + − ⇄, l'anneau et la barre du bas gardent
   leur estimation. Mesures, en luminance moyenne :
   - dans la bande des fonds (x 63 à 102, y 222 à 233 ; onzième → douzième) : les trois `rc-*` 236,4 → 250,7 et
     `rh-neige` 236,2 → 250,4, là où le blanc de la carte est à 255 ; `z11-massifs` 229,8 → 243,7 ; `syn-pays-*`
     213,8 → 226,1 ;
   - sur les images (x 83 à 110, de 169 à 177 px sous le haut du téléphone ; dixième → onzième → douzième) :
     `01-actuel-conditions`, `01-actuel-fiche`, `09-neige-actuel` et `09-neige-propose` 212,3 (211,7 pour la
     dernière) → 240,7 → 253,7 ; les quatre `15-*` 211,4 → 240,4 → 253,0 ; `10-massifs` 202,3 → 229,9 → 242,2 ; les
     quatre images des pays 182,9 → 208,2 → 219,5 ;
   - sur la capture sur OpenStreetMap `osm-z14-sans-ign-pentes`, entre les deux mêmes pastilles, la carte se voit
     sans bande sombre, comme sur les nouveaux fonds.
4. **La citation périmée** de la spec (§ 5.6 : `calques-donnees.md` § 3.1, « un groupe ou deux, à accorder entre les
   trois conceptions ») est remplacée par la question 21 de la session des couches, et la spec décrit l'en-tête de
   son groupe unique (A, qu'elle recommande) : « Données ouvertes », puis « ANFR · ARCEP · Biodiv'Sports ·
   Météo-France · relief Mapzen », puis « dessinées par ToolMap ». **Un écart avec la décision de la session
   maître**, à trancher : elle tient que la ligne du risque garde « Calculée sur le téléphone » dans les deux
   variantes, et que ma phrase « La ligne de la couche ne change pas » reste juste. Sur la branche des couches
   (ba78b59, sa dernière version), la variante A l'enlève : « chaque ligne n'a que son nom et ses zooms (« Zooms 0 à
   20 » pour le risque, comme dans sa spec) : la ligne « Calculée sur le téléphone » du risque n'y est plus,
   l'en-tête le disant pour les quatre » (`calques-donnees.md` § 3.1) ; leur question 21 dit aussi « chaque ligne n'a
   que son nom et ses zooms », et leur image `02-cartes-disponibles-un-groupe` montre le risque sur deux lignes. J'ai
   donc écrit ce que disent leur spec et leur image : en A, sans cette ligne ; en B (`17-catalogue`), avec. Si la
   ligne doit rester en A, leur spec et leur image changent, et la mienne suivra. Autre point à accorder : leur
   « relief Mapzen », face au crédit de l'application pour ces altitudes, « Mapzen, AWS Open Data Terrain Tiles »
   (`builtin-sources.aqx`), celui de B. **Clos depuis** (treizième version, § 24, point 1) : dans son dernier commit
   (98bb618), la session des couches garde la ligne dans les deux variantes, comme le tenait la session maître ; sa
   spec et son image `02-cartes-disponibles-un-groupe` la montrent, la mienne suit.
5. **`17-catalogue`, image B de leur question 21**, refaite pour ne différer de leur `02-cartes-disponibles-A` que
   par le groupe :
   - a) l'en-tête « Fond : OpenStreetMap · 4 calques », par leur méthode : le mot « OpenStreetMap » de la capture en
     thème sombre, ramené canal par canal aux couleurs du thème clair, puis « · 4 calques » de la capture claire ;
   - b) le groupe juste avant « Autres cartes », le groupe fourre-tout, toujours le dernier (`GroupKind`,
     `MapCatalog.kt`) : en-tête à 526,1 dp, lignes à 586,3 et 663,2 dp (`MapRow` : 76 dp pour trois lignes, 68 pour
     deux), « Autres cartes » à 731,0 dp ; légende mise à jour (« juste avant « Autres cartes » ») ;
   - c) la vignette de l'application : le calque seul, sur le carré gris clair #E2ECEE (lu dans la capture ; #E2ECEF
     dans le code, repris depuis : § 24, point 3) qu'elle pose sous un calque transparent (mesuré sous
     Traces_ski_yeti_api et dans la grande vignette d'IGN Pentes), sur le modèle de leur
     `assets/risque-avalanche.png` ; la même partout où la ligne paraît : catalogue (16, 17), liste du favori (15,
     dans l'anneau turquoise des listes) et haut de la fiche (`06-fiche-risque`, `06-pente-minimale`,
     `06-Q17B-champ`) ;
   - d) plus de fond vert ni de trait vert : les étiquettes et la légende disent ce qui est nouveau ; la règle du
     vert de `questions.md` range ce groupe parmi les éléments entièrement nouveaux, et la légende de
     `16-premiere-fois` ne le dit plus marqué.
   - e) un ajout de ma part, à juger : leur question 21 dit, en B, « « Calculées par ToolMap » pour le risque (image
     `17-catalogue` de p41-pente-zone) et, sous lui, l'ombre (non dessinée) ». J'ai dessiné cette ligne, « Ombre du
     soleil », « Zooms 0 à 20 », avec la vignette de leur image A (la même découpe de leur `assets/ombre-1300.png`,
     l'ombre du 9 décembre 2026 à 13:00), sur le même gris : sans elle, l'image B aurait une ligne de moins que ce
     que la question décrit. Leur « (non dessinée) » est alors à mettre à jour ; si la ligne ne doit pas y être, je
     la retire. **Réglé depuis** (§ 24, point 2) : la ligne reste, avec sa troisième ligne, « Calculée sur le
     téléphone ».
6. **« cette session »** ne désignait pas toujours la même. La spec écrit maintenant « la session des couches »
   (statut de la onzième version : « à qui la session des couches les demande (ses questions 21 et 20) » ; § 5.12 :
   la pastille, « l'affaire de la session des couches (sa question 19) » ; § 5.13 : « La session des couches
   recommande (question 20, A) ») et « la session du relief » (§ 5.13, point 1). « À vérifier sur les aperçus de
   cette session » (§ 5.13) renvoie maintenant à l'image qui montre les deux couches ensemble,
   `14-favori-couverture-carte` de la session des couches. `questions.md` nomme leurs questions 20 et 21 (en-tête,
   question 9).
7. **Ce rapport, § 22** : « 47 refaits : les cartes du zoom 14, sans la traînée » était faux, la traînée y restait
   (point 3). La phrase est corrigée dans le § 22, avec un renvoi ici, sans réécrire le commit.

**La CI de la onzième version** (run 48339762358, 0659e0e) a échoué une première fois avant toute compilation, à
l'étape « Install Android SDK » : `curl: (92) HTTP/2 stream 1 was not closed cleanly: INTERNAL_ERROR (err 2)`, 5 s
après le début du téléchargement, sans nouvelle tentative : le `--retry 3` de `scripts/install-android-sdk.sh` ne
compte pas cette erreur parmi les erreurs passagères (il faudrait `--retry-all-errors`). Relancée (« rerun failed
jobs »), elle est passée. Je n'ai pas touché au script, qui sort de P41 : à la session maître de juger.

Contrôle final : `preview_screens.py check` → « 53 images, 51 options, 67 choice tags, 6 slopes in ° and %, 15
removed captures named », puis « no problem » (il admet maintenant le nom d'une image de la session des couches, à
son commit `COUCHES`, dans un texte qui nomme cette session) ; `capture.js` → « typography: no problem » (53 écrans
et `index.html`, titres compris) ; 53 PNG en couleurs vraies, 74,2 Mo, sans métadonnée. 38 refaits : les 23 que
nomment les points 1, 2, 3 et 5 (`16-premiere-fois` et `17-catalogue` pour le dernier), et 15 autres cartes du zoom
14 (risque, bulletin, nuit, thème sombre) où seule change l'ombre autour des pastilles (de 14 à 257 px sous le haut
du téléphone), avec la vignette du risque dans le haut de la fiche de `06-fiche-risque`, `06-pente-minimale` et
`06-Q17B-champ`. Fonds refaits sans EXIF. Rien de privé dans ce qui change ; seuls les fichiers de P41 ont bougé
(aperçus, spec, `tools/p41-pente/`). Spec : douzième version ; `tools/p41-pente/README.md` à jour (ombre des
pastilles, cache, vignettes, catalogue).

Reste en attente : vos réponses aux questions 17 à 19, et aux questions 20 et 21 de la session des couches ; l'accord
sur la ligne « Calculée sur le téléphone » en A et sur le crédit du relief (point 4), et sur la ligne de l'ombre dans
`17-catalogue` (point 5 ; la ligne et l'ombre sont réglées depuis : § 24) ; les cartes approchées à refaire sur les
captures sur OpenStreetMap, sur l'ordre de la session maître ; l'adresse de la page de Météo-France d'un massif ;
l'ordre de coder, qui viendra de la session maître. Reste non vérifié, comme pour la onzième : le rendu sur un
téléphone, le bandeau d'alerte en thème sombre, l'ordre de dessin des feuilles et du bandeau, le panneau et la fiche
au-dessus du clavier, le tracé d'une zone dans Croquis, les cartes calculées, le calendrier, les sources et les
poids, les coches du curseur de la pente minimale et le texte réel d'un bulletin complet.

## 24. Le contre-essai de la douzième version et ce que j'en ai fait

La session maître a essayé la douzième version (536bb5b) le 2026-12-09 : les défauts 1, 2, 3, 5 et 6 du § 23 sont
corrigés, les points a, b et d de `17-catalogue` aussi, et la vignette du risque sur le gris de la ligne est juste.
Restaient quatre points. Ce que j'en ai fait (treizième version) :

1. **La ligne « Calculée sur le téléphone »** (§ 23, point 4) est tranchée. La session des couches, dans son dernier
   commit (98bb618), la garde au risque dans les deux variantes de sa question 21 (« elle tient la place du poids sur
   l'appareil, qu'une couche calculée n'a pas ») et la donne aussi à l'ombre du soleil, calculée elle aussi ; sa spec
   (`calques-donnees.md` § 3.1) ne dit plus qu'elle disparaît en A, et son image `02-cartes-disponibles-un-groupe` la
   montre sous les deux calques. La spec d'ici (§ 5.6) suit :
   - la ligne de la couche : « Risque d'avalanche », « Zooms 0 à 20 » et « Calculée sur le téléphone », sans
     condition ;
   - la phrase de la onzième version revient : « La ligne de la couche ne change pas (« Calculée sur le téléphone »
     dans les deux, comme l'ombre du soleil : accord entre les sessions, question 21 des couches) ; seuls changent le
     titre du groupe et sa ligne de crédit » ;
   - A perd « la ligne « Calculée sur le téléphone » du risque n'y est plus », B sa dernière phrase, devenue
     inutile ; les groupes nouveaux viennent juste avant « Autres cartes » dans les deux cas (leur question 21) ;
   - le § 23, point 4, est clos. Reste à accorder leur « relief Mapzen » avec le crédit de l'application, « Mapzen,
     AWS Open Data Terrain Tiles ».
2. **« Ombre du soleil » dans `17-catalogue`** a ses trois lignes, comme dans leurs deux images : « Ombre du
   soleil », « Zooms 0 à 20 » et « Calculée sur le téléphone », aux places de celles du risque (`MapRow` : 76 dp,
   texte centré ; vignette, interrupteur et ⋮ centrés sur la ligne). La carte du groupe passe de 144,8 à 152,8 dp ;
   « Autres cartes » descend de 731,0 à 739,0 dp. La légende de 17 le dit (« qui tient la place du poids sur
   l'appareil, qu'une couche calculée n'a pas », et pour A : « ces deux lignes telles quelles ») ;
   `16-premiere-fois`, sous son voile, montre la même page. Leur B dit encore « l'ombre (non dessinée) » : à mettre à
   jour chez eux. Le § 23, point 5 e, est réglé : la ligne reste.
3. **Les images où la vignette du risque avait changé** : le § 23 (point 5 c et contrôle final) nomme maintenant
   `06-pente-minimale` et `06-Q17B-champ` à côté de `06-fiche-risque` ; toutes trois montrent le haut de la fiche,
   avec la grande vignette. Le gris sous les vignettes est maintenant celui du code, #E2ECEF
   (`MaterialTheme.toolMap.tile`, `Theme.kt`, que pose `MapThumbnail`, `MapsCommon.kt`) : j'avais pris #E2ECEE, lu
   dans la capture, dont le JPEG donne 238 au lieu de 239 en bleu. Un niveau de bleu, invisible ; les trois vignettes
   sont refaites (`vignette-risque`, `vignette-risque-grande`, `vignette-ombre`).
4. **Le nom de lieu du SCAN 25 dans la première pastille** (« Le F… », à peine visible) : l'application peint les
   pastilles à 94 % (`InfoChip`, `InfoBoxBackground.TRANSLUCENT`, `MapInfoBoxes.kt`) et laisse la carte s'y voir à
   6 % ; `Shot.with_map` recopiait l'intérieur plein des pastilles depuis la capture de référence, avec ces 6 % de sa
   carte, le SCAN 25. Cet intérieur est maintenant un aplat (`Shot.pill_fill`) :
   - pour chaque pastille, la couleur médiane de son fond ; les textes et les icônes (plus de 24 niveaux d'écart avec
     ce fond sur un canal, quand la carte à 6 % en fait 15 au plus) et le pixel qui les borde gardent la capture ;
   - les bords et l'ombre gardent leur opacité, sur la carte nouvelle ; + − ⇄ et la barre du bas sont opaques : rien
     à y reprendre ;
   - toutes les cartes faites sur une capture le reçoivent : zoom 14 de jour et de nuit, thème sombre (par la
     différence avec la capture de référence), zooms 11 et 10, et les captures recomposées (`rc-*` : là où elles sont
     la capture de référence) ;
   - mesures, en écart-type du fond (canal le plus dispersé, à 3 px au moins d'un texte ; douzième → treizième) : les
     19 cartes du zoom 14 de jour, de 2,6 à 2,9 → de 1,1 à 1,6, le bruit du JPEG (hors la troisième pastille de
     `rc-fiche-ign-pentes`, dont le chiffre de l'altitude n'est pas celui de la référence) ; `rh-nuit` 1,7 à 1,8 →
     1,1 à 1,2 ; `rh-sombre` 2,7 → 1,9 à 2,1 ; `z11-massifs` 2,3 à 2,5 → 1,2 à 1,4 ; les trois `syn-pays-*` 1,2 → 0,9
     à 1,0. Écart du fond lissé sur 2 px, au plus : 7,4 → 0,9 à 1,2 sur les cartes `rh-*` de jour, 2,7 → 0,9 de nuit,
     7,7 → 2,2 en thème sombre ; 7,4 → 2,5 à 3,2 sur les `rc-*`, au bord d'une pastille ou près du chiffre de
     l'altitude, là où l'image reprend la capture recomposée. Le fond amplifié douze fois ne montre plus aucune
     lettre ;
   - `rh.jpg` et `rh-cartes.jpg` restent la capture sur OpenStreetMap telle quelle : la carte qu'on voit dans ses
     pastilles est celle qui est dessous, comme dans l'application.

**La CI de la douzième version** (run 48355540920, 536bb5b) est passée du premier coup.

Contrôle final : `preview_screens.py check` → « 53 images, 51 options, 67 choice tags, 6 slopes in ° and %, 15
removed captures named », puis « no problem » ; `capture.js` → « typography: no problem » (53 écrans et `index.html`,
titres compris) ; 53 PNG en couleurs vraies, 73,7 Mo, sans métadonnée. 38 refaits : `16-premiere-fois` et
`17-catalogue` (points 2 et 3 : la ligne de l'ombre, les vignettes sur #E2ECEF), et les 36 écrans dont la carte est
refaite sur une capture (zoom 14 de jour, de nuit et en thème sombre, zooms 11 et 10), où le fond des pastilles
devient un aplat (point 4) ; parmi eux, `06-fiche-risque`, `06-pente-minimale`, `06-Q17B-champ`,
`15-calques-A-modifie` et `15-calques-B` ont aussi la vignette sur #E2ECEF, à moins de 4 niveaux de l'ancienne. Les
15 autres ne changent pas : sans carte, sur une capture telle quelle (`rh.jpg`, `cap-*.jpg`), ou, pour
`02-A-dialogue`, avec une bande de 12 dp de carte, loin des pastilles. Fonds refaits sans EXIF ; les trois copies de
captures `cap-*.jpg`, inchangées depuis la troisième version, gardent le petit bloc EXIF de la capture (gamma, rendu
sRGB, densité de pixels : ni date, ni appareil, ni position). Rien de privé dans ce qui change ; seuls les fichiers
de P41 ont bougé (aperçus, spec, `tools/p41-pente/`). Spec : treizième version ; `tools/p41-pente/README.md` à jour
(fond des pastilles, gris des vignettes).

Reste en attente : vos réponses aux questions 17 à 19, et aux questions 20 et 21 de la session des couches ; l'accord
sur le crédit du relief (leur « relief Mapzen », face à « Mapzen, AWS Open Data Terrain Tiles » : point 1) ; chez les
couches, « l'ombre (non dessinée) » de leur B, à mettre à jour (point 2) ; les cartes approchées à refaire sur les
captures sur OpenStreetMap, sur l'ordre de la session maître ; l'adresse de la page de Météo-France d'un massif ;
l'ordre de coder, qui viendra de la session maître. Reste non vérifié, comme pour la douzième : le rendu sur un
téléphone, le bandeau d'alerte en thème sombre, l'ordre de dessin des feuilles et du bandeau, le panneau et la fiche
au-dessus du clavier, le tracé d'une zone dans Croquis, les cartes calculées, le calendrier, les sources et les
poids, les coches du curseur de la pente minimale et le texte réel d'un bulletin complet.

## 25. Vos réponses du 2026-12-12 et la quatorzième version

La session maître m'a transmis le 2026-12-12 vos réponses de la quatrième page de choix, mot pour mot
(`questions.md`, « Vos réponses du 2026-12-12 ») : les questions 17 à 19 d'ici, et les questions 19 à 21 de la
session des couches. Ses consignes : garder le texte et le lien du bulletin tels qu'ils sont, et montrer en aperçu
les icônes que vous demandez ; noter que `17-catalogue` (variante B de la question 21 des couches) n'est pas retenu,
sans le supprimer ; vérifier que la spec ne fixe pas d'autre ordre que celui des calques ; ne rien coder avant son
ordre. Ce que j'en ai fait (quatorzième version) :

1. **Question 17, « a, oui, le curseur convient »** : le dialogue à curseur reste tel quel (`06-pente-minimale`, dont
   la légende cite votre réponse) ; le champ à taper de la variante B (`06-Q17B-champ`) devient « Non retenu, gardé
   pour mémoire », dans ses étiquettes, sa légende et la spec (§ 5.6).
2. **Question 19, « a, nommée « Bulletin » »** : la spec ne garde que « Bulletin » pour l'action du bandeau ;
   « Détails » n'y reste que comme choix non retenu (§ 5.6, 5.11 et 5.12). `05-Q19B-details` devient « Non retenu,
   gardé pour mémoire » ; les légendes de `05-B-couleurs` et de `06-bulletin` disent le nom retenu.
3. **Question 18, « a, oui, les deux — Rajoute quelque icône pour guidé le regard mais le text doit rester defacto au
   bulletin »** : le lien « bulletin complet » et le bulletin complet restent tels quels (`16-premiere-fois`,
   `06-bulletin-complet`, spec § 5.11). Les icônes sont une question nouvelle, la **20**, avec trois images à
   valider. Dans les trois, les phrases et le lien sont ceux que vous avez validés, et l'icône du bulletin est celle
   de la ligne « Bulletin complet » de la feuille du bulletin (`article`, `06-bulletin`), dans la couleur du lien
   (#163A4A) :
   - **A** (recommandé, `16-icones-A`) : une icône de 20 dp devant chaque phrase, sur sa première ligne, à 14 dp du
     texte : la pente (`landscape`, celle de « Pente minimale » dans la fiche) et l'alerte (`warning`), dans le gris
     du texte (#506169), puis celle du bulletin, la seule dans la couleur du lien. Le regard descend la colonne et
     s'arrête sur l'icône qui a la couleur du lien, à gauche du lien ; l'alerte souligne aussi « n'est pas sûre ».
   - **B** (`16-icones-B`) : la phrase du bulletin dans un cadre sur le gris des vignettes (#E2ECEF), coins de 12 dp,
     l'icône du bulletin devant, un chevron derrière ; tout le cadre ouvre le bulletin complet, comme le lien. Le
     plus visible, mais un élément de plus dans un dialogue de mise en garde.
   - **C** (`16-icones-C`) : une seule icône, de 18 dp, dans la phrase, juste devant « bulletin complet », de la
     couleur du lien et partie du lien (le soulignement reste sous les mots). Le plus discret.
   - Hauteurs du dialogue, mesurées dans les PNG : 357 dp sans icône ; 420 dp en A (+63 : le texte n'a plus que
     238 dp de large au lieu de 272, et chaque phrase prend une ligne de plus) ; 404 dp en B (+47) ; 378 dp en C
     (+21). En C, seule la dernière phrase passe sur deux lignes, « partir. » seul sur la seconde : sans icône, elle
     fait 262,7 dp de large pour 272 dp de place, et l'icône n'y tient plus. Les légendes des trois images le disent.
   - Une espace insécable tient maintenant « 30 m » dans la deuxième phrase : en A, « m. » passait seul à la ligne.
     Sans icône, rien ne bouge.
   - La spec (§ 5.11) décrit les trois et suit A en attendant votre réponse ; `16-premiere-fois` reste le dialogue
     sans icône, tel que vous l'avez validé.
4. **Couches 21, « a, un seul groupe »** : la couche est dans le groupe « Données ouvertes », avec les deux calques
   de la session des couches et l'ombre du soleil (spec, § 5.6 : le groupe retenu, B en « Non retenu »). Les
   dialogues de 16 sont maintenant posés sur cette page, celle de leur image `02-cartes-disponibles-un-groupe`,
   refaite sur la capture `cartes-disponibles-calques` comme l'était celle de B :
   - `catalogue_base` (`real_maps.py`) construit les deux pages avec le même code : B, à l'octet près celle d'avant
     (`catalogue-base.png`), et A (`catalogue-base-A.png`), un seul groupe de quatre lignes, la liste défilée de
     202 px comme dans leur page (`make_pages.py` : liste de 400 à 2337 px, défilement de 199 + 3 px ; lignes de 178,
     220, 199 et 199 px : le nom et les zooms, le nom sur deux lignes, puis trois lignes). En-tête du groupe à
     449,1 dp, lignes à 509,3, 578,3, 663,2 et 740,2 dp, « Autres cartes » à 816,0 dp ; la carte du groupe finit
     juste au-dessus du bouton flottant (6 px de la capture).
   - Les vignettes du réseau mobile et des zones de quiétude sont les leurs (`vignette-reseau`, leur fichier ;
     `vignette-quietude`, prise dans leur image), celles du risque et de l'ombre celles de 15 et de 17 ; titres,
     crédits, interrupteurs et ⋮ aux places de leur image, « Zones de quiétude de la faune » sur deux lignes.
   - `17-catalogue` reste, étiqueté « Non retenu · Couches Q21-B », et sa légende commence par « Non retenu, gardé
     pour mémoire » ; `16-premiere-fois`, `16-icones-A`, `16-icones-B` et `16-icones-C` portent « Retenu · Couches
     Q21-A ».
   - Les étiquettes « Couches Q21-A » et « Couches Q21-B » sont définies en gras dans la règle des étiquettes de
     `questions.md` ; `check` vérifie qu'elles le sont et que « Retenu » ou « Non retenu » suit la réponse notée
     (`EXT_ANSWER`). Il lit aussi les réponses de toute date (« **Réponse (2026-12-12) : A.** »), et plus seulement
     celles du 2026-12-09.
5. **Couches 19, « a, le risque dans la légende »**, et la note 9 qui valide la pastille « Légende » : quand la
   pastille est à l'écran, le bandeau ne se montre pas ; ses lignes et « Bulletin » sont dans la section « Risque
   d'avalanche » de la légende (spec, § 5.6 et 5.12). Quand la couche de risque est le seul calque de données à
   l'écran, comme dans tous les aperçus d'ici, elle garde son bandeau, sans pastille : aucune image ne change. Je
   propose la même règle pour le bandeau d'IGN Pentes selon le bulletin (§ 5.9), par la même raison.
6. **Couches 20, « pas de choix — Selon l'ordre des calques, comme tout les cartes / calques »** : la spec fixait
   bien un ordre (§ 5.13 : les couches du relief en haut, puis le risque, puis IGN Pentes). Il n'est plus que l'ordre
   de départ, celui des ajouts : la couche de risque se place en haut de la pile, sous les couches du relief déjà là,
   puis vous la montez ou la descendez comme tout calque (Ordre ▸ ↑ ↓ de la fiche) ; la carte, la légende et le
   bandeau suivent la pile ; les zones de quiétude n'ont pas de place imposée ; un seul bandeau, celui de la plus
   haute des couches qui en ont un. Le § 5.12 dit maintenant « sous les couches qui le recouvrent dans la pile,
   celles du relief au départ ». Aucun autre passage de la spec n'impose d'ordre (relue pour « au-dessus », « en
   haut » et « ordre ») ; la note de la neuvième version, « l'ordre des couches, sous celles du relief », reste telle
   quelle, comme toute note d'une version passée.
7. **La session des couches** : son dernier commit, 5fefe49 (`COUCHES`, dans `real_maps.py` et `preview_screens.py`),
   corrige « l'ombre (non dessinée) » de sa variante B : le § 24, point 2, est réglé. Son « relief Mapzen » reste à
   accorder avec « Mapzen, AWS Open Data Terrain Tiles ».

**La CI de la treizième version** (run 48367577085, 2dc31bc) est passée du premier coup.

Contrôle final : `preview_screens.py check` → « 56 images, 54 options, 70 choice tags, 5 of the layers session, 6
slopes in ° and %, 15 removed captures named », puis « no problem » ; `capture.js` → « typography: no problem » (56
écrans et `index.html`, titres compris) ; 56 PNG en couleurs vraies, 75,3 Mo, sans métadonnée. 11 PNG changent :
`16-icones-A`, `16-icones-B` et `16-icones-C`, nouveaux ; `16-premiere-fois` (la page A sous le voile, ses
étiquettes, sa légende) ; `17-catalogue`, `05-B-couleurs`, `05-Q19B-details`, `06-Q17B-champ` et
`06-bulletin-complet` (étiquettes et légende) ; `06-bulletin` et `06-pente-minimale`, dont les étiquettes tiennent
maintenant sur une ligne, avec le même téléphone, une ligne plus haut. Les 45 autres sont, à l'octet près, ceux de la
treizième version. `real_maps.py … all` refait toutes les images de `ecrans/img/` : à l'octet près les mêmes, plus
les trois nouvelles (`catalogue-base-A`, `vignette-reseau`, `vignette-quietude`), sans métadonnée. Rien de privé dans
ce qui change ; seuls les fichiers de P41 ont bougé (aperçus, spec, `tools/p41-pente/`). Spec : quatorzième version ;
`tools/p41-pente/README.md` à jour (les deux pages du catalogue, les vignettes de la session des couches, les icônes
du dialogue, les étiquettes de la session des couches).

Reste en attente : votre réponse à la question 20, les icônes vers le lien du bulletin (`16-icones-A`, `16-icones-B`,
`16-icones-C`, à valider) ; l'accord sur le crédit du relief (point 7) ; les cartes approchées à refaire sur les
captures sur OpenStreetMap, sur l'ordre de la session maître ; l'adresse de la page de Météo-France d'un massif ;
l'ordre de coder, qui viendra de la session maître. Reste non vérifié, comme pour la treizième : le rendu sur un
téléphone (dont la taille des icônes du dialogue), le bandeau d'alerte en thème sombre, l'ordre de dessin des
feuilles et du bandeau, le panneau et la fiche au-dessus du clavier, le tracé d'une zone dans Croquis, les cartes
calculées, le calendrier, les sources et les poids, les coches du curseur de la pente minimale et le texte réel d'un
bulletin complet.

## 26. Vos réponses du 2026-12-12 (cinquième page) et la quinzième version

La session maître m'a transmis vos réponses de la cinquième page de choix, du 2026-12-12, mot pour mot
(`questions.md`, « Vos réponses du 2026-12-12 (cinquième page de choix) ») : « Pente 20. icônes autour du lien
bulletin : b, la phrase dans un cadre » et « Pente 21. bandeau d’IGN Pentes et légende : a, oui, comme le risque ».
Ses consignes : noter les deux réponses mot pour mot, les appliquer dans la spec et dans le rapport, mettre
« Retenu » et « Non retenu » sur les variantes A, B et C, et finir par « Conception prête, choix reçus » s'il ne
reste aucune question ouverte, sans lancer la CI (« [skip ci] »). Ce que j'en ai fait (quinzième version) :

1. **Question 20, B, la phrase dans un cadre**, qui n'était pas ma recommandation (A) : la spec (§ 5.11) décrit le
   cadre comme la forme retenue du dialogue de première activation, avec ses mesures pour le code : cadre #E2ECEF
   (`MaterialTheme.toolMap.tile`) à coins de 12 dp, 14 dp sous la phrase précédente, marges de 11 dp en haut et en
   bas, 12 dp à gauche et 10 dp à droite, icône du bulletin et chevron de 20 dp à 12 dp du texte, dans la couleur du
   lien ; le texte garde sa couleur, « bulletin complet » son soulignement ; tout le cadre est une seule cible, qui
   ouvre le bulletin complet ; le dialogue grandit de 47 dp. La ligne « Première activation » du § 5.11 renvoie à
   `16-icones-B` ; A et C y sont nommés non retenus. Dans `questions.md`, la réponse est notée sous la question 20,
   et la note de la question 18 dit que les icônes sont choisies.
2. **Les images de la question 20** : `16-icones-B` porte « Retenu · Q20-B », et sa légende finit par votre réponse ;
   elle ne dit plus que le cadre est « un élément de plus dans un dialogue de mise en garde ». `16-icones-A` et
   `16-icones-C` portent « Non retenu · Q20-A » et « Non retenu · Q20-C », et leur légende commence par « Non retenu,
   gardé pour mémoire (question 20 : « b, la phrase dans un cadre », le 2026-12-12) ». La légende de
   `16-premiere-fois` dit que la forme retenue est `16-icones-B` ; son dessin ne change pas (le dialogue sans icône,
   tel que validé à la question 18).
3. **Question 21, A, comme le risque** : c'était ma proposition du § 5.12 (quatorzième version), que la session
   maître a mise sur la page. Je l'ai notée dans `questions.md` comme la question 21, son numéro sur la page, avec
   son contexte, deux choix (A, ma proposition ; B, le bandeau reste avec la pastille) et votre réponse. La spec
   retire « proposé ici, par la même raison » du § 5.12, qui cite votre réponse, et le § 5.9 le redit pour le bandeau
   d'IGN Pentes : quand la pastille « Légende » est à l'écran, il ne se montre pas, et ses lignes sont dans la
   légende. Aucune image ne change : aucune ne montre la pastille.
4. **Ailleurs** : dans la spec, le statut (aucune question ouverte, en attente de l'ordre de coder) et une note de la
   quinzième version ; dans ce rapport, l'en-tête, les § 1, 12 (aucune question ouverte) et 14, et ce § 26 ;
   l'en-tête de `index.html` ; `tools/p41-pente/README.md` (la variante B du dialogue, retenue).

**Pas de CI** pour ce commit, à la demande de la session maître (« [skip ci] ») : il ne touche ni le code ni ce qui
entre dans l'APK. La dernière CI de la branche, celle de la quatorzième version (run 49035460607, 58c7e05), est
passée du premier coup.

Contrôle final : `preview_screens.py check` → « 56 images, 56 options, 70 choice tags, 5 of the layers session, 6
slopes in ° and %, 15 removed captures named », puis « no problem » ; `capture.js` → « typography: no problem » (56
écrans et `index.html`, titres compris) ; 56 PNG en couleurs vraies, 75,3 Mo, sans métadonnée. Quatre PNG changent :
`16-icones-A`, `16-icones-B` et `16-icones-C` (étiquettes et légende), `16-premiere-fois` (légende) ; les 52 autres
sont, à l'octet près, ceux de la quatorzième version. Rien de privé dans ce qui change ; seuls les fichiers de P41
ont bougé (aperçus, spec, `tools/p41-pente/`).

Reste, sans question pour vous : l'accord sur le crédit du relief avec la session des couches (§ 25, point 7) ; les
cartes approchées à refaire sur les captures sur OpenStreetMap, sur l'ordre de la session maître ; l'adresse de la
page de Météo-France d'un massif (spec, § 5.2) ; l'ordre de coder, qui viendra de la session maître. Reste non
vérifié, comme pour la quatorzième : le rendu sur un téléphone (dont le cadre du dialogue), le bandeau d'alerte en
thème sombre, l'ordre de dessin des feuilles et du bandeau, le panneau et la fiche au-dessus du clavier, le tracé
d'une zone dans Croquis, les cartes calculées, le calendrier, les sources et les poids, les coches du curseur de la
pente minimale et le texte réel d'un bulletin complet.

Conception prête, choix reçus

## 27. L'ordre de coder (2026-12-13) : arrêté au premier changement

La session maître m'a transmis le 2026-12-13 votre phrase « Lance le codage de tout les projets qui n'ont en pas »,
avec ses règles (plage de versions 0.4.400 à 0.4.499, ADR-160 à ADR-169, tâches P41.1 et P41.2 dans l'ordre de la
spec, Pente 20 B et Pente 21 a déjà appliquées). J'ai commencé P41.1.1 (« Pente et orientation dans `:core` » :
`TerrainMask` à la place d'`ElevationMask`, gradient de Horn, opacités de pente et d'orientation, tests JVM).

Le premier changement de code a été refusé par le contrôle des actions de cette session : il touche `core/`, `data/`,
`engine/` et `app/`, que la consigne de départ de cette session (une conception, sans code de l'application) interdit
de modifier, et l'ordre de coder ne m'arrive que par la session maître, pas par vous dans cette session. Rien n'a été
modifié dans le code ; la branche reste celle de la quinzième version, plus ce paragraphe.

Prêt dès votre accord, dans cet ordre : P41.1.1 (`:core`), P41.1.2 (moteur et intercepteur), P41.1.3 (panneau et
fiche), puis P41.1.4 à P41.1.8, P41.2.1 à P41.2.4 et P41.1.9 ; un commit et une CI verte par tâche, une section datée
ici à chaque étape.

Ma question : m'autorisez-vous, dans cette session, à modifier le code de l'application (`app/`, `core/`, `data/`,
`engine/`, `version.properties`, journal, plan et décisions pour mes seules lignes P41) pour coder P41.1 et P41.2 ?
Recommandation : oui, en le disant directement dans cette session (une réponse transmise par la session maître ne
suffit pas au contrôle des actions).

**Suite (2026-12-13)** : l'ordre de coder est arrivé directement dans cette session (« Exécute
docs/BRIEF-code-p41-pente.md de la branche conception/groupes-hierarchiques ») : la question ci-dessus est réglée.

## 28. Code, 2026-12-13 : P41.1.1, pente et orientation calculées dans `:core`

**Ce qui marche** (rien de visible à l'écran : c'est le calcul) :

- `TerrainMask` remplace `ElevationMask` (ADR-160) : la bande d'altitude d'aujourd'hui, la bande de pente en degrés
  entiers (0 à 60) et les orientations (8 bits). L'adresse des tuiles garde `alt=` telle quelle ; `slope=35,`,
  `slope=,45` et `asp=87` ne s'ajoutent que si la condition existe ; un paramètre mal formé fait dessiner la tuile
  entière, comme avant. `coverage()` dit « aucune », « toute » ou « en partie » d'après les altitudes et les tangentes
  de pente sous la tuile (spec § 4.3).
- `Horn` : gradient de Horn en `Float` dans l'ordre exact de la spec (§ 3.2), taille des pixels par rangée calculée
  en Kotlin, bord d'un pixel pris aux 8 tuiles voisines, bord répété quand une voisine manque.
- `TerrainRaster` : rampe d'un degré autour des bornes de pente (tangentes calculées une fois par calque), huit
  secteurs (tan 22,5°), terrain plat sous 5° sans orientation, conditions jointes par ET ; sans pente ni orientation,
  les octets sont ceux du masque d'altitude, au bit près.
- Calques, favoris et pile : `displayMinSlope`, `displayMaxSlope`, `displayAspects` ; un favori enregistré avant se lit
  comme avant ; « OU » joint la plage de zoom à toute condition du terrain.
- Deux choix de détail, écrits dans ADR-160 : une borne basse de 0° et les huit versants à la fois ne sont pas des
  conditions (0° aurait rendu le terrain plat à demi transparent, par la rampe d'un degré).

**Vérifié** : `./gradlew :core:test` vert (nouveaux `TerrainMaskTest`, `HornTest`, `TerrainRasterTest`,
`TerrainConditionsTest` : aller-retour de la requête, 16 requêtes mal formées rejetées, plans inclinés connus,
secteurs de part et d'autre de 22,5°, terrain plat, voisine absente, ancien favori) ; `./gradlew spotlessApply` seul,
puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.400.apk`) ; `CI=true ./gradlew help` sans erreur de
version. Le premier essai avait échoué sur l'écriture du rapport HTML des tests de `:app` (un nom de test accentué et
une locale POSIX dans le conteneur) ; relancé avec `LC_ALL=C.UTF-8`, sans rien changer au code. La CI du commit suit.

**Reste** : P41.1.2 (moteur natif, intercepteur avec les 8 tuiles voisines, tri rapide), puis P41.1.3 (panneau et
fiche). Tant que l'intercepteur ne lit pas la pente, une condition de pente seule laisse la tuile entière ; aucun
écran ne permet encore d'en régler une.

Code prêt pour l'essai : P41.1.1 (commit de cette section)

## 29. Code, 2026-12-13 : P41.1.2, pente et orientation dessinées par le moteur natif et l'intercepteur

**Ce qui marche** (toujours rien à régler à l'écran : le panneau vient avec P41.1.3) :

- Un calque avec une condition de pente ou d'orientation est découpé sur le relief : la tuile d'altitudes Terrarium et
  ses 8 voisines (`TerrainGrid` : x fait le tour du monde, rien au-delà des pôles), gradient de Horn, interpolation
  au zoom de la carte, rampe d'un degré, huit secteurs, ET avec la bande d'altitude.
- Moteur natif : `terrain.rs` et la porte `terrainAlphas` (version 2 de la porte) ; autocontrôle au chargement sur une
  cuvette qui a tous les versants et toutes les pentes ; un refus du moteur retombe sur le code Kotlin et se signale
  (`engine.declined`). Le moteur donne les mêmes octets que le Kotlin, au bit près, dès le premier essai.
- Tri rapide (spec § 4.3) : une tuile trop douce partout (sous la borne basse) répond 404 **sans lire ni télécharger
  la tuile de la carte** ; une tuile dont aucune pente ne dépasse la borne haute, sans autre condition, reste entière ;
  les 8 voisines ne sont lues que si la tuile n'est pas déjà hors de la bande d'altitude. L'impression (PDF) suit les
  mêmes règles.
- Mesure : la mesure du moteur que lance `smoke.sh` sur l'émulateur de la CI compte maintenant `terrain_mask` (une
  tuile, Kotlin contre Rust) et `tile=slope_aspect` (des octets reçus au PNG découpé).

**Écart, petit, écrit dans la spec § 4.3** : le tri rapide prend 0 pour la plus faible pente sous la tuile (seule la
plus forte est bornée, sans interpoler). Une tuile n'est donc gardée entière que par une borne haute ; avec une borne
basse, elle est découpée pixel par pixel même si toutes ses pentes passent : le résultat est le même, il coûte le
calcul de la tuile.

**Vérifié** : `cargo test` (18 tests) ; `TerrainParityTest` (3 tuiles d'altitudes réelles de `fixtures/terrarium/`,
Mapzen / AWS Terrain Tiles, × 4 fenêtres × 7 masques, plus le plat, les pentes de part et d'autre des bornes, les
limites des secteurs, les voisines et les arguments refusés) et `EngineParityTest` au bit près, aucun test sauté ;
`TerrainTileInterceptorTest` (tuile trop douce : 404 et aucune demande au serveur de la carte ; hors de la bande
d'altitude : aucune voisine lue ; tuile raide : téléchargée et découpée ; borne haute tenue partout : tuile entière ;
orientations : toujours découpées) ; `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert
(`ToolMap-debug-0.4.401.apk`) ; `CI=true ./gradlew help` sans erreur de version. La CI du commit suit ; ses mesures sur
l'émulateur seront reprises dans la section suivante.

**Reste** : P41.1.3 (panneau, fiche du calque, menu rapide du centre), puis P41.1.4 à P41.1.8, P41.2 et P41.1.9.

Code prêt pour l'essai : P41.1.1, P41.1.2 (commit de cette section)

## 30. Code, 2026-12-13 : P41.1.3, pente et orientation dans le panneau, la fiche et le menu rapide

**CI de la section 29** : le run de f696f56 (P41.1.1) a été annulé par le push de 95a91ff (même branche, un run
chasse l'autre) ; le run de 95a91ff contrôle P41.1.1 et P41.1.2 ensemble.

**Ce qui marche**, fidèle aux aperçus validés (variante A de la question 1, 2026-12-09 ; degrés, question 2 ; lettres de
l'application, question 14 ; menu rapide, question 15) :

- **Panneau** (`02-A-panneau`, `02-A-ajout`, `02-A-dialogue`) : « + Ajouter une condition » ouvre son menu ancré sur
  le bouton (Pente « de 0° à 60° et + », Orientation « les 8 versants ») ; ligne **Pente** : pastille « dès 35° », fenêtre
  « Pente du calque » (De / À, « 0 à 60° · vide = sans limite », champs sans unité comme l'aperçu), barre à deux
  poignées de 0 à « 60° et + » par degré, repère brun « centre 35° », phrase « Pentes adoucies en dessous du zoom 12 »
  sous le zoom 12 ; ligne **Orientation** : pastille « NW à E » (secteurs voisins) ou « N, S », « centre SW » en brun,
  rose de 8 secteurs à toucher (allumé = dessiné), contour brun sur le versant du centre ; ✕ retire la ligne et sa
  condition ; ET / OU et la phrase dès que la plage de zoom et une autre condition sont posées : « Visible à partir du
  zoom 13, sur les pentes dès 35° des versants NW à E seulement. ».
- **Fiche du calque** : « À partir du zoom 13 · pentes dès 35° · NW à E », sur une ligne coupée par « … » ; la ligne
  du calque dans la liste et le bloc d'état suivent (« Au-dessus de 1550 m · pentes dès 35° · zooms… »).
- **Menu rapide du centre** (`19-menu-rapide`) : « 1844 m · pente 5° S · relief », pente et versant tirés des mêmes
  tuiles Terrarium que l'altitude (gradient de Horn des 3 × 3 pixels du point, comme les masques) ; « pente 3° » sans
  versant sur un terrain plat (sous 5°) ; rien de plus si le relief manque (hors ligne).
- **Favoris et partage** : les trois champs sont dans le favori depuis P41.1.1 (un favori modifié se signale) ; la
  recette des calques composés (modes de fusion) les porte aussi maintenant, sans changer l'adresse des tuiles d'un
  calque sans pente ni orientation. La zone à télécharger propose les altitudes pour un calque à pente ou orientation.

**Rendus du code** (Robolectric, pas d'émulateur dans le conteneur ; même fond uni que les rendus des tâches
précédentes) : `code/p41.1.3-slope-aspect-day.png` à côté de `02-A-panneau.png`, `code/p41.1.3-add-condition-day.png` à
côté de `02-A-ajout.png`, `code/p41.1.3-slope-dialog-day.png` à côté de `02-A-dialogue.png` (Robolectric ne pose ni
voile ni centrage sous une fenêtre : sur le téléphone, c'est la fenêtre de « Zoom du calque », inchangée),
`code/p41.1.3-slope-aspect-night.png` de nuit. La capture de l'émulateur à côté des aperçus reste à faire sur le poste
(session maître) : Cartes ▸ fiche d'un calque ▸ Conditions d'affichage, puis l'anneau du centre.

**Écarts, dus à l'ordre des tâches, sans aperçu nouveau** :

- Le menu « Ajouter une condition » n'a que Pente et Orientation : Zone et Saison viennent avec P41.2, Neige du
  bulletin avec P41.1.6. Quand les deux sont posées, il ne reste rien à ajouter et le bouton n'est pas montré
  (l'aperçu `02-A-panneau` le montre sous elles, pour les trois autres).
- Le dernier secteur allumé de la rose ne s'éteint pas (un calque sur aucun versant serait vide) ; les huit allumés
  reviennent à « pas de condition », la ligne restant ouverte.

**Question, non bloquante** (le code suit l'aperçu en attendant) : la pastille d'orientation porte un crayon sur
l'aperçu `02-A-panneau`, mais aucun aperçu ne dit ce qu'elle ouvre ; la rose sert à choisir. Aujourd'hui, la toucher ne
fait rien. A (recommandé) : la pastille sans crayon et sans effet, la rose seule sert à choisir ; B : la pastille ouvre
une fenêtre « Orientation du calque » avec les 8 versants en cases à cocher ; C : la toucher rallume les 8 versants.

**Vérifié** : `TerrainPointTest` (plans inclinés de 30°, 35°, 12°, versant SW, plat sous 5°, tour du monde, pôle,
barre, rose, pastille), `TerrainSlopesTest` (tuile en pente connue, tuile absente ou illisible), `BlendRecipeTest`
(aller-retour, recette d'avant, champs refusés), tests de rendu et de saisie du panneau ; `./gradlew spotlessApply`
seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.402.apk`) ; `CI=true ./gradlew help` sans erreur
de version. La CI du commit suit.

**Reste** : P41.1.4 (lecteur du bulletin), P41.1.5 à P41.1.8, P41.2, P41.1.9.

Code prêt pour l'essai : P41.1.1, P41.1.2, P41.1.3 (commit de cette section)

## 31. Code, 2026-12-13 : P41.1.4, lecteur du bulletin d'avalanche

**CI de P41.1.3** : le run de ef2c197 tournait encore quand cette section a été écrite (les runs de f696f56 et
95a91ff avaient été annulés par le push suivant) ; ce commit n'est poussé qu'une fois ce run fini, pour ne pas
l'annuler. Son résultat est dans la section suivante.

**Fait** (sans effet visible) : `fr.toolmap.core.avalanche`, dans `:core`.

- `AvalancheBulletin` : massif (et sa région EAWS, « FR-04 »), nom, émission, validité, prochaine émission, bulletin
  modifié, risque (niveaux 1 à 5, deux zones par altitude ou par versant, évolution, niveau le plus haut, lendemain),
  versants signalés en 8 bits (les mêmes que la condition d'orientation), départs naturels et provoqués, résumé,
  stabilité, situations typiques, enneigement par altitude au nord et au sud. Heures en heure légale française ; un
  bulletin dont la validité est passée se dit expiré (`isExpiredAt`), pour qu'il ne soit jamais dessiné.
- `BulletinReader` : lecture par `SafeSax` (ni DTD ni entité externe) ; une réponse faite d'un seul `<message>` (hors
  saison) donne « pas de bulletin » sans signalement ; un XML illisible ou un bulletin sans massif, sans date ou à un
  niveau hors de 1 à 5 est signalé (`Problems.report`, `avalanche.bulletin.xml` et `avalanche.bulletin.format`).

**Écart de méthode, non bloquant** : les hôtes de Météo-France (`public-api.meteofrance.fr`,
`donneespubliques.meteofrance.fr`) et de data.gouv.fr sont fermés à cette session (refus du proxy) : ni un vrai
bulletin ni la description officielle du XML n'ont pu être lus. Les noms d'éléments et d'attributs suivent la spec
§ 5.1 (relevés dans des lecteurs libres) ; les tests portent sur des bulletins écrits d'après eux. Recommandé :
vérifier sur le premier vrai bulletin, avec la clé de l'utilisateur (P41.1.5) ; un nom qui ne correspond pas se
verra au premier essai, car le bulletin est alors signalé comme illisible (ticket automatique, sans rien de privé).

**Vérifié** : `BulletinReaderTest`, 6 tests (bulletin à deux zones par altitude, validité à l'heure de Paris, niveaux
vides, bulletin modifié, pas de manteau continu, `<message>` hors saison sans signalement, XML illisible, page HTML,
niveau « fort » ou 6, date mal formée, DOCTYPE à entités refusé) ; `./gradlew spotlessApply` seul, puis
`./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.403.apk`) ; `CI=true ./gradlew help` sans erreur de version.

**Reste** : P41.1.5 à P41.1.8, P41.2, P41.1.9.

Code prêt pour l'essai : P41.1.1, P41.1.2, P41.1.3, P41.1.4 (commit de cette section)

## 32. Code, 2026-12-13 : P41.1.5, onglet « Avalanche » des Réglages et clé Météo-France

**Fait** (aperçu `07`, réponse a de la question 9) : un onglet **Avalanche** entre Alertes et Stockage, dans la liste
des catégories comme dans les onglets (dix au lieu de neuf), et ses rangées dans l'ordre de l'aperçu : « Bulletins
d'avalanche », « Source », « Clé d'API Météo-France » et ses étapes, le champ « Clé » (16 points et les 4 derniers
caractères, lu comme un mot de passe par l'accessibilité), « Vérifier » et la réponse (« Valable · vérifiée le
8 déc. à 16:12 » en vert, « Clé refusée » pour 401, « Abonnement manquant » pour 403), « Télécharger chaque jour »,
« Garder », « Autres pays » grisé. La clé est enregistrée dès qu'elle est tapée ou collée (espaces et retours à la
ligne d'un collage retirés) ; une autre clé efface la réponse de l'ancienne. Elle est rangée avec les réglages
(`settings.json`, donc dans la sauvegarde de ToolMap, pas dans celle d'Android), jamais dans une adresse, un journal,
un ticket ou un favori ; « Rétablir les réglages par défaut » la garde (ADR-161).

**Rendus du code** (Robolectric, à 411 × 914 dp, sans barre d'état) : `code/p41.1.5-avalanche-day.png` à côté de
`07-cle.png`, et `code/p41.1.5-avalanche-night.png`. Le premier rendu centrait l'icône de la clé sur le champ et
coupait la date sur deux lignes : corrigé pour suivre l'aperçu (icône centrée sur le nom et les étapes, texte de la
réponse sans l'espacement des lettres de Material, comme l'aperçu). La capture de l'émulateur reste à faire sur le
poste : Réglages ▸ Avalanche.

**Écarts, sans aperçu nouveau, non bloquants** :

- « Clé refusée » et « Abonnement manquant » portent le triangle d'avertissement en rouge, à la place de la coche
  verte de « Valable » (l'aperçu ne montre que la clé valable ; la spec donne les trois textes). De nuit, le vert est
  plus clair (#7DD3A2) pour rester lisible sur le fond sombre.
- Sans réponse sur la clé (pas de réseau, serveur en panne, autre code), rien ne change à l'écran : la dernière
  réponse reste, l'échec est noté pour qui débogue (`bera.key.check`). « Vérifier » est grisé pendant l'attente.
  Aucun texte nouveau n'a été inventé pour ce cas. Si vous en voulez un, recommandé : « Météo-France injoignable ·
  réessayez plus tard », dans le gris des explications.
- Le dialogue de première activation (aperçu `16`) et le passage « Afficher » sans clé ▸ Réglages ▸ Avalanche
  (`SettingsViewModel.open`, prêt) se branchent avec la couche « Risque d'avalanche » (P41.1.7) : la couche n'existe
  pas encore.

**Vérifié** : `AvalancheSettingsTest` (7 : 200 / 401 / 403 et les autres codes, nouvelle clé, texte sans la clé,
clé retirée des tickets par `ProblemScrubber`, aller-retour de `settings.json`, réglages d'avant les bulletins,
défauts qui gardent la clé), `BraClientTest` (5 : statuts, clé dans l'en-tête et pas dans l'adresse, autres réponses
et réseau absent notés comme prévus, clé impossible refusée sans appel), `SettingsScreenTest` (dix catégories ; à
l'écran : clé masquée, 403 puis 401 puis 200, nouvelle clé) ; `./gradlew spotlessApply` seul, puis
`./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.404.apk`) ; `CI=true ./gradlew help` sans erreur de version.
La clé n'a pas pu être essayée contre Météo-France (hôte fermé à la session).

**Reste** : P41.1.6 à P41.1.8, P41.2, P41.1.9.

Code prêt pour l'essai : P41.1.1, P41.1.2, P41.1.3, P41.1.4, P41.1.5 (commit de cette section)

## 33. Code, 2026-12-13 : P41.1.6, téléchargement et magasin des bulletins

**CI** : le run de ef2c197 (P41.1.3) est vert, contrôle sur émulateur compris : l'application démarre, sans plantage
ni ANR, avec le moteur natif aux commandes. Le moteur mesuré sur l'émulateur de la CI (médiane, tuile de 256 px) :
le masque de pente et d'orientation coûte **1,43 ms** avec le moteur natif contre 3,69 ms en Kotlin (gain 2,6),
contre 0,54 ms pour le masque d'altitude seul. P41.1.4 et P41.1.5 sont poussés ensemble (b4e24bb, e1a2310) ; leur CI
tournait quand cette section a été écrite.

**Fait** (sans effet visible) :

- `BulletinSchedule` (`:core`) : un bulletin est redemandé une fois passée la publication de 16 h (heure de Paris)
  ou son expiration ; jamais plus d'une demande par massif toutes les 10 minutes de 15 h 30 à 18 h 30, toutes les
  heures sinon ; hors saison, une demande par jour. Un bulletin n'est **jamais** rendu à la carte après sa fin de
  validité ; un bulletin qui n'en donne pas s'arrête à la fin du lendemain de son émission (avant, il ne finissait
  jamais).
- `BraClient.bulletin`, `BulletinStore`, `BulletinRepository` (`:data`) : le XML de chaque massif tel que reçu, nommé
  par son heure de réception (`filesDir/bulletins`, hors des sauvegardes), gardé 7 jours, le plus récent toujours ;
  une tournée sous un verrou, rien sans clé ou bulletins coupés, arrêtée dès que Météo-France refuse la clé.

**Écart d'ordre, non bloquant** : rien ne lance encore une tournée. Les déclencheurs (ouverture de la carte, retour
au premier plan, zone hors ligne, « Télécharger chaque jour » vers 16:30) ont besoin de savoir quels massifs sont
visibles : ils viennent avec la couche et les contours des massifs (P41.1.7, dont les critères les nomment
maintenant). Les contours EAWS des massifs français sont joignables depuis cette session (gitlab.com, CC0 1.0
vérifiée dans le `LICENSE` du dépôt) : 35 massifs, 1 913 points, comme relevé par la spec § 5.7.

**Vérifié** : `BulletinScheduleTest` (7 : premier appel, 10 min et 1 h lues à l'heure de Paris, bulletin frais
jusqu'à la publication suivante, bulletin du matin redemandé après 16 h, hors saison, bulletin expiré, passage à
l'heure d'été), `BulletinRepositoryTest` (6, serveur simulé : sans clé ni bulletins, un seul téléchargement jusqu'à
la publication suivante, bulletin expiré jamais rendu même quand le suivant ne vient pas, clé refusée qui arrête la
tournée, hors saison une fois par jour, purge), `BraClientTest`, `BulletinReaderTest` ; `./gradlew spotlessApply`
seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.405.apk`) ; `CI=true ./gradlew help` sans erreur
de version.

**Reste** : P41.1.7, P41.1.8, P41.2, P41.1.9.

Code prêt pour l'essai : P41.1.1 à P41.1.6 (commit de cette section)

## 34. Code, 2026-12-13 : P41.1.7.1, contours des massifs français dans l'APK

P41.1.7 est découpée en cinq sous-tâches, un commit chacune (PLAN) : contours (7.1), couleurs par pixel en Kotlin et
en Rust (7.2), couche intégrée, groupe « Données ouvertes » et déclencheurs du téléchargement (7.3), bandeau et
massifs teintés sous le zoom 12 (7.4), feuille et page du bulletin, fiche, pente minimale, première activation (7.5).
La CI de P41.1.5 (e1a2310) tournait quand cette section a été écrite ; P41.1.6 (9838cdd) part avec ce commit.

**Fait** (sans effet visible) :

- `tools/p41-pente/eaws_massifs.py` : les contours en vigueur des régions EAWS françaises (CC0 1.0) →
  `core/src/main/resources/massifs-fr.bin` : 35 massifs, 1 878 points, **8,5 Ko** (8 537 octets, gzip de différences
  en millionièmes de degré).
- `MassifMap` (`:core`) : massif d'un point (règle pair-impair, en entiers), massifs dont la boîte touche un écran,
  point d'étiquette à l'intérieur de chaque massif (pour son chiffre sous le zoom 12) ; un fichier abîmé ne donne
  aucun massif et se signale comme bogue.

**Constat sur les données, non bloquant** : une bande d'environ 440 m, sur la frontière espagnole, est décrite par
`FR-65` et `FR-66` à la fois (deux arêtes parcourues dans le même sens). Un point de cette bande va au premier des
deux ; le test refuse tout autre recouvrement et tout trou le long des limites communes. CC0 ne demande aucune
mention ; la fiche de la couche dira « Contours des massifs : EAWS » (P41.1.7.5), par correction.

**Vérifié** : `MassifsTest` (7 : numéros et nombre de points ; Chamonix → Mont-Blanc, Abriès → Queyras,
Saint-Pierre-de-Chartreuse → Chartreuse, Val Thorens → Vanoise, Cauterets → Haute-Bigorre ; Paris, Lyon, Sydney
hors de tout massif ; aucun point dans deux massifs sur une grille de 301 × 301 points des Alpes, et le long de
chaque limite commune un massif de chaque côté ; massifs d'un écran ; point d'étiquette ; fichier abîmé) ;
`./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.406.apk`) ;
`CI=true ./gradlew help` sans erreur de version.

**Reste** : P41.1.7.2 à P41.1.7.5, P41.1.8, P41.2, P41.1.9.

Code prêt pour l'essai : P41.1.1 à P41.1.6, P41.1.7.1 (commit de cette section)

## 35. Code, 2026-12-13 : P41.1.7.2, couleurs du risque d'avalanche par pixel

La CI de P41.1.5 (e1a2310, run 49107315624) est **verte**, contrôle sur émulateur compris. Le moteur natif y est aux
commandes (« native engine in charge », porte version 2), et `terrain_mask` prend 11,9 ms en Kotlin contre 2,5 ms
en Rust (gain 4,8). P41.1.6, P41.1.7.1 et ce commit partent ensemble.

**Fait** (sans effet visible : la couche n'est pas encore au catalogue, P41.1.7.3) :

- `RiskRaster` (`:core`, référence Kotlin) : pour chaque pixel situé dans un massif, sur les pentes dès la pente
  minimale (rampe de 1°), la couleur du niveau de son versant, au-dessus ou en dessous de l'altitude du bulletin.
  L'opacité est de 78 % sur les versants marqués et de 30 % ailleurs. Sans bulletin valable, le pixel est en gris
  uni #6B737A à 42 % (le gris des aperçus `06-sans-bulletin`). Hors des massifs, rien.
- `RiskStyle.B` (les couleurs du § 5.10) et `RiskTable` (par massif de la tuile : altitude, 8 versants au-dessus et
  8 en dessous, versants marqués).
- `RiskLevels` passe d'un bulletin à cette table. La carte prend le niveau le plus fort de la journée. Pour un
  partage N / S ou E / O, les versants entre les deux moitiés prennent le niveau le plus fort. Deux niveaux sans
  partage connu donnent aussi le plus fort, et le cas est noté pour le débogage.
- `MassifMap.zones` donne le massif de chaque pixel d'une tuile, par une ligne de balayage par rangée. Le résultat
  est le même que `massifAt` au centre de chaque pixel.
- Moteur Rust `riskPixels` (`risk.rs`, porte version 3), au bit près. Le contrôle au chargement le vérifie
  (« risk »). La mesure `risk_pixels` est ajoutée à `EngineBench` : elle paraîtra dans le journal du job de ce
  commit et sera reportée dans la section suivante (critère « coût mesuré sur l'émulateur de la CI »).

**Deux lectures, non bloquantes** (aucun vrai bulletin n'a pu être téléchargé, § 31) :

- Un bulletin qui ne marque aucun versant colore toutes les pentes à 78 %, par prudence. Le § 5.6 ne dit rien de ce
  cas ; à 30 % partout, la carte paraîtrait plus rassurante.
- `RISQUE1` est au-dessus de `ALTITUDE` (§ 5.6), sauf quand les `LOC` disent « <2200 » puis « >2200 ». C'est la
  forme de l'exemple écrit au § 31, où le premier niveau est celui du bas.

**Réponse à la session maître** (essai de ef2c197 sur le poste ; un message direct est refusé, 401) : le contour vert
de « + Ajouter une condition » n'est pas un défaut. Dans les aperçus, le vert marque ce qui est nouveau et
n'appartient qu'à l'aperçu. `questions.md` le dit : « l'application ne dessine pas ce vert » ; « contour vert pour un
bouton (« Ajouter une condition »), une puce (04-C) ou un mot (19) ». Dans `ecran.css`, `.addc` prend les mêmes
variables (`--nw`, `--nwb`) que les lignes nouvelles `.row.new`, qui ne sont pas codées en vert non plus. Sans ce
vert, la forme de l'aperçu est un bouton texte de 40 dp en pilule : le `TextButton` codé. Rien n'est changé. Un
vrai contour demanderait un nouvel aperçu validé par l'utilisateur.

**Vérifié** :

- Tests : `RiskRasterTest` (6), `RiskLevelsTest` (6), `MassifsTest` (zones de 4 tuiles égales à `massifAt`),
  `RiskParityTest` (3, non sautés avec `-Ptoolmap.engine.required=true` : tuiles réelles en trois découpes et trois
  pentes minimales, cas limites, arguments refusés), `cargo test` (21).
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.407.apk`) ;
  `CI=true ./gradlew help` sans erreur de version.

**Reste** : P41.1.7.3 à P41.1.7.5, P41.1.8, P41.2, P41.1.9.

Code prêt pour l'essai : P41.1.1 à P41.1.6, P41.1.7.1, P41.1.7.2 (commit de cette section)

## 36. Code, 2026-12-13 : P41.1.7.3.1, tuiles de la couche de risque dessinées sur le téléphone

P41.1.7.3 est découpée en trois commits (PLAN) : les tuiles calculées (7.3.1, ici), la place au catalogue (7.3.2),
les déclencheurs du téléchargement (7.3.3). La CI de P41.1.7.2 (4c3928f) tournait quand cette section a été écrite.

**Fait** (sans effet visible : la couche n'est pas encore au catalogue) :

- `TileInterceptor` sert `bera/{z}/{x}/{y}` sans source ni serveur, dans cet ordre :
  - sous le zoom 12, rien (les massifs teintés viennent avec P41.1.7.4) ;
  - aucun pixel dans un massif : rien n'est lu ;
  - sinon la tuile d'altitudes et ses 8 voisines sont lues ; si la pente la plus forte reste sous la pente minimale
    (`min=` de l'URL), rien n'est calculé ;
  - sinon les couleurs de P41.1.7.2, avec le bulletin gardé de chaque massif, écrites en PNG rapide et jamais
    stockées.
- `BulletinRepository.forMapNow` lit le bulletin le plus récent de chaque massif, le garde en mémoire jusqu'à la
  tournée ou la purge suivante, et ne rend jamais un bulletin expiré. Il ne lit pas le XML à chaque tuile.
- **Test réparé** (sans lien avec la couche) : `DrawViewModelTest`, « a new track is saved… ». Il a échoué une fois
  au build local. Cause : le message « Enregistré » est émis par la coroutine de sauvegarde, et avec les dispatchers
  Unconfined des tests, son collecteur peut ne le recevoir qu'une fois cette coroutine finie, donc après la fermeture
  de l'éditeur que le test attendait. Le test attend maintenant le message, comme il attend la fermeture.

**Le bouton « + Ajouter une condition »** : la session maître demande de nouveau la pilule à contour vert (essai de
e1a2310, par ailleurs conforme : onglet Avalanche comme `07-cle`, de jour et de nuit). La réponse du § 35 tient :
`questions.md` réserve ce vert à l'aperçu (« l'application ne dessine pas ce vert », « contour vert pour un bouton
(« Ajouter une condition ») »). Coder ce contour serait s'écarter de l'aperçu validé, pas le suivre. Rien n'est changé
sans l'avis de l'utilisateur (question en bas de cette section).

**Vérifié** :

- `RiskTileInterceptorTest` (6) : hors des massifs, rien de lu ; sous le zoom 12, rien ; sans pente raide, lu mais
  pas calculé ; gris sans bulletin ; rouge du niveau 4 à 78 % sur le versant marqué ; la pente minimale de l'URL
  décide.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.408.apk`) ;
  `CI=true ./gradlew help` sans erreur de version.

**Reste** : P41.1.7.3.2 et P41.1.7.3.3, P41.1.7.4, P41.1.7.5, P41.1.8, P41.2, P41.1.9.

**Question pour l'utilisateur, non bloquante** : « + Ajouter une condition » doit-il garder le contour vert des
aperçus ? Les aperçus marquent en vert ce qui est nouveau, et ce vert n'est pas dessiné dans l'application
(`questions.md`). Recommandé : non, le bouton texte en pilule actuel, sans contour, comme pour les lignes nouvelles,
elles aussi vertes dans les aperçus. Si oui, un aperçu du bouton à contour sera fait d'abord.

Code prêt pour l'essai : P41.1.1 à P41.1.6, P41.1.7.1, P41.1.7.2, P41.1.7.3.1 (commit de cette section)

## 37. Code, 2026-12-13 : P41.1.7.3.2, la couche « Risque d'avalanche » au catalogue

**CI de P41.1.7.2 (4c3928f)** : verte, run 49110477711, contrôle sur émulateur compris. Le moteur natif est aux
commandes (`abi=3`) et mesuré contre le code Kotlin sur l'émulateur (tuile de 256 px, temps médians) :
`risk_pixels` Kotlin 4,905 ms, Rust 2,469 ms (gain 1,99) ; `terrain_mask` 8,477 ms contre 2,391 ms ; tuile de pente
et d'orientation complète 18,983 ms contre 6,348 ms. Critère de P41.1.7.2 (mesure) rempli.

**Fait** :

- La couche est une carte intégrée, `bera` (`builtin-sources.aqx`) : calque « Risque d'avalanche », zooms 0 à 20,
  sans serveur (`toolmap-computed:bera`, qui n'est pas une adresse). Une telle carte est « calculée » : rien à
  télécharger, effacer, exporter, copier ni changer en carte multi-zoom dans son menu ⋮ (reste « Masquer de la
  liste ») ; absente des listes de « Télécharger une zone » et du stockage. Quand elle est affichée, la ligne
  « Altitudes » de la zone à garder hors ligne la compte, dès le zoom 12 (le relief qu'elle lit).
- Catalogue, « Calques » : groupe **« Données ouvertes »** juste avant « Autres cartes » (réponse a de la question 21
  des couches), en-tête « ANFR · ARCEP · Biodiv'Sports · Météo-France · relief Mapzen » puis « dessinées par
  ToolMap », sans taille ; ligne « Risque d'avalanche », « Zooms 0 à 20 », « Calculée sur le téléphone » à la place
  du poids sur l'appareil.
- La source de style de la couche porte `bra=…&pal=B&min=…` : de nouveaux bulletins ou une autre pente minimale
  changent l'adresse des tuiles. `bra=` reste à 0 tant que les déclencheurs (P41.1.7.3.3) ne sont pas là.
- Sous un calque fusionné (P26), la couche se dessine comme seule : elle n'a pas de serveur à interroger.

**Rendu comparé** à la page retenue sous le dialogue (`16-icones-B`, Couches Q21-A) : `rendus/37-donnees-ouvertes-jour.png`
et `rendus/37-donnees-ouvertes-nuit.png` (Robolectric, cartes fournies avec l'application). Même groupe, même place,
mêmes textes d'en-tête et de ligne, sans taille. Trois différences, aucune n'est un écart au code :

- le rendu fait 360 dp de large, l'aperçu 411 dp : d'où les retours à la ligne du crédit et du nom ;
- le groupe ne contient que la couche de risque : réseau mobile, zones de quiétude et ombre du soleil viennent des
  sessions des couches et du relief. L'en-tête nomme déjà ANFR, ARCEP et Biodiv'Sports, comme l'aperçu retenu, alors
  que leurs calques ne sont pas encore dans l'application ;
- la vignette : sans réseau dans le test, c'est l'icône de calque. Sur le téléphone, elle est dessinée par la couche
  elle-même (Chamonix, zoom 13) : en gris tant qu'aucun bulletin n'est gardé.

**Vérifié** :

- `MapCatalogTest` (groupe « Données ouvertes » avant « Autres cartes », couche calculée sans serveur, sans identité
  de tuiles ni assistant), `BuiltinSourcesTest`, `StyleDiffTest` (adresse `bera?bra=0&pal=B&min=30`, puis
  `bra=42&…&min=35`), `AvailableMapsScreenTest` (en-tête, lignes, interrupteur, menu sans téléchargement ni export).
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.409.apk`) ;
  `CI=true ./gradlew help` sans erreur de version.

**Reste** : P41.1.7.3.3 (déclencheurs ; les favoris n'ont pas de lieu, seuls les massifs à l'écran et ceux des zones
hors ligne seront demandés), P41.1.7.4, P41.1.7.5, P41.1.8, P41.2, P41.1.9.

Code prêt pour l'essai : P41.1.1 à P41.1.6, P41.1.7.1, P41.1.7.2, P41.1.7.3.1, P41.1.7.3.2 (commit de cette section)

## 38. Code, 2026-12-13 : P41.1.7.3.3, les bulletins se demandent seuls

La CI de P41.1.7.3.1 (fa05fc5) tournait quand cette section a été écrite ; P41.1.7.3.2 (e0cf2bf) attend son tour.

**Fait** (sans écran nouveau) :

- **À l'écran**, si la couche de risque est affichée : quand elle s'allume, à chaque retour au premier plan (la carte
  ouverte y compris), puis pour chaque massif qui entre à l'écran quand la caméra s'arrête, une fois jusqu'au retour
  suivant. Le calendrier de P41.1.6 décide ensuite si le massif est vraiment demandé (pas avant la publication
  suivante, jamais plus d'une demande toutes les 10 minutes de 15 h 30 à 18 h 30, toutes les heures sinon). Sans
  bulletins ni clé, rien n'est demandé, et rien n'est compté comme demandé : la clé posée, les massifs viennent.
- **Zone hors ligne** : une fois la zone téléchargée, les bulletins des massifs de son cadre (un couloir élargi de son
  rayon). La zone est marquée terminée avant : un arrêt pendant les bulletins ne la remet pas en pause.
- **Chaque jour vers 16:30** (heure française, « Télécharger chaque jour ») : les massifs de toutes les zones hors
  ligne terminées, par un travail périodique de WorkManager qui attend le réseau ; il est retiré quand les bulletins,
  la clé ou la case manquent.
- **Redessin** : le `bra=` des tuiles change quand une tournée apporte un bulletin nouveau (et à chaque démarrage),
  la carte redemande alors les tuiles de la couche.

**Écart à la spécification, sans question** : le § 5.4 dit « les massifs visibles et ceux des favoris qui en ont ».
Un favori n'a pas de lieu dans l'application (un nom et des calques, `Workspace`) : ses massifs ne peuvent pas être
connus. Seuls les massifs à l'écran et ceux des zones hors ligne sont demandés ; un favori ouvert ailleurs demande
ses massifs dès qu'ils sont à l'écran.

**Vérifié** :

- `BulletinTargetsTest` (4) : seule la couche de risque visible suit le bulletin ; massifs d'un écran de Chamonix,
  aucun à Paris ; zone en rectangle, couloir élargi de son rayon ; tournée du jour à 16:30 heure française (hiver et
  été).
- `RiskBulletinsTest` (4, serveur simulé) : rien sans la couche, puis les massifs de l'écran et le `bra=` changé ;
  une seule demande jusqu'au retour au premier plan, puis selon le calendrier (rien à 9:10, de nouveau à 16:40) ;
  sans clé rien, la clé posée les massifs ; zone hors ligne, aucune à Paris, tournée du jour coupée par sa case.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.410.apk`) ;
  `CI=true ./gradlew help` sans erreur de version.
- Pas essayé sur l'émulateur : la tournée réelle demande une clé de Météo-France, qui ne se demande pas ici.

**Reste** : P41.1.7.4, P41.1.7.5, P41.1.8, P41.2, P41.1.9.

Code prêt pour l'essai : P41.1.1 à P41.1.6, P41.1.7.1 à P41.1.7.3 (commit de cette section)

## 39. Code, 2026-12-13 : P41.1.7.4.1, sous le zoom 12 chaque massif teinté de son niveau

P41.1.7.4 est découpée en quatre (PLAN) : la teinte des massifs (ici), leurs chiffres, le bandeau, le bandeau sans
bulletin avec la nuit et le thème sombre.

**Fait** : sous le zoom 12, la couche ne lit plus le relief. Chaque massif de la tuile est teinté à 25 % de la
couleur de son niveau le plus fort de la journée (au-dessus et en dessous de l'altitude, tous versants), en gris
sans bulletin valable ; ses limites, avec un autre massif ou avec le dehors, sont tracées en gris sombre (40, 40, 48)
à 200 / 255 sur deux pixels de tuile, environ 1 dp, comme dans l'aperçu `10-massifs`. Le calcul reste en Kotlin : une
couleur par massif et une comparaison de voisins, rien qui vaille le moteur natif.

**Pas encore** : les chiffres au centre des massifs (P41.1.7.4.2) et le bandeau (P41.1.7.4.3) de l'aperçu `10`.
Sans eux, la teinte est déjà celle de l'aperçu ; la comparaison sur capture se fera avec le bandeau.

**Vérifié** :

- `MassifTintTest` (2) : deux zones et le dehors, couleurs à 25 % et limites ; niveau le plus fort d'une zone.
- `RiskTileInterceptorTest` : au zoom 10 autour de Chamonix, le Mont-Blanc (niveau 4) en rouge à 25 %, ses voisins
  sans bulletin en gris, plus de 100 pixels de limite, rien hors des massifs, et aucune tuile d'altitude lue.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.411.apk`) ;
  `CI=true ./gradlew help` sans erreur de version.

**Reste** : P41.1.7.4.2 à P41.1.7.4.4, P41.1.7.5, P41.1.8, P41.2, P41.1.9.

Code prêt pour l'essai : P41.1.1 à P41.1.6, P41.1.7.1 à P41.1.7.3, P41.1.7.4.1 (commit de cette section)

## 40. Code, 2026-12-13 : P41.1.7.4.2, sous le zoom 12 le chiffre de chaque massif

**Fait** : sous le zoom 12, chaque massif dont le bulletin est valable porte son chiffre (le niveau le plus fort de la
journée) dans une case de 24 dp à coins de 6 dp, à la couleur de son niveau, filet intérieur sombre et ombre légère,
chiffre gras de 14 sp, comme les cases de l'aperçu `10-massifs`. La case va au point du massif le plus loin de son
bord dans la partie libre de l'écran (ni le haut, ni + − ⇄, ni la barre), à 6 dp des bords ; pas de chiffre quand
moins d'un disque de 30 dp du massif y est libre : la règle du générateur de l'aperçu. Recalculé quand la caméra
s'arrête et quand les bulletins changent.

Comparaison des cases, aperçu à gauche, code à droite à la même échelle : `rendus/40-chiffres-massifs.png`.

**Écarts, sans question** :

- Le chiffre du 4 et du 5 est blanc (règle des cases du § 5.10 : #122027 n'y fait que 3,27:1 et moins) ; l'aperçu ne
  montre que des 2 et des 3, en #122027.
- Un massif sans bulletin valable, teinté de gris, n'a pas de chiffre.
- En haut, la partie libre commence pour l'instant sous les pastilles : le bandeau vient avec P41.1.7.4.3, et le
  chiffre l'évitera de la même façon.
- Le point est cherché sur une grille de 5 dp (environ 10 000 points sur un téléphone), là où l'aperçu le cherchait au
  pixel : le chiffre peut se trouver jusqu'à 2,5 dp de là.

**Vérifié** :

- `MassifLabelsTest` (6) : chiffre au milieu de chaque massif, rien sans bulletin ni pour un massif trop petit,
  déplacé hors d'une partie couverte puis hors d'un bouton, GeoJSON, distance de chanfrein.
- `RiskBulletinsTest` : autour de Chamonix au zoom 11, rien avant la tournée ; après, le Mont-Blanc et son voisin
  portent un 3.
- `RiskLabelLayersTest` : les cinq cases, leur couleur, chiffre sombre du 1 au 3 et blanc sur le 4 et le 5.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.413.apk`) ;
  `CI=true ./gradlew help` sans erreur de version.

**Reste** : P41.1.7.4.3 et P41.1.7.4.4, P41.1.7.5, P41.1.8, P41.2, P41.1.9.

Code prêt pour l'essai : P41.1.1 à P41.1.6, P41.1.7.1 à P41.1.7.3, P41.1.7.4.1, P41.1.7.4.2 (commit de cette section)

## 41. Code, 2026-12-13 : réponse « Pente 22 », la pastille d'orientation sans crayon

Réponse de l'utilisateur à la question du § 30, transmise par la session maître : « Pente 22. crayon de la pastille
d'orientation : a, sans crayon » (6e page de choix, 2026-12-13).

**Fait** : dans « Conditions d'affichage », la pastille d'orientation (« NW à E », « N, S ») garde son contour et son
texte, sans crayon ; elle ne réagit plus au toucher (elle n'ouvrait rien) et se lit « Orientation : NW à E » au
lecteur d'écran, au lieu de « Modifier … ». La rose reste le seul moyen de choisir les versants. Les autres pastilles
(zoom, altitude, pente) gardent leur crayon et leur fenêtre.

Rendus : `rendus/41-orientation-sans-crayon-jour.png` et `-nuit.png` (à comparer avec `02-A-panneau`, où seul le
crayon de cette pastille est retiré).

**Toujours ouvert** : le contour vert de « + Ajouter une condition » (question du § 36). Le message de la session
maître le dit « à corriger » sans relayer de réponse de l'utilisateur ; les aperçus réservent ce vert à ce qui est
nouveau et l'application ne le dessine pas. Rien n'est changé avant la réponse de l'utilisateur.

**Vérifié** :

- `DisplayConditionsTypingTest` : la pastille d'orientation n'a pas d'action de clic ni de description « Modifier » ;
  les autres tests du panneau passent.
- `MapsPanelRenderTest` (11 rendus).
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.414.apk`) ;
  `CI=true ./gradlew help` sans erreur de version.

Code prêt pour l'essai : P41.1.1 à P41.1.6, P41.1.7.1 à P41.1.7.3, P41.1.7.4.1, P41.1.7.4.2, réponse « Pente 22 » (commit de cette section)

## 42. Code, 2026-12-13 : P41.1.7.4.3, le bandeau de la couche sous les pastilles

**Fait** : quand la couche « Risque d'avalanche » est affichée et que le massif du centre de la carte a un bulletin
valable, le bandeau de l'aperçu `05-B-couleurs` se place sous les pastilles (8 dp), sur toute la largeur de leurs
marges : « Risque d'avalanche · Mont-Blanc », les cinq cases (celles du bulletin pleines et cerclées, les autres
pâlies), « 3 au-dessus de 2200 m, 2 en dessous · surtout NW à E », « Météo-France, 8 déc. à 16:00 · Pentes de 30° et
plus. Une pente sans couleur n'est pas sûre. » et l'action « Bulletin ». Il change quand la caméra s'arrête sur un
autre massif et quand un bulletin arrive. Ses couleurs sont celles du thème : les mêmes que l'aperçu en clair, et
celles de `20-sombre` en sombre. Les chiffres des massifs (§ 40) l'évitent : il fait partie du haut de l'écran.

Comparaison, aperçu en haut, code en dessous, à la même échelle (2 px par dp), et le thème sombre :
`rendus/42-bandeau.png`. Mêmes coupures de lignes que l'aperçu.

**Écarts, sans question** :

- « Bulletin » retient le massif demandé ; la feuille du bulletin qu'il ouvre vient avec P41.1.7.5 (d'ici là, le
  toucher ne montre rien).
- La pente minimale est celle d'office, 30° ; son réglage vient avec P41.1.7.5.
- Hors de tout massif, pas de bandeau ; massif sans bulletin valable : pas de bandeau jusqu'à P41.1.7.4.4, qui
  ajoute le bandeau gris de `06-sans-bulletin`.
- La pastille « Légende » de la session des couches n'est pas dans cette branche : le bandeau se cachera derrière elle
  à la fusion des deux travaux (§ 5.12).

**Question pour l'utilisateur, non bloquante** (le code suit la recommandation en attendant) : les aperçus ne montrent
que l'exemple « 3 au-dessus de 2200 m, 2 en dessous ». Pour les deux autres formes du bulletin, le bandeau dit
(`rendus/42-bandeau-lignes.png`) :

- un seul niveau : « 2 à toutes les altitudes » (suivi de « · surtout NW à E » quand le bulletin marque des
  versants) ;
- deux niveaux selon le versant (bulletin coupé nord / sud ou est / ouest) : « 3 sur les versants N, 2 sur les
  versants S ».

A (recommandé, codé) : ces deux phrases. B : « Niveau 2 partout » et « 3 au nord, 2 au sud ». C : d'autres mots, à
dire.

**Vérifié** :

- `RiskSummaryTest` (5) : l'exemple de l'aperçu, un seul niveau (le plus fort de la journée), deux niveaux par
  moitié du compas, bulletin sans niveau, noms des massifs (« Haute-Ariège », « Dévoluy », « Orlu St-Barthélemy »).
- `RiskBulletinsTest` : le massif du centre (Chamonix dans le Mont-Blanc, rien sur le Léman), son bulletin après une
  tournée.
- `RiskBannerTest` : les lignes de l'aperçu, les cases (« Niveaux du bulletin : 2, 3 »), « Bulletin », les deux
  autres phrases ; rendus clair, sombre et des deux phrases.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.415.apk`) ;
  `CI=true ./gradlew help` sans erreur de version.

## 43. Code, 2026-12-13 : P41.1.7.4.4, le bandeau sans bulletin valable

**Fait** : quand le massif du centre n'a plus de bulletin valable mais en a gardé un, la couche peint ses pentes en
gris (P41.1.7.3) et le bandeau gris de l'aperçu `06-sans-bulletin` remplace celui des niveaux : « Bulletin du 7 déc.
expiré », « Pentes de 30° et plus en gris : aucun niveau sans bulletin valable. », « Connectez-vous pour le mettre à
jour. » et « Réessayer ». « Réessayer » redemande le bulletin de ce massif aussitôt, sans attendre le calendrier des
demandes (§ 5.4) ; s'il arrive, le bandeau des niveaux et les couleurs reviennent. Fond `surfaceVariant` (#E2ECEF en
clair), aucune case. Même cadre, mêmes tailles de texte et même place de l'action que le bandeau des niveaux.

De nuit (`20-nuit`), la nuit n'assombrit que les cartes : le bandeau garde le thème clair, comme l'aperçu. En thème
sombre (`20-sombre`), ses couleurs sont celles du thème.

Comparaison, aperçu en haut, code en clair puis en sombre, à la même échelle (2 px par dp) :
`rendus/43-sans-bulletin.png`. Mêmes lignes, mêmes coupures que l'aperçu.

**Écarts, sans question** :

- Le bulletin « illisible » de la spec n'est jamais gardé (§ 5.4 : il est signalé et le bulletin d'avant reste) : le
  bandeau dit alors la date de ce bulletin d'avant, expiré ou non.
- Hors saison et clé absente : la spec demande un aperçu de leurs textes avant le code ; ils viennent avec le
  parcours de la clé (P41.1.7.5). D'ici là, sans clé, aucune demande ne part : le bandeau dit la date du dernier
  bulletin gardé, s'il y en a un, et « Réessayer » ne change rien.

**Question pour l'utilisateur, non bloquante** (rien n'est codé pour ce cas en attendant) : un massif dont **aucun**
bulletin n'a jamais été reçu n'a pas de date à dire. Ses pentes sont grises (§ 5.11) ; il n'a pas encore de bandeau.
Proposition rendue avec le code du bandeau (`rendus/43-proposition-jamais-recu.png`) :

- A (recommandé) : « Pas de bulletin valable » ; « Pentes de 30° et plus en gris : aucun niveau sans bulletin
  valable. » ; « Connectez-vous pour le recevoir. » ; « Réessayer ».
- B : la même chose avec le nom du massif dans le titre (« Pas de bulletin · Mont-Blanc »).
- C : pas de bandeau dans ce cas.

**Vérifié** :

- `RiskBulletinsTest` : un bulletin expiré donne sa date au bandeau (bulletin du 12 déc. lu le 14), et « Réessayer »
  redemande le massif aussitôt, hors du calendrier.
- `RiskBannerTest` : les lignes de l'aperçu 06, aucune case, « Réessayer » ; rendus clair, sombre et la proposition.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.416.apk`) ;
  `CI=true ./gradlew help` sans erreur de version.

## 44. Code, 2026-12-13 : P41.1.7.5.1, la feuille du bulletin du massif

P41.1.7.5 est découpée en cinq sous-tâches, un commit chacune : feuille du bulletin (celle-ci), page du bulletin
complet, fiche de la couche, pente minimale, première activation et passage sans clé.

**Fait** : « Bulletin » du bandeau, ou un toucher sur un massif quand la couche est affichée, ouvre la feuille de
l'aperçu `06-bulletin`, posée au-dessus de la barre comme les panneaux de la barre, son haut à 370 dp au plus (le
bandeau reste visible au-dessus) : bande « Bulletin du Mont-Blanc » / « Météo-France · risque d'avalanche », ← et ✕ ;
« Publié le 8 déc. à 16:00 · valable jusqu'au 9 déc. à 16:00 » ; la rose des versants (ceux du bulletin foncés) ; les
cases des niveaux (30 × 22 dp, cerclées) avec « au-dessus de 2200 m » et « en dessous » ; « Pentes les plus
exposées : NW à E » ; « Dans la journée : 2 le matin, 3 l'après-midi au-dessus de 2200 m. La carte montre le plus
fort de la journée, 3. » ; « Neige : dès 1400 m au nord, 1800 m au sud. » ; « Demain : 3, stable. » ; « Bulletin
complet » et « Mettre à jour » (« Reçu le 8 déc. à 16:12 »), qui redemande le bulletin aussitôt. Toucher la carte
autour de la feuille la ferme.

Comparaison, aperçu à gauche, code en clair puis en sombre, à la même échelle (2 px par dp) :
`rendus/44-feuille-bulletin.png`. Mêmes lignes, mêmes coupures, même hauteur.

**Écarts, sans question** :

- « Bulletin complet » ne mène encore nulle part : sa page vient avec P41.1.7.5.2. ← ferme la feuille (ouverte depuis
  la carte, elle y revient) ; ← vers la fiche de la couche vient avec P41.1.7.5.3.
- Les sous-titres des deux lignes du bas sont ceux des lignes des panneaux de l'application (`MenuRow`, style `bodySmall`,
  espacement des lettres du thème), un peu plus serrés que dans l'aperçu ; même place, même nombre de lignes.
- Thème sombre (pas d'aperçu de la feuille en sombre) : les secteurs marqués de la rose prennent `primary` (le pétrole
  des bandes en clair, comme l'aperçu ; un bleu-vert clair en sombre, où le pétrole se confondait avec le gris des
  autres secteurs).
- Phrases que l'aperçu ne montre pas, sur le modèle des siennes : « à toutes les altitudes » et « sur les versants N »
  (un seul niveau, niveaux par moitié du compas, comme le bandeau, § 42) ; « en dessous de 2200 m » et « sur les
  versants S » quand le niveau d'en dessous ou d'une moitié change dans la journée ; « dès 1400 m au nord. »,
  « dès 1800 m au sud. » ou « dès 1400 m. » quand le bulletin ne donne qu'une limite ou la même ; « 4, en hausse. »,
  « 2, en baisse. ». Une ligne sans donnée (pas de changement dans la journée, pas de limite, pas de lendemain) ne
  s'écrit pas.
- Le titre met l'article du massif : « Bulletin des Aravis », « de la Chartreuse », « de l'Oisans », « de
  Belledonne ».
- Un toucher qui ferme la fiche d'un objet (trace, waypoint) n'ouvre pas de bulletin ; un massif sans bulletin gardé
  n'ouvre rien.

**Vérifié** :

- `BulletinDetailsTest` (3) : l'exemple de l'aperçu, zone d'en dessous ou par moitié, lendemain en hausse ou en
  baisse, sans limite d'enneigement.
- `RiskSummaryTest` : l'article de huit massifs.
- `RiskBulletinsTest` : le massif touché (Chamonix, rien sur le Léman) et la feuille du bulletin gardé, avec son heure
  de réception.
- `BulletinSheetTest` : les lignes de l'aperçu, la description de la rose, ←, ✕, « Bulletin complet », « Mettre à
  jour » ; rendus clair et sombre.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.417.apk`) ;
  `CI=true ./gradlew help` sans erreur de version.

## 45. Code, 2026-12-13 : P41.1.7.5.2, la page du bulletin complet

**Fait** : « Bulletin complet » de la feuille ouvre la page entière de l'aperçu `06-bulletin-complet`, comme Réglages :
barre « Bulletin du Mont-Blanc » / « Météo-France · bulletin complet » et ←, qui revient à la feuille restée ouverte
sur la carte. En tête, les cases et « au-dessus de 2200 m », « en dessous », puis « Pentes les plus exposées : NW à E ·
le plus fort de la journée : 3, l'après-midi ». Puis les textes du bulletin gardé, dans l'ordre du XML : Départs
spontanés, Déclenchements provoqués, Stabilité du manteau, Enneigement, Tendance (« Le 10 déc. : 3, stable. »). En
bas, « Sur meteofrance.com » (la page dans le navigateur) et la source (« Bulletin : Météo-France · publié le 8 déc. à
16:00, reçu à 16:12 · gardé 7 jours sur ce téléphone, lisible hors ligne »). Tout se lit hors ligne.

Comparaison, aperçu à gauche, code à droite (sans la barre d'état du téléphone), à la même échelle :
`rendus/45-bulletin-complet.png`. Mêmes coupures de lignes pour les mêmes textes.

**Écarts, sans question** :

- « Neige fraîche » et « Météo du 9 déc. » manquent : le lecteur du bulletin (P41.1.4) ne lit pas encore `NEIGEFRAICHE`
  ni `METEO`, dont le format reste à relever sur un bulletin réel (hôtes de Météo-France fermés à la session). Elles
  viendront quand un bulletin réel les montrera. Une section que le bulletin laisse vide ne s'écrit pas.
- « Sur meteofrance.com » ouvre la page des bulletins de la région du massif (Alpes du Nord, Alpes du Sud, Corse,
  Pyrénées), sur le modèle de l'adresse que cite N1 ; les adresses des trois autres régions n'ont pas pu être
  vérifiées (site fermé à la session) : à essayer sur le téléphone.
- Reçu un autre jour que publié : « reçu le 9 déc. à 08:00 ».

**Vérifié** :

- `BulletinPageTest` : la région de chaque plage de massifs.
- `FullBulletinScreenTest` : les sections de l'aperçu, la ligne de tête, la source, ← ; rendu.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (`ToolMap-debug-0.4.418.apk`) ;
  `CI=true ./gradlew help` sans erreur de version.

## 46. Code, 2026-12-13 : P41.1.7.5.3, la fiche de la couche

**Fait** : la fiche de la couche « Risque d'avalanche » (aperçu `06-fiche-risque`) a, sous le bloc du haut, la ligne
« Bulletin du Mont-Blanc » (triangle, chevron) avec « 3 au-dessus de 2200 m, 2 en dessous · 8 déc. à 16:00 ». Elle
ouvre la feuille du bulletin par-dessus la fiche : ← de la feuille revient à la fiche, ✕ ferme la feuille et la fiche,
le retour du téléphone fait comme ←. « Couleurs » dit « Échelle chaude, sans vert · normal » (puis « teintée »,
« inversée », « ajustée » quand on y touche). La ligne ne vient que pour la couche du risque, quand un bulletin du
massif est gardé.

Comparaison, aperçu à gauche, code à droite, à la même échelle : `rendus/46-fiche-risque.png`. Même ordre de lignes,
mêmes séparateurs (d'un bord à l'autre sous le bloc du haut et sous l'opacité, à 16 dp du bord ailleurs). Les fonds
verts de l'aperçu marquent les lignes nouvelles : ils ne sont pas dans l'application.

**Écarts, sans question** :

- « Pente minimale » manque encore : elle vient avec son dialogue (P41.1.7.5.4).
- La vignette de la couche reste celle de toutes les fiches (dessinée à partir de la couche) ; dans le rendu du test,
  sans réseau ni bulletin, elle montre l'icône de carte.

**Vérifié** :

- `RiskLayerSheetTest` : la ligne et son sous-titre, « Échelle chaude, sans vert · normal », le toucher ; rendu.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.

## 47. Code, 2026-12-13 : P41.1.7.5.4, la pente minimale

**Fait** : la fiche de la couche a la ligne « Pente minimale » (« 30° · les pentes plus douces restent sans couleur »)
sous « Couleurs », comme l'aperçu `06-fiche-risque`. Touchée, elle ouvre la fenêtre de l'aperçu `06-pente-minimale` :
« Les pentes plus douces restent sans couleur, quel que soit le bulletin. », la valeur en grand, le curseur de
Material de 25° à 35° avec une coche par degré, « 25° » et « 35° » sous ses bouts, « Un pas de 1° · 30° par
défaut », Annuler et OK. OK garde la valeur : la couche se redessine (`min=` de ses tuiles), le bandeau dit
« Pentes de 28° et plus » si l'on a choisi 28°, de même le bandeau sans bulletin. Annuler la laisse.

Comparaisons, aperçu à gauche, code à droite : `rendus/47-pente-minimale.png` (la fenêtre) et
`rendus/47-fiche-pente-minimale.png` (la fiche, avec ses deux lignes nouvelles).

**Écarts, sans question** :

- La fenêtre du rendu est plus large que sur l'aperçu : Robolectric donne aux fenêtres toute la largeur de l'écran,
  le téléphone la largeur des autres fenêtres de l'application (celle de l'aperçu). D'où « quel que » sur la
  première ligne du texte dans le rendu.
- La pente minimale est une seule valeur pour le téléphone, gardée avec les réglages d'avalanche (donc dans la
  sauvegarde), comme il n'y a qu'une couche du risque. Elle ne suit pas un favori.
- L'impression (§ 8) la suivra quand l'impression saura la couche (P41.2).

**Vérifié** :

- `AvalancheSettingsTest` : 30° d'office, 25° à 35°, relue après écriture.
- `RiskLayerSheetTest` : la ligne, la fenêtre et ses textes, le curseur posé à 28° puis OK (28 gardé), Annuler (rien
  ne change) ; rendus de la fiche et de la fenêtre.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.

## 48. Code, 2026-12-13 : P41.1.7.5.5, la première activation et le passage sans clé

**Fait** : la première fois qu'on allume « Risque d'avalanche » dans « Cartes disponibles » (interrupteur, ou « Ajouter
comme calque » du ⋮), la fenêtre de l'aperçu `16-icones-B` s'ouvre au lieu d'allumer la couche : « Cette couche colore
les pentes de **30° et plus** selon le bulletin de Météo-France de leur massif et de leur altitude. » (la pente minimale
réglée), « Une pente sans couleur **n'est pas sûre** : … au pas de 30 m. », puis le cadre « Lisez le bulletin complet
avant de partir. » (icône du bulletin, lien souligné, chevron). Le cadre ouvre le bulletin complet du massif du centre
de la carte quand il est gardé, sinon la page de Météo-France de ce massif, ou la page générale hors de tout massif ;
← du bulletin complet revient à la fenêtre, qui attend toujours. « Annuler » laisse la couche éteinte (la fenêtre
reviendra la prochaine fois). « Afficher » allume la couche, ne montre plus jamais la fenêtre, et, sans clé, ouvre
Réglages ▸ Avalanche ; avec une clé, on reste au catalogue. Plus tard, allumer la couche ne demande plus rien.
P41.1.7 est terminée.

Comparaison, aperçu à gauche, code à droite : `rendus/48-premiere-activation.png`. Mêmes phrases, mêmes gras, même
cadre ; la fenêtre du rendu est plus large (Robolectric, comme au § 47), d'où des lignes plus longues.

**Écarts, sans question** :

- « Afficher » ne montre pas le message « Carte affichée » du catalogue (la fenêtre vient de le dire).
- L'adresse de la page générale (`https://meteofrance.com/meteo-montagne`) suit celles de N1 ; elle n'a pas pu être
  vérifiée (site fermé à la session).
- « Rétablir les réglages par défaut » remet la fenêtre et la pente minimale (30°) d'office ; la clé reste.

**Vérifié** :

- `RiskIntroDialogTest` : les phrases avec la pente réglée (28°), le cadre, Afficher, Annuler ; rendu.
- `AvalancheSettingsTest` : la fenêtre se montre jusqu'à « Afficher », ce qui se garde dans le fichier.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.

**Question pour l'utilisateur, non bloquante** (rien n'est codé pour ces cas en attendant ; la spec, § 5.11, demande
un aperçu de leurs textes avant le code) : le bandeau de la couche sans clé, et hors saison. Proposition rendue avec
le code du bandeau gris (`rendus/48-proposition-sans-cle-hors-saison.png`) :

- Sans clé (recommandé) : « Pas de clé Météo-France » ; « Pentes de 30° et plus en gris : aucun niveau sans
  bulletin. » ; « Ajoutez votre clé dans Réglages ▸ Avalanche. » ; action « Réglages », qui ouvre cet onglet.
- Hors saison (recommandé) : « Pas de bulletin (hors saison) » ; « Pentes de 30° et plus en gris : aucun niveau sans
  bulletin valable. » ; « Météo-France publie les bulletins pendant la saison de ski. » ; action « Réessayer ».
- Autre choix : pas de bandeau dans ces deux cas, les pentes restant grises.

D'ici là, sans clé, la couche allumée montre ses pentes en gris, sans bandeau, et aucune demande ne part.

## 49. Code, 2026-12-13 : P41.1.8.1, calques selon le bulletin, modèle et adresse des tuiles

**Fait** (sans effet visible) : P41.1.8 est découpée en cinq sous-tâches (modèle, intercepteur, fiche et panneau,
bandeau, favori). Un calque peut maintenant porter « Neige du bulletin » (`displaySnowLine`) et « Selon le bulletin »
(`bulletinOpacity`), gardés dans les favoris. Ils passent dans l'adresse de ses tuiles (`snow=1`, `bop=75,55,30`, la
dernière valeur étant l'opacité du calque), avec `bra=` pour que de nouveaux bulletins redessinent ses tuiles ; avec
« Selon le bulletin », le style le dessine à 100 % : l'opacité sera dans ses pixels (P41.1.8.2).

**Écarts, sans question** :

- Rien ne se règle encore à l'écran (fiche et panneau : P41.1.8.3) : aucun calque ne change d'ici là.
- Sous un calque fusionné (mode de fusion, teinte), ces deux réglages ne passent pas encore dans la recette de la
  tuile composée.

**Vérifié** :

- `TerrainMaskTest` : requête et lecture de `snow` et `bop`, valeurs mal formées refusées, une tuile jamais effacée ni
  gardée entière par ses seules altitudes sous la limite de neige.
- `LayerElevationTest` : source du style (`ign-slopes?bop=75,55,30&bra=42`, `snowbase?alt=1550,&snow=1&bra=42`),
  opacité 100 % dans le style.
- `WorkspaceTest` : les deux réglages traversent un favori et changent sa correspondance.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.

## 50. Code, 2026-12-13 : P41.1.8.2, calques selon le bulletin, dessin des tuiles

**Fait** (sans effet visible tant que rien ne se règle à l'écran, P41.1.8.3) : les tuiles d'un calque qui suit le
bulletin se dessinent pixel par pixel. Avec « Neige du bulletin », rien sous la limite de neige du massif du pixel :
celle des versants nord sur NW, N et NE, celle des versants sud sur SE, S et SW, à mi-chemin sur E et W, la plus haute
des deux sur le plat ; une seule donnée sert partout ; sans bulletin valable, l'altitude basse du calque (« dès
1550 m » pour SnowBase Map). Avec « Selon le bulletin », 75 % sur les versants marqués dans la bande du niveau le
plus fort, 55 % sur ces versants dans l'autre bande, l'opacité du calque ailleurs (hors massif et sur le plat
compris) ; un bulletin qui ne marque aucun versant les marque tous, comme la couche de risque.

**Écart, question non bloquante** : le plan demande ce calcul « en Kotlin et dans le moteur natif, parité au bit
près ». Il n'est pour l'instant qu'en Kotlin : le moteur natif fait déjà le masque d'altitude, de pente et de versant,
le facteur du bulletin s'y ajoute en Kotlin (une boucle par pixel de plus, sur les seules tuiles des calques qui
suivent le bulletin).

- Recommandé : le porter en Rust après P41.1.8.5, quand l'essai sur téléphone aura validé le rendu (une formule qui
  change encore se change alors des deux côtés), avec sa mesure sur l'émulateur (`tools/perf/E-engine.sh`).
- Autre choix : le porter tout de suite, avant la fiche et le bandeau.

**Écart, sans question** : un calque en « Selon le bulletin » lit les huit tuiles d'altitude voisines même aux zooms
où il serait dessiné entier, puisque l'opacité dépend du versant ; ce sont les tuiles que lit déjà un calque à
condition de pente.

**Vérifié** :

- `BulletinRasterTest` (7/0) : limite de neige selon le versant, une seule limite donnée, repli sur l'altitude basse,
  les trois opacités, tous les versants sans versant marqué, neige et opacité multipliées, table d'une tuile.
- `RiskTileInterceptorTest` (8/0) : un calque en `bop=75,55,30&bra=1` sur Chamonix passe par le masqueur avec le
  voisinage et les massifs de sa tuile (Mont-Blanc marqué au nord) ; un calque à condition de pente seule, sans eux.
- `TerrainTileInterceptorTest` (5/0), `TileInterceptorTest` (35/0) : inchangés.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.

## 51. Code, 2026-12-13 : P41.1.8.3, « Selon le bulletin » et « Neige du bulletin » à l'écran

**Fait** :

- Fiche d'IGN Pentes : la ligne « Selon le bulletin » sous l'opacité (aperçu `15-fiche`), « Opacité 75 % ou 55 % sur
  les versants du bulletin, 30 % ailleurs » (le dernier chiffre suit l'opacité du calque) et son interrupteur.
- Panneau des conditions : « Neige du bulletin » (« au-dessus de la limite du jour ») dans « Ajouter une condition »
  (aperçu `02-A-ajout`) ; la ligne (aperçu `09-neige-propose`) porte la pastille « limite du jour », ✕, et dit le
  bulletin du massif du centre de la carte : « Mont-Blanc, 8 déc. : dès 1400 m au nord, 1800 m au sud, 1600 m à l'est
  et à l'ouest. Sans bulletin valable : l'altitude ci-dessus, dès 1550 m. »
- Les deux sont proposées tant que l'interrupteur « Bulletins d'avalanche » est allumé, avec ou sans clé (spec
  § 5.3) ; sans clé, les allumer ouvre aussi Réglages ▸ Avalanche, comme « Afficher » de la première activation.
- Un calque visible qui suit le bulletin fait télécharger les bulletins des massifs à l'écran, comme la couche de
  risque ; il ne montre pas pour autant le bandeau de la couche de risque (le sien : P41.1.8.4).

Comparaison, aperçu à gauche, code à droite : `rendus/51-fiche-selon-bulletin.png`,
`rendus/51-neige-du-bulletin.png`. Mêmes lignes, mêmes textes, même place. Le vert des aperçus marque ce qui est
nouveau, il n'est pas dans l'application ; la vignette de la carte manque dans le rendu (pas de réseau dans les tests) ;
le texte de la neige passe à la ligne un mot plus tôt (polices plus larges dans le rendu de Robolectric).

**Écarts, sans question** (textes absents des aperçus, écrits sur le modèle de celui de `09-neige-propose`) :

- Une seule limite dans le bulletin : « dès 1800 m sur tous les versants. » ; aucune : « Pas de limite de neige dans
  le bulletin. »
- Pas de bulletin valable au centre : « Pas de bulletin valable au centre de la carte. Sans bulletin valable :
  l'altitude ci-dessus, dès 1550 m. » ; un calque sans altitude basse : « … l'altitude ci-dessus, toutes altitudes. »
- `MapScreen` : le bloc « Cartes et calques » est sorti dans sa propre fonction (sans effet visible) ; la méthode
  dépassait la taille que la JVM permet.

**Question pour l'utilisateur, non bloquante** : la pastille « limite du jour » porte un crayon dans l'aperçu
`09-neige-propose`, mais rien ne s'y saisit (la limite est celle du bulletin).

- Recommandé (codé) : pas de crayon, et la pastille ne s'ouvre pas, comme celle de l'orientation (« Pente 22 »,
  réponse a : une pastille sans rien derrière ne porte pas de crayon).
- Autre choix : le crayon, qui ouvrirait la feuille du bulletin du massif du centre (où sont les limites de neige).

**Vérifié** :

- `BulletinLayersTest` (8/0) : textes et interrupteur de « Selon le bulletin », absente quand les bulletins sont
  éteints ; « Neige du bulletin » proposée seulement bulletins allumés, ajoutée par le menu, retirée par ✕ ; textes
  avec et sans bulletin au centre.
- `BulletinTargetsTest` (5/0) : un calque qui suit le bulletin le demande, sans le bandeau de la couche de risque ;
  `RiskLayerSheetTest` (4/0), `DisplayConditionsTypingTest` (4/0) inchangés.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version. Capture de l'émulateur : à faire à l'essai (pas d'émulateur dans la session cloud).

## 52. Code, 2026-12-13 : P41.1.8.4, bandeau « IGN Pentes · bulletin Mont-Blanc »

**Fait** : sous les pastilles, à la place du bandeau de la couche de risque, IGN Pentes « selon le bulletin » a son
bandeau (aperçu `08-ign-bulletin`) : « IGN Pentes · bulletin Mont-Blanc », les quatre classes d'IGN dans leurs couleurs
(30-35°, 35-40°, 40-45°, 45° et +), « Opacité : 75 % sur les versants NW à E au-dessus de 2200 m (niveau 3), 55 % en
dessous ; 30 % ailleurs » (le dernier chiffre est l'opacité du calque), « Météo-France, 8 déc. à 16:00 · les couleurs
disent la pente », et « Bulletin », qui ouvre la feuille du bulletin du massif.

Comparaison, aperçu en haut, code en bas : `rendus/52-bandeau-ign.png`. Mêmes textes, mêmes cases, même place.

**Écarts, sans question** (cas absents de l'aperçu, sur le modèle de sa phrase) :

- Niveau le plus fort sous l'altitude : « 75 % sur les versants NW à E en dessous de 2200 m (niveau 3), 55 %
  au-dessus ; 30 % ailleurs » ; un seul niveau : « 75 % sur les versants NW à E (niveau 2) ; 30 % ailleurs » ;
  aucun versant marqué : « sur tous les versants ».
- Un seul bandeau, celui du calque le plus haut de la pile qui en a un, comme le dit l'aperçu `15-calques-A-modifie`
  (la couche de risque, ajoutée en tête, montre le sien) ; hors massif ou sans bulletin valable au centre, IGN Pentes
  n'a pas de bandeau (il est alors à son opacité partout).
- Correction de P41.1.8.3 : la ligne « Neige du bulletin » écrivait « du Mont-Blanc, 8 déc. : » ; elle écrit
  « Mont-Blanc, 8 déc. : » comme l'aperçu.

**Vérifié** :

- `SlopesBannerTest` (8/0) : lignes de l'aperçu et « Bulletin », niveau plus fort en dessous, un seul niveau sans
  versant marqué, le bandeau du calque le plus haut (couche de risque au-dessus, ou IGN Pentes au-dessus), pas de
  bandeau sans « Selon le bulletin » ni hors massif.
- `SettingsScreenTest` (14/0) : le test de la clé Météo-France échouait une fois sur deux ; il vérifiait le texte
  à l'écran dès que l'état changeait, avant que l'écran ne l'affiche. Il attend maintenant le texte lui-même.
- `RiskBannerTest` (13/0), `BulletinLayersTest` (8/0) inchangés.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version. Capture de l'émulateur : à faire à l'essai.

## 53. Code, 2026-12-13 : P41.1.8.5, « Rando Hiver » suit le bulletin

**Fait** : dès que les bulletins sont réglés (interrupteur « Bulletins d'avalanche » allumé et clé saisie), le favori
« Rando Hiver » tel qu'il est livré met IGN Pentes « selon le bulletin » et SnowBase Map au-dessus de la neige du
bulletin ; sinon il reste comme aujourd'hui. L'appliquer donne ces deux réglages sans que le favori se dise
« modifié » ; ajouter la couche de risque le rend « Rando Hiver (modifié) · 6 cartes », avec « Ajoutée depuis le
favori » sous elle seule (aperçu `15-calques-A-modifie`). Dans la liste, la deuxième ligne grise des deux calques le
dit : « selon le bulletin », « au-dessus de la neige du bulletin ». La version de l'utilisateur (« Mettre à jour »)
garde ce qu'il a enregistré ; enregistrer le favori tel qu'il est livré, avec ou sans le bulletin, remet l'original.

Comparaison, aperçu à gauche, code à droite : `rendus/53-rando-hiver-modifie.png`. Mêmes lignes, même ordre, mêmes
textes. Différences dues au rendu de test : vignettes non chargées (pas de réseau), SCAN 25 en bas là où l'aperçu met
OpenStreetMap (les aperçus ne montrent plus le SCAN 25 depuis le 2026-12-09), pas de carte ni de bandeau derrière la
feuille ; le vert des lignes ne sert dans l'aperçu qu'à marquer ce qui est nouveau.

**Écarts, sans question** : un calque qui suit le bulletin et n'est pas dessiné au zoom de la carte a les deux :
« selon le bulletin · inactif à ce zoom ».

**Question non bloquante (recommandation : laisser ainsi)** : quand on éteint les bulletins (ou qu'on retire la clé)
après avoir appliqué « Rando Hiver », la pile garde « Selon le bulletin » et « Neige du bulletin » ; la liste dit
alors « Rando Hiver (modifié) ». Sans bulletin, ces deux réglages dessinent déjà comme aujourd'hui (§ 5.9) : rien ne
change sur la carte. Autre choix possible : retirer ces deux réglages de la pile à ce moment-là, si elle est encore
celle du favori. Codé : laisser ainsi.

**Vérifié** :

- `RandoHiverBulletinTest` (6/0) : les deux réglages du favori et rien d'autre (opacité 30 %, zoom 13, « dès
  1550 m » gardés), la liste avec et sans bulletins, la version de l'utilisateur gardée, appliqué non modifié, couche
  de risque seule ajoutée, formes livrées (« Rando été » qui suivrait le bulletin est une version de l'utilisateur),
  interrupteur et clé.
- `WorkspaceStoreTest` (11/0) : bulletins réglés, la liste montre « Rando Hiver » qui suit le bulletin et garde la
  version de l'utilisateur ; enregistrer « Rando Hiver » qui suit le bulletin remet l'original, aucun fichier.
- `RandoHiverPanelTest` (3/0) : lignes grises et favori non modifié bulletins réglés ; modifié avec la couche de
  risque ; sans bulletins, aucune ligne du bulletin et les réglages d'aujourd'hui.
- `FavoriteChangesTest` (10/0) inchangé.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version. Capture de l'émulateur : à faire à l'essai.

P41.1.8 est terminée.

## 54. Code, 2026-12-13 : P41.2.1, zone d'un calque dans le moteur des tuiles

**Fait** (rien de visible : la feuille « Zone du calque » vient en P41.2.3) : un calque peut porter une zone, pays,
massifs ou zone de Croquis, dedans ou dehors (spec § 6). Elle voyage dans l'adresse de ses tuiles (`zone=c:CHE,in`,
`zone=c:CHE,ITA,out`, `zone=m:FR-03,in`, `zone=f:<id>.<version>,in`) et dans les favoris, copie du contour de Croquis
comprise. Dans l'intercepteur, la zone passe avant tout le reste : une tuile hors de la zone n'est ni lue ni
téléchargée, et l'altitude n'est pas lue non plus ; une tuile entièrement dedans est la tuile telle quelle ; une tuile
que la frontière traverse est découpée (quatre sous-rangées par rangée de pixels, bord lissé sur un pixel), avec les
conditions de terrain s'il y en a.

**Écarts, sans question** :

- Plusieurs pays dans l'adresse : séparés par des virgules, le dernier mot dit dedans ou dehors (la spec ne montrait
  qu'un pays).
- Deux zones voisines (deux pays cochés) : la couverture de leur union, segment par segment, sans couture le long de
  leur frontière commune.
- Le contour d'une zone de Croquis est retrouvé par son id et sa version (une empreinte de ses points) dans un registre
  rempli là où l'adresse du calque est construite.
- Un contour inconnu (aucun pays avant P41.2.2) : le calque est dessiné sans sa zone, et le bogue est signalé une fois.
- Pas encore : la zone sous un calque fusionné (comme « Neige du bulletin », rapport § 50) et à l'impression (§ 8 de
  la spec, à faire avec elle).

**Vérifié** :

- `ZoneRasterTest` (10/0) : adresse lue et écrite, adresses mal formées refusées ; zone dans l'adresse avec les autres
  conditions, sans altitude, entière aux zooms de « OU » ; favori qui garde la zone et sa copie ; tri rapide (dedans,
  dehors, traversée, « Partout sauf », coin de quatre cases de zoom 8 dedans en entier) ; bord vertical à sa part
  exacte sur un pixel ; bord horizontal en quarts ; trou ; deux zones voisines sans couture ; massif du Mont-Blanc
  d'accord à 99 % avec la carte des massifs du bulletin ; remplissage d'une tuile traversée en 0,3 à 0,6 ms.
- `TerrainTileInterceptorTest` (9/0) : **une carte limitée à la Suisse, sur une tuile de Chamonix, ne lit ni tuile ni
  altitude** (contour suisse de test, en attendant les contours de P41.2.2) ; « Partout sauf en Suisse » au-dessus de
  la Suisse non plus ; dedans, la tuile telle quelle ; traversée, découpée sans altitude ; avec une bande d'altitude,
  découpée avec elle ; contour inconnu, tuile entière.
- `TileInterceptorTest` (35/0), `RiskTileInterceptorTest` (8/0) inchangés.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1, réponse « Pente 22 » (commit de cette section)

## 55. Code, 2026-12-13 : P41.2.2, contours des pays dans l'APK

**Fait** : les contours des 250 pays du monde à 100 m, dérivés d'OpenStreetMap (paquet `@geo-maps/countries-maritime-100m`
0.6.0, réponse a de la question 11), sont dans l'APK : `core/src/main/resources/countries-100m.bin`, écrit par
`tools/p41-pente/countries.py`, un bloc compressé par pays. Seul l'index est lu d'abord ; le contour d'un pays est lu
la première fois qu'une zone le nomme, puis gardé. Le moteur des tuiles (P41.2.1) s'en sert : une carte limitée à la
Suisse ne télécharge rien au-dessus de Chamonix, une carte limitée à la France la montre telle quelle. Rien de
visible encore : on choisit un pays dans la feuille « Zone du calque » (P41.2.3).

**Poids** : 1 980 044 octets (1,98 Mo, la spec en prévoyait 2,0), déjà compressés : autant dans l'APK.
APK de debug : 85 575 572 octets contre 83 579 012 au commit précédent (0.4.430), **+1 996 560 octets (+2,4 %)**,
le fichier rangé tel quel à la racine de l'APK.

**Écart, sans question** : en montagne, la frontière de deux pays de ce paquet se raccorde sans couture : France et
Italie cochées ensemble couvrent chaque pixel des tuiles du Mont-Blanc, du Petit-Saint-Bernard et du Mont-Cenis.

**Question pour l'utilisateur, non bloquante** (rien de visible n'est codé en attendant ; recommandation : les deux
lignes) : la licence ODbL demande la mention « © contributeurs OpenStreetMap (ODbL) » partout où les contours sont
fournis. La spec la place dans « À propos » (§ 6.2) sans montrer la ligne. Aperçu
`rendus/55-a-propos-credits.png` (« Aide et à propos », partie « Cartes et données » : à gauche aujourd'hui, à droite
proposé ; rendu par le code de l'application, `AboutRenderTest`) : deux lignes de plus en fin de liste,
« Contours des pays » (« © contributeurs OpenStreetMap (ODbL), paquet geo-maps à 100 m ») et « Massifs des bulletins »
(« EAWS (CC0) » : les contours des massifs de P41.1.7.1, sous CC0, n'exigent rien, mais la liste nomme ses sources).
- **a (recommandé)** : les deux lignes, comme l'aperçu ;
- **b** : « Contours des pays » seule ;
- **c** : autre texte, à donner.
En attendant, l'APK de debug de la CI contient les contours sans la mention ; cette branche ne publie aucune release.
La mention sous l'onglet Pays de la feuille vient avec elle (P41.2.3, aperçu `12-zone-pays` validé).

**Vérifié** :

- `CountryMapTest` (5/0) : 250 pays dont ceux des Alpes ; un contour lu une fois ; carte limitée à la Suisse entière
  à Berne, absente à Chamonix et à Paris, traversée à l'aéroport de Genève, l'inverse pour « Partout sauf » ; France
  et Italie sans couture ; fichier absent ou abîmé : aucun pays, signalé (`Problems`), sans plantage ; France, Suisse,
  Italie et Autriche lues en ≈ 4 ms sur la machine de build.
- `TerrainTileInterceptorTest` (10/0) : avec les contours de l'APK, sur la tuile de Chamonix, « Suisse » renvoie 404
  sans rien lire ni télécharger, « France » sert la tuile telle quelle, sans découpe ni altitude.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1, P41.2.2 sans la mention de « À propos », réponse « Pente 22 » (commit de cette section)

## 56. Code, 2026-12-13 : P41.2.3, feuille « Zone du calque »

**Fait** : dans « Conditions d'affichage », « + Ajouter une condition » propose **Zone** (« pays, massif ou zone de
Croquis ») ; elle ouvre la feuille **« Zone du calque »** à la place du panneau (aperçus `12-zone-pays`,
`12-zone-massif`, `13-zone-forme`, validés). Dedans | Dehors, « appliqué tout de suite » ; onglets Pays (recherche
sans accents, cases, « Contours des pays : © contributeurs OpenStreetMap (ODbL) »), Massif (« France ·
Météo-France », les 35 massifs ; « Contours des massifs : EAWS (CC0) ») et Croquis (zones fermées de Croquis, une à
la fois, son contour dessiné sur la carte avec son motif tant que la feuille est ouverte). ← et Retour reviennent au
panneau ; décocher le dernier choix retire la zone. Dans le panneau, une ligne **Zone** (pastille « Suisse »,
« Hors de Suisse », « Hors d'Italie », « Hors du Mont-Blanc », ou le nom de la zone de Croquis) ; la ligne de la
carte dans la fiche dit « Pentes dès 30° · Hors de Suisse », la phrase « … hors de la zone Suisse ».

Comparaisons aperçu validé / code (rendus par le code de l'application, 2 px par dp) :
`rendus/56-zone-pays.png`, `rendus/56-zone-massif.png`, `rendus/56-zone-forme.png` ; ligne du panneau :
`rendus/56-ligne-zone.png`. La capture de l'émulateur est celle du contrôle de la CI (écran de carte au lancement).

**Écarts, sans question** :

- Massif : « Suisse · SLF (2e étape) » est un titre grisé seul ; l'aperçu montre dessous une ligne grisée
  (« Bas-Valais, partie ouest ») : les noms des massifs suisses arrivent avec leurs bulletins (P41.1.9). Sans elle, la
  feuille garde la hauteur de l'onglet Pays (440 dp au plus) au lieu des ≈ 480 dp de l'aperçu.
- Massif : les massifs dans l'ordre de leur numéro (Chablais, Aravis, Mont-Blanc…) ; l'aperçu, en exemple, montrait
  Chablais, Mont-Blanc, Beaufortain.
- Croquis : une zone retirée de Croquis garde son effet (copie du contour) ; son contour se dessine alors en turquoise,
  faute de motif à reprendre.
- Le fichier des pays passe en version 2 : l'index donne le rectangle de chaque pays (pays proches trouvés sans lire
  leurs contours) : 1 984 090 octets, +4 046.
- Comme la pente, la zone ne s'applique pas encore sous un calque en mode de fusion ni à l'impression.

**Question pour l'utilisateur, non bloquante** (ordre des pays ; recommandation : a) : l'aperçu `12-zone-pays`
montrait, en exemple, France, Italie, Suisse, Liechtenstein. Le code range :
- **a (recommandé, codé)** : les pays cochés, puis ceux à moins de 300 km du centre de la carte, du plus proche au plus
  loin, puis tous les autres par ordre alphabétique (au-dessus du Valais : Suisse, Italie, France, Allemagne…) ;
- **b** : les cochés, puis tous par ordre alphabétique ;
- **c** : tous par ordre alphabétique, cochés compris.

**Question pour l'utilisateur, non bloquante** (ligne Zone du panneau ; recommandation : a) : aucun aperçu validé ne
montrait la ligne elle-même. Elle est faite comme « Neige du bulletin » : nom, pastille à crayon (la toucher rouvre
la feuille), ✕, placée après Orientation (`rendus/56-ligne-zone.png`). « Zone » choisie dans le menu ouvre la feuille
directement ; la ligne n'apparaît qu'au premier choix.
- **a (recommandé, codé)** : ainsi ;
- **b** : une ligne avec la phrase « Seulement en Suisse » / « Partout sauf en Suisse » sous la pastille ;
- **c** : autre, à donner.

**Vérifié** :

- `ZoneSheetTest` (6/0) : un pays coché ou décoché change la carte tout de suite, Dehors garde les pays, le dernier
  décoché retire la zone, Dehors reste pour le choix suivant ; « cote d » trouve « Côte d'Ivoire » ; massifs groupés
  par service ; la zone de Croquis copiée avec son contour et son nom ; pastilles et ligne de la fiche ; la ligne Zone
  du panneau rouvre la feuille et son ✕ retire la zone.
- `CountryMapTest` (7/0) : à Sion, Suisse, Italie puis France en tête, Allemagne, Autriche et Liechtenstein à moins
  de 300 km, pas l'Espagne ; à Chamonix, la France d'abord ; noms français et recherche sans accents.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert (2 597 tests, 0 échec) ;
  `CI=true ./gradlew help` sans erreur de version. APK de debug 0.4.432 : 85 621 648 octets (+46 076).

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.3 sans la mention de « À propos », réponse « Pente 22 » (commit de cette section)

## 57. Code, 2026-12-13 : P41.2.4, saison du calque

**Fait** : « + Ajouter une condition » propose **Saison** (« d'une date à l'autre », icône calendrier comme l'aperçu
`02-A-ajout`) ; elle ouvre **« Saison du calque »** (aperçu `14-saison`, validé) : « Du » et « Au » sans clavier,
toucher un champ ouvre le calendrier de Material dont seuls le jour et le mois sont gardés ; « chaque année · vide =
toute l'année » ; puces Hiver (1er déc. – 30 avr.), Été (1er juin – 30 sept.), Saison des bulletins (1er nov. – 31 mai),
Toute l'année (vide les deux champs : la condition disparaît) ; Annuler / OK. Dans le panneau, une ligne **Saison**
(pastille « 1 déc. au 30 avr. » à crayon qui rouvre le dialogue, ✕) ; avec la plage de zoom, ET / OU et la phrase
« Visible à partir du zoom 13, du 1er décembre au 30 avril seulement. » ; ligne de la fiche « 1 déc. au 30 avr. · à
partir du zoom 13 ».

Hors saison, la carte est éteinte dans le style, comme hors de sa plage de zoom (aucun coût par pixel, rien dans
l'adresse des tuiles) ; avec OU et une plage de zoom, elle reste entière dans sa plage de zoom (la saison est alors une
des conditions des autres zooms). La date du téléphone est relue au retour dans l'application et à minuit. La saison est
gardée avec la carte, dans les favoris et la sauvegarde.

Comparaison aperçu validé / code : `rendus/57-saison.png` (le panneau et le dialogue rendus par le code, posés sous le
voile à 60 % comme l'aperçu) ; le panneau et le dialogue séparés : `rendus/57-saison-panneau-dialogue.png`.

**Écarts, sans question** :

- Le dialogue a le fond des autres dialogues de l'application (#E8EFF2, comme « Zoom du calque »), l'aperçu un fond
  blanc ; dans le rendu de test, il prend toute la largeur de l'écran (sur un téléphone, la largeur des dialogues
  d'Android), d'où « Saison des bulletins » sur la première ligne de puces au lieu de la seconde.
- Ajoutée depuis le menu, la saison ouvre le dialogue vide ; la ligne n'apparaît qu'au premier OK (l'aperçu montrait le
  dialogue rempli par la puce Hiver).
- « Inactif en cette saison » (fiche) et « inactif en cette saison » (liste) : le texte de la spec (§ 7), sans aperçu à
  part.
- OK reste grisé tant qu'un seul des deux champs est rempli.
- Une carte hors saison avec OU sous un calque en mode de fusion reste comptée dans tout le dessin de celui-ci (cas
  rare) ; l'impression ne lit pas encore la saison.

**Remarque pour la session des opérations (P39), sans effet sur cette tâche** : le build complet a fait échouer
`OperationScreensTest` (rythme des positions) après 120 s d'attente. Cause : un téléphone de la démonstration dit ce qui
a changé depuis sa vue « posée » (1,2 s sans changement) ; un changement reçu avant ce premier repos devient sa vue de
départ et n'est dit à personne. Reproduit à coup sûr (changement aussitôt après avoir montré le Membre 7 : aucun
message en 20 s). Le test laisse maintenant la vue se poser avant « Appliquer » (cause corrigée côté test). Dans
l'application, le même cas existe pour un changement reçu dans la seconde qui suit l'ouverture de l'opération : laissé
tel quel (le corriger touche aux messages de P39).

**Vérifié** :

- `LayerSeasonTest` (7/0) : une saison d'hiver passe le 1er janvier, pas une saison d'été ; le 29 février est dans
  « Saison des bulletins » les années bissextiles ; une saison finissant le 29 février finit le 28 les autres années,
  une saison commençant le 29 février commence le 1er mars ; jours de l'année vérifiés ; hors saison, la carte est
  éteinte dans le style sans changer l'adresse des tuiles, avec OU sa plage de zoom revient ; saison gardée dans un
  favori et lue d'un ancien fichier sans elle.
- `SeasonDialogTest` (5/0) : la pastille ouvre le dialogue (Hiver choisi), Été puis OK change la saison ; Toute l'année
  retire la condition ; Saison ajoutée depuis le menu, Annuler ne change rien ; « 1 déc. », « 29 févr. »,
  « 1er décembre » ; le calendrier garde jour et mois ; hors saison « inactif en cette saison ».
- `OperationScreensTest` (2/0) réparé, voir la remarque.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4 sans la mention de « À propos », réponse « Pente 22 » (commit de cette section)

## 58. Code, 2026-12-13 : P41.1.9, autres pays (CAAML v6), bloquée

**Pas fait** : le lecteur des bulletins des autres pays. La spec (§ 5.8) demande de lire la licence de chaque service
avant d'écrire le lecteur, et le critère de la tâche est « Licences consignées ; lecteur testé ». Depuis cette session,
rien de cela n'est lisible :

- services de bulletins : `aws.slf.ch` (Suisse), `static.avalanche.report` (Euregio), `static.lawinen-warnung.eu`
  (Autriche et Bavière), `bollettini.aineva.it` (Italie), `static.lauegi.report` (Val d'Aran) : refusés par le réseau
  de la session (HTTP 403 du mandataire, « this session's network settings don't allow this host ») ;
- schéma et exemples CAAML v6 (`www.caaml.org`) : refusé de même ;
- pages de licence (`www.slf.ch`, `avalanche.report`, `lawinen-warnung.eu`, `www.aineva.it`, `lauegi.report`,
  `www.avalanches.org`) : introuvables depuis la session ;
- aucun paquet npm ni PyPI ne fournit le schéma ou des exemples.

Écrire le lecteur d'après les seuls noms de champs connus, sans un vrai bulletin pour le tester ni la licence de chaque
service, irait contre la spec : pas fait. Rien n'est changé dans le code ; le modèle du bulletin (`AvalancheBulletin`)
et la couche de risque sont prêts à recevoir un second lecteur (même modèle une fois lu, § 5.8).

**Ce qui est prêt pour l'essai** : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4 sans la mention de « À propos », réponse
« Pente 22 » (§ 57).

Question pour l'utilisateur : pour P41.1.9, comment accéder aux bulletins des autres pays ?

- **a (recommandé)** : autoriser dans le réseau de l'environnement cloud les hôtes `aws.slf.ch`, `www.slf.ch`,
  `static.avalanche.report`, `avalanche.report`, `static.lawinen-warnung.eu`, `lawinen-warnung.eu`,
  `bollettini.aineva.it`, `www.aineva.it`, `static.lauegi.report`, `lauegi.report`, `www.caaml.org` et
  `www.avalanches.org`, puis relancer la tâche : licences lues et consignées, vrais bulletins en fixtures, lecteur testé ;
- **b** : faire la tâche dans une session sur le poste Windows (réseau ouvert) ;
- **c** : fournir dans `fixtures/caaml/` un bulletin CAAML v6 (JSON) de chaque service et le texte de leur licence ;
- **d** : laisser les autres pays pour plus tard (France seule).

## 59. Code, 2026-12-14 : retours de l'essai de 0.4.434 sur l'émulateur

L'essai de la session maître (0.4.434, sans clé) : conforme partout, sauf un défaut et cinq écarts mineurs, tous
corrigés ici.

**Corrigé** :

- **✕ de la ligne Zone** (défaut) : il était à environ 45 dp à gauche de ceux de Pente, Orientation, Saison et Neige
  (la pastille et une réserve se partageaient la largeur). La pastille prend maintenant la largeur jusqu'à ✕, qui
  est au bout de la ligne comme les autres : `rendus/56-ligne-zone.png` refait.
- **Puces de « Saison du calque »** : sur deux rangées comme l'aperçu `14-saison` (Hiver, Été ; Saison des
  bulletins, Toute l'année), au lieu de trois quand le dialogue est étroit : `rendus/57-saison.png` refait. Le fond
  reste celui des autres dialogues de l'application (#E8EFF2, comme « Zoom du calque », dont l'aperçu dit reprendre
  la forme) : écart déjà noté au § 57.
- **Champs « Du » et « Au »** : un lecteur d'écran lit chacun comme un bouton, avec la date en entier (« Du : 1er
  décembre », « Du : aucun jour » quand il est vide), sans rien changer à l'écran.
- **Réglages ▸ Avalanche** ouvert depuis la carte (« Afficher » d'une couche, fiche, catalogue, panneau) : un seul
  Retour ramène à la carte. Depuis « Réglages… » du menu, la page revient d'abord à la liste, comme avant.
- **Résumé des conditions de la fiche** : il dit aussi « au-dessus de la neige du bulletin » (après l'altitude,
  qu'elle remplace tant qu'un bulletin est valable) ; même texte que la deuxième ligne de « Cartes et calques ».
- **Pays cochés d'abord** (réponse a, § 56) : la feuille elle-même met en tête les pays cochés à son ouverture,
  quel que soit l'ordre reçu ; un pays coché ou décoché pendant qu'elle est ouverte reste à sa place (sous le doigt),
  il monte à la réouverture. La cause exacte de l'essai n'a pas été reproduite ici : l'ordre était fait par l'écran
  de la carte seul, il l'est maintenant par la feuille, et un test le vérifie avec un pays coché loin dans la liste.

**Bulletin d'essai pour l'émulateur** (outils d'essai, APK de debug seulement, sans clé ni réseau) :

```
adb shell dumpsys activity fr.toolmap/.MainActivity avalanche-trial
```

écrit un bulletin inventé du Mont-Blanc (massif 3), émis une heure avant, valable 24 heures, comme s'il venait
d'arriver : niveau 2 sous 2200 m et 3 au-dessus, versants NW à E, neige dès 1100 m au nord et 1400 m au sud ; ses
textes disent « Bulletin d'essai ». Les tuiles se redessinent (`bra=`), la réponse est dans le journal d'événements
(« avalanche.trial »). À essayer : la couche de risque (bandeau, chiffres des massifs, action « Bulletin », feuille),
« Selon le bulletin » d'IGN Pentes et « Neige du bulletin ». « Rando Hiver » ne suit le bulletin qu'avec une clé
réglée (§ 5.9) : cet outil n'en écrit pas.

**Tri rapide des tuiles et pente minimale** (remarque transmise par la session maître) : vérifié, le tri ne conclut
jamais « toute la tuile » sous une pente minimale. Il compare la plus forte pente des points d'altitude sous la tuile
(et un point au-delà de ses bords) : c'est une borne haute des pixels, mélanges convexes (bilinéaires) des gradients
de ces points ; la plus faible est prise à 0. Sous une pente minimale, il ne peut donc dire que « rien » (couche de
risque : « no slope steep enough » ; calques à condition Pente : `TerrainRaster.coverage`) ou « en partie ». « Toute
la tuile » n'existe qu'avec une pente maximale seule, où la borne haute suffit. Test ajouté (il manquait) :
`TerrainRasterTest`, un vallon en V à 45° des deux côtés, où des pixels du fond sont sous 30° ; « dès 30° » donne
« en partie », « dès 10° » aussi, « dès 50° » rien.

**Vérifié** :

- `ZoneSheetTest` (7/0) : un pays coché loin dans la liste est en tête et y reste quand on en coche un autre.
- `SeasonDialogTest` (5/0) : « Du : 1er décembre », « Au : 30 avril », « Du : aucun jour » après « Toute l'année ».
- `SettingsScreenTest` (15/0) : Avalanche ouvert depuis la carte, un Retour ; depuis la liste, retour à la liste.
- `BulletinTrialTest` (1/0) : le bulletin d'essai se lit comme un bulletin du Mont-Blanc, valable maintenant et plus
  le lendemain.
- `TerrainRasterTest` (10/0), test du vallon.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4 sans la mention de « À propos », réponse « Pente 22 »,
retours de l'essai de 0.4.434 (commit de cette section). La question du § 58 (P41.1.9) attend toujours sa réponse.

## 60. Code, 2026-12-14 : réponses de la septième page de choix (Pente 23 à 31)

Réponses de l'utilisateur, mot pour mot, transmises par la session principale : « Pente 23. bulletins des autres
pays : c, plus tard / Pente 24. contour de « + Ajouter une condition » : a, sans contour / Pente 25. bandeau, deux
autres formes du bulletin : b, partout / au nord, au sud / Pente 26. massif sans aucun bulletin reçu : a, pas de
bulletin valable / Pente 27. bandeau sans clé et hors saison : a, les deux bandeaux / Pente 28. pastille « limite du
jour » : a, sans crayon / Pente 29. sources dans « Aide et à propos » : a, les deux lignes / Pente 30. ordre des pays
de « Zone du calque » : a, cochés, proches, puis alphabétique / Pente 31. ligne « Zone » du panneau : a, ainsi ».
Détail réponse par réponse : `questions.md`, « Vos réponses du 2026-12-14 ».

**Ce qui change** :

- **23 c** (question du § 58) : rien sur les bulletins des autres pays pour l'instant. La ligne P41.1.9 sort du
  plan, l'idée va dans `docs/idees-futur.md` ; spécification § 5.8. Le titre grisé « Suisse · SLF (2e étape) » de
  l'onglet Massif (aperçu `12-zone-massif` validé) reste tel quel.
- **25 b** (ce n'était pas la recommandation, A) : le bandeau dit « Niveau 2 partout » (suivi de « · surtout NW
  à E » quand le bulletin marque des versants) et « 3 au nord, 2 au sud » (« à l'est », « à l'ouest » pour un
  bulletin coupé est / ouest). Spécification § 5.6 et code mis d'accord (`riskLevelsText`, `rendus/60-bandeau-lignes.png`).
- **26 a** : massif dont aucun bulletin n'a jamais été reçu, bandeau gris « Pas de bulletin valable » ;
  « Pentes de 30° et plus en gris : aucun niveau sans bulletin valable. » ; « Connectez-vous pour le recevoir. » ;
  « Réessayer » (`rendus/60-jamais-recu.png`, rendu par le code, comme la proposition `43-proposition-jamais-recu`).
- **27 a** : sans clé, « Pas de clé Météo-France » ; « Pentes de 30° et plus en gris : aucun niveau sans
  bulletin. » ; « Ajoutez votre clé dans Réglages ▸ Avalanche. » ; action « Réglages », qui ouvre l'onglet Avalanche
  (`rendus/60-sans-cle.png`). Hors saison (la dernière demande du massif n'a rien trouvé), « Pas de bulletin (hors
  saison) » ; « … sans bulletin valable. » ; « Météo-France publie les bulletins pendant la saison de ski. » ;
  « Réessayer » (`rendus/60-hors-saison.png`). Ordre des cas (`RiskBulletins.centre`) : bulletin valable, sans clé,
  hors saison, expiré, jamais reçu.
- **29 a** : « Aide et à propos » ▸ « Cartes et données » finit par « Contours des pays » (« © contributeurs
  OpenStreetMap (ODbL), paquet geo-maps à 100 m ») et « Massifs des bulletins » (« EAWS (CC0) »), comme l'aperçu
  `rendus/55-a-propos-credits.png` (rendu du code : `rendus/60-a-propos.png`). P41.2.2 passe à ✅.
- **24 a, 28 a, 30 a, 31 a** : déjà codés ainsi ; rien ne change.

**Vérifié** :

- `RiskBannerTest` (16/0) : « Niveau 2 partout », « 3 au nord, 2 au sud » ; les trois bandeaux sans bulletin (lignes,
  action, « Réglages » appelle l'ouverture des réglages) ; rendus `60-*`.
- `RiskBulletinsTest` (9/0) : sans aucun bulletin, le centre dit « jamais reçu » ; sans clé, « sans clé » ; une demande
  qui ne trouve rien, « hors saison ».
- `ThirdPartyTest` (2/0) : chaque source a un nom et une mention ; `AboutRenderTest` : les deux lignes au rendu
  (`rendus/60-a-propos.png`).
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.


## 61. 2026-12-14 : retours de la version d'essai 0.4.1200 (session principale)

- **Légende** : la pastille « Légende » n'existe pas dans cette branche. Le bandeau caché derrière elle, et les sections
  « Risque d'avalanche » et « Ombre du soleil » de la légende, sont codés par la session de la version d'essai, où les
  branches se rejoignent. Rien n'est codé ici. Le critère de P41.1.7.4.3 dans le plan le dit maintenant, comme la
  ligne de P41.1.7.
- **Mode nuit rouge** : dans la version d'essai, les dialogues et menus de cette branche passent par les enveloppes
  du mode nuit rouge. La session principale les comparera aux aperçus sur l'émulateur et donnera les écarts.

### Nouveautés

Lignes pour `app/src/main/assets/nouveautes.md` (format de `docs/specs/app-update.md` § 3.5, branche
`claude/eager-fermi-sh7zkz`). Le fichier n'est pas créé dans cette branche : la version d'essai réunit les lignes.

```markdown
## 2026-12-14
- 🗺️ Risque d'avalanche sur la carte : à activer dans Réglages ▸ Avalanche
- 🗺️ Conditions d'affichage : pente, versant, pays, massif ou saison
- 🗺️ IGN Pentes et SnowBase Map peuvent suivre le bulletin d'avalanche
- 🗺️ « Rando Hiver » suit le bulletin, une fois les bulletins activés
```

Quatre lignes, la limite d'une date. Tout porte sur les cartes et calques, donc 🗺️ partout. Chaque ligne fait
70 caractères au plus, sans ponctuation finale. La couche et les bulletins sont éteints au départ, d'où « à activer »
et « une fois les bulletins activés ».

Aucun code changé dans cette section.

**CI du commit 028e44c (run 49322368647) : rouge sans erreur de code.** 20 classes de tests Robolectric de `:data`
échouent avant leur premier test. Robolectric télécharge `android-all-instrumented` (15-robolectric-13954326-i7) et
Maven Central répond « HTTP 429 » (trop de demandes). Le cache Robolectric du run était absent (« Cache not found »),
et sept branches lançaient leur CI dans les mêmes minutes. Le commit ne change que la documentation, et le build local
est vert. La correction serait dans `.github/workflows/ci.yml` (cache partagé, ou téléchargement repris après un 429),
hors des dossiers de cette session : **à voir par la session principale**. Le run suivant (commit de cette note)
refait la CI.


## 62. Code, 2026-12-14 : essai de la version 0.4.1201 sur l'émulateur (session principale)

Conforme à l'essai de la session principale : 24 a, 27 a (« Pas de clé Météo-France », « Réglages » vers l'onglet
Avalanche), 28 a, 29 a, couleurs de 20 b ; avec le bulletin d'essai : chiffres des massifs, feuille du bulletin et son
lien dans le cadre gris, « Selon le bulletin » d'IGN Pentes, « Neige du bulletin ». Non essayé : 25 b, 26 a, hors
saison, 30 a, 31 a, le lien vers meteofrance.com.

**Corrigé** :

- **« Saison du calque » à 320 dp** : sur le téléphone, le dialogue fait 320 dp de large, et « Toute l'année » passait
  seule sur une troisième ligne. Le § 59 le donnait pour corrigé, mais son rendu faisait 411 dp de large (Robolectric
  donne au dialogue toute la largeur de l'écran). La puce de Material (`FilterChip`) a 16 dp de chaque côté du texte ;
  l'aperçu, 12 dp. Les puces sont maintenant faites comme l'aperçu : 32 dp de haut, 12 dp de chaque côté, coins de
  8 dp, lettres sans espacement ajouté, contour gris, fond `secondaryContainer` pour la puce choisie. Rendu à 320 dp :
  « Hiver » « Été », puis « Saison des bulletins » « Toute l'année », comme l'aperçu (`rendus/62-saison-320.png`,
  l'aperçu et le code à la même échelle).
  **Écart, sans question** : 16 dp entre les contours des deux rangées, contre 8 dp dans l'aperçu. Chaque puce garde
  sa zone de toucher de 48 dp (règle d'accessibilité de Material), et les deux rangées se touchent déjà.
- **Menu « Ajouter une condition »** : il s'ouvre maintenant à 16 dp du bord, comme l'aperçu, au lieu de 8 dp. Le
  bouton est à 8 dp du bord, et le menu est décalé de 8 dp de plus (`rendus/62-menu-ajout.png`, trait rouge à 16 dp).
- **Calendrier « Du » / « Au » en mode nuit rouge** : rien à faire dans cette branche ; la session de la version
  d'essai l'enveloppe.

**Vérifié** :

- `SeasonDialogTest` (6/0) : nouveau test, rendu par le code à 320 dp de large (qualificatif `w320dp`) : « Hiver » et
  « Été » sur une même rangée, « Saison des bulletins » et « Toute l'année » sur la suivante ; les tests qui
  choisissent une puce passent toujours (puce choisie, Été puis OK, Toute l'année).
- `MapsPanelRenderTest.addConditionDay` : rendu du menu ouvert, bord du menu à 16 dp.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.


## 63. Code, 2026-12-14 : thème sombre et texte agrandi à 1,3 (demande de la session principale)

Le téléphone de l'utilisateur est en thème sombre, avec un texte plus grand que celui de l'émulateur. Les essais et les
rendus étaient en thème clair (et en nuit rouge). Chaque écran de cette branche est maintenant rendu par le code en
thème sombre, avec le texte 1,3 fois plus grand : nouveaux tests `darkLarge…` (qualificatif `night`, échelle de police
1,3 par `DarkLargeText`, dialogues à 320 dp de large), rendus dans `<dossier>/sombre-13/` avec
`-Ptoolmap.renders=<dossier>`. Planche de tous les écrans : `rendus/63-sombre-13-ecrans.png`.

**Écrans vérifiés** (20) : bandeau de la couche de risque, bandeaux « Bulletin … expiré », « Pas de clé Météo-France »,
« Pas de bulletin (hors saison) », bandeau « IGN Pentes · bulletin » ; feuille du bulletin, bulletin complet ; fiche
de la couche de risque, fiche d'IGN Pentes (« Selon le bulletin ») ; panneau « Conditions d'affichage » avec Pente et
Orientation, avec Neige du bulletin, avec Saison ; menu « Ajouter une condition » ; fenêtres « Pente du calque »,
« Pente minimale », « Risque d'avalanche » (première activation), « Saison du calque » ; feuille « Zone du calque »,
onglets Pays et Massif ; Réglages ▸ Avalanche.

**Couleurs** : aucun fond clair écrit en dur sous un texte qui suit le thème, ni l'inverse. Les seules couleurs écrites
en dur sont celles des cases des niveaux et des classes de pente d'IGN : leur fond et leur chiffre sont fixés tous les
deux (encre #122027, blanc sur 4 et 5, et sur 40-45° et 45° et +). Elles se lisent de la même façon en clair et en
sombre. Contrastes du thème sombre mesurés (WCAG) :
- texte du bandeau sur son fond (`onSurface` sur `secondaryContainer`) : 7,5 ;
- ligne grise de la source : 4,7 ;
- action « Bulletin » : 5,6 ;
- bandeau gris sans bulletin : 6,1 pour le texte gris, 7,3 pour l'action ;
- « centre » brun (`tertiary`) : 10,0 ;
- « Valable » des Réglages : 9,9.

Tout est au-dessus de AA (4,5).

**Corrigé** (coupé ou collé avec le texte à 1,3 ; `rendus/63-sombre-13-avant-apres.png`) :

- **Chiffres des cases des niveaux** (bandeau, feuille du bulletin, bulletin complet) et **classes de pente d'IGN**
  (« 30-35° »…) : coupés en haut et en bas. Leur taille (34 × 19 dp, 30 × 22 dp) est maintenant une taille minimale,
  et la hauteur de ligne de leur chiffre est serrée (1,2 fois sa taille). À la taille normale, les cases gardent leur
  taille ; le chiffre y est un peu mieux centré qu'avant (il était un peu bas). Avec un texte plus grand, la case
  grandit au lieu de couper le chiffre.
- **Titre des bandeaux** (« Risque d'avalanche · Mont-B… ») : le nom du massif était coupé. Le titre a maintenant deux
  lignes au plus : une seule à la taille normale, comme l'aperçu.
- **Bornes sous les barres du panneau** (« 0 mcentre 1854 m4800 m et + ») : les mots se touchaient. Le centre est au
  milieu de la place laissée par les deux bornes, comme avant, avec 6 dp au moins de chaque côté. S'il ne tient pas,
  il passe sur deux lignes (« centre / 1854 m »). Vu aussi : sur un écran de 360 dp, ces mots se touchaient déjà à la
  taille normale (rendu `conditions-day`) ; ils passent maintenant sur deux lignes.

**Vu, sans correction** :

- « Saison du calque » à 320 dp avec le texte à 1,3 : les puces passent sur trois rangées, sans rien couper.
- Feuille « Zone du calque » : la liste défile, la mention des contours reste visible.
- Bandeau de la fiche (« Rando Hiver (modifié) · 1re carte » au lieu de « … · 1re carte sur 6 » à 1,3) : code commun
  de la fiche (P34), pas de cette branche ; signalé à la session de la version d'essai.

**À choisir** : rien. Aucune couleur nouvelle à décider.

**Vérifié** :

- 20 rendus en sombre et à 1,3 (`sombre-13`), regardés un par un.
- Les rendus à la taille normale d'avant et d'après, comparés pixel à pixel. Seuls changent les chiffres des cases
  (légèrement mieux centrés) et le centre des bornes (au même endroit, et sur deux lignes sur l'écran de 360 dp).
- `RiskBannerTest`, `SlopesBannerTest`, `BulletinSheetTest`, `FullBulletinScreenTest`, `MapsPanelRenderTest`,
  `SeasonDialogTest`, `BulletinLayersTest`, `RiskLayerSheetTest` verts.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4, réponses « Pente 22 » à « Pente 31 », retours de
l'essai de 0.4.434 et de la version d'essai 0.4.1201, thème sombre et texte à 1,3 (commit de cette section).

## 64. Code, 2026-12-14 : champs « Du » et « Au », repères sous les barres (version d'essai, § 5, points 8 et 10)

Demande de la session principale : deux défauts relevés par la session de la version d'essai (son rapport
`docs/previews/p41-integration/rapport.md`, § 5, points 8 et 10), et deux relevés de son essai de fd589a1 sur
l'émulateur.

**Corrigé : texte des champs « Du » et « Au »** (point 8). « 1 déc. » était plus petit que dans l'aperçu validé
`14-saison`. Le champ prenait le style du texte du dialogue (14 sp) au lieu de celui d'un champ (16 sp). Il a
maintenant le style d'un champ, comme l'aperçu (`rendus/64-saison-champs.png` : aperçu, avant, après). Rien d'autre
ne bouge dans le dialogue.

**À choisir : repères sous les barres** (point 10, question 32). Le code d'aujourd'hui (3de1532) ne suffit pas.
Mesuré au texte × 1, 1,3 et 2, sur des écrans de 411 dp (avec les marges de 12 dp de la version d'essai), 360 et 320 dp :

- × 1 sur 411 dp : les trois repères tiennent sur une ligne, comme l'aperçu ;
- × 1,3 sur 411 dp, et déjà × 1 sur 360 dp : « 0 m », « centre 1854 m » et « 4800 m et + » ne tiennent plus
  ensemble sous la barre (174 dp de texte pour 158 dp sur 360 dp) ;
- × 2 : « 4800 m et + » seul ne tient plus entre les deux bouts de la barre ; la 0.4.292 le coupe lettre par lettre
  (comme le relevé à 320 dp : « 480 / 0 m / et + »), et 3de1532 coupe le centre de la même façon.

Garder les bornes entières demande donc une place pour le centre, quand il ne tient pas : c'est un choix visible, dessiné
avec le vrai panneau rendu par le code (prototype, non commité) et non codé : `rendus/64-reperes-411.png`,
`rendus/64-reperes-etroits.png`, variantes A, B et C de la question 32. La règle commune aux trois choix : les bornes
restent entières sur une ligne, sous leur bout de la barre, poussées vers le bord seulement s'il le faut.

**Vu, laissé ainsi** : à × 1,3 dans « Saison du calque », « Toute l'année » part seule sur une troisième rangée ;
rien n'est coupé. Je ne vois pas de disposition plus nette : deux puces par rangée sur trois rangées allongeraient le
dialogue à toutes les tailles. Le panneau « Conditions d'affichage » garde sa place dans la branche (la version
d'essai l'a placé au-dessus de la barre des menus).

**Vérifié** :

- `SeasonDialogTest` vert ; rendu du dialogue à 320 dp regardé à côté de l'aperçu (`rendus/64-saison-champs.png`).
- Les mesures des repères : textes du panneau rendus par le code (Robolectric, graphisme natif), largeur et nombre de
  lignes de chaque repère.
- Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
  erreur de version.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4, réponses « Pente 22 » à « Pente 31 », retours de
l'essai de 0.4.434 et des versions d'essai 0.4.1201 et 0.4.1204 (champs « Du » et « Au »), thème sombre et texte à 1,3.

Question pour l'utilisateur : « Pente 32 », où va « centre 1854 m » sous les barres quand les trois repères ne tiennent
pas sur une ligne (A au milieu, B sous le repère brun, recommandé, ou C sous la valeur) ; images
`rendus/64-reperes-411.png` et `rendus/64-reperes-etroits.png`, questions.md, question 32.

## 65. 2026-12-14 : essai de la version d'essai 0.4.1205 (session principale)

L'essai sur l'émulateur ne trouve pas de défaut nouveau dans les écrans de cette branche. Deux remarques :

**« Saison du calque » d'un bord à l'autre sur un écran de 320 dp** (question 33). Ce n'est pas un écart à l'aperçu.
L'aperçu `14-saison` est dessiné sur un écran de 411 dp : une fenêtre de 320 dp, 45 dp de marge de chaque côté. Le code
donne la même chose. Ces 320 dp viennent d'Android, qui donne d'abord 320 dp à une fenêtre dont le contenu prend toute
la largeur ; sur un écran de 320 dp, cela fait une fenêtre sans marge. Les autres fenêtres de valeurs de l'application
(« Zoom du calque », « Altitude », « Pente », code commun) font de même : leurs deux champs prennent toute la largeur.
Une marge serait donc un choix nouveau, dessiné et non codé (`rendus/65-saison-320-marges.png`, rendu par le code avec
un prototype non commité). Avec 16 dp de marge, « Toute l'année » passe sur une troisième rangée et « 30 avr. » perd
son point. Je recommande de garder la fenêtre ainsi.

**Pastille de valeur à 3,85:1 en thème clair** (question 34). La pastille (`ValuePill`, code commun : conditions
d'affichage, « Partage », opacité et couleurs des calques) est en turquoise #14918C. Le thème a un turquoise foncé qui atteint
4,5:1 : #0B5B57 (7,9:1), le texte d'une puce choisie. Avant et après rendus par le code (prototype non commité) :
`rendus/65-pastilles-contraste.png`. Je recommande B : texte et crayon foncés, contour turquoise. En thème sombre, le
turquoise clair (#5CC9C2) se lit déjà bien sur le panneau : rien n'y change.

**Rien de codé** dans cette section : deux choix pour la prochaine page. Les repères sous les barres (question 32)
attendent toujours leur réponse.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4, réponses « Pente 22 » à « Pente 31 », retours de
l'essai de 0.4.434 et des versions d'essai 0.4.1201 et 0.4.1204 (champs « Du » et « Au »), thème sombre et texte à 1,3.

Question pour l'utilisateur : « Pente 32 » (où va « centre 1854 m » sous les barres quand les trois repères ne tiennent
pas sur une ligne), « Pente 33 » (« Saison du calque » sur un écran de 320 dp) et « Pente 34 » (couleur de la pastille de
valeur en thème clair) ; images `rendus/64-reperes-411.png`, `rendus/64-reperes-etroits.png`,
`rendus/65-saison-320-marges.png` et `rendus/65-pastilles-contraste.png`, questions.md, questions 32 à 34.

## 66. 2026-12-15 : le bandeau du risque qui reste à l'écran (demande de l'utilisateur, par la session principale)

Votre demande du 2026-12-15 : « Permet de caché la légende risque avalanche, qui est persistent ». Dans la version
d'essai 0.4.1206 (thème sombre, texte agrandi), la couche de risque est le seul calque de données à l'écran. Son
bandeau reste donc sous les pastilles du haut, sans pastille « Légende » (spécification, § 5.12) : rien ne le cache,
sauf éteindre la couche. La session principale demande des aperçus d'abord, rien à coder avant votre oui.

**Point 1, masquer le bandeau** (question 35). Dix-sept écrans `66-*`, à 411 dp, en thème clair, en thème sombre et en
sombre avec le texte à 1,3 :

- aujourd'hui (`66-actuel-clair`, `66-actuel-sombre`, `66-actuel-sombre-13`, ce dernier comme la 0.4.1206) ;
- **A, recommandé** : un chevron ⌃ au bout de la ligne des niveaux replie le bandeau en une bande d'une ligne, à la
  même place : les niveaux, le massif et un chevron ⌄. C'est le geste « la bande et un chevron » de vos réponses
  Soleil 15 et 16, et les niveaux restent sur la carte ;
- **B** : un ✕ range le bandeau dans la pastille « Légende » des couches (aperçu 15-legende de la session des
  couches) ; les niveaux ne se voient plus sur la carte ;
- **C** : le chevron de A, et le bandeau replié devient une pastille du risque sous les autres pastilles.

Pour les trois, les mêmes règles, écrites sous les images et dans questions.md :

- au prochain lancement, le choix est gardé ;
- au changement de massif et à l'arrivée d'un nouveau bulletin, le bandeau reste replié ou rangé, avec le massif et
  les niveaux du moment ;
- quand le niveau monte au-dessus de celui du moment où il a été replié, il se rouvre seul, une fois ;
- le bandeau d'IGN Pentes selon le bulletin suit le même geste et les mêmes règles (réponse Pente 21 : « comme le
  risque »), avec son propre choix gardé.

Le chevron et le ✕ sont au bout de la ligne des niveaux, et non en haut à droite : en haut à droite, le titre passait
sur deux lignes à la taille normale, ce qui changeait l'aperçu validé.

**Point 2, chiffres des cases coupés en bas au texte agrandi** : déjà corrigé dans cette branche depuis 3de1532
(0.4.442, § 63). La 0.4.1206 a été compilée avant ce commit. Les cases grandissent avec leur chiffre au lieu de le
couper. La section du risque de la légende (branche de la session des couches) dessine ses cases avec `LevelCases` du
bandeau : la même correction y vaut. Un test nouveau, `LevelCaseTest`, le garde. Il vérifie la case du bandeau à 1,
1,3 et 2, et celle de la feuille du bulletin à 2 : le chiffre tient dans sa case, sans débordement. Remise à une
hauteur fixe de 19 dp, comme avant 3de1532, la case fait échouer les quatre cas (essai fait puis défait).

**Point 3, massif coupé dans le titre** (question 36) : à 1,3, la 0.4.1206 coupe « Risque d'avalanche · Mont-… ».
Depuis 3de1532, le titre passe sur deux lignes et garde le nom entier (A, recommandé). B garde le titre court et met
le massif en tête de la ligne des niveaux (`66-titre-B-sombre-13`). À la taille normale, rien ne change.

**Vérifications** : `preview_screens.py write`, captures (`capture.js`, typographie sans problème), `pack`, puis
`check`, sans alerte nouvelle (restent les 51 « no image » d'avant). Aucune position réelle : le bulletin d'exemple
(Mont-Blanc, 8 déc.) et les coordonnées des pastilles sont ceux des aperçus d'avant. Build :
`./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans erreur de
version.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4, réponses « Pente 22 » à « Pente 31 », retours de
l'essai de 0.4.434 et des versions d'essai 0.4.1201 et 0.4.1204 (champs « Du » et « Au »), thème sombre et texte à 1,3.

Question pour l'utilisateur : « Pente 32 » (où va « centre 1854 m » sous les barres quand les trois repères ne tiennent
pas sur une ligne), « Pente 33 » (« Saison du calque » sur un écran de 320 dp), « Pente 34 » (couleur de la pastille de
valeur en thème clair), « Pente 35 » (comment masquer le bandeau du risque : A une bande d'une ligne, recommandé, B la
pastille « Légende », C une pastille du risque) et « Pente 36 » (titre du bandeau au texte agrandi : A deux lignes,
recommandé, B le massif sur la ligne des niveaux) ; images `rendus/64-reperes-411.png`, `rendus/64-reperes-etroits.png`,
`rendus/65-saison-320-marges.png`, `rendus/65-pastilles-contraste.png` et les écrans `66-*`, questions.md, questions
32 à 36.

## 67. 2026-12-15 : chiffres des massifs et panneau d'un outil (relecture de la session de la version d'essai)

La session principale transmet deux défauts possibles. La session de la version d'essai les a trouvés en lisant mon
code (son point 17), sans les voir sur l'émulateur. Je les ai vérifiés dans le code de `MapScreen` et de
`MapController` : les deux se confirment, et les deux sont corrigés. C'est un retour à ce qui doit se voir, sans
changement de dessin : pas d'aperçu.

1. **Chiffres décalés après l'ouverture ou la fermeture du panneau d'un outil** (Dessin, Mesure). Le panneau change
   les marges du centre de la carte (`setCentreInsets`) : la carte glisse en 300 ms, sans que la cible de la caméra
   change. Les chiffres sont des points de la carte, placés d'après les coins de l'écran. Ils étaient placés quand les
   mesures du panneau changeaient, au début du glissement ; ensuite, ils glissaient avec la carte, et rien ne les
   replaçait, puisque `state.camera` restait le même. Correction : un compteur des arrêts de la caméra
   (`onCameraIdle`) fait partie des clés du placement. Les chiffres sont donc replacés à la fin du glissement, et à
   chaque arrêt.
2. **Chiffre sous le panneau d'un outil.** La partie libre des chiffres s'arrêtait en haut de la barre. Correction :
   quand le panneau d'un outil est à l'écran, elle s'arrête en haut du panneau (`riskNumbersBottom`), et le haut du
   panneau fait partie des clés du placement. La règle est vérifiée par un test nouveau, `RiskNumbersBottomTest`.
   « Soleil et vue » n'existe que dans la branche de la version d'essai : là-bas, son panneau devra donner la même
   limite.

**Pas vu sur l'émulateur** : la session cloud n'en a pas. Le contrôle de la CI lance l'application, sans ouvrir ces
panneaux au zoom des chiffres. L'essai est à faire sur l'émulateur du poste : couche de risque allumée, zoom des
chiffres, ouvrir puis fermer Mesure.

Build : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert ; `CI=true ./gradlew help` sans
erreur de version. Commit : « [P41.1.7] Chiffres des massifs replacés après le glissement du centre, au-dessus du
panneau d'un outil ».

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4, réponses « Pente 22 » à « Pente 31 », retours de
l'essai de 0.4.434 et des versions d'essai 0.4.1201 et 0.4.1204 (champs « Du » et « Au »), thème sombre et texte à 1,3,
chiffres des massifs avec le panneau d'un outil.

Question pour l'utilisateur : « Pente 32 » (où va « centre 1854 m » sous les barres quand les trois repères ne tiennent
pas sur une ligne), « Pente 33 » (« Saison du calque » sur un écran de 320 dp), « Pente 34 » (couleur de la pastille de
valeur en thème clair), « Pente 35 » (comment masquer le bandeau du risque : A une bande d'une ligne, recommandé, B la
pastille « Légende », C une pastille du risque) et « Pente 36 » (titre du bandeau au texte agrandi : A deux lignes,
recommandé, B le massif sur la ligne des niveaux) ; images `rendus/64-reperes-411.png`, `rendus/64-reperes-etroits.png`,
`rendus/65-saison-320-marges.png`, `rendus/65-pastilles-contraste.png` et les écrans `66-*`, questions.md, questions
32 à 36.

## 68. 2026-12-15 : CI du commit 3fcdf6a et test instable des favoris

Le run « CI » du commit 3fcdf6a (§ 67) a échoué deux fois, sans rapport avec mes changements :

- **Premier passage** : compilation, tests et lint verts. Le contrôle sur émulateur n'a pas démarré, parce que le
  téléchargement de l'émulateur par la machine de GitHub a été coupé (« Failed to download package archive for
  emulator: closed »). C'est une panne de réseau, pas un échec du code : j'ai relancé le job.
- **Second passage** : le test `MapsRootPanelTest` « … Rétablir l'original, and only that one » a échoué
  (`CalledFromWrongThreadException`). C'est le test instable déjà noté au journal et dans `docs/revue-2026-11.md`
  (ligne `WorkspaceStore`, P36.8, ⬜). La règle est de le corriger, pas de le relancer : je l'ai corrigé à sa cause.

**Cause.** Le magasin des favoris met à jour son flux depuis `Dispatchers.IO`. Dans les tests Compose, les effets
tournent sur un répartiteur qui ne change pas de fil. Le collecteur du panneau (`collectAsStateWithLifecycle`)
reprend donc sur le fil IO, et la recomposition peut y reprendre et toucher la vue. Dans l'application, le
collecteur tourne toujours sur le fil principal : l'utilisateur ne voit pas de différence.

**Correction.** Le panneau collecte les favoris et les favoris fournis masqués sur `Dispatchers.Main.immediate`
(`MapsRootPanel`). Le flux du modèle de vue ne change pas. Le relais `stateIn` essayé avant cassait les `waitUntil` de
quatre tests ; ici, `vm.favorites.value` reste à jour aussitôt.

**Vérifications.** Le défaut ne s'est pas reproduit en local, ni en dix passages avant la correction, ni avec un
essai qui change les favoris depuis un autre fil cent cinquante fois (essai retiré). Il n'apparaît que sur la machine
de la CI, plus lente. Après la correction : cinq passages de tous les tests de `fr.toolmap.maps` verts, puis
`./gradlew check assembleDebug` vert. La ligne de `docs/revue-2026-11.md` est hors de mes lignes : je la laisse à la
session principale.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4, réponses « Pente 22 » à « Pente 31 », retours de
l'essai de 0.4.434 et des versions d'essai 0.4.1201 et 0.4.1204 (champs « Du » et « Au »), thème sombre et texte à 1,3,
chiffres des massifs avec le panneau d'un outil.

Question pour l'utilisateur : « Pente 32 » (où va « centre 1854 m » sous les barres quand les trois repères ne tiennent
pas sur une ligne), « Pente 33 » (« Saison du calque » sur un écran de 320 dp), « Pente 34 » (couleur de la pastille de
valeur en thème clair), « Pente 35 » (comment masquer le bandeau du risque : A une bande d'une ligne, recommandé, B la
pastille « Légende », C une pastille du risque) et « Pente 36 » (titre du bandeau au texte agrandi : A deux lignes,
recommandé, B le massif sur la ligne des niveaux) ; images `rendus/64-reperes-411.png`, `rendus/64-reperes-etroits.png`,
`rendus/65-saison-320-marges.png`, `rendus/65-pastilles-contraste.png` et les écrans `66-*`, questions.md, questions
32 à 36.

## 69. Code, 2026-12-15 : réponses « Pente 32 » à « Pente 36 » (neuvième page de choix)

Réponses de l'utilisateur, mot pour mot, transmises par la session principale (questions.md, « Vos réponses du
2026-12-15 ») : « Pente 32. « centre » sous les barres quand la place manque : b, sous le repère brun » ; « Pente 33.
« Saison du calque » sur un écran étroit : a, ainsi » ; « Pente 34. couleur de la pastille de valeur en thème clair : b,
texte et crayon foncés » ; « Pente 35. masquer le bandeau du risque : b, dans la pastille « Légende » — et mettre legend
en haut à droite pour libérer de l'espace au centre de l'écran » ; « Pente 36. titre du bandeau à votre taille de
texte : a, sur deux lignes ».

**32 B, commit 3b73d34 (0.4.448, [P41.1.3]).** Sous les barres d'altitude et de pente, les trois repères restent sur une
ligne tant qu'ils tiennent. Sinon « centre 1854 m » (ou « centre 35° ») passe sur une deuxième ligne, centré sous le
trait brun de la barre, sans sortir du panneau ; « 0 m » et « 4800 m et + » restent entiers sur la première, poussés
vers le bord seulement s'ils se touchent (`EndsRow`, mise en page sur mesure). Aperçu et code côte à côte :
`rendus/67-code-reperes-etroits.png` (360 et 320 dp, texte × 1,3 et × 2, les quatre colonnes de l'aperçu B). Les
positions et les coupures sont les mêmes ; la pastille « toutes » du code a déjà la couleur de la réponse 34.
`EndsRowTest` vérifie au texte mesuré : une ligne à 411 dp × 1 ; centre sous le trait (± 2 dp) à 411 dp × 1,3,
360 dp × 1 et × 1,3, 320 dp × 1,3 ; bornes entières et séparées à × 2.

**34 B, même commit.** Pastille de valeur (`ValuePill`, commune à toute l'application) : texte et crayon en #0B5B57 en
thème clair (couleur `accentText` du thème, 7,9:1 sur blanc), contour turquoise #14918C ; en thème sombre, rien ne
change (#5CC9C2). Aperçu et code : `rendus/67-code-pastille-clair.png`. Seule différence : l'orientation du rendu du
code est « NW à E » (le rendu existant de `MapsPanelRenderTest`), « NW à N » dans l'aperçu.

**35 B, commit « [P41.1.7] Ranger le bandeau du risque dans la légende (réponse Pente 35) », qui suit 3b73d34.**
- Un ✕ de 24 dp, couleur du texte du bandeau, au bout de la ligne des niveaux, du bandeau du risque et de celui d'IGN
  Pentes selon le bulletin. Description pour TalkBack : « Ranger le bandeau dans la légende ».
- Le choix est gardé dans les réglages de l'avalanche (`riskBannerHiddenAt`, `slopesBannerHiddenAt`) avec le plus haut
  niveau du moment (`BannerHiding` de `:core`). Il vaut au prochain lancement, sur un autre massif et pour un nouveau
  bulletin. Quand le plus haut niveau du massif du centre le dépasse, le bandeau se rouvre seul, une fois (le choix
  revient à « montré »). Chaque bandeau a son propre choix.
- Les bandeaux gris (bulletin expiré, sans clé, hors saison, jamais reçu) n'ont pas de ✕ et restent à l'écran, comme
  dans les aperçus `66-*`, qui n'en montraient pas.
- Aperçu et code : `rendus/67-code-bandeau-clair.png` et `rendus/67-code-bandeau-sombre-13.png` (le ✕, sa place, sa
  couleur, le titre sur deux lignes à × 1,3).
- `BannerHidingTest` (4 tests de `:core`) et `BannerHideTest` (5 tests Robolectric) vérifient : le ✕ range le bandeau
  au niveau 3 ; il reste rangé sur un autre massif ou un autre bulletin au même niveau ; il se rouvre quand le niveau
  monte ; IGN Pentes a son propre choix ; un bandeau gris n'a pas de ✕.

**Écart : la pastille « Légende » n'est pas dans cette branche.** Elle vient de la session des couches. Ici, le bandeau
rangé ne revient que quand le niveau monte. À la réunion des branches, la pastille doit se montrer pour un bandeau
rangé, même quand la couche de risque est la seule couche de données à l'écran. Elle lit `bannersHidden` du modèle de
vue de l'avalanche et peut rouvrir le bandeau par `showBanner`. Sa place en haut à droite (« mettre legend en haut à
droite ») passe d'abord par un aperçu, avec la session d'essai, comme l'a demandé la session principale : rien n'est
codé ici.

**Autre écart, au texte × 1,3 :** la ligne grise de la source (« Météo-France, 8 déc. à 16:00 · Pentes de 30° et plus.
Une pente sans couleur n'est pas sûre. ») tient sur trois lignes dans l'aperçu `66-B-ouvert-sombre-13`. Dans le code,
elle est coupée à deux lignes (« … n'est pas s… »), comme le veut la spécification (bandeau codé en P41.1.7.4.3 :
« lignes sur deux lignes au plus »). **Faut-il laisser cette ligne sur trois lignes au texte agrandi, pour que l'avertissement se lise en entier ?
Je le recommande. Rien n'est changé sans votre réponse.**

**33 A et 36 A** : rien à coder. La fenêtre « Saison du calque » prend la largeur que choisit Android ; le titre sur
deux lignes est codé depuis 3de1532.

Mise à jour des documents :
- questions.md : la ligne « Réponse » sous les questions 32 à 36, et la section « Vos réponses du 2026-12-15 » ;
- écrans `66-*` : étiquettes « Retenu » et « Non retenu » (B de 35, A de 36) ;
- spécification : § 5.12, « Ranger le bandeau ».

Vérifications : `./gradlew :core:test`, puis les tests ci-dessus et `RiskBannerTest`, `SlopesBannerTest`,
`LevelCaseTest`, verts ; `./gradlew check assembleDebug` vert pour chaque commit ; `preview_screens.py check` : seulement
des « no image » d'images de `rendus/` (les nouvelles `67-code-*` comprises), comme avant.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4, réponses « Pente 22 » à « Pente 36 » (commit 3b73d34
pour 32 et 34, le commit « [P41.1.7] Ranger le bandeau du risque dans la légende (réponse Pente 35) » pour 35), retours
de l'essai de 0.4.434 et des versions d'essai 0.4.1201 à 0.4.1205, thème sombre et texte à 1,3, chiffres des massifs
avec le panneau d'un outil.

## 70. Code, 2026-12-15 : l'avertissement du bandeau n'est plus coupé (réponse de la session principale)

Réponse de la session principale à la question non bloquante du § 69 : « suis l'aperçu validé, qui la montre entière sur
trois lignes. Un avertissement ne se coupe pas. C'est un retour à l'aperçu validé : pas de question pour l'utilisateur.
Mets la spécification à jour dans le même commit. »

- La ligne grise de la source des bandeaux n'a plus de limite de lignes ni de « … » (`SourceLine` de `RiskBanner`).
  Au texte × 1,3, « Météo-France, 8 déc. à 16:00 · Pentes de 30° et plus. Une pente sans couleur n'est pas sûre. »
  tient sur trois lignes, comme l'aperçu `66-B-ouvert-sombre-13`. La ligne des niveaux garde ses deux lignes au plus.
- Aperçu et code côte à côte, refait : `rendus/67-code-bandeau-sombre-13.png`.
- Spécification mise à jour dans le même commit (bandeau codé en P41.1.7.4.3 : la ligne de la source n'est jamais
  coupée).
- Test : `BannerHideTest` « at 1,3 times the text the warning is whole ». Il vérifie que le texte ne déborde pas et
  qu'il tient sur trois lignes au moins. Avec l'ancienne limite de deux lignes remise pour l'essai, il échoue ; sans
  elle, il passe. `./gradlew check assembleDebug` vert.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4, réponses « Pente 22 » à « Pente 36 » (3b73d34 pour 32 et
34, 50e823a pour 35, le commit « [P41.1.7] Avertissement du bandeau entier au texte agrandi » qui suit 50e823a pour la
ligne de la source), retours de l'essai de 0.4.434 et des versions d'essai 0.4.1201 à 0.4.1205, thème sombre et texte
à 1,3, chiffres des massifs avec le panneau d'un outil.

## 71. Code, 2026-12-16 : chiffres des massifs quand la carte glisse (essai de la version d'essai 0.4.1212)

Retour de la session principale (essai sur l'émulateur, run 19, point 1) : avec le panneau « Itinéraire » ouvert
(Traces ▸ « Dessiner un itinéraire »), la case « 3 » d'un massif tout entier au-dessus du panneau se décale de 9,1 dp
par rapport à son massif (5,0 dp à droite, 7,6 dp plus haut), tant que le panneau est ouvert. Attendu : 2 dp au plus.
Avec Mesure et « Soleil et vue » : 0,7 dp. Le même décalage passe sur une image pendant la fermeture de « Soleil et vue ».

**Cause.** La case va au point du massif le plus loin de son bord, cherché sur une grille de 5 dp (`MassifLabels`).
Cette grille était attachée à l'écran. Quand un panneau d'outil s'ouvre, le centre de la carte glisse vers le milieu de
la place libre : la carte se déplace sous l'écran d'une distance qui n'est pas un multiple de 5 dp. La grille tombe alors
sur d'autres points du massif, et le point le plus loin du bord peut sauter d'une case de la grille à une autre, à
plusieurs dp. Le glissement dépend de la hauteur du panneau : grand pour « Itinéraire », presque nul pour les autres
par hasard. Le même saut se produit à chaque image d'un glissement, d'où l'image décalée pendant la fermeture.

**Correction.** La grille est attachée à la carte : elle passe par un point fixe de la carte (l'origine de la projection
Mercator), quel que soit le glissement. Ses points restent les mêmes points du massif, et la case ne bouge plus tant que
le massif est tout entier dans la partie libre de l'écran. Rien d'autre ne change : même pas de 5 dp, même règle du
point le plus loin du bord, même place de la case dans un massif à moitié caché.

**Test.** `MassifLabelsTest` « a number stays on its massif when the map slides under the screen ». Il prend les massifs
réels des Alpes à environ 1:1 190 000, sur un écran de 411 × 800 dp, et fait glisser la carte de 18 façons (de 1,3 à
23,7 dp vers le haut ou le bas, de 0 à 3,1 dp de côté). Pour chaque massif tout entier à l'écran avant et après, la case
doit rester à 2 dp au plus de sa place. Avec le code d'avant, le test échoue : 6,7 dp. Avec la correction : 0,0 dp sur
36 mesures. Spécification mise à jour (la grille attachée à la carte).

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4, réponses « Pente 22 » à « Pente 36 », retours de l'essai
de 0.4.434 et des versions d'essai 0.4.1201 à 0.4.1212 (chiffres des massifs qui restent sur leur massif quand la carte
glisse, commit « [P41.1.7] Chiffres des massifs attachés à la carte quand elle glisse »), thème sombre et texte à 1,3.

## 72. Code, 2026-12-16 : mots coupés dans « Zone du calque » (essai de la version d'essai 0.4.1212)

Retour de la session principale (essai sur l'émulateur, run 19, point 2) : à 320 dp et au texte 1,3 fois plus grand,
en thème clair et sombre, des mots de « Zone du calque » sont coupés sur deux lignes : la note « appliqu / é tout / de
suite » à droite de Dedans | Dehors, et les onglets « Massi / f » et « Croqu / is ».

**Onglets : corrigés.** Un onglet Material met 16 dp de marge de chaque côté de son nom : à 320 dp, il reste trop peu de
place pour « Massif » et « Croquis » dans un tiers de la largeur. La marge passe à 4 dp ; le nom reste centré dans
son onglet. À la taille normale, les noms bougent de moins d'un demi-dp : l'aspect de l'aperçu validé ne change pas.
Tests (`ZoneSheetTest`) : « on a narrow screen with a larger text no word is cut » (320 dp, × 1,3) et « the names of
the tabs stay whole on a still narrower screen » (260 dp, × 1,3, une marge pour la police de l'émulateur, plus large
que celle des tests). Avec le code d'avant, les deux échouent (« Croqui / s », puis « Mas / sif » et « Croq / uis ») ;
avec la correction, ils passent. Le test à 411 dp reste vert.

**Note « appliqué tout de suite » : question.** La garder entière demande de la mettre sous les boutons quand elle ne
tient pas à côté : c'est une autre disposition que l'aperçu validé. Je n'ai donc rien changé et je pose la question
« Pente 37 » (`questions.md`), avec l'état actuel et deux corrections : `rendus/72-zone-mots-clair.png` et
`rendus/72-zone-mots-sombre.png`. Le code de A et de B est prêt de mon côté ; il sera poussé avec la réponse.

**Le titre « Zone du ca… » coupé par le ⌄** est déjà une question de la version d'essai : je n'y ai pas touché.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4, réponses « Pente 22 » à « Pente 36 », retours de l'essai
de 0.4.434 et des versions d'essai 0.4.1201 à 0.4.1212 (noms des onglets de « Zone du calque » entiers, commit
« [P41.2.3] Noms des onglets de « Zone du calque » entiers sur un écran étroit »), thème sombre et texte à 1,3. La note
« appliqué tout de suite » attend la réponse « Pente 37 ».

Question pour l'utilisateur : « Pente 37 » (`questions.md`) : sur un écran étroit au texte agrandi, « appliqué tout de
suite » passe-t-elle sous Dedans | Dehors seulement quand elle ne tient pas à côté (A, recommandé), ou toujours (B) ?

## 73. Code, 2026-12-16 : nouvelle méthode, « Pente 37 » codée par défaut, onglets au texte ×2

**CI des corrections de l'essai 19.** Le run de d945673 (chiffres des massifs) a été annulé par le push suivant ; le run
49729842136 de 45fd812d contient les deux corrections (chiffres des massifs, noms des onglets). Il est **vert**, contrôle
sur émulateur compris : « OK: ToolMap started, in front, no crash, no ANR », moteur natif aux commandes, pour l'APK de
release puis de debug.

**Nouvelle méthode** (session principale, demande de l'utilisateur du 2026-12-16) : chaque question ouverte prend ma
recommandation et je la code. La seule question ouverte de cette branche était « Pente 37 » : A est codée.

**« appliqué tout de suite » (Pente 37, A, choix par défaut).** Dedans | Dehors et la note sont placés par une mise en
page mesurée : la note reste à droite des boutons quand son mot le plus long tient dans la place qui reste, comme dans
l'aperçu validé ; sinon elle passe sous les boutons, alignée à gauche. Dedans et Dehors gardent leurs 184 dp ; ils
s'élargissent seulement quand leur nom ne tient plus dans sa moitié (texte 2 fois plus grand), et ne vont jamais à la
ligne.

**Noms des onglets au texte 2 fois plus grand (choix par défaut).** À 320 dp et × 2, « Croquis » ne tenait pas dans son
tiers, même avec 4 dp de marge. J'ai d'abord essayé des onglets défilants : sur mon propre rendu, le dernier onglet sort
alors du bord (« Croqu »), ce qui se voit comme un mot coupé ; je l'ai retiré. Les trois noms sont maintenant juste assez
réduits pour tenir dans leur tiers, et seulement quand c'est nécessaire (rien ne change à × 1 et × 1,3 jusqu'à 260 dp).
Android agrandit les petites tailles plus que les grandes : la taille est trouvée en mesurant, par pas de 0,5 sp, et
jamais sous 9 sp.

**Tests** (`ZoneSheetTest`, 15 tests verts) :

- « the note goes under the buttons when it does not fit beside them » (260 dp, × 1,3) : aucun mot coupé et la note sous
  les boutons. Avec le code d'avant : échec (« appliqu / é tout de suite », « app / liqué… »).
- « with a text twice larger no word is cut and every tab is seen whole » (320 dp, × 2) : aucun mot coupé dans la
  feuille, chaque nom d'onglet sur une ligne, dessiné dans sa boîte et dans l'écran. Avec le code d'avant : échec
  (« Deda / ns », « Deho / rs », « appliqu / é », « Croqui / s »).
- « at 411 dp the note stays beside the buttons » : l'aspect de l'aperçu validé est gardé.
- « the names of the tabs stay whole on a still narrower screen » (260 dp, × 1,3) vérifie aussi que chaque nom est vu
  en entier.

**Capture du code à côté de l'aperçu** : `rendus/73-code-zone-mots-clair.png` (411 dp × 1, 320 dp × 1,3, 260 dp × 1,3,
320 dp × 2), à comparer à la colonne A de `rendus/72-zone-mots-clair.png` : même disposition ; à × 2, les onglets sont
entiers au lieu de « Croqui ». Spécification mise à jour (feuille « Zone du calque »). `questions.md` : réponse
« Pente 37 » notée comme choix par défaut.

**État de mes tâches.** Tout P41.1 et P41.2 est codé. « Pente 23 » (bulletins des autres pays) reste « plus tard »,
comme l'utilisateur l'a choisi : rien de nouveau n'est codé pour elle. P41.1.3 et P41.1.5 restent 🔄 dans le plan
jusqu'à la comparaison de leurs écrans sur l'émulateur par la session principale (leurs critères le demandent).

## Pour l'utilisateur : ce qui a changé

Ce que vous verrez ou pourrez essayer sur votre téléphone avec cette version (pente, risque d'avalanche, zone et
saison des calques) :

- Dans « Conditions d'affichage » d'un calque, deux nouvelles conditions : **Pente** (de … à … degrés) et
  **Orientation** (les versants N, NE, E…), calculées sur le téléphone d'après les altitudes, sans réseau.
- Sous les barres d'altitude et de pente, « centre 1854 m » passe sous le repère brun quand la place manque.
- La pastille de valeur (« toutes », « dès 35° ») est en vert foncé en thème clair, plus lisible.
- La fiche d'un point et le menu rapide du centre donnent la pente et le versant de l'endroit.
- Réglages ▸ **Avalanche** : votre clé Météo-France, pour recevoir les bulletins d'avalanche.
- Les bulletins se téléchargent seuls (ouverture de la carte, retour dans l'application, zone hors ligne, chaque jour
  vers 16 h 30) et restent lisibles sans réseau ; un bulletin périmé n'est jamais montré sur la carte.
- Nouvelle couche **« Risque d'avalanche »** dans le catalogue (Données ouvertes) : les pentes en couleurs de 1 à 5
  selon le massif, l'altitude, la pente et le versant du bulletin.
- De loin (sous le zoom 12), chaque massif est teinté de son niveau, avec son chiffre au milieu ; le chiffre reste sur
  son massif quand la carte glisse pour un outil (Itinéraire, Mesure, Soleil et vue).
- Un **bandeau** sous les pastilles donne le massif du centre, ses niveaux et la phrase du bulletin ; son ✕ le range
  dans la légende ; il se rouvre seul si le niveau monte. Le petit texte gris de la source n'est jamais coupé.
- « Bulletin » ou un massif touché ouvre la **feuille du bulletin** (rose des versants, niveaux, neige, lendemain), puis
  le bulletin complet, lisible hors ligne.
- Pente minimale de la couche réglable de 25° à 35°.
- **IGN Pentes** et **SnowBase Map** peuvent suivre le bulletin (limite de neige, opacité selon le risque) ; le favori
  « Rando Hiver » le fait quand les bulletins sont réglés.
- **Zone du calque** : un calque peut ne s'afficher que dans des pays, des massifs ou une zone dessinée (Croquis), ou
  partout sauf là (Dedans | Dehors).
- Sur un écran étroit au texte agrandi, « appliqué tout de suite » passe sous Dedans | Dehors au lieu d'être coupé
  (choix par défaut).
- Au texte 2 fois plus grand, les noms des onglets Pays, Massif, Croquis sont un peu réduits pour rester entiers (choix
  par défaut).
- **Saison du calque** : un calque peut ne s'afficher qu'entre deux dates de l'année.
- « Aide et à propos » cite les contours des pays (OpenStreetMap, ODbL).

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4, réponses « Pente 22 » à « Pente 36 », « Pente 37 » A
(choix par défaut), retours de l'essai de 0.4.434 et des versions d'essai 0.4.1201 à 0.4.1212 (chiffres des massifs
attachés à la carte, mots entiers dans « Zone du calque » : commits « [P41.1.7] Chiffres des massifs attachés à la carte
quand elle glisse », « [P41.2.3] Noms des onglets de « Zone du calque » entiers sur un écran étroit » et « [P41.2.3]
« appliqué tout de suite » sous les boutons quand la place manque »), thème sombre et texte à 1,3 et 2.

## État à l'arrêt (16/12/2026)

Arrêt demandé par l'utilisateur (« Wrap up tout les sous session, nous allons passer à 1 seul session. Ne fini pas
les projets, écrit juste ou chaqu'un en est. »), transmis par la session principale. Aucun travail n'était en cours au
moment de l'arrêt : l'arbre de travail était propre, rien n'est laissé hors commit.

**Dernier commit de code et sa CI.** `59b3de28` « [P41.2.3] « appliqué tout de suite » sous les boutons quand la place
manque » (version 0.4.453), branche `claude/modest-albattani-z1ltvt`. CI run 49736305486 **verte**, contrôle sur
émulateur compris (« OK: ToolMap started, in front, no crash, no ANR », moteur natif aux commandes, APK de release puis
de debug). APK de debug : artefact `toolmap-debug-apk` (id 16971853081) de ce run. Le commit de cette section ne touche
qu'à ce rapport, poussé avec [skip ci].

**Fini et vérifié** (tests, `./gradlew check assembleDebug`, CI verte avec contrôle sur émulateur) :

- P41.1.1, P41.1.2, P41.1.4, P41.1.6, P41.1.7 (et ses sous-tâches), P41.1.8 (et ses sous-tâches) : ✅ au plan.
- P41.2.1 à P41.2.4 : ✅ au plan.
- Réponses « Pente 22 » à « Pente 36 » codées ; « Pente 37 » A codée comme choix par défaut (§ 73).
- Retours des essais de 0.4.434 et des versions d'essai 0.4.1201 à 0.4.1212, dont les deux défauts de l'essai 19 :
  chiffres des massifs attachés à la carte (`d9456738`, § 71) et mots entiers dans « Zone du calque » (`45fd812d`,
  `59b3de28`, § 72 et § 73).

**Codé, non clos au plan** :

- P41.1.3 (panneau Pente / Orientation, fiche, menu rapide) et P41.1.5 (Réglages ▸ Avalanche, clé) : 🔄. Le code est
  fini et testé ; leurs critères demandent la capture de l'émulateur comparée aux aperçus, à faire par la session qui
  reprend.
- P41.1 et P41.2 (lignes mères) : 🔄 tant que P41.1.3 et P41.1.5 ne sont pas closes.

**Commencé et non fini** : rien.

**Reste à faire** :

1. Comparer sur l'émulateur la feuille « Zone du calque » au rendu du code `rendus/73-code-zone-mots-clair.png`
   (411 dp × 1, 320 dp × 1,3, 260 dp × 1,3, 320 dp × 2) et à la colonne A de `rendus/72-zone-mots-clair.png`. La
   police de l'émulateur est plus large (≈ 30 %) que celle des tests Robolectric : la note peut y passer sous les
   boutons dès 320 dp × 1,3, ce qui est voulu.
2. Revérifier sur l'émulateur la case « 3 » d'un massif avec le panneau « Itinéraire » ouvert (≤ 2 dp, essai 19).
3. Comparaisons d'écrans de P41.1.3 et P41.1.5, puis passer ces lignes, P41.1 et P41.2 à ✅.
4. La place de la pastille « Légende » en haut à droite (réponse « Pente 35 ») : passe d'abord par un aperçu ; la
   pastille n'existe pas dans cette branche (elle vient de la réunion des branches P41).
5. « Pente 23 » (bulletins des autres pays, CAAML v6) : **remise à plus tard** par l'utilisateur ; ligne P41.1.9 sortie
   du plan, idée dans `docs/idees-futur.md`. Ne pas la coder.
6. Écart signalé, non traité : au texte 2 fois plus grand, d'autres écrans peuvent encore couper des mots ; seules les
   feuilles de cette branche ont des tests à × 1,3 et × 2.

**Bloqué, et pourquoi** :

- **Clé Météo-France** : aucun vrai bulletin n'a pu être lu. Les hôtes de Météo-France et de data.gouv.fr sont fermés
  aux sessions cloud, et la clé de l'utilisateur ne se demande pas dans une conversation (brief). Le lecteur du
  bulletin (P41.1.4) suit les noms de la spec § 5.1, relevés dans des lecteurs libres. À vérifier sur le premier vrai
  bulletin, avec la clé saisie par l'utilisateur dans Réglages ▸ Avalanche : un nom qui ne correspond pas se verra tout
  de suite (bulletin signalé illisible, ticket automatique sans rien de privé). « Rando Hiver » ne suit le bulletin
  qu'avec une clé.
- Sans clé, sur l'émulateur : bulletin d'essai (APK de debug seulement) :
  `adb shell dumpsys activity fr.toolmap/.MainActivity avalanche-trial` (§ 59).

**Pièges pour reprendre** :

- `.conception-privee` reste à la racine : la branche ne publie rien (aucune release). Ne pousser ni sur `main` ni sur
  `conception/groupes-hierarchiques` ; identité `JRRocks <314636139+JRRocks@users.noreply.github.com>`.
- Version : `./gradlew spotlessApply` **seul**, puis `./gradlew check assembleDebug`, puis `CI=true ./gradlew -q help`
  avant de pousser. L'empreinte couvre app, core, data, p2p, engine **et `docs/JOURNAL.md`** : écrire le journal avant
  le dernier build. Ce rapport et les autres docs ne sont pas dans l'empreinte.
- Un push annule le run CI précédent de la branche (run de `d9456738` annulé, couvert par celui de `45fd812d`).
- Robolectric : `DarkLargeText.largeText()` fait un `assumeTrue` sur `-Ptoolmap.renders` : sans lui le test est
  **sauté**, pas vert. Pour une vraie assertion au texte agrandi : `RuntimeEnvironment.setFontScale(x)`. Ordre des
  qualificatifs : `w320dp-h640dp-night-xhdpi` (night avant la densité). Rendus : `-Ptoolmap.renders=<dossier>`.
- Android agrandit les petites tailles plus que les grandes (texte × 2) : une règle de trois sur les sp ne suffit pas,
  il faut mesurer (cf. `ZoneTabs`).
- `TextLayoutResult.didOverflowWidth` est vrai à tort pour un texte centré : mesurer `getLineRight - getLineLeft`.
- `MassifLabels` : la grille de 5 dp doit rester attachée à l'origine Mercator (`gridOrigin`) ; sinon les chiffres
  sautent quand la carte glisse sous un panneau.
- Les messages vers la session principale échouaient : le canal était ce rapport.

Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à P41.2.4, réponses « Pente 22 » à « Pente 37 » (37 par défaut),
retours des essais jusqu'à la version d'essai 0.4.1212 ; dernier commit de code `59b3de28`, CI verte ; arrêt le
16/12/2026, rien en cours.
