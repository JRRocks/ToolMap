# P41.12 et P41.13 — Réseau mobile et zones de quiétude de la faune : rapport de conception

Session cloud `p41-couches`, 2026-12-08 (corrections des contre-essais le 2026-12-09, § 12 à § 14 ; reprise sur les
réponses de l'utilisateur le même jour, § 15 ; contre-essai de cette reprise et fusion de la branche de conception,
§ 16 ; contre-essais de ces corrections, § 17 à § 19 ; reprise sur ses réponses de la 4e page de choix, le 2026-12-12,
§ 20). Consigne : `docs/BRIEF-p41-couches.md` de la branche `conception/groupes-hierarchiques` (commit `c28eaa1`,
version 0.4.293), § 3.6 de `docs/plan-propositions-2026-12.md` (propositions N15 et N16). Branche de travail :
`claude/zealous-johnson-lidpin`. Le marqueur `.conception-privee` est resté à la racine ; ni le code de l'application,
ni `version.properties`, ni le journal, le plan ou les décisions n'ont été touchés par cette session (la fusion du
§ 16 y apporte ceux de la branche de conception, tels quels).

| Livré | Contenu |
|---|---|
| `docs/specs/calques-donnees.md` | La spec, alignée sur les réponses de l'utilisateur (§ 15 et § 20) et sur les contre-essais de la reprise (§ 16 à § 18) : calque de données (nouveau genre de calque ; un seul groupe « Données ouvertes » au catalogue ; aucun ordre imposé dans la pile), pastille « Légende » commune et favori fourni « Couverture » (écrans nouveaux, validés), réseau mobile (un calque ; modes Auto, Calculé et Carte ARCEP), zones de quiétude et crédit de Biodiv'Sports, téléchargement avec la zone, impression, vérifications, calage |
| `docs/previews/p41-couches/index.html` | Les aperçus, refaits sur les captures réelles (§ 10), corrigés (§ 12 à § 14), repris sur les réponses de l'utilisateur (§ 15) et sur les contre-essais de la reprise (§ 16 à § 19), puis sur ses réponses de la 4e page de choix (§ 20) : 17 bandes, chacune « Aujourd'hui » (captures, clair et sombre) puis « Proposé » : le choix retenu ; les trois écrans nouveaux (bandes 2, 3 et 6), validés ; l'ordre de départ du favori « Couverture » et un ordre changé par l'utilisateur (bande 2) ; les questions concernées dans le titre de chaque bande ; sous chaque image, ses crédits (§ 2.8) |
| `docs/previews/p41-couches/img/` | 39 PNG, un par écran proposé, 800 px de large (400 px CSS à l'échelle 2), légende et crédits compris, 14,8 Mo en tout (256 couleurs ; les couleurs unies de l'interface, celles des légendes, fonds et bords des pastilles compris, et celles des petites marques gardées exactement, le reste comparé au rendu comme l'œil le voit : § 12, D2, § 13, point 1, et § 14, points 1 et 5) |
| `docs/previews/p41-couches/assets/` | 21 fichiers, 7,7 Mo : captures composées (réseau calculé posé sous les boîtes, les boutons et les panneaux de l'application, en mode « Produit » ; carte du favori « Couverture »), l'ombre du soleil à 13:00 et à 13:55 et le risque d'avalanche seul, pour un ordre changé par l'utilisateur (PNG transparents), vignettes des calques (réseau, risque d'avalanche, ombre), deux morceaux d'interface découpés à la main (aucun script ne les produit, § 16), capture de P30, images du calage ; aucun ne montre le SCAN 25 (§ 15.2) |
| `docs/previews/p41-couches/questions.md` | Les réponses de l'utilisateur, citées mot pour mot (apostrophes comprises), les plus récentes d'abord : aux questions 17 à 21 et aux trois écrans nouveaux (2026-12-12), puis aux questions 1 à 16 (2026-12-09) ; sous chacune, ce qui en a été fait, les images à voir et les variantes non retenues. Plus aucune question n'est ouverte |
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
   sur les vues des captures (Argentière et Le Tour, Chamonix, l'Aiguille du Midi) : temps, poids, grille (§ 4).
4. **Calage contre la carte de l'ARCEP** à Cervières (Hautes-Alpes), seule carte réelle de l'ARCEP disponible ici
   (§ 4.4).
5. **Aperçus**, refaits le même jour après le contrôle sur émulateur de la session principale (§ 10), puis corrigés
   après son contre-essai (§ 12) : chaque écran part d'une **capture réelle** de l'application
   (`docs/previews/p41-captures`, émulateur 1080 × 2400 à 420 dpi, version 0.4.293). « Aujourd'hui » montre la capture
   telle quelle, en clair et en sombre ; « Proposé » la retouche : ce qui change est dessiné en HTML dans les pixels
   de la capture (Roboto aux tailles de Material 3, icônes Material Symbols, couleurs prélevées sur les captures), le
   reste est la capture, entière ou découpée. Le réseau est **calculé pour de vrai** sur les vues des captures,
   géoréférencées par leurs boîtes de coordonnées et d'échelle : « Rando Hiver » au zoom 14 au-dessus d'Argentière et
   OpenStreetMap à Chamonix (antennes de l'ANFR, relief Terrarium, carte SIM Free), dessiné sous les boîtes, les
   boutons et les panneaux, en mode de fusion « Produit » (la carte multipliée par la couleur de la classe). Les zones
   de quiétude, l'itinéraire et les membres du groupe sont **inventés**. PNG faits avec Playwright, un par écran,
   chacun avec la ligne de crédits de ce qu'il montre (§ 2.8). Repris le 2026-12-09 sur les réponses de l'utilisateur
   (§ 15) : plus aucune image au SCAN 25 ; fonds OpenStreetMap (Chamonix, L'Alpe d'Huez) et « Rando Hiver » sur
   OpenStreetMap (Le Tour) ; l'ombre du soleil et le risque d'avalanche du favori « Couverture » sont calculés sur le
   même relief, aux règles des specs des sessions relief et pente. Puis, après le contre-essai de cette reprise
   (§ 16) : l'ordre des calques et le groupe du catalogue posés en questions (20 et 21, une image par variante), les
   trois écrans nouveaux présentés « à valider » à côté de leur état d'aujourd'hui. Puis, après le contre-essai de ces
   corrections (§ 17) : « Cartes disponibles » redessiné sur les mesures de l'application, la ligne « Calculée sur le
   téléphone » du risque et de l'ombre, des étiquettes qui ne coupent plus le nom des images. Puis (§ 18) : les
   vignettes sur le gris que l'application pose sous chacune, et celles de la pile du favori à sa géométrie. Puis
   (§ 19) : la variante B de la question 21 dite comme l'image de la pente la montre maintenant. Enfin, le 2026-12-12
   (§ 20), sur les réponses de la 4e page de choix : les choix 17 a, 18 a, 19 a et 21 a, les trois écrans nouveaux
   validés, l'ordre des calques laissé à l'utilisateur (réponse 20 ; l'image 19-ordre-B devient 19-ordre-change) et
   les deux variantes non retenues retirées.
6. **Spec** `docs/specs/calques-donnees.md`, **questions** `questions.md`.
7. **Prototypes** rangés sous `tools/p41-couches/` (`README.md`) : relancés de zéro le 2026-12-09, pour la reprise
   puis pour chacun de ses trois contre-essais, et le 2026-12-12, pour la reprise sur la 4e page de choix (grilles des
   quatre vues, itinéraire, captures composées, page, rendu, réduction), ils redonnent `index.html`, les 16 fichiers
   d'`assets/` qu'écrivent les scripts et les PNG de `img/` (41, puis 39) à l'octet près ; seul le temps de calcul
   noté dans les grilles change (§ 16 à § 18 et § 20). Les trois images du calage ne se refont qu'avec `P41_CALIB`
   (§ 4.4) ; les deux morceaux d'interface, `ui-fiche-calque.png` et `ui-conditions.png`, ont été découpés à la main :
   aucun script ne les produit.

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

**Non envoyé** : l'utilisateur a tranché la question 15 en b, « publier en citant la source » (§ 15) ; la spec dit le
crédit exact et où il s'affiche (§ 5.5). Le message reste ici pour mémoire.

À envoyer par la page de contact de Biodiv'Sports ou de la LPO Auvergne-Rhône-Alpes (adresse non vérifiée : le site
était fermé à la session), par l'utilisateur, s'il tranche la question 15 en A. À compléter : signature et adresse de
réponse. Revu après le contre-essai (§ 12) : il dit ce que la conception fait.

> Objet : utilisation des zones sensibles de Biodiv'Sports dans une application de randonnée hors ligne
>
> Bonjour,
>
> Je développe ToolMap, une application Android gratuite de cartographie et de randonnée hors ligne, dont le code est
> public (github.com/JRRocks/ToolMap). Je voudrais y afficher les zones sensibles de Biodiv'Sports, pour que les
> randonneurs les voient en préparant une sortie et sur le terrain, même sans réseau.
>
> Ce que l'application ferait :
> - elle interrogerait votre API (`/api/v2/sensitivearea/`, par rectangle, `period=ignore`) pour les zones hors ligne
>   que l'utilisateur enregistre et, quand le calque est affiché en ligne, pour l'écran consulté : au plus une requête
>   par case d'environ 28 km de côté et par jour, la mise à jour passant par `updated_after` ;
> - elle garderait les zones sur le téléphone avec les cartes hors ligne de l'utilisateur (sept jours seulement pour
>   celles vues en ligne hors d'une zone enregistrée), sans les republier ailleurs ;
> - elle montrerait les zones actives selon le mois, la fiche de chaque zone avec ses recommandations et un lien
>   « Page de la zone » vers votre page, et préviendrait quand un itinéraire en traverse une, avec la possibilité de
>   la contourner ;
> - elle citerait « Biodiv'Sports » dans les crédits de la carte, « Données Biodiv'Sports » et la date des données
>   dans la fiche du calque et dans celle de chaque zone (avec la structure qui l'a saisie), et sur la page imprimée.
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
| Cartes ARCEP | Tuiles de classes au zoom 12 préparées chaque trimestre par la CI, prises avec la zone | Licence Ouverte, « Arcep, Mon Réseau Mobile » et le trimestre | Source 1,3 Go pour la 4G ; ≈ 40 Ko par tuile de 6,8 km avec ses 10 couches (R sur les classes du calcul, borne haute), 0,4 à 0,6 Mo pour une zone de 20 × 20 km (§ 4.5) | Trimestriel |
| Biodiv'Sports | API, par rectangle, depuis l'application | **Aucune trouvée** (Q 15) | Quelques dizaines de Ko par massif (S) | Continu |
| Altitudes du calcul | Tuiles Terrarium, la source d'altitudes que ToolMap utilise déjà | Sources ouvertes réunies par Mapzen ; « Mapzen, AWS Open Data Terrain Tiles » et les sources (§ 2.8) | 128 à 147 Ko par tuile (R) ; ≈ 5 Mo pour une petite zone ou un écran (la marge de 30 km domine), effacés après le calcul (§ 4.5) | — |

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
- [33] https://cartes.gouv.fr/aide/fr/partenaires/ign/generalites-ign/actualites/2026-10-mises-a-jour/ (lu par sa source : https://github.com/IGNF/cartes.gouv.fr-documentation, `content/fr/partenaires/ign/generalites-ign/actualites/2026-10-mises-a-jour.md`) ; https://cartes.gouv.fr/aide/fr/partenaires/ign/representations-cartographiques-souveraines/creation-cles-donnees-scan/introduction/
- [34] https://cartes.gouv.fr/aide/fr/partenaires/ign/generalites-ign/actualites/2026-07-plan-ign-hd-et-sentiers/
- [35] https://data.geopf.fr/annexes/ressources/documentation/conditions-de-licence.pdf (fermé ; extraits de recherche) ; https://www.ffrandonnee.fr/informations-calcul-droit-reproduction-ign-annee-2022 ; https://www.ign.fr/publications-de-l-ign/institut/Conferences-ligne/210211_Offre_Carto_Numerique/faq_plan_ign_vecteur_tuile.pdf
- [36] https://github.com/IGNF/cartes.gouv.fr-entree-carto, `public/data/entreeCarto.json` (carte des pentes : producteur, accès sans clé) ; https://www.data.gouv.fr/pages/legal/licences/etalab-2.0
- [37] https://www.openstreetmap.org/copyright ; https://blog.openstreetmap.org/2020/06/25/new-licence-for-the-standard-style-tiles-from-openstreetmap-org/ ; https://osmfoundation.org/wiki/Licence/Attribution_Guidelines ; https://operations.osmfoundation.org/policies/tiles/
- [38] https://github.com/yvecai/opensnowmap.org (`www.opensnowmap.org/iframes/about.eng.html`, `iframes/data.html`) ; https://github.com/yvecai/mapnik-opensnowmap.org (`pistes-carto/licence.txt`)
- [39] https://www.ign.fr/files/default/2020-07/2019-12_cp_yeti-skitourenguru.pdf ; https://cartes.gouv.fr/rechercher-une-donnee/dataset/PETZL_TRACES-RANDO-HIVERNALE (fermé) ; https://cartes.gouv.fr/aide/fr/partenaires/ign/generalites-ign/actualites/2026-10-scan25/
- [40] https://github.com/tilezen/joerd/blob/master/docs/attribution.md ; https://registry.opendata.aws/terrain-tiles/
- [41] https://github.com/ARCEP-dev/Mon-Reseau-Mobile-v2 (README, « Licences ») ; https://www.data.gouv.fr/datasets/mon-reseau-mobile (fermé)
- [42] IGN, « Conditions de licences » du 21 juillet 2021, modifiées le 26 mars 2026 :
  https://data.geopf.fr/annexes/ressources/documentation/conditions-de-licence.pdf (lu par la session principale le
  2026-12-09 ; fermé à cette session, § 8)
- [43] Décision de l'IGN n° 2021-295 du 30 juin 2021 (article 1 : données placées sous Licence Ouverte) et le barème
  qui lui est annexé (lus par la session principale le 2026-12-09) ; note de la FFRandonnée en [35]
- [44] FAQ de l'IGN, « Domaine juridique » : https://www.ign.fr/institut/faq (lue par la session principale le
  2026-12-09)
- [45] OpenSnowMap, page « Tile use » du site www.opensnowmap.org (lue par la session principale le 2026-12-09) ;
  licence du style des pistes : `pistes-carto/licence.txt` du dépôt mapnik-opensnowmap.org [38]
- [46] Catalogue de la Géoplateforme, fiche « PETZL Traces de randonnée hivernale » : https://data.geopf.fr/csw,
  identifiant `PETZL_TRACES-RANDO-HIVERNALE` (lue par la session principale le 2026-12-09) ; service de l'ENSG lu par
  ToolMap : `core/src/main/resources/builtin-sources.aqx`, l. 133 à 144

### 2.8 Fonds et données des images : origine, licence, dépôt public

Relevé du 2026-12-08, repris le 2026-12-09 avec les textes officiels que la session principale a lus pour son
contre-essai [42] à [46] (statut **L**, lu par elle ; les pages de l'IGN, de la Géoplateforme et de cartes.gouv.fr
restent fermées à cette session, § 8), puis après la réponse 16 : plus aucune image au SCAN 25 (§ 15.2), colonne
« Images » à jour. Sous chaque image d'`index.html`, une ligne dit les crédits de ce qu'elle montre ; la carte de 07-A
montre en plus les crédits de l'application (spec § 3.1), celle du favori « Couverture » aussi (aperçus 14, et
19-ordre-change, où ils suivent l'ordre que l'utilisateur a changé). Les dates de mise à jour des fiches de la
Géoplateforme n'ont pas pu être lues : le crédit des données sous Licence Ouverte, qui demande une date, porte celle
où leurs tuiles ont été affichées, « tuiles affichées le 08/12/2026 » (le 09/12/2026 pour la capture de « Rando
Hiver » sur OpenStreetMap, `osm-z14-ign-pentes-30.jpg`).

| Fond ou donnée | Producteur | Licence | Dans un dépôt public | Crédit sous l'image | Images |
|---|---|---|---|---|---|
| **SCAN 25 Touristique** (« Cartes IGN », fond de « Rando Hiver », flux `GEOGRAPHICALGRIDSYSTEMS.MAPS.SCAN25TOUR`) | IGN, avec des données de partenaires (FFRandonnée, Club vosgien, collectivités ; traces hivernales de la Fondation Petzl depuis l'édition 2026-09, publiée en octobre) [33][34] | **Pas libre** : « pas libre de droit » [33]. Le montrer en image demande la **Licence de Reproduction Graphique** des « Conditions de licences » de l'IGN (21 juillet 2021, modifiées le 26 mars 2026), souscrite auprès de l'IGN, avec « © IGN – année d'édition » et « Copie et reproduction interdite » [42]. Le barème annexé à la décision IGN n° 2021-295 du 30 juin 2021 dit « Les impressions inférieures à 100 000 dm2 sont gratuites » : gratuit ne dispense pas de demander la licence, comme le dit aussi la note de la FFRandonnée [43][35]. La FAQ de l'IGN (« Domaine juridique ») tolère sans licence des images d'au plus 1000 × 1000 pixels, sans coordonnées de géoréférencement, avec « © IGN » et l'année, pour un usage documentaire sans but lucratif ; elle est écrite pour cartes.gouv.fr, pas pour une application [44] (L) | **Non sans la licence de l'IGN** : ces images dépassent la tolérance de la FAQ (captures de 1080 × 2400 pixels ; dans les PNG, la carte fait environ 720 × 1445 pixels ; la boîte du haut donne les coordonnées). Question 16 | — (plus montré) | **Aucune** depuis le 2026-12-09 (réponse 16 a, « retirer, refaire sur cartes libres ») : des 18 PNG qui le montraient, 9 refaits sur OpenStreetMap et 9 retirés ; les 5 JPEG d'`assets/` retirés ; les captures qui le montraient retirées de `p41-captures` par la session principale (§ 15.2) |
| **IGN Pentes** (« Carte des pentes », `GEOGRAPHICALGRIDSYSTEMS.SLOPES.MOUNTAIN`) | IGN, d'après le RGE ALTI au pas de 5 m ; servie sans clé par data.geopf.fr/wmts [36] | **Licence Ouverte Etalab 2.0** : les données de l'IGN y sont placées par la décision n° 2021-295, article 1 [43] ; la licence demande la source et la date de la dernière mise à jour [17] (L ; date de la couche non lue) | Oui, avec le crédit et une date | « IGN Pentes © IGN (Licence Ouverte 2.0) », avec « tuiles affichées le 08/12/2026 » (le 09/12/2026 pour 03-reseau-carte-A-montagne) | 7 PNG : 03-reseau-carte-A-montagne (à 30 %), 04-plus-donnees, 10-A et sombre, vignettes des trois 02 |
| **OpenStreetMap** (tuiles standard) | Contributeurs d'OpenStreetMap ; tuiles de la fondation OSM, style OpenStreetMap Carto [37] | Données **ODbL** ; tuiles : « œuvre produite » sous ODbL depuis le 1er juillet 2020 [37] (L) | Oui, avec « © OpenStreetMap », la mention de l'ODbL et un lien vers openstreetmap.org/copyright [37] | « OpenStreetMap © contributeurs OpenStreetMap, données sous ODbL (openstreetmap.org/copyright) » | 32 PNG : toutes, sauf les trois 02 (vignettes seules), 11 (liste des membres) et les trois 13 (calage) ; sous « Rando Hiver » dans 03-reseau-carte-A-montagne |
| **Pistes Layer** d'OpenSnowMap (calque de « Rando Hiver ») | Yves Cainaud et contributeurs, d'après OpenStreetMap [38] | Données ODbL, tuiles « CC-BY-SA ». La page « Tile use » permet les tuiles des pistes seules sur un site, avec « a valid referer », sans téléchargement en masse, et le crédit « Data (c) www.openstreetmap.org & contributors ODBL and www.opensnowmap.org CC-BY-SA » [45]. Le style des pistes est sous CC BY-NC-SA 4.0 (`licence.txt` du dépôt mapnik-opensnowmap.org) [38] (L) | Oui, avec ce crédit ; sans usage commercial si la licence du style vaut pour les tuiles (à demander à OpenSnowMap) | « Pistes Layer : données © contributeurs OpenStreetMap (ODbL, openstreetmap.org/copyright) et www.opensnowmap.org (CC BY-SA) » | 4 PNG : 03-reseau-carte-A-montagne, vignettes des trois 02 |
| **SnowBase Map** d'OpenSnowMap (`base_snow_map`) | Idem [38] | Contenu « CC-BY-SA » ; la carte de base n'est pas partagée : « too demanding in server ressources to be shared easily » [45][38] (L) | Oui pour le droit d'auteur, avec le crédit ; voir la remarque sous le tableau pour l'usage qu'en fait ToolMap | « SnowBase Map © www.opensnowmap.org (CC BY-SA) » | 3 PNG : 03-reseau-carte-A-montagne, vignettes de 02-A et de 02-cartes-disponibles-un-groupe |
| **Traces de ski de randonnée** (`Traces_ski_yeti_api`, WMS de l'outil Yéti de l'ENSG) | **Fondation Petzl** (traces, avec Skitourenguru), servies par l'outil Yéti de l'ENSG ; la Géoplateforme publie le même jeu, « PETZL Traces de randonnée hivernale » [39][46] | **Licence Ouverte / Open License**, producteur Fondation Petzl, d'après la fiche du catalogue de la Géoplateforme (identifiant PETZL_TRACES-RANDO-HIVERNALE) ; le service de l'ENSG que lit ToolMap ne déclare rien [46] (L) | Oui, avec la Fondation Petzl, la licence et une date | « traces de ski de randonnée © Fondation Petzl (Licence Ouverte), outil Yéti de l'ENSG », avec « tuiles affichées le 08/12/2026 » ; dans les vignettes de 02 : « Traces_ski_yeti_api (traces © Fondation Petzl, Licence Ouverte, outil Yéti de l'ENSG) » | 3 PNG : 03-reseau-carte-A-montagne, vignettes de 02-A et -A-sombre |
| **Relief Terrarium** (AWS Terrain Tiles) | Mapzen (Joerd), hébergé par AWS Open Data ; en France : EU-DEM (Copernicus), SRTM, GMTED, ETOPO1 [40] | Pas de licence unique : domaine public (SRTM, GMTED, ETOPO1), EU-DEM avec attribution, etc. [40] (L) | Oui, avec l'attribution ; celle de l'application, « Mapzen, AWS Open Data Terrain Tiles » (`ThirdParty.kt`), la liste complète des sources est dans [40] | « relief Mapzen, AWS Open Data Terrain Tiles » | 28 PNG : réseau calculé (03, 04-fiche-reseau-A, 04-reseau-affiche, 04-reseau-operateur, 05-point-central-ligne et -options, 06, 09, 14, 15, 16, 18, 19), avec le risque d'avalanche et l'ombre du soleil dans 04-fiche-reseau-A, 14, 15, 16, 18 et 19 ; vignette du réseau (les trois 02, 04-fiche-reseau-calculer-ici, 04-plus-donnees), avec celles du risque et de l'ombre dans 02-cartes-disponibles-un-groupe ; 13 |
| **Antennes de l'ANFR** (fichier du 03/12/2026) | ANFR [12] | Licence Ouverte 2.0 [12] (L) | Oui, avec « ANFR » et la date | « antennes de l'ANFR (fichier du 03/12/2026) » | 27 PNG : les mêmes, sauf 13-calage-arcep |
| **Cartes de l'ARCEP** « Mon Réseau Mobile » (2026 T2) | Opérateurs, cartes publiées et contrôlées par l'Arcep ; polygones de Cervières extraits par le projet tracesblanches [15] | Licence Ouverte (fiche data.gouv non lue) ; les logos de l'Arcep ne se réutilisent pas sans accord [41][17] (L) | Oui, avec « Arcep, Mon Réseau Mobile » et la date, sans logo | « Couverture : ARCEP, Mon Réseau Mobile (situation au 30/06/2026), polygones extraits par le projet tracesblanches » | 2 PNG : 13-calage-arcep et accord |
| **Risque d'avalanche** (calque de la session p41-pente-zone) | Pentes et orientations calculées par ce prototype sur le relief Terrarium (`terrain_layers.py`), aux règles et couleurs de `slope-zone-maps.md` § 5.6 ; bulletin d'exemple de ses aperçus (Mont-Blanc, 8 déc. à 16:00) | Calcul de l'aperçu ; le bulletin est un exemple (la source réelle, Météo-France, est l'affaire de la spec de la pente) | Oui | « risque d'avalanche : bulletin d'exemple des aperçus de p41-pente-zone (…), pentes et orientations du relief Mapzen, AWS Open Data Terrain Tiles » | 11 PNG : 04-fiche-reseau-A, les trois 14, les deux 15, les deux 16, 18-bandeau-A, 19-ordre-change, vignette de 02-cartes-disponibles-un-groupe |
| **Ombre du soleil** (nom pris à la note 9 de l'utilisateur, proposé ici et accordé par la session p41-relief le 2026-12-12, § 20 : c'est le « calque du soleil » de l'outil « Soleil et vue » de sa spec, entrées de la légende « Ombre du relief » et « Soleil de face ») | Calculée par ce prototype sur le relief Terrarium (`terrain_layers.py`) pour Chamonix le 9 décembre 2026 à 13:00 (13:55 dans 16-ombre-A), aux règles et couleurs de `relief-soleil-vue.md` § 6 et § 13 | Calcul de l'aperçu | Oui | « ombre du soleil du 9 décembre 2026 à 13:00, calculée sur le relief Mapzen, AWS Open Data Terrain Tiles, couleurs de p41-relief » | 11 PNG : les mêmes (16-ombre-A-nuit : « rien après le coucher ») |
| Zones de quiétude, fiches de zone, itinéraire, trace, membres du groupe | Inventés pour l'aperçu | — | Oui | « Zones de quiétude inventées pour l'aperçu », etc. | 02 (vignettes), 04-fiche-reseau-A, 07, 08, 09, 11, 14, 15, 16, 18, 19 |

- **Le SCAN 25 : réglé par la réponse 16 a** (« retirer, refaire sur cartes libres »). Aucun PNG d'`img/`, aucun fond
  d'`assets/` et aucune capture que la page montre n'a plus le SCAN 25 ni une autre carte de la clé `ign_scan_ws` ; ce
  qui est refait et ce qui est retiré, image par image : § 15.2. Les aperçus plus anciens du dépôt (P14, P17, P20,
  P24, P26, P28, P39, pages « design ») sont traités par la session principale (`docs/previews/IMAGES-RETIREES.md` de
  la branche de conception). Les traces de la Fondation Petzl, sous Licence Ouverte, restent avec leur crédit
  (03-reseau-carte-A-montagne, vignettes de 02).
- **Pour les captures de `p41-captures`** : la capture de « Rando Hiver » sur OpenStreetMap prend les crédits
  d'OpenStreetMap, d'IGN Pentes, de Pistes Layer, des traces de la Fondation Petzl, et de SnowBase Map quand elle est
  allumée ; une capture sur OpenStreetMap, celui d'OpenStreetMap, plus celui d'IGN Pentes quand le calque est allumé
  (puce « © OSM · IGN »).
- **À signaler, hors de cette conception** (rien n'est changé ici : c'est à la session principale de le porter à
  l'utilisateur) : SnowBase Map est une carte intégrée de ToolMap, enregistrable avec les zones, alors que la page
  « Tile use » d'OpenSnowMap ne partage pas la carte de base [45] ; l'écart connu d'OpenStreetMap (préchargement
  interdit par sa politique, gardé par décision de l'utilisateur du 2026-10-16, `docs/specs/performance.md` § 4) est
  du même genre. Les crédits de l'application sont à revoir avec ce relevé : la page « Cartes disponibles » dit
  « © OpenStreetMap contributors (CC-BY-SA) · opensnowmap.org » pour le groupe « Cartes OpenStreetMap »
  (`cartes-disponibles-calques.jpg`), alors que les données d'OpenStreetMap sont sous ODbL ; la source des traces dit
  « PETZL » (`core/src/main/resources/builtin-sources.aqx`, l. 136), sans la licence ni la date.
  Réponse de l'utilisateur (licences des cartes, point 3) : « OpenSnowMap : pas de choix — ne change rien » : SnowBase
  Map et Pistes Layer restent, dans l'application comme dans les images (§ 15.5).

## 3. Ce que la conception retient

- **Un seul genre nouveau, le calque de données** (spec § 3) : des tuiles dessinées par ToolMap à partir de données
  stockées, dans la pile « Cartes et calques » comme les autres calques, réglages dans l'adresse des tuiles (comme
  `?alt=` et `?blend=`), rien de stocké en tuiles. Les deux propositions en profitent, et un autre jeu ouvert pourra
  s'y ajouter sans nouveau mécanisme.
- **Réseau mobile, deux modes** comme l'a demandé l'utilisateur : « Calculé » (antennes de l'ANFR, relief, partout
  hors ligne une fois le fichier France pris) et « Carte ARCEP » (les cartes publiées, en tuiles de classes). Un seul
  calque avec un choix de mode (choix 1 a), **Auto** d'office : la carte de l'ARCEP là où elle est enregistrée, le
  calcul ailleurs (choix 14 a), tant que le calcul n'est pas calé.
- **Zones de quiétude** : vertes (l'orange est la couleur des itinéraires), selon le mois, réglementaires en violet,
  avertissement et « Éviter » quand un itinéraire en traverse une active (Q 6).
- **Tout se télécharge avec la zone hors ligne** (spec § 6) et **chaque calque dit la date de ses données** (fiche,
  téléchargement, impression).
- **Une seule pastille « Légende »** sous les boîtes pour tous les calques de données (note de l'utilisateur à la
  question 9) : un appui ouvre une section par calque dessiné, dans l'ordre de la pile (spec § 3.6).
- **Un troisième favori fourni, « Couverture »** (note à la question 8) : OpenStreetMap, le réseau mobile, le risque
  d'avalanche, les zones de quiétude et l'ombre du soleil, avec leurs réglages (spec § 3.7).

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
| Niveaux calculés gardés | 37 × 41 cases au zoom 12 × 10 couches, 1 octet par case, deflate après différence horizontale | **≈ 3 Ko** (2,9 Ko au pas de 2 dB, 4,0 Ko au pas de 1 dB) | R (niveaux du prototype sur les cases du cadre) |
| Zones de quiétude | aucune dans le cadre (zones inventées, ailleurs) | ≈ 0 | S |
| Fichier des antennes de France | n'appartient à aucune zone : téléchargé une fois à l'ajout du calque (spec § 3.3, § 3.5) | 0 (2,5 Mo une seule fois) | R |
| **Total téléchargé** (total du panneau) | | **20,4 Mo** : 15,1 + 5,3 ; gardé : ≈ 15,1 Mo | |

- Correction du premier rapport : le cadre du Vercors comptait dans la zone « 364 sites (114 Ko) » du fichier des
  antennes, qui n'appartient à aucune zone (relevé par la session principale, § 10).
- Correction du contre-essai (§ 12, D16) : les niveaux gardés étaient comptés sur 41 × 40 cases et 9 couches ; le
  cadre couvre 37 × 41 cases au zoom 12, et les couches sont 10 (Orange, SFR, Bouygues Telecom, Free et « Tous les
  réseaux », chacun pour « Appels et SMS » et pour « Internet »).
- **Tuile pleine** (256 × 256 cases au zoom 12), une couche : 13,6 Ko au pas de 2 dB et 17,4 Ko au pas de 1 dB sur la
  vue d'Argentière et du Tour, 12,8 et 17,1 Ko sur celle de Chamonix (R : octets par case des grilles des aperçus,
  fois 65 536, moyenne des 10 couches). D'où les 13 et 17 Ko de la spec § 4.4.
- La marge de 30 km fait presque tout le poids des altitudes. « Calculer ici » (choix 7 a), recalculé sur les écrans
  refaits (§ 15.1) : 37 tuiles (1 au zoom 12, 36 au zoom 11), **5,3 Mo**, pour l'écran de Chamonix de
  04-fiche-reseau-calculer-ici ; 31 tuiles (1 + 30), **4,4 Mo**, pour celui de L'Alpe d'Huez de
  05-point-central-pas-calcule ; 36 tuiles (6 + 30), **5,1 Mo**, pour la vue « Rando Hiver » du Tour (R :
  `calc_weight` de `compose_captures.py`, tailles réelles des tuiles). Une petite zone ou un écran demandent ≈ 4 à
  5 Mo, une grande zone un peu plus. Le premier rapport donnait 35 tuiles et 5,0 Mo pour l'écran de l'ancien aperçu
  04, sur le SCAN 25, retiré.
- **Mode Carte ARCEP** (§ 12, D16) : une **tuile** est un carré de 256 × 256 cases au zoom 12 (6,8 km de côté à 45° N,
  cases de ≈ 27 m) ; elle se télécharge avec ses **10 couches**, pour changer d'opérateur ou d'usage hors ligne. Faute
  de carte de l'ARCEP par opérateur, mesure sur les classes du calcul de la vue d'Argentière et du Tour (une valeur de
  0 à 3 par case, PNG de 2 bits) : 2 994 o (« Tous les réseaux », appels), 3 478 o (Orange, appels), 4 546 o (Free,
  appels) et 4 567 o (Free, Internet) par tuile et par couche, ≈ 3,9 Ko en moyenne, donc **≈ 39 Ko par tuile** pour
  les 10 couches (R ; borne haute : les cartes de l'ARCEP, faites de grands polygones, sont plus lisses). D'où :
  l'écran de l'aperçu 04 (6 tuiles) ≈ 0,2 Mo ; le cadre de l'aperçu 10 (1 tuile) ≈ 40 Ko ; une zone de 20 × 20 km
  (9 à 16 tuiles) 0,4 à 0,6 Mo. Ordre de grandeur d'une vraie carte : 46 Ko pour l'union « aucun réseau » de
  Cervières en 1 bit, 174 tuiles de z8 à z14 (R, § 2.2). À remesurer par le workflow (P41.12.7).

### 4.6 L'itinéraire de l'aperçu

L'itinéraire des aperçus `img/09-itineraire-*.png` n'est pas calculé par BRouter (absent du conteneur) : il est tracé à
la main sur les chemins de la carte OpenStreetMap de `itineraire-vide.jpg` (Chamonix, le panneau « Itinéraire » réel),
puis mesuré sur le relief Terrarium, avec le temps de marche DIN 33466 (4 km/h, 300 m/h en montée, 500 m/h en
descente) : **493 m, ↑ 88 m, ↓ 0 m, 21 min**, de 1 062 m à 1 152 m ; il traverse la zone de chamois « Pierre à
Ruskin » (inventée, décembre à mars, 2,8 ha) sur **74 m**. Le détour par la piste à l'est, tracé et mesuré de même :
**541 m, ↑ 88 m, 22 min**, hors de la zone, soit 48 m et 1 min de plus. Les longueurs sont écrites au mètre, comme
l'application (« %d m », `TrackFormat`). Il illustre le panneau ; le comportement réel de BRouter avec `polygons` et
un poids est à vérifier au codage (P41.13.4). L'itinéraire d'avant, tracé sur « Rando Hiver » (2,59 km, une réserve
traversée), est retiré (§ 12). La trace de l'aperçu 12, tracée de même sur « Rando Hiver » : 2 448 m, ↑ 617 m, 2 h 22,
dont 244 m dans la zone de tétras-lyre « Pierre à Bosson » (inventée).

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
- **Licences des fonds** (§ 2.8) : les textes de l'IGN, la fiche des traces de la Fondation Petzl et la page
  « Tile use » d'OpenSnowMap restent fermés à cette session ; la session principale les a lus le 2026-12-09 ([42] à
  [46]). Restent inconnues : les dates de mise à jour d'IGN Pentes et des traces (les crédits portent la date où les
  tuiles ont été affichées) et la portée, sur les tuiles d'OpenSnowMap, de la licence CC BY-NC-SA 4.0 du style des
  pistes.
- **Ce qui demande le téléphone de l'utilisateur** :
  - comparer le calque calculé et la carte de l'ARCEP aux barres de réseau du téléphone pendant une sortie, en notant
    quelques points (lieu, opérateur, barres, appel possible ou non) ;
  - le temps du calcul d'une zone et la batterie qu'il prend ;
  - l'opérateur lu sur la carte SIM (double SIM, opérateur virtuel) ;
  - l'utilité de « Réseau le plus proche » sur le terrain (repère et guidage) ;
  - l'alerte à l'entrée d'une zone active écran éteint, pendant l'enregistrement d'une trace (Q 12).

## 6. Découpage proposé en tâches

Un build par tâche. Les tâches qui changent l'écran codent l'aperçu validé, puis montrent la capture de l'émulateur à
côté (CLAUDE.md). Ordre conseillé : P41.12.1, puis P41.13.1 à P41.13.4 (petites données, utiles tout de suite), puis
le réseau mobile ; le favori « Couverture » (P41.12.11) en dernier, une fois codés les calques des conceptions de la
pente et du relief. Repris le 2026-12-09 sur les réponses de l'utilisateur (§ 15), puis sur le contre-essai de la
reprise (§ 16) ; les aperçus cités sont ceux de la reprise. Les trois écrans nouveaux (favori « Couverture », pastille
et panneau « Légende », ligne du réseau au point central) se codent une fois validés par l'utilisateur, avec les choix
faits pour les dessiner (`questions.md`, « À valider »).

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| **P41.12.1** Socle des calques de données | Sources intégrées `toolmap-data:<jeu>`, `DataLayerInterceptor` (`https://donnees.toolmap.local/<jeu>/{z}/{x}/{y}?…`), `LayerConfig.dataParams`, groupe « Données ouvertes » de « Cartes disponibles » (choix 8 a), avec les calques des conceptions voisines (choix 21 a), dossier `datasets/`, fiche du calque avec la date des données, **pastille « Légende » commune** sous les boîtes et son panneau : une section par calque de données dessiné, dans l'ordre de la pile, celui que règle l'utilisateur (choix 9 a et note, spec § 3.6 ; écran nouveau, validé ; réponse 20), le bandeau du risque d'avalanche caché quand la pastille est là (choix 19 a), un calque ajouté en haut de la pile (spec § 3.1), source dans les crédits de la carte (« ANFR », « ARCEP », « Biodiv'Sports », spec § 3.1) | Tests JVM : aller-retour des réglages, 404 sans donnée, aucune tuile stockée, crédits de la carte (`Credits.short`) avec la source du calque, sections de la légende dans l'ordre de la pile (calque caché : pas de section ; aucun calque de données : pas de pastille) ; `*RenderTest` de « Cartes disponibles », de la fiche et du panneau « Légende » conformes aux aperçus 02, 04 et 15 ; le risque d'avalanche seul calque de données garde son bandeau, sans pastille ; espace de travail et favoris gardent les réglages ; contrôle sur émulateur vert ; aucune erreur silencieuse (`Problems`) |
| **P41.12.2** Fichier France des antennes | Workflow `donnees-anfr.yml` (mensuel) : CSV de l'ANFR → fichier compact (un point par support et opérateur, sans « Projet approuvé »), release `donnees-anfr-<date>` jamais effacée par le ménage des releases ; côté application : téléchargement, `datasets/reseau.db`, mise à jour au-delà d'un mois ; facultatif : hauteurs d'antenne du jeu de plus de 5 W | Fichier ≤ 3 Mo en gzip, 125 000 à 140 000 points ; test d'analyse sur un extrait du CSV (`src/test/resources`) ; champ manquant ou format changé → `Problems.expected`, pas de plantage ; attribution « ANFR » et date dans la fiche |
| **P41.12.3** Brique d'horizon `RayHorizon` (avec P41.5) | `fr.toolmap.core.terrain.RayHorizon` : rayons, courbure k (paramètre), hauteurs d'observateur et de cible, secteur, sortie « angle manquant » et distance de l'obstacle (spec § 4.3) ; à faire avec la session `p41-relief` | Tests JVM : plateau plat, cône, mur (valeurs exactes) ; la vue de P41.5 et le réseau lisent la même brique ; parité au bit près avec Rust (`EngineParityTest`) |
| **P41.12.4** Modèle radio et tuiles de niveaux | Référence Kotlin du budget (Hata, J(v), diagramme, PIRE, seuils) avec tables calculées par Kotlin, moteur Rust (ADR-119), tuiles de niveaux au zoom 12 (pas de 1 ou 2 dB), 10 couches, travail en arrière-plan | Cas d'école (espace libre exact, J(v) de l'UIT, mur de 500 m → Aucun, Hata publié) ; parité au bit près ; sur Cervières, mêmes chiffres que le prototype à ± 1 point ; temps mesuré sur l'émulateur pour la zone d'essai, consigné ; repli Kotlin signalé si le moteur refuse |
| **P41.12.5** Dessin du réseau | Bleus et hachures rouges (choix 2 a), interpolation et seuils au dessin, antennes à partir du zoom 13 et leur fiche, menus « Opérateur » (carte SIM d'office, choix 3 a) et « Usage », mode **Auto** d'office, Calculé ou Carte ARCEP (choix 1 a et 14 a), impression | Rendus conformes aux aperçus 03, 04 et 06 ; changer de palette ne recalcule rien ; Auto dessine la carte de l'ARCEP là où elle est enregistrée et le calcul ailleurs, et la fiche dit lequel ; la page imprimée porte la ligne du calque ; contrôle sur émulateur |
| **P41.12.6** Téléchargement avec la zone | Ligne « Données » d'« Enregistrer une zone », étape « Calcul du réseau mobile » dans « Téléchargements », ligne « Données ouvertes » de « Stockage », « Mettre à jour », âge des données (3 et 6 mois), « Calculer ici » à la demande, avec le poids (choix 7 a) | Rendu conforme à l'aperçu 10 ; zone enregistrée puis mode avion : les deux calques s'affichent ; altitudes du calcul effacées après ; poids annoncé à ± 20 % du poids réel |
| **P41.12.7** Mode Carte ARCEP | Workflow `donnees-arcep.yml` (trimestriel) : GeoPackage → tuiles de classes au zoom 12, une couche par opérateur et usage plus « Tous les réseaux », release `donnees-arcep-<trimestre>` ; côté application : tuiles de la zone, légende de l'ARCEP, attribution | Comparaison d'un département avec les GeoPackage (surfaces par classe à ± 1 %) ; temps et poids du workflow consignés ; fiche « Carte ARCEP du <date> » ; rendu conforme à l'aperçu 04 (ARCEP) |
| **P41.12.8** Au point central | La ligne du réseau seule dans le menu du point central, cliquable (choix 10 b et note) : ses options « Réseau le plus proche » (repère et guidage), « Tous les opérateurs ici », « Réseau affiché… » (écran nouveau, validé avec ses options) | Tests JVM de la recherche (case la plus proche, 5 km au plus, dénivelé) ; rendus conformes aux aperçus 05-point-central-ligne et -options ; sans donnée, « Réseau pas encore calculé ici » et « Calculer ici » avec le poids (aperçu 05-point-central-pas-calcule) |
| **P41.12.9** Calage du mode Calculé | Une dizaine de zones de montagne et de moyenne montagne contre les cartes de l'ARCEP ; PIRE et seuils par technologie ; essai d'une perte de forêt et d'ITM ; mêmes constantes en Kotlin et en Rust | Objectif proposé : accord point par point ≥ 85 % sur l'ensemble (80 % au départ à Cervières), surfaces « aucun » à ± 5 points ; tableau consigné dans la spec ; puis relevés de l'utilisateur sur le terrain |
| **P41.12.10** Membre silencieux (choix 11 a) | Mention « Dernière position sans réseau (calcul) » dans la liste des membres du partage | Test JVM (position dans une case Aucun pour tous les réseaux) ; rendu conforme à l'aperçu 11 ; rien n'est envoyé aux autres membres |
| **P41.12.11** Favori fourni « Couverture » (note à la question 8) | Troisième favori fourni (écran nouveau, validé avec son fond OpenStreetMap et la règle « toutes les nouveautés »), après « Rando été » et « Rando Hiver » : OpenStreetMap, réseau mobile, risque d'avalanche, zones de quiétude et ombre du soleil, avec les réglages, les opacités, les modes de fusion et les conditions d'affichage du tableau de la spec § 3.7 ; sa pile dans l'ordre de départ du tableau, que l'utilisateur change comme toute pile (réponse 20) ; l'ombre de maintenant (choix 17 a) ; « Rétablir » ramène les trois ; l'interrupteur « Couverture » du panneau « Hors ligne… » renommé « Zones enregistrées », et l'aide de « Cartes et calques » avec lui (choix 18 a) ; ADR nouveau (§ 7, point 6) | Tests JVM : le favori donne la pile du tableau ; « Rétablir » ; un favori modifié garde ses changements ; un ordre changé le rend modifié (« Ordre des cartes changé ») ; rendus conformes aux aperçus 14 (liste et carte, clair et sombre), 19-ordre-change (la carte, la légende et les crédits suivent la pile), 16 et 17 ; après P41.12.5, P41.13.2 et les calques des sessions p41-pente-zone et p41-relief ; contrôle sur émulateur |
| **P41.13.1** Client Biodiv'Sports | Requêtes par rectangle (`period=ignore`, `page_size=1000`, `fields`), mise à jour par `updated_after`, `datasets/quietude.db`, espèces et pratiques ; crédit exact et lieux d'affichage de la spec § 5.5 (choix 15 b : publier en citant la source, sans accord demandé) | Analyse d'une réponse d'exemple (`src/test/resources`) ; géométrie invalide ou champ manquant → `Problems.expected` ; règles d'usage des serveurs respectées (`performance.md`) ; le crédit de la spec § 5.5 aux huit endroits qu'elle dit, avec la date des données |
| **P41.13.2** Dessin et fiches | Zones actives vertes, hors période en contour gris pointillé (choix 4 a), réglementaires violettes, mois en cours, réglable (choix 5 a), pratiques, fiche d'une zone (distance et cap jusqu'au bord, ou « Vous êtes dans cette zone » ; barre des douze mois ; structure et date des données ; « Page de la zone » dans le ⋮), section « Zones de quiétude » de la légende | Tests JVM des périodes (décembre à juin, à cheval sur l'année) et du point dans un polygone (trous, multipolygones) ; rendus conformes aux aperçus 07 et 08 ; « Biodiv'Sports » dans les crédits de la carte |
| **P41.13.3** Téléchargement avec la zone | Ligne « Zones de quiétude » de la ligne « Données », mise à jour (6 mois) | Zone enregistrée puis mode avion : zones et fiches présentes ; poids annoncé à ± 20 % |
| **P41.13.4** Itinéraire | Message du panneau (zones actives traversées, zones réglementaires), « Voir », « Éviter » par `polygons` de BRouter avec un poids (choix 6 a) | Test JVM de l'intersection itinéraire et zones ; sur l'émulateur avec BRouter (`tools/emulator/brouter-setup.sh`) : un itinéraire qui traverse une zone la contourne après « Éviter », et le dit s'il ne peut pas ; rendus conformes aux aperçus 09, à refaire avec la pastille « Légende » sur la capture demandée (§ 15.4) et à valider avant le code |
| **P41.13.5** Alerte d'entrée (choix 12 a) | Option éteinte d'office, dans le panneau « Zones affichées » (aperçu 08-zones-affichees) : alerte à l'entrée d'une zone active pendant l'enregistrement ou le suivi, par le mécanisme des alertes (P22), texte de la spec § 5.4 | Test JVM de l'entrée (hystérésis, une alerte par zone) ; aperçu du bandeau à refaire sur la capture demandée (§ 15.4 ; l'aperçu 12, au SCAN 25, est retiré) et à valider avant le code ; essai sur le téléphone, écran éteint (utilisateur) |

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
   « Interdit » pour l'absence de réseau (choix 2 a).
6. **Un troisième favori fourni, « Couverture »** (note de l'utilisateur à la question 8). Il rejoint « Rando été » et
   « Rando Hiver » et remplace l'ADR-069 sur le nombre de favoris fournis (deux, « Rando été » et « Rando Hiver »
   depuis l'ADR-107). Il suit les versions de l'application : une conception qui ajoute un calque de données l'ajoute
   au favori, et sa spec le dit ; un favori que l'utilisateur a modifié garde ses changements ; « Rétablir » ramène
   les trois. Pourquoi : la demande de l'utilisateur (« il prendra en compte tout les nouveautés mis en place ») et le
   chemin le plus court vers tous les calques de données à la fois. Écarté : un groupe de calques à part, hors des
   favoris (un mécanisme de plus pour la même chose).
7. **Une légende commune aux calques de données** (note de l'utilisateur à la question 9). Tout calque de données
   donne une section (titre et réglage, action éventuelle, entrées, ligne de source) au panneau « Légende », que
   l'unique pastille « Légende » sous les boîtes ouvre ; pas de pastille par calque. Quand la pastille est là, le
   bandeau du risque d'avalanche ne se montre pas : ses lignes sont dans la section du risque (choix 19 a) ; seul
   calque de données à l'écran, le risque garde son bandeau, sans pastille. Les sections suivent l'ordre de la pile,
   que règle l'utilisateur (réponse 20). Pourquoi : quatre calques de données, et d'autres à venir, sans quatre
   pastilles sur la carte. Conséquence : les specs de la pente et du relief y rangent leurs légendes (leurs § 5.12 et
   § 13).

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
- **Refusés à la lecture des licences** (§ 2.8, outil de lecture des pages) : geoservices.ign.fr, cartes.gouv.fr ;
  lues à la place par leurs sources publiques sur GitHub (documentation de cartes.gouv.fr, configuration de son
  visualiseur, sites d'OpenSnowMap et d'OpenStreetMap, Joerd).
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
« Aujourd'hui » sont les captures elles-mêmes. Plusieurs de ces corrections ont été reprises après le contre-essai
(§ 12) : l'itinéraire d'exemple (n° 1 et 2), la fiche d'antenne (n° 6) et la variante C de la question 6 (n° 1).

| # | Défaut relevé | Correction |
|---|---|---|
| 1 | Itinéraire : la variante C annonçait « évitées d'office », contre la question 6 C ; après « Éviter », la réserve traversée n'était plus dite | Corrigé alors sur l'itinéraire de « Rando Hiver » : C ne disait rien de la zone de tétras-lyre et la réserve restait dite, même après « Éviter ». **Remplacé depuis** : l'itinéraire d'exemple est à Chamonix, sur OpenStreetMap, et ne traverse plus de réserve ; C dit le détour (§ 12, « Autres changements » ; § 13, point 5). Le cas d'une réserve traversée reste écrit dans la spec § 5.4, non dessiné |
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
- Contre-essai fait par la session principale sur le commit `482877d` : 23 points de plus, traités au § 12.

## 11. Après les réponses

Les réponses aux questions 1 à 16 sont arrivées le 2026-12-09 (§ 15) : la spec suit les choix (les variantes écartées
en sortent), les aperçus retenus deviennent la référence des tâches. Les réponses aux questions 17 à 21, nées des
notes de l'utilisateur et du contre-essai de la reprise (§ 16), et la validation des trois écrans nouveaux (favori
« Couverture », pastille et panneau « Légende », ligne du réseau au point central), avec les choix faits pour les
dessiner, sont arrivées le 2026-12-12 (§ 20) : plus aucune question n'est ouverte. Le Master reporte les tâches du § 6
dans le plan et les décisions du § 7 dans `docs/DECISIONS.md`. La question 15 est tranchée en b, « publier en citant
la source » : le message du § 2.4 ne part pas ; le crédit et ses lieux sont dans la spec § 5.5.

## 12. Contre-essai de la session principale, et ce qui en a été fait

La session principale a refait l'essai sur le commit `482877d` (captures de `docs/previews/p41-captures`, images
mesurées à 1 dp = 1,75 px) : les 12 points du § 10 corrigés pour l'essentiel, 23 points de plus (D1 à D23) et trois
écarts du message à Biodiv'Sports. Tous sont traités ci-dessous ; les mesures sont refaites sur les images de ce
commit (« R » au sens du § 2).

| # | Point relevé | Ce qui a été fait |
|---|---|---|
| D1 | Distance et cap faux (06, 08-fiche-zone) | Les deux fiches partent de captures de fiches, avec leurs chiffres. **06** sur `waypoint-fiche-menu.jpg` (waypoint « Aiguille du Midi » à 5,21 km, cap 164° S) : la position de la capture est 45.92370, 6.86940 (centre de Chamonix ; 5 206 m et 164,4° jusqu'au waypoint, comme l'écran). L'antenne est réelle : le support 1722557 de l'Aiguille du Midi, à **5,11 km, cap 164° S** de cette position (5 111 m, 164,3°, recalculé). **08-fiche-zone** sur `fiche-waypoint.jpg` (waypoint « Sans nom » de L'Alpe d'Huez, 45.09210, 6.07030, à 112,0 km, cap 211° SW de la position) : la position de cette capture n'était écrite nulle part ; elle est retrouvée à partir de ces deux chiffres, **45.95787, 6.80499**, à 6,3 km au nord-ouest du centre de Chamonix (méthode et marge au § 13, point 6). La zone inventée « Tétras-lyre · Rif Nel » y est dessinée et la fiche donne la distance et le cap **jusqu'au bord le plus proche** depuis cette position, 111,5 km, cap 211° SW (vérifié par le générateur). Position dans la zone : « Vous êtes dans cette zone » à la place de la distance et du cap (spec § 5.3, légende de l'image ; non dessiné). Le bandeau de la page dit la position de chaque capture. |
| D2 | Cartes et panneaux blancs perdus par la réduction à 256 couleurs | `shrink.py` réécrit : les couleurs des surfaces unies (pixel égal à ses voisins de droite et du dessous, au moins 150 pixels, 112 couleurs au plus) entrent telles quelles dans la palette et leurs pixels les gardent ; seul le reste (carte, bords des lettres) est tramé. `--check` sur les 38 PNG fraîchement rendus : **0 pixel changé** pour chaque couleur gardée. Compté dans les images : 11 et 02-A ont leurs cartes #FFFFFF (≈ 380 000 et 345 000 pixels) sur la page #F1F5F6 (≈ 340 000 et 384 000), aucun #F6F8F8 ; les panneaux de 04, 08, 09 et 10-A sont #FFFFFF. 18,1 Mo pour les 38 images (53 Mo sans réduction). Revu après le contre-essai suivant (§ 13, point 1) : les couleurs des légendes et des petites marques sont gardées elles aussi ; puis au § 14 (points 1 et 5) : les fonds et les bords des pastilles aussi, et un bloc que l'œil voit trop loin du rendu reçoit la couleur qui lui manque. |
| D3 | Bandes de carte en miroir (06, 08-fiche-zone, bords de 09) | Plus aucun miroir : 06 et 08-fiche-zone gardent la carte, la barre d'état et le voile de leur capture ; dans 09, le panneau proposé est plus haut que celui de la capture (un encart de plus, 296 px) ; la carte des bandes de chaque côté du panneau et celle des boîtes du haut (remplacées par les chiffres de l'itinéraire) viennent de `carte-position-eteinte.jpg`, la même carte au même zoom, prise 431 px plus bas pour tomber juste sur `itineraire-vide.jpg`, avec l'ombre du panneau mesurée à côté de lui ; + − et le haut du panneau montent avec leur ombre. Les fichiers fabriqués par miroir (`itineraire-520.jpg`, `itineraire-541.jpg`, `letour-bas.jpg`, `letour-free-A-bas.jpg`) sont retirés. |
| D4 | Barre d'état redessinée (06, 08-fiche-zone) | Celle des captures, telle quelle (point D3). |
| D5 | « Créer un waypoint » trop grand ; ligne trop longue (06) | « Créer un waypoint » dans le style d'« Alerte de proximité » (labelMedium, mêmes couleurs, même tuile). Les lignes de la description sont coupées par le navigateur à la largeur de texte de la fiche (16 dp de chaque côté), comme l'application. |
| D6 | La date promise n'apparaît dans aucune fiche | Dessinée : « Antennes ANFR du 03/12/2026 » sous « Réseau affiché » (04-fiche-reseau-A, 04-fiche-reseau-calculer-ici), « Données Biodiv'Sports du 08/12/2026 » sous « Zones affichées » (08-fiche-calque-quietude) et au bas du panneau (08-zones-affichees), « Saisie par la LPO Auvergne-Rhône-Alpes, mise à jour le 02/10/2025 » puis la date des données dans la fiche d'une zone (08-fiche-zone) ; « Biodiv'Sports » dans les crédits de la carte (07-A). Spec § 3.1, § 3.3, § 5.3 et message du § 2.4 alignés. |
| D7 | Point central sans calcul : deux textes | Un seul : « Réseau pas encore calculé ici » et « Calculer ici », avec le poids (≈ 5,0 Mo d'altitudes, effacées ensuite), dans la fiche du calque (04-fiche-reseau-calculer-ici), le menu du point central (**05-point-central-pas-calcule**, image nouvelle) et la pastille de légende (« Pas encore calculé ici »). Spec § 3.5 et § 4.8, question 7 (qui cite les trois images) alignées. |
| D8 | 10-A : réseau dessiné avant le calcul | 10-A montre la carte de la capture **sans le calque de réseau** : à cet endroit, rien n'est encore calculé ; c'est le téléchargement de la zone qui le calcule. Le bandeau et la légende le disent. |
| D9 | Noms de la carte peu lisibles sous « bon » | Palette A refaite : des bleus pâles posés en mode « Produit » (la carte multipliée par la couleur : #BDD9FA bon, #D6EAFC moyen, #EBF5FE faible ; « aucun » en hachures #EA6161 sur #FCEBEB) ; les noms et les traits restent foncés. Contraste mesuré (5e et 75e centiles de luminance dans le cadre du nom) sur la capture et sur la carte composée `assets/chamonix-free-A.jpg`, toutes deux à la taille de l'écran (1080 × 2400), dans les cadres x 792-845, y 1427-1440 (Rue Helbronner), x 770-840, y 1294-1323 (Chamonix Mont-Blanc), x 980-1030, y 1353-1375 (Cimetière de Biollay) et x 523-585, y 633-645 (Les Plans) : 4,15 → 3,72 (90 %), 3,65 → 3,19 (87 %), 3,05 → 2,79 (92 %), 2,24 → 2,14 (96 %) ; cadres décalés de −6 à +6 px : 86 à 99 %, 87 à 89 %, 89 à 95 %, 93 à 98 %. Dans le PNG 03-A-osm, réduit à 256 couleurs, Chamonix Mont-Blanc n'en garde que 74 % (72 à 80 % selon la place du cadre) : § 13, point 4, et § 14, point 6. |
| D10 | Pastilles de la légende sombre différentes de la carte | La carte reste claire en thème sombre (seuls boîtes et boutons changent) : les pastilles sont, dans les deux thèmes, la couleur que prend la carte là où elle est blanche, soit les couleurs de la palette elles-mêmes. |
| D11 | Liserés de collage (vert, vert clair, anneau bleu, jaune-orangé) | Le calque est découpé à la forme des boîtes, des boutons et de leur ombre, prise sur la capture : autour de + − en sombre, ce sont les pixels de la capture ; au bord des boîtes, le rapport de l'aperçu à la capture passe de 1,00 (la boîte, inchangée) à 0,85 (la carte teintée) en 2 px au plus (mesuré sur 03-A-osm) : plus de bande non teintée. Même découpe sur les fonds « Rando Hiver » (plus de liseré jaune-orangé). |
| D12 | ↶ ↷ de la police Material Symbols | Dessinés avec les tracés de `RouteIcons.Undo` et `RouteIcons.Redo` de l'application (`app/…/draw/RouteIcons.kt`), recopiés dans `make_pages.py`. |
| D13 | 09-A-evite : viseur dans la zone, mais rangée BRouter et bord pointillé | Viseur posé hors de la zone, là où il est dans `itineraire-vide.jpg` (la rangée BRouter et le bord pointillé sont alors justes). Ce que fait le viseur dans une zone évitée est écrit dans la légende de l'image et la spec § 5.4, d'après `DrawControls` et `EditLayers` : bord plein, « Retirer la zone » à la place d'« Ajouter ici » ; la consigne de la poignée ne vient que pour un cercle, une zone de quiétude n'ayant pas de poignée. |
| D14 | Longueurs arrondies à 10 m | Au mètre partout (« %d m », `TrackFormat`) : 493 m, 541 m, 74 m, 48 m de plus ; l'itinéraire a changé (§ 4.6). |
| D15 | « Aujourd'hui » de la page 09 : une capture de P30 | Étiquette « P30 · 0.4.12x » et légende « Capture de P30 (0.4.12x) », qui dit le point dans « 1.94 km » ; en attente de la capture actuelle avec BRouter promise par la session principale. |
| D16 | Poids de la carte ARCEP | Précisé et remesuré (§ 4.5) : une tuile = 256 × 256 cases au zoom 12 (6,8 km), téléchargée avec ses 10 couches, ≈ 39 Ko (borne haute, sur les classes du calcul). 04-reseau-affiche-arcep dit « 6 tuiles, ≈ 0,2 Mo » ; spec § 4.5 et § 6, question 13 et § 2.6 alignés (cadre de 10 : 1 tuile, ≈ 40 Ko ; zone de 20 × 20 km : 0,4 à 0,6 Mo). Niveaux du calcul gardés pour le cadre : ≈ 3 Ko (37 × 41 cases, 10 couches). |
| D17 | Plusieurs libellés pour une chose | « Tous les réseaux » partout (le 112 est dans le texte de la question 3 et de la spec, plus dans le libellé) ; usages « Appels et SMS » et « Internet » partout (plus d'« Internet 4G »). Vérifié par recherche dans la spec, les questions et le générateur. |
| D18 | Spec § 4.7 : place de la pastille d'enregistrement | Corrigé : la pastille d'enregistrement est en haut à droite ; seule « Partage actif » est sous les boîtes. |
| D19 | Vignette des zones sans fond | Carré sous la vignette, comme pour `Traces_ski_yeti_api` : #E2ECEE en clair, #213742 en sombre, prélevés sur `cartes-disponibles-calques.jpg` et `-sombre.jpg` (02-A, 02-A-sombre, 02-B). |
| D20 | Premier chiffre de l'heure coupé par l'arrondi du cadre | L'heure est entière dans 02-A (« 4:58 »), 11 et 11-B (« 5:24 »). |
| D21 | « Données ouvertes » à 1 dp des autres titres | Titre et sous-titre posés à x 47 (capture) : la hampe du « D » commence au même pixel que celle du « F » de « France » (x 73 dans 02-A, mesuré). |
| D22 | Attributions et licences | Nouveau § 2.8 : origine, licence, place dans un dépôt public et crédit de chaque fond et de chaque donnée ; une ligne de crédits sous chaque image d'`index.html` (relief « Mapzen, AWS Open Data Terrain Tiles » comme `ThirdParty.kt` ; « Mon Réseau Mobile » et le projet tracesblanches pour 13-calage-arcep ; le calque calculé crédité partout où il est dessiné). Le SCAN 25 et les traces de Yéti ne sont pas libres de figurer dans un dépôt public sans accord : **question 16**. **Remplacé depuis** (§ 13, licences vérifiées par la session principale) : seul le SCAN 25 reste en question (§ 2.8, question 16) ; les traces sont de la **Fondation Petzl**, sous Licence Ouverte, et restent dans les images avec leur crédit, « traces de ski de randonnée © Fondation Petzl (Licence Ouverte), outil Yéti de l'ENSG ». |
| D23 | Comment « aucun » et le vert restent lisibles | « Aucun » est en **hachures** (traits rouges, motif « Interdit » des croquis) quand les plages d'IGN Pentes sont **unies** : la forme les sépare, pas seulement la couleur. Les zones de quiétude ont un contour vert foncé et des points, que n'a ni une forêt du SCAN 25 ni l'aplat vert de la variante B ; la légende de 03-B le dit. |

**Le message du § 2.4**, revu sur les trois points : il dit les deux cas de requêtes (zones enregistrées, et l'écran
quand le calque est affiché en ligne, au plus une requête par case d'environ 28 km et par jour, mise à jour par
`updated_after`), les trois endroits de la mention (crédits de la carte ; fiche du calque et fiche de chaque zone,
avec la structure ; page imprimée), et le lien « Page de la zone » du ⋮ de la fiche, comme la spec § 5.3 et l'image
nouvelle **08-fiche-zone-menu**. Il précise qu'il sera envoyé par l'utilisateur, s'il tranche la question 15 en A.

**Autres changements du même commit**

- L'itinéraire d'exemple est refait sur le panneau réel `itineraire-vide.jpg` (OpenStreetMap, Chamonix) avec une zone
  de chamois inventée (§ 4.6) : il remplace celui de « Rando Hiver », qui traversait une réserve. La variante C de la
  question 6 dit maintenant le détour (« Contourne 1 zone de quiétude active », « Chamois : détour de 48 m, 1 min de
  plus. »), comme la question le décrit ; la correction n° 1 du § 10 (C muette) est remplacée.
- La fiche d'antenne passe sur l'Aiguille du Midi et la fiche de zone sur L'Alpe d'Huez (D1). Les cartes des fiches
  sont assombries comme sous une feuille modale (× 0,676, mesuré sur les captures).
- Deux images nouvelles : `05-point-central-pas-calcule` (D7) et `08-fiche-zone-menu` (§ 2.4) ; 38 PNG en tout.
- Question 16 nouvelle (le SCAN 25 et les traces de Yéti dans le dépôt public ; depuis, le SCAN 25 seul : § 13) ; questions 2, 3, 6, 7, 9, 10, 13 et
  15 mises à jour.
- Tout se refait à l'identique : grilles, captures composées, page, rendu et réduction relancés de zéro, mêmes octets
  pour `index.html`, `assets/` et les 38 PNG (§ 1, point 7 ; `tools/p41-couches/README.md`). `shrink.py` laisse
  désormais telle quelle une image déjà réduite : une seconde passe ne change plus aucun octet.

**Ce qui reste**

- La capture actuelle de l'éditeur d'itinéraire avec BRouter, promise par la session principale (D15).
- La réponse de l'utilisateur à la question 16 avant que ces images ne partent ailleurs.
- Le contre-essai de la session principale sur le commit qui porte ce paragraphe.

## 13. Troisième contre-essai (commit `a9f2a96`), et ce qui en a été fait

La session principale a refait l'essai sur le commit `a9f2a96`. Conformes : D1 à D8, D10, D11 hors du point 2, D12 à
D23, les trois écarts du message à Biodiv'Sports, les 33 images communes hors du point 5, les nombres, les
16 questions ; rien de privé. Sept points restaient à corriger, avec les licences qu'elle a vérifiées sur les textes
officiels et la question 16. Tous sont traités ci-dessous ; les mesures sont refaites sur les images de ce commit
(« R »). « Rendu plein » : la figure telle que le navigateur la rend avant la réduction à 256 couleurs, c'est-à-dire
ce qu'affiche `index.html`.

| # | Point relevé | Ce qui a été fait |
|---|---|---|
| 1 | Pastilles « aucun » et « règle » décolorées par la réduction à 256 couleurs : « aucun » gris dans 03-A-osm, -sombre et 06 ; « règle » sans violet dans 08 et 09, damier bleu-rose dans 08-fiche-calque-quietude | `shrink.py` revu ; la palette se fait en quatre temps. Les couleurs unies de l'interface, comme avant. Les couleurs des légendes des aperçus (hachures, points, contours : #EA6161, #FCEBEB, #FC9D26, #8E24AA, #43A047, #2E7D32, #6B7478, #5F686C, #E53935, #D32F2F, #FF6F00), dès 12 pixels dans l'image, et jusqu'à 32 « marques » : les couleurs exactes d'au moins 12 pixels qu'une palette d'essai déplacerait de plus de 3 unités CIE76 (petites pastilles, points, traits, hachures assombries sous la feuille d'une fiche). Jusqu'à 32 couleurs que cette palette laisserait encore à plus de 10 unités. Le reste de la palette par coupe médiane puis k-moyennes, sur les seuls autres pixels, qui sont tramés. Toutes les couleurs gardées le sont au pixel près (`--check` : 0 pixel changé dans les 38 images, 27 à 96 couleurs gardées par image). **Mesuré** : cadre 405,306-431,332 de 03-A-osm, 410 px #FCEBEB et 145 px #EA6161 (rendu plein : 389 et 132 ; `a9f2a96` : #FCEBEB 396, #585C69 87) ; dans 03-A-osm-sombre, 444 et 145. Dans 06, la pastille est sous le voile de la feuille (× 0,676) : #AA9F9F et #9E4242, dans le rendu plein comme dans le PNG (385 et 173 px), plus de gris. « Règle » : #8E24AA, 109 à 151 px dans la pastille du rendu plein, 131 à 183 px dans le PNG, pour 07, 08-fiche-calque-quietude, 08-zones-affichees, les quatre 09 et 12. Dans 08-fiche-zone et -menu, la pastille est sous le voile, et il n'y a aucun pixel proche de #8E24AA même avant réduction : ses hachures sont #601873 (150 et 111 px dans le rendu plein, 181 et 140 dans le PNG), son fond #A49FA4. Plus de damier : la pastille de 08-fiche-calque-quietude n'a plus que son fond, ses hachures et son contour (#F2EBF2, #8E24AA, #A95ABE) et quelques pixels de bord. Témoin #E53935 de 09-A : 574 px dans le rendu plein, 603 dans le PNG. Chaque pastille de chaque image (109 pastilles dans 24 images), écart entre la couleur moyenne du rendu plein et celle du PNG, après un flou de 1,2 px : ΔE 2,9 au plus (jusqu'à 25 dans `a9f2a96`). Toute l'image, par blocs de 6 × 6 px après le même flou : 13,7 au plus (07-B), contre 50 dans `a9f2a96`. 17,8 Mo pour les 38 PNG (18,1 Mo avant, 54,3 Mo sans réduction) ; 472 s pour les réduire. **Remplacé depuis** (§ 14, points 1 et 5) : la palette imposée prend aussi les fonds et les bords des pastilles, et les couleurs ajoutées hors de la palette sont choisies d'après ce que l'œil voit, par blocs ; les chiffres ci-dessus sont ceux de `bf6f066`. |
| 2 | Liseré clair de 2 px au bord droit de la boîte d'échelle de 03-A-osm et -sombre | Le bord droit de cette boîte, remesuré sur `carte-position-eteinte.jpg` et `-sombre`, est à x 564 de la capture, pas 566 (`capgeo.py`, qui sert aussi pour `itineraire-vide`) : le calque est teinté jusque-là. Rapport de l'aperçu à la capture rendue dans la même figure, canal rouge, lignes 103 à 127 de l'écran (201 à 225 du PNG) : colonnes 376 et 377 à 0,73 et 0,74 (clair), 0,75 et 0,74 (sombre), comme la carte dès la colonne 378 (0,73 à 0,74) ; dans `a9f2a96` : 0,87 et 0,82 (clair), 0,88 et 0,83 (sombre). |
| 3 | Crédits : la vignette du réseau calculé sans crédit dans 04-fiche-reseau-calculer-ici et 04-plus-donnees ; vignettes non nommées dans les cinq images de « Cartes disponibles » ; Petzl jamais nommé | a. Ces deux images ajoutent « Réseau calculé (vignette) : antennes de l'ANFR (fichier du 03/12/2026), relief Mapzen, AWS Open Data Terrain Tiles ». b. Les cinq lignes nomment chaque vignette avec son crédit : SnowBase Map (capture claire seulement) et Pistes Layer (données © contributeurs OpenStreetMap, ODbL, et www.opensnowmap.org, CC BY-SA), IGN Pentes (© IGN, Licence Ouverte 2.0), `Traces_ski_yeti_api` (traces © Fondation Petzl, Licence Ouverte, outil Yéti de l'ENSG), puis, dans les trois images proposées, « Réseau mobile », « Zones de quiétude de la faune » et, dans 02-B, « Couverture ARCEP ». c. Un seul crédit des traces, dans `index.html` et au § 2.8 : « traces de ski de randonnée © Fondation Petzl (Licence Ouverte), outil Yéti de l'ENSG » (plus aucun « Yéti (ENSG) » dans la page). Les crédits suivent aussi les licences vérifiées : OpenStreetMap avec l'ODbL et le lien openstreetmap.org/copyright ; IGN Pentes et les traces avec leur licence et une date (« tuiles affichées le 08/12/2026 », faute de pouvoir lire la date de mise à jour) ; « SCAN 25 Touristique © IGN – 2026 » (édition 2026-09 du flux) ; Pistes Layer avec le crédit que demande OpenSnowMap. |
| 4 | D9 : « Chamonix Mont-Blanc 3,65 → 3,19 (87 %) » ne se reproduit pas sur le PNG | Ce chiffre était mesuré sur la carte composée `assets/chamonix-free-A.jpg`, à la taille de la capture (1080 × 2400), et non sur le PNG, comme le § 12 le disait à tort ; la ligne D9 dit maintenant les cadres, en pixels de la capture. Trois mesures, mêmes centiles (5e et 75e) ; cadres du PNG : ceux de la capture × 2/3, décalés de (40, 98) (l'écran commence à la ligne 98 du PNG, sous l'anneau du téléphone, lignes 96 et 97), soit Rue Helbronner x 568-603, y 1049-1058, Chamonix Mont-Blanc x 553-600, y 961-980, Cimetière de Biollay x 693-727, y 1000-1015, Les Plans x 389-430, y 520-528 ; référence : la capture rendue par le navigateur dans la même figure. **Écran** (capture contre carte composée) : 90, 87, 92 et 96 %. **Rendu plein** : 93, 91, 95 et 96 % (Chamonix Mont-Blanc 2,93 → 2,66 ; cadre décalé de −6 à +6 px : 90 à 91 %). **PNG** : 86, 76, 103 et 90 % (Chamonix Mont-Blanc 2,93 → 2,24 ; cadre décalé : 75 à 92 %, médiane 78 %) ; en sombre, 102, 80, 101 et 104 %. Le tramage de la réduction éclaircit les lettres et assombrit le fond : Chamonix Mont-Blanc y perd une quinzaine de points, ce que la session principale a mesuré (79 % dans son cadre ; avec le mien, 84 % dans `a9f2a96`, de 74 à 91 % selon la place du cadre). La question 2 dit maintenant 87 à 96 % à la taille de l'écran, et un peu moins dans les PNG ; le commentaire de `compose_captures.py`, qui disait 89 % ou plus, est corrigé. |
| 5 | La réserve naturelle décrite, mais plus dessinée dans les images 09 | Phrases retirées : question 6 A (« Une réserve traversée reste dite après « Éviter » ») et C (« Une réserve traversée est signalée comme en A ») ; la ligne 1 du § 10 dit que cette correction a été remplacée depuis. Le cas d'une réserve traversée reste écrit dans la spec § 5.4, marqué « non dessiné » : l'itinéraire de Chamonix n'en traverse pas, et en montrer une demanderait un autre itinéraire. |
| 6 | 08-fiche-zone : la position utilisée n'est pas écrite | Écrite au § 12 (D1) et dans le texte de la bande 7 d'`index.html` : **45.95787, 6.80499**. Retrouvée ainsi : `fiche-waypoint.jpg` donne « 112,0 km » et « cap 211° SW » jusqu'au point 45.09210, 6.07030 de L'Alpe d'Huez, dont la recherche donne aussi « à 112,0 km » (`recherche-menu-actions.jpg`, README de `p41-captures`, l. 107). Les lieux d'où ces deux chiffres s'arrondissent ainsi forment une bande d'environ 100 m sur 1,9 km : ± 51 m le long du cap, ± 960 m en travers (balayage au pas de 0,0002° ; `route_zones.py`, l. 22-28). La position retenue est le centre de cette bande, à 6,3 km au cap 307° (nord-ouest) du centre de Chamonix (45.92370, 6.86940, position de la première série de captures) ; depuis ce centre, le point serait à 111,5 km au cap 214°. Le README de `p41-captures` dit « position simulée à L'Alpe d'Huez » pour cette série (l. 30) : pour `fiche-waypoint.jpg`, c'était la carte qui était à L'Alpe d'Huez, la position étant à 112 km de là. Depuis la position retenue, le bord le plus proche de la zone inventée est à 111,5 km, cap 211° SW, ce que dit la fiche ; depuis n'importe quel point de la bande, 111,4 ou 111,5 km, cap 210° ou 211°. |
| 7 | Cinq JPEG d'`assets/` oubliés dans l'inventaire du SCAN 25 | Ajoutés, avec les images qu'ils font, au § 2.8 (liste sous le tableau) et à la question 16 : `letour-free-A.jpg` (03-A, 03-sans-légende, 05-A, 05-B), `letour-free-B.jpg` (03-B), `letour-free-C.jpg` (03-C), `fiche-free-A.jpg` (04-fiche-reseau-A) et `reference-free-A.jpg` (04-reseau-affiche, 04-reseau-operateur). L'inventaire compte aussi les 18 PNG et les 4 captures de `p41-captures` que la page montre ou reprend (`rando-hiver-z14-sans-snowbase.jpg`, `rando-hiver-z14-reference.jpg`, `fiche-ign-pentes.jpg`, `conditions-zoom-altitude-et-ou.jpg`), relevés dans `index.html` image par image. |
| Licences | Vérifiées par la session principale sur les textes officiels | Reportées au § 2.8, sources citées ([42] à [46] au § 2.7) : SCAN 25 (Licence de Reproduction Graphique de l'IGN, gratuite sous 100000 dm² mais à demander ; tolérance de la FAQ de l'IGN que ces images ne remplissent pas : taille, coordonnées), IGN Pentes (Licence Ouverte 2.0, décision n° 2021-295, article 1 ; date à donner), traces de la Fondation Petzl (Licence Ouverte, fiche de la Géoplateforme), OpenSnowMap (page « Tile use », style des pistes sous CC BY-NC-SA 4.0), OpenStreetMap (ODbL). Seul le SCAN 25 reste en question : les traces, sous Licence Ouverte, gardent leur place avec leur crédit. Le § 5 ne garde d'inconnu que les dates de mise à jour d'IGN Pentes et des traces et la portée de la licence du style d'OpenSnowMap. Hors de cette conception, deux crédits de l'application sont signalés à la session principale (§ 2.8) : « © OpenStreetMap contributors (CC-BY-SA) » dans « Cartes disponibles » et « PETZL » sans licence ni date. |
| Q 16 | Posée à l'utilisateur par la session principale pour toutes les conceptions | Faits et inventaire mis à jour (le SCAN 25 seul, la liste complète) ; options inchangées, sans l'accord de la Fondation Petzl devenu inutile. Aucun fond refait d'ici la réponse. |

**Autres changements du même commit**

- `tools/p41-couches/README.md` : la réduction (méthode, 472 s pour les 38 images).
- Le tableau du début et les lignes D1, D2 et D9 du § 12 renvoient à ce paragraphe ; § 2.7, § 2.8, § 5 et § 10 mis à
  jour comme dit ci-dessus. La spec n'a pas changé.
- Relancés de zéro (tuiles d'altitude en cache), grilles, itinéraire, figures, captures composées (`assets/`),
  `index.html` et les 38 PNG (rendu puis réduction) redonnent les mêmes octets : 38 PNG sur 38 identiques (vérifié
  après `bf6f066`, commit `2af7523`).

**Ce qui reste**

- La capture actuelle de l'éditeur d'itinéraire avec BRouter, promise par la session principale (D15).
- La réponse de l'utilisateur à la question 16, avant que les images au SCAN 25 ne partent ailleurs.
- Le contre-essai de la session principale sur le commit qui porte ce paragraphe.

## 14. Quatrième contre-essai (commit `bf6f066`), et ce qui en a été fait

La session principale a refait l'essai sur le commit `bf6f066`. Conformes : « aucun » en #EA6161 sur #FCEBEB, voilé
en #9E4242 ; « règle » en #8E24AA, sur #F2EBF2 dans 08-fiche-calque-quietude, voilé en #601873 ; le liseré de la
boîte d'échelle parti (0,73 à 0,74) ; les crédits ; les contrastes de la question 2 (2,24 pour Chamonix Mont-Blanc
dans le PNG ; nos références diffèrent un peu, sans conséquence) ; plus de « réserve » ; la position retenue pour
08-fiche-zone (111 996,9 m et 211,00° jusqu'au waypoint de la capture, à 6,3 km au nord-ouest du centre de
Chamonix) ; l'inventaire du SCAN 25 (18 PNG, question 16 et § 2.8) ; les images « Aujourd'hui » ; à rendu égal, seule
la boîte d'échelle de 03-A-osm avait changé ; textes identiques, rien de coupé, rien de privé. Sept points restaient,
et une remarque ; tous sont traités ci-dessous. Les mesures sont faites sur les PNG de ce commit contre le rendu plein
(la figure avant la réduction à 256 couleurs, ce qu'affiche `index.html`), et comparées à celles des PNG de
`bf6f066` ; « écran » : coordonnées dans l'écran du téléphone, celles du PNG moins (40, 98).

| # | Point relevé | Ce qui a été fait |
|---|---|---|
| 1 | 08-zones-affichees : fonds des pastilles « règle » perdus à la réduction (en haut, PNG x 429-457, y 374-402 : #EEEEEF 210 px, #8E24AA 183, #F4CFE5 38, aucun #F2EBF2 ; en bas, écran x 395-423, y 1438-1466 : #EEEEEF 162 au lieu de #F7F0F9) | Gardés. La palette imposée (`LEGEND` de `shrink.py`) prend maintenant toutes les couleurs que la page donne aux pastilles, telles que le navigateur les peint : remplissage ou fond, hachures, points ou tirets, et bord, sur la pastille de légende (#FAFAF8) comme sur le blanc, et sous le voile d'une feuille (× 0,676). Pour « règle » : hachures #8E24AA ; fond #F2EBF2 ou #F3EBF3 sur la pastille, #F7F0F9 ou #F7EFF9 sur le blanc (le navigateur arrondit le fond translucide à l'un ou à l'autre selon la place) ; sous le voile, #601873 et #A49FA4. Chaque couleur imposée qu'une image a sur au moins 12 pixels y garde tous ses pixels (`--check` : 0 pixel changé dans les 38 images). **Remesuré** dans 08-zones-affichees, cadres de la session principale : en haut, #F2EBF2 198 px et #F3EBF3 112 (rendu plein : 113 et 103), #8E24AA 184 (151), plus aucun #EEEEEF ni #F4CFE5 ; en bas, #F7F0F9 161 et #F7EFF9 148 (152 et 131), #8E24AA 183 (167), plus aucun #EEEEEF ni #F4CFE5. Les 109 pastilles des 24 images qui en ont : écart entre la couleur moyenne du rendu plein et celle du PNG, après un flou de 1,2 px, ΔE 2,2 au plus (2,9 dans `bf6f066`). Restent les pixels que le navigateur adoucit au bord des hachures et des points (anticrénelage), dont les teintes ne sont pas imposées : 63 de ces teintes (20 pixels ou plus dans une pastille, dont plus d'un cinquième change) prennent une couleur voisine, à 0,8 unité en médiane, 6,7 au plus (#B1D0B0, bord des points de « en vigueur » dans 12-alerte-entree, 25 px). |
| 2 | D22 (§ 12) : les traces encore « pas libres », la Fondation Petzl pas nommée | Ligne D22 complétée : « **Remplacé depuis** (§ 13, licences vérifiées par la session principale) : seul le SCAN 25 reste en question (§ 2.8, question 16) ; les traces sont de la **Fondation Petzl**, sous Licence Ouverte, et restent dans les images avec leur crédit, « traces de ski de randonnée © Fondation Petzl (Licence Ouverte), outil Yéti de l'ENSG ». » ; la ligne « Question 16 nouvelle » des autres changements du § 12 aussi (« depuis, le SCAN 25 seul : § 13 »). |
| 3 | § 13 : « la comparaison des 38 PNG refaits est en cours » | Résultat donné par le commit `2af7523`, poussé juste après `bf6f066` sans toucher aux images : refaits de zéro, les 38 PNG étaient identiques à l'octet, 38 sur 38, comme `index.html` et `assets/` ; le § 13 le dit maintenant en toutes lettres. Refait sur ce commit-ci, de zéro (tuiles d'altitude en cache) : grilles, itinéraire, figures, captures composées (`assets/`), `index.html` et les 38 PNG redonnent les mêmes octets, 38 PNG sur 38 identiques ; seul le temps de calcul noté dans les grilles change. |
| 4 | § 2.8 : SnowBase Map dans « 7 PNG » | « 8 PNG » : 04-fiche-reseau-A, 04-fiche-reseau-calculer-ici, 04-reseau-affiche, 04-reseau-affiche-arcep, 04-reseau-operateur, 08-fiche-calque-quietude, 08-zones-affichees et la vignette de 02-A. |
| 5 | Torrent bleu-vert clair près du Tour, sur « Rando Hiver », perdu à la réduction (bloc d'écran x 96-108, y 768-780 : 10,2 dans 07-A, PNG #ACCFB4 pour un rendu #ABDEB4 ; 9,7 dans 07-C, 8,7 dans 07-B, 8,4 dans 03-B, 7,4 dans 03-C et 05-pas-calcule) | Gardé. La réduction cherche maintenant ce que l'œil voit perdu : elle compare le PNG au rendu plein, tous deux floutés de 1,2 px, en CIE Lab, par blocs de 6 × 6 px. Dans chaque bloc encore à plus de 6 unités en moyenne (8 par tour, les pires d'abord, à 3 blocs l'un de l'autre au moins), le groupe de couleurs proches du rendu qui fait l'essentiel de l'écart entre dans la palette, par sa couleur moyenne (le groupe suivant si la palette a déjà une couleur à moins de 2 unités), et l'image est tramée de nouveau ; au plus 32 couleurs ajoutées par image (0 à 32 selon l'image), les places restées libres revenant ensuite au reste de la palette si le pire bloc n'en souffre pas. Un bloc encore trop loin après cela l'est parce que la trame a porté une erreur d'une zone à l'autre (dans un essai, 13 pixels vert foncé semés sur la barre sombre de 09-A-evite, au bord de la carte) : ses pixels et ceux des blocs voisins prennent la couleur la plus proche, sans trame, là où cela les rapproche du rendu. **Mesuré**, même bloc, écart entre les couleurs moyennes (CIE76), `bf6f066` → ce commit : 07-A 10,7 → 2,5 (PNG #ADDDB8 pour un rendu #ADE0B8), 07-B 7,2 → 2,8, 07-C 7,9 → 3,3, 03-B 7,6 → 2,2, 03-C 6,6 → 0,5, 05-pas-calcule 7,3 → 2,1. Toutes les images, par blocs de 6 × 6 px après le même flou : pire bloc 13,7 → 6,0 (5,97, 07-C) ; images qui ont un bloc au-delà de 6 : 19 → 0 (12 au-delà de 8, 4 au-delà de 10 dans `bf6f066`). Il ne reste pas de perte à décrire. |
| 6 | § 13, point 4 : cadres décalés de (40, 96), au lieu de (40, 98) | Corrigé au § 13, points 2 et 4 : l'écran commence à la ligne 98 du PNG, sous l'anneau du téléphone (lignes 96 et 97) ; les quatre cadres descendent de 2 px (Rue Helbronner x 568-603, y 1049-1058, Chamonix Mont-Blanc x 553-600, y 961-980, Cimetière de Biollay x 693-727, y 1000-1015, Les Plans x 389-430, y 520-528) et les chiffres du § 13 sont remesurés dans ces cadres sur les PNG de `bf6f066` : Chamonix Mont-Blanc 2,93 → 2,24 (76 %), le 2,24 de la session principale, la référence passant de 2,99 à 2,93. Le bord de la boîte d'échelle, remesuré aux lignes 103 à 127 de l'écran (201 à 225 du PNG), ne change qu'au centième. **PNG de ce commit** : 86, 74, 107 et 92 % (Chamonix Mont-Blanc 2,93 → 2,19 ; cadre décalé de −6 à +6 px : 72 à 80 %, médiane 75 %) ; en sombre, 94, 80, 98 et 90 % ; rendu plein inchangé (93, 91, 95 et 96 %). Chamonix Mont-Blanc perd 2 points de plus que dans `bf6f066`, la trame ayant changé avec la palette ; la question 2 dit 74 % pour le nom le plus touché et renvoie ici. Bord de la boîte d'échelle : 0,74 et 0,74 (clair), 0,76 et 0,74 (sombre), comme la carte à 0,02 près (0,73 à 0,74). |
| 7 | Bande 1, « Aujourd'hui · sombre » : « En thème sombre (un autre jour) » | « En thème sombre, sur une installation neuve : IGN Pentes seul allumé (« 1 calque ») ; titres de groupe sarcelle. » La légende garde sa hauteur : rien ne bouge dans la page, et c'est la seule ligne d'`index.html` qui change. |
| Remarque | Question 16 : « 100 000 dm² » | « 100000 dm² », comme au § 13 (ligne « Licences ») ; la décision de l'IGN, citée entre guillemets au § 2.8, reste telle quelle. |

**Autres changements du même commit**

- `shrink.py` : la palette imposée et les étapes décrites au point 5 remplacent les « 32 couleurs que cette palette
  laisserait encore à plus de 10 unités » du § 13 ; `--check` dit aussi le nombre de couleurs ajoutées et le pire
  bloc. 613 s pour réduire les 38 images (472 s avant) ; `tools/p41-couches/README.md` le dit.
- 17,9 Mo pour les 38 PNG (17,8 Mo dans `bf6f066`, 54,3 Mo sans réduction).
- Le tableau du début, les lignes D2 et D9 du § 12, le point 1 du § 13 et la question 2 renvoient à ce paragraphe.
  La spec n'a pas changé.

**Ce qui reste**

- La capture actuelle de l'éditeur d'itinéraire avec BRouter, promise par la session principale (D15).
- La réponse de l'utilisateur à la question 16, avant que les images au SCAN 25 ne partent ailleurs.
- Le contre-essai de la session principale sur le commit qui porte ce paragraphe.

## 15. Reprise sur les réponses de l'utilisateur (2026-12-09)

La session principale a transmis mot pour mot les réponses de l'utilisateur aux questions 1 à 15 et aux licences des
cartes (question 16), avec ses notes aux questions 8, 9 et 10, puis la légende de la session relief ; `questions.md`
cite chaque réponse et dit ce qui en a été fait, image par image. Sa consigne : « Suite : aligne la spec et les
aperçus, dessine les trois notes, pousse, et termine rapport.md par « Conception prête, en attente des choix ». Pas de
code avant mon ordre. » Le code de l'application n'est pas touché. Dans ce rapport, les § 1, § 2.4, § 2.8, § 3, § 4.5,
§ 6, § 7 et § 11 sont mis à jour ; les § 10 à 14 restent tels quels, comme l'histoire des contre-essais.

### 15.1 Ce qui a changé

- **La spec** suit les réponses ; les variantes écartées en sortent (l'historique du dépôt les garde). Un seul calque
  « Réseau mobile », mode **Auto** d'office : la carte de l'ARCEP là où elle est enregistrée, le calcul ailleurs, et
  la fiche dit lequel est dessiné (réponses 1 et 14, spec § 4.1) ; bleus et hachures rouges (2) ; opérateur de la
  carte SIM (3) ; zones hors période en contour gris pointillé (4) ; mois en cours, réglable (5) ; alerte avec
  « Éviter » quand un itinéraire traverse une zone (6, § 5.4) ; hors des zones enregistrées, « Calculer ici » à la
  demande, avec le poids (7) ; groupe « Données ouvertes » (8, § 3.1) ; « sans réseau » pour le membre silencieux
  (11) ; alerte à l'entrée d'une zone en option, éteinte d'office (12) ; données du réseau préparées par GitHub (13,
  § 2.1) ; Biodiv'Sports publié en citant la source, sans accord demandé (15) : le crédit exact et les huit endroits
  où il s'affiche sont au § 5.5.
- **Les trois notes**, dessinées :
  - note 8, le **favori fourni « Couverture »** (spec § 3.7 ; images 14-favori-couverture-liste, -carte et
    -carte-sombre, et le tableau de son contenu sur la page) : OpenStreetMap, le réseau mobile, le risque d'avalanche,
    les zones de quiétude et l'ombre du soleil, avec leurs réglages et leurs conditions d'affichage ;
  - note 9, **une seule pastille « Légende »** sous les boîtes, qui ouvre le panneau « Légende » : une section par
    calque de données dessiné, dans l'ordre de la pile (spec § 3.6 ; images 15-legende et -sombre ; la pastille est
    sur toutes les cartes des aperçus, sauf les deux 09, § 15.4) ;
  - note 10, **la ligne du réseau seule** au point central, cliquable : « Réseau le plus proche », « Tous les
    opérateurs ici », « Réseau affiché… » (spec § 4.8 ; images 05-point-central-ligne et -options).
- **Trois questions nouvelles**, nées des notes 8 et 9 (`questions.md`, en tête) : l'heure de l'ombre du relief dans
  le favori (17 : en A, la proposition de la session relief, maintenant, au pas de 5 minutes ; en B, l'heure de
  l'outil gardée, avec « Maintenant » ; images 16) ; le mot « Couverture », déjà celui d'un interrupteur du panneau
  « Hors ligne… » (18 ; image 17-hors-ligne-zones-enregistrees) ; le bandeau du risque d'avalanche à côté de la
  pastille (19 ; images 18-bandeau-A et -B).
- **Les légendes des sessions voisines**, reprises telles quelles comme le demandait la session principale : celle du
  relief, `docs/specs/relief-soleil-vue.md` § 13 (commit `1997260` de sa branche) : « Ombre du relief à 13:00 » et
  « Soleil de face », la nuit « Soleil couché » seul, carrés `#9AA4B4` et `#F9D08D` ; celle de la pente,
  `slope-zone-maps.md` § 5.6 et § 5.12 (neuvième version, commit `abad527`) : les cases des niveaux 1 à 5
  (34 × 19 dp ; ceux du bulletin pleins et cerclés), « 3 au-dessus de 2200 m, 2 en dessous · surtout NW à E », la
  source avec la pente minimale, l'action « Bulletin ».
- **Le favori, calculé** (images 14, 15, 16 et 18) : Chamonix (capture `carte-position-eteinte.jpg`, OpenStreetMap à
  1:21 036), le 9 décembre 2026 à 13:00, heure de Paris (12:00 UTC) : soleil à l'azimut 188,7° et à 20,8° de hauteur ;
  ombre du relief sur 35,7 % de la carte, soleil de face sur 29,6 % ; à 13:55 (16-ombre-A) : azimut 201,8°, hauteur
  18,3°, 34,5 % et 14,5 %. Risque d'avalanche : pentes de 30° et plus sur 28,1 % de la carte, dont le relief va de
  1024 à 1716 m : toutes au niveau 2 du bulletin d'exemple (2 sous 2200 m), à 78 % sur les versants du bulletin et à
  30 % ailleurs. Relief : 35 tuiles Terrarium au zoom 13, 4,5 Mo. Réseau de Free : « bon » sur 98,1 % de la carte,
  « moyen » sur 1,9 %. Calcul : `terrain_layers.py`, aux règles des deux specs voisines (R). L'ombre est une image
  transparente à part (`assets/ombre-1300.png`, `ombre-1355.png`) que la page pose au-dessus des zones de quiétude,
  comme le favori (spec § 3.7, « L'ordre »).
- **Poids recalculés** (réponse 7) sur les écrans refaits : « Calculer ici », 37 tuiles et 5,3 Mo pour l'écran de
  Chamonix (04-fiche-reseau-calculer-ici), 31 tuiles et 4,4 Mo pour celui de L'Alpe d'Huez
  (05-point-central-pas-calcule), 36 tuiles et 5,1 Mo pour la vue « Rando Hiver » du Tour (R : `calc_weight`, tailles
  réelles des tuiles). Les « 35 tuiles, 5,0 Mo » du premier rapport (§ 4.5 avant la reprise, D7 du § 13) étaient ceux
  de l'écran de l'ancien aperçu 04, sur le SCAN 25, retiré ; ce compte avait été fait à part, il est maintenant dans
  `compose_captures.py`. La spec dit « ≈ 4 à 5 Mo ».
- **Aperçus** : 17 bandes et 39 PNG (38 avant) ; 14 nouveaux, 13 retirés, les 25 gardés tous refaits (choix retenu
  dans l'étiquette, pastille « Légende », textes), dont 9 sur des cartes libres (§ 15.2). Nouveaux :
  03-reseau-carte-A-montagne (réponses 2 et 9 ; sur la capture de « Rando Hiver » sur OpenStreetMap faite par la
  session principale, `osm-z14-ign-pentes-30.jpg` : au Tour, les quatre classes, « aucun » sur 14,0 % de l'écran),
  05-point-central-ligne et -options (note 10), 14-favori-couverture-liste, -carte et -carte-sombre (note 8),
  15-legende et -sombre (note 9), 16-ombre-A, -A-nuit et -B (question 17), 17-hors-ligne-zones-enregistrees (question
  18), 18-bandeau-A et -B (question 19). Retirés : les variantes écartées par les réponses (02-cartes-disponibles-B,
  03-reseau-carte-B et -C, 05-point-central-A et -B, 07-quietude-carte-B et -C, 09-itineraire-B et -C,
  11-membre-sans-reseau-B) et, au SCAN 25, 03-reseau-carte-A, 03-reseau-sans-legende et 12-alerte-entree (§ 15.2).
- **Réduction** des PNG : 14,8 Mo pour les 39 (17,9 Mo pour les 38 d'avant, 45,2 Mo sans réduction) ; `--check` : 0
  pixel changé dans les couleurs imposées des 39 images, pire bloc de 6 × 6 px à 5,9 (02-cartes-disponibles-A-sombre ;
  6 au plus visé) ; 423 s.
- **Reproduction** : relancés de zéro (tuiles d'altitude en cache ; 105 s pour les grilles des quatre vues, 20 s pour
  les fonds, puis rendu et réduction), les grilles, l'itinéraire, `figures.json`, les 15 fichiers d'`assets/`
  qu'écrivent les scripts (14 par `compose_captures.py`, la capture de P30 par `make_pages.py`), `index.html` et les
  39 PNG redonnent les mêmes octets, 39 PNG sur 39 identiques ; seul le temps de calcul noté dans les grilles change.
  Les cinq autres fichiers d'`assets/` n'ont pas été refaits : les trois images du calage ne se refont qu'avec
  `P41_CALIB` (§ 4.4), et aucun script ne produit les deux morceaux d'interface, `ui-fiche-calque.png` et
  `ui-conditions.png`, découpés à la main dans des captures retirées depuis (`make_pages.py` ne fait que les lire). Le
  premier essai avait pris l'extrait des antennes de Chamonix pour la vue de L'Alpe d'Huez, qui n'en a aucune : le
  mode d'emploi dit maintenant l'extrait de L'Alpe d'Huez (44,80 à 45,40° N, 5,70 à 6,50° E), et le fond que cet essai
  avait écrasé a été refait, identique à l'original. Corrigé après le contre-essai (§ 16) : ce paragraphe disait « les
  20 fichiers d'`assets/` ».
- **Captures** : `docs/previews/p41-captures` est celui de la branche de conception, à l'octet près (dernier
  changement : commit `4fde72b` ; identique au commit `bb88484`) : 15 captures au SCAN 25 retirées par la session
  principale, 10 ajoutées (« Cartes et calques » et cartes sur OpenStreetMap, « Rando Hiver » sur OpenStreetMap, fiche
  de « Rando été », « Hors ligne… », téléchargements, notification « Aller vers », panneau Traces) ; son `README.md`
  est le sien.

### 15.2 Les images au SCAN 25 (réponse 16 a)

Réponse de l'utilisateur, transmise par la session principale : « 1. les images avec le SCAN 25 : a, retirer, refaire
sur cartes libres ». Des 18 PNG qui montraient le SCAN 25 (inventaire du § 2.8 au commit `5f8a337`) :

- **9 refaits sur des cartes libres** : 04-fiche-reseau-A (sur la carte du favori « Couverture »),
  04-fiche-reseau-calculer-ici, 04-reseau-affiche, 04-reseau-affiche-arcep et 04-reseau-operateur (OpenStreetMap à
  Chamonix), 05-point-central-pas-calcule (OpenStreetMap à L'Alpe d'Huez), 07-quietude-carte-A et
  08-fiche-calque-quietude (OpenStreetMap à Chamonix), 08-zones-affichees (OpenStreetMap) ;
- **9 retirés** : 03-reseau-carte-A (remplacé par 03-reseau-carte-A-montagne), 03-reseau-carte-B et -C,
  05-point-central-A et -B, 07-quietude-carte-B et -C (variantes écartées par les réponses 2, 10 et 4),
  03-reseau-sans-legende (sans objet avec la pastille unique de la réponse 9) et 12-alerte-entree (à refaire sur une
  capture demandée, § 15.4 ; la page montre en attendant le bandeau réel de l'application, `alerte-bandeau.jpg`) ;
- **5 fonds composés d'`assets/` retirés** : `fiche-free-A.jpg`, `letour-free-A.jpg`, `letour-free-B.jpg`,
  `letour-free-C.jpg` et `reference-free-A.jpg` ;
- **les captures au SCAN 25** que la page montrait ou reprenait (`rando-hiver-z14-sans-snowbase.jpg`,
  `rando-hiver-z14-reference.jpg`, `fiche-ign-pentes.jpg`, `conditions-zoom-altitude-et-ou.jpg`) ont été retirées de
  `p41-captures` par la session principale ; les images « Aujourd'hui » des bandes concernées sont des captures sur
  OpenStreetMap.

**Vérifié** : les images qu'utilise la page existent toutes (20 fichiers d'`assets/`, 19 captures de `p41-captures`)
et aucune n'est l'une des 15 captures retirées ; les fonds composés d'`assets/` partent des captures de `p41-captures`
telles que la session principale les a gardées ; les crédits des 39 images ne nomment plus le SCAN 25 (§ 2.8) ; la
règle 11 du plan est tenue : « Rando Hiver » ne paraît que sur OpenStreetMap, SnowBase Map et Pistes Layer sont
inchangés.

### 15.3 À accorder entre les conceptions (pour la session principale)

1. **Un groupe ou deux dans « Cartes disponibles »**, posé à l'utilisateur en question 21 : le réseau mobile et les
   zones de quiétude vont dans « Données ouvertes » (réponse 8 a) ; seule la session de la pente range sa couche dans
   un groupe nouveau, « Calculées par ToolMap » (son § 5.6) ; la spec du relief n'a ni groupe de catalogue ni nom de
   calque (elle parle de l'outil « Soleil et vue », du « calque du soleil » et des entrées « Ombre du relief » et
   « Soleil de face »). Recommandé : A, un seul groupe « Données ouvertes » pour les quatre calques
   (02-cartes-disponibles-un-groupe), l'ombre au catalogue sous le nom proposé « Ombre du soleil » ; la réponse vaut
   pour les trois specs (spec § 3.1). Décidé depuis par la session principale (§ 17), pour les deux variantes : le
   risque garde sa ligne « Calculée sur le téléphone » (proposé ici, par la même règle : l'ombre, calculée aussi, a la
   même) ; la vignette du risque montre la couche seule sur le gris des vignettes (#E2ECEF en thème clair ; § 18) ;
   les groupes nouveaux viennent juste avant « Autres cartes », qui reste le dernier ; dans les aperçus, ce qui est
   nouveau se dit par les étiquettes et les légendes, pas par un fond de couleur. La pente refait son aperçu
   17-catalogue de la même façon. **Tranché le 2026-12-12** (choix 21 a, § 20) : un seul groupe ; la spec du relief
   l'a repris le même jour (le nom « Ombre du soleil » et sa ligne dans « Données ouvertes »), celle de la pente est à
   aligner.
2. **Le troisième favori fourni** : l'ADR-069 n'en admet que deux (« Rando été » et « Rando Hiver » depuis
   l'ADR-107) ; un ADR nouveau, à écrire par la session principale (§ 7, point 6), le remplace sur ce point. Le
   contenu du favori suit les specs voisines du 2026-12-09 (nom des calques, réglages par défaut, conditions
   d'affichage) : si elles changent, le tableau de la spec § 3.7 suit.
3. **L'ordre des calques**, posé à l'utilisateur en question 20 : l'ombre du soleil au-dessus de tout dans les deux
   variantes (réponse 9 b de l'utilisateur à la session relief) ; A, recommandé, les zones de quiétude au-dessus du
   risque d'avalanche, qui, à 78 %, cacherait leurs points et leurs bords (14-favori-couverture-carte) ; B, le risque
   au-dessus des zones, comme le § 5.13 de la spec de la pente (19-ordre-B). La réponse vaut pour les deux specs. Un
   calque ajouté après coup va en haut de la pile, sous les couches du relief (spec § 3.1). **Tranché le 2026-12-12**
   (réponse 20, § 20) : aucun ordre imposé ; celui du favori n'est qu'un ordre de départ, que l'utilisateur change
   comme celui de toute pile ; l'image 19-ordre-B est devenue 19-ordre-change.
4. **Question 19, avec p41-pente-zone** : sa spec (§ 5.12) laisse à cette conception ce que devient la pastille à côté
   de son bandeau ; la réponse de l'utilisateur vaut pour les deux specs. **Tranché le 2026-12-12** (choix 19 a,
   § 20) : le risque dans la légende ; quand la pastille est là, le bandeau ne se montre pas.
5. **Question 17, avec p41-relief** : la recommandation A est la proposition de sa spec (§ 13) ; la réponse vaut pour
   les deux specs. Le nom « Ombre du soleil », pris à la note 9 de l'utilisateur, est proposé pour le calque du
   soleil : à accorder avec elle (question 21 pour sa place au catalogue). **Tranché le 2026-12-12** (choix 17 a,
   § 20) : l'ombre de maintenant, la proposition de sa spec ; sa spec a repris le même jour le nom « Ombre du soleil »
   et sa ligne dans « Données ouvertes » (choix 21 a).
6. **Les crédits de la carte du favori**, « © OSM · ANFR · Météo-France · Mapzen · Biodiv'Sports » (aperçus 14) : les
   noms courts des calques voisins (« Météo-France » pour le risque d'avalanche, « Mapzen » pour l'ombre, d'après le
   relief qu'elle utilise) sont pris ici ; à confirmer par leurs specs. Ils suivent la pile, du bas vers le haut
   (`Credits.short`, `MapScreen`), et nomment chaque source une fois : le risque nomme Météo-France et le relief
   Mapzen de ses pentes, l'ombre le même relief ; le risque monté au-dessus des zones par l'utilisateur, « © OSM ·
   ANFR · Biodiv'Sports · Météo-France · Mapzen » (19-ordre-change).

### 15.4 Captures demandées à la session principale

1. **L'éditeur d'itinéraire avec BRouter, sur OpenStreetMap, à Chamonix** (le panneau des chiffres de l'itinéraire et
   la carte au-dessus), pour refaire 09-itineraire-A et -A-evite avec la pastille « Légende » sous les chiffres
   (réponse 9) : elles gardent les deux pastilles d'avant la réponse (D15 demandait déjà une capture actuelle de
   l'éditeur).
2. **Un enregistrement ou un suivi qui entre dans une zone, sur OpenStreetMap** : le bandeau d'alerte de l'application
   (comme `alerte-bandeau.jpg`) au-dessus d'une carte libre, pour refaire l'aperçu 12 (réponse 12 a : l'option est
   éteinte d'office ; le texte du bandeau est dans la spec § 5.4).

La capture de montagne sur une carte libre n'est plus à demander : celle du Tour, `osm-z14-ign-pentes-30.jpg` (commit
`4fde72b`), sert à 03-reseau-carte-A-montagne.

### 15.5 Licences des cartes, points 2 et 3

- Point 2, « le SCAN 25 dans l’application : pas de choix — les clés sont ouvert depuis 2025, revérifie » : la session
  principale l'a revérifié elle-même (son journal, commit `bddb976` de la branche de conception) : aucune source
  officielle ne dit ces clés ouvertes depuis 2025, et la question est reposée à l'utilisateur. Cette conception n'y
  ajoute rien (pages de l'IGN fermées à la session, § 8). Pour les images, la réponse 16 a vaut quelle que soit la
  suite : aucune ne montre plus le SCAN 25.
- Point 3, « OpenSnowMap : pas de choix — ne change rien » : SnowBase Map et Pistes Layer restent, dans les images
  (03-reseau-carte-A-montagne, vignettes de 02) comme dans l'application ; la remarque du § 2.8 sur la carte de base
  d'OpenSnowMap reste un signalement, sans suite ici.

## 16. Contre-essai de la reprise (commit `d006d20`), et ce qui en a été fait

La session principale a refait l'essai sur le commit `d006d20` : réponses citées mot pour mot (sauf les apostrophes),
couleurs et réglages accordés aux sessions voisines, crédits sur chaque image, aucune carte de la clé `ign_scan_ws`,
rien de privé. Elle a demandé six reprises, deux questions de plus, trois écrans présentés « à valider » et la fusion
de la branche de conception, avec cette consigne : « Suite : corrige, fusionne, pousse, et termine rapport.md par
« Conception prête, en attente des choix ». Pas de code avant mon ordre. » Le code de l'application n'est pas touché.
Dans ce rapport, le tableau du début, les § 1, § 2.8, § 6, § 11, § 15.1 (reproduction), § 15.3 et § 15.5 sont mis à
jour.

| Point | Ce qui a été fait |
|---|---|
| 1. Ordre des calques | Question 20 de `questions.md` : **A** (recommandé), les zones de quiétude au-dessus du risque d'avalanche, qui, à 78 %, cacherait leurs points et leurs bords (14-favori-couverture-carte) ; **B**, le risque au-dessus des zones, l'ordre du § 5.13 de la spec de la pente (19-ordre-B, nouveau, sur le même calcul : le risque seul, transparent, `assets/risque-avalanche.png`, posé au-dessus des zones) ; l'ombre au-dessus de tout dans les deux cas. L'ordre est dit « proposé » dans la réponse 8, la bande 2, les légendes des images 14 et 15, les textes des bandes des images 16 et 18 et la spec § 3.7 (« L'ordre »). Spec § 3.1 : un calque ajouté va « en haut de la pile, sous les couches du relief ». Trouvé en dessinant B : la ligne des crédits de la carte suit la pile, du bas vers le haut (`Credits.short` sur les calques visibles de la pile, `MapScreen`) ; 19-ordre-B dit donc « © OSM · ANFR · Biodiv'Sports · Météo-France · Mapzen », là où A dit « © OSM · ANFR · Météo-France · Mapzen · Biodiv'Sports » ; la spec § 3.1, la question 20 et le § 15.3 le disent. |
| 2. Groupe et nom prêtés au relief | Seule la pente a le groupe « Calculées par ToolMap » (son § 5.6) : la spec § 3.1, la question 17 et le § 15.3 ne le prêtent plus au relief, dont la spec n'a ni groupe de catalogue ni nom de calque (elle parle de l'outil « Soleil et vue », du « calque du soleil » et des entrées « Ombre du relief » et « Soleil de face »). « Ombre du soleil », le mot de la note 9 de l'utilisateur, est dit « nom proposé », à accorder avec le relief (spec § 3.6 et § 3.7, questions 17 et 21 ; § 2.8 et § 15.3 ici). Question 21, « un groupe ou deux » dans « Cartes disponibles ▸ Calques » : **A** (recommandé), un seul groupe « Données ouvertes » pour le réseau, les zones, le risque et l'ombre (02-cartes-disponibles-un-groupe, nouveau ; sous le titre, toutes leurs sources puis « dessinées par ToolMap ») ; **B**, deux groupes, « Données ouvertes » (02-cartes-disponibles-A) et « Calculées par ToolMap » (17-catalogue de la pente ; l'ombre, sous le risque, n'est pas dessinée). Pourquoi A : un groupe de moins à ouvrir ; quatre calques que ToolMap dessine de la même façon à partir de données ouvertes, le mot de la réponse 8 a que l'en-tête dit déjà ; et le mot de l'utilisateur sur le relief (N3), « il faudra travail sur les menus pour ne pas encombré les options ». L'ombre est au catalogue, et c'est une proposition de cette conception : une ligne « Ombre du soleil », pour la remettre dans une pile d'où on l'a ôtée. |
| 3. Trois écrans nouveaux | Réponses 8, 9 et 10 de `questions.md` (« À valider ») et bandes 2, 3 et 6 de la page : chacun marqué « écran nouveau, à valider », à côté de son état d'aujourd'hui (`cartes-et-calques-calque-masque.jpg`, `carte-position-eteinte.jpg`, `menu-point-central.jpg`), avec les choix faits pour le dessiner, à valider aussi : le fond OpenStreetMap du favori et la règle « toutes les nouveautés » (une conception future ajoute son calque au favori ; un favori modifié garde ses changements) ; la pastille sous les boîtes, et « un calque caché n'a pas de section » ; la ligne dans le bloc du haut et l'option « Tous les opérateurs ici ». Questions 17 et 19 : une phrase dit pourquoi il n'y a pas d'image « Aujourd'hui » (rien de ce qu'elles montrent n'existe encore dans l'application) et renvoie à la carte d'aujourd'hui, `carte-position-eteinte.jpg`. Spec § 3.6, § 3.7 et § 4.8 : « Écran nouveau, à valider ». |
| 4. Apostrophes | Les citations de l'utilisateur gardent ses « ’ » : réponses 3 (« d’office »), 12 (« l’entrée d’une zone », « éteinte d’office »), 14 (« l’ajout »), 15 (« Biodiv’Sports »), licences, point 2 (« dans l’application », ici au § 15.5) ; ailleurs, les documents gardent l'apostrophe droite. Vérifié par un script (hors dépôt) qui compare au texte transmis par la session principale chaque citation de `questions.md`, de la spec et de ce rapport qui porte une apostrophe : 19 citations, toutes justes. |
| 5. Les deux morceaux d'interface | `ui-conditions.png` : les coins droits du bouton ⇄ (x 1011 à 1023, y 996 à 1098) gardaient le bleu de la carte retirée ; repeints sur le reflet de ses coins gauches, couleur et alpha (§ 17), ils sont, comme eux, transparents hors de l'arrondi. En les reprenant, les bords des deux morceaux (`ui-fiche-calque.png` aussi) gardaient un liseré teinté par la carte : sur 3 px depuis la partie transparente, chaque pixel prend la couleur de l'interface à l'intérieur, et l'ombre de la feuille (alpha sous 30) le noir ; l'alpha ne change pas. 11 676 pixels de bord et 5 436 pixels d'ombre dans `ui-fiche-calque.png`, 10 354 et 3 578 dans `ui-conditions.png`. Aucun script ne produit ces deux fichiers : découpés à la main le 2026-12-09 (commit `daf5a35`) dans `fiche-ign-pentes.jpg` et `conditions-zoom-altitude-et-ou.jpg`, deux captures retirées depuis (§ 15.2), la carte rendue transparente ; `make_pages.py` ne fait que les lire. C'est écrit au README et au § 15.1, dont la phrase « les 20 fichiers d'`assets/` redonnent les mêmes octets » est corrigée. |
| 6. Retouches | a) La vignette du favori est celle de la plus haute carte de sa pile qui n'est pas un calque (`coverOf`), ici OpenStreetMap : légende de 14-favori-couverture-liste, note 8 de `questions.md`, spec § 3.7. b) Question 18, A : l'aide de « Cartes et calques », « Couverture, montre sur la carte les zones enregistrées », change aussi (« Zones enregistrées, les montre sur la carte ») : question, légende de 17-hors-ligne-zones-enregistrees, spec § 3.7. c) 02-cartes-disponibles-A : l'en-tête dit « Fond : OpenStreetMap », comme la version sombre. d) 16-ombre-A-nuit : la légende dit le bulletin du « 9 déc. à 16:00 », paru pour le 10. e) Sous chaque question de `questions.md`, une ligne « Non retenu » nomme les variantes écartées (leurs images sont au commit `5f8a337`). |

**Fusion** : `git merge origin/conception/groupes-hierarchiques` (commit `bb88484` de la branche de conception),
commit `b49f003`, sans conflit. Elle retire 65 images aux cartes de la clé `ign_scan_ws` et remplace les 44 pages qui
les intégraient (`docs/previews/IMAGES-RETIREES.md`, choix 1 a) ; elle apporte aussi les changements de la branche de
conception au journal, au plan, aux décisions, à `CLAUDE.md`, au plan des propositions, à la spec du moteur natif, à
la CI et aux scripts de l'émulateur et du build, tels quels. Aucun fichier de cette conception n'y est touché
(`docs/previews/p41-couches/`, `docs/specs/calques-donnees.md`, `tools/p41-couches/`), ni
`docs/previews/p41-captures`, ni `version.properties` ; le marqueur `.conception-privee` reste. Après la fusion, les
40 images qu'utilise la page existent toutes (21 fichiers d'`assets/`, 19 captures de `p41-captures`), et aucune n'est
une image retirée.

**Rendu** : 17 bandes, 41 PNG (02-cartes-disponibles-un-groupe et 19-ordre-B en plus), 48,1 Mo à la sortie du
navigateur, 15,7 Mo après réduction ; `--check` : 0 pixel changé dans les couleurs imposées des 41 images, pire bloc
de 6 × 6 px à 6,0 (02-cartes-disponibles-A-sombre ; 6 au plus visé) ; rendu 8 s, réduction 379 s. Les 39 PNG d'avant
ont tous changé d'octets. 17 ont changé de contenu : 02-cartes-disponibles-A, 14-favori-couverture-liste et -carte,
15-legende, 05-point-central-ligne et -options, 16-ombre-A-nuit et 17-hors-ligne-zones-enregistrees (textes,
étiquettes « à valider », en-tête, bulletin), et les images qui posent les deux morceaux d'interface nettoyés
(04-fiche-reseau-A, 04-fiche-reseau-calculer-ici, 04-reseau-affiche, -affiche-arcep et -operateur,
08-fiche-calque-quietude, 08-zones-affichees, 15-legende, les trois 16). Les 22 autres montrent la même chose qu'au
commit `d006d20` (même HTML, aux numéros des découpes SVG près, mêmes fichiers) : seule leur place dans la page a
changé, plus bas, sous ce qui a été ajouté, et leur haut tombe à une autre fraction de pixel (06-fiche-antenne : à
15 681,30 px CSS avant, à 19 463,91 px maintenant, même hauteur) ; le lissage des lettres et l'arrondi de la hauteur
de l'image en dépendent (2 px de plus pour 06-fiche-antenne et 11-membre-sans-reseau). Vérifié : la page du commit
`d006d20`, rendue aujourd'hui avec ses deux morceaux d'interface d'alors, redonne ses PNG à l'octet près (cinq images
essayées).

**Reproduction** : relancés de zéro après la fusion (tuiles d'altitude en cache ; 90 s pour les grilles des quatre
vues, 15 s pour les fonds, puis la page, le rendu et la réduction, 408 s en tout), les grilles, l'itinéraire,
`figures.json`, les 16 fichiers d'`assets/` qu'écrivent les scripts (15 par `compose_captures.py`, la capture de P30
par `make_pages.py`), `index.html` et les 41 PNG redonnent les mêmes octets, 41 PNG sur 41 identiques ; seul le temps
de calcul noté dans les grilles change. Les trois images du calage (`P41_CALIB`) et les deux morceaux d'interface ne
sont pas refaits.

**Rien de privé** : aucune adresse, aucun nom d'utilisateur ni chemin du poste dans les fichiers changés (rapport,
questions, spec, mode d'emploi, page et scripts) ; aucune métadonnée dans les 41 PNG ni dans les 21 fichiers
d'`assets/` ; les positions montrées sont celles, simulées, des captures de l'émulateur (Chamonix, l'Aiguille du Midi,
L'Alpe d'Huez, Le Tour).

**Ce qui reste** : au § 17.

## 17. Contre-essai des corrections (commits `4fd2120`, `b49f003` et `ba78b59`), et ce qui en a été fait

La session principale a refait l'essai sur les trois commits du § 16. Corrigés selon elle : les points 1 à 4 et 6 a à
e ; la fusion, « aucune des images IGN retirées n'est revenue » ; le bleu du ⇄ de `ui-conditions.png`, « repeint au
lieu d'être transparent, mais il ne reste plus de frange sur les images, ça suffit ». Les questions 20 et 21 sont,
selon elle, bien posées. Elle a relevé cinq défauts et tranché les points communs avec la session de la pente (la
ligne du risque au catalogue, sa vignette, la place des groupes nouveaux, le marquage du nouveau), avec cette
consigne : « Suite : corrige, pousse, et termine rapport.md par « Conception prête, en attente des choix ». Pas de
code avant mon ordre. » Le code de l'application n'est pas touché. Dans ce rapport sont mis à jour le début (en-tête
et tableau), le § 1 (points 5 et 7), le § 15.3 (point 1) et le § 16 (point 5 ; sa liste « Ce qui reste » passe ici).

| Point | Ce qui a été fait |
|---|---|
| 1. La ligne du risque (02-cartes-disponibles-un-groupe) | Tranché par la session principale : « Risque d'avalanche » garde sa troisième ligne, « Calculée sur le téléphone », dans les deux variantes de la question 21 (spec de la pente, § 5.6 : « la ligne de la couche ne change pas » ; son 17-catalogue). Dans l'application, une ligne de calque a trois lignes, nom, zooms et poids sur l'appareil (`MapRow` : la troisième dès que des tuiles sont stockées) ; une couche calculée n'a pas de poids, et cette phrase en tient lieu. Refait : la ligne du risque dit son nom, « Zooms 0 à 20 » et « Calculée sur le téléphone ». Proposé ici, par la même règle : l'ombre du soleil, calculée elle aussi, a la même ligne (à accorder avec le relief, comme son nom). Le réseau et les zones, qui stockent des données, gardent deux lignes tant que rien n'est stocké. Écrit dans la légende de l'image, à la question 21, dans la spec (§ 3.1, deux points nouveaux : « La ligne d'une couche calculée » et « Accords avec la pente ») et au § 15.3. |
| 2. Le bouton sur « Ombre du soleil » | La liste de 02-cartes-disponibles-un-groupe est défilée d'une ligne, 202 px (une ligne de trois lignes de texte, 199 px, et son trait) : « Cartes OpenStreetMap » est passé sous les onglets « Fonds de carte » et « Calques », « Ombre du soleil » est entière et sa carte finit 6 px au-dessus du bouton « Ajouter une carte » ; « Autres cartes » passe dessous (son titre à gauche du bouton ; le haut de la ligne Traces_ski_yeti_api au bord de la barre de gestes, d'où sa vignette, ajoutée aux crédits). La liste est découpée comme dans l'application (`AvailableMapsScreen`, `LazyColumn`) : sous les onglets, à y 400 (12 dp, leurs 48 dp et 4 dp sous la barre de l'application), et au-dessus de la barre de gestes, à y 2337 ; le bouton flottant reste par-dessus. La légende le dit. |
| 3. Nom de fichier coupé (14-favori-couverture-carte) | La rangée des étiquettes passe à la ligne quand elle ne tient pas (`flex-wrap`) : le nom du fichier va seul sur une deuxième ligne, à droite, entier. Vérifié sur les 62 figures de la page (41 images et 21 captures) par un script hors dépôt, qui mesure chaque rangée dans le navigateur : plus aucune étiquette ni aucun nom ne dépasse le cadre. Six rangées passent sur deux lignes, celles qui dépassaient : 14-favori-couverture-carte (de 101 px), 05-point-central-pas-calcule (de 20 px avant même l'étiquette du point 5), 02-cartes-disponibles-un-groupe (3 px), 04-reseau-affiche-arcep (1,4 px, dans la marge) et, sur la page seulement, les captures `enregistrer-zone-cartes-depliees-sombre.jpg` (29 px) et `cartes-disponibles-calques-sombre.jpg` (moins d'un pixel). |
| 4. Crédits répétés (02-cartes-disponibles-un-groupe) | « « Risque d'avalanche » : bulletin d'exemple des aperçus de p41-pente-zone (…) » et « « Ombre du soleil » : le 9 décembre 2026 à 13:00, calculée sur le relief Mapzen (…) », sans le nom de la couche une deuxième fois. Les douze autres images qui créditent le risque et l'ombre les nomment dans une liste de calques (« Calques : réseau calculé (…) ; risque d'avalanche : bulletin… ; ombre du soleil du 9 décembre… ») : rien n'y est répété (vérifié par un script sur les crédits de la page). |
| 5. « Note 10 · à valider » (05-point-central-pas-calcule) | Ajoutée devant « Choix 7 a · pas encore calculé » ; le nom du fichier passe à la ligne, entier. Les trois images que `questions.md` range sous la note 10 portent maintenant l'étiquette de la note (05-point-central-options : « Note 10 · options · à valider »). |

**Accords avec la pente** (tranchés par la session principale ; la pente reçoit les mêmes) :
- la ligne du risque dit son nom, « Zooms 0 à 20 » et « Calculée sur le téléphone » : fait (point 1) ;
- la vignette du risque est celle de l'application, la couche seule sur le gris que l'application pose sous chaque
  vignette (#E2ECEF en thème clair) : corrigé après le contre-essai suivant (§ 18). Ce point disait à tort que c'était
  déjà le cas, `vignette-avalanche.png` étant le risque sur du blanc, et qu'elle ne paraissait que dans
  02-cartes-disponibles-un-groupe : elle paraît aussi dans 14-favori-couverture-liste ;
- les groupes nouveaux viennent juste avant « Autres cartes », qui reste le dernier : déjà le cas dans les images 02 ;
  la spec (§ 3.1) le dit maintenant (après les cartes IGN et, quand ils sont là, « Cartes multi-zoom », « Mes cartes »
  et « Cartes locales », absents des captures) ;
- ce qui est nouveau se dit par les étiquettes et les légendes, pas par un fond de couleur : déjà le cas.

**Chemin et page des choix** : l'image de la pente est `docs/previews/p41-pente-zone/17-catalogue.png`, sur la branche
`claude/modest-albattani-z1ltvt` (vérifié sur son commit `0659e0e`), écrit ainsi à la question 21. En tête de
`questions.md`, une phrase dit que ces questions portent « Couches » devant leur numéro sur la page des choix (la
pente a aussi des questions 17 à 19), puis viennent les notes 8, 9 et 10 à valider.

**« Cartes disponibles » mesuré de nouveau** (trouvé en dessinant la troisième ligne) : les images 02 plaçaient les
lignes d'après leurs textes, pas d'après les bords des cartes. Mesuré sur les deux captures et dans le code (`MapRow`,
`GroupHeader`) : une ligne de trois lignes de texte fait 199 px (10 dp, 26 px, en haut et en bas ; 63 + 42 + 42 px de
texte), une ligne d'un titre et de ses zooms 178 px (la vignette, 126 px, en fixe la hauteur), d'un titre sur deux
lignes et de ses zooms 220 px, le trait 3 px ; l'en-tête d'un groupe à une ligne de crédit, 148 px du bas de la carte
du dessus au haut de la sienne. Les images avaient 193 et 214 px, et prenaient « Autres cartes » trop haut et trop
court : la carte IGN perdait 5 px de son bas (4 en sombre), ses coins arrondis coupés, celle de « Autres cartes » 6 px
du sien (5 en sombre), et le bas de la carte IGN, recopié avec « Autres cartes », doublait le bas de la carte
nouvelle. Refaits : 02-cartes-disponibles-A, -A-sombre et -un-groupe ; la carte nouvelle monte de 5 px, la ligne des
zones gagne 6 px, et dans chaque ligne la vignette, les textes, l'interrupteur et ⋮ sont placés comme dans la ligne
SnowBase Map de la capture (titre 71 px sous le haut de la ligne, puis 48 et 42 px ; ⋮ centré à y 701 dans les deux
thèmes, 1 px plus haut qu'avant en sombre). Au-dessus de la carte nouvelle, 02-cartes-disponibles-A et -A-sombre sont
les mêmes qu'avant, à 1 niveau de couleur près sur une colonne ou une rangée de pixels (le bord de la liste découpée).

**Le ⇄ de `ui-conditions.png`** : vérifié de nouveau, ses coins droits ont, au pixel près, l'alpha du reflet de ses
coins gauches (0 hors de l'arrondi, le même bord adouci) et les mêmes couleurs de bord : ils ont été repeints sur ce
reflet, alpha compris. Le point 5 du § 16 le dit maintenant.

**Rendu** : 17 bandes, 41 PNG, 48,1 Mo à la sortie du navigateur, 15,7 Mo après réduction ; `--check` : 0 pixel changé
dans les couleurs imposées des 41 images, pire bloc de 6 × 6 px à 5,9 (02-cartes-disponibles-un-groupe ; 6 au plus
visé) ; rendu 8 s, réduction 387 s. Les 41 PNG ont changé d'octets. Six ont changé de contenu :
02-cartes-disponibles-A et -A-sombre (lignes mesurées), 02-cartes-disponibles-un-groupe (troisième ligne, liste
défilée, légende et crédits), 05-point-central-pas-calcule (étiquette de la note 10, nom du fichier à la ligne) et,
par la seule règle nouvelle de la rangée des étiquettes, 14-favori-couverture-carte et 04-reseau-affiche-arcep (nom du
fichier à la ligne). Les 35 autres ont le même HTML qu'au commit `ba78b59` et la même hauteur CSS : seule leur place
dans la page a changé (06-fiche-antenne : de 19 463,91 à 19 629,39 px CSS), d'où le lissage des lettres et, pour 19
d'entre elles, une image plus haute ou plus basse de 2 px (l'arrondi de la découpe). Vérifié comme au § 16 : la page
du commit `ba78b59`, rendue aujourd'hui, redonne ses PNG à l'octet près (cinq images essayées).

**Reproduction** : relancés de zéro (tuiles d'altitude en cache ; 113 s pour les grilles des quatre vues, 16 s pour
les fonds, puis la page, le rendu et la réduction, 425 s en tout), les grilles, l'itinéraire, `figures.json`, les 16
fichiers d'`assets/` qu'écrivent les scripts (15 par `compose_captures.py`, la capture de P30 par `make_pages.py`),
`index.html` et les 41 PNG redonnent les mêmes octets ; seul le temps de calcul noté dans les grilles change. Les
trois images du calage (`P41_CALIB`) et les deux morceaux d'interface ne sont pas refaits.

**Rien de privé** : aucune adresse, aucun nom d'utilisateur ni chemin du poste dans les fichiers changés (rapport,
questions, spec, mode d'emploi, page et script) ; aucune métadonnée dans les 41 PNG ; les positions montrées sont
celles, simulées, des captures de l'émulateur.

**Ce qui reste** : au § 18.

## 18. Contre-essai de `98bb618`, et ce qui en a été fait

La session principale a refait l'essai sur `98bb618`. Corrigés selon elle : les cinq défauts du § 17 et trois des
quatre accords avec la pente (la ligne du risque, la place des groupes, le marquage) ; les étiquettes sont entières ;
« 02-A et 17-catalogue de la pente ne diffèrent plus que par le groupe ». Restaient la vignette et, en mineur, des
étiquettes sans numéro de question, avec cette consigne : « Suite : corrige, pousse, et termine rapport.md par
« Conception prête, en attente des choix ». Pas de code avant mon ordre. » Le code de l'application n'est pas touché.
Dans ce rapport sont mis à jour le début (en-tête et tableau), le § 1 (points 5 et 7), le § 15.3 (point 1) et le § 17
(son point sur la vignette, qui était faux, et sa liste « Ce qui reste », qui passe ici).

| Point | Ce qui a été fait |
|---|---|
| 1. La vignette du risque et celle de l'ombre | Dans l'application, une vignette est une tuile du calque, recadrée dans son carré et posée sur un gris (`MapThumbnail`, `MapsCommon.kt` : fond `MaterialTheme.toolMap.tile`, #E2ECEF en thème clair et #213842 en sombre, `Theme.kt` ; coins de 8 dp) ; ce gris se voit là où le calque ne dessine rien. Les deux vignettes étaient posées sur du blanc (55 % des pixels de celle du risque étaient blancs, 8 % de celle de l'ombre presque blancs) : `compose_captures.py` les pose maintenant sur #E2ECEF. Elles ne paraissent qu'en thème clair, dans 02-cartes-disponibles-un-groupe et 14-favori-couverture-liste ; 02-cartes-disponibles-A et -A-sombre ne montrent que le réseau et les zones (point 2). |
| 2. Les vignettes du réseau et des zones | Le réseau : sa tuile est faite des couleurs de ses quatre classes, qui couvrent tout le carré (aucun pixel de fond dans `vignette-reseau.png`) ; le gris ne s'y voit donc pas, et sa vignette est la même dans les deux thèmes : rien à changer, comme le disent maintenant le script et la spec. Les zones : déjà sur le gris, prélevé sur la capture JPEG (#E2ECEE en clair, #213742 en sombre, sous Traces_ski_yeti_api) ; maintenant les valeurs du code, #E2ECEF et #213842 (un niveau de plus sur une composante) : 02-cartes-disponibles-A, -A-sombre et -un-groupe, 08-fiche-calque-quietude et 14-favori-couverture-liste. 02-cartes-disponibles-A et -A-sombre, qui n'ont pas d'autre vignette nouvelle, ne changent que de ce niveau, dans le carré de la vignette des zones (vérifié pixel par pixel). |
| 3. Les vignettes de la pile (14-favori-couverture-liste) | Trouvé en refaisant ses vignettes : elles étaient posées à 82 px, coins de 13 px, par-dessus l'anneau turquoise de la ligne OpenStreetMap de la capture ; elles mangeaient les coins intérieurs de l'anneau, plus fin aux coins que celui d'OpenStreetMap, et celle des zones, aux coins de 21 px, laissait des coins blancs. Mesuré sur la capture et dans le code (`StackRows.kt` : `MapThumbnail` de 32 dp dans une marge de 2 dp, sous un anneau de 2 dp de la couleur d'accent #14918C, forme `extraSmall` de 12 dp, dessiné par-dessus l'image) : l'anneau va de 158 à 252 et de 1743 à 1837 (94 px), l'image fait 84 px depuis 163 et 1748, ses coins de 8 dp cachés par l'anneau. Refait ainsi : l'anneau et l'image d'OpenStreetMap effacés, la vignette du calque à 84 px, puis l'anneau dessiné par-dessus. Mesuré sur le rendu, le bord haut de l'anneau est à 26,53 px du haut de sa ligne, contre 26,52 sur la capture ; sur les quatre lignes refaites, l'anneau a la même place et la même taille. |
| 4. Les étiquettes sans numéro de question | « Q 17 · A · recommandé », « Q 17 · A · la nuit » et « Q 17 · B » (16-ombre-A, -A-nuit et -B ; la nuit manquait aussi à la liste), « Q 18 · A · recommandé » (17-hors-ligne-zones-enregistrees : le nom du fichier passe à la ligne), « Q 19 · A · recommandé » et « Q 19 · B » (18-bandeau-A et -B). Vérifié sur les 62 figures de la page (41 aperçus, 21 captures) : aucune étiquette ni aucun nom ne dépasse ; sept rangées tiennent sur deux lignes. |
| 5. Les textes | Spec § 3.1 (« Accords avec la pente ») : le gris des vignettes au lieu de « le risque sur blanc », et ce qu'il en est des trois autres calques. § 17 : son point sur la vignette était faux deux fois (l'application pose la vignette sur #E2ECEF, pas sur le blanc de la ligne ; elle paraît aussi dans 14-favori-couverture-liste) ; corrigé, avec un renvoi ici. § 15.3 et `questions.md` (question 21) : « sur le gris des vignettes ». Mode d'emploi : ce que font les vignettes. |

**Rendu** : 17 bandes, 41 PNG, 48,1 Mo à la sortie du navigateur, 15,7 Mo après réduction ; `--check` : 0 pixel changé
dans les couleurs imposées des 41 images, pire bloc de 6 × 6 px à 6,0 (02-cartes-disponibles-A-sombre ; 6 au plus
visé) ; rendu 7 s, réduction 368 s. Ont changé 11 des 41 PNG, chacun là seulement où il le devait (la page du commit
`98bb618`, rendue aujourd'hui, comparée pixel par pixel à la nouvelle, avant réduction) : 02-cartes-disponibles-A et
-A-sombre, la vignette des zones seule, d'un niveau ; 02-cartes-disponibles-un-groupe, les vignettes des zones (d'un
niveau), du risque et de l'ombre ; 08-fiche-calque-quietude, la vignette des zones, d'un niveau ;
14-favori-couverture-liste, les quatre vignettes de la pile et leur anneau ; 16-ombre-A, -A-nuit et -B, l'étiquette ;
17-hors-ligne-zones-enregistrees, l'étiquette, sur deux lignes maintenant (l'image a 30 px CSS de plus) ; 18-bandeau-A
et -B, l'étiquette et, l'image étant 30 px CSS plus bas dans la page, un peu du lissage des bords et des lettres. Les
30 autres ont le même HTML qu'au commit `98bb618` et la même place dans la page : leurs PNG sont les mêmes à l'octet
près.

**Reproduction** : relancés de zéro (tuiles d'altitude en cache ; 87 s pour les grilles des quatre vues, 15 s pour
l'itinéraire et les fonds, puis la page, le rendu et la réduction, 359 s en tout), les grilles, l'itinéraire,
`figures.json`, les 16 fichiers d'`assets/` qu'écrivent les scripts (15 par `compose_captures.py`, dont les deux
vignettes refaites, la capture de P30 par `make_pages.py`), `index.html` et les 41 PNG redonnent les mêmes octets ;
seul le temps de calcul noté dans les grilles change. Les trois images du calage (`P41_CALIB`) et les deux morceaux
d'interface ne sont pas refaits.

**Rien de privé** : aucune adresse, aucun nom d'utilisateur ni chemin du poste dans les fichiers changés (rapport,
questions, spec, mode d'emploi, page et scripts) ; aucune métadonnée dans les 41 PNG ni dans les deux vignettes
refaites ; les positions montrées sont celles, simulées, des captures de l'émulateur.

**Ce qui reste** : au § 19.

## 19. Contre-essai de `c173902`, et ce qui en a été fait

La session principale a refait l'essai sur `c173902` : « Les vignettes sont sur #E2ECEF, et la spec, le rapport et les
étiquettes Q 17 à Q 19 sont faits, sans régression. » Restait une phrase de `questions.md`, la variante B de la
question 21, qui disait « l'ombre (non dessinée) » : « Or le 17-catalogue de la pente (2dc31bc) la dessine maintenant,
sur trois lignes avec « Calculée sur le téléphone ». » Sa consigne : « Corrige la phrase. Ensuite c'est conforme : tes
questions 17 à 21 et tes notes 8 à 10 iront sur la prochaine page de choix. Ne change plus rien avant les réponses de
l'utilisateur. Pas de code avant mon ordre. » Le code de l'application n'est pas touché ; dans ce rapport sont mis à
jour l'en-tête, le tableau du début (la page) et le § 1 (point 5).

- `questions.md`, variante B de la question 21 : « Calculées par ToolMap » pour le risque et, sous lui, l'ombre,
  chacun sur trois lignes avec « Calculée sur le téléphone » (image `17-catalogue` de p41-pente-zone). Vérifié sur
  l'image de la pente à `2dc31bc` : sous « Risque d'avalanche », « Ombre du soleil », « Zooms 0 à 20 » et « Calculée
  sur le téléphone ».
- La même affirmation, au conditionnel, dans le texte de la bande 2 de la page (« où l'ombre viendrait sous le
  risque ») : maintenant « où l'ombre est sous le risque » (`make_pages.py`). La page refaite ne change qu'à ce
  paragraphe ; les 41 figures gardent leur place, et leurs rendus bruts sont, à l'octet près, ceux du § 18 : les PNG
  ne changent pas.
- Le § 16 (point 2 de son tableau) dit aussi que l'ombre n'est pas dessinée dans 17-catalogue : c'était vrai quand il
  a été écrit (le 17-catalogue de la pente montrait le risque seul jusqu'à sa version `5ed6365`) ; la pente dessine
  l'ombre depuis sa version `536bb5b`, sur deux lignes, et sur trois depuis `2dc31bc`. Laissé tel quel, comme le reste
  du compte rendu de ce contre-essai.

Commit en `[skip ci]`, comme demandé : aucune image ne change.

**Ce qui reste** : au § 20.

## 20. Reprise sur les réponses de la 4e page de choix (2026-12-12)

La session principale a transmis le 2026-12-12 les réponses de l'utilisateur à la 4e page de choix, mot pour mot ;
`questions.md` les cite chacune (section « Vos réponses du 2026-12-12 », avec ce qui en a été fait et les variantes
non retenues). Pour la question 20, sa consigne : « Pour la 20 : pas d'ordre imposé. Les zones de quiétude et le
risque se placent selon l'ordre des calques, que l'utilisateur règle comme pour toute carte ou tout calque. L'ordre du
favori « Couverture » n'est qu'un ordre de départ, et la légende suit l'ordre de la pile. Dis-le dans la spec ; s'il
faut une image, montre-la en aperçu. » Puis : « Mets la conception à jour selon toutes ces réponses (spec,
questions.md avec la section « Vos réponses », rapport), pousse, et termine rapport.md par « Conception prête, choix
reçus » (ou par la question qui bloque). Pas de code avant mon ordre. » Le code de l'application n'est pas touché.

Dans ce rapport sont mis à jour le début (en-tête et tableau), le § 1 (points 5 et 7), le § 2.8 (le paragraphe des
crédits, le nombre d'images par source et le nom de l'ombre), le § 6 (P41.12.1, P41.12.8 et P41.12.11), le § 7
(point 7), le § 11, le § 15.3 (points 1 et 3 à 6) et le § 19 (sa liste « Ce qui reste », qui passe ici). Le reste des
§ 15 à § 19 est laissé tel quel : il dit ce qui était vrai quand il a été écrit (les variantes, les étiquettes « Q 17
· A · recommandé », 41 PNG). Les images retirées, 16-ombre-B et 18-bandeau-B, et l'ancienne 19-ordre-B restent dans
l'historique du dépôt (commit `5fefe49`).

| Réponse | Ce qui a été fait |
|---|---|
| 17. Heure de l’ombre du relief : « a, l’ombre de maintenant » | Spec § 3.7 (tableau du favori) : l'ombre de maintenant, à l'heure du téléphone, recalculée tous les 5 minutes. C'est la proposition de la spec du relief (§ 13), qui l'a reprise le même jour. Page, bande 15 : 16-ombre-A (« Choix 17 a », à 13:55) et 16-ombre-A-nuit (« Choix 17 a · la nuit », « Soleil couché ») ; 16-ombre-B retirée, et avec elle, dans `make_pages.py`, l'action « Maintenant » et la ligne « Heure choisie » de la section de l'ombre (`legend_blocks`), qui ne servaient qu'à elle. |
| 18. L’interrupteur « Couverture » hors ligne : « a, renommer en « Zones enregistrées » » | Spec § 3.7 (« Le nom ») : l'interrupteur du panneau « Hors ligne… » devient « Zones enregistrées », sous-titre inchangé, et l'aide de « Cartes et calques » (`maps_help_text`) change avec lui ; « Couverture » ne nomme plus que le favori. Page, bande 16 : 17-hors-ligne-zones-enregistrees (« Choix 18 a » ; l'étiquette tient de nouveau sur une ligne). |
| 19. Bandeau du risque d’avalanche : « a, le risque dans la légende » | Spec § 3.6 : quand la pastille « Légende » est là, le bandeau de la couche « Risque d'avalanche » ne se montre pas ; ses lignes et son action « Bulletin » sont dans la section du risque ; seul calque de données à l'écran, le risque garde son bandeau, sans pastille. Le § 7 (point 7) le dit aussi et le § 6 (P41.12.1) le teste. Page, bande 17 : 18-bandeau-A (« Choix 19 a ») ; 18-bandeau-B retirée, et avec elle la fonction `avalanche_band` de `make_pages.py`, qui ne dessinait que ce bandeau. |
| 20. Zones ou risque au-dessus : « pas de choix — Selon l'ordre des calques, comme tout les cartes / calques » | Spec § 3.7 (« L'ordre ») : aucun ordre imposé ; les zones de quiétude, le risque et le réseau se placent selon l'ordre de la pile, que l'utilisateur règle comme pour toute carte ou tout calque ; l'ordre du tableau n'est qu'un ordre de départ (l'ombre au-dessus de tout, qui garde la règle de la spec du relief, puis les zones, le risque, le réseau et OpenStreetMap) ; changé, il fait du favori un favori modifié ; la carte, la légende et les crédits suivent la pile. § 3.1 : l'interrupteur de « Cartes disponibles » ajoute le calque en haut de la pile, comme toute carte (`LayerStack.add`), sous l'ombre du soleil quand elle est là ; § 3.6 : les sections de la légende dans l'ordre de la pile. Vérifié dans le code que l'utilisateur règle déjà l'ordre de toute carte et de tout calque : « Ordre » et ses flèches ↑ ↓ dans la fiche du calque (`LayerSheet.kt`), la poignée de sa ligne, glissée, dans « Cartes et calques » (`StackRows.kt`, « Faire glisser pour changer l'ordre »), et un favori dont l'ordre a changé devient un favori modifié (`MapsRootPanel.kt` : « Ordre des cartes changé », « Mettre à jour », « Nouveau… »). L'image : 19-ordre-B devient 19-ordre-change (« Réponse 20 · ordre changé ») : la même carte, le risque monté au-dessus des zones par l'utilisateur, avec ses crédits et sa légende, dite comme un ordre changé et non plus comme une variante ; 14-favori-couverture-carte porte « Réponse 20 · ordre de départ » ; la bande 2 le dit. `compose_captures.py` ne change que dans ses commentaires ; dans `make_pages.py`, la constante des crédits `COUV_CREDITS_B` devient `COUV_CREDITS_MOVED`. |
| 21. Un groupe ou deux : « a, un seul groupe » | Spec § 3.1 (« Un seul groupe ») : « Données ouvertes » réunit les quatre calques que ToolMap dessine ; tant que le risque et l'ombre ne sont pas dans l'application, le groupe n'a que les deux lignes de cette spec. Page, bande 1 : 02-cartes-disponibles-un-groupe (« Choix 21 a ») et 02-cartes-disponibles-A (« Choix 8 a, 1 a », dont la légende dit maintenant qu'avec le risque et l'ombre le groupe a quatre lignes). La spec du relief a repris le même jour le nom « Ombre du soleil » et sa ligne dans « Données ouvertes », avec « Calculée sur le téléphone » (son § 13) : la spec, la page et `questions.md` ne disent plus « nom proposé ». La spec de la pente est à aligner (plus bas). |
| Notes 8, 9 et 10 : « a, oui, c’est bon » | Les trois écrans nouveaux sont validés avec les choix faits pour les dessiner : spec § 3.7 (favori « Couverture », note 8), § 3.6 (pastille « Légende », note 9) et § 4.8 (ligne du réseau au point central, note 10). Les bandes 2, 3 et 6 de la page disent « validé » au lieu de « à valider », et leurs étiquettes « Note 8 · validé » (14-favori-couverture-liste et -carte), « Note 9 · validé » (15-legende), « Note 10 · validé » et « Note 10 · options validées » (les trois 05). Au § 6, P41.12.1, P41.12.8 et P41.12.11 n'attendent plus de validation. |

- **Les étiquettes** des choix tranchés disent le choix, comme celles des autres bandes depuis le § 15
  (« Choix 17 a », « Choix 18 a », « Choix 19 a », « Choix 21 a »), et non plus « Q 17 · A · recommandé » ; les
  variantes non retenues sont retirées de `img/`, comme au § 15 ; les autres images gardent leur nom. Vérifié sur les
  60 figures de la page (39 aperçus, 21 captures) : aucune étiquette ni aucun nom ne dépasse.
- **Les crédits et les légendes sous les images** : dans la page du commit `5fefe49`, cinq lignes de crédits passaient
  à la ligne juste après « © » (« données © » en fin de ligne, « contributeurs OpenStreetMap » au début de la
  suivante : 02-cartes-disponibles-A et -un-groupe, 03-reseau-carte-A-montagne et deux captures), et quatre légendes
  coupaient un nombre de son unité (« 37 tuiles », « 31 tuiles » et « 2,5 Mo » dans 04-fiche-reseau-calculer-ici,
  05-point-central-pas-calcule et 10-enregistrer-zone-A, « 1.94 km » sous une capture) ; trouvé en relisant
  19-ordre-change, dont la légende cite les crédits de la carte, puis 02-cartes-disponibles-un-groupe (« 2200 » en fin
  de ligne, « m » au début de la suivante). La page met maintenant une espace insécable après « © », comme elle le
  fait déjà à l'intérieur des guillemets et devant « : ; ? ! », et, sous les images, entre un nombre et son unité
  (`nb()`, `pages_core.py`) : mesuré dans le navigateur, plus aucune de ces coupures.

**Rendu** : 17 bandes, 39 PNG, 45,2 Mo à la sortie du navigateur, 14,8 Mo après réduction ; `--check` : 0 pixel changé
dans les couleurs imposées des 39 images, pire bloc de 6 × 6 px à 6,0 (02-cartes-disponibles-A-sombre,
07-quietude-carte-A, 08-fiche-zone-menu et 15-legende-sombre ; 6 au plus visé) ; rendu 6 s, réduction 327 s. Comparés
pixel par pixel aux rendus de la page du commit `5fefe49` (avant réduction), les 38 images gardées ont toutes changé.
12 ont un HTML changé par ces réponses (étiquette, légende sous l'image ou écran) : 02-cartes-disponibles-A et
-un-groupe, les trois 05, 14-favori-couverture-liste et -carte, 15-legende, 16-ombre-A et -A-nuit,
17-hors-ligne-zones-enregistrees (50 px CSS de moins : l'étiquette sur une ligne, la légende plus courte) et
18-bandeau-A (son écran ne diffère que par le numéro de deux chemins de découpe). 24 autres n'ont changé que par les
espaces insécables de leurs crédits ou de leur légende ; seules 03-reseau-carte-A-montagne (une ligne de crédits de
plus), 04-fiche-reseau-calculer-ici et 10-enregistrer-zone-A y changent de mise en ligne. Les deux dernières,
11-membre-sans-reseau et 13-calage-arcep, ont le même HTML qu'au commit `5fefe49` ; comme les autres, elles sont
placées autrement dans la page, d'une fraction de pixel (deux images retirées, des légendes plus longues ou plus
courtes), et leur lissage change un peu. 19-ordre-change est la seule image nouvelle.

**Reproduction** : relancés de zéro (tuiles d'altitude en cache ; 86 s pour les grilles des quatre vues, 12 s pour
l'itinéraire et les fonds, puis la page, le rendu et la réduction, 324 s en tout), les grilles, l'itinéraire,
`figures.json`, les 16 fichiers d'`assets/` qu'écrivent les scripts (15 par `compose_captures.py`, la capture de P30
par `make_pages.py`), `index.html` et les 39 PNG redonnent les mêmes octets ; seul le temps de calcul noté dans les
grilles change. Les trois images du calage (`P41_CALIB`) et les deux morceaux d'interface ne sont pas refaits.

**Rien de privé** : aucune adresse, aucun nom d'utilisateur ni chemin du poste dans les fichiers changés (rapport,
questions, spec, mode d'emploi, page et scripts) ; aucune métadonnée dans les 39 PNG ; les positions montrées sont
celles, simulées, des captures de l'émulateur.

**À accorder (pour la session principale)**

- **Avec p41-pente-zone** (sa spec telle qu'elle est sur sa branche, commit `2dc31bc` du 2026-12-09) : son § 5.6 range
  le risque d'avalanche dans un groupe « Calculées par ToolMap », qui devient « Données ouvertes » (choix 21 a) ; son
  bandeau ne se montre pas quand la pastille « Légende » est là (choix 19 a ; son § 5.12 laissait ce point à cette
  conception) ; son § 5.13 attend la réponse 20 pour la place des zones de quiétude face au risque et cite l'image
  `19-ordre-B` : aucun ordre imposé, l'image est devenue `19-ordre-change`. Sa règle « à l'ajout » (le risque sous les
  couches du relief et au-dessus de toutes les autres) est celle de toute carte ajoutée (spec § 3.1).
- **Avec p41-relief** : rien de plus ; sa spec (commit `dca0d5c` de sa branche, 2026-12-12) a repris les choix 17 a et
  21 a, le nom « Ombre du soleil » et sa ligne au catalogue.
- **Le troisième favori fourni** : l'ADR nouveau qui remplace l'ADR-069 sur ce point (§ 7, point 6), à écrire par la
  session principale.
- **Les crédits courts** « Météo-France » (risque d'avalanche) et « Mapzen » (ombre du soleil), pris ici, à confirmer
  par les specs de ces calques (§ 15.3, point 6).
- **La branche de conception** a avancé depuis la fusion du § 16 (commits `3317c4d`, `33e07eb` et `e6f69f4` : journal,
  plan et choix de l'utilisateur, dont ces réponses) ; elle n'est pas fusionnée ici : rien ne le demande.

**Ce qui reste**

- Les deux captures du § 15.4, que la session principale prendra sur l'émulateur du poste quand sa mémoire le
  permettra (elle préviendra), puis les aperçus 09 et 12 refaits sur elles.
- Les points à accorder, plus haut.
- Pas de code avant l'ordre de la session principale.

Conception prête, choix reçus

## 21. Codage (session `p41-couches`, branche `claude/epic-cannon-mlnbm6`), 2026-12-13

Ordre de l'utilisateur relayé par la session maître : exécuter `docs/BRIEF-code-p41-couches.md`. Versions 0.4.500 et
suivantes, ADR-170 et suivants. Chaque pas : un commit, `./gradlew spotlessApply` puis `./gradlew check assembleDebug`
vert, push, run « CI » vert avec son contrôle sur émulateur.

### 21.1 P41.12.1 et P41.13.1 (commits `3a3292f` et `9ef173d`, run CI vert du 2026-12-13)

**Ce qui marche :**

- ADR-170 : troisième favori fourni « Couverture » (remplace ADR-069 sur le nombre de favoris fournis) ; crédits
  courts « Météo-France » et « Mapzen » confirmés d'après leurs licences (Licence Ouverte 2.0 des bulletins BERA ;
  liste des fournisseurs d'altitudes de Mapzen dans « Détails »).
- ADR-171 : les calques de données. « Réseau mobile » et « Zones de quiétude de la faune » sont dans « Cartes
  disponibles ▸ Calques », groupe « Données ouvertes » juste avant « Autres cartes », sous-titre « ANFR · ARCEP ·
  Biodiv'Sports · dessinées par ToolMap » ; ils s'ajoutent à la pile comme tout calque (le réseau en « Produit ») ;
  leurs réglages vont dans la pile, les favoris (« réglages changés ») et l'adresse des tuiles ; leurs crédits
  (« ANFR », « ARCEP », « Biodiv'Sports ») suivent la pile ; « Enregistrer une zone », « Téléchargements »,
  « Stockage » et l'export AQX les laissent de côté (leur ligne « Données » : P41.12.6, P41.13.3).
- Pastille « Légende » sous les boîtes dès qu'un calque de données est dessiné, et panneau « Légende » (une section par
  calque, dans l'ordre de la pile) ; opérateur de la carte SIM pour le réseau ; « Pas encore calculé ici » tant que le
  réseau n'a pas de données.
- Zones de quiétude : client Biodiv'Sports (API v2 de Geotrek-admin, `period=ignore`, `page_size=1000`, toutes les
  pages, `User-Agent` de ToolMap, seul le rectangle est envoyé), `datasets/quietude.db`, index par cases du zoom 10,
  au plus une requête par case et par jour, une heure d'attente après un échec, rien hors ligne ni dézoomé sur tout un
  pays, cache de 7 jours, pratiques tous les 30 jours ; échecs par `Problems.expected` ; date des données dans la
  légende ; phrase de « Aide et à propos ▸ Vie privée et données » (spec § 5.5).

**Vérifié :** tests JVM (`DataLayersTest`, `DataTileInterceptorTest`, `QuietZonesTest` de `:core` et de `:data`,
`SourceRepositoryTest`) ; `./gradlew check assembleDebug` vert ; run CI 49104664806 vert : contrôle sur émulateur
(API 34) des APK de release et de debug, ToolMap lancé au premier plan sans plantage ni ANR, moteur natif aux
commandes ; textes de l'écran lus dans le journal du job (« Showing a Map created with MapLibre », boîtes, échelle,
barre « Menu · Cartes · Traces et waypoints · Ma position ») : l'écran de départ est inchangé, sans calque de données,
donc sans pastille. Le premier run (`3a3292f`) avait échoué avant tout test du code : Robolectric n'avait pas pu
télécharger `android-all-instrumented` depuis Maven Central (branche neuve sans cache, huit sessions en parallèle) ;
le run du commit suivant l'a fait.

**Ce qui reste :** la fiche du calque n'a pas encore ses lignes « Réseau affiché » (P41.12.5) ni « Zones affichées »
(fin de P41.13.2) ; l'impression refuse encore un niveau sans serveur (P41.12.5) ; la forme des réponses de
Biodiv'Sports suit la documentation de Geotrek-admin, l'API n'étant pas joignable depuis le conteneur cloud : à
vérifier sur l'émulateur (calque ajouté sur Chamonix, en ligne). Écart sans effet visible (ADR-171) : les tuiles des
calques de données passent par l'hôte des cartes, pas par un hôte à part, pour que la fusion et le masque d'altitude
s'y appliquent. Écart sans effet visible : la mise à jour redemande toute la case plutôt que `updated_after`, qui ne
dirait pas les zones retirées par Biodiv'Sports.

**Texte ajouté sans aperçu, à confirmer :** dans la fenêtre « Mettre à jour le favori », un calque de données dont les
réglages ont changé est dit « réglages changés », sur le modèle de « couleurs changées ». Recommandation : le garder.

Code prêt pour l'essai : P41.12.1, P41.13.1 (`9ef173d`)

### 21.2 P41.13.2 (commits `c49a2c7`, `9dcea2b` et `13d5f91`, run CI 49108461911 vert du 2026-12-13)

- **Dessin** (aperçu 07-quietude-carte-A, choix 4 a et 5 a) : zones en vigueur ce mois-ci en vert (fond léger,
  points verts, trait plein), hors de leur période en contour gris pointillé, zones réglementaires violettes
  hachurées ; motifs ancrés sur le monde, raccordés d'une tuile à l'autre ; tuile vide (404) là où il n'y a rien. La
  carte redessine ses tuiles quand des zones arrivent (`g=` dans l'adresse de la source, l'ancien dessin restant
  visible pendant le chargement).
- **Fiche d'une zone** (aperçus 08-fiche-zone et 08-fiche-zone-menu) : un appui sur une zone qui ne touche aucun
  objet ouvre sa fiche : nom, espèce, distance et cap jusqu'au bord le plus proche ou « Vous êtes dans cette zone »,
  barre des douze mois, pratiques concernées, texte de la structure, structure et date des données ; « Page de la
  zone » dans le ⋮ quand Biodiv'Sports en donne une.
- **« Zones affichées »** (aperçus 08-fiche-calque-quietude et 08-zones-affichees) : ligne de la fiche du calque
  au-dessus de « Conditions d'affichage » (« Toutes les pratiques · décembre · alerte éteinte », puis « Données
  Biodiv'Sports du <date> ») ; elle ouvre le panneau, en bas de la carte comme « Conditions d'affichage » : « Mois »
  (le mois en cours, qui suit le calendrier, et les douze mois), « Pratiques » (« Toutes » et celles de
  Biodiv'Sports), « Alerte à l'entrée d'une zone » (interrupteur gardé dans les réglages du calque ; l'alerte
  elle-même : P41.13.5), légende et source. Les réglages vont dans la pile et les favoris ; la carte se redessine.
- « Plus ▸ Détails » du calque : le crédit complet de la spec § 5.5, avec la date des données.

**Vérifié :** tests JVM et Robolectric (`QuietTileRendererTest` : couleurs, pointillés, hachures, raccord entre
tuiles, 404 sans zone ; `QuietGeometry` : bord le plus proche ; `QuietZoneSheetTest` ; `QuietSettingsPanelTest` :
réglages d'office, une pratique, un autre mois, « Toutes », retour au mois en cours non gardé, résumé de la ligne ;
`DataLayersTest` : génération des données dans l'adresse) ; `./gradlew check assembleDebug` vert ; run CI
49108461911 vert : contrôle sur émulateur (API 34) des APK de release et de debug, ToolMap au premier plan sans
plantage ni ANR, moteur natif aux commandes ; textes de l'écran lus dans le journal du job : écran de départ inchangé
(sans calque de données, donc rien de nouveau à voir sur la capture de départ). Branche privée : pas de release
`android-0.4.504`, l'APK de debug est l'artefact du run.

**Écarts, sans aperçu, à confirmer :**

- Textes écrits sans aperçu : « Zone de quiétude · règle » (titre de la fiche d'une zone réglementaire),
  « À préserver toute l'année », « … et du … au … » (deux périodes), « Mise à jour le <date> ». Recommandation : les
  garder.
- La source du panneau et de « Détails » ne parle pas des réserves de l'INPN : ToolMap ne télécharge pas ces données
  (spec § 5.1, complément possible, non vérifié). Recommandation : laisser de côté tant qu'elles ne sont pas
  téléchargées.
- La date de la ligne « Zones affichées » est celle de la case sous le centre de la carte, non la plus ancienne de
  l'écran (la fiche du calque ne connaît pas le cadre de la carte). Recommandation : la garder.
- « Forcer la mise à jour » de « Plus » reste celui des cartes pour ce calque ; le nouveau téléchargement des zones
  attend l'aperçu de la mise à jour (§ 21.3).

**Ce qui reste :** la réponse réelle de Biodiv'Sports, à voir sur l'émulateur (calque ajouté sur Chamonix, en ligne) :
dessin conforme à l'aperçu 07, fiche conforme à l'aperçu 08.

Code prêt pour l'essai : P41.13.2 (`13d5f91`)

### 21.3 P41.13.3 (commit `1940a4e`, run CI 49111460335 vert du 2026-12-13)

- **« Enregistrer une zone »** (aperçu 10-enregistrer-zone-A) : sous « Cartes », la ligne repliable « Données »
  (« Zones de quiétude de la faune · 1 sur 1 ») et une ligne cochée d'office par calque de données de la pile, sans
  barre de zooms : « 4 zones · 9 Ko · Biodiv'Sports du 08/12/2026 » ou « Aucune zone ici · Biodiv'Sports du … ». Les
  zones du cadre sont demandées à Biodiv'Sports pendant le calcul du poids (cases non demandées depuis un jour, jusqu'à
  36 cases, ≈ 150 km de côté), puis comptées.
- **Gardées avec la zone** : la demande de téléchargement porte les jeux cochés ; les cases de la zone ne sont plus
  oubliées après 7 jours tant que la zone existe ; supprimer la zone les rend au cache. Une zone dont les cartes sont
  déjà toutes stockées s'enregistre encore quand une donnée est cochée.

**Vérifié :** tests JVM et Robolectric (`DataAreaTest` : cadre d'un rectangle, d'un polygone, d'une bande ;
`QuietZonesTest` : cases gardées après 7 jours, zone plus large que l'écran, nombre, poids et date ; `SaveAreaDataTest` :
ligne repliée et dépliée, « 4 zones · 9 Ko · … », « Aucune zone ici · … », « Non cochée », « 0 sur 1 », calcul en
cours ; `MapsViewModelTest` : jeux gardés à l'enregistrement, décochés) ; `./gradlew check assembleDebug` vert ; run CI
49111460335 vert : contrôle sur émulateur (API 34), ToolMap au premier plan sans plantage ni ANR, moteur natif aux
commandes ; écran de départ inchangé.

**Écarts, sans aperçu, à confirmer :**

- États de la ligne non dessinés : « Biodiv'Sports · calcul… », « Zone trop étendue pour Biodiv'Sports : zones non
  gardées », « Biodiv'Sports n'a pas répondu : nouvel essai à l'enregistrement ». Recommandation : les garder.
- La ligne « Données » est repliée d'office, comme « Cartes » (l'aperçu la montre dépliée). Recommandation : repliée.
- Le cadre compté est le rectangle autour de la zone ou de la bande, pas la forme exacte : quelques zones de plus au
  bord. Recommandation : le garder (le poids reste juste à quelques Ko près).

**Non codé, aperçus à valider** (spec § 3.5 et § 6, non dessinés par la conception) :

- 21-mise-a-jour-6-mois (`img/21-mise-a-jour-6-mois.png`) : au-delà de 6 mois, la date de « Zones affichées » en
  rouge, suivie de l'âge, et « Mettre à jour » à la place du chevron ; hors ligne, le bouton grisé.
- 21-hors-ligne-pas-de-donnees (`img/21-hors-ligne-pas-de-donnees.png`) : hors ligne, « Pas de données ici :
  enregistrez la zone » pour une case jamais demandée, distincte d'« Aucune zone ici ».
- 21-stockage-donnees (`img/21-stockage-donnees.png`) : ligne « Données ouvertes » de « Stockage », poids par jeu et
  « Mettre à jour ».

Recommandation : les trois comme dessinés. Ces aperçus sont schématiques (pictogrammes approchés) : leur mise en page
est celle des lignes existantes de la fiche du calque et de « Stockage ».

Code prêt pour l'essai : P41.13.3 (`1940a4e`)

### 21.4 P41.12.2, P41.12.4 et P41.12.7 (commits `7a224ea0` à `81cb2c5b`, run CI 49122611209 de `178df515` vert du 2026-12-13 : émulateur API 34, release et debug, sans plantage ni ANR, moteur natif aux commandes)

**Codé :**

- **P41.12.2, fichier France des antennes** : workflow `donnees-anfr.yml` (le 3 de chaque mois) qui lit l'observatoire
  de l'ANFR par l'API de recherche de data.anfr.fr (`tools/data/anfr_fetch.py` : le portail n'exporte pas le CSV sans
  identifiant de ressource, ne rend pas de facettes et répond 0 à `rows=0` ; une requête par département, partagée par
  opérateur, génération puis système au-delà de 10 000 lignes ; le total comparé à celui du jeu), le réduit
  (`tools/data/anfr_compact.py`) et le publie en release `donnees-anfr-<date>`, jamais « latest » (ADR-172). Côté
  application : téléchargement du fichier entier, `datasets/reseau.db`, mise à jour au-delà d'un mois, une fois par
  jour, réseau non facturé seulement.
- **P41.12.4, budget radio** (référence Kotlin, `RadioModel`) : PIRE et seuils par technologie, espace libre,
  Okumura-Hata et COST-231, lame unique J(v), diagramme de secteur, classes.
- **P41.12.7, cartes de l'ARCEP** : workflow `donnees-arcep.yml` (le 20 du mois qui suit un trimestre) : 8 GeoPackage,
  niveaux brûlés sur la grille des tuiles au zoom 12, contrôle des surfaces, paquet `tools/data/arcep_pack.py`, release
  `donnees-arcep-<trimestre>` (ADR-173) ; lecture de l'index et des tuiles dans `:core` (`ArcepIndex`, `ArcepTile`) ;
  côté application, l'index du trimestre puis les tuiles d'une zone, une requête `Range` par tuile, dans
  `datasets/arcep.db` (`ArcepFiles`). Le dessin, la légende et l'attribution viennent avec P41.12.5.

**Mesuré par les workflows (2026-12-13) :**

| | ANFR (run 49116139549) | ARCEP, trimestre 2026_T2 (run 49116323918) |
|---|---|---|
| Lu | 808 835 lignes de l'observatoire en 18 min | 8 GeoPackage de 107 à 387 Mo en 7z (2,2 Go), 690 à 970 Mo décompressés, Lambert-93, une entité par département et niveau (TBC, BC, CL) |
| Préparé | 719 277 émetteurs gardés, **66 942 supports**, **3 464 441 octets** | rastérisation 21 min (2 à 3,5 min par carte) ; paquet 7,5 min |
| Publié | `antennes-france.tsv.gz` | 176 × 166 tuiles, **12 755 avec couverture**, `arcep-tuiles.bin` **183 Mo** (14 Ko par tuile en moyenne pour les 10 couches), `arcep-index.bin.gz` 92 Ko |
| Contrôle | 99 % au moins des lignes du jeu | Isère, Free 4G : très bonne 4 422 / 4 428 km², bonne 1 791 / 1 793 km², limitée 990 / 991 km² (GeoPackage / tuiles) : écarts de 0,11 à 0,16 % (critère ± 1 %) ; niveaux disjoints |

**Écarts, à confirmer :**

- **Aucune release depuis cette branche** : ADR-124 (une branche qui porte `.conception-privee` ne publie rien) ; le
  GitHub de la branche l'a d'ailleurs refusé (HTTP 403). Les fichiers restent dans les artefacts des runs
  (`donnees-anfr`, `donnees-arcep`, 7 jours). La première release `donnees-anfr-<date>` et `donnees-arcep-2026_T2`
  viendra du premier passage sur `main` après la fusion (à la main par « Run workflow », ou au calendrier).
  Recommandation : lancer les deux workflows sur `main` juste après la fusion.
- **Fichier des antennes de 3,46 Mo** au lieu de 3 Mo au plus (critère de P41.12.2), pour 66 942 supports (un point par
  support, ADR-172 ; le critère de 125 000 à 140 000 points comptait un point par support et par opérateur). Une fois,
  au premier usage du calque, puis chaque mois en Wi-Fi. Recommandation : l'accepter (seuil du workflow : 4 Mo).
- **Un seul fichier de tuiles de l'ARCEP** au lieu d'un par couche (spec § 4.5) : une tuile vient avec ses 10 couches
  en une requête au lieu de dix (ADR-173). Recommandation : le garder.
- **Poids des tuiles de l'ARCEP** : 14 Ko par tuile pour les 10 couches, au lieu des ≈ 39 Ko estimés (spec § 4.5) :
  une zone de 20 × 20 km (9 à 16 tuiles) pèse 0,1 à 0,25 Mo. Les annonces de poids (P41.12.6) partiront de la mesure.

**Bloqué :**

- **P41.12.3, brique d'horizon** : la session `p41-relief` l'a déjà écrite sur sa branche (`origin/claude/loving-wright-hqyz7u` :
  `core/relief/Horizon.kt`, `Viewshed`, `LineOfSight`, avec la parité Rust). La spec § 4.3 veut une seule brique pour la
  vue (P41.5) et le réseau ; le réseau y ajoute l'angle manquant et la distance de l'obstacle par échantillon. Je ne
  fusionne pas d'autre branche (brief). Recommandation : la session principale fusionne d'abord `p41-relief`, puis cette
  session étend sa brique (P41.12.3) et branche le balayage du relief, les tuiles de niveaux et la parité Rust
  (P41.12.4).
- **P41.12.5, .6, .8 à .11** suivent P41.12.3 (le mode Calculé dessine les tuiles de niveaux) ; le mode Carte ARCEP
  pourrait être dessiné seul dès maintenant, mais le dessin, le menu et le mode Auto sont communs aux deux modes : les
  coder deux fois coûterait plus que d'attendre la brique.
- **P41.13.4 et P41.13.5** attendent leurs aperçus refaits sur les captures demandées (§ 15.4).

**Aussi :** deux tests d'autres tâches, rouges une fois sur la machine de build chargée, corrigés à la cause
(`MeasureViewModelTest` : l'outil se ferme sur le fil de la base, juste après que l'itinéraire est visible ;
`OperationScreensTest` : le premier état stable d'un téléphone sert de départ et n'est jamais annoncé, le membre 7
n'avait pas eu le temps de se stabiliser avant le changement de fréquence).

Code prêt pour l'essai : P41.12.2, P41.12.4, P41.12.7 (`81cb2c5b`), sans rien de visible à l'écran (téléchargements et
calculs que P41.12.5 dessinera)

### 21.5 Aperçus 09 et 12 refaits sur les captures du 13/12/2026 (P41.13.4 et P41.13.5, à valider avant le code)

La session principale a envoyé les deux captures du § 15.4 (émulateur, release 0.4.292, OpenStreetMap à Chamonix ;
`docs/previews/p41-captures/couches-15.4-1-itineraire-brouter-osm.jpg` et `couches-15.4-2-bandeau-hors-trace-osm.jpg`).
Les aperçus sont refaits dessus (page `reprise-15-4.html`, script `tools/p41-couches/reprise_15_4.py`, qui reprend
l'encart, la pastille et les chiffres de `make_pages.py` ; PNG réduits par `shrink.py`, 0 pixel changé dans les
couleurs gardées). Ce que la capture ne montre pas est inventé et le dit sous chaque image.

| Image | Ce qu'elle montre |
|---|---|
| `img/09-itineraire-A.png` | L'itinéraire de la capture (1,81 km) traverse une zone de chamois inventée sur **378 m** (comptés sur le tracé de la capture) ; sous « Suivre les chemins », l'encart sable « Traverse 1 zone de quiétude active », « Chamois, à préserver jusqu'au 31 mars (378 m). », **Éviter** et **Voir** ; le panneau grandit de la hauteur de l'encart et les boutons de la carte montent avec lui ; la pastille **Légende** sous les chiffres (réponse 9) |
| `img/09-itineraire-A-evite.png` | Après « Éviter » : la zone en zone à éviter de l'éditeur (rouge pâle, bord pointillé, sens interdit), le détour par la route Henriette d'Angeville et la rue de la Mollard, dessiné à la main : **2,13 km**, « détour de 318 m, 5 min de plus », « 2 étapes · 1 zone évitée » ; l'ancien tracé dans la zone est effacé de la capture (pixels reconstitués depuis leurs voisins) |
| `img/12-alerte-entree-A.png` | Pendant le suivi, le bandeau des alertes de la capture devient « Zone de quiétude », « Vous entrez dans « Tétras-lyre · Les Plans », à préserver jusqu'au 30 juin. » (spec § 5.4), **aux couleurs du bandeau « Arrivée »** (une information) ; il prend une ligne de plus, la carte du suivi descend d'autant |
| `img/12-alerte-entree-B.png` | Le même, **aux couleurs du bandeau « Hors de la trace »** (un avertissement) |

**Écarts, à confirmer :**

- **Calque caché sur l'aperçu 12** : l'alerte ne demande que les données sur le téléphone ; calque affiché, la
  pastille « Légende » viendrait sous les boîtes et le bandeau sous elle. La carte sous le bandeau d'origine, qu'il
  faudrait alors montrer, n'est pas sur la capture. Recommandation : valider sur cet aperçu.
- **Couleur du bandeau** : la spec dit « le bandeau des alertes existant » sans couleur ; la capture en montre deux
  (« Arrivée » teal, « Hors de la trace » rose). Recommandation : **A** (une zone de quiétude est une information, pas
  une faute de l'utilisateur ; le rose reste aux écarts de trace).
- **Chiffres de 09-itineraire-A-evite** : dessinés, pas calculés par BRouter (le conteneur n'a pas BRouter) : longueur
  mesurée à l'échelle de la capture, dénivelé laissé à celui de la capture.
- La page des aperçus `index.html` garde ses anciennes images 09 (son script demande les données de la conception,
  absentes de ce conteneur) ; les images à valider sont celles de `img/` ci-dessus et de `reprise-15-4.html`.

**Pour la session principale :** la session de la mise à jour corrige aussi `MeasureViewModelTest` ; les deux
corrections du même test se croiseront à la fusion (la mienne : `waitFor("tool closed") { !vm.ui.value.active }` à la
place de `assertFalse(vm.ui.value.active)`, commit `7457e5d1`).

1. Les aperçus 09-itineraire-A et -A-evite (P41.13.4) sont-ils validés ?
2. Pour l'alerte d'entrée (P41.13.5) : bandeau **A** (teal, comme « Arrivée », recommandé) ou **B** (rose, comme
   « Hors de la trace ») ?
3. La suite du réseau mobile (P41.12.3 à P41.12.11) attend la brique d'horizon de la session `p41-relief` : faut-il
   fusionner sa branche d'abord (recommandé), ou que cette session écrive sa propre brique ?

Question pour l'utilisateur

### 21.6 P41.13.4 et P41.13.5 (commits `9330714d` et `d28864b5`, run CI 49139023002 de `d28864b5` vert du 2026-12-13 : émulateur API 34, release et debug, sans plantage ni ANR, moteur natif aux commandes)

**Réponses de l'utilisateur (13/12/2026, par la session principale)** : « 1 oui, 2a » : aperçus 09-itineraire-A et
-A-evite validés, bandeau A (teal, comme « Arrivée ») pour l'alerte d'entrée ; puis à la question 3 : « a, reprendre
l'outil » : la brique d'horizon sera celle de la session `p41-relief`, réunie dans cette branche par la session
principale après son essai vert ; cette session n'écrit pas la sienne et ne fusionne rien.

**Ce qui marche (P41.13.4, commit `9330714d`, 0.4.512)**

- Un itinéraire (calculé ou dessiné) qui traverse une zone de quiétude en vigueur au mois en cours le dit sous
  « Suivre les chemins » : encart sable des alertes de Partage, « Traverse 1 zone de quiétude active », « Chamois, à
  préserver jusqu'au 31 mars (378 m). », **Éviter** (seulement quand l'itinéraire suit les chemins) et **Voir** (cadre
  la carte sur la zone, entre les boîtes du haut et le panneau). Le calque n'a pas besoin d'être affiché : les zones
  enregistrées sur le téléphone suffisent.
- **Éviter** fait de chaque zone traversée une zone à éviter de l'éditeur, à son contour (anneaux extérieurs), dessinée
  comme les cercles (rouge pâle, bord pointillé, sens interdit) et sans poignée ; elle part à BRouter en polygone pesé
  (`polygons`, poids 100, ADR-174), « 1 zone évitée » s'ajoute aux chiffres du haut, et l'encart devient « Évite 1 zone
  de quiétude », « Chamois : détour de 318 m, 5 min de plus. », **Voir**. Le détour est mesuré contre les chemins sans
  la zone, gardés dans le cache des tronçons, avec le calcul des chiffres du haut. Un « Annuler » revient en arrière.
- Viseur dans une zone évitée, sur aucune étape : « Retirer la zone » ; la rangée BRouter reste (pas de consigne de
  poignée). La zone évitée est gardée dans le fichier de l'itinéraire (`<tm:area>`).
- Rendus Robolectric du panneau, à comparer aux aperçus validés : `img/code-09-itineraire-A.png`,
  `img/code-09-itineraire-A-evite.png`, `img/code-09-itineraire-A-nuit.png` (carte vide : le rendu ne dessine pas
  MapLibre ; 360 dp de large, d'où « (378 m). » à la ligne là où l'aperçu en a 400).

**Ce qui marche (P41.13.5)**

- Interrupteur « Alerte à l'entrée d'une zone » du panneau « Zones affichées » allumé (éteint d'office) et une sortie
  en cours (enregistrement non en pause, ou trace suivie) : le GPS est écouté toutes les 2 s, les zones d'un carré de
  4 km autour de la position sont lues sur le téléphone, et l'entrée dans une zone en vigueur au mois en cours lève
  l'alerte : notification, vibration et son selon Réglages ▸ Alertes, et le bandeau des alertes aux couleurs
  d'« Arrivée » : « Zone de quiétude », « Vous entrez dans « Chamois », à préserver jusqu'au 31 mars. », **Compris**
  (aperçu 12-alerte-entree-A).
- Une fois par zone et par sortie ; deux positions de suite dans la zone pour l'entrée ; une position dehors ne remet
  le compte à zéro qu'à plus de 25 m du bord (hystérésis) ; une position à plus de 150 m de précision est ignorée.

**Comment c'est vérifié**

- `:core` : `ZoneCrossingTest` (mètres dans une zone, trous exclus ; zones traversées dans l'ordre du trajet, au mois et
  pour la pratique terrestre ; fin de la période à cheval sur l'année ; `polygons` de BRouter ; « Éviter » ne
  recalcule que les tronçons touchés, détour, « Retirer », « Annuler » ; fichier de l'itinéraire) et
  `QuietEntryWatchTest` (confirmation, hystérésis au bord, précision, une fois par sortie, zones surveillées).
- `:app` : `DrawViewModelTest` (zone traversée, évitée, toujours traversée sans BRouter, retirée au viseur) ;
  `AlertControllerTest` (interrupteur éteint : pas de GPS ; entrée annoncée une fois ; nouvel enregistrement,
  nouvelle annonce ; trois passages de suite verts).
- `./gradlew check assembleDebug` vert à 0.4.512 et 0.4.513 ; le run CI de `9330714d` (49137809634) a été annulé par le push suivant ; run CI 49139023002 de `d28864b5`, qui contient les deux, vert, contrôle sur émulateur compris.

**Écarts, à confirmer**

- **Textes non dessinés sur les aperçus** : zone réglementaire « Entre aussi dans 1 zone réglementée (n m). » et, seule,
  « Entre dans 1 zone réglementée », « n m du trajet : ses règles sont dans sa fiche. » (la spec dit « réserve
  naturelle », mais un arrêté de biotope n'en est pas une) ; zone évitée que BRouter traverse quand même : titre
  « Traverse 1 zone de quiétude active », texte « Pas d'autre chemin : Chamois, à préserver … », Voir ; détour inconnu
  (itinéraire rouvert, cache vide) : « Chamois : contournée par l'itinéraire. » ; sans minute de plus : « Chamois :
  détour de 40 m. » ; sans détour : « Chamois : sans détour. ». Recommandation : garder ces textes.
- **Mois** : le mois en cours, pas le mois choisi dans le panneau du calque (la spec dit « le mois choisi, le mois en
  cours par défaut ») : un itinéraire se prépare pour une sortie proche, et l'encart doit venir calque caché.
  Recommandation : garder.
- **Pratiques** : zones de la pratique terrestre (ou sans pratique donnée), quelles que soient les pratiques gardées
  dans le panneau du calque (un itinéraire est à pied, à vélo ou en voiture). Recommandation : garder.
- **Boutons** : au rayon des cartes d'alerte de Partage (le bouton du thème), pas en pilule comme sur l'aperçu.
- **Nom dans l'alerte** : celui de la zone chez Biodiv'Sports (« Chamois ») ; le service ne donne pas de lieu (« · Les
  Plans » de l'aperçu).
- **Poids 100** de BRouter : valeur de départ, à vérifier sur l'émulateur avec BRouter (`tools/emulator/brouter-setup.sh`).

**Ce qui reste**

- Essai sur l'émulateur : itinéraire calculé qui traverse une zone (zones de quiétude enregistrées avec une zone
  hors ligne, BRouter et ses cases), « Éviter », « Voir », « Retirer la zone » ; position simulée qui entre dans une
  zone pendant un enregistrement, interrupteur allumé.
- P41.12.3, .5, .6, .8 à .11 : attendent la brique d'horizon de `p41-relief` (réunion par la session principale).

Code prêt pour l'essai : P41.13.4, P41.13.5 (`d28864b5`)

### 21.7 Correction après l'essai de `d28864b5` (commit `2ae02150`, run CI 49149662288 vert du 2026-12-13 : émulateur API 34, release et debug, sans plantage ni ANR)

**Défauts relevés par la session principale** et ce qui en est fait :

- **Biodiv'Sports répondait HTTP 406** à la demande des zones (`sensitivearea/?format=geojson`) : le client envoyait
  `Accept: application/json`, que le service refuse pour du GeoJSON (200 sans Accept ou en `application/geo+json`,
  relevé au curl par la session principale). Corrigé : les zones sont demandées en `application/geo+json`, les
  pratiques restent en JSON. Test nouveau dans `QuietZonesTest` : un faux serveur qui refuse comme le vrai un Accept
  JSON pour le GeoJSON (il échouait avec l'ancien en-tête).
- **« Alerte à l'entrée d'une zone »** ne répondait qu'à l'interrupteur : toute la ligne (libellé, phrase du dessous,
  interrupteur) l'allume et l'éteint maintenant (`toggleable`, rôle d'interrupteur ; rien de changé à l'écran). Test
  nouveau dans `QuietSettingsPanelTest`.

**Vérifié** : `./gradlew check assembleDebug` vert à 0.4.514 ; run CI 49149662288 de `2ae02150` vert, contrôle sur
émulateur compris.

**Reste à essayer** (bloqué jusqu'ici par le 406) : l'encart de l'itinéraire, « Éviter », « Voir », « Retirer la
zone », le poids 100 avec BRouter, le bandeau d'entrée, le thème sombre et les textes des « Écarts, à confirmer » du
§ 21.6. La zone réelle « Tétras lyre - hiver » près de Chamonix (45,9450–45,9481 N, 6,8625–6,8674 E) convient : en
vigueur de décembre à juin, elle doit donner l'encart en décembre.

Code prêt pour l'essai : P41.13.1 (correction), P41.13.4, P41.13.5 (`2ae02150`)


### 21.8 Corrections après l'essai de `2ae02150` (commit `1ee6ff02`, 0.4.515, run CI 49161339757 vert du 2026-12-13 : émulateur API 34, release et debug, sans plantage ni ANR, moteur natif aux commandes)

**Défauts relevés par la session principale** et ce qui en est fait :

1. **Boutons en pilule** : « Éviter » et « Voir » de l'encart sont des pilules (`CircleShape`), comme l'aperçu validé.
2. **Hauteur de l'encart** : polices, marges et boutons repris de l'aperçu (titre `titleSmall` sur une ligne, phrases
   `bodySmall` sans espacement des lettres et sur trois lignes au plus, icône de 20 dp, pilules de 34 dp). Encart avec
   une ligne : ≈ 111 dp au lieu de 139 dp (≈ 95 dp sur l'aperçu ; l'écart restant est la zone d'appui de 48 dp que
   Material garde autour des boutons, gardée pour l'accessibilité). La carte n'est pas recadrée d'office quand l'encart
   paraît (ce serait bouger la carte sans geste) ; « Voir » la recadre au-dessus du panneau.
3. **Zone évitée sans bord pointillé ni panneau** : cause non trouvée ici. Le GeoJSON de la zone est juste (polygone
   `z = zone` et point `z = sign`, imprimés au test), les couches de l'itinéraire sont posées au-dessus de l'ancre
   `tm-top` sous laquelle vont tous les calques (quiétude comprise), et les mêmes couches dessinent les zones rondes.
   Fait : le panneau se pose toujours **dans** la zone (au milieu de sa boîte, ou du plus large passage intérieur pour
   une zone courbée ; avant, il pouvait tomber hors d'une zone en U ou loin hors de l'écran pour une grande zone),
   angles arrondis du pointillé comme sur l'aperçu. Piste : la session principale note que la CI ne montre aucun
   symbole de MapLibre dans ses captures ; si l'essai de `2ae02150` tournait avant le passage du poste en
   `-gpu host`, le rendu logiciel peut être en cause (panneau = symbole). À revoir sur l'émulateur en `-gpu host`.
4. **Fiche de la zone** : toutes les entités HTML de Biodiv'Sports sont lues (Latin-1, typographie, décimales,
   hexadécimales), y compris celles encodées deux fois (`o&amp;ugrave;` donne « où »), dans la description, le nom, les
   règles et la structure. Les pratiques prennent leur libellé français par une table (« Aerien » donne « Aérien ») ;
   les noms déjà enregistrés sur le téléphone aussi (lecture de la base).

**Planche** `img/questions-textes-itineraire.png` : les textes de l'encart pas encore validés (zone réglementée seule,
zone et zone réglementée, pas d'autre chemin, zone contournée avant la mesure du détour) dans l'encart, plus le mois et
les pratiques comptés, chacun avec la recommandation (garder) et une autre proposition. Textes inchangés en attendant.

![Textes à valider](img/questions-textes-itineraire.png)

**Zone traversée par un sentier avec une variante** : je n'en connais pas de sûre. La zone « Tétras lyre - hiver » près
de Chamonix (§ 21.7) est en vigueur en décembre ; un tracé qui la traverse avec les cases BRouter `E5_N45` doit donner
l'encart ; s'il existe une variante hors de la zone, « Éviter » la prend.

**Vérifié** : tests nouveaux `QuietZonesTest` (entités, libellés), `ZoneCrossingTest` (panneau dans une zone en U),
rendu `ToolsRenderTest.routeQuietTexts` ; `./gradlew check assembleDebug` vert à 0.4.515 ; run CI 49161339757 vert,
contrôle sur émulateur compris.

**Ce qui reste** : réunion de la brique d'horizon du relief (demandée par la session principale), puis P41.12.3, .5,
.6, .8 à .11.

Code prêt pour l'essai : P41.13.4 (corrections), P41.13.1 (HTML, pratiques) (`1ee6ff02`)

### 21.9 Réunion de la brique d'horizon et P41.12.3 (commits `03b448ee` et `fd782f3c`, 0.4.518, run CI 49266455080 vert du 2026-12-14 : émulateur API 34, release et debug, sans plantage ni ANR, moteur natif aux commandes)

**Réunion** de `f4475e8` (`claude/loving-wright-hqyz7u`), faite ici à la demande de la session principale, sans rebase :
conflits gardés des deux côtés (`ZoneRequest` : `dataSets` et `margins` ; `TileInterceptor` et `TileModule` : calques
de données et relief ; `strings.xml` ; ADR-174 et ADR-180 ; journal) ; version de cette branche, recalculée (0.4.517).
Code du relief inchangé. Après la réunion, la fonction `MapScreen` dépassait la taille d'une méthode Java (« Method
too large ») : les effets des zones de quiétude en sortent (`QuietZoneEffects`), sans rien changer à l'écran.

**P41.12.3, horizon d'une antenne** (`fr.toolmap.core.network.RadioHorizon`), lu sur la brique de la vue sans la
modifier : rayons par `Viewshed.compute` avec la réfraction `RADIO` (k = 4/3), l'antenne au-dessus de son sol et le
téléphone à 1,5 m ; par case, l'**angle manquant** (−marge / distance de `Viewshed.clearancesReference`, 0 si vue) et
la **distance de l'obstacle** (premier échantillon du rayon où le maximum courant des pentes atteint celle qui cache la
case) ; perte de diffraction en lame (`RadioModel.knifeEdgeDb`). Tests `RadioHorizonTest` : plateau, mur de 100 m
(angle de son sommet, mur comme obstacle, plus de 20 dB de perte derrière, rien devant), au-delà du rayon.

**Ce que la brique n'a pas** (à demander à la session du relief) :

- **Secteur** (spec § 4.3, point 3) : une antenne loin de la zone lance aujourd'hui tous ses rayons (de l'ordre de
  3 500 pour 30 km) ; un secteur limité aux rayons qui traversent la zone divise le travail par 3 à 10 (prototype).
  Proposition : un paramètre facultatif `rays: IntRange` (ou azimuts de début et de fin) de `Viewshed.compute`.
- Le reste suffit : hauteur d'observateur et de cible, réfraction en paramètre, bandes de distance, moteur natif pour
  les rayons. La boucle par case du réseau passe au moteur natif avec le budget radio (P41.12.4), parité comprise.

**Ce qui reste** : P41.12.4 (balayage des sites, tuiles de niveaux, moteur natif), puis P41.12.5, .6, .8 à .11. Rien
de visible à l'écran dans cette étape : l'essai sur l'émulateur porte sur la réunion (outil du relief, calques de
données et zones de quiétude toujours là).

Code prêt pour l'essai : réunion de la brique d'horizon, P41.12.3 (`fd782f3c`)

### 21.10 P41.12.4 : niveaux d'une zone calculés et gardés (commits `ba2d7eeb`, `e1e94d5c` et `b44d9616`, 0.4.521, run CI 49277202678 de `b44d9616` vert du 2026-12-14 : émulateur API 34, release et debug, sans plantage ni ANR, moteur natif aux commandes, ABI 3)

**Ce qui marche** (spec § 4.4) :
- `CoverageScan` (`:core`) balaie une tuile de calcul (zoom 12, 256 × 256) : pour chaque site d'antennes à moins de
  30 km, l'horizon radio de la brique du relief (`RadioHorizon`, § 21.9), puis le niveau de chaque système en chaque
  point (Hata ou espace libre, diffraction par l'obstacle, diagramme de l'antenne). Dix couches par tuile : quatre
  opérateurs et « Tous », appels et internet. Altitudes lues à zoom 12 jusqu'à 6 km, à zoom 11 jusqu'à 30 km.
- Le calcul par point du budget radio est dans le moteur natif (`coverage.rs`, `CoverageBudget`). Ses résultats sont
  identiques au bit près à ceux du code Kotlin : `EngineParityTest` le vérifie sur six grilles tirées au hasard et un
  appel refusé. Les logarithmes et arcs tangentes passent par des tables communes aux deux langages, pour que les
  arrondis soient les mêmes.
- `LevelTileCodec` : une tuile tient en quelques Ko par couche (en-tête `TMNL`, différences horizontales, deflate).
  Un fichier abîmé ou étranger est refusé.
- `NetworkLevelStore` et `NetworkCompute` (`:data`) gardent les tuiles d'une zone dans
  `datasets/reseau/12/<x>/<y>.niv`. Chaque fichier s'écrit en entier ou pas du tout, avec la date du fichier de
  l'ANFR. Une zone ne calcule que les tuiles qui lui manquent, sauf « Mettre à jour », qui refait tout. L'avancement
  se compte tuile par tuile et le calcul peut s'arrêter entre deux tuiles. Une tuile illisible est signalée
  (`Problems`), puis oubliée.

**Comment c'est vérifié** : `CoverageBudgetTest`, `LevelTileCodecTest`, `NetworkLevelsTest`, `RadioHorizonTest` ;
`cargoTest` (21 tests) ; `EngineParityTest` (15 tests, aucun sauté) ; `./gradlew check assembleDebug` vert ; CI verte,
émulateur compris (lignes « Native engine … abi=3 » et « OK: ToolMap started … native engine in charge » du journal
du job).

**À savoir** :
- Le « trou de couverture » est gardé comme un niveau 4G équivalent (pas de 2 dB), pour que le dessin (P41.12.5) le
  traite comme les autres couches.
- La porte native passe à l'ABI 3. Si la session du relief change aussi l'ABI, la prochaine réunion devra prendre le
  numéro le plus haut et garder les deux fonctions.
- Temps de calcul : 0,4 s par tuile et par site en Kotlin sur la machine de build. Le temps sur l'émulateur avec le
  moteur natif reste à mesurer : il viendra avec le travail en arrière-plan (P41.12.6).

**Ce qui reste** : rien de visible à l'écran dans cette étape (le dessin des niveaux vient avec P41.12.5, le
téléchargement avec la zone avec P41.12.6). L'essai sur l'émulateur porte sur l'absence de régression.

Code prêt pour l'essai : P41.12.4 (`b44d9616`)

### 21.11 Petits points de l'essai de `fd782f3c`, réunion du secteur de rayons, premier pas du dessin du réseau, réponses 22 à 27 (commits `64d6755c`, `e98c4e15`, `3a35287c` et `f991ed5b`, 0.4.524, run CI 49287604843 de `3a35287c` vert du 2026-12-14 : émulateur API 34, release et debug, sans plantage ni ANR, moteur natif aux commandes, ABI 4)

**Petits points de l'essai** (P41.13.4, `64d6755c`) :
1. *Le point de la position cachait le sens interdit* : à moins de 28 dp du point, le panneau passe au milieu de la
   plus large traversée d'un autre parallèle de la zone (quart, trois quarts, puis huitièmes de sa hauteur), toujours
   dans la zone (`AvoidArea.signPoint(lat, lon, mètres)`). La position est relue chaque seconde, et la carte n'est
   redessinée que quand un panneau bouge. `ZoneCrossingTest` vérifie qu'il reste au milieu quand le point est loin,
   qu'il bouge d'au moins 30 m dans la zone quand le point est dessus, et qu'il reste dans la zone quand le point est
   plus large qu'elle.
2. *« Voir » cadrait la zone en partie sous le panneau* : le cadre se mesure maintenant depuis le haut du panneau, son
   décalage et la barre du système compris (avant : sa hauteur seule).
3. *Appui long* : la réunion ne l'a pas changé. Le code est le même que sur la branche du relief (`f4475e8`). Sans
   outil ouvert, l'appui long fait ce que dit le réglage (« Nouveau waypoint » par défaut). Dans l'onglet Soleil de
   « Soleil et vue », c'est un appui simple qui ouvre la fiche du point. La comparaison avec 0.4.292 n'a pas été faite
   ici (pas d'émulateur dans le conteneur).
4. *« Évite 1 zone · détour de … m »* : cet état n'a pas pu être obtenu à l'essai (BRouter n'a pas trouvé de variante).
   Il reste couvert par `RouteQuietCard` et `ToolsRenderTest.routeQuietTexts`.

**Réunion du secteur de rayons** (`e98c4e15`, merge de `9320541f`) : sans rebase. Le code du relief est identique à
celui de `9320541f` (`git diff 9320541f HEAD` vide sur ses fichiers). Conflits du journal (les deux entrées gardées) et
de `version.properties` (numéro de cette session). Le secteur (`Viewshed.compute`, paramètre `sector`) servira au
balayage des antennes lointaines avec la mesure du temps de calcul (P41.12.6).

**Dessin du réseau, premier pas de P41.12.5** (`3a35287c`, spec § 4.1, § 4.4, § 4.7, aperçus 03) :
- `NetworkPaint` (`:core`) et son portage natif (`paint.rs`, porte `networkPaint`). Pour chaque pixel : la classe de
  la carte de l'ARCEP sous le pixel s'il y en a une (mode Auto ; elle seule en Carte ARCEP), sinon les niveaux calculés
  interpolés (bilinéaire) puis les seuils (écart à « bon » 0, −10, −20 dB). Palette de la spec : #BDD9FA, #D6EAFC,
  #EBF5FE ; « aucun » #FCEBEB haché de #EA6161, hachures ancrées sur le monde, raccordées d'une tuile à l'autre. Rien
  n'est dessiné là où rien n'est enregistré. Calcul en entiers seulement (virgule fixe 16.16), identique au bit près
  en Rust (`EngineParityTest` : quatre tuiles des zooms 10 à 17 et le refus d'une fenêtre trop petite).
- `NetworkTileRenderer` (`:data`) lit les tuiles calculées et celles de l'ARCEP, avec l'opérateur choisi ou celui de
  la carte SIM et l'usage du calque, du zoom 10 au zoom 22. Il est branché sur l'intercepteur des tuiles (calque en
  « Produit »).
- **La porte native passe à l'ABI 4.** Si la session du relief change aussi l'ABI, la prochaine réunion devra prendre
  le numéro le plus haut et garder les fonctions des deux côtés.
- Ce qu'on peut regarder à l'essai : rien encore sans calcul ni carte de l'ARCEP enregistrée (le calcul d'une zone
  vient avec P41.12.6, le téléchargement des cartes de l'ARCEP avec la zone est fait depuis P41.12.7 mais leur release
  n'est publiée qu'à la fusion, ADR-124). Le dessin est vérifié par `NetworkPaintTest` et `NetworkTileRendererTest`.

**Réponses de l'utilisateur du 14/12/2026 aux questions 22 à 27** (`questions.md`) : textes de l'encart gardés (cas
1 à 4), mois en cours, pratique « Terrestre ». C'était déjà le comportement codé (`DrawViewModel` lit le mois du jour ;
`ZoneCrossing.PRACTICE_LAND`, ADR-174, point 4). Aucun code n'a changé.

**Ce qui reste de P41.12.5** : ligne « Réseau affiché » de la fiche et son panneau (mode, opérateur, usage, « Ici :
… »), encarts « Pas de carte de l'ARCEP ici » et « Réseau pas encore calculé ici », antennes à partir du zoom 13 et
leur fiche, mots de la légende (aperçus 04 et 06). Puis P41.12.6, .8 à .11.

Code prêt pour l'essai : corrections de l'essai de `fd782f3c` (P41.13.4), réunion du secteur de rayons du relief, P41.12.5 (dessin des tuiles) (`3a35287c`)

### 21.12 P41.12.5 : panneau « Réseau affiché » et ligne de la fiche du calque (commit `3e3299e2`, 0.4.526, run CI 49296780770 vert du 2026-12-14 : émulateur API 34, release et debug, sans plantage ni ANR, moteur natif aux commandes)

**Ce qui marche** (spec § 4.1 et § 4.6, aperçus validés 04-fiche-reseau-A, 04-reseau-affiche et 04-reseau-operateur) :
- Dans la fiche du calque « Réseau mobile », la ligne « Réseau affiché » dit par exemple « Auto · calculé ici · Free ·
  appels et SMS », puis « Antennes ANFR du 03/12/2026 ». Quand rien n'est encore là : « pas encore calculé ici ».
- La ligne ouvre le panneau du bas, fait comme « Zones affichées ». Il contient :
  - le mode (Auto, Calculé, Carte ARCEP), avec sous Auto ce qui est montré ici (« Ici : calculé, pas de carte de
    l'ARCEP enregistrée », « Ici : carte de l'ARCEP du 30/06/2026 ») ;
  - l'opérateur, dans un menu où celui de la carte SIM vient d'abord, coché quand il est choisi ;
  - l'usage ;
  - « Antennes sur la carte · À partir du zoom 13 » (sans effet en Carte ARCEP) ;
  - les quatre classes, avec les mots de l'ARCEP quand sa carte est montrée ici ;
  - la source.

  Revenir à l'opérateur de la carte SIM ou à Auto rétablit la valeur par défaut au lieu de garder une valeur.
- Le panneau « Légende » dit maintenant d'où vient ce qui est dessiné au centre de l'écran (calcul ou carte de l'ARCEP,
  et leurs dates).

**Comment c'est vérifié** : `NetworkSettingsPanelTest` (4 tests). Rendus du code à comparer aux aperçus :
`img/code-04-reseau-affiche.png` (avec 04-reseau-affiche) et `img/code-04-reseau-operateur.png` (avec
04-reseau-operateur ; le menu s'ouvre sous le bouton dans le rendu parce qu'il y a la place, au-dessus dans l'aperçu).
Un écart a été corrigé avant le commit : le bouton de l'opérateur était une pilule large, c'est maintenant un petit
rectangle arrondi comme dans l'aperçu. `./gradlew check assembleDebug` vert, CI verte, émulateur compris.

**À l'essai sur l'émulateur** : Cartes ▸ Données ouvertes ▸ « Réseau mobile », fiche du calque, ligne « Réseau
affiché ». Sans zone calculée, la ligne dit « pas encore calculé ici » et le panneau dit « Ici : pas encore calculé,
pas de carte de l'ARCEP enregistrée ». Mode, opérateur, usage et antennes changent la ligne de la fiche.

**Ce qui reste de P41.12.5** : les encarts « Pas de carte de l'ARCEP ici » et « Réseau pas encore calculé ici », avec
« Télécharger » et « Calculer ici » (ils ont besoin du calcul d'une zone, P41.12.6), puis les antennes à partir du
zoom 13 et leur fiche (aperçu 06).

Code prêt pour l'essai : P41.12.5 (panneau « Réseau affiché », ligne de la fiche) (`3e3299e2`)

### 21.13 — 2026-12-14 : corrections de l'essai de `3a35287c` et `3e3299e2`

**Ce qui marche**, point par point :

1. **Légende en « Carte ARCEP » sans carte ici** : la légende ne prend les mots de l'ARCEP que là où sa carte est
   enregistrée. En « Carte ARCEP » sans carte ici, elle dit « Pas de carte de l'ARCEP ici » et montre les classes du
   calcul, comme le panneau « Réseau affiché ». En « Calculé » sans calcul ici, elle dit « pas encore calculé ici ».
2. **Panneau « Réseau affiché » trop haut** : resserré sur l'aperçu 04-reseau-affiche. Les libellés sont plus petits,
   les espacements font 4 dp, le bouton de l'opérateur fait 32 dp et « Antennes sur la carte » n'est plus en gras.
   Le panneau mesure ≈ 423 dp de haut, contre ≈ 488 dp avant et ≈ 428 dp dans l'aperçu. Dans le menu des opérateurs,
   la ligne cochée est en gras, comme dans 04-reseau-operateur.
3. **Interrupteur des antennes et ligne de la fiche** : c'est le rapport qui était faux. Le § 21.12 disait que les
   antennes changent la ligne de la fiche, ce n'est pas le cas. L'aperçu 04-fiche-reseau-A ne met pas les antennes dans
   la ligne et le code le suit : mode, opérateur et usage changent la ligne, pas l'interrupteur des antennes.
   Le code n'a pas changé sur ce point.
4. **« Voir » avec une réserve dans « Évite »** : « Voir » cadre maintenant ce que nomme le titre de l'encart. Dans
   l'ordre : les zones traversées, puis celles encore traversées, puis les zones évitées, et les réserves seulement
   quand le titre parle d'elles. Une réserve traversée à côté d'une zone évitée n'est qu'une ligne sous le titre :
   elle n'entre plus dans le cadre. La règle découle de votre consigne (« montrer ce dont parle l'encart »), elle ne
   demande donc pas de choix de l'utilisateur.

**Petit point** : le sens interdit s'écartait de la position mais pas des étapes. Il se place maintenant à l'écart de
la position et de toutes les étapes de l'itinéraire (le départ, B, …). Quand aucune place n'est libre, il prend celle
qui est la plus loin de toutes.

**Comment c'est vérifié** :

- `LegendPanelTest`, nouveau, 3 cas : carte de l'ARCEP choisie sans carte ici, carte enregistrée ici, calcul choisi
  sans calcul ici.
- `DrawViewModelTest` : une réserve autour de la zone ; « Voir » cadre la zone, traversée puis encore traversée.
- `ZoneCrossingTest` : le sens interdit s'écarte d'une étape et de la position.
- `NetworkSettingsPanelTest`.
- Rendus refaits : `img/code-04-reseau-affiche.png` et `img/code-04-reseau-operateur.png`.
- `./gradlew check assembleDebug` vert, CI verte, émulateur compris.

**Non testé** : l'état « Évite 1 zone » avec une réserve n'est couvert par aucun test, parce qu'il demande un détour de
BRouter. Il suit la même règle que les trois autres états.

**À l'essai sur l'émulateur** :

- les quatre points ci-dessus ;
- un itinéraire A → B qui passe près d'une zone de quiétude, avec B près du sens interdit.

**Ce qui reste de P41.12.5** : les encarts « Pas de carte de l'ARCEP ici » et « Réseau pas encore calculé ici » (avec
P41.12.6), puis les antennes à partir du zoom 13 et leur fiche (aperçu 06).

Code prêt pour l'essai : corrections de l'essai de `3e3299e2` (légende en Carte ARCEP, panneau compact, « Voir » des
zones évitées, sens interdit écarté des étapes) (`aa431881`)

### 21.14 — 2026-12-14 : antennes à partir du zoom 13 et leur fiche (P41.12.5)

**Ce qui marche** :
- À partir du zoom 13, un petit pylône par support de l'ANFR à l'écran, sur un disque turquoise s'il porte
  l'opérateur dessiné, gris sinon. Les supports sont relus quand la carte s'arrête. Ils se cachent par l'interrupteur
  « Antennes sur la carte », et d'office en mode Carte ARCEP.
- Un appui ouvre la fiche (aperçu 06-fiche-antenne) :
  - « Antenne · <lieu-dit> » et les coordonnées ;
  - une ligne par groupe d'opérateurs ayant les mêmes générations, l'opérateur dessiné d'abord (« Free : 4G, 5G »,
    « Bouygues Telecom et SFR : 2G, 3G, 4G, 5G ») ;
  - « Hauteur 21 m · 3 secteurs : 200°, 240°, 340° » ;
  - en petit, les dates de mise en service, le numéro du support et la date du fichier ;
  - la distance et le cap depuis la position ;
  - « Aller vers ce point », « Alerte de proximité » et « Créer un waypoint ».
- « Créer un waypoint » ouvre la fenêtre d'un nouveau waypoint, remplie du nom de la fiche et, en description, du texte
  de l'ANFR.

**Écarts avec l'aperçu 06** (petits, sans question bloquante) :
1. « Aller vers ce point » a la forme de pilule du bouton de la fiche d'un waypoint de l'application, au lieu du
   rectangle arrondi de l'aperçu. L'aperçu dit « la fiche d'un waypoint » : j'ai suivi la fiche réelle.
2. Le disque porte l'icône d'antenne déjà utilisée dans le panneau « Réseau affiché ». Elle est proche du pylône à
   ondes de l'aperçu, sans être la même.
3. « Alerte de proximité » : les alertes de ToolMap suivent des waypoints. Le bouton demande donc le rayon, puis
   enregistre l'antenne en waypoint et le surveille. Rien n'est enregistré si la fenêtre est fermée sans confirmer.
   Recommandation : garder ce fonctionnement. L'autre choix, une alerte sur un point sans waypoint, demanderait de
   changer le moteur des alertes.

**Comment c'est vérifié** :
- `AntennaSummaryTest` (`:core`) : groupes d'opérateurs, secteurs, dates, points de la carte ;
- `AntennaSheetTest` : fiche complète, et support sans lieu, sans hauteur ni azimut ;
- rendu `img/code-06-fiche-antenne.png`, à comparer à `img/06-fiche-antenne.png` ;
- `./gradlew check assembleDebug` vert, CI verte, émulateur compris (`c4014b05`).

**À l'essai sur l'émulateur** : il faut le fichier des antennes, que l'application télécharge avec le calque « Réseau
mobile » quand la release `donnees-anfr-<date>` existe. Sans cette release, aucun pylône ne s'affiche. Sur le
téléphone, à Chamonix au zoom 13 : pylônes, appui, fiche et ses trois actions.

**Légende (point 1 de la session maître)** : je n'y code ni « Ombre du soleil » ni « Risque d'avalanche », ni le
bandeau du risque. `LegendPanel` reste une liste de sections (`LegendSection`), à laquelle on ajoute une section par
un cas de plus dans `DataLegend.sections` (`:core`, `DataLayers.kt`) et son rendu dans `LegendPanel`.

### Nouveautés

Lignes au format de `docs/specs/app-update.md` § 3.5, pour `nouveautes.md` de la version d'essai :

```markdown
- 🗺️ Calque « Réseau mobile » : où votre opérateur passe, selon le relief
- 🗺️ Antennes sur la carte dès le zoom 13 : touchez-en une pour sa fiche
- 🗺️ Calque « Zones de quiétude » : la faune à préserver ce mois-ci
- 🚶 Un itinéraire signale les zones de quiétude et peut les éviter
```

La première ligne ne sera tout à fait vraie qu'avec le calcul d'une zone (P41.12.6, pas encore codé). D'ici là, le
calque montre la carte de l'ARCEP là où elle est enregistrée. L'alerte à l'entrée d'une zone, éteinte au départ, n'a
pas de ligne (quatre lignes au plus par date) ; si une place se libère : « 🗺️ Alerte à l'entrée d'une zone de
quiétude, à activer dans « Zones affichées » ».

Code prêt pour l'essai : P41.12.5 (antennes à partir du zoom 13 et leur fiche) (`f13a8a14`, CI de `c4014b05`)

### 21.15 — 2026-12-14 : bouton de l'opérateur (essai de `c4014b05`)

**Ce qui marche** : le bouton de l'opérateur du panneau « Réseau affiché » suit l'aperçu 04-reseau-affiche. Le
libellé est noir et en demi-gras (avant : gris, graisse normale) et le bord est net (avant : très clair). Les trois
écarts de la fiche d'antenne (§ 21.14) restent en l'état en attendant la réponse de l'utilisateur.

**Comment c'est vérifié** : `NetworkSettingsPanelTest`, rendu `img/code-04-reseau-affiche.png` refait,
`./gradlew check assembleDebug` vert, CI verte, émulateur compris (run 49355330590).

**À l'essai sur l'émulateur** : Cartes ▸ calque « Réseau mobile » ▸ fiche ▸ « Réseau affiché », bouton sous
« Opérateur ».

Code prêt pour l'essai : P41.12.5 (bouton de l'opérateur) (`735bf084`)

### 21.16 — 2026-12-14 : tailles du bouton et du menu de l'opérateur (essai de `735bf084`)

**Ce qui marche** : comme les aperçus 04-reseau-affiche et 04-reseau-operateur, rien d'autre ne change :
- le libellé du bouton de l'opérateur est à 14 sp en graisse 500 ;
- son bord est #8F9A9E ;
- les lignes du menu des opérateurs sont à 16 sp.

**« Tous les réseaux » en tête du menu sans carte SIM française** : c'est voulu. Le menu commence toujours par
l'opérateur de la carte SIM. Sans carte SIM française, cet opérateur est « Tous les réseaux » (choix 3 a), qui passe
donc en tête au lieu de la fin.

**Comment c'est vérifié** : `NetworkSettingsPanelTest`, rendus `img/code-04-reseau-affiche.png` et
`img/code-04-reseau-operateur.png` refaits, `./gradlew check assembleDebug` vert, CI verte, émulateur compris
(`2b035efa`, run 49374133077).

Code prêt pour l'essai : P41.12.5 (tailles du bouton et du menu de l'opérateur) (`2b035efa`)

### 21.17 — 2026-12-14 : thème sombre et texte à 130 %

**Écrans vérifiés**, en thème sombre et à 130 % (`DarkScreensRenderTest`, rendus `img/sombre-*.png`) :
- panneau « Réseau affiché » et menu de l'opérateur ;
- « Légende » (réseau et zones de quiétude) ;
- fiche d'une antenne et fiche d'une zone ;
- « Zones affichées » ;
- les trois encarts de l'itinéraire (traverse, évite, réserve en plus) ;
- ligne « Données » d'« Enregistrer une zone ».

L'alerte d'entrée dans une zone passe par le bandeau commun des alertes (`FollowHud`), qui prend les couleurs du thème :
aucun code de cette branche n'y écrit une couleur.

**Constats** :
- aucun fond clair écrit en dur sous un texte qui suit le thème, ni l'inverse ;
- les encarts de l'itinéraire prennent les couleurs sombres des alertes (sable sombre, texte ambre clair) ;
- les fiches prennent la couleur de la feuille du bas.

**Corrigé** : à 130 %, le segment « Carte ARCEP » du mode était coupé (« Carte AR… »). Le libellé d'un segment passe
maintenant sur deux lignes, et les trois segments gardent la même hauteur (`img/sombre-04-reseau-affiche.png`). À la
taille normale, rien ne change.

**À choisir par l'utilisateur** (sans code) : dans la fiche d'une zone, les lettres blanches de la barre des mois
sur le vert #43A047 de l'aperçu 08 validé font 3,3 : 1, sous AA (4,5 : 1). C'est le cas dans les deux thèmes. La page
`sombre/mois-variantes.html` (`img/sombre-mois-variantes.png`) montre l'état actuel et deux variantes :
- **A** : aujourd'hui, #43A047 et lettres blanches, 3,3 : 1 ;
- **B** : vert foncé #2E7D32, celui du bord des zones sur la carte, et lettres blanches, 5,1 : 1 ;
- **C** : même vert, lettres vert très foncé #0B2E0E, 4,5 : 1.

Recommandation : B. Le disque vert de la fiche et la légende restent comme ils sont : une icône demande 3 : 1, et le
blanc sur #43A047 l'atteint.

**À noter** : le bord du bouton de l'opérateur, #8F9A9E (aperçu), fait 2,9 : 1 sur le fond clair, juste sous les 3 : 1
d'un contour. Il passe en sombre (5,6 : 1). Je l'ai gardé, puisqu'il vient de l'aperçu validé.

**Réponse de l'utilisateur, 2026-12-14** (question 28, `questions.md`) : « a, garder les trois » pour les trois écarts
de la fiche d'une antenne (§ 21.14). Ils restent tels que codés.

**En passant** : `ToolPanelsTest` (zone à éviter) a échoué une fois dans la suite complète et passait seul. Le test
dessinait le panneau avant que la zone posée n'arrive dans l'état de l'écran. Il attend maintenant la zone : la cause
est corrigée, le test n'a pas été relancé jusqu'au vert.

**Comment c'est vérifié** : `DarkScreensRenderTest` (8 rendus), `NetworkSettingsPanelTest`,
`./gradlew check assembleDebug` vert, CI verte, émulateur compris (`95d2e200`).

Code prêt pour l'essai : thème sombre et texte à 130 % des calques de données (`95d2e200`)

Question pour l'utilisateur : dans la fiche d'une zone de quiétude, la barre des mois (lettres blanches sur vert,
3,3 : 1) passe sous le contraste AA. A garder tel quel, B vert foncé #2E7D32 avec lettres blanches (recommandé), ou C
même vert avec lettres vert très foncé ? (`img/sombre-mois-variantes.png`)

### 21.18 — 2026-12-14 : bord du bouton de l'opérateur, le gris qui atteint 3 : 1

Demande de la session maître : le bord #8F9A9E (aperçu 04-reseau-affiche) fait 2,88 : 1 sur le fond blanc du panneau,
sous les 3 : 1 d'un contour.

**Le gris à peine plus foncé** : #8B969A, chaque canal baissé de 4. Il fait 3,03 : 1 sur le blanc et 5,4 : 1 sur le
fond sombre. C'est le premier gris de cette teinte qui atteint 3 : 1 (#8C979B fait 2,99 : 1).

**Rendu avant et après** : `img/bord-operateur-avant-apres.png`, fait avec le vrai panneau (`NetworkSettingsPanelTest`).
Le changement de couleur n'a servi qu'à ce rendu ; le code garde #8F9A9E.

Question pour l'utilisateur : bord du bouton de l'opérateur, garder #8F9A9E de l'aperçu (2,9 : 1) ou passer à #8B969A
(3,0 : 1, à peine plus foncé) ? (`img/bord-operateur-avant-apres.png`)

### 21.19 — 2026-12-14 : « Calculer ici » et « Télécharger » du réseau mobile (P41.12.6, commit `2df59f78`, 0.4.532)

**Ce qui marche**
- **Fiche du calque « Réseau mobile »** (aperçu 04-fiche-reseau-calculer-ici) : là où rien n'est dessiné au centre
  (mode Auto sans carte de l'ARCEP ni calcul, ou mode Calculé sans calcul), l'encart « Réseau pas encore calculé
  ici » s'affiche sous l'état du calque. Il donne le poids des altitudes (« ≈ 5,3 Mo » pour l'écran de Chamonix :
  37 tuiles, 1 au zoom 12 et 36 au zoom 11) et propose « Calculer ici ». La ligne « Réseau affiché » dit « Auto · pas
  encore calculé ici · … ». Rendus : `img/code-04-fiche-reseau-calculer-ici.png`,
  `img/sombre-04-fiche-reseau-calculer-ici.png`.
- **Calcul** : il tourne en arrière-plan sur l'écran, avec le fichier des antennes (téléchargé d'abord s'il manque).
  Les altitudes sont demandées comme pour une zone et ne sont pas écrites dans le cache des tuiles : elles ne restent
  qu'en mémoire (« effacées après le calcul »). Une altitude déjà enregistrée avec une zone est lue sur place. Une fois
  fini, la carte redessine le calque et la fiche dit « calculé ici ».
- **Panneau « Réseau affiché » en mode Carte ARCEP** (aperçu 04-reseau-affiche-arcep) : sans carte ici, l'encart
  « Pas de carte de l'ARCEP ici » s'affiche sous la légende et au-dessus de la source. Il dit « Elle s'enregistre avec
  les zones hors ligne ; pour cet écran : 1 tuile, ≈ 40 Ko. » et propose « Télécharger ». Le poids est celui des
  tuiles qui manquent, lu dans l'index ; avant l'index, 40 Ko par tuile. Une région sans carte de l'ARCEP n'a pas
  d'encart. Rendus : `img/code-04-reseau-affiche-arcep.png`, `img/sombre-04-reseau-affiche-arcep.png`.
- **Hors ligne** : « Calculer ici » et « Télécharger » sont grisés (spec § 3.5 ; état non dessiné dans les aperçus,
  rendu : `img/code-04-fiche-reseau-hors-ligne.png`).
- **En thème sombre**, l'encart prend le sable sombre des alertes du partage (texte #FAC775 sur #3D2E00).

**Ajout hors aperçu, à valider** : pendant le calcul, une barre d'avancement sous le texte (tuiles faites sur le
total) ; « Calculer ici » attend, grisé (`img/code-04-calcul-en-cours.png`). Sans elle, rien ne dirait que le calcul
tourne. Recommandation : la garder.

**Comment c'est vérifié** : `CoverageScanTest` (37 tuiles et 5,3 Mo pour l'écran de Chamonix, à ± 20 %) ;
`ArcepFilesTest` (poids avant l'index, octets exacts ensuite, 0 une fois téléchargé) ; `DemReliefSamplerTest` (une
altitude enregistrée est lue sur place, les autres partent sans être écrites) ; `NetworkNoticeTest` (fiche, hors
ligne, mode ARCEP, calcul en cours, clair et sombre). `./gradlew check assembleDebug` vert.

**Ce qui reste de P41.12.6** : ligne « Données » d'« Enregistrer une zone », étape « Calcul du réseau mobile » des
Téléchargements, ligne « Données ouvertes » de « Stockage », « Mettre à jour » et âge des données (3 et 6 mois), et
« Calculer ici » au point central (avec P41.12.8). Le temps du calcul sur un téléphone reste à mesurer sur l'émulateur.

### 21.20 — 2026-12-14 : points 11 et 12 de la version d'essai (commit `5cc79269`, 0.4.533)

Relevés par la session de la version d'essai (rapport `p41-integration`, § 5), transmis par la session maître.
- **Point 9, « Carte AR… » à 130 %** : déjà corrigé par `95d2e200` (libellé sur deux lignes). Rien de plus.
- **Point 11, « Zones affichées » à 130 %** : « Vibration et son : Réglages ▸ Alertes » arrivait contre
  l'interrupteur. Un écart de 16 dp sépare maintenant le texte de l'interrupteur, comme dans l'aperçu ; de même pour
  « Antennes sur la carte » de « Réseau affiché ». Rendu : `img/sombre-08-zones-affichees-ecart.png`.
- **Point 12, « Légende » sous un panneau de calque** : la légende se cache tant que « Réseau affiché » ou « Zones
  affichées » est ouvert, et revient à leur fermeture, comme pour « Conditions d'affichage ». La place des panneaux ne
  change pas.

**Comment c'est vérifié** : `DarkScreensRenderTest` ; `./gradlew check assembleDebug` vert. Le point 12 se voit sur
l'émulateur : ouvrir « Légende », puis « Réseau affiché » depuis la fiche du calque, puis le fermer.

**Rendus en français** (remarque de la session maître) : « ≈ 5.3 Mo » ne venait que de la langue des tests ; le
téléphone écrit « ≈ 5,3 Mo » (`formatBytes`, langue du téléphone). `NetworkNoticeTest` tourne en français et le
vérifie mot pour mot ; les rendus `code-04-*` et `sombre-04-*` sont refaits.

Code prêt pour l'essai : P41.12.6 « Calculer ici » et « Télécharger », points 11 et 12 de la version d'essai (`2df59f78`, `5cc79269`, rendus en français dans le commit suivant)

Question pour l'utilisateur : pendant « Calculer ici », garder la barre d'avancement sous le texte de l'encart
(`img/code-04-calcul-en-cours.png`, recommandé) ou ne rien montrer d'autre que le bouton grisé ?

### 21.21 — 2026-12-15 : corrections de l'essai de `14702d6a` (0.4.534)

Essai de la session maître sur l'émulateur, en clair, en sombre et à 130 %. Corrigé, chacun avec un test :
- **Réseau coupé** : « Calculer ici » et « Télécharger » se grisent aussi quand le téléphone n'a ni Wi-Fi ni données
  mobiles, pas seulement en mode hors ligne de ToolMap (spec § 3.5). Ils redeviennent actifs quand le réseau revient.
  Test : `NetworkNoticeTest`.
- **Nombre et unité séparés en fin de ligne** : espace insécable dans « 30 km », « ≈ 5,3 Mo », « 1 tuile, ≈ 40 Ko »
  et dans le poids de la ligne « Données » d'« Enregistrer une zone » (« 9 Ko »). Tests : `NetworkNoticeTest`,
  `SaveAreaDataTest`.
- **Attribution sur la pastille « Légende »** : l'aperçu validé 15 ne la montre pas là. Quand un grand panneau la
  pousse jusqu'aux boîtes du haut, elle n'est plus dessinée ; ailleurs, elle reste à sa place. Test :
  `MapChromeLayoutTest`. Les panneaux restent sous la barre, comme demandé (la version d'essai les place déjà
  au-dessus) ; une fois les deux branches réunies, l'attribution ne devrait plus monter si haut.
- **Après un changement de thème** : l'aire de l'écran se relit dès que la carte est prête. L'encart « Pas de carte
  de l'ARCEP ici » et celui de « Calculer ici » reviennent sans qu'on bouge la carte.

**Données introuvables** : la spec et les aperçus validés ne disent pas ce que voit l'utilisateur quand le fichier
des antennes ou les tuiles de l'ARCEP manquent (pas encore publiés, serveur injoignable). Aujourd'hui, l'échec est
noté au journal, mais rien ne change à l'écran et le bouton reste actif. Rien n'est codé ; voici l'état actuel et
trois variantes, en clair (`img/echec-variantes-clair.png`) et en sombre à 130 %
(`img/echec-variantes-sombre-130.png`) :
- **A** · une ligne dans l'encart (« Le fichier des antennes n'a pas pu être téléchargé. Réessayez plus tard. ») et
  le bouton devient « Réessayer » ;
- **B** · un message en bas de l'écran, l'encart inchangé ;
- **C** · l'encart dit pourquoi, sans bouton.

Recommandation : **A**. L'utilisateur voit la cause là où il a touché, et peut réessayer quand le réseau ou les données
reviennent. B disparaît au bout de quelques secondes ; C empêche de réessayer. Même forme pour « Télécharger » des
cartes de l'ARCEP (« Les cartes de l'ARCEP n'ont pas pu être téléchargées. »).

Code prêt pour l'essai : corrections de l'essai de `14702d6a` (réseau coupé, insécables, attribution, changement de
thème)

Question pour l'utilisateur : quand le fichier des antennes ou les cartes de l'ARCEP n'ont pas pu être téléchargés,
que doit montrer l'encart ? A (une ligne et « Réessayer », recommandé), B (message en bas de l'écran) ou C (l'encart
dit pourquoi, sans bouton) ? (`img/echec-variantes-clair.png`, `img/echec-variantes-sombre-130.png`)

### 21.22 — 2026-12-15 : « Calculer ici » après un changement de thème (essai de `159c1258`)

L'essai de la session maître a montré que la correction 4 ne tenait pas pour la fiche du calque : l'encart « Réseau
pas encore calculé ici » disparaissait au changement de thème et ne revenait qu'en rouvrant la fiche. Le panneau
« Réseau affiché » en mode Carte ARCEP était bon.

**Cause** : l'écran de la carte garde les actions de « Cartes et calques » d'une composition à l'autre. L'état « carte
prête » qu'elles portaient restait celui de la recréation de l'écran, quand la carte n'est pas encore prête. Il est
maintenant lu par une fonction pendant la composition : l'encart revient dès que la carte est prête, sans fermer la
fiche.

**Comment c'est vérifié** : `NetworkNoticeTest` reproduit la recréation (actions gardées, carte pas prête : pas
d'encart ; carte prête : l'encart et « Calculer ici » reviennent). `./gradlew check assembleDebug` vert.

Code prêt pour l'essai : « Calculer ici » après un changement de thème (correction 4 de l'essai de `14702d6a`)

Question pour l'utilisateur : quand le fichier des antennes ou les cartes de l'ARCEP n'ont pas pu être téléchargés,
que doit montrer l'encart ? A (une ligne et « Réessayer », recommandé), B (message en bas de l'écran) ou C (l'encart
dit pourquoi, sans bouton) ? (`img/echec-variantes-clair.png`, `img/echec-variantes-sombre-130.png`, § 21.21)

### 21.23 — 2026-12-15 : remarques de l'essai de `1846eb74`

L'essai de la session maître est conforme, sans défaut. Réponses à ses deux remarques (aucun changement de code) :

1. **Titres coupés par « … » à la police 1,3.** Les aperçus validés sont tous à la police 1,0, et les titres y
   tiennent sur une ligne : « Zones de quiétude de la faune » (`img/08-fiche-calque-quietude.png`), « Tétras-lyre · Rif
   Nel » (`img/08-fiche-zone.png`). Aucun aperçu ne montre un titre sur deux lignes, donc ce n'est pas un écart :
   rien n'est changé. Le titre d'une fiche de calque est l'en-tête commun à toutes les fiches de « Cartes et calques »
   (une ligne, « … » au bout), comme pour toute carte au nom long. Le nom d'une zone a déjà deux lignes au plus avant
   le « … » : une réserve naturelle au nom très long les dépasse à la police 1,3. À montrer à l'utilisateur ; une
   autre règle (plus de lignes, ou le nom entier) passerait par un aperçu.
2. **« Antennes sur la carte » allumé en Auto, éteint en Carte ARCEP.** C'est voulu, mais ce n'est pas un réglage par
   mode : il n'y a qu'un réglage. En mode Carte ARCEP, les antennes ne sont pas dessinées et l'interrupteur se montre
   éteint et grisé, comme dans l'aperçu validé `img/04-reseau-affiche-arcep.png` (« Les antennes se cachent dans ce
   mode », spec § 4.7). Revenu en Auto ou en Calculé, il reprend l'état choisi par l'utilisateur.

Code prêt pour l'essai : « Calculer ici » et « Télécharger » avec leurs corrections (`1846eb74`, essai conforme)

Question pour l'utilisateur : quand le fichier des antennes ou les cartes de l'ARCEP n'ont pas pu être téléchargés,
que doit montrer l'encart ? A (une ligne et « Réessayer », recommandé), B (message en bas de l'écran) ou C (l'encart
dit pourquoi, sans bouton) ? (`img/echec-variantes-clair.png`, `img/echec-variantes-sombre-130.png`, § 21.21)

### 21.24 — 2026-12-15 : le réseau mobile dans « Enregistrer une zone » (`498d3374`)

**Ce qui marche** (spec § 6, aperçu validé `img/10-enregistrer-zone-A.png`) : « Données » offre le calque « Réseau
mobile » de la pile, coché d'office, dans le mode de son calque.
- **Auto ou Calculé** : « Réseau mobile · calculé », « 37 tuiles d'altitudes à télécharger · 5,3 Mo, effacées après le
  calcul · 3 Ko gardés » (altitudes de la zone et des 30 km autour ; niveaux gardés : les cases de la zone au zoom 12,
  10 couches, spec § 4.4).
- **Carte ARCEP** : « Réseau mobile · carte ARCEP », « 1 tuile à télécharger · 40 Ko · ARCEP du 30/06/2026 ». Tant que
  l'index de l'ARCEP n'est pas sur le téléphone, la date n'est pas connue et la ligne s'arrête au poids.
- **Total** : ces tuiles et ce poids comptent dans le total en tête du panneau ; décocher la ligne les retire.
- **À l'enregistrement** : le réseau de la zone se calcule (ou ses cartes de l'ARCEP se téléchargent) en arrière-plan
  de l'application, après un « Calculer ici » en cours s'il y en a un. Les altitudes ne sont pas gardées.

**Comment c'est vérifié** : `CoverageScanTest` (≈ 3 Ko de niveaux pour le cadre de l'aperçu 10), `SaveAreaDataTest`
(lignes calculée et ARCEP, total, décocher) ; capture `img/code-10-enregistrer-zone-donnees.png`, à comparer à l'aperçu
10. CI 49528407776 verte, émulateur : release et debug lancés, sans plantage ni ANR, moteur natif aux commandes.

**Ce qui reste** : l'étape « Calcul du réseau mobile » des Téléchargements (le calcul d'une zone ne se voit pour
l'instant que sur la fiche du calque), les niveaux supprimés avec la zone, la ligne « Données ouvertes » du
Stockage, « Mettre à jour » et l'âge des données.

Code prêt pour l'essai : réseau mobile dans « Données » d'« Enregistrer une zone » (`498d3374`)

Question pour l'utilisateur : quand le fichier des antennes ou les cartes de l'ARCEP n'ont pas pu être téléchargés,
que doit montrer l'encart ? A (une ligne et « Réessayer », recommandé), B (message en bas de l'écran) ou C (l'encart
dit pourquoi, sans bouton) ? (`img/echec-variantes-clair.png`, `img/echec-variantes-sombre-130.png`, § 21.21)

### 21.25 — 2026-12-15 : Couches 33, titres coupés par « … » à la police 1,3 (aperçus, sans code)

**Recommandation** : le nom d'une zone entier, sans limite de lignes (la fiche défile, le nom est ce qu'on cherche à
lire) ; dans la bande des fiches de « Cartes et calques », le titre sur **deux lignes au plus** (« … » au bout de la
deuxième), et seulement dans cette bande-là : les autres panneaux gardent leur titre sur une ligne.

**Aperçus** (état actuel à gauche, proposé à droite ; 411 dp et 360 dp, police × 1,3) : `img/couches33-titres-clair-130.png`,
`img/couches33-titres-sombre-130.png`. Rendus des vraies bandes de l'application pour l'état actuel ; pour l'état
proposé, la même bande et la même tête de fiche avec le seul nombre de lignes changé. Nom de réserve choisi pour sa
longueur (« Réserve naturelle nationale de la Haute Chaîne du Jura »), aucune position.

**Ce que la variante change ailleurs** :
- **Bande des fiches** (`BackBand`, 4 usages) : la fiche d'une carte ou d'un calque, et les pages « Hors ligne » de
  « Cartes et calques ». Une carte au nom long (aperçu : « Carte topographique IGN des Alpes du Nord ») s'y lit
  entière aussi ; la bande passe alors de 56 à ≈ 88 dp, la carte au-dessus perd cette hauteur. Un titre court ne
  change rien, à toutes les polices.
- **Les autres panneaux** (`PanelBand` sans flèche de retour : menu, légende, « Réseau affiché », « Zones affichées »,
  « Conditions d'affichage », « Enregistrer une zone », croquis…) ont des titres fixes et courts : rien ne change
  pour eux si la variante ne touche que la bande des fiches. L'appliquer à tous les panneaux ne changerait rien de
  visible aujourd'hui, sauf pour un titre fait d'un nom donné par l'utilisateur (le point d'intérêt d'un dessin).
- **Fiche d'une zone** : seule la tête de la fiche grandit ; le reste (distance, période, pratiques) descend d'autant.

Aucun code avant la réponse de l'utilisateur.

Question pour l'utilisateur : titres coupés par « … » en grande police (Couches 33) : garder l'état actuel, ou les
écrire entiers (nom d'une zone sans limite, titre des fiches de cartes et calques sur deux lignes au plus,
recommandé) ? (`img/couches33-titres-clair-130.png`, `img/couches33-titres-sombre-130.png`)

### 21.26 — 2026-12-15 : réponses Couches 29 à 33 (`9fd6aac2`, 0.4.538)

Réponses de l'utilisateur du 15/12/2026 (9e page), toutes sur la recommandation ; codées fidèlement aux aperçus :
- **Couches 29 b** : la barre des mois d'une zone de quiétude est en vert foncé #2E7D32, lettres blanches (5,1 : 1) ;
  le disque de la fiche et la légende gardent leur vert. Une zone réglementaire garde son violet. Comparaison :
  `img/couches29-mois-comparaison.png` (aperçu validé B, code en clair et en sombre à 130 %).
- **Couches 30 b** : le bord du bouton de l'opérateur passe à #8B969A (3,0 : 1). Comparaison :
  `img/couches30-bord-comparaison.png`.
- **Couches 31 a** : la barre d'avancement pendant « Calculer ici » reste telle que codée (`img/code-04-calcul-en-cours.png`).
- **Couches 32 a** : sans fichier des antennes, l'encart « Réseau pas encore calculé ici » dit « Le fichier des
  antennes n'a pas pu être téléchargé. Réessayez plus tard. » et son bouton devient « Réessayer » ; de même pour les
  cartes de l'ARCEP (« Les cartes de l'ARCEP n'ont pas pu être téléchargées. »). La ligne s'efface au nouvel essai.
  Une panne d'écriture sur le téléphone reste notée au journal sans ligne (ce n'est pas une donnée introuvable).
  Comparaison : `img/couches32-echec-comparaison.png` ; en sombre à 130 % : `img/code-couches32-echec-sombre-130.png`.
- **Couches 33 a** : le nom d'une zone s'écrit entier, sur autant de lignes qu'il lui faut ; le titre des fiches de
  « Cartes et calques » (carte ou calque, pages « Hors ligne ») passe sur deux lignes au plus. Les autres panneaux
  gardent leur titre sur une ligne. Comparaison à 360 dp × 1,3 : `img/couches33-titres-comparaison-360.png` ; en
  sombre : `img/code-couches33-titres-360-sombre.png`, `img/code-couches33-titres-411-sombre.png`.

**Comment c'est vérifié** : `ChoicesCouchesTest` (chaque réponse, clair, sombre, 130 %, 360 et 411 dp),
`NetworkNoticeTest` (« Calculer ici » sans fichier des antennes : la ligne et « Réessayer », actif) ;
`./gradlew check assembleDebug` vert ; CI 49640933165 verte, émulateur : release et debug lancés, sans plantage ni
ANR, moteur natif aux commandes. La pastille « Légende » n'a pas bougé (Pente 35, aperçu de la version d'essai).

Code prêt pour l'essai : réponses Couches 29 à 33 (`9fd6aac2`)

### 21.27 — 2026-12-16 : fin du codage sans questions (P41.12.6, .8, .10, .3)

Méthode du 16/12/2026 transmise par la session maître : tout ce qui reste est codé sans attendre de réponse ; chaque
question ouverte prend la recommandation, marquée « (choix par défaut) » ci-dessous et dans la section pour
l'utilisateur. Ce qui était validé est codé tel quel.

**P41.12.6 (fini, `b4dead7d`)**
- « Téléchargements » : une zone qui garde le réseau montre l'étape « Calcul du réseau mobile » (en attente, « 1 sur
  3 », fait, échec en rouge). Le calcul (mode Auto ou Calculé) ou les cartes de l'ARCEP (mode Carte ARCEP) se font
  dans le travail du téléchargement, après les tuiles, plus au moment d'« Enregistrer ».
- Âge des données (aperçu 21-mise-a-jour-6-mois, recommandation : comme dessiné, choix par défaut) : au-delà de
  6 mois pour « Zones affichées » et de 3 mois pour « Réseau affiché », la date passe en rouge avec « il y a N mois »
  et « Mettre à jour » remplace le chevron ; grisé hors ligne. « Mettre à jour » redemande les zones de l'écran, ou
  un fichier des antennes plus récent puis le calcul de l'écran s'il a changé.
- Hors ligne, case jamais demandée (aperçu 21-hors-ligne-pas-de-donnees, choix par défaut) : « Pas de données ici :
  enregistrez la zone » ; en ligne, une case sans zone : « Aucune zone ici · Biodiv'Sports du … ».
- « Stockage » (aperçu 21-stockage-donnees, choix par défaut) : ligne « Données ouvertes » sous les cartes, une ligne
  par jeu (« Zones de quiétude de la faune · 48 Ko · Données Biodiv'Sports du … », « Réseau mobile · 2,6 Mo ·
  Antennes ANFR du … ») et « Mettre à jour » (zones des zones enregistrées redemandées, réseau recalculé si le
  fichier des antennes a changé). Cachée tant qu'aucune donnée n'est sur le téléphone.
- Niveaux du réseau calculés hors d'une zone enregistrée (« Calculer ici ») : un cache de 7 jours, comme les zones
  de quiétude ; ceux d'une zone supprimée partent après le même délai, « Annuler » de la suppression les retrouve
  (choix par défaut ; spec § 3.3 : « supprimer la zone supprime ce qu'aucune autre zone ne garde »).
- Le poids d'une base SQLite compte son journal (`-wal`) : une base tout juste écrite pesait 0 ; une base des zones
  illisible ne fait plus tomber la ligne « Zones affichées » (`Problems.expected`).

**P41.12.8 (fini, `49a3f67c`)** : ligne du réseau dans le menu du point central, conforme aux aperçus validés 05
(note 10). Rendus : `img/code-05-point-central-ligne.png`, `img/code-05-point-central-options.png`,
`img/code-05-point-central-pas-calcule.png`. Écarts, choix par défaut : la ligne lit les niveaux calculés, aussi en
mode Carte ARCEP (le calcul est la seule donnée par point du téléphone) ; « Free : bon ici » et « Pas de réseau Free
moyen à moins de 5 km » s'affichent en bas de l'écran (message court) ; la cible d'« Aller vers » est nommée
« Réseau Free moyen », sa pastille dit distance, cap et dénivelé comme toute cible.

**P41.12.10 (fini, `58f0cf40`)** : « Dernière position sans réseau (calcul) » sous un membre qui n'est pas « En
ligne » et dont la dernière position tombe dans une case « aucun » de « tous les réseaux » (appels), conforme à
l'aperçu 11. Calcul fait sur ce téléphone avec les niveaux déjà calculés : rien n'est envoyé, rien n'est dit là où
le réseau n'est pas calculé (choix par défaut).

**P41.12.3 (fini, `f2864ce5`)** : une antenne hors de la tuile calculée ne lit que les rayons qui la
traversent (secteur du relief réuni le 2026-12-14) : mêmes niveaux au bit près, calcul plus court. Rien à l'écran.

**Ce qui reste, et pourquoi**
- **Fichier des antennes et cartes de l'ARCEP** : ils viennent des releases `donnees-anfr-<date>` et
  `donnees-arcep-<trimestre>` du dépôt public, qui ne seront publiées qu'avec l'accord de l'utilisateur (à la
  fusion, ADR-124 et ADR-173). L'interrogation directe de data.anfr.fr par le téléphone a été écartée par
  l'utilisateur (choix 13 b, ADR-172). Sans elles, « Calculer ici » et « Télécharger » s'arrêtent sur la ligne
  « … n'a pas pu être téléchargé » et « Réessayer » ; le réseau calculé ne s'affiche donc pas encore sur un vrai
  téléphone.
- **P41.12.9 (calage)** : il compare le calcul aux cartes de l'ARCEP sur des zones témoins ; les serveurs des
  données (ANFR, ARCEP) ne sont pas joignables depuis la session cloud. À faire au poste ou en CI, une fois les
  releases publiées.
- **P41.12.11 (favori « Couverture »)** : sa pile réunit des calques d'autres sessions (risque d'avalanche, ombre du
  soleil) qui ne sont pas sur cette branche ; la consigne interdit de fusionner les autres branches. À faire après
  la réunion des branches par la session maître.
- **Mesures** : temps du calcul d'une zone sur l'émulateur (avec et sans secteur), à faire au poste.

**Comment c'est vérifié** : `DataAgeTest`, `NetworkLevelsTest`, `NetworkWorkTest`, `DownloadScreenTest`,
`DataAgeRowTest`, `StorageScreenTest`, `NetworkAtPointTest`, `CenterNetworkTest`, `ShareScreensTest`,
`CoverageScanTest` ; `./gradlew check assembleDebug` vert à chaque commit ; CI 49739919448 de `49a3f67c` et CI 49745203729 de `093b1737` (qui contient `58f0cf40` et `f2864ce5`) vertes, contrôle
sur émulateur compris : release et debug lancés, au premier plan, sans plantage ni ANR, moteur natif aux commandes.
L'APK de debug est l'artefact `toolmap-debug-apk` du dernier run vert de la branche (seul le dernier reste).

## 22. Pour l'utilisateur : ce qui a changé

Sur le téléphone, avec la version de debug de ce run :

- **Téléchargements** : une zone enregistrée avec le réseau mobile montre une étape de plus, « Calcul du réseau
  mobile », avec son avancement (« 1 sur 3 ») ; si une donnée manque, la ligne le dit en rouge.
- **Enregistrer une zone** : la ligne « Données » dit ce que le réseau mobile coûtera (tuiles d'altitudes,
  effacées après le calcul, et ce qui est gardé), ou les cartes de l'ARCEP à télécharger.
- **Zones affichées** et **Réseau affiché** (fiche du calque) : des données de plus de 6 mois (zones) ou de 3 mois
  (antennes) ont leur date en rouge, « il y a N mois », et un bouton « Mettre à jour » (grisé hors ligne) (choix
  par défaut).
- **Zones affichées hors ligne** : là où rien n'a été enregistré, « Pas de données ici : enregistrez la zone » ;
  là où le service n'a aucune zone, « Aucune zone ici · Biodiv'Sports du … » (choix par défaut).
- **Stockage** : une ligne « Données ouvertes » sous les cartes, avec le poids et la date des zones de quiétude et
  du réseau mobile, et « Mettre à jour » (choix par défaut).
- **Menu du point central** (appui sur le rond au centre, calque « Réseau mobile » affiché) : une ligne « Free : bon
  · tous les réseaux : bon ▾ » ; en l'ouvrant : « Réseau le plus proche » (lance « Aller vers » sur l'endroit le
  plus proche où votre opérateur passe au moins moyen, à 5 km au plus), « Tous les opérateurs ici » (une ligne par
  opérateur) et « Réseau affiché… ». Là où rien n'est calculé : « Réseau pas encore calculé ici ▾ » et « Calculer
  ici · ≈ 4,4 Mo ».
