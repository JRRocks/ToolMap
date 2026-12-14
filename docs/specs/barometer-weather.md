# Baromètre météo : historique, courbe et alerte de chute de pression (P41.3)

> Conception du 2026-12-08 (session cloud `p41-barometre`, proposition N7, priorité 3 de l'utilisateur), **retenue
> par l'utilisateur le 2026-12-08, en attente du feu vert pour le code** : aperçus, questions et rapport dans
> `docs/previews/p41-barometre/`. Rien n'est codé. « (Q n) » renvoie à la question n de
> `docs/previews/p41-barometre/questions.md`, sous laquelle la réponse de l'utilisateur est écrite mot pour mot : A aux
> huit questions, et pour Q1 la variante B en option (§ 7.3, § 9.5). Les variantes écartées ne sont plus rappelées
> qu'en une ligne, « Écarté le 2026-12-08 ».
>
> Mots de l'utilisateur : « Ce sera ma P3, le rythm de prise de mesure devra se calé sur le rythm GPS pour la
> préservation de la batterie, sauf si peu energivor ».
>
> Mise à jour du 2026-12-08, après l'essai de la session maître : aperçus refaits à 411 × 914 dp sur les captures de
> l'application (0.4.293, `docs/previews/p41-captures/`), unités, formats, thème sombre, notification d'Android 16,
> bandeau, Q3 C (§ 2, § 6.2, § 9). Puis après son contre-essai : marge de la boîte B (écartée depuis), exemple
> d'unités (§ 2), notification dessinée comme Android 16 (§ 9.4). Puis, le même jour, les réponses de l'utilisateur :
> la variante choisie devient la conception retenue (§ 1, § 4.3, § 6, § 7.3, § 7.4, § 9, § 10, § 11).
>
> Chiffres : simulation `tools/baro-sim/sim.py` (100 tirages par cas ; tableaux complets dans
> `tools/baro-sim/results.md`). Énergie et sources : `docs/previews/p41-barometre/rapport.md` § 3 et § 5.

## 1. Ce que fait la fonction

- Elle garde la **pression ramenée au niveau de la mer** (celle des cartes météo), mesurée par le baromètre du
  téléphone et corrigée de l'altitude où il se trouve, un point toutes les 5 à 10 minutes, sur 72 h (Q8).
- Elle montre la **courbe des dernières 24 h** (des 3 derniers jours d'un appui) et la **tendance sur 3 h**
  (« stable », « en baisse », « baisse rapide »…).
- Elle **prévient** par une notification quand la pression baisse vite : 3 hPa en 3 h par défaut (Q2), seuil réglable
  de 2 à 6 hPa.
- Elle **mesure** en continu quand le GPS est allumé (c'est gratuit) et, GPS éteint, une fois toutes les 10 min (moins
  de 1 % de batterie par jour, Q1). Un réglage arrête ces mesures GPS éteint : le baromètre ne mesure plus que GPS
  allumé (l'option B de Q1, § 7.3).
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
- **Interface** : la ligne du baromètre de la boîte GPS ouverte (la pression **mesurée** au téléphone, deux décimales,
  et l'altitude : « 763,38 hPa ↑ 2300 m », en mmHg « 572,58 mmHg ↑ 2300 m » ; un appui ouvre le calage),
  l'interrupteur « Baromètre » et « Caler l'altitude… » du panneau Positionnement (ADR-053), « Altitude » dans
  Réglages ▸ Position.
- **La fenêtre de calage** (« Caler l'altitude… ») montre déjà **« Pression estimée au niveau de la mer : 1013,25 hPa »**
  (`altitude_dialog_sea_level`, `AltitudeDialog`) : c'est aujourd'hui le seul endroit où paraît la pression ramenée au
  niveau de la mer, sans historique ni tendance.
- **Unités et formats** : Réglages ▸ Unités, « Unité de pression » : hPa (défaut), mmHg ou inHg, en boutons segmentés
  (`PressureUnit`, capture `reglages-unites.jpg`) ; `PressureFormat.format` écrit toujours deux décimales, sans
  séparateur de milliers : « 1013,25 hPa », soit « 760,00 mmHg » ou « 29,92 inHg » ; au bivouac de l'histoire,
  « 763,38 hPa », « 572,58 mmHg » ou « 22,54 inHg ». Les altitudes n'en ont pas non plus (« 2247 m ») ; heures en
  HH:mm (« Sortie du 8 déc. 2026 à 16:13 »).
- **Alertes** : `AndroidAlertNotifier` publie sur le canal `alerts` (« Alertes de proximité et de suivi »), muet : le son
  (`RingtoneManager`, son de notification par défaut) et la vibration sont joués par ToolMap selon Réglages ▸ Alertes ;
  petite icône `android.R.drawable.ic_dialog_map`, catégorie « alarme ». ToolMap à l'écran, les alertes de suivi ont
  aussi leur bandeau sur la carte (`FollowHud`, `MapPill` : titre, texte, « Compris »).
- **Ce qui manque** : l'historique ; une mesure quand rien n'écoute les positions (le soir au bivouac, le capteur est
  éteint) ; la tendance ; l'alerte. Et le filtre de l'altitude, tel qu'il est, n'est pas fait pour la météo (§ 4.1).
- Le capteur réel et la qualité du calage n'ont encore jamais été vus sur un téléphone (P9.5 est 🔄 dans
  `docs/PLAN.md`).

## 3. La grandeur suivie

- `P0 = P / (1 − h / 44330,77)^5,255876` (atmosphère standard), où `P` est la pression lue et `h` l'altitude.
- Une erreur d'altitude devient une erreur sur `P0` : `dP0/dh = 5,255876 × P0 / (44330,77 − h)`, soit
  **0,12 hPa par mètre** au niveau de la mer et 0,127 hPa/m à 2300 m. **10 m d'erreur d'altitude font 1,2 à 1,3 hPa**,
  presque la moitié du seuil d'alerte. Toute la difficulté est là : séparer ce que change l'altitude de ce que change
  la météo.
- Ordres de grandeur : la marée barométrique fait varier la pression d'environ 0,5 hPa, deux fois par jour (maxima
  vers 10:00 et 22:00) ; le Met Office classe la tendance sur 3 h en « lente » (0,1 à 1,5 hPa), « en baisse » (1,6 à
  3,5), « rapide » (3,6 à 6,0) et « très rapide » (plus de 6,0) ; l'alarme d'orage des montres Suunto se déclenche à
  4 hPa en 3 h.

## 4. Estimation

### 4.1 Un second filtre, le « filtre météo »

Le filtre de l'altitude reçoit une altitude GPS toutes les 30 s, à ± 8 m au mieux. Les erreurs du GPS durent plusieurs
minutes (multitrajets, satellites visibles) et celles du relief suivent le terrain : la pression au niveau de la mer
qu'il estime en marchant bouge avec elles. Simulé sur une randonnée enregistrée (1200 m de montée, temps stable), sa
tendance sur 3 h se trompe de 0,76 hPa (moyenne quadratique) avec de bonnes références (relief ± 10 m, GPS ± 8 m) et
de 1,58 hPa avec des références médiocres (relief ± 20 m, GPS ± 15 m) : 157 fausses alertes à 3 hPa pour 100
randonnées.

D'où **un second filtre pour la météo**, de la même classe `BarometricAltimeter`, réglé plus lent :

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
| **Au repos** | GPS allumé : toutes les positions des 3 dernières minutes à moins de max(30 m, 2 × précision) de la dernière, et pas de saut de pression dans ces 3 minutes. GPS éteint : aucun mouvement vu depuis la mesure précédente | la référence « repos » |
| **En marche** | GPS allumé, et pas au repos | altitude GPS et relief |
| **Aveugle** | GPS éteint, et mouvement vu ; ou positions écoutées, mais aucune reçue depuis 3 min (comptées depuis la dernière position, ou depuis la reprise de l'écoute si elle est plus récente) | rien : la pression au niveau de la mer est gardée telle quelle, l'altitude suit la pression lue |
| **Sans mesure** | aucune mesure depuis plus de 15 min | rien (trou dans la courbe) |

**Mouvement vu, GPS éteint** (aucune permission nouvelle) : pendant les 2 s de chaque mesure de la veille,
l'accéléromètre dit si le téléphone est porté (écart type de la norme de l'accélération au-dessus d'un seuil de
l'ordre de 0,3 m/s², à régler sur un vrai téléphone ; `MotionTest`) ; ou bien la pression a changé de plus de 1 hPa en
10 min (≈ 8 m de dénivelé : voiture, télécabine, ascenseur ; la météo ne va jamais aussi vite) : plus de 1 hPa par
tranche de 10 min depuis la mesure d'avant, 1 hPa au moins. Trop peu de mesures de l'accéléromètre (moins de 20) ou pas
d'accéléromètre : pris comme un mouvement. L'accéléromètre seul ne demande aucune permission : Android ne la demande
(« Activité physique ») que pour le podomètre et la reconnaissance d'activité.

**Reprise de l'écoute** (corrigé le 2026-12-09 après l'essai de la session principale, rapport de conception § 19) :
ToolMap cesse d'écouter les positions quand un écran couvre la carte (Baromètre, Réglages), quand une autre
application passe devant et quand l'écran s'éteint ; il les écoute de nouveau au retour (`WeatherFeed.onStart`, avec
l'heure). Jusqu'à la première position, ou jusqu'à 3 min sans aucune : ni état, ni référence, ni point ; le filtre
suit la pression lue, sa pression au niveau de la mer gardée. À la première position, le repos continue, avec la
même altitude de repos, s'il durait avant la pause (ni mesure de la veille « porté » ou « saut », ni trou de plus de
30 min, § 4.2), si cette position est à moins de max(30 m, 2 × précision) de la dernière position du repos, et si la
pression n'a pas sauté depuis la dernière mesure d'avant la reprise (plus de 1 hPa par tranche de 10 min, 1 hPa au
moins, comme pour la veille) : le changement de pression de la pause va alors dans la météo. Les positions suivantes
gardent le repos tant qu'elles restent dans le rayon ; après 3 min, la règle habituelle reprend. Sinon : en marche.
Auparavant, la première lecture du capteur, avant toute position, donnait « aveugle » et un point « en mouvement,
sans position » dès 3 min hors de la carte (ou après une mesure de la veille), et le repos repartait de l'altitude du
moment, la baisse de la pause comprise.

**Premier point après la reprise** (corrigé le 2026-12-13 après l'essai de la session principale, rapport de
conception § 20) : le premier point attend que l'état soit connu : au repos (continué dès la première position, ou
établi par 3 min de positions), aveugle (3 min sans position), ou décidé par une position 3 min après la première (en
marche). Les lectures du capteur entre-temps nourrissent le filtre sans faire de point. Jusque-là, un téléphone
immobile serait noté « en marche », et un étalonnage venu d'ailleurs (pris à une autre altitude, sous une autre
pression) peut encore être renversé par les premières références : après 5 rejets de suite, le filtre repart de la
référence (`BarometricAltimeter`), un saut que la courbe prendrait pour de la météo. Auparavant, le premier point se
prenait à la première position : sur l'émulateur de l'essai, 1016,28 hPa (l'étalonnage d'avant, l'altitude du GPS
rejetée), puis 1004,76 hPa au point suivant (le filtre reparti du GPS 8 s après le premier point).

**Saut de pression, GPS allumé** (ajouté en écrivant le code, P41.3.2) : dans un ascenseur, les positions ne bougent
pas ; 30 m de montée font 3,4 hPa que le repos donnerait à la météo. Plus de 1 hPa d'écart entre la pression du moment
et l'une de celles des 3 dernières minutes (une toutes les 10 s) : pas de repos ; il reprend 3 min après, à la nouvelle
altitude.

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

Un point au plus toutes les 5 min pendant une mesure continue (à la reprise de l'écoute, le premier une fois l'état
connu, § 4.3), et un à chaque mesure de la veille (§ 7.3) : l'heure, la pression au niveau de la mer du filtre météo,
la pression lue, l'état (§ 4.3), et si la mesure vient de la veille.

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

`noBackupFilesDir/barometer/state.json` (≈ 300 octets), écrit de façon atomique après chaque mesure de la veille, à
chaque point et quand le capteur s'arrête (plus aucune position écoutée : la veille prend la suite d'où en était la
mesure continue, même si Android tue le processus entre les deux) : le filtre météo (pression au niveau de la mer,
variance, heure, refus, heure de la dernière référence de chaque source), le repos (altitude, depuis quand, dernière
position au repos : § 4.3, reprise de l'écoute), la dernière mesure (heure, pression), l'épisode d'alerte (réarmé ou
non, heure de la dernière alerte). Android tue le processus de ToolMap entre deux mesures de la veille : chaque mesure
repart de ce fichier.

