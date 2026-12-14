# P41.6, P41.7, P41.8 — Sortie : heure de demi-tour, retour par le même chemin, veilleur

Aperçus : `index.html` (à ouvrir dans un navigateur) et `img/`. Spécification : `docs/specs/sortie.md`. Rapport,
tâches et décisions proposées : `rapport.md`.

Dans la pastille d'« Aller vers », la durée coupée en fin de ligne vient du code d'aujourd'hui ; P41.6.5 la garde d'un
bloc (image 3b, validée le 2026-12-12, à côté de l'image 3 ; images où elle se coupe : spécification, § 2.6).

## Vos réponses (3e et 4e pages de choix, 2026-12-12)

Transmises par la session principale, mot pour mot. Sur la 3e page, sous le titre « Demi-tour, même chemin, veilleur
(N4, A8, N8) » :

- « 16. le menu Position et la pastille : a, menu par-dessus la pastille »
- « 3 b. durée d’un bloc dans la pastille : a, oui, c’est bon »
- « V. images refaites après le 9 décembre : a, oui, c’est bon »

Sur la 4e page :

- « Demi-tour 17. altitudes du demi-tour, hors réseau : a, cochée avec l’heure de demi-tour »

et, sur la même ligne, pour la session relief (« Soleil et vue ») : « Soleil 10. les deux lignes « Altitudes » : a, deux
lignes, chacune sa case » ; « Soleil 11. les altitudes, « Cartes » repliée : a, le résumé nomme les altitudes ».

Toutes les questions ont leur réponse. Ce qui en découle (spécification, `index.html` et rapport alignés ; rapport,
§ 19) :

- **16 A** : pendant « Aller vers », le menu Position passe par-dessus le bas de la pastille, comme aujourd'hui tout
  menu long (image 21a) : la ligne « arrivée 14:12 · recalcul dans 1 min 40 » est cachée tant qu'il est ouvert, et la
  pastille revient entière dès qu'il se ferme. Rien ne change dans le code d'aujourd'hui. Non retenu : 21c (B) ; la
  règle des panneaux arrêtés sous une pastille ou un bandeau n'entre pas dans le code.
- **3 b A** : la durée de la pastille d'« Aller vers » reste d'un bloc (« 2 h 07 », « 45 min »), avec une espace
  insécable de chaque côté du « h » (tâche P41.6.5, image 3b). La règle vaut pour toutes les durées de la pastille : les
  autres images où la durée se coupe (spécification, § 2.6) ne sont pas refaites, le code les corrige toutes.
- **V A** : les 13 images faites ou refaites après vos choix du 2026-12-09 et que vous n'aviez pas encore vues (rapport,
  § 17) sont bonnes : 1d, 5a, 21a, 21b et 21c, de jour et de nuit, puis 9a, 19 et 20. 21c, la réponse B de la question
  16, n'est pas retenue : restent 11 images, validées.
- **17 A** : la ligne « Altitudes (soleil, vue) » d'« Enregistrer une zone » est cochée aussi quand « Heure de
  demi-tour » est allumée (image 7d), et pas seulement quand l'outil « Soleil et vue » a servi ; elle reste décochable.
  Non retenu : 7e (B).
