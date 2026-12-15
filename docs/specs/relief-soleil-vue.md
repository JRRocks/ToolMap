# Soleil, ombre du relief et ce qu'on voit d'ici (P41.4, P41.5)

> **Statut : conception prête, choix reçus** (session cloud `p41-relief`, 2026-12-08, 2026-12-09 et 2026-12-12) : toutes
> les questions sont tranchées, les dernières, 10 et 11 (la ligne « Altitudes (soleil, vue) » d'« Enregistrer une
> zone », § 9), sur la 4e page de choix (réponses transmises le 2026-12-12) ; la conception est arrêtée, en attente du
> feu vert de la session maître pour le code ; aperçus de la réponse 9 b (18, 21 et 25), refaits sur OpenStreetMap avec
> l'état actuel (16 et 23), validés par l'utilisateur (3e page de choix, réponse transmise le 2026-12-12 : « a, oui,
> c’est bon », § 6.2). Les choix de l'utilisateur du 2026-12-08, du 2026-12-09 et des 3e et 4e pages
> (`docs/previews/p41-relief/questions.md`, réponses écrites mot pour mot sous chaque question et dans « Vos réponses »)
> sont la conception décrite ici : ligne « Soleil et vue d'ici » du menu d'un point (1 b), ombre et pentes au soleil en
> orange (2 b), bande d'horizon (3 a, confirmée le 2026-12-09 : « a, garder la bande d’horizon »), visible coloré (4 a),
> une personne visée (5 a), dernier soleil derrière les crêtes pour l'alerte de demi-tour (6 c), ligne « Altitudes
> (soleil, vue) » d'« Enregistrer une zone » (7 a, 2026-12-09) à côté d'« Altitudes (pour IGN Pentes) », chacune sa case
> (10 a), cochée aussi quand « Heure de demi-tour » est allumée (réponse 17 a de `p41-sortie`), et résumé de « Cartes »
> repliée qui nomme les altitudes (11 a, § 9), altitude connue du point (8 a), et l'ombre, l'orange et le visible
> par-dessus les couches de pentes (9 b, 2026-12-09 : « b, tout au-dessus », § 6.2). Avec les réponses 17 a et 21 a de
> `p41-couches` : l'ombre de maintenant dans le favori « Couverture », et une ligne « Ombre du soleil » au catalogue,
> dans le groupe « Données ouvertes » (§ 13). Leurs couleurs et leurs libellés pour la pastille « Légende » commune :
> § 13. Code (session de code `p41-relief`, 2026-12-13) : P41.4.1 à P41.4.6 et P41.5.1 à P41.5.3 sur la branche `claude/loving-wright-hqyz7u`, ce qui reste dans le rapport (§ 25 à 27). Le prototype qui a servi aux mesures est dans `tools/relief/` (Python, Rust
> et Java, hors du build). Propositions N3 et N6 de `docs/plan-propositions-2026-12.md` § 3.3.

## 1. Ce que l'utilisateur obtient

Un seul outil, **« Soleil et vue »**, ouvert sur un point de la carte, avec trois onglets (aperçus 7 à 14) :

| Onglet | Ce qu'il montre | Réglages |
|---|---|---|
| **Soleil** | À la date et à l'heure choisies, la carte s'assombrit là où le relief cache le soleil, et les pentes au soleil se teintent d'orange, d'autant plus fort qu'il les frappe de face (aperçu 8, question 2 b). Toucher la carte ouvre la **fiche du point** : l'heure où le soleil arrive et repart derrière les crêtes, le lever et le coucher sans relief, le midi solaire, l'heure dorée, l'heure bleue, la nuit, et la **bande d'horizon** : le relief et la course du soleil, en trait plein quand il éclaire le point, en pointillé quand une crête le cache (aperçu 9, question 3 a). | Date (jour précédent, suivant, « Maintenant ») et heure (curseur sur la journée, marques du lever, du midi et du coucher au point de l'outil). |
| **Vue** | Depuis le point et une hauteur d'œil, tout ce qui est visible à la ronde, coloré en sarcelle (aperçu 11, question 4 a). Depuis un waypoint ou sa position, l'œil part de leur altitude quand elle dépasse celle du relief (sommets, § 7.1, question 8 a). | Hauteur d'œil (1,7 m par défaut), ce qu'on cherche à voir (une personne de 1,7 m au départ, question 5 a, ou le sol), rayon (2, 5, 10 ou 20 km). |
| **Ligne de vue** | Entre le point A et un point B visé avec la croix : se voient-ils ? Profil d'altitude avec la ligne de vue, l'obstacle et ce qui manque, en mètres (aperçu 14). | B (« Viser B ici »), « Échanger A et B ». |

**Ce qui ouvre l'outil** (question 1 b) : une ligne « Soleil et vue d'ici », avec une flèche, dans le menu d'un point
(le menu rapide du point central, G12 de `docs/specs/ui-index.md`), sous « Mesurer depuis ici » (aperçu 3). Elle ouvre
l'outil sur ce point, dans l'onglet Soleil, la fiche du point ouverte (aperçu 9) ; les onglets Vue et Ligne de vue
partent du même point. Ce point est le point central de la carte, sauf dans deux cas :

- un waypoint sous le point central (là où un appui l'ouvrirait) : l'outil part du waypoint, avec son nom, sa position
  et son altitude (aperçus 11 et 14) ;
- la carte qui suit la position : l'outil part de la position, avec son altitude moins son incertitude (§ 7.1).

**Les heures du panneau sont celles de ce point**, le point de l'outil : les marques du curseur (lever, midi solaire et
coucher sans relief) et la fiche ouverte avec l'outil. Elles ne suivent pas la carte quand on la déplace ; toucher la
carte dans l'onglet Soleil ouvre la fiche du point touché, avec ses heures à lui. Au point central des captures de la
question 9 (45,97860 N, 6,95670 E ; § 6.2), le 8 décembre : lever 08:01, midi 12:24, coucher 16:47 (16:46:57 ; 16:48 au
centre de Chamonix, aperçus 7 à 10).

Rien d'autre n'entre dans les menus : ni icône, ni tuile du menu principal, ni réglage.

Limites, dites dans l'aide de l'outil : relief au pas d'environ 30 m (§ 4.2), **sans arbres ni bâtiments** (un point
« au soleil » ou « visible » en forêt peut ne pas l'être), heures affichées dans le fuseau du téléphone.

**Nombres à l'écran** : écrits comme dans le reste de l'application, par ses fonctions (`Formats`, `TrackFormat`) :
altitudes sans espace des milliers (`fmt.elevation` : « 2525 m »), distances en mètres sous 1 km puis avec deux
décimales sous 10 km et une au-delà (`fmt.distance` : « 850 m », « 3,29 km », « 12,4 km », comme l'outil Mesure),
rayons ronds (`fmt.size` : « 5 km »), azimut du soleil en degrés entiers ou dans l'unité choisie dans les réglages
(`fmt.bearing` : « 153° »), hauteur du soleil au degré (« 17° »), durées `TrackFormat.duration` (« 3 h 57 »), heures
« 17:22 », virgule décimale (« 1,7 m »). La prose de cette spécification garde l'espace des milliers ; les textes
d'écran cités entre guillemets suivent l'application.

**Habillage de la carte** : les boîtes d'informations (position, échelle, GPS ; elles sont sur les captures de
l'application réelle de `docs/previews/p41-captures/`, branche `conception/groupes-hierarchiques`) restent affichées
quand l'outil est ouvert, comme avec l'outil Mesure. Les aperçus de la carte 6 à 15 ne les montrent pas, pour laisser
voir le relief.

## 2. Une brique, trois calculs

| Couche | Contenu proposé | Pourquoi là |
|---|---|---|
| `:core` `fr.toolmap.core.sun` | `Sun.position`, `SunDay`, réfraction : soleil à toute heure, événements du jour (§ 3). | Maths pures, testées sur la JVM. |
| `:core` `fr.toolmap.core.relief` | `ReliefSampler` (altitudes à plusieurs zooms), `Horizon`, `TerrainSun`, `ShadowSweep`, `Viewshed`, `LineOfSight`, et leurs versions `…Reference` en Kotlin (§ 4 à 7). | Une seule brique pour l'ombre, l'horizon, la vue, la ligne de vue et, plus tard, les antennes (P41.12). |
| `:engine` (Rust) | Les boucles par cellule : le balayage de l'ombre et les rayons du champ de vision (§ 8). | ADR-119 : le calcul par pixel des tuiles dessinées par l'application va dans le moteur natif. |
| `:data` | Lecture des tuiles Terrarium décodées (cache partagé), tuiles d'ombre et de vue servies par `TileInterceptor`, altitudes de la zone hors ligne (§ 6.3, § 9). | Même chemin que les cartes selon l'altitude (ADR-068). |
| `:app` | L'outil « Soleil et vue » (panneau à onglets), la fiche du soleil, les calques de la carte, la ligne du menu d'un point. | Écrans des aperçus retenus (3, 8, 9, 11, 14). |

Toutes les distances au sol sont en mètres sur la sphère de rayon moyen `R = 6 371 008,8 m`, les positions en pixels
Web Mercator du zoom lu (comme `TerrariumTile` et `ElevationMask`).

## 3. Le soleil (`fr.toolmap.core.sun`)

### 3.1 Reprise de la brique `astro-soleil-lune` de la Library

La Library (https://github.com/JRRocks/Library, `moteurs/astro-soleil-lune`) a un `SolarCalculator` : l'algorithme
de la NOAA (déclinaison, équation du temps) qui donne le lever, le coucher et le midi solaire d'un jour, hors ligne.
Il calcule l'angle horaire avec la déclinaison prise **à midi** ; mesuré contre l'algorithme SPA du NREL (`pvlib`),
l'écart est de ± 32 à 35 s à Chamonix et à Paris, et monte à 9 min (560 s) à Tromsø près des jours polaires (ses
propres tests tolèrent 4 à 6 min). Il ne donne ni la hauteur ni l'azimut du soleil à une heure quelconque.

On **reprend ses formules** (mêmes constantes NOAA, même découpage : siècle julien, longitude moyenne, anomalie,
équation du centre, obliquité, déclinaison, équation du temps) et on les **étend** :

1. **Position à tout instant** (`Sun.position(epochMs, lat, lon)`) : angle horaire à partir du temps solaire vrai
   (`minutes UTC + équation du temps + 4 × longitude`), puis hauteur `90° − acos(sin φ sin δ + cos φ cos δ cos H)` et
   azimut depuis le nord, dans le sens horaire, `atan2(sin H, cos H sin φ − tan δ cos φ) + 180°`.
2. **Réfraction atmosphérique** de la NOAA (formule par morceaux, nulle au-dessus de 85°) : la hauteur affichée et
   celle qu'on compare au relief sont apparentes.
3. **Événements du jour par itération** : l'instant où le centre du soleil est à la hauteur `h0` se calcule avec la
   déclinaison à l'instant estimé, quatre passes. Mesuré : ± 3 à 4 s du SPA aux latitudes moyennes (Chamonix, Paris,
   Quito, Ushuaia), midi solaire ± 3 s ; près des jours polaires (Tromsø, Longyearbyen) l'écart peut atteindre
   16 min (990 s), le soleil rasant alors l'horizon.