### 5.4 État de la veille

`noBackupFilesDir/barometer/watch.json` (≈ 70 octets), remplacé en entier à chaque changement : quand ToolMap a été à
l'écran pour la dernière fois (heure de l'horloge du téléphone, pour les 48 h du § 7.3) et quand l'alarme en attente
doit sonner au plus tard (temps depuis le démarrage du téléphone, celui de l'alarme). Un fichier absent ou illisible est une veille
qui n'a jamais tourné : elle reprend à la prochaine ouverture de ToolMap, ou tant qu'un de ses services est en marche.

## 6. Tendance et alerte

### 6.1 Tendance sur 3 h

`T(t)` = médiane de la pression au niveau de la mer des points de ]t − 15 min ; t], moins médiane de ceux de
]t − 3 h − 15 min ; t − 3 h] (trois points en mesure continue, un ou deux avec la veille, comme dans la simulation).
Pas de tendance si l'une des deux fenêtres est vide, ou si les 3 h comptent plus de 30 min « aveugles » : un point
« aveugle » compte pour le temps écoulé depuis le point d'avant, 15 min au plus. La médiane écarte un point faux isolé.
Code : `PressureTendency` (P41.3.1).

### 6.2 Ce qui s'affiche : valeurs, unités, formats

- **Les mots**, pour un seuil s (3 hPa par défaut) : **stable** (|T| < 1 hPa) ; **en baisse** ou **en hausse**
  (1 ≤ |T| < s) ; **baisse rapide** (T ≤ −s) ; **hausse rapide** (T ≥ s). Le « stable » est plus large que celui du
  Met Office (0,1 hPa) : un téléphone qui marche n'est pas juste à mieux que 0,5 à 1 hPa près. Mots, seuil et calculs
  restent en hectopascals, quelle que soit l'unité affichée.
- **L'unité** est celle de Réglages ▸ Unités (« Unité de pression »), partout : ligne du panneau, écran « Baromètre »,
  notification, bandeau, étiquette du seuil.
- La pression au niveau de la mer est **arrondie** : sa valeur absolue n'est juste qu'à 1 ou 2 hPa près (l'altitude,
  elle, à 10 ou 20 m près) ; sa tendance, au repos, l'est à quelques dixièmes.
- **Pas de séparateur de milliers** (« 1010 hPa », « 2300 m »), comme `PressureFormat` et les altitudes d'aujourd'hui ;
  virgule décimale ; signe moins typographique (« −4,4 ») ; heures en **HH:mm** (« 04:25 », « 06:30 »).

