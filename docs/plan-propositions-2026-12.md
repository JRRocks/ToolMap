# Propositions du 7 décembre 2026 : plan de conception (P41)

> Plan détaillé de la phase P41 de `docs/PLAN.md`. Origine : page de 33 propositions envoyée à l'utilisateur le
> 2026-12-07 ; sa réponse du 2026-12-08 est recopiée telle quelle dans `docs/JOURNAL.md` (session 128). Les
> propositions « plus tard » et « non » sont dans `docs/idees-futur.md`. Document de travail : à supprimer quand
> toutes les tâches P41 ont leur aperçu validé et leur spec.

## 1. La demande

- « Lance des nested cloud session pour concevoir les différentes fonctionnalités » (2026-12-08).
- Ses priorités parmi les ajouts : N1 « ma P1 », N2 « ma P2 », N7 « ma P3 ».
- Concevoir, ici : étudier le code et les données, écrire la spec, dessiner les aperçus (état actuel, état proposé,
  variantes), lister les questions. **Aucun code avant le « oui » de l'utilisateur sur l'aperçu** (`CLAUDE.md`,
  « Modifications UI/UX »). Une partie sans effet visible se conçoit de même (spec, rapport), sans aperçu.

## 2. Règles communes aux sessions de conception

1. **Base.** Une session cloud démarre sur `main`. Avant tout travail :
   `git fetch origin conception/groupes-hierarchiques && git merge --ff-only origin/conception/groupes-hierarchiques`
   (avance rapide : `main` en est l'ancêtre ; si la fusion refuse, ta branche est neuve :
   `git reset --hard origin/conception/groupes-hierarchiques`). Le fichier `.conception-privee` reste à la racine :
   sans lui, chaque push de ta branche publierait une release que la mise à jour intégrée proposerait aux téléphones
   des utilisateurs de la version publique (ADR-124). Ne pousse que sur ta branche `claude/…`, jamais sur `main` ni
   sur `conception/groupes-hierarchiques`.
2. **Ce que tu ne modifies pas** : `docs/JOURNAL.md`, `docs/PLAN.md`, `docs/DECISIONS.md`, `docs/idees-futur.md`,
   `docs/RECETTE.md` et `docs/specs/ui-index.md` (sauf la session `p41-mise-a-jour`, pour P41.20), `CLAUDE.md`,
   `version.properties`, et rien de ce qui entre dans l'empreinte de version (`app/build.gradle.kts`,
   `appSourceFingerprint`) : les fichiers Gradle et les dossiers `app/`, `core/`, `data/`, `p2p/`, `engine/`, hors
   `src/test…`. Sinon la CI échoue (`version.properties` ne correspond plus) et les sessions se marchent dessus. Un
   prototype ou une mesure va dans un test (`src/test…`) ou sous `tools/`.
3. **Où tu écris** : `docs/previews/p41-<sujet>/` (aperçus HTML et PNG, `questions.md`, `rapport.md`) et tes specs
   (`docs/specs/<nom>.md`, nouvelle, ou une section ajoutée à la spec existante de ton domaine).
4. **Aperçus.** Pour chaque écran touché : l'état actuel et l'état proposé, plusieurs variantes quand un choix se pose.
   En PNG à la largeur d'un téléphone (environ 400 px CSS), avec leur HTML. L'état actuel vient d'un test de rendu
   (`app/src/test/kotlin/…/*RenderTest.kt`, Robolectric, `captureToImage`), d'une capture déjà dans `docs/previews/`,
   ou d'une reconstitution fidèle du code Compose (dis laquelle). Textes en français, avec les accents ; style des
   aperçus existants (`docs/previews/design-*.html`, `docs/previews/p39-groupes/`). Sans navigateur sans tête pour
   faire les PNG, pousse le HTML seul : le Master fera les images.
5. **Questions** : `questions.md`, numérotées, chacune avec ses choix (lettres), ta recommandation en premier et l'image
   à regarder. Tu ne poses aucune question à l'utilisateur : la session principale (le Master) les lui pose et te
   transmet ses réponses mot pour mot, par message.
6. **Rapport** : `rapport.md` : ce que tu as fait, sources consultées (liens), mesures, ce que tu n'as pas pu vérifier
   (dont ce qui demande un vrai téléphone), découpage proposé en tâches (`P41.x.y`) avec critères d'acceptation,
   décisions d'architecture proposées (sans numéro : le Master les numérote dans `docs/DECISIONS.md`), domaines
   réseau qui t'ont été fermés.
7. **Library** : avant de concevoir une brique, regarde l'`INDEX.md` de https://github.com/JRRocks/Library (public) ;
   une brique reprise se signale dans le rapport, avec ce qu'elle a donné.
8. **Rien de privé** (dépôt public) : ni adresse, ni nom de personne, ni chemin de poste, ni position réelle, ni lien
   d'invitation. Aucune clé d'API dans le dépôt, et aucune demandée dans une conversation. Commits signés
   `JRRocks <314636139+JRRocks@users.noreply.github.com>`, en français, préfixés par l'ID de tâche (`[P41.1] …`).
9. **Pousse** à chaque étape utile (aperçus prêts, questions prêtes), pas seulement à la fin.
10. **Fin de la conception** : une fois les aperçus, `questions.md` et `rapport.md` poussés, écris en dernière ligne de
    `rapport.md` « Conception prête, en attente des choix », pousse, et arrête-toi. La suite viendra par message du
    Master.

11. **Licences des cartes** (choix de l'utilisateur, 2026-12-09, page de choix, mot pour mot ; transmis à toutes les
    sessions le jour même) : « 1. les images avec le SCAN 25 : a, retirer, refaire sur cartes libres » ; « 2. le SCAN 25 dans l’application : pas de choix — les clés sont ouvert depuis 2025, revérifie » ;
    « 3. OpenSnowMap : pas de choix — ne change rien » ; « Sans réponse : Licences des cartes 2, Licences des cartes 3, Photos des waypoints, bibliothèque 4 » : la 4 des waypoints porte aussi une note.
    Aucune image nouvelle ne montre le SCAN 25 de l'IGN : les aperçus se font sur des cartes libres (OpenStreetMap,
    IGN Pentes), captures de l'application comprises, et les fichiers qui le montrent sortent du dépôt (l'historique
    les garde). Le Master revérifie les conditions de l'IGN pour le SCAN 25 de l'application. « SnowBase Map »
    (OpenSnowMap) ne change pas.

