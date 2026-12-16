# Spécification — Sortie : heure de demi-tour, retour par le même chemin, veilleur (P41.6, P41.7, P41.8)

> **Statut** : conception de la session cloud `p41-sortie` (2026-12-08), reprise après le contrôle sur émulateur de la
> session maître (23 défauts sur c671569, captures réelles poussées en 41cde6e), puis mise d'accord avec le choix de
> l'utilisateur du 2026-12-08 : l'heure à ne pas dépasser est **le dernier soleil derrière les crêtes au point
> d'arrivée** (16:06 dans l'exemple ; § 2.3, avec ce que fait l'alerte quand les altitudes de ce point manquent).
> **Choix de l'utilisateur du 2026-12-09** (page de choix, réponses mot pour mot en tête de `questions.md`) : 1 A, 2 A,
> 3 A, 4 A, 5 A, 6 A, **7 B**, 8 A, 9 A, 10 A, 11 A, 12 A, 13 A, **14 B**, 15 A. La spécification les suit ; les
> variantes non retenues restent nommées, marquées « non retenue ». **Choix de l'utilisateur du 2026-12-12** (3e et 4e
> pages de choix, réponses mot pour mot en tête de `questions.md`) : **16 A** (le menu Position par-dessus la pastille
> d'« Aller vers », § 3.1), **3 b A** (la durée d'un bloc dans la pastille, § 2.6), **V A** (les images refaites après
> le 9 décembre sont bonnes) et **17 A** (la ligne « Altitudes (soleil, vue) » d'« Enregistrer une zone » cochée avec
> l'heure de demi-tour, § 5) ; avec les réponses 10 a et 11 a de `p41-relief`, cette ligne compte ce qu'elle ajoute, et
> le résumé de « Cartes » repliée nomme les altitudes (§ 5).
> **Conception prête, choix reçus** : aucun code de l'application n'est écrit.
> Aperçus : `docs/previews/p41-sortie/` (`index.html` et `img/`, images 1 à 25 citées ci-dessous, avec 1b, 1c, 1d, 3b,
> 5a, 5b, 7b, 7c, 7d, 7e, 9a, 9b, 9c, 14a, 14b, 21a, 21b, 21c et 22b, et une version sombre de 17 d'entre elles : 1d, 3,
> 3b, 4, 5, 5a, 6, 7, 7c, 7d, 7e, 21, 21a, 21b, 21c, 22 et 23 (5b et 22b n'en ont pas) ; 5a, 9a, 21a et 21b sont
> nouvelles, 19 et 20 refaites, après les choix du 2026-12-09 ; 1d et 21c sont nouvelles après le contre-essai du même
> jour, 7c à 7e (« Enregistrer une zone », question 17) après le second, 3b (la durée d'un bloc, § 2.6) après le
> troisième ; le 2026-12-12, l'utilisateur les a validées (V A, 3 b A) ou choisies (21a : 16 A ; 7d : 17 A), sauf 21c et
> 7e, non retenues, et 7c, l'écran d'aujourd'hui). Ce sont des rendus du vrai code de l'écran à la taille du téléphone
> de l'essai (411 × 914 dp), où ce qui est proposé est dessiné avec les pièces de l'application, sur une carte inventée
> (aucune carte réelle, ni le SCAN 25 de l'IGN).
> Questions : `docs/previews/p41-sortie/questions.md` ; rapport, tâches et décisions proposées :
> `docs/previews/p41-sortie/rapport.md`. Propositions d'origine : `docs/plan-propositions-2026-12.md` § 3.4 (N4, A8,
> N8).
> **L'exemple est inventé** : une carte inventée posée sur Chamonix (parking des Granges, Lac Vert, Pointe de la Combe,
> 1932 m), le mardi 8 décembre 2026 pour P41.6 et P41.7, le samedi 12 décembre pour P41.8 ; « Pixel 7 » part,
> « Galaxy A54 » veille. Les heures du soleil sont celles du centre de Chamonix (session `p41-relief`).

## 0. En bref

| | Ce que l'on voit | Ce qui le permet |
|---|---|---|
| **P41.6, heure de demi-tour (N4)** | Coupée d'office, allumée dans Réglages ▸ Alertes. Allumée : dès la feuille de départ d'« Aller vers », « Aller et retour : au parking vers 17:00, après le dernier soleil (16:06). Demi-tour avant 13:00 pour rentrer au soleil. » En marchant, une bande en bas de la pastille : « Demi-tour avant 13:00 · dernier soleil 16:06 », ambre 30 min avant, rouge à l'heure, avec « Revenir par le même chemin ». L'allure apprise sert partout, l'alerte allumée ou non | Allure apprise sur les traces enregistrées (plat, montée, descente, pauses, rythme du jour) ; le dernier soleil derrière les crêtes au point d'arrivée (choix de l'utilisateur, question 6 de `p41-relief`), sur l'horizon du relief ; sans altitudes autour de ce point, le coucher du soleil, et c'est dit |
| **P41.7, revenir par le même chemin (A8)** | « Revenir par le même chemin » sous « Enregistreur de trace » dans le menu Position ; guidage à l'envers sur la trace en cours, figée à cet instant, alertes d'écart et d'arrivée comprises | Le suivi de trace existant (`TrackFollower`, `AlertEngine`) sur une copie figée de la trace en cours |
| **P41.8, veilleur (N8)** | Avant de partir, par une ligne du menu Position, on confie sa sortie (heure de retour, marge, itinéraire) à un membre du groupe « Entre amis » ; sans nouvelles à l'heure plus la marge, **son** téléphone sonne : dernière position, itinéraire, quoi dire au 112 | Une trame chiffrée de plus dans le groupe, gardée sur le serveur de coordination comme les points du groupe ; l'alarme est réglée **dans le téléphone du veilleur** : elle sonne même si le randonneur n'a plus ni batterie ni réseau |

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
  serveur sous `rooms/<pièce>/b/w/p<16 hex>` (trame de 17000 caractères au plus, règles déjà publiées) et rejoués à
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
  - **Aller et retour** : on revient à `S` par le même chemin. Par défaut pour « Aller vers » (choix 3 A) et pour une
    trace suivie dont la fin est à plus de 200 m de son début quand l'utilisateur choisit « Aller et retour ».
  - **Boucle** : la fin de la trace suivie est à moins de 200 m de son début ; finir la boucle **est** le retour.
  - **Aller seulement** : la fin de l'aller est l'arrivée (refuge, gare, voiture laissée en bas) ; par défaut pour une
    trace suivie dont la fin est loin du début.
- **Limite** `D` : l'heure à ne pas dépasser (§ 2.3 : le dernier soleil derrière les crêtes au point d'arrivée, par
  défaut), moins la marge choisie (aucune par défaut, choix 2 A).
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
  à 40 % (choix 4 A).
- **Rythme du jour** : après 30 min et 1 km de marche de la sortie en cours, rapport entre le temps de déplacement réel
  de la partie marchée et ce que le modèle prévoyait pour elle ; lissé (moyenne mobile sur les 30 dernières minutes de
  marche), borné entre 0,7 et 1,6, affiché « 15 % plus lent que d'habitude » (choix 4 A). Dans l'exemple, à 12:05 :
  2 h 58 de marche pour 2 h 34 prévues, soit 1,15.
- **Repli** : sans assez de traces, la règle DIN, dite telle quelle (« Allure : règle DIN, pas encore assez de traces
  de randonnée »). L'utilisateur peut aussi choisir la règle DIN.
- **Où elle sert** (choix 4 A) : partout où ToolMap estime un temps de marche (feuille de départ et pastille
  d'« Aller vers », résumé d'itinéraire, fiche d'une trace), pour que deux écrans ne donnent pas deux durées pour le
  même chemin. Elle sert aussi quand « Heure de demi-tour » est coupée (choix 14 B, § 2.6) : elle donne les temps, pas
  l'alerte.
- **Où on la règle** (images 9b et 9c) : Réglages ▸ Repères ▸ « Aller vers un point », une ligne **« Allure de
  marche »** (« Apprise sur mes traces » ; Apprise · Règle DIN) sous « Profil ». Les deux ne disent pas la même chose :
  le profil choisit le chemin (BRouter), l'allure donne les temps. Elle n'est pas dans Réglages ▸ Alertes.
- **Rangement** : un petit fichier JSON (`files/pace.json`) avec les vitesses par activité, les traces utilisées et
  leur date de modification ; recalculé en arrière-plan à la fin d'un enregistrement et quand la liste change. Le calcul
  porte sur 10 traces de quelques milliers de points : quelques dizaines de millisecondes, sans moteur natif.

### 2.3 L'heure à ne pas dépasser (`ReturnLimit`)

Une petite classe de `:core` (`fr.toolmap.core.sortie.ReturnLimit`) qui choisit l'heure à ne pas dépasser `D` parmi
plusieurs sources, au **point d'arrivée** (`S` en aller et retour ou en boucle, `T` en aller seulement) et le jour de
la sortie. Le soleil vient des briques de P41.4 (session `p41-relief`, `docs/specs/relief-soleil-vue.md` sur sa
branche) : `fr.toolmap.core.sun` (P41.4.1 : `Sun`, `SunDay.of(dayStartMs, lat, lon)`, NOAA de la Library itérée,
sans altitudes) et l'horizon du relief (`Horizon.of`, `TerrainSun.lastDirectSun`, `fr.toolmap.core.relief`). Si P41.6
passe avant, il pose `fr.toolmap.core.sun` selon la même spécification et vit sur le repli tant que l'horizon manque.

**Par défaut : le dernier soleil derrière les crêtes au point d'arrivée** (choix de l'utilisateur du 2026-12-08,
question 6 de `p41-relief`, réponse c). C'est « rentrer au soleil » (froid, neige qui regèle), pas seulement « rentrer
de jour » : quand le soleil passe derrière une crête, le ciel reste clair, et la nuit ne vient qu'à la fin du
crépuscule. Le 2026-12-09, l'utilisateur a décidé la **marge** (aucune, choix 2 A) et le **repli** sans altitudes (le
coucher du soleil, dit partout, choix 15 A : ci-dessous).

| Source (mêmes mots partout : images 7, 7b et 9) | Calcul | Disponible |
|---|---|---|
| **Dernier soleil** (par défaut) | `TerrainSun.lastDirectSun(Horizon.of(relief, lat, lon), lat, lon, …)` : le dernier instant où le bord du soleil passe au-dessus du relief, vu du point d'arrivée, ce jour-là | avec P41.4 ; il faut les altitudes autour du point (ci-dessous) |
| **Coucher du soleil** | `SunDay.sunset` (soleil à −0,833°), sans relief | avec P41.4.1, partout, hors ligne |
| **Fin du crépuscule** | `SunDay.civilDusk` (soleil à −6°) : on y voit encore sans lampe en terrain découvert, pas en forêt | avec P41.4.1, partout, hors ligne |
| **Heure choisie** | une heure donnée par l'utilisateur (dernier bus, fermeture du refuge) | tout de suite |
| **Heure de retour confiée au veilleur** | si une sortie est confiée (P41.8), son heure de retour : on vise la plus tôt des deux | avec P41.8 |

**L'horizon du point d'arrivée** (`Horizon.of`, P41.4) se calcule **une fois par sortie**, au lancement d'« Aller vers »
ou du suivi : il ne dépend pas de l'heure, et le point d'arrivée ne bouge pas. En aller et retour, c'est là où l'on
part : au parking, il y a souvent du réseau. Il lit les altitudes autour du point jusqu'à 60 km, par bandes de zooms
(zoom 13 jusqu'à 3 km, puis 12, 11 et 10, zoom 9 jusqu'à 60 km : spec du relief § 4.1), soit, pour un seul point,
jusqu'à environ 60 tuiles et 8 Mo (une quarantaine en général ; spec du relief § 9) : en ligne à travers l'intercepteur,
les tuiles enregistrées d'abord ; hors ligne, celles d'une zone enregistrée avec ses altitudes (ligne « Altitudes
(soleil, vue) » d'« Enregistrer une zone », cochée d'office quand « Heure de demi-tour » est allumée, choix 17 A ; ou
cartes selon l'altitude : § 5). Le résultat est gardé avec la sortie (quelques millisecondes de calcul attendues en
Kotlin, spec du relief § 5).

**Quand les altitudes manquent** (choix 15 A) :

- **Aucune altitude près du point d'arrivée** (pas même la première bande, 3 km autour), ou P41.4 pas encore là :
  `D` devient le **coucher du soleil** (`SunDay.sunset`), qui se calcule partout. L'alerte marche de la même façon
  (mêmes états, mêmes moments, même marge) ; seule l'heure change, et **c'est dit partout où elle se lit** (image 7b) :
  - la bande et l'écran éteint : « Demi-tour avant 13:20 · coucher 16:48 » ;
  - la feuille : en tête « … avant le coucher du soleil (16:48) … » ; « Rentrer avant » : « Le dernier soleil,
    derrière les crêtes · pas connu ici » ; une note ambre sous les choix : « Sans les altitudes autour du parking, le
    dernier soleil derrière les crêtes n'est pas connu : l'heure suit le coucher du soleil (16:48), qui vient plus
    tard. Pour le connaître hors ligne, enregistrez la zone avec ses altitudes. » (la dernière phrase suit la
    réponse a de la question 7 de `p41-relief`, décidée le 2026-12-09 : la ligne « Altitudes (soleil, vue) »
    d'« Enregistrer une zone ») ; la frise montre l'après-coucher et la nuit ;
  - les notifications : « Pour être au parking avant le coucher du soleil (16:48). » ;
  - la feuille de départ : « Aller et retour : au parking vers 17:00, après le coucher du soleil (16:48) », puis la
    même note.

  Le coucher vient **plus tard** que le dernier soleil (42 min dans l'exemple), l'heure de demi-tour aussi (13:20 au
  lieu de 13:00) : c'est pourquoi c'est dit. Rien n'est retranché pour « deviner » le relief, car une marge inventée
  serait fausse ailleurs ; la marge (aucune d'office, choix 2 A) reste au choix de l'utilisateur. Côté journal :
  `Problems.expected("sortie.limit.relief", …)`, comme `relief.dem.missing` dans P41.4, jamais de ticket.
- **Altitudes sur une partie des bandes seulement** (par exemple jusqu'à 12 km) : l'horizon s'arrête à la dernière
  bande lue, comme dans P41.4 (« relief pris en compte jusqu'à 12 km : altitudes manquantes au-delà ») ; `D` est le
  dernier soleil sur cet horizon, et « Rentrer avant » le dit avec ces mots. Une crête plus lointaine ne peut que
  cacher le soleil **plus tôt** : l'heure ne peut être que trop tardive, jamais trop prudente. En vallée, ce sont les
  crêtes proches qui comptent.
- **Les altitudes arrivent pendant la sortie** (réseau retrouvé) : l'horizon est calculé au recalcul suivant (30 s au
  plus, § 2.4), `D` passe au dernier soleil, la bande et la feuille changent de mots. Si `H` avance au point de changer
  d'état (de « Large » à « Bientôt » ou « Maintenant »), l'alerte de ce nouvel état part comme d'habitude : l'hystérésis
  du § 2.5 ne la retient pas, car c'est la limite qui a changé, pas la marche.
- **Pas de soleil au point d'arrivée ce jour-là** (fond de vallée à l'ombre en hiver), ou **soleil déjà passé derrière
  les crêtes au départ** : « rentrer au soleil » n'a plus de sens ; `D` est le coucher du soleil, dit « Pas de soleil
  au parking aujourd'hui (relief) : coucher du soleil, 16:48 » ou « Soleil derrière les crêtes depuis 14:10 : coucher
  du soleil, 16:48 ».

Autres cas :

- Jour ou nuit polaire (`SunDay.polar`) : ni coucher ni crépuscule ; « Pas de nuit aujourd'hui » ou « Nuit polaire »,
  et seuls le dernier soleil (s'il y en a un) et l'heure choisie comptent.
- Le jour de la sortie est celui de l'heure prévue d'arrivée (une sortie qui passe minuit vise le soleil du lendemain).
- **Marge** (choix 2 A) : aucune par défaut, 15 ou 30 min pour une sortie (ligne « Marge » de la feuille, image 7) ;
  retirée de `D`.
- L'icône de « Rentrer avant » suit la source : le soleil qui se couche (« wb_twilight » de Material, à ajouter à
  `SettingsIcons`) pour le dernier soleil et le coucher, la lune (`Bedtime`) pour la fin du crépuscule, une horloge
  pour l'heure choisie.
- Exemple (centre de Chamonix, 8 décembre 2026, prototype `tools/sortie/demi_tour.py`, mêmes heures que `p41-relief`) :
  dernier soleil derrière les crêtes 16:06, coucher 16:48, fin du crépuscule civil 17:22. Le samedi 12 : coucher
  16:47, fin du crépuscule 17:22. Le 16:06 est celui que `p41-relief` a calculé sur le relief réel : je le reprends
  sans le recalculer.

### 2.4 Le calcul

On connaît : la position et l'heure actuelles, le chemin de l'aller (avec altitudes quand la carte ou la trace en ont),
le chemin du retour, l'allure et `D`.

- `aller(x)` : temps pour aller de la position actuelle au point situé `x` mètres plus loin sur l'aller.
- `retour(x)` : temps pour revenir de ce point à `S` par le chemin du retour.
- **Aller et retour** : `H` est la plus grande heure `t = maintenant + aller(x)` telle que `t + retour(x) ≤ D`.
  `t + retour(x)` croît avec `x` : une dichotomie sur `x` (au mètre près, 40 pas au plus) suffit.
  - Si l'on peut aller à `T` et revenir avant `D` : `H = D − retour(T)`, dit « Quitter le sommet avant … ».
  - Sinon `H` tombe avant `T` : « Demi-tour avant 13:00 », avec le lieu (« à 1,3 km d'ici, vers 1696 m »).
  - Si même un demi-tour tout de suite rentre après `D` : « Même en faisant demi-tour maintenant, au parking vers
    16:40, après le dernier soleil (16:06) ».
- **Boucle** : on compare finir la boucle (`aller(T)`) et revenir sur ses pas (`retour(0)`). Tant que finir rentre
  avant `D` : « Fin de la boucle vers 15:40 · dernier soleil 16:06 ». Sinon, si revenir sur ses pas rentre plus tôt
  et avant `D`, `H` est calculée comme en aller et retour, avec « (par le même chemin) ».
- **Aller seulement** : « Arrivée vers 15:40 · dernier soleil 16:06 » (le dernier soleil au point d'arrivée `T`) ; si
  l'arrivée dépasse `D`, l'alerte le dit ; la question « revenir au départ » ne se pose que si l'utilisateur choisit
  « Aller et retour ».
- **Arrondi** : `H` est arrondie aux **5 minutes inférieures** (13:24 → 13:20), les arrivées à la minute.
- **Quand on recalcule** : à chaque nouveau chemin BRouter, et au plus toutes les 30 s pendant la marche (la
  projection sur la ligne est déjà faite à chaque position par `GoTo.progress` et `AlertEngine`) ; le coût est celui
  de quelques `TrackStatsCalculator.compute` sur des lignes de quelques centaines de points. `D` ne se recalcule pas à
  chaque fois : l'horizon du point d'arrivée est calculé une fois par sortie (§ 2.3).
- **Chemin sans altitudes** (carte ou trace sans altitudes) : temps sur la distance seule, dit « sans dénivelé
  connu ». À ne pas confondre avec les altitudes autour du point d'arrivée, qui donnent `D` (§ 2.3).
- **Hors du chemin** (« Aller vers ») : on garde la dernière heure calculée jusqu'au nouveau chemin.
- **Profils Vélo, VTT, Voiture** d'« Aller vers » : pas d'heure de demi-tour (ni allure apprise ni retour par le
  même chemin) ; l'arrivée après `D` est seulement dite dans la pastille.

**Exemple vérifié par le prototype** (`python3 tools/sortie/demi_tour.py`) : départ du parking des Granges (1041 m) à
09:07 ; à 12:05, 5,20 km, 520 m de montée et 50 m de descente faits (1511 m) ; la Pointe de la Combe (1932 m) est à
3,06 km et 421 m de montée.

| Allure | Sommet | Au parking par le sommet | Demi-tour, dernier soleil 16:06 (par défaut) | coucher 16:48 (repli sans altitudes) | fin du crépuscule 17:22 |
|---|---|---|---|---|---|
| Règle DIN 33466 | 13:52 (1 h 47) | 16:58 | 13:20, à 2,2 km d'ici, vers 1810 m | 13:45, à 2,9 km, vers 1908 m | quitter le sommet avant 14:15 |
| Apprise : plat 4,2 km/h, montée 330 m/h, descente 480 m/h, pauses 12 %, 15 % plus lent aujourd'hui | 14:12 (2 h 07) | 18:11 | **13:00**, à 1,3 km d'ici, vers 1696 m | 13:20, à 1,9 km, vers 1774 m | 13:40, à 2,4 km, vers 1839 m |

Pour rentrer au soleil, les deux allures disent de faire demi-tour avant le sommet, mais pas au même endroit : à 13:20
et 2,2 km d'ici selon la règle DIN, à 13:00 et 1,3 km selon l'allure de ce marcheur ce jour-là. En suivant la règle
fixe, il serait au parking vers 16:40, à l'ombre depuis 34 min. Avec la fin du crépuscule, la règle fixe dirait même
« ça passe » (quitter le sommet avant 14:15). C'est l'intérêt de N4.

Les moments des aperçus en découlent :

- au départ, 09:07 (image 1c), à l'allure habituelle (pas encore de rythme du jour) : aller et retour au parking vers
  17:00, après le dernier soleil ; demi-tour avant 13:00 (calcul 13:01), à 7,41 km du parking, vers 1815 m ;
- 12:05 (images 3 et 7 ; 4, non retenue) : demi-tour avant 13:00, à 1,3 km d'ici ;
- 12:30, « Bientôt » (images 5a et 5b ; 5, non retenue) : 5,80 km du parking, 1594 m ; sommet à 2,46 km, ↑ 338 m,
  1 h 42 ;
- 13:00, « Maintenant » (image 6) : 6,53 km du parking, 1694 m ; sommet à 1,73 km, ↑ 238 m, 1 h 12 ; en revenant tout
  de suite, 6,53 km à refaire en 3 h 05, au parking vers 16:05 ;
- 13:55, sur le retour (image 14) : 1,82 km faits et 4,71 km restants, vers 1467 m, toujours au parking vers 16:05 ;
- images 14a et 14b, **un exemple à part** (question 6, A retenue : § 3.3) : le même marcheur, le même jour, dont
  l'aller est passé par le Lac Vert (un aller-retour de 0,64 km à 3,35 km du parking, 12 min à son allure du jour) ; il
  passe au km 5,2 du sentier à 12:17 au lieu de 12:05. L'heure de demi-tour se calcule sur le chemin du retour de la
  variante : **A** (crochet sauté, retenue) demi-tour avant 13:05, à 6,36 km du parking par le sentier, vers 1671 m ; à
  14:00, 1,84 km faits et 4,52 km restants, vers 1450 m, au parking vers 16:05 ; **B** (crochet refait, non retenue)
  demi-tour avant 12:55 (calcul 12:58), à 6,12 km, vers 1638 m ; à 13:51, 1,91 km faits et 4,85 km restants, vers
  1422 m, au parking vers 15:59 (56 min après le demi-tour, une de plus qu'en A, pour que les chiffres arrondis de
  l'image s'additionnent : 6,12 + 0,64 + 1,91 = 8,67 km enregistrés, 1,91 + 4,85 = 6,76 km de l'aller) ;
- sans altitudes autour du parking (image 7b) : demi-tour avant 13:20 (calcul 13:24), au parking vers 16:40, avant le
  coucher (16:48).

### 2.5 États et alertes

Seulement quand « Heure de demi-tour » est allumée (Réglages ▸ Alertes ; coupée d'office, choix 14 B, § 2.6). La
bande en bas de la pastille (choix 1 A) dit chaque état.

| État | Quand | Ce qu'on voit |
|---|---|---|
| **Large** | `H` à plus de 30 min | « Demi-tour avant 13:00 · dernier soleil 16:06 », gris (image 3) |
| **Bientôt** | `H` dans moins de 30 min | la bande en ambre (image 5a) ; **une** notification (image 5b) « Demi-tour à 13:00 » (l'heure, pas « dans 30 min », qui vieillirait sur l'écran verrouillé ; un titre trop long, Android le coupe par « … »), « Pour rentrer au parking au soleil (jusqu'à 16:06). Par le sommet (14:12), au parking vers 18:11. », boutons « Revenir par le même chemin » et « Détails », vibration et son selon Réglages ▸ Alertes ; pas de bandeau sur la carte (celui de la variante C, image 5, n'est pas retenu) |
| **Maintenant** | `H` atteinte, objectif pas atteint | (image 6) la bande en rouge, « Demi-tour maintenant · dernier soleil 16:06 », et un bandeau **sous** la pastille, là où `TargetHud` met « Hors du chemin », dans le style des bandeaux de `FollowHud` (rose pâle, titre et une ligne) : « Il est 13:00 : faites demi-tour », « En revenant maintenant, au parking vers 16:05. » ; seule sa rangée de boutons est nouvelle : « Continuer » et « Revenir par le même chemin » (P41.7) au lieu de « Compris » ; si l'on a aussi quitté le chemin, « Hors du chemin » s'empile sous ce bandeau (le demi-tour d'abord) ; notification avec les mêmes boutons, vibration et son |
| **Trop tard** | même un demi-tour tout de suite rentre après `D` | la bande en rouge « Au parking vers 16:40, après le dernier soleil (16:06) » ; une notification, une seule fois |
| **Au retour** | guidage « Revenir par le même chemin », ou boucle finie | « Au parking vers 16:05 · dernier soleil 16:06 », gris (images 14 et 14a ; « Au parking vers 15:59 » en 14b) ; ambre si l'arrivée passe la limite (« Au parking vers 16:20 · dernier soleil 16:06 », après une longue pause ; pas d'image) |

- **Les mots suivent la source** de `D` (§ 2.3). Dans la bande : « dernier soleil 16:06 », « coucher 16:48 », « nuit
  17:22 », « limite 16:30 » (heure choisie), « retour prévu 17:00 » (heure confiée au veilleur). Dans les phrases :
  « pour rentrer au parking au soleil (jusqu'à 16:06) », « pour être au parking avant le coucher du soleil (16:48) »,
  « … avant la nuit (17:22) », « … avant 16:30 », « … à l'heure de retour prévue (17:00) ».
- **La nuit reste dite** quand une arrivée la passe aussi, quelle que soit la source (« de nuit (17:22) ») : c'est
  elle qui demande une lampe.
- « Continuer » : plus de notification pour cette sortie ; la bande reste, en rouge (« Par le sommet : au parking vers
  18:11, de nuit (17:22) »).
- Sans enregistrement en cours, le bouton du bandeau devient « Suivre le chemin du retour » : le premier chemin
  calculé depuis le départ (ou la trace suivie depuis son début), à l'envers (§ 2.1).
- Hystérésis : un état ne recule que si `H` gagne 10 min (un replat ne fait pas clignoter l'alerte). Un changement de
  source en cours de sortie (§ 2.3, altitudes arrivées) n'est pas retenu par elle.
- Notifications : canal existant des alertes (`AndroidAlertNotifier`, celui de l'écart de trace), réglages
  Réglages ▸ Alertes ▸ Vibration et Son. « Vibrer en quittant le chemin » (Réglages ▸ Repères ▸ Aller vers un point)
  reste celui de « Hors du chemin » et ne s'applique pas au demi-tour.
- Écran éteint : la ligne de la notification unique « ToolMap est actif en arrière-plan » (« Vers Pointe de la Combe ·
  3,06 km · arrivée 14:12 ») gagne « · demi-tour 13:00 ».

### 2.6 Où on le voit

- **Avant de partir, dans la feuille de départ d'« Aller vers »** (image 1c, aujourd'hui 1b), quand « Heure de
  demi-tour » est allumée : c'est le premier endroit où la limite se dit, avant « Partir ». Les chiffres passent à votre
  allure (« 8,26 km · ↑ 941 m · 4 h 25 · arrivée 13:32 » au lieu de 4 h 16 et 13:23, choix 4 A), et une ligne de la
  feuille (pas une pastille de la carte) dit le retour. Dans l'exemple, elle est ambre, car l'aller et retour finit
  après le dernier soleil : « Aller et retour : au parking vers 17:00, après le dernier soleil (16:06). Demi-tour avant
  13:00 pour rentrer au soleil. » ; elle est grise quand il rentre avant (« Aller et retour : au parking vers 15:40 ·
  dernier soleil 16:06 »). « Aller et retour » est le choix d'office (3 A) ; avec « Aller seulement », choisi dans la
  feuille (image 7), elle dit l'arrivée à la cible. Même feuille pour « Y aller » et « Définir comme cible ». L'alerte
  coupée (d'office, choix 14 B), la ligne n'est pas là : la feuille est celle d'aujourd'hui, aux chiffres de votre
  allure (4 h 25, arrivée 13:32) ; c'est ce que ToolMap montre d'office (image 1d ; aujourd'hui, image 1b).
- **Pendant la marche** (choix 1 A) : une bande en bas de la pastille de guidage (« Vers … » ou « Suivi : … »,
  image 3), grise, ambre dans les 30 dernières minutes (image 5a), rouge à l'heure (image 6) ; les alertes du § 2.5
  (images 5b et 6). Non retenues : **B**, une puce à part, empilée sous la pastille là où `TargetHud` met « Hors du
  chemin » (image 4) ; **C**, rien en permanence, seulement les alertes, avec un bandeau sur la carte (image 5).
- **Feuille « Heure de demi-tour »** (image 7 ; sans altitudes, image 7b), ouverte en touchant la bande ou la
  notification :
  - en tête, « Demi-tour avant 13:00 pour rentrer au parking des Granges au soleil (jusqu'à 16:06), par le même chemin
    et à votre allure. » ;
  - la frise de 12:00 à 18:30 : « Demi-tour à 13:00 » ramène au parking à 16:05, juste avant le dernier soleil ;
    « Par le sommet (14:12) » ramène au parking à 18:11, de nuit ; une zone claire après le dernier soleil (16:06) et
    une zone sombre après la fin du crépuscule (17:22), nommées sous l'axe ;
  - **Rentrer avant** : « Le dernier soleil, derrière les crêtes · 16:06 », choix « Dernier soleil », « Coucher du
    soleil », « Fin du crépuscule », « Heure choisie » ; sans altitudes, « · pas connu ici » et la note ambre du
    § 2.3 ;
  - **Marge** : aucune (d'office, choix 2 A), 15 ou 30 min pour cette sortie ;
  - **Compter le retour** : « Aller et retour » (d'office pour « Aller vers », choix 3 A) ou « Aller seulement » ; une
    trace suivie en boucle compte la fin de la boucle, sans choix ;
  - **Votre allure** (choix 4 A) : « Apprise sur 8 traces de randonnée · aujourd'hui 15 % plus lent que
    d'habitude » ; le détail (plat 4,2 km/h, montée 330 m/h, descente 480 m/h, pauses 12 % ; règle DIN : 4 km/h, 300
    et 500 m/h) en la touchant.
  Les choix sont retenus pour les sorties suivantes (comme ceux de la feuille de départ d'« Aller vers »).
- **Réglages ▸ Alertes** (aujourd'hui image 8 ; images 9a et 9), entre « Écart toléré » et « Vibration » : « Heure de
  demi-tour » (interrupteur, « Prévient quand il faut revenir pour être au départ à temps »), **coupé d'office**
  (choix 14 B, image 9a), puis, une fois allumé, « Rentrer avant » (image 9 : « Le dernier soleil, derrière les crêtes,
  au point d'arrivée » ; mêmes quatre choix que la feuille ; sans heure, puisqu'il n'y a pas encore de point
  d'arrivée).
- **Coupée, rien du demi-tour ne se montre** : ni ligne du retour dans la feuille de départ (image 1d), ni bande, ni
  alerte, ni « · demi-tour 13:00 » dans la notification de ToolMap, même pour une sortie confiée à un veilleur (son
  heure de retour n'allume pas l'alerte, § 4.3). Ne changent pas : l'allure apprise (§ 2.2) et ses temps, et « Revenir
  par le même chemin » (P41.7), qui ne dépend pas de l'alerte. Rien ne propose de l'allumer ailleurs que dans Réglages ▸
  Alertes (réponse B de la question 14 : « on l'allume dans Réglages ▸ Alertes »).
- **Réglages ▸ Repères ▸ Aller vers un point** (images 9b et 9c) : « Allure de marche » sous « Profil » (§ 2.2).
- La pastille d'« Aller vers » donne la durée et l'arrivée à l'allure apprise (« 2 h 07 · arrivée 14:12 », image 3) ;
  celle du suivi gagne une arrivée (« Arrivée vers 16:20 »), qu'elle n'a pas aujourd'hui. La durée y reste d'un bloc :
  des espaces insécables dans la durée (« 2 h 07 », « 45 min » d'un bloc), de chaque côté du « h » ; une seule espace
  insécable déplacerait la coupure entre « 2 » et « h ». Aujourd'hui `TrackFormat.duration` écrit « 2 h 07 » et
  « 45 min » avec des espaces simples, que la ligne de la pastille (`TargetHud`) reprend telles quelles : elle se coupe
  en fin de ligne (« 2 h » puis « 07 »). Hors 3b, toutes les images où cette ligne se voit sont faites avec ce code et
  montrent la coupure : de jour, 1, 3, 4, 5, 5a, 6, 7, 10, 11, 12, 13, 17, 20, 21a, 21b et 21c (1, 10 et 12 sont l'écran
  d'aujourd'hui) ; de nuit, 3, 4, 5, 5a, 6, 7, 21a, 21b et 21c. L'image 3b (validée le 2026-12-12 : choix 3 b A) est
  l'image 3 avec la durée d'un bloc, de jour et de nuit : « 3,06 km par les chemins · ↑ 421 m · », puis « 2 h 07 »
  entier à la ligne ; la pastille garde sa hauteur. La règle vaut pour toutes les durées de la pastille : les autres
  images ne sont pas refaites.

### 2.7 Ce qui reste hors de P41.6

Les profils autres que la marche ; l'heure de demi-tour pendant la préparation d'un itinéraire (elle demande une
heure de départ : pourra venir avec P41.8, qui en a une) ; la météo.

## 3. P41.7 — Revenir par le même chemin (A8)

### 3.1 Entrée

- **Menu Position** (choix 5 A, images 10 et 11) : pendant un enregistrement (en cours ou en pause) qui a au moins 2
  points et 50 m, une ligne sous « Enregistreur de trace », comme « Caler l'altitude… » sous « Baromètre » : « Revenir
  par le même chemin », « Vers le départ · 5,20 km · 2 h 23 » (durée à l'allure de P41.6), chevron. Le panneau grandit
  vers le haut d'une ligne. La toucher ferme le menu et lance le guidage. Sans enregistrement, la ligne n'est pas là (la
  traînée de 30 min ne suffit pas à un retour). Avec une sortie confiée (P41.8), la ligne « Ma sortie » s'ajoute en bas
  du menu : le panneau grandit de deux lignes et passe sur le bas de la pastille d'« Aller vers » (image 21a), comme
  aujourd'hui déjà tout menu long : sa hauteur est limitée à l'écran moins la barre et 96 dp (`menuMaxHeight` de
  `MapScreen`), il peut donc monter jusqu'à 72 dp du haut de l'écran. **Choix 16 A** de l'utilisateur (2026-12-12,
  « menu par-dessus la pastille ») : ce recouvrement est gardé, toutes les lignes visibles, la pastille entière dès que
  le menu se ferme ; rien à changer. Non retenue (16 B, image 21c) : arrêter le menu 8 dp sous la pastille, qui reste
  entière, et faire défiler le reste (« Ma sortie » coupée en bas du menu, sans barre de défilement), pour tous les
  panneaux de la barre (Menu, Cartes, Traces et Croquis, Position) sous une pastille ou un bandeau du haut.
- Non retenu (5 B, image 13) : un bouton « Revenir par le même chemin » dans le panneau de la puce d'enregistrement ;
  ni la C (les deux). La puce reste celle d'aujourd'hui (image 12).
- **Alerte de demi-tour**, quand elle est allumée : son bouton « Revenir par le même chemin » (§ 2.5, images 5b et 6).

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
- **Pastille** (image 14) : « Retour au départ » au lieu de « Suivi : <nom> », la barre, « 1,82 km parcourus · 4,71 km
  restants », « Écart : 6 m », « Arrêter » (arrête le guidage, pas l'enregistrement), et avec P41.6, quand « Heure de
  demi-tour » est allumée, la ligne « Au parking vers 16:05 · dernier soleil 16:06 » (« Heure de demi-tour » arrive
  coupée, choix 14 B ; coupée, la pastille finit au bouton « Arrêter », sans la bande du bas). Pas de « Sens inverse » :
  il ramènerait vers le point de demi-tour. La puce d'enregistrement continue (« 4 h 48 · 8,35 km »).
- Arrivé au départ : le message d'arrivée du suivi ; l'enregistrement continue jusqu'à ce que l'utilisateur l'arrête.
- Enregistrement arrêté pendant le retour : le guidage continue sur la trace figée.

### 3.3 Détours (choix 6 A : sauter les culs-de-sac)

La trace de l'aller peut contenir un **aller-retour en cul-de-sac** : un crochet jusqu'à un lac ou un point de vue,
fait dans les deux sens sur le même sentier. Les images 14a et 14b sont **un exemple à part** (§ 2.4) : l'aller est
passé par le Lac Vert, un aller-retour de 0,64 km à 3,35 km du parking (12 min à l'allure du jour). Le choix vaut
aussi pour l'heure de demi-tour (P41.6), qui se calcule sur le chemin du retour (`retour(x)`, § 2.4).

- **A** (retenue, image 14a) : le retour saute les culs-de-sac et seulement eux : un morceau de la trace parcouru
  aller puis retour, à moins de 15 m de lui-même, **en sens contraires**, et qui finit en impasse. Le retour suit le
  sentier principal : demi-tour avant 13:05, à 6,36 km du parking par le sentier ; à 14:00, 4,52 km restants, au
  parking vers 16:05, avant le dernier soleil. Les lacets et les boucles ne sont jamais coupés : deux passages proches
  parcourus dans le même sens ne sont pas un cul-de-sac.
- **B** (non retenue, image 14b) : on suit exactement le chemin de l'aller, crochet compris. Le retour a 0,64 km et
  12 min de plus, et l'heure de demi-tour les compte : demi-tour avant 12:55, 10 min plus tôt et 0,24 km plus bas qu'en
  A ; à 13:51, 4,85 km restants, au parking vers 15:59. Et si l'on saute le crochet quand même, le suivi annonce « Hors
  de la trace » à tort.
- **C** (déconseillée, non retenue) : on coupe aussi les boucles là où la trace se recroise à moins de 15 m. Plus court
  encore, mais dans des lacets serrés, deux virages passent à moins de 15 m l'un de l'autre : couper renverrait droit
  dans la pente.

### 3.4 À reproduire : l'arrivée du suivi sur la trace en cours

Constaté par la session maître sur l'émulateur le 2026-12-08 (captures `suivi-hors-de-la-trace.jpg` et
`suivi-sens-inverse-arrive.jpg`, commit 41cde6e) : « Suivre cette trace » sur la trace en cours d'enregistrement
affiche tout de suite « Arrivée · Vous avez atteint la fin de la trace » ; après « Sens inverse », la pastille dit
« Arrivé » à 45 % de la barre. **À reproduire avant P41.7** (tâche P41.7.0), deux causes probables : la fin de la trace
suivie est la position du moment (la trace grandit à chaque point), donc le marcheur y est toujours ; l'état d'arrivée
n'est pas remis à zéro au changement de sens. P41.7 ne suit pas la trace qui grandit mais sa copie figée
(`untilMillis`), avec un état d'arrivée neuf ; la correction du suivi d'aujourd'hui sur une trace en cours est à
décider avec la reproduction.

**Corrigé le 2026-12-16 (P41.7.0, choix par défaut)** : la première cause est reproduite par un test (`AlertEngineTest`,
le marcheur au bout de la ligne : « Arrivée » au premier point). Deux corrections : l'arrivée n'est annoncée qu'après
s'être trouvé à plus de 30 m de la fin depuis le début du suivi ; « Suivre cette trace » sur la trace en cours
d'enregistrement lance « Retour au départ » (la même chose que « Revenir par le même chemin »). Le « Arrivé » à 45 %
après « Sens inverse » n'a pas pu être reproduit sans l'émulateur : sur une trace très courte (moins de 70 m), 30 m de
la fin tombent avant la moitié de la barre ; « Sens inverse » n'est plus proposé sur la trace en cours.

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
  Le veilleur reçoit toujours une notification sonore (image 22b) ; les autres membres, rien à la réception (pour la
  suite, choix 11 A : ils sonnent 15 min après le veilleur, § 4.4).
- Ce n'est pas l'idée « prévenir la base quand un membre se tait » (`docs/idees-futur.md`) : ici, seule compte l'heure
  de retour annoncée.
- **Mots** (choix 13 A) : tournures neutres, la personne partie pouvant être un homme ou une femme : « Terminer la
  sortie » chez le randonneur, « Sortie terminée » chez le veilleur, « Pixel 7 n'est pas de retour ».

### 4.2 Confier sa sortie (images 17, 19 et 20)

- **Entrée** (choix 7 B, image 17) : une ligne « Confier ma sortie » dans le menu Position, sous « Partage de
  position », seulement dans un groupe « Entre amis » d'au moins deux membres. La toucher ferme le menu et ouvre la
  feuille « Confier ma sortie » par-dessus la carte (images 19 et 20, comme la feuille de départ d'« Aller vers »).
  L'écran du partage du randonneur ne change pas (image 15). Non retenues : **A** (image 16), un bloc « Confier ma
  sortie » sur l'écran du partage, sous « Envoyer une alerte au groupe » ; **C** (image 18), une ligne « Veilleur :
  aucun » dans la fenêtre « Enregistrer une trace ».
- **Feuille « Confier ma sortie »** (images 19 et 20) :
  - en tête : « Si vous n'êtes pas de retour à l'heure, son téléphone sonne, même sans nouvelles du vôtre. » ;
  - **Veilleur** : un membre du groupe, présenté comme dans la liste des membres de l'écran du partage : son jeton
    (`MemberBadge`, 40 dp : l'icône qu'il a choisie, de sa couleur, sur un disque clair cerclé de sa couleur ; le
    disque est presque noir pour une couleur claire), son nom et son état (« En ligne · Il y
    a 1 minute », « À l'écoute » ou « Hors ligne · Il y a 14 minutes »), « Changer » ; hors ligne depuis plus de
    10 min, la feuille dit qu'il ne recevra la sortie qu'en revenant en ligne ;
  - **Retour prévu** : « Aujourd'hui à 17:00 », proposé d'après « Aller vers » ou la trace suivie et l'allure apprise
    (P41.6) quand il y en a une (« D'après « Aller vers » Pointe de la Combe et votre allure · avant la nuit
    (17:22) »), arrondi au quart d'heure supérieur (16:58 → 17:00) ; « Changer ». **Si l'heure choisie passe la nuit**
    (§ 2.3), la ligne passe en ambre, « après la nuit (17:22) », et la feuille propose de partir plus tôt ou de
    prévoir une lampe : l'alarme reste réglée à l'heure choisie. Ici, c'est bien la **nuit** (fin du crépuscule) qui
    compte, quelle que soit la limite de l'alerte de demi-tour : l'heure de retour règle l'alarme du veilleur, et la
    mise en garde porte sur la lampe. L'alerte de demi-tour, elle, vise la plus tôt de sa limite (le dernier soleil,
    16:06 le mardi) et de l'heure confiée (§ 2.3) ;
  - **Marge avant l'alarme** : 15 min, 30 min, 1 h, 2 h (30 min d'office, choix 8 A), puis « Son téléphone sonnera
    à 17:30. » ;
  - **Itinéraire** : la trace suivie, l'itinéraire ou la cible d'« Aller vers » s'il y en a (petite carte, « Aller
    vers Pointe de la Combe · 8,26 km · ↑ 941 m · retour par le même chemin »), et une description libre (« Par le Lac
    Vert ; voiture grise au parking des Granges ») ;
  - **Pour les secours** (facultatif, gardé pour les sorties suivantes) : personnes, activité, « Mon téléphone » (lu
    au veilleur s'il appelle le 112), véhicule, équipement ;
  - **Ma position pendant la sortie** (choix 9 A) : interrupteur « Envoyée toutes les 5 min au groupe, même si
    « Partager ma position » est coupé » ;
  - **Si Galaxy A54 ne réagit pas** (choix 11 A) : interrupteur « Les autres membres sonnent 15 min après lui, sauf
    si quelqu'un a répondu » ;
  - en bas : « Confier à Galaxy A54 ».
- Après l'envoi, la feuille se ferme. La ligne du menu Position devient « Ma sortie » (§ 4.3, image 21a) et dit
  « Envoyée · en attente de son téléphone », puis « Confiée à Galaxy A54 · alarme à 17:30 » ; la feuille « Ma sortie »
  dit « ✓ Confiée à Galaxy A54, reçue à 09:08 » (image 21b). Tant que l'alarme n'est pas réglée, le randonneur le
  voit : mieux vaut ne pas partir sans ce « ✓ » (un veilleur hors réseau la recevra en revenant, s'il revient avant
  l'heure).

### 4.3 Pendant la sortie, chez le randonneur (images 21a et 21b)

- Dans le menu Position, la ligne « Confier ma sortie » devient **« Ma sortie · retour prévu 17:00 »** (image 21a), avec
  en dessous « Envoyée · en attente de son téléphone », puis « Confiée à Galaxy A54 · alarme à 17:30 » ; elle reste la
  dernière du menu. Pendant « Aller vers », le menu passe sur le bas de la pastille (21a ; choix 16 A, § 3.1). La
  toucher ferme le menu et ouvre la feuille **« Ma sortie »** par-dessus la carte (image 21b) : « Ma sortie · retour
  prévu 17:00 », « ✓ Confiée à Galaxy A54, reçue à 09:08 », « Son téléphone sonnera à 17:30 sans nouvelles », boutons
  **« Terminer la sortie »** et « Changer l'heure », ⋮ « Annuler la sortie » : les mots et les boutons du bloc de la
  variante A (image 21, non retenue), tels quels. L'écran du partage du randonneur ne change pas (image 15). Pas de
  carte en plus pour l'économiseur de batterie : s'il est allumé, la position toutes les 5 min peut partir en retard
  (§ 4.6), et le veilleur voit son âge.
- La notification de ToolMap (« ToolMap est actif en arrière-plan ») gagne « Sortie confiée · retour 17:00 » et
  l'action « Terminer la sortie ».
- Rappels **sur le téléphone du randonneur** (alarme locale, sans réseau) : à l'heure de retour, « Il est 17:00 : la
  sortie est-elle terminée ? » avec « Terminer la sortie » et « +1 h » ; en revenant à moins de 200 m du départ après
  s'en être éloigné d'un kilomètre, « De nouveau au départ : terminer la sortie ? » ; en arrêtant l'enregistrement
  près du départ, la même question. Jamais de fin de sortie annoncée toute seule (choix 12 A).
- « Changer l'heure » (dans la feuille) : nouvelle heure envoyée ; tant que le veilleur n'a pas répondu « alarme
  réglée pour 18:30 », la ligne du menu et la feuille disent « Pas encore reçu : son téléphone sonnera à l'ancienne
  heure (17:30) ».
- Avec P41.6, quand « Heure de demi-tour » est allumée (§ 2.6), l'heure de retour confiée sert d'heure limite au
  demi-tour si elle est plus tôt que la limite choisie (le dernier soleil par défaut, § 2.3). Coupée, elle ne
  l'allume pas.

### 4.4 Chez le veilleur

- **À réception, 09:08** : notification sonore (image 22b, téléphone verrouillé) « Pixel 7 vous confie sa sortie »,
  « Retour prévu 17:00. Sans nouvelles à 17:30, ce téléphone sonnera. » ; la toucher ouvre l'écran du partage, où un
  bloc **« Vous veillez sur Pixel 7 »** s'affiche sous « Envoyer une alerte au groupe » (image 22 ; il reste là avec le
  choix 7 B, qui ne porte que sur l'endroit d'où l'on confie sa sortie) : « Retour prévu 17:00 · alarme à 17:30 »,
  « ✓ Alarme réglée sur ce téléphone », « Dernière position reçue à 09:08 », boutons « Sortie terminée » et « Voir sur
  la carte » ; ⋮ « Je ne peux pas ». L'alarme est réglée **sans attendre** que le veilleur ouvre quoi que ce soit.
- **⋮ « Je ne peux pas »** : une confirmation « Prévenir Pixel 7 que vous ne pouvez pas veiller ? », « Votre alarme
  reste réglée jusqu'à ce que son téléphone ait reçu votre réponse. », boutons « Prévenir » et « Annuler ». Le refus
  part au groupe ; tant que le téléphone du randonneur ne l'a pas reçu, le bloc du veilleur dit « Refus envoyé · votre
  alarme reste réglée tant que Pixel 7 ne l'a pas reçu » (une alarme de trop vaut mieux qu'une de moins) ; dès qu'il l'a
  reçu, l'alarme est retirée et le bloc disparaît. S'il ne le reçoit jamais (hors réseau jusqu'à l'échéance), l'alarme
  sonne chez le veilleur comme prévu. Chez le randonneur, la ligne « Ma sortie » du menu Position et sa feuille passent
  en ambre, « Galaxy A54 ne peut pas veiller » (pas d'image), la feuille avec **« Choisir un autre veilleur »**
  (rouvre la feuille « Confier ma sortie », image 19, avec la même heure et le même itinéraire), et une notification
  « Galaxy A54 ne peut pas veiller sur votre sortie ».
- **Alarme** : `AlarmManager.setAlarmClock` (exacte, même en veille profonde ; Android affiche le réveil dans la barre
  d'état), réglée de nouveau au démarrage du téléphone (`BOOT_COMPLETED`), après une mise à jour de ToolMap
  (`MY_PACKAGE_REPLACED`) et au changement d'heure ou de fuseau. Une échéance passée pendant que le téléphone était
  éteint sonne au démarrage.
- **À l'heure de retour, sans nouvelles** : notification simple « Pixel 7 devait être de retour à 17:00 · alarme à
  17:30 ».
- **À l'heure plus la marge, sortie toujours pas terminée** (choix 10 A) : sonnerie d'alarme en boucle
  (`USAGE_ALARM`, elle passe le mode silencieux et, sur la plupart des téléphones, « Ne pas déranger »), vibration ;
  écran plein, même verrouillé (image 23), quand Android l'accorde ; sinon une notification insistante sur l'écran
  verrouillé (image 24 : la sonnerie continue jusqu'à ce qu'on la touche). Non retenues : **B**, toujours la
  notification insistante ; **C**, une notification ordinaire, comme l'alerte au groupe d'aujourd'hui.
  1. Écran plein (image 23) : « 17:30 », « samedi 12 décembre », « Pixel 7 n'est pas de retour », « Retour prévu à
     17:00 (marge 30 min). Dernière position reçue à 16:42, à 0,74 km du parking des Granges. » ; boutons
     **« Je m'en occupe »** (coupe la sonnerie, prévient le groupe, ouvre « Que faire »), **« Sortie terminée »** (le
     randonneur a téléphoné : la sortie est close pour tous), « Reporter 30 min ». La notification de repli (image 24)
     dit « Pixel 7 n'est pas de retour », « Retour prévu 17:00, marge de 30 min passée. Dernière position reçue à
     16:42. », boutons « Je m'en occupe » et « Sortie terminée » (« Reporter » est dans l'écran qu'elle ouvre).
  2. Puis l'écran « Que faire » (image 25, 17:31) : « Pixel 7 n'est pas de retour », « Retour prévu 17:00 · alarme
     17:30 » ; la **dernière position reçue** (petite carte où elle est le jeton du membre, estompé comme toute
     position ancienne sur la carte du groupe, avec son nom à droite ; « 16:42, il y a 49 min », « 45.92824,
     6.87491 », « Précision ±8 m · altitude 1108 m · batterie 4 % ») et l'**itinéraire** ; « Appeler le 112 »
     (ouvre le composeur, rien n'est appelé sans vous), « Appeler Pixel 7 » (si un numéro a été donné), **« Quoi
     dire au 112 »** : le texte prêt à lire, avec « Copier ». Hors réseau, l'écran marche avec ce que le téléphone a reçu.
- **Quoi dire au 112** (rempli avec les données reçues ; un champ absent est omis ; exemple de l'image 25) : « Une
  personne seule n'est pas rentrée d'une randonnée. Elle devait être de retour à 17:00 au parking des Granges, à
  Chamonix. Sa dernière position connue, à 16:42 : 45.92824, 6.87491, soit 45° 55' 41.7" N, 6° 52' 29.7" E, altitude
  1108 m. Elle allait vers la Pointe de la Combe, retour par le même chemin, par le Lac Vert. Voiture grise au
  parking. Équipement : lampe frontale, couverture de survie. » Le départ, quand il compte, s'écrit de même (« 45.92370,
  6.86940, soit 45° 55' 25.3" N, 6° 52' 09.8" E »). Chaque coordonnée reste sur une ligne (espaces insécables à
  l'intérieur ; la ligne ne peut se couper qu'après la virgule qui sépare la latitude de la longitude), pour être
  lue d'un trait au téléphone.
  Les coordonnées sont celles de `CoordinateFormat` de l'application : degrés décimaux à 5 décimales, point décimal
  (`Locale.ROOT`), puis degrés, minutes, secondes avec des apostrophes droites, quel que soit le format choisi dans
  ToolMap : c'est ce que les secours demandent le plus souvent. Les altitudes s'écrivent sans séparateur de milliers
  (« 1108 m », « 1932 m »), comme partout dans ToolMap.
- **Si le veilleur ne réagit pas** (choix 11 A) : les autres membres du groupe voient la sortie et leur téléphone
  sonne 15 min après celui du veilleur, sauf « Je m'en occupe » ou « Sortie terminée » reçu entre-temps (interrupteur
  allumé d'office dans la feuille, image 20). Non retenues : **B**, ils voient la sortie, seul le veilleur sonne ;
  **C**, personne d'autre ne la voit dans ToolMap (la trame reste scellée avec la clé du groupe : un autre membre
  pourrait la lire avec un outil à lui ; la cacher vraiment demanderait une clé à deux, hors de P41.8).

### 4.5 Protocole

- **Nouveau type de trame `OUTING` (17)**, propagé comme un texte (`ctrl`), rejoué à chaque nouvelle liaison comme un
  point du groupe, et **gardé sur le serveur** sous `rooms/<pièce>/b/w/p<id de la sortie>` : les règles publiées le
  permettent déjà (`p` + 16 hexadécimaux, 17000 caractères au plus), rien à republier dans la console. Une version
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
| nom du départ | u16 + UTF-8, 60 octets au plus (le waypoint du randonneur le plus proche du départ, à 200 m au plus ; vide sinon : réponse de l'utilisateur du 2026-12-14) | randonneur |
| révision du veilleur | u32 | veilleur |
| alarme réglée pour | u32, secondes (0 = pas encore) ; u8 : 1 exacte, 2 approchée | veilleur |
| état du veilleur | u8 : 0 rien, 1 a sonné, 2 « je m'en occupe », 3 « sortie terminée », 4 « je ne peux pas » | veilleur |
| heure de l'état du veilleur | u32, secondes | veilleur |

  88 octets de champs fixes (longueurs et genre du tracé compris), plus les textes et le tracé : **268 octets** avant
  scellement pour la sortie de l'exemple (88 + 54 de description + 99 d'informations pour les secours + 19 pour le nom
  du départ, « Parking des Granges », + 8 pour la cible d'« Aller vers », un point), 956 au plus avec un point ; une trace suivie ajoute quelques kilo-octets, et une
  ligne trop longue est simplifiée par `GroupShape` jusqu'à tenir dans la case (17000 caractères).
- **Deux auteurs, une fusion** : chacun ne réécrit que ses champs et augmente sa révision ; à la réception, chaque
  moitié est prise à la plus grande révision (pas de conflit possible entre eux). « Terminée » (de l'un ou de
  l'autre) et « annulée » sont définitifs. Un téléphone qui reçoit un état moins avancé que le sien réécrit la case du
  serveur avec l'état fusionné (une écriture perdue se répare d'elle-même).
- **Fin** : sortie close (terminée, annulée) gardée 24 h (comme un point retiré, `TOMBSTONE_KEEP_S`), puis effacée de
  tous les téléphones et du serveur ; une sortie dont l'alarme a sonné reste jusqu'à sa clôture, 7 jours au plus.
- **Dernière position** : celle du partage (`b/m<id>/p`, lue aussi par un membre qui arrive). Pendant une sortie
  confiée (choix 9 A), elle part toutes les 5 min même si « Partager ma position » est coupé (le service du partage
  tourne alors en écoute avec cette seule cadence), tant que l'interrupteur de la feuille (image 20) est allumé. Non
  retenue : **B**, seulement si le partage est allumé.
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
| Veilleur refuse (« Je ne peux pas ») | Le randonneur est prévenu (ligne « Ma sortie » et sa feuille en ambre, notification) et choisit un autre veilleur ; l'alarme du veilleur reste réglée jusqu'à ce que le téléphone du randonneur ait reçu le refus (§ 4.4) |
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
la sortie (choix 11 A) : la feuille le dit avant l'envoi. Le numéro de téléphone et les informations pour les secours
sont facultatifs, gardés seulement dans le téléphone du randonneur et dans la sortie, effacée 24 h après sa clôture.
Aucun journal ni ticket ne contient ces textes (`ProblemScrubber`).

## 5. Liens avec les autres sessions

- **`p41-relief` (P41.4)**, lu sur sa branche le 2026-12-08, relu le 2026-12-12 (22204111 ;
  `docs/specs/relief-soleil-vue.md` § 9 et § 11.1) : **sa question 6 est tranchée** (réponse c, le dernier soleil
  derrière les crêtes au point d'arrivée, choix de l'utilisateur du 2026-12-08). L'alerte de demi-tour dépend donc de
  `Horizon` et de `TerrainSun.lastDirectSun` (P41.4) pour sa source par défaut, et de `SunDay` (P41.4.1) pour le repli
  et les autres sources. La brique `fr.toolmap.core.sun` est commune : la première session à la coder la pose, l'autre
  la reprend. **Sa question 7 (les altitudes d'une zone hors ligne) est tranchée** (réponse a, transmise le 2026-12-09 :
  « les altitudes hors ligne : a, ligne Altitudes dans Enregistrer une zone ») : une ligne « Altitudes (soleil, vue) »
  dans « Enregistrer une zone », cochée quand l'outil « Soleil et vue » a servi (spec du relief § 9 ; aperçus 26 à 32 de
  `p41-relief`, et 7c à 7e ici). Hors ligne, l'alerte a donc ses altitudes là où une zone a été enregistrée avec elles ;
  ailleurs, elle vit sur le repli du § 2.3 (le coucher, dit partout : choix 15 A), dont la note renvoie à cette ligne.
  **Choix 17 A** de l'utilisateur (2026-12-12, « cochée avec l’heure de demi-tour ») : la ligne est cochée d'office
  aussi quand « Heure de demi-tour » est allumée, au prix des altitudes autour de la zone jusqu'à 60 km (quand elle est
  la seule ligne d'altitudes, jusqu'à environ 15 Mo pour une zone de 10 × 10 km selon sa place dans la grille des
  tuiles, 12 Mo pour 5 × 5 km, 24 Mo pour 20 × 20 km, 51 Mo pour 40 × 40 km) ; elle reste décochable. L'alerte arrive
  coupée (choix 14 B) : seuls ceux qui l'allument paient cette place, et c'est hors réseau qu'elle sert le plus. Non
  retenue (17 B) : la règle de `p41-relief` telle quelle, cochée seulement quand l'outil a servi. **La ligne elle-même
  suit les réponses 10 a et 11 a de `p41-relief`** (2026-12-12 : « deux lignes, chacune sa case » ; « le résumé nomme
  les altitudes » ; spec du relief § 9) : « Altitudes (soleil, vue) » est une ligne à part, sous « Altitudes (pour IGN
  Pentes) » d'une carte selon l'altitude, avec sa propre case ; les deux lisent la même source (Terrarium), et elle
  compte ce qu'elle ajoute aux tuiles des lignes au-dessus d'elle, à 124 Kio la tuile (« Altitudes (pour IGN Pentes) »
  aussi, au lieu des 20 Ko d'aujourd'hui). Pour la zone de 10 × 10 km des images 7c à 7e : **62 tuiles et 7,9 Mo** (90
  tuiles et 11,4 Mo quand « Altitudes (pour IGN Pentes) » est décochée), et en tout **607 tuiles et 22,6 Mo** (545
  tuiles et 14,8 Mo sans elle). « Cartes » repliée, son résumé nomme les altitudes et leur poids (« IGN Pentes
  (montagne), OpenTopoMap · 2 sur 2 · altitudes 12,4 Mo ») ; dépliée, la liste garde ses 216 dp, et la ligne, la
  quatrième, se voit en faisant défiler. Images 7c (aujourd'hui), 7d (17 A, cochée) et 7e (17 B, non retenue), restées
  comme elles étaient à la demande de la session maître : elles comptent la ligne à part (90 tuiles et 11,4 Mo ; 635
  tuiles et 22,3 Mo en tout, soit 28 tuiles comptées deux fois), et leur résumé ne nomme que les cartes. La ligne telle
  qu'elle sera codée est celle des images 28 et 30 de `p41-relief`, posée par sa tâche P41.4.6, qui corrige aussi le
  poids des tuiles d'altitude d'aujourd'hui (20 Ko chacune tant que moins de 20 tuiles de la source sont enregistrées,
  `ZoneEstimator`, au lieu de 124 à 149 Kio en montagne) ; la case cochée d'office avec l'alerte vient avec la tâche
  P41.6.8 (rapport, § 6).
- **`p41-sans-reseau` (P41.9)** : le SMS chiffré entre membres pourra porter l'état court d'une sortie (« terminée »,
  « nouvelle heure ») et la dernière position (§ 4.5).
- **`p41-interface` (P41.16, mode nuit rouge)** : l'écran d'alarme du veilleur suit le thème ; en mode nuit rouge, le
  rouge de l'alerte reste lisible (à vérifier sur ses aperçus).

## 6. Vérification prévue

- **JVM (`:core`)** : `PaceLearnerTest` (traces synthétiques à allure connue : vitesses retrouvées à 2 % près ;
  pauses sorties du temps de déplacement ; classe sans données → DIN ; tronçon en voiture sans effet sur la médiane) ;
  `ReturnLimitTest` (choix de la source ; dernier soleil sur un horizon synthétique ; repli sur le coucher sans
  altitudes, horizon partiel, pas de soleil au point d'arrivée, soleil déjà passé au départ ; marge ; la plus tôt de
  la limite et de l'heure confiée ; jour et nuit polaires ; passage de minuit ; le soleil et l'horizon eux-mêmes sont
  testés par P41.4) ; `TurnaroundTest` (l'exemple du § 2.4 au mètre et à la minute, les trois modes, « trop tard »,
  chemin sans altitudes, hystérésis, changement de source en cours de sortie, rien quand le réglage est coupé, ce qui
  est son état d'office) ; `FollowRefTest` (`untilMillis` lu et
  écrit, ancien JSON sans le champ) ; `SpurCutterTest` (choix 6 A : le crochet du Lac Vert sauté, 4,52 km restants à
  14:00 comme l'image 14a, des lacets serrés et une boucle jamais coupés) ; `OutingWireTest` (aller-retour
  binaire, fusion des deux moitiés dans tous les ordres, états définitifs, version ancienne qui jette la trame) ;
  `MeshNodeOutingTest` (rejeu à une nouvelle liaison, case du serveur réparée, clôture et effacement) ;
  `RescueScriptTest` (texte du 112, coordonnées de `CoordinateFormat`, chaque coordonnée sans coupure).
- **Robolectric** : les aperçus sont des rendus du vrai code (`OutingSceneRenderTest`, 411 × 914 dp,
  `bash tools/sortie/rendus.sh`) ; chaque tâche d'écran rend ses vrais écrans à la même taille, à côté des aperçus
  validés (dont 1d, 3b, 5a, 9a, 19, 20, 21a et 21b, faits ou refaits après les choix du 2026-12-09 et validés le
  2026-12-12 ; 7d pour la case de la ligne « Altitudes (soleil, vue) », dont la forme et les chiffres sont ceux des
  images 28 et 30 de `p41-relief`) ; `OutingAlarmTest` (alarme réglée, relancée au démarrage, notification insistante
  sans plein écran).
- **Émulateur (CI)** : contrôle habituel ; reproduction du § 3.4 ; alarme du veilleur avec deux émulateurs et
  l'émulateur Firebase (`scripts/firebase-emulator-test.sh`), écran verrouillé. Les captures se prennent sur des
  cartes libres (OpenStreetMap, IGN Pentes), jamais sur le SCAN 25 de l'IGN (règle 11 du § 2 de
  `docs/plan-propositions-2026-12.md`).
- **Vrai téléphone** (l'utilisateur) : voir `rapport.md`, « Ce que je n'ai pas pu vérifier ».