| Valeur (histoire, à 06:30) | hPa | mmHg | inHg | Où |
|---|---|---|---|---|
| Pression au niveau de la mer (1010,41 hPa) | « 1010 hPa » (entier) | « 758 mmHg » (entier) | « 29,84 inHg » (deux décimales) | panneau, écran en grand, notification, bandeau |
| Tendance sur 3 h (−4,4 hPa) | « −4,4 hPa en 3 h » (signe, une décimale) | « −3,3 mmHg en 3 h » | « −0,13 inHg en 3 h » (deux décimales) | panneau, écran, notification, bandeau |
| Pression mesurée au téléphone (763,38 hPa à 2300 m) | « 763,38 hPa » (deux décimales : `PressureFormat.format`, comme aujourd'hui) | « 572,58 mmHg » | « 22,54 inHg » | boîte GPS (existante), écran (« Pression mesurée ») |
| Seuil (curseur de 2 à 6 hPa par pas de 0,5) | « 3 hPa en 3 h », « 3,5 hPa en 3 h » | « 2,3 mmHg en 3 h (3 hPa) » | « 0,09 inHg en 3 h (3 hPa) » | Réglages ▸ Alertes, ligne « Seuil d'alerte » de l'écran |
| Valeur au doigt sur la courbe (05:30) | « 05:30 · 1011,4 hPa » (une décimale) | « 05:30 · 758,6 mmHg » | « 05:30 · 29,87 inHg » | écran |
| Alerte (04:25 : 1013,68 hPa, −3,2 hPa en 3 h) | « −3,2 hPa en 3 h (1014 hPa) » | « −2,4 mmHg en 3 h (760 mmHg) » | « −0,09 inHg en 3 h (29,93 inHg) » | notification, bandeau |

Nouvelles fonctions de `PressureFormat` (`:core`) : `seaLevel` (entier en hPa et en mmHg, deux décimales en inHg),
`change` (signée, une décimale en hPa et en mmHg, deux en inHg), `threshold` (l'hectopascal entre parenthèses hors
hPa) ; `format` ne change pas.

### 6.3 Règle d'alerte

- **Retenue (Q5 A, le même seuil en marchant)** : T ≤ −s, et pas plus de 30 min « aveugles » dans les 3 h (règle R2
  de la simulation).
- Écarté le 2026-12-08 : la règle **prudente** (Q5 B, R3 : en plus, T ≤ −(s + 1) quand les 3 h ne sont pas au repos
  aux deux tiers) et la règle **à l'arrêt seulement** (Q5 C, R4, comme les montres : les 3 h au repos à 90 %) ; leurs
  chiffres restent au § 6.4.
- **Une alerte par épisode** : elle est réarmée quand T remonte au-dessus de −s/2.
- La notification et le bandeau (§ 9.4) disent la baisse, sa durée et la pression, et rappellent que c'est une tendance.

### 6.4 Ce qu'en dit la simulation (100 tirages par ligne, filtre météo, seuil 3 hPa, règle retenue)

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

**Le même calcul en Kotlin** (`WeatherSimulation` et `WeatherSimulationTest`, P41.3.2 : le code de l'application,
d'autres tirages, 100 par ligne) : bivouac, temps stable : 0 ; front, toutes les 10 min : 0 fausse alerte, 97 sur 98,
+5 min (90 % ≤ +15) ; toutes les 15 min : 98 sur 98, +5 (≤ +15) ; toutes les 30 min : 97 sur 98, +10 (≤ +25) ;
randonnée, temps stable : 0 (bonnes références) et 4 (médiocres) ; front pendant la marche : 0 et 2 fausses alertes,
100 sur 100, +40 et +35 min (≤ +65 et ≤ +75) ; marche position coupée, mouvement vu : 0 (45 m en 3 h, 600 m en 2 h).
L'alerte n'est jugée qu'à chaque mesure de la veille, toutes les 10 min, quand le script la jugeait toutes les 5 min :
d'où 90 % ≤ +15 au lieu de +10. Les baisses vues tard (35 à 50 min) ou manquées sont celles dont la vraie baisse
atteint à peine le seuil.

**Limites de la simulation** : météo inventée (marée, lente dérive, fronts réguliers) ; erreurs du relief et du GPS
tirées au hasard avec des durées plausibles, non mesurées ; ni voiture, ni télécabine, ni vent qui fait varier la
pression dans une tente, ni capteur réel. Les chiffres comparent les variantes ; les vrais se mesurent dehors (§ 11.3).

## 7. Rythme des mesures et énergie

### 7.1 Ce qui coûte

| Poste | Valeur | D'où |
|---|---|---|
| Capteur de pression, une mesure par seconde | 3,2 µA (Bosch BMP390) → 0,08 mAh par jour | fiche du fabricant |
| GPS qui suit les satellites | 50 mA → 1200 mAh par jour s'il reste allumé (≈ 27 % d'une batterie de 4500 mAh) | valeur d'exemple d'Android (AOSP) |
| Système réveillé sans calcul | +50 mA (en veille profonde : 3 mA pour tout le téléphone) | valeurs d'exemple d'Android (AOSP) |
| Une mesure de la veille : **une mesure de 2 s, téléphone réveillé environ 3 s** (les 2 s de capteurs, plus le réveil et le retour au sommeil), et le démarrage du processus s'il a été tué | ≈ 0,04 à 0,25 mAh | estimation tirée des lignes ci-dessus |
| La veille, toutes les 10 min (144 mesures par jour) | **≈ 6 à 36 mAh par jour : 0,1 à 0,8 % d'une batterie de 4500 mAh** | estimation, à mesurer (§ 11.3) |

Ce qui coûte n'est donc pas le capteur (des milliers de fois moins que le GPS) mais **le réveil du téléphone**. Quand
le GPS tourne (carte ouverte avec la position, enregistrement, partage, « Aller vers », alertes), le téléphone est déjà
réveillé : le baromètre à une mesure par seconde y est **gratuit**. GPS éteint, chaque mesure réveille le téléphone
quelques secondes.

### 7.2 GPS allumé : mesure continue

- Le capteur tourne dès que des positions sont écoutées, comme aujourd'hui ; alerte de chute de pression allumée,
  aussi en mode d'altitude « GPS seulement » (la météo en a besoin, l'altitude affichée reste celle du GPS, et le
  relief est relevé pour la météo comme dans les autres modes : à la première position précise, puis toutes les 5 min
  ou tous les 500 m).
- Le filtre météo reçoit tout ce que reçoit le filtre de l'altitude, tant que le capteur tourne : chaque mesure du
  capteur, chaque position avec l'altitude du GPS lui-même (au-dessus du niveau de la mer une fois le géoïde appliqué,
  jamais l'altitude barométrique), chaque réponse du relief.
- Écran éteint, un enregistrement garde le processeur réveillé (`RecordingService`) : les mesures arrivent. Un point
  toutes les 5 min.

### 7.3 GPS éteint : la veille (Q1 A, et B en option)

- `AlarmManager.setAndAllowWhileIdle(ELAPSED_REALTIME_WAKEUP, …)` → `BarometerAlarmReceiver` (`goAsync()`, 10 s au
  plus) : baromètre (≈ 25 mesures/s) et accéléromètre (≈ 50/s) allumés 2 s ; les 0,3 premières secondes ignorées ;
  médiane de la pression ; mouvement ou non (§ 4.3) ; filtre météo, point, tendance, alerte ; état écrit ; prochaine
  alarme.
- **Au plus tard 10 min après la mesure** (corrigé le 2026-12-09 après l'essai sur l'émulateur) : Android donne à cette
  alarme inexacte une fenêtre de 75 % du délai demandé (`AlarmManagerService.maxTriggerTime`) et, depuis Android 12, la
  fait partir à la fin de sa fenêtre quand rien d'autre ne réveille le téléphone : demandée à 10 min, elle partait
  toutes les 17 min 30 s en sommeil profond. Elle est donc demandée à 10 min / 1,75 = **5 min 43 s**, sa fenêtre
  finissant à 10 min : elle part entre 5 min 43 s et 10 min après la mesure, à 10 min en sommeil, plus tôt quand une
  autre raison réveille déjà le téléphone (sans coût de plus). Avant Android 12, une alarme part au début de sa
  fenêtre : elle est demandée à 10 min (`AndroidWatchAlarm.triggerFor`).
- **Aucune permission** : l'alarme est inexacte (`setAndAllowWhileIdle`) ; l'alarme exacte demanderait « Alarmes et
  rappels », refusée par défaut depuis Android 14, sans rien gagner en sommeil.
