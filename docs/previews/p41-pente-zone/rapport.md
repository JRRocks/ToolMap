# P41.1 et P41.2 — Pente, avalanche (BERA), zone et saison : rapport de conception

Session cloud `p41-pente-zone` du 2026-12-08, consigne `docs/BRIEF-p41-pente-zone.md`. Conception seulement : aucun
code de l'application, ni journal, ni plan, ni `version.properties` ; `.conception-privee` gardé à la racine.

## 1. Ce que j'ai fait

1. Lu `CLAUDE.md`, `docs/plan-propositions-2026-12.md` (§ 2 et § 3.1), les ADR utiles (068 bandes d'altitude, 069
   « Rando Hiver », 111 fusion, 116 erreurs, 119 moteur natif, 123 plage de zoom, 124 conception privée),
   `docs/specs/elevation-maps.md`, `docs/specs/native-engine.md` et le code : `ElevationMask`, `LayerConfig`,
   `LayerElevation`, `TileInterceptor.masked`, `ElevationMasker`, `MaskRaster`, `DisplayConditionsPanel`,
   `LayerSheet`, `MapsPanelRenderTest`.
2. Étudié les données : bulletin de Météo-France (format XML, API « Données Publiques BRA », clé), bulletins
   européens (CAAML v6), contours des massifs (EAWS) et des pays (OpenStreetMap, Natural Earth), altitudes Terrarium,
   licences.
3. Prototypé le calcul (`tools/p41-pente/`) : gradient de Horn, pente et orientation sans trigonométrie par pixel,
   couleurs du risque, masque de zone, en Python (images), Java (comme la référence Kotlin) et Rust (comme le moteur) ;
   mesuré les coûts et vérifié la parité au bit près entre Java et Rust.
4. Écrit la spécification `docs/specs/slope-zone-maps.md`.
5. Dessiné 26 écrans (actuel, proposé, variantes) dans ce dossier : un PNG par écran (400 px CSS, échelle 2, 256
   couleurs), son HTML dans `ecrans/`, la page `index.html` qui les rassemble ; générés par
   `tools/p41-pente/preview_screens.py` et `capture.js` (Playwright, Chromium).
6. Écrit `questions.md` : 13 questions, ma recommandation en premier.

## 2. Ce qui est proposé, en bref

**N1 (P41.1)**
- **Pente et orientation**, deux nouvelles conditions d'affichage de tout calque, à côté du zoom et de l'altitude :
  tirées des mêmes tuiles d'altitudes (Terrarium, ≈ 30 m dans les Alpes), par le même chemin (requête de l'URL des
  tuiles, intercepteur, masque par pixel, moteur Rust).
- **Le bulletin de Météo-France** lu par l'application, avec la clé gratuite de chaque utilisateur, gardé hors ligne,
  jamais utilisé après sa fin de validité.
- **Une couche « Risque d'avalanche »** dessinée par l'application : les pentes de 30° et plus prennent la couleur du
  niveau de leur massif et de leur altitude, fort sur les versants signalés, pâle ailleurs ; cinq jeux de couleurs
  (recommandé : échelle chaude, sans vert) ; hachures quand il n'y a pas de bulletin valable.
- **IGN Pentes et SnowBase Map « selon le bulletin »** : IGN Pentes garde ses couleurs et le bulletin règle son
  opacité ; SnowBase Map s'arrête à la limite de la neige du jour (nord et sud) ; « Rando Hiver » en profite.

**N2 (P41.2)**
- **Zone** d'un calque : pays, massif ou forme dessinée (P28), dedans ou dehors ; une tuile hors de la zone n'est ni
  lue ni téléchargée. Exemple Chamonix – Zermatt : chaque carte nationale s'arrête à sa frontière.
- **Saison** d'un calque : du jour au jour, chaque année, avec des préréglages ; hors saison, le calque s'éteint comme
  hors de sa plage de zoom.

## 3. Sources consultées

