# P41.9 à P41.11 — Sans réseau : questions

Conception du 2026-12-08 (session cloud `p41-sans-reseau`), corrigée le même jour après l'essai sur émulateur de la
session principale (`rapport.md`, § 10). Trois sujets :
- **A4** (P41.10) : une position reçue (SMS, message, lien de carte) s'ouvre dans ToolMap ;
- **N12** (P41.9) : envoyer sa position par SMS, à la main (version simple) ou tout seul quand le serveur du groupe ne
  répond plus (secours par SMS) ;
- **I1** (P41.11) : une petite radio LoRa Meshtastic, reliée au téléphone en Bluetooth, porte les positions du groupe
  sans aucun réseau.

Aperçus : `index.html` (à ouvrir dans un navigateur) et `img/` (une image par écran, 822 × 1828 px : l'écran de
411 × 914 dp de l'émulateur, à deux fois sa densité).
- « Actuel » : capture de l'application sur l'émulateur, en français (`docs/previews/p41-captures/`).
- « Proposé » : la capture retouchée (ce qui s'ajoute est posé aux mesures et aux couleurs de l'application, heure de la
  barre d'état repeinte), ou, pour un écran nouveau, un dessin en HTML sur le cadre d'une capture.
- Les écrans d'Android (feuille de partage, choix d'une application, association, code, clavier, notification) et ceux
  des autres applications (messages, navigateur) sont des **schémas** : l'image le dit ; leur aspect varie selon le
  téléphone.
- Thème sombre : écran 15 de `index.html` (`img/*-sombre.png`), en fin de fichier.
- Les noms, numéros (masqués) et positions des aperçus sont inventés ; les positions sont des lieux publics. Dans les
  aperçus N12, la position envoyée est à L'Alpe d'Huez (45.09210, 6.07030, 1824 m), à 112,0 km de celui qui la
  reçoit.

Détails : `docs/specs/sans-reseau.md`. Pour chaque question, la réponse **A** est ma recommandation. Une réponse libre
est possible. Les questions 16 et 17, ajoutées après l'essai sur émulateur, sont à la fin.

## A4 — une position reçue s'ouvre dans ToolMap

### 1. L'écran d'une position reçue

Images : `img/a4-3a.png`, `img/a4-3b.png`, `img/a4-3c.png` ; aujourd'hui : `img/actuel-fiche-waypoint.png` (modèle de
A), `img/actuel-nouveau-waypoint.png` (modèle de C).

La carte s'ouvre centrée sur la position, avec un repère provisoire : rien n'est enregistré sans le demander. Dans les
trois, enregistrer passe par « Nouveau waypoint » rempli : nom tiré du texte, altitude, texte en description (voir la
question 16 pour « Recherche »).
- **A (recommandé)** : une fiche en bas de la carte, comme celle d'un waypoint (`a4-3a`) : « Position reçue »,
  coordonnées et altitude, extrait du message, distance et cap depuis ma position (« 112,0 km », « cap 211° SW ») ;
  « Aller vers ce point », « Enregistrer comme waypoint », « Copier les coordonnées » ; ⋮ : Partager, Ouvrir avec. La
  carte reste visible au-dessus. Glisser la fiche vers le bas retire le repère.
- **B** : une fenêtre au milieu de la carte, avec les mêmes informations (`a4-3b`) ; « Fermer », « Enregistrer… »,
  « Y aller » ; la carte est voilée derrière et la fenêtre cache le point.
- **C** : directement la fenêtre « Nouveau waypoint », remplie (`a4-3c`) : un toucher de moins pour enregistrer, et
  « Y aller » y est déjà ; mais ni distance ni cap, et la carte est cachée.

### 2. Par où une position reçue entre dans ToolMap

Images : `img/a4-2a.png`, `img/a4-2b.png`, `img/a4-2c.png`, `img/a4-2d.png` ; aujourd'hui :
`img/actuel-recherche-coordonnees.png` et `img/actuel-recherche-phrase.png`.

