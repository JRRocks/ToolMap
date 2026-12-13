# Calques de données : réseau mobile et zones de quiétude de la faune (P41.12, P41.13)

> Conception du 2026-12-08 (session cloud `p41-couches`, consigne `docs/BRIEF-p41-couches.md`) des propositions N15 et
> N16, retenues par l'utilisateur le 2026-12-08 (`docs/plan-propositions-2026-12.md` § 3.6). **Codage commencé le
> 2026-12-13** (ordre de la session principale ; ADR-170 et suivants, état au rapport, dernière section) ;
> aperçus `docs/previews/p41-couches/index.html` (PNG dans `docs/previews/p41-couches/img/`), questions
> `docs/previews/p41-couches/questions.md`, sources, mesures et découpage en tâches
> `docs/previews/p41-couches/rapport.md`. Aperçus refaits le même jour sur les captures réelles de l'application,
> après le contrôle sur émulateur de la session principale (rapport § 10), puis corrigés le 2026-12-09 après ses
> contre-essais (rapport § 12 à 14 et § 16 à § 19) : les textes, formats et chiffres de cette spec sont ceux des
> aperçus.
>
> **Réponses de l'utilisateur du 2026-12-09** (questions 1 à 16, relayées par la session principale ; rapport § 15) :
> appliquées ici, notées « **choix n x** » ; les variantes écartées sont retirées de la spec (elles restent dans
> l'historique du dépôt ; `questions.md` cite chaque réponse et nomme les variantes non retenues). Ses notes ont
> ajouté trois écrans nouveaux : le favori fourni **« Couverture »** (§ 3.7), **une seule pastille « Légende »** pour
> toutes les couches de données (§ 3.6) et les **options de la ligne du réseau** au point central (§ 4.8). Depuis la
> même date, aucun aperçu ne montre le SCAN 25 de l'IGN ni une autre carte de la clé `ign_scan_ws` (règle 11 du plan
> détaillé, réponse 1 a sur les licences).
>
> **Réponses de l'utilisateur du 2026-12-12** (4e page de choix, relayées par la session principale ; rapport § 20) :
> les trois écrans nouveaux sont **validés** avec les choix faits pour les dessiner (notes 8, 9 et 10 : « a, oui,
> c’est bon ») ; les questions 17 à 21 ont leur réponse, appliquée ici et notée « **choix n x** » comme les autres :
> 17 a (l'ombre de maintenant, § 3.7), 18 a (« Zones enregistrées », § 3.7), 19 a (le risque dans la légende, § 3.6)
> et 21 a (un seul groupe, § 3.1) ; pour la 20, « pas de choix — Selon l'ordre des calques, comme tout les cartes /
> calques » : aucun ordre imposé, celui du favori n'est qu'un ordre de départ (§ 3.7). La spec du relief a repris le
> même jour le nom « Ombre du soleil » et sa ligne dans « Données ouvertes » (§ 3.1).

Mots de l'utilisateur sur N15 (2026-12-08) : « 1 mode calculé selon la position des antennes, 1 mode calque des
carte déjà créé par des services en ligne ».

## 1. Ce que l'on veut

| | Réseau mobile (N15) | Zones de quiétude de la faune (N16) |
|---|---|---|
| Question du terrain | Où le téléphone capte-t-il ? Où monter pour appeler ? Pourquoi un membre du groupe ne donne plus de nouvelles ? | Où la faune sauvage (tétras-lyre, aigle royal, bouquetin…) a-t-elle besoin de calme, et quand ? |
| Données | Antennes de l'ANFR (mode **Calculé**), cartes de couverture de l'ARCEP « Mon réseau mobile » (mode **Carte ARCEP**) | Zones sensibles de Biodiv'Sports (espèces, mois, pratiques concernées, zones réglementaires) |
| Hors ligne | Enregistré avec la zone hors ligne | Enregistré avec la zone hors ligne |
| Date | La date des données (antennes, carte) se lit dans la fiche du calque et dans le téléchargement ; la source, dans les crédits de la carte | idem, et dans la fiche de chaque zone |
| Honnêteté | Une couverture **théorique** : le mode Calculé ne voit ni la forêt ni les bâtiments et se trompe d'un vallon à l'autre (§ 9) ; la carte de l'ARCEP est déclarée par les opérateurs | Seulement les massifs où des partenaires ont saisi des zones ; une zone absente ne veut pas dire « pas de faune » |

Les deux calques sont **des calques comme les autres** : ils entrent dans la pile « Cartes et calques », se
cachent d'un œil, ont une opacité, des conditions d'affichage, un ordre, et se gardent dans les favoris. Ce qui les
distingue : ToolMap **dessine lui-même leurs tuiles** à partir de données stockées sur le téléphone, au lieu de les
demander à un serveur de tuiles. On les appelle ici **calques de données**.

## 2. Données

Le détail des vérifications (liens, essais d'accès, comptes, poids mesurés, ce qui n'a pas pu être vérifié) est
dans le rapport, `docs/previews/p41-couches/rapport.md` § 2 et § 4. Les serveurs officiels (data.anfr.fr,
data.gouv.fr, data.arcep.fr, biodiv-sports.fr, data.geopf.fr) n'étaient pas joignables depuis la session de
conception : ce qui suit vient de leurs fichiers publiés ailleurs (copies publiques, code des services) et de
mesures sur ces copies.

| Jeu | Ce qu'il donne | Accès | Licence | Rythme | Poids |
|---|---|---|---|---|---|
| ANFR, observatoire 2G/3G/4G/5G (`observatoire_2g_3g_4g`, data.anfr.fr) | Une ligne par émetteur : opérateur, support (`sup_id`), système (« LTE 800 », « 5G NR 3500 »), génération, statut, date, hauteur du support, coordonnées décimales, azimuts (`90\|210\|330`) | API D4C compatible OpenDataSoft v1 (`/d4c/api/records/1.0/search/`, 10 000 lignes au plus par requête ; filtre géographique annoncé « pas encore supporté » par la documentation, vu marcher chez un tiers) ; CSV hebdomadaire | Licence Ouverte 2.0 | Hebdomadaire | France : 816 209 lignes, 192 Mo de CSV (9,2 Mo en 7z). Un point par support et opérateur : 130 083 points, **2,5 Mo en gzip** |
| ANFR, installations de plus de 5 W (data.gouv.fr) | Tables : supports, antennes (**hauteur au-dessus du sol** `AER_NB_ALT_BAS`, azimut par antenne), émetteurs, bandes | Zip mensuel | Licence Ouverte 2.0 | Mensuel | 65 Mo zippé, 376 Mo décompressé |
| ARCEP, Mon Réseau Mobile, couvertures théoriques | Polygones par opérateur, technologie et usage, niveaux « très bonne », « bonne », « limitée » (2G, 2G/3G voix, 4G) | 19 GeoPackage 7z pour la métropole (`data.arcep.fr/mobile/couvertures_theoriques/<AAAA_Tn>/…`) ; **aucun service de tuiles public** | Licence Ouverte (citer « Arcep, Mon Réseau Mobile » et la date) | 4G chaque trimestre, 2G/3G aux T2 et T4 | 4G seule : ≈ 1,3 Go compressés, 3 Go décompressés |
| Biodiv'Sports (LPO AURA et partenaires) | Zones sensibles : espèce ou zone réglementaire, 12 mois de période, pratiques, texte, structure, géométrie | API Geotrek v2 (`/api/v2/sensitivearea/?in_bbox=…&period=ignore&format=geojson&page_size=1000`) | **Aucune licence trouvée** ; publié en citant la source (choix 15 b, § 5.5) | En continu (`updated_after`) | France : ≈ 1 360 zones toutes périodes ; quelques dizaines de Ko pour un massif |

### 2.1 Où ToolMap prend les données (choix 13 a)

**La CI de ToolMap prépare les jeux lourds** et les publie dans une release du dépôt public
(`donnees-<jeu>-<date>`), l'application les télécharge comme des tuiles ; Biodiv'Sports, petit, se demande
directement à son API.

- **Antennes** : un fichier France « un point par support et opérateur » (position, hauteur du support et, si le jeu
  de plus de 5 W est joint, des antennes ; systèmes, bandes, azimuts par système, date de mise en service), sans les
  « Projets approuvés » : 2,5 Mo en gzip. Préparé chaque mois par un workflow (`donnees-anfr.yml`) depuis le CSV de
  l'ANFR ; l'application le télécharge une fois en entier (pas de requête par zone, partout hors ligne ensuite) et
  le met à jour s'il a plus d'un mois.
- **Cartes ARCEP** : chaque trimestre, un workflow (`donnees-arcep.yml`) télécharge les GeoPackage, les
  **rasterise en classes** (§ 4.5) sur la grille des tuiles au zoom 12, et publie un fichier de tuiles par
  opérateur et usage. L'application en prend les tuiles de la zone, comme pour une carte.
- **Biodiv'Sports** : directement depuis l'application, par rectangle (zone enregistrée ou écran), pas de copie
  chez ToolMap (aucune licence ne dit qu'on peut la redistribuer ; le choix 15 b publie en citant la source, § 5.5).

## 3. Le calque de données, nouveau genre de calque

### 3.1 Dans la pile

- **Source intégrée** : chaque jeu est une `TileSource` fournie par l'application (comme `terrarium` ou la
  couverture des tuiles stockées), `isLayer = true`, avec un serveur au schéma réservé `toolmap-data:<jeu>`
  (`toolmap-data:reseau`, `toolmap-data:quietude`), comme `offline://stored-tiles` (ADR-014) ou `toolmap-map:`
  (ADR-031). Elle n'a ni URL de serveur, ni AQX, ni « Mettre à jour » de carte ; elle ne s'exporte pas en AQX.
- **Crédits** : comme toute source, elle porte sa mention (`copyright` : « ANFR » en mode Calculé, « ARCEP » en mode
  Carte ARCEP, celle de ce qui est dessiné en mode Auto, « Biodiv'Sports ») ; la ligne des crédits de la carte
  (`Credits.short`, montrée 4 s à chaque changement de cartes) nomme les sources des calques visibles du bas de la
  pile vers le haut, chacune une fois (aperçu 07-quietude-carte-A : « © OSM · Biodiv'Sports » ; favori « Couverture »,
  aperçu 14-favori-couverture-carte : « © OSM · ANFR · Météo-France · Mapzen · Biodiv'Sports », et, le risque monté
  au-dessus des zones par l'utilisateur, aperçu 19-ordre-change : « © OSM · ANFR · Biodiv'Sports · Météo-France ·
  Mapzen » ; les mentions du risque d'avalanche et de l'ombre viennent de leurs specs). Le crédit complet de chaque
  source : « Plus ▸ Détails » de la fiche du calque (§ 5.5 pour Biodiv'Sports).
- **Tuiles dessinées** (ADR-171) : MapLibre demande les tuiles du calque à l'hôte des cartes,
  `https://tiles.toolmap.local/<jeu>/{z}/{x}/{y}?data=<réglages>` ; `TileInterceptor` reconnaît la source de données
  et demande la tuile à un `DataTileRenderer`, qui la dessine à partir des données stockées et la rend en PNG
  (encodeur rapide du moteur natif quand il est là, `Compute.encodePng`). Une tuile dessinée **n'est jamais
  stockée** : seules les données le sont. Pas de donnée à cet endroit → 404 (rien dessiné, la carte du dessous se
  voit), comme une tuile d'altitudes absente pour le masque d'altitude (ADR-068). La conception prévoyait un hôte à
  part (`donnees.toolmap.local`, à côté de `CoverageInterceptor`) ; passer par l'hôte des cartes garde la bande
  d'altitude et la fusion sans code de plus, et rien de visible ne change (codage du 2026-12-13).
- **Réglages dans l'URL** : les réglages propres au calque (mode, opérateur, usage, palette, mois, pratiques…) sont
  une chaîne de requête (`mode=calc&op=sfr&use=voix`) qui voyage, échappée, dans la requête des tuiles
  (`?data=mode%3Dcalc%26op%3Dsfr…`), comme la bande d'altitude (`?alt=`, ADR-068), et dans la recette de fusion
  (`?blend=`, ADR-111, où chaque calque garde les siens). Un réglage changé est une nouvelle source : MapLibre
  redemande les tuiles de l'écran sans vider son cache des autres. Ils sont gardés dans la configuration du calque :
  `LayerConfig.dataParams: String?` (la même chaîne de requête), donc dans l'espace de travail, les favoris et la
  sauvegarde, sans nouveau fichier.
- **Ce qui marche sans rien ajouter** : œil, opacité, conditions d'affichage (zoom ; la bande d'altitude aussi, sans
  intérêt ici mais sans danger), couleurs et fusion (ADR-111 : la tuile dessinée passe dans la même recette),
  ordre, favoris, partage d'un favori (les réglages voyagent avec), impression (§ 7).
- **Ce qui change dans la fiche du calque** (P34, ADR-076) : une ligne de plus, propre au jeu, entre l'opacité et
  « Conditions d'affichage » : « Réseau affiché » (§ 4.6) ou « Zones affichées » (§ 5.2), qui ouvre un panneau sur le
  modèle de « Conditions d'affichage » (barre de l'application et + − au-dessus, en-tête, ×). Les autres lignes ne
  changent pas (état et vignette, « Opacité » et sa pastille, « Conditions d'affichage », « Couleurs », « Ordre »,
  « Plus »). « Plus » garde ses quatre entrées : « Détails » montre, pour un calque de données, les sources, leurs
  dates et leurs licences (pas d'AQX) ; « Forcer la mise à jour » retélécharge les données (et refait le calcul du
  réseau) ; « Ne plus afficher les autres », « Ne plus afficher » comme pour une carte.
- **Où on les ajoute** (choix 8 a) : « Cartes disponibles ▸ Calques », dans un groupe nouveau **« Données ouvertes »**
  (`MapCatalog.GroupKind.DATA`, juste avant « Autres cartes », qui reste le dernier groupe : après les cartes IGN et,
  quand ils sont là, « Cartes multi-zoom », « Mes cartes » et « Cartes locales », absents des captures), avec les deux
  autres calques que ToolMap dessine (choix 21 a, plus bas). Les deux lignes de cette spec, « Réseau mobile » et
  « Zones de quiétude de la faune », sont faites comme les autres : vignette dessinée à partir des données, nom,
  « Zooms 0 à 19 », interrupteur, ⋮. Tant que rien n'est stocké, ni poids à droite du groupe ni ligne « … sur
  l'appareil », comme pour une carte. L'interrupteur ajoute le calque **en haut de la pile**, comme toute carte ou
  tout calque (`LayerStack.add`), sous l'ombre du soleil quand elle est là (elle reste au-dessus de toutes les cartes
  et sous les traces : spec du relief § 6.2, réponse de l'utilisateur à sa question 9, « b, tout au-dessus ») ;
  l'utilisateur le déplace ensuite comme il veut (réponse 20, § 3.7). L'en-tête compte les calques allumés. Le moyen
  le plus court d'avoir les quatre calques à la fois est le favori « Couverture » (§ 3.7).
- **Un seul groupe** (choix 21 a ; aperçu 02-cartes-disponibles-un-groupe) : « Données ouvertes » réunit les quatre
  calques que ToolMap dessine : le réseau mobile et les zones de quiétude (cette spec), le risque d'avalanche (spec de
  la pente, qui le rangeait dans un groupe nouveau, « Calculées par ToolMap » : `slope-zone-maps.md` § 5.6, à aligner,
  rapport § 20) et le calque du soleil du relief (`relief-soleil-vue.md`). Celui-ci a ici sa ligne au catalogue, pour
  le remettre dans une pile d'où on l'a ôté sans passer par l'outil « Soleil et vue » ni par le favori, sous le nom
  **« Ombre du soleil »** (celui de la note 9 de l'utilisateur ; proposé ici, accordé par la spec du relief le
  2026-12-12, avec cette ligne, son § 13), « Zooms 0 à 20 », que sa spec ne dit pas encore. Sous le titre, « ANFR ·
  ARCEP · Biodiv'Sports · Météo-France · relief Mapzen », puis « dessinées par ToolMap ». Tant que le risque et
  l'ombre ne sont pas dans l'application, le groupe n'a que les deux lignes de cette spec, et sous son titre « ANFR ·
  ARCEP · Biodiv'Sports · dessinées par ToolMap » (aperçus 02-cartes-disponibles-A et -sombre).
