# P41.9 à P41.11 — Sans réseau : questions

Conception du 2026-12-08 (session cloud `p41-sans-reseau`), corrigée le même jour après l'essai sur émulateur de la
session principale (`rapport.md`, § 10). Trois sujets :
- **A4** (P41.10) : une position reçue (SMS, message, lien de carte) s'ouvre dans ToolMap ;
- **N12** (P41.9) : envoyer sa position par SMS, à la main (version simple) ou tout seul quand le serveur du groupe ne
  répond plus (secours par SMS) ;
- **I1** (P41.11) : une petite radio LoRa, reliée au téléphone en Bluetooth, porte les positions du groupe sans aucun
  réseau (Meshtastic proposé le 2026-12-08 ; **MeshCore** choisi le 2026-12-09, question 11).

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
  aperçus N12, la position envoyée est à L'Alpe d'Huez (45.09210, 6.07030, 1824 m), à 112,0 km de celui qui la reçoit.
- Fonds de carte des captures : © les contributeurs d'OpenStreetMap (https://www.openstreetmap.org/copyright) ; les
  captures ne portent pas cette mention.

Détails : `docs/specs/sans-reseau.md`. Pour chaque question, la réponse **A** est ma recommandation. Une réponse libre
est possible. Les questions 16 et 17, ajoutées après l'essai sur émulateur, puis 18 à 22, nées des choix du 2026-12-09
(la 21 posée avant la 20), sont à la fin ; la question 23, née de la réponse 19 du 2026-12-12, après elles.

## Votre réponse du 2026-12-12 (cinquième page)

Transmise par la session maître, telle quelle (la page numérotait 19 la question 23 de ce fichier) :

Sans réseau
- 19. un seul « Partager ma position » : a, un seul point d’entrée

**Ce qu'elle fixe** (question 23, A) : un seul « Partager ma position », dans le menu de la boîte des coordonnées, à la
place de « Partager cette position » et de « Ma position par SMS » (`n12-1f`) ; il ouvre l'écran « Partager ma
position », qui envoie la position du GPS par SMS ou par une autre application (`n12-2b`, `n12-1h`) ; « Partager »
quitte le menu du point central (`n12-1g`) et le ⋮ de la fiche d'une position reçue (`a4-3a`). Non retenues : la lecture
B (« Partager » du point central gardé, ouvrant le même écran pour le point) et la troisième (l'envoi rangé dans l'écran
du partage avec le groupe). Aucune question n'est plus ouverte.

## Vos réponses du 2026-12-12

Transmises par la session maître (troisième page de choix), telles quelles :

Sans réseau (A4, N12, I1)
- 18. la carte « Serveur injoignable » : a, elle dit où trouver l’envoi
- 19. les deux « Partager » d’aujourd’hui : pas de choix — intégré à "partager ma position"
- 21. par où passent les positions radio : a, positions sans relais, alerte par relais
- 20. un relais pour essayer la radio : a, deux T1000-E, sans relais
- 22. la position par SMS pendant l’alerte : a, nouvelle position si tu as bougé
- V. images refaites après le 9 décembre : a, oui, c’est bon

**Ce que ces réponses fixent** :
- **18 A** : la carte « Serveur injoignable » du partage dit où trouver l'envoi, sans bouton : « Pour l'envoyer par
  SMS : touchez les coordonnées en haut à gauche de la carte. » (`n12-7e`). Sa phrase ne nomme pas la ligne du menu :
  elle vaut aussi avec la réponse 19. La C (`n12-7f`) n'est pas retenue.
- **19** : aucune des trois réponses ; la note dit « intégré à "partager ma position" ». **Lecture dessinée, retenue
  (question 23, A)** : un seul point d'entrée. Le menu de la boîte des coordonnées n'a plus qu'une ligne pour partager,
  « Partager ma position » (`n12-1f`), à la place de « Partager cette position » et de « Ma position par SMS » ; elle
  ouvre l'écran 6, renommé « Partager ma position », qui envoie la position du GPS par SMS ou par une autre application
  (`n12-2b`, `n12-1h`) ; « Partager » quitte le menu du point central (`n12-1g`). L'autre lecture (question 23, B) n'est
  pas retenue.
- **21 A** : les positions automatiques de la radio partent sans relais ; l'alerte, sa fin et « Envoyer par les relais »
  passent par les relais.
- **20 A** : deux T1000-E « for MeshCore », sans relais pour commencer ; un relais public proche, s'il y en a un, sert à
  l'essai par les relais.
- **22 A** : pendant l'alerte, une nouvelle position par SMS si vous avez bougé de plus de 100 m depuis le dernier SMS,
  au plus toutes les 15 min, pendant 8 h au plus ; immobile, rien ne part.