Aujourd'hui, il faut copier le message, ouvrir ToolMap ▸ onglet Traces ▸ champ « Lieu, trace ou waypoint » (il ouvre
« Recherche »), puis coller : la position n'est trouvée que si le texte ne contient que les coordonnées. D'après les
sources (pas vérifié sur un téléphone), les applications de messages ne rendent cliquables ni les liens `geo:` ni les
liens `toolmap://` : d'où plusieurs portes.
- **A (recommandé)** : les quatre : « Partager » un message vers ToolMap (« Voir la position », `a4-2a`) ; « Ouvrir avec »
  un lien `geo:` venu d'une autre application ou d'un site (`a4-2b`) ; le menu d'un texte sélectionné (« Voir dans
  ToolMap », `a4-2c`) ; « Recherche », qui trouve la position dans une phrase collée (`a4-2d`).
- **B** : les mêmes, sans le menu du texte sélectionné (« Voir dans ToolMap » n'apparaît jamais quand on sélectionne du
  texte dans une autre application).
- **C** : « Recherche » seulement : on copie le message et on le colle.

### 3. Plusieurs positions dans un même texte

Images : `img/a4-4a.png` (plusieurs positions), `img/a4-4b.png` (aucune, ou un lien raccourci).
- **A (recommandé)** : une liste numérotée comme les repères de la carte ; toucher une ligne ouvre la fiche du point ;
  « Tout enregistrer » crée un waypoint par position, nommé par le mot qui la précède (dans l'image : « Parking »,
  « télésiège », « lac »).
- **B** : la même liste, sans « Tout enregistrer ».
- **C** : la première position seulement.

Sans position (`a4-4b`), la fenêtre le dit, propose de chercher les mots du message dans « Recherche » (rien ne part en
ligne avant « Valider ») et, pour un lien raccourci de Google Maps, de l'ouvrir dans le navigateur.

## N12 — ma position par SMS

### 4. Le lien dans le SMS de la version simple

Images : `img/n12-2.png` (le SMS préparé), `img/n12-3.png` (les cinq formes ci-dessous, lettres A à E, telles que les
reçoit le destinataire), `img/n12-4.png` (la page du lien).

