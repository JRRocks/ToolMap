# Publication — signature, formats, taille (P10.3)

> Décision : ADR-027, précisée par ADR-045 (téléversement des artefacts non bloquant). Workflow : `.github/workflows/release.yml`. Configuration : `app/build.gradle.kts`.

## 1. Ce qui sort

| Fichier | Taille mesurée (suite 16) | Usage |
|---|---|---|
| APK de debug de la CI (`toolmap-debug-apk`) | 114,9 MB avant le filtre d'architectures (4 ABI) | installation par l'utilisateur, signé par la clé de publication quand son secret existe, sinon par la clé de debug publique (ADR-047) |
| APK de release non réduit (`assembleRelease`) | 82,3 MB (3 ABI : `arm64-v8a`, `armeabi-v7a`, `x86_64`) | installation directe une fois signé |
| Bundle de release (`bundleRelease`, `.aab`) | 42,5 MB | dépôt sur Google Play, qui livre à chaque téléphone sa seule architecture |
| APK de release depuis P41.19 (R8 sans renommage, bibliothèques natives compressées, ADR-234) | ≈ 34 MB | essai sur téléphone avant publication (P41.19.4) |

Les bibliothèques natives de MapLibre (≈ 13 MB par architecture) et de WebRTC (≈ 12 MB par architecture) font l'essentiel du poids ; celle du moteur de calcul (Rust, ADR-119) pèse 0,3 à 0,5 MB par architecture. Le filtre `abiFilters` retire le x86 32 bits ; l'AAB supprime en plus les architectures inutiles pour chaque téléphone.

### Nom des fichiers APK

`ToolMap-<phase>-<version>.apk`, où `<phase>` vaut `debug`, `pre-release` ou `release`, et `<version>` est le `versionName` (`version.properties`, lu par `app/build.gradle.kts`) : par exemple `ToolMap-debug-0.2.0.apk`, pour la version 0.2.0 (règle : « Numéro de version » ci-dessous). Le nom est fixé dans `app/build.gradle.kts` (bloc `androidComponents`), donc identique en local et sur la CI. Le `versionCode` (numéro d'exécution du workflow) n'y figure pas : le run de l'artefact le donne. `pre-release` n'est pas encore un type de build de l'application : la phase arrivera avec le premier build de pré-publication. Le type de build `benchmark` (P15.1, ADR-057 : release avec R8, non debuggable, signée avec la clé de debug fixe, donc installable par-dessus l'APK de debug) sort sous le même schéma : `ToolMap-benchmark-<version>.apk`, en local seulement (la CI ne le compile pas). Les artefacts GitHub gardent leur nom (`toolmap-debug-apk`, `toolmap-release-apk`) ; le zip contient le fichier ainsi nommé.

### Numéro de version

Tant que l'application n'est pas publiée, le `versionName` a la forme `0.MINEUR.CORRECTIF` (ADR-040) :

- une livraison qui ajoute une fonction ou change l'interface passe au **MINEUR** suivant, et le CORRECTIF repart à 0 (`0.1.0` → `0.2.0`) ;
- une livraison qui ne corrige que des défauts passe au **CORRECTIF** suivant (`0.2.0` → `0.2.1`).

**Le CORRECTIF augmente tout seul** (ADR-059, qui remplace le point 2 d'ADR-040). Le numéro est dans `version.properties` (racine), avec l'empreinte `sourceHash` des sources dont il a été compilé. À chaque build local qui produit un APK ou un bundle (tâches `assemble*`, `bundle*`, `install*`, `package*`), `app/build.gradle.kts` recalcule l'empreinte (SHA-256 des fichiers Gradle, des jeux de sources hors tests de `:app`, `:core`, `:data`, `:p2p` et des titres et objectifs du journal, que « Nouveautés » copie dans l'APK ; retours chariot ignorés) ; si elle a changé, le CORRECTIF prend +1 et le fichier est réécrit. Deux APK différents n'ont donc jamais le même numéro, quel que soit le changement ; un APK recompilé à l'identique garde le sien. Les synchronisations de l'IDE, les tests et le style ne consomment pas de numéro ; un build qui échoue après l'incrémentation laisse un trou dans la suite, sans importance.

