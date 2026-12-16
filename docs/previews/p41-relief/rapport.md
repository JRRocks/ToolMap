# Rapport de la session de conception `p41-relief` (P41.4 N3, P41.5 N6)

Session cloud des 2026-12-08, 2026-12-09 et 2026-12-12, branche `claude/wizardly-curie-wtp8y9`, partie de
`conception/groupes-hierarchiques` (marqueur `.conception-privee` gardé). Consigne : `docs/BRIEF-p41-relief.md`.
Conception prête, choix reçus : toutes les questions sont tranchées, les dernières, 10 et 11 (la ligne « Altitudes
(soleil, vue) » d'« Enregistrer une zone », § 22), sur la 4e page de choix (§ 24) ; la conception est arrêtée, en
attente du feu vert pour le code ; aperçus de la réponse 9 b (18, 21 et 25), refaits sur OpenStreetMap avec l'état
actuel (16 et 23), validés par l'utilisateur sur la 3e page de choix (§ 20, § 21 et § 23).

Livré :

| Fichier | Contenu |
|---|---|
| `docs/specs/relief-soleil-vue.md` | La spécification : soleil, altitudes par bandes, horizon et soleil derrière les crêtes, ombre en calque, champ de vision, ligne de vue, moteur natif, hors ligne, mesures, interfaces pour P41.6 et P41.12. |
| `docs/previews/p41-relief/index.html`, `img/` | 27 aperçus (PNG, ou JPEG pour ceux posés sur une capture, de 412 px CSS, 411 pour 26 à 32, à l'échelle 2, et leur HTML) : 8 écrans d'aujourd'hui (rendus et captures de l'application), 19 proposés ; ceux de la question 9 (16, 18, 21, 23 et 25) sont posés sur des captures de l'application sur OpenStreetMap (§ 20), avec les crédits des cartes sous chaque écran (§ 21) ; ceux des questions 10 et 11 (26 à 32) sont des rendus du vrai panneau « Enregistrer une zone » (§ 22 ; réponses retenues : 28, 30 et 32, § 24). |
| `docs/previews/p41-relief/questions.md` | 11 questions numérotées, réponse recommandée en premier, image à regarder ; sous chaque question, la réponse de l'utilisateur (2026-12-08 ou 2026-12-09 ; 3e page de choix pour les aperçus de 9 b, 4e page pour 10 et 11), mot pour mot, rassemblées dans « Vos réponses » avec celles des sessions « sortie » et « couches » qui touchent cette conception (§ 23 et § 24). |
| `docs/previews/p41-relief/carte/`, `rendus/` | Fonds des aperçus calculés depuis les altitudes (`make_previews.py`), fonds et chiffres de la question 9 tirés des captures sur OpenStreetMap (`slope_layers.py` : `pentes*.jpg`, `boutons.png`, `pentes.js`) et rendus Robolectric des écrans actuels et du panneau « Enregistrer une zone » (questions 10 et 11, § 22). |
| `tools/relief/` | Le prototype (Python, Rust, Java) et son mode d'emploi, hors du build ; le compte des tuiles d'altitude d'une zone et des totaux du panneau, et le tirage de 400 zones et 400 points (`zone_tiles.py`), et les rendus des images 26 à 32 (`zone/`, § 22). |

Aucun fichier de l'application, du journal, du plan, des décisions ni `version.properties` n'a été touché par cette
session (la fusion du § 21 apporte ceux de la branche de conception).

## 1. Ce qui a été fait

1. **Lu** : la consigne, `docs/plan-propositions-2026-12.md` (§ 2 et § 3.3), les lignes P41 de `docs/PLAN.md`, le
   haut du journal, les ADR-068, 083, 084, 111, 116 et 119, `docs/specs/native-engine.md`,
   `docs/specs/elevation-maps.md`, `docs/specs/ui-index.md` ; dans le code, `TerrariumTile`, `ElevationMask`, `Compute`
   (porte du moteur), `ElevationCompleter` et `SourceElevationTiles`, `TerrainElevation`, `ElevationMasker`,
   `TileInterceptor`, `ElevationProfile`, `CenterQuickMenu`, `SaveAreaPanel` ; dans la Library, `INDEX.md` et la
   brique `astro-soleil-lune` (`SolarCalculator`, `AstroTimes`).
2. **Prototypé et mesuré** (`tools/relief/`) : position du soleil à toute heure et événements du jour, comparés au SPA
   du NREL ; horizon d'un point par rayons et bandes de distance ; soleil direct derrière les crêtes ; ombre par
   balayage sur grille tournée, comparée au lancer de rayons ; champ de vision et ligne de vue ; bancs d'essai en Rust
   et sur la JVM ; effet des zooms grossiers au loin ; sensibilité aux erreurs d'altitude ; volume des altitudes d'une
   zone hors ligne. Relief réel : tuiles Terrarium autour du centre de Chamonix (lieu public, choisi pour son relief).
3. **Rendu des écrans actuels** par les tests Robolectric existants (menu d'un point, menu principal, Mesure), sans
   toucher au code : `./gradlew :app:testDebugUnitTest --tests '*CenterQuickMenuRenderTest*' … -Ptoolmap.renders=…`.
4. **Écrit** la spécification, les aperçus et les questions.
5. **Corrigé** après l'essai de la session maître : le champ de vision près de l'observateur, le menu d'un point
   (valeurs d'exemple, icône d'altitude) ; voir le § 11.
6. **Mesuré**, après le deuxième essai de la session maître, les parades au sommet arrondi par le relief (depuis le
   Brévent, l'outil cachait Chamonix) ; retenu l'altitude connue du point de départ ; aperçus 11, 12 et 14 refaits,
   question 8 ajoutée ; voir le § 12.
7. **Aligné** les nombres des aperçus sur ceux de l'application (troisième retour de la session maître), refait le
   rendu 13 en français et comparé les aperçus de l'état actuel aux captures de l'application réelle ; voir le § 13.
8. **Reçu les choix de l'utilisateur** (2026-12-08), écrits mot pour mot sous chaque question ; la spécification
   décrit maintenant la conception retenue ; la question 3 est étayée, le repli de l'alerte de demi-tour (6 c) quand
   des altitudes manquent est écrit, la question 7 reste ouverte ; voir le § 14.
9. **Répondu au cinquième message** de la session maître : légendes, question 9 (l'ombre, l'orange et le visible sur
   une couche de pentes), fiche d'un jour d'été ; voir le § 15.
10. **Corrigé** après son contre-essai (sixième message) ; voir le § 16.
11. **Corrigé** après le contre-essai de la septième version (septième message) ; voir le § 17.
12. **Reçu la réponse à la question 7** (2026-12-09) : a, la ligne « Altitudes » d'« Enregistrer une zone » ; voir le
    § 18.
13. **Reçu les réponses aux questions 3 et 9** (2026-12-09) : la bande d'horizon gardée (3 a), l'ombre, l'orange et le
    visible par-dessus les couches de pentes (9 b) ; écrit la section « Légende » de la spécification pour la pastille
    commune ; retiré les aperçus et les fonds tirés des captures qui montraient le SCAN 25, et demandé des captures sur
    une carte libre ; voir le § 19.
14. **Refait sur OpenStreetMap** les aperçus de la question 9 (l'état actuel et b : 16, 18, 21, 23 et 25) et les mesures
    du § 10 de la spécification, sur les captures de la session maître ; voir le § 20.

## 2. Sources consultées

- Library : https://github.com/JRRocks/Library (`INDEX.md`),
  https://github.com/JRRocks/Library/blob/main/moteurs/astro-soleil-lune/README.md et ses sources.
- NOAA, détails du calculateur solaire : https://gml.noaa.gov/grad/solcalc/calcdetails.html (formules reprises par la
  Library ; la page elle-même n'a pas été relue depuis le conteneur, les formules l'ont été dans la Library).
- NREL SPA par `pvlib` 0.16.1 (référence des mesures) : https://pvlib-python.readthedocs.io/
- Tuiles Terrarium : https://registry.opendata.aws/terrain-tiles/ et leurs sources par pays et par zoom,
  https://github.com/tilezen/joerd/blob/master/docs/data-sources.md (lu le 2026-12-08 : SRTM 30 m en France aux zooms
  10 à 15, EU-DEM seulement au zoom 9, Autriche 10 m).
- Ce qui existe ailleurs (cité par la proposition, pas consulté en ligne) : CalTopo, ShadeMap, Shadowmap, PeakFinder,
  PhotoPills, Planit, ATAK.

## 3. Mesures (détail : spécification § 10)

| Mesure | Résultat |
|---|---|
| Soleil, hauteur et azimut contre le SPA (6 lieux, 2026–2030) | écart max 0,008 à 0,017° (hauteur), 0,011 à 0,084° (azimut) |
| Lever, coucher par itération contre le SPA | ± 3 à 4 s aux latitudes moyennes ; jusqu'à 16 min près des jours polaires |
| Même chose avec la méthode de la Library | ± 32 à 35 s (Chamonix, Paris), 9 min (Tromsø) |
| Ombre : balayage contre lancer de rayons (Rust, tuile 256², zoom 13) | 99,6 à 100 % de pixels identiques ; 2,6 à 8,1 ms contre 90 à 657 ms |
| Même balayage sur la JVM (HotSpot) | 2,1 à 8,3 ms après chauffe : aussi rapide que Rust sur ce calcul |
| Ombre avec les bandes de distance (13, 12, 11, 10) | 99,94 à 100 % des pixels identiques à la référence |
| Champ de vision au zoom 13, Rust (JVM) | 4,4 (5,8) ms à 2,5 km, 21,5 (26) ms à 5 km, 82 (119) ms à 10 km ; le premier hectomètre lu au mètre ajoute 2 à 20 ms (Rust : 6,6, 23 à 27, 104 à 110 ms) |
| Champ de vision avec les bandes | 98,5 à 99,7 % des points identiques ; 486 échantillons par rayon au lieu de 844 à 10 km (395 et 752 sans le premier hectomètre au mètre) |
| Champ de vision contre ligne de vue (`test_view.py`, 3 × 1 500 points tirés au hasard) | même verdict sur 98,7 à 99,3 % des points, les autres à moins de 6 m de la limite ; 99,8 % et moins de 1 m avec le zoom 13 partout et 5 760 rayons ; avant la correction, depuis un sommet : 26 désaccords, jusqu'à 140 m d'écart |
| Horizon d'un point (720 rayons jusqu'à 60 km) | 28 à 36 ms en Python vectorisé ; stable dès 15 km de portée, 5 km insuffisants |
| Soleil direct au centre de Chamonix | 12:09 → 16:06 le 8 déc., 09:25 → 17:22 le 20 mars, 07:37 → 18:48 le 21 juin |
| Sensibilité : relief faux de 10 m | heures déplacées de 20 à 60 s ; 30 m d'erreur sur une crête à 2 km : 3 à 6 min estimées |
| Vue depuis le haut du relief au Brévent selon la règle près de l'œil (`test_view.py`, partie 4) | visible 15,4 % (sol au mètre), 12,4 % (nœuds de la grille), 15,5 % (une maille ignorée), 20,9, 31,5 et 39,7 % (sol plus bas que l'œil ignoré jusqu'à 30, 60, 100 m), 52,9 % (altitude connue, 2 525 m) ; Chamonix vu seulement avec 100 m ignorés ou l'altitude connue ; même verdict que la ligne de vue sur 1 489 à 1 498 points sur 1 500, les autres à moins de 3,4 m de la limite |
| Relief lissé comme le SRTM contre relief à 10 m (Innsbruck, 9 sommets, `near_field.py`) | même verdict 84,7 % (sol au mètre), 83,9 à 86,0 % (autres règles), **90,8 % avec l'altitude connue** (lissage 20 m ; 10 m : 86,5 → 93,1 % ; 30 m : 83,6 → 89,4 %) ; ignorer le sol plus bas que l'œil sur 60 à 100 m fait « voir » depuis une crête 95 à 100 % d'un lieu caché |
| Coût des règles près de l'œil (Rust, 5 km) | 25 à 28 ms (sol au mètre), 24 à 31 ms (altitude connue), 24 à 35 ms (autres règles) : dans le bruit de la machine |
| Altitudes d'une zone hors ligne (zooms 9 à 13, marges jusqu'à 60 km) | 12 Mo (5 km), 15 Mo (10 km), 24 Mo (20 km), 51 Mo (40 km), en Mo de 10^6 octets (11,9, 14,4, 22,5 et 48,5 Mio) |

## 4. Brique de la Library reprise : `astro-soleil-lune`

- **Reprise** : les formules NOAA de `SolarCalculator` (siècle julien, longitude et anomalie moyennes, équation du
  centre, obliquité, déclinaison, équation du temps) sont la base de `fr.toolmap.core.sun` ; elles ont été recopiées
  telles quelles dans le prototype (`tools/relief/sun.py`) et validées contre le SPA.
