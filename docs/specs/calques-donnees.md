# Calques de données : réseau mobile et zones de quiétude de la faune (P41.12, P41.13)

> Conception du 2026-12-08 (session cloud `p41-couches`, consigne `docs/BRIEF-p41-couches.md`) des propositions N15
> et N16, retenues par l'utilisateur le 2026-12-08 (`docs/plan-propositions-2026-12.md` § 3.6). **Rien n'est codé** :
> aperçus `docs/previews/p41-couches/index.html` (PNG dans `docs/previews/p41-couches/img/`), questions
> `docs/previews/p41-couches/questions.md`, sources, mesures et découpage en tâches
> `docs/previews/p41-couches/rapport.md`. Les points marqués **Q n** attendent la réponse de l'utilisateur ; la
> spec suit la recommandation en attendant. Aperçus refaits le même jour sur les captures réelles de l'application,
> après le contrôle sur émulateur de la session principale (rapport § 10), puis corrigés le 2026-12-09 après son
> contre-essai (rapport § 12) : les textes, formats et chiffres de cette spec sont ceux des aperçus.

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
| Biodiv'Sports (LPO AURA et partenaires) | Zones sensibles : espèce ou zone réglementaire, 12 mois de période, pratiques, texte, structure, géométrie | API Geotrek v2 (`/api/v2/sensitivearea/?in_bbox=…&period=ignore&format=geojson&page_size=1000`) | **Aucune licence trouvée** (**Q 15**) | En continu (`updated_after`) | France : ≈ 1 360 zones toutes périodes ; quelques dizaines de Ko pour un massif |

### 2.1 Où ToolMap prend les données (Q 13)

Recommandé (A) : **la CI de ToolMap prépare les jeux lourds** et les publie dans une release du dépôt public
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
  chez ToolMap tant que la licence n'est pas claire.

Variante B : l'application interroge l'API de l'ANFR par zone, et le mode Carte ARCEP attend un service officiel
de tuiles (il n'en existe pas aujourd'hui). Variante C : comme B, sans mode Carte ARCEP.

## 3. Le calque de données, nouveau genre de calque

### 3.1 Dans la pile

- **Source intégrée** : chaque jeu est une `TileSource` fournie par l'application (comme `terrarium` ou la
  couverture des tuiles stockées), `isLayer = true`, avec un serveur au schéma réservé `toolmap-data:<jeu>`
  (`toolmap-data:reseau`, `toolmap-data:quietude`), comme `offline://stored-tiles` (ADR-014) ou `toolmap-map:`
  (ADR-031). Elle n'a ni URL de serveur, ni AQX, ni « Mettre à jour » de carte ; elle ne s'exporte pas en AQX.
- **Crédits** : comme toute source, elle porte sa mention (`copyright` : « ANFR » en mode Calculé, « ARCEP » en mode
  Carte ARCEP, « Biodiv'Sports ») ; la ligne des crédits de la carte (`Credits.short`, montrée 4 s à chaque
  changement de cartes) la nomme après les cartes de la pile (aperçu 07-A : « © IGN · OSM · PETZL · Biodiv'Sports »).
- **Tuiles dessinées** : MapLibre demande `https://donnees.toolmap.local/<jeu>/{z}/{x}/{y}?<réglages>` ; un
  intercepteur (`DataLayerInterceptor`, à côté de `CoverageInterceptor`) dessine la tuile à partir des données
  stockées et la rend en PNG (encodeur rapide du moteur natif quand il est là, `Compute.encodePng`). Une tuile
  dessinée **n'est jamais stockée** : seules les données le sont. Pas de donnée à cet endroit → 404 (rien dessiné,
  la carte du dessous se voit), comme une tuile d'altitudes absente pour le masque d'altitude (ADR-068).
