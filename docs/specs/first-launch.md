# Premier lancement guidé (P41.17, proposition A12)

> Conception du 2026-12-08, session cloud (branche `claude/wonderful-sagan-hkhxqz`), **en attente des choix de l'utilisateur** :
> `docs/previews/p41-interface/questions.md`, questions 6 à 11. Aperçus : `docs/previews/p41-interface/accueil.html`
> (images `img/q6-*`, `img/q11-a.png`). Rien n'est codé ; chaque écran repasse par un aperçu validé avant le code.
> Rapport de la session : `docs/previews/p41-interface/rapport.md`.

## 1. Le besoin

Proposition A12 du 07/12, retenue « à faire » avec ce mot de l'utilisateur : « Avec auto suppressions du tuto poir garder
de la place ». Texte de la proposition : « Aujourd'hui : aucun accueil : quelqu'un qui installe ToolMap par « Partager
l'app » arrive directement sur l'interface complète. Proposition : trois écrans au premier lancement, passables d'un
geste : les cartes conseillées selon le pays, « Enregistrer la zone autour de moi » pour le hors ligne, et les
autorisations expliquées (position, notifications, batterie). »

## 2. Aujourd'hui (0.4.293)

- Aucun code d'accueil. `WorkState()` ouvre sur OpenStreetMap seul (`LayerStack().add("osm")`), au-dessus de la France
  (46,5° N, 2,5° E, zoom 5) ; les informations à l'écran sont allumées (degrés décimaux). Captures `q6-actuel` (thème
  clair) et `q6-actuel-sombre` (thème sombre), installation neuve sur l'émulateur : aucune demande d'autorisation, aucun
  texte d'aide, barres du système masquées.
- Les autorisations se demandent au moment où une fonction en a besoin : position par `withLocationPermission`
  (`map/MapScreen.kt`, bouton de position, appui long, suivi) ; enregistrement : position précise et notifications
  (Android 13 et plus), puis `rememberNotificationAsk` (`ui/NotificationAsk.kt`) ; téléchargements : notifications
  (`DownloadScreen.kt`) ; batterie : dans le partage (`share/ShareAlerts.kt`, `ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`).
- Les réglages sont un fichier JSON (`data/settings/SettingsStore.kt`) qui n'existe qu'après le premier changement : son
  absence ne prouve pas une première installation.

## 3. L'accueil proposé

### 3.1 Forme (question 6)

**6 a (conseillé) : trois panneaux sur la carte**, posés comme celui d'« Enregistrer une zone » (`SaveAreaPanel`) :
toute la largeur, coins du haut arrondis de 18 dp, bandeau de 56 dp (`PanelBand` : titre « Bienvenue », sous-titre
« 1 sur 3 · Votre carte »…, « Passer » à droite), boutons de 40 dp, couleurs du thème (aperçus `q6-a-1` en thème sombre,
`q6-a-1-clair` en thème clair). Le panneau couvre la barre du bas et les boutons + − ; **les boîtes d'information et
l'anneau du centre restent visibles** (l'anneau marque le centre du carré de l'étape 3). Au-dessus du panneau, la carte
reste visible et répond aux choix : la carte choisie s'affiche derrière, la position accordée l'amène sur vous, la zone
à enregistrer se dessine sur le terrain. Variantes : 6 b, pages entières (la carte n'apparaît qu'à la fin, la zone ne
se voit pas) ; 6 c, une seule page.

Dans chaque forme :

- « Passer » (en haut, à chaque étape) ferme tout l'accueil d'un toucher ; le bouton Retour revient à l'étape d'avant, et
  ferme l'accueil depuis la première ;
- un glissement latéral passe d'une étape à l'autre ; trois points disent où l'on en est ;
- rien n'est imposé : chaque étape peut rester sans choix (la carte reste OpenStreetMap, les autorisations restent à
  demander plus tard, aucune zone n'est enregistrée).

### 3.2 Étape 1 : la carte (questions 6, 9)

