# Tuto du premier lancement et petit guide (P41.17, proposition A12)

> Conception du 2026-12-08, session cloud (branche `claude/wonderful-sagan-hkhxqz`), reprise le 2026-12-09 après les
> contre-essais de la session principale (rapport, § 17 et § 18). Réponses de l'utilisateur du 2026-12-08 aux questions
> 6 à 11 reçues (`docs/previews/p41-interface/questions.md`, écrites mot pour mot sous chaque question) : **la
> conception retenue est décrite ici** ; cinq choix restent ouverts, **questions 13 à 17, en attente** (13 : les
> fonctions et la phrase qui les annonce ; 14 : la mise en avant ; 15 : le petit guide ; 16 : le nom de sa ligne dans
> « Plus » ; 17 : les cartes des illustrations). Aperçus : `docs/previews/p41-interface/tuto.html` (images `img/t0.png`
> à `img/t7.png`, `img/t0-seul.png`, `img/g-*.png`, illustrations `img/illus-*.webp`, planche des variantes libres
> `img/illus-libres.png`) ; `accueil.html` : la ligne de « Plus » (`q11-a`, `q16-a`, `q16-b`) et l'ancien accueil
> (images `q6-*`, non retenu). Rien n'est codé ; chaque écran repasse par un aperçu validé avant le code. Rapport :
> `docs/previews/p41-interface/rapport.md`, § 16 à § 18.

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

Ce qui en découle : au premier lancement, un **tuto guidé** des fonctions propres à ToolMap, illustré par des images
**téléchargées puis effacées** ; ensuite, un **petit guide permanent dessiné par le code**, sans image, rouvert par la
ligne « Revoir l'accueil » de « Plus » (son nom : question 16). Le tuto ne demande aucune autorisation et n'enregistre
aucune zone (questions 7 et 8 sans objet ; la question 8 n'est pas reposée, puisque aucune étape n'enregistre de zone).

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
| Accueil (`t0`, `t0-seul`) | rien : la carte | — (voile léger, 40 %) | « Bienvenue dans ToolMap » · « Choisissez votre carte, puis faites le tour de ce que ToolMap ajoute : six étapes, une minute. » (conseillée ; ou « …de ce que ToolMap est seul à faire… », question 13) · cartes conseillées (§ 3.3) · **Passer le tuto** / **Faire le tour** | aucune |
| 1 (`t1-a`) | le menu | onglet Menu, tuile Imprimer | « 1 sur 6 · Menu ▸ Imprimer » · « Imprimer à l'échelle » · « Un PDF à 1:25 000 qui se mesure à la règle, comme une carte papier, avec grille, nord et légende. » | `illus-imprimer` |
| 2 (`t2`) | Position | onglet Position, ligne « Partage de position » | « 2 sur 6 · Position ▸ Partage de position » · « Partager sa position » · « Voyez votre groupe sur la carte, chiffré de bout en bout et sans compte ; alertez-le d'un appui long. » | `illus-partage` |
| 3 (`t3`) | Cartes, fiche de la première carte de la pile | onglet Cartes, ligne « Conditions d'affichage » | « 3 sur 6 · Cartes ▸ une carte ▸ Conditions d'affichage » · « Cartes selon l'altitude » · « Une carte peut ne s'afficher qu'au-dessus d'une altitude, la neige dès 1550 m par exemple, ou qu'à certains zooms. » | `illus-altitude` |
| 4 (`t4`) | la même fiche | onglet Cartes, ligne « Couleurs » | « 4 sur 6 · Cartes ▸ une carte ▸ Couleurs » · « Mélanger les cartes » · « Superposez deux cartes comme des calques de dessin : fusion, teinte, contraste. » | `illus-couleurs` |
| 5 (`t5`) | Traces | onglet Traces, tuile « Croquis » | « 5 sur 6 · Traces ▸ Croquis » · « Croquis » · « Dessinez à main levée sur la carte : un passage, une zone, une idée. Le trait reste attaché au terrain. » | `illus-croquis` |
| 6 (`t6`) | le menu | onglet Menu, ligne « Mode nuit » | « 6 sur 6 · Menu ▸ Mode nuit » · « Mode nuit rouge » · « Tout l'écran en rouge, pour garder la vision de nuit. La carte seule assombrie se choisit dans Réglages ▸ Affichage. » | `illus-rouge` |
| Fin (`t7`) | le menu, « Plus » déplié | onglet Menu, ligne « Plus », ligne « Revoir l'accueil » (nom : question 16) | « Menu ▸ Plus ▸ Revoir l'accueil » · « C'est tout ! » · « Si vous oubliez où est une fonction, le guide reste ici, à tout moment. » · **Terminer** | aucune |