- **Limites d'Android** : en sommeil (Doze), une alarme « permise en sommeil » au plus toutes les 9 min par application
  (7 par heure selon une autre page) : 10 min passe. Selon le « seau » d'usage de l'application : sans limite si elle
  sert en ce moment, 10 par heure (« working set »), 2 (« frequent »), 1 (« rare »), 1 par jour (« restricted ») : une
  application qu'on n'ouvre plus mesure moins souvent, ce qui est voulu. L'économiseur de batterie et les réglages
  propres aux fabricants peuvent espacer davantage : l'écran Baromètre le montre (trous dans la courbe).
- **Quand** (Q1 A) : alerte de chute de pression et « Mesurer aussi GPS éteint » allumés (§ 9.5), et ToolMap ouvert
  dans les dernières 48 h ou un service de ToolMap en marche (enregistrement, partage, opération, alertes) ; sinon la
  veille s'arrête d'elle-même. Remise en route au démarrage du téléphone et après une mise à jour (`BOOT_COMPLETED`,
  `MY_PACKAGE_REPLACED` ; `RECEIVE_BOOT_COMPLETED` est déjà déclaré). Annulée quand des positions sont écoutées (mesure
  continue), reprise quand elles cessent.
- **L'option B** (réponse à Q1 : « Avec option B ») : c'est le réglage « Mesurer aussi GPS éteint » éteint (§ 9.5),
  **sans réglage de plus**. Le baromètre est alors calé sur le GPS seulement : l'alarme en attente est annulée, plus
  aucun réveil du téléphone, aucun coût. Il mesure encore quand des positions sont écoutées (§ 7.2), et l'alerte part
  aussi à ces moments-là (enregistrement, partage, carte qui suit la position). GPS éteint, rien n'est mesuré : la nuit
  au bivouac sans enregistrement, la courbe a un trou et rien ne prévient ; au matin, la tendance ne revient que 3 h
  après la remise en route du GPS (« Tendance après 3 h de mesures »). Rallumé, le réglage remet la veille en route
  aussitôt (première mesure dans les 10 min).
- Écarté le 2026-12-08 : **C** veille sur demande (« Surveiller la pression cette nuit », 24 h) ; **D** service
  permanent (§ 7.4).
- **Dans le détail** (P41.3.4) :
  - l'alarme suivante est posée avant la mesure : une mesure qui échoue (baromètre muet, 9 s dépassées) n'arrête pas
    la veille, et l'échec est consigné (`weather.watch.sensor`, `weather.watch.timeout`) ;
  - ouvrir ToolMap ne repousse pas l'alarme : une alarme qui doit sonner dans les 10 min est gardée (sinon des
    ouvertures rapprochées l'empêcheraient de sonner) ; au démarrage du téléphone, après une mise à jour et à chaque
    alarme, elle est reposée d'office (`watch.json`, § 5.4) ;
  - une alarme qui sonne pendant une mesure continue ne mesure rien et n'est pas reposée : le processus suit les
    réglages et la mesure continue tant qu'il vit, et la veille repart dès que le capteur s'arrête ;
  - les 48 h se comptent sur l'horloge du téléphone depuis le dernier passage de ToolMap à l'écran ; une horloge
    reculée compte comme une ouverture récente. « Un service en marche » : une ligne dans la notification de ToolMap
    (enregistrement, partage, opération, alertes) ;
  - pendant la mesure, un verrou de réveil partiel de 10 s au plus (`WAKE_LOCK`, déjà déclaré) ; la mesure et les
    fichiers tiennent en 9 s (Android en donne 10 à un récepteur).

### 7.4 Façons écartées

