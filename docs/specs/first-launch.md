# Tuto du premier lancement et petit guide (P41.17, proposition A12)

> Conception du 2026-12-08, session cloud (branche `claude/wonderful-sagan-hkhxqz`), reprise le 2026-12-09 après les
> contre-essais de la session principale (rapport, § 17 et § 18), puis **arrêtée le 2026-12-09** sur les réponses de
> l'utilisateur aux questions 13 à 17 (`docs/previews/p41-interface/questions.md`, écrites mot pour mot sous chaque
> question, comme celles du 2026-12-08 aux questions 6 à 11) : **13 a** (les six fonctions, sans « seul »), **14 a** (la
> surbrillance), **15 a** (la page « Où est quoi »), **16 a** (« Guide des fonctions ») et **17 a** (des cartes libres
> partout). Une question 19, l'exemple de l'étape 3 (« les pentes » ou « la neige » dès 1550 m), posée le même jour
> (rapport, § 20), a reçu sa réponse le 2026-12-12 : **19 a** (« les pentes dès 1550 m ») ; le même jour, l'utilisateur
> a validé les étapes refaites après ses réponses du 2026-12-09 (`t1-a`, `t3`, `t4`, `t5`, `t7`). Règle 11 du plan
> (`docs/plan-propositions-2026-12.md`, § 2) : aucune image nouvelle ne montre le SCAN 25 de l'IGN ; celles qui le
> montraient sont sorties du dépôt (rapport, § 19). Aperçus :
> `docs/previews/p41-interface/tuto.html` (images `img/t0.png` à `img/t7.png`, `img/g-*.png`, illustrations
> `img/illus-*.webp`, planche `img/illus-libres.png`) ;
> `accueil.html` : la ligne de « Plus » (`q16-a`, retenue) et l'ancien accueil (images `q6-*`, non retenu). Rien n'est
> codé : le code attend le feu vert de la session principale, et chaque écran codé se compare à son aperçu validé.
> Rapport : `docs/previews/p41-interface/rapport.md`, § 16 à § 22.

## 1. Le besoin

Proposition A12 du 07/12, retenue « à faire » avec ce mot : « Avec auto suppressions du tuto poir garder de la place ».
Réponses du 2026-12-08, mot pour mot :

