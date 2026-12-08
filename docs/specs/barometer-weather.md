# Baromètre météo : historique, courbe et alerte de chute de pression (P41.3)

> Conception du 2026-12-08 (session cloud `p41-barometre`, proposition N7, priorité 3 de l'utilisateur), **en attente
> des choix de l'utilisateur** : aperçus, questions et rapport dans `docs/previews/p41-barometre/`. Rien n'est codé.
> « (Q n) » renvoie à la question n de `docs/previews/p41-barometre/questions.md` : la valeur écrite ici est la
> recommandation, elle suivra la réponse.
>
> Mots de l'utilisateur : « Ce sera ma P3, le rythm de prise de mesure devra se calé sur le rythm GPS pour la
> préservation de la batterie, sauf si peu energivor ».
>
> Chiffres : simulation `tools/baro-sim/sim.py` (100 tirages par cas ; tableaux complets dans
> `tools/baro-sim/results.md`). Sources de l'énergie et de la météo : `docs/previews/p41-barometre/rapport.md` § 3.

## 1. Ce que fait la fonction

- Elle garde la **pression ramenée au niveau de la mer** (celle des cartes météo), mesurée par le baromètre du
  téléphone et corrigée de l'altitude où il se trouve, un point toutes les 5 à 10 minutes, sur 72 h (Q8).
- Elle montre la **courbe des dernières 24 h** et la **tendance sur 3 h** (« stable », « en baisse », « baisse
  rapide »…).
- Elle **prévient** par une notification quand la pression baisse vite : 3 hPa en 3 h par défaut (Q2), seuil réglable
  de 2 à 6 hPa.
- C'est une **tendance, pas une prévision** : une chute de pression précède souvent une perturbation de quelques
  heures, sans le garantir ; un temps qui se gâte sans baisse de pression (orage de chaleur l'après-midi) n'est pas vu.
- Seulement sur un téléphone qui a un baromètre (§ 8.3).

## 2. L'existant

- **`BarometricAltimeter`** (`:core`, P9.5, ADR-025) : filtre de Kalman à une dimension sur la pression au niveau de
  la mer. Chaque altitude de référence en déduit une mesure : relief Terrarium (σ 20 m), GPS au-dessus du niveau de la
  mer (σ = max(précision verticale, 8 m)), GPS de référentiel inconnu (σ 60 m), saisie de l'utilisateur (σ 2 m, repart
  de zéro). L'incertitude croît de 1 hPa par heure ; une référence d'une même source au plus toutes les 30 s ; valeur
  aberrante au-delà de 4 σ, reprise après 5 refus. Atmosphère standard : `Atmosphere`.
- **`AltitudeService`** (`:data`) : nourrit le filtre (positions ; relief à la première position précise, puis toutes
  les 5 min ou tous les 500 m ; calage à la main) et publie `AltitudeStatus` (pression lue, pression au niveau de la
  mer, calé ou non).
- **`AndroidPressureSource`** (`:app`) : `Sensor.TYPE_PRESSURE` à environ une mesure par seconde, **seulement tant que
  des positions sont écoutées** (`attach` / `detach`) et que le mode d'altitude n'est pas « GPS seulement ».
- **Interface** : la ligne baromètre de la boîte GPS (« 812,37 hPa ↑ 1874 m », un appui ouvre le calage),
  l'interrupteur « Baromètre » et « Caler l'altitude… » du panneau Positionnement (ADR-053), « Altitude » dans
  Réglages ▸ Position.
- **Ce qui manque** : l'historique ; une mesure quand rien n'écoute les positions (le soir au bivouac, le capteur est
  éteint) ; la tendance ; l'alerte. Et le filtre de l'altitude, tel qu'il est, n'est pas fait pour la météo (§ 4.1).
- Le capteur réel et la qualité du calage n'ont encore jamais été vus sur un téléphone (P9.5 est 🔄 dans
  `docs/PLAN.md`).

## 3. La grandeur suivie

- `P0 = P / (1 − h / 44 330,77)^5,255876` (atmosphère standard), où `P` est la pression lue et `h` l'altitude.
- Une erreur d'altitude devient une erreur sur `P0` : `dP0/dh = 5,255876 × P0 / (44 330,77 − h)`, soit
  **0,12 hPa par mètre** au niveau de la mer et 0,127 hPa/m à 2 300 m. **10 m d'erreur d'altitude font 1,2 à 1,3 hPa**,
  presque la moitié du seuil d'alerte. Toute la difficulté est là : séparer ce que change l'altitude de ce que change
  la météo.