- **Réglages dans l'URL** : les réglages propres au calque (mode, opérateur, usage, palette, mois, pratiques…)
  voyagent dans la requête des tuiles (`?mode=calc&op=sfr&use=voix`), comme la bande d'altitude (`?alt=`, ADR-068)
  et la recette de fusion (`?blend=`, ADR-111). Un réglage changé est une nouvelle source : MapLibre redemande les
  tuiles de l'écran sans vider son cache des autres. Ils sont gardés dans la configuration du calque :
  `LayerConfig.dataParams: String?` (la même chaîne de requête), donc dans l'espace de travail, les favoris et la
  sauvegarde, sans nouveau fichier.
- **Ce qui marche sans rien ajouter** : œil, opacité, conditions d'affichage (zoom ; la bande d'altitude aussi, sans
  intérêt ici mais sans danger), couleurs et fusion (ADR-111 : la tuile dessinée passe dans la même recette),
  ordre, favoris, partage d'un favori (les réglages voyagent avec), impression (§ 7).
- **Ce qui change dans la fiche du calque** (P34, ADR-076) : une ligne de plus, propre au jeu, entre l'opacité et
  « Conditions d'affichage » : « Réseau affiché » (§ 4.6) ou « Zones affichées » (§ 5.2), qui ouvre un panneau sur
  le modèle de « Conditions d'affichage » (barre ⇄ + − au-dessus, en-tête, ×). Les autres lignes ne changent pas
  (état et vignette, « Opacité » et sa pastille, « Conditions d'affichage », « Couleurs », « Ordre », « Plus »).
  « Plus » garde ses quatre entrées : « Détails » montre, pour un calque de données, les sources, leurs dates et
  leurs licences (pas d'AQX) ; « Forcer la mise à jour » retélécharge les données (et refait le calcul du réseau) ;
  « Ne plus afficher les autres », « Ne plus afficher » comme pour une carte.
- **Où on les ajoute** : « Cartes disponibles ▸ Calques », dans un groupe nouveau **« Données ouvertes »**
  (`MapCatalog.GroupKind.DATA`, après les cartes IGN ; sous le titre, « ANFR · ARCEP · Biodiv'Sports · dessinées par
  ToolMap »), deux lignes : « Réseau mobile » et « Zones de quiétude de la faune » (**Q 8**), faites comme les
  autres : vignette dessinée à partir des données, nom, « Zooms 0 à 19 », interrupteur, ⋮. Tant que rien n'est
  stocké, ni poids à droite du groupe ni ligne « … sur l'appareil », comme pour une carte. L'interrupteur l'ajoute en
  haut de la pile, comme un autre calque ; l'en-tête compte les calques allumés.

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
  fait seul. Le reste attend un geste (**Q 7**) : en mode Carte ARCEP, la fiche du calque propose « Télécharger »
  (les tuiles de l'écran et leurs 10 couches, ≈ 0,2 Mo, § 4.5) ; en mode Calculé, le calcul demande les altitudes de
  l'écran et de 30 km autour (≈ 5 Mo, effacées après le calcul) : la fiche du calque et le menu du point central
  disent « Réseau pas encore calculé ici » et proposent « Calculer ici » avec le poids (aperçus
  04-fiche-reseau-calculer-ici et 05-point-central-pas-calcule ; la pastille de légende dit « Pas encore calculé
  ici »).
- **Hors ligne, sans données** : rien n'est dessiné. Réseau : les mêmes mots, « Réseau pas encore calculé ici », et
  « Calculer ici » grisé, puisqu'il faut télécharger les altitudes. Zones de quiétude : la fiche du calque dit « Pas
  de données ici : enregistrez la zone », qui ne se confond pas avec « Aucune zone ici » (§ 6). Ces deux états hors
  ligne ne sont pas dessinés dans les aperçus : leur aperçu viendra avec le codage (P41.12.6, P41.13.3).

## 4. Réseau mobile (P41.12)

### 4.1 Un calque, deux modes

Un seul calque « Réseau mobile », avec un choix **Calculé** / **Carte ARCEP** dans sa fiche (**Q 1**, variante A) :
la légende, l'opérateur et l'usage sont les mêmes, l'utilisateur compare les deux d'un geste. Variante B : deux
calques séparés, qui peuvent s'afficher l'un sur l'autre. Mode à l'ajout (**Q 14**) : la carte ARCEP là où elle est
enregistrée, le calcul ailleurs (recommandé après la mesure du § 9).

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
- **Poids d'une zone** (cadre de l'aperçu 10, 0,96 × 1,05 km à Chamonix) : 37 tuiles d'altitudes (une au zoom 12
  pour le cadre, 36 au zoom 11 pour la marge), 5,3 Mo, effacées après le calcul ; ≈ 3 Ko de niveaux gardés (les
  37 × 41 cases du cadre, 10 couches, pas de 2 dB ; 4,0 Ko au pas de 1 dB). La marge de 30 km fait presque tout
  le poids : une petite zone ou un écran demandent ≈ 5 Mo d'altitudes (« Calculer ici » : 35 tuiles, 5,0 Mo pour
  l'écran de l'aperçu 04). Le fichier des antennes de France n'entre dans le poids d'aucune zone (§ 3.3, § 3.5).
