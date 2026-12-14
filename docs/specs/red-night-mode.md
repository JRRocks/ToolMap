# Mode nuit rouge (P41.16, proposition A7)

> Conception du 2026-12-08, session cloud (branche `claude/wonderful-sagan-hkhxqz`). **Choix de l'utilisateur reçus le
> 2026-12-08** (page de choix ; réponses écrites mot pour mot sous chaque question de
> `docs/previews/p41-interface/questions.md`) : **1 b** (carte en négatif), **2 a** (le même interrupteur, choix dans
> Réglages), **3 d** (jamais d'automatisme), **4 a** (barres masquées pendant le rouge), **5 a** (luminosité du
> téléphone, curseur pour baisser), **12 b** (couleurs telles quelles). Ce document décrit la conception retenue.
> Aperçus : `docs/previews/p41-interface/nuit-rouge.html` ; images retenues `q1-b`, `q2-a`, `q2-a-off`, `q2-reglages`,
> `q2-reglages-carte-sombre`, `q4-a`, `q12-b`, les autres marquées « non retenu ». `q2-reglages` a été refaite après les
> réponses 1 b et 3 d, et `q2-reglages-carte-sombre` ajoutée : **validées le 2026-12-09** (question 18, réponse a :
> « a, les deux images conviennent » ; § 3.8). Rien n'est codé ; le passage au code vient de la session principale, et
> chaque écran codé se compare à son aperçu validé (CLAUDE.md, « aperçu validé AVANT le code »). Rapport de la session :
> `docs/previews/p41-interface/rapport.md`.

## 1. Le besoin

Proposition A7 du 07/12, retenue « à faire » (`docs/plan-propositions-2026-12.md` § 3.8) : « Aujourd'hui : le mode nuit
assombrit seulement les cartes. Proposition : tout l'écran en rouge sombre, cartes et menus, pour garder la vision de nuit :
départ de nuit en ski de randonnée, bivouac, observation. Limites : les couleurs des calques ne se distinguent plus : c'est
voulu, on lit le relief et les traces. »

L'œil adapté à l'obscurité voit surtout avec les bâtonnets, presque insensibles au rouge profond : une lumière rouge et
faible ne défait pas l'adaptation (vingt à trente minutes pour la retrouver), une lumière blanche, verte ou bleue si. Il
faut donc qu'**aucun** pixel de ToolMap ne sorte en vert ou en bleu : ni la carte, ni les menus, ni les icônes, ni le
point de position.

## 2. Aujourd'hui (0.4.293)

- Réglages `AppSettings.maps.nightMode` et `nightPercent` (20 à 90 %, pas de 10, 60 % par défaut ; F14, ADR-067) ;
  `MapDisplaySettings.darkening` vaut `nightPercent / 100` quand le mode est allumé.
- `StackToStyle.desired(stack, mapping, darkening)` multiplie `raster-brightness-min` et `-max` de chaque calque raster par
  `1 − darkening`. Seules les cartes raster s'assombrissent : traces, waypoints, point de position, cartes vectorielles,
  informations, boutons et menus gardent leurs couleurs et leur éclat (captures `q1-actuel`, `q2-actuel`).
- Interrupteur « Mode nuit » du menu principal (`map/MainMenu.kt`, sous-titres « Assombrit la carte à 60 % » et « Carte
  assombrie à 60 % ») ; curseur « Mode nuit de la carte » dans Réglages ▸ Affichage (`settings/SettingsEntries.kt`,
  « Intensité : 60 % » ; capture `q2-reglages-actuel`).
- Le mode nuit ne dépend pas du thème : en thème clair, menus, panneaux et boîtes restent blancs pendant le mode nuit
  (capture `q2-actuel-clair`).
- Réglages ▸ Affichage a déjà deux réglages utiles la nuit : « Garder l'écran allumé sur la carte » (`keepScreenOn` de la
  vue, carte seulement) et « Afficher par-dessus l'écran verrouillé » (`setShowWhenLocked`), éteints d'office.
- La carte est une `MapView` créée sans options (`map/MapViewLifecycle.kt:21`, `MapView(context)`) : MapLibre dessine
  alors dans une **SurfaceView**.

## 3. Mettre tout l'écran en rouge

### 3.1 La transformation

Chaque pixel garde sa luminosité et la porte sur le seul canal rouge :

