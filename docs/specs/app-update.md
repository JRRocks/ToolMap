# Mise à jour intégrée sans accrocs et APK plus léger (P41.18, P41.19)

> Conception du 2026-12-08, session cloud `p41-mise-a-jour` (propositions A1 et A2 du 2026-12-07,
> `docs/plan-propositions-2026-12.md` § 3.9). **Rien n'est codé.** Aperçus : `docs/previews/p41-mise-a-jour/`
> (`index.html` et `img/`) ; questions à l'utilisateur et ses réponses : `docs/previews/p41-mise-a-jour/questions.md` ;
> mesures, sources et découpage en tâches : `docs/previews/p41-mise-a-jour/rapport.md`.
>
> **Choix de l'utilisateur : A aux questions 1 à 7 (2026-12-08) ; 8 B, 9 A et 10 A (2026-12-09).** C'est la
> conception retenue ci-dessous ; les variantes écartées y sont dites en une ligne. Ses deux remarques du 2026-12-08
> sont reprises : des textes plus courts et plus simples, avec des émojis (question 5 ; textes : § 6 ; règles d'écriture
> des « Nouveautés » : § 3.5), et vérifier qu'une version va sur le téléphone avant de l'installer, certains
> utilisateurs ayant de vieux téléphones (question 7 ; § 3.8 et § 3.9). Celles du 2026-12-09 aussi : « Le format est
> bon, les icons seront à me faire validé avant release » (question 8 : les textes du § 6 sont retenus, et les émojis
> lui seront montrés avant la release) ; « Et envoie un ticket sur github avec le modèle et sa version qui échoue afin
> que nous ayons un suivi des échecs » (question 9 : § 3.10). Deux questions nouvelles, la 11 et la 11 bis, sont posées
> le 2026-12-09 : la fenêtre d'un conflit de nom avec une autre application du téléphone, et celle des autres conflits
> (§ 3.8 et § 3.10). **Conception prête, en attente des choix.**
>
> Complète, sans les remplacer tant que les ADR ne sont pas écrits : `docs/specs/release.md` (§ 1 publication, § 4 R8,
> § 7 mise à jour), ADR-007 (minSdk 26), ADR-059 (numéro de version), ADR-094 et ADR-104 (mise à jour depuis GitHub),
> ADR-099 (deux releases gardées), ADR-121 (APK de release), ADR-122 (passerelle 0.4.231), ADR-124 (conception privée),
> ADR-137 (lien fixe de « Partager l'app »).

## 1. Ce qui se passe aujourd'hui (0.4.292)

### 1.1 Le parcours

| Étape | Ce que voit l'utilisateur | Où dans le code |
|---|---|---|
| Recherche | Au lancement (sauf mode hors ligne ou réglage coupé), un bandeau sur la carte 15 s : « ToolMap 0.4.292 disponible · Vous avez la 0.4.291 · 83 Mo · Mettre à jour ✕ », un point rouge sur « Menu », la ligne « Mises à jour » sous « Plus » | `MainActivity.kt:241` → `UpdateController.checkAtLaunch` (`UpdateController.kt:103`) ; requête `GitHubReleases.API_URL` (`releases?per_page=10`, `AppUpdate.kt:54`), plus haute version d'un fichier `ToolMap-(release\|debug)-<version>.apk` des étiquettes `android-` et `debug-` (`AppUpdate.kt:63-86`, ADR-104, ADR-121) |
| Téléchargement | « Mettre à jour » : fenêtre « Téléchargement de la 0.4.292 », barre, « 34 / 83 Mo », « Annuler » ; fermée, le téléchargement continue, avec sa notification | `startDownload` (`UpdateController.kt:143`) : place vérifiée (`getAllocatableBytes`), session de l'installateur d'Android (`MODE_FULL_INSTALL`) créée, APK écrit **directement dans la session** (`openWrite(nom, 0, taille)`, `UpdateController.kt:287`) : aucune seconde copie |
| Coupure | « Téléchargement interrompu. Vérifiez la connexion, puis réessayez. » · « Fermer » · « Réessayer » | toute `IOException` abandonne la session (`UpdateController.kt:173-183`) : les octets reçus sont perdus, « Réessayer » repart de zéro |
| Autorisation | Après le téléchargement, la première fois : écran d'Android « Autorisation requise » → « Paramètres » → « Autoriser depuis cette source » → retour | aucune vérification avant : `commit` (`UpdateController.kt:299`) → `STATUS_PENDING_USER_ACTION` → l'écran lance la confirmation d'Android (`MapScreen.kt:1357-1363`) |
| Confirmation | À chaque mise à jour : « Voulez-vous mettre à jour cette appli ? » · « Annuler » · « Mettre à jour » ; parfois Play Protect propose d'analyser l'application | `sessionParams()` (`UpdateController.kt:269`) ne règle pas `setRequireUserAction` : pour une application qui a `REQUEST_INSTALL_PACKAGES`, Android demande alors toujours |
| Après | Android arrête ToolMap et le remplace : ToolMap ne se rouvre pas, rien ne dit que c'est fait | l'ancien processus est arrêté avant `STATUS_SUCCESS` ; `ShareBootReceiver` reçoit déjà `MY_PACKAGE_REPLACED` (pour l'écoute du groupe) |
| Nouveautés | « Plus ▸ Nouveautés » : les titres et objectifs des 5 dernières entrées du journal de bord | `WhatsNewTask` (`app/build.gradle.kts:306`) copie le journal dans `assets/whats-new.txt` ; fenêtre dans `MapScreen.kt:1394-1407` |

Captures de l'émulateur de ce parcours (2026-10-29, ToolMap 0.4.130 à 0.4.133, système en anglais) :
`docs/previews/p31-mise-a-jour-emulateur.html`. Les textes n'ont pas changé depuis ; l'habillage suit le thème actuel (« Crête », P29), que reprennent les aperçus de l'état actuel (`docs/previews/p41-mise-a-jour/`, aperçus `01` à `03`, `14`, `17`, `38` et `39`, reconstitués d'après `UpdateViews.kt`, `UpdateNotifications.kt` et
`MapScreen.kt`).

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
5. **Un téléphone trop ancien recevrait un conseil faux.** ToolMap propose toute version plus haute sans regarder si
   elle va sur le téléphone. Une version qui demanderait un Android plus récent (`minSdk`) ou une autre famille de
   processeur serait téléchargée, puis refusée par Android (`STATUS_FAILURE_INCOMPATIBLE`). ToolMap traite ce refus
   comme celui d'une autre clé de signature (`STATUS_FAILURE_CONFLICT`, même branche : `UpdateController.kt:219`) et
   conseille de désinstaller ToolMap pour installer la nouvelle version (`update_refused_steps`, aperçu `39`) : suivi,
   ce conseil laisserait l'utilisateur sans ToolMap, puisque la nouvelle version ne s'installe pas. Personne ne l'a
   encore vu : le minimum n'a pas bougé (Android 8, API 26, ADR-007) et l'APK porte toujours les trois familles.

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
| Ce qui est proposé | `/releases/latest`, `versionCode` strictement supérieur | 10 dernières releases, nom de version, `android-` et `debug-` (passerelle, ADR-122) | la plus haute version **qui va sur le téléphone** (§ 3.8) |
| Téléchargement | fichier `.part` du stockage privé, renommé à la fin, puis `ACTION_VIEW` par un `FileProvider` | droit dans la session de l'installateur (une seule copie), place vérifiée avant | inchangé, plus la reprise (§ 3.2) |
| Autorisation d'installer | `peutInstaller()` / `ecranSourcesInconnues()` **avant** le téléchargement, sans attendre le retour des réglages | après le téléchargement, par Android | **reprise de la Library**, en attendant le retour (§ 3.1) |
| Reprise d'une coupure | non | non | oui, seule dès que le réseau revient (§ 3.2) |
| Confirmation | toujours (`ACTION_VIEW`) | toujours | plus sur Android 12 et plus quand c'est possible, sauf pendant un enregistrement, un partage ou un guidage (§ 3.3) |
| Après l'installation | rien | rien | notification « ✅ ToolMap est à jour · Ouvrir », puis un bandeau à la réouverture (§ 3.4) |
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
  (aperçu `34` ; première version : `04`) : « 🔓 **Autoriser les mises à jour** / Android demande votre accord, une seule
  fois : activez « Autoriser depuis cette source », puis revenez avec Retour. » · « Plus tard » · « Ouvrir les
  réglages ».
- « Ouvrir les réglages » note la version voulue (`pending_permission = 0.4.293` dans les préférences `updates`) et
  ouvre la page d'Android de ToolMap (`ACTION_MANAGE_UNKNOWN_APP_SOURCES`, `package:fr.toolmap`).
- **Au retour, le téléchargement démarre seul** (fenêtre de progression, aperçu `06`) si l'autorisation est donnée et
  que la même version est toujours proposée : question 1, choix A, retenu le 2026-12-08. Écarté (B) : une fenêtre
  « Autorisation donnée » qui attend un toucher (aperçu `05`).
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
7. **Quand reprendre : dès que le réseau revient, seul** (question 2, choix A, retenu le 2026-12-08). Le téléchargement
   passe dans un `Worker` de WorkManager (déjà dans la pile) unique, avec la contrainte « réseau » ; en avant-plan
   (`dataSync`, déjà déclaré) quand il démarre ToolMap à l'écran, sinon en tâche ordinaire : une tâche arrêtée par
   Android au bout de ses 10 minutes reprend à la suivante, là où elle s'est arrêtée. Notification « ⏸️ En attente du
   réseau · 21 Mo / 34 Mo » avec « Annuler » (aperçu `36` ; première version : `09`). Écarté (B) : reprendre au toucher de
   « Reprendre » (aperçu `08`).
8. **Fenêtre de coupure** (aperçu `35` ; première version : `07`) : « 📶 Réseau coupé à 21 Mo sur 34. La suite se
   télécharge seule quand il revient. » · « Annuler la mise à jour » · « Fermer ». Le cas « Pas assez de place » garde
   sa fenêtre (variante A de P31), calculée sur ce qui reste à télécharger.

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

Ce que l'utilisateur voit : à la fin du téléchargement, « 📦 Installation… / ToolMap va se fermer pour s'installer.
Rouvrez-le ensuite. » (dernier état de la fenêtre de progression, aperçu `37` ; première version : `10`), puis ToolMap
disparaît et la notification du § 3.4 arrive. Le texte ne promet pas de retour : Android ne rouvre pas ToolMap (§ 1.1),
et si les notifications sont refusées (Android 13 et plus), rien d'autre ne dit de le rouvrir.

**Pendant un enregistrement, un partage de position ou un guidage** : l'installation arrête ToolMap. L'écoute du groupe
revient seule (`ShareBootReceiver`), le partage de la position attend que ToolMap revienne à l'écran, et un
enregistrement est proposé à la reprise à la réouverture (`RecordingRecoveryDialog`), avec un trou dans la trace.
**Retenu le 2026-12-08 (question 3, choix A) : sans confirmation seulement quand rien ne tourne.** Sinon ToolMap demande
(aperçu `26` ; première version : `11`) : « 📦 **La 0.4.293 est prête** / Vous enregistrez une trace : l'installation va
l'arrêter. Rouvrez ToolMap ensuite pour la reprendre. » · « Après l'enregistrement » · « Installer » (textes du partage
et du guidage : § 6). « Après l'enregistrement » garde la session prête ; à l'arrêt de l'enregistrement, la fenêtre
revient (« 📦 La 0.4.293 est prête / ToolMap va se fermer pour s'installer. Rouvrez-le ensuite. » · « Plus tard » ·
« Installer »), ou la notification « 📦 ToolMap 0.4.293 est prête » (aperçu `23` ; aujourd'hui : `38`) si ToolMap n'est
pas à l'écran. Écartés : B (toujours sans confirmation, même pendant un enregistrement) et C (la confirmation d'Android
à chaque fois).

### 3.4 Après l'installation : « ✅ ToolMap est à jour · Ouvrir »

- Avant `commit`, ToolMap note `update_started = {version, heure}`. Un nouveau récepteur `AppUpdatedReceiver`
  (`ACTION_MY_PACKAGE_REPLACED`, reçu par la **nouvelle** version) le lit : si la version installée est celle notée et
  que la note a moins de 24 h, il poste la notification puis efface la note. Une installation faite à la main (lien,
  `adb`) n'a pas de note : pas de notification.
- **Retenu le 2026-12-08 (question 4, choix A) : une notification, puis un bandeau.** La notification (aperçu `24` ;
  première version : `12`) : « ✅ **ToolMap est à jour** · Version 0.4.293 · touchez pour ouvrir » avec le bouton
  « Ouvrir » ; le toucher ouvre la carte. Petite icône : celle de la notification de fond de ToolMap
  (`R.drawable.ic_stat_toolmap`, deux sommets, `BackgroundNotification.kt:102`). Nouveau canal « ToolMap mis à jour »,
  importance haute **sans son** : elle passe quelques secondes en haut de l'écran, puis reste dans le volet. À la
  réouverture, un bandeau sur la carte, 15 s, comme celui de l'offre : « 🎉 ToolMap 0.4.293 installée · Voir ce qui a
  changé · Nouveautés » (aperçu `25` ; première version : `13`). Écartés : B (la notification seule, sans bandeau) et C
  (les « Nouveautés » ouvertes seules à la réouverture).
- Le bandeau se règle sur la version vue au dernier lancement (`last_seen_version`) : il paraît aussi après une
  installation faite à la main.
- Notifications refusées (Android 13 et plus) : pas de notification ; le bandeau suffit.

### 3.5 Des « Nouveautés » écrites pour l'utilisateur

**Le fichier.** `app/src/main/assets/nouveautes.md`, écrit à la main, la date la plus récente en haut :

```markdown
# Nouveautés de ToolMap
<!-- Une ligne courte par changement que l'utilisateur voit ou peut faire : un émoji, puis des mots simples.
     Quatre lignes au plus par date. Rien pour un changement invisible. Règles : docs/specs/app-update.md § 3.5. -->

## 2026-12-15
- ⏯️ Une mise à jour coupée reprend où elle s'était arrêtée
- 📲 Android 12 et plus ne demande plus de confirmer chaque mise à jour
- 🛡️ Une mise à jour que votre téléphone refuse n'est plus proposée
- 📦 34 Mo à télécharger au lieu de 83

## 2026-11-25
- 👥 Nouveau mode Opération : allez le tester en groupe
```

**Comment écrire une ligne.** Demande de l'utilisateur (2026-12-08, réponse 5) : « Réduit les texts, trop IA slop,
utilise plus d'émoji et dit des choses simple, exemple ''Un nouveau mode opération, aller le tester en groupe" ». Donc :

- **un émoji en tête, qui montre ce qui change** : la chose ou le geste (⏯️ une reprise, 📲 l'installation sur le
  téléphone, 🛡️ une protection, 📤 un envoi, ↩️ le bouton Retour, 🎨 une icône) ;
- **toujours le même émoji pour un sujet qui revient**, pour qu'on le reconnaisse d'une version à l'autre. C'est une
  règle, et sa liste est fermée : 👥 partage de position et groupes, 🗺️ cartes et calques, 📍 points, 🚶 traces,
  🖨️ impression, 📦 taille de l'application, 🔧 petites corrections. Une ligne sur l'un de ces sujets prend son émoji,
  même si un autre montrerait mieux le détail (« Rando été » passe aux photos aériennes au zoom 19 : 🗺️, pas 🔍) ;
  un sujet hors de la liste (la mise à jour elle-même, « Partager l'app ») prend l'émoji de ce qui change. Allonger la
  liste se décide ici ;
- **puis ce que l'utilisateur gagne ou peut faire, avec ses mots, et où le trouver quand ce n'est pas sous ses yeux** :
  « allez le tester en groupe », « à activer dans « Qualité et marges » » ; ni le comment, ni la cause technique, ni le
  nom d'une tâche. Une ligne ne promet pas plus que ce qui arrive : une option désactivée au départ se dit « à
  activer », et ce que l'utilisateur fait encore (toucher « Mettre à jour ») ne se dit pas « tout seul » ;
- **une phrase de 70 caractères au plus** après l'émoji, au vouvoiement, sans ponctuation finale (ni point, ni point
  d'exclamation, ni point d'interrogation) ; pas de formule creuse (« désormais », « vous permet de », « afin de »,
  « amélioré », « optimisé ») ;
- **un émoji qu'Android 8 affiche** (Emoji 5.0, 2017, au plus ; à confirmer sur un téléphone en Android 8, § 5) : la
  page, les notifications et la note de la release se lisent aussi sur les plus vieux téléphones de ToolMap ; 🧭
  (Emoji 11) ou 🪶 (Emoji 13), par exemple, n'y sont pas. Ceux de cette spec et des aperçus sont tous d'Emoji 1.0
  (2015) ou plus anciens : vérifié un par un le 2026-12-08 dans la liste d'Unicode (`emoji-test.txt` 15.1, miroir
  https://github.com/unicode-org/unicodetools, `unicodetools/data/emoji/15.1/`).

**Vérification** : un test JVM (`WhatsNewFileTest`, dans `./gradlew check`) lit le fichier : dates en `## AAAA-MM-JJ`,
de la plus récente à la plus ancienne ; quatre lignes au plus par date ; chaque ligne `- <émoji> <texte>`, l'émoji pris
dans la liste des émojis permis que tient le test (version vérifiée dans `emoji-test.txt` ; en ajouter un demande la
même vérification), le texte de 70 caractères au plus, sans `.`, `!` ni `?` à la fin, sans `[P`, « session », « ADR »
ni nom de fichier. Le choix de l'émoji d'un sujet qui revient ne se teste pas : le Master le relit avec la ligne.

- **Pas de numéro de version dans le fichier** : le numéro change à chaque build (ADR-059) et ne peut pas être écrit à
  l'avance ; les dates suffisent à l'utilisateur, et la comparaison se fait sur le texte (ci-dessous).
- **Qui l'écrit** : la session qui fait un changement visible écrit sa ligne dans le même commit, avant le dernier build
  (le fichier entre dans l'APK). Le Master relit les lignes au moment de publier sur `main`. Les entrées du journal
  gardent leur forme : elles ne sont plus copiées dans l'APK.
- **Empreinte de version** : le fichier est dans `app/src/main`, donc dans l'empreinte comme tout le reste ;
  `WhatsNewTask` et la lecture du journal par `appSourceFingerprint` disparaissent. **Une retouche du journal ne change
  plus le numéro de version** (ADR à écrire, qui remplace ce point d'ADR-059 et le fonctionnement de P16.3).
- **Dans l'application** (« Plus ▸ Nouveautés ») : **une page entière**, comme « Partager l'app » (question 5, choix A,
  retenu le 2026-12-08 ; aperçu `20` ; la page avant et après la remarque de l'utilisateur, côte à côte : `33` ;
  aujourd'hui : `14`). En tête « 📱 Vous avez la 0.4.293 », puis les 5 dernières dates, une date en clair par groupe
  (« 15 décembre 2026 ») et une ligne par changement, l'émoji en tête. Une ligne qui commence par un émoji et passe à la
  ligne s'aligne sous le texte, pas sous l'émoji (retrait suspendu) ; la règle vaut aussi dans les fenêtres de ToolMap
  (« Mises à jour », coupure, téléphone trop ancien : aperçus `22`, `28`, `35`), pas dans les bandeaux ni les
  notifications, où chaque texte tient sur une ligne. La page défile. Sous « Nouveautés » dans le menu : « Ce qui a
  changé récemment » au lieu de « Les 5 dernières mises à jour ». Écarté (B) : la fenêtre d'aujourd'hui, aussi haute que
  l'écran (aperçu `16`).
- **Dans la release** : l'étape « Publish the Android release » de `ci.yml` écrit en tête de la note de la release
  `android-<version>` les 10 dernières dates du fichier, entre `<!-- nouveautes -->` et `<!-- /nouveautes -->`, puis le
  paragraphe technique d'aujourd'hui (commit, signature, contrôle sur émulateur). La page de la release sur GitHub
  devient lisible pour une personne qui arrive par le lien.
- **« Ce qui change » dans l'offre** (question 6, choix A, retenu le 2026-12-08) : la réponse de l'API, déjà lue pour
  trouver l'APK, porte la note de chaque release (champ `body`) : pas de requête de plus. ToolMap y prend les lignes qui
  ne sont pas dans son propre `nouveautes.md` (six au plus, puis « … et d'autres nouveautés »), et les montre dans la
  fenêtre « Mises à jour », sous la taille (aperçu `22` ; première version : `18` ; aujourd'hui : `17`). Aucune ligne
  nouvelle : « 🔧 Petites corrections : rien ne change à l'écran ».
- **Départ** : le premier fichier reprend en quelques lignes les changements visibles des dernières versions publiques
  (« Partager l'app » à la place de « Quitter », le mode « Opération ») ; l'aperçu `20` en montre un exemple.

### 3.6 États et écrans

Textes complets : § 6.

| État (`UpdateUi`) | Fenêtre | Notification |
|---|---|---|
| offre | bandeau « 🎁 ToolMap 0.4.293 est là » ; « Mises à jour » avec « Ce qui change » | — |
| offre, pas d'autorisation | « 🔓 Autoriser les mises à jour » (§ 3.1) | — |
| téléchargement | « Téléchargement de la 0.4.293 » · barre · « 21 Mo / 34 Mo » · « Annuler » (inchangé) | progression (inchangée) |
| coupé (session gardée) | « 📶 Réseau coupé à 21 Mo sur 34… » (§ 3.2) | « ⏸️ En attente du réseau » |
| prêt, installation retenue | « 📦 La 0.4.293 est prête » (§ 3.3) | « 📦 ToolMap 0.4.293 est prête » |
| installation | « 📦 Installation… » | — |
| confirmation d'Android nécessaire (Android 8 à 11, ou une règle du § 3.3 non tenue) | écrans d'Android (comme aujourd'hui) | « 📦 ToolMap 0.4.293 est prête · Touchez pour l'installer » (aujourd'hui : aperçu `38`) |
| installée | — (bandeau « 🎉 » à la réouverture, § 3.4) | « ✅ ToolMap est à jour · Ouvrir » |
| la version ne va pas sur ce téléphone (vu avant, § 3.8) | pas d'offre ; ligne « 📵 » dans « Mises à jour », avec « Rechercher » ; un bandeau une fois (réponse 9) ; un rapport, une fois (§ 3.10) | — |
| refusée par Android : pas pour ce téléphone (`STATUS_FAILURE_INCOMPATIBLE`) | « 📵 Pas pour ce téléphone » (§ 3.8 ; aujourd'hui « Installation refusée », aperçu `39`) ; un rapport (§ 3.10) | — |
| refusée : autre clé (`STATUS_FAILURE_CONFLICT` avec `INSTALL_FAILED_UPDATE_INCOMPATIBLE` en tête du message) | « Installation refusée » (inchangé) ; un rapport (§ 3.10) | — |
| refusée : conflit de nom, un nom nouveau de la version qu'une autre application tient déjà (`STATUS_FAILURE_CONFLICT` avec `INSTALL_FAILED_CONFLICTING_PROVIDER` ou `INSTALL_FAILED_DUPLICATE_PERMISSION`) | question 11 : A « 📵 Pas pour ce téléphone » (aperçu `29`, version retenue) ou B « Téléchargement interrompu » (`02`, l'offre reste) ; aujourd'hui « Installation refusée » (`39`) ; un rapport (§ 3.10) | — |
| refusée : autre conflit (`STATUS_FAILURE_CONFLICT` avec un autre code ; ne devrait pas arriver à ToolMap) | question 11 bis : A « 📵 Pas pour ce téléphone » (`29`, version retenue), B « Téléchargement interrompu » (`02`, l'offre reste) ou C « Installation refusée » (`39`, comme aujourd'hui) ; un rapport (§ 3.10) | — |
| pas de place | « Pas assez de place » (inchangé, calculé sur le reste et sur deux fois l'APK, § 4.4) | — |

### 3.7 Cas limites

| Cas | Comportement proposé |
|---|---|
| Une version plus récente paraît pendant une reprise | la session en cours est abandonnée, l'offre passe à la nouvelle version (on ne finit pas une version déjà dépassée) |
| L'utilisateur touche « Annuler » dans la confirmation d'Android | Android détruit la session : le prochain essai retélécharge (comme aujourd'hui) ; c'est un refus explicite |
| ToolMap reçoit `STATUS_PENDING_USER_ACTION` malgré § 3.3 (règle d'Android non tenue) | confirmation d'Android, comme aujourd'hui ; l'événement le note (`update.install`) |
| Autorisation retirée plus tard dans les réglages | § 3.1 rejoue à la mise à jour suivante |
| Mode hors ligne de ToolMap | pas de recherche au lancement (inchangé) ; une reprise en attente attend aussi |
| Réseau mobile cher (étranger) | la reprise automatique (§ 3.2) ne télécharge que ce qui manque ; « Annuler » est dans la notification |
| Une session d'une version de ToolMap plus ancienne traîne (avant cette fonction) | ignorée ; Android la retire au bout de 3 jours |
| Débogage | chaque étape a son événement (`update.permission`, `update.resume` avec l'offset, `update.silent`, `update.done`, et `update.unfit` quand une version est écartée, § 3.10) ; un fichier différent de l'empreinte passe par `Problems.expected("update.digest", …)` (§ 3.2), qui l'écrit au journal (`problem.expected`) ; aucun échec silencieux (`Problems`, ADR-116) ; chaque échec sur un téléphone (version écartée, refus d'Android) est suivi dans GitHub : un ticket par cause, une ligne par téléphone et par version (§ 3.10) |
| Le téléphone passe à un Android plus récent (mise à jour du système) | la vérification du § 3.8 se refait à chaque recherche : une version écartée est proposée dès qu'elle va |
| La plus récente ne va pas, une autre, plus haute que l'installée, va | c'est celle-là qui est proposée ; la ligne « 📵 » de « Mises à jour » dit pourquoi pas la plus récente |
| Release sans la ligne `toolmap:` (note réécrite à la main ; une release d'avant cette fonction n'est jamais plus haute que l'installée) | pas proposée : la plus haute version vérifiée qui va l'est, s'il y en a une ; rien de plus pour l'utilisateur, un ticket GitHub pour qui débogue (`update.requirements`) (§ 3.8) |
| Android refuse quand même une version vérifiée (ligne fausse, règle d'un Android plus récent) | « 📵 Pas pour ce téléphone » ; la version est retenue et n'est plus proposée (§ 3.8) ; un rapport part, avec le code d'Android (§ 3.10) |

### 3.8 Vérifier que la version va sur le téléphone, avant de la proposer

Demande de l'utilisateur (2026-12-08, réponse 7) : « Certain utilisateur ont de vieux téléphone, fait vérifier les
versions avant toute installation ». Aujourd'hui rien ne le fait (§ 1.2, point 5).

**Ce qu'Android vérifie quand il installe un APK, et ce que ToolMap vérifie, à quel moment.** Lu dans le code d'Android 14
(branche `android14-release` de https://github.com/aosp-mirror/platform_frameworks_base :
`FrameworkParsingPackageUtils.computeMinSdkVersion`, `PackageInstallerSession.extractNativeLibraries`,
`InstallPackageHelper`, `ComponentResolver.assertProvidersNotDefined`, `ParsingPackageUtils.parseUsesFeature` et
`PackageManager.installStatusToPublicStatus`) :

| Ce qui est vérifié | Refus d'Android | ToolMap 0.4.293 | Ce que fait ToolMap, et quand |
|---|---|---|---|
| **Version d'Android** : le `minSdk` de l'APK ne dépasse pas la version du téléphone | `INSTALL_FAILED_OLDER_SDK` → `STATUS_FAILURE_INCOMPATIBLE` | `minSdk` 26 : Android 8.0 et plus | **avant de proposer** : `Build.VERSION.SDK_INT` au moins égal au `minSdk` de la release |
| **Famille de processeur** : l'APK a les bibliothèques natives d'une famille du téléphone | `INSTALL_FAILED_NO_MATCHING_ABIS` (bibliothèques extraites à l'installation, § 4.4) → `STATUS_FAILURE_INCOMPATIBLE` | arm64-v8a, armeabi-v7a (téléphones 64 et 32 bits), x86_64 (émulateurs) | **avant de proposer** : une famille de la release est dans `Build.SUPPORTED_ABIS` |
| **Clé de signature** : la même que la version installée | `INSTALL_FAILED_UPDATE_INCOMPATIBLE` → `STATUS_FAILURE_CONFLICT` | clé de publication (ADR-121) | rien avant : la clé ne se voit qu'au refus d'Android, qui ouvre « Installation refusée » (inchangé) |
| **Noms déclarés** : aucune autre application du téléphone ne tient un fournisseur de contenu ou une permission que l'APK déclare ; seul un nom nouveau peut être en conflit (un nom que tient la version installée ne peut pas être pris par une application installée après elle) | `INSTALL_FAILED_CONFLICTING_PROVIDER`, `INSTALL_FAILED_DUPLICATE_PERMISSION` → `STATUS_FAILURE_CONFLICT` | `fr.toolmap.files`, `fr.toolmap.androidx-startup`, `fr.toolmap.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (aucun ne peut donc l'être) | rien avant : un nom nouveau tenu par une autre application ne se voit qu'au refus d'Android, qui ouvre la fenêtre de la question 11 (plus bas) |
| **Numéro de version** : plus haut que celui installé | `INSTALL_FAILED_VERSION_DOWNGRADE` → `STATUS_FAILURE_INVALID` | `versionCode` 400293 | **avant de proposer** (déjà fait) : seule une version plus haute est proposée (`UpdateDecision.offer`) |
| **Place libre** | `INSTALL_FAILED_INSUFFICIENT_STORAGE` → `STATUS_FAILURE_STORAGE` | — | au début du téléchargement que lance « Mettre à jour » (déjà fait : `lacksRoomFor`, `UpdateController.kt:166`), porté à deux fois la taille de l'APK (§ 4.4) |
| **Fichier entier** | APK illisible → `STATUS_FAILURE_INVALID` | — | après le téléchargement : empreinte SHA-256 de l'API de GitHub (§ 3.2, point 5) |
| SDK visé trop ancien (moins de 23, refusé depuis Android 14) | `INSTALL_FAILED_DEPRECATED_SDK_VERSION` | vise 36 | rien à faire |
| Fonctions matérielles (`uses-feature`) | aucun : Android les note sans les vérifier, seuls les magasins trient | GPS, caméra et Wi-Fi facultatifs | rien à faire ; une fonction rendue obligatoire un jour se vérifierait comme les deux premières lignes (`PackageManager.hasSystemFeature`) |

Avant de proposer une version, ToolMap vérifie donc la version d'Android et le processeur (et, comme aujourd'hui, le
numéro) ; la place se vérifie quand le téléchargement commence, l'empreinte après, et la clé et les noms déclarés ne
se voient qu'au refus d'Android.

**Où ToolMap lit les exigences d'une version.**

- La CI les tire de l'APK qu'elle vient de compiler (`aapt2 dump badging` : lignes `minSdkVersion:'26'` et
  `native-code: 'arm64-v8a' 'armeabi-v7a' 'x86_64'`, lues le 2026-12-08 sur l'APK de release de la 0.4.293) et les écrit
  dans la note de la release `android-<version>`, en une ligne cachée à côté du bloc des « Nouveautés » (§ 3.5) :
  `<!-- toolmap: minSdk=26 abis=arm64-v8a,armeabi-v7a,x86_64 -->`. GitHub n'affiche pas un commentaire HTML : la page
  de la release reste lisible. Si `aapt2` ne donne pas ces deux lignes, l'étape échoue : aucune release ne sort sans la
  ligne.
- L'application la trouve dans la réponse de l'API qu'elle lit déjà (champ `body` de chaque release, à ajouter à
  `Release` dans `AppUpdate.kt`) : pas de requête de plus.
- La décision est du code pur dans `:core` (`UpdateDecision`), couvert par des tests JVM : releases publiées, version
  installée, `SDK_INT` et familles du téléphone donnent la version à proposer, ou aucune avec la raison (Android trop
  ancien, avec le minimum demandé ; processeur). Une release sans la ligne n'est jamais retenue (plus bas).
- Les versions d'Android en clair (« Android 9 » pour l'API 28, « Android 8.1 » pour l'API 27…) viennent d'une table de
  `:core`, testée ; celle du téléphone, de `Build.VERSION.RELEASE`.

**La règle.** ToolMap propose la plus haute version publiée qui est plus haute que l'installée **et qui va sur le
téléphone**. Une version plus haute qui ne va pas n'est pas téléchargée ; la version installée continue de marcher.
Une version dont ToolMap ne peut pas savoir si elle va (release sans la ligne) n'est pas proposée non plus : rien ne se
télécharge sans avoir été vérifié (réponse 7 : « avant toute installation »).

**Ce que voit l'utilisateur d'un téléphone trop ancien** (exemple : une future 0.5.0 qui demanderait Android 9, sur un
téléphone en Android 8.1). **Réponse 9 (2026-12-09) : A**, « un bandeau, une fois — Et envoie un ticket sur github
avec le modèle et sa version qui échoue afin que nous ayons un suivi des échecs » :

- un bandeau sur la carte, **une fois** par version écartée (aperçu `27`) : « 📵 La 0.5.0 ne va pas sur ce téléphone ·
  Il faut Android 9 · vous gardez la 0.4.293 » · ✕ ; pas de point rouge sur « Menu » ;
- puis la ligne dans « Mises à jour » (aperçu `28`) : « 📵 La 0.5.0 demande Android 9. Ce téléphone a Android 8.1 : il
  garde la 0.4.293, qui marche toujours. » ;
- et un rapport, une fois par version écartée : chaque échec est suivi dans GitHub, un ticket par cause, une ligne
  par téléphone et par version (§ 3.10).

Écarté (B) : la ligne de « Mises à jour » seulement, rien sur la carte.

La fenêtre « Mises à jour » (aperçu `28` ; aujourd'hui : `17`, la version proposée quand même) n'a pas de bouton
« Mettre à jour » : son bouton principal est « Rechercher », comme aujourd'hui quand aucune version n'est proposée
(`UpdateViews.kt:163-169`, `updates_check`).

Pour un processeur que la version n'a plus : « 📵 La 0.5.0 ne va pas sur le processeur de ce téléphone. Il garde la
0.4.293, qui marche toujours. »

**Release sans la ligne : pas proposée.** Sans la ligne, rien ne dit que la version va sur le téléphone ; la proposer
ferait télécharger 34 Mo à un vieux téléphone, puis refuser par Android. ToolMap l'écarte donc comme une version qui
ne va pas et propose la plus haute version vérifiée qui va, s'il y en a une ; sinon rien, comme quand aucune version
n'est plus haute (« Mises à jour » montre « Rechercher »). L'utilisateur n'en voit pas plus ; pour qui débogue, c'est un
défaut de publication : `Problems.report("update.requirements", …)`, un ticket GitHub, le même pour tous les téléphones
(rapports regroupés par empreinte, `docs/specs/problems.md`). Le cas ne se présente que si la note est réécrite à la
main : la CI écrit la ligne dans chaque release et échoue sans elle, et une release publiée avant cette fonction est
plus ancienne que toute version qui fait la vérification (seule une version plus haute que l'installée est proposée).
Écarté : lire le `minSdk` et les familles de processeur dans l'APK téléchargé, avant de le confier à Android
(`PackageManager.getPackageArchiveInfo`, dossiers `lib/` de l'APK) ; c'est faisable, mais le vieux téléphone aurait
téléchargé 34 Mo pour rien.

**Si Android refuse quand même** une version vérifiée (`STATUS_FAILURE_INCOMPATIBLE` : une ligne fausse, ou une règle
d'un Android plus récent que ToolMap ne vérifie pas ; c'est rare), ToolMap ne parle plus de clé. Les deux refus sont à
séparer : `UpdateController.kt:219-221` traite aujourd'hui ensemble `STATUS_FAILURE_CONFLICT` et
`STATUS_FAILURE_INCOMPATIBLE`, d'où « Installation refusée » et son conseil de désinstaller (aperçu `39` ; l'offre
reste, et le point rouge de « Menu » avec elle). Seuls ces deux refus ouvrent cette fenêtre : la place
(`STATUS_FAILURE_STORAGE`) mène à « Pas assez de place », les autres échecs à « Téléchargement interrompu »
(`UpdateController.kt:235-246`). Fenêtre proposée (aperçu `29`) : 📵 à la place de l'icône, au-dessus du titre centré,
comme la fenêtre d'autorisation (`34`) et comme l'icône ambre d'« Installation refusée » aujourd'hui ; « Pas pour ce
téléphone / Android a refusé la 0.5.0 : elle ne va pas sur ce téléphone. Vous gardez la 0.4.293, qui marche
toujours. » · « Fermer ». La version refusée est retenue (`update_incompatible` dans les préférences `updates`) : elle
n'est plus proposée ni retéléchargée, et le point rouge de « Menu » s'éteint (aperçu `29`) ; une version plus haute
l'est, vérifiée à son tour. Un rapport part, avec le code d'Android (§ 3.10) : ce refus dit qu'une ligne est fausse ou
qu'Android a une règle de plus, ce que le ticket permet de corriger. Dans la table d'Android 14,
`STATUS_FAILURE_INCOMPATIBLE` couvre aussi une restriction posée sur le téléphone ou sur son profil
(`INSTALL_FAILED_USER_RESTRICTED` : une règle d'entreprise ou un contrôle parental qui interdit d'installer) : même
fenêtre, et la version est retenue de même ; c'est rare, mais la fenêtre dira alors « elle ne va pas sur ce
téléphone » pour une restriction, et chaque version suivante sera retéléchargée (34 Mo) puis refusée, tant que la
restriction reste ; le ticket le distingue par son code (§ 3.10).

**`STATUS_FAILURE_CONFLICT` est à séparer aussi.** Il couvre l'autre clé de signature
(`INSTALL_FAILED_UPDATE_INCOMPATIBLE`), mais aussi un nom nouveau de la nouvelle version (un fournisseur de contenu, une
permission) qu'une autre application du téléphone tient déjà (cas rare : un nom que tient la version installée ne peut
pas être pris par une application installée après elle), et d'autres conflits que ToolMap ne devrait pas rencontrer
(§ 3.10). « Installation refusée » reste pour l'autre clé, lue en tête du message d'Android (§ 3.10). Pour un conflit de
nom, son conseil serait faux : ToolMap désinstallé, la nouvelle version serait refusée de même tant que l'autre
application est là, et le téléphone n'aurait plus ToolMap. Sa fenêtre est la question 11 : A « 📵 Pas pour ce téléphone »
(aperçu `29`, la version retenue comme plus haut ; recommandé) ou B « Téléchargement interrompu » (aperçu `02`, l'offre
reste). Les autres conflits ont leur question, la 11 bis : paquet déjà là ou en double, utilisateur partagé, ancienne
version impossible à retirer ; d'après le code d'Android 14, aucun ne peut arriver à une mise à jour de ToolMap, et s'il
arrivait, un nouvel essai retéléchargerait 34 Mo pour être refusé de même. Réponses : A « 📵 Pas pour ce téléphone »
(aperçu `29`, la version retenue ; recommandé, comme pour un conflit de nom), B « Téléchargement interrompu » (aperçu
`02`, l'offre reste) ou C « Installation refusée », comme aujourd'hui (aperçu `39`). Chaque cas fait un rapport
(§ 3.10).

**Ce que cela demande au projet.**

- **La vérification d'abord.** Elle doit être installée sur les téléphones avant qu'une version monte le minimum
  d'Android ou retire une famille de processeur : sinon les versions déjà installées retombent dans le conseil faux du
  § 1.2 (point 5). D'où la règle proposée : **le `minSdk` ne monte, et une famille ne sort de l'APK, que par un ADR**,
  qui dit quels téléphones restent sur la version d'avant (§ 7).
- **armeabi-v7a reste dans l'APK.** Les téléphones 32 bits sont souvent les plus vieux ; la retirer gagnerait 7,4 Mo
  mais les exclurait (question 7 : choix A, un APK pour tous).

### 3.9 « Partager l'app » et les téléphones anciens

- Le QR code et le lien fixe (`releases/latest/download/ToolMap.apk`, ADR-137) donnent toujours la dernière version. La
  page dit maintenant pour quels téléphones elle est, sous le lien (aperçu `30` ; avant : l'aperçu validé
  `docs/previews/partager-app/img/03-A-page.png`, dont `30` à `32` gardent les mesures, QR de 320 dp aux coins
  arrondis et lien compris, sauf le titre de la barre, à 56 dp du bord comme le dessine `ToolMapTopBar` et non à
  68 dp) : « 📱 Pour Android 8 ou plus ».
  L'exigence est celle de la dernière release, lue à la dernière recherche (§ 3.8) et gardée dans les préférences
  `updates` ; si ToolMap est lui-même la dernière version, c'est la sienne (`applicationInfo.minSdkVersion`) ; inconnue
  (aucune recherche faite, mode hors ligne, release sans la ligne du § 3.8) : pas de ligne.
- Le message envoyé avec le lien (« Envoyer le lien », `share_app_message`, aujourd'hui « ToolMap pour Android :
  <lien> ») dit la même chose : « 🗺️ ToolMap (Android 8 ou plus) : <lien> ».
- Sur un téléphone où la dernière version ne va pas (§ 3.8), la ligne devient « 📱 Ce lien donne la 0.5.0, pour
  Android 9 ou plus » (aperçu `31`). **Réponse 10 (2026-12-09) : A**, « en plus, « Envoyer ma version » » :
  - en plus, « 📲 **Envoyer ma version (0.4.293)** · Le fichier de l'app pour Android 8 ou plus,
    34 Mo, par Quick Share ou Bluetooth » (aperçu `31`), une carte qu'on touche, bordée du contour `outline` du thème
    (#6F8790 : 4,7:1 sur le fond de la page ; `outlineVariant`, #2C4049, ne donnerait que 1,6:1, sous les 3:1 demandés
    pour la limite d'un élément qu'on touche). « Android 8 » vient du `minSdk` de l'app installée
    (`applicationInfo.minSdkVersion`, 26), par la table du § 3.8 : l'ami sait avant l'envoi si le fichier ira sur son
    téléphone. ToolMap partage son propre APK, celui qui est installé (`applicationInfo.sourceDir`, un
    seul fichier : ToolMap n'a pas d'APK partiels), par le menu de partage d'Android (`ACTION_SEND`, type
    `application/vnd.android.package-archive`, nom « ToolMap-0.4.293.apk »). Un petit `ContentProvider` non exporté, en
    lecture seule, le sert sans le copier, avec une permission de lecture donnée à l'application choisie pour l'envoi.
    C'est le même fichier que celui de la release, avec la même signature : l'ami pourra ensuite se mettre à jour
    normalement. L'envoi marche sans réseau (Quick Share, Bluetooth), et il compte parce que GitHub ne garde que les
    deux dernières versions (ADR-099) : celle de ce téléphone disparaît vite du lien.
  - écarté (B) : la ligne seulement (aperçu `32`).

### 3.10 Chaque échec suivi dans GitHub : un ticket par cause, une ligne par téléphone et par version (réponse 9)

Demande de l'utilisateur (2026-12-09, réponse 9) : « Et envoie un ticket sur github avec le modèle et sa version qui
échoue afin que nous ayons un suivi des échecs ». En plus du bandeau, chaque échec d'une mise à jour sur un téléphone
devient un rapport automatique, par le chemin des bogues (`docs/specs/problems.md`, ADR-116) : file d'attente du
téléphone (`ProblemQueue`), serveur de coordination intégré à l'APK (`reports/…`), workflow `problems.yml`, ticket dans
`JRRocks/ToolMap`. Les échecs d'une même cause vont dans un seul ticket ; chaque téléphone et chaque version refusée y
ont leur ligne, dans le commentaire de chaque passage du workflow (plus bas, « Un ticket par cause ») : un outil de
suivi, que l'utilisateur suit dans GitHub (regroupement gardé par la session maître, 2026-12-09). L'utilisateur du
téléphone n'en voit rien de plus que le bandeau, la ligne de « Mises à jour » ou la fenêtre du refus (`problems.md`
§ 1 : aucun écran ni texte nouveau).

**Les échecs qui font un rapport.** Le statut que l'installateur rend à ToolMap (`EXTRA_STATUS`) regroupe plusieurs
codes d'Android ; le code d'origine est en tête du message d'état (`EXTRA_STATUS_MESSAGE`, écrit par
`PackageManager.installStatusToString`) : son nom (« `INSTALL_FAILED_…: …` », « `INSTALL_PARSE_FAILED_…: …` »), ou son
nombre pour un code que cette fonction ne nomme pas (elle rend alors `Integer.toString(status)` :
« `-126: Package fr.toolmap attempting to redeclare permission group …` »). Dix codes sont ainsi rendus en nombre, les
mêmes dans Android 14, 15 et 16 : `-26` `INSTALL_FAILED_PERMISSION_MODEL_DOWNGRADE`,
`-27` `INSTALL_FAILED_SANDBOX_VERSION_DOWNGRADE`, `-119` `INSTALL_FAILED_OTHER_STAGED_SESSION_IN_PROGRESS`,
`-120` `INSTALL_FAILED_MULTIPACKAGE_INCONSISTENCY`, `-124` `INSTALL_PARSE_FAILED_RESOURCES_ARSC_COMPRESSED`,
`-125` `INSTALL_PARSE_FAILED_SKIPPED`, `-126` `INSTALL_FAILED_DUPLICATE_PERMISSION_GROUP`,
`-127` `INSTALL_FAILED_BAD_PERMISSION_GROUP`, `-128` `INSTALL_ACTIVATION_FAILED`,
`-129` `INSTALL_FAILED_PRE_APPROVAL_NOT_AVAILABLE`. Le code lu en tête est donc un nom ou un entier négatif ; un entier
est gardé tel quel, dans le rapport et dans l'empreinte, et nommé par une table fixe de `:core` (ces dix codes) quand il
est connu. La cause se lit dans le statut et dans ce code. Statuts lus dans le code d'Android 14
(`PackageManager.installStatusToPublicStatus`, branche `android14-release`, § 3.8), les mêmes dans Android 15 et 16
(branches `android15-release` et `android16-release`, relues le 2026-12-09 ; table revérifiée par la session maître) :

| Échec | Vu | Cause |
|---|---|---|
| La version demande un Android plus récent que le téléphone (§ 3.8) | à la recherche, avant toute offre | `ANDROID_TOO_OLD` |
| Le téléphone n'a aucune des familles de processeur de la version (§ 3.8) | à la recherche, avant toute offre | `NO_MATCHING_ABI` |
| Android refuse : pas pour ce téléphone (`STATUS_FAILURE_INCOMPATIBLE` : `INSTALL_FAILED_OLDER_SDK`, `…_NO_MATCHING_ABIS`, `…_CPU_ABI_INCOMPATIBLE`, `…_MISSING_FEATURE`, `…_MISSING_SHARED_LIBRARY`, `…_DEPRECATED_SDK_VERSION`… ; aussi `INSTALL_FAILED_USER_RESTRICTED`, une restriction du téléphone ou de son profil, § 3.8 ; « 📵 Pas pour ce téléphone ») | à l'installation | `REFUSED_INCOMPATIBLE` |
| Android refuse : autre clé de signature (`STATUS_FAILURE_CONFLICT` avec `INSTALL_FAILED_UPDATE_INCOMPATIBLE` en tête du message ; « Installation refusée », le seul refus qui la montre encore, sauf si la réponse 11 bis est C) | à l'installation | `REFUSED_CONFLICT` |
| Android refuse : une autre application du téléphone tient déjà un nom nouveau de la nouvelle version (`STATUS_FAILURE_CONFLICT` avec `INSTALL_FAILED_CONFLICTING_PROVIDER`, pour un fournisseur de contenu, ou avec `INSTALL_FAILED_DUPLICATE_PERMISSION`, pour une permission ; les noms d'aujourd'hui, `fr.toolmap.files`, `fr.toolmap.androidx-startup` et `fr.toolmap.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, sont tenus par ToolMap, et aucune application installée après lui ne peut les prendre). « Installation refusée » dirait une cause fausse et ferait désinstaller ToolMap pour rien : la nouvelle version serait encore refusée. Écran : question 11, A « 📵 Pas pour ce téléphone » (aperçu `29`, la version retenue comme au § 3.8) ou B « Téléchargement interrompu » (`02`, l'offre reste) | à l'installation | `REFUSED_CONFLICT` |
| Android refuse : autre conflit (`STATUS_FAILURE_CONFLICT` avec un autre code : paquet déjà là ou en double, utilisateur partagé, ancienne version impossible à retirer). D'après le code d'Android 14, aucun ne peut arriver à une mise à jour de ToolMap : l'installateur remplace toujours la version installée et la garde pendant l'installation ; ToolMap est une seule application, installée par l'utilisateur, sans bibliothèque partagée ni `sharedUserId`. S'il arrivait, un nouvel essai retéléchargerait 34 Mo pour être refusé de même. Écran : question 11 bis, A « 📵 Pas pour ce téléphone » (`29`, la version retenue), B « Téléchargement interrompu » (`02`, l'offre reste) ou C « Installation refusée », comme aujourd'hui (`39`) | à l'installation | `REFUSED_CONFLICT` |
| Android refuse le fichier (`STATUS_FAILURE_INVALID` : numéro plus bas, APK illisible, signature invalide… ; « Téléchargement interrompu » comme aujourd'hui) | à l'installation | `REFUSED_INVALID` |
| Le vérificateur d'applications refuse, ou ne répond pas à temps (Play Protect sur les téléphones qui ont Google Play) : `STATUS_FAILURE_ABORTED` avec `INSTALL_FAILED_VERIFICATION_FAILURE` ou `INSTALL_FAILED_VERIFICATION_TIMEOUT` en tête du message ; comme aujourd'hui pour ce statut, l'offre reste et ToolMap ne dit rien (`UpdateController.kt:224-228`) | à l'installation | `REFUSED_VERIFICATION` |
| Android bloque : `STATUS_FAILURE_BLOCKED`, qui dans Android 14 ne vient que du code `-129` (`INSTALL_FAILED_PRE_APPROVAL_NOT_AVAILABLE`, rendu en nombre), l'accord demandé d'avance par `Session.requestUserPreapproval`, que ToolMap ne demande pas : ne devrait pas arriver (la documentation d'Android cite aussi une règle de l'appareil et le vérificateur, mais le code d'Android 14 rend `STATUS_FAILURE_ABORTED` pour le vérificateur, ligne du dessus) ; « Téléchargement interrompu » | à l'installation | `REFUSED_BLOCKED` |
| Android refuse sans dire pourquoi : `STATUS_FAILURE` (dont `INSTALL_FAILED_INTERNAL_ERROR`, `-126` `INSTALL_FAILED_DUPLICATE_PERMISSION_GROUP`, que ToolMap ne peut pas rencontrer, n'ayant pas de groupe de permissions, et `-124` `INSTALL_PARSE_FAILED_RESOURCES_ARSC_COMPRESSED`, un défaut d'empaquetage), `STATUS_FAILURE_ABORTED` avec un autre code que ceux de cette table ou sans code, un statut que ToolMap ne connaît pas ; « Téléchargement interrompu », rien pour `STATUS_FAILURE_ABORTED` (comme aujourd'hui) | à l'installation | `REFUSED_OTHER` |

**Pas de rapport**, et rien de changé : l'événement `update.install` du journal pour une réponse de l'installateur,
`Problems.expected` pour le téléchargement et GitHub, comme aujourd'hui.

- Le manque de place (`STATUS_FAILURE_STORAGE`, ou le calcul fait avant le téléchargement) : c'est le téléphone qui
  manque de place, pas la version qui échoue.
- L'annulation : `STATUS_FAILURE_ABORTED` avec `INSTALL_FAILED_ABORTED` en tête du message (« Annuler » dans la fenêtre
  d'Android, « User rejected permissions » ; une session abandonnée, « Session was abandoned » ; mêmes textes dans le
  code d'Android 12, 13 et 14).
- Une coupure de réseau, ou GitHub injoignable.
- Un fichier différent de l'empreinte de GitHub (`Problems.expected("update.digest", …)`, nouveau, § 3.2).
- L'autre clé de signature (`REFUSED_CONFLICT` avec `INSTALL_FAILED_UPDATE_INCOMPATIBLE`) quand l'APK installé est celui
  de debug (`BuildConfig.DEV_TOOLS`) : signé par la clé de debug, il ne peut pas être remplacé par une release, c'est
  attendu sur un téléphone d'essai.

Une release sans la ligne `toolmap:` reste un ticket de bogue (`update.requirements`, § 3.8) : un défaut de publication,
le même pour tous les téléphones, pas l'échec d'un téléphone.

**Ce que contient le rapport.** Un `ProblemReport` (format 1, `problems.md` § 4) d'un genre nouveau, `UPDATE` (« échec
de mise à jour »), sans pile d'appels : il n'y a pas d'exception. Exemple : une future 0.5.0 qui demanderait Android 9,
écartée sur un téléphone en Android 8.1.

| Dans le ticket | Exemple | D'où |
|---|---|---|
| Modèle du téléphone | `samsung SM-J530F` | `Build.MANUFACTURER` et `Build.MODEL`, comme dans tout rapport (`device`) |
| Android du téléphone | `8.1.0` (API 27) | `Build.VERSION.RELEASE` et `SDK_INT`, comme dans tout rapport |
| Version de ToolMap installée | `0.4.293 (400293)`, et son commit | comme dans tout rapport |
| Versions refusées | `0.5.0` ; `0.5.0, 0.5.1` si la 0.5.1 est refusée pour la même cause avant l'envoi | la release écartée (la plus haute, celle qui aurait été proposée) ou refusée ; chacune gardée quand deux rapports se fusionnent dans la file (plus bas) |
| Android demandé par la version | Android 9 (API 28) | le `minSdk` de la ligne `toolmap:` de sa release (§ 3.8), en clair par la table de `:core` |
| Familles de processeur | de la version : `arm64-v8a, armeabi-v7a, x86_64` ; du téléphone : `armeabi-v7a, armeabi` | la ligne `toolmap:` ; `Build.SUPPORTED_ABIS` |
| Cause | `ANDROID_TOO_OLD` : la version demande un Android plus récent | le tableau ci-dessus |
| Réponse d'Android (refus seulement) | `STATUS_FAILURE_INCOMPATIBLE`, `INSTALL_FAILED_OLDER_SDK` ; pour un code rendu en nombre : `STATUS_FAILURE`, `-126` (`INSTALL_FAILED_DUPLICATE_PERMISSION_GROUP`) | le statut de l'installateur, et le code qui commence son message (`EXTRA_STATUS_MESSAGE`) : un nom, ou un entier négatif gardé tel quel, avec son nom de la table de `:core` quand il est connu |
| Message d'Android (refus seulement) | `… Requires newer sdk version #28 (current version is #27)` (phrase du code d'Android 14) | le reste du même message, nettoyé par `ProblemScrubber` comme celui de tout rapport (le chemin du fichier, s'il y est, devient `<chemin>`), puis les noms d'autres applications remplacés par `<paquet>` (plus bas) |
| Vu | 1 fois, le 2026-12-15 08:12 (UTC) | comme dans tout rapport |

Rien de privé (`problems.md` § 4) : le modèle et la version d'Android sont déjà dans chaque rapport ; les versions de
ToolMap sont publiques ; les familles de processeur (`arm64-v8a`, `armeabi-v7a`, `armeabi`, `x86_64`, `x86`, `riscv64`),
les statuts de l'installateur et les causes viennent de listes fixes, et le code d'Android est un mot de la forme
`INSTALL_FAILED_…` ou `INSTALL_PARSE_FAILED_…`, ou un entier négatif (`-126`), rien d'autre. Le seul texte libre est le
message d'Android, nettoyé en deux temps :

- par `ProblemScrubber`, comme le message de tout rapport : il peut nommer un chemin du téléphone
  (`/data/app/vmdl….tmp/base.apk`) ; chemins, adresses, texte entre guillemets, longs nombres et identifiants sont
  retirés, 240 caractères au plus ;
- puis par une règle propre aux rapports `UPDATE`, car `ProblemScrubber` laisse passer les noms de paquets, et des refus
  nomment une autre application du téléphone, que le ticket public ne doit pas montrer :
  `INSTALL_FAILED_CONFLICTING_PROVIDER` (« Can't install because provider name … (in package fr.toolmap) is already used
  by com.example.other », `ComponentResolver`), `INSTALL_FAILED_DUPLICATE_PERMISSION` et `…_PERMISSION_GROUP` (« Package
  fr.toolmap attempting to redeclare permission … already owned by com.example.other », `InstallPackageHelper` ; phrases
  du code d'Android 14 ; le second arrive en « -126: Package fr.toolmap attempting to redeclare permission group … »).
  Tout nom pointé d'au moins deux mots (de la forme `com.example.other`) qui n'est pas `fr.toolmap` et ne commence pas
  par `fr.toolmap.` devient `<paquet>` : « … is already used by <paquet> ». Un test JVM le vérifie sur ces trois
  messages tels qu'Android les écrit, code en tête compris (« INSTALL_FAILED_CONFLICTING_PROVIDER: … »,
  « INSTALL_FAILED_DUPLICATE_PERMISSION: … », « -126: … »).

Le script d'import refuse un rapport `UPDATE` dont un champ sort de ces formes, et refait le remplacement des noms de
paquets avant d'écrire le ticket.

**Quand il part : une fois par version refusée et par téléphone.**

- Version écartée : à la recherche qui l'écarte (au lancement, ou « Rechercher »). Chaque recherche refait la
  vérification (§ 3.7) ; sans mémoire, chaque lancement renverrait le même rapport. ToolMap garde donc dans les
  préférences `updates` les versions déjà signalées (`update_failures_reported` : version et cause, les 20 dernières) :
  une version écartée n'est signalée qu'une fois. Chaque écart, même déjà signalé, écrit au journal d'événements
  `update.unfit` (version, cause, `minSdk`, familles de la version et du téléphone) : `AppProblems.record` ne fait que
  mettre le rapport en file, sans rien écrire au journal, et un refus d'Android a déjà le sien (`update.install`).
- Refus d'Android : à la réponse de l'installateur (`onInstallStatus`), une fois par version et par cause, avec la même
  mémoire. Après `REFUSED_INCOMPATIBLE`, après un conflit de nom si la réponse 11 est A, et après un autre conflit si la
  réponse 11 bis est A, la version n'est plus proposée (§ 3.8) ; après un autre refus, l'offre reste, comme aujourd'hui,
  et un nouvel essai refusé de la même façon ne renvoie rien.
- Le rapport entre dans la file comme celui d'un bogue (`ProblemQueue`, `files/problems/queue/`, 40 fichiers et 30 jours
  au plus) et part dès que le réseau le permet (`ProblemUpload`). Rien ne part d'un build sans serveur intégré (build
  local), ni des tests JVM, comme pour tout rapport (`problems.md` § 3).
- **Deux rapports de même empreinte dans la file** (un téléphone hors réseau à qui la 0.5.0, puis la 0.5.1, sont
  refusées pour la même cause). Aujourd'hui `ProblemQueue.add` fusionne en gardant les champs du rapport qui attend,
  seuls le genre (le pire des deux), le compte, le dernier instant, l'appareil et la pile changent : la 0.5.1
  n'ajouterait qu'un au compte, et sa version serait perdue. Pour un rapport `UPDATE`, la fusion ajoute la version
  refusée du nouveau rapport à celles qui attendent (sans doublon ; les 10 plus hautes) ; le reste comme aujourd'hui. Le
  genre `UPDATE` a son rang dans `ProblemQueue.rank`, 0 comme `ERROR` : son empreinte contient le genre, il ne se
  fusionne donc jamais avec un rapport d'un autre genre, et il n'a pas de pile.
- **Un rapport d'essai ne part pas.** Un rapport né d'un réglage d'essai de l'APK de debug (note de release d'essai,
  `installed_override`, § 5) est écrit dans une file à part, `files/problems/test/` (même format, mêmes limites), que
  `ProblemUpload` ne lit pas. Sans cela il partirait : l'APK de debug de la CI a le serveur intégré (`AppProblems`),
  `ProblemUpload` envoie toute la file sans filtre, et `ToolMapApp` relance l'envoi à chaque démarrage si la file n'est
  pas vide. Une file à part plutôt qu'une marque dans le rapport : un rapport d'essai et un vrai rapport de même
  empreinte ne se fusionnent jamais (la fusion garde le contexte du rapport qui attend : un vrai échec resterait sur le
  téléphone, ou un essai partirait). Un essai sur l'émulateur n'ouvre ainsi aucun vrai ticket ; la file d'essai se lit
  par `run-as` sur un APK `-Ptoolmap.debuggable=true`, ou par une ligne de `dumpsys` de l'APK de debug.

**Un ticket par cause, une ligne par téléphone et par version.** L'empreinte (`ProblemFingerprint`, 16 hexadécimaux)
d'un échec de mise à jour est le SHA-256 du genre `UPDATE`, de la cause et de ce qui n'est pas tenu : l'Android demandé
(`ANDROID_TOO_OLD`), les familles de la version (`NO_MATCHING_ABI`), le statut et le code d'Android, nom ou entier
(refus). La cause d'un ticket se précise donc par ce qui n'est pas tenu : « Android 9 demandé » et « Android 10
demandé » font deux tickets. La version refusée n'en fait pas partie : la CI publie une release à chaque push, et un
ticket par version en ouvrirait un nouveau à chaque push pour les mêmes téléphones. Ainsi « la 0.5.0 demande Android 9 »
ouvre un ticket ; chaque autre téléphone, et chaque version suivante qui demande aussi Android 9, s'y ajoutent en
commentaire ; un `minSdk` monté plus tard à Android 10 ouvre un autre ticket. Le workflow `problems.yml` :

- ouvre le ticket avec les étiquettes `rapport-auto` et `echec-mise-a-jour` (créée par le workflow si elle manque, comme
  les autres) ; titres : « [auto] échec de mise à jour : Android 9 demandé (ANDROID_TOO_OLD) », « … : processeur absent
  de la version (NO_MATCHING_ABI) », « … : refusée par Android, INSTALL_FAILED_OLDER_SDK (REFUSED_INCOMPATIBLE) », « … :
  refusée par Android, -126 INSTALL_FAILED_DUPLICATE_PERMISSION_GROUP (REFUSED_OTHER) » ; corps : le tableau ci-dessus,
  sans le bloc « Pile d'appels » ;
- ajoute les cas suivants en commentaire « Vu de nouveau », un par passage du workflow qui en apporte : une ligne par
  téléphone et par version refusée (modèle, version d'Android, version installée, version refusée), et le compte ;
- ne rouvre jamais un ticket fermé pour ces rapports : la règle « Réapparu en … » suit la version installée, qui ne dit
  rien d'un échec de mise à jour. Les cas suivants s'ajoutent en commentaire au ticket fermé, pour garder le suivi ;
- vérifie chaque rapport `UPDATE` : causes, statuts et familles de processeur des listes fixes, code de la forme
  `INSTALL_[A-Z_]+` ou `-[0-9]{1,4}` (et son nom, s'il en a un, de la forme `INSTALL_[A-Z_]+`), empreinte recalculée à
  partir des champs, noms de paquets remplacés (plus haut). Un rapport qui ne passe pas est refusé et, comme tout
  rapport refusé, effacé du serveur (`import-reports.mjs` le range avec les rapports traités) : d'où l'application et le
  script ensemble sur `main` (plus bas) ;
- refuse et efface de même un rapport dont une des versions refusées dépasse la plus haute release publiée (un faux
  « 999.0.0 »). Ce plafond se lit à chaque passage (`newestRelease`) ; quand il est illisible (l'API de GitHub ne répond
  pas : `newestRelease` rend `null`), les rapports `UPDATE` ne sont ni traités ni effacés : ils restent sur le serveur
  pour le passage suivant (pour les autres genres, les rapports d'un ticket fermé sont alors retirés sans réouverture :
  `trusted` rend faux, `decide` rend « drop », et `import-reports.mjs` les range avec les rapports traités) ;
- garde les plafonds de `problems.md` § 5 (10 tickets ouverts et 20 commentaires par passage) : ce qui dépasse attend le
  passage suivant, comme aujourd'hui.

**Ce que cela demande au code** (tâche P41.18.12, `rapport.md` § 7).

- `:core` : `ProblemKind.UPDATE` ; dans `ProblemReport`, un bloc `update` facultatif (versions refusées, Android
  demandé, familles de la version et du téléphone, cause, statut et code d'Android ; le format reste 1, les champs des
  autres genres ne changent pas) ; `ProblemFingerprint.update` ; la cause, donnée par `UpdateDecision` (§ 3.8) ou par le
  statut et le code de l'installateur (table ci-dessus : `INSTALL_FAILED_ABORTED` séparé des codes
  `INSTALL_FAILED_VERIFICATION_…`) ; la lecture de la tête du message, un nom ou un entier négatif, et la table fixe des
  codes qu'Android rend en nombre ; le remplacement des noms de paquets par `<paquet>` ; tests JVM.
- `:app`, `UpdateController` : lit le code en tête du message de l'installateur ; montre « Installation refusée » avec
  `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, la fenêtre de la question 11 pour un conflit de nom, celle de la question 11 bis
  pour un autre conflit ; écrit `update.unfit` au journal à l'écart d'une version ; envoie le rapport à l'écart d'une
  version et au refus d'Android (`AppProblems.record`), avec la mémoire `update_failures_reported` ; écrit un rapport
  d'essai dans `files/problems/test/`.
- `:app`, `ProblemQueue` : la fusion d'un rapport `UPDATE` garde chaque version refusée ; le rang d'`UPDATE` dans
  `rank` ; le dossier de la file en paramètre (file d'essai). Tests (JUnit et dossier temporaire, comme
  `ProblemQueueTest`) : deux rapports de même empreinte, les deux versions gardées ; `UPDATE` au rang 0, deux `UPDATE`
  fusionnés restent `UPDATE`.
- `:app`, `ProblemUpload` : inchangé ; il ne lit que `files/problems/queue/`, donc un rapport d'essai ne part pas.
  Test, avec ceux de `ProblemQueue` : deux files sur le même dossier temporaire, un rapport d'essai et un vrai rapport
  de même empreinte ; seul le vrai est dans la file envoyée (`all()`).
- `tools/problems/` : le genre `UPDATE` (étiquette `echec-mise-a-jour` ; `SEVERITY` de `reports.mjs`), la validation
  exacte du bloc `update` (code `INSTALL_[A-Z_]+` ou `-[0-9]{1,4}`) et le remplacement des noms de paquets refait, la
  version refusée comparée au plafond (rapport gardé sur le serveur si le plafond est illisible), le titre, le corps
  sans pile, le commentaire, la décision sans réouverture ; `reports.test.mjs`.
- `docs/specs/problems.md`, que le genre `UPDATE` contredirait sinon :
  - § 1 : un ticket pour « tout bogue, plantage ou événement inattendu », et aussi pour un échec prévu, celui d'une mise
    à jour sur un téléphone : un ticket par cause, une ligne par téléphone et par version ;
  - § 2 : une ligne au tableau : échec de mise à jour d'un téléphone, `AppProblems.record` d'un rapport `UPDATE` par
    `UpdateController`, et au journal `update.unfit` (écart) ou `update.install` (refus) ; un ticket ;
    `Problems.expected` reste sans ticket pour le réseau et le téléchargement ;
  - § 3 : un fichier par empreinte, plus seulement par bogue ; la fusion d'un rapport `UPDATE` ; la file d'essai, jamais
    envoyée ;
  - § 4 : le genre `UPDATE`, son bloc, son empreinte, le remplacement des noms de paquets ;
  - § 5 : l'étiquette, pas de réouverture, les vérifications du script, le plafond illisible qui garde les rapports
    `UPDATE` sur le serveur ;
  - § 6 : les tests (`ProblemReportTest`, la fusion de `ProblemQueue`, la file d'essai, `reports.test.mjs`).
- Inchangés : les règles du serveur (`firebase/database.rules.json` : le rapport est dans `j`), le workflow lui-même.
- Le workflow tourne depuis `main`, et il refuse et efface un rapport qu'il ne reconnaît pas (`problems.md` § 5) : le
  script et l'application arrivent ensemble sur `main`. Le premier vrai ticket s'ouvre une fois le code sur `main` et la
  mise en place de `problems.md` § 5 faite (règles publiées, compte lecteur, secret : non vérifiés au 2026-11-08,
  `problems.md` § 6).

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

### 4.2 Les options (question 7 : A, retenue le 2026-12-08 ; aperçu `19`)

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

**Retenu le 2026-12-08 : A**, « un APK de 34 Mo pour tous » ; B et C sont écartées (le tableau reste pour mémoire). Avec
la remarque de l'utilisateur sur les vieux téléphones : avant d'installer, ToolMap vérifie que la version va sur le
téléphone (§ 3.8).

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
debug ») passe aussi d'environ 83 à 47 Mo (bibliothèques compressées, sans R8). Pour la taille, rien dans `ci.yml`,
`smoke.sh`, `drive-mirror.ps1` ni `GitHubReleases` (la vérification du § 3.8 ajoute une étape à `ci.yml`).

Dans la mise à jour : la place vérifiée avant le téléchargement (`lacksRoomFor`, `UpdateController.kt:347`) ne compte
aujourd'hui que la taille de l'APK. Android décompresse ensuite les bibliothèques de la famille du téléphone (≈ 23 Mo
pour arm64) : la place demandée devient **deux fois la taille de l'APK** (69 Mo pour 34 Mo, moins que les 83 Mo
demandés aujourd'hui), pour que « Pas assez de place » paraisse avant le téléchargement plutôt qu'un refus d'Android
après.

## 5. Ce que seul un vrai téléphone dira

- L'installation sans confirmation sur Android 12 et plus, et l'endroit où Play Protect s'en mêle (téléphone avec
  Google Play) ; ce que ToolMap reçoit quand Play Protect refuse : le code d'Android 14 rend
  `INSTALL_FAILED_VERIFICATION_FAILURE` ou `…_TIMEOUT` au refus du vérificateur (§ 3.10), mais Play Protect n'est
  pas dans AOSP, et ce qu'il rend quand il refuse dans sa propre fenêtre n'est lu nulle part.
- Le détour par « Autoriser depuis cette source » : retour à ToolMap, ou ToolMap arrêté par Android (§ 3.1).
- La reprise sur un vrai réseau faible (4G qui coupe, passage Wi-Fi ↔ 4G), écran éteint, et la reprise automatique
  (§ 3.2).
- La notification « ✅ ToolMap est à jour » après l'installation, sur le téléphone de l'utilisateur (marque, version
  d'Android).
- L'APK réduit par R8 sur les fonctions que l'émulateur ne fait pas (§ 4.3).
- Les émojis des textes : sur le téléphone de l'utilisateur, qui les valide avant la release (réponse 8, essai R76 de
  `docs/RECETTE.md`), et sur le plus vieux téléphone à portée (Android 8 si possible), dans les notifications surtout.
- L'en-tête et la petite icône des notifications de la mise à jour : déduits du code, « ToolMap · maintenant » sans le
  nom du canal (aucun sous-texte n'est posé) et la flèche de téléchargement d'Android (`stat_sys_download`,
  `stat_sys_download_done`) ; les aperçus `09`, `23`, `36` et `38` les dessinent ainsi, avec la mention « Schéma ».
- « Envoyer ma version » (réponse 10, A) : l'envoi par Quick Share et par Bluetooth (certains téléphones refusent de
  recevoir un `.apk` par Bluetooth) et l'installation sur le téléphone de l'ami.

L'émulateur de la CI (Android 14, API 34) peut montrer, une fois codés : la fenêtre d'autorisation, la reprise
(réseau coupé par `adb`), l'installation sans confirmation d'une version d'essai, la notification et le bandeau ; la
vérification du § 3.8 avec une release d'essai dont la ligne dit `minSdk=99` (bandeau, fenêtre « Mises à jour ») ; une
release d'essai sans la ligne, pas proposée (`update.requirements` au journal) ; le refus d'Android avec un APK d'essai
de `minSdk` 35 dont la ligne dit `minSdk=26`, une ligne fausse (fenêtre « 📵 Pas pour ce téléphone ») ; dans les deux
cas, un seul rapport `UPDATE` dans la file d'essai du téléphone (`files/problems/test/`, § 3.10), aucun dans la file
envoyée, même après plusieurs lancements. Le ticket lui-même ne s'ouvre que depuis `main` (§ 3.10).

## 6. Textes retenus (réponse 8)

Réponse 8 (2026-12-09) : « les nouveaux textes avec émojis : b, à reprendre — Le format est bon, les icons seront à me
faire validé avant release ». Le format est retenu : ces textes sont ceux qui seront codés. Les émojis seront montrés à
l'utilisateur pour validation avant la release (tâche P41.18.11, `rapport.md` § 7 ; essai R76 de `docs/RECETTE.md`),
sur son téléphone, dont la police d'émojis peut différer de celle des aperçus (Noto Color Emoji). Un émoji refusé est
remplacé ici et dans `strings.xml` avant la release ; pas de nouvel aperçu maintenant (session maître, 2026-12-09).
Les trois états de la fenêtre « Mises à jour » qui n'ont pas d'aperçu (tableau plus bas) seront montrés en aperçu et
validés avant leur code, celui de la tâche P41.18.7, qui code cette fenêtre (`rapport.md` § 7).

Courts, simples, un émoji devant (réponse 5 de l'utilisateur) ; seulement des émojis qu'Android 8 affiche (§ 3.5).
Exemple : la 0.4.293 installée, la 0.4.293 ou une future 0.5.0 proposée. Dans les fenêtres, les bandeaux et les
notifications, l'émoji dit l'état, toujours le même : 🎁 une version proposée, 📦 une version prête ou qui s'installe,
⏸️ l'attente du réseau, 📶 une coupure, 🔓 l'autorisation, ✅ à jour, 🎉 installée, 📱 votre version, 📵 pas pour ce
téléphone. Dans un bandeau ou une fenêtre qui a une icône, l'émoji prend la place de l'icône ; dans une fenêtre, une
ligne qui commence par un émoji et passe à la ligne s'aligne sous le texte (§ 3.5). Le texte d'une fenêtre garde la
couleur que Material lui donne, `onSurfaceVariant` (#A9BAC1 dans le thème sombre), gras compris : le gras ne change que
la graisse, comme aujourd'hui (`UpdateViews.kt:257` et `labelled`) ; seul l'intertitre « Ce qui change » est en
`onSurface` (#DDE7EA), comme le titre.

Tailles (6e contre-essai, rapport § 15) : celles de Material, que ToolMap ne change pas (aucune `Typography` dans son
thème) ; les aperçus les dessinent à l'échelle, 1 px pour 1 dp et 1 sp, « actuel » compris.

- **Fenêtres** (l'`AlertDialog` de Material, `Controls.kt:191-215`) : titre en `headlineSmall` (24 sp, interligne
  32 sp), texte en `bodyMedium` (14 sp sur 20 sp), boutons en `labelLarge` (14 sp, medium) ; aussi larges que leur
  contenu, de 280 à 320 dp sur un téléphone de 411 dp (mesuré sur l'émulateur). Un titre trop long passe sur deux
  lignes, comme « Téléchargement de la 0.4.293 » aujourd'hui. Nouveau : l'intertitre « Ce qui change » et les dates de
  « Nouveautés » en fenêtre en `titleSmall` (14 sp sur 20 sp, medium), leurs lignes en `bodyMedium`, à 4 dp l'une de
  l'autre comme les lignes de « Mises à jour » (`Column`, 4 dp).
- **Bandeaux** : `titleSmall` et `bodySmall` (12 sp sur 16 sp), comme aujourd'hui (`UpdateViews.kt:80` et `84`).
- **Page « Nouveautés »** : la barre du haut de ToolMap (`ToolMapTopBar`, titre en `titleLarge`, 22 sp) ; la version
  en `bodyMedium` ; les dates en `titleMedium` (16 sp sur 24 sp, medium, couleur `primary`) ; les lignes en
  `bodyLarge` (16 sp sur 24 sp).
- **« Partager l'app »** : la ligne « 📱 … » en `bodyMedium` ; « Envoyer ma version » en `titleMedium` sur `bodyMedium`.
- **Notifications** : le modèle d'Android (titre 14 sp, texte 14 sp sur 20 sp, en-tête 12 sp) ; ToolMap n'y règle
  aucune taille.
- **Émojis** : dans une ligne, à la taille de son texte ; à la place d'une icône de 24 dp (bandeau, fenêtre, carte de
  « Envoyer ma version »), en 20 sp, soit environ 22 dp de dessin (mesuré).

| Où | Texte | Aperçu (avant) |
|---|---|---|
| Bandeau de l'offre (carte, 15 s) | 🎁 à la place de l'icône du nuage (`CloudDownload`) ; « ToolMap 0.4.293 est là » ; « 34 Mo · vous avez la 0.4.292 » ; « Mettre à jour » | `21` (`01`) |
| Fenêtre « Mises à jour » | « 📱 Vous avez la 0.4.292 » ; « 🎁 La 0.4.293 est là (15 déc.) · 34 Mo » (la date de la release, comme aujourd'hui) ; « Ce qui change » ; « … et d'autres nouveautés » ; rien de visible : « 🔧 Petites corrections : rien ne change à l'écran » ; « Rechercher au lancement » ; « Fermer » ; « Mettre à jour » | `22` (`18`, `17`) |
| Fenêtre « Mises à jour », autres états (sans aperçu : montrés en aperçu et validés avant le code de P41.18.7, qui code la fenêtre) | « 🔎 Recherche de la dernière version… » ; « 📡 GitHub ne répond pas » ; « ✅ C'est la dernière version » | — |
| Fenêtre d'autorisation | 🔓 à la place de l'icône ; « Autoriser les mises à jour » ; « Android demande votre accord, une seule fois : activez « Autoriser depuis cette source », puis revenez avec Retour. » ; « Plus tard » ; « Ouvrir les réglages » | `34` (`04`) |
| Téléchargement | « Téléchargement de la 0.4.293 » ; « 21 Mo / 34 Mo » ; « Annuler » (inchangés) | `06` |
| Coupure | « 📶 Réseau coupé à 21 Mo sur 34. La suite se télécharge seule quand il revient. » ; « Annuler la mise à jour » ; « Fermer » | `35` (`07`) |
| Notification d'attente | « ⏸️ En attente du réseau » ; « 21 Mo / 34 Mo » ; « Annuler » ; petite icône de la progression d'aujourd'hui (`stat_sys_download`) | `36` (`09`) |
| Installation | « 📦 Installation… » ; « ToolMap va se fermer pour s'installer. Rouvrez-le ensuite. » | `37` (`10`) |
| Installation retenue | « 📦 La 0.4.293 est prête » ; « Vous enregistrez une trace : l'installation va l'arrêter. Rouvrez ToolMap ensuite pour la reprendre. » ; « Après l'enregistrement » ; « Installer ». Partage : « Vous partagez votre position : l'installation va la couper. Rouvrez ToolMap ensuite pour la reprendre. » ; « Après le partage ». Guidage : « Vous suivez un itinéraire : l'installation va l'arrêter. Rouvrez ToolMap ensuite pour le reprendre. » ; « Après le guidage ». Activité finie : « ToolMap va se fermer pour s'installer. Rouvrez-le ensuite. » ; « Plus tard » ; « Installer » | `26` (`11`) |
| Notification « prête » (confirmation d'Android, ou ToolMap pas à l'écran) | « 📦 ToolMap 0.4.293 est prête » ; « Touchez pour l'installer » ; petite icône inchangée (`stat_sys_download_done`) ; aujourd'hui : « ToolMap 0.4.293 prête à installer » ; « Touchez pour installer la mise à jour » | `23` (`38`) |
| Notification d'après | « ✅ ToolMap est à jour » ; « Version 0.4.293 · touchez pour ouvrir » ; « Ouvrir » ; canal « ToolMap mis à jour » ; petite icône `ic_stat_toolmap` | `24` (`12`) |
| Bandeau de réouverture | 🎉 à la place de l'icône (la coche de `13`) ; « ToolMap 0.4.293 installée » ; « Voir ce qui a changé » ; « Nouveautés » | `25` (`13`) |
| Page « Nouveautés » | « Nouveautés » ; « 📱 Vous avez la 0.4.293 » ; dates en clair ; lignes de `nouveautes.md` | `20` (`15` ; côte à côte : `33`) |
| Menu | « Nouveautés » ; « Ce qui a changé récemment » ; « Mises à jour » et « 0.4.293 disponible » (inchangés) | — |
| Bandeau, téléphone trop ancien (réponse 9, A) | 📵 à la place de l'icône ; « La 0.5.0 ne va pas sur ce téléphone » ; « Il faut Android 9 · vous gardez la 0.4.293 » | `27` |
| « Mises à jour », téléphone trop ancien | « 📱 Vous avez la 0.4.293 » ; « 📵 La 0.5.0 demande Android 9. Ce téléphone a Android 8.1 : il garde la 0.4.293, qui marche toujours. » ; processeur : « 📵 La 0.5.0 ne va pas sur le processeur de ce téléphone. Il garde la 0.4.293, qui marche toujours. » ; « Rechercher au lancement » ; « Fermer » ; « Rechercher » (inchangés) | `28` (`17`) |
| Refus d'Android, pas pour ce téléphone (et un conflit de nom si la réponse 11 est A, un autre conflit si la réponse 11 bis est A) | 📵 à la place de l'icône ; « Pas pour ce téléphone » ; « Android a refusé la 0.5.0 : elle ne va pas sur ce téléphone. Vous gardez la 0.4.293, qui marche toujours. » ; « Fermer » | `29` (`39`) |
| « Partager l'app » | « 📱 Pour Android 8 ou plus » ; téléphone trop ancien : « 📱 Ce lien donne la 0.5.0, pour Android 9 ou plus » ; réponse 10, A : « 📲 Envoyer ma version (0.4.293) » ; « Le fichier de l'app pour Android 8 ou plus, 34 Mo, par Quick Share ou Bluetooth » ; message envoyé avec le lien : « 🗺️ ToolMap (Android 8 ou plus) : <lien> » | `30`, `31` (`partager-app/img/03-A-page.png`) |
| Inchangés | « Pas assez de place » (P31, variante A) ; « Installation refusée » (autre clé : `INSTALL_FAILED_UPDATE_INCOMPATIBLE` en tête du message, aperçu `39` ; et un autre conflit si la réponse 11 bis est C) ; « Téléchargement interrompu » (erreur qui n'est pas une coupure ; un conflit de nom si la réponse 11 est B, un autre conflit si la réponse 11 bis est B) ; les écrans d'Android | — |

## 7. Décisions d'architecture proposées

Texte complet dans `docs/previews/p41-mise-a-jour/rapport.md` § 8 (le Master les numérote) :

1. La mise à jour reprend un téléchargement coupé dans la même session de l'installateur (plages HTTP, empreinte
   SHA-256 de l'API), seule dès que le réseau revient, et demande l'autorisation d'installer avant de télécharger
   (questions 1 et 2, A).
2. Installation sans confirmation sur Android 12 et plus (`USER_ACTION_NOT_REQUIRED`), retenue pendant un enregistrement,
   un partage ou un guidage (question 3, A) ; notification posée par la nouvelle version, puis bandeau à la réouverture
   (question 4, A).
3. Les « Nouveautés » viennent d'un fichier écrit pour l'utilisateur (`app/src/main/assets/nouveautes.md` : une ligne
   courte par changement, un émoji d'Android 8 en tête, vérifiée par un test), montré en page (question 5, A) et copié
   dans la note de chaque release, d'où « Ce qui change » dans l'offre (question 6, A) ; le journal sort de l'APK et de
   l'empreinte de version (remplace ce point d'ADR-059 et P16.3).
4. L'APK de release est réduit par R8 sans renommage et ses bibliothèques natives sont compressées : un seul APK pour
   tous, environ 34 Mo (question 7, A ; remplace « R8 désactivé » d'ADR-027 et de `release.md` § 4).
5. Avant de proposer une version, ToolMap vérifie qu'elle va sur le téléphone (version d'Android, famille de
   processeur), d'après une ligne que la CI tire de l'APK et écrit dans la note de la release ; une version sans cette
   ligne n'est pas proposée. Un refus d'Android n'est plus pris pour une autre clé : « Installation refusée » reste pour
   l'autre clé, lue en tête du message d'Android (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`) ; un téléphone trop ancien voit
   « 📵 Pas pour ce téléphone », un conflit de nom avec une autre application la fenêtre de la réponse 11, les autres
   conflits celle de la réponse 11 bis. Chaque échec sur un téléphone (version écartée, refus d'Android) devient un
   rapport automatique d'un genre nouveau, `UPDATE`, par le chemin d'ADR-116, suivi dans GitHub : un ticket par cause
   (étiquette `echec-mise-a-jour`, jamais rouvert), une ligne par téléphone et par version (réponse 9 ; § 3.10). Le
   `minSdk` ne monte, et une famille de processeur ne sort de l'APK, que par un ADR, une fois cette vérification
   installée (complète ADR-007).
