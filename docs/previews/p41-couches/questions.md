# P41.12 et P41.13 — Réseau mobile et zones de quiétude de la faune : questions

Conception du 2026-12-08 (session cloud `p41-couches`), reprise le 2026-12-09 sur vos réponses aux questions 1 à 15
et aux licences des cartes (question 16), transmises mot pour mot par la session principale. **Trois questions
nouvelles**, nées de vos notes 8 et 9, sont en tête ; vos réponses, et ce qui en a été fait, suivent.

Aperçus : `index.html` (à ouvrir dans un navigateur) et `img/` (un PNG par écran proposé). Chaque écran part d'une
capture réelle de l'application (`docs/previews/p41-captures`, émulateur 1080 × 2400). **Aucune image ne montre plus
le SCAN 25** ni une autre carte de la clé `ign_scan_ws` : les fonds sont OpenStreetMap (Chamonix, L'Alpe d'Huez) et
« Rando Hiver » sur OpenStreetMap au Tour (IGN Pentes, SnowBase Map, pistes, traces de ski). Le réseau est calculé
pour de vrai (antennes de l'ANFR, relief) ; l'ombre du soleil et le risque d'avalanche sont calculés sur le même
relief, avec les couleurs et le bulletin d'exemple des sessions p41-relief et p41-pente-zone ; les zones de quiétude,
l'itinéraire et les membres du groupe sont inventés. Sous chaque image, en italique, la source de la carte et des
données. Spec : `docs/specs/calques-donnees.md` ; sources, mesures et tâches : `rapport.md` (§ 15 pour cette reprise).

Pour chaque question, la réponse **A** est ma recommandation. Répondre par exemple « 17 A, 18 A, 19 B », ou « tout
comme recommandé » ; une réponse libre est possible.

## À répondre : questions 17 à 19

### 17. L'heure de l'ombre du relief dans le favori « Couverture »

Images : `img/16-ombre-A.png` (à 13:55), `img/16-ombre-A-nuit.png`, `img/16-ombre-B.png` ; à 13:00 :
`img/15-legende.png`.

Le calque « Ombre du soleil » de la session relief montre l'ombre à une heure donnée ; dans l'outil « Soleil et vue »,
c'est l'heure de son curseur. Dans le favori « Couverture », l'outil fermé, laquelle ?
- **A (recommandé ; la proposition de la session relief, sa spec § 13)** : **maintenant**, à la date et à l'heure du
  téléphone, recalculée au pas de 5 minutes tant que la carte est à l'écran ; l'entrée de la légende dit l'heure
  (« Ombre du relief à 13:55 »). La nuit, rien sur la carte et « Soleil couché » dans la légende. Outil ouvert, c'est
  le même calque, à l'heure du curseur ; il revient à maintenant quand l'outil se ferme. Le visible depuis un point
  n'entre pas dans le favori : il dépend d'un point.
- **B** : l'heure choisie dans l'outil reste après sa fermeture, pour préparer une sortie (la veille au soir,
  l'ombre de demain 10:00) ; la légende dit l'heure et le jour, et **« Maintenant »** revient à l'ombre de l'heure
  qu'il est. Risque : oublier que l'ombre affichée n'est pas celle de maintenant.

### 18. Deux « Couverture » : l'interrupteur du panneau « Hors ligne… »

Images : aujourd'hui, `../p41-captures/hors-ligne-clair.jpg` ; proposé, `img/17-hors-ligne-zones-enregistrees.png`.

Le panneau « Hors ligne… » a déjà un interrupteur « Couverture » (« Ce qui est stocké, sur la carte ») qui montre les
zones enregistrées. Avec le favori « Couverture » de votre note 8, le même mot dirait deux choses à deux gestes
d'écart.
- **A (recommandé)** : l'interrupteur devient « Zones enregistrées » (l'aide de l'application le dit déjà :
  « Couverture, montre sur la carte les zones enregistrées ») ; son sous-titre ne change pas.
- **B** : garder les deux « Couverture » (non dessiné).

### 19. Le bandeau du risque d'avalanche à côté de la pastille « Légende »

Images : `img/18-bandeau-A.png`, `img/18-bandeau-B.png` ; la légende : `img/15-legende.png`.

La couche « Risque d'avalanche » de la session p41-pente-zone a sa légende dans un bandeau sous les boîtes (niveaux du
jour, source, action « Bulletin ») ; sa spec laisse à cette session-ci ce que devient la pastille à côté de lui. Votre
note 9 demande une seule pastille pour la légende de toutes les couches.
- **A (recommandé)** : quand la pastille « Légende » est là, le bandeau ne se montre pas ; ses lignes et « Bulletin »
  sont dans la section « Risque d'avalanche » de la légende, qu'un appui sur la pastille ouvre. Quand le risque
  d'avalanche est le seul calque de données à l'écran (par exemple ajouté à « Rando Hiver »), il garde son bandeau,
  sans pastille, comme dans les aperçus de sa session.