- **La ligne d'une couche calculée** (décision de la session principale, 2026-12-09) : le risque garde sa troisième
  ligne, « Calculée sur le téléphone », comme dans la spec de la pente (§ 5.6, « la ligne de la couche ne change
  pas ») : une ligne du catalogue a trois lignes (nom, zooms, poids sur l'appareil) dès que des tuiles sont stockées,
  et cette phrase tient la place du poids, qu'une couche calculée n'a jamais. L'ombre du soleil, calculée elle aussi,
  a la même (proposé ici, par la même règle, et accordé par la spec du relief, comme son nom). Le réseau et les zones,
  qui stockent des données, n'ont pas de troisième ligne tant que rien n'est stocké, puis « … sur l'appareil » comme
  une carte.
- **Accords avec la pente** (transmis par la session principale le 2026-12-09 ; la pente refait son aperçu
  17-catalogue de la même façon) : la ligne du risque dit son nom, « Zooms 0 à 20 » et « Calculée sur le téléphone » ;
  la vignette du risque est celle de l'application, la couche seule sur le gris que l'application pose sous chaque
  vignette (`MapThumbnail` : `MaterialTheme.toolMap.tile`, #E2ECEF en thème clair, #213842 en sombre ; aperçus :
  `vignette-avalanche.png`) ; il en va de même pour les trois autres calques : les zones et l'ombre laissent voir ce
  gris là où elles ne dessinent rien, le réseau le cache, ses quatre classes couvrant toute la tuile (sa vignette est
  la même dans les deux thèmes) ; le groupe nouveau vient juste avant « Autres cartes », qui reste le dernier ; dans
  les aperçus, ce qui est nouveau se dit par les étiquettes et les légendes des images, pas par un fond de couleur.

### 3.2 Pourquoi des tuiles dessinées plutôt que des couches vectorielles MapLibre

Les zones de quiétude sont des polygones : une couche vectorielle (`GeoJsonSource`, `FillLayer`) les dessinerait
nettement et saurait dire ce qui est sous le doigt. Mais la pile de ToolMap est faite de calques raster
(`StyleApplier`) : un calque vectoriel ne prendrait ni l'opacité de la pile, ni sa place entre deux cartes, ni les
conditions, ni les couleurs, ni l'impression sans du code nouveau pour chacun. Des tuiles dessinées par
l'application prennent tout cela d'un coup, comme la couverture des tuiles stockées (ADR-109) ; le dessin à chaque
zoom garde des contours nets (rien n'est agrandi). Ce qui est sous le doigt se demande aux données (§ 3.4), pas à
MapLibre. Les motifs (hachures, points) s'ancrent sur les coordonnées du monde, pas de la tuile : ils se raccordent
d'une tuile à l'autre, à la manière des motifs de croquis (`SketchFills`, ADR-114).

### 3.3 Le magasin des données

- Une base SQLite par jeu (`datasets/reseau.db`, `datasets/quietude.db`), hors des MBTiles de cartes ; les tuiles de
  niveaux et de classes (§ 4.4, § 4.5) dans un MBTiles à part (`datasets/reseau-tuiles.mbtiles`), une « couche »
  par mode, opérateur et usage.
- Chaque objet garde sa **date de données** (date du fichier de l'ANFR, trimestre de l'ARCEP, date de mise à jour
  Biodiv'Sports) et la date à laquelle ToolMap l'a téléchargé. La fiche du calque montre la plus ancienne des dates
  de ce qui est à l'écran, sous le texte de sa ligne propre : « Antennes ANFR du 03/12/2026 » (aperçu
  04-fiche-reseau-A), « Données Biodiv'Sports du 08/12/2026 » (aperçu 08-fiche-calque-quietude) ; la fiche d'une
  zone dit la sienne (§ 5.3).
- **Rattachement aux zones** : comme les tuiles, une donnée téléchargée pour une zone est comptée par zone ;
  supprimer la zone supprime ce qu'aucune autre zone ne garde. Le fichier France des antennes n'appartient à aucune
  zone (il sert partout) ; ce qui a été téléchargé en ligne hors d'une zone est un cache (7 jours pour les zones de
  quiétude, puis effacé s'il ne sert pas).
- **Index** : une grille de cases (zoom 10 du découpage des tuiles, ≈ 28 km à 45° N) donne, pour une tuile à
  dessiner ou un appui, les objets à regarder, sans lire toute la base.
- Les échecs (réseau, fichier mal formé, serveur qui change de format) passent par `Problems`
  (`Problems.expected("donnees.quietude.telechargement", e)`) : jamais d'échec silencieux (ADR-116).

### 3.4 Ce qui est sous le doigt

Un appui sur la carte demande d'abord, comme aujourd'hui, les waypoints, traces et membres sous le doigt ; s'il n'y
en a pas, les calques de données visibles, du haut vers le bas de la pile : une antenne à moins de 24 dp, une zone de
quiétude qui contient le point. La fiche s'ouvre comme celle d'un waypoint (feuille du bas, `TappedItemSheet`).

### 3.5 En ligne, hors ligne

- **Dans une zone enregistrée** : tout vient du téléphone, en ligne ou non.
- **Antennes** : le fichier France est sur le téléphone dès que le calque « Réseau mobile » a été ajouté une fois
  (2,5 Mo) : les pylônes et leur fiche marchent partout, hors ligne compris.
- **Hors des zones, en ligne** : les zones de quiétude de l'écran se téléchargent dès que le calque est visible (par
  cases de l'index, au plus une requête par case et par jour ; quelques Ko) : c'est le seul téléchargement qui se
  fait seul. Le reste attend un geste (choix 7 a) : en mode Carte ARCEP, le panneau « Réseau affiché » propose
  « Télécharger » (les tuiles de l'écran et leurs 10 couches : 1 tuile, ≈ 40 Ko pour l'écran de Chamonix de l'aperçu
  04-reseau-affiche-arcep, § 4.5) ; en mode Calculé, et en mode Auto sans carte de l'ARCEP, le calcul demande les
  altitudes de l'écran et de 30 km autour (≈ 4 à 5 Mo, effacées après le calcul : 37 tuiles, 5,3 Mo pour l'écran de
  l'aperçu 04-fiche-reseau-calculer-ici ; 31 tuiles, 4,4 Mo pour celui de 05-point-central-pas-calcule) : la fiche
  du calque et la ligne du réseau au point central disent « Réseau pas encore calculé ici » et proposent « Calculer
  ici » avec le poids ; la section du réseau dans la légende dit « Pas encore calculé ici » (§ 3.6).
- **Hors ligne, sans données** : rien n'est dessiné. Réseau : les mêmes mots, « Réseau pas encore calculé ici », et
  « Calculer ici » grisé, puisqu'il faut télécharger les altitudes. Zones de quiétude : la fiche du calque dit « Pas
  de données ici : enregistrez la zone », qui ne se confond pas avec « Aucune zone ici » (§ 6). Ces deux états hors
  ligne ne sont pas dessinés dans les aperçus : leur aperçu viendra avec le codage (P41.12.6, P41.13.3).

### 3.6 La pastille « Légende » (choix 9 a et note de l'utilisateur)

Note de l'utilisateur à la question 9 : « nous avons plusieurs carte, couverture réseau, risque avalanche, ombre
soleil, wone quiétude, donc 1 pastile nommé "légende" qui ouvre la légende de toute les couverture ».

Écran nouveau, **validé** par l'utilisateur le 2026-12-12 avec les choix faits pour le dessiner (note 9 : « a, oui,
c’est bon ») : la pastille sous les boîtes, en dernier, sans nombre ni couleur ; **un calque caché n'a pas de
section** ; les sections dans l'ordre de la pile, celui que règle l'utilisateur (réponse 20) ; le panneau ne règle
rien. Aujourd'hui, la carte n'a pas de pastille de légende (capture `carte-position-eteinte.jpg` de
`docs/previews/p41-captures/`).

- **Une seule pastille**, « Légende », pour tous les calques de données de la pile : réseau mobile, zones de quiétude,
  et les calques calculés des autres conceptions (le risque d'avalanche de la pente, le calque du soleil du relief,
  nommé « Ombre du soleil » : § 3.1). Elle remplace les deux pastilles de la première version (« Réseau Free · appels
  et SMS », « Quiétude · décembre »).
- **Le bandeau du risque d'avalanche** (spec de la pente, `slope-zone-maps.md` § 5.6 ; sa § 5.12 laisse à cette spec
  ce que devient la pastille à côté de lui) : tant que la pastille est à l'écran, il ne se montre pas ; ses lignes et
  son action « Bulletin » sont dans la section « Risque d'avalanche » de la légende (choix 19 a ; aperçu
  18-bandeau-A). Quand les seuls calques de données dessinés ont un bandeau (le risque d'avalanche, IGN Pentes selon
  le bulletin), le bandeau reste, seul, sans pastille, comme le dit la spec de la pente.
