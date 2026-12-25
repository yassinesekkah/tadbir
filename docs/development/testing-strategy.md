# Stratégie de tests

Tester au niveau le plus simple qui démontre le comportement attendu. Prioriser les critères des [User Stories](../user-stories.md) et les risques des [règles métier](../business-rules.md). Réserver les scénarios de bout en bout aux parcours et interactions qui nécessitent plusieurs couches. Les [exigences du fil rouge](../project-overview.md) et la [Definition of Done](definition-of-done.md) encadrent la validation.

## Tests unitaires et intégration backend

- **Unitaires.** Utiliser JUnit et Mockito selon le brief. Couvrir les invariants, transitions, calculs monétaires, engagements, validations, services applicatifs et limites pertinentes. Tester les domaines hexagonaux sans contexte Spring. Simuler une dépendance avec Mockito lorsqu’elle est nécessaire au scénario. Éviter les tests systématiques des accesseurs, constructeurs simples et du code généré. Le TDD reste facultatif.
- **Intégration.** Utiliser Spring Boot Test, MockMvc pour les contrats HTTP et un PostgreSQL temporaire avec Testcontainers, sur la même version majeure que le développement. Appliquer les migrations Flyway disponibles à la base de test isolée et vérifier les contraintes SQL et la persistance des agrégats. Les tests qui dépendent du comportement PostgreSQL s’exécutent sur PostgreSQL. [Référence de version et configuration](../architecture/persistence.md#environnements-conteneurisation-et-migrations)
- **API et frontières.** Vérifier les endpoints pertinents, les validations DTO, les réponses `ProblemDetail` et leurs codes, la pagination et le filtrage. Exercer la chaîne de sécurité réelle sur les cas d’authentification, de permissions et d’ownership. Vérifier les accès directs et le périmètre des listes, historiques et agrégats. Vérifier les dépendances Architecture First et les autorisations à l’exécution. [Contrat API](../architecture/api-design.md) · [Architecture V2](../architecture/overview.md)

## Scénarios critiques et preuve transactionnelle

| Scénario | Effet à vérifier |
|---|---|
| Approbation Finance, répétition et concurrence | Un engagement est créé par approbation admissible. Une double approbation ne réserve qu’une fois. Des approbations concurrentes ne dépassent jamais le budget disponible. |
| Budget insuffisant et dépassement du plafond | `409 BUDGET_INSUFFICIENT` ou `409 CEILING_EXCEEDED` selon le cas. La trace de blocage est effectivement commitée avant la réponse. Le dossier, la commande, le budget et l’engagement restent dans leur état antérieur. |
| Confirmation, annulation et clôture | La confirmation groupée ajuste l’engagement au total confirmé. L’annulation admissible libère une fois la part active. La réception conforme et la résolution des incidents committent ensemble, avec traces et sans mouvement. La clôture FINANCE consomme une seule fois la part active. |
| Brouillons et transmission | Le retrait d’un brouillon vide avant confirmation conserve sa trace et laisse les montants inchangés. Le retrait d’un brouillon non vide est refusé. La transmission réelle conserve date et acteur, sans envoi automatique ni trace supplémentaire au rejeu. |
| Erreur technique et issue inconnue | Un échec technique dont le rollback est établi ne laisse ni mutation partielle ni trace partielle. Un échec d’écriture de la trace ne produit pas de `409` métier. Une issue de commit inconnue suit `OUTCOME_UNKNOWN`, avec relecture d’état et sans rejeu de la mutation. |
| Sessions et périmètre d’accès | Vérifier la désactivation avec révocation, le rejet de `active` dans PATCH et la réactivation explicite qui ne rouvre aucune session. Vérifier la rotation et la réutilisation du refresh token et l’absence d’accès hors périmètre. Dans le cas de réutilisation qui révoque la session, vérifier la révocation durable après le `401`. |

Pour une preuve de commit ou de rollback, laisser l’opération atteindre sa propre frontière transactionnelle, hors d’une transaction de test englobante. Après la réponse ou la fin de l’opération, relire les lignes et les traces depuis une nouvelle transaction indépendante. Un flush seul ne démontre pas un commit.

Pour la concurrence, utiliser des transactions et connexions indépendantes, avec des points de synchronisation déterministes et des attentes bornées. Les temporisations seules ne déterminent pas l’ordre. Vérifier l’état durable final et le nombre d’effets admissibles. Appliquer aussi les scénarios supplémentaires déjà validés. [Transactions](../architecture/transactions.md#résultats-commit-et-vérifications) · [Concurrence](../user-stories.md#scénarios-de-concurrence) · [Sécurité](../architecture/security.md#vérifications-et-décisions-ouvertes)

## Angular et parcours Playwright

- **Tests Angular ciblés.** Vérifier la validation des formulaires, les permissions visibles, les guards, les interceptors, les erreurs API, l’authentification et le renouvellement, ainsi que la logique significative des composants. Limiter les assertions PrimeNG au comportement de leur intégration dans ProcureFlow. Justifier tout framework supplémentaire. Les permissions réelles restent contrôlées par le backend.
- **Parcours nominal.** En Playwright, MANAGER soumet une demande à FINANCE, qui l’approuve et engage le budget. BUYER prépare et confirme le groupe, puis consigne la transmission et dépose les factures. MANAGER confirme les réceptions conformes. FINANCE valide les clôtures et consomme les parts engagées. Vérifier l’état final et les montants durables. Utiliser des contextes navigateur distincts par rôle.
- **Parcours ciblés.** Couvrir budget insuffisant, dépassement du plafond puis correction, accès interdits, renouvellement et révocation. Pour les courses de session, travailler dans deux onglets du même contexte et vérifier les scénarios de sécurité validés, dont refresh concurrent, réponse perdue, logout et onglet lié à une ancienne session. Vérifier l’absence de rejeu automatique des mutations. Couvrir le comportement responsive et clavier lorsque pertinent. Réserver l’E2E aux parcours significatifs. [Architecture frontend](../architecture/frontend-architecture.md#versions-de-référence-et-tests) · [Sécurité navigateur](../architecture/security.md#renouvellement-angular-et-courses-navigateur)

## Conventions, couverture et CI

- Suivre **Arrange, Act, Assert**. Nommer les tests en anglais par comportement, par exemple `shouldRejectWhenBudgetIsInsufficient()`. Utiliser `Test` pour les unitaires et `IntegrationTest` pour l’intégration.
- Garder les tests indépendants et reproductibles. Paramétrer les variantes si cela améliore la lecture. Limiter les mocks et les abstractions de test à un besoin concret.
- Prévoir dans GitHub Actions l’exécution des tests et builds applicables. Un échec de contrôle obligatoire empêche la validation du pipeline. Prévoir un contrôle JaCoCo à **60 % minimum de couverture des lignes backend au niveau global**. Prioriser les comportements critiques et éviter les tests écrits uniquement pour augmenter le score.
- Rapporter les vérifications exécutées et leur résultat réel. Pour chaque test pertinent non exécuté, indiquer le motif et ce qui reste à vérifier. Une vérification obligatoire non exécutée ne compte pas comme satisfaite.

## Version JUnit et vérification du socle

Le brief YouCode « Projet fil rouge » exige JUnit 5 et Mockito. Le propriétaire a accepté JUnit Jupiter 6 avec Mockito, gérés par Spring Boot 4.2.0. La validation du formateur reste non confirmée. [Architecture](../architecture/overview.md#socle-et-décisions-ouvertes)

La phase Maven `test` exécute le test d’intégration du socle sur PostgreSQL Testcontainers. La phase `verify` applique en plus le seuil JaCoCo global de 60 % des lignes pour la validation du backend applicatif. [Démarrage local](../../backend/README.md)