4. **Hauteurs de référence** : lever et coucher `h0 = −0,833°` (bord supérieur, réfraction standard), crépuscule civil
   −6°, nautique −12°, astronomique −18°, heure bleue entre −6° et −4°, heure dorée entre −4° et +6° (définition des
   applications de photographie). Ces seuils portent sur la **hauteur géométrique du centre du soleil**, sans
   réfraction, comme les crépuscules de la NOAA ; seuls le lever et le coucher comptent la réfraction, déjà dans
   −0,833° (34′ de réfraction standard et 16′ de demi-diamètre). Les aperçus calculent ainsi. Avec la réfraction,
   l'heure dorée du 21 juin 2027 au centre de Chamonix finirait le matin à 06:27 et commencerait le soir à 20:41, au
   lieu de 06:28 et 20:40 : une minute.
5. **Jour et nuit polaires** : un événement qui n'a pas lieu vaut `null`, et `SunDay.polar` dit si le soleil reste
   au-dessus (jour polaire) ou au-dessous (nuit polaire) de `h0`.

Retour pour la Library (rapport) : l'itération corrige l'écart de 30 s à 9 min de `SolarCalculator`, et la position à
toute heure lui manque ; la brique gagnerait à recevoir `Sun.position` et `SunDay` une fois écrits en Kotlin.

### 3.2 Interface proposée

```kotlin
data class SunPosition(val elevationDeg: Double, val azimuthDeg: Double) // elevation: apparent (refraction included)

object Sun {
    fun position(epochMs: Long, lat: Double, lon: Double): SunPosition
    fun refractionDeg(geometricElevationDeg: Double): Double
}

/** The sun events of one local day; null when the event does not happen that day (polar day or night). */
class SunDay(
    val noon: Long, val noonElevationDeg: Double,
    val sunrise: Long?, val sunset: Long?,                    // -0.833°
    val civilDawn: Long?, val civilDusk: Long?,               // -6°
    val nauticalDawn: Long?, val nauticalDusk: Long?,         // -12°
    val astronomicalDawn: Long?, val astronomicalDusk: Long?, // -18°
    val blueHourEnd: Long?, val blueHourStart: Long?,         // -4° (blue hour: -6° to -4°)
    val goldenHourEnd: Long?, val goldenHourStart: Long?,     // +6° (golden hour: -4° to +6°)
    val polar: Polar,                                         // NONE, DAY, NIGHT
) {
    companion object {
        /** [dayStartMs]: local midnight of the day in the phone's time zone. */
        fun of(dayStartMs: Long, lat: Double, lon: Double): SunDay
    }
}
```

Les instants sont des millisecondes depuis 1970 (UTC), comme ailleurs dans `:core` ; l'interface les affiche dans le
fuseau du téléphone (`HH:mm`), **arrondis à la minute la plus proche** (16:46:57 s'affiche 16:47), comme les aperçus.

### 3.3 Exemple calculé (repris par les aperçus)

Chamonix, centre (1 041 m), mardi 8 décembre 2026, heures d'hiver (UTC+1) :

| Événement | Heure |
|---|---|
| Nuit noire jusqu'à · dès (crépuscule astronomique) | 06:13 · 18:36 |
| Crépuscule nautique | 06:49 · 17:59 |
| Crépuscule civil (début et fin de l'heure bleue) | 07:27 · 17:22 |
| Heure bleue (−6° à −4°) | 07:27–07:40 · 17:09–17:22 |
| Lever · coucher sans relief | 08:01 · 16:48 |
| Heure dorée (−4° à +6°) | 07:40–08:51 · 15:58–17:09 |
| Midi solaire | 12:24, soleil à 21,4° |
| **Soleil direct au centre, derrière les crêtes** (§ 5) | **12:09 → 16:06** (3 h 57 au lieu de 8 h 47) |

## 4. Les altitudes du relief

### 4.1 Source, zooms et bandes de distance

Les tuiles Terrarium déjà utilisées par les cartes selon l'altitude (P20) et le complément d'altitude des traces :
source `terrarium` (`s3.amazonaws.com/elevation-tiles-prod`), lue par `SourceElevationTiles` à travers l'intercepteur
(tuiles enregistrées d'abord, mode hors ligne, User-Agent), décodée par `TerrariumTile`. Le zoom 13 est le plus fin
(`DemWindow.MAX_DEM_ZOOM`), un pixel de 13,3 m à 46° N.

Un relief lointain n'a pas besoin du zoom 13. Toutes les recherches (horizon, ombre, vue) lisent par **bandes de
distance**, un échantillon par pixel du zoom de la bande :

| Distance | Zoom lu | Pixel à 46° N |
|---|---|---|
| jusqu'à 2,5 km (3 km pour l'ombre) | 13 | 13 m |
| jusqu'à 6 km | 12 | 27 m |
| jusqu'à 12 km | 11 | 53 m |
| jusqu'à 25 km (30 km pour l'ombre) | 10 | 106 m |
| jusqu'à 60 km (horizon seulement) | 9 | 213 m |

Mesuré (§ 10) : ces bandes changent moins de 0,1 % des pixels d'ombre et 0,3 à 1,5 % des points du champ de vision par
rapport au zoom 13 partout, pour bien moins d'altitudes à lire : 721 par rayon jusqu'à 60 km au lieu de 4 500 au
zoom 13, 395 au lieu de 752 jusqu'à 10 km.

L'interpolation est bilinéaire entre les centres de pixels, comme `ElevationCompleter` et `TerrainElevation`. Une
tuile absente donne une altitude inconnue (`NaN`) : le calcul continue sans elle et **le dit** (§ 9).

`ReliefSampler` (`:core`) est l'interface de lecture ; `:data` la fournit avec un cache de tuiles décodées (256 × 256
`Float`, 256 Kio chacune). Le cache du masque d'altitude (`BitmapElevationMasker`, 64 tuiles) et celui-ci peuvent n'en
faire qu'un (question d'implémentation, pas d'interface).

### 4.2 Précision des altitudes