- **Temps** (prototype Python et numpy, un cœur ; rapport § 4.2) : 169 sites pour l'écran « Rando Hiver » des aperçus
  (5,5 × 12,2 km au-dessus d'Argentière) en 72 s ; 268 sites pour un écran du Vercors en 57 s ;
  116 sites pour 226 km² à Cervières en 164 s. En Rust sur le téléphone, attendu de l'ordre de 10 à 30 s pour une zone
  de randonnée (à mesurer, P41.12.4). Le calcul tourne après le téléchargement de la zone, dans le même travail en
  arrière-plan, avec sa ligne dans « Téléchargements » (« Calcul du réseau mobile · 116 sites »).

### 4.5 Mode Carte ARCEP

- **Ce qui est montré** : les cartes « couvertures théoriques » de l'ARCEP, par opérateur (Orange, SFR, Bouygues
  Telecom, Free) et usage : « Appels et SMS » = carte 2G/3G voix (niveaux « très bonne », « bonne », « limitée »),
  « Internet » = carte 4G (mêmes niveaux) ; « Tous les réseaux » = le meilleur niveau des quatre. Ce que l'ARCEP
  publie aussi (2G seule, 3G et 5G sans niveaux) n'est pas proposé.
- **Légende** : les mêmes couleurs que le mode Calculé, avec les mots de l'ARCEP : « Très bonne », « Bonne »,
  « Limitée », « Aucune ». Date : le trimestre (« Carte ARCEP du 30/06/2026 »).
- **Préparation** (Q 13, A) : les GeoPackage sont en Lambert-93, une entité par département et par niveau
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
  plutôt moins. D'où : l'écran de l'aperçu 04 (6 tuiles) ≈ 0,2 Mo, le cadre de l'aperçu 10 (1 tuile) ≈ 40 Ko, une
  zone de 20 × 20 km (9 à 16 tuiles) 0,4 à 0,6 Mo. À remesurer par le workflow sur les vraies cartes (ordre de
  grandeur d'un tiers : 46 Ko en PNG 1 bit pour l'union « aucun réseau » de Cervières, 174 tuiles de z8 à z14).
- **Licence** : Licence Ouverte ; la fiche du calque et l'impression citent « Arcep, Mon Réseau Mobile » et le
  trimestre.
- **Pas de tuiles de Mon Réseau Mobile** : le site de l'ARCEP sert ses tuiles vectorielles par un serveur de
  prestataire non documenté comme service public ; ToolMap ne s'y branche pas.

### 4.6 Opérateur, usage et fiche du calque