**Licences des cartes, suite** (choix de l'utilisateur, 2026-12-12, 3e page de choix, mot pour mot) : « 1. les images IGN sur main : a, retirer maintenant » (fait le jour même : 65 images et 44 pages, commit `588cf9c` de `main`) ; « 2. le SCAN 25 dans l’application : c, rien ne change ».

## 3. Les sessions et leurs tâches

Chaque session a sa consigne, `docs/BRIEF-p41-<sujet>.md` (même texte que son message de lancement).

### 3.1 `p41-pente-zone` : P41.1 (N1, priorité 1) et P41.2 (N2, priorité 2)

Mots de l'utilisateur :
- N1 : « Ceci est ma P1 des ajouts intéressant, vois même pour inclure récupérer les données du BERA
  https://meteofrance.com/meteo-montagne/alpes-du-nord/risques-avalanche et adapter la OpenSnowMap et IGN pente en
  fonction des calculs du BERA. Donc taux de risque selon versan avec jeux de couleur pour les risques de 1 à 5 ou »
  (la note s'arrête là : le Master lui demande la suite et te la transmettra).
  Suite de la note, 2026-12-09 (page de choix, mot pour mot ; transmise à la session le jour même) : « Rien ».
- N2 : « Idée très intéressante ce sera ma P2 ».

À étudier :
- Pente et orientation tirées des altitudes déjà stockées (tuiles Terrarium) : méthode (par exemple Horn, 3 × 3),
  résolution réelle selon la latitude et le zoom, bords de tuiles ; place dans le moteur natif (`:engine`, Rust) avec
  sa référence Kotlin, parité au bit près (ADR-119, `docs/specs/native-engine.md`) ; coût mesuré par tuile, comme
  `docs/specs/elevation-maps.md` l'a fait pour l'altitude.
- Les « Conditions d'affichage » existantes (bande d'altitude, plage de zoom, ET / OU : `docs/specs/elevation-maps.md`,
  `LayerConfig`) : y ajouter pente, orientation, zone et saison sans alourdir le panneau.
- Le bulletin d'avalanche (BERA) : d'où ToolMap peut tirer les données (API publique de Météo-France
  « DonneesPubliquesBRA », avec une clé gratuite ; bulletins de l'EAWS au format CAAML ; autre source), leur contenu
  (risque de 1 à 5 par massif, limite d'altitude, orientations les plus exposées, évolution dans la journée, validité),
  leur licence, les contours des massifs ; comment les récupérer sans secret dans le dépôt (si une clé est
  nécessaire, comment l'utilisateur la saisit dans ToolMap) ; le bulletin du jour gardé pour le hors-ligne.
- Les couleurs des pentes selon le risque du versant (1 à 5) appliquées aux calques « IGN Pentes » et OpenSnowMap déjà
  proposés, ou à un calque calculé par ToolMap : plusieurs jeux de couleurs en variantes.
- Ce que l'écran dit pour ne jamais passer pour un feu vert : une aide à la décision, ni le bulletin ni le terrain.
- N2 : contours des pays (source, licence, poids), zone dessinée, saison (dates) ; coût par pixel ; l'exemple d'une
  traversée Chamonix–Zermatt sur une seule carte continue.
- Aperçus : le panneau « Conditions d'affichage » avec les nouvelles conditions, la carte teintée selon le risque, où
  l'on lit le bulletin (massif, date, risque, orientations), la zone et la saison.

#### Proposition N1 — Carte selon la pente et l’orientation

- **Proposition** : Deux nouvelles conditions dans « Conditions d’affichage » : la pente (ex. plus de 30°) et l’orientation (ex. de nord-ouest à est), combinables avec l’altitude et le zoom. ToolMap calcule pente et orientation lui-même, hors ligne, avec les altitudes qu’il stocke déjà, partout dans le monde.
- **Exemple** : En ski de randonnée : teinter en rouge les pentes de plus de 30° orientées comme le bulletin d’avalanche du jour (nord à est, au-dessus de 2 200 m) ; ou n’afficher « IGN Pentes » que sur les versants nord.
- **Ce qui existe ailleurs** : Yéti (camptocamp) et Skitourenguru croisent déjà bulletin et pentes, en ligne ; White Risk le fait pour la Suisse. Le faire hors ligne, sur n’importe quelle carte, avec tes propres réglages, est rare.
- **Ce qui existe déjà dans ToolMap** : Le masque d’altitude du moteur Rust et les altitudes déjà stockées.
- **Limites** : Altitudes au pas d’environ 30 m : bon pour les grands versants, pas pour juger un couloir. Ne remplace ni le bulletin ni le terrain.
- **Note** : Option : préremplir l’altitude et les orientations d’après le bulletin du massif (données publiques de Météo-France, avec une clé gratuite à saisir dans ToolMap ; le fichier européen, sans clé, ne donne que le niveau de danger). Une aide à la décision, jamais un feu vert.
- **Effort estimé** : moyen

#### Proposition N2 — Carte selon la zone, le pays ou la saison

- **Proposition** : Une condition « zone » : un calque ne s’affiche que dans un pays ou dans une zone dessinée. Les meilleures cartes officielles de chaque côté d’une frontière forment alors une seule carte continue (IGN en France, swisstopo en Suisse…). En option, une condition « saison » : un calque seulement l’hiver.
- **Exemple** : Une traversée Chamonix–Zermatt sans changer de carte ; les itinéraires hivernaux affichés de décembre à avril.
- **Ce qui existe ailleurs** : AlpineQuest et la plupart des applications obligent à changer de carte à la frontière.
- **Ce qui existe déjà dans ToolMap** : « Conditions d’affichage » et le masque par pixel ; les contours des pays pèsent quelques centaines de Ko.
- **Effort estimé** : moyen

**Choix de l'utilisateur sur les aperçus, 2026-12-09** (page de choix, mot pour mot ; transmis à la session le jour même) :

1. ranger les conditions : a, une ligne par condition
2. unité des pentes : b, toujours en degrés
3. couleurs des niveaux : b, échelle chaude sans vert
4. pentes à colorer : c, comme a, pente minimale réglable
5. niveau changeant dans la journée : a, le plus fort de la journée
6. IGN Pentes et bulletin : a, opacité selon le bulletin
7. SnowBase Map et bulletin : a, au-dessus de la neige du bulletin
8. « Rando Hiver » et bulletin : a, oui, calques selon le bulletin
9. source des bulletins : a, Météo-France, clé personnelle
10. quelles zones : a, pays, massifs, Croquis
11. contours des pays : a, monde à 100 m, OpenStreetMap
12. régler la saison : a, jour au jour, préréglages
13. phrases de mise en garde : a, oui, telles quelles — Avec lien du bulletin
14. lettres des versants : a, lettres de l’application
15. pente dans le menu rapide : a, oui, pente et versant
16. ordre du code : a, pente et orientation d’abord

Transmis aussi à la session : la réponse 9 de `p41-relief` (« 9. l’ombre sur une couche de pentes : b, tout au-dessus » ; la question disait que la même
règle vaut pour les niveaux de risque), les réponses 8 et 9 de `p41-couches` (un favori « Couverture » et une seule
pastille « légende » pour toutes les couches, risque d'avalanche compris) et la règle 11 du § 2. La note de la 13 se
dessine d'abord en aperçu.

**Choix de l'utilisateur sur les aperçus, 2026-12-12** (4e page de choix, mot pour mot ; transmis à la session le jour même) :
« Pente 17. le réglage de la pente minimale : a, oui, le curseur convient » ; « Pente 18. le lien vers le bulletin : a, oui, les deux — Rajoute quelque icône pour guidé le regard mais le text doit rester defacto au bulletin » ; « Pente 19. le nom de l’action du bandeau : a, nommée « Bulletin » ». Les icônes du 18 sont à montrer en aperçu.

Réponses de l'utilisateur à la 5e page (2026-12-12), mot pour mot : « Pente 20. icônes autour du lien bulletin : b, la phrase dans un cadre » ; « Pente 21. bandeau d’IGN Pentes et légende : a, oui, comme le risque ». Transmises le 2026-12-13.

### 3.2 `p41-barometre` : P41.3 (N7, priorité 3)

Mots de l'utilisateur : « Ce sera ma P3, le rythm de prise de mesure devra se calé sur le rythm GPS pour la
préservation de la batterie, sauf si peu energivor ».

À étudier :
- L'existant : baromètre, filtre de Kalman sur la pression ramenée au niveau de la mer, calage par les altitudes
  stockées (trouver le code et sa spec) ; il manque l'historique.
- Le coût en énergie d'un capteur de pression (mesures groupées par le capteur, `maxReportLatencyUs`, capteurs
  « wake-up », documentation des fabricants) contre celui du GPS ; le rythme proposé, avec et sans enregistrement de
  trace, écran éteint. Dire ce qui ne se vérifie que sur un vrai téléphone.
- Historique de 24 h (stockage, taille), courbe, alerte de chute rapide (seuil réglable, par exemple 3 hPa en 3 h),
  écran éteint et hors ligne, téléphones sans baromètre.
- Aperçus : la courbe, l'alerte (notification), les réglages.

#### Proposition N7 — Baromètre qui annonce la dégradation

- **Proposition** : Garder 24 h de pression ramenée au niveau de la mer, corrigée par l’altitude du relief sous tes pieds pour rester juste même en marchant ; courbe sur 24 h et alerte si la pression chute vite (seuil réglable, ex. 3 hPa en 3 h).
- **Exemple** : Un bivouac ou une longue course sans réseau : l’arrivée d’une perturbation se voit avant les nuages.
- **Ce qui existe ailleurs** : L’« alarme orage » des montres de montagne n’est fiable qu’à l’arrêt ; la correction par le relief la rend utilisable en marchant.
- **Ce qui existe déjà dans ToolMap** : Le baromètre et son calage par le relief existent déjà ; il manque l’historique.
- **Limites** : Seulement les téléphones qui ont un baromètre ; une tendance, pas une prévision.
- **Effort estimé** : petit à moyen

**Choix de l'utilisateur sur les aperçus, 2026-12-08** (page de choix, mot pour mot ; transmis à la session le jour même) :

1. le rythme des mesures GPS éteint : A, une mesure toutes les 10 min — Avec option B
2. le seuil d’alerte : A, 3 hPa en 3 h
3. où voir la pression : A, ligne dans le panneau Positionnement
4. l’écran Baromètre : A, écran simple
5. l’alerte pendant la marche : A, même seuil en marchant
6. le son de l’alerte la nuit : A, comme les autres alertes
7. l’alerte allumée d’office : A, allumée d’office
8. la durée de l’historique : A, 72 h avec « 3 jours »

### 3.3 `p41-relief` : P41.4 (N3) et P41.5 (N6)

Mots de l'utilisateur sur N3 : « Fonctionnalité pratique pour un photographe pas pour un randonneur, il faudra travail
sur les menus pour ne pas encombré les options ».

À étudier :
- Position du soleil : la Library a le moteur `astro-soleil-lune` (lever, coucher, midi solaire, hors ligne),
  https://github.com/JRRocks/Library/blob/main/moteurs/astro-soleil-lune/README.md ; le reprendre ou l'étendre
  (hauteur et azimut à toute heure).
- Ombre du relief : horizon local par lancer de rayons sur les altitudes stockées, dans le moteur natif avec sa
  référence Kotlin (ADR-119) ; portée de la recherche (crêtes lointaines hors de la tuile), coût, précision (pas
  d'environ 30 m). Sur un point : heures réelles d'arrivée et de départ du soleil derrière les crêtes.
- Ce qu'on voit d'ici : champ de vision depuis un point et une hauteur d'œil (même calcul d'horizon), ligne de vue
  entre deux points avec le profil d'altitude existant. Une seule brique pour les deux outils.
- Où vivent ces outils sans encombrer les menus (par exemple un outil « Relief » dans « Outils ») : en variantes.
- L'heure de la nuit dont P41.6 a besoin (session `p41-sortie`) : dire dans la spec quelle fonction de `:core` la
  donnera (coucher astronomique, ou soleil derrière les crêtes).
- Le calcul de vue peut aussi servir au mode « antennes » de P41.12 (session `p41-couches`) : le prévoir.
- Aperçus : la carte ombrée à une date et une heure (réglage du temps), la fiche d'un point (heures du soleil), le
  champ de vision, la ligne de vue, l'entrée dans les menus.

#### Proposition N3 — Soleil et ombre du relief

- **Proposition** : À une date et une heure choisies, la carte s’assombrit là où le relief cache le soleil. Sur un point : l’heure réelle où le soleil arrive et repart derrière les crêtes, plus le lever, le coucher et le crépuscule.
- **Exemple** : Choisir un bivouac au soleil du matin ; savoir quand une pente de printemps ramollit ou reste gelée ; une via ferrata à l’ombre l’après-midi ; une photo.
- **Ce qui existe ailleurs** : CalTopo, Shadowmap et ShadeMap le font en ligne, souvent en payant ; hors ligne, seules des applications de panorama ou de photo (PeakFinder, Planit) tiennent compte du relief. Sur une carte hors ligne Android, presque rien. ToolMap n’a encore aucun calcul de soleil.
- **Ce qui existe déjà dans ToolMap** : Altitudes stockées et moteur Rust (calcul par pixel).
- **Limites** : Relief au pas d’environ 30 m, sans arbres ni bâtiments.
- **Effort estimé** : moyen à gros

#### Proposition N6 — Ce qu’on voit d’ici

- **Proposition** : Depuis un point et une hauteur d’œil, colorer tout ce qui est visible à la ronde ; entre deux points, dire s’ils se voient (profil avec la ligne de vue).
- **Exemple** : Placer un guetteur ou un relais radio (la portée d’un talkie-walkie suit souvent la vue directe) ; choisir un point photo ; savoir si l’on est visible depuis la station ou le refuge.
- **Ce qui existe ailleurs** : CalTopo et ATAK le font, en ligne ou en version professionnelle ; presque absent des applications de randonnée.
- **Ce qui existe déjà dans ToolMap** : Altitudes stockées, moteur Rust, profil d’altitude existant.
- **Limites** : Ni arbres ni bâtiments : un point « visible » en forêt peut être caché.
- **Effort estimé** : moyen

**Choix de l'utilisateur sur les aperçus, 2026-12-08** (page de choix, mot pour mot ; transmis à la session le jour même,
et le 6 aussi à la session `p41-sortie`) :

1. où ouvrir l’outil : b, ligne dans le menu d’un point
2. l’ombre sur la carte : b, ombre et pentes au soleil en orange
3. la fiche du soleil d’un point : a, bande d’horizon — Je ne comprend pas l'intérêt du relief depuis ce menu, étaye, si aucun intérêt par pour le b
4. le champ de vision : a, visible coloré
5. ce que la vue cherche à voir : a, une personne debout
6. l’heure de la nuit pour le demi-tour : c, dernier soleil derrière les crêtes
7. les altitudes hors ligne : pas de choix
8. l’altitude d’où part la vue : a, altitude connue du point

La question 7 est restée sans réponse : le Master la repose.

**Choix de l'utilisateur, 2026-12-09** (question 7 reposée, page de choix, mot pour mot ; transmis à la session le
jour même) :

7. les altitudes hors ligne : a, ligne Altitudes dans Enregistrer une zone

**Choix de l'utilisateur, 2026-12-09** (question 3 reposée et question 9, page de choix, mot pour mot ; transmis à la
session le jour même, et la 9 aussi à la session `p41-pente-zone`) :

3. la fiche du soleil d’un point : a, garder la bande d’horizon
9. l’ombre sur une couche de pentes : b, tout au-dessus

Transmis aussi : les réponses 8 et 9 de `p41-couches` (un favori « Couverture » et une seule pastille « légende »
pour toutes les couches, ombre du soleil comprise) et la règle 11 du § 2.

**Choix de l'utilisateur sur les aperçus, 2026-12-12** (3e page de choix, mot pour mot ; transmis à la session le jour même) :
« 9 b. aperçus de la réponse 9 b : a, oui, c’est bon ». Questions 10 et 11 : posées sur la 4e page.

**Choix de l'utilisateur sur les aperçus, 2026-12-12** (4e page de choix, mot pour mot ; transmis à la session le jour même) :
« Soleil 10. les deux lignes « Altitudes » : a, deux lignes, chacune sa case » ; « Soleil 11. les altitudes, « Cartes » repliée : a, le résumé nomme les altitudes ».

### 3.4 `p41-sortie` : P41.6 (N4), P41.7 (A8) et P41.8 (N8)

À étudier :
- N4 : le temps restant existe déjà (règle DIN 33466 : 4 km/h, 300 m/h en montée, 500 m/h en descente) ; apprendre
  l'allure sur les traces enregistrées (montée, descente, plat) ; l'heure de la nuit : coucher astronomique d'abord
  (Library `astro-soleil-lune`), soleil derrière les crêtes ensuite (session `p41-relief`) ; où et quand l'alerte
  apparaît.
- A8 : « Revenir par le même chemin » dans le menu Position pendant un enregistrement : guidage sur la trace en cours à
  l'envers, avec l'alerte d'écart existante. L'alerte de demi-tour peut le proposer.
- N8 : le « veilleur » est un membre d'un groupe « Entre amis » (relais Firebase existant) ; son téléphone tient le
  minuteur, sans serveur en plus ; « Je suis rentré » ; ce que son téléphone montre et fait sonner à l'échéance plus la
  marge (dernière position, itinéraire, quoi dire au 112) ; cas limites (veilleur hors réseau, heure changée en route,
  retour annoncé autrement). Différent de l'idée « prévenir la permanence d'un membre perdu » (`docs/idees-futur.md`).
- Aperçus : l'alerte de demi-tour, « Revenir par le même chemin », la préparation d'une sortie avec veilleur, l'alarme
  chez le veilleur.

#### Proposition N4 — Heure limite de demi-tour

- **Proposition** : Pendant « Aller vers » ou « Suivre cette trace », ToolMap compare le temps restant (aller, et retour si on le veut) à l’heure de la nuit ou à une heure choisie, et prévient : « Demi-tour avant 14 h 40 pour rentrer de jour ». Il apprend ton allure sur tes traces enregistrées (montée, descente, plat) au lieu de la règle fixe actuelle (4 km/h, 300 m/h en montée, 500 m/h en descente).
- **Exemple** : Une course d’hiver qui traîne ; un groupe plus lent que prévu.
- **Ce qui existe ailleurs** : Les applications donnent une heure d’arrivée, rarement une heure de demi-tour qui tient compte de la nuit et de ta propre allure.
- **Ce qui existe déjà dans ToolMap** : Le temps restant déjà calculé et tes traces ; l’heure de la nuit vient de N3 (sinon, le coucher astronomique).
- **Effort estimé** : petit à moyen

#### Proposition A8 — Revenir par le même chemin, en un geste

- **Aujourd'hui** : On peut suivre une trace à l’envers, mais aucun bouton ne lance le retour par le chemin de l’aller pendant un enregistrement.
- **Proposition** : « Revenir par le même chemin » dans le menu Position pendant l’enregistrement : guidage sur la trace en cours, à l’envers, avec l’alerte d’écart qui existe déjà.
- **Exemple** : Le brouillard tombe, la neige efface les traces de montée.
- **Effort estimé** : petit

#### Proposition N8 — Heure de retour prévue

- **Proposition** : Avant de partir, on confie son itinéraire et son heure de retour à un « veilleur » du groupe (un proche, la permanence du refuge). Sans « Je suis rentré » à l’heure, plus une marge, c’est le téléphone du veilleur qui sonne, avec la dernière position connue, l’itinéraire et quoi dire au 112.
- **Exemple** : Une sortie seul en hiver ; un proche qui attend en bas sans savoir quand s’inquiéter.
- **Ce qui existe ailleurs** : Cairn (iPhone, payant), AllTrails (abonnement) et « Check In » d’Apple le font par leurs serveurs ; le « contrôle de sécurité » des Pixel ne prévient que si le téléphone a encore du réseau. Ici, c’est le téléphone du veilleur qui tient le minuteur : pas de serveur en plus, et l’alerte part même si le randonneur n’a plus ni batterie ni réseau.
- **Ce qui existe déjà dans ToolMap** : Groupes « Entre amis », relais Firebase, dernière position reçue.
- **Note** : Différent de l’idée déjà notée « prévenir la base quand un membre se tait » : ici, c’est l’heure de retour qui compte.
- **Effort estimé** : moyen

**Choix de l'utilisateur, 2026-12-08** (question 6 de `p41-relief`, mot pour mot ; transmis à la session le jour même) :
« 6. l’heure de la nuit pour le demi-tour : c, dernier soleil derrière les crêtes ».

**Choix de l'utilisateur sur les aperçus, 2026-12-09** (page de choix, mot pour mot ; transmis à la session le jour même) :

1. voir l’heure de demi-tour : a, bande dans la pastille
2. marge avant le dernier soleil : a, aucune marge
3. le retour avec « Aller vers » : a, aller et retour
4. ton allure apprise sur tes traces : a, apprise partout, rythme du jour
5. où lancer le retour : a, ligne du menu Position
6. le crochet de l’aller : a, sauter les culs-de-sac
7. où confier ta sortie : b, ligne du menu Position
8. marge avant l’alarme du veilleur : a, 30 minutes
9. ta position pendant la sortie : a, toutes les 5 min
10. la sonnerie du veilleur : a, plein écran, comme un réveil
11. si le veilleur ne réagit pas : a, les autres sonnent 15 min après
12. comment terminer la sortie : a, seulement à la main
13. les mots de la sortie confiée : a, tournures neutres
14. l’heure de demi-tour d’office : b, coupée d’office
15. sans les altitudes de l’arrivée : a, le coucher, dit partout

**Choix de l'utilisateur sur les aperçus, 2026-12-12** (3e page de choix, mot pour mot ; transmis à la session le jour même) :
« 16. le menu Position et la pastille : a, menu par-dessus la pastille » ; « 3 b. durée d’un bloc dans la pastille : a, oui, c’est bon » ; « V. images refaites après le 9 décembre : a, oui, c’est bon ». Question 17 : posée sur la 4e page.

**Choix de l'utilisateur sur les aperçus, 2026-12-12** (4e page de choix, mot pour mot ; transmis à la session le jour même) :
« Demi-tour 17. altitudes du demi-tour, hors réseau : a, cochée avec l’heure de demi-tour ».

### 3.5 `p41-sans-reseau` : P41.9 (N12), P41.10 (A4) et P41.11 (I1)

À étudier :
- A4 : liens `geo:` et textes partagés vers ToolMap ; formats déjà lus par ToolMap (degrés, DMS, UTM, MGRS, Lambert 93 :
  trouver le code de saisie des coordonnées) ; reconnaissance dans un texte libre ; écran du point reçu (« Aller vers »,
  « Enregistrer comme waypoint »).
- N12 : version simple (lien ToolMap envoyé par l'application SMS, sans autorisation) et version automatique
  (autorisation SMS, rythme, chiffrement entre membres d'un groupe, réception) ; un lien assez court pour un SMS de
  160 caractères ; coût ; ce que voit un destinataire sans ToolMap.
- I1 (« remonter ») : l'état actuel de Meshtastic (l'application Android n'offrirait plus d'accès aux autres
  applications depuis mi-2026 : à confirmer, avec la source) ; le protocole des radios en Bluetooth ; la licence de ce
  qu'il faudrait reprendre et sa compatibilité avec celle de ToolMap ; taille des messages, rythme permis,
  chiffrement ; place derrière une interface de transport (`PeerTransport`, ancienne idée P8.9) à côté du relais et
  de WebRTC ; le matériel nécessaire pour essayer (question pour l'utilisateur).
- Aperçus : l'écran d'un point reçu, l'envoi par SMS, l'appairage d'une radio.

#### Proposition N12 — Position par SMS, sans données

- **Proposition** : Quand les données mobiles ne passent plus mais qu’un SMS passe encore (fréquent en montagne), envoyer sa position par SMS sous forme de lien ToolMap ; chez le destinataire, le lien ouvre le point sur la carte. Version simple : par l’application SMS du téléphone, sans autorisation spéciale. Version complète : envoi automatique au rythme choisi, chiffré entre membres d’un groupe.
- **Exemple** : Un membre hors couverture 4G qui garde une barre de réseau.
- **Ce qui existe ailleurs** : Les balises satellite le font ; entre téléphones, presque aucune application.
- **Ce qui existe déjà dans ToolMap** : Liens toolmap:// existants et l’ouverture d’une position reçue (A4).
- **Limites** : Coût des SMS sans forfait illimité. La version automatique demande l’autorisation SMS.
- **Effort estimé** : petit à moyen

#### Proposition A4 — Ouvrir une position reçue

- **Aujourd'hui** : ToolMap n’accepte ni les liens « geo: » ni un texte contenant des coordonnées : il faut les recopier à la main.
- **Proposition** : « Ouvrir avec ToolMap » et « Partager vers ToolMap » pour un lien « geo: » ou un message contenant des coordonnées dans un format que ToolMap lit déjà (degrés, DMS, UTM, MGRS, Lambert 93) : le point s’affiche, avec « Aller vers » et « Enregistrer comme waypoint ».
- **Exemple** : Un ami envoie « 45.0921, 6.0703 » par SMS ; un message donne un point de rendez-vous.
- **Effort estimé** : petit

#### Proposition I1 — Radios LoRa (Meshtastic) : partager sans aucun réseau

- **Proposition** : Positions et messages passent par de petites radios LoRa reliées en Bluetooth (quelques dizaines d’euros, plusieurs km en vue directe), quand il n’y a plus du tout de réseau.
- **Ce qui existe ailleurs** : L’« Opération » vise la montagne sans réseau ; « Ce qu’on voit d’ici » (N6) aiderait à placer un relais.
- **Limites** : Depuis juin 2026, l’application Meshtastic n’offre plus d’accès aux autres applications : ToolMap devrait parler lui-même aux radios en Bluetooth. Gros chantier, à reprendre après les essais terrain.
- **Effort estimé** : gros

**Choix de l'utilisateur sur les aperçus, 2026-12-09** (page de choix, mot pour mot ; transmis à la session le jour même) :

1. l’écran d’une position reçue : A, fiche en bas de la carte
2. par où entre une position : A, les quatre portes
3. plusieurs positions dans un texte : A, liste avec « Tout enregistrer »
4. le lien dans le SMS : A, page ToolMap avec heure et altitude
5. la page et l’ouverture directe : A, la page et son bouton
6. où trouver « Ma position par SMS » : pas de choix — Partage depuis le bouton en haut à gauche de l'écran uniquement, rien depuis le menu "position"
7. le secours automatique par SMS : C, non, la version simple suffit
8. à qui le secours envoie : B, contacts choisis du téléphone
9. la réception des SMS du groupe : B, toucher le lien seulement
10. l’alerte au groupe par SMS : A, réglage à part, tout de suite
11. la licence du code radio : C, MeshCore au lieu de Meshtastic
12. le matériel pour essayer : A, deux SenseCAP T1000-E
13. quand la radio envoie : A, toute seule, toujours ou sans serveur
14. le canal de la radio : A, canal ToolMap du groupe
15. l’ordre des trois propositions : A, position reçue, SMS, puis radio
16. le même geste pour enregistrer : A, fenêtre remplie partout
17. les unités dans le SMS : pas de choix — Le format le plus court en caractères pour la légèreté de transfer, l'application réadapte ensuit au format utilisateur

« Sans réponse : Sans réseau 6, Sans réseau 17 » : les deux portent une note, à dessiner en nouvel aperçu. Réponse 11 C :
la radio passe de Meshtastic à MeshCore ; la session refait la partie I1 pour MeshCore (questions 12 à 14 comprises).
La réponse 10 A envoie l'alerte « aux membres qui ont donné leur numéro » (le numéro de la réponse 8 A), alors que la
réponse 8 est B : le Master pose la question à l'utilisateur, et la session attend sa réponse pour dessiner l'alerte
par SMS.

**Réponse de l'utilisateur, 2026-12-09** (question posée par le Master, page de choix, mot pour mot ; transmise à la
session le jour même) : « 10. l’alerte par SMS, à qui : a, aux contacts choisis ».

**Choix de l'utilisateur sur les aperçus, 2026-12-12** (3e page de choix, mot pour mot ; transmis à la session le jour même) :
« 18. la carte « Serveur injoignable » : a, elle dit où trouver l’envoi » ; « 19. les deux « Partager » d’aujourd’hui : pas de choix — intégré à "partager ma position" » ; « 21. par où passent les positions radio : a, positions sans relais, alerte par relais » ; « 20. un relais pour essayer la radio : a, deux T1000-E, sans relais » ; « 22. la position par SMS pendant l’alerte : a, nouvelle position si tu as bougé » ; « V. images refaites après le 9 décembre : a, oui, c’est bon ». La 19 est à dessiner selon la note, puis à valider en aperçu.

Réponse de l'utilisateur à la 5e page (2026-12-12), mot pour mot : « Sans réseau 19. un seul « Partager ma position » : a, un seul point d’entrée ». Transmise le 2026-12-13.

### 3.6 `p41-couches` : P41.12 (N15) et P41.13 (N16)

Mots de l'utilisateur sur N15 : « 1 mode calculé selon la position des antennes, 1 mode calque des carte déjà créé par
des services en ligne ».

À étudier :
- N15, mode « antennes » : positions des antennes (données ouvertes de l'ANFR ; opérateur, technologie) et portée
  calculée avec le relief : le calcul de vue de la session `p41-relief` (P41.5) peut servir, à coordonner par la spec.
- N15, mode « calque » : cartes de couverture déjà publiées (ARCEP, « Mon réseau mobile », par opérateur et
  technologie) : sous quelle forme elles se téléchargent (tuiles, polygones), licence, poids d'une zone.
- N16 : Biodiv'Sports (zones sensibles, espèces, périodes) : accès aux données, licence, mises à jour, affichage
  pendant la préparation d'un itinéraire.
- Les deux : téléchargement avec la zone hors ligne existante, place dans la liste des calques, date des données
  affichée.
- Aperçus : les deux calques sur la carte, leur légende, leur téléchargement.

#### Proposition N15 — Couverture mobile, hors ligne

- **Proposition** : Un calque des zones couvertes par chaque opérateur (appel, 4G), tiré des données ouvertes de l’ARCEP (« Mon réseau mobile », mises à jour chaque trimestre), à enregistrer avec une zone hors ligne.
- **Exemple** : Savoir où le partage de position marchera, où remonter pour appeler, pourquoi un membre ne donne plus de nouvelles.
- **Ce qui existe ailleurs** : Gaia GPS, onX et CalTopo l’ont pour les États-Unis ; pour la France, les données sont sur le site de l’ARCEP, en ligne, et je ne connais pas d’application de carte hors ligne qui les montre.
- **Ce qui existe déjà dans ToolMap** : Les calques et le téléchargement de zone existants.
- **Limites** : Couverture théorique, déclarée par les opérateurs et vérifiée par sondage : au fond d’une vallée encaissée, elle peut être optimiste.
- **Effort estimé** : moyen

#### Proposition N16 — Zones de quiétude de la faune

- **Proposition** : Un calque des zones sensibles pour la faune (tétras-lyre, chamois…) tiré de Biodiv’Sports, avec leurs périodes, enregistrable hors ligne et visible pendant la préparation d’un itinéraire.
- **Exemple** : Une sortie hors piste en ski de randonnée ou en raquettes, l’hiver, en forêt d’altitude.
- **Ce qui existe ailleurs** : Camptocamp, Visorando et Geotrek les affichent en ligne ; les applications de carte hors ligne les montrent rarement.
- **Ce qui existe déjà dans ToolMap** : Les calques et le téléchargement de zone existants.
- **Limites** : Couvre surtout les massifs français où des partenaires ont saisi les zones.
- **Effort estimé** : petit à moyen

**Choix de l'utilisateur sur les aperçus, 2026-12-09** (page de choix, mot pour mot ; transmis à la session le jour même) :

1. un ou deux calques de réseau : a, un calque, deux modes
2. couleurs du réseau sur la carte : a, bleus et hachures rouges
3. quel opérateur afficher d’office : a, celui de la carte SIM
4. zones de quiétude hors période : a, contour gris pointillé
5. mois des zones de quiétude : a, mois en cours, réglable
6. itinéraire qui traverse une zone : a, alerte avec « Éviter »
7. réseau hors des zones enregistrées : a, à la demande, avec le poids
8. où ajouter les deux calques : a, groupe « Données ouvertes » — Crée moi un nouveau groupe de carte en favorie en plus de été et hiver, et nomme le couverture, il prendra en compte tout les nouveautés mis en place
9. pastille de légende sur la carte : a, une pastille sous les boîtes — nous avons plusieurs carte, couverture réseau, risque avalanche, ombre soleil, wone quiétude, donc 1 pastile nommé "légende" qui ouvre la légende de toute les couverture
10. réseau le plus proche : b, la ligne du réseau seule — cliquable pour plus d'option comme réseau le plus proche
11. membre silencieux sans réseau : a, dire « sans réseau »
12. alerte à l’entrée d’une zone : a, option, éteinte d’office
13. source des données du réseau : a, GitHub prépare les données
14. mode du réseau à l’ajout : a, ARCEP si enregistrée, sinon calcul
15. accord ou licence de Biodiv’Sports : b, publier en citant la source

Les notes des 8, 9 et 10 se dessinent d'abord en aperçu. Le favori « Couverture » (8) et la pastille « légende » (9)
réunissent aussi le risque d'avalanche (`p41-pente-zone`) et l'ombre du soleil (`p41-relief`) : cette session les
dessine, avec les légendes de ces deux sessions, qui en sont prévenues. Sa question 16 (les captures sur le SCAN 25)
a sa réponse dans la règle 11 du § 2.

**Choix de l'utilisateur sur les aperçus, 2026-12-12** (4e page de choix, mot pour mot ; transmis à la session le jour même) :
« Couches 17. heure de l’ombre du relief : a, l’ombre de maintenant » ; « Couches 18. l’interrupteur « Couverture » hors ligne : a, renommer en « Zones enregistrées » » ; « Couches 19. bandeau du risque d’avalanche : a, le risque dans la légende » ; « Couches 20. zones ou risque au-dessus : pas de choix — Selon l'ordre des calques, comme tout les cartes / calques » ; « Couches 21. un groupe ou deux : a, un seul groupe » ; « Couches note 8. favori « Couverture » à valider : a, oui, c’est bon » ; « Couches note 9. pastille « Légende » à valider : a, oui, c’est bon » ; « Couches note 10. ligne du réseau à valider : a, oui, c’est bon ».

### 3.7 `p41-waypoints` : P41.14 (A10) et P41.15 (A13)

Mots de l'utilisateur sur A10 : « Et pouvoir partager le waypoints la photo ».

À étudier :
- A10 : photos de l'appareil photo ou de la galerie jointes à un waypoint ; direction de prise de vue (boussole au
  moment de la photo) en cône sur la carte ; stockage (taille), sauvegarde (`docs/specs/backup-format.md`), export
  GPX / KMZ ; partage d'un waypoint avec sa photo (partage Android, partage des favoris et waypoints du groupe :
  P25, P27 ; poids d'une photo sur le relais).
- A13 : créer une trace, un itinéraire ou un waypoint depuis la bibliothèque ; purger les tuiles stockées d'une zone
  précise (`docs/comparaison-alpinequest-toolmap.md`).
- Aperçus : la fiche d'un waypoint avec ses photos, le cône sur la carte, le partage, les deux gestes de la
  bibliothèque.

#### Proposition A10 — Photos sur les waypoints

- **Aujourd'hui** : Un waypoint n’a ni photo ni note ; les liens d’un GPX sont gardés mais jamais montrés.
  - Correction du Master, 2026-12-08 : la note existe déjà, c'est la description du waypoint (« + Ajouter une description » dans « Modifier le waypoint », affichée par sa fiche) ; il ne lui manque que les photos.
- **Proposition** : Joindre des photos (appareil photo ou galerie) à un waypoint, avec la direction de prise de vue dessinée en cône sur la carte.
- **Exemple** : Repérer un passage, signaler un arbre tombé, montrer le point de rendez-vous.
- **Effort estimé** : moyen

#### Proposition A13 — Bibliothèque : les deux écarts restants avec AlpineQuest

- **Aujourd'hui** : On ne peut pas créer une trace, un itinéraire ou un waypoint depuis la bibliothèque, ni purger les tuiles stockées d’une zone précise.
- **Proposition** : Ajouter ces deux gestes.
- **Effort estimé** : petit

**Choix de l'utilisateur sur les aperçus, 2026-12-09** (page de choix, mot pour mot ; transmis à la session le jour même) :

1. photos dans la fiche : a, bande de vignettes
2. l’appareil photo : b, appareil du téléphone
3. taille des photos gardées : b, l’original, 3 à 12 Mo
4. photos dans la galerie : pas de choix — Prise avec l'app photo du téléphone, donc dossier dans la gallerie
5. quand dessiner les cônes : a, pastille, cônes au toucher — Les côtes apparaise à un certain zoom, 17
6. d’où part le cône : a, lieu de prise de vue
7. partager hors de ToolMap : a, feuille à quatre lignes
8. fichier avec les photos : a, fichier KMZ avec les photos
9. photo envoyée au groupe : a, petite photo dans le point
10. limite par membre : a, 10 par membre
11. photos dans la sauvegarde : a, ligne « Photos » à part
12. position dans les photos partagées : a, oui, avec leur position
13. créer depuis la bibliothèque : a, bouton « Nouveau » + feuille
14. position du waypoint créé : a, position, sinon centre
15. effacer les tuiles d’une zone : a, deux entrées
16. couleur de l’effacement : a, pétrole, comme le reste

La 4 est restée « sans réponse » avec une note : les notes des 4 et 5 se dessinent d'abord en aperçu.

**Choix de l'utilisateur sur les aperçus, 2026-12-12** (3e page de choix, mot pour mot ; transmis à la session le jour même) :
« 17. ce que ToolMap garde : b, rien que le lien » ; « 17 bis. dossier dans la galerie : a, album « ToolMap » » ; « 18. cônes à partir du zoom 17 : a, au toucher, dès le zoom 17 » ; « 19. ce qu’écrit ToolMap dans la galerie : a, rien d’autre que la photo » ; « 20. écran « Direction de la photo » : a, l’écran après chaque photo » ; « V. images refaites après le 9 décembre : a, oui, c’est bon ».

Réponse de l'utilisateur à la 5e page (2026-12-12), mot pour mot : « Waypoints V2. images redessinées pour 17 b : a, oui, c’est bon ». Transmise le 2026-12-13.

### 3.8 `p41-interface` : P41.16 (A7) et P41.17 (A12)

Mots de l'utilisateur sur A12 : « Avec auto suppressions du tuto poir garder de la place ».

À étudier :
- A7 : tout l'écran en rouge sombre, cartes et menus : comment (matrice de couleur sur les tuiles, que le moteur sait
  déjà faire ; thème Compose ; filtre sur toute la fenêtre), luminosité, comment on l'active et on en sort.
- A12 : trois écrans au premier lancement, passables d'un geste. « Auto suppression du tuto » : le contenu d'un APK
  installé ne s'efface pas ; proposer des options (écrans dessinés sans images, contenu téléchargé puis effacé…), avec
  la place en jeu mesurée.
- Aperçus : la carte et un menu en rouge (variantes), les trois écrans d'accueil (variantes).

#### Proposition A7 — Mode nuit rouge

- **Aujourd'hui** : Le mode nuit assombrit seulement les cartes.
- **Proposition** : Tout l’écran en rouge sombre, cartes et menus, pour garder la vision de nuit : départ de nuit en ski de randonnée, bivouac, observation.
- **Limites** : Les couleurs des calques ne se distinguent plus : c’est voulu, on lit le relief et les traces.
- **Effort estimé** : petit

#### Proposition A12 — Premier lancement guidé

- **Aujourd'hui** : Aucun accueil : quelqu’un qui installe ToolMap par « Partager l’app » arrive directement sur l’interface complète.
- **Proposition** : Trois écrans au premier lancement, passables d’un geste : les cartes conseillées selon le pays, « Enregistrer la zone autour de moi » pour le hors ligne, et les autorisations expliquées (position, notifications, batterie).
- **Effort estimé** : petit à moyen

**Choix de l'utilisateur sur les aperçus, 2026-12-08** (page de choix, mot pour mot, dans l'ordre de la page, où la
question 12 suit la 5 ; transmis à la session le jour même) :