- **Ce qu'elle a donné** : un calcul juste et hors ligne, sans dépendance, prêt à porter en Kotlin.
- **Ce qui manquait** : la hauteur et l'azimut à une heure quelconque, la réfraction, les crépuscules nautique et
  astronomique, l'heure dorée et l'heure bleue ; et la précision des événements (déclinaison prise à midi : ± 35 s,
  jusqu'à 9 min aux hautes latitudes).
- **Retour proposé à la Library** (à décider par le Master) : y verser `Sun.position` et `SunDay` une fois écrits en
  Kotlin (P41.4.1), avec l'itération qui ramène l'écart à quelques secondes.

## 5. Ce qui n'a pas pu être vérifié

- **Sur un vrai téléphone ou un émulateur** (pas de KVM dans le conteneur) : le coût réel sur ART (le JIT d'Android est
  en général plus lent que celui de la JVM du conteneur), donc le gain réel du moteur Rust, le pas du curseur d'heure
  et le nombre de tuiles d'ombre calculables pendant un glissement ; la chaleur et la batterie pendant l'usage.
- **Sur la vraie carte** : la lisibilité de l'ombre et du champ de vision au-dessus des cartes réelles (IGN, OSM), en
  plein soleil et en mode nuit ; les aperçus ont un fond simulé ; ceux de la question 9 sont posés sur des captures de
  l'application sur OpenStreetMap, de jour et en thème clair (§ 20).
- **Sur le terrain** : l'heure réelle d'arrivée du soleil derrière une crête comparée au calcul (erreurs du SRTM dans
  les falaises, arbres) ; un point visible annoncé et vraiment vu.
- **Sur un relief fin en France** : le service d'altitudes de l'IGN (`data.geopf.fr`) est fermé à ce conteneur (refus
  du proxy, 403) ; la vue depuis le Brévent n'a pas été comparée à un relief à 1 ou 5 m. Le contrôle a été fait sur le
  relief à 10 m de l'Autriche, lissé comme le nôtre (spécification § 10). L'altitude de la position (GPS, baromètre)
  et son incertitude n'ont pas été essayées sur un sommet.
- **Hors ligne** : le comportement avec des altitudes en partie téléchargées (prévu aux § 9 et 11.1 de la
  spécification, pas essayé).
- Les écrans proposés sont des reconstitutions HTML, pas des rendus Compose (aucun code d'application dans une
  session de conception). Les aperçus de la carte ne montrent pas les boîtes de la position, de l'échelle et du GPS,
  qui restent à l'écran quand l'outil est ouvert (spécification § 1).
- Les heures sont à l'heure d'hiver de la France (UTC+1) ; un point d'un autre fuseau n'a pas été essayé.

## 6. Découpage proposé en tâches

À ouvrir dans `docs/PLAN.md` par le Master après les choix ; chaque tâche passe par un aperçu validé si elle touche
l'écran (les aperçus de cette session, une fois choisis, en tiennent lieu).

| ID | Tâche | Critères d'acceptation |
|---|---|---|
| P41.4.1 | `:core` `fr.toolmap.core.sun` : `Sun.position`, `Sun.refractionDeg`, `SunDay` (NOAA de la Library, itéré), tests. | Contre une table de référence SPA gardée en test (6 lieux, 2026–2030) : hauteur ≤ 0,02°, azimut ≤ 0,1° ; lever, coucher, crépuscules ≤ 10 s aux latitudes moyennes ; jour et nuit polaires rendent `null` et `polar` juste ; `./gradlew :core:test` vert. |
| P41.4.2 | `:core` `fr.toolmap.core.relief` : `ReliefSampler`, bandes de distance, courbure et réfraction, `Horizon`, `TerrainSun` ; `:data` : cache de tuiles décodées partagé avec le masque d'altitude. | Sur relief synthétique : un mur de hauteur et distance connues donne l'angle attendu à 0,01° ; la chute à 10 km vaut 6,8 m (k = 0,13) ; un horizon incomplet le dit, rayon par rayon ; soleil direct d'un point au relief connu à 5 s près ; avec des altitudes retirées, `lastDirectSun` n'est jamais plus tôt qu'avec le relief complet et se dit incomplet quand il en manque dans les directions utiles (spécification § 11.1) ; aucune tuile lue deux fois (cache). |
| P41.4.3 | Ombre et pentes au soleil (question 2 b) : `ShadowSweep` en Kotlin (référence), avec l'éclairement des pentes pour l'orange, noyau Rust `reliefShadow`, parité, mesure sur l'émulateur. | `EngineParityTest` au bit près sur grilles et soleils tirés au hasard, ombre et orange ; ≥ 99,5 % de pixels identiques au lancer de rayons de référence ; une pente plane face au soleil reçoit l'orange attendu (formule de la spécification § 6.2) ; temps par tuile mesuré sur l'émulateur (Kotlin et Rust), ombre et orange ensemble, et consigné ; le noyau qui refuse retombe sur Kotlin et le signale. |
| P41.4.4 | `:data` : calque `relief-shadow` (ombre et orange) servi par `TileInterceptor` (soleil dans l'adresse), calcul par tuile d'altitude, découpe aux zooms 14 à 17, altitudes manquantes ; l'ombre de maintenant dans le favori « Couverture », au pas de 5 minutes (réponse 17 a de `p41-couches`, spécification § 13). | Tuile identique à la référence pour une position du soleil ; hors ligne, aucune requête réseau ; altitudes absentes : tuile non dessinée et `Problems.expected` ; tests d'adresse et de découpe ; dans « Couverture », l'ombre de l'heure du téléphone, recalculée au pas de 5 minutes. |
| P41.4.5 | `:app` : l'outil « Soleil et vue » (onglets), onglet Soleil (date, curseur, légende « Ombre du relief » et « Soleil de face »), calque de l'ombre et de l'orange (2 b, aperçu 8), fiche du point avec la bande d'horizon (3 a, aperçu 9), ligne « Soleil et vue d'ici » du menu d'un point sous « Mesurer depuis ici » (1 b, aperçu 3) ; ligne « Ombre du soleil » au catalogue, dans le groupe « Données ouvertes » (réponse 21 a de `p41-couches`, spécification § 13) ; l'outil part du waypoint ou de la position sous le point central (spécification § 1). | Rendus Robolectric conformes aux aperçus validés (3 et 8 le 2026-12-08, 9 le 2026-12-09) ; capture de l'émulateur à côté de l'aperçu ; bande d'un jour d'été conforme à l'aperçu 15 (écart : nouvel aperçu) ; ombre et orange par-dessus une couche de pentes, sans note ni « Masquer » (9 b, spécification § 6.2), conformes aux aperçus 18 et 25 (refaits sur OpenStreetMap, § 20 ; validés sur la 3e page de choix, § 23) ; légende du panneau aux couleurs de la spécification § 13 ; ombre recalculée au lâcher du curseur ; ligne « Ombre du soleil » conforme à l'image `02-cartes-disponibles-un-groupe` de `p41-couches` ; `docs/specs/ui-index.md` à jour. |
| P41.4.6 | Hors ligne : la ligne « Altitudes (soleil, vue) » d'« Enregistrer une zone » (question 7 a, 2026-12-09), une ligne de plus, chacune sa case, qui compte ce qu'elle ajoute (10 a, image 28), cochée quand l'outil a servi et aussi quand « Heure de demi-tour » est allumée (réponse 17 a de `p41-sortie`) ; le résumé de « Cartes » repliée qui nomme les altitudes et coupe d'abord les noms des cartes (11 a, images 30 et 32) ; une ligne n'est plus repérée par sa source (`AreaRow`, `setAreaChecked`, `rowFigures`, `ZoneEstimate.perSource`) ; une étendue par zoom pour la source d'altitude ; 124 Kio la tuile d'altitude tant que moins de 20 tuiles de la source sont enregistrées pour la moyenne (`MIN_SAMPLE`, spécification § 9). | Taille annoncée à 20 % près de la taille téléchargée ; chaque tuile comptée et téléchargée une fois ; rendus conformes aux images 28, 30 et 32 (« n sur n » et la mention entiers quand la place manque) ; la ligne cochée quand l'outil a servi ou quand « Heure de demi-tour » est allumée, et décochable ; l'outil marche hors ligne sur la zone enregistrée et dit « Altitudes manquantes » ailleurs. |
| P41.5.1 | `:core` : `Viewshed` (résultat polaire, dégagement en mètres, réfraction lumière ou radio) et `LineOfSight`, le sol lu au mètre sur les 100 premiers mètres, l'œil sur `max(relief, altitude connue)` (question 8) ; noyau Rust `viewshedRays` et parité. | Sur un plan, l'horizon visible est à `√(2Rh / (1 − k))` à 1 % près ; un mur cache ce qu'il doit, dans toutes les directions ; A voit B si et seulement si B voit A à hauteurs égales ; bandes ≥ 98 % identiques au zoom 13 partout ; pour des points P tirés au hasard autour d'un sommet, d'un fond de vallée et d'une pente, le champ de vision en P et `LineOfSight(A, P)` donnent le même verdict, sauf à quelques mètres de la limite (comme `tools/relief/test_view.py`) ; depuis des sommets abaissés par le relief, avec leur altitude connue, même verdict qu'un relief plus fin sur au moins 5 points de pourcentage de plus qu'avec le relief seul (`tools/relief/near_field.py` : 90,8 % au lieu de 84,7 %) ; une altitude connue plus basse que le relief ne change rien ; l'altitude de la position n'est prise qu'une fois son incertitude retranchée ; parité au bit près. |
| P41.5.2 | `:data` : calque `relief-view`, du résultat polaire aux tuiles sans trigonométrie. | Tuile conforme au résultat polaire ; parité ; cache par observateur et réglages. |
| P41.5.3 | `:app` : onglets Vue et Ligne de vue : visible coloré (4 a), une personne visée au départ (5 a), altitude connue du point (8 a), par-dessus une couche de pentes (9 b, aperçu 21, validé sur la 3e page de choix, § 23) ; profil d'altitude existant avec la ligne de vue (aperçus 11 et 14). | Rendus conformes aux aperçus validés, capture de l'émulateur ; verdict et dégagement justes sur un cas de test ; le panneau dit l'altitude de départ et sa source (waypoint, position, relief). |
| P41.5.4 | Pour P41.12 : hauteur de mât, réfraction radio, union de plusieurs antennes (meilleur dégagement), résultats gardés par antenne. | Test : l'union vaut le maximum des dégagements ; coût mesuré pour 10 antennes à 20 km ; interface relue avec la session `p41-couches`. |

Ordre conseillé : P41.4.1 et P41.4.2 (sans écran, débloquent P41.6), puis P41.4.3 et P41.5.1 (calculs et mesures sur
l'émulateur), puis P41.4.4, P41.5.2, P41.4.5, P41.5.3, P41.4.6 ; P41.5.4 avec P41.12.

## 7. Décisions d'architecture proposées (à numéroter par le Master)

1. **Le soleil dans `:core`, sans dépendance** : formules NOAA de la brique `astro-soleil-lune` de la Library,
   étendues à toute heure et itérées pour les événements ; instants en millisecondes UTC, affichage dans le fuseau du
   téléphone. Pas de bibliothèque d'éphémérides.
2. **Une brique « relief » pour l'ombre, l'horizon, la vue, la ligne de vue et les antennes** : lecture des tuiles
   Terrarium par bandes de distance (zoom 13 près, jusqu'au zoom 9 à 60 km), courbure de la Terre et réfraction
   terrestre (k = 0,13 lumière, 0,25 radio), altitude inconnue jamais inventée ; `ReliefSampler` dans `:core`, cache de
   tuiles décodées dans `:data`, partagé avec le masque d'altitude (ADR-068).
3. **L'ombre et la vue sont des calques de tuiles calculées**, pas des recettes de carte : `relief-shadow` et
   `relief-view` servis par `TileInterceptor`, jamais enregistrés, calculés par tuile d'altitude (zoom ≤ 13) et
   découpés au-delà ; ombre par balayage sur grille tournée ; recalcul au lâcher du curseur.
4. **Noyaux du relief dans le moteur natif (ADR-119), activés sur mesure** : `reliefShadow` et `viewshedRays` en Rust
   avec leur référence Kotlin, parité au bit près (pas de trigonométrie dans les noyaux, `f64`, même ordre) ; le
   noyau Rust ne devient le chemin par défaut que si la mesure sur l'émulateur montre un gain (proposé : au moins 1,3
   fois) ; sinon un ADR nuance l'ADR-119 pour ces calculs.
5. **L'heure limite de l'alerte de demi-tour est le dernier soleil derrière les crêtes au point d'arrivée**
   (`TerrainSun.lastDirectSun`, question 6 c, choix de l'utilisateur du 2026-12-08) : horizon du point calculé dès
   qu'il est connu et gardé avec la sortie ; quand des altitudes manquent dans les directions utiles, le plus tôt de
   ce dernier soleil avec le relief connu et du coucher du soleil sans relief, donné comme une heure « au plus tard »
   et dit dans l'alerte (spécification § 11.1). Les mots et la marge sont à la session `p41-sortie`.

## 8. Domaines réseau

Un domaine fermé : `data.geopf.fr` (service d'altitudes de l'IGN, pour comparer la vue à un relief fin), refusé par
le proxy (403). Je ne l'ai pas demandé : le relief à 10 m de l'Autriche, sur le même hôte que les autres tuiles, a
suffi au contrôle (§ 12). Joints sans difficulté : `s3.amazonaws.com` (tuiles Terrarium), `github.com` et
`raw.githubusercontent.com`, `pypi.org` (numpy, pillow, pvlib), `fonts.googleapis.com`. Une gêne : Robolectric n'a pas
réussi à télécharger lui-même `android-all-instrumented` (erreur d'entrée-sortie de son `MavenArtifactFetcher`) ; je
l'ai placé dans `~/.m2` depuis `maven-central.storage-download.googleapis.com`, puis les rendus ont marché.

## 9. Pour les autres sessions

- **`p41-sortie` (P41.6)** : l'utilisateur a choisi le dernier soleil derrière les crêtes au point d'arrivée (6 c),
  transmis par la session maître. Il faut P41.4.1 et P41.4.2 (`Horizon`, `TerrainSun.lastDirectSun`) et les altitudes
  autour de ce point (environ 60 tuiles et 8 Mo). Leur spécification prévoit, sans altitudes, un repli sur le coucher
  dit dans la feuille de départ (tâche P41.6.8) : la spécification § 11.1 le garde quand aucune altitude n'est là et
  le précise pour un horizon incomplet (heure « au plus tard », le plus tôt du dernier soleil avec le relief connu et
  du coucher), pour un point d'arrivée à l'ombre tout le jour (coucher) et pour les jours polaires.
  Avec la réponse a de la question 7 (2026-12-09), ces altitudes s'enregistrent aussi avec une zone (ligne
  « Altitudes (soleil, vue) ») : hors réseau, l'alerte les a quand le point d'arrivée est dans une zone enregistrée
  avec cette ligne, et garde son repli ailleurs (§ 18).
- **`p41-couches` (P41.12, mode antennes ; favori « Couverture » et pastille « Légende »)** : `Viewshed.compute` avec
  hauteur de mât, cible à 1,5 m, réfraction radio, dégagement en mètres et union des antennes (spécification § 11.2,
  tâche P41.5.4). Le modèle radio reste à eux. Pour le favori « Couverture » et la pastille « Légende » commune (leurs
  réponses 8 et 9 du 2026-12-09) : les couleurs et les libellés de l'ombre, du soleil de face et du visible sont à la
  spécification § 13 ; à accorder avec eux, l'heure que montre l'ombre dans le favori, hors de l'outil (proposé :
  maintenant, § 19.3).
- **`p41-pente-zone` (P41.1, pente et orientation)** : la carte des pentes lit les mêmes altitudes. `ReliefSampler`, le
  cache de tuiles décodées et le calcul de la pente et de l'orientation par pixel peuvent être communs. L'utilisateur a
  retenu l'orange des pentes au soleil (2 b) : posé sur leurs couches (IGN Pentes, niveaux de risque, jaune, orange,
  rouge), il en change le sens des couleurs, et l'ombre aussi. C'est la question 9 (§ 15.2) : l'utilisateur a répondu b,
  tout au-dessus (2026-12-09), réponse que la session maître leur a transmise ; rien à déclarer de leur côté, et ce que
  cela fait à leurs couleurs : spécification § 11.3.

## 10. Idées pour plus tard (à classer par le Master dans `docs/idees-futur.md`)

- La Lune : lever, coucher, phase et position (photographie de nuit, Voie lactée) ; la brique de la Library s'appelle
  « soleil-lune ».
- La carte des heures de soleil cumulées sur une journée (bivouac, neige qui ramollit).
- « Quand le soleil (ou la Lune) passe-t-il derrière ce sommet ou dans cette brèche ? » : la recherche inverse des
  photographes.
- Les noms des sommets sur la bande d'horizon (panorama à la PeakFinder) : il faudrait une base des sommets.
- Lecture automatique de l'ombre au fil de la journée (animation).
- L'ombre et le champ de vision dans l'impression PDF.
- La ligne de vue depuis la position GPS en direct vers un waypoint (« le refuge me voit-il maintenant ? »).
- La zone de Fresnel pour la portée des talkies-walkies (fréquence, marge), au-delà de la vue directe.
- Le fuseau horaire du point (carte des fuseaux hors ligne) pour les heures d'un lieu à l'étranger.
- L'altitude d'un sommet touché sur la carte, prise dans une base des sommets (la même que pour les noms) : la vue
  juste depuis un sommet sans waypoint (question 8, limite).

## 11. Pourquoi les aperçus 11 et 14 semblaient se contredire (essai de la session maître, 2026-12-08)

Ce paragraphe parle des aperçus de la première correction, où A était le plus haut du relief (2 474 m). Depuis le
deuxième essai, ils partent du waypoint du Brévent (§ 12).

La session maître a vu, pour le même observateur A (2 474 m), un profil de A vers B (aperçu 14) qui descend en pente
creuse jusque vers 2,4 km, et pourtant rien de visible le long du trait A → B dans le champ de vision (aperçu 11), puis
une tache visible tout près de B, que 14 dit caché.

**Vérifié, et juste** : l'orientation (azimut compté du nord dans le sens des aiguilles d'une montre, lignes des
tuiles du nord vers le sud, x vers l'est et y vers le sud, passage du résultat polaire à la carte). Le test
`tools/relief/test_view.py` le montre sur un relief de synthèse défini en latitude et longitude (un mur à 1 km dans
six directions cache ce qui est derrière lui et rien d'autre, pour les deux calculs) et sur les tuiles (le mont Blanc,
l'aiguille Verte, l'aiguille du Midi et le Brévent sont là où ils doivent être). Une erreur d'axe y est prise : en
inversant y dans le champ de vision, le test échoue.

**Trouvé, et corrigé** : le champ de vision lisait le sol à 6,6 m, puis tous les 13 m. Depuis le haut arrondi d'un
sommet, c'est trop peu : 0,4 m de sol à 16 m de A cachent 92 m à 3,6 km. Sur 1 500 points tirés au hasard autour du
sommet, les deux calculs d'avant donnaient un verdict différent pour 26, avec jusqu'à 140 m d'écart ; la ligne de
vue, au pas de 5 m, manquait elle aussi parfois le haut du sommet (comparée à une ligne de vue au pas de 25 cm : 6
points sur 1 000, jusqu'à 43 m). Les deux lisent maintenant le sol au
mètre sur les 100 premiers mètres (spécification § 7.1 et § 7.2) : même verdict sur 98,7 à 99,3 % des points tirés
au hasard autour du sommet, du centre de Chamonix et d'une pente, les autres à moins de 6 m de la limite. Le visible
passe de 19 à 17 % ; la ligne de vue vers B ne change pas (relief à 3,3 km, 1 825 m, 71 m au-dessus de la ligne).

**Pourquoi le trait A → B est caché presque partout**, alors que le profil paraît creux :

1. **Le haut du sommet cache la pente.** L'œil est 1,7 m au-dessus du point le plus haut d'un sommet arrondi (le haut
   du Brévent dans ce relief : 2 474 m, pour 2 525 m en vrai). À 16 m de A, le sol n'est que 1,4 m plus bas que le
   sommet ; la ligne de vue vers un point de la pente descend plus vite (22 à 48 %) et passe 0,1 à 4,6 m sous ce sol.
   Tous les points du trait sont cachés par le sommet lui-même.
2. **Des ressauts de 6 à 30 m** sur la pente (à 0,26, 0,96, 1,61, 2,65 et 3,31 km) cachent en plus le terrain juste
   derrière eux.

| Point du trait A → B | Le plus haut au-dessus de la ligne de vue | Il manque au point visé |
|---|---|---|
| 0,18 km (2 392 m) | le haut du sommet, 7,2 m à 48 m de A | 47 m |
| 0,36 km (2 302 m) | un ressaut à 0,26 km, 11,8 m | 103 m |
| 1,08 km (2 109 m) | un ressaut à 0,96 km, 11,6 m | 157 m |
| 1,44 km (1 982 m) | le même ressaut, 14,8 m | 215 m |
| 1,80 km (1 881 m) | un ressaut à 1,61 km, 7,6 m | 246 m |
| 2,16 km (1 819 m) | le haut du sommet, 2,0 m à 23 m de A | 240 m |
| 2,88 km (1 842 m) | un ressaut à 2,65 km, 29,7 m | 78 m |
| 3,60 km, B (1 690 m) | le relief à 3,31 km, 71,2 m | 92 m |

Le graphique du 14 ne peut pas le montrer : il met 866 m de dénivelé sur 120 px de haut (7,2 m par pixel) et 3,6 km
sur 336 px. Les 4,6 m à 16 m de A y tiennent dans moins d'un pixel, contre le bord gauche, et un ressaut de 10 à 15 m
en deux pixels. Le champ de vision et la ligne de vue disent la même chose ; c'est le profil qui, à cette échelle,
paraît plus creux qu'il n'est.

**La tache près de B** est à côté du trait, sur un terrain plus haut : dans l'aperçu refait, rien n'est visible à moins
de 250 m de B ; le point visible le plus proche est à 256 m de B, 250 m à gauche du trait (vu de A), à 1 839 m (B :
1 690 m), tout juste visible (0,1 m de marge).

**Ce qu'on en tire pour l'outil** : depuis le point le plus haut d'un sommet arrondi, le sommet lui-même cache les
pentes raides juste en dessous. C'est vrai sur le terrain, où il faut s'avancer au bord pour voir en contrebas, mais
le relief à 30 m arrondit et abaisse aussi les sommets pointus. La spécification le disait alors dans ses limites :
pour voir une pente, placer le point au bord de cette pente. Le deuxième essai de la session maître a montré que cela
ne suffisait pas (depuis le Brévent, l'outil cachait Chamonix) : voir le § 12.

**Les deux autres corrections** : le menu d'un point montrait 45.83200, 6.86500 (le sommet du mont Blanc) avec
« 282 m · relief », valeur du test de rendu. Il montre maintenant « 4771 m · relief », l'altitude que le relief
(tuiles Terrarium au zoom 13, comme l'application) donne à ces coordonnées : rendu 01 refait en changeant cette seule
valeur dans `CenterQuickMenuRenderTest` le temps du rendu (changement non gardé), puis 02 et 03 ; les légendes disent
que ce sont des valeurs d'exemple. Dans 02 et 03, l'icône d'altitude est celle de l'application (`ic_wp_peak`, le
triangle de 01) au lieu de deux sommets pleins.

## 12. Le sommet arrondi : parades mesurées (deuxième essai de la session maître, 2026-12-08)

La session maître a relevé que, depuis le haut du Brévent (aperçu 11), l'outil cachait presque toute la pente et le
fond de la vallée de Chamonix, à 2,5 km au sud-est et 1 400 m plus bas, alors que le Brévent est le belvédère connu
pour voir Chamonix et le massif.

**Cause** : le relief à 30 m (SRTM) abaisse et arrondit les sommets. Au Brévent, il dit 2 474 m au plus haut et
2 466 m au point du sommet, pour 2 525 m. L'œil, 1,7 m au-dessus de ce dôme, a devant lui un sol qui s'arrondit : de
15 à 100 m de lui, ce sol dépasse déjà la ligne vers le fond de la vallée. Du vrai sommet, 51 à 59 m plus haut, la
pente raide est sous les yeux. La lecture du sol au mètre (§ 11) n'y est pour rien : elle lit juste le relief qu'on
lui donne ; c'est le relief qui est faux au sommet.

**Parades mesurées** (`tools/relief/test_view.py` partie 4 sur Chamonix, `tools/relief/near_field.py` contre un relief
à 10 m, `tools/relief/bench/` pour le temps ; spécification § 10) :

| Parade | Depuis le haut du relief au Brévent : visible, Chamonix | Désaccords avec la ligne de vue, sur 1 500 points | Même verdict que le relief à 10 m (9 sommets, lissage 20 m) | Temps (Rust, 5 km) |
|---|---|---|---|---|
| Aucune : le sol lu tous les mètres (aperçus de la première correction) | 15,4 % ; caché (il manque 741 m au centre) | 4 | 84,7 % | 25 à 28 ms |
| Le sol lu aux nœuds de la grille, sans interpolation, près de l'œil | 12,4 % ; caché (814 m) | 2 | 83,9 % | 26 à 33 ms |
| Le sol ignoré à moins d'une maille (13 m), comme beaucoup d'outils SIG | 15,5 % ; caché (741 m) | 4 | 84,9 % | 24 à 28 ms |
| Le sol plus bas que l'œil ignoré jusqu'à 30 m | 20,9 % ; caché (520 m) | 4 | 84,9 % | 27 à 34 ms |
| … jusqu'à 60 m | 31,5 % ; la moitié de la ville (centre caché, 16 m) | 6 | 84,9 % | non mesuré |
| … jusqu'à 100 m | 39,7 % ; vu (96 % de la ville) | 7 | 85,0 % | 26 à 35 ms |
| **L'altitude connue (2 525 m) : l'œil sur `max(relief, altitude connue)`** | **52,9 % ; vu (97 % de la ville)** | 11 | **90,8 %** | **24 à 31 ms** |

Les désaccords avec la ligne de vue sont tous à moins de 3,4 m de la limite pour les deux calculs : chaque parade
s'applique de la même façon aux deux. Les temps des parades sont dans le bruit de la machine partagée (± 20 %).

- **Les deux parades suggérées ne tiennent pas.** Les nœuds de la grille aggravent (12,4 % au lieu de 15,4 % ; 83,9 %
  au lieu de 84,7 % contre le relief fin) : un nœud voisin, pris à sa pleine hauteur, peut dépasser le sol interpolé
  sous l'œil et cacher la pente. Ignorer une maille ne change rien : le sol qui cache est entre 15 et 100 m de l'œil,
  pas dans la première maille.
- **Ignorer le sol plus bas que l'œil sur 60 à 100 m** montre Chamonix, mais ce réglage ne sait pas s'il est sur un
  sommet arrondi par le relief ou sur un vrai replat : depuis un point de crête au-dessus d'Innsbruck d'où le relief à
  10 m ne voit rien de la vieille ville, il en montre 95 à 100 %. Contre le relief fin, il ne gagne rien (85,0 %).
- **L'altitude connue corrige la cause** : l'œil est remis à la hauteur du vrai sommet. Elle ne dépend d'aucun réglage
  de distance, ne joue que si elle dépasse le relief (surtout aux sommets et sur les crêtes, que le relief abaisse) et
  ne coûte rien (un `max`). Contre le relief fin, depuis le vrai sommet : 90,8 % de même verdict au lieu de 84,7 %
  (lissage 10 m : 93,1 au lieu de 86,5 ; 30 m : 89,4 au lieu de 83,6) ; le pire sommet passe de 67,0 à 86,5 %. Fausse
  de 10 m vers le bas, elle garde la moitié du gain (88,0 %) : d'où, pour la position sur place, l'altitude moins son
  incertitude, qui ne fait jamais voir plus loin que du vrai point. Elle vient d'un waypoint (`ele`, saisie dans sa
  fiche ou d'un GPX) ou de la position (`AltitudeStatus`) ; un point touché sur la carte n'en a pas.
- **Recommandé : l'altitude connue** (question 8 a), le sol toujours lu au mètre près de l'œil. **Limite**, dite en une
  phrase dans la question 8 : sans altitude connue (un point touché sur la carte), le relief à 30 m abaisse et arrondit
  les sommets, et la vue depuis un sommet en montre à peu près la moitié (13 % au lieu de 23 % sur ces 9 sommets).

**Refait avec la parade** : aperçus 11, 12 et 14, depuis un waypoint au sommet du Brévent qui porte 2 525 m (le relief
y dit 2 466 m) : 63 % de la partie montrée visible (13 % avec le relief seul), Chamonix vu ; le panneau de la vue dit
« Altitude du waypoint ; celle du relief : 2466 m », celui de la ligne de vue « A : Le Brévent (2525 m, altitude du
waypoint) » ; la ligne de vue vers B reste coupée : « un relief à 3,29 km (1824 m) dépasse la ligne de vue de 67 m »
(72 m avec le relief seul). Spécification § 7.1, 7.2, 10 et 12 ; question 8.

## 13. Les nombres à l'écran (troisième retour de la session maître, 2026-12-08)

L'application écrit les altitudes sans espace des milliers (« ↑ 2247 m », « alt. 2247 m », « 1013,25 hPa ») ; mes
aperçus en mettaient (« 2 525 m »). Relevé dans son code (`TrackFormat` dans `:core`, `Formats` dans `:app`), ce
que l'outil reprend :

| Nombre | Fonction de l'application | Exemple | Dans les aperçus |
|---|---|---|---|
| Altitude | `fmt.elevation` (`%d m`) | 2525 m | aligné (09 à 12, 14) |
| Distance | `fmt.distance` : en mètres sous 1 km, deux décimales sous 10 km, une au-delà | 3,29 km | aligné : « 3,3 km » et « 3,6 km » deviennent « 3,29 km » et « 3,57 km » (14), comme dans l'outil Mesure |
| Rayon rond | `fmt.size` | 5 km | déjà juste (11, 12) |
| Azimut | `fmt.bearing` (`%d°`, ou mil, gon selon les réglages) | 153° | déjà juste (07, 08) |
| Durée | `TrackFormat.duration` | 3 h 57 | déjà juste (09, 10) |
| Pourcentage | `%d %%` | 63 % | déjà juste |
| Heure | HH:mm | 17:22 | déjà juste |

- Une seule exception dans l'application : l'échelle « 1:42,071 » (`ScaleBar.ratioText`), séparée par une virgule
  quelle que soit la langue, à dessein (`ScaleRatioTest`). L'outil n'affiche pas d'échelle.
- **Le rendu 13** (l'outil Mesure, « Aujourd'hui ») écrivait « 2.83 km » : Robolectric rendait l'écran en anglais.
  Refait en français (qualificatif `fr-rFR` ajouté dans `ToolsRenderTest` le temps du rendu, changement non gardé) :
  « 2,83 km », « 1,47 km, cap 127° SE », comme sur un téléphone réglé en français. Les rendus 01 et 04 n'ont pas de
  nombre qui dépende de la langue.
- **Captures de l'application réelle** (`docs/previews/p41-captures/`, 0.4.293) : le Menu (`menu.jpg`) est celui du
  rendu 04 ; la carte (`carte.jpg`) a en haut à gauche les boîtes de la position, de l'échelle et du GPS, que mes
  aperçus de la carte ne montrent pas. Elles restent à l'écran quand l'outil est ouvert, comme avec Mesure : la
  spécification le dit maintenant (§ 1), pour que le code ne s'écarte pas des aperçus. Je n'ai pas pris la carte
  réelle comme fond : à l'échelle de la capture (1:42,071, environ 2,7 km de large), le disque de 5 km du champ de
  vision et l'ombre des versants ne tiennent pas dans l'écran.
- La spécification fixe ces formats pour l'outil (§ 1, « Nombres à l'écran ») ; ses textes cités (§ 7.2), les
  questions (« Sans question », question 8, légendes 11, 13 et 14) et ce rapport (§ 12) suivent l'application. La
  prose des documents garde l'espace des milliers.

## 14. Les choix de l'utilisateur (page de choix du 2026-12-08, quatrième message de la session maître)

Réponses écrites mot pour mot sous chaque question (`questions.md`). La spécification décrit maintenant la conception
retenue (statut en tête, § 1, 2, 5, 6.2, 6.3, 7.1, 8, 9 et 11.1).

| Question | Choix | Ce que cela devient | Aperçu retenu |
|---|---|---|---|
| 1. Où ouvrir l'outil | b | Ligne « Soleil et vue d'ici » du menu d'un point, sous « Mesurer depuis ici » | 03 |
| 2. L'ombre sur la carte | b | Ombre bleu-gris et pentes au soleil en orange, légende « Soleil de face » | 08 |
| 3. La fiche du soleil d'un point | a, à étayer ; confirmé le 2026-12-09 | Bande d'horizon (argument du § 14.1 ; « a, garder la bande d’horizon », § 19) | 09 |
| 4. Le champ de vision | a | Visible coloré en sarcelle | 11 |
| 5. Ce que la vue cherche à voir | a | Une personne debout (1,7 m) au départ, le sol au choix | 11 |
| 6. L'heure limite du demi-tour | c | Dernier soleil derrière les crêtes au point d'arrivée, repli écrit (§ 14.2) | aucun : écrans de `p41-sortie` |
| 7. Les altitudes hors ligne | sans réponse ; a le 2026-12-09 | Reposée par la session maître, puis ligne « Altitudes (soleil, vue) » d'« Enregistrer une zone » (§ 18, spécification § 9) | 07d et 07e de `p41-sortie`, puis 28 et 30, et 32 quand la place manque (10 a et 11 a, § 22 et § 24) |
| 8. L'altitude d'où part la vue | a | Altitude connue du point : waypoint, ou position moins son incertitude | 11 et 14 |
| 9. L'ombre sur une couche de pentes (posée le 2026-12-08) | b le 2026-12-09 | Tout au-dessus : l'ombre, l'orange et le visible par-dessus les couches de pentes, sans note ni « Masquer » (§ 19, spécification § 6.2) | 18, 21 et 25 (aujourd'hui : 16 et 23), refaits sur OpenStreetMap (§ 20), validés sur la 3e page de choix (§ 23) |
| 10. Les deux lignes « Altitudes » (posée le 2026-12-09) | a (4e page, transmise le 2026-12-12) | Deux lignes, chacune sa case ; celle de l'outil compte ce qu'elle ajoute, cochée aussi quand « Heure de demi-tour » est allumée (§ 24, spécification § 9) | 28 |
| 11. Les altitudes, « Cartes » repliée (posée le 2026-12-09) | a (4e page, transmise le 2026-12-12) | Le résumé nomme les altitudes et leur poids ; les noms des cartes se coupent d'abord (§ 24, spécification § 9) | 30 et 32 |

L'aperçu 14 (ligne de vue, sans question) accompagne les aperçus retenus. Les images n'ont pas été refaites : la
légende de l'aperçu 09 parle encore de « l'icône du menu d'un point » (variante 1 a) ; avec le choix 1 b, la fiche
s'ouvre par la ligne « Soleil et vue d'ici » (corrigé depuis : § 15.1).

### 14.1 Question 3 : ce que le relief apporte à la fiche du soleil d'un point (texte pour l'utilisateur)

- Sans relief, la fiche ne donnerait que le lever et le coucher du soleil, comme la plupart des applications, pas
  l'heure où il arrive vraiment au point.
- Image 09, centre de Chamonix, 8 décembre : levé à 08:01, le soleil reste caché par les crêtes jusqu'à 12:09, et
  repart derrière elles à 16:06, 42 min avant son coucher.
- Au point : 3 h 57 de soleil sur 8 h 47 de jour ; pour une photo, l'heure dorée du matin est toute cachée, celle du
  soir ne dure que 8 min (15:58 à 16:06).
- La bande montre pourquoi : la crête qui cache le soleil et l'heure où il passe derrière.
- Le dôme (b) dessine le même relief autrement, il ne l'enlève pas. La bande (a) est retenue si cet argument
  convainc l'utilisateur, sinon b.

### 14.2 Question 6 c : l'alerte quand les altitudes autour du point d'arrivée manquent

Une altitude manquante ne cache jamais le soleil : le dernier soleil calculé avec le relief connu ne peut être que
trop tard, jamais trop tôt. L'alerte prend donc le plus tôt de ce dernier soleil et du coucher du soleil sans relief,
le donne comme une heure « au plus tard » et dit que des altitudes manquent ; sans aucune altitude, c'est le coucher
(16:48 au centre de Chamonix le 8 décembre). Un point d'arrivée à l'ombre tout le jour prend aussi le coucher, et le
dit ; un jour ou une nuit polaires n'ont pas d'heure du soleil. L'horizon du point se calcule dès que le point est
connu (en ligne, ses altitudes se lisent à ce moment-là : environ 60 tuiles et 8 Mo) et se garde avec la sortie : il
sert ensuite tous les jours, sans altitudes ni réseau. Détail : spécification § 11.1. La question 7 dit si ces
altitudes peuvent s'enregistrer avec une zone pour le hors-réseau ; ce lien est écrit sous la question 7, pour
l'utilisateur. Réponse du 2026-12-09 : a, elles s'enregistrent avec la zone (§ 18).

### 14.3 Points nouveaux pour la session maître

1. **L'orange, l'ombre et la sarcelle sur les couches de pentes.** Le favori « Rando Hiver » a la couche IGN Pentes
   (jaune, orange, rouge et violet de 30° à plus de 45°, capture `rando-hiver-z14-ign-pentes-100.jpg`), et
   `p41-pente-zone` propose des niveaux de risque en jaune, orange et rouge. Posés dessus, l'orange des pentes au
   soleil fait tirer un jaune de 30 à 35° vers l'orange de 35 à 40°, l'ombre rend un jaune olive, la sarcelle le rend
   vert : les couleurs de la pente perdent leur sens. Piste proposée (spécification § 6.2) : ces couches restent
   au-dessus de l'ombre, de l'orange et de la sarcelle, qui ne se voient que là où elles laissent la carte sans
   couleur, et le panneau le dit. À accorder avec `p41-pente-zone` et à montrer en aperçu avant P41.4.5 ; à vous de
   voir s'il faut en faire une question pour l'utilisateur. Devenu la question 9 (§ 15.2).
2. **D'où part l'outil**, conséquence de 1 b et 8 a : le menu d'un point s'ouvre sur le point central ; l'outil part
   du waypoint qui est sous lui, ou de la position quand la carte la suit, sinon du point central (spécification
   § 1). Rien de nouveau à l'écran : l'en-tête de l'aperçu 11 montre déjà le nom du waypoint et la source de
   l'altitude.
3. **La bande d'horizon en été**, conséquence de 3 a : l'aperçu 09 couvre 95° à 265° d'azimut et monte à 33° ; en
   juin, le soleil se lève vers 55°, se couche vers 305° et monte à 67° à midi. La bande s'élargit à la course du
   jour et monte avec elle (spécification § 5) ; son rendu d'été est à comparer à l'aperçu avec P41.4.5. Rendu
   depuis : aperçu 15 (§ 15.3).

## 15. Le cinquième message de la session maître : légendes, question 9, la fiche en été

### 15.1 Légendes

- Aperçu 09 : « Toucher la carte dans l'onglet Soleil, ou la ligne « Soleil et vue d'ici » du menu d'un point :
  heures du soleil ici », au lieu de l'icône du menu d'un point (1 a). Aucune autre légende ne supposait 1 a ; elles
  disent maintenant la variante retenue (2, 5, 7, 10 et 12 « non retenue » ; 3, 8, 9 et 11 « retenue »), et
  l'introduction de la page les choix du 2026-12-08. `questions.md` : la ligne de l'image 09 dit comment la fiche
  s'ouvre.
- Les 25 rendus sont refaits (824 × 1912 px). Hors légendes, les anciens ne changent qu'au bord de quelques traits
  (anticrénelage) : la page est maintenant à des positions entières (lignes de 22 px dans l'introduction).

### 15.2 Question 9 : l'ombre, l'orange et le visible sur une couche de pentes

- **Captures** : `rando-hiver-z14-ign-pentes-100.jpg` (demandée) et, pour le réglage du favori,
  `rando-hiver-z14-reference.jpg` (IGN Pentes à 30 %) et `rando-hiver-z14-sans-ign-pentes.jpg` (sans la couche), même
  cadrage, de `docs/previews/p41-captures/` (branche `conception/groupes-hierarchiques`). Elles ne sont pas copiées sur
  cette branche : seuls les montages (`carte/pentes*.jpg`) le sont.
- **Recalage** : le centre (première boîte, 45.97860, 6.95670) et l'échelle (1:84,059 sur un écran de densité 2,625)
  donnent 5,08 m par pixel, zoom affiché 14,385, nord en haut. Vérifié sur le relief : la pente du relief corrèle le
  mieux avec les pixels colorés sans décalage (0,543 ; 0,540 à 4 px), et sa moyenne croît d'une classe à la suivante
  (16,9° hors de la couche, puis 29,3°, 31,6°, 34,5° et 40,7° ; chiffres de la septième version, § 16).
- **Scène** : le 8 décembre à 11:00 (soleil à 18,7°, azimut 159,6°), l'ombre couvre 66 % de la carte (la capture
  entière au-dessus de sa barre, § 16.3) ; la vue part d'un point à 1 570 m au-dessus du Tour, rayon 2 km, œil et
  cible à 1,7 m : 54 % visible. Mêmes formules que la spécification (§ 6.2, § 7.1).
- **Variantes** (aperçus 17 à 22 à 100 %, 24 et 25 à 30 %) : a, les couches de pentes au-dessus, recommandée (le
  point 14.3.1) ; b, tout au-dessus, comme validé ; c, comme a, et l'ombre ou le visible hachurés par-dessus les
  pentes. Le panneau de a et de c le dit (note sous la légende ; « Masquer » dans a seulement, § 16.6).
- **Mesures** (spécification § 10 ; tableau pour l'utilisateur sous la question 9) : avec a, l'intérieur des plages
  ne change pas, leurs bords prennent une part de l'ombre (19 % des points jaunes à l'ombre ne se lisent plus comme du
  jaune, tous au bord d'une plage ; les bords hors classe s'assombrissent de 6,4 en moyenne ; § 16.1) ; avec b, à
  100 %, plus aucune pente à l'ombre ou dans le visible ne se lit comme sa plage (écart 18 à 24), et au soleil de face
  22,6 % des points de 40–45° se lisent 35–40° ; avec c, les traits changent 20 à 26 % des points loin des bords
  (§ 16.7), et les bords comme avec a.
- **Ce que la mesure à 30 % a appris** : à 100 %, « au-dessus » par l'ordre des calques et un masque (aucune ombre
  sous les couleurs des pentes) reviennent au même pour l'intérieur des plages ; à 30 %, non. Le masque garde les
  couleurs exactes mais découpe l'ombre en dentelle sur toute la carte ; l'ordre des calques laisse voir l'ombre à
  travers le voile et, à l'ombre, garde l'écart entre plages voisines (35–40° et 40–45° : 13,4 sans l'outil, 14,3 avec
  a, 9,2 avec b). Sous l'orange, il les rapproche un peu (35–40° et 40–45° : 12,6 au lieu de 13,5 ; les deux autres
  paires 17,2 et 14,7 au lieu de 18,8 et 16,4). La règle proposée est donc l'ordre des calques (spécification § 6.2).
- **Risque de l'orange, à 30 %** (ajouté le 2026-12-09, § 16.2) : hors des plages, l'orange du soleil de face imite
  le voile d'une pente. Sous l'orange, parmi les points de la carte à plus de 3 pixels de tout point que la couche
  colore, 26,2 % sont des points dont le voile le plus proche est celui de 35–40°, à moins de 12 (1,2 % sans
  l'outil), et pour 2,4 %, ce voile est plus près que la carte (aucun sans l'outil ; 8,7 % là où l'orange est fort,
  opacité de 0,15 à 0,25) : une pente de 35 à 40° peut se lire là où la couche n'en montre pas. Les trois variantes
  ont ce risque (c'est l'orange lui-même) ; « Masquer » le lève. Écrit dans la question 9 a et la spécification
  (§ 6.2 et § 10).
- **Pour la session « Pente, avalanche, zone et saison »** : la règle, et ce qu'elle lui demande (déclarer ses calques
  de risque comme couches de pentes) : spécification § 11.3.
