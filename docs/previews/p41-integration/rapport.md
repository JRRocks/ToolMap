# P41 · Version d'essai pour le téléphone : rapport

Branche `claude/determined-bell-eysbyw`, partie de `conception/groupes-hierarchiques`. Demande de l'utilisateur à la
session maître, le 2026-12-14 : « Me coder des versions testable sur mon propre téléphone, même si des
questions/changement sont à venir ». Une seule version d'essai qui réunit le dernier commit vert en CI des neuf branches
de codage P41, refaite à la demande (« Refais la version d'essai »), numéros 0.4.1200 et suivants.

## 1. Ce que contient la version 0.4.1200

Base : `conception/groupes-hierarchiques` à `1e9b68a3` (0.4.293). La branche distante de cette session, créée au sommet
de `main` (`588cf9c`, images de cartes IGN de la clé `ign_scan_ws` retirées, documents seulement), a été reprise par
une fusion (`46ca077c`) pour pousser sans forcer.

Fusionnés dans cet ordre (merge, jamais de rebase), chacun à son dernier commit vert en CI :

| Fonction | Branche | Commit | Version de la branche | Run CI vert |
|---|---|---|---|---|
| Soleil, ombre du relief, vue d'ici | `claude/loving-wright-hqyz7u` | `9320541f` | 0.4.620 | 637 |
| Couverture mobile, zones de quiétude (avec la brique d'horizon du relief) | `claude/epic-cannon-mlnbm6` | `29bd25f1` | 0.4.526 | 650 |
| Pente, avalanche, zone et saison | `claude/modest-albattani-z1ltvt` | `b0f70763` | 0.4.438 | 648 |
| Baromètre | `claude/laughing-babbage-4z941r` | `18f47ff9` | 0.4.304 | 490 |
| Demi-tour, même chemin, veilleur | `claude/charming-albattani-nkz5by` | `661964d1` | 0.4.714 | 646 |
| SMS, position reçue, radios LoRa | `claude/sleepy-edison-ss1iyy` | `0ff400d6` | 0.4.819 | 633 |
| Photos des waypoints | `claude/brave-lamport-0fusmm` | `fe2cd5d0` | 0.4.919 | 642 |
| Mode nuit rouge, tuto guidé | `claude/amazing-wright-zbaqpk` | `d1044c66` | 0.4.1005 | 620 |
| Mise à jour, APK plus léger | `claude/eager-fermi-sh7zkz` | `c55aec51` | 0.4.1111 | 649 |

La couverture, la pente, la sortie et la mise à jour ont été fusionnées une première fois à un commit vert plus ancien
(`3a35287c`, `3b3b43fe`, `af24ed02`, `327926b2`), puis remises à jour pendant la réunion, la couverture deux fois
(`3e3299e2`, puis `29bd25f1`, son rapport seul).

Pas pris, faute de run vert : les derniers commits du baromètre (`6ca357f3`, `a263b24a` : rapport et script d'essai
`tools/emulator/baro.sh`), de la sortie (`bc1f263c`, rapport) et du sans réseau (`3a974827`, rapport), tous en
`[skip ci]`, qui ne touchent pas au code de l'application ; celui de la couverture, `aa431881` (corrections de
l'essai de la session maître), avait son run en cours au dernier build. La prochaine version d'essai les reprendra.
Jamais `claude/peaceful-brahmagupta-xv1a4h`.

## 2. Pour l'installer (session maître)

- APK : l'APK de debug du run vert 652 (artefact `toolmap-debug-apk` n° 16768292649,
  `https://github.com/JRRocks/ToolMap/actions/runs/49310682022/artifacts/16768292649`, connecté à GitHub ; zip qui
  contient `ToolMap-debug-0.4.1200.apk`), identifiant `fr.toolmap`, numéro de build 401200, signé par la CI avec la clé
  de publication (`app/build.gradle.kts`, type `debug`, ADR-047 ; étape « Show the signer of the APKs » du run) : il
  s'installe par-dessus la 0.4.292 du téléphone, données gardées. Aucune release : le marqueur `.conception-privee` est
  gardé à la racine, la CI ne publie rien.
- L'étape « Delete old artifacts » de chaque run de la CI, toutes branches, efface les artefacts `toolmap-debug-apk`,
  `reports` et `emulator-check` des autres runs du dépôt (seul le dernier reste, `docs/specs/release.md` § 1) : le run
  653 de la couverture, en cours quand ce rapport est écrit, effacera celui du run 652 en arrivant à cette étape. Le
  télécharger tout de suite ; sinon, le repli du point suivant.
- Le repli de `tools/emulator/branch-check.sh` (compiler la branche dans un `git worktree` du poste) bute sur le
  fichier au nom invalide sous Windows du § 5.1, tant qu'il est dans la branche des photos des waypoints.
- La prochaine version publique devra porter un numéro plus haut que la version d'essai installée pour être proposée
  par la mise à jour (déjà dit à l'utilisateur par la session maître).

## 3. Ce que la réunion a demandé

Règle suivie : les deux fonctions entières, aucun comportement validé retiré ni changé.

### 3.1 Moteur natif (Rust)

Tous les modules réunis dans `engine/src/main/rust/src/lib.rs` : `blend`, `coverage`, `mask`, `paint`, `relief`,
`risk`, `simplify`, `terrain`, `tile_png`, `view`, avec leurs points d'entrée JNI. Version de la porte : la plus haute,
`ABI_VERSION = 4` (couverture ; la pente était à 3, le relief à 2, les autres à 1), la même dans `lib.rs` et dans
`NativeBridge.ABI_VERSION`. Parité au bit près vérifiée (§ 6).

### 3.2 Carte, calques et tuiles

- `BlendRecipe` : les champs des deux côtés (19, celui des réglages des calques de données en dernier).
- `TileSource` : `hasServer` faux pour une carte locale, calculée (`toolmap-computed:`, pente), tirée d'une autre carte
  ou de données (`toolmap-data:`, couverture).
- `StackToStyle.desired` : le risque d'avalanche et la saison (pente), la génération des données (couverture), le
  négatif du mode nuit rouge (interface), dans un seul appel.
- `TileInterceptor` et `TileModule` : les tuiles de données, du relief, des massifs, des bulletins et des zones.
- Catalogue des cartes : un seul groupe « Données ouvertes » pour les calques de données et les cartes calculées
  (question 1, § 4).
- `MapScreen` : les conditions d'affichage de chaque branche réunies (outils de dessin, de mesure, du relief, de
  l'impression, de la zone, photo de direction, page des données…) ; les bandeaux du haut (mise à jour, partage,
  pression, cible, suivi, bulletin) dans la colonne des panneaux de la mise en page commune, l'un sous l'autre.

### 3.3 Alertes et notifications

`AlertEngine` : l'entrée dans une zone de quiétude (couverture) et la baisse de pression (baromètre).
`AndroidAlertNotifier` : les fonctions des deux branches ; la sortie et le baromètre prenaient tous deux le numéro de
notification 4302 (heure de demi-tour, baisse de pression) : l'heure de demi-tour prend 4304, sinon l'une aurait
remplacé l'autre.

### 3.4 Réglages

`SettingsViewModel` reçoit les bulletins (pente) et le baromètre ; `AppSettings` garde les réglages de l'avalanche et
de la sortie. Ordre de la page « Alertes » : question 2, § 4.

### 3.5 Menus, écrans, démarrage

- Menu « Position » : « Revenir par le même chemin » (sortie) sous l'enregistreur, « Pression » (baromètre) sous
  « Baromètre », la ligne de la sortie sous « Partage de position » (son choix 7 B) : chacune à la place que lui donne
  sa branche, aucune ne prend celle d'une autre.
- `MainActivity` : les écrans des bulletins, du baromètre, de « Partager ma position », des nouveautés et des textes de
  la mise à jour ; les valeurs fournies aux écrans (jour, allure de marche, cibles du tuto) ; un seul `onStop` qui fait
  le travail des deux.
- Fenêtre « Nouveau waypoint » : le pré-remplissage d'une position reçue (sans réseau) et les photos (photos des
  waypoints).
