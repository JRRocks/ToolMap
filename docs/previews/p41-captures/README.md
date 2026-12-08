# Captures de l'application réelle, pour les aperçus de P41

Prises le 2026-12-08 par la session principale, sur l'émulateur du poste (Android 16, 1080 × 2400 px à 420 dpi,
soit 411 × 914 dp). Application : APK de debug 0.4.293 de la CI, en français. Position fixée au centre de Chamonix,
lieu public. Rien de privé. JPEG (qualité 90), à la taille de l'écran.

Elles servent aux sessions cloud, qui n'ont pas d'émulateur : dessiner l'état actuel d'après l'écran réel, et poser
un élément nouveau à sa vraie taille, sur la vraie carte. Pour les récupérer sur sa branche :
`git fetch origin conception/groupes-hierarchiques && git checkout origin/conception/groupes-hierarchiques -- docs/previews/p41-captures`.

| Fichier | Ce qu'il montre |
|---|---|
| `carte.jpg` | La carte : boîtes des coordonnées, de l'échelle et du GPS (avec la ligne du baromètre), pastille d'enregistrement en haut à droite, zoom en bas à droite, barre du bas. |
| `carte-suivi-763hPa.jpg` | La boîte GPS à 763,38 hPa (pression réglée sur l'émulateur), sous le bandeau de suivi d'une trace. |
| `position-panneau.jpg` | Le panneau « Positionnement » (bouton Position), pendant un enregistrement. |
| `position-panneau-sombre.jpg` | Le même panneau en thème sombre. |
| `reglages-alertes.jpg` | Réglages ▸ Alertes, avec la barre d'état et la barre de gestes. |
| `alerte-bandeau.jpg` | Une alerte quand l'application est ouverte : bandeau « Arrivée … Compris » sur la carte. |
| `menu.jpg` | Le Menu : « Plus » replié, réglages, interrupteurs, rangée de quatre tuiles (Masquer, Verrouiller, Imprimer, Mesurer). |
| `menu-plus.jpg` | Le Menu avec « Plus » déplié : Nouveautés, Signaler une erreur, Mises à jour, Diagnostic des tuiles. |
| `rando-hiver-z14.jpg` | La carte avec le favori « Rando Hiver » au zoom 14, près d'Argentière : ses cinq cartes réelles, les trois pastilles du haut, + − et ⇄ en bas à droite, l'anneau du centre, aucun onglet allumé. |
| `cartes-et-calques-rando-hiver.jpg` | Cartes et calques avec « Rando Hiver » : en-tête, puces des favoris, les cinq calques, « Cartes disponibles » et « Hors ligne… ». |
| `fiche-ign-pentes.jpg` | La fiche du calque « IGN Pentes (montagne) » : actif au zoom 14, visible à partir du zoom 13, opacité 30 %. |
| `conditions-zoom-altitude-et-ou.jpg` | Conditions d'affichage avec un zoom et une altitude réglés : pastilles, barres, ET / OU, phrase du bas. |
| `conditions-snowbase.jpg` | Conditions d'affichage de « SnowBase Map » : zoom « tous », altitude « dès 1550 m ». |
| `reglages-unites.jpg` | Réglages ▸ Unités : format de position, distance, surface, cap, pente (pourcents par défaut), pression ; barre d'état et onglets. |
| `dialogue-zoom-du-calque.jpg` | La fenêtre « Zoom du calque » : champs De / À, aide, Annuler / OK. |
| `croquis-forme-zone.jpg` | Traces ▸ Croquis, outil Forme : Ligne / Zone, motifs et couleurs (« Hachures rouges : Interdit »). |

Série du même jour, prise pendant l'essai de la conception « Sans réseau » : position simulée à L'Alpe d'Huez
(lieu public), groupe de partage d'un seul membre créé réseau coupé, nom de l'appareil « sdk_gphone64_x86_64 ».

| Fichier | Ce qu'il montre |
|---|---|
| `fiche-waypoint.jpg` | La fiche d'un waypoint sur la carte voilée, barre d'état visible : « Sans nom », « 112,0 km », flèche, « cap 211° SW », « depuis votre position », « Aller vers ce point », « Alerte de proximité », « Modifier ». |
| `nouveau-waypoint-clavier.jpg` | « Nouveau waypoint » (point central ▸ « Créer un waypoint… ») : fenêtre de 320 dp centrée, carte et barre du bas voilées, clavier ouvert sur « Nom ». |
| `menu-point-central.jpg` | Le menu du point central : coordonnées et « DD ▾ », « 1844 m · relief », trois lignes, Copier / Partager / Ouvrir avec. |
| `pastille-coordonnees-menu.jpg` | Le menu de la boîte des coordonnées : « Copier les coordonnées », « Partager cette position », « Format suivant DD ▸ DM ». |
| `recherche-coordonnees.jpg` | « Recherche » (onglet Traces ▸ champ du haut) avec des coordonnées tapées : aide, « Sur mon téléphone », « Position · à 112,0 km », clavier. |
| `partage-groupe-serveur-injoignable.jpg` | Partage de position dans un groupe, réseau coupé : « Partage actif · 0 connecté(s) », « Serveur injoignable (réseau coupé ?) » en rouge, « Envoyer une alerte au groupe », « Batterie de ToolMap optimisée », Messages, « Partager dans le groupe », « Inviter » flottant. |
| `reglages-partage-ce-que-voient.jpg` | Réglages du partage ▸ « Ce que les autres voient » déplié : « Votre nom », les avatars, « Importer une image… », « Couleur de l'icône… ». |
| `carte-pastille-partage.jpg` | La carte pendant ce partage : pastille « ⚠ Partage actif · 0 connecté(s) » sous les boîtes ; boîte GPS avec la ligne du baromètre (« 1013,25 hPa »). |

Série prise pendant l'essai de la conception « Interface » : premier lancement d'une installation neuve (centre de la
France, position par défaut), puis Chamonix (lieu public).

| Fichier | Ce qu'il montre |
|---|---|
| `premier-lancement-clair.jpg` | Le premier lancement, thème clair : la France sur OpenStreetMap au zoom 5, « 46.50000, 2.50000 », échelle, anneau du centre, + −, barre du bas ; aucune demande d'autorisation, barres du système masquées. |
| `premier-lancement-sombre.jpg` | Le même premier lancement, thème sombre. |
| `carte-mode-nuit-60.jpg` | « Mode nuit » à 60 %, thème sombre, zoom 11 : seule la carte s'assombrit ; boîtes, anneau, + − et barre gardent leur éclat. |
| `menu-mode-nuit-sombre.jpg` | Le Menu, thème sombre, « Mode nuit » allumé (« Carte assombrie à 60 % »). |
| `menu-mode-nuit-clair.jpg` | Le Menu, thème clair, « Mode nuit » allumé. |
| `reglages-affichage-sombre.jpg` | Réglages ▸ Affichage, thème sombre, avec la barre d'état : Thème (Système / Clair / Sombre, sans coche), « Mode nuit de la carte » et son curseur à pas de 10 % (60 %), Couleurs du fond d'écran, Mode gants, Fond opaque des menus, Masquer la barre d'état, Masquer la barre de navigation, Afficher par-dessus l'écran verrouillé, Garder l'écran allumé sur la carte. |
| `enregistrer-une-zone.jpg` | « Enregistrer une zone », thème clair : extérieur voilé, quatre poignées rondes, « 17,6 Mo », « 529 tuiles à télécharger · 37 déjà stockées », « 5,7 Go libres », zoom maximal, cartes, « Enregistrer la zone ». |

| Fichier | Ce qu'il montre |
|---|---|
| `carte-sombre.jpg` | La carte en thème sombre au centre de Chamonix, pendant un enregistrement (trace rouge, pastille « 2 min · 0 m ») : boîtes sombres, boîte GPS avec la ligne du baromètre, + − sombres à signe turquoise, barre du bas. |
