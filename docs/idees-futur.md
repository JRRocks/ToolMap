# Idées pour plus tard

> **À ne lire que sur demande de l'utilisateur** (règle du 2026-10-24, `CLAUDE.md`). Rien ici n'est planifié : une idée
> retenue devient une tâche de `docs/PLAN.md` (ou d'un `docs/plan-*.md`) et quitte ce fichier.

## Partage de position

- **Outil SOS** distinct de l'Alerte (2026-10-24) : sonnerie et vibration forcées même en silencieux et en « Ne pas
  déranger » (accès demandé une fois à Android), plein écran sur l'écran verrouillé.
- **Prévenir la permanence d'un membre perdu** (2026-10-24) : notification quand un membre ne donne plus signe de vie
  depuis N minutes. Limite physique : en montagne, le téléphone ne capte pas toujours ; on travaille d'abord sur le
  contexte d'une station de ski.
- **Permanence d'écoute sur PC** (2026-10-24) : la fonction de la permanence (refuge) pourrait tourner sur un PC ; pour
  l'instant, application mobile seulement.
- **Transports alternatifs** (ancien P8.9) : derrière une interface `PeerTransport`, Nearby Connections (Bluetooth /
  Wi-Fi, sans internet). Meshtastic (LoRa) en est sorti : tâche P41.11 depuis le 2026-12-08.
- **Serveur pour la signalisation seulement** (ancien P13.6) : le serveur ne sert qu'à la signalisation, puis liaison
  WebRTC directe quand elle réussit.
- **Synchronisation des traces** entre membres d'un groupe (ancien « Bonus »).
- **Restes de P21** (phase close le 2026-10-24, détail dans `docs/specs/p21-corrections.md` et
  `docs/plan-partage.md` § 6) :
  - (c) « Pas de position GPS depuis N min », alertes de l'économiseur de données et de la batterie « restreinte »
    (aperçu complémentaire jamais validé) ;
  - (o) dire aux autres membres que la position est suspendue (champ dans `PING`, visible chez eux) ;
  - (t) « … est connecté(e) » affiché à chaque reconnexion ; temps relatif « il y a … » dans la langue du système ;
  - (j) 7 Mio téléchargés en 2 s au retour au premier plan, à analyser ; (k) repli sur la localisation réseau quand
    le GPS cale (contredit ADR-019), à décider ;
  - sans effet visible : âge des trames jugé à l'heure du serveur, minuteries sur `elapsedRealtime` ;
  - revoir sur le téléphone les corrections l à r et les alertes de 0.4.69, et (g) pendant une heure de partage ;
  - nouveau test en direct : rebrancher `:debugkit` (ADR-072) ; écran gardé allumé en arrière-plan (P21.6, fenêtre
    `FLAG_KEEP_SCREEN_ON`) et petits points du debug (`p21-corrections.md` § Petits points).

- **« Opération » : montrer les positions et les messages reçus** (point 0 des propositions ; 2026-12-08 :
  « laisser tel quel — A garder pour plus tard, opérations n'est pas ma priorité ») : chaque téléphone reçoit et
  garde les positions et les messages des autres membres (`OperationController`), mais aucun écran ne les montre ;
  la couche de la carte, les messages et l'alerte ont été dessinés et validés (P39, tours 2 à 4). D'ici là, R1 et
  R11 de `docs/RECETTE.md` ne s'observent pas tels qu'ils sont écrits.
- **Finitions « Entre amis »** (A9, plus tard, 2026-12-08) : cercle de précision sur la carte, distance et direction
  dans la liste des membres ; un membre dont le GPS se tait reste « En ligne » ; voir aussi (t) ci-dessus.
- **Alarme d'immobilité** (N9, plus tard, 2026-12-08 : « Cela peut signifié une pause, à revoir l'idée
  différemment ») : le téléphone immobile pendant un temps choisi (chute, malaise) sonne, puis alerte le groupe avec
  la position. À repenser : une immobilité peut n'être qu'une pause.
- **Laisse et zones** (N10, plus tard, 2026-12-08) : alerte quand un membre s'éloigne de plus de X m de son chef ou
  du groupe, ou sort d'une zone dessinée ; le membre et le chef sont prévenus.
- **Secteurs et terrain couvert** (N11, plus tard, 2026-12-08) : en « Opération », des secteurs confiés chacun à un
  groupe (à sa couleur), et le terrain déjà parcouru (traces élargies de la largeur de balayage).

## Cartes et calques

- **Gomme de couleur et comparaison de deux cartes** (reste de l'ancien P11.5 ; le mode de fusion est devenu P26).
- **Emprise dessinée sur la carte** dans l'assistant d'ajout de carte (reporté de P4.4).
- **Reprojection** des sources en CRS spécifique (Lambert 93, Suisse LV95…) (ancien « Bonus »).
- **Import** GeoTIFF, KMZ calibrés, PDF géoréférencé, images à calibrer : photo d'un plan calée par 2 ou 3 points
  (ancien « Bonus » ; reproposé le 2026-12-08 comme I2, laissé ici par l'utilisateur).
- **Noms de lieux sans réseau** (A11, plus tard, 2026-12-08) : avec une zone hors ligne, ses noms de lieux tirés
  d'OpenStreetMap (sommets, cols, refuges, lacs, villages ; quelques Mo par massif) : recherche sans réseau, position
  donnée par rapport au lieu nommé le plus proche.
- **Jusqu'où en une heure ?** (N13, plus tard, 2026-12-08) : depuis un point, la zone atteignable à pied en 30 min,
  1 h, 2 h, par les chemins (BRouter) ou hors sentier selon la pente.
- **Bulletins d'avalanche des autres pays** (ancienne P41.1.9, plus tard, réponse Pente 23 c du 2026-12-14) : services
  EAWS en CAAML v6 (JSON, sans clé) de la Suisse (SLF), de l'Euregio, de l'Autriche et de la Bavière, de l'Italie
  (AINEVA) et du Val d'Aran ; licence de chaque service à lire avant, lecteur à tester sur de vrais bulletins (la
  session cloud ne les joignait pas). Détail : `docs/specs/slope-zone-maps.md` § 5.8.
- **Impression dans un CRS projeté** (Lambert 93 / UTM) avec grille droite (ancien « Bonus »).

## Performance

- **Mémoire des tuiles multi-zoom composées** et lecture parallèle de leurs sources (ancien P15.9, M5) : seulement si
  les scénarios T1 / T2 montrent que les tuiles composées coûtent cher.
- **GPS de la boîte d'altitude, alertes adaptatives** (PF5, PF6 : non mesurables sur émulateur), APK `arm64` de debug
  (PF7), Réglages découpés (PF8) (ancien P15.10) : après les mesures de batterie sur téléphone (`performance.md` §7).
- **Fiabilité et batterie** (A3, plus tard, 2026-12-08 ; revue du 2026-11-08) : un itinéraire calculé de 35 000 à
  45 000 points peut empêcher la bibliothèque de se lire ; « Aller vers » resimplifie tout le chemin chaque seconde ;
  la liste des traces est recalculée à chaque changement ; dans un groupe, l'écran principal se redessine chaque
  seconde. Corriger et mesurer avant et après sur l'émulateur.

## Divers

- **Raccourcis Android** (A5, plus tard, 2026-12-08) : appui long sur l'icône (« Enregistrer une trace », « Partager
  ma position », « Ma position ») ; tuile des réglages rapides pour l'enregistrement.
- **Touches de volume** (A6, plus tard, 2026-12-08) : zoomer, créer un waypoint à sa position ou recentrer, avec des
  gants.
- **Choix de la langue** et traduction anglaise de l'interface (reporté de P9.7, ancien « Bonus ») : interface en
  français seulement pour l'instant.
- **Detekt** (reporté de P0.4, ADR-008) : à rouvrir quand detekt 2.0 sera stable.

- (2026-11-09, P38, ADR-119) Un cœur Rust commun à Android et à iOS (la branche iPhone a réécrit en Swift ce que `:core` fait en Kotlin) ; lecteurs GPX / KML / GeoJSON en Rust (import de gros fichiers 3 à 5 fois plus rapide, extensions XML à conserver) ; champ de distance des glyphes en Rust ; `GetPrimitiveArrayCritical` ou accès direct aux pixels d’un `Bitmap` (`jnigraphics`) pour éviter les copies de tableaux.

## Écartées (ne pas reproposer)

- **Viser un lieu avec le téléphone** (N5, « non », 2026-12-08) : visée par l'appareil photo, ligne de visée jusqu'au
  relief, croisement de deux visées, inclinomètre.
- **Fiche secours** (N14, « non », 2026-12-08) : écran plein pour dicter une position au 112, lecture à voix haute.
