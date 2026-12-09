# Cartes selon la pente, l'orientation, le bulletin d'avalanche, la zone et la saison (P41.1, P41.2)

> **Statut** : conception du 2026-12-08 (session cloud `p41-pente-zone`), **en attente des choix** de l'utilisateur
> (`docs/previews/p41-pente-zone/questions.md`). Rien n'est codé. Tout ce qui se voit attend le « oui » sur
> l'aperçu (`CLAUDE.md`, « Modifications UI/UX »). Un choix marqué **(Qn)** dépend de la question n ; le texte suit
> la recommandation. Prototype et mesures : `tools/p41-pente/` ; aperçus : `docs/previews/p41-pente-zone/` ;
> rapport, sources et découpage en tâches : `docs/previews/p41-pente-zone/rapport.md`.
>
> **Deuxième version** (même jour) : aperçus refaits sur les captures de l'application réelle (0.4.293,
> `docs/previews/p41-captures/`) après l'essai de la session maître ; textes, valeurs d'exemple et numéros des
> questions alignés sur `questions.md` (16 questions).
>
> **Troisième version** (même jour) : après le contre-essai de la deuxième (37e6069), avec les captures qu'elle
> demandait (6052442). Alignés sur les aperçus et `questions.md` : la règle de la méthode de réduction (§ 5.10), les
> massifs teintés sous le zoom 12 avec le bandeau (§ 5.6), les unités (§ 4.5, 5.10, 5.11), le favori modifié (§ 4.4),
> les sous-titres de Croquis (§ 6.1), la mention d'OpenStreetMap (§ 6.1, 6.2) et les préréglages de la saison (§ 7).
>
> **Quatrième version** (même jour) : après le contre-essai de la troisième (7ad682b). Le bandeau et les feuilles
> qui montent jusqu'à lui, un seul bandeau quand deux couches en ont un (§ 5.6, 5.11) ; les classes d'IGN Pentes en
> pourcents (§ 5.9) ; la pente minimale en pourcents (§ 5.6) ; l'ordre des préréglages de la saison, celui des
> aperçus (§ 7) ; l'impression suit l'unité de pente (§ 8).
>
> **Cinquième version** (même jour) : après le contre-essai de la quatrième (e90cb1d). Ce que fait « Détails » et où
> ramène ← du bulletin, la hauteur du bandeau (elle suit son texte, avec un plus et un moins) et ses couleurs, celles
> du thème comme le bandeau d'alerte (§ 5.6) ; une formulation moins ambiguë du bandeau sous les feuilles (§ 5.6,
> 5.11).
>
> **Sixième version** (2026-12-09) : après le contre-essai de la cinquième (4e9a35c). La pente gardée en millièmes
> de tangente, avec ses règles d'arrondi, de saisie et de pas en degrés et en pourcents (§ 3.4, 4.1, 4.2) ; les cases
> des niveaux absents, pâlies vers le blanc dans les deux thèmes, et l'anneau qui dit les niveaux du bulletin
> (§ 5.10) ; la légende d'IGN Pentes en pourcents et sa ligne qui nomme l'opacité (§ 5.9) ; le haut du bandeau à
> 128,4 dp, la place des feuilles et les onglets pendant le bulletin (§ 5.6) ; la clé des bulletins, réglée comme
> celle d'une carte du catalogue (§ 5.3).
>
> **Septième version** (même jour) : après le contre-essai de la sixième (6ee5e31). Les cases des niveaux : chiffre
> de chaque case pleine à 4,5:1 au moins, chiffres de l'échelle A corrigés, anneau dans la feuille du bulletin et
> sous les variantes de la question 5, planche `05-cases` (§ 5.10) ; le bord d'une feuille sur le bandeau (§ 5.6) ;
> la pente de terrain sans signe et en entier, à côté du format du profil d'altitude (§ 4.1, 4.5) ; la note sur N1
> sans suite (§ 1).
>
> **Huitième version** (même jour) : après le contre-essai de la septième (83aa8a3). Les deux seuls endroits qui
> dessinent les cases des niveaux, le bandeau et la feuille du bulletin, la fiche de la couche n'en ayant pas, et le
> contraste du chiffre blanc du 5 de A sur ses carrés rouges, 4,00:1 (§ 5.10).

## 1. La demande

- **N1**, priorité 1 : « Ceci est ma P1 des ajouts intéressant, vois même pour inclure récupérer les données du BERA
  https://meteofrance.com/meteo-montagne/alpes-du-nord/risques-avalanche et adapter la OpenSnowMap et IGN pente en
  fonction des calculs du BERA. Donc taux de risque selon versan avec jeux de couleur pour les risques de 1 à 5 ou »
  (la note s'arrête là : à la question de sa suite, l'utilisateur a répondu « Rien », le 2026-12-09 ; les jeux
  de couleurs restent à choisir sur les aperçus, § 5.10).
- **N2**, priorité 2 : « Idée très intéressante ce sera ma P2 » (carte selon la zone, le pays ou la saison).

Ce que cette spec en retient :

1. **Pente et orientation**, nouvelles conditions d'affichage d'un calque, à côté de la plage de zoom et de la bande
   d'altitude (P20). Elles servent à toute carte : IGN Pentes sur les seuls versants nord, une carte d'hiver sur les
   pentes raides, etc.
2. **Le bulletin d'estimation du risque d'avalanche** de Météo-France (BERA, ou BRA dans ses fichiers), lu par
   l'application : niveau de 1 à 5 selon l'altitude (ou selon le versant), orientations les plus dangereuses, limite
   d'enneigement au nord et au sud.
3. **Le bulletin appliqué aux cartes** :
   - une couche calculée **« Risque d'avalanche »** qui colore les pentes de 30° et plus à la couleur du niveau de
     leur massif et de leur altitude, plus fort sur les orientations que le bulletin signale (« taux de risque selon
     versant ») ; plusieurs jeux de couleurs sont proposés (Q3) ;
   - le bulletin sur les calques que l'utilisateur a déjà : IGN Pentes forte là où le bulletin pointe (orientations
     et altitudes) et pâle ailleurs (Q6) ; SnowBase Map d'OpenSnowMap au-dessus de la limite d'enneigement du
     bulletin, plus bas au nord qu'au sud (Q7).
4. **Zone** (pays, massif, zone de Croquis ; dedans ou dehors) et **saison** (dates de début et de fin), autres
   conditions d'affichage (N2). Exemple demandé : une carte continue de Chamonix à Zermatt, chaque pays avec sa carte.

Hors du périmètre : dire où passer ou s'il faut sortir (aucune aide à la décision, aucun « feu vert ») ; calculer les
zones d'arrivée des avalanches sous les pentes raides ; noter un itinéraire ; lire les bulletins d'autres pays que la
France au premier pas (prévu ensuite, § 5.8).

## 2. Ce qui existe et ce qui est repris

| Existant | Repris pour |
|---|---|
| Bande d'altitude d'un calque dans la requête de ses URL de tuiles (`?alt=min,max&whole=a,b`), tri d'une tuile en aucune / toute / en partie (`ElevationMask.coverage`), masque par pixel (`MaskRaster`), altitudes Terrarium lues au zoom min(z, 13) (`DemWindow`), 64 tuiles d'altitudes décodées en mémoire (`ElevationMasker`), couches fantômes contre le clignotement (P20, ADR-068, `elevation-maps.md`) | toutes les nouvelles conditions passent par le même chemin : une condition change, l'URL change, MapLibre redemande les tuiles |
| Plage de zoom arrondie, ET / OU (`RangeLogic`, ADR-123) | inchangés ; OU garde son sens (§ 4.1) |
| Moteur natif Rust, porte `Compute.accelerator`, parité au bit près avec le code Kotlin, `EngineParityTest` (ADR-119, `native-engine.md`) | deux fonctions de plus (§ 3.6) |
| Fusion et teinte dans l'URL (P26, ADR-111) | la couche de risque est une couche comme une autre : opacité, fusion |
| Croquis : outil Forme ▸ Zone (P28.4) ; dans Croquis, les hachures veulent déjà dire « Interdit » | « zone de Croquis » d'une condition (§ 6.1) ; pas de hachures sur la couche de risque (§ 5.6) |
| Favori fourni « Rando Hiver » (ADR-069) : cinq cartes, de haut en bas IGN Pentes (montagne) à 30 % visible à partir du zoom 13, Traces_ski_yeti_api, Pistes Layer, SnowBase Map au-dessus de 1550 m à tous les zooms, IGN SCAN 25 Touristique (captures `cartes-et-calques-rando-hiver`, `fiche-ign-pentes`, `conditions-snowbase`) | les calques que N1 veut « adapter » (§ 5.9) |
| Clés de carte : paramètres `{$param:…}` des sources, saisis dans `MapKeyDialog` | la clé Météo-France (§ 5.3) |
| Aucune erreur silencieuse (ADR-116, `problems.md`) | lieux du § 9 |