- **Où** : sous les boîtes de la carte, dans leur colonne, 6 dp sous la dernière, comme une boîte de plus (la mise en
  page de `MapTopChrome` mettrait une pastille aussi courte à côté des boîtes, en haut ; la réponse dit « sous les
  boîtes »). Avec les pastilles de l'application (« Partage actif », « Aller vers »), elle vient en dernier. Dans
  l'éditeur d'itinéraire, sous les chiffres de l'itinéraire, qui y remplacent les boîtes (aperçus 09 à refaire,
  rapport § 15.4). Un panneau ouvert peut la couvrir, comme il couvre la carte.
- **Aspect** (aperçus 03-reseau-carte-A-osm et -sombre) : une boîte de 32 dp de haut et 114 dp de large (le
  `MapPill` des boîtes : blanc, sombre en thème sombre, coins de 12 dp, leur ombre), l'icône `legend_toggle`
  (Material Symbols, remplie) dans la couleur des icônes des boîtes, puis « Légende » dans le texte des boîtes.
- **Quand** : dès qu'un calque de données visible (œil ouvert) et sans bandeau est dessiné au zoom de la carte ;
  sinon, pas de pastille. Elle ne change pas d'un calque à l'autre : ni nombre, ni couleur.
- **Le panneau « Légende »** (aperçus 15-legende et 15-legende-sombre) : un appui l'ouvre, panneau du bas sur le
  modèle de « Conditions d'affichage » (barre de l'application et + − au-dessus, en-tête aux couleurs de la barre, ×),
  la carte visible au-dessus. En-tête « Légende », sous-titre « Couverture · 4 calques de données » (le favori
  appliqué, sinon « 4 calques de données »). Puis **une section par calque de données dessiné**, du dessus vers le
  dessous de la pile, séparées par un filet : le nom du calque en `titleMedium` avec son réglage, à droite une action
  éventuelle dans la couleur des actions (`#163A4A` en clair, `#7FD6D1` en sombre : « Bulletin ») ; les entrées, des
  carrés de 16 dp à coins de 4 dp suivis de leur mot en `bodyMedium` (8 dp entre carré et mot, 16 dp entre deux
  entrées, sur une ligne) ; une ligne de source en `bodySmall`. Un calque caché, ou pas dessiné à ce zoom, n'a pas de
  section.
- **Couleurs des carrés** : celles que chaque calque donne à une carte blanche, les mêmes dans les deux thèmes (la
  carte ne change pas avec le thème). L'ombre, `#23395B` à 46 %, et le soleil de face, `#F5B041` à 60 % (spec du
  relief § 13), donnent ainsi des carrés pleins `#9AA4B4` et `#F9D08D`.
- **Les sections** :

