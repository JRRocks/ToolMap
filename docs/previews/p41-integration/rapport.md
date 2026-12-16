# P41 · Version d'essai pour le téléphone : rapport

Branche `claude/determined-bell-eysbyw`, partie de `conception/groupes-hierarchiques`. Demande de l'utilisateur à la
session maître, le 2026-12-14 : « Me coder des versions testable sur mon propre téléphone, même si des
questions/changement sont à venir ». Une seule version d'essai qui réunit le dernier commit vert en CI des neuf branches
de codage P41, refaite à la demande (« Refais la version d'essai »), numéros 0.4.1200 et suivants. La 0.4.1201
n'ajoute aucune fusion : elle code le liant que seule cette branche réunit, la légende commune des couches (§ 3.9). La
0.4.1202 n'en ajoute pas non plus : elle rend rouge, en mode nuit, le calendrier de « Saison du calque » (§ 3.10). La
0.4.1203 réunit, à la demande de la session maître, le dernier commit vert de l'interface (`7288c5b7` : ses enveloppes
des sélecteurs de date et d'heure, et sa garde étendue), qui remplace l'enveloppe de la 0.4.1202 (§ 3.10). La
0.4.1204 réunit, à la demande de la session maître (« Refais la version d'essai »), les corrections vertes de la pente
(`fd589a10`) et de la couverture (`70d48916`) et le rapport de l'interface (`a503e10a`), avec les premières
« Nouveautés » des sessions (§ 3.11). La 0.4.1205 pose au-dessus de la barre des quatre menus les panneaux de la
carte qui s'ouvraient dessous, à la demande de l'utilisateur (§ 3.12). Après elle, deux cas sont seulement dessinés,
sans code ni version nouvelle (§ 3.13) : l'en-tête de « Traces et waypoints » au texte × 1,3 (question 8), et le geste
qui réduit les panneaux sans les fermer (question 9). Les réponses de l'utilisateur aux questions 1 à 4 sont notées au
§ 4 : la version d'essai les suivait déjà. La 0.4.1206 réunit le dernier commit « Code prêt » vert de huit des
neuf branches (la pente, pas encore annoncée prête, reste à `fd589a10`), branche dans la pile le calque « Ombre du
soleil » que le relief a préparé, et range le groupe « Données ouvertes » comme les aperçus validés (§ 3.14).
Après elle, « Boussole » et « Explorer » de « La carte suit », coupés au texte × 1,3, sont dessinés en clair et en
sombre, avec trois variantes, sans code (§ 3.15, question 7). Après elle aussi, deux remarques de la session maître sur
l'essai de la 0.4.1206 (§ 3.16) : la position en temps réel éteinte après une mise à jour, déjà ainsi dans la 0.4.292
(rien à corriger) ; sur un petit écran au texte × 1,3, un panneau de la carte qui monte jusqu'aux pastilles du haut,
dessiné avec trois variantes, sans code (question 10). La 0.4.1207, à la demande de la session maître (« Refais la
version d'essai », sans attendre les réponses aux questions 5 à 11, dont l'état actuel est gardé), avance sept
branches : les photos, la couverture, le relief, « Sans réseau » et la pente aux commits nommés, ou plus loin quand
leur rapport dit « Code prêt » (pas plus loin pour le relief et « Sans réseau »), la mise à jour et le baromètre à
leur dernier « Code prêt » ; « Position reçue » y ferme aussi « Guide » (§ 3.17). La 0.4.1208 répond aux cinq
remarques de la session maître sur l'essai de la 0.4.1207 : la carte d'un écran refait (autre thème, autre taille du
texte) revient tout de suite à sa caméra, sans vue par défaut ni glissement, dans le code commun de la caméra ; le
reste est décrit ou proposé, sans code (§ 3.18). La 0.4.1209 prend, sur décision de la session maître, le choix 1 de
la remarque 5 : la fonction de sécurité propre à Xerces n'est plus demandée qu'à Xerces, ce qui éteint le bruit du
journal sur le téléphone (§ 3.18). La 0.4.1210, à la demande de la session maître, avance le relief (`fab1a79a` : la
date de « Soleil et vue » sans recouvrir les flèches, « › » libre avant « Maintenant », « 24:00 » qui cède la place à
l'heure du coucher) et la pente (`4ba90699` : les chiffres des massifs replacés après le glissement du centre et
arrêtés en haut du panneau d'un outil, le point 17 du § 5) ; « Sans réseau » reste à `dd4a05fe` (§ 3.19). Pendant
sa préparation sont arrivées les réponses de l'utilisateur aux questions 5 à 11 (§ 4) : les 7, 8, 9 et 10 changent des
écrans, elles seront codées dans la version d'essai suivante, avec une capture à côté de chaque aperçu validé ; la
pastille « Légende » en haut à droite (réponse « Pente 35 ») sera d'abord dessinée, sans code. La 0.4.1211 code les
réponses 7 à 10, réunit la pente, la couverture, le relief, la sortie et les photos à leur dernier commit vert, et
montre la pastille « Légende » quand le bandeau du risque est rangé ; la pastille en haut à droite est dessinée, sans
code (§ 3.20). La 0.4.1212 répond à l'essai de la 0.4.1209 par la session maître (§ 3.21) :
- les crédits sont au-dessus de la feuille ouverte dès la première image ;
- la carte d'un écran refait ne glisse plus ;
- le lecteur AQX n'écrit plus de lignes répétées dans le journal ;
- le « 3 » d'un massif qui bougeait est couvert par la pente.

La 0.4.1213 réunit, à la demande de la session maître, la pente (`019f5fad` : l'avertissement des bandeaux entier au
texte agrandi), la mise à jour (`b98ab49f` : un test réparé, rien de visible) et « Sans réseau » (`1dc05e66` : la
feuille « Position reçue » à pleine hauteur et ses tuiles égales, le turquoise plus foncé du thème clair, le point
reçu jamais sous les pastilles). Elle corrige deux défauts de leur réunion : la feuille « Position reçue » qui ne
s'ouvrait plus, et un test de cette feuille qui échouait dans la suite réunie (§ 3.22).

La 0.4.1214 réunit, à la demande de la session maître, le correctif du relief (`9fd21b52` : deux ombres au plus se
calculent à la fois, contre le manque de mémoire de l'essai 19 pendant la lecture ▶ de « Soleil et vue d'ici ») et
« Sans réseau » (`525b7adb` : le cadrage d'une position reçue arrête de nouveau le suivi). Elle corrige un défaut de
leur réunion avec la version d'essai : l'image de « Ombre du soleil » dans « Cartes disponibles », abandonnée quand
« Soleil et vue » montre une autre heure (§ 3.23).

La 0.4.1215 n'est pas une nouvelle version d'essai : aucune branche n'y est réunie de nouveau, et son numéro vient de
l'empreinte des sources. Elle corrige, à la demande de la session maître après l'essai 19, le ⌄ des panneaux : un
panneau réduit puis rouvert revient tel qu'il était, au même défilement, avec les mêmes parties dépliées (§ 3.24).

La 0.4.1216 suit le changement de méthode demandé par l'utilisateur le 2026-12-16 : plus de question, chaque question
ouverte prend la recommandation, codée. Elle code les choix par défaut de la 10e page (la pastille « Légende » au coin
en haut à droite, + et − sous elle, les titres des bandes qui rapetissent) et un seul turquoise fort en thème clair ;
elle réunit le relief (l'ombre gardée pendant la lecture ▶, Soleil 23 A), la pente (chiffres des massifs attachés à la
carte, « Zone du calque » sur un écran étroit), et les rapports de la mise à jour et de « Sans réseau » ; elle fait le
raccord P41.4.6 du relief ; elle réunit aussi l'interface (rapport), la sortie (« Suivre cette trace » sur la
trace en cours) et les photos (« Ouvrir avec » d'un waypoint, avec le guidage) (§ 3.25). Ce qui a changé pour l'utilisateur depuis la 0.4.1209 : § 7.

La 0.4.1217 donne à l'heure de demi-tour le dernier soleil derrière les crêtes (P41.6.8, raccord de la sortie et du
relief), réunit la radio LoRa de « Sans réseau » et la couverture (calcul du réseau dans les Téléchargements, réseau
au point central, membre sans réseau), et corrige un défaut de la réunion : « Ouvrir avec » d'une fiche, en nuit
rouge, dit son message au bas de l'écran (§ 3.26).

La 0.4.1218 ajoute le troisième favori fourni, « Couverture » (P41.12.11, ADR-170), avec « Zones enregistrées » dans
« Hors ligne… » ; vérifie P41.5.4 (le relief pour le réseau mobile) sur la couverture réunie ; corrige D2 bis (crédits
derrière « Réseau mobile » après un changement de thème) ; réunit la feuille de la position reçue de « Sans réseau »
à la police 2,0 (§ 3.27).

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

Depuis : la 0.4.1203 a réuni `claude/amazing-wright-zbaqpk` à `7288c5b7` (0.4.1007, run « CI » n° 667 vert), à la
demande de la session maître (§ 3.10). La 0.4.1204 (§ 3.11) réunit, à sa demande, les branches marquées « nouveau » :

| Fonction | Branche | Commit dans la 0.4.1204 | Version de la branche | Run CI vert |
|---|---|---|---|---|
| Pente, avalanche, zone et saison | `claude/modest-albattani-z1ltvt` | `fd589a10`, nouveau | 0.4.441 | 668 |
| Baromètre | `claude/laughing-babbage-4z941r` | `18f47ff9` | 0.4.304 | 490 |
| Couverture mobile, zones de quiétude, horizon | `claude/epic-cannon-mlnbm6` | `70d48916`, nouveau (code `735bf084`) | 0.4.529 | 666 et 671 |
| Soleil, ombre du relief, vue d'ici | `claude/loving-wright-hqyz7u` | `9320541f` | 0.4.620 | 637 |
| Demi-tour, même chemin, veilleur | `claude/charming-albattani-nkz5by` | `661964d1` | 0.4.714 | 646 |
| SMS, position reçue, radios LoRa | `claude/sleepy-edison-ss1iyy` | `0ff400d6` | 0.4.819 | 633 |
| Photos des waypoints | `claude/brave-lamport-0fusmm` | `fe2cd5d0` | 0.4.919 | 642 |
| Mode nuit rouge, tuto guidé | `claude/amazing-wright-zbaqpk` | `a503e10a`, nouveau (rapport seul depuis `7288c5b7`) | 0.4.1007 | 670 |
| Mise à jour, APK plus léger | `claude/eager-fermi-sh7zkz` | `c55aec51` | 0.4.1111 | 649 |

Pas pris dans la 0.4.1204, hors du périmètre donné par la session maître (la pente, la couverture et l'interface ;
« N'attends pas la sortie » ; numéros de notification inchangés) : le baromètre à `6b17af48` (vert : la baisse de
pression sous une étiquette à elle) et ses rapports ; la sortie à `2cc41a74` et `4c05423c` (verts : ses numéros de
notification 41600 à 41699, « trop tard », note sans altitudes, bande du retour), `91622a8c` (retour compté après une
coupure du GPS, run en cours) et ses rapports ; les photos à `91f62143` (vert : le fichier égaré du § 5.1 retiré, lignes
« Nouveautés ») ; les rapports du relief (`4ea5018c`), du sans réseau (`3a974827`, `e7c78801`) et de la mise à jour
(`682fd47c`, aperçu 23). Les lignes « Nouveautés » de ces rapports sont lues quand même (§ 3.11).

## 2. Pour l'installer (session maître)

- APK : l'APK de debug du run vert 786 de la 0.4.1218 (artefact `toolmap-debug-apk` n° 16987116494,
  `https://github.com/JRRocks/ToolMap/actions/runs/49765854725/artifacts/16987116494`, connecté à GitHub ; zip qui
  contient `ToolMap-debug-0.4.1218.apk`), identifiant `fr.toolmap`, numéro de build 401218 ; signé par la CI avec la clé
  de publication (`app/build.gradle.kts`, type `debug`, ADR-047 ; étape « Show the signer of the APKs » du run,
  « CN=ToolMap, OU=JRRocks ») : il s'installe par-dessus la 0.4.292 du téléphone, et par-dessus les 0.4.1200 à
  0.4.1217, données gardées. Aucune release : le marqueur `.conception-privee` est gardé à la racine, la CI ne publie
  rien (« publish: skipped »). (Les artefacts des runs 652, 663, 669, 674, 684, 706, 729, 739, 743, 754, 755 et 757,
  0.4.1200, 0.4.1201, 0.4.1203 à 0.4.1207 et 0.4.1209 à 0.4.1213, ont été effacés par les runs suivants ; la 0.4.1202
  n'a pas eu de run à elle ; le run 737 de la 0.4.1208 a été annulé par le push de la 0.4.1209, qui la contient, § 6 ;
  le run 760 de la 0.4.1214 et ceux d'après ont été effacés de même ; le run 781 de la 0.4.1216 a été annulé par le push
  de la 0.4.1217, qui la contient. Run 783 de la 0.4.1217 : vert, contrôle sur émulateur compris, APK de debug et APK
  de release lancés, moteur natif aux commandes, écran d'accueil et page du partage lus dans le journal du job ; son
  artefact a été effacé par les runs suivants. Run 785 de la 0.4.1218 (`241f5519`) : rouge sur un test de sauvegarde
  d'avant P41, corrigé, § 6. Run 786 (`d909515f`) : vert, même contrôle.)
- L'étape « Delete old artifacts » de chaque run de la CI, toutes branches, efface les artefacts `toolmap-debug-apk`,
  `reports` et `emulator-check` des autres runs du dépôt (seul le dernier reste, `docs/specs/release.md` § 1) : celui
  du run 786 sera effacé au prochain run d'une autre branche. Le télécharger tout de suite ; sinon, le repli du point
  suivant.
- Depuis la 0.4.1206, le fichier au nom invalide sous Windows du § 5.1 n'est plus dans la version d'essai : le repli
  de `tools/emulator/branch-check.sh` (compiler la branche dans un `git worktree` du poste) n'y bute plus.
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

### 3.9 Le liant : la légende commune (0.4.1201)

Demande de la session maître, le 2026-12-14 : coder ici, seule branche qui réunit les trois morceaux, la légende
validée en entier (aperçus `15-legende` et `15-legende-sombre` des couches, note 9 de l'utilisateur, « a, oui, c'est
bon », 2026-12-12) : les sections « Ombre du soleil » (spec du relief § 13) et « Risque d'avalanche » (spec de la pente
§ 5.12), et le bandeau du risque qui cède la place à la légende quand la pastille « Légende » est à l'écran (réponse
19 a des couches ; « Pente 21 » a pour IGN Pentes, « comme le risque » ; spec des couches § 3.6).

- **Sections**, toujours dans l'ordre de la pile (`LegendKind` de `:core`, à côté des deux jeux de données) : le
  réseau et les zones de quiétude comme avant ; « Risque d'avalanche · Mont-Blanc » pour le calque `bera`, « Bulletin »
  à droite du titre dans la couleur des actions (`#163A4A`, `#7FD6D1` en sombre), les cases des niveaux du bandeau
  (34 × 19 dp, ceux du bulletin pleins et cerclés), la ligne des niveaux du jour, la source et la pente minimale
  réglée, tirées des fonctions du bandeau ; « IGN Pentes · bulletin Mont-Blanc » pour IGN Pentes « selon le
  bulletin », sur le même modèle (question 4) ; « Ombre du soleil » : « Ombre du relief à 13:00 » (l'heure de l'ombre
  de maintenant, au pas de 5 minutes) et « Soleil de face », carrés `#9AA4B4` et `#F9D08D`, la nuit « Soleil couché »
  seul, « Altitudes manquantes ici » quand le calque le dit.
- **Sans bulletin valable** : la section du risque garde son titre et prend l'action et les lignes du bandeau gris,
  avec l'entrée grise (`#6B737A` à 42 %, question 3) ; hors de tout massif, pas de section, comme pas de bandeau.
- **Pastille et bandeau** : la pastille se montre dès qu'un calque de données sans bandeau est dessiné (réseau, zones,
  ombre du soleil) ; tant qu'elle est là, le bandeau du risque et celui d'IGN Pentes ne se montrent pas, leurs lignes
  et leur action sont dans la légende. Seuls calques de données à l'écran, le risque et IGN Pentes « selon le
  bulletin » gardent leur bandeau, sans pastille ; une légende ouverte se ferme quand la pastille s'en va.
- **Saisons** (défaut de la seule réunion, corrigé ici) : la légende comptait un calque hors de sa saison (P41.2.4 de
  la pente), que la carte ne dessine pas : elle suit maintenant la règle de la carte (`LayerSeason.isDrawnAt`).
- **« Ombre du soleil » reste invisible** dans la version d'essai : le calque de la pile qu'elle décrit n'existe dans
  aucune branche (§ 5.3). La section est prête : elle se montre dès qu'un calque de source `relief-shadow`
  (`DataLegend.SUN_SOURCE_ID`, l'id des tuiles de l'ombre, qu'un test de `:data` garde égal à
  `ReliefTiles.SHADOW_SOURCE_ID`) est dans la pile.
- **Comparaison** (rendus Robolectric à 2 px par dp, 411 dp de large comme le téléphone des aperçus) :
  `img/comparaison-15-legende.png` et `img/comparaison-15-legende-sombre.png`, l'aperçu validé à gauche, le code à
  droite : mêmes sections, mots, cases et couleurs ; les marges verticales des sections, celles du code de la légende
  des couches, sont un peu plus grandes que sur l'aperçu. Variantes qui n'ont pas d'aperçu à elles :
  `img/legende-risque-expire.png`, `img/legende-ign-pentes.png`, `img/legende-soleil-couche.png`. Pas d'émulateur dans
  le conteneur cloud : la capture de l'émulateur viendra de la session maître (`branch-check.sh`).
- **Nouveautés** : aucune ligne ajoutée ; la pastille et sa légende ont la leur dans celles de la couverture, à
  réunir à la prochaine version d'essai (§ 5.4).

### 3.10 Le calendrier de la saison en mode nuit rouge (0.4.1202, 0.4.1203)

Essai de la 0.4.1201 par la session maître sur l'émulateur du poste (2026-12-14) : en mode nuit, le calendrier ouvert
par « Du » ou « Au » dans « Saison du calque » (pente) gardait les couleurs du thème sombre. C'était le
`DatePickerDialog` de Material appelé directement : une fenêtre de plus, que le test de garde `WindowWrappersTest` ne
connaît pas (défaut de la seule réunion : la saison et le mode nuit viennent de deux branches).

- **Correction** : une enveloppe `DatePickerDialog` dans `ui/theme/Windows.kt`, signature et valeurs par défaut de
  Material 1.4.0, qui pose le filtre rouge sur la fenêtre du calendrier (`RedNightWindow()`) comme les autres
  enveloppes ; `SeasonDialog.kt` ne change que son import. Hors du mode nuit, le calendrier reste le même.
- **Autres sélecteurs** de date ou d'heure dans les branches réunies : un seul, l'horloge de « Heure choisie »
  (Réglages ▸ Alertes, sortie), déjà dans l'`AlertDialog` enveloppé (§ 3.6) : sa fenêtre prend le filtre. Aucun autre
  calendrier ni horloge, aucun sélecteur d'Android (`android.app.DatePickerDialog`, `TimePickerDialog`), et aucune
  autre fenêtre de Material hors du test de garde (`TimePickerDialog`, `BasicAlertDialog`, `ExposedDropdownMenu`,
  `TooltipBox`, `SearchBar` de Material : aucun ; le `SearchBar` des cartes est une barre de l'application). Le
  sélecteur de photos d'Android et l'appareil photo (photos des waypoints, `photos/PhotoHost.kt`) sont des écrans du
  système, hors du rouge comme ceux du § 3.4 de la spec du mode nuit, qui ne les nomme pas encore (§ 5.6).
- **Vérification** : `SeasonCalendarRedNightTest` (nouveau) ouvre « Saison du calque » en mode nuit rouge, touche
  « Du » et vérifie que la fenêtre de la saison et celle du calendrier portent le filtre (aucune hors du mode). Avec le
  calendrier de Material appelé directement, il échoue comme l'émulateur l'a montré : la saison rouge, le calendrier
  non (« expected [2, 2] but was [2, 0] »).
- **Test de garde** : non touché dans la 0.4.1202 ; la session maître a demandé à la session de l'interface de
  l'étendre à ces sélecteurs.
- **0.4.1203, une seule enveloppe** : la session de l'interface a poussé les siennes (`7288c5b7`, `DatePickerDialog`
  et `TimePickerDialog` dans `ui/theme/Windows.kt`, mêmes signature et valeurs par défaut que celle de la 0.4.1202) et
  sa garde étendue (`WindowWrappersTest` refuse aussi, hors de `ui/theme`, les sélecteurs, `BasicAlertDialog`,
  `TooltipBox`, les barres de recherche et le rail de Material, le `Button` de Material, les imports `*` et
  `ExposedDropdownMenu`). Fusion à la demande de la session maître : conflit dans `Windows.kt`, résolu en gardant
  l'enveloppe de la feuille élargie à la 0.4.1200 (§ 3.6) et en prenant les deux enveloppes de l'interface à la place
  de celle de la 0.4.1202 ; `SeasonDialog.kt` passe par celle de l'interface sans rien changer (même nom), et sa garde
  couvre maintenant « Saison du calque ». `SeasonCalendarRedNightTest` reste : il vérifie l'écran, quelle que soit
  l'enveloppe.
- **Ce que la garde de l'interface a signalé dans la version d'essai** : aucun autre sélecteur de date ou d'heure ;
  deux fichiers qui importaient le `Button` de Material (bouton plein, réponse 7 b du mode nuit : fond presque noir,
  texte blanc et contour dans le rouge, au lieu du fond clair sous un texte sombre à 3,0 : 1) : « Confier à … »,
  « Choisir un autre veilleur » et « Terminer la sortie » (`outing/OutingSheets.kt`, sortie), « Garder la direction »
  (`photos/PhotoDirectionPanel.kt`, photos). Défaut de la seule réunion (le mode nuit et ces écrans viennent de
  branches différentes), corrigé ici : ces boutons passent par `PillButton` du thème, la pilule de Material qui suit le
  mode nuit ; hors du mode nuit, rien ne change (même forme, mêmes couleurs, mêmes marges).

### 3.11 Pente, couverture et interface réunies ; « Nouveautés » (0.4.1204)