- Par défaut, l'opérateur de la carte SIM (`TelephonyManager.getSimOperator()`, code pays et réseau : 208 01 Orange,
  208 10 SFR, 208 15 Free, 208 20 Bouygues Telecom ; les opérateurs virtuels se ramènent à leur réseau hôte quand le
  code le permet), sans permission ; sans carte SIM ou hors de France : « Tous les réseaux » (**Q 3**).
- **Ligne de la fiche** « Réseau affiché » (« Calculé · Free · appels et SMS ») ; elle ouvre le panneau « Réseau
  affiché » : « Mode » (Calculé / Carte ARCEP), « Opérateur » (menu : « Free · votre carte SIM » d'abord, puis Orange,
  SFR, Bouygues Telecom et « Tous les réseaux »), « Usage » (« Appels et SMS » / « Internet »), « Antennes sur la
  carte » (interrupteur, « À partir du zoom 13 »), la légende et la source (« Calculé d'après les antennes de l'ANFR (fichier du 03/12/2026) et le relief : une
  estimation, pas une mesure »). La carte reste visible au-dessus. En mode Carte ARCEP sans carte ici : l'encart
  « Pas de carte de l'ARCEP ici », « Elle s'enregistre avec les zones hors ligne ; pour cet écran : 6 tuiles,
  ≈ 0,2 Mo. », et « Télécharger » (aperçu 04-reseau-affiche-arcep).

### 4.7 Affichage et légende

- **Palette** (**Q 2**) : A, des bleus du plus foncé (bon) au plus clair (faible), et des hachures rouges là où il n'y a
  aucun réseau (le motif « Interdit » des croquis) ; B, feu tricolore vert, jaune, orange, rouge ; C, rien là où l'on
  capte, hachures orange (faible) et rouges (aucun) seulement. Recommandée : A, qui se lit sur une carte en couleurs
  (le rouge plein et le vert se confondent avec les forêts, les pentes et les itinéraires).
- **Légende** (**Q 9**) : une pastille **sous les boîtes** de la carte, là où l'application met déjà la pastille
  « Partage actif » (`carte-pastille-partage.jpg` ; celle de l'enregistrement est en haut à droite,
  `alerte-bandeau.jpg`), dit ce qui est dessiné (« Réseau Free · appels et SMS » et les quatre couleurs avec leurs
  mots ; « Quiétude · décembre » pour l'autre calque) ; un appui ouvre la fiche du calque. Ses pastilles de couleur
  sont les couleurs que le calque donne à une carte blanche, dans les deux thèmes : la carte ne change pas avec le
  thème. Pas en bas à gauche : les crédits de la carte y passent (« © OSM · IGN »). Sans elle, l'opérateur affiché ne
  se lirait que dans la fiche.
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

- **Réseau ici** : quand le calque est dans la pile, le bloc teinté du menu du point central (G12) gagne une ligne,
  sous « 1854 m · relief » : « Free : faible · tous les réseaux : bon » (icône de pylône). Pas encore calculé à cet
  endroit : la ligne dit « Réseau pas encore calculé ici » et le menu gagne la rangée « Calculer ici », « ≈ 5,0 Mo
  d'altitudes, effacées ensuite » (§ 3.5, **Q 7** ; aperçu 05-point-central-pas-calcule) ; hors ligne, elle est
  grisée (non dessiné).
- **Réseau le plus proche** (**Q 10**) : une ligne du même menu, sous « Mesurer depuis ici ». La recherche part **du
  point central** (le centre de l'écran, celui que le menu décrit), pas de la position GPS : la case de classe Moyen
  ou mieux la plus proche (à vol d'oiseau, 5 km au plus), dite par sa distance, son cap et son dénivelé (« Free moyen
  à 137 m, cap 42° NE, +113 m »). Un appui en fait la cible du guidage existant, comme « Définir comme cible ».
- **Membre silencieux** (option, **Q 11**) : dans la liste des membres du partage, un membre dont la dernière position
  tombe dans une case « Aucun » pour tous les réseaux porte « Dernière position sans réseau (calcul) » : on comprend
  pourquoi il ne donne plus de nouvelles, sans rien savoir de son opérateur.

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
- **Licence** (**Q 15**) : aucune licence ni condition d'usage trouvée (deux relevés indépendants : pas de mentions
  légales, pas de champ de licence) ; le widget de la LPO est libre (Unlicense) mais cela ne vaut que pour son code.
  Des services l'intègrent déjà (Camptocamp appelle l'API directement ; Geotrek, Visorando, Skitour, Whympr cités par
  la LPO). Recommandé : demander l'accord écrit de Biodiv'Sports avant la première release ; d'ici là, le calque
  n'est que dans l'APK de debug.