- Les fonctions et leur ordre suivent la **question 13** (a, conseillé : ces six ; b : impression, partage, altitude ;
  c : les six et l'assistant d'ajout de carte). Le nombre d'étapes du texte d'accueil et des « N sur M » suit la liste
  retenue. La phrase qui les annonce aussi : « ce que ToolMap ajoute » (conseillée, `t0` ; dans le guide, « Où trouver
  ce que ToolMap ajoute », `g-a`) n'affirme rien ; « ce que ToolMap est seul à faire » (variante « seul », `t0-seul` ;
  dans le guide, « Où sont les fonctions propres à ToolMap », `g-a-seul`) suppose que l'utilisateur confirme que ces
  fonctions manquent à AlpineQuest, ce que la session n'a pas pu vérifier pour l'altitude, la fusion, le croquis et le
  rouge (rapport, § 16.4).
- L'étape 6 n'existe que si le mode nuit rouge (P41.16, `docs/specs/red-night-mode.md`) est codé avant le tuto ; sinon
  le tuto a cinq étapes. Son sous-titre « Met tout l'écran en rouge » est celui de la réponse 2 a ; tous les aperçus du
  menu le portent donc : `t1-*`, `t6`, `t7`, `g-a`, `g-a-seul`, `g-a-2` et `g-b` dans `tuto.html`, `q11-a`, `q16-a` et
  `q16-b` dans `accueil.html` (dans `t7`, `g-a` et `g-a-seul`, la bulle ou le guide le cachent).
- Chaque étape ouvre elle-même son panneau, par l'état de navigation qui existe (menu, Position, Cartes et la fiche
  d'une carte, Traces, « Plus » déplié) ; à la fin, à « Passer le tuto » ou par Retour depuis l'accueil, le tuto referme
  ce qu'il a ouvert. Les étapes 3 et 4 ouvrent la fiche de la **première carte de la pile**, comptée depuis le haut
  (`LayerSheet`) : avec « Rando été », IGN Pentes à 31 %, en haut de la pile et sans limite de zoom
  (`Workspaces.randoEte`, dernière couche de la liste), si bien que la fiche dit « Rando été · 1re carte sur 6 » ;
  OpenStreetMap y est deux fois, jamais en premier. L'aperçu est fait sur une fiche de « Rando Hiver »
  (« 1re carte sur 5 »), où IGN Pentes est aussi en haut.
- **Textes** : dans un chemin, « ▸ » est collé à ses voisins par une espace insécable de chaque côté (`\u00A0` dans
  `strings.xml`) : « Réglages ▸ Affichage » ne se coupe jamais à la flèche, même avec « Mode gants » ou un grand texte.
  « 1:25 000 » s'écrit comme l'impression (`PrintFormat.scale`, espace insécable avant « 000 »). Entre un nombre et son
  unité aussi, l'espace est insécable : « 1550 m », « 34 Mo » ne se coupent pas en bout de ligne. Les chaînes actuelles
  ne le font pas toujours (« 50 m à 2 km », `route_zone_resize_hint`) : les textes du tuto le font, les autres se
  reprennent quand leur écran est touché.

### 3.2 La bulle et la mise en avant (question 14)

- **Bulle** : carte Material 3, coins de 16 dp, ombre, couleur `surface` du thème, 12 dp des bords (largeur 387 dp sur
  un téléphone de 411 dp, 420 dp au plus) ; en haut l'illustration (387 × 172 dp, rapport 2,25), puis le chemin
  (12 sp, `onSurfaceVariant`), le titre (18 sp, medium), le texte (14 sp, deux ou trois lignes), et au pied « Passer
  le tuto » (bouton texte, à gauche : le libellé dit qu'il ferme tout le tuto, « l'option skip tout » de la réponse 6)
  et « Suivant » (bouton plein, à droite). **La bulle garde la même hauteur à chaque étape** : le texte réserve trois
  lignes (`minLines = 3`), si bien que les boutons ne bougent pas d'une étape à l'autre et qu'une bulle courte ne
  laisse pas voir à moitié la bande d'un panneau (aperçu `t4`). Sur un téléphone, la bulle se pose en haut quand les
  cibles sont dans la moitié basse (étapes 1 à 6), en bas sinon (fin) ; elle ne couvre jamais une cible. Si elle ne
  tient pas (mode gants, grand texte, écran bas), l'illustration est retirée de cette étape.
