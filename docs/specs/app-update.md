# Mise à jour intégrée sans accrocs et APK plus léger (P41.18, P41.19)

> Conception du 2026-12-08, session cloud `p41-mise-a-jour` (propositions A1 et A2 du 2026-12-07,
> `docs/plan-propositions-2026-12.md` § 3.9). **Rien n'est codé.** Aperçus : `docs/previews/p41-mise-a-jour/`
> (`index.html` et `img/`) ; questions à l'utilisateur : `docs/previews/p41-mise-a-jour/questions.md` ; mesures, sources
> et découpage en tâches : `docs/previews/p41-mise-a-jour/rapport.md`. Les choix marqués « question n » attendent la
> réponse de l'utilisateur ; le reste est la proposition de la session.
>
> Complète, sans les remplacer tant que rien n'est décidé : `docs/specs/release.md` (§ 1 publication, § 4 R8, § 7 mise à
> jour), ADR-059 (numéro de version), ADR-094 et ADR-104 (mise à jour depuis GitHub), ADR-121 (APK de release), ADR-122
> (passerelle 0.4.231), ADR-124 (conception privée), ADR-137 (lien fixe de « Partager l'app »).

## 1. Ce qui se passe aujourd'hui (0.4.292)

### 1.1 Le parcours

| Étape | Ce que voit l'utilisateur | Où dans le code |
|---|---|---|
| Recherche | Au lancement (sauf mode hors ligne ou réglage coupé), un bandeau sur la carte 15 s : « ToolMap 0.4.292 disponible · Vous avez la 0.4.291 · 83 Mo · Mettre à jour ✕ », un point rouge sur « Menu », la ligne « Mises à jour » sous « Plus » | `MainActivity.kt:241` → `UpdateController.checkAtLaunch` (`UpdateController.kt:103`) ; requête `GitHubReleases.API_URL` (`releases?per_page=10`, `AppUpdate.kt:54`), plus haute version d'un fichier `ToolMap-(release|debug)-<version>.apk` des étiquettes `android-` et `debug-` (`AppUpdate.kt:63-86`, ADR-104, ADR-121) |
| Téléchargement | « Mettre à jour » : fenêtre « Téléchargement de la 0.4.292 », barre, « 34 / 83 Mo », « Annuler » ; fermée, le téléchargement continue, avec sa notification | `startDownload` (`UpdateController.kt:143`) : place vérifiée (`getAllocatableBytes`), session de l'installateur d'Android (`MODE_FULL_INSTALL`) créée, APK écrit **directement dans la session** (`openWrite(nom, 0, taille)`, `UpdateController.kt:287`) : aucune seconde copie |
| Coupure | « Téléchargement interrompu. Vérifiez la connexion, puis réessayez. » · « Fermer » · « Réessayer » | toute `IOException` abandonne la session (`UpdateController.kt:173-183`) : les octets reçus sont perdus, « Réessayer » repart de zéro |
| Autorisation | Après le téléchargement, la première fois : écran d'Android « Autorisation requise » → « Paramètres » → « Autoriser depuis cette source » → retour | aucune vérification avant : `commit` (`UpdateController.kt:299`) → `STATUS_PENDING_USER_ACTION` → l'écran lance la confirmation d'Android (`MapScreen.kt:1357-1363`) |
| Confirmation | À chaque mise à jour : « Voulez-vous mettre à jour cette appli ? » · « Annuler » · « Mettre à jour » ; parfois Play Protect propose d'analyser l'application | `sessionParams()` (`UpdateController.kt:269`) ne règle pas `setRequireUserAction` : pour une application qui a `REQUEST_INSTALL_PACKAGES`, Android demande alors toujours |
| Après | Android arrête ToolMap et le remplace : ToolMap ne se rouvre pas, rien ne dit que c'est fait | l'ancien processus est arrêté avant `STATUS_SUCCESS` ; `ShareBootReceiver` reçoit déjà `MY_PACKAGE_REPLACED` (pour l'écoute du groupe) |
| Nouveautés | « Plus ▸ Nouveautés » : les titres et objectifs des 5 dernières entrées du journal de bord | `WhatsNewTask` (`app/build.gradle.kts:306`) copie le journal dans `assets/whats-new.txt` ; fenêtre dans `MapScreen.kt:1394-1407` |

Captures de l'émulateur de ce parcours (2026-10-29, ToolMap 0.4.130 à 0.4.133, système en anglais) :
`docs/previews/p31-mise-a-jour-emulateur.html`. Les textes n'ont pas changé depuis ; l'habillage suit le thème actuel (« Crête », P29), que reprennent les aperçus de l'état actuel (`docs/previews/p41-mise-a-jour/`, aperçus `01` à `03`, `14` et `17`, reconstitués d'après `UpdateViews.kt` et `MapScreen.kt`).

### 1.2 Les accrocs (A1)

1. **L'autorisation arrive après les 83 Mo.** La première fois, Android demande d'autoriser ToolMap comme source
   d'installation une fois le téléchargement fini. Sur le téléphone de l'utilisateur (proposition A1), le retour des
   réglages ne ramène pas toujours à la confirmation : la session finit en `STATUS_FAILURE_ABORTED`
   (`UpdateController.kt:225`), et le « Mettre à jour » suivant retélécharge tout.
2. **Une coupure perd tout.** La session est abandonnée à la première erreur de réseau ; une application arrêtée par
   Android pendant le téléchargement (il tourne dans une coroutine du processus, sans service ni tâche planifiée) laisse
   une session orpheline qu'Android ne retire qu'au bout de 3 jours (`PackageInstallerService.MAX_AGE_MILLIS`) et que
   ToolMap ne retrouve pas.
3. **Rien après l'installation.** L'écran revient à l'accueil du téléphone ; il faut rouvrir ToolMap soi-même.
4. **Des « Nouveautés » de développeur.** Exemple, en tête de la 0.4.292 :
   « 2026-11-24 — Session 126 (suite) — [P39.14.8] Opération : le service de la position est redemandé quand ToolMap
   revient à l'écran / P39.14.8, correctif de L4 (livrée en 0.4.285), sans effet visible (demande de la session
   principale du 2026-11-24) : … ». Et parce que ces lignes entrent dans l'APK, elles entrent dans l'empreinte de
   version (`appSourceFingerprint`, `app/build.gradle.kts:90`, ADR-059) : toute retouche d'un titre du journal change le
   numéro de version.