- **Soleil 10 a et 11 a** (session relief) : cette ligne est une ligne à part, sous « Altitudes (pour IGN Pentes) »,
  avec sa propre case, et elle compte ce qu'elle ajoute aux tuiles des lignes au-dessus d'elle (les deux lignes lisent
  les mêmes tuiles d'altitude), à 124 Kio la tuile (spécification du relief, § 9) : pour la zone de l'image 7d, **62
  tuiles et 7,9 Mo** (90 tuiles et 11,4 Mo quand « Altitudes (pour IGN Pentes) » est décochée) ; en tout, **607 tuiles
  et 22,6 Mo**. « Cartes » repliée, son résumé nomme les altitudes et leur poids : « IGN Pentes (montagne), OpenTopoMap
  · 2 sur 2 · altitudes 12,4 Mo ». Les images 7d et 7e restent comme elles sont, à la demande de la session principale :
  elles comptent la ligne à part (90 tuiles et 11,4 Mo ; 635 tuiles et 22,3 Mo en tout) et leur résumé ne nomme que les
  cartes. La ligne telle qu'elle sera codée est celle des images 28 et 30 de la session relief (sa tâche P41.4.6).

Rien n'est codé avant l'ordre de la session principale.

## Vos réponses (page de choix du 2026-12-09)

Transmises par la session principale, mot pour mot :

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

Lecture de la session principale : « la 7 (b) et la 14 (b) changent ta recommandation ; ta 15 suit la réponse 7 a de
la session relief (« les altitudes hors ligne : a, ligne Altitudes dans Enregistrer une zone »), déjà transmise. »

Ce qui en découle (spécification et `index.html` alignés ; rapport, § 15) :

- **7 B** : « Confier ma sortie » est une ligne du menu Position (image 17), qui ouvre la feuille par-dessus la carte
  (images 19 et 20, refaites sur la carte). Une fois la sortie confiée, la ligne devient « Ma sortie » (image 21a,
  nouvelle) et ouvre une feuille « Ma sortie » (image 21b, nouvelle) qui reprend les mots et les boutons du bloc de
  l'image 21. L'écran du partage du randonneur ne change pas (image 15) ; le bloc du veilleur, lui, y reste (image 22).
- **14 B** : « Heure de demi-tour » arrive coupée dans Réglages ▸ Alertes (image 9a, nouvelle) ; coupée, rien du
  demi-tour ne se montre : la feuille de départ est alors celle de l'image 1d (nouvelle). L'allure apprise (4 A) sert,
  elle, dans tous les cas.
- **1 A** : l'état « Bientôt » de la bande, ambre une demi-heure avant, a son image (5a, nouvelle).
- Les quatre images nouvelles (5a, 9a, 21a, 21b) et les deux refaites (19, 20) sont à valider avec le feu vert ; les
  variantes non retenues sont marquées « Non retenu » dans `index.html`. Rien n'est codé avant le feu vert.
- Après le contre-essai de la session principale (2026-12-09, rapport § 16) : deux images de plus à valider, 1d (la
  feuille de départ telle que ToolMap la montre d'office) et 21c (la réponse B de la question 16), et **deux questions
  nouvelles, 16 et 17**, en bas de ce fichier, qui attendent vos réponses.
- Après le second contre-essai (2026-12-09, rapport § 17) : la question 17 a ses images, « Enregistrer une zone »
  aujourd'hui (7c), avec la ligne « Altitudes (soleil, vue) » cochée (7d, A) ou non (7e, B) ; la question 16 montre
  aussi l'état d'aujourd'hui (image 10).
- Après le troisième contre-essai (2026-12-09, rapport § 18) : une image de plus à valider, 3b (l'image 3 avec la durée
  d'un bloc, tâche P41.6.5) ; la question 17 dit maintenant qu'à l'ouverture du panneau la ligne « Altitudes (soleil,
  vue) » est hors de vue, et que le total de 7d compte 28 tuiles deux fois.
- Depuis, vos réponses du 2026-12-12 (section précédente) valident ces images et 3b (V A, 3 b A), et tranchent les
  questions 16 (A) et 17 (A).

## Les aperçus et les questions, tels que posés

- **Toutes les images sont des rendus du code de l'application**, à la taille du téléphone de l'essai (411 × 914 dp ;
  images de 822 × 1828 px), en français. « Aujourd'hui » : l'écran tel que le code le dessine aujourd'hui. « Proposé » :
  le même écran, où ce qui est nouveau est dessiné avec les pièces de l'application (mêmes composants, mêmes couleurs)
  et entouré d'un pointillé vert marqué « NOUVEAU ». Les images 1d, 3, 3b, 4, 5, 5a, 6, 7, 7c, 7d, 7e, 21, 21a, 21b,
  21c, 22 et 23 existent aussi en thème sombre (`-nuit`) ; 5b et 22b, non. Depuis vos réponses, `index.html` marque
  chaque image « Retenu » ou « Non retenu ».
- **L'exemple est inventé**, sur une carte inventée posée sur Chamonix. Mardi 8 décembre 2026 : départ du parking des
  Granges (1041 m) à 09:07 vers la Pointe de la Combe (1932 m) ; dernier soleil derrière les crêtes au parking 16:06,
  coucher du soleil 16:48, fin du crépuscule civil 17:22 ; il est 12:05 quand on regarde « Aller vers ». Samedi 12
  décembre pour P41.8 : « Pixel 7 » part, « Galaxy A54 » veille.
- **L'heure à ne pas dépasser est décidée** : le 2026-12-08, vous avez choisi le **dernier soleil derrière les crêtes
  au point d'arrivée** (question 6 de la session `p41-relief`, réponse c) : rentrer au soleil, pas seulement de jour.
  Les images suivent ce choix (16:06 dans l'exemple, demi-tour avant 13:00). Ici, la question 2 ne porte que sur la
  marge, et la question 15, nouvelle, sur ce que fait l'alerte quand les altitudes autour du point d'arrivée manquent
  (image 7b).
- Dans chaque question, **la lettre recommandée est la première (A)**. Une réponse peut tenir en une ligne :
  « 1 A, 2 A, 3 A… », avec un mot quand vous voulez autre chose.
- Changé depuis la première version, après le contrôle sur émulateur : la question 2 (la marge seulement), la
  question 6 (la recommandation devient « sauter les culs-de-sac »), les mots de la sortie confiée (« Terminer la
  sortie », « Sortie terminée »). Puis, après votre choix du dernier soleil : les heures des images de P41.6 et P41.7
  (demi-tour avant 13:00 au lieu de 13:40), la ligne « Rentrer avant » (images 7 et 9), la question 15 et l'image 7b.

## P41.6 — L'heure limite de demi-tour (images 1 à 9c)

### Question 1 — Comment voir l'heure de demi-tour en marchant ?

À regarder : images 3, 4, 5 et 5b (aujourd'hui : 1 et 2) ; l'image 6 vaut pour les trois.

- **A (recommandé)** : une bande en bas de la pastille d'« Aller vers » ou du suivi de trace, « Demi-tour avant
  13:00 · dernier soleil 16:06 » (image 3). Grise tant qu'il reste plus de 30 min, ambre dans les 30 dernières minutes, rouge à
  l'heure. Elle se lit d'un coup d'œil, dans la pastille qu'on regarde déjà, sans rien de plus sur la carte.
- **B** : une puce à part, « Demi-tour 13:00 · dernier soleil 16:06 », sous la pastille, là où « Hors du chemin » s'affiche
  aujourd'hui (image 4), avec les mêmes couleurs. La pastille reste telle qu'aujourd'hui, mais c'est une ligne de plus
  sur la carte ; si l'on quitte le chemin, « Hors du chemin » vient sous la puce.
- **C** : rien en permanence. Seulement les alertes : 30 min avant, un bandeau sous la pastille (image 5) et une
  notification (image 5b, téléphone verrouillé) ; à l'heure (image 6) ; et une fois si même un demi-tour immédiat
  ramènerait après le dernier soleil.

Dans les trois : à 13:00, la bande ou la puce passe au rouge et un bandeau s'ouvre sous la pastille, « Il est 13:00 :
faites demi-tour », avec « Continuer » et « Revenir par le même chemin » (image 6) ; une notification qui vibre et
sonne selon Réglages ▸ Alertes ; la durée de la pastille passe à votre allure (question 4). La feuille de départ le
dit avant même de partir (image 1c, question 4).

**Votre choix (2026-12-09) : A**, « bande dans la pastille ». Retenu : images 3, 5a (nouvelle : la bande ambre, une
demi-heure avant), 5b et 6. Non retenus : 4 (B), 5 (C).

### Question 2 — Quelle marge avant le dernier soleil, par défaut ?

À regarder : image 7 (ligne « Marge »).

- **A (recommandé)** : aucune. Avec le dernier soleil (16:06), demi-tour avant 13:00 dans l'exemple. Le dernier soleil
  laisse déjà 42 min de jour avant le coucher, et 1 h 16 avant la nuit.
- **B** : 15 min : on vise 15:51, demi-tour avant 12:50.
- **C** : 30 min : on vise 15:36, demi-tour avant 12:40.

Pour une sortie, la feuille (image 7, ligne « Rentrer avant ») permet de changer l'heure à ne pas dépasser et la
marge : dernier soleil (16:06, votre choix, d'office), coucher du soleil (16:48 : demi-tour avant 13:20), fin du
crépuscule (17:22 : avant 13:40), heure choisie (dernier bus, fermeture du refuge). Si une sortie est confiée à un
veilleur (P41.8), son heure de retour compte aussi : ToolMap vise la plus tôt des deux.

**Votre choix (2026-12-09) : A**, « aucune marge ». Image 7.

### Question 3 — Avec « Aller vers », compter le retour ?

À regarder : image 7 (ligne « Compter le retour ») et image 1c.

- **A (recommandé)** : aller et retour par le même chemin. L'heure de demi-tour garantit d'être revenu au départ
  avant le dernier soleil ; la feuille de départ dit « Aller et retour : au parking vers 17:00, après le dernier
  soleil (16:06). Demi-tour avant 13:00 pour rentrer au soleil. » (image 1c, en ambre).
- **B** : aller seulement. Seule compte l'arrivée à la cible avant son dernier soleil (refuge, voiture laissée de
  l'autre côté), sans heure de demi-tour.

Pour une trace suivie : une boucle compte la fin de la boucle, sans choix ; une trace dont la fin est loin du début
compte l'aller seulement, sauf si l'on choisit « Aller et retour ». Le choix fait dans la feuille est retenu pour les
sorties suivantes.

**Votre choix (2026-12-09) : A**, « aller et retour ». Images 7 et 1c.

### Question 4 — Votre allure, apprise sur vos traces : où, et jusqu'où ?

À regarder : image 1c (« 4 h 25 · arrivée 13:32 » au lieu de « 4 h 16 · arrivée 13:23 », image 1b), image 3
(« 2 h 07 » au lieu de « 1 h 47 », image 1), image 7 (« Votre allure ») et image 9c (Réglages ▸ Repères ▸ « Allure de
marche » ; aujourd'hui 9b).

- **A (recommandé)** : apprise par activité sur vos 10 dernières traces (vitesse à plat, en montée, en descente, et
  vos pauses habituelles), plus le rythme du jour (« 15 % plus lent que d'habitude », après 30 min et 1 km de
  marche). Utilisée **partout** où ToolMap donne un temps de marche : feuille de départ et pastille d'« Aller vers »,
  résumé d'un itinéraire, fiche d'une trace. Deux écrans ne donnent plus deux durées pour le même chemin.
- **B** : apprise, mais seulement pour l'heure de demi-tour ; les autres écrans gardent la règle DIN 33466.
- **C** : comme A, sans le rythme du jour : l'allure ne change pas pendant la sortie.
- **D** : la règle DIN 33466 partout, sans apprentissage (4 km/h à plat, 300 m/h en montée, 500 m/h en descente,
  sans pauses) ; la ligne « Allure de marche » de l'image 9c n'existe pas.

Sans assez de traces, la règle DIN reste, et c'est dit (« Allure : règle DIN, pas encore assez de traces de
randonnée »). Dans l'exemple, pour rentrer au soleil, la règle DIN dit de faire demi-tour à 13:20, à 2,2 km d'ici ;
l'allure de ce marcheur, ce jour-là, dit 13:00, à 1,3 km : en suivant la règle fixe, il serait au parking vers 16:40,
à l'ombre depuis 34 min. L'allure (les temps) se règle à côté du profil (le chemin), pas dans Réglages ▸ Alertes : ce
ne sont pas les mêmes choses.

**Votre choix (2026-12-09) : A**, « apprise partout, rythme du jour ». Images 1c, 3, 7 et 9c. Avec la réponse 14 B,
l'allure sert aussi quand l'heure de demi-tour est coupée : la feuille de départ est alors celle de l'image 1d, aux
chiffres de votre allure.

## P41.7 — Revenir par le même chemin (images 10 à 14b)

### Question 5 — Où lancer « Revenir par le même chemin » ?

À regarder : images 11 et 13 (aujourd'hui : 10 et 12).

- **A (recommandé)** : une ligne sous « Enregistreur de trace » dans le menu Position, « Vers le départ · 5,20 km ·
  2 h 23 » (image 11), seulement pendant un enregistrement ; le panneau grandit d'une ligne vers le haut.
- **B** : un bouton dans le panneau de la puce d'enregistrement, sous « Pause » et « Arrêter » (image 13).
- **C** : les deux.

Dans les trois : aussi depuis l'alerte de demi-tour (images 5b et 6). Le guidage est le suivi de trace d'aujourd'hui,
à l'envers, sur la trace enregistrée jusqu'au demi-tour (image 14) ; l'enregistrement continue. La trace elle-même
n'est pas retournée (pas d'« Inverser le sens », qui efface les heures).

**Votre choix (2026-12-09) : A**, « ligne du menu Position ». Image 11 (et 21a, avec la ligne « Ma sortie »). Non
retenu : 13 (B), ni la C.

### Question 6 — L'aller a fait un crochet : au retour, on le refait ?

À regarder : image 14a (A) et image 14b (B). C'est un exemple à part, pas la suite des images 3 à 14 : le même
marcheur, le même jour, mais son aller est passé par le Lac Vert, un aller-retour de 0,64 km sur le même sentier
(12 min). Le choix vaut aussi pour l'heure de demi-tour, qui se calcule sur le chemin du retour.

- **A (recommandé)** : le retour saute les culs-de-sac, et seulement eux : un bout de trace fait aller puis retour,
  à moins de 15 m de lui-même et en sens contraires. Demi-tour avant 13:05 ; à 14:00, 4,52 km restants, au parking
  vers 16:05, avant le dernier soleil (image 14a). Les lacets et les boucles ne sont jamais coupés.
- **B** : on suit exactement le chemin de l'aller, crochet compris : 0,64 km et 12 min de plus au retour, donc
  demi-tour 10 min plus tôt (avant 12:55) ; à 13:51, 4,85 km restants, au parking vers 15:59 (image 14b). Et si l'on
  saute le crochet quand même, le suivi annonce « Hors de la trace » à tort.
- **C (déconseillé)** : on coupe aussi les boucles là où la trace se recroise à moins de 15 m. Dans des lacets serrés,
  deux virages passent à moins de 15 m l'un de l'autre : couper renverrait droit dans la pente.

**Votre choix (2026-12-09) : A**, « sauter les culs-de-sac ». Image 14a. Non retenu : 14b (B).

## P41.8 — L'heure de retour confiée à un veilleur (images 15 à 25)

### Question 7 — Où confier sa sortie ?

À regarder : images 16, 17 et 18 (aujourd'hui : 15 et 10).

- **A (recommandé)** : un bloc « Confier ma sortie » sur l'écran du partage, sous « Envoyer une alerte au groupe »
  (image 16). La page défile comme aujourd'hui : ce qui suit descend, seul « Inviter » flotte. Le bloc devient « Ma
  sortie » une fois la sortie confiée (image 21).
- **B** : une ligne « Confier ma sortie » dans le menu Position, sous « Partage de position » (image 17).
- **C** : une ligne « Veilleur : aucun » dans la fenêtre « Enregistrer une trace » (image 18), au moment du départ.

Vous pouvez en prendre deux (par exemple A et C) : elles ouvrent la même feuille (images 19 et 20).

**Votre choix (2026-12-09) : B**, « ligne du menu Position » (ma recommandation était A). Image 17 ; la feuille s'ouvre
par-dessus la carte (images 19 et 20, refaites) ; pendant la sortie, la ligne devient « Ma sortie » (image 21a,
nouvelle) et ouvre la feuille « Ma sortie » (image 21b, nouvelle), avec les mots et les boutons du bloc de l'image 21.
Non retenus : 16 (A), 18 (C), et le bloc de l'image 21 sur l'écran du partage.

### Question 8 — Combien de marge, par défaut, entre l'heure de retour et l'alarme du veilleur ?

À regarder : image 19 (ligne « Marge avant l'alarme »).

- **A (recommandé)** : 30 min (retour prévu 17:00, alarme à 17:30).
- **B** : 1 h.
- **C** : 15 min.
- **D** : 2 h.

La feuille propose toujours les quatre ; la question porte sur celle qui est choisie d'office.

**Votre choix (2026-12-09) : A**, « 30 minutes ». Image 19.

### Question 9 — Votre position pendant une sortie confiée ?

À regarder : image 20 (« Ma position pendant la sortie »).

- **A (recommandé)** : elle part toutes les 5 min, même si « Partager ma position » est coupé, pour que le veilleur
  ait une dernière position récente (interrupteur allumé d'office dans la feuille). Le coût en batterie est à mesurer
  sur un vrai téléphone (rapport, § 4).
- **B** : seulement si « Partager ma position » est allumé. Sinon, le veilleur n'a que le départ et l'itinéraire.

**Votre choix (2026-12-09) : A**, « toutes les 5 min ». Image 20.

### Question 10 — Comment le téléphone du veilleur sonne-t-il ?

À regarder : images 23 et 24 (et 22b, la notification reçue au départ).

- **A (recommandé)** : en plein écran, même verrouillé, comme un réveil (image 23), quand Android l'accorde ; sinon,
  une notification qui sonne en boucle jusqu'à ce qu'on la touche (image 24).
- **B** : toujours la notification qui sonne en boucle (image 24). Aucune autorisation spéciale à demander.
- **C** : une notification ordinaire, une seule sonnerie, comme l'alerte au groupe d'aujourd'hui.

En A et B, la sonnerie est celle d'une alarme : elle passe le mode silencieux et, sur la plupart des téléphones,
« Ne pas déranger ». Le choix « Silencieux » ou « Alerte » de « Envoyer au groupe » ne s'y applique pas. Depuis
Android 14, le plein écran est réservé aux réveils et aux téléphones : ToolMap le demande, et s'en passe s'il est
refusé (spécification § 4.7).

**Votre choix (2026-12-09) : A**, « plein écran, comme un réveil ». Image 23 ; l'image 24 reste le repli quand Android
refuse le plein écran.

### Question 11 — Et si le veilleur ne réagit pas à son alarme ?

À regarder : image 20 (« Si Galaxy A54 ne réagit pas ») et image 25.

- **A (recommandé)** : les autres membres du groupe voient la sortie, et leur téléphone sonne 15 min après celui du
  veilleur, sauf si quelqu'un a déjà répondu « Je m'en occupe » ou « Sortie terminée » (interrupteur allumé d'office
  dans la feuille).
- **B** : ils voient la sortie, mais seul le veilleur sonne.
- **C** : personne d'autre ne la voit dans ToolMap. Elle reste scellée avec la clé du groupe, comme tout le partage :
  la cacher vraiment aux autres membres demanderait une clé à deux, hors de P41.8.

**Votre choix (2026-12-09) : A**, « les autres sonnent 15 min après ». Images 20 et 25.

### Question 12 — « Terminer la sortie » : seulement à la main ?

À regarder : image 21.

- **A (recommandé)** : seulement à la main (bouton « Terminer la sortie » du bloc « Ma sortie », action de la
  notification de ToolMap). ToolMap le rappelle, même sans réseau : à l'heure de retour (« Il est 17:00 : la sortie
  est-elle terminée ? », avec « +1 h »), en revenant à moins de 200 m du départ après s'en être éloigné d'un
  kilomètre, et en arrêtant l'enregistrement près du départ.
- **B** : aussi toute seule, quand on arrête l'enregistrement à moins de 200 m du départ (après s'en être éloigné
  d'un kilomètre), avec une notification « Sortie terminée : Galaxy A54 est prévenu » et « Annuler » pendant 5 min.

Une sortie terminée à tort retire le filet de sécurité ; un oubli fait seulement sonner le veilleur, qui vous appelle.

**Votre choix (2026-12-09) : A**, « seulement à la main ». Avec la réponse 7 B, le bouton « Terminer la sortie » est
dans la feuille « Ma sortie » (image 21b), ouverte par la ligne du menu Position (image 21a).

### Question 13 — Quels mots ?

À regarder : images 16, 19, 21, 22, 22b, 23 et 24.

- **A (recommandé)** : « Confier ma sortie », « veilleur », et des tournures neutres, la personne partie pouvant être
  un homme ou une femme : « Terminer la sortie » chez le randonneur, « Sortie terminée » chez le veilleur, « Pixel 7
  n'est pas de retour » (comme sur les aperçus).
- **B** : les mêmes, avec « (e) » comme ailleurs dans ToolMap (« connecté(e) ») : « Je suis rentré(e) », « Pixel 7
  est rentré(e) », « Pixel 7 n'est pas rentré(e) ».
- **C** : « Prévenir si je ne rentre pas » au lieu de « Confier ma sortie », et « contact » au lieu de « veilleur » ;
  le reste comme A.

**Votre choix (2026-12-09) : A**, « tournures neutres ». Images 17, 19, 21a, 21b, 22, 22b, 23 et 24.

## Encore deux, pour P41.6

### Question 14 — L'heure de demi-tour, active d'office ?

À regarder : image 9 (aujourd'hui : 8).

- **A (recommandé)** : active d'office. Elle ne se montre que pendant « Aller vers » ou le suivi d'une trace, à pied ;
  on la coupe dans Réglages ▸ Alertes (« Heure de demi-tour »).
- **B** : coupée d'office ; on l'allume dans Réglages ▸ Alertes.

**Votre choix (2026-12-09) : B**, « coupée d’office » (ma recommandation était A). Image 9a (nouvelle : le réglage tel
que ToolMap arrive) ; l'image 9 montre les deux lignes une fois l'interrupteur allumé. Coupée, rien du demi-tour ne se
montre : ni ligne du retour dans la feuille de départ (image 1d, nouvelle), ni bande, ni alerte.

### Question 15 — Et sans les altitudes autour du point d'arrivée ?

À regarder : image 7b (avec les altitudes : image 7).

Le dernier soleil derrière les crêtes se calcule sur le relief autour du point d'arrivée, jusqu'à 60 km. Avec du
réseau au départ (souvent au parking), ToolMap lit ces altitudes au lancement d'« Aller vers » ; hors ligne, il lui
faut celles d'une zone enregistrée (question 7 de `p41-relief`, encore ouverte).

- **A (recommandé)** : l'alerte vise le coucher du soleil (16:48), qui se calcule partout, et le dit partout où l'heure
  se lit : « Demi-tour avant 13:20 · coucher 16:48 », et dans la feuille une note qui explique pourquoi et comment
  avoir les altitudes (image 7b). Le coucher vient plus tard que le dernier soleil : l'heure de demi-tour aussi (13:20
  au lieu de 13:00 dans l'exemple). Dès que les altitudes arrivent (réseau retrouvé), l'alerte repasse au dernier
  soleil.
- **B** : le coucher du soleil moins 30 min (16:18 : demi-tour avant 13:05), dit de la même façon. Plus prudent ; dans
  l'exemple, c'est proche du dernier soleil (13:00), mais les 30 min sont inventées : trop dans une vallée ouverte, pas
  assez au pied d'une haute paroi.
- **C** : pas d'alerte de demi-tour sans altitudes ; la feuille de départ dit seulement « Dernier soleil inconnu ici :
  pas d'heure de demi-tour ».

**Votre choix (2026-12-09) : A**, « le coucher, dit partout ». Image 7b. La question 7 de `p41-relief`, encore ouverte
quand cette question a été posée, est décidée : « les altitudes hors ligne : a, ligne Altitudes dans Enregistrer une
zone ». C'est donc par cette ligne que la note de l'image 7b renvoie (spécification, § 2.3 et § 5).

## Deux questions nouvelles (2026-12-09)

Posées après le contre-essai de la session principale ; votre choix du 2026-12-12 est écrit sous chacune. Rien n'est
codé.

### Question 16 — Pendant la sortie, le menu Position et la pastille d'« Aller vers »

À regarder : image 21a (A) et image 21c (B) ; aujourd'hui : image 10.

Avec la sortie confiée (7 B) et l'enregistrement en cours (5 A), le menu Position a deux lignes de plus, « Revenir
par le même chemin » et « Ma sortie » : pendant « Aller vers », il ne tient plus sous la pastille.

- **A (recommandé)** : le menu passe sur le bas de la pastille, comme aujourd'hui tout menu long (sa hauteur est
  limitée à l'écran moins la barre et 96 dp : il peut monter jusqu'à 72 dp du haut de l'écran). La ligne « arrivée
  14:12 · recalcul dans 1 min 40 » est cachée tant que le menu est ouvert ; toutes les lignes du menu se voient, « Ma
  sortie » comprise, et la pastille revient entière dès qu'il se ferme. Rien ne change dans le code d'aujourd'hui.
- **B** : le menu s'arrête 8 dp sous la pastille, qui reste entière, et ce qui ne tient pas défile. « Ma sortie », la
  dernière ligne, est alors coupée en bas du menu : il faut faire défiler pour l'atteindre, et seule la ligne coupée le
  signale (les panneaux de ToolMap n'ont pas de barre de défilement). La règle vaudrait pour tous les panneaux de la
  barre (Menu, Cartes, Traces et Croquis, Position), sous une pastille ou un bandeau du haut de la carte ; sans eux,
  rien ne change.

**Votre choix (2026-12-12) : A**, « menu par-dessus la pastille ». Image 21a ; rien ne change dans le code
d'aujourd'hui. Non retenu : 21c (B).

### Question 17 — Les altitudes de l'heure de demi-tour, hors réseau

À regarder : image 7c (aujourd'hui), image 7d (A) et image 7e (B) ; image 7b pour l'heure de demi-tour sans les
altitudes.

Les trois images montrent le vrai panneau « Enregistrer une zone » d'aujourd'hui, pour une zone de 10 × 10 km et deux
cartes libres, IGN Pentes (montrée au-dessus de 1500 m seulement) et OpenTopoMap. La ligne « Altitudes (pour IGN Pentes
(montagne)) » existe déjà (7c) : le panneau l'ajoute pour les cartes selon l'altitude. La ligne « Altitudes (soleil,
vue) » de 7d et 7e est faite sur son modèle : une case, le nom, la taille et les zooms. Son dessin définitif viendra de
la session relief (sa tâche P41.4.6, avant le code) ; seule la case change selon votre réponse. Pour cette zone, elle
compte 90 tuiles et 11,4 Mo, et le total passe de 10,9 Mo (7c et 7e) à 22,3 Mo (7d). Ce total compte 28 tuiles deux
fois : les deux lignes d'altitudes lisent la même source (Terrarium), et 28 des 36 tuiles de « Altitudes (pour IGN
Pentes (montagne)) » sont parmi les 90 (le banc de rendu donne à la ligne nouvelle une source à part) ; il y a 607
tuiles distinctes, pas 635.

« Cartes » dépliée, repliée à l'ouverture ; en 7d et 7e, liste défilée jusqu'en bas : à l'ouverture, la ligne nouvelle
est hors de vue. À l'ouverture du panneau, « Cartes » est repliée, et son sous-titre ne cite que les cartes (« IGN
Pentes (montagne), OpenTopoMap · 2 sur 2 ») ; dépliée, sa liste, limitée à 216 dp, part du haut : ses trois premières
lignes prennent environ 212 dp, et de la quatrième, « Altitudes (soleil, vue) », on ne voit que le trait qui la sépare.
Le banc de rendu l'a fait défiler jusqu'en bas : en 7d et 7e, IGN Pentes est passée au-dessus (le petit trait rouge sous
le résumé est le bas de son repère de zoom). Avec A, les 11,4 Mo de la ligne s'ajoutent donc au total sans qu'elle se
voie.

La ligne d'aujourd'hui annonce 720 Ko pour ses 36 tuiles : tant que moins de 20 tuiles d'une source sont enregistrées,
le panneau compte 20 Ko par tuile, alors qu'une tuile d'altitude de montagne pèse de 124 à 149 Kio (spécification du
relief, § 9), soit 4,6 à 5,5 Mo pour ces 36 tuiles. La ligne « Altitudes (soleil, vue) » est comptée à 124 Kio par
tuile ; le défaut de la ligne d'aujourd'hui est signalé à la session relief, il ne change pas la question.

Le dernier soleil derrière les crêtes se calcule sur les altitudes autour du point d'arrivée, jusqu'à 60 km : jusqu'à
environ 60 tuiles et 8 Mo (une quarantaine en général). Avec du réseau au départ, ToolMap les lit au lancement d'« Aller
vers ». Sans réseau (fréquent au parking, en montagne), il lui faut celles d'une zone enregistrée avec la ligne
« Altitudes (soleil, vue) » ; sinon l'alerte vise le coucher du soleil, et le dit (votre choix 15 A). Telle que la
session relief l'a retenue (sa réponse 7 a), la ligne est cochée quand l'outil « Soleil et vue » a déjà servi.

- **A (recommandé)** : la cocher aussi quand « Heure de demi-tour » est allumée. Ce que cela coûte en place : les
  altitudes autour de la zone, jusqu'à 60 km, soit jusqu'à environ 15 Mo pour une zone de 10 × 10 km (11,4 Mo pour celle
  de l'image 7d : le nombre de tuiles dépend de la place de la zone dans leur grille), 12 Mo pour 5 × 5 km, 24 Mo pour
  20 × 20 km, 51 Mo pour 40 × 40 km, en plus des tuiles des cartes ; la ligne reste décochable en dépliant « Cartes »
  puis en faisant défiler. L'alerte arrive coupée (14 B) : seuls ceux qui l'allument paient cette place, et c'est hors
  réseau qu'elle sert le plus.
- **B** : ne la cocher que si l'outil « Soleil et vue » a servi, la règle de la session relief telle quelle (image 7e :
  la ligne est là, « Non cochée »). Pas de place en plus ; sans réseau au départ et sans zone enregistrée avec ses
  altitudes, l'heure de demi-tour vise le coucher du soleil (image 7b) : 20 min plus tard dans l'exemple (13:20 au lieu
  de 13:00).

La réponse ira à la session relief, qui dessine cette ligne.

**Votre choix (2026-12-12) : A**, « cochée avec l’heure de demi-tour ». Image 7d. Non retenu : 7e (B). Avec les réponses
10 a et 11 a de la session relief (« deux lignes, chacune sa case » ; « le résumé nomme les altitudes »), la ligne
compte ce qu'elle ajoute : 62 tuiles et 7,9 Mo pour cette zone ; en tout 607 tuiles et 22,6 Mo, les 36 tuiles
d'« Altitudes (pour IGN Pentes (montagne)) » comptées elles aussi à 124 Kio. « Cartes » repliée, son résumé finit par
« altitudes 12,4 Mo ». C'est ce que montrent les images 28 et 30 de la session relief ; 7d et 7e gardent leurs chiffres
d'avant cet accord.
