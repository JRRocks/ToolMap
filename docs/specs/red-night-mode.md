# Mode nuit rouge (P41.16, proposition A7)

> Conception du 2026-12-08, session cloud (branche `claude/wonderful-sagan-hkhxqz`), **en attente des choix de l'utilisateur** :
> `docs/previews/p41-interface/questions.md`, questions 1 à 5 et 12. Aperçus :
> `docs/previews/p41-interface/nuit-rouge.html` (images `img/q1-*`, `img/q2-*`, `img/q4-*`, `img/q12-*`). Rien n'est
> codé ; chaque écran repasse par un aperçu validé avant le code (CLAUDE.md, « aperçu validé AVANT le code »). Rapport
> de la session : `docs/previews/p41-interface/rapport.md`.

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

### 3.4 Ce qui reste hors du rouge (limites)

Ce que le système dessine hors des fenêtres de ToolMap : la barre d'état (heure, icônes), la barre de navigation, le
clavier, les notifications, les fenêtres d'autorisation du système, la feuille de partage d'Android (« Partager l'app »,
partage d'une trace, d'une position ou d'un fichier : 8 appels à `Intent.createChooser` dans 8 fichiers), le choix des
fichiers du système (importer, exporter, sauvegarder : 13 appels `OpenDocument`, `CreateDocument`, `GetContent`… dans 8
fichiers), l'écran de verrouillage lui-même (heure, code) quand ToolMap s'affiche par-dessus, les messages courts `Toast`
(dessinés par le système depuis Android 11 : 3 appels, dont un seul dans l'usage normal, `map/PointApps.kt:55`), l'écran
de rapport de plantage (autre processus).

Réponses proposées : barres masquées pendant le rouge (question 4, aperçus `q4-a` et `q4-b`) ; le `Toast` de `PointApps`
remplacé, pendant le rouge, par le message de bas d'écran de l'application ; le reste est accepté (rare de nuit : on ne
partage ni n'importe de fichier en pleine marche) et dit dans l'aide du mode.

### 3.5 La carte sous le rouge (question 1)

Avec le seul filtre, une carte claire devient un grand aplat rouge vif : c'est elle qui éclaire le plus les yeux. Trois
rendus (aperçus `q1-a`, `q1-b`, `q1-c`) :

- **1 a (conseillé)** : la carte reste assombrie par le réglage actuel (60 % par défaut) sous le rouge ; le relief ombré
  se lit à l'endroit ;
- 1 b : la carte en négatif (fond sombre, traits clairs), comme une carte du ciel ; mais l'ombrage du relief s'inverse
  (les versants éclairés deviennent sombres), ce qui gêne pour « lire le relief » ;
- 1 c : la carte pleine, la plus lisible et la plus lumineuse.

**En 1 a, les traces doivent être éclaircies** (aperçu `q1-piege`). La couleur par défaut d'une trace (#E53935,
`PathStyle.DEFAULT_COLOR`) a une luminosité de 0,37 ; le blanc de la carte assombrie à 60 % vaut 1,00 × 0,40. Sous le
filtre, trait et fond deviennent le même rouge sombre ; seule la bordure blanche à 55 % (`TrackOverlay.CASING_LAYER`)
reste visible. Pendant le rouge, `TrackOverlay` dessine donc le trait en blanc sur une bordure noire à 55 % (au lieu du
trait de couleur sur une bordure blanche) : un trait rouge vif bordé de noir, lisible sur une carte claire comme sombre.
Les waypoints gardent leur anneau blanc, qui suffit (capture `waypoint-sur-la-carte` de la branche de base : disque
#E53935 d'environ 19 dp cerclé de blanc sur 2 dp environ ; sous le filtre, disque rouge sombre cerclé de rouge vif). Les
couleurs des traces ne se distinguent plus : c'est voulu (A7, « Limites »). En 1 b, même règle ; en 1 c, les traces
restent comme aujourd'hui.

### 3.6 La luminosité (questions 5 et 12)

- **Lisibilité des textes (question 12).** Sous la matrice, un texte ne garde que sa luminosité R' ; son contraste se
  calcule sur ce rouge seul (luminance WCAG : 0,2126 × lin(R')). Sur le fond des menus (`panel` #11222A, un rouge de 31),
  le rouge le plus vif plafonne à 4,96:1. Chiffres **calculés** depuis les couleurs du thème sombre (`Theme.kt`) et les
  fonds mesurés sur les captures (boîtes de la carte : `panel` à 94 % sur la carte assombrie, un rouge de 32 à 34) :

  | Texte (rôle de couleur) | Fond (rouge) | 12 b, tel quel | 12 a, éclairci |
  |---|---|---|---|
  | titres et icônes des lignes du menu (`onSurface`, `MenuRow`) | menu (31) | 4,10:1 | 4,96:1 (blanc) |
  | deuxièmes lignes et chevrons du menu (`onSurfaceVariant`) | menu (31) | 2,85:1 | 4,51:1 (#F2F2F2) |
  | « Version 0.4.293 » (`onShellVariant`, `PanelBand`) | bandeau du haut (46) | 2,99:1 | 4,28:1 (#F2F2F2) |
  | « ToolMap », barre du bas (`onShell`, blanc) | bandeau, barre (46) | 4,70:1 | 4,70:1 (inchangé) |
  | tuiles « Masquer », « Verrouiller »… (`onTile`, `ActionTile`) | tuile (52) | 3,79:1 | 4,59:1 (blanc) |
  | valeurs des boîtes : « 45.92370, 6.86940 », « 1:10,657,802 » (`onSurface`) | boîte (32 à 34) | 4,06 à 4,08:1 | 4,92 à 4,94:1 (blanc) |
  | mots des boîtes : « 100 km », « ↑ 990 m » (`chipText`, `onSurfaceVariant`) | boîte (32 à 34) | 2,82 à 2,83:1 | 4,47 à 4,49:1 (#F2F2F2) |

  Mesures sur les images livrées, méthode du contre-essai (cœur des lettres au 99,5e centile du rouge, fond à la médiane
  des 30 % les plus sombres, dans la boîte de chaque ligne) : `q12-a` et `q12-b` sont enregistrées sans palette, leurs
  textes reposés aux couleurs exactes (rapport, § 1) ; on y retrouve ces chiffres à 0,01 près. Les autres images en
  rouge (`q1-*`, `q2-a`, `q4-*`) ont une palette de 256 couleurs, et leurs lettres viennent de captures JPEG ramenées de
  2,625 à 2 px par dp : leurs textes y mesurent jusqu'à 0,2 de moins (le contre-essai du 08/12 y trouve
  « 45.92370, 6.86940 » à 3,94–3,99:1 et « ↑ 990 m » à 2,70–2,77:1), sans rien changer aux conclusions. Sans le rouge,
  les deuxièmes lignes du menu sont à 8,1:1 (q2-actuel). Repère : 4,5:1 pour un texte courant.

  Proposé (**12 a**) : pendant le rouge, la palette sombre prend des encres plus claires. `onSurface` et `onTile` en
  blanc (titres, icônes des lignes du menu, tuiles, valeurs des boîtes) ; `onSurfaceVariant` et `onShellVariant` en
  #F2F2F2 (deuxièmes lignes, chevrons, « Version », mots des boîtes). Le turquoise (`primary`, `accent`), les fonds et
  les filets ne changent pas. Sur le fond du menu, tout passe 4,5:1 ; les deuxièmes textes posés sur un fond plus clair
  restent un peu en dessous (« Version » 4,28:1 ; « 100 km », « ↑ 990 m » 4,47 à 4,49:1). Seuls les pixels des lettres
  et des icônes s'éclaircissent, quelques pour cent de l'écran. Les autres rôles de couleur qui servent à du texte
  (onglets, boutons) sont à relever par la session qui code et suivent la même règle. Une marche de plus, tout en blanc
  (12 c), donnerait au moins 4,59:1 partout, mais plus aucune différence entre titres et deuxièmes lignes.
- La carte, elle, est assombrie (§ 3.5) : c'est elle qui fait l'essentiel de la lumière de l'écran.
- La luminosité de l'écran se règle pour la fenêtre (`WindowManager.LayoutParams.screenBrightness`), pendant le rouge
  seulement. Proposé (5 a) : « celle du téléphone » par défaut, sans surprise, et un curseur pour la baisser jusqu'au plus
  bas que permet le téléphone (`0f`). Rien ne descend sous ce minimum : pour cela il faut la « Luminosité extra-faible »
  du système, que ToolMap ne peut pas allumer.
- « Garder l'écran allumé sur la carte » et « Afficher par-dessus l'écran verrouillé » (§ 2) servent aussi la nuit : ils
  restent tels quels, sans lien avec le rouge, et l'aide du mode les cite. Rallumé par-dessus l'écran verrouillé, ToolMap
  reprend en rouge (le réglage est gardé) ; ce que dessine l'écran verrouillé lui-même reste hors du rouge (§ 3.4).

### 3.7 Allumer, éteindre (questions 2 et 3)

- **2 a (conseillé)** : le même interrupteur « Mode nuit » ; ce qu'il fait se choisit une fois dans Réglages ▸ Affichage
  (« Carte sombre » ou « Tout en rouge »). Sous-titre : « Met tout l'écran en rouge » éteint, « Tout l'écran en rouge »
  allumé. Le menu ne grandit pas (l'utilisateur tient à ne pas encombrer les menus : sa remarque sur N3). Genre par
  défaut proposé : « Tout en rouge », ce que demande A7 ; l'assombrissement seul reste à un choix de là.
- 2 b : trois choix dans la ligne du menu (« Non · Rouge · Carte sombre », boutons segmentés sans coche, comme le choix
  du thème ; « Sombre » seul se confondrait avec le thème sombre), la ligne passe de 56 à 84 dp. Limite : « Carte
  sombre » n'a qu'environ 4 dp de marge dans son bouton (q2-b) ; avec « Mode gants » (texte agrandi de 20 %), il serait
  coupé. 2 c : une deuxième ligne « Écran rouge » (« Garde la vision de nuit »), icône de la goutte (`invert_colors` de
  Material). Pas l'œil : dans Cartes et Traces, il dit « afficher ou masquer » (`MapsIcons.Visibility`) ; le menu n'en a
  aucun (« Masquer » y porte les quatre coins, `MenuIcons.Fullscreen`).
- Question 3 : le rouge s'éteint seul au **premier lever du soleil qui suit son allumage**, là où l'on est (dernière
  position connue, sinon centre de la carte). L'instant d'allumage est gardé (`redSince`) ; la règle est vérifiée au
  lancement, au retour dans l'application et chaque minute ensuite : « un lever a-t-il eu lieu entre `redSince` et
  maintenant ? ». Un rouge allumé en plein jour (tente, abri) reste donc allumé jusqu'au lever suivant ; pendant la nuit
  polaire, il reste allumé. Sans cette sortie, qui oublie le rouge retrouve au matin un écran rouge et sombre, illisible
  en plein jour. Calcul du lever : brique `astro-soleil-lune` de la Library (Kotlin pur, NOAA, 13 tests ; 🟡), à reprendre
  dans `:core` (seuls `SolarCalculator` et `SunTimes`, package renommé). Sa précision vérifiée est de 4 à 6 minutes contre
  les éphémérides publiées : assez pour cet usage.

### 3.8 Réglages

`MapDisplaySettings` (`:core`), anciens fichiers relus sans perte :

| Réglage | Valeur par défaut | Rôle |
|---|---|---|
| `nightMode` | inchangé | l'interrupteur du menu |
| `nightKind` (nouveau : `DARK_MAP`, `RED`) | `RED` (2 a) | ce que fait l'interrupteur |
| `nightPercent` | inchangé (60) | assombrissement de la carte, dans les deux genres |
| `redBrightness` (nouveau, `null` ou 0 à 100) | `null` = celle du téléphone | luminosité de la fenêtre pendant le rouge |
| `redOffAtSunrise` (nouveau) | `true` (3 a) | sortie au lever du soleil |
| `redSince` (nouveau, instant ou `null`) | `null` | instant d'allumage du rouge, pour la sortie au lever qui suit (§ 3.7) |

Barres du téléphone (4 a) : masquées sur tous les écrans pendant le rouge, sans réglage de plus (les réglages actuels
« Masquer la barre d'état » et « … de navigation » valent pour la carte, hors du rouge).

**Thème clair** : pendant le rouge, l'application prend la palette sombre, quel que soit le réglage « Thème » (Système,
Clair ou Sombre) : `ToolMapTheme(darkTheme = thème sombre || rouge allumé)`, sans recréer l'activité. Sous la matrice,
le blanc des menus et des panneaux du thème clair deviendrait le rouge le plus vif (255, 0, 0) et éclairerait plus que la
carte (aperçus `q2-actuel-clair`, aujourd'hui, et `q2-piege-clair`, ce que ferait le seul filtre). Les aperçus en rouge
partent donc tous de la palette sombre. Le rouge éteint, le thème choisi revient. La carte, elle, ne dépend pas du thème.

Réglages ▸ Affichage (aperçu `q2-reglages`, sur la capture `q2-reglages-actuel`) : le bloc « Mode nuit de la carte »
devient « Mode nuit », fait des briques de `SettingsRows.kt`, posé comme elles posent leurs lignes :
- la ligne du titre comme dans `SegmentedRow` : titre « Mode nuit », sous-titre fixe « Ce que fait « Mode nuit » du
  menu. », icône centrée sur les deux lignes, textes à 56 dp du bord comme toutes les lignes de la page ;
- les boutons segmentés « Carte sombre · Tout en rouge », sans coche, de la largeur de la ligne (16 dp de chaque côté),
  comme « Thème » ;
- dans la colonne des textes, comme dans `SliderRow`, le curseur actuel avec sa valeur dessous (« Carte assombrie à
  60 % », pas de 10 %), puis le curseur « Luminosité de l'écran en rouge : celle du téléphone » (tout à droite : celle
  du téléphone ; vers la gauche, jusqu'au minimum) ;
- un `SwitchRow` « Quitter le rouge au lever du soleil » (« Selon l'heure du lever, là où vous êtes. »), allumé d'office
  (`redOffAtSunrise`).

Le bloc fait 322 dp de haut au lieu de 128 : les lignes suivantes descendent de 194 dp, inchangées.
`docs/specs/ui-index.md` est mis à jour par la session qui code.

### 3.9 Textes nouveaux (français)

« Met tout l'écran en rouge », « Tout l'écran en rouge », « Mode nuit », « Ce que fait « Mode nuit » du menu. »,
« Carte sombre », « Tout en rouge », « Carte assombrie à %d %% », « Luminosité de l'écran en rouge : celle du
téléphone », « Luminosité de l'écran en rouge : %d %% », « Quitter le rouge au lever du soleil », « Selon l'heure du
lever, là où vous êtes. » ; selon la question 2 : « Non », « Rouge » (2 b), « Écran rouge », « Garde la vision de nuit »
(2 c) ; pour l'aide : « Le clavier, les notifications, la feuille de partage, le choix des fichiers et les fenêtres du
téléphone ne passent pas en rouge. « Garder l'écran allumé sur la carte » et « Afficher par-dessus l'écran verrouillé »
(Réglages ▸ Affichage) servent aussi la nuit. »

Dans `strings.xml`, l'espace avant « % », « : », « ; », « ? », « ! », « » » et après « « » est **insécable**
(U+00A0, écrit `\u00A0`), sinon le signe peut passer seul à la ligne. C'est ce qui arrive aujourd'hui à « Boutons
plus grands et texte agrandi de 20 % » (Mode gants, capture `q2-reglages-actuel` : « % » seul sur la ligne suivante) ;
les chaînes actuelles « Intensité : %1$d %% », « Carte assombrie à %1$d %% » et « Assombrit la carte à %1$d %% » ont
aussi des espaces ordinaires (`settings_night_intensity`, `menu_night_mode_sub`, `menu_night_mode_sub_off`).

## 4. Découpage proposé

| Tâche | Contenu | Critères d'acceptation |
|---|---|---|
| P41.16.1 | `:core` : réglages du § 3.8, matrice rouge, règle des traces en rouge, « un lever du soleil a-t-il eu lieu depuis l'allumage ? » (brique `astro-soleil-lune`) | Tests JVM verts ; un ancien fichier de réglages se relit (genre par défaut) ; lever et coucher à 6 minutes près des éphémérides publiées (tolérance des tests de la brique) sur 3 cas (45° N au solstice d'été, à l'équinoxe, nuit polaire à 70° N en décembre) |
| P41.16.2 | `:app` : filtre de la fenêtre de l'activité, `MapView` en TextureView pendant le rouge (recréée au changement, caméra et style gardés), palette sombre imposée pendant le rouge (§ 3.8), luminosité de la fenêtre, barres masquées | Captures de l'émulateur en rouge, téléphone en thème sombre puis en thème clair : dans la zone de l'application, aucun pixel avec un vert ou un bleu au-dessus de 8, et les mêmes menus sombres dans les deux thèmes ; avec 12 a, contrastes des textes mesurés au cœur des lettres égaux, à 0,1 près, à ceux du § 3.6 (au moins 4,5:1 sur le fond des menus) ; 20 allers-retours du rouge sans plantage ni carte vide ; `smoke.sh` vert |
| P41.16.3 | Fenêtres secondaires (§ 3.3) : `AlertDialog`, `DropdownMenu` (dont les 4 écrans du mode « Opération » passés aux enveloppes), enveloppe des `ModalBottomSheet` (17 fichiers), `Dialog`, `Popup`, aperçu de l'appareil photo, `Toast` de `PointApps` | Captures de l'émulateur d'une boîte de dialogue, d'un menu déroulant et d'une feuille en rouge (même contrôle des pixels) ; test qui refuse un `AlertDialog`, `DropdownMenu`, `ModalBottomSheet`, `Dialog` ou `Popup` de Compose appelé hors des enveloppes de `ui/theme` |
| P41.16.4 | Traces éclaircies pendant le rouge (§ 3.5), rendu de la carte choisi (question 1) | Capture : trait de la trace au moins deux fois plus lumineux que le fond de carte qui l'entoure |
| P41.16.5 | Menu et Réglages ▸ Affichage selon les choix 2, 3, 5, 12, après aperçu validé ; aide du mode ; espaces insécables des textes du § 3.9 ; `ui-index.md` | Captures de l'émulateur à côté des aperçus validés ; aucun « % » ni « : » seul en début de ligne |
| P41.16.6 | Sortie au lever du soleil (question 3) | Tests à horloge simulée : rouge allumé à 22 h, éteint au lever du lendemain ; allumé à 10 h, encore allumé à 18 h et éteint au lever suivant ; nuit polaire, toujours allumé ; sur l'émulateur, position et heure simulées : le rouge s'éteint au lever |
| P41.16.7 | Mesures : images par seconde en déplaçant la carte avec et sans rouge (émulateur, `tools/perf`), puis essai de nuit par l'utilisateur sur son téléphone (lisibilité, éblouissement, luminosité minimale, batterie sur 30 min) | Écarts consignés au journal ; si la TextureView coûte trop (seuil à fixer avec l'utilisateur), passage à T3 par un nouvel ADR |

## 5. Décisions d'architecture proposées (à numéroter par la session principale)

1. Le rouge est un filtre de couleur posé sur toutes les fenêtres de l'application, et MapLibre passe en TextureView
   pendant le rouge seulement (T1), plutôt qu'un thème et des tuiles recolorées (T2). Repli prévu : T3.
2. Les fenêtres de Compose (`AlertDialog`, `DropdownMenu`, `ModalBottomSheet`, `Dialog`, `Popup`) ne s'appellent plus que
   par des enveloppes de `ui/theme`, comme presque tous les `AlertDialog` et `DropdownMenu` aujourd'hui (les écrans du
   mode « Opération » font exception) ; un test le vérifie.
3. Pendant le rouge, les traces sont dessinées en trait clair sur bordure sombre ; leur couleur ne se lit plus.
4. Pendant le rouge, l'application prend la palette sombre, quel que soit le thème choisi ; avec 12 a, ses couleurs de
   texte s'éclaircissent (titres, icônes et tuiles en blanc, deuxièmes lignes en #F2F2F2).
