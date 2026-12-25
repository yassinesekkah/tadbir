# Coding Standards

Ces conventions complètent les décisions validées. Pour les frontières, stratégies et contrats, consulter l’[architecture hexagonale V2](../architecture/overview.md), le [contrat API](../architecture/api-design.md), les [transactions](../architecture/transactions.md), la [sécurité](../architecture/security.md) et l’[architecture frontend](../architecture/frontend-architecture.md).

## Pragmatic Engineering — Simplicity First

Choisir la solution correcte la plus simple que le propriétaire du projet peut expliquer, modifier et défendre. Garder les responsabilités cohérentes, les méthodes métier explicites et les flux lisibles. Appliquer SOLID, Clean Code et les patterns lorsqu’ils résolvent un problème concret. Avant d’introduire une abstraction, identifier ce problème, expliquer pourquoi une solution directe ne suffit pas et vérifier que l’abstraction reste maintenable.

Éviter les interfaces de convenance, les `BaseService` et `BaseRepository` génériques, les couches superflues, les `Factory` et `Strategy` sans besoin, la fragmentation excessive et les optimisations spéculatives. Évaluer la cohésion et la lisibilité sans quota de lignes. La simplicité doit préserver la sécurité, les invariants, l’intégrité transactionnelle et la correction. QA vérifie ces points, la lisibilité et l’absence d’overengineering.

## Java, injection et Lombok

- Garder explicites les constructeurs, les méthodes métier et les validations d’invariants. Le package `domain` utilise Java pur pour tous les cas d’utilisation, indépendamment de Spring, JPA et HTTP.
- Injecter les dépendances obligatoires par constructeur dans des champs `final`. Utiliser `@RequiredArgsConstructor` si cela facilite la lecture. Éviter l’injection par champ ou setter pour ces dépendances.
- Lorsque Lombok est disponible, limiter son usage à `@Getter`, `@Setter` sur les seuls attributs librement modifiables, `@RequiredArgsConstructor`, `@NoArgsConstructor(access = AccessLevel.PROTECTED)` pour les entités JPA et `@Slf4j`. Réserver `@AllArgsConstructor` et `@Builder` aux cas justifiés qui préservent les invariants.
- Éviter `@Data` sur les entités JPA et objets métier, les setters globaux sur les agrégats et la génération automatique de `equals`, `hashCode` ou `toString` sans vérifier l’identité, les associations et l’exposition des données. Employer des records pour les DTO immuables lorsque leur structure s’y prête.

## Nommage et frontières

Utiliser des noms explicites en anglais. Organiser les classes dans `domain`, `application` et `infrastructure` selon leur responsabilité.

| Responsabilité | Exemples |
|---|---|
| Entité métier et entité JPA séparées | `PurchaseRequest` et `PurchaseRequestJpaEntity` |
| Port entrant et service applicatif | `DecidePurchaseRequests` et `PurchaseDecisionService` |
| Output Port et adapter | `PurchaseRequestRepositoryPort` et `PurchaseRequestPersistenceAdapter` |
| DTO, mapper et test | `PurchaseRequestResponse`, `PurchaseRequestMapper`, `PurchaseRequestServiceTest` |

