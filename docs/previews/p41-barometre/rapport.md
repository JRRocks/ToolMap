# Rapport : baromètre qui annonce la dégradation (P41.3)

> Session cloud `p41-barometre` (proposition N7, priorité 3 de l'utilisateur), 2026-12-08. Branche
> `claude/laughing-babbage-4z941r`, partie de `conception/groupes-hierarchiques` au commit `c28eaa1` (version 0.4.293 ;
> `main` : 0.4.292). La branche de conception y a été fusionnée deux fois depuis, sans conflit : `7539ebe` (jusqu'à
> `b0daf42` : essais sur émulateur des sessions cloud, CI, captures de l'application) et `ba798bc` (jusqu'à `d82026d` :
> nouvelles captures). `.conception-privee` est gardé. Pendant la conception, aucun fichier interdit n'a été touché par
> cette session (journal, plan, décisions, `CLAUDE.md`, `version.properties`, Gradle, code de l'application) : ce qui
> les change dans l'historique de la branche jusqu'à `3eda842` vient des fusions. Depuis le feu vert de la session
> maître pour le code (§ 13), la session écrit le code, le journal, le plan, les décisions et `version.properties` ;
> toujours ni `CLAUDE.md`, ni Gradle.
>
> Livré : spec `docs/specs/barometer-weather.md` ; dans ce dossier, `index.html` et ses images `img/` (aperçus 01 à 14,
> fonds de carte dans `img/fonds/`), `questions.md` (Q1 à Q8 et les réponses de l'utilisateur) et ce rapport ;
> simulation `tools/baro-sim/` ; rendu des images `tools/previews/render-p41-barometre.mjs` et des fonds
> `tools/previews/p41-barometre-fonds.py`. Les retours de l'essai et du contre-essai de la session maître, et ce qui a
> changé : § 11. Les réponses de l'utilisateur du 2026-12-08 et la conception retenue : § 12. Le code de P41.3.1 à
> P41.3.4 et ce qu'il reste à essayer sur l'émulateur du poste : § 13. L'essai de la session maître du 2026-12-09 et la
> correction de la veille : § 14. Son second essai, et la veille éteinte d'office tant que ses réglages ne sont pas à
> l'écran : § 15.

## 1. En bref

- **Ce qui existe** : le baromètre du téléphone sert déjà à l'altitude (filtre de Kalman sur la pression ramenée au
  niveau de la mer, calé par le relief et le GPS, ADR-025). Il manque l'historique, la tendance, l'alerte, et une
  mesure quand rien n'écoute les positions : le soir au bivouac, le capteur est éteint.
- **Retenu le 2026-12-08** (réponses de l'utilisateur, § 12) : garder 72 h de pression au niveau de la mer (un
  fichier de 14 Ko) ; une ligne « Pression » dans le panneau Positionnement ; un écran « Baromètre » avec la courbe
  des 24 h ou des 3 jours ; une notification quand la pression baisse de 3 hPa en 3 h (réglable de 2 à 6), et un
  bandeau sur la carte si ToolMap est ouvert ; trois lignes dans Réglages ▸ Alertes. Toutes les valeurs dans l'unité
  choisie (hPa, mmHg, inHg), thème clair et sombre. Rien sur un téléphone sans baromètre ; rien ne dépend du réseau.
- **Le rythme, la demande de l'utilisateur** : GPS allumé, la mesure suit le GPS en continu et ne coûte rien de plus
  (le téléphone est déjà réveillé) : c'est le calage demandé. GPS éteint, une mesure de 2 s toutes les 10 min
  (téléphone réveillé environ 3 s), estimée à 0,1 à 0,8 % de batterie par jour et moins de 0,5 % pour une nuit : c'est
  le cas « sauf si peu énergivore ».
  Retenu (Q1 A), avec l'option B demandée par l'utilisateur : le réglage « Mesurer aussi GPS éteint » éteint, plus
  aucune mesure GPS éteint. À mesurer sur un vrai téléphone (§ 3.4) avant d'écrire « moins de 1 % » dans
  l'application.
- **La justesse en marchant** : 10 m d'erreur d'altitude font 1,2 hPa d'erreur sur la pression au niveau de la mer.
  Le filtre de l'altitude tel qu'il est donnerait jusqu'à 157 fausses alertes pour 100 randonnées simulées (références
  médiocres). Un second filtre, plus lent, réservé à la météo, et une référence « repos » ramènent ce chiffre à 0 à 3,
  pour un front vu 100 fois sur 100, 35 min après un baromètre parfait ; au bivouac, 5 min.
- **Attendu** : le feu vert pour le code, par un message de la session maître. Les réponses aux questions Q1 à Q8
  sont arrivées le 2026-12-08 (§ 12) : il ne reste aucune question pour P41.3.

## 2. Ce que j'ai fait

1. **Lu** : `CLAUDE.md` ; `docs/plan-propositions-2026-12.md` § 2 et § 3.2 ; `docs/PLAN.md` (P9.5, altimètre, 🔄 :
   jamais vu sur un téléphone) ; `docs/DECISIONS.md` (ADR-025 baromètre, ADR-026 sauvegarde, ADR-053 interrupteur
   Baromètre, ADR-116 aucune erreur silencieuse, ADR-119 moteur natif) ; le code :
   `core/…/altitude/{BarometricAltimeter,Atmosphere,AltitudeSelector}.kt`, `data/…/altitude/AltitudeService.kt`,
   `app/…/altitude/AndroidPressureSource.kt`, `app/…/record/RecordingService.kt`, `app/…/alert/AndroidAlertNotifier.kt`,
   `core/…/settings/AppSettings.kt` (`AlertSettings`), le manifeste (`RECEIVE_BOOT_COMPLETED`, `ShareBootReceiver`),
   les écrans du panneau Positionnement et de Réglages ▸ Alertes.
2. **Simulé** (`tools/baro-sim/sim.py`, Python et numpy) : le filtre de l'altitude porté tel quel (mêmes équations,
   mêmes réglages), le filtre météo proposé, une météo inventée (marée, dérive lente, fronts), des erreurs de relief et
   de GPS qui durent, une randonnée enregistrée, un bivouac avec la veille, une marche GPS éteint, quatre règles
   d'alerte (R1 à R4). 100 tirages par cas ; résultats dans `tools/baro-sim/results.md`
   (`python3 -I tools/baro-sim/sim.py --seeds 100`). `tools/baro-sim/preview_series.py` donne la journée dessinée
   dans les aperçus.
3. **Écrit la spec** `docs/specs/barometer-weather.md` : grandeur suivie, filtre météo, états (repos, marche,
   aveugle), historique et son format, tendance, alerte, rythme et énergie, écran éteint, hors ligne, sans baromètre,
   interface, architecture, vérification.
4. **L'état actuel** : dans la première version, des rendus Robolectric (360 × 760 dp, en anglais, test écrit sous
   `app/src/test`, lancé puis supprimé : rien de l'application n'a changé). Après l'essai de la session maître, tous les
   aperçus sont bâtis sur ses captures de l'émulateur (`docs/previews/p41-captures/` : 0.4.293, Android 16, en
   français, 1080 × 2400 px soit 411 × 914 dp). Pas d'émulateur dans le conteneur cloud (pas de KVM).
5. **Dessiné les aperçus** : `index.html`, quatorze bandes, un téléphone de 411 × 914 dp par écran (1 px CSS = 1 dp),
   posé sur les captures, et leurs PNG (échelle 2, Playwright, `tools/previews/render-p41-barometre.mjs`). Les fonds de
   carte (`img/fonds/`, `tools/previews/p41-barometre-fonds.py`) sont `carte.jpg` sans la boîte GPS (position éteinte,
   sans le repère non plus, le nom de la ville recomposé dessous), et en sombre avec les boîtes, les + −, la barre du
   bas et le repère de `carte-sombre.jpg`. 01 le panneau et sa ligne « Pression » (actuel, Q3 A, sombre) ; 02 la carte
   et la boîte GPS aujourd'hui (fermée, ouverte, position éteinte) ; 03 et 04 la boîte de Q3 B (clair, sombre) ; 05 le
   Menu et « Plus » (Q3 C1, C2) ; 06 l'écran « Baromètre » (Q4 A : clair, sombre, mmHg) ; 07 et 08 ses variantes B et
   C ; 09 « 3 jours » ou 24 h (Q8) ; 10 la notification d'Android 16, dessin approché (écran verrouillé, regroupée) ; 11
   le bandeau ; 12 Réglages ▸ Alertes (actuel, Q7 A, Q7 B) ; 13 le téléphone sans baromètre ; 14 le rythme des mesures
   et son coût. Chaque bande dit ce qui vient d'une capture et ce qui est dessiné ; les valeurs suivent l'histoire
   (questions.md). Depuis les réponses de l'utilisateur (§ 12), les bandes portent « Retenu » ou « Écarté », et le
   3e téléphone de la 12 montre l'option B de Q1.
6. **Posé huit questions** (`questions.md`) et écrit ce rapport.
7. **Commits** : `7df045b` (spec et simulation), `ee3dffa` (aperçus), `7cae765` (questions), `e4b495c` (rapport) ;
   après l'essai de la session maître : `7539ebe` (fusion), `8fb6f15` (aperçus refaits), `ba798bc` (fusion), puis
   `e936557` (spec, questions et rapport mis à jour) ; après le contre-essai : `c92469e` (fusion), `bc7084a` (fonds),
   `de9acdb` (aperçus), `1241eca` (spec, questions et rapport) ; puis celui des réponses de l'utilisateur (§ 12).

## 3. Énergie : ce que coûte le baromètre

### 3.1 Les chiffres de départ

| Poste | Valeur | D'où |
|---|---|---|
| Capteur de pression (Bosch BMP390), une mesure par seconde | 3,2 µA, soit 0,08 mAh par jour | fiche du fabricant (extrait du moteur de recherche, site non joignable, § 5) |
| GPS qui capte | +50 mA (valeur d'exemple) ; 232 et 318 mJ par position sur deux téléphones mesurés | AOSP (exemple, pas une mesure) ; Karki et Won (2019) |
| Téléphone en veille profonde (suspend), tout compris | 3 mA (valeur d'exemple) | AOSP |
| Processeur réveillé sans calcul | +50 mA (valeur d'exemple) | AOSP |
| Alarme « permise en sommeil » (Doze) | au plus une toutes les 9 min par application ; 7 par heure | developer.android.com (deux pages) |
| Alarmes selon le seau d'usage | sans limite (« active »), 10 par heure (« working set »), 2 (« frequent »), 1 (« rare »), 1 par jour (« restricted ») | developer.android.com |
| Capteur ordinaire (« non-wake-up ») | ne livre ses mesures que téléphone réveillé ; file du capteur pleine pendant le sommeil : les plus anciennes perdues | developer.android.com (`Sensor`, `SensorManager`) |

### 3.2 Le calcul

- **Une mesure de la veille** : une mesure de 2 s, téléphone réveillé environ 3 s (les 2 s de capteurs, plus le réveil
  et le retour au sommeil) à +50 mA, soit 150 mA·s = **0,04 mAh**. Si Android a tué le processus de ToolMap entre deux
  mesures (cas courant la nuit), il redémarre : hypothèse d'environ 1,5 s à 500 mA de plus, soit **0,25 mAh** au pire.
- **Toutes les 10 min, 144 mesures par jour** : **6 à 36 mAh, 0,13 à 0,8 %** d'une batterie de 4500 mAh.
- **La nuit de l'histoire** (de 17:00 à 06:30, 13,5 h) : environ 80 mesures, **3 à 20 mAh, moins de 0,5 %**.
- **Pour comparer** : GPS allumé 24 h, 50 mA × 24 h = 1200 mAh (27 %) ; processeur tenu réveillé la nuit par un
  service, 50 mA × 13,5 h ≈ 680 mAh (15 %) ; enregistrer toute la nuit (GPS et processeur), ≈ 100 mA × 13,5 h
  ≈ 1350 mAh (30 %).
- **Le capteur seul**, une mesure par seconde jour et nuit : 0,08 mAh par jour, négligeable. Ce qui coûte, c'est de
  réveiller le téléphone, pas le capteur.

### 3.3 Ce qu'on en tire

- **GPS allumé** (carte qui suit la position, enregistrement, partage, « Aller vers », alertes) : le baromètre mesure en
  continu comme aujourd'hui, sans coût ajouté. Le rythme est celui du GPS, comme demandé.
- **GPS éteint** : la veille toutes les 10 min reste sous 1 % par jour d'après ces estimations : « peu énergivore ».
  Sans elle, aucune mesure la nuit au bivouac sans enregistrement, ce qui est l'exemple même de la proposition. D'où la
  recommandation Q1 A, retenue, avec un réglage pour l'éteindre (l'option B de l'utilisateur) et un arrêt
  automatique quand ToolMap n'a pas servi depuis 48 h.
- **En sommeil profond**, la cadence peut s'allonger : 9 min au moins entre deux alarmes d'après la page Doze, « par
  exemple 15 minutes » d'après la page de `AlarmManagerCompat`. À 15 min, l'alerte arrive 10 min après un baromètre
  parfait au lieu de 5 (simulation) : sans conséquence.
- **Les mesures groupées par le capteur** (`maxReportLatencyUs`) sont écartées pour l'instant : un baromètre ordinaire
  ne réveille pas le téléphone et perd ses plus anciennes mesures quand sa file est pleine ; la version « wake-up » est
  rare et la taille de la file dépend du téléphone. Si un vrai téléphone montre un baromètre « wake-up » avec une grande
  file (`isWakeUpSensor()`, `getFifoMaxEventCount()`), la question pourra être rouverte.

### 3.4 Ce qui ne se vérifie que sur un vrai téléphone

- **Le coût réel de la veille** : deux nuits comparables (ou deux fois 8 h écran éteint, débranché), veille allumée
  puis éteinte ; `adb shell dumpsys batterystats --reset` avant, `adb shell dumpsys batterystats fr.toolmap` après
  (réveils par alarme, consommation estimée) et le pourcentage de batterie. Au-delà de 1 % par jour : cadence de 15 min
  ou autre texte pour le réglage « Mesurer aussi GPS éteint ».
- **La cadence réelle en sommeil** et selon le seau d'usage (`adb shell dumpsys alarm`, points écrits dans
  l'historique), et ce que font les surcouches des fabricants (mise en veille des applications peu utilisées).
- **Le capteur du téléphone** : modèle (Bosch, ST…), `Sensor.getPower()`, `isWakeUpSensor()`,
  `getFifoMaxEventCount()`, résolution, bruit sur 2 s au repos, décalage quand le téléphone refroidit la nuit dehors.
- **Le seuil de l'accéléromètre** qui dit « porté » (0,3 m/s² supposé) : poche, sac, tente, table, voiture.
- **La justesse de la tendance** sur une vraie sortie, comparée à une station météo proche ; c'est aussi le premier
  essai réel de l'altimètre (P9.5).
- **La notification la nuit**, sur l'écran verrouillé : son, vibration, et « Ne pas déranger » (le canal des alertes
  est muet et ToolMap joue le son lui-même : vérifier qu'il se tait bien).
- **Un téléphone sans baromètre** (l'émulateur en a un) : la ligne grisée des réglages, et rien d'autre.

## 4. Mesures : la simulation

Filtre météo, seuil de 3 hPa, règle proposée (R2), 100 tirages par ligne ; tableaux complets dans
`tools/baro-sim/results.md`.

| Cas | Erreur de tendance (moyenne quadratique) | Fausses alertes | Baisses vues | Délai après un baromètre parfait (médiane) |
|---|---|---|---|---|
| Bivouac, veille toutes les 10 min, temps stable | 0,13 hPa | 0 | — | — |
| Bivouac, front de 1,5 hPa/h pendant 4 h, veille 10 / 15 / 30 min | 0,14 / 0,19 / 0,31 hPa | 0 | 99 sur 99 | +5 / +10 / +20 min |
| Randonnée enregistrée, temps stable, bonnes / médiocres références | 0,50 / 0,77 hPa | 0 / 3 | — | — |
| Randonnée, front pendant la marche, bonnes / médiocres références | 1,06 / 1,23 hPa | 0 / 1 | 100 sur 100 | +35 min |
| Même randonnée, filtre de l'altitude tel quel, temps stable, bonnes / médiocres références | 0,76 / 1,58 hPa | 6 / 157 | — | — |
| Règle prudente (R3), front pendant la marche, bonnes / médiocres références | — | 0 / 0 | 98 / 97 sur 100 | +75 / +70 min |
| Règle « à l'arrêt seulement » (R4), front pendant la marche | — | 0 | 0 sur 100 | — |
| Marche GPS éteint, 45 m de montée en 3 h, mouvement vu / baromètre seul | — | 0 / 7 | — | — |

- **Autres seuils** : à 4 hPa, aucune fausse alerte, mais le front de 6 hPa en 4 h ne déclenche que 6 fois sur 10 (un
  baromètre parfait : 63 sur 100). À 2 hPa, une alerte environ 3 nuits « stables » sur 10 (vraie baisse de 2 hPa, sans
  dégradation) et 16 fausses alertes pour 100 randonnées aux références médiocres.
- **Bonnes références** : relief à ± 10 m, GPS à ± 8 m ; **médiocres** : ± 20 m et ± 15 m. **Fausse alerte** : la vraie
  baisse était inférieure au seuil moins 1 hPa.
- **Limites** : météo inventée (marée d'environ 0,5 hPa, dérive lente, fronts réguliers) ; erreurs du relief et du GPS
  tirées au hasard avec des durées plausibles, non mesurées ; ni voiture, ni télécabine, ni vent dans la tente, ni
  capteur réel. Ces chiffres comparent les variantes entre elles ; les vrais se mesurent dehors (§ 3.4).
- **Taille de l'historique** : 16 octets par point, 864 points pour 72 h à un point toutes les 5 min, soit 13,8 Ko.

## 5. Sources consultées

Pages lues (outil de lecture du web) :

- Doze et App Standby : <https://developer.android.com/training/monitoring-device-state/doze-standby> (« Neither
  setAndAllowWhileIdle() nor setExactAndAllowWhileIdle() can fire alarms more than once per nine minutes, per app » ;
  verrous de réveil ignorés en sommeil ; liste des applications exemptées).
- Limites par seau d'usage : <https://developer.android.com/topic/performance/power/power-details> (alarmes : « Limited
  to 10 per hour », « 2 per hour », « 1 per hour », « One alarm per day » ; en sommeil : « While-idle alarms: Limited to
  7 per hour »).
- Capteurs : <https://developer.android.com/reference/android/hardware/Sensor> (`isWakeUpSensor()` : en sommeil, file
  pleine, « the oldest data is dropped » ; `getPower()` ; `getFifoMaxEventCount()`) et
  <https://developer.android.com/reference/android/hardware/SensorManager> (`maxReportLatencyUs` ; un capteur ordinaire
  ne livre ses mesures que processeur réveillé).
- Index de la Library : <https://github.com/JRRocks/Library/blob/main/INDEX.md> (§ 8).

Vues dans les extraits du moteur de recherche (page elle-même non lue ou non joignable) :

- Valeurs d'exemple d'énergie d'Android : <https://source.android.com/docs/core/power/values> (`gps.on` 50 mA,
  `cpu.idle` 3 mA en suspend, `cpu.awake` 50 mA ; ce sont des exemples, chaque fabricant mesure les siens).
