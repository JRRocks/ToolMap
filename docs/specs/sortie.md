# Spécification — Sortie : heure de demi-tour, retour par le même chemin, veilleur (P41.6, P41.7, P41.8)

> **Statut** : conception de la session cloud `p41-sortie` (2026-12-08), **en attente des choix de l'utilisateur**.
> Aucun code de l'application n'est écrit. Aperçus : `docs/previews/p41-sortie/` (`index.html` et `img/`) ; questions :
> `docs/previews/p41-sortie/questions.md` ; rapport, tâches et décisions proposées : `docs/previews/p41-sortie/rapport.md`.
> Propositions d'origine : `docs/plan-propositions-2026-12.md` § 3.4 (N4, A8, N8). Les exemples (lieux, noms, heures)
> sont inventés.

## 0. En bref

| | Ce que l'on voit | Ce qui le permet |
|---|---|---|
| **P41.6, heure de demi-tour (N4)** | Pendant « Aller vers » ou « Suivre cette trace » : « Demi-tour avant 13:30 · coucher 16:54 », une alerte 30 min avant puis à l'heure, avec « Revenir par le même chemin » | Allure apprise sur les traces enregistrées (plat, montée, descente, pauses, rythme du jour) ; heure de la nuit hors ligne (coucher du soleil, crépuscule ; soleil derrière les crêtes quand `p41-relief` l'aura) |
| **P41.7, revenir par le même chemin (A8)** | « Revenir par le même chemin » sous « Enregistreur de trace » dans le menu Position ; guidage à l'envers sur la trace en cours, alerte d'écart comprise | Le suivi de trace existant (`TrackFollower`, `AlertEngine`) sur un instantané de la trace en cours |
| **P41.8, veilleur (N8)** | Avant de partir, on confie sa sortie (heure de retour, marge, itinéraire) à un membre du groupe « Entre amis » ; sans « Je suis rentré » à l'heure plus la marge, **son** téléphone sonne : dernière position, itinéraire, quoi dire au 112 | Une trame chiffrée de plus dans le groupe, gardée sur le serveur de coordination comme les points du groupe ; l'alarme est réglée **dans le téléphone du veilleur** : elle sonne même si le randonneur n'a plus ni batterie ni réseau |

Les trois se tiennent : l'alerte de demi-tour propose le retour par le même chemin, et l'heure de retour confiée au
veilleur peut servir d'heure limite au demi-tour (§ 2.3).

## 1. Ce qui existe (lu dans le code le 2026-12-08)

- **Temps de marche** : `TrackStatsCalculator.estimateWalkMillis` (`core/.../track/TrackStats.kt`), règle DIN 33466
  (4 km/h à plat, 300 m/h en montée, 500 m/h en descente ; le plus long des temps horizontal et vertical plus la moitié
  du plus court), sur la distance 2D et la montée et la descente lissées (médiane sur 5 points, hystérésis de 5 m).
  Affiché dans « Aller vers » (`GoTo.progress`), le résumé d'un itinéraire (`RouteSummary`) et la fiche d'une trace
  (`TrackDetailScreen`, « Temps de marche estimé »). Aucun apprentissage, aucune pause comptée.
- **Aller vers un point** (P30.3, `docs/specs/routing.md` § 8 bis) : chemin BRouter recalculé toutes les 2 min,
  pastille « Vers <nom> » avec « 3,06 km par les chemins · ↑ 421 m · 1 h 47 », « arrivée 13:52 · recalcul dans
  1 min 40 » (`TargetHud`) ; temps DIN pour le profil Randonnée, temps de BRouter au prorata pour les autres.
- **Suivre cette trace** : `AlertController.follow` → `FollowRef(kind, id, reversed)` gardé dans `AlertState`
  (JSON, retrouvé après l'arrêt du processus) ; la ligne est chargée une fois (`repository.loadTrack`) puis suivie par
  `TrackFollower` ; `AlertEngine` signale l'écart (50 m par défaut, 3 positions de suite, rappel toutes les 60 s,
  retour sous 80 % du seuil) et l'arrivée (30 m). Pastille « Suivi : <nom> » avec barre de progression, « 6,30 km
  parcourus · 8,10 km restants », « Écart : 12 m », « Sens inverse », « Arrêter » (`FollowHud`) ; **aucun temps**.
- **Enregistrement** : la trace en cours est une trace de la base dès le départ (`RecordingController.trackId`), ses
  points sont ajoutés par lots (`repository.appendPoints`) avec leur heure. La traînée de position (`PositionTrail`)
  ne garde que 30 min et 500 points : trop court pour un retour.
- **Menu Position** (`PositionMenu.kt`) : « Position en temps réel », « La carte suit », « Enregistreur de trace »
  (« ● En cours · 1 h 12 · 4,82 km »), « Baromètre » et sa ligne fille « Caler l'altitude… », « Partage de position ».
- **Partage « Entre amis »** (`docs/specs/p2p-sharing.md`, `docs/specs/firebase-relay.md`) : trames scellées
  AES-256-GCM, types 1 à 16 (`MsgType`) ; le type est en clair dans l'en-tête, une version qui ne le connaît pas jette
  la trame sans ticket (`Problems.expected("mesh.frame.decode")`) ; les points du groupe (P27) sont gardés sur le
  serveur sous `rooms/<pièce>/b/w/p<16 hex>` (trame de 17 000 caractères au plus, règles déjà publiées) et rejoués à
  chaque nouvelle liaison ; la dernière position de chaque membre est gardée dans `b/m<id>/p` (avec la batterie).
  L'alerte au groupe (`SOS`) passe par le canal de notification « Alertes du groupe » (importance haute, son de
  notification, pas d'alarme ni de plein écran).