### 1.3 La taille (A2)

APK publié `ToolMap-release-0.4.292.apk` : **83 175 838 octets (83,2 Mo)**. Contenu (mesuré le 2026-12-08) :

| Partie | Dans l'APK | Détail |
|---|---|---|
| Bibliothèques natives x86_64 (émulateurs) | 24,6 Mo | non compressées (alignées sur 16 Ko pour être lues sur place) |
| Bibliothèques natives arm64-v8a (presque tous les téléphones) | 22,9 Mo | WebRTC 11,5 Mo, MapLibre 10,9 Mo, moteur de calcul 0,43 Mo, CameraX 0,04 Mo |
| Bibliothèques natives armeabi-v7a (téléphones 32 bits) | 14,8 Mo | |
| Code (4 fichiers `.dex`) | 16,4 Mo | 45,4 Mo décompressé ; R8 désactivé (`release.md` § 4) |
| Ressources, `resources.arsc`, assets, signature | 4,2 Mo | |

Les trois familles de bibliothèques natives font **62,3 Mo, 75 % de l'APK**, et elles ne sont pas compressées.

## 2. La brique `maj-auto-github` de la Library

Fiche : https://github.com/JRRocks/Library/blob/main/moteurs/maj-auto-github/README.md (lue le 2026-12-08 ; en service
dans Popote Compagnie, intégrée à Carnet de recette).

| Point | `maj-auto-github` | ToolMap aujourd'hui | Proposé ici |
|---|---|---|---|
| Ce qui est proposé | `/releases/latest`, `versionCode` strictement supérieur | 10 dernières releases, nom de version, `android-` et `debug-` (passerelle, ADR-122) | inchangé |
| Téléchargement | fichier `.part` du stockage privé, renommé à la fin, puis `ACTION_VIEW` par un `FileProvider` | droit dans la session de l'installateur (une seule copie), place vérifiée avant | inchangé, plus la reprise (§ 3.2) |
| Autorisation d'installer | `peutInstaller()` / `ecranSourcesInconnues()` **avant** le téléchargement, sans attendre le retour des réglages | après le téléchargement, par Android | **reprise de la Library**, en attendant le retour (§ 3.1) |
| Reprise d'une coupure | non | non | oui (§ 3.2) |
| Confirmation | toujours (`ACTION_VIEW`) | toujours | plus sur Android 12 et plus quand c'est possible (§ 3.3) |
| Après l'installation | rien | rien | notification « ToolMap est à jour · Ouvrir » (§ 3.4) |
| Notes de version | la boîte de Popote montre version, notes et taille | aucune dans l'offre ; journal dans « Nouveautés » | « Ce qui change » dans l'offre, « Nouveautés » écrites pour l'utilisateur (§ 3.5) |