## 3. Pente et orientation tirées des altitudes

### 3.1 Les altitudes et leur finesse réelle

Les altitudes sont celles des bandes d'altitude : tuiles **Terrarium** (Mapzen, AWS Open Data), lues au zoom
min(z, 13). Taille d'un pixel au sol, 156 543,03 × cos(latitude) / 2^z mètres :

| Zoom des altitudes | Équateur | 42,5° N (Pyrénées) | 45° N | 46° N (Mont-Blanc) | 47° N |
|---|---|---|---|---|---|
| 13 | 19,1 m | 14,1 m | 13,5 m | 13,3 m | 13,0 m |
| 12 | 38,2 m | 28,2 m | 27,0 m | 26,5 m | 26,1 m |
| 11 | 76,4 m | 56,4 m | 54,0 m | 53,1 m | 52,1 m |
| 10 | 152,9 m | 112,7 m | 108,1 m | 106,2 m | 104,3 m |

- Dans les Alpes, la donnée sous ces tuiles est un modèle d'environ **30 m** (SRTM, EU-DEM ; déjà noté dans
  `DemWindow`). Une pente n'est donc vue raide que si elle l'est sur 60 à 90 m au moins : une barre, un couloir étroit,
  une bosse convexe courte sont **adoucis** (pente sous-estimée). La couche IGN Pentes est calculée par l'IGN sur un
  modèle bien plus fin ; elle reste la meilleure en France (Q6).
- Mesure sur l'exemple (bloc de 1440 × 2400 px au zoom 14 au-dessus du Tour, `slope_proto.py stats`) : 45 % des
  pixels à 30° et plus, 7,3 % à 45° et plus, pente maximale 73° : la méthode voit bien le terrain raide.