- **V** : les images refaites après le 2026-12-09 sont validées (`rapport.md`, §§ 16 à 18). Celles que la lecture de la
  réponse 19 ajoute ou change étaient de nouveau à valider : les quatre écrans nouveaux et la dernière phrase de
  `n12-8b` et de `n12-8b-sombre`, qui nomme « Partager ma position » au lieu de « Ma position par SMS » ; la réponse A à
  la question 23 les retient.

## Choix de l'utilisateur du 2026-12-09

Transmis par la session maître (page de choix du 2026-12-09), tels quels :

1. l’écran d’une position reçue : A, fiche en bas de la carte
2. par où entre une position : A, les quatre portes
3. plusieurs positions dans un texte : A, liste avec « Tout enregistrer »
4. le lien dans le SMS : A, page ToolMap avec heure et altitude
5. la page et l’ouverture directe : A, la page et son bouton
6. où trouver « Ma position par SMS » : pas de choix — Partage depuis le bouton en haut à gauche de l'écran
   uniquement, rien depuis le menu "position"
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
17. les unités dans le SMS : pas de choix — Le format le plus court en caractères pour la légèreté de transfer,
    l'application réadapte ensuit au format utilisateur

Sans réponse : Sans réseau 6, Sans réseau 17 (réponses libres, ci-dessus).

Puis, à la question de la session maître sur la réponse 10 (A envoyait « aux membres qui ont donné leur numéro », et
avec 8 B personne ne le donne), le même jour :

10. l’alerte par SMS, à qui : a, aux contacts choisis

**Ce que ces choix retirent** :
- **pas de secours automatique par SMS** (7 C) : ni réglage « Secours par SMS », ni envoi par ToolMap quand le serveur
  ne répond plus, ni état « Par SMS » des membres, ni pastille ou notification « secours SMS », ni liaison SMS dans
  `MeshNode` ;
- **les SMS vont à des contacts choisis du téléphone, en clair** (8 B) : aucun numéro à donner dans « Ce que les autres
  voient », pas de message `PHONE` dans le groupe ;
- **ToolMap ne lit jamais les SMS** (9 B) : pas d'autorisation de lecture (`RECEIVE_SMS`) ; un SMS reçu s'ouvre en
  touchant son lien ;
- **l’alerte au groupe par SMS** (10 A) part **aux contacts choisis du téléphone**, en clair (réponse à la question de
  la session maître) : écran 10 de `index.html`, refait. C'est elle seule qui demande l'autorisation d'envoyer des SMS
  et son déblocage sous Android 15 (`n12-8b`) ; la position par SMS pendant l'alerte : question 22 ;
- **Meshtastic** (11 C) : la partie radio est refaite pour MeshCore (spec § 4) ; les questions dont le sens change sont
  reposées à la fin (questions 21 et 20) ;
- l'ordre 15 A sera celui du code, plus tard, sur ordre de la session maître.

Les images des variantes non retenues restent dans `img/`, marquées « non retenu » ici et dans `index.html`.

## A4 — une position reçue s'ouvre dans ToolMap

### 1. L'écran d'une position reçue

**Choix du 2026-12-09 : A**, fiche en bas de la carte.