```text
R' = 0,2126 R + 0,7152 G + 0,0722 B      G' = 0      B' = 0      A' = A
```

Ce sont les coefficients de `ColorMatrix.setSaturation(0)` d'Android, appliqués aux valeurs sRGB telles quelles, comme le
fait `ColorMatrixColorFilter`. Le blanc devient le rouge pur (255, 0, 0), le noir reste noir. Les aperçus appliquent
exactement cette matrice (`feColorMatrix`, `color-interpolation-filters="sRGB"`) à des captures de l'application réelle
(émulateur, 0.4.293 : `docs/previews/p41-captures/` de la branche `conception/groupes-hierarchiques`).

Conséquence : un fond blanc devient le rouge le plus vif. Le thème clair sous le rouge donnerait des menus et des panneaux
rouge vif (aperçu `q2-piege-clair`) : c'est pourquoi le rouge impose la palette sombre (§ 3.8).

### 3.2 Les solutions étudiées

| | Comment | Ce qui passe en rouge | Travail | Risques |
|---|---|---|---|---|
| **T1 (conseillée)** | Un filtre de couleur sur chaque fenêtre de l'application : vue racine en couche matérielle avec un `Paint` qui porte la matrice (`View.setLayerType(LAYER_TYPE_HARDWARE, paint)`) ; la carte en **TextureView** pendant le rouge (`MapLibreMapOptions.textureMode(true)` et `MapView(Context, MapLibreMapOptions)`, présents dans MapLibre 13.6.1 : vérifié dans l'AAR du cache Gradle) | Tout ce que dessine l'application : carte, traces, point de position, icônes, images, les 49 couleurs écrites en dur (20 fichiers hors du thème), les 367 dessins vectoriels (le logo et l'attribution de MapLibre sont déjà masqués : `map/MapController.kt:187`) | Petit : un point d'entrée par sorte de fenêtre (§ 3.3) ; la `MapView` recréée quand le rouge change | Coût de la TextureView et de la couche hors écran (à mesurer, P41.16.7) ; carte rechargée (≈ 1 s) à l'allumage et à l'extinction |
| T2 | Un thème Compose rouge, les tuiles recolorées par l'intercepteur, le style MapLibre recoloré (traces, symboles, textes), des copies rouges des icônes, le point de position teinté | Ce qu'on a pensé à recolorer | Gros : chaque couleur en dur, chaque image, chaque couche du style | Oublis : un seul pixel vert suffit à gêner |
| T3 (repli de T1) | Le filtre de T1 pour les fenêtres, mais la carte reste en SurfaceView : tuiles recolorées par l'intercepteur avec la matrice du moteur natif (0,31 ms la tuile, PNG 0,6 à 0,8 ms : `native-engine.md` § 4.3 ter), style vectoriel recoloré par des expressions | Tout, si le style est complet | Moyen | Tuiles recomposées en changeant de mode (recette dans l'adresse, comme les modes de fusion, ADR-111) |
| T4 (écartée) | Un post-traitement OpenGL dans MapLibre (calque personnalisé) | La carte seulement | Gros (code natif C++) | Un code natif de plus à entretenir |

Pourquoi la carte doit passer en TextureView : l'image d'une SurfaceView est composée par le système à côté de la
fenêtre (la fenêtre lui laisse un « trou ») ; un filtre posé sur les vues ne l'atteint pas. Une TextureView est dessinée
avec les autres vues et prend le filtre. Elle coûte un peu plus au processeur graphique, d'où « pendant le rouge
seulement » (décision à confirmer par la mesure de P41.16.7).

Ce que ToolMap ne peut pas faire : allumer les fonctions du système « Nuances de gris » ou « Luminosité extra-faible »
(réglages protégés du téléphone).

### 3.3 Les fenêtres à filtrer (T1)