- **B** : le bandeau reste sous la pastille : les niveaux du jour se lisent sans appui, mais il cache 127 dp du haut
  de la carte, et le risque se lit à deux endroits.

## Vos réponses du 2026-12-09 (questions 1 à 16)

Chaque réponse est citée mot pour mot, telle que la session principale l'a transmise ; puis ce qui est fait et les
images à voir (dans `img/`). Les variantes écartées sont retirées des aperçus et de la spec ; elles restent dans
l'historique du dépôt. Détail image par image : `rapport.md` § 15.

1. **Un ou deux calques de réseau** : « a, un calque, deux modes ». Un seul calque « Réseau mobile » ; la ligne
   « Réseau affiché » de sa fiche ouvre le choix du mode : **Auto** d'office (réponse 14), Calculé ou Carte ARCEP.
   Images `02-cartes-disponibles-A`, `04-fiche-reseau-A`, `04-reseau-affiche`, `04-reseau-affiche-arcep` ; retirée :
   `02-cartes-disponibles-B`.
2. **Couleurs du réseau sur la carte** : « a, bleus et hachures rouges ». Images `03-reseau-carte-A-osm` et
   `03-reseau-carte-A-osm-sombre` (Chamonix, où tout est « bon ») et, nouvelle, `03-reseau-carte-A-montagne`
   (« Rando Hiver » sur OpenStreetMap au Tour : les quatre classes) ; retirées : `03-reseau-carte-A`, `-B`, `-C` et
   `03-reseau-sans-legende` (SCAN 25).
3. **Quel opérateur afficher d'office** : « a, celui de la carte SIM ». Image `04-reseau-operateur`, refaite sur
   OpenStreetMap.
4. **Zones de quiétude hors période** : « a, contour gris pointillé ». Image `07-quietude-carte-A`, refaite sur
   OpenStreetMap à Chamonix ; retirées : `07-quietude-carte-B`, `-C`.
5. **Mois des zones de quiétude** : « a, mois en cours, réglable ». Images `08-zones-affichees` et
   `08-fiche-calque-quietude`, refaites.
6. **Itinéraire qui traverse une zone** : « a, alerte avec « Éviter » ». Images `09-itineraire-A` et
   `09-itineraire-A-evite` ; retirées : `09-itineraire-B`, `-C`. Elles gardent les deux pastilles d'avant la
   réponse 9 : les refaire demande une capture de l'éditeur d'itinéraire avec BRouter (rapport § 15.4).
7. **Réseau hors des zones enregistrées** : « a, à la demande, avec le poids ». Images `04-fiche-reseau-calculer-ici`,
   `05-point-central-pas-calcule`, `04-reseau-affiche-arcep`, `10-enregistrer-zone-A` et `-sombre` ; poids
   recalculés sur les nouveaux fonds (rapport § 15.1).
8. **Où ajouter les deux calques** : « a, groupe « Données ouvertes » — Crée moi un nouveau groupe de carte en favorie
   en plus de été et hiver, et nomme le couverture, il prendra en compte tout les nouveautés mis en place ». Le groupe
   « Données ouvertes » de « Cartes disponibles ▸ Calques » (images `02-cartes-disponibles-A` et `-sombre`), et un
   **troisième favori fourni, « Couverture »** : OpenStreetMap, le réseau mobile, le risque d'avalanche, les zones de
   quiétude et l'ombre du soleil, avec leurs réglages et leurs conditions d'affichage (images
   `14-favori-couverture-liste`, `14-favori-couverture-carte` et `-sombre` ; tableau de son contenu sur la page ;
   spec § 3.7). L'ombre est au-dessus de tout (votre réponse « b, tout au-dessus » à la session relief), les zones de
   quiétude au-dessus du risque d'avalanche. L'ADR-069 n'admet que deux favoris fournis : un ADR nouveau est à écrire
   (rapport § 15.3). D'ici viennent les questions 17 et 18.
