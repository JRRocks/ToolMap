# Tuto du premier lancement et petit guide (P41.17, proposition A12)

> Conception du 2026-12-08, session cloud (branche `claude/wonderful-sagan-hkhxqz`). Réponses de l'utilisateur du
> 2026-12-08 aux questions 6 à 11 reçues (`docs/previews/p41-interface/questions.md`, écrites mot pour mot sous chaque
> question) : **la conception retenue est décrite ici** ; trois choix restent ouverts, **questions 13 à 15, en attente**.
> Aperçus : `docs/previews/p41-interface/tuto.html` (images `img/t0.png` à `img/t7.png`, `img/g-*.png`, illustrations
> `img/illus-*.webp`) ; l'ancien accueil (`accueil.html`, images `q6-*`) n'est pas retenu. Rien n'est codé ; chaque
> écran repasse par un aperçu validé avant le code. Rapport : `docs/previews/p41-interface/rapport.md`, § 16.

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
**téléchargées puis effacées** ; ensuite, un **petit guide permanent dessiné par le code**, sans image, rouvert par
« Revoir l'accueil ». Le tuto ne demande aucune autorisation et n'enregistre aucune zone (questions 7 et 8 sans objet ;
la question 8 n'est pas reposée, puisque aucune étape n'enregistre de zone).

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
| Accueil (`t0`) | rien : la carte | — (voile léger, 40 %) | « Bienvenue dans ToolMap » · « Choisissez votre carte, puis faites le tour de ce que ToolMap est seul à faire : six étapes, une minute. » · cartes conseillées (§ 3.3) · **Passer** / **Faire le tour** | aucune |
| 1 (`t1-a`) | le menu | onglet Menu, tuile Imprimer | « 1 sur 6 · Menu ▸ Imprimer » · « Imprimer à l'échelle » · « Un PDF à 1:25 000 qui se mesure à la règle, comme une carte papier, avec grille, nord et légende. » | `illus-imprimer` |
| 2 (`t2`) | Position | onglet Position, ligne « Partage de position » | « 2 sur 6 · Position ▸ Partage de position » · « Partager sa position » · « Voyez votre groupe sur la carte, chiffré de bout en bout et sans compte ; alertez-le d'un appui long. » | `illus-partage` |
| 3 (`t3`) | Cartes, fiche de la première carte de la pile | onglet Cartes, ligne « Conditions d'affichage » | « 3 sur 6 · Cartes ▸ une carte ▸ Conditions d'affichage » · « Cartes selon l'altitude » · « Une carte peut ne s'afficher qu'au-dessus d'une altitude, la neige dès 1550 m par exemple, ou qu'à certains zooms. » | `illus-altitude` |
| 4 (`t4`) | la même fiche | onglet Cartes, ligne « Couleurs » | « 4 sur 6 · Cartes ▸ une carte ▸ Couleurs » · « Mélanger les cartes » · « Superposez deux cartes comme des calques de dessin : fusion, teinte, contraste. » | `illus-couleurs` |
| 5 (`t5`) | Traces | onglet Traces, tuile « Croquis » | « 5 sur 6 · Traces ▸ Croquis » · « Croquis » · « Dessinez à main levée sur la carte : un passage, une zone, une idée. Le trait reste attaché au terrain. » | `illus-croquis` |
| 6 (`t6`) | le menu | onglet Menu, ligne « Mode nuit » | « 6 sur 6 · Menu ▸ Mode nuit » · « Mode nuit rouge » · « Tout l'écran en rouge, pour garder la vision de nuit. La carte seule assombrie se choisit dans Réglages ▸ Affichage. » | `illus-rouge` |
| Fin (`t7`) | le menu, « Plus » déplié | onglet Menu, ligne « Plus », ligne « Revoir l'accueil » | « Menu ▸ Plus ▸ Revoir l'accueil » · « C'est tout ! » · « Si vous oubliez où est une fonction, le guide reste ici, à tout moment. » · **Terminer** | aucune |

- Les fonctions et leur ordre suivent la **question 13** (a, conseillé : ces six ; b : impression, partage, altitude ;
  c : les six et l'assistant d'ajout de carte). Le nombre d'étapes du texte d'accueil et des « N sur M » suit la liste
  retenue.
- L'étape 6 n'existe que si le mode nuit rouge (P41.16, `docs/specs/red-night-mode.md`) est codé avant le tuto ; sinon
  le tuto a cinq étapes. Son sous-titre « Met tout l'écran en rouge » est celui de la réponse 2 a.