Le message : « Ma position à 14h32 : 45.09210, 6.07030 (alt. 1824 m, précision 5 m). », puis le lien. L'heure s'écrit
« 14h32 » dans le SMS (un texte qu'on lit) et « 14:32 » dans ToolMap et sur la page, comme les autres heures de
l'application ; les unités du SMS : question 17. Longueurs mesurées par `tools/sans-reseau/longueurs.py` (un SMS :
160 caractères).
- **A (recommandé)** : une page ToolMap, le lien portant aussi l'altitude, la précision et l'heure :
  `https://jrrocks.github.io/ToolMap/p#45.09210,6.07030,1824,5,1796736720`. 140 caractères, 1 SMS. Un lien `https://`
  est cliquable dans les messageries (pratique constante, pas documentée ni vérifiée ici) ; la page propose « Ouvrir
  dans une application de cartes », « Ouvrir dans ToolMap », « Copier les coordonnées ». La position ne part à aucun
  serveur (elle est après le « # », qu'un navigateur n'envoie jamais).
- **B** : la même page, coordonnées seules (`…/p#45.09210,6.07030`) : 122 caractères ; un lien transféré seul perd
  l'heure, l'altitude et la précision.
- **C** : un lien `geo:45.09210,6.07030` : 90 caractères, mais **pas cliquable** dans Google Messages ni Samsung
  Messages, d'après les rapports trouvés (à vérifier sur un téléphone).
- **D** : un lien OpenStreetMap : cliquable, mais 151 à 165 caractères (parfois 2 SMS), et la position part au serveur
  d'OpenStreetMap à l'ouverture.
- **E** : le texte seul, sans lien (69 caractères).

### 5. La page du lien et l'ouverture directe dans ToolMap

Images : `img/n12-4.png` (la page), `img/n12-5.png` (la fiche de ToolMap, ouverte par « Ouvrir dans ToolMap »).

Les réponses A et B de la question 4 demandent une petite page publiée par GitHub Pages
(`https://jrrocks.github.io/ToolMap/p`, et `/g` pour le secours par SMS). GitHub Pages n'est pas activé sur le dépôt : il
faudra l'activer (Réglages du dépôt ▸ Pages ▸ source « GitHub Actions »). Seule la page serait publiée, pas le dossier
`docs/`. La page et la fiche montrent les mêmes informations ; la fiche met l'altitude devant les coordonnées, comme la
fiche d'un waypoint.
- **A (recommandé)** : la page, avec son bouton « Ouvrir dans ToolMap » ; ToolMap propose en plus, une fois, d'ouvrir ces
  liens directement (Réglages d'Android ▸ Applications ▸ ToolMap ▸ « Ouvrir par défaut » ▸ « Ajouter un lien ») : rien
  d'autre à publier.
- **B** : A, plus un lien vérifié par Android (« App Links ») qui ouvre ToolMap sans rien régler : il faut un second
  dépôt public, `JRRocks/jrrocks.github.io`, avec un fichier portant l'empreinte (publique) du certificat de
  publication.
- **C** : un nom de domaine à soi (quelques euros par an), pour la page et le lien vérifié.
- **D** : pas de page : la question 4 se réduit à C ou E.

### 6. Où trouver « Ma position par SMS »

Images : `img/n12-1.png`, `img/n12-1b.png`, `img/n12-7a.png` ; aujourd'hui : `img/actuel-positionnement.png`,
`img/actuel-pastille-coordonnees.png`, `img/actuel-menu-point-central.png`.

Deux menus partagent déjà des coordonnées, en texte seul, sans altitude ni lien : la boîte des coordonnées (en haut à
gauche de la carte ▸ « Copier les coordonnées », « Partager cette position », « Format suivant ») et le point central
(▸ « Partager »). « Partager cette position » envoie par exemple « 45.95600, 6.81020 », dans le format de position
choisi.
- **A (recommandé)** : une ligne « Ma position par SMS · Quand les données ne passent plus » dans le panneau
  « Positionnement », sous « Partage de position » (`n12-1`) ; elle ouvre l'écran du SMS (`n12-2`). Dans un groupe
  dont le serveur ne répond plus, la carte « Serveur injoignable » du partage propose aussi « Envoyer ma position par
  SMS » (`n12-7a`). Les deux menus d'aujourd'hui ne changent pas.
- **B** : A, plus « Partager cette position » et « Partager » du point central, qui envoient le message complet
  (coordonnées, altitude et lien de la page) au lieu des coordonnées seules ; on choisit l'application SMS dans le
  partage d'Android (`n12-1b`).
- **C** : les deux menus seulement, avec le message complet (`n12-1b`) : ni ligne nouvelle, ni écran du SMS (pas de
  destinataires récents, pas de compte des caractères).

### 7. Le secours automatique par SMS dans un groupe

Images : `img/n12-6b.png` (les réglages ; aujourd'hui : `img/actuel-reglages-partage.png`), `img/n12-7b.png` (A),
`img/n12-7c.png` (B), `img/n12-7a.png` (C), `img/n12-7d.png` (la pastille de la carte et la notification pendant le
secours), `img/n12-8a.png` et `img/n12-8b.png` (l'autorisation) ; aujourd'hui : `img/actuel-partage-groupe.png`,
`img/actuel-carte-partage.png`.

Aujourd'hui, quand le serveur ne répond plus, rien ne le dit en grand : « Serveur injoignable (réseau coupé ?) » en rouge
à côté de « Membres », « Partage actif · 0 connecté(s) » sur la pastille de la carte, « Position partagée · 0 membre
connecté » dans la notification. La carte orange « Serveur injoignable » est nouvelle, avec les autres cartes d'alerte
du partage, en premier ; ce qu'elle propose dépend de cette question.

Le secours automatique : ToolMap envoie lui-même la position par SMS, chiffrée avec la clé du groupe (qui lit le SMS
sans être du groupe ne voit rien), à des membres du groupe ; à la réception, la position du membre se met à jour. Il faut
l'autorisation « SMS » d'Android : ToolMap s'installe depuis GitHub, et, d'après la documentation d'Android, **depuis
Android 15, Android la refuse** tant qu'on n'a pas « autorisé les paramètres restreints » de l'application (trois
gestes, guidés par ToolMap, `n12-8b` ; à vérifier sur un téléphone).
- **A (recommandé)** : oui, après la version simple. Éteint par défaut. Le secours part 5 min après la coupure du
  serveur (réglable : 2, 5, 10 ou 30 min), puis une position toutes les 15 min si l'on a bougé de plus de 50 m (10, 15,
  30 ou 60 min ; au moins une par heure), 100 SMS par jour au plus : ≈ 4 SMS par heure et par destinataire, 64 pour
  8 h vers 2 personnes. La carte dit quand la position est partie, à qui, et la suivante, avec « Arrêter les SMS » et
  « Envoyer maintenant » (`n12-7b`) ; les membres reçus par SMS ont l'état « Par SMS » ; la pastille de la carte dit
  « secours SMS », la notification « secours par SMS » et l'heure du prochain envoi (`n12-7d`).
- **B** : seulement à la demande, jamais d'envoi tout seul : la carte propose « Au groupe » (l'application SMS s'ouvre
  avec les numéros des membres et la position chiffrée : un toucher sur « Envoyer », aucune autorisation) et « À un
  contact » (l'écran du SMS, en clair) (`n12-7c`).
- **C** : non, la version simple suffit : la carte propose seulement « Envoyer ma position par SMS » (`n12-7a`).

### 8. À qui le secours par SMS envoie

Images : `img/n12-6b.png` (« Envoyer à »), `img/n12-6c.png` (le numéro).
- **A (recommandé)** : aux membres du groupe qui ont donné leur numéro. Le numéro est facultatif (un champ sous « Votre
  nom », dans « Ce que les autres voient », `n12-6c`) et circule chiffré dans le groupe, comme le nom et la photo,
  jamais en clair sur le serveur. Chacun coche à qui il envoie ; un membre sans numéro reste dans le groupe, mais ne
  reçoit pas de SMS (« Galaxy A54 · sans numéro »).
- **B** : à des contacts choisis du téléphone (famille, gardien de refuge) : ils reçoivent la position en clair (le
  message de la version simple).
- **C** : les deux.

### 9. La réception des SMS du groupe

Images : `img/n12-6b.png` (« Lire les SMS de position du groupe »), `img/n12-7b.png` (les membres « Par SMS »).
- **A (recommandé)** : les deux : toucher le lien du SMS ouvre toujours la position dans ToolMap (aucune autorisation) ;
  un réglage « Lire les SMS de position du groupe » les lit tout seul, sans toucher (autorisation « SMS », même blocage
  qu'à la question 7).
- **B** : toucher le lien seulement : ToolMap ne lit jamais les SMS.
- **C** : la lecture automatique seulement.

### 10. L'alerte au groupe par SMS

Image : `img/n12-6b.png` (« Alerte au groupe aussi par SMS »).
- **A (recommandé)** : un réglage à part, qui ne dépend pas du secours par SMS (il marche même si le secours est
  éteint) : l'alerte part aussi par SMS, tout de suite, même si le serveur répond, aux membres qui ont donné leur
  numéro ; puis avec chaque position tant qu'elle dure ; sa fin aussi. 1 SMS par envoi (2 avec un texte). Même
  autorisation « SMS » que le secours.
- **B** : par SMS seulement quand le serveur ne répond pas, avec le secours par SMS (pas de réglage à part).
- **C** : jamais par SMS.

## I1 — radios LoRa Meshtastic

Depuis juillet 2026 (version 2.8.0), l'application Meshtastic n'ouvre plus ses radios aux autres applications : ToolMap
devrait leur parler lui-même en Bluetooth. Une radio n'accepte qu'un téléphone à la fois : quand ToolMap y est relié,
l'application Meshtastic ne l'est pas. La radio se règle dans « Réglages du partage », bloc « SMS et radio »
(`img/i1-1.png`). Détails : spec § 4.

### 11. La licence du code qui parle aux radios

Pas d'image (spec § 4.3).

Tout le code de Meshtastic, la description de son protocole et son kit pour Android compris, est sous licence
GPL-3.0 : une application qui le reprend doit être publiée sous GPL-3.0. ToolMap n'a pas de licence libre aujourd'hui et
n'embarque que du code sous licences permissives.
- **A (recommandé)** : ToolMap écrit lui-même, d'après la documentation, le petit morceau du protocole dont il a besoin,
  sans copier de code ni de fichier de Meshtastic : ToolMap garde sa licence. Un avis de juriste est conseillé.
- **B** : ToolMap passe sous GPL-3.0 et reprend le kit officiel (`meshtastic-sdk`, encore avant sa version 1.0).
- **C** : MeshCore au lieu de Meshtastic (licence MIT, reprise libre) : les radios sont à reprogrammer, et les radios des
  randonneurs ne relaient pas (il faut un relais fixe pour aller plus loin que la portée directe).
- **D** : attendre : pas de radio pour l'instant.

### 12. Le matériel pour essayer

Image : `img/i1-1.png` (ce qu'il faut).

Il faut deux radios 868 MHz (Europe) et deux téléphones Android.
- **A (recommandé)** : deux Seeed SenseCAP T1000-E (40 à 55 € chacune) : format carte de crédit, GPS, batterie, étanche,
  rien à monter ; sans écran (code d'association fixe 123456).
- **B** : deux Heltec (T114 ou LoRa32 V3, 16 à 30 € chacune) : moins chères, mais antenne, batterie et boîtier à
  ajouter.
- **C** : deux RAK WisBlock (35 à 45 € chacune, plus la batterie) : modulables (GPS et écran en option).
- **D** : rien pour l'instant.

### 13. Quand ToolMap envoie par la radio

Images : `img/i1-4.png` (la page de la radio : « Envoyer ma position par la radio »), `img/i1-5.png` (A et B),
`img/i1-5c.png` (C).

Une position toutes les 2 min au plus, si l'on a bougé de plus de 25 m, et au moins toutes les 10 min. Votre radio émet
alors ≈ 1 % de l'heure (limite légale : 10 %) ; mais le canal est partagé : plus souvent, un groupe de 5 radios
dépasserait 25 % du canal, et les radios retarderaient leurs envois (spec § 4.4).
- **A (recommandé)** : la radio envoie toute seule, et sa page laisse choisir quand : « Toujours » (par défaut : le
  groupe se voit aussi par la radio quand le serveur marche, et ceux qui n'ont que la radio voient les autres) ou « Sans
  serveur » (`i1-4`). Pendant le partage, une carte bleue dit ce que fait la radio ; les membres entendus ont l'état
  « Par la radio » (`i1-5`).
- **B** : toute seule, mais seulement quand le serveur ne répond pas, comme le secours par SMS : pas de choix
  « Toujours / Sans serveur » ; même écran de partage (`i1-5`), la carte bleue n'apparaissant que serveur injoignable.
- **C** : à la demande : rien ne part tout seul ; la carte bleue propose « Envoyer par la radio » (`i1-5c`).

### 14. Le canal de la radio

Image : `img/i1-4.png` (« Canal « ToolMap » du groupe »).
- **A (recommandé)** : ToolMap ajoute à la radio un canal « ToolMap » dont la clé vient de celle du groupe : les radios
  des membres le partagent sans rien régler ; les autres radios relaient sans pouvoir lire. Les positions restent en plus
  chiffrées par ToolMap.
- **B** : ToolMap ne touche pas aux réglages de la radio et passe par son canal principal : chaque membre règle le même
  canal dans l'application Meshtastic. Positions toujours chiffrées par ToolMap.
- **C** : le canal public par défaut : quelques radios de plus relaient (celles réglées pour ne relayer que les canaux
  qu'elles connaissent), mais toute radio voit passer les trames de ToolMap. Positions toujours chiffrées par ToolMap.

## Ensemble

### 15. Dans quel ordre

Pas d'image.
- **A (recommandé)** : d'abord la position reçue (P41.10), puis la version simple du SMS (P41.9.1 à P41.9.3), puis le
  secours automatique (P41.9.4 à P41.9.8) ; la radio (P41.11) après l'achat des radios et un premier essai entre deux
  téléphones (P41.11.2), qui décide de la suite.
- **B** : la position reçue et la version simple du SMS seulement ; le reste attend.
- **C** : tout, dans l'ordre du plan : P41.9, P41.10, P41.11.

## Ajoutées après l'essai sur émulateur

### 16. (A4) « Enregistrer comme waypoint » : le même geste partout

Images : `img/actuel-recherche-coordonnees.png` (aujourd'hui), `img/a4-2d.png` (proposé), `img/a4-3c.png` (la fenêtre
remplie) ; capture `p41-captures/waypoint-ici-message.jpg` (« Waypoint ici » aujourd'hui).

Aujourd'hui, l'application enregistre déjà un point de deux façons différentes :
- Traces ▸ « Waypoint ici » enregistre tout de suite le centre de la carte, avec un nom numéroté et l'altitude du
  relief, puis le dit dans un message avec « Modifier » : « « Waypoint 1 » enregistré · 1843 m » (`MapScreen`,
  `waypoint_quick_saved`). C'est déjà la façon B ci-dessous.
- dans « Recherche », le ⋮ d'une position ▸ « Enregistrer comme waypoint » enregistre tout de suite un waypoint « Sans
  nom », sans altitude, avec le message « Waypoint enregistré. », sans « Modifier ».

La fiche proposée pour une position reçue (question 1) ouvre au contraire « Nouveau waypoint » rempli.
- **A (recommandé)** : « Enregistrer comme waypoint… » ouvre « Nouveau waypoint » rempli, dans « Recherche » comme sur la
  fiche : nom tiré du texte (« parking ») ou du résultat, altitude du texte ou du relief (« 1824 m · relief »), texte en
  description. Un toucher de plus dans « Recherche », mais le nom et l'altitude se vérifient avant d'enregistrer.
  « Waypoint ici » ne change pas : c'est le geste rapide, pour marquer l'endroit où l'on est.
- **B** : partout comme « Waypoint ici » : enregistrement tout de suite, avec le nom et l'altitude, et le message
  « « parking » enregistré · 1824 m » avec « Modifier ».
- **C** : ne rien changer à « Recherche » ; seule la fiche d'une position reçue ouvre « Nouveau waypoint ».

### 17. (N12) Les unités dans le SMS

Images : `img/n12-2.png` (le message) ; aujourd'hui : Réglages ▸ Unités (« Format de position », « Unité de
distance » ; capture `docs/previews/p41-captures/reglages-unites.jpg`).

ToolMap écrit les positions dans le format choisi (degrés décimaux, degrés et minutes, degrés, minutes et secondes, UTM,
MGRS, Lambert 93) et les distances en métrique ou en impérial. Le lien porte toujours des degrés décimaux. Longueurs
mesurées par `tools/sans-reseau/longueurs.py`.
- **A (recommandé)** : le SMS est toujours en degrés décimaux et en mètres, quels que soient les réglages : tout
  téléphone et toute application de cartes les lisent, et le message tient en 1 SMS (140 caractères). La fiche de
  ToolMap du destinataire, elle, suit ses propres réglages.
- **B** : le texte suit « Format de position » et « Unité de distance » de l'expéditeur, le lien ne change pas. En
  degrés et minutes (« 45° 05.526' N, 6° 04.218' E »), le « ° » fait passer le SMS en Unicode : 3 SMS (150 caractères,
  70 par SMS) ; en UTM (« 32T 269465 E 4997358 N ») ou en pieds (« alt. 5984 ft »), 1 SMS.
- **C** : degrés décimaux, plus le format choisi s'il est autre (« (UTM 32T 269465 E 4997358 N) ») : 169 caractères,
  2 SMS.

## Thème sombre (pas une question)

Images : `img/actuel-positionnement-sombre.png` (aujourd'hui), `img/n12-5-sombre.png`, `img/n12-7b-sombre.png`,
`img/i1-5-sombre.png`. Les éléments nouveaux prennent les couleurs de nuit de l'application : fiche et tuiles pétrole
foncé, carte orange en brun foncé à texte ambre (comme la carte « Batterie » la nuit), carte bleue de la radio en
pétrole à texte bleu très clair. Le tableau des couleurs est sous l'écran 15 de `index.html`.
