# Consigne de la session cloud `p41-sans-reseau` : SMS, position reçue, radios LoRa

> Déposée le 2026-12-08 par la session principale (Master), qui ne peut pas lancer de session cloud quand
> l'utilisateur pilote à distance. Lancement : nouvelle session cloud sur `JRRocks/ToolMap` (Opus 5.5, effort
> xhigh), avec la phrase « Exécute docs/BRIEF-p41-sans-reseau.md de la branche conception/groupes-hierarchiques ». À
> supprimer à la fin de la conception P41.

**Contexte.** ToolMap : application Android de cartographie hors ligne (Kotlin, Compose, MapLibre, moteur de calcul Rust), dépôt public JRRocks/ToolMap. Le 2026-12-08, l'utilisateur a retenu 20 propositions sur 33 (phase P41) et demandé des sessions cloud pour les concevoir, une par groupe ; ses priorités : N1 (pente et avalanche), N2 (zone, saison), N7 (baromètre). Règles : tout changement visible passe par un aperçu validé avant le code ; la version publique 0.4.292 sert à d'autres personnes, donc rien ne doit être publié (marqueur `.conception-privee`) ; la session principale (Master) est la seule à parler à l'utilisateur.

**Ta tâche.** Tu conçois, pour ToolMap, la position par SMS (P41.9, N12), l'ouverture d'une position reçue (P41.10, A4) et le partage par radios LoRa Meshtastic (P41.11, I1) : § 3.5 de `docs/plan-propositions-2026-12.md`.

1. Avant tout : `git fetch origin conception/groupes-hierarchiques && git merge --ff-only origin/conception/groupes-hierarchiques`
   (ta branche part de `main`). Le fichier `.conception-privee` doit rester à la racine : sans lui, la CI de ta
   branche publierait une release que la mise à jour intégrée proposerait aux téléphones des utilisateurs. Ne pousse
   que sur ta branche `claude/…`.
2. Lis `CLAUDE.md`, puis `docs/plan-propositions-2026-12.md` : § 2 (règles communes, à suivre à la lettre) et § 3.5
   (mots de l'utilisateur, points à étudier, texte complet des propositions). Puis ce qu'il faut de `docs/PLAN.md`,
   `docs/DECISIONS.md`, `docs/specs/p2p-sharing.md`, `docs/specs/firebase-relay.md` et du code (saisie des coordonnées, liens
   `toolmap://`, transports du partage).
3. Pour Meshtastic : vérifie avec des sources ce que l'application et les radios permettent aujourd'hui, la licence de
   ce qu'il faudrait reprendre, et le matériel qu'il faudrait pour essayer (question pour l'utilisateur).
4. Livre dans `docs/previews/p41-sans-reseau/` : aperçus (actuel, proposé, variantes ; PNG à largeur de téléphone et leur
   HTML), `questions.md` (numérotées, choix en lettres, ta recommandation en premier) et `rapport.md` ; ta spec dans
   `docs/specs/`. Pas de code de l'application, ni journal, ni plan, ni `version.properties`.
5. Tu ne poses aucune question à l'utilisateur : la session principale (le Master) lit ta branche, lui montre tes
   aperçus et te transmettra ses réponses par message.
6. Pousse à chaque étape utile ; à la fin, dernière ligne de `rapport.md` : « Conception prête, en attente des
   choix ». Puis arrête-toi.
