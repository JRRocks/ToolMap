# Rapport de la session de conception `p41-relief` (P41.4 N3, P41.5 N6)

Session cloud du 2026-12-08, branche `claude/wizardly-curie-wtp8y9`, partie de `conception/groupes-hierarchiques`
(marqueur `.conception-privee` gardé). Consigne : `docs/BRIEF-p41-relief.md`.

Livré :

| Fichier | Contenu |
|---|---|
| `docs/specs/relief-soleil-vue.md` | La spécification : soleil, altitudes par bandes, horizon et soleil derrière les crêtes, ombre en calque, champ de vision, ligne de vue, moteur natif, hors ligne, mesures, interfaces pour P41.6 et P41.12. |
| `docs/previews/p41-relief/index.html`, `img/` | 14 aperçus (PNG de 412 px CSS à l'échelle 2, et leur HTML) : 4 écrans d'aujourd'hui (rendus de l'application), 10 proposés. |
| `docs/previews/p41-relief/questions.md` | 7 questions numérotées, réponse recommandée en premier, image à regarder. |
| `docs/previews/p41-relief/carte/`, `rendus/` | Fonds des aperçus calculés (`make_previews.py`) et rendus Robolectric des écrans actuels. |
| `tools/relief/` | Le prototype (Python, Rust, Java) et son mode d'emploi, hors du build. |

Aucun fichier de l'application, du journal, du plan, des décisions ni `version.properties` n'a été touché.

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
| Altitudes d'une zone hors ligne (zooms 9 à 13, marges jusqu'à 60 km) | 12 Mo (5 km), 14 Mo (10 km), 23 Mo (20 km), 49 Mo (40 km) |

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
  plein soleil et en mode nuit ; les aperçus ont un fond simulé.
- **Sur le terrain** : l'heure réelle d'arrivée du soleil derrière une crête comparée au calcul (erreurs du SRTM dans
  les falaises, arbres) ; un point visible annoncé et vraiment vu.
- **Hors ligne** : le comportement avec des altitudes en partie téléchargées (prévu en § 9 de la spécification, pas
  essayé).
- Les écrans proposés sont des reconstitutions HTML, pas des rendus Compose (aucun code d'application dans une
  session de conception).
- Les heures sont à l'heure d'hiver de la France (UTC+1) ; un point d'un autre fuseau n'a pas été essayé.

## 6. Découpage proposé en tâches

À ouvrir dans `docs/PLAN.md` par le Master après les choix ; chaque tâche passe par un aperçu validé si elle touche
l'écran (les aperçus de cette session, une fois choisis, en tiennent lieu).