- **Zones réglementaires** : dans la même API (catégorie « réglementaire », sans espèce). Complément possible sous
  Licence Ouverte : les espaces protégés de l'INPN (PatriNat) par le WFS de l'IGN (`data.geopf.fr/wfs/ows`, couches
  `patrinat_apb:apb`, `patrinat_rnn:rnn`, `patrinat_pn:parc_national`…), non vérifié (serveur injoignable).

### 5.2 Affichage

- **Actives ce mois-ci** (le mois choisi fait partie de leur période) : remplissage **vert** léger, contour plein,
  motif de points (le motif « À préserver » des croquis). Pas d'orange : c'est la couleur des itinéraires et des
  traces en cours d'édition (`EditLayers`, #F57C00).
- **Hors période** (**Q 4**) : contour gris pointillé, sans remplissage (variante A), cachées (B) ou dessinées comme
  les actives (C).
- **Zones réglementaires** (arrêté de protection de biotope, réserve naturelle…) : contour violet et hachures
  violettes, toujours dessinées : ce sont des règles, pas des recommandations.
- **Ligne de la fiche** « Zones affichées » (« Toutes les pratiques · décembre · alerte éteinte ») ; elle ouvre le
  panneau « Zones affichées », sur le modèle de « Conditions d'affichage » :
  - **Mois** : le mois en cours par défaut (« Décembre (ce mois-ci) »), un autre pour préparer une sortie à une autre
    saison (**Q 5**) ; la pastille de légende le rappelle (« Quiétude · décembre »).
  - **Pratiques** : puces, « Toutes » d'office ; les autres (randonnée, ski de rando, raquettes, escalade,
    parapente…) suivent la liste des pratiques de Biodiv'Sports et ne gardent que les zones qui les concernent.
  - **Alerte à l'entrée d'une zone** (**Q 12**), éteinte d'office ; vibration et son suivent Réglages ▸ Alertes.
  - La légende (en vigueur, autre saison, règle) et la source.

### 5.3 Fiche d'une zone

