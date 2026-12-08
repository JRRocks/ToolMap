# P41.9 à P41.11 — Sans réseau : questions

Conception du 2026-12-08 (session cloud `p41-sans-reseau`). Trois sujets :
- **A4** (P41.10) : une position reçue (SMS, message, lien de carte) s'ouvre dans ToolMap ;
- **N12** (P41.9) : envoyer sa position par SMS, à la main (version simple) ou tout seul quand le serveur du groupe ne
  répond plus (secours par SMS) ;
- **I1** (P41.11) : une petite radio LoRa Meshtastic, reliée au téléphone en Bluetooth, porte les positions du groupe
  sans aucun réseau.

Aperçus : `index.html` (à ouvrir dans un navigateur) et `img/` (une image par écran, téléphone de 360 × 760 dp).
« Aujourd'hui » : rendu du code actuel par un test Robolectric (sans le fond de carte, que MapLibre ne dessine pas dans un
test), ou reconstitution d'après le code quand l'écran n'a pas de test de rendu (« Réglages du partage »,
`img/n12-6a.png`). « Proposé » : dessin en HTML aux couleurs de ToolMap. Les positions, noms et numéros des aperçus sont
inventés. Détails : `docs/specs/sans-reseau.md`.

Pour chaque question, la réponse **A** est ma recommandation. Une réponse libre est possible.

## A4 — une position reçue s'ouvre dans ToolMap

### 1. L'écran d'une position reçue

Images : `img/a4-3a.png`, `img/a4-3b.png`, `img/a4-3c.png` ; aujourd'hui : `img/actuel-fiche-waypoint.png`,
`img/actuel-nouveau-waypoint.png`.

La carte s'ouvre centrée sur la position, avec un repère provisoire : rien n'est enregistré sans le demander.
- **A (recommandé)** : une fiche en bas de la carte, comme celle d'un waypoint (`a4-3a`) : « Position reçue », altitude,
  coordonnées, extrait du message, distance et cap depuis ma position ; « Aller vers ce point », « Enregistrer comme
  waypoint », « Copier les coordonnées ». La carte reste visible au-dessus. Glisser la fiche vers le bas retire le repère.
- **B** : une fenêtre au milieu de la carte, avec les mêmes boutons (`a4-3b`) ; la carte est voilée derrière.
- **C** : directement la fenêtre « Nouveau waypoint », remplie (`a4-3c`) : un toucher de moins pour enregistrer, mais
  pas de « Aller vers ce point », et la carte est cachée.

### 2. Par où une position reçue entre dans ToolMap

Images : `img/a4-2a.png`, `img/a4-2b.png`, `img/a4-2c.png`, `img/a4-2d.png` ; aujourd'hui :
`img/actuel-recherche-phrase.png` (une phrase collée dans « Recherche » ne donne rien).

Les applications de messages ne rendent cliquables ni les liens `geo:` ni les liens `toolmap://` : d'où plusieurs portes.
- **A (recommandé)** : les quatre : « Partager » un message vers ToolMap (« Voir la position », `a4-2a`) ; « Ouvrir avec »
  un lien `geo:` venu d'une autre application ou d'un site (`a4-2b`) ; le menu d'un texte sélectionné (« Voir dans
  ToolMap », `a4-2c`) ; « Recherche », qui trouve la position dans une phrase collée (`a4-2d`).
- **B** : les mêmes, sans le menu du texte sélectionné (« Voir dans ToolMap » n'apparaît jamais quand on sélectionne du
  texte dans une autre application).
- **C** : « Recherche » seulement : on copie le message et on le colle.

### 3. Plusieurs positions dans un même texte

Images : `img/a4-4a.png` (plusieurs positions), `img/a4-4b.png` (aucune, ou un lien raccourci).
- **A (recommandé)** : une liste numérotée comme les repères de la carte ; toucher une ligne ouvre la fiche du point ;
  « Tout enregistrer » crée un waypoint par position, nommé par le mot qui la précède (« parking », « refuge »).