- Mesures groupées des capteurs : <https://source.android.com/docs/core/interaction/sensors/batching>.
- Bosch BMP390 : <https://www.bosch-sensortec.com/products/environmental-sensors/pressure-sensors/bmp390/> (3,2 µA à
  1 Hz ; même valeur chez un distributeur : <https://www.mouser.ca/new/bosch/bosch-bmp390-pressure-sensor>).
- GNSS d'un téléphone : Karki et Won, « Characterizing Power Consumption of Dual-Frequency GNSS of a Smartphone »,
  <https://arxiv.org/abs/1910.13041> (232 et 318 mJ par position).
- Alarmes : <https://developer.android.com/reference/androidx/core/app/AlarmManagerCompat> (en sommeil, l'écart entre
  deux alarmes peut atteindre « 15 minutes ») et <https://developer.android.com/training/scheduling/alarms>.
- Permission « Activité physique » : <https://android-developers.googleblog.com/2019/11/privacy-protections-for-physical.html>
  (les données brutes de l'accéléromètre ne la demandent pas).
- Météo : glossaire marin du Met Office, <https://weather.metoffice.gov.uk/guides/coast-and-sea/glossary> (tendance sur
  3 h : 0,1 à 1,5 ; 1,6 à 3,5 ; 3,6 à 6,0 ; plus de 6,0 hPa) ; alarme orage des montres Suunto,
  <https://www.suunto.com/Support/Product-support/suunto_9_peak/suunto_9_peak/settings/storm-alarm/> (4 hPa en 3 h).
- Console de l'émulateur : <https://developer.android.com/studio/run/emulator-console> et un guide tiers,
  <https://docs.qawolf.com/qawolf/android-sensor-mocking> (`adb emu sensor set pressure …`).

De mémoire, sans source relue pendant la session : la marée barométrique d'environ 0,5 hPa (utilisée seulement dans la
simulation) ; la permission « Activité physique » exigée par le podomètre depuis Android 10 ; l'alarme exacte refusée
par défaut aux applications installées sur Android 14.

## 6. Ce que je n'ai pas pu vérifier

- **Tout ce qui demande un vrai téléphone** : § 3.4.
- **Sur un émulateur** : rien moi-même, faute d'émulateur dans le conteneur cloud. Les aperçus sont posés sur les
  captures de l'émulateur prises par la session maître (0.4.293) ; ce qui est dessiné par-dessus (l'icône et le
  regroupement des notifications d'Android 16, l'écran verrouillé, le volet) suit ce qu'elle a relevé, je ne l'ai pas vu.
  La syntaxe et l'unité de `adb emu sensor set pressure` viennent d'un guide tiers : à confirmer sur l'émulateur de la
  CI (API 34).
- **Ce que l'émulateur ne montre pas** (relevé de la session maître) : l'écran verrouillé la nuit, le son et la
  vibration, un téléphone sans baromètre, la batterie : § 3.4.
- **Les pages non joignables** (§ 7) : les valeurs d'exemple d'Android et le chiffre du BMP390 viennent d'extraits de
  recherche ; les fiches des baromètres de ST (LPS22DF, LPS22HH), courants dans les téléphones, n'ont pas pu être lues.
  Le baromètre d'un téléphone donné reste inconnu : `Sensor.getPower()` le dira.
- **La simulation** n'est pas une mesure (§ 4, limites).
- **Les polices des aperçus** : `index.html` charge Roboto depuis Google Fonts ; les PNG ont été rendus avec une copie
  locale de ces polices. Ouvert sans réseau, le HTML retombe sur une police voisine.

## 7. Domaines réseau fermés et accès refusés

- `source.android.com`, `www.st.com`, `www.bosch-sensortec.com` : nom introuvable depuis la session (« getaddrinfo
  ENOTFOUND ») ; contournés par les extraits du moteur de recherche (§ 5).
- `add_repo` de `JRRocks/Library` : refusé par la vérification automatique des permissions de la session (pas un domaine
  réseau) ; l'`INDEX.md` a été lu par sa page publique sur github.com.
- `repo1.maven.org` a répondu « 429 Too Many Requests » au téléchargement que Robolectric fait lui-même de sa
  bibliothèque Android (`android-all-instrumented`, hors de Gradle, donc hors du miroir que pose le hook de session,
  ADR-009) : contourné en donnant à Robolectric ce même miroir
  (`-Drobolectric.dependency.repo.url=https://maven-central.storage-download.googleapis.com/maven2`, par
  `JAVA_TOOL_OPTIONS`). Le hook pourrait le poser aussi pour les prochaines sessions cloud qui font des rendus.

## 8. Library

`INDEX.md` lu le 2026-12-08 (mise à jour du 2026-11-25). Aucun moteur catalogué pour un baromètre, une tendance ou une
alerte météo. Parmi les candidats repérés :

- **ToolMap** lui-même, son altimètre barométrique (`BarometricAltimeter`, `Atmosphere`) : c'est la base de cette
  conception.
- **Android-Suntrack**, rafraîchissement d'un widget (`work/{TickScheduler,RefreshWorker,BootReceiver}.kt` : alarme
  inexacte, WorkManager, remise en route au démarrage ; « no test ») : le même schéma que la veille. Non repris : dépôt
  non lisible depuis la session, et code sans test. À regarder en codant P41.3.4.
- **Android-Suntrack**, météo Open-Meteo sans clé : écartée, elle demande le réseau ; la conception reste hors ligne.

Aucune brique reprise.

## 9. Découpage proposé en tâches (conception retenue)

Ordre conseillé : P41.3.1 à P41.3.8. Effort d'ensemble : moyen.

| ID | Tâche | Critères d'acceptation |
|---|---|---|
| P41.3.1 | `:core`, paquet `fr.toolmap.core.weather` : `PressureHistoryCodec` (format du § 5.2 de la spec), `PressureTendency`, `DropAlert` | tests JVM verts dans `./gradlew check` : aller-retour du format, dernier point incomplet ignoré, compaction, valeurs inconnues ; médianes, fenêtres vides, limite des 30 min aveugles, mots (stable, en baisse, baisse rapide…) ; une alerte par épisode, réarmée à −s/2 ; `SilentFailureTest` vert |
| P41.3.2 | `:core` : `WeatherBarometer` (second filtre, `ReferenceSource.REST`, états repos / marche / aveugle / sans mesure, points) et `MotionTest` | cas de la simulation portés en Kotlin à tirages fixes : au bivouac, front vu au plus 15 min après un baromètre parfait et aucune fausse alerte par temps stable ; randonnée aux bonnes références, aucune fausse alerte à 3 hPa sur 100 tirages ; marche GPS éteint avec mouvement vu, aucune fausse alerte ; tests de `BarometricAltimeter` inchangés et verts (l'altitude affichée ne change pas) |
| P41.3.3 | `:data`, paquet `fr.toolmap.data.weather` : `PressureHistoryStore`, `WeatherStateStore`, `WeatherService` nourri par `AltitudeService` | tests : 72 h gardées, compaction atomique, état relu après la mort du processus ; mêmes mesures et même relevé du relief que l'altitude ; capteur allumé en mode d'altitude « GPS seulement » quand l'alerte est allumée ; fichiers dans `noBackupFilesDir`, hors sauvegarde (ADR-026) ; échecs de lecture et d'écriture par `Problems` |
| P41.3.4 | `:app` : la veille (`BarometerWatch`, `BarometerAlarmReceiver`, remise en route au démarrage et après une mise à jour) | aucune permission nouvelle (manifeste) ; tests de la logique : armée, annulée quand des positions sont écoutées, arrêtée après 48 h sans ouverture, coupée par « Mesurer aussi GPS éteint » éteint (l'option B) et remise en route quand on le rallume ; émulateur : `dumpsys alarm` montre l'alarme, et plus aucune une fois le réglage éteint ; en sommeil forcé (`dumpsys deviceidle force-idle`), un point au moins toutes les 15 min pendant 1 h ; en seau « rare », un par heure ; après un redémarrage, l'alarme revient |
| P41.3.5 | `:app` : interface (ligne du panneau Positionnement, Q3 A ; écran « Baromètre » simple avec « 24 h \| 3 jours » et `PressureChart`, Q4 A et Q8 A ; lignes de Réglages ▸ Alertes ; téléphone sans baromètre), fidèle aux aperçus retenus le 2026-12-08 ; `PressureFormat.seaLevel`, `change`, `threshold` dans `:core` | captures de l'émulateur fidèles aux aperçus retenus, montrées côte à côte, en thème clair et sombre, en hPa et en mmHg ; formats du § 6.2 de la spec (tests JVM de `PressureFormat` dans les trois unités) ; textes du § 9.6 dans `strings.xml` ; courbe décrite à TalkBack (pression, tendance, heure de l'alerte) ; tests de rendu Robolectric ; `docs/specs/ui-index.md` à jour |
| P41.3.6 | Notification et bandeau de l'alerte (`AlertEvent.PressureDrop`, `AndroidAlertNotifier`, `MapPill`) | une notification par épisode, canal « Chute de pression », petite icône `ic_stat_toolmap`, sans catégorie « alarme » ; un appui et « Voir la courbe » ouvrent l'écran ; son et vibration selon Réglages ▸ Alertes, comme les autres alertes (Q6 A), jamais hors `INTERRUPTION_FILTER_ALL` (test de la décision) ; bandeau quand ToolMap est à l'écran, « Compris » le ferme et retire la notification ; émulateur : une baisse injectée donne une notification (`dumpsys notification`), une seule, puis une autre après remontée et nouvelle baisse ; capture du bandeau |
| P41.3.7 | `tools/emulator/baro.sh` et un outil d'essai (`BuildConfig.DEV_TOOLS`, commande `dumpsys`) qui pose une pression et injecte un historique | le script tourne sur le poste Windows et sur l'émulateur de la CI ; captures de l'écran Baromètre, du panneau et des réglages ; consigné au journal |
| P41.3.8 | Essai sur un vrai téléphone (utilisateur), protocole du § 3.4 | coût de la veille mesuré sur deux nuits ; au-delà de 1 % par jour, cadence ou texte du réglage revus ; caractéristiques du capteur relevées ; seuil de l'accéléromètre réglé ; une sortie comparée à une station météo ; notification de nuit vue ; P9.5 vérifiée du même coup |

## 10. Décisions d'architecture proposées (sans numéro)

1. **Baromètre météo : un second filtre de Kalman et une référence « repos »**. Contexte : le filtre de l'altitude
   suit les erreurs du GPS et du relief, trop vite pour la météo (157 fausses alertes pour 100 randonnées aux
   références médiocres). Décision : une seconde instance de `BarometricAltimeter`, réglée pour la météo (dérive
   0,7 hPa/h, une référence d'une même source toutes les 2 min au plus, GPS à ± 15 m au mieux, relevé du relief
   partagé, calage à la main ignoré), et une nouvelle source `ReferenceSource.REST` (± 1,5 m) au repos ; le filtre de
   l'altitude et l'altitude affichée ne changent pas. Conséquences : 0 à 3 fausses alertes pour 100 randonnées ; une
   baisse vue 35 min plus tard en marchant ; aucune formule nouvelle hors d'`Atmosphere`, rien à porter dans le moteur
   natif (ADR-119). Complète ADR-025 sans le remplacer.
2. **Rythme des mesures : continu avec le GPS, veille par alarme inexacte sans lui**. Décision : tant que des positions
   sont écoutées, mesure continue (sans coût ajouté) ; sinon `AlarmManager.setAndAllowWhileIdle` toutes les 10 min et
   2 s de mesure dans un récepteur (`goAsync`), qu'un réglage (« Mesurer aussi GPS éteint ») coupe ; ni service au
   premier plan, ni WorkManager, ni alarme exacte, ni permission nouvelle ; mesures groupées par le capteur écartées
   jusqu'à ce qu'un vrai téléphone montre un baromètre « wake-up ». Conséquences : coût estimé de 0,1 à 0,8 % par
   jour ; cadence soumise à Doze et aux seaux d'usage ; les trous éventuels se voient dans la courbe.
3. **Historique de la pression : fichier binaire à ajout seul, hors sauvegarde**. Décision :
   `noBackupFilesDir/barometer/history.bin` (16 octets par point, 72 h, compaction atomique) et `state.json` ; ni Room,
   ni sauvegarde (ADR-026), ni transfert d'un téléphone à l'autre. Conséquences : aucune migration de base ; l'historique
   se perd à la réinstallation, sans gravité pour 72 h de données.
4. **Tendance et alerte**. Décision : tendance = différence des médianes de deux fenêtres de 15 min à 3 h d'écart, pas
   de tendance si les 3 h comptent plus de 30 min sans position en mouvement ; alerte au seuil s (3 hPa par défaut,
   réglable de 2 à 6), une par épisode, réarmée à −s/2 ; notification sur un canal à elle (« Chute de pression », muet
   comme celui des alertes : ToolMap joue le son et la vibration, seulement hors « Ne pas déranger »), bandeau quand
   ToolMap est à l'écran ; hors ligne seulement, aucune pression venue d'Internet.
5. **Mouvement GPS éteint : l'accéléromètre pendant la mesure**. Décision : l'écart type de l'accélération pendant les
   2 s de mesure dit si le téléphone est porté (seuil réglé sur un vrai téléphone), avec en secours un saut de pression
   de plus de 1 hPa en 10 min ; pas de podomètre (permission « Activité physique », inscription permanente).
   Conséquences : aucune permission ; 0 fausse alerte au lieu de 7 pour 100 sur une montée lente GPS éteint.

## 11. Retours de l'essai de la session maître (2026-12-08) et ce qui a changé

La session maître a relevé quinze points sur la première version (captures 0.4.293, en français, 411 × 914 dp). Tous
les aperçus ont été refaits sur `docs/previews/p41-captures/` et renumérotés de 01 à 14 ; la spec et les questions
suivent. Toujours aucun code de l'application.

| # | Relevé | Ce qui a été fait |
|---|---|---|
| 1 | Q3 C et spec § 9.1 faux : le Menu finit par quatre tuiles, la rangée est pleine ; « Plus » est une ligne dépliable (Nouveautés, Signaler une erreur, Mises à jour, Diagnostic des tuiles) | texte corrigé (Q3 C, spec § 9.1) ; image 05 : le Menu et « Plus » tels qu'ils sont, **C1** une tuile « Baromètre » sur une 2e rangée (le panneau monte de 84 dp), **C2** une ligne « Baromètre » en tête de « Plus », avec la pression et la tendance |
| 2 | Les images de la carte à refaire sur `carte.jpg`, en trois cas | image 02 (actuel) et image 03 (Q3 B) : boîte GPS fermée, ouverte, et position éteinte, où la boîte « pression » monte à la place de la boîte GPS |
| 3 | L'ancienne 01 était un rendu Robolectric de 360 dp en anglais ; dans l'ancienne 07, le panneau grandi de 168 dp couvre la boîte GPS ouverte | image 01 posée sur `position-panneau.jpg` (et `position-panneau-sombre.jpg`) ; image 08 (Q4 C) montre la boîte GPS ouverte couverte, et la légende le dit |
| 4 | L'histoire ne tenait pas | partout : 06:30, position allumée, ± 4 m à 2300 m, 763,38 hPa mesurés, 1010 hPa au niveau de la mer ; enregistreur « Arrêté » depuis 17:00, sans pastille d'enregistrement sur la carte ; à 04:25, l'alerte est seule sur l'écran verrouillé |
| 5 | Q4 B devait garder « Pression mesurée » et la cloche, ou dire ce qu'elle retire | image 07 : les trois lignes, la cloche et la note restent ; seule la courbe perd 20 dp ; dit dans la légende, Q4 B et la spec § 9.2 |
| 6 | Une seule formulation pour la mesure de nuit | « une mesure de 2 s toutes les 10 min (téléphone réveillé environ 3 s) » : image 14, Q1 A, § 1 et § 3.2 de ce rapport, spec § 7.1 ; texte du réglage : « Une mesure de 2 s toutes les 10 min : moins de 1 % de batterie par jour » |
| 7 | Les unités | spec § 6.2 : un tableau hPa / mmHg / inHg pour chaque valeur (pression au niveau de la mer, tendance, pression mesurée, seuil, valeur au doigt, alerte) ; le curseur reste en hPa, son étiquette est convertie (« 2,3 mmHg en 3 h (3 hPa) ») ; la boîte GPS garde `PressureFormat.format` (« 572,58 mmHg ») ; image 06, 3e téléphone : l'écran en mmHg |
| 8 | L'icône de la notification | image 10 : l'icône de l'application (logo adaptatif dessiné d'après `ic_launcher_*`), Android 16 écrit dans le titre ; la nuit l'alerte est seule, pendant un enregistrement elle est rangée avec « ToolMap est actif en arrière-plan » ; spec § 9.4 : petite icône `ic_stat_toolmap` au lieu de `android.R.drawable.ic_dialog_map` |
| 9 | Le thème sombre | images 01, 04 et 06 en thème sombre ; couleurs des deux thèmes, élément par élément : spec § 9.3 |
| 10 | Le bandeau dans l'application | oui, l'alerte de pression a son bandeau : image 11 (le bandeau « Arrivée » d'aujourd'hui, et « Pression en baisse rapide » sur le même `MapPill`, fond `secondaryContainer`) ; spec § 9.4 |
| 11 | La boîte de la carte doit reprendre la ligne du baromètre de la boîte GPS | images 03 et 04 : icône de 16 dp, texte à 32 dp du bord de la boîte, style des valeurs, même fond, ombre et rayon ; mesures dans la spec § 9.1 |
| 12 | Une ligne désactivée grise ses deux lignes | image 13 : titre, texte, icône et interrupteur à 38 % ; spec § 8.3 |
| 13 | Les formats | HH:mm partout (« 04:25 », « 06:30 »), pas de séparateur de milliers (« 2300 m », « 1010 hPa »), deux décimales pour la pression mesurée (763,38) ; la fenêtre de calage, qui montre déjà « Pression estimée au niveau de la mer : … hPa », est ajoutée à l'état actuel (spec § 2) |
| 14 | Les écrans pleins | barre d'état de 24 dp et barre de gestes (images 06, 07, 09, 12, 13) ; onglets de Réglages commençant par « …pères » coupé, comme la capture ; boutons segmentés de 40 dp, sur toute la largeur |
| 15 | Les images manquantes | Q8 A et Q8 B : image 09 ; Q7 B : image 12, 3e téléphone (alerte éteinte, lignes du seuil et de la veille cachées) |

