# Codage P41 : mode nuit rouge et tuto guidé

Consigne d'une session cloud de codage, déposée par la session maître le 2026-12-13. L'utilisateur a donné son accord explicite à la session maître, mot pour mot : « Lance le codage de tout les projets qui n'ont en pas. », puis « 1 tu as mon feu vert » (lancer de nouvelles sessions de codage). Il colle lui-même dans cette session la phrase qui t'envoie ici : **cette session est faite pour coder**. Tu modifies `app/`, `core/`, `data/`, `engine/`, `p2p/`, `tools/`, `version.properties` et tes lignes de `docs/`.

## Ta fonction

P41.16 et P41.17 : mode nuit rouge ; premier lancement guidé (tuto des six grandes fonctions et « Guide des fonctions »).

- Conception validée : branche `claude/wonderful-sagan-hkhxqz`.
- Spec : `docs/specs/red-night-mode.md` et `docs/specs/first-launch.md` ; aperçus et réponses de l'utilisateur dans `docs/previews/p41-interface/` (`questions.md`, `rapport.md`).
- Le mode nuit rouge touche beaucoup d'écrans : un filtre global plutôt que des retouches écran par écran si la spec le permet, pour limiter les conflits avec les autres branches. Illustrations du tuto : cartes libres seulement.
- Versions : 0.4.1000 à 0.4.1099. ADR : ADR-220 à ADR-229.

## Départ

`git fetch origin claude/wonderful-sagan-hkhxqz`, puis pars de `origin/claude/wonderful-sagan-hkhxqz` (`git checkout -B <ta branche de session> origin/claude/wonderful-sagan-hkhxqz`) et pousse sur ta branche de session. Lis d'abord `CLAUDE.md` et suis-le en entier. Ordre des tâches : celui de ta spec (§ « Découpage » ou équivalent) ou de la dernière section de `rapport.md`.

## Règles

1. Fidèle à la spec et aux aperçus validés (étiquettes « Retenu », réponses de `questions.md`). Un écart rendu nécessaire par une contrainte technique : n'avance pas sur ce point, décris-le dans le rapport (aperçu de l'écart et question avec ta recommandation), passe au suivant.
2. Petits pas : une tâche = un commit préfixé par son ID ; `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert avant chaque push ; puis la CI « CI » verte (contrôle sur émulateur compris). Un test rouge ou instable se répare, cause trouvée ; jamais relancé jusqu'au vert, jamais désactivé.
3. Garde `.conception-privee` à la racine : rien n'est publié (ADR-124). Ne fusionne aucune autre branche, ne touche pas à `main`, pas de PR.
4. Version : premier commit de code, `version=0.4.1000` et `sourceHash` vidé dans `version.properties` (décision de la session maître : huit branches codent en même temps, chacune dans sa plage) ; ensuite montée automatique, sans sortir de ta plage.
5. Journal : tes entrées en haut de `docs/JOURNAL.md` ; `docs/PLAN.md` : seulement tes lignes ; ADR dans ta plage.
6. Aucune erreur silencieuse (`Problems`), moteur natif au bit près pour tout calcul par pixel (ADR-119, `EngineParityTest`), regex portables, rien de privé (dépôt public), identité `noreply`, textes en français dans `strings.xml`. Cartes libres seulement dans les captures et les tests (pas de SCAN 25).
7. Tu ne parles pas à l'utilisateur. À chaque étape terminée et CI verte : une section datée dans `docs/previews/p41-interface/rapport.md` (ce qui marche, comment c'est vérifié, ce qui reste) et la dernière ligne « Code prêt pour l'essai : <tâches> (<commit>) ». La session maître passe alors ta branche sur l'émulateur du PC et te renvoie les défauts par message. Question qui te bloque : dernière ligne « Question pour l'utilisateur », la question au-dessus ; ne t'arrête pas si d'autres tâches restent à coder.

Commence tout de suite.