- **Rien de privé** : les captures viennent de l'émulateur, position simulée au Tour (lieu public), et sont déjà
  publiées sur la branche de conception ; les montages en gardent les boîtes (coordonnées du centre, échelle,
  « ±5 m ↑ 1802 m », simulés). Images JPEG sans métadonnées EXIF (vérifié).

### 15.3 La fiche un jour d'été (aperçu 15)

L'outil le permettait : même point (centre de Chamonix, 1041 m), lundi 21 juin 2027, heure d'été. Soleil direct de
07:37 à 18:48 (11 h 11) ; lever sans relief à 05:42 (azimut 54°), coucher à 21:27 (306°) ; midi solaire à 13:34, soleil
à 67,5° ; heures dorées 05:19–06:28 et 20:40–21:50, toutes deux cachées par le relief ; heure bleue 05:03–05:19 et
21:50–22:05 ; nuit à 22:05. La bande va de 44° à 316° (de E à O écrits dessous) et monte à 72°. Deux règles ajoutées
pour le haut de la bande : l'heure s'écrit sous sa marque (« 14 h »), et la graduation de 70°, qui serait coupée,
n'est pas écrite ; le rendu de décembre n'en change pas (spécification § 5). La carte derrière est ombrée à 10:30
(soleil à 46,8°, azimut 105°) : 3 % d'ombre.

### 15.4 Outils

- `tools/relief/slope_layers.py` (nouveau) : recalage, classes, variantes, mesures et montages de la question 9 ;
  `tools/relief/colour.py` (nouveau) : sRGB vers Lab et CIEDE2000, vérifié sur les paires de Sharma et contre
  scikit-image 0.26.
- `tools/relief/shadow.py` : `depth_at`, le balayage des aperçus sorti de `make_previews.py` pour servir aux deux ; les
  images de `carte/` déjà publiées en sortent identiques à l'octet.
- `make_previews.py` : la fiche et la carte ombrée du 21 juin ; `shoot.js` : rendus 15 à 25, ceux posés sur une
  capture en JPEG (une photo de carte pèse 2 à 3 Mo en PNG ; en 4:4:4 depuis le 2026-12-09, § 16.7).

## 16. Le sixième message de la session maître : contre-essai de la sixième version (6c27e2b)

Sept points (1 à 5 comptent, 6 et 7 mineurs) et trois remarques. Ce qui en a été fait :

### 16.1 Ce que la couche colore vraiment (point 1)