Relevé en relisant le code pour ces points, hors de P41.3 : les alertes d'aujourd'hui (proximité, écart, arrivée) ont la
catégorie « alarme », que « Ne pas déranger » laisse passer par défaut, et un son joué par ToolMap sur un canal muet,
qu'Android ne coupe donc peut-être pas de lui-même. La spec propose, pour la seule alerte de pression, de lire le mode
du téléphone avant de jouer le son ; faire de même pour les autres alertes est à décider à part.

### Contre-essai de la session maître (sur e936557)

Quatorze des quinze points étaient corrigés ; le contre-essai a relevé trois retouches et quelques détails, tous repris
ci-dessous. « 1:42,071 » reste : c'est le texte de l'échelle de l'application (`ScaleBar.ratioText`).

| # | Relevé | Ce qui a été fait |
|---|---|---|
| 1 | Image 04 (thème sombre) : + − et barre du bas aux couleurs du thème clair ; `fonds/carte-sombre.jpg` faux | fonds sombres refaits d'après la capture `carte-sombre.jpg` : boîtes des coordonnées et de l'échelle, + − (fond #11222A, signe #7FD6D1), barre du bas (#133442) et repère sombre (anneau #5CC9C2) pris d'elle, posés sur la carte claire, identique pixel pour pixel ; sa trace et sa pastille d'enregistrement laissées de côté (pas d'enregistrement dans l'histoire) |
| 2 | Image 10, à droite : « mardi 8 décembre », 14:10, contredit l'histoire | le volet est daté du samedi 21 novembre, hors des 72 h montrées, toujours 14:10, pendant un enregistrement commencé à 09:02 |
| 3 | Images 02 (3e), 03 (3e), 04 (2e), 11 (à droite) : une tache grise floue sur « Cham » à la place du repère | retouche refaite (`tools/previews/p41-barometre-fonds.py`) : seul l'anneau du repère est repeint ; la carte sous lui est refaite avec des morceaux de la carte voisine (remplissage par motifs, texte exclu), puis « Chamonix- » est recomposé en Noto Sans, la police des tuiles OSM, avec taille, position, flou, halo et couleur ajustés sur la capture (la ligne « Mont-Blanc » entière, puis les lettres visibles de « Chamonix- ») ; une vraie capture « position éteinte », claire et sombre, resterait la meilleure source |
| 4 | Image 10 : le volet ne ressemble pas à celui d'Android 16 | redessiné comme le volet de l'émulateur : cartes claires, en tête « ToolMap • maintenant » et la pastille « 2 ⌄ », actions en mots couleur pétrole, sans fond (« Voir la courbe », « Arrêter l'enregistrement ») ; la légende et la spec § 9.4 disent que c'est un dessin approché, à vérifier sur un téléphone ; l'écran verrouillé suit les mêmes règles |
| 5 | Une seule convention d'heure : 24 h, d'un téléphone en français | barres d'état « 06:30 » (06, 07, 09) et « 16:16 » (12, 13, au lieu du « 4:16 » de la capture), écran verrouillé « 04:25 » ; au bivouac, ni wifi ni charge : l'icône de ToolMap (l'alerte de 04:25 est encore là), la position, peu de réseau, batterie à 64 % ; coins des téléphones réduits à 16 dp, qui rognaient le premier chiffre de l'heure |
| 6 | Les boîtes disent 2300 m, la capture de la carte « ↑ 984 m » | introduction de la page et légende de chaque image posée sur la carte : « fond : capture au centre de Chamonix (984 m) ; les boîtes portent les valeurs de l'histoire (2300 m) » |
| 7 | Textes : marge de 8,4 dp, « (3 hPa) » manquant, « 28,15 inHg », Q3 C sans recommandation | spec § 9.1 B : 6 dp (`Arrangement.spacedBy(6.dp)` de `MapInfoBoxes`) ; légende de l'image 12 : « 2,3 mmHg en 3 h (3 hPa) » ; spec § 2 : « 1013,25 hPa », soit « 760,00 mmHg » ou « 29,92 inHg », et au bivouac 763,38 hPa = 572,58 mmHg = 22,54 inHg ; Q3 C, spec § 9.1 et image 05 : **C2** si C est choisi (le Menu garde sa taille, la ligne donne la pression sans ouvrir l'écran), et le compte des appuis corrigé : « Plus » se replie à chaque ouverture du Menu, C1 ouvre l'écran en deux appuis, C2 montre la pression en deux et l'écran en trois |

Toutes les images (01 à 13) ont été refaites ; la 14 ne change pas. Toujours aucun code de l'application.

## 12. Réponses de l'utilisateur (2026-12-08) et conception retenue

Transmises par la session maître, écrites mot pour mot et datées sous chaque question de `questions.md`. La variante
choisie devient la conception retenue de la spec ; les variantes écartées n'y sont plus rappelées qu'en une ligne
(« Écarté le 2026-12-08 »), et leurs aperçus restent, marqués « Écarté ».

| Question | Réponse | Dans la conception |
|---|---|---|
| Q1 · Rythme des mesures GPS éteint | A, une mesure toutes les 10 min, avec option B | la veille, d'office ; l'option B est le réglage « Mesurer aussi GPS éteint » éteint, déjà prévu dans A : pas de réglage de plus (spec § 7.3 et § 9.5 ; image 12, 3e téléphone ; image 14) |
| Q2 · Seuil d'alerte | A, 3 hPa en 3 h | défaut du curseur, réglable de 2 à 6 hPa (spec § 9.5) |
| Q3 · Où voir la pression | A, ligne dans le panneau Positionnement | spec § 9.1 ; la boîte de la carte (B) et le Menu (C) écartés (images 03 à 05) |
| Q4 · L'écran Baromètre | A, écran simple | spec § 9.2 ; la courbe colorée (B) et la courbe dans le panneau (C) écartées (images 07 et 08) ; la bulle au doigt, dessinée en 07, reste |
| Q5 · L'alerte pendant la marche | A, même seuil en marchant | règle R2 (spec § 6.3) |
| Q6 · Le son de l'alerte la nuit | A, comme les autres alertes | son et vibration selon Réglages ▸ Alertes, « Ne pas déranger » respecté (spec § 9.4) |
| Q7 · L'alerte allumée d'office | A, allumée d'office | spec § 9.5 |
| Q8 · La durée de l'historique | A, 72 h avec « 3 jours » | spec § 5.2 et § 9.2 ; 24 h seulement (B) écarté (image 09, à droite) |

**L'option B de Q1.** Le réglage « Mesurer aussi GPS éteint » de A, allumé d'office, donne B quand on l'éteint :
l'alarme en attente est annulée, plus aucun réveil du téléphone ni aucun coût ; le baromètre mesure encore quand des
positions sont écoutées (carte qui suit la position, enregistrement, partage), et l'alerte part aussi à ces
moments-là ; GPS éteint, rien n'est mesuré (la nuit au bivouac sans enregistrement : un trou dans la courbe, aucune
alerte, et la tendance ne revient que 3 h après la remise en route du GPS). Rallumé, il remet la veille en route. Le
texte de la ligne ne change pas, comme celui des autres interrupteurs. Rien d'autre n'est ajouté : ni réglage, ni
texte, ni écran.

Ce qui a changé :

- **Spec** (`docs/specs/barometer-weather.md`) : l'en-tête dit « retenue le 2026-12-08, en attente du feu vert pour le
  code » ; chaque section décrit la variante choisie (§ 6.3, § 7.3, § 9.1, § 9.2, § 9.4, § 9.5) ; les tableaux des
  unités, des couleurs et des textes ne gardent que ce qui sera codé (§ 6.2, § 9.3, § 9.6) ; l'option B est décrite
  (§ 1, § 7.3, § 7.4, § 9.5) et sa vérification ajoutée (§ 11.2, § 11.3) ; § 10 ne parle plus de la boîte ni du Menu.
- **Aperçus** : étiquettes « Retenu » et « Écarté » (en pointillés) ; image 12, 3e téléphone : « Mesurer aussi GPS
  éteint » éteint, l'option B, à la place de l'alerte éteinte d'office (Q7 B, écartée) ; image 14 : A retenu, B en
  option, C et D écartés ; légendes et introduction de la page. Toutes les images refaites, sauf la 02 (l'état
  actuel), identique.
- **Questions** : la réponse sous chaque question ; pour Q1, ce que donne l'option B.
- **Ce rapport** : § 1, § 2, § 3.3, les tâches du § 9 (P41.3.4 vérifie aussi l'option B ; P41.3.5 et P41.3.6 suivent
  les réponses) et la décision 2 du § 10.

Il ne reste aucune question pour P41.3. Hors de P41.3, à décider à part (§ 11) : « Ne pas déranger » pour les alertes
d'aujourd'hui (proximité, écart, arrivée). Toujours aucun code de l'application : le passage au code viendra par un
message de la session maître.

La conception s'arrêtait là, en attente du feu vert pour le code : donné le 2026-12-08 par la session maître (§ 13).

## 13. Le code de P41.3.1 à P41.3.4 (2026-12-08)

Feu vert de la session maître le 2026-12-08 : P41.3.1 à P41.3.4 d'abord, sans effet visible, un commit et un push par
tâche, CI verte à chaque fois, puis arrêt pour l'essai sur l'émulateur du poste. ADR-150 à ADR-154 écrits
(`docs/DECISIONS.md`) ; journal, session 129 ; plan : P41.3.1 à P41.3.3 ✅, P41.3.4 🔄 (reste l'essai sur
l'émulateur).

| Tâche | Commit | Version | Ce qui est fait |
|---|---|---|---|
| P41.3.1 | 1b6e6d0 | 0.4.294 | `:core`, `fr.toolmap.core.weather` : historique (`PressurePoint`, `PressureHistory`), format `history.bin` (`PressureHistoryCodec`), tendance sur 3 h et ses mots (`PressureTendency`), alerte par épisode (`DropAlert`) |
| P41.3.2 | 32dfa17 | 0.4.295 | `:core` : `WeatherBarometer` (second filtre, référence « repos »), `MotionTest`, `WeatherSnapshot` (`state.json`), `WeatherMonitor` ; la simulation portée en Kotlin (`WeatherSimulation`, tirages fixes) |
| P41.3.3 | febd33e | 0.4.296 | `:data`, `fr.toolmap.data.weather` : `PressureHistoryStore`, `WeatherStateStore`, `WeatherService` nourri par `AltitudeService` ; trois réglages d'alerte (`pressureDropEnabled`, `pressureDropHpa`, `pressureWatchWithoutGps`) |
| P41.3.4 | e70d69d | 0.4.297 | la veille GPS éteint : `BarometerWatch`, `WatchStateStore` (`watch.json`), `AndroidWatchAlarm`, `AndroidWatchSensors`, `BarometerAlarmReceiver`, `BarometerBootReceiver` |

**Rien ne change à l'écran** : aucun texte, aucune ressource, aucune permission nouvelle (`RECEIVE_BOOT_COMPLETED` et
`WAKE_LOCK` étaient déjà déclarés). Ce qui change sans se voir : le capteur de pression tourne aussi en mode d'altitude
« GPS seulement » tant que l'alerte est allumée (elle l'est d'office), et une alarme inexacte réveille le téléphone
toutes les 10 min pour 2 s de mesure quand aucune position n'est écoutée. L'alerte est calculée et l'état écrit, mais
rien ne la montre avant P41.3.6.

### 13.1 Ce qui s'écarte de la spec retenue (sans effet visible)

- **Le saut de pression, GPS allumé** (spec § 4.3) : plus de 1 hPa dans les 3 dernières minutes, pas de « repos ».
  Sans cette règle, un ascenseur de 30 m, positions immobiles, donnait 3,4 hPa de baisse à la météo (test
  `a lift is not taken for the weather`).
- **Le début et la fin du capteur** sont transmis au baromètre météo (`WeatherFeed.onStart`, `onStop`) : son état est
  écrit dès que le capteur s'arrête, pour que la veille reparte de la dernière mesure même si Android tue le processus
  entre les deux (spec § 5.3).
- **`watch.json`** (spec § 5.4), un troisième fichier, pour la veille : dernière ouverture de ToolMap (les 48 h) et
  heure de l'alarme en attente (une alarme qui doit sonner dans les 10 min n'est pas repoussée par une ouverture).
- **Le front au bivouac** : vu en médiane 5 min après un baromètre parfait, 90 % des tirages à 15 min au plus (le
  script : 10) ; l'application ne juge l'alerte qu'à chaque mesure de la veille, toutes les 10 min (spec § 6.4).

### 13.2 Vérifications