Les tuiles Terrarium (Mapzen, outil `joerd`) mêlent plusieurs sources
(https://github.com/tilezen/joerd/blob/master/docs/data-sources.md) : en France, en Suisse et en Italie, aux zooms 10
à 15 c'est **SRTM à 30 m** (« qualité nominale 90 m »), EU-DEM à 30 m seulement au zoom 9 ; l'Autriche a 10 m, la
Norvège 10 m, le Royaume-Uni 2 m. Le pixel de 13 m du zoom 13 interpole donc des données de 30 m. Dans les pentes
raides, les erreurs du SRTM atteignent plusieurs dizaines de mètres près des falaises.

Effet mesuré sur les heures de soleil (§ 10) : 10 m d'erreur sur tout le relief déplacent l'arrivée et le départ du
soleil de 20 s à 1 min ; une erreur de 30 m sur une crête à 2 km fait environ 0,9°, soit 3 à 6 min, davantage quand le
soleil longe une crête. **Les heures se donnent à la minute, mais on les annonce « à quelques minutes près ».**

### 4.3 Courbure de la Terre et réfraction terrestre

Un point à la distance `d` paraît plus bas de `d² / (2R) × (1 − k)` : 6,8 m à 10 km, 61 m à 30 km, 245 m à 60 km.
`k` est le coefficient de réfraction terrestre : **0,13** pour la lumière (valeur courante des géomètres), **0,25** pour
les ondes radio (« 4/3 de la Terre », pour P41.12).

## 5. L'horizon d'un point et le soleil derrière les crêtes

**Horizon** (`Horizon.of(relief, lat, lon, eyeM = 1.7, maxDistanceM = 60 km, stepDeg = 0.5)`) : 720 rayons (un par
demi-degré) ; sur chaque rayon, les distances des bandes du § 4.1 (721 échantillons jusqu'à 60 km) ; pour chacun,
la pente apparente `(z − chute(d) − (sol + œil)) / d` ; l'horizon est l'angle de la plus forte. On garde aussi la
distance et l'altitude du point qui fait l'horizon (au sud de Chamonix, une crête à 8,1 km et 4 002 m). Une
altitude manquante ne relève jamais l'horizon (§ 9) : un rayon où il en manque une est marqué **incomplet**, et son
horizon ne peut être que trop bas, jamais trop haut.

Portée mesurée (§ 10) : 5 km ne suffisent pas (les heures changent), à partir de 15 km plus rien ne bouge à Chamonix ;
60 km par défaut couvrent les grands massifs vus de loin. Un pas de 0,5° donne les mêmes heures qu'un pas de 0,25°.

**Soleil direct** (`TerrainSun.directSun(horizon, lat, lon, fromMs, toMs)`) : le point est au soleil quand le **bord
supérieur** du soleil (centre + 0,266°) est au-dessus de l'horizon dans sa direction. On échantillonne la journée
chaque minute, puis on affine chaque passage par dichotomie à 5 s. Le résultat est une **liste d'intervalles** : le
soleil peut réapparaître dans une brèche. `TerrainSun.firstDirectSun` et `lastDirectSun` en donnent le premier et le
dernier instant. `lastDirectSun` dit aussi si l'horizon était complet dans les directions où passe le soleil entre cet
instant et son coucher : s'il ne l'est pas, le vrai dernier soleil peut être plus tôt, jamais plus tard (§ 11.1).

Coût : ≈ 520 000 altitudes lues et comparées, 28 à 36 ms en Python vectorisé sur le conteneur, quelques millisecondes
attendues en Kotlin ou en Rust ; la course du soleil (1 440 positions) est négligeable. La fiche reste juste quand on
change de jour : l'horizon ne dépend pas de la date, seule la course du soleil est recalculée.

**Bande d'horizon de la fiche** (question 3 a, confirmée le 2026-12-09 ; aperçu 9) : l'horizon du point déroulé de l'est
à l'ouest en passant par le sud, en gris, sous un ciel clair ; la course du soleil du jour par-dessus, en trait plein
orange quand il éclaire le point, en pointillé quand une crête le cache (chaque portion, au soleil ou cachée, d'un seul
tracé, pour que le pointillé coure le long de la course au lieu de repartir à chaque pas de calcul), une marque toutes
les deux heures (blanche cachée, orange au soleil) ; une ligne de hauteur tous les 10° ; sous la bande, les directions
de 45° en 45° (NE, E, SE, S, SW, W, NW : les lettres de l'application, Soleil 19 a, 2026-12-15) qui y tombent à plus de 4° des bords. Elle couvre au moins de 95° à 265° et
s'élargit à la course du jour, du lever au coucher plus 10° de chaque côté (44° à 316° le 21 juin au centre de Chamonix,
de E à O sous la bande) : la largeur à l'écran reste la même, les degrés s'y serrent en été. Le haut suit le relief et
le soleil : au moins 30°, et 4° au-dessus du plus haut de l'horizon dans la bande comme de la hauteur du soleil à midi
(33° le 8 décembre au centre de Chamonix ; 72° le 21 juin, où le soleil monte à 67,5° et où le relief n'occupe plus que
le bas de la bande). L'heure s'écrit près de sa marque, à la première place (au-dessus, au-dessous, puis à côté et en
biais) où **aucun pixel de la course ni d'une marque ne touche le texte** : 3,5 dp du trait plein, 2,5 dp du pointillé,
4,5 dp du centre d'une marque, à l'écart des autres heures et des graduations, dans la bande ; une graduation de hauteur
qui serait coupée par le bord n'est pas écrite. Le dôme (3 b, non retenu) la suivait aussi. L'aperçu 9 montre le
8 décembre, l'aperçu 15 le 21 juin (soleil direct de 07:37 à 18:48, 11 h 11 ; lever au NE à 05:42, coucher au NO à
21:27 ; les deux heures dorées cachées par le relief) ; un écart du rendu codé repasse par un aperçu. Ce que le relief y
apporte : les vraies heures de soleil du point, et la crête qui le cache (au centre de Chamonix le 8 décembre, soleil
direct de 12:09 à 16:06, 3 h 57 sur 8 h 47 de jour ; `docs/previews/p41-relief/rapport.md` § 14).

## 6. L'ombre sur la carte

### 6.1 Calcul : un balayage dans la direction du soleil

Lancer un rayon depuis chaque pixel vers le soleil coûte cher (des dizaines de millions d'altitudes lues pour une
tuile, § 10). Le prototype fait **un seul balayage** :

1. On pose une grille tournée : l'axe `u` va vers le soleil, l'axe `v` en travers ; pas d'une cellule. Elle couvre la
   tuile et, du côté du soleil, la distance au-delà de laquelle aucun relief ne peut plus faire d'ombre :
   `min(30 km, (altitude la plus haute − altitude la plus basse de la tuile) / tan(hauteur du soleil))`.
2. Chaque cellule reçoit l'altitude (bilinéaire, bandes du § 4.1 comptées depuis la tuile), moins la chute due à la
   courbure **comptée depuis le centre de la tuile** (erreur inférieure à `s × |p − o| / R`, quelques centimètres).
3. On parcourt les rangées depuis le côté du soleil avec un « plafond d'ombre » par colonne :
   `profondeur = plafond − z ; plafond = max(plafond, z) − pas × tan(hauteur)`. Une profondeur positive est l'ombre, en
   mètres sous le rayon qui rase le dernier obstacle ; elle couvre aussi les pentes tournées à l'opposé du soleil.
4. On revient aux pixels de la tuile par interpolation bilinéaire de la profondeur.

Mesuré (§ 10) : le balayage donne la même ombre que le lancer de rayons sur 99,6 à 100 % des pixels, 11 à 96 fois
plus vite, et les bandes de distance n'y changent presque rien (99,94 à 100 %).

### 6.2 Affichage

- Les tuiles du soleil (ombre et pentes au soleil) sont **un calque** posé au-dessus des cartes, couches de pentes
  comprises (question 9 b, ci-dessous), et sous les traces ; pas une recette d'une carte. Elles sont servies par
  `TileInterceptor` comme les tuiles calculées de P20 et P26 (adresse
  `https://tiles.toolmap.local/relief-shadow/{z}/{x}/{y}?sun=<azimut>,<hauteur>`, en dixièmes de degré) et jamais
  enregistrées. Au catalogue, le calque a sa ligne, « Ombre du soleil » (§ 13).
- L'ombre et l'éclairement des pentes se calculent par **tuile d'altitude** (zoom ≤ 13) et se gardent en mémoire pour
  la position du soleil ; les tuiles de la carte aux zooms 14 à 17 en sont découpées (interpolées), sans nouveau
  calcul.
- Couleurs (question 2 b, aperçu 8) :
  - l'**ombre** en bleu-gris `#23395B`, à 46 % d'opacité dès 6 m de profondeur, moins en deçà (46 % × profondeur /
    6 m) ;
  - les **pentes au soleil** en orange `#F5B041`, d'autant plus fort que le soleil les frappe de face : opacité
    `0,34 × (cos i − 0,30) / 0,60`, bornée entre 0 et 0,34, puis multipliée par `1 − ombre` (l'orange s'efface où
    l'ombre commence). `cos i` est le cosinus de l'angle entre la direction du soleil et la perpendiculaire au
    terrain : pas d'orange quand le soleil rase la pente (à plus de 72° de la perpendiculaire), le plus fort quand il
    arrive à moins de 26° d'elle. La perpendiculaire vient de la pente et de l'orientation de chaque pixel, lues par
    différences centrées sur la grille des altitudes (en mètres), comme l'ombrage du fond de l'aperçu
    (`tools/relief/make_previews.py`) ;
  - légende du panneau : « Ombre du relief » et « Soleil de face » (couleurs de leurs carrés, et légende commune du
    favori « Couverture » : § 13).
- **Sur une couche de pentes : tout au-dessus** (question 9 b, réponse de l'utilisateur du 2026-12-09 : « b, tout
  au-dessus »). L'ombre, l'orange et le visible (§ 7.1) se posent sur toutes les cartes, couches de pentes comprises :
  IGN Pentes du favori « Rando Hiver » (jaune, orange, rouge et violet de 30° à plus de 45°, à 30 % d'opacité dans le
  favori), les niveaux de risque proposés par `p41-pente-zone` (§ 11.3). L'outil n'a donc pas à reconnaître une couche
  de pentes : le calque du soleil et celui du champ de vision vont au-dessus de toutes les cartes, sous les traces, et
  le panneau n'a ni note ni « Masquer ».
  - **Ce que cela fait aux couleurs des pentes** (mesures, § 10) : à 100 %, plus aucune pente à l'ombre ou dans le
    visible ne ressemble à sa légende (à l'ombre, un jaune devient olive, un orange brun ; dans le visible, les pentes
    virent au vert et au gris), même si deux plages voisines restent distinctes entre elles ; au soleil de face, 18 % du
    rouge (40–45°) se lit comme l'orange (35–40°) : la pente paraît moins raide qu'elle n'est. À 30 %, le réglage du
    favori, deux plages voisines se rapprochent (à l'ombre, 35–40° et 40–45° sont à 9,9 l'une de l'autre au lieu de
    14,1).
  - **Risque, à 30 % : l'orange imite le voile d'une pente.** Sur la carte que la couche ne colore pas, l'orange du
    soleil de face (opacité jusqu'à 0,34) donne une teinte proche du voile à 30 % de l'orange 35–40° : sous l'orange,
    19,0 % de ces points (à plus de 3 pixels de tout point que la couche colore) sont des points dont le voile le plus
    proche est celui de 35–40°, à moins de 12 (0,2 % sans l'outil), et pour 2,2 %, ce voile est plus près que la carte
    (aucun sans l'outil). **Une pente de 35 à 40° peut se lire là où la couche n'en montre pas.** Le risque vient de
    l'orange lui-même : les trois variantes l'avaient. Pour le lever, on masque la couche dans « Cartes et calques »,
    comme aujourd'hui ; une parade dans l'outil (par exemple, pas d'orange sur une couche de pentes peu opaque)
    repasserait par un aperçu.
  - **Non retenu** (réponse du 2026-12-09) : a, les couches de pentes au-dessus de l'ombre, de l'orange et du visible
    par l'ordre des calques, avec dans le panneau la note « IGN Pentes reste au-dessus de l'ombre et du soleil de
    face. » et « Masquer » ; c, comme a, et l'ombre ou le visible hachurés par-dessus les couches de pentes (traits de
    1,2 dp tous les 6 dp, à 80 %), avec sa note à elle, sans « Masquer » ; un masque (aucune ombre sous les couleurs des
    pentes), qui découpait l'ombre en dentelle à 30 %.
  - **Images** : les aperçus 16, 18, 21, 23 et 25 de la question 9 (l'état actuel et b) sont posés sur des captures de
    l'application sur OpenStreetMap, faites le 2026-12-09 par la session maître : `osm-z14-ign-pentes-100.jpg`,
    `osm-z14-ign-pentes-30.jpg` et `osm-z14-sans-ign-pentes.jpg` de `docs/previews/p41-captures/` (branche
    `conception/groupes-hierarchiques`), « Rando Hiver » au zoom 14,4, au-dessus du Tour, OpenStreetMap à la place du
    SCAN 25 ; IGN Pentes à 100 %, à 30 % et masquée ; boîtes, boutons et repères au même pixel que sur les captures du
    2026-12-08. Celles-ci (`rando-hiver-z14-*.jpg`) montraient le SCAN 25 de l'IGN sous la couche : elles sont sorties
    du dépôt, avec les aperçus 16 à 25 qui en venaient (règle 11 de `docs/plan-propositions-2026-12.md` § 2 ;
    l'historique les garde). Les variantes a et c, non retenues, ne sont pas refaites (17, 19, 20, 22 et 24). Les
    mesures du § 10 sont refaites sur les nouvelles captures. **Validés** (3e page de choix, réponse de l'utilisateur
    transmise par la session maître le 2026-12-12 : « Soleil et vue, suite (N3, N6) — 9 b. aperçus de la réponse 9 b :
    a, oui, c’est bon ») : les aperçus de b, 18 et 25 (onglet Soleil) et 21 (onglet Vue), sont la référence du code
    (P41.4.5 pour 18 et 25, P41.5.3 pour 21) ; un écart repasserait par un aperçu.
- Le curseur d'heure se déplace par pas de 5 minutes ; l'ombre se recalcule **au lâcher** du curseur (pendant le
  glissement, l'ombre précédente reste, comme l'anti-clignotement `BandSwap` de P20). Le soleil bouge de 1,25° en
  azimut par pas de 5 minutes : deux positions voisines ne partagent pas leurs tuiles.
- Sous l'horizon (nuit), la carte entière est grisée avec « Soleil couché » dans le panneau ; aucun calcul.
- **Faire défiler le temps** (Soleil 17 a et 18 a, 2026-12-15 ; aperçus 45 à 47, rapport § 40) : un bouton ▶
  (disque de 44 dp sur la couleur d'accent) dans la rangée du jour, entre « › » et le bouton rond « Maintenant »
  (icône ↻, Soleil 20 c, sur tous les écrans). L'heure avance d'une minute de la journée par seconde ; la bulle et le
  curseur suivent à la minute, l'ombre à son pas de 5 minutes (une fois toutes les 5 s).
  - Départ : l'heure du curseur, ou le lever si le soleil est couché à cette heure. Arrêt au coucher, le curseur y
    reste ; ▶ repart du lever. Un jour sans coucher va jusqu'à 23:59 ; une nuit polaire laisse ▶ grisé.
  - Pause (‖, ou l'un de ces gestes) : toucher le curseur, toucher la carte, un autre onglet, ✕. Le jour précédent ou
    suivant et « Maintenant » arrêtent aussi la lecture et reprennent leur heure. Écran éteint ou application en
    arrière-plan : pause, sans reprise seule.
  - Panneau réduit à sa bande : la lecture continue ; la bande dit « Soleil · 12:24 » et garde un bouton ‖.
- Les lettres des directions (azimut du soleil, bande d'horizon) sont celles de l'application : SW, W, NW (Soleil 19 a).

### 6.3 Coût

Rust, conteneur Xeon 2,1 GHz, un cœur, tuile de 256 × 256 au zoom 13, contexte au zoom 13 jusqu'à 30 km (le cas le
plus cher) : **2,6 à 8,1 ms par tuile** ; même code sur la JVM (HotSpot) : 2,1 à 8,3 ms. Un écran de téléphone montre
de 12 à 20 tuiles : 50 à 160 ms sur ce processeur, sans doute 1,5 à 3 fois plus sur un téléphone moyen, d'où le calcul
au lâcher du curseur. Avec les bandes de distance, la partie lointaine se lit à des zooms plus grossiers, donc sur
moins de cellules (gain estimé, pas encore mesuré). L'orange ajoute par pixel deux différences, une racine et un
produit avec la direction du soleil : peu de chose à côté du balayage (non mesuré à part). **À mesurer sur
l'émulateur**, ombre et orange ensemble, avant de fixer le pas du curseur (tâche P41.4.3).

## 7. Ce qu'on voit d'ici

### 7.1 Champ de vision

`Viewshed.compute(relief, lat, lon, knownAltitudeM, observerHeightM, targetHeightM, radiusM, refraction)` :

- **Altitude de l'œil** : `max(relief au point, altitude connue) + hauteur d'œil`. L'altitude connue est celle du
  waypoint d'où part la vue (`ele`, saisie dans sa fiche ou venue d'un GPX) ou, depuis « ma position », celle du
  téléphone sur place (`AltitudeStatus.altitude` : GPS au-dessus du niveau de la mer, ou baromètre) **moins son
  incertitude** (`uncertaintyMeters` ; sans incertitude connue, elle n'est pas prise) : l'altitude la plus basse que
  permet la mesure, pour ne jamais voir plus loin que du vrai point (10 m trop basse, elle garde la moitié du gain,
  § 10). Un point touché sur la carte n'en a pas (`null`). Raison : le relief à 30 m abaisse et arrondit les sommets
  (le Brévent : 2 466 m au point du sommet, 2 474 m au plus haut du relief, 2 525 m en vrai) ; l'œil posé sur ce dôme,
  1,7 m au-dessus, ne voit plus les pentes ni la vallée en contrebas, qu'on voit du vrai sommet. Avec l'altitude
  connue, il retrouve la vue : depuis le Brévent, 52,9 % du disque de 5 km au lieu de 15,4 %, et Chamonix vu (§ 10,
  question 8 a). Une altitude connue plus basse que le relief (une saisie fausse, un GPS imprécis) n'est pas prise :
  l'œil ne s'enterre jamais. Le panneau dit d'où vient l'altitude (« altitude du waypoint », « de la position »,
  « du relief ») et donne aussi celle du relief.
- Rayons depuis l'observateur, en nombre assez grand pour ne laisser aucun trou d'un pixel au bord de chaque bande
  (≈ 1 500 à 1 800 rayons jusqu'à 60 km) ; mêmes échantillons par bandes que l'horizon, et en plus **un échantillon
  par mètre sur les 100 premiers mètres**. Près de l'observateur, quelques décimètres de sol décident de ce qu'on voit
  à des kilomètres (depuis le haut du relief au Brévent, 2 474 m : 0,4 m de sol à 16 m de l'œil cachent 92 m à
  3,6 km) ; un échantillon par pixel (13 m) manquait le haut d'un sommet arrondi et se trompait jusqu'à 140 m à 5 km
  (§ 10).
- Règles du voisinage de l'œil **mesurées et non retenues** (§ 10) : lire le sol aux nœuds de la grille, sans
  interpolation ; ignorer le sol à moins d'une maille (13 m), comme beaucoup d'outils SIG ; ignorer, sur les 30 à
  100 premiers mètres, le sol plus bas que l'œil. Les deux premières ne changent rien au dôme (ou l'aggravent) ; la
  troisième montre Chamonix depuis le haut du relief au Brévent quand elle va jusqu'à 100 m (la moitié de la ville
  à 60 m), mais rend visibles des lieux cachés ailleurs (depuis une crête au-dessus d'Innsbruck, la vieille ville
  passe de 0 à 95 ou 100 %).
- Le long d'un rayon, la pente maximale des obstacles `max (z − chute − h0) / d` ; un point cible est visible si
  `(z + hauteur visée − chute − h0) / d` l'atteint. On garde le **dégagement en mètres**,
  `(pente cible − pente max) × d` (positif : visible, avec cette marge ; négatif : il manque autant).
- Le résultat polaire (`PolarViewshed` : rayons × distances, dégagements) se découpe en tuiles de calque, comme
  l'ombre (`/relief-view/{z}/{x}/{y}?from=…`). Le rayon d'un pixel se trouve **sans trigonométrie** (rayons vers les
  cellules du bord d'un carré : une division et un arrondi), ce qui garde la parité au bit près (§ 8).
- Réglages : hauteur d'œil 1,7 m ; ce qu'on cherche à voir, « une personne » (1,7 m) au départ (question 5 a), ou
  « le sol » ; rayon 2, 5, 10 ou 20 km, 5 km au départ. Mesuré : 4,4 ms (2,5 km), 21,5 ms (5 km), 82 ms (10 km) en
  Rust au zoom 13 seul ; le premier hectomètre au mètre ajoute 100 échantillons par rayon, 2 à 20 ms (§ 10) ; avec
  les bandes, 486 échantillons par rayon au lieu de 844 à 10 km.
- Affichage (question 4 a, aperçu 11 ; la proposition N6 dit « colorer tout ce qui est visible ») : le visible en
  sarcelle `#14918C` à 40 %, le caché laissé tel quel ; le cercle du rayon en tirets, l'observateur marqué d'un œil ;
  dans le panneau, la légende « Visible depuis ce point » et la part visible en pour cent. Sur une couche de pentes, la
  sarcelle se pose par-dessus, comme l'ombre (question 9 b, § 6.2) ; couleurs de la légende : § 13.

### 7.2 Ligne de vue

`LineOfSight.between(relief, a, aKnownM, aHeightM, b, bKnownM, bHeightM, refraction)` : A et B sont posés comme l'œil
du § 7.1, à `max(relief, altitude connue) + hauteur` (B visé par la croix n'a pas d'altitude connue ; un waypoint
choisi comme B en a une). La droite de A à B est échantillonnée tous les mètres sur les 100 premiers mètres (comme le
champ de vision, § 7.1), puis tous les 5 m, au zoom le plus fin disponible ; le terrain y est relevé du
**renflement** de la Terre `d (L − d) / (2R) × (1 − k)` ; dégagement le long du trajet, point le plus gênant,
verdict. Le champ de vision en B et la ligne de vue de A à B sont la même inégalité, avec la même altitude de l'œil :
ils donnent le même verdict, sauf à quelques mètres de la limite où leurs échantillons diffèrent (§ 10).

L'écran réutilise le graphique du profil d'altitude existant (`ElevationProfile`) avec, en plus, la ligne de vue en
tirets, l'obstacle en rouge, A et B. Verdict en une phrase : « B n'est pas visible depuis A : un relief à 3,29 km
(1824 m) dépasse la ligne de vue de 67 m » ou « A et B se voient, avec 12 m de marge ». B se vise avec la croix du
centre de la carte, comme « Ajouter ici » de l'outil Mesure ; ce qui est visé est une personne (1,7 m) par défaut.
Sous le profil, l'altitude de A et sa source (« 2525 m, altitude du waypoint »).

## 8. Moteur natif et référence Kotlin (ADR-119)

- **Dans le moteur** (`:engine`, Rust), deux noyaux : `reliefShadow` (remplissage de la grille tournée, balayage,
  retour aux pixels, et l'éclairement des pentes pour l'orange, § 6.2) et `viewshedRays` (rayons, dégagements). Le
  découpage en tuiles du résultat polaire du champ de vision aussi, s'il est mesuré lent.
- **Hors du moteur** (Kotlin seul) : le soleil, l'horizon d'un point (720 rayons, quelques millisecondes), la ligne de
  vue (quelques milliers d'échantillons), le choix des bandes.
- **Parité au bit près** (`EngineParityTest`) : aucune fonction trigonométrique dans les noyaux ; Kotlin calcule une
  fois `sin`, `cos` et `tan` de la direction du soleil (et, pour l'orange, les trois composantes de cette direction),
  la constante de courbure `(1 − k) / (2R) × pas²`, et les passe.
  Restent `+ − × /`, `floor`, comparaisons et `sqrt` (exacts au bit près en IEEE 754 des deux côtés), en `f64`, sans
  contraction en `fma`, dans le même ordre ; sorties en `f32`. `NaN` (altitude inconnue) traité explicitement : il ne
  fait jamais d'ombre et n'arrête jamais un rayon.
- **Repli** : un noyau qui refuse (`null`, comme `keptIndices`) retombe sur la référence Kotlin et le signale
  (`Problems`, ADR-116).
- **Gain attendu, honnêtement** : sur ce calcul en virgule flottante sans vectorisation, le JIT de la JVM du conteneur
  va aussi vite que Rust (§ 10). Sur ART (Android) le JIT et la compilation anticipée sont en général plus lents que
  HotSpot ; **le gain réel se mesure sur l'émulateur** (`tools/perf/E-engine.sh`, à étendre) avant de câbler le
  noyau. Si le gain mesuré est faible, on garde la règle de l'ADR-119 (même chemin que les autres calculs par pixel)
  ou on la nuance par un nouvel ADR : décision proposée dans le rapport.

## 9. Hors ligne et données manquantes

- **En ligne**, les tuiles d'altitude se lisent au besoin à travers l'intercepteur (tuiles enregistrées d'abord).
- **Hors ligne**, il faut les altitudes autour de la zone, pas seulement sur elle : ombre et vue regardent jusqu'à 30 et
  60 km. Pour une zone de 10 × 10 km : zoom 13 sur la zone + 3 km, zoom 12 + 6 km, zoom 11 + 12 km, zoom 10 + 30 km,
  zoom 9 + 60 km, soit environ 110 tuiles et **15 Mo** (12 Mo pour 5 km, 24 Mo pour 20 km, 51 Mo pour 40 km ;
  `measure_multires.py`, au poids moyen des tuiles de montagne mesurées à chaque zoom, de 124 à 149 Kio, en Mo de 10^6
  octets comme l'application). Ces tailles sont celles d'une zone mal placée dans la grille des tuiles (une tuile de
  plus par côté : 109 tuiles pour 10 × 10 km) : selon sa place, une zone de 10 × 10 km en demande 68 à 109 (médiane 87),
  soit 8,6 à 13,8 Mo à 124 Kio la tuile, sur 400 zones des Alpes tirées au hasard
  (`tools/relief/zone_tiles.py --draw`) ; celle de la session `p41-sortie` en demande 90, soit 11,4 Mo
  (`zone_tiles.py`).
- Le panneau « Enregistrer une zone » a déjà une ligne « Altitudes (pour …) » quand une carte selon l'altitude en a
  besoin (P20) : ici « Altitudes (pour IGN Pentes (montagne)) », écrite « Altitudes (pour IGN Pentes) » dans la suite.
  **Retenu** (question 7, restée sans réponse le 2026-12-08, reposée, puis réponse de l'utilisateur du 2026-12-09 :
  « Soleil et vue (N3, N6) — 7. les altitudes hors ligne : a, ligne Altitudes dans Enregistrer une zone ») : les
  altitudes de l'outil passent par une ligne « Altitudes » de ce panneau, cochée quand l'outil « Soleil et vue » a
  servi, et aussi quand « Heure de demi-tour » est allumée (réponse 17 a de la session `p41-sortie`, transmise le
  2026-12-12 : « Demi-tour 17. altitudes du demi-tour, hors réseau : a, cochée avec l’heure de demi-tour ») ; elle reste
  décochable. Sa forme (réponses de la 4e page de choix, transmises le 2026-12-12) : une ligne de plus, « Altitudes
  (soleil, vue) », à côté d'« Altitudes (pour IGN Pentes) », chacune sa case (question 10 a : « Soleil 10. les deux
  lignes « Altitudes » : a, deux lignes, chacune sa case », point suivant), et le résumé de « Cartes » repliée qui nomme
  les altitudes (question 11 a : « Soleil 11. les altitudes, « Cartes » repliée : a, le résumé nomme les altitudes »,
  plus bas). Aperçus validés : 28 et 30, et 32 quand la place manque ; les images 07d et 07e de la session `p41-sortie`
  reprennent leurs chiffres. Avec la réponse c de la question 6, cette ligne sert aussi à l'alerte de demi-tour hors
  réseau (§ 11.1). **Ce que la réponse retire** : la variante b (pas de ligne en plus, et hors ligne des outils réduits
  aux altitudes déjà enregistrées par les cartes selon l'altitude).
- **Même source que « Altitudes (pour IGN Pentes) »** (remarque de la session maître du 2026-12-09, après le
  contre-essai de la session `p41-sortie`, qui dessine la ligne pour sa question 17, images 07d et 07e) : « Altitudes
  (soleil, vue) » et « Altitudes (pour IGN Pentes) » lisent la même source `terrarium`. Sur la zone de la sortie (10 ×
  10 km, IGN Pentes (montagne) au-dessus de 1500 m et OpenTopoMap), « Altitudes (pour IGN Pentes) » demande 36 tuiles
  (zooms 1 à 13 sur la zone), l'outil 90 (zooms 9 à 13 sur la zone et ses marges), et 28 sont les mêmes (la zone aux
  zooms 9 à 13) : 98 tuiles différentes (`tools/relief/zone_tiles.py`, la règle de `TilePlanner.count`). Une tuile ne se
  télécharge et ne se compte qu'une fois : le total de 07d (635 tuiles, 22,3 Mo) en compte 28 deux fois. **Sans la ligne
  de l'outil**, avec P41.4.6 (124 Kio la tuile d'altitude) : 545 tuiles et 14,8 Mo (10,9 Mo aujourd'hui, à 20 Ko la
  tuile d'altitude : 07c et 07e). **Retenu (question 10 a)** : une ligne de plus, qui compte ce qu'elle ajoute aux
  lignes cochées au-dessus d'elle : ici 62 tuiles et 7,9 Mo (pas 90 et 11,4), ou 90 tuiles et 11,4 Mo quand « Altitudes
  (pour IGN Pentes) » est décochée ; total 607 tuiles et 22,6 Mo (image 28). Chaque usage garde sa case. **Non retenu**
  (10 b) : « Altitudes (pour IGN Pentes) » élargie aux besoins de l'outil, « Altitudes (pour IGN Pentes (montagne),
  soleil, vue) » sur deux lignes, 98 tuiles, 12,4 Mo, même total, une seule case pour les deux usages (image 29). Le
  total monte de 22,3 à 22,6 Mo quand les tuiles baissent de 635 à 607 : les 36 tuiles d'« Altitudes (pour IGN Pentes) »
  comptent 124 Kio au lieu de 20 Ko (+3,85 Mo), et les 28 tuiles comptées deux fois sortent (−3,56 Mo ;
  `zone_tiles.py`). Pour le code (P41.4.6) : une source d'altitude a une étendue par zoom (la zone, ou la zone et ses
  marges), quand `ZoneRequest` n'a qu'une forme pour toutes les sources, et une ligne d'« Enregistrer une zone » n'est
  plus repérée par sa source (`AreaRow`, `setAreaChecked`, `rowFigures` : deux lignes `terrarium`).
- **Le poids d'une tuile d'altitude** : 124 Kio, la plus petite des tuiles de montagne mesurées (124 à 149 Kio, point
  « Hors ligne » ci-dessus), tant que moins de 20 tuiles de la source sont enregistrées pour en faire la moyenne
  (`ZoneEstimator`, `MIN_SAMPLE`) ; au-delà, la moyenne, comme pour une carte. Aujourd'hui l'estimation compte alors 20
  Ko, le poids d'une tuile de carte (`TilePlanner.DEFAULT_TILE_BYTES`) : « Altitudes (pour IGN Pentes) » annonce 720 Ko
  pour environ 4,6 Mo (images 07c et 27). Corrigé avec la tâche P41.4.6 ; les images 28 à 32 comptent ainsi.
- **Comment l'utilisateur voit la ligne** (seconde remarque) : « Cartes » est repliée à l'ouverture du panneau, et son
  résumé ne nomme que les cartes (« IGN Pentes (montagne), OpenTopoMap · 2 sur 2 », image 26) : les altitudes ne sont
  que dans le total. Dépliée, la liste a 216 dp de haut, trois lignes (image 27) : une 4e se voit en faisant défiler.
  **Retenu (question 11 a)** : le résumé nomme les altitudes, avec le poids de celles à télécharger, dès qu'une ligne
  d'altitudes cochée en a : « IGN Pentes (montagne), OpenTopoMap · 2 sur 2 · altitudes 12,4 Mo » (image 30). La mention
  passe à la ligne d'un bloc, et quand la place manque, ce sont les noms des cartes qui se coupent, par la fin, jamais
  « 2 sur 2 » ni la mention (image 32, quatre cartes : seul le dernier nom est coupé, « … IGN Phot… · 4 sur 4 ·
  altitudes 12,4 Mo »). **À coder avec P41.4.6** : aujourd'hui le résumé tient en deux lignes et se coupe à la fin
  (`SaveAreaPanel.kt`, `maxLines = 2`, points de suspension), ce qui couperait la mention ; il faut mesurer le texte et
  raccourcir d'abord les noms. Elle vaut aussi quand « Altitudes (pour IGN Pentes) » est la seule ligne d'altitudes.
  **Non retenu** (11 b) : le résumé d'aujourd'hui (image 31). La liste dépliée ne change pas (216 dp, défilement) : la
  ligne de l'outil, la 4e, se voit en faisant défiler (image 28).
- **Pour un point seul** (l'horizon de la fiche, le point d'arrivée de l'alerte de demi-tour) : zoom 13 jusqu'à 3 km,
  puis les mêmes bandes jusqu'à 60 km, soit environ 60 tuiles et **8 Mo** au plus, à 124 Kio la tuile (32 à 59 tuiles
  selon la place du point, médiane 45, sur 400 points tirés de même : 7,5 Mo au plus à 124 Kio, 9,0 Mo à 149 Kio).
- **Altitudes manquantes** : rien n'est inventé. L'horizon s'arrête à la dernière bande lue et la fiche le dit (« relief
  pris en compte jusqu'à 12 km : altitudes manquantes au-delà ») ; une tuile d'ombre ou de vue dont les altitudes
  proches manquent n'est pas dessinée (la carte reste nette à cet endroit) et le panneau affiche « Altitudes
  manquantes ici : enregistrez la zone ». Côté journal : `Problems.expected("relief.dem.missing", …)`, jamais de ticket.

## 10. Mesures du prototype

Conteneur cloud (Xeon 2,1 GHz, un cœur), relief réel de la vallée de Chamonix (tuiles Terrarium), 2026-12-08.
Commandes et scripts : `tools/relief/README.md`.

**Soleil contre le SPA du NREL** (`validate_sun.py`, 2026 à 2030, une position toutes les 97 min) :

| Lieu | Hauteur, écart max | Azimut, écart max | Lever, coucher (itération) |
|---|---|---|---|
| Chamonix, Paris, Quito, Ushuaia | 0,008 à 0,017° | 0,011 à 0,084° | ± 3 à 4 s (Ushuaia : 136 s, jour de test décalé) |
| Tromsø, Longyearbyen | 0,008 à 0,017° | jusqu'à 0,084° | jusqu'à 990 s près des jours polaires |
| Méthode de la Library (`validate_library.py`) | — | — | ± 32 à 35 s (Chamonix, Paris), 560 s (Tromsø) |

**Ombre, balayage contre lancer de rayons** (`bench/`, Rust, tuile 256 × 256 au zoom 13, contexte au zoom 13) :

| Soleil (azimut, hauteur) | Balayage | Lancer de rayons | Pixels identiques |
|---|---|---|---|
| 139,7°, 10,9° | 8,1 ms | 90 ms | 100 % |
| 159,5°, 18,8° | 5,8 ms | 189 ms | 99,97 % |
| 188,8°, 20,9° | 4,5 ms | 375 ms | 99,90 % |
| 216,4°, 12,9° | 7,7 ms | 657 ms | 99,57 % |
| 180°, 5° | 6,7 ms | 104 ms | 100 % |
| 180°, 40° | 2,6 ms | 250 ms | 99,82 % |

JVM (HotSpot, `jbench/Bench.java`, après chauffe) : balayage 2,1 à 8,3 ms, première exécution jusqu'à 21 ms.
Python (numpy) : balayage 29 à 77 ms, lancer de rayons 2 à 3,6 s.

**Bandes de distance pour l'ombre** (`measure_multires.py`, référence : zoom 13 jusqu'à 10 km environ, puis 12, 11, 10) :
zoom 13 jusqu'à 3 km puis zoom 10 : 99,36 à 100 % ; puis zoom 11 : 99,83 à 100 % ; **bandes proposées (13, 12, 11,
10) : 99,94 à 100 %**.

**Champ de vision** : Rust au zoom 13 seul, depuis le centre de la vallée : 4,4 ms (2,5 km), 21,5 ms (5 km), 82 ms
(10 km), JVM 5,8 / 26 / 119 ms. Bandes contre zoom 13 partout : 99,6 à 99,7 % des points identiques depuis la vallée,
98,5 à 98,8 % depuis un sommet (2 474 m), pour 395 échantillons par rayon au lieu de 752 à 10 km. Le premier
hectomètre au mètre (§ 7.1) ajoute 100 échantillons par rayon ; mesuré dans une même passe, avec et sans : Rust
4,4 → 6,6 ms (2,5 km), 20 → 23 à 27 ms (5 km), 84 → 104 à 110 ms (10 km) ; JVM 9 → 11, 33 → 39, 108 → 130 ms
(machine partagée, mesures à ± 20 % près).

**Champ de vision contre ligne de vue** (`test_view.py`, 1 500 points tirés au hasard à moins de 5 km, depuis le
haut du relief au Brévent, le centre de Chamonix et une pente) : avec les réglages des aperçus, même verdict sur 98,7 à
99,3 % des points ; les autres sont à la limite pour les deux calculs (moins de 6 m), parce qu'au-delà de 2,5 km le champ
de vision lit le zoom 12 et qu'un pixel prend le rayon le plus proche. Avec le zoom 13 partout, deux échantillons par
pixel et 5 760 rayons : 99,8 % et moins de 1 m. Avant la correction (le champ de vision lisait le sol dès 6,6 m puis
tous les 13 m, la ligne de vue tous les 5 m), depuis le sommet : 26 désaccords, jusqu'à 140 m. Le même test vérifie
l'orientation (un mur dans six directions sur un relief de synthèse, défini en latitude et longitude) et la lecture
des tuiles (sommets connus : mont Blanc 4 790 m pour 4 806 m, aiguille Verte 4 085 m pour 4 122 m, Brévent 2 474 m
pour 2 525 m, aiguille du Midi 3 719 m pour 3 842 m : le relief à 30 m abaisse les sommets pointus).

**Sommet arrondi : d'où part la vue** (`test_view.py` partie 4, `near_field.py`, `bench/`). Le relief à 30 m abaisse
les sommets (ci-dessus) et les arrondit : un œil posé 1,7 m au-dessus de ce dôme voit moins que du vrai sommet. Depuis
le haut du relief au Brévent (2 474 m ; le vrai sommet est à 2 525 m), disque de 5 km ; « Chamonix » : les points à
moins de 700 m du centre et sous 1 100 m ; ligne de vue sur 1 500 points tirés au hasard (réglages des aperçus) :

| Règle près de l'œil | Visible | Chamonix vu | Centre de Chamonix | Même verdict que la ligne de vue | Python |
|---|---|---|---|---|---|
| Sol lu tous les mètres (§ 7.1) | 15,4 % | 0 % | caché, il manque 741 m | 1 496 sur 1 500 | 111 ms |
| Nœuds de la grille, sans interpolation | 12,4 % | 0 % | caché, 814 m | 1 498 sur 1 500 | 132 ms |
| Une maille ignorée (13 m) | 15,5 % | 0 % | caché, 741 m | 1 496 sur 1 500 | 106 ms |
| Sol plus bas que l'œil ignoré jusqu'à 30 m | 20,9 % | 0 % | caché, 520 m | 1 496 sur 1 500 | 104 ms |
| … jusqu'à 60 m | 31,5 % | 53 % | caché, 16 m | 1 494 sur 1 500 | 109 ms |
| … jusqu'à 100 m | 39,7 % | 96 % | vu, 9 m de marge | 1 493 sur 1 500 | 116 ms |
| **Altitude connue, 2 525 m (recommandée)** | **52,9 %** | **97 %** | **vu, 10 m de marge** | 1 489 sur 1 500 | 97 ms |

Chaque règle s'applique de la même façon au champ de vision et à la ligne de vue : les points en désaccord sont à
moins de 3,4 m de la limite pour les deux. Les temps Python, d'une exécution, varient de ± 30 % de l'une à l'autre ;
le coût qui compte est celui de Rust (ci-dessous). Depuis le waypoint du Brévent (le point du sommet officiel, où le
relief dit 2 466 m), avec 2 525 m : 51,1 % du disque visible, Chamonix vu (96 % de la ville, centre à 9 m de marge),
même verdict que la ligne de vue sur 1 494 points sur 1 500 (les autres à moins de 1,5 m de la limite) ; avec le
relief seul : 13 % de la partie montrée dans l'aperçu 11, au lieu de 63 %.

En Rust (`bench/`, rayon de 5 km, médiane de 9 passes où les règles alternent, plusieurs lancers ; machine partagée,
± 20 %) : sol tous les mètres 25 à 28 ms, **altitude connue 24 à 31 ms** (un `max` de plus : aucun coût), nœuds 26 à
33 ms, une maille ignorée 24 à 28 ms, sol plus bas que l'œil ignoré jusqu'à 30 m 27 à 34 ms, jusqu'à 100 m 26 à 35 ms.

**Contrôle sur un relief plus fin** (`near_field.py`). Le service d'altitudes de l'IGN (`data.geopf.fr`) est fermé à
ce conteneur ; autour d'Innsbruck, les tuiles Terrarium viennent d'un modèle à 10 m (Autriche). Le même relief, lissé
comme un relief SRTM (flou gaussien de 10, 20 ou 30 m, aux nœuds d'une seconde d'arc, relu au zoom 13), est comparé au
relief fin (zoom 15 jusqu'à 600 m de l'œil, zoom 13 au-delà), depuis 9 sommets et 20 points tirés au hasard, sur 5 km.
Lissés, les sommets perdent 32, 46 ou 58 m (médiane). Part des points où le relief lissé donne le même verdict que le
relief fin, l'observateur sur le vrai sommet :

| Règle près de l'œil | Même verdict (lissage 10 / 20 / 30 m) | Pire sommet (20 m) | Visible (20 m ; relief fin 22,7 %) |
|---|---|---|---|
| Sol lu tous les mètres | 86,5 / 84,7 / 83,6 % | 67,0 % | 12,8 % |
| Nœuds de la grille | 86,3 / 83,9 / 83,2 % | 66,0 % | 10,7 % |
| Une maille ignorée (13 m) | 86,9 / 84,9 / 83,6 % | 67,0 % | 13,0 % |
| Sol plus bas que l'œil ignoré jusqu'à 30, 60 ou 100 m | 86,9 à 87,0 / 84,9 à 85,0 / 83,6 % | 67,0 à 67,1 % | 13,1 à 13,4 % |
| Œil relevé de 5 m | 87,9 / 86,0 / 84,4 % | 68,4 % | 15,2 % |
| **Altitude connue (le vrai sommet)** | **93,1 / 90,8 / 89,4 %** | **86,5 %** | 26,3 % |
| Altitude connue 10 m trop basse | 89,7 / 88,0 / 87,4 % | 71,9 % | 20,9 % |

Avec l'altitude connue, l'erreur change de sens : 6,4 % des points sont à tort visibles et 2,8 % à tort cachés (au
lieu de 2,7 et 12,6 %), parce que les crêtes entre l'œil et la cible, lissées elles aussi, cachent un peu moins que
les vraies. L'observateur sur le haut du relief lissé (un point touché au sommet) : 94,1 / 92,2 / 89,7 % avec le sol
tous les mètres ; les règles du voisinage y gagnent au plus 1,5 point. Points tirés au hasard : 96,1 / 94,6 / 93,1 %,
à 0,5 point près quelle que soit la règle du voisinage (l'altitude connue n'y change rien : elle ne sert qu'au-dessus
du relief). Contre-exemple : depuis un point de crête au-dessus d'Innsbruck (47,31309 N, 11,38508 E, 2 311 m), le
relief fin ne voit rien de la vieille ville, à 5 km ; le relief lissé non plus avec le sol tous les mètres, les nœuds,
une maille ignorée ou le sol plus bas que l'œil ignoré jusqu'à 30 m ; ignoré jusqu'à 60 m, il en « voit » 95 % ;
jusqu'à 100 m, 100 %.

**Horizon et soleil direct** (`run_horizon.py`, `make_previews.py`) : au centre de Chamonix le 8 décembre, soleil
direct 12:09 → 16:06 ; horizon sud à 19,9° (crête à 8,1 km, 4 002 m) ; portée de 5 km insuffisante, stable dès 15 km.
Le 20 mars 2027 : 09:25 → 17:22 ; le 21 juin 2027 : 07:37 → 18:48 (heure d'été). Sensibilité : relever l'œil de 10 m
(ce qui revient à baisser tout le relief de 10 m) déplace ces heures de 20 à 60 s.

**Aperçus** (`make_previews.py`) : à 10:30 le 8 décembre (soleil à 16,7°, azimut 152,6°), 71 % de la carte montrée est
à l'ombre ; depuis le waypoint du Brévent (2 525 m ; le relief y dit 2 466 m), 63 % de la partie montrée du disque de
5 km est visible (13 % avec le relief seul) ; ligne de vue sur 3,6 km de ce waypoint vers un point à 1 690 m, cachée
par un relief à 3,3 km (1 824 m) qui dépasse la ligne de 67 m (72 m avec le relief seul).

**Couches de pentes** (`slope_layers.py`, question 9 ; `colour.py` : CIEDE2000, vérifié sur les paires de Sharma et
contre scikit-image) ; réponse b le 2026-12-09, a et c (non retenus) restent ici pour mémoire. Captures de l'application
sur OpenStreetMap du 2026-12-09 (`osm-z14-*.jpg`, § 6.2 : « Rando Hiver » au zoom 14,4, au-dessus du Tour ; IGN Pentes à
100 %, à 30 % et masquée, même cadrage ; elles remplacent celles du 2026-12-08, qui montraient le SCAN 25 de l'IGN)
recalées sur le relief : le centre et l'échelle des boîtes d'information donnent 5,08 m par pixel ; la pente du relief
corrèle le mieux avec les pixels colorés sans décalage (0,56), et sa moyenne croît d'une classe IGN à la suivante (17,8°
hors de la couche, puis 29,2°, 31,5°, 34,5° et 40,3° : le relief à 30 m adoucit les pentes). Le 8 décembre à 11:00
(soleil à 18,7°, azimut 159,6°), l'ombre couvre 66 % de la carte ; depuis 1 570 m, 54 % du disque de 2 km est visible.

Ce que la couche colore : les captures avec et sans elle diffèrent de plus de 5 sur 1 385 134 points. 968 641 se lisent
comme une classe (la couleur de sa légende à moins de 12 ; un point de la carte qui a la couleur d'une classe sans que
la couche le colore n'en est pas un) ; 244 748 diffèrent de plus de 15 sans se lire comme une classe (bords des plages,
mélanges de deux classes : les **bords**), 171 745 de 5 à 15. La **couverture** de chaque point (0 : la carte passe ;
1 : la couleur de la couche seule) s'ajuste sur la paire de couleurs de la légende qui explique le mieux l'écart entre
les deux captures. À l'intérieur des plages (4 pixels du bord), la couche est opaque : la luminance de la capture n'y
suit plus celle de la carte (pente 0,00 ± 0,01, corrélation 0,10 au plus en valeur absolue) ; un point d'une classe
entouré de points de classe vaut 1, les autres gardent la couverture ajustée (au bord des plages, médiane 0,97, 0,52 au
5e centile ; sur les bords, médiane 0,91). La variante a s'en déduit : capture + (1 − opacité × couverture) × (ce que
l'outil change sur la carte sans la couche) ; b : l'outil sur la capture ; c : a, et les traits par-dessus.

Un écart au-delà de 2 se voit. Sur les points de chaque classe (30–35°, 35–40°, 40–45°, > 45°) que l'outil recouvre
(l'ombre 58 à 68 % d'entre eux, le soleil de face 15 à 20 %, le visible 9 à 16 %), écart avant / après et part lue comme
une autre classe ou aucune ; sur les bords, écart et part changée de plus de 5 ; à 100 % :

| Variante | Ombre | Soleil de face | Visible |
|---|---|---|---|
| a (non retenu) | 2,4, 0,9, 0,7, 0,3 ; 14, 3, 0 et 1 % (au bord des plages) ; bords 5,3, 40 % | 0,4, 0,1, 0,1, 0,1 ; 0,4 % au plus ; bords 1,0, 3 % | 1,7, 0,4, 0,4, 0,2 ; 10, 2, 0 et 0 % ; bords 3,5, 30 % |
| b (retenu) | 23,7, 22,6, 22,0, 19,4 ; 100 % ; bords 22,5, 100 % | 2,7, 3,2, 3,0, 7,9 ; 4, 5, 18 (lus 35–40°) et 30 % ; bords 3,5, 26 % | 18,1, 22,2, 18,4, 20,7 ; 100 % ; bords 20,7, 100 % |
| c (non retenu) | 11,8, 9,4, 8,6, 7,4 ; 33, 25, 23 et 23 % ; bords 13,3, 55 % | comme a | 8,4, 9,9, 10,5, 8,6 ; 29, 24, 24 et 22 % ; bords 10,9, 47 % |

Les traits de c seuls, loin des bords des classes (3 pixels à la résolution de l'écran, 2 sur les fonds de la page) : à
l'ombre, 22,1, 23,6, 24,9 et 21,5 % des points ne se lisent plus comme leur classe à la résolution de l'écran, et 22,4,
23,3, 23,8 et 22,2 % sur les fonds de la page ; dans le visible, 17,6, 20,8, 28,6 et 22,2 %, et 17,8, 21,0, 27,7 et
22,8 %. Les images de c (19 et 22) ne sont pas refaites. Les images 16, 18, 21, 23 et 25 de la page sont en JPEG sans
sous-échantillonnage de la couleur (4:4:4), la carte copiée pixel pour pixel.

Écart entre deux classes voisines (30–35 | 35–40, 35–40 | 40–45, 40–45 | > 45) sur un même point, avant et après : à
100 %, 42,7, 15,6 et 35,1 ; a les garde ; b à l'ombre 34,3, 16,1 et 27,7 (elles restent distinctes entre elles, mais
aucune ne ressemble plus à la légende) ; b dans le visible 28,2, 27,0 et 34,5 ; c à l'ombre 38,8, 14,8 et 31,3. À 30 %,
la capture vaut 0,30 de celle à 100 % posée sur celle sans la couche (opacité ajustée par classe : 0,296 à 0,302) :

| À 30 % | Sans l'outil | a (non retenu) | b (retenu) | c (non retenu) |
|---|---|---|---|---|
| À l'ombre | 18,8, 14,1, 16,9 | 23,0, 14,9, 18,7 | 16,6, 9,9, 12,5 | 20,1, 12,8, 15,9 |
| Sous l'orange | 18,9, 14,1, 17,4 | 17,6, 13,3, 15,5 | 14,7, 11,3, 12,9 | comme a |
| Dans le visible | 19,0, 13,8, 16,7 | 15,4, 20,1, 23,7 | 9,5, 9,4, 11,1 | 13,1, 16,4, 19,2 |

Le masque (aucune ombre sous les couleurs de la couche) garde les écarts sans l'outil, mais découpe l'ombre en
dentelle.

**L'orange hors de la couche, à 30 %**, ou le risque d'une pente de 35 à 40° lue là où la couche n'en montre pas (§ 6.2,
question 9) : 48 016 points de la carte sous l'orange, à plus de 3 pixels de tout point que la couche colore ; le voile
d'une classe sur un point vaut 0,30 × la couleur de sa légende + 0,70 × la carte.

| Sous l'orange | Sans l'outil | a (non retenu) | b (retenu) |
|---|---|---|---|
| À moins de 12 du voile d'une classe | 44,7 % | 57,4 % | 57,4 % |
| Dont le voile le plus proche est celui de 35–40°, à moins de 12 | 0,2 % | 19,0 % | 19,0 % |
| Plus près du voile d'une classe que de la carte | 0,0 % | 8,4 % | 8,4 % |
| Dont le voile le plus proche est celui de 35–40°, plus près que la carte | 0,0 % | 2,2 % | 2,2 % |

Par force de l'orange (son opacité), plus près du voile d'une classe que de la carte, avec a (entre parenthèses, les
points dont le voile le plus proche est celui de 35–40°) : de 0,05 à 0,15 (34 960 points) 2,9 % (0,2 %) ; de 0,15 à 0,25
(12 672) 20,8 % (6,9 %) ; de 0,25 à 0,34 (384) 99,2 % (33,3 %) ; sans l'outil, aucun. Le seuil de 12 est large à 30 %
(près de la moitié de la carte nue est déjà à moins de 12 du voile d'une classe) : le second critère est le plus
parlant.

## 11. Pour les autres sessions

### 11.1 L'heure limite de l'alerte de demi-tour (P41.6, session `p41-sortie`)

**Choix de l'utilisateur (question 6 c, 2026-12-08)** : l'heure limite est le **dernier soleil derrière les crêtes au
point d'arrivée** de la sortie, `TerrainSun.lastDirectSun(Horizon.of(relief, lat, lon), …)` le jour de l'arrivée
prévue : 16:06 au centre de Chamonix le 8 décembre, 42 min avant le coucher du soleil sans relief (16:48) et 1 h 16
avant la fin du crépuscule civil (17:22). C'est « rentrer au soleil » (froid, neige qui regèle), plus tôt que
« rentrer de jour » : quand le soleil passe derrière une crête, le ciel reste clair. Choix transmis à `p41-sortie`
par la session maître le jour même.

- **Le point d'arrivée** est celui de `p41-sortie` : le départ pour un aller et retour ou une boucle, la cible pour un
  aller seulement (sa spécification, `docs/specs/sortie.md` sur sa branche). L'œil est à 1,7 m au-dessus de
  `max(relief, altitude connue)`, comme pour la vue (§ 7.1).
- **L'horizon de ce point** se calcule dès que le point est connu (720 rayons, quelques millisecondes, § 5) et se
  garde avec la sortie (720 angles et l'état de chaque rayon, moins de 3 Ko). Il ne dépend pas de la date : il sert
  tous les jours, sans altitudes ni réseau ; seule la course du soleil se recalcule.
- **Il faut les altitudes autour du point**, jusqu'à 60 km (environ 60 tuiles et 8 Mo, § 9). En ligne, elles se lisent à
  ce moment-là. Hors réseau, elles ne sont là que si elles ont été enregistrées : avec une zone, par sa ligne
  « Altitudes (soleil, vue) » (question 7 a, 2026-12-09, § 9), cochée aussi quand « Heure de demi-tour » est allumée
  (réponse 17 a de `p41-sortie`), ou pour les cartes selon l'altitude ; ailleurs, le repli ci-dessous.

**Quand des altitudes manquent.** Une altitude manquante ne relève jamais l'horizon (§ 5) : le dernier soleil calculé
avec le relief connu ne peut être que trop tard, jamais trop tôt. L'alerte fait donc ceci :

| Cas | Heure limite | Ce que l'alerte dit |
|---|---|---|
| Horizon complet dans les directions où passe le soleil, de son dernier instant à son coucher | Le dernier soleil derrière les crêtes (16:06) | L'heure et sa source, le dernier soleil derrière les crêtes |
| Horizon incomplet dans ces directions | Le plus tôt du dernier soleil calculé avec le relief connu et du coucher du soleil sans relief | Une heure « au plus tard » : des altitudes manquent autour du point d'arrivée, le soleil peut y partir plus tôt |
| Aucune altitude autour du point (cas extrême du précédent) | Le coucher du soleil sans relief (16:48) | Que le relief n'est pas pris en compte, faute d'altitudes |
| Horizon complet, mais aucun soleil direct au point ce jour-là (fond de vallée à l'ombre tout le jour) | Le coucher du soleil sans relief | Que le point d'arrivée reste à l'ombre ce jour-là |
| Jour ou nuit polaires (`SunDay.polar`) | Aucune heure tirée du soleil | Qu'il n'y a pas d'heure du soleil ce jour-là ; `p41-sortie` décide s'il reste une autre limite |

- Les altitudes manquantes se signalent par `Problems.expected("relief.dem.missing", …)` (journal et logcat, jamais
  de ticket, ADR-116), sans autre texte que ce que dit l'alerte.
- Les mots exacts et leur place (feuille de départ, pastille, alerte) sont à `p41-sortie`, qui les fait passer par ses
  aperçus, avec sa marge avant l'heure limite (sa question 2). Sa spécification prévoit déjà, sans altitudes, un
  repli sur le coucher dit dans la feuille de départ (sa tâche P41.6.8) : la règle ci-dessus le garde quand aucune
  altitude n'est là, et donne une heure plus tôt, donc plus sûre, quand une partie du relief est connue.
- Les deux autres heures restent calculées sans altitudes (`SunDay.sunset`, `SunDay.civilDusk`) : la fiche du soleil
  les montre (aperçu 9, « Lever · coucher sans relief » et « Nuit (crépuscule civil) »).

### 11.2 Le champ de vision pour le mode « antennes » de P41.12 (session `p41-couches`)

`Viewshed.compute` sert tel quel, avec d'autres réglages :

- observateur = l'antenne : position (données de l'ANFR), **hauteur du mât** au-dessus du sol ; altitude connue
  `null`, sauf si les données de l'antenne donnent celle du site ;
- cible = un téléphone tenu à la main : 1,5 m ;
- `refraction = RADIO` (k = 0,25) ; rayon jusqu'à 30 km et plus (les bandes de distance le rendent abordable :
  ≈ 1 800 rayons × 580 échantillons jusqu'à 30 km) ;
- résultat : le **dégagement en mètres** sur chaque point, que P41.12 compare à sa règle radio (par exemple une marge
  liée à la zone de Fresnel, à la fréquence) ; la **couverture** est l'union de plusieurs antennes : au pixel, le
  meilleur dégagement ;
- coût : quelques dizaines de millisecondes par antenne (à mesurer) ; résultats polaires gardés par antenne (identifiant
  ANFR + hauteur), recalculés seulement quand la liste change ;
- données : la ligne « Altitudes » de la zone hors ligne doit alors couvrir la zone + la portée des antennes.

Ce que `p41-relief` ne décide pas : le modèle radio (pertes, diffraction derrière une crête, puissance), la liste des
antennes et leur affichage.

### 11.3 Les couches de pentes de `p41-pente-zone` (question 9)

L'ombre, l'orange du soleil de face et la sarcelle du visible se posent par-dessus toutes les cartes : réponse de
l'utilisateur à la question 9 du 2026-12-09, « b, tout au-dessus », transmise aussi à `p41-pente-zone` par la session
maître. La règle vaut pour les niveaux de risque qu'elle propose (jaune, orange, rouge) comme pour IGN Pentes :

- **Rien à déclarer** : l'outil ne cherche pas les couches de pentes ; ses deux calques vont au-dessus de toutes les
  cartes, sous les traces.
- **Ce que cela fait à leurs couleurs** (§ 6.2, mesures § 10) : à l'ombre et dans le visible, une plage ne ressemble
  plus à sa légende ; au soleil de face, une plage peut se lire comme celle d'en dessous (sur IGN Pentes à 100 %, 18 %
  du rouge, 40–45°, lu comme l'orange, 35–40°). Une couche peu opaque a un risque de plus : l'orange du soleil de face,
  posé sur la carte qu'elle ne colore pas, peut imiter son voile orange (sur IGN Pentes à 30 %, une pente de 35–40° lue
  là où la couche n'en montre pas). À vérifier sur leurs couleurs et leur opacité.
- **Non retenu** : a (les couches de pentes au-dessus, déclarées comme telles, avec une note et « Masquer » dans le
  panneau) et c (comme a, et l'ombre ou le visible hachurés sur elles).
- **Légende** : la pastille « Légende » commune du favori « Couverture » (session `p41-couches`) réunit leur légende et
  celle de l'ombre (§ 13).

`tools/relief/slope_layers.py` mesure une capture de leurs couleurs de la même façon (les teintes de la légende y sont
lues sur la capture ; les seuils qui les trouvent sont ceux d'IGN Pentes, à adapter).

## 12. Limites

- Relief SRTM à 30 m en France, Suisse et Italie : crêtes fines lissées, falaises approximatives, heures « à quelques
  minutes près ».
- Ni arbres, ni bâtiments, ni neige accumulée (corniches) : en forêt, au soleil ou visible sur la carte ne veut pas dire
  au soleil ou visible sur le terrain.
- Sans altitude connue (un point touché sur la carte), le relief à 30 m abaisse et arrondit les sommets, et la vue
  depuis un sommet en montre à peu près la moitié (13 % au lieu de 23 % sur 9 sommets, § 10) ; partir d'un waypoint
  qui porte l'altitude du sommet, ou de sa position sur place, corrige l'essentiel (26 % visible pour 23 % sur le
  relief fin ; même verdict sur 91 % des points au lieu de 85 %). Même au vrai sommet, un sommet large cache les
  pentes juste en dessous, comme sur le terrain, où il faut s'avancer au bord pour voir en contrebas.
- Réfraction terrestre moyenne (k = 0,13) : par inversion de température (vallées d'hiver), les sommets lointains
  peuvent paraître plus hauts ou plus bas.
- Heures dans le fuseau du téléphone, même pour un point d'un autre fuseau (pas de carte des fuseaux hors ligne).
- Ombre du relief seulement : pas d'ombre des nuages, pas d'éclairement diffus.
- Hors des zones couvertes par Terrarium à haute résolution (au-delà de 60° N, SRTM absent), la précision baisse
  encore (sources plus grossières).

## 13. Légende : l'ombre, le soleil de face et le visible

Pour la pastille « Légende » commune à toutes les couches (réponses 8 et 9 de `p41-couches` du 2026-12-09 : un favori
« Couverture » et une seule pastille « légende », ombre du soleil comprise), que dessine la session « Couverture mobile
et faune » et qui reprend d'ici ces entrées : les couleurs et les libellés de cet outil, tels que les montrent les
aperçus validés 8 (onglet Soleil) et 11 (onglet Vue). Le panneau de l'outil garde sa légende, la même. Aucune pastille
n'est dessinée ici.

| Libellé | Sur la carte | Carré de la légende | Affiché |
|---|---|---|---|
| « Ombre du relief » | bleu-gris `#23395B`, à 46 % d'opacité dès 6 m de profondeur d'ombre, moins en deçà (§ 6.2) | `#23395B` à 46 % | tant que le calque du soleil est à l'écran |
| « Soleil de face » | orange `#F5B041`, de 0 à 34 % d'opacité selon l'angle du soleil sur la pente, effacé là où l'ombre commence (§ 6.2) | `#F5B041` à 60 % | avec l'ombre, toujours (question 2 b) |
| « Visible depuis ce point » | sarcelle `#14918C` à 40 % (§ 7.1) | `#14918C` à 55 % | l'outil ouvert dans l'onglet Vue, seulement |

- **Carrés** : 16 × 16 dp, coins arrondis de 4 dp, le libellé à leur droite ; « Soleil de face » sur la même ligne que
  « Ombre du relief », après lui (aperçu 8). Les carrés de l'orange et du visible sont plus soutenus que sur la carte :
  sur du blanc, à 34 % et à 40 %, ils paraîtraient plus pâles que sur le fond de la carte.
- **Sur une couche de pentes** (question 9 b) : rien de plus, ni note ni « Masquer » (§ 6.2).
- **Le visible n'est pas un calque de favori** : il dépend d'un point, d'une hauteur d'œil et d'un rayon. Il ne se
  montre que l'outil ouvert dans l'onglet Vue, où le panneau donne aussi la part visible en pour cent.
- **L'ombre dans le favori « Couverture »**, hors de l'outil (retenu : réponse 17 a de `p41-couches`, transmise le
  2026-12-12 : « Couches 17. heure de l’ombre du relief : a, l’ombre de maintenant », qui reprend cette proposition ;
  aperçu : `img/16-ombre-A.png` de `p41-couches`) : le calque montre l'ombre de **maintenant**, à la date et à l'heure
  du téléphone, recalculée à chaque pas de 5 minutes (le pas du curseur, § 6.2) tant que la carte est à l'écran, et
  l'entrée de la légende dit l'heure (« Ombre du relief à 13:55 », comme dans cet aperçu). Outil ouvert, c'est le même
  calque, à l'heure du curseur ; il revient à maintenant quand l'outil se ferme. La nuit, il ne dessine rien et l'entrée
  dit « Soleil couché » : la carte grisée de la nuit (§ 6.2) reste à l'outil. Là où les altitudes manquent, rien n'est
  dessiné (§ 9) et l'entrée dit « Altitudes manquantes ici ». Coût à mesurer avec la tâche P41.4.3 : un calcul à chaque
  déplacement de la carte, comme toute tuile calculée, et tous les 5 minutes.
- **Au catalogue** (réponse 21 a de `p41-couches`, transmise le 2026-12-12 : « Couches 21. un groupe ou deux : a, un
  seul groupe ») : le calque du soleil a sa ligne dans « Cartes disponibles ▸ Calques », dans le groupe « Données
  ouvertes » avec le réseau mobile, les zones de quiétude et le risque d'avalanche : on peut ainsi le remettre dans une
  pile d'où on l'a ôté. Son nom, « Ombre du soleil », proposé par `p41-couches`, est accordé ici ; sous le titre du
  groupe, sa source parmi les autres (« relief Mapzen ») ; en troisième ligne, « Calculée sur le téléphone », comme le
  risque. Dessin et texte : `p41-couches` (sa question 21, image `02-cartes-disponibles-un-groupe.png`). Le nom du
  calque n'est pas celui de ses couleurs : la légende garde « Ombre du relief » et « Soleil de face ».

## Sources

- Library, brique `astro-soleil-lune` : https://github.com/JRRocks/Library/blob/main/moteurs/astro-soleil-lune/README.md
- NOAA, calculateur solaire et formules (équation du temps, déclinaison, réfraction) : https://gml.noaa.gov/grad/solcalc/calcdetails.html
- NREL, algorithme SPA, via `pvlib` (référence des mesures) : https://pvlib-python.readthedocs.io/
- Tuiles Terrarium et leurs sources : https://github.com/tilezen/joerd/blob/master/docs/data-sources.md ;
  données ouvertes AWS : https://registry.opendata.aws/terrain-tiles/
- ADR-068 (cartes selon l'altitude), ADR-111 (fusion), ADR-116 (aucune erreur silencieuse), ADR-119 (moteur natif) :
  `docs/DECISIONS.md` ; `docs/specs/elevation-maps.md`, `docs/specs/native-engine.md`.