Ce qui est repris : la vérification de l'autorisation avant le téléchargement et l'écran des réglages d'Android
(`canRequestPackageInstalls()`, `Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES` avec `package:fr.toolmap`), et l'idée de
montrer les notes de la version dans l'offre. Le reste du moteur de ToolMap va déjà plus loin que la brique (pas de
seconde copie, place, clé différente, notifications). En retour, une fois codés et vus sur un téléphone, la reprise dans
la session, l'installation sans confirmation et la notification d'après pourront enrichir la fiche de la Library
(historique des retours d'usage) : c'est au Master de le faire.

## 3. A1 : la mise à jour sans accrocs

### 3.1 L'autorisation d'installer, avant le téléchargement

- À « Mettre à jour » (bandeau de la carte ou fenêtre « Mises à jour »), si
  `packageManager.canRequestPackageInstalls()` est faux, ToolMap ne télécharge pas : il montre sa propre fenêtre
  (aperçu `04-autorisation`) :
  « **Autoriser les mises à jour** / Android doit autoriser ToolMap à installer ses mises à jour. C'est à faire une seule
  fois : dans la page qui s'ouvre, activez « Autoriser depuis cette source », puis revenez avec la flèche Retour. »
  · « Plus tard » · « Ouvrir les réglages ».
- « Ouvrir les réglages » note la version voulue (`pending_permission = 0.4.293` dans les préférences `updates`) et
  ouvre la page d'Android de ToolMap (`ACTION_MANAGE_UNKNOWN_APP_SOURCES`, `package:fr.toolmap`).
- Au retour (reprise de l'activité), si l'autorisation est donnée et que la même version est toujours proposée :
  **question 1** : A, le téléchargement démarre seul (fenêtre de progression) ; B, la fenêtre « Autorisation donnée ·
  Télécharger la 0.4.293 (34 Mo) » attend un toucher.
- Si Android a arrêté ToolMap pendant le détour par les réglages (certains téléphones le font quand une autorisation
  change : à vérifier sur le téléphone), la préférence fait le lien : au lancement suivant, dès que la recherche retrouve
  la même version, la suite est la même qu'au retour.
- Sans autorisation au retour : rien de plus. L'offre reste (point rouge), le prochain « Mettre à jour » redemande.
- `canRequestPackageInstalls()` existe depuis Android 8 (API 26), le minimum de ToolMap : pas d'autre cas.

### 3.2 La reprise d'un téléchargement coupé

Principe : la session de l'installateur d'Android survit à une coupure, à l'arrêt de ToolMap et au redémarrage du
téléphone (Android la garde sur disque) ; on y écrit la suite au lieu de la jeter. Toujours une seule copie de l'APK.

1. **Ce que ToolMap retient** (préférences `updates`, à chaque palier de progression) : numéro de session, version,
   adresse du fichier, taille attendue, empreinte SHA-256 donnée par l'API de GitHub (champ `digest` de chaque fichier,
   `sha256:…`, présent sur toutes les releases : vérifié le 2026-12-08 sur `android-0.4.292`, `0.4.291` et `0.4.231`).
2. **Une erreur de réseau n'abandonne plus la session.** Elle n'est abandonnée que sur « Annuler », sur une erreur qui
   n'est pas une coupure (place, fichier refusé) ou quand une version plus récente remplace celle en cours.
3. **Reprise** : `installer.getSessionInfo(id)` dit si la session existe encore ; les octets déjà écrits se lisent sur le
   fichier de la session (`session.openRead(nom)`, taille du descripteur) ; la suite s'écrit à leur suite
   (`session.openWrite(nom, déjàÉcrits, reste)`, que l'installateur place par `lseek` :
   `PackageInstallerSession.doWriteInternal`, AOSP) après une requête `Range: bytes=<déjàÉcrits>-`.
4. **Réponse du serveur** : `206 Partial Content` avec `Content-Range: bytes <déjàÉcrits>-…/<taille attendue>` → on
   continue ; `200` (plage ignorée) → on réécrit depuis 0 dans la même session ; `416`, ou une taille totale différente
   (fichier remplacé) → session abandonnée, téléchargement neuf. Vérifié le 2026-12-08 : le lien de la release renvoie
   (302) vers `release-assets.githubusercontent.com`, qui répond `206`, `Accept-Ranges: bytes`,
   `Content-Range: bytes 1000-1999/83175838` et un `ETag`. `If-Range` n'est pas utilisé : la taille et l'empreinte
   suffisent à reconnaître le fichier.
5. **Vérification avant d'installer** : SHA-256 du fichier écrit (relu par `openRead`, ≈ 0,2 s pour 34 Mo) contre le
   `digest` de l'API. Différent : session abandonnée, un seul nouvel essai depuis zéro, puis « Téléchargement
   interrompu » (`Problems.expected("update.digest", …)`). Android vérifie de toute façon la signature.
6. **Session disparue** (plus de 3 jours, nettoyage d'Android au démarrage, stockage vidé) : téléchargement neuf, sans
   message de plus (`Problems.expected`).
7. **Quand reprendre** : **question 2** :
   - A : **dès que le réseau revient**, seul. Le téléchargement passe dans un `Worker` de WorkManager (déjà dans la pile)
     unique, avec la contrainte « réseau » ; en avant-plan (`dataSync`, déjà déclaré) quand il démarre ToolMap à l'écran,
     sinon en tâche ordinaire : une tâche arrêtée par Android au bout de ses 10 minutes reprend à la suivante, là où elle
     s'est arrêtée. Notification « Mise à jour en attente du réseau · 21 / 34 Mo » avec « Annuler ».
   - B : au toucher de « Reprendre » (fenêtre et notification), là où il s'est arrêté ; pas de tâche planifiée.
8. **Fenêtre de coupure** (aperçus `07`, `08` ; notification pendant l'attente : `09`) : « Connexion perdue à 21 Mo sur 34 Mo. La suite (13 Mo) se télécharge
   dès que le réseau revient. » · « Annuler la mise à jour » · « Fermer » (A) ; ou « … Touchez Reprendre quand le réseau
   est revenu. » · « Annuler » · « Reprendre » (B). Le cas « Pas assez de place » garde sa fenêtre (variante A de P31),
   calculée sur ce qui reste à télécharger.

### 3.3 L'installation sans nouvelle confirmation (Android 12 et plus)

Vérifié dans le code d'Android 14 (`PackageInstallerSession.computeUserActionRequirement` et
`PackageInstallerService` : https://github.com/aosp-mirror/platform_frameworks_base, branche `android14-release`) et
dans la documentation de `SessionParams.setRequireUserAction`
(https://developer.android.com/reference/android/content/pm/PackageInstaller.SessionParams#setRequireUserAction(int)).
Android installe sans rien demander quand **toutes** ces conditions tiennent :

| Condition | ToolMap |
|---|---|
| Android 12 (API 31) ou plus | selon le téléphone ; Android 8 à 11 : confirmation comme aujourd'hui |
| `setRequireUserAction(USER_ACTION_NOT_REQUIRED)` sur la session | à ajouter (`sessionParams()`) |
| permission `UPDATE_PACKAGES_WITHOUT_USER_ACTION` déclarée (permission normale, accordée à l'installation) | à ajouter au manifeste |
| l'application se met à jour elle-même (`isSelfUpdate`) | oui : ToolMap installe ToolMap |
| l'installation depuis ToolMap est autorisée (sinon `isInstallDisabledForPackage` force la confirmation) | oui après § 3.1, une fois |
| pas de « propriétaire des mises à jour » autre que ToolMap (Android 14, seulement si un magasin l'a réclamé) | oui pour une installation par le navigateur, les fichiers ou le lien de « Partager l'app » |
| SDK cible du **nouvel** APK assez récent : 29 sur Android 12, 30 sur 13, 31 sur 14, 33 sur 15, 34 sur 16, 35 sur 17 | oui : ToolMap vise 36 ; la marche monte à chaque version d'Android, à surveiller |
| pas plus d'une installation silencieuse par 30 s (`SilentUpdatePolicy`) | toujours le cas |

Sinon Android répond `STATUS_PENDING_USER_ACTION`, comme aujourd'hui, et la confirmation d'Android s'affiche : le code
garde les deux chemins. Play Protect reste libre d'intervenir (limite déjà dite dans A1).

Ce que l'utilisateur voit : à la fin du téléchargement, « Installation… ToolMap se ferme quelques secondes » (dernier
état de la fenêtre de progression, aperçu `10`), puis ToolMap disparaît et la notification du § 3.4 arrive.

**Pendant un enregistrement, un partage de position ou un guidage** : l'installation arrête ToolMap. L'écoute du groupe
revient seule (`ShareBootReceiver`), le partage de la position attend que ToolMap revienne à l'écran, et un
enregistrement est proposé à la reprise à la réouverture (`RecordingRecoveryDialog`), avec un trou dans la trace.
**Question 3** :
- A : sans confirmation seulement quand rien ne tourne ; sinon ToolMap demande (aperçu `11`) : « **Installer
  maintenant ?** / Un enregistrement est en cours. L'installation ferme ToolMap quelques secondes : l'enregistrement
  s'arrête, et vous pourrez le reprendre en rouvrant ToolMap. » · « Après l'enregistrement » · « Installer
  maintenant ». « Après l'enregistrement » garde la session prête ; à l'arrêt de l'enregistrement, la même fenêtre
  revient (« La 0.4.293 est prête »), ou une notification si ToolMap n'est pas à l'écran.
- B : toujours sans confirmation, même pendant un enregistrement (la reprise à la réouverture suffit).
- C : garder la confirmation d'Android à chaque fois (pas de `USER_ACTION_NOT_REQUIRED`).

### 3.4 Après l'installation : « ToolMap est à jour · Ouvrir »

- Avant `commit`, ToolMap note `update_started = {version, heure}`. Un nouveau récepteur `AppUpdatedReceiver`
  (`ACTION_MY_PACKAGE_REPLACED`, reçu par la **nouvelle** version) le lit : si la version installée est celle notée et
  que la note a moins de 24 h, il poste la notification puis efface la note. Une installation faite à la main (lien,
  `adb`) n'a pas de note : pas de notification.
- La notification (aperçu `12`) : « **ToolMap est à jour** · Version 0.4.293. Touchez pour ouvrir. » avec le bouton
  « Ouvrir » ; le toucher ouvre la carte. **Question 4** :
  - A : nouveau canal « ToolMap mis à jour », importance haute **sans son** : elle passe quelques secondes en haut de
    l'écran, puis reste dans le volet ; à la réouverture, bandeau sur la carte 15 s : « ToolMap 0.4.293 installée ·
    Nouveautés » (aperçu `13`), comme le bandeau de l'offre ;
  - B : notification seulement, dans le volet (canal actuel « Mises à jour de ToolMap », importance basse), sans bandeau ;
  - C : comme A, mais les « Nouveautés » s'ouvrent seules à la réouverture, une fois.
- Le bandeau de A et C se règle sur la version vue au dernier lancement (`last_seen_version`) : il paraît aussi après une
  installation faite à la main.
- Notifications refusées (Android 13 et plus) : pas de notification ; le bandeau suffit.

### 3.5 Des « Nouveautés » écrites pour l'utilisateur

**Le fichier.** `app/src/main/assets/nouveautes.md`, écrit à la main, la date la plus récente en haut :

```markdown
# Nouveautés de ToolMap
<!-- Pour l'utilisateur : une ligne par changement qu'il peut voir ou faire, au vouvoiement, sans numéro de tâche,
     sans nom de fichier ni de session. Quatre lignes au plus par date. Rien pour un changement invisible. -->

## 2026-12-15
- Mises à jour : ToolMap demande l'autorisation d'Android avant de télécharger, une seule fois.
- Un téléchargement coupé reprend là où il s'était arrêté.
- ToolMap pèse 34 Mo au lieu de 83.
```

- **Pas de numéro de version dans le fichier** : le numéro change à chaque build (ADR-059) et ne peut pas être écrit à
  l'avance ; les dates suffisent à l'utilisateur, et la comparaison se fait sur le texte (ci-dessous).
- **Qui l'écrit** : la session qui fait un changement visible écrit sa ligne dans le même commit, avant le dernier build
  (le fichier entre dans l'APK). Le Master relit les lignes au moment de publier sur `main`. Les entrées du journal
  gardent leur forme : elles ne sont plus copiées dans l'APK.
- **Empreinte de version** : le fichier est dans `app/src/main`, donc dans l'empreinte comme tout le reste ;
  `WhatsNewTask` et la lecture du journal par `appSourceFingerprint` disparaissent. **Une retouche du journal ne change
  plus le numéro de version** (ADR à écrire, qui remplace ce point d'ADR-059 et le fonctionnement de P16.3).
- **Dans l'application** (« Plus ▸ Nouveautés ») : les 5 dernières dates, une date en clair par groupe (« 15 décembre
  2026 »), « Version installée : 0.4.293 » en tête. **Question 5** : A, une page entière comme « Partager l'app »
  (aperçu `15` ; aujourd'hui : `14`) ; B, la fenêtre d'aujourd'hui, presque aussi haute que l'écran, avec « Fermer »
  (aperçu `16`) ; les deux montrent les mêmes phrases et défilent quand le texte dépasse. Sous « Nouveautés » dans le
  menu : « Ce qui a changé récemment » au lieu de « Les 5 dernières mises à jour ».
- **Dans la release** : l'étape « Publish the Android release » de `ci.yml` écrit en tête de la note de la release
  `android-<version>` les 10 dernières dates du fichier, entre `<!-- nouveautes -->` et `<!-- /nouveautes -->`, puis le
  paragraphe technique d'aujourd'hui (commit, signature, contrôle sur émulateur). La page de la release sur GitHub
  devient lisible pour une personne qui arrive par le lien.
- **« Ce qui change » dans l'offre** (**question 6**) : la réponse de l'API, déjà lue pour trouver l'APK, porte la note
  de chaque release (champ `body`) : pas de requête de plus. ToolMap y prend les lignes qui ne sont pas dans son propre
  `nouveautes.md` (six au plus, puis « et d'autres changements »), et les montre dans la fenêtre « Mises à jour », sous
  la taille (aperçu `18` ; aujourd'hui : `17`). Aucune ligne nouvelle : « Corrections internes : rien ne change à l'écran. »
- **Départ** : le premier fichier reprend en quelques lignes les changements visibles des dernières versions publiques
  (« Partager l'app » à la place de « Quitter », le mode « Opération ») ; l'aperçu `15` en montre un exemple.

### 3.6 États et écrans

| État (`UpdateUi`) | Fenêtre | Notification |
|---|---|---|
| offre, pas d'autorisation | « Autoriser les mises à jour » (§ 3.1) | — |
| téléchargement | « Téléchargement de la 0.4.293 » · barre · « 21 / 34 Mo » · « Annuler » | progression (comme aujourd'hui) |
| coupé (session gardée) | « Connexion perdue … » (§ 3.2) | « en attente du réseau » (A) ou « Reprendre » (B) |
| prêt, installation retenue | « Installer maintenant ? » (§ 3.3, question 3 A) | « ToolMap 0.4.293 prête à installer » (texte d'aujourd'hui) |
| installation | « Installation… ToolMap se ferme quelques secondes » | — |
| confirmation d'Android nécessaire | écrans d'Android (comme aujourd'hui) | « prête à installer » (comme aujourd'hui) |
| installée | — (bandeau à la réouverture, question 4) | « ToolMap est à jour · Ouvrir » |
| refusée (autre clé) | « Installation refusée » (inchangé) | — |
| pas de place | « Pas assez de place » (inchangé, calculé sur le reste) | — |

### 3.7 Cas limites

| Cas | Comportement proposé |
|---|---|
| Une version plus récente paraît pendant une reprise | la session en cours est abandonnée, l'offre passe à la nouvelle version (on ne finit pas une version déjà dépassée) |
| L'utilisateur touche « Annuler » dans la confirmation d'Android | Android détruit la session : le prochain essai retélécharge (comme aujourd'hui) ; c'est un refus explicite |
| ToolMap reçoit `STATUS_PENDING_USER_ACTION` malgré § 3.3 (règle d'Android non tenue) | confirmation d'Android, comme aujourd'hui ; l'événement le note (`update.install`) |
| Autorisation retirée plus tard dans les réglages | § 3.1 rejoue à la mise à jour suivante |
| Mode hors ligne de ToolMap | pas de recherche au lancement (inchangé) ; une reprise en attente attend aussi |
| Réseau mobile cher (étranger) | la reprise automatique (question 2 A) ne télécharge que ce qui manque ; « Annuler » est dans la notification |
| Une session d'une version de ToolMap plus ancienne traîne (avant cette fonction) | ignorée ; Android la retire au bout de 3 jours |
| Débogage | chaque étape a son événement (`update.permission`, `update.resume` avec l'offset, `update.digest`, `update.silent`, `update.done`) ; aucun échec silencieux (`Problems`, ADR-116) |

## 4. A2 : un APK plus léger

### 4.1 Mesures (2026-12-08)

Méthode : `./gradlew :app:assembleRelease` sur la branche de conception (sources 0.4.293, non publiées), sans R8 puis
avec R8 (`-Ptoolmap.minify=true`), puis avec R8 sans renommage (`-dontobfuscate`, ajouté par un script d'init Gradle
hors du dépôt). Les variantes « par famille » et « bibliothèques compressées » sont reconstituées en réécrivant le zip
de l'APK (Python `zipfile`, deflate niveau 6, sans signature ni alignement : ± 0,2 Mo). L'APK sans R8 compilé ici
(83 163 506 octets) a le même contenu, partie par partie, que l'APK publié de la 0.4.292 (83 175 838 octets).

| Variante | Taille | Gain |
|---|---|---|
| Aujourd'hui : un APK, 3 familles, bibliothèques non compressées, sans R8 | 83,2 Mo | — |
| R8 seul (code compacté ; sans renommage : 70,3 Mo, avec : 70,2 Mo) | 70,3 Mo | −16 % |
| Bibliothèques compressées seules | 47,2 Mo | −43 % |
| **R8 et bibliothèques compressées, un seul APK pour tous** | **34,3 Mo** | **−59 %** |
| Par famille, R8, compressées : arm64-v8a / armeabi-v7a / x86_64 | 17,4 / 15,3 / 17,4 Mo | −79 % |
| Téléphones seulement (arm64 + v7a), R8, compressées | 24,8 Mo | −70 % |
| Par famille, R8, non compressées : arm64-v8a | 30,8 Mo | −63 % |
| Idée d'origine : arm64 seul / v7a + x86_64, R8, non compressées | 30,8 / 47,4 Mo | |

R8 ramène le code de 16,4 Mo (4 fichiers `.dex`) à 4,1 Mo (1 fichier) et les ressources de 2,4 à 1,9 Mo. Compressées, les
bibliothèques d'une famille passent de 22,9 à 9,5 Mo (arm64), de 14,8 à 7,4 Mo (v7a), de 24,6 à 9,5 Mo (x86_64).

**Place sur le téléphone.** Compressées, les bibliothèques sont décompressées à l'installation (`extractNativeLibs`) :
APK de 34,3 Mo + bibliothèques arm64 de 22,9 Mo = **57,2 Mo**, contre 83,2 Mo aujourd'hui (l'APK lu sur place). Le
téléphone gagne donc aussi de la place, et l'installation prend une fraction de seconde de plus.

**Pages de 16 Ko** (Android 15 et plus sur certains téléphones) : toutes les bibliothèques 64 bits ont des segments
alignés sur 16 Ko (lu dans les en-têtes ELF le 2026-12-08) ; décompressées, elles se chargent comme aujourd'hui.

### 4.2 Les options (question 7, aperçu `19`)

| | A (conseillée) : un APK pour tous, R8 et bibliothèques compressées | B : A + un APK par famille pour la mise à jour | C : l'idée d'origine, un APK arm64 et un pour les anciens et les émulateurs |
|---|---|---|---|
| Téléchargé par une mise à jour | 34,3 Mo | 17,4 Mo (arm64) | 30,8 Mo (arm64) |
| Lien fixe de « Partager l'app » (`ToolMap.apk`, ADR-137) | inchangé, 34,3 Mo, tous les téléphones | inchangé : `ToolMap.apk` reste l'APK pour tous | doit choisir : arm64 (un téléphone 32 bits ne l'installe pas) ou un 3ᵉ fichier |
| Mise à jour intégrée | inchangée (`ToolMap-release-<v>.apk`) | choisit `ToolMap-release-<v>-<famille>.apk` selon `Build.SUPPORTED_ABIS`, sinon l'APK pour tous | à réécrire ; les versions installées ne lisent que `ToolMap-release-<v>.apk` (`APK_NAME`, `matchEntire`) : il faut garder ce nom pour elles |
| Passerelle 0.4.231 (ADR-122) et versions déjà installées | inchangées | inchangées (elles prennent l'APK pour tous) | à prévoir comme en B |
| Contrôle sur émulateur (x86_64) de ce qui est publié | l'APK publié lui-même | l'APK pour tous et celui de x86_64 ; celui d'arm64 n'est lancé par aucun émulateur de la CI (même code, autres bibliothèques) | l'APK arm64, le plus téléchargé, n'est jamais lancé |
| Archive du Drive (`drive-mirror.ps1`) | inchangée | à restreindre à l'APK pour tous (le motif `ToolMap-*-*.apk` prendrait aussi les autres) | idem |
| `tools/emulator/smoke.sh` | inchangé | à faire choisir l'APK (il prend le premier `*.apk` du dossier) | idem |
| Fichiers par release | 2 (comme aujourd'hui) | 5 | 3 |

A donne déjà « deux fois plus léger » (−59 %) sans rien changer d'autre ; B gagne encore 17 Mo par mise à jour au prix de
trois fichiers de plus par release et d'un APK jamais lancé avant publication ; C n'a pas d'avantage sur B. Garder x86_64
dans l'APK pour tous coûte 9,5 Mo, mais c'est ce qui permet à l'émulateur de la CI de lancer l'APK publié lui-même
(ADR-117).

### 4.3 R8

- **Activé pour `release`** (`isMinifyEnabled` et `isShrinkResources` à vrai, `-Ptoolmap.minify` retiré), **sans
  renommage** : `-dontobfuscate` dans `app/proguard-rules.pro`. Coût mesuré : 65 Ko (70 296 678 contre 70 230 876
  octets). Gain : les tickets des bogues (`Problems`, ADR-116) et les plantages gardent les vrais noms de classes et de
  méthodes sans le fichier de correspondance ; seuls des numéros de ligne peuvent être décalés là où R8 a fusionné du
  code. Ce fichier (`mapping.txt`, 114 Mo à chaque build sans renommage, 107 Mo avec) n'est pas gardé. Le code est
  public : renommer ne cache rien.
- **Règles** : WebRTC (`-keep class org.webrtc.** { *; }`) et MapLibre fournissent les leurs ; kotlinx.serialization
  aussi ; le JNI du moteur (`:engine`) est couvert par la règle `native` de `proguard-android-optimize.txt` et par
  l'absence de renommage. Aucune réflexion trouvée dans le code de ToolMap (`Class.forName`, `getDeclaredMethod`).
- **Ce qui a déjà tourné avec R8** : le type de build `benchmark` (ADR-057) sur l'émulateur, pour les mesures de P15.
  Ce que le contrôle sur émulateur de la CI verra à chaque push : lancement, carte, moteur natif aux commandes et mesuré
  (`smoke.sh`). Ce qu'il ne voit pas, à essayer sur le téléphone avant de publier (lignes à ajouter à `docs/RECETTE.md`
  quand ce sera codé) : scan d'un QR code (CameraX), partage de position en direct (WebRTC) et par le serveur, itinéraire
  (BRouter), impression PDF, sauvegarde et restauration, import et export GPX, et la mise à jour elle-même.
- `release.md` § 4 (« Pourquoi R8 est désactivé ») sera réécrit à ce moment-là.

### 4.4 Ce qui change dans le build (option A)

Dans `app/build.gradle.kts` : R8 comme ci-dessus, et
`packaging { jniLibs { useLegacyPackaging = true } }` (bibliothèques compressées, `extractNativeLibs="true"` dans le
manifeste fusionné). Pour tous les types de build : l'APK de debug (artefact `toolmap-debug-apk`, dossier Drive « APK
debug ») passe aussi d'environ 83 à 47 Mo (bibliothèques compressées, sans R8). Rien dans `ci.yml`, `smoke.sh`,
`drive-mirror.ps1` ni `GitHubReleases`.

Dans la mise à jour : la place vérifiée avant le téléchargement (`lacksRoomFor`, `UpdateController.kt:347`) ne compte
aujourd'hui que la taille de l'APK. Android décompresse ensuite les bibliothèques de la famille du téléphone (≈ 23 Mo
pour arm64) : la place demandée devient **deux fois la taille de l'APK** (69 Mo pour 34 Mo, moins que les 83 Mo
demandés aujourd'hui), pour que « Pas assez de place » paraisse avant le téléchargement plutôt qu'un refus d'Android
après.

## 5. Ce que seul un vrai téléphone dira

- L'installation sans confirmation sur Android 12 et plus, et l'endroit où Play Protect s'en mêle (téléphone avec
  Google Play).
- Le détour par « Autoriser depuis cette source » : retour à ToolMap, ou ToolMap arrêté par Android (§ 3.1).
- La reprise sur un vrai réseau faible (4G qui coupe, passage Wi-Fi ↔ 4G), écran éteint, et la reprise automatique
  (question 2 A).
- La notification « ToolMap est à jour » après l'installation, sur le téléphone de l'utilisateur (marque, version
  d'Android).
- L'APK réduit par R8 sur les fonctions que l'émulateur ne fait pas (§ 4.3).

L'émulateur de la CI (Android 14, API 34) peut montrer, une fois codés : la fenêtre d'autorisation, la reprise
(réseau coupé par `adb`), l'installation sans confirmation d'une version d'essai, la notification et le bandeau.

## 6. Textes proposés

| Où | Texte |
|---|---|
| Fenêtre d'autorisation | « Autoriser les mises à jour » ; « Android doit autoriser ToolMap à installer ses mises à jour. C'est à faire une seule fois : dans la page qui s'ouvre, activez « Autoriser depuis cette source », puis revenez avec la flèche Retour. » ; « Plus tard » ; « Ouvrir les réglages » |
| Retour sans démarrage (question 1 B) | « Autorisation donnée » ; « Télécharger la 0.4.293 (34 Mo) ? » ; « Plus tard » ; « Télécharger » |
| Coupure (question 2 A) | « Connexion perdue à 21 Mo sur 34 Mo. La suite (13 Mo) se télécharge dès que le réseau revient. » ; « Annuler la mise à jour » ; « Fermer » |
| Coupure (question 2 B) | « Connexion perdue à 21 Mo sur 34 Mo. Touchez « Reprendre » quand le réseau est revenu : le téléchargement continue là où il s'est arrêté. » ; « Annuler » ; « Reprendre » |
| Notification d'attente | « Mise à jour en attente du réseau » ; « 21 / 34 Mo » ; « Annuler » |
| Installation | « Installation… » ; « ToolMap se ferme quelques secondes, puis vous pourrez le rouvrir depuis la notification. » |
| Installation retenue (question 3 A) | « Installer maintenant ? » ; « Un enregistrement est en cours. L'installation ferme ToolMap quelques secondes : l'enregistrement s'arrête, et vous pourrez le reprendre en rouvrant ToolMap. » ; « Après l'enregistrement » ; « Installer maintenant » (variantes : « Le partage de votre position est en cours… », « Un guidage est en cours… ») |
| Notification d'après | « ToolMap est à jour » ; « Version 0.4.293. Touchez pour ouvrir. » ; « Ouvrir » ; canal « ToolMap mis à jour » |
| Bandeau de réouverture | « ToolMap 0.4.293 installée » ; « Voir ce qui a changé » ; « Nouveautés » |
| Fenêtre « Mises à jour » | « Ce qui change » ; « et d'autres changements » ; « Corrections internes : rien ne change à l'écran. » |
| Menu | « Nouveautés » ; « Ce qui a changé récemment » |

## 7. Décisions d'architecture proposées

Texte complet dans `docs/previews/p41-mise-a-jour/rapport.md` § 8 (le Master les numérote) :

1. La mise à jour reprend un téléchargement coupé dans la même session de l'installateur (plages HTTP, empreinte
   SHA-256 de l'API), et demande l'autorisation d'installer avant de télécharger.
2. Installation sans confirmation sur Android 12 et plus (`USER_ACTION_NOT_REQUIRED`), retenue pendant un enregistrement,
   un partage ou un guidage (selon la question 3), et notification posée par la nouvelle version.
3. Les « Nouveautés » viennent d'un fichier écrit pour l'utilisateur (`app/src/main/assets/nouveautes.md`), copié dans la
   note de chaque release ; le journal sort de l'APK et de l'empreinte de version (remplace ce point d'ADR-059 et P16.3).
4. L'APK de release est réduit par R8 sans renommage et ses bibliothèques natives sont compressées : un seul APK pour
   tous, environ 34 Mo (remplace « R8 désactivé » d'ADR-027 et de `release.md` § 4) ; selon la question 7, des APK par
   famille en plus pour la mise à jour.
