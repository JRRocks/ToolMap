# Rapport : mise à jour sans accrocs, APK plus léger, documentation (P41.18, P41.19, P41.20)

Session cloud de conception `p41-mise-a-jour`, 2026-12-08, consigne `docs/BRIEF-p41-mise-a-jour.md` (propositions A1,
A2 et A14 du 2026-12-07, `docs/plan-propositions-2026-12.md` § 3.9). Branche `claude/practical-babbage-4ltzo4`, partie
de `conception/groupes-hierarchiques` (c28eaa1, version 0.4.293), marqueur `.conception-privee` gardé.

**Rien de l'application n'est modifié** : ni code, ni `strings.xml`, ni ressources, ni fichiers Gradle, ni
`version.properties` ; ni journal, ni plan, ni décisions, ni `CLAUDE.md`. Les fichiers touchés : la spec
`docs/specs/app-update.md` (nouvelle), `docs/previews/p41-mise-a-jour/` (aperçus, questions, ce rapport) et, pour
P41.20 et l'essai R76 (réponse 8), `docs/specs/ui-index.md` et `docs/RECETTE.md`.

## 1. Ce qui a été fait

| Livrable | Où | Commits |
|---|---|---|
| Spec de la mise à jour sans accrocs (A1) et de l'APK plus léger (A2) : parcours actuel et ses accrocs, comparaison avec la Library, conception, mesures, options, textes, décisions | `docs/specs/app-update.md` | 5a154a0, a683dd5, 72dfb51 |
| 19 aperçus, HTML et PNG (412 px CSS, facteur 2) : 5 de l'état actuel, 13 du proposé et de ses variantes, le graphique des tailles | `index.html`, `img/` | a683dd5 |
| 7 questions numérotées, recommandation en premier, images à regarder | `questions.md` | 5f47c3c |
| Index de l'interface remis d'accord avec le code, avec les lignes du plan que le code contredit (P41.20) | `docs/specs/ui-index.md` | 935c991, d7acb82 |
| 63 essais sur téléphone R13 à R75, repris des lignes « à voir sur téléphone » de P1 à P16 (P41.20) | `docs/RECETTE.md` | 4f259bf |
| Réponses de l'utilisateur du 2026-12-08 (A aux questions 1 à 7), écrites mot pour mot sous chaque question ; trois questions nouvelles (8 à 10) | `questions.md` | 0b34358, 849fff3 |
| 18 aperçus de plus (20 à 37) : textes courts avec émojis, téléphone trop ancien, « Partager l'app » ; la page « Nouveautés » avant / après (33, assemblée à partir des images 15 et 20) | `index.html`, `img/` | 0b34358, 849fff3 |
| Spec : variantes A retenues ; § 3.8, vérifier que la version va sur le téléphone ; § 3.9, « Partager l'app » ; règles d'écriture des « Nouveautés » ; textes récrits (§ 6) | `docs/specs/app-update.md` | 849fff3, aa27fb2 |
| Contre-essai de la session maître sur la 3ᵉ version (20 points, fin du rapport) : 16 aperçus refaits (03, 09, 12, 20 à 24, 28 à 32, 35 à 37), 2 de l'état actuel ajoutés (38, 39), le montage 33 refait et décrit dans la page ; spec, questions et rapport accordés | `index.html`, `img/`, `questions.md`, `docs/specs/app-update.md` | 1d9f3a0, 713d71d |
| Contre-essai de la session maître sur la 4ᵉ version (10 points, § 14) : une release sans la ligne de vérification n'est plus proposée ; 16 aperçus refaits (04, 06, 09, 16 à 18, 20, 22, 23, 28, 29, 31, 33, 34, 36, 39) ; spec, questions et rapport accordés | `index.html`, `img/`, `questions.md`, `docs/specs/app-update.md` | fec0579, b7461e1 |
| Contre-essai de la session maître sur la 5ᵉ version (tailles des textes, § 15) : chaque texte dessiné à la taille et à l'interligne du composant qui l'affichera ; 37 aperçus refaits (tous sauf 19) ; spec § 6 et § 3.9 ; une phrase dans les questions | `index.html`, `img/`, `questions.md`, `docs/specs/app-update.md` | 5abe537, d2eeef7, 7001b1a |
| Contre-essai de la session maître sur la 6ᵉ version (six points, § 16) : barre d'échelle à 65 dp d'encre comme le code, titre des notifications à la graisse du texte, interlignes de « Partager l'app » écrits comme le code, le titre de la barre de 30 dit dans la légende et dans la question 10, quatre phrases du § 15 ; 33 aperçus refaits | `index.html`, `img/`, `questions.md` | 2770553 |
| Réponses de l'utilisateur du 2026-12-09 (8 B : le format retenu, les émojis validés avant la release ; 9 A, chaque échec suivi dans GitHub ; 10 A), écrites mot pour mot ; spec accordée et § 3.10, le suivi des échecs ; tâches P41.18.11 et P41.18.12 ; essai R76 ; licences des cartes (règle 11) : aucune image de cette session ne montre le SCAN 25 ; conception arrêtée (§ 17) | `questions.md`, `docs/specs/app-update.md`, `docs/RECETTE.md`, ce rapport | a3e4030, ee138b1 |
| Contre-essai de la session maître sur la 8ᵉ version (dix points, § 18) : statuts d'Android lus dans la table d'Android 14, le refus de Play Protect séparé de l'annulation ; un rapport d'essai dans une file à part, jamais envoyé ; la fusion dans la file garde chaque version refusée ; les noms d'autres applications remplacés par `<paquet>` ; `problems.md` § 1 à § 6 dans la liste du code ; le plafond illisible de l'import ; les titres « chaque échec suivi dans GitHub » ; l'aperçu des trois autres états de « Mises à jour » rattaché à P41.18.7 | `docs/specs/app-update.md`, `questions.md`, ce rapport | b39c446 |
| Contre-essai de la session maître sur la 9ᵉ version (sept points et une question, § 19) : le code d'Android en tête du message lu en nom ou en nombre ; « Installation refusée » pour une vraie autre clé seulement, et la question 11, la fenêtre d'un conflit de nom ; les critères de P41.18.12 complétés (rang et gravité d'`UPDATE`, tests de la file sans Robolectric) ; la fusion qui garde le pire genre ; l'événement `update.unfit` ; le plafond illisible pour les autres genres ; `files/problems/test/` ; « une ligne par téléphone et par version » ; ce qu'entraîne une restriction du téléphone ; la branche de conception fusionnée | `docs/specs/app-update.md`, `questions.md`, ce rapport | d207f2d, b149443 |
| Contre-essai de la session maître sur la 10ᵉ version (sept retouches et une question, § 20) : dix codes rendus en nombre, les mêmes dans Android 14, 15 et 16 ; plus de version proposée après un conflit de nom si la réponse 11 est A ; la question 11 précisée (un nom nouveau de la nouvelle version, le texte de la fenêtre B, A retéléchargée et refusée de même) ; la question 11 bis, la fenêtre des autres conflits ; `update.digest` n'est plus un événement ; deux renvois ; quatre copies titrées des images 29 et 02 pour la page de choix (40 à 43) | `docs/specs/app-update.md`, `questions.md`, `index.html`, `img/`, ce rapport | 2bcce1a |
| Réponses de l'utilisateur du 2026-12-12 (11 A et 11 bis A : « Pas pour ce téléphone » pour un conflit de nom et pour les autres conflits), écrites mot pour mot, avec la section « Vos réponses » ; spec accordée (la fenêtre de l'aperçu 29 et la version retenue pour ces refus) ; P41.18.9 n'attend plus de réponse ; conception prête, choix reçus (§ 21) | `questions.md`, `docs/specs/app-update.md`, ce rapport | dernier commit |
| Ce rapport | `rapport.md` | 72dfb51, dernier commit |

**Les aperçus de l'état actuel** sont des reconstitutions fidèles du code de la 0.4.292 (`UpdateViews.kt`,
`MapScreen.kt`, `strings.xml`), dans le thème de nuit « Crête » des aperçus `docs/previews/partager-app/` ; l'écran
d'Android de l'aperçu 03 reprend les textes français de l'installateur d'AOSP, et chaque écran d'Android dessiné (03,
09, 12, 23, 24, 36, 38) porte sur l'image « Schéma…, pas une capture » ; l'aperçu 14 montre le vrai texte de
`whats-new.txt` de l'APK 0.4.292 publié. Les captures de l'émulateur du même parcours (2026-10-29, 0.4.130 à 0.4.133)
sont dans `docs/previews/p31-mise-a-jour-emulateur.html`. Rendu par le Chromium du conteneur (Playwright), police
Roboto servie localement ; chaque image a été regardée après le dernier rendu.

**P41.20** a été fait par deux sous-agents de cette session (un par fichier), dont j'ai relu les modifications
(exactitude des libellés vérifiée par sondage dans `strings.xml`, rien de privé).

## 2. Sources consultées

**Dans le dépôt** : `app/src/main/kotlin/fr/toolmap/update/` (`UpdateController.kt`, `UpdateViews.kt`,
`UpdateNotifications.kt`), `GitHubReleases` et `AppUpdate` de `:core`, `MapScreen.kt` (« Nouveautés »),
`MainActivity.kt`, `ShareBootReceiver.kt`, `Theme.kt`, `Controls.kt`, `MapPill.kt`, `app/build.gradle.kts`
(`WhatsNewTask`, `appSourceFingerprint`, R8), `.github/workflows/ci.yml` (étape « Publish the Android release »),
`tools/emulator/smoke.sh`, `scripts/drive-mirror.ps1`, `docs/specs/release.md`, ADR-027, 057, 059, 094, 099, 104, 116,
117, 119, 121, 122, 124 et 137, `docs/PLAN.md`, les dernières entrées de `docs/JOURNAL.md`, `docs/RECETTE.md`.

**Library** : https://github.com/JRRocks/Library/blob/main/INDEX.md ; fiche du moteur `maj-auto-github` :
https://github.com/JRRocks/Library/blob/main/moteurs/maj-auto-github/README.md.

**Android (AOSP, miroir GitHub ; `android.googlesource.com` était fermé, § 6)**, branche `android14-release` :
- `PackageInstallerSession.java` : `computeUserActionRequirement` (quand Android installe sans rien demander) et
  `doWriteInternal` (écriture à un décalage, `Os.lseek`) :
  https://github.com/aosp-mirror/platform_frameworks_base/blob/android14-release/services/core/java/com/android/server/pm/PackageInstallerSession.java
  (comparé aux branches `android12-release` et `android13-release`) ;
- `PackageInstallerService.java` : `MAX_AGE_MILLIS = 3 * DAY_IN_MILLIS` (session non finie retirée au bout de 3 jours) :
  https://github.com/aosp-mirror/platform_frameworks_base/blob/android14-release/services/core/java/com/android/server/pm/PackageInstallerService.java ;
- `SilentUpdatePolicy.java` : une installation sans confirmation par 30 s :
  https://github.com/aosp-mirror/platform_frameworks_base/blob/android14-release/services/core/java/com/android/server/pm/SilentUpdatePolicy.java ;
- `ComputerEngine.java` : `isInstallDisabledForPackage` (sources inconnues non autorisées : confirmation forcée) :
  https://github.com/aosp-mirror/platform_frameworks_base/blob/android14-release/services/core/java/com/android/server/pm/ComputerEngine.java ;
- textes français de l'installateur (aperçu 03) :
  https://github.com/aosp-mirror/platform_frameworks_base/blob/android14-release/packages/PackageInstaller/res/values-fr/strings.xml ;
- textes français des Paramètres (« Autoriser depuis cette source ») :
  https://github.com/aosp-mirror/platform_packages_apps_settings/blob/android14-release/res/values-fr/strings.xml.

Pour la vérification du téléphone (spec § 3.8), même branche : `FrameworkParsingPackageUtils.java`
(`computeMinSdkVersion` : `INSTALL_FAILED_OLDER_SDK`), `PackageInstallerSession.java` (`extractNativeLibraries` :
refus quand aucune famille ne correspond), `PackageAbiHelperImpl.java` et `NativeLibraryHelper.java`,
`InstallPackageHelper.java` (`INSTALL_FAILED_DEPRECATED_SDK_VERSION`), `ParsingPackageUtils.java` (`parseUsesFeature` :
les `uses-feature` sont notés, pas vérifiés), sous
https://github.com/aosp-mirror/platform_frameworks_base/tree/android14-release/ (`core/java/android/content/pm/parsing/`,
`core/java/com/android/internal/content/`, `services/core/java/com/android/server/pm/` et son dossier `pkg/parsing/`).

**Outils** : `aapt2 dump badging` (build-tools 36.0.0) sur l'APK de release de la 0.4.293 compilé ici :
`minSdkVersion:'26'`, `targetSdkVersion:'36'`, `native-code: 'arm64-v8a' 'armeabi-v7a' 'x86_64'`, `versionCode`
400293, aucune fonction matérielle obligatoire déclarée.

**Unicode** : la version de chaque émoji, dans `emoji-test.txt` 15.1 (miroir GitHub d'Unicode,
https://github.com/unicode-org/unicodetools, `unicodetools/data/emoji/15.1/emoji-test.txt`) : tous ceux des textes
proposés sont d'Emoji 1.0 ou plus anciens.

**Documentation Android** : `SessionParams.setRequireUserAction`, avec le SDK cible demandé à chaque version d'Android
jusqu'à Android 17 (API 37) :
https://developer.android.com/reference/android/content/pm/PackageInstaller.SessionParams#setRequireUserAction(int).

**GitHub** : API `GET /repos/JRRocks/ToolMap/releases` (champ `digest` de chaque fichier et `body` de chaque release,
lus sur `android-0.4.292`, `android-0.4.291` et `android-0.4.231`) ; requête `Range: bytes=1000-1999` sur l'APK de la
release 0.4.292 (§ 3.2).

## 3. Mesures

### 3.1 Tailles d'APK (2026-12-08, sources 0.4.293 de la branche de conception)

Builds de ce conteneur : `CI=true ./gradlew :app:assembleRelease` (3 min 58 s à froid), puis avec
`-Ptoolmap.minify=true` (2 min 08 s), puis avec R8 sans renommage (`-dontobfuscate` ajouté par un script d'init Gradle
hors du dépôt, 1 min 55 s). Sans la clé de publication, les APK sortent non signés (ADR-027) : quelques Ko de moins.

| APK | Octets | Mo |
|---|---|---|
| Publié : `ToolMap-release-0.4.292.apk` | 83 175 838 | 83,2 |
| Compilé ici, sans R8 (même contenu, partie par partie, que le publié) | 83 163 506 | 83,2 |
| R8 avec renommage | 70 230 876 | 70,2 |
| R8 sans renommage | 70 296 678 | 70,3 |

Variantes reconstituées en réécrivant le zip de l'APK (Python `zipfile`, deflate niveau 6, sans signature ni
alignement : ± 0,2 Mo) :