- **Android** : `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK`, `VIBRATE`,
  `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` sont déjà demandées ; **pas** d'alarme exacte (`SCHEDULE_EXACT_ALARM`), pas de
  plein écran (`USE_FULL_SCREEN_INTENT`). `targetSdk` 36, `minSdk` 26.
- **Library** : `astro-soleil-lune` (https://github.com/JRRocks/Library/blob/main/moteurs/astro-soleil-lune/README.md,
  🟡, 13 tests) : `SolarCalculator.calculate(date, latitude, longitude, zone)` → `SunTimes(sunrise, sunset, solarNoon,
  dayLengthMinutes, polarDay, polarNight, declinationDeg)`, algorithme de la NOAA, zénith 90,833° ; pas de crépuscule.

## 2. P41.6 — Heure limite de demi-tour (N4)

### 2.1 Les mots

- **Départ** `S` : là où l'on veut rentrer. Avec un enregistrement en cours : son premier point. Sans enregistrement :
  la position au lancement d'« Aller vers » ou du suivi.
- **Objectif** `T` : la cible d'« Aller vers », ou la fin de la trace suivie.
- **Chemin de l'aller** : ce qui reste jusqu'à `T` (le chemin BRouter d'« Aller vers », ou la trace suivie à partir du
  point le plus proche).
- **Chemin du retour** : le chemin de l'aller à l'envers. Pour revenir de `x` à `S` : la partie déjà marchée
  (la trace en cours si l'enregistreur tourne ; sinon le premier chemin BRouter calculé depuis `S`, ou la trace suivie
  depuis son début) puis, au-delà de la position actuelle, la partie de l'aller entre ici et `x`. Les montées
  deviennent des descentes.
- **Trois façons de compter** (`ReturnMode`) :
  - **Aller et retour** : on revient à `S` par le même chemin. Par défaut pour « Aller vers » (question 3) et pour une
    trace suivie dont la fin est à plus de 200 m de son début quand l'utilisateur coche « et retour ».
  - **Boucle** : la fin de la trace suivie est à moins de 200 m de son début ; finir la boucle **est** le retour.
  - **Aller seulement** : la fin de l'aller est l'arrivée (refuge, gare, voiture laissée en bas) ; par défaut pour une
    trace suivie dont la fin est loin du début.
- **Nuit** `D` : l'heure à ne pas dépasser (§ 2.3), moins la marge choisie (aucune par défaut).
- **Heure de demi-tour** `H` : la dernière heure à laquelle, en faisant demi-tour, on est de retour à `S` avant `D`.

### 2.2 L'allure apprise (`PaceModel`)

La forme de la règle DIN 33466 est gardée (elle est connue, lisible et déjà dans le code) ; ce sont ses trois vitesses
qui deviennent personnelles, plus deux corrections.

```
déplacement(d, m, s) = max(h, v) + min(h, v) / 2,   h = d / plat,   v = m / montée + s / descente
temps prévu          = déplacement × rythme du jour × (1 + pauses)
```

- **Vitesses apprises** `plat` (km/h), `montée` (m/h), `descente` (m/h), **par activité** (`TrackActivity`) :
  randonnée et marche ensemble, raquettes, ski de randonnée, course et trail. Une autre activité garde la règle DIN.
- **Données** : les 10 dernières traces enregistrées par ToolMap de cette activité (`RecordingSession`, heures des
  points présentes), de 30 min de marche au moins ; une trace importée ne compte que si ses points ont une heure. Les
  traces de plus de 2 ans ne comptent pas.
- **Calcul** (`PaceLearner`, `:core`) : chaque trace est coupée en tronçons de 200 m de distance horizontale ; les
  intervalles plus lents que 0,3 m/s (le seuil « en mouvement » de `StatsOptions`) sortent du temps de déplacement et
  vont aux pauses. Chaque tronçon est classé selon sa pente lissée : **plat** (|pente| < 5 %), **montée**
  (≥ 5 %), **descente** (≤ −5 %). Pour chaque classe, le rapport `temps réel / temps DIN` du tronçon ; la vitesse
  apprise est la vitesse DIN divisée par la **médiane pondérée par le temps** de ces rapports (une médiane : une pause
  photo mal coupée ou un tronçon en voiture ne la tirent pas). Une classe sans au moins 20 min de tronçons garde la
  vitesse DIN ; le rapport est borné entre 0,5 et 2,5.
- **Pauses** : médiane, sur les mêmes traces, de `(temps total − temps de déplacement) / temps de déplacement`, bornée
  à 40 % (question 4).
- **Rythme du jour** : après 30 min et 1 km de marche de la sortie en cours, rapport entre le temps de déplacement réel
  de la partie marchée et ce que le modèle prévoyait pour elle ; lissé (moyenne mobile sur les 30 dernières minutes de
  marche), borné entre 0,7 et 1,6, affiché « 15 % plus lent que d'habitude » (question 4).
- **Repli** : sans assez de traces, la règle DIN, dite telle quelle (« Allure : règle DIN, pas encore assez de traces
  de randonnée »). L'utilisateur peut aussi choisir la règle DIN.
