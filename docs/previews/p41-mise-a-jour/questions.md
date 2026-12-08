# Mise à jour sans accrocs et APK plus léger : questions (P41.18, P41.19)

Propositions A1 et A2 du 2026-12-07, retenues le 2026-12-08 (`docs/plan-propositions-2026-12.md` § 3.9). Conception du
2026-12-08 : **rien n'est codé**. Spec : `docs/specs/app-update.md` ; mesures et découpage : `rapport.md`.

Aperçus : `index.html` (à ouvrir dans un navigateur ; `#04-autorisation`, par exemple, à la fin de l'adresse n'en
montre qu'un) et `img/` (412 px de large, facteur 2). Thème de nuit de l'application (« Crête »). Le fond de carte et
les coordonnées sont inventés ; la version 0.4.293, la date du 15 décembre et les phrases des « Nouveautés » sont des
exemples ; les tailles (34 Mo, 83 Mo) sont mesurées. Le **cadre orange en pointillés** ne sert qu'à l'aperçu : il
montre ce qui change dans un écran qui existe déjà ; une fenêtre entièrement nouvelle n'en a pas.

Pour chaque question, la réponse recommandée est la première (**A**). Une réponse peut tenir en une ligne : « tout en
A », ou « 1 A, 2 B, … ». L'entretien de la documentation (P41.20) ne demande aucun choix.

## Aujourd'hui (images 01, 02, 03, 14 et 17)

Au lancement, un bandeau propose la nouvelle version (01). « Mettre à jour » télécharge 83 Mo ; une coupure de réseau
jette tout ce qui était reçu (02). La première fois, Android demande l'autorisation **après** le téléchargement (03),
et le retour des réglages ne ramène pas toujours à l'installation : il faut alors tout retélécharger. Android demande
ensuite de confirmer à chaque mise à jour, ferme ToolMap et revient à l'écran d'accueil sans rien dire. « Nouveautés »
(14) montre des notes de développement, et la fenêtre « Mises à jour » (17) ne dit pas ce qui change.

## Sans question

- L'autorisation d'Android est demandée **avant** le téléchargement, par une fenêtre de ToolMap qui dit quoi activer,
  une seule fois (image 04).
- Après une coupure, ce qui a été reçu est **gardé** et la suite reprend là où elle s'était arrêtée (quelle que soit la
  réponse à la question 2). Avant d'installer, ToolMap vérifie que le fichier reçu est bien celui publié.
- Les « Nouveautés » deviennent **des phrases écrites pour vous**, rangées par date, sans numéro de tâche ni de session
  (quelle que soit la réponse à la question 5). La même liste ouvre la page de chaque version sur GitHub, pour qui
  arrive par le lien.
- Ne changent pas : « Rechercher au lancement », le point rouge sur « Menu », le bandeau de l'offre, le lien fixe de
  « Partager l'app » et la version passerelle 0.4.231.
- Calendrier : codé après votre « oui » sur les aperçus, sur la branche de cette session ; rien n'est publié sans votre
  feu vert pour la version.

## Les questions

**1. Au retour des réglages d'Android, une fois l'autorisation donnée**
- **A (recommandé) : le téléchargement démarre seul** (image 06) : vous avez déjà touché « Mettre à jour », pas de
  toucher de plus.
- B : une fenêtre « Autorisation donnée · Télécharger la 0.4.293 (34 Mo) ? » attend votre toucher (image 05), pour
  choisir le moment (en Wi-Fi, par exemple).

Images : 04-autorisation, puis 06-telechargement (A) ou 05-autorisation-donnee-B (B).

**2. Après une coupure de réseau, quand la suite se télécharge-t-elle ?**
- **A (recommandé) : seule, dès que le réseau revient**, même ToolMap fermé (image 07). Pendant l'attente, une
  notification « Mise à jour en attente du réseau · 21 / 34 Mo » garde un bouton « Annuler » (image 09). Seul ce qui
  manque est téléchargé.
- B : quand vous touchez « Reprendre », dans la fenêtre ou dans la notification (image 08).