- **Mise en avant, forme conseillée 14 a (surbrillance)** : voile noir à 60 % sur tout l'écran, barre du bas comprise,
  percé d'un trou arrondi par cible ; un anneau de 3 dp à la couleur turquoise de ToolMap (#5CC9C2) autour de chaque
  trou ; une pastille numérotée (22 dp, turquoise, chiffre pétrole) sur le bord haut de chaque trou, dans l'ordre des
  touchers (l'onglet du bas d'abord). Variantes : 14 b, flèches numérotées depuis la bulle, sans voile ; 14 c, bande
  jaune de surligneur sur le nom de la cible et trait jaune sous l'onglet, sans voile.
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

- **Six fichiers WebP de 1080 × 480 px**, un par étape : `illus-imprimer.webp`, `illus-partage.webp`,
  `illus-altitude.webp`, `illus-couleurs.webp`, `illus-croquis.webp`, `illus-rouge.webp`. Qualité 80, sauf
  `illus-rouge.webp`, **sans perte** : en qualité 80, la compression mêlait du vert et du bleu (jusqu'à 45 et 53) aux
  lettres rouges du crédit et en baissait le contraste (contre-essai du 2026-12-09) ; sans perte, l'image n'a que du
  rouge (vert et bleu à 0). Ceux des aperçus pèsent 54, 62, 124, 68, 60 et 184 Ko, **≈ 551 Ko en tout** ; avec les
  variantes libres de la question 17 (23, 70 et 67 Ko pour l'impression, l'altitude et les couleurs), ≈ 465 Ko. L'APK
  n'en porte aucun.
- **Crédit** : chaque illustration porte celui de ses cartes, dans l'image, en bas à droite, comme le « © OSM » de la
  carte (pastille blanche, texte foncé ; en rouge dans l'illustration du mode rouge, comme ce mode le dessine : lettres
  en R 229, comme `onSurface` sous la matrice, 4,30:1 mesurés dans l'image ; `red-night-mode.md`, § 3.6) : la chaîne
  `copyright` de la source dans `builtin-sources.aqx`, « (c) » écrit « © ». Un changement de fond change donc le crédit
  avec l'image. `TutorialAssets` garde le même texte, que TalkBack lit avec l'illustration.
- **Licences des fonds**, vérifiées par la session principale le 2026-12-09 (sources ci-dessous) :

  | Fond | Illustrations | Crédit écrit | Licence |
  |---|---|---|---|
  | OpenStreetMap | `illus-partage`, `illus-croquis`, `illus-rouge` ; variantes libres `illus-imprimer-libre`, `illus-couleurs-libre` | « © OpenStreetMap contributors » (`builtin-sources.aqx`, source `osm`) | **libre** : ODbL ; « © OpenStreetMap », avec la mention de l'ODbL et un lien vers openstreetmap.org/copyright : l'image porte le crédit, la mention et le lien vont là où l'application crédite ses cartes (question des licences de toute l'application) |
  | IGN SCAN 25 | `illus-altitude` (sous 1550 m), `illus-couleurs` (dessous) | « © IGN » (source `ign-scan25`) | **pas libre** : une image qui le montre demande la « Licence de Reproduction Graphique » de l'IGN (« Conditions de licences » du 21 juillet 2021, modifiées le 26 mars 2026 : data.geopf.fr/annexes/ressources/documentation/conditions-de-licence.pdf), souscrite auprès de l'IGN, avec « © IGN – année d'édition » et « Copie et reproduction interdite ». Le seuil de gratuité est dans le barème annexé à la décision de l'IGN n° 2021-295 du 30 juin 2021 (« Les impressions inférieures à 100 000 dm2 sont gratuites ») : gratuit ne dispense pas de demander la licence ; la note de la FFRandonnée dit de même. La FAQ de l'IGN (ign.fr/institut/faq, « Domaine juridique ») tolère sans licence des images de 1000 × 1000 px au plus, sans géoréférencement, avec « © IGN » et l'année, pour un usage documentaire sans but lucratif : elle est écrite pour cartes.gouv.fr, pas pour une application |
  | IGN Cartes (la page PDF) | `illus-imprimer` | « © IGN » (source `ign-maps`) | aux grandes échelles, la carte IGN est le SCAN 25 : même licence |
  | Plan IGN | `illus-couleurs` (dessus, en « Produit ») | « © IGN » (source `ign-plan`) | données ouvertes de l'IGN (Licence Ouverte Etalab 2.0), non vérifié à part ; l'image demande de toute façon le SCAN 25 |
  | IGN Pentes | variantes libres de P41.17.4 (altitude au-dessus de 1550 m, couleurs en « Produit ») | « IGN » aujourd'hui (source `ign-pentes`) : à compléter, « IGN Pentes © IGN » et la date de mise à jour des données | **libre** : Licence Ouverte Etalab 2.0 (décision n° 2021-295, article 1), servie sans clé par data.geopf.fr/wmts ; la licence demande la source et la date de dernière mise à jour, d'où la date dans le crédit |
  | OpenSnowMap (SnowBase Map) | `illus-altitude` (au-dessus de 1550 m) | « OpenStreetMap contributors (CC-BY-SA) » (source `OSMSNOWM`), qui ne nomme pas OpenSnowMap | **pas permis ici** : « Tile use » (opensnowmap.org) ne permet les tuiles de pistes que sur un site, avec « a valid referer », sans téléchargement en masse, crédit « Data (c) www.openstreetmap.org & contributors ODBL and www.opensnowmap.org CC-BY-SA » ; le fond de carte n'est pas partagé (« too demanding in server ressources to be shared easily ») ; le style des pistes est sous CC BY-NC-SA 4.0 (`licence.txt` du dépôt mapnik-opensnowmap.org) |
  | aucun (schéma dessiné) | `illus-altitude-libre` | « Schéma, sans données de carte » | rien à créditer |

  **Conséquence (question 17 b)** : les illustrations sur le SCAN 25 (`illus-imprimer`, `illus-altitude`,
  `illus-couleurs`) ou sur le fond d'OpenSnowMap (`illus-altitude`) ne peuvent pas être publiées dans `tuto-1` sans
  l'accord de l'IGN ou de l'auteur d'OpenSnowMap. La session principale a posé à l'utilisateur la question des licences
  pour toute l'application (les crédits de `builtin-sources.aqx` en font partie : celui d'OpenSnowMap ne le nomme pas,
  celui d'IGN Pentes n'a pas de date). Pour les vraies variantes libres (P41.17.4), les cartes vérifiées libres :
  l'altitude sur OpenStreetMap sous 1550 m et IGN Pentes au-dessus ; les couleurs sur OpenStreetMap et IGN Pentes en
  « Produit ». OpenTopoMap, nommée aussi par la session principale, n'a pas été vérifiée.