| ID | Tâche | Critères d'acceptation |
|---|---|---|
| P41.4.1 | `:core` `fr.toolmap.core.sun` : `Sun.position`, `Sun.refractionDeg`, `SunDay` (NOAA de la Library, itéré), tests. | Contre une table de référence SPA gardée en test (6 lieux, 2026–2030) : hauteur ≤ 0,02°, azimut ≤ 0,1° ; lever, coucher, crépuscules ≤ 10 s aux latitudes moyennes ; jour et nuit polaires rendent `null` et `polar` juste ; `./gradlew :core:test` vert. |
| P41.4.2 | `:core` `fr.toolmap.core.relief` : `ReliefSampler`, bandes de distance, courbure et réfraction, `Horizon`, `TerrainSun` ; `:data` : cache de tuiles décodées partagé avec le masque d'altitude. | Sur relief synthétique : un mur de hauteur et distance connues donne l'angle attendu à 0,01° ; la chute à 10 km vaut 6,8 m (k = 0,13) ; un horizon incomplet le dit ; soleil direct d'un point au relief connu à 5 s près ; aucune tuile lue deux fois (cache). |
| P41.4.3 | Ombre : `ShadowSweep` en Kotlin (référence), noyau Rust `reliefShadow`, parité, mesure sur l'émulateur. | `EngineParityTest` au bit près sur grilles et soleils tirés au hasard ; ≥ 99,5 % de pixels identiques au lancer de rayons de référence ; temps par tuile mesuré sur l'émulateur (Kotlin et Rust) et consigné ; le noyau qui refuse retombe sur Kotlin et le signale. |
| P41.4.4 | `:data` : calque `relief-shadow` servi par `TileInterceptor` (soleil dans l'adresse), calcul par tuile d'altitude, découpe aux zooms 14 à 17, altitudes manquantes. | Tuile identique à la référence pour une position du soleil ; hors ligne, aucune requête réseau ; altitudes absentes : tuile non dessinée et `Problems.expected` ; tests d'adresse et de découpe. |
| P41.4.5 | `:app` : l'outil « Soleil et vue » (onglets), onglet Soleil (date, curseur, légende), calque d'ombre, fiche du point, entrée dans les menus (questions 1, 2, 3). | Rendus Robolectric conformes aux aperçus validés ; capture de l'émulateur à côté de l'aperçu ; ombre recalculée au lâcher du curseur ; `docs/specs/ui-index.md` à jour. |
| P41.4.6 | Hors ligne : la ligne « Altitudes (soleil, vue) » d'« Enregistrer une zone » (question 7), après son aperçu. | Taille annoncée à 20 % près de la taille téléchargée ; l'outil marche hors ligne sur la zone enregistrée et dit « Altitudes manquantes » ailleurs. |
| P41.5.1 | `:core` : `Viewshed` (résultat polaire, dégagement en mètres, réfraction lumière ou radio) et `LineOfSight`, le sol lu au mètre sur les 100 premiers mètres ; noyau Rust `viewshedRays` et parité. | Sur un plan, l'horizon visible est à `√(2Rh / (1 − k))` à 1 % près ; un mur cache ce qu'il doit, dans toutes les directions ; A voit B si et seulement si B voit A à hauteurs égales ; bandes ≥ 98 % identiques au zoom 13 partout ; pour des points P tirés au hasard autour d'un sommet, d'un fond de vallée et d'une pente, le champ de vision en P et `LineOfSight(A, P)` donnent le même verdict, sauf à quelques mètres de la limite (comme `tools/relief/test_view.py`) ; parité au bit près. |
| P41.5.2 | `:data` : calque `relief-view`, du résultat polaire aux tuiles sans trigonométrie. | Tuile conforme au résultat polaire ; parité ; cache par observateur et réglages. |
| P41.5.3 | `:app` : onglets Vue et Ligne de vue (questions 4, 5), profil d'altitude existant avec la ligne de vue. | Rendus conformes aux aperçus validés, capture de l'émulateur ; verdict et dégagement justes sur un cas de test. |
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
5. **L'heure de la nuit des alertes est la fin du crépuscule civil** (`SunDay.civilDusk`), pas le soleil derrière les
   crêtes (question 6, à confirmer avec la session `p41-sortie`).

## 8. Domaines réseau

Aucun domaine ne m'a été fermé. Joints sans difficulté : `s3.amazonaws.com` (tuiles Terrarium), `github.com` et
`raw.githubusercontent.com`, `pypi.org` (numpy, pillow, pvlib), `fonts.googleapis.com`. Une gêne : Robolectric n'a pas
réussi à télécharger lui-même `android-all-instrumented` (erreur d'entrée-sortie de son `MavenArtifactFetcher`) ; je
l'ai placé dans `~/.m2` depuis `maven-central.storage-download.googleapis.com`, puis les rendus ont marché.

## 9. Pour les autres sessions

- **`p41-sortie` (P41.6)** : l'heure de la nuit est `SunDay.civilDusk` (recommandé), `sunset` ou
  `TerrainSun.lastDirectSun` (spécification § 11.1, question 6). P41.4.1 suffit, sans altitudes.
- **`p41-couches` (P41.12, mode antennes)** : `Viewshed.compute` avec hauteur de mât, cible à 1,5 m, réfraction radio,
  dégagement en mètres et union des antennes (spécification § 11.2, tâche P41.5.4). Le modèle radio reste à eux.
- **`p41-pente-zone` (P41.1, pente et orientation)** : la carte des pentes lit les mêmes altitudes. `ReliefSampler`, le
  cache de tuiles décodées et le principe du calque calculé peuvent être communs ; la variante B de l'ombre (pentes
  face au soleil) recoupe leur carte d'orientation : à accorder pour ne pas avoir deux couleurs pour la même idée.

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

## 11. Pourquoi les aperçus 11 et 14 semblaient se contredire (essai de la session maître, 2026-12-08)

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
le relief à 30 m arrondit et abaisse aussi les sommets pointus. La spécification le dit dans ses limites (§ 12) :
pour voir une pente, placer le point au bord de cette pente. Les choix proposés ne changent pas.

**Les deux autres corrections** : le menu d'un point montrait 45.83200, 6.86500 (le sommet du mont Blanc) avec
« 282 m · relief », valeur du test de rendu. Il montre maintenant « 4771 m · relief », l'altitude que le relief
(tuiles Terrarium au zoom 13, comme l'application) donne à ces coordonnées : rendu 01 refait en changeant cette seule
valeur dans `CenterQuickMenuRenderTest` le temps du rendu (changement non gardé), puis 02 et 03 ; les légendes disent
que ce sont des valeurs d'exemple. Dans 02 et 03, l'icône d'altitude est celle de l'application (`ic_wp_peak`, le
triangle de 01) au lieu de deux sommets pleins.

2026-12-08, après l'essai de la session maître : champ de vision et ligne de vue lus au mètre sur les 100 premiers
mètres (le champ de vision manquait le haut arrondi du sommet), test `tools/relief/test_view.py` ajouté (orientation,
tuiles, même verdict sur des points tirés au hasard), aperçus 11, 12 et 14 refaits (17 % visible au lieu de 19 % ; B,
71 m et 1 825 m inchangés) et explication au § 11 ; menu d'un point à 4771 m (altitude du relief au sommet du mont
Blanc) au lieu de 282 m, rendu 01 refait, icône d'altitude de l'application dans 02 et 03, valeurs d'exemple dites
dans les légendes ; légendes 9 et 11 raccourcies (elles étaient coupées) ; spécification (§ 7.1, 7.2, 10, 12) et
bancs Rust et JVM mis à jour.

Conception prête, en attente des choix
