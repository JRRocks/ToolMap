# Aperçus P41 : photos des waypoints

Conception de P41.14 et P41.15 (photos des waypoints, partage, groupe, sauvegarde ; création et effacement depuis la
bibliothèque). Rien de ce dossier n'entre dans l'application.

- `index.html` : les 84 aperçus, rangés par sujet en 15 sections, avec les choix du 9 décembre (« choisie », « non
  retenue ») et les cinq questions encore ouvertes, Q17, Q17 bis, Q18, Q19 et Q20 (l'état d'aujourd'hui, puis une image
  par variante, la recommandée en premier) ; `img/` : leurs PNG (822 × 1828, 2 px par dp).
- `assets/` : scripts de dessin des aperçus (`p41.js`, `p41-ui.js`, `p41-ecrans.js`, `kit.js`, `icones.js`), barres
  d'état, liste de la bibliothèque sans menu, photos de `07-qualite`.
- `outils/` : scripts qui font les barres d'état et la liste sans menu.
- `questions.md` : les choix à faire ; `rapport.md` : ce qui a été fait, mesuré et vérifié.
- Les captures de l'application sont dans `../p41-captures/`. Les 15 qui montraient le SCAN 25 de l'IGN en sont
  retirées le 2026-12-09 (règle 11 du plan ; liste au § 16 de `rapport.md`) ; aucun aperçu ne s'en servait.

## Cartes

Les cartes des aperçus sont celles des captures de l'application, sur OpenStreetMap : © les contributeurs
d'OpenStreetMap, données sous licence ODbL (https://www.openstreetmap.org/copyright). Aucun aperçu ne montre le
SCAN 25 de l'IGN.

## Photos

Les deux photos de `07-qualite` sont sous CC0 (sources et blocs de licence copiés au § 6 de `rapport.md`) :

- lac sous la neige (`assets/lac-*`) : `trakking-by-<auteur>.jpg` du paquet Ubuntu `budgie-wallpapers-groovy` 24.04,
  source https://skitterphoto.com/photos/8323/trakking ;
- plantation de thé (`assets/plantation-*`) : « Amidst the Tea Gardens », `tea-gardens.jpg` du paquet Ubuntu
  `budgie-backgrounds` 3.0-1, source https://github.com/buddiesofbudgie/budgie-backgrounds.

### Forêt, retirée le 2026-12-09

Une autre photo, une forêt, est dans l'historique de ce dossier : les fichiers `assets/foret-vue.jpg`,
`assets/foret-detail.jpg` et `assets/foret-groupe.webp` des commits `f108181`, `cdcb11e` et `b287b80` (2026-12-08), et
l'image `img/07-qualite.png` des commits `cdcb11e`, `b287b80` (2026-12-08) et `7e2dbc8` (2026-12-09). Les fichiers sont
retirés par le commit `7e2dbc8`, l'image est remplacée par le commit `6fb5d96` (2026-12-09). Sa page source la donne
sous CC BY 4.0 ; crédit de ces versions :

- photo : n° 1640 du site magdeleine.co, page titrée « Free Stock Photo by <auteur> n.1640 - Magdeleine » (nom de
  l'auteur masqué ici) ; « Forest road » n'est que le nom de son fichier dans le paquet Ubuntu
  `budgie-wallpapers-kinetic` 24.04, `forest_road_by_<auteur>.jpg` ;
- auteur et source : nommés par le fichier `copyright` que publie Ubuntu pour le paquet source `budgie-wallpapers`
  24.04, d'où vient ce paquet, bloc `Files: forest_road_by_…` (lignes 1264 à 1267 : l'auteur à la ligne `Copyright:`,
  l'adresse de la page de la photo à la ligne `Comment:`) :
  https://changelogs.ubuntu.com/changelogs/pool/universe/b/budgie-wallpapers/budgie-wallpapers_24.04/copyright
  (ce dépôt public n'écrit aucun nom de personne, ni dans une adresse : l'adresse de la page en contient un) ;
- licence : Creative Commons Attribution 4.0 International (CC BY 4.0),
  https://creativecommons.org/licenses/by/4.0/ ; le fichier `copyright` du paquet dit « CC0 », la page source dit
  « CC BY » (la mention « CC BY-ND » de cette page est celle d'une vignette voisine) ;
- modifications : photo réduite à 640 × 426 px (`foret-vue.jpg`), un détail recadré (488 × 289 px,
  `foret-detail.jpg`), photo réduite à 400 × 266 px et recompressée en WebP (9 468 octets, `foret-groupe.webp`), les
  trois posées dans `07-qualite.png`.