- `ToolMapApp` : tous les démarrages (baromètre, allure, demi-tour, sortie, veilleur, nettoyage des photos).

### 3.6 Fenêtres et mode nuit rouge

Le mode nuit rouge exige que chaque fenêtre passe par les enveloppes de `ui/theme`, qui y posent le filtre rouge
(`WindowWrappersTest`). Douze fichiers des autres branches ouvraient leurs fenêtres avec les fonctions de Material ou
de Compose (13 imports relevés par le test) ; elles passent par les enveloppes :

- feuilles du bas (`ModalBottomSheet`) et dialogue nu (`Dialog`) : rien ne change à l'écran hors du filtre rouge ;
  l'enveloppe de la feuille transmet aussi la forme, l'élévation, le voile et les marges, aux valeurs par défaut de
  Material, que règle la feuille de la position reçue (sans réseau) ;
- dialogues (`AlertDialog`) et menus déroulants (`DropdownMenu`) : leurs enveloppes, celles de toute l'application
  depuis P29.10, leur donnent aussi le style « Crête » (blanc des panneaux le jour, sans teinte d'élévation). Fenêtres
  concernées : dialogue de la saison et menu des conditions d'affichage (pente), dialogue de l'heure de demi-tour,
  menus du veilleur et des feuilles de la sortie (sortie) : à comparer à leurs aperçus par les deux sessions (§ 5.5).

### 3.7 Divers

- `Sun.kt`, écrit des deux côtés (relief, sortie) : la version du relief (ADR-191) ; les tests de la sortie passent
  dans `SunSortieTest`, et `ReturnLimit` lit `SunDay.Polar`.
- Tests construits avant qu'une autre branche ajoute un paramètre : le dessin reçoit les zones de quiétude et l'allure
  de marche, les réglages les bulletins et le baromètre. Le même test instable des écrans d'opération, réparé de deux
  façons par la pente et par la couverture, garde les deux réparations. Le test du groupe « Données ouvertes » attend
  aussi le risque d'avalanche.
- Documents : les entrées de journal, lignes du plan, ADR (plages distinctes) et spécifications des deux côtés ;
  dans `docs/specs/ui-index.md`, une ligne changée par deux branches garde les deux changements.

### 3.8 Défauts de la seule réunion, corrigés ici

1. L'écran de la carte dépassait les 64 Ko de code d'une méthode de la JVM (« Method too large », compilation
   impossible) : ses quatre plus grands blocs (bandeau du haut, menus et panneaux, outils, fenêtres) passent par deux
   petites fonctions (`Part`, `BoxPart`) qui les composent chacun dans une méthode à lui. Rien ne change à l'écran.
2. Numéro de notification 4302 pris deux fois (§ 3.3).
3. Deux `onStop` dans `MainActivity` (§ 3.5).
4. Fenêtres hors du filtre rouge du mode nuit (§ 3.6).
5. Tests à compléter (§ 3.7).

## 4. Questions pour l'utilisateur

La version d'essai n'attend pas les réponses : elle suit à chaque fois le choix recommandé.

**Question 1 : l'en-tête du groupe « Données ouvertes » dans « Cartes disponibles ».** Les calques de données
(couverture : réseau mobile, zones de quiétude) et les cartes calculées sur le téléphone (pente : risque
d'avalanche) sont dans un seul groupe « Données ouvertes », comme le veulent les deux branches (question 21 a des
couches, question 20 A de la pente). Mais chaque aperçu écrit son en-tête autrement.
1. (recommandé, dans la version d'essai) Deux lignes sous le titre, celles de l'aperçu de la pente : « ANFR · ARCEP ·
   Biodiv'Sports · Météo-France · relief Mapzen », puis « dessinées par ToolMap » : elles nomment les sources de toutes
   les couches du groupe.
2. Une ligne, celle de l'aperçu des couches : « ANFR · ARCEP · Biodiv'Sports · dessinées par ToolMap » (sans
   Météo-France ni Mapzen, dont se sert le risque d'avalanche).

Les textes de l'autre choix restent dans `strings.xml` (`am_group_data_credit` des couches, `am_group_open_data` de la
pente, même titre que `am_group_data`) : inutilisés, lint le signale en avertissement ; à retirer après la réponse.

**Question 2 : l'ordre de « Réglages ▸ Alertes ».** Les aperçus du baromètre (`docs/previews/p41-barometre/img/
12-reglages-alertes.png`) et de la sortie (`docs/previews/p41-sortie/img/09a-reglages-coupee.png`) placent chacun leurs
lignes juste sous « Écart toléré ».
1. (recommandé, dans la version d'essai) « Heure de demi-tour » (et « Rentrer avant » quand elle est allumée) d'abord,
   puis « Alerte de chute de pression », « Baisse qui déclenche l'alerte », « Mesurer aussi GPS éteint », puis
   « Vibration » et « Son » : les alertes de la sortie restent près de celles du trajet.
2. Les trois lignes de la pression d'abord, puis « Heure de demi-tour » et « Rentrer avant ».

## 5. À transmettre aux sessions

Défauts venus d'une seule branche, non corrigés ici, et travail qui revient à une session.

1. **Photos des waypoints** (`claude/brave-lamport-0fusmm`, commit `bcda10a1` [P41.14.5]) : un fichier à la racine du
   dépôt, nommé `` ebp)(\\.tmp)?""")|X| ``, ne contient qu'une ligne de Kotlin (`private val SAFE_NAME = …`) : une
   sortie égarée. Son nom contient `"`, `?` et `|`, interdits sous Windows : un checkout de la branche, ou de la
   version d'essai, échoue sur le poste (`git worktree add` de `branch-check.sh`). À retirer dans la branche ; la
   version d'essai suivante le perdra avec la fusion.
2. **SMS, position reçue, radios LoRa** (`claude/sleepy-edison-ss1iyy`, commit `91645187` [P41.9.3]) : « Partager »
   a quitté la rangée d'icônes du point central (`CenterPointTest`), mais la ligne G12 de `docs/specs/ui-index.md`
   dit toujours « Copier · Partager · Ouvrir avec ».
3. **Légende des calques** (couverture, pente, relief) : la légende validée (aperçu `15-legende` des couches, note 9)
   a aussi les sections « Ombre du soleil » (relief) et « Risque d'avalanche » (pente), et le bandeau du risque cède la
   place à la légende quand la pastille « Légende » est à l'écran (réponse 19 a ; spec de la pente § 5.12, des couches
   § 3.6). Aucune branche ne l'a codé : celle des couches ne connaît que le réseau et les zones de quiétude
   (`DataSet`), celle de la pente n'a pas la pastille (son commentaire : « not in this branch yet »), alors que son
   P41.1.7.4.3 est marqué ✅ avec « caché quand la pastille « Légende » est là ». Dans la version d'essai, avec le
   risque et un calque de la couverture à l'écran, le bandeau du risque et la pastille se montrent tous les deux : le
   bandeau est gardé pour que le bulletin reste joignable. À coder par la session des couches avec la pente et le
   relief : les deux sections et le bandeau caché quand la pastille est là.
4. **Nouveautés** : `app/src/main/assets/nouveautes.md` n'a que les lignes de la mise à jour (2026-12-13). La règle
   (la session qui fait un changement visible y écrit sa ligne, `docs/specs/app-update.md` § 3.5) est venue avec cette
   branche : les huit autres n'ont pas encore écrit les leurs, la version d'essai n'en invente aucune.
5. **Dialogues et menus de la pente et de la sortie en style « Crête »** (§ 3.6) : à comparer à leurs aperçus validés.

## 6. Vérifications

En local (session cloud, sans émulateur) :

- `./gradlew :core:compileTestKotlin :data:compileDebugUnitTestKotlin :p2p:compileDebugUnitTestKotlin
  :engine:compileDebugUnitTestKotlin :app:compileDebugUnitTestKotlin --continue` : rouge d'abord (« Method too large »
  pour `MapScreen`, tests à compléter), vert après les corrections du § 3.8.