Chaque tâche : `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert, puis `CI=true ./gradlew help`
vert (détail : journal, session 129).

| Tâche | Tests | Durée du build |
|---|---|---|
| P41.3.1 | 2 369 (0 échec) | 6 min 13 s |
| P41.3.2 | 2 407 (0 échec) | 7 min 47 s |
| P41.3.3 | 2 429 (0 échec) | 8 min 8 s |
| P41.3.4 | 2 443 (0 échec) | 6 min 30 s |

CI de la branche, workflow « CI » (style, lint, tests, APK de debug et de release, contrôle sur émulateur ;
rien de publié, `.conception-privee` : les APK restent dans les artefacts des runs).

| Tâche | Run | Résultat |
|---|---|---|
| P41.3.1 (1b6e6d0) | 48172049186 | annulé par le push de P41.3.2 (la CI ne garde qu'un run par branche) ; couvert par le suivant. « Opération, bout en bout » du même commit : vert |
| P41.3.2 (32dfa17) | 48175293213 | vert |
| P41.3.3 (febd33e) | 48180618248 | vert, poussé seul après le run précédent |
| P41.3.4 (e70d69d) | 48186051888 | vert ; à l'émulateur de la CI, la carte puis l'écran du partage s'affichent comme avant (« Texts on the screen » du journal du job) |

### 13.3 À essayer sur l'émulateur du poste (spec § 11.2, critères de P41.3.4)

L'APK de la branche : artefact `toolmap-debug-apk` (APK de debug, 0.4.297) du run 48186051888 (e70d69d) ou de celui
du commit de ce rapport, même code ; `.conception-privee` empêche toute release. Chaque problème vu, par message à
cette session : je le corrige sur la branche, puis l'essai se refait.

1. `smoke.sh` : démarrage sans plantage ; rien de changé à l'écran.
2. ToolMap ouvert puis mis en arrière-plan, aucune position écoutée : `adb shell dumpsys alarm | grep -A3 fr.toolmap`
   montre une alarme `ELAPSED_WAKEUP` vers `fr.toolmap.weather.WATCH` dans les 10 min.
3. `adb shell dumpsys battery unplug` d'abord (branché, l'émulateur lève les limites des seaux d'usage et ne dort
   pas ; `adb shell dumpsys battery reset` à la fin), puis `adb shell dumpsys deviceidle force-idle` (puis
   `adb shell dumpsys deviceidle unforce`) : un réveil toutes les 10 min au plus pendant 1 h (`dumpsys alarm`,
   « Alarm Stats » de `fr.toolmap` ; 15 min au plus dans la première version de ce point, corrigé au § 14). Les
   points eux-mêmes sont dans `no_backup/barometer/history.bin` (8 octets d'en-tête, puis 16 par point) : lisibles
   seulement avec un APK `-Ptoolmap.debuggable=true` (`adb shell run-as fr.toolmap ls -l no_backup/barometer`), ou à
   l'écran dès P41.3.5.
4. Batterie débranchée (point 3), `adb shell am set-standby-bucket fr.toolmap rare` : un réveil par heure environ.
5. Réglage « Mesurer aussi GPS éteint » : pas encore à l'écran (P41.3.5). L'option B se vérifie donc par les tests
   (`BarometerWatchTest`) ou après P41.3.5.
6. Redémarrage de l'émulateur (`adb reboot`) : l'alarme revient sans ouvrir ToolMap (`BarometerBootReceiver`).
7. Positions écoutées (carte qui suit la position, ou enregistrement) : plus d'alarme ; une fois arrêtées, l'alarme
   revient dans les 10 min.

Le code était prêt pour l'essai le 2026-12-08 (f54c0e9) ; l'essai et la correction : § 14.

## 14. Essai de la session maître sur l'émulateur du poste (2026-12-09) et ce qui a changé

Essai de l'APK de debug 0.4.297 (f54c0e9, artefact du run 48190891539), points du § 13.3 :

| Point | Constat de la session maître | Ce que j'en ai fait |
|---|---|---|
| 1. Démarrage | contrôle sur émulateur de la CI vert ; sur l'émulateur du poste, ni plantage ni ANR | rien à faire |
| 2. Alarme posée | conforme : `*walarm*:fr.toolmap.weather.WATCH`, `ELAPSED_WAKEUP`, 10 min après | l'heure demandée change avec le point 3 |
| 3. Sommeil forcé | **non conforme** : batterie débranchée, 3 réveils en 67 min, toutes les 17 min 30 s, au lieu de 10 min au plus | **corrigé** (§ 14.1) |
| 4. Seau « rare » | branché, l'émulateur lève les limites des seaux d'usage (« App Standby Parole ») : sans `dumpsys battery unplug`, « rare » ne change rien. Débranché et en « rare », l'alarme est reportée à 1 h après la mesure ; suite attendue | report voulu (spec § 7.3 : un réveil par heure en « rare ») ; `dumpsys battery unplug` ajouté au § 13.3 (points 3 et 4) et à la spec (§ 11.2) |
| 5. Option B | pas encore à l'écran (P41.3.5) | rien à faire avant P41.3.5 |
| 6. Redémarrage, 7. Positions écoutées | résultats attendus dans un second message de la session maître | à reprendre à réception |

### 14.1 Le point 3 : une mesure toutes les 10 min au plus

- **Cause** (relevé de la session maître dans `dumpsys alarm`, retrouvée dans le code d'Android) : Android donne à une
  alarme inexacte (`setAndAllowWhileIdle`) une fenêtre de 75 % du délai demandé (`AlarmManagerService.maxTriggerTime` :
  demandée à 10 min, fenêtre jusqu'à 17 min 30 s). Depuis Android 12, il la fait partir à la fin de sa fenêtre quand
  rien d'autre ne réveille le téléphone ; avant, au début.
- **Correction** (`AndroidWatchAlarm.triggerFor`, commit 1995a6f, 0.4.298) : depuis Android 12, l'alarme est
  demandée à 10 min / 1,75 = 5 min 42,857 s de la mesure, et sa fenêtre finit à 10 min (à 1 ms près, arrondi par
  défaut). Elle part entre les deux : à la fin en sommeil, plus tôt quand autre chose réveille déjà le téléphone, sans
  coût de plus. Avant Android 12 : demandée à 10 min, comme avant. Toujours sans permission (l'alarme exacte en
  demanderait une, spec § 7.4). `BarometerWatch` garde dans `watch.json` l'heure au plus tard, 10 min après la mesure.
- **Ce que l'émulateur doit montrer** (`dumpsys alarm`, Android 12 et plus) : `whenElapsed` à mesure + 5 min 43 s,
  `maxWhenElapsed` à mesure + 10 min ; batterie débranchée et sommeil forcé, un réveil toutes les 10 min, soit 6 par
  heure au lieu de 3,4.
- **Coût** : celui que la spec a toujours compté (une mesure toutes les 10 min, § 7.1) ; à 17 min 30 s, la veille
  coûtait moins, mais mesurait moins souvent que l'utilisateur l'a choisi, avec un état « Sans mesure » entre deux
  points et, environ une fois sur sept, pas de tendance (fenêtre ]t − 3 h 15 ; t − 3 h] vide).
- **Tests** : `AndroidWatchAlarmTest` (Robolectric, Android 8 et 15), 6 cas : heure demandée selon la version
  d'Android, fin de la fenêtre calculée comme Android, remplacement, annulation, cible. `BarometerWatchTest` est
  inchangé : il compte déjà en heures au plus tard.
- **Spec** : § 5.4, § 7.3 (« Au plus tard 10 min après la mesure »), § 11.2 (`dumpsys battery unplug`). **Plan** :
  critère de P41.3.4, un réveil au plus 10 min après le précédent (15 min au plus dans sa première version).
- Nettoyés en passant : les deux avertissements du compilateur dans les tests (`WeatherBarometerTest`,
  `AndroidWatchAlarmTest`).

### 14.2 Vérifications

`./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : **BUILD SUCCESSFUL en 6 min 53 s**, 2 445 tests, 86 ignorés, 0 échec ; 0.4.297 → 0.4.298 ; `CI=true ./gradlew help` vert.
CI de 1995a6f : verte (run 48284475520), contrôle sur émulateur compris.

### 14.3 À refaire sur l'émulateur du poste