| Calque | Titre | Entrées | Dessous | D'où |
|---|---|---|---|---|
| Ombre du soleil | « Ombre du soleil » (§ 3.1) | « Ombre du relief à 13:00 » et « Soleil de face », sur une ligne ; la nuit, « Soleil couché » seul ; sans altitudes, « Altitudes manquantes ici » | — | spec `relief-soleil-vue.md` § 13 ; l'heure : choix 17 a (§ 3.7) |
| Zones de quiétude | « Zones de quiétude · décembre » (le mois choisi) | « en vigueur » (vert à points), « autre saison » (gris pointillé), « règle » (hachures violettes) | « Données Biodiv'Sports du 08/12/2026 » | § 5.2, § 5.5 |
| Risque d'avalanche | « Risque d'avalanche · Mont-Blanc » (massif du centre de l'écran), action « Bulletin » (le bulletin du massif ; le nom retenu à la question 19 de la pente) | les cases des niveaux 1 à 5 du bandeau de la pente (34 × 19 dp ; ceux du bulletin pleins et cerclés de 2 dp, les autres mêlés à 62 % de blanc), puis « 3 au-dessus de 2200 m, 2 en dessous · surtout NW à E » | « Météo-France, 8 déc. à 16:00 · Pentes de 30° et plus. Une pente sans couleur n'est pas sûre. » (la pente minimale réglée, en degrés) ; sans bulletin valable, l'entrée grise et les lignes de la spec de la pente | spec de la pente (`slope-zone-maps.md`, neuvième version) § 5.6 et § 5.12 |
| Réseau mobile | « Réseau Free · appels et SMS » (opérateur, usage) | bon, moyen, faible, aucun (en mode Carte ARCEP : très bonne, bonne, limitée, aucune) | la source de ce qui est dessiné au centre de l'écran : « Calculé ici d'après les antennes de l'ANFR (fichier du 03/12/2026) et le relief : une estimation, pas une mesure. » ou « Carte de l'ARCEP du 30/06/2026 (Mon Réseau Mobile), simulée par les opérateurs. » ; pas encore calculé : « Pas encore calculé ici » | § 4.7 |

- **Thème sombre** : panneau `#11222A`, en-tête `#123642`, textes clairs ; carrés inchangés ; cases des niveaux
  cerclées de `#DDE7EA`, comme le bandeau sombre de la pente.
- Le panneau ne règle rien : les réglages restent dans la fiche de chaque calque (ligne de la pile).

### 3.7 Le favori fourni « Couverture » (note de l'utilisateur à la question 8)

Note de l'utilisateur : « Crée moi un nouveau groupe de carte en favorie en plus de été et hiver, et nomme le
couverture, il prendra en compte tout les nouveautés mis en place ».

Écran nouveau, **validé** par l'utilisateur le 2026-12-12 avec les choix faits pour le dessiner (note 8 : « a, oui,
c’est bon ») : le fond **OpenStreetMap** ; la règle « toutes les nouveautés » (plus bas) ; les réglages du tableau ;
un ordre de départ pour la pile (réponse 20, plus bas). Aujourd'hui, « Cartes et calques » n'a que les deux favoris
fournis (capture `cartes-et-calques-calque-masque.jpg`).

- **Un troisième favori fourni**, « Couverture », après « Rando été » et « Rando Hiver » dans la rangée des puces de
  « Cartes et calques » (aperçu 14-favori-couverture-liste). Sa vignette, comme pour toute puce, est celle de la plus
  haute carte de sa pile qui n'est pas un calque (`coverOf`), ici son fond, OpenStreetMap. Appliqué et inchangé : la
  puce choisie (`secondaryContainer`), le bandeau « Couverture · 5 cartes » et « 5 dessinées au zoom 16 », pas
  d'« Enregistrer comme favori… » ; modifié, les boutons « Mettre à jour » et « Nouveau… » de tout favori (P25.9).
- **Contenu**, du dessus vers le dessous de la pile, dans son ordre de départ (réponse 20, plus bas) :

| Calque | Données et réglages | Opacité, couleurs | Conditions d'affichage |
|---|---|---|---|
| Ombre du soleil (le « calque du soleil » de la spec du relief) | relief Mapzen ; l'ombre de maintenant, à l'heure du téléphone, recalculée tous les 5 minutes, et le soleil de face avec elle (choix 17 a) ; au-dessus de tout | 100 %, Normal ; ombre `#23395B` à 46 %, soleil de face `#F5B041` jusqu'à 34 % | celles de sa spec |
| Zones de quiétude de la faune | Biodiv'Sports ; le mois en cours, toutes les pratiques, alerte à l'entrée éteinte (choix 4 a, 5 a, 12 a) | 100 %, Normal | tous les zooms, toutes altitudes |
| Risque d'avalanche (spec de la pente) | bulletin de Météo-France du massif, relief Mapzen ; pentes de 30° et plus (réglable de 25° à 35°) | 100 %, Normal ; 78 % sur les versants du bulletin, 30 % ailleurs | tous les zooms (pentes dès le zoom 12, massifs teintés en dessous) |
| Réseau mobile | Auto, opérateur de la carte SIM, appels et SMS, antennes sur la carte (choix 1 a, 3 a, 14 a) | 100 %, Produit | tous les zooms, toutes altitudes |
| OpenStreetMap | la carte de fond | 100 %, Normal | tous les zooms |

- **L'ordre** (réponse 20 de l'utilisateur, 2026-12-12 : « pas de choix — Selon l'ordre des calques, comme tout les
  cartes / calques ») : **aucun ordre imposé**. Les zones de quiétude, le risque d'avalanche et le réseau se placent
  selon l'ordre de la pile, que l'utilisateur règle comme pour toute carte ou tout calque (« Ordre » ▸ ↑ ↓ de la fiche
  du calque, ou la ligne glissée dans la pile de « Cartes et calques ») ; aucun n'a de place à lui. L'ordre du tableau
  n'est qu'un **ordre de départ**, celui de la pile quand on applique le favori : l'ombre du soleil au-dessus de tout,
  qui garde sa règle (réponse de l'utilisateur à la question 9 de la conception du relief, « b, tout au-dessus » ;
  `relief-soleil-vue.md` § 6.2 : « au-dessus de toutes les cartes, sous les traces »), puis les zones de quiétude, que
  le risque à 78 % cacherait, le risque, le réseau et OpenStreetMap (aperçu 14-favori-couverture-carte). Changé par
  l'utilisateur, l'ordre fait du favori un favori modifié (« Mettre à jour », « Nouveau… »), comme tout changement de
  sa pile. La carte, la légende (§ 3.6) et les crédits de la carte (§ 3.1) suivent toujours la pile (aperçu
  19-ordre-change : le risque monté au-dessus des zones).
- **La carte** (aperçus 14-favori-couverture-carte et -sombre, Chamonix le 9 décembre 2026 à 13:00, dans l'ordre de
  départ) : le réseau en bleus pâles, le risque d'avalanche sur les pentes de 30° et plus, les zones de quiétude,
  puis, sur tout, l'ombre du relief et le soleil de face ; les antennes à partir du zoom 13 ; une seule pastille,
  « Légende » (§ 3.6) ; les crédits de la carte nomment les sources des calques après OSM, du bas de la pile vers le
  haut (§ 3.1).
- **ADR** : l'ADR-069 limite les favoris fournis à deux (« Rando été » et « Rando Hiver » depuis l'ADR-107) ; un
  troisième demande un ADR nouveau qui le remplace sur ce point (à écrire par la session principale, rapport § 15.3).
  La puce « Rétablir » ramène les trois.
- **La règle « toutes les nouveautés »** (validée, note 8) : le favori suit les versions de l'application : une
  conception qui ajoute un calque de données l'ajoute au favori, et sa spec le dit ; un favori que l'utilisateur a
  modifié garde ses changements.
- **Sans données** (hors de France, zone pas enregistrée et hors ligne) : chaque calque fait ce que dit sa spec ; le
  favori ne change pas.
- **Le nom** : « Couverture » est aussi l'interrupteur de « Hors ligne… » qui montre les zones enregistrées ; il
  devient « Zones enregistrées », sous-titre inchangé, et l'aide de « Cartes et calques » (`maps_help_text`),
  « Couverture, montre sur la carte les zones enregistrées », change avec lui : « Zones enregistrées, les montre sur
  la carte » (choix 18 a ; aperçu 17-hors-ligne-zones-enregistrees).

## 4. Réseau mobile (P41.12)

### 4.1 Un calque, deux modes

Un seul calque « Réseau mobile » (choix 1 a), avec trois modes dans son panneau « Réseau affiché » : **Auto**,
**Calculé** et **Carte ARCEP** ; la légende, l'opérateur et l'usage sont les mêmes, l'utilisateur compare d'un geste.
**Auto**, d'office (choix 14 a) : la carte de l'ARCEP là où elle est enregistrée, le calcul ailleurs, case par case
(une case de la carte de l'ARCEP stockée l'emporte sur le calcul) ; « Calculé » et « Carte ARCEP » forcent l'un ou
l'autre. Ce qui est montré **au centre de l'écran** se dit sous le choix du mode (« Ici : calculé, pas de carte de
l'ARCEP enregistrée » ou « Ici : carte de l'ARCEP du 30/06/2026 »), dans la ligne de la fiche (« Auto · calculé
ici ») et dans la section du réseau de la légende (§ 3.6).

| | Calculé (antennes) | Carte ARCEP |
|---|---|---|
| D'où | Position, hauteur, orientation des antennes (ANFR) + relief (Terrarium) | Cartes publiées par l'ARCEP, simulées par les opérateurs avec leurs vrais réglages |
| Ce qu'il voit | Le relief qui cache l'antenne (vallée encaissée, versant à l'ombre), les antennes du mois | Puissances, inclinaisons, réglages réels ; vérifié par des mesures de l'ARCEP |
| Ce qu'il ne voit pas | Forêt, bâtiments, puissance réelle, réglages des opérateurs ; il est **optimiste** (§ 9) | Les antennes mises en service depuis le trimestre ; la 5G par niveaux |
| Date | Fichier de l'ANFR (hebdomadaire, préparé chaque mois) | Trimestre de la carte |
| Hors ligne | Calculé une fois, enregistré avec la zone | Tuiles de classes téléchargées avec la zone |
| « Tous les réseaux » | Oui (meilleur des quatre) | Oui (meilleur des quatre, à la préparation) |
| Couches | 10 : les 4 opérateurs et « Tous les réseaux », chacun pour « Appels et SMS » et pour « Internet » | idem |

### 4.2 Mode Calculé : le modèle

Pour chaque système (opérateur, technologie, bande) d'un site de l'ANFR en service et chaque case de la grille,
ToolMap estime le **niveau reçu** par un téléphone tenu à 1,5 m du sol :

`niveau = PIRE + gain(azimut, site) − affaiblissement − diffraction − pertes du corps (4 dB)`

- **Relief** : on lance des rayons depuis l'antenne (hauteur du support de l'ANFR, ou de l'antenne quand le jeu de
  plus de 5 W la donne ; 25 m par défaut) ; le long de chaque rayon, la ligne d'horizon (angle de site le plus haut
  déjà rencontré, courbure de la Terre avec k = 4/3) dit si la case est vue. Si elle est cachée, l'obstacle dominant
  est traité comme une **lame unique** (recommandation UIT-R P.526, J(v) = 6,9 + 20 log10(√((v − 0,1)² + 1) + v −
  0,1)). C'est une estimation de premier ordre, connue pour être optimiste derrière plusieurs crêtes.