9. **Pastille de légende sur la carte** : « a, une pastille sous les boîtes — nous avons plusieurs carte, couverture
   réseau, risque avalanche, ombre soleil, wone quiétude, donc 1 pastile nommé "légende" qui ouvre la légende de
   toute les couverture ». Une seule pastille « Légende » sous les boîtes, sur toutes les cartes sauf les deux images
   09 ; un appui ouvre le panneau « Légende » : une section par calque de données affiché, dans l'ordre de la pile,
   avec les couleurs et les mots des specs du relief (§ 13) et de la pente (§ 5.12) (images `15-legende` et `-sombre` ;
   spec § 3.6). D'ici vient la question 19.
10. **Réseau le plus proche** : « b, la ligne du réseau seule — cliquable pour plus d'option comme réseau le plus
    proche ». La ligne du réseau au point central, avec ▾ ; un appui ouvre ses options : « Réseau le plus proche »,
    « Tous les opérateurs ici », « Réseau affiché… » (images `05-point-central-ligne` et `05-point-central-options`) ;
    retirées : `05-point-central-A`, `-B`.
11. **Membre silencieux sans réseau** : « a, dire « sans réseau » ». Image `11-membre-sans-reseau` ; retirée :
    `11-membre-sans-reseau-B`.
12. **Alerte à l'entrée d'une zone** : « a, option, éteinte d'office ». L'option du panneau « Zones affichées » (image
    `08-zones-affichees`) ; le texte du bandeau d'alerte est dans la spec (§ 5.4). L'image du bandeau,
    `12-alerte-entree`, était sur le SCAN 25 : retirée ; la page montre le bandeau réel de l'application, son modèle
    (capture `alerte-bandeau.jpg`), et une capture pour la refaire est demandée (rapport § 15.4).
13. **Source des données du réseau** : « a, GitHub prépare les données ». Images `13-calage-arcep` et
    `04-reseau-affiche-arcep` ; spec § 2.1.
14. **Mode du réseau à l'ajout** : « a, ARCEP si enregistrée, sinon calcul ». Le mode **« Auto »**, d'office : la
    carte de l'ARCEP là où elle est enregistrée, le calcul ailleurs ; la fiche dit lequel est dessiné (« Auto ·
    calculé ici »). Images `04-reseau-affiche`, `04-fiche-reseau-A`, `13-calage-arcep`, `13-calage-calcul`,
    `13-calage-accord`.
15. **Accord ou licence de Biodiv'Sports** : « b, publier en citant la source » ; et la consigne de la session
    principale : sans demander d'accord, écrire dans la spec le crédit exact et où il s'affiche. Fait : spec § 5.5
    (crédits de la carte, fiche du calque, panneau « Zones affichées », légende, fiche d'une zone, « Plus ▸
    Détails », impression, « Aide et à propos ») ; images `08-fiche-zone`, `08-fiche-zone-menu`,
    `08-zones-affichees`, `15-legende`.
16. **Les images au SCAN 25** (licences des cartes, réponse pour toutes les conceptions) : « 1. les images avec le
    SCAN 25 : a, retirer, refaire sur cartes libres ». Des 18 PNG au SCAN 25, 9 sont refaites sur des cartes libres et
    9 retirées ; les 5 fonds composés d'`assets/` qui le montraient sont retirés (liste : rapport § 15.2). Les deux
    autres points : « 2. le SCAN 25 dans l'application : pas de choix — les clés sont ouvert depuis 2025, revérifie »
    (la session principale le revérifie elle-même ; rapport § 15.5) ; « 3. OpenSnowMap : pas de choix — ne change
    rien » (SnowBase Map et Pistes Layer restent, dans les images de « Rando Hiver » comme dans l'application).