Avec l'APK de debug 0.4.298 (artefact `toolmap-debug-apk` du dernier run vert de la branche) : `dumpsys battery
unplug`, ToolMap ouvert puis en arrière-plan, `dumpsys deviceidle force-idle` pendant 1 h, un réveil toutes les
10 min au plus (`dumpsys alarm` : « Alarm Stats » de `fr.toolmap`, et à chaque tour l'heure demandée et la fin de la
fenêtre) ; puis les points 4, 6 et 7 du § 13.3.

Le code était de nouveau prêt pour l'essai le 2026-12-09 (44ef95a) ; le second essai : § 15.

## 15. Second essai de la session maître (2026-12-09) ; la veille éteinte d'office jusqu'à P41.3.5

Essai de l'APK de debug 0.4.298 (1995a6f, artefact du run 48284475520) sur l'émulateur du poste, Android 16 (API 36),
x86_64, sans fenêtre ; points du § 13.3 :

| Point | Résultat de la session maître |
|---|---|
| 2. Alarme posée | conforme : `*walarm*:fr.toolmap.weather.WATCH`, `ELAPSED_WAKEUP`, demandée à la mesure + 5 min 43 s, fin de fenêtre à la mesure + 10 min (§ 14.1) |
| 3. Sommeil forcé | conforme : batterie débranchée, écran éteint, sommeil forcé de 12:24:44 à 13:26:50, relevé chaque minute ; 6 réveils en 62 min (12:34:01, 12:43:55, 12:53:54, 13:00:38, 13:10:38, 13:20:38), jamais plus de 10 min entre deux (9,90 / 9,99 / 6,72 / 10,00 / 10,00 min ; le 6,72 : une fenêtre de maintenance d'Android avait réveillé le téléphone, l'alarme est partie plus tôt dans sa fenêtre, comme prévu) ; 0.4.297 : un toutes les 17 min 30 s |
| 4. Seau « rare » | conforme : batterie débranchée, alarme reportée par Android à 1 h après le dernier réveil (`app_standby`), réveil à l'heure, alarme reposée et de nouveau reportée (vu jusqu'au réveil sur 0.4.297, sans l'attendre sur 0.4.298) |
| 5. Option B | pas à l'écran avant P41.3.5 |
| 6. Redémarrage | conforme : `adb reboot`, ToolMap jamais ouvert ensuite ; l'alarme est en attente 20 s après le démarrage |
| 7. Positions écoutées | conforme : « Ma position » ▸ Suivi, positions simulées toutes les 2 s, aucune alarme en attente ; « Position en temps réel » coupée, l'alarme revient aussitôt |
| Plantages | ni plantage ni ANR de `fr.toolmap` (journal des plantages, `dropbox`, `logcat`) |

**P41.3.4 passe ✅** (plan) : ses autres critères sont vérifiés (aucune permission nouvelle ; tests de la logique, dont
l'option B). Seule la vérification de l'option B sur l'émulateur (« plus aucune alarme une fois le réglage éteint »)
attend que le réglage soit à l'écran : elle passe dans les critères de P41.3.5.

### 15.1 La veille tourne-t-elle d'office, sans rien à l'écran pour l'arrêter ?

Question de la session maître : « aujourd'hui, sans P41.3.5, la veille tourne-t-elle d'office sur un téléphone qui
installe ta version, sans rien à l'écran pour l'arrêter ? ».

**Oui, jusqu'à 0.4.298.** Sur un téléphone qui a un baromètre, l'alerte de chute de pression et « Mesurer aussi GPS
éteint » sont allumées d'office (Q7 A). Dès la première ouverture de ToolMap, la veille pose son alarme et réveille le
téléphone 2 s toutes les 10 min, tant que ToolMap a été ouvert dans les dernières 48 h ou qu'un de ses services
tourne. Rien à l'écran ne l'arrête avant P41.3.5 : seuls l'arrêtent 48 h sans ouvrir ToolMap, « Forcer l'arrêt » ou la
désinstallation. Deux autres choses, moins coûteuses, tournaient aussi d'office : en mode d'altitude « GPS seulement »,
le capteur de pression pour la météo pendant que des positions sont écoutées ; dans les autres modes, le baromètre
météo, qui reçoit les mesures que l'altitude prend déjà et écrit un point toutes les 5 min dans ses fichiers.

**Ce que j'ai fait** (0.4.299) : tout le baromètre météo reste éteint d'office tant que ses réglages ne sont pas à
l'écran (`WeatherRollout.SETTINGS_ON_SCREEN = false`, dans `:app`) :

- la veille ne pose plus d'alarme, et annule celle qu'une version précédente a posée : au démarrage de ToolMap, à sa
  mise à jour, au démarrage du téléphone, ou quand l'ancienne alarme sonne (`BarometerWatch`, paramètre
  `settingsShown` ; test `no watch while its settings are not on screen, and the alarm of an earlier version is
  cancelled`) ;
- `AltitudeService` ne nourrit plus la météo : en mode « GPS seulement », le capteur de pression ne tourne plus pour
  elle ; dans les autres modes, il tourne pour l'altitude seulement, comme avant P41.3 ; aucun fichier du baromètre
  n'est écrit ;
- les réglages d'office ne changent pas (alerte et veille allumées, Q7 A) et rien d'enregistré ne change : P41.3.5
  passe l'interrupteur à `true` en même temps qu'elle met les lignes des réglages à l'écran, et la veille démarre
  alors comme le prévoit la spec.

À vérifier sur l'émulateur, avec l'APK de debug 0.4.299 installé par-dessus 0.4.298 : plus aucune alarme
`fr.toolmap.weather.WATCH` dans `dumpsys alarm` (annulée à la mise à jour ou au premier démarrage de ToolMap) ; en mode
« GPS seulement », positions écoutées, aucune connexion de `fr.toolmap` au baromètre (`dumpsys sensorservice`) ; rien
d'autre ne change.

La suite : P41.3.5, l'interface fidèle aux aperçus retenus.

Le code était prêt pour l'essai le 2026-12-09 (80fcba6, 0.4.299, CI verte : run 48304308647) ; la suite : § 16.

## 16. Le code de P41.3.5 : l'interface (2026-12-09)

Sur la suite donnée par la session maître : « continue avec P41.3.5 (interface fidèle aux aperçus retenus le
2026-12-08) ». Journal : session 129 (suite) ; plan : P41.3.5 🔄 (code et tests faits ; restent les captures de
l'émulateur et l'option B sur l'émulateur, § 16.3).

**Ce qui se voit désormais**, fidèle aux aperçus retenus :

| Où | Aperçu | Code |
|---|---|---|
| Positionnement ▸ « Pression · 1010 hPa », sous « Caler l'altitude… », sur un téléphone qui a un baromètre ; dessous la tendance (rouge d'erreur au-delà du seuil) ; un appui ouvre l'écran | 01 | `PositionMenuPanel`, `MapScreen`, `MenuRow` (couleur du sous-titre) |
| Écran « Baromètre » : le chiffre et sa pastille, « 24 h \| 3 jours », la courbe et sa bulle au doigt, « Dernière mesure », « Pression mesurée », « Seuil d'alerte » (ouvre Réglages ▸ Alertes), la note | 06, 09, bulle de 07 | `BarometerScreen`, `PressureChart` (`fr.toolmap.weather`), `Screen.BAROMETER` |
| Réglages ▸ Alertes : « Alerte de chute de pression », « Baisse qui déclenche l'alerte » (2 à 6 hPa par 0,5), « Mesurer aussi GPS éteint » ; une ligne grisée sur un téléphone sans baromètre | 12, 13 | `SettingsEntries`, `SettingsRows` (`DisabledSwitchRow`), `SettingsViewModel` (`barometerAvailable`, `openPage`) |

Sous le capot :

- `:core` : `PressureFormat` (§ 6.2 de la spec : niveau de la mer, écart signé, seuil, valeurs de la courbe et de son
  axe, en hPa, mmHg et inHg) ; `WeatherReading` (ce que montrent le panneau et l'écran) ; `PressureCurve` et
  `PressureCurves` (24 h ou 3 jours : échelle, heures, jours, trous, point le plus proche du doigt) ;
  `WeatherMonitor.lastAlertMinute` (la cloche de la courbe).
- `:data` : `WeatherStatus.lastAlertMinute`.
- `:app` : **`WeatherRollout.SETTINGS_ON_SCREEN = true`** : la veille et le baromètre météo tournent de nouveau, avec
  les réglages qui les arrêtent (§ 15.1) ; l'historique est relu quand ToolMap passe à l'écran (`MainActivity`).
- Textes : ceux du § 9.6 de la spec, sauf un (§ 16.2) ; `docs/specs/ui-index.md` à jour (écran `BAROMETER`, ligne
  « Pression » du panneau, lignes des Alertes, retour des Réglages au Baromètre).

**L'alerte elle-même ne se montre pas encore** : elle est calculée et son heure marque la courbe (la cloche), mais ni
notification ni bandeau avant P41.3.6. L'interrupteur « Alerte de chute de pression » règle déjà la veille.

### 16.1 Rendus du code à côté des aperçus retenus

Rendus Robolectric (`BarometerRenderTest`, `-Ptoolmap.renders=<dossier>` ; 411 × 914 dp en xxhdpi, en français), sur
les données des aperçus (la série `const S` de `index.html`). Planches dans `code/`, l'aperçu retenu à gauche ou au-dessus
du rendu :

| Planche | Aperçus | Résultat |
|---|---|---|
| `code/01-panneau.jpg` | 01, clair et sombre | conforme ; la carte du fond est remplacée par un aplat |
| `code/06-ecran-barometre.jpg` | 06 : clair, sombre, mmHg | conforme, à un chiffre près : « 2303 m » au lieu de « 2300 m » (ci-dessous) |
| `code/07-09-bulle-trois-jours.jpg` | la bulle de 07 ; 09 (« 3 jours ») | conforme ; la bulle de nuit suit les couleurs du § 9.3 (pas d'aperçu sombre de la bulle) |
| `code/12-13-reglages-alertes.jpg` | 12 (Q1 A et l'option B), 13 | conforme |
| `code/etats-sans-apercu.jpg` | aucun | § 16.2 |

« 2303 m » vient des données de l'aperçu, pas du code : sa série finit à 1010,41 hPa au niveau de la mer, ses textes
arrondissent (1010 hPa, 2300 m). L'écran recalcule l'altitude de la dernière mesure depuis la pression lue et celle
du niveau de la mer : 763,38 hPa et 1010,41 hPa donnent 2303 m ; 2300 m demanderait 1010,03 hPa. Les tests, dont la
série finit à la pression exacte de 2300 m, lisent « 763,38 hPa à 2300 m ».

### 16.2 Ce qui n'a pas d'aperçu

Fait au plus simple, dans le style des aperçus voisins (spec § 9.2, « Précisé en écrivant le code ») ; à montrer en
aperçu si la session maître ou l'utilisateur veut autre chose :

1. **Écran avant la première mesure** : « Pas encore de mesure » sous « Pression au niveau de la mer », ni boutons ni
   courbe ; restent « Seuil d'alerte » et la note (planche `etats-sans-apercu.jpg`, 1re image).
2. **Avant 3 h de mesures** : la pastille dit « Tendance après 3 h de mesures », sans icône, sur le fond des tuiles ;
   la courbe est là (2e image).
3. **Pastilles hors alerte** (stable, en baisse, en hausse, hausse rapide) : fond des tuiles, icône de la tendance
   (flèche plate, vers le bas, vers le haut) ; seule la baisse rapide est en rouge.
4. **Ligne « Pression » du panneau** sans mesure (« Pression » / « Pas encore de mesure ») et avant 3 h (« Tendance
   après 3 h de mesures ») : textes de la spec (§ 9.1), sans image.
5. **Dernière mesure d'un autre jour** : « 9 déc. 06:30 · au repos » ; sur 3 jours, la bulle d'un autre jour aussi
   (« 8 déc. 21:10 · … »).
6. **La bulle** : sa tendance n'est en rouge clair qu'en baisse rapide ; un second appui au même endroit la retire ;
   un doigt glissé la déplace.
7. **La cloche** marque la dernière alerte seulement, quand elle tombe dans la période montrée.
8. **« Seuil d'alerte »** montre le seuil même quand l'alerte est éteinte.
9. **« Pression mesurée »** ne se montre que si la pression lue et l'altitude de la dernière mesure sont connues.
10. **« 24 h | 3 jours »** revient à « 24 h » à chaque ouverture de l'écran, au retour des Réglages aussi (les écrans
    de ToolMap ne gardent pas leur état quand on en ouvre un autre) ; il garde son choix quand le téléphone tourne.
11. **Retour** : Réglages ouverts par « Seuil d'alerte » s'ouvrent sur « Alertes », et le retour ramène au
    Baromètre ; le retour du Baromètre ramène à la carte (le panneau s'est fermé en l'ouvrant, comme pour « Partage
    de position »).
12. **Réglages en mmHg** (3e image) et **en thème sombre** (4e image) : les lignes existantes, dans ces réglages.
13. **« Pas de mesure entre %1$s et %2$s : Android a mis ToolMap en pause »** (§ 9.6) **n'est pas dans
    l'application** : aucun aperçu ne la place (sous la courbe ? dans la bulle d'un trou ?). La courbe montre le trou
    (plus de 15 min entre deux points) ; le texte attend un aperçu.
14. **TalkBack** lit le chiffre et sa pastille d'un seul tenant, puis la courbe : « Courbe des dernières 24 h :
    1016 hPa au début, 1010 hPa à la fin, au plus bas 1010 hPa, au plus haut 1016 hPa. Alerte à 04:25. »

### 16.3 À essayer sur l'émulateur du poste (critères de P41.3.5)

L'APK de la branche : artefact `toolmap-debug-apk` (APK de debug, 0.4.300) du run CI du commit de cette section ;
`.conception-privee` empêche toute release. Chaque problème vu, par le rapport ou par message : je corrige sur la
branche, puis l'essai se refait.

1. `smoke.sh` : démarrage sans plantage.
2. **Captures à côté des aperçus retenus, en clair et en sombre, en hPa et en mmHg** (Réglages ▸ Affichage ▸ « Thème » ;
   Réglages ▸ Unités ▸ « Unité de pression ») : panneau Positionnement (01), écran « Baromètre » (06, 09), Réglages ▸ Alertes
   (12). L'aperçu 13 ne se voit pas sur l'émulateur, qui a un baromètre (planche `12-13-reglages-alertes.jpg`). Sur un
   historique neuf, l'écran montre d'abord « Pas encore de mesure », puis une courbe qui s'allonge (un point toutes
   les 5 min, position allumée ; toutes les 10 min par la veille) ; la pression de l'émulateur se change par sa
   console (`adb emu sensor set pressure <hPa>`). Une courbe de 24 h comme celle des aperçus attend l'historique
   injecté de P41.3.7 ; d'ici là, les rendus du § 16.1 la montrent.
3. **L'option B** : Réglages ▸ Alertes ▸ « Mesurer aussi GPS éteint » éteint, aucune position écoutée :
   `adb shell dumpsys alarm | grep fr.toolmap.weather.WATCH` ne donne plus rien ; rallumé, l'alarme revient. Même
   chose avec « Alerte de chute de pression » éteinte (les deux lignes dessous disparaissent) puis rallumée.
4. Écran « Baromètre » ▸ « Seuil d'alerte » : Réglages ouverts sur « Alertes » ; retour : le Baromètre ; retour : la
   carte.
5. La veille tourne de nouveau d'office (§ 15.1) : ToolMap ouvert puis en arrière-plan, aucune position écoutée,
   l'alarme `fr.toolmap.weather.WATCH` est en attente (point 2 du § 13.3) ; les autres points du § 13.3 restent
   valables.
6. Rien d'autre ne change : la carte, la boîte GPS (pression mesurée), les autres réglages.

Code prêt pour l'essai : P41.3.5

## 17. Le code de P41.3.6 : la notification et le bandeau de l'alerte (2026-12-09)

Suite de P41.3.5, dans l'ordre donné par la session maître. Journal : session 129 (suite), entrée « [P41.3.6] » ;
plan : P41.3.6 🔄 (code et tests faits ; reste l'essai sur l'émulateur, § 17.3).

**Ce qui se voit désormais**, fidèle aux aperçus retenus :

| Où | Aperçu | Code |
|---|---|---|
| Notification « Pression en baisse rapide » : « −3,2 hPa en 3 h (1014 hPa). Le temps peut se dégrader : c'est une tendance, pas une prévision. », action « Voir la courbe » ; canal « Chute de pression » ; icône de ToolMap ; lisible écran verrouillé ; une seule à la fois | 10 | `AndroidAlertNotifier` (canal `pressure`, numéro 4302) |
| Bandeau sur la carte quand ToolMap est à l'écran : « Pression en baisse rapide », « −3,2 hPa en 3 h (1014 hPa) », « Compris » ; un appui sur le texte ouvre le Baromètre | 11 | `PressureAlertBanner`, `MapAlertBanner` (le bandeau des alertes de suivi, sorti de `FollowHud`), `MapScreen` |
| Un appui sur la notification, ou « Voir la courbe » : l'écran « Baromètre » | 10 | `PressureAlerts.ACTION_OPEN`, `MainActivity` |

Sous le capot :

- `:core` : `AlertEvent.PressureDrop` ; `PressureTendency.level` (le « maintenant » de la tendance : médiane des 15
  dernières minutes).
- `:data` : la pression d'une alerte n'est plus jamais absente (celle du point, sinon la médiane des 15 dernières
  minutes) ; une alerte sans tendance ni pression est un bogue signalé.
- `:app` : `PressureAlerts` remplace l'écouteur vide du service météo (`WeatherModule`) : la notification toujours, le
  bandeau quand ToolMap est à l'écran (`MainActivity.onStart` et `onStop`) ; « Compris » ferme le bandeau et retire la
  notification. Son et vibration selon Réglages ▸ Alertes, motif 0-500-250-500, jamais hors
  `INTERRUPTION_FILTER_ALL`.
- Textes : les 5 du § 9.6 de la spec pour l'alerte (titre, texte, bandeau, action, nom du canal) ;
  `docs/specs/ui-index.md` à jour (G9c, écran `BAROMETER`).

### 17.1 Rendus du code à côté de l'aperçu 11

Rendus Robolectric (`BarometerRenderTest`, comme au § 16.1), sur la capture qui sert de fond à l'aperçu 11 (0.4.293,
boîtes comprises) : le bandeau est dessiné par le code, 8 dp sous la boîte de l'échelle, 12 dp des bords, comme dans
`MapScreen`. Planche `code/11-bandeau.jpg` :

| Image | Aperçu | Résultat |
|---|---|---|
| clair | 11 (retenu) | conforme |
| sombre, mmHg (« −2,4 mmHg en 3 h (760 mmHg) ») | aucun | fond `secondaryContainer` sombre (#0E4F4B, spec § 9.4), texte dans l'unité des réglages |
| bandeau de suivi (« Arrivée ») | 11 (« Actuel ») | inchangé : même code, mêmes mesures |

La notification n'a pas de rendu Robolectric (c'est Android qui la dessine) : les tests vérifient son canal, son
icône, l'absence de catégorie « alarme », ses textes, son action, son intention, sa visibilité, « Ne pas déranger » et
le canal coupé. Son allure se voit sur l'émulateur (§ 17.3) et sur un téléphone (P41.3.8).

### 17.2 Ce qui n'a pas d'aperçu

Fait au plus simple (spec § 9.4, « Précisé en écrivant le code ») ; à montrer en aperçu si la session maître ou
l'utilisateur veut autre chose :

1. **La pression du texte** est celle du point qui a donné l'alerte (sinon la médiane des 15 dernières minutes), dans
   l'unité des réglages au moment de l'alerte.
2. **La notification** montre tout son texte (style « texte long ») ; « Voir la courbe » la retire aussi, comme un
   appui sur elle. Retour depuis le Baromètre ramène à l'écran d'où il a été ouvert : la carte quand ToolMap était
   fermé.
3. **Ni son ni vibration quand Android ne montre pas la notification** (notifications de ToolMap refusées, ou canal
   « Chute de pression » coupé dans les réglages d'Android) : le canal est muet et ToolMap joue lui-même le son et la
   vibration ; sans cette garde, couper le canal laisserait le téléphone vibrer la nuit sans rien montrer. Les alertes
   de proximité et de suivi gardent leur comportement (hors de P41.3.6 ; journal, dette).
4. **« À l'écran »** : ToolMap visible, quel que soit son écran ; le bandeau attend sur la carte. Il reste jusqu'à
   « Compris », même après un appui sur son texte ou sur la notification, et quand ToolMap quitte l'écran puis revient ;
   une nouvelle alerte prend sa place ; il se perd si Android arrête ToolMap (la notification reste).
5. **Sur la carte**, il passe avant les bandeaux de cible et de suivi, et se cache pendant un cadrage (impression,
   zone, croquis), comme eux.
6. **TalkBack** l'annonce sans couper la parole (comme les bandeaux de suivi hors écart de trace) ; son texte a
   l'action « Voir la courbe ».

### 17.3 À essayer sur l'émulateur du poste (critères de P41.3.6)

CI de P41.3.5 (166f93d) : verte (run 48313005599), contrôle sur émulateur compris (APK démarré, sans plantage ni ANR,
moteur natif aux commandes, carte à l'écran). L'APK de la branche : artefact `toolmap-debug-apk` (APK de debug,
0.4.301) du run CI du commit de cette section ; il contient P41.3.5 (§ 16.3) : si l'artefact 0.4.300 a disparu avec
ce push (la CI n'en garde qu'un), l'essai de P41.3.5 se fait avec celui-ci.

1. `smoke.sh` : démarrage sans plantage ; rien d'autre ne change (bandeaux de cible et de suivi compris).
2. **Une baisse** : il faut 3 hPa de moins en 3 h au niveau de la mer. Le plus simple est l'outil d'essai de P41.3.7
   (un historique injecté en quelques secondes), que j'écris maintenant ; sans lui, plus de 3 h d'émulateur.
3. Avec une baisse : une notification « Pression en baisse rapide », une seule (capture du volet, et de l'écran
   verrouillé) ; une autre seulement après une remontée puis une nouvelle baisse (épisodes, spec § 6.3) ; un appui
   ouvre le Baromètre, « Voir la courbe » aussi et la notification part ; ToolMap ouvert : le bandeau (capture à côté
   de l'aperçu 11, clair et sombre, hPa et mmHg) ; « Compris » le ferme et retire la notification ; un appui sur son
   texte ouvre le Baromètre et le bandeau reste.
4. « Ne pas déranger » (`adb shell cmd notification set_dnd priority`, puis `off`) : la notification part, sans son
   ni vibration (`adb shell dumpsys vibrator_manager`).

Code prêt pour l'essai : P41.3.6

## 18. Le code de P41.3.7 : l'outil d'essai et `tools/emulator/baro.sh` (2026-12-09)

Suite de P41.3.6, dans l'ordre donné par la session maître. Journal : session 129 (suite), entrée « [P41.3.7] » ;
plan : P41.3.7 🔄 (fait ; reste son passage sur l'émulateur de la CI, au run du commit de cette section, et sur celui
du poste, § 18.3). Outil de debug seulement : sans aperçu, comme le veut la règle des tâches de debug.

**L'outil d'essai** (APK de debug seulement, `BuildConfig.DEV_TOOLS`) : `adb shell dumpsys activity
fr.toolmap/.MainActivity weather <commande>`, une ligne de réponse en moins de 4 s (détail : spec § 11.2, « Précisé en
écrivant le code ») :

| Commande | Effet |
|---|---|
| `story` | l'histoire des aperçus remplace l'historique, sa fin à l'heure de l'appel : 72 h, 562 points, l'alerte de 04:25 donnée 2 h 05 avant la fin |
| `drop [hPa]`, `rise [hPa]` | les 3 dernières heures refaites pour que la tendance vaille exactement −x ou +x hPa (par défaut le seuil + 1 hPa, et 1 hPa), puis un point maintenant, qui passe par l'alerte comme une vraie mesure |
| `clear`, `status` | historique vide et alerte réarmée ; l'état (points, tendance, alerte armée, notification dans le volet, bandeau, réglages) |
| `unit hpa\|mmhg\|inhg`, `alert on\|off`, `watch on\|off`, `sensor` | l'unité, l'alerte, « Mesurer aussi GPS éteint » ; une lecture du baromètre de l'appareil |

Sous le capot :

- `:core` : `WeatherMonitor.onPoint` et `alertArmed`. `:data` : `PressureHistoryStore.replace`,
  `WeatherService.replaceHistory` (dans la file du service, comme les mesures : l'historique, l'état de l'alerte, puis
  le point), `WeatherStatus.alertArmed`.
- `:app` : `WeatherTrial` (code pur : l'histoire lue, la baisse refaite) ; `WeatherTestTool` ; `MainActivity.dump` ne
  le crée que pour `weather …` et seulement quand `BuildConfig.DEV_TOOLS`.
- L'histoire : `app/src/debug/assets/weather/story.json` (APK de debug seulement), écrit par
  `tools/baro-sim/story_asset.py` à partir des séries de `index.html` : rien n'est recopié à la main.
- `tools/emulator/baro.sh [dossier]` : lancé par `smoke.sh` pour l'APK de debug, donc par la CI à chaque push ; sur le
  poste, seul ou par `smoke.sh`.

### 18.1 Les captures de `baro.sh` et les aperçus à comparer

Dans `<dossier>/barometer/` (artefact `emulator-check` de la CI), avec les textes de chaque écran dans le journal du
job :

| Capture | À comparer avec | Ce qu'elle montre |
|---|---|---|
| `06-barometre-24h.png` | `img/06-barometre-A.png` | l'écran « Baromètre » sur 24 h : 1010 hPa, −4,4 hPa en 3 h, « 763,38 hPa à 2300 m », la cloche |
| `06-barometre-24h-bas.png` (écran court seulement) | le bas de `img/06-barometre-A.png` | le bas de l'écran « Baromètre » : « Pression mesurée », « Seuil d'alerte », la note |
| `07-barometre-bulle.png` | `img/07-barometre-B.png` (la bulle seulement) | le doigt sur la courbe 1 h avant la fin |
| `09-barometre-3-jours.png` | `img/09-trois-jours-Q8.png` | « 3 jours » |
| `01-positionnement.png` | `img/01-panneau-ligne-pression.png` | la ligne « Pression » du panneau « Positionnement » |
| `11-bandeau.png` | `img/11-bandeau.png` | le bandeau sur la carte |
| `10-volet.png`, `10-verrouille.png` | `img/10-notification.png` | la notification dans le volet et sur l'écran verrouillé |
| `10-voir-la-courbe.png` | `img/10-notification.png` (« Voir la courbe ») | l'écran ouvert depuis la notification |
| `12-reglages-alertes.png` (et `-bas` si l'écran est court) | `img/12-reglages-alertes.png` | Réglages ▸ Alertes, ouvert par « Seuil d'alerte » |
| `…-nuit.png`, `…-mmhg.png` (06, 09, 01, 11) | les rendus du code, `code/` (§ 16.1, § 17.1) | le thème sombre et l'unité mmHg, sans aperçu propre |

Différences attendues, qui ne sont pas des défauts : les heures (l'histoire finit à l'heure de l'émulateur, l'aperçu à
06:30 : la cloche ne dit donc pas « 04:25 » mais l'heure de l'émulateur moins 2 h 05), la barre d'état, la taille de
l'écran et la carte sous le bandeau (sans fonds de carte sur l'émulateur de la CI).

### 18.2 Choix faits (outil de debug, sans aperçu)

1. **La pression du dernier point** : 763,38 hPa mesurés à 2300 m, soit 1010,07 hPa au niveau de la mer, pour que
   l'écran lise « 763,38 hPa à 2300 m » comme l'aperçu 06 (le dernier point de la série de l'aperçu, 1010,41 hPa,
   donnerait 2303 m) ; la tendance reste −4,4 hPa en 3 h.
2. **Une baisse injectée** n'est simulée qu'en amont : les 3 dernières heures sont refaites (un point toutes les
   5 min, de la pression de départ à celle d'arrivée), puis un point « maintenant » passe par le même chemin qu'une
   mesure. La notification, le bandeau, les épisodes, le son et la vibration sont donc ceux du vrai code.
3. **L'historique de l'appareil** est remplacé, puis laissé vide à la fin (l'émulateur du poste perd le sien : c'est
   un émulateur d'essai) ; l'unité, l'alerte, la veille, le thème, la langue et « Ne pas déranger » sont remis par
   défaut, même quand le script échoue.
4. **La veille est arrêtée pendant les captures** (sinon un point réel toutes les 10 min se mêlerait à l'histoire),
   rallumée pour les réglages ; la position n'est jamais allumée.
5. **ToolMap en français pour l'essai** (`cmd locale set-app-locales fr.toolmap --user 0 --locales fr-FR`) :
   l'émulateur de la CI est en anglais, ses nombres le seraient (« 46.50000 ») ; la langue est rendue au système à la
   fin. Sans effet avant Android 13 (les nombres suivent alors l'appareil).
6. **Bloquant** : plantage, ANR, écran de rapport de plantage, ToolMap qui quitte l'écran, histoire non posée, écran
   « Baromètre » absent, alerte qui ne se comporte pas (pas de notification ni de bandeau après une baisse, deux dans
   un épisode, pas retirés par « Compris »). **Signalé seulement** (avertissement dans le journal) : les valeurs lues
   à l'écran, l'alarme de la veille, les appuis dans le volet et sur l'écran verrouillé, qui dépendent de la version
   d'Android.
7. **Essai à blanc** : faute d'émulateur dans la session cloud, `baro.sh` a tourné contre un faux `adb` (état de
   l'outil simulé, écran fictif) : déroulé complet, chemin d'échec (« Compris » sans effet : échec clair, réglages
   remis) et APK sans outil (passé). Son premier vrai passage est la CI de ce commit : environ 5 min de plus au job
   (≈ 38 min sur les 45 permises).

### 18.3 À essayer sur l'émulateur du poste (critères de P41.3.5 à P41.3.7)

CI de P41.3.6 (b800e22) : verte (run 48319231995), contrôle sur émulateur compris (APK de release et de debug
démarrés, sans plantage ni ANR, moteur natif aux commandes, carte à l'écran). L'APK de la branche : artefact
`toolmap-debug-apk` (APK de debug, 0.4.302) du run CI du commit de cette section ; il contient P41.3.5 et P41.3.6.

1. `bash tools/emulator/branch-check.sh apk claude/laughing-babbage-4z941r <dossier>`, puis `start` et `smoke <APK>
   <sortie>` : `smoke.sh` lance désormais `baro.sh` pour l'APK de debug ; `<sortie>/barometer/result.txt` dit « OK:
   <n> screens of the barometer taken in barometer/, the alert checked (<n> warnings) » (15 captures sur un écran
   comme celui des aperçus, 17 sur l'écran court de la CI), le journal donne les textes de chaque écran et les
   avertissements. Seul, ToolMap de debug installé et démarré : `bash tools/emulator/baro.sh <sortie>`.
2. Comparer les captures aux aperçus retenus (§ 18.1).
3. Ce que `baro.sh` vérifie seul, des critères de P41.3.6 (§ 17.3) : notification et bandeau après une baisse, une
   seule par épisode, une autre après une remontée et une nouvelle baisse, « Compris » qui retire les deux ;
   signalés : « Voir la courbe » qui ouvre le Baromètre et retire la notification, le bandeau qui reste. Restent à
   l'œil : l'allure de la notification (captures du volet et de l'écran verrouillé), le son et la vibration en « Ne
   pas déranger » (la ligne du vibreur est au journal), et pour P41.3.5 (§ 16.3) les gestes sur la courbe (la bulle
   est capturée, le glissé non).
4. L'unité du baromètre virtuel : le journal dit ce que ToolMap lit après `adb emu sensor set pressure 763.38` (« Read
   by ToolMap: weather sensor hpa=… ») ; 763.38 attendu (confirmé sur l'émulateur de la CI, § 18.4).

### 18.4 Premier passage sur l'émulateur de la CI (f30b7b3, 2026-12-09)

CI de f30b7b3 : **verte** (run 48327871403), job de 35 min 19 s (contrôle sur émulateur : 16 min 17 s, dont 3 min 25 s
pour `baro.sh`, lancé après les 101 écrans de l'« Opération ») ; « OK: 16 screens of the barometer taken in
barometer/, the alert checked (1 warnings) ». Les captures sont dans l'artefact `emulator-check` du run
(`barometer/`) ; la session cloud n'en lit que les textes, au journal du job.

1. **Baromètre virtuel** : après `adb emu sensor set pressure 763.38`, ToolMap lit 763,38 (« moved=no ») : l'unité est
   l'hectopascal (question de la spec § 11.2, close). Avant l'histoire, la veille avait déjà écrit 2 points, à 6 min
   d'écart (15:07, 15:13) : elle tourne d'office sur l'émulateur, à la cadence prévue.
2. **L'histoire** : 562 points. L'écran « Baromètre » lit « 1010 hPa », « −4,4 hPa en 3 h · baisse rapide »,
   « Dernière mesure · 15:17 · au repos », « Pression mesurée · 763,38 hPa à 2300 m » ; la courbe est décrite
   « 1017 hPa au début, 1010 hPa à la fin, au plus bas 1010 hPa, au plus haut 1017 hPa. Alerte à 13:12. » (2 h 05
   avant la fin) ; « 3 jours » : de 1020 à 1010 hPa, au plus haut 1021 hPa. En mmHg : « 758 mmHg », « −3,3 mmHg en
   3 h », « 572,58 mmHg à 2300 m ». Le panneau « Positionnement » : « Pression · 1010 hPa », « Baisse rapide :
   −4,4 hPa en 3 h ».
3. **L'alerte** : une remontée réarme ; une baisse de 4 hPa alerte : notification sur le canal `pressure`, numéro
   4302, importance haute ; bandeau « Pression en baisse rapide », « −4,0 hPa en 3 h (1012 hPa) », « Compris » (en
   mmHg : « −3,0 mmHg en 3 h (759 mmHg) »). La même baisse ne réalerte pas ; « Compris » retire le bandeau et la
   notification ; après une remontée, une nouvelle baisse réalerte ; « Voir la courbe », dans le volet, ouvre le
   Baromètre (« Alerte à 15:19 ») et retire la notification, le bandeau reste. Le volet montre « Pression en baisse
   rapide », le texte long et « Voir la courbe ».
4. **Vibration** : deux vibrations de 1,25 s (le motif 0-500-250-500), aux deux baisses faites hors « Ne pas
   déranger » (15:18:47 et 15:19:23) ; aucune à la troisième, faite en « Ne pas déranger », dont la notification est
   pourtant posée : « jamais hors `INTERRUPTION_FILTER_ALL` » (spec § 9.4) tient sur l'émulateur.
5. **Alarme de la veille** : posée veille allumée ; retirée quand « Mesurer aussi GPS éteint », puis l'alerte,
   s'éteignent ; reposée quand ils se rallument (option B).
6. **Le seul avertissement** : « Seuil d'alerte » absent de la première capture. L'émulateur de la CI a un écran de
   320 × 640 dp à 160 dpi (les aperçus : 411 × 914 dp) : l'écran « Baromètre » défile, et sa dernière ligne était sous
   le bas de l'écran. Ce n'est pas un défaut de ToolMap, mais `baro.sh` le gérait mal : l'appui sur « Seuil
   d'alerte », plus loin, n'avait réussi que parce que le dernier point d'une baisse injectée n'a pas de pression
   mesurée, ce qui raccourcit l'écran. Corrigé au commit suivant : sur un écran court, `baro.sh` prend aussi le bas de
   l'écran (`06-barometre-24h-bas.png`), y cherche les valeurs, et fait défiler l'écran avant d'appuyer sur « Seuil
   d'alerte » ; Réglages ▸ Alertes défilait déjà (`12-reglages-alertes-bas.png`). Sur la CI : 17 captures désormais ;
   sur un écran comme celui des aperçus : 15.

### 18.5 Second passage sur l'émulateur de la CI (c8ce878, 2026-12-09)

CI de c8ce878 : **verte** (run 48336481286, job de 32 min 34 s) ; « OK: 17 screens of the barometer taken in
barometer/, the alert checked (0 warnings) ». Sur l'écran court de la CI, `06-barometre-24h-bas.png` montre le bas de
l'écran « Baromètre » (« Dernière mesure · 15:55 · au repos », « 763,38 hPa à 2300 m », « Seuil d'alerte », « 3 hPa en
3 h », « Une tendance, pas une prévision… ») ; l'appui sur « Seuil d'alerte » ouvre Réglages ▸ Alertes
(`12-reglages-alertes.png` et `-bas`). Le reste comme au § 18.4 : « 1010 hPa », « −4,4 hPa en 3 h · baisse rapide »,
l'alerte (notification, bandeau « −4,0 hPa en 3 h (1012 hPa) », une par épisode, « Compris », « Voir la courbe »),
deux vibrations hors « Ne pas déranger » et aucune dedans, l'alarme de la veille selon l'option B.

## 19. Essai de P41.3.5 par la session maître (2026-12-09) ; « en mouvement, sans position » au retour sur la carte

Essai sur l'émulateur du poste : APK de debug 0.4.300 (166f93d), Android 16, ToolMap en français, 26 min.

### 19.1 Résultats

- **Interface : aucun défaut.** Les écrans 01, 06, 09 et 12 sont fidèles aux aperçus retenus : clair et sombre, hPa et
  mmHg, « Pas encore de mesure » avant la 1re mesure, bulle, description pour TalkBack.
- Deux différences, pas comptées comme défauts et laissées telles quelles : dans Réglages ▸ Alertes, « Une mesure de
  2 s toutes les 10 min : moins de 1 % de batterie par jour » ne se coupe pas au même mot que dans l'aperçu (la
  coupure suit la largeur de l'écran et la police du téléphone) ; sur « 3 jours », pas d'étiquette « 6 déc. » quand le
  premier jour, partiel, ne fait que 7 h : un jour s'écrit après la ligne de son minuit (spec § 9.2), et ce jour-là
  n'en a pas dans la fenêtre.
- Points 2 à 6 du § 16.3 : conformes. Captures à côté des aperçus ; option B (veille éteinte et aucune position
  écoutée : alarme annulée ; veille rallumée : alarme revenue ; alerte éteinte : les deux lignes dessous et l'alarme
  disparaissent, puis reviennent) ; « Seuil d'alerte » ouvre Réglages sur « Alertes », un retour ramène au Baromètre,
  un second à la carte ; veille d'office : alarme en attente dans 4 min 52 s, fenêtre jusqu'à 9 min 09 s ; rien
  d'autre ne change : la boîte GPS touchée montre « 875,50 hPa ↑ 1199 m » (« 655,55 mmHg » en mmHg) ; aucun plantage,
  ANR, ni entrée `data_app_crash`, `anr` ou `native_crash`.
- Point 1 : `smoke.sh` n'a pas tourné sur le poste (la garde mémoire du poste l'a retenu, puis abandonné) ; il a
  tourné sur la CI (§ 18.4, § 18.5).

### 19.2 Le point de logique : « en mouvement, sans position » pour un téléphone immobile

**Ce qui a été vu** : émulateur immobile, position allumée sur la carte, pression du capteur passée de 875,5 à
874,0 hPa à 16:27. ToolMap cesse d'écouter les positions dès que les Réglages ou le Baromètre couvrent la carte
(retrait à 16:29:12, retour à 16:33:28 sur la carte, nouveau retrait à 16:33:34). Au retour sur la carte, un point est
pris aussitôt, avant toute position : « 16:33 · en mouvement, sans position », « 874,00 hPa à 1220 m » (1206 m
avant) ; la courbe et le chiffre restent à 1012 hPa.

**La cause** : `WeatherBarometer.onPressure` compte les 3 min « aucune position reçue » du § 4.3 depuis la dernière
position, jamais depuis la reprise de l'écoute ; une mesure de la veille oublie même la dernière position. Après plus
de 3 min loin de la carte (Baromètre, Réglages, une autre application, écran éteint), ou après une mesure de la
veille, la première lecture du capteur, avant qu'une position ait pu venir, met l'état « aveugle », et prend un point
s'il en est dû un (5 min après le précédent).

**Ce que ça coûte** :

1. un libellé faux : « en mouvement, sans position » pour un téléphone qui n'a pas bougé ;
2. le repos rompu : « aveugle » efface l'altitude du repos ; les positions suivantes donnent « en marche » pendant
   3 min (le repos en demande 3 min), puis le repos repart de l'altitude du moment. Le changement de pression entre la
   dernière mesure d'avant la pause (mesure continue, ou de la veille au repos) et la reprise du repos va dans
   l'altitude, pas dans la météo : pour une baisse de 4 hPa en 3 h, jusqu'à ≈ 0,3 hPa perdus à chaque retour (10 min
   de pause sans mesure de la veille, puis 3 min « en marche »). Qui revient sur la carte tous les quarts d'heure en
   perdrait jusqu'à près de la moitié : une baisse de 4 hPa en 3 h pourrait n'en montrer que 2, sous le seuil de
   3 hPa.

**Dans cet essai, la baisse serait partie dans l'altitude même sans ce défaut** : 1,5 hPa d'un coup est un « saut de
pression » (§ 4.3 : plus de 1 hPa en 10 min, une voiture, une télécabine, un ascenseur ; la météo ne va jamais si
vite, 4 hPa en 3 h font 0,22 hPa en 10 min). Le repos s'arrête 3 min, le changement va dans l'altitude, puis le repos
reprend à la nouvelle altitude : c'est le point « au repos » de 16:38 (872,00 hPa à 1237 m, 1012 hPa), conforme, comme
l'a noté la session maître. Sur l'émulateur, une baisse de météo se fait par petits pas (0,3 hPa toutes les 3 min au
plus) ou avec l'histoire de P41.3.7 (`weather drop`).

### 19.3 Correction proposée

1. **Les 3 min « sans position » comptent depuis la reprise de l'écoute.** `WeatherFeed.onStart` donne au baromètre
   météo l'heure de la reprise (l'horloge du service d'altitude). Jusqu'à la première position, ou jusqu'à 3 min sans
   aucune : ni état, ni référence, ni point ; le filtre ne fait que suivre la pression (sa pression au niveau de la
   mer gardée, comme « aveugle », sans le dire). La première position décide (point 2) ; s'il n'en vient aucune en
   3 min (tunnel, pas de signal), « aveugle », comme aujourd'hui. De même au premier lancement.
2. **Le repos continue après une pause au même endroit.** À la première position après la reprise, le repos continue,
   avec la même altitude de repos, si : (a) il durait avant la pause (ni mesure de la veille « porté » ou « saut », ni
   trou de plus de 30 min : § 4.2 inchangé) ; (b) la position est à moins de max(30 m, 2 × précision) de la dernière
   position du repos, gardée à part pour cela ; (c) la pression n'a pas sauté depuis la dernière mesure d'avant la
   reprise (la règle de la veille : plus de 1 hPa par tranche de 10 min, 1 hPa au moins). Le changement de pression de
   la pause va alors dans la météo, comme avec les mesures de la veille au repos ; les positions suivantes gardent le
   repos tant qu'elles restent dans le rayon, puis la règle habituelle (3 min de positions) reprend. Sinon : « en
   marche », comme aujourd'hui.

La dernière position du repos se garde avec le repos dans `state.json` (§ 5.3 : `noBackupFilesDir`, jamais sauvegardé
ni envoyé) : un retour sur la carte après une nuit sous la tente, quand Android a fini le processus entre deux mesures
de la veille, continue le repos lui aussi.

**Rien de visible ne change, sinon l'état juste** : aucun texte nouveau ni changé (les trois états et leurs libellés
sont ceux des aperçus retenus) ; au retour sur la carte, le point dit « au repos » (ou « en marche ») au lieu de « en
mouvement, sans position », et la baisse de la pause reste dans la courbe. Pas d'aperçu, à mon sens ; la session
principale en décide.

**Prototype** (machine de build, pas poussé : « ne pousse rien qui change l'application ») :
`WeatherBarometer.onListening`, la dernière position du repos, `onPressure` et `onFix`, ≈ 70 lignes ; 8 tests nouveaux
(`WeatherBarometerPauseTest`), verts :

1. au retour sur la carte, les premières lectures attendent une position : aucun point, pas « aveugle » ;
2. le cas de l'essai avec une baisse lente : 0,3 hPa pendant 4 min loin de la carte ; « au repos » dès la première
   position, et la pression au niveau de la mer 0,3 hPa plus bas, à 0,05 hPa près ;
3. 1,5 hPa d'un coup pendant la pause : « en marche », le changement dans l'altitude (§ 4.3 inchangé), de nouveau au
   repos 3 min plus tard ;
4. retour 200 m plus loin : « en marche » ;
5. une mesure de la veille qui a vu le téléphone porté pendant la pause : « en marche » ;
6. 30 min sur un autre écran, la veille mesurant au repos toutes les 10 min, la météo en baisse de 0,6 hPa : repos
   continu, les 0,6 hPa dans la météo ;
7. aucune position pendant 3 min après le lancement : un seul point, « aveugle », à 3 min ;
8. tunnel pendant l'écoute : « aveugle » après 3 min, comme avant.

Tous les tests de `:core` restent verts (1 421), ceux de la simulation (§ 6.4) compris.

**Le code, en une tâche, avant P41.3.8** (l'essai sur téléphone) : le prototype ; `WeatherFeed.onStart(timeMillis)`
(l'horloge de `AltitudeService`) et `WeatherMonitor.onListening` ; la dernière position du repos dans
`WeatherSnapshot` et `state.json` ; `weather status` (outil de debug) dit aussi l'état du dernier point (`state=`),
pour le lire sans l'écran ; spec § 4.3 (« Reprise de l'écoute ») et § 5.3.

**Essai sur l'émulateur du poste, une fois codé** : position allumée sur la carte, immobile 4 min au moins ; ouvrir le
Baromètre 4 min et, pendant ce temps, baisser le baromètre virtuel de 0,3 hPa (`adb emu sensor set pressure …`) ;
revenir sur la carte : à la première position, « au repos » (`weather status` : `state=rest`), puis, au bout de
10 min, `level=` 0,3 hPa plus bas.

### 19.4 Le code de la correction (2026-12-09)

Acceptée par la session principale le 2026-12-09, sans aperçu : aucun texte ni écran ne change, sinon l'état juste.
Poussée avec la fusion de `conception/groupes-hierarchiques`, dans la même poussée.

**Ce qui est poussé** :

- **Fusion 8d3b597** de `conception/groupes-hierarchiques` (bb88484), sans conflit : les 80 images aux cartes IGN de
  la clé `ign_scan_ws` retirées par 8554efb ne reviennent pas (aucune dans l'arbre ni sur le disque) ; les 45 fichiers
  de bb88484 (images de cartes IGN intégrées aux pages, remplacées ou masquées) gardent la version de la branche de
  conception, comme `docs/previews/p41-captures/README.md`. Les 24 images de ce dossier, jamais passées par la branche
  de conception, regardées une à une sur une planche : toutes sur OpenStreetMap ; `index.html` n'intègre aucune image.
- **La correction** (03ecd3b, 0.4.303) : `WeatherBarometer.onListening` et la dernière position du repos (`:core`),
  gardée dans `state.json` (`restLatitude`, `restLongitude`) ; `WeatherMonitor.onListening` ;
  `WeatherFeed.onStart(timeMillis)` avec l'horloge d'`AltitudeService`, que `WeatherService` passe au baromètre par sa
  file d'événements (`:data`) ; `weather status` dit l'état du dernier point (`state=rest`, `walk`, `blind` ; outil de
  debug). Spec § 4.3 (« Reprise de l'écoute »), § 5.3, § 10, § 11.2.

**Tests** : les 8 de `WeatherBarometerPauseTest` du § 19.3, plus deux : un processus repris de `state.json` pendant la
pause continue le repos ; un état écrit par une version d'avant, sans la position du repos, donne « en marche » au
retour, comme avant. `WeatherServiceTest` : au retour sur la carte après 4 min, le repos continue et la baisse de
0,3 hPa reste dans la courbe. `AltitudeServiceTest` : l'heure du démarrage du capteur vient de l'horloge du service.
`WeatherTestToolTest` : `state=rest` après l'histoire. Les tests du baromètre de `:core` et de `:data` sont verts
(`WeatherBarometerPauseTest` 10, `WeatherBarometerTest` 16, `WeatherServiceTest` 9, `BarometerWatchTest` 8,
`AltitudeServiceTest` 19) ; le build complet (`./gradlew check assembleDebug`, 0.4.303) l'est aussi : 2 535 tests,
aucun échec (`:core` 1 423, `:data` 430, `:app` 638, `:engine` 10, `:p2p` 34).

**CI** : run 48348360219 de 03ecd3b, vert en 37 min : compilation, tests, puis contrôle sur émulateur (API 34) :
ToolMap lancé, ni plantage ni ANR, moteur natif aux commandes ; `baro.sh` : 17 écrans du baromètre pris, l'alerte
vérifiée, aucun avertissement. Avant l'histoire, `weather status` donne `state=rest` sur l'émulateur immobile
(2 points). L'APK de debug 0.4.303 est l'artefact `toolmap-debug-apk` de ce run (aucune release :
`.conception-privee`).

**Une limite, à voir sur téléphone (P41.3.8)** : une première position imprécise (plus de 50 m) après la pause donne
« en marche », comme toute position imprécise aujourd'hui (le repos repart après elle, § 4.3) ; sur l'émulateur, les
positions sont précises à quelques mètres. Si le téléphone donne souvent une première position imprécise au retour sur
la carte, attendre la première position précise (dans la limite des 3 min) serait la suite naturelle.

**À essayer sur l'émulateur du poste** : le § 18.3, puis la reprise de l'écoute (spec § 11.2) : position allumée sur
la carte, immobile 4 min au moins ; le Baromètre ouvert 4 min, le baromètre virtuel baissé de 0,3 hPa pendant ce
temps ; au retour sur la carte, aucun point avant la première position, puis « au repos » (`weather status` :
`state=rest`) ; au bout de 10 min, `level=` plus bas d'environ 0,3 hPa (0,35 hPa vers 1200 m).

Code prêt pour l'essai : P41.3.7 et la correction du § 19.3 (03ecd3b)

## 20. Essai de 03ecd3b par la session principale (2026-12-13) ; deux défauts corrigés

Essai de 0.4.303 sur l'émulateur du poste, demandé au § 19.4. La session principale demande de corriger deux défauts
sur cette branche, et rien d'autre en code de l'application avant son ordre.

### 20.1 Résultats

- **Conforme** : le § 19.3 (aucun point avant la première position au retour sur la carte, puis `state=rest`, jamais
  « en mouvement, sans position ») ; la bulle et le glissé de la courbe (aperçu 07) ; le texte de la notification
  (aperçu 10, canal `pressure`, visibilité publique) ; le bandeau de la carte. Aucun plantage ni ANR.
- **Pas essayé sur cet émulateur** : l'écran verrouillé (pas de verrouillage), le dépliage de la notification avec
  « Voir la courbe », le son et la vibration : sur téléphone (P41.3.8).
- **Deux défauts** : la pression au niveau de la mer qui baisse sans raison (§ 20.2) ; `baro.sh` qui échoue sous Git
  Bash (§ 20.3).

### 20.2 Défaut 1 : `level=` qui baisse de 5,76 hPa par point, capteur et position constants

**L'essai** : baromètre virtuel à 875,50 hPa, position fixe à 1200 m toutes les 2 s, téléphone immobile. `weather
status` donne 1016,28 hPa (02:25, « en marche »), 1010,52 (02:30, « au repos »), 1004,76 (02:35 ; le capteur baissé de
0,3 hPa entre-temps), puis 1004,59, 1004,50 et 1004,48. Le 9 décembre, même signature : 1016,78, 1010,77, 1004,76. La
position dit 1200 m, ToolMap affiche « alt. 1149 m · GPS + baromètre », puis 1148 et 1147 m, et l'écran « Baromètre »
« 875,25 hPa à 1146 m ». La piste de la session principale : une boucle entre l'altitude du baromètre et la pression
au niveau de la mer.

**La cause**, trouvée dans le code et reproduite sur la JVM avant toute correction :

- `level=` n'est pas la pression du dernier point : c'est la médiane des points des 15 dernières minutes
  (`PressureTendency.level`, le « maintenant » de la tendance). Les points valaient 1016,28 hPa (02:25), puis 1004,76
  (02:30), puis environ 1004,41 (02:35 : 0,3 hPa de moins au capteur font 0,34 hPa au niveau de la mer). La médiane
  d'un point est ce point (1016,28) ; celle de deux, leur moyenne (1010,52) ; celle de trois, la valeur du milieu
  (1004,76). Il n'y a donc eu qu'un saut, de −11,52 hPa, vu en deux moitiés ; les valeurs suivantes sont la baisse de
  0,3 hPa du capteur, vue à travers la médiane.
- Ce saut : le premier point se prenait à la première position, avec l'étalonnage d'avant, 1016,28 hPa, pris à la
  place et sous la pression d'avant de l'émulateur (à 875,50 hPa, il fait 1240 m). L'altitude du GPS, 1200 m au-dessus
  de l'ellipsoïde, soit 1146 m au-dessus de la mer une fois l'ondulation du géoïde retirée (environ 54 m, déduits des
  valeurs de l'essai), donne 1004,76 hPa : 11,5 hPa d'écart, plus de 4 écarts types, la référence est rejetée. Au 5ᵉ
  rejet de suite, 8 s plus tard à une position toutes les 2 s, le filtre repart de la référence
  (`BarometricAltimeter`, comme le filtre de l'altitude) : 1004,76 hPa, que le repos tient ensuite. Le 9 décembre,
  même chose avec un étalonnage d'avant à 1016,78 hPa.
- Reproduit sur la JVM avec l'état d'avant à 1016,28 hPa, 875,50 hPa et 1146,4 m constants, une position toutes les
  2 s : premier point à 1016,28 hPa, « en marche », à la première position ; le filtre à 1004,757 hPa à 9 s ; les
  points suivants à 1004,757, « au repos ». Les médianes donnent exactement 1016,28, 1010,52 et 1004,76.
- Pas de boucle entre l'altitude et le niveau. Le baromètre météo reçoit l'altitude du GPS (`AltitudeService.enrich`,
  avant tout mélange avec le baromètre), et la référence « repos » est sa propre altitude au début du repos.
  L'altitude affichée vient du filtre de l'altitude, séparé : 1149 m, puis 1148, 1147 et 1146 m, c'est ce filtre qui
  rejoint les 1146 m du GPS (d'où « 875,25 hPa à 1146 m »).

**La correction** (logique seulement, aucun texte ni écran ne change) : à la reprise de l'écoute (retour sur la carte,
écran rallumé, lancement), le premier point attend que l'état soit connu : au repos (continué dès la première
position, § 19.3, ou établi par 3 min de positions), aveugle (3 min sans position), ou décidé par une position 3 min
après la première (en marche). Les lectures du capteur entre-temps nourrissent le filtre sans faire de point. Un
étalonnage venu d'ailleurs est ainsi renversé avant le premier point (en 10 s ici), et un téléphone immobile n'a plus
de point « en marche » au début. Avec l'essai : premier point à 3 min, « au repos », à 1004,76 hPa, et `level=`
immobile. Les 3 min se comptent sur les positions : une lecture du capteur qui arriverait juste avant la position de
la 3ᵉ minute ne prend pas le point « en marche ». Spec § 4.3 (« Premier point après la reprise »), § 5.1, § 11.2
(`level=` y est expliqué).

**Tests** : `WeatherBarometerStartTest` (5, nouveaux). L'essai de la session principale : état d'avant à 1016,28 hPa,
puis 875,50 hPa et 1146,4 m constants, une position toutes les 2 s, 16 min ; « en marche » 3 min, puis « au repos » ;
premier point à 3 min, au repos, puis 3 points en tout ; les points et `level=` restent dans 0,1 hPa, à 1004,76 hPa à
0,05 près. Les autres : l'étalonnage d'ailleurs renversé avant le premier point ; le relief 30 m au-dessus du GPS,
sans effet sur la courbe ; un téléphone qui marche dès le début (premier point à 3 min, en marche) ; aucune position
(aveugle à 3 min, comme avant). Adaptés à la règle : trois tests du retour sur la carte quand le repos ne continue pas
(`WeatherBarometerPauseTest` : plus de point « en marche » à la première position, le premier 3 min plus tard), trois
de `WeatherServiceTest` (premier point de la mesure continue à 3 min, puis toutes les 5 min).

### 20.3 Défaut 2 : `baro.sh` sous Git Bash

**Cause** (de la session principale) : `adb shell uiautomator dump /sdcard/…` sans `MSYS_NO_PATHCONV` ; Git Bash
réécrit le chemin en « C:/Program Files/Git/sdcard/… », `ui.xml` fait 0 octet et `baro.sh` conclut que l'écran
« Baromètre » n'est pas là. Même appel dans `operation-screens.sh` et `smoke.sh`.

**Correction** : `export MSYS_NO_PATHCONV=1` en tête des trois scripts, comme `operation-release.sh` et
`brouter-setup.sh`. Les arguments restent alors tels qu'écrits, y compris les chemins locaux que reçoit `adb`, un
programme Windows : ceux-là passent par `winpath` (`cygpath -w`, comme dans `brouter-setup.sh`), l'APK installé par
`smoke.sh` et les `ui.xml` rapatriés. Rien ne change sous Linux (CI) : pas de `cygpath`, les chemins restent tels
quels.

### 20.4 Ce qui est poussé

- **Les scripts** (2dd880f, `[P41.3.7]`, sans changement de version : les scripts ne sont pas dans l'APK) :
  `baro.sh`, `smoke.sh`, `operation-screens.sh`.
- **Le baromètre** (18f47ff, `[P41.3.2]`, 0.4.304) : `WeatherBarometer` (le premier point après la reprise de
  l'écoute), `WeatherBarometerStartTest`, les tests adaptés, la spec, le journal, le plan et ce rapport.
- **Tests** : ceux du baromètre de `:core`, `:data` et `:app` sont verts (`:core` 85 dont `WeatherBarometerStartTest`
  5 et `WeatherBarometerPauseTest` 10, `:data` 47 dont `WeatherServiceTest` 9, `:app` 42) ; build complet
  (`./gradlew check assembleDebug`) vert : 2 540 tests, 0 échec, 105 ignorés ; 0.4.303 → 0.4.304, moteur natif
  compris ; `CI=true ./gradlew help` vert.

**CI** : run 49056327128 de 18f47ff, vert en 31 min : compilation, tests, puis contrôle sur émulateur (API 34) :
ToolMap lancé (APK de release, puis de debug), ni plantage ni ANR, moteur natif aux commandes ; `baro.sh` : 17 écrans
du baromètre pris, l'alerte vérifiée, aucun avertissement. Avant l'histoire, `weather status` donne 2 points,
`state=rest`, `level=1016.79`, comme au run de 03ecd3b ; le premier 4 min après le lancement de l'APK de debug (au
run de 03ecd3b : 1 min 30 après) : il attend que l'état soit connu. « Opération, bout en bout » (run 49056327139) :
vert, 101 écrans. L'APK de debug 0.4.304 est l'artefact `toolmap-debug-apk` du run 49056327128 (aucune release :
`.conception-privee`).

**À essayer sur l'émulateur du poste** : baromètre virtuel constant (875,50 hPa), position constante (1200 m, toutes
les 2 s), téléphone immobile, même après un état pris ailleurs : le premier point 3 min après la première position,
« au repos » (`state=rest`), aucun point « en marche » ; `level=` ne bouge pas de plus de 0,1 hPa en 10 min. Puis
`bash tools/emulator/baro.sh` sous Git Bash, et le § 18.3.

Code prêt pour l'essai : les deux corrections du § 20 (18f47ff)

## 21. Essai de 18f47ff par la session principale (2026-12-13) : conforme

### 21.1 Résultats

- **Conforme**, sur l'émulateur du poste, 18f47ff (0.4.304) : `smoke.sh` passe en entier sous Git Bash (§ 20.3).
  Avec un étalonnage venu d'ailleurs (1016,78 hPa), le premier point vient environ 3 min après la reprise, au repos,
  à 1004,76 hPa ; `level=` reste immobile tant que le capteur et la position sont constants ; il baisse de 0,26 hPa
  après une baisse lue du capteur de 0,25 hPa, et les points d'environ 0,3 hPa. Ni point « en marche », ni point
  avant la première position, ni plantage, ni ANR. La bulle et la notification sont conformes aux aperçus.
- **Un écart, sans gravité** : `baro.sh` a pris 15 écrans du baromètre sur le poste, sans avertissement, contre 17 sur
  la CI (§ 20.4).
- **Reste** : l'essai sur un vrai téléphone (P41.3.8).

### 21.2 15 écrans au lieu de 17 : d'où vient l'écart

Ce n'est un défaut ni de ToolMap ni du compte. Deux captures ne se prennent que sur un écran court, quand la première
capture ne montre pas tout : `06-barometre-24h-bas.png` quand « Seuil d'alerte » n'est pas sur la première capture de
l'écran « Baromètre », `12-reglages-alertes-bas.png` quand « Mesurer aussi GPS éteint » n'est pas sur celle de
Réglages ▸ Alertes. L'émulateur de la CI a un écran de 320 × 640 dp : il faut les deux, d'où 17. Celui du poste a
411 × 914 dp, comme les aperçus : tout tient sans défiler, d'où 15. C'était annoncé au § 18.4 (« sur la CI : 17
captures désormais ; sur un écran comme celui des aperçus : 15 ») ; l'essai à blanc du § 18, avec un faux `adb` et un
écran de 1080 × 2400 px à 420 dpi, en prenait aussi 15.

Un défaut du script empêchait pourtant de le prouver par le seul compte : l'écran « 3 jours » de nuit
(`09-barometre-3-jours-nuit.png`) manquait sans avertissement quand l'appui sur « 3 jours » échouait. « 15 écrans,
0 avertissement » pouvait donc aussi vouloir dire un bas d'écran pris et cet écran-là manquant. Corrigé dans
`tools/emulator/baro.sh` seulement (`[skip ci]`) :

- « 3 jours » introuvable de nuit : un avertissement, comme pour les autres écrans qui peuvent manquer (07, 10) ;
- le résultat nomme les bas d'écran qui n'ont pas servi : « OK: 15 screens of the barometer taken in barometer/ (not
  needed, the screen shows it all: 06-barometre-24h-bas 12-reglages-alertes-bas), the alert checked (0 warnings). »

Vérifié : `bash -n` ; essai à blanc avec le faux `adb` du § 18 : écran de 1080 × 2400 px, 15 écrans et les deux bas
d'écran nommés ; écran court, 16 écrans et un nommé (ce faux `adb` montre tout Réglages ▸ Alertes après un
défilement) ; « 3 jours » retiré de la fenêtre de nuit, 14 écrans et un avertissement. La CI fera tourner le script à
la prochaine poussée de code.

Pour le vérifier sur le poste sans rien relancer : le dossier `barometer/` du dernier `smoke.sh` n'a ni
`06-barometre-24h-bas.png` ni `12-reglages-alertes-bas.png`, et il a `09-barometre-3-jours-nuit.png`.

### 21.3 Statut

P41.3.5, P41.3.6 et P41.3.7 passent à ✅ dans `docs/PLAN.md` : leurs critères sont tenus (§ 18.4, § 18.5, § 19.1,
§ 20, ci-dessus) ; P41.3.2 l'était déjà, avec ses corrections (§ 19.4, § 20.2). Ce qui reste (l'écran verrouillé, le
son, la vibration ressentie, le coût de la veille sur deux nuits) se fait sur un téléphone (P41.3.8), avec l'APK de
debug de 18f47ff (0.4.304) : l'artefact `toolmap-debug-apk` du run 49056327128 tant qu'il existe (chaque run de CI,
de toute branche, efface les plus anciens), sinon un build de la branche à 18f47ff.

Code prêt pour l'essai : P41.3.8 sur téléphone, avec l'APK de debug de 18f47ff (0.4.304)

## 22. Version d'essai 0.4.1200 : numéro de notification et « Nouveautés » (2026-12-14)

La session principale a réuni les neuf branches P41 dans une version d'essai (0.4.1200, cette branche à 18f47ff) et
relevé deux points.

### 22.1 Numéro de la notification

Dans la version d'essai, la baisse de pression et l'heure de demi-tour de la sortie prenaient le même numéro de
notification, 4302 : l'une aurait remplacé l'autre (corrigé là-bas). Dans cette branche, la notification de baisse
passe sous **l'étiquette `fr.toolmap.pressure`, numéro 5302**. Android distingue une notification par son étiquette et
son numéro : sous une étiquette à elle, aucune notification d'une autre fonction ne peut la remplacer, quel que soit
son numéro, ni elle en remplacer une autre. Le numéro 5302 est en plus hors de toutes les plages relevées dans les
branches : 4100 (notification des services), 4200 à 4455 (SOS), 4300 à 4312 (alertes de la trace, de la sortie, du
partage), 4400 à 4655 (proximité), 4700 à 4955, 0x7031 à 0x7033 (mises à jour). Ce qui suit : `clearPressureDrop`
(« Compris »), `weather status` (outil de debug) et `baro.sh`. Aucun texte ni écran ne change. Test ajouté
(`AndroidAlertNotifierTest`) : une baisse, une arrivée et deux notifications d'une autre fonction sous 5302 et 4302,
sans étiquette, restent quatre ; « Compris » ne retire que la baisse.

### 22.2 Nouveautés

Quatre lignes, au format de `docs/specs/app-update.md` § 3.5 (branche `claude/eager-fermi-sh7zkz`), pour
`app/src/main/assets/nouveautes.md` que la version d'essai réunit (pas créé ici) :

```markdown
- ⛅ Courbe de la pression sur 24 h : « Pression » dans « Ma position »
- 🔔 Alerte quand la pression chute vite : le temps peut se dégrader
- 🔔 Seuil de l'alerte de pression à régler dans Réglages ▸ Alertes
- 🌡️ La courbe continue GPS éteint, à couper dans Réglages ▸ Alertes
```

- Ce que chaque ligne dit : l'écran « Baromètre » (24 h et 3 jours), ouvert par la ligne « Pression » du panneau
  Positionnement, sur un téléphone avec baromètre (aperçus 01, 06, 09) ; l'alerte de chute rapide, allumée au départ
  (notification et bandeau, aperçus 10 et 11) ; son seuil (aperçu 12) ; la veille GPS éteint, « Mesurer aussi GPS
  éteint », allumée au départ (option B, aperçu 13).
- 66, 63, 62 et 63 caractères après l'émoji ; ni point final, ni nom de tâche ou de fichier.
- **Émojis** : le baromètre est un sujet nouveau, hors de la liste fermée ; chaque ligne prend l'émoji de ce qui
  change (⛅ la pression et le temps, 🔔 l'alerte, 🌡️ la mesure). Aucun des trois n'est encore dans la liste de
  `WhatsNewFileTest` : vérifiés dans `emoji-test.txt` 15.1 d'Unicode, ⛅ E0.6, 🔔 E0.6, 🌡️ E0.7, tous sous
  l'Emoji 5.0 qu'Android 8 affiche ; à ajouter à la liste avec les lignes.

### 22.3 Ce qui est poussé

- **Le commit `[P41.3.6]`** (6b17af4, 0.4.305) : `AndroidAlertNotifier` (étiquette et numéro), `WeatherTestTool`,
  `baro.sh`, `AndroidAlertNotifierTest`, la spec § 9.4, le journal et ce rapport.
- **Un test instable corrigé**, sans lien avec le baromètre : `MeasureViewModelTest` a échoué au premier build
  complet, parce qu'il vérifiait que l'outil de mesure était fermé dès la route rangée, alors que `save()` range,
  prévient, puis ferme. Il attend désormais la fermeture ; rien ne change dans l'application.
- **Tests** : `./gradlew check assembleDebug` vert, 2 541 tests, 0 échec, 105 ignorés ; 0.4.304 → 0.4.305, moteur
  natif compris ; `CI=true ./gradlew help` vert.

**CI** : run 49324200947 de 6b17af4, vert en 33 min : compilation, tests, puis contrôle sur émulateur (API 34) :
ToolMap lancé (APK de release, puis de debug), ni plantage ni ANR, moteur natif aux commandes ; `baro.sh` : 17 écrans
du baromètre, l'alerte vérifiée, aucun avertissement. Le volet d'Android montre la notification sous la nouvelle clé :
`id=5302 tag=fr.toolmap.pressure`, canal `pressure`. « Opération, bout en bout » (run 49324200924) : vert. L'APK de
debug 0.4.305 a été envoyé en artefact, mais un run d'une autre branche, parti pendant ce temps, l'a déjà effacé
(chaque run efface les plus anciens) : pour l'essayer, un build de la branche à 6b17af4.

Code prêt pour l'essai : le numéro de notification du § 22.1 (6b17af4)

## 23. Thème sombre et police 1,3 : écrans du baromètre vérifiés (2026-12-14)

La session principale a trouvé, dans la version d'essai, des écrans illisibles sur un téléphone en thème sombre (fonds
clairs écrits en dur sous un texte qui suit le thème) et un bouton coupé à cause d'une police agrandie. Elle a demandé
de rendre chacun de mes écrans en sombre et à une échelle de police de 1,3, de corriger ce qui est illisible ou coupé
en gardant l'aperçu validé, et de dessiner ce qui demande un vrai choix de couleur.

### 23.1 Comment

`BarometerRenderTest` (Robolectric, 411 × 914 dp, xxhdpi, rendu natif) prend une échelle de police (`LocalDensity`) ;
quatorze rendus de plus, en sombre à 1,3 (et trois en clair à 1,3) : écran « Baromètre » en hPa et mmHg, « 3 jours »,
bulle sous le doigt, écran vide, panneau Positionnement (ligne « Pression »), Réglages ▸ Alertes avec et sans
baromètre, bandeau d'alerte sur la carte en hPa et mmHg, et le cadre GPS à trois lignes de la carte avec la ligne du
baromètre (nouveau rendu : `MapInfoBoxes`, « ± » appuyé). Les rendus ne tournent qu'avec `-Ptoolmap.renders=<dossier>`
(sautés en CI). Le contraste de chaque texte a été **mesuré sur les pixels** des rendus (couleur du fond et du texte
relevées, formule de WCAG 2.1), et les couleurs écrites en dur du code relues une à une.

### 23.2 Écrans vérifiés : rien d'illisible, rien de coupé

| Écran, sombre à police 1,3 | Ce qui est écrit en dur | Contraste le plus bas mesuré |
|---|---|---|
| Baromètre (06), 24 h et 3 jours (09), hPa et mmHg | courbe : grille, axe, bande « 3 h » et sa légende, un jeu par thème | 7,2:1 (pastille « baisse rapide » : texte `onErrorContainer` sur `errorContainer`) ; légende « 3 h » 7,6:1 ; axes 8,2:1 |
| Bulle sous le doigt (07) | fond clair voulu en sombre (bulle inversée, aperçu 07 sombre), texte foncé, « −4,3 hPa en 3 h » rouge | 5,2:1 (rouge `#B3261E` sur `#DDE7EA`) ; en clair 7,1:1 |
| Écran vide (« Pas encore de mesure ») | rien | 8,2:1 |
| Panneau Positionnement, ligne « Pression » (01) | rien : couleurs du thème | « Baisse rapide » 9,6:1 |
| Réglages ▸ Alertes, avec baromètre (12) | rien | 8,2:1 |
| Bandeau d'alerte sur la carte (11), hPa et mmHg | rien : `secondaryContainer` du thème | « Compris » 5,6:1, 2e ligne 7,5:1 |
| Cadre GPS à trois lignes + ligne du baromètre | rien | 8,2:1 en sombre, 6,3:1 en clair à 1,3 |