- **Fonds libres (question 17)** : d'ici la réponse de l'utilisateur, chaque illustration au SCAN 25, au Plan IGN ou à
  OpenSnowMap a sa variante sur une carte libre (planche `illus-libres`) : l'impression sur la page OpenStreetMap
  imprimée par ToolMap pour P37 ; les couleurs sur OpenStreetMap, seule puis teintée par « Teinter » (orange, 50 %) :
  une seule carte, alors que l'étape dit « Superposez deux cartes », les serveurs de cartes n'étant pas joignables
  depuis la session de conception (deux cartes libres en « Produit » à P41.17.4) ; l'altitude en schéma dessiné, la
  vraie image sur des cartes libres se faisant à P41.17.4. Les trois autres illustrations sont déjà sur OpenStreetMap.
- **Où** : une publication GitHub fixe, `tuto-1`, du dépôt `JRRocks/ToolMap`
  (`https://github.com/JRRocks/ToolMap/releases/download/tuto-1/<fichier>`). **`tuto-1` n'est créée qu'après le « oui »
  de l'utilisateur sur les six images refaites et son feu vert pour la publication** : elle est sur le dépôt public et
  toutes les installations la lisent. Créée une fois, à la main, par la session qui code
  (`gh release create tuto-1 <les six fichiers> --prerelease --latest=false`), jamais par la CI. Vérifié dans le code :
  l'étape « Publish the Android release » de `.github/workflows/ci.yml` n'efface que des publications `android-*` (et
  jamais la passerelle `android-0.4.231`), et la recherche de mises à jour ne lit que `android-` et `debug-`
  (`AppUpdate.APK_TAGS`). **`--prerelease --latest=false` sont obligatoires** : sans eux, GitHub pourrait faire de
  `tuto-1` la « dernière » publication, et le lien fixe de « Partager l'app »
  (`releases/latest/download/ToolMap.apk`, ADR-137) ne trouverait plus l'APK.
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
- « Revoir l'accueil » dans « Plus », sous « Nouveautés » (aperçus `q11-a`, `t7`) : icône de relecture, sous-titre
  « Impression, partage, altitude, croquis… ». Il ouvre le petit guide (§ 4), jamais le tuto illustré. Son nom, choisi
  à la réponse 11 quand la ligne rouvrait l'accueil, est reposé à la **question 16** : a (conseillé) « Guide des
  fonctions », icône de livre (`q16-a`) ; b « Revoir le guide » (`q16-b`) ; c garder « Revoir l'accueil » (`q11-a`).
  Le chemin de la fin du tuto (`t7`) et les légendes suivent le nom retenu.

