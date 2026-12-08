# P41.1 et P41.2 — Pente, avalanche (BERA), zone et saison : rapport de conception

Session cloud `p41-pente-zone` du 2026-12-08, consigne `docs/BRIEF-p41-pente-zone.md`. Conception seulement : aucun
code de l'application, ni journal, ni plan, ni `version.properties` ; `.conception-privee` gardé à la racine.

**Deuxième version.** La première (26 écrans dessinés à main levée, 13 questions) a été essayée par la session maître
sur l'émulateur ; ses 12 remarques sont reprises au § 2. Les aperçus sont refaits sur les captures de l'application
réelle (0.4.293) à leur vraie taille ; `questions.md` passe à 16 questions.

## 1. Ce que j'ai fait

1. Lu `CLAUDE.md`, `docs/plan-propositions-2026-12.md` (§ 2 et § 3.1), les ADR utiles (068 bandes d'altitude, 069
   « Rando Hiver », 111 fusion, 116 erreurs, 119 moteur natif, 123 plage de zoom, 124 conception privée),
   `docs/specs/elevation-maps.md`, `docs/specs/native-engine.md` et le code : `ElevationMask`, `LayerConfig`,
   `LayerElevation`, `TileInterceptor.masked`, `ElevationMasker`, `MaskRaster`, `DisplayConditionsPanel`,
   `LayerSheet`, `MapsPanelRenderTest`, `CenterQuickMenu`, `AppSettings` (mode nuit, unité de pente).
2. Étudié les données : bulletin de Météo-France (format XML, API « Données Publiques BRA », clé), bulletins
   européens (CAAML v6), contours des massifs (EAWS) et des pays (OpenStreetMap, Natural Earth), altitudes Terrarium,
   licences.
3. Prototypé le calcul (`tools/p41-pente/`) : gradient de Horn, pente et orientation sans trigonométrie par pixel,
   couleurs du risque, masque de zone, en Python (images), Java (comme la référence Kotlin) et Rust (comme le moteur) ;
   mesuré les coûts et vérifié la parité au bit près entre Java et Rust.