- **B** : la même liste, sans « Tout enregistrer ».
- **C** : la première position seulement.

## N12 — ma position par SMS

### 4. Le lien dans le SMS de la version simple

Images : `img/n12-2.png` (le SMS préparé), `img/n12-3.png` (ce que reçoit le destinataire selon la forme du lien),
`img/n12-4.png` (la page du lien).

Le message : « Ma position à 14h32 : 45.09210, 6.07030 (alt. 1432 m, précision 8 m). », puis le lien. Longueurs mesurées
par `tools/sans-reseau/longueurs.py` (un SMS : 160 caractères).
- **A (recommandé)** : une page ToolMap, le lien portant aussi l'altitude, la précision et l'heure :
  `https://jrrocks.github.io/ToolMap/p#45.09210,6.07030,1432,8,1796736720`. 140 caractères, 1 SMS. Cliquable dans
  toutes les messageries ; la page propose « Ouvrir dans une application de cartes », « Ouvrir dans ToolMap », « Copier
  les coordonnées ». La position ne part à aucun serveur (elle est après le « # », qu'un navigateur n'envoie jamais).
- **B** : la même page, coordonnées seules (`…/p#45.09210,6.07030`) : 122 caractères ; un lien transféré seul perd l'heure
  et la précision.
- **C** : un lien `geo:45.09210,6.07030` : 90 caractères, mais **pas cliquable** dans Google Messages ni Samsung
  Messages.
- **D** : un lien OpenStreetMap : cliquable, mais 151 à 165 caractères (parfois 2 SMS), et la position part au serveur
  d'OpenStreetMap à l'ouverture.
- **E** : le texte seul, sans lien (90 caractères).

Dans la spec (§ 3.2), ces cinq formes s'appellent A′, A, B, C et D. Dans l'aperçu `n12-3`, la bulle « A · page
ToolMap » montre la réponse A ; les bulles « B · geo: », « C · OpenStreetMap » et « D · texte seul » montrent les
réponses C, D et E.

### 5. La page du lien et l'ouverture directe dans ToolMap

Image : `img/n12-4.png`.

Les réponses A et B de la question 4 demandent une petite page publiée par GitHub Pages
(`https://jrrocks.github.io/ToolMap/p`, et `/g` pour le secours par SMS). GitHub Pages n'est pas activé sur le dépôt : il
faudra l'activer (Réglages du dépôt ▸ Pages ▸ source « GitHub Actions »). Seule la page serait publiée, pas le dossier
`docs/`.
- **A (recommandé)** : la page, avec son bouton « Ouvrir dans ToolMap » ; ToolMap propose en plus, une fois, d'ouvrir ces
  liens directement (Réglages d'Android ▸ Applications ▸ ToolMap ▸ « Ouvrir par défaut » ▸ « Ajouter un lien ») : rien
  d'autre à publier.
- **B** : A, plus un lien vérifié par Android (« App Links ») qui ouvre ToolMap sans rien régler : il faut un second
  dépôt public, `JRRocks/jrrocks.github.io`, avec un fichier portant l'empreinte (publique) du certificat de
  publication.
- **C** : un nom de domaine à soi (quelques euros par an), pour la page et le lien vérifié.
- **D** : pas de page : la question 4 se réduit à C ou E.

### 6. Où trouver « Ma position par SMS »

Images : `img/n12-1.png` (aujourd'hui : `img/actuel-positionnement.png`), `img/n12-7.png`.
- **A (recommandé)** : une ligne « Ma position par SMS · Quand les données ne passent plus » dans le panneau
  « Positionnement », sous « Partage de position » ; et, dans un groupe, un bouton dans le bandeau « Serveur
  injoignable » du partage.
- **B** : A, plus une entrée « Par SMS » dans le menu du point central (qui partage déjà les coordonnées en texte).
- **C** : le menu du point central seulement.

### 7. Le secours automatique par SMS dans un groupe

Images : `img/n12-6b.png` (les réglages ; aujourd'hui : `img/n12-6a.png`), `img/n12-7.png` (le partage quand le serveur
ne répond plus), `img/n12-8a.png` et `img/n12-8b.png` (l'autorisation).

Quand le serveur du groupe ne répond plus, ToolMap envoie lui-même la position par SMS, chiffrée avec la clé du groupe
(qui lit le SMS sans être du groupe ne voit rien), à des membres du groupe ; à la réception, la position du membre se met
à jour comme d'habitude. Il faut l'autorisation « SMS » d'Android : ToolMap s'installe depuis GitHub, et **depuis
Android 15, Android la refuse** tant qu'on n'a pas « autorisé les paramètres restreints » de l'application (trois
gestes, guidés par ToolMap, `n12-8b`).
- **A (recommandé)** : oui, après la version simple. Éteint par défaut. Le secours part 5 min après la coupure du serveur
  (réglable : 2, 5, 10 ou 30 min), puis une position toutes les 15 min si l'on a bougé de plus de 50 m (10, 15, 30 ou
  60 min ; au moins une par heure), 100 SMS par jour au plus : jusqu'à 4 SMS par heure et par destinataire, 64 pour 8 h
  vers 2 personnes. Le bandeau du partage le dit, avec « Arrêter les SMS ».
- **B** : seulement à la demande : le bandeau « Serveur injoignable » propose « Envoyer par SMS », jamais d'envoi tout
  seul.
- **C** : non, la version simple suffit.

### 8. À qui le secours par SMS envoie

Image : `img/n12-6b.png`.
- **A (recommandé)** : aux membres du groupe qui ont donné leur numéro. Le numéro est facultatif (dans « Ce que les autres
  voient ») et circule chiffré dans le groupe, comme le nom et la photo, jamais en clair sur le serveur. Chacun coche à
  qui il envoie.
- **B** : à des contacts choisis du téléphone (famille, gardien de refuge) : ils reçoivent la position en clair (le
  message de la version simple).
- **C** : les deux.

### 9. La réception des SMS du groupe

Images : `img/n12-3.png`, `img/n12-5.png`, `img/n12-6b.png`.
- **A (recommandé)** : les deux : toucher le lien du SMS ouvre toujours la position dans ToolMap (aucune autorisation) ;
  un réglage « Lire les SMS de position du groupe » les lit tout seul, sans toucher (autorisation « SMS », même blocage
  qu'à la question 7).
- **B** : toucher le lien seulement : ToolMap ne lit jamais les SMS.
- **C** : la lecture automatique seulement.

### 10. L'alerte au groupe par SMS

Image : `img/n12-6b.png` (« Alerte aussi par SMS »).
- **A (recommandé)** : l'alerte part aussi par SMS, tout de suite, même si le serveur répond, aux membres qui ont donné
  leur numéro ; puis avec chaque position tant qu'elle dure ; sa fin aussi. 1 SMS par envoi (2 avec un texte).
- **B** : par SMS seulement quand le serveur ne répond pas.
- **C** : jamais par SMS.

## I1 — radios LoRa Meshtastic

Depuis juin 2026, l'application Meshtastic n'ouvre plus ses radios aux autres applications : ToolMap devrait leur parler
lui-même en Bluetooth. Une radio n'accepte qu'un téléphone à la fois : quand ToolMap y est relié, l'application Meshtastic
ne l'est pas. Détails : spec § 4.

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

Image : `img/i1-4.png` (« Envoyer par la radio »).
- **A (recommandé)** : toujours, quand la radio est reliée : le groupe se voit aussi par la radio quand le serveur
  marche ; une position toutes les 2 min au plus, si l'on a bougé (réglage par défaut des radios ; ses propres positions
  occupent ≈ 1 % du temps de la radio, la limite légale est 10 %).
- **B** : seulement quand le serveur ne répond pas, comme le secours par SMS.
- **C** : à la demande, par un bouton « Envoyer par la radio ».

### 14. Le canal de la radio

Image : `img/i1-4.png` (« Canal »).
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