```text
1. la carte en rouge : B, carte en négatif
2. allumer et éteindre le rouge : A, le même interrupteur, choix dans Réglages
3. sortir du rouge tout seul : D, jamais d’automatisme
4. les barres du téléphone : A, masquées pendant le rouge
5. la luminosité pendant le rouge : A, celle du téléphone, curseur pour baisser
12. les textes pendant le rouge : B, couleurs telles quelles
6. la forme de l’accueil : pas de choix — Prépare plutôt un petit tuto guider des grandes fonctionnalité, toujours avec l'option skip tout. Descriptif simple, juste de simple surbrillance/ flèche ou surlignement de où est quoi. L'impression de carte, le partage de position, les cartes selon l'altitude. Tout ce qui est unique à notre app
7. l’ordre des écrans : pas de choix
8. la zone autour de toi : pas de choix — A passer
9. les cartes conseillées selon le pays : C, la France d’office
10. l’accueil qui s’efface : C, illustrations téléchargées puis effacées — Fait un tuto plus élaborer au lancement de l'app puisque l'application est générallement lancé juste après avoir été télécharger (soit pendant qu'on est dans une zone couvert de réseau). Et garde la réponse A pour un petit guide permanent comme rappel pour ceux qui aurait oublié
11. qui voit l’accueil : A, première installation, avec « Revoir l’accueil »
```

