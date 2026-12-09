# Images retirées du dépôt : cartes de l'IGN sous licence

Choix de l'utilisateur du 2026-12-09 (« Licences des cartes », question 1, mot pour mot) : « 1. les images avec le
SCAN 25 : a, retirer, refaire sur cartes libres ». Le SCAN 25, le SCAN 100 et les autres cartes servies avec la clé
`ign_scan_ws` (« IGN Cartes », « IGN SCAN 25 Touristique ») ne sont pas libres de droit : les images du dépôt qui
les montrent, même en partie (bande derrière un panneau, vignette d'une carte), en sont retirées le 2026-12-09.
L'historique git les garde (`git log --diff-filter=D --name-only -- docs/previews`). Les pages et documents qui
les citent montrent désormais une image absente ; les aperçus encore utiles se refont sur des cartes libres
(OpenStreetMap, IGN Plan v2, IGN Pentes, photographies aériennes de l'IGN).

Retirées (80) :

- `docs/previews/design-images/` (12) : `actuel-02-menu.jpg`, `actuel-03-cartes.jpg`, `actuel-04-traces-panel.jpg`, `actuel-05-position.jpg`, `actuel-14-available.jpg`, `crete-01-menu.jpg`, `crete-02-available.jpg`, `crete-04-tracks-panel.jpg`, `crete-05-position.jpg`, `crete-06-maps-panel.jpg`, `crete-08-map.jpg`, `crete-09-night.jpg`
- `docs/previews/p17-format-sans-place/` (11) : `actuel-800x60.jpg`, `carte-apres.jpg`, `carte-avant.jpg`, `carte-format.jpg`, `rendu-c-800x60.jpg`, `rendu-c-800x82.jpg`, `rendu-p1-apres-cadre.jpg`, `rendu-p1-apres-feuille.jpg`, `rendu-p1-avant.jpg`, `rendu-p1-cadre.jpg`, `rendu-p1-feuille.jpg`
- `docs/previews/p20-images/` (1) : `impression-sortie-ski-avant-apres.jpg`
- `docs/previews/p24-images/` (12) : `1-pontcharra-31T-5km.jpg`, `2-pontcharra-32T-5km.jpg`, `3-pontcharra-32T-10km.jpg`, `emulateur-0.4.71-grille-absente.jpg`, `emulateur-0.4.72-z11.png`, `emulateur-0.4.73-dezoom.jpg`, `emulateur-0.4.73-jonction.jpg`, `emulateur-0.4.73-large.jpg`, `emulateur-0.4.74-dezoom.jpg`, `emulateur-0.4.74-jonction.jpg`, `emulateur-0.4.74-large.jpg`, `emulateur-0.4.76-pdf-jonction.jpg`
- `docs/previews/p26/` (7) : `emu-p26-feuille.jpg`, `emu-p26-ligne.jpg`, `emu-p26-produit.jpg`, `emu-p26-roue.jpg`, `emu-p26-teinter.jpg`, `emu-produit-plan-scan25.jpg`, `map-ign-scan25.jpg`
- `docs/previews/p28/` (7) : `emu-enregistre.jpg`, `emu-espace.jpg`, `emu-gomme-a.jpg`, `emu-gomme.jpg`, `emu-stylo-traits.jpg`, `emu-stylo-vide.jpg`, `emu-tuile.jpg`
- `docs/previews/p39-groupes/img/` (7) : `05-carte-A.png`, `05-carte-B.png`, `05-carte-C.png`, `05-carte-actuel.png`, `06-fiche-A.png`, `06-fiche-B.png`, `06-fiche-C.png`
- `docs/previews/p39-groupes/tour2/img/` (8) : `03-attente-A.png`, `03-attente-nuit.png`, `06-carte-nuit.png`, `06-carte-vues.png`, `06-carte.png`, `06-fiche-adjoints.png`, `06-fiche-cumul.png`, `06-fiche.png`
- `docs/previews/p41-captures/` (15) : `cartes-et-calques-rando-hiver.jpg`, `conditions-snowbase.jpg`, `conditions-zoom-altitude-et-ou.jpg`, `conditions-zoom-altitude-sombre.jpg`, `croquis-forme-zone.jpg`, `dialogue-zoom-du-calque.jpg`, `fiche-ign-pentes.jpg`, `rando-hiver-z10-chamonix-zermatt.jpg`, `rando-hiver-z11-chamonix.jpg`, `rando-hiver-z14-ign-pentes-100.jpg`, `rando-hiver-z14-mode-nuit.jpg`, `rando-hiver-z14-reference.jpg`, `rando-hiver-z14-sans-ign-pentes.jpg`, `rando-hiver-z14-sans-snowbase.jpg`, `rando-hiver-z14.jpg`

## Images intégrées aux pages, remplacées le 2026-12-09

Même choix de l'utilisateur, appliqué ensuite aux images que 59 pages HTML de `docs/previews/` portent en elles
(base64 : attribut `src`, ou chaîne d'un script pour `p25-…-emulateur`, `p26-teinte-emulateur` et
`p31-mise-a-jour-emulateur`). Les 483 images ont été regardées une à une. Celles qui montrent une carte de la clé
`ign_scan_ws` (SCAN 25, SCAN 25 Touristique, « IGN Cartes »), même en partie ou en vignette, et celles où le doute
restait (carte assombrie, petite échelle), sont remplacées par un cadre gris de la même taille : « Image retirée —
carte de l'IGN sous licence — 2026-12-09 ». Quand la carte ne paraissait que sur une bande de quelques pixels autour
d'un dialogue, seule cette bande est peinte en gris (« masquée »), le dialogue reste. Restent les images sans carte,
et celles qui montrent OpenStreetMap, OpenTopoMap, IGN Pentes, les photographies aériennes de l'IGN ou les fonds
dessinés des rendus. L'historique git garde les pages d'avant.

192 images remplacées et 6 masquées, dans 44 pages ; les numéros suivent l'ordre des images dans le fichier (pour un
script, le nom de l'image) :

- `cadre-impression-emulateur.html` : 3 remplacées (1, 2, 3)
- `design-00-style-emulateur.html` : 7 remplacées (1, 2, 4, 5, 6, 8, 9)
- `design-01-carte-emulateur.html` : 9 remplacées (1, 2, 3, 4, 5, 6, 7, 8, 9)
- `design-01-carte.html` : 3 remplacées (1, 2, 3)
- `design-02-menu-rendu.html` : 10 remplacées (1, 3, 4, 6, 7, 9, 10, 12, 13, 15)
- `design-02-menu.html` : 1 remplacée (1)
- `design-03-cartes-rendu.html` : 10 remplacées (1, 3, 4, 6, 7, 9, 10, 12, 13, 15)
- `design-03-cartes.html` : 1 remplacée (1)
- `design-04-traces-rendu.html` : 14 remplacées (1, 3, 10, 12, 13, 15, 16, 18, 19, 21, 28, 30, 31, 33)
- `design-04-traces.html` : 1 remplacée (1)
- `design-05-position-rendu.html` : 12 remplacées (1, 3, 4, 6, 7, 9, 10, 12, 13, 15, 16, 18)
- `design-05-position.html` : 1 remplacée (1)
- `design-06-cartes-disponibles-rendu.html` : 4 remplacées (1, 3, 4, 6)
- `design-06-cartes-disponibles.html` : 1 remplacée (1)
- `design-07-telechargements-rendu.html` : 8 remplacées (1, 3, 4, 6, 7, 9, 10, 13)
- `design-07-telechargements.html` : 1 remplacée (1)
- `design-08-partage-rendu.html` : 2 remplacées (13, 15)
- `design-08-partage.html` : 1 remplacée (1)
- `design-09-reglages-rendu.html` : 2 remplacées (15, 18)
- `design-09-reglages.html` : 1 remplacée (1)
- `design-10-outils-rendu.html` : 10 remplacées (13, 15, 16, 18, 19, 21, 22, 24, 25, 27)
- `design-10-outils.html` : 1 remplacée (1)
- `p14-defauts-emulateur.html` : 3 masquées (3, 4, 20)
- `p14-defauts.html` : 1 masquée (17)
- `p14-fonctions-emulateur.html` : 6 remplacées (1, 2, 3, 11, 16, 17)
- `p14-fonctions.html` : 7 remplacées (1, 4, 6, 7, 8, 9, 13)
- `p17-impression-emulateur.html` : 5 remplacées (2, 4, 6, 8, 9)
- `p19-routing-emulateur.html` : 11 remplacées (1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11)
- `p19-routing.html` : 4 remplacées (1, 2, 3, 4)
- `p20-7-sortie-ski-emulateur.html` : 2 remplacées (1, 2)
- `p23-saisie.html` : 2 remplacées (2, 6) ; 2 masquées (4, 5)
- `p24-comparaison.html` : 3 remplacées (1, 2, 3)
- `p25-enregistrer-favori-emulateur.html` : 5 remplacées (1, « entree », « choix », « apres », « retablir »)
- `p25-enregistrer-favori.html` : 1 remplacée (1)
- `p25-partage-sauvegarde-emulateur.html` : 5 remplacées (1, « entree », « recevoir », « sauvegarder », « reussie »)
- `p25-partage-sauvegarde.html` : 1 remplacée (1)
- `p25-renommer-groupe.html` : 9 remplacées (1, 2, 3, 8, 9, 10, 11, 12, 18)
- `p26-teinte-emulateur.html` : 7 remplacées (« IMG_e04 », « IMG_e08 », « IMG_e09 », « IMG_e10 », « IMG_e11 », « IMG_e20 », « IMG_pdf »)
- `p27-creer-pour-le-groupe.html` : 2 remplacées (5, 6)
- `p28-formes.html` : 4 remplacées (1, 2, 3, 4)
- `p31-mise-a-jour-emulateur.html` : 12 remplacées (« nospace », « net », « banner », « land », « plus », « dlg », « prog », « fail », « perm », « conf », « protect », « after »)
- `p39-groupes/index.html` : 1 remplacée (1)
- `p39-groupes/tour2/index.html` : 1 remplacée (1)
- `print-croquis-variantes.html` : 1 remplacée (1)