- Chaque étape ouvre elle-même son panneau, par l'état de navigation qui existe (menu, Position, Cartes et la fiche d'une
  carte, Traces, « Plus » déplié) ; à la fin, à « Passer » ou par Retour depuis l'accueil, le tuto referme ce qu'il a
  ouvert. Les étapes 3 et 4 ouvrent la fiche de la **première carte de la pile** (avec « Rando été », OpenStreetMap ;
  l'aperçu est fait sur une fiche de « Rando Hiver »).

### 3.2 La bulle et la mise en avant (question 14)

- **Bulle** : carte Material 3, coins de 16 dp, ombre, couleur `surface` du thème, 12 dp des bords (largeur 387 dp sur
  un téléphone de 411 dp, 420 dp au plus) ; en haut l'illustration (387 × 172 dp, rapport 2,25), puis le chemin
  (12 sp, `onSurfaceVariant`), le titre (18 sp, medium), le texte (14 sp, deux ou trois lignes), et au pied « Passer »
  (bouton texte, à gauche) et « Suivant » (bouton plein, à droite). Sur un téléphone, la bulle se pose en haut quand les
  cibles sont dans la moitié basse (étapes 1 à 6), en bas sinon (fin) ; elle ne couvre jamais une cible. Si elle ne
  tient pas (mode gants, grand texte, écran bas), l'illustration est retirée de cette étape.
- **Mise en avant, forme conseillée 14 a (surbrillance)** : voile noir à 60 % sur tout l'écran, barre du bas comprise,
  percé d'un trou arrondi par cible ; un anneau de 3 dp à la couleur turquoise de ToolMap (#5CC9C2) autour de chaque
  trou ; une pastille numérotée (22 dp, turquoise, chiffre pétrole) sur le bord haut de chaque trou, dans l'ordre des
  touchers (l'onglet du bas d'abord). Variantes : 14 b, flèches numérotées depuis la bulle, sans voile ; 14 c, bande
  jaune de surligneur sur le nom de la cible et trait jaune sous l'onglet, sans voile.
- **Gestes** : « Suivant », ou un toucher dans une zone mise en avant, passe à l'étape suivante ; Retour revient à
  l'étape d'avant, et ferme le tuto depuis l'accueil ; « Passer » le ferme d'un toucher depuis chaque étape. Pendant le
  tuto, les panneaux dessous ne reçoivent pas les touchers (le tuto ne peut pas être cassé par un toucher de travers).
- **TalkBack** : la bulle est lue en entier (« Étape 1 sur 6, Menu, puis Imprimer : Imprimer à l'échelle… ») ; les
  zones mises en avant sont décrites ; « Passer » et « Suivant » sont des boutons.
- **Cibles** : chaque élément montré porte `Modifier.tutorialTarget(cible)`, qui inscrit ses bornes à l'écran
  (`onGloballyPositioned`, `boundsInRoot`) ; le tuto attend que les cibles de l'étape soient posées (panneau ouvert,
  animation finie) avant d'afficher trous et bulle. Une cible introuvable (écran trop petit, élément absent) : l'étape
  se montre sans trou, avec son chemin dans la bulle, et le cas se signale (`Problems.report("tutorial.target", …)`).
- **Thèmes** : les aperçus sont en thème clair ; le thème sombre et le mode rouge allumé suivent les couleurs du thème
  (aperçu en thème sombre à montrer avant le code).

### 3.3 Accueil : les cartes conseillées (question 9, réponse c)

Pas de détection du pays : **la France d'office**, « Changer » ouvre la liste des autres pays. La carte touchée
s'affiche aussitôt derrière ; « Rando été » est choisie et affichée dès l'accueil. **« Passer » garde la carte affichée**
(celle qu'on a touchée, sinon « Rando été ») ; pour retrouver le départ d'aujourd'hui, toucher « OpenStreetMap ».
Table dans `:core` (`RecommendedMaps`), la première carte est « Conseillée » :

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

- **Six fichiers WebP de 1080 × 480 px** (qualité 80), un par étape : `illus-imprimer.webp`, `illus-partage.webp`,
  `illus-altitude.webp`, `illus-couleurs.webp`, `illus-croquis.webp`, `illus-rouge.webp`. Ceux des aperçus pèsent 58,
  61, 124, 67, 60 et 25 Ko, **≈ 396 Ko en tout** ; l'APK n'en porte aucun.
- **Où** : une publication GitHub fixe, `tuto-1`, du dépôt `JRRocks/ToolMap`
  (`https://github.com/JRRocks/ToolMap/releases/download/tuto-1/<fichier>`). Créée une fois, à la main, par la session
  qui code (`gh release create tuto-1 <les six fichiers> --prerelease --latest=false`), jamais par la CI. Vérifié dans
  le code : la CI n'efface que les publications `android-*` (`ci.yml`, étape de publication), et la recherche de mises à
  jour ne lit que `android-` et `debug-` (`AppUpdate.APK_TAGS`). **`--prerelease` est obligatoire** : sans lui, GitHub
  ferait de `tuto-1` la « dernière » publication, et le lien fixe de « Partager l'app »
  (`releases/latest/download/ToolMap.apk`, ADR-137) ne trouverait plus l'APK. Changer une illustration : publier
  `tuto-2` et changer les empreintes du code ; ne jamais effacer une publication `tuto-N` lue par une version publiée.
- **Quand** : dès que l'accueil s'affiche, dans l'ordre des étapes, un fichier à la fois, par le client OkHttp de
  l'application ; délai de 10 s par fichier.
- **Contrôle** : taille et SHA-256 de chaque fichier écrits dans `:core` (`TutorialAssets`). Un fichier tronqué, une
  erreur réseau ou un délai dépassé : `Problems.expected("tutorial.download", e)`, l'étape se fait sans image. Une
  taille juste mais une empreinte fausse est un défaut de publication : `Problems.report("tutorial.asset", …)` (ticket),
  le fichier est effacé et l'étape se fait sans image.
- **Affichage** : une étape dont l'image est là la montre. Si son fichier est en cours, la place de l'image garde sa
  taille, fond `surfaceVariant` et fine barre de progression ; s'il n'est pas arrivé 5 s après l'ouverture de l'étape,
  la bulle se montre sans image (aperçu `g-b`), sans message. Sans réseau, tout le tuto se fait ainsi.
- **Effacement** : le dossier `cacheDir/tuto/` est effacé à « Terminer », à « Passer », et à tout lancement qui ne montre
  pas le tuto (reste d'un tuto interrompu). Il ne reste rien du tuto que le drapeau `welcomeSeen` des réglages.

### 3.5 Qui voit le tuto (question 11, réponse a)

- Seulement après une **première installation** : `PackageInfo.firstInstallTime == lastUpdateTime` au premier démarrage
  d'une version qui a le tuto, et le drapeau `welcomeSeen` des réglages encore faux. Une mise à jour ne le montre pas ;
  une désinstallation suivie d'une nouvelle installation le montre de nouveau (vérifié sur l'émulateur par la session
  principale, 2026-12-08 : les deux dates sont égales après une installation neuve, seule `lastUpdateTime` change après
  une mise à jour).
- `welcomeSeen` passe à vrai **dès que l'accueil s'affiche** : un tuto interrompu (application fermée, plantage) ne
  revient pas en boucle ; le petit guide reste.
- « Revoir l'accueil » dans « Plus », sous « Nouveautés » (aperçus `q11-a`, `t7`) : icône de relecture, sous-titre
  « Impression, partage, altitude, croquis… ». Il ouvre le petit guide (§ 4), jamais le tuto illustré.

## 4. Le petit guide permanent (question 10, réponse a ; question 15)

Dessiné par le code, sans image ni téléchargement, avec les textes du tuto. Deux formes proposées :

- **15 a (conseillé) : une page « Où est quoi »** (aperçus `g-a`, `g-a-2`) : un panneau comme le menu (12 dp des bords,
  coins de 20 dp, au-dessus de la barre), bandeau « Guide », « Où sont les fonctions propres à ToolMap », ✕ ; une ligne
  par fonction (icône, titre, chemin, chevron) ; en pied : « Touchez une ligne : ToolMap ouvre le bon panneau et vous
  montre où toucher. » Une ligne touchée ferme le guide et joue son étape seule : panneau ouvert, mise en avant, bulle
  sans image avec « Guide » (retour à la liste) et « OK » (ferme).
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
| P41.17.2 | `:app` : détection de la première installation, accueil (cartes, « Changer », « Passer », « Faire le tour ») | Montré après une première installation, pas après une mise à jour (test Robolectric des deux cas) ; « Passer » garde la carte affichée ; captures de l'émulateur à côté de l'aperçu validé |
| P41.17.3 | Tuto : voile et trous (forme de la question 14), bulle, `Modifier.tutorialTarget`, panneaux ouverts par le tuto et refermés, Retour, « Passer », toucher dans une zone mise en avant | Test Robolectric : chaque étape ouvre son panneau et trouve ses cibles ; « Passer » ferme depuis chaque étape et referme les panneaux ; Retour revient d'une étape ; aperçu en thème sombre validé ; captures de l'émulateur à côté des aperçus validés |
| P41.17.4 | Illustrations : six images refaites sur l'application codée (captures de l'émulateur, 1080 × 480, WebP 80 ; aperçu validé), publication `tuto-1` (`--prerelease`), téléchargement, contrôle, affichage, effacement | Tests avec un serveur HTTP de test (OkHttp `MockWebServer`) : fichiers pris dans l'ordre, empreinte fausse refusée et signalée, échec réseau sans message et signalé comme prévu, dossier effacé à la fin, à « Passer » et au lancement suivant ; après publication, `releases/latest/download/ToolMap.apk` donne toujours l'APK |
| P41.17.5 | Petit guide (forme de la question 15), « Revoir l'accueil » dans « Plus », `ui-index.md`, texte des Nouveautés | Captures de l'émulateur à côté des aperçus validés |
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
   ignorée par la recherche de mises à jour), fichiers contrôlés par taille et SHA-256 écrits dans le code, gardés dans
   `cacheDir/tuto` le temps du tuto, puis effacés.
3. Le tuto n'est montré qu'après une première installation (`firstInstallTime == lastUpdateTime`) et tant que
   `welcomeSeen` est faux ; `welcomeSeen` passe à vrai dès l'accueil.
4. Les cartes conseillées partent de la France, sans détection du pays ; les autres pays sont sous « Changer ».
5. Le petit guide permanent est dessiné par le code, sans image ni téléchargement, et partage les textes du tuto.