Demande de la session maître, le 2026-12-14 (« Refais la version d'essai ») : réunir par-dessus la 0.4.1203 les
corrections vertes de la pente et de la couverture, et le rapport de l'interface ; ne pas attendre les deux corrections
en cours de la sortie ; garder les enveloppes de l'interface pour toute nouvelle fenêtre et les numéros de notification ;
réunir les lignes « Nouveautés ».

- **Fusions** (merge, chacune après le vert de sa CI) : la pente à `fd589a10` (run « CI » n° 668 : puces de « Saison du
  calque » sur deux rangées à 320 dp, menu « + Ajouter une condition » à 16 dp du bord), la couverture à `70d48916`
  (code `735bf084`, runs n° 666 et 671 : libellé du bouton de l'opérateur noir en demi-gras, antennes sur la carte à
  partir du zoom 13 et leur fiche, corrections de l'essai de `3e3299e2`, panneau « Réseau affiché »), l'interface à
  `a503e10a` (run n° 670 : son rapport, § 31, seul). Conflits résolus en gardant les deux côtés :
  - `MapController.kt` : les couches des antennes s'installent après celles des alertes, avant celles des positions
    reçues et des cônes des photos, et se rejouent comme elles après un changement de style ;
  - `MapScreen.kt` : la fiche d'une antenne (`AntennaEffects`, avec les réglages du calque « Réseau mobile » pris dans la
    légende commune) et le waypoint prérempli depuis une antenne (`WaypointDraft.prefill`), à côté de la légende, de la
    position reçue et des photos ;
  - `WaypointDialog.kt` : les paramètres des photos et de la position reçue, et le `prefill` de la couverture ;
  - `LegendPanelTest.kt` : les 9 tests de la légende commune et les 3 du réseau mobile ; `DrawViewModelTest.kt` ;
  - journal : les deux côtés ; `version.properties` : la plage de la version d'essai.
- **Défaut de la seule réunion, corrigé ici** : la fiche d'une antenne (`datalayers/AntennaSheet.kt`, couverture)
  ouvrait la feuille (`ModalBottomSheet`) et le bouton « Aller vers » (`Button`) de Material, que la garde de
  l'interface refuse (`WindowWrappersTest`) : en mode nuit, la fiche serait restée hors du rouge. Elle passe par les
  enveloppes du thème (`ModalBottomSheet`, `PillButton`) ; hors du mode nuit, rien ne change.
- **Puces de « Saison du calque » à 320 dp** (demande de la session maître) : le test de la pente « in a 320 dp
  dialog, as on a phone, the presets hold on two rows » passe dans la version d'essai, et le rendu du dialogue de la
  version d'essai à 320 dp (`-Ptoolmap.renders`) montre deux rangées, « Hiver », « Été », puis « Saison des
  bulletins », « Toute l'année » (la seconde finit vers 288 dp sur 320). Comparaison avec l'aperçu validé `14-saison`
  de la pente : `img/comparaison-14-saison-320.png`. Écart connu, que la pente a écrit dans son rapport sans question :
  16 dp entre les deux rangées au lieu de 8, pour garder 48 dp de toucher par puce. Autre écart, de la pente aussi
  (son rendu `62-saison-320` le montre de même) : le texte des champs « Du » et « Au », plus petit que dans l'aperçu
  (§ 5.8). Le dialogue de la version d'essai a le fond blanc de l'aperçu (style « Crête », § 3.6).
- **Numéros de notification** : inchangés depuis la 0.4.1200 (4100 ; 4300 à 4304, dont 4302 la baisse de pression et
  4304 l'heure de demi-tour ; 4310 à 4312 ; 4400 et 4700 et suivants ; 0x7031 à 0x7033).
- **« Nouveautés »** : les sessions ont écrit 31 lignes dans leurs rapports, toutes au 2026-12-14. La page n'en montre
  que quatre par date, et les cinq dernières dates (règle validée, § 3.5 de `docs/specs/app-update.md`, vérifiée par
  `WhatsNewFileTest`). La version d'essai a donc une section du 2026-12-14 de quatre lignes, mot pour mot des
  rapports : la première ligne de chacune des trois priorités de l'utilisateur (N1, risque d'avalanche ; N2,
  conditions d'affichage ; N7, pression) et celle du mode nuit rouge, le seul changement qui touche tous les écrans
  (question 5) :

  ```markdown
  ## 2026-12-14
  - 🗺️ Risque d'avalanche sur la carte : à activer dans Réglages ▸ Avalanche
  - 🗺️ Conditions d'affichage : pente, versant, pays, massif ou saison
  - ⛅ Courbe de la pression sur 24 h : « Pression » dans « Ma position »
  - 🌙 Mode nuit rouge : tout l'écran en rouge, dans Menu ▸ Mode nuit
  ```

  Chaque ligne est vraie dans le code réuni : section « Avalanche » des réglages et bulletins coupés au départ ;
  conditions « Pente », « Orientation », « Zone » (pays, massif) et « Saison » ; « Pression » dans « Ma position » ;
  « Mode nuit » dans le menu. ⛅ et 🌙 sont ajoutés aux émojis permis de `WhatsNewFileTest` : E0.6 dans
  `emoji-test.txt` 15.1 (miroir `unicode-org/unicodetools`), sous l'Emoji 5.0 d'Android 8. La section du 2026-12-13
  (mise à jour) ne change pas. Les émojis restent à faire valider par l'utilisateur avant une release (réponse 8 B de
  la mise à jour).

  Les 27 autres lignes, hors de la page, mot pour mot (non vérifiées une à une dans la version d'essai : à vérifier
  quand l'une entre dans la page) :

  | Session (rapport) | Lignes |
  |---|---|
  | Pente (`p41-pente-zone`) | 🗺️ IGN Pentes et SnowBase Map peuvent suivre le bulletin d'avalanche · 🗺️ « Rando Hiver » suit le bulletin, une fois les bulletins activés |
  | Couverture (`p41-couches`) | 🗺️ Calque « Réseau mobile » : où votre opérateur passe, selon le relief (tout à fait vraie avec P41.12.6 seulement, d'après la session) · 🗺️ Antennes sur la carte dès le zoom 13 : touchez-en une pour sa fiche · 🗺️ Calque « Zones de quiétude » : la faune à préserver ce mois-ci · 🚶 Un itinéraire signale les zones de quiétude et peut les éviter |
  | Baromètre (`p41-barometre`) | 🔔 Alerte quand la pression chute vite : le temps peut se dégrader · 🔔 Seuil de l'alerte de pression à régler dans Réglages ▸ Alertes · 🌡️ La courbe continue GPS éteint, à couper dans Réglages ▸ Alertes |
  | Soleil et vue (`p41-relief`, § 33) | ☀️ Ombre des montagnes heure par heure : menu d'un point ▸ Soleil et vue · 🌄 Heures de soleil d'un point, crêtes comprises : touchez la carte · 👁️ Ce qui se voit d'un point, en couleur sur la carte : onglet Vue · 🔭 Voyez si B se voit depuis A, et ce qui le cache : onglet Ligne de vue |
  | Sortie (`p41-sortie`, § 34) | 🚶 Les temps de marche suivent votre allure, apprise de vos traces · ⏰ Heure de demi-tour avec « Aller vers » : à activer dans Alertes · 🔙 « Revenir par le même chemin » dans le menu Position · 👥 « Confier ma sortie » : un membre est alerté si vous ne rentrez pas |
  | Sans réseau (`p41-sans-reseau`, § 28) | 📤 Envoyez votre position par SMS depuis la boîte des coordonnées · 📍 Une position reçue par SMS, lien ou texte collé s'ouvre sur la carte · 👥 L'alerte au groupe part aussi par SMS, à activer dans les réglages · 👥 Le partage vous dit quand le serveur ne répond plus |
  | Photos (`p41-waypoints`) | 📍 Ajoutez des photos à vos points, avec la direction de la prise de vue · 👥 Les photos de vos points partent aussi avec le groupe · 🚶 Créez trace, itinéraire ou point depuis « Traces et waypoints » · 🗺️ Effacez les tuiles d'une zone dans « Stockage » ou « Téléchargements » |
  | Interface (`p41-interface`, § 30.2) | 👋 Un tour guidé de ToolMap au premier lancement, à passer d'un geste · 📖 Menu ▸ Plus ▸ Guide des fonctions : où trouver chaque outil |

  Leurs émojis hors de la liste permise (🔔, 🌡️, ☀️, 🌄, 👁️, 🔭, ⏰, 🔙, 👋, 📖) sont tous de E0.6 à E1.0 dans le même
  fichier : à ajouter à la liste du test quand leur ligne entre dans la page.

### 3.12 Les panneaux au-dessus de la barre des quatre menus (0.4.1205)

Règle de l'utilisateur du 2026-12-14, relayée par la session maître avec sa capture (« Légende » ouverte en bas de
l'écran, la barre Menu · Cartes · Traces · Position remontée au-dessus) : « Plusieur onglet passe sous la barre des 4
menu. À proscrire totalement, c'est visuellement dérangeant. Remet tout onglet au dessus des menus. Sauf cas
particulier à me re-montrer ». Le modèle voulu : les panneaux des menus (« Positionnement »…), qui s'ouvrent déjà
au-dessus de la barre, la barre restant en bas.

**Relevé : les panneaux qui s'ouvraient sous la barre dans la 0.4.1204.** Tous dans `app/src/main/kotlin/fr/toolmap/
map/MapScreen.kt`, posés au bord bas de l'écran (`align(Alignment.BottomCenter)` et marges du système en bas), et chacun
avait son cas dans `bottomClearance`, la place gardée sous la barre, qui remontait la barre de sa hauteur.

| Panneau à l'écran | Branche | Où dans le code (0.4.1204) |
|---|---|---|
| « Conditions d'affichage » | 0.4.292 publique (P20), étendu par la pente (P41.2) | cas `conditionsLayer` de `bottomClearance`, `ConditionsPanelLayer` ; panneau `maps/DisplayConditionsPanel.kt` |
| « Zone du calque » | pente (P41.2.3) | dans `ConditionsPanelLayer`, à la place du panneau ; `maps/ZoneSheet.kt` (`LayerZoneSheet`) |
| « Réseau affiché » | couverture (P41.12.5) | cas `dataLayer`, `DataSettingsLayer` ; `datalayers/NetworkSettingsPanel.kt` |
| « Zones affichées » | couverture (P41.13.2) | cas `dataLayer`, `DataSettingsLayer` ; `datalayers/QuietSettingsPanel.kt` |
| « Légende » | couverture (P41.12.1), commune depuis la 0.4.1201 (§ 3.9) | cas `legendOpen`, `LegendLayer` ; `datalayers/LegendPanel.kt` |

Non concernés :

- la barre est cachée tant qu'ils sont ouverts, rien ne passe dessous : « Enregistrer une zone », le cadre et la
  feuille de l'impression, le croquis (0.4.292 publique) ; « Effacer les tuiles d'une zone » et « Direction de la
  photo » (photos des waypoints) ;
- les panneaux des menus, ceux des outils (mesure, dessin…) et la fiche du bulletin d'un massif (pente) : déjà
  au-dessus de la barre ;
- les feuilles qui couvrent tout l'écran, barre comprise, sans la faire bouger (fenêtres d'Android, fermées d'un geste
  vers le bas) : fiche d'un point touché, fiche d'un point d'intérêt (0.4.292 publique), feuilles d'une position
  reçue (SMS), fiche d'une antenne et d'une zone de quiétude (couverture), « Heure de demi-tour », « Retour au
  départ », « Confier ma sortie » (sortie), « Ajouter une photo » (photos)… : question 6.

**Le changement, commun aux cinq** (`MapScreen.kt` et `map/MapChromeLayout.kt` seulement ; les panneaux des branches
ne changent pas, elles n'ont rien à refaire) :

- `bottomClearance` ne garde plus de place sous la barre que pour les panneaux qui la cachent : la barre ne bouge plus ;
- les cinq panneaux prennent une place commune, `mapPanelPlace`, faite par `aboveBarPanel` : au-dessus de la barre (et
  du panneau d'un outil ouvert), à 12 dp des bords, avec les coins arrondis et l'ombre des panneaux des menus, au plus
  aussi haut qu'eux (le contenu défile dedans) ; leurs coins du bas, carrés pour le bord de l'écran, s'arrondissent ;
- l'attribution, les boutons de droite (+ −…) et les messages du bas remontent au-dessus du panneau ouvert, comme
  au-dessus du panneau d'un outil ; les numéros des massifs et les chiffres de la grille UTM s'arrêtent au haut du
  panneau, comme au haut de la barre remontée avant ;
- un panneau des menus, ou la fiche du bulletin d'un massif, ouvert pendant ce temps couvre le panneau de la carte, qui
  revient tel quel à sa fermeture (`placedIf` : mesuré et gardé, ni posé ni dessiné) : la règle du panneau d'un outil
  (P29.10, « Équerre »). Avant, le panneau restait en bas, la barre et le panneau des menus au-dessus.

Images (téléphone de 411 dp, 2 px par dp, thème clair) : `img/barre-legende-avant-apres.png`,
`img/barre-reseau-avant-apres.png`.

**Cas particuliers : aucun parmi les cinq.** Chacun défile dans une hauteur bornée ; la carte qui reste visible
au-dessus perd 12 dp de haut (l'écart entre le panneau et la barre), pas plus : la barre est dessous au lieu d'être
dessus, et la carte se voit sur les côtés du panneau.

**« La carte suit » quand le texte est plus grand** (demande de la session maître, cas montré, pas codé). Relevé par la
session du baromètre : à l'échelle de police 1,3 du téléphone de l'utilisateur, les boutons « Boussole » et
« Explorer » du panneau « Positionnement » se coupent (« Bouss… », « Explor… ») ; code déjà dans la 0.4.292 publique
(`map/PositionMenu.kt`, `FollowChoices`). Rendus du vrai panneau (thème sombre, comme le téléphone ; le rendu « Actuel »
reproduit la capture) et de deux variantes, dessinées par le même code que le panneau (sauf la rangée), identiques au
pixel près au panneau actuel à l'échelle 1 : `img/la-carte-suit-130-sombre.png`, et au plus grand texte d'Android
(× 2) : `img/la-carte-suit-200-sombre.png`. Choix : question 7.

**Thème sombre et texte × 1,3** (demande de la session maître). Les cinq panneaux, rendus dans le thème sombre au
texte × 1,3 (`img/barre-sombre-130.png`), restent au-dessus de la barre, qui garde ses quatre noms entiers ; la
légende commune n'a rien de coupé. Trois choses se coupent ou se serrent à × 1,3, venues chacune d'une seule branche
ou de la version publique (`img/police-130-defauts.png`) : § 5, points 9 à 11.

**Les tests.** `PanelsAboveBarTest` (JVM, lit `MapScreen.kt`) : seuls les panneaux qui cachent la barre gardent un cas
dans `bottomClearance` et se posent au bord bas de l'écran ; les trois couches reçoivent `mapPanelPlace`, qui passe
par `aboveBarPanel`. Essai à rebours sur le `MapScreen.kt` de la 0.4.1204 : 3 tests sur 4 rouges (les cas
`conditionsLayer`, `dataLayer` et `legendOpen` de `bottomClearance`, les panneaux posés au bord bas, `LegendLayer` sans
`mapPanelPlace`). `PanelsAboveBarRenderTest` (Robolectric, 411 × 914 dp) : la légende et « Réseau affiché » avant et
après, et les cinq panneaux dans le thème sombre au texte × 1,3 ; il mesure que la barre reste en bas et que le
panneau finit au-dessus d'elle (12 dp d'écart).

### 3.13 Montrés, pas codés : l'en-tête de « Traces et waypoints », réduire les panneaux (2026-12-14)

Deux demandes de la session maître après la 0.4.1205 ; aucun code, aucune version nouvelle. Les rendus sont faits par
le code de l'application (Robolectric, téléphone de 411 × 914 dp), avec des tests provisoires retirés ensuite.

**L'en-tête de « Traces et waypoints » au texte × 1,3.** Relevé par la session des photos des waypoints : le
sous-titre des nombres se coupe par « … » quand la liste est longue. Il est fait par la bande commune des écrans
(`ui/TopBar.kt`, `ToolMapTopBar` : une ligne, coupée par « … ») avec les nombres de la bibliothèque
(`map/TracksMenu.kt`, `libraryCounts`), appelés par `tracks/TracksScreen.kt` : rien ne vient d'une branche P41, c'est
déjà ainsi dans la 0.4.292 publique. Rendus de la vraie bande, thème sombre :

- à × 1, tout tient sur une ligne, même « 24 traces · 12 itinéraires · 156 waypoints » ;
- à × 1,3, même l'exemple de l'aperçu validé (`docs/previews/design-04-traces.html`, P29.4 : « 3 traces · 1 itinéraire
  · 5 waypoints ») se coupe (« … 5 waypoin… ») : la liste n'a pas besoin d'être longue. L'aperçu est dessiné à × 1 ;
  y revenir ne suffit pas, il faut choisir (question 8).

Les variantes sont dessinées par une copie de la bande, identique au pixel près à la vraie dans les huit rendus
« actuel ». A et B sont identiques à la bande actuelle à × 1, en clair comme en sombre, quand tout tient sur une ligne.
Images : `img/traces-sous-titre-130-sombre.png`, et au plus grand texte d'Android `img/traces-sous-titre-200-sombre.png`.

Autour, deux constats :

- le menu « Traces » montre les mêmes nombres sous « Explorer » (`MenuRow`) : ils y passent déjà à la ligne, rien
  n'est coupé ;
- au texte × 2, le titre « Traces et waypoints » se coupe aussi (« Traces et way… »), aujourd'hui comme dans les trois
  variantes.

**Réduire les panneaux sans les fermer (réponse Soleil 16 a, « tous les panneaux »).** La session maître transmet
le choix de l'utilisateur pour « Soleil et vue » (Soleil 15 a, aperçu 42 A de la session du relief,
`docs/previews/p41-relief/img/42-reduire-panneau.png` sur `claude/loving-wright-hqyz7u`). Le geste : un chevron à côté
du × replie le panneau sur sa bande de titre, qui dit l'état utile ; toucher la bande le rouvre ; tout reste dessiné
sur la carte. Ce geste vaut pour tous les panneaux qui laissent voir la carte. Le texte qu'il a validé : « La session de
la version d'essai l'ajoute à la mise en page commune et vous montre d'abord la liste des panneaux et un aperçu. »

Relevé des panneaux dans la 0.4.1205. Tous ont la même bande, `PanelBand` (`map/PanelParts.kt`) : celle des outils
passe par `ToolPanel`, celle des cinq panneaux de la carte et des trois du bord bas par leur propre cadre.

| # | Panneau à l'écran | Où il s'ouvre | Branche | Bande ouverte (aujourd'hui) | Bande réduite (proposée) |
|---|---|---|---|---|---|
| 1 | « Légende » | au-dessus de la barre | couverture, commune depuis la 0.4.1201 | Légende · 2 calques de données | même texte |
| 2 | « Réseau affiché » | au-dessus de la barre | couverture | Réseau affiché · Réseau mobile | Réseau affiché · Réseau Free · appels et SMS (le titre de sa section dans la légende) |
| 3 | « Zones affichées » | au-dessus de la barre | couverture | Zones affichées · Zones de quiétude de la faune | Zones affichées · Zones de quiétude · décembre (idem) |
| 4 | « Conditions d'affichage » | au-dessus de la barre | 0.4.292 publique, étendu par la pente | Conditions d'affichage · OpenStreetMap | Conditions d'affichage · OpenStreetMap · À partir du zoom 13 · pentes dès 30° · N à E (la ligne « Conditions d'affichage » de la fiche du calque, `conditionsSummary`) |
| 5 | « Zone du calque » | au-dessus de la barre, ← | pente | ← Zone du calque · OpenStreetMap | ← Zone du calque · OpenStreetMap · France, Suisse (la pastille « Zone », `zoneShort`) |
| 6 | « Soleil et vue » | outil, au-dessus de la barre | relief | Soleil et vue · Ombre du relief · mar. 8 déc. 2026 | Soleil · 10:30 · Ombre du relief · mar. 8 déc. (aperçu 42 A) |
| 7 | « Mesure » | outil, au-dessus de la barre | 0.4.292 publique | Mesure · 3 points · 2,83 km | même texte |
| 8 | Dessin d'une trace ou d'un itinéraire | outil, au-dessus de la barre | 0.4.292 publique | Nouvelle trace (ou son nom) · Points : 5 · 1,20 km ; un itinéraire qui suit les chemins : « Itinéraire » seul, ses chiffres sont dans la pastille en haut de la carte | même texte |
| 9 | « Imprimer à l'échelle », dernière étape | outil, au-dessus de la barre | 0.4.292 publique | Imprimer à l'échelle | Imprimer à l'échelle · A4 · Paysage · 1:25 000 (les choix de la feuille) |
| 10 | « Enregistrer une zone » (et « autour du tracé ») | barre cachée, au bord bas | 0.4.292 publique (le relief y ajoute les altitudes, la couverture les zones de quiétude) | Enregistrer une zone, ?, × | Enregistrer une zone · 9,6 Mo · 481 tuiles à télécharger |
| 11 | « Effacer une zone » | barre cachée, au bord bas | photos des waypoints | Effacer une zone, ?, × | Effacer une zone · 1,0 Mo · 36 tuiles à effacer |
| 12 | « Direction de la photo » | barre cachée, au bord bas | photos des waypoints | Direction de la photo, ?, × | Direction de la photo · 45° NE · suit la boussole du téléphone |

Non concernés, proposé :

- les menus de la barre (Menu, Guide, Cartes et ses pages, Traces, Croquis, Position) et la fiche du bulletin d'un
  massif : ils se ferment quand on touche la carte, ne gardent rien sur la carte, et leur bouton les rouvre (question
  9, choix 3) ;
- « Imprimer à l'échelle » pendant qu'on place le cadre : déjà une bande, une phrase et deux boutons ;
- le croquis : sa bande est en haut de l'écran, et sa palette du bas est le crayon même ;
- les feuilles d'Android (fiche d'un point, d'une antenne, d'une zone de quiétude, feuilles de la sortie, d'une
  position reçue, « Ajouter une photo »…) : la carte est voilée derrière elles (question 6).

Ce que fait le geste (d'après l'aperçu 42 A) :

- ⌄ s'ajoute à côté du × de chaque bande (entre « ? » et × quand la bande a une aide) ;
- réduit, le panneau ne garde que sa bande, à sa place (au-dessus de la barre, ou au bord bas quand la barre est
  cachée). La bande dit l'état utile, sur deux lignes au plus ; « ? » s'efface de la bande réduite et revient avec le
  panneau ;
- ⌃, ou un toucher sur la bande, rouvre le panneau tel qu'il était (même onglet, même réglage) ; × le ferme comme
  aujourd'hui, et un panneau rouvert après × s'ouvre déplié ;
- tout reste dessiné sur la carte (couche, mesure, tracé, cadre de la zone, ombre, cône de la photo) ; l'attribution et
  les boutons de droite descendent au-dessus de la bande ;
- un menu de la barre ouvert pendant ce temps couvre la bande comme il couvre le panneau ; elle revient, réduite, à sa
  fermeture. Un panneau de la carte ouvert pendant qu'un outil est réduit se pose au-dessus de la bande de l'outil.

La carte regagnée (rendus, de l'ouverture à la bande) : de 217 dp (« Légende ») à 483 dp (« Conditions d'affichage »)
au texte × 1, de 280 dp à 527 dp en sombre au texte × 1,3.

Images :

- `img/reduire-carte-clair.png` (clair, × 1) et `img/reduire-carte-sombre-130.png` (sombre, × 1,3) : les cinq panneaux
  de la carte ouverts aujourd'hui, puis réduits, au-dessus de la barre ;
- `img/reduire-bandes-clair.png` et `img/reduire-bandes-sombre-130.png` : les bandes des douze panneaux, ouvertes avec
  ⌄ et réduites avec ⌃.

Les panneaux ouverts sont les vrais. Une bande avec ⌄ est redessinée par la même pièce `PanelBand` par-dessus le vrai
panneau ; sans ⌄, elle lui est identique au pixel près, hors de l'anticrénelage des coins.

Deux constats pour le code à venir :

- avec ⌄, la bande de « Soleil et vue » perd son année au texte × 1,3 (« mar. 8 déc. ») ;
- `PanelBand` coupe un sous-titre trop long au dernier mot entier, sans « … » : la bande réduite de « Zone du calque »
  perdait « Suisse » sur une ligne, d'où les deux lignes au plus.

Après la réponse, pas de seconde pièce : fusionner la branche du relief, qui code la bande réduite de « Soleil et vue »
comme une pièce réutilisable, puis la poser dans la mise en page commune (`ToolPanel`, la place `mapPanelPlace` des
panneaux de la carte et le cadre des trois panneaux du bord bas) pour les panneaux retenus.

### 3.14 Huit branches à leur dernier « Code prêt », l'ombre de maintenant dans la pile (0.4.1206)

Demande de la session maître du 2026-12-14 : « Prépare la version d'essai suivante (0.4.1206) par-dessus e9bfd7e9 »,
chaque branche à son commit « Code prêt » dont la CI est verte ; la pente, le relief et la sortie attendus 1 h 30 au
plus, sinon la version se construit sans eux. Puis deux compléments : le relief prêt à `cf5035a0`, avec le raccord du
calque « Ombre du soleil » à faire ici (son rapport, § 37, point 1), et la couverture à son dernier « Code prêt » vert.

**Fusions** (dans cet ordre ; chaque commit nommé et sa CI verte, vérifiés par `gh api …/actions/runs`) :

| Branche | Commit fusionné (« Code prêt ») | Run vert | Commit de fusion | Conflits |
|---|---|---|---|---|
| mise à jour (`eager-fermi`) | `28e7b066` | 683 | `31db18f6` | `version.properties` seul |
| baromètre (`laughing-babbage`) | `7357f44c` (`50dea634` et son rapport : ligne sans baromètre, variante C) | 689 | `85f7eb27` | `MeasureViewModelTest` (notre attente de fermeture gardée), imports de `BarometerRenderTest` (les deux), ligne « Alertes (6 + 5) » de `ui-index.md` (texte de la variante C), journal |
| sans réseau (`sleepy-edison`) | `fae5349d` (`878061a` et son rapport) | 685 | `069c772a` | ligne G12 de `ui-index.md` (les deux : « Partager » retiré, P41.9.3), journal |
| photos (`brave-lamport`) | `e84da100` (`f22213d`) | 695 | `78502dfd` | `Controls.kt` : le `PillButton` identique des deux côtés, gardé une fois ; journal. Cette fusion retire le fichier au nom invalide sous Windows du § 5.1 |
| interface (`amazing-wright`) | `f33c6bd5` (`b47f676` avec la garde `LightBackgroundsTest` et la spec `f3d6aa0`, et son rapport) | 697 | `c41910bc` | journal |
| couverture (`epic-cannon`) | `95d2e200`, puis `5d008f9e`, puis `14702d6a` | 679, 700, 704 | `01b0675e`, `b79925a9`, `c5088908` | voir plus bas |
| sortie (`charming-albattani`) | `60cb988b` (`5c7b89f3`), puis `61ea85b8` (rapport) | 699 | `7a4f6dd4`, `8431c574` | `AndroidAlertNotifier` (numéros 41600 à 41699 et étiquette du baromètre, les deux), `MapScreen` (« Confier ma sortie » et le chemin du retour unique, avec la place des panneaux de la 0.4.1205), `OutingSheets` (boutons du thème de la sortie, dans les enveloppes du mode nuit rouge) |
| relief (`loving-wright`) | `ba70b901` (`cf5035a0`), puis `9100012a` | 696, 703 | `cff595b0`, `4071cbce` | `strings.xml` (les deux : « Réduire le panneau », « Rouvrir le panneau »), `PLAN.md`, journal ; puis `LightBackgroundsTest` (la nôtre) |

- **Couverture** : la session maître demandait son dernier « Code prêt » vert plutôt que `95d2e200` ; la CI de
  `5d008f9e` (run 700) a fini verte avant le build, il est donc fusionné (avec `2df59f78`, « Calculer ici » et
  « Télécharger », et `5cc79269`, mes points 11 et 12). Conflit dans `MapScreen` : la couverture cache la légende sous
  « Réseau affiché » et « Zones affichées » et passe le contrôleur au panneau du réseau ; ces deux changements sont
  reportés dans la place commune des panneaux au-dessus de la barre (0.4.1205), qui ne change pas. Son `desiredStyle`
  (sorti de `MapScreen`, trop long) reçoit aussi le risque, la saison et le négatif du mode nuit rouge que les autres
  branches y avaient mis. `LayerSheet` et `MapsRootPanel` gardent les deux côtés (encart « Calculer ici » sous l'état
  du calque, lignes du risque). Ses deux questions (bord de l'opérateur, barre d'avancement de « Calculer ici ») sont
  chez l'utilisateur : ce qu'elle a codé est gardé. `14702d6a`, venu après (`NetworkNoticeTest` en français,
  « ≈ 5,3 Mo » vérifié mot pour mot, rendus refaits), a fini vert (run 704) avant le build : fusionné aussi
  (`c5088908`), test vert sur la réunion.
- **Relief** : `9100012a`, venu après `cf5035a0`, n'ajoute qu'une copie de `LightBackgroundsTest` identique à celle
  de l'interface, et ses documents ; sa CI (run 703) a fini verte avant le build : fusionné (`4071cbce`), la garde de
  la version d'essai gardée (la même, plus ses deux fonds blancs voulus). Les trois fonds clairs de `ReliefPanel.kt`
  que la garde relevait sont corrigés dans `cf5035a0` (`84d96ec`, `e52ab52`) : la garde n'en relève plus aucun ici.
- **Sortie** : `61ea85b8`, venu après, ne change que son rapport (aperçus de deux questions pour l'utilisateur) :
  fusionné aussi (`8431c574`) ; son code reste `5c7b89f3`.
- **Pente** : pas annoncée prête dans l'heure et demie donnée (jusqu'à 23 h 26 UTC). Ses deux commits de code
  venus après la 0.4.1204, `3de1532a` (run 682 vert : thème sombre et texte à 1,3) et `d3fda030` (run 698 vert :
  champs « Du » et « Au » à la taille de l'aperçu `14-saison`, § 5, point 8), portent bien la ligne « Code prêt pour
  l'essai » de son rapport ; mais la dernière ligne, à `d3fda030` comme à `4253aa9f` (documents seuls : questions 33
  et 34), reste « Question pour l'utilisateur : « Pente 32 » à « Pente 34 » », et les repères d'altitude (§ 5,
  point 10) attendent la réponse à la question 32. Comme demandé, la version se construit sans elle : la pente reste
  à `fd589a10` (0.4.1204). La session maître n'a pas pu être jointe d'ici pour en décider autrement (envoi refusé).
- La bande réduite commune du relief (`PanelFold`, `PanelBand` avec `fold`, dans `PanelParts.kt`) est réunie, sur ses
  panneaux seulement : elle n'est pas étendue aux autres avant la réponse à la question 9.
- « Nouveautés » garde ses quatre lignes et les feuilles restent telles quelles, en attendant les réponses aux
  questions « Version d'essai 5 » à « 9 » ; rien n'est codé de « La carte suit », de l'en-tête de « Traces et
  waypoints » ni des panneaux réduits.

**Défauts de la seule réunion, corrigés ici** :

- `DarkLargeRenderTest` (interface) créait les réglages sans les bulletins de la pente ni le baromètre, devenus
  obligatoires ; `DarkScreensRenderTest` (couverture) donnait la légende par `DataSet` au lieu de `LegendKind`
  (légende commune, 0.4.1201). Les deux suivent les signatures de la version d'essai (`b635534f`).
- **Le calque « Ombre du soleil » de la pile** (rapport du relief, § 37, point 1 ; validé par l'utilisateur : ligne au
  catalogue, groupe « Données ouvertes », P41.4.5, et « Couches 17 : a, l'ombre de maintenant »), `6c9d28c6` :
  - (a) `builtin-sources.aqx` : source `relief-shadow`, « Ombre du soleil », copyright « Mapzen », zooms 8 à 20,
    serveur `toolmap-computed:relief-shadow`. Elle va d'elle-même dans le groupe « Données ouvertes », après le risque
    d'avalanche, avec « Calculée sur le téléphone » en troisième ligne, rien à enregistrer ni à exporter (comme le
    risque). Son lieu d'aperçu est celui du risque (Chamonix), que le test des sources intégrées exige ;
  - (b) `StackToStyle.desired(…, sunQuery)` : ce calque a la source `relief-shadow?sun=…`
    (`ReliefTiles.nowQuery`), recalculée à chaque pas de 5 minutes par `rememberSunQuery`, le minuteur de
    `rememberSunFacts`, avec le soleil vu du centre de la carte au début du pas (pas à chaque déplacement, qui
    redemanderait toutes ses tuiles) ; sans soleil (la nuit) le calque est caché et ne demande rien. Outil « Soleil et
    vue » ouvert, le calque de la pile est caché aussi : l'outil garde sa propre ombre à l'heure du curseur, comme
    avant, et le calque revient à maintenant quand l'outil se ferme. L'heure est lue dans la composition même où le
    calque s'allume (`2fde1926`) : une image durant, la première version prenait l'heure de l'ouverture de la carte,
    et MapLibre pouvait demander pour rien les tuiles d'une ombre périmée ;
  - (c) la légende : `rememberSunFacts(…, missingHere)` reçoit `ReliefTiles.missingAt(lat, lon, zoom)`, relu quand
    une tuile manque d'altitudes ; le zoom est celui des tuiles que demande MapLibre (`ZoomMapping.requestedTileZoom`,
    qui arrondit le zoom de la caméra décalé de la taille des tuiles) plutôt que `floor(zoom)` du § 37 c : c'est celui
    de la tuile d'ombre réellement dessinée sous le centre ;
  - (d) **pas fait** : le favori « Couverture » (P41.12.11) n'est pas encore codé dans la branche de la couverture
    (il n'existe dans aucun fichier de code) ; quand il le sera, il mettra ce calque (§ 5) ;
  - ordre du groupe (`142560f7`) : les deux aperçus validés qui montrent « Données ouvertes » au complet
    (`02-cartes-disponibles-un-groupe` des couches, choix 21 a du 2026-12-12 ; `16-premiere-fois` de la pente) donnent
    d'abord les données (« Réseau mobile », « Zones de quiétude de la faune »), puis les calques calculés sur le
    téléphone (« Risque d'avalanche », « Ombre du soleil ») ; le catalogue mettait le risque et l'ombre en tête, parce
    qu'ils sont dans le fichier des sources intégrées et les données après. `MapCatalog.groups` range maintenant ce
    groupe comme les aperçus ; l'ordre des autres groupes ne change pas ;
  - image de la ligne (`142560f7`) : l'aperçu montre une image de l'ombre ; la vignette demande l'ombre de
    maintenant au lieu d'aperçu (`thumbnailUrl`, même requête que le calque) ; la nuit, pas d'image, comme une carte
    dont la tuile manque. Sans requête, l'intercepteur répondait « malformed sun » et la ligne restait sans image ;
  - zooms : l'aperçu écrit « Zooms 0 à 20 » sous l'ombre, et sa légende dit que la spec du relief ne le disait pas
    encore ; le relief ne dessine l'ombre qu'à partir du zoom 8 (`ReliefTiles.MIN_ZOOM`) et son § 37 a donne
    `z="8-20"` : la ligne dit donc « Zooms 8 à 20 », sans autre écart avec l'aperçu ;
  - garde ajoutée dans `TileInterceptor` : sous un calque fusionné (P26), la tuile de l'ombre ne porte pas son heure ;
    elle n'y dessine rien, plutôt que le risque d'avalanche, que la branche « tuile calculée » dessinait jusque-là pour
    toute source calculée ;
  - tests : `SunLayerStyleTest` (`:core` : source et requête, nouveau pas, caché sans soleil, calque masqué,
    opacité), `SunLayerTilesTest` (`:data` : l'adresse des tuiles du calque est celle de l'outil pour le même soleil,
    même cache ; pas de 5 minutes ; nuit), `MapCatalogTest` (ligne du catalogue), `ThumbnailUrlTest` (image de la
    ligne, rien la nuit), `SunQueryTest` (l'ombre de maintenant dès la première image ; essai à rebours : rouge avec
    la première version, « sun=1594,186 » de 10:03 avant celle de 12:03), `AvailableMapsScreenTest` (la ligne dans
    « Données ouvertes » : « Zooms 8 à 20 », « Calculée sur le téléphone », rien à télécharger, exporter ni copier) ;
    `BuiltinSourcesTest`, `MapCatalogTest` et `DataLayersTest` comptent la nouvelle source et l'ordre du groupe ;
  - limite connue : la vignette de l'ombre passe par les mêmes tuiles d'altitude que l'outil « Soleil et vue ». Hors
    ligne, sans les altitudes de Chamonix, elle compte une tuile manquante ; si l'outil est ouvert à ce moment-là
    (« Cartes disponibles » ouvert par-dessus, ligne de l'ombre à l'écran), il dit « Altitudes manquantes ici :
    enregistrez la zone » pour une tuile qui n'est pas la sienne. La légende du calque n'est pas touchée (elle regarde
    la tuile sous le centre de la carte) ;
  - `docs/specs/ui-index.md` : une ligne pour le groupe « Données ouvertes » de « Cartes disponibles » (`24f0e5eb`) ;
  - comparaison : `img/comparaison-donnees-ouvertes-ombre.png`, l'aperçu validé à gauche, le rendu du code à droite
    (Robolectric, téléphone de 411 dp, sources intégrées et calques de données du test). Mêmes lignes, même ordre,
    mêmes textes, sauf « Zooms 8 à 20 » ; les images des lignes ne sont pas dessinées par le test (aucune tuile), d'où
    l'icône d'attente.
- `LightBackgroundsTest` : ses deux fonds blancs voulus relevés dans la version d'essai, ajoutés à sa liste avec leur
  raison, sans texte ni l'un ni l'autre : l'anneau blanc de la pastille « photos » d'une icône de waypoint
  (`tracks/TracksScreen.kt`) et le point de la page en cours sous la visionneuse (`photos/PhotoViewer.kt`)
  (`04eb42b3`).
- Les deux textes de l'autre choix de la question 1 (`am_group_data_credit`, `am_group_open_data`), inutilisés,
  sont retirés (`04eb42b3`), comme annoncé.

### 3.15 « La carte suit » au texte × 1,3, en clair et en sombre (après la 0.4.1206, sans code)

Demande de la session maître du 2026-12-14, après l'essai de la 0.4.1205 sur l'émulateur : à 1,3, les libellés
« Boussole » et « Explorer » de « Positionnement » sont coupés ; « Dessine l'état actuel à 1,3 et deux ou trois
variantes qui les montrent en entier, en clair et en sombre 1,3, pour la prochaine page de choix. » C'est la question 7
(§ 3.12), dessinée jusque-là en sombre seulement, avec deux variantes.

- État actuel (0.4.1206, le même que la 0.4.1205 et la 0.4.292 publique) : une rangée de quatre boutons
  (`SingleChoiceSegmentedButtonRow` de Material 3, `map/PositionMenu.kt`), marges intérieures de 12 dp de chaque côté
  (celles de Material par défaut) ; à × 1,3, « Bouss… » et « Explor… ».
- Trois variantes, rendues par le code de l'application (Robolectric, téléphone de 411 dp, 2 px par dp), l'état actuel
  à gauche : `img/la-carte-suit-130-clair.png` (thème clair) et `img/la-carte-suit-130-sombre.png` (thème sombre) :
  - A : deux rangées de deux (Libre · Suivi, Boussole · Explorer) quand les quatre mots ne tiennent pas sur une ;
  - B : une rangée, le texte des quatre boutons réduit juste assez pour le plus long (12 sp à × 1,3) ;
  - C (recommandée) : une rangée, marges intérieures de 4 dp au lieu de 12, texte à la taille choisie. À × 1,3,
    « Boussole » prend 156 px des 167 que son bouton lui laisse et tient entier ; dès × 1,4, il ne tient plus :
    deux rangées de deux, comme A.
- À × 1 (l'émulateur, les aperçus validés), A, B et C sont identiques au pixel près au panneau actuel, en clair comme
  en sombre ; à × 2 (`img/la-carte-suit-200-sombre.png`), C est identique à A. À × 1,3, le panneau garde sa hauteur
  avec B et C ; avec A, il grandit d'une rangée (48 dp).
- Rien de codé : les variantes passaient par un essai provisoire de `PositionMenu.kt` et un test provisoire, retirés
  ensuite (`PositionMenu.kt` identique à celui de la branche, vérifié par `cmp`).

### 3.16 Après l'essai de la 0.4.1206 sur l'émulateur : deux remarques (sans code)

Message de la session maître du 2026-12-15 : la 0.4.1206 passe l'essai sur l'émulateur (mise à jour depuis la
0.4.1205 sans aucun geste, décalage mesuré de 0 m, waypoint gardé, `smoke.sh` vert, panneaux au-dessus de la barre en
clair, en sombre et au texte × 1,3, « Ombre du soleil », ordre de « Données ouvertes ») et part sur le Drive pour le
téléphone. Deux remarques.

**Remarque 1 : après la mise à jour, la position en temps réel repasse à « Désactivée »** (le mode Suivi n'est pas
gardé). « Regarde si la 0.4.292 fait de même. Si c'est nouveau, corrige-le. »

- Pas nouveau : la 0.4.292 publique fait de même, par le même code. Rien de corrigé.
- La position allumée et la façon dont la carte la suit ne sont gardées que dans l'état sauvegardé de l'écran
  (`keptLocation`, `rememberSaveable`, `map/MapScreen.kt`, P29.5) : elles passent une activité recréée (le thème sombre
  du système au coucher du soleil, le téléphone tourné), pas un nouveau départ de l'application. Une mise à jour arrête
  l'application et la relance à neuf : la position repart éteinte, comme après un arrêt forcé, un balayage dans les
  applications récentes ou un redémarrage du téléphone. Rien ne l'écrit sur le disque, et aucun réglage ne l'allume au
  démarrage.
- Vérifié : le bloc est le même, ligne pour ligne, dans `origin/main` (0.4.292) et dans la 0.4.1206 (`diff` vide) ; les
  appels qui allument la position sont les mêmes (bouton de la barre et son appui long, « Position en temps réel »,
  « La carte suit », retour de l'état sauvegardé), plus un seul dans la version d'essai : « Activer la position » de
  « Partager ma position » (P41.9.3), sur un geste de l'utilisateur.
- Garder la position allumée d'un lancement à l'autre, ou après une mise à jour seulement, serait une fonction
  nouvelle (le GPS rallumé sans geste au démarrage) : à l'utilisateur de dire s'il la veut. La session maître l'a
  mise sur la page de choix : question 11.

**Remarque 2 : petit écran, texte × 1,3, un panneau de la carte ouvert.** « Sur un écran de 320 dp, texte à 1,3, quand
un panneau est ouvert, la carte n'a plus que la hauteur des pastilles du haut. L'attribution « © OSM · IGN » se dessine
alors sur la pastille de l'échelle, et le bouton « − » la recouvre. […] Dis-moi comment c'est dans la 0.4.1206 et ce
que tu proposes ; un changement visible passe par un aperçu. »

Dans la 0.4.1206 :

- Les cinq panneaux de la carte (« Légende », « Conditions d'affichage », « Zone du calque », « Réseau affiché »,
  « Zones affichées ») s'ouvrent au-dessus de la barre (§ 3.12) et prennent au plus la hauteur des menus de la barre
  (`menuMaxHeight` : la hauteur de l'écran, moins la barre, moins 96 dp). Leur haut peut donc monter, quelle que soit
  la hauteur de l'écran, à 72 dp du haut de l'écran moins la barre de gestes : au niveau des pastilles. Les crédits et
  la colonne + / − de droite montent au-dessus du panneau (règle de P29.10), où que cela les mène : sur les pastilles,
  ou hors de l'écran.
- Rendus par le code de l'application (Robolectric, 2 px par dp, texte × 1,3, barre d'état et barre de gestes de
  24 dp chacune, laissées vides ; position en degrés décimaux, sans pastille du GPS), colonne « Actuel (0.4.1206) » des
  images `img/petit-ecran-*.png` :
  - 320 × 711 dp, « Légende » (476 dp) : elle couvre le bas de l'échelle et « Légende » ; « © OSM · IGN » sur
    l'échelle ; + et − à côté de la position ;
  - 320 × 711 dp, « Conditions d'affichage », et 320 × 568 dp, les deux panneaux : à leur hauteur la plus grande
    (539 et 396 dp), ils couvrent les pastilles jusqu'à la position ; à 568 dp, « + » sort de l'écran, « − » touche le
    haut, les crédits sont sur la position ;
  - 411 × 914 dp : « Légende » (338 dp), « Zone du calque » (440), « Réseau affiché » (518) et « Zones affichées »
    (519) laissent pastilles, crédits et + / − à leur place ; « Conditions d'affichage » (604 dp) pousse
    « © OSM · IGN » contre le bas de « Légende ». Au texte × 1, rien ne se recouvre sur cet écran.
- Aussi visible dans ces rendus, sans lien avec la hauteur : à 320 dp, les trois repères sous la barre d'altitude de
  « Conditions d'affichage » se serrent en une colonne de lettres (§ 5, point 10, pente : trois variantes dessinées,
  question « Pente 32 »).

Proposition (question 10), sans code : pour les cinq panneaux de la carte, une même règle : le panneau ne monte jamais
au-dessus des pastilles du haut et d'une ligne pour les crédits ; il défile à l'intérieur, comme aujourd'hui à sa
hauteur la plus grande. La ligne des crédits reste comptée quand ils s'effacent (4 s après chaque changement de
carte) : le panneau ne bouge pas quand ils reparaissent. Pour + et −, trois variantes :

- A (recommandée) : + et − restent à droite, à côté des pastilles, quand celles-ci leur laissent la largeur (à 320 dp,
  position en degrés décimaux : les pastilles vont jusqu'à 241 dp, les boutons commencent à 264 dp) ; sinon le
  panneau s'arrête plus bas, pour qu'ils tiennent sous les pastilles ;
- B : comme A ; quand les pastilles ne leur laissent pas la largeur, + et − s'effacent tant que le panneau est ouvert
  (le pincement zoome toujours), et le panneau garde sa hauteur ;
- C : + et − toujours sous les pastilles : plus de carte entre les pastilles et le panneau, un panneau plus court.

Hauteur des panneaux (dp), mesurée sur les rendus (texte × 1,3) :

| Écran | Panneau | Actuel | A | B | C |
|---|---|---|---|---|---|
| 320 × 711 | « Légende » | 476, sur les pastilles | 388 | 388 | 313 |
| 320 × 711 | « Conditions d'affichage » | 539, sur les pastilles | 388 | 388 | 313 |
| 320 × 568 | les deux | 396, sur les pastilles | 245 | 245 | 170 |
| 320 × 711, degrés, minutes, secondes | les deux | 476 et 539 | 313 | 388, sans + ni − | 313 |
| 320 × 568, degrés, minutes, secondes | les deux | 396 | 170 | 245, sans + ni − | 170 |
| 411 × 914 | « Conditions d'affichage » | 604 | 591 | 591 | 516 |
| 411 × 914 | « Réseau affiché », « Zones affichées » | 518, 519 | les mêmes | les mêmes | 516 |
| 411 × 914 | « Légende », « Zone du calque » | 338, 440 | les mêmes | les mêmes | les mêmes |

- Images, l'état actuel à gauche : `img/petit-ecran-320x711-legende-clair.png`,
  `img/petit-ecran-320x568-conditions-sombre.png`, `img/petit-ecran-320x568-dms-legende-clair.png` (position en
  degrés, minutes, secondes : la pastille de la position est plus large, A et B y diffèrent) et
  `img/petit-ecran-411x914-conditions-sombre.png`.
- Sur 411 × 914 au texte × 1,3, A et B ne changent que « Conditions d'affichage » (13 dp de moins, les crédits sous
  « Légende ») : les quatre autres panneaux sont identiques au pixel près à l'état actuel, en clair et en sombre ; C
  change aussi « Réseau affiché » et « Zones affichées » (2 dp de moins, qui défilent). Au texte × 1, A et B ne
  changent rien aux cinq panneaux (identiques au pixel près, en clair et en sombre) ; C raccourcit « Conditions
  d'affichage » de 14 dp.
- Hors de la question : les menus de la barre (« Menu », « Cartes », « Traces », « Position ») couvrent la carte de
  leur voile et ne soulèvent rien : inchangés. Les panneaux des outils (« Mesure », le dessin d'une trace ou d'un
  itinéraire, « Soleil et vue », la dernière étape d'« Imprimer à l'échelle ») ont leur propre limite (la hauteur de
  l'écran, moins la barre, moins 140 dp) et soulèvent crédits et + / − de la même façon : sur un petit écran, un
  panneau d'outil haut ferait de même. La même règle leur irait ; pas dessinés, à dire avec la réponse. Avec les menus
  pour gaucher, + et − sont au milieu du bord gauche : un panneau haut les couvre, aujourd'hui comme avec A, B ou C.
- Après la réponse : la limite se calcule dans `MapScreen` à partir du bas des pastilles (`topChromeBottom`, déjà
  mesuré) et de la hauteur d'une ligne de crédits ; pour A et B, de la largeur de ce qui est en haut à la hauteur des
  boutons (pastilles, bandeaux de la cible, du suivi ou du partage, pastille de l'enregistrement) ; puis une capture
  de l'émulateur à côté de ces aperçus.

### 3.17 « Refais la version d'essai » : sept branches avancées (0.4.1207)

Demande de la session maître du 2026-12-15 : « Refais la version d'essai pour le téléphone de l'utilisateur, sans
attendre ses réponses aux questions « Version d'essai 5 à 11 » : garde l'état actuel pour ces points. Prends au moins :
photos des waypoints 211bd89 (essai sur émulateur conforme) ; couverture 1846eb74 (conforme ; 6ae31bad n'ajoute que le
rapport) ; relief d5ed5ea5 et « Sans réseau » dd4a05fe, pas plus loin pour ces deux-là […] ; la correction des
chiffres de la pente 3de1532. Pour les autres branches, garde ce qui est dans 0.4.1206, ou prends leur dernier commit
dont la CI est verte et dont le rapport dit « Code prêt ». »

**Commits réunis** (dans cet ordre, par-dessus `e86be682`, la 0.4.1206 et ses documents ; la CI verte de chaque commit
vérifiée par `gh api …/actions/runs?head_sha=…`) :

| Branche | Dans la 0.4.1206 | Réuni dans la 0.4.1207 | Runs verts | Commit de fusion | Conflits |
|---|---|---|---|---|---|
| mise à jour (`eager-fermi`) | `28e7b066` | `a9d29530` : `9f652a16` (« Rechercher au lancement » à 12 dp de l'interrupteur, au texte × 1,3 aussi) et son rapport | 707, 711, 717 | `951939c3` | `version.properties` |
| baromètre (`laughing-babbage`) | `7357f44c` | `d52e49f6` : rapport seul (essai de `50dea634` conforme), code inchangé | 689 (code) ; `d52e49f6` sans run (`[skip ci]`) | `44480090` | aucun |
| sans réseau (`sleepy-edison`) | `fae5349d` | `dd4a05fe`, pas plus loin : « Position reçue » ouverte en entier, menus et panneaux de la carte fermés derrière elle, carte « Ouvrir par défaut » notée tout de suite, carte placée sur la position même en « Suivi » | 722 | `73992425` | `version.properties`, journal |
| photos (`brave-lamport`) | `e84da100` | `b94e4d3f` : `5a6d9fa2` (sous-titres et puce entiers au texte agrandi, cônes sans erreur quand l'écran est recréé) et `211bd890` (carte lâchée avant sa destruction, feuilles ouvertes en entier, position du récepteur de l'appli d'abord), et le rapport | 710, 720, 721 | `d62a01c3` | voir plus bas |
| couverture (`epic-cannon`) | `14702d6a` | `ed278ea4` : `159c1258` et `1846eb74` (corrections de l'essai : réseau coupé, insécables, crédits, « Calculer ici » après un changement de thème), le rapport `6ae31bad`, puis `498d3374` (le réseau mobile dans « Données » d'« Enregistrer une zone ») et son rapport | 709, 719, 724, 725, 726 | `993fdb7e` | voir plus bas |
| relief (`loving-wright`) | `9100012a` | `d5ed5ea5`, pas plus loin : `ffb676ba` (unités insécables, onglet « Ligne de vue » dans sa marge), aperçus 45 à 47, `d5ed5ea5` (segments de même hauteur, ✓ dégagé, heures de la fiche entières) | 713, 714, 723 | `f6cbd4c1` | `version.properties`, journal |
| pente (`modest-albattani`) | `fd589a10` | `8ecb2bad` : `3de1532a` (chiffres des cases, titres des bandeaux, bornes des barres en thème sombre et au texte × 1,3), `d3fda030` (champs « Du » et « Au » de la saison à la taille de l'aperçu), `4253aa9f` (documents) et `8ecb2bad` (test des cases ; trois façons de masquer le bandeau du risque, dessinées, sans code de l'application) | 682, 698, 705, 715 | `8f3b3983` | `version.properties`, journal |
| interface (`amazing-wright`) | `f33c6bd5` | inchangé | 702 | — | — |
| sortie (`charming-albattani`) | `61ea85b8` (code `5c7b89f3`) | inchangé | 699 | — | — |

- **Au-delà des commits nommés**, comme le permettent « au moins » et la règle des autres branches : la couverture va
  jusqu'à `498d3374` (dernière ligne « Code prêt » de son rapport : « réseau mobile dans « Données » d'« Enregistrer
  une zone » (`498d3374`) ») ; la pente jusqu'à `8ecb2bad` (« Code prêt pour l'essai : P41.1.1 à P41.1.8, P41.2.1 à
  P41.2.4, … », ses questions « Pente 32 » à « 36 » ouvertes) : après `3de1532a`, seul `d3fda030` change
  l'application ; la mise à jour jusqu'à `a9d29530` (« Code prêt pour l'essai : P41.18.7 (`9f652a1`) »). La session
  maître n'a pas encore essayé `498d3374`, `d3fda030` ni `9f652a16` sur l'émulateur.
- **Pas plus loin** : « Sans réseau » s'arrête à `dd4a05fe` (`04630a50`, venu après, n'est que son rapport) et le
  relief à `d5ed5ea5` (`de516a09`, après, n'est que son rapport) : les défauts que la session maître leur a renvoyés
  attendent leurs corrections, à la prochaine version d'essai.
- **Conflits des photos** : la carte du mode nuit rouge (TextureView, un contrôleur par mode, interface) et le lâcher
  de la carte avant sa destruction (photos) passent tous deux par
  `rememberMapViewWithLifecycle(covered, textureMode = redMap, beforeDestroy = controller::detach)` : quand le mode
  change, la vue et le contrôleur d'avant sont lâchés ensemble, avant la destruction de la vue. `AltitudeService` garde
  le capteur du baromètre météo (baromètre) et la dernière position du récepteur de l'appli (photos).
- **Conflits de la couverture** : ses crédits qui ne passent plus sur les pastilles (`ceiling` de `MapBottomChrome`,
  essai du 2026-12-14) sont posés sur l'appel de la version d'essai, où le panneau de la carte soulève aussi les
  crédits (`lift = toolLift + mapPanelLift`, 0.4.1205) ; le reste de ce passage de `MapScreen` est le nôtre (Git
  avait aligné les deux côtés de travers), avec le code de la couverture autour (`mapReady`, zone relue quand la carte
  est prête). `MapsViewModel` et ses tests prennent les deux paramètres : l'effacement d'une zone (photos, P41.15.2)
  et le travail du réseau mobile (couverture).
- **Petit écran (question 10)** : avec la couverture, les crédits ne montent plus sur les pastilles du haut, ils
  s'effacent quand ils y monteraient ; + et − peuvent encore y monter. Les variantes A, B et C restent à choisir, rien
  n'en est codé.
- **Questions 5 à 11** : l'état actuel est gardé, comme demandé : « Nouveautés » à quatre lignes (aucune branche n'en a
  ajouté depuis la 0.4.1206), rien de codé pour « La carte suit », l'en-tête de « Traces et waypoints », les panneaux
  réduits, le petit écran ni la position après une mise à jour.

**Défauts de la seule réunion, corrigés ici** (`9eae61c4`) :

- « Sans réseau » ferme, derrière une position reçue, les menus et panneaux que ferme un plein écran (sa liste est
  celle du `LaunchedEffect(covered)` de sa branche). Dans la version d'essai, un plein écran ferme aussi « Guide », la
  page « Où est quoi » de « Plus » (interface, P41.17.5), ouverte à la place du menu : la position reçue la ferme de
  même.
- Les photos protègent chaque calque de la carte d'un style que MapLibre a vidé (`liveStyle` ; essai du 2026-12-14,
  `PhotoDirectionRecreateTest`). Quatre calques venus d'autres branches lisaient encore le style nu : chiffres des
  massifs (pente), position reçue (sans réseau), antennes (couverture), « Soleil et vue » (relief). Ils prennent la
  même garde ; rien ne change tant que le style est chargé.

### 3.18 Après l'essai de la 0.4.1207 sur l'émulateur : cinq remarques (0.4.1208, 0.4.1209)

Message de la session maître du 2026-12-15 : la 0.4.1207 (`9289ebaf`) est conforme sur tous les écrans essayés (mise
à jour par-dessus la 0.4.1206, `smoke.sh`, carte détruite sans appel tardif, photos, couverture, relief, « Sans
réseau », pente, « Rechercher au lancement », panneaux au-dessus de la barre, garde du style) et part sur le Drive.
L'ANR de 17:06 (dessin en attente du GPU de l'hôte) est rangé côté émulateur. Cinq remarques à trier : pour chacune,
si elle existe dans la 0.4.292 et de quel code elle vient. « Corrige seulement ce qui est commun (carte, caméra,
crédits) et qui ramène l'écran à ce qu'il doit être ; tout changement visible nouveau me revient d'abord pour un
aperçu. »

| Remarque | Dans la 0.4.292 | Code | Suite |
|---|---|---|---|
| 1. La vue par défaut 1 à 2 s pendant une recréation | Oui pour les boîtes et l'échelle (même code) ; pas de pastille « Légende » | Commun : la caméra de la carte (`map/MapController.kt`) ; la pastille (légende, § 3.9) lit la même caméra | **Corrigé** (0.4.1208) |
| 2. Le « 3 » d'un massif 14 dp plus haut après le passage en sombre | Le glissement du centre après une recréation, oui (Dessin, Mesure) ; les chiffres des massifs (pente) et le centre décalé pour « Soleil et vue » (relief), non | Commun (caméra) ; pente pour ce qui reste | Recréation : **corrigé** (0.4.1208) ; ouverture d'un outil : pente (§ 5, point 17) |
| 3. « Réseau affiché » ouvert pendant un changement de thème : carte vide ≈ 5 s, crédits à moitié sous le panneau | Non | Panneau : couverture ; sa place au-dessus de la barre et les crédits au-dessus de lui : version d'essai (0.4.1205) ; plafond des crédits : couverture (0.4.1207) | Pas reproduit, rien de corrigé ; à vérifier (ci-dessous) |
| 4. Pastilles turquoise à 3,85:1 en thème clair | Oui (même code) | Commun : `ValuePill` (`ui/ValueWindow.kt`, P23), couleur d'accent du thème | Déjà posée par la pente (« Pente 34 ») ; changement visible : rien de codé |
| 5. « xml.sax.feature_external_dtd » noté 5 fois | Oui (même code) | Commun : `core/xml/SafeSax.kt` (revue P36) | Du bruit ; choix 1 **codé** (0.4.1209), sur décision de la session maître |

**Remarque 1.** La caméra que lisent les boîtes (`MapController.liveCamera`) partait de `CameraState()`, la vue par
défaut de l'application (46,5 ; 2,5 ; zoom 5, soit 1:10 657 802 sur cet écran), et ne prenait la caméra gardée qu'au
chargement du style de la nouvelle carte (`attach`, puis `setStyle`, puis `moveTo(initial)`), 1 à 2 s après la
recréation. Pendant ce temps, la position, l'échelle, la boussole et la déclinaison montraient la vue par défaut, et la
légende, calculée au zoom de cette caméra (`liveTileZoom`, `DataLegend.sections`), voyait les calques de données
dessinés au zoom 5 : d'où la pastille « Légende ». Même code dans la 0.4.292, sans la pastille. Corrigé : le contrôleur
naît avec la caméra que garde le modèle de vue (`initialCamera = vm.state.value.camera` ; il la garde pendant une
recréation et la relit du disque au lancement), et `attach` la reprend. Dès la première image, tout ce qui lit la
caméra montre la vraie, ce qui suit le centre aussi (le point d'un outil placé au centre ne passe plus par la vue par
défaut). La carte elle-même reste vide jusqu'au chargement de son style, comme dans la 0.4.292. Test :
`MapCameraRecreateTest`.

**Remarque 2.** Oui, la caméra était rendue autrement, pendant 300 ms. Le panneau d'un outil ouvert décale le centre
de la carte au milieu de la place que laissent les boîtes et le panneau (`setCentreInsets`, marge de la caméra) : dans
la 0.4.292 pour Dessin et Mesure, et pour « Soleil et vue » depuis la branche du relief (`3726201a`). Après une
recréation, la nouvelle carte s'ouvrait sur la caméra gardée sans cette marge, puis la recevait une fois prête, par un
glissement de 300 ms (`animateCamera(paddingTo)`), lancé dans la même image que le placement des chiffres des massifs
(`MassifLabels.place` : le point du massif le plus loin de son bord, dans la partie libre de l'écran). Les chiffres
étaient donc placés pour la carte d'avant le glissement, et pas replacés à sa fin : la cible de la caméra ne change
pas, donc ni `state.camera` ni aucune autre de leurs clés. Ils restent décalés de la moitié de l'écart entre la place
prise en bas et celle prise en haut (14 dp plus haut : 28 dp de plus en bas qu'en haut). Corrigé : la marge demandée
avant que la carte soit prête est gardée (`centreInsets`) et donnée à la caméra d'un coup, au chargement du style,
avant la caméra gardée ; l'effet qui la demande n'attend plus `isReady`. La carte revient exactement où elle était,
sans glisser, et les chiffres sont placés pour elle. Dans la 0.4.292, la carte glissait de même après une recréation,
Dessin ou Mesure ouvert ; elle ne glisse plus. Reste à la pente (§ 5, point 17) : le même décalage quand on ouvre ou
ferme le panneau d'un outil, la carte au zoom des chiffres.

**Remarque 3.** Pas reproduit (pas d'émulateur dans la session cloud). Ce que dit le code :

- rien de ce que fait le panneau à une recréation ne travaille sur le fil principal : les faits du réseau
  (`networkFacts`) et l'estimation de l'ARCEP passent par `Dispatchers.IO`, et la zone est relue quand la carte est
  prête. La carte reste vide jusqu'au chargement de son style (remarque 1 : 1 à 2 s), plus longtemps seulement si le
  fil principal ou le dessin est retenu ;
- les crédits suivent le panneau avec une image de retard (sa hauteur passe par `onSizeChanged`, puis
  `mapPanelLift`). À une recréation, le panneau se mesure plusieurs fois dans les premières images : sa hauteur la plus
  grande dépend de la barre et des boîtes, mesurées dans les mêmes images, et ses lignes arrivent avec les faits lus.
  Quand les images se dessinent, ce retard ne se voit pas ; une image figée le garde à l'écran : les crédits à moitié
  sous le bord du panneau aussi longtemps que rien ne se dessine.

Le plus probable : le même gel que l'ANR de 17:06 (le dessin en attente du GPU de l'hôte ; 5 s est aussi le délai de
l'ANR des gestes), la carte et l'écran arrêtés sur la même image. Pour trancher : le logcat de ce moment
(« Skipped … frames », « Davey! », `dumpsys gfxinfo`), ou le même changement de thème plusieurs fois, panneau fermé
puis ouvert. Rien de corrigé : placer les crédits dans la même mise en page que le panneau supprimerait l'image de
retard, mais ce serait changer la disposition du bas de la carte, inutile si le gel vient de l'émulateur. S'il vient
de l'application (fil principal retenu 5 s), la pile du fil principal à ce moment le dira ; la version d'essai le
corrigera si c'est de la réunion.

**Remarque 4.** `ValuePill` (`ui/ValueWindow.kt`, P23) écrit son texte, son crayon et son bord dans la couleur
d'accent du thème (`MaterialTheme.toolMap.accent` : turquoise `#14918C` en clair, `#5CC9C2` en sombre) ; même code dans
la 0.4.292. Elle sert dans « Conditions d'affichage » (zoom, bande, pente, orientation, zone, saison, neige), dans les
réglages de couleur d'un calque (« 100 % », `AdjustSliders.kt`) et dans le partage (`ShareScreen.kt`). La pente l'a
relevé et dessiné : question « Pente 34 » (`docs/previews/p41-pente-zone/questions.md`, image
`rendus/65-pastilles-contraste.png`) : A, telle quelle ; B, texte et crayon `#0B5B57` (7,9:1), bord turquoise
(recommandée par la pente) ; C, tout en `#0B5B57`. Changement visible : rien de codé ; la réponse de l'utilisateur à
« Pente 34 » vaudra pour toute l'application.

**Remarque 5.** Oui, du bruit. `SafeSax.parse` (`core/xml/SafeSax.kt`) demande à l'analyseur trois fonctions de
sécurité ; la troisième, `http://apache.org/xml/features/nonvalidating/load-external-dtd`, n'existe que dans Xerces,
l'analyseur de la JVM des tests. Celui d'Android refuse toute fonction hors de `http://xml.org/sax/features/`
(`SAXNotRecognizedException`) : à chaque lecture (bulletins d'avalanche de la pente, GPX, KML, capacités d'un serveur de
cartes), un problème prévu « xml.sax.feature_external_dtd ». Sur Android, cette fonction ne protège de rien : Expat ne
charge jamais de DTD externe, et la lecture a trois autres gardes (le DOCTYPE vidé ou refusé avant la lecture,
`NoDoctype` dans l'analyseur, un résolveur d'entités qui rend une source vide). Proposition, pour la branche qui tient
ce code (la 0.4.292 l'a déjà) : 1. ne demander cette fonction qu'à l'analyseur qui la connaît (Xerces) : rien ne
change sur la JVM, le bruit s'éteint sur le téléphone (recommandée) ; 2. la retirer, les trois autres gardes suffisent ;
3. laisser tel quel. Rien de codé dans la 0.4.1208 (ni carte, ni caméra, ni crédits).

**0.4.1209, remarque 5, choix 1** (message de la session maître : « prends le choix 1 dans la version d'essai […] C'est
un sujet de journal, invisible pour l'utilisateur : la session maître le décide sans lui poser la question, selon la
règle du projet sur le debug. Ajoute un test qui montre que, sur la JVM, Xerces reçoit toujours la fonction. ») :
`SafeSax.factory()` prépare la fabrique et ne demande `load-external-dtd` qu'à celle de Xerces (`isXerces` : le nom
de sa classe, `com.sun.org.apache.xerces…` sur la JVM, `org.apache.harmony…` sur Android) ; les deux fonctions de SAX
et les trois autres gardes restent, et un refus de Xerces serait encore noté (`catchExpected`, même lieu). Test
`SafeSaxTest` (3) : sur la JVM, la fabrique est celle de Xerces et sa fonction vaut `false` (son défaut est `true`),
sans aucun problème noté ; une fabrique qui ne connaît que les fonctions de SAX, comme celle d'Android, n'est pas
interrogée sur celle de Xerces : la lecture se fait, rien n'est noté ; avec elle, un DOCTYPE qui nomme une DTD est
toujours vidé avant la lecture, et une déclaration d'entité toujours refusée. Code commun de la 0.4.292 : la branche
qui réunira P41 pour la version publique le prendra d'ici.

### 3.19 Relief et pente avancés, « Sans réseau » gardé à `dd4a05fe` (0.4.1210)

Demande de la session maître du 2026-12-15 : « Pour la prochaine version d'essai (0.4.1210), reprends le relief et la
pente, mais pas encore « Sans réseau ». » Le relief `fab1a79` (0.4.631), « conforme à l'essai sur l'émulateur.
Reprends-le. Il apporte la date sans recouvrir les flèches, « › » libre avant « Maintenant », et « 24:00 » qui laisse
la place à l'heure du coucher. » La pente `3fcdf6a` (0.4.446) : « elle y corrige ton point 17 […]. Reprends-le dès que
son rapport le dit prêt, dans la même version si possible. » « Sans réseau » `270d65b` : « ne le reprends pas, il a
trois défauts à l'essai. […] La version d'essai garde dd4a05fe en attendant. »

**Commits réunis** (dans cet ordre, par-dessus `281c318a`, la 0.4.1209 et ses documents ; la CI verte de chaque commit
vérifiée par `gh api …/actions/runs?head_sha=…`) :

| Branche | Dans la 0.4.1209 | Réuni dans la 0.4.1210 | Runs verts | Commit de fusion | Conflits |
|---|---|---|---|---|---|
| relief (`loving-wright`) | `d5ed5ea5` | `75c8ae6b` : `c6a06403` (la date entière à 360 dp au texte × 1,3), `38ea3dfe` (la date ne recouvre plus les flèches, « › » de nouveau libre), `fab1a79a` (sous le curseur, « 24:00 » cède la place à l'heure du coucher), et les rapports `de516a09`, `1543d9c9` et `75c8ae6b` (« Code prêt pour l'essai : P41.4.5, […] (fab1a79) ») | 727, 736 (le run 732 de `38ea3dfe` a été annulé par le push de `fab1a79a`, qui le contient) | `73e21de8` | `version.properties`, journal |
| pente (`modest-albattani`) | `8ecb2bad` | `4ba90699` : `3fcdf6ac` (chiffres des massifs replacés après le glissement du centre, et au-dessus du panneau d'un outil) et `4ba90699` (test instable des favoris corrigé à sa cause) ; rapport § 68 : « Code prêt pour l'essai : […] chiffres des massifs avec le panneau d'un outil » | 740 (le run 738 de `3fcdf6ac` était rouge sur ce test instable) | `2f5a6263` | `MapScreen`, `MapsRootPanel` (imports), `version.properties`, journal |
| sans réseau (`sleepy-edison`) | `dd4a05fe` | inchangé : `270d65b` pas repris | 722 | — | — |
| mise à jour, baromètre, photos, couverture, interface, sortie | `a9d29530`, `d52e49f6`, `b94e4d3f`, `ed278ea4`, `f33c6bd5`, `61ea85b8` | inchangés | — | — | — |

- **Relief.** Son code ne touche que `ReliefPanel` et `ReliefDrawings` (tests `ReliefToolTest`, dont
  `keepsTheDateClearOfItsArrows` et `keepsTheDateClearOfItsArrowsAt411`) : aucun conflit de code. Ses questions restent
  les siennes, rien n'en est codé ici : « Soleil 21 » (titre de la fiche « Soleil ici » au texte × 1,3), « Soleil 22 »
  (heure dorée cachée par le relief, en gris pâle) et la date des mois les plus longs à 360 dp au texte × 1,3 (A, B ou
  C, rapport du relief, § 43).
- **Pente, réunie avec la version d'essai.** Le placement des chiffres des massifs avait deux limites du bas, une par
  côté : `chromeTop` dans la version d'essai (le haut de la barre, ou d'un panneau de la carte posé dessus, 0.4.1205),
  le haut du panneau d'un outil dans la pente. Les deux sont gardées : la partie libre s'arrête à la plus haute des
  deux (`riskNumbersBottom`, appelée avec `chromeTop`), et les clés du placement comptent `chromeTop`, `toolShown`,
  `toolPanelTop` et le compteur des arrêts de la caméra. Ce compteur monte dans `onCameraIdle`, posé dans le
  `key(mapView)` du mode nuit rouge (interface : la carte refaite quand ce mode change), absent de la branche de la
  pente.
- **Pente et 0.4.1208.** Les deux corrections se complètent : la 0.4.1208 rend tout de suite la marge du panneau d'un
  outil à une carte refaite (thème, taille du texte), la pente replace les chiffres à la fin de chaque glissement
  du centre (ouvrir ou fermer Dessin, Mesure ou « Soleil et vue »).
- **« Soleil et vue ».** Le rapport de la pente (§ 67) demande que son panneau, qui n'existe que dans la version
  d'essai, donne aux chiffres la même limite que Dessin et Mesure. C'est déjà le cas : il est posé avec le même
  `toolModifier` (donc `toolPanelTop`), et `reliefUi.active` compte dans `toolShown` et dans le glissement du centre.
  Rien à ajouter.
- **« Sans réseau ».** `270d65b` n'est pas repris. Les trois défauts vus par la session maître à l'essai (point reçu
  cadré 48 dp trop haut avec la carte « Ouvrir par défaut » ; feuille cachée ou plus basse après une recréation ; une
  fois, aucune feuille au premier lien) reviennent à sa session. La version d'essai garde `dd4a05fe` (0.4.1207).
- **Défauts de la seule réunion** : aucun cette fois ; les tests venus des deux branches passent sur la réunion
  (§ 6).

### 3.20 Réponses 7 à 10 codées ; pente, couverture, relief, sortie et photos réunies ; la pastille « Légende » d'un bandeau rangé (0.4.1211)

Demandes de la session maître du 2026-12-15. Les réponses de l'utilisateur à la 9e page (questions 5 à 11, § 4) :
« Code-les fidèlement à tes aperçus, puis montre une capture à côté de l'aperçu validé pour chaque écran changé. »
Puis : « Contenu de la version d'essai 0.4.1211, pour que l'utilisateur ait vite une version à jour sur son
téléphone. 1. Tes réponses Version d'essai 7 à 10, comme prévu (capture à côté de chaque aperçu validé). 2. Réunis
les branches dont le rapport se termine par « Code prêt pour l'essai », après avoir vérifié que la CI de chaque
commit est verte […]. 3. Garde « Sans réseau » à `dd4a05fe` […]. » Et pour la pente : « Dans la version d'essai, la
pastille « Légende » doit donc se montrer quand le bandeau est rangé, même si le risque est le seul calque de données
à l'écran, et rouvrir sa section du risque. Même chose pour le bandeau d'IGN Pentes « selon le bulletin ». Ne change
pas la place de la pastille : la position en haut à droite reste en aperçu. »

**Réponses codées** (`bfb8a649`, aperçus validés le 2026-12-15 ; dans chaque image, l'aperçu validé à gauche, le
rendu du code à droite, à la même taille, par Robolectric) :

| Réponse | Ce qui change | Aperçu et code côte à côte | Écart |
|---|---|---|---|
| 7 C | « La carte suit » (panneau « Positionnement ») : marges intérieures des quatre boutons de 12 à 4 dp ; deux rangées de deux dès que les quatre mots ne tiennent plus sur une (× 1,4 et plus) | `img/comparaison-la-carte-suit-130.png` (clair et sombre, × 1,3), `img/comparaison-la-carte-suit-200-sombre.png` (× 2) | aucun : identiques au pixel près |
| 8 B | Sous-titre de « Traces et waypoints » : une ligne, le texte rapetisse juste ce qu'il faut pour tenir (jamais plus grand que la taille choisie dans Android, « … » sous 6 sp) | `img/comparaison-traces-sous-titre.png` | aucun : identiques au pixel près |
| 9 a | ⌄ dans la bande des douze panneaux, ordre « ? ⌄ ✕ », sur un disque clair (celui de l'aperçu 42 A du relief) ; bande réduite qui dit l'état ; un toucher sur la bande, ou ⌃, la rouvre telle qu'elle était | `img/comparaison-reduire-carte-clair.png`, `img/comparaison-reduire-carte-sombre-130.png` (les cinq panneaux de la carte), `img/comparaison-bandes-clair.png`, `img/comparaison-bandes-sombre-130.png` (les bandes des douze, ouvertes et réduites) | bandes ouvertes : aucun pixel ; réduites, panneaux de la carte : 7 pixels d'anticrénelage en clair × 1, 49 à 52 en sombre × 1,3 (le fond seul) ; « Soleil et vue » : la date garde son année (« mar. 8 déc. 2026 »), sur deux lignes au texte × 1,3 : correction du relief plus récente que l'aperçu (§ 5, point 13) ; « Enregistrer une zone » : chiffres du jeu d'essai (« 5,0 Mo · 252 tuiles » au lieu de « 9,6 Mo · 481 ») |
| 10 A | Les cinq panneaux de la carte ne montent jamais au-dessus des pastilles du haut et d'une ligne pour les crédits ; + et − restent à côté des pastilles s'ils y tiennent, sinon le panneau s'arrête plus bas pour qu'ils tiennent dessous | `img/comparaison-petit-ecran-320.png`, `img/comparaison-petit-ecran-411.png` | aucun : mêmes places que A, hauteurs 388, 245, 170 et 591 dp comme dans l'aperçu |

Ce que la réponse 9 a demandé en plus, sans changement de dessin : le disque autour de ⌄ vaut aussi pour la bande du
relief, qui l'avait déjà ; une étiquette de bande se place avant le chevron (« [étiquette] ⌄ ✕ ») ; les pages
d'« Imprimer à l'échelle » partagent un seul état réduit. La réponse 10 A ne touche que les cinq panneaux de la
carte : la question disait que la même règle irait aux panneaux des outils (« à dire avec la réponse ») ; la réponse
n'en dit rien, ils restent tels quels. Un cas n'était pas dans les aperçus de la question 10 : quand même le panneau
à sa hauteur la plus petite (160 dp) ne laisse pas la place à + et − sous les pastilles, ils s'effacent tant que le
panneau est ouvert. Il arrive avec le bandeau du risque sur un écran de 360 dp : question 14 (§ 4). 5 a, 6 a et
11 a : rien à changer, la version d'essai le faisait déjà (la page « Nouveautés » garde ses quatre lignes).

**Commits réunis** (dans cet ordre, par-dessus `bfb8a649` ; CI verte de chaque commit vérifiée par
`gh api …/actions/runs?head_sha=…`) :

| Branche | Dans la 0.4.1210 | Réuni dans la 0.4.1211 | Runs verts | Commit de fusion | Conflits |
|---|---|---|---|---|---|
| pente (`modest-albattani`) | `4ba90699` | `50e823a7` : `3b73d34e` (Pente 32 b, repères sous les barres ; Pente 34 b, pastille de valeur à texte et crayon foncés en thème clair, commune à l'application) et `50e823a7` (Pente 35 b, ✕ qui range le bandeau du risque et celui d'IGN Pentes selon le bulletin) | 749, 752 | `169b8b75` | `MapScreen`, `DisplayConditionsPanel`, `version.properties`, journal |
| couverture (`epic-cannon`) | `ed278ea4` | `f694642c` : `9a1fe973` (aperçus de Couches 33), `9fd6aac2` (Couches 29 à 33 : mois en vert foncé, bord du bouton de l'opérateur, données introuvables, titres entiers) et son rapport | 734, 746, 751 | `72108572` | `PanelParts`, `version.properties`, journal |
| relief (`loving-wright`) | `75c8ae6b` | `14bb9dcf` : `393729ad` (Soleil 17 à 22 : défilement du temps, « Maintenant » en icône, lettres de l'application, heure dorée en gris foncé) et son rapport (`[skip ci]`) | 748 | `e23a346e` | `PanelParts`, `version.properties`, journal |
| sortie (`charming-albattani`) | `61ea85b8` | `25b18505` : `ab89af89` (Enregistrement 2 A, texte du réglage après une pause ; Demi-tour 26 B, « Retour au départ » dans la feuille pendant le retour) et son rapport (`[skip ci]`) | 742 | `f57eb2cb` | `ui-index.md`, `version.properties`, journal |
| photos (`brave-lamport`) | `b94e4d3f` | `3530c1ea` : `ae2345ab` et `f7ccb2d4` (aperçus de « Aller vers ce point » avec une autre application, dont la variante d, pas codée avant la réponse de l'utilisateur), `0d511478` (Waypoints 24 b, boutons de « Nouveau waypoint » l'un sous l'autre en grand texte) et `3530c1ea` (rapport) | 750 | `ac78c7c2` | `version.properties`, journal |
| sans réseau (`sleepy-edison`) | `dd4a05fe` | inchangé : `e6ac4b6` attend l'essai de la session maître | — | — | — |
| mise à jour, baromètre, interface | `a9d29530`, `d52e49f6`, `f33c6bd5` | inchangés (la mise à jour a depuis `76cd6613`, le test `OperationScreensTest` réparé, et son rapport `b98ab49f` : pas dans la liste de la session maître) | — | — | — |

- **Pente.** `MapScreen` : la pastille « Légende » de la version d'essai et le ✕ de la pente réunis (point suivant).
  `DisplayConditionsPanel` : la version d'essai y avait mis le pli de la réponse 9, la pente ses repères sous les
  barres (`EndsRow`, mise en page sur mesure, et le curseur des barres) ; les deux sont gardés : le panneau réduit
  garde sa bande « nom · conditions » sur deux lignes, le panneau ouvert les repères de la pente. Venus sans conflit :
  le ✕ et ses réglages (`riskBannerHiddenAt`, `slopesBannerHiddenAt`, `BannerHiding` de `:core`), la pastille de
  valeur de la réponse 34 b (`ValuePill`, couleur `accentText` #0B5B57 en thème clair), leurs tests. La ligne grise
  de la source sur trois lignes au texte × 1,3 (question de la pente, que la session maître dit reprise par elle)
  est arrivée dans sa branche à 22:03 UTC (`019f5fad`, « Avertissement du bandeau entier au texte agrandi », que
  son rapport dit prêt ; son run 753 était en cours), après cette réunion : pour la prochaine version d'essai.
- **Couverture.** `PanelParts` : le titre sur deux lignes de Couches 33 a (`titleLines`, seulement dans la bande des
  fiches de « Cartes et calques ») à côté du pli et du ✕ de la réponse 9. Ses tests (`ChoicesCouchesTest`,
  `NetworkNoticeTest`) passent sur la réunion.
- **Relief.** `PanelParts` : le ‖ du défilement du temps (aperçus 45 à 47, variante A : ‖ dans la bande réduite
  pendant que le temps défile) se place avant le chevron, dans l'ordre « ? ⌄ ✕ » de la réponse 9 : « ‖ ⌃ ✕ ».
  `ReliefToolTest` passe sur la réunion. À 360 dp au texte × 1,3, « 30 septembre » reste coupé en attendant la
  réponse Soleil 23 de l'utilisateur (session maître : pas un défaut de la réunion).
- **Sortie, photos** : aucun conflit de code ; la ligne G8 de l'index de l'interface reçoit la phrase de « Retour au
  départ » à côté de ce que les autres branches y avaient ajouté.

**La pastille « Légende » d'un bandeau rangé** (`app/src/main/kotlin/fr/toolmap/avalanche/BannerLegend.kt`, liant
entre la pente et la couverture ; aperçu validé : `docs/previews/p41-pente-zone/ecrans/66-B-range-clair.html`,
« B · Rangé dans la pastille « Légende » ») :
- `putAwayBanner` trouve le bandeau que la carte montrerait (la couche la plus haute de la pile, risque ou IGN Pentes
  selon le bulletin, celle que suit le bandeau) et dit s'il est rangé (`BannerHiding.hidden`, avec le plus haut
  niveau du massif du centre) ; `showsLegendPill` montre la pastille pour un calque sans bandeau, comme avant, ou pour
  un bandeau rangé dont la section est dans la légende ;
- la pastille se montre donc pour un bandeau rangé, même quand le risque est le seul calque de données à l'écran ; la
  toucher ouvre la légende, avec la section du risque (ou d'IGN Pentes) ; les niveaux ne se voient plus sur la
  carte ;
- quand le niveau monte au-dessus de celui du rangement, la pastille n'a plus de raison d'être : le bandeau ressort,
  une fois, et son choix revient à « montré » (comme dans la branche de la pente) ; un bandeau gris (bulletin
  expiré, sans clé, hors saison) n'a pas de ✕ ;
- la règle 19 a ne change pas : le bandeau ne se montre jamais en même temps que la pastille ; avec un autre calque
  de données à l'écran, la pastille reste et la légende garde la section du risque ;
- sa place ne change pas : sous les autres boîtes, à gauche (la place en haut à droite : questions 12 et 13, § 4) ;
- aperçu et code côte à côte : `img/comparaison-bandeau-range-legende.jpg` (l'aperçu 66-B, marqué « Approché :
  carte », et le rendu Robolectric des boîtes et de la pastille de la version d'essai, 411 dp, clair, texte × 1) :
  même place, sous les trois boîtes, même icône, même mot ; la carte de fond et la taille des boîtes de l'aperçu,
  une maquette sur une capture, diffèrent ;
- `BannerLegendTest` (7 tests) : bandeau montré, pas de pastille ; rangé au niveau 3, pastille ; niveau 4 au lieu
  de 3, plus de pastille (le bandeau ressort) ; IGN Pentes et son propre choix ; la couche la plus haute décide ;
  massif gris ou inconnu ; légende sans section, ou avec la couverture seule.

**« Légende » en haut à droite** (« Pente 35 », la deuxième moitié de la réponse : « et mettre legend en haut à
droite pour libérer de l'espace au centre de l'écran ») : aperçu en images, rien de codé. Rendus du code de la
version d'essai (Robolectric), la pastille déplacée seulement dans le rendu, sur un fond de carte tiré des aperçus de
la pente. Chaque image : clair et sombre, texte × 1 et × 1,3, 411 et 360 dp, avec le bandeau du risque et sans
(pastille) ; deux images de plus pour la place qui manque (320 dp, coordonnées en degrés, minutes, secondes sur
360 dp).

| Situation | Aujourd'hui | Proposé |
|---|---|---|
| Carte seule | `img/legende-haut-droite-carte-actuel.jpg` | `img/legende-haut-droite-carte-proposee.jpg` |
| Enregistrement en cours | `img/legende-haut-droite-enregistrement-actuel.jpg` | `img/legende-haut-droite-enregistrement-proposee.jpg` |
| Panneau de la carte ouvert (« Conditions d'affichage », carte tournée : la boussole est là) | `img/legende-haut-droite-panneau-actuel-clair.jpg`, `…-actuel-sombre.jpg` | A : `img/legende-haut-droite-panneau-A-clair.jpg`, `…-A-sombre.jpg` ; B : `img/legende-haut-droite-panneau-B-clair.jpg`, `…-B-sombre.jpg` |
| La pastille ne tient pas à côté des boîtes (320 dp ; degrés, minutes, secondes sur 360 dp × 1,3) | `img/legende-haut-droite-etroit-actuel.jpg` | A : `img/legende-haut-droite-etroit-A.jpg` ; B : `img/legende-haut-droite-etroit-B.jpg` |

Ce que montrent les rendus :
- **Proposé** : la pastille passe au coin en haut à droite, à la hauteur de la première boîte, à 12 dp du bord ; la
  colonne des boîtes ne garde que les boîtes : à gauche, la carte gagne 40 dp au texte × 1 et 44 dp au texte × 1,3
  (la pastille et l'écart sous elle). Elle tient à côté des boîtes sur 411 et 360 dp, au texte × 1 et × 1,3, avec
  la position en degrés décimaux (boîtes de 175,5 dp au texte × 1, 200 dp au texte × 1,3 ; pastille de 114 dp), et
  en degrés, minutes, secondes au texte × 1 (212,5 dp) ;
- **avec un enregistrement** : la pastille d'enregistrement garde son coin, la pastille « Légende » se met dessous,
  alignée à droite ; sur 360 dp au texte × 1,3, la colonne du coin passe tout entière sous les boîtes, à droite,
  comme aujourd'hui la pastille d'enregistrement seule ;
- **sans panneau**, rien d'autre ne bouge : + et −, la boussole et ⇄ restent en bas à droite ;
- **avec le bandeau du risque** (colonnes « bandeau » des images) : les images sont les mêmes dans chaque variante,
  la pastille et le bandeau ne sont jamais à l'écran ensemble (règle 19 a).

Les questions 12 à 15 (§ 4) en viennent ; la 15 vient de la réponse 9 sur les écrans étroits.

### 3.21 Après l'essai de la 0.4.1209 sur l'émulateur : D1, D2, R1, R3 (0.4.1212)

Message de la session maître du 2026-12-15 (essai 17 : `c40633cf`, run 739). La 0.4.1209 est conforme et part sur le
Drive :
- mise à jour par-dessus la 0.4.1207, données gardées ;
- `smoke.sh` vert ;
- la vue par défaut n'apparaît plus pendant une recréation (0 fois sur 18) ;
- plus aucune ligne « feature_external_dtd » ;
- panneaux au-dessus de la barre ;
- ni plantage, ni ANR, ni problème « UNEXPECTED ».

La session maître relève quatre points :

| Point | Vu par la session maître | Code | Suite |
|---|---|---|---|
| D1 | Le « 3 » du Mont-Blanc bouge par rapport à l'épingle après le passage en sombre, puis après la police 1,0 → 1,3 → 1,0 : jusqu'à 7,3 dp (14 dp en 0.4.1207 ; 2 dp au plus attendus) | Chiffres des massifs : pente ; glissement du centre : version d'essai (R1) | Couvert par la pente (`3fcdf6ac`, dans les 0.4.1210 et 0.4.1211) ; plus de glissement après un changement de thème (R1) ; mesure à refaire |
| D2 | Après chaque recréation, les crédits « © OSM · ANFR » à moitié sous le bas de la feuille « Réseau mobile » ouverte (15 fois sur 15) | Version d'essai : la 0.4.1205 pose les panneaux de la carte au-dessus de la barre et y monte les crédits (`e9bfd7e9`, § 3.12). Ce n'est pas le code de la couverture | **Corrigé** (0.4.1212) |
| R1 | Juste après une recréation, le contenu de la carte se dessine jusqu'à 100 dp de sa place, puis y revient en 0,35 s au plus (5 fois sur 7 ; 3 fois sur 6 en 0.4.1207) | Version d'essai : la marge du centre (0.4.1208) attendait la place du panneau d'un outil | **Corrigé** (0.4.1212) |
| R3 | Le lecteur AQX écrit 24 + 24 lignes « prévues » par essai pour deux réglages XML | Commun : code de la 0.4.292, `core/aqx/AqxParser.kt` | **Corrigé** (0.4.1212), comme `feature_external_dtd` (choix 1) |

**D2, les crédits sous « Réseau mobile ».** Rien à transmettre à la couverture : le code vient de la version
d'essai. La feuille est bien le panneau de la couverture, mais pas sa place ni celle des crédits. La 0.4.1205 a
ajouté la hauteur du panneau de la carte (`mapPanelLift`) à celle du panneau d'un outil, qui montait déjà les
crédits dans la 0.4.292. Le plafond des crédits de la couverture (0.4.1207) n'y est pour rien : il efface les
crédits trop hauts, il ne les place pas.

Cause : `MapBottomChrome` recevait la hauteur des panneaux en paramètre, lue à la composition. Cette hauteur arrive
par `onSizeChanged` pendant la mesure, donc elle ne sert qu'à l'image suivante. Dans la première image d'un écran
refait où la feuille est ouverte, ou dans l'image où elle s'ouvre, les crédits sont placés sans elle : 6 dp au-dessus
de son bord bas, derrière elle. On ne les voit que dans son coin arrondi en bas à gauche (28 dp), d'où « à moitié
cachés ». D'ordinaire, l'image suivante les remet en place avant qu'on le voie. Après une recréation, la mise en place
de la nouvelle carte retient le fil principal, et cette image reste à l'écran.

Correction : la hauteur des panneaux, celui d'un outil et celui de la carte, est lue là où les crédits sont placés
(`lift` devient une fonction lue dans le bloc de placement de `MapBottomChrome`). Les panneaux sont mesurés avant ce
placement, dans la même passe : les crédits sont au-dessus d'un panneau dès l'image où il s'ouvre ou change de
hauteur. La colonne des boutons de droite (+, −, boussole), placée avec eux, suit de même. Rien d'autre ne change :
mêmes places, une image plus tôt.

Tests :
- `CreditsAbovePanelTest` (2, nouveau ; Robolectric, horloge arrêtée, un panneau ouvert d'une image à l'autre) :
  - hauteur lue au placement : les crédits sont au-dessus du panneau dès cette image ;
  - hauteur lue à la composition (le témoin) : ils sont dans son bas, de 698 à 714 dp pour un panneau de 420 à
    720 dp ;
- `MapChromeLayoutTest` (13), `PanelsAboveBarRenderTest` (9), `PanelsAboveBarTest` (4), `MapPanelRoomTest` (6) :
  inchangés et verts.

**R1, le contenu de la carte décalé.** C'est bien une marge qui arrive trop tard : celle du panneau d'un outil qui
décale le centre (Dessin, Mesure, « Soleil et vue »).

Cause : ce panneau donne sa place par `onGloballyPositioned` (`toolPanelTop`), lue à la composition suivante, soit
deux images après qu'un écran est refait. Jusque-là, la marge du centre demandée à la caméra (`setCentreInsets`, que
la 0.4.1208 demande avant que la carte soit prête) valait 0. Parfois, le style de la nouvelle carte se charge avant
ces deux images, quand le fil principal, retenu par la mise en place de la carte, les fait passer après. La carte
s'ouvre alors centrée au milieu de l'écran, puis reçoit la marge et glisse en 300 ms (`CENTRE_SHIFT_MILLIS`). Avec
« Soleil et vue », dont le panneau est haut, le glissement va jusqu'à 100 dp. Dans la 0.4.1207, la marge n'était
demandée qu'une fois la carte prête : même glissement.

Correction : la marge d'avant la recréation est gardée (`rememberSaveable`) et donnée à la caméra tant que le
panneau n'est pas mesuré (fonction `centreInsets`). La carte s'ouvre avec elle, sans glisser :
- après un changement de thème, le panneau a la même taille : plus rien ne glisse ;
- après un changement de taille du texte, le panneau change de hauteur : seule la différence glisse, en 300 ms, comme
  quand un panneau change de hauteur sans recréation.

Tests : `CentreInsetsTest` (3, nouveau) et `MapCameraRecreateTest` (3).

**D1, le « 3 » qui bouge.** Dans la 0.4.1209, les chiffres des massifs de la pente (P41.1.7.4.2) n'étaient placés que
quand une de leurs clés changeait, pour la caméra de ce moment. Un glissement du centre (R1) ne change pas la cible de
la caméra (`state.camera`). Placés pendant le glissement, les chiffres n'étaient donc pas replacés à sa fin. Le
décalage mesuré (3,0 dp, puis 7,3 dp) dépend du moment du glissement où ils ont été placés.

La pente l'a corrigé dans `3fcdf6ac` (point 17 du § 5), réuni dans la 0.4.1210 : les chiffres sont replacés à chaque
arrêt de la caméra (`cameraIdles` parmi leurs clés), fin du glissement comprise. La 0.4.1212 retire en plus le
glissement après un changement de thème (R1).

Je ne vois pas d'autre cause. La place des chiffres se calcule dans la partie libre de l'écran, qui redevient la même
après la police 1,0 → 1,3 → 1,0, et chaque arrêt de la caméra les replace. Rien d'autre n'est corrigé ; la mesure est
à refaire sur la 0.4.1212.

**R3, les lignes XML répétées.** `AqxParser` lit les sources de cartes AQX (code commun de la 0.4.292). Il demandait à
la fabrique DOM deux fonctions de SAX, `external-general-entities` et `external-parameter-entities`. Celle d'Android
ne connaît que `namespaces` et `validation`, et refuse les autres (`ParserConfigurationException`) : deux problèmes
prévus à chaque lecture, « aqx.parse.feature_general_entities » et « aqx.parse.feature_parameter_entities ».

Correction, comme pour `feature_external_dtd` (0.4.1209, choix 1) : ces deux fonctions ne sont plus demandées qu'à
Xerces, l'analyseur de la JVM des tests (`SafeSax.isXerces` accepte maintenant une fabrique SAX ou DOM). Un refus de
Xerces serait encore noté, au même lieu. Sur Android, la lecture garde ses gardes : le DOCTYPE et les entités
refusés avant la lecture, et les références d'entités pas développées.

Test `AqxParserFeaturesTest` (3, nouveau) :
- sur la JVM, Xerces reçoit toujours les deux fonctions, à `false`, sans problème noté ;
- une fabrique DOM qui ne connaît que les deux fonctions d'Android n'est interrogée sur rien d'autre : la lecture se
  fait et rien n'est noté ;
- un DOCTYPE et une entité restent refusés.

Avec l'ancien `AqxParser`, ce test échoue sur exactement les deux lieux de l'essai. `SafeSaxTest` (3) et
`AqxParserTest` (17) restent verts.

### 3.22 Pente, mise à jour et « Sans réseau » réunis ; deux défauts de la réunion corrigés (0.4.1213)

Messages de la session maître. Le 2026-12-15, « Contenu de la version d'essai 0.4.1212 » :

> « 1. Reprends « Sans réseau » e6ac4b6 (0.4.829). Essai 18 : ses trois corrections de l'essai 16 fonctionnent, et
> l'échelle d'arrivée est stable pour un même lien (la remarque R2 de l'essai 17 ne se reproduit pas). Deux petits
> défauts sont renvoyés à sa session (point reçu à moitié sous les pastilles à 360 dp avec la carte « Ouvrir par
> défaut », déjà là avant ; contraste du lien de l'exemple d'alerte en thème clair) : ce ne sont pas des régressions.
> 2. Reprends la pente 019f5fad (0.4.450) : la ligne grise de l'avertissement entière sur trois lignes au texte × 1,3
> […]. 3. Reprends la mise à jour 76cd6613 et son rapport b98ab49f (test OperationScreensTest réparé ; rien de
> visible). […] Vérifie la CI verte de chaque commit avant de le réunir, comme d'habitude […]. »

Puis : « Ce que je t'ai demandé dans mon message précédent (« Sans réseau » e6ac4b6, pente 019f5fad, mise à jour
76cd6613 et b98ab49f) va donc dans la 0.4.1213, par-dessus la 0.4.1212. Le reste de ce message vaut tel quel. »

Le 2026-12-16 : « Prends 1dc05e66 à la place de e6ac4b6 si ce run finit vert ; sinon garde e6ac4b6 et dis-le dans ton
rapport. Le reste de la 0.4.1213 ne change pas (pente 019f5fad, mise à jour 76cd6613 et b98ab49f). » Le run 756 de
`1dc05e66` a fini vert à 00:31 UTC, contrôle sur émulateur compris : `1dc05e66` est réuni, et `e6ac4b6a` avec lui,
puisqu'il le contient.

**Commits réunis** (dans cet ordre, par-dessus `41d75ead` ; CI verte de chaque commit vérifiée par
`gh api …/actions/runs?head_sha=…`) :

| Branche | Dans la 0.4.1212 | Réuni dans la 0.4.1213 | Runs verts | Commit de fusion | Conflits |
|---|---|---|---|---|---|
| pente (`modest-albattani`) | `50e823a7` | `019f5fad` : la ligne grise des bandeaux (« … Une pente sans couleur n'est pas sûre. ») n'est plus coupée à deux lignes, comme l'aperçu validé `66-B-ouvert-sombre-13` (`RiskBanner.kt`, `BannerHideTest`) | 753 | `91b2dd78` | `version.properties`, journal |
| mise à jour (`eager-fermi`) | `a9d29530` | `b98ab49f` (rapport, « code prêt pour l'essai »), qui contient `76cd6613` (`OperationScreensTest` : « le rythme des positions sans course entre les deux horloges ») ; rien de visible | 731, 735 | `6fd5ed5d` | `OperationScreensTest` |
| « Sans réseau » (`sleepy-edison`) | `dd4a05fe` | `bee9660e` (rapport § 34) : `bcab17a6` (zoom dans une bande étroite, feuille à pleine hauteur, tuiles égales), `270d65bd` (trace de la feuille dans le logcat, `ToolMapSheet`, rien à l'écran), `1d9524a8` (feuille à pleine hauteur sans annulation, hauteur donnée à la carte, icônes alignées), `e6ac4b6a` (turquoise plus foncé en thème clair, réponse B) | 744 | `1b12232e` | `MainActivity`, `MapController`, `PanelParts`, `ReceivedSheets`, `version.properties`, journal |
| « Sans réseau » | (ligne précédente) | `1dc05e66` : le point reçu jamais sous les pastilles (au milieu de la bande libre dès que 48 dp y tiennent, sinon à droite des pastilles), le lien de l'exemple d'alerte à 4,55:1 en thème clair (#107875), la garde de la feuille qui compte la barre de navigation, la liste recadrée quand les pastilles se posent ; puis son rapport `7b1d100b` (§ 35, `[skip ci]`) | 756 | `eb0fb276`, `c997789f` | `version.properties`, journal |

Les deux tuiles de la feuille « Position reçue » ont maintenant la même hauteur, icônes sur une ligne, comme
`n12-5.png` de « Sans réseau ». Au texte agrandi, le bandeau du risque garde son avertissement entier : il prend une
ligne de plus là où la ligne grise était coupée, et laisse d'autant moins de place au panneau de la carte (question 14,
qui ne change pas).

**Conflits et choix.**

- `OperationScreensTest` (mise à jour) : trois branches ont rendu ce test stable, chacune à sa façon. Deux étaient déjà
  réunies (l'horloge de l'écran avancée d'un coup, `SETTLE_IDLE_MS`, puis une boucle de 3 s en temps réel,
  `SETTLE_WAIT_MS`) ; la mise à jour ajoute `settleViews()` et l'attente d'un état (« Membre 7 has the new rhythm »,
  puis « … is told of the new rhythm »). Les trois sont gardées, dans cet ordre : aucune ne défait les autres.
- « Sans réseau » `bee9660e`, quatre fichiers de code, les deux côtés entiers :
  - `MainActivity` : le tuto guidé (interface), puis la trace de la feuille (`SheetTrace`, « Sans réseau ») ; le thème
    du mode nuit rouge passe toujours à `ToolMapTheme` ;
  - `MapController` : les champs des photos et des antennes, avec `receivedStrong` de « Sans réseau » ;
    `showReceived(geoJson, strong)` sur le style de la carte de la version d'essai (`liveStyle`) ; au rechargement du
    style, les positions reçues puis les antennes ; `fitBoundsBetween` tel que « Sans réseau » l'a réécrit (zoom de
    `MapShift`, fusionné sans conflit) ;
  - `PanelParts` (`ActionTile`) : un seul `modifier`, qui sert aux deux (l'interface y met la place de la tuile pour le
    tuto guidé, « Sans réseau » sa hauteur dans une rangée de tuiles égales), et `alignTop` de « Sans réseau » ;
  - `ReceivedSheets` : la feuille garde l'enveloppe du mode nuit rouge (`fr.toolmap.ui.theme.ModalBottomSheet`) ;
    `SheetState` et `SheetValue` ajoutés pour la garde de la feuille.

**Défaut de la réunion, corrigé (`bfa831bb`) : la feuille « Position reçue » ne s'ouvrait plus.** Après la fusion de
`bee9660e`, neuf des treize tests de la feuille (`ReceivedOverlayTest`, `ReceivedSheetHeightTest`) échouaient : « Asking
for intrinsic measurements of SubcomposeLayout layouts is not supported ». Sur le téléphone, la feuille aurait planté à
son ouverture. Aucune des deux branches ne l'avait seule :

- « Sans réseau » rend ses deux tuiles aussi hautes l'une que l'autre en demandant leur hauteur avant la mise en page
  (`ActionTiles(Modifier.height(IntrinsicSize.Min))`, `1d9524a8`) ;
- l'interface dessine le nom d'une tuile dans un `BoxWithConstraints` pour l'ajuster à sa largeur sans couper un mot
  (`TileLabel`, `edabc4e1`), et un `BoxWithConstraints` ne sait pas donner sa hauteur avant la mise en page.

Correction : le nom se place comme avant (même `BoxWithConstraints`, même style ajusté), dans une mise en page qui
répond aux questions de taille en mesurant le texte dans le style qu'il aura à cette largeur (`TileLabelPolicy`). Rien
ne change à l'écran.

Test `TileLabelIntrinsicTest` (2, nouveau ; Robolectric, 360 dp) : une rangée de tuiles naturelles et la même rangée
sous `IntrinsicSize.Min`, où chaque tuile prend la hauteur de la rangée :
- au texte × 1,3, « Enregistrer comme waypoint » et « Copier les coordonnées » sur deux lignes : les deux tuiles ont la
  hauteur de la plus haute ;
- au texte × 2, sur 160 dp, « Verrouiller » rapetissé pour tenir : la hauteur donnée est celle du texte rapetissé.

Avec l'ancien nom, ce test échoue sur ses deux cas avec la même erreur. Les quatre autres `IntrinsicSize` de
l'application n'ont sous eux ni `BoxWithConstraints` ni autre `SubcomposeLayout` : le défaut ne se reproduit pas
ailleurs. Ce sont les boutons « Mode » de « Réseau affiché », les onglets et la rangée « Viser B ici » de « Soleil et
vue », et « Scanner un code » et « Coller un lien » du partage.

**Défaut de la suite de tests réunie, corrigé dans le test (`7a023ff6`).** Dans `./gradlew check`, un seul test
échouait : « the sheet grown by the distance once open still shows its last row » (`ReceivedSheetHeightTest`, « Sans
réseau », `1d9524a8`). La position revient après l'ouverture de la feuille, et la ligne « … depuis votre position » doit
s'y ajouter. Le test passait en série ciblée et dans les runs de sa branche (744, 756) ; dans la suite complète de
`:app`, il a échoué trois fois sur quatre.

Cause, relevée dans la JVM même où il échoue, par une sonde placée après l'écriture :
- tous les tests de `:app` tournent dans une seule JVM, et Compose y garde un répartiteur statique
  (`AndroidUiDispatcher.Main`) qui transmet les écritures faites hors d'un instantané (`GlobalSnapshotManager`) ;
- un test plus tôt le laisse bloqué : un passage est prévu (`scheduledTrampolineDispatch=true`), mais Robolectric a
  vidé la file du fil principal entre deux tests, et ce passage ne vient jamais (`sent=true`, une tâche en file) ;
- l'écriture du test, `from.value = …`, n'est alors plus transmise. Les deux cas voisins écrivent pendant que la
  feuille s'anime encore, et les images de l'animation appliquent l'écriture. Le cas « once open » écrit quand tout est
  posé : la feuille ne voit jamais la position ;
- le blocage dépend du moment où un test précédent écrit : l'échec n'est pas systématique.

Correction, dans le test seul : la position est écrite dans `Snapshot.withMutableSnapshot`, appliquée aussitôt, sans
passer par ce répartiteur. Rien ne change dans l'application : sur un téléphone, la file du fil principal n'est jamais
vidée ainsi. Vérifié :
- l'état bloqué reproduit dans deux tests jetables, non gardés : avec l'ancienne écriture, la ligne « depuis votre
  position » reste introuvable ; avec la nouvelle, elle est là ;
- avec la correction, toute la suite de `:app` : verte.

Seule la suite réunie montre ce défaut : il est corrigé ici et signalé à « Sans réseau » (§ 5, point 23), dont le test
garde la même fragilité.

### 3.23 Correctif du relief et « Sans réseau » réunis ; l'image de « Ombre du soleil » gardée (0.4.1214)

Messages de la session maître, le 2026-12-16. D'abord :

> « Ne pousse pas de 0.4.1214 avant mon prochain message : elle attendra le correctif du relief.
>
> L'essai 19 de la 0.4.1212 a trouvé un plantage : un manque de mémoire dans ShadowSweep.tile, pendant que ▶ fait
> défiler le temps dans « Soleil et vue d'ici ». Je l'ai renvoyé à la session du relief. Ta 0.4.1213 a le même code du
> relief. […] Ton point 22, les trois turquoises du thème clair, ira à l'utilisateur sur la prochaine page de choix. Ne
> change rien d'ici là. »

Puis :

> « Tu peux faire la 0.4.1214. Le correctif du relief est prêt : 9fd21b52 (0.4.633). C'est la « Lecture de l'heure :
> mémoire bornée pour le calcul des ombres ». Son run 49698846557 est vert, contrôle sur émulateur compris, et son
> rapport est de50e127, § 46. Deux ombres au plus se calculent à la fois. Un appel annulé, ou fait pour une heure que
> la carte n'affiche plus, s'arrête sans rien calculer. Rien de visible ne change.
>
> La 0.4.1214 réunit donc, par-dessus ta 0.4.1213 :
> - le relief 9fd21b52 et son rapport de50e127 ;
> - « Sans réseau » 525b7adb, si son run 759 (49700922846) finit vert ; sinon, garde 1dc05e66 et dis-le dans ton
>   rapport.
>
> Vérifie la CI verte de chaque commit avant de le réunir, comme d'habitude. […] C'est la 0.4.1214 que je passerai sur
> l'émulateur, à la place de la 0.4.1213. »

Le run 759 de `525b7adb` a fini vert à 02:48 UTC, contrôle sur émulateur compris : `525b7adb` est réuni.

**Commits réunis** (dans cet ordre, par-dessus `1dfed7b7` ; CI verte de chaque commit vérifiée par
`gh api …/actions/runs?head_sha=…`) :

| Branche | Dans la 0.4.1213 | Réuni dans la 0.4.1214 | Runs verts | Commit de fusion | Conflits |
|---|---|---|---|---|---|
| relief (`loving-wright`) | `14bb9dcf` | `de50e127` (rapport § 46, `[skip ci]`), qui contient `9fd21b52` : deux ombres au plus se calculent à la fois (`ReliefTiles.SHADOWS_AT_ONCE`) ; une ombre d'une heure que la carte ne montre plus, ou d'un appel annulé, s'arrête sans rien calculer (`ReliefTiles.show`, appelé par `ReliefViewModel`) ; rien de visible | 758 | `f3e50057` | `version.properties`, journal |
| « Sans réseau » (`sleepy-edison`) | `7b1d100b` | `525b7adb` : le cadrage d'une position reçue arrête de nouveau le suivi (`MapController.stopFollowingForFrame`, `FramingFollowTest`) ; son test de la feuille écrit la position revenue dans un instantané, comme `7a023ff6` | 759 | `330e884d` | `version.properties`, journal |

`525b7adb` répond aux points 21 et 23 du § 5. Sa ligne de `ReceivedSheetHeightTest` est celle de `7a023ff6`, import
compris : la fusion la garde une fois.

**Le correctif du relief et le calque « Ombre du soleil » de la pile.** Les deux demandent leurs ombres par la même
adresse (`relief-shadow/{z}/{x}/{y}?sun=…`). Le calque n'est dessiné que l'outil « Soleil et vue » fermé
(`!reliefUi.active`, raccord de la 0.4.1206), et la fermeture de l'outil remet à zéro l'heure que la carte montre
(`tiles.show(null)` dans `close()` et `publish()`, `9fd21b52`) : les ombres de maintenant du calque ne sont jamais
abandonnées. Seule la demande des ombres des tuiles passe par ce calcul (`TileInterceptor`, un seul appel de
`ReliefTiles.shadow`).

**Défaut de la réunion, corrigé (`13f3515e`) : l'image de « Ombre du soleil » abandonnée.** La version d'essai donne
une image au calque « Ombre du soleil » dans « Cartes disponibles » : l'ombre de maintenant là où est la carte
(`142560f7`, aperçu validé `02-cartes-disponibles-un-groupe`). Elle la demande par la même adresse que la carte. Avec
`9fd21b52`, une ombre d'une autre heure que celle que la carte montre est abandonnée (« Superseded »). Or la barre du
bas reste utilisable quand « Soleil et vue » est ouvert, et « Cartes » ne ferme pas l'outil. Outil ouvert sur l'onglet
Soleil à une autre heure (ou pendant ▶), l'image était donc abandonnée, si elle n'avait pas encore été chargée depuis le
démarrage de l'application : la ligne gardait son image d'attente, et `MapThumbnails` ne réessaie qu'au bout d'une
minute. Aucune des deux branches ne l'avait seule : l'image n'existe que dans la version d'essai.

Correction : la demande de l'image porte l'en-tête `ReliefTiles.PICTURE_HEADER` (`thumbnailRequest`,
`MapThumbnails.kt`) ; l'intercepteur le lit et le passe à `ReliefTiles.shadow` (`followsMap = false`) : l'image n'est
jamais abandonnée pour l'heure que la carte montre. Elle reste dans la limite de deux ombres à la fois, et un appel
annulé s'arrête toujours. Les demandes vers les serveurs de tuiles sont construites à neuf (`buildRequest`) :
l'en-tête ne sort pas de l'application. Rien ne change à l'écran.

Tests :
- `ReliefInterceptorTest.thePictureOfTheLayerIsNotGivenUpForTheTimeTheMapShows` (nouveau, `:data`) : la carte montre
  une autre heure ; la même tuile, demandée par la carte, est abandonnée (l'appel échoue), demandée comme image, elle
  est calculée (hors ligne, sans altitudes enregistrées : rien à dessiner, réponse 404). Rouge avant la correction
  (« java.io.IOException: Superseded » sur la demande de l'image), vert après ;
- `ThumbnailUrlTest` (1 nouveau, `:app`) : la demande de l'image de l'ombre porte l'en-tête, celle d'une carte non.

`ReliefTiles.shadow` a donc dans la version d'essai un paramètre de plus que dans la branche du relief : signalé à
la session du relief, pour information (§ 5, point 24).

### 3.24 ⌄ des panneaux : rouverts tels qu'ils étaient (0.4.1215, sans nouvelle réunion)

Message de la session maître, le 2026-12-16 :

> « Essai de la 0.4.1212 sur l'émulateur (run 19) : deux défauts du ⌄ des panneaux (réponse 9 a), à corriger sur ta
> branche pour la prochaine version d'essai.
> 1. « Imprimer à l'échelle » : défilé dans le panneau, replié par ⌄ puis rouvert (par la bande ou par ⌃), il revient
>    en haut. Le défilement est perdu (≈ 50 dp en clair ×1,0, ≈ 125 dp en sombre ×1,3).
> 2. « Enregistrer une zone » : sa partie « Données » dépliée, replié puis rouvert, il revient avec « Données »
>    repliée (panneau plus court de 318 px en clair, de 370 px en sombre).
>
> Attendu (9 a, ton rapport § 3.20) : le panneau rouvert tel qu'il était, même onglet, même défilement, mêmes parties
> dépliées. Les six autres panneaux essayés reviennent bien : Légende, Réseau affiché, Conditions d'affichage, Zones
> affichées, Soleil et vue (bande « Soleil · 08:30 » avec ‖ pendant la lecture), Mesure.
>
> Pour chacun : un test qui échoue avec le code actuel puis passe, la correction, CI verte. Rien de visible ne change
> par rapport à l'aperçu validé : pas d'aperçu. Ne refais pas la version d'essai pour autant : elle attend toujours les
> réponses de la 10e page, et ces corrections y entreront.
>
> Pour information, rien à faire :
> - « La carte suit » passe en deux rangées à 360 dp ×1,3 : c'est la règle (deux rangées dès que les quatre mots ne
>   tiennent plus).
> - D2 a été revu, mais avec le processeur graphique de l'émulateur dégradé : je le remesure sur la 0.4.1214 avant de
>   te l'envoyer.
> - 8 B, 10 A, D1 et R3 sont conformes. »

**La cause, commune aux deux.** Réduit, un panneau ne garde que sa bande : son contenu sort de la composition. Ce que
le contenu retenait lui-même repartait donc de zéro à la réouverture :
- « Imprimer à l'échelle » : son défilement, qui naît dans `BarPanel` (`rememberScrollState`, sous
  `if (showContent)`) ; ses pages « Éléments de la feuille » et « Qualité et marges » de même ;
- « Enregistrer une zone » : « Données » dépliée, que `SaveAreaData` retient lui-même (`rememberSaveable`), sous
  `if (!folded)`. « Cartes » dépliée revenait bien, retenue hors du contenu, mais pas le défilement de ses cartes.

Les six autres panneaux essayés revenaient bien parce que rien n'y avait défilé ou été déplié : leur contenu a le même
motif (son défilement à lui, sous la condition), le défaut y restait caché. C'est un défaut de la réunion : la
réduction des douze panneaux (réponse 9 a, 0.4.1211) posée sur des contenus qui gardent leur propre état. Le motif
`BarPanel(showContent = …)` vient du relief (`e52ab52f`) : pour information au § 5, point 25.

**Correction (`5a638134`).** `FoldableContent(folded) { … }` (`PanelParts.kt`) remplace la condition : le contenu
caché d'un panneau réduit garde ce qu'il retient (défilement, parties dépliées, recherche tapée) dans un
`rememberSaveableStateHolder`, le temps qu'il est caché, et le retrouve à la réouverture. Il n'a pas de mise en page à
lui : le contenu reste posé par la colonne du panneau, `weight` compris. Il sert :
- à `BarPanel`, donc à chaque `ToolPanel` réductible : « Imprimer à l'échelle » et ses deux pages, Mesure, Dessin,
  « Soleil et vue » ;
- aux huit panneaux qui se réduisent eux-mêmes : Légende, Réseau affiché, Zones affichées, Zone du calque, Conditions
  d'affichage, Enregistrer une zone, Effacer une zone, Direction de la photo (rien à garder aujourd'hui, même règle
  pour tous).

L'onglet était déjà retenu hors du contenu (page de l'impression, onglets de « Soleil et vue » et de « Zone du
calque ») : il revenait déjà.

Ce qui ne change pas :
- rien de visible : mêmes écrans, mêmes gestes, aucun texte ; seul l'état retrouvé à la réouverture, comme la réponse
  9 a le demande ;
- un panneau fermé par ✕ puis rouvert repart de zéro, comme avant : seul un panneau resté ouvert, réduit, garde son
  état ;
- seul un geste de l'utilisateur réduit un panneau (⌄ ou la bande), et un menu ou une fenêtre ouverts le bloquent :
  aucun menu ne se rouvre avec le panneau.

Tests : 9 nouveaux, chacun rouge avec le code d'avant, vert après. La liste défile comme sous le doigt (action
« défiler » de l'accessibilité) ; sa position est lue avant la réduction et après la réouverture.

| Test | Panneau | Avec le code d'avant |
|---|---|---|
| `PanelFoldTest` « Imprimer à l'échelle opens again where it was scrolled, by ⌃ as by its band » | Imprimer à l'échelle (défaut 1) | revenu en haut : « expected:<150.0> but was:<0.0> » |
| `SaveAreaPanelTest` « reduced then opened again, Données and Cartes stay unfolded, the maps where they were scrolled » | Enregistrer une zone (défaut 2) | « Données » repliée : sa ligne « Biodiv'Sports · calcul… » absente |
| `PanelFoldTest` « a tool panel opens again where it was scrolled » | `ToolPanel` (Mesure, Dessin, Soleil et vue) | revenu en haut |
| `PanelFoldTest` « the legend opens again where it was scrolled » | Légende | revenu en haut |
| `PanelFoldTest` « Réseau affiché opens again where it was scrolled » | Réseau affiché | revenu en haut |
| `PanelFoldTest` « Zones affichées opens again where it was scrolled » | Zones affichées | revenu en haut |
| `PanelFoldTest` « Conditions d'affichage opens again where it was scrolled » | Conditions d'affichage | revenu en haut |
| `PanelFoldTest` « Zone du calque opens again with the search typed » | Zone du calque | la recherche « ita » perdue |
| `PanelFoldTest` « Effacer une zone opens again with its maps unfolded where they were scrolled » | Effacer une zone | ses cartes revenues en haut |

**Run 764 rouge : un test du relief instable, corrigé dans le test (`d8ee98a1`).** Le premier push (`43b2b1ba`)
a échoué dans `:data`, sur un test que la 0.4.1214 a réuni avec le correctif du relief (`9fd21b52`) :
`ReliefTilesTest.aPlaybackComputesFewShadowsAtOnce`, « java.util.ConcurrentModificationException » dans
`HashMap.merge`. Le compteur de lectures du test (`reads`, un `HashMap`) est rempli par l'échantillonneur, que ce test
appelle depuis deux calculs d'ombre à la fois ; deux écritures simultanées le cassent quand les fils se croisent. Le
code de l'application n'y est pour rien, et la correction du ⌄ non plus (`:app` seul). Le relief a déjà corrigé ce
test dans sa branche (`ea577c65`, pas encore réuni) : la version d'essai reprend ses deux lignes telles quelles
(`ConcurrentHashMap`), sans rien d'autre de ce commit, pour que la prochaine réunion du relief les prenne sans
conflit (fusion à blanc vérifiée). Les sources de test ne comptent pas dans l'empreinte : la version reste 0.4.1215.
Pour information au relief, § 5, point 26.

**Pas une nouvelle version d'essai.** Aucune branche n'est réunie de nouveau : les neuf restent aux commits de la
0.4.1214 (§ 3.23). Le numéro 0.4.1215 vient de l'empreinte des sources : le code change, et la CI refuse des sources
qui ne correspondent pas à `version.properties`. Relevé à 05:40 UTC, pour la prochaine version d'essai, après les
réponses de la 10e page (CI de chaque commit à vérifier avant de le réunir, comme d'habitude) :
- la pente `d9456738` (05:34 UTC) : les chiffres des massifs attachés à la carte quand elle glisse ; fusion à blanc :
  conflits sur le journal et `version.properties` seulement ;
- le relief `ea577c65` (05:39 UTC) : l'ombre gardée jusqu'à ce que celle de l'heure suivante soit prête ; fusion à
  blanc : conflits sur `MapController.kt` (que `525b7adb` de « Sans réseau » change aussi) et `ReliefTiles.kt` (le
  paramètre `followsMap` de `13f3515e`, § 3.23), en plus du journal et de `version.properties` ;
- « Sans réseau » `7d864593` : un rapport (`[skip ci]`).

### 3.25 Nouvelle méthode : les choix par défaut codés ; relief, pente, mise à jour, « Sans réseau », interface, sortie et photos réunis (0.4.1216)

Message de la session maître, le 2026-12-16 :

> « Changement de méthode, demandé par l'utilisateur le 2026-12-16. Ses mots exacts : « Changement du plan de
> travail, arrête de me posé systématiquement des questions pour une version de l'app, code jusqu'à la fin en passant
> par tout les procédés classique jusqu'aux tests par émulateur. Délivre moi une version debuggable avec la liste de
> ce qui a été fait/changer. Je testerai sur mon téléphone et t'indiquerai les changements à faire »
>
> Pour toi, dès maintenant :
> 1. Code tout ce qui reste de tes tâches, jusqu'au bout, sans attendre de réponse de l'utilisateur.
> 2. Chaque question ouverte (dans ton rapport ou sur une page de choix) prend ta recommandation, et tu la codes. Plus
>    de question à l'utilisateur, plus d'aperçu à faire valider avant de coder. Ce qui a déjà été validé reste tel
>    quel.
> 3. Le procédé habituel ne change pas : pour chaque correction, un test qui échoue puis passe ; ./gradlew check vert ;
>    CI verte, contrôle sur émulateur compris ; rapport à jour. Je passe ensuite le tout sur l'émulateur du poste et je
>    te renvoie les défauts.
> 4. Ajoute à la fin de ton rapport une section « Pour l'utilisateur : ce qui a changé » : en français courant, une
>    ligne par chose qu'il verra ou pourra essayer sur son téléphone, sans code. Marque « (choix par défaut) » chaque
>    point décidé par ta recommandation, pour qu'il sache quoi regarder.
> 5. Toujours rien de public : ta branche reste privée, aucune release, aucune donnée publiée sur le dépôt public sans
>    l'accord de l'utilisateur.
> 6. Quand tout est fini, la dernière ligne de ton rapport dit « Code prêt pour l'essai : … ».
>
> Pour la version d'essai en particulier :
> - Tes questions de la 10e page prennent tes recommandations : V1 a (pastille « Légende » au coin en haut à droite,
>   comme dessinée) ; 12 a (+ et − à côté des boîtes, sous la pastille) ; 13 a (pastille sous les boîtes, à droite,
>   quand elle ne tient pas à côté) ; 14 a (garder ainsi : le ✕ du bandeau le range dans la pastille) ; 15 a (le titre
>   rapetisse juste ce qu'il faut pour tenir sur sa ligne). Les trois turquoises du thème clair (ton § 5, point 22) :
>   ta recommandation.
> - Réunis chaque branche dès que son rapport dit « Code prêt pour l'essai » et que sa CI est verte, sans attendre mon
>   signal. Le relief ea577c65 est prêt dès maintenant (rapport § 47). Selon ce rapport, followsMap (ton commit
>   13f3515e) et le test thePictureOfTheLayerIsNotGivenUpForTheTimeTheMapShows n'ont plus d'objet : retire-les en
>   réunissant. Prends la pente (d9456738, 45fd812d) quand son rapport dira « Code prêt », puis les autres sessions à
>   mesure.
> - Quand les neuf fonctions sont prêtes […], construis la version complète, CI verte. Écris ensuite dans ton rapport
>   la liste « Pour l'utilisateur : ce qui a changé depuis la 0.4.1209 », réunie à partir des rapports des sessions,
>   une section par fonction, avec les « (choix par défaut) » […]. La dernière ligne de ton rapport dit alors
>   « Version complète prête pour l'essai : 0.4.… ».
> - Une version intermédiaire que tu veux faire essayer avant : même dernière ligne, avec « Version d'essai … prête ». »

Puis, le même jour :

> « Relief prêt : 7b81899e (0.4.636, CI 49734563605 verte, rapport § 48, « Code prêt pour l'essai »), Soleil 23 A
> codé, plus aucune question ouverte. Selon son rapport, trois raccords se font seulement à la réunion, donc chez toi :
> - P41.4.4 et P41.4.5 : « Ombre du soleil » dans la pile des calques, le catalogue et le favori « Couverture » (ses
>   pièces sont prêtes) ;
> - P41.4.6 : la case « Altitudes (soleil, vue) » cochée aussi avec « Heure de demi-tour » (avec la branche de la
>   sortie) ;
> - P41.5.4 : dépend de P41.12.
> Fais-les en réunissant, avec les tests habituels, et mets-les dans la liste « Pour l'utilisateur ». »

La 0.4.1216 est une version intermédiaire : elle réunit les branches prêtes à 07:45 UTC, avec les choix par défaut et
les raccords. La couverture et « Sans réseau » (radios LoRa) codent encore ce qui leur reste (§ 3.25, « Ce qui
attend »).

**Commits réunis** (dans cet ordre, par-dessus `711f6dc5`, la 0.4.1215 ; CI verte de chaque commit vérifiée par
`gh api …/actions/runs?head_sha=…`) :

| Branche | Avant (0.4.1215) | Réuni dans la 0.4.1216 | Runs verts | Commit de fusion | Conflits |
|---|---|---|---|---|---|
| relief (`loving-wright`) | `de50e127` (`9fd21b52`) | `cf9f9e90` : `ea577c65` (l'ombre gardée jusqu'à la suivante, `ShadowSwap`) et son rapport § 47 (`[skip ci]`) | 762 | `7cbc5bec` | `MapController.kt`, journal, `version.properties` |
| mise à jour (`eager-fermi`) | `b98ab49f` | `c930c11f` : rapport, choix par défaut et « Pour l'utilisateur » (documents seuls) | 767 | `6c0a92be` | `version.properties` |
| « Sans réseau » (`sleepy-edison`) | `525b7adb` | `7d864593` : rapport § 36, « Code prêt pour l'essai » (documents seuls, `[skip ci]`) | 759 (`525b7adb`) | `f8e07b17` | aucun |
| relief (`loving-wright`) | `cf9f9e90` | `0931253c` : `7b81899e` (rangée du jour resserrée, Soleil 23 A) et son rapport § 48 (`[skip ci]`) | 768 | `e0d0613b` | journal, `version.properties` |
| pente (`modest-albattani`) | `019f5fad` | `59b3de28` : `d9456738` (chiffres des massifs attachés à la carte quand elle glisse), `45fd812d` (noms des onglets de « Zone du calque » entiers sur un écran étroit), `59b3de28` (« appliqué tout de suite » sous Dedans \| Dehors quand la place manque) | 763, 772 (le 761 de `d9456738` annulé par le push suivant) | `a1cd7d7b` | `ZoneSheet.kt`, journal, `version.properties` |
| nuit rouge et tuto (`amazing-wright`) | `f33c6bd5` | `eacd3bd9` : `c0c90cc2` (changement de méthode, tout est codé, « Pour l'utilisateur ») et son rapport § 34 (documents seuls) | 769, 774 | `8e9694fa` | journal, `version.properties` |
| sortie (`charming-albattani`) | `25b18505` | `854132a2` : `cbb9c535` (« Suivre cette trace » sur la trace en cours d'enregistrement lance « Retour au départ », plus d'arrivée annoncée au premier point) et son rapport § 43 (`[skip ci]`) | 770 | `ff49bdaa` | journal, `version.properties` |
| photos (`brave-lamport`) | `3530c1ea` | `b19588de` : `78724ced` (« Ouvrir avec » une autre application dans la fiche d'un waypoint, avec le guidage), `49998a9b` (jars de Robolectric par le miroir de Google), `c8a9c847` et `b19588de` (rapport) | 777 (les 771 de `78724ced` rouge et 775 de `49998a9b` annulé : corrigés et remplacés par le 777, qui les contient) | `ebfc7823` | `MapScreen.kt`, `PointApps.kt`, `SearchScreenTest.kt`, `cloud-mirror.init.gradle`, `DECISIONS.md`, `ui-index.md`, journal, `version.properties` |

**Le relief `ea577c65` et `followsMap`.** Avec `ea577c65`, une ombre demandée pour une autre heure que celle que la
carte montre n'est plus abandonnée : `ReliefTiles` n'a plus `show` ni `giveUpIfStale`. Pendant la lecture ▶, la carte
garde l'ombre de l'heure d'avant jusqu'à ce que celle de l'heure suivante soit chargée (`ShadowSwap`, `ReliefLayers`
et `MapController` : deux calques d'ombre, le nouveau chargé à une opacité de 0,01, montré quand la carte est au
repos). L'image de « Ombre du soleil » dans « Cartes disponibles » ne peut donc plus être abandonnée : le paramètre
`followsMap` (`13f3515e`, § 3.23), l'en-tête `ReliefTiles.PICTURE_HEADER`, `thumbnailRequest` et les deux tests qui
les vérifiaient sont retirés (`9569a210`, `git revert` de `13f3515e`, sans conflit). Le run 764 rouge de la 0.4.1215
venait d'un test que `ea577c65` corrigeait déjà ; la version d'essai en avait repris les deux lignes (`d8ee98a1`) :
la fusion les retrouve telles quelles.

Conflit de la fusion du relief (`7cbc5bec`) : `MapController.attach`, où « Sans réseau » (`525b7adb`) pose ses
écouteurs de la carte (les fantômes du cadrage, retirés quand la carte est au repos) et le relief les siens (l'ombre
suivante montrée quand ses tuiles sont chargées). Les quatre écouteurs sont gardés, chacun avec son propre état ;
`revealShadow` lit le style par `liveStyle`, la règle de la version d'essai (une carte refaite pendant la lecture ne
garde pas un style mort).

Conflit de la fusion de la pente (`a1cd7d7b`) : `LayerZoneSheet` (`ZoneSheet.kt`), où la version d'essai a mis le
contenu sous la bande dans `FoldableContent` (⌄, réponse 9 a, § 3.24) et où la pente a remplacé la rangée
Dedans | Dehors écrite sur place par `InsideRow` (`59b3de28`). Le contenu réductible de la version d'essai est gardé,
avec `InsideRow` à la place de l'ancienne rangée ; le reste du contenu est le même des deux côtés.

Conflits de la fusion des photos (`ebfc7823`) :
- `openPoint` (`PointApps.kt`) : les photos y ont mis le guidage (`guide` : Waze et Google Maps avec leur propre
  lien, sans leur entrée `geo:` en double dans la liste du système) ; la version d'essai y avait déjà, de « Sans
  réseau » (P41.10.4), ToolMap retiré des « autres » applications (il ouvre lui-même les liens `geo:`), et de
  l'interface (P41.16) le message dans l'application pendant le rouge (`showMessage`). Les trois sont gardés :
  ToolMap toujours exclu de la liste, avec les applications remplacées par leur lien de guidage ; le message « Aucune
  application… » quand aucune autre application que ToolMap ne sait ouvrir une position. `PointAppsTest` (des photos)
  attendait seulement Google Maps parmi les exclus : il attend maintenant ToolMap puis Google Maps (effet de la
  réunion, pas un défaut) ; son appel de `openPoint` nomme `guide =`, qui n'est plus le septième paramètre ;
- `MapScreen.kt` : l'action « Ouvrir avec » de la fiche d'un waypoint (`onOpenWith`) ajoutée dans l'appel de la
  feuille, que la version d'essai a mis un cran plus loin ;
- `SearchScreenTest` : les deux ajouts (le libellé « Enregistrer comme waypoint… » de la version d'essai, la place et
  le message de « Ouvrir avec » des photos) ;
- `cloud-mirror.init.gradle` : les deux côtés envoient Robolectric au miroir de Google ; celui de la version d'essai,
  déjà vert en CI, est gardé, avec la référence à l'ADR-212 des photos ;
- `DECISIONS.md` (ADR-211 et ADR-212 des photos après ceux de l'interface), `ui-index.md` (lignes G11 à G13, fiche
  d'un waypoint, Recherche et Partage : chaque ajout gardé, mot à mot), journal : les deux côtés.

**Test instable relevé au build local, réparé dans le test** : `ReliefToolTest.viewAndLineOfSight` (relief) a échoué
une fois dans la suite complète de `:app` (ligne 235 : la marque de l'obstacle absente de la carte), jamais seul
(quatre fois de suite, puis trois fois sous charge du processeur). Cause : le test attend la fin du calcul
(`line.computing` faux), mais `ReliefViewModel.computeLine` écrit l'état puis publie la carte (`publish()`) juste
après, et dans ce test le fil principal est `UnconfinedTestDispatcher` : les deux se font sur le fil du calcul, et le
test peut lire la carte entre les deux, encore celle du premier B. Sur le téléphone, l'état et la carte se font l'un
après l'autre sur le fil principal : rien à corriger dans l'application. Le test attend maintenant la carte du
second B (« ab-hidden ») avant de la lire ; § 5, point 28.

**Défaut de la réunion, pas encore corrigé (prochaine version)** : « Ouvrir avec » des fiches (`rememberPointGuide`
des photos : waypoint, membre du groupe, résultat de recherche), sans application de cartes, montre son message
« Aucune application… » par un `Toast`, que le système dessine hors du rouge pendant la nuit rouge ; le point central
le montre dans l'application (P41.16). À corriger dans la version d'essai, avec un test.

**Les choix par défaut de la 10e page** (`2253c32d`, recommandations du § 4 ; rendus du code comparés aux aperçus
dessinés, identiques au pixel sauf le titre des bandes à × 1,3, voir plus bas) :

| Question | Choix par défaut | Ce que fait le code |
|---|---|---|
| V1 et 12 | a | La pastille « Légende » passe au coin en haut à droite, sur la ligne de la première boîte, comme dessinée (`img/legende-haut-droite-carte-proposee.jpg`) ; sous la pastille d'enregistrement quand elle est là, alignée à droite. Un panneau de la carte ouvert, + et − (la boussole, ⇄) restent à côté des boîtes, sous ce qui est au coin (`ChromePlacement.endRoom`) : le panneau perd 42 dp au texte × 1 et 46 dp au texte × 1,3 |
| 13 | a | Quand la pastille ne tient pas à côté des boîtes (320 dp ; degrés, minutes, secondes sur 360 dp au texte × 1,3), elle passe sous elles, à droite, comme la pastille d'enregistrement |
| 14 | a | Rien ne change : le ✕ du bandeau du risque le range dans la pastille « Légende » et rend la place au panneau |
| 15 | a | Le titre d'une bande à ⌄ rapetisse juste ce qu'il faut pour tenir sur sa ligne, jamais plus grand que la taille choisie dans Android ; un titre qui tient garde sa taille |

`MapTopParts` (`MapChromeLayout.kt`) reprend du `MapScreen` la disposition du haut de la carte (boîtes, panneaux,
coin) pour qu'elle se teste avec les vrais composants. Tests nouveaux, rouges avec la disposition d'avant (7 sur 10),
verts après : `LegendCornerTest` (7 : la pastille au coin sur la ligne des boîtes, 411 dp et 360 dp × 1,3 ; sous la
pastille d'enregistrement ; sous les boîtes à droite sur 320 dp et en d° m′ s″ ; + et − sous la pastille, panneau
ouvert ; rien au coin), `BandTitleTest` (3 : « Enregistrer une zone » entier sur 320 dp × 1,3, à plus de 90 % de sa
place, bande de même hauteur ; un titre court garde sa taille ; sans ⌄, « … »).

**Défaut trouvé en comparant le code aux aperçus, corrigé (`03c4bc88`) : le titre qui tient rapetissait un peu.** À
× 1,3, les titres des bandes à ⌄ sortaient environ 1 % plus petits que dans l'aperçu, même quand ils tenaient
(« Conditions d'affichage » sur 411 dp). La réduction de Compose (`TextAutoSize.StepBased`) compte ses pas depuis la
plus petite taille, en pixels ; avec les grandes tailles de texte d'Android 14, mises à l'échelle moins qu'en
proportion, son dernier pas tombe un peu sous la taille choisie. `ShrinkToFit` (`ui/ShrinkToFit.kt`) garde la taille
du style quand le texte tient, sinon descend par pas de 0,25 sp depuis elle, jusqu'à 6 sp (« … » en dessous). Il sert
aussi aux chiffres de « Traces et waypoints » (réponse 8 b), qui tenaient déjà aux tailles essayées. Tests :
`BandTitleTest` « a title that holds keeps the size chosen in Android, whatever the text size » (7 tailles de texte,
de × 0,85 à × 2) rouge avant (× 1,3 : 146,5 px au lieu de 148,5), vert après ; `TopBarSubtitleTest`, la même
vérification pour les chiffres. Rendus refaits : la bande de « Conditions d'affichage » sur 411 dp × 1,3 est de nouveau
identique à l'aperçu.

**Les trois turquoises du thème clair** (§ 5, point 22 ; `e2af12b3`, choix par défaut) : il en reste deux.
- #0B5B57 reste celui du texte des puces choisies, que reprend la pastille de valeur (réponse « Pente 34 » b, validée :
  « texte et crayon foncés ») ;
- le turquoise fort des chiffres blancs sur disque et des liens passe de #107A76 à #107875 (vert −2, bleu −1 : la
  différence ne se voit pas) : 5,30:1 sur blanc, 4,55:1 sur le gris des encadrés ; le lien de l'exemple d'alerte par
  SMS, qui avait son propre turquoise pour ce gris, prend celui du thème ;
- thème sombre inchangé (#5CC9C2).

Test : `TurquoiseTest` (4), rouge avant (4,44:1 sur le gris des encadrés ; le lien d'une autre couleur), vert après.

**Raccords du relief** (message de la session maître, rapport du relief § 48) :
- **P41.4.6, fait (`312d84d0`)** : la ligne « Altitudes (soleil, vue) » d'« Enregistrer une zone » est cochée d'office
  aussi quand « Heure de demi-tour » est allumée (choix 17 A de la sortie : son dernier soleil derrière les crêtes lit
  ces altitudes hors ligne ; spec de la sortie, spec du relief § 9), et reste décochable. Test :
  `MapsViewModelTest` « Altitudes soleil vue is checked too while the turnaround time is on, and can still be
  unchecked », rouge avant (« checked with the turnaround time »), vert après ;
- **P41.4.4 et P41.4.5, déjà faits pour la pile et le catalogue** (0.4.1206, § 3.14 : ligne « Ombre du soleil » au
  catalogue dans « Données ouvertes », l'ombre de maintenant dans la pile au pas de 5 minutes, « Altitudes manquantes
  ici » de la légende, image de la ligne). **Reste le favori « Couverture »** : il n'existe encore dans aucun fichier
  de code (P41.12.11, tâche de la couverture, qui code encore). Quand il arrivera, la version d'essai y mettra
  l'ombre du soleil (source `relief-shadow`), et la pile lui donnera d'elle-même l'ombre de maintenant ;
- **P41.6.8, à faire dans la version d'essai** (relevé en réunissant la sortie) : l'heure de demi-tour sur le dernier
  soleil derrière les crêtes au point d'arrivée. La sortie l'attend du relief (son rapport : « elle demande le calcul
  de l'horizon de la session relief […], sur une autre branche que je ne peux pas fusionner ») ; seule la version
  d'essai réunit les deux. D'ici là, l'heure se calcule sur le coucher du soleil, et la feuille le dit. Prochaine
  version d'essai ;
- **P41.5.4, attend P41.12** : la couverture calcule déjà le réseau sur la brique d'horizon du relief, avec sa propre
  hauteur d'antenne et sa réfraction radio (`RadioHorizon`, `CoverageScan` : chaque calque garde le meilleur écart
  des antennes qui l'atteignent). Le stockage par antenne et le moteur natif sont encore à faire dans sa branche
  (P41.12.4). À la réunion de sa version prête, la version d'essai vérifiera les critères de P41.5.4 (l'union vaut le
  maximum des dégagements ; coût mesuré pour 10 antennes à 20 km) et ajoutera ce qui manque.

**Ce qui attend** (relevé à 07:45 UTC) :
- couverture `49a3f67c` : P41.12.8 (le réseau au point central), en cours ; son rapport ne dit « Code prêt » que pour
  `9fd6aac2`, déjà réuni ;
- « Sans réseau » `fca4a978` : radios LoRa (P41.11.2 à P41.11.6), en cours ; son rapport ne dit « Code prêt » que pour
  `525b7adb`, déjà réuni ;
- baromètre `d52e49f6` : réuni depuis la 0.4.1206, rapport « Code prêt » ; pas encore de liste « Pour l'utilisateur ».

### 3.26 Le dernier soleil pour l'heure de demi-tour ; radio LoRa et couverture réunies (0.4.1217)

La 0.4.1217 est une version intermédiaire, sur la même méthode que la 0.4.1216 (§ 3.25) : les branches prêtes
réunies, les raccords que seule la version d'essai peut faire, un défaut de la réunion corrigé.

**Branches réunies** (relevé à 08:10 UTC ; « Code prêt » du rapport de chaque branche et CI verte de son code) :

| Branche | Avant (0.4.1216) | Réuni dans la 0.4.1217 | Runs verts | Commit de fusion | Conflits |
|---|---|---|---|---|---|
| « Sans réseau » (`claude/sleepy-edison-ss1iyy`) | `7d864593` | `0c8bdefa` (rapport ; code `fca4a978` : radio LoRa MeshCore reliée au partage et ses écrans, P41.11.2 à P41.11.6) | 778 | `ba18ed7e` | manifeste (autorisation de la mise à jour et autorisations Bluetooth gardées toutes) ; service du partage (type de premier plan `location` de la position d'une sortie et `connectedDevice` de la radio gardés ensemble : `foregroundTypes(located, radio = …)`) ; état et modèle du partage (sorties du veilleur et radio) ; textes ; page du partage ; `MeasureViewModelTest` (l'attente de la fermeture de l'outil était déjà là) ; documents des deux côtés |
| couverture (`claude/epic-cannon-mlnbm6`) | `f694642c` | `49c50369` (rapport ; code `f2864ce5` : P41.12.6 fini, P41.12.8, P41.12.10, secteur de rayons de P41.12.3) | 779 (`093b1737`, qui contient `f2864ce5`) ; 782 du rapport en cours | `7f2c6436` | voir plus bas |

Conflits de la couverture :
- `ZoneDownloadWorker` : la version d'essai avait sorti l'appel de `finish` du `try` pour lancer ensuite les bulletins
  des massifs (pente) ; la couverture y avait mis l'étape « Calcul du réseau mobile ». Les deux sont gardés : le
  calcul du réseau suit les tuiles, sous son propre `try` (un arrêt pendant le calcul met la zone en pause, comme
  pendant les tuiles, ce que faisait la branche), puis `finish`, puis les bulletins ;
- `CenterQuickMenu` : la ligne du réseau au point central se place sous la ligne de l'altitude et de la pente
  (« 1844 m · pente 5° S · relief »), comme dans l'aperçu de la couverture (05-point-central-ligne) ; son menu passe
  par l'enveloppe `DropdownMenu` de `ui/theme` (nuit rouge, ADR-221), pas par celui de Material ; `CenterNetworkTest`
  suit la signature réunie du menu (pente, plus de « Partager »), sans rien changer à ce qu'il vérifie ;
- `PanelParts` : la ligne d'alerte des données trop vieilles (`warning`) et les paramètres de la version d'essai
  (`subtitleOneLine`, `switchEnd`, `subtitleColor`, `modifier` du tuto) gardés tous ;
- Stockage : la purge par zone (photos) et les « Données ouvertes » (couverture), dans le modèle et dans ses tests ;
- page et modèle du partage : sorties du veilleur, alerte par SMS, radio LoRa et « Dernière position sans réseau
  (calcul) » gardés tous ; `DownloadScreen` et `DownloadFixture` : « Effacer ses tuiles » et la ligne du réseau.

**Deux cartes au même endroit de la page du partage (choix par défaut).** Sous « Envoyer une alerte au groupe », la
sortie met les blocs « Vous veillez sur … » (spec de la sortie : « sous Envoyer une alerte au groupe », image 22) et
« Sans réseau » la carte « Radio LoRa reliée » (aperçu i1-5). Les deux sont gardés : d'abord les blocs du veilleur,
puis la carte de la radio. Raison : la veille porte sur la sécurité d'une personne et sa place est écrite dans la spec
validée ; la carte de la radio n'existe que si une radio est associée. Autre arrangement possible : la radio d'abord.

**P41.6.8 fait : l'heure de demi-tour prend le dernier soleil derrière les crêtes** (`fe471d46`). La sortie attendait
le calcul d'horizon du relief, que seule la version d'essai réunit (§ 3.25) :
- `ArrivalTerrain` (`:core`, `fr.toolmap.core.sortie`) traduit l'horizon du point d'arrivée en `TerrainSunInfo` pour un
  jour : rien de lu près du point (ni le sol, ni la première bande de 3 km dans aucune direction) : `Missing`, donc le
  coucher du soleil, dit partout (choix 15 A de la sortie) ; sinon le dernier soleil de `TerrainSun.lastDirectSun`, et
  la distance lue (`reachKm`) quand l'horizon n'est pas complet là où passe le soleil (« relief pris en compte
  jusqu'à 12 km ») ;
- `TurnaroundOuting.update` et `preview` prennent `terrainAt`, appelé pour le point d'arrivée et le jour de l'arrivée
  prévue qu'ils calculent déjà (une sortie qui passe minuit vise le soleil du lendemain) ;
- `ArrivalHorizon` (`app`, `navigate`) lit l'horizon (`Horizon.of` sur les tuiles d'altitude, `ReliefSampler` de
  Hilt) une fois par point d'arrivée, hors du fil principal ; le point qui bouge de moins de 100 m (feuille de départ
  qui suit la position) garde le sien. Quand il arrive, l'heure se recalcule aussitôt, sans attendre les 30 s. Tant
  que rien n'est lu, il réessaie au recalcul suivant (30 s, spec de la sortie § 2.3 : « les altitudes arrivent
  pendant la sortie ») ; quand une partie seulement est lue, toutes les 5 minutes (**choix par défaut** : une zone
  enregistrée est plus petite que les 60 km lus, l'horizon n'y est donc jamais complet ; relire ses ≈ 60 tuiles
  toutes les 30 s pendant toute une sortie coûterait de la batterie et remplirait le journal de « tuile
  d'altitude manquante ») ; un horizon lu moins loin que le précédent (réseau perdu) ne le remplace pas ;
- « Aller vers » et sa feuille de départ, et le retour (« Retour au départ »), ont chacun le leur ;
- sans altitudes : `Problems.expected("sortie.limit.relief", …)`, journal seulement, jamais de ticket.

Tests : `ArrivalTerrainTest` (4, `:core` : sans relief, horizon complet, altitudes manquantes au-delà de 12 km à
l'ouest, jour de l'arrivée) ; `TurnaroundReliefTest` (5 : avec le relief, feuille de départ et bande sur le dernier
soleil, horizon lu une seule fois ; sans altitudes ou sans relief, le coucher et `NO_RELIEF` ; jusqu'à 12 km, la
distance dite ; altitudes arrivées pendant la sortie, l'heure change aussitôt ; rien de lu, nouvel essai au recalcul
suivant et pas avant), rouges sans le raccord (3 sur 4 des premiers : « expected LAST_SUN but was SUNSET »), verts
après ; `TurnaroundControllerTest` (4), `TurnaroundOutingTest` (4), `TurnaroundTextsTest` (8) inchangés et verts.

**Défaut de la réunion corrigé : « Ouvrir avec » des fiches en nuit rouge** (`d7cd730f`). `rememberPointGuide()`
(photos) montrait un `Toast` quand aucune application ne sait ouvrir une position ; le système le dessine hors du rouge
(spec du mode nuit rouge § 3.4, où le `Toast` du point central avait été remplacé, pendant le rouge, par le message de
bas d'écran). Pendant le rouge, le message passe maintenant par le bas d'écran de l'écran qui montre la fiche : la
carte (fiche d'un waypoint), la recherche, et la page du partage ou la carte pour la fiche d'un membre
(`LocalScreenMessage`). Hors du rouge, rien ne change (le `Toast`). Test : `SearchScreenTest` « during the red night,
Ouvrir avec without an app says it at the foot of the screen, never in a Toast », rouge avant (un `Toast`), vert
après.

**Message de la session maître sur l'essai de la 0.4.1214 (run 20)** :

> Essai de la 0.4.1214 sur l'émulateur (run 20) : aucun plantage, aucune régression contre la 0.4.1209 ; je la livre à
> l'utilisateur. […] Un point pour toi, D2, réduit mais encore là, mesuré cette fois avec un processeur graphique sain :
> feuille « Réseau mobile » ouverte, après chaque changement de thème (3 fois sur 3), les crédits passent derrière le
> coin bas de la feuille de ≈ 2,6 à 6 s, puis s'effacent avant 10 s (au run 19 : encore là à 15 s). Attendu : au-dessus
> de la feuille dès la première image dessinée. À corriger dans la version complète, avec un test.
> Remarque non reproduite : une fois sur deux essais, en passant en sombre, la carte s'est dessinée ≈ 90 dp plus bas
> pendant au moins 20 s […]. Si tu vois une cause possible dans le recadrage après recréation (R1), note-la dans ton
> rapport.

- **D2, encore** : noté pour la version complète (pas dans la 0.4.1217). À la lecture du code, le placement des
  crédits lit déjà la hauteur des panneaux dans la passe où ils sont mesurés (§ 3.21) ; ce qui reste lu à la
  composition, donc en retard après une recréation : la hauteur de la barre (`barHeight`, pour le bas du panneau),
  le haut des pastilles (`topChromeBottom`, pour le plafond des crédits et la hauteur la plus grande du panneau) et la
  place du panneau (`mapPanelTop`). Le plafond explique sans doute l'effacement avant 10 s ; la place des crédits de
  2,6 à 6 s n'est pas encore expliquée. La correction viendra avec un test qui refait l'écran, panneau du réseau ouvert,
  et regarde la première image.
- **R1, carte ≈ 90 dp plus bas, une piste** : la marge du centre d'avant la recréation (`keptInsets`) est donnée à la
  caméra tant que le panneau de l'outil qui décale le centre n'est pas mesuré (`roomMeasured` faux). Si, après la
  recréation, cet outil reste actif mais que son panneau n'est pas placé (couvert par un panneau de la barre, ou
  ouvert dans un autre état), `toolPanelTop` reste à 0 et la marge d'avant reste appliquée sans fin. Une marge du haut
  de la hauteur des pastilles, sans la marge du bas qui allait avec, ferait justement descendre la carte de quelques
  dizaines de dp. À vérifier avec la version complète : quel outil était ouvert à ce moment.

**Ce qui attend** (relevé à 08:10 UTC) :
- le favori « Couverture » (P41.12.11, spec des calques § 3.7, écran validé le 2026-12-12) : la couverture le laisse
  à la réunion (« À faire après la réunion des branches par la session maître ») ; il demande un ADR qui remplace
  l'ADR-069 sur le nombre de favoris fournis, et le renommage « Couverture » → « Zones enregistrées » de « Hors
  ligne… » (choix 18 a). Prochaine version ;
- P41.5.4 : P41.12.4 est maintenant « Code prêt » dans la couverture ; les critères (l'union vaut le maximum des
  dégagements, coût pour 10 antennes à 20 km) se vérifient dans la prochaine version ;
- pente, relief, sortie, photos, interface, mise à jour, baromètre : rien de nouveau depuis la 0.4.1216.

### 3.27 Favori « Couverture », P41.5.4, D2 bis ; « Sans réseau » réuni (0.4.1218)

**Ce qui est réuni** (relevé à 09:30 UTC) :

| Branche | Avant (0.4.1217) | Réuni dans la 0.4.1218 | Runs verts | Commit de fusion | Conflits |
|---|---|---|---|---|---|
| `claude/sleepy-edison-ss1iyy` (« Sans réseau ») | `0c8bdefa` | `e685b9b6` (rapport : « Code prêt pour l'essai ») | 784 | `60cd3079` | `PanelParts.kt` : le nom des tuiles qui rapetisse pour tenir (version d'essai, `TileLabel`) prend aussi le nombre de lignes de la branche (trois pour « Enregistrer comme waypoint » à la police 2,0) ; journal (les deux) ; `version.properties` (la nôtre) |

Les huit autres branches n'ont rien de nouveau de prêt : la pente `59b3de28` (corrections d9456738 et 45fd812d
comprises), le relief `0931253c`, la couverture `49c50369`, la sortie `854132a2`, les photos `b19588de`, l'interface
`eacd3bd9`, la mise à jour `c930c11f` et le baromètre `d52e49f6` sont déjà dans la 0.4.1217.

**Favori fourni « Couverture »** (P41.12.11, `65c23dee`) : le code que la spec `calques-donnees.md` § 3.7 et
l'ADR-170 (écrit par la session de la couverture, il remplace l'ADR-069 sur le nombre de favoris fournis) laissaient
à la réunion, une fois les calques de la pente et du relief dans l'application.

- `Workspaces.couverture` (id `builtin-couverture`), troisième de `Workspaces.builtin`, après « Rando été » et
  « Rando Hiver ». Pile, du bas vers le haut, dans l'ordre de départ du tableau de la spec : OpenStreetMap, Réseau
  mobile (fusion Produit, comme un calque ajouté du catalogue), Risque d'avalanche, Zones de quiétude de la faune,
  Ombre du soleil. Chaque calque garde ses réglages de départ (rien n'est écrit dans le favori : Auto, opérateur de la
  carte SIM, appels et SMS ; pentes de 30° et plus ; mois en cours, toutes les pratiques, alerte éteinte ; l'ombre de
  maintenant), 100 %, tous les zooms.
- Bulletins réglés : « Rando Hiver » suit le bulletin comme avant ; « Couverture » n'a ni IGN Pentes ni SnowBase Map
  et reste tel qu'il est livré (le risque d'avalanche suit déjà le bulletin par lui-même).
- « Rétablir » ramène les trois favoris fournis (`WorkspaceStore.restoreBuiltins`, inchangé).
- « Hors ligne… » : l'interrupteur des zones enregistrées s'appelle « Zones enregistrées » (sous-titre inchangé) et
  l'aide de « Cartes et calques » dit « Zones enregistrées, les montre sur la carte » (choix 18 a) ; index de
  l'interface (`ui-index.md`, C4 et C8) mis à jour. Une ligne de Nouveautés.
- Tests : `WorkspaceTest` (trois favoris, contenu et ordre de « Couverture », appliqué : cinq calques, le réseau en
  Produit ; rouge sans le favori), `LayerZoomTest` (les sources des favoris sont celles du catalogue, calques de
  données compris), `CouvertureFavoriteTest` (3, nouveau : puce après « Rando Hiver », « 5 cartes · favori fourni »,
  appliqué, « Rétablir (2) » ramène les trois), `MapsRootPanelTest` (« Zones enregistrées », plus de « Couverture » dans
  « Hors ligne… » ; rouge avec l'ancien nom), listes des favoris de `WorkspaceStoreTest` et `FavoriteChangesTest`.
- Vu en passant, rien de visible : deux suppressions de favoris lancées au même instant (sans l'interface, qui n'en
  fait qu'une à la fois) peuvent perdre l'une des deux dans `hidden-builtins.txt` ; le test les fait l'une après
  l'autre. Code d'avant P41 (`WorkspaceStore.delete`), noté ici seulement.

**P41.5.4, le relief pour le réseau mobile** (`84504b9f`) : la couverture calcule le réseau sur la brique d'horizon
du relief (`RadioHorizon`, hauteur du mât et réfraction radio ; `CoverageScan`, meilleur écart des antennes). Les
critères de la tâche du relief sont vérifiés sur la couverture réunie, par un test nouveau, `CoverageUnionTest` :

- l'union de plusieurs antennes vaut, à chaque case et dans chacun des dix calques, le meilleur des antennes seules
  (trois sites, deux crêtes, quatre systèmes ; des cases où les antennes ne disent pas la même chose) ; « Tous les
  réseaux » vaut le meilleur des opérateurs ;
- un mât de 60 m atteint des cases derrière la crête qu'un mât de 5 m n'atteint pas, et n'en perd aucune ;
- coût de 10 antennes à 20 km pour une tuile de 256 × 256 cases (zoom 12) : **273 ms** sur la machine de build (JVM,
  code Kotlin, après une première tuile de mise en route), 65 536 cases atteintes (`core/build/coverage-cost.txt`).
- Résultats gardés par antenne (une ligne de la tâche du relief) : la couverture garde le meilleur par tuile et par
  calque, pas par antenne ; l'union se refait en relisant les antennes, et le stockage reste celui de sa spec (§ 4.4,
  13 Ko par tuile et par calque) (choix par défaut). Rien de visible ne change.

**D2 bis, les crédits derrière « Réseau mobile »** (`07e333e0`) : la cause est trouvée et c'est un défaut de la
version d'essai (le placement des crédits au-dessus des panneaux de la carte, § 3.12 et § 3.21), pas de la couverture.

- Cause : la feuille « Réseau mobile » s'ouvre, puis grandit quand ce qu'elle dit arrive (le réseau au point central,
  l'encart de l'ARCEP), lu hors du fil principal. Sa hauteur, écrite pendant la mesure (`onSizeChanged`), n'atteignait
  le placement des crédits qu'à l'image suivante : la correction de la 0.4.1212 couvrait un panneau qui s'ouvre (le
  bloc des crédits est alors recomposé), pas un panneau ouvert qui grandit. Après un changement de thème, cette image
  suivante attend la mise en place de la nouvelle carte : 2,6 à 6 s, comme mesuré à l'essai. L'effacement avant 10 s
  est celui, ordinaire, des crédits.
- Correction : `Modifier.onHeightForChrome` (`MapChromeLayout.kt`) écrit la hauteur et applique le changement tout de
  suite (`Snapshot.sendApplyNotifications`) : le bloc des crédits est replacé dans la même passe. Il remplace
  `onSizeChanged` pour les quatre hauteurs que lit `lift` : panneau d'un outil, « Conditions d'affichage », « Réseau
  affiché » et « Zones affichées », « Légende ». Mêmes places qu'avant, sans l'image de retard.
- Test : `CreditsAbovePanelTest`, « the credits stand above the panel in the image it grows in » (panneau ouvert de
  300 puis 360 px, horloge arrêtée) : rouge avant (« credits … 398 … under the panel … 360 … »), vert après ; le
  comportement d'avant gardé en témoin. Paquets `map` et `datalayers` : 213 tests, 13 rendus sautés, 0 échec.
- R1 (carte ≈ 90 dp plus bas, non reproduit) : rien de plus que la piste du § 3.26.

**Pour l'utilisateur** : § 7 (« Couverture », « Zones enregistrées », la feuille de la position reçue à la police 2,0,
les crédits au-dessus d'une feuille qui grandit).

**Ce qui attend** :
- le fichier des antennes et les cartes de l'ARCEP, à publier avec l'accord de l'utilisateur (P41.12.2, .7) : sans
  eux, le réseau mobile du favori « Couverture » ne montre rien de calculé ;
- P41.12.9 (calage du mode Calculé), dans la branche de la couverture.

## 4. Questions pour l'utilisateur

La version d'essai n'attend pas les réponses aux questions 1 à 6 : elle suit à chaque fois le choix recommandé. Les
questions 7 à 11 changent un écran ou un comportement qui existe déjà : rien n'en est codé avant la réponse, la version
d'essai garde ceux d'aujourd'hui. Les questions 12 à 15 (2026-12-15) viennent de la place de la pastille « Légende »
(« Pente 35 ») et de la réponse 9 : rien n'en est codé avant la réponse, la version d'essai garde l'état
d'aujourd'hui.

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

Réponse de l'utilisateur (2026-12-14) : « a, deux lignes ». La version d'essai le fait déjà ; les deux textes
inutilisés partiront à la prochaine version d'essai (sans effet visible).

**Question 2 : l'ordre de « Réglages ▸ Alertes ».** Les aperçus du baromètre (`docs/previews/p41-barometre/img/
12-reglages-alertes.png`) et de la sortie (`docs/previews/p41-sortie/img/09a-reglages-coupee.png`) placent chacun leurs
lignes juste sous « Écart toléré ».
1. (recommandé, dans la version d'essai) « Heure de demi-tour » (et « Rentrer avant » quand elle est allumée) d'abord,
   puis « Alerte de chute de pression », « Baisse qui déclenche l'alerte », « Mesurer aussi GPS éteint », puis
   « Vibration » et « Son » : les alertes de la sortie restent près de celles du trajet.
2. Les trois lignes de la pression d'abord, puis « Heure de demi-tour » et « Rentrer avant ».

Réponse de l'utilisateur (2026-12-14) : « a, demi-tour d'abord ». La version d'essai le fait déjà.

**Question 3 : la section du risque d'avalanche dans la légende, sans bulletin valable.** L'aperçu `15-legende` montre
un bulletin valable ; le bandeau gris a son aperçu (`06-sans-bulletin` de la pente), sa section dans la légende n'en a
pas.
1. (recommandé, dans la version d'essai) La section garde le nom du calque, « Risque d'avalanche · Mont-Blanc », avec
   à droite l'action du bandeau gris (« Réessayer », ou « Réglages » sans clé) ; puis la première ligne du bandeau
   (« Bulletin du 7 déc. expiré », « Pas de clé Météo-France », « Pas de bulletin (hors saison) » ou « Pas de bulletin
   valable ») ; l'entrée grise et ses mots, « Pentes de 30° et plus en gris : aucun niveau sans bulletin valable. » ;
   puis sa dernière ligne, en petit (« Connectez-vous pour le mettre à jour. ») : `img/legende-risque-expire.png`.
2. La section prend pour titre celui du bandeau gris (« Bulletin du 7 déc. expiré »), puis l'entrée grise et la
   dernière ligne : comme le bandeau, sans le nom du calque.

Réponse de l'utilisateur (2026-12-14) : « a, nom du calque ». La version d'essai le fait déjà.

**Question 4 : IGN Pentes « selon le bulletin » dans la légende.** Sa section n'a pas d'aperçu ; la réponse « Pente
21 » dit « comme le risque ».
1. (recommandé, dans la version d'essai) Comme le risque : « IGN Pentes · bulletin Mont-Blanc » et « Bulletin », les
   quatre classes de son bandeau, la ligne des opacités, la source (`img/legende-ign-pentes.png`) ; sans bulletin
   valable, pas de section, comme pas de bandeau (la couche garde partout l'opacité de sa fiche).
2. Sans bulletin valable, la section grise que propose la spec de la pente (§ 5.12 : les quatre classes et « Opacité
   30 % partout : aucun bulletin valable » sur fond gris), à montrer d'abord en aperçu, comme le demande la spec.

Réponse de l'utilisateur (2026-12-14) : « a, comme le risque ». La version d'essai le fait déjà.

**Question 5 : les « Nouveautés » de la version d'essai.** Les sessions ont proposé 31 lignes, toutes au 2026-12-14 ;
la page n'en montre que quatre par date, et les cinq dernières dates (règle validée, § 3.11).
1. (recommandé, dans la version d'essai) Quatre lignes au 2026-12-14 : la première de chacune de vos trois priorités
   (risque d'avalanche, conditions d'affichage, pression) et le mode nuit rouge ; les 27 autres restent dans ce rapport.
   À la publication sur `main`, les fonctions sortent en plusieurs fois, quatre lignes par date.
2. Quatre autres lignes, à choisir dans le tableau du § 3.11 (par exemple une par fonction, pour quatre fonctions).
3. Plus de quatre lignes par date (règle du § 3.5 de la spec de la mise à jour et `WhatsNewFileTest` à changer) :
   toutes les lignes des sessions sur la page.

Réponse de l'utilisateur (2026-12-15, 9e page de choix de la session maître) : « a, ces quatre lignes ». La version
d'essai le fait déjà.

**Question 6 : les feuilles qui couvrent tout l'écran** (§ 3.12). La fiche d'un point touché, celles d'une position
reçue, d'une antenne ou d'une zone de quiétude, les feuilles de la sortie, « Ajouter une photo »… s'ouvrent en feuille
d'Android : elles couvrent la barre tant qu'elles sont ouvertes, sans la faire bouger, et se ferment d'un geste vers le
bas ou par Retour.
1. (recommandé, dans la version d'essai) Les laisser ainsi : rien ne passe sous la barre, la feuille passe devant tout
   le temps d'un choix.
2. Les poser elles aussi au-dessus de la barre, comme les panneaux : aperçus à faire d'abord, feuille par feuille.

Réponse de l'utilisateur (2026-12-15) : « a, laisser ainsi ». La version d'essai le fait déjà.

**Question 7 : « La carte suit » quand le texte est plus grand** (panneau « Positionnement », déjà dans la 0.4.292
publique, § 3.12). À l'échelle de police 1,3 de votre téléphone, « Boussole » et « Explorer » se coupent
(« Bouss… », « Explor… ») : `img/la-carte-suit-130-clair.png` (thème clair) et `img/la-carte-suit-130-sombre.png`
(thème sombre), l'état actuel et les trois variantes ; au plus grand texte d'Android (× 2) :
`img/la-carte-suit-200-sombre.png` (C y est identique à A au pixel près). À l'échelle 1 (l'émulateur, les aperçus),
aucune des trois variantes ne change rien : rendus identiques au pixel près au panneau actuel, en clair et en sombre.
1. (recommandé) C : une seule rangée ; les marges intérieures des quatre boutons passent de 12 à 4 dp, les mots
   gardent la taille de texte que vous avez choisie. À × 1,3, les quatre mots tiennent entiers sur la rangée de
   toujours, et le panneau garde sa hauteur. Au-delà (dès × 1,4), deux rangées de deux, comme A.
2. A : la rangée de quatre tant que les quatre mots y tiennent ; sinon deux rangées de deux (Libre ·
   Suivi, Boussole · Explorer), les mots entiers à la taille de texte que vous avez choisie. Le panneau grandit d'une
   rangée (48 dp à × 1,3) seulement quand il le faut, et les mots tiennent jusqu'à × 2.
3. B : une seule rangée ; le texte de ces quatre boutons rapetisse juste ce qu'il faut pour que le plus long tienne,
   le même pour les quatre : à × 1,3, 12 sp au lieu de 14 (un cran plus petit que le reste du panneau) ; à × 2, deux
   fois plus petit que le reste.

Écartées : les mots sur deux lignes (un mot seul ne se coupe qu'en son milieu, « Bous-sole ») ; une icône au-dessus du
mot (quatre icônes nouvelles à dessiner, des boutons plus hauts, et le mot doit tenir quand même dans la largeur). La
même réponse vaudrait pour les trois boutons « Mode » de « Réseau affiché » (§ 5, point 9) ; C n'y est pas encore
mesuré.

Réponse de l'utilisateur (2026-12-15) : « a, deux rangées si besoin ». « a » est le premier choix de la liste, C
(recommandé), qui passe lui aussi à deux rangées de deux quand les quatre mots ne tiennent plus sur une (dès × 1,4) ;
la session maître le range avec les choix recommandés (« Toutes suivent ta recommandation, sauf la 8 »). C est codé
dans la version d'essai suivante (0.4.1211). (La 0.4.1210 demandait une précision, A ou C : elle n'avait pas lieu
d'être, les lettres des réponses suivent l'ordre des choix de la liste.)

**Question 8 : l'en-tête de « Traces et waypoints » quand le texte est plus grand** (§ 3.13 ; bande commune des
écrans, déjà dans la 0.4.292 publique). À l'échelle de police 1,3 de votre téléphone, les nombres sous le titre se
coupent par « … », même « 3 traces · 1 itinéraire · 5 waypoints » de l'aperçu validé (« … 5 waypoin… ») :
`img/traces-sous-titre-130-sombre.png` ; au plus grand texte d'Android (× 2) : `img/traces-sous-titre-200-sombre.png`.
À l'échelle 1, A et B ne changent rien.
1. (recommandé) A : les nombres passent à la ligne entre deux nombres, jamais au milieu d'un nombre (« 156 waypoints »
   reste entier), à la taille de texte que vous avez choisie. La bande grandit d'une ligne (21 dp à × 1,3) seulement
   quand il le faut ; à × 2, trois lignes.
2. B : une seule ligne ; le texte des nombres rapetisse juste ce qu'il faut pour tenir : à × 1,3, 96 % de la taille
   choisie pour la liste courte, 82 % pour la longue ; à × 2, 63 % et 54 %.
3. C : la bande ne garde que le titre, même à × 1 ; les nombres passent en tête de la liste, sur une ligne à eux.

Écartée : abréger (« 156 wpt », « 12 itin. ») : des mots que l'application n'écrit nulle part ailleurs. La réponse ne
vaut que pour cet en-tête : les autres sous-titres d'écran (« Cartes disponibles », « Partage », détail d'une trace,
bulletin complet…) gardent leur « … », sauf si vous l'étendez à eux. Au texte × 2, le titre lui-même se coupe
(« Traces et way… »), aujourd'hui comme avec chacune des trois.

Réponse de l'utilisateur (2026-12-15) : « b, texte plus petit » (B : une seule ligne, le texte des nombres rapetisse
juste ce qu'il faut pour tenir).

**Question 9 : réduire les panneaux sans les fermer** (§ 3.13 ; votre réponse Soleil 16 a, « tous les panneaux »).
Le chevron ⌄ à côté du × replie le panneau sur sa bande, qui dit l'état utile ; ⌃, ou un toucher sur la bande, le
rouvre tel qu'il était ; × le ferme comme aujourd'hui ; tout reste dessiné sur la carte. Douze panneaux laissent voir la
carte (tableau du § 3.13) :

- `img/reduire-carte-clair.png` (clair, × 1) et `img/reduire-carte-sombre-130.png` (sombre, × 1,3) : les cinq
  panneaux de la carte aujourd'hui, puis réduits au-dessus de la barre ;
- `img/reduire-bandes-clair.png` et `img/reduire-bandes-sombre-130.png` : les bandes des douze, ouvertes avec ⌄ et
  réduites avec ⌃ (ce que dit chacune).

1. (recommandé) Les douze, avec les bandes réduites dessinées : les cinq panneaux de la carte, les quatre outils
   au-dessus de la barre (« Soleil et vue », « Mesure », le dessin d'une trace ou d'un itinéraire, la dernière étape
   d'« Imprimer à l'échelle ») et les trois du bord bas, barre cachée (« Enregistrer une zone », « Effacer une zone »,
   « Direction de la photo »).
2. Seulement les neuf au-dessus de la barre : les trois du bord bas restent sans chevron.
3. Les douze, et aussi les menus de la barre et la fiche du bulletin d'un massif, qui se ferment aujourd'hui d'un
   toucher sur la carte : leurs bandes réduites à dessiner d'abord.

Après la réponse : fusion de la branche du relief pour sa pièce réutilisable (aucune seconde pièce), puis le geste dans
la mise en page commune ; une capture de l'émulateur à côté de ces aperçus.

Réponse de l'utilisateur (2026-12-15) : « a, les douze ».

**Question 10 : un petit écran au texte × 1,3, un panneau de la carte ouvert** (§ 3.16 ; remarque de la session
maître après l'essai de la 0.4.1206 : « la carte n'a plus que la hauteur des pastilles du haut », « © OSM · IGN » sur
la pastille de l'échelle, « − » par-dessus). Images, l'état actuel à gauche :
`img/petit-ecran-320x711-legende-clair.png`, `img/petit-ecran-320x568-conditions-sombre.png`,
`img/petit-ecran-320x568-dms-legende-clair.png` (position en degrés, minutes, secondes : pastille plus large) et
`img/petit-ecran-411x914-conditions-sombre.png`. Pour les cinq panneaux de la carte, une même règle : le panneau ne
monte jamais au-dessus des pastilles du haut et d'une ligne pour les crédits ; il défile à l'intérieur.
1. (recommandé) A : + et − restent à droite, à côté des pastilles, quand elles leur laissent la largeur ; sinon le
   panneau s'arrête plus bas, pour qu'ils tiennent sous les pastilles. Rien ne se recouvre, et le panneau garde le
   plus de hauteur possible. Sur un téléphone de 411 × 914 dp au texte × 1,3, seul « Conditions d'affichage » change
   (13 dp de moins) ; au texte × 1, rien.
2. B : comme A ; mais quand les pastilles ne leur laissent pas la largeur, + et − s'effacent tant que le panneau est
   ouvert (le pincement zoome toujours), et le panneau garde sa hauteur.
3. C : + et − toujours sous les pastilles : plus de carte au-dessus du panneau, un panneau plus court (75 dp de moins
   que A, sur un écran de 320 dp comme pour « Conditions d'affichage » sur 411 × 914, où il perd 88 dp en tout).

La même règle irait aux panneaux des outils (« Mesure », dessin, « Soleil et vue », dernière étape d'« Imprimer à
l'échelle »), qui soulèvent crédits et + / − de la même façon : à dire avec la réponse.

Depuis la 0.4.1207, la couverture efface les crédits quand ils monteraient sur les pastilles (sa correction de l'essai
du 2026-12-14, § 3.17) : « © OSM · IGN » ne passe plus sur la pastille de l'échelle ; « − » peut encore y passer. Les
trois variantes ne changent pas.

Réponse de l'utilisateur (2026-12-15) : « a, à côté des pastilles ».

**Question 11 : la position après une mise à jour ou un redémarrage** (§ 3.16, remarque 1 ; numéro et choix posés par
la session maître sur la page de choix, le 2026-12-15). Aujourd'hui, comme dans la 0.4.292 publique, la position en
temps réel repart éteinte quand l'application repart à neuf : après une mise à jour, un arrêt forcé ou un redémarrage
du téléphone.
1. A : comme aujourd'hui : la position repart éteinte, et se rallume d'un geste.
2. B : elle se rallume toute seule, dans le même mode, si elle était allumée à l'arrêt.

Avec B, le GPS se rallume au démarrage sans geste, seulement si la position était allumée à l'arrêt et que
l'autorisation de localisation est toujours donnée.

Réponse de l'utilisateur (2026-12-15) : « a, comme aujourd'hui ». La version d'essai le fait déjà.

**Question 12 (Version d'essai 12) : la pastille « Légende » en haut à droite, un panneau de la carte ouvert : où vont
+ et − ?** (« Pente 35 » : « et mettre legend en haut à droite pour libérer de l'espace au centre de l'écran » ;
§ 3.20.) La pastille passe au coin en haut à droite, à la hauteur de la première boîte ; sans panneau, rien d'autre ne
bouge : `img/legende-haut-droite-carte-actuel.jpg` (aujourd'hui), `img/legende-haut-droite-carte-proposee.jpg`
(proposé) ; avec un enregistrement, la pastille « Légende » se met sous celle de l'enregistrement, qui garde son coin :
`img/legende-haut-droite-enregistrement-actuel.jpg`, `img/legende-haut-droite-enregistrement-proposee.jpg`. Avec un
panneau de la carte ouvert, la réponse 10 A met + et − (et la boussole, ⇄) à côté des pastilles du haut quand elles
leur laissent la largeur : c'est la place que prend la pastille au coin. Images (« Conditions d'affichage » ouvert,
carte tournée pour que la boussole se voie ; clair et sombre, texte × 1 et × 1,3, 411 et 360 dp) :
aujourd'hui `img/legende-haut-droite-panneau-actuel-clair.jpg`, `img/legende-haut-droite-panneau-actuel-sombre.jpg` ;
A `img/legende-haut-droite-panneau-A-clair.jpg`, `img/legende-haut-droite-panneau-A-sombre.jpg` ; B
`img/legende-haut-droite-panneau-B-clair.jpg`, `img/legende-haut-droite-panneau-B-sombre.jpg`.
1. (recommandé) A : + et − restent à côté des boîtes, sous la pastille. Le panneau perd 42 dp au texte × 1 et 46 dp
   au texte × 1,3 : 500 et 496 dp au lieu de 542 sur 411 dp ; 386 et 382 dp au lieu de 428 sur 360 dp.
2. B : + et − passent sous toutes les pastilles, la règle du coin d'aujourd'hui (celle de la pastille
   d'enregistrement) : le panneau perd 116 à 134 dp (426 et 408 dp sur 411 dp ; 312 et 294 dp sur 360 dp).

Choix par défaut (2026-12-16, changement de méthode, § 3.25) : 1, A, avec la pastille au coin (V1 a) ; codé dans la
0.4.1216 (`2253c32d`).

Avec le bandeau du risque à l'écran, la pastille n'y est pas (règle 19 a) : A et B ne changent rien, voir la question 14.

**Question 13 : quand la pastille « Légende » ne tient pas à côté des boîtes.** Elle tient à côté sur 411 et 360 dp,
au texte × 1 et × 1,3, avec la position en degrés décimaux, et en degrés, minutes, secondes (d° m′ s″) au texte × 1.
Elle ne tient pas sur 320 dp (175,5 + 8 + 114 dp > 296), ni en d° m′ s″ sur 360 dp au texte × 1,3 (boîtes de 263 dp).
Images : aujourd'hui `img/legende-haut-droite-etroit-actuel.jpg`, A `img/legende-haut-droite-etroit-A.jpg`, B
`img/legende-haut-droite-etroit-B.jpg`.
1. (recommandé) A : sous les boîtes, à droite, comme la pastille d'enregistrement quand elle ne tient pas à côté : la
   pastille reste du côté droit, et le centre de la carte reste libre sous les boîtes.
2. B : sous les boîtes, à gauche, comme aujourd'hui.

Choix par défaut (2026-12-16, § 3.25) : 1, A ; codé dans la 0.4.1216 (`2253c32d`).

**Question 14 : le bandeau du risque et un panneau de la carte ouverts ensemble.** Sur un écran de 360 × 800 dp,
quand le bandeau du risque est à l'écran (pas rangé) et qu'un panneau de la carte s'ouvre (« Conditions
d'affichage »), la règle de la réponse 10 A (« rien ne se recouvre ») compte le bandeau avec les pastilles du haut :
le panneau prend sa hauteur la plus petite, 160 dp (contre 428 dp sans le bandeau), et + et − (avec la boussole et
⇄) s'effacent tant que le panneau est ouvert (le pincement zoome toujours). Sur 411 dp, le panneau garde 291 dp au
texte × 1, 194 dp au texte × 1,3, et + et − restent. Les aperçus de la question 10 n'avaient pas de bandeau ; c'est ce
que fait la version d'essai aujourd'hui. Images : colonnes « bandeau du risque » de
`img/legende-haut-droite-panneau-actuel-clair.jpg` et `img/legende-haut-droite-panneau-actuel-sombre.jpg`.
1. (recommandé) Garder ainsi : le ✕ du bandeau (votre réponse Pente 35 b) le range dans la pastille « Légende » et
   rend la place au panneau (428 dp sur 360 dp).
2. Le bandeau s'efface tant qu'un panneau de la carte est ouvert, et revient quand le panneau se ferme ou se réduit :
   les niveaux ne se voient plus pendant ce temps (aperçus à faire d'abord).

Choix par défaut (2026-12-16, § 3.25) : 1, garder ainsi ; rien à coder.

**Question 15 : les titres des bandes coupés par ⌄ sur un écran étroit au texte × 1,3.** Le ⌄ de la réponse 9 prend
48 dp dans la bande. Sur 411 dp, aucun titre ne se coupe, au texte × 1 comme × 1,3. Sur 360 dp au texte × 1,3, trois
titres perdent leur fin, panneau ouvert : « Conditions d'afficha… », « Enregistrer une z… », « Direction de la ph… »
(réduit, « Conditions d'afficha… » seul). Sur 320 dp au texte × 1,3, six : aussi « Zone du ca… », « Imprimer à
l'éc… » et « Effacer une z… » (réduits, cinq). Votre réponse Couches 33 a garde les titres de ces panneaux sur
une ligne (ils étaient assez courts avant le ⌄). Images, les bandes des douze panneaux, ouvertes et réduites, sur
360 et 320 dp au texte × 1,3 (rendus du code, le titre seul changé pour 1 et 2) : aujourd'hui
`img/titres-coupes-actuel-130.jpg`, 1 `img/titres-coupes-1-rapetisse-130.jpg`, 2
`img/titres-coupes-2-deux-lignes-130.jpg`.
1. (recommandé) Le titre rapetisse juste ce qu'il faut pour tenir sur sa ligne, comme les nombres de « Traces et
   waypoints » (votre réponse 8 b) ; jamais plus grand que la taille choisie dans Android, et un titre qui tient ne
   change pas. Sur 360 dp, les trois titres gardent de 91 à 98 % de leur taille ; sur 320 dp, de 71 à 88 %
   (« Enregistrer une zone » et « Direction de la photo », panneau ouvert, à 71 %). Les bandes gardent leur hauteur.
2. Deux lignes au plus, comme le titre des fiches de « Cartes et calques » (Couches 33 a) : le titre garde sa taille,
   la bande grandit seulement quand il le faut, de 10 dp sans sous-titre à 30 dp avec : trois bandes sur 360 dp, six
   sur 320 dp (panneau ouvert), autant de carte en moins au-dessus du panneau.
3. Garder le « … ».

Choix par défaut (2026-12-16, § 3.25) : 1, le titre rapetisse ; codé dans la 0.4.1216 (`2253c32d`, puis `03c4bc88` :
un titre qui tient garde exactement sa taille).

## 5. À transmettre aux sessions

Défauts venus d'une seule branche, non corrigés ici, et travail qui revient à une session.

1. **Photos des waypoints** (`claude/brave-lamport-0fusmm`, commit `bcda10a1` [P41.14.5]) : un fichier à la racine du
   dépôt, nommé `` ebp)(\\.tmp)?""")|X| ``, ne contient qu'une ligne de Kotlin (`private val SAFE_NAME = …`) : une
   sortie égarée. Son nom contient `"`, `?` et `|`, interdits sous Windows : un checkout de la branche, ou de la
   version d'essai, échoue sur le poste (`git worktree add` de `branch-check.sh`). À retirer dans la branche ; la
   version d'essai suivante le perdra avec la fusion. Retiré dans la branche par `91f62143` (vert), hors du périmètre
   de la 0.4.1204 : il est encore dans cette version, et part à la prochaine. **Parti** avec la 0.4.1206 (fusion de
   `e84da100`).
2. **SMS, position reçue, radios LoRa** (`claude/sleepy-edison-ss1iyy`, commit `91645187` [P41.9.3]) : « Partager »
   a quitté la rangée d'icônes du point central (`CenterPointTest`), mais la ligne G12 de `docs/specs/ui-index.md`
   dit toujours « Copier · Partager · Ouvrir avec ».
3. **Soleil, ombre du relief, vue d'ici** (`claude/loving-wright-hqyz7u`) : le calque « Ombre du soleil » de la pile
   n'est codé dans aucune branche, alors que le rapport du relief donne prêtes pour l'essai P41.4.4 (« l'ombre de
   maintenant dans le favori « Couverture », au pas de 5 minutes ») et P41.4.5 (« ligne « Ombre du soleil » au
   catalogue, dans le groupe « Données ouvertes » ») : seul l'outil « Soleil et vue » dessine l'ombre
   (`ReliefOverlay`, hors de la pile). La légende de la version d'essai a sa section prête (§ 3.9) : elle attend un
   calque de source `relief-shadow` (un autre id se change dans `DataLegend.SUN_SOURCE_ID` seul), qui dise les
   altitudes manquantes par `SunFacts.missing`. Le favori « Couverture » (P41.12.11, couverture) l'attend aussi. Le
   reste de la légende (risque, IGN Pentes, bandeau caché sous la pastille), qu'aucune branche n'avait codé, l'est dans
   la version d'essai (§ 3.9) : la pente et les couches n'ont rien à y refaire. **0.4.1206** : le relief a préparé
   l'ombre de maintenant (son rapport, § 37) ; le raccord (a) à (c) est fait ici (§ 3.14), (d) attend le favori
   « Couverture » (point 14).
4. **Nouveautés** : réunies dans la 0.4.1204 (§ 3.11) : quatre lignes dans la page, les 27 autres dans ce rapport
   (question 5). Aucune n'est inventée ni récrite. Une ligne qui entre dans la page avec un émoji nouveau demande sa
   vérification dans `emoji-test.txt` et son ajout à la liste de `WhatsNewFileTest`.
5. **Dialogues et menus de la pente et de la sortie en style « Crête »** (§ 3.6) : à comparer à leurs aperçus validés.
6. **Mode nuit rouge** (`claude/amazing-wright-zbaqpk`) : sa garde étendue et ses enveloppes des sélecteurs sont dans
   la version d'essai (0.4.1203, § 3.10). Le § 3.4 de `docs/specs/red-night-mode.md` peut nommer le sélecteur de
   photos d'Android et l'appareil photo des photos des waypoints, écrans du système qui restent hors du rouge.
7. **Sortie et photos des waypoints** (`claude/charming-albattani-nkz5by`, `claude/brave-lamport-0fusmm`) : leurs
   boutons pleins appellent le `Button` de Material, que la garde du mode nuit refuse dans la version d'essai ; ils y
   passent par `PillButton` (§ 3.10). Pour information : un nouveau bouton plein dans ces branches gagnera à passer par
   les boutons du thème (`fr.toolmap.ui.theme`), sinon chaque version d'essai le reprendra.

8. **Pente** (`claude/modest-albattani-z1ltvt`) : dans « Saison du calque », le texte des champs « Du » et « Au » est
   plus petit que dans l'aperçu validé `14-saison` : « 1 déc. » fait 72 px de large contre 84 dans l'aperçu, à la même
   échelle (le titre a la même largeur des deux côtés ; `img/comparaison-14-saison-320.png`, et le rendu
   `rendus/62-saison-320.png` de la pente montre le même écart). Le champ (`OutlinedTextField`, style par défaut)
   prend sans doute le style du texte du dialogue (`bodyMedium`, 14 sp) au lieu de celui d'un champ (`bodyLarge`,
   16 sp). Non corrigé ici : défaut d'une seule branche. **0.4.1206** : la pente l'a corrigé dans `d3fda030` (run 698
   vert), mais elle n'est pas encore annoncée prête (dernière ligne de son rapport : questions « Pente 32 » à « 34 ») :
   pas réuni, le défaut reste dans cette version. **0.4.1207** : `d3fda030` réuni (§ 3.17), le champ a son style
   (`bodyLarge`) : corrigé dans cette version.

9. **Couverture** (`claude/epic-cannon-mlnbm6`), « Réseau affiché » : au texte × 1,3, le troisième bouton « Mode » se
   coupe en « Carte AR… » ; à × 1, « Carte ARCEP » tient (`img/police-130-defauts.png`). Déjà coupé à pleine largeur,
   la place de la 0.4.1204 (« Carte ARC… », rendu fait pour le vérifier) : les marges de 12 dp de la 0.4.1205 en
   ôtent une lettre de plus. Même défaut que « La carte suit » : la réponse à la question 7 vaudrait pour ses trois
   boutons. **0.4.1211** : la réponse 7 (C) est codée pour « La carte suit » seulement, la réponse n'a rien dit de
   « Réseau affiché » : ses trois boutons « Mode » restent tels quels.
10. **Pente** (`claude/modest-albattani-z1ltvt`), « Conditions d'affichage » : au texte × 1,3, les trois repères sous
    la barre d'altitude se collent (« 0 mcentre 1854 m4800 m », « et + » à la ligne) ; à × 1, ils tiennent avec de
    l'espace (`img/police-130-defauts.png`). Déjà collés à pleine largeur, la place de la 0.4.1204 (rendu fait pour le
    vérifier) : les marges de la 0.4.1205 ne font que passer « et + » à la ligne. La même rangée de trois textes est
    dans la 0.4.292 publique (P20) : vraisemblablement le même défaut sur le téléphone de l'utilisateur, aujourd'hui.
    **0.4.1206** : la pente l'a mesuré et en a dessiné trois variantes (`d3fda030`, question « Pente 32 »), non codées.
    **0.4.1211** : corrigé par la pente (réponse Pente 32 b, `3b73d34e` : « centre » sous le repère brun quand la place
    manque ; `EndsRowTest`), réuni (§ 3.20). Reste l'essai sur l'émulateur.
11. **Couverture**, « Zones affichées » : au texte × 1,3, le sous-titre « Vibration et son : Réglages ▸ Alertes » arrive
    contre l'interrupteur, sans écart (rien de coupé : il passerait à la ligne). Léger. **Corrigé** par la couverture
    (`5cc79269` : écart avant l'interrupteur), réuni dans la 0.4.1206.
12. **Couverture**, d'après le code : « Légende » et « Réseau affiché » (ou « Zones affichées ») ouverts ensemble se
    posent à la même place, l'un sur l'autre : la légende ne se cache que pour « Conditions d'affichage »
    (`legendOpen && conditionsLayer == null`, P41.12.1). Déjà ainsi dans la branche et dans la 0.4.1204 (les deux en
    bas de l'écran) ; la 0.4.1205 garde ce comportement. **Corrigé** par la couverture (`5cc79269` : légende cachée
    sous « Réseau affiché » et « Zones affichées »), réuni dans la 0.4.1206.
13. **Soleil, ombre du relief, vue d'ici** (`claude/loving-wright-hqyz7u`), pour sa bande réduite de l'aperçu 42 A
    (choix Soleil 15 a), qu'elle code comme une pièce réutilisable : avec le chevron ⌄ en plus du ×, la bande ouverte
    de « Soleil et vue » perd son année au texte × 1,3 (« Ombre du relief · mar. 8 déc. » au lieu de « … 2026 »), et
    `PanelBand` coupe un sous-titre au dernier mot entier, sans « … » (`img/reduire-bandes-sombre-130.png`, § 3.13).
    Pour information aussi : la version d'essai reprendra sa pièce pour les panneaux retenus à la question 9 (réponse
    Soleil 16 a, « tous les panneaux ») ; une pièce qui prend le titre, le sous-titre, le nombre de lignes et les
    boutons de la bande (aide, retour) servira aux douze panneaux du § 3.13. **Corrigé** par le relief (`cf5035a0`,
    son § 37, point 2 : « … » au bout d'un sous-titre trop long, deux lignes pour « Soleil et vue », `PanelFold` donné
    à la bande elle-même), réuni dans la 0.4.1206 sur ses panneaux seulement.
14. **Couverture** (`claude/epic-cannon-mlnbm6`), favori « Couverture » (P41.12.11), pas encore codé : il y mettra le
    calque « Ombre du soleil », source `relief-shadow` (`DataLegend.SUN_SOURCE_ID`), que la version d'essai a au
    catalogue (§ 3.14) ; la pile lui donne d'elle-même l'ombre de maintenant (`StackToStyle.desired(…, sunQuery)`,
    réponse « Couches 17 : a »). Rien d'autre à coder pour l'ombre dans le favori.
15. **Soleil, ombre du relief, vue d'ici** (`claude/loving-wright-hqyz7u`) et **session maître** : le raccord du calque
    « Ombre du soleil » (`6c9d28c6`, `142560f7` : ligne au catalogue, ombre de maintenant dans la pile, « Altitudes
    manquantes ici » de la légende, ordre du groupe, image de la ligne, tests) n'existe que dans la version d'essai.
    La branche qui réunira le travail P41 pour la version publique le prendra d'ici. Pour information aussi :
    l'image de la ligne passe par `ReliefTiles` et compte, hors ligne, une tuile manquante qui n'est pas celle de
    l'outil (§ 3.14, limite connue) ; un compte des tuiles manquantes propre à l'écran de l'outil l'éviterait.
16. **Couverture** (`claude/epic-cannon-mlnbm6`), pour information : la ligne repliable « Données » d'« Enregistrer une
    zone » (zones de quiétude, et depuis `498d3374` le réseau mobile) est décrite dans `docs/specs/calques-donnees.md`
    (§ 6), mais pas dans `docs/specs/ui-index.md` (ligne T5), l'index des écrans à tenir à jour.
17. **Pente** (`claude/modest-albattani-z1ltvt`), chiffres des massifs (P41.1.7.4.2), vu en lisant le code, pas
    essayé : ils sont placés quand une de leurs clés change, pour la caméra de ce moment. Quand on ouvre ou ferme le
    panneau d'un outil (Dessin, Mesure ; dans la version d'essai aussi « Soleil et vue »), la carte au zoom des
    chiffres, le centre de la carte glisse en 300 ms (`setCentreInsets`) : les chiffres sont placés quand les mesures
    du panneau changent (la colonne des boutons de droite, une de leurs clés, monte avec lui), au début du glissement,
    et pas replacés à sa fin, la cible de la caméra ne changeant pas (`state.camera` inchangé). Ils restent décalés de
    la moitié de l'écart entre la place prise en bas et celle prise en haut. Une façon de faire : les replacer à chaque
    arrêt de la caméra (un compteur des `onCameraIdle` du contrôleur parmi leurs clés), pas seulement quand
    `state.camera` change. La version d'essai a corrigé le même décalage après une recréation, dans le code commun de
    la caméra (§ 3.18, remarque 2). Vu aussi : leur partie libre s'arrête en haut de la barre ou d'un panneau de la
    carte (`chromeTop`), pas en haut du panneau d'un outil : avec Dessin, Mesure ou « Soleil et vue » ouvert, un
    chiffre peut se placer sous le panneau.
    **Corrigé par la pente** (`3fcdf6ac`, rapport de la pente § 67), réuni dans la 0.4.1210 (§ 3.19) : les chiffres
    sont replacés à chaque arrêt de la caméra, fin du glissement comprise, et leur partie libre s'arrête en haut du
    panneau d'un outil, « Soleil et vue » compris. Reste l'essai sur l'émulateur.
18. **Session maître**, pour la branche qui réunira P41 pour la version publique : deux corrections du code commun
    (celui de la 0.4.292) n'existent que dans la version d'essai, à prendre d'ici : la caméra d'un écran refait
    (`13431b02` : `MapController`, `initialCamera`, `centreInsets` ; `MapScreen` ; `MapCameraRecreateTest`) et la
    fonction de Xerces demandée à Xerces seul (0.4.1209 : `core/xml/SafeSax.kt`, `SafeSaxTest`), § 3.18.
    La 0.4.1212 en ajoute trois (§ 3.21) :
    - les deux fonctions de SAX du lecteur AQX demandées à Xerces seul (`core/aqx/AqxParser.kt`,
      `AqxParserFeaturesTest`) ;
    - la hauteur des panneaux lue là où les crédits sont placés (`MapChromeLayout.kt`, `MapScreen.kt`,
      `CreditsAbovePanelTest`) : le panneau d'un outil avait déjà la même image de retard dans la 0.4.292 ;
    - la marge du centre gardée pendant une recréation (`MapScreen.kt`, `CentreInsetsTest`).

19. **Couverture** (`claude/epic-cannon-mlnbm6`, `159c1258`, pour information) : les crédits qui monteraient sur les
    boîtes du haut s'effacent (`MapBottomChrome`, paramètre `ceiling`). La limite y est donnée par
    `topChromeBottom - rootTop`, depuis le haut de l'écran, alors que `MapBottomChrome` la compte depuis le haut de sa
    boîte, qui commence là où commencent les boîtes du haut (sous la barre d'état et la marge) : les crédits
    s'effacent alors qu'il leur restait cette hauteur sous les boîtes. Dans la version d'essai, la réponse 10 A garde
    justement une ligne pour les crédits sous les pastilles : la limite y est comptée depuis le haut de la boîte
    (`topChromeBottom - topChromeTop`, 0.4.1211). La branche qui réunira P41 pour la version publique prendra cette
    forme.
20. **Mise à jour** (`claude/eager-fermi-sh7zkz`), pour la session maître : `76cd6613` (test `OperationScreensTest`
    réparé, « le rythme des positions sans course entre les deux horloges ») et son rapport `b98ab49f` (« code prêt
    pour l'essai ») ne sont pas dans la version d'essai, qui garde `a9d29530` : ils n'étaient pas dans la liste de la
    0.4.1211. Sans effet visible ; à reprendre quand vous le direz. **0.4.1213** : réunis (§ 3.22) ; les deux façons
    d'attendre déjà réunies dans ce test sont gardées avant la sienne.
21. **SMS, position reçue, radios LoRa** (`claude/sleepy-edison-ss1iyy`), vu en lisant le code, pas essayé : `bcab17a6`
    (« zoom dans une bande étroite… ») a retiré de `MapController.fitBoundsBetween` le bloc qui arrêtait le suivi au
    cadrage d'une position reçue. Ce bloc venait de `dd4a05fe` (rapport de la branche, § 32 : « le cadrage d'une
    position reçue arrête le suivi, comme un glissé de la carte mais sans le retour automatique »). Le message du
    commit n'en dit rien, la documentation de la fonction le décrit toujours (« A camera that follows the position
    stops following it, as after a drag but without the relock »), et `1dc05e66` ne le remet pas. En « Suivi », la
    position qui arrive après le cadrage peut donc de nouveau ramener la carte sur l'utilisateur, ce que le § 32 de la
    branche voulait éviter. Si le retrait est voulu (la cause de l'échelle du monde était la bande étroite, § 33 de la
    branche), il reste à corriger la documentation ; sinon, à remettre le bloc. Non corrigé ici : code d'une seule
    branche.
    **0.4.1214** : remis par « Sans réseau » `525b7adb` (`MapController.stopFollowingForFrame`, `FramingFollowTest`),
    réuni (§ 3.23).
22. **Session maître**, pour information : en thème clair, la version d'essai a maintenant trois turquoises plus foncés
    que celui du thème, chacun venu d'une réponse ou d'une correction de sa branche :
    - #0B5B57 : texte et crayon de la pastille de valeur (`ValuePill`, couleur `accentText` du thème ; pente, réponse
      « Pente 34 » b) ;
    - #107A76 : pastilles et marqueurs numérotés, lien du SMS (couleur `strongAccent` du thème ; « Sans réseau »,
      réponse « Sans réseau 26 » B) ;
    - #107875 : lien de l'exemple d'alerte, pour 4,55:1 sur le gris de son encadré (constante de
      `SmsAlertSettingsCard` ; « Sans réseau », `1dc05e66`).

    Le thème sombre n'en a qu'un, #5CC9C2. Rien à corriger ici ; s'il faut n'en garder qu'un, c'est une question pour
    l'utilisateur.

    **2026-12-16** : la session maître porte la question à l'utilisateur sur sa prochaine page de choix ; rien n'est
    changé d'ici là.
    **0.4.1216** : choix par défaut (changement de méthode) : un seul turquoise fort, #107875, pour les chiffres sur
    disque et les liens ; #0B5B57 reste celui de la pastille de valeur (`e2af12b3`, § 3.25).
23. **SMS, position reçue, radios LoRa** (`claude/sleepy-edison-ss1iyy`), pour information : son test « the sheet grown
    by the distance once open » (`ReceivedSheetHeightTest`, `1d9524a8`) dépend du répartiteur que Compose partage
    entre les tests d'une même JVM (§ 3.22). Il passe dans sa branche, mais a échoué trois fois sur quatre dans la suite
    réunie. La version d'essai l'a corrigé dans le test (`7a023ff6` : la position écrite dans
    `Snapshot.withMutableSnapshot`) ; la même ligne dans sa branche lui éviterait le même échec à la réunion pour la
    version publique.
    **0.4.1214** : `525b7adb` met la même ligne dans sa branche, réuni (§ 3.23).
24. **Soleil, ombre du relief, vue d'ici** (`claude/loving-wright-hqyz7u`), pour information : la version d'essai donne
    une image au calque « Ombre du soleil » dans « Cartes disponibles » (`142560f7`), qui demande l'ombre de maintenant
    par l'adresse des tuiles. Pour que `9fd21b52` ne l'abandonne pas quand « Soleil et vue » montre une autre heure,
    `ReliefTiles.shadow` y a un paramètre de plus, `followsMap` (`false` pour une demande qui porte l'en-tête
    `ReliefTiles.PICTURE_HEADER`), que `giveUpIfStale` prend en compte (`13f3515e`, § 3.23). Rien à faire dans la
    branche ; si elle change `shadow` ou `giveUpIfStale`, la réunion suivante gardera ce paramètre.
    **0.4.1216** : sans objet depuis `ea577c65` (plus de `giveUpIfStale`) ; `followsMap` et son test retirés
    (`9569a210`, § 3.25).
25. **Soleil, ombre du relief, vue d'ici** (`claude/loving-wright-hqyz7u`), pour information : dans sa branche,
    `BarPanel(showContent = …)` (`e52ab52f`) retire de la composition le contenu de « Soleil et vue » réduit par ⌄ ;
    quand ce contenu défile (petit écran, texte agrandi), il revient en haut à la réouverture, comme « Imprimer à
    l'échelle » à l'essai 19 (§ 3.24). La version d'essai le corrige dans `BarPanel` (`FoldableContent`,
    `5a638134`), pour tous les panneaux. Rien à faire dans la branche ; si elle change `BarPanel` ou `ToolPanel`,
    la réunion suivante gardera `FoldableContent`.
26. **Soleil, ombre du relief, vue d'ici** (`claude/loving-wright-hqyz7u`), pour information : son test
    `ReliefTilesTest.aPlaybackComputesFewShadowsAtOnce` (`9fd21b52`) a fait échouer le run 764 de la version d'essai
    (`ConcurrentModificationException` dans `HashMap.merge` : le compteur de lectures rempli par deux calculs d'ombre
    à la fois, § 3.24). Sa branche l'a déjà corrigé (`ea577c65`, `ConcurrentHashMap`) ; la version d'essai a repris
    ces deux lignes telles quelles (`d8ee98a1`). Rien à faire.
27. **Couverture mobile et zones de quiétude** (`claude/epic-cannon-mlnbm6`), pour information (raccords du relief,
    message de la session maître du 2026-12-16, § 3.25) : le favori « Couverture » (P41.12.11) doit porter le calque
    « Ombre du soleil » (source `relief-shadow` du catalogue, P41.4.4) ; la version d'essai l'y mettra à la réunion
    si la branche ne l'a pas fait. P41.5.4 (hauteur du mât, réfraction radio, union des antennes ; l'union vaut le
    maximum des dégagements, coût pour 10 antennes à 20 km) se vérifiera sur `RadioHorizon` et `CoverageScan` quand
    P41.12.4 (stockage par antenne, moteur natif) sera prête ; ce qui manquera sera ajouté à la réunion, avec ses
    tests.
28. **Soleil, ombre du relief, vue d'ici** (`claude/loving-wright-hqyz7u`), pour information : son test
    `ReliefToolTest.viewAndLineOfSight` lit la carte (`overlay`) aussitôt que `line.computing` est faux ; la carte est
    publiée juste après l'état, sur le fil du calcul dans ce test (`UnconfinedTestDispatcher`) : une fois sur la
    suite complète de la version d'essai, la marque de l'obstacle manquait encore (§ 3.25). La version d'essai attend
    la carte du second B avant de la lire (une ligne `waitFor`) ; la même ligne dans sa branche lui éviterait le même
    échec.
29. **Couverture mobile et zones de quiétude** (`claude/epic-cannon-mlnbm6`), pour information : le favori
    « Couverture » (P41.12.11) et P41.5.4 sont faits dans la version d'essai (0.4.1218, § 3.27) : rien à refaire dans
    la branche. Si elle code un jour le favori elle-même, prendre `Workspaces.couverture` et ses tests de la version
    d'essai (`WorkspaceTest`, `CouvertureFavoriteTest`, et les tests qui comptaient deux favoris fournis).
30. **Session maître, pour `main`** (code d'avant P41, aucune branche P41 en cause) : `BackupViewModelTest` attendait
    l'aperçu d'une sauvegarde puis appelait `confirm()` ; or `choose` montre l'aperçu et ne lève `busy` qu'un instant
    après, et `confirm` ne fait rien tant que `busy` est levé : sur une machine chargée, « pending » ne venait jamais
    (run 785 de la version d'essai, 5 s d'attente). La version d'essai attend l'aperçu **et** la fin de la vérification
    (`previewShown`, quatre tests) ; même correction utile sur `main`.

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

Version 0.4.1201 (le liant, § 3.9), en local :

- Tests ciblés : `DataLayersTest` (13, dont 2 nouveaux : risque, IGN Pentes et soleil, pastille et bandeaux ;
  saisons), `SunLegendSourceTest` (nouveau), `LegendPanelTest` (9, nouveau), `RiskBannerTest`, `SlopesBannerTest` :
  verts. Rendus `-Ptoolmap.renders` comparés aux aperçus validés : le titre du risque passait d'abord sur deux lignes
  (place gardée pour l'action trop grande, désormais mesurée sur son mot) ; rendus à 411 dp, la largeur du téléphone
  des aperçus.
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : **vert** en 9 min 14 s. Tests : `:core` 1893
  (4 sautés), `:app` 1017 (270 rendus sautés), `:data` 558, `:p2p` 35, `:engine` 24 dont `EngineParityTest` 16 (moteur
  natif inchangé) ; aucun échec ; lint vert ; APK `ToolMap-debug-0.4.1201.apk`.
- `CI=true ./gradlew help` : vert.

Version 0.4.1201 sur GitHub :

- Commit `a9d1b8f6` poussé sur `claude/determined-bell-eysbyw` ; run « CI » n° 663 (49326756616) **vert** : style,
  lint, tests, APK de debug et de release signés « CN=ToolMap », puis contrôle sur émulateur (API 34,
  `tools/emulator/smoke.sh`) de l'APK de release puis de debug : démarrés devant, sans plantage ni ANR, moteur natif
  aux commandes (`abi=4`, x86_64) ; textes à l'écran : carte, barre du bas, accueil du tuto guidé, point central,
  écrans du partage ; moteur mesuré contre le code Kotlin ; « OK: 101 screens of the « Opération » mode » ; « OK: 17
  screens of the barometer taken in barometer/, the alert checked (0 warnings) ». La pile de départ n'a pas de calque
  de données : la pastille et la légende ne paraissent pas dans ce contrôle ; leur essai à l'écran revient à
  `branch-check.sh` (risque d'avalanche et un calque de la couverture dans la pile). Aucune release publiée.

Version 0.4.1202 (le calendrier de la saison en mode nuit rouge, § 3.10), en local :

- Tests ciblés : `SeasonCalendarRedNightTest` (2, nouveau), `SeasonDialogTest` (5), `RedNightButtonTest` (3) : verts ;
  essai à rebours, le calendrier repassé par la fonction de Material : `SeasonCalendarRedNightTest` rouge (« expected
  [2, 2] but was [2, 0] »), puis correction remise.
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : **vert** en 7 min 25 s (« version 0.4.1201 →
  0.4.1202 »). Tests : `:core` 1893 (4 sautés), `:app` 1019 (270 rendus sautés), `:data` 558 (1 sauté), `:p2p` 35
  (3 sautés), `:engine` 24 dont `EngineParityTest` 16 (moteur natif inchangé) ; aucun échec ; lint vert ; APK
  `ToolMap-debug-0.4.1202.apk`.
- `CI=true ./gradlew help` : vert.

Version 0.4.1203 (fusion de `7288c5b7` de l'interface, boutons pleins de la sortie et des photos, § 3.10), en local :

- La 0.4.1202 (`a4511496`) n'a pas été poussée seule : la fusion demandée par la session maître l'a remplacée avant.
- `./gradlew :core:test --tests '*WindowWrappersTest*'` sur la fusion : rouge, « 2 windows outside the red »
  (`outing/OutingSheets.kt:29` et `photos/PhotoDirectionPanel.kt:21`, `androidx.compose.material3.Button`) ; vert après
  le passage à `PillButton`.
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : **vert** en 6 min 51 s (« version 0.4.1202 →
  0.4.1203 »). Tests : `:core` 1893 (4 sautés, dont `WindowWrappersTest` 3 de l'interface, verts), `:app` 1019 (270
  rendus sautés, dont `SeasonCalendarRedNightTest` 2), `:data` 558 (1 sauté), `:p2p` 35 (3 sautés), `:engine` 24 dont
  `EngineParityTest` 16 (moteur natif inchangé) ; aucun échec ; lint vert ; APK `ToolMap-debug-0.4.1203.apk`.
- `CI=true ./gradlew help` : vert.

Version 0.4.1203 sur GitHub :

- Le run « CI » n° 667 (49355467670) de `7288c5b7` (interface) était vert avant la fusion poussée (18:29 UTC).
- Commits `a4511496` (0.4.1202), `f55d72c2` (fusion de `7288c5b7`) et `e62db371` (0.4.1203) poussés sur
  `claude/determined-bell-eysbyw` ; run « CI » n° 669 (49360951121) **vert** : style, lint, tests (dont
  `WindowWrappersTest` de l'interface et `SeasonCalendarRedNightTest`), APK de debug et de release signés
  « CN=ToolMap, OU=JRRocks », puis contrôle sur émulateur (API 34, `tools/emulator/smoke.sh`) de l'APK de release
  puis de debug : démarrés devant, sans plantage ni ANR, moteur natif aux commandes (`abi=4`, x86_64) ; textes à
  l'écran : carte, barre du bas, accueil du tuto guidé (« Bienvenue dans ToolMap »), écrans du partage ; moteur mesuré
  contre le code Kotlin ; « OK: 101 screens of the « Opération » mode » ; « OK: 17 screens of the barometer taken in
  barometer/, the alert checked (0 warnings) ». Aucune release publiée (« publish: skipped », `.conception-privee`).
  Le calendrier de la saison et les boutons pleins de la sortie et des photos ne paraissent pas dans ce contrôle (mode
  nuit éteint, écrans non ouverts) : leur essai à l'écran revient à `branch-check.sh`.

Version 0.4.1204 (pente, couverture et interface réunies, fiche d'une antenne, « Nouveautés », § 3.11), en local :

- CI verte avant chaque fusion : `fd589a10` (pente, run « CI » n° 668, 49356295434), `735bf084` puis `70d48916`
  (couverture, runs n° 666 et 671, 49361306549), `a503e10a` (interface, run n° 670, 49361032648).
- `./gradlew :core:compileTestKotlin :data:compileDebugUnitTestKotlin :app:compileDebugUnitTestKotlin` après les trois
  fusions : vert.
- `./gradlew :core:test --tests '*WindowWrappersTest*' --tests '*SilentFailure*' :app:testDebugUnitTest --tests
  '*SeasonDialogTest*' --tests '*LegendPanelTest*' --tests '*AntennaSheetTest*' --tests '*SeasonCalendarRedNightTest*'
  --tests '*DrawViewModelTest*' --tests '*WaypointDialog*' -Ptoolmap.renders=…` : vert après le passage de la fiche
  d'une antenne aux enveloppes (`SeasonDialogTest` 6, dont « 320 dp, deux rangées » de la pente ; `LegendPanelTest`
  12 ; `AntennaSheetTest` 2 ; `SeasonCalendarRedNightTest` 2 ; `DrawViewModelTest` 17 ; `WindowWrappersTest` 3) ;
  rendus de « Saison du calque » à 411 et 320 dp regardés (§ 3.11).
- Numéros de notification relevés dans le code avant et après les fusions : identiques.
- `./gradlew spotlessApply` seul (ordre de deux imports de `MapScreen.kt` venus de la fusion), puis `./gradlew check
  assembleDebug` : **vert** en 8 min 48 s (« version 0.4.1203 → 0.4.1204 »). Tests : `:core` 1898 (4 sautés, dont
  `WindowWrappersTest` 3), `:app` 1025 (270 rendus sautés, dont `WhatsNewFileTest`, `SeasonDialogTest` 6,
  `AntennaSheetTest` 2, `LegendPanelTest` 12), `:data` 558 (1 sauté), `:p2p` 35 (3 sautés), `:engine` 24 dont
  `EngineParityTest` 16 (moteur natif inchangé) ; aucun échec ; lint vert ; APK `ToolMap-debug-0.4.1204.apk`.
- `CI=true ./gradlew help` : vert.

Version 0.4.1204 sur GitHub :

- Commits `ff96efbc`, `3d200f79` et `9a78b350` (les trois fusions), `4b397983` (fiche d'une antenne), `4fe30826`
  (« Nouveautés ») et `2211fa7a` (0.4.1204) poussés sur `claude/determined-bell-eysbyw` ; run « CI » n° 674
  (49374231159) **vert** : style, lint, tests, APK de debug et de release signés « CN=ToolMap, OU=JRRocks », puis
  contrôle sur émulateur (API 34, `tools/emulator/smoke.sh`) de l'APK de release puis de debug : démarrés devant, sans
  plantage ni ANR, moteur natif aux commandes (`abi=4`, x86_64) ; textes à l'écran : carte, barre du bas, accueil du
  tuto guidé (« Bienvenue dans ToolMap »), point central, écrans du partage ; moteur mesuré contre le code Kotlin ;
  marques de « Soleil et vue » sur la carte ; « OK: 101 screens of the « Opération » mode » ; « OK: 17 screens of the
  barometer taken in barometer/, the alert checked (0 warnings) ». Aucune release publiée (« publish: skipped »,
  `.conception-privee`). La fiche d'une antenne, les puces de la saison et les « Nouveautés » ne paraissent pas dans ce
  contrôle (écrans non ouverts) : leur essai à l'écran revient à `branch-check.sh`.

Version 0.4.1205 (panneaux au-dessus de la barre, « La carte suit » montré, § 3.12), en local :

- `./gradlew :app:testDebugUnitTest --tests '*PanelsAboveBarTest*' --tests '*LegendPanelTest*' --tests
  '*NetworkSettingsPanelTest*'` : vert (`PanelsAboveBarTest` 4) ; essai à rebours, le `MapScreen.kt` de la 0.4.1204
  remis un moment (puis restauré, vérifié par `cmp`) : 3 tests sur 4 rouges, messages attendus.
- `./gradlew :app:testDebugUnitTest --tests '*PanelsAboveBarRenderTest*' -Ptoolmap.renders=…` : vert (9), rendus
  regardés (§ 3.12) ; « La carte suit » rendu par un test provisoire, hors de la branche (le rendu de la rangée
  actuelle par son code identique au pixel près au vrai panneau, à × 1 et × 1,3 ; les deux variantes identiques au
  panneau actuel à × 1) ; « Réseau affiché » et « Conditions d'affichage » rendus aussi à pleine largeur, la place de
  la 0.4.1204, au texte × 1,3 (§ 5, points 9 et 10).
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : **vert** en 6 min 47 s (« version 0.4.1204 →
  0.4.1205 »). Tests : `:core` 1898 (4 sautés, dont `WindowWrappersTest` 3 et `SilentFailureTest` 2), `:app` 1038
  (270 rendus sautés ; dont `PanelsAboveBarTest` 4, `PanelsAboveBarRenderTest` 9, `LegendPanelTest` 12,
  `WhatsNewFileTest` 1), `:data` 558 (1 sauté), `:p2p` 35 (3 sautés), `:engine` 24 dont `EngineParityTest` 16 (moteur
  natif inchangé) ; aucun échec ; lint vert ; APK `ToolMap-debug-0.4.1205.apk`.
- `CI=true ./gradlew help` : vert.

Version 0.4.1205 sur GitHub :

- Commit `e9bfd7e9` (0.4.1205) poussé sur `claude/determined-bell-eysbyw` ; run « CI » n° 684 (49386209133) **vert** :
  style, lint, tests, APK de debug et de release signés « CN=ToolMap, OU=JRRocks », puis contrôle sur émulateur (API
  34, `tools/emulator/smoke.sh`) de l'APK de release puis de debug : démarrés devant, sans plantage ni ANR, moteur natif
  aux commandes (`abi=4`, x86_64) ; textes à l'écran : carte, barre du bas, accueil du tuto guidé (« Bienvenue dans
  ToolMap »), écrans du partage, feuille « Position reçue » ; moteur mesuré contre le code Kotlin ; marques de « Soleil
  et vue » sur la carte ; « OK: 101 screens of the « Opération » mode » ; « OK: 17 screens of the barometer taken in
  barometer/, the alert checked (0 warnings) ». Aucune release publiée (« publish: skipped », `.conception-privee`).
  Les cinq panneaux de la carte ne s'ouvrent pas dans ce contrôle : leur essai à l'écran, avec un panneau des menus
  ouvert puis refermé par-dessus, revient à `branch-check.sh` (journal, prochaine étape de la 0.4.1205).

Après la 0.4.1205, documents seuls (§ 3.13 ; commit `93702776`, `[skip ci]`, sans run) :

- rendus par des tests provisoires (Robolectric, `:app:testDebugUnitTest` avec `-Ptoolmap.renders=…`, 411 × 914 dp) :
  la bande d'écran de « Traces et waypoints » et ses variantes A, B, C (thèmes clair et sombre, textes × 1, × 1,3 et
  × 2), les cinq panneaux de la carte ouverts puis réduits et les bandes des douze panneaux (clair × 1, sombre × 1,3) ;
  tests retirés ensuite, aucun fichier de code ni de ressource changé ;
- comparaisons au pixel : la copie de la bande d'écran est identique à la vraie dans les huit rendus « actuel » ; A et
  B sont identiques à la bande actuelle à × 1, en clair et en sombre ; une bande redessinée par `PanelBand` sans ⌄ est
  identique à celle du vrai panneau hors de l'anticrénelage des coins ; images sans métadonnées ;
- `CI=true ./gradlew help` : vert (la version reste 0.4.1205).

Version 0.4.1206 (huit branches à leur dernier « Code prêt », l'ombre de maintenant dans la pile, § 3.14), en local :

- CI verte avant chaque fusion : `28e7b066` (mise à jour, run « CI » n° 683), `50dea634` (baromètre, n° 689),
  `878061a` (sans réseau, n° 685), `f22213d` (photos, n° 695), `b47f676` (interface, n° 697), `95d2e200`, `5d008f9e`
  et `14702d6a` (couverture, n° 679, 700 et 704), `5c7b89f3` (sortie, n° 699 ; puis `61ea85b8`, documents seuls, sans
  run), `cf5035a0` et `9100012a` (relief, n° 696 et 703). La pente (`d3fda030`, n° 698 vert ; `4253aa9f`, documents,
  n° 705 vert) n'est pas réunie : la dernière ligne de son rapport pose encore des questions (§ 3.14).
- Première `./gradlew check --continue` après les fusions et le raccord de l'ombre : rouge sur un seul test,
  `AvailableMapsScreenTest` (« Calculée sur le téléphone » sous deux lignes, le risque et l'ombre : le test du risque
  trouvait deux nœuds) ; lint vert. Corrigé dans `142560f7` (le test cherche l'interrupteur de la ligne du risque par
  son nom et ce texte).
- Tests ciblés du raccord, verts : `SunLayerStyleTest` (`:core`, 5), `SunLayerTilesTest` (`:data`, 3),
  `ThumbnailUrlTest` (3), `SunQueryTest` (2 ; essai à rebours, l'heure lue comme dans la première version :
  rouge, « expected [null, sun=1886,208] but was [null, sun=1594,186, sun=1886,208] »), `AvailableMapsScreenTest`
  (11), `DataLayersTest` (13), `MapCatalogTest` (13), `BuiltinSourcesTest` (13), `LegendPanelTest` (12),
  `NetworkNoticeTest` (6, venu de la couverture), `LightBackgroundsTest` (2).
- `./gradlew check --continue` sur `8431c574`, puis sur `2fde1926` : verts (9 min 31 s, puis 6 min 49 s).
- `./gradlew spotlessApply` seul (rien à reprendre), puis `./gradlew check assembleDebug` : **vert** en 7 min 58 s
  (« version 0.4.1205 → 0.4.1206 »). Tests : `:core` 1909 (4 sautés), `:app` 1116 (318 sautés, dont les rendus
  d'aperçus sans `-Ptoolmap.renders`), `:data` 563 (1 sauté), `:p2p` 35 (3 sautés), `:engine` 24 dont
  `EngineParityTest` 16, `RiskParityTest` 3 et `TerrainParityTest` 5 (moteur natif inchangé depuis la 0.4.1205) ;
  aucun échec ; lint vert ; APK `ToolMap-debug-0.4.1206.apk`.
- `CI=true ./gradlew help` : vert (les sources correspondent à `version.properties`).

Version 0.4.1206 sur GitHub :

- Commit `b7c6dcf3` (0.4.1206), avec les fusions et les corrections du § 3.14 (`31db18f6` à `2fde1926`), poussé sur
  `claude/determined-bell-eysbyw` ; run « CI » n° 706 (49419351304) **vert** : style, lint, tests, APK de debug et de
  release signés « CN=ToolMap, OU=JRRocks », puis contrôle sur émulateur (API 34, `tools/emulator/smoke.sh`) de l'APK
  de release puis de debug : démarrés devant, sans plantage ni ANR, moteur natif aux commandes (`abi=4`, x86_64) ;
  textes à l'écran : carte, barre du bas, accueil du tuto guidé (« Bienvenue dans ToolMap »), point central, écrans du
  partage, feuille « Position reçue » ouverte par un lien `geo:` ; moteur mesuré contre le code Kotlin (gain de 1,8 à 38
  selon l'étape ; l'ombre du relief à 1,0 et la vue d'ici à 0,9, comme avant) ; marques de « Soleil et vue » sur la
  carte ; « OK: 101 screens of the « Opération » mode » ; « OK: 17 screens of the barometer taken in barometer/, the
  alert checked (0 warnings) ». Aucune release publiée (« publish: skipped », `.conception-privee`). Le run
  « Opération, bout en bout » n° 43 du même commit est vert aussi.
- La pile de départ n'a pas le calque « Ombre du soleil », et « Cartes disponibles » ne s'ouvre pas dans ce contrôle :
  leur essai à l'écran (ligne de l'ombre dans « Données ouvertes », calque allumé dans la pile, de jour et de nuit)
  revient à `branch-check.sh`.

Après la 0.4.1206, documents seuls (§ 3.15 ; images dans `0bfdf991`, poussées pendant le run 706, qui a continué,
puis ce texte ; `[skip ci]`, sans run) :

- rendus par un test provisoire (Robolectric, `:app:testDebugUnitTest` avec `-Ptoolmap.renders=…`, 411 × 914 dp,
  2 px par dp) de « Positionnement » aux textes × 1, × 1,3, × 1,4 et × 2, en clair et en sombre : l'état actuel et les
  variantes A, B et C ; test et essai de `PositionMenu.kt` retirés ensuite (`cmp` identique, `git status` sans code
  changé) ;
- comparaisons au pixel : à × 1, A, B et C identiques au panneau actuel, en clair et en sombre ; à × 2, C identique à
  A ; images sans métadonnées.

Après la 0.4.1206, documents seuls (§ 3.16 ; `[skip ci]`, sans run) :

- remarque 1 : `git show origin/main:app/src/main/kotlin/fr/toolmap/map/MapScreen.kt` contre la 0.4.1206 : le bloc
  de `keptLocation` identique (`diff` vide) ; appels de `applyLocationMode` comparés (`git grep`) : un seul de plus,
  « Activer la position » de « Partager ma position » (P41.9.3), sur un geste ;
- remarque 2 : rendus par un test provisoire (Robolectric, `:app:testDebugUnitTest` avec `-Ptoolmap.renders=…`,
  2 px par dp) de la carte avec un panneau ouvert : 320 × 711, 320 × 568 et 411 × 914 dp, texte × 1,3 (et × 1 sur
  411 × 914), en clair et en sombre, position en degrés décimaux et en degrés, minutes, secondes. La barre, les
  pastilles, les crédits, + et − et les panneaux sont ceux de l'application, placés par `MapTopChrome`,
  `MapBottomChrome` et `aboveBarPanel` ; la barre d'état et la barre de gestes sont simulées (24 dp) ; l'état actuel
  avec la limite de la 0.4.1206 (`menuMaxHeight`), A, B et C avec la leur. Comparaisons au pixel avec l'état actuel
  sur 411 × 914 : au texte × 1, A et B identiques pour les cinq panneaux, en clair et en sombre ; au texte × 1,3,
  identiques sauf « Conditions d'affichage ». Test retiré ensuite (`git status` sans code changé) ; images sans
  métadonnées.

Version 0.4.1207 (sept branches avancées, § 3.17), en local :

- une fusion par branche (`951939c3` à `8f3b3983`), chaque commit fusionné et sa CI verte vérifiés avant
  (`gh api …/actions/runs?head_sha=…`, tableau du § 3.17) ; défauts de la réunion corrigés dans `9eae61c4` ;
- `./gradlew spotlessApply` seul (rien à reprendre), puis `./gradlew check --continue` sur `9eae61c4` : **vert** en
  11 min 30 s : `:core` 1910 (4 sautés), `:app` 1159 (339 sautés, dont les rendus d'aperçus sans
  `-Ptoolmap.renders`), `:data` 564 (1 sauté), `:p2p` 35 (3 sautés), `:engine` 24 dont `EngineParityTest` 16,
  `RiskParityTest` 3 et `TerrainParityTest` 5 (moteur natif inchangé depuis la 0.4.1205) ; aucun échec ; lint vert.
  Les tests venus des branches passent sur la réunion : `MapChromeLayoutTest` (13, dont le plafond des crédits de la
  couverture), `PhotoDirectionRecreateTest` (garde du style vidé), `MapViewTeardownTest` (2), `ReceivedSheetHeightTest`
  (2), `LevelCaseTest` (4), `SaveAreaDataTest` (5), `NoticeFailureVariantsTest` (2), `UpdatesDialogTest` (5),
  `LargeFontTest` (4), `MapsViewModelTest` (29), `AltitudeServiceTest` (20), `SilentFailureTest` ;
- `./gradlew spotlessApply` seul (rien à reprendre), puis `./gradlew check assembleDebug` : **vert** en 7 min 14 s
  (« version 0.4.1206 → 0.4.1207 ») ; mêmes nombres de tests, aucun échec ; APK `ToolMap-debug-0.4.1207.apk` ;
- `CI=true ./gradlew help` : vert (les sources correspondent à `version.properties`).

Version 0.4.1207 sur GitHub :

- Commit `9289ebaf` (0.4.1207), avec les fusions et les corrections du § 3.17 (`951939c3` à `9eae61c4`), poussé sur
  `claude/determined-bell-eysbyw` ; run « CI » n° 729 (49548995514) **vert** : style, lint, tests, APK de debug et de
  release signés « CN=ToolMap, OU=JRRocks », puis contrôle sur émulateur (API 34, `tools/emulator/smoke.sh`) de l'APK
  de release puis de debug : démarrés devant, sans plantage ni ANR, moteur natif aux commandes (`abi=4`, x86_64) ;
  textes à l'écran : carte, barre du bas, accueil du tuto guidé (« Bienvenue dans ToolMap »), point central, écrans du
  partage, feuille « Position reçue » ouverte par un lien `geo:`, par la page d'une position (avec la carte « Ouvrir ces
  liens directement dans ToolMap » par-dessus, puis sans elle la seconde fois), par un partage de texte et par
  « 3 positions dans ce texte », chaque fois avec « Aller vers ce point », « Enregistrer comme waypoint » et « Copier
  les coordonnées » ; moteur mesuré contre le code Kotlin (gain de 1,8 à 47 selon l'étape ; l'ombre du relief et la
  vue d'ici sans gain, à 1,0, comme avant) ; marques de « Soleil et vue » sur la carte ; « OK: 101 screens of the « Opération »
  mode » ; « OK: 17 screens of the barometer taken in barometer/, the alert checked (0 warnings) ». Aucune release
  publiée (« No release APK in android-0.4.1207 (publish: skipped) »).
- Rien de ce contrôle n'ouvre « Guide », « Enregistrer une zone » ni les photos d'un waypoint : leur essai à l'écran
  revient à `branch-check.sh` (session maître).

Version 0.4.1208 (remarques de l'essai de la 0.4.1207, § 3.18), en local :

- `./gradlew spotlessApply` seul (rien à reprendre) ; tests ciblés : `MapCameraRecreateTest` (3, nouveau : la caméra
  gardée avant que la carte soit prête, reprise par `attach`, la marge d'un panneau d'outil gardée pour elle),
  `MapViewTeardownTest` (2), `PhotoDirectionRecreateTest` (1), `SketchToolTest` (9) : verts ;
- `./gradlew check --continue` : **vert** en 6 min 36 s : `:core` 1910 (4 sautés), `:app` 1162 (339 sautés),
  `:data` 564 (1 sauté), `:p2p` 35 (3 sautés), `:engine` 24 dont `EngineParityTest` 16, `RiskParityTest` 3 et
  `TerrainParityTest` 5 (moteur natif inchangé), `SilentFailureTest` 2 ; aucun échec ; lint vert ;
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : **vert** en 7 min 24 s (« version 0.4.1207 →
  0.4.1208 ») ; mêmes nombres de tests, aucun échec ; APK `ToolMap-debug-0.4.1208.apk` ;
- `CI=true ./gradlew help` : vert (les sources correspondent à `version.properties`).
- Pas d'émulateur dans la session cloud : la recréation (thème, taille du texte) avec « Soleil et vue » ouvert, les
  chiffres des massifs et « Réseau affiché » reviennent à l'essai de la session maître.

Version 0.4.1209 (remarque 5, choix 1, § 3.18), en local :

- `./gradlew spotlessApply` seul ; tests ciblés de `:core` : `SafeSaxTest` (3, nouveau), `OgcXmlTest` (5), `GpxTest`
  (16), `BulletinReaderTest` (6), `RoutePlanGpxTest` (5), `SilentFailureTest` (2), tests des capacités et de l'AQX :
  verts ;
- `./gradlew check assembleDebug` : **vert** en 8 min 32 s (« version 0.4.1208 → 0.4.1209 ») : `:core` 1913
  (4 sautés), `:app` 1162 (339 sautés), `:data` 564 (1 sauté), `:p2p` 35 (3 sautés), `:engine` 24 dont
  `EngineParityTest` 16 (moteur natif inchangé) ; aucun échec ; lint vert ; APK `ToolMap-debug-0.4.1209.apk` ;
- `CI=true ./gradlew help` : vert.

Versions 0.4.1208 et 0.4.1209 sur GitHub :

- Commit `13431b02` (0.4.1208) poussé ; son run « CI » n° 737 a été annulé à l'étape de la compilation (règle
  `cancel-in-progress` de la CI) par le push de `c40633cf` (0.4.1209), qui le contient : la 0.4.1208 n'a pas d'APK à
  elle.
- Commit `c40633cf` (0.4.1209) poussé sur `claude/determined-bell-eysbyw` ; run « CI » n° 739 (49621345772) **vert** :
  style, lint, tests, APK de debug et de release signés « CN=ToolMap, OU=JRRocks », puis contrôle sur émulateur
  (API 34, `tools/emulator/smoke.sh`) de l'APK de release puis de debug : démarrés devant, sans plantage ni ANR, moteur
  natif aux commandes (`abi=4`, x86_64) ; textes à l'écran : carte, barre du bas, accueil du tuto guidé (« Bienvenue
  dans ToolMap »), écrans du partage, feuilles « Position reçue » (lien `geo:`, page d'une position, de nouveau, partage
  de texte), « 3 positions dans ce texte » et « Aucune position dans ce texte » ; moteur mesuré contre le code Kotlin (gain de 1,9 à 38 selon l'étape ; l'ombre du relief et la vue d'ici
  à 1,0, comme avant) ; marques de « Soleil et vue » sur la carte ; « OK: 101 screens of the « Opération » mode » ;
  « OK: 17 screens of the barometer taken in barometer/, the alert checked (0 warnings) ». Aucune release publiée
  (« No release APK in android-0.4.1209 (publish: skipped) »). Artefacts : `toolmap-debug-apk` n° 16921413378,
  `emulator-check` n° 16922238382.
- Rien de ce contrôle ne change de thème ni de taille du texte : les remarques 1 à 3 du § 3.18 reviennent à l'essai de
  la session maître.

Version 0.4.1210 (relief et pente avancés, § 3.19), en local :

- fusion du relief (`73e21de8`), puis de la pente (`2f5a6263`), chaque commit fusionné et sa CI verte vérifiés avant
  (`gh api …/actions/runs?head_sha=…`, tableau du § 3.19) ;
- `./gradlew spotlessApply` seul (les imports de `MapsRootPanel` remis dans l'ordre) ; tests ciblés :
  `RiskNumbersBottomTest` (4, de la pente), `MapCameraRecreateTest` (3), `MapsRootPanelTest` (20), `ReliefToolTest`
  (10, dont 2 rendus d'aperçus sautés), `MapViewTeardownTest` (2) : verts ;
- `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` : **vert** en 8 min (« version 0.4.1209 →
  0.4.1210 ») : `:core` 1913 (4 sautés), `:app` 1168 (339 sautés ; 6 de plus : `RiskNumbersBottomTest` 4 et les deux
  tests de la date de `ReliefToolTest`), `:data` 564 (1 sauté), `:p2p` 35 (3 sautés), `:engine` 24 dont
  `EngineParityTest` 16, `RiskParityTest` 3 et `TerrainParityTest` 5 (moteur natif inchangé) ; aucun échec ; lint
  vert ; APK `ToolMap-debug-0.4.1210.apk` ;
- `CI=true ./gradlew help` : vert (les sources correspondent à `version.properties`).
- Pas d'émulateur dans la session cloud : la date de « Soleil et vue » et les chiffres des massifs avec le panneau d'un
  outil reviennent à l'essai de la session maître.

Version 0.4.1210 sur GitHub :

- Commit `aaaa616b` (0.4.1210) poussé sur `claude/determined-bell-eysbyw` ; run « CI » n° 743 (49640553551) **vert** :
  style, lint, tests, APK de debug et de release signés « CN=ToolMap, OU=JRRocks », puis contrôle sur émulateur
  (API 34, `tools/emulator/smoke.sh`) de l'APK de release puis de debug : démarrés devant, sans plantage ni ANR, moteur
  natif aux commandes (`abi=4`, x86_64) ; textes à l'écran : carte, barre du bas, accueil du tuto guidé (« Bienvenue
  dans ToolMap »), écrans du partage, feuilles « Position reçue » (lien `geo:`, page d'une position, de nouveau, partage
  de texte), « 3 positions dans ce texte » et « Aucune position dans ce texte » ; moteur mesuré contre le code Kotlin
  (gain de 1,8 à 50 selon l'étape ; l'ombre du relief et la vue d'ici à 1,0 et 0,9, comme avant) ; marques de
  « Soleil et vue » sur la carte ; « OK: 101 screens of the « Opération » mode » ; « OK: 17 screens of the barometer
  taken in barometer/, the alert checked (0 warnings) ». Aucune release publiée (« No release APK in android-0.4.1210
  (publish: skipped) »). Artefacts : `toolmap-debug-apk` n° 16931092506, `emulator-check` n° 16931149016.
- Ce contrôle n'ouvre pas « Soleil et vue » à 360 dp et ne place pas les chiffres des massifs avec le panneau d'un
  outil : ces deux points reviennent à l'essai de la session maître.

Version 0.4.1211 (réponses 7 à 10, cinq branches réunies, pastille « Légende » d'un bandeau rangé, § 3.20), en local :

- réponses 7 C, 8 B, 9 a et 10 A codées (`bfb8a649`) : `FollowChoicesLayoutTest` (3), `TopBarSubtitleTest` (2),
  `PanelFoldTest` (7), `MapPanelRoomTest` (6), nouveaux, et `MapChromeLayoutTest` (13) : verts ; rendus du
  code (`-Ptoolmap.renders`) comparés aux aperçus validés, au pixel (tableau du § 3.20) ;
- fusions de la pente (`169b8b75`), de la couverture (`72108572`), du relief (`e23a346e`), de la sortie (`f57eb2cb`)
  et des photos (`ac78c7c2`), chaque commit fusionné et sa CI verte vérifiés avant (`gh api …/actions/runs?head_sha=…`,
  tableau du § 3.20) ;
- `./gradlew spotlessApply` seul après la pente, puis après les quatre autres (rien à changer) ; tests ciblés :
  `BannerHideTest` (7, 1 sauté), `BannerLegendTest` (7, nouveau), `RiskBannerTest` (20, 4 sautés), `SlopesBannerTest`
  (9, 1 sauté), `LegendPanelTest` (12), `EndsRowTest` (7), `ChoicesCouchesTest` (9), `NetworkNoticeTest` (8),
  `ReliefToolTest` (13, 4 rendus d'aperçus sautés), `LargeFontTest` (5), et de `:core` `BannerHidingTest` (4),
  `HorizonBandTest` (3) : verts ;
- `./gradlew check assembleDebug` : **vert** en 10 min 27 s (« version 0.4.1210 → 0.4.1211 ») : `:core` 1917
  (4 sautés), `:app` 1220 (342 sautés), `:data` 564 (1 sauté), `:p2p` 35 (3 sautés), `:engine` 24 dont
  `EngineParityTest` 16 (moteur natif inchangé) ; aucun échec ; lint vert ; APK `ToolMap-debug-0.4.1211.apk` ;
- `CI=true ./gradlew help` : vert (les sources correspondent à `version.properties`) ;
- aperçu de « Légende » en haut à droite : rendus Robolectric du code de la version d'essai, la pastille déplacée dans
  le rendu seulement (fichier de test temporaire, retiré avant le build) ; treize images (§ 3.20). Les bandes des
  douze panneaux à 360 et 320 dp au texte × 1,3 : même façon (question 15).
- Pas d'émulateur dans la session cloud : les réponses 7 à 10 à côté des aperçus, le ✕ du bandeau du risque et la
  pastille « Légende » reviennent à l'essai de la session maître.

Version 0.4.1211 sur GitHub :

- Commit `5fbdacb1` (0.4.1211) poussé sur `claude/determined-bell-eysbyw` ; run « CI » n° 754 (49660456701) **vert** :
  style, lint, tests, APK de debug et de release signés « CN=ToolMap, OU=JRRocks », puis contrôle sur émulateur
  (API 34, `tools/emulator/smoke.sh`) de l'APK de release puis de debug : démarrés devant, sans plantage ni ANR, moteur
  natif aux commandes (`abi=4`, x86_64) ; textes à l'écran : carte, barre du bas, accueil du tuto guidé (« Bienvenue
  dans ToolMap »), écrans du partage, feuilles « Position reçue » (lien `geo:`, page d'une position, de nouveau, partage
  de texte), « 3 positions dans ce texte » et « Aucune position dans ce texte » ; moteur mesuré contre le code Kotlin
  (gain de 1,3 à 34 selon l'étape ; l'ombre du relief et la vue d'ici à 0,8 et 1,0, comme avant) ; marques de
  « Soleil et vue » sur la carte (épingle, œil, ligne de A à B) ; « OK: 101 screens of the « Opération » mode » ;
  « OK: 17 screens of the barometer taken in barometer/, the alert checked (0 warnings) ». Aucune release publiée
  (« No release APK in android-0.4.1211 (publish: skipped) »). Artefacts : `toolmap-debug-apk` n° 16940505357,
  `emulator-check` n° 16939452383.
- Ce contrôle n'ouvre ni les panneaux réduits (réponse 9), ni « La carte suit » au texte × 1,3, ni le ✕ du bandeau du
  risque et la pastille « Légende » : ces points reviennent à l'essai de la session maître.

Version 0.4.1212 (D2, R1 et R3 de l'essai de la 0.4.1209, § 3.21), en local :

- tests ciblés, avant le build, tous verts :
  - de `:core` : `AqxParserFeaturesTest` (3, nouveau), `SafeSaxTest` (3), `AqxParserTest` (17) ;
  - nouveaux dans `:app` : `CreditsAbovePanelTest` (2), `CentreInsetsTest` (3) ;
  - de `:app`, déjà là : `MapChromeLayoutTest` (13), `PanelsAboveBarRenderTest` (9), `PanelsAboveBarTest` (4),
    `MapPanelRoomTest` (6), `MapCameraRecreateTest` (3), `RiskNumbersBottomTest` (4) ;
- témoins :
  - avec l'ancien `AqxParser`, `AqxParserFeaturesTest` échoue sur les deux lieux de l'essai
    (« aqx.parse.feature_general_entities », « aqx.parse.feature_parameter_entities ») ;
  - `CreditsAbovePanelTest` garde son témoin : la hauteur lue à la composition, où les crédits tombent dans le bas du
    panneau ;
- `./gradlew spotlessApply` seul : deux fichiers de test remis en forme ;
- `./gradlew check assembleDebug` : **vert** en 10 min 16 s (« version 0.4.1211 → 0.4.1212 »), aucun échec, lint
  vert, APK `ToolMap-debug-0.4.1212.apk` :

  | Module | Tests | Sautés | Nouveaux |
  |---|---|---|---|
  | `:core` | 1920 | 4 | 3 |
  | `:app` | 1225 | 342 | 5 |
  | `:data` | 564 | 1 | 0 |
  | `:p2p` | 35 | 3 | 0 |
  | `:engine` | 24, dont `EngineParityTest` 16 (moteur natif inchangé) | 0 | 0 |

- `CI=true ./gradlew help` : vert (les sources correspondent à `version.properties`) ;
- pas d'émulateur dans la session cloud : D1, D2 et R1 reviennent à l'essai de la session maître.

Version 0.4.1212 sur GitHub :

- Commit `42d82a91` (0.4.1212) poussé sur `claude/determined-bell-eysbyw` ; run « CI » n° 755 (49669784642) **vert**.
- Build : style, lint et tests verts ; APK de debug et de release signés « CN=ToolMap, OU=JRRocks ».
- Contrôle sur émulateur (API 34, `tools/emulator/smoke.sh`), APK de release puis de debug :
  - démarrés au premier plan, sans plantage ni ANR ;
  - moteur natif aux commandes (`abi=4`, x86_64), puis mesuré contre le code Kotlin : gain de 1,7 à 41 selon l'étape ;
    l'ombre du relief et la vue d'ici restent à 1,0, comme avant ;
  - textes vus à l'écran : la carte, la barre du bas, l'accueil du tuto guidé (« Bienvenue dans ToolMap ») et les
    écrans du partage ;
  - feuilles « Position reçue » : lien `geo:`, page d'une position, réouverture, partage de texte ; « 3 positions dans
    ce texte » et « Aucune position dans ce texte » ;
  - marques de « Soleil et vue » dessinées sur la carte : épingle, œil, ligne de A à B ;
  - « OK: 101 screens of the « Opération » mode » ;
  - « OK: 17 screens of the barometer taken in barometer/, the alert checked (0 warnings) ».
- Aucune release publiée (« No release APK in android-0.4.1212 (publish: skipped) »).
- Artefacts : `toolmap-debug-apk` n° 16942379378, `emulator-check` n° 16943297965.
- Ce contrôle ne fait ni changement de thème ni changement de taille du texte, l'écran ouvert. D1, D2 et R1 reviennent
  donc à l'essai de la session maître.

Version 0.4.1213 (pente, mise à jour et « Sans réseau » réunis, § 3.22), en local :

- CI verte de chaque commit vérifiée avant sa fusion : pente `019f5fad` (run 753), mise à jour `76cd6613`
  (run 731) et `b98ab49f` (run 735), « Sans réseau » `e6ac4b6a` (run 744), puis `1dc05e66` (run 756, vert à
  00:31 UTC) ; `bee9660e` et `7b1d100b` sont des rapports (`[skip ci]`) ;
- tests ciblés après la fusion de « Sans réseau » `bee9660e` : `ReceivedOverlayTest` et `ReceivedSheetHeightTest`
  rouges (9 sur 13, « Asking for intrinsic measurements of SubcomposeLayout layouts is not supported »), puis verts
  après la correction `bfa831bb`, avec `TileLabelIntrinsicTest` (2, nouveau) et `OpenByDefaultTest` (5, 1 sauté) ;
- témoin : avec l'ancien nom de tuile, `TileLabelIntrinsicTest` échoue sur ses deux cas, avec la même erreur ;
- série large avant `1dc05e66` : 117 tests (8 de `:core`, 109 de `:app`), aucun échec, 24 rendus sautés ;
- après la fusion de `1dc05e66`, tous verts :
  - `MapShiftTest` (6), `CenterPointTest` (6), `CentreInsetsTest` (3), `CreditsAbovePanelTest` (2),
    `MapCameraRecreateTest` (3), `MapChromeLayoutTest` (13) ;
  - la feuille : `TileLabelIntrinsicTest` (2), `OpenByDefaultTest` (5, 1 sauté), `ReceivedOverlayTest` (6),
    `ReceivedSheetHeightTest` (7) ;
  - le partage et l'alerte : `SharePositionScreenTest` (2), `SharePositionRenderTest` (2, sautés),
    `SmsAlertSettingsTest` (7, 3 sautés), `LightTurquoiseRenderTest` (4, sautés) ;
  - `LightBackgroundsTest` (2), `SilentFailureTest` (2) ;
- `./gradlew check` complet, avant la correction du test : un seul échec, « the sheet grown by the distance once open
  still shows its last row » (`ReceivedSheetHeightTest`) ; trois relances de toute la suite de `:app` sans la
  correction : rouge, vert, rouge ;
- sonde dans la JVM où il échoue : `GlobalSnapshotManager.sent=true`, `scheduledTrampolineDispatch=true`,
  `scheduledFrameDispatch=true`, une tâche en file jamais passée, dès le premier cas de la classe ;
- deux tests jetables, non gardés, reproduisent l'état bloqué : écriture nue, ligne « depuis votre position »
  introuvable ; écriture dans `Snapshot.withMutableSnapshot`, ligne trouvée ;
- avec la correction `7a023ff6`, toute la suite de `:app` : verte ;
- `./gradlew spotlessApply` seul : rien à remettre en forme ;
- `./gradlew check assembleDebug` : **vert** en 9 min 13 s (« version 0.4.1212 → 0.4.1213 »), aucun échec, lint
  vert, APK `ToolMap-debug-0.4.1213.apk` :

  | Module | Tests | Sautés | Nouveaux |
  |---|---|---|---|
  | `:core` | 1924 | 4 | 4 |
  | `:app` | 1237 | 346 | 12 |
  | `:data` | 564 | 1 | 0 |
  | `:p2p` | 35 | 3 | 0 |
  | `:engine` | 24, dont `EngineParityTest` 16 (moteur natif inchangé) | 0 | 0 |

- les nouveaux : `MapShiftTest` 4 (`:core`) ; `ReceivedSheetHeightTest` 5, `LightTurquoiseRenderTest` 4 (rendus,
  sautés), `TileLabelIntrinsicTest` 2, `BannerHideTest` 1 (`:app`) ;
- `CI=true ./gradlew help` : vert (les sources correspondent à `version.properties`) ;
- pas d'émulateur dans la session cloud : la feuille, l'avertissement du bandeau au texte × 1,3, le turquoise et le
  point reçu à 360 dp reviennent à l'essai de la session maître.

Version 0.4.1213 sur GitHub :

- Commit `d3a69d46` (0.4.1213) poussé sur `claude/determined-bell-eysbyw` ; run « CI » n° 757 (49688313352) **vert**.
- Build : style, lint et tests verts ; APK de debug et de release signés « CN=ToolMap, OU=JRRocks ».
- Contrôle sur émulateur (API 34, `tools/emulator/smoke.sh`), APK de release puis de debug :
  - démarrés au premier plan, sans plantage ni ANR ;
  - moteur natif aux commandes (`abi=4`, x86_64), puis mesuré contre le code Kotlin : gain de 1,4 à 37 selon l'étape ;
    l'ombre du relief et la vue d'ici restent vers 1 (1,1 et 1,0), comme avant ;
  - textes vus à l'écran : la carte, la barre du bas, l'accueil du tuto guidé (« Bienvenue dans ToolMap ») et les
    écrans du partage ;
  - feuilles « Position reçue » ouvertes, chacune avec ses deux tuiles « Enregistrer comme waypoint » et
    « Copier les coordonnées » : lien `geo:`, page d'une position, réouverture, partage de texte (c'est la feuille
    que la réunion empêchait de s'ouvrir, § 3.22) ; « 3 positions dans ce texte » et « Aucune position dans ce
    texte » ;
  - la carte « Ouvrir par défaut » au-dessus de la feuille de la page d'une position ;
  - marques de « Soleil et vue » dessinées sur la carte : épingle, œil, ligne de A à B ;
  - « OK: 101 screens of the « Opération » mode » ;
  - « OK: 17 screens of the barometer taken in barometer/, the alert checked (0 warnings) ».
- Aucune release publiée (« No release APK in android-0.4.1213 (publish: skipped) »).
- Artefacts : `toolmap-debug-apk` n° 16952071940, `emulator-check` n° 16950814209.
- Ce contrôle ne change ni le thème ni la taille du texte : les tuiles et l'avertissement du bandeau au texte
  × 1,3, le turquoise du thème clair et le point reçu à 360 dp reviennent à l'essai de la session maître.

Version 0.4.1214 (correctif du relief et « Sans réseau » réunis, § 3.23), en local :

- CI verte de chaque commit vérifiée avant sa fusion : relief `9fd21b52` (run 758, vert à 02:38 UTC), « Sans
  réseau » `525b7adb` (run 759, vert à 02:48 UTC), contrôle sur émulateur compris pour les deux ; `de50e127` est un
  rapport (`[skip ci]`) ;
- fusion à blanc de chacun avant de le réunir (`git merge-tree`) : conflits sur `docs/JOURNAL.md` et
  `version.properties` seulement ;
- après la fusion du relief, verts :
  - `:data` : `ReliefTilesTest` (10), `ReliefInterceptorTest` (2), `DemReliefSamplerTest` (4),
    `SunLegendSourceTest` (1) ;
  - `:core` : `ShadowSweepTest` (5), `SunLayerStyleTest` (5), `SunTest` (5), `SunSheetTest` (2), `SunSortieTest`
    (4), `HorizonTest` (3), `HorizonCodecTest` (1) ;
  - `:app` : `ReliefToolTest` (13, 4 sautés), `SunQueryTest` (2), `ThumbnailUrlTest` (4) ;
- le nouveau test `ReliefInterceptorTest.thePictureOfTheLayerIsNotGivenUpForTheTimeTheMapShows` : rouge avant la
  correction (« java.io.IOException: Superseded » sur la demande de l'image), vert après ;
- `SilentFailureTest` (2) et `RegexPortabilityTest` (3), sur le nouveau code : verts ;
- après la fusion de « Sans réseau » `525b7adb`, verts : `FramingFollowTest` (1, nouveau), `ReceivedSheetHeightTest`
  (7), `ReceivedOverlayTest` (6), `OpenByDefaultTest` (5, 1 sauté), `TileLabelIntrinsicTest` (2),
  `MapCameraRecreateTest` (3), `CenterPointTest` (6), `CentreInsetsTest` (3), `MapShiftTest` (6), `ReliefToolTest`
  (13, 4 sautés), `ThumbnailUrlTest` (4) ;
- `./gradlew spotlessApply` seul : rien à remettre en forme ;
- `./gradlew check assembleDebug` : **vert** en 8 min 55 s (« version 0.4.1213 → 0.4.1214 »), aucun échec, lint
  vert, APK `ToolMap-debug-0.4.1214.apk` :

  | Module | Tests | Sautés | Nouveaux |
  |---|---|---|---|
  | `:core` | 1924 | 4 | 0 |
  | `:app` | 1239 | 346 | 2 |
  | `:data` | 567 | 1 | 3 |
  | `:p2p` | 35 | 3 | 0 |
  | `:engine` | 24, dont `EngineParityTest` 16 (moteur natif inchangé) | 0 | 0 |

- les nouveaux : `ReliefTilesTest` 2 (relief, `9fd21b52`) et `ReliefInterceptorTest` 1 (`:data`) ;
  `FramingFollowTest` 1 (« Sans réseau », `525b7adb`) et `ThumbnailUrlTest` 1 (`:app`) ;
- `CI=true ./gradlew help` : vert (les sources correspondent à `version.properties`) ;
- pas d'émulateur dans la session cloud : la lecture ▶ et la mémoire pendant la lecture, le cadrage d'une position
  reçue en « Suivi » et l'image de « Ombre du soleil » l'outil ouvert reviennent à l'essai de la session maître.

Version 0.4.1214 sur GitHub :

- Commit `4d3196ca` (0.4.1214) poussé sur `claude/determined-bell-eysbyw` ; run « CI » n° 760 (49706704273) **vert**.
- Build : style, lint et tests verts ; APK de debug et de release signés « CN=ToolMap, OU=JRRocks ».
- Contrôle sur émulateur (API 34, `tools/emulator/smoke.sh`), APK de release puis de debug :
  - démarrés au premier plan, sans plantage ni ANR ;
  - moteur natif aux commandes (`abi=4`, x86_64), puis mesuré contre le code Kotlin : gain de 1,5 à 56 selon l'étape ;
    l'ombre du relief à 1,7 et la vue d'ici à 1,1 ;
  - textes vus à l'écran : la carte, la barre du bas, l'accueil du tuto guidé (« Bienvenue dans ToolMap ») et les
    écrans du partage ;
  - feuilles « Position reçue » ouvertes, chacune avec ses deux tuiles « Enregistrer comme waypoint » et
    « Copier les coordonnées » : lien `geo:`, page d'une position, réouverture, partage de texte ; « 3 positions dans
    ce texte » et « Aucune position dans ce texte » ;
  - la carte « Ouvrir par défaut » au-dessus de la feuille de la page d'une position ;
  - marques de « Soleil et vue » dessinées sur la carte : épingle, œil, ligne de A à B ;
  - « OK: 101 screens of the « Opération » mode » ;
  - « OK: 17 screens of the barometer taken in barometer/, the alert checked (0 warnings) ».
- Aucune release publiée (« No release APK in android-0.4.1214 (publish: skipped) »).
- Artefacts : `toolmap-debug-apk` n° 16959771837, `emulator-check` n° 16959479244.
- Ce contrôle ne lance pas la lecture ▶ de « Soleil et vue » et ne suit pas la position : la mémoire pendant la
  lecture, le cadrage d'une position reçue en « Suivi » et l'image de « Ombre du soleil » l'outil ouvert reviennent à
  l'essai de la session maître.

Version 0.4.1215 (⌄ des panneaux, § 3.24 ; aucune branche réunie de nouveau), en local :

- les 9 tests nouveaux, rouges avec le code d'avant (`PanelFoldTest` : 8 sur 15 en échec ; `SaveAreaPanelTest` : 1 sur
  4), verts après la correction `5a638134` ;
- tests de `:app` des paquets touchés (`datalayers`, `maps`, `print`, `relief`, `photos`, `map`, `download`) : 486
  dans 75 classes, aucun échec (99 rendus sautés) ;
- `./gradlew spotlessApply` seul : rien à remettre en forme ;
- `./gradlew check assembleDebug` : **vert** en 6 min 30 s (« version 0.4.1214 → 0.4.1215 »), aucun échec, lint
  vert, APK `ToolMap-debug-0.4.1215.apk` :

  | Module | Tests | Sautés | Nouveaux |
  |---|---|---|---|
  | `:core` | 1924 (relancés : `SilentFailureTest` et `RegexPortabilityTest` lisent le code de l'application) | 4 | 0 |
  | `:app` | 1248 | 346 | 9 |
  | `:data` | 567 (à jour, sources inchangées) | 1 | 0 |
  | `:p2p` | 35 (à jour) | 3 | 0 |
  | `:engine` | 24, dont `EngineParityTest` 16 (à jour ; moteur natif inchangé) | 0 | 0 |

- `CI=true ./gradlew help` : vert (les sources correspondent à `version.properties`) ;
- premier push (`43b2b1ba`) : run « CI » n° 764 (49729947130) **rouge** dans `:data` :
  `ReliefTilesTest.aPlaybackComputesFewShadowsAtOnce`, « java.util.ConcurrentModificationException » dans
  `HashMap.merge` (§ 3.24) ; corrigé dans le test (`d8ee98a1`, les deux lignes de `ea577c65`) ;
- après cette correction : `:data` (567, 1 sauté) vert ; `ReliefTilesTest` (10) vert trois fois de suite
  (`--rerun`), au plus deux ombres calculées à la fois ; `./gradlew spotlessApply` seul : rien à remettre en forme ;
  `./gradlew check assembleDebug` : vert, à jour, version inchangée (le test est hors de l'empreinte) ;
  `CI=true ./gradlew help` : vert ;
- pas d'émulateur dans la session cloud : « Imprimer à l'échelle » défilé puis réduit, rouvert par ⌃ et par sa bande,
  et « Enregistrer une zone » avec « Données » dépliée, réduit puis rouvert, reviennent à l'essai de la session maître.

Version 0.4.1216 (choix par défaut, relief, pente, mise à jour, « Sans réseau », interface, sortie et photos réunis,
P41.4.6, § 3.25), en local :

- tests nouveaux, rouges avant leur correction, verts après : `LegendCornerTest` (7 ; 7 sur 10 vérifications en échec
  avec la disposition d'avant), `BandTitleTest` (3, puis « a title that holds keeps the size chosen in Android,
  whatever the text size » : « × 1.3. Expected 148.5 … actual 146.5 » avant `ShrinkToFit`), `TopBarSubtitleTest`
  (+ 1), `TurquoiseTest` (4 : 4,44:1 sur le gris des encadrés avant), `MapsViewModelTest` (+ 1, « Altitudes soleil
  vue is checked too while the turnaround time is on, and can still be unchecked » : « checked with the turnaround
  time » avant) ;
- après la pente : `:core` `*MassifLabels*` (7), `:app` `*ZoneSheet*`, `*LegendCorner*`, `*PanelFold*`,
  `*AvalancheBanner*` (41, 2 rendus sautés) : verts ;
- après la sortie et les photos : 71 tests de leurs paquets (`PointApps`, `SearchScreen`, `ShareScreens`,
  `TracksScreens`, `LibraryCreate`, `AlertController`, `Turnaround*`, `RedNight*`, `PointLinks`) : `PointAppsTest`
  rouge par la réunion (ToolMap exclu de la liste en plus de Google Maps, § 3.25), mis à jour, puis vert ;
- `./gradlew spotlessApply` seul avant chaque build ;
- `./gradlew check assembleDebug --continue` : vert après la pente et l'interface (8 min 39 s) ; après la sortie et
  les photos, rouge sur `ReliefToolTest.viewAndLineOfSight` seul (§ 3.25 : test du relief qui lisait la carte avant
  sa publication ; vert quatre fois seul et trois fois sous charge avant la réparation), puis **vert** en 4 min 42 s
  (« version 0.4.1215 → 0.4.1216 », `version.properties` remis d'abord à la 0.4.1215 poussée pour garder ce numéro),
  lint vert, moteur natif compilé, APK `ToolMap-debug-0.4.1216.apk` :

  | Module | Tests | Sautés |
  |---|---|---|
  | `:core` | 1928 | 4 |
  | `:app` | 1284 | 346 |
  | `:data` | 565 (2 de moins : le test de `followsMap` retiré, § 3.25) | 1 |
  | `:p2p` | 35 | 3 |
  | `:engine` | 24, dont `EngineParityTest` 16 (moteur natif inchangé) | 0 |

- `CI=true ./gradlew help` : vert (les sources correspondent à `version.properties`) ;
- pas d'émulateur dans la session cloud : le contrôle sur émulateur est celui du run « CI » de la dernière ligne ; la
  pastille « Légende » au coin, + et − sous elle et les titres des bandes ont été comparés aux aperçus dessinés par
  des rendus du code (Robolectric), identiques au pixel sauf l'écart corrigé par `ShrinkToFit` (§ 3.25).

Version 0.4.1217 (dernier soleil pour l'heure de demi-tour, radio LoRa et couverture réunies, § 3.26), en local :

- tests nouveaux : `ArrivalTerrainTest` (4), `TurnaroundReliefTest` (5 ; avec le raccord remplacé par « sans
  altitudes », 3 sur 4 en échec : « expected LAST_SUN but was SUNSET »), `SearchScreenTest` « Ouvrir avec » en nuit
  rouge (+ 1 ; rouge avant la correction : un `Toast` montré) ; tous verts après ;
- après la réunion de « Sans réseau » et de la couverture : 182 tests des paquets touchés (centre de la carte,
  stockage, téléchargement, partage, radio, données, mesure), 26 rendus sautés, 0 échec ;
- `./gradlew spotlessApply` seul ;
- `./gradlew check assembleDebug` : **vert** en 8 min 21 s (« version 0.4.1216 → 0.4.1217 »), lint vert, moteur natif
  compilé, APK `ToolMap-debug-0.4.1217.apk` :

  | Module | Tests | Sautés |
  |---|---|---|
  | `:core` | 1953 | 4 |
  | `:app` | 1310 | 346 |
  | `:data` | 566 | 1 |
  | `:p2p` | 35 | 3 |
  | `:engine` | 24, dont `EngineParityTest` 16 (moteur natif inchangé) | 0 |

- `CI=true ./gradlew help` : vert ;
- pas d'émulateur dans la session cloud : le contrôle sur émulateur est celui du run « CI » de la dernière ligne.

Version 0.4.1218 (favori « Couverture », P41.5.4, D2 bis, « Sans réseau » réuni, § 3.27), en local :

- tests nouveaux ou changés, rouges avant le code, verts après : `WorkspaceTest` (+ 1, et les trois favoris fournis),
  `CouvertureFavoriteTest` (3), `MapsRootPanelTest` (« Zones enregistrées »), `CreditsAbovePanelTest` (+ 2 : panneau
  qui grandit, et le comportement d'avant en témoin) ; `CoverageUnionTest` (3, vérification de P41.5.4, verts au
  premier passage : le code de la couverture tenait déjà les critères) ;
- `./gradlew spotlessApply` seul ;
- `./gradlew check assembleDebug` : rouge au premier passage sur les tests qui comptaient deux favoris fournis
  (`RandoHiverBulletinTest` 2, `RandoHiverPanelTest` 3, `ShareFavoritesTest` 1 : « 1 coché sur 4 ») ; mis à jour
  pour trois (« 1 coché sur 5 », « Rando Hiver » cherché par son id et non plus en dernier), puis **vert** en 6 min 19 s
  (« version 0.4.1217 → 0.4.1218 »), lint vert, moteur natif compilé, APK `ToolMap-debug-0.4.1218.apk` :

  | Module | Tests | Sautés |
  |---|---|---|
  | `:core` | 1957 | 4 |
  | `:app` | 1319 | 346 |
  | `:data` | 566 | 1 |
  | `:p2p` | 35 | 3 |
  | `:engine` | 24, dont `EngineParityTest` 16 (moteur natif inchangé) | 0 |

- `CI=true ./gradlew help` : vert ;
- pas d'émulateur dans la session cloud : le contrôle sur émulateur est celui du run « CI » de la dernière ligne ;
- run 785 (`241f5519`) : **rouge**, un seul test, `BackupViewModelTest` « confirming unpacks the backup aside and waits
  for the restart » (« Timed out waiting for: pending ») ; vert en local. Cause trouvée dans le test, pas dans le code
  P41 : il appelait `confirm()` dès l'aperçu montré, avant que la vérification ne lève `busy`, et `confirm` est alors
  ignoré (§ 5, point 30). Correction : `previewShown()` attend l'aperçu et la fin de la vérification (quatre tests) ;
  `BackupViewModelTest` 12 sur 12 en local. Pas relancé : corrigé, puis repoussé.
- run 786 (`d909515f`) : **vert** ; contrôle sur émulateur (API 34) : APK de release puis de debug installés et
  lancés, sans plantage ni ANR, moteur natif aux commandes (« native=1 state=active »), écran d'accueil (« Bienvenue
  dans ToolMap », cartes conseillées) et page du partage lus dans le journal du job ; APK signés « CN=ToolMap,
  OU=JRRocks » ; aucune release (`.conception-privee`).

## 7. Pour l'utilisateur : ce qui a changé depuis la 0.4.1209

Ce que vous verrez ou pourrez essayer sur votre téléphone avec la version d'essai 0.4.1218, par rapport à la 0.4.1209.
Une ligne marquée « (choix par défaut) » a été décidée sans votre réponse, sur la recommandation de la session qui
l'a codée : c'est elle qu'il faut regarder en premier. Les listes complètes de chaque fonction sont dans le rapport de
sa session (« Pour l'utilisateur : ce qui a changé »).

**Partout sur la carte (version d'essai)**
- La pastille « Légende » est au coin en haut à droite, sur la ligne de la position, comme dans l'aperçu (choix par
  défaut).
- Avec l'enregistrement d'une trace, elle se met sous la pastille de l'enregistrement (choix par défaut).
- Sur un écran étroit, ou avec la position en degrés, minutes, secondes et un texte agrandi, elle passe sous la
  position, toujours à droite (choix par défaut).
- Un panneau de la carte ouvert, + et − (et la boussole) restent à côté de la position, sous la pastille « Légende »
  (choix par défaut).
- Le bandeau du risque d'avalanche et un panneau ouverts ensemble sur un petit écran : le ✕ du bandeau le range dans
  la pastille « Légende » et rend la place au panneau, comme aujourd'hui (choix par défaut).
- Le titre d'un panneau qui ne tient pas sur sa ligne avec un texte agrandi rapetisse juste ce qu'il faut, au lieu de
  finir par « … » ; un titre qui tient garde sa taille (choix par défaut).
- Le ⌄ d'un panneau, à côté du ✕, le réduit à sa bande de titre sans le fermer ; un toucher sur la bande, ou ⌃, le
  rouvre tel qu'il était (même endroit dans la liste, mêmes parties dépliées, même recherche). Cela vaut pour les
  douze panneaux de la carte.
- Aucun panneau ne passe plus sous les pastilles du haut, même sur un petit écran avec un texte agrandi : le panneau
  rapetisse, et + et − se placent à côté des pastilles quand il y a la place.
- « La carte suit » (panneau « Positionnement ») : les quatre boutons ne sont plus coupés avec un texte agrandi ; ils
  passent sur deux rangées quand les mots ne tiennent plus sur une.
- « Traces et waypoints » : les nombres sous le titre rapetissent pour rester sur une ligne.
- En thème clair, un seul turquoise foncé pour les chiffres dans les ronds et les liens (choix par défaut) ; la
  pastille de valeur (« dès 35° ») garde son vert foncé.
- Les crédits des cartes restent au-dessus d'une feuille ouverte, dès son ouverture, et quand elle grandit (après un
  changement de thème, « Réseau mobile » ouvert, ils ne passent plus derrière son coin).
- Après un changement de thème ou de taille du texte, la carte reste où elle était, sans glisser.

**Pente, avalanche, zone et saison**
- Sous les barres d'altitude et de pente, « centre 1854 m » passe sous le repère quand la place manque.
- La pastille de valeur (« toutes », « dès 35° ») est en vert foncé en thème clair, texte et crayon compris.
- Le ✕ du bandeau du risque le range dans la pastille « Légende ».
- Avec un texte agrandi, l'avertissement du bandeau n'est plus coupé.
- Les chiffres des massifs restent sur leur massif quand la carte glisse pour un outil (Itinéraire, Mesure, Soleil et
  vue).
- « Zone du calque » : sur un écran étroit avec un texte agrandi, « appliqué tout de suite » passe sous Dedans |
  Dehors au lieu d'être coupé (choix par défaut).
- « Zone du calque » : avec un texte deux fois plus grand, les noms des onglets Pays, Massif, Croquis sont un peu
  réduits pour rester entiers (choix par défaut).

**Soleil, ombre du relief, vue d'ici**
- ▶ fait défiler la journée dans « Soleil et vue », une minute par seconde ; ‖ l'arrête ; il s'arrête seul au coucher.
- Pendant le défilement, l'ombre de l'heure d'avant reste à l'écran jusqu'à ce que la suivante soit prête : la carte ne
  se vide plus entre deux pas, et le téléphone ne manque plus de mémoire.
- « Maintenant » devient un bouton rond ↻.
- Les directions du soleil s'écrivent avec les lettres de l'application (SSW, SW, W…).
- Une heure dorée cachée par le relief s'écrit en gris foncé avec « caché ».
- La date entière ne recouvre plus les flèches ‹ › sur un petit écran ; sous le curseur, « 24:00 » cède la place à
  l'heure du coucher.
- La rangée du jour est un peu plus serrée : ▶ a la taille des flèches, et « 30 septembre » tient sur un petit écran
  avec un texte agrandi (choix par défaut).
- « Enregistrer une zone » : la case « Altitudes (soleil, vue) » est cochée aussi quand « Heure de demi-tour » est
  allumée, et reste décochable.

**Couverture mobile et zones de quiétude**
- « Cartes et calques » : un troisième favori fourni, « Couverture », après « Rando été » et « Rando Hiver » :
  OpenStreetMap, le réseau mobile, le risque d'avalanche, les zones de quiétude et l'ombre du soleil, l'ombre au-dessus
  de tout. « Rétablir » le ramène avec les deux autres.
- « Hors ligne… » : l'interrupteur qui montre les zones enregistrées s'appelle « Zones enregistrées » (choix 18
  a de la conception).
- La barre des mois d'une zone de quiétude est en vert foncé, lettres blanches.
- Le bord du bouton de l'opérateur est plus visible.
- Quand le fichier des antennes ou les cartes de l'ARCEP n'ont pas pu être téléchargés, l'encart le dit et propose
  « Réessayer ».
- Le nom d'une zone s'écrit en entier ; le titre des fiches de « Cartes et calques » passe sur deux lignes au plus.
- Téléchargements : une zone enregistrée avec le réseau mobile a une étape de plus, « Calcul du réseau mobile ».
- « Zones affichées » et « Réseau affiché » : des données trop anciennes ont leur date en rouge et « Mettre à jour »
  (choix par défaut) ; Stockage : une ligne « Données ouvertes » (choix par défaut).
- Menu du point central, calque « Réseau mobile » affiché : « Free : bon · tous les réseaux : bon ▾ », « Réseau le
  plus proche », « Tous les opérateurs ici », ou « Calculer ici » là où rien n'est calculé.
- Partage : « Dernière position sans réseau (calcul) » sous un membre silencieux, là où le calcul dit qu'aucun
  réseau ne passe (choix par défaut).
- Le fichier des antennes et les cartes de l'ARCEP ne sont pas encore publiés (ils le seront avec votre accord) :
  d'ici là, « Calculer ici » dit « … n'a pas pu être téléchargé ».

**Demi-tour, même chemin, veilleur**
- Le réglage « Réinitialiser les statistiques du segment » dit ce qui se passe après une pause ; une coupure du GPS ne
  remet plus les statistiques à zéro.
- Pendant le retour, la feuille « Heure de demi-tour » ne montre plus qu'une ligne, « Retour au départ ».
- « Suivre cette trace » sur la trace en cours d'enregistrement lance aussi « Retour au départ », et l'arrivée n'est
  plus annoncée dès le départ (choix par défaut).
- L'heure de demi-tour vise le dernier soleil derrière les crêtes au point d'arrivée, lu sur les altitudes autour de
  lui (jusqu'à 60 km) ; sans altitudes, le coucher du soleil, et la feuille le dit ; avec une partie seulement, la
  feuille dit jusqu'où le relief est pris en compte.
- Les altitudes retrouvées pendant la sortie (réseau revenu) : l'heure passe au dernier soleil aussitôt ; quand une
  partie seulement est lue, elle est relue toutes les 5 minutes (choix par défaut).

**SMS, position reçue, radios LoRa**
- La feuille « Position reçue » s'ouvre à pleine hauteur, avec des tuiles de même taille et des icônes alignées.
- La carte cadre la position reçue dans la place laissée par la feuille ; le point reçu n'est jamais sous les
  pastilles.
- Ce cadrage arrête le suivi de votre position, comme un glissé de la carte.
- Avec un texte deux fois plus grand, les noms des tuiles de « Position reçue » ne sont plus coupés (trois lignes au
  plus) ; sur un écran trop court, la feuille défile. Au premier lien ouvert avec la carte « Ouvrir par défaut », le
  point reçu n'est plus sous les pastilles.
- En thème clair, les pastilles numérotées, les marqueurs de la carte et le lien du SMS sont d'un turquoise plus foncé.
- Réglages du partage ▸ « Sans réseau » ▸ « Radio LoRa (MeshCore) » : associer une radio MeshCore en Bluetooth, sa page
  (état, batterie, canal du groupe, radios entendues, rythme d'envoi, « Oublier cette radio »).
- Votre position part aussi par la radio, sans relais, toutes les 2 min si vous avez bougé de plus de 25 m, au moins
  toutes les 10 min ; l'alerte au groupe part aussi par les relais (plusieurs choix par défaut : voir le rapport de
  « Sans réseau »).
- Page du partage : la carte « Radio LoRa reliée », sous les blocs « Vous veillez sur … » quand il y en a (choix par
  défaut) ; un membre entendu par la radio est « Par la radio ».
- Il faut deux radios et leur micrologiciel pour l'essayer : la liste est dans le rapport de « Sans réseau ».

**Photos des waypoints**
- « Nouveau waypoint » : avec un texte agrandi, les boutons se placent l'un sous l'autre.
- Fiche d'un waypoint : « Ouvrir avec » à la place de « Modifier » ; « Modifier » est en tête du menu ⋮.
- « Ouvrir avec » d'un waypoint ouvre l'application choisie dans Réglages ▸ Carte ▸ « Ouvrir les positions avec », ou
  vous laisse choisir ; Waze et Google Maps démarrent le guidage jusqu'au point.
- Google Maps guide à pied (choix par défaut).
- La tuile dit « Ouvrir avec » même quand une application est choisie dans les réglages (choix par défaut).
- Sans application de cartes sur le téléphone, la tuile reste et un message le dit (choix par défaut).
- « Ouvrir avec » du centre de la carte ne change pas : il montre le point, sans guidage (choix par défaut).
- « Ouvrir avec » aussi dans le menu ⋮ d'un membre du groupe et d'un résultat de recherche (choix par défaut).
- Avec TalkBack, le bouton « Nouveau » replié en (+) se lit « Nouveau » (choix par défaut).
- En nuit rouge, « Ouvrir avec » sans application de cartes le dit au bas de l'écran, en rouge, au lieu d'un message
  du système.

**Mode nuit rouge, tuto guidé ; mise à jour ; baromètre**
- Rien de nouveau à voir depuis la 0.4.1209 : leurs sessions ont fini leur code avant elle. Leurs listes complètes
  sont dans leurs rapports.

Version d'essai 0.4.1218 prête pour l'essai : commit `d909515f`, run « CI » n° 786 vert (contrôle sur émulateur compris).

## État à l'arrêt (16/12/2026)

Arrêt demandé par l'utilisateur, transmis par la session maître : « Wrap up tout les sous session, nous allons passer
à 1 seul session. Ne fini pas les projets, écrit juste ou chaqu'un en est. » Rien de nouveau n'est commencé ; la
version complète n'est pas faite. Aucun travail en cours hors commit : l'arbre de travail est propre.

**Dernier commit de code et sa CI** : `d909515f`, version **0.4.1218**, run « CI » n° 786 **vert**, contrôle sur
émulateur compris (APK de debug, artefact `toolmap-debug-apk` n° 16987116494, effacé au prochain run d'une autre
branche). Puis `18da71f4` (rapport et journal, `[skip ci]`) et le commit de cette section (`[skip ci]`). Aucune
release : `.conception-privee` est à la racine.

**Réuni dans la 0.4.1218** (relevé à l'arrêt, `git merge-base --is-ancestor`) :

| Fonction | Branche | Dernier commit de la branche | Dans la 0.4.1218 |
|---|---|---|---|
| pente, avalanche, zone, saison | `claude/modest-albattani-z1ltvt` | `59b3de28` | oui (avec d9456738 et 45fd812d) |
| baromètre | `claude/laughing-babbage-4z941r` | `d52e49f6` | oui |
| couverture, zones de quiétude | `claude/epic-cannon-mlnbm6` | `49c50369` | oui (code `f2864ce5`) |
| soleil, ombre du relief, vue d'ici | `claude/loving-wright-hqyz7u` | `0931253c` | oui (`7b81899e` compris) |
| demi-tour, même chemin, veilleur | `claude/charming-albattani-nkz5by` | `854132a2` | oui |
| SMS, position reçue, radios LoRa | `claude/sleepy-edison-ss1iyy` | `7a917cff` | jusqu'à `e685b9b6` ; **pas** `7a917cff`, qui ne change que son rapport (§ 39, `[skip ci]`) : rien de code ne manque |
| photos des waypoints | `claude/brave-lamport-0fusmm` | `b19588de` | oui |
| nuit rouge, tuto guidé | `claude/amazing-wright-zbaqpk` | `eacd3bd9` | oui |
| mise à jour, APK plus léger | `claude/eager-fermi-sh7zkz` | `c930c11f` | oui |

`claude/peaceful-brahmagupta-xv1a4h` (abandonnée) n'a jamais été réunie.

**Raccords faits dans la version d'essai** (pas dans les branches) : légende commune ; panneaux au-dessus de la barre ;
P41.4.4 à P41.4.6 (ombre du soleil dans la pile) ; P41.6.8 (dernier soleil du relief pour l'heure de demi-tour) ;
favori fourni « Couverture » (P41.12.11, ADR-170) et « Zones enregistrées » ; vérification de P41.5.4
(`CoverageUnionTest`) ; D2 et D2 bis (crédits au-dessus des panneaux) ; défauts de réunion décrits aux § 3.1 à § 3.27.

**Commencé et non fini** : rien dans cette branche. Dans les branches, d'après leurs rapports :
- couverture : P41.12.9 (calage du mode Calculé sur les cartes de l'ARCEP, données injoignables en session cloud) ;
  P41.12.2 et P41.12.7 : fichier des antennes (`donnees-anfr-<date>`) et cartes de l'ARCEP (`donnees-arcep-<trimestre>`)
  **à publier seulement avec l'accord de l'utilisateur** (ADR-124, ADR-173) : sans eux, le réseau mobile, et donc le
  favori « Couverture », ne montre rien de calculé ;
- interface : les six images du tour guidé attendent l'accord de l'utilisateur ;
- « Sans réseau » : radio LoRa jamais essayée avec une vraie radio (deux radios MeshCore nécessaires) ;
- relief : P41.5.3 attendait une capture de l'émulateur à l'essai.

**Ce qui reste pour la version complète** :
1. relever la dernière ligne du rapport de chaque branche (toutes disent « Code prêt pour l'essai », la pente et la
   couverture un peu plus haut dans le rapport) et réunir tout commit de code nouveau, CI verte ;
2. un nouvel essai sur l'émulateur par la session qui reprend : favori « Couverture », « Réseau mobile » ouvert puis
   changement de thème (D2 bis), position reçue à la police 2,0, R1 (carte ≈ 90 dp plus bas après un changement de
   thème, non reproduit, piste au § 3.26) ;
3. un numéro nouveau (0.4.1219 et suivants), puis la liste « Pour l'utilisateur : ce qui a changé depuis la 0.4.1209 »
   par fonction (§ 7, déjà tenue à jour jusqu'à la 0.4.1218) et la dernière ligne « Version complète prête pour
   l'essai : 0.4.… ».

**À reporter sur `main`** : la correction de `BackupViewModelTest` (`d909515f`, § 5 point 30) : `previewShown()`
attend l'aperçu **et** `busy == null` avant `confirm()` (quatre tests) ; code d'avant P41, il échoue au hasard sur une
machine chargée. Aussi, pour information (§ 3.27) : deux suppressions de favoris au même instant peuvent perdre l'une
des deux dans `hidden-builtins.txt` (`WorkspaceStore.delete`, code d'avant P41, invisible dans l'interface).

**Pièges pour reprendre** :
- `version.properties` : plage de la version d'essai 0.4.1200 et suivantes ; à chaque réunion, prendre **la nôtre**
  (`ours`). Lancer `./gradlew spotlessApply` **seul**, puis `./gradlew check assembleDebug`, puis `CI=true ./gradlew
  help` avant de pousser. Les tests et `docs/` ne changent pas l'empreinte : un commit de tests seuls garde le numéro.
- Réunions : `merge` seulement (jamais de rebase ni de push forcé), `git rerere` activé, style `zdiff3`. Une
  résolution « les deux » peut couper une fonction en deux : relire la fin des blocs. Documents : les deux côtés ;
  plages d'ADR distinctes.
- Ne jamais pousser sur les neuf branches, ni sur `main`, ni sur `conception/groupes-hierarchiques`.
- Un push sur la branche annule le run en cours de la même branche : attendre la fin d'un run avant le push suivant.
  L'étape « Delete old artifacts » efface l'artefact des autres runs : la dernière ligne du rapport donne le seul qui
  reste.
- Les hauteurs de panneaux lues par les crédits passent par `Modifier.onHeightForChrome` (`MapChromeLayout.kt`) :
  un nouveau panneau de la carte doit l'utiliser, pas `onSizeChanged`, sinon D2 bis revient.
- Un test qui compte les favoris fournis compte maintenant **trois** (« Rando été », « Rando Hiver », « Couverture »).
- Nuit rouge : les fenêtres Compose passent par les enveloppes de `ui/theme` (ADR-221) ; un message de l'application
  passe par `LocalScreenMessage`, jamais par un `Toast`.
- Moteur natif : rien n'a changé dans `:engine` depuis la réunion ; `EngineParityTest` 16 sur 16.
- Les journaux de build locaux montrent des refus du proxy pour `tiles.toolmap.local` : c'est l'hôte fictif des
  tests, sans conséquence.
- Messages de cette session vers la session maître refusés (session sur l'ordinateur de l'utilisateur) : tout est
  dans ce rapport et dans `docs/JOURNAL.md`.
- Commits : identité `JRRocks <314636139+JRRocks@users.noreply.github.com>`, préfixe `[P41]` ; rien de privé.

Arrêt : version d'essai 0.4.1218 (commit `d909515f`, run « CI » n° 786 vert), version complète non faite.
