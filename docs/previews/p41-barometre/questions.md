# Questions : baromètre qui annonce la dégradation (P41.3)

> Session cloud `p41-barometre`, 2026-12-08. Aperçus : `index.html` de ce dossier (images dans `img/`, une par
> numéro, refaites le 2026-12-08 sur les captures de l'application 0.4.293, à 411 × 914 dp). Spec :
> `docs/specs/barometer-weather.md`. Rapport : `rapport.md`. Pour chaque question, ma recommandation était la première
> (A).
>
> **Réponses de l'utilisateur du 2026-12-08** (page de choix, transmises par la session maître), écrites mot pour mot
> sous chaque question : A à toutes, et pour Q1 la variante B en option. La spec en fait la conception retenue.
>
> L'histoire des images : départ à 09:00 à 1200 m, bivouac à 2300 m à 16:30, enregistrement arrêté à 17:00, la nuit
> sans GPS ; un front arrive vers 02:30, l'alerte part à 04:25 (−3,2 hPa en 3 h, 1014 hPa) ; à 06:30, au réveil, la
> position allumée donne ± 4 m à 2300 m et le baromètre lit 763,38 hPa, soit 1010 hPa au niveau de la mer, −4,4 hPa
> en 3 h. Les courbes sont simulées. Toutes les valeurs suivent l'unité de Réglages ▸ Unités (hPa, mmHg ou inHg) :
> l'image 06 montre aussi l'écran en mmHg.

## Q1. Le rythme des mesures quand le GPS est éteint

Votre demande : caler les mesures sur le GPS pour la batterie, « sauf si peu énergivore ». Quand le GPS est allumé
(carte qui suit la position, enregistrement, partage, alertes), le baromètre mesure en continu, **sans coût** : le
téléphone est déjà réveillé. La question ne porte que sur les moments où le GPS est éteint, par exemple la nuit au
bivouac. Le capteur ne coûte presque rien (quelques millionièmes d'ampère) ; ce qui coûte, c'est de réveiller le
téléphone. Chiffres estimés, à mesurer sur un vrai téléphone (rapport § 3) :

- **A (recommandé)** : GPS éteint, **une mesure de 2 s toutes les 10 min (téléphone réveillé environ 3 s)**. Environ
  80 mesures la nuit, 3 à 20 mAh (moins de 0,5 % de la batterie), moins de 1 % par jour : c'est le cas « peu
  énergivore », et la seule façon de voir un front arriver la nuit sans enregistrer. Réglage « Mesurer aussi GPS
  éteint », allumé d'office, qu'on peut éteindre ; la veille s'arrête d'elle-même quand ToolMap n'a pas été ouvert
  depuis 48 h. Autre cadence possible, à dire avec la réponse : toutes les 15 ou 30 min (deux ou trois fois moins de
  réveils, l'alerte arrive 5 à 15 min plus tard).
- **B** : calé strictement sur le GPS : aucune mesure GPS éteint, aucun coût ; au bivouac sans enregistrement, ni
  courbe ni alerte de la nuit.
- **C** : veille seulement sur demande (« Surveiller la pression cette nuit », pour 24 h) : le coût de A pendant la
  surveillance, rien le reste du temps ; il faut y penser chaque soir.
- **D** : un service qui tient le processeur réveillé toute la nuit : environ 680 mAh la nuit (15 % de la batterie).
  Déconseillé.

Images : **14** (le rythme des mesures et son coût, une journée de l'histoire), **12** (le réglage « Mesurer aussi GPS
éteint », 2e téléphone).

> **Réponse de l'utilisateur, 2026-12-08** : « le rythme des mesures GPS éteint : A, une mesure toutes les 10 min — Avec
> option B »
>
> Ce que ça donne : A d'office, une mesure toutes les 10 min. Le réglage « Mesurer aussi GPS éteint » de A, allumé
> d'office, donne déjà B quand on l'éteint : aucune mesure GPS éteint, aucun réveil du téléphone, le baromètre ne
> mesure plus que GPS allumé. Pas de réglage de plus (spec § 7.3 et § 9.5 ; image 12, 3e téléphone).

## Q2. Le seuil d'alerte par défaut

Il reste réglable de 2 à 6 hPa par demi-hectopascal dans Réglages ▸ Alertes (en mmHg, l'étiquette dit « 2,3 mmHg en
3 h (3 hPa) »). Chiffres de la simulation (100 nuits ou randonnées par cas, rapport § 4) :

- **A (recommandé)** : **3 hPa en 3 h**. Au bivouac, un front de 6 hPa en 4 h est vu 99 fois sur 99, 5 min après un
  baromètre parfait ; aucune fausse alerte par temps stable ; en marchant, 0 à 3 fausses alertes pour 100 randonnées
  selon la justesse du relief et du GPS.
- **B** : **4 hPa en 3 h**, le seuil de l'« alarme orage » des montres Suunto : aucune fausse alerte dans les cas
  simulés, mais le même front ne déclenche l'alerte qu'environ 6 fois sur 10 (un baromètre parfait aussi : 63 sur 100).
- **C** : **2 hPa en 3 h** : plus tôt, mais l'alerte part aussi par temps ordinaire (environ 3 nuits « stables » sur
  10 : une vraie baisse de 2 hPa, sans dégradation), et 16 fausses alertes pour 100 randonnées quand le relief et le GPS
  sont médiocres.

Image : **12** (le curseur « Baisse qui déclenche l'alerte », 2e téléphone).

> **Réponse de l'utilisateur, 2026-12-08** : « le seuil d’alerte : A, 3 hPa en 3 h »

## Q3. Où voir la pression au quotidien

- **A (recommandé)** : une ligne « Pression · 1010 hPa » dans le panneau Positionnement, sous « Caler l'altitude… »
  (le panneau monte d'une ligne), avec la tendance dessous : en rouge pendant une alerte, en gris sinon ; un appui ouvre
  l'écran « Baromètre ». La boîte GPS garde la pression **mesurée** (763,38 hPa). Image **01** (actuel, proposé, thème
  sombre).
- **B** : A, et en plus une boîte « 1010 hPa −4,4 en 3 h » sur la carte, sous la boîte GPS, faite comme sa ligne du
  baromètre ; position éteinte, elle prend la place de la boîte GPS. Toujours visible, mais une boîte de plus, et deux
  pressions qui se suivent quand la boîte GPS est ouverte. Images **03** (boîte GPS fermée, ouverte, position éteinte)
  et **04** (thème sombre) ; l'état actuel : **02**.
- **C** : rien dans le panneau ; le baromètre dans le Menu, où la rangée de quatre tuiles (Masquer, Verrouiller,
  Imprimer, Mesurer) est pleine : **C1** une tuile « Baromètre » sur une 2e rangée (le Menu monte de 84 dp ; l'écran
  en deux appuis), ou **C2** une ligne « Baromètre » en tête de « Plus », avec la pression et la tendance (le Menu ne
  change pas ; « Plus » se replie à chaque ouverture du Menu : la pression en deux appuis, l'écran en trois). Entre
  les deux, **C2**, si C est choisi : le Menu garde sa taille et sa rangée de tuiles, et la ligne donne la pression et
  la tendance sans ouvrir l'écran. Dans les deux cas, rien ne montre la pression sans y penser. Image **05** (le Menu
  et « Plus », actuels et proposés).

> **Réponse de l'utilisateur, 2026-12-08** : « où voir la pression : A, ligne dans le panneau Positionnement »

## Q4. L'écran « Baromètre »

- **A (recommandé)** : la pression et sa tendance en grand ; la courbe des 24 h d'une seule couleur, les 3 dernières
  heures en bande rose, une cloche à l'heure de l'alerte (04:25) ; un appui sur la courbe donne l'heure et la valeur ;
  dessous, « Dernière mesure », « Pression mesurée » et « Seuil d'alerte ». Image **06** (thème clair, thème sombre,
  mmHg).
- **B** : la même, avec en plus la courbe colorée selon la tendance (stable, en baisse, baisse rapide) et une bande
  dessous qui dit quand on marchait, quand on était au repos (la mesure la plus sûre) et quand on bougeait sans
  position ; les trois lignes, la cloche et la note restent, la courbe perd 20 dp. Plus complète, plus chargée.
  Image **07** (le doigt posé sur la courbe à 05:30).
- **C** : pas d'écran à part : une petite courbe des 24 h dans le panneau Positionnement. Un geste de moins, mais ni
  « 3 jours » ni valeur au doigt ; le panneau monte de 168 dp et couvre la boîte GPS ouverte. Image **08**.

> **Réponse de l'utilisateur, 2026-12-08** : « l’écran Baromètre : A, écran simple »

## Q5. L'alerte pendant la marche

En marchant, la pression change surtout avec l'altitude ; ToolMap la corrige par le relief des cartes et par le GPS.
Les montres de montagne, elles, n'alertent qu'à l'arrêt.

- **A (recommandé)** : le même seuil en marchant qu'au repos. Simulation : un front qui arrive pendant la marche est vu
  100 fois sur 100, 35 min (médiane) après un baromètre parfait ; 0 à 3 fausses alertes pour 100 randonnées.
- **B** : plus prudente en marchant : 1 hPa de plus que le seuil tant qu'on n'a pas été au repos les deux tiers des
  3 h. Aucune fausse alerte, mais le front n'est vu que 97 à 98 fois sur 100, 70 à 75 min après.
- **C** : à l'arrêt seulement, comme les montres : aucune fausse alerte, mais rien pendant la marche ; l'alerte ne
  vient qu'après près de 3 h de repos.

Pas d'image : la règle ne change pas les écrans (chiffres : spec § 6.4).

> **Réponse de l'utilisateur, 2026-12-08** : « l’alerte pendant la marche : A, même seuil en marchant »

## Q6. L'alerte la nuit : son et vibration

Dans tous les cas, la notification dit « Pression en baisse rapide », « −3,2 hPa en 3 h (1014 hPa) », avec « Voir la
courbe » ; Android 16 y montre l'icône de ToolMap ; la nuit elle est seule (aucun service ne tourne), pendant un
enregistrement elle est rangée avec « ToolMap est actif en arrière-plan ». ToolMap ouvert, la même alerte paraît aussi
en bandeau sur la carte (« Compris »), comme les alertes de suivi.

- **A (recommandé)** : comme les autres alertes de ToolMap : son et vibration selon Réglages ▸ Alertes (« Vibration »,
  « Son »), et le mode « Ne pas déranger » du téléphone respecté. Une seule alerte par épisode de baisse. Images **10**
  (écran verrouillé à 04:25 ; notification regroupée) et **11** (le bandeau).
- **B** : silencieuse de 22:00 à 07:00 : la notification attend sur l'écran verrouillé, sans réveiller.
- **C** : toujours silencieuse.

> **Réponse de l'utilisateur, 2026-12-08** : « le son de l’alerte la nuit : A, comme les autres alertes »

## Q7. L'alerte allumée d'office

- **A (recommandé)** : oui, sur un téléphone qui a un baromètre (coût : moins de 1 % de batterie par jour avec la
  veille de Q1 A). Image **12**, 2e téléphone. Un téléphone sans baromètre montre la ligne grisée de l'image **13**.
- **B** : non : éteinte tant qu'on ne l'allume pas dans Réglages ▸ Alertes ; le seuil et « Mesurer aussi GPS éteint »
  ne se montrent qu'une fois l'alerte allumée. La ligne « Pression » et la courbe restent, remplie quand le GPS est
  allumé (sans coût), mais rien n'est mesuré GPS éteint. Image **12**, 3e téléphone (dans la version de cette page
  qui a servi au choix ; ce 3e téléphone montre désormais l'option B de Q1).

> **Réponse de l'utilisateur, 2026-12-08** : « l’alerte allumée d’office : A, allumée d’office »

## Q8. La durée de l'historique

- **A (recommandé)** : 72 h gardées (un fichier de 14 Ko), la courbe des 24 h et « 3 jours » d'un appui (boutons
  « 24 h | 3 jours »). Image **09**, à gauche (« 3 jours » choisi) ; les boutons sont aussi sur les images 06 et 07.
- **B** : 24 h seulement, sans les boutons ; le titre « Dernières 24 h » les remplace. Image **09**, à droite.

> **Réponse de l'utilisateur, 2026-12-08** : « la durée de l’historique : A, 72 h avec « 3 jours » »

## Q9. La ligne grisée d'un téléphone sans baromètre, en sombre et en clair (2026-12-14)

Sur un téléphone sans baromètre, Réglages ▸ Alertes montre « Alerte de chute de pression » grisée, avec la raison
« Ce téléphone n'a pas de baromètre » (aperçu 13, validé). Toute la ligne est à 38 % d'opacité, l'aspect « inactif »
de Material 3 : l'explication tombe à 2,3:1 de contraste, en clair comme en sombre, sous le minimum AA (4,5:1) des
règles de la refonte. Image **15** et page `sombre.html` (rendus de l'application, clair à police normale, sombre à
police 1,3) :

- **A** : rien ne change, toute la ligne à 38 % (ce qui est codé, fidèle à l'aperçu 13). Permis pour une commande
  inactive, mais la raison se lit mal, au soleil comme de nuit.
- **B (recommandé)** : titre, icône et interrupteur restent grisés ; l'explication passe en couleur normale (6,5:1
  en clair, 8,0:1 en sombre). La ligne garde l'air inactif et dit lisiblement pourquoi.
- **C** : seul l'interrupteur est grisé ; titre, icône et explication en couleurs normales. Le plus lisible, mais la
  ligne ressemble à un réglage actif.

> **Réponse de l'utilisateur, 2026-12-14** : « Baromètre 9. ligne grisée sans baromètre : c, interrupteur seul grisé »
