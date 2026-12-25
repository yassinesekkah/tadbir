# Workflow Git

Ce document est la référence centrale et obligatoire du workflow Git de Tadbir
(anciennement ProcureFlow), partagée par **Codex** et **Antigravity**. Il
complète [AGENTS.md](../../AGENTS.md), les
[Coding Standards](coding-standards.md) et la
[Definition of Done](definition-of-done.md).

## Objectif

Chaque tâche de développement ou de documentation est réalisée dans une branche
dédiée créée depuis `develop`, validée par une revue QA indépendante (`PASS`)
puis par le propriétaire du projet, avant d’être intégrée dans `develop` et
vérifiée avant le démarrage de la tâche suivante.

## Stratégie de branches

| Branche | Rôle |
| --- | --- |
| `main` | Versions stables destinées à la production. Aucun développement ni push direct. |
| `develop` | Branche principale d’intégration. Reçoit uniquement des tâches validées. |
| `feature/*` | Nouvelles fonctionnalités (ex. `feature/s01-admin-bootstrap`). |
| `fix/*` | Corrections d’anomalies (ex. `fix/s01-lock-timeout`). |
| `chore/*` | Tâches techniques, outillage ou documentation (ex. `chore/git-workflow`). |

Utiliser des noms explicites en minuscules séparés par des tirets, reflétant
l’identifiant de story ou le périmètre réel de la tâche.

## Convention de commits

Respecter **Conventional Commits** :

```text
<type>(<scope>): <description courte à l'impératif>
```

Types usuels : `feat`, `fix`, `chore`, `docs`, `refactor`, `test`, `ci`, `build`.
Le `<scope>` est recommandé lorsqu’il clarifie le périmètre (ex. `feat(s01): add admin bootstrap use case`, `chore(git): add shared git workflow`).

## Responsabilités

- **Principal** : seul acteur autorisé à orchestrer les opérations Git
  modifiant les branches ou l’historique (création/changement de branche,
  synchronisation, indexation, commit, push, merge).
- **Agents spécialisés (`architect`, `backend`, `frontend`, `qa`,
  `ui-ux-designer`)** : aucun `commit`, `push`, `merge`, `rebase` ni changement
  de branche.
- **QA** : vérifie indépendamment, avant toute intégration, le **diff**, le
  **périmètre**, les **tests exécutés/requis** et l’**absence de fichiers
  sensibles ou d’artefacts générés inutiles**. Lorsque QA ne dispose pas
  d’exécution de commandes (cas d’Antigravity), le Principal lui fournit
  `git status --untracked-files=all`, `git diff` et les preuves d’exécution des vérifications.

## Workflow obligatoire

### Avant chaque tâche

1. Inspecter `git status`, la branche courante et les modifications locales existantes.
2. Vérifier l’état du dépôt distant (`origin`, s’il est configuré).
3. Synchroniser `develop` avec `origin/develop` sans écraser de modifications locales.
4. Créer une branche dédiée (`feature/*`, `fix/*` ou `chore/*`) depuis `develop` à jour.
5. Exécuter le workflow agentique habituel (proposition, approbation du périmètre, implémentation/édition, vérifications).

### Après chaque tâche

1. Inspecter les modifications (`git status --untracked-files=all`, `git diff`) et vérifier leur conformité au périmètre approuvé.
2. Exécuter les tests et vérifications requis par la [stratégie de tests](testing-strategy.md) et la [Definition of Done](definition-of-done.md).
3. Obtenir un verdict **QA indépendant `PASS`** (incluant diff, périmètre, tests et absence de secrets/artefacts).
4. Obtenir la **validation humaine finale** de la tâche par le propriétaire du projet.
5. Créer un commit respectant **Conventional Commits**.
6. Pousser la branche dédiée sur `origin`.
7. Synchroniser `develop` avec `origin/develop` et vérifier la compatibilité des modifications.
8. Intégrer la branche dans `develop` avec **`git merge --no-ff`** afin de conserver une traçabilité explicite de la tâche (ou via Pull Request si GitHub impose une PR).
9. Exécuter les tests et vérifications nécessaires après intégration sur `develop`.
10. Pousser `develop` sur `origin`.
11. Confirmer que le dépôt est propre (`git status` sans reste non maîtrisé) et synchronisé.
12. Pour la prochaine tâche approuvée, créer une nouvelle branche dédiée depuis `develop` à jour.

### Portée de la validation humaine finale

La **validation humaine finale** d’une tâche (étape 4 ci-dessus) autorise
automatiquement le Principal à exécuter la séquence Git de clôture prévue pour
cette tâche (étapes 5 à 11), sans demander de confirmation supplémentaire pour
chaque commande Git.

En dehors de cette séquence nominale — et en particulier pour tout déploiement,
push sur `main`, modification Jira, résolution de conflit ou opération non
prévue — une autorisation ou décision humaine explicite reste obligatoire.

Si le remote `origin` n’est pas encore configuré, le Principal n’invente aucune
URL : il exécute les étapes locales prévues et signale explicitement l’absence
de synchronisation distante au propriétaire.

## Règles de sécurité

- Aucun développement direct sur `main` ou `develop`.
- Aucun push direct sur `main`.
- Aucun force push (`--force` ou réécriture d’historique partagé).
- Aucun `git reset --hard`, `git clean` destructif ni suppression non approuvée de modifications locales.
- Aucun contournement des protections de branches.
- Aucun commit contenant des secrets, fichiers `.env` réels, clés privées, certificats ou artefacts générés inutiles.
- Aucun merge si le verdict QA est `FAIL` ou `INCOMPLETE`.
- Aucun push de `develop` si les vérifications post-intégration échouent.
- En cas de conflit, de divergence inattendue ou de modifications étrangères à la tâche : **arrêter immédiatement** et demander une décision humaine.
- Si GitHub impose une Pull Request, respecter ce mécanisme au lieu de fusionner directement.

## Compatibilité Codex et Antigravity

- **Source unique de vérité** : les règles Git vivent ici et sont référencées depuis `AGENTS.md`, `docs/agents/` et `docs/development/`. Ne pas dupliquer ces règles dans `.codex/` ni `.agents/agents/`.
- **Exclusivité d’écriture** : ne jamais exécuter Codex et Antigravity simultanément en écriture sur le même répertoire de travail ou la même branche.
- **Preuves QA sous Antigravity** : QA n’ayant pas `run_command` dans `.agents/agents/qa.md`, le Principal lui transmet les sorties exactes de `git status --untracked-files=all`, `git diff` et des checks exécutés avant l’intégration.