**Choix de l'utilisateur sur les aperçus, 2026-12-09** (page de choix, mot pour mot ; transmis à la session le jour même) :

13. les fonctions du tuto : a, les six, environ une minute
14. comment montrer où est quoi : a, surbrillance, le reste assombri
15. le petit guide permanent : a, la page « Où est quoi »
16. la ligne du guide dans « Plus » : a, « Guide des fonctions »
17. les cartes des illustrations : a, cartes libres partout
18. les réglages du mode nuit : a, les deux images conviennent

**Choix de l'utilisateur sur les aperçus, 2026-12-12** (3e page de choix, mot pour mot ; transmis à la session le jour même) :
« 19. l’exemple de l’étape 3 : a, les pentes dès 1550 m » ; « V. étapes refaites après le 9 décembre : a, oui, c’est bon ».

### 3.9 `p41-mise-a-jour` : P41.18 (A1), P41.19 (A2) et P41.20 (A14)

À étudier :
- A1 : la mise à jour intégrée (ADR-104, `docs/specs/release.md` § 1) ; la Library a le moteur `maj-auto-github`
  (https://github.com/JRRocks/Library/blob/main/moteurs/maj-auto-github/README.md) : comparer. Autorisation
  d'installer demandée avant le téléchargement ; reprise d'un téléchargement coupé ; notification « ToolMap est à
  jour · Ouvrir » ; « Nouveautés » écrites pour l'utilisateur (aujourd'hui les titres et objectifs du journal, pris
  dans l'empreinte de version : ADR-059) ; installation sans nouvelle confirmation sur Android 12 et plus, à vérifier.
- A2 : 83 Mo aujourd'hui, dont environ 61 Mo de bibliothèques natives (arm64-v8a, armeabi-v7a, x86_64) ; un APK par
  famille de processeurs et le code compacté (R8) comme le build `benchmark`. Contraintes : la mise à jour intégrée
  choisit le bon APK ; le lien fixe de « Partager l'app » (`releases/latest/download/ToolMap.apk`, ADR-137) reste
  valable ; la version passerelle 0.4.231 (ADR-122) ; l'émulateur de la CI (x86_64) contrôle toujours ce qui est
  publié ; l'archive du Drive (`scripts/drive-mirror.ps1`). Tailles mesurées dans le rapport.
- A14 (sans effet visible) : `docs/specs/ui-index.md` remis d'accord avec le code et le plan ; les 56 vérifications sur
  téléphone de P1 à P16 reprises dans `docs/RECETTE.md`. Cette session seule modifie ces deux fichiers ; les
  changements de `CLAUDE.md` qui lui sembleraient utiles vont dans son rapport (le Master les fait).
- Aperçus : la mise à jour (avant, après), les « Nouveautés ».

#### Proposition A1 — Mise à jour intégrée sans accrocs

- **Aujourd'hui** : Android demande l’autorisation d’installer après le téléchargement : il faut retoucher « Mettre à jour » et les 83 Mo repartent de zéro. Un téléchargement coupé recommence du début. Après l’installation, ToolMap ne se rouvre pas. « Nouveautés » montre des notes de développeur (« [P39.19] », « Session 126 (suite) »).
- **Proposition** : Demander l’autorisation avant de télécharger ; reprendre un téléchargement coupé là où il s’est arrêté ; après l’installation, une notification « ToolMap est à jour · Ouvrir » ; des « Nouveautés » écrites pour l’utilisateur. Sur Android 12 et plus, les mises à jour suivantes pourraient même s’installer sans nouvelle confirmation (à vérifier).
- **Limites** : L’offre d’analyse de Play Protect reste : Android la fait pour toute application installée hors du Play Store.
- **Effort estimé** : petit

#### Proposition A2 — Un APK deux fois plus léger

- **Aujourd'hui** : 83 Mo, dont environ 61 Mo de bibliothèques compilées pour trois types de processeur ; celle des émulateurs (environ 24 Mo) ne sert à aucun téléphone, et le code n’est pas compacté dans l’APK de release.
- **Proposition** : Un APK pour presque tous les téléphones récents, un autre pour les anciens et les émulateurs ; la mise à jour intégrée prend le bon, et le lien de « Partager l’app » reste valable. Code compacté comme dans le build de mesure. Estimation à vérifier : 35 à 45 Mo.
- **Exemple** : Une mise à jour en 4G faible au refuge ; un ami qui installe ToolMap depuis le QR code.
- **Note** : Prolonge l’idée PF7 (APK de debug arm64).
- **Effort estimé** : moyen

#### Proposition A14 — Entretien de la documentation (invisible)

- **Aujourd'hui** : L’index de l’interface date de la session 49 et contredit le plan sur plusieurs lignes ; 56 vérifications sur téléphone de P1 à P16 ne sont pas dans la liste d’essais.
- **Proposition** : Remettre l’index à jour, et reprendre les 56 vérifications dans « RECETTE » et la page d’essais : une seule liste pour toi.
- **Effort estimé** : petit

**Choix de l'utilisateur sur les aperçus, 2026-12-08** (page de choix, mot pour mot ; transmis à la session le jour même) :

1. au retour des réglages : A, démarre seul
2. après une coupure : A, reprise seule
3. installer sans confirmation : A, sans confirmation sauf activité en cours
4. après l’installation : A, notification et bandeau
5. où lire les Nouveautés : A, une page — Réduit les texts, trop IA slop, utilise plus d'émoji et dit des choses simple, exemple ''Un nouveau mode opération, aller le tester en groupe"
6. ce qui change, avant d’installer : A, oui
7. la taille de l’APK : A, un APK de 34 Mo pour tous — Certain utilisateur ont de vieux téléphone, fait vérifier les versions avant toute installation

Lecture du Master pour la 7, transmise à la session et dite à l'utilisateur : avant d'installer une mise à jour,
l'application vérifie qu'elle convient au téléphone.


**Choix de l'utilisateur sur les aperçus, 2026-12-09** (page de choix, mot pour mot ; transmis à la session le jour même) :

8. les nouveaux textes avec émojis : b, à reprendre — Le format est bon, les icons seront à me faire validé avant release
9. un téléphone trop ancien : a, un bandeau, une fois — Et envoie un ticket sur github avec le modèle et sa version qui échoue afin que nous ayons un suivi des échecs
10. « Partager l’app », téléphone ancien : a, en plus, « Envoyer ma version »

Les notes des 8 et 9 passent dans la spec ; la 8 demande que les icônes soient validées par l'utilisateur avant la
release, et le ticket de la 9 suit `docs/specs/problems.md` (rien de privé).

**Choix de l'utilisateur sur les aperçus, 2026-12-12** (3e page de choix, mot pour mot ; transmis à la session le jour même) :
« 11. nom déjà pris par une application : a, « Pas pour ce téléphone » » ; « 11 bis. les autres refus du même genre : a, « Pas pour ce téléphone » ».

### 3.10 Choix pendant le codage (6e page, 13/12/2026)

Réponses de l'utilisateur, mot pour mot :

- « Pente 22. crayon de la pastille d’orientation : a, sans crayon »
- « Waypoints 21. trois états de « Direction de la photo » : a, oui, tels quels »
- « Waypoints 22. photo d’un waypoint nouveau : a, à « Enregistrer » »
- « Tuto 20. accueil, bulle et liste des pays : a, oui pour les trois »
- « Mise à jour 12. trois états de « Mises à jour » : a, tels quels »
- « Sans réseau 24. « Ouvrir par défaut » : b, carte sur la fiche »
- « Sans réseau 25. trois états ajoutés : a, oui, les trois »
- Couches, 13/12/2026 : « 1 oui, 2a » (aperçus 09-itineraire-A et -A-evite validés ; alerte d'entrée A, teal) ; question 3 (brique d'horizon) : « a, reprendre l'outil »
- Veilleur, 13/12/2026 : « Non, sur téléphone » (essai sur deux téléphones, pas de groupe d'essai entre émulateurs)
- 14/12/2026 : « Recommandations » : tuto 5 a (barre du bas voilée sous l'accueil sombre), 7 b (boutons pleins en rouge : fond presque noir, texte vif, contour) ; sans réseau B (« ouvert dans Messages aujourd'hui ») et fenêtre « Autorisation SMS refusée » (oui)

### 3.11 Choix pendant le codage (7e page, 14/12/2026)

Réponses de l'utilisateur, mot pour mot :

- « Pente 23. bulletins des autres pays : c, plus tard »
- « Pente 24. contour de « + Ajouter une condition » : a, sans contour »
- « Pente 25. bandeau, deux autres formes du bulletin : b, partout / au nord, au sud »
- « Pente 26. massif sans aucun bulletin reçu : a, pas de bulletin valable »
- « Pente 27. bandeau sans clé et hors saison : a, les deux bandeaux »
- « Pente 28. pastille « limite du jour » : a, sans crayon »
- « Pente 29. sources dans « Aide et à propos » : a, les deux lignes »
- « Pente 30. ordre des pays de « Zone du calque » : a, cochés, proches, puis alphabétique »
- « Pente 31. ligne « Zone » du panneau : a, ainsi »
- « Couches 22. zone réglementée seule (cas 1) : a, garder »
- « Couches 23. zone d’espèce et zone réglementée (cas 2) : a, garder »
- « Couches 24. « Éviter » n’a rien changé (cas 3) : a, garder »
- « Couches 25. zone évitée, détour pas encore mesuré (cas 4) : a, garder »
- « Couches 26. le mois qui compte : a, le mois en cours »
- « Couches 27. les pratiques qui comptent : a, Terrestre »
- « Waypoints 23. autorisation « position des photos » : a, ne pas demander »
- « Demi-tour 18. nom du lieu de départ : a, waypoint proche »
- « Demi-tour 19. phrase sur la vie privée : a, oui »
- « Demi-tour 20. trois écarts de « Confier ma sortie » : a, garder les trois »
- « Mise à jour 13. petite icône des notifications : a, montagne pour « prête » »
- « Mise à jour 14. « prête » dans la barre d’état : a, dans la barre d’état »

Toutes sont la recommandation, sauf Pente 23 (c) et Pente 25 (b). Transmises mot pour mot le 14/12 aux sessions de la pente, des couches, des photos des waypoints, de la sortie et de la mise à jour.

### 3.12 Règle de l'interface pendant l'essai (14/12/2026)

Sur une capture de son téléphone (version d'essai 0.4.1201 : le panneau « Légende » s'ouvre en bas de l'écran et la barre des quatre menus remonte au-dessus de lui), l'utilisateur, mot pour mot : « Plusieur onglet passe sous la barre des 4 menu. À proscrire totalement, c'est visuellement dérangeant. Remet tout onglet au dessus des menus. Sauf cas particulier à me re-montrer ».

- Règle ajoutée aux règles communes de l'interface (`docs/plan-design-2026-10.md` § 3). Elle prime sur les aperçus validés plus anciens qui plaçaient un panneau sous la barre (couches, aperçu 04 « Réseau affiché »).
- Confiée le 14/12 à la session « P41 · Version d'essai pour le téléphone » : relevé des panneaux concernés, changement de la mise en page commune, aperçus des seuls cas particuliers (à montrer à l'utilisateur avant tout code).

### 3.13 Choix pendant le codage (8e page, 14/12/2026)

Demandes de l'utilisateur sur son téléphone (version d'essai, thème sombre), mot pour mot : « Je peux bouger depuis ce menu, c'est bien mais je perd mon point d'intérêt. Laisse un marqueurs au sol pour que je garde mon point d'intérêt en tête » ; « Change les couleurs du message d'alerte qui est totalement illisibles pour moi » ; « Permet moi de diminuer cette onglet sans fermer le menu, afin que je puisse apprécier plus d'espace d'écran ». Dessinées par la session du relief (aperçus 33 à 42), puis posées dans la 8e page.

Réponses de l'utilisateur, mot pour mot :

- « Soleil 12. repère au sol du point étudié : a, épingle »
- « Soleil 13. point touché et onglets Vue, Ligne de vue : b, oui, partout »
- « Soleil 14. couleurs de l’alerte en thème sombre : a, fond foncé teinté »
- « Soleil 15. réduire le panneau sans le fermer : a, la bande et un chevron »
- « Soleil 16. le même geste pour les autres panneaux : a, tous les panneaux »
- « Version d’essai 1. en-tête « Données ouvertes » : a, deux lignes »
- « Version d’essai 2. ordre de Réglages ▸ Alertes : a, demi-tour d’abord »
- « Version d’essai 3. risque d’avalanche dans la légende, sans bulletin valable : a, nom du calque »
- « Version d’essai 4. IGN Pentes « selon le bulletin » dans la légende : a, comme le risque »
- « Demi-tour 21. bandeau du retour sur deux lignes : c, coupure avant « · » »
- « Demi-tour 22. nom entre guillemets : a, guillemets »
- « Demi-tour 23. texte pour le 112 : a, nom et coordonnées »
- « Demi-tour 24. petite courbe de la feuille : a, garder »
- « Demi-tour 25. frise quand on part de nuit : b, fond clair sous le titre »
- « Couches 28. fiche d’une antenne : trois écarts : a, garder les trois »
- « Baromètre 9. ligne grisée sans baromètre : c, interrupteur seul grisé »
- « Défaut 1. distance figée sur la fiche d’un waypoint : a, corriger maintenant »
- « Enregistrement 1. compteur de l’enregistrement après une coupure du GPS : a, pas après une coupure »

Toutes sont la recommandation, sauf Soleil 13 (b) et Baromètre 9 (c). Soleil 16 : le geste de Soleil 15 vaut pour tous les panneaux qui laissent voir la carte ; la session de la version d'essai montre d'abord la liste des panneaux et un aperçu. Transmises mot pour mot le 14/12 aux sessions du relief, de la version d'essai, de la sortie, des couches et du baromètre. Défaut 1 et Enregistrement 1 touchent du code déjà publié (0.4.292) : ils entreront dans la prochaine version publique, avec le feu vert de l'utilisateur.

### 3.14 Choix pendant le codage (9e page, 15/12/2026)

Réponses de l'utilisateur, mot pour mot :

- « Version d’essai 5. lignes de la page « Nouveautés » : a, ces quatre lignes »
- « Version d’essai 6. feuilles qui couvrent tout l’écran : a, laisser ainsi »
- « Version d’essai 7. « La carte suit » en grand texte : a, deux rangées si besoin »
- « Version d’essai 8. en-tête de « Traces et waypoints » en grand texte : b, texte plus petit »
- « Version d’essai 9. quels panneaux se réduisent : a, les douze »
- « Version d’essai 10. panneau ouvert sur un petit écran ou en grand texte : a, à côté des pastilles »
- « Version d’essai 11. position après une mise à jour : a, comme aujourd’hui »
- « Couches 29. barre des mois d’une zone de quiétude : b, vert foncé »
- « Couches 30. bord du bouton de l’opérateur : b, à peine plus foncé »
- « Couches 31. pendant « Calculer ici » : a, barre d’avancement »
- « Couches 32. données introuvables : a, une ligne et « Réessayer » »
- « Couches 33. titres coupés au texte agrandi : a, entiers »
- « Enregistrement 2. texte du réglage « Réinitialiser les statistiques du segment » : a, titre gardé »
- « Demi-tour 26. feuille « Heure de demi-tour » pendant le retour : b, « Retour au départ » »
- « Pente 32. « centre » sous les barres quand la place manque : b, sous le repère brun »
- « Pente 33. « Saison du calque » sur un écran étroit : a, ainsi »
- « Pente 34. couleur de la pastille de valeur en thème clair : b, texte et crayon foncés »
- « Pente 35. masquer le bandeau du risque : b, dans la pastille « Légende » — et mettre legend en haut à droite pour libérer de l'espace au centre de l'écran »
- « Pente 36. titre du bandeau à votre taille de texte : a, sur deux lignes »
- « Soleil 17. faire défiler le temps : a, un bouton ▶ dans la rangée du jour »
- « Soleil 18. l’ombre pendant la lecture : a, au pas de 5 minutes »
- « Soleil 19. lettres des directions : a, lettres de l’application »
- « Soleil 20. la date sur un écran étroit : c, bouton à icône — icone même pour les grands écran »
- « Soleil 21. titre de la fiche « Soleil ici » : b, une ligne »
- « Soleil 22. heure dorée cachée par le relief : a, gris foncé »
- « Waypoints 24. boutons de « Nouveau waypoint » en grand texte : b, l’un sous l’autre »
- « Waypoints 25. « Aller vers ce point » avec une autre application : pas de choix — d, remplace 'modifier' par ouvrir avec, met modifier dans le menu à 3 petit point »
- « Waypoints 26. ce que reçoit l’autre application : a, le guidage »
- « Waypoints 27. retenir une application : c, le même réglage »
- « Waypoints 28. les autres « Aller vers » : a, boutons pleins »
- « Sans réseau 26. turquoise des pastilles et du lien en thème clair : b, plus foncé »

Toutes suivent la recommandation, sauf Version d'essai 8 (b), Pente 35 (b, avec une demande), Soleil 20 (c, avec une demande), Soleil 21 (b), Waypoints 24 (b), Waypoints 25 (variante d de l'utilisateur) et Waypoints 27 (c). Suites :