- **Où elle sert** (question 4) : partout où ToolMap estime un temps de marche (pastille d'« Aller vers », résumé
  d'itinéraire, fiche d'une trace), pour que deux écrans ne donnent pas deux durées pour le même chemin.
- **Rangement** : un petit fichier JSON (`files/pace.json`) avec les vitesses par activité, les traces utilisées et
  leur date de modification ; recalculé en arrière-plan à la fin d'un enregistrement et quand la liste change. Le calcul
  porte sur 10 traces de quelques milliers de points : quelques dizaines de millisecondes, sans moteur natif.

### 2.3 L'heure de la nuit (`NightClock`)

Une interface de `:core` (`fr.toolmap.core.sun`), plusieurs sources (question 2) :

| Source | Calcul | Disponible |
|---|---|---|
| **Coucher du soleil** (par défaut) | `SolarCalculator` de la Library, repris dans `fr.toolmap.core.sun` (NOAA, zénith 90,833°) au point d'arrivée (`S` en aller et retour ou en boucle, `T` en aller seulement), le jour de la sortie | tout de suite |
| **Fin du crépuscule civil** | la même brique, étendue au zénith de 96° (soleil à 6° sous l'horizon : on y voit encore sans lampe en terrain découvert) | tout de suite (extension de quelques lignes, testée contre les tables de la NOAA) |
| **Soleil derrière les crêtes** | l'heure où le soleil passe derrière le relief vu depuis le point d'arrivée, **fournie par `p41-relief`** (P41.4) : `RidgeSun.sunsetBehindRidges(lat, lon, date): Instant?` sur les altitudes stockées ; plus tôt que le coucher au fond d'une vallée | quand P41.4 existe ; sans altitudes stockées autour du point, repli sur le coucher, dit dans la feuille |
| **Heure choisie** | une heure donnée par l'utilisateur (dernier bus, fermeture du refuge) | tout de suite |
| **Heure de retour confiée au veilleur** | si une sortie est confiée (P41.8), son heure de retour : on vise la plus tôt des deux | avec P41.8 |

- Jour ou nuit polaire (`polarDay`, `polarNight`) : pas d'heure de nuit, la ligne dit « Pas de nuit aujourd'hui » ou
  « Nuit polaire » et seule l'heure choisie compte.
- Le jour de la sortie est celui de l'heure prévue d'arrivée (une sortie qui passe minuit vise le coucher du lendemain).
- Marge (aucune, 15, 30 ou 60 min) : retirée de `D`. Avec le coucher, le crépuscule laisse déjà une demi-heure environ.
- Exemple (lieu inventé à 45° N 6° E, 8 décembre 2026, prototype `tools/sortie/demi_tour.py`) : coucher 16:54, fin du
  crépuscule civil 17:27.

### 2.4 Le calcul

On connaît : la position et l'heure actuelles, le chemin de l'aller (avec altitudes quand la carte ou la trace en ont),
le chemin du retour, l'allure et `D`.

- `aller(x)` : temps pour aller de la position actuelle au point situé `x` mètres plus loin sur l'aller.
- `retour(x)` : temps pour revenir de ce point à `S` par le chemin du retour.
- **Aller et retour** : `H` est la plus grande heure `t = maintenant + aller(x)` telle que `t + retour(x) ≤ D`.
  `t + retour(x)` croît avec `x` : une dichotomie sur `x` (au mètre près, 40 pas au plus) suffit.
  - Si l'on peut aller à `T` et revenir avant `D` : `H = D − retour(T)`, dit « Quitter le sommet avant … ».
  - Sinon `H` tombe avant `T` : « Demi-tour avant 13:30 », avec le lieu (« à 2,1 km d'ici, vers 1 945 m »).
  - Si même un demi-tour tout de suite rentre après `D` : « Même en faisant demi-tour maintenant, retour vers 17:40,
    après le coucher (16:54) ».
- **Boucle** : on compare finir la boucle (`aller(T)`) et revenir sur ses pas (`retour(0)`). Tant que finir rentre
  avant `D` : « Fin de la boucle vers 16:20 · coucher 16:54 ». Sinon, si revenir sur ses pas rentre plus tôt et avant
  `D`, `H` est calculée comme en aller et retour, avec « (par le même chemin) ».
- **Aller seulement** : « Arrivée vers 16:20 · coucher 16:54 » ; si l'arrivée dépasse `D`, l'alerte le dit ; la
  question « revenir au départ » ne se pose que si l'utilisateur coche « et retour ».
- **Arrondi** : `H` est arrondie aux **5 minutes inférieures** (13:33 → 13:30), les arrivées à la minute.
- **Quand on recalcule** : à chaque nouveau chemin BRouter, et au plus toutes les 30 s pendant la marche (la
  projection sur la ligne est déjà faite à chaque position par `GoTo.progress` et `AlertEngine`) ; le coût est celui
  de quelques `TrackStatsCalculator.compute` sur des lignes de quelques centaines de points.
- **Sans altitude** (carte ou trace sans altitudes) : temps sur la distance seule, dit « sans dénivelé connu ».
- **Hors du chemin** (« Aller vers ») : on garde la dernière heure calculée jusqu'au nouveau chemin.
- **Profils Vélo, VTT, Voiture** d'« Aller vers » : pas d'heure de demi-tour (ni allure apprise ni retour par le
  même chemin) ; l'arrivée après la nuit est seulement dite dans la pastille.

**Exemple vérifié par le prototype** (`tools/sortie/demi_tour.py`, sortie inventée) : départ d'un parking à 1 180 m,
il est 12:05, 5,2 km et 520 m de montée déjà faits ; la Pointe de la Combe (2 071 m) est à 3,06 km et 421 m de
montée ; coucher 16:54.

| Allure | Sommet | Retour au parking | Heure de demi-tour (coucher) | (fin du crépuscule) |
|---|---|---|---|---|
| Règle DIN 33466 | 13:52 (1 h 47) | 16:52 | quitter le sommet avant 13:50 | 14:25 |
| Apprise : plat 4,2 km/h, montée 330 m/h, descente 480 m/h, pauses 12 %, 15 % plus lent aujourd'hui | 14:12 (2 h 07) | 18:00 | **demi-tour avant 13:30**, à 2,1 km d'ici, vers 1 945 m | 13:50 |

La règle fixe dit « ça passe, de justesse » ; l'allure de ce marcheur, ce jour-là, dit de faire demi-tour avant le
sommet. C'est l'intérêt de N4.

### 2.5 États et alertes

| État | Quand | Ce qu'on voit (variante A, question 1) |
|---|---|---|
| **Large** | `H` à plus de 30 min | une ligne discrète « Demi-tour avant 13:30 · coucher 16:54 » |
| **Bientôt** | `H` dans moins de 30 min | la ligne en ambre ; **une** notification « Demi-tour dans 30 min (13:30) pour rentrer avant le coucher » avec vibration et son selon Réglages ▸ Alertes |
| **Maintenant** | `H` atteinte, objectif pas atteint | la pastille en rouge : « Il est 13:30 : faites demi-tour pour rentrer de jour », « Pointe de la Combe vers 14:12, retour vers 18:00 · coucher 16:54 », boutons « Revenir par le même chemin » (P41.7) et « Continuer » ; notification avec les mêmes boutons, vibration et son |
| **Trop tard** | même un demi-tour tout de suite rentre après `D` | la ligne en rouge « Retour vers 17:40, après le coucher (16:54) » ; une notification, une seule fois |
| **Au retour** | guidage « Revenir par le même chemin », ou boucle finie | « Retour vers 15:45 · coucher 16:54 », ambre si après |

- « Continuer » : plus de notification pour cette sortie ; la ligne reste, en rouge.
- Hystérésis : un état ne recule que si `H` gagne 10 min (un replat ne fait pas clignoter l'alerte).
- Notifications : canal existant des alertes (`AndroidAlertNotifier`, celui de l'écart de trace), réglages Vibration
  et Son existants. Écran éteint : la ligne d'« Aller vers » de la notification unique (`GoToService`) gagne
  « demi-tour 13:30 ».
- **Variantes d'affichage** (question 1, images 03 à 05) : **A** une ligne dans la pastille de guidage (« Vers … » ou
  « Suivi : … ») ; **B** une puce à part sous la pastille (« ⟲ 13:30 »), la pastille ne change pas ; **C** rien en
  permanence, seulement les alertes « Bientôt », « Maintenant » et « Trop tard ».
- **Feuille « Heure de demi-tour »** (image 06), ouverte en touchant la ligne ou la puce : la frise de l'après-midi
  (maintenant, demi-tour, sommet, coucher, retour), le détail (« Arrivée à Pointe de la Combe vers 14:12 (2 h 07) »,
  « Du sommet au départ : 3 h 48 »), le choix de la nuit et de la marge, « Compter le retour » (aller et retour, boucle,
  aller seulement), l'allure (« plat 4,2 km/h · montée 330 m/h · descente 480 m/h · pauses 12 % — apprise sur 8 traces
  de randonnée »), le rythme du jour, et « Revenir par le même chemin » si un enregistrement tourne. Les choix sont
  retenus pour les sorties suivantes (comme ceux de la feuille de départ d'« Aller vers »).
- **Réglages ▸ Alertes** (image 07) : « Heure de demi-tour » (interrupteur, « Prévient quand il faut revenir pour
  rentrer avant la nuit »), puis, s'il est actif, « Nuit » (coucher, fin du crépuscule, soleil derrière les crêtes
  quand il existe) et « Allure de marche » (apprise sur mes traces · règle DIN 33466).
- La pastille d'« Aller vers » donne la durée et l'arrivée à l'allure apprise (« 2 h 07 · arrivée 14:12 ») ; celle
  du suivi gagne une arrivée (« Arrivée vers 16:20 »), qu'elle n'a pas aujourd'hui.

### 2.6 Ce qui reste hors de P41.6

Les profils autres que la marche ; l'heure de demi-tour pendant la préparation d'un itinéraire (elle demande une
heure de départ : pourra venir avec P41.8, qui en a une) ; la météo.

## 3. P41.7 — Revenir par le même chemin (A8)

### 3.1 Entrée

- **Menu Position** (variante A, question 5, image 09) : pendant un enregistrement (en cours ou en pause) qui a au
  moins 2 points et 50 m, une ligne fille sous « Enregistreur de trace », sans icône, comme « Caler l'altitude… » sous
  « Baromètre » : « Revenir par le même chemin », « Guidage à l'envers jusqu'au départ · 5,2 km · ≈ 2 h 15 », chevron.
  Sans enregistrement, la ligne n'est pas là (la traînée de 30 min ne suffit pas à un retour).
- **Alerte de demi-tour** : son bouton « Revenir par le même chemin » (§ 2.5).
- **Panneau de l'enregistrement** (variante B, question 5) : un bouton « Revenir » à côté de « Pause » et
  « Arrêter » dans le panneau ouvert depuis la puce d'enregistrement.

### 3.2 Comportement

- Lance le suivi de la trace en cours **à l'envers et figée à cet instant** :
  `FollowRef(kind = TRACK, id = trackId, reversed = true, untilMillis = maintenant)`. Au chargement
  (`AlertController.loadFollow`), seuls les points d'heure ≤ `untilMillis` sont gardés : la trace continue de
  s'enregistrer (le retour fait partie de la sortie) sans que le chemin à suivre change, y compris après un arrêt du
  processus (l'état est retrouvé avec `untilMillis`). Champ nouveau, nul par défaut : les états déjà gardés se lisent
  comme avant.
- « Aller vers » en cours : arrêté (un seul guidage à la fois). Un autre suivi en cours : remplacé, avec le message
  « Suivi de <nom> remplacé par le retour ».
- Alerte d'écart et d'arrivée : celles du suivi, avec les réglages existants (50 m, 3 positions, arrivée à 30 m du
  départ).
- **Pastille** (image 10) : « Retour au départ » au lieu de « Suivi : <nom> », la barre, « 0,85 km parcourus ·
  4,35 km restants », « Écart : 6 m », « Retour vers 14:25 · coucher 16:54 » (avec P41.6), « Arrêter ». Pas de
  « Sens inverse » : il ramènerait vers le point de demi-tour.
- Arrivé au départ : le message d'arrivée du suivi ; l'enregistrement continue jusqu'à ce que l'utilisateur l'arrête.
- Enregistrement arrêté pendant le retour : le guidage continue sur la trace figée.

### 3.3 Détours (question 6)

La trace de l'aller peut contenir un aller-retour vers un point de vue, ou une boucle tournée dans le brouillard.
**A** (recommandé) : on suit exactement le chemin de l'aller ; `TrackFollower` sait déjà où l'on est sur une ligne qui
repasse au même endroit (indice de distance, marge de branche de 20 m). **B** : on coupe les boucles là où la trace se
recroise à moins de 15 m ; plus court, toujours sur du terrain déjà parcouru, mais le chemin suivi n'est plus tout à
fait celui de l'aller.

## 4. P41.8 — Heure de retour confiée à un veilleur (N8)

### 4.1 Principe

- Le **randonneur** et le **veilleur** sont membres du même groupe « Entre amis » (un téléphone n'a qu'un groupe de
  ce mode). Le veilleur peut être un proche resté en bas ou la permanence d'un refuge, s'ils ont ToolMap et sont dans
  le groupe.
- Le randonneur envoie au groupe une **sortie confiée** : veilleur, heure de retour, marge, itinéraire, informations
  pour les secours. Elle part comme une trame du groupe et reste gardée sur le serveur de coordination, comme un point
  du groupe : un veilleur hors réseau au départ la reçoit en revenant.
- Dès réception, **le téléphone du veilleur règle une alarme à l'heure de retour plus la marge** et le fait savoir
  (« alarme réglée »). À partir de là, plus rien ne dépend du randonneur, de son téléphone, de sa batterie ni de son
  réseau : sans « Je suis rentré » reçu à temps, l'alarme sonne. Aucun serveur de plus : le serveur de coordination ne
  fait que porter des trames qu'il ne sait pas lire.
- Ce n'est pas l'idée « prévenir la base quand un membre se tait » (`docs/idees-futur.md`) : ici, seule compte l'heure
  de retour annoncée.

### 4.2 Confier sa sortie (images 11 et 12)

- **Entrée** (question 7) : **A** une carte « Confier ma sortie » sur l'écran du partage, sous « Envoyer une alerte au
  groupe » ; **B** une ligne dans le menu Position ; **C** au départ d'un enregistrement (fenêtre « Enregistrer une
  trace »), une ligne « Veilleur : aucun ▸ ».
- **Feuille « Confier ma sortie »** :
  - **Veilleur** : un membre du groupe (avatar, nom, état « En ligne » ou « Hors ligne · il y a 14 min ») ;
  - **Retour prévu** : une heure (aujourd'hui ou demain), proposée d'après « Aller vers » ou la trace suivie et l'allure
    apprise (P41.6) quand il y en a une, arrondie au quart d'heure supérieur ;
  - **Marge avant l'alarme** : 15 min, 30 min, 1 h, 2 h (question 8 ; 30 min par défaut) ;
  - **Itinéraire** : la trace suivie, l'itinéraire ou la cible d'« Aller vers » s'il y en a (dessinés sur une petite
    carte), et un texte libre (« Boucle par le col, retour par la combe ; voiture au parking du bas ») ;
  - **Pour les secours** (facultatif, gardé d'une sortie à l'autre) : nombre de personnes, activité, téléphone pour
    me joindre, véhicule, équipement ;
  - **Ma position pendant la sortie** (question 9) ;
  - « Confier à <veilleur> ». La feuille dit en bas : « Son téléphone sonnera à 18:30 si vous n'avez pas dit « Je suis
    rentré ». Votre position et cet itinéraire sont lisibles par les membres du groupe. »
- Après l'envoi : « Envoyé · en attente de son téléphone » puis « ✓ Alarme réglée chez Galaxy A54 pour 18:30 ». Tant
  que l'alarme n'est pas réglée, le randonneur le voit : mieux vaut ne pas partir sans ce « ✓ » (un veilleur hors
  réseau la recevra en revenant, s'il revient avant l'heure).

### 4.3 Pendant la sortie, chez le randonneur (image 13)

- Une carte « Ma sortie » sur l'écran du partage : « Retour prévu 18:00 · alarme chez Galaxy A54 à 18:30 », état de
  remise (« ✓ reçu à 09:41 »), boutons **« Je suis rentré »**, « Changer l'heure », « Annuler la sortie ».
- La notification de ToolMap (celle du partage ou de l'enregistrement) gagne « Sortie confiée · retour 18:00 » et
  l'action « Je suis rentré ».
- Rappels **sur le téléphone du randonneur** (alarme locale, sans réseau) : à l'heure de retour, « Il est 18:00 :
  êtes-vous rentré ? » avec « Je suis rentré » et « +1 h » ; en revenant à moins de 200 m du départ après s'en être
  éloigné d'un kilomètre, « De retour au départ ? » ; en arrêtant l'enregistrement près du départ, la même question.
  Jamais de « rentré » envoyé tout seul.
- « Changer l'heure » : nouvelle heure envoyée ; tant que le veilleur n'a pas répondu « alarme réglée pour 19:00 », la
  carte dit « Pas encore reçu : son téléphone sonnera à l'ancienne heure (18:30) ».
- Avec P41.6, l'heure de retour confiée sert d'heure limite au demi-tour si elle est plus tôt que la nuit (§ 2.3).

### 4.4 Chez le veilleur

- **À réception** (image 14) : notification discrète « Pixel 7 vous confie sa sortie · retour prévu 18:00, alarme à
  18:30 » (« Voir », « Je ne peux pas ») ; une carte « Vous veillez sur Pixel 7 » sur l'écran du partage ; une ligne
  sur la fiche du membre. L'alarme est réglée **sans attendre** que le veilleur ouvre quoi que ce soit.
- **Alarme** : `AlarmManager.setAlarmClock` (exacte, même en veille profonde ; Android affiche le réveil dans la barre
  d'état), réglée de nouveau au démarrage du téléphone (`BOOT_COMPLETED`), après une mise à jour de ToolMap
  (`MY_PACKAGE_REPLACED`) et au changement d'heure ou de fuseau. Une échéance passée pendant que le téléphone était
  éteint sonne au démarrage.
- **À l'heure de retour, sans nouvelles** : notification simple « Pixel 7 devait rentrer à 18:00 · alarme à 18:30 ».
- **À l'heure plus la marge, toujours sans « Je suis rentré »** (images 15 et 16, question 10) : écran plein (même
  verrouillé), sonnerie d'alarme en boucle (`USAGE_ALARM`, elle passe le mode silencieux et, sur la plupart des
  téléphones, « Ne pas déranger »), vibration :
  1. « Pixel 7 n'est pas rentré », « Retour prévu 18:00 · 30 min de marge dépassées » ; boutons **« Je m'en occupe »**
     (coupe la sonnerie, prévient le groupe), **« Il est rentré »** (il a téléphoné : la sortie est close pour tous),
     « Reporter de 30 min ».
  2. Puis l'écran « Que faire » : la **dernière position reçue** (carte, heure et âge, précision, altitude, batterie à
     ce moment) et l'**itinéraire** ; « Appeler Pixel 7 » (si un numéro a été donné), « Appeler le 112 » (ouvre le
     composeur, rien n'est appelé sans vous), **« Quoi dire au 112 »** : le texte prêt à lire, avec « Copier ».
- **Quoi dire au 112** (rempli avec les données reçues) :
  1. « J'appelle pour une personne en retard d'une sortie en montagne : <nom>. »
  2. « Partie à 09:40 de <départ : coordonnées>, <nombre> personne(s), <activité>. »
  3. « Itinéraire prévu : <texte>. Retour prévu à 18:00, sans nouvelles depuis <heure du dernier signe>. »
  4. « Dernière position reçue à 16:42 : 45,1567° N, 6,1789° E (45° 09′ 24″ N, 6° 10′ 44″ E), altitude 1 935 m,
     précision 8 m. Batterie 23 %. »
  5. « Pour la joindre : <téléphone>. Véhicule : <texte>. Équipement : <texte>. »
  6. « Mon numéro pour vous rappeler : … » ; puis : restez joignable, gardez la ligne libre.
  Les coordonnées sont en degrés décimaux et en degrés, minutes, secondes, quel que soit le format choisi dans
  ToolMap : c'est ce que les secours demandent le plus souvent.
- **Si le veilleur ne réagit pas** (question 11) : **A** les autres membres du groupe voient la sortie et leur téléphone
  sonne 15 min après celui du veilleur, sauf « Je m'en occupe » ou « Il est rentré » reçu entre-temps ; **B** ils
  voient la sortie, seul le veilleur sonne ; **C** personne d'autre ne la voit.

### 4.5 Protocole

- **Nouveau type de trame `OUTING` (17)**, propagé comme un texte (`ctrl`), rejoué à chaque nouvelle liaison comme un
  point du groupe, et **gardé sur le serveur** sous `rooms/<pièce>/b/w/p<id de la sortie>` : les règles publiées le
  permettent déjà (`p` + 16 hexadécimaux, 17 000 caractères au plus), rien à republier dans la console. Une version
  sans P41.8 jette la trame sans ticket (`mesh.frame.decode` ou `mesh.kept.decode`, problèmes prévus) et ne la relaie
  pas.
  - Pas un nouveau genre de point (`GroupItemKind`) : une version plus ancienne montrerait la sortie comme un waypoint.
- **Contenu** (après `memberId` (u64), `seq` (u32), drapeaux (u8, bit 0 = rejeu)) :

| Champ | Type | Écrit par |
|---|---|---|
| id de la sortie | u64, tiré au hasard | randonneur |
| randonneur, veilleur | u64, u64 (ids de membres) | randonneur |
| révision du randonneur | u32 | randonneur |
| création, départ, retour prévu | u32 × 3, secondes | randonneur |
| marge | u16, minutes | randonneur |
| état du randonneur | u8 : 0 en cours, 1 rentré, 2 annulée | randonneur |
| prévenir le groupe si pas de réponse | u8 (bit 0) | randonneur |
| départ | i32 × 2, 1e-7 ° | randonneur |
| activité, nombre de personnes | u8, u8 | randonneur |
| itinéraire : texte | u16 + UTF-8, 500 octets au plus | randonneur |
| itinéraire : tracé | u8 genre (0 aucun, 1 point, 2 ligne) + octets de `GroupShape` (comme un tracé du groupe) | randonneur |
| pour les secours | u16 + UTF-8, 300 octets au plus | randonneur |
| révision du veilleur | u32 | veilleur |
| alarme réglée pour | u32, secondes (0 = pas encore) ; u8 : 1 exacte, 2 approchée | veilleur |
| état du veilleur | u8 : 0 rien, 1 a sonné, 2 « je m'en occupe », 3 « il est rentré », 4 « je ne peux pas » | veilleur |
| heure de l'état du veilleur | u32, secondes | veilleur |

  ≈ 120 octets sans tracé, quelques kilo-octets avec ; une ligne trop longue est simplifiée par `GroupShape` jusqu'à
  tenir.
- **Deux auteurs, une fusion** : chacun ne réécrit que ses champs et augmente sa révision ; à la réception, chaque
  moitié est prise à la plus grande révision (pas de conflit possible entre eux). « Rentré », « annulée » et « il est
  rentré » sont définitifs. Un téléphone qui reçoit un état moins avancé que le sien réécrit la case du serveur avec
  l'état fusionné (une écriture perdue se répare d'elle-même).
