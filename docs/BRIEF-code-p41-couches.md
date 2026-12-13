# Codage P41 : couverture mobile et zones de quiétude

Consigne d'une session cloud de codage, déposée par la session maître le 2026-12-13. L'utilisateur a donné son accord explicite à la session maître, mot pour mot : « Lance le codage de tout les projets qui n'ont en pas. », puis « 1 tu as mon feu vert » (lancer de nouvelles sessions de codage). Il colle lui-même dans cette session la phrase qui t'envoie ici : **cette session est faite pour coder**. Tu modifies `app/`, `core/`, `data/`, `engine/`, `p2p/`, `tools/`, `version.properties` et tes lignes de `docs/`.

## Ta fonction

P41.12 et P41.13 : couverture mobile hors ligne ; zones de quiétude de la faune.

- Conception validée : branche `claude/zealous-johnson-lidpin`.
- Spec : `docs/specs/calques-donnees.md` ; aperçus et réponses de l'utilisateur dans `docs/previews/p41-couches/` (`questions.md`, `rapport.md`).
- Avant le code : écris l'ADR du 3e favori fourni (il remplace l'ADR-069) et confirme les crédits courts « Météo-France » et « Mapzen » d'après leurs licences. Les deux captures du § 15.4 ont été prises par la session maître sur l'émulateur du PC : elle te les décrira par message (la 2e montre le bandeau « Hors de la trace » faute d'entrée de zone dans l'application).
- Versions : 0.4.500 à 0.4.599. ADR : ADR-170 à ADR-179.

## Départ

`git fetch origin claude/zealous-johnson-lidpin`, puis pars de `origin/claude/zealous-johnson-lidpin` (`git checkout -B <ta branche de session> origin/claude/zealous-johnson-lidpin`) et pousse sur ta branche de session. Lis d'abord `CLAUDE.md` et suis-le en entier. Ordre des tâches : celui de ta spec (§ « Découpage » ou équivalent) ou de la dernière section de `rapport.md`.

## Règles

1. Fidèle à la spec et aux aperçus validés (étiquettes « Retenu », réponses de `questions.md`). Un écart rendu nécessaire par une contrainte technique : n'avance pas sur ce point, décris-le dans le rapport (aperçu de l'écart et question avec ta recommandation), passe au suivant.
2. Petits pas : une tâche = un commit préfixé par son ID ; `./gradlew spotlessApply` seul, puis `./gradlew check assembleDebug` vert avant chaque push ; puis la CI « CI » verte (contrôle sur émulateur compris). Un test rouge ou instable se répare, cause trouvée ; jamais relancé jusqu'au vert, jamais désactivé.
3. Garde `.conception-privee` à la racine : rien n'est publié (ADR-124). Ne fusionne aucune autre branche, ne touche pas à `main`, pas de PR.
4. Version : premier commit de code, `version=0.4.500` et `sourceHash` vidé dans `version.properties` (décision de la session maître : huit branches codent en même temps, chacune dans sa plage) ; ensuite montée automatique, sans sortir de ta plage.
5. Journal : tes entrées en haut de `docs/JOURNAL.md` ; `docs/PLAN.md` : seulement tes lignes ; ADR dans ta plage.
6. Aucune erreur silencieuse (`Problems`), moteur natif au bit près pour tout calcul par pixel (ADR-119, `EngineParityTest`), regex portables, rien de privé (dépôt public), identité `noreply`, textes en français dans `strings.xml`. Cartes libres seulement dans les captures et les tests (pas de SCAN 25).
7. Tu ne parles pas à l'utilisateur. À chaque étape terminée et CI verte : une section datée dans `docs/previews/p41-couches/rapport.md` (ce qui marche, comment c'est vérifié, ce qui reste) et la dernière ligne « Code prêt pour l'essai : <tâches> (<commit>) ». La session maître passe alors ta branche sur l'émulateur du PC et te renvoie les défauts par message. Question qui te bloque : dernière ligne « Question pour l'utilisateur », la question au-dessus ; ne t'arrête pas si d'autres tâches restent à coder.

Commence tout de suite.