Images : 02-actuel-coupure (aujourd'hui), 07-coupure-A et 09-attente-reseau-notification (A), 08-coupure-B (B).

**3. Installer sans la confirmation d'Android (Android 12 et plus)**

Proposé : à la fin du téléchargement, « Installation… ToolMap se ferme quelques secondes » (image 10), sans l'écran
« Voulez-vous mettre à jour cette appli ? ». Mais l'installation ferme ToolMap : un enregistrement en cours s'arrête
(il est proposé à la reprise à la réouverture, avec un trou dans la trace) et le partage de votre position attend que
ToolMap revienne à l'écran.
- **A (recommandé) : sans confirmation quand rien ne tourne ; pendant un enregistrement, un partage de position ou un
  guidage, ToolMap demande d'abord « Installer maintenant ? »** (image 11). « Après l'enregistrement » garde la
  version prête et la propose de nouveau à la fin de l'enregistrement.
- B : toujours sans confirmation, même pendant un enregistrement (la reprise à la réouverture suffit).
- C : garder la confirmation d'Android à chaque fois, comme aujourd'hui.

Sur Android 8 à 11, Android demande toujours confirmation, quelle que soit la réponse. Play Protect peut encore s'en
mêler : à voir sur votre téléphone.

Images : 10-installation, 11-installer-maintenant-A.

**4. Après l'installation**
- **A (recommandé) : une notification « ToolMap est à jour · Ouvrir »** passe quelques secondes en haut de l'écran,
  sans son, puis reste dans le volet (image 12) ; « Ouvrir » rouvre la carte. À la réouverture, un bandeau de 15 s
  « ToolMap 0.4.293 installée · Nouveautés » (image 13), comme celui de l'offre.
- B : la notification seulement, rangée dans le volet sans passer en haut de l'écran, et pas de bandeau.
- C : comme A, et les « Nouveautés » s'ouvrent seules à la réouverture, une fois.

Images : 12-a-jour-notification, 13-bandeau-installee.

**5. Où lire les « Nouveautés »**

Les mêmes phrases dans les deux cas, et les deux défilent quand le texte dépasse l'écran : seul le contenant change.
- **A (recommandé) : une page**, comme « Partager l'app » : la flèche de retour en haut, la carte cachée (image 15).
  Le texte y est un peu plus grand, sur toute la largeur de l'écran.
- B : la fenêtre d'aujourd'hui, presque aussi haute que l'écran, la carte assombrie autour, « Fermer » en bas
  (image 16).

Images : 14-actuel-nouveautes (aujourd'hui), 15-nouveautes-A-page (A), 16-nouveautes-B-fenetre (B).

**6. Montrer « Ce qui change » avant d'installer**
- **A (recommandé) : oui**, dans la fenêtre « Mises à jour » : les lignes nouvelles depuis votre version (six au plus)
  et la taille (image 18). ToolMap les lit dans la réponse qu'il reçoit déjà de GitHub pour trouver la version : pas de
  connexion de plus. Quand rien de visible ne change : « Corrections internes : rien ne change à l'écran. »
- B : non, la fenêtre reste comme aujourd'hui (image 17).

Images : 17-actuel-mises-a-jour (aujourd'hui), 18-mises-a-jour-ce-qui-change (A).

**7. La taille de l'APK publié** (image 19 ; aujourd'hui 83 Mo)
- **A (recommandé) : un seul APK pour tous les téléphones, 34 Mo** (−59 %) : le code est compacté (« R8 ») et les
  bibliothèques de la carte, du partage et du moteur sont rangées compressées. Rien d'autre ne change : mise à jour
  intégrée, lien de « Partager l'app », passerelle 0.4.231, contrôle sur l'émulateur avant publication, archive du
  Drive. Sur le téléphone, ToolMap occupe 57 Mo au lieu de 83.
- B : A, plus un APK par famille de processeurs pour la mise à jour intégrée : 17 Mo par mise à jour sur presque tous
  les téléphones, mais 5 fichiers par version au lieu de 2, et l'APK le plus téléchargé (arm64) ne serait jamais lancé
  sur l'émulateur avant d'être publié.
- C : l'idée d'origine, un APK arm64 (31 Mo) et un autre pour les anciens téléphones et les émulateurs : le lien de
  « Partager l'app » devrait choisir entre les deux (un téléphone 32 bits n'installe pas l'APK arm64), sans avantage
  sur B.

Quelle que soit la réponse, le code compacté doit être essayé sur votre téléphone avant la première version publiée
ainsi : scan d'un QR code, partage de position, itinéraire, impression PDF, sauvegarde et restauration, GPX, et la mise
à jour elle-même (ces lignes rejoindront `docs/RECETTE.md` avec le code).

Image : 19-tailles.

## Ce que montre chaque image

| Image | Ce qu'elle montre |
|---|---|
| 01-actuel-bandeau | Aujourd'hui : le bandeau de l'offre au lancement, 15 s, et le point rouge sur « Menu » ; 83 Mo. |
| 02-actuel-coupure | Aujourd'hui : « Téléchargement interrompu » ; « Réessayer » repart de zéro. |
| 03-actuel-autorisation-android | Aujourd'hui : l'écran d'Android « Autorisation requise », la première fois, après les 83 Mo. |
| 04-autorisation | Proposé : la fenêtre de ToolMap avant le téléchargement, « Autoriser les mises à jour » ; « Ouvrir les réglages » ouvre la page d'Android où activer « Autoriser depuis cette source ». |
| 05-autorisation-donnee-B | 1 B : au retour des réglages, « Autorisation donnée », le téléchargement attend un toucher. |
| 06-telechargement | Le téléchargement, 34 Mo (1 A : il démarre seul au retour des réglages). |
| 07-coupure-A | 2 A : coupure à 21 Mo sur 34 ; la suite (13 Mo) se télécharge dès que le réseau revient. |
| 08-coupure-B | 2 B : coupure ; « Reprendre » continue là où le téléchargement s'est arrêté. |
| 09-attente-reseau-notification | 2 A : la notification pendant l'attente du réseau, avec « Annuler ». |
| 10-installation | L'installation sans confirmation d'Android : « ToolMap se ferme quelques secondes ». |
| 11-installer-maintenant-A | 3 A : pendant un enregistrement, « Installer maintenant ? ». |
| 12-a-jour-notification | 4 A : « ToolMap est à jour · Ouvrir », en haut de l'écran d'accueil. |
| 13-bandeau-installee | 4 A : à la réouverture, le bandeau « ToolMap 0.4.293 installée · Nouveautés ». |
| 14-actuel-nouveautes | Aujourd'hui : les « Nouveautés » de la 0.4.292, texte réel (titres du journal de bord), dans une fenêtre presque aussi haute que l'écran. |
| 15-nouveautes-A-page | 5 A : les « Nouveautés » en page, par date (les cinq dernières dates). |
| 16-nouveautes-B-fenetre | 5 B : les mêmes phrases dans la fenêtre d'aujourd'hui, presque aussi haute que l'écran. |
| 17-actuel-mises-a-jour | Aujourd'hui : Menu ▸ Plus ▸ Mises à jour, les deux versions seulement. |
| 18-mises-a-jour-ce-qui-change | 6 A : la même fenêtre avec la taille et « Ce qui change ». |
| 19-tailles | 7 : la taille de l'APK selon l'option, mesurée le 2026-12-08 ; A en vert. |
