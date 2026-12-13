# Codage P41 : mise à jour, APK léger, documentation

Consigne d'une session cloud de codage, déposée par la session maître le 2026-12-13. L'utilisateur a donné son accord explicite à la session maître, mot pour mot : « Lance le codage de tout les projets qui n'ont en pas. », puis « 1 tu as mon feu vert » (lancer de nouvelles sessions de codage). Il colle lui-même dans cette session la phrase qui t'envoie ici : **cette session est faite pour coder**. Tu modifies `app/`, `core/`, `data/`, `engine/`, `p2p/`, `tools/`, `version.properties` et tes lignes de `docs/`.

## Ta fonction

P41.18, P41.19 et P41.20 : mise à jour intégrée sans accrocs ; APK plus léger ; entretien de la documentation.

- Conception validée : branche `claude/practical-babbage-4ltzo4`.
- Spec : `docs/specs/app-update.md` (et `docs/specs/ui-index.md` pour P41.20) ; aperçus et réponses de l'utilisateur dans `docs/previews/p41-mise-a-jour/` (`questions.md`, `rapport.md`).
- En premier : répare le test instable `MeasureViewModelTest` (« a line is kept as a route or as a track and the tool closes », ligne 144, rouge dans le run 49031320726), cause trouvée, dite dans le rapport.
- Le découpage de l'APK et la mise à jour intégrée changent ce que reçoivent les téléphones : code et teste sur ta branche privée, mais rien ne change dans les releases publiques ni dans la publication de `main` sans le feu vert de l'utilisateur pour cette version-là.
- Versions : 0.4.1100 à 0.4.1199. ADR : ADR-230 à ADR-239.

## Départ

`git fetch origin claude/practical-babbage-4ltzo4`, puis pars de `origin/claude/practical-babbage-4ltzo4` (`git checkout -B <ta branche de session> origin/claude/practical-babbage-4ltzo4`) et pousse sur ta branche de session. Lis d'abord `CLAUDE.md` et suis-le en entier. Ordre des tâches : celui de ta spec (§ « Découpage » ou équivalent) ou de la dernière section de `rapport.md`.

## Règles

1. Fidèle à la spec et aux aperçus validés (étiquettes « Retenu », réponses de `questions.md`). Un écart rendu nécessaire par une contrainte technique : n'avance pas sur ce point, décris-le dans le rapport (aperçu de l'écart et question avec ta recommandation), passe au suivant.
2. Petits pas : une tâche = un commit préfixé par son ID ; `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert avant chaque push ; puis la CI « CI » verte (contrôle sur émulateur compris). Un test rouge ou instable se répare, cause trouvée ; jamais relancé jusqu'au vert, jamais désactivé.
3. Garde `.conception-privee` à la racine : rien n'est publié (ADR-124). Ne fusionne aucune autre branche, ne touche pas à `main`, pas de PR.
4. Version : premier commit de code, `version=0.4.1100` et `sourceHash` vidé dans `version.properties` (décision de la session maître : huit branches codent en même temps, chacune dans sa plage) ; ensuite montée automatique, sans sortir de ta plage.
5. Journal : tes entrées en haut de `docs/JOURNAL.md` ; `docs/PLAN.md` : seulement tes lignes ; ADR dans ta plage.
6. Aucune erreur silencieuse (`Problems`), moteur natif au bit près pour tout calcul par pixel (ADR-119, `EngineParityTest`), regex portables, rien de privé (dépôt public), identité `noreply`, textes en français dans `strings.xml`. Cartes libres seulement dans les captures et les tests (pas de SCAN 25).
7. Tu ne parles pas à l'utilisateur. À chaque étape terminée et CI verte : une section datée dans `docs/previews/p41-mise-a-jour/rapport.md` (ce qui marche, comment c'est vérifié, ce qui reste) et la dernière ligne « Code prêt pour l'essai : <tâches> (<commit>) ». La session maître passe alors ta branche sur l'émulateur du PC et te renvoie les défauts par message. Question qui te bloque : dernière ligne « Question pour l'utilisateur », la question au-dessus ; ne t'arrête pas si d'autres tâches restent à coder.

Commence tout de suite.