- Sous le zoom 12, les altitudes sont trop grossières (27 m et plus par pixel, tirées d'une donnée de 30 m) : les
  pentes y sont fortement adoucies. Conditions de pente et d'orientation : calculées à tout zoom comme l'altitude,
  avec la phrase « Pentes adoucies en dessous du zoom 12 » dans le panneau. Couche « Risque d'avalanche » : pentes
  colorées à partir du zoom 12 ; en dessous, chaque massif est teinté de la couleur de son niveau, pâle, avec son
  chiffre (vue d'ensemble, comme la carte du bulletin).

### 3.2 Gradient de Horn

Pour chaque pixel de la tuile d'altitudes, à partir de ses 8 voisins (fenêtre 3 × 3, a b c / d · f / g h i, rangées
vers le sud) :

```
dz/dest = ((c + 2f + i) − (a + 2d + g)) / (8 × taille du pixel)
dz/dsud = ((g + 2h + i) − (a + 2b + c)) / (8 × taille du pixel)
```

- Calcul en `Float`, dans cet ordre exact ; `8 × taille` calculé en `Double` puis converti en `Float`.
- **Taille du pixel par rangée** : les pixels Web Mercator sont carrés au sol, de 156 543,03392804097 × cos(φ) / 2^z
  mètres, φ la latitude du centre de la rangée. Ce tableau (256 valeurs) est calculé **en Kotlin** et passé tel quel
  au moteur : le moteur ne calcule aucun cosinus (§ 3.5).
- **Bords de tuile** : la fenêtre de calcul déborde d'un pixel. Ces pixels viennent des 8 tuiles voisines, lues comme
  la tuile centrale (mémoire, stockage, serveur). Une voisine absente (hors ligne et non stockée) : son bord est remplacé
  par la rangée ou la colonne de la tuile centrale répétée (dérivée d'un seul côté) ; le résultat reste continu mais
  la pente y est sous-estimée sur un pixel d'altitudes, ce qui peut se voir comme une ligne plus pâle. Pas une erreur
  (aucun `Problems`) : c'est le repli des tuiles manquantes, comme pour les altitudes aujourd'hui.
- **Pas de nouveau cache** : le gradient d'une tuile d'altitudes entière coûte 0,12 à 0,21 ms en Java, 0,035 ms en
  Rust (§ 3.5) ; il est recalculé pour la seule fenêtre de la tuile de carte demandée (son carré d'altitudes plus deux
  pixels), au lieu de garder 512 Ko de gradient par tuile d'altitudes à côté des 64 tuiles décodées.

### 3.3 Du gradient aux pixels de la tuile de carte

- Les deux composantes du gradient sont interpolées **chacune** aux centres des pixels de la tuile de carte, comme
  `MaskRaster.elevations` interpole les altitudes (positions en `Double`, poids en `Float`, même ordre des calculs).
- La pente et l'orientation de chaque pixel se tirent des composantes interpolées, jamais d'une pente interpolée :
  l'orientation reste juste près d'une crête.
- Au zoom des altitudes (tuile de carte de même zoom, `depth` 0), les positions tombent sur les centres : la copie
  remplace l'interpolation.

### 3.4 Seuils sans trigonométrie par pixel

Les bornes, gardées en millièmes de tangente (§ 4.1), deviennent **une fois par calque**, en Kotlin, des tangentes
(`Float`, millièmes ÷ 1000) : le pixel ne compare que des tangentes et des produits.

- **Tangente de la pente** : t = √(e² + s²), e et s les composantes du gradient (√ correctement arrondie des deux
  côtés).
- **Bornes de pente** : rampe d'opacité large d'un degré autour de chaque borne b (son angle), en tangente :
  largeur = tan(b + 0,5°) − tan(b − 0,5°) ; opacité = clamp((t − tan b) / largeur + 0,5 ; 0 ; 1), et l'inverse pour une
  borne haute.
- **Orientation** (sens de la descente, est = −e, nord = s) : avec T = tan 22,5°,
  |est| ≤ T × |nord| → N ou S selon le signe de nord ; |nord| ≤ T × |est| → E ou W ; sinon NE, SE, SW ou NW selon les
  deux signes. Huit secteurs de 45°, bits 0 à 7 : N, NE, E, SE, S, SW, W, NW (lettres de l'application, Q14).
- **Terrain plat** : sous 5° (t² < tan² 5°), pas d'orientation. Avec une condition d'orientation, un pixel plat n'est
  pas dessiné.
- **Altitude** : inchangée, le bord doux d'un pixel de `MaskRaster.alphas`.
- **Combinaison** : opacité du pixel = minimum des opacités des conditions (ET), puis appliquée à la tuile par
  `applyAlphas`. Les limites entre secteurs d'orientation sont franches (pas de fondu) : sur les rendus à l'échelle
  d'un téléphone, elles ne crénèlent pas (`docs/previews/p41-pente-zone/`).

### 3.5 Coût mesuré et parité

Mesures sur le conteneur de la session (`tools/p41-pente/bench-java`, `bench-rust`), tuile d'altitudes 13/4252/2915
(vallée de Chamonix), médianes de 101 passages ; le masque d'altitude d'aujourd'hui mesuré sur la même machine par
`TilePipelineBenchmark` (`-Ptoolmap.engine.bench=true`) :

| Une tuile de 256 px | Java (comme Kotlin) | Rust |
|---|---|---|
| Gradient de Horn d'une tuile d'altitudes entière (une fois par tuile d'altitudes) | 0,12 à 0,21 ms | 0,035 ms |
| Interpolation des 3 grilles (altitude, deux composantes), zooms 13 à 16 | 2,25 ms | 0,79 à 1,0 ms |
| Seuils : altitude, pente, orientation → opacités | 0,25 à 0,55 ms | 0,23 ms |
| Couleurs de la couche de risque | 0,28 à 0,52 ms | 0,26 à 0,31 ms |
| *Aujourd'hui : masque d'altitude (altitudes interpolées et opacités)* | *1,12 ms (Kotlin)* | *0,67 ms* |
| *Aujourd'hui : tuile découpée le long d'une courbe, octets reçus → PNG* | *9,6 ms (Kotlin)* | *2,6 ms* |

- Une tuile découpée par pente et orientation coûte environ **1,5 ms de plus** en Kotlin (+ 15 %) et **0,5 ms de
  plus** en Rust (+ 20 %) que la même tuile découpée par l'altitude seule. Sur l'émulateur de la CI, le masque
  d'altitude coûte 2,18 ms en Kotlin et 1,10 ms en Rust (`native-engine.md` § 4.3) : attendu de l'ordre de 5 ms et
  2 ms pour pente et orientation. À mesurer sur l'émulateur avant le « fini » (critère de P41.1.2).
- Gains faciles, à faire dans le moteur : fusionner interpolation et seuils dans une seule passe (comme
  `maskAlphas`), copier au lieu d'interpoler au zoom des altitudes, trier la tuile avant tout calcul (§ 4.3).
- **Parité au bit près** : Java et Rust donnent les mêmes empreintes FNV-1a du gradient, des altitudes interpolées,
  des opacités et des couleurs du risque sur une tuile réelle (zoom 15) :
  `east b1d6ee9e5a6af46d south 8a6c766ceba52b31 elev 7372109c4f0c9bb6 mask 4112135c59dda633 risk 5cd7107fb478cd1e`.
  Ce qui le permet : opérations IEEE simples en `Float` dans le même ordre, √ correctement arrondie, aucune
  contraction en FMA (ni Rust par défaut, ni la JVM, ni ART), aucun sinus, cosinus ou tangente dans le moteur
  (tangentes et tailles de pixel calculées en Kotlin et passées en `Float` / `Double`).

### 3.6 Place dans le code

- `:core`, nouveau paquet `fr.toolmap.core.terrain` : `TerrainMask` (conditions d'un calque lues dans l'URL,
  `query()`, `parse()`, `coverage()`), `Horn` (gradient d'une fenêtre), `TerrainRaster` (opacités : référence Kotlin
  de `terrainAlphasReference`), `RiskRaster` (couleurs du risque : `riskPixelsReference`), `ZoneRaster` (§ 6.3),
  `Bulletin` et son lecteur XML (§ 5), `Season` (§ 7). Tout est pur Kotlin, testé sur la JVM.
- `:engine` : deux fonctions de plus derrière `Compute.Accelerator`, `terrainAlphas(...)` et `riskPixels(...)`,
  mêmes conventions que `maskAlphas` (tableaux en entrée, `null` = repli sur Kotlin) ; `EngineParityTest` les compare
  au bit près sur des tuiles réelles et des cas limites (plat, pente de 30° pile, bords, secteurs à 22,5°).
- `:data` : `TileInterceptor.masked` élargi : fenêtre d'altitudes avec ses voisines, zone, bulletin ; la couche de
  risque servie sans serveur (§ 5.6) ; magasin des bulletins (§ 5.5).
- `:app` : panneau « Conditions d'affichage » (§ 4.4), fiche du bulletin, réglages des bulletins, feuille Zone,
  dialogue Saison.

`ElevationMask` devient `TerrainMask` (même rôle, plus de champs ; la requête `alt=` garde sa forme) : décision
d'architecture proposée dans le rapport.

## 4. Conditions d'affichage : modèle, URL, panneau

### 4.1 Champs de `LayerConfig`

| Champ | Type | Sens |
|---|---|---|
| `displayMinSlope`, `displayMaxSlope` | `Int?`, millièmes de tangente, 0 à 1732 | bande de pente (700 = 70 % ≈ 35°, règle ci-dessous) ; `null` = sans borne ; « 173 % et + » ou « 60° et + » en bout de barre |
| `displayAspects` | `Int`, 8 bits (N = 1 … NW = 128) | orientations dessinées ; 0 = toutes (pas de condition) |
| `displayZone` | `ZoneCondition?` | pays, massif ou zone de Croquis ; dedans ou dehors (§ 6) |
| `displaySeason` | `SeasonCondition?` | du jour J/M au jour J/M, chaque année (§ 7) |
| `displaySnowLine` | `Boolean` | condition « Neige du bulletin » : la limite basse d'altitude est l'enneigement du bulletin du jour, nord et sud (SnowBase Map, § 5.9) ; la bande d'altitude reste la valeur de repli sans bulletin |
| `bulletinOpacity` | `Boolean` | ligne « Selon le bulletin » de la fiche : le bulletin règle l'opacité du calque (IGN Pentes, § 5.9) ; ce n'est pas une condition d'affichage |

- ET reste la règle entre toutes les conditions. OU garde son seul sens d'aujourd'hui : « entière aux zooms de la
  plage ; aux autres zooms, seulement là où les autres conditions sont vraies ».
- `RangeLogic`, `displayMinElevation` et les autres champs ne changent pas. Une configuration enregistrée sans les
  nouveaux champs se lit comme avant (valeurs par défaut).
- **Degrés et pourcents** (Q2) : une pente est gardée en **millièmes de tangente**, un entier (700 = 70 % ≈ 35°), de
  0 à 1732 (60°). Le masque compare des tangentes (§ 3.4) et chaque unité retrouve l'entier qu'on y a tapé.
  - **Affichage** : en pourcents, les millièmes divisés par 10 ; en degrés, l'angle ; arrondis à l'entier le plus
    proche, une moitié vers le haut (577 → « 58 % », « 30° » ; 710 → « 71 % », « 35° »).
  - **Saisie** (aperçu `02-A-dialogue`, aide « 0 à 173 % » ou « 0 à 60° ») : un entier de l'unité du réglage, gardé
    exactement : p % → 10 × p ; d° → tan d arrondie au millième (35° → 700, 30° → 577). Un champ laissé tel quel
    garde la valeur (577, montré « 58 », reste 577). Changer d'unité ne change pas la valeur gardée, donc pas la
    carte : 71 % se lit « 35° » en degrés, puis de nouveau « 71 % ».
  - **Barre** : un pas de l'unité affichée, 1 % de 0 à 173 % ou 1° de 0 à 60° ; la poignée lâchée garde la valeur
    de son pas (70 % → 700, 35° → 700). Le bout de la barre, « 173 % et + » ou « 60° et + », veut dire sans borne
    (`null`), comme « 4800 m et + » pour l'altitude.
  - **Pente minimale de la couche de risque** (§ 5.6) : même règle, 577 par défaut (« 58 % », « 30° »).
  - **Pas le format du profil d'altitude.** `SlopeFormat` (`UnitFormats.kt`, profil d'une trace,
    `ElevationProfileView.kt`) écrit la pente d'un trajet : signée, puisqu'on y monte ou descend, et au dixième en
    degrés (« +9 % », « +5,4° »). Une pente de terrain n'a pas de sens de marche, et le relief, au pas de 30 m, ne la
    donne pas au dixième : elle s'écrit sans signe et en entier, comme on la saisit (« 9 % », « 5° » ; panneau,
    menu rapide § 4.5, bandeau, légendes). Un format à part, à côté de `SlopeFormat`, qui ne change pas.

### 4.2 Dans l'URL des tuiles

La requête d'aujourd'hui (`alt=1500,` ; `alt=,1200&whole=8,16`) reçoit des paramètres de plus, présents seulement
quand la condition existe :

| Paramètre | Exemple | Sens |
|---|---|---|
| `slope` | `slope=700,` ; `slope=,1000` | bande de pente en millièmes de tangente, la valeur gardée (700 = 70 % ≈ 35°, § 4.1), comme `alt` |
| `asp` | `asp=87` | orientations, 8 bits en hexadécimal (`87` = N, NE, E, NW) |
| `zone` | `zone=c:FRA,in` ; `zone=m:FR-03,out` ; `zone=f:<id>.<version>,in` | pays (ISO 3166 alpha-3), massif (id EAWS), forme (id et version de la forme) |
| `bra` | `bra=20261208T16` | édition des bulletins utilisée (la plus récente des massifs concernés) : un nouveau bulletin change l'URL et redessine |
| `snow` | `snow=1` | condition « Neige du bulletin » : limite basse d'altitude = enneigement du bulletin (nord / sud) |
| `bop` | `bop=75,55,30` | opacité selon le bulletin, en % : versants signalés dans la bande du niveau le plus fort, dans l'autre bande, ailleurs |
| `pal`, `min` | `pal=B&min=577` | couche de risque seulement : jeu de couleurs, pente minimale (millièmes de tangente, § 4.1) |

La saison n'est pas dans l'URL : elle allume ou éteint le calque dans le style (§ 7). Lecture et écriture : comme
`ElevationMask.parse` aujourd'hui (paramètre mal formé = requête rejetée, tuile entière ; testé).

### 4.3 Tri rapide d'une tuile

Avant tout calcul par pixel, chaque condition dit **aucune**, **toute** ou **en partie** pour la tuile :

- altitude : comme aujourd'hui (étendue des altitudes sous la tuile) ;
- pente : tangentes minimale et maximale du gradient sous la tuile (fenêtre déjà calculée) : aucune si la plus forte
  est sous la borne basse, toute si la plus faible est au-dessus et sous la borne haute ;
- orientation : toute seulement sans condition d'orientation, sinon en partie ;
- zone : la forme ne touche pas la tuile et son centre est dehors → aucune (dedans) ; dedans sans bord qui traverse →
  toute (§ 6.3).

Une condition « aucune » suffit : réponse vide (404, comme une tuile hors de la bande d'altitude), **et la tuile de
la carte n'est ni lue ni téléchargée** : une carte suisse limitée à la Suisse ne télécharge rien au-dessus de la France.
Toutes « toute » : la tuile telle quelle. Sinon, découpe.

### 4.4 Le panneau (Q1)

Aperçus `02` à `04` de `docs/previews/p41-pente-zone/`, dessinés sur la capture du panneau réel. Recommandé :
**variante A**, « Ajouter une condition ».

- Le panneau d'aujourd'hui garde ses deux lignes Zoom et Altitude, telles quelles (pastilles « dès 13 »,
  « toutes », « dès 1550 m », barres de 0 à 20 et de 0 à « 4800 m et + », repère brun du centre). Sous elles,
  une ligne par condition ajoutée, avec ✕ pour la retirer ; en bas, « Ajouter une condition » ouvre un menu ancré sur
  le bouton : Pente (« de 0° à 60° et + ») · Orientation (« les 8 versants ») · Zone (« pays, massif ou zone de
  Croquis ») · Saison (« d'une date à l'autre ») · Neige du bulletin (« au-dessus de la limite du jour », seulement
  si les bulletins sont réglés, § 5.3) (aperçu `02-A-ajout`).
- **Pente** : pastille en gras « dès 35° » (toucher = dialogue de saisie sur le modèle de « Zoom du calque », aperçu
  `02-A-dialogue`), barre à deux poignées de 0 à « 60° et + » par pas de 1°, repère brun à la pente du centre
  (« centre 35° ») ; en pourcents quand le réglage « Unité de pente » est sur Pourcents, son défaut : « dès 70 % »,
  barre de 0 à « 173 % et + » par pas de 1 % (Q2, règle d'arrondi au § 4.1, aperçus `02-A-pourcents` et
  `02-A-dialogue`) ; phrase « Pentes adoucies en dessous du zoom 12 » sous le zoom 12.
- **Orientation** : rose de 8 secteurs à toucher (allumé = dessiné), lettres de l'application N, NE, E, SE, S, SW, W,
  NW (Q14, aperçu `18`) ; pastille « NW à E » (secteurs voisins) ou la liste (« N, S »).
- **Zone** : pastille (« Suisse », « Hors de Suisse », « Mont-Blanc », « Croquis du 8 déc. · zone 1 ») ; toucher ouvre
  la feuille « Zone du calque » (§ 6.1).
- **Saison** : pastille (« 1 déc. au 30 avr. ») ; toucher ouvre le dialogue « Saison du calque » (§ 7).
- **ET / OU et la phrase** : comme aujourd'hui, seulement quand la plage de zoom **et** une autre condition sont
  réglées. La phrase énumère toutes les conditions : « Visible à partir du zoom 13, sur les pentes dès 35° des
  versants NW à E seulement. » (ET) ; avec OU, la forme d'aujourd'hui (« Entière … ; aux autres zooms, … seulement. »).
- **Ligne de la fiche du calque** (« Conditions d'affichage », sous-titre d'aujourd'hui « À partir du zoom 13 · toutes
  altitudes ») : les conditions dans l'ordre du panneau, coupées par « … » : « À partir du zoom 13 · pentes dès 35° ·
  NW à E… ».
- **Liste des calques** (« Cartes et calques ») : les noms seuls, comme aujourd'hui ; le favori modifié devient
  « Rando Hiver (modifié) » avec la puce en pointillé, « Ajoutée depuis le favori » sous la carte ajoutée et
  « Mettre à jour / + Nouveau… », comme aujourd'hui (aperçu `15-calques-A-modifie`, capture
  `cartes-et-calques-rando-hiver-modifie`).

### 4.5 Menu rapide du centre (Q15)

Aperçus `19` (sur la capture `menu-point-central`) : la ligne d'altitude du menu qui s'ouvre en touchant l'anneau du
centre (`CenterQuickMenu`) reçoit la pente et le versant tirés du même relief : « 1844 m · pente 9 % S · relief »
(« pente 5° S » en degrés : sans signe et en entier, pas au format du profil d'altitude, § 4.1) ; le format « DD ▾ »
et le reste du menu ne changent pas. Aucun coût hors de l'ouverture du menu.

## 5. Le bulletin d'avalanche

### 5.1 Ce que contient un bulletin de Météo-France (XML)

Sources : client Python `faizpuru/meteofrance-montagne` (lecture du XML) et travaux de camptocamp (Yéti, conversion
en CAAML v6). **La description officielle du format** (`descriptif_bulletinrisqueavalanche_formatxml_20231026_309.pdf`)
**n'a pas pu être lue** (domaine fermé à la session) : noms à vérifier sur elle avant le code (P41.1.4).

| Élément / attribut | Sens retenu |
|---|---|
| racine : `ID`, `MASSIF`, `DATEBULLETIN`, `DATEECHEANCE`, `DATEVALIDITE`, `DATEDIFFUSION`, `AMENDEMENT` | massif (1 à 74, ids EAWS `FR-01` à `FR-74`), dates en heure légale française sans décalage, bulletin modifié |
| `CARTOUCHERISQUE/RISQUE` : `RISQUE1`, `EVOLURISQUE1`, `LOC1`, `RISQUE2`, `EVOLURISQUE2`, `LOC2`, `ALTITUDE`, `RISQUEMAXI`, `COMMENTAIRE`, `RISQUEMAXIJ2`, `DATE_RISQUE_J2` | niveaux 1 à 5 (vide = pas de risque donné) ; deux zones : séparées par l'altitude `ALTITUDE` (m), ou par le versant (`LOC` « S » / « N », « E » / « O ») ; évolution dans la journée ; risque maximal ; tendance du lendemain |
| `CARTOUCHERISQUE/PENTE` : `N`, `NE`, `E`, `SE`, `S`, `SW`, `W`, `NW` (« true » / « false »), `COMMENTAIRE` | orientations les plus dangereuses |
| `CARTOUCHERISQUE` : `NATUREL`, `ACCIDENTEL`, `RESUME`, `AVIS` | textes ; `AVIS` vide ou « fort / très fort risque d'avalanche » |
| `STABILITE` (`TITRE`, `TEXTE`, `SitAvalTyp` `SAT1`, `SAT2`), `QUALITE` | stabilité du manteau, situations avalancheuses typiques (codes 1 à 6) |
| `ENNEIGEMENT` : `LimiteNord`, `LimiteSud`, `NIVEAU` (`ALTI`, `N`, `S`) | limite de l'enneigement (m ; −1 sans manteau continu, à vérifier), hauteurs de neige par altitude |
| `NEIGEFRAICHE`, `METEO` (vent, isotherme 0 °C, pluie-neige), `BSH` (7 derniers jours) | pour la fiche seulement |

### 5.2 Accès : l'API « Données Publiques BRA » (DPBRA)

- Base `https://public-api.meteofrance.fr/public/DPBRA/v1` ; `GET /liste-massifs` (massifs, GeoJSON avec `code`,
  `title`, départements, géométrie) ; `GET /massif/BRA?id-massif=<n>&format=xml` ; images
  `GET /massif/image/<rose-pentes|montagne-risques|montagne-enneigement|graphe-neige-fraiche|apercu-meteo|sept-derniers-jours>?id-massif=<n>`.
- **Clé d'API** dans l'en-tête `apikey`, gratuite, après création d'un compte et abonnement à « Données Publiques
  BRA » sur `portail-api.meteofrance.fr` (une clé d'API, pas un jeton OAuth2 qui expire au bout d'une heure).
  Réponses : 401 clé invalide ; 403 clé valide sans abonnement (code 900908) ; 404 ou un seul élément `<message>` hors
  saison.
- Bulletins de début novembre à fin mai, chaque jour ; le bulletin publié vers 16 h vaut déjà pour le lendemain
  (constat de camptocamp). Limite d'appels annoncée : 100 par minute (data.gouv.fr) ou 50 (autre source) : non
  vérifiée, l'application en reste très loin (§ 5.4).
- Licence des données : Licence Ouverte 2.0 annoncée pour l'archive des bulletins sur data.gouv.fr ; conditions de
  l'API elle-même non lues (portail fermé à la session). Mention « Bulletin : Météo-France » partout où il s'affiche.

### 5.3 La clé : celle de l'utilisateur (Q9)

Aucune clé de Météo-France dans le dépôt, aucun serveur de ToolMap entre l'utilisateur et Météo-France : chacun
saisit **sa** clé, comme celle d'une carte du catalogue qui en demande une.

- Onglet **« Avalanche »** des Réglages, entre Alertes et Stockage, avec la barre d'état et les onglets des autres
  pages (aperçu `07`) : interrupteur « Bulletins d'avalanche » ; « Source » (« Météo-France · massifs français ») ;
  « Clé d'API Météo-France » avec les étapes en sous-titre (« Gratuite : un compte sur portail-api.meteofrance.fr,
  l'abonnement « Données Publiques BRA », puis la clé ici. Elle reste sur ce téléphone. »), champ masqué « Clé » et
  bouton « Vérifier » (`/liste-massifs` : « Valable · vérifiée le 8 déc. à 16:12 », « Clé refusée », « Abonnement
  manquant ») ; « Télécharger chaque jour » (bulletins des massifs des zones hors ligne, vers 16:30) ; « Garder »
  (7 jours) ; « Autres pays » grisé (2e étape, § 5.8). Variantes de Q9 sans clé : aperçus `07-Q9B-camptocamp` et
  `07-Q9C-relais`.
- Rangée avec les clés de carte : sauvegardée et restaurée comme elles, jamais dans un journal ni un ticket
  (`ProblemScrubber`), jamais envoyée avec un favori partagé.
- Sans clé : la couche de risque, la ligne « Selon le bulletin » et la condition « Neige du bulletin » restent
  proposées ; les activer mène d'abord à Réglages ▸ Avalanche (depuis la première activation, aperçu `16`, ou le
  bandeau « clé absente »).

### 5.4 Quand l'application télécharge

- À l'ouverture de la carte et au retour au premier plan, si une couche suit le bulletin, pour les massifs visibles
  et ceux des favoris qui en ont : un bulletin est redemandé s'il est plus vieux que la prochaine publication attendue
  (16 h) ; jamais plus d'une demande par massif toutes les 10 minutes de 15 h 30 à 18 h 30, toutes les heures sinon
  (les durées de camptocamp).
- Avec « Télécharger une zone… » (hors ligne) : les bulletins des massifs de la zone (quelques Ko).
- Hors saison : une seule demande par jour, qui ne trouve rien ; la couche dit « Pas de bulletin (hors saison) ».

### 5.5 Stockage, expiration

- Dossier `bulletins/` : le XML reçu tel quel et la date de réception, par massif ; gardé 7 jours pour la fiche
  (« Bulletin d'hier »), jamais utilisé sur la carte après sa fin de validité. Pas dans les sauvegardes (se
  retélécharge, périme vite).
- Fin de validité : `DATEVALIDITE` / `DATEECHEANCE` du bulletin (à confirmer sur la description officielle). Passée
  cette heure, la couche ne colore plus le massif : pentes de 30° et plus en gris uni et bandeau gris « Bulletin du
  7 déc. expiré » (aperçu `06-sans-bulletin`, § 5.11).
  Un bulletin modifié (`AMENDEMENT`) remplace le précédent.

### 5.6 La couche « Risque d'avalanche »

- Une carte intégrée (type « risque »), dans « Cartes disponibles ▸ Calques », groupe nouveau **« Calculées par
  ToolMap »** (crédit sur deux lignes, une par source : « Bulletins : Météo-France » et « Relief : Mapzen, AWS
  Terrain Tiles » ; pas de taille, la couche ne se télécharge pas ; carte « Risque d'avalanche », « Zooms 0 à 20 »,
  « Calculée sur le téléphone » ; aperçu `17`), sans serveur : ses tuiles sont dessinées par
  l'intercepteur à partir des altitudes et des bulletins (`https://tiles.toolmap.local/bera/{z}/{x}/{y}?bra=…&pal=B&min=577`).
  Elle ne se télécharge pas ; seuls les altitudes et les bulletins se gardent hors ligne.
- Par pixel, dès le zoom 12 :
  1. le massif du pixel (contours EAWS, § 5.7) donne le bulletin ; aucun bulletin valable → pentes de 30° et plus en **gris
     uni** (aperçu `06-sans-bulletin` ; pas de hachures : elles veulent dire « Interdit » dans Croquis) ;
  2. le niveau : `RISQUE1` au-dessus de `ALTITUDE`, `RISQUE2` en dessous ; bulletin séparé par versant (`LOC` N / S
     ou E / O) : moitié nord = NW, N, NE ; moitié sud = SE, S, SW ; E et W prennent le plus fort des deux (prudence ;
     à revoir avec la description officielle) ; évolution dans la journée (`EVOLURISQUE`) : **le plus fort de la
     journée** sur la carte, le détail dans le bulletin (Q5, aperçus `06-bulletin`, `05-Q5B-heure` et `05-Q5C-matin`
     pour les variantes) ;
  3. pente de 30° et plus (Q4) : couleur du niveau ; opacité forte (78 %) sur les orientations de `PENTE`, pâle (30 %)
     sur les autres ; pentes de moins de 30° : rien.
- Sous le zoom 12 : chaque massif teinté de la couleur de son niveau maximal à 25 %, son chiffre en son centre, là où
  ni le bandeau ni + − ⇄ ne le cachent ; le bandeau reste et dit le bulletin du massif du centre. Massifs voisins et
  frontière : aperçu `10`, au zoom 11 (capture `rando-hiver-z11-chamonix`).
- Toucher un massif sur la carte (couche affichée) ouvre le bulletin (aperçu `06-bulletin`).
- **« Détails »**, l'action du bandeau, ouvre le bulletin du massif du centre (aperçu `06-bulletin`), comme toucher
  ce massif ou la ligne « Bulletin du Mont-Blanc » de la fiche de la couche. Dans le bulletin, ← revient d'où l'on
  vient : à la carte s'il a été ouvert par « Détails » ou par un massif, à la fiche s'il l'a été par sa ligne. Rien à
  voir avec « Plus ▸ Détails » de la fiche, qui garde son sens d'aujourd'hui (les détails de la carte).
- **Onglets de la barre du bas** pendant le bulletin : ouvert depuis la carte (« Détails », un massif), il n'en
  allume aucun (aperçu `06-bulletin`) ; aujourd'hui Cartes ne s'allume que pendant la liste et les fiches
  (`MapBottomBar`, `mapsOpen = mapsPage == MapsPage.ROOT`), et le bulletin n'en est pas une page. Ouvert depuis la
  fiche, il passe par-dessus elle : Cartes reste allumé, et ← ramène à la fiche.
- **Légende** : un bandeau **sous les trois pastilles** (haut à 128,4 dp), à la place et dans le style du bandeau
  d'alerte (« Arrivée … Compris », capture `alerte-bandeau`) : « Risque d'avalanche · Mont-Blanc », les chiffres 1 à 5
  (ceux du massif cerclés), « 3 au-dessus de 2200 m, 2 en dessous · surtout NW à E », « Météo-France, 8 déc. à 16:00 ·
  Pentes de 58 % et plus. Une pente sans couleur n'est pas sûre. » (« 30° » en degrés), action « Détails ». + − ⇄ et
  le bas de la carte restent libres (aperçus `05`).
- **Hauteur du bandeau** : il commence toujours à 128,4 dp, 8 dp sous la troisième pastille (qui finit à 120,4 dp),
  l'écart de la pile du haut (`CHROME_GAP`, `MapChromeLayout.kt`) ; sa hauteur suit son texte : le titre, les chiffres
  quand il y en a, puis ses lignes, chacune sur une ou deux lignes selon sa longueur. Dans les aperçus : 127 dp pour
  la légende de la couche (128,4 à 255,4 dp : `05-A`, `05-B`, `05-C`, `05-Q4B`, `06-bulletin`, `06-fiche-risque`,
  `08-B-ign-niveaux`, `10-massifs`, `15-calques-B`, `15-calques-A-modifie`, `20-nuit`, `20-sombre`) ; 129 dp pour
  celui d'IGN Pentes selon le bulletin (128,4 à 257,4 dp : `08-ign-bulletin`, `15-calques-A`, `15-fiche`) ; 147 et 165
  dp quand le niveau change dans la journée (`05-Q5B-heure`, `05-Q5C-matin`) ; 99 et 101 dp sans chiffres
  (`05-E-couleurs`, `06-sans-bulletin`). Au moins le titre et une ligne (61 dp) ; au plus 170 dp (bas à 298,4 dp) :
  au-delà, la dernière ligne se coupe par « … » et le bulletin (« Détails ») la donne en entier.
- **Le bandeau et les feuilles** : une feuille du bas (bulletin, fiche, « Cartes et calques ») se dessine par-dessus
  le haut de la carte, comme aujourd'hui (`MapScreen.kt` compose `MapsRootPanel` après `MapTopChrome`, et la hauteur
  d'une feuille ne dépend pas des bandeaux) ; aucune ne déplace le bandeau. Une feuille dont le haut reste sous le
  bandeau le laisse voir en entier (feuille du bulletin, haut à 370 dp : `06-bulletin` ; liste de « Rando Hiver »,
  327,6 dp : `15-calques-A`, comme la capture ; 271,6 dp : `15-calques-B`). Une feuille qui monte plus haut se dessine
  par-dessus lui et n'en laisse voir que le haut (fiche de la couche, 183 dp : `06-fiche-risque` ; liste de « Rando
  Hiver (modifié) », 213,7 dp : `15-calques-A-modifie`, une ligne de 56 dp plus haut que la liste de la capture
  `cartes-et-calques-rando-hiver-modifie`, à 269,3 dp ; fiche d'IGN Pentes, 251 dp : `15-fiche`) ; il revient en
  entier quand elle se ferme. Le bord de la feuille peut couper une ligne du bandeau : dans `15-calques-A-modifie`, il
  passe juste sous le haut des lettres de sa quatrième ligne, qui dépasse d'un fil (1 dp environ dans l'image, haut
  des accents et des capitales ; un peu moins dans l'application, où la feuille s'arrête à 213,3 dp). Le bandeau
  n'est ni raccourci ni recoupé à une ligne entière, comme aujourd'hui ce qu'une feuille couvre en haut de la carte.
- **Un seul bandeau** : la couche de risque et IGN Pentes « selon le bulletin » (§ 5.9) ont chacune le leur ; quand
  les deux sont affichées, seul se montre celui de la plus haute des deux dans la pile (`15-calques-B` : la couche
  de risque) ; l'autre revient si elle se cache.
- **Couleurs du bandeau** : celles du thème, comme le bandeau d'alerte (`FollowHud.kt` : `MapPill` sur
  `secondaryContainer`, texte `onSurface`, action en `primary`, `Theme.kt`). Thème clair : fond #D3EEEC, titre et
  ligne du niveau #122027, ligne de la source #506169 (`onSurfaceVariant`), « Détails » #163A4A (aperçus `05`) ;
  thème sombre : fond #0E4F4B, titre et ligne du niveau #DDE7EA, source #A9BAC1, « Détails » #7FD6D1 (aperçu
  `20-sombre`) ; sans bulletin valable, fond #E2ECEF (`surfaceVariant`, aperçu `06-sans-bulletin`).
