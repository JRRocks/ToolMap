# P41 · Version d'essai pour le téléphone : rapport

Branche `claude/determined-bell-eysbyw`, partie de `conception/groupes-hierarchiques`. Demande de l'utilisateur à la
session maître, le 2026-12-14 : « Me coder des versions testable sur mon propre téléphone, même si des
questions/changement sont à venir ». Une seule version d'essai qui réunit le dernier commit vert en CI des neuf branches
de codage P41, refaite à la demande (« Refais la version d'essai »), numéros 0.4.1200 et suivants. La 0.4.1201
n'ajoute aucune fusion : elle code le liant que seule cette branche réunit, la légende commune des couches (§ 3.9). La
0.4.1202 n'en ajoute pas non plus : elle rend rouge, en mode nuit, le calendrier de « Saison du calque » (§ 3.10). La
0.4.1203 réunit, à la demande de la session maître, le dernier commit vert de l'interface (`7288c5b7` : ses enveloppes
des sélecteurs de date et d'heure, et sa garde étendue), qui remplace l'enveloppe de la 0.4.1202 (§ 3.10).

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
demande de la session maître (§ 3.10) ; les autres branches restent au commit du tableau jusqu'à « Refais la version
d'essai ».

## 2. Pour l'installer (session maître)

- APK : l'APK de debug du run vert 669 (artefact `toolmap-debug-apk` n° 16798108525,
  `https://github.com/JRRocks/ToolMap/actions/runs/49360951121/artifacts/16798108525`, connecté à GitHub ; zip qui
  contient `ToolMap-debug-0.4.1203.apk`), identifiant `fr.toolmap`, numéro de build 401203, signé par la CI avec la clé
  de publication (`app/build.gradle.kts`, type `debug`, ADR-047 ; étape « Show the signer of the APKs » du run,
  « CN=ToolMap ») : il s'installe par-dessus la 0.4.292 du téléphone, et par-dessus les 0.4.1200 et 0.4.1201, données
  gardées. Aucune release : le marqueur `.conception-privee` est gardé à la racine, la CI ne publie rien. (Les
  artefacts des runs 652 et 663, 0.4.1200 et 0.4.1201, ont été effacés par les runs suivants ; la 0.4.1202 n'a pas eu
  de run à elle, § 6.)
- L'étape « Delete old artifacts » de chaque run de la CI, toutes branches, efface les artefacts `toolmap-debug-apk`,
  `reports` et `emulator-check` des autres runs du dépôt (seul le dernier reste, `docs/specs/release.md` § 1) : le run
  653 de la couverture, en cours quand ce rapport est écrit, effacera celui du run 652 en arrivant à cette étape. Le
  télécharger tout de suite ; sinon, le repli du point suivant. Il en va de même de celui du run 669 au prochain run
  d'une autre branche.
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

**Question 4 : IGN Pentes « selon le bulletin » dans la légende.** Sa section n'a pas d'aperçu ; la réponse « Pente
21 » dit « comme le risque ».
1. (recommandé, dans la version d'essai) Comme le risque : « IGN Pentes · bulletin Mont-Blanc » et « Bulletin », les
   quatre classes de son bandeau, la ligne des opacités, la source (`img/legende-ign-pentes.png`) ; sans bulletin
   valable, pas de section, comme pas de bandeau (la couche garde partout l'opacité de sa fiche).
2. Sans bulletin valable, la section grise que propose la spec de la pente (§ 5.12 : les quatre classes et « Opacité
   30 % partout : aucun bulletin valable » sur fond gris), à montrer d'abord en aperçu, comme le demande la spec.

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
3. **Soleil, ombre du relief, vue d'ici** (`claude/loving-wright-hqyz7u`) : le calque « Ombre du soleil » de la pile
   n'est codé dans aucune branche, alors que le rapport du relief donne prêtes pour l'essai P41.4.4 (« l'ombre de
   maintenant dans le favori « Couverture », au pas de 5 minutes ») et P41.4.5 (« ligne « Ombre du soleil » au
   catalogue, dans le groupe « Données ouvertes » ») : seul l'outil « Soleil et vue » dessine l'ombre
   (`ReliefOverlay`, hors de la pile). La légende de la version d'essai a sa section prête (§ 3.9) : elle attend un
   calque de source `relief-shadow` (un autre id se change dans `DataLegend.SUN_SOURCE_ID` seul), qui dise les
   altitudes manquantes par `SunFacts.missing`. Le favori « Couverture » (P41.12.11, couverture) l'attend aussi. Le
   reste de la légende (risque, IGN Pentes, bandeau caché sous la pastille), qu'aucune branche n'avait codé, l'est dans
   la version d'essai (§ 3.9) : la pente et les couches n'ont rien à y refaire.
4. **Nouveautés** : `app/src/main/assets/nouveautes.md` n'a que les lignes de la mise à jour (2026-12-13). Les
   sessions écrivent leurs lignes dans une section « Nouveautés » de leur rapport, sans créer le fichier (consigne de
   la session maître, 2026-12-14) ; la version d'essai les réunira à la prochaine refonte (déjà écrites : relief § 33,
   SMS § 28) et n'en invente aucune.
5. **Dialogues et menus de la pente et de la sortie en style « Crête »** (§ 3.6) : à comparer à leurs aperçus validés.
6. **Mode nuit rouge** (`claude/amazing-wright-zbaqpk`) : sa garde étendue et ses enveloppes des sélecteurs sont dans
   la version d'essai (0.4.1203, § 3.10). Le § 3.4 de `docs/specs/red-night-mode.md` peut nommer le sélecteur de
   photos d'Android et l'appareil photo des photos des waypoints, écrans du système qui restent hors du rouge.
7. **Sortie et photos des waypoints** (`claude/charming-albattani-nkz5by`, `claude/brave-lamport-0fusmm`) : leurs
   boutons pleins appellent le `Button` de Material, que la garde du mode nuit refuse dans la version d'essai ; ils y
   passent par `PillButton` (§ 3.10). Pour information : un nouveau bouton plein dans ces branches gagnera à passer par
   les boutons du thème (`fr.toolmap.ui.theme`), sinon chaque version d'essai le reprendra.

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

Code prêt pour l'essai : version 0.4.1203, commit e62db371, run « CI » n° 669 vert (contrôle sur émulateur compris).