4. Écrit la spécification `docs/specs/slope-zone-maps.md`, mise à jour pour cette deuxième version.
5. Refait les aperçus : **42 écrans** (7 groupes, de « Aujourd'hui » aux petites décisions) sur les 16 captures de
   `docs/previews/p41-captures/`, un PNG par écran dans ce dossier, son HTML dans `ecrans/`, la page `index.html` qui
   les rassemble ; méthode au § 3.
6. Réécrit `questions.md` : **16 questions**, ma recommandation en premier, chaque question avec ses images.

## 2. Les 12 remarques de la session maître et ce que j'en ai fait

| # | Remarque | Ce que montre la deuxième version |
|---|---|---|
| 1 | « Rando Hiver » a cinq calques ; partir de `rando-hiver-z14.jpg` | Toutes les cartes de « Rando Hiver » partent de cette capture (zoom 14, centre 45.97860, 6.95670, 1854 m). Ce que la proposition change est calculé sur elle, à son échelle exacte (13,27 m par dp, 1:84 059) et marqué « Approché : carte ». |
| 2 | Textes exacts de « Cartes et calques » et de la fiche | Textes, vignettes et tailles relevés sur les captures : « Rando Hiver · 5 cartes », « 5 dessinées au zoom 14 », « IGN Pentes (montagne) », « Rando Hiver · 1re carte sur 5 », « Actif au zoom 14 », « Visible à partir du zoom 13 », curseur à 30 %, « À partir du zoom 13 · toutes altitudes », « Plus — Détails · mettre à jour · ne plus afficher ». Favori modifié : « Rando Hiver (modifié) » et « Mettre à jour / Nouveau… ». Une ligne nouvelle a un fond vert pâle et la légende le dit. |
| 3 | Le cadre Chamonix – Zermatt n'existe pas dans le catalogue | L'exemple est expliqué sous l'image, hors du téléphone : il suppose une carte suisse ajoutée du « Catalogue en ligne » et une carte italienne importée (.aqx). Étiquettes « Exemple » et « Dessiné : fond » (`11-…`). |
| 4 | Habillage de la carte ; où vont le bandeau et la légende | Pastilles, + − ⇄, anneau du centre et barre du bas sont ceux de la capture ; pas d'échelle en bas à gauche ; l'onglet Cartes n'est allumé que quand sa feuille est ouverte. La légende va **sous les trois pastilles**, à la place et dans le style du bandeau d'alerte (capture `alerte-bandeau`) ; + − ⇄ et le bas de la carte restent libres. |
| 5 | Textes du panneau | « dès 1550 m », pastilles en gras sans coche, « dès 35° » pour la pente ; ET / OU et la phrase seulement quand la plage de zoom et une autre condition sont réglées, comme dans l'application ; phrase proposée : « Visible à partir du zoom 13, sur les pentes dès 35° des versants NW à E seulement. » |
| 6 | Contradictions entre écrans, questions et spec | Écrans, questions et spec relus ensemble : mêmes numéros, mêmes valeurs d'exemple, mêmes textes. |
| 7 | Le réglage « Unité de pente » est sur Pourcents par défaut | Question 2 nouvelle et aperçu `02-A-pourcents` (« dès 70 % ») ; recommandation : suivre le réglage partout. |
| 8 | Noms et sens déjà pris dans l'application | « Croquis » et son outil Forme ▸ Zone ; les hachures veulent déjà dire « Interdit » dans Croquis, donc **gris uni** sans bulletin valable, plus de hachures ; « Télécharger une zone… » repris tel quel ; lettres des versants de l'application (N, NE, E, SE, S, SW, W, NW), question 14 et image `18`. |
| 9 | Chemins non dessinés | Dessinés : groupe « Calculées par ToolMap » du catalogue (`17`), première activation (`16`), onglet Avalanche des Réglages avec ses voisins (`07`), onglet Massif (`12-zone-massif`), variantes B et C du panneau (`03`, `04`), d'IGN Pentes (`08-B`), de la saison (`14-B`, `14-C`), de « Rando Hiver » (`15-calques-B`). Retirés, avec la raison dans `questions.md` : recolorer la Pistes Layer (les pistes sont sécurisées) et un éditeur de forme propre au panneau (il referait l'outil Forme de Croquis). |
| 10 | Dialogues et feuilles | Boutons bleu foncé, voile sur toute la page (barre du bas comprise), barre d'état sur les pages de réglages, dialogue de saisie de la pente sur le modèle du dialogue réel du zoom (`02-A-dialogue`) ; la feuille « Zone du calque » s'applique tout de suite, avec ← et sans Annuler / OK. |
| 11 | Vraisemblance | Monthey retiré de l'exemple (villes : Chamonix, Martigny, Sion, Zermatt, Aoste), « relief calculé au pas de 30 m », heures en HH:mm (« 16:00 »). |
| 12 | Détails | Écran de 411 dp ; thème sombre et « Mode nuit » (cartes assombries, menus et traces inchangés) dessinés (`20-…`) ; menu rapide du centre : question oui / non (15) ; « © OpenStreetMap contributors » sous les contours des pays. |

Ce que la session maître a noté comme non vérifiable sur l'émulateur l'est toujours : l'API de Météo-France et une
clé, les noms des régions suisses, une légende officielle d'IGN Pentes, la lisibilité au soleil (§ 7).

## 3. Comment les aperçus sont faits

- **Base** : les captures de l'émulateur de `docs/previews/p41-captures/` (0.4.293, 1080 × 2400 px, 420 dpi, soit
  2,625 px par dp et un écran de 411 × 914 dp). Chaque écran HTML fait 411 × 914 px CSS, un px CSS pour un dp.
- **Mesures** : positions et tailles relevées au pixel sur les captures (pastilles, en-têtes, barres de plage, pouces,
  repère brun, lignes, feuilles, textes) ; par exemple les barres vont de 154,1 à 341,1 dp, le texte des pastilles
  fait 13,1 dp, la feuille « Cartes et calques » commence à 327,2 dp.