- **Affaiblissement** : le plus fort de l'espace libre (sur la distance oblique) et de la perte médiane
  d'**Okumura-Hata en terrain dégagé** (COST-231 Hata au-dessus de 1 500 MHz), avec la hauteur de l'antenne
  au-dessus du sol du téléphone bornée à 30–300 m, et les distances de moins de 1 km prises à 1 km. Hata en terrain
  dégagé est la variante la plus favorable : le calage (§ 9) dira s'il faut une correction de sol (forêt).
- **Antenne** : diagramme de secteur (3GPP TR 36.814 : 65° à −3 dB en azimut, 10° en site, inclinaison de 3°,
  plancher à −25 dB) sur les azimuts déclarés à l'ANFR **pour ce système** (`list_azimut`, présents sur 99,7 % des
  lignes des quatre opérateurs) ; omnidirectionnelle s'ils manquent.
- **Puissance** (PIRE de départ, gain d'antenne compris) : 4G et 5G 32 dBm par élément de ressource du signal de
  référence ; 3G 45 dBm pour le pilote ; 2G 55 dBm pour la porteuse de balise. À **calibrer** (§ 9, P41.12.9).
- **Portée de calcul** par bande, au-delà de laquelle l'antenne est ignorée (budget de la voie montante du téléphone,
  avance temporelle de la 2G) : 700 à 900 MHz 30 km, 1800 MHz 20 km, 2100 MHz 15 km, 2600 MHz 10 km, 3500 MHz 5 km.
- **Classes** affichées, d'après l'écart du meilleur signal au seuil « bon » de sa technologie (0, −10, −20 dB ;
  seuils de départ, à calibrer) :

| Classe | 4G / 5G (RSRP) | 3G (pilote) | 2G (balise) | Ce que l'on peut faire dehors |
|---|---|---|---|---|
| Bon | ≥ −100 dBm | ≥ −90 dBm | ≥ −85 dBm | appeler, échanger des données |
| Moyen | −110 à −100 | −100 à −90 | −95 à −85 | appeler ; données lentes |
| Faible | −120 à −110 | −110 à −100 | −105 à −95 | SMS, appel qui coupe ; parfois rien |
| Aucun | < −120 | < −110 | < −105 | rien, sauf parfois l'appel d'urgence par un autre réseau |

- **Usages** : « Appels et SMS » (meilleur niveau 2G, 3G, 4G ou 5G de l'opérateur ; la 2G d'Orange est presque
  éteinte : 45 émetteurs 2G en service en France le 03/12/2026, contre 19 710 chez SFR et 19 232 chez Bouygues
  Telecom ; les émetteurs éteints sortent du fichier de l'ANFR) et « Internet » (4G et 5G).
- **« Tous les réseaux »** : le meilleur des quatre opérateurs. En France, un appel au 112 passe par n'importe quel
  réseau quand le sien manque : c'est la question qui compte quand on est en difficulté.

### 4.3 Mode Calculé : la brique d'horizon, commune avec P41.5

Le balayage du relief (rayons, ligne d'horizon, courbure) est **la même brique** que le calcul de vue de la session
`p41-relief` (P41.5, « ce que l'on voit d'ici »). À coordonner par la spec de P41.5 ; ce que le réseau mobile lui
demande :

1. Sortie par case : non pas « vu / caché » seulement, mais **l'angle manquant** (de combien la case est sous la ligne
   d'horizon, en radians, 0 si vue) et **la distance de l'obstacle** qui la cache. Le calcul de vue lit `angle = 0` ;
   le réseau mobile en tire la diffraction.
2. Observateur en hauteur au-dessus du sol (25 m pour une antenne, 1,7 m pour un randonneur), cible en hauteur au
   sol (1,5 m), courbure k = 4/3 (k = 1 pour la vue : la lumière se courbe moins ; paramètre).
3. Secteur angulaire facultatif : une antenne lointaine ne lance que les rayons qui traversent la zone demandée
   (prototype : divise le travail par 3 à 10 pour les antennes hors de la zone).
4. Moteur natif (ADR-119) : la boucle par échantillon n'utilise que +, −, ×, ÷, √ et des lectures de tables ; les
   tables (cosinus et sinus des rayons, J(v), diagramme d'antenne, log10 de la distance) sont calculées une fois par
   Kotlin et passées au moteur. Ainsi Rust et la référence Kotlin (`RayHorizon.scanReference`) donnent le même
   résultat au bit près, sans dépendre des fonctions mathématiques de chaque bibliothèque.

Tant que P41.5 n'est pas codé, P41.12 code la brique dans `:core` (`fr.toolmap.core.terrain.RayHorizon`) et P41.5 la
reprend ; l'inverse si P41.5 passe d'abord.

### 4.4 Mode Calculé : grille, poids et temps

- **Grille** : altitudes Terrarium au zoom 12 dans la zone (≈ 27 m à 45° N) et au **zoom 11 dans une marge de 30 km**
  (≈ 54 m), téléchargées pour le calcul puis effacées. Mesure (rapport § 4.3) : sur une fenêtre de Chartreuse, z11
  et z12 donnent la même classe dans 96 % des cases et à une classe près dans 99,7 %.
- **Résultat** : niveaux (1 octet par case, dBm + 160) en tuiles de calcul de 256 × 256 cases au zoom 12, une par
  couche (les 10 couches du § 4.1), compressées ; la classe et la couleur se décident au dessin (interpolation
  bilinéaire des niveaux, puis seuils) : changer de palette ou de seuils ne recalcule rien, et les limites sont
  lisses. Mesure (rapport § 4.5, deflate après différence horizontale, moyenne des 10 couches) : 17 Ko par tuile
  pleine et par couche au pas de 1 dB, 13 Ko au pas de 2 dB ; le pas de 2 dB suffit, l'erreur du modèle se compte en
  6 à 10 dB.
- **Antennes partagées** : le balayage du relief se fait une fois par site ; seules les lignes de budget (bande,
  opérateur, azimuts) diffèrent. Un site de quatre opérateurs ne coûte guère plus qu'un site d'un seul.
- **Poids d'une zone** (cadre de l'aperçu 10, 0,96 × 1,05 km à Chamonix) : 37 tuiles d'altitudes (une au zoom 12 pour
  le cadre, 36 au zoom 11 pour la marge), 5,3 Mo, effacées après le calcul ; ≈ 3 Ko de niveaux gardés (les
  37 × 41 cases du cadre, 10 couches, pas de 2 dB ; 4,0 Ko au pas de 1 dB). La marge de 30 km fait presque tout le
  poids : une petite zone ou un écran demandent ≈ 4 à 5 Mo d'altitudes (« Calculer ici » : 37 tuiles, 5,3 Mo pour
  l'écran de Chamonix de l'aperçu 04-fiche-reseau-calculer-ici ; 31 tuiles, 4,4 Mo pour celui de L'Alpe d'Huez de
  05-point-central-pas-calcule). Le fichier des antennes de France n'entre dans le poids d'aucune zone (§ 3.3, § 3.5).
- **Temps** (prototype Python et numpy, un cœur ; rapport § 4.2) : 169 sites pour l'écran des premiers aperçus
  (5,5 × 12,2 km au-dessus d'Argentière, au zoom 14) en 72 s ; 268 sites pour un écran du Vercors en 57 s ;
  116 sites pour 226 km² à Cervières en 164 s. En Rust sur le téléphone, attendu de l'ordre de 10 à 30 s pour une zone
  de randonnée (à mesurer, P41.12.4). Le calcul tourne après le téléchargement de la zone, dans le même travail en
  arrière-plan, avec sa ligne dans « Téléchargements » (« Calcul du réseau mobile · 116 sites »).

### 4.5 Mode Carte ARCEP

- **Ce qui est montré** : les cartes « couvertures théoriques » de l'ARCEP, par opérateur (Orange, SFR, Bouygues
  Telecom, Free) et usage : « Appels et SMS » = carte 2G/3G voix (niveaux « très bonne », « bonne », « limitée »),
  « Internet » = carte 4G (mêmes niveaux) ; « Tous les réseaux » = le meilleur niveau des quatre. Ce que l'ARCEP
  publie aussi (2G seule, 3G et 5G sans niveaux) n'est pas proposé.