- `./gradlew spotlessApply`, seul.
- `./gradlew check assembleDebug --continue` : rouge sur deux tests du cœur, `DataLayersTest` (groupe « Données
  ouvertes ») et `WindowWrappersTest` (fenêtres hors du rouge), tout le reste vert ; corrigés (§ 3.6, § 3.7).
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : **vert** en 7 min. Tests : `:core` 1891
  (4 sautés), `:app` 1008 (270 rendus d'aperçus sautés sans `-Ptoolmap.renders`), `:data` 557, `:p2p` 35, `:engine` 24
  dont `EngineParityTest` 16, `RiskParityTest` 3 et `TerrainParityTest` 5 (parité au bit près avec le code Kotlin),
  `cargoTest` 29 ; aucun échec ; lint vert (avertissements seulement, dont les deux textes inutilisés de la question 1) ;
  APK `ToolMap-debug-0.4.1200.apk`, « version 0.4.1200 enregistrée ».
- `CI=true ./gradlew help` : vert (les sources correspondent à `version.properties`).

Sur GitHub :

- Commit `4dd89d50` poussé sur `claude/determined-bell-eysbyw` ; run « CI » n° 652 (49310682022) **vert** : style,
  lint, tests, APK de debug et de release, puis contrôle sur émulateur (API 34, `tools/emulator/smoke.sh`) de l'APK de
  release puis de debug : démarrés devant, sans plantage ni ANR, moteur natif aux commandes (`abi=4`, x86_64) ; textes
  à l'écran : carte, barre du bas, accueil du tuto guidé (« Bienvenue dans ToolMap », six étapes), point central,
  écran du partage, feuille « Position reçue » ouverte par un lien `geo:` ; moteur mesuré contre le code Kotlin (gain
  de 1,0 à 31 selon l'étape, la vue d'ici à 0,9) ; marques de « Soleil et vue » sur la carte ; « OK: 101 screens of the
  « Opération » mode » ; « OK: 17 screens of the barometer taken in barometer/, the alert checked (0 warnings) ».
  Aucune release publiée (`.conception-privee`).
- Les deux flux de données de la couverture se sont lancés au premier push de la branche (leurs fichiers y sont
  nouveaux) : « Données ANFR » n° 12 arrêté au bout de ses 30 min, pendant le téléchargement de l'observatoire de
  l'ANFR (passé en 22 min sur la branche de la couverture le 13/12), « Données ARCEP » n° 7 en cours. Ils ne servent pas
  à l'APK de la version d'essai.
- Après le dernier build, `aa431881` de la couverture (corrections de l'essai) est devenu vert (run 651) : la prochaine
  version d'essai le prendra, avec les commits `[skip ci]` du § 1.

Code prêt pour l'essai : version 0.4.1200, commit 4dd89d50, run « CI » n° 652 vert (contrôle sur émulateur compris).