- **Contrôle** : `preview_screens.py calibrate` redessine en HTML trois écrans réels (conditions de SnowBase Map,
  « Cartes et calques », fiche d'IGN Pentes) ; `capture.js --phone 2.625` les capture à l'échelle des captures ;
  `compare` les met côte à côte et soustrait : textes et contrôles tombent au dp près.
- **Cartes** : `real_maps.py` retire, renforce ou découpe IGN Pentes sur la capture de « Rando Hiver » d'après le
  relief (Terrarium, géoréférencé sur la capture), dessine la couche de risque, la zone de Croquis et les fonds des
  autres zooms ; chaque image le dit par son étiquette.
- **PNG** : Chromium (Playwright) à l'échelle 2, puis 256 couleurs : les couleurs de l'interface sont gardées exactes
  (palette fixe tirée du CSS), le reste suit la carte (tramage de Floyd–Steinberg).

## 4. Ce qui est proposé, en bref

**N1 (P41.1)**
- **Pente et orientation**, deux nouvelles conditions d'affichage de tout calque, à côté du zoom et de l'altitude,
  ajoutées par « Ajouter une condition » : tirées des mêmes tuiles d'altitudes (Terrarium, ≈ 30 m dans les Alpes),
  par le même chemin (requête de l'URL des tuiles, intercepteur, masque par pixel, moteur Rust) ; en degrés ou en
  pourcents selon le réglage « Unité de pente ».
- **Le bulletin de Météo-France** lu par l'application, avec la clé gratuite de chaque utilisateur (Réglages ▸
  Avalanche), gardé hors ligne, jamais utilisé après sa fin de validité.
- **Une couche « Risque d'avalanche »** dessinée par l'application (groupe « Calculées par ToolMap » du catalogue) :
  les pentes de 30° et plus prennent la couleur du niveau de leur massif et de leur altitude, fort sur les versants
  signalés, pâle ailleurs ; jeu recommandé : échelle chaude, sans vert ; légende sous les pastilles ; **gris uni**
  quand il n'y a pas de bulletin valable ; une mise en garde à la première activation.
- **IGN Pentes et SnowBase Map « selon le bulletin »** : IGN Pentes garde ses couleurs et le bulletin règle son
  opacité (75 % et 55 % sur les versants signalés, 30 % ailleurs), par une ligne de sa fiche ; SnowBase Map
  reçoit une condition nouvelle, « Neige du bulletin » (limite du jour, nord et sud), l'altitude d'aujourd'hui restant
  la valeur de repli ; « Rando Hiver » en profite dès que les bulletins sont réglés.
- **Menu rapide du centre** : la pente et le versant à côté de l'altitude (« 1854 m · pente 35° SW · relief »).

**N2 (P41.2)**
- **Zone** d'un calque : pays, massif ou zone de Croquis (outil Forme ▸ Zone), dedans ou dehors, appliquée tout de
  suite ; une tuile hors de la zone n'est ni lue ni téléchargée. Exemple Chamonix – Zermatt : chaque carte nationale
  s'arrête à sa frontière (cartes ajoutées par l'utilisateur).
- **Saison** d'un calque : du jour au jour, chaque année, avec des préréglages ; hors saison, le calque s'éteint comme
  hors de sa plage de zoom.

## 5. Sources consultées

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

## 6. Mesures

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

## 7. Ce que je n'ai pas pu vérifier

- **La description officielle du XML** de Météo-France
  (`descriptif_bulletinrisqueavalanche_formatxml_20231026_309.pdf`) : domaine fermé. Noms des éléments repris du
  client Python et de camptocamp ; la règle des bulletins séparés par versant (`LOC`), la fin de validité et la valeur
  −1 de l'enneigement sont à confirmer dessus avant le code (critère de P41.1.4).
- **L'API elle-même** : pas de clé, domaine fermé ; réponses réelles, codes d'erreur, limite d'appels, contenu hors
  saison non vus. **Conditions d'usage de l'API** et droit de montrer le bulletin dans une application : non lus
  (la Licence Ouverte annoncée vaut pour l'archive de data.gouv.fr).
- **Légende officielle d'IGN Pentes** : serveurs fermés. Les quatre classes des aperçus (30-35°, 35-40°, 40-45°,
  45° et plus, en jaune, orange, rouge, violet) sont relevées sur la vignette de la couche dans l'application.
- **Noms des régions suisses** : les contours EAWS n'ont que des numéros (`CH-1111`…) ; les noms de l'aperçu `12`
  (« Bas-Valais, partie ouest ») sont à reprendre du SLF avant P41.1.9.
- **Licences des services CAAML** des autres pays (page des données ouvertes d'avalanche.report fermée ; CC BY 4.0
  selon camptocamp, à confirmer) : à lire avant P41.1.9.
- **Library** : l'`INDEX.md` de `JRRocks/Library` n'a pas pu être lu (ajout du dépôt et lecture de la page refusés à
  la session). Aucune brique reprise ; à regarder avant de coder le lecteur XML et le magasin des bulletins.
- **Menu rapide du centre** : aucune capture ; dessiné d'après le code (`CenterQuickMenu`), icônes approchées.
- **À vérifier sur un vrai téléphone** : coût réel des tuiles découpées par pente et orientation et défilement sans
  clignotement ; lisibilité des couleurs au soleil, avec et sans IGN Pentes, de jour et en mode nuit ; clé
  Météo-France réelle (compte, abonnement, premier bulletin, refus, hors saison) ; bulletins hors ligne en montagne
  et bulletin expiré le lendemain.

