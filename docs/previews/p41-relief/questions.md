# Soleil, ombre du relief et ce qu'on voit d'ici (P41.4, P41.5) : questions

**Choix de l'utilisateur du 2026-12-08** (page de choix, transmis par la session maître), écrits mot pour mot sous
chaque question : questions 1 à 6 et 8 tranchées ; **la question 7 est restée sans réponse** et lui est reposée
(session de conception `p41-relief`).

Mots de l'utilisateur sur N3, le 2026-12-08 :

> Fonctionnalité pratique pour un photographe pas pour un randonneur, il faudra travail sur les menus pour ne pas
> encombré les options

Aperçus : `index.html` (à ouvrir dans un navigateur) et `img/`. Les écrans « Aujourd'hui » sont des rendus de
l'application, en français ; les autres reconstituent les écrans avec le changement proposé, encadré en orange
pointillé (le cadre ne sert qu'à l'aperçu). **Le fond de carte est simulé** (relief ombré et courbes de niveau tirés
des altitudes), mais **les ombres, les heures du soleil et le champ de vision sont vraiment calculés** sur le relief
de la vallée de Chamonix, lieu public choisi pour son relief, le mardi 8 décembre 2026. Spécification :
`docs/specs/relief-soleil-vue.md`.

Pour chaque question, la réponse recommandée est la première (a).

## Aujourd'hui (images 01, 04, 06, 13)

ToolMap n'a aucun calcul de soleil. Le menu d'un point (01) a trois lignes et trois icônes ; le menu principal (04) a
quatre outils en tuiles ; l'outil Mesure (13) donne la distance et le cap entre des points, sans relief.

## Sans question

- **Un seul outil, « Soleil et vue », à trois onglets** : Soleil (ombre de la carte et fiche d'un point), Vue (champ de
  vision), Ligne de vue. Il se présente comme l'outil Mesure (bandeau, onglets, ✕ pour fermer) et ne laisse rien à
  l'écran une fois fermé.
- **Onglet Soleil** : la date (jour précédent, suivant, « Maintenant ») et l'heure sur un curseur de la journée, nuit,
  crépuscules et jour en couleurs, marques du lever, du midi et du coucher ; pas de 5 minutes ; l'ombre se recalcule
  quand on lâche le curseur. Toucher la carte ouvre la fiche du point.
- **Fiche d'un point** : en gros, l'heure où le soleil arrive et repart derrière les crêtes, et la durée ; puis le lever
  et le coucher sans relief, le midi solaire, l'heure dorée (la partie cachée par le relief en gris), l'heure bleue et la
  nuit. Les heures sont à la minute, dans le fuseau du téléphone ; l'aide dit « à quelques minutes près » (relief au pas
  de 30 m, sans arbres ni bâtiments).
- **Onglet Vue** : hauteur d'œil 1,7 m (réglable), rayon 5 km par défaut (2, 5, 10 ou 20 km), part visible en pour cent.
- **Ligne de vue** : A est le point d'où l'outil a été ouvert ; B se vise avec la croix au centre de la carte (« Viser B
  ici », comme « Ajouter ici » de Mesure) ; « Échanger A et B ». Le profil est celui des traces, avec la ligne de vue en
  tirets, l'obstacle en rouge et une phrase : « B n'est pas visible depuis A : un relief à 3,29 km (1824 m) dépasse la
  ligne de vue de 67 m ».
- Couleurs : bleu-gris pour l'ombre, sarcelle (la couleur des interrupteurs) pour le visible, rouge pour l'obstacle.
- Les nombres s'écrivent comme dans le reste de l'application : altitudes sans espace des milliers (« 2525 m »),
  distances avec deux décimales sous 10 km (« 3,29 km », comme l'outil Mesure), durées « 3 h 57 », heures « 17:22 »,
  virgule décimale (« 1,7 m »).

## Les questions

**1. Où ouvrir l'outil « Soleil et vue », sans encombrer les menus**
- **a (recommandé) : une icône « Soleil, vue » dans la rangée d'icônes du menu d'un point** (image 02). Le menu ne
  grandit pas : l'icône prend la quatrième place à côté de Copier, Partager et Ouvrir avec. On ouvre le menu d'un point
  sur l'endroit qui intéresse, puis l'icône.
- b : une ligne « Soleil et vue d'ici » dans le menu d'un point, sous « Mesurer depuis ici » (image 03) : plus
  lisible, mais le menu prend une ligne de plus pour tout le monde.
- c : une cinquième tuile « Relief » dans le menu principal, à côté de Mesurer (image 05) ; l'outil s'ouvre sur le
  centre de la carte. Les cinq tuiles sont plus étroites.
- d : comme a, mais l'icône n'apparaît qu'après avoir activé « Outils soleil et vue » dans Réglages (désactivé au
  départ) : un randonneur qui ne l'active pas ne voit rien de nouveau (image 02, une fois le réglage activé).