- Ordres de grandeur : la marée barométrique fait varier la pression d'environ 0,5 hPa, deux fois par jour (maxima
  vers 10 h et 22 h) ; le Met Office classe la tendance sur 3 h en « lente » (0,1 à 1,5 hPa), « en baisse » (1,6 à
  3,5), « rapide » (3,6 à 6,0) et « très rapide » (plus de 6,0) ; l'alarme d'orage des montres Suunto se déclenche à
  4 hPa en 3 h.

## 4. Estimation

### 4.1 Un second filtre, le « filtre météo »

Le filtre de l'altitude reçoit une altitude GPS toutes les 30 s, à ± 8 m au mieux. Les erreurs du GPS durent plusieurs
minutes (multitrajets, satellites visibles) et celles du relief suivent le terrain : la pression au niveau de la mer
qu'il estime en marchant bouge avec elles. Simulé sur une randonnée enregistrée (1 200 m de montée, temps stable), sa
tendance sur 3 h se trompe de 0,76 hPa (moyenne quadratique) avec de bonnes références (relief ± 10 m, GPS ± 8 m) et
de 1,58 hPa avec des références médiocres (relief ± 20 m, GPS ± 15 m) : 157 fausses alertes à 3 hPa pour 100
randonnées.

Proposé : **un second filtre pour la météo**, de la même classe `BarometricAltimeter`, réglé plus lent :

| Réglage | Filtre de l'altitude (inchangé) | Filtre météo |
|---|---|---|
| Dérive de la pression au niveau de la mer | 1 hPa/h | 0,7 hPa/h |
| Écart minimal entre deux références d'une même source | 30 s | 2 min |
| Altitude GPS (σ) | max(précision verticale, 8 m) | max(précision verticale, 15 m) |
| Relief (σ, cadence) | 20 m ; 5 min ou 500 m | le même relevé, partagé |
| Calage à la main | oui (repart de zéro) | **non** : il corrige l'altitude affichée ; dans la courbe, il ferait une marche prise pour de la météo |
| Référence « repos » (§ 4.2) | non | oui |

Même randonnée, filtre météo : 0,50 hPa (bonnes références) et 0,77 hPa (médiocres) ; 0 à 3 fausses alertes pour 100
randonnées (§ 6.4). Le prix : en marchant, une vraie baisse est vue 35 min après un baromètre parfait (médiane), le
temps que le filtre lent la suive. **L'altitude affichée ne change pas** : son filtre reste tel qu'il est.

### 4.2 La référence « repos »

Au repos, l'altitude ne change pas : tout changement de pression vient de la météo. Nouvelle source
`ReferenceSource.REST` : au début d'un repos, l'altitude du filtre météo à cet instant est retenue ; ensuite, à chaque
mesure (au plus toutes les 2 min), elle est redonnée au filtre comme référence, à ± 1,5 m (le téléphone bouge un peu
dans la tente ou sur la table). La pression au niveau de la mer suit alors la pression lue, au bruit du capteur près.
Simulé au bivouac, une mesure toutes les 10 min : tendance juste à 0,14 hPa près (moyenne quadratique), 0,8 hPa au
pire.

Le repos s'arrête dès qu'un mouvement est vu (§ 4.3). Après un trou de plus de 30 min sans mesure, il repart de
l'altitude du moment : le téléphone a pu bouger sans qu'on le voie.

### 4.3 Repos, marche, « aveugle »

| État | Quand | Ce que reçoit le filtre météo |
|---|---|---|
| **Au repos** | GPS allumé : toutes les positions des 3 dernières minutes à moins de max(30 m, 2 × précision) de la dernière. GPS éteint : aucun mouvement vu depuis la mesure précédente | la référence « repos » |
| **En marche** | GPS allumé, et pas au repos | altitude GPS et relief |
| **Aveugle** | GPS éteint, et mouvement vu | rien : la pression au niveau de la mer est gardée telle quelle, l'altitude suit la pression lue |
| **Sans mesure** | aucune mesure depuis plus de 15 min | rien (trou dans la courbe) |