- **Avant** : `slope_layers.py` ne protégeait que les points classés (à moins de 12 d'une couleur de la légende) ;
  les bords des plages et les mélanges de deux classes, que la couche colore aussi, prenaient toute l'ombre (votre
  compte : 94 871 points changés de plus de 15 hors classe, 48 306 sous l'ombre, assombris de 12,1 en médiane). D'où
  le liseré olive autour des plages jaunes de 17, et la ligne « a : 0 · 0 % » qui ne comptait que les points classés.
- **Maintenant** : est couvert par la couche ce qu'elle colore vraiment, lu sur l'écart entre les captures avec et
  sans IGN Pentes. La couverture de chaque point (0 : la carte passe ; 1 : la couleur de la couche seule) s'ajuste
  sur la paire de couleurs de la légende qui explique le mieux cet écart, et vaut 0 sous 3 d'écart (bruit du JPEG).
  À l'intérieur des plages, la couche est opaque : la luminance de la capture n'y suit plus celle de la carte (pente
  0,00 ± 0,01, corrélation 0,03 au plus, sur les points à 4 px du bord) ; un point classé entouré de points classés y
  vaut donc 1, et les autres gardent la couverture ajustée (au bord des plages, médiane 0,95). Variante a : capture +
  (1 − opacité × couverture) × (ce que l'outil change sur la carte sans la couche). C'est ce que l'application
  dessinera avec la couche au-dessus : là où elle ne couvre qu'en partie, une part de l'ombre passe.
- **Comptes** (capture à 100 %, 1080 × 2400) : 1 500 048 points colorés (écart de plus de 5), dont 923 765 classés,
  342 877 bords (plus de 15 sans classe : 37,1 % des classés ; 218 867 sous l'ombre) et 233 406 faiblement colorés.
  7 035 points de la carte ont la couleur d'une classe sans que la couche les colore : ils ne comptent plus comme
  classés.
- **Ligne a mesurée sur ces points aussi** (tableau sous la question 9, spécification § 10) : à l'ombre, les bords
  s'assombrissent de 6,4 en moyenne (médiane 5,1), la moitié (50,3 %) de plus de 5, contre 22,6 et 100 % avec b ;
  au soleil de face 1,3 et 5,2 % ; dans le visible 4,6 et 38,4 %. Les points classés au bord des plages aussi : à
  l'ombre, 19 % des jaunes ne se lisent plus comme du jaune (6, 1 et 1 % pour les autres classes), tous au bord d'une
  plage ; à l'intérieur, aucun.
- **Écrit** : légendes 17 et 20 (« ses plages gardent leurs couleurs, leurs bords en prennent une part »),
  question 9 a, spécification § 6.2 et § 10 ; la phrase « leurs couleurs ne changent pas » a disparu.
- **Images 17 à 25 refaites**, celles à 30 % comprises (a = capture + (1 − 0,30 × couverture) × …). Vu de près
  (17), l'intérieur des plages jaunes reste jaune sous l'ombre ; seul le pixel du bord, mi-jaune mi-carte, prend sa
  part.

### 16.2 L'orange hors des plages, à 30 % (point 2)

- **Mesuré** sur 32 482 points de la carte sous l'orange que la couche ne colore pas (à plus de 3 pixels de tout
  point que la couche colore) ; le voile d'une classe sur un point vaut 0,30 × sa couleur de légende + 0,70 × la
  carte de ce point. Points dont le voile le plus proche est celui de 35–40°, à moins de 12 : 1,2 % sans l'outil
  (23), 26,2 % avec a (24) ou b (25). Plus près du voile d'une classe que de la carte : 0,1 % sans l'outil, 9,8 %
  avec a, dont 2,4 % où le voile le plus proche est celui de 35–40° ; là où l'orange est fort (opacité de 0,15 à
  0,25), 25,2 %, dont 8,7 %. Votre mesure (47 555 points, autre critère) va dans le même sens : 35,6 % lus comme une
  classe voilée au lieu de 22,4 %, 16,7 % comme 35–40° au lieu de 2,8 %.
- **Écrit**, chiffré : question 9 a (« Risque, à 30 % : l'orange imite le voile d'une pente »), spécification § 6.2
  et § 10 (tableau), § 15.2 ci-dessus ; légende 24 (« hors des plages, imite le voile d'une pente »). Les trois
  variantes ont ce risque, c'est l'orange lui-même (avec b, 26,2 % et 9,7 % ; c a l'orange de a) ; « Masquer » le
  lève. Une parade (par exemple, pas d'orange sur une couche de pentes peu opaque) n'est pas dessinée : elle
  repasserait par un aperçu, si l'utilisateur la veut.
- **« Aussi distinctes qu'avant » corrigé** : vrai à l'ombre (22,4, 14,3 et 17,6 au lieu de 18,3, 13,4 et 15,7),
  faux sous l'orange (17,2, 12,6 et 14,7 au lieu de 18,8, 13,5 et 16,4) et, dans le visible, pour le jaune et l'orange
  (15,2 au lieu de 18,8). Questions (9 a et tableau à 30 %), spécification (§ 6.2, § 10), § 15.2, légende 24.

### 16.3 La barre de la capture (point 3)

- Les écrans 16 à 25 montrent la **capture entière, sa barre comprise** : la page ne dessine plus la sienne. La barre
  commence au rang de la capture (1655 dans votre décompte) dans 16 et 23 comme dans les autres ; aucune carte n'est
  plus cachée.
- L'écran fait **916 px CSS** : la capture ramenée à 824 px de large a 1831 rangs ; une rangée de la barre en plus en
  fait 1832, un nombre entier de pixels CSS. Chromium peint une boîte de 915,5 px sur 916 et étirait la carte d'une
  rangée, ce qui floutait les traits et les bords ; maintenant l'image de la page reprend son fond pixel pour pixel
  (écart moyen 0,9 entre les deux, au lieu de 10 au milieu de l'écran avant).
- Outil ouvert, comme `MapChromeLayout` : le panneau est à 12 dp au-dessus de la barre, et la colonne de droite
  (⇄, +, −) monte à 8 dp au-dessus du panneau ; la page la dessine d'après un découpage de la capture
  (`carte/boutons.png`). À sa place d'origine, la carte n'existe pas sur la capture : elle est devinée à partir de ses
  bords (équation de Laplace), couverture de la couche comprise ; il n'en reste de visible qu'une bande d'environ
  8 × 35 px CSS sous le panneau, au-dessus de la barre.
- Légendes 16 et 23 : « capture de l'application entière ».

### 16.4 La course cachée en pointillé (point 4)

Chaque portion de la course, au soleil ou cachée, est un seul tracé (un « M », puis des « L ») : le pointillé court
le long de la course dans 09, 10 et 15. Spécification § 5.

### 16.5 Les heures hors de la course (point 5)

Chaque heure va à la première place autour de sa marque (au-dessus, au-dessous, puis à côté et en biais) où aucun
pixel de la course ni d'une marque ne touche le texte : 3,5 px du trait plein, 2,5 du pointillé, 4,5 du centre d'une
marque, loin des autres heures et des graduations, dans la figure. Vérifié sur les rendus, les heures cachées, avec et
sans la course : 0 pixel de la course ou d'une marque dans la boîte de chacune des 18 heures de 09, 10 et 15 ; écart
le plus petit entre un texte et la course, 3,5 px CSS (« 8 h » en 09). Spécification § 5 (le dôme suit la même
règle).

### 16.6 Les notes de c (point 6)

c n'a pas « Masquer » : les traits montrent déjà l'ombre sur la couche. Ses deux notes sont citées dans la question
9 c et la spécification (§ 6.2) : « Sur IGN Pentes, l'ombre est hachurée : la pente reste lisible entre les traits. »
et « Sur IGN Pentes, le visible est hachuré : la pente reste lisible entre les traits. ». Légendes 19 et 22 : « note
propre à C, sans « Masquer » ».

### 16.7 La part des traits de c (point 7)

- **Mesurée sur les images livrées** (19 et 22 contre 16 ; points classés sur 16, à 2 px au moins du bord de leur
  classe, sous l'ombre ou le visible, hors du panneau et des boutons) : à l'ombre 22,4, 25,5, 25,6 et 21,8 % ; dans
  le visible 20,4, 21,4, 25,6 et 23,8 %. À la résolution de l'écran (3 px du bord) : 22,1, 23,8, 24,3 et 21,4 %, et
  18,4, 21,5, 25,2 et 22,3 %. Les documents disent « 22 à 26 % à l'ombre, 20 à 26 % dans le visible ».
  `slope_layers.py` donne aussi ces parts sur les fonds de la page, avant la compression JPEG, sous le panneau
  compris (`pentes.js`, `hatch_far.page`) : 22,4, 23,3, 22,2 et 22,3 % à l'ombre, 19,0, 21,3, 26,1 et 23,0 % dans
  le visible ; ce ne sont pas les images livrées, et les documents ne les citent pas.
- **Pourquoi vos chiffres étaient plus hauts** (21 à 40 %) : les images étaient en JPEG 4:2:0 (couleur
  sous-échantillonnée par carrés de 2 × 2, qui étalait la couleur des traits fins sur leurs voisins) et la carte y
  était étirée d'une rangée (§ 16.3). Refaite dans ces conditions, ma mesure monte à 24 à 30 % : le 4:2:0 compte pour
  2 à 6 points, l'étirement presque pour rien ; le reste de l'écart tient sans doute à la méthode (marge au bord des
  classes, couleurs de la légende, seuil). Les captures de la question 9 (`carte/pentes*.jpg`) et les rendus 16 à 25
  sont maintenant en JPEG 4:4:4 (`tools/relief/jpeg444.py`) ; les fonds des aperçus 6 à 15 (`carte/carte*.jpg`,
  cartes dessinées depuis les altitudes par `make_previews.py`) n'ont pas changé et restent en 4:2:0.

### 16.8 Les remarques

- **3 a** : « retenue si l'argument du § 14 convainc l'utilisateur, sinon b », dans la légende 09 (et 10),
  l'introduction de la page, la question 3 de `questions.md`, le statut de la spécification, le tableau du § 14 et le
  § 14.1.
- **Heure dorée** : la spécification (§ 3.1) dit que les seuils des crépuscules et des heures dorée et bleue portent
  sur la hauteur géométrique du centre du soleil, sans réfraction ; seuls le lever et le coucher (−0,833°) la
  comptent. Les aperçus calculent ainsi. Avec la réfraction, l'heure dorée du 21 juin 2027 au centre de Chamonix
  finirait le matin à 06:27 et commencerait le soir à 20:41, au lieu de 06:28 et 20:40 (vos chiffres, retrouvés).
- **Heures du panneau** : celles du point de l'outil (spécification § 1) ; les aperçus 17 à 25 les calculent au point
  central de la capture : lever 08:01, midi 12:24, coucher 16:47 (16:46:57). Les heures s'affichent arrondies à la
  minute la plus proche (spécification § 3.2), comme dans les aperçus.

### 16.9 Le reste

- Rendus 01 à 15 refaits : 01, 04, 06 et 13 identiques ; 02, 03, 05, 07, 08, 11, 12 et 14 ne changent que par
  l'anticrénelage, rien de visible : 81, 104, 563, 4 122, 4 230, 610, 625 et 895 pixels, de 26 à 58 niveaux au plus ;
  180 au plus changent de plus de 8 niveaux sur 255 ; 07 et 08 ont environ 4 000 pixels qui changent de 1 ou 2
  niveaux (chiffres corrigés après le septième message, § 17). 09, 10 et 15 changent pour la course (§ 16.4 et
  16.5). 16 à 25 : 824 × 1960 px. La rangée de rendus 15 et 16 ne s'étire plus à la hauteur du plus grand.
- `tools/relief` : `slope_layers.py` (couverture de la couche, écran entier de 916 px CSS, colonne relevée, mesures
  des bords et de l'orange hors des plages, JPEG 4:4:4), `shoot.js` (rendus des captures passés par `jpeg444.py`),
  `jpeg444.py` (nouveau), `README.md`.
- Images sans métadonnées EXIF (vérifié) ; rien de privé ajouté.

## 17. Le septième message de la session maître : contre-essai de la septième version (3daaa5f à 948840d)

Les sept points du sixième message et les trois remarques sont jugés corrigés ; restaient sept défauts, dont trois
visibles sur la page. Ce qui en a été fait :

1. **Légende 17 coupée** : « (couverts en partie) » retiré ; elle tient en deux lignes (« L'ombre et l'orange
   passent sous IGN Pentes : ses plages gardent leurs couleurs, leurs bords en prennent une part ; le panneau le
   dit »). Image 17 refaite.
2. **Légende 25 coupée** : « Ombre et orange par-dessus le voile : plages voisines moins distinctes (35–40° et
   40–45° surtout) ; hors des plages, comme A », en deux lignes. Image 25 refaite.
3. **Légende 09** : les deux accès reviennent, avec la réserve, en deux lignes : « Par la ligne « Soleil et vue
   d'ici » du menu d'un point, ou en touchant la carte (onglet Soleil) ; retenue si le rapport (§ 14) convainc,
   sinon B ». En y mettant la réserve de 3 a, j'avais retiré l'accès par le menu d'un point pour tenir en deux
   lignes, sans l'annoncer. Image 09 refaite. Toutes les légendes ont été mesurées dans Chromium : aucune ne dépasse
   deux lignes ni n'est coupée par sa boîte de 64 px. Les images refaites, seules 09, 17 et 25 changent, et
   seulement dans la bande de leur légende.
4. **Tâche P41.4.5** (§ 6) : « fiche du point, aperçu 9 (3 a) ou 10 (3 b) selon la réponse à la question 3 » ;
   rendus conformes aux aperçus 3 et 8, et à l'aperçu 9 ou 10 selon cette réponse ; la bande d'été (aperçu 15) avec
   3 a. Même réserve au § 1 de la spécification (« la fiche du point ouverte (aperçu 9 ; 10 si la réponse à la
   question 3 est b) »).
5. **Ce que compte la mesure de l'orange** : partout (question 9 a et texte sous le tableau à 30 % des questions ;
   spécification § 6.2 et § 10, texte et tableau ; rapport § 15.2 et § 16.2), « dont le voile le plus proche est
   celui de 35–40°, à moins de 12 ». Le second critère, que le code compte de la même façon, devient « dont le voile
   le plus proche est celui de 35–40°, plus près que la carte ». La marge est « à plus de 3 pixels de tout point que
   la couche colore », comme le code (dilatation de 3) ; son commentaire disait « 3 px at least », corrigé. Vos
   chiffres lus à la lettre (8,7, 58,4 et 59,0 % sur les images 23 à 25) montrent ce que la formulation cachait.
6. **§ 16.9** : « 180 au plus » ne comptait que les pixels qui changent de plus de 8 niveaux. Recomptés entre
   6c27e2b et 3daaa5f, je retrouve vos chiffres : 81, 104, 563, 4 122, 4 230, 610, 625 et 895 pixels (02, 03, 05,
   07, 08, 11, 12, 14), écart maximal de 26 à 58 niveaux, dont 14, 17, 180, 47, 49, 52, 44 et 138 de plus de 8
   niveaux ; 07 et 08 en ont 3 916 et 4 003 qui changent de 1 ou 2 niveaux. Écrit ainsi au § 16.9.
7. **`slope_layers.py`** : le commentaire dit maintenant « 1 dp = 1.0014 CSS px » (2,625 × 412 / 1080), comme le
   code l'emploie. Les deux commentaires corrigés ne changent aucune sortie de l'outil.

Pour information, noté : sur les images livrées, 21,5 et 21,8 % (24 et 25) pour 26,2 % en pleine résolution, même
ordre de grandeur ; les documents gardent le chiffre en pleine résolution, celle de l'écran du téléphone. Le « 66 %
de la carte » vient de la sortie de `slope_layers.py` (« shadow on 66 % of the map ») ; `tools/relief/README.md` dit
comment obtenir le relief (`fetch_dem.py`) et les captures pour le recalculer.

Rien n'est codé.

## 18. La réponse à la question 7 (page de choix du 2026-12-09, transmise par la session maître)

Mot pour mot : « Soleil et vue (N3, N6) — 7. les altitudes hors ligne : a, ligne Altitudes dans Enregistrer une
zone ». Écrite sous la question 7 (`questions.md`), dans le statut de la spécification et à ses § 9 et § 11.1.

- **Retenu** : « Enregistrer une zone » propose une ligne « Altitudes (soleil, vue) », cochée quand l'outil a déjà
  servi : les altitudes autour de la zone jusqu'à 60 km, environ 15 Mo pour une zone de 10 × 10 km, 24 Mo pour
  20 × 20 km (spécification § 9 ; 14 et 23 Mo jusqu'au 2026-12-09 : c'étaient des Mio, § 22.7).
- **Ce qu'elle retire** : la variante b (pas de ligne en plus, et hors ligne des outils réduits aux altitudes déjà
  enregistrées par les cartes selon l'altitude) ; la réserve « si la question 7 la retient » de la tâche P41.4.6
  (§ 6), qui devient ferme ; la question 7 des questions ouvertes (il reste la question 9, et la réserve de 3 a,
  § 14.1).
- **Ce qu'elle ne retire pas** : hors des zones enregistrées avec la ligne, l'outil dit toujours « Altitudes
  manquantes ici : enregistrez la zone », et l'alerte de demi-tour garde son repli (heure « au plus tard », § 14.2).
- **Pour `p41-sortie`** (§ 9) : hors réseau, l'alerte trouve les altitudes de son point d'arrivée dans une zone
  enregistrée avec la ligne.
- **Reste à faire** : l'aperçu de la ligne, avec la tâche P41.4.6 et avant le code, comme tout changement visible. Un
  point à y régler avec `p41-sortie` : la ligne est cochée quand l'outil « Soleil et vue » a servi ; quelqu'un qui
  prépare une sortie avec l'alerte de demi-tour sans avoir ouvert l'outil la trouverait décochée. Réglés depuis :
  l'aperçu (images 28 à 32, réponses 10 a et 11 a) et ce point (réponse 17 a de `p41-sortie` : la ligne est cochée aussi
  quand « Heure de demi-tour » est allumée), § 24.

Rien n'est codé.

## 19. Les réponses aux questions 3 et 9, la légende commune et le SCAN 25 (message de la session maître du 2026-12-09)

Réponses de l'utilisateur (page de choix du 2026-12-09), mot pour mot :

- « 3. la fiche du soleil d’un point : a, garder la bande d’horizon »
- « 9. l’ombre sur une couche de pentes : b, tout au-dessus »

Toutes les questions sont tranchées. Rien n'est codé : le code attend le feu vert de la session maître.

### 19.1 Question 3 : la bande d'horizon gardée

Écrite mot pour mot sous la question 3 (`questions.md`). La réserve « retenue si l'argument du § 14 convainc
l'utilisateur, sinon b » est levée partout : statut et § 1 et 5 de la spécification, légendes 09 (« A retenue ») et 10
(« B non retenue »), introduction et table de la page, tâche P41.4.5 (§ 6), tableau du § 14. Images 09 et 10 refaites :
leur légende change ; sous la légende, seul l'anticrénelage bouge (80 et 1 264 pixels ; aucun et 73 de plus de 8
niveaux). Les autres images, de 01 à 15, sont gardées telles quelles : refaites, elles ne changeaient que par
l'anticrénelage.

### 19.2 Question 9 : tout au-dessus

- **Retenu** : b. L'ombre, l'orange et le visible se posent par-dessus toutes les cartes, couches de pentes comprises,
  sous les traces ; le panneau n'a ni note ni « Masquer » (spécification § 6.2 et § 7.1). L'outil n'a plus à reconnaître
  une couche de pentes : `p41-pente-zone` n'a rien à déclarer (spécification § 11.3).
- **Non retenu** : a et c, marqués ainsi dans la spécification (§ 6.2, § 10, § 11.3), sous la question 9 et dans la
  page. Le code des aperçus propre à a et c (note, « Masquer », hachures) est retiré de `index.html`.
- **Ce que b fait aux couleurs**, écrit dans la spécification (§ 6.2) : à 100 %, plus aucune pente à l'ombre ou dans le
  visible ne ressemble à sa légende, et au soleil de face 23 % du rouge (40–45°) se lit comme l'orange (35–40°) ; à
  30 %, deux plages voisines se rapprochent (à l'ombre, 35–40° et 40–45° à 9,2 l'une de l'autre au lieu de 13,4). Le
  risque de l'orange à 30 % demeure (avec b, 26,2 % et 2,4 %, comme avec a) ; sans « Masquer », on le lève en masquant
  la couche dans « Cartes et calques », comme aujourd'hui. Chiffres des captures retirées ; sur OpenStreetMap : 18 %,
  9,9 au lieu de 14,1, 19,0 % et 2,2 % (§ 20.3).
- **Transmis** par la session maître à « Pente, avalanche, zone et saison » ; ce qui la concerne : spécification § 11.3.

### 19.3 La section « Légende », pour la pastille commune

- **Écrite** : spécification § 13. Libellés « Ombre du relief », « Soleil de face » et « Visible depuis ce point » ;
  couleurs sur la carte (`#23395B` à 46 %, `#F5B041` jusqu'à 34 %, `#14918C` à 40 %) et dans les carrés de la légende,
  tels que dans les aperçus validés 8 et 11 (`#23395B` à 46 %, `#F5B041` à 60 %, `#14918C` à 55 %) ; quand chaque entrée
  s'affiche. Aucune pastille n'est dessinée : la session « Couverture mobile et faune » la dessine et reprend ces
  entrées depuis cette branche.
- **À accorder avec elle** : l'heure que montre l'ombre dans le favori « Couverture », hors de l'outil. Proposé
  (spécification § 13) : maintenant, à la date et à l'heure du téléphone, au pas de 5 minutes, l'heure dite dans
  l'entrée de la légende (« Ombre du relief à 14:35 ») ; rien la nuit (« Soleil couché »), la carte grisée de nuit
  restant à l'outil ; le visible n'est pas un calque de favori (il dépend d'un point). Coût à mesurer avec P41.4.3.
  C'est un changement visible : il passe par l'aperçu de cette session.

### 19.4 Le SCAN 25 : images retirées

Réponses de l'utilisateur sur les licences des cartes (2026-12-09), mot pour mot : « 1. les images avec le SCAN 25 : a,
retirer, refaire sur cartes libres » ; « 2. le SCAN 25 dans l’application : pas de choix — les clés sont ouvert depuis
2025, revérifie » ; « 3. OpenSnowMap : pas de choix — ne change rien ». Règle 11 de `docs/plan-propositions-2026-12.md`
§ 2. La 2 est revérifiée par la session maître ; la 3 ne touche pas cette session.

Retirés de la branche (`git rm` ; l'historique les garde) :

| Fichiers | Ce qu'ils montraient |
|---|---|
| `img/16-pentes-actuel.jpg` à `img/25-pentes30-soleil-B.jpg` (10 images) | Les aperçus de la question 9, posés sur les captures de « Rando Hiver » (SCAN 25 de l'IGN sous IGN Pentes) |
| `carte/pentes.jpg`, `carte/pentes30.jpg` | Ces captures, à 100 % et à 30 %, en fond des aperçus 16 et 23 |
| `carte/pentes-soleil-a.jpg`, `-b.jpg`, `-c.jpg`, `carte/pentes-vue-a.jpg`, `-b.jpg`, `-c.jpg`, `carte/pentes30-soleil-a.jpg`, `-b.jpg` | Les fonds des aperçus 17 à 22, 24 et 25 : les captures, l'outil calculé dessus |
| `carte/boutons.png` | La colonne ⇄ + − découpée de ces captures (les boutons seuls, transparente ailleurs) |

Dans la page, les sections 16 à 25 sont remplacées par une note (aperçus retirés, b retenue, a et c non retenues, à
refaire) ; `tools/relief/shoot.js` nomme et saute un écran absent de la page ; `tools/relief/README.md` et l'en-tête de
`tools/relief/slope_layers.py` disent d'où viendront les captures et que seule b est retenue.

Gardés, sans SCAN 25 : les rendus Robolectric (`rendus/`, images 01 à 05 et 13 : aucune carte) ; les fonds tirés des
altitudes (`carte/carte*.jpg`, images 06 à 15, `make_previews.py`) ; `carte/pentes.js` et `carte/data.js`, des nombres.
Les mesures de la spécification (§ 10) restent : des nombres, faits sur les captures retirées.

### 19.5 Captures demandées à la session maître, sur une carte libre

Pour refaire l'état actuel et b (aperçus 16, 18, 21, 23 et 25) ; a et c, non retenues, ne sont pas refaites :

1. **Cadrage** des captures retirées : centre 45.97860, 6.95670 (au-dessus du Tour, position simulée), échelle 1:84 059
   (zoom 14,385), nord en haut ; même émulateur, écran 1080 × 2400 de densité 2,625, thème clair ; boîtes d'information
   affichées, outil fermé, aucun panneau ouvert.
2. **Fond** : OpenStreetMap, ou une autre carte libre au choix de la session maître, sans le SCAN 25.
3. **Trois captures**, le reste identique : IGN Pentes à 100 % ; IGN Pentes à 30 % (le réglage de « Rando Hiver ») ; IGN
   Pentes masquée (pour lire ce que la couche colore). Noms proposés : `osm-z14-ign-pentes-100.jpg`,
   `osm-z14-ign-pentes-30.jpg`, `osm-z14-sans-ign-pentes.jpg`, dans `docs/previews/p41-captures/`.

Avec elles, `slope_layers.py` recale et refait les fonds, `pentes.js` et `boutons.png`, puis la page reprend les écrans
16, 18, 21, 23 et 25 et `shoot.js` les rend. Les mesures du § 10 de la spécification peuvent être refaites sur ce fond
(les chiffres à 30 % dépendent de la carte sous le voile) ; la réponse 9 b n'en dépend pas. Ce travail attend les
captures et l'ordre de la session maître.

### 19.6 Points pour la session maître

1. Les captures du § 19.5.
2. L'heure de l'ombre dans le favori « Couverture » (§ 19.3), à accorder avec « Couverture mobile et faune ».
3. `docs/previews/p41-captures/rando-hiver-z14-*.jpg` : mes documents les citent comme source des mesures (spécification
   § 6.2 et § 10, `tools/relief/README.md`) et disent qu'elles sortent du dépôt.
4. Je n'ai retiré que mes images (§ 19.4). Les autres dossiers de `docs/previews/` de cette branche viennent de sa base
   (`conception/groupes-hierarchiques`) : je ne les ai pas regardés.

Rien n'est codé.

## 20. Les aperçus de la question 9 refaits sur OpenStreetMap (message de la session maître du 2026-12-09)

La session maître a fait les captures demandées au § 19.5 et vérifié la version précédente (commit 1997260) sans défaut.
Elle a transmis le point 2 du § 19.6 (l'heure de l'ombre dans « Couverture ») à la session des couches, avec la
proposition de la spécification § 13, et traite elle-même les autres dossiers de `docs/previews/` (point 4). Pas de code
avant son ordre.

### 20.1 Les captures

`osm-z14-ign-pentes-100.jpg`, `osm-z14-ign-pentes-30.jpg` et `osm-z14-sans-ign-pentes.jpg` de
`docs/previews/p41-captures/` (branche `conception/groupes-hierarchiques`, commit 4fde72b) : « Rando Hiver » avec
OpenStreetMap à la place du SCAN 25, au cadrage du § 19.5 (45.97860, 6.95670, « 1:84,059 », thème clair, 1080 × 2400,
boîtes affichées, aucun panneau). Elles sont lues sur cette branche-là, comme les précédentes, et ne sont pas copiées
dans `claude/wizardly-curie-wtp8y9`, qui n'a pas le dossier `p41-captures` : une copie de quelques fichiers y
reviendrait à la fusion si la session maître en retirait un. Regardées une à une : la vallée (le tiers gauche) est en
OpenStreetMap, le reste en SnowBase sous IGN Pentes ; aucune ne montre le SCAN 25 ni « IGN Cartes » ; aucune n'a de
métadonnées EXIF. `cartes-et-calques-osm.jpg` n'a pas servi : depuis que les notes de a et c sont retirées, aucun aperçu
de cette session ne montre le panneau « Cartes et calques ». Depuis la fusion du § 21, les captures sont aussi sur cette
branche.

### 20.2 Ce qui est refait

- **Fonds** (`slope_layers.py`, mêmes réglages) : recalage identique à celui des captures retirées (meilleur décalage
  nul ; corrélation 0,56) ; couverture de la couche relue ; fonds de l'état actuel et de b (`carte/pentes.jpg`,
  `pentes-soleil-b.jpg`, `pentes-vue-b.jpg`, `pentes30.jpg`, `pentes30-soleil-b.jpg`), `boutons.png` et `pentes.js`. Le
  script mesure toujours a et c, sans plus les dessiner.
- **Page** : écrans 16, 18, 21, 23 et 25 rétablis (panneaux, boutons relevés au-dessus du panneau), la note des aperçus
  retirés enlevée ; légendes « Refaite sur OpenStreetMap le 2026-12-09. … », mesurées dans Chromium : une ligne de titre
  et deux de texte, rien de coupé ; introduction et table de la page ; aucune erreur dans la console.
- **Images** : 16, 18, 21, 23 et 25 rendues par `shoot.js`, en JPEG 4:4:4 sans métadonnées EXIF. Les images 01 à 15,
  refaites, ne changeaient que par l'anticrénelage : gardées telles quelles. a et c (17, 19, 20, 22 et 24), non
  retenues, ne sont pas refaites.
- **Textes** : spécification (statut, § 6.2, § 10 et § 11.3), `questions.md` (en tête, réponse 9, table des images),
  `tools/relief/README.md` et en-têtes de `slope_layers.py` et `shoot.js` : les nouvelles captures citées comme source à
  la place des `rando-hiver-z14-*.jpg`.

### 20.3 Les mesures refaites (spécification § 10)

Les conclusions de la question 9 ne changent pas : à 100 %, aucune pente à l'ombre ou dans le visible ne ressemble plus
à sa légende ; au soleil de face, une part du rouge se lit comme l'orange ; à 30 %, deux plages voisines se
rapprochent ; l'orange imite toujours le voile d'une pente de 35 à 40°, un peu moins souvent. Les chiffres cités dans la
spécification et les questions :

| Mesure | Captures retirées (SCAN 25) | Sur OpenStreetMap |
|---|---|---|
| Recalage : corrélation de la pente du relief avec les pixels colorés | 0,54 | 0,56 |
| Points que la couche colore (dont lus comme une classe) | 1 500 048 (923 765) | 1 385 134 (968 641) |
| b, au soleil de face : rouge (40–45°) lu comme l'orange (35–40°) | 23 % | 18 % |
| b, à 30 %, à l'ombre : écart entre 35–40° et 40–45°, sans l'outil puis avec | 13,4 puis 9,2 | 14,1 puis 9,9 |
| À 30 %, points de carte sous l'orange, à plus de 3 pixels de la couche | 32 482 | 48 016 |
| Dont le voile le plus proche est celui de 35–40°, à moins de 12 : sans l'outil, avec b | 1,2 %, 26,2 % | 0,2 %, 19,0 % |
| Dont ce voile est plus près que la carte : sans l'outil, avec b | 0,0 %, 2,4 % | 0,0 %, 2,2 % |

Le changement le plus net est sous l'orange, hors de la couche : 48 016 points de carte nue au lieu de 32 482 (la couche
colore moins de points), et cette carte ressemble moins au voile d'une pente sans l'outil (0,2 % au lieu de 1,2 %). Pour
b, le reste bouge peu : les écarts de couleur de quelques dixièmes à 1,5, les parts lues comme une autre classe sous
l'orange de 1 à 5 points (spécification § 10). Pour a et c, non retenues, les parts changées sur les bords des plages
baissent jusqu'à 10 points.

### 20.4 Les versions nuit

Le message demandait aussi de refaire « leurs versions nuit ». Les aperçus 16 à 25 n'en avaient pas : une image chacun,
en thème clair comme les captures, et aucune page de cette session n'a de version sombre ni de « Mode nuit ». Je n'en ai
donc pas fait. S'il en faut : en thème sombre, il faut des captures de la même vue en thème sombre (la barre du bas et
les boîtes changent de couleur) ; en « Mode nuit » (la carte assombrie à 60 %, boîtes, anneau, boutons et barre gardant
leur éclat, comme `carte-mode-nuit-60.jpg`), une capture de la même vue suffit, ou j'assombris la carte des captures
actuelles en laissant le reste.

### 20.5 Points pour la session maître

1. Les aperçus 16, 18, 21, 23 et 25, à montrer à l'utilisateur sur la page de choix.
2. Les versions nuit (§ 20.4) : à dire s'il en faut, et lesquelles.
3. Les trois captures restent sur `conception/groupes-hierarchiques` (§ 20.1) : à dire s'il les faut aussi dans cette
   branche.

## 21. Contre-essai de e64fde5 : cinq défauts repris, fusion (message de la session maître du 2026-12-09)

La session maître a refait les fonds 16, 18, 21, 23 et 25 à partir des captures de 4fde72b (reconstruction identique à
l'octet) : aucune carte au SCAN 25, l'ombre et le visible à la même place qu'avant (corrélations 0,97 et 0,99), les
chiffres recomptés à moins de 0,01 % près, les réponses citées mot pour mot. Cinq défauts, repris :

1. **Crédits des cartes.** Les captures n'en portent pas (l'application n'affiche les siens que 4 secondes,
   `AttributionText`), et la page n'en donnait pas. Une ligne sous chacun des écrans 16, 18, 21, 23 et 25, dans l'image,
   d'après `core/src/main/resources/builtin-sources.aqx` : OpenStreetMap : « © les contributeurs d'OpenStreetMap » ;
   SnowBase Map et Pistes Layer : « contributeurs OpenStreetMap (CC-BY-SA) » ; traces de ski : « PETZL » ; IGN Pentes :
   « IGN ». La même sous la table des images de `questions.md`, avec les altitudes Terrarium (Mapzen, AWS Open Data
   Terrain Tiles) du relief et des calculs, citées aussi dans l'introduction de la page. Les images passent à 824 ×
   2104 px (légende sur trois lignes au plus, crédits dessous).
2. **Statut.** Il n'y a rien à choisir : la spécification (statut) et ce rapport (en tête) disent « aperçus 16, 18, 21,
   23 et 25 refaits sur OpenStreetMap, montrés à l'utilisateur sans choix », `questions.md` aussi, et la dernière ligne
   redevient « Conception arrêtée, en attente du feu vert pour le code ».
3. **Images retirées citées comme si elles existaient.** Dans `questions.md` : « retirées » ou « retirée » après les
   renvois aux images 17 et 20, 24, 19 et 22 (question 9, a et c), « capture retirée » après l'image 16 des mesures de
   la question 9. Dans le docstring de `slope_layers.py` : les hachures de c sont mesurées « on the page's
   backgrounds », et c n'est plus dessinée (19 et 22 retirées).
4. **Légendes.** Celle de 25 dit le risque de l'orange à 30 % : « hors des plages, l'orange peut imiter le voile de
   35–40° » (19,0 % et 2,2 % des points, spécification § 10). « Rando Hiver » ne se coupe plus (espaces insécables, 16
   et 23).
5. **README.** La commande lit les captures au commit 4fde72b (`git show 4fde72b:docs/previews/p41-captures/$f.jpg`),
   celui que le texte cite, pour refaire le calcul à l'identique ; les trois fichiers y sont ceux qui ont servi (même
   empreinte qu'au bout de la branche de conception).

Réponses de la session maître au § 20.5 : (1) elle montre 16, 18, 21, 23 et 25 à l'utilisateur sur sa prochaine page,
sans choix ; (2) pas de versions nuit : 16 à 25 n'en avaient pas, et la demande était une erreur ; si le code change la
façon dont le mode nuit traite ces couches, un aperçu viendra avec cette tâche ; (3) les captures n'ont pas à être
copiées à part : la fusion les apporte.

**Fusion.** À cette poussée, `conception/groupes-hierarchiques` est fusionnée dans cette branche, à la demande de la
session maître : elle retire les 65 images aux cartes de la clé `ign_scan_ws` encore au bout de la branche
(`design-images`, p17, p20, p24, p26, p28, `p39-groupes`), remplace les pages dont les images intégrées montraient ces
cartes (`docs/previews/IMAGES-RETIREES.md`, choix 1 a de l'utilisateur) et apporte `docs/previews/p41-captures/`, dont
les trois captures de la question 9.

Rien n'est codé.

## 22. La ligne « Altitudes (soleil, vue) » à côté d'« Altitudes (pour IGN Pentes) » (session maître, 2026-12-09)

Deux remarques de la session maître, venues du contre-essai de la session « sortie », qui dessine la ligne pour sa
question 17 (images 07d et 07e, branche `claude/gifted-bell-dgm6e5`) : (1) la ligne lit la même source que « Altitudes
(pour IGN Pentes) » : est-ce une ligne de plus, comptée sur l'union des tuiles, ou la même ligne élargie ? (2)
« Cartes » est repliée à l'ouverture et sa liste dépliée tient en 216 dp : comment l'utilisateur voit-il une 4e ligne ?
Une réponse qui change ce que montrent 07d et 07e devient une question, avec images. Le reste de la conception reste
arrêté ; pas de code.

### 22.1 Les tuiles et leur poids

- **Comptées** (`tools/relief/zone_tiles.py`, la règle de `TilePlanner.count` ; zone de `tools/sortie/zone.json`, 9,99 ×
  10,00 km) : « Altitudes (pour IGN Pentes) » demande 36 tuiles (une par zoom de 1 à 8, puis 1, 1, 4, 6 et 16 aux zooms
  9 à 13), l'outil 90 (9, 9, 16, 20 et 36 aux zooms 9 à 13), dont 28 communes, la zone aux zooms 9 à 13 : 98 tuiles
  différentes. Le total de 07d (635 tuiles, 22,3 Mo) en compte 28 deux fois, et ses deux lignes d'altitudes à deux poids
  (20 Ko et 124 Kio la tuile).
- **Le poids d'une tuile d'altitude** : sans 20 tuiles enregistrées de la source pour faire la moyenne (`ZoneEstimator`,
  `MIN_SAMPLE`), l'estimation compte 20 Ko (`TilePlanner.DEFAULT_TILE_BYTES`), le poids d'une tuile de carte ; une tuile
  Terrarium de montagne pèse 124 à 149 Kio (spécification § 9, point « Hors ligne »). Aujourd'hui, « Altitudes (pour IGN
  Pentes) » annonce donc 720 Ko pour environ 4,6 Mo (07c, 27). Avec P41.4.6, la spécification (§ 9) compte 124 Kio tant
  que la moyenne manque, la moyenne ensuite.
- **Les tailles du § 9** (15 Mo pour 10 × 10 km, 8 Mo pour un point) viennent de `measure_multires.py`, qui compte une
  tuile de plus par côté : la pire place dans la grille (109 tuiles pour 10 × 10 km). Sur 400 zones de 10 × 10 km tirées
  au hasard dans les Alpes, 68 à 109 tuiles (médiane 87), soit 8,6 à 13,8 Mo à 124 Kio la tuile ; pour un point, 32 à 59
  (médiane 45), 7,5 Mo au plus à 124 Kio, 9,0 Mo à 149 Kio : les « 8 Mo au plus » d'un point comptent 124 Kio la tuile
  (`zone_tiles.py --draw`). Le § 9 le dit.

### 22.2 Une ligne de plus, ou la même ligne élargie (question 10)

- **Recommandé, a : une ligne de plus, qui compte ce qu'elle ajoute** aux lignes au-dessus d'elle (62 tuiles, 7,9 Mo ;
  90 tuiles et 11,4 Mo si « Altitudes (pour IGN Pentes) » est décochée) ; le total compte chaque tuile une fois (607
  tuiles, 22,6 Mo). Chaque usage garde sa case, comme la réponse 7 a le veut (la ligne de l'outil cochée quand il a
  servi, « Altitudes (pour IGN Pentes) » avec sa carte) ; les libellés restent courts ; la mise en page est celle de 07d
  et 07e, seuls les chiffres changent (28).
- **b : « Altitudes (pour IGN Pentes) » élargie** (98 tuiles, 12,4 Mo, même total) : une ligne de moins et le modèle
  d'aujourd'hui (une ligne par source), mais une case pour deux usages (la décocher retire aussi les altitudes dont IGN
  Pentes a besoin hors ligne) et un libellé sur deux lignes, qui fait défiler la liste dès deux cartes (29).
- **Les totaux** (`zone_tiles.py`, avec P41.4.6 : 124 Kio la tuile d'altitude) : sans la ligne de l'outil, 545 tuiles et
  14,8 Mo (10,9 Mo aujourd'hui) ; avec elle, en a comme en b, 607 tuiles et 22,6 Mo. L'outil ajoute 62 tuiles et 7,9 Mo
  (les totaux sont arrondis), et non 90 et 11,4 comme en 07d. Le total monte de 22,3 à 22,6 Mo quand les tuiles baissent
  de 635 à 607 : les 36 tuiles d'« Altitudes (pour IGN Pentes) » comptées à 124 Kio au lieu de 20 Ko ajoutent 3,85 Mo,
  les 28 tuiles comptées deux fois en retirent 3,56.
- **Pour le code**, avec a comme avec b : `ZoneRequest` n'a qu'une forme pour toutes les sources, et la source
  d'altitude a besoin d'une étendue par zoom (la zone, ou la zone et ses marges) ; avec a, une ligne n'est plus repérée
  par sa source (`AreaRow`, `setAreaChecked`, `rowFigures`, `ZoneEstimate.perSource` : deux lignes `terrarium`), et une
  tuile se compte sur la première ligne cochée qui la demande.
- Les deux changent ce que montrent 07d et 07e (les chiffres ; une ligne de moins avec b) : question 10, images 28 et
  29.

### 22.3 Comment l'utilisateur voit la ligne (question 11)

- **Aujourd'hui** (`SaveAreaPanel.kt` : `unfolded` faux à l'ouverture, `ROWS_MAX_HEIGHT` = 216 dp) : « Cartes » repliée
  résume les cartes cochées et leur nombre (« IGN Pentes (montagne), OpenTopoMap · 2 sur 2 », 26) ; aucune ligne
  d'altitudes n'y est nommée, « Altitudes (pour IGN Pentes) » non plus : les altitudes ne sont que dans le total.
  Dépliée, la liste montre trois lignes d'environ 71 dp (27) ; la 4e se voit en faisant défiler (28, défilée jusqu'en
  bas).
- **Recommandé, a** : le résumé nomme les altitudes et le poids de celles à télécharger, « … · 2 sur 2 · altitudes
  12,4 Mo » (30) : à l'ouverture, sans rien déplier, on voit que les altitudes partent avec la zone et ce qu'elles
  pèsent. La mention passe à la ligne d'un bloc ; quand la place manque, ce sont les noms des cartes qui se coupent,
  jamais « 2 sur 2 » ni la mention (32). C'est à coder : le résumé tient aujourd'hui en deux lignes et coupe sa fin
  (`SaveAreaPanel.kt`, `maxLines = 2`, points de suspension), ce qui couperait la mention. **b** : comme aujourd'hui
  (31).
- La liste dépliée ne change pas : la monter à quatre lignes (environ 290 dp) cacherait le bas de la zone sur la carte,
  et une 5e carte ferait défiler quand même.
- Ce que voit l'utilisateur change à l'ouverture (07d et 07e montrent la liste dépliée, pas le résumé) : question 11,
  images 30 à 32 ; 26 et 27 montrent aujourd'hui.

### 22.4 Les images 26 à 32

- **Rendus du vrai panneau** par le test de la session « sortie » (`OutingSceneRenderTest`, Robolectric, 411 × 914 dp à
  l'échelle 2), sur sa carte dessinée (lieux inventés), dans une copie de travail de sa branche au commit d3ae078, hors
  de ce dépôt. `tools/relief/zone/apply.py` y met les tests de `tools/relief/zone/panel_renders.kt` et trois retouches,
  jamais poussées : l'étiquette d'un cadre peut dire « MODIFIÉE » (28, 29) et se placer à côté du cadre (28, 30) ou
  au-dessus (32), et le trait autour de mots fait 1,5 dp (28, 30, 32) ; le libellé d'une ligne d'altitudes peut prendre
  deux lignes (29 : la variante b le demande) ; le résumé de « Cartes » peut couper d'abord les noms des cartes (32 :
  la réponse 11 a le demande). Chiffres : l'estimation de l'application pour les cartes ; pour les altitudes, les tuiles
  comptées comme `TilePlanner`, à 124 Kio (le test vérifie qu'« Altitudes (pour IGN Pentes) » compte bien les 36 tuiles
  de l'application).
- **Vérifié** : le rendu de 27 (`rendus/zone-depliee-actuel.png`, sans la légende de `img/`) est identique à l'octet à
  07c de la session « sortie » ; refaits depuis une copie neuve de sa branche avec `apply.py`, les sept rendus sont
  identiques à l'octet à ceux de `rendus/` ; légendes de trois lignes au plus (`index.html`, 411 px) ; images de 822 ×
  1988 px, sans métadonnées ; hors des cadres, les pointillés autour de mots laissent au moins 2 dp à l'encre voisine
  (pixels comptés, § 22.6). Commandes : `tools/relief/README.md`.

### 22.5 Points pour la session maître

1. Avec 10 b, la 4e ligne de 07d et 07e disparaît : la question 17 de la session « sortie » (cocher la ligne quand
   « Heure de demi-tour » est activée, ou seulement quand l'outil a servi) porterait sur la ligne élargie, et ses images
   seraient à refaire. Avec 10 a, des chiffres de 07d et de 07e changent. En 07d : « Altitudes (pour IGN Pentes) »
   4,6 Mo au lieu de 720 Ko, la ligne de l'outil 62 tuiles et 7,9 Mo au lieu de 90 et 11,4, le total 607 tuiles et
   22,6 Mo au lieu de 635 et 22,3. En 07e, la ligne de l'outil, décochée, affiche « Non cochée » sans chiffres
   (`sa_row_unchecked`) et le resterait : seuls changent « 4,6 Mo » au lieu de 720 Ko et le total, 14,8 Mo au lieu de
   10,9 (545 tuiles, inchangées). Avec 10 a, la réponse A de la question 17 coûte 7,9 Mo de plus, sur 14,8 Mo, et non
   11,4 Mo sur 10,9.
2. Les tailles que cite la question 17 de la session « sortie » viennent du § 9, où `measure_multires.py` les donnait en
   Mio sous le nom de Mo : « jusqu'à environ 14 Mo » pour 10 × 10 km, 12 Mo pour 5 × 5 km, 23 Mo pour 20 × 20 km et
   49 Mo pour 40 × 40 km sont 14,4, 11,9, 22,5 et 48,5 Mio, soit 15, 12, 24 et 51 Mo de 10^6 octets (§ 9 corrigé). Pour
   10 × 10 km, c'est la pire place dans la grille (109 tuiles, le haut du tirage), au poids moyen mesuré à chaque zoom :
   15,1 Mo ; à 124 Kio la tuile, ces 109 tuiles font 13,8 Mo, et le tirage donne 8,6 à 13,8 Mo. « 8 Mo » pour un point
   compte 124 Kio la tuile (7,5 Mo au plus ; 8,4 Mo au poids moyen de chaque zoom, 9,0 Mo à 149 Kio).
3. Le poids de 20 Ko par tuile d'altitude touche aujourd'hui toute zone avec une carte selon l'altitude (P20), sans
   l'outil : prévu avec P41.4.6, à avancer si la session maître le juge utile.

### 22.6 Contre-essai de 9c8c37b (message de la session maître du 2026-12-09)

Les chiffres, recomptés à part par la session maître, étaient justes (36, 90, 28, 98, 62 et 607 tuiles ; 4,6, 7,9,
11,4, 12,4 et 22,6 Mo) ; onze retouches avant la page de choix :

1. **30** : le pointillé du haut touchait les jambages et la virgule de la ligne du dessus. Le trait autour de mots
   fait 1,5 dp (2 dp ailleurs) et son bord haut passe à 0,5 dp du texte : 2 dp jusqu'à l'encre de la ligne du dessus,
   1 dp jusqu'aux lettres de la mention. Les pointillés qui suivent un « · » (28 et 32) laissent 2 dp à ce point.
2. **29** : la liste est montrée telle qu'elle s'ouvre, le titre « IGN Pentes (montagne) » entier : elle ne défile que
   de 14 dp, trop peu pour cacher ce titre (environ 24 dp) ; la légende le dit, avec la barre des zooms de la ligne
   élargie restée sous le bord.
3. **28** : « 4,6 Mo » encadré « MODIFIÉE » (720 Ko aujourd'hui). Légende et `questions.md` : le petit trait rouge des
   barres des zooms marque le zoom de la carte à l'écran ; celui sous le résumé est le bas du repère d'IGN Pentes,
   passée au-dessus en défilant, comme en 07d.
4. **Réponse 11 a quand la place manque** : à coder, dit dans la question 11, la spécification (§ 9) et P41.4.6, le
   résumé d'aujourd'hui coupant sa fin (`maxLines = 2`, points de suspension). Image 32 : quatre cartes (OpenStreetMap
   et IGN Photographies aériennes en plus), le dernier nom coupé (« IGN Phot… »), « 4 sur 4 » et « altitudes 12,4 Mo »
   entiers ; le rendu mesure le texte et raccourcit les noms par la fin (`P41SummaryText`, retouche de `apply.py`).
5. C'est le rendu de 27 (`rendus/zone-depliee-actuel.png`) qui est identique à l'octet à 07c, pas `img/27`, qui a la
   légende en plus : corrigé (questions, § 22.4, README).
6. Légende 27 : espace insécable avant « : ». « Altitudes (pour IGN Pentes) » au lieu de « la ligne d'IGN Pentes » ou
   « la ligne des cartes » : légende 27, questions 10 et 11, tableau des images, spécification § 9, ce § 22, README.
7. **Le total sans la ligne de l'outil**, calculé par `zone_tiles.py` à 124 Kio la tuile d'altitude : 545 tuiles,
   14,8 Mo ; avec elle 607 et 22,6 ; l'outil ajoute 62 tuiles et 7,9 Mo (totaux arrondis). Écrit dans la question 10 et
   au § 9 ; avec 10 a, 07e change aussi (§ 22.5).
8. **Le total monte quand les tuiles baissent** : +3,85 Mo pour les 36 tuiles d'« Altitudes (pour IGN Pentes) »
   comptées à 124 Kio au lieu de 20 Ko, −3,56 Mo pour les 28 doublons (`zone_tiles.py`) : question 10, § 9, § 22.2.
9. Les « 124 à 149 Kio » renvoient au § 9 (point « Hors ligne »), plus au § 10 ; « tant qu'aucune n'est enregistrée »
   devient « tant que moins de 20 tuiles de la source sont enregistrées » (`MIN_SAMPLE`).
10. Spécification § 9, « Retenu » : ajusté à la question 10 (une ligne de plus, ou « Altitudes (pour IGN Pentes) »
    élargie ; le résumé, question 11 ; images 26 à 32).
11. **Le tirage** est dans le dépôt : `zone_tiles.py --draw` (400 zones de 10 × 10 km et 400 points pris au hasard dans
    les Alpes, graines 1 et 2). Les « 8 Mo au plus » d'un point comptent 124 Kio la tuile (7,5 Mo au plus ; 9,0 Mo à
    149 Kio), dit au § 9.

Vérifié : `zone_tiles.py` redonne ces chiffres, et 545 tuiles et 14,8 Mo sans la ligne de l'outil ; les sept rendus,
refaits depuis une copie neuve de la branche « sortie » (d3ae078), sont identiques à l'octet à ceux de `rendus/` ;
légendes de trois lignes au plus ; images sans métadonnées ; aucun fichier de l'application touché.

### 22.7 Contre-essai de cc64a64 (message de la session maître du 2026-12-09)

Les onze retouches de 9c8c37b sont faites, et tous les chiffres sont recomptés à part et justes, le tirage des 400 zones
compris (mêmes graines). Sept retouches de texte, poussées sans CI (`[skip ci]`) :

1. Les « 124 à 149 Kio » renvoient au point « Hors ligne » du § 9, dont le premier point est « En ligne » :
   spécification, § 22.1, § 22.6.
2. En 07e, la ligne de l'outil affiche « Non cochée » sans chiffres (`sa_row_unchecked`, `SaveAreaPanel.kt`), et le
   resterait avec 10 a : seuls « 4,6 Mo » et le total (14,8 Mo au lieu de 10,9 ; 545 tuiles) y changent (§ 22.5).
3. Le trait rouge de 28 est sous la fin d'« OpenTopoMap », pas sous « 2 sur 2 » : « sous le résumé » (légende 28,
   `questions.md`, § 22.6) ; image 28 refaite.
4. « L'outil ajoute 62 tuiles et 7,9 Mo » sans « donc », avec « les totaux sont arrondis » (22,6 − 14,8 donne 7,8) :
   question 10, § 22.2, § 22.6.
5. Seul le dernier nom est coupé en 32 : légende 32 et `questions.md`, et « par la fin » dans la règle (question 11,
   spécification § 9). « Barre des zooms », le mot de la spécification des cartes multi-zoom, pour la « frise » et la
   « barre de zooms » (légende 29, spécification § 9, `questions.md`, § 22.6). « La forme de cette ligne fait la
   question 10 » (spécification § 9). Images 29 et 32 refaites.
6. Les tailles de `measure_multires.py` étaient des Mio : en Mo de 10^6 octets, 15 Mo pour 10 × 10 km (au lieu de 14),
   12, 24 et 51 Mo pour 5, 20 et 40 km (au lieu de 12, 23 et 49), dans la spécification (§ 9), au § 3, au § 18, sous la
   question 7 (avec ce que disait la question posée) et aux § 22.1 et 22.5 ; le script écrit maintenant les deux.
7. Titre du § 22 : « à côté d'« Altitudes (pour IGN Pentes) » ».

Vérifié : légendes de trois lignes au plus ; images 28, 29 et 32 refaites (822 × 1988 px, sans métadonnées), leurs
rendus inchangés ; aucun fichier de l'application touché. Plus rien ne change avant les réponses de l'utilisateur.

Rien n'est codé.

## 23. Les aperçus de la réponse 9 b validés (3e page de choix, transmise par la session maître le 2026-12-12)

Mot pour mot : « Soleil et vue, suite (N3, N6) — 9 b. aperçus de la réponse 9 b : a, oui, c’est bon ». Écrite sous la
question 9 et dans « Vos réponses » (`questions.md`, nouvelle section qui rassemble toutes les réponses, mot pour mot,
par page de choix), dans le statut de la spécification et à son § 6.2.

- **Validé** : les aperçus de la réponse 9 b refaits sur OpenStreetMap le 2026-12-09 (§ 20) :
  `img/18-pentes-soleil-B.jpg` et `img/25-pentes30-soleil-B.jpg` (onglet Soleil, IGN Pentes à 100 % et à 30 %),
  `img/21-pentes-vue-B.jpg` (onglet Vue), à comparer à l'état actuel (`img/16-pentes-actuel.jpg`,
  `img/23-pentes30-actuel.jpg`). Ils sont la référence du code : P41.4.5 pour 18 et 25, P41.5.3 pour 21 (§ 6 : l'aperçu
  21, le visible, passe de P41.4.5, qui dessine l'ombre et l'orange, à P41.5.3, qui a l'onglet Vue) ; un écart
  repasserait par un aperçu.
- **Ce qui ne change pas** : la conception de la question 9 (b, tout au-dessus, sans note ni « Masquer », spécification
  § 6.2) et les mesures du § 10 (§ 20.3) ; aucune image n'est refaite.
- **Ce qui reste ouvert** : les questions 10 et 11 (§ 22), posées sur la 4e page de choix avec la question 17 de la
  session « sortie » ; leurs réponses viendront plus tard.
- **Les retouches du message précédent** de la session maître (contre-essai de cc64a64, sept points) étaient faites et
  poussées avant celui-ci : commit 86c3940, § 22.7.
- **Pour le journal** (`CLAUDE.md`, aperçu validé avant le code, point 5) : aperçus validés
  `docs/previews/p41-relief/img/18-pentes-soleil-B.jpg`, `21-pentes-vue-B.jpg` et `25-pentes30-soleil-B.jpg`, réponse de
  l'utilisateur transmise le 2026-12-12.

Rien n'est codé.

## 24. Les choix reçus (4e page de choix, transmise par la session maître le 2026-12-12)

Mot pour mot : « Soleil 10. les deux lignes « Altitudes » : a, deux lignes, chacune sa case » et « Soleil 11. les
altitudes, « Cartes » repliée : a, le résumé nomme les altitudes ». Avec elles, trois réponses à des questions d'autres
sessions qui touchent cette conception : pour la sortie, sur la même ligne, « Demi-tour 17. altitudes du demi-tour, hors
réseau : a, cochée avec l’heure de demi-tour » ; pour les couches, « Couches 17. heure de l’ombre du relief : a, l’ombre
de maintenant » (la proposition de la spécification, § 13) et « Couches 21. un groupe ou deux : a, un seul groupe ».
Écrites sous les questions 10 et 11 et dans « Vos réponses » (`questions.md`), dans le statut de la spécification et à
ses § 6.2, 9, 11.1 et 13.

- **10 a, retenu** : deux lignes, « Altitudes (pour IGN Pentes) » et « Altitudes (soleil, vue) », chacune sa case ;
  celle de l'outil compte ce qu'elle ajoute aux lignes cochées au-dessus d'elle (62 tuiles et 7,9 Mo sur la zone de la
  sortie, 90 et 11,4 quand « Altitudes (pour IGN Pentes) » est décochée), chaque tuile téléchargée une fois ; total 607
  tuiles et 22,6 Mo (image 28). **Non retenu** : 10 b, une ligne élargie (image 29).
- **11 a, retenu** : le résumé de « Cartes » repliée nomme les altitudes et leur poids (« … · 2 sur 2 · altitudes
  12,4 Mo », image 30) ; quand la place manque, les noms des cartes se coupent par la fin, jamais « n sur n » ni la
  mention (image 32), à coder. **Non retenu** : 11 b, le résumé d'aujourd'hui (image 31).
- **Sortie 17 a** : la ligne « Altitudes (soleil, vue) » est cochée quand l'outil a servi (7 a) et aussi quand « Heure
  de demi-tour » est allumée ; elle reste décochable. Le point laissé ouvert au § 18 est réglé : qui prépare une sortie
  avec l'alerte de demi-tour sans avoir ouvert l'outil emporte les altitudes de son point d'arrivée. Le libellé reste
  « Altitudes (soleil, vue) » : la question 17 l'a posée ainsi, et l'heure de demi-tour se calcule sur le soleil
  derrière les crêtes. La sortie accorde ses chiffres sur ceux d'ici (§ 22.5, point 1) : en 07d, « Altitudes (pour IGN
  Pentes) » 4,6 Mo, la ligne de l'outil 62 tuiles et 7,9 Mo, total 607 tuiles et 22,6 Mo ; en 07e, la ligne « Non
  cochée », 4,6 Mo, total 545 tuiles et 14,8 Mo.
- **Couches 17 a** : dans le favori « Couverture », l'ombre de maintenant, au pas de 5 minutes, et son heure dans la
  légende (« Ombre du relief à 13:55 ») ; la nuit, « Soleil couché ». C'était la proposition de la spécification (§ 13),
  retenue pour les deux sessions.
- **Couches 21 a** : un seul groupe, « Données ouvertes », dans « Cartes disponibles ▸ Calques », pour le réseau mobile,
  les zones de quiétude, le risque d'avalanche et le calque du soleil. Ce calque y a donc sa ligne, nommée « Ombre du
  soleil » comme le propose `p41-couches`, d'après la réponse 9 de l'utilisateur à ses questions (« ombre soleil ») :
  nom accordé ici. Sa troisième ligne : « Calculée sur le téléphone » ; la légende garde « Ombre du relief » et « Soleil
  de face », les noms de ses couleurs (spécification § 13). Dessin : `p41-couches`.

- **Tâches** (§ 6) : P41.4.4 sans réserve (l'ombre de maintenant dans « Couverture ») ; P41.4.5 avec la ligne « Ombre du
  soleil » au catalogue ; P41.4.6 fixée (deux lignes, le résumé, la case cochée aussi avec l'heure de demi-tour).
- **Images** : les légendes de 28, 30 et 32 disent « A retenue », comme celles des autres réponses retenues ; images
  refaites (822 × 1988 px, sans métadonnées, rendus inchangés), et `index.html` le dit.
- **Pour le journal** (`CLAUDE.md`, aperçu validé avant le code, point 5) : aperçus validés
  `docs/previews/p41-relief/img/28-zone-deux-lignes.png`, `30-zone-replie-altitudes.png` et
  `32-zone-replie-noms-coupes.png` (10 a et 11 a), réponses transmises le 2026-12-12.
- **Aucune question ne bloque** : la conception est complète ; le code attend l'ordre de la session maître.

Rien n'est codé.

2026-12-08, après l'essai de la session maître : champ de vision et ligne de vue lus au mètre sur les 100 premiers
mètres (le champ de vision manquait le haut arrondi du sommet), test `tools/relief/test_view.py` ajouté (orientation,
tuiles, même verdict sur des points tirés au hasard), aperçus 11, 12 et 14 refaits (17 % visible au lieu de 19 % ; B,
71 m et 1 825 m inchangés) et explication au § 11 ; menu d'un point à 4771 m (altitude du relief au sommet du mont
Blanc) au lieu de 282 m, rendu 01 refait, icône d'altitude de l'application dans 02 et 03, valeurs d'exemple dites
dans les légendes ; légendes 9 et 11 raccourcies (elles étaient coupées) ; spécification (§ 7.1, 7.2, 10, 12) et
bancs Rust et JVM mis à jour.

2026-12-08, après le deuxième essai de la session maître : parades au sommet arrondi mesurées (sol aux nœuds de la
grille, une maille ignorée, sol plus bas que l'œil ignoré jusqu'à 30, 60 ou 100 m, altitude connue) sur le Brévent,
avec Chamonix, et contre le relief à 10 m de l'Autriche lissé comme le nôtre (`tools/relief/near_field.py`) ; temps
en Rust ; retenu l'altitude connue (waypoint, ou position moins son incertitude), qui fait voir Chamonix et donne le
même verdict que le relief fin sur 91 % des points au lieu de 85 % ; aperçus 11, 12 et 14 refaits depuis le waypoint
du Brévent (2 525 m ; 63 % visible au lieu de 13 % ; B caché de 67 m par un relief à 3,3 km, 1 824 m) ; question 8
ajoutée, recommandation en premier et limite en une phrase ; `test_view.py` (partie 4), spécification (§ 7.1, 7.2,
10, 12) et rapport (§ 12) mis à jour.

2026-12-08, après le troisième retour de la session maître : nombres des aperçus écrits comme dans l'application
(altitudes sans espace des milliers, distances « 3,29 km » et « 3,57 km ») ; aperçus 09 à 12 et 14 refaits ; rendu 13
refait en français (« 2,83 km ») ; règle des nombres et boîtes de la carte dans la spécification (§ 1) ; textes cités
alignés (spécification § 7.2, questions, rapport § 12) ; aperçus de l'état actuel comparés aux captures de
l'application réelle (§ 13).

2026-12-08, après les choix de l'utilisateur (quatrième message de la session maître) : réponses écrites mot pour
mot sous chaque question ; spécification passée à la conception retenue (statut, § 1, 2, 5, 6.2, 6.3, 7.1, 8, 9 et
11.1) ; question 3 étayée (§ 14.1), bande d'horizon gardée ; alerte de demi-tour quand des altitudes manquent
(spécification § 11.1, § 14.2) ; tâches, décision proposée 5 et autres sessions mises à jour (§ 6, 7 et 9) ; points
nouveaux pour la session maître (§ 14.3) ; question 7 toujours ouverte. Rien n'est codé.

2026-12-08, après le cinquième message de la session maître : légende de l'aperçu 09 (ligne « Soleil et vue d'ici »,
choix 1 b) et légendes des variantes retenues ; question 9 (l'ombre, l'orange et le visible sur une couche de pentes)
posée avec ses aperçus sur les captures d'IGN Pentes à 100 % (16 à 22) et à 30 % (23 à 25), et mesurée (écart de
couleur et écart entre plages voisines ; la règle recommandée suit l'ordre des calques, un masque découpant l'ombre
en dentelle à 30 %) ; fiche d'un jour d'été (aperçu 15) ; spécification (statut, § 5, 6.2, 7.1, 10 et 11.3), tâches
(§ 6) et autres sessions (§ 9) mis à jour (§ 15). Rien n'est codé.

2026-12-09, après le contre-essai de la session maître (sixième message) : la couche de pentes couvre ce qu'elle
colore vraiment (couverture ajustée, opaque à l'intérieur des plages), aperçus 17 à 25 refaits et ligne a mesurée
aussi sur les bords ; risque de l'orange à 30 % écrit et chiffré, « aussi distinctes » corrigé ; captures entières
avec leur barre, boutons relevés au-dessus du panneau ; course cachée en pointillé d'un seul tracé et heures hors de
la course (09, 10, 15) ; notes de c citées ; parts de c mesurées sur les images, en JPEG 4:4:4 ; 3 a sous réserve,
heure dorée géométrique, heures du panneau au point de l'outil (§ 16). Rien n'est codé.

2026-12-09, après la réponse de l'utilisateur à la question 7 (page de choix du 2026-12-09, transmise par la session
maître) : a, la ligne « Altitudes (soleil, vue) » d'« Enregistrer une zone », écrite mot pour mot sous la question 7
et dans la spécification (statut, § 9 et § 11.1), avec ce qu'elle retire (la variante b, la réserve de la tâche
P41.4.6) ; rapport § 1, 6, 9, 14 et 18. Rien n'est codé.

2026-12-09, après le contre-essai de la septième version (septième message de la session maître) : légendes 09, 17 et
25 en deux lignes, les deux accès de la fiche revenus dans 09, images refaites ; tâche P41.4.5 sous la réserve de
3 a ; mesure de l'orange dite comme l'outil la compte (« dont le voile le plus proche est celui de 35–40° », « à plus
de 3 pixels de tout point que la couche colore ») ; § 16.9 recompté ; commentaires de `slope_layers.py` (§ 17). Rien
n'est codé.

2026-12-09, après les réponses aux questions 3 et 9 et la règle des licences des cartes (message de la session maître) :
réponses écrites mot pour mot (questions 3 et 9, spécification, § 19) ; bande d'horizon confirmée, réserve levée,
légendes 09 et 10 refaites ; 9 b, tout au-dessus, dans la spécification (statut, § 6.2, § 7.1, § 10 et § 11.3), a et c
non retenus ; section « Légende » (spécification § 13) pour la pastille commune du favori « Couverture » ; aperçus 16 à
25, fonds `carte/pentes*.jpg` et `carte/boutons.png` retirés (SCAN 25, règle 11) et captures sur une carte libre
demandées (§ 19.5). Rien n'est codé.

2026-12-09, après les captures sur OpenStreetMap (message de la session maître) : fonds et aperçus 16, 18, 21, 23 et 25
refaits sur OpenStreetMap, légendes « Refaite sur OpenStreetMap le 2026-12-09 », a et c non redessinés ; mesures de la
spécification (§ 10) refaites, avec les chiffres cités au § 6.2, au § 11.3 et dans `questions.md` ; nouvelles captures
citées comme source (spécification, `tools/relief/README.md`, `slope_layers.py`) ; versions nuit à préciser (§ 20.4).
Rien n'est codé.

2026-12-09, après le contre-essai de e64fde5 (message de la session maître) : crédits des cartes sous les écrans 16, 18,
21, 23 et 25 et dans `questions.md` ; statut « conception arrêtée », aperçus refaits montrés à l'utilisateur sans
choix ; renvois aux images retirées marqués ; légendes 23 et 25 reprises ; commande du README au commit 4fde72b ; images
16, 18, 21, 23 et 25 refaites (824 × 2104 px) ; branche de conception fusionnée (§ 21). Rien n'est codé.

2026-12-09, après les deux remarques de la session maître sur le § 9 (contre-essai de la session « sortie ») : tuiles
d'altitude comptées sur la zone de la sortie (36, 90, dont 28 communes : 98) et poids de 20 Ko relevé ; questions 10
(une ligne de plus, qui compte ce qu'elle ajoute, ou la ligne des cartes élargie) et 11 (le résumé de « Cartes » repliée
nomme les altitudes), avec les images 26 à 31, rendus du vrai panneau ; spécification (statut, § 9), tâche P41.4.6,
`tools/relief/zone_tiles.py` et `zone/` (§ 22). Rien n'est codé.

2026-12-09, après le contre-essai de 9c8c37b (message de la session maître) : pointillés à 2 dp du texte voisin (28, 30,
32), 29 montrée telle qu'elle s'ouvre, « 4,6 Mo » encadré et trait rouge expliqué (28), image 32 (le résumé quand la
place manque, à coder) ; total sans la ligne de l'outil (545 tuiles, 14,8 Mo) et raison de la hausse du total (question
10, spécification § 9) ; « Altitudes (pour IGN Pentes) » partout ; renvois au § 9 ; tirage des 400 zones dans
`zone_tiles.py --draw` (§ 22.6). Rien n'est codé.

2026-12-09, après le contre-essai de cc64a64 (message de la session maître) : renvois au point « Hors ligne » du § 9 ;
07e avec 10 a (seuls « 4,6 Mo » et le total changent) ; trait rouge « sous le résumé » ; totaux arrondis ; dernier nom
coupé en 32, « barre des zooms » ; tailles de `measure_multires.py` en Mo de 10^6 octets (15 Mo au lieu de 14 pour
10 × 10 km) ; titre du § 22 ; légendes 28, 29 et 32 refaites (§ 22.7). Rien n'est codé.

2026-12-12, réponse de la 3e page de choix (message de la session maître) : aperçus de la réponse 9 b validés (« a, oui,
c’est bon ») ; section « Vos réponses » de `questions.md` ; statut de la spécification et § 6.2 ; tâches P41.4.5 et
P41.5.3 (l'aperçu 21 passe à P41.5.3) ; questions 10 et 11 posées sur la 4e page (§ 23). Rien n'est codé.

2026-12-12, choix reçus (4e page de choix, message de la session maître) : 10 a et 11 a ; ligne cochée aussi avec
l'heure de demi-tour (sortie 17 a) ; ombre de maintenant dans « Couverture » et ligne « Ombre du soleil » au catalogue,
groupe « Données ouvertes » (couches 17 a et 21 a) ; spécification (statut, § 6.2, 9, 11.1 et 13), « Vos réponses »,
tâches P41.4.4 à P41.4.6, légendes 28, 30 et 32 « A retenue » (§ 24). Rien n'est codé.

## 25. Code : soleil, horizon, ombre et champ de vision dans le cœur (2026-12-13, CI verte)

Session de code `p41-relief` (consigne `docs/BRIEF-code-p41-relief.md`), branche `claude/loving-wright-hqyz7u`.

- **Ce qui marche** : P41.4.1 (`Sun`, `SunDay`), P41.4.2 (`ReliefSampler`, `Horizon`, `TerrainSun`, tuiles d'altitude
  partagées avec le masque d'altitude), P41.4.3 (`ShadowSweep`, couleurs de 2 b, noyaux Rust `reliefShadow` et
  `reliefShade`), P41.5.1 (`Viewshed`, `LineOfSight`, noyaux `viewshedRays` et `viewshedClearances`) ; ADR-180.
- **Comment c'est vérifié** : tests de `:core` contre le SPA du NREL et l'exemple du § 3.3 de la spécification, ombre
  ≥ 99,5 % identique au lancer de rayons, horizon d'un plan à 1 %, ligne de vue symétrique et d'accord avec le champ
  de vision ; parité au bit près (`EngineParityTest`) ; journal (session code-p41-relief (1)). CI 49102650826 du
  commit `96a27f9` verte, contrôle sur émulateur compris, moteur natif actif ; temps relevés sur l'émulateur (médiane,
  une tuile de 256 px) : ombre et couleurs 155,5 ms en Kotlin, 150,1 ms par le moteur ; champ de vision de 5 km
  189,5 ms en Kotlin, 161,9 ms par le moteur.
- **Ce qui reste** : les calques et l'outil (§ 26), puis P41.4.6.

## 26. Code : l'outil « Soleil et vue » (2026-12-13)

- **Ce qui marche** :
  - P41.4.4 et P41.5.2 : calques `relief-shadow` et `relief-view` servis par `TileInterceptor`, sans réseau ; tuile non
    dessinée et `Problems.expected` quand les altitudes manquent ; part visible.
  - P41.4.5 : ligne « Soleil et vue d'ici › » du menu du point (aperçu 3) ; onglet Soleil (date, « Maintenant »,
    curseur du ciel au pas de 5 min, ombre recalculée au lâcher, légende, « Altitudes manquantes », carte grisée la
    nuit ; aperçu 8) ; fiche du point par un appui sur la carte, avec la bande d'horizon (aperçu 9) ; départ de la
    position suivie (altitude moins son incertitude), du waypoint sous le point central ou du centre.
  - P41.5.3 : onglet Vue (aperçu 11) et onglet Ligne de vue (aperçu 14), altitude de départ et sa source.
- **Comment c'est vérifié** : tests Robolectric sur une vallée synthétique (`ReliefToolTest`, `CenterPointTest`),
  `SunSheetTest`, `HorizonBandTest` ; `./gradlew check assembleDebug` vert ; rendus comparés aux aperçus, côte à côte
  (à gauche l'aperçu validé, à droite le rendu du code ; la carte est vide sous Robolectric, MapLibre n'y dessine pas) :
  `img/code-1-menu.png`, `img/code-2-soleil.png`, `img/code-3-fiche.png`, `img/code-4-vue.png`,
  `img/code-5-ligne-de-vue.png`. Écarts vus : aucun de disposition ; quelques tailles de texte un peu plus grandes que
  l'aperçu (polices de l'application).