Les adaptateurs entrants appellent les ports de l’application. Les adaptateurs sortants implémentent les ports dont l’application a besoin et gardent les entités JPA et leur mapping dans l’infrastructure. Les dépendances du code pointent vers le cœur. Suivre les conventions DTO du [contrat API](../architecture/api-design.md#données-de-sélection-et-dtos-principaux). Un exemple de nommage ne justifie à lui seul ni une interface ni une couche supplémentaire.

Dans `infrastructure/adapter/out/persistence/`, regrouper par concept métier les entités JPA, repositories Spring Data, adaptateurs et mappers nécessaires. Pour S01, utiliser `persistence/useraccount/` et `persistence/department/`. Garder les entités dépendantes avec leur agrégat lorsque ce regroupement améliore la cohésion. Créer les packages au fur et à mesure des besoins et éviter les sous-packages techniques mono-classe.

## Exceptions, résultats et transactions

- Réutiliser une exception par catégorie si elle appartient à la bonne frontière et décrit le même cas. `ResourceNotFoundException`, `BusinessConflictException` et `InvalidOperationException` sont des exemples. Créer une exception métier dédiée si elle apporte une distinction utile. Laisser `Shared Kernel` fermé sur son contrat `Money`.
- Utiliser par défaut une `RuntimeException` pour les violations qui exigent une interruption avec rollback. Réserver `try/catch` aux endroits capables de traiter, traduire ou enrichir utilement l’erreur. Garder les exceptions et résultats du domaine indépendants de HTTP et Spring.
- Traduire les erreurs MVC avec `@RestControllerAdvice` et `ProblemDetail`. Pour les erreurs issues de la chaîne de sécurité, utiliser `AuthenticationEntryPoint` et `AccessDeniedHandler` selon le contrat. Conserver les codes stables et des détails publiables.

| Situation | Traitement attendu |
|---|---|
| Budget insuffisant ou plafond dépassé | Renvoyer un résultat métier explicite. Persister uniquement la trace de blocage dans la transaction prévue, sans mutation métier ni `REQUIRES_NEW`. Répondre `409 BUDGET_INSUFFICIENT` ou `409 CEILING_EXCEEDED` après le commit effectif de la trace. Un flush ne suffit pas. |
| Rejet volontaire par Manager ou Finance | Transition métier normale vers `REJECTED`, avec motif et trace, sans mouvement budgétaire. Répondre `200` avec le nouvel état. |
| Erreur technique ou résultat de commit inconnu | Déclencher le rollback lorsqu’il est possible. En cas de commit incertain, suivre le contrat `OUTCOME_UNKNOWN`. Éviter de déclarer un succès ou un rollback non établi et de rejouer l’opération à l’aveugle. |

## Streams, Optional et collections

- Utiliser les Streams pour les opérations simples de filtrage, mapping, tri ou agrégation. Choisir une boucle lorsque les étapes métier ou les branches rendent le Stream difficile à suivre. Éviter les Streams imbriqués difficiles à lire.
- Confier à la base les filtres, la pagination et les agrégations volumineuses. Appliquer le périmètre d’accès avant de filtrer, compter ou agréger. Éviter `findAll().stream()` si la requête peut être ciblée en base.
- Utiliser `Optional` surtout pour un retour potentiellement absent. Renvoyer `Optional.empty()` pour une absence, traiter celle-ci avant tout accès à la valeur et garder `Optional` hors des attributs JPA.
- Choisir `List`, `Set` ou `Map` selon le besoin d’ordre, d’unicité ou d’accès par clé. Protéger les collections internes et faire passer les mutations d’un agrégat par ses méthodes métier.

## Commentaires, logs et audit

Écrire les commentaires techniques en anglais. Expliquer les raisons des choix non évidents, notamment les invariants et contraintes transactionnelles. Garder le code lisible sans commentaire qui le paraphrase.

Utiliser SLF4J avec `@Slf4j` lorsque pertinent. Préférer des messages paramétrés avec un contexte sûr. Utiliser `DEBUG` pour le diagnostic, `INFO` pour les événements opérationnels utiles, `WARN` pour les anomalies à surveiller et `ERROR` pour les échecs techniques. Exclure les mots de passe, tokens, clés privées et autres données sensibles. Journaliser un succès transactionnel uniquement après confirmation du commit. L’audit métier persistant suit ses propres règles de traçabilité.

## Angular et TypeScript

- Organiser les composants standalone par feature. Utiliser TypeScript strict, éviter `any`, typer les services HTTP et injecter les dépendances avec `inject()`.
- Utiliser les Signals pour l’état adapté, RxJS pour les flux asynchrones, et `AsyncPipe`, `toSignal()` ou `takeUntilDestroyed()` selon le cycle de vie. Employer des Reactive Forms typés et `FormArray` quand les lignes sont dynamiques.
- Utiliser `@if`, `@for` et `@switch` dans les templates, ainsi que PrimeNG et SCSS. Suivre les références approuvées pour le périmètre et consulter le [statut de la conception](../design/DESIGN.md). Extraire un composant si la réutilisation ou la responsabilité distincte le justifie. Éviter NgRx sans besoin établi, les services CRUD génériques, les `BaseComponent`, les abstractions RxJS superflues et la duplication de PrimeNG.
- Suivre la [sécurité validée](../architecture/security.md) pour les sessions et autorisations. Conserver les montants en chaînes décimales dans les formulaires et le JSON. Les calculs et contrôles financiers autoritatifs restent côté serveur, avec `BigDecimal` et `Money` selon le modèle validé.

## Git, branches et commits

- Travailler systématiquement sur une branche dédiée créée depuis `develop` à jour (`feature/*`, `fix/*` ou `chore/*`, avec un nom explicite tel que `feature/s01-admin-bootstrap`). Ne jamais développer directement sur `main` ou `develop`.
- Rédiger des messages respectant **Conventional Commits** (`<type>(<scope>): <description>`) et conserver la traçabilité des tâches lors de l’intégration dans `develop` (`merge --no-ff` ou Pull Request si GitHub l’impose).
- Exclure tout secret, fichier `.env` réel, clé privée ou artefact généré inutile. Suivre l’ensemble des étapes, responsabilités et règles de sécurité définies dans le [workflow Git](git-workflow.md).
