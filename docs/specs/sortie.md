# Spécification — Sortie : heure de demi-tour, retour par le même chemin, veilleur (P41.6, P41.7, P41.8)

> **Statut** : conception de la session cloud `p41-sortie` (2026-12-08), reprise après le contrôle sur émulateur de la
> session maître (23 défauts sur c671569, captures réelles poussées en 41cde6e), **en attente des choix de
> l'utilisateur**. Aucun code de l'application n'est écrit.
> Aperçus : `docs/previews/p41-sortie/` (`index.html` et `img/`, images 1 à 25 citées ci-dessous, avec 1b, 1c, 5b, 9b,
> 9c, 14a, 14b et 22b, et une version sombre de 3 à 7 et de 21 à 23). Ce sont des rendus du vrai code de l'écran à la
> taille du téléphone de l'essai (411 × 914 dp), où ce qui est proposé est dessiné avec les pièces de l'application.
> Questions : `docs/previews/p41-sortie/questions.md` ; rapport, tâches et décisions proposées :
> `docs/previews/p41-sortie/rapport.md`. Propositions d'origine : `docs/plan-propositions-2026-12.md` § 3.4 (N4, A8,
> N8).
> **L'exemple est inventé** : une carte inventée posée sur Chamonix (parking des Granges, Lac Vert, Pointe de la Combe,
> 1932 m), le mardi 8 décembre 2026 pour P41.6 et P41.7, le samedi 12 décembre pour P41.8 ; « Pixel 7 » part,
> « Galaxy A54 » veille. Les heures du soleil sont celles du centre de Chamonix (session `p41-relief`).

## 0. En bref

| | Ce que l'on voit | Ce qui le permet |
|---|---|---|
| **P41.6, heure de demi-tour (N4)** | Dès la feuille de départ d'« Aller vers » : « Aller et retour : au parking vers 17:00 · nuit 17:22 ». En marchant : « Demi-tour avant 13:40 · nuit 17:22 », une alerte 30 min avant puis à l'heure, avec « Revenir par le même chemin » | Allure apprise sur les traces enregistrées (plat, montée, descente, pauses, rythme du jour) ; heure de la nuit hors ligne (fin du crépuscule civil par défaut, selon la question 6 de `p41-relief`) |
| **P41.7, revenir par le même chemin (A8)** | « Revenir par le même chemin » sous « Enregistreur de trace » dans le menu Position ; guidage à l'envers sur la trace en cours, figée à cet instant, alertes d'écart et d'arrivée comprises | Le suivi de trace existant (`TrackFollower`, `AlertEngine`) sur une copie figée de la trace en cours |
| **P41.8, veilleur (N8)** | Avant de partir, on confie sa sortie (heure de retour, marge, itinéraire) à un membre du groupe « Entre amis » ; sans nouvelles à l'heure plus la marge, **son** téléphone sonne : dernière position, itinéraire, quoi dire au 112 | Une trame chiffrée de plus dans le groupe, gardée sur le serveur de coordination comme les points du groupe ; l'alarme est réglée **dans le téléphone du veilleur** : elle sonne même si le randonneur n'a plus ni batterie ni réseau |

Les trois se tiennent : l'alerte de demi-tour propose le retour par le même chemin, et l'heure de retour confiée au
veilleur peut servir d'heure limite au demi-tour (§ 2.3).

## 1. Ce qui existe (lu dans le code le 2026-12-08, vu sur l'émulateur : captures 41cde6e)

- **Temps de marche** : `TrackStatsCalculator.estimateWalkMillis` (`core/.../track/TrackStats.kt`), règle DIN 33466
  (4 km/h à plat, 300 m/h en montée, 500 m/h en descente ; le plus long des temps horizontal et vertical plus la moitié
  du plus court), sur la distance 2D et la montée et la descente lissées (médiane sur 5 points, hystérésis de 5 m).
  Affiché dans « Aller vers » (`GoTo.progress`), le résumé d'un itinéraire (`RouteSummary`) et la fiche d'une trace
  (`TrackDetailScreen`, « Temps de marche estimé »). Aucun apprentissage, aucune pause comptée.
- **Aller vers un point** (P30.3, `docs/specs/routing.md` § 8 bis) :
  - entrées : « Y aller » sur la fiche d'un waypoint, « Définir comme cible » dans le menu du point central (et à
    l'appui long sur la carte quand Réglages ▸ Position le choisit) ; elles ouvrent la **feuille de départ**
    (`GoToStartSheet`, image 1b) : « Aller vers Pointe de la Combe », « 8,26 km · ↑ 941 m · 4 h 16 · arrivée 13:23 »,
    « Par les chemins » ou « À vol d'oiseau », les profils (Randonnée, Vélo, VTT, Voiture), « Recalculer toutes les »
    1, 2, 5 ou 10 min, **« Partir »** ;
  - pendant le guidage, la pastille « Vers Pointe de la Combe » (`TargetHud`, image 1), sous les trois boîtes du haut
    de la carte : « 3,06 km par les chemins · ↑ 421 m · 1 h 47 », « arrivée 13:52 · recalcul dans 1 min 40 », le
    profil, « Arrêter » ; quand on quitte le chemin, une petite pastille « Hors du chemin (102 m) : nouveau chemin
    calculé » s'empile **sous** la pastille (capture) ; chemin BRouter recalculé toutes les 2 min ; temps DIN pour le
    profil Randonnée, temps de BRouter au prorata pour les autres ;
  - Réglages ▸ Repères ▸ « Aller vers un point » (image 9b) : « Par les chemins (BRouter) », « Profil » (Randonnée),
    « Recalculer toutes les », « Recalculer si je m'écarte de plus de », « Vibrer en quittant le chemin ».
- **Suivre cette trace** : `AlertController.follow` → `FollowRef(kind, id, reversed)` gardé dans `AlertState`
  (JSON, retrouvé après l'arrêt du processus) ; la ligne est chargée une fois (`repository.loadTrack`) puis suivie par
  `TrackFollower` ; `AlertEngine` signale l'écart (50 m par défaut, 3 positions de suite, rappel toutes les 60 s,
  retour sous 80 % du seuil) et l'arrivée (30 m). Pastille « Suivi : <nom> » avec barre de progression, « 5,20 km
  parcourus · 3,06 km restants », « Écart : 12 m », « Sens inverse », « Arrêter » (`FollowHud`, image 2) ; **aucun
  temps**. Ses bandeaux sont **au-dessus** de la pastille : « Hors de la trace » (rose pâle, titre et une ligne,
  « Compris » en pétrole) et « Arrivée » (bleu pâle). La trace suivie garde sa couleur ; la trace en cours
  d'enregistrement est rouge (`PathStyle.DEFAULT_COLOR`), violette sur ses 30 dernières minutes (la traînée de position,
  bleue, par-dessus).
