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
| Champ de vision au zoom 13, Rust (JVM) | 4,4 (5,8) ms à 2,5 km, 21,5 (26) ms à 5 km, 82 (119) ms à 10 km |
| Champ de vision avec les bandes | 98,5 à 99,7 % des points identiques ; 395 échantillons par rayon au lieu de 752 à 10 km |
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
| P41.5.1 | `:core` : `Viewshed` (résultat polaire, dégagement en mètres, réfraction lumière ou radio) et `LineOfSight` ; noyau Rust `viewshedRays` et parité. | Sur un plan, l'horizon visible est à `√(2Rh / (1 − k))` à 1 % près ; un mur cache ce qu'il doit ; A voit B si et seulement si B voit A à hauteurs égales ; bandes ≥ 98 % identiques au zoom 13 partout ; parité au bit près. |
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

Conception prête, en attente des choix