- question 6 (la forme de l'accueil) : « pas de choix — Prépare plutôt un petit tuto guider des grandes fonctionnalité,
  toujours avec l'option skip tout. Descriptif simple, juste de simple surbrillance/ flèche ou surlignement de où est
  quoi. L'impression de carte, le partage de position, les cartes selon l'altitude. Tout ce qui est unique à notre
  app » ;
- question 7 (l'ordre des écrans) : « pas de choix » ; question 8 (la zone autour de toi) : « pas de choix — A passer » ;
- question 9 (les cartes conseillées selon le pays) : « C, la France d'office » ;
- question 10 (l'accueil qui s'efface) : « C, illustrations téléchargées puis effacées — Fait un tuto plus élaborer au
  lancement de l'app puisque l'application est générallement lancé juste après avoir été télécharger (soit pendant
  qu'on est dans une zone couvert de réseau). Et garde la réponse A pour un petit guide permanent comme rappel pour ceux
  qui aurait oublié » ;
- question 11 (qui voit l'accueil) : « A, première installation, avec « Revoir l'accueil » ».

Réponses du 2026-12-09, mot pour mot (transmises par la session principale) :

- question 13 (les fonctions du tuto) : « a, les six, environ une minute » ; la session principale précise : « Pas de
  « seul » dans la précision de la 13 : l'accueil garde « ce que ToolMap ajoute » et le guide « Où trouver ce que
  ToolMap ajoute » » ;
- question 14 (comment montrer où est quoi) : « a, surbrillance, le reste assombri » ;
- question 15 (le petit guide permanent) : « a, la page « Où est quoi » » ;
- question 16 (la ligne du guide dans « Plus ») : « a, « Guide des fonctions » » ;
- question 17 (les cartes des illustrations) : « a, cartes libres partout » ; et, sur les licences des cartes : « 1. les
  images avec le SCAN 25 : a, retirer, refaire sur cartes libres » ; « 2. le SCAN 25 dans l’application : pas de choix
  — les clés sont ouvert depuis 2025, revérifie » ; « 3. OpenSnowMap : pas de choix — ne change rien ».

Réponses du 2026-12-12, mot pour mot (3e page de choix, transmises par la session principale) :

- question 19 (l'exemple de l'étape 3) : « a, les pentes dès 1550 m » ;
- étapes refaites après le 9 décembre : « a, oui, c’est bon ».

Ce qui en découle : au premier lancement, un **tuto guidé** des fonctions propres à ToolMap, illustré par des images
**téléchargées puis effacées**, faites sur des cartes libres ; ensuite, un **petit guide permanent dessiné par le
code**, sans image, rouvert par la ligne « Guide des fonctions » de « Plus ». Le tuto ne demande aucune autorisation et
n'enregistre aucune zone (questions 7 et 8 sans objet ; la question 8 n'est pas reposée, puisque aucune étape
n'enregistre de zone).

## 2. Aujourd'hui (0.4.293)

- Aucun code d'accueil. `WorkState()` ouvre sur OpenStreetMap seul (`LayerStack().add("osm")`), au-dessus de la France
  (46,5° N, 2,5° E, zoom 5) ; les informations à l'écran sont allumées (degrés décimaux). Captures `q6-actuel` (thème
  clair) et `q6-actuel-sombre` (thème sombre), installation neuve sur l'émulateur : aucune demande d'autorisation, aucun
  texte d'aide, barres du système masquées.
- Les autorisations se demandent au moment où une fonction en a besoin (position : `withLocationPermission` ;
  enregistrement et téléchargements : notifications ; partage : batterie). Le tuto n'y touche pas.
- Les réglages sont un fichier JSON (`data/settings/SettingsStore.kt`) qui n'existe qu'après le premier changement : son
  absence ne prouve pas une première installation.
- L'application contacte déjà GitHub : la recherche de mises à jour lit `api.github.com/repos/JRRocks/ToolMap/releases`
  (`core/update/AppUpdate.kt`, P31) et ne retient que les étiquettes `android-` et `debug-` (`APK_TAGS`).

## 3. Le tuto retenu

### 3.1 Déroulé (aperçus `t0` à `t7`)

| Étape | Ce que le tuto ouvre | Mis en avant, dans l'ordre des touchers | Bulle : chemin · titre · texte | Illustration |
|---|---|---|---|---|
| Accueil (`t0`) | rien : la carte | — (voile léger, 40 %) | « Bienvenue dans ToolMap » · « Choisissez votre carte, puis faites le tour de ce que ToolMap ajoute : six étapes, une minute. » (réponse 13 a, sans « seul ») · cartes conseillées (§ 3.3) · **Passer le tuto** / **Faire le tour** | aucune |
| 1 (`t1-a`) | le menu | onglet Menu, tuile Imprimer | « 1 sur 6 · Menu ▸ Imprimer » · « Imprimer à l'échelle » · « Un PDF à 1:25 000 qui se mesure à la règle, comme une carte papier, avec grille, nord et légende. » | `illus-imprimer` (une page OpenStreetMap) |
| 2 (`t2`) | Position | onglet Position, ligne « Partage de position » | « 2 sur 6 · Position ▸ Partage de position » · « Partager sa position » · « Voyez votre groupe sur la carte, chiffré de bout en bout et sans compte ; alertez-le d'un appui long. » | `illus-partage` |
| 3 (`t3`) | Cartes, fiche de la première carte de la pile | onglet Cartes, ligne « Conditions d'affichage » | « 3 sur 6 · Cartes ▸ une carte ▸ Conditions d'affichage » · « Cartes selon l'altitude » · « Une carte peut ne s'afficher qu'au-dessus d'une altitude, les pentes dès 1550 m par exemple, ou qu'à certains zooms. » (réponse 19 a, `t3` ; « la neige dès 1550 m », 19 b, `t3-b`, n'est pas retenue) | `illus-altitude` : le schéma des pentes (`illus-altitude-pentes`) dans l'aperçu ; à P41.17.4, OpenStreetMap partout, IGN Pentes par-dessus au-dessus de 1550 m (réponse 19 a) |
| 4 (`t4`) | la même fiche | onglet Cartes, ligne « Couleurs » | « 4 sur 6 · Cartes ▸ une carte ▸ Couleurs » · « Mélanger les cartes » · « Superposez deux cartes comme des calques de dessin : fusion, teinte, contraste. » | `illus-couleurs` (OpenStreetMap, puis avec IGN Pentes) |
| 5 (`t5`) | Traces | onglet Traces, tuile « Croquis » | « 5 sur 6 · Traces ▸ Croquis » · « Croquis » · « Dessinez à main levée sur la carte : un passage, une zone, une idée. Le trait reste attaché au terrain. » | `illus-croquis` |
| 6 (`t6`) | le menu | onglet Menu, ligne « Mode nuit » | « 6 sur 6 · Menu ▸ Mode nuit » · « Mode nuit rouge » · « Tout l'écran en rouge, pour garder la vision de nuit. La carte seule assombrie se choisit dans Réglages ▸ Affichage. » | `illus-rouge` |
| Fin (`t7`) | le menu, « Plus » déplié | onglet Menu, ligne « Plus », ligne « Guide des fonctions » (réponse 16 a) | « Menu ▸ Plus ▸ Guide des fonctions » · « C'est tout ! » · « Si vous oubliez où est une fonction, le guide reste ici, à tout moment. » · **Terminer** | aucune |

- Les fonctions et leur ordre : **réponse 13 a**, ces six, dans cet ordre, environ une minute. La phrase qui les
  annonce n'affirme rien : « ce que ToolMap ajoute » à l'accueil (`t0`) et « Où trouver ce que ToolMap ajoute » en tête
  du guide (`g-a`). La variante « seul » (« ce que ToolMap est seul à faire », `t0-seul` ; « Où sont les fonctions
  propres à ToolMap », `g-a-seul`) n'est pas retenue (réponse du 2026-12-09, sans « seul »). Le nombre d'étapes du
  texte d'accueil et des « N sur M » suit la liste (cinq sans le mode rouge, ci-dessous).
- L'étape 6 n'existe que si le mode nuit rouge (P41.16, `docs/specs/red-night-mode.md`) est codé avant le tuto ; sinon
  le tuto a cinq étapes. Son sous-titre « Met tout l'écran en rouge » est celui de la réponse 2 a ; tous les aperçus du
  menu le portent donc : `t1-a`, `t6`, `t7`, `g-a`, `g-a-seul`, `g-a-2` et `g-b` dans `tuto.html`, `q11-a`, `q16-a` et
  `q16-b` dans `accueil.html` (dans `t7`, `g-a` et `g-a-seul`, la bulle ou le guide le cachent).
- Chaque étape ouvre elle-même son panneau, par l'état de navigation qui existe (menu, Position, Cartes et la fiche
  d'une carte, Traces, « Plus » déplié) ; à la fin, à « Passer le tuto » ou par Retour depuis l'accueil, le tuto referme
  ce qu'il a ouvert. Les étapes 3 et 4 ouvrent la fiche de la **première carte de la pile**, comptée depuis le haut
  (`LayerSheet`) : avec « Rando été », IGN Pentes à 31 %, en haut de la pile et sans limite de zoom
  (`Workspaces.randoEte`, dernière couche de la liste), si bien que la fiche dit « Rando été · 1re carte sur 6 » ;
  OpenStreetMap y est deux fois, jamais en premier. L'aperçu est fait sur cette fiche même : capture
  `fiche-rando-ete-ign-pentes` du 2026-12-09, à la vue du premier lancement (France, zoom 7), où seules IGN Pentes et
  OpenStreetMap sont dessinées (règle 11 ; rapport, § 20).
- **Aperçus auxquels se compare chaque écran codé** : `t0`, `t2`, `t6`, `g-a` et `g-a-2`, retenus par les réponses du
  2026-12-09 (13 a, 14 a, 15 a), et `q16-a` (16 a) ; `t1-a`, `t3`, `t4`, `t5` et `t7`, refaites après ces réponses
  (règle 11, réponse 16 a, captures de la session principale), validées le 2026-12-12 (réponses 19 a et « étapes
  refaites après le 9 décembre : a, oui, c’est bon »). Leurs illustrations ne sont pas celles de l'application : elles
  seront refaites sur l'application codée et montrées avant toute publication (§ 3.4, P41.17.4). Reste à montrer avant
  le code de P41.17.3 : l'aperçu en thème sombre (§ 3.2).
- **Textes** : dans un chemin, « ▸ » est collé à ses voisins par une espace insécable de chaque côté (`\u00A0` dans
  `strings.xml`) : « Réglages ▸ Affichage » ne se coupe jamais à la flèche, même avec « Mode gants » ou un grand texte.
  « 1:25 000 » s'écrit comme l'impression (`PrintFormat.scale`, espace insécable avant « 000 »). Entre un nombre et son
  unité aussi, l'espace est insécable : « 1550 m », « 34 Mo » ne se coupent pas en bout de ligne. Les chaînes actuelles
  ne le font pas toujours (« 50 m à 2 km », `route_zone_resize_hint`) : les textes du tuto le font, les autres se
  reprennent quand leur écran est touché.

### 3.2 La bulle et la mise en avant (question 14, réponse a)

- **Bulle** : carte Material 3, coins de 16 dp, ombre, couleur `surface` du thème, 12 dp des bords (largeur 387 dp sur
  un téléphone de 411 dp, 420 dp au plus) ; en haut l'illustration (387 × 172 dp, rapport 2,25), puis le chemin
  (12 sp, `onSurfaceVariant`), le titre (18 sp, medium), le texte (14 sp, deux ou trois lignes), et au pied « Passer
  le tuto » (bouton texte, à gauche : le libellé dit qu'il ferme tout le tuto, « l'option skip tout » de la réponse 6)
  et « Suivant » (bouton plein, à droite). **La bulle garde la même hauteur à chaque étape** : le texte réserve trois
  lignes (`minLines = 3`), si bien que les boutons ne bougent pas d'une étape à l'autre et qu'une bulle courte ne
  laisse pas voir à moitié la bande d'un panneau (aperçu `t4`). Sur un téléphone, la bulle se pose en haut quand les
  cibles sont dans la moitié basse (étapes 1 à 6), en bas sinon (fin) ; elle ne couvre jamais une cible. Si elle ne
  tient pas (mode gants, grand texte, écran bas), l'illustration est retirée de cette étape.
- **Mise en avant, réponse 14 a (surbrillance)** : voile noir à 60 % sur tout l'écran, barre du bas comprise,
  percé d'un trou arrondi par cible ; un anneau de 3 dp à la couleur turquoise de ToolMap (#5CC9C2) autour de chaque
  trou ; une pastille numérotée (22 dp, turquoise, chiffre pétrole) sur le bord haut de chaque trou, dans l'ordre des
  touchers (l'onglet du bas d'abord). Les flèches (14 b) et le surlignement (14 c) ne sont pas retenus ; leurs
  aperçus, dessinés sur une illustration du SCAN 25, sont sortis du dépôt (règle 11).
- **Gestes** : « Suivant », ou un toucher dans une zone mise en avant, passe à l'étape suivante ; Retour revient à
  l'étape d'avant, et ferme le tuto depuis l'accueil ; « Passer le tuto » le ferme d'un toucher depuis chaque étape.
  Pendant le tuto, les panneaux dessous ne reçoivent pas les touchers (le tuto ne peut pas être cassé par un toucher de
  travers).
- **TalkBack** : la bulle est lue en entier (« Étape 1 sur 6, Menu, puis Imprimer : Imprimer à l'échelle… ») ; les
  zones mises en avant sont décrites ; « Passer le tuto » et « Suivant » sont des boutons ; l'illustration est lue avec
  son crédit (« Illustration : © OpenStreetMap contributors »).
- **Cibles** : chaque élément montré porte `Modifier.tutorialTarget(cible)`, qui inscrit ses bornes à l'écran
  (`onGloballyPositioned`, `boundsInRoot`) ; le tuto attend que les cibles de l'étape soient posées (panneau ouvert,
  animation finie) avant d'afficher trous et bulle. Une cible introuvable (écran trop petit, élément absent) : l'étape
  se montre sans trou, avec son chemin dans la bulle, et le cas se signale (`Problems.report("tutorial.target", …)`).
- **Thèmes** : les aperçus sont en thème clair ; le thème sombre et le mode rouge allumé suivent les couleurs du thème
  (aperçu en thème sombre à montrer avant le code).

### 3.3 Accueil : les cartes conseillées (question 9, réponse c)

Pas de détection du pays : **la France d'office**, « Changer » ouvre la liste des autres pays. La carte touchée
s'affiche aussitôt derrière ; « Rando été » est choisie et affichée dès l'accueil. **« Passer le tuto » garde la carte
affichée** (celle qu'on a touchée, sinon « Rando été ») ; pour retrouver le départ d'aujourd'hui, toucher
« OpenStreetMap ». Table dans `:core` (`RecommendedMaps`), la première carte est « Conseillée » :

| Pays | Conseillée | Autres choix |
|---|---|---|
| France (d'office) | Rando été (favori fourni) | Rando Hiver, IGN Cartes, OpenStreetMap |
| Suisse | Swisstopo Carte nationale (couleur) (`cat-swisstopo-color`) | OpenTopoMap, OpenStreetMap |
| Allemagne | BKG TopPlusOpen (`cat-bkg-topplus`) | OpenTopoMap, OpenStreetMap |
| États-Unis | USGS Topo (`cat-usgs-topo`) | OpenTopoMap, OpenStreetMap |
| Royaume-Uni | OpenTopoMap | Ordnance Survey Outdoor (`cat-os-outdoor`, clé à saisir), OpenStreetMap |
| Autres pays | OpenTopoMap | OpenStreetMap, CyclOSM (`cat-osm-cyclosm`) |

Une carte du catalogue en ligne choisie ici est ajoutée aux cartes comme depuis « Cartes disponibles » ; un favori
s'applique comme depuis la liste des favoris. Hors de France, « Rando été » n'a pas de carte détaillée (l'IGN ne couvre
que la France) : c'est la conséquence de la réponse 9 c, d'où « Changer » toujours visible.

### 3.4 Les illustrations : téléchargées, puis effacées (question 10, réponse c)

- **Six fichiers WebP de 1080 × 480 px**, un par étape, tous sur des cartes libres (réponse 17 a), nommés dans
  `tuto-1` : `illus-imprimer.webp`, `illus-partage.webp`, `illus-altitude.webp`, `illus-couleurs.webp`,
  `illus-croquis.webp`, `illus-rouge.webp`. Qualité 80, sauf `illus-rouge.webp`, **sans perte** : en qualité 80, la
  compression mêlait du vert et du bleu (jusqu'à 45 et 53) aux lettres rouges du crédit et en baissait le contraste
  (contre-essai du 2026-12-09) ; sans perte, l'image n'a que du rouge (vert et bleu à 0). Ceux des aperçus retenus
  (`illus-imprimer-libre`, `illus-partage`, `illus-altitude-pentes`, `illus-couleurs-libre`, `illus-croquis`,
  `illus-rouge` ; réponse 19 a) pèsent 23, 62, 77, 67, 60 et 184 Ko, **≈ 472 Ko en tout** (≈ 465 Ko avec le schéma de la
  neige, `illus-altitude-libre`, 70 Ko, non retenu). L'APK n'en porte aucun.
- **Crédit** : chaque illustration porte celui de ses cartes, dans l'image, en bas à droite, comme le « © OSM » de la
  carte (pastille blanche, texte foncé ; en rouge dans l'illustration du mode rouge, comme ce mode le dessine : lettres
  en R 229, comme `onSurface` sous la matrice, 4,30:1 mesurés dans l'image ; `red-night-mode.md`, § 3.6) : la chaîne
  `copyright` de la source dans `builtin-sources.aqx`, « (c) » écrit « © ». Un changement de fond change donc le crédit
  avec l'image. `TutorialAssets` garde le même texte, que TalkBack lit avec l'illustration.
- **Licences des fonds**, vérifiées par la session principale le 2026-12-09 (sources ci-dessous), et ce que les
  illustrations en gardent après la réponse 17 a :

  | Fond | Illustrations | Crédit écrit | Licence |
  |---|---|---|---|
  | OpenStreetMap | `illus-imprimer-libre` (la page imprimée), `illus-partage`, `illus-couleurs-libre`, `illus-croquis`, `illus-rouge` | « © OpenStreetMap contributors » (`builtin-sources.aqx`, source `osm`) | **libre** : ODbL ; « © OpenStreetMap », avec la mention de l'ODbL et un lien vers openstreetmap.org/copyright : l'image porte le crédit, la mention et le lien vont là où l'application crédite ses cartes (question des licences de toute l'application) |
  | IGN SCAN 25 | aucune : les premières illustrations de l'altitude (sous 1550 m) et des couleurs (dessous), faites dessus, sont sorties du dépôt (règle 11) | « © IGN » (source `ign-scan25`) | **pas libre** pour une image : une image qui le montre demande la « Licence de Reproduction Graphique » de l'IGN (« Conditions de licences » du 21 juillet 2021, modifiées le 26 mars 2026 : data.geopf.fr/annexes/ressources/documentation/conditions-de-licence.pdf), souscrite auprès de l'IGN, avec « © IGN – année d'édition » et « Copie et reproduction interdite ». Le seuil de gratuité est dans le barème annexé à la décision de l'IGN n° 2021-295 du 30 juin 2021 (« Les impressions inférieures à 100 000 dm2 sont gratuites ») : gratuit ne dispense pas de demander la licence ; la note de la FFRandonnée dit de même. La FAQ de l'IGN (ign.fr/institut/faq, « Domaine juridique ») tolère sans licence des images de 1000 × 1000 px au plus, sans géoréférencement, avec « © IGN » et l'année, pour un usage documentaire sans but lucratif : elle est écrite pour cartes.gouv.fr, pas pour une application. La carte elle-même reste dans l'application : la session principale revérifie les conditions de l'IGN (réponse de l'utilisateur, 2026-12-09) |
  | IGN Cartes (la page PDF) | aucune : la première illustration de l'impression, une page IGN, est sortie du dépôt (règle 11) | « © IGN » (source `ign-maps`) | aux grandes échelles, la carte IGN est le SCAN 25 : même licence |
  | Plan IGN | aucune (il n'était que dans la première illustration des couleurs, posé sur le SCAN 25 en « Produit ») | « © IGN » (source `ign-plan`) | données ouvertes de l'IGN (Licence Ouverte Etalab 2.0), non vérifié à part ; compté parmi les cartes libres (« IGN Plan v2 ») par la session principale (`docs/previews/IMAGES-RETIREES.md` de la branche de base, 2026-12-09) |
  | IGN Pentes | les images de P41.17.4 (altitude au-dessus de 1550 m, réponse 19 a ; couleurs en « Produit ») | « IGN » aujourd'hui (source `ign-pentes`) : à compléter, « IGN Pentes © IGN » et la date de mise à jour des données | **libre** : Licence Ouverte Etalab 2.0 (décision n° 2021-295, article 1), servie sans clé par data.geopf.fr/wmts ; la licence demande la source et la date de dernière mise à jour, d'où la date dans le crédit |
  | OpenSnowMap (SnowBase Map) | aucune : la première illustration de l'altitude (au-dessus de 1550 m) est sortie du dépôt | « OpenStreetMap contributors (CC-BY-SA) » (source `OSMSNOWM`), qui ne nomme pas OpenSnowMap | **pas permis pour une illustration** ; la carte ne change pas dans l'application (réponse de l'utilisateur, 2026-12-09) : « Tile use » (opensnowmap.org) ne permet les tuiles de pistes que sur un site, avec « a valid referer », sans téléchargement en masse, crédit « Data (c) www.openstreetmap.org & contributors ODBL and www.opensnowmap.org CC-BY-SA » ; le fond de carte n'est pas partagé (« too demanding in server ressources to be shared easily ») ; le style des pistes est sous CC BY-NC-SA 4.0 (`licence.txt` du dépôt mapnik-opensnowmap.org) |
  | aucun (schémas dessinés) | `illus-altitude-pentes` (les pentes, aux couleurs d'IGN Pentes, 19 a, retenu), `illus-altitude-libre` (la neige, 19 b, non retenu) | « Schéma, sans données de carte » | rien à créditer |

  **Réponse 17 a (2026-12-09) : des cartes libres partout.** Les trois illustrations faites sur le SCAN 25
  (l'impression, l'altitude, aussi sur le fond d'OpenSnowMap, et les couleurs) sont sorties du dépôt, avec les aperçus
  qui les montraient (règle 11 du plan ; l'historique git les garde) ; leurs versions libres les remplacent (planche
  `illus-libres`). Pour les vraies images (P41.17.4), les cartes vérifiées libres : l'altitude sur OpenStreetMap
  partout, IGN Pentes par-dessus au-dessus de 1550 m (réponse 19 a) ; les couleurs sur OpenStreetMap et IGN Pentes en
  « Produit ». OpenTopoMap, nommée aussi par la session principale, n'a pas été vérifiée. Les crédits de
  `builtin-sources.aqx` (celui d'OpenSnowMap ne le nomme pas, celui d'IGN Pentes n'a pas de date) relèvent des licences
  de toute l'application, que suit la session principale.
- **Les illustrations des aperçus** : l'impression sur la page OpenStreetMap imprimée par ToolMap pour P37 ; les
  couleurs sur OpenStreetMap, seule puis teintée par « Teinter » (orange, 50 %) : une seule carte, alors que l'étape dit
  « Superposez deux cartes », les serveurs de cartes n'étant pas joignables depuis la session de conception (deux cartes
  libres en « Produit » à P41.17.4) ; l'altitude en schéma dessiné : les pentes au-dessus de 1550 m (réponse 19 a), dont
  la vraie image sur des cartes libres se fera à P41.17.4 (le schéma de la neige, 19 b, n'est pas retenu : aucune carte
  libre de ToolMap ne montre la neige) ; le partage, le croquis et le mode rouge sur OpenStreetMap.
- **Où** : une publication GitHub fixe, `tuto-1`, du dépôt `JRRocks/ToolMap`
  (`https://github.com/JRRocks/ToolMap/releases/download/tuto-1/<fichier>`). **`tuto-1` n'est créée qu'après le « oui »
  de l'utilisateur sur les six images refaites (réponse 19 a) et son feu vert pour la publication** : elle est sur le
  dépôt public et toutes les installations la lisent. Créée une fois, à la main, par la session qui code (`gh release
  create tuto-1 <les six fichiers> --prerelease --latest=false`), jamais par la CI. Vérifié dans le code : l'étape
  « Publish the Android release » de `.github/workflows/ci.yml` n'efface que des publications `android-*` (et jamais la
  passerelle `android-0.4.231`), et la recherche de mises à jour ne lit que `android-` et `debug-`
  (`AppUpdate.APK_TAGS`). **`--prerelease --latest=false` sont obligatoires** : sans eux, GitHub pourrait faire de
  `tuto-1` la « dernière » publication, et le lien fixe de « Partager l'app » (`releases/latest/download/ToolMap.apk`,
  ADR-137) ne trouverait plus l'APK.
- **Changer une illustration** : publier `tuto-2` (puis `tuto-3`…), avec le même accord de l'utilisateur, et changer les
  empreintes du code. **Ce qui se passe quand les `tuto-N` s'accumulent** : la CI n'en efface aucune ; la recherche de
  mises à jour ne lit que les 10 publications les plus récentes (`GitHubReleases.API_URL`, `per_page=10`), puis n'y
  garde que `android-` et `debug-`. Chaque nouvelle version publiée par la CI passe devant toutes les `tuto-N` déjà là :
  une `tuto-N` ne précède l'APK que de sa création à la version suivante, et il en faudrait dix créées d'affilée pour
  sortir la dernière `android-` de la liste lue. Règles : une `tuto-N` se crée dans la session qui pousse le code qui la
  lit, une à la fois ; une `tuto-N` qu'aucune des deux versions gardées par la CI ne lit plus peut s'effacer
  (`gh release delete tuto-N --cleanup-tag --yes`) : une version plus ancienne installée ensuite (archive du Drive, par
  exemple) fait alors son tuto sans images, sans message, et l'échec se signale comme prévu (`tutorial.download`).
- **Quand** : dès que l'accueil s'affiche, dans l'ordre des étapes, un fichier à la fois, par le client OkHttp de
  l'application ; délai de 10 s par fichier.
- **Contrôle** : taille et SHA-256 de chaque fichier écrits dans `:core` (`TutorialAssets`). Un fichier tronqué, une
  erreur réseau ou un délai dépassé : `Problems.expected("tutorial.download", e)`, l'étape se fait sans image. Une
  taille juste mais une empreinte fausse est un défaut de publication : `Problems.report("tutorial.asset", …)` (ticket),
  le fichier est effacé et l'étape se fait sans image.
- **Affichage** : une étape dont l'image est là la montre. Si son fichier est en cours, la place de l'image garde sa
  taille, fond `surfaceVariant` et fine barre de progression ; s'il n'est pas arrivé 5 s après l'ouverture de l'étape,
  la bulle se montre sans image (aperçu `g-b`), sans message. Sans réseau, tout le tuto se fait ainsi.
- **Effacement** : le dossier `cacheDir/tuto/` est effacé à « Terminer », à « Passer le tuto », et à tout lancement qui
  ne montre pas le tuto (reste d'un tuto interrompu). Il ne reste rien du tuto que le drapeau `welcomeSeen` des
  réglages.

### 3.5 Qui voit le tuto (question 11, réponse a)

- Seulement après une **première installation** : `PackageInfo.firstInstallTime == lastUpdateTime` au premier démarrage
  d'une version qui a le tuto, et le drapeau `welcomeSeen` des réglages encore faux. Une mise à jour ne le montre pas ;
  une désinstallation suivie d'une nouvelle installation le montre de nouveau (vérifié sur l'émulateur par la session
  principale, 2026-12-08 : les deux dates sont égales après une installation neuve, seule `lastUpdateTime` change après
  une mise à jour).
- `welcomeSeen` passe à vrai **dès que l'accueil s'affiche** : un tuto interrompu (application fermée, plantage) ne
  revient pas en boucle ; le petit guide reste.
- **« Guide des fonctions »** dans « Plus », sous « Nouveautés » (réponses 11 a et 16 a ; aperçus `q16-a`, `t7`) :
  icône de livre (Material « menu_book », pleine comme les autres icônes du menu), sous-titre « Impression, partage,
  altitude, croquis… ». Elle ouvre le petit guide (§ 4), jamais le tuto illustré. « Revoir l'accueil » (16 c, `q11-a`)
  et « Revoir le guide » (16 b, `q16-b`) ne sont pas retenus. La fin du tuto dit « Menu ▸ Plus ▸ Guide des
  fonctions ».

## 4. Le petit guide permanent (question 10, réponse a ; question 15, réponse a)

Dessiné par le code, sans image ni téléchargement, avec les textes du tuto, et ouvert par « Guide des fonctions » :

- **Réponse 15 a : la page « Où est quoi »** (aperçus `g-a`, `g-a-2`) : un panneau comme le menu (12 dp des bords,
  coins de 20 dp, au-dessus de la barre), bandeau « Guide », sous-titre « Où trouver ce que ToolMap ajoute » (réponse
  13 a, sans « seul » ; la variante `g-a-seul` n'est pas retenue), ✕ ; une ligne par fonction (icône, titre, chemin,
  chevron) ; en pied : « Touchez une ligne : ToolMap ouvre le bon panneau et vous montre où toucher. » Une ligne
  touchée ferme le guide et joue son étape seule : panneau ouvert, mise en avant (la surbrillance de la réponse 14 a),
  bulle sans image avec « Guide » (retour à la liste) et « OK » (ferme).
- 15 b, le tour du premier lancement refait sans illustrations, n'est pas retenu ; son aperçu `g-b` reste celui du tuto
  quand les illustrations n'ont pas pu se télécharger (§ 3.4).

## 5. Ce qui n'est plus prévu

- Les trois panneaux de l'ancien accueil (question 6, aucune forme retenue) : choix du pays par le réseau ou la SIM
  (réponse 9 c), autorisations expliquées, zone hors ligne autour de soi (réponses 7 et 8 : sans objet).
- Les mesures du code d'écrans comparables (2026-12-08) restent valables pour le petit guide : ≈ 40 à 80 Ko de code et
  ≈ 3 Ko de textes, soit 0,05 à 0,1 % de l'APK de release (83,2 Mo). Un APK installé ne peut pas être modifié par
  l'application : seuls les fichiers téléchargés après l'installation peuvent s'effacer, d'où les illustrations hors de
  l'APK.

## 6. Découpage proposé

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.17.1 | `:core` : `RecommendedMaps` (table du § 3.3, France d'office), `TutorialSteps` (les six étapes de la réponse 13 a, textes, dont l'exemple de l'étape 3 de la réponse 19 a, cibles, ordre), `TutorialAssets` (noms, tailles, SHA-256), drapeau `welcomeSeen` | Tests JVM : la France donne « Rando été » d'abord, un pays de la liste « Changer » sa carte conseillée ; sans le mode rouge, cinq étapes et « cinq étapes » dans le texte ; un ancien fichier de réglages se relit |
| P41.17.2 | `:app` : détection de la première installation, accueil (cartes, « Changer », « Passer le tuto », « Faire le tour ») | Montré après une première installation, pas après une mise à jour (test Robolectric des deux cas) ; « Passer le tuto » garde la carte affichée ; captures de l'émulateur à côté de l'aperçu validé |
| P41.17.3 | Tuto : voile et trous (surbrillance, réponse 14 a), bulle de hauteur fixe, `Modifier.tutorialTarget`, panneaux ouverts par le tuto et refermés, Retour, « Passer le tuto », toucher dans une zone mise en avant | Test Robolectric : chaque étape ouvre son panneau et trouve ses cibles ; « Passer le tuto » ferme depuis chaque étape et referme les panneaux ; Retour revient d'une étape ; la bulle a la même hauteur à chaque étape ; un chemin ne se coupe pas à « ▸ » en mode gants ; aperçu en thème sombre validé ; captures de l'émulateur à côté des aperçus validés |
| P41.17.4 | Illustrations : les six images refaites sur l'application codée, sur des cartes libres (réponse 17 a ; réponse 19 a : l'altitude sur OpenStreetMap partout, IGN Pentes par-dessus au-dessus de 1550 m, sur un réglage posé pour l'image, aucun favori ne réglant IGN Pentes ainsi ; les couleurs sur deux cartes libres en « Produit », OpenStreetMap et IGN Pentes ; rien du SCAN 25 ni d'OpenSnowMap, règle 11) (captures de l'émulateur **réglé en français**, 1080 × 480, WebP 80, `illus-rouge` sans perte, crédit des cartes en bas à droite selon les licences du § 3.4, IGN Pentes avec la date de ses données ; pour l'impression, une page faite en français et une règle à l'échelle de la page : 1 cm de règle pour 1 cm de page) ; puis, **seulement après le « oui » de l'utilisateur sur ces images refaites et son feu vert pour la publication**, publication `tuto-1` (`--prerelease --latest=false`) ; téléchargement, contrôle, affichage, effacement | Images montrées à l'utilisateur et acceptées avant la publication (consigné au journal) ; dates et nombres des images au format français ; tests avec un serveur HTTP de test (OkHttp `MockWebServer`) : fichiers pris dans l'ordre, empreinte fausse refusée et signalée, échec réseau sans message et signalé comme prévu, dossier effacé à la fin, à « Passer le tuto » et au lancement suivant ; la recherche de mises à jour trouve l'APK quand `tuto-1` est la publication la plus récente (réponse d'API de test) ; après publication, `releases/latest/download/ToolMap.apk` donne toujours l'APK |
| P41.17.5 | Petit guide (la page « Où est quoi », réponse 15 a), sa ligne « Guide des fonctions » dans « Plus » (réponse 16 a), `ui-index.md`, texte des Nouveautés | Captures de l'émulateur à côté des aperçus validés |
| P41.17.6 | Essai par l'utilisateur : installation par « Partager l'app » sur un autre téléphone, tuto parcouru avec et sans réseau, guide rouvert | Consigné au journal |

## 7. Constat en passant

« Enregistrer une zone » (`maps/MapsViewModel.areaRows`, `ZoneStrips.span`) coche chaque carte visible de la pile et
l'enregistre de son premier zoom jusqu'au zoom choisi, sans tenir compte des plages d'affichage d'un favori multi-zoom :
avec « Rando été », OpenStreetMap, OpenTopoMap, les photos aériennes et les pentes partent toutes aux zooms 0 à 16, alors
qu'elles ne s'affichent qu'à quelques zooms (4268 tuiles au lieu de 1698 pour un carré de 10 km de côté à Chamonix).
L'utilisateur peut décocher des cartes, mais ne voit pas ce que chacune apporte. À montrer en aperçu et à décider à part
(ce n'est pas demandé par A12).

## 8. Décisions d'architecture proposées (à numéroter par la session principale)

1. Le tuto est dessiné par Compose par-dessus les vrais écrans : il ouvre lui-même les panneaux par l'état de navigation
   existant, et les éléments montrés se déclarent par un modificateur (`tutorialTarget`) ; aucun écran nouveau.
2. Les illustrations ne sont pas dans l'APK : publication GitHub fixe `tuto-1` (pré-publication, jamais « dernière »,
   ignorée par la recherche de mises à jour), créée seulement après l'accord de l'utilisateur sur ses images, fichiers
   contrôlés par taille et SHA-256 écrits dans le code, gardés dans `cacheDir/tuto` le temps du tuto, puis effacés ;
   chaque image porte le crédit de ses cartes.
3. Le tuto n'est montré qu'après une première installation (`firstInstallTime == lastUpdateTime`) et tant que
   `welcomeSeen` est faux ; `welcomeSeen` passe à vrai dès l'accueil.
4. Les cartes conseillées partent de la France, sans détection du pays ; les autres pays sont sous « Changer ».
5. Le petit guide permanent est dessiné par le code, sans image ni téléchargement, et partage les textes du tuto.