- **Légende** : les mêmes couleurs que le mode Calculé, avec les mots de l'ARCEP : « très bonne », « bonne »,
  « limitée », « aucune ». Date : le trimestre (« Carte de l'ARCEP du 30/06/2026 »).
- **Préparation** (choix 13 a) : les GeoPackage sont en Lambert-93, une entité par département et par niveau
  (multipolygones de plusieurs Mo). Le workflow trimestriel les **rasterise** sur la grille des tuiles au zoom 12
  (≈ 27 m à 45° N, plus fin que la maille des cartes de l'ARCEP), une valeur par case (0 aucune, 1 limitée, 2 bonne,
  3 très bonne), une couche par opérateur et usage, « Tous les réseaux » compris (10 couches) ; tuiles compressées
  dans un fichier par couche, publiées en release. Le téléphone ne lit jamais un GeoPackage.
- **Dessin et appui** : comme les niveaux du mode Calculé (§ 4.4) mais sans seuils : une classe par case. Le point
  central dit « Free : bonne (ARCEP) ».
- **Poids** : une **tuile** est un carré de 256 × 256 cases au zoom 12 (6,8 km de côté à 45° N, cases de ≈ 27 m) ;
  elle se télécharge avec ses **10 couches**, pour changer d'opérateur ou d'usage hors ligne. Mesure (rapport § 4.5)
  sur les classes du calcul, faute de carte de l'ARCEP par opérateur : 3,0 à 4,6 Ko par tuile et par couche en PNG
  de 2 bits, ≈ 39 Ko par tuile pour les 10 couches ; les cartes de l'ARCEP, faites de grands polygones, pèseront
  plutôt moins. D'où : l'écran de Chamonix des aperçus 04 (1 tuile) ≈ 40 Ko, un écran de 5,5 × 12 km au zoom 14 (6
  tuiles) ≈ 0,2 Mo, le cadre de l'aperçu 10 (1 tuile) ≈ 40 Ko, une zone de 20 × 20 km (9 à 16 tuiles) 0,4 à 0,6 Mo.
  À remesurer par le workflow sur les vraies cartes (ordre de grandeur d'un tiers : 46 Ko en PNG 1 bit pour l'union
  « aucun réseau » de Cervières, 174 tuiles de z8 à z14).
- **Licence** : Licence Ouverte ; la fiche du calque et l'impression citent « Arcep, Mon Réseau Mobile » et le
  trimestre.
- **Pas de tuiles de Mon Réseau Mobile** : le site de l'ARCEP sert ses tuiles vectorielles par un serveur de
  prestataire non documenté comme service public ; ToolMap ne s'y branche pas.

### 4.6 Opérateur, usage et fiche du calque

- Par défaut, l'opérateur de la carte SIM (`TelephonyManager.getSimOperator()`, code pays et réseau : 208 01 Orange,
  208 10 SFR, 208 15 Free, 208 20 Bouygues Telecom ; les opérateurs virtuels se ramènent à leur réseau hôte quand le
  code le permet), sans permission ; sans carte SIM ou hors de France : « Tous les réseaux » (choix 3 a).
- **Ligne de la fiche** « Réseau affiché », entre l'opérateur et « Conditions d'affichage » (aperçu
  04-fiche-reseau-A) : « Auto · calculé ici · Free · appels et SMS », puis « Antennes ANFR du 03/12/2026 ». Elle ouvre
  le panneau « Réseau affiché » (aperçu 04-reseau-affiche) : « Mode » (Auto / Calculé / Carte ARCEP ; sous Auto, ce
  qui est montré ici, § 4.1), « Opérateur » (menu : « Free · votre carte SIM » d'abord, puis Orange, SFR, Bouygues
  Telecom et « Tous les réseaux » ; aperçu 04-reseau-operateur), « Usage » (« Appels et SMS » / « Internet »),
  « Antennes sur la carte » (interrupteur, « À partir du zoom 13 »), la légende et la source (« Calculé d'après les
  antennes de l'ANFR (fichier du 03/12/2026) et le relief : une estimation, pas une mesure. »). La carte reste visible
  au-dessus.
- **Carte ARCEP forcée sans carte ici** (aperçu 04-reseau-affiche-arcep) : rien n'est dessiné ; l'encart « Pas de
  carte de l'ARCEP ici », « Elle s'enregistre avec les zones hors ligne ; pour cet écran : 1 tuile, ≈ 40 Ko. » et
  « Télécharger » (choix 7 a : rien ne se télécharge seul).
- **Pas encore calculé ici** (aperçu 04-fiche-reseau-calculer-ici) : sous l'état du calque, l'encart « Réseau pas
  encore calculé ici », « Altitudes de l'écran et de 30 km autour : ≈ 5,3 Mo, effacées après le calcul. » et
  « Calculer ici » ; la ligne dit « Auto · pas encore calculé ici · Free · appels et SMS ».
- **Couleurs** : le calque est en mode de fusion **« Produit »** d'office (ADR-111) ; la ligne « Couleurs » de la
  fiche le dit (« Produit · couleurs d'origine »). La carte est multipliée par la couleur de chaque classe : les noms
  et les traits restent foncés.

### 4.7 Affichage et légende

- **Palette** (choix 2 a) : des bleus du plus foncé (bon) au plus clair (faible), et des hachures rouges là où il n'y
  a aucun réseau (le motif « Interdit » des croquis) : `#BDD9FA`, `#D6EAFC`, `#EBF5FE`, et `#FCEBEB` haché de
  `#EA6161`, en « Produit ». Les bleus sont pâles : sous le plus foncé, les noms de la carte gardent 87 à 96 % de leur
  contraste (rapport § 12, D9) ; en ville, où tout est « bon », la carte reste lisible (aperçu
  03-reseau-carte-A-osm) ; en montagne, sur « Rando Hiver » au Tour, les quatre classes, sous lesquelles IGN Pentes,
  les pistes et les traces restent visibles (aperçu 03-reseau-carte-A-montagne).
- **Légende** : une section du panneau « Légende » commun à tous les calques de données (§ 3.6, choix 9 a) :
  « Réseau Free · appels et SMS », les quatre carrés et leurs mots, la source de ce qui est dessiné au centre de
  l'écran. Les carrés sont les couleurs que le calque donne à une carte blanche, les mêmes dans les deux thèmes.
- **Antennes** : à partir du zoom 13, un petit pylône par site (disque turquoise s'il porte l'opérateur choisi, gris
  sinon) ; un appui ouvre sa fiche, celle d'un waypoint (feuille du bas ; aperçu 06-fiche-antenne, support réel de
  l'Aiguille du Midi) : disque turquoise et icône d'antenne, « Antenne · <lieu-dit> », coordonnées ; à la place de la
  description, ce que dit l'ANFR : opérateurs et générations (« Free : 4G, 5G », « Bouygues Telecom et SFR : 2G, 3G,
  4G, 5G »), « Hauteur 21 m · 3 secteurs : 200°, 240°, 340° » (hauteur du support), puis en petit les dates de mise en
  service (« Free en service depuis le 31/05/2024, SFR depuis le 18/07/2017, … »), le numéro du support et la date du
  fichier (« Support ANFR n° 1722557 · fichier du 03/12/2026 »), passés à la ligne à la largeur de la fiche ; enfin,
  comme pour un waypoint, distance et cap depuis la position (« 5,11 km », « cap 164° S »), « Aller vers ce point »,
  « Alerte de proximité » et « Créer un waypoint » (à la place de « Modifier », même style : une antenne de l'ANFR ne
  se modifie pas). Elles se cachent par l'interrupteur du panneau « Réseau affiché » (cachées d'office en mode Carte
  ARCEP).

### 4.8 Au point central et pour le groupe

La ligne et ses options sont un écran nouveau, **validé** par l'utilisateur le 2026-12-12 avec les choix faits pour le
dessiner (note 10 : « a, oui, c’est bon ») : la ligne dans le bloc du haut, sous le relief, avec ▾ (pas de rangée de
plus) ; l'option **« Tous les opérateurs ici »**, à côté de « Réseau le plus proche » qu'il a demandée. Aujourd'hui,
le menu du point central n'a pas de ligne du réseau (capture `menu-point-central.jpg`).

- **La ligne du réseau** (choix 10 b et note de l'utilisateur : « cliquable pour plus d'option comme réseau le plus
  proche ») : quand le calque est dans la pile, le bloc teinté du menu du point central (G12) gagne **une ligne**,
  sous « 1844 m · relief » : icône de pylône, « Free : bon · tous les réseaux : bon » (l'opérateur choisi, puis tous
  les réseaux), et ▾ ; le bloc grandit d'une ligne de `bodyMedium` et le menu vers le haut, son bas et sa pointe
  restent au-dessus de l'anneau du centre. Pas de rangée de plus dans le menu (aperçu 05-point-central-ligne).