## 4. Le petit guide permanent (question 10, réponse a ; question 15)

Dessiné par le code, sans image ni téléchargement, avec les textes du tuto. Deux formes proposées :

- **15 a (conseillé) : une page « Où est quoi »** (aperçus `g-a`, `g-a-seul`, `g-a-2`) : un panneau comme le menu (12 dp
  des bords, coins de 20 dp, au-dessus de la barre), bandeau « Guide », sous-titre « Où trouver ce que ToolMap ajoute »
  (conseillé, `g-a`) ou « Où sont les fonctions propres à ToolMap » (variante « seul » de la question 13, `g-a-seul`),
  ✕ ; une ligne par fonction (icône, titre, chemin, chevron) ; en pied : « Touchez une ligne : ToolMap ouvre le bon
  panneau et vous montre où toucher. » Une ligne touchée ferme le guide et joue son étape seule : panneau ouvert, mise
  en avant, bulle sans image avec « Guide » (retour à la liste) et « OK » (ferme).
- 15 b : le tour du premier lancement, refait sans illustrations et sans l'accueil (aperçu `g-b`).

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
| P41.17.1 | `:core` : `RecommendedMaps` (table du § 3.3, France d'office), `TutorialSteps` (étapes de la question 13, textes, cibles, ordre), `TutorialAssets` (noms, tailles, SHA-256), drapeau `welcomeSeen` | Tests JVM : la France donne « Rando été » d'abord, un pays de la liste « Changer » sa carte conseillée ; sans le mode rouge, cinq étapes et « cinq étapes » dans le texte ; un ancien fichier de réglages se relit |
| P41.17.2 | `:app` : détection de la première installation, accueil (cartes, « Changer », « Passer le tuto », « Faire le tour ») | Montré après une première installation, pas après une mise à jour (test Robolectric des deux cas) ; « Passer le tuto » garde la carte affichée ; captures de l'émulateur à côté de l'aperçu validé |
| P41.17.3 | Tuto : voile et trous (forme de la question 14), bulle de hauteur fixe, `Modifier.tutorialTarget`, panneaux ouverts par le tuto et refermés, Retour, « Passer le tuto », toucher dans une zone mise en avant | Test Robolectric : chaque étape ouvre son panneau et trouve ses cibles ; « Passer le tuto » ferme depuis chaque étape et referme les panneaux ; Retour revient d'une étape ; la bulle a la même hauteur à chaque étape ; un chemin ne se coupe pas à « ▸ » en mode gants ; aperçu en thème sombre validé ; captures de l'émulateur à côté des aperçus validés |
| P41.17.4 | Illustrations : six images refaites sur l'application codée, avec les cartes de la réponse 17 (en 17 a : l'altitude sur OpenStreetMap et IGN Pentes, les couleurs sur deux cartes libres en « Produit », OpenStreetMap et IGN Pentes ; en 17 b : rien du SCAN 25 ni d'OpenSnowMap sans l'accord écrit de l'IGN ou de l'auteur d'OpenSnowMap, consigné au journal) (captures de l'émulateur **réglé en français**, 1080 × 480, WebP 80, `illus-rouge` sans perte, crédit des cartes en bas à droite selon les licences du § 3.4, IGN Pentes avec la date de ses données ; pour l'impression, une page faite en français et une règle à l'échelle de la page : 1 cm de règle pour 1 cm de page) ; puis, **seulement après le « oui » de l'utilisateur sur les six images refaites et son feu vert pour la publication**, publication `tuto-1` (`--prerelease --latest=false`) ; téléchargement, contrôle, affichage, effacement | Images montrées à l'utilisateur et acceptées avant la publication (consigné au journal) ; dates et nombres des images au format français ; tests avec un serveur HTTP de test (OkHttp `MockWebServer`) : fichiers pris dans l'ordre, empreinte fausse refusée et signalée, échec réseau sans message et signalé comme prévu, dossier effacé à la fin, à « Passer le tuto » et au lancement suivant ; la recherche de mises à jour trouve l'APK quand `tuto-1` est la publication la plus récente (réponse d'API de test) ; après publication, `releases/latest/download/ToolMap.apk` donne toujours l'APK |
| P41.17.5 | Petit guide (forme de la question 15), sa ligne dans « Plus » (nom de la question 16), `ui-index.md`, texte des Nouveautés | Captures de l'émulateur à côté des aperçus validés |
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
