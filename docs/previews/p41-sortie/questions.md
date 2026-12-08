# P41.6, P41.7, P41.8 — Sortie : heure de demi-tour, retour par le même chemin, veilleur

Aperçus : `index.html` (à ouvrir dans un navigateur) et `img/` (images 1 à 25). Spécification :
`docs/specs/sortie.md`. Rapport, tâches et décisions proposées : `rapport.md`.

- Les images « Aujourd'hui » sont des rendus du code d'aujourd'hui (tests Robolectric, en français) ou des
  reconstitutions ; c'est dit sous chaque image. Les images « Proposé » sont dessinées.
- L'exemple est inventé : le 8 décembre, coucher du soleil à 16:54 ; départ du parking des Granges à 09:40 ; il est
  12:05 quand on regarde « Aller vers » la Pointe de la Combe. « Pixel 7 » part, « Galaxy A54 » veille.
- Dans chaque question, **la lettre recommandée est la première (A)**. Une réponse peut tenir en une ligne :
  « 1 A, 2 A, 3 A… », avec un mot quand vous voulez autre chose.

## P41.6 — L'heure limite de demi-tour (images 1 à 9)

### Question 1 — Comment voir l'heure de demi-tour ?

À regarder : images 3, 4 et 5 (aujourd'hui : 1 et 2) ; l'image 6 vaut pour les trois.

- **A (recommandé)** : une bande en bas de la pastille d'« Aller vers » ou du suivi de trace, « Demi-tour avant
  13:30 · coucher 16:54 » (image 3). Grise tant qu'il reste plus de 30 min, ambre dans les 30 dernières minutes,
  rouge à l'heure. Elle se lit d'un coup d'œil, sans rien de plus sur la carte.
- **B** : une puce à part sous la pastille, « Demi-tour 13:30 · coucher 16:54 » (image 4), avec les mêmes couleurs.
  Plus visible quand la pastille est repliée, mais une ligne de plus sur la carte.
- **C** : rien en permanence. Seulement les alertes : 30 min avant (image 5), à l'heure (image 6), et une fois si même
  un demi-tour immédiat ramènerait après la nuit.

Dans les trois : à l'heure, le bandeau rouge avec « Revenir par le même chemin » et « Continuer » (image 6) ; une
notification qui vibre et sonne selon Réglages ▸ Alertes ; la durée de la pastille passe à votre allure (question 4).

### Question 2 — Quelle heure de nuit viser, par défaut ?

À regarder : image 7 (ligne « Nuit ») et image 9.

- **A (recommandé)** : le coucher du soleil (16:54 dans l'exemple), au point où l'on rentre. Il reste ensuite une
  demi-heure de crépuscule, comme une marge.
- **B** : la fin du crépuscule civil (17:27). On y voit encore sans lampe en terrain découvert, mais pas en forêt ni
  au fond d'une combe.
- **C** : le dernier soleil derrière les crêtes au point où l'on rentre, dès qu'il existe (P41.4, session
  `p41-relief`) ; le coucher du soleil en attendant, et là où les altitudes manquent. C'est « rentrer au soleil »
  (froid, neige qui regèle) plutôt que « rentrer de jour » : le ciel reste clair quand le soleil passe derrière une
  crête.

**C'est aussi la question 6 de la session `p41-relief`** : une seule réponse vaut pour les deux. Elle recommande la
fin du crépuscule civil (après, il faut une lampe) ; je recommande le coucher, pour garder une marge quand la fin du
retour passe en forêt (le bois des Fayes de l'exemple) et pour l'erreur de l'allure prévue.

Dans les trois, le détail (image 7) permet de changer pour une sortie : coucher, crépuscule, heure choisie (dernier
bus, fermeture du refuge), crêtes quand elles existent, avec une marge (aucune, 15, 30 ou 60 min). Si une sortie est
confiée à un veilleur (P41.8), son heure de retour compte aussi : ToolMap vise la plus tôt des deux.

### Question 3 — Avec « Aller vers », compter le retour ?

À regarder : image 7 (ligne « Compter le retour »).

- **A (recommandé)** : aller et retour par le même chemin. L'heure de demi-tour garantit d'être revenu au départ
  avant la nuit.
- **B** : aller seulement. Seule compte l'arrivée à la cible avant la nuit (refuge, voiture laissée de l'autre côté),
  sans heure de demi-tour.

Pour une trace suivie : une boucle compte la fin de la boucle, sans choix ; une trace dont la fin est loin du début
compte l'aller seulement, sauf si l'on choisit « Aller et retour ». Le choix fait dans le détail est retenu pour les
sorties suivantes.

### Question 4 — Votre allure, apprise sur vos traces : où, et jusqu'où ?

À regarder : image 3 (« 2 h 07 » au lieu de « 1 h 47 »), image 7 (« Votre allure ») et image 9.

- **A (recommandé)** : apprise par activité sur vos 10 dernières traces (vitesse à plat, en montée, en descente, et
  vos pauses habituelles), plus le rythme du jour (« 15 % plus lent que d'habitude », après 30 min et 1 km de
  marche). Utilisée **partout** où ToolMap donne un temps de marche : « Aller vers », résumé d'un itinéraire, fiche
  d'une trace. Deux écrans ne donnent plus deux durées pour le même chemin.
- **B** : apprise, mais seulement pour l'heure de demi-tour ; les autres écrans gardent la règle DIN 33466.
- **C** : comme A, sans le rythme du jour : l'allure ne change pas pendant la sortie.
- **D** : la règle DIN 33466 partout, sans apprentissage (4 km/h à plat, 300 m/h en montée, 500 m/h en descente,
  sans pauses).

Sans assez de traces, la règle DIN reste, et c'est dit (« Allure : règle DIN, pas encore assez de traces de
randonnée »). Dans l'exemple, la règle DIN dit « ça passe de justesse » (retour à 16:52 pour un coucher à 16:54) ;
l'allure de ce marcheur, ce jour-là, dit de faire demi-tour à 13:30.

## P41.7 — Revenir par le même chemin (images 10 à 14)

### Question 5 — Où lancer « Revenir par le même chemin » ?

À regarder : images 11 et 13 (aujourd'hui : 10 et 12).

- **A (recommandé)** : une ligne sous « Enregistreur de trace » dans le menu Position, « Vers le départ · 4,82 km ·
  ≈ 1 h 05 » (image 11), seulement pendant un enregistrement.
- **B** : un bouton dans la puce d'enregistrement ouverte, sous « Pause » et « Arrêter » (image 13).
- **C** : les deux.

Dans les trois : aussi depuis l'alerte de demi-tour (image 6). Le guidage est le suivi de trace d'aujourd'hui, à
l'envers, sur la trace enregistrée jusqu'au demi-tour (image 14) ; l'enregistrement continue.

### Question 6 — La trace de l'aller fait un détour : au retour, on le refait ?

À regarder : image 14. Exemple : un aller-retour vers un point de vue, ou une boucle tournée dans le brouillard.

- **A (recommandé)** : on suit exactement le chemin de l'aller, détours compris. Le suivi de trace sait déjà où l'on
  est sur une ligne qui repasse au même endroit.
- **B** : on coupe les boucles là où la trace se recroise à moins de 15 m. Plus court, toujours sur du terrain déjà
  parcouru, mais ce n'est plus tout à fait le chemin de l'aller.

## P41.8 — L'heure de retour confiée à un veilleur (images 15 à 25)

### Question 7 — Où confier sa sortie ?

À regarder : images 16, 17 et 18 (aujourd'hui : 15 et 10).

- **A (recommandé)** : une carte « Confier ma sortie » sur l'écran du partage, sous « Envoyer une alerte au groupe »
  (image 16). Elle devient « Ma sortie » une fois la sortie confiée (image 21).
- **B** : une ligne « Confier ma sortie » dans le menu Position, sous « Partage de position » (image 17).
- **C** : une ligne « Veilleur : aucun » dans la fenêtre « Enregistrer une trace » (image 18), au moment du départ.

Vous pouvez en prendre deux (par exemple A et C) : elles ouvrent la même feuille (images 19 et 20).

### Question 8 — Combien de marge, par défaut, entre l'heure de retour et l'alarme du veilleur ?

À regarder : image 19 (ligne « Marge avant l'alarme »).

- **A (recommandé)** : 30 min.
- **B** : 1 h.
- **C** : 15 min.
- **D** : 2 h.

La feuille propose toujours les quatre ; la question porte sur celle qui est choisie d'office.

### Question 9 — Votre position pendant une sortie confiée ?

À regarder : image 20 (« Ma position pendant la sortie »).

- **A (recommandé)** : elle part toutes les 5 min, même si « Partager ma position » est coupé, pour que le veilleur
  ait une dernière position récente (interrupteur allumé d'office dans la feuille). Le coût en batterie est à mesurer
  sur un vrai téléphone (rapport).
- **B** : seulement si « Partager ma position » est allumé. Sinon, le veilleur n'a que le départ et l'itinéraire.

### Question 10 — Comment le téléphone du veilleur sonne-t-il ?

À regarder : images 23 et 24.

- **A (recommandé)** : en plein écran, même verrouillé, comme un réveil (image 23), quand Android l'accorde ; sinon,
  une notification qui sonne en boucle jusqu'à ce qu'on la touche (image 24).
- **B** : toujours la notification qui sonne en boucle (image 24). Aucune autorisation spéciale à demander.
- **C** : une notification ordinaire, une seule sonnerie, comme l'alerte au groupe d'aujourd'hui.

En A et B, la sonnerie est celle d'une alarme : elle passe le mode silencieux et, sur la plupart des téléphones,
« Ne pas déranger ». Depuis Android 14, le plein écran est réservé aux réveils et aux téléphones : ToolMap le
demande, et s'en passe s'il est refusé (rapport, « Autorisations »).

### Question 11 — Et si le veilleur ne réagit pas à son alarme ?

À regarder : image 20 (« Si Galaxy A54 ne réagit pas ») et image 25.

- **A (recommandé)** : les autres membres du groupe voient la sortie, et leur téléphone sonne 15 min après celui du
  veilleur, sauf si quelqu'un a déjà répondu « Je m'en occupe » ou « De retour » (interrupteur allumé d'office dans
  la feuille).
- **B** : ils voient la sortie, mais seul le veilleur sonne.
- **C** : personne d'autre ne la voit dans ToolMap. Elle reste scellée avec la clé du groupe, comme tout le partage :
  la cacher vraiment aux autres membres demanderait une clé à deux, hors de P41.8.

### Question 12 — « Je suis de retour » : seulement à la main ?

À regarder : image 21.

- **A (recommandé)** : seulement à la main (carte « Ma sortie », notification de ToolMap). ToolMap le rappelle, même
  sans réseau : à l'heure de retour (« Êtes-vous de retour ? », avec « +1 h »), en revenant à moins de 200 m du départ
  après s'en être éloigné d'un kilomètre, et en arrêtant l'enregistrement près du départ.
- **B** : aussi tout seul, quand on arrête l'enregistrement à moins de 200 m du départ (après s'en être éloigné d'un
  kilomètre), avec une notification « Retour annoncé à Galaxy A54 » et « Annuler » pendant 5 min.

Un retour annoncé à tort retire le filet de sécurité ; un oubli fait seulement sonner le veilleur, qui vous appelle.

### Question 13 — Quels mots ?

À regarder : images 16, 19, 21, 22 et 23.

- **A (recommandé)** : « Confier ma sortie », « veilleur », et des tournures neutres, la personne partie pouvant être
  un homme ou une femme : « Je suis de retour », « Pixel 7 n'est pas de retour », « De retour » chez le veilleur
  (comme sur les aperçus).
- **B** : les mêmes, avec « (e) » comme ailleurs dans ToolMap (« connecté(e) ») : « Je suis rentré(e) », « Pixel 7
  n'est pas rentré(e) », « Rentré(e) ».
- **C** : « Prévenir si je ne rentre pas » au lieu de « Confier ma sortie », et « contact » au lieu de « veilleur » ;
  le reste comme A.

## Encore une, pour P41.6

### Question 14 — L'heure de demi-tour (P41.6), active d'office ?

À regarder : image 9.

- **A (recommandé)** : active d'office. Elle ne se montre que pendant « Aller vers » ou le suivi d'une trace, à pied ;
  on la coupe dans Réglages ▸ Alertes.
- **B** : coupée d'office ; on l'allume dans Réglages ▸ Alertes.