- **Ses options** : un appui sur la ligne les ouvre sous elle, comme « DD ▾ » ouvre les formats (le `DropdownMenu`
  de la pastille des coordonnées ; aperçu 05-point-central-options) :
  - **Réseau le plus proche** : la recherche part **du point central** (le centre de l'écran, celui que le menu
    décrit), pas de la position GPS : la case la plus proche où l'opérateur choisi passe au moins « moyen », à vol
    d'oiseau, 5 km au plus. Trouvée, elle devient la cible d'« Aller vers » (le guidage existant), nommée « Réseau
    Free moyen » ; sa pastille dit distance, cap et dénivelé (au-dessus d'Argentière : 137 m, cap 42° NE, +113 m).
    Le point central déjà en case « moyen » ou mieux : le message « Free : bon ici », sans guidage ; rien à moins de
    5 km : « Pas de réseau Free moyen à moins de 5 km ».
  - **Tous les opérateurs ici** : la ligne devient une ligne par opérateur (« Orange : bon », « SFR : bon »,
    « Bouygues Telecom : bon », « Free : bon ») jusqu'à la fermeture du menu.
  - **Réseau affiché…** : ouvre le panneau du calque (§ 4.6).
- **Pas encore calculé à cet endroit** (choix 7 a ; aperçu 05-point-central-pas-calcule) : la ligne dit « Réseau pas
  encore calculé ici ▾ » ; ses options sont « Calculer ici · ≈ 4,4 Mo » (les altitudes de l'écran et de 30 km
  autour, effacées ensuite, § 3.5) et « Réseau affiché… » ; hors ligne, « Calculer ici » est grisé (non dessiné).
- **Membre silencieux** (choix 11 a) : dans la liste des membres du partage, un membre dont la dernière position
  tombe dans une case « Aucun » pour tous les réseaux porte « Dernière position sans réseau (calcul) » : on comprend
  pourquoi il ne donne plus de nouvelles, sans rien savoir de son opérateur (aperçu 11-membre-sans-reseau).

## 5. Zones de quiétude de la faune (P41.13)

### 5.1 Les données

- **Biodiv'Sports** : dispositif national lancé en Auvergne-Rhône-Alpes en 2016 (LPO AURA et partenaires), zones
  saisies par les gestionnaires d'espaces naturels, en continu. L'API est celle de Geotrek-admin (module
  « sensitivity ») :
  - `GET /api/v2/sensitivearea/?format=geojson&language=fr&in_bbox=O,S,E,N&period=ignore&page_size=1000`
    (sans `period`, seules les zones du mois en cours reviennent ; `period=ignore` les donne toutes) ; pagination
    `count`, `next` ; `fields` pour réduire la réponse ;
  - champs : `id`, `name`, `description` (HTML), `period` (12 booléens), `practices`, `species_id` (nul pour une
    zone réglementaire), `structure`, `info_url`, `rules`, `update_datetime`, `geometry` (7 décimales ; un point
    devient un polygone de 16 côtés) ;
  - `GET /api/v2/sensitivearea_species/` (nom, 12 mois, pratiques, rayon, lien) et
    `/api/v2/sensitivearea_practice/` (pratiques : terrestre, vertical, aérien, équipement) ;
  - mise à jour par `updated_after=<date>`.
- **Volume** : France, novembre 2026 : 236 zones actives dans le mois, ≈ 1 360 toutes périodes (comptes d'un tiers) ;
  un massif tient en quelques dizaines de Ko.
- **Licence** : aucune licence ni condition d'usage trouvée (deux relevés indépendants : pas de mentions légales, pas
  de champ de licence) ; le widget de la LPO est libre (Unlicense) mais cela ne vaut que pour son code. Des services
  l'intègrent déjà (Camptocamp appelle l'API directement ; Geotrek, Visorando, Skitour, Whympr cités par la LPO).
  Choix 15 b : **publier en citant la source**, comme ces services ; le crédit exact et où il se lit : § 5.5. Le
  message type du rapport (§ 2.4) reste utile pour prévenir Biodiv'Sports, sans attendre sa réponse.
- **Zones réglementaires** : dans la même API (catégorie « réglementaire », sans espèce). Complément possible sous
  Licence Ouverte : les espaces protégés de l'INPN (PatriNat) par le WFS de l'IGN (`data.geopf.fr/wfs/ows`, couches
  `patrinat_apb:apb`, `patrinat_rnn:rnn`, `patrinat_pn:parc_national`…), non vérifié (serveur injoignable).

### 5.2 Affichage

- **Actives ce mois-ci** (le mois choisi fait partie de leur période) : remplissage **vert** léger, contour plein,
  motif de points (le motif « À préserver » des croquis). Pas d'orange : c'est la couleur des itinéraires et des
  traces en cours d'édition (`EditLayers`, #F57C00).
- **Hors période** (choix 4 a) : contour gris pointillé, sans remplissage : on voit qu'une zone existe pour une
  autre saison (aperçu 07-quietude-carte-A).
- **Zones réglementaires** (arrêté de protection de biotope, réserve naturelle…) : contour violet et hachures
  violettes, toujours dessinées : ce sont des règles, pas des recommandations.
- **Ligne de la fiche** « Zones affichées » (« Toutes les pratiques · décembre · alerte éteinte ») ; elle ouvre le
  panneau « Zones affichées », sur le modèle de « Conditions d'affichage » :
  - **Mois** (choix 5 a) : le mois en cours par défaut (« Décembre (ce mois-ci) »), un autre pour préparer une sortie
    à une autre saison ; la section du calque dans la légende le dit (« Zones de quiétude · décembre », § 3.6).
  - **Pratiques** : puces, « Toutes » d'office ; les autres (randonnée, ski de rando, raquettes, escalade,
    parapente…) suivent la liste des pratiques de Biodiv'Sports et ne gardent que les zones qui les concernent.
  - **Alerte à l'entrée d'une zone** (choix 12 a), éteinte d'office ; vibration et son suivent Réglages ▸ Alertes
    (§ 5.4).
  - La légende (en vigueur, autre saison, règle) et la source.

### 5.3 Fiche d'une zone

La fiche d'un waypoint (feuille du bas, appui sur la zone ; aperçus 08-fiche-zone et 08-fiche-zone-menu) : pastille
verte et pictogramme, nom, « Zone de quiétude · <espèce> » ; distance et cap jusqu'au **bord le plus proche**, depuis
la position, aux formats de la fiche d'un waypoint (« 111,5 km », « cap 211° SW ») ; quand la position est **dans** la
zone, « Vous êtes dans cette zone » à leur place (non dessiné). Puis la période en clair (« À préserver du 1er
décembre au 30 juin ») et la **barre des douze mois**, la période en vert comme la zone sur la carte, le mois en cours
marqué ; pratiques concernées ; recommandations (texte de Biodiv'Sports, sans HTML) ; en petit, la structure qui a
saisi la zone et la date de sa mise à jour (« Saisie par <structure>, mise à jour le <date> »), puis la date des
données (« Données Biodiv'Sports du 08/12/2026 ») (choix 15 b, § 5.5). Pas d'« Aller vers ce point » ni de tuiles :
une zone à préserver ne se rejoint pas. Le ⋮ de l'en-tête donne « Page de la zone » (la page de la zone sur le site de
Biodiv'Sports, en ligne). « Éviter » est dans le panneau de l'itinéraire (§ 5.4).

### 5.4 En préparant un itinéraire

- Quand un itinéraire calculé ou dessiné (P19, P30) **traverse une zone active** au mois choisi (le mois en cours par
  défaut), l'encart des alertes du panneau « Itinéraire » (sable, celui des alertes de la page Partage), sous
  « Suivre les chemins », le dit : « Traverse 1 zone de quiétude active », « Chamois, à préserver jusqu'au 31 mars
  (74 m). », avec « Éviter » et « Voir » (cadre la carte sur la zone) (choix 6 a ; aperçu 09-itineraire-A).
  Les longueurs s'écrivent au mètre, comme l'application (« %d m », `TrackFormat`). Une zone réglementaire traversée
  s'y ajoute sans « Éviter » (« Entre aussi dans 1 réserve naturelle (<n> m). ») : ses règles se lisent dans sa
  fiche ; seule, elle donne « Entre dans 1 réserve naturelle », « <n> m du trajet : ses règles sont dans sa fiche. »,
  « Voir » (non dessiné : l'itinéraire de l'aperçu ne touche pas de réserve).
- **Éviter** fait de la zone une **« Zone à éviter » de l'éditeur**, la même que « Outils ▸ Éviter une zone »
  (ADR-091 : rouge pâle, bord pointillé, sens interdit), mais au contour de la zone (polygone) et sans poignée de
  taille ; « 1 zone évitée » s'ajoute aux chiffres du haut (« 2 étapes · 1 zone évitée ») et l'encart devient « Évite
  1 zone de quiétude », « Chamois : détour de 48 m, 1 min de plus. », « Voir » (aperçu 09-itineraire-A-evite).
- **Viseur dans une zone évitée** (et sur aucune étape), comme pour un cercle aujourd'hui : la zone sous le viseur
  prend un bord plein (`EditLayers`) et la tuile « Retirer la zone » remplace « Ajouter ici » ; elle revient au tracé
  d'avant. Pour un cercle, la consigne « Tirez la poignée pour changer la taille » prend alors la place de la rangée
  BRouter (`DrawControls`) ; une zone de quiétude n'a pas de poignée : la rangée BRouter reste.
- Le calcul passe les zones à BRouter en polygones (`polygons` = `lon,lat,lon,lat,…,poids|…`, interface AIDL de
  BRouter, vérifiée sur la branche principale) ; avec un poids, la zone devient un détour fortement conseillé plutôt
  qu'une interdiction : l'itinéraire passe quand même s'il n'y a pas d'autre chemin, et l'encart le dit. Exemple de
  l'aperçu (Chamonix, profil « Randonnée ») : 493 m, ↑ 88 m, 21 min en traversant ; 541 m, ↑ 88 m, 22 min en
  contournant par la piste à l'est. Les cercles à éviter existants (ADR-091) ne changent pas.
- Le calque n'a pas besoin d'être visible pour l'avertissement : il suffit que les données soient sur le téléphone
  (choix 6 a).
- **Sur le terrain** (choix 12 a) : alerte facultative, éteinte d'office (interrupteur du panneau « Zones
  affichées », § 5.2), à l'entrée dans une zone active au mois en cours pendant l'enregistrement ou le suivi d'une
  trace. Elle prend **le bandeau des alertes existant** (P22, celui de l'arrivée en fin de trace, capture
  `alerte-bandeau.jpg`), sous les boîtes et les pastilles : titre « Zone de quiétude », texte « Vous entrez dans
  « Tétras-lyre · Les Plans », à préserver jusqu'au 30 juin. », bouton « Compris » ; vibration et son suivent
  Réglages ▸ Alertes. Une fois par zone et par sortie. L'aperçu de ce bandeau, dessiné sur le SCAN 25, est retiré ;
  une capture d'un enregistrement dans une zone, sur OpenStreetMap, est demandée (rapport § 15.4).

### 5.5 Le crédit de Biodiv'Sports (choix 15 b)

Les zones sont publiées en citant la source, partout où elles se lisent :

| Où | Texte exact |
|---|---|
| Crédits de la carte (`Credits.short`, 4 s à chaque changement de cartes ; aperçu 07-quietude-carte-A) | « Biodiv'Sports », après les cartes de la pile : « © OSM · Biodiv'Sports » |
| Fiche du calque, ligne « Zones affichées » (aperçu 08-fiche-calque-quietude) | « Données Biodiv'Sports du 08/12/2026 » |
| Panneau « Zones affichées », dernière ligne (aperçu 08-zones-affichees) | « Données Biodiv'Sports du 08/12/2026 (LPO Auvergne-Rhône-Alpes) et réserves de l'INPN ; enregistrées avec les zones hors ligne. » |
| Légende, section des zones (aperçu 15-legende) | « Données Biodiv'Sports du 08/12/2026 » |
| Fiche d'une zone, en petit (aperçu 08-fiche-zone) | « Saisie par <structure>, mise à jour le <date> », puis « Données Biodiv'Sports du 08/12/2026 » ; son ⋮ : « Page de la zone » (biodiv-sports.fr) |
| « Plus ▸ Détails » de la fiche du calque (le crédit complet) | « Zones de quiétude : Biodiv'Sports (biodiv-sports.fr), dispositif animé par la LPO Auvergne-Rhône-Alpes et ses partenaires ; zones saisies par les structures qui les gèrent. Données du 08/12/2026. » puis « Réserves et arrêtés de protection : INPN (PatriNat), Licence Ouverte 2.0. » |
| Impression (légende de la page, § 7) | « Zones de quiétude : Biodiv'Sports, données du 08/12/2026 » |
| Aide et à propos ▸ Vie privée et données | « Les zones de quiétude de la faune viennent de Biodiv'Sports (biodiv-sports.fr) : l'application lui demande celles de l'écran ou de la zone enregistrée, sans rien envoyer d'autre que ce rectangle. » |

La date est celle du dernier téléchargement des zones à l'écran (la plus ancienne s'il y en a plusieurs, § 3.3).