- **Aucun fond clair écrit en dur sous un texte qui suit le thème**, ni l'inverse : les couleurs écrites en dur de
  `PressureChart` vont toujours par paires choisies selon le thème (`panel.luminance()`), et la pastille, le bandeau,
  la ligne du panneau et le cadre GPS ne prennent que des couleurs du thème.
- **Aucun texte coupé** à 1,3 : la valeur et la pastille tiennent sur une ligne (« −3,3 mmHg en 3 h · baisse rapide »
  compris), les sous-titres passent à la ligne, le bandeau garde « Compris » entier, le cadre GPS s'élargit
  (« 572,58 mmHg ↑ 2300 m »).
- Hors de mes écrans, vu au passage dans le rendu du panneau Positionnement à 1,3 : les boutons « La carte suit » se
  coupent en « Bouss… » et « Explor… ». Ce n'est pas du code de cette branche ; à signaler à la session de la mise en
  page commune.

### 23.3 Corrigé

Rien : aucun écran du baromètre n'était illisible ni coupé ; aucun code de l'application ne change (pas de nouvelle
version). Seul `BarometerRenderTest` gagne l'échelle de police et les rendus ci-dessus.

### 23.4 À choisir : la ligne grisée sans baromètre (question Q9)

Sur un téléphone sans baromètre, la ligne « Alerte de chute de pression » est grisée à 38 % (aperçu 13, validé, codé
tel quel) : son explication « Ce téléphone n'a pas de baromètre » tombe à **2,3:1** en sombre comme en clair, sous
AA. Les règles d'accessibilité ne demandent pas de contraste à une commande inactive, mais la raison est la seule chose
que la ligne apprend : c'est un choix pour l'utilisateur, dessiné sans coder. Image `img/15-sombre-ligne-grisee.png`,
page `sombre.html` (rendus de l'application, retouchés seulement en retirant l'opacité des parties dites lisibles) :
**A** rien ne change ; **B (recommandé)** l'explication en couleur normale, titre et interrupteur grisés (6,5:1 en
clair, 8,0:1 en sombre) ; **C** seul l'interrupteur grisé. Le changement de B ou C tient dans `DisabledSwitchRow`,
utilisé seulement par cette ligne.