## 8. Captures qui rendraient les aperçus exacts

Faites sur l'émulateur avec la 0.4.293 ou plus récente, elles remplaceraient les parties « Approché » ou « Dessiné » :

1. « Rando Hiver » au zoom 14, même centre, **IGN Pentes masquée**, puis **IGN Pentes à 100 %** : la couche
   seule, donc les images `02`, `08`, `13` au pixel près.
2. La même vue **sans SnowBase Map**, puis **SnowBase Map à toutes les altitudes** (images `09`).
3. La même vue sous **Menu ▸ Mode nuit** (image `20-nuit`) et le panneau des conditions en **thème sombre**.
4. **Cartes disponibles ▸ Calques**, groupes ouverts (images `16`, `17`).
5. **Réglages**, onglets Unités, Alertes et Stockage, barre d'onglets défilée jusqu'au bout (image `07`).
6. Le **menu rapide du centre** ouvert (images `19`).
7. **Cartes et calques** avec « Rando Hiver (modifié) » (images `15`).
8. Une vue au **zoom 11** autour de Chamonix et une au **zoom 10** entre Chamonix et Zermatt (images `10` à `12`).

La session maître n'a pas pu être jointe par message depuis cette session (outil refusé) : cette liste lui tient lieu
de demande.

## 9. Découpage proposé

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

## 10. Décisions d'architecture proposées

(Sans numéro : le Master les numérote dans `docs/DECISIONS.md`.)

1. **`TerrainMask` remplace `ElevationMask`.** Les conditions d'un calque tirées du terrain (altitude, pente,
   orientation) et la zone passent par la requête de l'URL des tuiles et l'intercepteur, comme la bande d'altitude
   (ADR-068) ; pente et orientation viennent des tuiles Terrarium par le gradient de Horn, sans trigonométrie par
   pixel (tangentes calculées en Kotlin) ; nouvelles fonctions du moteur `terrainAlphas` et `riskPixels`, au bit près
   avec Kotlin (ADR-119).
2. **Bulletins d'avalanche : la clé Météo-France de chaque utilisateur, sans serveur ToolMap** (Q9). Aucune clé dans
   le dépôt ; la clé est rangée et sauvegardée comme les clés de carte, jamais partagée ni journalisée.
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

## 11. Ce qui reste ouvert

- **La fin de la note sur N1** (« … pour les risques de 1 à 5 ou ») n'est toujours pas arrivée. La question 3
  propose cinq jeux ; je dessinerai la suite dès qu'elle me sera transmise.
- **Les réponses aux 16 questions** : la spec suit mes recommandations en attendant ; chaque choix y est marqué (Qn).

## 12. Domaines réseau fermés à la session

`donneespubliques.meteofrance.fr`, `public-api.meteofrance.fr`, `portail-api.meteofrance.fr`, `meteofrance.com`,
`meteo.data.gouv.fr`, `www.data.gouv.fr`, `static.avalanche.report`, `avalanche.report`, `aws.slf.ch`,
`eaws.gitlab.io`, `naciscdn.org`, `www.naturalearthdata.com`, `www.geoboundaries.org`, `data.geopf.fr`, `wxs.ign.fr`,
`www.opensnowmap.org` et ses serveurs de tuiles, `tile.openstreetmap.org`, `tile.opentopomap.org`,
`wmts.geo.admin.ch`, `server.arcgisonline.com`, `blog.arthurbazin.com`. Le dépôt `JRRocks/Library` n'a pas pu être
ajouté ni lu.

Joignables : `gitlab.com` (contours EAWS), `s3.amazonaws.com` (altitudes Terrarium), `raw.githubusercontent.com`,
`registry.npmjs.org` (contours des pays), les pages de `github.com` (par l'agent de lecture), `fonts.googleapis.com`.

## 13. Fichiers livrés

- `docs/specs/slope-zone-maps.md` : la spécification (deuxième version).
- `docs/previews/p41-pente-zone/` : `index.html`, 42 PNG, leur HTML dans `ecrans/` (avec `ecran.css` et les images
  dans `ecrans/img/` : pièces des captures, cartes calculées en JPEG), `questions.md`, ce rapport.
- `docs/previews/p41-captures/` : les 16 captures de l'émulateur qui servent de base (`README.md`).
- `tools/p41-pente/` : prototype, mesures Java et Rust, générateurs des cartes (`real_maps.py`) et des écrans
  (`preview_screens.py`, `capture.js`) ; mode d'emploi dans `README.md`.

Conception prête, en attente des choix
