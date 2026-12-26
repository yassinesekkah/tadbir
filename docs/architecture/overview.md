# Architecture de Tadbir

Un monolithe Spring Boot en Java 17, construit avec Maven, expose une API REST à Angular. PostgreSQL conserve les données. Flyway versionne le schéma. Docker et CI/CD accompagnent la livraison.

- `domain` porte les modèles et invariants en Java pur.
- `application` expose les ports des cas d’utilisation, orchestre les décisions et définit les transactions.
- `infrastructure` adapte REST, Spring Security, JPA et les intégrations. Les entités JPA restent séparées des modèles métier.

Une requête entre par REST, appelle un port entrant puis un service applicatif. Les ports sortants expriment les besoins du cœur. Les adapters réalisent la persistance et les appels techniques. Garder les mappings simples et ajouter des abstractions pour un usage concret.

Le [périmètre](../product/overview.md) et les [règles](../product/business-rules.md) gouvernent le comportement. Voir [REST](api-design.md), [sécurité](security.md), [persistance](persistence.md) et [transactions](transactions.md).