### 23.5 Ce qui est poussé

`BarometerRenderTest` (échelle de police, quatorze rendus de plus, cadre GPS), Q9, l'image 15, `sombre.html` et ce
paragraphe, en un commit `[skip ci]` : aucun fichier de l'application ne change, et les rendus sont sautés en CI ;
compilés et lancés ici (`./gradlew :app:testDebugUnitTest --tests '*BarometerRenderTest*' -Ptoolmap.renders=…`,
vert). La place des panneaux sous la barre des menus n'est pas touchée.

(Question Q9 posée ; réponse et code au § 24.)

## 24. Q9 : variante C codée, la ligne sans baromètre lisible (2026-12-14)

Réponse de l'utilisateur (8e page, transmise par la session principale), mot pour mot : « Baromètre 9. ligne grisée
sans baromètre : c, interrupteur seul grisé ». Ce n'était pas ma recommandation (B) ; c'est la variante C de l'image
15 qui est codée.

- **Ce qui change** : `DisabledSwitchRow` (`settings/SettingsRows.kt`), qui ne sert qu'à cette ligne : l'icône, le
  titre « Alerte de chute de pression » et l'explication « Ce téléphone n'a pas de baromètre » dans leurs couleurs
  normales du thème, en clair comme en sombre ; seul l'interrupteur, éteint, reste à 38 %. La ligne reste désactivée
  pour TalkBack et au toucher (`toggleable(enabled = false)`), et les deux lignes qui dépendent de l'alerte ne se
  montrent toujours pas. Aucun texte ne change.
