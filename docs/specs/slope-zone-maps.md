# Cartes selon la pente, l'orientation, le bulletin d'avalanche, la zone et la saison (P41.1, P41.2)

> **Statut** : conception du 2026-12-08 (session cloud `p41-pente-zone`) ; l'utilisateur a répondu aux questions 1 à
> 16 le 2026-12-09 et aux questions 17 à 21 le 2026-12-12, sur les quatrième et cinquième pages de choix
> (`docs/previews/p41-pente-zone/questions.md`), et, le même jour, aux questions 19 à 21 de la session des couches
> qui touchent la couche de risque (§ 5.6, 5.12, 5.13) ; aucune question n'est ouverte ; **en attente** de l'ordre de
> coder. Rien n'est codé. Tout ce qui se voit attend le « oui » sur l'aperçu (`CLAUDE.md`, « Modifications UI/UX »).
> Un choix marqué **(Qn)** dépend de la question n ; le texte suit la réponse et nomme les choix non retenus comme
> tels. Prototype et mesures : `tools/p41-pente/` ; aperçus : `docs/previews/p41-pente-zone/` ; rapport, sources et
> découpage en tâches : `docs/previews/p41-pente-zone/rapport.md`.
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
>
> **Neuvième version** (même jour) : après les réponses de l'utilisateur aux questions 1 à 16. Toute pente en degrés,
> gardée en degrés entiers (Q2, réponse b : § 3.4, 4.1, 4.2, 4.4, 4.5, 5.9, 5.11, 8) ; la pente minimale de la couche
> de risque réglable de 25° à 35° (Q4, réponse c) et son dialogue (§ 5.6, question 17) ; le lien du bulletin (Q13,
> « Avec lien du bulletin ») : « bulletin complet » souligné dans la première activation, la page du bulletin
> complet, l'action « Bulletin » du bandeau (§ 5.2, 5.6, 5.11, question 18) ; la légende, pour la pastille commune de
> la session des couches (§ 5.12) ; l'ordre des couches, sous celles du relief (§ 5.13) ; les images sur des cartes
> libres, sans IGN SCAN 25 Touristique (§ 2, 5.6, 6.4).
>
> **Dixième version** (même jour) : après le contre-essai de la neuvième (abad527). Le nom de l'action du bandeau
> devient une question (question 19, ma proposition, pas une réponse de l'utilisateur) : la spécification garde les
> deux noms, « Bulletin » (A, recommandé) et « Détails » (B, celui de la huitième version), jusqu'au choix (§ 5.6,
> 5.11, 5.12) ; la question 18 garde le lien du bulletin, en deux points. Un exemple pour la variante B de la
> question 17, la pente minimale tapée au clavier (§ 5.6). Le crédit du relief, celui de `builtin-sources.aqx`
> (§ 5.6).
>
> **Onzième version** (même jour) : après le contre-essai de la dixième (94b23ee, ecee4e4). Accords avec la session
> des couches (`calques-donnees.md`) : le groupe du catalogue, « Calculées par ToolMap » ou un seul groupe « Données
> ouvertes » (§ 5.6), et la place de la couche de risque face aux zones de quiétude (§ 5.13) attendent la réponse de
> l'utilisateur, à qui la session des couches les demande (ses questions 21 et 20) ; les cases des niveaux se
> dessinent à quatre endroits, et non deux comme le disait la huitième version (§ 5.10). « Détails », nom de l'action
> du bandeau dans les aperçus jusqu'à la huitième version : le bandeau n'existe pas encore dans l'application
> (§ 5.6).
>
> **Douzième version** (même jour) : après le contre-essai de la onzième (5ed6365, 2205c0d, 0659e0e). Le groupe du
> catalogue renvoie à la question 21 de la session des couches, à la place d'une citation périmée de sa
> spécification : en A, qu'elle recommande, un seul groupe « Données ouvertes » et son en-tête ; en B, l'aperçu `17`,
> refait pour ne différer du sien que par le groupe (§ 5.6). La place des zones de quiétude renvoie à sa question 20
> (§ 5.13) ; ce que devient la pastille « Légende » à côté du bandeau, à sa question 19 (§ 5.12).
>
> **Treizième version** (même jour) : après le contre-essai de la douzième (536bb5b). La ligne de la couche dans le
> catalogue garde « Calculée sur le téléphone » dans les deux variantes de la question 21 des couches, comme celle de
> l'ombre du soleil (accord entre les sessions, leur 98bb618) : seuls changent le titre du groupe et sa ligne de
> crédit (§ 5.6, aperçu `17`).
>
> **Quatorzième version** (2026-12-12) : après les réponses de l'utilisateur sur la quatrième page de choix. Question
> 17, « a, oui, le curseur convient » : le dialogue à curseur (§ 5.6), le champ à taper non retenu. Question 18, « a,
> oui, les deux — Rajoute quelque icône pour guidé le regard mais le text doit rester defacto au bulletin » : le lien
> et le bulletin complet tels quels, et des icônes à choisir, question 20 (§ 5.11). Question 19, « a, nommée
> « Bulletin » » : un seul nom pour l'action du bandeau (§ 5.6, 5.11, 5.12). Questions de la session des couches :
> 21, « a, un seul groupe » : la couche dans le groupe « Données ouvertes » (§ 5.6) ; 19, « a, le risque dans la
> légende » : le bandeau cède la place à la légende quand la pastille « Légende » est là (§ 5.12) ; 20, « pas de
> choix — Selon l'ordre des calques, comme tout les cartes / calques » : aucun ordre imposé, celui de la pile, que
> l'utilisateur règle ; l'ordre que donnait cette spécification n'est plus que l'ordre de départ (§ 5.13).
>
> **Quinzième version** (2026-12-13) : après les réponses de l'utilisateur sur la cinquième page de choix, le
> 2026-12-12. Question 20, « b, la phrase dans un cadre » : la dernière phrase du dialogue de première activation
> dans un cadre, l'icône du bulletin devant, un chevron derrière, tout le cadre ouvrant le bulletin complet (§ 5.11,
> aperçu `16-icones-B`) ; A et C non retenus. Question 21, « a, oui, comme le risque » : le bandeau d'IGN Pentes
> selon le bulletin laisse lui aussi la place à la légende quand la pastille « Légende » est là (§ 5.9, 5.12). Aucune
> question n'est plus ouverte.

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
| Favori fourni « Rando Hiver » (ADR-069) : cinq cartes, de haut en bas IGN Pentes (montagne) à 30 % visible à partir du zoom 13, Traces_ski_yeti_api, Pistes Layer, SnowBase Map au-dessus de 1550 m à tous les zooms, IGN SCAN 25 Touristique (captures `cartes-et-calques-rando-hiver`, `fiche-ign-pentes`, `conditions-snowbase`, retirées de la branche le 2026-12-09 parce qu'elles montrent le SCAN 25 ; aperçus `01-actuel-calques`, `01-actuel-fiche`, `01-actuel-conditions`, sur des cartes libres) | les calques que N1 veut « adapter » (§ 5.9) |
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

Les bornes, gardées en degrés entiers (§ 4.1), deviennent **une fois par calque**, en Kotlin, des tangentes
(`Float`, tan b calculée en `Double` puis arrondie) : le pixel ne compare que des tangentes et des produits, et le
moteur ne calcule aucune tangente (§ 3.5).

- **Tangente de la pente** : t = √(e² + s²), e et s les composantes du gradient (√ correctement arrondie des deux
  côtés).
- **Bornes de pente** : rampe d'opacité large d'un degré autour de chaque borne b (en degrés), en tangente :
  largeur = tan(b + 0,5°) − tan(b − 0,5°) ; opacité = clamp((t − tan b) / largeur + 0,5 ; 0 ; 1), et l'inverse pour une
  borne haute.
- **Orientation** (sens de la descente, est = −e, nord = s) : avec T = tan 22,5°,
  |est| ≤ T × |nord| → N ou S selon le signe de nord ; |nord| ≤ T × |est| → E ou W ; sinon NE, SE, SW ou NW selon les
  deux signes. Huit secteurs de 45°, bits 0 à 7 : N, NE, E, SE, S, SW, W, NW (lettres de l'application, Q14, réponse a).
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

**Codé (P41.1.7.2, 2026-12-13)** : `RiskRaster` (`fr.toolmap.core.terrain`, `pixels`, `tilePixels`,
`tilePixelsReference`), `RiskStyle.B` (couleurs du § 5.10 ; sans bulletin valable, gris #6B737A à 42 %, celui des
aperçus) et `RiskTable` (par zone : altitude, 8 versants au-dessus puis 8 en dessous, versants marqués) ; dans
`fr.toolmap.core.avalanche`, `RiskLevels` (bulletin → niveaux du § 5.6, point 2 : le plus fort de la journée ;
`RISQUE1` au-dessus de `ALTITUDE` sauf si les `LOC` disent « <2200 » puis « >2200 » ; partage N / S ou E / O, les
versants entre les deux moitiés au plus fort ; deux niveaux sans partage connu : le plus fort, signalé) et
`MassifMap.zones` (massif de chaque pixel d'une tuile, une ligne de balayage par rangée, comme `massifAt`). Un
bulletin qui ne marque aucun versant colore toutes les pentes à 78 % (prudence ; le § 5.6 ne dit rien de ce cas).
Moteur : `riskPixels` (`engine/src/main/rust/src/risk.rs`, porte version 3), au bit près (`RiskParityTest`).

**Codé (P41.1.7.3.1, 2026-12-13)** : `TileInterceptor.riskTile` sert `bera/{z}/{x}/{y}` sans source ni serveur
(`RiskLayer` : identifiant, zoom 12, `min=` de 25° à 35°, `bra=` qui change avec les bulletins). Dans l'ordre : sous le
zoom 12, rien (P41.1.7.4) ; aucun pixel dans un massif, rien de lu ; la tuile d'altitudes et ses 8 voisines lues
comme pour les conditions de pente ; la pente la plus forte sous le minimum, rien de calculé ; sinon `RiskRaster`
avec le bulletin gardé de chaque massif (`BulletinRepository.forMapNow`, le plus récent gardé en mémoire jusqu'à la
tournée ou la purge suivante, jamais un expiré), écrit en PNG rapide, jamais stocké.

**Codé (P41.1.7.3.2, 2026-12-13)** : la couche est la source intégrée `bera` de `builtin-sources.aqx` (calque,
« Risque d'avalanche », zooms 0 à 20, serveur `toolmap-computed:bera`, qui n'est pas une adresse). Une source dont
tous les niveaux ont ce préfixe est « calculée » (`LevelDef.isComputed`, `TileSource.isComputed`) : pas de serveur
(`hasServer` faux, donc ni identité de tuiles, ni assistant, ni téléchargement, ni impression depuis un serveur),
rien à télécharger, effacer ou exporter dans son menu ⋮, absente des listes de « Télécharger une zone » et du
stockage. Quand elle est affichée, la ligne « Altitudes » de la zone à garder hors ligne la compte, dès le zoom 12.
Au catalogue : `GroupKind.OPEN_DATA`, « Données ouvertes », juste avant « Autres cartes », en-tête sur deux lignes
(« ANFR · ARCEP · Biodiv'Sports · Météo-France · relief Mapzen », « dessinées par ToolMap »), sans taille ; la ligne
de la couche dit « Calculée sur le téléphone » à la place du poids sur l'appareil. Sa source de style porte
`bra=…&pal=B&min=…` (`StackToStyle`, `RiskTiles`) ; sous un calque fusionné, elle se dessine comme seule.

**Codé (P41.1.7.3.3, 2026-12-13)** : les tournées (`RiskBulletins`, `BulletinTargets`) :
- à l'écran, si la couche de risque est affichée : quand elle s'allume, au retour au premier plan (la carte ouverte
  y compris), puis pour chaque massif qui entre à l'écran quand la caméra s'arrête, une fois jusqu'au retour suivant ;
  le calendrier de `BulletinSchedule` décide ensuite si le massif est vraiment demandé. Sans bulletins ni clé, rien
  n'est demandé ni compté comme demandé ;
- après une zone hors ligne téléchargée : les massifs de son cadre (un couloir élargi de son rayon) ;
- chaque jour vers 16:30 heure française (« Télécharger chaque jour ») : les massifs de toutes les zones hors ligne
  terminées, par un travail périodique de WorkManager (réseau requis), retiré quand les bulletins, la clé ou la case
  manquent ;
- le `bra=` des tuiles change quand une tournée apporte un bulletin nouveau (et à chaque démarrage de l'application) :
  la carte redemande les tuiles de la couche.
**Codé (P41.1.7.4.1, 2026-12-13)** : sous le zoom 12, `TileInterceptor.riskTile` ne lit pas le relief : chaque
massif de la tuile est teinté à 25 % de la couleur de son niveau le plus fort de la journée (au-dessus et en dessous
de l'altitude, tous versants ; gris sans bulletin valable), et ses limites, avec un autre massif ou avec le dehors,
sont tracées en gris sombre (40, 40, 48) à 200 / 255 sur deux pixels, comme dans l'aperçu `10-massifs`
(`MassifTint`). Calcul en Kotlin : une table par zone, sans calcul par pixel qui vaille le moteur natif.

**Codé (P41.1.7.4.2, 2026-12-13)** : sous le zoom 12 (zoom des tuiles demandé par la carte, `ZoomMapping`), chaque
massif dont le bulletin est valable porte son chiffre, le niveau le plus fort de la journée (`RiskLevels.highest`),
dans une case de 24 dp à coins de 6 dp, à la couleur de son niveau (échelle B), filet intérieur noir à 28 %, ombre
légère, chiffre gras de 14 sp : #122027, blanc sur le 4 et le 5 (règle du § 5.10 ; l'aperçu ne montre que des 2 et
des 3). Un massif sans bulletin valable (gris) n'a pas de chiffre. La case va au point du massif le plus loin de son
bord, dans la partie de l'écran que ni le haut (pastilles, bientôt le bandeau), ni + − ⇄ (et les boutons de zoom à
gauche s'ils y sont), ni la barre ne couvrent, à 6 dp des bords ; à égalité (massif allongé), le plus près du milieu
de cette partie ; pas de chiffre quand moins d'un disque de 30 dp du massif y est libre (`MassifLabels`, la règle du
générateur de l'aperçu, sur une grille de 5 dp et une distance de chanfrein). La grille est attachée à la carte, pas à
l'écran (2026-12-16, essai de la version d'essai 0.4.1212) : quand la carte glisse sous l'écran (centre déplacé pour le
panneau d'un outil, petit déplacement), le chiffre d'un massif tout entier à l'écran reste à sa place sur la carte.
Recalculé quand la caméra s'arrête, quand les bulletins changent et quand le haut ou le bas de l'écran change ; couche
de symboles `RiskLabelLayers`, sous les traces et les points.

**Codé (P41.1.7.4.3, 2026-12-13)** : le bandeau (`RiskBanner`) se place dans la colonne des panneaux du haut, sous
les pastilles (8 dp), sur toute la largeur de leurs marges, quand la couche de risque est affichée et que le massif
du centre de la carte a un bulletin valable (`RiskBulletins.centre`, `RiskSummary`) ; recalculé quand la caméra
s'arrête et quand les bulletins changent. Ses couleurs sont celles du thème (fond `secondaryContainer`, texte
`onSurface`, ligne de la source `onSurfaceVariant`, action `primary`) : celles de l'aperçu en clair et en sombre.
Tailles de l'aperçu (16,5 / 14,5 / 13,5 sp, espacement des lettres nul), ligne des niveaux sur deux lignes au plus,
coupée par « … ». La ligne grise de la source porte l'avertissement (« Une pente sans couleur n'est pas sûre. ») :
elle n'est jamais coupée et prend les lignes qu'il faut (trois au texte × 1,3, aperçu `66-B-ouvert-sombre-13` ; demande
de la session principale du 2026-12-15 : « Un avertissement ne se coupe pas »). Le nom du massif vient du bulletin, en minuscules avec
majuscules et accents (« HAUTE-ARIEGE » → « Haute-Ariège »).
Lignes des niveaux hors de l'exemple de l'aperçu (rapport § 42, réponse « Pente 25 » du 2026-12-14 : b) : « Niveau 2
partout » (un seul niveau, suivi de « · surtout NW à E » quand le bulletin marque des versants), « 3 au nord, 2 au
sud » (deux niveaux par moitié du compas ; « à l'est », « à l'ouest » pour un bulletin coupé est / ouest). Pente minimale :
30°, le réglage vient avec P41.1.7.5 ; « Bulletin » retient le massif demandé, sa feuille vient avec P41.1.7.5. Hors de
tout massif, pas de bandeau ; sans bulletin valable, le bandeau gris (§ 5.11, P41.1.7.4.4 ; jamais reçu, sans clé et
hors saison depuis les réponses Pente 26 et 27 du 2026-12-14). La pastille
« Légende » de la session des couches n'est pas dans cette branche : le bandeau se cachera derrière elle à la fusion.

Les favoris n'ont pas de lieu (`Workspace` : un nom et des calques) : « ceux des favoris qui en ont » (§ 5.4) ne
peut pas se faire tel quel ; seuls les massifs à l'écran et ceux des zones hors ligne sont demandés.

## 4. Conditions d'affichage : modèle, URL, panneau

### 4.1 Champs de `LayerConfig`

| Champ | Type | Sens |
|---|---|---|
| `displayMinSlope`, `displayMaxSlope` | `Int?`, degrés entiers, 0 à 60 | bande de pente (35 = 35°, règle ci-dessous) ; `null` = sans borne ; « 60° et + » en bout de barre |
| `displayAspects` | `Int`, 8 bits (N = 1 … NW = 128) | orientations dessinées ; 0 = toutes (pas de condition) |
| `displayZone` | `ZoneCondition?` | pays, massif ou zone de Croquis ; dedans ou dehors (§ 6) |
| `displaySeason` | `SeasonCondition?` | du jour J/M au jour J/M, chaque année (§ 7) |
| `displaySnowLine` | `Boolean` | condition « Neige du bulletin » : la limite basse d'altitude est l'enneigement du bulletin du jour, nord et sud (SnowBase Map, § 5.9) ; la bande d'altitude reste la valeur de repli sans bulletin |
| `bulletinOpacity` | `Boolean` | ligne « Selon le bulletin » de la fiche : le bulletin règle l'opacité du calque (IGN Pentes, § 5.9) ; ce n'est pas une condition d'affichage |

- ET reste la règle entre toutes les conditions. OU garde son seul sens d'aujourd'hui : « entière aux zooms de la
  plage ; aux autres zooms, seulement là où les autres conditions sont vraies ».
- `RangeLogic`, `displayMinElevation` et les autres champs ne changent pas. Une configuration enregistrée sans les
  nouveaux champs se lit comme avant (valeurs par défaut).
- **Toujours en degrés** (Q2, réponse b) : une pente se saisit, se garde et s'écrit en **degrés entiers**, de 0 à
  60, quel que soit Réglages ▸ Unités ▸ Unité de pente, qui ne vaut plus que pour les profils d'altitude et les
  itinéraires. Le masque compare des tangentes calculées une fois par calque (§ 3.4).
  - **Saisie** (aperçu `02-A-dialogue`, aide « 0 à 60° · vide = sans limite ») : un entier de 0 à 60, gardé tel
    quel ; vide = sans borne.
  - **Barre** : 1° par pas, de 0 à « 60° et + » ; le bout de la barre veut dire sans borne (`null`), comme « 4800 m
    et + » pour l'altitude.
  - **Pente minimale de la couche de risque** (§ 5.6) : un entier de 25 à 35, 30 par défaut (Q4, réponse c).
  - La huitième version gardait des millièmes de tangente, pour que degrés et pourcents retrouvent chacun l'entier
    tapé (variante A de Q2, non retenue : aperçu `02-A-pourcents`). Avec une seule unité, le degré entier suffit, et
    la valeur gardée est celle qu'on lit.
  - **Pas le format du profil d'altitude.** `SlopeFormat` (`UnitFormats.kt`, profil d'une trace,
    `ElevationProfileView.kt`) écrit la pente d'un trajet : signée, puisqu'on y monte ou descend, au dixième en
    degrés, dans l'unité du réglage (« +9 % », « +5,4° »). Une pente de terrain n'a pas de sens de marche, et le
    relief, au pas de 30 m, ne la donne pas au dixième : elle s'écrit sans signe, en entier et en degrés, comme on la
    saisit (« 5° » ; panneau, menu rapide § 4.5, bandeau, légendes). Un format à part, à côté de `SlopeFormat`, qui
    ne change pas.

### 4.2 Dans l'URL des tuiles

La requête d'aujourd'hui (`alt=1500,` ; `alt=,1200&whole=8,16`) reçoit des paramètres de plus, présents seulement
quand la condition existe :

| Paramètre | Exemple | Sens |
|---|---|---|
| `slope` | `slope=35,` ; `slope=,45` | bande de pente en degrés entiers, la valeur gardée (§ 4.1), comme `alt` |
| `asp` | `asp=87` | orientations, 8 bits en hexadécimal (`87` = N, NE, E, NW) |
| `zone` | `zone=c:FRA,in` ; `zone=m:FR-03,out` ; `zone=f:<id>.<version>,in` | pays (ISO 3166 alpha-3), massif (id EAWS), forme (id et version de la forme) |
| `bra` | `bra=20261208T16` | édition des bulletins utilisée (la plus récente des massifs concernés) : un nouveau bulletin change l'URL et redessine |
| `snow` | `snow=1` | condition « Neige du bulletin » : limite basse d'altitude = enneigement du bulletin (nord / sud) |
| `bop` | `bop=75,55,30` | opacité selon le bulletin, en % : versants signalés dans la bande du niveau le plus fort, dans l'autre bande, ailleurs |
| `pal`, `min` | `pal=B&min=30` | couche de risque seulement : jeu de couleurs, pente minimale en degrés (§ 4.1, 5.6) |

La saison n'est pas dans l'URL : elle allume ou éteint le calque dans le style (§ 7). Lecture et écriture : comme
`ElevationMask.parse` aujourd'hui (paramètre mal formé = requête rejetée, tuile entière ; testé).

### 4.3 Tri rapide d'une tuile

Avant tout calcul par pixel, chaque condition dit **aucune**, **toute** ou **en partie** pour la tuile :

- altitude : comme aujourd'hui (étendue des altitudes sous la tuile) ;
- pente : tangentes minimale et maximale du gradient sous la tuile (fenêtre déjà calculée) : aucune si la plus forte
  est sous la borne basse, toute si la plus faible est au-dessus et sous la borne haute. **Codé (P41.1.2)** : la plus
  forte est celle des pixels d'altitudes sous la tuile et d'un pixel autour (`Horn.maxTangent`, une borne : un mélange
  de vecteurs n'est jamais plus long que le plus long) ; la plus faible est prise à 0, sans interpoler. Une tuile n'est
  donc écartée que par une borne basse, et gardée entière que par une borne haute ; les voisines ne sont lues que si
  la tuile n'est pas déjà hors de la bande d'altitude ;
- orientation : toute seulement sans condition d'orientation, sinon en partie ;
- zone : la forme ne touche pas la tuile et son centre est dehors → aucune (dedans) ; dedans sans bord qui traverse →
  toute (§ 6.3).

Une condition « aucune » suffit : réponse vide (404, comme une tuile hors de la bande d'altitude), **et la tuile de
la carte n'est ni lue ni téléchargée** : une carte suisse limitée à la Suisse ne télécharge rien au-dessus de la France.
Toutes « toute » : la tuile telle quelle. Sinon, découpe.

### 4.4 Le panneau (Q1)

Aperçus `02` à `04` de `docs/previews/p41-pente-zone/`, dessinés sur la capture du panneau réel. Retenue (réponse
a) : **variante A**, « Ajouter une condition » ; B (toutes les lignes) et C (une puce par condition) non retenues.

- Le panneau d'aujourd'hui garde ses deux lignes Zoom et Altitude, telles quelles (pastilles « dès 13 »,
  « toutes », « dès 1550 m », barres de 0 à 20 et de 0 à « 4800 m et + », repère brun du centre). Sous elles,
  une ligne par condition ajoutée, avec ✕ pour la retirer ; en bas, « Ajouter une condition » ouvre un menu ancré sur
  le bouton : Pente (« de 0° à 60° et + ») · Orientation (« les 8 versants ») · Zone (« pays, massif ou zone de
  Croquis ») · Saison (« d'une date à l'autre ») · Neige du bulletin (« au-dessus de la limite du jour », seulement
  si les bulletins sont réglés, § 5.3) (aperçu `02-A-ajout`).
- **Pente** : pastille en gras « dès 35° » (toucher = dialogue de saisie sur le modèle de « Zoom du calque », aperçu
  `02-A-dialogue`), barre à deux poignées de 0 à « 60° et + » par pas de 1°, repère brun à la pente du centre
  (« centre 35° ») ; toujours en degrés (Q2, réponse b, § 4.1 ; en pourcents, la variante non retenue : aperçu
  `02-A-pourcents`) ; phrase « Pentes adoucies en dessous du zoom 12 » sous le zoom 12.
- **Orientation** : rose de 8 secteurs à toucher (allumé = dessiné), lettres de l'application N, NE, E, SE, S, SW, W,
  NW (Q14, réponse a, aperçu `18`) ; pastille « NW à E » (secteurs voisins) ou la liste (« N, S »).
  La pastille ne porte pas de crayon et ne s'ouvre pas : seule la rose choisit les versants (« Pente 22 », réponse a,
  2026-12-13 ; le crayon de l'aperçu `02-A-panneau` est retiré).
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

Retenu (réponse a ; aperçus `19`, sur la capture `menu-point-central`) : la ligne d'altitude du menu qui s'ouvre en
touchant l'anneau du centre (`CenterQuickMenu`) reçoit la pente et le versant tirés du même relief : « 1844 m ·
pente 5° S · relief » (en degrés, sans signe et en entier, pas au format du profil d'altitude, § 4.1) ; le format
« DD ▾ » et le reste du menu ne changent pas. Aucun coût hors de l'ouverture du menu.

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

**Codé (P41.1.4)** : `fr.toolmap.core.avalanche.BulletinReader` lit ces noms (racine : numéro du massif dans `ID`, son
nom dans `MASSIF`), saute les éléments inconnus, rend « pas de bulletin » pour un `<message>` seul et signale tout le
reste (`Problems.report` : `avalanche.bulletin.xml`, XML illisible ; `avalanche.bulletin.format`, massif ou date
absents, niveau hors de 1 à 5, nombre ou date mal formés). Une limite d'enneigement négative devient « pas de limite ».
Les hôtes de Météo-France et de data.gouv.fr restaient fermés à la session de codage : **aucun bulletin réel ni la
description officielle n'ont pu être lus**, les tests portent sur des bulletins écrits d'après ce tableau. À vérifier
sur le premier bulletin reçu (P41.1.5, clé de l'utilisateur) ou sur la description officielle.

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
- **Page de Météo-France** (ligne « Sur meteofrance.com » du bulletin complet, § 5.6, et lien de la première
  activation sans bulletin sur le téléphone, § 5.11) : la page des bulletins de la région du massif, celle que cite
  N1 pour les Alpes du Nord (`meteofrance.com/meteo-montagne/alpes-du-nord/risques-avalanche`), ouverte dans le
  navigateur. S'il existe une page par massif, son adresse la remplace : à relever avant le code (domaine fermé à la
  session), comme celle de la page générale des bulletins, pour un centre hors de tout massif.

### 5.3 La clé : celle de l'utilisateur (Q9)

Aucune clé de Météo-France dans le dépôt, aucun serveur de ToolMap entre l'utilisateur et Météo-France : chacun
saisit **sa** clé, comme celle d'une carte du catalogue qui en demande une.

- Onglet **« Avalanche »** des Réglages, entre Alertes et Stockage, avec la barre d'état et les onglets des autres
  pages (aperçu `07`) : interrupteur « Bulletins d'avalanche » ; « Source » (« Météo-France · massifs français ») ;
  « Clé d'API Météo-France » avec les étapes en sous-titre (« Gratuite : un compte sur portail-api.meteofrance.fr,
  l'abonnement « Données Publiques BRA », puis la clé ici. Elle reste sur ce téléphone. »), champ masqué « Clé » et
  bouton « Vérifier » (`/liste-massifs` : « Valable · vérifiée le 8 déc. à 16:12 », « Clé refusée », « Abonnement
  manquant ») ; « Télécharger chaque jour » (bulletins des massifs des zones hors ligne, vers 16:30) ; « Garder »
  (7 jours) ; « Autres pays » grisé (2e étape, § 5.8). Retenu : Q9, réponse a ; les variantes sans clé, non
  retenues : aperçus `07-Q9B-camptocamp` et `07-Q9C-relais`.
- Rangée avec les clés de carte : sauvegardée et restaurée comme elles, jamais dans un journal ni un ticket
  (`ProblemScrubber`), jamais envoyée avec un favori partagé.
- Sans clé : la couche de risque, la ligne « Selon le bulletin » et la condition « Neige du bulletin » restent
  proposées ; les activer mène d'abord à Réglages ▸ Avalanche (depuis la première activation, aperçu `16`, ou le
  bandeau « clé absente »).
- **Codé (P41.1.5, 2026-12-13, ADR-161)** : `AvalancheSettings` dans `AppSettings` (`settings.json`, sauvegardé ;
  « Rétablir les réglages par défaut » garde la clé), `BraClient.checkKey` (`/liste-massifs`, en-tête `apikey`,
  200 / 401 / 403 ; autre réponse ou réseau absent : rien de changé à l'écran, `bera.key.check` noté pour qui débogue),
  onglet « Avalanche » (`AvalancheEntries.kt`). Le chemin « Afficher » sans clé ▸ Réglages ▸ Avalanche
  (`SettingsViewModel.open`) se branche avec la couche (P41.1.7).
- **Codé (P41.1.7.5.5)** : allumer la couche au catalogue ouvre d'abord `RiskIntroDialog` (§ 5.11) tant que
  « Afficher » n'a jamais été touché (`AvalancheSettings.introSeen`) ; « Afficher » ajoute la couche et, sans clé,
  ouvre Réglages ▸ Avalanche ; « Annuler » la laisse éteinte. Le bandeau « clé absente » attend l'aperçu de ses
  textes (§ 5.11 ; proposition au rapport, § 48).

### 5.4 Quand l'application télécharge

- À l'ouverture de la carte et au retour au premier plan, si une couche suit le bulletin, pour les massifs visibles
  et ceux des favoris qui en ont : un bulletin est redemandé s'il est plus vieux que la prochaine publication attendue
  (16 h) ; jamais plus d'une demande par massif toutes les 10 minutes de 15 h 30 à 18 h 30, toutes les heures sinon
  (les durées de camptocamp).
- Avec « Télécharger une zone… » (hors ligne) : les bulletins des massifs de la zone (quelques Ko).
- Hors saison : une seule demande par jour, qui ne trouve rien ; la couche dit « Pas de bulletin (hors saison) ».

### 5.5 Stockage, expiration

- Dossier `bulletins/` : le XML reçu tel quel et la date de réception, par massif ; gardé 7 jours pour la feuille
  du bulletin et la page du bulletin complet, lisibles hors ligne (« Bulletin d'hier »), jamais utilisé sur la carte
  après sa fin de validité. Pas dans les sauvegardes (se
  retélécharge, périme vite).
- Fin de validité : `DATEVALIDITE` / `DATEECHEANCE` du bulletin (à confirmer sur la description officielle). Passée
  cette heure, la couche ne colore plus le massif : pentes dès la pente minimale (30° d'office) en gris uni et
  bandeau gris « Bulletin du 7 déc. expiré » (aperçu `06-sans-bulletin`, § 5.11).
  Un bulletin modifié (`AMENDEMENT`) remplace le précédent.
- **Codé (P41.1.6, 2026-12-13)** : `BulletinSchedule` (`:core` : redemande après la publication de 16 h ou à
  l'expiration, 10 min de 15 h 30 à 18 h 30 et 1 h sinon, une fois par jour hors saison, heure légale française ;
  `usableOnMap` : jamais après la fin de validité, et pour un bulletin qui n'en donne pas, jamais après la fin du
  lendemain de son émission) ; `BraClient.bulletin` (`/massif/BRA?id-massif=<n>&format=xml`, 404 = pas de bulletin,
  401 / 403 = clé refusée, qui arrête la tournée) ; `BulletinStore` (`filesDir/bulletins/<massif>/<reçu en ms>.xml` et
  la dernière demande, le plus récent gagne, gardé `keepDays`, le plus récent toujours gardé) ; `BulletinRepository`
  (tournée sous un verrou, rien sans clé ni bulletins). Les déclencheurs (ouverture de la carte, premier plan, zone
  hors ligne, chaque jour) viennent avec la couche (P41.1.7) et les contours des massifs (P41.2.2).
- Outils d'essai (2026-12-14, APK de debug seulement) : `adb shell dumpsys activity fr.toolmap/.MainActivity
  avalanche-trial` garde un bulletin inventé du Mont-Blanc (`BulletinTrial`, émis une heure avant, valable 24 h, textes
  « Bulletin d'essai ») comme s'il venait d'arriver, sans clé ni réseau, pour essayer sur un émulateur les écrans qui
  demandent un bulletin.

### 5.6 La couche « Risque d'avalanche »

- Une carte intégrée (type « risque »), sans serveur : ses tuiles sont dessinées par l'intercepteur à partir des
  altitudes et des bulletins (`https://tiles.toolmap.local/bera/{z}/{x}/{y}?bra=…&pal=B&min=30`). Elle ne se
  télécharge pas ; seuls les altitudes et les bulletins se gardent hors ligne. Sa ligne dans « Cartes disponibles
  ▸ Calques » : « Risque d'avalanche », « Zooms 0 à 20 » et « Calculée sur le téléphone », qui tient la place du
  poids sur l'appareil, qu'une couche calculée n'a pas ; pas de taille à droite de son groupe, rien ne se télécharge
  (aperçus `16-premiere-fois`, sous le dialogue, et `17`).
- **Le groupe** : **« Données ouvertes »**, un seul groupe pour les couches que ToolMap dessine à partir de données
  ouvertes : réponse de l'utilisateur à la question 21 de la session des couches, le 2026-12-12 (« a, un seul
  groupe » ; `p41-couches/questions.md`, sa spécification `calques-donnees.md` § 3.1). Il réunit, dans cet ordre, ses
  deux calques (réseau mobile, zones de quiétude), la couche de risque et l'ombre du soleil de la session du relief
  (« Ombre du soleil », nom qu'elle propose) : son aperçu `02-cartes-disponibles-un-groupe` ; ici, la page sous les
  dialogues de première activation (`16-premiere-fois`, `16-icones-A` à `16-icones-C`). En-tête : « Données
  ouvertes », puis « ANFR · ARCEP · Biodiv'Sports · Météo-France · relief Mapzen », puis « dessinées par ToolMap » ;
  pas de taille à droite. Son « relief Mapzen » reste à accorder avec le crédit de l'application pour ces altitudes,
  « Mapzen, AWS Open Data Terrain Tiles » (`builtin-sources.aqx`). Le groupe vient juste avant « Autres cartes », qui
  reste le dernier groupe de l'application (`GroupKind`, `MapCatalog.kt`). La ligne de la couche y est celle du point
  précédent (« Calculée sur le téléphone », comme l'ombre du soleil : accord entre les sessions).
  - **Non retenu** (B de la même question, aperçu `17`, gardé pour mémoire) : deux groupes, « Données ouvertes » pour
    les deux calques de la session des couches, et un groupe nouveau, « Calculées par ToolMap », pour la couche de
    risque et, sous elle, l'ombre du soleil, avec sous son titre « Bulletins : Météo-France » et « Relief : Mapzen,
    AWS Open Data Terrain Tiles ».
- Par pixel, dès le zoom 12 :
  1. le massif du pixel (contours EAWS, § 5.7) donne le bulletin ; aucun bulletin valable → pentes dès la pente
     minimale en **gris uni** (aperçu `06-sans-bulletin` ; pas de hachures : elles veulent dire « Interdit » dans
     Croquis) ;
  2. le niveau : `RISQUE1` au-dessus de `ALTITUDE`, `RISQUE2` en dessous ; bulletin séparé par versant (`LOC` N / S
     ou E / O) : moitié nord = NW, N, NE ; moitié sud = SE, S, SW ; E et W prennent le plus fort des deux (prudence ;
     à revoir avec la description officielle) ; évolution dans la journée (`EVOLURISQUE`) : **le plus fort de la
     journée** sur la carte, le détail dans le bulletin (Q5, réponse a, aperçu `06-bulletin` ; variantes non
     retenues : `05-Q5B-heure`, `05-Q5C-matin`) ;
  3. pente dès la **pente minimale** (30° d'office, réglable de 25° à 35° : Q4, réponse c) : couleur du niveau ;
     opacité forte (78 %) sur les orientations de `PENTE`, pâle (30 %) sur les autres (les seuls versants signalés,
     variante B, non retenue : aperçu `05-Q4B-versants`) ; pentes plus douces : rien.
- Sous le zoom 12 : chaque massif teinté de la couleur de son niveau maximal à 25 %, son chiffre en son centre, là où
  ni le bandeau ni + − ⇄ ne le cachent ; le bandeau reste et dit le bulletin du massif du centre. Massifs voisins et
  frontière : aperçu `10`, au zoom 11 (cadre, pastilles et barre de la capture `rando-hiver-z11-chamonix`, retirée le
  2026-12-09 ; carte refaite sur SnowBase Map).
- Toucher un massif sur la carte (couche affichée) ouvre le bulletin (aperçu `06-bulletin`).
- **L'action du bandeau**, **« Bulletin »** (question 19, réponse de l'utilisateur le 2026-12-12 : « a, nommée
  « Bulletin » » ; aperçus `05-B-couleurs` et toutes les images du bandeau), ouvre le bulletin du massif du centre
  (aperçu `06-bulletin`), comme toucher ce massif ou la ligne « Bulletin du Mont-Blanc » de la fiche de la couche. Le
  mot dit où mène l'action et ne se confond pas avec « Plus ▸ Détails » de la fiche, qui garde son sens d'aujourd'hui
  (les détails de la carte). Non retenu : « Détails » (B, son nom dans les aperçus jusqu'à la huitième version, le
  bandeau n'existant pas encore dans l'application ; aperçu `05-Q19B-details`). Dans le bulletin, ← revient d'où l'on
  vient : à la carte s'il a été ouvert par l'action ou par un massif, à la fiche s'il l'a été par sa ligne.
- **Le bulletin complet** (Q13, question 18, aperçu `06-bulletin-complet`) : la ligne « Bulletin complet » de la
  feuille du bulletin (icône de document, pas celle d'un lien qui sort de l'application) et le lien « bulletin
  complet » de la première activation (§ 5.11) ouvrent une page entière, comme Réglages : barre d'état, barre
  « Bulletin du Mont-Blanc » / « Météo-France · bulletin complet », ← qui revient d'où l'on vient. En tête, les
  niveaux (cases, § 5.10) et les pentes les plus exposées ; puis les textes du bulletin, dans l'ordre du XML (§ 5.1) :
  Départs spontanés (`NATUREL`), Déclenchements provoqués (`ACCIDENTEL`), Stabilité du manteau (`STABILITE`), Neige
  fraîche (`NEIGEFRAICHE`), Enneigement (`ENNEIGEMENT`), Météo du jour (`METEO`), Tendance (`RISQUEMAXIJ2`,
  `DATE_RISQUE_J2`) ; en bas, la ligne « Sur meteofrance.com » (la page de Météo-France, § 5.2, dans le navigateur ;
  réseau nécessaire) et la source (« Bulletin : Météo-France · publié le 8 déc. à 16:00, reçu à 16:12 · gardé 7 jours
  sur ce téléphone, lisible hors ligne »). Les textes sont ceux du XML gardé (§ 5.5) : la page se lit hors ligne.
  Page entière, sans la barre du bas de la carte, comme Réglages.
  Codé (P41.1.7.5.2) : `FullBulletinScreen`, page `BULLETIN` de `MainActivity` ; ← revient à la feuille, restée
  ouverte sur la carte. « Neige fraîche » et « Météo du 9 déc. » attendent la lecture de `NEIGEFRAICHE` et `METEO`
  (§ 5.1, format à relever sur un bulletin réel) ; une section que le bulletin laisse vide ne s'écrit pas. Page de
  Météo-France par région (`BulletinPage` : Alpes du Nord 1 à 15, Alpes du Sud 16 à 23, Corse 40 et 41, Pyrénées 64
  à 74), adresses à vérifier sur le site.
- **Onglets de la barre du bas** pendant le bulletin : ouvert depuis la carte (« Bulletin », un massif), il n'en
  allume aucun (aperçu `06-bulletin`) ; aujourd'hui Cartes ne s'allume que pendant la liste et les fiches
  (`MapBottomBar`, `mapsOpen = mapsPage == MapsPage.ROOT`), et le bulletin n'en est pas une page. Ouvert depuis la
  fiche, il passe par-dessus elle : Cartes reste allumé, et ← ramène à la fiche.
  Codé (P41.1.7.5.1) : `BulletinSheet` (`BulletinDetails` dans `:core`, `RiskBulletins.sheet` dans `:data`), ouverte
  par « Bulletin » et en touchant un massif hors de tout objet (un toucher qui ferme la fiche d'un objet n'ouvre pas de
  bulletin) ; le nom du massif prend son article (« du Mont-Blanc », « de la Chartreuse », « de l'Oisans »,
  `RiskSummary.ofMassif`). La feuille montre le bulletin le plus récent gardé, valable ou non (ses dates le disent).
- **Légende** : un bandeau **sous les trois pastilles** (haut à 128,4 dp), à la place et dans le style du bandeau
  d'alerte (« Arrivée … Compris », capture `alerte-bandeau`) : « Risque d'avalanche · Mont-Blanc », les chiffres 1 à 5
  (ceux du massif cerclés), « 3 au-dessus de 2200 m, 2 en dessous · surtout NW à E », « Météo-France, 8 déc. à 16:00 ·
  Pentes de 30° et plus. Une pente sans couleur n'est pas sûre. » (la pente minimale réglée), action « Bulletin ».
  + − ⇄ et le bas de la carte restent libres (aperçus `05`). Ce qu'elle montre : § 5.12. Quand la pastille
  « Légende » de la session des couches est à l'écran, le bandeau ne se montre pas : ses lignes sont dans la légende
  (§ 5.12).
- **Hauteur du bandeau** : il commence toujours à 128,4 dp, 8 dp sous la troisième pastille (qui finit à 120,4 dp),
  l'écart de la pile du haut (`CHROME_GAP`, `MapChromeLayout.kt`) ; sa hauteur suit son texte : le titre, les chiffres
  quand il y en a, puis ses lignes, chacune sur une ou deux lignes selon sa longueur. Dans les aperçus : 127 dp pour
  la légende de la couche (128,4 à 255,4 dp : `05-A`, `05-B`, `05-C`, `05-Q4B`, `06-bulletin`, `06-fiche-risque`,
  `08-B-ign-niveaux`, `10-massifs`, `15-calques-B`, `15-calques-A-modifie`, `20-nuit`, `20-sombre`) ; 129 dp pour
  celui d'IGN Pentes selon le bulletin (128,4 à 257,4 dp : `08-ign-bulletin`, `15-calques-A`, `15-fiche`) ; 147 et 165
  dp quand le niveau change dans la journée (`05-Q5B-heure`, `05-Q5C-matin`) ; 99 et 101 dp sans chiffres
  (`05-E-couleurs`, `06-sans-bulletin`). Au moins le titre et une ligne (61 dp) ; au plus 170 dp (bas à 298,4 dp) :
  au-delà, la dernière ligne se coupe par « … » et le bulletin (« Bulletin ») la donne en entier.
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
  ligne du niveau #122027, ligne de la source #506169 (`onSurfaceVariant`), l'action « Bulletin » #163A4A
  (aperçus `05`) ;
  thème sombre : fond #0E4F4B, titre et ligne du niveau #DDE7EA, source #A9BAC1, l'action #7FD6D1 (aperçu
  `20-sombre`) ; sans bulletin valable, fond #E2ECEF (`surfaceVariant`, aperçu `06-sans-bulletin`).
- **Thème sombre et mode nuit** : en thème sombre, le bandeau prend les couleurs du thème sombre (ci-dessus, aperçu
  `20-sombre`) ; sous Menu ▸ Mode nuit, la couche s'assombrit avec les autres cartes, la légende non
  (aperçu `20-nuit`).
- **Fiche de la couche** (aperçu `06-fiche-risque`) : comme la fiche d'un calque, avec le jeu de couleurs (Q3) et la
  ligne **« Pente minimale »** (Q4, réponse c) : « 30° · les pentes plus douces restent sans couleur ». Séparateurs
  de la fiche d'aujourd'hui (aperçu `01-actuel-fiche`) : d'un bord à l'autre de la carte au-dessus du premier bloc
  de lignes et sous l'opacité, à 16 dp du bord entre deux lignes d'un même bloc.
  Codé (P41.1.7.5.3) : `RiskSheetLine`, ligne de `LayerSheet` sous le bloc du haut quand la couche suit un bulletin
  (titre « Bulletin du Mont-Blanc », sous-titre des niveaux, date et heure de publication) ; « Couleurs » dit
  « Échelle chaude, sans vert · normal ». Elle ouvre la feuille du bulletin par-dessus la fiche : ← y revient, ✕
  ferme les deux. « Pente minimale » vient avec P41.1.7.5.4.
- **Dialogue « Pente minimale »** (question 17, réponse de l'utilisateur le 2026-12-12 : « a, oui, le curseur
  convient » ; aperçu `06-pente-minimale`), ouvert par cette ligne : centré, sous le voile noir à 60 %, comme les
  dialogues de l'application ; texte « Les pentes plus douces restent sans couleur, quel que soit le bulletin. » ; la
  valeur en grand (« 30° ») ; un curseur Material 3 (`Slider`) de 25° à 35°, une coche par degré (`steps = 9`),
  « 25° » et « 35° » sous ses bouts ; aide « Un pas de 1° · 30° par défaut » ; « Annuler » et « OK » en bleu foncé.
  OK garde la valeur (`min=` de l'URL : la couche se redessine), Annuler la laisse. Tout ce qui dit la pente minimale
  la suit : la ligne de la fiche, le bandeau (« Pentes de 28° et plus » si l'on choisit 28°), le bandeau sans
  bulletin, l'impression (§ 8). La première activation, qui vient avant tout réglage, dit 30°.
  Codé (P41.1.7.5.4) : `AvalancheSettings.minSlope` (gardée avec les réglages, donc dans la sauvegarde ; ramenée à
  25°–35° à la lecture), `MinSlopeDialog`, ligne « Pente minimale » de `LayerSheet` sous « Couleurs » ; la valeur
  va dans le `min=` des tuiles (`RiskTiles`), le bandeau et le bandeau sans bulletin. Une seule valeur pour le
  téléphone, comme il n'y a qu'une couche du risque. L'impression la suivra avec P41.2.
- **Non retenu : la variante B de la question 17** (« à revoir », un exemple gardé pour mémoire : aperçu
  `06-Q17B-champ`) : la pente minimale tapée au clavier, dans la fenêtre de « Zoom du calque » et de la saisie de la
  pente (§ 4.1, aperçu `02-A-dialogue`) : un seul champ, « Dès », un nombre entier de 25 à 35, 30 par défaut, aide
  « 25 à 35° · 30° par défaut », clavier numérique. Avec le clavier, la fiche se resserre au-dessus de lui (elle est
  posée dans une boîte à `safeDrawingPadding`, `MapScreen.kt`), ses dernières lignes se cachent, la barre du bas
  monte sur le clavier et la fenêtre se centre dans la place qui reste : déduit du code, pas essayé sur l'émulateur.

### 5.7 Contours des massifs

- **Régions EAWS** (`gitlab.com/eaws/eaws-regions`, **CC0 1.0**) : les massifs de Météo-France y sont `FR-01` à
  `FR-74` (les mêmes numéros que l'API) ; aussi la Suisse (`CH-…`), l'Italie (`IT-…`), l'Autriche, l'Allemagne…
- Poids, coordonnées au millionième de degré en différences, compressées : France 1 913 points → **10 Ko** ; Suisse
  5 527 points → 31 Ko ; Vallée d'Aoste 3 112 points → 15 Ko. Les massifs français sont mis **dans l'APK** ; ceux des
  autres pays arrivent avec leur source de bulletins (§ 5.8).
- Garder seulement les contours en vigueur (les fichiers ont aussi les anciens, `start_date` / `end_date`).
- Les contours EAWS sont simples (63 points pour le massif du Mont-Blanc) : la limite entre deux massifs peut passer à
  quelques centaines de mètres de la vraie ; deux bulletins voisins se touchent sans trou ni recouvrement.
- **Codé (P41.1.7.1, 2026-12-13)** : `tools/p41-pente/eaws_massifs.py` convertit `FR_micro-regions.geojson.json` (EAWS,
  CC0 1.0, fichier `LICENSE` du dépôt lu) en `core/src/main/resources/massifs-fr.bin` : 35 massifs en vigueur
  (`FR-01` à `FR-23`, `FR-40`, `FR-41`, `FR-64` à `FR-70`, `FR-72` à `FR-74`), 1 878 points (sans le point qui ferme
  chaque anneau), différences en millionièmes de degré, **8,5 Ko** compressés (8 537 octets). `fr.toolmap.core.avalanche.MassifMap` :
  massif d'un point (pair-impair), massifs d'un écran par leur boîte, point d'étiquette à l'intérieur de chaque massif ;
  un fichier abîmé ne donne aucun massif et se signale (`avalanche.massifs.read`). Un seul défaut des données : une
  bande d'environ 440 m sur la frontière espagnole que `FR-65` et `FR-66` décrivent tous deux ; un point de cette bande
  va au premier des deux (`MassifsTest` le vérifie et refuse tout autre recouvrement). CC0 ne demande aucune mention ;
  « Contours des massifs : EAWS » sera écrit dans la fiche de la couche (P41.1.7.5) par correction.

### 5.8 Autres pays (après la France)

Services EAWS publiant du **CAAML v6** (JSON), sans clé, relevés par camptocamp : Suisse (SLF,
`aws.slf.ch/api/bulletin/caaml/{lang}/json`), Euregio Tyrol – Haut-Adige – Trentin (`static.avalanche.report`,
CC BY 4.0), Autriche et Bavière (`static.lawinen-warnung.eu`), Italie AINEVA (`bollettini.aineva.it`), Val d'Aran
(`static.lauegi.report`). Même modèle une fois lu (niveau par bande d'altitude, orientations, problèmes). Licences de
chaque service à lire avant. **Plus tard** (réponse Pente 23 c, 2026-12-14) : rien sur les bulletins des autres pays
pour l'instant ; l'idée est dans `docs/idees-futur.md` et l'ancienne tâche P41.1.9 sort du plan.

### 5.9 Le bulletin sur les calques de l'utilisateur

- **IGN Pentes « selon le bulletin »** (Q6, réponse a, aperçus `08-ign-bulletin` et `15-fiche`) : une ligne nouvelle
  de sa fiche, « Selon le bulletin » avec un interrupteur, sous l'opacité qu'elle fait varier (`bulletinOpacity`). La
  couche garde **ses** couleurs (classes de pente de l'IGN, en degrés comme toute pente, Q2 : 30-35°, 35-40°, 40-45°,
  45° et +) ; le bulletin règle son opacité : **75 %** sur les versants signalés dans la bande d'altitude du niveau
  le plus fort, **55 %** sur ces versants dans l'autre bande, **30 %** (l'opacité d'aujourd'hui) ailleurs. Les
  couleurs de l'IGN gardent leur sens (la pente) et le niveau n'est que dans le bandeau « IGN Pentes · bulletin
  Mont-Blanc », à la même place que celui de la couche de risque et selon les mêmes règles (§ 5.6) : les quatre
  classes, puis « Opacité : 75 % sur les versants NW à E au-dessus de 2200 m (niveau 3), 55 % en dessous ; 30 %
  ailleurs », puis « Météo-France, 8 déc. à 16:00 · les couleurs disent la pente ». Quand la pastille « Légende » de
  la session des couches est à l'écran, ce bandeau ne se montre pas, comme celui de la couche de risque : ses lignes
  sont dans la légende (question 21, réponse de l'utilisateur le 2026-12-12 : « a, oui, comme le risque » ; § 5.12).
  La ligne nomme l'opacité, comme la fiche (« Opacité … 30 % ») : ses pourcents sont ceux de l'opacité, jamais une
  pente. Dans la fiche, la ligne « Selon le bulletin » dit de même « Opacité 75 % ou 55 % sur les versants du
  bulletin, 30 % ailleurs ». Recolorer IGN Pentes aux couleurs du niveau (`08-B`, non retenu) donnerait deux sens aux
  mêmes couleurs ; la laisser inchangée (C) n'est pas retenu non plus.
- **SnowBase Map « Neige du bulletin »** (Q7, réponse a, aperçu `09-neige-propose` ; « rien ne change », non retenu :
  `09-neige-actuel`) : une condition de plus du panneau
  (`displaySnowLine`) : versants NW, N, NE au-dessus de `LimiteNord`, versants SE, S, SW au-dessus de `LimiteSud`, E
  et W à mi-chemin, terrain plat à la plus haute des deux. Le « dès 1550 m » de « Rando Hiver » reste dans la ligne
  Altitude et reprend sans bulletin valable.
- Recolorer la **Pistes Layer** d'OpenSnowMap selon le risque : retiré (les pistes des domaines sont sécurisées, les
  colorer ferait croire le contraire).
- **Favori « Rando Hiver »** (Q8, réponse a, aperçus `15-calques-A`, `15-calques-A-modifie` et `15-calques-B`) : IGN Pentes et SnowBase Map y suivent le
  bulletin dès que les bulletins sont réglés, et reviennent aux réglages d'aujourd'hui sinon. La couche de risque
  s'ajoute à la main (le favori devient « Rando Hiver (modifié) ») ; non retenues : B (elle est dans le favori
  fourni, six cartes) et C (le favori ne suit pas le bulletin).
- Codé (P41.1.8.1) : `LayerConfig.displaySnowLine` et `bulletinOpacity` (gardés dans les favoris ; le premier compte
  comme condition d'altitude, le second comme opacité) ; `TerrainMask.snow` et `bop` (`BulletinOpacity` : 75, 55 et
  l'opacité du calque), `snow=1` et `bop=75,55,30` dans la requête ; un calque qui suit le bulletin ajoute `bra=…`
  à sa source (de nouveaux bulletins, de nouvelles tuiles) et, avec « Selon le bulletin », se dessine à 100 % dans le
  style : l'opacité est dans ses pixels. Sous un calque fusionné, ces deux réglages ne passent pas encore dans la
  recette.
- Codé (P41.1.8.2) : `BulletinTable` (par zone de la tuile : limites de neige nord et sud, altitude du bulletin,
  bande du niveau le plus fort, versants marqués, tous quand il n'en marque aucun) et `BulletinRaster` (facteur 0 à
  255 par pixel, multiplié dans le masque du calque). L'intercepteur lit le voisinage (gradient de Horn) et les
  massifs de la tuile pour tout calque qui suit le bulletin, même sans autre condition et aux zooms où il serait
  entier. En Kotlin seul pour l'instant (pas encore dans le moteur natif).
- Codé (P41.1.8.3) : ligne « Selon le bulletin » de la fiche d'IGN Pentes (`ign-pentes`) et condition « Neige du
  bulletin » du panneau, proposées tant que l'interrupteur « Bulletins d'avalanche » est allumé, avec ou sans clé
  (§ 5.3 ; sans clé, les allumer ouvre aussi Réglages ▸ Avalanche). La ligne du panneau dit le bulletin du massif du
  centre de la carte. Tout calque visible qui suit le bulletin fait télécharger les bulletins des massifs à l'écran,
  comme la couche de risque (`BulletinTargets.needs`).
- Codé (P41.1.8.4) : bandeau « IGN Pentes · bulletin Mont-Blanc » (`SlopesBanner`, choisi par `BulletinBanner`) :
  les quatre classes d'IGN, « Opacité : 75 % sur les versants NW à E au-dessus de 2200 m (niveau 3), 55 % en
  dessous ; 30 % ailleurs » (en dessous quand le niveau le plus fort y est ; « (niveau 2) ; 30 % ailleurs » avec un
  seul niveau ; « sur tous les versants » sans versant marqué), la source et « Bulletin ». Un seul bandeau, celui du
  calque le plus haut de la pile qui en a un ; hors massif ou sans bulletin valable au centre, pas de bandeau d'IGN
  Pentes.
- Codé (P41.1.8.5) : bulletins réglés (interrupteur allumé et clé : `AvalancheSettings.bulletinsSet`), la liste des
  favoris montre « Rando Hiver » tel que livré avec IGN Pentes « selon le bulletin » et SnowBase Map « au-dessus de
  la neige du bulletin » (`Workspaces.randoHiverWithBulletin`, `Favorites.followingBulletins`, `WorkspaceStore.setBulletins`) ; la version de
  l'utilisateur (« Mettre à jour ») garde ce qu'il a enregistré. Les deux formes sont « le favori livré » : pas de
  « Rétablir l'original », et l'enregistrer tel quel remet l'original (`Favorites.isShipped`). Dans « Cartes et
  calques », la deuxième ligne grise du calque le dit : « selon le bulletin », « au-dessus de la neige du bulletin ».

### 5.10 Les couleurs (Q3)

Retenu (réponse b) : **B**, l'échelle chaude sans vert ; A, C, D et E non retenus. Aperçus `05-A`, `05-B`, `05-C`,
`05-E` et `08-ign-bulletin` (D), même lieu (« Rando Hiver » au zoom 14), même bulletin d'exemple (niveau 3 au-dessus
de 2200 m, 2 en dessous, NW à E).

| Jeu | Niveaux 1 → 5 | Pour | Contre |
|---|---|---|---|
| **B, retenu** : échelle chaude, sans vert | crème `#FFECA0`, jaune `#FFCE40`, orange `#FF8800`, rouge `#D62418`, violet sombre `#601050` | aucun vert, donc rien qui dise « vas-y » ; clarté décroissante du 1 au 5, lisible par les daltoniens et en gris ; 2, 3, 4 proches de l'échelle européenne | le 1 et le 5 ne sont pas ceux du bulletin |
| A : échelle européenne (EAWS) | vert-jaune `#CCFF66`, jaune `#FFFF00`, orange `#FF9900`, rouge `#FF0000`, damier rouge et noir | les couleurs du bulletin et des pictogrammes de Météo-France | le 1 est vert : lu comme « sans danger » ; le jaune pur se voit mal sur un fond enneigé |
| C : une seule couleur | rouge, opacité 18 % → 86 % | rien à apprendre ; jamais vert | niveaux voisins difficiles à distinguer |
| D : IGN Pentes selon le bulletin | couleurs de pente de l'IGN | voir § 5.9 : c'est la réponse à « adapter IGN pente » | ne dit pas le niveau sur la carte |
| E : méthode de réduction | rouge seul, là où la pente dépasse la limite du niveau (2 : 40°, 3 : 35°, 4 : 30°, 5° de plus hors des orientations signalées) | simple | **déconseillé** : tout ce qui n'est pas rouge paraît permis ; ToolMap ne doit pas faire la méthode à la place de l'utilisateur |

Dans tous les jeux : bandeau sous les pastilles avec les chiffres 1 à 5 (§ 5.6), date et heure du bulletin en HH:mm,
phrase « Pentes de 30° et plus » (la pente minimale) ; les noms des niveaux (faible, limité, marqué, fort, très fort)
dans le bulletin.

**Les cases des niveaux** se dessinent à quatre endroits : le bandeau (34 × 19 dp), la feuille du bulletin
(`06-bulletin`, 30 × 22 dp), la page du bulletin complet (`06-bulletin-complet`, 30 × 22 dp) et la légende commune
des couches, dans sa section « Risque d'avalanche » (34 × 19 dp, celles du bandeau ; dessinée par la session des
couches, `calques-donnees.md` § 3.6). La fiche de la couche donne les niveaux en texte, sur sa ligne Bulletin.
Planche `05-cases` : chaque niveau des échelles B, A et C, au bulletin puis absent, en clair et en sombre. Partout,
les mêmes règles :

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

Textes approuvés tels quels (question 13, réponse a : « oui, telles quelles — Avec lien du bulletin »), en degrés
(Q2). « 30° » y est la pente minimale d'office : une autre valeur réglée (§ 5.6) s'y écrit à sa place.

- Bandeau de la couche, affiché tant qu'elle l'est (une feuille qui monte plus haut que lui se dessine par-dessus,
  § 5.6) :
  « Météo-France, 8 déc. à 16:00 · Pentes de 30° et plus. Une pente sans couleur n'est pas sûre. »
- Première activation (interrupteur du catalogue), une seule fois, dialogue centré « Risque d'avalanche » : « Cette
  couche colore les pentes de **30° et plus** selon le bulletin de Météo-France de leur massif et de leur
  altitude. » ; « Une pente sans couleur **n'est pas sûre** : le bulletin ne voit ni les plaques locales ni la neige
  du jour, et le relief est calculé au pas de 30 m. » ; « Lisez le bulletin complet avant de partir. » ; boutons
  « Annuler » et « Afficher » (aperçu `16-icones-B`, la dernière phrase dans le cadre retenu à la question 20,
  ci-dessous ; sans le cadre : `16-premiere-fois`).
- **Le lien du bulletin** (Q13, « Avec lien du bulletin » ; question 18, réponse de l'utilisateur le 2026-12-12 :
  « a, oui, les deux — Rajoute quelque icône pour guidé le regard mais le text doit rester defacto au bulletin ») :
  dans cette dernière phrase, « bulletin complet » est un lien, souligné, dans la couleur des boutons (#163A4A, en
  gras moyen) ; la phrase reste telle quelle. Il ouvre le bulletin complet du massif du centre de la carte (§ 5.6)
  s'il est sur le téléphone, sinon la page de Météo-France dans le navigateur (§ 5.2) ; hors de tout massif, la page
  générale des bulletins. ← ramène au dialogue, qui attend toujours « Annuler » ou « Afficher ». Sur la carte,
  l'action « Bulletin » du bandeau ouvre la feuille du bulletin, dont la ligne « Bulletin complet » mène au même
  texte (§ 5.6).
- **Le cadre du bulletin** (question 20, réponse de l'utilisateur le 2026-12-12 : « b, la phrase dans un cadre » ;
  aperçu `16-icones-B`, la forme retenue du dialogue ; les phrases et le lien ne changent pas) : la dernière phrase,
  « Lisez le bulletin complet avant de partir. », dans un cadre #E2ECEF (le gris des vignettes,
  `MaterialTheme.toolMap.tile`) à coins de 12 dp, 14 dp sous la phrase précédente, marges intérieures de 11 dp en
  haut et en bas, 12 dp à gauche et 10 dp à droite ; devant, l'icône du bulletin (`article`, celle de la ligne
  « Bulletin complet » de la feuille du bulletin), derrière, un chevron, tous deux de 20 dp, à 12 dp du texte, dans
  la couleur du lien (#163A4A) ; le texte garde sa couleur, et « bulletin complet » son soulignement. Tout le cadre
  est une seule cible, qui ouvre le bulletin complet comme le lien. Le dialogue grandit de 47 dp (404 dp au lieu de
  357). Non retenus : **A** (aperçu `16-icones-A`), une icône devant chaque phrase, et **C** (aperçu `16-icones-C`),
  une icône dans la phrase, devant le lien. Sans icône, tel que validé à la question 18 : aperçu `16-premiere-fois`.
- Pas de vert, pas de mot « sûr », « autorisé », « OK » pour dire une pente ou un niveau (le bouton « OK » d'un
  dialogue de réglage, comme « Pente minimale », valide le réglage, comme dans « Zoom du calque ») ; pas de couleur
  sous la pente minimale.
- Bulletin absent, expiré, hors saison, massif sans bulletin : pentes de 30° et plus en gris uni et un bandeau gris :
  « Bulletin du 7 déc. expiré » ; « Pentes de 30° et plus en gris : aucun niveau sans bulletin valable. » ;
  « Connectez-vous pour le mettre à jour. » ; action « Réessayer » (aperçu `06-sans-bulletin`). Jamais l'absence de
  couleur.

### 5.12 Légende (pour la pastille commune des couches)

Ce que montrent la légende de la couche « Risque d'avalanche » et celle d'IGN Pentes selon le bulletin. La session
des couches (`p41-couches`) dessine une pastille « Légende » commune à toutes les couches et reprend d'ici les
couleurs, les libellés et l'ordre ; le bandeau du § 5.6 est la forme dessinée ici (aperçus `05`, `08-ign-bulletin`,
`06-sans-bulletin`). Réponse de l'utilisateur à la question 19 de la session des couches, le 2026-12-12 (« a, le
risque dans la légende ») : quand la pastille « Légende » est à l'écran, le bandeau ne se montre pas ; ses lignes et
son action « Bulletin » sont dans la section « Risque d'avalanche » de la légende, qu'un appui sur la pastille ouvre.
Quand la couche de risque est la seule couche de données à l'écran (par exemple ajoutée à « Rando Hiver », comme dans
tous les aperçus d'ici), elle garde son bandeau, sans pastille. Le bandeau d'IGN Pentes selon le bulletin (§ 5.9)
suit la même règle (question 21, réponse de l'utilisateur le 2026-12-12 : « a, oui, comme le risque »). Comment la
pastille et sa légende se dessinent est l'affaire de la session des couches (son aperçu `15-legende` ; la pastille
validée le 2026-12-12, sa note 9 : « a, oui, c’est bon »). Les couleurs sont pures : sur la carte, un niveau se voit
à 78 % ou 30 % sur le fond (§ 5.6), et sous les couches qui le recouvrent dans la pile, celles du relief au départ
(§ 5.13).

**Ranger le bandeau** (question 35 de cette session, réponse de l'utilisateur le 2026-12-15 : « b, dans la pastille
« Légende » » ; aperçus `66-B-*`). Un ✕ (24 dp, couleur du texte du bandeau) au bout de la ligne des niveaux range le
bandeau dans la pastille « Légende ». Le choix est gardé (`AvalancheSettings.riskBannerHiddenAt`,
`slopesBannerHiddenAt`, `BannerHiding` de `:core`) : il vaut au prochain lancement, au changement de massif et à
l'arrivée d'un nouveau bulletin. Le bandeau se rouvre seul, une fois, quand le plus haut niveau du massif du centre
dépasse celui du moment où il a été rangé. Le bandeau d'IGN Pentes selon le bulletin a son propre ✕ et son propre
choix. Les bandeaux gris (sans bulletin valable) n'ont pas de ✕ : ils restent à l'écran. Codé le 2026-12-15. La
pastille montre la légende d'un bandeau rangé même quand la couche de risque est la seule couche de données à l'écran.
L'utilisateur la veut en haut à droite (même réponse : « mettre legend en haut à droite pour libérer de l'espace au
centre de l'écran ») : à montrer en aperçu avec la session des couches avant le code.

**Couche « Risque d'avalanche »**, échelle B (Q3, réponse b), dans l'ordre des niveaux, de 1 à 5 : de gauche à droite
comme dans le bandeau, de haut en bas dans une liste. Les noms sont ceux de l'échelle européenne, comme dans le
bulletin :

| Niveau | Libellé | Au bulletin : couleur, chiffre | Absent du bulletin : couleur, chiffre |
|---|---|---|---|
| 1 | 1 · faible | #FFECA0, #122027 | #FFF8DB, #122027 |
| 2 | 2 · limité | #FFCE40, #122027 | #FFECB6, #122027 |
| 3 | 3 · marqué | #FF8800, #122027 | #FFD29E, #122027 |
| 4 | 4 · fort | #D62418, blanc | #EFACA7, #122027 |
| 5 | 5 · très fort | #601050, blanc | #C3A4BC, #122027 |

- **Au bulletin** : la couleur pleine, cerclée de 2 dp dans la couleur du texte (#122027 en thème clair, #DDE7EA en
  sombre) ; **absent** : la couleur mêlée à 62 % de blanc, un filet de 1 dp noir à 12 %, sans anneau. C'est l'anneau
  qui dit les niveaux du bulletin, pas la couleur (§ 5.10).
- **Lignes**, dans cet ordre, celles du bandeau : le titre (« Risque d'avalanche · Mont-Blanc », le massif du centre
  de la carte) ; les niveaux du jour (« 3 au-dessus de 2200 m, 2 en dessous · surtout NW à E » ; quand le niveau
  change dans la journée, la carte montre le plus fort, Q5, réponse a) ; la source et la pente (« Météo-France, 8 déc.
  à 16:00 · Pentes de 30° et plus. Une pente sans couleur n'est pas sûre. », avec la pente minimale réglée) ; l'action,
  « Bulletin » (§ 5.6, question 19).
- **Sans bulletin valable** (absent, expiré, hors saison, massif sans bulletin ; aperçu `06-sans-bulletin`) : aucun
  niveau, aucune case ; une seule entrée grise, la couleur des pentes sur la carte : gris #6B737A à 42 % (sur la
  carte, dès la pente minimale) ; lignes « Bulletin du 7 déc. expiré » ; « Pentes de 30° et plus en gris : aucun
  niveau sans bulletin valable. » ; « Connectez-vous pour le mettre à jour. » ; action « Réessayer » ; fond du bandeau
  #E2ECEF (`surfaceVariant`). Jamais l'absence de couleur ni de légende. Hors saison et sans clé, la première ligne
  dit pourquoi (« Pas de bulletin (hors saison) », § 5.4 ; clé absente, § 5.3) : textes à montrer en aperçu avant le
  code.
  Codé (P41.1.7.4.4) : le bulletin le plus récent gardé a expiré (`RiskBannerExpired`, « Réessayer » redemande le
  massif aussitôt, hors du calendrier) ; de nuit, le bandeau garde le thème clair (la nuit n'assombrit que les cartes).
  Codé le 2026-12-14 (réponses Pente 26 a et 27 a, `RiskBannerMissing`, `RiskBulletins.Missing`), dans cet ordre :
  sans clé, « Pas de clé Météo-France » ; « Pentes de 30° et plus en gris : aucun niveau sans bulletin. » ;
  « Ajoutez votre clé dans Réglages ▸ Avalanche. » ; action « Réglages » (ouvre cet onglet). Hors saison (la dernière
  demande du massif n'a rien trouvé), « Pas de bulletin (hors saison) » ; « Météo-France publie les bulletins pendant
  la saison de ski. » ; « Réessayer ». Bulletin expiré : ci-dessus. Aucun bulletin jamais reçu, « Pas de bulletin
  valable » ; « Connectez-vous pour le recevoir. » ; « Réessayer ». La deuxième ligne des deux derniers est celle du
  bulletin expiré (rapport § 60, rendus `rendus/60-*.png`).

**IGN Pentes selon le bulletin** (Q6, réponse a ; aperçu `08-ign-bulletin`) : ses quatre classes, dans l'ordre de la
pente, en degrés (Q2) : 30-35° #FAE128, 35-40° #F0A523, 40-45° #CD2323, 45° et + #A02878 ; puis « Opacité : 75 % sur
les versants NW à E au-dessus de 2200 m (niveau 3), 55 % en dessous ; 30 % ailleurs » et « Météo-France, 8 déc. à
16:00 · les couleurs disent la pente » (§ 5.9). Sans bulletin valable, la couche reprend partout l'opacité de sa
fiche (30 % dans « Rando Hiver ») ; sa légende garde ses quatre classes et dit « Opacité 30 % partout : aucun
bulletin valable » sur le fond gris #E2ECEF : sans aperçu, à montrer avant le code.

**Thème sombre et mode nuit** : mêmes couleurs de niveaux ; les couleurs du bandeau suivent le thème (§ 5.6, aperçus
`20-sombre`, `20-nuit`).

### 5.13 L'ordre des couches

L'ordre est celui de la pile des calques, que l'utilisateur règle comme pour toute carte ou tout calque (Ordre ▸ ↑ ↓
de la fiche) : aucun ordre n'est imposé entre la couche de risque et les autres (réponse de l'utilisateur à la
question 20 de la session des couches, le 2026-12-12 : « pas de choix — Selon l'ordre des calques, comme tout les
cartes / calques »). La carte, la légende et le bandeau suivent la pile. Ce qui suit n'est que l'**ordre de départ**,
celui que donnent les ajouts.

Ordre de départ, de haut en bas, quand tout est ajouté (la place des couches du relief : réponse de l'utilisateur à
la question 9 de la session « Soleil, ombre du relief, vue d'ici », le 2026-12-09 : « b, tout au-dessus ») :

1. les couches de la session du relief : l'ombre du relief, l'orange du soleil, la zone visible ;
2. la couche « Risque d'avalanche » ;
3. IGN Pentes (montagne), selon le bulletin ou non ;
4. les autres calques et le fond, dans l'ordre du favori (« Rando Hiver » : Traces_ski_yeti_api, Pistes Layer,
   SnowBase Map, puis son fond, IGN SCAN 25 Touristique).

- **À l'ajout** : la couche de risque se place en haut de la pile, sous les couches du relief déjà là, comme tout
  calque ajouté par « Cartes disponibles » (règle commune avec la session des couches) : « 1re carte sur 6 » dans
  « Rando Hiver (modifié) », sans couche du relief (aperçu `06-fiche-risque`) ; une couche du relief ajoutée ensuite
  se place au-dessus d'elle (règle de sa session). Puis l'utilisateur la monte ou la descend comme tout calque
  (Ordre ▸ ↑ ↓ de la fiche).
- **Sous l'ombre et l'orange du soleil**, les couleurs des niveaux changent (plus sombres, ou tirées vers l'orange) :
  la légende (§ 5.12) montre leurs couleurs pures. Les deux couches se voient ensemble sur l'aperçu
  `14-favori-couverture-carte` de la session des couches (le jaune du niveau 2 sous l'ombre du relief à 13:00 et le
  soleil de face) ; aucun aperçu d'ici ne les montre ensemble.
- **Les zones de quiétude de la faune** (session des couches, `calques-donnees.md` § 3.7, favori « Couverture ») : ni
  au-dessus ni au-dessous d'office ; comme tout calque, elles prennent leur place dans la pile à l'ajout, puis celle
  que l'utilisateur leur donne (même réponse, question 20 de la session des couches). Sous la couche de risque, à
  78 % sur ses versants, leurs points et leurs bords se perdent là où la pente dépasse 30° (image `19-ordre-B` de la
  session des couches) ; au-dessus, ils restent visibles (`14-favori-couverture-carte`). L'ordre de départ du favori
  « Couverture » est celui de la session des couches.
- **Un seul bandeau** : celui de la plus haute des couches qui en ont un (§ 5.6), et seulement sans la pastille
  « Légende » (§ 5.12).

## 6. Zones (N2)

### 6.1 Trois sortes de zones (Q10)

Retenu (réponse a) : pays, massifs et zones de Croquis (B, pays et massifs seulement, non retenue). Aperçus
`12-zone-pays`, `12-zone-massif` et `13-zone-forme`. La ligne Zone du panneau ouvre la feuille **« Zone du
calque »** à la place du panneau (← revient aux conditions, ✕ ferme) ; elle s'applique tout de suite, comme le
panneau : pas d'Annuler / OK.

- En haut, **Dedans | Dehors** (« appliqué tout de suite ») : « Seulement en Suisse » ou « Partout sauf en Suisse ». La note « appliqué tout de suite » est à droite des
  boutons quand son mot le plus long y tient ; sinon elle passe sous eux, alignée à gauche (écran étroit, texte agrandi ;
  réponse « Pente 37 », A, choix par défaut du 2026-12-16). Dedans et Dehors gardent leur largeur et s'élargissent
  seulement quand leur nom ne tient plus. Les noms des onglets Pays, Massif et Croquis ne sont jamais coupés : 4 dp de
  marge de chaque côté, et, quand un nom ne tient toujours pas dans son tiers (texte 2 fois plus grand), les trois noms
  sont juste assez réduits pour tenir.
- Onglet **Pays** : « Rechercher un pays », cases à cocher (plusieurs pays possibles) ; en bas « Contours des pays :
  © contributeurs OpenStreetMap (ODbL) », la forme que l'application écrit déjà (`strings.xml`).
- Onglet **Massif** : « Rechercher un massif », massifs des bulletins groupés par service (« France · Météo-France » ;
  « Suisse · SLF (2e étape) » grisé tant que les autres pays sont à faire, § 5.8) ; en bas « Contours des massifs : EAWS (CC0) ».
- Onglet **Croquis** : les zones tracées avec l'outil Forme ▸ Zone de Traces ▸ Croquis (« Croquis du 8 déc. · zone 1 »,
  sous-titre : le motif et la couleur comme Croquis les écrit, et le nombre de points : « Contour bleu · 6 points »,
  « Hachures rouges : Interdit · 9 points »), une seule à la fois ; le contour s'affiche avec son motif tant que la
  feuille est ouverte. La condition garde l'id **et une copie** du contour : une
  zone supprimée de Croquis ou partagée avec un favori garde son effet.
- Un éditeur de forme propre au panneau : retiré (il referait l'outil Forme de Croquis).

> **Codé (P41.2.3, 2026-12-13)** : `maps/ZoneSheet.kt` (`LayerZoneSheet`, `ZoneFormOverlay`), ligne Zone du panneau
> (`DisplayConditionsPanel`, entre Orientation et Neige du bulletin, comme cette dernière : nom, pastille à crayon
> qui rouvre la feuille, ✕), entrée « Zone » de « + Ajouter une condition » (elle ouvre la feuille ; la ligne
> n'apparaît qu'au premier choix), phrase « … dans la zone Suisse » / « … hors de la zone Suisse » ; pastille
> « Suisse », « Hors de Suisse », « Hors d'Italie », « Hors du Mont-Blanc » ; ET / OU dès qu'une zone et la plage de
> zoom sont posées (`LayerConfig.hasDisplayConditions`). Pays dans l'ordre : cochés, puis ceux à moins de 300 km du
> centre de la carte du plus proche au plus loin (`CountryMap.nearby`), puis les autres par ordre alphabétique ;
> recherche sans accents (`CountryNames`, noms français du système, `XKX` → Kosovo). Massifs : les 35 de Météo-France
> par numéro (`MassifNames`, noms d'EAWS) ; « Suisse · SLF (2e étape) » : titre grisé seul, sans lignes, tant que
> les autres pays sont à faire (§ 5.8). Croquis : `SketchZones` (formes fermées de Croquis, une zone par forme, numérotées dans leur croquis) ; la
> condition garde le nom (« Croquis du 8 déc. · zone 1 ») avec la copie du contour ; contour tracé sur la carte
> avec le motif et la couleur de Croquis, ou en turquoise quand la zone n'est plus dans Croquis. Comparaisons :
> `docs/previews/p41-pente-zone/rendus/56-*.png` (rapport § 56).

### 6.2 Contours des pays (Q11)

| Choix | Licence | Précision | Poids (compressé, mesuré) |
|---|---|---|---|
| **Pays du monde à 100 m, dérivés d'OpenStreetMap** (paquet `@geo-maps/countries-maritime-100m`), **retenu** (réponse a) | ODbL 1.0 : « © contributeurs OpenStreetMap (ODbL) » (la forme de `strings.xml`) dans « À propos » et sous l'onglet Pays, contours fournis sous la même licence | ≈ 100 m | Europe 95 721 points → 345 Ko ; monde 558 039 points → 2,0 Mo ; France 49 Ko (outre-mer compris), Suisse 8 Ko, Italie 14 Ko |
| Natural Earth 1:10 000 000 (`world-atlas`), non retenu | domaine public | ≈ 1 km : une carte nationale peut déborder ou manquer d'un kilomètre près d'une frontière | ≈ 1 Mo pour le monde (non mesuré en binaire) |
| Massifs et formes seulement, pas de pays (aperçu `12-Q11D-sans-pays` : une frontière se trace à la main dans Croquis), non retenu | — | — | 0 |

Retenu : le monde à 100 m dans l'APK (l'Europe seule, B, non retenue) (2 Mo, ≈ 2,4 % d'un APK de 85 Mo), sans téléchargement ni serveur. Une erreur
de 100 m vaut 15 pixels au zoom 14 : sur une frontière de crête, on peut voir la carte voisine sur une bande étroite.
La partie maritime des pays (eaux territoriales) est sans effet en montagne.

> **Codé (P41.2.2, 2026-12-13)** : `core/src/main/resources/countries-100m.bin` (écrit par
> `tools/p41-pente/countries.py`) : 250 pays, 556 886 points, **1 980 044 octets** (déjà compressés : autant dans
> l'APK), un bloc gzip par pays ; `CountryMap` lit l'index, puis le seul contour d'un pays qu'une zone nomme (les
> quatre pays des Alpes en ≈ 4 ms sur la machine de build). France et Italie se raccordent sans couture le long du
> Mont-Blanc. Mention dans « Aide et à propos » ▸ « Cartes et données » (2026-12-14, réponse Pente 29 a, aperçu
> `docs/previews/p41-pente-zone/rendus/55-a-propos-credits.png`) : « Contours des pays » (« © contributeurs
> OpenStreetMap (ODbL), paquet geo-maps à 100 m ») et « Massifs des bulletins » (« EAWS (CC0) ») ; celle de l'onglet
> Pays vient avec la feuille (P41.2.3). Depuis P41.2.3, le fichier est en version 2 : l'index donne aussi le rectangle de chaque pays
> (pays proches sans lire leurs contours), **1 984 090 octets**.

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
- Codé (P41.2.1) : `fr.toolmap.core.zone` : `ZoneCondition` (`LayerConfig.displayZone`, gardée dans les favoris,
  copie du contour d'une zone de Croquis comprise), `ZoneRef` (l'adresse : `zone=c:FRA,in`, plusieurs pays séparés
  par des virgules, `zone=c:CHE,ITA,out`, le dernier mot dit dedans ou dehors ; `zone=m:FR-03,in` ;
  `zone=f:<id>.<version>,in`, la version étant une empreinte des points de la copie), `ZoneShape` (découpe en cases de
  zoom 8 gardées en mémoire), `ZoneArea` (tri rapide, remplissage). Plusieurs pays ou massifs : l'union des segments de
  chaque sous-rangée, sans couture le long d'une frontière commune. Les contours d'une zone de Croquis sont retrouvés
  par `ZoneForms`, rempli là où l'adresse d'un calque est construite (`LayerElevation.maskOf`). Dans l'intercepteur
  (`ZoneAreas`), la zone passe avant tout : une tuile hors zone ne lit ni altitude ni tuile (404) ; une zone seule ne
  lit jamais d'altitude ; une tuile traversée est découpée, avec les conditions de terrain quand il y en a. Un contour
  inconnu (pays avant P41.2.2) : le calque est dessiné sans sa zone, le bogue signalé une fois. Mesure (JVM de la
  machine de build, `ZoneRasterTest`) : 0,3 à 0,6 ms pour remplir une tuile de zoom 14 traversée. Pas encore : la zone
  sous un calque fusionné (comme « Neige du bulletin »), à l'impression (§ 8).

### 6.4 L'exemple Chamonix–Zermatt

Aperçus `11` (cartes suisse et italienne dessinées d'après le relief, OpenStreetMap en France). L'exemple **suppose
deux cartes ajoutées par l'utilisateur** :
« Cartes disponibles » n'a ni carte suisse ni carte italienne ; il faut une carte suisse ajoutée du « Catalogue en
ligne » (Swisstopo) et une carte italienne importée (.aqx), au-dessus du fond du favori (IGN SCAN 25 Touristique
dans « Rando Hiver » ; OpenStreetMap dans les aperçus, qui ne montrent plus le SCAN 25 depuis le 2026-12-09). Avec une
zone
« Suisse » sur la carte suisse et « Italie » sur l'italienne, chaque carte s'arrête à sa frontière et la carte du
dessous apparaît ailleurs ; rien n'est téléchargé hors de son pays (§ 4.3). Aujourd'hui, la carte du dessus couvre
les autres partout où elle a des tuiles.

## 7. Saison (Q12)

Retenu (réponse a) : aperçu `14-saison` ; `14-B-mois` et `14-C-prereglages` non retenus. La ligne Saison ouvre le dialogue « Saison du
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

> **Codé (P41.2.4, 2026-12-13)** : `LayerConfig.displaySeason` (`Season`, `fr.toolmap.core.layers` : jours écrits
> `mois × 100 + jour`, `1201` = 1er décembre ; gardée dans les favoris et la sauvegarde) ; `LayerSeason` : hors saison,
> le calque est éteint dans le style (`StackToStyle`, la date du téléphone `LocalToday`, relue au retour au premier plan
> et à minuit), sauf avec OU et une plage de zoom : il reste alors entier dans sa plage de zoom (la saison est une des
> conditions des autres zooms). Un calque en mode de fusion au-dessus ne le dessine plus non plus. Ligne Saison du
> panneau (pastille « 1 déc. au 30 avr. » à crayon, ✕), entrée « Saison » de « + Ajouter une condition » (elle ouvre le
> dialogue ; la ligne n'apparaît qu'au premier OK), phrase « … du 1er décembre au 30 avril seulement », ligne de la
> fiche « 1 déc. au 30 avr. · à partir du zoom 13 » ; « Inactif en cette saison » (fiche), « inactif en cette saison »
> (liste). Dialogue `SeasonDialog` : OK grisé tant qu'un seul champ est rempli. 1er janvier et 29 février testés
> (`LayerSeasonTest`). Comparaison : `docs/previews/p41-pente-zone/rendus/57-saison.png` (rapport § 57).

## 8. Impression, favoris, sauvegarde, partage

- **Impression et PDF** : les tuiles passent par l'intercepteur, les conditions s'appliquent. La couche de risque
  imprime sa légende (§ 5.12), le massif, la date et l'heure du bulletin et la phrase « Pentes de 30° et plus » (la
  pente minimale réglée, en degrés : Q2) ; un bulletin expiré ne s'imprime pas (gris uni).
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
| `bera.page` | prévu : aucun navigateur pour ouvrir la page de Météo-France (`ActivityNotFoundException`) |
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
- Bulletins hors ligne : réseau coupé en montagne, bulletin expiré le lendemain, bulletin complet lu sans réseau.
- Adresse de la page de Météo-France d'un massif, et de la page générale des bulletins (§ 5.2).