**Réponse de l'utilisateur (2026-12-08)** : « b, ligne dans le menu d’un point ».

**2. L'ombre sur la carte**
- **a (recommandé) : l'ombre seule, en bleu-gris** (image 07) : la carte reste lisible au soleil.
- b : l'ombre, et les pentes au soleil teintées d'orange d'autant plus fort que le soleil les frappe de face (image
  08) : utile pour la neige de printemps (où elle ramollit d'abord) et la lumière d'une photo, mais plus chargé.

**Réponse de l'utilisateur (2026-12-08)** : « b, ombre et pentes au soleil en orange ».

**3. La fiche du soleil d'un point**
- **a (recommandé) : une bande d'horizon**, de l'est à l'ouest en passant par le sud, avec le relief et la course du
  soleil heure par heure, en trait plein quand il éclaire le point et en pointillé quand une crête le cache (image 09).
- b : un dôme du ciel, vu à plat avec le nord en haut comme la carte (image 10) : tout l'horizon d'un coup, mais le
  soleil d'hiver se tasse au bord.

**Réponse de l'utilisateur (2026-12-08)** : « a, bande d’horizon — Je ne comprend pas l'intérêt du relief depuis ce
menu, étaye, si aucun intérêt par pour le b ». Ce que le relief apporte à cette fiche : `rapport.md` § 14. Il y donne
les vraies heures de soleil du point (au centre de Chamonix le 8 décembre, 3 h 57 de soleil sur 8 h 47 de jour) : la
bande d'horizon (a) est gardée. Le dôme (b) dessine le même relief, autrement.

**4. Le champ de vision sur la carte**
- **a (recommandé) : le visible coloré** (image 11), comme le dit la proposition N6 (« colorer tout ce qui est
  visible ») : on lit d'un coup d'œil où l'on voit.
- b : le caché assombri (image 12) : le visible garde la carte intacte, mais l'écran s'assombrit beaucoup en montagne.

**Réponse de l'utilisateur (2026-12-08)** : « a, visible coloré ».

**5. Ce que le champ de vision cherche à voir, au départ**
- **a (recommandé) : une personne debout (1,7 m)** : « est-ce qu'on me voit d'ici », un guetteur, un talkie-walkie
  tenu à la main. Le choix reste dans l'onglet (image 11, « Voir »).
- b : le sol (0 m) : la surface du terrain qu'on voit, pour une photo. Il y a moins de visible.

**Réponse de l'utilisateur (2026-12-08)** : « a, une personne debout ».

**6. L'heure de la nuit pour l'alerte de demi-tour (P41.6, session `p41-sortie`)**
- **a (recommandé) : la fin du crépuscule civil** (soleil à 6° sous l'horizon ; 17:22 au centre de Chamonix le 8
  décembre) : après, il faut une lampe. Le relief n'y change rien : quand le soleil passe derrière une crête, le ciel
  reste clair. Elle se calcule partout, hors ligne et sans altitudes.
- b : le coucher du soleil sans relief (16:48 ce jour-là) : 30 à 45 min de marge en plus.
- c : le dernier soleil derrière les crêtes au point d'arrivée (16:06 au centre de Chamonix) : c'est « rentrer au
  soleil » (froid, neige qui regèle), pas « rentrer de jour » ; il faut les altitudes autour de ce point.

**Réponse de l'utilisateur (2026-12-08)** : « c, dernier soleil derrière les crêtes ». Quand les altitudes autour du
point d'arrivée manquent, l'alerte donne une heure « au plus tard », calculée avec le relief qu'elle connaît (au pire
le coucher du soleil sans relief), et le dit : spécification § 11.1.

**7. Les altitudes d'une zone hors ligne**
- **a (recommandé) : « Enregistrer une zone » propose une ligne « Altitudes (soleil, vue) »**, cochée quand l'outil a
  déjà servi : les altitudes autour de la zone jusqu'à 60 km, environ 14 Mo pour une zone de 10 × 10 km (23 Mo pour
  20 × 20 km). La ligne existe déjà pour les cartes selon l'altitude ; son aperçu se fera avec la tâche P41.4.6.