| Fenêtre | Où | Combien |
|---|---|---|
| L'activité | `window.decorView` de `MainActivity` | 1 |
| Boîtes de dialogue `AlertDialog` | l'enveloppe `ui/theme/Controls.kt:191`, sauf les 4 écrans du mode « Opération » (`operation/OperationScreen.kt`, `OperationAdmin.kt`, `OperationLeave.kt`, `OperationEntry.kt`), qui importent celle de Material (12 appels) | 76 appels dans 37 fichiers : 1 point à changer, 4 imports à corriger |
| Menus déroulants `DropdownMenu` | enveloppe `ui/theme/Controls.kt:218`, sauf `operation/OperationScreen.kt` (1 appel, Material) | 27 appels : 1 point, 1 import à corriger |
| Feuilles `ModalBottomSheet` | importées directement dans 17 fichiers (19 appels) | une enveloppe à créer, 17 fichiers à y passer |
| `Dialog` et `Popup` nus | `share/ShareScreen.kt:1545`, `map/MapOverlays.kt:245` | 2 |
| Aperçu de l'appareil photo (scanner de QR) | `share/QrScanner.kt:43` (`PreviewView`, SurfaceView par défaut) | passer en `ImplementationMode.COMPATIBLE` pendant le rouge |

Point d'entrée : un `CompositionLocal` (`LocalRedNight`, booléen) et une petite fonction `RedNightWindow()` posée dans le
contenu de chaque fenêtre ; elle trouve la vue racine de sa fenêtre (`LocalView.current.rootView`, ou la fenêtre d'un
`DialogWindowProvider`) et lui pose ou retire la couche filtrée. Un test vérifie que chaque enveloppe l'appelle, un autre,
du même genre que `SilentFailureTest`, qu'aucun `ModalBottomSheet`, `Dialog` ou `Popup` n'est appelé hors des enveloppes.

### 3.3.1 Les enveloppes, à garder stables (2026-12-14)