| Variante | Octets | Mo |
|---|---|---|
| Sans R8, bibliothèques compressées, 3 familles | 47 214 057 | 47,2 |
| **R8 sans renommage, bibliothèques compressées, 3 familles (option A)** | **34 263 554** | **34,3** |
| R8 sans renommage, compressées, arm64-v8a seul (option B) | 17 370 450 | 17,4 |
| R8, compressées, armeabi-v7a seul | 15 298 447 | 15,3 |
| R8, compressées, x86_64 seul | 17 391 473 | 17,4 |
| R8 sans renommage, compressées, arm64-v8a + armeabi-v7a | 24 770 745 | 24,8 |
| R8 sans renommage, non compressées, arm64-v8a seul (option C) | 30 750 510 | 30,8 |
| R8, non compressées, armeabi-v7a + x86_64 (second APK de l'option C) | 47 407 478 | 47,4 |

Les lignes « R8 » (avec renommage) viennent de l'APK renommé, plus petit de 65 Ko. Détail par partie : spec § 1.3 et
§ 4.1. Fichier de correspondance de R8 : 106,6 Mo avec renommage, 114,1 Mo sans.

### 3.2 Réseau et fichiers

- **Plages HTTP** : le lien de la release renvoie (302) vers `release-assets.githubusercontent.com`, qui répond `206
  Partial Content`, `Accept-Ranges: bytes`, `Content-Range: bytes 1000-1999/83175838` et un `ETag` : la reprise est
  possible.
- **Empreinte** : le champ `digest` (`sha256:…`) est présent sur les fichiers des trois releases lues.
- **Pages de 16 Ko** : toutes les bibliothèques 64 bits de l'APK ont des segments alignés sur 16 Ko (en-têtes ELF).
- **Non mesuré** : la durée du SHA-256 de 34 Mo relus dans la session (≈ 0,2 s dans la spec : une estimation), et le
  temps de décompression des bibliothèques à l'installation.

## 4. Ce qui n'a pas pu être vérifié

- **Aucun émulateur** dans le conteneur cloud (pas de KVM) : rien du parcours proposé n'a tourné ; les variantes
  « compressées » et « par famille » sont des reconstitutions, jamais installées ; l'APK réduit par R8 n'a jamais été
  lancé. Le premier build avec R8 passera par le contrôle sur émulateur de la CI (ADR-117).
- **Sur un vrai téléphone seulement** (spec § 5) :
  - l'installation sans confirmation sur Android 12 et plus, et l'endroit où Play Protect s'en mêle ;
  - ce que ToolMap reçoit quand Play Protect refuse : le code d'Android 14 rend `INSTALL_FAILED_VERIFICATION_FAILURE`
    ou `…_TIMEOUT` au refus du vérificateur (spec § 3.10), mais Play Protect n'est pas dans AOSP ;
  - le retour des réglages « Autoriser depuis cette source » : retour à ToolMap, ou ToolMap arrêté par Android ;
  - la reprise sur un vrai réseau faible (4G qui coupe, passage Wi-Fi ↔ 4G), écran éteint, et la reprise
    automatique (question 2 A) ;
  - la notification « ToolMap est à jour » : qu'elle passe bien en haut de l'écran sans son (importance haute, sans
    son), selon la marque et la version d'Android ;
  - l'APK réduit par R8 sur ce que l'émulateur ne fait pas : QR code (CameraX), partage de position, itinéraire
    (BRouter), impression PDF, sauvegarde et restauration, GPX, la mise à jour elle-même.
- **Android 15 à 17** : les seuils de SDK cible viennent de la documentation, pas d'un essai.
- **Les émojis** sont dessinés dans les aperçus avec Noto Color Emoji (la police d'Android) ; un téléphone d'une autre
  marque a ses propres dessins. Qu'Android 8 affiche Emoji 5.0 n'est pas essayé ; ceux proposés, d'Emoji 1.0 au plus,
  laissent de la marge.
- **La vérification du téléphone** (spec § 3.8) n'a jamais tourné : la liste de ce qu'Android refuse vient de la
  lecture du code d'Android 14 (dont « les `uses-feature` ne sont pas vérifiés »), pas d'un essai ; « Envoyer ma
  version » (§ 3.9) n'est essayé nulle part.
- **Les codes d'Android rendus en nombre et les conflits** (spec § 3.10) : lus dans le code d'Android (dix codes sans
  nom dans `PackageManager.installStatusToString`, les mêmes dans Android 14, 15 et 16 ; les huit codes de
  `STATUS_FAILURE_CONFLICT`, les mêmes aussi) ; que les autres conflits (question 11 bis) ne puissent pas arriver à
  ToolMap est lu dans le code d'Android 14, pas essayé ; aucun conflit ni aucune restriction du téléphone n'a été
  provoqué, sur un émulateur ou ailleurs.
- **La « page d'essais »** que nomme A14 n'est pas dans le dépôt (sans doute tenue par le skill `recette-telephone`
  de la session principale) : elle n'est pas mise à jour ici (§ 11).

## 5. La Library

L'`INDEX.md` lu, la brique `maj-auto-github` est comparée point par point dans la spec (§ 2). **Repris** : la
vérification de l'autorisation d'installer **avant** le téléchargement (`canRequestPackageInstalls()`) et l'ouverture
de la page d'Android (`Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES`, `package:fr.toolmap`), et l'idée de montrer les
notes de la version dans l'offre. **Pas repris** : le fichier `.part` du stockage privé et l'installation par
`ACTION_VIEW` (ToolMap écrit déjà dans la session de l'installateur : une seule copie, place vérifiée). **En retour**,
une fois codés et vus sur un téléphone : la reprise dans la session, l'installation sans confirmation, la notification
d'après et le fichier des nouveautés pourront enrichir la fiche de la Library (au Master).

## 6. Domaines réseau fermés

- `android.googlesource.com` : refusé par le proxy (`CONNECT` 403). Remplacé par le miroir GitHub d'AOSP
  (`github.com/aosp-mirror`, fichiers bruts par `raw.githubusercontent.com`), qui a suffi.
- `unicode.org` : refusé par le proxy (`CONNECT` 403). Remplacé par le miroir GitHub d'Unicode
  (`unicode-org/unicodetools`), qui a suffi.

## 7. Découpage proposé en tâches

Choix de l'utilisateur : A aux questions 1 à 7 (2026-12-08) ; le 2026-12-09, 8 B (« Le format est bon, les icons seront
à me faire validé avant release »), 9 A, chaque échec suivi dans GitHub (un ticket par cause, une ligne par téléphone et
par version), et 10 A. Le 2026-12-12, 11 A et 11 bis A : « Pas pour ce téléphone » pour un conflit de nom avec une autre
application du téléphone comme pour les autres conflits. Un build par tâche ; chaque changement visible est codé
fidèlement à l'aperçu validé, puis comparé à une capture de l'émulateur prise sur une carte libre (OpenStreetMap ou IGN
Pentes), jamais sur le SCAN 25 de l'IGN (règle 11 de `docs/plan-propositions-2026-12.md`, 2026-12-09). Les textes de
toutes les tâches sont ceux du § 6 de la spec (réponse 8 : le format est retenu). Ordre conseillé : P41.19.1, P41.18.1 à
P41.18.6, l'aperçu des trois autres états de « Mises à jour » validé, P41.18.7, P41.18.9, P41.18.12 et P41.18.10,
P41.19.2, puis P41.18.11 (les émojis montrés à l'utilisateur) et les essais sur téléphone (P41.18.8, P41.19.4), avant
toute version publiée ainsi.

**P41.18.1 — L'autorisation avant le téléchargement** (spec § 3.1 ; réponse 1 : A ; aperçus 34 et 06)
- Critères : un test JVM de la décision (offre et autorisation absente : fenêtre, aucun téléchargement ; retour avec
  l'autorisation et la même version : le téléchargement démarre seul ; version changée entre-temps : rien ;
  `pending_permission` relu au lancement suivant). Sur l'émulateur, autorisation retirée
  (`adb shell appops set fr.toolmap REQUEST_INSTALL_PACKAGES deny`) et offre d'essai (`installed_override`, ADR-094) :
  « Mettre à jour » montre la fenêtre (capture à côté de l'aperçu 34) ; « Ouvrir les réglages » ouvre la page d'Android
  de ToolMap ; autorisation rendue, retour : le téléchargement démarre seul. `./gradlew check` vert.

**P41.18.2 — La reprise dans la même session** (spec § 3.2, points 1 à 6 et 8 ; aperçu 35)
- Critères : tests JVM avec un serveur HTTP local : `206` (suite écrite au bon décalage, total égal à la taille),
  `200` (réécriture depuis 0), `416` ou `Content-Range` d'une autre taille (session neuve), empreinte différente (un
  nouvel essai, puis échec signalé `update.digest`). Sur l'émulateur : mode avion à mi-téléchargement puis retour
  (`adb shell cmd connectivity airplane-mode enable|disable`) : l'APK s'installe, le journal d'événements montre
  `update.resume` avec un décalage non nul, et le total reçu ne dépasse pas la taille du fichier de plus d'un palier.
  ToolMap tué en arrière-plan pendant le téléchargement (`adb shell am kill fr.toolmap`) puis rouvert : la session est
  retrouvée et reprise. Fenêtre de coupure conforme à l'aperçu 35.

**P41.18.3 — La reprise seule, dès que le réseau revient** (spec § 3.2, point 7 ; réponse 2 : A ; aperçu 36)
- Critères : un seul `Worker` à la fois (travail unique), contrainte « réseau » ; sur l'émulateur, ToolMap en
  arrière-plan, réseau coupé puis rendu : la suite se télécharge sans toucher ; notification d'attente conforme à
  l'aperçu 36 ; « Annuler » de la notification abandonne la session.

**P41.18.4 — L'installation sans confirmation, sauf activité en cours** (spec § 3.3 ; réponse 3 : A ; aperçus 37, 26
et 23)
- Critères : `setRequireUserAction(USER_ACTION_NOT_REQUIRED)` (API 31 et plus) et la permission
  `UPDATE_PACKAGES_WITHOUT_USER_ACTION` ; sur l'émulateur Android 14, mise à jour d'une version d'essai signée par la
  même clé, sans écran d'Android (`STATUS_SUCCESS` sans `STATUS_PENDING_USER_ACTION`, événement `update.silent`) ; le
  chemin `STATUS_PENDING_USER_ACTION` reste (test). Pendant un enregistrement, un partage de position ou un guidage :
  « 📦 La 0.4.293 est prête » (capture à côté de l'aperçu 26) ; « Après l'enregistrement » garde la session, et la
  fenêtre (ou la notification de l'aperçu 23) revient à l'arrêt de l'enregistrement.

**P41.18.5 — Après l'installation : notification, puis bandeau** (spec § 3.4 ; réponse 4 : A ; aperçus 24 et 25)
- Critères : test JVM de la règle (version installée égale à la note et note de moins de 24 h : notification, note
  effacée ; sinon rien). Sur l'émulateur, après la mise à jour de P41.18.4 : `dumpsys notification` montre « ✅ ToolMap
  est à jour » ; « Ouvrir » ouvre la carte ; installation par `adb install -r` : pas de notification, mais le bandeau ;
  captures à côté des aperçus 24 et 25. Notifications refusées : pas de plantage, le bandeau seul.

**P41.18.6 — Les « Nouveautés » pour l'utilisateur, en page** (spec § 3.5 ; réponse 5 : A ; aperçus 20 et 33)
- Critères : `app/src/main/assets/nouveautes.md` (premier contenu : les changements visibles des dernières versions
  publiques, écrits selon les règles du § 3.5) ; `WhatsNewFileTest` (format, quatre lignes par date, émojis permis,
  70 caractères au plus, sans ponctuation finale, ni numéro de tâche ni nom de fichier) ; son lecteur dans `:core` (test JVM : sections datées,
  5 dernières, fichier vide ou mal formé sans plantage, signalé par `Problems.expected`) ; page conforme à l'aperçu 20
  (émoji en tête de ligne, retrait suspendu, aussi dans les fenêtres des aperçus 22, 28 et 35), sous-titre du menu « Ce qui a changé récemment » ; `WhatsNewTask` retiré
  et le journal hors de l'empreinte : `CI=true ./gradlew help` donne le même numéro avant et après une retouche de
  `docs/JOURNAL.md` seul. `CLAUDE.md` mis à jour (§ 10, point 1).

**P41.18.7 — La note de release et « Ce qui change »** (spec § 3.5 ; réponse 6 : A ; aperçu 22 ; les trois autres états
de la fenêtre : aperçu à faire valider avant le code)
- Avant le code : les trois états de la fenêtre « Mises à jour » qui n'ont pas d'aperçu (« 🔎 Recherche de la dernière
  version… », « 📡 GitHub ne répond pas », « ✅ C'est la dernière version », spec § 6) montrés à l'utilisateur en aperçu,
  HTML et PNG comme ceux de cette conception, et validés par lui. Cette tâche code la fenêtre : elle les code aussi,
  fidèlement à l'aperçu validé, captures de l'émulateur à côté.
- Critères : l'étape « Publish the Android release » écrit le bloc `<!-- nouveautes -->…<!-- /nouveautes -->` (10
  dernières dates) en tête de la note ; le texte est produit par un script essayé hors CI sur le fichier du dépôt (la
  publication elle-même ne se voit qu'à la première release depuis `main`, `.conception-privee` l'empêchant ici). Côté
  application, tests JVM : bloc extrait du champ `body` déjà lu ; lignes absentes du fichier installé ; six au plus puis
  « … et d'autres nouveautés » ; aucune : « 🔧 Petites corrections : rien ne change à l'écran » ; note sans bloc
  (anciennes releases) : rien de montré. Capture à côté de l'aperçu 22.

**P41.18.8 — Essais sur téléphone de la mise à jour**
- Critères : lignes ajoutées à `docs/RECETTE.md` avec le code (autorisation et retour des réglages, reprise sur réseau
  réel, installation sans confirmation et Play Protect, dont ce que ToolMap reçoit quand Play Protect refuse (spec
  § 3.10 et § 5), notification et bandeau, « Nouveautés », « Envoyer ma version », retenu par la réponse 10) ; le plan y
  renvoie par leur numéro R. Les émojis, sur le téléphone de l'utilisateur puis sur le plus vieux à portée, ont déjà
  leur essai : R76 (P41.18.11).

**P41.18.9 — Vérifier que la version va sur le téléphone** (spec § 3.8 ; réponses 7, 9, 11 et 11 bis : A ; aperçus 27,
28 et 29 ; le ticket des échecs : P41.18.12)
- Critères : l'étape de publication de `ci.yml` ajoute à la note de la release la ligne
  `<!-- toolmap: minSdk=… abis=… -->`, tirée de l'APK publié par `aapt2 dump badging` (script essayé hors CI sur l'APK
  de release de la 0.4.293 : `minSdk=26 abis=arm64-v8a,armeabi-v7a,x86_64`), et l'étape échoue sans ces deux valeurs ;
  `Release` lit `body`. Tests JVM de `UpdateDecision` : `minSdk` au-dessus du téléphone (aucune offre, raison « Android
  trop ancien » avec le minimum), aucune famille de processeur commune (raison « processeur »), la plus haute version
  qui va choisie quand la plus récente ne va pas, release sans ligne (pas proposée : la plus haute version vérifiée qui
  va l'est ; `update.requirements` signalé), version refusée retenue et plus proposée, version plus haute proposée
  ensuite ; table des versions d'Android (API 26 à 37) testée. Tests JVM de la fenêtre d'un refus, choisie par le statut
  et par le code en tête du message (spec § 3.8 et § 3.10) : `STATUS_FAILURE_INCOMPATIBLE`, « 📵 Pas pour ce téléphone »
  et la version retenue ; `STATUS_FAILURE_CONFLICT` avec `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, « Installation refusée »,
  le seul cas qui la montre ; avec `INSTALL_FAILED_CONFLICTING_PROVIDER` ou `INSTALL_FAILED_DUPLICATE_PERMISSION`
  (réponse 11 : A), et avec un autre code ou sans code (réponse 11 bis : A), « 📵 Pas pour ce téléphone » et la version
  retenue. Sur l'émulateur : une note de release d'essai qui dit `minSdk=99` (réglage d'essai de l'APK de debug, comme
  `installed_override`) donne le bandeau (réponse 9) et la ligne de « Mises à jour », avec « Rechercher » et sans
  « Mettre à jour » (captures à côté des aperçus 27 et 28) ; une note d'essai sans la ligne ne donne aucune offre ; un
  APK d'essai de `minSdk` 35 dont la ligne dit `minSdk=26` (une ligne fausse) donne sur l'émulateur API 34 « 📵 Pas pour
  ce téléphone » (capture à côté de l'aperçu 29), jamais le message de la clé. Ni un conflit de nom ni un autre conflit
  n'est provoqué sur l'émulateur : leur fenêtre est celle de l'aperçu 29, essayée plus haut avec l'APK de `minSdk` 35,
  et les tests JVM vérifient qu'ils y mènent.

**P41.18.10 — « Partager l'app » dit pour quels téléphones** (spec § 3.9 ; réponse 10 : A ; aperçus 30 et 31)
- Critères : la ligne « 📱 Pour Android 8 ou plus » sous le lien (exigence de la dernière release vue, sinon celle de
  ToolMap s'il est la dernière version, sinon pas de ligne : test JVM) ; le message envoyé « 🗺️ ToolMap (Android 8 ou
  plus) : <lien> » ; sur un téléphone où la dernière version ne va pas, « 📱 Ce lien donne la 0.5.0, pour Android 9 ou
  plus ». « 📲 Envoyer ma version » (réponse 10 : A) partage l'APK installé par un `ContentProvider` non exporté, en
  lecture seule (`sourceDir`, type `application/vnd.android.package-archive`, nom `ToolMap-<version>.apk`, sans
  copie) ; sur l'émulateur, le fichier reçu par une autre application a la même empreinte SHA-256 que l'APK installé.
  Captures à côté des aperçus 30 et 31.

**P41.18.11 — Les textes de la mise à jour, émojis validés par l'utilisateur avant la release** (spec § 6 ; réponse 8 :
B, « Le format est bon, les icons seront à me faire validé avant release »)
- Critères : les textes du § 6 de la spec dans `strings.xml`, au format retenu, chacun codé avec l'écran qui le montre
  (P41.18.1 à P41.18.10 ; les trois états de « Mises à jour » sans aperçu avec P41.18.7, une fois leur aperçu validé) ;
  un test JVM vérifie que chaque émoji des textes de la mise à jour et de `nouveautes.md` date d'Emoji 1.0 au plus
  (affiché par Android 8, § 3.5). **Les émojis montrés à l'utilisateur, avant la release** : un écran d'essai de l'APK
  de debug (`BuildConfig.DEV_TOOLS`, Menu ▸ « Plus » ▸ « Textes de la mise à jour », comme « Diagnostic des tuiles » ;
  outil de debug, sans aperçu) montre chaque bandeau, fenêtre et notification de la mise à jour avec son émoji, par les
  mêmes composants que l'application, et les lignes du premier `nouveautes.md` ; l'utilisateur les regarde sur son
  téléphone, dont la police d'émojis n'est pas celle des aperçus (essai R76 de `docs/RECETTE.md`). R76 à « bon », avec
  la date, avant la première release qui porte ces textes (depuis `main`) ; un émoji refusé est remplacé dans
  `strings.xml` et dans la spec § 6, puis R76 refait. Validation et date consignées au journal.

**P41.18.12 — Chaque échec de mise à jour suivi dans GitHub : un ticket par cause, une ligne par téléphone et par
version** (spec § 3.10 ; réponse 9 : A, « Et envoie un ticket sur github avec le modèle et sa version qui échoue afin
que nous ayons un suivi des échecs »)
- Critères : tests JVM (`:core`) : le rapport `UPDATE` de chaque cause du § 3.10 (champs du tableau ; message d'Android
  nettoyé par `ProblemScrubber` ; seul le code en tête du message gardé à part : son nom, `INSTALL_FAILED_…` ou
  `INSTALL_PARSE_FAILED_…`, ou l'entier négatif d'un code qu'Android rend en nombre, nommé par la table fixe de `:core`
  quand il est connu ; familles de processeur hors de la liste retirées), aller-retour JSON ; la cause tirée du statut
  et de ce code : `STATUS_FAILURE_ABORTED` avec `INSTALL_FAILED_VERIFICATION_FAILURE` ou `…_TIMEOUT` donne
  `REFUSED_VERIFICATION`, avec `INSTALL_FAILED_ABORTED` aucun rapport, avec un autre code ou sans code `REFUSED_OTHER` ;
  `INSTALL_FAILED_USER_RESTRICTED` donne `REFUSED_INCOMPATIBLE` ; « `-129: …` » (`STATUS_FAILURE_BLOCKED`) donne
  `REFUSED_BLOCKED` et « `-124: …` » (`STATUS_FAILURE`) `REFUSED_OTHER`, l'entier gardé dans le rapport et dans
  l'empreinte ; les messages d'`INSTALL_FAILED_CONFLICTING_PROVIDER` et d'`INSTALL_FAILED_DUPLICATE_PERMISSION`, et
  celui de `-126` `INSTALL_FAILED_DUPLICATE_PERMISSION_GROUP`, qui arrive en nombre (le test part de
  « `-126: Package fr.toolmap attempting to redeclare permission group … already owned by com.example.other` »), sans le
  nom de l'autre application (`<paquet>`), `fr.toolmap` gardé ; même empreinte pour deux versions refusées de la même
  exigence et pour deux téléphones, une autre pour une autre exigence ou une autre cause ; la mémoire
  `update_failures_reported` (une fois par version et par cause, 20 au plus) ; aucun rapport pour la place,
  l'annulation, le réseau, l'empreinte de GitHub, ni pour l'autre clé (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`) dans l'APK
  de debug.
- Tests JVM de `:app` (JUnit et dossier temporaire, comme `ProblemQueueTest`) : `ProblemQueue`, deux rapports `UPDATE`
  de même empreinte et de versions refusées différentes donnent un rapport qui garde les deux versions (10 au plus, les
  plus hautes) ; `UPDATE` au rang 0, deux `UPDATE` fusionnés restent `UPDATE` ; deux files sur le même dossier : un
  rapport d'essai (`files/problems/test/`) n'est pas dans la file que `ProblemUpload` envoie (`files/problems/queue/`),
  même quand un vrai rapport de même empreinte y attend, lui gardé.
- Tests Node (`reports.test.mjs`) : `SEVERITY` de `reports.mjs` connaît `UPDATE` (rang 0) ; un rapport `UPDATE` valide
  accepté, son code nommé ou en nombre ; refusés et effacés : cause ou statut inconnu, code qui n'est ni
  `INSTALL_[A-Z_]+` ni `-[0-9]{1,4}`, famille hors de la liste, une des versions refusées au-dessus de la plus haute
  release, empreinte qui ne correspond pas aux champs ; un nom de paquet resté dans le message remplacé par `<paquet>` ;
  plafond illisible : les rapports `UPDATE` ni traités ni effacés, ceux des autres genres comme aujourd'hui (ceux d'un
  ticket fermé retirés sans réouverture) ; titre et corps sans pile, étiquettes `rapport-auto` et `echec-mise-a-jour` ;
  commentaire « Vu de nouveau » avec une ligne par téléphone et par version refusée ; ticket fermé : commentaire, jamais
  rouvert.
- Sur l'émulateur, avec les essais de P41.18.9 (note d'essai `minSdk=99`, APK d'essai de `minSdk` 35) : pour chaque cas,
  un seul rapport `UPDATE` dans la file d'essai (`files/problems/test/`) après trois lancements, aucun dans
  `files/problems/queue/` (par `run-as` sur un APK `-Ptoolmap.debuggable=true`, ou une ligne de `dumpsys` de l'APK de
  debug) : un essai n'ouvre aucun vrai ticket ; l'écart de la note `minSdk=99` se lit au journal d'événements
  (`update.unfit` : version, cause, `minSdk`, familles).
- `docs/specs/problems.md` §§ 1 à 6 mis à jour (spec § 3.10, « Ce que cela demande au code »). Le premier vrai ticket se
  voit après la fusion sur `main` (workflow `problems.yml`, mise en place de `problems.md` § 5) : à constater alors par
  le Master.

**P41.19.1 — Les bibliothèques natives compressées** (spec § 4.4)
- Critères : `packaging.jniLibs.useLegacyPackaging = true` ; manifeste fusionné avec `extractNativeLibs="true"` ; APK
  de release sans R8 d'environ 47 Mo ; place demandée par la mise à jour : deux fois la taille de l'APK ; CI verte,
  contrôle sur émulateur compris (carte, moteur natif aux commandes et mesuré) ; la 0.4.292 publique se met à jour
  vers cet APK sur l'émulateur (même clé) ; segments des bibliothèques 64 bits toujours alignés sur 16 Ko.

**P41.19.2 — R8 sans renommage pour `release`** (spec § 4.3 ; réponse 7 : A)
- Critères : `isMinifyEnabled` et `isShrinkResources` à vrai, `-dontobfuscate` dans `app/proguard-rules.pro`, la
  propriété `toolmap.minify` retirée ; APK de release de 35 Mo au plus ; CI verte, contrôle sur émulateur compris ;
  les classes de `fr.toolmap` gardent leur nom dans l'APK (`apkanalyzer dex packages`) ; `docs/specs/release.md` § 4
  réécrit ; décision numérotée.

**P41.19.3 — Retirée** : les APK par famille de processeurs étaient l'option B de la question 7 ; la réponse est A, un
APK de 34 Mo pour tous.

**P41.19.4 — Essais sur téléphone de l'APK réduit**
- Critères : lignes de `docs/RECETTE.md` (scan d'un QR code, partage de position par le serveur, itinéraire BRouter,
  impression PDF, sauvegarde et restauration, import et export GPX, la mise à jour) faites avec l'APK de release réduit,
  toutes « bon » avant la première version publique ainsi (`main`).

**P41.20.1 ✅ — L'index de l'interface remis d'accord avec le code** (§ 9.1 ; commits 935c991 et d7acb82).

**P41.20.2 ✅ — Les vérifications de P1 à P16 dans `docs/RECETTE.md`** (§ 9.2 ; commit 4f259bf).

**P41.20.3 — Au Master** : renvois R des lignes P1 à P16 du plan (§ 9.2), lignes du plan contredites par le code
(§ 9.3), page d'essais régénérée depuis `docs/RECETTE.md`, entrée du journal.

## 8. Décisions d'architecture proposées

Sans numéro : le Master les numérote dans `docs/DECISIONS.md`. Réponses de l'utilisateur du 2026-12-08 : A aux
questions 1 à 7 ; les variantes écartées passent dans les alternatives rejetées.

### ADR-… — Mise à jour : l'autorisation d'installer avant le téléchargement, et un téléchargement coupé repris dans la même session de l'installateur

- **Date / statut** : 2026-12-08 — Proposé (P41.18, conception `p41-mise-a-jour` ; `docs/specs/app-update.md` § 3.1 et
  § 3.2, aperçus 34, 06, 35 et 36), réponses 1 et 2 : A. Complète le point 5 d'ADR-094 et ADR-104 ; reprend une
  brique de la Library (`maj-auto-github` : l'autorisation vérifiée avant le téléchargement).
- **Contexte** : proposition A1, retenue le 2026-12-08 : « Demander l'autorisation avant de télécharger ; reprendre un
  téléchargement coupé là où il s'est arrêté ». En 0.4.292, Android demande l'autorisation « Installer des applications
  inconnues » après les 83 Mo, et le retour des réglages finit parfois la session (`STATUS_FAILURE_ABORTED`) : tout est
  à retélécharger. Toute `IOException` abandonne la session : « Réessayer » repart de zéro.
- **Décision** :
  1. Avant tout téléchargement, si `canRequestPackageInstalls()` est faux : la fenêtre « Autoriser les mises à jour »
     (aperçu 04) ; « Ouvrir les réglages » note la version voulue (`pending_permission`) et ouvre
     `ACTION_MANAGE_UNKNOWN_APP_SOURCES` pour `package:fr.toolmap`. Au retour, l'autorisation donnée et la même version
     proposée : le téléchargement démarre seul.
  2. Une coupure n'abandonne plus la session de l'installateur : seuls « Annuler », une erreur qui n'est pas une coupure
     (place, fichier refusé) ou une version plus récente l'abandonnent.
  3. Reprise : la session retrouvée (`getSessionInfo`), les octets déjà écrits relus (`openRead`), une requête
     `Range: bytes=<écrits>-` et l'écriture de la suite à ce décalage (`openWrite(nom, écrits, reste)`). `206` : la
     suite ; `200` : réécriture depuis 0 ; `416` ou une autre taille totale : session neuve.
  4. Avant l'installation, le SHA-256 du fichier écrit est comparé au `digest` que l'API de GitHub donne pour ce
     fichier ; différent : un nouvel essai depuis zéro, puis « Téléchargement interrompu » (`Problems.expected`).
  5. Quand reprendre : dès que le réseau revient, par un travail unique de WorkManager avec la contrainte « réseau » et
     une notification d'attente avec « Annuler ».
  6. Ce qui est retenu (préférences `updates`) : numéro de session, version, adresse, taille, empreinte.
- **Conséquences** : toujours une seule copie de l'APK ; une session non finie dure au plus 3 jours (Android la retire
  ensuite) ; une mise à jour peut se finir en arrière-plan sur le réseau mobile, seulement ce qui manque ; l'empreinte
  s'ajoute à la signature (ADR-094 n'en vérifiait pas) ; événements `update.permission` et `update.resume` ; un fichier
  différent de l'empreinte passe par `Problems.expected("update.digest", …)`.
- **Alternatives rejetées** : au retour des réglages, une fenêtre qui attend un toucher (réponse 1 B) ; reprendre au
  toucher de « Reprendre » (réponse 2 B) ; un fichier `.part` dans le stockage privé, copié ensuite dans la session (la
  brique de la Library : deux copies, deux fois la place) ; le `DownloadManager` d'Android (il n'écrit pas dans une session de
  l'installateur) ; `If-Range` avec l'`ETag` (la taille et l'empreinte suffisent à reconnaître le fichier).

### ADR-… — Mise à jour : installation sans confirmation sur Android 12 et plus, et notification « ToolMap est à jour » posée par la nouvelle version

- **Date / statut** : 2026-12-08 — Proposé (P41.18 ; spec § 3.3 et § 3.4, aperçus 37, 26, 23, 24 et 25), réponses 3
  et 4 : A. Remplace, au point 5 d'ADR-094, « Android demande lui-même la confirmation », sur Android 12 et plus quand les
  conditions d'Android tiennent.
- **Contexte** : A1 : « après l'installation, une notification « ToolMap est à jour · Ouvrir » […] Sur Android 12 et
  plus, les mises à jour suivantes pourraient même s'installer sans nouvelle confirmation (à vérifier) ». Vérifié dans
  le code d'Android 14 (`computeUserActionRequirement`) et la documentation de `setRequireUserAction` : sans
  confirmation quand la session le demande, que l'application se met à jour elle-même, déclare
  `UPDATE_PACKAGES_WITHOUT_USER_ACTION`, est autorisée comme source, qu'aucun magasin n'a réclamé ses mises à jour,
  que le nouvel APK vise un SDK assez récent (29 sur Android 12 … 35 sur Android 17 ; ToolMap vise 36) et qu'il n'y a
  pas eu d'autre installation silencieuse depuis 30 s. Aujourd'hui, l'installation arrête ToolMap et rien ne dit que
  c'est fait.
- **Décision** :
  1. La session demande `USER_ACTION_NOT_REQUIRED` (API 31 et plus) et le manifeste déclare
     `UPDATE_PACKAGES_WITHOUT_USER_ACTION` (permission normale). Le chemin `STATUS_PENDING_USER_ACTION` (écrans
     d'Android) reste pour tous les autres cas.
  2. Sans confirmation seulement quand ni enregistrement, ni partage de position, ni guidage ne tourne ; sinon la
     fenêtre « 📦 La … est prête » d'abord, avec « Après l'enregistrement » et « Installer ».
  3. Avant de remettre la session à Android, ToolMap note `update_started` (version, heure). Un récepteur de
     `ACTION_MY_PACKAGE_REPLACED`, dans la nouvelle version, poste « ✅ ToolMap est à jour · Version … · touchez pour
     ouvrir » avec « Ouvrir » si la version est celle notée et la note de moins de 24 h, puis l'efface.
  4. Un canal « ToolMap mis à jour », importance haute sans son, et à la réouverture un bandeau de 15 s réglé sur la
     dernière version vue.
- **Conséquences** : plus d'écran d'Android à chaque mise à jour sur Android 12 et plus quand les conditions tiennent ;
  Android 8 à 11 gardent la confirmation ; Play Protect peut encore intervenir ; la marche du SDK cible monte à chaque
  version d'Android (à surveiller) ; un enregistrement arrêté par l'installation est proposé à la reprise à la
  réouverture, avec un trou ; une installation faite à la main n'a pas de notification (pas de note), mais a le
  bandeau ; événements `update.silent`, `update.done`.
- **Alternatives rejetées** : toujours sans confirmation, même pendant un enregistrement (réponse 3 B) ; garder la
  confirmation d'Android à chaque fois (3 C) ; la notification seule, sans bandeau (4 B) ; les « Nouveautés » ouvertes
  seules à la réouverture (4 C) ; rouvrir ToolMap tout seul après l'installation (Android refuse qu'une application lance
  son écran depuis l'arrière-plan) ; une notification posée par l'ancienne version (son processus est arrêté avant la
  fin de l'installation).

### ADR-… — Les « Nouveautés » viennent d'un fichier écrit pour l'utilisateur ; le journal de bord sort de l'APK et de l'empreinte de version

- **Date / statut** : 2026-12-08 — Proposé (P41.18 ; spec § 3.5, aperçus 20, 22 et 33), réponses 5 et 6 : A.
  Remplace, au point 2 d'ADR-059, « et des lignes de `docs/JOURNAL.md` que « Nouveautés » copie dans l'APK » et la
  phrase « Une nouvelle entrée du journal change donc le numéro » ; remplace le fonctionnement de P16.3
  (`WhatsNewTask`).
- **Contexte** : A1 : « des « Nouveautés » écrites pour l'utilisateur ». Aujourd'hui, « Nouveautés » montre les titres
  et objectifs des 5 dernières entrées du journal (« [P39.19] », « Session 126 (suite) ») ; parce qu'ils entrent dans
  l'APK, ils entrent dans l'empreinte de version : une retouche d'un titre du journal change le numéro, d'où la règle
  « écrire l'entrée du journal avant le dernier build ».
- **Décision** :
  1. `app/src/main/assets/nouveautes.md`, écrit à la main : une section `## AAAA-MM-JJ` par date, la plus récente en
     haut ; au plus quatre lignes, chacune courte (70 caractères au plus), un émoji qu'Android 8 affiche en tête, des
     mots simples, au vouvoiement, sans numéro de tâche, de session ni de fichier (réponse 5 : « Réduit les texts,
     trop IA slop, utilise plus d'émoji et dit des choses simple ») ; un test le vérifie (`WhatsNewFileTest`) ; rien
     pour un changement invisible ; pas de numéro de version (il n'est pas connu à l'avance, ADR-059).
  2. La session qui fait un changement visible écrit sa ligne dans le même commit, avant le dernier build ; le Master
     relit les lignes au passage dans `main`.
  3. `WhatsNewTask` et la lecture du journal par `appSourceFingerprint` disparaissent ; le fichier, dans `app/src/main`,
     entre dans l'empreinte comme le reste.
  4. « Plus ▸ Nouveautés » : une page entière, les 5 dernières dates en clair, la version installée en tête.
  5. La CI écrit en tête de la note de chaque release `android-<version>` les 10 dernières dates du fichier, entre
     `<!-- nouveautes -->` et `<!-- /nouveautes -->`, puis le paragraphe technique.
  6. La fenêtre « Mises à jour » montre les lignes de la note de la release proposée qui ne sont pas dans le fichier
     installé, six au plus ; aucune : « 🔧 Petites corrections : rien ne change à l'écran ».
- **Conséquences** : retoucher le journal ne change plus le numéro de version ; la règle de `CLAUDE.md` devient
  « écrire la ligne de `nouveautes.md` avant le dernier build » ; une ligne oubliée ne se voit pas dans l'application
  (relecture du Master) ; une ligne reformulée d'une version à l'autre paraît comme nouvelle dans « Ce qui change » ;
  aucune requête de plus (le champ `body` est déjà dans la réponse de l'API) ; la page de la release sur GitHub devient
  lisible par une personne qui arrive par le lien.
- **Alternatives rejetées** : la fenêtre d'aujourd'hui, aussi haute que l'écran (réponse 5 B) ; filtrer le journal
  (ses titres restent des notes de développement) ; un numéro de version
  par section (inconnu à l'avance) ; une page web des nouveautés (réseau nécessaire).

### ADR-… — APK de release : R8 sans renommage et bibliothèques natives compressées, un seul APK pour tous (34 Mo)

- **Date / statut** : 2026-12-08 — Proposé (P41.19 ; spec § 4, aperçu 19), réponse 7 : A ; essais sur téléphone avant
  la première version publiée ainsi. Remplace le point 3 d'ADR-027 (« R8 désactivé par défaut ») et
  `docs/specs/release.md` § 4.
- **Contexte** : A2, « Un APK deux fois plus léger ». L'APK publié de la 0.4.292 fait 83,2 Mo : 62,3 Mo de
  bibliothèques natives non compressées (trois familles de processeurs) et 16,4 Mo de code non compacté. R8 tourne déjà
  dans le type de build `benchmark` (ADR-057). Contraintes : le lien fixe de « Partager l'app » (ADR-137), la version
  passerelle 0.4.231 (ADR-122), le contrôle sur émulateur de ce qui est publié (ADR-117), l'archive du Drive.
- **Décision** :
  1. Type de build `release` : `isMinifyEnabled` et `isShrinkResources` à vrai, `-dontobfuscate` dans
     `app/proguard-rules.pro` ; la propriété `toolmap.minify` disparaît.
  2. Tous les types de build : `packaging.jniLibs.useLegacyPackaging = true` (bibliothèques compressées dans l'APK,
     décompressées à l'installation).
  3. Un seul APK publié pour tous les téléphones (`ToolMap-release-<version>.apk` et sa copie `ToolMap.apk`), x86_64
     compris pour que l'émulateur de la CI lance l'APK publié lui-même, et armeabi-v7a pour les vieux téléphones
     32 bits (remarque de l'utilisateur à la réponse 7).
  4. La mise à jour demande deux fois la taille de l'APK en place libre (les bibliothèques sont décompressées à
     l'installation).
- **Conséquences** : 34,3 Mo à télécharger au lieu de 83,2 (−59 %), par la mise à jour comme par le lien de « Partager
  l'app » ; 57 Mo occupés sur le téléphone au lieu de 83 ; l'APK de debug passe à environ 47 Mo ; les traces de pile
  gardent les noms (des numéros de ligne peuvent être décalés), le fichier de correspondance n'est pas gardé ; le risque
  propre à R8 porte sur ce que l'émulateur ne fait pas : essais sur téléphone avant de publier ; pour la taille, rien
  ne change dans `ci.yml`, `smoke.sh`, `drive-mirror.ps1` ni `GitHubReleases`.
- **Alternatives rejetées** : en plus, un APK par famille pour la mise à jour intégrée (réponse 7 B : 17 Mo de moins
  par mise à jour, mais trois fichiers de plus par release et un APK jamais lancé par l'émulateur) ; l'idée d'origine,
  un APK arm64 et un autre pour les anciens téléphones et les émulateurs (réponse 7 C : le lien fixe devrait choisir, l'APK le plus téléchargé ne serait jamais lancé par l'émulateur, et les
  versions installées ne lisent que le nom actuel) ; retirer x86_64 de l'APK publié (9,5 Mo de moins, mais plus de
  contrôle sur émulateur de l'APK publié) ; un AAB (pas de magasin) ; R8 avec renommage (65 Ko de moins, traces
  illisibles sans un fichier de 107 Mo par build).

### ADR-… — Mise à jour : vérifier qu'une version va sur le téléphone avant de la proposer, et suivre chaque échec dans GitHub ; le minimum d'Android ne monte que par une décision écrite

- **Date / statut** : 2026-12-08 — Proposé (P41.18 ; spec § 3.8 à § 3.10, aperçus 27 à 31), sur la remarque de
  l'utilisateur à la réponse 7. Complété le 2026-12-09 : une release sans la ligne n'est pas proposée ; réponses 9 et
  10 : A, chaque échec suivi dans GitHub, un ticket par cause, une ligne par téléphone et par version (réponse 9) ;
  précisé le même jour aux 8ᵉ, 9ᵉ et 10ᵉ contre-essais (statuts d'Android 14, file d'essai, fusion dans la file, noms de
  paquets ; code d'Android lu en nom ou en nombre, « Installation refusée » pour une vraie autre clé seulement ; les
  autres conflits). Réponses 11 et 11 bis du 2026-12-12 : A, « Pas pour ce téléphone » pour un conflit de nom et pour
  les autres conflits. Complète ADR-007 (minSdk 26), ADR-094 et ADR-104 (mise à jour depuis GitHub), ADR-116 (un genre
  de rapport de plus, pour un échec prévu) et ADR-137 (lien fixe de « Partager l'app »).
- **Contexte** : « Certain utilisateur ont de vieux téléphone, fait vérifier les versions avant toute installation »
  (réponse 7, 2026-12-08). Aujourd'hui, ToolMap propose toute version plus haute ; une version qui demanderait un
  Android plus récent ou une autre famille de processeur serait téléchargée, puis refusée par Android
  (`STATUS_FAILURE_INCOMPATIBLE`), et ToolMap conseillerait de désinstaller pour installer une version qui ne s'installe
  pas : le refus est pris pour celui d'une autre clé (`UpdateController.kt:219`), comme le serait un conflit de nom avec
  une autre application du téléphone, qui arrive dans le même statut que l'autre clé (`STATUS_FAILURE_CONFLICT`). Lu
  dans le code d'Android 14 : il refuse un APK dont le `minSdk` dépasse le téléphone, qui n'a les bibliothèques d'aucune
  de ses familles de processeur (bibliothèques extraites à l'installation), signé par une autre clé, qui déclare un nom
  qu'une autre application tient déjà, de numéro plus bas, ou faute de place ; il ne vérifie pas les `uses-feature`.
- **Décision** :
  1. La CI tire de l'APK publié (`aapt2 dump badging`) son `minSdk` et ses familles de processeur, et les écrit dans la
     note de la release : `<!-- toolmap: minSdk=26 abis=arm64-v8a,armeabi-v7a,x86_64 -->` ; sans eux, l'étape échoue.
  2. ToolMap lit cette ligne dans la réponse de l'API qu'il lit déjà (`body`) et propose la plus haute version, plus
     haute que l'installée, **qui va sur le téléphone** (`Build.VERSION.SDK_INT`, `Build.SUPPORTED_ABIS`) ; une version
     qui ne va pas n'est jamais téléchargée, et l'utilisateur le sait : un bandeau, une fois, puis la ligne de « Mises
     à jour » (réponse 9 : A).
  3. Sans la ligne, la version n'est pas proposée : rien ne se télécharge sans vérification ; une note réécrite à la
     main qui l'a perdue est signalée comme bogue (`Problems.report("update.requirements", …)`). Un refus
     `STATUS_FAILURE_INCOMPATIBLE`, rare désormais (ligne fausse, règle d'un Android plus récent), est dit simplement
     (« 📵 Pas pour ce téléphone ») et la version est retenue pour ne plus être proposée. Dans `STATUS_FAILURE_CONFLICT`,
     seule une vraie autre clé (`INSTALL_FAILED_UPDATE_INCOMPATIBLE` en tête du message) garde le message de la clé ; un
     conflit de nom avec une autre application du téléphone (`INSTALL_FAILED_CONFLICTING_PROVIDER`,
     `INSTALL_FAILED_DUPLICATE_PERMISSION` ; réponse 11 : A) et un autre conflit (paquet déjà là ou en double,
     utilisateur partagé, ancienne version impossible à retirer : d'après le code d'Android 14, aucun ne peut arriver à
     ToolMap ; réponse 11 bis : A) donnent aussi « 📵 Pas pour ce téléphone », la version retenue : un nouvel essai
     serait refusé de même.
  4. « Partager l'app » dit pour quelles versions d'Android est la version du lien, le message envoyé aussi ; un
     téléphone trop ancien peut aussi envoyer sa propre version, l'APK installé, sans copie (réponse 10 : A).
  5. Le `minSdk` ne monte, et une famille de processeur ne sort de l'APK, que par un ADR, une fois cette vérification
     publiée et installée (au moins une version publique avant) ; armeabi-v7a reste.
  6. Chaque échec sur un téléphone devient un rapport automatique d'un genre nouveau, `UPDATE`, par le chemin d'ADR-116
     (file du téléphone, serveur de coordination, `problems.yml`), une fois par version refusée et par téléphone : la
     version écartée avant l'offre, et le refus d'Android à l'installation, lu dans son statut et dans le code en tête
     de son message, son nom ou, quand Android ne le nomme pas, son nombre (le refus du vérificateur d'applications,
     Play Protect, arrive en `STATUS_FAILURE_ABORTED` comme l'annulation, et seul `INSTALL_FAILED_ABORTED` est une
     annulation) ; pas de rapport pour la place, l'annulation, le réseau. Chaque échec est suivi dans GitHub : un ticket
     par cause, précisée par ce qui n'est pas tenu (Android demandé, familles de processeur, code d'Android), une ligne
     par téléphone et par version, étiquettes `rapport-auto` et `echec-mise-a-jour`, jamais rouvert. Rien de privé :
     modèle et versions, mots de listes fixes, message d'Android nettoyé par `ProblemScrubber`, puis les noms d'autres
     applications remplacés par `<paquet>`. Deux rapports fusionnés dans la file gardent chaque version refusée ; un
     rapport né d'un réglage d'essai reste dans une file à part, jamais envoyée ; l'écart d'une version s'écrit aussi au
     journal du téléphone (`update.unfit`) (réponse 9 ; spec § 3.10).
- **Conséquences** : aucune requête de plus ; un vieux téléphone garde sa version au lieu de perdre ToolMap ; rien ne
  se télécharge sans vérification (une release sans la ligne n'est pas proposée, et une release d'avant cette fonction
  n'est jamais plus haute qu'une version installée qui vérifie) ; une bibliothèque qui relèverait son minimum
  (MapLibre, WebRTC, CameraX) fait de la hausse une décision écrite ; les échecs se suivent dans GitHub, avec les
  modèles et les versions des téléphones restés en arrière.
- **Alternatives rejetées** : un fichier de plus par release (`.json`) : une requête et un fichier à archiver de plus ;
  lire le `minSdk` et les familles de processeur dans l'APK téléchargé, avant de le confier à Android (faisable, mais un
  vieux téléphone télécharge 34 Mo pour rien) ; proposer sans vérification une release sans la ligne (34 Mo, puis le
  refus d'Android) ; ne rien vérifier et seulement corriger le message (l'utilisateur télécharge 34 Mo pour rien à
  chaque recherche) ; un ticket par version refusée (la CI publie une release à chaque push : un ticket de plus à chaque
  push pour les mêmes téléphones) ; un rapport à chaque recherche (le même téléphone renverrait le même échec à chaque
  lancement) ; rouvrir un ticket fermé comme un bogue (la version installée ne dit rien d'un échec de mise à jour) ;
  tenir tout `STATUS_FAILURE_ABORTED` pour une annulation (un refus de Play Protect y arrive aussi dans Android 14) ;
  marquer un rapport d'essai dans la file au lieu d'une file à part (un rapport d'essai et un vrai de même empreinte se
  fusionneraient : un vrai échec resterait sur le téléphone, ou un essai partirait) ; garder « Installation refusée »
  pour tout `STATUS_FAILURE_CONFLICT` (pour un conflit de nom, désinstaller ToolMap ne servirait à rien : la nouvelle
  version serait refusée de même) ; « Téléchargement interrompu » pour un conflit de nom ou un autre conflit
  (réponses 11 B et 11 bis B : une cause fausse, et une invitation à réessayer pour un refus de même après 34 Mo) ;
  « Installation refusée » pour les autres conflits (réponse 11 bis C : une cause fausse, et un conseil qui n'est pas
  sûr de les régler).

## 9. P41.20 : l'entretien de la documentation

### 9.1 `docs/specs/ui-index.md`

Remis d'accord avec le code de la 0.4.293 par lecture (rien n'a tourné sur un émulateur : la session cloud n'en a pas) ;
l'en-tête le date. Ce qui change :

- **§ 1, navigation** récrite : l'`enum Screen` de 17 écrans de `MainActivity.kt`, la pile des écrans ouverts
  (`ui/BackStack.kt`), la navigation propre au mode « Opération » (`operation/OperationNav.kt`) et un tableau des modes
  posés sur la carte (panneaux et outils, avec ce que fait Retour dans chacun).
- **§ 2 à § 8** mis à jour écran par écran (barre du bas, pastilles, panneaux, fiche d'un élément, menu principal et
  ligne « Plus », Positionnement, Cartes et calques, traces, croquis, autres écrans) ; **§ 7.1 nouveau**, le mode
  « Opération » (P39, dans tous les APK depuis ADR-146) ; **§ 8** recompté : 65 réglages dans `SettingsEntries.kt`.
- **§ 0 et § 9** : nouveaux identifiants. **O1** (haute) : aucune couche de l'opération sur la carte, ni positions, ni
  noms, ni croquis, ni waypoints, alors que des textes du mode parlent déjà de la carte ; **O5** (moyenne) : envoi,
  messages, alerte, « Réglages » et « Aide » du ⋮ de l'opération pas encore codés ; **O2 à O4** (basses) : « Aucun
  groupe » dans Positionnement pendant une opération, « Quitter ToolMap ? » qui ne nomme pas son partage, pas de
  pastille du partage sur la carte. **V4** (moyenne) : l'aide « Vie privée et données » dit qu'aucun rapport de
  plantage n'est envoyé et que le partage va de téléphone à téléphone, alors que les rapports automatiques partent par
  le serveur de coordination (P36) et que les positions passent par ce serveur ; « Prise en main ▸ Cartes » cite deux
  entrées qui n'existent plus. **V5** (basse) : l'ancien nom « Sélectionner et enregistrer une zone » (§ 9.4).
- **§ 10** (vérification sur émulateur du 2026-10-15) gardé tel quel, avec une phrase qui le dit historique.
- **§ 11 nouveau** : les 32 lignes du plan que le code contredit, chacune avec sa preuve (fichier et ligne) ; voir
  § 9.3.
- Cinq lignes de tableau mal formées (une colonne de trop : T1b, T2, T3, C12 et la ligne de BACKUP) réparées ; tous
  les tableaux ont désormais le même nombre de colonnes à chaque ligne.

Non vérifié : ce qui dépend de la console Firebase (secrets, envoi réel des rapports, en attente de P36.5) ; les
réglages ajoutés depuis le 2026-10-21 ne sont pas suivis un à un dans leur historique (seul le compte de § 8 l'est).

### 9.2 `docs/RECETTE.md` : des lignes du plan aux essais R13 à R75

Nouvelle section « Reprises de P1 à P16 (2026-12-08) », onze tableaux par thème au format de R1 à R12 (depuis la
version 0.4.292, état « à essayer ») ; chaque libellé vient de `strings.xml` après lecture du code, chaque geste part de
la carte. Aucune coordonnée ni nom de lieu. La section « Pas encore repris ici » disparaît ; la ligne 3 ajoute « GPS et
capteurs, batterie, carte SD, gestes au doigt ». Les 56 lignes du plan en font 58 (deux lignes portent chacune deux
tâches collées : P11.4 et P11.6 à la ligne 203, P13.5 et P13.7 à la ligne 227 de `docs/PLAN.md`), 60 avec P2.1 et P2.5
(marquées ⚑) ; 59 deviennent les 63 essais.

Renvois à écrire dans `docs/PLAN.md` (au Master) :

| Plan | R | Plan | R | Plan | R |
|---|---|---|---|---|---|
| P1.1 | R13 | P5.2 | R33, R34 | P9.6 | R56 |
| P1.4 | R14 | P5.3 | R35 | P9.7 | R57 |
| P1.5 | R15, R16 | P5.5 | R36 | P10.1 | R58 |
| P1.6 | R17, R18 | P6.1 | R37 | P10.2 | R59 |
| P1.7 | R19 | P6.2 | R38 | P10.4 | R60 |
| P1.8 | R20 | P6.3 | R39 | P11.2 | R61 |
| P2.1 ⚑ | R21 (avec un ordinateur et QGIS) | P6.4 | R40 | P11.3 | R62 |
| P2.2 | R22 | P7.2 | R41 | P11.4 | R63 |
| P2.3 | R23 | P7.3 | R42 | P11.6 | R64 |
| P2.4 | R24 | P7.6 | R43 | P11.7 | R65 |
| P2.5 ⚑ | R25 (avec un second appareil) | P8.3 | R44, R45 | P11.8 | R66, R67 |
| P3.1 | R26 | P8.4 ⚑ | R46 (trois téléphones par le serveur) | P11.9 | R68 |
| P3.2 | R27 | P8.6 | R47 | P11.10, P11.11 | R69 |
| P3.3 | R28 | P8.7 | R48, R49 | P12.3 | R70 |
| P4.1 | R29 | P8.8 | R74 (avec P13.8) | P13.2, P13.5 | R71 |
| P4.2 | R30 | P9.1 | R50 | P13.4 | R72 |
| P4.5 | R31 | P9.2 | R51 | P13.7 | R73 |
| P4.6 | R32 | P9.3 | R52 | P13.8 | R74 |
| | | P9.4 | R53, R54 | P14.2 | R75 |
| | | P9.5 | R55 | | |

**Non repris** : P8.1 (mode direct WebRTC à deux téléphones sur le même Wi-Fi) : inaccessible dans la version
publique, où les groupes « Entre amis » passent toujours par le serveur intégré (ADR-033) ; l'échange d'un message est
couvert par R71. P4.3 et P4.4 (étapes de l'assistant, sans critère sur téléphone) servent en chemin dans R29 à R31.
P10.3 (clé, licence, release) n'est pas un essai sur téléphone.

**Hors de la consigne, à trancher par le Master** : des lignes ✅ du plan qui parlent encore du téléphone (P12.2,
P14.3, P14.9, P15.5, P16.1, P16.4) ; le critère global de P7 (10 km = 200 mm ± 0,5 % au 1:50 000, imprimé à 100 %,
vérifiable seulement sur papier) ; des lignes 🔄 après P16 qui parlent du téléphone sans renvoi R (P17.11, P30.3,
P36.10, P39.7, P41.8), non relues ici. Le partage par le serveur a déjà été essayé sur téléphone (journal, sessions 53,
54, 84 et 89) : R71 et R72 sont peut-être en partie faits ; à demander à l'utilisateur avant de les marquer.

### 9.3 Lignes du plan que le code contredit

À corriger dans `docs/PLAN.md` (au Master) : la liste complète est le **§ 11 de `docs/specs/ui-index.md`**, 32 lignes
dans l'ordre du plan (de P0.3 à P39.8), chacune avec ce que dit le plan, ce que fait le code et sa preuve (fichier et
ligne de la 0.4.293). Elle réunit ce qu'ont relevé les deux sous-agents : celui de l'index en lisant le code écran par
écran, celui de `RECETTE.md` en récrivant chaque essai ; les six lignes trouvées par le second seul (P1.4, P2.4, P3.3,
P8.3, P8.4, P8.8) y ont été ajoutées avec leur preuve. Les essais R13 à R75 suivent déjà le code.

Les plus visibles : « Quitter » remplacé par « Partager l'app » (P11.6, ADR-137) ; le favori fourni « IGN Topo 8–16,
Plan 1–7, Pentes » devenu « Rando été » et « Rando Hiver » (P3.3, P12.3, ADR-107) ; plus de maillage ni de code de
réponse dans la version publique, le serveur relaie (P8.3, P8.4, P8.8, ADR-033) ; plus de pré-version de debug
(P0.3, P10.4, P31.2 à P31.4, ADR-121) ; le « SOS » devenu « Envoyer une alerte au groupe » (P8.6, P8.7, P10.2, P17.5, P18.3 ; P22.1) ;
l'impression sans aperçu ni modèle, ni « Ajuster le zoom » (P7.2, P7.6, ADR-061).

Hors du plan, même genre d'écart : `docs/specs/group-hierarchy.md`, ligne 1608, dit encore les types `release` et
`benchmark` compilés « sans le mode », ce qu'ADR-146 a changé (le mode est dans tous les APK). Et deux défauts de forme
du plan : P11.4 et P11.6 collées à la ligne 203, P13.5 et P13.7 à la ligne 227 (`||`).

### 9.4 Trouvés en passant (changements visibles : aperçu d'abord)

- **Ancien nom de la zone encore à l'écran** (V5 de l'index) : « Sélectionner et enregistrer une zone » (`maps_save_area`) reste le
  texte du bouton des pages vides « Téléchargements » et « Stockage hors ligne », et de l'avertissement d'impression
  `print_missing_hatched`, alors que le panneau s'appelle « Enregistrer une zone ».
- **Mauvais nom de bouton** : `watch_note`, sous « Alerte de proximité », dit que « Tout arrêter » retire l'alerte ; le
  bouton de la notification s'appelle « Arrêter les alertes ».
- R49 répond aussi à la première moitié de P22.4 (alerte reçue écran éteint, sans partager sa position) ; R19
  rappelle que les cartes du fichier de test peuvent arriver décochées (« Déjà présente », ADR-031) ; R69 signale
  l'entrée « Diagnostic des tuiles » de l'APK de debug.

## 10. Suggestions pour `CLAUDE.md` (au Master)

1. **§ « Numéro de version »**, si la décision des « Nouveautés » est prise : remplacer « Le titre et l'objectif d'une
   entrée du journal entrent dans l'APK (« Nouveautés ») : **écrire l'entrée du journal avant le dernier build** » par
   « Un changement visible s'écrit en une ligne pour l'utilisateur dans `app/src/main/assets/nouveautes.md` (courte, un
   émoji en tête, des mots simples : `docs/specs/app-update.md` § 3.5), dans le même commit, **avant le dernier
   build** ; le journal n'entre plus dans l'APK ni dans le numéro ».
2. **Tableau « Documents de référence »** : ajouter `docs/specs/app-update.md` (« Mise à jour intégrée : autorisation
   avant le téléchargement, reprise, installation sans confirmation, notification, Nouveautés ; APK plus léger (P41.18,
   P41.19) ») et `docs/RECETTE.md` (« Liste unique des essais sur téléphone, R1 à R76 : à tenir à jour, skill
   `recette-telephone` »), qui n'y est pas.
3. **§ « Stack technique », types de build** : « `release` (pas avant la fin du test QGIS, P38.6) » est dépassé (la
   release est publiée depuis P38.6, ADR-121) ; avec la décision de l'APK : « `release` (l'APK publié : R8 sans
   renommage, bibliothèques compressées, environ 34 Mo) ».
4. **§ « Commandes »** : ajouter `./gradlew :app:assembleRelease` (APK de release non signé sans les variables de la
   clé ; mesure de taille).
5. **§ « Stack technique »**, après « minSdk 26 (ADR-007) » : « ; il ne monte, et une famille de processeur ne sort de
   l'APK, que par un ADR, une fois la vérification de la mise à jour installée (vieux téléphones, cinquième décision du
   § 8) ».

## 11. Pour le Master

- Je n'ai pas pu répondre à vos messages : `SendMessage` répond 401, et `send_message` demande une confirmation de
  l'utilisateur sur un appareil approuvé (une question à l'utilisateur, que la consigne exclut). Ce rapport et les
  commits poussés sont ma réponse ; les §§ 12 à 21 disent ce qui a changé à chaque tour.
- Les réponses 8 à 10 du 2026-12-09 sont intégrées (§ 17), les réponses 11 et 11 bis du 2026-12-12 aussi (§ 21) : « Pas
  pour ce téléphone » pour un conflit de nom avec une autre application du téléphone comme pour les autres conflits, la
  version retenue. Toutes les questions ont leur réponse : la conception est prête, choix reçus ; le code attend votre
  feu vert. Les émojis seront montrés à l'utilisateur avant la release (P41.18.11, essai R76).
- `docs/PLAN.md` : lignes P41.18.1 à P41.18.12 et P41.19.1 à P41.19.4 (§ 7 ; P41.19.3 retirée), P41.20 ✅, renvois R
  (§ 9.2, et R76 pour P41.18.11), lignes contredites (§ 9.3, soit le § 11 de l'index).
- `docs/DECISIONS.md` : numéroter les cinq décisions du § 8 ; toutes ont leurs réponses (pour la cinquième, les
  réponses 7, 9, 10, 11 et 11 bis) ; la cinquième porte aussi le suivi des échecs dans GitHub (réponse 9) et complète
  ADR-116.
- `docs/JOURNAL.md` : l'entrée de cette session (non écrite ici, consigne § 2), avec les réponses du 2026-12-08, du
  2026-12-09 et du 2026-12-12.
- Un test de l'application est instable : `MeasureViewModelTest`, « a line is kept as a route or as a track and the tool
  closes », rouge au run de 4b51a2f (§ 21, « La CI »). Il attend la ligne écrite dans la base, puis vérifie l'outil
  fermé, que `save()` ne ferme qu'après l'écriture. À corriger du côté du code : attendre `!vm.ui.value.active`.
- Le suivi des échecs (spec § 3.10) : le premier ticket ne s'ouvre qu'une fois le code sur `main` et la mise en place de
  `docs/specs/problems.md` § 5 faite (règles publiées, compte lecteur, secret) : à vérifier alors. Les §§ 1 à 6 de
  `problems.md` sont à reprendre avec ce code (spec § 3.10, « Ce que cela demande au code »).
- Hors de cette conception : le message d'un rapport d'un autre genre (`ERROR`, plantage) peut lui aussi nommer une
  autre application du téléphone, car `ProblemScrubber` laisse passer les noms de paquets (§ 18, point 3) ; le
  remplacement par `<paquet>` n'est prévu ici que pour les rapports `UPDATE`. À étendre ou non, du côté d'ADR-116.
- Règle 11 (licences des cartes) : aucune image de cette session ne montre le SCAN 25. Les deux pages plus anciennes qui
  montrent la carte IGN (`docs/previews/p31-mise-a-jour-emulateur.html` et
  `docs/previews/design-00-style-emulateur.html`, § 17) sont traitées par vous sur la branche de conception, avec les
  autres pages : je n'y touche pas.
- `docs/idees-futur.md`, si l'utilisateur la veut : « Envoyer ma version » sur tous les téléphones, pour installer
  ToolMap sans réseau (en montagne), et pas seulement sur un téléphone trop ancien.
- La « page d'essais » (hors du dépôt) : la régénérer depuis `docs/RECETTE.md` (R1 à R76).
- La Library : enrichir la fiche `maj-auto-github` une fois le code vu sur un téléphone (§ 5) ; la vérification du
  téléphone (cinquième décision) y a aussi sa place.
- `docs/BRIEF-p41-mise-a-jour.md` est à supprimer à la fin de la conception P41 (sa propre consigne).

## 12. Essais sur l'émulateur et réponses de l'utilisateur (2026-12-08)

2026-12-08, après l'essai de la session maître sur l'émulateur : aperçus 14 et 16 refaits à la taille réelle de la
fenêtre « Nouveautés » (presque toute la hauteur, 24 dp sur les côtés, la carte assombrie visible sur les bords
seulement, le texte qui défile ; marges prises de la description de l'essai, sans la capture). Une fenêtre de Material 3
n'est haute que si son texte est long : avec les trois dates de l'exemple, la 16 restait à mi-hauteur. 15 et 16
montrent donc les cinq dernières dates, comme le prévoit la spec (deux dates réelles ajoutées, 10 et 5 novembre) : **la
15 change aussi**, son contenu seulement. Question 5 récrite (seul le contenant change : une page avec la flèche de
retour, ou une fenêtre haute avec « Fermer ») ; tableau des images et spec § 3.5 alignés ; les 16 autres images sont
identiques à l'octet près.

2026-12-08, second essai de la session maître (mesures sur sa capture de l'émulateur, 1080 × 2400, 420 dpi) : dans
les aperçus 14 et 16, la fenêtre « Nouveautés » va maintenant du haut au bas de l'écran, titre à 4 % de la hauteur et
« Fermer » à 95 %. Elle laisse 46 dp de chaque côté (11 % de la largeur), soit environ 40 caractères par ligne, et
recouvre la barre du bas, assombrie, dont seuls le « M » de « Menu » et la fin de « Position » dépassent. Le texte est en
14 sp, avec l'espacement des lettres de Material 3 : les deux premières lignes de la 14 coupent comme sur la capture.
La 15 ne change pas. Question 5, tableau des images et spec § 3.5 : « aussi haute que l'écran ».

2026-12-08, réponses de l'utilisateur transmises par la session maître (A aux questions 1 à 7) : écrites mot pour mot
sous chaque question ; dans la spec, les variantes A deviennent la conception retenue. Sur ses deux remarques : tous
les textes de la mise à jour récrits, courts, avec un émoji d'Emoji 1.0 au plus (spec § 6 ; aperçus 20 à 26 et 34 à
37 ; la page « Nouveautés » avant / après : 33), et la vérification que la version va sur le téléphone (spec § 3.8 :
version d'Android et `minSdk`, famille de processeur ; clé, numéro, place et empreinte l'étaient déjà ; Android ne
vérifie pas les `uses-feature`), avec ce que voit un téléphone trop ancien (27 à 29) et « Partager l'app » (§ 3.9, 30 à
32). Trois questions nouvelles, 8 à 10. Découpage (§ 7 : P41.18.9 et P41.18.10 ajoutées, P41.19.3 retirée) et
décisions (§ 8 : une cinquième) mis à jour. Les 19 premières images sont identiques à l'octet près.

## 13. Contre-essai de la 3ᵉ version (aa27fb2)

2026-12-08, contre-essai de la session maître sur la 3ᵉ version (aa27fb2) : ses 20 points, corrigés dans 1d9f3a0
(aperçus) et dans le commit de ce paragraphe (spec, questions, rapport).

1. **Installation (37 ; spec § 3.3, § 6).** « ToolMap va se fermer pour s'installer. Rouvrez-le ensuite. », le même
   texte dans la fenêtre d'installation et dans la fenêtre « prête » d'après une activité ; rien ne promet de retour, et
   la spec dit pourquoi : Android ne rouvre pas ToolMap, et sans notifications (Android 13 et plus) rien d'autre ne le
   dit.
2. **PDF géoréférencé (20, 33 ; spec § 3.5).** « 🖨️ PDF géoréférencé pour QGIS : à activer dans « Qualité et
   marges » ». La règle d'écriture dit maintenant qu'une option désactivée au départ se dit « à activer » ; l'exemple
   « vos impressions s'ouvrent dans QGIS » est retiré.
3. **Confirmation d'Android (20, 22).** « 📲 Android 12 et plus ne demande plus de confirmer chaque mise à jour » :
   c'est la seule chose qui disparaît, l'utilisateur touche toujours « Mettre à jour » ; les cas où Android demande
   encore restent dans la spec (§ 3.3). La règle dit aussi qu'on n'écrit pas « tout seul » ce que l'utilisateur fait.
4. **Mardi 15 décembre.** « mar. 15 déc. » et « mardi 15 décembre » dans 09, 12, 23, 24, 36 et dans la nouvelle 38.
5. **« Rechercher » (28).** Rendu à côté de « Fermer », comme aujourd'hui sans offre (`UpdateViews.kt:163-169`) ; dit
   dans la légende, la question 9, la spec (§ 3.6, § 3.8, § 6) et les critères de P41.18.9.
6. **Date de la version (22 ; spec § 6).** Gardée : « 🎁 La 0.4.293 est là (15 déc.) · 34 Mo ».
7. **Taille (20, 22 ; spec § 3.5).** « 📦 34 Mo à télécharger au lieu de 83 ».
8. **QR de « Partager l'app » (30 à 32).** Le script de la page ajoute le QR dans sa boîte au lieu de la remplacer, comme
   `docs/previews/partager-app/index.html` : boîte blanche de 320 dp aux coins arrondis, et tout le dessous remonte de
   88 px (44 dp). Comparées à `03-A-page.png` : boîte du QR (lignes 446 à 1085, colonnes 92 à 731 de l'image) et cadre
   du lien (lignes 1146 à 1257) aux mêmes pixels. Au-dessus de la ligne nouvelle, 30 est identique au pixel près à la
   section « a » de l'aperçu validé rendue dans ce conteneur ; le PNG validé, rendu ailleurs, n'en diffère que par le
   lissage des lettres.
9. **Refus d'Android (29).** 📵 à la place de l'icône, au-dessus du titre centré, comme 34 et comme l'icône ambre de la
   fenêtre de refus d'aujourd'hui (spec § 3.8).
10. **Notification « prête » (23).** (a) L'avant est dessiné : image 38, « ToolMap 0.4.293 prête à installer » ·
    « Touchez pour installer la mise à jour ». (b) En-tête « ToolMap · maintenant » et petite icône réelle, la flèche de
    téléchargement d'Android (`stat_sys_download_done` ; `stat_sys_download` pour la progression et l'attente), dans 23,
    36, 38 et 09, qui avait le même en-tête ; 24 garde les deux sommets, la petite icône de la notification de fond
    de ToolMap (`ic_stat_toolmap`), dit dans sa légende et la spec § 3.4. L'en-tête réel reste à voir sur un téléphone
    (spec § 5). (c) La légende du tableau des images donne les trois cas : Android 8 à 11, une condition du § 3.3 non
    tenue, ToolMap pas à l'écran au moment d'installer.
11. **Avants cités.** 28 : image 17 (la version proposée quand même) ; 29 : image 39, nouvelle, la vraie fenêtre
    « Installation refusée » (`UpdateViews.kt:243-268`, textes de `strings.xml`, exemple de la 0.5.0) ; 30 à 32 :
    `docs/previews/partager-app/img/03-A-page.png`. Dans les légendes, le tableau des images et la spec (§ 6, § 3.9).
12. **Icône du bandeau (21).** « l'émoji remplace l'icône du nuage » dans la légende ; spec § 6 : « 🎁 à la place de
    l'icône du nuage (`CloudDownload`) », et de même pour 🎉 (25) et 📵 (27).
13. **Retrait suspendu.** La règle vaut pour la page et pour les fenêtres de ToolMap, pas pour les bandeaux ni les
    notifications, où chaque texte tient sur une ligne ; appliquée à 22, 28 et 35, et à « 📱 Vous avez la 0.4.293 »
    dans 20 (spec § 3.5 et § 6).
14. **Cadres de 31.** 30 px entre la ligne et la carte au lieu de 16, et 8 px de marge dans le cadre de la ligne : les
    pointillés ne se touchent plus, « plus » est à distance de son cadre.
15. **« Schéma… ».** Sur chaque écran d'Android dessiné : 03, 09, 12, 23, 24, 36 et 38, avec l'étiquette de la session
    p41-sans-reseau (« Schéma …, pas une capture : son aspect dépend du téléphone et de la version d'Android »).
16. **Petites corrections.** Un seul texte : « 🔧 Petites corrections : rien ne change à l'écran » (légende de 22
    corrigée ; spec et rapport l'avaient déjà).
17. **Émojis des « Nouveautés » (spec § 3.5).** C'est une règle : un émoji qui montre ce qui change, et une liste fermée
    d'émojis fixes pour les sujets qui reviennent (👥 partage de position et groupes, 🗺️ cartes et calques, 📍 points,
    🚶 traces, 🖨️ impression, 📦 taille, 🔧 petites corrections) ; ni point final ni « ! ». L'image 20 suit : 🖨️ pour le
    PDF, 🗺️ pour « Rando été » et « Cartes et calques », « ! » retiré ; ⏯️, 📲, 🛡️, 📤, ↩️ et 🎨 montrent ce qui change
    sur des sujets hors de la liste. `WhatsNewFileTest` vérifiera la ponctuation finale ; le choix de l'émoji se relit.
    Dans les fenêtres, bandeaux et notifications, l'émoji dit l'état, toujours le même (spec § 6).
18. **Image 33.** Une note dans la page, entre 32 et 34, dit que c'est un montage et le montre. Méthode : 15 et 20
    rendues depuis leur section, coupées sous leur légende (à la première ligne sombre de l'image), posées côte à côte à
    28 px d'écart sous « Avant (image 15) » et « Après (image 20) » (Pillow, Liberation Sans gras de 40 px) ; refaite
    après le changement de 20.
19. **Spec § 3.8.** « Les deux refus sont à séparer », avec la raison : `UpdateController.kt:219` traite aujourd'hui
    ensemble `STATUS_FAILURE_CONFLICT` et `STATUS_FAILURE_INCOMPATIBLE`, d'où la fenêtre de l'image 39.
20. **Carte « Envoyer ma version » (31).** Bordée du contour `outline` du thème (#6F8790 : 4,7:1 sur #0C1A20) au lieu
    d'`outlineVariant` (#2C4049 : 1,6:1) ; spec § 3.9.

En plus : le cadre orange du titre de 09 ne couvre plus « 21 / 34 Mo ». Identiques à l'octet près à aa27fb2 : 01, 02,
04 à 08, 10, 11, 13 à 19, 25 à 27 et 34. Tous les émojis restent d'Emoji 1.0 au plus (vérifiés dans `emoji-test.txt`),
et les lignes des « Nouveautés » font 70 caractères au plus (66 pour la plus longue). Chaque image changée a été
regardée après le dernier rendu.

## 14. Contre-essai de la 4ᵉ version (1d9f3a0, 713d71d)

2026-12-09, contre-essai de la session maître : ses 10 points, corrigés dans fec0579 (aperçus) et dans le commit de ce
paragraphe (spec, questions, rapport).

1. **Vérifier avant toute installation (réponse 7 ; spec § 3.7, § 3.8, § 3.9, § 5 et § 7 ; question 9 ; légende de
   29 ; § 7 et § 8 de ce rapport).** Une release sans la ligne `toolmap:` n'est plus proposée : ToolMap propose la plus
   haute version vérifiée qui va, sinon rien. L'utilisateur n'en voit pas plus ; pour qui débogue, c'est un défaut de
   publication (`Problems.report("update.requirements", …)`, un ticket, regroupé par empreinte). La CI échoue si
   `aapt2` ne donne pas les deux valeurs, et une release d'avant cette fonction n'est jamais plus haute qu'une version
   installée qui vérifie : seule une note réécrite à la main peut perdre la ligne. Écarté, et dit dans la spec et
   l'ADR : lire `minSdk` et familles de processeur dans l'APK téléchargé (faisable, mais 34 Mo pour rien). La fenêtre
   29 devient le filet de sécurité, rare : Android refuse une version vérifiée (ligne fausse, règle d'un Android plus
   récent) ; la version est retenue et n'est plus proposée, donc le point rouge de « Menu » s'éteint (29 n'en a pas, et
   la spec le dit). La ligne d'exemple du point 8 est vraie du coup.
2. **Ce qui est vérifié avant de proposer (questions, avant la question 8 ; spec § 3.8).** « version d'Android et
   processeur ». Le tableau du § 3.8 dit maintenant quand ToolMap vérifie chaque chose : avant de proposer (version
   d'Android, processeur, numéro), quand le téléchargement commence (place, `UpdateController.kt:166`), après
   (empreinte) ; la clé ne se voit qu'au refus d'Android.
3. **Point rouge de 39.** `data-dot="1"` : l'offre reste après ce refus (`UpdateController.kt:221` garde `available` ;
   `MapScreen.kt:1861`).
4. **Couleur du texte des fenêtres.** `.db b` ne pose plus de couleur, le gras ne change que la graisse, et les
   `style="color:var(--on)"` de 17, 18, 22 et 28 sont retirés : le corps est en `onSurfaceVariant` (#A9BAC1, relevé au
   pixel dans 17, 22, 28 et 39). Même cause, même correction pour « Rechercher au lancement » (`.swrow` : 17, 18, 22,
   28) et pour « 21 Mo / 34 Mo » de 06 (`.figs`), qui sont aussi dans l'emplacement `text` de la fenêtre, et pour le
   gras de 04, 16 et 34. Seul l'intertitre « Ce qui change » (18, 22) reste en `onSurface`, comme le titre : la spec
   § 6 le dit, avec la règle.
5. **Refus qui ouvrent « Installation refusée ».** Légende de 39 et ligne 39 des questions : « pour un refus de clé ou
   d'incompatibilité, donc aussi pour un téléphone trop ancien ». La spec § 3.8 ajoute que la place mène à « Pas assez
   de place » et les autres échecs à « Téléchargement interrompu » (`UpdateController.kt:235-246`).
6. **« Envoyer ma version » (31 ; spec § 3.9 et § 6 ; ligne 31 des questions).** « Le fichier de l'app pour Android 8
   ou plus, 34 Mo, par Quick Share ou Bluetooth » ; « Android 8 » vient de `applicationInfo.minSdkVersion`, par la
   table des versions d'Android du § 3.8. Espaces insécables dans « Android 8 » et « 34 Mo » : le premier rendu coupait
   entre « 34 » et « Mo ».
7. **« 21 Mo / 34 Mo ».** Le format du code (`update_progress_bytes`, `formatShortFileSize`) dans 09 et 36, dans la
   spec (§ 3.2 point 7, § 3.6, § 6) et dans la question 2.
8. **Deux lignes des « Nouveautés » (20, 22, 33 ; spec § 3.5).** « 🗺️ « Rando été » passe aux photos aériennes à
   partir du zoom 19 » (vrai : `ign-ortho` à partir du zoom 19, `Workspace.kt:189`) et « 🛡️ Une mise à jour que votre
   téléphone refuse n'est plus proposée ». Dans la règle d'écriture, 🛡️ montre « une protection ». 33 refaite : la
   moitié gauche est identique au pixel près, la droite change à partir de la ligne 🛡️.
9. **« Aujourd'hui » (questions).** « images 01, 02, 03, 14, 17, 38 et 39 », avec une phrase pour 38 (la notification
   « prête à installer » ramène à ToolMap, où la confirmation attend) et une pour 39 (un refus de clé comme celui d'un
   téléphone trop ancien : la fenêtre parle de clé et conseille de désinstaller).
10. **« § 3.6 » (23).** Espace insécable.

En plus : la spec § 6 dit que le code garde les tailles de Material (texte 14 sp, titres 24 sp), alors que les aperçus
dessinent depuis la première version le texte des fenêtres en 15 px et leurs titres en 23 px (sauf le texte de 14 et
16, mesuré sur l'émulateur) : un écart de dessin, que je n'ai pas repris pour ne pas changer toutes les fenêtres à ce
tour. Images changées : 04, 06, 09, 16, 17, 18, 20, 22, 23, 28, 29, 31, 33, 34, 36 et 39, chacune regardée après le
dernier rendu ; les 23 autres sont identiques à l'octet près à 1d9f3a0. Aucun émoji nouveau ; la plus longue ligne des
« Nouveautés » fait toujours 66 caractères.

## 15. Contre-essai de la 5ᵉ version (fec0579, b7461e1) : la taille des textes

2026-12-09, point de la session maître : les aperçus ne dessinaient pas les tailles du code (titre des fenêtres en
23 px, leur texte en 15 px avec un interligne de 1,45, boutons en 15 px, sous-titre du bandeau en 12,5 px…). Corrigé
dans 5abe537 (aperçus) et dans le commit de ce paragraphe (spec, rapport, et l'image 03 retouchée après la mesure,
ci-dessous) ; l'écart laissé au § 14 (« En plus ») est fermé.

**La règle.** ToolMap ne change pas la typographie de Material (aucune `Typography` dans son thème). Chaque texte d'un
aperçu est maintenant dessiné à la taille, à l'interligne, à la graisse et à l'espacement des lettres du composant qui
l'affichera, à l'échelle de 1 px pour 1 dp et 1 sp (la page fait 412 px de large et l'image 824, au facteur 2 ; le téléphone 411 dp), « actuel »
compris : les styles de Material pour l'écran de ToolMap, ceux d'Android pour ses écrans à lui (fenêtre d'installation,
notifications, volet, écran d'accueil). Les espacements qui vont avec suivent aussi le code. La spec § 6 donne la règle
et les styles des éléments nouveaux. Seuls la légende au-dessus de chaque image, l'avis « Schéma… », le graphique 19 et
la note du montage 33 gardent leurs tailles : ils ne seront pas dans l'application.

**Ce que suit chaque texte (avant → maintenant, en px de l'aperçu = dp ou sp).**

| Où (images) | Composant du code | Avant | Maintenant |
|---|---|---|---|
| Fenêtres : titre (02, 04 à 08, 10, 11, 14, 16 à 18, 22, 26, 28, 29, 34, 35, 37, 39) | `AlertDialog` de Material (`Controls.kt:191-215`) : `headlineSmall` | 23 sur 28,75, puis 14 | 24 sur 32, puis 16 |
| Fenêtres : texte | `bodyMedium` | 15 sur 21,75 | 14 sur 20, espacement 0,25 |
| Fenêtres : boutons | `labelLarge`, 40 dp de haut dans une cible de 48, 8 dp entre deux, 12 entre deux rangs | 15 ; 4 entre deux | 14 ; 8 entre deux, 20 visibles entre deux rangs (11) |
| Fenêtres : icône, marges | icône 24 dp puis 16 ; texte puis 24 ; marges 24 | icône 26 puis 14 ; 22 ; bas 18 | 24 puis 16 ; 28 (24 + 4 de la cible) ; 24 + 4 |
| Fenêtres : largeur | 280 à 320 dp, celle du contenu (mesuré : 320 dp sur l'émulateur) | 348 pour toutes | 320, et 280 pour 05 ; « Téléchargement de la 0.4.29x » passe sur deux lignes (02, 06 à 08, 35), comme sur l'émulateur |
| « Mises à jour » (17, 18, 22, 28) | deux `Text` à 4 dp (`Column`, `UpdateViews.kt:135-148`) ; « Rechercher au lancement » 12 + 4 dp dessous, rang de 32 dp | un texte et un retour à la ligne ; 15 | deux lignes à 24 dp l'une de l'autre ; 14 sur 20 |
| « Ce qui change » (18, 22), dates en fenêtre (16) | nouveau : `titleSmall`, lignes en `bodyMedium` à 4 dp (spec § 6) | 14,5 ; lignes 14,5 sur 20,3 à 7 | 14 sur 20 medium ; 14 sur 20 à 4 |
| Téléchargement (06 à 08, 10, 35, 37) | barre de 4 dp, 4 dp dessus, 8 dessous ; chiffres en `bodyMedium` (`UpdateViews.kt:206-222`) | 6 et 10 ; 15 | 4 et 8 ; 14 sur 20 |
| Bandeau (01, 13, 21, 25, 27) | `MapPill` : `titleSmall`, `bodySmall` (`UpdateViews.kt:80`, `84`) ; `TextButton` ; bouton ✕ de 48 dp, icône 24 en `onSurface` | 14 ; 12,5 ; ✕ 40 et 22 en `onSurfaceVariant` ; à 140 px du haut, 13 des bords | 14 sur 20 ; 12 sur 16 ; ✕ 48 et 24 en `onSurface` ; 8 dp sous les pastilles (126), 12 des bords |
| Barre du bas (toutes les cartes) | `MainMenu.kt:338-441` : 76 dp, icône 24 dans 56 × 32, 4 dp, `labelMedium` | libellés 15, icônes 26 | 12 sur 16, espacement 0,5 ; icônes 24 |
| Point rouge de « Menu » | 10 dp cerclés de 2 dp, à 2 dp du haut et 13 dp de la fin de la boîte de l'icône ; couleur `error` du thème de nuit | 10 dp à + 9 / 18 ; #F2564B | point de 6 dp dans son anneau, à + 5 / 14 ; #F2B8B5 (l'`error` de Material : `Theme.kt` n'en pose pas) |
| Pastilles de la carte (toutes les cartes) | `MapInfoBoxes.kt:379-434` : 32 dp, 13 sp sur 18, chiffre en medium, mots en `onSurfaceVariant`, icône 16, 6 dp entre deux, coins de 12 dp (le `shapes.small` de ToolMap, `Theme.kt:180`), ombre de 2 dp quand le fond est opaque à 0,9 au moins (`MapInfoBoxes.kt:419-425`) ; barre d'échelle (`MapInfoBoxes.kt:274-284`) : une boîte de la longueur de l'échelle, traits de 2 dp centrés sur ses bords | 17 ; 37 de haut ; icône 22 ; coins de 16, sans ombre ; « 500 m » en `onSurface` ; barre d'échelle 46 | 13 sur 18 ; 32 ; 16 ; coins de 12, ombre de 2 dp ; « 500 m » en `onSurfaceVariant` ; barre : boîte de 63 dp pour 500 m au 1:50 000, 65 dp d'encre (§ 16 ; 67 avant lui) |
| « Nouveautés » d'aujourd'hui (14) | fenêtre, texte en `bodyMedium` | titre 23 ; texte 14 sur 20 (déjà mesuré sur l'émulateur) | titre 24 sur 32 ; texte inchangé |
| « Nouveautés » en page (15, 20, 33) | `ToolMapTopBar` (`TopAppBar` : `titleLarge`, titre à 56 dp du bord) ; nouveau : version en `bodyMedium`, dates en `titleMedium`, lignes en `bodyLarge` | titre à 68 ; 15 ; 16 ; 16 sur 22,7 ; émojis 17 | titre à 56 ; 14 sur 20 ; 16 sur 24 medium ; 16 sur 24, espacement 0,5 ; émojis 16 |
| « Partager l'app » (30 à 32) | `ShareAppScreen.kt` (consigne 16 sur 21,6 et lien 15 sur 20,7 : Chromium place les lignes à 21,6 et 20,7 px, mais dessine chacune sur un pixel entier, donc à 22 et 20 px d'écart ; 21 pour le lien depuis le § 16) ; barre du haut ; nouveau : ligne en `bodyMedium`, carte en `titleMedium` sur `bodyMedium` | titre de la barre à 68 ; ligne 15 sur 21 ; carte 16 et 13,5 ; émoji 24 | titre à 56 ; 14 sur 20 ; 16 sur 24 et 14 sur 20 ; émoji 20 |
| Fenêtre d'Android (03) | mesurée sur la capture « Permission required » de `docs/previews/p31-mise-a-jour-emulateur.html` | 360 de large ; texte 14,5 ; boutons 15 ; appli 6 sous le titre | 348 ; titre 24 sur 28, à 31 dp du haut ; appli à 83 dp, icône 40, nom 16 à 12 dp ; texte 14 sur 20, 28 dessous ; boutons 14, 32 dessous |
| Notifications (09, 12, 23, 24, 36, 38) | modèle d'Android (AOSP : `notification_title_text_size` 14 sp, à la graisse que l'appareil donne au titre, normale sur l'émulateur ; `notification_text_size` 14 sp sur 20, en-tête 12 sp ; marges 16 dp, coins 28, cercle de 24 dp, grande icône 48) | en-tête 12,5 ; titre 15,5 ; texte 14 sur 18,9 ; actions 14,5 ; « · » | 12 sur 16 ; 14 sur 20, à la graisse du texte (§ 16 ; medium avant lui) ; 14 sur 20 ; 14 ; « • » entre l'appli et l'heure, comme Android |
| Volet (09, 23, 36, 38) | SystemUI d'Android 14 : heure 14 sp agrandie 2,57 fois, date 14 sp | 42 ; 14,5 | 36 ; 14 |
| Écran d'accueil (12, 24) | barre d'état 14 sp ; noms des applis 12 sp (Launcher3, profil « Large Phone » : icônes 56 dp) | 13,5 ; 12,5 | 14 ; 12 sur 16 ; l'heure (64) et la date (16) du milieu sont un décor, sans composant : gardées |
| Émojis | dans une ligne : la taille de son texte ; à la place d'une icône de 24 dp : 20 sp, environ 22 dp de dessin (mesuré : 1,1 fois la taille) | 21 dans les bandeaux, 28 en tête de fenêtre, 24 dans la carte | 20 partout où ils remplacent une icône |

**Les mesures.** Captures de l'émulateur, prises en 1080 × 2400 (2,625 px par dp) : celles de
`docs/previews/p31-mise-a-jour-emulateur.html` mesurées ici (02, 05 à 08 dans l'ordre de la page) réduites à 432 × 960
(1,05 px par dp ; ses 00 et 01, en 540 × 1200, 1,3125 px par dp, ne servent qu'au § 16), celle de
`docs/previews/p21-notification-emulateur.html` entière ; contre les nouvelles images (2 px par dp) ; lignes d'encre trouvées par seuil, positions en dp depuis le bord haut de la fenêtre, relevé au
pixel sur chaque capture ; à 1,5 dp près (flou du JPEG, seuils).

| Écran | Mesure | Émulateur | Aperçu |
|---|---|---|---|
| « Mises à jour » (17) | largeur ; hauteur | 320 ; 261,0 | 320 ; 260,0 |
| | titre : haut, hauteur d'encre, largeur de « Mises à jour » | 30,5 ; 22,9 ; 127,6 | 30,0 ; 23,0 ; 127,5 |
| | d'une ligne de version à l'autre (20 + 4 dp) | 24,7 | 23,5 |
| | rang de l'interrupteur : haut, hauteur ; boutons : haut, hauteur | 133,3 ; 31,4 ; 193,3 ; 40,0 | 132,0 ; 32,0 ; 192,0 ; 40,0 |
| « Téléchargement interrompu » (02) | hauteur ; titre sur deux lignes : largeur de la 1ʳᵉ, de l'une à l'autre | 240,0 ; 226,7 ; 33,4 | 240,0 ; 227,5 ; 32,5 |
| | texte : 1ʳᵉ ligne, de ligne en ligne ; boutons | 108,6 ; 20,0 ; 186,7 | 108,5 ; 20,0 ; 186,5 |
| Téléchargement (06) | barre ; « 21 Mo / 34 Mo » ; bouton ; hauteur | 108,6 ; 124,8 ; 182,9 ; 236,2 | 108,0 ; 125,0 ; 182,5 ; 236,0 |
| Bandeau (01) | titre : largeur ; du haut du titre à celui du sous-titre | 170,5 ; 19,1 | 175,5 ; 18,5 |
| Barre du bas (01) | libellés : haut ; largeurs de « Menu », « Cartes », « Traces », « Position » | 50,5 ; 29,5, 36,2, 37,1, 46,7 | 51,5 ; 29,5, 36,5, 37,5, 45,5 |
| Pastilles (01) | de l'une à l'autre | 38,1 | 38,0 |
| Fenêtre d'Android (03) | largeur ; titre ; appli ; 1ʳᵉ ligne du texte ; de ligne en ligne ; libellés des boutons, puis leur écart à la dernière ligne | 348 ; 31,4 ; 82,9 ; 156,2 ; 20,0 ; 258,1 (3 lignes), 61,9 | 348 ; 31,0 ; 83,0 ; 155,5 ; 20,0 ; 297,5 (5 lignes, soit 257,5 pour 3), 62,0 |
| Notification (38 ; capture de `docs/previews/p21-notification-emulateur.html`) | en-tête (« ToolMap », 46 dp de large : 12 sp) ; titre et texte, hauteur d'encre ; de ligne en ligne | 12 sp ; 13,7 ; 20,5 | 12 ; 13,5 ; 20,0 |

Les largeurs : le Roboto de Chromium dessine de 0 à 3 % plus large que le téléphone (0 % pour « Mises à jour », + 2,9 %
pour le titre medium du bandeau) ; aucune image n'en dépend, le titre du bandeau tient toujours sur une ligne. Ces
mesures ont trouvé deux écarts des aperçus, corrigés : dans les fenêtres, la marge sous le titre se confondait avec
celle au-dessus de la barre de progression, qui montait de 4 dp (06 à 08, 10, 35, 37) ; le titre de la fenêtre
d'Android (03) était 2 dp trop haut. Méthode (scripts Python et Pillow) : celle du § 13.

**Les images.** 37 refaites : toutes sauf 19, identique à l'octet près ; 33 réassemblée à partir des nouvelles 15 et
20. Chacune regardée après le dernier rendu : aucun texte hors de sa boîte, les deux boutons de 11 sur deux rangs comme
Material les place quand ils ne tiennent pas sur un (« Après l'enregistrement », puis « Installer maintenant »), 05 à la
largeur la plus petite de Material (280 dp), une espace insécable dans « 34 Mo » de 18 et 22 : en 18, la ligne se
coupe avant « 34 » ; en 22, elle tient sur une ligne. Sans changement de texte ni de couleur, sauf le point rouge
(ci-dessus), le « • » des notifications, le ✕ des bandeaux (`onSurface`), « 500 m » (`onSurfaceVariant`), l'ombre de
2 dp et les coins de 12 dp des pastilles, comme le code.

**La spec et les questions.** Spec § 6 : la règle et les styles (à la place de la phrase sur l'écart de dessin).
Spec § 3.9 : le titre de la barre de « Partager l'app » à 56 dp, comme `ToolMapTopBar` (le `TopAppBar` de Material) le
place et comme le montre la capture de « Cartes disponibles » (`docs/previews/design-00-style-emulateur.html`, 57 dp),
et non à 68 comme dans l'aperçu validé de `partager-app`. Questions : une phrase en tête, « Les textes y ont la taille
qu'ils auront sur le téléphone (1 px de l'aperçu pour 1 dp) ».

**La CI.** Le run de b7461e1 a échoué sur le délai des tests unitaires, sans rapport avec ces documents (cache des
Actions plein, téléchargement de Robolectric bloqué : message de la session maître) ; pas relancé, comme demandé. Le
push de ce point la relance.

## 16. Contre-essai de la 6ᵉ version (5abe537, d2eeef7, 7001b1a) : six points

2026-12-09, six points de la session maître, qui a trouvé justes les tailles des textes. Corrigé dans le commit de ce
paragraphe : `index.html`, 33 images, la question 10 et quatre phrases du § 15.

1. **Changements visibles non annoncés.** Le § 15 (« Les images. ») les cite maintenant tous : le point rouge, le « • »,
   le ✕ des bandeaux en `onSurface`, « 500 m » en `onSurfaceVariant`, l'ombre de 2 dp et les coins de 12 dp des
   pastilles, comme le code (`Theme.kt:180` : le `shapes.small` de ToolMap fait 12 dp ; `MapInfoBoxes.kt:419-425` :
   l'ombre de 2 dp quand le fond est opaque à 0,9 au moins). La ligne « Pastilles » du tableau dit aussi les coins,
   l'ombre et la couleur de « 500 m ».
2. **Le titre de la barre de « Partager l'app ».** La légende de 30 le dit : « titre à 68 dp ; ici à 56, comme dans
   ToolMap ». Pour tenir en deux lignes, elle laisse « Nouveau : la ligne du bas » au cadre en pointillés et dit
   « Texte envoyé » au lieu de « message envoyé avec le lien ». La question 10 a la phrase : « Le titre de la barre est à
   56 dp du bord dans les images 30 à 32, comme ToolMap le dessine aujourd'hui ; l'aperçu validé le mettait à 68. »
3. **La barre d'échelle.** Vérifiée sur deux captures de `p31` (00 et 02 : pastille « 1:195,754 » et barre de 1 km,
   soit une boîte de 32,2 dp d'après `ScaleBar.kt`) : 34,0 dp d'encre sur 00 (540 × 1200), 33,9 sur 02 (432 × 960).
   L'encre déborde donc de la boîte de 1 dp de chaque côté (34,2 attendus), et non de 2 comme dans l'aperçu. La barre
   suit maintenant `ScaleBarGraphic` : une boîte de 63 dp (500 m au 1:50 000) et 6 dp de haut ; deux traits de 2 dp
   centrés sur ses bords, de son haut à 1 px du téléphone (0,38 dp) au-dessus de son bas ; le trait du bas centré là, de
   bord à bord de la boîte. Mesuré dans 01 : 65,0 dp d'encre (67,0 avant), le trait du bas sur 63 ; la pastille
   raccourcit de 4 dp, et « 500 m » commence 6 dp après la boîte, 5 après l'encre, comme dans le code.
4. **La graisse du titre des notifications.** Sur la capture de `p21`, le titre a la graisse du texte, à l'œil comme à la
   mesure. AOSP donne `sans-serif-medium` au style de Material (`TextAppearance.Material.Notification.Title`), mais le
   style DeviceDefault, celui des notifications, le remplace par `config_headlineFontFamilyMedium`, que règle chaque
   appareil : d'où le « medium » du § 15, faux sur l'émulateur. Titre en 400 dans 09, 12, 23, 24, 36 et 38 ; « medium »
   retiré du § 15. Les actions (« Annuler », « Ouvrir ») restent en medium : AOSP leur donne le style du bouton de
   Material (`NotificationAction`), et aucune capture n'en montre. Sur cette capture de jour, l'en-tête, le titre et le
   texte ont aussi la même couleur (#30323B au cœur des traits) ; les aperçus, de nuit, gardent leurs trois gris : faute
   de capture de nuit, il n'y a pas de couleur à relever.
5. **L'interligne du lien.** Le code donne 16 sp sur 21,6 à la consigne et 15 sur 20,7 au lien
   (`ShareAppScreen.kt:75-76` et `124-125`). Chromium place déjà les lignes à 21,6 et 20,7 px (boîtes de ligne mesurées
   dans la page : 21,59 et 20,69, avec `1.35` et `1.38` comme avec les valeurs en px), mais dessine chacune sur un pixel
   entier de la page (2 de l'image) : la consigne à 22 px d'écart, le lien à 20 en 6ᵉ version (lignes de base à 1191 et
   1231 px de l'image, ce qu'a mesuré la session maître). Les interlignes sont maintenant écrits en px, comme dans le
   code : la première ligne du lien remonte de 0,02 px, passe de l'autre côté d'un pixel, et le lien est dessiné à 21 px
   d'écart ; la consigne n'a pas bougé. Le téléphone aussi place chaque ligne sur un pixel entier (2,625 par dp) ;
   aucune capture de cet écran ne permet de le mesurer. Au § 15, « déjà justes » est corrigé.
6. **Trois phrases du § 15.** « la page fait 412 px de large et l'image 824, au facteur 2 » ; les deux échelles des
   captures de `p31` (432 × 960, 1,05 px par dp, pour 02 et 05 à 08, mesurées au § 15 ; 540 × 1200, 1,3125 px par dp,
   pour 00 et 01, qui ne servent qu'ici) et la capture de `p21` entière (2,625) ; « 34 Mo » : en 18, la ligne se coupe
   avant « 34 » ; en 22, elle tient sur une ligne.

**Les images.** 33 refaites : toutes sauf 14, 15, 16, 19 et 20, identiques au pixel près, et 33, faite de 15 et 20.
Comparées pixel à pixel à la 6ᵉ version, elles ne changent que dans la pastille d'échelle (toutes les cartes), le titre
des six notifications, la légende de 30 et le lien de 30 à 32. Regardées après le rendu ; tailles inchangées (37 en
824 × 1912, 19 en 824 × 1226, 33 en 1676 × 1876) ; aucune légende ne coupe son texte.

**La CI.** Le run de 7001b1a (48249141658) était vert, contrôle sur émulateur compris ; le push de ce point la relance.

## 17. Réponses du 2026-12-09 et licences des cartes : conception arrêtée

La session maître a jugé la 7ᵉ version conforme (« Contre-essai de votre 7e version (2770553) : conforme ») ; le run de
2770553 (48281554648) était vert, contrôle sur émulateur compris, la publication écartée par `.conception-privee`. Puis
elle a transmis les réponses de l'utilisateur aux questions 8 à 10 (page de choix du 2026-12-09), mot pour mot :

- question 8 : « les nouveaux textes avec émojis : b, à reprendre — Le format est bon, les icons seront à me faire validé avant release » ;
- question 9 : « un téléphone trop ancien : a, un bandeau, une fois — Et envoie un ticket sur github avec le modèle et sa version qui échoue afin que nous ayons un suivi des échecs » ;
- question 10 : « « Partager l’app », téléphone ancien : a, en plus, « Envoyer ma version » ».

**Ce qui a été fait.**

1. **Les réponses** sont écrites mot pour mot sous chaque question de `questions.md`, avec la lecture de la session
   maître pour la 8 et la 9 ; l'en-tête de `questions.md` le dit.
2. **Réponse 8 : le format retenu, les émojis validés avant la release.** Spec § 6, « Textes retenus ». Pas de nouvel
   aperçu : les images restent celles que l'utilisateur a vues. Tâche nouvelle P41.18.11 (§ 7) : les textes du § 6
   codés avec leurs écrans ; les trois états de « Mises à jour » qui n'ont pas d'aperçu, montrés avant leur code ; un
   test des émojis d'Android 8 ; un écran d'essai de l'APK de debug qui montre tous les textes de la mise à jour avec
   leur émoji, pour que l'utilisateur les voie sur son téléphone, dont la police d'émojis n'est pas celle des aperçus.
   `docs/RECETTE.md` : essai R76 (« à venir », section nouvelle « Mise à jour intégrée ») ; la release attend R76 à
   « bon ».
3. **Réponse 9 : A, et chaque échec suivi dans GitHub** (titre précisé au § 18, point 5). Spec § 3.8 (A retenue, B
   écartée en une ligne) et § 3.10, nouvelle, conçue avec `docs/specs/problems.md` :
   - les échecs qui font un rapport : la version écartée avant l'offre (Android trop ancien, processeur) et le refus
     d'Android à l'installation (pas pour ce téléphone, autre clé, fichier refusé, installation bloquée, autre refus) ;
     pas de rapport pour la place, l'annulation, le réseau, l'empreinte de GitHub, ni pour l'autre clé dans l'APK de
     debug (attendue sur un téléphone d'essai) ;
   - ce qu'il contient : un rapport d'un genre nouveau, `UPDATE`, sans pile : le modèle du téléphone, sa version
     d'Android, la version de ToolMap installée et la version refusée, l'Android demandé, les familles de processeur de
     la version et du téléphone, la cause, et pour un refus le statut de l'installateur, le code `INSTALL_FAILED_…` et
     le message d'Android nettoyé par `ProblemScrubber` ; à part ce message, rien que des versions, des nombres et des
     mots de listes fixes ;
   - quand il part : une fois par version refusée (et par cause) et par téléphone (mémoire
     `update_failures_reported`), par la file du téléphone et le serveur de coordination, comme un bogue ; un rapport
     né d'un réglage d'essai reste sur le téléphone ;
   - le ticket : un par exigence non tenue (pas un par version : la CI publie une release à chaque push), étiquettes
     `rapport-auto` et `echec-mise-a-jour`, les autres téléphones et versions en commentaire, jamais rouvert ; le script
     d'import refuse un rapport hors de ces formes, une version refusée au-dessus de la plus haute release publiée, une
     empreinte qui ne correspond pas à ses champs.

   Tâche nouvelle P41.18.12 (critères JVM, Node et émulateur) ; décision du § 8 complétée (point 6) ; spec § 3.6,
   § 3.7, § 5 et § 7 accordés.
4. **Réponse 10 : A.** Spec § 3.9 (« Envoyer ma version » retenu, B écartée) ; P41.18.10 accordée (aperçus 30 et 31).
5. **Le découpage** (§ 7) : P41.18.11 et P41.18.12 ajoutées, à leur place dans l'ordre conseillé ; P41.18.8 à
   P41.18.10 ne disent plus « si la réponse… ». § 11 accordé.

**Licences des cartes** (règle 11 de `docs/plan-propositions-2026-12.md`, 2026-12-09 ; réponse 1 : « les images avec
le SCAN 25 : a, retirer, refaire sur cartes libres »).

- Les 39 images de cette session (`img/01` à `img/39`) ne montrent pas le SCAN 25 : leur fond de carte est
  `carte.svg`, un dessin inventé (courbes de niveau, forêts, rivière et route tracées à la main, aucun lieu réel) ; les
  écrans d'Android y sont dessinés ; aucune ne reprend une capture de l'application (`index.html` relu : pas d'autre
  image de fond, aucune capture incluse). Rien n'est donc retiré ni refait, et aucune capture de l'application n'est à
  demander pour la conception. `docs/previews/p41-captures` n'est pas dans cette branche (ajouté à la branche de
  conception après c28eaa1).
- Deux aperçus plus anciens que cette session (dans la base de la branche, c28eaa1), que ce rapport et la spec citent
  comme sources de mesures, montrent une carte de l'IGN : `docs/previews/p31-mise-a-jour-emulateur.html` (12 captures
  de l'émulateur du 2026-10-29 : une carte topographique de l'IGN, au 1:195 754, derrière chaque fenêtre de la mise à
  jour) et `docs/previews/design-00-style-emulateur.html` (9 captures : « IGN Cartes » affichée, et la ligne « IGN SCAN
  25 Touristique » de « Cartes disponibles » avec sa vignette). Je ne les retire pas : ils ne sont pas de cette
  session, et la session maître traite les captures de l'application sur la branche de conception, comme celles de
  `docs/previews/p41-captures`. Les citations restent : les mesures ont été prises sur ces captures, et l'historique
  les garde. `docs/previews/p21-notification-emulateur.html`, cité aussi, ne montre pas de carte.
- Pour le code : chaque capture de l'émulateur à comparer aux aperçus se prend sur une carte libre (préambule du § 7).
- Réponses 2 et 3 : la session maître revérifie les conditions de l'IGN pour le SCAN 25 de l'application, et
  OpenSnowMap (« SnowBase Map ») ne change pas ; rien ne change ici.

**Les images.** Aucune n'est refaite : `index.html` et les 39 images sont celles que l'utilisateur a vues.

**Vérifications.** Les réponses de `questions.md` sont identiques, octet par octet, à celles de
`docs/plan-propositions-2026-12.md` (branche de conception, ae2e726) ; rien de privé dans les fichiers modifiés
(adresse, nom, chemin du poste, position réelle) ; le modèle de téléphone de l'exemple du § 3.10 est un modèle du
commerce, comme ceux que portent déjà les rapports automatiques.

**La CI.** Le push de ce point relance le run de la branche ; la publication reste écartée par `.conception-privee`.

## 18. Contre-essai de la 8ᵉ version (a3e4030, ee138b1) : dix points

La session maître a fait le contre-essai de ee138b1 (2026-12-09) : dix points à reprendre avant d'arrêter la conception,
et ce qu'elle a vérifié sans défaut (réponses mot pour mot, émojis en critère, chemin des rapports, genre `UPDATE`,
étiquettes, jamais rouvert, contenu et fréquence, « Envoyer ma version », aperçus inchangés, rien de privé dans les
textes, identité des commits). J'ai vérifié chaque point dans le code d'Android 14 (miroir GitHub d'AOSP, branche
`android14-release`) ou dans celui de ToolMap avant de corriger : tous sont justes.

1. **Un refus de Play Protect n'est pas une annulation.** Dans `PackageManager.installStatusToPublicStatus` (Android
   14), `INSTALL_FAILED_VERIFICATION_FAILURE` et `INSTALL_FAILED_VERIFICATION_TIMEOUT` donnent `STATUS_FAILURE_ABORTED`,
   comme `INSTALL_FAILED_ABORTED` ; `STATUS_FAILURE_BLOCKED` n'y vient que
   d'`INSTALL_FAILED_PRE_APPROVAL_NOT_AVAILABLE` ; `INSTALL_FAILED_USER_RESTRICTED` donne `STATUS_FAILURE_INCOMPATIBLE`.
   Le code d'origine (ou son nombre : § 19, point 1) est en tête de `EXTRA_STATUS_MESSAGE` (« `INSTALL_FAILED_…: …` »,
   `installStatusToString`, posé par `PackageInstallerSession`). Spec § 3.10, tableau des causes récrit d'après cette
   table : `REFUSED_VERIFICATION`, nouvelle, pour le vérificateur (l'offre reste et rien n'est dit, comme aujourd'hui
   pour ce statut) ; la ligne `REFUSED_BLOCKED` dit ce qu'est ce statut dans Android 14 (l'accord demandé d'avance, que
   ToolMap ne demande pas) ; dans `STATUS_FAILURE_ABORTED`, seul `INSTALL_FAILED_ABORTED` reste sans rapport (« User
   rejected permissions », « Session was abandoned » : mêmes textes dans Android 12, 13 et 14), un autre code ou aucun
   donne `REFUSED_OTHER` ; la restriction du téléphone (`USER_RESTRICTED`) dans `REFUSED_INCOMPATIBLE`, dite aussi au
   § 3.8 ; les conflits de nom (`CONFLICTING_PROVIDER`, `DUPLICATE_PERMISSION`) dans `REFUSED_CONFLICT`. Accordés :
   P41.18.12, la décision du § 8 (point 6 et alternatives) ; § 4 et spec § 5 : ce que ToolMap reçoit quand Play Protect
   refuse sur un vrai téléphone n'est pas vérifié (Play Protect n'est pas dans AOSP).
2. **La file et l'envoi.** (a) `ProblemUpload` envoie `queue.all()` sans filtre, et `ToolMapApp` relance l'envoi à
   chaque démarrage quand la file n'est pas vide (`ToolMapApp.kt:68`) : un rapport d'essai de l'APK de debug de la CI,
   qui a le serveur intégré, serait parti. Il va maintenant dans une file à part, `files/problems/test/` (nom corrigé au
   § 19, point 7), que `ProblemUpload` ne lit pas ; une file plutôt qu'une marque, pour qu'un rapport d'essai ne se
   fusionne jamais avec un vrai (`ProblemQueue.add` garde le contexte du rapport qui attend). (b) La fusion garde les
   champs du rapport qui attend (seuls le genre, le pire des deux, le compte, le dernier instant, l'appareil et la pile
   changent : le genre ajouté au § 19, point 4) : pour un rapport `UPDATE`, elle ajoute la version refusée du nouveau
   (les 10 plus hautes) ; `UPDATE` a son rang dans `ProblemQueue.rank` (0, comme `ERROR` : jamais mêlé à un autre genre,
   sans pile). La liste du code et les critères de P41.18.12 nomment `ProblemQueue` et `ProblemUpload`, avec leurs
   tests ; le tableau du contenu dit « Versions refusées ».
3. **Rien de privé : les noms de paquets.** `ProblemScrubber` n'a pas de règle pour eux, et trois refus nomment une
   autre application du téléphone : `INSTALL_FAILED_CONFLICTING_PROVIDER` (« … is already used by » suivi du paquet,
   `ComponentResolver`), `INSTALL_FAILED_DUPLICATE_PERMISSION` et `…_PERMISSION_GROUP` (« … already owned by »,
   `InstallPackageHelper`). Dans un rapport `UPDATE`, après `ProblemScrubber`, tout nom pointé qui n'est pas
   `fr.toolmap…` devient `<paquet>` ; un test JVM sur ces trois messages ; le script d'import refait le remplacement
   (spec § 3.10, « Rien de privé »).
4. **`problems.md`.** La liste du code nomme ses §§ 1 à 6 et ce qui change dans chacun : § 1, un échec prévu qui fait
   quand même un ticket ; § 2, `AppProblems.record` par `UpdateController`, `Problems.expected` toujours sans ticket ;
   § 3, la fusion et la file d'essai ; § 4, le genre et `<paquet>` ; § 5, l'étiquette, pas de réouverture, les
   vérifications, le plafond illisible ; § 6, les tests. Je ne touche pas à `problems.md` (spec d'une autre session) :
   c'est le travail de la tâche de code.
5. **Les titres** disent ce que fait la conception : « Chaque échec suivi dans GitHub : un ticket par cause, un
   commentaire par téléphone et par version » (spec § 3.10, § 3.7, § 3.8 et § 7 ; rapport § 1, § 7 et P41.18.12, § 8
   et § 17 ; `questions.md`, en-tête et lecture de la question 9, la réponse mot pour mot ne changeant pas). Le § 3.10
   dit aussi que la cause d'un ticket se précise par ce qui n'est pas tenu (« Android 9 demandé » et « Android 10
   demandé » font deux tickets), et que le commentaire « Vu de nouveau » de chaque passage du workflow a une ligne par
   téléphone et par version refusée. Le titre est devenu « … une ligne par téléphone et par version » au § 19, point 7 :
   un seul commentaire par passage du workflow.
6. **« pas de nouvel aperçu maintenant »** (spec § 6), comme l'a écrit la session maître. Les trois états de « Mises à
   jour » sans aperçu sont rattachés à P41.18.7, qui code cette fenêtre : montrés en aperçu et validés avant son code
   (spec § 6 et son tableau ; § 7, ordre conseillé et P41.18.7) ; retirés de P41.18.11.
7. **Le plafond de l'import.** `import-reports.mjs` range un rapport refusé avec les rapports traités et les efface tous
   (lignes 134 et 165 à 167) ; `newestRelease` rend `null` quand les releases sont illisibles (lignes 85 à 93). Spec
   § 3.10 : un rapport `UPDATE` refusé est effacé, comme tout rapport refusé ; quand le plafond est illisible, les
   rapports `UPDATE` ne sont ni traités ni effacés, et restent sur le serveur pour le passage suivant (un test Node,
   P41.18.12).
8. **Pas de rapport** : « l'événement `update.install` du journal pour une réponse de l'installateur,
   `Problems.expected` pour le téléchargement et GitHub, comme aujourd'hui » : `onInstallStatus` n'écrit que
   `update.install` (`UpdateController.kt:209`), `Problems.expected` sert au téléchargement et à GitHub
   (`UpdateController.kt:178` et `UpdateController.kt:265`) ; `update.digest` y est dit nouveau (§ 3.2).
9. **« Partager l'app »** : la colonne des aperçus du tableau du § 6 ne cite plus `32`, la variante B écartée.
10. **P41.18.8** : les émojis sur le plus vieux téléphone sortent des lignes de `docs/RECETTE.md` à ajouter, R76 le
    faisant déjà ; la tâche y renvoie.

**En passant.** Deux lignes du § 1 donnaient « dernier commit » pour des livrables finis depuis (index : d7acb82 ; spec
des variantes A : aa27fb2) ; § 10, point 2 : `docs/RECETTE.md` va jusqu'à R76, plus R75. § 11 : les deux pages anciennes
qui montrent la carte IGN sont traitées par la session maître, je n'y touche pas ; une ligne pour le Master sur les
autres genres de rapports, dont le message peut aussi nommer une autre application.

**Ce qui ne change pas** : `index.html` et les 39 images (rien de visible ne change), les réponses de `questions.md`,
`docs/RECETTE.md`, `docs/specs/problems.md`, les deux pages anciennes de la carte IGN ; aucun code.

**Vérifications.** Lignes de 120 caractères au plus dans les passages récrits, tableaux intacts (trois colonnes) ; rien
de privé dans les fichiers modifiés (adresse, nom, chemin du poste, position réelle ; l'autre application des exemples
est `com.example.other`).

**La CI.** Le push relance le run de la branche ; la publication reste écartée par `.conception-privee`.


## 19. Contre-essai de la 9ᵉ version (b39c446) : sept points et une question

La session maître a fait le contre-essai de b39c446 (2026-12-09) : les points 1 et 3 à 10 du § 18 sont traités, le 2 en
partie ; sept défauts, dont deux qui comptent (le code rendu en nombre, la fenêtre d'un conflit de nom), et une question
nouvelle pour l'utilisateur. J'ai vérifié chaque point dans le code d'Android 14 (miroir GitHub d'AOSP, branche
`android14-release`) ou dans celui de ToolMap avant de corriger : tous sont justes.

1. **Le code en tête du message peut être un nombre.** `PackageManager.installStatusToString(int)` n'a pas de cas pour
   certains codes et rend alors `Integer.toString(status)` ; `installStatusToString(status, msg)` écrit ce nombre,
   deux-points, puis le message : « `-126: Package fr.toolmap attempting to redeclare permission group …` ». Ce sont dix
   codes, les mêmes dans Android 14, 15 et 16 : `-26`, `-27`, `-119`, `-120`, `-124`, `-125`, `-126`, `-127`, `-128` et
   `-129` (§ 20, point 1). Spec § 3.10 : la tête du message est un nom (`INSTALL_…`) ou un entier négatif ; l'entier est
   gardé tel quel comme code, dans le rapport et dans l'empreinte, et nommé par une table fixe de `:core` quand il est
   connu ; `-129` `INSTALL_FAILED_PRE_APPROVAL_NOT_AVAILABLE`, seule source de `STATUS_FAILURE_BLOCKED`, y est dit rendu
   en nombre ; `-126` et `-124` sont cités dans `REFUSED_OTHER` (ToolMap n'a pas de groupe de permissions ; `-124` est
   un défaut d'empaquetage) ; le tableau du contenu et « Rien de privé » admettent l'entier ; le script d'import accepte
   `INSTALL_[A-Z_]+` ou `-[0-9]{1,4}` ; le test JVM de `DUPLICATE_PERMISSION_GROUP` part de « `-126: …` ». Accordés :
   P41.18.12 (tests de `:core` et tests Node), la décision 6 du § 8.
2. **Conflit de nom : plus de conseil de désinstaller.** `STATUS_FAILURE_CONFLICT` couvre l'autre clé
   (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`), mais aussi un nom que la nouvelle version déclare et qu'une autre application
   du téléphone tient déjà (`INSTALL_FAILED_CONFLICTING_PROVIDER`, lu dans
   `ComponentResolver.assertProvidersNotDefined` ; `INSTALL_FAILED_DUPLICATE_PERMISSION`, dans `InstallPackageHelper`).
   Pour ce conflit, « Installation refusée » ferait désinstaller ToolMap pour rien : la nouvelle version serait refusée
   de même tant que l'autre application est là. Elle ne s'ouvre plus qu'avec `INSTALL_FAILED_UPDATE_INCOMPATIBLE` en
   tête du message (le code est déjà lu pour le rapport). La fenêtre d'un conflit de nom est la question 11
   (`questions.md`, en bas), avec l'état d'aujourd'hui et les images existantes, recommandation en premier : A « Pas
   pour ce téléphone » (aperçu 29, retenu avec la réponse 9, version gardée) ; B « Téléchargement interrompu »,
   l'image 02 ; aujourd'hui, l'image 39. Les deux réponses restent écrites tant que l'utilisateur n'a pas choisi : spec
   § 3.6 (trois lignes pour `STATUS_FAILURE_CONFLICT`), § 3.8 (un paragraphe, et la ligne « Noms déclarés » du tableau
   de ce qu'Android vérifie), § 3.10 (le tableau des causes), § 6 et décision 5 du § 7 ; rapport : P41.18.9 (tests de la
   fenêtre, avec les deux réponses), § 7 (P41.18.9 après la réponse 11), décision 3 du § 8 et ses alternatives, § 11.
   Les autres codes de ce statut (paquet déjà là ou en double, utilisateur partagé, ancienne version impossible à
   retirer) mènent à « Téléchargement interrompu » : ToolMap ne devrait pas les rencontrer, je les laisse hors de la
   question (§ 11). Depuis, ils ont leur question, la 11 bis (§ 20).
3. **Critères de P41.18.12.** Ajoutés : « `UPDATE` au rang 0, deux `UPDATE` fusionnés restent `UPDATE` » (tests de
   `ProblemQueue`) et « `SEVERITY` de `reports.mjs` connaît `UPDATE` » (tests Node), avec `SEVERITY` dans la liste du
   code de `tools/problems/` (spec § 3.10). « (Robolectric) » était inexact : `ProblemQueueTest` est un JUnit simple
   avec un dossier temporaire ; les tests de la file sont écrits ainsi, celui de la file d'essai aussi (deux files sur
   le même dossier : seul le vrai rapport est dans la file que `ProblemUpload` envoie ; `ProblemUpload` reste inchangé).
4. **La fusion change aussi le genre.** `ProblemQueue.add` garde le pire des deux genres : spec § 3.10, « seuls le genre
   (le pire des deux), le compte, le dernier instant, l'appareil et la pile changent », et § 18, point 2.
5. **Un événement à l'écart d'une version.** `AppProblems.record` ne fait que mettre le rapport en file : rien
   n'écrivait le journal pour une version écartée avant l'offre. Nouveau : `update.unfit` (version, cause, `minSdk`,
   familles de la version et du téléphone), écrit par `UpdateController` à chaque écart ; dans la ligne « Débogage » du
   § 3.7, dans la liste du code et dans ce qui change au § 2 de `problems.md` (« au journal `update.unfit` (écart) ou
   `update.install` (refus) ») ; P41.18.12 le lit au journal sur l'émulateur.
6. **Plafond illisible, autres genres.** `trusted` rend faux, `decide` rend « drop » pour un ticket fermé, et
   `import-reports.mjs` range ces rapports avec les rapports traités : spec § 3.10, « les rapports d'un ticket fermé
   sont alors retirés sans réouverture » ; un critère Node de P41.18.12.
7. **Retouches.** « une des versions refusées dépasse » (spec § 3.10, P41.18.12) ; `update.digest` n'est pas un
   événement mais le lieu de `Problems.expected("update.digest", …)`, que le journal reçoit en `problem.expected` (spec
   § 3.10, « Pas de rapport », et § 3.7, « Débogage ») ; la file d'essai est `files/problems/test/` (spec § 3.10 et § 5,
   P41.18.12, § 18) ; le titre dit « une ligne par téléphone et par version », comme le corps : un commentaire par
   passage du workflow, une ligne par téléphone et par version (spec § 3.10, § 3.7, § 3.8 et § 7 ; rapport § 1, § 7,
   P41.18.12, § 8 ; `questions.md`, en-tête et précision sous la question 9, la réponse mot pour mot ne changeant pas) ;
   `INSTALL_FAILED_USER_RESTRICTED` (spec § 3.8) : la fenêtre dira « elle ne va pas sur ce téléphone » pour une
   restriction, et chaque version suivante sera retéléchargée (34 Mo) puis refusée tant que la restriction reste, écrit
   à côté de « rare ».

**En passant.** § 1 : la ligne du 9ᵉ tour donne son commit, b39c446 ; § 4 : les codes en nombre et les conflits de nom
sont lus dans le code, jamais provoqués ; la spec dit « la nouvelle version » pour le nom en conflit (un nom que tient
ToolMap ne peut pas l'être par une application installée après lui) ; en-têtes de la spec et de `questions.md` :
« Conception prête, en attente des choix ».

**Fusion de la branche de conception** (message de la session maître) : `origin/conception/groupes-hierarchiques`
(bb88484, 26 commits) est fusionnée dans cette branche avant la poussée, sans conflit. Elle retire les 65 images aux
cartes de la clé `ign_scan_ws` encore au bout de cette branche et remplace les anciennes pages qui les intégraient
(`docs/previews/IMAGES-RETIREES.md`) ; elle ne touche ni `docs/previews/p41-mise-a-jour/`, ni `.conception-privee`, ni
`version.properties`, ni le code de l'application.

**Ce qui ne change pas** : `index.html` et les 39 images (la question 11 n'a besoin d'aucune image nouvelle : 29, 02 et
39 existent ; depuis, des copies titrées : § 20), les réponses de `questions.md`, `docs/RECETTE.md`,
`docs/specs/problems.md` ; aucun code.

**Vérifications.** Lignes de 120 caractères au plus dans les passages récrits, tableaux intacts (chaque ligne a les
colonnes de son en-tête) ; rien de privé dans les fichiers modifiés (adresse, nom, chemin du poste, position réelle ;
l'autre application des exemples est `com.example.other`).

**La CI.** Le push relance le run de la branche ; la publication reste écartée par `.conception-privee`.

## 20. Contre-essai de la 10ᵉ version (d207f2d, b149443) : sept retouches et une question

La session maître a fait le contre-essai de d207f2d et de la fusion b149443 (2026-12-09) : les sept points du § 19 sont
traités sur le fond, la question 11 est bien posée, la fusion est conforme. Restent sept retouches, dont la première
vient de son relevé, une question à ajouter, la 11 bis, et des copies titrées de deux images pour la page de choix. J'ai
vérifié chaque point avant de corriger : tous sont justes.

1. **Dix codes, pas neuf.** `-128` `INSTALL_ACTIVATION_FAILED` n'a pas non plus de cas dans `installStatusToString`.
   Relu dans `PackageManager.java` des branches `android14-release`, `android15-release` et `android16-release` du
   miroir GitHub d'AOSP : les dix mêmes codes sont rendus en nombre dans les trois (`-26`, `-27`, `-119`, `-120` et
   `-124` à `-129`), et `installStatusToPublicStatus` range les huit mêmes codes dans `STATUS_FAILURE_CONFLICT`. Spec
   § 3.10 : « Dix codes sont ainsi rendus en nombre, les mêmes dans Android 14, 15 et 16 », et la table des statuts dite
   la même dans Android 15 et 16 ; rapport § 4 et § 19, point 1, d'où « et, dans Android 14, `-128` » est retiré. La
   table de `:core` avait déjà les dix.
2. **Quand la version n'est plus proposée.** Spec § 3.10, « Quand il part », ne gardait que la réponse B de la
   question 11. Écrit comme demandé, avec la question 11 bis : « Après `REFUSED_INCOMPATIBLE`, après un conflit de nom
   si la réponse 11 est A, et après un autre conflit si la réponse 11 bis est A, la version n'est plus proposée
   (§ 3.8) ; après un autre refus, l'offre reste ».
3. **Question 11.** B cite la fenêtre, « Téléchargement interrompu. Vérifiez la connexion, puis réessayez. »
   (`update_failed`, `strings.xml`, image 02), et dit : « Là aussi la cause dite est fausse, et la fenêtre invite à
   réessayer » ; A dit « proposée, retéléchargée (34 Mo) et refusée de même », comme B ; la ligne des images : « A
   29-refusee-par-android ; B 02-actuel-coupure ; aujourd'hui 39-actuel-installation-refusee », suivie des copies
   titrées.
4. **`update.digest` n'est plus un événement** (§ 8, première décision, « Conséquences ») : « événements
   `update.permission` et `update.resume` ; un fichier différent de l'empreinte passe par
   `Problems.expected("update.digest", …)` », comme le disent la spec (§ 3.7 et § 3.10) et le § 19, point 7.
5. **§ 19, point 2** : la ligne « Noms déclarés » est au § 3.8 de la spec, pas au § 3.9.
6. **§ 18, point 1** : « Le code d'origine (ou son nombre : § 19, point 1) est en tête de `EXTRA_STATUS_MESSAGE` ».
7. **Un nom nouveau de la nouvelle version.** Les noms que tient ToolMap ne peuvent pas être pris par une application
   installée après lui : seul un nom que la nouvelle version ajoute peut être en conflit. Spec § 3.10, ligne du conflit
   de nom (« un nom nouveau de la nouvelle version » ; les noms d'aujourd'hui, tenus par ToolMap), et de même § 3.6,
   § 3.8 (la ligne « Noms déclarés » et le paragraphe) et la question 11 (titre et première phrase).

**Question 11 bis : les autres conflits.** Ce sont les cas de `STATUS_FAILURE_CONFLICT` qui ne sont ni l'autre clé ni un
conflit de nom. Lus dans le code d'Android 14 (`InstallPackageHelper`, `ReconcilePackageUtils`,
`PackageManagerServiceUtils`, `PackageInstallerService`), aucun ne peut arriver à une mise à jour de ToolMap :

- `-1` `INSTALL_FAILED_ALREADY_EXISTS` : une session de l'installateur demande toujours de remplacer la version
  installée (`INSTALL_REPLACE_EXISTING`, ajouté par `PackageInstallerService`) ; ce code ne vient alors que d'un paquet
  renommé (`getRenamedPackageLPr`), et ToolMap n'a jamais changé de nom.
- `-5` `INSTALL_FAILED_DUPLICATE_PACKAGE` : le même paquet deux fois dans une session à plusieurs paquets, une
  bibliothèque partagée statique, le nom d'un module APEX, le paquet `android`, ou un examen qui n'est pas une
  installation nouvelle (au démarrage du téléphone) ; rien de cela pour ToolMap.
- `-6` `INSTALL_FAILED_NO_SHARED_USER` et `-8` `INSTALL_FAILED_SHARED_USER_INCOMPATIBLE` : une identité partagée avec
  d'autres applications (`sharedUserId`), que ToolMap n'a pas.
- `-10` `INSTALL_FAILED_REPLACE_COULDNT_DELETE` : seulement quand `DeletePackageHelper.mayDeletePackageLocked` ne rend
  rien, sans version installée ou pour une application du système sans sa copie d'origine ; ToolMap est installé par
  l'utilisateur, et sa version est gardée pendant l'installation.

Un nouvel essai : Android retire une session ordinaire quand elle finit (`onSessionFinished`) ; l'essai suivant en crée
une neuve et retélécharge les 34 Mo. La cause (le manifeste de la nouvelle version, le paquet installé) ne change pas
d'un essai à l'autre : le refus revient, jamais de réussite. La question le dit pour chaque cas (tableau, colonne « Un
nouvel essai »).

**Ses réponses.** Le message de la session maître demandait l'état d'aujourd'hui (39) et la fenêtre proposée (02). La
question en a trois, recommandation en premier : A « 📵 Pas pour ce téléphone » (29, la version retenue), B
« Téléchargement interrompu » (02, la fenêtre proposée jusqu'ici, l'offre reste), C « Installation refusée », comme
aujourd'hui (39). A est recommandé pour la raison même de la remarque sur la 11 B : 02 dit une cause fausse et invite à
réessayer, alors que chaque essai serait refusé de même après 34 Mo (§ 11). Accordés dans la spec : l'en-tête, le § 3.6
(la ligne des autres conflits), le § 3.8 (le paragraphe), le § 3.10 (le tableau des causes, « Quand il part », la liste
du code), le § 6 (la ligne de la fenêtre 29 et « Inchangés ») et la décision 5 du § 7 ; « Installation refusée » n'y est
plus dite « le seul refus qui la montre encore » sans réserve (§ 3.6 : « inchangé » ; § 3.10 : « sauf si la
réponse 11 bis est C »). Dans ce rapport : le § 7 (ordre conseillé, P41.18.9), le § 8 (cinquième décision, statut et
point 3) et le § 11. Dans `questions.md` : l'en-tête, la question 11 bis et le tableau des images.

**Les images de la page de choix.** Les images 02 et 29 portent des légendes gravées (« Actuel · une coupure de
réseau », la 0.4.292 ; « Question 9 · … ») qui égareraient l'utilisateur sous la question 11. Quatre copies, les
originaux gardés : 40-question-11-A (copie de 29, « Question 11 · A ») et 41-question-11-B (copie de 02, « Question 11 ·
B ») ; 42-question-11-bis-A (29) et 43-question-11-bis-B (02), titrées « Question 11 bis · A » et « Question 11 bis ·
B » plutôt que « Proposé » (§ 11). Seules les légendes changent, et, dans les copies de 02, le titre de la fenêtre,
« Téléchargement de la 0.5.0 », la version de 29 et des questions. Pour C et pour aujourd'hui, l'image 39, dont la
légende « Actuel » convient. Rendu de toute la page : les 38 images d'origine rendues de nouveau (toutes sauf
l'image 33, un montage) sont identiques au pixel près à celles du dépôt ; les quatre copies ont été regardées ; leurs
fonds de carte sont ceux de 29 et 02, sans le SCAN 25 (règle 11).

**En passant.** § 1 : la ligne du 9ᵉ tour donne ses commits, d207f2d et la fusion b149443 ; § 19 : deux renvois au § 20
(les autres conflits, les copies d'images).

**Ce qui ne change pas** : les 39 images d'origine, les réponses de `questions.md` (mot pour mot), `docs/RECETTE.md`,
`docs/specs/problems.md` ; aucun code.

**Vérifications.** Lignes de 120 caractères au plus dans les passages récrits, tableaux intacts (chaque ligne a les
colonnes de son en-tête) ; rien de privé dans les fichiers modifiés (adresse, nom, chemin du poste, position réelle) ;
images sans métadonnées.

**La CI.** Le push relance le run de la branche ; la publication reste écartée par `.conception-privee`.

## 21. Réponses du 2026-12-12 : conception prête, choix reçus

La session maître a jugé 2bcce1a conforme (run 48334259681 vert, contrôle sur émulateur compris, la publication écartée
par `.conception-privee`), puis transmis les réponses de l'utilisateur à la troisième page de choix (« Mise à jour et
APK plus léger (A1, A2) »), mot pour mot :

- question 11 : « nom déjà pris par une application : a, « Pas pour ce téléphone » » ;
- question 11 bis : « les autres refus du même genre : a, « Pas pour ce téléphone » ».

**Ce qui a été fait.** Partout où les réponses possibles restaient écrites, seule la réponse A reste ; les réponses
écartées sont dites en une ligne dans les alternatives de la cinquième décision (§ 8).

1. **`questions.md`** : la réponse mot pour mot sous la question 11 et sous la question 11 bis, comme les précédentes ;
   une section « Vos réponses » en tête, qui réunit les réponses du 2026-12-08, du 2026-12-09 (mot pour mot comme avant,
   sous ce titre) et du 2026-12-12 ; la ligne de l'image 39 (demain, pour une vraie autre clé seulement). Le texte des
   questions et les images, ce que l'utilisateur a vu, ne changent pas.
2. **Spec** (`docs/specs/app-update.md`) : l'en-tête (11 A et 11 bis A, « Conception prête, choix reçus ») ; § 3.6, les
   lignes du conflit de nom et des autres conflits ; § 3.8, la ligne « Noms déclarés » et le paragraphe : un conflit de
   nom donne « 📵 Pas pour ce téléphone », et la version est retenue (`update_incompatible`) comme pour un téléphone trop
   ancien, les autres conflits aussi ; § 3.10, le tableau des causes (« Installation refusée », le seul refus qui la
   montre encore), « Quand il part » (après un conflit, de nom ou autre, la version n'est plus proposée) et la liste du
   code (`UpdateController`) ; § 6, la ligne de la fenêtre 29 et « Inchangés » ; la décision 5 du § 7.
3. **Ce rapport** : § 1 ; § 7, le choix dans le préambule, P41.18.9 sans attente dans l'ordre conseillé, et ses critères
   (un conflit de nom ou un autre conflit donne « 📵 Pas pour ce téléphone » et la version retenue ; les tests JVM le
   vérifient, l'émulateur voit la fenêtre avec l'APK de `minSdk` 35) ; § 8, la cinquième décision (statut, point 3, deux
   alternatives rejetées : les réponses B et C) ; § 11.

**Sur le téléphone.** Hors d'une vraie autre clé de signature (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`), un refus d'Android
du statut `STATUS_FAILURE_CONFLICT` montre la fenêtre de l'aperçu 29 : « Pas pour ce téléphone », la version installée
gardée, la version refusée retenue (plus d'offre, plus de point rouge sur « Menu », plus de téléchargement) ; une
version plus haute est proposée, vérifiée à son tour. Pour un conflit de nom, une version suivante qui garde le nom en
conflit est retéléchargée (34 Mo) et refusée de même tant que l'autre application le tient, comme la question 11 le
disait. Chaque refus fait un rapport, suivi dans GitHub (réponse 9).

**Aucune question ne reste.** Pas d'image nouvelle : la fenêtre retenue est celle de l'aperçu 29, déjà dessinée. Aucun
code.

**Vérifications.** Lignes de 120 caractères au plus dans les passages récrits (les réponses mot pour mot gardent leur
ligne, comme les précédentes), tableaux intacts ; plus aucune réponse 11 ou 11 bis attendue dans la spec, dans
`questions.md` ni dans les §§ 1 à 11 de ce rapport ; rien de privé.

**La CI.** Le run de 4b51a2f (49031320726) est rouge, à cause d'un test de l'application sans lien avec cette
conception : le commit ne change que trois fichiers de documentation, et le même code était vert au run de 2bcce1a. Le
test en échec est `MeasureViewModelTest`, « a line is kept as a route or as a track and the tool closes » (ligne 144,
`assertFalse(vm.ui.value.active)`). Cause : il attend que la route soit écrite dans la base
(`waitFor("route stored") { repo.library.first().routes.size == 1 }`), puis vérifie que l'outil est fermé ; or
`MeasureViewModel.save` ne ferme l'outil (`close()`) qu'après le retour de `createRoute`, dans la même coroutine (le
répartiteur de test la reprend dès le retour de l'insertion), et la ligne se voit dans la base dès la fin de la
transaction : entre les deux, le test peut encore lire l'outil ouvert. Le test date du 2026-11-16 et passait jusqu'ici ;
l'écart est rare. Correction proposée, dans le code de l'application, donc hors de cette session : attendre l'état
vérifié (`waitFor("tool closed") { !vm.ui.value.active }`) avant les assertions. Je ne touche ni au test ni à
`version.properties`, et je ne relance pas la CI ; ce commit de documentation fait tourner un nouveau run, dont un vert
ne corrigerait pas le test. La publication reste écartée par `.conception-privee`.

Conception prête, choix reçus

## 2026-12-13 — Code (session de code P41 mise à jour, branche `claude/eager-fermi-sh7zkz`)

**Ce qui marche, codé fidèlement aux aperçus validés.**
- Test instable `MeasureViewModelTest` réparé : la route est visible dans la base dès la fin de la transaction, sur le
  fil de Room, alors que la coroutine de `save` n'a pas encore fermé l'outil ; le test attend maintenant l'outil fermé
  (`waitFor("tool closed")`) avant ses assertions.
- P41.19.1 : bibliothèques natives compressées dans l'APK (`useLegacyPackaging`) : APK de debug de 83 à 47 Mo ;
  `aapt2` : `minSdk` 26, `native-code` arm64-v8a, armeabi-v7a, x86_64.
- P41.18.1 : fenêtre « 🔓 Autoriser les mises à jour » avant tout téléchargement, version notée (`pending_permission`),
  téléchargement lancé seul au retour quand l'autorisation est donnée et la version la même.
- P41.18.2 et P41.18.3 : session de l'installateur gardée après une coupure, reprise par `Range` (`206` : la suite ;
  `200` : depuis 0 ; `416` ou autre taille : session neuve), SHA-256 comparé au `digest` de l'API de GitHub (un nouvel
  essai, puis « Téléchargement interrompu »), travail unique de WorkManager avec la contrainte « réseau », fenêtre de
  coupure (aperçu 35) et notification d'attente avec « Annuler » (aperçu 36).
- P41.18.4 et P41.18.5 : `USER_ACTION_NOT_REQUIRED` (API 31 et plus) et `UPDATE_PACKAGES_WITHOUT_USER_ACTION` ;
  « 📦 Installation… » (aperçu 37) ; pendant un enregistrement, un partage ou un guidage, « 📦 La … est prête »
  (aperçu 26) ; notification « prête » quand ToolMap n'est pas à l'écran (aperçu 23) ; « 🎉 ToolMap … est à jour »
  posée par la nouvelle version (`MY_PACKAGE_REPLACED`, note de moins de 24 h) et bandeau de 15 s (aperçus 24, 25).
- P41.18.6 : page « Nouveautés » (aperçu 20) lue dans `app/src/main/assets/nouveautes.md`, sous-titre du menu « Ce qui
  a changé récemment » ; `WhatsNewTask` retiré, le journal hors de l'empreinte ; `CLAUDE.md` mis à jour.
- P41.18.7, partie sans question : « Ce qui change » dans « Mises à jour » (aperçu 22) ; la note de release écrite par
  `tools/release/release-note.mjs` (10 dernières dates entre `<!-- nouveautes -->` et `<!-- /nouveautes -->`, ligne
  `<!-- toolmap: minSdk=… abis=… -->` tirée de `aapt2 dump badging`, échec sans elle), étape « Write the release note »
  de `ci.yml` à chaque push (branche privée comprise), publication par `--notes-file`.
- P41.18.9 : seule la plus haute version qui va sur le téléphone est proposée ; bandeau et ligne « 📵 » pour un
  téléphone trop ancien (aperçus 27, 28) ; refus d'Android : « 📵 Pas pour ce téléphone » (aperçu 29) et version
  retenue, « Installation refusée » pour la seule autre clé de signature.
- P41.18.12 : rapport `UPDATE` (un ticket par cause, une ligne par téléphone et par version), côté application et
  côté `tools/problems`.

**Comment c'est vérifié.** `./gradlew :core:test` ; `node --test` des scripts `tools/problems` (13) et
`tools/release` (4) ; `./gradlew spotlessApply` seul puis `./gradlew check assembleDebug` vert (0.4.1103) ;
`CI=true ./gradlew help` vert avant et après une retouche du journal seul. Run « CI » du commit poussé : ci-dessous.

**Ce qui reste.** Les essais sur l'émulateur des critères (captures à côté des aperçus 20 à 37) : pas d'émulateur dans
le conteneur cloud, à faire par la session principale (`tools/emulator/branch-check.sh`). P41.18.7 (les trois états
ci-dessous), P41.18.10, P41.19.2, P41.18.11, puis les essais sur téléphone (P41.18.8, P41.19.4).

**Écart à signaler, sans texte validé.** Un téléphone dont le processeur ne convient à aucune version publiée (cause
« processeur », réponse 9) n'a de texte validé que pour la ligne de « Mises à jour » ; l'aperçu 27 ne montre le bandeau
que pour un Android trop ancien. Le code ne montre donc **aucun bandeau** dans le cas du processeur, seulement la ligne
« 📵 » de « Mises à jour ». Recommandation : garder ainsi (cas presque impossible : les trois familles de processeurs
d'Android sont dans l'APK).

**Les trois autres états de « Mises à jour »** (P41.18.7), sans aperçu jusqu'ici : `img/44-actuel-recherche.png` à
`img/49-a-jour-apres.png`, côte à côte dans `img/50-etats-avant-apres.png` (`index.html#45-recherche-apres`, etc.).
Même disposition que l'offre validée (aperçu 22) : « 📱 Vous avez la 0.4.293 », puis « 🔎 Recherche de la dernière
version… » (bouton « Rechercher » grisé), « 📡 GitHub ne répond pas » (« Rechercher » réessaie), « ✅ C'est la dernière
version » (la date de la version disparaît : elle est dans « Nouveautés »). Textes du § 6 de la spec, émojis d'Emoji 1.0.

Question : les trois états proposés (images 45, 47 et 49) vous conviennent-ils tels quels ? Recommandation : oui, tels
quels ; autre choix possible : garder la date dans l'état à jour (« ✅ C'est la dernière version (15 déc.) »).

Question pour l'utilisateur

## 2026-12-13 (suite) — Code : P41.19.2, P41.18.10, P41.18.11, P41.18.8

**Ce qui marche.**
- P41.19.2 : R8 sans renommage pour `release` (`-dontobfuscate`, propriété `toolmap.minify` retirée, ADR-234) : APK de
  release de 34 308 638 octets (0.4.1104 en local), les classes de `fr.toolmap` gardent leur nom dans `classes.dex`.
  Le run « CI » 49109739352 (b7a1154) a lancé l'APK de release 0.4.1107 sur l'émulateur : « OK: ToolMap started, in
  front, no crash, no ANR […], native engine in charge » ; même résultat pour l'APK de debug (45 Mo). `release.md` § 4
  réécrit.
- P41.18.10 : « Partager l'app » montre « 📱 Pour Android 8 ou plus » sous le lien (aperçu 30) et envoie
  « 🗺️ ToolMap (Android 8 ou plus) : <lien> » ; sur un téléphone où la dernière version ne va pas, « 📱 Ce lien donne la
  0.5.0, pour Android 9 ou plus » et la carte « 📲 Envoyer ma version (…) » (aperçu 31), qui partage l'APK installé par
  un fournisseur non exporté, en lecture seule, sans copie (`ApkProvider`, `ToolMap-<version>.apk`). Exigence inconnue
  (aucune recherche, release sans ligne) : pas de ligne, le message d'avant.
- P41.18.11 : écran d'essai « Textes de la mise à jour » (Menu ▸ Plus, APK de debug seulement) : les trois bandeaux,
  les onze fenêtres (boutons), les quatre notifications (postées pour de vrai) et les lignes de `nouveautes.md` ;
  `UpdateEmojiTest` vérifie que chaque émoji des textes de la mise à jour est dans la liste qu'Android 8 affiche.
- P41.18.8 : essais R77 à R84 de `docs/RECETTE.md` (R76, les émojis, avait été écrit par la conception).
- La note de release : écrite à chaque push (étape « Write the release note ») ; dans le journal du job, le bloc
  `<!-- nouveautes -->` (5 dates) et la ligne `minSdk=26 abis=arm64-v8a,armeabi-v7a,x86_64` (GitHub masque le mot
  « toolmap » du journal par `***`, la note elle-même n'est pas touchée). Rien n'est publié : `.conception-privee`.

**Comment c'est vérifié.** Tests JVM `ShareTargetTest`, `ShareAppScreenTest` (5), `MainMenuPanelTest`,
`UpdateEmojiTest`, `WhatsNewFileTest` ; `./gradlew check assembleDebug` vert en 0.4.1106 et 0.4.1107 ; runs « CI »
49106388982 (22c008a) et 49109739352 (b7a1154) verts, contrôle sur émulateur compris (textes de l'écran : la carte, puis
le partage, sans plantage).

**Ce qui reste.** Les captures de l'émulateur à côté des aperçus (20 à 37, 30, 31) : par la session principale, pas
d'émulateur ici. La fin de P41.18.7 (les trois états, question ci-dessous, toujours ouverte). Sur le téléphone : R76
(émojis, avant toute release), puis R77 à R84.

Code prêt pour l'essai : P41.19.1, P41.19.2, P41.18.1 à P41.18.6, P41.18.7 (sauf les trois états), P41.18.9 à P41.18.12 (b7a1154)

Question : les trois états proposés de « Mises à jour » (images 45, 47 et 49, côte à côte dans
`img/50-etats-avant-apres.png`) vous conviennent-ils tels quels ? Recommandation : oui ; autre choix : garder la date
dans l'état à jour (« ✅ C'est la dernière version (15 déc.) »).

Question pour l'utilisateur

## 2026-12-13 (suite) — P41.18.7 : les trois états de « Mises à jour »

**Réponse de l'utilisateur** (relayée par la session principale, 6e page de choix, 2026-12-13), mot pour mot :
« Mise à jour 12. trois états de « Mises à jour » : a, tels quels ». Les images 45, 47 et 49 sont validées telles
quelles, sans la date dans l'état à jour. Le cas « processeur » reste sans bandeau (recommandation gardée ; la session
principale le signalera à l'essai).

**Ce qui marche.** Sous « 📱 Vous avez la … » : « 🔎 Recherche de la dernière version… » pendant la recherche
(« Rechercher » grisé), « 📡 GitHub ne répond pas » (« Rechercher » réessaie), « ✅ C'est la dernière version » quand
la version installée est la plus récente publiée ; une version plus récente écartée faute de ligne `toolmap:` ne dit
pas « C'est la dernière version ». Les anciens textes (« Dernière version : … ») sont retirés.

**Comment c'est vérifié.** `UpdatesDialogTest` (4 tests) ; `./gradlew check assembleDebug` vert (0.4.1108) ; run
« CI » 49118525465 (93d8c6d) vert, contrôle sur émulateur compris (APK de release puis de debug lancés, sans plantage ni
blocage).

**Ce qui reste.** Les captures de l'émulateur à côté des aperçus 45, 47 et 49 (et des autres, 20 à 37, 30, 31) : par la
session principale. Sur le téléphone : R76 (émojis) avant toute release, puis R77 à R84.

Code prêt pour l'essai : P41.19.1, P41.19.2, P41.18.1 à P41.18.7, P41.18.9 à P41.18.12 (93d8c6d)


## 2026-12-13 (suite) — P41.18.11 : essai sur l'émulateur, notifications de l'écran de debug

**Retour de la session principale** (essai de 93d8c6d, APK de debug 0.4.1108, Android 16, thème sombre) : les trois états
45, 47 et 49, les écrans 20 et 30, les bandeaux et fenêtres 21, 22, 25 à 29, 34, 35 et 37 et la notification 24 sont
conformes. Seules diffèrent les valeurs d'exemple. Défaut : les notifications 23 « prête », 36 « attente du réseau » et
« téléchargement » ne s'affichaient pas depuis l'écran « Textes de la mise à jour » (`No Channel found …
channelId=app-update`). Le canal n'était créé que par le contrôleur et le travail de téléchargement, avant eux.

**Corrigé.** Chaque notification du canal `app-update` (`progressNotification`, `waiting`, `ready`) crée elle-même le
canal s'il manque : ni l'écran de debug ni le vrai parcours ne dépendent plus de l'ordre des appels.

**Petite icône de la notification 24.** `setSmallIcon` reçoit bien `ic_stat_toolmap`, la silhouette blanche des deux
sommets (vecteur d'une seule couleur), vérifiée par un test. L'icône de l'application en couleur est la grande icône
(`setLargeIcon`), voulue par l'aperçu 24. Si Android 16 montre l'icône en couleur à la place de la silhouette, cela
vient du système, pas du code.

**Comment c'est vérifié.** `UpdateNotificationsTest` (4 tests : sur une installation neuve, « prête », « attente » et
« téléchargement » créent le canal et s'affichent ; la petite icône de « à jour » est la silhouette) ;
`./gradlew check assembleDebug` vert (0.4.1109) ; run « CI » 49143494659 (009845e) vert, contrôle sur émulateur compris.

Code prêt pour l'essai : P41.18.11 (009845e), avec P41.19.1, P41.19.2, P41.18.1 à P41.18.7, P41.18.9, P41.18.10 et P41.18.12 (93d8c6d)

## 2026-12-14 — P41.18.11 : deuxième essai, l'attente remplace le téléchargement

**Retour de la session principale** (essai de 009845e, 0.4.1109) : « prête », « attente du réseau » et « téléchargement »
s'affichent avec les textes des aperçus ; la petite icône de « à jour » est `ic_stat_toolmap` dans la barre d'état.
Restes : « attente » et « téléchargement » restaient affichées ensemble, groupées par Android, et la 36 groupée ne se
dépliait pas (ni barre ni « Annuler » visibles) ; les trois utilisent une icône d'Android, pas `ic_stat_toolmap`.

**Corrigé.** « En attente du réseau » efface la notification du téléchargement, et le téléchargement qui reprend efface
l'attente : une seule des deux à la fois. « prête » efface aussi le téléchargement. L'attente a maintenant la barre en
pause de l'aperçu 36 (21 Mo sur 34 : 61 %), qui manquait.

**Gardé tel quel : les petites icônes.** La spécification validée (`docs/specs/app-update.md`, tableau des textes) les
fixe : l'attente garde « la petite icône de la progression d'aujourd'hui (`stat_sys_download`) », « prête » une
« petite icône inchangée (`stat_sys_download_done`) », et seule « à jour » prend `ic_stat_toolmap`. Mettre
`ic_stat_toolmap` partout change ce qui se voit : il faudrait un aperçu validé par l'utilisateur avant de le coder.

**Comment c'est vérifié.** `UpdateNotificationsTest` (6 tests : en plus, l'attente remplace le téléchargement avec sa
barre et « Annuler », le téléchargement qui reprend remplace l'attente, « prête » remplace le téléchargement).
`./gradlew check assembleDebug` vert (0.4.1110).

Run « CI » 49239392304 (03192f4) vert, contrôle sur émulateur compris.

Code prêt pour l'essai : P41.18.11 (03192f4), avec P41.19.1, P41.19.2, P41.18.1 à P41.18.7, P41.18.9, P41.18.10 et P41.18.12 (93d8c6d)

## 2026-12-14 (suite) — P41.18.11 : troisième essai, petites icônes et importance de « prête »

**Retour de la session principale** (essai de 03192f4, 0.4.1110) : « attente » remplace bien « téléchargement » (une
seule notification, `dumpsys notification`) ; la 36 se déplie, avec sa barre 21 Mo / 34 Mo et « Annuler ». Elle demande
`ic_stat_toolmap` comme petite icône de 23, 36 et « téléchargement », et si l'importance basse de « prête » est voulue.

**Petites icônes : choisies exprès, non changées.** Ce n'est pas un oubli. Les flèches d'Android sont celles d'avant
P41 (même code depuis P31), et la spécification validée les garde. Le tableau des textes de `docs/specs/app-update.md`
dit, pour l'attente, « petite icône de la progression d'aujourd'hui (`stat_sys_download`) », et pour « prête », « petite
icône inchangée (`stat_sys_download_done`) ». Le § « à vérifier sur le téléphone » le redit, et les aperçus 23 et 36
dessinent la flèche. Seule « à jour » (24) prend `ic_stat_toolmap` (§ 3.4). Passer les trois à `ic_stat_toolmap` est un
changement visible : il demande d'abord un aperçu validé par l'utilisateur (`CLAUDE.md`, « aperçu validé AVANT le
code »). Je le prépare si l'utilisateur le veut. Recommandation : `ic_stat_toolmap` pour « prête » (l'application n'a
plus de téléchargement en cours, la flèche « terminé » d'Android n'apporte rien) ; garder la flèche animée d'Android
pour le téléchargement et l'attente.

**Importance de « prête » : non fixée par la spécification.** Le canal « app-update » est en importance basse depuis
P31 ; la spécification ne lui demande rien d'autre. Seule « à jour » a son propre canal en importance haute, sans son
(§ 3.4). En importance basse, « prête » reste dans le volet, sans icône dans la barre d'état ni passage en haut de
l'écran. La mettre dans un canal plus haut change aussi ce qui se voit : c'est à décider par l'utilisateur, avec le même
aperçu si besoin. Recommandation : importance par défaut (icône dans la barre d'état, sans passage en haut de l'écran
ni son), parce que l'installation attend un geste de l'utilisateur.

Question pour l'utilisateur

## 2026-12-14 (suite) — P41.18.11 : « prête » avec la montagne, dans la barre d'état

**Réponses de l'utilisateur** (7ᵉ page de choix, 2026-12-14, relayées par la session principale), mot pour mot :
« Mise à jour 13. petite icône des notifications : a, montagne pour « prête » » ; « Mise à jour 14. « prête » dans la
barre d’état : a, dans la barre d’état ».

**Appliqué.** La notification « 📦 ToolMap 0.4.293 est prête » (23) a la petite icône `ic_stat_toolmap`, la montagne de
la 24. Elle passe dans un nouveau canal « Mise à jour prête » (`app-update-ready`), en importance par défaut et sans
son : son icône paraît dans la barre d'état, sans passage en haut de l'écran. Un canal créé ne peut pas changer
d'importance, d'où le nouveau canal. Le téléchargement et l'attente gardent la flèche animée d'Android, en importance
basse. `docs/specs/app-update.md` (tableau des textes et § « à vérifier sur le téléphone ») est mis à jour.

**Comment c'est vérifié.** `UpdateNotificationsTest` : « prête » crée son canal en importance par défaut, sans son, avec
la montagne ; `./gradlew check assembleDebug` vert (0.4.1111).

Run « CI » 49291692606 (327926b) vert, contrôle sur émulateur compris.

Code prêt pour l'essai : P41.18.11 (327926b), avec P41.19.1, P41.19.2, P41.18.1 à P41.18.7, P41.18.9, P41.18.10 et P41.18.12 (93d8c6d)

## 2026-12-14 (suite) — Essai de 327926b et aperçu 23 refait

**Retour de la session principale** (essai de 327926b, 0.4.1111, émulateur du poste) : les quatre points sont conformes.
« prête » est dans le canal `app-update-ready`, en importance par défaut, avec la montagne dans la barre d'état ; elle ne
surgit pas et n'a ni son ni vibration. Le téléchargement et l'attente ont la flèche d'Android en importance basse, jamais
affichés ensemble. Les trois états de « Mises à jour » suivent les aperçus 45, 47 et 49. Aucun plantage ni blocage.

**Aperçu 23 refait** avec la montagne (`#i-mountain`, celle de la 24), pour suivre la réponse « Mise à jour 13 : a » ;
légende : « Montagne : réponse 13 a ». Image `img/23-notification-prete-apres.png` rendue par Playwright depuis
`index.html`, à la même taille (824 × 1912). Pas de changement de code.

Non essayé : une vraie mise à jour téléchargée puis installée, et le rendu sur un vrai téléphone (R76 à R84).

Code prêt pour l'essai : P41.18.11 (327926b), avec P41.19.1, P41.19.2, P41.18.1 à P41.18.7, P41.18.9, P41.18.10 et P41.18.12 (93d8c6d)

## 2026-12-14 (suite) — Thème sombre et police à 1,3 : mes écrans vérifiés

**Demande de la session principale** : le téléphone de l'utilisateur est en thème sombre, et des écrans d'autres
sessions y étaient illisibles (fonds clairs écrits en dur sous un texte qui suit le thème, bouton coupé à grande
police). Vérifier ses écrans en thème sombre, à une échelle de police de 1,3.

**Comment.** Nouveau test de rendu `UpdateRenderTest` (Robolectric, rendu natif, 360 × 760 dp, `night`, échelle de
police 1,3 réglée sur toute la configuration pour que les fenêtres la suivent aussi). Il écrit des PNG à la demande :
`./gradlew :app:testDebugUnitTest --tests '*UpdateRenderTest*' -Ptoolmap.renders=<dossier>` (sauté sinon). Pour rendre
chaque fenêtre seule, l'écran de debug « Textes de la mise à jour » prend la fenêtre à ouvrir (`shown`, debug seulement).

**Vérifiés, 16 rendus** :
- les trois états de « Mises à jour » (recherche, GitHub ne répond pas, dernière version), l'offre avec « Ce qui
  change », la ligne « Pas pour ce téléphone » (version qui ne va pas) ;
- les fenêtres : autorisation, coupure, installation, installation retenue, « Pas pour ce téléphone », installation
  refusée ;
- les trois bandeaux (offre, « ne va pas sur ce téléphone », installée) ;
- les pages « Nouveautés » et « Partager l'app » (avec « Ce lien donne la 0.5.0 » et « Envoyer ma version »).

**Constat.** Aucun fond clair écrit en dur sous un texte qui suit le thème : tous mes écrans prennent leurs couleurs du
thème (`surface`, `surfaceContainerHigh`, `primaryContainer`, `primary`). Seul le fond blanc du QR code est écrit en dur,
voulu (le QR doit rester noir sur blanc), sans texte dessus. La seule couleur écrite en dur, l'orange `#B26A00` de
l'icône d'alerte de « Installation refusée », reste au-dessus de 3:1 sur la surface sombre (icône, pas texte). Aucun
texte ni bouton coupé : à 1,3, les fenêtres empilent leurs boutons quand ils ne tiennent pas sur une ligne
(« Ouvrir les réglages » au-dessus de « Plus tard », « Installer » au-dessus de « Après l'enregistrement »),
comportement normal de Material. Le bouton « Rechercher » grisé pendant la recherche est sous AA, comme tout bouton
désactivé (exempté par la règle AA).

**Corrigé : rien.** Pas de changement visible.

**À signaler, sans le coder.** À 1,3 sur un écran de 360 dp, les bandeaux de l'offre et de l'installation gardent le
bouton (« Mettre à jour », « Nouveautés ») à droite du texte : le titre passe sur trois lignes (« ToolMap / 0.4.293 /
est là »). C'est lisible et rien n'est coupé, mais serré. Passer le bouton sous le texte quand la police est grande
changerait la mise en page : aperçu validé par l'utilisateur d'abord, s'il le souhaite. Recommandation : laisser ainsi.

Les dates en anglais des rendus (« 13 December 2026 », « 34 MB ») viennent de la langue du test (Robolectric), pas de
l'application.

`./gradlew check assembleDebug` vert (0.4.1112).

Code prêt pour l'essai : P41.18.11 (thème sombre : rien à corriger ; test de rendu `UpdateRenderTest`), avec P41.19.1, P41.19.2, P41.18.1 à P41.18.7, P41.18.9, P41.18.10 et P41.18.12

## 2026-12-15 — « Rechercher au lancement » : 12 dp avant l'interrupteur

**Retour de la session principale** (essai de 28e7b066, 0.4.1112, en clair, en sombre et à × 1,3) : conforme, aucun
plantage. À × 1,3, le texte « Rechercher au lancement » arrivait à 5 dp de son interrupteur (16 dp dans les autres
réglages).

**L'aperçu validé montre l'écart** : sa ligne `.swrow` met 12 px entre le texte et l'interrupteur (`gap: 12px`). Le code
n'en mettait aucun. **Corrigé** : 12 dp à droite du texte, comme l'aperçu ; rien ne change à la taille de police
normale, où le texte est loin de l'interrupteur.

**Comment c'est vérifié.** `UpdatesDialogTest` (5 tests) : à × 1,3, au moins 12 dp entre le texte et l'interrupteur ;
le test échoue sans le correctif (0 dp mesuré dans Robolectric) et passe avec.
`./gradlew check assembleDebug` vert (0.4.1113).
Run « CI » 49425957468 (9f652a1) vert, contrôle sur émulateur compris.

Code prêt pour l'essai : P41.18.7 (9f652a1), avec P41.19.1, P41.19.2, P41.18.1 à P41.18.6, P41.18.9 à P41.18.12

## 2026-12-15 (suite) — Essai de 9f652a1 : P41.18.7 conforme

**Retour de la session principale** (essai de 9f652a1, 0.4.1113, émulateur du poste) : P41.18.7 conforme, rien à
corriger. « Rechercher au lancement » garde 12 dp avant son interrupteur, comme l'aperçu validé ; à × 1,3 le texte passe
sur deux lignes sans rien couper ; à × 1,0 rien d'autre n'a bougé. Les 16 dp de sa demande étaient une erreur de sa
part : rien n'est changé. Pas encore essayé : une vraie mise à jour téléchargée puis installée.

Code prêt pour l'essai : P41.18.7 (9f652a1), avec P41.19.1, P41.19.2, P41.18.1 à P41.18.6, P41.18.9 à P41.18.12

## 2026-12-15 (suite) — Test instable `OperationScreensTest` « the rhythm of the positions… » réparé

**Demande de la session principale** : la session « Sans réseau » a vu ce test échouer une fois pendant un
`./gradlew check` complet (son rapport, après le § 33), puis passer seul et au lancement suivant. À réparer sans
rien changer à l'écran, cause trouvée, puis à lancer au moins 20 fois de suite sous charge.

**Cause** (lue dans le code). Le message « Fréquence d'envoi : toutes les 45 s » du Membre 7 naît dans
`OperationSession` quand sa vue est restée 1,2 s sans changer (`debounce(SETTLE_MS)`). Ce `debounce` tourne sur
`Dispatchers.Main`, dont l'horloge, dans Robolectric, n'avance que lorsque le test la fait avancer. La salle simulée de
la démonstration, elle, transporte le changement en temps réel, sur ses propres fils. Le test avançait les deux
horloges ensemble, à petits pas de 100 ms chacune (`idleFor(100 ms)` puis `Thread.sleep(100)`), jusqu'à 120 s : l'issue
dépendait donc de la vitesse de la machine. Toute trame de la salle arrivée pendant 1,2 s d'horloge principale relance
l'attente, et une machine chargée étale les trames sur plus de pas. La même attente avait déjà bloqué le test au
journal de P39.16 (troisième essai : « sa vue ne reste pas 1,2 s sans changer en 120 s »).

**Réparé, dans le test seul** (`app/src/testDebug/…/OperationScreensTest.kt`) :
1. toutes les vues se posent d'abord (l'horloge principale saute de 1,3 s d'un coup), pour que le Membre 7 ait sa vue
   d'avant le changement ;
2. le nouveau rythme est attendu **comme un état**, en temps réel : la vue du Membre 7 dit 45 s ;
3. puis l'horloge principale saute d'un temps de pose entier à chaque pas (1,3 s d'un coup, sans attente réelle entre
   deux pas de 100 ms), jusqu'à ce que le Membre 7 reçoive le message.
Chaque attente garde une limite de 120 s, avec un message qui dit ce qui n'est pas venu. Le code de l'application
n'est pas touché ; rien ne change à l'écran.

**Preuve.**
- Ancienne version, 5 fois de suite sous charge (deux `sha256sum /dev/zero` par cœur, test relancé à chaque fois par
  `--rerun`) : 5 réussites, 26 à 27 s. L'échec ne se reproduit pas avec la seule charge du processeur ; il est venu,
  chez « Sans réseau », pendant un `./gradlew check` complet. La cause ci-dessus vient de la lecture du code, pas
  d'un échec reproduit ici.
- Nouvelle version, **20 fois de suite sous la même charge** : 20 réussites sur 20, de 23,3 à 27,7 s.

`./gradlew check assembleDebug` vert (version inchangée, 0.4.1113 : seul un test change).
Run « CI » 49561427847 (76cd661) vert, contrôle sur émulateur compris.

Code prêt pour l'essai : test `OperationScreensTest` réparé (76cd661), avec P41.18.7 (9f652a1), P41.19.1, P41.19.2, P41.18.1 à P41.18.6, P41.18.9 à P41.18.12

## 2026-12-16 — Nouvelle méthode : tout est codé, choix par défaut appliqués

**Demande de l'utilisateur** (2026-12-16, relayée par la session principale), mot pour mot : « Changement du plan de
travail, arrête de me posé systématiquement des questions pour une version de l'app, code jusqu'à la fin en passant
par tout les procédés classique jusqu'aux tests par émulateur. Délivre moi une version debuggable avec la liste de ce
qui a été fait/changer. Je testerai sur mon téléphone et t'indiquerai les changements à faire ».

**Ce qui restait.** Rien à coder : toutes les tâches de P41.18 et P41.19 sont codées. P41.19.3 (un APK par famille de
processeurs) avait été retirée par la réponse A à la question 7 ; rien n'est donc changé à ce que la CI publie. Les deux
questions encore ouvertes prennent ma recommandation, qui était déjà ce que fait le code :
- un téléphone dont le processeur ne convient à aucune version : pas de bandeau sur la carte, seulement la ligne « 📵 »
  dans « Mises à jour » ;
- les bandeaux de la carte avec une grande police : le bouton reste à droite, le titre passe sur plusieurs lignes.
Ce qui reste ouvert ne se fait que sur le téléphone : R76 (émojis) à R84 de `docs/RECETTE.md`, et une vraie mise à jour,
qui demande qu'une version plus récente soit publiée (rien ne l'est depuis cette branche privée).

## Pour l'utilisateur : ce qui a changé

- 🔓 La première fois qu'une mise à jour se télécharge, ToolMap demande d'abord, une seule fois, l'autorisation
  d'installer des applications (« Ouvrir les réglages » ou « Plus tard »).
- 📶 Si le réseau coupe pendant le téléchargement, une fenêtre le dit ; la suite se télécharge toute seule au retour du
  réseau, à partir de là où elle s'était arrêtée, même ToolMap fermé.
- ⏸️ Pendant la coupure, la notification « En attente du réseau » montre ce qui est déjà téléchargé, avec « Annuler ».
- 📦 Sur Android 12 et plus, la mise à jour s'installe sans demander de confirmation.
- 📦 Si vous enregistrez une trace, partagez votre position ou suivez un itinéraire, ToolMap ne s'installe pas tout de
  suite : une fenêtre propose « Après l'enregistrement » (ou « Après le partage », « Après le guidage ») ou « Installer ».
- 📦 Quand ToolMap n'est pas à l'écran, la notification « ToolMap … est prête » paraît, avec la montagne de ToolMap dans
  la barre d'état, sans son.
- ✅ Après l'installation, la notification « ToolMap est à jour » avec « Ouvrir », puis, à la réouverture, un bandeau
  « 🎉 ToolMap … installée » avec « Nouveautés ».
- 📰 « Nouveautés » est une page écrite pour vous, une ligne par changement, avec des dates en clair.
- 🎁 Menu ▸ Plus ▸ « Mises à jour » montre « Ce qui change » dans la version proposée, et selon le cas « 🔎 Recherche de
  la dernière version… », « 📡 GitHub ne répond pas » ou « ✅ C'est la dernière version ».
- 📵 Une version qui demande un Android plus récent que celui du téléphone n'est pas proposée : un bandeau le dit sur la
  carte, et « Mises à jour » dit que vous gardez votre version, qui marche toujours.
- 📵 Si c'est le processeur du téléphone qui ne convient pas : pas de bandeau, seulement la ligne dans « Mises à jour »
  (choix par défaut).
- ⚠️ Si Android refuse une mise à jour, une fenêtre en dit la raison et quoi faire (par exemple, désinstaller après une
  sauvegarde quand les signatures diffèrent).
- 📱 « Partager l'app » dit pour quels téléphones est le lien (« Pour Android 8 ou plus ») ; sur un téléphone trop
  ancien pour la dernière version, « Envoyer ma version » envoie l'application installée, par Quick Share ou Bluetooth.
- 📦 L'application à télécharger pèse 34 Mo au lieu de 83 (la version de debug : 47 Mo).
- 🔤 Avec une grande taille de texte, les bandeaux de la carte gardent leur bouton à droite : le titre passe sur
  plusieurs lignes (choix par défaut).
- 🧪 Dans la version de debug seulement, Menu ▸ Plus ▸ « Textes de la mise à jour » montre chaque bandeau, chaque
  fenêtre et chaque notification de la mise à jour, pour vérifier que les émojis s'affichent bien sur votre téléphone
  (essai R76).

Code prêt pour l'essai : P41.18.1 à P41.18.12, P41.19.1, P41.19.2 (dernier code : 76cd661, version 0.4.1113)

## État à l'arrêt (16/12/2026)

Arrêt demandé par l'utilisateur le 16/12/2026 (relayé par la session principale) : « Wrap up tout les sous session,
nous allons passer à 1 seul session. Ne fini pas les projets, écrit juste ou chaqu'un en est. »

**Branche** : `claude/eager-fermi-sh7zkz`, privée (`.conception-privee` gardé : la CI ne publie rien). `main` jamais
touché. Version 0.4.1113.

**Fini et vérifié** (`./gradlew check assembleDebug` vert, CI verte avec le contrôle sur émulateur, textes, fenêtres
et notifications vus sur l'émulateur du poste par la session principale entre le 13 et le 15/12) :
- P41.19.1 bibliothèques natives compressées (APK de debug 47 Mo) ; P41.19.2 R8 sans renommage (APK de release
  34,3 Mo) ;
- P41.18.1 à P41.18.7 et P41.18.9 à P41.18.12 : autorisation avant le téléchargement, reprise du téléchargement,
  attente du réseau, installation sans confirmation ou retenue, « ToolMap est à jour » et bandeau, page
  « Nouveautés », note de release et « Ce qui change », les trois états de « Mises à jour », versions qui ne vont pas
  sur le téléphone, « Partager l'app » et « Envoyer ma version », écran de debug « Textes de la mise à jour »,
  rapports `UPDATE` ;
- les corrections des essais : canaux des notifications, attente qui remplace le téléchargement, « prête » avec la
  montagne dans la barre d'état (réponses 13 a, 14 a), 12 dp avant l'interrupteur de « Rechercher au lancement » ;
- tests réparés : `MeasureViewModelTest`, `OperationScreensTest` (« the rhythm of the positions… », 20 sur 20 sous
  charge).

**Commencé et non fini** : rien. Aucun travail en cours hors commit.

**Reste à faire** (rien à coder) :
- les essais sur téléphone : R76 (émojis, avant toute release) puis R77 à R84 de `docs/RECETTE.md` (P41.18.8,
  P41.19.4) ;
- le parcours réel d'une mise à jour (offre, téléchargement, coupure, installation, refus) : il faut une version plus
  récente publiée, ce que cette branche privée ne fait pas ;
- les tâches de `docs/PLAN.md` restent 🔄 tant que ces essais ne sont pas faits ;
- le jour de la fusion vers `main` : retirer `.conception-privee` seulement avec l'accord de l'utilisateur (sinon rien
  n'est publié).

**Bloqué, et pourquoi** :
- un APK par famille de processeurs sur les versions publiques : non codé. La tâche P41.19.3 a été retirée par la
  réponse A à la question 7 (un APK pour tous) ; la reprendre change ce que la CI publie, donc attend le feu vert de
  l'utilisateur pour une version publique ;
- la vraie mise à jour : attend une version publique plus récente (même raison).

**Dernier commit** : `c930c11f` (rapport, documentation seule), run « CI » 49733585493 vert. Dernier code : `76cd661`
(test `OperationScreensTest`), run 49561427847 vert, contrôle sur émulateur compris. Dernier code de l'application :
`9f652a1` (0.4.1113), run 49425957468 vert. Aucun artefact `toolmap-debug-apk` n'est plus attaché à ces runs (la CI
ne garde que le dernier) : recompiler la branche (`tools/emulator/branch-check.sh`, et `-Ptoolmap.debuggable=true`
pour un APK debuggable).

**Pièges pour reprendre** :
- `./gradlew spotlessApply` seul, avant `./gradlew check assembleDebug` ; puis `CI=true ./gradlew help` avant de
  pousser (le numéro de version suit l'empreinte des sources) ;
- `docs/JOURNAL.md` ne compte plus dans l'empreinte (ADR-232) : une retouche du journal seul ne change pas le numéro ;
- Robolectric passe par le miroir de Google (`scripts/gradle-init/cloud-mirror.init.gradle`, à copier dans
  `~/.gradle/init.d`) : sans lui, la CI sans cache a échoué une fois sur le téléchargement de son jar ;
- un rendu d'écran en thème sombre et à police 1,3 : `./gradlew :app:testDebugUnitTest --tests '*UpdateRenderTest*'
  -Ptoolmap.renders=<dossier>` ; pour la police, `RuntimeEnvironment.setFontScale` (un `LocalDensity` ne passe pas
  dans les fenêtres) ;
- les tests Robolectric qui attendent la démonstration du mode « Opération » mêlent deux horloges (fil principal de
  Robolectric, temps réel de la salle simulée) : attendre un état, puis faire sauter l'horloge principale d'un coup,
  jamais à petits pas mêlés de `Thread.sleep` ;
- répéter un test : `--rerun`, sinon Gradle reprend le résultat précédent sans relancer ;
- les petites icônes des notifications : flèche d'Android pour le téléchargement et l'attente, montagne
  `ic_stat_toolmap` pour « prête » et « à jour » ; un canal créé ne change plus d'importance (d'où le canal
  `app-update-ready`) ;
- l'émulateur n'existe pas dans le conteneur cloud : les captures se font sur le poste.

Code prêt pour l'essai : P41.18.1 à P41.18.12, P41.19.1, P41.19.2 (dernier code : 76cd661, version 0.4.1113)