- **Fin** : sortie close (rentré, annulée) gardée 24 h (comme un point retiré, `TOMBSTONE_KEEP_S`), puis effacée de
  tous les téléphones et du serveur ; une sortie dont l'alarme a sonné reste jusqu'à sa clôture, 7 jours au plus.
- **Dernière position** : celle du partage (`b/m<id>/p`, lue aussi par un membre qui arrive). Pendant une sortie
  confiée, question 9 : **A** elle part toutes les 5 min même si « Partager ma position » est coupé (le service du
  partage tourne alors en écoute avec cette seule cadence) ; **B** seulement si le partage est allumé.
- **Une sortie à la fois** par randonneur ; un veilleur peut veiller sur plusieurs.
- **Message court pour le SMS** (lien avec P41.9, session `p41-sans-reseau`) : l'état seul (id, état, heure : 14
  octets avant scellement) doit tenir dans un SMS chiffré quand P41.9 existera, pour qu'un « Je suis rentré » passe
  là où seules les SMS passent.

### 4.6 Cas limites

| Cas | Ce qui se passe |
|---|---|
| Veilleur hors réseau au départ | La sortie l'attend sur le serveur ; le randonneur voit « en attente de son téléphone ». S'il ne revient pas en ligne avant l'échéance, rien ne sonne chez lui : la feuille le dit avant l'envoi quand il est hors ligne depuis plus de 10 min, et propose un autre veilleur |
| Veilleur hors réseau à l'échéance | L'alarme sonne quand même (elle est dans son téléphone) avec la dernière position reçue et son âge ; elle se met à jour dès le retour du réseau |
| Téléphone du veilleur éteint à l'échéance | Sonne au démarrage si la sortie n'est pas close |
| Randonneur sans batterie ni réseau | Pas de « Je suis rentré » : l'alarme sonne, c'est le but |
| Heure changée en route | Nouvelle heure envoyée ; tant que le veilleur n'a pas répondu, son téléphone garde l'ancienne heure (il vaut mieux une alarme de trop qu'une de moins), et le randonneur le voit |
| Retour annoncé autrement (téléphone, SMS) | Le veilleur touche « Il est rentré » (carte ou alarme) : sortie close pour tous, rappels du randonneur arrêtés à son retour en ligne |
| Randonneur oublie « Je suis rentré » | Rappels locaux (§ 4.3) ; sinon l'alarme sonne et le veilleur l'appelle : c'est une fausse alerte bénigne |
| Veilleur refuse (« Je ne peux pas ») | Le randonneur est prévenu et choisit un autre veilleur |
| Veilleur ou randonneur quitte le groupe, en est retiré, groupe dissous | Demande de confirmation (« Vous veillez sur Pixel 7 jusqu'à 18:30 : quitter quand même ? ») ; le départ clôt la sortie et prévient l'autre |
| Version ancienne chez le veilleur | Pas d'« alarme réglée » : au bout de 2 min en ligne sans réponse, « Son téléphone ne répond pas : version de ToolMap trop ancienne ? » |
| Changement d'heure (été, hiver) | Les heures voyagent en secondes UTC : rien à faire ; chaque téléphone affiche son heure locale |
| Arrêt forcé de ToolMap par le veilleur | Android efface ses alarmes : rien ne peut sonner ; dit dans l'aide |
| Économiseur de batterie du fabricant (mise en veille profonde) | `setAlarmClock` passe la veille d'Android ; les mises en veille des fabricants sont à vérifier sur de vrais téléphones (Samsung, Xiaomi) ; ToolMap demande déjà d'être exempté des optimisations pour le partage |

### 4.7 Autorisations Android

- **Alarme exacte** : `SCHEDULE_EXACT_ALARM` (Android 12 et plus) ; accordée d'office jusqu'à Android 13, à
  demander à partir d'Android 14 (« Alarmes et rappels ») : au premier « alarme à régler », la notification du
  veilleur l'explique et ouvre le réglage. Sans elle, alarme approchée (`setAndAllowWhileIdle`, quelques minutes de
  retard possibles), signalée au randonneur (« alarme approchée chez Galaxy A54 »). `USE_EXACT_ALARM`, accordée
  d'office, est écartée : Google Play la réserve aux réveils et aux agendas, et une fiche Play est prévue
  (`docs/specs/release.md`).
- **Plein écran** : `USE_FULL_SCREEN_INTENT` ; à partir d'Android 14, accès spécial que Google Play retire aux
  applications qui ne sont ni réveil ni téléphone : `NotificationManager.canUseFullScreenIntent()` est vérifié, et
  sans lui l'alarme est une notification insistante (`FLAG_INSISTENT` : la sonnerie se répète jusqu'à ce qu'on la
  touche) en tête d'écran.
