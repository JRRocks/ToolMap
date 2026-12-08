# P41.12 et P41.13 — Réseau mobile et zones de quiétude de la faune : rapport de conception

Session cloud `p41-couches`, 2026-12-08. Consigne : `docs/BRIEF-p41-couches.md` de la branche
`conception/groupes-hierarchiques` (commit `c28eaa1`, version 0.4.293), § 3.6 de `docs/plan-propositions-2026-12.md`
(propositions N15 et N16). Branche de travail : `claude/zealous-johnson-lidpin`. Le marqueur `.conception-privee` est
resté à la racine ; ni le code de l'application, ni `version.properties`, ni le journal, le plan ou les décisions n'ont
été touchés.

| Livré | Contenu |
|---|---|
| `docs/specs/calques-donnees.md` | La spec : calque de données (nouveau genre de calque), réseau mobile (mode Calculé, mode Carte ARCEP), zones de quiétude, téléchargement avec la zone, impression, vérifications, calage |
| `docs/previews/p41-couches/index.html` | Les aperçus, refaits sur les captures réelles (§ 10) : 12 bandes, chacune « Aujourd'hui » (captures, clair et sombre) puis « Proposé » et ses variantes ; les questions concernées dans le titre de chaque bande |
| `docs/previews/p41-couches/img/` | 36 PNG, un par écran proposé, 800 px de large (400 px CSS à l'échelle 2), 13,6 Mo en tout |
| `docs/previews/p41-couches/assets/` | Captures composées (réseau calculé dessiné sous les boîtes, les boutons et les panneaux de l'application), vignettes des calques, images du calage (9,3 Mo) |
| `docs/previews/p41-couches/questions.md` | 15 questions, la réponse A recommandée, l'image à regarder pour chacune |
| `docs/previews/p41-couches/rapport.md` | Ce rapport |
| `tools/p41-couches/` | Prototypes et scripts de mesure, avec leur mode d'emploi (`README.md`) |

## 1. Ce qui a été fait

1. **Lecture** : `CLAUDE.md`, le plan P41 (§ 2 et § 3.6), `docs/PLAN.md`, `docs/DECISIONS.md` (ADR-014, 031, 059,
   064, 068, 080, 091, 109, 111, 114, 116, 119, 121, 124), `docs/specs/performance.md` (règles d'usage des serveurs),
   `elevation-maps.md`, `blend-modes.md`, `routing.md`, `multi-zoom.md`, et le code des calques, des tuiles et du
   téléchargement de zone (`TileSource`, `LayerConfig`, `StyleApplier`, `TileInterceptor`, `CoverageInterceptor`,
   « Enregistrer une zone », `IBRouterService.aidl`, `EditLayers`, `SketchFills`, `TrackStats`, `CenterQuickMenu`).
2. **Sources** (§ 2) : accès, licences, rythme et poids de l'ANFR, de l'ARCEP et de Biodiv'Sports, plus OpenCellID,
   la Suisse et les méthodes de calcul de portée. Presque tous les serveurs officiels étaient fermés à la session
   (§ 8) : les mesures sont faites sur des copies publiques des fichiers officiels (GitHub), et chaque fois dit.
3. **Prototype du mode Calculé** (Python et numpy, `tools/p41-couches/reseau2.py`) sur les **antennes réelles** du
   fichier de l'ANFR du 03/12/2026 et le relief Terrarium, sur trois fenêtres (Chartreuse, Vercors, Cervières), puis
   sur les deux vues des captures (Argentière et Le Tour, Chamonix) : temps, poids, grille (§ 4).
4. **Calage contre la carte de l'ARCEP** à Cervières (Hautes-Alpes), seule carte réelle de l'ARCEP disponible ici
   (§ 4.4).
5. **Aperçus**, refaits le même jour après le contrôle sur émulateur de la session principale (§ 10) : chaque écran
   part d'une **capture réelle** de l'application (`docs/previews/p41-captures`, émulateur 1080 × 2400 à 420 dpi,
   version 0.4.293). « Aujourd'hui » montre la capture telle quelle, en clair et en sombre ; « Proposé » la retouche :
   ce qui change est dessiné en HTML dans les pixels de la capture (Roboto aux tailles de Material 3, icônes Material
   Symbols, couleurs prélevées sur les captures), le reste est la capture, entière ou découpée. Le réseau est
   **calculé pour de vrai** sur les vues des captures, géoréférencées par leurs boîtes de coordonnées et d'échelle :
   « Rando Hiver » au zoom 14 au-dessus d'Argentière et OpenStreetMap à Chamonix (antennes de l'ANFR, relief
   Terrarium, carte SIM Free), dessiné sous les boîtes, les boutons et les panneaux. Les zones de quiétude,
   l'itinéraire et les membres du groupe sont **inventés**. PNG faits avec Playwright, un par écran.
6. **Spec** `docs/specs/calques-donnees.md`, **questions** `questions.md`.
7. **Prototypes** rangés sous `tools/p41-couches/` (`README.md`) : relancés, ils redonnent `index.html`, `assets/`
   et les 36 PNG de `img/` à l'octet près (vérifié avant le push ; seul le temps de calcul noté dans les grilles
   change).

## 2. Sources vérifiées

Statut de chaque fait : **R** vérifié par une requête ou une mesure de la session ; **L** lu (documentation, code
officiel, fichier ou rapport d'un tiers) ; **S** supposé ou extrapolé. Les numéros [n] renvoient à la liste du § 2.7.

### 2.1 ANFR : antennes

- **Fichier « observatoire »** (data.anfr.fr, jeu `observatoire_2g_3g_4g`), une ligne par émetteur. Mesure sur la
  copie publique de l'export du 03/12/2026 [9] (R) : 7z de 9 249 252 o, CSV de 192 544 488 o, **816 209 lignes**.
  Colonnes utiles : `adm_lb_nom` (opérateur), `sup_id` (support), `emr_lb_systeme` (« LTE 800 », « NR 3500 »…),
  `generation`, `statut`, `emr_dt`, `sup_nm_haut` (hauteur du support), `coordonnees` (« lat , lon » en décimal),
  `list_azimut` (« 90|210|330 » ou « ND »). Ni hauteur d'antenne, ni fréquence exacte (le système la donne).
  - Statuts : En service 621 123, Techniquement opérationnel 125 878, Projet approuvé 69 208 (R).
  - Quatre opérateurs : 70 401 supports distincts ; **99,72 %** des lignes ont au moins un azimut chiffré (R). Lignes
    par opérateur : Orange 192 134, SFR 203 970, Bouygues Telecom 206 507, Free Mobile 190 450 (R).
  - 2G : **45 émetteurs « En service » chez Orange**, contre 19 710 chez SFR et 19 232 chez Bouygues Telecom (R) ;
    Free n'a pas de 2G.
  - **Fichier France compact** (un point par support et opérateur, sans les « Projets approuvés » ; position, hauteur,
    systèmes, azimuts) : 130 083 points, 27,7 Mo de GeoJSON, **2,50 Mo en gzip** (R). C'est le fichier que la spec
    propose de préparer chaque mois (Q 13 A).
  - Rythme : hebdomadaire sur data.anfr.fr [12] (L). Licence Ouverte 2.0 [12] (L) : citer « ANFR » et la date.
- **API de data.anfr.fr** : portail Data4Citizen, API compatible OpenDataSoft v1,
  `/d4c/api/records/1.0/search/?dataset=observatoire_2g_3g_4g&rows=…&geofilter.polygon=…` (L, [10][11]) ;
  `start + rows` ≤ 10 000 ; aucune clé exigée trouvée. **Contradiction** : la documentation dit les filtres
  géographiques « pas encore supportés », une application tierce s'en sert avec une réponse enregistrée (56 résultats
  autour d'un point) [10] (L). Requête réelle impossible (R). Reconstitution sur la copie du rectangle
  45,0–45,4 N × 5,7–6,2 E (39 × 44 km, Isère) : 4 041 lignes, 377 supports ; en GeoJSON compact 150 Ko, **12,5 Ko en
  gzip** (R) : une requête par zone suffirait (variante Q 13 B).
- **Installations de plus de 5 W** (data.gouv.fr, jeu `551d4ff3c751df55da0cd89f`) [1] : zip mensuel de 65 Mo
  (376 Mo décompressé) (L, [4]) ; tables `SUP_SUPPORT`, `SUP_ANTENNE` (dont **`AER_NB_ALT_BAS`, hauteur de l'antenne
  au-dessus du sol**, et l'azimut par antenne), `SUP_EMETTEUR`, `SUP_BANDE` (L, [2][4][6]) ; coordonnées en degrés,
  minutes et secondes entières (pas d'≈ 31 × 21 m) (L, [4][7]). Piège : data.gouv a déjà republié un vieil export avec
  une date récente, choisir par le nom du fichier [5] (L). Licence Ouverte 2.0. Utile pour la hauteur des antennes
  (P41.12.2, facultatif) ; non téléchargé (R : serveur fermé).
- **Cartoradio** : aucune API publique trouvée (recherche de code : 0 résultat, R) ; export limité à un département
  (L). Non retenu.
- **Fichier des sites de l'ARCEP** (`data.arcep.fr/mobile/sites/`) : identifiant ANFR, position, technologies, sans
  azimut ni hauteur [13] (L). Non retenu : l'ANFR suffit.

### 2.2 ARCEP : cartes de couverture

- **Jeu « Mon réseau mobile »** (data.gouv `58c98b1888ee38770950152b`) [14] (L) ; fichiers
  `https://data.arcep.fr/mobile/couvertures_theoriques/<AAAA_Tn>/Metropole/00_Metropole/<AAAA_Tn>_couv_Metropole_<OP>_<TECHNO>_<USAGE>.gpkg.7z`,
  alias `/last/`, redirection vers un stockage S3 (L, [15][16]). Opérateurs `OF`, `SFR0`, `BOUY`, `FREE` ; 2G voix,
  2G/3G voix, 3G data, 4G data, 5G data : **19 fichiers** pour la métropole (Free n'a plus de carte 2G) (L, [15][16]).
- **Format** : GeoPackage en Lambert-93 (SRS maison `100000`, à forcer en EPSG:2154), une entité par département et
  par niveau, multipolygones de plusieurs Mo ; niveaux « très bonne », « bonne », « limitée » en 2G, 2G/3G et 4G,
  aucun niveau en 3G data et en 5G (L, [16]). **Poids** : la 4G seule ≈ 1,3 Go compressés, ≈ 3 Go décompressés (L,
  [8]). **Rythme** : 4G chaque trimestre, 2G/3G aux T2 et T4 ; dernier trimestre confirmé : **2026 T2** (situation au
  30/06/2026) (L).
- **Licence** : Licence Ouverte ; texte de la LO 2.0 : « mentionner la paternité de l'« Information » : sa source (au
  moins le nom du « Concédant ») et la date de dernière mise à jour » ; usage commercial et intégration dans une
  application permis [17] (L). Attribution relevée chez un tiers : « © Arcep — Mon Réseau Mobile » et le trimestre
  [16] (L). La version exacte de la licence reste à lire sur la fiche data.gouv (fermée).
- **Pas de service de tuiles public** (WMS, WMTS, XYZ, tuiles vectorielles) (L ; la Géoplateforme n'a pas pu être
  interrogée, R). Le site Mon Réseau Mobile (code officiel, GPL-3.0 [13]) sert ses tuiles vectorielles par
  `pg_tileserv` chez un prestataire (`.env` du dépôt) : rien ne les présente comme une API publique (S). ToolMap ne
  s'y branche pas (spec § 4.5).
- **Mesure sur une carte réelle** (R) : l'union « aucun réseau d'appel » des quatre opérateurs (2G/3G voix, 2026 T2)
  sur Cervières, extraite des GeoPackage par le projet tracesblanches [15] : `no_network.geojson` de 79 001 o,
  117 polygones, 2 913 sommets ; en PNG 1 bit de z8 à z14, 174 tuiles et **45 936 o** en tout.

### 2.3 Biodiv'Sports : zones de quiétude

- **API** : celle de Geotrek-admin, module « sensitivity » [19] (L, code de la branche principale ; version déployée
  non vérifiée) : `/api/v2/sensitivearea/`, `/api/v2/sensitivearea_species/`, `/api/v2/sensitivearea_practice/` ;
  paramètres `format=geojson`, `language`, `in_bbox=O,S,E,N`, `period` (**sans lui, seul le mois en cours sort** ;
  `ignore` donne tout), `practices`, `structures`, `fields`, `updated_after` ; pagination `page_size` ≤ 1 000, `count`,
  `next`. Champs : `id`, `name`, `description` (HTML), `period` (12 booléens), `practices`, `species_id` (nul pour une
  zone réglementaire), `structure`, `info_url`, `rules`, `update_datetime`, `geometry` (un point devient un polygone de
  16 côtés). Pratiques : 1 terrestre, 2 vertical, 3 aérien, 4 équipement [20] (L).
- **Volume** (L, comptes de tiers) : France, novembre 2026 : 236 zones actives dans le mois, 1 358 toutes périodes
  [21] ; un autre relevé : 751 zones [22]. Requête réelle impossible (R) : ni compte du Vercors, ni poids mesuré ;
  « quelques dizaines de Ko pour un massif » est une estimation (S).
- **Licence : aucune trouvée**, par deux relevés indépendants (pages de mentions légales en 404, aucun champ de licence
  dans l'API) [22][23] (L) ; l'un range la couche en usage personnel tant que la LPO n'a pas répondu [23]. Le widget
  de la LPO est sous The Unlicense [24], ce qui ne vaut que pour son code (L). D'où la **question 15**.
- **Qui l'utilise déjà** : Camptocamp appelle l'API directement (`fields=id,geometry,name,description,info_url,period`)
  et passe aussi par un WMS de l'ENSG [20] ; Geotrek-admin importe les zones (`BiodivParser`) [19] ; POAFF (espaces
  aériens pour le parapente) [25] ; Visorando, Skitour, Whympr cités par une page de la LPO (L, extraits de recherche).
- **Zones réglementaires** : dans la même API (catégorie « réglementaire », sans espèce) [19] (L). Complément ouvert
  possible : les espaces protégés de l'INPN (PatriNat) par le WFS de la Géoplateforme (`data.geopf.fr/wfs/ows`,
  couches `patrinat_apb:apb`, `patrinat_rnn:rnn`, `patrinat_pn:parc_national`…), Licence Ouverte 2.0, attribution
  « PatriNat (OFB, MNHN, CNRS, IRD), INPN » [23] (L ; non interrogé, R). C'est la variante C de la question 15.
- Copie d'un tiers consultée [30] : 169 zones (dont 131 réglementaires), sans géométrie, mises à jour de 2018 à 2024 ;
  elle confirme les champs et la catégorie réglementaire, mais ne sert pas à mesurer un poids.

### 2.4 Message type à Biodiv'Sports (question 15)

À envoyer par la page de contact de Biodiv'Sports ou de la LPO Auvergne-Rhône-Alpes (adresse non vérifiée : le site
était fermé à la session). À compléter : signature et adresse de réponse.

> Objet : utilisation des zones sensibles de Biodiv'Sports dans une application de randonnée hors ligne
>
> Bonjour,
>
> Je développe ToolMap, une application Android gratuite de cartographie et de randonnée hors ligne, dont le code est
> public (github.com/JRRocks/ToolMap). Je voudrais y afficher les zones sensibles de Biodiv'Sports, pour que les
> randonneurs les voient en préparant une sortie et sur le terrain, même sans réseau.
>
> Ce que l'application ferait :
> - elle interrogerait votre API (`/api/v2/sensitivearea/`, par rectangle, `period=ignore`) seulement pour les zones
>   que l'utilisateur prépare, et mettrait à jour par `updated_after`, sans requêtes répétées ;
> - elle garderait les zones sur le téléphone avec les cartes hors ligne de l'utilisateur, sans les republier ailleurs ;
> - elle montrerait les zones actives selon le mois, la fiche de chaque zone avec ses recommandations, un lien
>   « En savoir plus » vers votre page, et préviendrait quand un itinéraire en traverse une, avec la possibilité de
>   la contourner ;
> - elle citerait « Données Biodiv'Sports » et la date des données sur la carte, dans la fiche et à l'impression.
>
> Mes questions : acceptez-vous cet usage, y compris le stockage hors ligne ? Sous quelle licence ou quelles
> conditions les données sont-elles diffusées ? Quelle mention souhaitez-vous ? Y a-t-il des limites d'usage de l'API
> (fréquence, identification de l'application) ? À qui signaler une zone qui semble erronée ?
>
> Merci pour ce dispositif, et bonne journée.
>
> <signature>

### 2.5 Sources voisines, non retenues

- **OpenCellID** : CC BY-SA 4.0 (partage à l'identique), jeton obligatoire, « deux téléchargements de chaque fichier
  par jour » ; positions de **cellules estimées** par les contributeurs, pas de sites d'antenne ; taille du fichier
  France inconnue (serveur fermé) [26] (L). L'ANFR est plus juste et sous Licence Ouverte.
- **Suisse** : zones de tranquillité de la faune (`ch.bafu.wrz-wildruhezonen_portal`) et districts francs fédéraux sur
  geo.admin.ch [27] ; usage gratuit sous réserve d'usage raisonnable, téléchargement en masse par l'API STAC, pas par
  de nombreuses petites requêtes [28] (L). Hors du sujet de N16 (France) ; noté pour mémoire.
- **Méthodes de portée** (L, extraits de recherche) : Okumura-Hata (150 à 1 500 MHz, 1 à 20 km), COST-231-Hata
  (1 500 à 2 000 MHz ; erreur typique de 6 à 10 dB sans calage), ITM / Longley-Rice (profil de terrain, code de
  référence du NTIA [29]), diffraction en lame de couteau (UIT-R P.526). Le prototype prend Hata en terrain dégagé
  avec la diffraction sur le relief (§ 4.1) ; ITM serait plus juste en montagne, mais plus lourd à porter au bit près
  en Rust (à essayer au calage, P41.12.9).

### 2.6 Accès, licence et poids : résumé

| Jeu | Accès retenu (Q 13 A) | Licence | Poids | Rythme |
|---|---|---|---|---|
| Antennes ANFR | Fichier France préparé chaque mois par la CI, publié en release, téléchargé une fois | Licence Ouverte 2.0, « ANFR » et la date | 2,5 Mo pour la France | Mensuel (source hebdomadaire) |
| Cartes ARCEP | Tuiles de classes au zoom 12 préparées chaque trimestre par la CI, prises avec la zone | Licence Ouverte, « Arcep, Mon Réseau Mobile » et le trimestre | Source 1,3 Go pour la 4G ; ≈ 0,5 à 1 Mo pour 9 couches d'une zone de 20 × 20 km (S) | Trimestriel |
| Biodiv'Sports | API, par rectangle, depuis l'application | **Aucune trouvée** (Q 15) | Quelques dizaines de Ko par massif (S) | Continu |
| Altitudes du calcul | Tuiles Terrarium, la source d'altitudes que ToolMap utilise déjà | Données ouvertes (Terrain Tiles) | 128 à 147 Ko par tuile (R) ; ≈ 5 Mo pour une petite zone ou un écran (la marge de 30 km domine), effacés après le calcul (§ 4.5) | — |

### 2.7 Liste des sources

- [1] https://www.data.gouv.fr/fr/datasets/donnees-sur-les-installations-radioelectriques-de-plus-de-5-watts-1/ (fermé à la session)
- [2] https://github.com/btsearch/btsearch, `packages/country-packs/fr/sources/anfr/`
- [3] https://github.com/raoufRahmani/Best-mobile-operator/blob/HEAD/data/derniere_version.json
- [4] https://github.com/SouhailBourhim/RadioRef_QoD/blob/HEAD/docs/data_dictionary.md
- [5] https://github.com/Julien-M27/GeoTower, `app/src/test/java/fr/geotower/data/build/OfficialSourcesTest.kt`
- [6] https://github.com/looran/antennes/blob/HEAD/README.md
- [7] https://static.data.gouv.fr/resources/donnees-sur-les-installations-radioelectriques-de-plus-de-5-watts-1/20190904-044845/2019-08-description-des-tables.pdf (fermé)
- [8] https://github.com/raoufRahmani/Best-mobile-operator/blob/HEAD/DICTIONNAIRE_DONNEES.md
- [9] https://raw.githubusercontent.com/cayenne17/Archives-Observatoire-ANFR/HEAD/2026/20261203000000_observatoireod_20261203_data.gouv.7z
- [10] https://github.com/ToftMalone/All-Radio-Tools, `app/src/main/java/com/allnetworktools/data/TowerRepository.kt`, `app/src/test/resources/anfr_free_paris.json`
- [11] https://github.com/Deadier/deadier.github.io/blob/HEAD/README.md
- [12] https://github.com/cayenne17/Archives-Observatoire-ANFR/blob/main/Lien_de_t%C3%A9l%C3%A9chargement_data.anfr.fr.md
- [13] https://github.com/ARCEP-dev/Mon-Reseau-Mobile-v2 (`back_mrm/models/sites.py`, `back_mrm/scripts/couverture_theorique.py`, `front_mrm/`)
- [14] https://www.data.gouv.fr/fr/datasets/mon-reseau-mobile/ (fermé)
- [15] https://github.com/tracesblanches/tracesblanches, `crates/coverage/src/arcep.rs`, `fixtures/data/out/cervieres/coverage/`
- [16] https://github.com/paullagoguet-hue/couverture-mobile, `data-pipeline/layers.py`, `build_layer.sh`, `inspect_gpkg.py`
- [17] https://raw.githubusercontent.com/spdx/license-list-data/main/text/etalab-2.0.txt
- [18] https://github.com/tracesblanches/tracesblanches/blob/HEAD/research/etat-des-lieux.md
- [19] https://github.com/GeotrekCE/Geotrek-admin (`geotrek/api/v2/filters.py`, `pagination.py`, `serializers.py` ; `geotrek/sensitivity/parsers.py`, `models.py` ; `docs/user-manual/apis.rst`)
- [20] https://github.com/c2corg/c2c_ui (`src/js/apis/biodivsports-service.ts`, `src/components/map/map-layers-ol.ts`)
- [21] https://github.com/tracesblanches/tracesblanches/blob/HEAD/research/reports/04-ski-rando-nordique.md
- [22] https://github.com/Picturale/porquerolles/blob/HEAD/conception/CATALOGUE-SOURCES.md
- [23] https://github.com/tracesblanches/tracesblanches/blob/HEAD/docs/licences/sources-cartes-zones.md
- [24] https://github.com/lpoaura/biodivsport-widget/blob/HEAD/README.md
- [25] https://github.com/BPascal-91/poaff/blob/master/src/poaff.py
- [26] https://github.com/yuiseki/opencellid/blob/HEAD/README.md
- [27] https://github.com/geoadmin/mf-chsdi3/blob/master/chsdi/models/vector/bafu.py
- [28] https://github.com/geoadmin/doc-tech/blob/master/get-started/overview.md
- [29] https://github.com/NTIA/itm
- [30] https://github.com/CouLiBaLy-B/lpo_data_AI, `data/sensitive_areas.db`
- [31] Altitudes : `https://s3.amazonaws.com/elevation-tiles-prod/terrarium/{z}/{x}/{y}.png` (Terrain Tiles, données ouvertes ; joignable, R)
- [32] BRouter, paramètre `polygons` : `data/src/main/aidl/btools/routingapp/IBRouterService.aidl` du dépôt ToolMap (lignes 29 à 31)

## 3. Ce que la conception retient

- **Un seul genre nouveau, le calque de données** (spec § 3) : des tuiles dessinées par ToolMap à partir de données
  stockées, dans la pile « Cartes et calques » comme les autres calques, réglages dans l'adresse des tuiles (comme
  `?alt=` et `?blend=`), rien de stocké en tuiles. Les deux propositions en profitent, et un autre jeu ouvert pourra
  s'y ajouter sans nouveau mécanisme.
- **Réseau mobile, deux modes** comme l'a demandé l'utilisateur : « Calculé » (antennes de l'ANFR, relief, partout
  hors ligne une fois le fichier France pris) et « Carte ARCEP » (les cartes publiées, en tuiles de classes). Un seul
  calque avec un choix de mode (Q 1), l'ARCEP d'office là où elle est enregistrée (Q 14) tant que le calcul n'est pas
  calé.
- **Zones de quiétude** : vertes (l'orange est la couleur des itinéraires), selon le mois, réglementaires en violet,
  avertissement et « Éviter » quand un itinéraire en traverse une active (Q 6).
- **Tout se télécharge avec la zone hors ligne** (spec § 6) et **chaque calque dit la date de ses données** (fiche,
  téléchargement, impression).

## 4. Mesures

### 4.1 Le modèle du prototype (`tools/p41-couches/reseau2.py`)

Pour chaque site (support d'antennes) : des rayons assez serrés pour passer par chaque case jusqu'au bord de la portée
(8 rayons par case de rayon), sur le seul secteur qui traverse la zone demandée ; l'antenne en haut du support
(hauteur du support du fichier de l'ANFR, 25 m quand elle manque) ; le long de chaque rayon, la hauteur du relief
(Terrarium au zoom 12, ≈ 27 m) et la pente de l'obstacle le plus haut déjà rencontré, avec la courbure de la Terre
(k = 4/3). En chaque case, pour chaque système du site :

- **perte** = la plus grande de la perte en espace libre (distance oblique) et de la perte médiane d'Okumura-Hata en
  terrain dégagé (COST-231-Hata au-dessus de 1 500 MHz ; hauteur d'antenne au-dessus du sol du téléphone bornée à
  30–300 m ; distances sous 1 km prises à 1 km), plus la **diffraction** en lame de couteau sur l'obstacle dominant
  (J(v) de l'UIT-R P.526) et 4 dB pour le corps ;
- **gain** : diagramme de secteur du 3GPP sur les azimuts de l'ANFR propres au système : affaiblissement de
  12 (θ / 65°)² dB à l'horizontale et de 12 (φ / 10°)² dB à la verticale, inclinaison de 3°, 25 dB au plus ; sans
  azimut, omnidirectionnel ;
- **PIRE** du signal de référence : 32 dBm en 4G et 5G, 45 dBm en 3G, 55 dBm en 2G ; **seuil « bon »** : −100 dBm
  (4G, 5G), −90 dBm (3G), −85 dBm (2G) ; score = niveau − seuil ; classes Bon ≥ 0, Moyen ≥ −10, Faible ≥ −20 dB,
  sinon Aucun (spec § 4.2) ;
- **portée** coupée par bande : 30 km de 700 à 900 MHz, 20 km à 1 800, 15 km à 2 100, 10 km à 2 600, 5 km à 3 500 MHz.

Ce qu'il ignore : forêt, bâtiments, réflexions, charge du réseau, intérieur des bâtiments, antennes relais
d'intérieur, hauteur réelle de chaque antenne (le fichier « observatoire » ne donne que celle du support ; le jeu de
plus de 5 W la donnerait, P41.12.2).

### 4.2 Temps et poids du calcul (numpy, un cœur du conteneur)

| Fenêtre | Surface | Sites | Échantillons | Pas de rayon | Temps |
|---|---|---|---|---|---|
| Chartreuse et Grésivaudan, antennes réelles, espace libre | fenêtre d'essai | 730 | 75,4 M | 377 M | 113,8 s |
| idem, Okumura-Hata | idem | 730 | 75,4 M | 377 M | 137,6 s |
| Vercors, un écran des premiers aperçus (360 × 760 dp au zoom 13) | ≈ 4,9 × 10,3 km | 268 | 17,5 M | 145 M | **57 s** |
| Argentière et Le Tour, vue « Rando Hiver » des aperçus (1080 × 2400 px au 1:84 059) | ≈ 5,5 × 12,2 km | 169 | 22,9 M | 130 M | **72 s** |
| Chamonix, vue OpenStreetMap des aperçus (1:21 036) | ≈ 1,4 × 3,1 km | 171 | 2,1 M | 30,6 M | 18,5 s |
| Cervières, calage | 226 km² | 116 | 65,3 M | 180 M | **164 s** |

- Un site seul, portée de 20 km : 0,35 à 0,54 s, ≈ 3,3 M échantillons (R).
- **Altitudes** : 128 Ko par tuile Terrarium au zoom 12 (2 050 848 o pour 16 tuiles, R) ; mosaïque du Vercors
  110 tuiles, 14,2 Mo ; de Cervières, 144 tuiles, 19,5 Mo ; d'Argentière et du Tour, 121 tuiles, 16,4 Mo ; de
  Chamonix, 110 tuiles, 14,9 Mo (marge de 30 km au zoom 12 dans le prototype ; la spec la prend au zoom 11,
  spec § 4.4, d'après la mesure du § 4.3 ci-dessous).
- **Sur un téléphone** (S) : la boucle par pas de rayon fait quelques dizaines d'opérations ; 180 M pas en Rust sur
  quatre cœurs d'un téléphone récent donneraient **de l'ordre de 10 à 30 s** pour une zone de randonnée. À mesurer
  (P41.12.4), sur l'émulateur puis sur le téléphone de l'utilisateur.

### 4.3 Grille : zoom 11 contre zoom 12 (Chartreuse)

Fenêtre d'essai 45,20–45,38 N × 5,70–5,95 E, trois antennes placées pour l'essai. Altitudes au zoom 12 : 16 tuiles,
2,05 Mo, 3,1 s de téléchargement. Calcul de trois sites : 1,46 s au zoom 12, 0,40 s au zoom 11. Les deux grilles
donnent **la même classe dans 96,1 % des cases**, et une classe d'écart au plus dans 99,7 % (R). D'où la spec : zoom 12
dans la zone, zoom 11 dans la marge de 30 km où se trouvent les antennes lointaines.

### 4.4 Calage contre la carte de l'ARCEP (Cervières)

Référence : l'union des zones sans aucun réseau d'appel des quatre opérateurs (2G/3G voix, ARCEP 2026 T2), dans la zone
analysée par tracesblanches (partie française, 226 km²) [15]. Calcul : usage « appels 2G/3G » (pour comparer à la même
carte), 116 sites de l'ANFR du 03/12/2026, seuils de départ. Images : `img/13-calage-arcep.png`,
`img/13-calage-calcul.png`, `img/13-calage-accord.png`.

| | ARCEP | Calculé |
|---|---|---|
| Aucun réseau d'appel, tous opérateurs | 23,6 % (53,3 km²) | 17,5 % |
| Couvert, Orange | 37,7 % | 80,8 % |
| Couvert, SFR | 69,3 % | 80,0 % |
| Couvert, Bouygues Telecom | 69,4 % | 80,1 % |
| Couvert, Free | 54,3 % | 61,1 % |

| Accord sur « aucun réseau », tous opérateurs | Seuils de départ | « Faible » compté comme aucun | Seuil à −14,3 dB |
|---|---|---|---|
| Cases classées pareil (réseau ou pas) | **80,4 %** | 74,8 % | 78,0 % |
| Part des zones sans réseau de l'ARCEP retrouvée | 45,4 % | 58,8 % | 53,4 % |
| Part des zones sans réseau du calcul confirmée par l'ARCEP | 61,3 % | 47,3 % | 53,4 % |

- Le calcul est **optimiste**. Le seuil « Aucun » à −14,3 dB redonne la surface de l'ARCEP, mais **pas un meilleur
  accord point par point** (78 % au lieu de 80 %) : les écarts tiennent surtout à l'endroit (vallons, forêts, sites
  que le calcul voit trop bien), pas au niveau moyen.
- Par opérateur, le seuil qui redonnerait la surface couverte de l'ARCEP : Orange +9,2 dB, SFR −9,7 dB, Bouygues
  Telecom −9,7 dB, Free −13,4 dB. L'écart d'Orange vient de la 3G (sa 2G est presque éteinte) : la 3G du modèle est
  trop généreuse (PIRE, seuil, ou 3G déjà arrêtée sur des sites que l'ANFR liste encore).
- Compter la 4G dans les appels ne change presque rien (80,4 % d'accord) : la carte « voix » de l'ARCEP ne compte pas
  la voix sur 4G.
- La part de la zone en Bon, Moyen, Faible, Aucun (tous opérateurs, calcul) : 53,4 %, 17,3 %, 11,9 %, 17,5 %.
- **Limites de la mesure** : une seule zone, une seule carte (l'union, pas les niveaux par opérateur), l'ARCEP est
  elle-même un calcul déclaré par les opérateurs. Le calage complet est une tâche (P41.12.9).

### 4.5 Poids d'une zone (aperçu `img/10-enregistrer-zone-A.png`)

Cadre d'exemple : celui de la capture `enregistrer-zone-cartes-depliees-clair.jpg`, 0,96 × 1,05 km au centre de
Chamonix (6,8632–6,8756 E, 45,9234–45,9329 N, retrouvé à partir des comptes de tuiles de la capture : 576 pour
OpenStreetMap aux zooms 0 à 19, 30 pour IGN Pentes aux zooms 1 à 16).

| Poste | Calcul | Poids | Statut |
|---|---|---|---|
| Cartes (IGN Pentes, OpenStreetMap) | 562 tuiles à télécharger, 44 déjà stockées | 15,1 Mo | R (capture de l'application) |
| Altitudes du calcul (zoom 12 dans le cadre, 11 dans la marge de 30 km) | 1 + 36 tuiles Terrarium | **5,3 Mo**, effacés après le calcul | R (tailles réelles des 37 tuiles) |
| Niveaux calculés gardés | 41 × 40 cases × 9 couches, deflate après différence horizontale | **≈ 5 Ko** (4,4 Ko au pas de 2 dB, 5,9 Ko au pas de 1 dB) | R (niveaux du prototype sur le cadre) |
| Zones de quiétude | aucune dans le cadre (zones inventées, ailleurs) | ≈ 0 | S |
| Fichier des antennes de France | n'appartient à aucune zone : téléchargé une fois à l'ajout du calque (spec § 3.3, § 3.5) | 0 (2,5 Mo une seule fois) | R |
| **Total téléchargé** (total du panneau) | | **20,4 Mo** : 15,1 + 5,3 ; gardé : ≈ 15,1 Mo | |

- Correction du premier rapport : le cadre du Vercors comptait dans la zone « 364 sites (114 Ko) » du fichier des
  antennes, qui n'appartient à aucune zone (relevé par la session principale, § 10).
- La marge de 30 km fait presque tout le poids des altitudes : « Calculer ici » pour l'écran « Rando Hiver » (Q 7) :
  35 tuiles, **5,0 Mo** (R) ; une petite zone ou un écran demandent ≈ 5 Mo, une grande zone un peu plus.
- Mode Carte ARCEP, zone de 20 × 20 km : 9 à 16 tuiles au zoom 12 par couche, presque uniformes : de l'ordre de 0,5 à
  1 Mo pour les 9 couches (S ; à mesurer par le workflow). Ordre de grandeur réel : 46 Ko pour l'union « aucun réseau »
  de Cervières en 1 bit, z8 à z14 (R, § 2.2).

### 4.6 L'itinéraire de l'aperçu

L'itinéraire des aperçus `img/09-itineraire-*.png` n'est pas calculé par BRouter (absent du conteneur) : il est tracé à
la main sur la capture « Rando Hiver », du fond de la vallée (1236 m) à 2002 m, puis mesuré sur le relief Terrarium,
avec le temps de marche DIN 33466 (4 km/h, 300 m/h en montée, 500 m/h en descente) : 2,59 km, ↑ 759 m, 2 h 51 ; il
traverse la zone de tétras-lyre (inventée) sur 793 m et la réserve sur 234 m. Le détour, tracé de même autour de la
zone : 2,67 km, ↑ 797 m, ↓ 37 m, 3 h 04, encore 285 m dans la réserve. Il illustre le panneau ; le comportement réel
de BRouter avec `polygons` et un poids est à vérifier au codage (P41.13.4).

## 5. Ce qui n'a pas pu être vérifié

- **Serveurs officiels fermés** (§ 8) : réponses réelles de l'API de l'ANFR (dont le filtre géographique), fiche et
  documentation des cartes de l'ARCEP (version de la licence, trimestre 2026 T3), WFS de l'INPN, Géoplateforme (couche
  ARCEP éventuelle), API et pages de Biodiv'Sports (comptes du Vercors, poids réel, conditions d'usage, contact).
- **Préparation des cartes de l'ARCEP par la CI** : temps de téléchargement (≈ 1,3 Go pour la 4G, plus la voix) et de
  rasterisation sur un runner GitHub, taille des fichiers publiés en release. À mesurer à la première exécution
  (P41.12.7).
- **Calcul sur le téléphone** : temps en Rust, mémoire, batterie, sur l'émulateur puis sur un vrai téléphone.
- **Justesse du mode Calculé** au-delà de Cervières : autres massifs, 4G et 5G par opérateur, forêt.
- **Comportement de BRouter** avec des polygones pondérés (l'interface les accepte ; leur effet sur un vrai
  itinéraire n'est pas essayé, BRouter n'étant pas dans le conteneur).
- **Impression** : que `PrintLayers` dessine les calques de données par le même intercepteur (spec § 7).
- **Ce qui demande le téléphone de l'utilisateur** :
  - comparer le calque calculé et la carte de l'ARCEP aux barres de réseau du téléphone pendant une sortie, en notant
    quelques points (lieu, opérateur, barres, appel possible ou non) ;
  - le temps du calcul d'une zone et la batterie qu'il prend ;
  - l'opérateur lu sur la carte SIM (double SIM, opérateur virtuel) ;
  - l'utilité de « Réseau le plus proche » sur le terrain (repère et guidage) ;
  - l'alerte à l'entrée d'une zone active écran éteint, pendant l'enregistrement d'une trace (Q 12).

## 6. Découpage proposé en tâches

Un build par tâche. Les tâches qui changent l'écran codent l'aperçu validé, puis montrent la capture de l'émulateur à
côté (CLAUDE.md). Ordre conseillé : P41.12.1, puis P41.13.1 à P41.13.4 (petites données, utiles tout de suite), puis le
réseau mobile.

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| **P41.12.1** Socle des calques de données | Sources intégrées `toolmap-data:<jeu>`, `DataLayerInterceptor` (`https://donnees.toolmap.local/<jeu>/{z}/{x}/{y}?…`), `LayerConfig.dataParams`, groupe « Données ouvertes » de « Cartes disponibles » (Q 8), dossier `datasets/`, fiche du calque avec la date des données, pastille de légende (Q 9) | Tests JVM : aller-retour des réglages, 404 sans donnée, aucune tuile stockée ; `*RenderTest` de « Cartes disponibles » et de la fiche conformes aux aperçus 02 et 04 ; espace de travail et favoris gardent les réglages ; contrôle sur émulateur vert ; aucune erreur silencieuse (`Problems`) |
| **P41.12.2** Fichier France des antennes | Workflow `donnees-anfr.yml` (mensuel) : CSV de l'ANFR → fichier compact (un point par support et opérateur, sans « Projet approuvé »), release `donnees-anfr-<date>` jamais effacée par le ménage des releases ; côté application : téléchargement, `datasets/reseau.db`, mise à jour au-delà d'un mois ; facultatif : hauteurs d'antenne du jeu de plus de 5 W | Fichier ≤ 3 Mo en gzip, 125 000 à 140 000 points ; test d'analyse sur un extrait du CSV (`src/test/resources`) ; champ manquant ou format changé → `Problems.expected`, pas de plantage ; attribution « ANFR » et date dans la fiche |
| **P41.12.3** Brique d'horizon `RayHorizon` (avec P41.5) | `fr.toolmap.core.terrain.RayHorizon` : rayons, courbure k (paramètre), hauteurs d'observateur et de cible, secteur, sortie « angle manquant » et distance de l'obstacle (spec § 4.3) ; à faire avec la session `p41-relief` | Tests JVM : plateau plat, cône, mur (valeurs exactes) ; la vue de P41.5 et le réseau lisent la même brique ; parité au bit près avec Rust (`EngineParityTest`) |
| **P41.12.4** Modèle radio et tuiles de niveaux | Référence Kotlin du budget (Hata, J(v), diagramme, PIRE, seuils) avec tables calculées par Kotlin, moteur Rust (ADR-119), tuiles de niveaux au zoom 12 (pas de 1 ou 2 dB), 9 couches, travail en arrière-plan | Cas d'école (espace libre exact, J(v) de l'UIT, mur de 500 m → Aucun, Hata publié) ; parité au bit près ; sur Cervières, mêmes chiffres que le prototype à ± 1 point ; temps mesuré sur l'émulateur pour la zone d'essai, consigné ; repli Kotlin signalé si le moteur refuse |
| **P41.12.5** Dessin du réseau | Palette (Q 2), interpolation et seuils au dessin, antennes à partir du zoom 13 et leur fiche, menus « Opérateur » (Q 3) et « Usage », mode Calculé ou Carte ARCEP (Q 1, Q 14), impression | Rendus conformes aux aperçus 03, 04 et 06 ; changer de palette ne recalcule rien ; la page imprimée porte la ligne du calque ; contrôle sur émulateur |
| **P41.12.6** Téléchargement avec la zone | Ligne « Données » d'« Enregistrer une zone », étape « Calcul du réseau mobile » dans « Téléchargements », ligne « Données ouvertes » de « Stockage », « Mettre à jour », âge des données (3 et 6 mois), « Calculer ici » (Q 7) | Rendu conforme à l'aperçu 10 ; zone enregistrée puis mode avion : les deux calques s'affichent ; altitudes du calcul effacées après ; poids annoncé à ± 20 % du poids réel |
| **P41.12.7** Mode Carte ARCEP | Workflow `donnees-arcep.yml` (trimestriel) : GeoPackage → tuiles de classes au zoom 12, une couche par opérateur et usage plus « Tous les réseaux », release `donnees-arcep-<trimestre>` ; côté application : tuiles de la zone, légende de l'ARCEP, attribution | Comparaison d'un département avec les GeoPackage (surfaces par classe à ± 1 %) ; temps et poids du workflow consignés ; fiche « Carte ARCEP du <date> » ; rendu conforme à l'aperçu 04 (ARCEP) |
| **P41.12.8** Au point central | Ligne « Réseau ici » du menu du point central, « Réseau le plus proche » (Q 10) avec repère et guidage | Tests JVM de la recherche (case la plus proche, 5 km au plus, dénivelé) ; rendu conforme aux aperçus 05 ; « Pas calculé ici » sans donnée |
| **P41.12.9** Calage du mode Calculé | Une dizaine de zones de montagne et de moyenne montagne contre les cartes de l'ARCEP ; PIRE et seuils par technologie ; essai d'une perte de forêt et d'ITM ; mêmes constantes en Kotlin et en Rust | Objectif proposé : accord point par point ≥ 85 % sur l'ensemble (80 % au départ à Cervières), surfaces « aucun » à ± 5 points ; tableau consigné dans la spec ; puis relevés de l'utilisateur sur le terrain |
| **P41.12.10** Membre silencieux (Q 11) | Mention « Dernière position sans réseau (calcul) » dans la liste des membres du partage | Test JVM (position dans une case Aucun pour tous les réseaux) ; rendu conforme à l'aperçu 11 ; rien n'est envoyé aux autres membres |
| **P41.13.1** Client Biodiv'Sports | Requêtes par rectangle (`period=ignore`, `page_size=1000`, `fields`), mise à jour par `updated_after`, `datasets/quietude.db`, espèces et pratiques ; licence selon Q 15 (accord écrit avant toute release) | Analyse d'une réponse d'exemple (`src/test/resources`) ; géométrie invalide ou champ manquant → `Problems.expected` ; règles d'usage des serveurs respectées (`performance.md`) ; mention « Données Biodiv'Sports » et date |
| **P41.13.2** Dessin et fiches | Zones actives vertes, hors période (Q 4), réglementaires violettes, mois (Q 5), pratiques, fiche d'une zone (barre des douze mois, « En savoir plus », « Éviter ») | Tests JVM des périodes (décembre à juin, à cheval sur l'année) et du point dans un polygone (trous, multipolygones) ; rendus conformes aux aperçus 07 et 08 |
| **P41.13.3** Téléchargement avec la zone | Ligne « Zones de quiétude » de la ligne « Données », mise à jour (6 mois) | Zone enregistrée puis mode avion : zones et fiches présentes ; poids annoncé à ± 20 % |
| **P41.13.4** Itinéraire | Message du panneau (zones actives traversées, zones réglementaires), « Voir », « Éviter » par `polygons` de BRouter avec un poids (Q 6) | Test JVM de l'intersection itinéraire et zones ; sur l'émulateur avec BRouter (`tools/emulator/brouter-setup.sh`) : un itinéraire qui traverse une zone la contourne après « Éviter », et le dit s'il ne peut pas ; rendus conformes aux aperçus 09 |
| **P41.13.5** Alerte d'entrée (Q 12) | Option éteinte d'office : alerte à l'entrée d'une zone active pendant l'enregistrement ou le suivi, par le mécanisme des alertes (P22) | Test JVM de l'entrée (hystérésis, une alerte par zone) ; rendu conforme à l'aperçu 12 ; essai sur le téléphone, écran éteint (utilisateur) |

## 7. Décisions d'architecture proposées (sans numéro)

1. **Calques de données.** Un jeu de données ouvertes s'affiche par une source intégrée `toolmap-data:<jeu>` dont un
   intercepteur dessine les tuiles à partir des données stockées (`https://donnees.toolmap.local/…`), réglages dans
   l'adresse et dans `LayerConfig.dataParams` ; les tuiles dessinées ne sont jamais stockées, seules les données le
   sont (`datasets/`). Pourquoi : la pile, l'opacité, les conditions d'affichage, l'ordre, les favoris et l'impression
   marchent sans code nouveau, comme pour `?alt=` (ADR-068) et `?blend=` (ADR-111). Écarté : des couches GeoJSON de
   MapLibre (hors de la pile de calques, pas d'impression, données lourdes en mémoire).
2. **Données ouvertes lourdes préparées par la CI** (Q 13 A). Les jeux trop gros ou trop lents pour un téléphone
   (antennes de l'ANFR, cartes de l'ARCEP) sont transformés par des workflows planifiés et publiés en releases
   `donnees-<jeu>-<date>` du dépôt public, que le ménage des releases d'APK ne touche pas ; l'application les prend
   comme des tuiles. Pourquoi : pas de requête aux serveurs officiels par téléphone, un format fait pour le téléphone,
   des données datées. Conséquence : ToolMap redistribue ces données (Licence Ouverte : attribution et date).
   Biodiv'Sports reste appelé directement, sans copie (licence inconnue).
3. **Modèle radio : référence Kotlin, moteur Rust, brique d'horizon commune.** Le budget radio et le balayage du
   relief suivent ADR-119 : référence Kotlin, moteur Rust au bit près, et les fonctions mathématiques (cosinus, log10,
   J(v), diagramme) passées en tables calculées par Kotlin pour que les deux côtés donnent les mêmes octets. La brique
   `RayHorizon` est commune au réseau mobile et au calcul de vue de P41.5.
4. **Cartes de l'ARCEP en classes au zoom 12.** Le téléphone ne lit jamais un GeoPackage ni les tuiles du site Mon
   Réseau Mobile : la CI rasterise chaque trimestre les cartes en tuiles d'une classe par case (0 aucune à 3 très
   bonne), une couche par opérateur et usage.
5. **Couleurs réservées.** L'orange reste aux itinéraires et aux traces en cours d'édition : les zones de quiétude
   sont vertes (motif « À préserver »), les zones réglementaires violettes, le réseau en bleus avec les hachures rouges
   « Interdit » pour l'absence de réseau (selon Q 2).

## 8. Domaines réseau fermés à la session

- **Refus du proxy** (`403 Forbidden`, « no rule or network setting allows this host ») : www.data.gouv.fr,
  static.data.gouv.fr, data.anfr.fr, biodiv-sports.fr, data.arcep.fr, monreseaumobile.arcep.fr, data.geopf.fr,
  wmts.geo.admin.ch, opencellid.org, www.cartoradio.fr ; tunnel refusé (`CONNECT … 403`) : arcep.s3.rbx.io.cloud.ovh.net.
- **Tunnel refusé** (code 000) : data.gouv.fr, files.data.gouv.fr, www.anfr.fr, cartoradio.fr, www.arcep.fr,
  www.biodiv-sports.fr, www.opencellid.org, api.geo.admin.ch, www.geocat.ch, map.geo.admin.ch, www.camptocamp.org,
  api.camptocamp.org, geotrek.fr, www.visorando.com, www.skitourenguru.ch, en.wikipedia.org, fr.wikipedia.org,
  www.itu.int.
- **Fermés aussi**, essayés pour le fond des aperçus : tile.opentopomap.org, tile.openstreetmap.org (et les cartes
  IGN, par data.geopf.fr) ; d'où, d'abord, un fond de relief dessiné à partir des altitudes. Les aperçus refaits
  partent des captures réelles de la session principale (§ 10), qui portent les vraies cartes.
- **Non sondés** : api3.geo.admin.ch, api.ensg.eu, neogeo-arcep.ataraxie.fr.
- **Joignables** : github.com, raw.githubusercontent.com, s3.amazonaws.com (altitudes Terrarium), PyPI,
  fonts.googleapis.com, recherche web.

Une session de codage aura besoin de data.anfr.fr, data.arcep.fr (et son stockage S3) et biodiv-sports.fr : depuis la
CI (runners GitHub, accès libre) et depuis le téléphone ; dans une session cloud, seulement pour les essais.

## 9. Library

`INDEX.md` de https://github.com/JRRocks/Library consulté : aucune brique d'un autre projet pour la propagation radio,
le balayage du relief ou les zones protégées. L'index liste en candidats des pièces de ToolMap que la conception
reprend : `TerrariumTile` et `PngDecoder` (altitudes du calcul), `TileMath`, `TilePlanner` et `TileInterceptor` (tuiles
des calques de données, zones), `TrackStats` (temps de marche de l'itinéraire). La méthode
`docs/methodes/captures-compose-robolectric.md` correspond aux tests de rendu de ToolMap, qui avaient donné les
premiers écrans « Aujourd'hui » sans émulateur ; ils sont remplacés par les captures réelles (§ 10). Brique nouvelle
à proposer à la Library une fois codée : `RayHorizon` (horizon et visibilité sur un relief en tuiles).

## 10. Contrôle sur émulateur de la session principale, et corrections

La session principale a comparé les aperçus du commit `0010de6` à l'application (émulateur Android 16, 1080 × 2400,
APK de debug 0.4.293, thèmes clair et sombre) et relevé 12 défauts, avec 11 captures nouvelles (commit `e1f3ddf`).
Le dossier `docs/previews/p41-captures` est repris tel quel sur cette branche, dans sa version du commit `41cde6e` de
`conception/groupes-hierarchiques`. Tous les aperçus ont été refaits sur ces captures (§ 1, point 5) ; les images
« Aujourd'hui » sont les captures elles-mêmes.

| # | Défaut relevé | Correction |
|---|---|---|
| 1 | Itinéraire : la variante C annonçait « évitées d'office », contre la question 6 C ; après « Éviter », la réserve traversée n'était plus dite | C ne dit rien de la zone de tétras-lyre, ni en haut ni dans le panneau ; seule la réserve reste signalée, comme en A. Après « Éviter », l'encart dit toujours la réserve (290 m du détour). Spec § 5.4, Q 6 |
| 2 | Éditeur d'itinéraire inventé, onglet « Cartes » allumé, outil « Zone à éviter » oublié | Aperçus 09 sur le panneau réel (`itineraire-vide.jpg`), BRouter actif comme sur les captures de P30 (profil, « Étape », « Étapes (2) ») ; aucun onglet allumé. « Éviter » crée une « Zone à éviter » de l'outil existant (P30.4, ADR-091), au contour de la zone et sans poignée de taille ; « Retirer la zone » revient au tracé d'avant (spec § 5.4, Q 6 A) |
| 3 | Membre sans réseau dessiné hors de la vraie page de partage | Aperçus 11 sur la page « Partage de position » réelle (`partage-groupe-serveur-injoignable.jpg`) et ses mots (« En ligne », « Hors ligne · il y a 47 minutes », « Synchronisation perdue »). Ce que la ligne ajoute : « Hors ligne » et « Injoignable » disent que le membre ne répond pas, « Serveur injoignable » parle du réseau de ce téléphone ; « Dernière position sans réseau (calcul) » dit la raison probable, sans rien envoyer (spec § 4.8, Q 11) |
| 4 | Fiches de calque incomplètes (« Ordre », pastille à crayon, curseur, sous-titre coupé) ; trois versions de « Plus » ; fiche des zones de quiétude discordante ; alerte sans Réglages ▸ Alertes | Fiches 04 et 08 sur `fiche-ign-pentes.jpg`, avec toutes les lignes de la fiche réelle (état, « Opacité » et sa pastille, « Conditions d'affichage », « Couleurs », « Ordre », « Plus ») et le nom complet « Zones de quiétude de la faune ». Une ligne propre au calque (« Réseau affiché », « Zones affichées ») ouvre un panneau sur le modèle de « Conditions d'affichage » (04-reseau-affiche, 08-zones-affichees), chaque choix avec son libellé. « Plus » est le menu réel, inchangé (04-plus-donnees) : « Détails » dit les sources, leurs dates et leurs licences, « Forcer la mise à jour » reprend les données ; spec § 3.1 alignée. Vibration et son de l'alerte suivent Réglages ▸ Alertes (spec § 5.2, Q 12) |
| 5 | Bandeau d'alerte inventé | 12-alerte-entree reprend le bandeau réel (`alerte-bandeau.jpg`) : tonal, sous les boîtes, « Compris » |
| 6 | Fiche d'antenne hors du modèle du waypoint ; « 22 m » lu comme une distance | 06-fiche-antenne est la fiche réelle d'un waypoint (`fiche-waypoint.jpg`) : distance et cap, « Aller vers ce point », « Alerte de proximité », « Créer un waypoint » à la place de « Modifier » ; « hauteur 24 m » (celle du support) |
| 7 | État actuel faux : formats, icônes au lieu des vignettes, largeur de 360 dp, pas de thème sombre | Les rendus Robolectric (`01-actuel-*`) sont retirés : « Aujourd'hui » montre les captures réelles, en clair et en sombre |
| 8 | Habillage de la carte faux : barre d'état, boîte des coordonnées absente, échelle sur deux lignes, + − carrés, onglet allumé, relief de synthèse, « Aucune » plein dans la légende | Cartes composées sur les captures (`rando-hiver-z14-sans-snowbase.jpg`, `carte-position-eteinte.jpg` et `-sombre`) : leur habillage réel reste (pas de barre d'état, boîtes, échelle sur une ligne, + − ronds, aucun onglet allumé), le réseau passe dessous. Q 2 A se juge sur le SCAN 25 de l'IGN (glaciers, lacs, traces bleues) ; « aucun » est en hachures rouges dans la pastille comme sur la carte |
| 9 | Point central : formats inventés ; origine de « Réseau le plus proche » ambiguë | 05 sur le menu réel (`menu-point-central.jpg`) : « 45.97860, 6.95670 » et « DD ▾ », « 1854 m · relief », icônes réelles. La recherche part du point central, pas de la position (spec § 4.8, Q 10) : la ligne du menu dit « Free moyen à 137 m, cap 42° NE, +113 m » ; l'aperçu à part `05-reseau-le-plus-proche` est retiré |
| 10 | « Enregistrer une zone » : poids et ligne réécrits, curseur plein, ni extérieur voilé ni poignées réelles, fichier des antennes compté dans la zone | 10-enregistrer-zone-A sur la capture réelle (`enregistrer-zone-cartes-depliees-clair.jpg`, et sombre) : curseur à points, extérieur voilé, poignées, puce « © OSM · IGN » ; « Cartes » replié, « Données » déplié, une ligne par calque écrite comme celle d'une carte ; total « 20,4 Mo », « 599 tuiles à télécharger · 44 déjà stockées ». Le fichier des antennes n'est plus compté (§ 4.5, spec § 6) |
| 11 | Cartes disponibles : pas de barre d'état, icône au lieu de la vignette, pastille « nouveau », « 4 calques » contre trois interrupteurs allumés | 02 sur les captures (`cartes-disponibles-calques.jpg` et `-sombre`) : barres et vignettes réelles, plus de pastille « nouveau » ; A garde les quatre calques allumés (« 4 calques ») ; B part de la page sombre (« 1 calque », IGN Pentes) |
| 12 | Petits écarts : « orange » dans la légende de 08-fiche-zone ; −14,3 dB contre −14 dB ; pastille de légende sur « © OSM · IGN » ; titres de groupe gris en sombre | Légende de 08-fiche-zone en vert ; −14,3 dB dans la légende, la spec § 9 et ce rapport ; pastille sous les boîtes, jamais en bas à gauche (spec § 4.7) ; aperçus sombres faits sur les captures sombres (titres sarcelle) ; le bouton Jour / Nuit, qui ne changeait que le HTML, est retiré |

- Ce que le contrôle n'a pas pu voir reste à vérifier au codage : l'éditeur avec BRouter installé (les aperçus 09 en
  reprennent le panneau d'après les captures de P30), les lignes des autres membres (un seul appareil), l'opérateur
  de la carte SIM, le GPS réel, le son et la vibration.
- Contre-essai : à refaire par la session principale sur le commit qui porte ce paragraphe.

## 11. Après les réponses

Une fois les réponses de l'utilisateur transmises : la spec suit les choix (les variantes écartées en sortent), les
aperçus retenus deviennent la référence des tâches, et le Master reporte les tâches du § 6 dans le plan et les
décisions du § 7 dans `docs/DECISIONS.md`. Le message du § 2.4 part avant P41.13.1 si la question 15 est tranchée en A.

Conception prête, en attente des choix