**Mouvement vu, GPS éteint** (recommandé, aucune permission nouvelle) : pendant les 2 s de chaque mesure de la veille,
l'accéléromètre dit si le téléphone est porté (écart type de la norme de l'accélération au-dessus d'un seuil de
l'ordre de 0,3 m/s², à régler sur un vrai téléphone) ; ou bien la pression a changé de plus de 1 hPa en 10 min (≈ 8 m
de dénivelé : voiture, télécabine, ascenseur ; la météo ne va jamais aussi vite). L'accéléromètre seul ne demande
aucune permission : Android ne la demande (« Activité physique ») que pour le podomètre et la reconnaissance
d'activité.

Écartés : le podomètre (`TYPE_STEP_COUNTER`) demande la permission « Activité physique » et doit rester inscrit pour
compter ; le baromètre seul (plus de 0,35 hPa en 10 min) prend une montée lente pour de la météo : 7 fausses alertes
pour 100 marches de 45 m de montée en 3 h, position coupée (simulation, cas D), et une chute très rapide (plus de
2 hPa/h) pour un mouvement.

### 4.4 Température

Un téléphone qui refroidit de 20 °C la nuit dans une tente décale sa mesure de l'ordre d'un dixième d'hectopascal
(supposé dans la simulation : 0,12 hPa), bien moins que le seuil. Ce que fait vraiment le capteur d'un téléphone se
vérifie sur un vrai téléphone (§ 11.3).

## 5. Historique

### 5.1 Un point

Un point au plus toutes les 5 min pendant une mesure continue, et un à chaque mesure de la veille (§ 7.3) : l'heure,
la pression au niveau de la mer du filtre météo, la pression lue, l'état (§ 4.3), et si la mesure vient de la veille.

### 5.2 Fichier

`noBackupFilesDir/barometer/history.bin`, entiers petit-boutistes :

| Champ | Octets |
|---|---|
| En-tête : `TMBH`, version (u16 = 1), taille d'un point (u16 = 16) | 8 |
| Point : minute depuis le 1970-01-01 UTC (u32) | 4 |
| Pression au niveau de la mer, en 0,1 Pa (i32 ; −1 = inconnue) | 4 |
| Pression lue, en 0,1 Pa (i32 ; −1 = inconnue) | 4 |
| État (u8 : 0 sans mesure, 1 repos, 2 marche, 3 aveugle), drapeaux (u8 ; bit 0 : mesure de la veille), réservé (u16) | 4 |

- **Taille** : 16 octets par point ; 72 h à un point toutes les 5 min = 864 points = **13,8 Ko** (moitié moins avec
  la veille à 10 min).