- **Canal** « Veille des sorties » : importance haute, son d'alarme (`AudioAttributes.USAGE_ALARM`), vibration.
- Rien d'autre : pas d'appel direct (`ACTION_DIAL`, pas `CALL_PHONE`), pas de contacts.

### 4.8 Vie privée

Tout passe scellé avec la clé du groupe : le serveur ne voit qu'une case de plus. Les membres du groupe peuvent lire
la sortie (question 11) : la feuille le dit avant l'envoi. Le numéro de téléphone et les informations pour les secours
sont facultatifs, gardés seulement dans le téléphone du randonneur et dans la sortie, effacée 24 h après sa clôture.
Aucun journal ni ticket ne contient ces textes (`ProblemScrubber`).

## 5. Liens avec les autres sessions

- **`p41-relief` (P41.4)** : la source « Soleil derrière les crêtes » de `NightClock` attend de P41.4 une fonction de
  `:core` du genre `RidgeSun.sunsetBehindRidges(lat, lon, date): Instant?` (heure où le soleil passe sous l'horizon
  local vu depuis le point, `null` sans altitudes autour). Tant qu'elle n'existe pas, la source n'est pas proposée.
  La brique `fr.toolmap.core.sun` (soleil de la Library) est commune aux deux sessions : la première à la coder la
  pose, l'autre la reprend.