## 6. Téléchargement avec la zone

- **« Enregistrer une zone »** (ADR-080) : sous « Cartes », une ligne repliable **« Données »** (« Réseau mobile,
  Zones de quiétude de la faune · 2 sur 2 ») avec une ligne par calque de données de la pile, cochée d'office, écrite
  comme celle d'une carte (ce qui sera téléchargé, puis le poids), sans barre de zooms : les données ne dépendent pas
  du zoom.
  - « Réseau mobile · calculé » : « 37 tuiles d'altitudes à télécharger · 5,3 Mo, effacées après le calcul · 3 Ko
    gardés » (aperçu 10) ; « Réseau mobile · carte ARCEP » : « 1 tuile à télécharger · 40 Ko · ARCEP du 30/06/2026 »
    pour le même cadre (une tuile au zoom 12 et ses 10 couches, § 4.5 ; non dessiné) ;
  - « Zones de quiétude de la faune » : « 4 zones · 9 Ko · Biodiv'Sports du 08/12/2026 », ou « Aucune zone ici ·
    Biodiv'Sports du 08/12/2026 » (la zone garde alors qu'il n'y en a pas : hors ligne, « aucune zone » et « pas de
    données » ne se confondent pas) ;
  - les calques calculés des autres conceptions (risque d'avalanche, ombre du soleil, par exemple avec le favori
    « Couverture ») y prennent leur ligne comme le disent leurs specs ; les tuiles d'altitudes qu'ils partagent avec
    le calcul du réseau ne se comptent et ne se téléchargent qu'une fois. Le total en tête du panneau compte, comme
    aujourd'hui, ce qui sera téléchargé, altitudes du calcul comprises (« 20,4 Mo », « 599 tuiles à télécharger · 44
    déjà stockées » pour le cadre de l'aperçu 10 : 15,1 Mo de cartes et 5,3 Mo d'altitudes) ; la ligne du réseau dit
    ce qui est effacé et ce qui est gardé. Le fichier des antennes de France (2,5 Mo) n'y entre pas : il est sur le
    téléphone depuis l'ajout du calque et n'appartient à aucune zone (§ 3.3).
- **Téléchargements** : la zone montre une étape de plus, « Calcul du réseau mobile », avec son avancement.
- **Stockage** : une ligne « Données ouvertes » (poids par jeu) ; « Mettre à jour » retélécharge les données des
  zones et recalcule si le fichier des antennes a changé.
- **Mises à jour** : la fiche du calque dit l'âge des données ; au-delà de 3 mois pour le réseau (une antenne de plus
  change tout un vallon) et de 6 mois pour les zones, la date passe en couleur d'avertissement et « Mettre à jour »
  apparaît. Rien ne se met à jour tout seul en données mobiles.

## 7. Impression

Les calques de données sont des tuiles comme les autres : l'impression (`PrintLayers`) les dessine si elle passe par
le même intercepteur ; la légende de la page imprimée gagne la ligne du calque (mode, opérateur, usage, date, source).
À vérifier au codage (P41.12.5) ; sinon, tâche à part.

## 8. Vérifications prévues

- `:core` (JVM) : chaîne des réglages (aller-retour), index des cases, point dans un polygone (multipolygones, trous),
  périodes (mois à cheval sur l'année : décembre à juin), seuils et classes ; budget radio sur des cas d'école
  (espace libre : niveau exact ; lame unique : J(v) des tables de l'UIT ; antenne derrière un mur de 500 m : classe
  Aucun ; Hata : valeurs publiées) ; brique d'horizon (plateau plat, cône, mur) ; parité au bit près Kotlin / Rust
  (`EngineParityTest`).
- Analyse des réponses des services (fichiers d'exemple dans `src/test/resources`, extraits courts) : CSV de l'ANFR,
  réponse GeoJSON de Biodiv'Sports, tuiles de classes de l'ARCEP ; champs manquants, géométries invalides, format
  changé → `Problems.expected`, rien d'affiché, pas de plantage.
- Rendu (Robolectric, `*RenderTest`) : fiche du calque, panneau « Réseau affiché », ligne du réseau au point central
  et ses options, pastille et panneau « Légende » (sections des quatre calques, thèmes clair et sombre), puce et pile
  du favori « Couverture », ligne « Données » d'« Enregistrer une zone », fiches d'antenne et de zone, comparés aux
  aperçus validés.
- Favori « Couverture » : appliqué sur une installation neuve, il donne la pile du § 3.7 (ordre, opacités, modes de
  fusion, réglages des calques) ; « Rétablir » le ramène.
- Émulateur (`tools/emulator/smoke.sh` puis à la main) : ajout des calques, zone enregistrée puis mode avion, appui
  sur une zone et une antenne, itinéraire qui traverse une zone, temps du calcul sur la zone d'essai.
- **Vrai téléphone** (l'utilisateur) : comparer le calque calculé et la carte de l'ARCEP à ce que le téléphone capte
  sur une sortie (barres de réseau notées à quelques points), et le temps du calcul sur un téléphone réel.

## 9. Calage du mode Calculé

Mesure de la session (rapport § 4.4, aperçus 13) sur Cervières (Hautes-Alpes, 226 km²), contre la seule carte de
l'ARCEP disponible ici : l'union des zones sans aucun réseau d'appel des quatre opérateurs (2G/3G voix, 2026 T2),
extraite par un projet tiers.

| | ARCEP | Calculé (seuils de départ) |
|---|---|---|
| Aucun réseau d'appel, tous opérateurs | 23,6 % de la zone | 17,5 % |
| Couvert, Orange (appels 2G/3G) | 37,7 % | 80,8 % |
| Couvert, SFR | 69,3 % | 80,0 % |
| Couvert, Bouygues Telecom | 69,4 % | 80,1 % |
| Couvert, Free | 54,3 % | 61,1 % |

- Les deux cartes classent pareil (réseau ou pas) **80 %** de la zone ; des 53 km² sans réseau de l'ARCEP, le calcul
  en trouve 45 % ; 61 % de ce qu'il dit sans réseau l'est aussi pour l'ARCEP.
- Le calcul est **optimiste** : il faudrait placer le seuil « Aucun » à −14,3 dB au lieu de −20 dB pour retrouver la
  surface de l'ARCEP. L'accord point par point n'en progresse pas (78 % au lieu de 80 %) : les écarts tiennent surtout
  à **l'endroit** (vallons, forêt, sites que le calcul voit trop bien), pas au niveau moyen ; un seuil seul ne suffit
  pas à caler. L'écart d'Orange vient surtout de la 3G (sa 2G est éteinte) : les paramètres de la 3G sont trop
  favorables.
- **Calage prévu** (P41.12.9) : sur une dizaine de zones de montagne et de moyenne montagne, ajuster par technologie
  la PIRE et les seuils pour que le calcul retrouve les cartes de l'ARCEP (surfaces et accord point par point),
  essayer une perte de sol (forêt, d'après une carte d'occupation du sol ouverte) ; la référence Kotlin et le moteur
  Rust gardent les mêmes constantes (ADR-119). Puis les relevés de l'utilisateur sur le terrain.
- Tant que le calage n'est pas fait, la source du mode Calculé dit « une estimation, pas une mesure », et le mode
  Auto prend la carte de l'ARCEP là où elle est enregistrée (choix 14 a).