| Source | Ce qu'elle a donné |
|---|---|
| [faizpuru/meteofrance-montagne](https://github.com/faizpuru/meteofrance-montagne) ([client.py](https://github.com/faizpuru/meteofrance-montagne/blob/main/src/meteofrance_montagne/client.py), [const.py](https://github.com/faizpuru/meteofrance-montagne/blob/main/src/meteofrance_montagne/const.py)) | client Python de l'API : adresse `public-api.meteofrance.fr/public/DPBRA/v1`, routes (`liste-massifs`, `massif/BRA`, images), clé dans l'en-tête `apikey`, noms des éléments du XML |
| Fils de travail de camptocamp (Yéti, bulletins) : [c2c_ui#5174](https://github.com/c2corg/c2c_ui/issues/5174), [c2c_ui#5177](https://github.com/c2corg/c2c_ui/pull/5177), [v6_api#2681](https://github.com/c2corg/v6_api/issues/2681), [v6_api#2687](https://github.com/c2corg/v6_api/pull/2687), [v6_api#2689](https://github.com/c2corg/v6_api/pull/2689) | bulletin de Météo-France converti en CAAML, sources CAAML des services voisins (SLF, Euregio, Autriche, AINEVA, Val d'Aran), publication vers 16 h pour le lendemain, durées de mise en cache (10 min autour de la publication, 1 h sinon) |
| [data.gouv.fr : API bulletin avalanche](https://www.data.gouv.fr/dataservices/api-bulletin-avalanche) (lue dans les résultats de recherche) et [Gladys](https://gladysassistant.com/docs/integrations/external/avalanche-bulletins/) | saison (début novembre à fin mai), limite d'appels annoncée (100 ou 50 par minute : les deux sources se contredisent), Licence Ouverte de l'archive |
| [portail-api.meteofrance.fr](https://portail-api.meteofrance.fr/) (lu dans les résultats de recherche) | compte, abonnement « Données Publiques BRA », clé d'API distincte du jeton OAuth2 d'une heure |
| [gitlab.com/eaws/eaws-regions](https://gitlab.com/eaws/eaws-regions) | contours des massifs de tous les services européens, **CC0 1.0** ; `FR-01` à `FR-74` = numéros de Météo-France ; anciens contours datés à écarter |
| [@geo-maps/countries-maritime-100m](https://www.npmjs.com/package/@geo-maps/countries-maritime-100m) ([description](https://github.com/simonepri/geo-maps/blob/master/info/countries-maritime.md)) | pays du monde à 100 m dérivés d'OpenStreetMap, **ODbL** ; poids mesurés (§ 4) |
| [world-atlas](https://registry.npmjs.org/world-atlas) (Natural Earth) | variante à 1:10 000 000, domaine public |
| [Terrain Tiles (Mapzen, AWS Open Data)](https://registry.opendata.aws/terrain-tiles/) | tuiles Terrarium des exemples et des mesures (celles de l'application) |
| Code et documents de ToolMap | voir § 1 |

## 4. Mesures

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

## 5. Ce que je n'ai pas pu vérifier

- **La description officielle du XML** de Météo-France
  (`descriptif_bulletinrisqueavalanche_formatxml_20231026_309.pdf`) : domaine fermé. Noms des éléments repris du
  client Python et de camptocamp ; la règle des bulletins séparés par versant (`LOC`), la fin de validité et la valeur
  −1 de l'enneigement sont à confirmer dessus avant le code (critère de P41.1.4).
- **L'API elle-même** : pas de clé, domaine fermé ; réponses réelles, codes d'erreur, limite d'appels, contenu hors
  saison non vus. **Conditions d'usage de l'API** et droit de montrer le bulletin dans une application : non lus
  (la Licence Ouverte annoncée vaut pour l'archive de data.gouv.fr).
- **IGN Pentes et SnowBase Map réelles** (serveurs fermés) : leurs couleurs dans les aperçus sont reconstituées
  (classes 30, 35, 40, 45° en jaune, orange, rouge, violet, d'après la légende de l'IGN de mémoire) ; le fond est
  dessiné à partir des altitudes.
- **Licences des services CAAML** des autres pays (page des données ouvertes d'avalanche.report fermée ; CC BY 4.0
  selon camptocamp, à confirmer) : à lire avant P41.1.9.
- **Library** : l'`INDEX.md` de `JRRocks/Library` n'a pas pu être lu (ajout du dépôt et lecture de la page refusés à
  la session). Aucune brique reprise ; à regarder avant de coder le lecteur XML et le magasin des bulletins.
- **Mode nuit** des nouveaux écrans : non dessiné (les couleurs du thème de nuit existent ; à faire avec l'aperçu
  validé).
- **À vérifier sur un vrai téléphone** : coût réel des tuiles découpées par pente et orientation et défilement sans
  clignotement ; lisibilité des couleurs au soleil, avec et sans IGN Pentes, de jour et de nuit ; clé Météo-France
  réelle (compte, abonnement, premier bulletin, refus, hors saison) ; bulletins hors ligne en montagne et bulletin
  expiré le lendemain.

## 6. Découpage proposé

Ordre recommandé (question 13, A) : P41.1.1 à P41.1.3, puis P41.1.4 à P41.1.8, puis P41.2, puis P41.1.9. Chaque
tâche visible attend le « oui » sur son aperçu ; chacune se termine par `./gradlew check assembleDebug` vert et le run
CI vert (contrôle sur émulateur compris).

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| **P41.1.1** Pente et orientation dans `:core` | `TerrainMask` (remplace `ElevationMask`) : champs, requête `slope` / `asp`, `coverage()` ; `Horn`, `TerrainRaster` (référence Kotlin) | tests JVM : aller-retour de la requête, requêtes mal formées rejetées, plans inclinés connus (pente et orientation exactes), secteurs à 22,5° pile, terrain plat, bords sans voisine ; anciens favoris lus comme avant ; `SilentFailureTest` vert |
| **P41.1.2** Moteur et intercepteur | `terrainAlphas` dans `:engine` ; fenêtre d'altitudes avec ses 8 voisines dans `TileInterceptor.masked` ; tri rapide aucune / toute / en partie | `EngineParityTest` au bit près sur 3 tuiles réelles et les cas limites ; repli Kotlin signalé ; coût par tuile mesuré sur l'émulateur de la CI et consigné ; une tuile « aucune » n'est ni lue ni téléchargée (test) |
| **P41.1.3** Panneau et fiche du calque | lignes Pente et Orientation (variante de Q1), résumé dans la fiche, phrase d'explication | aperçus 02 à 04 et 15-fiche validés ; capture de l'émulateur à côté de l'aperçu ; `MapsPanelRenderTest` mis à jour ; favoris et partage (P25) gardent les conditions |
| **P41.1.4** Lecteur du bulletin | `Bulletin` et son lecteur XML dans `:core` : niveaux par altitude ou versant, évolution, orientations, enneigement, dates, amendement | description officielle lue et noms vérifiés ; tests sur des XML d'exemple (normal, par versant, amendé, hors saison, champs vides) ; XML illisible reçu avec 200 → `Problems.report` |
| **P41.1.5** Réglages et clé | page « Bulletins d'avalanche », clé de l'utilisateur, « Vérifier » | aperçu 07 validé ; 200 / 401 / 403 distingués ; clé sauvegardée et restaurée ; absente des journaux, tickets et favoris partagés (tests) |
| **P41.1.6** Téléchargement et magasin | quand demander, bulletins des zones hors ligne, 7 jours gardés, fin de validité | règle 10 min / 1 h testée avec une horloge simulée ; aucune demande sans couche qui suit le bulletin ; bulletin expiré jamais sur la carte (test) |
| **P41.1.7** Couche « Risque d'avalanche » | carte intégrée dessinée par l'intercepteur, `riskPixels` (Kotlin et Rust), contours EAWS de France dans l'APK, légende, bandeau, fiche, hachures, première activation, impression | aperçus 05 (jeu choisi), 06, 10 et 16 validés ; parité au bit près ; aucune couleur sous 30° et hachures sans bulletin valable (tests) ; PDF avec légende, massif, date ; capture de l'émulateur comparée |
| **P41.1.8** IGN Pentes et SnowBase Map selon le bulletin | `followBulletin` (danger, neige), « Rando Hiver » (Q8) | aperçus 08 et 09 validés ; opacités et limites d'altitude tirées du bulletin (tests) ; sans clé ou sans bulletin, les réglages d'aujourd'hui |
| **P41.1.9** Autres pays | lecteur CAAML v6 (SLF, Euregio, Autriche, AINEVA, Val d'Aran) et leurs contours EAWS | licences lues et consignées ; lecteur testé sur des fichiers d'exemple ; même couche, même légende |
| **P41.2.1** Zone dans `:core` et l'intercepteur | `ZoneCondition`, `ZoneRaster` (découpe, remplissage), tri rapide | tests JVM (trous, multipolygones, bords, dedans / dehors) ; une carte limitée à la Suisse ne télécharge rien au-dessus de la France (test) ; coût mesuré |
| **P41.2.2** Contours dans l'APK | pays (Q10) et massifs, format compact, mention ODbL dans « À propos » | poids mesuré dans l'APK ; attribution présente ; seuls les contours en vigueur ; lecture testée |
| **P41.2.3** Feuille « Zone du calque » | pays, massif, forme du mode Dessin (P28.4), dedans / dehors, copie du contour | aperçus 12 et 13 validés ; forme supprimée : la condition garde son effet (test) ; favori partagé avec sa zone ; capture de l'émulateur |
| **P41.2.4** Saison | `SeasonCondition`, dialogue, calque éteint hors saison, revue à minuit et au retour | aperçu 14 validé ; périodes à cheval sur le 1er janvier et 29 février testés ; aucun coût par pixel |

## 7. Décisions d'architecture proposées

(Sans numéro : le Master les numérote dans `docs/DECISIONS.md`.)

1. **`TerrainMask` remplace `ElevationMask`.** Les conditions d'un calque tirées du terrain (altitude, pente,
   orientation) et la zone passent par la requête de l'URL des tuiles et l'intercepteur, comme la bande d'altitude
   (ADR-068) ; pente et orientation viennent des tuiles Terrarium par le gradient de Horn, sans trigonométrie par
   pixel (tangentes calculées en Kotlin) ; nouvelles fonctions du moteur `terrainAlphas` et `riskPixels`, au bit près
   avec Kotlin (ADR-119).
2. **Bulletins d'avalanche : la clé Météo-France de chaque utilisateur, sans serveur ToolMap** (Q6). Aucune clé dans
   le dépôt ; la clé est rangée et sauvegardée comme les clés de carte, jamais partagée ni journalisée.
3. **La couche « Risque d'avalanche » est dessinée par l'application et n'est jamais un feu vert** : seulement les
   pentes de 30° et plus, jamais de vert ni les mots « sûr », « autorisé », « OK » ; hachures quand aucun bulletin
   valable ; bulletin expiré jamais utilisé ; mention « Bulletin : Météo-France ».
4. **Contours dans l'APK** : massifs EAWS (CC0) et pays d'OpenStreetMap à 100 m (ODbL, mention dans « À propos »)
   (Q10) ; aucun téléchargement de contours.
5. **La saison allume ou éteint un calque dans le style**, comme la plage de zoom : rien dans l'URL, aucun calcul par
   pixel.

## 8. Domaines réseau fermés à la session

`donneespubliques.meteofrance.fr`, `public-api.meteofrance.fr`, `portail-api.meteofrance.fr`, `meteofrance.com`,
`meteo.data.gouv.fr`, `www.data.gouv.fr`, `static.avalanche.report`, `avalanche.report`, `aws.slf.ch`,
`eaws.gitlab.io`, `naciscdn.org`, `www.naturalearthdata.com`, `www.geoboundaries.org`, `data.geopf.fr`, `wxs.ign.fr`,
`www.opensnowmap.org` et ses serveurs de tuiles, `tile.openstreetmap.org`, `tile.opentopomap.org`,
`wmts.geo.admin.ch`, `server.arcgisonline.com`, `blog.arthurbazin.com`. Le dépôt `JRRocks/Library` n'a pas pu être
ajouté ni lu.

Joignables : `gitlab.com` (contours EAWS), `s3.amazonaws.com` (altitudes Terrarium), `raw.githubusercontent.com`,
`registry.npmjs.org` (contours des pays), les pages de `github.com` (par l'agent de lecture), `fonts.googleapis.com`.

## 9. Fichiers livrés

- `docs/specs/slope-zone-maps.md` : la spécification.
- `docs/previews/p41-pente-zone/` : `index.html`, 26 PNG, leur HTML dans `ecrans/` (avec `ecran.css` et les cartes en
  JPEG dans `ecrans/img/`), `questions.md`, ce rapport.
- `tools/p41-pente/` : prototype, mesures Java et Rust, générateur des cartes et des écrans (`README.md`).

Conception prête, en attente des choix