- **`p41-sans-reseau` (P41.9)** : le SMS chiffré entre membres pourra porter l'état court d'une sortie (« rentré »,
  « nouvelle heure ») et la dernière position (§ 4.5).
- **`p41-interface` (P41.16, mode nuit rouge)** : l'écran d'alarme du veilleur suit le thème ; en mode nuit rouge, le
  rouge de l'alerte reste lisible (à vérifier sur ses aperçus).

## 6. Vérification prévue

- **JVM (`:core`)** : `PaceLearnerTest` (traces synthétiques à allure connue : vitesses retrouvées à 2 % près ;
  pauses sorties du temps de déplacement ; classe sans données → DIN ; tronçon en voiture sans effet sur la médiane) ;
  `NightClockTest` (coucher et crépuscule contre les tables de la NOAA à la minute, jour et nuit polaires, passage
  de minuit) ; `TurnaroundTest` (l'exemple du § 2.4 au mètre et à la minute, les trois modes, « trop tard », sans
  altitude, hystérésis) ; `FollowRefTest` (`untilMillis` lu et écrit, ancien JSON sans le champ) ; `OutingWireTest`
  (aller-retour binaire, fusion des deux moitiés dans tous les ordres, états définitifs, version ancienne qui jette la
  trame) ; `MeshNodeOutingTest` (rejeu à une nouvelle liaison, case du serveur réparée, clôture et effacement).
- **Robolectric** : rendus des écrans à côté des aperçus validés (`GuidanceRenderTest` pour les pastilles, déjà écrit
  pour l'état actuel) ; `OutingAlarmTest` (alarme réglée, relancée au démarrage, notification insistante sans plein
  écran).
- **Émulateur (CI)** : contrôle habituel ; alarme du veilleur avec deux émulateurs et l'émulateur Firebase
  (`scripts/firebase-emulator-test.sh`), écran verrouillé.
- **Vrai téléphone** (l'utilisateur) : voir `rapport.md`, « Ce que je n'ai pas pu vérifier ».