- Pente 35 : la pente code la partie b (masquer le bandeau depuis la pastille « Légende »). La pastille « Légende » en haut à droite part d'abord en aperçu chez la session de la version d'essai, avec le reste du haut de la carte ; questions à partir de « Version d'essai 12 » ; rien de codé avant le « oui ».
- Pente 34 : la pastille de valeur change dans toute l'application ; la pente la code, la version d'essai la reprend.
- Soleil 20 : le bouton à icône remplace « Maintenant » sur tous les écrans, grands compris.
- Waypoints 25 : variante d de l'utilisateur. Dans la fiche du waypoint, « Ouvrir avec » prend la place de « Modifier », qui passe dans le menu ⋮ ; « Aller vers ce point » garde le guidage de ToolMap. Aperçu d'abord, avec 26 a, 27 c et 28 a (fiche « Position reçue » comprise) ; questions à partir de « Waypoints 29 ».

### 3.15 Changement de méthode (16/12/2026)

Demande de l'utilisateur, 2026-12-16 : « Changement du plan de travail, arrête de me posé systématiquement des questions pour une version de l'app, code jusqu'à la fin en passant par tout les procédés classique jusqu'aux tests par émulateur. Délivre moi une version debuggable avec la liste de ce qui a été fait/changer. Je testerai sur mon téléphone et t'indiquerai les changements à faire »