- **Partage de position** : sous un membre silencieux dont la dernière position tombe là où aucun réseau ne passe
  (d'après le calcul), « Dernière position sans réseau (calcul) » en rouge (choix par défaut : rien n'est dit là où
  le réseau n'est pas calculé).
- **Calcul du réseau** : plus rapide pour les antennes lointaines, mêmes résultats (rien à voir à l'écran).
- **Ce qui manque pour essayer le réseau calculé et les cartes de l'ARCEP** : le fichier des antennes et les cartes
  de l'ARCEP ne sont pas encore publiés ; ils le seront avec votre accord, à la fusion. D'ici là, « Calculer ici »
  et « Télécharger » affichent « … n'a pas pu être téléchargé » avec « Réessayer », et le menu du point central dit
  « Réseau pas encore calculé ici ». Les zones de quiétude, elles, marchent dès maintenant.
- **Pas encore fait** : le favori « Couverture » (il attend les calques du risque d'avalanche et de l'ombre du
  soleil, d'autres sessions) et le calage du calcul sur les cartes de l'ARCEP (il attend les données publiées).

Code prêt pour l'essai : P41.12.6 (fini), P41.12.8, P41.12.10 et P41.12.3 (secteur), version 0.4.543 (`f2864ce5`), APK
de debug du dernier run vert de la branche

## 23. État à l'arrêt (16/12/2026)

Arrêt demandé par l'utilisateur (« Wrap up tout les sous session, nous allons passer à 1 seul session ») et transmis
par la session maître. Aucun travail en cours : l'arbre de travail était propre à l'arrêt, rien n'est laissé hors
commit.

**Fini et vérifié** (CI verte, contrôle sur émulateur compris : release et debug lancés, sans plantage ni ANR,
moteur natif aux commandes ; essai sur téléphone par l'utilisateur encore à faire) :
- P41.12.1 (socle des calques de données, pastille « Légende »), P41.12.3 (horizon radio et secteur de rayons),
  P41.12.4 (budget radio, balayage, niveaux gardés, moteur natif), P41.12.5 (dessin, panneau « Réseau affiché »,
  antennes à partir du zoom 13), P41.12.6 (« Calculer ici », « Télécharger », ligne « Données » d'« Enregistrer une
  zone », étape « Calcul du réseau mobile », âge des données et « Mettre à jour », « Données ouvertes » du
  Stockage), P41.12.7 (cartes de l'ARCEP : workflow, format, téléchargement, dessin), P41.12.8 (point central),
  P41.12.10 (membre silencieux) ;
- P41.13.1 à P41.13.5 (zones de quiétude : données, calque, enregistrement avec la zone, itinéraire, alerte) ;
- réponses de l'utilisateur Couches 29 à 33.
- Détail et écarts : § 21 ; ce que l'utilisateur voit : § 22.

**Commencé et non fini** : rien dans le code. Dans le plan, les lignes P41.12 et P41.13 de `docs/PLAN.md` restent 🔄
tant que l'utilisateur n'a pas essayé la version sur son téléphone.

**Reste à faire**
- Essai par l'utilisateur de la version de debug du dernier run vert, et corrections qui en sortiront.
- P41.12.11, favori « Couverture » : sa pile réunit le risque d'avalanche et l'ombre du soleil des sessions
  `p41-pente-zone` et `p41-relief`, absents de cette branche ; à faire une fois les branches réunies (ADR nouveau
  prévu, spec § 3.7 ; renommer l'interrupteur « Couverture » du panneau « Hors ligne… » en « Zones enregistrées »,
  choix 18 a).
- Essai sur émulateur avec BRouter des zones de quiétude sur un itinéraire (§ 21.6, « Ce qui reste »), poids 100 de
  BRouter à vérifier.

**Bloqué, et pourquoi**
- **Données de l'ANFR et de l'ARCEP** : les releases `donnees-anfr-<date>` (ADR-124) et `donnees-arcep-<trimestre>`
  (ADR-173) du dépôt public ne sont publiées qu'avec l'accord de l'utilisateur (prévu à la fusion). Sans elles,
  « Calculer ici » et « Télécharger » s'arrêtent sur « … n'a pas pu être téléchargé » et « Réessayer » ; le réseau
  calculé et les cartes de l'ARCEP ne se voient pas sur un téléphone. L'appel direct de data.anfr.fr par le
  téléphone est écarté (choix 13 b, ADR-172).
- **P41.12.9, calage** du calcul sur les cartes de l'ARCEP : il faut les deux jeux de données ; leurs serveurs ne
  sont pas joignables depuis une session cloud. À faire au poste ou en CI après publication.
- **Mesure du gain** (moteur natif du balayage, secteur de rayons, temps du calcul d'une zone) : pas d'émulateur en
  session cloud ; à mesurer au poste (`tools/perf/E-engine.sh`, puis un « Calculer ici » chronométré).

**Dernier commit et CI** : `49c50369` (rapport § 21.27 et § 22), version 0.4.543 (code : `f2864ce5`) ; CI
49749641494 verte, contrôle sur émulateur compris ; APK de debug : artefact `toolmap-debug-apk` du run. Ce commit-ci
(section 23) est poussé avec `[skip ci]` : il ne change que le rapport.

**Pièges pour reprendre**
- Écrire l'entrée du journal **avant** le build (son titre est dans l'empreinte des sources) ; lancer
  `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug`, puis vérifier `CI=true ./gradlew help`.
  `docs/specs`, `docs/previews` et `docs/PLAN.md` ne sont pas dans l'empreinte ; les fichiers de test, si.
- Ne pas modifier de source pendant un build lancé en arrière-plan : le numéro de version ne correspondrait plus.
- La CI annule le run en cours d'une branche à chaque push (`concurrency`, `cancel-in-progress`) : attendre la fin
  d'un run avant de pousser si l'on veut garder son vert et son APK ; seul le dernier artefact `toolmap-debug-apk`
  reste.
- Tests Robolectric : rendus avec `@GraphicsMode(NATIVE)` ; qualificatif `fr-rFR-…` pour les nombres à la française ;
  `formatBytes` est décimal et met une espace simple (« 4,4 Mo ») ; la fausse adresse `tiles.toolmap.local` est
  refusée par le proxy (normal).
- Les tests qui ouvrent la base des zones de quiétude depuis `MapsPanelFixture` peuvent lire après l'effacement du
  dossier de test : `DataAgeRowTest` crée le dossier et attend la fin avant de fermer ; les lectures de la carte
  passent par `catchExpected` (SQLiteException).
- Le poids d'une base SQLite compte son journal `-wal` (sinon 0 juste après l'écriture).
- `ZoneJob.network` est le dernier champ de `ZoneJob` (des appels positionnels existent).
- Les niveaux calculés hors d'une zone enregistrée sont un cache de 7 jours (`NetworkWork.forgetOldLevels`) ; ceux
  d'une zone supprimée partent après le même délai.
- Ne pas déplacer la pastille « Légende » : la session de la version d'essai en préparait l'aperçu (Pente 35).