- **Thème sombre et mode nuit** : en thème sombre, le bandeau prend les couleurs du thème sombre (ci-dessus, aperçu
  `20-sombre`) ; sous Menu ▸ Mode nuit, la couche s'assombrit avec les autres cartes, la légende non
  (aperçu `20-nuit`).
- **Fiche de la couche** (aperçu `06-fiche-risque`) : comme la fiche d'un calque, avec le jeu de couleurs (Q3) et,
  selon Q4, la pente minimale (« 58 % » par défaut, de 47 % à 70 % ; en degrés 30°, de 25° à 35°). Séparateurs de
  la fiche d'aujourd'hui (capture `fiche-ign-pentes`) : d'un bord à l'autre de la carte au-dessus du premier bloc
  de lignes et sous l'opacité, à 16 dp du bord entre deux lignes d'un même bloc.

### 5.7 Contours des massifs

- **Régions EAWS** (`gitlab.com/eaws/eaws-regions`, **CC0 1.0**) : les massifs de Météo-France y sont `FR-01` à
  `FR-74` (les mêmes numéros que l'API) ; aussi la Suisse (`CH-…`), l'Italie (`IT-…`), l'Autriche, l'Allemagne…
- Poids, coordonnées au millionième de degré en différences, compressées : France 1 913 points → **10 Ko** ; Suisse
  5 527 points → 31 Ko ; Vallée d'Aoste 3 112 points → 15 Ko. Les massifs français sont mis **dans l'APK** ; ceux des
  autres pays arrivent avec leur source de bulletins (§ 5.8).
- Garder seulement les contours en vigueur (les fichiers ont aussi les anciens, `start_date` / `end_date`).
- Les contours EAWS sont simples (63 points pour le massif du Mont-Blanc) : la limite entre deux massifs peut passer à
  quelques centaines de mètres de la vraie ; deux bulletins voisins se touchent sans trou ni recouvrement.

### 5.8 Autres pays (après la France)

Services EAWS publiant du **CAAML v6** (JSON), sans clé, relevés par camptocamp : Suisse (SLF,
`aws.slf.ch/api/bulletin/caaml/{lang}/json`), Euregio Tyrol – Haut-Adige – Trentin (`static.avalanche.report`,
CC BY 4.0), Autriche et Bavière (`static.lawinen-warnung.eu`), Italie AINEVA (`bollettini.aineva.it`), Val d'Aran
(`static.lauegi.report`). Même modèle une fois lu (niveau par bande d'altitude, orientations, problèmes). Tâche à part
(P41.1.9), licences de chaque service à lire avant.

### 5.9 Le bulletin sur les calques de l'utilisateur

- **IGN Pentes « selon le bulletin »** (Q6, aperçus `08-ign-bulletin` et `15-fiche`) : une ligne nouvelle de sa
  fiche, « Selon le bulletin » avec un interrupteur, sous l'opacité qu'elle fait varier (`bulletinOpacity`). La couche
  garde **ses** couleurs (classes de pente de l'IGN : 58-70 %, 70-84 %, 84-100 %, 100 % et + en pourcents, l'unité
  par défaut ; 30-35°, 35-40°, 40-45°, 45° et + en degrés ; la légende de son bandeau suit l'unité de pente, Q2) ; le
  bulletin règle son opacité : **75 %** sur les versants signalés dans la bande d'altitude du niveau le plus fort,
  **55 %** sur ces versants dans l'autre bande, **30 %** (l'opacité d'aujourd'hui) ailleurs. Les couleurs de l'IGN
  gardent leur sens (la pente) et le niveau n'est que dans le bandeau « IGN Pentes · bulletin Mont-Blanc », à la
  même place que celui de la couche de risque et selon les mêmes règles (§ 5.6) : les quatre classes, puis
  « Opacité : 75 % sur les versants NW à E au-dessus de 2200 m (niveau 3), 55 % en dessous ; 30 % ailleurs », puis
  « Météo-France, 8 déc. à 16:00 · les couleurs disent la pente ». La ligne nomme l'opacité, comme la fiche
  (« Opacité … 30 % ») : en pourcents, ses 75 %, 55 % et 30 % ne doivent pas se lire comme des pentes. Dans la
  fiche, la ligne « Selon le bulletin » dit de même « Opacité 75 % ou 55 % sur les versants du bulletin, 30 %
  ailleurs ». Recolorer IGN Pentes aux couleurs du niveau (`08-B`) donnerait
  deux sens aux mêmes couleurs : déconseillé.
- **SnowBase Map « Neige du bulletin »** (Q7, aperçus `09`) : une condition de plus du panneau
  (`displaySnowLine`) : versants NW, N, NE au-dessus de `LimiteNord`, versants SE, S, SW au-dessus de `LimiteSud`, E
  et W à mi-chemin, terrain plat à la plus haute des deux. Le « dès 1550 m » de « Rando Hiver » reste dans la ligne
  Altitude et reprend sans bulletin valable.
- Recolorer la **Pistes Layer** d'OpenSnowMap selon le risque : retiré (les pistes des domaines sont sécurisées, les
  colorer ferait croire le contraire).
- **Favori « Rando Hiver »** (Q8, aperçus `15-calques-A`, `15-calques-A-modifie` et `15-calques-B`) : IGN Pentes et SnowBase Map y suivent le
  bulletin dès que les bulletins sont réglés, et reviennent aux réglages d'aujourd'hui sinon. La couche de risque
  s'ajoute à la main (le favori devient « Rando Hiver (modifié) ») ; variante B : elle est dans le favori fourni
  (six cartes).

### 5.10 Les couleurs (Q3)

Aperçus `05-A`, `05-B`, `05-C`, `05-E` et `08-ign-bulletin` (D), même lieu (« Rando Hiver » au zoom 14), même
bulletin d'exemple (niveau 3 au-dessus de 2200 m, 2 en dessous, NW à E).

| Jeu | Niveaux 1 → 5 | Pour | Contre |
|---|---|---|---|
| **B, recommandé** : échelle chaude, sans vert | crème `#FFECA0`, jaune `#FFCE40`, orange `#FF8800`, rouge `#D62418`, violet sombre `#601050` | aucun vert, donc rien qui dise « vas-y » ; clarté décroissante du 1 au 5, lisible par les daltoniens et en gris ; 2, 3, 4 proches de l'échelle européenne | le 1 et le 5 ne sont pas ceux du bulletin |
| A : échelle européenne (EAWS) | vert-jaune `#CCFF66`, jaune `#FFFF00`, orange `#FF9900`, rouge `#FF0000`, damier rouge et noir | les couleurs du bulletin et des pictogrammes de Météo-France | le 1 est vert : lu comme « sans danger » ; le jaune pur se voit mal sur un fond enneigé |
| C : une seule couleur | rouge, opacité 18 % → 86 % | rien à apprendre ; jamais vert | niveaux voisins difficiles à distinguer |
| D : IGN Pentes selon le bulletin | couleurs de pente de l'IGN | voir § 5.9 : c'est la réponse à « adapter IGN pente » | ne dit pas le niveau sur la carte |
| E : méthode de réduction | rouge seul, là où la pente dépasse la limite du niveau (2 : 40°, 3 : 35°, 4 : 30°, 5° de plus hors des orientations signalées) | simple | **déconseillé** : tout ce qui n'est pas rouge paraît permis ; ToolMap ne doit pas faire la méthode à la place de l'utilisateur |

Dans tous les jeux : bandeau sous les pastilles avec les chiffres 1 à 5 (§ 5.6), date et heure du bulletin en HH:mm,
phrase « Pentes de 58 % et plus » (« 30° » en degrés) ; les noms des niveaux (faible, limité, marqué, fort, très fort)
dans le bulletin.

**Les cases des niveaux** (34 × 19 dp dans le bandeau, 30 × 22 dp dans la feuille du bulletin, les deux seuls
endroits qui en dessinent : la fiche de la couche donne les niveaux en texte, sur sa ligne Bulletin ; planche
`05-cases` : chaque niveau des échelles B, A et C, au bulletin puis absent, en clair et en sombre) :

- un niveau du bulletin : sa couleur pleine, cerclée de 2 dp dans la couleur du texte du bandeau (#122027 en
  clair, #DDE7EA en sombre ; en sombre, cet anneau détache aussi les cases sombres, comme le 5 de B, à 1,33:1 sur le
  bandeau). Son chiffre : #122027 s'il fait 4,5:1 au moins sur la case, sinon blanc, sinon noir. Donc #122027 sur
  le 1, le 2 et le 3 de chaque échelle et sur le 4 de C (5,01:1) ; blanc sur le 4 et le 5 de B (5,09:1 et 12,45:1 ;
  #122027 ne fait que 3,27:1 sur le 4) ; noir sur le 4 rouge de A (5,25:1 ; #122027 4,16:1, blanc 4,00:1) et sur le
  5 de C (4,87:1 ; #122027 3,86:1, blanc 4,31:1). Sur le damier rouge et noir du 5 de A, aucune couleur ne fait
  4,5:1 à la fois sur le rouge et sur le noir : chiffre blanc cerné de 1 dp de noir (blanc 4,00:1 sur le rouge, et
  le noir de son cerne 5,25:1) ;
- un niveau absent du bulletin, dans les deux thèmes : **sa couleur mêlée à 62 % de blanc** (fond pâli, teinte
  gardée), un filet de 1 dp noir à 12 %, son chiffre #122027. Échelle B : #FFF8DB, #FFECB6, #FFD29E, #EFACA7, #C3A4BC ;
  le 1 reste crème, sans vert. Échelle A : le damier du 5 devient rose et gris (#FF9E9E, #9E9E9E). Chiffre lisible
  partout : 6,21:1 au moins (sur ce gris), 7,42:1 avec les couleurs de B. Sur le bandeau sombre (#0E4F4B), chaque
  case pâlie se voit : 4,18:1 au moins pour B, 5,38:1 pour C, 4,75:1 pour A hors du gris de son damier, qui fait
  3,50:1. Sur le bandeau clair (#D3EEEC), elle s'en distingue à peine : 1,01 à 1,84:1, 2,20:1 pour ce gris, 1,16:1
  pour le filet du 1 de B ; ce sont son filet et son chiffre qui la montrent. Mêler la couleur au fond sombre à la
  place du blanc lui faisait perdre sa teinte et sa visibilité (1,06:1 pour le 4 : version précédente des aperçus) ;
- c'est l'anneau, pas la couleur, qui dit quels niveaux sont au bulletin : pâlie, une case prend la clarté d'un
  niveau plus bas, présent peut-être, et parfois sa couleur. Échelle C (une seule teinte) : le 3 et le 5 absents ont
  la couleur du 1 et du 2 présents (écart CIEDE2000 de 0,3 : la même à l'œil), le 2 et le 4 absents en sont proches
  (écart de 4,2 à 5,2) ; échelle B : le 2 absent a presque la couleur du 1 présent (#FFECB6 et #FFECA0, écart 4,5) ;
  échelle A : la clarté seulement, la teinte reste autre (écart de 10,8 au moins) : le 4 et le 5 absents (rose
  #FF9E9E) ont la clarté du 3 présent (orange #FF9900, 1,08:1), le 2 absent (#FFFF9E) celle du 1 présent (#CCFF66,
  1,11:1), le 1 absent (#ECFFC5) celle du 2 présent (#FFFF00, 1,01:1) ;
- sous les variantes B et C de la question 5 (le niveau de l'heure, le niveau du matin), l'anneau garde ce sens :
  les niveaux du bulletin du jour sont cerclés, 2 et 3, même quand la carte ne dessine encore que le 2 ; la ligne du
  bandeau dit quand le 3 vient (« 2 ce matin · 3 dès 12:00 au-dessus de 2200 m »).

### 5.11 Ce que l'application dit (jamais un feu vert)

Textes soumis à la question 13. Chaque pente suit Réglages ▸ Unités ▸ Unité de pente (Q2) : en pourcents par
défaut (« 58 % »), en degrés sinon (« 30° »).

- Bandeau de la couche, affiché tant qu'elle l'est (une feuille qui monte plus haut que lui se dessine par-dessus,
  § 5.6) :
  « Météo-France, 8 déc. à 16:00 · Pentes de 58 % et plus. Une pente sans couleur n'est pas sûre. » (en degrés :
  « Pentes de 30° et plus. »)
- Première activation (interrupteur du catalogue), une seule fois, dialogue centré « Risque d'avalanche » : « Cette
  couche colore les pentes de **58 % et plus** (en degrés : 30° et plus) selon le bulletin de Météo-France de leur
  massif et de leur altitude. » ; « Une
  pente sans couleur **n'est pas sûre** : le bulletin ne voit ni les plaques locales ni la neige du jour, et le relief
  est calculé au pas de 30 m. » ; « Lisez le bulletin complet avant de partir. » ; boutons « Annuler » et
  « Afficher » (aperçu `16`).
- Pas de vert, pas de mot « sûr », « autorisé », « OK » ; pas de couleur sous 30°.
- Bulletin absent, expiré, hors saison, massif sans bulletin : pentes de 30° et plus en gris uni et un bandeau gris :
  « Bulletin du 7 déc. expiré » ; « Pentes de 58 % et plus en gris : aucun niveau sans bulletin valable. » (en
  degrés : « Pentes de 30° et plus en gris ») ;
  « Connectez-vous pour le mettre à jour. » ; action « Réessayer » (aperçu `06-sans-bulletin`). Jamais l'absence de
  couleur.

## 6. Zones (N2)

### 6.1 Trois sortes de zones (Q10)

Aperçus `12-zone-pays`, `12-zone-massif` et `13-zone-forme`. La ligne Zone du panneau ouvre la feuille **« Zone du
calque »** à la place du panneau (← revient aux conditions, ✕ ferme) ; elle s'applique tout de suite, comme le
panneau : pas d'Annuler / OK.

- En haut, **Dedans | Dehors** (« appliqué tout de suite ») : « Seulement en Suisse » ou « Partout sauf en Suisse ».
- Onglet **Pays** : « Rechercher un pays », cases à cocher (plusieurs pays possibles) ; en bas « Contours des pays :
  © contributeurs OpenStreetMap (ODbL) », la forme que l'application écrit déjà (`strings.xml`).
- Onglet **Massif** : « Rechercher un massif », massifs des bulletins groupés par service (« France · Météo-France » ;
  « Suisse · SLF (2e étape) » grisé jusqu'à P41.1.9) ; en bas « Contours des massifs : EAWS (CC0) ».
- Onglet **Croquis** : les zones tracées avec l'outil Forme ▸ Zone de Traces ▸ Croquis (« Croquis du 8 déc. · zone 1 »,
  sous-titre : le motif et la couleur comme Croquis les écrit, et le nombre de points : « Contour bleu · 6 points »,
  « Hachures rouges : Interdit · 9 points »), une seule à la fois ; le contour s'affiche avec son motif tant que la
  feuille est ouverte. La condition garde l'id **et une copie** du contour : une
  zone supprimée de Croquis ou partagée avec un favori garde son effet.
- Un éditeur de forme propre au panneau : retiré (il referait l'outil Forme de Croquis).

### 6.2 Contours des pays (Q11)

| Choix | Licence | Précision | Poids (compressé, mesuré) |
|---|---|---|---|
| **Pays du monde à 100 m, dérivés d'OpenStreetMap** (paquet `@geo-maps/countries-maritime-100m`), **recommandé** | ODbL 1.0 : « © contributeurs OpenStreetMap (ODbL) » (la forme de `strings.xml`) dans « À propos » et sous l'onglet Pays, contours fournis sous la même licence | ≈ 100 m | Europe 95 721 points → 345 Ko ; monde 558 039 points → 2,0 Mo ; France 49 Ko (outre-mer compris), Suisse 8 Ko, Italie 14 Ko |
| Natural Earth 1:10 000 000 (`world-atlas`) | domaine public | ≈ 1 km : une carte nationale peut déborder ou manquer d'un kilomètre près d'une frontière | ≈ 1 Mo pour le monde (non mesuré en binaire) |
| Massifs et formes seulement, pas de pays (aperçu `12-Q11D-sans-pays` : une frontière se trace à la main dans Croquis) | — | — | 0 |

Recommandé : le monde à 100 m dans l'APK (2 Mo, ≈ 2,4 % d'un APK de 85 Mo), sans téléchargement ni serveur. Une erreur
de 100 m vaut 15 pixels au zoom 14 : sur une frontière de crête, on peut voir la carte voisine sur une bande étroite.
La partie maritime des pays (eaux territoriales) est sans effet en montagne.

### 6.3 Le calcul

- Le contour choisi est découpé une fois en **cases de zoom 8** (≈ 100 km) à sa première utilisation ; les morceaux
  sont gardés en mémoire.
- Tuile de carte : le morceau de sa case est découpé au carré de la tuile (Sutherland–Hodgman), puis rempli par
  balayage (règle pair-impair, quatre sous-rangées par rangée de pixels, couverture horizontale exacte) : bord lissé
  sur un pixel.
- Tri rapide : aucun bord dans la tuile → dedans ou dehors entier (un test de point) ; seules les tuiles traversées par
  la frontière sont découpées.
- Mesure (Java, tuile de zoom 14 traversée par la frontière franco-suisse au col de Balme) : découpe des 225 points de
  la case de zoom 8 en 0,005 ms, remplissage en **0,08 ms**. Négligeable devant la lecture d'une tuile ; pas besoin du
  moteur natif (le masque obtenu passe par `applyAlphas`, déjà natif).

### 6.4 L'exemple Chamonix–Zermatt

Aperçus `11` (fonds dessinés d'après le relief). L'exemple **suppose deux cartes ajoutées par l'utilisateur** :
« Cartes disponibles » n'a ni carte suisse ni carte italienne ; il faut une carte suisse ajoutée du « Catalogue en
ligne » (Swisstopo) et une carte italienne importée (.aqx), au-dessus d'IGN SCAN 25 Touristique. Avec une zone
« Suisse » sur la carte suisse et « Italie » sur l'italienne, chaque carte s'arrête à sa frontière et la carte du
dessous apparaît ailleurs ; rien n'est téléchargé hors de son pays (§ 4.3). Aujourd'hui, la carte du dessus couvre
les autres partout où elle a des tuiles.

## 7. Saison (Q12)

Aperçus `14-saison` (A, recommandé), `14-B-mois`, `14-C-prereglages`. La ligne Saison ouvre le dialogue « Saison du
calque » sur le modèle de « Zoom du calque » : champs « Du » et « Au » (« 1 déc. », « 30 avr. », sans clavier : toucher
un champ ouvre le calendrier de Material, `DatePicker`, dont seuls le jour et le mois sont gardés), aide « chaque
année · vide = toute l'année », préréglages en puces, « Annuler » / « OK ».


- Du jour/mois au jour/mois, chaque année ; une période peut passer le 1er janvier (« Du 1er déc. au 30 avr. »).
- Préréglages, en puces qui remplissent les deux champs, dans cet ordre (celui des aperçus) : « Hiver » (1er déc. –
  30 avr.), « Été » (1er juin – 30 sept.), « Saison des bulletins » (1er nov. – 31 mai), « Toute l'année » (vide les
  deux champs : la condition disparaît).
- Évaluée sur la date du téléphone en construisant le style : hors saison, le calque est éteint comme hors de sa
  plage de zoom (« inactif en cette saison » dans la liste). Revue à l'ouverture, au retour au premier plan et à minuit.
  **Aucun coût par pixel**, rien dans l'URL.

## 8. Impression, favoris, sauvegarde, partage

- **Impression et PDF** : les tuiles passent par l'intercepteur, les conditions s'appliquent. La couche de risque
  imprime sa légende, le massif, la date et l'heure du bulletin et la phrase « Pentes de 58 % et plus » (« 30° et
  plus » en degrés : l'impression suit l'unité de pente, Q2) ; un bulletin expiré ne s'imprime pas (gris uni).
- **Favoris** : les nouvelles conditions s'enregistrent avec le calque. Un favori d'une version plus ancienne se lit
  comme avant ; une version plus ancienne qui lit un favori récent ignore les champs inconnus (le calque s'affiche
  alors sans ces conditions).
- **Partage de favoris** (P25) : conditions envoyées ; une zone de Croquis voyage avec sa copie du contour ; jamais la
  clé Météo-France.
- **Sauvegarde** : réglages et clé comme les clés de carte ; pas les bulletins.

## 9. Erreurs (ADR-116)

| Lieu | Genre |
|---|---|
| `bera.fetch` | prévu : réseau, 401, 403, 404, hors saison |
| `bera.parse` | bogue si un bulletin reçu avec un code 200 ne se lit pas (format changé : ticket) |
| `bera.expired` | prévu : journal seulement |
| `terrain.dem.neighbour` | pas une erreur : repli de bord (§ 3.2), compté dans les mesures |
| `terrain.mask`, `bera.risk` | moteur refusé → repli Kotlin et `Problems` (règle d'ADR-119) |
| `zone.outline` | bogue si un contour fourni ne se lit pas |

## 10. Limites connues

- Pentes à 30 m près dans les Alpes (§ 3.1) : couloirs et barres courts adoucis, crêtes arrondies.
- Zones d'arrivée et pentes dominantes non calculées : une pente douce sous une pente raide n'est pas colorée.
- Les contours des massifs sont simplifiés ; la limite entre deux bulletins est approchée.
- Le bulletin décrit un massif entier : ni la couche ni l'application ne savent ce qui se passe sur une pente donnée.
- La description officielle du XML n'a pas été lue (§ 5.1) ; la règle de partage par versant (`LOC`) et la fin de
  validité sont à confirmer dessus.

## 11. À vérifier sur un vrai téléphone

- Coût réel des tuiles découpées par pente et orientation (Rust et repli Kotlin), défilement et zoom sans
  clignotement sur un écran plein de tuiles en partie couvertes.
- Lisibilité des couleurs au soleil, sur l'écran du téléphone, avec et sans IGN Pentes, de jour et en mode nuit.
- Clé Météo-France réelle : création du compte, abonnement, premier bulletin, refus, hors saison.
- Bulletins hors ligne : réseau coupé en montagne, bulletin expiré le lendemain.