- **Contrastes** (mesurés sur les rendus) : titre 16,8:1 en clair, 12,8:1 en sombre ; explication 6,5:1 et 8,0:1.
- **Fidèle à l'aperçu** : les rendus de l'application après le code (clair à police 1,0, sombre à 1,3) sont
  identiques à la variante C de l'image 15, au pixel près (aucun pixel ne diffère de plus de 6 niveaux, sur 288 522
  et 367 434). Image `img/16-variante-C-apercu-et-code.png` : à gauche l'aperçu validé, à droite l'application.
- **Docs** : spec § 8 (sans baromètre) et § 11, `ui-index.md` (Réglages ▸ Alertes), Q9 et sa
  réponse dans `questions.md`, journal.
- **Tests** : `SettingsScreenTest` (la ligne sans baromètre reste désactivée, sa raison affichée) inchangé et vert ;
  `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : vert en 5 min 19 s, 2 555 tests, 0 échec,
  119 ignorés ; 0.4.305 → **0.4.306**, moteur natif compris ; `CI=true ./gradlew help` vert.

**CI** : run 49388474408 de 50dea634, vert en 31 min : compilation, tests, puis contrôle sur émulateur (API 34) :
ToolMap lancé (APK de release, puis de debug), ni plantage ni ANR, moteur natif aux commandes ; `baro.sh` : 17 écrans
du baromètre, l'alerte vérifiée, aucun avertissement. L'émulateur a un baromètre : la ligne sans baromètre ne s'y
montre pas ; elle se vérifie par les rendus ci-dessus (image 16) et `SettingsScreenTest`.

(Code prêt pour l'essai à 50dea634 ; essai au § 25.)

## 25. Essai de 50dea634 par la session principale (2026-12-14) : conforme

Essai sur l'émulateur de 0.4.306, en clair, en sombre et à une police de 1,3 : conforme, aucun plantage, rien à
corriger. Couvert : la ligne « Pression », les courbes sur 24 h et sur 3 jours, et le cadre GPS entier. Dans cette
branche, les trois lignes de pression de Réglages ▸ Alertes viennent après « Écart toléré », parce que « Heure de
demi-tour » n'y est pas ; l'ordre choisi par l'utilisateur (demi-tour d'abord) est tenu par la version d'essai. Il ne
reste que l'essai sur le téléphone de l'utilisateur (P41.3.8).

Code prêt pour l'essai : P41.3.8, sur le téléphone de l'utilisateur (50dea634)