Images : `img/a4-3a.png` (retenu), `img/a4-3b.png` et `img/a4-3c.png` (non retenus ; la fenêtre de `a4-3c` reste celle
qu'ouvre « Enregistrer comme waypoint… », question 16) ; aujourd'hui : `img/actuel-fiche-waypoint.png` (modèle de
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

**Choix du 2026-12-09 : A**, les quatre portes.

Images (retenues) : `img/a4-2a.png`, `img/a4-2b.png`, `img/a4-2c.png`, `img/a4-2d.png` ; aujourd'hui :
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

**Choix du 2026-12-09 : A**, liste avec « Tout enregistrer ».

Images (retenues) : `img/a4-4a.png` (plusieurs positions), `img/a4-4b.png` (aucune, ou un lien raccourci).
- **A (recommandé)** : une liste numérotée comme les repères de la carte ; toucher une ligne ouvre la fiche du point ;
  « Tout enregistrer » crée un waypoint par position, nommé par le mot qui la précède (dans l'image : « Parking »,
  « télésiège », « lac »).
- **B** : la même liste, sans « Tout enregistrer ».
- **C** : la première position seulement.

Sans position (`a4-4b`), la fenêtre le dit, propose de chercher les mots du message dans « Recherche » (rien ne part en
ligne avant « Valider ») et, pour un lien raccourci de Google Maps, de l'ouvrir dans le navigateur.

## N12 — ma position par SMS

### 4. Le lien dans le SMS de la version simple

**Choix du 2026-12-09 : A**, page ToolMap avec heure et altitude. Avec la note de la question 17, le message n'est plus que ce
lien (`img/n12-2.png`, 70 caractères) : la phrase qui le précédait n'est pas retenue (`img/n12-2-avant.png`).

Images : `img/n12-2-avant.png` (le SMS préparé, non retenu), `img/n12-3.png` (non retenu : les cinq formes ci-dessous, lettres A à E, telles que les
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

**Choix du 2026-12-09 : A**, la page et son bouton. La page `/g` (secours par SMS) n'a plus lieu d'être (question 7, C).

Images (retenues) : `img/n12-4.png` (la page), `img/n12-5.png` (la fiche de ToolMap, ouverte par « Ouvrir dans ToolMap »).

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

**Choix du 2026-12-09 : pas de choix**, une note : « Partage depuis le bouton en haut à gauche de l'écran uniquement, rien depuis
le menu "position" ». En haut à gauche de la carte, c'est la boîte des coordonnées ; le menu « position », le panneau
« Positionnement » du bouton Position. Proposé : une ligne « Ma position par SMS » dans le menu de la boîte, sous
« Partager cette position » ; elle ouvre l'écran du SMS avec la position du GPS ; le panneau ne change pas
(`img/n12-1c.png`, à côté de `img/actuel-pastille-coordonnees.png`). Ce que la note laisse ouvert : questions 18 et 19.

Images d'avant : `img/n12-1.png` et `img/n12-1b.png` (non retenus), `img/n12-7a.png` (retirée de la question 18 le
2026-12-09) ; aujourd'hui : `img/actuel-positionnement.png`, `img/actuel-pastille-coordonnees.png`,
`img/actuel-menu-point-central.png`.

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

**Choix du 2026-12-09 : C**, non, la version simple suffit. Non retenus : `n12-6b`, `n12-7b` (et `n12-7b-sombre`), `n12-7c`,
`n12-7d` ; `n12-7a` (la carte et son bouton) : retirée de la question 18 le 2026-12-09, qui se pose entre `n12-7e` (A) et
`n12-7f` (C) ; `n12-8a` et `n12-8b` : refaites pour l'alerte
(question 10).

Images : `img/n12-6b.png` (les réglages ; aujourd'hui : `img/actuel-reglages-partage.png`), `img/n12-7b.png` (A),
`img/n12-7c.png` (B), `img/n12-7a.png` (C), `img/n12-7d.png` (la pastille de la carte et la notification pendant le
secours), `img/n12-8a.png` et `img/n12-8b.png` (l'autorisation, refaite pour l'alerte : question 10) ; aujourd'hui :
`img/actuel-partage-groupe.png`,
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

**Choix du 2026-12-09 : B**, contacts choisis du téléphone : en clair, pas de numéro des membres.

Images (non retenues) : `img/n12-6b.png` (« Envoyer à »), `img/n12-6c.png` (le numéro).
- **A (recommandé)** : aux membres du groupe qui ont donné leur numéro. Le numéro est facultatif (un champ sous « Votre
  nom », dans « Ce que les autres voient », `n12-6c`) et circule chiffré dans le groupe, comme le nom et la photo,
  jamais en clair sur le serveur. Chacun coche à qui il envoie ; un membre sans numéro reste dans le groupe, mais ne
  reçoit pas de SMS (« Galaxy A54 · sans numéro »).
- **B** : à des contacts choisis du téléphone (famille, gardien de refuge) : ils reçoivent la position en clair (le
  message de la version simple).
- **C** : les deux.

### 9. La réception des SMS du groupe

**Choix du 2026-12-09 : B**, toucher le lien seulement : ToolMap ne lit jamais les SMS.

Images (non retenues) : `img/n12-6b.png` (« Lire les SMS de position du groupe »), `img/n12-7b.png` (les membres « Par SMS »).
- **A (recommandé)** : les deux : toucher le lien du SMS ouvre toujours la position dans ToolMap (aucune autorisation) ;
  un réglage « Lire les SMS de position du groupe » les lit tout seul, sans toucher (autorisation « SMS », même blocage
  qu'à la question 7).
- **B** : toucher le lien seulement : ToolMap ne lit jamais les SMS.
- **C** : la lecture automatique seulement.

### 10. L'alerte au groupe par SMS

**Choix du 2026-12-09 : A**, réglage à part, tout de suite ; à qui : **a, aux contacts choisis** (réponse à la question
de la session maître). L'alerte au groupe part aussi par SMS, tout de suite, même si le serveur répond, vers des contacts
choisis du téléphone, en clair : « ALERTE ToolMap : », le message de l'alerte et le lien de la position (question 4,
A) ; puis la fin de l'alerte, « Alerte ToolMap levée. ». Les options ci-dessous sont celles du 2026-12-08.

Images (écran 10 de `index.html`) : `img/n12-8.png` (le réglage, dans « Réglages du partage », bloc « Sans réseau »,
au-dessus de la radio), `img/n12-8a.png` (avant la demande d'Android), `img/n12-8b.png` (si Android bloque),
`img/n12-8c.png` (la feuille d'envoi : « Aussi par SMS à … »), `img/n12-8e.png` (l'alerte en cours : ce que sont devenus
les SMS), `img/n12-8f.png` (« Annuler l'alerte ? » : la fin part aussi par SMS), `img/n12-8d.png` (chez le contact),
tous dessinés pour la question 22, A ; les autres états, nouveaux le 2026-12-09 : `img/n12-8-sans-contact.png`
(« Choisissez au moins un contact »), `img/n12-8e-attente.png` (« SMS en attente du réseau mobile », sans serveur : la
carte « Serveur injoignable » sous celle de l'alerte), `img/n12-8e-echec.png` (« SMS non envoyé à Gardien du refuge ·
nouvel essai »), `img/n12-8f-attente.png` (l'alerte annulée avant que son SMS soit parti : « Le SMS de l'alerte n'est
pas encore parti : il ne partira pas. »), `img/n12-8f-echec.png` (Maison a reçu l'alerte, pas Gardien du refuge :
« Maison recevra « Alerte ToolMap levée. » par SMS. Le SMS de l'alerte à Gardien du refuge n'est pas encore parti : il
ne partira pas. ») ; en thème sombre : `img/n12-8-sombre.png`, `img/n12-8a-sombre.png`, `img/n12-8b-sombre.png`,
`img/n12-8c-sombre.png`, `img/n12-8e-sombre.png`, `img/n12-8f-sombre.png` (écran 15) ; aujourd'hui :
`img/actuel-alerte-envoi.png`, `img/actuel-alerte-en-cours.png`, `img/actuel-alerte-annuler.png` (captures de P22,
2026-10-29). Non retenu : `img/n12-6b.png` (« Alerte au groupe aussi par SMS », aux membres).

Ce qui est dessiné : un réglage éteint par défaut ; les contacts choisis un par un par le sélecteur d'Android (ToolMap
ne lit pas le carnet d'adresses), les derniers destinataires de « Ma position par SMS » proposés ; l'autorisation « SMS »
demandée en allumant le réglage. Le message de l'alerte part sans les accents qui sortent de l'alphabet des SMS (ê, â,
î, ô, û, ç…) : avec le lien, un message de 72 caractères tient en 1 SMS (66 au pire) ; un « ê » gardé ferait passer
tout le SMS en Unicode, 3 SMS (note de la question 17 : le plus court ; `tools/sans-reseau/longueurs.py`). Sans réseau
mobile, les SMS partent dès qu'il revient, tant que l'alerte dure. Ce que la réponse laisse ouvert : question 22.

- **A (recommandé)** : un réglage à part, qui ne dépend pas du secours par SMS (il marche même si le secours est
  éteint) : l'alerte part aussi par SMS, tout de suite, même si le serveur répond, aux membres qui ont donné leur
  numéro ; puis avec chaque position tant qu'elle dure ; sa fin aussi. 1 SMS par envoi (2 avec un texte). Même
  autorisation « SMS » que le secours.
- **B** : par SMS seulement quand le serveur ne répond pas, avec le secours par SMS (pas de réglage à part).
- **C** : jamais par SMS.

## I1 — radios LoRa Meshtastic (questions du 2026-12-08)

Le 2026-12-09, l'utilisateur a choisi MeshCore (question 11, C) : la partie radio est refaite pour MeshCore (spec § 4,
écrans 11 à 14 de `index.html`) ; les questions dont le sens change sont reposées à la fin (questions 20 et 21).
Le texte ci-dessous est celui du 2026-12-08, pour Meshtastic.

Depuis juillet 2026 (version 2.8.0), l'application Meshtastic n'ouvre plus ses radios aux autres applications : ToolMap
devrait leur parler lui-même en Bluetooth. Une radio n'accepte qu'un téléphone à la fois : quand ToolMap y est relié,
l'application Meshtastic ne l'est pas. La radio se règle dans « Réglages du partage », bloc « SMS et radio »
(`img/i1-1.png`). Détails : spec § 4.

### 11. La licence du code qui parle aux radios

**Choix du 2026-12-09 : C**, MeshCore au lieu de Meshtastic.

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

**Choix du 2026-12-09 : A**, deux SenseCAP T1000-E. Avec MeshCore, le T1000-E est pris en charge (version « for MeshCore »,
ou reprogrammé) ; ce qui change, les relais : question 20.

Image (refaite pour MeshCore le 2026-12-09) : `img/i1-1.png` (ce qu'il faut).

Il faut deux radios 868 MHz (Europe) et deux téléphones Android.
- **A (recommandé)** : deux Seeed SenseCAP T1000-E (40 à 55 € chacune) : format carte de crédit, GPS, batterie, étanche,
  rien à monter ; sans écran (code d'association fixe 123456).
- **B** : deux Heltec (T114 ou LoRa32 V3, 16 à 30 € chacune) : moins chères, mais antenne, batterie et boîtier à
  ajouter.
- **C** : deux RAK WisBlock (35 à 45 € chacune, plus la batterie) : modulables (GPS et écran en option).
- **D** : rien pour l'instant.

### 13. Quand ToolMap envoie par la radio

**Choix du 2026-12-09 : A**, toute seule, toujours ou sans serveur. Avec MeshCore, le rythme et ce qu'il coûte aux relais :
question 21.

Images (refaites pour MeshCore le 2026-12-09 ; `i1-5c` non retenu) : `img/i1-4.png` (la page de la radio : « Envoyer ma
position par la radio »), `img/i1-5.png` (A et B), `img/i1-5c.png` (C).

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

**Choix du 2026-12-09 : A**, canal ToolMap du groupe : avec MeshCore, un canal privé de la radio, dont la clé (16 octets) vient
de celle du groupe (spec § 4).

Image (refaite pour MeshCore le 2026-12-09) : `img/i1-4.png` (« Canal « ToolMap » du groupe »).
- **A (recommandé)** : ToolMap ajoute à la radio un canal « ToolMap » dont la clé vient de celle du groupe : les radios
  des membres le partagent sans rien régler ; les autres radios relaient sans pouvoir lire. Les positions restent en plus
  chiffrées par ToolMap.
- **B** : ToolMap ne touche pas aux réglages de la radio et passe par son canal principal : chaque membre règle le même
  canal dans l'application Meshtastic. Positions toujours chiffrées par ToolMap.
- **C** : le canal public par défaut : quelques radios de plus relaient (celles réglées pour ne relayer que les canaux
  qu'elles connaissent), mais toute radio voit passer les trames de ToolMap. Positions toujours chiffrées par ToolMap.

## Ensemble

### 15. Dans quel ordre

**Choix du 2026-12-09 : A**, position reçue, SMS, puis radio. Ce sera l'ordre du code, plus tard, sur ordre de la session maître ;
avec 7 C, la partie SMS se réduit à la version simple (P41.9.1 à P41.9.3) et, si elle reste, à l'alerte par SMS.

Pas d'image.
- **A (recommandé)** : d'abord la position reçue (P41.10), puis la version simple du SMS (P41.9.1 à P41.9.3), puis le
  secours automatique (P41.9.4 à P41.9.8) ; la radio (P41.11) après l'achat des radios et un premier essai entre deux
  téléphones (P41.11.2), qui décide de la suite.
- **B** : la position reçue et la version simple du SMS seulement ; le reste attend.
- **C** : tout, dans l'ordre du plan : P41.9, P41.10, P41.11.

> 2026-12-09 : le découpage a changé, la partie SMS se réduit à P41.9.1 à P41.9.5 (version simple, carte, alerte par
> SMS).

## Ajoutées après l'essai sur émulateur

### 16. (A4) « Enregistrer comme waypoint » : le même geste partout

**Choix du 2026-12-09 : A**, fenêtre remplie partout.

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

**Choix du 2026-12-09 : pas de choix**, une note : « Le format le plus court en caractères pour la légèreté de transfer,
l'application réadapte ensuit au format utilisateur ». Proposé : le message n'est plus que le lien de la page
(question 4, A), 70 caractères (76 au pire) au lieu de 140, toujours 1 SMS (`img/n12-2.png`, à côté de
`img/n12-2-avant.png`). Le lien porte la position en degrés décimaux à 5 décimales, l'altitude et la précision en
mètres, l'heure en secondes Unix : le même quels que soient les réglages de l'expéditeur. Le destinataire qui a ToolMap
voit la fiche dans ses propres réglages ; un contact sans ToolMap (8 B) lit le SMS, où les coordonnées se lisent
(« 45.09210,6.07030 »), puis, en touchant le lien (avec des données), la page : coordonnées, « 1824 m · relevée à 14:32
· ± 5 m » (`img/n12-3b.png`, `img/n12-4.png`). Sans données, il ne lui reste que les deux nombres du lien. Mesures
(`tools/sans-reseau/longueurs.py`) : « Ma position : » et lien, 84 ; lien sans « https:// », 62, mais cliquable ou non
selon l'application (à essayer sur un téléphone) : la proposition garde « https:// ».

Images d'avant : `img/n12-2-avant.png` (le message) ; aujourd'hui : Réglages ▸ Unités (« Format de position », « Unité de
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

## Questions nouvelles du 2026-12-09

### 18. (N12) La carte « Serveur injoignable » et le SMS

**Réponse du 2026-12-12 : A**, la carte dit où trouver l'envoi (`n12-7e`).

Images : aujourd'hui : `img/actuel-partage-groupe.png` ; A : `img/n12-7e.png` ; C : `img/n12-7f.png`. Retirée le
2026-12-09 : `img/n12-7a.png` (l'ancienne B).

La carte orange « Serveur injoignable » est retenue (question 7, C) ; le 2026-12-08, elle proposait le bouton « Envoyer
ma position par SMS » (`n12-7a`). La note de la question 6 dit « uniquement » depuis la boîte des coordonnées, et l'écran
du partage s'ouvre depuis le panneau « Positionnement ». Garder le bouton (l'ancienne B, un second chemin) est retiré le
2026-12-09 : la question se pose entre A et C.
- **A (recommandé)** : la carte dit où trouver l'envoi, sans bouton : « Les autres membres ne reçoivent plus votre
  position. Pour l'envoyer par SMS : touchez les coordonnées en haut à gauche de la carte. » (`n12-7e`). Un seul chemin,
  comme le dit la note ; deux lignes de texte de plus que C.
- **C** : la carte ne parle pas du SMS : « Les autres membres ne reçoivent plus votre position. » (`n12-7f`). L'envoi
  reste dans la boîte des coordonnées, sans que la carte le dise.

### 19. (N12) Les deux « Partager » d'aujourd'hui

**Réponse du 2026-12-12 : pas de choix — intégré à "partager ma position"** ; lue par la question 23 : A, un seul point
d'entrée.

Images : aujourd'hui, identique à A : `img/actuel-pastille-coordonnees.png` (le menu de la boîte),
`img/actuel-menu-point-central.png` (le menu du point central), `img/actuel-partage-android.png` (ce qu'ils envoient) ;
avec la note de la question 6 : `img/n12-1c.png` (« Ma position par SMS » dans le menu de la boîte) ; B :
`img/n12-1e.png` ; C : `img/n12-1d.png`.

« Partager cette position » (boîte des coordonnées) et « Partager » (point central) envoient aujourd'hui les coordonnées
du centre de la carte ou du point touché, en texte, dans le format choisi, sans lien (« 45.09210, 6.07030 »).
- **A (recommandé)** : ils ne changent pas (`actuel-partage-android` : c'est l'écran d'aujourd'hui). Ils partagent un
  point de la carte, pas la position du GPS : « Ma position par SMS » est l'autre ligne du menu de la boîte (`n12-1c`).
- **B** : ils envoient le lien de la page au lieu du texte, pour le point seul : 52 caractères
  (`https://jrrocks.github.io/ToolMap/p#45.09210,6.07030`), sans altitude, heure ni précision, puisque ce n'est pas un
  relevé du GPS ; la page n'affiche alors que les coordonnées ; le destinataire ouvre la page ou ToolMap (`n12-1e`). Les
  menus ne changent pas.
- **C** : « Partager cette position » quitte le menu de la boîte, où « Ma position par SMS » prend sa ligne : le menu
  garde sa hauteur d'aujourd'hui (`n12-1d`). « Partager » du point central ne change pas.

### 21. (I1) Par où passent les positions : les relais de MeshCore

**Réponse du 2026-12-12 : A**, les positions sans relais, l'alerte par les relais.

Aujourd'hui : ToolMap n'a pas de radio. Images : `img/i1-6.png` (les trois façons, sur le terrain) ; `img/i1-1.png` (la
ligne de la radio, écrite pour A ; les phrases de B et de C sont dans sa légende), `img/i1-4.png` et `img/i1-5.png` (A).

La question 13 a retenu A : la radio envoie toute seule, « Toujours » ou « Sans serveur », toutes les 2 min si l'on a
bougé. Avec Meshtastic, toutes les radios relaient. Avec MeshCore, par défaut, seuls les relais fixes relaient, et une
trame « par les relais » (« flood ») va de relais en relais sur tout le réseau public : des relais posés par des
particuliers, que les communautés française et suisse limitent à 10 % du temps d'émission. MeshCore n'a pas de partage
de position périodique : ses radios ne s'annoncent que quand on le demande. Une position dure 0,63 s à l'antenne (0,90 s
en CR 4/8 ; spec § 4.3, `tools/sans-reseau/temps-antenne.py`).
- **A (recommandé)** : les positions automatiques partent **sans relais** : seules les radios à portée directe les
  reçoivent, rien ne charge le réseau public (5 radios toutes les 2 min : 2,6 % du canal près du groupe). L'alerte, sa
  fin et « Envoyer par les relais » (bouton de la carte de la radio, `i1-5`) passent **par les relais** : elles vont loin
  là où il y a un relais.
- **B** : tout passe par les relais, positions comprises : la plus grande portée là où il y a des relais ; mais chaque
  relais qui entend le groupe (5 radios, toutes les 2 min) émet 95 s par heure pour lui (26 % de ce qu'il peut émettre à
  10 %), et le flood continue de relais en relais.
- **C** : « relais hors réseau » : les radios du groupe se relaient entre elles (mode de MeshCore 1.13 et plus, sur
  869,495 MHz) : une chaîne de randonneurs porte plus loin, à l'écart du réseau public ; aucun relais public n'entend le
  groupe ni ne l'aide ; jusqu'à 13,2 % du canal près du groupe ; ToolMap change le réglage de la radio (et le rétablit
  quand on l'oublie).

### 20. (I1) Le matériel pour essayer, avec MeshCore : un relais ?

**Réponse du 2026-12-12 : A**, deux T1000-E, sans relais.

Aujourd'hui : ToolMap n'a pas de radio. Images : `img/i1-6.png` (le terrain), `img/i1-1.png` (ce qu'il faut, dans la
ligne « Radio LoRa (MeshCore) ») ; B et C n'ont pas d'image : ils changent du matériel, pas un écran.

La question 12 a retenu deux SenseCAP T1000-E. Avec MeshCore (question 11, C), le T1000-E est pris en charge : Seeed vend
une version « for MeshCore » (39,90 $ hors taxes, prix relevé dans un extrait), et une version Meshtastic se reprogramme
depuis un ordinateur (Chrome ou Edge, `flasher.meshcore.io` ; spec § 4.5). Mais, **avec 21 A ou B, les radios des
randonneurs ne se relaient pas** : deux T1000-E se parlent à portée directe (2 à 5 km d'après Seeed, plus loin à vue),
pas derrière une crête ; au-delà, il faut un relais fixe en hauteur (avec 21 C, les radios du groupe se relaient entre
elles). Pour le code de ToolMap, un relais ne change rien ; il change la portée sur le terrain.
- **A (recommandé)** : deux T1000-E « for MeshCore », sans relais pour commencer : tout le code s'essaie à portée
  directe ; un relais public proche, s'il y en a un (carte `map.meshcore.io`), sert à l'essai par les relais.
- **B** : A, plus un relais fixe à soi, solaire (Seeed SenseCAP Solar Node P1-Pro « for MeshCore », ≈ 94 $ en kit),
  posé en hauteur pour l'essai derrière un relief.
- **C** : trois T1000-E, dont un reprogrammé en relais (≈ 40 $ de plus ; plus de Bluetooth une fois relais, il se règle
  par câble USB ; ≈ 2 jours de batterie annoncés).

### 22. (N12) Pendant l'alerte, la position par SMS

**Réponse du 2026-12-12 : A**, une nouvelle position si vous avez bougé.

Images : aujourd'hui (pas de SMS) : `img/actuel-alerte-en-cours.png`, `img/actuel-alerte-annuler.png` ; A : `img/n12-8.png`
(le coût), `img/n12-8e.png` (« SMS envoyé à Maison et Gardien du refuge »), `img/n12-8f.png` (à 15:40, « Position
envoyée par SMS à 14:47 »), `img/n12-8d.png` (chez le contact) ; B : `img/n12-8-22b.png` (le coût),
`img/n12-8d-22b.png` (chez le contact) ; C : `img/n12-8-22c.png` (le coût), `img/n12-8d-22c.png` (chez le contact).

La réponse 10 A disait « puis avec chaque position tant qu'elle dure », écrit le 2026-12-08 pour des membres du groupe.
Vers des contacts (réponse du 2026-12-09), chaque position du partage (toutes les 30 s) ferait 120 SMS par heure et par
contact. Une nouvelle position par SMS : « ALERTE ToolMap, nouvelle position : » et le lien, 106 caractères (112 au
pire), 1 SMS. L'histoire des images : l'alerte à 14:32 ; Camille descend, à 240 m à 14:47, s'arrête à 14:52 à 318 m ;
la fin à 15:40.
- **A (recommandé)** : une nouvelle position par SMS si vous avez bougé de plus de 100 m depuis le dernier SMS, au plus
  toutes les 15 min, pendant 8 h au plus ; immobile, rien ne part. Une heure de marche : 4 SMS par contact. Dans
  l'histoire : la position de 14:47 (240 m) part ; arrêtée à 78 m de ce point, Camille ne bouge plus de 100 m : rien
  d'autre ; 3 SMS par contact, avec l'alerte et sa fin (`n12-8d`).
- **B** : non : l'alerte et sa fin seulement (2 SMS par contact, `n12-8d-22b`) ; pour une position plus récente,
  « Ma position par SMS », à la main.
- **C** : une position toutes les 15 min tant que l'alerte dure, même sans bouger : 4 SMS par heure et par contact.
  Dans l'histoire : 14:47, 15:02, 15:17 et 15:32, les trois dernières au même point ; 6 SMS par contact (`n12-8d-22c`).

## Question nouvelle du 2026-12-12

### 23. (N12) La réponse 19 : « intégré à "partager ma position" »

**Réponse du 2026-12-12 (cinquième page) : A** (« a, un seul point d’entrée ») ; B et la troisième lecture ne sont pas
retenues.

Images : aujourd'hui : `img/actuel-pastille-coordonnees.png` (le menu de la boîte), `img/actuel-menu-point-central.png`
(le menu du point central), `img/actuel-partage-android.png` (ce qu'ils envoient) ; lecture A : `img/n12-1f.png` (le
menu de la boîte), `img/n12-1g.png` (le menu du point central), `img/n12-2b.png` (l'écran « Partager ma position »),
`img/n12-1h.png` (ce qu'envoie « Autre application ») ; la dernière phrase de `img/n12-8b.png` et de
`img/n12-8b-sombre.png` nomme « Partager ma position ». Écran 5 de `index.html`.

Votre note se lit de deux façons. Dans les deux, le menu de la boîte des coordonnées n'a plus qu'une ligne pour
partager, « Partager ma position », à la place de « Partager cette position » et de « Ma position par SMS » (`n12-1f`).
Elle ouvre l'écran 6, renommé « Partager ma position » : la position du GPS, le message (le lien), les contacts du SMS
sous « Envoyer par SMS à », puis « Ouvrir l'application SMS » et, nouveau, « Autre application », qui donne le même lien
au partage d'Android (`n12-2b`, `n12-1h`). « Copier les coordonnées » copie toujours le centre de la carte, comme
aujourd'hui.
- **A (recommandé, dessiné ; retenu)** : un seul point d'entrée : « Partager » quitte aussi le menu du point central, où
  restent « Copier » et « Ouvrir avec » (`n12-1g`). On ne partage plus un point de la carte, seulement sa position ;
  pour envoyer un point, « Copier », puis le coller dans un message. C'est la lecture qui suit aussi la note de la
  question 6 (le partage depuis la boîte des coordonnées « uniquement »). Le ⋮ de la fiche d'une position reçue
  (question 1, A, `a4-3a`) perd aussi « Partager » et garde « Ouvrir avec ».
- **B (non retenu)** : « Partager » du point central reste et ouvre le même écran pour le point touché (titre « Partager
  ce point ») : ses coordonnées, dans un lien de 52 caractères, sans altitude, heure ni précision, puisque ce n'est pas
  un relevé du GPS. Deux portes, un seul écran. « Partager » du ⋮ de la fiche d'une position reçue (`a4-3a`) ouvre le
  même écran pour la position reçue. L'écran du point n'est pas dessiné : il le serait avant le code.

« Partager ma position » est aussi, aujourd'hui, le nom de la ligne du partage avec le groupe (écran « Partage de
position », avec son interrupteur) : deux lignes du même nom feraient deux choses différentes, l'une envoyer sa position
une fois, l'autre la partager en continu avec le groupe. Si votre note visait cette ligne-là (l'envoi rangé dans l'écran
du groupe), c'est une troisième lecture, non dessinée et non retenue : la note de la question 6 met l'envoi dans la
boîte des coordonnées « uniquement ».

## Thème sombre (pas une question)

Images : `img/actuel-positionnement-sombre.png` (aujourd'hui), `img/n12-5-sombre.png`, `img/n12-7b-sombre.png` (question
7, A, non retenue), `img/i1-5-sombre.png` (refait pour MeshCore) et, nouveaux le 2026-12-09, les six écrans de l'alerte
par SMS (question 10, dessinés pour 22 A) : `img/n12-8-sombre.png` (le réglage), `img/n12-8a-sombre.png` et
`img/n12-8b-sombre.png` (les fenêtres de l'autorisation), `img/n12-8c-sombre.png` (la feuille d'envoi),
`img/n12-8e-sombre.png` (l'alerte en cours), `img/n12-8f-sombre.png` (« Annuler l'alerte ? »). Les éléments nouveaux
prennent les couleurs de nuit de l'application : fiche et tuiles pétrole foncé, carte orange en brun foncé à texte ambre
(comme la carte « Batterie » la nuit ; celle du serveur injoignable, question 18, A), carte bleue de la radio en pétrole
à texte bleu très clair, fenêtres #1A2F38, carte de votre alerte en rouge foncé #8C1D18 à texte #F9DEDC (valeurs par
défaut de Material 3, que l'application ne change pas). À vérifier sur l'émulateur : les icônes de la barre d'état sous
la feuille d'envoi, dessinées blanches. Le tableau des couleurs est sous l'écran 15 de `index.html`.