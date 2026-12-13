# Captures de l'application réelle, pour les aperçus de P41

Prises le 2026-12-08 par la session principale, sur l'émulateur du poste (Android 16, 1080 × 2400 px à 420 dpi,
soit 411 × 914 dp). Application : APK de debug 0.4.293 de la CI, en français. Position fixée au centre de Chamonix,
lieu public. Rien de privé. JPEG (qualité 90), à la taille de l'écran.

Elles servent aux sessions cloud, qui n'ont pas d'émulateur : dessiner l'état actuel d'après l'écran réel, et poser
un élément nouveau à sa vraie taille, sur la vraie carte. Pour les récupérer sur sa branche :
`git fetch origin conception/groupes-hierarchiques && git checkout origin/conception/groupes-hierarchiques -- docs/previews/p41-captures`.

| Fichier | Ce qu'il montre |
|---|---|
| `carte.jpg` | La carte : boîtes des coordonnées, de l'échelle et du GPS (avec la ligne du baromètre), pastille d'enregistrement en haut à droite, zoom en bas à droite, barre du bas. |
| `carte-suivi-763hPa.jpg` | La boîte GPS à 763,38 hPa (pression réglée sur l'émulateur), sous le bandeau de suivi d'une trace. |
| `position-panneau.jpg` | Le panneau « Positionnement » (bouton Position), pendant un enregistrement. |
| `position-panneau-sombre.jpg` | Le même panneau en thème sombre. |
| `reglages-alertes.jpg` | Réglages ▸ Alertes, avec la barre d'état et la barre de gestes. |
| `alerte-bandeau.jpg` | Une alerte quand l'application est ouverte : bandeau « Arrivée … Compris » sur la carte. |
| `menu.jpg` | Le Menu : « Plus » replié, réglages, interrupteurs, rangée de quatre tuiles (Masquer, Verrouiller, Imprimer, Mesurer). |
| `menu-plus.jpg` | Le Menu avec « Plus » déplié : Nouveautés, Signaler une erreur, Mises à jour, Diagnostic des tuiles. |
| `reglages-unites.jpg` | Réglages ▸ Unités : format de position, distance, surface, cap, pente (pourcents par défaut), pression ; barre d'état et onglets. |

Série du même jour, prise pendant l'essai de la conception « Sans réseau » : position simulée à L'Alpe d'Huez
(lieu public), groupe de partage d'un seul membre créé réseau coupé, nom de l'appareil « sdk_gphone64_x86_64 ».

| Fichier | Ce qu'il montre |
|---|---|
| `fiche-waypoint.jpg` | La fiche d'un waypoint sur la carte voilée, barre d'état visible : « Sans nom », « 112,0 km », flèche, « cap 211° SW », « depuis votre position », « Aller vers ce point », « Alerte de proximité », « Modifier ». |
| `nouveau-waypoint-clavier.jpg` | « Nouveau waypoint » (point central ▸ « Créer un waypoint… ») : fenêtre de 320 dp centrée, carte et barre du bas voilées, clavier ouvert sur « Nom ». |
| `menu-point-central.jpg` | Le menu du point central : coordonnées et « DD ▾ », « 1844 m · relief », trois lignes, Copier / Partager / Ouvrir avec. |
| `pastille-coordonnees-menu.jpg` | Le menu de la boîte des coordonnées : « Copier les coordonnées », « Partager cette position », « Format suivant DD ▸ DM ». |
| `recherche-coordonnees.jpg` | « Recherche » (onglet Traces ▸ champ du haut) avec des coordonnées tapées : aide, « Sur mon téléphone », « Position · à 112,0 km », clavier. |
| `partage-groupe-serveur-injoignable.jpg` | Partage de position dans un groupe, réseau coupé : « Partage actif · 0 connecté(s) », « Serveur injoignable (réseau coupé ?) » en rouge, « Envoyer une alerte au groupe », « Batterie de ToolMap optimisée », Messages, « Partager dans le groupe », « Inviter » flottant. |
| `reglages-partage-ce-que-voient.jpg` | Réglages du partage ▸ « Ce que les autres voient » déplié : « Votre nom », les avatars, « Importer une image… », « Couleur de l'icône… ». |
| `carte-pastille-partage.jpg` | La carte pendant ce partage : pastille « ⚠ Partage actif · 0 connecté(s) » sous les boîtes ; boîte GPS avec la ligne du baromètre (« 1013,25 hPa »). |

Série prise pendant l'essai de la conception « Interface » : premier lancement d'une installation neuve (centre de la
France, position par défaut), puis Chamonix (lieu public).

| Fichier | Ce qu'il montre |
|---|---|
| `premier-lancement-clair.jpg` | Le premier lancement, thème clair : la France sur OpenStreetMap au zoom 5, « 46.50000, 2.50000 », échelle, anneau du centre, + −, barre du bas ; aucune demande d'autorisation, barres du système masquées. |
| `premier-lancement-sombre.jpg` | Le même premier lancement, thème sombre. |
| `carte-mode-nuit-60.jpg` | « Mode nuit » à 60 %, thème sombre, zoom 11 : seule la carte s'assombrit ; boîtes, anneau, + − et barre gardent leur éclat. |
| `menu-mode-nuit-sombre.jpg` | Le Menu, thème sombre, « Mode nuit » allumé (« Carte assombrie à 60 % »). |
| `menu-mode-nuit-clair.jpg` | Le Menu, thème clair, « Mode nuit » allumé. |
| `reglages-affichage-sombre.jpg` | Réglages ▸ Affichage, thème sombre, avec la barre d'état : Thème (Système / Clair / Sombre, sans coche), « Mode nuit de la carte » et son curseur à pas de 10 % (60 %), Couleurs du fond d'écran, Mode gants, Fond opaque des menus, Masquer la barre d'état, Masquer la barre de navigation, Afficher par-dessus l'écran verrouillé, Garder l'écran allumé sur la carte. |
| `enregistrer-une-zone.jpg` | « Enregistrer une zone », thème clair : extérieur voilé, quatre poignées rondes, « 17,6 Mo », « 529 tuiles à télécharger · 37 déjà stockées », « 5,7 Go libres », zoom maximal, cartes, « Enregistrer la zone ». |

| Fichier | Ce qu'il montre |
|---|---|
| `carte-sombre.jpg` | La carte en thème sombre au centre de Chamonix, pendant un enregistrement (trace rouge, pastille « 2 min · 0 m ») : boîtes sombres, boîte GPS avec la ligne du baromètre, + − sombres à signe turquoise, barre du bas. |

Waypoints, bibliothèque, partage dans le groupe, stockage et sauvegarde (0.4.293, émulateur, 411 × 914 dp, 2026-12-08 ; fichier d'essai `fixtures/gpx/cerknicko-jezero.gpx`, waypoint « Aiguille du Midi » créé pour l'essai) :

| Fichier | Ce qu'il montre |
|---|---|
| `waypoint-fiche-menu.jpg` | La fiche d'un waypoint (« Aiguille du Midi », 3842 m) sur la carte voilée, barre d'état et boîtes visibles ; le ⋮ s'ouvre **vers le haut**, collé au bord droit : Partager, Exporter, Masquer, Supprimer. |
| `waypoint-modifier-dialogue.jpg` | « Modifier le waypoint », centré, carte et barre du bas voilées : icône, Nom, coordonnées en DD à 6 décimales, altitude et crayon, Description, Annuler / Y aller / Enregistrer (clavier rentré ; clavier sorti : `nouveau-waypoint-clavier.jpg`). |
| `waypoint-sur-la-carte.jpg` | Le même waypoint sur la carte, fiche fermée, à 1:10,527 : un disque rouge d'environ 24 dp, sans nom affiché à côté. |
| `waypoint-fiche-sombre.jpg` | La fiche du waypoint en thème sombre. |
| `groupe-partager-dans-le-groupe.jpg` | « Partage de position » d'un groupe d'essai (1 membre, « Serveur injoignable (réseau coupé ?) ») et la feuille « Partager dans le groupe » : Nouveau waypoint · Au centre de la carte, Nouveau tracé · Dessiné sur la carte, Nouveau croquis · Au stylo, Un favori…, Partager un des miens… |
| `groupe-envoyer-un-waypoint.jpg` | « Partager dans le groupe » ▸ Waypoints, « Aiguille du Midi » cochée, et le dialogue « Envoyer au groupe » : Nom, « Waypoint · 2 h · Silencieux », Annuler / Envoyer. |
| `bibliotheque-ligne-menu.jpg` | « Traces et waypoints » et le ⋮ d'un waypoint : Modifier…, Afficher sur la carte, Renommer, Déplacer vers…, Exporter en GPX…, Partager, Supprimer. |
| `bibliotheque-dossier-menu.jpg` | Le ⋮ d'un dossier : Renommer, Nouveau sous-dossier, Déplacer vers…, Exporter en GPX…, Partager, Supprimer. |
| `bibliotheque-sombre.jpg` | « Traces et waypoints » en thème sombre. |
| `stockage-menu.jpg` | « Stockage hors ligne » : « 2,6 Go utilisés sur 8,3 Go », « Tuiles de ToolMap : 7,9 Mo · 4 cartes », cartes de la plus lourde à la plus légère, le ⋮ d'une carte (Exporter, Effacer les tuiles de plus de 30 j, Tout effacer), environ 222 dp de large. Les nombres décimaux s'écrivent avec une virgule. |
| `stockage-tout-effacer-confirmation.jpg` | La confirmation de « Tout effacer » : le nom de la carte en titre (« SnowBase Map »), aligné à gauche, sans icône, « Elles ne seront plus disponibles hors ligne. », Annuler / Confirmer en pétrole. |
| `sauvegarde-carte-cochee.jpg` | « Sauvegarde et restauration » ▸ Sauvegarder : « 7,0 Mo fichier .zip », jauge Données / Cartes hors ligne (turquoise), rubriques cochées, cartes hors ligne avec leurs vignettes, OpenStreetMap cochée (6,9 Mo). |
| `hors-ligne-clair.jpg` | Le panneau « Hors ligne » (« Tuiles stockées sur ce téléphone ») en thème clair, sur la carte à Chamonix : interrupteurs « Mode hors ligne » et « Couverture » éteints (pouce et contour gris foncé), puis « Enregistrer une zone », « Téléchargements — Aucun en cours », « Stockage — 7,9 Mo de tuiles ». |
| `telechargements.jpg` | « Téléchargements » : barre de titre sans aucune action, « Terminés », une zone au nom donné par l'application (« Zone du 8 déc. 2026 à 18:11 », « 19 tuiles · 299 Ko · OpenStreetMap · le 8 déc. »), bouton « Nouvelle zone ». |
| `telechargements-menu.jpg` | Le ⋮ d'une zone terminée : une seule ligne, « Retirer de la liste — Les tuiles restent sur le téléphone ». |

« Rando Hiver » et réglages, pour la pente, l'avalanche, la zone et la saison (0.4.293, émulateur, 411 × 914 dp, 2026-12-08 ; position simulée au Tour, 45.97860, 6.95670). Les cartes au zoom 14 ont toutes le même cadrage, les mêmes boîtes et les mêmes boutons que `rando-hiver-z14-reference.jpg` : une seule chose change de l'une à l'autre.

| Fichier | Ce qu'il montre |
|---|---|
| `rando-hiver-z14-snowbase-toutes-altitudes.jpg` | SnowBase Map à toutes les altitudes (« Tous les zooms · toutes altitudes ») : la vallée dessinée par SnowBase au lieu du SCAN 25. |
| `reglages-onglets-fin.jpg` | Réglages, barre d'onglets défilée au bout : « …pères · Position · Enregistreur · Alertes · Stockage » (9 onglets, d'Unités à Stockage) ; page Unités dessous, avec la barre d'état. |
| `reglages-stockage.jpg` | L'onglet « Stockage » : « Emplacement de stockage — Mémoire du téléphone », puis « Sauvegarde et restauration… ». |
| `cartes-disponibles-calques.jpg` | Cartes disponibles ▸ « ✓ Calques » : groupes ouverts avec leur crédit et leur taille (« Cartes OpenStreetMap » 4,3 Mo, « France · Cartes officielles IGN » 3,8 Mo, « Autres cartes » 686 Ko), interrupteurs et ⋮, « Ajouter une carte ». |
| `cartes-et-calques-rando-hiver-modifie.jpg` | « Cartes et calques » avec le favori modifié : « Rando Hiver (modifié) · 5 cartes », puce en pointillé avec un point, « Ajoutée depuis le favori », « Mettre à jour » et « + Nouveau… ». |
| `carte-position-eteinte.jpg` | La carte en thème clair, GPS éteint, à Chamonix (45.92370, 6.86940), « 1:21,036 », barre « 200 m » : deux boîtes blanches seulement (coordonnées, échelle), + − ronds blancs en bas à droite, barre du bas sombre ; ni boîte GPS ni pastille d'enregistrement. |
| `carte-position-eteinte-sombre.jpg` | La même carte en thème sombre : boîtes et + − sombres. |
| `cartes-disponibles-calques-sombre.jpg` | Cartes disponibles ▸ « ✓ Calques » en thème sombre, installation neuve : « Fond : OpenStreetMap · 1 calque » ; trois groupes (« Cartes OpenStreetMap » 164 Ko, « France · Cartes officielles IGN » 259 Ko, « Autres cartes » 135 Ko), IGN Pentes allumé, « Ajouter une carte ». |
| `cartes-et-calques-sombre.jpg` | « Cartes et calques » en thème sombre, sur la France entière (46.50000, 2.50000), zoom 7 : « 2 cartes · 2 dessinées au zoom 7 », favoris « Rando été » et « Rando Hiver », « Du dessus vers le dessous » : IGN Pentes (montagne) puis OpenStreetMap, chacun avec poignée, œil et › ; « Enregistrer comme favori… », « Cartes disponibles », « Hors ligne… ». |
| `fiche-calque-sombre.jpg` | La fiche du calque « IGN Pentes (montagne) » en thème sombre : « 1re carte sur 2 », « Actif au zoom 7 — Visible à tous les zooms », opacité « 50 % », lignes « Conditions d'affichage », « Couleurs », « Ordre » (↑ ↓), « Plus ». |
| `fiche-calque-plus-sombre.jpg` | La même fiche, menu « Plus » ouvert : « Détails », « Forcer la mise à jour », « Ne plus afficher les autres », « Ne plus afficher » (en rouge). |
| `hors-ligne-sombre.jpg` | Le panneau « Hors ligne » (« Tuiles stockées sur ce téléphone ») en thème sombre, sur IGN Pentes à Chamonix : interrupteurs « Mode hors ligne » et « Couverture », puis « Enregistrer une zone », « Téléchargements — Aucun en cours », « Stockage — 11,8 Mo de tuiles ». |
| `enregistrer-zone-cartes-depliees-clair.jpg` | « Enregistrer une zone » en thème clair, liste des cartes dépliée : « 15,1 Mo », « 562 tuiles à télécharger · 44 déjà stockées », « 5,7 Go libres », zoom maximal 19 ; IGN Pentes (montagne) et OpenStreetMap cochées, chacune avec ses zooms, ses tuiles et sa barre de 0 à 19 ; « Enregistrer la zone ». |
| `enregistrer-zone-cartes-depliees-sombre.jpg` | Le même écran en thème sombre. |
| `cartes-et-calques-calque-masque.jpg` | « Cartes et calques » en thème clair à Chamonix, zoom 16 : IGN Pentes masqué (œil barré, ligne grisée), OpenStreetMap visible, « 1 dessinée au zoom 16 ». |
| `itineraire-vide.jpg` | L'éditeur d'itinéraire réel, vide : « Itinéraire · Points : 0 · 0 m », interrupteur « Suivre les chemins (BRouter) » avec « BRouter n'est pas installé » et « Installer », consigne, quatre boutons carrés « Ajouter ici », « Déplacer ici », « Supprimer le point », « Main levée », puis ↶ ↷, « Outils ▾ » et « Enregistrer » (grisé). |
| `waypoint-ici-message.jpg` | Traces ▸ « Waypoint ici » à L'Alpe d'Huez (45.09428, 6.07030), « 1:10,674 », barre « 100 m » : le waypoint est enregistré tout de suite, message « « Waypoint 1 » enregistré · 1843 m » avec « Modifier » au-dessus de la barre du bas. |
| `recherche-menu-actions.jpg` | Recherche de « 45.0921, 6.0703 » : « Sur mon téléphone », la ligne « 45.09210, 6.07030 — Position · à 112,0 km » et son menu ⋮ ouvert : « Voir sur la carte », « Aller vers », « Enregistrer comme waypoint ». |
| `aller-vers-pastille.jpg` | « Aller vers » Planpraz depuis Chamonix (45.92643, 6.85888), « 1:84,138 », barre « 500 m » : les trois boîtes en haut à gauche, puis, dessous, la pastille « Vers Planpraz — 5,94 km par les chemins · ↑ 990 m · 4 h 04 — arrivée 23:43 · recalcul dans 1 min 33 » (flèche, randonneur, « Arrêter ») ; chemin rouge, anneau du centre, + −, barre du bas sans onglet allumé, sans barre d'état. |
| `aller-vers-pastille-sombre.jpg` | La même carte en thème sombre : boîtes et pastille sombres (« arrivée 23:44 · recalcul dans 16 s »), + − sombres. |
| `aller-vers-enregistrement-hors-chemin.jpg` | « Aller vers » pendant un enregistrement : puce « 2 min · 1,42 km » à droite, sur la ligne de la boîte des coordonnées ; pastille « Vers Planpraz — 4,08 km par les chemins · ↑ 740 m · 3 h 00 — arrivée 22:43 · recalculé à l'instant », puis, empilée dessous, la pastille « Hors du chemin (102 m) : nouveau chemin calculé » ; la trace en cours est violette. |
| `enregistrement-panneau-ouvert.jpg` | La puce d'enregistrement touchée : panneau « 2 min · 1,42 km · 0,0 km/h · 61 m » (Durée, Distance, Vitesse, Dénivelé +), « Pause » et « Arrêter », posé par-dessus les boîtes et la pastille « Aller vers ». |
| `suivi-hors-de-la-trace.jpg` | Suivi d'une trace : bandeau rose pâle « Hors de la trace — À 155 m de la trace (limite : 50 m) » avec le bouton texte « Compris », au-dessus de la pastille « Suivi : Randonnée · Sortie du 8 déc. 2026 à 19:41 » (barre de progression, « Arrivé », « Hors de la trace : 158 m » en rouge, « Sens inverse », « Arrêter ») ; puce « 4 min · 2,43 km ». |
| `suivi-sens-inverse-arrive.jpg` | Le suivi de la trace en cours après « Sens inverse » : barre vers 45 %, mais « Arrivé » et « Écart : 15 m » (vu une fois sur l'émulateur, à reproduire) ; la trace suivie garde sa couleur. |
| `enregistrer-une-trace-dialogue.jpg` | Le dialogue « Enregistrer une trace », centré, 320 dp, panneau Position voilé derrière : « Activité » (Marche, Randonnée, Course à pied, Trail, Toutes…), « Nom » « Sortie du 8 déc. 2026 à 19:41 », « Précision des points » (Précise, Normale cochée, Espacée, Économie), « Annuler », « Démarrer ». |
| `aller-vers-feuille-depart.jpg` | La feuille de départ d'« Aller vers » : « Aller vers Planpraz — 5,94 km · ↑ 990 m · 4 h 04 · arrivée 23:43 », « Par les chemins » et « À vol d'oiseau », profils (Randonnée, Vélo, VTT, Voiture…), « Recalculer toutes les » 1, 2, 5 ou 10 min, « Partir ». |
| `notification-aller-vers.jpg` | La notification d'« Aller vers » dans le volet d'Android 16 (découpe, 1080 × 230) : icône du lanceur de ToolMap (calques en couleurs) sur un disque clair, « ToolMap est actif en arrière-plan • now », « Vers Planpraz · 5,94 km · arrivée 23:44 », chevron pour déplier à droite. |
| `position-panneau-enregistrement.jpg` | Le panneau « Positionnement » pendant un enregistrement (puce « 8 min · 3,07 km ») : « Position en temps réel — ± 5 m · alt. 1056 m · GPS + baromètre », « La carte suit » (Libre, Suivi, Boussole, Explorer), « Enregistreur de trace — En cours · 8 min · 3,07 km », « Baromètre — Corrige l'altitude du GPS · calée », « Caler l'altitude… », « Partage de position — Aucun groupe ». |
| `trace-fiche.jpg` | La fiche d'une trace « Randonnée · Sortie du 8 déc. 2026 » : 1,42 km, 61 m, 0 m, 27 min ; profil d'altitude « De 982 m à 1043 m » (sans espace dans les milliers) ; « Afficher sur la carte », « Tous les chiffres », « Télécharger autour de cette trace », « Imprimer le long de cette trace… », « Suivre cette trace — Alerte d'écart », « Modifier le tracé », « Inverser le sens ». |
| `reglages-reperes-aller-vers.jpg` | Réglages ▸ Repères, partie « Aller vers un point » : « Par les chemins (BRouter) », « Profil — Randonnée », « Recalculer toutes les — 2 min », « Recalculer si je m'écarte de plus de — 50 m », « Vibrer en quittant le chemin » ; au-dessus, « Flèches de sens », « Liseré autour des traces », « Sans données BRouter ». |
| `reglages-enregistreur.jpg` | Réglages ▸ Enregistreur : « Avertissement de perte de signal », « Demander l'activité », « Réinitialiser les statistiques du segment », « Mode tableau de bord — L'enregistrement s'arrête et reprend avec l'application ». |
| `reglages-alertes-sombre.jpg` | Réglages ▸ Alertes en thème sombre : « Alerte de proximité », « Rayon par défaut » (100 m), « Alerte d'écart de trace », « Écart toléré » (50 m), « Vibration », « Son ». |
| `alpe-carte.jpg` | La carte centrée sur L'Alpe d'Huez (45.09210, 6.07030, lieu public), « 1:10,674 », barre « 100 m », sans pastille : boîte GPS dépliée « ±5 m ↑ 1823 m · GPS (0 sat.) » et ligne du baromètre « 1013,25 hPa ↑ 1823 m » (baromètre calé à 1824 m, l'altitude du relief à ce point ; il dérive d'un mètre), repère de position au centre, + − à droite, barre du bas. |
| `alpe-carte-sombre.jpg` | La même carte en thème sombre : boîtes, + − et barre du bas sombres ; les tuiles de la carte restent claires. |
| `alpe-position-panneau.jpg` | Le panneau « Positionnement » au même point : « Position en temps réel — ± 5 m · alt. 1823 m · GPS + baromètre », « La carte suit » (Libre choisi, Suivi, Boussole, Explorer), « Enregistreur de trace — Arrêté », « Baromètre — Corrige l'altitude du GPS · calée », « Caler l'altitude… », « Partage de position — Aucun groupe ». |
| `alpe-position-panneau-sombre.jpg` | Le même panneau en thème sombre. |
| `alpe-menu-point-central.jpg` | Le menu du point central à L'Alpe d'Huez : « 45.09210, 6.07030 » avec « DD », « 1824 m · relief », « Définir comme cible », « Créer un waypoint… », « Mesurer depuis ici », puis « Copier », « Partager », « Ouvrir avec ». |
| `alpe-nouveau-waypoint-clavier.jpg` | « Créer un waypoint… » depuis ce menu : dialogue « Nouveau waypoint », nom « Waypoint 1 » sélectionné, « 45.092100, 6.070298 » avec « DD », « 1824 m · relief » avec le crayon, « Ajouter une description », « Annuler », « Y aller », « Enregistrer » ; clavier ouvert (Gboard, « FR • EN »), carte voilée derrière. |

Série du 2026-12-09, sur cartes libres (licences des cartes, choix 1 a) : prise par la session principale sur
l'émulateur du poste, APK de debug 0.4.293 de la CI, thème clair, sans barre d'état ; JPEG de qualité 92, couleurs
4:4:4, sans métadonnées. Dans le favori « Rando Hiver », OpenStreetMap remplace le SCAN 25, retiré de la pile ; la
position est simulée au Tour (lieu public), avec le cadrage des captures retirées pour les trois premières.

| Fichier | Ce qu'il montre |
|---|---|
| `osm-z14-ign-pentes-30.jpg` | « Rando Hiver » sur OpenStreetMap au Tour (45.97860, 6.95670), « 1:84,059 », barre « 500 m », boîte GPS « ±5 m ↑ 1802 m » : IGN Pentes à 30 %, SnowBase au-dessus de 1550 m, traces de ski et pistes ; mêmes boîtes, boutons et repères, au pixel près, que la capture retirée `rando-hiver-z14-reference.jpg`. |
| `osm-z14-ign-pentes-100.jpg` | La même vue, IGN Pentes à 100 %. |
| `osm-z14-sans-ign-pentes.jpg` | La même vue, IGN Pentes masquée (œil). |
| `cartes-et-calques-osm.jpg` | « Cartes et calques » sur cette vue : « Rando Hiver (modifié) · 5 cartes — 5 dessinées au zoom 14 », du dessus vers le dessous IGN Pentes (montagne), Traces_ski_yeti_api, Pistes Layer, SnowBase Map, OpenStreetMap (« Ajoutée depuis le favori ») ; « Mettre à jour », « + Nouveau… », « Cartes disponibles », « Hors ligne… ». |
| `fiche-rando-ete-ign-pentes.jpg` | La fiche de la première carte du favori « Rando été », sur la France entière (46.50000, 2.50000), zoom 7, GPS éteint, où seules IGN Pentes et OpenStreetMap sont dessinées : « IGN Pentes (montagne) — Rando été · 1re carte sur 6 », « Actif au zoom 7 — Visible à tous les zooms », opacité « 31 % », « Conditions d'affichage — Tous les zooms · toutes altitudes », « Couleurs — Normal · couleurs retouchées », « Ordre — 1re sur 6 », « Plus ». |
| `traces-panneau-osm.jpg` | Le panneau « Traces et waypoints » (onglet Traces) sur OpenStreetMap seule, à Chamonix (45.92370, 6.86940), « 1:84,142 », barre « 500 m », GPS éteint : recherche, tuiles « Waypoint ici », « Croquis », « Dessiner un itinéraire », « Liste des traces et waypoints », « Importer un fichier… », « Tout afficher sur la carte ». |

## Retirées le 2026-12-09

Choix de l'utilisateur du 2026-12-09 (licences des cartes, question 1, réponse a) : les captures qui montrent le
SCAN 25 de l'IGN, ou une autre carte IGN de la clé `ign_scan_ws` (« IGN Cartes », SCAN 25 Touristique), sortent
du dépôt ; l'historique git les garde. Les captures de remplacement se prennent sur des cartes libres
(OpenStreetMap, IGN Pentes), à la demande des sessions. Retirées : `cartes-et-calques-rando-hiver.jpg`, `conditions-snowbase.jpg`, `conditions-zoom-altitude-et-ou.jpg`, `conditions-zoom-altitude-sombre.jpg`, `croquis-forme-zone.jpg`, `dialogue-zoom-du-calque.jpg`, `fiche-ign-pentes.jpg`, `rando-hiver-z10-chamonix-zermatt.jpg`, `rando-hiver-z11-chamonix.jpg`, `rando-hiver-z14-ign-pentes-100.jpg`, `rando-hiver-z14-mode-nuit.jpg`, `rando-hiver-z14-reference.jpg`, `rando-hiver-z14-sans-ign-pentes.jpg`, `rando-hiver-z14-sans-snowbase.jpg`, `rando-hiver-z14.jpg`.

Captures du 2026-12-13 pour la session des couches (§ 15.4), émulateur, release 0.4.292, OpenStreetMap, positions de test à Chamonix : `couches-15.4-1-itineraire-brouter-osm.jpg` (éditeur d'itinéraire avec BRouter, panneau des chiffres et carte) ; `couches-15.4-2-bandeau-hors-trace-osm.jpg` (suivi d'un itinéraire, bandeau « Hors de la trace » : lalerte