- **CI** : run 49107273452 du commit `3726201` vert, contrôle sur émulateur compris : écran de carte en premier plan,
  sans plantage ni ANR, moteur natif aux commandes (textes de l'écran relevés dans le journal du job : « Point central
  de la carte : menu rapide », Menu, Cartes, Traces et waypoints, Ma position). Temps de ce run : ombre 138,9 ms en
  Kotlin, 124,3 ms par le moteur ; champ de vision de 5 km 129,9 ms en Kotlin, 167,1 ms par le moteur (au run
  précédent, 189,5 et 161,9 ms) : sur l'émulateur de la CI les deux sont du même ordre, l'écart change d'un run à
  l'autre ; à remesurer sur le poste (`tools/perf/E-engine.sh`).
- **Textes que les aperçus ne montraient pas** (écrits dans le ton des autres) : « B est visible depuis A » et son
  détail « La ligne de vue passe à 43 m au-dessus du relief. » ; « B : le sol » ; « Visez B avec la croix, puis « Viser
  B ici ». » ; « Pas de soleil direct ici ce jour-là » ; « Soleil levé tout le jour » et « Soleil couché tout le jour »
  (jour et nuit polaires) ; « Altitudes manquantes ici : enregistrez la zone ».
- **Ce qui reste** :
  - l'ombre de maintenant dans le favori « Couverture » (P41.4.4) et la ligne « Ombre du soleil » du groupe « Données
    ouvertes » (P41.4.5) : ce favori et ce groupe viennent du code de la session `p41-couches`, absent de cette branche ;
    à brancher quand les deux branches se rejoignent ;
  - capture de l'émulateur avec l'outil ouvert, ombre et vue par-dessus une couche de pentes (aperçus 18, 21, 25) et
    bande d'un jour d'été (aperçu 15) : à regarder à l'essai sur l'émulateur du poste (la CI ne lance que l'écran de
    carte) ;
  - P41.4.6, puis P41.5.4 avec P41.12.

## 27. Code : les altitudes de « Soleil et vue » dans « Enregistrer une zone » (2026-12-13)

- **Ce qui marche** (P41.4.6) : la ligne « Altitudes (soleil, vue) » sous « Altitudes (pour IGN Pentes) », chacune sa
  case (10 a), cochée quand l'outil a servi, décochable ; elle compte ce qu'elle ajoute aux lignes cochées au-dessus
  (zone et ses marges aux zooms 9 à 13, une tuile comptée et téléchargée une fois) ; 124 Kio la tuile d'altitude tant
  que moins de 20 sont enregistrées ; « Cartes » repliée : le résumé nomme les altitudes à télécharger et coupe d'abord
  les noms des cartes (11 a).