Pays trouvé **sans autorisation**, dans cet ordre : pays du réseau mobile (`TelephonyManager.getNetworkCountryIso()`),
pays de la carte SIM (`getSimCountryIso()`), pays de la langue du téléphone (`Locale.getDefault().country`). « Changer »
ouvre une courte liste de pays. Piège : `getNetworkCountryIso()` lève `UnsupportedOperationException` sur un appareil
sans `FEATURE_TELEPHONY_RADIO_ACCESS` (tablette en Wi-Fi seul, par exemple ; référence Android), et `getSimCountryIso()`
demande `FEATURE_TELEPHONY_SUBSCRIPTION` : tester `PackageManager.hasSystemFeature` avant chaque appel (`FEATURE_TELEPHONY`
avant Android 13) et passer sinon à l'étape suivante, sans exception. Table dans `:core` (`RecommendedMaps`), la première
carte est « Conseillée » :

| Pays | Conseillée | Autres choix |
|---|---|---|
| France | Rando été (favori fourni) | Rando Hiver, IGN Cartes, OpenStreetMap |
| Suisse | Swisstopo Carte nationale (couleur) (`cat-swisstopo-color`) | OpenTopoMap, OpenStreetMap |
| Allemagne | BKG TopPlusOpen (`cat-bkg-topplus`) | OpenTopoMap, OpenStreetMap |
| États-Unis | USGS Topo (`cat-usgs-topo`) | OpenTopoMap, OpenStreetMap |
| Royaume-Uni | OpenTopoMap | Ordnance Survey Outdoor (`cat-os-outdoor`, clé à saisir), OpenStreetMap |
| Autres pays | OpenTopoMap | OpenStreetMap, CyclOSM (`cat-osm-cyclosm`) |

Une carte du catalogue en ligne choisie ici est ajoutée aux cartes comme depuis « Cartes disponibles ». Un favori choisi
s'applique comme depuis la liste des favoris.

### 3.3 Étape 2 : les autorisations (question 7 pour l'ordre)

En tête, une phrase : « ToolMap ne demande que ce qui sert. » Puis trois lignes, chacune avec ce qu'elle permet et un
bouton « Autoriser » qui lance **la demande qui existe déjà** :