Pour un nouveau MINEUR ou MAJEUR (règle ci-dessus), écrire le numéro à la main dans `version.properties` (`version=0.5.0`) et vider `sourceHash` : le build suivant le garde tel quel. `version.properties` se committe et se pousse avec le changement. **La CI n'écrit jamais** : si les sources poussées ne correspondent pas à l'empreinte (poussées sans build local), le build échoue avec un message qui dit de compiler l'APK en local. Limite : deux copies de travail qui partent du même numéro (poste Windows et session cloud) peuvent produire chacune le même numéro suivant ; ne travailler que dans une copie à la fois, ou, en fusionnant, prendre le plus grand des deux +1.

Le numéro apparaît dans le nom de l'APK, dans le titre de la pré-version de debug, dans l'écran « Aide et à propos » et dans le nom du miroir Drive (`ToolMap.<version>.apk`) ; le journal (`docs/JOURNAL.md`) indique le numéro livré dans chaque entrée. `1.0.0` est une décision de l'utilisateur, prise quand l'application aura été essayée sur un téléphone et qu'une publication est prévue. Le `versionCode` ne suit pas ce numéro (ADR-027, point 4).

### Place occupée par les artefacts

Le compte GitHub gratuit a **0,5 Go de stockage d'artefacts par mois, partagé entre tous ses dépôts** (et avec GitHub Packages). L'usage se compte en Go × heures : un APK de 50 Mo gardé tout le mois prend 10 % du forfait, et effacer un artefact arrête de consommer sans rendre ce qui l'a déjà été. Quand le forfait est épuisé, la CI ne peut plus téléverser (« Artifact storage quota has been hit ») jusqu'au recalcul, toutes les 6 à 12 h, ou jusqu'au mois suivant.

D'où, dans `ci.yml`, l'étape « Delete old artifacts » à chaque push, avant le téléversement : elle **supprime les `toolmap-debug-apk` précédents avant de téléverser celui du run** (il n'en reste qu'un ; l'ancien texte, « le plus récent », était faux : le code en gardait deux), efface les rapports d'échec (`reports`, de toute façon gardés 7 jours au plus) et ne touche pas aux artefacts de release. Un lien d'APK donné à l'utilisateur reste donc valable jusqu'au push suivant qui réussit son téléversement. L'étape ne fait jamais échouer la CI (`continue-on-error`) et ne tourne pas sur les pull requests (jeton en lecture seule).

Le téléversement de l'APK (`Upload debug APK`) et celui des rapports (`Upload reports`) sont **non bloquants** depuis ADR-045 : quand le quota refuse l'envoi, la CI reste verte, le journal de l'étape donne la cause (« Artifact storage quota has been hit »), et l'APK reste livré par la pré-version du paragraphe suivant, qui ne compte pas dans le quota. Le run d'un tel push n'a alors pas d'artefact : c'est le lien de la pré-version qu'il faut donner.

**Garde de livraison** (ADR-046) : la dernière étape, « Check that the APK was delivered », ne tourne que sur un push et seulement si les étapes bloquantes précédentes ont réussi. Elle passe si l'artefact a été téléversé, ou si la pré-version `debug-<sha7>` porte un APK (y compris sur un re-run du même commit, où la pré-version existe déjà). Elle **échoue** si aucun des deux n'existe : un run vert n'a donc jamais zéro APK livré sur un push. Une pull request n'a pas de pré-version : la garde ne s'y applique pas.

### Contrôle sur émulateur avant toute publication (ADR-117)

Demande de l'utilisateur du 2026-11-09 (règle dans `CLAUDE.md`). Dans `ci.yml`, après « Style, lint, unit tests, debug APK » et avant toute publication, le job active KVM et démarre un émulateur (`reactivecircus/android-emulator-runner@v2`, API 34, x86_64, `google_apis`), puis lance `tools/emulator/smoke.sh` : installation de l'APK du run, lancement par le lanceur, attente de l'écran de la carte ; plantage Java ou natif, ANR, écran de rapport de plantage au premier plan ou appli absente font échouer le job. Les étapes qui publient (« Delete old artifacts », pré-release `debug-*`, release `android-<version>`, artefact `toolmap-debug-apk`) viennent après et sont sautées si le contrôle échoue : une version qui ne démarre pas n'est jamais proposée par la mise à jour de l'appli (§7, qui lit ces releases). Capture, vue de la fenêtre (`ui.xml`) et journal : artefact `emulator-check`, gardé 14 jours, aussi en cas d'échec ; les textes de l'écran et le poids de la capture sont aussi écrits dans le journal du job, seul lisible depuis une session cloud (son réseau n'atteint pas le stockage des artefacts). Premier run : 2026-11-09, 0.4.213, Android 14, contrôle en 2 min 40 s. Même contrôle dans `release.yml` (artefact `emulator-check-release`). Le même script sert sur le poste Windows avant un push.