| Façon | Pourquoi non |
|---|---|
| Calé strictement sur le GPS, d'office (Q1 B) | aucun coût, mais au bivouac, sans enregistrement, aucune mesure de la nuit : c'est l'exemple même de la proposition. Gardé en option : « Mesurer aussi GPS éteint » éteint (§ 7.3) |
| Veille sur demande (Q1 C) | le coût de A pendant la surveillance seulement, mais il faut y penser chaque soir |
| Capteur allumé en continu, mesures groupées par le capteur (`maxReportLatencyUs`) | un capteur ordinaire (« non-wake-up ») ne réveille pas le téléphone et écrase ses plus vieilles mesures quand sa file est pleine ; la version « wake-up » du baromètre est rare ; la taille de la file dépend du téléphone. Rien de sûr sans vrai téléphone (relevé prévu, § 11.3) |
| Service au premier plan permanent (Q1 D) | une ligne de plus dans la notification de ToolMap, et le capteur ne livre ses mesures que téléphone réveillé : il faudrait tenir le processeur réveillé toute la nuit (+50 mA d'après les valeurs d'exemple, soit ≈ 680 mAh pour la nuit de l'histoire, de 17:00 à 06:30, ≈ 15 % de la batterie ; aperçu 14) |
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
- Ni ligne dans le panneau, ni boîte, ni écran, ni veille, ni alerte. Dans Réglages ▸ Alertes, la ligne « Alerte de
  chute de pression » reste, désactivée : le titre, le texte « Ce téléphone n'a pas de baromètre » et l'icône dans
  leurs couleurs normales, lisibles en clair et en sombre ; **seul l'interrupteur**, éteint, est grisé à 38 % (l'opacité
  d'un élément désactivé de Material 3) ; les deux lignes qui en dépendent ne se montrent pas. Variante C de l'aperçu 15
  (`docs/previews/p41-barometre/sombre.html`), choisie par l'utilisateur le 2026-12-14 ; elle remplace l'aperçu 13, où
  toute la ligne était à 38 % (explication à 2,3:1, sous AA).
- Pas de pression venue d'Internet : ToolMap marche hors ligne et sans clé d'API.

## 9. Interface

Aperçus : `docs/previews/p41-barometre/index.html` et ses images `img/` (numéros 01 à 14), bâtis sur les captures de
l'application 0.4.293 (`docs/previews/p41-captures/`, 1080 × 2400 px, soit 411 × 914 dp) : mêmes boîtes, mêmes lignes,
mêmes polices et couleurs ; écrans pleins avec barre d'état (24 dp) et barre de gestes (24 dp). L'histoire des images :
départ à 09:00 à 1200 m, bivouac à 2300 m à 16:30, enregistrement arrêté à 17:00, nuit sans GPS (la veille mesure),
alerte à 04:25 (−3,2 hPa en 3 h, 1014 hPa) ; à 06:30, la position allumée donne ± 4 m à 2300 m et le baromètre lit
763,38 hPa, soit 1010 hPa au niveau de la mer, −4,4 hPa en 3 h. Les aperçus marqués « Retenu » montrent la conception
retenue le 2026-12-08 ; ceux marqués « Écarté » (03, 04, 05, 07, 08, et 09 à droite) restent pour mémoire.

### 9.1 Où voir la pression (Q3 A ; aperçu 01)

- **Une ligne du panneau Positionnement (aperçu 01, clair et sombre).** Ligne de 56 dp (`MenuRow`, comme « Caler
  l'altitude… »), sous « Caler l'altitude… » et au-dessus de « Partage de position », sur tout téléphone qui a un
  baromètre : le panneau monte de 56 dp. À gauche un nuage (24 dp), à droite un chevron. Première ligne « Pression ·
  1010 hPa » ; dessous, la tendance : « Baisse rapide : −4,4 hPa en 3 h » dans la couleur d'erreur du thème quand la
  baisse atteint le seuil, sinon en gris (« Stable sur 3 h », « En baisse : −1,8 hPa en 3 h », « En hausse : +1,2 hPa
  en 3 h », « Hausse rapide : +3,4 hPa en 3 h ») ; « Pas encore de mesure » ; « Tendance après 3 h de mesures ». Un
  appui ouvre l'écran « Baromètre ». La boîte GPS, au-dessus, garde la pression **mesurée** (763,38 hPa).
- La carte ne change pas (aperçu 02) : aucune boîte de plus.
- Écarté le 2026-12-08 : **B**, une boîte « pression » sur la carte, sous la boîte GPS (aperçus 03 et 04 ; boîte GPS
  ouverte, deux pressions se suivaient) ; **C**, le baromètre dans le Menu au lieu du panneau, en tuile sur une 2e
  rangée (C1) ou en ligne en tête de « Plus » (C2) (aperçu 05). Leur description complète est sous Q3 dans
  `questions.md`.

### 9.2 Écran « Baromètre » (Q4 A, Q8 A ; aperçus 06 et 09)

- Écran plein, comme Réglages : barre d'état, barre du haut pétrole de 64 dp (retour, « Baromètre »), barre de gestes.
- Sous « Pression au niveau de la mer » (14 sp, gris) : la pression en grand (« 1010 » en 44 sp, l'unité en 22 sp,
  grise) ; dessous, une pastille de 32 dp (rayon 8 dp) : « ↘ −4,4 hPa en 3 h · baisse rapide » sur le fond d'erreur
  (`errorContainer`) au-delà du seuil, sinon sur le fond des tuiles (« → −0,4 hPa en 3 h · stable »).
- **« 24 h | 3 jours » (Q8 A)** : boutons segmentés de 40 dp de haut, sur toute la largeur moins 16 dp de chaque côté,
  comme « La carte suit » ; le bouton choisi sur `secondaryContainer` (aperçu 09 : « 3 jours » choisi).
- **La courbe** (336 × 196 dp) : hectopascals à droite (une ligne toutes les 2 hPa ; étiquettes toutes les 2 hPa sur
  24 h, toutes les 4 sur 3 jours ; au moins 10 hPa d'écart, pour ne pas grossir le bruit) ; heures en HH:mm dessous,
  toutes les 6 h (09:00, 15:00, 21:00, 03:00), et en gras à droite l'heure de la dernière mesure (06:30) ; sur 3 jours,
  une ligne à chaque minuit et le jour (« 6 déc. », « 7 déc. »…). Ligne de 2 dp en couleur primaire ; les 3 dernières
  heures en bande rose (rouge d'erreur très clair, étiquette « 3 h ») ; un trou là où rien n'a été mesuré ; à l'alerte,
  un point rouge et une cloche avec l'heure (« 04:25 ») ; un point à la dernière mesure. Un appui sur la courbe donne
  l'heure, la pression et la tendance de ce moment (bulle pétrole : « 05:30 · 1011,4 hPa », « −4,3 hPa en 3 h » ; elle
  est dessinée sur l'aperçu 07, dont seule cette bulle est retenue).
- Sous la courbe, trois lignes de 64 dp : « Dernière mesure » / « 06:30 · au repos » (ou « en marche », « en
  mouvement, sans position ») ; « Pression mesurée » / « 763,38 hPa à 2300 m » ; « Seuil d'alerte » / « 3 hPa en
  3 h », avec un chevron (ouvre Réglages ▸ Alertes) ; puis, après un trait, la note : « Une tendance, pas une
  prévision : une baisse rapide annonce souvent une dégradation dans les heures qui suivent. »
- Autre unité (aperçu 06, 3e téléphone, mmHg) : « 758 mmHg », « −3,3 mmHg en 3 h », la courbe en mmHg (756 à 764),
  « 572,58 mmHg à 2300 m », « 2,3 mmHg en 3 h (3 hPa) ».
- Écarté le 2026-12-08 : **Q4 B**, la courbe colorée selon la tendance et une bande d'état dessous (aperçu 07) ;
  **Q4 C**, pas d'écran, une petite courbe des 24 h dans le panneau (aperçu 08) ; **Q8 B**, 24 h seulement, sans les
  boutons (aperçu 09, à droite).
- **Précisé en écrivant le code (P41.3.5)**, sans aperçu ; rendus Robolectric `state-empty` et `state-later` dans le
  rapport de conception, § 16 :
  - avant la première mesure : « Pas encore de mesure » sous « Pression au niveau de la mer », ni boutons ni courbe ;
    restent la ligne « Seuil d'alerte » et la note ;
  - avant 3 h de mesures : la pastille dit « Tendance après 3 h de mesures », sans icône, sur le fond des tuiles ;
    la courbe est là ;
  - les pastilles hors alerte (stable, en baisse, en hausse, hausse rapide) : fond des tuiles, avec l'icône de la
    tendance (flèche plate, vers le bas, vers le haut) ;
  - une dernière mesure d'un autre jour que celui du téléphone dit son jour : « 9 déc. 06:30 · au repos » ; sur 3
    jours, la bulle aussi (« 8 déc. 21:10 · 1012,6 hPa ») ;
  - la tendance de la bulle est en rouge clair seulement quand elle atteint le seuil (baisse rapide), sinon de la
    couleur du texte de la bulle ; un second appui au même endroit retire la bulle ; un doigt glissé la déplace ;
  - la cloche marque la dernière alerte seulement, quand elle tombe dans la période montrée ;
  - « Seuil d'alerte » montre le seuil même quand l'alerte est éteinte ;
  - « Pression mesurée » ne se montre que si la pression lue et l'altitude de la dernière mesure sont connues ;
  - TalkBack lit le chiffre et sa pastille d'un seul tenant, puis la courbe : « Courbe des dernières 24 h : 1016 hPa
    au début, 1010 hPa à la fin, au plus bas 1010 hPa, au plus haut 1016 hPa. Alerte à 04:25. » (« Courbe des 3
    derniers jours » sur 3 jours) ;
  - un trou dans la courbe à plus de 15 min entre deux points (la veille mesure toutes les 10 min au plus) ;
  - « 24 h | 3 jours » revient à « 24 h » à chaque ouverture de l'écran, au retour des Réglages aussi (les écrans de
    ToolMap ne gardent pas leur état quand on en ouvre un autre) ; il garde son choix quand le téléphone tourne.

### 9.3 Couleurs des deux thèmes

Celles de `Theme.kt` ; le thème sombre suit le réglage de l'application (aperçus 01 et 06).

| Élément | Clair | Sombre |
|---|---|---|
| Fond de l'écran et du panneau | #FFFFFF | #11222A |
| Barre du haut, barre de navigation | #163A4A | #133442 |
| Texte | #122027 | #DDE7EA |
| Texte secondaire, étiquettes des axes | #506169 | #A9BAC1 |
| Courbe | #163A4A | #7FD6D1 |
| Tendance en alerte, point et cloche de l'alerte | #B3261E | #F2B8B5 |
| Pastille d'alerte : fond / texte | #F9DEDC / #410E0B | #8C1D18 / #F9DEDC |
| Pastille hors alerte : fond / texte | #E2ECEE / #122027 | #213742 / #DDE7EA |
| Bande des 3 dernières heures / son étiquette | #B3261E à 7,5 % / #8C1D18 | #F2B8B5 à 11 % / #F2B8B5 |
| Quadrillage / axe | #E3EAED / #B9C5CA | #22363F / #3B525C |
| Bouton choisi, bandeau : fond / texte | #D3EEEC / #0B5B57 | #0E4F4B / #BFEFEB |
| Bulle de la valeur au doigt : fond / texte / tendance | #163A4A / #FFFFFF / #FFB4AB | #DDE7EA / #0C1A20 / #B3261E |

### 9.4 L'alerte : notification et bandeau (Q6 A ; aperçus 10 et 11)

- **Notification** : titre « Pression en baisse rapide » ; texte « −3,2 hPa en 3 h (1014 hPa). Le temps peut se
  dégrader : c'est une tendance, pas une prévision. » ; action « Voir la courbe » ; un appui ouvre l'écran
  « Baromètre ». Une par épisode de baisse (§ 6.3), qui remplace la précédente (même étiquette `fr.toolmap.pressure`
  et même numéro, 5302 : sous son étiquette, aucune notification d'une autre fonction ne la remplace, ni elle une
  autre).
- **Ce que montre Android 16** (aperçu 10, **dessin approché** : ni l'écran verrouillé ni le volet n'ont de capture,
  la disposition exacte reste à vérifier sur un téléphone) : sur la notification, l'**icône de l'application** (le
  logo de ToolMap), quelle que soit la petite icône, qui ne paraît que dans la barre d'état ; elle sera
  `ic_stat_toolmap` (celle de la notification d'arrière-plan) plutôt que `android.R.drawable.ic_dialog_map`. En tête,
  « ToolMap • maintenant » ; les actions sont des mots à la couleur de ToolMap, sans fond (« Voir la courbe », comme
  « Arrêter l'enregistrement » aujourd'hui). La nuit, sans enregistrement ni partage, aucun service ne tourne : l'alerte
  est seule sur l'écran verrouillé. Pendant un enregistrement, Android la range avec « ToolMap est actif en
  arrière-plan », sous « ToolMap • maintenant » et le nombre de notifications du groupe (« 2 ⌄ »). Rien de privé :
  elle peut se lire écran verrouillé.
- **Canal** : un canal à elle, « Chute de pression » (`pressure`), importance haute et muet comme `alerts`, qu'on peut
  régler à part dans Android (le nom « Alertes de proximité et de suivi » ne lui irait pas). Sans la catégorie
  « alarme » des alertes d'aujourd'hui : « Ne pas déranger » laisse passer les alarmes par défaut, et ce n'en est pas
  une.
- **Son et vibration** (Q6 A : comme les autres alertes, la nuit aussi) : joués par ToolMap selon Réglages ▸ Alertes
  (« Vibration », « Son »), avec un motif de vibration à elle (`0, 500, 250, 500`), et « Ne pas déranger » respecté.
  Le canal étant muet, Android ne coupe pas de lui-même ce son : ToolMap lit le mode du téléphone
  (`NotificationManager.currentInterruptionFilter`) et ne joue ni son ni vibration hors de `INTERRUPTION_FILTER_ALL`.
  Écarté le 2026-12-08 : Q6 B (rien entre 22:00 et 07:00) et Q6 C (toujours silencieuse).
- **Bandeau** (aperçu 11) : oui, quand ToolMap est à l'écran au moment de l'alerte, le même que celui des alertes de
  suivi (`MapPill`) : fond `secondaryContainer` (#D3EEEC, sombre #0E4F4B), titre « Pression en baisse rapide », texte
  « −3,2 hPa en 3 h (1014 hPa) », bouton « Compris », 8 dp sous la dernière boîte de la carte. « Compris » le ferme et
  retire la notification ; un appui sur le texte ouvre l'écran « Baromètre ». La notification part quand même (l'écran
  peut s'éteindre). Pas de fond rouge : il reste celui de l'écart de trace.
- **Précisé en écrivant le code (P41.3.6)**, sans effet sur ce que montrent les aperçus 10 et 11 :
  - la pression de la notification et du bandeau est celle du point qui a donné l'alerte, au niveau de la mer (la
    médiane des 15 dernières minutes s'il n'en a pas) ; le texte suit l'unité de Réglages ▸ Unités au moment de
    l'alerte (« −2,4 mmHg en 3 h (760 mmHg) ») ;
  - la notification montre tout son texte (style « texte long ») ; « Voir la courbe » la retire aussi, comme un appui
    sur elle ; Retour depuis l'écran « Baromètre » ramène à l'écran d'où il a été ouvert, la carte quand ToolMap était
    fermé ;
  - ni son ni vibration quand Android ne montre pas la notification : notifications de ToolMap refusées, ou canal
    « Chute de pression » coupé dans les réglages d'Android (« qu'on peut régler à part » : le couper fait taire
    l'alerte) ;
  - « à l'écran » : ToolMap visible, quel que soit son écran (le bandeau attend sur la carte). Le bandeau reste jusqu'à
    « Compris », même après un appui sur son texte ou sur la notification, et quand ToolMap quitte l'écran puis revient ;
    une nouvelle alerte prend sa place ; il se perd si Android arrête ToolMap (la notification reste) ;
  - sur la carte, il passe avant les bandeaux de cible et de suivi et se cache pendant un cadrage (impression, zone,
    croquis), comme eux.

### 9.5 Réglages ▸ Alertes (Q1, Q2, Q7 ; aperçus 12 et 13)

Après « Écart toléré », avant « Vibration », trois lignes faites comme celles qui y sont (mêmes hauteurs : interrupteur
et deux lignes de texte, curseur de 102 dp) :

| Ligne | Type | Défaut |
|---|---|---|
| Alerte de chute de pression · « Baromètre : prévient quand la pression baisse vite » ; icône nuage | interrupteur | allumé (Q7 A) |
| Baisse qui déclenche l'alerte · « 3 hPa en 3 h » ; icône de tendance en baisse | curseur de 2 à 6 hPa par pas de 0,5 (9 positions), toujours en hPa ; l'étiquette suit l'unité (« 2,3 mmHg en 3 h (3 hPa) », § 6.2) | 3 hPa (Q2 A) |
| Mesurer aussi GPS éteint · « Une mesure de 2 s toutes les 10 min : moins de 1 % de batterie par jour » ; icône horloge | interrupteur | allumé (Q1 A) ; éteint : l'option B de Q1 |

- Les deux dernières lignes ne se montrent que si l'alerte est allumée, comme « Rayon par défaut » sous « Alerte de
  proximité ». Téléphone sans baromètre : § 8.3, aperçu 13.
- **« Mesurer aussi GPS éteint » éteint, c'est l'option B de Q1** (aperçu 12, 3e téléphone) : la veille s'arrête et
  le baromètre ne mesure plus que GPS allumé (§ 7.3). Le texte de la ligne ne change pas : il dit ce que fait le
  réglage, comme celui des autres interrupteurs. Aucun autre réglage n'est ajouté.
- Nouveaux champs de `AlertSettings` (valeurs par défaut, donc sans migration) : `pressureDropEnabled`,
  `pressureDropHpa`, `pressureWatchWithoutGps`.
- Ce que règlent ces lignes : alerte allumée, la notification et la veille GPS éteint (si « Mesurer aussi GPS éteint »)
  fonctionnent ; alerte éteinte, ni notification ni veille, mais la ligne « Pression » et l'écran restent, et la courbe
  se remplit quand le GPS est allumé (c'est gratuit), sauf en mode d'altitude « GPS seulement », où le capteur reste
  éteint comme aujourd'hui. L'interrupteur « Baromètre » du panneau ne règle que l'altitude affichée (ADR-053) : il
  n'arrête pas la courbe.
- **Pas de baromètre météo sans ces lignes** (règle de la session principale, 2026-12-09 : rien ne tourne sur le
  téléphone que l'utilisateur ne puisse arrêter) : tant qu'elles ne sont pas à l'écran (avant P41.3.5), tout le
  baromètre météo reste éteint, quels que soient les réglages : pas de veille (une alarme posée par une version
  précédente est annulée), pas de capteur pour la météo seule, aucun fichier (`WeatherRollout.SETTINGS_ON_SCREEN`,
  `:app`). P41.3.5 l'a allumé (`true`, 2026-12-09) en même temps qu'elle a mis les lignes à l'écran.
- Le curseur « Baisse qui déclenche l'alerte » n'a pas de graduations (aperçu 12), contrairement à « Rayon par
  défaut » et « Écart toléré ».
- **Ouvert depuis l'écran « Baromètre »** (ligne « Seuil d'alerte ») : Réglages s'ouvre sur l'onglet « Alertes », et
  la flèche de retour (ou le retour d'Android) ramène au Baromètre, pas à la liste des réglages.

### 9.6 Textes nouveaux

« Pas de mesure entre %1$s et %2$s : Android a mis ToolMap en pause » n'est pas encore dans l'application : aucun
aperçu ne la place (sous la courbe ? dans la bulle d'un trou ?). La courbe montre le trou ; le texte attend un aperçu
(rapport de conception, § 16).

| Où | Texte |
|---|---|
| Panneau | « Pression · %s » ; « Stable sur 3 h » ; « En baisse : %s en 3 h » ; « En hausse : %s en 3 h » ; « Baisse rapide : %s en 3 h » ; « Hausse rapide : %s en 3 h » ; « Tendance après 3 h de mesures » ; « Pas encore de mesure » |
| Écran | « Baromètre » ; « Pression au niveau de la mer » ; « %1$s en 3 h · %2$s » (stable, en baisse, baisse rapide…) ; « 24 h » ; « 3 jours » ; « Dernière mesure » ; « %s · au repos » ; « %s · en marche » ; « %s · en mouvement, sans position » ; « Pression mesurée » ; « %1$s à %2$s » ; « Seuil d'alerte » ; « %s en 3 h » ; « %1$s · %2$s » (bulle : heure, pression) ; « Pas de mesure entre %1$s et %2$s : Android a mis ToolMap en pause » ; « Une tendance, pas une prévision : une baisse rapide annonce souvent une dégradation dans les heures qui suivent. » |
| Notification et bandeau | « Pression en baisse rapide » ; « %1$s en 3 h (%2$s). Le temps peut se dégrader : c'est une tendance, pas une prévision. » ; « %1$s en 3 h (%2$s) » (bandeau) ; « Voir la courbe » ; « Compris » (existant) ; canal « Chute de pression » |
| Réglages | « Alerte de chute de pression » ; « Baromètre : prévient quand la pression baisse vite » ; « Baisse qui déclenche l'alerte » ; « %s en 3 h » ; « %1$s en 3 h (%2$s) » (hors hPa) ; « Mesurer aussi GPS éteint » ; « Une mesure de 2 s toutes les 10 min : moins de 1 % de batterie par jour » ; « Ce téléphone n'a pas de baromètre » |

## 10. Architecture

- **`:core`, paquet `fr.toolmap.core.weather`** (JVM pur, testé sans Android) : `WeatherBarometer` (filtre météo,
  états, référence « repos », points ; les heures données par l'appelant), `MotionTest` (2 s d'accéléromètre → porté
  ou non), `PressureHistory` et `PressureHistoryCodec` (format du § 5.2), `PressureTendency` (§ 6.1, 6.2), `DropAlert`
  (épisodes, § 6.3), `WeatherSnapshot` et `WeatherSnapshotCodec` (`state.json`, § 5.3), `WeatherMonitor` (le filtre,
  l'historique, la tendance et l'alerte ensemble : ce que `WeatherService` appelle), `WatchState` et `WatchStateCodec`
  (`watch.json`, § 5.4). `BarometricAltimeter` gagne
  `state()`, `restore()` (`BaroState`) et `pressureHpa()`. `ReferenceSource.REST` s'ajoute à `fr.toolmap.core.altitude`, `AlertEvent.PressureDrop` (baisse,
  pression) à `fr.toolmap.core.alert`, `seaLevel`, `change` et `threshold` à `PressureFormat` (§ 6.2). Aucune formule
  nouvelle hors de `Atmosphere` : rien à porter dans le moteur natif (ADR-119).
- **`:data`, paquet `fr.toolmap.data.weather`** : `PressureHistoryStore` (fichier, compaction), `WeatherStateStore`
  (`state.json`), `WeatherService`, nourri par `AltitudeService` (mêmes mesures, mêmes positions, même relevé du
  relief, par l'interface `WeatherFeed` : `onStart` avec l'heure de la reprise de l'écoute, `onPressure`, `onFix`,
  `onTerrain`, `onStop`) et par la veille (`onWatchMeasure`, qui rend la main une fois le point et l'état écrits). Les
  appelants ne font que déposer leurs événements dans une file ; une seule coroutine les traite dans l'ordre, lit les
  fichiers au premier et les écrit. `measuring` dit si le capteur tourne (la veille n'a alors rien à faire), `status`
  donne l'historique à l'écran. `BarometerWatch`, la veille (§ 7.3) : quand elle est voulue, son alarme et sa mesure,
  derrière les interfaces `WatchAlarm` et `WatchSensors` (testée sans Android) ; `WatchStateStore` (`watch.json`).
- **`:app`** : `AndroidWatchAlarm` (`setAndAllowWhileIdle`), `AndroidWatchSensors` (2 s de baromètre et
  d'accéléromètre), `BarometerAlarmReceiver`, `BarometerBootReceiver` (récepteur nouveau : démarrage du téléphone et
  mise à jour), `WeatherModule` ; `ToolMapApp` lance la veille dans le processus principal, `MainActivity` lui dit
  quand ToolMap vient à l'écran ; `WeatherRollout` (tout le baromètre météo éteint tant que ses réglages ne sont pas
  à l'écran, § 9.5). `BarometerScreen` et `PressureChart` (Compose, `Canvas`), ligne du panneau
  Positionnement (Q3 A), lignes des réglages ; notification par `AndroidAlertNotifier`
  (canal `pressure`, `ic_stat_toolmap`, son et vibration seulement hors « Ne pas déranger », § 9.4) ; bandeau sur
  `MapPill`, à côté de `FollowHud`.
- **Aucune erreur silencieuse** (ADR-116) : fichier illisible, capteur refusé, alarme refusée passent par
  `Problems.expected` (prévu) ou `Problems.report` (bogue), avec un lieu littéral (`weather.history.read`, …).

## 11. Vérification

### 11.1 Sur la machine de build (JVM)

- `PressureHistoryCodecTest` : aller-retour, dernier point incomplet, compaction, valeurs inconnues.
- `PressureTendencyTest` : médianes, fenêtres vides, limite des 30 min aveugles, mots.
- `DropAlertTest` : une alerte par épisode, réarmée à −s/2.
- `WeatherSimulationTest` : les cas de la simulation portés en Kotlin (`WeatherSimulation`), tirages fixes : au
  bivouac, un front vu au plus 15 min après un baromètre parfait (90 % des tirages, médiane +5 min, comme la colonne
  « 90 % » de la simulation) et aucune fausse alerte par temps stable ; en randonnée avec de bonnes références, aucune
  fausse alerte à 3 hPa sur 100 tirages ; position coupée et mouvement vu, aucune fausse alerte (§ 6.4).
- `WeatherBarometerTest`, `WeatherMonitorTest`, `MotionTestTest`, `WeatherSnapshotCodecTest`, `BaroStateTest` : états,
  repos, ascenseur, saut de pression, trou de plus de 30 min, cadence des points, état relu après la mort du processus
  (même suite de points), une alerte par épisode, accéléromètre.
- `PressureHistoryStoreTest`, `WeatherStateStoreTest`, `WeatherServiceTest`, `AltitudeServiceTest` (`:data`) : fichiers,
  compaction, nuit coupée par la mort du processus à chaque heure (même historique, octet pour octet), mêmes entrées
  que l'altitude, capteur en mode « GPS seulement » pour la météo.
- `BarometerWatchTest` (`:data`), `WatchStateCodecTest` : veille armée à l'ouverture, une mesure par alarme ; annulée
  pendant une mesure continue et reposée après ; arrêtée après 48 h sans ToolMap à l'écran, sauf service en marche ;
  option B ; alerte éteinte, téléphone sans baromètre ; alarme non repoussée par une ouverture, reposée après un
  redémarrage ; mesure manquée sans point. `AndroidWatchAlarmTest` (Robolectric, Android 8 et 15) : une alarme
  inexacte permise en sommeil, sur le temps depuis le démarrage, remplacée puis annulée, vers `BarometerAlarmReceiver`.

### 11.2 Sur l'émulateur (CI et poste Windows)

- L'émulateur a un baromètre virtuel : `adb emu sensor set pressure <valeur>` (console de l'émulateur ; syntaxe vue
  dans un guide tiers, unité à confirmer sur l'émulateur de la CI, API 34). **Confirmé le 2026-12-09** (CI, API 34,
  `baro.sh`) : après `adb emu sensor set pressure 763.38`, ToolMap lit 763,38 : l'unité est l'hectopascal.
- `tools/emulator/baro.sh` : installer, poser une pression, injecter un historique de 24 h par un outil d'essai
  (`BuildConfig.DEV_TOOLS`, commande `dumpsys`), vérifier la notification (`dumpsys notification` : canal `pressure`,
  texte, bouton ; avec un enregistrement en cours, rangée avec « ToolMap est actif en arrière-plan »), le bandeau,
  capturer l'écran Baromètre, le panneau et les réglages, en thème clair et sombre, en hPa et en mmHg, à comparer
  avec les aperçus retenus (mêmes valeurs que l'histoire, § 9).
- Veille : `dumpsys battery unplug` d'abord (l'émulateur est « branché » : Android lève alors les limites des seaux
  d'usage, « App Standby Parole », et ne met pas le téléphone en sommeil ; `dumpsys battery reset` à la fin), puis
  `dumpsys alarm` (prochaine alarme : demandée 5 min 43 s après la mesure, fenêtre jusqu'à 10 min, Android 12 et
  plus), `dumpsys deviceidle force-idle` (sommeil forcé : un réveil toutes les 10 min au plus),
  `am set-standby-bucket fr.toolmap rare` (seau d'usage : un réveil par heure), puis le nombre de points écrits. Option B : « Mesurer aussi
  GPS éteint » éteint, plus d'alarme dans `dumpsys alarm` ni de point GPS éteint ; rallumé, l'alarme revient.

**Précisé en écrivant le code (P41.3.7, 2026-12-09)** :

- **L'outil d'essai** (APK de debug seulement, `BuildConfig.DEV_TOOLS` ; `WeatherTestTool`) répond à
  `adb shell dumpsys activity fr.toolmap/.MainActivity weather <commande>`, sur une ligne
  (« weather <commande> … »), en moins de 4 s :

  | Commande | Effet |
  |---|---|
  | `story` | l'histoire des aperçus remplace l'historique, sa fin à l'heure de l'appel : 72 h, 562 points, l'alerte de 04:25 donnée 2 h 05 avant la fin (pas de seconde alerte tant que la pression n'est pas remontée) |
  | `drop [hPa]`, `rise [hPa]` | les 3 dernières heures refaites pour que la tendance vaille exactement −x ou +x hPa (par défaut : le seuil + 1 hPa, et 1 hPa), puis un point maintenant, qui passe par l'alerte comme une vraie mesure (notification, bandeau, une par épisode) |
  | `clear` | historique vide, alerte réarmée, sans cloche |
  | `status` | points, première et dernière heure, état du dernier point (`state=rest`, `walk`, `blind`), pression au niveau de la mer (`level=` : la médiane des points des 15 dernières minutes, le « maintenant » de la tendance, pas le dernier point), tendance, alerte armée, cloche, notification dans le volet, bandeau, réglages (alerte, seuil, veille, unité) |
  | `unit hpa\|mmhg\|inhg`, `alert on\|off`, `watch on\|off` | l'unité, « Alerte de chute de pression », « Mesurer aussi GPS éteint » |
  | `sensor` | une lecture du baromètre de l'appareil (« none » sans capteur) |

- **L'histoire** vient de `app/src/debug/assets/weather/story.json`, écrit par `tools/baro-sim/story_asset.py` à partir
  des séries de `docs/previews/p41-barometre/index.html` (rien n'est recopié à la main). Le dernier point porte la
  pression mesurée de l'aperçu 06, 763,38 hPa à 2300 m, soit 1010,07 hPa au niveau de la mer (le dernier point de la
  série de l'aperçu, 1010,41 hPa, donnerait 2303 m).
- **`tools/emulator/baro.sh [dossier]`**, lancé par `smoke.sh` pour l'APK de debug (CI) et à la main sur le poste
  (émulateur, ou téléphone sans code de verrouillage) : ToolMap en français (`cmd locale set-app-locales … fr-FR` :
  l'émulateur de la CI est en anglais, « 46.50000 »), `adb emu sensor set pressure 763.38` et sa lecture par ToolMap
  (l'unité du baromètre virtuel, à confirmer, se lit dans le journal du job), la veille arrêtée pendant les captures,
  l'histoire ; puis les captures dans `<dossier>/barometer/`, nommées d'après l'aperçu retenu à comparer
  (`06-barometre-24h.png`, `07-barometre-bulle.png`, `09-barometre-3-jours.png`, `01-positionnement.png`,
  `11-bandeau.png`, `10-volet.png`, `10-voir-la-courbe.png`, `10-verrouille.png`, `12-reglages-alertes.png` ; de
  nuit `…-nuit.png`, en mmHg `…-mmhg.png`), les textes de chaque écran dans le journal. L'alerte : une remontée la
  réarme, une baisse donne la notification et le bandeau, la même baisse n'en donne pas d'autre, « Compris » retire
  les deux, « Voir la courbe » ouvre l'écran « Baromètre » ; « Ne pas déranger » (le vibreur relevé) ; l'écran
  verrouillé ; l'alarme de la veille suit « Mesurer aussi GPS éteint » et l'alerte (option B).
- **Bloquant** : un plantage (Java ou natif), un ANR, l'écran de rapport de plantage, ToolMap qui quitte l'écran,
  l'histoire non posée, l'écran « Baromètre » absent, une alerte qui ne se comporte pas (pas de notification ni de
  bandeau après une baisse, deux dans un épisode, pas retirés par « Compris »). **Signalé seulement**
  (avertissement) : les valeurs lues à l'écran, l'alarme de la veille, les appuis dans le volet et sur l'écran
  verrouillé, qui dépendent de la version d'Android ; la personne qui compare les captures les juge.
- L'historique de l'appareil est remplacé, puis laissé vide ; l'unité, l'alerte, la veille, le thème et la langue
  sont remis par défaut. La cadence de la veille en sommeil (`deviceidle`, seaux d'usage, ci-dessus) reste à la main.
- Écran court (l'émulateur de la CI : 320 × 640 dp, 160 dpi ; les aperçus : 411 × 914 dp) : l'écran « Baromètre » et
  Réglages ▸ Alertes défilent ; `baro.sh` prend alors aussi leur bas (`06-barometre-24h-bas.png`,
  `12-reglages-alertes-bas.png`) et fait défiler l'écran avant d'appuyer sur « Seuil d'alerte ».

**Reprise de l'écoute (§ 4.3, corrigé le 2026-12-09), à la main** : position allumée sur la carte, immobile 4 min au
moins ; ouvrir le Baromètre 4 min et, pendant ce temps, baisser le baromètre virtuel de 0,3 hPa (`adb emu sensor set
pressure …` ; un pas de plus de 1 hPa serait un saut, donc un mouvement) ; revenir sur la carte : aucun point avant la
première position, puis « au repos » (`weather status` : `state=rest`) ; au bout de 10 min, `level=` plus bas d'environ
0,3 hPa (un peu plus en altitude : 0,35 hPa vers 1200 m, où 1 hPa lu en fait 1,16 au niveau de la mer).

**Étalonnage à la reprise (§ 4.3, corrigé le 2026-12-13), à la main** : baromètre virtuel constant (875,50 hPa),
position constante (1200 m, toutes les 2 s), téléphone immobile, même après un état pris ailleurs (autre pression,
autre position) : le premier point 3 min après la première position, « au repos » (`state=rest`), aucun point « en
marche » ; `level=` ne bouge pas de plus de 0,1 hPa en 10 min.

### 11.3 Seulement sur un vrai téléphone

- **Le coût réel de la veille** : deux nuits (ou deux fois 8 h écran éteint, débranché), veille allumée puis éteinte
  (l'option B) ;
  `dumpsys batterystats --reset`, puis `dumpsys batterystats fr.toolmap` (réveils par alarme, consommation estimée) et
  le pourcentage de batterie.
- La cadence réelle en sommeil et selon le seau d'usage (`dumpsys alarm`), et ce que font les surcouches des
  fabricants (mise en veille des applications peu utilisées).
- Le capteur : `Sensor.getPower()`, `isWakeUpSensor()`, `getFifoMaxEventCount()`, résolution, bruit au repos sur 2 s,
  décalage quand le téléphone refroidit (une nuit dehors).
- Le seuil de l'accéléromètre : poche, sac, tente, table, voiture.
- La justesse de la tendance sur une vraie sortie, contre une station météo proche.
- La notification la nuit, sur l'écran verrouillé : son, vibration, et « Ne pas déranger » (le canal est muet et
  ToolMap joue le son lui-même : vérifier qu'il se tait bien).
- Un téléphone sans baromètre (l'émulateur en a un) : la ligne des réglages à l'interrupteur grisé, rien d'autre.