| Ligne | Demande | Quand la montrer |
|---|---|---|
| Position | position précise et approximative (comme `withLocationPermission`) | toujours |
| Notifications | `POST_NOTIFICATIONS` | Android 13 et plus seulement |
| Batterie sans restriction | `ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, dite « Facultatif : le partage de position continue écran éteint. » | toujours, en dernier |

Au retour, la ligne montre « Accordée » ; une autorisation refusée pour de bon montre « Réglages » (comme
`NotificationAsk`). Rien n'est demandé tant qu'on ne touche pas « Autoriser ». Les demandes au moment du besoin restent
telles qu'aujourd'hui.

### 3.4 Étape 3 : la zone autour de moi (question 8)

- Avec la position : la carte vient dessus, au zoom qui montre la zone. Le carré se dessine comme celui d'« Enregistrer
  une zone » (`SaveAreaOverlay`) : extérieur voilé de noir à 45 %, bord de 2 dp à la couleur principale du thème, mais
  **sans poignées** (la taille se choisit par les boutons) ; il reste centré sur l'anneau du centre, avec l'étiquette
  « 10 km de côté » au-dessus de son bord haut, à 8 dp (aperçu `q6-a-3`), et la carte se déplace dessous avec le
  doigt. Sans position (refusée ou pas encore trouvée) : le même carré au centre de la carte, avec « Déplacez la carte
  sur la zone voulue ».
- Tailles : 5, 10 ou 20 km de côté, en boutons segmentés sans coche (comme « Thème ») ; 10 km par défaut. Le panneau
  écrit comme « Enregistrer une zone » : le poids (« 34,0 Mo », `formatBytes`), la place libre (« 5,7 Go libres »),
  « 1698 tuiles à télécharger · Rando été, zooms 6 à 16 » ; les comptes sans séparateur des milliers, comme
  l'application.
- **Limite des serveurs communautaires** : `BulkPolicy` limite à 1500 tuiles par téléchargement chaque carte servie par
  openstreetmap.org, openstreetmap.fr ou opentopomap.org, et `ZoneDownloader.restrictedIn` refuse un plan qui la dépasse
  (aujourd'hui, dans « Enregistrer une zone » : « OpenStreetMap : serveur communautaire, limite de tuiles : 1500, zone
  demandée : 29923. », bouton grisé). Dans l'accueil, **une taille dont le plan dépasse la limite pour l'une des cartes
  est grisée**, et la raison s'écrit sous les boutons : « 20 km : plus que la limite d'OpenStreetMap, 1500 tuiles. » ;
  jamais réduite en silence. Si la taille par défaut est grisée (10 km d'OpenTopoMap au-delà d'environ 60° de latitude,
  où les tuiles sont plus petites), la plus grande taille permise est choisie. Comme `restrictedIn`, seules les tuiles
  encore absentes comptent. Avec OpenStreetMap ou OpenTopoMap seuls (Royaume-Uni, autres pays), 20 km font 3172 tuiles
  à Chamonix : grisé. Avec « Rando été », OpenStreetMap et OpenTopoMap ne donnent que 9 tuiles (zooms 6 à 11) et l'IGN
  n'a pas de limite : 20 km permis.
- **Ce qui s'enregistre : ce que la carte choisie montre à chaque zoom, des zooms 6 à 16** (le détail du 1:25 000),
  pentes comprises pour « Rando été ». C'est différent de « Enregistrer une zone » d'aujourd'hui, qui prend chaque carte
  visible de la pile à tous ses zooms (§ 5).
- Estimation et téléchargement : ceux qui existent (`ZoneEstimator`, `ZoneDownloader`, WorkManager, notification si
  elle est permise, limites de chaque serveur de `BulkPolicy`).

Comptes de tuiles (carré centré sur Chamonix, 45,92° N, lieu public, celui de la capture `carte-mode-nuit-60` ; calcul
de cette session) et poids à 20 Ko la tuile (`TilePlanner.DEFAULT_TILE_BYTES`). `ZoneEstimator` (`averageTileBytes`) ne
prend cette valeur que tant que la carte a moins de 20 tuiles stockées (`MIN_SAMPLE`) ; au-delà, il prend leur taille
moyenne : 17,6 Mo pour 529 tuiles, soit 33 Ko la tuile, dans la capture `enregistrer-une-zone`. Si les tuiles affichées
pendant l'accueil comptent parmi les stockées (non vérifié), le poids affiché suivra vite la moyenne mesurée : les poids
ci-dessous et dans les aperçus sont des ordres de grandeur.

| Côté | Fond de « Rando été » (OSM 6–8, OpenTopoMap 9–11, SCAN 25 12–16) | + pentes 6–16 | Poids | OpenStreetMap ou OpenTopoMap seuls, 6–16 | « Enregistrer une zone » actuel, curseur à 16 |
|---|---|---|---|---|---|
| 5 km | 249 tuiles | 498 tuiles | ≈ 10 Mo | 249 tuiles, ≈ 5 Mo | 1268 tuiles, ≈ 25 Mo |
| **10 km** | 849 tuiles | **1698 tuiles** | **≈ 34 Mo** | 849 tuiles, ≈ 17 Mo | 4268 tuiles, ≈ 85 Mo |
| 20 km | 3172 tuiles | 6344 tuiles | ≈ 127 Mo | 3172 tuiles : plus que 1500, grisé | 15883 tuiles, ≈ 318 Mo |

### 3.5 Qui voit l'accueil (question 11)

- Seulement après une **première installation** : `PackageInfo.firstInstallTime == lastUpdateTime` au premier
  démarrage d'une version qui a l'accueil, et le drapeau `welcomeSeen` des réglages encore faux. Une mise à jour ne le
  montre pas ; une désinstallation suivie d'une nouvelle installation le montre de nouveau. Vérifié sur l'émulateur par
  la session principale (2026-12-08) : les deux dates sont égales après une installation neuve, et seule
  `lastUpdateTime` change après une mise à jour.
- Une fois fermé (par « Passer » ou à la fin), `welcomeSeen` passe à vrai et l'accueil ne revient plus de lui-même.
- « Revoir l'accueil » dans « Plus », sous « Nouveautés » (aperçu `q11-a`).

### 3.6 « Auto-suppression du tuto » (question 10)

Ce qui est possible : un APK installé ne peut pas être modifié par l'application ; tout ce qu'il contient y reste jusqu'à
la mise à jour suivante, qui le remplace en entier. Seul ce que l'application télécharge ou crée après l'installation
peut s'effacer. Les modules installés puis retirés à la demande n'existent que pour les applications du Play Store ;
ToolMap est distribué par GitHub.

Mesures (2026-12-08, détail dans le rapport) : code compilé d'écrans comparables (d8, sans R8) : « Partager l'app »
22 Ko, explication des notifications 17 Ko, menu principal 61 Ko, « Enregistrer une zone » 95 Ko ; l'accueil dessiné par
le code pèserait ≈ 40 à 80 Ko de code et ≈ 3 Ko de textes, soit 0,05 à 0,1 % de l'APK de release (83,2 Mo), le poids de 2 à 4
tuiles de carte. Trois illustrations (1080 × 720 px, WebP) pèseraient 50 Ko (dessins plats, 16 Ko l'un) à 520 Ko
(captures d'écran, 174 Ko l'une).

Proposé (10 a) : l'accueil dessiné par le code, avec les icônes de l'application et la vraie carte, sans image ni
téléchargement ; il ne laisse qu'un drapeau dans les réglages. Il n'y a rien à supprimer ; la place qui compte est celle
de la zone hors ligne de l'étape 3, que l'utilisateur choisit et voit avant de l'enregistrer.

## 4. Découpage proposé

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.17.1 | `:core` : `RecommendedMaps` (table du § 3.2), choix du pays (réseau, SIM, langue), plan de zone « ce que montre le favori » (plages d'affichage ∩ zooms 6 à 16), drapeau `welcomeSeen` | Tests JVM : France → « Rando été » d'abord, Suisse → swisstopo, pays inconnu → OpenTopoMap ; plan de « Rando été » sur 10 km de côté au centre de Chamonix = 1698 tuiles ; OpenStreetMap seul sur 20 km = 3172 tuiles, au-delà de la limite de 1500 ; un ancien fichier de réglages se relit |
| P41.17.2 | `:app` : accueil dans la forme choisie (question 6), étape 1 (lecture du pays sur le téléphone), « Passer », Retour, glissement | Montré après une première installation, pas après une mise à jour (test Robolectric des deux cas) ; appareil sans téléphonie (test Robolectric) : pays de la langue, aucune exception ; « Passer » ferme tout d'un toucher depuis chaque étape ; captures de l'émulateur à côté des aperçus validés |
| P41.17.3 | Étape 2 : boutons qui lancent les demandes existantes, états « Accordée » et « Réglages », ligne Notifications cachée sous Android 13 | Sur l'émulateur (API 34) : chaque bouton ouvre la fenêtre du système, l'état suit au retour |
| P41.17.4 | Étape 3 : carte sur la position, carré, tailles, estimation, lancement du téléchargement existant, cas sans position | Le travail de téléchargement est créé avec le plan attendu (test) ; une taille au-delà de la limite d'un serveur communautaire est grisée avec sa raison (test) ; sur l'émulateur, une zone de 1 km se télécharge et s'affiche hors ligne |
| P41.17.5 | « Revoir l'accueil » dans « Plus » (question 11), `ui-index.md`, texte des Nouveautés | Capture à côté de l'aperçu validé |
| P41.17.6 | Essai par l'utilisateur : installation par « Partager l'app » sur un autre téléphone, accueil parcouru | Consigné au journal |

## 5. Constat en passant

« Enregistrer une zone » (`maps/MapsViewModel.areaRows`, `ZoneStrips.span`) coche chaque carte visible de la pile et
l'enregistre de son premier zoom jusqu'au zoom choisi, sans tenir compte des plages d'affichage d'un favori multi-zoom :
avec « Rando été », OpenStreetMap, OpenTopoMap, les photos aériennes et les pentes partent toutes aux zooms 0 à 16, alors
qu'elles ne s'affichent qu'à quelques zooms (4268 tuiles au lieu de 1698 pour un carré de 10 km de côté à Chamonix). L'utilisateur peut
décocher des cartes, mais ne voit pas ce que chacune apporte. Le plan « ce que montre le favori » de P41.17.1 pourrait
servir aussi là : à montrer en aperçu et à décider à part (ce n'est pas demandé par A12).

## 6. Décisions d'architecture proposées (à numéroter par la session principale)

1. L'accueil est dessiné par le code (Compose, icônes de l'application, vraie carte), sans image ni contenu téléchargé ;
   il n'existe rien à « supprimer » après coup, seul un drapeau `welcomeSeen` reste dans les réglages.
2. Il n'est montré qu'après une première installation (`firstInstallTime == lastUpdateTime`), jamais après une mise à
   jour.
3. Les cartes conseillées viennent d'une table par pays dans `:core` ; le pays se lit sans autorisation (réseau mobile,
   SIM, langue), en testant d'abord les fonctions de téléphonie de l'appareil.
4. La zone de l'accueil enregistre ce que montre la carte choisie à chaque zoom (plages d'affichage du favori), zooms 6 à
   16.