- **Écriture** : ajout en fin de fichier à chaque point. À la lecture, un dernier point incomplet (téléphone éteint
  pendant l'écriture) est ignoré. Quand le fichier dépasse le double de 72 h, il est réécrit avec les dernières 72 h
  dans un fichier temporaire, puis renommé (opération atomique).
- **Pourquoi pas Room** : pas de migration de la base ; ces données ne valent qu'un temps et ne vont ni dans la
  sauvegarde de ToolMap (P9.6, ADR-026) ni dans le transfert d'un téléphone à l'autre (`noBackupFilesDir`) ; 864 points
  se lisent en une milliseconde.
- **Durée** : 72 h gardées ; la courbe en montre 24, et 3 jours d'un appui (Q8).

### 5.3 État du filtre

`noBackupFilesDir/barometer/state.json` (≈ 300 octets), écrit de façon atomique après chaque mesure de la veille et à
chaque point : le filtre météo (pression au niveau de la mer, variance, heure, refus, heure de la dernière référence de
chaque source), le repos (altitude, depuis quand), la dernière mesure (heure, pression), l'épisode d'alerte (réarmé ou
non, heure de la dernière alerte). Android tue le processus de ToolMap entre deux mesures de la veille : chaque mesure
repart de ce fichier.

## 6. Tendance et alerte

### 6.1 Tendance sur 3 h

`T(t)` = médiane de la pression au niveau de la mer des points de [t − 15 min ; t], moins médiane de ceux de
[t − 3 h − 15 min ; t − 3 h]. Pas de tendance si l'une des deux fenêtres est vide, ou si les 3 h comptent plus de
30 min « aveugles ». La médiane écarte un point faux isolé.

### 6.2 Ce qui s'affiche

- La pression au niveau de la mer, arrondie à l'hectopascal (« 1 008 hPa ») : sa valeur absolue n'est juste qu'à 1 ou
  2 hPa près (l'altitude, elle, à 10 ou 20 m près) ; sa tendance, au repos, l'est à quelques dixièmes.
- La tendance, à une décimale : « −3,4 hPa en 3 h ».
- Les mots, pour un seuil s (3 par défaut) : **stable** (|T| < 1 hPa) ; **en baisse** ou **en hausse**
  (1 ≤ |T| < s) ; **baisse rapide** (T ≤ −s) ; **hausse rapide** (T ≥ s). Le « stable » est plus large que celui du
  Met Office (0,1 hPa) : un téléphone qui marche n'est pas juste à mieux que 0,5 à 1 hPa près.

### 6.3 Règle d'alerte

- **Proposée (Q5 A)** : T ≤ −s, et pas plus de 30 min « aveugles » dans les 3 h (règle R2 de la simulation).
- Variantes : **prudente** (Q5 B, R3) : en plus, T ≤ −(s + 1) quand les 3 h ne sont pas au repos aux deux tiers ;
  **à l'arrêt seulement** (Q5 C, R4, comme les montres) : les 3 h au repos à 90 %.
- **Une alerte par épisode** : elle est réarmée quand T remonte au-dessus de −s/2.
- La notification (§ 9.3) dit la baisse, sa durée et la pression, et rappelle que c'est une tendance.

### 6.4 Ce qu'en dit la simulation (100 tirages par ligne, filtre météo, seuil 3 hPa, règle proposée)

| Cas | Fausses alertes | Baisses vues | Délai après un baromètre parfait (médiane ; 90 %) |
|---|---|---|---|
| Bivouac, temps stable, une mesure toutes les 10 min | 0 | — | — |
| Bivouac, front de 1,5 hPa/h pendant 4 h, toutes les 10 min | 0 | 99 sur 99 | +5 min ; ≤ +10 |
| idem, toutes les 15 min | 0 | 99 sur 99 | +10 min ; ≤ +20 |
| idem, toutes les 30 min | 0 | 99 sur 99 | +20 min ; ≤ +30 |
| Randonnée enregistrée, temps stable, bonnes références | 0 | — | — |
| idem, références médiocres | 3 | — | — |
| Randonnée, front pendant la marche, bonnes références | 0 | 100 sur 100 | +35 min ; ≤ +56 |
| idem, références médiocres | 1 | 100 sur 100 | +35 min ; ≤ +65 |
| Règle prudente (R3), front pendant la marche, bonnes / médiocres références | 0 / 0 | 98 / 97 sur 100 | +75 / +70 min |
| Règle « à l'arrêt seulement » (R4), front pendant la marche | 0 | 0 sur 100 | — |
| Marche position coupée, 45 m de montée en 3 h, mouvement vu | 0 | — | — |
| idem, baromètre seul | 7 | — | — |
| Filtre de l'altitude tel quel, randonnée, temps stable, bonnes / médiocres références | 6 / 157 | — | — |

À 4 hPa, aucune fausse alerte dans ces cas, mais un front de 6 hPa en 4 h n'atteint le seuil qu'une fois sur 1,6 (le
baromètre parfait lui-même ne s'y déclenche que dans 63 tirages sur 100). Seuils de 2 et 2,5 hPa : section E de
`tools/baro-sim/results.md`.

**Limites de la simulation** : météo inventée (marée, lente dérive, fronts réguliers) ; erreurs du relief et du GPS
tirées au hasard avec des durées plausibles, non mesurées ; ni voiture, ni télécabine, ni vent qui fait varier la
pression dans une tente, ni capteur réel. Les chiffres comparent les variantes ; les vrais se mesurent dehors (§ 11.3).

## 7. Rythme des mesures et énergie

### 7.1 Ce qui coûte

| Poste | Valeur | D'où |
|---|---|---|
| Capteur de pression, une mesure par seconde | 3,2 µA (Bosch BMP390) → 0,08 mAh par jour | fiche du fabricant |
| GPS qui suit les satellites | 50 mA → 1 200 mAh par jour s'il reste allumé (≈ 27 % d'une batterie de 4 500 mAh) | valeur d'exemple d'Android (AOSP) |
| Système réveillé sans calcul | +50 mA (en veille profonde : 3 mA pour tout le téléphone) | valeurs d'exemple d'Android (AOSP) |
| Une mesure de la veille : ≈ 3 s réveillé (2 s de capteurs, le réveil et le retour au sommeil), plus le démarrage du processus s'il a été tué | ≈ 0,04 à 0,25 mAh | estimation tirée des lignes ci-dessus |
| La veille, toutes les 10 min (144 mesures par jour) | **≈ 6 à 36 mAh par jour : 0,1 à 0,8 % d'une batterie de 4 500 mAh** | estimation, à mesurer (§ 11.3) |

Ce qui coûte n'est donc pas le capteur (des milliers de fois moins que le GPS) mais **le réveil du téléphone**. Quand
le GPS tourne (carte ouverte avec la position, enregistrement, partage, « Aller vers », alertes), le téléphone est déjà
réveillé : le baromètre à une mesure par seconde y est **gratuit**. GPS éteint, chaque mesure réveille le téléphone
quelques secondes.

### 7.2 GPS allumé : mesure continue

- Le capteur tourne dès que des positions sont écoutées, comme aujourd'hui ; alerte de chute de pression allumée,
  aussi en mode d'altitude « GPS seulement » (la météo en a besoin, l'altitude affichée reste celle du GPS).
- Écran éteint, un enregistrement garde le processeur réveillé (`RecordingService`) : les mesures arrivent. Un point
  toutes les 5 min.

### 7.3 GPS éteint : la veille (Q1 A)

- `AlarmManager.setAndAllowWhileIdle(ELAPSED_REALTIME_WAKEUP, dans 10 min)` → `BarometerAlarmReceiver` (`goAsync()`,
  10 s au plus) : baromètre (≈ 25 mesures/s) et accéléromètre (≈ 50/s) allumés 2 s ; les 0,3 premières secondes
  ignorées ; médiane de la pression ; mouvement ou non (§ 4.3) ; filtre météo, point, tendance, alerte ; état écrit ;
  prochaine alarme.
- **Aucune permission** : l'alarme est inexacte (`setAndAllowWhileIdle`) ; l'alarme exacte demanderait « Alarmes et
  rappels », refusée par défaut depuis Android 14, sans rien gagner en sommeil.
- **Limites d'Android** : en sommeil (Doze), une alarme « permise en sommeil » au plus toutes les 9 min par application
  (7 par heure selon une autre page) : 10 min passe. Selon le « seau » d'usage de l'application : sans limite si elle
  sert en ce moment, 10 par heure (« working set »), 2 (« frequent »), 1 (« rare »), 1 par jour (« restricted ») : une
  application qu'on n'ouvre plus mesure moins souvent, ce qui est voulu. L'économiseur de batterie et les réglages
  propres aux fabricants peuvent espacer davantage : l'écran Baromètre le montre (trous dans la courbe).
- **Quand** (Q1 A) : alerte de chute de pression et « Mesurer aussi GPS éteint » allumées (§ 9.4), et ToolMap ouvert
  dans les dernières 48 h ou un service de ToolMap en marche (enregistrement, partage, opération, alertes) ; sinon la
  veille s'arrête d'elle-même. Remise en route au démarrage du téléphone et après une mise à jour (`BOOT_COMPLETED`,
  `MY_PACKAGE_REPLACED` ; `RECEIVE_BOOT_COMPLETED` est déjà déclaré). Annulée quand des positions sont écoutées (mesure
  continue), reprise quand elles cessent.
- Variantes (Q1) : **B** calé sur le GPS seulement (aucune veille) ; **C** veille sur demande (« Surveiller la pression
  cette nuit », 24 h) ; **D** service permanent (déconseillé, § 7.4).

### 7.4 Façons écartées

| Façon | Pourquoi non |
|---|---|
| Calé strictement sur le GPS (Q1 B) | aucun coût, mais au bivouac, sans enregistrement, aucune mesure de la nuit : c'est l'exemple même de la proposition |
| Capteur allumé en continu, mesures groupées par le capteur (`maxReportLatencyUs`) | un capteur ordinaire (« non-wake-up ») ne réveille pas le téléphone et écrase ses plus vieilles mesures quand sa file est pleine ; la version « wake-up » du baromètre est rare ; la taille de la file dépend du téléphone. Rien de sûr sans vrai téléphone (relevé prévu, § 11.3) |
| Service au premier plan permanent (Q1 D) | une ligne de plus dans la notification de ToolMap, et le capteur ne livre ses mesures que téléphone réveillé : il faudrait tenir le processeur réveillé toute la nuit (+50 mA d'après les valeurs d'exemple, soit ≈ 680 mAh pour la nuit de l'histoire, 17 h à 6 h 30, ≈ 15 % de la batterie ; aperçu 12) |
| WorkManager périodique | 15 min au mieux, et repoussé en sommeil jusqu'aux fenêtres de maintenance, espacées de plusieurs heures |
| Alarme exacte (`setExactAndAllowWhileIdle`) | même limite en sommeil, et permission « Alarmes et rappels » |

## 8. Écran éteint, hors ligne, sans baromètre

### 8.1 Écran éteint

Enregistrement, partage, « Aller vers » ou alertes en cours : mesure continue (§ 7.2). Sinon : la veille (§ 7.3).

### 8.2 Hors ligne

Tout marche sans réseau : capteur, filtre, historique et alerte sont dans le téléphone. Le relief vient des tuiles
Terrarium en cache ou téléchargées avec la zone. Sans elles, le filtre météo n'a que l'altitude GPS en marchant (cas
des « références médiocres » : 1 à 3 fausses alertes pour 100 randonnées) et, au repos, la référence « repos », qui
n'en a pas besoin.

### 8.3 Téléphone sans baromètre

- Détecté comme aujourd'hui (`PressureSource.available`, `getDefaultSensor(TYPE_PRESSURE) == null`).
- Ni ligne dans le panneau, ni écran, ni veille, ni alerte. Dans Réglages ▸ Alertes, la ligne « Alerte de chute de
  pression » est grisée : « Ce téléphone n'a pas de baromètre » (aperçu 11).
- Pas de pression venue d'Internet : ToolMap marche hors ligne et sans clé d'API.

## 9. Interface

Aperçus : `docs/previews/p41-barometre/index.html` et ses images `img/`.

### 9.1 Panneau Positionnement (Q3 A, aperçu 04)

Une ligne **« Pression · 1 010 hPa »** sous « Caler l'altitude… », sur tout téléphone qui a un baromètre : à gauche un
nuage, à droite un chevron ; dessous, la tendance : « Baisse rapide : −4,4 hPa en 3 h » en rouge avec sa flèche quand la
baisse atteint le seuil, sinon en gris (« Stable sur 3 h », « En baisse : −1,8 hPa en 3 h », « En hausse : +1,2 hPa en
3 h »…). Un appui ouvre l'écran « Baromètre ». Sans mesure encore : « Pas encore de mesure » ; moins de 3 h de
mesures : « Tendance après 3 h de mesures ». Variantes : la même ligne et une boîte sur la carte, sous celle du GPS
(Q3 B, aperçu 10) ; pas de ligne, une tuile « Baromètre » dans Menu ▸ Plus… (Q3 C, sans aperçu).

### 9.2 Écran « Baromètre » (Q4, Q8 ; aperçus 05 à 07)

- Barre du haut pétrole : « Baromètre », retour, aide.
- En grand, sous « Pression au niveau de la mer » : la pression (« 1 010 hPa ») et la tendance (« ↘ −4,4 hPa en 3 h ·
  baisse rapide », pastille rouge au-delà du seuil).
- La courbe des 24 h (« 3 jours » d'un appui, Q8) : heures en abscisse (repères toutes les 6 h), hectopascals en
  ordonnée (au moins 10 hPa d'écart pour ne pas grossir le bruit), les 3 dernières heures en bande claire, un trou là
  où rien n'a été mesuré, une cloche à l'heure de l'alerte ; un appui sur la courbe donne l'heure, la pression et la
  tendance de ce moment. Variante B (aperçu 06) : la courbe colorée selon la tendance, et une bande sous la courbe qui
  dit « marche », « repos » ou « pas de mesure » (et « en mouvement, sans position » quand c'est le cas) ; variante C
  (aperçu 07) : pas d'écran, une petite courbe des 24 h dans le panneau, sous la ligne « Pression ».
- Sous la courbe, des lignes à deux niveaux : « Dernière mesure » / « il y a 4 min · au repos » ; « Pression
  mesurée » / « 763,4 hPa à 2 300 m » ; « Seuil d'alerte » / « 3 hPa en 3 h » (ouvre Réglages ▸ Alertes) ; et la
  phrase : « Une tendance, pas une prévision : une baisse rapide annonce souvent une dégradation dans les heures qui
  suivent. »

### 9.3 Notification (Q6, aperçu 08)

- Titre : « Pression en baisse rapide » ; texte : « −3,2 hPa en 3 h (1 014 hPa). Le temps peut se dégrader : c'est une
  tendance, pas une prévision. » ; bouton « Voir la courbe » ; un appui ouvre l'écran Baromètre.
- Canal des alertes existant (`alerts`, `AndroidAlertNotifier`) : son et vibration selon Réglages ▸ Alertes
  (« Vibration », « Son ») ; « Ne pas déranger » du téléphone respecté (Q6). Rien de privé : visible sur l'écran
  verrouillé.

### 9.4 Réglages ▸ Alertes (Q1, Q2, Q7 ; aperçus 09 et 11)

Après « Écart toléré », avant « Vibration » :

| Ligne | Type | Défaut |
|---|---|---|
| Alerte de chute de pression · « Baromètre : prévient quand la pression baisse vite » | interrupteur | allumé (Q7) |
| Baisse qui déclenche l'alerte · « 3 hPa en 3 h » | curseur, de 2 à 6 hPa par pas de 0,5 | 3 hPa (Q2) |
| Mesurer aussi GPS éteint · « Toutes les 10 min : moins de 1 % de batterie par jour » | interrupteur | allumé (Q1 A) |

Les deux dernières lignes ne se montrent que si l'alerte est allumée. Nouveaux champs de `AlertSettings` (valeurs par
défaut, donc sans migration) : `pressureDropEnabled`, `pressureDropHpa`, `pressureWatchWithoutGps`.

Ce que règlent ces lignes : alerte allumée, la notification et la veille GPS éteint (si « Mesurer aussi GPS éteint »)
fonctionnent ; alerte éteinte, ni notification ni veille, mais la ligne « Pression » et l'écran restent, et la courbe se
remplit quand le GPS est allumé (c'est gratuit), sauf en mode d'altitude « GPS seulement », où le capteur reste éteint
comme aujourd'hui. L'interrupteur « Baromètre » du panneau ne règle que l'altitude affichée (ADR-053) : il n'arrête pas
la courbe.

### 9.5 Textes nouveaux

| Où | Texte |
|---|---|
| Panneau | « Pression · %s » ; « Stable sur 3 h » ; « En baisse : %s en 3 h » ; « En hausse : %s en 3 h » ; « Baisse rapide : %s en 3 h » ; « Hausse rapide : %s en 3 h » ; « Tendance après 3 h de mesures » ; « Pas encore de mesure » |
| Écran | « Baromètre » ; « Pression au niveau de la mer » ; « %1$s en 3 h · %2$s » (stable, en baisse, baisse rapide…) ; « Dernières 24 h » ; « Derniers 3 jours » ; « 24 h » ; « 3 jours » ; « Dernière mesure » ; « il y a %s · au repos / en marche / en mouvement, sans position » ; « Pression mesurée » ; « %1$s à %2$s » ; « Seuil d'alerte » ; « %s en 3 h » ; « Pas de mesure entre %1$s et %2$s : Android a mis ToolMap en pause » ; « Une tendance, pas une prévision : une baisse rapide annonce souvent une dégradation dans les heures qui suivent. » |
| Notification | « Pression en baisse rapide » ; « %1$s en 3 h (%2$s). Le temps peut se dégrader : c'est une tendance, pas une prévision. » ; « Voir la courbe » |
| Réglages | « Alerte de chute de pression » ; « Baromètre : prévient quand la pression baisse vite » ; « Baisse qui déclenche l'alerte » ; « %s en 3 h » ; « Mesurer aussi GPS éteint » ; « Toutes les 10 min : moins de 1 % de batterie par jour » ; « Ce téléphone n'a pas de baromètre » |

## 10. Architecture

- **`:core`, paquet `fr.toolmap.core.weather`** (JVM pur, testé sans Android) : `WeatherBarometer` (filtre météo,
  états, référence « repos », points ; horloge injectée), `MotionTest` (2 s d'accéléromètre → porté ou non),
  `PressureHistory` et `PressureHistoryCodec` (format du § 5.2), `PressureTendency` (§ 6.1, 6.2), `DropAlert`
  (épisodes, § 6.3). `ReferenceSource.REST` s'ajoute à `fr.toolmap.core.altitude`. Aucune formule nouvelle hors de
  `Atmosphere` : rien à porter dans le moteur natif (ADR-119).
- **`:data`, paquet `fr.toolmap.data.weather`** : `PressureHistoryStore` (fichier, compaction), `WeatherStateStore`
  (`state.json`), `WeatherService`, nourri par `AltitudeService` (mêmes mesures, mêmes positions, même relevé du
  relief) et par la veille.
- **`:app`** : `BarometerWatch` (alarmes), `BarometerAlarmReceiver`, remise en route au démarrage (récepteur existant
  ou nouveau), `BarometerScreen` et `PressureChart` (Compose, `Canvas`), ligne du panneau, lignes des réglages,
  notification par `AndroidAlertNotifier`.
- **Aucune erreur silencieuse** (ADR-116) : fichier illisible, capteur refusé, alarme refusée passent par
  `Problems.expected` (prévu) ou `Problems.report` (bogue), avec un lieu littéral (`weather.history.read`, …).

## 11. Vérification

### 11.1 Sur la machine de build (JVM)

- `PressureHistoryCodecTest` : aller-retour, dernier point incomplet, compaction, valeurs inconnues.
- `PressureTendencyTest` : médianes, fenêtres vides, limite des 30 min aveugles, mots.
- `DropAlertTest` : une alerte par épisode, réarmée à −s/2.
- `WeatherBarometerTest` : les cas de la simulation portés en Kotlin, tirages fixes : au bivouac, un front vu au plus
  15 min après un baromètre parfait et aucune fausse alerte par temps stable ; en randonnée avec de bonnes références,
  aucune fausse alerte à 3 hPa sur 100 tirages ; position coupée et mouvement vu, aucune fausse alerte.

### 11.2 Sur l'émulateur (CI et poste Windows)

- L'émulateur a un baromètre virtuel : `adb emu sensor set pressure <valeur>` (console de l'émulateur ; syntaxe vue
  dans un guide tiers, unité à confirmer sur l'émulateur de la CI, API 34).
- `tools/emulator/baro.sh` : installer, poser une pression, injecter un historique de 24 h par un outil d'essai
  (`BuildConfig.DEV_TOOLS`, commande `dumpsys`), vérifier la notification (`dumpsys notification`), capturer l'écran
  Baromètre, le panneau et les réglages, à comparer avec les aperçus validés.
- Veille : `dumpsys alarm` (prochaine alarme), `dumpsys deviceidle force-idle` (sommeil forcé),
  `am set-standby-bucket fr.toolmap rare` (seau d'usage), puis le nombre de points écrits.

### 11.3 Seulement sur un vrai téléphone

- **Le coût réel de la veille** : deux nuits (ou deux fois 8 h écran éteint, débranché), veille allumée puis éteinte ;
  `dumpsys batterystats --reset`, puis `dumpsys batterystats fr.toolmap` (réveils par alarme, consommation estimée) et
  le pourcentage de batterie.
- La cadence réelle en sommeil et selon le seau d'usage (`dumpsys alarm`), et ce que font les surcouches des
  fabricants (mise en veille des applications peu utilisées).
- Le capteur : `Sensor.getPower()`, `isWakeUpSensor()`, `getFifoMaxEventCount()`, résolution, bruit au repos sur 2 s,
  décalage quand le téléphone refroidit (une nuit dehors).
- Le seuil de l'accéléromètre : poche, sac, tente, table, voiture.
- La justesse de la tendance sur une vraie sortie, contre une station météo proche.
- La notification la nuit : son, vibration, « Ne pas déranger ».