Toute fenêtre et tout bouton plein d'une fonction, de cette branche comme des autres, passe par ces enveloppes de
`fr.toolmap.ui.theme` ; elles gardent la signature de Material ou de Compose, si bien qu'un écran s'y branche en ne
changeant que ses imports. À la réunion des branches P41 (version d'essai 0.4.1200), 13 feuilles, dialogues et menus
d'autres branches y ont été passés, puis le calendrier de « Saison du calque » (0.4.1201) : leurs noms et leur usage
ne changent pas sans un nouvel ADR.

| Enveloppe | Fichier | Remplace | Ce qu'elle fait dans le rouge |
|---|---|---|---|
| `ModalBottomSheet` | `ui/theme/Windows.kt` | `androidx.compose.material3.ModalBottomSheet` | filtre sur la fenêtre de la feuille |
| `Dialog` | `ui/theme/Windows.kt` | `androidx.compose.ui.window.Dialog` | filtre sur la fenêtre du dialogue |
| `Popup` | `ui/theme/Windows.kt` | `androidx.compose.ui.window.Popup` | filtre sur la fenêtre de la bulle |
| `AlertDialog` | `ui/theme/Controls.kt` | `androidx.compose.material3.AlertDialog` | filtre sur la fenêtre ; fond `toolMap.popup`, coins du thème |
| `DropdownMenu` | `ui/theme/Controls.kt` | `androidx.compose.material3.DropdownMenu` | filtre sur la fenêtre du menu ; style « Crête » |
| `DatePickerDialog` | `ui/theme/Windows.kt` | `androidx.compose.material3.DatePickerDialog` | filtre sur la fenêtre du calendrier ; le `DatePicker` de Material va dans son contenu |
| `TimePickerDialog` | `ui/theme/Windows.kt` | `androidx.compose.material3.TimePickerDialog` | filtre sur la fenêtre ; le `TimePicker` de Material va dans son contenu |
| `Button` | `ui/theme/Controls.kt` | `androidx.compose.material3.Button` | coins de 12 dp ; dans le rouge, fond #0B1A20, texte blanc, contour de 1,5 dp (réponse 7 b) |
| `PillButton` | `ui/theme/Controls.kt` | `androidx.compose.material3.Button`, quand la forme ronde de Material doit rester | comme `Button`, forme de Material (bulle du tuto, écrans « Opération ») |

Briques, pour une fenêtre d'un autre genre : `LocalRedNight` (vrai pendant le rouge, fourni par `ToolMapTheme`),
`RedNightWindow()` (à appeler une fois dans le contenu de la fenêtre : il pose ou retire le filtre sur sa vue racine)
et `RedNightFilter.apply(vue, allumé)` (pour une vue Android). `OutlinedButton`, `FilledTonalButton`, `TextButton` et
`Switch` de `ui/theme` n'ont rien de propre au rouge : sous le filtre, ils restent lisibles sans couleurs à part.

`DatePicker` et `TimePicker` de Material ne sont pas des fenêtres : ils se dessinent dans celle qui les contient et
s'importent de Material, dans une des enveloppes ci-dessus. Le menu d'une liste déroulante (`ExposedDropdownMenu`,
membre de `ExposedDropdownMenuBox`) ouvre sa propre fenêtre et n'a pas d'enveloppe : une fonction qui en a besoin
prend `DropdownMenu`, ou demande une enveloppe (nouvelle ligne de ce tableau).

**Vérification** : `WindowWrappersTest` (`:core`, dans `./gradlew check`, ADR-218) lit les sources de l'application.
Hors de `ui/theme`, il refuse :

- tout import, renommé ou non, et tout appel par le nom complet de `ModalBottomSheet`, `AlertDialog`,
  `BasicAlertDialog`, `DropdownMenu`, `DatePickerDialog`, `TimePickerDialog`, `TooltipBox`, `ModalWideNavigationRail`,
  `ExpandedFullScreenSearchBar`, `ExpandedDockedSearchBar` et `Button` de Material, et de `Dialog` et `Popup` de
  Compose ;
- les imports en étoile de `androidx.compose.material3` et de `androidx.compose.ui.window`, qui les cacheraient ;
- l'appel de `ExposedDropdownMenu(`.

Il vérifie aussi que chaque enveloppe de fenêtre appelle `RedNightWindow()` et que `Button` lit `LocalRedNight`. Une
réunion de branches qui apporte une fenêtre hors des enveloppes échoue donc à `check`, avec le fichier et la ligne.

### 3.4 Ce qui reste hors du rouge (limites)

Ce que le système dessine hors des fenêtres de ToolMap : la barre d'état (heure, icônes), la barre de navigation, le
clavier, les notifications, les fenêtres d'autorisation du système, la feuille de partage d'Android (« Partager l'app »,
partage d'une trace, d'une position ou d'un fichier : 8 appels à `Intent.createChooser` dans 8 fichiers), le choix des
fichiers du système (importer, exporter, sauvegarder : 13 appels `OpenDocument`, `CreateDocument`, `GetContent`… dans 8
fichiers), le sélecteur de photos d'Android et l'appareil photo (photos des waypoints), l'écran de verrouillage lui-même (heure,
code) quand ToolMap s'affiche par-dessus, les messages courts `Toast`
(dessinés par le système depuis Android 11 : 3 appels, dont un seul dans l'usage normal, `map/PointApps.kt:55`), l'écran
de rapport de plantage (autre processus).

Retenu : barres masquées pendant le rouge (4 a, aperçu `q4-a` ; `q4-b`, non retenu) ; le `Toast` de `PointApps`
remplacé, pendant le rouge, par le message de bas d'écran de l'application ; le reste est accepté (rare de nuit : on ne
partage ni n'importe de fichier en pleine marche) et dit dans l'aide du mode.

### 3.5 La carte sous le rouge (question 1 : b, carte en négatif)

Avec le seul filtre, une carte claire devient un grand aplat rouge vif : c'est elle qui éclaire le plus les yeux.
**Retenu (1 b)** : pendant le rouge, les cartes passent **en négatif** : fond sombre, traits et écritures clairs, comme
une carte du ciel (aperçu `q1-b` ; sous le menu, `q2-a` et `q12-b`). Le blanc du papier devient noir, les écritures
noires le rouge le plus vif. L'ombrage du relief s'inverse (les versants éclairés deviennent sombres) : c'est le prix de
ce choix, dit dans la question.

Comment :

- chaque calque raster prend `raster-brightness-min` = 1 et `raster-brightness-max` = 0 dans `StackToStyle.desired`, à
  la place de l'assombrissement : MapLibre ramène chaque canal entre ces deux bornes (`min + (max − min) × c`), ce qui
  donne `1 − c`. Le filtre de la fenêtre prend ensuite la luminosité : `0,2126 (1 − R) + 0,7152 (1 − G) + 0,0722 (1 − B)
  = 1 − luminosité`, exactement ce que montrent les aperçus (`invert(1)`, puis la matrice) ;
- l'opacité des calques se compose après l'inversion de chacun, ce qui revient au négatif de la pile (le mélange est
  linéaire) ; les modes de fusion (P26) composent leur tuile dans l'intercepteur, avant MapLibre : la tuile composée
  est inversée comme une autre ; les parties transparentes d'une tuile restent transparentes ;
- le fond du style (couche `background`, là où aucune tuile n'est dessinée) passe en noir pendant le rouge ;
- le pourcentage « Carte assombrie » (`nightPercent`) ne s'applique pas en rouge : le négatif est déjà sombre, et la
  lumière de tout l'écran se règle par la luminosité (§ 3.6) ;
- les cartes vectorielles, s'il y en a dans la pile, ne passent pas par `raster-brightness-*` : la session qui code
  vérifie s'il en existe et, le cas échéant, inverse leurs couleurs par leur style, ou le note comme limite ;
- si MapLibre refusait des bornes inversées (min plus grand que max), repli : le négatif fait dans l'intercepteur par
  le moteur natif, comme la recoloration de T3 (§ 3.2).

Non retenus : 1 a, la carte assombrie sous le rouge (`q1-a`) ; 1 c, la carte pleine (`q1-c`).

**Les traces restent éclaircies pendant le rouge** : `TrackOverlay` dessine le trait en blanc sur une bordure noire à
55 % (au lieu du trait de couleur sur une bordure blanche, `TrackOverlay.CASING_LAYER`) ; sur le négatif, c'est le trait
le plus vif de l'écran, bordé de sombre (`q1-b`). Sans cela, la couleur par défaut d'une trace (#E53935,
`PathStyle.DEFAULT_COLOR`, luminosité 0,37) deviendrait un rouge moyen, moins vif que les écritures de la carte (l'aperçu
`q1-piege` montre ce qu'elle devenait sur la carte assombrie de 1 a). Les waypoints gardent leur anneau blanc, qui suffit
(capture `waypoint-sur-la-carte` de la branche de base : disque #E53935 d'environ 19 dp cerclé de blanc sur 2 dp
environ ; sous le filtre, disque rouge moyen cerclé de rouge vif). Les couleurs des traces ne se distinguent plus : c'est
voulu (A7, « Limites »).

### 3.6 La luminosité (questions 5 et 12)

- **Lisibilité des textes (question 12 : b, couleurs telles quelles).** Sous la matrice, un texte ne garde que sa
  luminosité R' ; son contraste se calcule sur ce rouge seul (luminance WCAG : 0,2126 × lin(R')). Retenu : les couleurs
  du thème sombre ne changent pas pendant le rouge. Contrastes **calculés** depuis les couleurs du thème sombre
  (`Theme.kt`) et les fonds mesurés sur les captures (boîtes de la carte : `panel` à 94 % sur la carte, un rouge de 32 à
  34) :

  | Texte (rôle de couleur) | Fond (rouge) | Contraste en rouge |
  |---|---|---|
  | titres et icônes des lignes du menu (`onSurface`, `MenuRow`) | menu (31) | 4,10:1 |
  | deuxièmes lignes et chevrons du menu (`onSurfaceVariant`) | menu (31) | 2,85:1 |
  | « Version 0.4.293 » (`onShellVariant`, `PanelBand`) | bandeau du haut (46) | 2,99:1 |
  | « ToolMap », barre du bas (`onShell`, blanc) | bandeau, barre (46) | 4,70:1 |
  | tuiles « Masquer », « Verrouiller »… (`onTile`, `ActionTile`) | tuile (52) | 3,79:1 |
  | valeurs des boîtes : « 45.92370, 6.86940 », « 1:10,657,802 » (`onSurface`) | boîte (32 à 34) | 4,06 à 4,08:1 |
  | mots des boîtes : « 100 km », « ↑ 990 m » (`chipText`, `onSurfaceVariant`) | boîte (32 à 34) | 2,82 à 2,83:1 |

  Repère : 4,5:1 pour un texte courant ; sans le rouge, les deuxièmes lignes du menu sont à 8,1:1 (q2-actuel). Pendant
  le rouge, ces textes restent donc sous le repère : c'est le choix de l'utilisateur, fait sur ces chiffres (question
  12). Mesures sur les images, méthode du contre-essai (cœur des lettres au 99,5e centile du rouge, fond à la médiane
  des 30 % les plus sombres, dans la boîte de chaque ligne) : `q12-b` est enregistrée sans palette, ses textes reposés
  aux couleurs exactes (rapport, § 1) ; on y retrouve à 0,01 près les chiffres des textes reposés (lignes du menu,
  « Version », tuiles, boîtes). « ToolMap » et les mots de la barre du bas, pris tels quels de la capture JPEG, y
  mesurent 4,66 à 4,72:1 selon le mot (4,70:1 calculés ; rapport, § 17). Les autres images en rouge ont une
  palette de 256 couleurs et des lettres venues de captures JPEG ramenées de 2,625 à 2 px par dp : leurs textes y
  mesurent jusqu'à 0,2 de moins, sans rien changer. Non retenus : 12 a, textes éclaircis (`q12-a` : 4,96:1 et 4,51:1
  sur le fond du menu) ; 12 c, tout en blanc.
- La carte, en négatif (§ 3.5), est surtout sombre : le blanc du papier devient noir.
- **Luminosité de l'écran (question 5 : a).** Elle se règle pour la fenêtre
  (`WindowManager.LayoutParams.screenBrightness`), pendant le rouge seulement : « celle du téléphone » par défaut, sans
  surprise, et un curseur dans Réglages ▸ Affichage pour la baisser jusqu'au plus bas que permet le téléphone (`0f`).
  Rien ne descend sous ce minimum : pour cela il faut la « Luminosité extra-faible » du système, que ToolMap ne peut pas
  allumer. Non retenus : 5 b, toujours au minimum ; 5 c, sans réglage.
- « Garder l'écran allumé sur la carte » et « Afficher par-dessus l'écran verrouillé » (§ 2) servent aussi la nuit : ils
  restent tels quels, sans lien avec le rouge, et l'aide du mode les cite. Rallumé par-dessus l'écran verrouillé, ToolMap
  reprend en rouge (le réglage est gardé) ; ce que dessine l'écran verrouillé lui-même reste hors du rouge (§ 3.4).

### 3.7 Allumer, éteindre (questions 2 et 3)

- **Retenu (2 a)** : le même interrupteur « Mode nuit » du menu ; ce qu'il fait se choisit une fois dans Réglages ▸
  Affichage (« Carte sombre » ou « Tout en rouge »), « Tout en rouge » par défaut, ce que demande A7. Sous-titre :
  « Met tout l'écran en rouge » éteint, « Tout l'écran en rouge » allumé ; avec « Carte sombre », ceux d'aujourd'hui
  (« Assombrit la carte à 60 % », « Carte assombrie à 60 % »). Le menu ne grandit pas (l'utilisateur tient à ne pas
  encombrer les menus : sa remarque sur N3). Aperçus `q2-a` (allumé) et `q2-a-off` (éteint). Non retenus : 2 b, trois
  choix dans la ligne du menu ; 2 c, une deuxième ligne « Écran rouge ».
- **Retenu (3 d) : jamais d'automatisme.** Le rouge ne s'allume ni ne s'éteint seul : il reste tel qu'on l'a laissé,
  d'un lancement à l'autre (le réglage est gardé, comme le mode nuit d'aujourd'hui). Un rouge oublié la veille donne au
  matin un écran rouge et sombre : on l'éteint du même interrupteur, Menu ▸ Mode nuit, à la même place en rouge. Non
  retenus : la sortie au lever du soleil (3 a, 3 b) et l'allumage au coucher (3 c) ; la brique `astro-soleil-lune` de la
  Library n'est pas reprise.

### 3.8 Réglages

`MapDisplaySettings` (`:core`), anciens fichiers relus sans perte :

| Réglage | Valeur par défaut | Rôle |
|---|---|---|
| `nightMode` | inchangé | l'interrupteur du menu |
| `nightKind` (nouveau : `DARK_MAP`, `RED`) | `RED` (2 a) | ce que fait l'interrupteur |
| `nightPercent` | inchangé (60) | assombrissement de la carte avec « Carte sombre » ; sans effet en rouge, où la carte est en négatif (§ 3.5) |
| `redBrightness` (nouveau, `null` ou 0 à 100) | `null` = celle du téléphone | luminosité de la fenêtre pendant le rouge (5 a) |

Barres du téléphone (4 a) : masquées sur tous les écrans pendant le rouge, sans réglage de plus (les réglages actuels
« Masquer la barre d'état » et « … de navigation » valent pour la carte, hors du rouge).

**Thème clair** : pendant le rouge, l'application prend la palette sombre, quel que soit le réglage « Thème » (Système,
Clair ou Sombre) : `ToolMapTheme(darkTheme = thème sombre || rouge allumé)`, sans recréer l'activité. Sous la matrice,
le blanc des menus et des panneaux du thème clair deviendrait le rouge le plus vif (255, 0, 0) et éclairerait plus que la
carte (aperçus `q2-actuel-clair`, aujourd'hui, et `q2-piege-clair`, ce que ferait le seul filtre). Les aperçus en rouge
partent donc tous de la palette sombre. Le rouge éteint, le thème choisi revient. La carte, elle, ne dépend pas du thème.

Réglages ▸ Affichage (aperçus `q2-reglages`, « Tout en rouge » choisi, et `q2-reglages-carte-sombre`, sur la capture
`q2-reglages-actuel`) : le bloc « Mode nuit de la carte » devient « Mode nuit », fait des briques de `SettingsRows.kt`,
posé comme elles posent leurs lignes :
- la ligne du titre comme dans `SegmentedRow` : titre « Mode nuit », sous-titre fixe « Ce que fait « Mode nuit » du
  menu. », icône centrée sur les deux lignes, textes à 56 dp du bord comme toutes les lignes de la page ;
- les boutons segmentés « Carte sombre · Tout en rouge », sans coche, de la largeur de la ligne (16 dp de chaque côté),
  comme « Thème » ;
- dessous, dans la colonne des textes, comme dans `SliderRow`, **un seul curseur, celui du choix**, avec sa valeur
  dessous : avec « Tout en rouge », « Luminosité de l'écran en rouge : celle du téléphone » (tout à droite : celle du
  téléphone ; vers la gauche, jusqu'au minimum) ; avec « Carte sombre », le curseur actuel de l'assombrissement
  (« Carte assombrie à 60 % », pas de 10 %). En rouge, la carte en négatif n'est pas assombrie (§ 3.5) ; hors du rouge,
  la luminosité reste celle du téléphone : chaque curseur n'agit que dans son genre, d'où un seul à la fois.

Le bloc fait 194 dp de haut au lieu de 128, dans les deux genres : les lignes suivantes descendent de 66 dp, inchangées.
L'image `q2-reglages` montrée avec la question 2 avait les deux curseurs et l'interrupteur « Quitter le rouge au lever
du soleil » ; elle a été refaite après les réponses 1 b et 3 d, et `q2-reglages-carte-sombre` ajoutée : toutes deux ont
été validées par l'utilisateur le 2026-12-09 (question 18 : « a, les deux images conviennent »). `docs/specs/ui-index.md`
est mis à jour par la session qui code.

### 3.9 Textes nouveaux (français)

« Met tout l'écran en rouge », « Tout l'écran en rouge », « Mode nuit », « Ce que fait « Mode nuit » du menu. »,
« Carte sombre », « Tout en rouge », « Carte assombrie à %d %% », « Luminosité de l'écran en rouge : celle du
téléphone », « Luminosité de l'écran en rouge : %d %% » ; pour l'aide : « Le clavier, les notifications, la feuille de
partage, le choix des fichiers et les fenêtres du téléphone ne passent pas en rouge. « Garder l'écran allumé sur la
carte » et « Afficher par-dessus l'écran verrouillé » (Réglages ▸ Affichage) servent aussi la nuit. »

Dans `strings.xml`, l'espace avant « % », « : », « ; », « ? », « ! », « » » et après « « » est **insécable**
(U+00A0, écrit `\u00A0`), sinon le signe peut passer seul à la ligne. C'est ce qui arrive aujourd'hui à « Boutons
plus grands et texte agrandi de 20 % » (Mode gants, capture `q2-reglages-actuel` : « % » seul sur la ligne suivante) ;
les chaînes actuelles « Intensité : %1$d %% », « Carte assombrie à %1$d %% » et « Assombrit la carte à %1$d %% » ont
aussi des espaces ordinaires (`settings_night_intensity`, `menu_night_mode_sub`, `menu_night_mode_sub_off`).

## 4. Découpage proposé

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.16.1 | `:core` : réglages du § 3.8, matrice rouge, règle des traces en rouge, carte en négatif dans `StackToStyle.desired` (§ 3.5) | Tests JVM verts ; un ancien fichier de réglages se relit (genre par défaut) ; en rouge, chaque calque raster reçoit `raster-brightness-min` 1 et `-max` 0, quel que soit `nightPercent` ; hors du rouge, l'assombrissement d'aujourd'hui inchangé |
| P41.16.2 | `:app` : filtre de la fenêtre de l'activité, `MapView` en TextureView pendant le rouge (recréée au changement, caméra et style gardés), palette sombre imposée pendant le rouge (§ 3.8), luminosité de la fenêtre, barres masquées | Captures de l'émulateur en rouge, téléphone en thème sombre puis en thème clair : dans la zone de l'application, aucun pixel avec un vert ou un bleu au-dessus de 8, et les mêmes menus sombres dans les deux thèmes ; contrastes des textes mesurés au cœur des lettres égaux, à 0,1 près, à ceux du § 3.6 (la matrice seule, rien d'éclairci) ; 20 allers-retours du rouge sans plantage ni carte vide ; `smoke.sh` vert |
| P41.16.3 | Fenêtres secondaires (§ 3.3) : `AlertDialog`, `DropdownMenu` (dont les 4 écrans du mode « Opération » passés aux enveloppes), enveloppe des `ModalBottomSheet` (17 fichiers), `Dialog`, `Popup`, aperçu de l'appareil photo, `Toast` de `PointApps` | Captures de l'émulateur d'une boîte de dialogue, d'un menu déroulant et d'une feuille en rouge (même contrôle des pixels) ; test qui refuse un `AlertDialog`, `DropdownMenu`, `ModalBottomSheet`, `Dialog` ou `Popup` de Compose appelé hors des enveloppes de `ui/theme` |
| P41.16.4 | Carte en négatif pendant le rouge et traces éclaircies (§ 3.5) | Capture de l'émulateur en rouge sur OpenStreetMap : là où la carte d'origine est blanche ou presque, le rouge reste sous 30 sur 255, et ses écritures noires passent au-dessus de 200 ; fond noir là où aucune tuile n'est dessinée ; trait de la trace au moins deux fois plus lumineux que le fond qui l'entoure |
| P41.16.5 | Menu et Réglages ▸ Affichage selon les choix 2 a, 5 a et 12 b et les aperçus refaits `q2-reglages` et `q2-reglages-carte-sombre`, validés le 2026-12-09 (réponse 18 a, § 3.8) ; aide du mode ; espaces insécables des textes du § 3.9 ; `ui-index.md` | Captures de l'émulateur à côté des aperçus validés (`q2-a`, `q2-a-off`, `q2-reglages`, `q2-reglages-carte-sombre`) ; aucun « % » ni « : » seul en début de ligne |
| P41.16.6 | ~~Sortie au lever du soleil~~ : retirée, question 3, réponse d (jamais d'automatisme) | — |
| P41.16.7 | Mesures : images par seconde en déplaçant la carte avec et sans rouge (émulateur, `tools/perf`), puis essai de nuit par l'utilisateur sur son téléphone (lisibilité, éblouissement, luminosité minimale, batterie sur 30 min) | Écarts consignés au journal ; si la TextureView coûte trop (seuil à fixer avec l'utilisateur), passage à T3 par un nouvel ADR |

## 5. Décisions d'architecture proposées (à numéroter par la session principale)

1. Le rouge est un filtre de couleur posé sur toutes les fenêtres de l'application, et MapLibre passe en TextureView
   pendant le rouge seulement (T1), plutôt qu'un thème et des tuiles recolorées (T2). Repli prévu : T3.
2. Les fenêtres de Compose (`AlertDialog`, `DropdownMenu`, `ModalBottomSheet`, `Dialog`, `Popup`) ne s'appellent plus que
   par des enveloppes de `ui/theme`, comme presque tous les `AlertDialog` et `DropdownMenu` aujourd'hui (les écrans du
   mode « Opération » font exception) ; un test le vérifie.
3. Pendant le rouge, les cartes raster passent en négatif (`raster-brightness-min` 1, `-max` 0, à la place de
   l'assombrissement), et les traces sont dessinées en trait clair sur bordure sombre ; leurs couleurs ne se lisent plus.
4. Pendant le rouge, l'application prend la palette sombre, quel que soit le thème choisi ; ses couleurs ne changent pas
   (réponse 12 b).
5. Le rouge ne change jamais seul : ni l'heure ni le soleil ne l'allument ou ne l'éteignent (réponse 3 d).