### Depuis le 2026-11-10 : toute release porte l'APK de release (ADR-121)

Décision de l'utilisateur : « toute release se fait en APK native, les debug seront uniquement durant la conception » ; « à chaque push, release en APK native, plus de debug sur GitHub hormis les artefacts ». **Ce paragraphe remplace ce que les deux suivants disent du contenu des releases** (ils restent pour l'histoire) :

- À chaque push (toute branche sauf `dependabot/…`), quand la clé de publication est dans les secrets, `ci.yml` compile `check assembleDebug assembleRelease`, contrôle **les deux APK** sur l'émulateur (release d'abord, puis debug ; captures dans `emulator-check/release/` et `emulator-check/`), puis publie **l'APK de release** dans `android-<version>` :
  `https://github.com/JRRocks/ToolMap/releases/download/android-<version>/ToolMap-release-<version>.apk`
- Les deux dernières versions restent gardées ; une version déjà publiée garde sa release.
- **Plus de pré-version `debug-<sha7>`**, plus d'APK de debug dans une release. L'APK de debug n'est livré que par l'artefact `toolmap-debug-apk` du run (connecté à GitHub), pour la conception.
- Sans clé de publication : ni APK de release, ni release publiée ; seul l'artefact de debug (clé de debug publique).
- **Conception privée** (ADR-124, 2026-11-13) : une branche qui porte le fichier `.conception-privee` à sa racine ne publie aucune release ; ses APK restent dans les artefacts du run.
  - **2026-11-24, première publication de la conception** (ADR-145) : avec le feu vert de l'utilisateur, le commit de la 0.4.291 sans le fichier est poussé sur `main` en avance rapide, et seul le run de `main` publie ; la branche de conception reprend le fichier au commit suivant, poussé après ce run. La release reste sans le mode « Opération » (ADR-130).
  - **2026-11-25, le mode « Opération » dans la release** (ADR-146 ; choix de l'utilisateur : « Oui, ouvre-le ») : son code, ses textes, son lien et son service passent dans `main` ; l'APK de release (et celui de benchmark) le montre comme l'APK de debug, sans la démonstration ni les commandes des captures (`BuildConfig.DEV_TOOLS`). Le contrôle sur émulateur de la release vérifie le lien `toolmap://operation`, le service et la carte « Opération » (`tools/emulator/operation-release.sh`). La version qui le porte part quand la session principale le dit, comme la 0.4.291 (ADR-145) ; d'ici là la branche garde `.conception-privee`.
- Garde de livraison : passe si la release `android-<version>` porte un `ToolMap-release-*.apk`, sinon si l'artefact de debug a été téléversé.
- `versionCode` = `MAJEUR × 10 000 000 + MINEUR × 100 000 + CORRECTIF` (`0.4.231` → `400231`), pour tous les types de build et les deux workflows ; `-Ptoolmap.versionCode` le remplace. Le workflow « Release » ne passe plus le numéro du run ; il sert à produire le bundle Google Play (`.aab`) et un APK réduit par R8 à essayer.
- L'application lit `ToolMap-release-<version>.apk` (et l'ancien nom `ToolMap-debug-…`) dans les releases `android-*` (§7). **Une installation jusqu'à la 0.4.230 ne connaît que l'ancien nom** : la **0.4.231 est la version passerelle** (demande de l'utilisateur, ADR-122). Sa release `android-0.4.231` porte le même APK de release sous deux noms, `ToolMap-release-0.4.231.apk` et `ToolMap-debug-0.4.231.apk` (copie octet pour octet, ajoutée à la main le 2026-11-10), et **n'est jamais retirée** : `ci.yml` la saute quand il supprime les anciennes versions. Une ancienne installation se voit donc proposer la 0.4.231, l'installe par-dessus (même clé, données gardées), et la 0.4.231 lit les releases suivantes. Aucune autre release ne porte le nom `ToolMap-debug-…`. L'application ne lit que les dix releases les plus récentes du dépôt : la passerelle doit rester parmi elles (aujourd'hui : deux versions Android, la passerelle, deux iOS).
- `scripts/drive-mirror.ps1` archive les APK des releases (`ToolMap.<version>.apk`) ; l'artefact de debug n'est plus jamais archivé.
- Ce que l'APK de release n'a pas, par rapport à l'APK de debug : les outils d'essai (`DEV_TOOLS` : diagnostic des tuiles dans « Plus », journal d'événements agrandi et copié dans logcat, version d'essai de la mise à jour), les lignes `ToolMapPerf`, la mesure du moteur par `dumpsys`.

### Depuis le 2026-11-19 : le lien fixe de « Partager l'app » (ADR-137)

Demande de l'utilisateur du 2026-11-19 (P40.1, `docs/previews/partager-app/questions.md`, réponse 2 a). La page « Partager l'app » montre, en QR code et en texte, un lien qui ne change jamais :

`https://github.com/JRRocks/ToolMap/releases/latest/download/ToolMap.apk`

- GitHub l'envoie au fichier `ToolMap.apk` de la release marquée « Latest ». L'étape « Publish the Android release » de `ci.yml` joint donc à chaque release `android-<version>` **une copie de son APK de release nommée `ToolMap.apk`** (mêmes octets que `ToolMap-release-<version>.apk`).
- La mise à jour de l'application (`GitHubReleases.latestApk`, §7) et `scripts/drive-mirror.ps1` ne lisent que les noms avec version (`ToolMap-<type>-<version>.apk`) : la copie ne compte pas pour eux.
- Première copie jointe à la main le 2026-11-19 par la session principale : `android-0.4.235` (82 378 366 octets, mêmes octets que `ToolMap-release-0.4.235.apk`) ; le lien fixe répond en HTTP 200.
- Sur une branche de conception privée (`.conception-privee`, ADR-124), rien n'est publié : l'étape n'agit qu'une fois le travail fusionné dans `main`.
- **Limite** : une release publiée depuis une autre branche publique avant cette fusion, avec le code d'avant, n'aurait pas la copie ; tant qu'elle est « Latest », le lien fixe ne mène à rien (erreur 404), jusqu'à la release suivante publiée avec ce code (ou une copie jointe à la main).

### Release de debug (retirée le 2026-11-10, ADR-121)

Les fichiers d'une release GitHub ne comptent pas dans le quota d'artefacts. Donc, à chaque push **sur `main`**, l'étape « Publish the debug APK » crée une **pré-release** `debug-<sha7>` (commit exact, titre « ToolMap debug <version> (<sha7>) ») qui porte l'APK sous son nom `ToolMap-debug-<version>.apk`. Seule la plus récente est gardée : les anciennes pré-releases `debug-*` et leurs étiquettes sont supprimées. Le lien de téléchargement direct est :

`https://github.com/JRRocks/ToolMap/releases/download/debug-<sha7>/ToolMap-debug-<version>.apk`

Le dépôt étant public (depuis le 2026-10-27), ce lien se télécharge sans compte GitHub ; l'artefact d'un run, lui, demande d'être connecté. **Seule `main` publie** (P31, ADR-094) : l'application propose la plus récente de ces pré-versions comme mise à jour (§7), une branche de travail ne doit donc pas en créer ; son APK n'est livré que par l'artefact du run, et la garde de livraison ne regarde alors que lui.

### Releases Android (les deux dernières versions) et archive sur le Drive

Demande de l'utilisateur du 2026-10-29 (ADR-099). À chaque push, **sur toute branche sauf `dependabot/…`**, l'étape « Publish the Android release » de `ci.yml` publie l'APK du run en **release** (pas une pré-version) `android-<version>`, titrée « ToolMap Android <version> », sur le commit exact, avec l'APK sous son nom `ToolMap-debug-<version>.apk` :

`https://github.com/JRRocks/ToolMap/releases/download/android-<version>/ToolMap-debug-<version>.apk`

- **Seules les deux versions les plus récentes sont gardées** (ordre des numéros de version, pas des dates) : la plus récente est marquée « Latest », la troisième est supprimée avec son tag. Une version déjà publiée garde sa release (un commit qui ne change pas la version, comme une ligne de journal, n'en crée pas d'autre) ; une version plus ancienne que les deux publiées n'est pas publiée.
- ~~L'application ignore ces tags~~ (ADR-099, remplacé le 2026-11-02) : sa recherche de mise à jour lit les `android-*` comme les `debug-*` et propose la plus haute version (§7, ADR-104).
- Étape non bloquante, comme la pré-version de debug : la garde de livraison ne la regarde pas.
- **Archive sur le Drive** : `scripts/drive-mirror.ps1`, lancé sur le poste Windows après le run vert du dernier push, copie dans `APK release/ToolMap.<version>.apk` chaque release `android-*` absente du Drive (ou de taille différente) et, si la version du commit courant n'a pas de release, l'artefact de son run. Jamais l'APK compilé en local, signé avec la clé de debug publique (§2). Un APK compilé par une session cloud n'est archivé que s'il est encore dans les deux releases gardées à la session suivante sur le poste Windows.
- **iOS** : même règle (`ios-<version>`) dès que la CI iOS (`ios.yml`, branche de P32) produit une application ; elle ne compile aujourd'hui que des tests (P32.1).

Premières releases, publiées à la main le 2026-10-29 avec les APK des runs 40944025576 et 40948355188 (clé de publication vérifiée par `apksigner`) : `android-0.4.142` et `android-0.4.143`.

## 2. Signature

La clé de publication **n'est jamais dans le dépôt** (`*.jks` et `*.keystore` sont ignorés, sauf la clé de debug publique). `app/build.gradle.kts` crée la configuration `release` si `TOOLMAP_KEYSTORE_FILE` existe dans l'environnement, avec `TOOLMAP_KEYSTORE_PASSWORD`, `TOOLMAP_KEY_ALIAS` et `TOOLMAP_KEY_PASSWORD`. Sans clé, `assembleRelease` et `bundleRelease` réussissent et produisent des fichiers **non signés** (un APK non signé ne s'installe pas ; Google Play signe lui-même un bundle déposé).

**Elle signe aussi l'APK de debug de la CI** (ADR-047) : quand les secrets existent, `ci.yml` décode la même clé et la configuration `debug` la prend. Sans secret, la CI signe avec la clé de debug publique (`app/debug.keystore`, mot de passe `android`, donc connu de tous) et le dit dans le journal et dans les notes de la pré-version. Une installation signée par une autre clé doit être **désinstallée une fois** avant l'APK signée par la clé de publication (les données locales partent, sauf sauvegarde P9.6). L'étape « Show the signer of the debug APK » affiche l'empreinte SHA-256 du certificat ; celle de la clé de debug publique est `E4:E1:CF:D2:06:03:A5:C2:2E:8E:C2:0A:3C:17:D7:85:36:44:01:AA:51:B9:24:05:91:99:FA:6D:72:C3:EE:A9`.

Créer la clé (une seule fois, **sur ton ordinateur**, jamais dans le dépôt, ni dans une session ou un chat). **À conserver hors du dépôt, avec ses mots de passe, dans un gestionnaire de mots de passe : perdue, elle interdit toute mise à jour de l'application déjà installée.**

```
keytool -genkeypair -v -keystore toolmap-release.jks -alias toolmap -keyalg RSA -keysize 4096 -validity 10000
```

Encoder le fichier sur une seule ligne, pour le secret :

```
base64 -w0 toolmap-release.jks > toolmap-release.b64
```

(macOS : `base64 -i toolmap-release.jks | tr -d '\n' > toolmap-release.b64` ; Windows, PowerShell : `[Convert]::ToBase64String([IO.File]::ReadAllBytes("toolmap-release.jks")) | Set-Content toolmap-release.b64`.)

Pour que le workflow signe : dans les paramètres du dépôt GitHub (Settings ▸ Secrets and variables ▸ Actions ▸ New repository secret), créer quatre secrets :

| Nom du secret | Valeur |
|---|---|
| `TOOLMAP_KEYSTORE_BASE64` | le contenu de `toolmap-release.b64` |
| `TOOLMAP_KEYSTORE_PASSWORD` | le mot de passe du magasin, choisi avec `keytool` |
| `TOOLMAP_KEY_ALIAS` | `toolmap` |
| `TOOLMAP_KEY_PASSWORD` | le mot de passe de la clé (souvent le même) |

Puis supprimer `toolmap-release.b64` : le secret suffit.

**État (2026-10-29, P31.1)** : la clé existe, créée sur le poste Windows de l'utilisateur dans un dossier hors du dépôt (`C:\Users\<utilisateur>\.toolmap-signing\`), avec un fichier de mot de passe et un script `set-github-secrets.ps1` qui pose les quatre secrets par `gh secret set`. Empreinte SHA-256 du certificat : `85:33:4C:0A:85:37:07:F5:7F:B2:BE:DF:6E:65:49:9A:5E:B4:51:EE:DB:93:87:32:C9:2F:4F:CD:A6:A0:D3:A4` (ADR-094). À ranger, avec son mot de passe, dans un gestionnaire de mots de passe. Les quatre secrets sont posés depuis le 2026-10-29 (script relancé par l'utilisateur après un échec réseau) : la CI signe avec la clé de publication à partir du premier run qui suit.

## 3. Lancer une release

Actions ▸ Release ▸ Run workflow (ou pousser une étiquette `v<version>`, par exemple `v0.2.0`). Le numéro de version interne (`versionCode`) est le numéro d'exécution du workflow ; le nom (`versionName`) est dans `version.properties`, à jour après un build local, avant l'étiquette. Les artefacts : `toolmap-release-apk`, `toolmap-release-aab` (et `toolmap-r8-mapping` si R8 était demandé : sans ce fichier, les traces de plantage ne se lisent pas).

En local : `ANDROID_HOME=… TOOLMAP_KEYSTORE_FILE=… … ./gradlew assembleRelease bundleRelease`.

## 4. R8 dans l'APK de release, sans renommage (P41.19.2, ADR-234)

Depuis P41.19.2 (2026-12-13), le type de build `release` passe par R8 (`isMinifyEnabled`, `isShrinkResources`) **sans
renommage** (`-dontobfuscate` dans `app/proguard-rules.pro`) ; la propriété `-Ptoolmap.minify` n'existe plus. Avec les
bibliothèques natives compressées (P41.19.1), l'APK de release passe d'environ 83 à 34 Mo (mesures :
`docs/specs/app-update.md` § 4.1). Les tickets des bogues (ADR-116) et les plantages gardent les vrais noms de classes et
de méthodes : le fichier de correspondance (`mapping.txt`) n'est ni gardé ni envoyé. Les bibliothèques fournissent leurs
règles (MapLibre, WebRTC, Room, Hilt, kotlinx.serialization, CameraX, OkHttp) ; le JNI du moteur natif est couvert par la
règle `native` de `proguard-android-optimize.txt` et par l'absence de renommage. Ce que le contrôle sur émulateur de la CI
voit à chaque push : lancement, carte, moteur natif aux commandes et mesuré. Ce qu'il ne voit pas, à essayer sur le
téléphone avant de publier ainsi (P41.19.4, `docs/RECETTE.md`) : scan d'un QR code, partage de position (WebRTC et
serveur), itinéraire (BRouter), impression PDF, sauvegarde et restauration, GPX, et la mise à jour elle-même. Une règle
qu'un plantage demande s'ajoute à `app/proguard-rules.pro` avec la trace qui la justifie.

## 5. Licence du code

**Non choisie.** Sans fichier `LICENSE`, le code reste « tous droits réservés » à son auteur : c'est à lui de choisir (GPL-3.0 pour que les dérivés restent libres, MIT ou Apache-2.0 pour une réutilisation sans condition). Toutes les bibliothèques embarquées sont sous licences permissives (BSD, Apache 2.0) et compatibles avec n'importe lequel de ces choix ; l'écran « Aide et à propos » les liste (`ThirdParty.kt`, gardé à jour par un test).

## 6. Avant la première publication

- Essayer l'APK sur un téléphone (cartes, traces, partage, impression, sauvegarde) : toutes les lignes 🔄 de `PLAN.md`.
- Créer la clé de publication et les secrets (§2).
- Choisir la licence (§5) et le nom du paquet définitif (`fr.toolmap` pour l'instant : le changer plus tard coûte une désinstallation).
- Dépôt public (2026-10-27, journal sessions 65 et 66) : `JRRocks/ToolMap` est reparti d'un seul commit, sans l'historique, qui portait l'adresse e-mail de l'utilisateur ; l'historique complet reste dans le dépôt privé `JRRocks/ToolMap-Archive`. Un dépôt public montre tout : historique, `refs/pull/*`, journaux des runs, artefacts et pré-version `debug-<sha7>` (son APK contient l'adresse et la clé Firebase, comme tout APK distribué). Les commits se font avec l'adresse `noreply` de GitHub ; les 4 secrets de §2 et les 2 du serveur (`TOOLMAP_FIREBASE_DB_URL`, `TOOLMAP_FIREBASE_API_KEY`) sont à créer dans chaque nouveau dépôt.
- Fiche Google Play : politique de confidentialité (le texte de l'écran « Aide et à propos » est le point de départ), déclaration de l'usage de la localisation en arrière-plan (services de premier plan de type `location`) et de la caméra (scan de QR).

## 7. Mise à jour depuis GitHub (P31, ADR-094)

L'application cherche elle-même une version plus récente et l'installe, à partir des releases `android-<version>` de toute branche et de la pré-version de debug de `main` (§1 ; ADR-104 depuis le 2026-11-02). Écrans validés le 2026-10-29 : `docs/previews/p31-mise-a-jour.html`, variante D pour le message, B pour la progression.

| Étape | Ce qui se passe | Code |
|---|---|---|
| Recherche | Au lancement (nouvelle activité, pas une rotation), sauf mode hors ligne ou « Rechercher au lancement » coupé ; ou « Rechercher » du dialogue « Mises à jour ». Requête anonyme `GET https://api.github.com/repos/JRRocks/ToolMap/releases?per_page=10` (limite de GitHub : 60 par heure et par adresse) | `UpdateController.check`, `GitHubReleases` (`:core`) |
| Choix | Releases non brouillons dont l'étiquette commence par `android-` ou `debug-` (ADR-104) ; version lue dans le nom `ToolMap-debug-<version>.apk` de leur fichier ; la plus haute, proposée si elle dépasse strictement la version installée (nombre par nombre) et servie en https | `GitHubReleases.latestApk`, `UpdateDecision.offer`, `AppVersion` |
| Message | Bandeau sur la carte 15 s (✕ pour le fermer) ; point rouge sur « Menu » tant qu'une version attend ; ligne « Mises à jour » sous « Plus » (« 0.4.131 disponible », « 0.4.126 · à jour, vérifiée à 10:42 ») ; dialogue « Mises à jour » (versions, interrupteur, « Mettre à jour » ou « Rechercher ») | `UpdateViews.kt`, `MainMenu.kt`, `MapScreen.kt` |
| Téléchargement | Dans l'application, écrit directement dans une session `PackageInstaller` ouverte avec la taille de l'APK (Android réserve la place d'abord : un téléphone plein échoue tout de suite, pas après le téléchargement ; aucune copie dans le cache, donc la place d'un seul APK) ; dialogue « Téléchargement de la X » (barre, Mo, « Annuler ») et notification du canal « Mises à jour de ToolMap » ; le dialogue fermé, le téléchargement continue ; une coupure : « Téléchargement interrompu », « Réessayer ». Un téléphone sans place pour l'APK (variante A validée le 2026-10-29) : dialogue « Pas assez de place », « Il faut environ 90 Mo libres pour installer la X » (taille de l'APK arrondie aux 10 Mo du dessus, `UpdateDecision.roomFor`) ; reconnu avant le téléchargement, après un échec d'écriture (`StorageManager.getAllocatableBytes`, lu une fois la session abandonnée) ou par `STATUS_FAILURE_STORAGE` d'Android | `UpdateController.startDownload`, `UpdateNotifications` |
| Installation | La session est remise à Android (permission `REQUEST_INSTALL_PACKAGES`) : Android demande la confirmation, et la première fois l'autorisation « Installer des applications inconnues » pour ToolMap ; sa réponse revient à `UpdateInstallReceiver`. | `UpdateController.install`, `UpdateInstallReceiver` |
| Refus | APK signé par une autre clé que l'installation (`STATUS_FAILURE_CONFLICT` ou `INCOMPATIBLE`) : dialogue « Installation refusée », qui dit de faire une sauvegarde, désinstaller, installer la nouvelle version, restaurer. C'est le cas, une fois, au passage à la clé de publication (§2) | `UpdateRefusedDialog` |

Un APK de debug de la CI garde le `versionCode` 1 (§3 : seul le workflow de release passe le numéro du run) ; Android remplace une installation de même `versionCode`, c'est donc le `versionName` qui décide. Les APK compilés en local ont aussi le `versionCode` 1 : une version locale plus récente que la dernière release ne se voit rien proposer.

Pour essayer sur l'émulateur sans vieille version : un APK de debug lit la version installée dans la préférence `installed_override` du fichier `updates` (`run-as fr.toolmap`, puis relancer l'application). Le journal d'événements note `update.check`, `update.downloaded`, `update.failed`, `update.install` et `update.unreachable`. Depuis le 2026-11-09 l'APK de debug n'est plus debuggable (ADR-120) : `run-as` demande un build local `-Ptoolmap.debuggable=true` (ou `adb root` sur un émulateur qui le permet).