- La 10e page reste sans réponse : chaque question prend la recommandation (choix « a ») : Version d'essai V1, 12, 13, 14 et 15 ; Waypoints V3, 29 à 33 ; Soleil 23. Les trois turquoises du thème clair (rapport de la version d'essai, § 5, point 22) : recommandation de la session.
- Toutes les sessions codent leurs tâches jusqu'au bout, avec leur recommandation pour chaque question ouverte, sans aperçu à valider ; chaque rapport finit par une section « Pour l'utilisateur : ce qui a changé », où « (choix par défaut) » marque ce que l'utilisateur n'a pas choisi lui-même. Message envoyé aux neuf sessions le 2026-12-16.
- La version d'essai réunit chaque branche prête (« Code prêt pour l'essai », CI verte) et construit la version complète. Le Master la passe sur l'émulateur, puis la livre dans le dossier Drive « APK debug » avec la liste de ce qui a changé ; l'utilisateur l'essaie sur son téléphone et dit les changements à faire.
- Rien de public : branches privées, aucune release ; le fichier des antennes n'est pas publié sans l'accord de l'utilisateur.

## 4. Après la conception

- Demande de l'utilisateur, 2026-12-14 : « Me coder des versions testable sur mon propre téléphone, même si des questions/changement sont à venir ». Une session cloud d'intégration (« P41 · Version d'essai pour le téléphone ») réunit dans sa propre branche le dernier commit vert des neuf branches P41, versions 0.4.1200 et suivantes, marqueur `.conception-privee` gardé ; son APK de debug (clé de publication, `fr.toolmap`) s'installe par-dessus la version publique, données gardées. Le Master le passe sur l'émulateur, le copie dans le dossier Drive « APK debug » et le refait à la demande (« Refais la version d'essai »).
- Le Master lit `questions.md`, `rapport.md` et les aperçus de chaque branche, les montre à l'utilisateur et transmet
  ses réponses mot pour mot à la session, par message.
- Demande de l'utilisateur, 2026-12-08 : « Lorsque les sessions cloud ont fini une tâche, passe les tests sur emulateur
  dans la foulé et remonte tout problème à la session concerné » Dès qu'une session a fini (conception prête, puis
  chaque tâche codée), le Master la passe sur l'émulateur du poste (`tools/emulator/branch-check.sh`) et lui envoie
  chaque problème par message ; elle corrige sur sa branche et le Master refait l'essai. Pour une conception : CI de
  la branche, et aperçus de l'état actuel comparés aux écrans de l'application.
- Le code commence après le « oui » sur l'aperçu, sur la branche de la session, `.conception-privee` gardé. Une seule
  session à la fois monte le numéro de version : le Master donne l'ordre. Rien n'est publié sans le feu vert de
  l'utilisateur pour cette version (`main` seulement).
- Révision (demande de l'utilisateur, 2026-12-16) : plus de « oui » sur un aperçu avant de coder une version de l'application (§ 3.15).
