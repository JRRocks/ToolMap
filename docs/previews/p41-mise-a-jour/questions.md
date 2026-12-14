# Mise à jour sans accrocs et APK plus léger : questions (P41.18, P41.19)

Propositions A1 et A2 du 2026-12-07, retenues le 2026-12-08 (`docs/plan-propositions-2026-12.md` § 3.9). Conception du
2026-12-08 : **rien n'est codé**. Spec : `docs/specs/app-update.md` ; mesures et découpage : `rapport.md`.

Aperçus : `index.html` (à ouvrir dans un navigateur ; `#04-autorisation`, par exemple, à la fin de l'adresse n'en
montre qu'un) et `img/` (412 px de large, facteur 2). Les textes y ont la taille qu'ils auront sur le téléphone
(1 px de l'aperçu pour 1 dp). Thème de nuit de l'application (« Crête »). Le fond de carte et
les coordonnées sont inventés ; la version 0.4.293, la date du 15 décembre et les phrases des « Nouveautés » sont des
exemples ; les tailles (34 Mo, 83 Mo) sont mesurées. Le **cadre orange en pointillés** ne sert qu'à l'aperçu : il
montre ce qui change dans un écran qui existe déjà ; une fenêtre entièrement nouvelle n'en a pas.

Pour chaque question, la réponse recommandée est la première (**A**). Une réponse peut tenir en une ligne : « tout en
A », ou « 1 A, 2 B, … ». L'entretien de la documentation (P41.20) ne demande aucun choix.

## Vos réponses

**Réponses du 2026-12-08** (page de choix, transmises par la session maître) : tout en A, écrites mot pour mot sous
chaque question. Elles amènent trois questions nouvelles, 8 à 10, en bas.

**Réponses du 2026-12-09** aux questions 8 à 10 (page de choix, transmises par la session maître), mot pour mot sous
chaque question : 8 B, mais « Le format est bon » (les émojis seront montrés à l'utilisateur avant la release) ; 9 A,
et chaque échec suivi dans GitHub (un ticket par cause, une ligne par téléphone et par version) ; 10 A.

**Réponses du 2026-12-12** aux questions 11 et 11 bis, posées le 2026-12-09 (des cas rares, venus de la réponse 9 ;
troisième page de choix, transmises par la session maître), mot pour mot sous chaque question, en bas : 11 A et
11 bis A, « Pas pour ce téléphone », pour un nom déjà pris par une autre application comme pour les autres refus du même
genre. Toutes les questions ont leur réponse : la conception est prête, choix reçus (`rapport.md` § 21).

## Aujourd'hui (images 01, 02, 03, 14, 17, 38 et 39)

Au lancement, un bandeau propose la nouvelle version (01). « Mettre à jour » télécharge 83 Mo ; une coupure de réseau
jette tout ce qui était reçu (02). La première fois, Android demande l'autorisation **après** le téléchargement (03),
et le retour des réglages ne ramène pas toujours à l'installation : il faut alors tout retélécharger. Android demande
ensuite de confirmer à chaque mise à jour, ferme ToolMap et revient à l'écran d'accueil sans rien dire. « Nouveautés »
(14) montre des notes de développement, et la fenêtre « Mises à jour » (17) ne dit pas ce qui change. Quand Android
demande de confirmer, une notification « ToolMap 0.4.293 prête à installer » ramène à ToolMap, où la confirmation
attend (38). Et quand Android refuse une version, pour une autre clé de signature comme pour un téléphone trop ancien,
la fenêtre « Installation refusée » parle de clé et conseille de désinstaller (39).

## Sans question

- L'autorisation d'Android est demandée **avant** le téléchargement, par une fenêtre de ToolMap qui dit quoi activer,
  une seule fois (image 04 ; textes revus : image 34).
- Après une coupure, ce qui a été reçu est **gardé** et la suite reprend là où elle s'était arrêtée (quelle que soit la
  réponse à la question 2). Avant d'installer, ToolMap vérifie que le fichier reçu est bien celui publié.
- Les « Nouveautés » deviennent **des phrases écrites pour vous**, rangées par date, sans numéro de tâche ni de session
  (quelle que soit la réponse à la question 5). La même liste ouvre la page de chaque version sur GitHub, pour qui
  arrive par le lien.
- Ne changent pas : « Rechercher au lancement », le point rouge sur « Menu », le bandeau de l'offre (ses textes :
  question 8), le lien fixe de « Partager l'app » et la version passerelle 0.4.231.
- Calendrier : codé après votre « oui » sur les aperçus, sur la branche de cette session ; rien n'est publié sans votre
  feu vert pour la version.

## Les questions

**1. Au retour des réglages d'Android, une fois l'autorisation donnée**
- **A (recommandé) : le téléchargement démarre seul** (image 06) : vous avez déjà touché « Mettre à jour », pas de
  toucher de plus.
- B : une fenêtre « Autorisation donnée · Télécharger la 0.4.293 (34 Mo) ? » attend votre toucher (image 05), pour
  choisir le moment (en Wi-Fi, par exemple).

Images : 04-autorisation, puis 06-telechargement (A) ou 05-autorisation-donnee-B (B).

> **Réponse de l'utilisateur, 2026-12-08** (mot pour mot) : « au retour des réglages : A, démarre seul »

**2. Après une coupure de réseau, quand la suite se télécharge-t-elle ?**
- **A (recommandé) : seule, dès que le réseau revient**, même ToolMap fermé (image 07). Pendant l'attente, une
  notification « Mise à jour en attente du réseau · 21 Mo / 34 Mo » garde un bouton « Annuler » (image 09). Seul ce qui
  manque est téléchargé.
- B : quand vous touchez « Reprendre », dans la fenêtre ou dans la notification (image 08).

Images : 02-actuel-coupure (aujourd'hui), 07-coupure-A et 09-attente-reseau-notification (A), 08-coupure-B (B).

> **Réponse de l'utilisateur, 2026-12-08** (mot pour mot) : « après une coupure : A, reprise seule »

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

> **Réponse de l'utilisateur, 2026-12-08** (mot pour mot) : « installer sans confirmation : A, sans confirmation sauf activité en cours »

**4. Après l'installation**
- **A (recommandé) : une notification « ToolMap est à jour · Ouvrir »** passe quelques secondes en haut de l'écran,
  sans son, puis reste dans le volet (image 12) ; « Ouvrir » rouvre la carte. À la réouverture, un bandeau de 15 s
  « ToolMap 0.4.293 installée · Nouveautés » (image 13), comme celui de l'offre.
- B : la notification seulement, rangée dans le volet sans passer en haut de l'écran, et pas de bandeau.
- C : comme A, et les « Nouveautés » s'ouvrent seules à la réouverture, une fois.

Images : 12-a-jour-notification, 13-bandeau-installee.

> **Réponse de l'utilisateur, 2026-12-08** (mot pour mot) : « après l’installation : A, notification et bandeau »

**5. Où lire les « Nouveautés »**

Les mêmes phrases dans les deux cas, et les deux défilent quand le texte dépasse l'écran : seul le contenant change.
- **A (recommandé) : une page**, comme « Partager l'app » : la flèche de retour en haut, la carte cachée (image 15).
  Le texte y est un peu plus grand, sur toute la largeur de l'écran.
- B : la fenêtre d'aujourd'hui, aussi haute que l'écran, la carte assombrie sur les côtés, « Fermer » en bas
  (image 16).

Images : 14-actuel-nouveautes (aujourd'hui), 15-nouveautes-A-page (A), 16-nouveautes-B-fenetre (B).

> **Réponse de l'utilisateur, 2026-12-08** (mot pour mot) : « où lire les Nouveautés : A, une page — Réduit les texts, trop IA slop, utilise plus d'émoji et dit des choses simple, exemple ''Un nouveau mode opération, aller le tester en groupe" »

**6. Montrer « Ce qui change » avant d'installer**
- **A (recommandé) : oui**, dans la fenêtre « Mises à jour » : les lignes nouvelles depuis votre version (six au plus)
  et la taille (image 18). ToolMap les lit dans la réponse qu'il reçoit déjà de GitHub pour trouver la version : pas de
  connexion de plus. Quand rien de visible ne change : « Corrections internes : rien ne change à l'écran. »
- B : non, la fenêtre reste comme aujourd'hui (image 17).

Images : 17-actuel-mises-a-jour (aujourd'hui), 18-mises-a-jour-ce-qui-change (A).

> **Réponse de l'utilisateur, 2026-12-08** (mot pour mot) : « ce qui change, avant d’installer : A, oui »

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

> **Réponse de l'utilisateur, 2026-12-08** (mot pour mot) : « la taille de l’APK : A, un APK de 34 Mo pour tous — Certain utilisateur ont de vieux téléphone, fait vérifier les versions avant toute installation »

## Nouvelles questions (2026-12-08, après vos réponses)

Les textes qui annoncent une mise à jour, et ceux des autres écrans de la mise à jour, sont récrits comme vous l'avez
demandé : courts, simples, un émoji devant (images 20 à 26 et 34 à 37 ; avant : 15, 01, 18 et 17, 38, 12, 13, 11, 04,
07, 09 et 10 ; la page « Nouveautés » avant / après côte à côte : image 33). Et avant de proposer une version, ToolMap
vérifie qu'elle va sur le téléphone : version d'Android et processeur.

Les écrans d'Android (volet des notifications, écran d'accueil, fenêtre d'Android) sont dessinés : ce sont des
schémas, pas des captures, et c'est écrit sur l'image.

**8. Les nouveaux textes**
- **A (recommandé) : comme sur les images 20 à 26 et 34 à 37.**
- B : à reprendre : dites ce qui ne va pas.

Les émojis choisis datent de 2015 ou d'avant (vérifié dans la liste d'Unicode) : un téléphone en Android 8 les affiche.

Images : 20-nouveautes-apres, 21-bandeau-offre-apres, 22-mises-a-jour-apres, 23-notification-prete-apres,
24-notification-a-jour-apres, 25-bandeau-installee-apres, 26-installer-maintenant-apres, 33-nouveautes-avant-apres,
34-autorisation-apres, 35-coupure-apres, 36-attente-reseau-apres, 37-installation-apres.

> **Réponse de l'utilisateur, 2026-12-09** (mot pour mot) : « les nouveaux textes avec émojis : b, à reprendre — Le format est bon, les icons seront à me faire validé avant release »

Lecture de la session maître (2026-12-09) : le format des textes est retenu ; les émojis (« icons ») seront montrés à
l'utilisateur pour validation avant la release ; pas de nouvel aperçu maintenant. D'où la tâche P41.18.11
(`rapport.md` § 7) et l'essai R76 de `docs/RECETTE.md`.

**9. Un téléphone trop ancien pour la nouvelle version**

ToolMap ne la télécharge pas et garde la version installée, qui marche toujours.
- **A (recommandé) : il le dit une fois par un bandeau sur la carte** (image 27), puis dans « Mises à jour » (image 28).
- B : seulement dans « Mises à jour » (image 28), rien sur la carte.

Dans « Mises à jour », pas de bouton « Mettre à jour » : « Rechercher », comme quand aucune version n'est proposée.
Aujourd'hui, la version y serait proposée quand même (image 17).

Une version que ToolMap ne peut pas vérifier n'est pas proposée : rien ne se télécharge sans vérification. Si Android
refuse quand même une version (une règle que ToolMap ne connaît pas encore : c'est rare), ToolMap le dit simplement
(image 29) et ne la propose plus, au lieu du message d'aujourd'hui sur la clé de signature, faux dans ce cas
(image 39).

Images : 27-ancien-telephone-bandeau, 28-ancien-telephone-mises-a-jour, 29-refusee-par-android ; aujourd'hui :
17-actuel-mises-a-jour, 39-actuel-installation-refusee.

> **Réponse de l'utilisateur, 2026-12-09** (mot pour mot) : « un téléphone trop ancien : a, un bandeau, une fois — Et envoie un ticket sur github avec le modèle et sa version qui échoue afin que nous ayons un suivi des échecs »

Lecture de la session maître (2026-12-09) : en plus du bandeau, ToolMap ouvre un ticket GitHub à chaque échec (version
qui ne convient pas au téléphone, ou installation refusée par Android), avec le modèle du téléphone et la version qui
échoue, pour suivre les échecs ; conçu avec `docs/specs/problems.md` (même chemin que les rapports automatiques, rien
de privé). Conception : spec § 3.10 ; tâche P41.18.12 (`rapport.md` § 7).

Précision de la session maître (2026-12-09, contre-essai de la 8ᵉ version) : chaque échec est suivi dans GitHub, un
ticket par cause, une ligne par téléphone et par version (dans le commentaire que chaque passage du workflow ajoute :
formulation corrigée au 9ᵉ contre-essai) ; ce regroupement est gardé, c'est un outil de suivi que l'utilisateur suit
dans GitHub (spec § 3.10).

**10. « Partager l'app » sur ce téléphone**

Le QR code et le lien donnent toujours la dernière version. La page dit maintenant pour quels téléphones elle est
(image 30 ; la page d'aujourd'hui est celle de l'aperçu « Partager l'app » validé le 19 novembre,
`docs/previews/partager-app/img/03-A-page.png`). Le titre de la barre est à 56 dp du bord dans les images 30 à 32,
comme ToolMap le dessine aujourd'hui ; l'aperçu validé le mettait à 68.
- **A (recommandé) : en plus, « Envoyer ma version »** (image 31) : le fichier de l'app installée, par Quick Share ou
  Bluetooth, même sans réseau, pour un ami au téléphone aussi ancien. GitHub ne garde que les deux dernières versions :
  sans ce bouton, la version de ce téléphone disparaît vite.
- B : seulement la ligne qui dit pour quels téléphones est la version (image 32).

Images : 30-partager-app (téléphone récent), 31-partager-ancien-A, 32-partager-ancien-B.

> **Réponse de l'utilisateur, 2026-12-09** (mot pour mot) : « « Partager l’app », téléphone ancien : a, en plus, « Envoyer ma version » »

## Questions nouvelles (2026-12-09)

**11. Un nom nouveau de la nouvelle version, déjà pris par une autre application**

Cas rare : la nouvelle version de ToolMap déclare un nom interne nouveau (Android veut que chacun ne soit tenu que par
une seule application) qu'une autre application du téléphone tient déjà ; les noms que ToolMap a déjà ne peuvent pas
être pris par une application installée après lui. Android refuse alors d'installer la nouvelle version ; la version
installée marche toujours. Aujourd'hui, ToolMap montre « Installation refusée » (image 39) : elle parle d'une autre clé
de signature et conseille de désinstaller ToolMap. Ici, ce conseil serait faux : ToolMap désinstallé, la nouvelle
version serait refusée de même tant que l'autre application est là, et le téléphone n'aurait plus ToolMap.
« Installation refusée » reste pour une vraie autre clé de signature (les autres cas : question 11 bis).
- **A (recommandé) : « Pas pour ce téléphone »** (image 29), la fenêtre retenue pour un téléphone trop ancien
  (réponse 9) : la version n'est plus proposée ni retéléchargée, et le point rouge de « Menu » s'éteint ; celle
  installée marche toujours. La version suivante sera proposée, retéléchargée (34 Mo) et refusée de même tant que
  l'autre application tient ce nom.
- B : « Téléchargement interrompu » (image 02) : la fenêtre dit « Téléchargement interrompu. Vérifiez la connexion, puis
  réessayez. » Là aussi la cause dite est fausse, et la fenêtre invite à réessayer : la version reste proposée, le point
  rouge de « Menu » aussi, et chaque nouvel essai retélécharge 34 Mo pour être refusé de même.

Dans les deux cas, l'échec est suivi dans GitHub comme les autres (réponse 9), sans le nom de l'autre application.

Images : A 29-refusee-par-android ; B 02-actuel-coupure ; aujourd'hui 39-actuel-installation-refusee. Les mêmes, titrées
pour cette question : 40-question-11-A et 41-question-11-B.

> **Réponse de l'utilisateur, 2026-12-12** (mot pour mot) : « nom déjà pris par une application : a, « Pas pour ce téléphone » »

**11 bis. Les autres refus d'Android du même genre**

Android range sous le même refus que l'autre clé de signature quatre autres cas, très rares. D'après le code d'Android,
aucun ne peut arriver à une mise à jour de ToolMap ; s'il arrivait quand même, un nouvel essai serait refusé de même :

| Cas | Pourquoi ToolMap ne devrait pas le rencontrer | Un nouvel essai |
|---|---|---|
| Une application de ce nom est déjà là | Android ne le dit que pour une application qui a changé de nom ; ToolMap n'en a jamais changé, et une mise à jour remplace toujours la version installée | retélécharge 34 Mo, refusé de même |
| La même application en double | plusieurs applications installées ensemble, une bibliothèque partagée, un module du système : rien de cela pour ToolMap | retélécharge 34 Mo, refusé de même |
| Une identité partagée avec d'autres applications | ToolMap ne partage pas la sienne | retélécharge 34 Mo, refusé de même |
| L'ancienne version ne peut pas être retirée | une application intégrée au téléphone par son fabricant ; ToolMap est installé par l'utilisateur, et Android garde la version installée pendant l'installation | retélécharge 34 Mo, refusé de même |

Aujourd'hui, ToolMap montre « Installation refusée » (image 39), qui parle d'une autre clé de signature et conseille de
désinstaller ToolMap.
- **A (recommandé) : « Pas pour ce téléphone »** (image 29), comme à la question 11 A : la version n'est plus proposée
  ni retéléchargée, et le point rouge de « Menu » s'éteint ; celle installée marche toujours. Un nouvel essai serait
  refusé de même : mieux vaut ne pas y inviter.
- B : « Téléchargement interrompu » (image 02), la fenêtre des autres échecs, proposée jusqu'ici : « Vérifiez la
  connexion, puis réessayez. » La cause dite est fausse, et chaque nouvel essai retélécharge 34 Mo pour être refusé de
  même.
- C : « Installation refusée », comme aujourd'hui (image 39) : une cause fausse, et un conseil, désinstaller ToolMap,
  qui n'est pas sûr de régler ces cas.

Dans les trois cas, l'échec est suivi dans GitHub comme les autres (réponse 9).

Images : A 29-refusee-par-android ; B 02-actuel-coupure ; C et aujourd'hui 39-actuel-installation-refusee. Les mêmes,
titrées pour cette question : 42-question-11-bis-A et 43-question-11-bis-B.

> **Réponse de l'utilisateur, 2026-12-12** (mot pour mot) : « les autres refus du même genre : a, « Pas pour ce téléphone » »

## Ce que montre chaque image

| Image | Ce qu'elle montre |
|---|---|
| 01-actuel-bandeau | Aujourd'hui : le bandeau de l'offre au lancement, 15 s, et le point rouge sur « Menu » ; 83 Mo. |
| 02-actuel-coupure | Aujourd'hui : « Téléchargement interrompu » ; « Réessayer » repart de zéro. 11 B et 11 bis B (copies titrées : 41 et 43). |
| 03-actuel-autorisation-android | Aujourd'hui : l'écran d'Android « Autorisation requise », la première fois, après les 83 Mo (schéma, pas une capture). |
| 04-autorisation | Proposé : la fenêtre de ToolMap avant le téléchargement, « Autoriser les mises à jour » ; « Ouvrir les réglages » ouvre la page d'Android où activer « Autoriser depuis cette source ». |
| 05-autorisation-donnee-B | 1 B : au retour des réglages, « Autorisation donnée », le téléchargement attend un toucher. |
| 06-telechargement | Le téléchargement, 34 Mo (1 A : il démarre seul au retour des réglages). |
| 07-coupure-A | 2 A : coupure à 21 Mo sur 34 ; la suite (13 Mo) se télécharge dès que le réseau revient. |
| 08-coupure-B | 2 B : coupure ; « Reprendre » continue là où le téléchargement s'est arrêté. |
| 09-attente-reseau-notification | 2 A : la notification pendant l'attente du réseau, avec « Annuler » (schéma du volet d'Android). |
| 10-installation | L'installation sans confirmation d'Android : « ToolMap se ferme quelques secondes ». |
| 11-installer-maintenant-A | 3 A : pendant un enregistrement, « Installer maintenant ? ». |
| 12-a-jour-notification | 4 A : « ToolMap est à jour · Ouvrir », en haut de l'écran d'accueil (schéma). |
| 13-bandeau-installee | 4 A : à la réouverture, le bandeau « ToolMap 0.4.293 installée · Nouveautés ». |
| 14-actuel-nouveautes | Aujourd'hui : les « Nouveautés » de la 0.4.292, texte réel (titres du journal de bord), dans une fenêtre aussi haute que l'écran. |
| 15-nouveautes-A-page | 5 A : les « Nouveautés » en page, par date (les cinq dernières dates). |
| 16-nouveautes-B-fenetre | 5 B : les mêmes phrases dans la fenêtre d'aujourd'hui, aussi haute que l'écran. |
| 17-actuel-mises-a-jour | Aujourd'hui : Menu ▸ Plus ▸ Mises à jour, les deux versions seulement. |
| 18-mises-a-jour-ce-qui-change | 6 A : la même fenêtre avec la taille et « Ce qui change ». |
| 19-tailles | 7 : la taille de l'APK selon l'option, mesurée le 2026-12-08 ; A en vert. |
| 20-nouveautes-apres | 8 : la page « Nouveautés » avec les textes courts et les émojis (avant : image 15). |
| 21-bandeau-offre-apres | 8 : le bandeau de l'offre ; l'émoji remplace l'icône du nuage (avant : image 01). |
| 22-mises-a-jour-apres | 8 : « Mises à jour » et « Ce qui change », la date de la version gardée (avant : images 18 et 17). |
| 23-notification-prete-apres | 8 : la notification « prête » : quand Android doit confirmer (Android 8 à 11, ou une condition de la spec § 3.3 non tenue), ou quand ToolMap n'est pas à l'écran au moment d'installer (installation retenue pendant un enregistrement) ; schéma du volet d'Android (avant : image 38). |
| 24-notification-a-jour-apres | 8 : « ToolMap est à jour » (avant : image 12) ; schéma de l'écran d'accueil. |
| 25-bandeau-installee-apres | 8 : le bandeau à la réouverture (avant : image 13). |
| 26-installer-maintenant-apres | 8 : pendant un enregistrement (avant : image 11). |
| 27-ancien-telephone-bandeau | 9 A : la nouvelle version demande Android 9, le téléphone a Android 8.1 (exemple) : un bandeau, une fois. |
| 28-ancien-telephone-mises-a-jour | 9 : « Mises à jour » sur ce téléphone : « Rechercher » au lieu de « Mettre à jour » (avant : image 17, la version proposée quand même). |
| 29-refusee-par-android | 9 : Android refuse quand même une version vérifiée (rare : une version que ToolMap ne peut pas vérifier n'est pas proposée) ; l'émoji à la place de l'icône ; plus de point rouge sur « Menu » : la version n'est plus proposée (avant : image 39). 11 A et 11 bis A (copies titrées : 40 et 42). |
| 30-partager-app | 10 : « Partager l'app » sur un téléphone récent : pour quels téléphones est la version (avant : `docs/previews/partager-app/img/03-A-page.png`). |
| 31-partager-ancien-A | 10 A : sur le téléphone ancien, « Envoyer ma version », le fichier de l'app pour Android 8 ou plus (avant : la même image 03-A-page de « Partager l'app »). |
| 32-partager-ancien-B | 10 B : sur le téléphone ancien, la ligne seulement (avant : la même image 03-A-page). |
| 33-nouveautes-avant-apres | 8 : la page « Nouveautés » avant (image 15, vue avec vos réponses) et après (image 20), côte à côte ; un montage des deux images, pas un écran de la page. |
| 34-autorisation-apres | 8 : la fenêtre d'autorisation, une seule fois (avant : image 04). |
| 35-coupure-apres | 8 : une coupure de réseau pendant le téléchargement (avant : image 07). |
| 36-attente-reseau-apres | 8 : la notification pendant l'attente du réseau (avant : image 09) ; schéma du volet d'Android. |
| 37-installation-apres | 8 : l'installation, « ToolMap va se fermer pour s'installer. Rouvrez-le ensuite. » (avant : image 10). |
| 38-actuel-notification-prete | Aujourd'hui : la notification « ToolMap 0.4.293 prête à installer » (schéma du volet d'Android). |
| 39-actuel-installation-refusee | Aujourd'hui : « Installation refusée », montrée pour un refus de clé ou d'incompatibilité, donc aussi pour un téléphone trop ancien : elle parle de clé et conseille de désinstaller ; le point rouge reste sur « Menu ». 11 et 11 bis : montrée aujourd'hui aussi pour un conflit de nom et pour les autres conflits ; demain, pour une vraie autre clé seulement (réponses 11 et 11 bis : A). |
| 40-question-11-A | 11, A : copie de l'image 29, titrée pour la question 11 (un nom nouveau de la 0.5.0, déjà pris par une autre application). |
| 41-question-11-B | 11, B : copie de l'image 02, titrée pour la question 11 ; la fenêtre nomme la 0.5.0. |
| 42-question-11-bis-A | 11 bis, A : copie de l'image 29, titrée pour la question 11 bis (les autres refus du même genre). |
| 43-question-11-bis-B | 11 bis, B : copie de l'image 02, titrée pour la question 11 bis ; la fenêtre nomme la 0.5.0. |
