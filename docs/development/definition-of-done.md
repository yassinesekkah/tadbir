# Definition of Done

Appliquer les critères au périmètre réel du ticket. Chaque vérification doit avoir une preuve adaptée au changement et la validation finale appartient au propriétaire du projet.

## Critères de clôture

- Les critères d’acceptation du ticket sont satisfaits. Les règles métier, permissions et contrôles d’ownership applicables sont respectés.
- Le changement suit l’architecture validée et les [Coding Standards](coding-standards.md). Le code reste lisible et maintenable, avec une justification concrète pour les abstractions et la complexité introduites.
- Les tests pertinents sont écrits et réellement exécutés avec succès selon la [stratégie de tests](testing-strategy.md). Le build concerné passe et les tests existants concernés ne révèlent aucune régression.
- Les contrats API et migrations concernés restent cohérents. Une modification d’interface respecte la conception approuvée, y compris les comportements responsive et accessibles. Consulter le [statut de la conception](../design/DESIGN.md).
- La documentation affectée est à jour. Les résultats des vérifications, les vérifications non exécutées et leurs motifs, ainsi que les limitations restantes sont communiqués au propriétaire.
- QA a effectué une revue indépendante couvrant le comportement, le diff, le périmètre, les tests et l’absence de fichiers sensibles ou d’artefacts générés inutiles. Les problèmes bloquants et majeurs sont corrigés et vérifiés avant la demande de validation finale.
- Le propriétaire du projet a donné sa validation finale. Cette validation autorise le Principal à exécuter la séquence Git de clôture définie dans le [workflow Git](git-workflow.md) (Conventional Commit, push de la branche, intégration `--no-ff` dans `develop` ou Pull Request si GitHub l’impose, vérifications post-intégration, push de `develop` et confirmation d’un dépôt propre et synchronisé). Le passage d’un ticket Jira à **Done** requiert une validation humaine explicite et ne doit jamais être déclenché automatiquement.

## Vérifications adaptées au ticket

Pour un ticket documentaire, vérifier le contenu, la cohérence avec les décisions validées et les références modifiées. Les builds et tests applicatifs s’appliquent lorsqu’ils vérifient un comportement concerné. Pour un ticket de code, choisir les niveaux de test qui démontrent les effets et les risques du changement. Une vérification obligatoire manquante ou en échec laisse le ticket ouvert.