La fiche d'un waypoint (feuille du bas, appui sur la zone ; aperçus 08-fiche-zone et 08-fiche-zone-menu) : pastille
verte et pictogramme, nom, « Zone de quiétude · <espèce> » ; distance et cap jusqu'au **bord le plus proche**, depuis
la position, aux formats de la fiche d'un waypoint (« 111,5 km », « cap 211° SW ») ; quand la position est **dans** la
zone, « Vous êtes dans cette zone » à leur place (non dessiné). Puis la période en clair (« À préserver du
1er décembre au 30 juin ») et la **barre des douze mois**, la période en vert comme la zone sur la carte, le mois en
cours marqué ; pratiques concernées ; recommandations (texte de Biodiv'Sports, sans HTML) ; en petit, la structure qui
a saisi la zone et la date de sa mise à jour (« Saisie par <structure>, mise à jour le <date> »), puis la date des
données (« Données Biodiv'Sports du 08/12/2026 ») (Q 15). Pas d'« Aller vers ce point » ni de tuiles : une zone à
préserver ne se rejoint pas. Le ⋮ de l'en-tête donne « Page de la zone » (la page de la zone sur le site de
Biodiv'Sports, en ligne). « Éviter » est dans le panneau de l'itinéraire (§ 5.4).

### 5.4 En préparant un itinéraire

- Quand un itinéraire calculé ou dessiné (P19, P30) **traverse une zone active** au mois choisi (le mois en cours par
  défaut), l'encart des alertes du panneau « Itinéraire » (sable, celui des alertes de la page Partage), sous
  « Suivre les chemins », le dit : « Traverse 1 zone de quiétude active », « Chamois, à préserver jusqu'au 31 mars
  (74 m). », avec « Éviter » et « Voir » (cadre la carte sur la zone) (**Q 6**, variante A ; aperçu 09-itineraire-A).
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
- Variantes (**Q 6**) : B, l'encart informe seulement (« Voir ») et l'on contourne à la main par Outils ▸ Éviter une
  zone ; C, BRouter contourne d'office les zones actives (elles restent dessinées en vert, ce ne sont pas des zones à
  éviter de l'éditeur) et l'encart dit seulement le détour : « Contourne 1 zone de quiétude active », « Chamois :
  détour de 48 m, 1 min de plus. ».
- Le calque n'a pas besoin d'être visible pour l'avertissement : il suffit que les données soient sur le téléphone
  (**Q 6** dit si l'avertissement est permanent ou suit l'œil du calque).
- **Sur le terrain** (**Q 12**) : alerte facultative à l'entrée dans une zone active pendant l'enregistrement ou le
  suivi d'une trace, avec le mécanisme des alertes existant (P22), désactivée par défaut.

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
    données » ne se confondent pas).
  Le total en tête du panneau compte, comme aujourd'hui, ce qui sera téléchargé, altitudes du calcul comprises
  (« 20,4 Mo », « 599 tuiles à télécharger · 44 déjà stockées » pour le cadre de l'aperçu 10 : 15,1 Mo de cartes et
  5,3 Mo d'altitudes) ; la ligne du réseau dit ce qui est effacé et ce qui est gardé. Le fichier des antennes de France
  (2,5 Mo) n'y entre pas : il est sur le téléphone depuis l'ajout du calque et n'appartient à aucune zone (§ 3.3).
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
- Rendu (Robolectric, `*RenderTest`) : fiche du calque, menu du point central, ligne « Données » d'« Enregistrer une
  zone », fiches d'antenne et de zone, comparés aux aperçus validés.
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

- Les deux cartes classent pareil (réseau ou pas) **80 %** de la zone ; des 53 km² sans réseau de l'ARCEP, le calcul en
  trouve 45 % ; 61 % de ce qu'il dit sans réseau l'est aussi pour l'ARCEP.
- Le calcul est **optimiste** : il faudrait placer le seuil « Aucun » à −14,3 dB au lieu de −20 dB pour retrouver la
  surface de l'ARCEP. L'accord point par point n'en progresse pas (78 % au lieu de 80 %) : les écarts tiennent surtout
  à **l'endroit** (vallons, forêt, sites que le calcul voit trop bien), pas au niveau moyen ; un seuil seul ne suffit
  pas à caler. L'écart d'Orange vient surtout de la 3G (sa 2G est éteinte) : les paramètres de la 3G sont trop
  favorables.
- **Calage prévu** (P41.12.9) : sur une dizaine de zones de montagne et de moyenne montagne, ajuster par technologie la
  PIRE et les seuils pour que le calcul retrouve les cartes de l'ARCEP (surfaces et accord point par point), essayer
  une perte de sol (forêt, d'après une carte d'occupation du sol ouverte) ; la référence Kotlin et le moteur Rust
  gardent les mêmes constantes (ADR-119). Puis les relevés de l'utilisateur sur le terrain.
- Tant que le calage n'est pas fait, la fiche du mode Calculé dit « estimation » et le mode Carte ARCEP est
  recommandé là où il existe (**Q 14**).