- **Enregistrement** : la trace en cours est une trace de la base dès le départ (`RecordingController.trackId`), ses
  points sont ajoutés par lots (`repository.appendPoints`) avec leur heure. La traînée de position (`PositionTrail`)
  ne garde que 30 min et 500 points : trop court pour un retour. Réglages ▸ Enregistreur : « Avertissement de perte de
  signal » (coupé d'office : prévenir si le GNSS ne donne plus de position pendant une minute), « Mode tableau de bord »
  (coupé d'office : l'enregistrement s'arrête et reprend avec l'application). Sur la fiche d'une trace, « Inverser le
  sens » réécrit la trace **et efface ses heures** (« Sens inversé (les heures sont effacées). »).
- **Menu Position** (`PositionMenu.kt`, panneau « Positionnement », image 10) : « Position en temps réel », « La carte
  suit », « Enregistreur de trace » (« ● En cours · 2 h 58 · 5,20 km »), « Baromètre » et sa ligne fille « Caler
  l'altitude… », « Partage de position ».
- **Partage « Entre amis »** (`docs/specs/p2p-sharing.md`, `docs/specs/firebase-relay.md`) : trames scellées
  AES-256-GCM, types 1 à 16 (`MsgType`) ; le type est en clair dans l'en-tête, une version qui ne le connaît pas jette
  la trame sans ticket (`Problems.expected("mesh.frame.decode")`) ; les points du groupe (P27) sont gardés sur le
  serveur sous `rooms/<pièce>/b/w/p<16 hex>` (trame de 17 000 caractères au plus, règles déjà publiées) et rejoués à
  chaque nouvelle liaison ; la dernière position de chaque membre est gardée dans `b/m<id>/p` (avec la batterie).
  Un membre peut être **« À l'écoute »** (P22.3 : son téléphone écoute le groupe sans envoyer sa position). Un point
  envoyé au groupe part **« Silencieux »** ou en **« Alerte »** (feuille « Envoyer au groupe »). L'alerte au groupe
  (`SOS`) passe par le canal de notification « Alertes du groupe » (importance haute, son de notification, pas
  d'alarme ni de plein écran). L'écran du partage (image 15) défile en entier : « Partager ma position », « Envoyer une
  alerte au groupe », les membres, « Messages », « Partager dans le groupe » ; seul « Inviter » flotte.
- **Notification en arrière-plan** : une seule, « ToolMap est actif en arrière-plan », avec par exemple « Vers
  Planpraz · 5,94 km · arrivée 23:44 » (canal « Activité en arrière-plan », capture).
- **Android** : `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK`, `VIBRATE`,
  `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` sont déjà demandées ; **pas** d'alarme exacte (`SCHEDULE_EXACT_ALARM`), pas de
  plein écran (`USE_FULL_SCREEN_INTENT`). `targetSdk` 36, `minSdk` 26.
- **Library** : `astro-soleil-lune` (https://github.com/JRRocks/Library/blob/main/moteurs/astro-soleil-lune/README.md,
  🟡, 13 tests) : `SolarCalculator.calculate(date, latitude, longitude, zone)` → `SunTimes(sunrise, sunset, solarNoon,
  dayLengthMinutes, polarDay, polarNight, declinationDeg)`, algorithme de la NOAA, zénith 90,833° ; pas de crépuscule.
- **À reproduire** (contrôle du 2026-12-08, § 3.4) : suivre la trace en cours d'enregistrement affiche « Arrivée » tout
  de suite, et « Arrivé » à 45 % de la barre après « Sens inverse ».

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
    trace suivie dont la fin est à plus de 200 m de son début quand l'utilisateur choisit « Aller et retour ».
  - **Boucle** : la fin de la trace suivie est à moins de 200 m de son début ; finir la boucle **est** le retour.
  - **Aller seulement** : la fin de l'aller est l'arrivée (refuge, gare, voiture laissée en bas) ; par défaut pour une
    trace suivie dont la fin est loin du début.
- **Nuit** `D` : l'heure à ne pas dépasser (§ 2.3), moins la marge choisie (aucune par défaut, question 2).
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
  points présentes), de 30 min de marche au moins ; une trace importée ne compte que si ses points ont une heure (une
  trace dont on a « inversé le sens » n'en a plus). Les traces de plus de 2 ans ne comptent pas.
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
  marche), borné entre 0,7 et 1,6, affiché « 15 % plus lent que d'habitude » (question 4). Dans l'exemple, à 12:05 :
  2 h 58 de marche pour 2 h 34 prévues, soit 1,15.
- **Repli** : sans assez de traces, la règle DIN, dite telle quelle (« Allure : règle DIN, pas encore assez de traces
  de randonnée »). L'utilisateur peut aussi choisir la règle DIN.
- **Où elle sert** (question 4) : partout où ToolMap estime un temps de marche (feuille de départ et pastille
  d'« Aller vers », résumé d'itinéraire, fiche d'une trace), pour que deux écrans ne donnent pas deux durées pour le
  même chemin.
- **Où on la règle** (images 9b et 9c) : Réglages ▸ Repères ▸ « Aller vers un point », une ligne **« Allure de
  marche »** (« Apprise sur mes traces » ; Apprise · Règle DIN) sous « Profil ». Les deux ne disent pas la même chose :
  le profil choisit le chemin (BRouter), l'allure donne les temps. Elle n'est pas dans Réglages ▸ Alertes.
- **Rangement** : un petit fichier JSON (`files/pace.json`) avec les vitesses par activité, les traces utilisées et
  leur date de modification ; recalculé en arrière-plan à la fin d'un enregistrement et quand la liste change. Le calcul
  porte sur 10 traces de quelques milliers de points : quelques dizaines de millisecondes, sans moteur natif.

### 2.3 L'heure de la nuit (`NightClock`)

Une petite classe de `:core` (`fr.toolmap.core.sortie.NightClock`) qui choisit l'heure à ne pas dépasser parmi
plusieurs sources. Le soleil vient de la brique `fr.toolmap.core.sun` que pose **P41.4.1** (session `p41-relief`,
`docs/specs/relief-soleil-vue.md` sur sa branche : `Sun`, `SunDay.of(dayStartMs, lat, lon)`, NOAA de la Library
itérée, sans altitudes) ; si P41.6 passe avant, il pose cette brique selon la même spécification.

**Quelle nuit par défaut** : c'est la **question 6 de la session `p41-relief`**, une seule réponse pour les deux
sessions (a, recommandée : fin du crépuscule civil ; b : coucher du soleil ; c : derrière les crêtes). Les aperçus
suivent sa recommandation (a). Ici ne se décide que la **marge** (question 2 de cette session).

| Source (mêmes mots partout : images 7 et 9) | Calcul | Disponible |
|---|---|---|
| **Fin du crépuscule** (par défaut, a) | `SunDay.civilDusk` (soleil à −6°) au point d'arrivée (`S` en aller et retour ou en boucle, `T` en aller seulement), le jour de la sortie : on y voit encore sans lampe en terrain découvert, pas en forêt | avec P41.4.1 (sans altitudes) |
| **Coucher du soleil** (b) | `SunDay.sunset` (soleil à −0,833°) | avec P41.4.1 |
| **Derrière les crêtes** (c) | `TerrainSun.lastDirectSun(Horizon.of(relief, lat, lon), lat, lon, …)` (P41.4) : le dernier instant de soleil direct au point d'arrivée. C'est « rentrer au soleil » (froid, neige qui regèle), pas « rentrer de jour » : le ciel reste clair quand le soleil passe derrière une crête | quand P41.4 existe ; il faut les altitudes autour du point (jusqu'à 60 km) ; sans elles, repli sur le coucher, dit dans la feuille |
| **Heure choisie** | une heure donnée par l'utilisateur (dernier bus, fermeture du refuge) | tout de suite |
| **Heure de retour confiée au veilleur** | si une sortie est confiée (P41.8), son heure de retour : on vise la plus tôt des deux | avec P41.8 |

- Jour ou nuit polaire (`SunDay.polar`) : pas d'heure de nuit, la ligne dit « Pas de nuit aujourd'hui » ou
  « Nuit polaire » et seule l'heure choisie compte.
- Le jour de la sortie est celui de l'heure prévue d'arrivée (une sortie qui passe minuit vise la nuit du lendemain).
- **Marge** (question 2) : aucune par défaut, 15 ou 30 min pour une sortie (ligne « Marge avant la nuit » de la
  feuille, image 7) ; retirée de `D`.
- Exemple (centre de Chamonix, 8 décembre 2026, prototype `tools/sortie/demi_tour.py`, mêmes heures que
  `p41-relief`) : derrière les crêtes 16:06, coucher 16:48, fin du crépuscule civil 17:22. Le samedi 12 : coucher
  16:47, fin du crépuscule 17:22.

### 2.4 Le calcul

On connaît : la position et l'heure actuelles, le chemin de l'aller (avec altitudes quand la carte ou la trace en ont),
le chemin du retour, l'allure et `D`.

- `aller(x)` : temps pour aller de la position actuelle au point situé `x` mètres plus loin sur l'aller.
- `retour(x)` : temps pour revenir de ce point à `S` par le chemin du retour.
- **Aller et retour** : `H` est la plus grande heure `t = maintenant + aller(x)` telle que `t + retour(x) ≤ D`.
  `t + retour(x)` croît avec `x` : une dichotomie sur `x` (au mètre près, 40 pas au plus) suffit.
  - Si l'on peut aller à `T` et revenir avant `D` : `H = D − retour(T)`, dit « Quitter le sommet avant … ».
  - Sinon `H` tombe avant `T` : « Demi-tour avant 13:40 », avec le lieu (« à 2,4 km d'ici, vers 1839 m »).
  - Si même un demi-tour tout de suite rentre après `D` : « Même en faisant demi-tour maintenant, au parking vers
    17:40, après la nuit (17:22) ».
- **Boucle** : on compare finir la boucle (`aller(T)`) et revenir sur ses pas (`retour(0)`). Tant que finir rentre
  avant `D` : « Fin de la boucle vers 16:20 · nuit 17:22 ». Sinon, si revenir sur ses pas rentre plus tôt et avant
  `D`, `H` est calculée comme en aller et retour, avec « (par le même chemin) ».
- **Aller seulement** : « Arrivée vers 16:20 · nuit 17:22 » ; si l'arrivée dépasse `D`, l'alerte le dit ; la
  question « revenir au départ » ne se pose que si l'utilisateur choisit « Aller et retour ».
- **Arrondi** : `H` est arrondie aux **5 minutes inférieures** (13:43 → 13:40), les arrivées à la minute.
- **Quand on recalcule** : à chaque nouveau chemin BRouter, et au plus toutes les 30 s pendant la marche (la
  projection sur la ligne est déjà faite à chaque position par `GoTo.progress` et `AlertEngine`) ; le coût est celui
  de quelques `TrackStatsCalculator.compute` sur des lignes de quelques centaines de points.
- **Sans altitude** (carte ou trace sans altitudes) : temps sur la distance seule, dit « sans dénivelé connu ».
- **Hors du chemin** (« Aller vers ») : on garde la dernière heure calculée jusqu'au nouveau chemin.
- **Profils Vélo, VTT, Voiture** d'« Aller vers » : pas d'heure de demi-tour (ni allure apprise ni retour par le
  même chemin) ; l'arrivée après la nuit est seulement dite dans la pastille.

**Exemple vérifié par le prototype** (`python3 tools/sortie/demi_tour.py`) : départ du parking des Granges (1041 m) à
09:07 ; à 12:05, 5,20 km, 520 m de montée et 50 m de descente faits (1511 m) ; la Pointe de la Combe (1932 m) est à
3,06 km et 421 m de montée.

| Allure | Sommet | Au parking par le sommet | Demi-tour, nuit 17:22 (fin du crépuscule) | nuit 16:48 (coucher) | nuit 16:06 (crêtes) |
|---|---|---|---|---|---|
| Règle DIN 33466 | 13:52 (1 h 47) | 16:58 | quitter le sommet avant 14:15 | 13:45, à 2,9 km d'ici, vers 1908 m | 13:20, à 2,2 km, vers 1810 m |
| Apprise : plat 4,2 km/h, montée 330 m/h, descente 480 m/h, pauses 12 %, 15 % plus lent aujourd'hui | 14:12 (2 h 07) | 18:11 | **13:40**, à 2,4 km d'ici, vers 1839 m | 13:20, à 1,9 km, vers 1774 m | 13:00, à 1,3 km, vers 1696 m |

La règle fixe dit « ça passe » ; l'allure de ce marcheur, ce jour-là, dit de faire demi-tour avant le sommet. C'est
l'intérêt de N4. Les moments des aperçus en découlent : à 13:10 (ambre), sommet à 1,49 km, ↑ 205 m, 1 h 02 ; à 13:40,
sommet à 770 m, ↑ 105 m, 32 min, et en revenant tout de suite, 7,49 km à refaire, au parking à 17:15 ; à 14:30, sur le
retour, 1,59 km faits et 5,90 km restants, toujours au parking à 17:15.

### 2.5 États et alertes

| État | Quand | Ce qu'on voit |
|---|---|---|
| **Large** | `H` à plus de 30 min | « Demi-tour avant 13:40 · nuit 17:22 », gris (image 3, variante A) |
| **Bientôt** | `H` dans moins de 30 min | la ligne en ambre ; **une** notification (image 5b) « Demi-tour dans 30 min (13:40) », « Pour être au parking avant la nuit (17:22). Par le sommet (14:12), au parking vers 18:11. », boutons « Revenir par le même chemin » et « Détails », vibration et son selon Réglages ▸ Alertes ; en variante C, le bandeau de la carte (image 5) |
| **Maintenant** | `H` atteinte, objectif pas atteint | (image 6) la ligne en rouge, « Demi-tour maintenant · nuit 17:22 », et un bandeau **sous** la pastille, là où `TargetHud` met « Hors du chemin », dans le style des bandeaux de `FollowHud` (rose pâle, titre et une ligne) : « Il est 13:40 : faites demi-tour », « En revenant maintenant, au parking vers 17:15. » ; seule sa rangée de boutons est nouvelle : « Continuer » et « Revenir par le même chemin » (P41.7) au lieu de « Compris » ; notification avec les mêmes boutons, vibration et son |
| **Trop tard** | même un demi-tour tout de suite rentre après `D` | la ligne en rouge « Au parking vers 17:40, après la nuit (17:22) » ; une notification, une seule fois |
| **Au retour** | guidage « Revenir par le même chemin », ou boucle finie | « Au parking vers 17:15 · nuit 17:22 », gris (image 14) ; ambre si l'arrivée passe la nuit (image 14b, « Au parking vers 17:27 · nuit 17:22 ») |

- « Continuer » : plus de notification pour cette sortie ; la ligne reste, en rouge (« Par le sommet : au parking vers
  18:11, après la nuit »).
- Sans enregistrement en cours, le bouton du bandeau devient « Suivre le chemin du retour » : le premier chemin
  calculé depuis le départ (ou la trace suivie depuis son début), à l'envers (§ 2.1).
- Hystérésis : un état ne recule que si `H` gagne 10 min (un replat ne fait pas clignoter l'alerte).
- Notifications : canal existant des alertes (`AndroidAlertNotifier`, celui de l'écart de trace), réglages
  Réglages ▸ Alertes ▸ Vibration et Son. « Vibrer en quittant le chemin » (Réglages ▸ Repères ▸ Aller vers un point)
  reste celui de « Hors du chemin » et ne s'applique pas au demi-tour.
- Écran éteint : la ligne de la notification unique « ToolMap est actif en arrière-plan » (« Vers Pointe de la Combe ·
  3,06 km · arrivée 14:12 ») gagne « · demi-tour 13:40 ».

### 2.6 Où on le voit

- **Avant de partir, dans la feuille de départ d'« Aller vers »** (image 1c, aujourd'hui 1b) : c'est le premier
  endroit où la nuit se dit, avant « Partir ». Les chiffres passent à votre allure (« 8,26 km · ↑ 941 m · 4 h 25 ·
  arrivée 13:32 » au lieu de 4 h 16 et 13:23, question 4), et une ligne de la feuille (pas une pastille de la carte)
  dit le retour : « Aller et retour : au parking vers 17:00 · nuit 17:22 », grise ; ambre si le retour passe la nuit
  (« Aller et retour : au parking vers 17:40, après la nuit (17:22) »). Selon la question 3, « Aller seulement » dit
  l'arrivée à la cible. Même feuille pour « Y aller » et « Définir comme cible ».
- **Pendant la marche** (question 1) : **A** une bande en bas de la pastille de guidage (« Vers … » ou « Suivi : … »,
  image 3) ; **B** une puce à part, empilée sous la pastille là où `TargetHud` met « Hors du chemin » (image 4 ; si l'on
  quitte le chemin, « Hors du chemin » vient sous la puce) ; **C** rien en permanence, seulement les alertes « Bientôt »
  (images 5 et 5b), « Maintenant » (image 6) et « Trop tard ». Couleurs de A et B : grise, ambre dans les 30 dernières
  minutes, rouge à l'heure.
- **Feuille « Heure de demi-tour »** (image 7), ouverte en touchant la bande (A), la puce (B) ou la notification :
  - en tête, « Demi-tour avant 13:40 pour être au parking des Granges avant la nuit (17:22), par le même chemin et à
    votre allure. » ;
  - la frise de 12:00 à 18:30 : « Demi-tour à 13:40 » ramène au parking à 17:15 ; « Par le sommet (14:12) » ramène au
    parking à 18:11, dans la nuit (zone sombre après 17:22) ;
  - **Nuit** : « Fin du crépuscule · 17:22 aujourd'hui », choix « Fin du crépuscule », « Coucher du soleil »,
    « Derrière les crêtes » (seulement quand P41.4 existe), « Heure choisie » ;
  - **Marge avant la nuit** (question 2) : aucune, 15 ou 30 min pour cette sortie ;
  - **Compter le retour** (question 3) : « Aller et retour » ou « Aller seulement » ; une trace suivie en boucle compte
    la fin de la boucle, sans choix ;
  - **Votre allure** (question 4) : « Apprise sur 8 traces de randonnée · aujourd'hui 15 % plus lent que
    d'habitude » ; le détail (plat 4,2 km/h, montée 330 m/h, descente 480 m/h, pauses 12 % ; règle DIN : 4 km/h, 300
    et 500 m/h) en la touchant.
  Les choix sont retenus pour les sorties suivantes (comme ceux de la feuille de départ d'« Aller vers »).
- **Réglages ▸ Alertes** (images 8 et 9), entre « Écart toléré » et « Vibration » : « Heure de demi-tour »
  (interrupteur, « Prévient quand il faut revenir pour être au départ avant la nuit », actif par défaut, question 14),
  puis, s'il est actif, « Nuit » (« Fin du crépuscule · 17:22 aujourd'hui » ; mêmes quatre choix que la feuille).
- **Réglages ▸ Repères ▸ Aller vers un point** (images 9b et 9c) : « Allure de marche » sous « Profil » (§ 2.2).
- La pastille d'« Aller vers » donne la durée et l'arrivée à l'allure apprise (« 2 h 07 · arrivée 14:12 », image 3) ;
  celle du suivi gagne une arrivée (« Arrivée vers 16:20 »), qu'elle n'a pas aujourd'hui.

### 2.7 Ce qui reste hors de P41.6

Les profils autres que la marche ; l'heure de demi-tour pendant la préparation d'un itinéraire (elle demande une
heure de départ : pourra venir avec P41.8, qui en a une) ; la météo.

## 3. P41.7 — Revenir par le même chemin (A8)

### 3.1 Entrée

- **Menu Position** (variante A, question 5, images 10 et 11) : pendant un enregistrement (en cours ou en pause) qui
  a au moins 2 points et 50 m, une ligne sous « Enregistreur de trace », comme « Caler l'altitude… » sous
  « Baromètre » : « Revenir par le même chemin », « Vers le départ · 5,20 km · 2 h 23 » (durée à l'allure de P41.6),
  chevron. Le panneau grandit vers le haut d'une ligne. La toucher ferme le menu et lance le guidage. Sans
  enregistrement, la ligne n'est pas là (la traînée de 30 min ne suffit pas à un retour).
- **Puce d'enregistrement** (variante B, question 5, images 12 et 13) : un bouton pleine largeur « Revenir par le même
  chemin » sous « Pause » et « Arrêter », dans le panneau ouvert depuis la puce. Variante C : les deux.
- **Alerte de demi-tour** : son bouton « Revenir par le même chemin » (§ 2.5, images 5b et 6).

### 3.2 Comportement

- Lance le suivi de la trace en cours **à l'envers et figée à cet instant** :
  `FollowRef(kind = TRACK, id = trackId, reversed = true, untilMillis = maintenant)`. Au chargement
  (`AlertController.loadFollow`), seuls les points d'heure ≤ `untilMillis` sont gardés : la trace continue de
  s'enregistrer (le retour fait partie de la sortie) sans que le chemin à suivre change, y compris après un arrêt du
  processus (l'état est retrouvé avec `untilMillis`). Champ nouveau, nul par défaut : les états déjà gardés se lisent
  comme avant.
- La trace n'est pas touchée : pas d'« Inverser le sens », qui la réécrirait et effacerait ses heures (il en faut pour
  `untilMillis` et pour l'allure apprise).
- « Mode tableau de bord » allumé : l'enregistrement s'arrête quand on quitte l'application, mais le guidage continue
  sur la copie figée.
- « Aller vers » en cours : arrêté (un seul guidage à la fois). Un autre suivi en cours : remplacé, avec le message
  « Suivi de <nom> remplacé par le retour ».
- Alerte d'écart et d'arrivée : celles du suivi, avec les réglages existants (50 m, 3 positions, arrivée à 30 m du
  départ), et un état d'arrivée **neuf** (§ 3.4).
- **Pastille** (image 14) : « Retour au départ » au lieu de « Suivi : <nom> », la barre, « 1,59 km parcourus ·
  5,90 km restants », « Écart : 6 m », « Arrêter » (arrête le guidage, pas l'enregistrement), et avec P41.6 la ligne
  « Au parking vers 17:15 · nuit 17:22 ». Pas de « Sens inverse » : il ramènerait vers le point de demi-tour. La puce
  d'enregistrement continue (« 5 h 23 · 9,08 km »).
- Arrivé au départ : le message d'arrivée du suivi ; l'enregistrement continue jusqu'à ce que l'utilisateur l'arrête.
- Enregistrement arrêté pendant le retour : le guidage continue sur la trace figée.

### 3.3 Détours (question 6)

La trace de l'aller peut contenir un **aller-retour en cul-de-sac** : un crochet jusqu'à un lac ou un point de vue,
fait dans les deux sens sur le même sentier. Dans l'exemple, un crochet de 0,64 km jusqu'au Lac Vert.

- **A** (recommandé, image 14a) : le retour saute les culs-de-sac et seulement eux : un morceau de la trace parcouru
  aller puis retour, à moins de 15 m de lui-même, **en sens contraires**, et qui finit en impasse. Le retour suit le
  sentier principal : 5,90 km restants à 14:30, au parking vers 17:15, avant la nuit. Les lacets et les boucles ne
  sont jamais coupés : deux passages proches parcourus dans le même sens ne sont pas un cul-de-sac.
- **B** (image 14b) : on suit exactement le chemin de l'aller, crochet compris : 6,54 km restants, au parking vers
  17:27, après la nuit (ligne ambre). Et si l'on saute le crochet quand même, le suivi annonce « Hors de la trace » à
  tort.
- **C** (déconseillé) : on coupe aussi les boucles là où la trace se recroise à moins de 15 m. Plus court encore, mais
  dans des lacets serrés, deux virages passent à moins de 15 m l'un de l'autre : couper renverrait droit dans la pente.

### 3.4 À reproduire : l'arrivée du suivi sur la trace en cours

Constaté par la session maître sur l'émulateur le 2026-12-08 (captures `suivi-hors-de-la-trace.jpg` et
`suivi-sens-inverse-arrive.jpg`, commit 41cde6e) : « Suivre cette trace » sur la trace en cours d'enregistrement
affiche tout de suite « Arrivée · Vous avez atteint la fin de la trace » ; après « Sens inverse », la pastille dit
« Arrivé » à 45 % de la barre. **À reproduire avant P41.7** (tâche P41.7.0), deux causes probables : la fin de la trace
suivie est la position du moment (la trace grandit à chaque point), donc le marcheur y est toujours ; l'état d'arrivée
n'est pas remis à zéro au changement de sens. P41.7 ne suit pas la trace qui grandit mais sa copie figée
(`untilMillis`), avec un état d'arrivée neuf ; la correction du suivi d'aujourd'hui sur une trace en cours est à
décider avec la reproduction.

## 4. P41.8 — Heure de retour confiée à un veilleur (N8)

### 4.1 Principe

- Le **randonneur** et le **veilleur** sont membres du même groupe « Entre amis » (un téléphone n'a qu'un groupe de
  ce mode). Le veilleur peut être un proche resté en bas ou la permanence d'un refuge, s'ils ont ToolMap et sont dans
  le groupe. Il peut être « À l'écoute » (sans partager sa position) : il suffit que son téléphone écoute le groupe.
- Le randonneur envoie au groupe une **sortie confiée** : veilleur, heure de retour, marge, itinéraire, informations
  pour les secours. Elle part comme une trame du groupe et reste gardée sur le serveur de coordination, comme un point
  du groupe : un veilleur hors réseau au départ la reçoit en revenant.
- Dès réception, **le téléphone du veilleur règle une alarme à l'heure de retour plus la marge** et le fait savoir
  (« alarme réglée »). À partir de là, plus rien ne dépend du randonneur, de son téléphone, de sa batterie ni de son
  réseau : si la sortie n'est pas terminée à temps, l'alarme sonne. Aucun serveur de plus : le serveur de
  coordination ne fait que porter des trames qu'il ne sait pas lire.
- Ce n'est pas un point du groupe : le choix « Silencieux » ou « Alerte » de « Envoyer au groupe » ne s'y applique pas.
  Le veilleur reçoit toujours une notification sonore (image 22b) ; les autres membres, rien à la réception
  (question 11 pour la suite).
- Ce n'est pas l'idée « prévenir la base quand un membre se tait » (`docs/idees-futur.md`) : ici, seule compte l'heure
  de retour annoncée.
- **Mots** (question 13) : tournures neutres, la personne partie pouvant être un homme ou une femme : « Terminer la
  sortie » chez le randonneur, « Sortie terminée » chez le veilleur, « Pixel 7 n'est pas de retour ».

### 4.2 Confier sa sortie (images 15 à 20)

- **Entrée** (question 7) : **A** (image 16) un bloc « Confier ma sortie · Un membre du groupe est prévenu si vous ne
  rentrez pas » sur l'écran du partage, sous « Envoyer une alerte au groupe », seulement dans un groupe « Entre amis »
  d'au moins deux membres ; la page défile en entier, ce qui suit descend, seul « Inviter » flotte ; **B** (image 17)
  une ligne « Confier ma sortie » dans le menu Position, sous « Partage de position » ; **C** (image 18) au départ d'un
  enregistrement, une ligne « Veilleur : aucun » sous le nom, dans la fenêtre « Enregistrer une trace ».
- **Feuille « Confier ma sortie »** (images 19 et 20) :
  - en tête : « Si vous n'êtes pas de retour à l'heure, son téléphone sonne, même sans nouvelles du vôtre. » ;
  - **Veilleur** : un membre du groupe (avatar, nom, état « En ligne · direct », « À l'écoute » ou « Hors ligne · Il y
    a 14 minutes »), « Changer » ; hors ligne depuis plus de 10 min, la feuille dit qu'il ne recevra la sortie qu'en
    revenant en ligne ;
  - **Retour prévu** : « Aujourd'hui à 17:00 », proposé d'après « Aller vers » ou la trace suivie et l'allure apprise
    (P41.6) quand il y en a une (« D'après « Aller vers » Pointe de la Combe et votre allure · avant la nuit
    (17:22) »), arrondi au quart d'heure supérieur (16:58 → 17:00) ; « Changer ». **Si l'heure choisie passe la nuit**
    (§ 2.3), la ligne passe en ambre, « après la nuit (17:22) », et la feuille propose de partir plus tôt ou de
    prévoir une lampe : l'alarme reste réglée à l'heure choisie ;
  - **Marge avant l'alarme** : 15 min, 30 min, 1 h, 2 h (question 8 ; 30 min par défaut), puis « Son téléphone sonnera
    à 17:30. » ;
  - **Itinéraire** : la trace suivie, l'itinéraire ou la cible d'« Aller vers » s'il y en a (petite carte, « Aller
    vers Pointe de la Combe · 8,26 km · ↑ 941 m · retour par le même chemin »), et une description libre (« Par le Lac
    Vert ; voiture grise au parking des Granges ») ;
  - **Pour les secours** (facultatif, gardé pour les sorties suivantes) : personnes, activité, « Mon téléphone » (lu
    au veilleur s'il appelle le 112), véhicule, équipement ;
  - **Ma position pendant la sortie** (question 9) : interrupteur « Envoyée toutes les 5 min au groupe, même si
    « Partager ma position » est coupé » ;
  - **Si Galaxy A54 ne réagit pas** (question 11) : interrupteur « Les autres membres sonnent 15 min après lui, sauf
    si quelqu'un a répondu » ;
  - en bas : « Confier à Galaxy A54 ».
- Après l'envoi : « Envoyé · en attente de son téléphone » puis « ✓ Confiée à Galaxy A54, reçue à 09:08 ». Tant que
  l'alarme n'est pas réglée, le randonneur le voit : mieux vaut ne pas partir sans ce « ✓ » (un veilleur hors réseau
  la recevra en revenant, s'il revient avant l'heure).

### 4.3 Pendant la sortie, chez le randonneur (image 21)

- Le bloc « Confier ma sortie » devient **« Ma sortie · retour prévu 17:00 »**, « ✓ Confiée à Galaxy A54, reçue à
  09:08 », « Son téléphone sonnera à 17:30 sans nouvelles », boutons **« Terminer la sortie »** et « Changer
  l'heure », ⋮ « Annuler la sortie ». Pas de carte en plus pour l'économiseur de batterie : s'il est allumé, la
  position toutes les 5 min peut partir en retard (§ 4.6), et le veilleur voit son âge.
- La notification de ToolMap (« ToolMap est actif en arrière-plan ») gagne « Sortie confiée · retour 17:00 » et
  l'action « Terminer la sortie ».
- Rappels **sur le téléphone du randonneur** (alarme locale, sans réseau) : à l'heure de retour, « Il est 17:00 : la
  sortie est-elle terminée ? » avec « Terminer la sortie » et « +1 h » ; en revenant à moins de 200 m du départ après
  s'en être éloigné d'un kilomètre, « De nouveau au départ : terminer la sortie ? » ; en arrêtant l'enregistrement
  près du départ, la même question. Jamais de fin de sortie annoncée toute seule (question 12).
- « Changer l'heure » : nouvelle heure envoyée ; tant que le veilleur n'a pas répondu « alarme réglée pour 18:30 », le
  bloc dit « Pas encore reçu : son téléphone sonnera à l'ancienne heure (17:30) ».
- Avec P41.6, l'heure de retour confiée sert d'heure limite au demi-tour si elle est plus tôt que la nuit (§ 2.3).

### 4.4 Chez le veilleur

- **À réception, 09:08** : notification sonore (image 22b, téléphone verrouillé) « Pixel 7 vous confie sa sortie »,
  « Retour prévu 17:00. Sans nouvelles à 17:30, ce téléphone sonnera. » ; la toucher ouvre l'écran du partage, où un
  bloc **« Vous veillez sur Pixel 7 »** prend la place de « Ma sortie », sous « Envoyer une alerte au groupe »
  (image 22) : « Retour prévu 17:00 · alarme à 17:30 », « ✓ Alarme réglée sur ce téléphone », « Dernière position
  reçue à 09:08 », boutons « Sortie terminée » et « Voir sur la carte » ; ⋮ « Je ne peux pas ». L'alarme est réglée
  **sans attendre** que le veilleur ouvre quoi que ce soit.
- **Alarme** : `AlarmManager.setAlarmClock` (exacte, même en veille profonde ; Android affiche le réveil dans la barre
  d'état), réglée de nouveau au démarrage du téléphone (`BOOT_COMPLETED`), après une mise à jour de ToolMap
  (`MY_PACKAGE_REPLACED`) et au changement d'heure ou de fuseau. Une échéance passée pendant que le téléphone était
  éteint sonne au démarrage.
- **À l'heure de retour, sans nouvelles** : notification simple « Pixel 7 devait être de retour à 17:00 · alarme à
  17:30 ».
- **À l'heure plus la marge, sortie toujours pas terminée** (question 10) : sonnerie d'alarme en boucle
  (`USAGE_ALARM`, elle passe le mode silencieux et, sur la plupart des téléphones, « Ne pas déranger »), vibration ;
  **A** (recommandé) écran plein, même verrouillé (image 23), quand Android l'accorde, sinon la notification
  insistante de B ; **B** toujours une notification insistante sur l'écran verrouillé (image 24 : la sonnerie
  continue jusqu'à ce qu'on la touche) ; **C** une notification ordinaire, comme l'alerte au groupe d'aujourd'hui.
  1. Écran plein (image 23) : « 17:30 », « samedi 12 décembre », « Pixel 7 n'est pas de retour », « Retour prévu à
     17:00 (marge 30 min). Dernière position reçue à 16:42, à 0,74 km du parking des Granges. » ; boutons
     **« Je m'en occupe »** (coupe la sonnerie, prévient le groupe, ouvre « Que faire »), **« Sortie terminée »** (le
     randonneur a téléphoné : la sortie est close pour tous), « Reporter 30 min ». La notification de B (image 24)
     dit « Pixel 7 n'est pas de retour », « Retour prévu 17:00, marge de 30 min passée. Dernière position reçue à
     16:42. », boutons « Je m'en occupe » et « Sortie terminée » (« Reporter » est dans l'écran qu'elle ouvre).
  2. Puis l'écran « Que faire » (image 25, 17:31) : « Pixel 7 n'est pas de retour », « Retour prévu 17:00 · alarme
     17:30 » ; la **dernière position reçue** (carte, « 16:42, il y a 49 min », « 45.92824, 6.87491 », « Précision
     ±8 m · altitude 1108 m · batterie 4 % ») et l'**itinéraire** ; « Appeler le 112 » (ouvre le composeur, rien
     n'est appelé sans vous), « Appeler Pixel 7 » (si un numéro a été donné), **« Quoi dire au 112 »** : le texte prêt
     à lire, avec « Copier ». Hors réseau, l'écran marche avec ce que le téléphone a reçu.
- **Quoi dire au 112** (rempli avec les données reçues ; un champ absent est omis ; exemple de l'image 25) : « Une
  personne seule n'est pas rentrée d'une randonnée. Elle devait être de retour à 17:00 au parking des Granges, à
  Chamonix. Sa dernière position connue, à 16:42 : 45.92824, 6.87491, soit 45° 55' 41.7" N, 6° 52' 29.7" E, altitude
  1108 m. Elle allait vers la Pointe de la Combe, retour par le même chemin, par le Lac Vert. Voiture grise au
  parking. Équipement : lampe frontale, couverture de survie. » Le départ, quand il compte, s'écrit de même (« 45.92370,
  6.86940, soit 45° 55' 25.3" N, 6° 52' 09.8" E »).
  Les coordonnées sont celles de `CoordinateFormat` de l'application : degrés décimaux à 5 décimales, point décimal
  (`Locale.ROOT`), puis degrés, minutes, secondes avec des apostrophes droites, quel que soit le format choisi dans
  ToolMap : c'est ce que les secours demandent le plus souvent. Les altitudes s'écrivent sans séparateur de milliers
  (« 1108 m », « 1932 m »), comme partout dans ToolMap.
- **Si le veilleur ne réagit pas** (question 11) : **A** les autres membres du groupe voient la sortie et leur téléphone
  sonne 15 min après celui du veilleur, sauf « Je m'en occupe » ou « Sortie terminée » reçu entre-temps ; **B** ils
  voient la sortie, seul le veilleur sonne ; **C** personne d'autre ne la voit dans ToolMap (la trame reste scellée
  avec la clé du groupe : un autre membre pourrait la lire avec un outil à lui ; la cacher vraiment demanderait une
  clé à deux, hors de P41.8).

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
| état du randonneur | u8 : 0 en cours, 1 terminée, 2 annulée | randonneur |
| prévenir le groupe si pas de réponse | u8 (bit 0) | randonneur |
| départ | i32 × 2, 1e-7 ° | randonneur |
| activité, nombre de personnes | u8, u8 | randonneur |
| itinéraire : texte | u16 + UTF-8, 500 octets au plus | randonneur |
| itinéraire : tracé | u8 genre (0 aucun, 1 point, 2 ligne) ; un point : i32 × 2, 1e-7 ° ; une ligne : u16 + octets de `GroupShape.packTrack` (comme une trace du groupe) | randonneur |
| pour les secours | u16 + UTF-8, 300 octets au plus | randonneur |
| révision du veilleur | u32 | veilleur |
| alarme réglée pour | u32, secondes (0 = pas encore) ; u8 : 1 exacte, 2 approchée | veilleur |
| état du veilleur | u8 : 0 rien, 1 a sonné, 2 « je m'en occupe », 3 « sortie terminée », 4 « je ne peux pas » | veilleur |
| heure de l'état du veilleur | u32, secondes | veilleur |

  86 octets de champs fixes (longueurs et genre du tracé compris), plus les textes et le tracé : **247 octets** avant
  scellement pour la sortie de l'exemple (86 + 54 de description + 99 d'informations pour les secours + 8 pour la
  cible d'« Aller vers », un point), 894 au plus avec un point ; une trace suivie ajoute quelques kilo-octets, et une
  ligne trop longue est simplifiée par `GroupShape` jusqu'à tenir dans la case (17 000 caractères).
- **Deux auteurs, une fusion** : chacun ne réécrit que ses champs et augmente sa révision ; à la réception, chaque
  moitié est prise à la plus grande révision (pas de conflit possible entre eux). « Terminée » (de l'un ou de
  l'autre) et « annulée » sont définitifs. Un téléphone qui reçoit un état moins avancé que le sien réécrit la case du
  serveur avec l'état fusionné (une écriture perdue se répare d'elle-même).
- **Fin** : sortie close (terminée, annulée) gardée 24 h (comme un point retiré, `TOMBSTONE_KEEP_S`), puis effacée de
  tous les téléphones et du serveur ; une sortie dont l'alarme a sonné reste jusqu'à sa clôture, 7 jours au plus.
- **Dernière position** : celle du partage (`b/m<id>/p`, lue aussi par un membre qui arrive). Pendant une sortie
  confiée, question 9 : **A** elle part toutes les 5 min même si « Partager ma position » est coupé (le service du
  partage tourne alors en écoute avec cette seule cadence) ; **B** seulement si le partage est allumé.
- **Une sortie à la fois** par randonneur ; un veilleur peut veiller sur plusieurs.
- **Message court pour le SMS** (lien avec P41.9, session `p41-sans-reseau`) : l'état seul (id, état, heure : 14
  octets avant scellement) doit tenir dans un SMS chiffré quand P41.9 existera, pour qu'une fin de sortie passe là où
  seuls les SMS passent.

### 4.6 Cas limites

| Cas | Ce qui se passe |
|---|---|
| Veilleur hors réseau au départ | La sortie l'attend sur le serveur ; le randonneur voit « en attente de son téléphone ». S'il ne revient pas en ligne avant l'échéance, rien ne sonne chez lui : la feuille le dit avant l'envoi quand il est hors ligne depuis plus de 10 min, et propose un autre veilleur |
| Veilleur ni en partage ni à l'écoute | Son téléphone ne reçoit le groupe qu'en ouvrant ToolMap : la feuille le montre « Hors ligne · Il y a … » et le dit, comme ci-dessus |
| Veilleur hors réseau à l'échéance | L'alarme sonne quand même (elle est dans son téléphone) avec la dernière position reçue et son âge ; elle se met à jour dès le retour du réseau |
| Téléphone du veilleur éteint à l'échéance | Sonne au démarrage si la sortie n'est pas close |
| Randonneur sans batterie ni réseau | Pas de fin de sortie : l'alarme sonne, c'est le but (exemple : batterie à 4 % à 16:42, puis plus rien) |
| Économiseur de batterie chez le randonneur | La position toutes les 5 min peut partir en retard ou par paquets ; le veilleur voit l'âge de la dernière. Rien ne change chez le veilleur : son alarme est exacte |
| Perte du signal GNSS chez le randonneur | Pas de nouvelle position ; « Avertissement de perte de signal » (Réglages ▸ Enregistreur) garde son réglage ; le veilleur voit l'âge de la dernière position |
| « Mode tableau de bord » chez le randonneur | L'enregistrement s'arrête avec l'application ; la position de la sortie vient du service du partage, pas de l'enregistrement : elle continue |
| Heure changée en route | Nouvelle heure envoyée ; tant que le veilleur n'a pas répondu, son téléphone garde l'ancienne heure (il vaut mieux une alarme de trop qu'une de moins), et le randonneur le voit |
| Fin de sortie dite autrement (téléphone, SMS) | Le veilleur touche « Sortie terminée » (bloc ou alarme) : sortie close pour tous, rappels du randonneur arrêtés à son retour en ligne |
| Randonneur oublie « Terminer la sortie » | Rappels locaux (§ 4.3) ; sinon l'alarme sonne et le veilleur l'appelle : c'est une fausse alerte bénigne |
| Veilleur refuse (« Je ne peux pas ») | Le randonneur est prévenu et choisit un autre veilleur |
| Veilleur ou randonneur quitte le groupe, en est retiré, groupe dissous | Demande de confirmation (« Vous veillez sur Pixel 7 jusqu'à 17:30 : quitter quand même ? ») ; le départ clôt la sortie et prévient l'autre |
| Version ancienne chez le veilleur | Pas d'« alarme réglée » : au bout de 2 min en ligne sans réponse, « Son téléphone ne répond pas : version de ToolMap trop ancienne ? » |
| Changement d'heure (été, hiver) | Les heures voyagent en secondes UTC : rien à faire ; chaque téléphone affiche son heure locale |
| Arrêt forcé de ToolMap par le veilleur | Android efface ses alarmes : rien ne peut sonner ; dit dans l'aide |
| Économiseur de batterie du fabricant chez le veilleur (mise en veille profonde) | `setAlarmClock` passe la veille d'Android ; les mises en veille des fabricants sont à vérifier sur de vrais téléphones (Samsung, Xiaomi) ; ToolMap demande déjà d'être exempté des optimisations pour le partage |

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
  touche) sur l'écran verrouillé.
- **Canal** « Veille des sorties » : importance haute, son d'alarme (`AudioAttributes.USAGE_ALARM`), vibration. Le
  même canal porte la notification de réception (image 22b), avec un son de notification.
- Rien d'autre : pas d'appel direct (`ACTION_DIAL`, pas `CALL_PHONE`), pas de contacts.

### 4.8 Vie privée

Tout passe scellé avec la clé du groupe : le serveur ne voit qu'une case de plus. Les membres du groupe peuvent lire
la sortie (question 11) : la feuille le dit avant l'envoi. Le numéro de téléphone et les informations pour les secours
sont facultatifs, gardés seulement dans le téléphone du randonneur et dans la sortie, effacée 24 h après sa clôture.
Aucun journal ni ticket ne contient ces textes (`ProblemScrubber`).

## 5. Liens avec les autres sessions

- **`p41-relief` (P41.4)**, lu sur sa branche le 2026-12-08 (`docs/specs/relief-soleil-vue.md` § 11.1) : le coucher
  et le crépuscule viennent de `SunDay` (P41.4.1, sans altitudes) ; la source « Derrière les crêtes » attend `Horizon`
  et `TerrainSun.lastDirectSun` (P41.4) et n'est pas proposée avant. La brique `fr.toolmap.core.sun` est commune : la
  première session à la coder la pose, l'autre la reprend. **Sa question 6 décide de la nuit pour les deux sessions**
  (a fin du crépuscule civil 17:22, recommandée ; b coucher 16:48 ; c derrière les crêtes 16:06) ; ma question 2 ne
  porte plus que sur la marge.
- **`p41-sans-reseau` (P41.9)** : le SMS chiffré entre membres pourra porter l'état court d'une sortie (« terminée »,
  « nouvelle heure ») et la dernière position (§ 4.5).
- **`p41-interface` (P41.16, mode nuit rouge)** : l'écran d'alarme du veilleur suit le thème ; en mode nuit rouge, le
  rouge de l'alerte reste lisible (à vérifier sur ses aperçus).

## 6. Vérification prévue

- **JVM (`:core`)** : `PaceLearnerTest` (traces synthétiques à allure connue : vitesses retrouvées à 2 % près ;
  pauses sorties du temps de déplacement ; classe sans données → DIN ; tronçon en voiture sans effet sur la médiane) ;
  `NightClockTest` (choix de la source, marge, la plus tôt de la nuit et de l'heure confiée, jour et nuit polaires,
  passage de minuit ; le soleil lui-même est testé par P41.4.1) ; `TurnaroundTest` (l'exemple du § 2.4 au mètre et à
  la minute, les trois modes, « trop tard », sans altitude, hystérésis) ; `FollowRefTest` (`untilMillis` lu et
  écrit, ancien JSON sans le champ) ; `SpurCutterTest` (si la question 6 est A : le crochet du Lac Vert sauté, des
  lacets serrés et une boucle jamais coupés) ; `OutingWireTest` (aller-retour binaire, fusion des deux moitiés dans
  tous les ordres, états définitifs, version ancienne qui jette la trame) ; `MeshNodeOutingTest` (rejeu à une nouvelle
  liaison, case du serveur réparée, clôture et effacement) ; `RescueScriptTest` (texte du 112, coordonnées de
  `CoordinateFormat`).
- **Robolectric** : les aperçus sont des rendus du vrai code (`OutingSceneRenderTest`, 411 × 914 dp,
  `bash tools/sortie/rendus.sh`) ; chaque tâche d'écran rend ses vrais écrans à la même taille, à côté des aperçus
  validés ; `OutingAlarmTest` (alarme réglée, relancée au démarrage, notification insistante sans plein écran).
- **Émulateur (CI)** : contrôle habituel ; reproduction du § 3.4 ; alarme du veilleur avec deux émulateurs et
  l'émulateur Firebase (`scripts/firebase-emulator-test.sh`), écran verrouillé.
- **Vrai téléphone** (l'utilisateur) : voir `rapport.md`, « Ce que je n'ai pas pu vérifier ».