- b : pas de ligne en plus : hors ligne, les outils ne marchent que là où des altitudes sont déjà enregistrées (par
  les cartes selon l'altitude), et l'outil dit « Altitudes manquantes ici ».

**Réponse de l'utilisateur (2026-12-08)** : « pas de choix » : question restée sans réponse, reposée par la session
maître. À savoir pour y répondre : avec la réponse c de la question 6, l'alerte de demi-tour a besoin des altitudes
autour du point d'arrivée (environ 60 tuiles et 8 Mo pour un point). Avec a, elles s'enregistrent avec la zone ; avec
b, hors réseau, elle n'a que les altitudes déjà enregistrées (par les cartes selon l'altitude) ; sans elles, elle
donne une heure « au plus tard », au pire le coucher du soleil, et le dit.

**8. L'altitude d'où part la vue, sur un sommet**
- **a (recommandé) : l'altitude connue du point, quand elle dépasse celle du relief** : l'altitude d'un waypoint
  (saisie dans sa fiche ou venue d'un GPX), ou celle de la position sur place (GPS, baromètre étalonné) moins son
  incertitude, pour ne jamais voir plus loin que la réalité. Le panneau dit laquelle (images 11 et 14 : waypoint du
  Brévent à 2525 m, le relief y dit 2466 m). Depuis le Brévent, la vallée et Chamonix sont alors vus (63 % de la
  partie montrée). Mesuré sur 9 sommets d'un relief de 10 m lissé comme le nôtre : même verdict que le relief fin sur
  91 % des points, au lieu de 85 %.
- b : le relief seul, comme pour un point sans altitude connue : depuis le même point, 13 % de la partie montrée est
  visible, et Chamonix est caché par le haut arrondi du sommet.
- c : ignorer le sol plus bas que l'œil sur les 60 à 100 premiers mètres, même sans altitude connue : Chamonix
  apparaît, mais ailleurs des lieux cachés deviennent visibles (depuis un point de crête au-dessus d'Innsbruck, 95 à
  100 % de la vieille ville au lieu de 0 %).

Limite : sans altitude connue (un point touché sur la carte), le relief à 30 m abaisse et arrondit les sommets, et la
vue depuis un sommet en montre à peu près la moitié (13 % au lieu de 23 % sur ces 9 sommets).

**Réponse de l'utilisateur (2026-12-08)** : « a, altitude connue du point ».

## Ce que montre chaque image

| Image | Ce qu'elle montre |
|---|---|
| 01-menu-point-actuel | Aujourd'hui : le menu d'un point (rendu de l'application, sans carte) : coordonnées, trois lignes, trois icônes. Valeurs d'exemple (aussi en 02 et 03) : le sommet du mont Blanc, 4771 m d'après le relief. |
| 02-menu-point-A-icone | 1 a (et 1 d) : la même chose avec une quatrième icône « Soleil, vue » (soleil sur une montagne). |
| 03-menu-point-B-ligne | 1 b : une ligne « Soleil et vue d'ici » avec une flèche, sous « Mesurer depuis ici ». |
| 04-menu-principal-actuel | Aujourd'hui : le menu principal (rendu de l'application), quatre tuiles d'outils. |
| 05-menu-principal-C-tuile | 1 c : cinq tuiles, la cinquième « Relief ». |
| 06-carte-actuel | Aujourd'hui : la carte sans soleil (fond simulé), Chamonix au centre. |
| 07-ombre-A | 2 a : onglet Soleil à 10:30 le 8 décembre : la vallée et les versants nord sont à l'ombre (71 % de la carte montrée), les pentes sud-est au soleil. Panneau : date, curseur de l'heure (lever 08:01, midi 12:24, coucher 16:48), hauteur et azimut du soleil, légende. |
| 08-ombre-B-pentes | 2 b : la même ombre, et l'orange des pentes face au soleil. |
| 09-fiche-A-bande | 3 a : la fiche du centre de Chamonix : soleil direct de 12:09 à 16:06 (3 h 57), bande d'horizon avec la course du soleil, heures du jour. |
| 10-fiche-B-dome | 3 b : la même fiche avec le dôme du ciel. |
| 11-vue-A-visible | 4 a, 5 a et 8 a : depuis le waypoint du Brévent (2525 m ; le relief y dit 2466 m), œil à 1,7 m, une personne visée, rayon 5 km : le visible en sarcelle (63 % de la partie montrée). |
| 12-vue-B-cache | 4 b : le même calcul, le caché assombri. |
| 13-mesure-actuel | Aujourd'hui : l'outil Mesure (rendu de l'application, en français), distance et cap sans relief. |
| 14-ligne-de-vue | Ligne de vue du Brévent (A, waypoint à 2525 m) vers un point à 3,57 km (B) : un relief à 3,29 km la coupe de 67 m ; profil et phrase de verdict. |