- **Comment c'est vérifié** : tests de `ZoneDownloader` (comptage, téléchargement une fois) et de `MapsViewModel` ;
  rendus côte à côte avec les images validées : `img/code-6-zone-deux-lignes.png` (28), `img/code-7-zone-replie.png`
  (30), `img/code-8-zone-noms-coupes.png` (32). Les chiffres des rendus sont ceux de la spécification § 9 : 36 tuiles et
  4,6 Mo, 62 tuiles et 7,9 Mo, 607 tuiles et 22,6 Mo, « altitudes 12,4 Mo », 1117 tuiles et 32,8 Mo. Écarts vus : le
  rendu est plus étroit (360 dp au lieu de 411) : dans le 32, c'est « OpenStreetMap… » qui se coupe au lieu de « IGN
  Phot… », selon la même règle ; dans le 28, « Altitudes (pour IGN Pentes (montagn… » se coupe, comme aujourd'hui ; les
  rendus Robolectric écrivent « 22.6 Mo » (locale des tests), l'application « 22,6 Mo ». Unfolded, le résumé ne nomme pas
  les altitudes, comme l'image 28 (les lignes le disent).
- **Pour `p41-sortie`** (spécification § 11.1) : `HorizonCodec`, l'horizon d'un point gardé avec une sortie, moins de
  3 Ko (720 angles au centième de degré, l'état de chaque rayon) ; le dernier soleil direct calculé sur l'horizon gardé
  est le même à 10 s près.
- **Choix faits sans aperçu** (rien de visible sur les images) : la ligne suit le « Zoom maximal » comme les autres (avec
  un zoom maximal de 11, elle garde les zooms 9 à 11) ; le réglage « l'outil a servi » reste après un redémarrage.
- **Ce qui reste** : la case cochée aussi quand « Heure de demi-tour » est allumée (réponse 17 a de `p41-sortie`, code
  absent de cette branche) ; à l'essai sur l'émulateur : taille annoncée contre taille téléchargée, puis l'outil en
  mode hors ligne sur la zone (« Altitudes manquantes » ailleurs).
- **CI** : le run du commit `2db5b69` a échoué avant les tests de `:data` et `:app` : Robolectric n'a pas pu télécharger
  son jar Android depuis Maven Central, sans cache ce jour-là (même cause que le 2026-10-28). Corrigé à la source :
  la CI le fait télécharger par le miroir Google de Maven Central, comme Gradle
  (`scripts/gradle-init/robolectric-mirror.init.gradle`, commit `38426e4`). Run 49112314038 du commit `38426e4` vert,
  contrôle sur émulateur compris (APK de release puis de debug lancés, sans plantage ni ANR, moteur natif aux
  commandes) ; temps : ombre 58,5 ms en Kotlin, 52,6 ms par le moteur ; champ de vision de 5 km 59,1 ms et 63,1 ms.

Code prêt pour l'essai : P41.4.1 à P41.4.6, P41.5.1 à P41.5.3 (38426e4)

## 28. Code : corrections après l'essai de la session maître (2026-12-13)

Essai de la session maître sur l'émulateur du poste : APK 0.4.606 (commit `38426e4`), au Tour, OpenStreetMap et IGN
Pentes. Réponse point par point.

- **A. « Altitudes manquantes ici » en ligne, et pour toujours** : corrigé. Cause : une tuile que MapLibre annule
  (elle a quitté l'écran) pendant son calcul était comptée comme des altitudes manquantes (journal : `relief.dem.load
  … Canceled` puis `relief.dem.missing`), et le calcul incomplet restait en mémoire. Maintenant l'annulation arrête le
  calcul sans rien compter ni garder ; un champ d'ombre ou une vue à qui il manque des altitudes n'est plus gardé ; le
  message se remet à zéro quand les tuiles changent (heure, jour, « Maintenant », onglet, réglages de la vue). En mode
  avion sur la zone enregistrée juste après le redémarrage : même cause (les premières tuiles annulées au démarrage de
  la carte), à revoir à l'essai.
- **B. Vue coupée au nord à la latitude de A** : pas reproduit. Sur de vraies altitudes du Tour (tuiles Terrarium, 25
  tuiles autour du point, calcul Kotlin ; le moteur natif donne les mêmes résultats au bit près, `EngineParityTest`),
  le visible monte au nord-est du point comme il descend au sud ; un test d'une cuvette vue tout autour le vérifie. La
  cause la plus probable est A : un calcul annulé, gardé en mémoire et servi ensuite à toutes les tuiles. À revoir à
  l'essai ; si la coupure reste, dire où était A (coordonnées) pour que je la refasse ici.
- **Repères absents de la carte** (épingle, œil, cercle du rayon, A et B) : la cause n'a pas pu être vue ici (MapLibre ne
  tourne pas sous Robolectric). Le code les recrée maintenant pièce par pièce (chaque image et chaque calque vérifié à
  part, remis au-dessus de tout à chaque affichage), l'image est nommée par le repère comme pour les membres du groupe
  (forme qui marche déjà sur l'émulateur), l'épingle a son propre calque. À vérifier à l'essai.
- **« Altitude du relief : aucun waypoint à ce point »** (aperçu 21) : corrigé quand le point n'a pas d'altitude connue
  (« Altitude du relief » seule reste pour un waypoint plus bas que le relief).
- **C. Hors ligne hors zone : « 00:00 → 00:00 », « 24 h 00 de soleil »** : corrigé. Sans altitude, chaque rayon de
  l'horizon valait −90° : le soleil passait la nuit. L'horizon ne descend plus sous l'horizon de la mer vu de l'œil (0°
  quand l'œil est inconnu ; −1,4° depuis 2 000 m). Sans altitude au point, la fiche dit « Altitudes manquantes ici :
  enregistrez la zone » (sous-titre et contenu), au lieu de « Calcul de l'horizon… » puis de chiffres faux. **Écart sans
  aperçu** : aucune image ne montre la fiche dans ce cas ; le texte est celui, validé, du panneau (aperçus 8 et 11),
  en rouge comme lui. Recommandation : le garder ; sinon, une preview de la fiche vide à faire.
- **Fiche (aperçus 9 et 15)** : les lignes 10° à 40° continuent en clair par-dessus le relief avec leur graduation
  (qui laisse la place aux heures) ; plus de place au-dessus du relief et du soleil (6° au lieu de 4°, et « 30° » sous
  le bord comme dans l'aperçu) ; lignes du tableau en 13 sp, la taille de l'aperçu : « Heure dorée » tient sur une
  ligne. Rendu côte à côte : `img/code-9-fiche-corrigee.png`. Épingle rouge sur la carte : voir « Repères » ci-dessus.
- **Ligne de vue (aperçu 14)** : place au-dessus du relief pour l'épingle de l'obstacle et son altitude (« 2378 m » au-
  dessus de l'épingle, ni sous elle ni coupée), à côté de l'épingle, vers le milieu du profil, s'il en manque encore.
  Rendu : `img/code-10-ligne-corrigee.png`. Repères A et B sur la carte : voir « Repères ». Vue : `img/code-11-vue-
  corrigee.png`.
- **« Soleil et vue d'ici » ouvre d'abord la fiche** : voulu. Spécification § 1 : « l'outil sur ce point, dans l'onglet
  Soleil, la fiche du point ouverte (aperçu 9) » ; la fiche se ferme par sa croix et laisse l'outil à onglets.
- **Taille de la zone : 27,5 Mo annoncés, 16,4 Mo téléchargés** : la tuile d'altitude pèse 142 Kio en moyenne, plus que
  les 124 Kio comptés : les altitudes sont sous-estimées, pas sur-estimées. L'écart vient donc des cartes : tant que
  moins de 20 tuiles d'une carte sont enregistrées, l'estimation compte 20 Ko la tuile (`TilePlanner.DEFAULT_TILE_BYTES`,
  inchangé par cette session), plus que les tuiles OpenStreetMap ou IGN Pentes de montagne ; les tuiles déjà
  enregistrées ou en erreur ne sont pas téléchargées non plus. Pour le dire sûrement : les chiffres de chaque ligne du
  panneau avant l'enregistrement (tuiles, Mo), et la taille de chaque carte après. Aucune correction faite.
- **Moteur natif, gain de 1,02** : pris acte ; le seuil de 1,3 est une proposition de la session maître, pas une règle
  de la spécification : à décider par l'utilisateur (garder le moteur pour ces calculs, ou les laisser au Kotlin).

- **CI** : run 49122905678 du commit `c1df083` vert, contrôle sur émulateur compris (APK de release puis de debug lancés,
  sans plantage ni ANR, moteur natif aux commandes). Branche privée : APK de debug 0.4.607 en artefact
  `toolmap-debug-apk` du run.

Code prêt pour l'essai : P41.4.1 à P41.4.6, P41.5.1 à P41.5.3, corrections de l'essai du 2026-12-13 (c1df083)

## 29. Code : second essai de la session maître, repères de la carte, API de l'horizon (2026-12-13)

Second essai de la session maître sur l'émulateur du poste (c1df083, 0.4.607) : A, C, la fiche, « 2378 m » et le texte
de la vue sont bons. Ce qui restait :

- **Repères de la carte** (épingle de la fiche, cercle du rayon, A, B et obstacle ; l'œil presque transparent ; le
  trait A–B tracé ; rien dans le journal) : la cause ne se voit pas sans MapLibre. Deux changements :
  - les calques des repères ne sont plus retirés puis remis à chaque affichage (un calque de symboles remis repart
    transparent : l'œil presque transparent), seulement ajoutés s'ils manquent ;
  - un outil d'essai (outils d'essai seulement, `ReliefMarksCheck`, `tools/emulator/relief-marks.sh`, appelé par
    `smoke.sh` dans la CI) ouvre l'outil au Tour, passe ses onglets et écrit dans le journal du job, pour chaque
    onglet, les calques du style dans l'ordre, les images des repères et le nombre de repères que MapLibre a
    réellement dessinés (« Marks of « Soleil et vue » on the map » dans le journal de la CI). Si un repère manque
    encore, ce journal dira lequel et pourquoi (calque absent, image absente, rien dessiné).
- **Repère de l'obstacle sur la carte** (aperçu 14) : ajouté (tête rouge-orangé sur une tige, au point de la ligne où le
  relief dépasse) ; l'épingle du profil et l'œil barré de l'encadré prennent la même couleur que l'aperçu (orange au
  lieu de rouge).
- **B tranché : pas de défaut, c'est le relief.** Trois points autour du Tour, rayon de 2 km, vraies altitudes : aucune
  coupure aux rangées de tuiles (le visible a des bords irréguliers des deux côtés de la limite z13/z14) ; et le champ
  de vision est d'accord avec la ligne de vue, calculée par un autre code (`LineOfSight`, profil point par point) : 309
  points sur 311, 140 sur 141 au nord de 300 m, pour le premier point (308 et 139 pour les deux autres). Le
  pourcentage identique avant et après la correction A le confirme : le calcul ne dépend pas des annulations. Pour le
  vérifier à l'essai : viser B, dans l'onglet Ligne de vue, au-delà de la ligne vue au nord : la ligne de vue doit
  dire « B n'est pas visible depuis A ».
- **Petits écarts** : « 8 h » ne touche plus « 30° » (une marge autour des graduations) ; « 1854 m » se place
  au-dessus du profil et de la ligne de vue sur toute sa largeur.
- **42,78, 0,14 hors ligne** : l'altitude du point (1913 m) vient des tuiles d'altitude déjà lues ou enregistrées à
  cet endroit (tuiles `terrarium` du stockage, ou cache mémoire du décodage) ; le reste manque, d'où « relief pris en
  compte jusqu'à 1 km ». L'horizon plat à 0° puis le saut à 12° au bord du graphique : les rayons sans altitude sont à
  l'horizon de la mer (correction C), le saut est l'endroit où commencent des altitudes connues. Voulu tant que des
  altitudes manquent (la fiche le dit) ; rien changé.

**API de l'horizon, pour la session des couches (couverture du réseau mobile)** : stable, aucun changement prévu.

- Point d'entrée : `fr.toolmap.core.relief.Horizon.of(relief: ReliefGrid, lat, lon, eyeM = 1.7, knownAltitudeM = null,
  maxDistanceM = 60_000.0, stepDeg = 0.5, bands = DistanceBands.VIEW, refraction = Refraction.LIGHT)`, module `:core`
  (Kotlin pur). `ReliefGrid(sampler)` lit les tuiles Terrarium 256 px par un `ReliefSampler` ; dans l'application,
  celui de Hilt (`ReliefModule`, `DemReliefSampler` : stockage d'abord, mode hors ligne, cache mémoire partagé avec
  les cartes selon l'altitude).
- Unités : degrés (latitude, longitude, azimut depuis le nord, sens horaire ; angles d'horizon au-dessus de
  l'horizontale), mètres (altitudes, distances, hauteur d'œil).
- Résultat `Horizon` : `anglesDeg` (un angle par rayon, `stepDeg` = 0,5° : 720 rayons), `distancesM` et `elevationsM`
  (le point qui fait l'horizon), `complete` et `readToM` (rayon sans altitude manquante, distance lue), `groundM`,
  `eyeAltitudeM`, `reachM`, `angleAt(azimutDeg)` (interpolé, jamais sous l'horizon de la mer depuis cette session),
  `completeAt(azimutDeg)`.
- Rayon : 60 km par défaut, lus à zoom 13 jusqu'à 2,5 km, 12 jusqu'à 6 km, 11 jusqu'à 12 km, 10 jusqu'à 25 km, 9
  jusqu'à 60 km (`DistanceBands.VIEW`) ; courbure de la Terre et réfraction légère (k = 0,13) comprises.
- Parité Rust : l'horizon d'un point n'a pas de code Rust (calcul Kotlin seul, quelques ms). Le moteur natif ne fait
  que l'ombre (`ShadowSweep`) et le champ de vision (`Viewshed.rays`, `Viewshed.clearances`), au bit près avec le
  Kotlin (`EngineParityTest`). Pour une couverture radio, le champ de vision (`Viewshed.compute`, mêmes unités, hauteur
  de l'antenne en `observerHeightM`) est sans doute plus proche du besoin que l'horizon.
- Garder ou transmettre un horizon : `HorizonCodec.encode` / `decode` (1 553 octets pour un horizon complet).
- Changement de cette session qui touche l'API : `angleAt` ne descend plus sous `floorDeg` (horizon de la mer vu de
  l'œil, 0° si l'œil est inconnu) ; `anglesDeg` garde les valeurs brutes (−90 pour un rayon où rien n'a été lu).


**Repères de la carte, vérifiés par la CI** (outil d'essai `ReliefMarksCheck`, run 49152340628, 1d2b542, vert, contrôle
sur émulateur compris) : MapLibre dessine chaque repère, onglet par onglet, au Tour :

| Onglet | Repères dessinés |
|---|---|
| Fiche (appui long) | épingle 1 |
| Vue (zoom 11) | œil 1, cercle du rayon en pointillés 1 |
| Ligne de vue | trait A–B 2 (deux tuiles), A et obstacle 2 (B caché par le relief) |

Pour le cercle : il était compté 0 dans les deux runs d'avant parce que l'outil d'essai regardait à zoom 13,5, où l'écran
de l'émulateur (320 × 640 px) tient entier dans le cercle de 5 km. Il passe aussi sur une source à lui
(`tm-relief-radius`), sans filtre. À l'essai : onglet Vue, dézoomer jusqu'à voir le cercle (5 km par défaut).
L'horizon n'a pas changé depuis la description ci-dessus.

Code prêt pour l'essai : P41.4.1 à P41.4.6, P41.5.1 à P41.5.3, corrections des deux essais du 2026-12-13 (1d2b542)

## 30. Code : troisième essai, repères invisibles expliqués (2026-12-14)

Troisième essai de la session maître (1d2b542, 0.4.613) : A, B, C et « 1854 m » au-dessus du profil sont bons. Ce qui
restait :

- **Repères invisibles à l'écran : cause trouvée, ce n'est pas le code.** Le rendu logiciel de l'émulateur
  (`-gpu swiftshader_indirect`, celui de la CI et, jusqu'ici, de l'émulateur du poste) ne dessine pas les symboles de
  MapLibre. La session maître l'a vérifié sur l'APK public 0.4.292 : sans pictogrammes, sans noms de waypoints et sans
  flèche de position en swiftshader, tous visibles en `-gpu host`. Avec 0.4.613 en `-gpu host`, l'épingle de la fiche se
  voit au Tour. Les calques témoins de la CI (pixels lus dans l'image de la carte, runs de 3b74fdc, 3f956f7 et 3b4548c)
  disent la même chose plus précisément :
  - les ronds (`CircleLayer`), les traits pleins et les tuiles se dessinent ;
  - le texte, les icônes SDF et les pointillés ne se dessinent jamais (0 pixel), que le calque soit tout en haut ou sous
    les traces, avec ou sans fondu des symboles ;
  - les icônes ordinaires ne se dessinent que par moments (un témoin de 16 px vu dans un onglet, pas dans les autres).

  **Pour la session « Sans réseau » (halos pâles, sans disque ni chiffre)** : même cause. Ses disques et ses chiffres
  sont des icônes ou du texte, ses halos des ronds ou des traits. L'essai des repères se fait en `-gpu host`.
- **L'outil d'essai** (`ReliefMarksCheck`, `relief-marks.sh`) compte les repères que MapLibre a placés, pas ceux qui
  se voient. En CI, aucune capture ne montre un symbole de la carte : il ne faut pas s'y fier pour ce qui se voit. Les
  calques témoins, la lecture des pixels et l'essai sans fondu ont été retirés (f6309a0) ; rien du code de l'application
  n'avait changé pour contourner le défaut, hormis le cercle du rayon, passé sur une source à lui avec un calque sans
  filtre, ce qui est plus simple et gardé.
- **« 8 h » contre « 30° » en été** : une heure laisse maintenant 12 dp libres de chaque côté d'une graduation (test
  en hiver, en été et à l'équinoxe).
- **« Altitude du relief : aucun waypoint à ce point » sur un point à 1854 m** : voulu. 1854 m est l'altitude du
  relief, lue sur les tuiles. Le texte dit qu'aucun waypoint à cet endroit ne donne une altitude plus juste : avec un
  waypoint, la ligne prend son altitude (aperçu 21, panneau de la vue).
- **API de l'horizon** : inchangée depuis le § 29.

À l'essai, en `-gpu host` : épingle (fiche), œil et cercle en pointillés (onglet Vue ; dézoomer pour voir le cercle de
5 km entier), A, B et obstacle (Ligne de vue).

Code prêt pour l'essai : P41.4.1 à P41.4.6, P41.5.1 à P41.5.3, corrections des trois essais des 2026-12-13 et 14 (f6309a0)

## 31. Code : quatrième essai, graduations et trait caché (2026-12-14)

Quatrième essai de la session maître (f6309a0, 0.4.618, émulateur en `-gpu host`) : l'épingle, l'œil, le cercle en
pointillés, A, B, l'obstacle, les altitudes du profil, l'ombre avec IGN Pentes et l'absence de bandeau en ligne sont
conformes. Ce qui restait :

- **Fiche d'été, graduations 40° à 10° absentes** : ce n'était pas MapLibre, le bandeau est dessiné par l'application.
  Une graduation posée sur le relief cédait la place aux heures. Elles restent maintenant toutes, et ce sont les heures
  qui s'écartent (12 dp sur les côtés, comme au § 30). Rendu : `img/code-12-fiche-graduations.png`.
- **« 8 h » gris sur le relief gris** : une heure posée tout entière sur le relief s'écrit en clair, comme les
  graduations ; à cheval sur une crête, elle reste foncée. Pas de halo : l'aperçu n'en a pas, et le clair est déjà la
  règle des graduations sur le relief.
- **Trait de la ligne de vue sur la carte** : après l'obstacle, il est rouge en pointillés (`#C8423B`), comme l'aperçu
  14 ; jusqu'à l'obstacle, il reste sarcelle.
- **Anneau de la croix du centre sur l'œil** : la croix du centre est celle de toute la carte ; l'outil ne la cache pas.
  Rien de voulu en particulier, rien changé.
- **API de l'horizon** : inchangée. `Horizon.of`, ses unités et son rayon sont ceux du § 29. Rien de prévu qui la
  touche ; si cela change, je l'écrirai ici avant de le pousser.

Code prêt pour l'essai : P41.4.1 à P41.4.6, P41.5.1 à P41.5.3, corrections des quatre essais des 2026-12-13 et 14 (7b9630a)

## 32. Code : « 40° » sur la crête ; secteur du champ de vision pour les couches (2026-12-14)

Cinquième essai de la session maître (7b9630a, 0.4.619, `-gpu host`) : conforme. Deux changements depuis :

- **« 40° » à cheval sur la crête** (33354b3) : une graduation ne s'écrit en clair que si tout son texte est sur le
  relief, la même règle que pour les heures ; à cheval sur une crête, elle reste foncée. Rien d'autre ne change à l'écran.
- **Secteur de rayons dans `Viewshed.compute`, demandé par la session des couches** (59acca7). C'est un **ajout
  facultatif à l'API** : l'appel existant ne change pas.
  - Nouveau paramètre `sector: Sector? = null`, avec `fr.toolmap.core.relief.Sector(fromDeg, toDeg)` : azimuts en
    degrés depuis le nord, sens horaire, bornes comprises. Le secteur passe par le nord quand `fromDeg > toDeg`
    (`Sector(330.0, 30.0)`). `Sector.contains(azimutDeg, margeDeg = 0.0)` est public.
  - Seuls les rayons du secteur sont lus, plus un rayon de marge de chaque côté (360° / nombre de rayons) : les tuiles
    d'altitude des autres directions ne sont pas demandées. Hors du secteur, `PolarViewshed.clearance` dit tout
    caché (dégagement −∞). `anyMissing` ne compte que les rayons lus.
  - Par défaut (`null`) : tous les rayons, comme avant ; « Vue d'ici » ne l'utilise pas.
  - Parité au bit près gardée sans toucher au moteur natif : les rayons hors secteur reçoivent un mur infini au
    premier échantillon, la même entrée pour le Kotlin et le Rust. `EngineParityTest` le vérifie une fois sur deux.
  - Test du secteur (`ViewshedTest.aSectorReadsOnlyItsRaysAndGivesTheSameInside`) : un secteur de 60° au nord ne lit pas
    les tuiles du sud ; il donne dans le secteur les mêmes dégagements que le calcul complet ; hors du secteur, tout est
    caché.
  - Le gain vient des lectures d'altitudes, ce qui coûte le plus ; le balayage des rayons, rapide, reste fait sur tous.

Code prêt pour l'essai : P41.4.1 à P41.4.6, P41.5.1 à P41.5.3, secteur du champ de vision (59acca7)

## 33. Nouveautés (2026-12-14)

Lignes pour `app/src/main/assets/nouveautes.md`, à réunir par la version d'essai (format de `docs/specs/app-update.md`
§ 3.5 de `claude/eager-fermi-sh7zkz` ; fichier non créé ici). Une ligne par changement visible de « Soleil et vue » ;
sujets hors de la liste fermée, donc l'émoji de ce qui change, tous d'Emoji 1.0 :

```markdown
## 2026-12-14
- ☀️ Ombre des montagnes heure par heure : menu d'un point ▸ Soleil et vue
- 🌄 Heures de soleil d'un point, crêtes comprises : touchez la carte
- 👁️ Ce qui se voit d'un point, en couleur sur la carte : onglet Vue
- 🔭 Voyez si B se voit depuis A, et ce qui le cache : onglet Ligne de vue
```

La section « Ombre du soleil » de la légende (aperçu `15-legende` des couches) n'est pas codée ici : la version d'essai
la code là où la légende et l'ombre se rejoignent.

## 34. Repère au sol du point étudié : état actuel et variantes (2026-12-14)

Demande de l'utilisateur (2026-12-14, onglet Soleil de la version d'essai) : « Je peux bouger depuis ce menu, c'est
bien mais je perd mon point d'intérêt. Laisse un marqueurs au sol pour que je garde mon point d'intérêt en tête ».
Aperçus seulement : aucun code avant son accord.

**Le point de chaque onglet aujourd'hui** (code de 9320541) :

| Onglet | Le point | Ce qui le marque sur la carte |
|---|---|---|
| Soleil | L'ombre et la position du soleil sont celles du **point d'ouverture** (le centre de la carte quand on choisit « Soleil et vue d'ici », ou le waypoint) ; la fiche, elle, est celle du **dernier point touché** (au départ, le point d'ouverture). | L'**épingle rouge**, seulement **tant que la fiche est ouverte**. Fiche fermée (pour voir l'ombre et l'heure, la capture de l'utilisateur), **rien** : c'est le défaut signalé. |
| Vue | Le **point d'ouverture**, jamais un point touché. | L'**œil** et le **cercle du rayon** en pointillés, tant que l'onglet est ouvert. |
| Ligne de vue | **A** = le point d'ouverture ; **B** = le centre de la carte quand on touche « Viser B ici » ; « ⇄ » les échange. | **A** et **B**, le trait sarcelle puis rouge après l'obstacle, et l'obstacle. |

Ce n'est jamais la position GPS. Tous ces repères sont posés au sol : ils restent à leur place quand on déplace la carte,
et ils disparaissent quand on ferme le panneau.

**Variantes** (onglet Soleil, fiche fermée, sur OpenStreetMap avec l'ombre ; le point est le centre de Chamonix, pas
une position réelle) :

| Aperçu | Variante |
|---|---|
| `img/33-repere-actuel.jpg` | Aujourd'hui : rien ne marque le point une fois la fiche fermée. |
| `img/34-repere-A-epingle.jpg`, `img/35-repere-A-carte-deplacee.jpg` | **A, recommandée : l'épingle rouge reste au sol.** C'est le même signe que la fiche, donc rien de nouveau à apprendre : l'épingle désigne toujours le point dont la fiche donne les heures. |
| `img/36-repere-B-soleil.jpg` | **B : un petit soleil posé au sol**, disque bleu nuit avec un soleil blanc de 30 dp, de la même famille que l'œil, A et B. |
| `img/37-repere-C-croix.jpg` | **C : une croix fine** bleu nuit de 24 dp. C'est elle qui cache le moins l'ombre autour du point, mais elle se confond avec la croix du centre de la carte. |

**Comportement, le même pour les trois variantes :**

- **Apparition** : à l'ouverture de l'outil, sur le point d'ouverture ; puis sur chaque point touché dans l'onglet
  Soleil.
- **Fiche fermée ou carte déplacée** : le repère reste au sol, sur son point (aperçu 35). Il ne suit pas le centre de
  l'écran.
- **Déplacement** : toucher ailleurs dans l'onglet Soleil le déplace et ouvre la fiche de ce nouveau point, comme
  aujourd'hui.
- **Onglets Vue et Ligne de vue** : il s'efface, puisque l'œil et A marquent déjà leur point. Il revient au retour sur
  l'onglet Soleil.
- **Disparition** : à la fermeture du panneau (×).

**Point lié, à trancher en même temps** : un point touché dans l'onglet Soleil ne change aujourd'hui ni l'œil de Vue ni A
de Ligne de vue, qui restent au point d'ouverture. Je recommande de les garder ainsi : l'ombre de l'onglet Soleil reste
calculée pour le point d'ouverture. Faire suivre le point touché partout est l'autre choix possible.

Question pour l'utilisateur : quel repère au sol pour le point étudié de l'onglet Soleil : A l'épingle rouge qui reste (recommandée), B un petit soleil au sol, ou C une croix fine ? Et un point touché dans l'onglet Soleil doit-il aussi devenir le point de Vue et de Ligne de vue (aujourd'hui non) ?

## 35. Thème sombre et grand texte : corrections ; couleurs de l'alerte et réduction du panneau à choisir (2026-12-14)

Demandes de l'utilisateur relayées par la session maître (téléphone en thème sombre, onglet « Ligne de vue ») :
« Change les couleurs du message d'alerte qui est totalement illisibles pour moi » et « Permet moi de diminuer cette
onglet sans fermer le menu, afin que je puisse apprécier plus d'espace d'écran ». Tous les écrans de l'outil ont été
rendus en clair, en sombre, puis en sombre avec un texte 1,3 fois plus grand (`ReliefToolTest.renders`).

**Corrigé sans attendre** (écarts avec les aperçus validés ; avant : `img/38-sombre-avant.png`, après :
`img/39-sombre-apres.png` et `img/40-sombre-apres-suite.png`, sections 38 et 39 de la page) :

- Profil de « Ligne de vue » : l'altitude de l'obstacle ne recouvre plus jamais celle de A ni les pastilles A et B. Elle
  reste au-dessus de son épingle comme l'aperçu 14 quand la place est libre ; sinon, à côté vers le milieu, puis de
  l'autre côté, puis sous le point, puis la place libre la plus proche (`ObstacleLabelPlaceTest`).
- « 0 » et la longueur sous le profil : couleur de texte secondaire du thème, lisible la nuit.
- Puces choisies (« une personne », « 5 km ») et pastille « 4 h 01 de soleil » : le sarcelle clair de jour, une sarcelle
  foncée sous un texte clair la nuit (contraste 8,1:1 ; 10,0:1 de jour, inchangé).
- Carré « Ombre du relief » de la légende : contour du thème la nuit, sinon il se fondait dans le panneau.
- Texte agrandi : « Viser B ici » et « Échanger A et B » passent sur deux lignes au lieu d'être coupés ; « Ligne de vue »
  des onglets aussi ; la date (« mardi 8 décembre ») passe à la ligne ; « Voir » et « Rayon » gardent leur mot entier et
  les puces vont à la ligne, à droite ; « Heure dorée » garde son libellé et le soir passe sous le matin, à droite.
- Le thème clair à la taille normale est inchangé (trois rendus de droite de `img/40-sombre-apres-suite.png`).

**À choisir** (aucun code avant la réponse) :

1. **Couleurs de la carte d'alerte la nuit** (`img/41-alerte-sombre.png`, section 41) : aujourd'hui le fond clair du
   jour porte le texte clair de la nuit (contraste 1,0:1). **A, recommandée** : fond brique ou sarcelle foncé, filet et
   icône de couleur, texte clair teinté (titre 11,4:1 et 9,7:1). B : fond du panneau et filet de couleur à gauche
   (13,0:1). C : la carte claire du jour avec un texte foncé (13,2:1), une tache claire dans le panneau sombre. La carte
   « B est visible » a le même défaut et suit le même choix. L'onglet Vue n'a pas de carte d'alerte : son seul message
   (« altitudes manquantes ») est dans la couleur d'erreur du thème, lisible. De jour, rien ne change.
2. **Réduire le panneau sans le fermer** (`img/42-reduire-panneau.png`, section 42), avec pour chaque variante comment
   réduire et rouvrir, ce qui reste sur la carte, et ce que font un changement d'onglet et un toucher de la carte.
   **A, recommandée** : un chevron dans la bande replie le panneau sur sa bande, qui dit l'heure ou l'onglet ; la bande
   se touche pour rouvrir. B : un bandeau fin de 40 dp au-dessus de la barre. C : une poignée pour glisser le panneau à
   une hauteur basse (onglets et curseur de l'heure). Dans les trois, tout reste dessiné sur la carte (ombre, épingle,
   œil et cercle, A et B). La place du panneau au-dessus de la barre ne change pas (la session de la version d'essai
   refait la mise en page commune).
3. Le repère au sol du point étudié (§ 34, sections 33 à 37) attend toujours sa réponse.

Question pour l'utilisateur : la nuit, quelles couleurs pour la carte d'alerte de « Ligne de vue » : A fond foncé teinté (recommandée), B filet de couleur sur le fond du panneau, ou C la carte claire du jour avec un texte foncé ? Pour réduire le panneau sans le fermer : A la bande seule avec un chevron (recommandée), B un bandeau fin au-dessus de la barre, ou C glisser le panneau vers le bas ; et ce geste doit-il valoir pour tous les panneaux de l'application ? Enfin, quel repère au sol pour le point étudié (§ 34 : A l'épingle, B le petit soleil, C la croix) ?

## 36. Code : les choix du 2026-12-14 (épingle, point touché partout, alerte de nuit, panneau réduit) (2026-12-14)

Réponses de l'utilisateur (8e page, relayées par la session maître) : Soleil 12 a, 13 b, 14 a, 15 a, 16 a. Codé :

- **Soleil 12 a, l'épingle rouge reste au sol** (aperçus 34 et 35, § 34) : dans l'onglet Soleil, l'épingle marque le
  point étudié, fiche ouverte ou fermée ; elle reste à sa place quand la carte bouge, s'efface dans Vue et Ligne de vue
  (l'œil et A y marquent le point), revient dans Soleil, disparaît avec le panneau.
- **Soleil 13 b, le point touché vaut partout** : un toucher de la carte dans l'onglet Soleil fait du point touché le
  point de l'outil : l'œil de Vue (et son cercle de rayon, centré sur l'œil comme l'aperçu 11) et A de Ligne de vue ; B
  ne bouge pas. Rien d'autre ne change à l'écran par rapport aux aperçus validés : l'ombre de l'onglet Soleil ne dépend
  que de la direction du soleil, la même sur toute la carte à ces distances, et les heures du curseur ne glissent que de
  quelques secondes. Un point touché n'a ni nom ni altitude connue : Vue et Ligne de vue disent « ce point » et
  l'altitude du relief, comme pour le centre de la carte.
- **Soleil 14 a, alerte de nuit** (aperçu 41, variante A) : en thème sombre, « B n'est pas visible depuis A » sur fond
  brique foncé, « B est visible depuis A » sur fond sarcelle foncé, filet et icône de couleur, texte clair teinté ;
  thème clair inchangé.
- **Soleil 15 a et 16 a, la bande et un chevron** (aperçu 42, variante A) : ⌄ à côté de × réduit le panneau à sa bande,
  qui dit l'onglet et l'essentiel (« Soleil · 10:30 », « Vue · 66 % visible », « Ligne de vue ») ; ⌃ ou un toucher de
  la bande le rouvre. Tout reste dessiné sur la carte. Choisir un onglet rouvre le panneau ; un toucher de la carte dans
  Soleil ouvre la fiche du point déjà réduite. La pièce est commune, pour tous les panneaux (16 a) :
  `ToolPanel(…, fold = PanelFold(folded, onFold, title, subtitle))` dans `map/PanelParts.kt` (`BarPanel(showContent =
  false)` une fois réduit) ; le résumé est fourni par le panneau. La place du panneau par rapport à la barre n'a pas
  changé : la session de la version d'essai la reprend en réunissant cette branche.

Rendus : `img/code-13-reduit-alerte.png` (Soleil réduit en clair et en sombre, Ligne de vue réduite, alerte de nuit à
taille normale et ×1,3). Le moteur natif n'est pas touché (version 4 inchangée).

## 37. Calque « Ombre du soleil » de la pile ; bande réduite pour tous les panneaux (2026-12-14)

Deux points relevés par la session de la version d'essai (son rapport, § 5, points 3 et 13), relayés par la session
maître.

**1. Le calque « Ombre du soleil » de la pile n'est pas encore branché, et ne peut pas l'être sur cette branche.**
Jusqu'ici, seul l'outil dessine l'ombre (`ReliefOverlay`, hors de la pile). Le brief interdit de fusionner une autre
branche (« Ne fusionne aucune autre branche »). Or tout ce dont ce calque a besoin dans la pile n'existe que sur les
branches des couches, du risque d'avalanche et de la version d'essai :

- une source calculée sur le téléphone (`toolmap-computed:`, `TileSource.isComputed`), jamais téléchargée ;
- le groupe « Données ouvertes » du catalogue ;
- `DataLegend.SUN_SOURCE_ID`, `SunFacts` et `rememberSunFacts` ;
- le `StackToStyle` qui donne aux tuiles leurs paramètres.

Écrire ici des copies de ces pièces ferait des conflits à chaque réunion de branches. Ce qui est propre à l'ombre est
donc prêt ici, et le raccord tient en quatre points sur la branche qui réunit le reste :

| Pièce | Où | État |
|---|---|---|
| L'ombre de maintenant, au pas de 5 minutes, le soleil vu du centre de la carte ; rien la nuit | `ReliefTiles.nowQuery(epochMs, lat, lon)` : `sun=<azimut>,<hauteur>` ou `null` ; `ReliefTiles.sunAt` et `STEP_MS` existaient déjà | **Prêt** (`ReliefTilesTest`) |
| « Altitudes manquantes ici » sous le centre de la carte | `ReliefTiles.missingAt(lat, lon, zoom)` : vrai quand la tuile d'ombre sous ce point, à ce zoom, n'a pas été dessinée faute d'altitudes ; oublié dès qu'elle l'est. `ReliefTiles` est un singleton (`TileModule.reliefTiles`), le même que lit l'intercepteur | **Prêt** (`ReliefTilesTest`) |
| Les tuiles `relief-shadow/{z}/{x}/{y}?sun=…` | `TileInterceptor` les sert déjà par leur id, avant toute recherche au catalogue (`ReliefTiles.SHADOW_SOURCE_ID = "relief-shadow"`, égal à `DataLegend.SUN_SOURCE_ID`) | **Prêt** (outil) |
| Raccord, à faire là où les autres pièces existent | (a) `builtin-sources.aqx` : `<source id="relief-shadow" layer="true" opacity="100">`, nom « Ombre du soleil », copyright « Mapzen », `<zoom-levels z="8-20"><server>toolmap-computed:relief-shadow</server></zoom-levels>`, dans le groupe « Données ouvertes », troisième ligne « Calculée sur le téléphone » (§ 13 de la spec) ; (b) `StackToStyle` : pour ce calque, la source `StyleSources.id("relief-shadow", ReliefTiles.nowQuery(maintenant, centre))`, calque caché quand c'est `null`, recalculée à chaque pas de 5 minutes (le même minuteur que `rememberSunFacts`) ; outil ouvert, l'outil garde sa propre ombre à l'heure du curseur, comme aujourd'hui ; (c) `rememberSunFacts` : `missing = reliefTiles.missingAt(lat, lon, floor(zoom))` ; (d) le favori « Couverture » (P41.12.11) y met ce calque | **À faire** |

Je peux faire (a) à (d) moi-même si la session maître lève pour cette tâche la règle « ne fusionne aucune autre
branche » (en partant de la branche de la version d'essai, ou en y fusionnant celle des couches) ; sinon, la session
de la version d'essai les fait en réunissant cette branche. Rien d'autre ne bloque.

**2. La bande réduite, pièce commune.** `PanelFold` se donne maintenant à la bande elle-même :

- `PanelBand(…, fold = PanelFold(folded, onFold, title, subtitle, subtitleLines))` et `PanelHeader(title, onHelp, fold)`
  ont le chevron, placé avant leurs boutons : « ? », ✕, et la flèche de retour (`leading`) reste à gauche.
- Réduite, la bande prend le titre, le sous-titre et le nombre de lignes du `PanelFold` (ceux de la bande s'ils sont
  `null`) ; un toucher sur la bande la rouvre.
- Le panneau garde son cadre, avec `BarPanel(showContent = !folded)`. `ToolPanel(…, fold = …)` passe par la même
  bande.
- Un sous-titre trop long finit maintenant par « … » au lieu de perdre son dernier mot sans le dire. C'est valable pour
  toutes les bandes.
- « Soleil et vue » donne deux lignes à son sous-titre : au texte agrandi, « Ombre du relief · mar. 8 déc. 2026 » passe
  à la ligne avec son année.
- La place du panneau par rapport à la barre n'a pas changé.

**CI** : run 49395502097 (cf5035a0) vert, contrôle sur émulateur compris (application au premier plan, aucun plantage ni
ANR, moteur natif aux commandes) ; il contient aussi e52ab52 (§ 36), dont le run a été remplacé par ce push. Le calque
de la pile (point 1) reste au raccord décrit plus haut.

Code prêt pour l'essai : P41.5.2 (thème sombre et grand texte, 84d96ec), P41.4.5 (épingle qui reste, point touché partout, alerte de nuit, panneau réduit, e52ab52), P41.4.4 (ombre de maintenant et altitudes manquantes pour la pile, bande réduite commune) (cf5035a0)

## 38. Garde contre les fonds clairs écrits en dur (2026-12-14)

La session de l'interface a écrit `LightBackgroundsTest` (`core/src/test/kotlin/fr/toolmap/core/night/`, sa branche à
b47f676). Copié ici tel quel, même chemin et même contenu : **vert sans autre changement**. Les trois fonds qu'il
relevait dans la version d'essai (e9bfd7e9, ancienne version de cette branche) étaient déjà corrigés :

| Fond | Corrigé | En thème sombre |
|---|---|---|
| Pastille de durée de la fiche (`#D4EEEC`) | 84d96ec (§ 35) | sarcelle foncée `#1E4A48` sous `#D4EEEC`, 8,1:1 |
| Carte « B est visible depuis A » (`#DDF1EF`) | e52ab52 (§ 36, Soleil 14 a) | `#103E3B`, filet `#5CC9C2`, titre `#CDEFEA`, 9,7:1 |
| Carte « B n'est pas visible depuis A » (`#FBE5E3`) | e52ab52 (§ 36, Soleil 14 a) | `#3D201C`, filet `#FF8F70`, titre `#FFDAD4`, 11,4:1 |

De jour, ces fonds clairs restent ceux des aperçus validés. Le texte posé dessus a une couleur foncée fixe
(`#122027`, ou le pétrole des puces), comme le veut la règle du test. Le thème clair n'a pas changé.

**CI** : run 49403863491 (9100012a) vert, contrôle sur émulateur compris (APK de release puis de debug : au premier
plan, aucun plantage ni ANR, moteur natif aux commandes).

Code prêt pour l'essai : P41.5.2 (garde des fonds clairs, `LightBackgroundsTest` vert), avec P41.4.5 et P41.4.4 de Soleil 12 à 16 (9100012a)

## 39. Essai du 2026-12-15 : unités coupées, onglet rogné (2026-12-15)

Essai de la session maître sur l'émulateur (9100012a, dans la version d'essai 0.4.1206) : les points 6 à 9 sont
conformes. Il restait trois écarts de mise en page au texte ×1,3, tous corrigés :

1. **Une unité seule à la ligne** (« …de vue de 21 » / « m. », « œil à 1,7 » / « m », « (2785 » / « m) »). Tous les
   nombres des textes de l'outil (altitudes, distances, rayons, durées, « 66 % ») gardent maintenant leur unité par
   une espace insécable (`nb()` autour de `Formats` et de `TrackFormat.duration`, `metres()`).
2. **« ✓ Ligne de vue » rogné par le contour du sélecteur.** Le premier et le dernier libellé gardent 8 dp de marge
   du côté arrondi, à 1,3 comme à 1,0. Au texte agrandi, le libellé passe sur deux lignes plutôt que d'être coupé.
3. **« Échanger A et B »** : « A et B » est en insécables, la coupure tombe après « Échanger ».

Les graduations du graphique (2,95:1) ne changent pas, comme convenu.

Rendus (`img/code-14-insecables.png`), de gauche à droite :
- Ligne de vue en sombre ×1,3 ;
- son bas, défilé jusqu'aux boutons ;
- Ligne de vue en clair à la taille normale ;
- Vue en sombre ×1,3.

**CI** : run 49455572942 (ffb676ba) vert, contrôle sur émulateur compris (APK de release puis de debug : au premier
plan, aucun plantage ni ANR, moteur natif aux commandes).

Code prêt pour l'essai : P41.5.2 (unités insécables, onglet « Ligne de vue » dans sa marge, « Échanger A et B ») (ffb676ba)

## 40. Faire défiler le temps dans l'onglet Soleil : état actuel et variantes (2026-12-15)

Demande de l'utilisateur, relayée par la session maître. Ses mots, avec une capture de l'onglet Soleil de la version
d'essai 0.4.1206 (thème sombre, texte agrandi) : « Permet de faire défilé le temps. Les minutes s'écoule en seconde ».
Lecture de la session maître, reprise ici : l'heure avance toute seule, **une minute de la journée par seconde**, et
l'ombre du relief suit. C'est l'idée « Lecture automatique de l'ombre au fil de la journée » du § 10. Aperçus
seulement : aucun code avant son accord.

**Images** (411 dp, la largeur de l'émulateur d'essai). Le premier écran de chaque image est l'application telle
qu'elle est, rendue par le code (`ReliefToolTest.rendersTheSunTabAt411`) ; les autres sont des maquettes :

| Image | Thème |
|---|---|
| `img/45-lecture-clair.jpg` | clair |
| `img/46-lecture-sombre.jpg` | sombre |
| `img/47-lecture-sombre-13.jpg` | sombre, texte ×1,3 |

Le point est le centre de Chamonix, pas une position réelle.

**Variantes :**

- **A, recommandée : un bouton ▶ dans la rangée du jour**, entre « › » et « Maintenant ».
  - En lecture, il devient ‖ (pause), sur la couleur d'accent.
  - La bulle de l'heure et le curseur avancent. Panneau réduit en bande, la bande dit « Soleil · 12:24 » et garde un
    bouton ‖ pour arrêter sans rouvrir.
  - Rien d'autre ne change de place. Au texte ×1,3, la date passe sur deux lignes, comme aujourd'hui.
- **B : le même bouton, et un choix de vitesse** sous le curseur : 1 min/s (au départ, les mots de l'utilisateur),
  2 min/s, 5 min/s.
  - Pas plus vite : au-delà de 5 min/s, l'ombre devrait se recalculer plusieurs fois par seconde (voir le coût).
  - Une ligne de plus dans le panneau.
- **C : le bouton dans la bulle de l'heure** : « ▶ 10:30 ».
  - La rangée du jour ne change pas, mais le bouton est petit (24 dp) et se voit moins.
  - La lecture tourne en boucle sur la journée de soleil, du lever au coucher, jusqu'à la pause.

**Comportement :**

| Question | A et B | C |
|---|---|---|
| D'où part la lecture | De l'heure du curseur ; du lever si le soleil est couché à cette heure | Pareil |
| Au coucher | Arrêt, le curseur reste au coucher ; ▶ repart du lever | Retour au lever, en boucle |
| À 24:00 (jour polaire, sans coucher) | Arrêt à 24:00 | Retour à 00:00 |
| Toucher le curseur | Pause ; le doigt reprend la main | Pareil |
| Toucher la carte | Pause ; la fiche du point s'ouvre, comme aujourd'hui | Pareil |
| Jour précédent ou suivant, « Maintenant » | Pause, puis le nouveau jour ou maintenant | Pareil |
| Autre onglet, ✕ | Pause ; l'onglet Vue ou Ligne de vue n'a pas d'heure | Pareil |
| Panneau réduit en bande | La lecture continue : c'est là qu'on voit le mieux la carte | Pareil |
| Écran éteint, application en arrière-plan | Pause, sans reprise seule au retour | Pareil |

**Durée à 1 min/s** (minutes de la journée par seconde) :

| Ce qu'on regarde | Durée réelle | Durée de la lecture |
|---|---|---|
| 8 décembre, au centre de Chamonix, du lever au coucher sans relief (08:01 à 16:48) | 8 h 47 | 8 min 47 s |
| Le soleil direct au point ce jour-là (aperçu 9) | 4 h 01 | ≈ 4 min |
| Fin juin, au même endroit | ≈ 15 h 30 | ≈ 15 min 30 s |
| Toute la journée, de 00:00 à 24:00 | 24 h | 24 min |

À 5 min/s (B), la journée de décembre dure 1 min 45 s.

**Ombre et coût.** Je recommande de garder **le pas de 5 minutes** de l'ombre (§ 6.2), sans recalcul chaque minute :

- **Ce qu'on voit** : la bulle avance chaque seconde ; à 1 min/s, l'ombre change toutes les 5 secondes.
- **Coût d'un écran d'ombre** (mesures de P41.4.3, § 10) : 2,6 à 8,1 ms par tuile pour le moteur natif sur la machine
  de mesure. Un écran compte 12 à 20 tuiles : 50 à 160 ms, et sans doute 1,5 à 3 fois plus sur un téléphone moyen,
  soit ≈ 75 à 480 ms.
- **Au pas de 5 minutes, à 1 min/s** : un écran toutes les 5 s, soit ≈ 2 à 10 % d'un cœur pendant la lecture.
- **Recalcul chaque minute** : un écran par seconde, soit ≈ 8 à 50 % d'un cœur. Sur un téléphone lent, une ombre ne
  serait pas finie que la suivante serait demandée ; la carte clignoterait sans rien montrer de plus. Les ombres de
  5 minutes en 5 minutes se suivent déjà de près.
- **B à 5 min/s** : un écran par seconde, la limite.
- **Batterie** : la lecture tient un cœur un peu occupé et l'écran allumé. Ce n'est pas plus que de faire glisser le
  curseur à la main, et elle s'arrête d'elle-même au coucher (A, B) ou avec l'écran.
- **Mémoire** : chaque pas déjà vu reste en mémoire (48 champs). Une deuxième lecture du même jour, sur la même vue,
  coûte presque rien.
- **À mesurer à l'essai** : la lecture elle-même sur l'émulateur (`tools/perf`), si l'utilisateur choisit une
  variante.

Question pour l'utilisateur : pour faire défiler le temps dans l'onglet Soleil (une minute de la journée par seconde, l'ombre suit) : A un bouton ▶ dans la rangée du jour, arrêt au coucher (recommandée), B le même avec un choix de vitesse (1, 2 ou 5 min/s), ou C le bouton dans la bulle de l'heure, en boucle sur la journée de soleil ? Et l'ombre : au pas de 5 minutes, qui change toutes les 5 secondes (recommandé), ou chaque minute, plus coûteux ?

## 41. Corrections de l'essai sur l'émulateur de ffb676ba : segments, ✓ et heures de la fiche (2026-12-15)

L'essai de la session maître a trouvé trois défauts, à ×1,3 ou sur un écran de 360 dp. Ils sont corrigés sans
s'écarter des aperçus validés : pas de libellé raccourci, pas de texte plus petit, pas de rangée qui défile.

1. **Les trois segments « Soleil · Vue · Ligne de vue » gardent la même hauteur.**
   - Quand « Ligne de vue » passe sur deux lignes, la rangée prend la hauteur du plus haut, et les deux autres
     segments s'étirent avec lui.
   - Aucun ne dépasse plus de la rangée.
2. **Le ✓ ne touche plus le trait de séparation.**
   - Le ✓ est maintenant dans la ligne du libellé : la largeur du libellé lui laisse sa place. Avant, la case
     du libellé passait sous le ✓ et débordait de 16 dp vers la gauche.
   - Pour que « Ligne de vue » tienne encore sur deux lignes avec son ✓ (sinon, à 360 dp ×1,3, il lui fallait trois
     lignes et « vue » était rogné), les côtés droits des segments, là où ils se touchent, ont une marge de 4 dp au lieu de 12.
   - L'écart entre le ✓ et le libellé passe à 6 dp, au lieu de 8.
   - Les bouts arrondis gardent leur marge : 12 dp, plus les 8 dp du § 39.
3. **Fiche « Soleil ici » : l'heure de fin ne disparaît plus.**
   - « 12:18 → 16:19 » ne se coupe plus (espaces insécables).
   - Quand la ligne n'a plus la place pour la pastille « 4 h 01 de soleil », la pastille passe dessous, sans
     changer de taille. À 411 dp, et à 360 dp ×1,0, rien ne change : la pastille reste à droite.

Remarques de l'essai, corrigées aussi :
- le jour ne se sépare plus de son mois en fin de ligne (« mardi / 8 décembre », « mar. 8 déc. / 2026 ») ;
- les deux boutons de la rangée de « Ligne de vue » gardent la même hauteur.

Vérification :
- Le test `ReliefToolTest.keepsTheSegmentsEvenAndTheHoursWholeAt360WithLargeText` mesure, à 360 dp, en sombre et
  ×1,3 :
  - les trois segments, de même hauteur ;
  - la case de « Ligne de vue », à 26 dp au moins du bord gauche de son segment et à 8 dp au moins de son bout
    arrondi ;
  - la ligne des heures de la fiche, entière sur sa ligne.
- Rendus : `img/code-15-segments-heures.png` (à gauche, l'onglet Ligne de vue ; à droite, la fiche).

CI : run 49500263831 (commit d5ed5ea), verte, contrôle sur émulateur compris.

Code prêt pour l'essai : P41.4.5, P41.5.2 (d5ed5ea)

## 42. Essai de d5ed5ea : la date entière à 360 dp ×1,3 ; titre de la fiche et heure dorée cachée (2026-12-15)

**1. La date entre les flèches se lit en entier, toujours sur deux lignes : le jour de la semaine, puis le jour et son
mois.** Mesures à 360 dp ×1,3 :
- la boîte de la date faisait 107,7 dp dans le test (103,7 dp sur l'émulateur) ;
- « 15 décembre » demande 117 dp, « 30 septembre » (le mois le plus long) 123,7 dp, « 28 novembre » 116 dp.

La place est reprise sans rien changer de ce que montrent les aperçus validés : même texte, même taille, même
disposition.
- L'écart de 8 dp entre « › » et « Maintenant » est retiré : la marge de toucher de la flèche les sépare déjà.
- La marge intérieure de « Maintenant » passe de 12 à 8 dp.
- La date peut aussi s'étendre sur les marges de toucher des deux flèches, 4 dp de chaque côté. Les flèches ont
  une zone de toucher de 48 dp autour de leur rond de 40 dp, et rien n'y est dessiné. La zone de toucher des
  flèches ne change pas.
- La boîte gagne ainsi 24 dp : 131,7 dp dans le test, ≈ 127,7 dp sur l'émulateur, assez pour « 30 septembre ».

Test : `ReliefToolTest.keepsTheDateWholeAt360WithLargeText` vérifie que « mercredi » et « 30 septembre », puis
« mardi » et « 15 décembre », sont chacun entiers sur leur ligne. Rendu : `img/code-16-date.png`.

**2. Titre de la fiche « Soleil ici · mar. 15… » à 360 dp ×1,3.**
- Les aperçus validés ne montrent pas ce titre à ×1,3 : l'aperçu 9 est au texte normal, et le titre y est entier.
- À ×1,3, le titre tient sur une ligne et se termine par « … », comme les autres titres de panneau de l'application.
- Rien n'est changé. Question pour l'utilisateur, avec les autres titres coupés au texte ×1,3 : faut-il laisser le
  titre passer sur deux lignes à ce réglage ?

**3. « Heure dorée » : l'heure cachée par le relief est en gris pâle, contraste 3,28:1 en clair.**
- Cette couleur vient de l'aperçu 9 validé : le texte « 07:40–08:51 caché » y est en `#8A989E` sur blanc,
  ≈ 2,9:1, encore plus pâle.
- Le code a repris ce gris : `onSurfaceVariant` à 70 %, 3,28:1, à peine plus foncé.
- Le pâle dit « caché par le relief », par opposition aux heures en gras où le soleil arrive.
- Rien n'est changé. Pour 4,5:1, il faudrait `onSurfaceVariant` sans transparence (≈ 6:1). La différence avec les
  heures au soleil tiendrait alors au gras et au mot « caché ». C'est à montrer à l'utilisateur.

CI : run 49545287591 (commit c6a0640), verte, contrôle sur émulateur compris.

Question pour l'utilisateur : au texte agrandi ×1,3, le titre de la fiche « Soleil ici · mar. 15 déc. » se termine par « … » : faut-il le laisser passer sur deux lignes ? Et l'heure dorée cachée par le relief, en gris pâle (3,28:1, comme l'aperçu 9) : la garder pâle, ou la foncer (≈ 6:1), la différence tenant alors au gras et au mot « caché » ?

Code prêt pour l'essai : P41.4.5 (c6a0640)

## 43. Essai de c6a0640 : la date ne recouvre plus les flèches ; à 360 dp ×1,3, choix à faire (2026-12-15)

**Erreur du § 42, corrigée.** Le § 42 disait que la date s'étendait sur les marges de toucher des flèches, sans rien y
dessiner. C'était faux : les flèches sont mises en page à 40 dp, et leur zone de toucher de 48 dp déborde de 4 dp
autour, sans prendre de place. D'où les deux défauts de l'essai :
- la date était dessinée sur les ronds (à 411 dp ×1,3 et à 360 dp ×1,0) ;
- « Maintenant », collé au rond de « › », recouvrait la marge de toucher de la flèche : un toucher juste à droite de
  « › » ramenait à aujourd'hui.

Le § 42 disait aussi « toujours sur deux lignes ». Ce n'est pas vrai : la date tient sur une ligne quand elle a la place
(à 1,0), et passe sur deux lignes sinon.

**Corrigé :**
- La date garde 4 dp au moins entre son texte et les ronds des flèches, quel que soit le mois.
- L'écart de 8 dp entre « › » et « Maintenant » revient : la zone de toucher de « › » est de nouveau libre.
- « Maintenant » garde sa marge intérieure de 8 dp (12 avant le § 42).
- Test `ReliefToolTest.keepsTheDateClearOfItsArrows` (360 dp ×1,0 ; 411 dp ×1,0 et ×1,3 ; 30 septembre et
  15 décembre) :
  - le texte reste à 4 dp au moins de chaque rond ;
  - « Maintenant » reste à 4 dp au moins du rond de « › » ;
  - la date est sur une ligne, ou le jour de la semaine puis le jour et son mois.

**Ce qui reste, à 360 dp ×1,3 seulement.** Avec ces marges, la boîte de la date fait 107,7 dp (≈ 104 dp sur
l'émulateur). Les dates les plus longues demandent :

| Date | Largeur demandée |
|---|---|
| « 30 septembre » | 123,6 dp |
| « 15 décembre » | 117 dp |
| « 28 novembre » | 116,6 dp |
| « 31 octobre » | ≈ 96 dp, tient |

Septembre, novembre et décembre se coupent donc encore (« 30 septemb »). Aucune place ne reste à reprendre sans changer
ce qu'on voit au-delà des aperçus validés. Aperçus rendus par le code, à 360 dp ×1,3, le 30 septembre :
`img/48-date-360-clair.jpg` et `img/49-date-360-sombre.jpg`. Le premier écran est l'état actuel, rogné.

- **A, recommandée : le mois abrégé, seulement quand il ne tient pas** : « mercredi / 30 sept. ».
  - Mêmes abréviations que la ligne sous le titre du panneau (« mer. 30 sept. 2026 »).
  - Rien d'autre ne bouge. Les autres réglages gardent le mois en entier.
- **B : « Maintenant » passe sous la rangée, à droite, seulement quand la date ne tient pas.**
  - La date tient alors sur une ligne.
  - Le panneau grandit d'une ligne (≈ 48 dp) et cache un peu plus la carte.
- **C : « Maintenant » devient un bouton rond à icône (↻), seulement quand la date ne tient pas.**
  - Le mot n'est plus écrit ; il reste lu par TalkBack.
  - L'icône se comprend moins bien que le mot.

**Autre défaut vu sur ces rendus** (pas dans l'essai) : à 360 dp ×1,3, sous le curseur de l'heure, l'heure du coucher
touche « 24:00 » (« 19:1524:00 » le 30 septembre). Je le corrige dès que la date est réglée, sans changer l'aperçu :
la marque du coucher cède la place, et « 24:00 » reste seul quand ils se touchent.

Question pour l'utilisateur : à 360 dp avec le texte agrandi ×1,3, « mercredi 30 septembre » ne tient pas entre les flèches de la date : A le mois abrégé quand il ne tient pas, « 30 sept. » (recommandée), B « Maintenant » passe sous la rangée, ou C « Maintenant » devient un bouton à icône ?

## 44. Aperçus « Soleil 21 » et « Soleil 22 » ; l'heure du coucher et « 24:00 » sous le curseur (2026-12-15)

Rendus par le code de l'application, à 360 dp ×1,3, en clair et en sombre. Le point est le centre de Chamonix, pas
une position réelle. Les variantes proposées ont été rendues par une modification temporaire, retirée ensuite : aucun
code de l'application ne change avant la réponse de l'utilisateur.

**Soleil 21 · Titre de la fiche « Soleil ici » au texte ×1,3** (`img/50-titre-fiche.jpg`) :
- **Recommandée : le titre entier sur deux lignes**, la date insécable, « Soleil ici · / mar. 8 déc. ».
  - La date est ce que le titre apprend : sans elle, on ne sait pas de quel jour parle la fiche.
  - La bande du titre grandit d'une ligne, seulement quand le titre ne tient pas.
  - Le même réglage pourrait servir aux autres titres coupés au texte ×1,3.
- Aujourd'hui : une ligne, « Soleil ici · mar. 8 d… ».

**Soleil 22 · Heure dorée cachée par le relief** (`img/51-heure-doree.jpg`, contrastes mesurés sur les rendus) :

| Variante | Clair | Sombre |
|---|---|---|
| **Recommandée : le gris foncé**, `onSurfaceVariant` sans transparence | 6,45:1 | 8,15:1 |
| Aujourd'hui : le gris pâle de l'aperçu 9, `onSurfaceVariant` à 70 % | 3,28:1 | 4,73:1 |

- Avec le gris foncé, la différence avec les heures au soleil tient au gras et au mot « caché ». Elle reste nette sur
  les rendus.
- L'utilisateur a déjà trouvé un texte de ce panneau « totalement illisible » (§ 36) ; ce gris passe 4,5:1 dans les
  deux thèmes.

**L'heure du coucher et « 24:00 » sous le curseur** (rapport § 43) : corrigé, sans changer l'aperçu 8.
- « 00:00 » et « 24:00 » cédaient déjà la place à une marque proche (lever, midi, coucher). Mais seule la position de
  la marque comptait, pas la largeur de son heure écrite : au texte ×1,3, « 19:15 » touchait « 24:00 ».
- Maintenant, c'est la boîte de l'heure de la marque qui compte, avec 8 dp d'écart. Le 30 septembre à 360 dp ×1,3,
  « 24:00 » disparaît et « 19:15 » reste seul, comme à ×1,0.
- Le § 43 disait l'inverse (« la marque du coucher cède la place ») : c'est « 24:00 » qui cède, comme l'aperçu 8.

CI : run 49569145570 (commit fab1a79, qui contient aussi 38ea3df, § 43), verte, contrôle sur émulateur compris. Ses
artefacts ont déjà été remplacés par le run d'une autre branche : la CI ne garde que le dernier APK de debug du dépôt.

Code prêt pour l'essai : P41.4.5, la date sans recouvrir les flèches et « › » libre (§ 43), « 24:00 » sous le curseur (§ 44) (fab1a79)

## 45. Réponses Soleil 17 à 22 codées : lecture de l'heure, « Maintenant » en icône, lettres, heure dorée (2026-12-15)

Réponses de l'utilisateur (9e page, 15/12/2026), relayées par la session maître : 17 a, 18 a, 19 a, 20 c « icone même
pour les grands écran », 21 b, 22 a.

**Codé, fidèle aux aperçus validés :**
- **Soleil 17 a et 18 a, faire défiler le temps** (aperçus 45 à 47, variante A ; spécification § 6.2) :
  - un disque ▶ de 44 dp, sur la couleur d'accent, dans la rangée du jour, entre « › » et « Maintenant » ; ‖ pendant
    la lecture ;
  - une minute de la journée par seconde ; la bulle et le curseur suivent à la minute, l'ombre à son pas de
    5 minutes ;
  - départ de l'heure du curseur, ou du lever si le soleil est couché ; arrêt au coucher, où le curseur reste ; ▶ y
    repart du lever ; un jour sans coucher va jusqu'à 23:59 ; une nuit polaire grise ▶ ;
  - pause : ‖, le curseur, la carte, un autre onglet, ✕. Le jour précédent ou suivant et « Maintenant » arrêtent
    aussi la lecture. Écran éteint ou application en arrière-plan : pause, sans reprise seule ;
  - panneau réduit : la lecture continue, la bande dit « Soleil · 12:24 » et garde un bouton ‖.
- **Soleil 19 a** : les lettres de l'application, SW, W, NW, dans l'azimut du soleil et la bande d'horizon de la fiche.
- **Soleil 20 c** : « Maintenant » devient un bouton rond à icône ↻ (lu « Maintenant » par TalkBack), sur tous les
  écrans.
- **Soleil 21 b** : le titre de la fiche reste sur une ligne ; rien à changer.
- **Soleil 22 a** : l'heure dorée cachée par le relief en gris foncé (`onSurfaceVariant` sans transparence ; 6,45:1 en
  clair, 8,15:1 en sombre).

**Comparaison avec les aperçus validés :**
- `img/code-17-lecture-411.jpg` : 411 dp ×1,0, en clair et en sombre. L'aperçu A et l'application en lecture, puis
  l'aperçu A réduit et l'application réduite.
- `img/code-18-lecture-360.jpg` : 360 dp ×1,3, en clair et en sombre, le 30 septembre. L'aperçu C (Soleil 20)
  validé, puis l'application arrêtée et en lecture.

**Écart à 360 dp ×1,3 seulement.**
- ▶ (aperçus 45 à 47) et le bouton rond (aperçus 48 et 49) n'avaient jamais été dessinés ensemble. Côte à côte, la
  boîte de la date ne fait plus que 120 dp ; sur l'émulateur, ≈ 4 dp de moins.
- « 30 septembre » demande 123,7 dp et se coupe en « 30 septembr » (`code-18`). « 15 décembre » (117 dp) tient de
  justesse, « 28 novembre » (116,6 dp) aussi.
- Ailleurs, la date tient avec de la marge : 171 dp à 411 dp, ×1,0 et ×1,3.
- Tests : `keepsTheDateClearOfItsArrows` vérifie à 360 dp ×1,0, et à ×1,3 pour décembre seulement ;
  `…At411` vérifie tout.

Aperçus rendus par le code, à 360 dp ×1,3, le 30 septembre : `img/52-rangee-360-clair.jpg` et
`img/53-rangee-360-sombre.jpg`. Le premier écran est l'état actuel, rogné.
- **A, recommandée : la rangée resserrée, sur tous les écrans.**
  - ▶ passe à 40 dp, comme les flèches et le bouton rond.
  - Les écarts entre les boutons passent de 8 à 6 dp : les zones de toucher se touchent sans se recouvrir.
  - La rangée s'écarte des bords de 8 dp au lieu de 12.
  - La date gagne 16 dp (136 dp dans le test, ≈ 132 sur l'émulateur) : « 30 septembre » tient.
  - À l'œil, presque rien ne change par rapport aux aperçus 45 à 49.
- **B : le mois abrégé, seulement quand il ne tient pas** (« 30 sept. »). C'était la recommandation de Soleil 20, que
  l'utilisateur n'a pas retenue pour « Maintenant ».
- **C : ▶ dans la bande du titre**, à côté de ⌄. La rangée du jour reste celle de l'aperçu C validé. Le titre et la
  ligne sous le titre perdent ≈ 48 dp.

Tests de la lecture : `ReliefToolTest.playsTheDayAMinuteEachSecond`. Il vérifie :
- la minute par seconde, et l'ombre qui ne change qu'au pas de 5 minutes ;
- la bande réduite qui continue, ‖ ;
- l'arrêt au coucher, puis le départ au lever ;
- le curseur, la carte, l'onglet et le jour qui mettent en pause.

Question pour l'utilisateur : Soleil 23. à 360 dp avec le texte ×1,3, « 30 septembre » ne tient plus à côté de ▶ et du bouton rond « Maintenant » : A resserrer la rangée sur tous les écrans, ▶ à 40 dp, écarts de 6 dp (recommandée), B le mois abrégé quand il ne tient pas, « 30 sept. », ou C ▶ dans la bande du titre ?

CI : run 49641746587 (commit 393729a), verte, contrôle sur émulateur compris.

Code prêt pour l'essai : P41.4.5, Soleil 17 à 22 (393729a) ; à 360 dp ×1,3, « 30 septembre » reste coupé en attendant la réponse Soleil 23

## 46. Manque de mémoire pendant la lecture ▶ : cause et correction (2026-12-16)

Essai 19 de la session maître : `OutOfMemoryError` dans `ShadowSweep.tile` (par `ReliefTiles.shadow` et `TileInterceptor.reliefTile`) sur plusieurs fils « OkHttp Dispatcher » pendant la lecture ; tas Java relevé toutes les 2 s : 26, 26, 26, 228, 94, 139, 161, 113, 38, 188, 152 Mo pour une limite de 192 Mo.

- **Cause** : chaque appel d'OkHttp (jusqu'à 64 à la fois) calculait sa propre ombre. Une ombre tient la grille de son balayage (plusieurs Mo quand le soleil est bas : portée jusqu'à 30 km) et les tuiles d'altitude décodées. La lecture demande un écran de tuiles à une nouvelle position du soleil toutes les 5 secondes, alors que les tuiles des pas d'avant se calculent encore : le nombre de calculs en cours, donc la mémoire, croissait sans borne avec la durée de la lecture. Une même tuile d'altitude pouvait aussi se calculer deux fois en parallèle.
- **Correction** (`ReliefTiles.shadow`) :
  - deux ombres au plus se calculent à la fois (`SHADOWS_AT_ONCE = 2`), les autres appels attendent leur tour ;
  - un appel annulé par MapLibre (tuile sortie de l'écran) ou dont la position du soleil n'est plus celle de la carte (`ReliefTiles.show`, tenu à jour par `ReliefViewModel.publish` ; aucune quand l'onglet Soleil n'est pas affiché) abandonne sans rien calculer. L'abandon est un échec d'appel et non « rien à dessiner », pour que MapLibre ne garde pas une tuile vide à cette adresse ;
  - après l'attente, le cache est relu : une ombre déjà calculée par un autre appel n'est pas refaite.
- **Rien de visible ne change** : ▶, une minute par seconde, ombre au pas de 5 minutes. Pas d'aperçu.
- **Mesures** (test `ReliefTilesTest.aPlaybackComputesFewShadowsAtOnce` : 10 pas de lecture, 16 tuiles par pas au zoom 13, soleil bas à 6°, 64 appels à la fois) :
  - avant la correction, la JVM de test (tas de 512 Mo) s'arrête sur `OutOfMemoryError: Java heap space` : le pic dépasse 512 Mo ;
  - après la correction : 2 calculs à la fois au plus ; pic du tas relevé entre 276 et 320 Mo avec 512 Mo de tas (déchets pas encore ramassés compris, le ramasse-miettes n'ayant pas à se presser) ; avec un tas limité à 192 Mo comme sur l'émulateur de l'essai, le test passe, pic relevé 187 Mo, sans manque de mémoire.
- Le test échoue avec l'ancien code (manque de mémoire) ; `aShadowOfATimeNoLongerShownIsGivenUp` vérifie l'abandon d'une tuile d'une heure qui n'est plus affichée.
- À vérifier à l'essai : le tas pendant 20 s de lecture sur l'émulateur (même relevé que l'essai 19).
- CI GitHub run 49698846557 (commit 9fd21b52) : verte, contrôle sur émulateur compris ; APK de debug : artefact `toolmap-debug-apk` (16956450889) de ce run, version 0.4.633.

Code prêt pour l'essai : P41.4.5, mémoire bornée pendant la lecture ▶ (9fd21b52)

## 47. Essai 19 : l'ombre pendant la lecture ▶, l'onglet « Ligne de vue » à 411 dp ×1,3 (2026-12-16)

1. **Ombre absente pendant la lecture** (0.4.1212 : de 08:15 à 08:45 aucune ombre, revenue ≈ 5 s après ‖ ; vers midi
   la carte se vide à 12:06, 12:15 et 12:20).
   - **9fd21b52 ne gardait pas l'ombre précédente affichée.** À chaque nouvelle heure, `ReliefLayers` retirait la
     couche de l'ombre et sa source, puis ajoutait celles de la nouvelle heure : la carte restait vide le temps du
     calcul. Pire, sur un appareil lent, 9fd21b52 abandonnait les tuiles d'une heure dépassée : si un écran prenait plus
     de 5 s, l'ombre pouvait ne plus revenir de toute la lecture.
   - **Correction** (`ShadowSwap`, `ReliefLayers`, `MapController`) : deux couches pour l'ombre. La nouvelle heure se
     charge dans la seconde, presque transparente (opacité 0,01 : MapLibre ne charge aucune tuile d'une couche
     d'opacité 0), juste au-dessus de l'ombre affichée. Quand la carte est au repos, toutes ses tuiles chargées, elle
     passe en pleine opacité et l'ancienne est retirée. Une heure plus récente arrivée pendant le chargement attend
     son tour, puis se charge à son tour : sur un appareil rapide, l'ombre change à chaque pas ; sur un appareil lent,
     elle saute des pas mais la carte n'est jamais vide. Deux ombres au plus sont demandées au serveur de tuiles.
   - `ReliefTiles.show` et l'abandon d'une heure dépassée sont retirés : ils auraient troué la couche en chargement.
     Restent deux calculs à la fois au plus (mémoire bornée, § 46) et l'arrêt d'un appel que MapLibre annule (tuile
     sortie de l'écran, couche retirée). **Pour la réunion dans la version d'essai** : le paramètre `followsMap`
     (commit 13f3515e) et le test `thePictureOfTheLayerIsNotGivenUpForTheTimeTheMapShows` n'ont plus d'objet ; aucune
     demande n'est plus abandonnée pour son heure.
   - Rien d'autre de visible ne change : l'ombre suit au pas de 5 minutes (Soleil 18 a), sans carte vide entre deux pas.
   - Tests : `ShadowSwapTest` (nouveau) : pendant une lecture lente (repos tous les 3 pas), une ombre est toujours
     dessinée et elle avance (0, 5, 15, 30, 45 min) ; pendant une lecture rapide, chaque pas ; deux couches au plus ;
     retour à l'heure affichée ; plus d'ombre. Ces règles n'existaient pas dans l'ancien code (la couche était retirée
     à chaque heure), le test ne peut donc pas tourner contre lui. À vérifier au run 20 sur l'émulateur.
   - Au passage : `ReliefTilesTest.aPlaybackComputesFewShadowsAtOnce` (§ 46) a échoué une fois en local par
     `ConcurrentModificationException` : le relevé des tuiles lues du test n'était pas sûr entre deux calculs
     simultanés. Corrigé (`ConcurrentHashMap`).
2. **« ✓ Ligne de vue » sur deux lignes à 411 dp ×1,3** (rangée de 48 à 53,3 dp, texte entier) : conforme. Au § 35,
   l'utilisateur a demandé qu'en texte agrandi ces libellés passent sur deux lignes plutôt que d'être coupés, et le § 41
   (rendu `img/code-15-segments-heures.png`) garde les trois segments à la même hauteur. Les aperçus validés en taille
   normale montrent une ligne, ce qui reste vrai à ×1,0. Sur une ligne à ×1,3, il faudrait environ 145 dp au segment
   (✓, écart, texte, marges) pour environ 126 dp disponibles : ce serait un autre aspect (segments inégaux ou texte plus
   petit). Rien changé.
- CI GitHub run 49728251517 (commit ea577c65) : verte, contrôle sur émulateur compris ; APK de debug : artefact `toolmap-debug-apk` (16968840858) de ce run, version 0.4.635.

Code prêt pour l'essai : P41.4.5, l'ombre gardée pendant la lecture ▶ jusqu'à la suivante (ea577c65)

## 48. Nouvelle méthode : code mené au bout ; Soleil 23 A, la rangée du jour resserrée (2026-12-16)

Demande de l'utilisateur du 2026-12-16, relayée par la session maître : plus de question avant une version, chaque
question ouverte prend la recommandation, une version de debug avec la liste de ce qui a changé.

- **Soleil 23 → A (choix par défaut)** : la rangée du jour de l'onglet Soleil est resserrée sur tous les écrans. ▶ passe
  de 44 à 40 dp, comme les flèches et le bouton rond ; 6 dp entre les boutons au lieu de 8 ; la rangée s'écarte des
  bords de 8 dp au lieu de 12. À 360 dp avec le texte ×1,3, « 30 septembre » tient en entier. Rendu à 360 dp ×1,3, le
  30 septembre, clair et sombre : `img/code-19-rangee-360.jpg`, conforme à l'aperçu 52 variante A.
- Test : `ReliefToolTest.keepsTheDateClearOfItsArrows` vérifie maintenant aussi septembre à 360 dp ×1,3. Avant la
  correction : « 1.3 mercredi 30 septembre cut: [mercredi, 30 septembr] » ; après : vert.
- **Plus aucune question ouverte** dans ce rapport : Soleil 1 à 22 ont reçu leur réponse, Soleil 23 prend A.
- **Ce qui reste hors de cette branche** (la règle « ne fusionne aucune autre branche » le laisse à la réunion de la
  version d'essai, que fait la session maître) :
  - P41.4.4 et P41.4.5 : le raccord de « Ombre du soleil » dans la pile des calques, le catalogue et le favori
    « Couverture » (§ 37). Les pièces sont prêtes ici (`ReliefTiles.nowQuery`, `missingAt`, l'adresse des tuiles) ;
  - P41.4.6 : la case « Altitudes (soleil, vue) » cochée aussi avec « Heure de demi-tour » (branche `p41-sortie`) ;
  - P41.5.4 : avec P41.12 (autre session).
- La version d'essai : l'APK de debug de la CI (artefact `toolmap-debug-apk`). Il n'est pas « debuggable » au sens du
  débogueur Android (ADR-120) ; un build `-Ptoolmap.debuggable=true` le serait, si l'utilisateur en a besoin.

### Pour l'utilisateur : ce qui a changé

Ouvrir l'outil : touchez un point de la carte, puis la ligne « Soleil et vue d'ici » de son menu.

- Un panneau « Soleil et vue » à trois onglets : Soleil, Vue, Ligne de vue.
- Le chevron ⌄ du panneau le réduit à sa bande de titre, sans le fermer ; touchez-le de nouveau pour le rouvrir.
- **Soleil** : la carte s'assombrit là où le relief cache le soleil, à la date et à l'heure choisies ; « Soleil de
  face » montre en orangé les pentes tournées vers lui.
- **Soleil** : la nuit, la carte se teinte de bleu sombre.
- **Soleil** : ‹ et › changent de jour ; le bouton rond ↻ revient à maintenant.
- **Soleil** : le bouton ▶ fait défiler la journée, une minute par seconde ; l'ombre suit toutes les 5 minutes, sans que
  la carte se vide entre deux pas ; ‖ l'arrête, et il s'arrête seul au coucher. Il reste visible dans le panneau
  réduit.
- **Soleil** : la barre de l'heure montre le lever, le midi solaire et le coucher ; faites glisser le rond pour choisir
  l'heure (pas de 5 minutes).
- **Soleil** : sous la barre, la hauteur et l'azimut du soleil, avec les lettres de direction de l'application (SSW,
  SW, W, NW…).
- **Soleil** : touchez la carte pour ouvrir la fiche « Soleil ici » (titre sur une ligne) : heures réelles de soleil
  direct derrière les crêtes, total de soleil, lever et coucher sans relief, midi solaire, heure dorée, heure bleue,
  nuit, et la bande de l'horizon avec ses directions. Une heure dorée cachée par le relief s'écrit en gris foncé avec
  « caché ».
- **Soleil** : une épingle rouge marque le point étudié.
- **Vue** : depuis le point, ce qui se voit à la ronde se colore sur la carte ; réglez la hauteur d'œil, « Voir » le sol
  ou une personne, et le rayon (5 km…). Le panneau dit d'où vient l'altitude de départ (waypoint, position ou relief) et
  la part visible.
- **Ligne de vue** : A est le point ouvert ; visez B avec la croix et « Viser B ici » ; « Échanger A et B ». Le panneau
  dit si B est visible depuis A ; sinon, le relief qui gêne est marqué sur la carte (trait sarcelle puis rouge pointillé
  après l'obstacle) et sur le profil d'altitude.
- **Ligne de vue**, la nuit : la carte d'alerte a un fond foncé teinté, lisible.
- Texte agrandi : les libellés trop longs passent sur deux lignes au lieu d'être coupés (« Ligne de vue », « Viser B
  ici », la date).
- La rangée du jour est un peu plus serrée : ▶ a la taille des flèches, et « 30 septembre » tient sur un petit écran
  avec un texte agrandi (choix par défaut).
- Téléchargement d'une zone : une ligne « Altitudes (soleil, vue) » à cocher, pour que l'outil marche hors ligne ; sans
  ces altitudes, le panneau le dit (« Altitudes manquantes ici : enregistrez la zone »).

CI GitHub run 49734563605 (commit 7b81899e) : verte, contrôle sur émulateur compris ; APK de debug : artefact `toolmap-debug-apk` (16971775232) de ce run, version 0.4.636.

Code prêt pour l'essai : P41.4.5, P41.5.3, toute la branche p41-relief, rangée du jour resserrée et ombre gardée pendant la lecture (7b81899e)

## État à l'arrêt (16/12/2026)

Arrêt demandé par l'utilisateur le 16/12/2026 (« Wrap up tout les sous session, nous allons passer à 1 seul session »),
relayé par la session maître. Aucun travail en cours : l'arbre de travail était propre à l'arrêt, rien n'est laissé hors
d'un commit.

**Fini et vérifié** (tests, `./gradlew check` vert, CI verte avec contrôle sur émulateur) :
- P41.4.1 à P41.4.3, P41.5.1 et P41.5.2 (✅ au plan) : soleil, journée du soleil, horizon, balayage de l'ombre et champ
  de vision dans `:core`, avec leurs équivalents Rust à parité au bit près (`EngineParityTest`), cache et tuiles dans
  `:data` (`ReliefTiles`, `TileInterceptor`).
- L'outil « Soleil et vue » (P41.4.5, P41.5.3) dans `:app` : onglets Soleil, Vue, Ligne de vue, fiche « Soleil ici »,
  bande réduite, lecture ▶ (Soleil 17 à 23 codés), conforme aux aperçus validés et aux essais 1 à 19 de la session
  maître. Liste pour l'utilisateur : § 48, « Pour l'utilisateur : ce qui a changé ».
- Mémoire bornée pendant la lecture (9fd21b52, § 46) et ombre gardée jusqu'à la suivante (ea577c65, § 47).

**Commencé, non fini** : rien de commencé dans le code. Au plan, P41.4.4, P41.4.5, P41.4.6 et P41.5.3 restent 🔄 pour les
raccords et essais ci-dessous ; P41.5.4 reste ⬜.

**Reste à faire** :
- Raccords laissés à la version d'essai (§ 37, tableau, points a à d) : ligne « Ombre du soleil » au catalogue
  (`builtin-sources.aqx`, groupe « Données ouvertes », `toolmap-computed:relief-shadow`) ; `StackToStyle` avec
  `ReliefTiles.nowQuery` ; `rememberSunFacts` avec `ReliefTiles.missingAt` ; le favori « Couverture » (P41.12.11). La
  version d'essai en a déjà réuni une partie (image du calque dans la liste des cartes, `PICTURE_HEADER`).
- P41.4.6 : la case « Altitudes (soleil, vue) » cochée aussi avec « Heure de demi-tour » (branche `p41-sortie`), et
  l'essai hors ligne sur l'émulateur.
- P41.5.4 : avec P41.12 (autre session).
- Essais à refaire sur l'émulateur puis le téléphone : lecture ▶ (une ombre à chaque pas, jamais de carte vide ;
  mémoire pendant une minute), rangée du jour resserrée (360 et 411 dp, ×1,0 et ×1,3, clair et sombre).

**Bloqué, et pourquoi** : les raccords ci-dessus demandent des pièces qui n'existent que sur d'autres branches (couches,
avalanche, version d'essai, `p41-sortie`, P41.12) ; le brief de cette session interdisait toute fusion. Rien d'autre.

**Dernier commit de code** : 7b81899e (version 0.4.636), CI run 49734563605 verte, contrôle sur émulateur compris ;
APK de debug : artefact `toolmap-debug-apk` 16971775232 de ce run (la CI ne garde que le dernier du dépôt, il peut avoir
disparu). Les commits suivants ne touchent que le rapport et le journal (`[skip ci]`).

**Pièges pour reprendre** :
- **`followsMap` de la version d'essai est obsolète** : ea577c65 a retiré `ReliefTiles.show` et l'abandon des tuiles
  d'une heure que la carte ne montre plus. Plus aucune demande n'est abandonnée pour son heure, donc le paramètre
  `followsMap` (commit 13f3515e de la version d'essai), le passage de `PICTURE_HEADER` à `shadow(…, followsMap = …)` et le
  test `ReliefInterceptorTest.thePictureOfTheLayerIsNotGivenUpForTheTimeTheMapShows` n'ont plus d'objet : à retirer en
  réunissant (le conflit sera dans `ReliefTiles.shadow` et `TileInterceptor.reliefTile`). Restent dans `shadow` : deux
  calculs à la fois au plus (`SHADOWS_AT_ONCE`) et l'arrêt d'un appel annulé (`isCancelled`).
- L'ombre de l'outil passe par `ShadowSwap` (deux couches, `tm-relief-shadow-layer` et `tm-relief-shadow-layer-b`) ; la
  nouvelle couche se charge à l'opacité 0,01 (MapLibre ne charge rien à 0) et ne prend la place de l'ancienne qu'au repos
  de la carte (`MapController`, `addOnDidBecomeIdleListener`). Un outil de test qui cherche « la » couche d'ombre doit
  accepter les deux noms.
- Les numéros de version de cette branche vont de 0.4.600 à 0.4.699 (dernier : 0.4.636), ADR-180 à ADR-189 (aucun
  utilisé).
- `.conception-privee` est gardé ; la branche reste privée, aucune release.
- Après `spotlessApply`, vérifier `CI=true ./gradlew help` : le journal et le code entrent dans l'empreinte de version.
- La rangée du jour est à 8 dp des bords alors que les segments au-dessus restent à 12 dp (`PANEL_INSET`) : c'est voulu
  (variante A).

Code prêt pour l'essai : P41.4.5, P41.5.3, toute la branche p41-relief, arrêtée le 16/12/2026 (7b81899e)
