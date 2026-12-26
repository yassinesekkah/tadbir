# Coding Standards

Écrire un code explicite et lisible. Préférer les constructeurs, des noms métier clairs, des méthodes courtes et des abstractions qui ont une responsabilité concrète. Conserver les frontières de l’[architecture](../architecture/overview.md). Valider la forme à l’entrée, les invariants dans le domaine et l’intégrité relationnelle en base.

Utiliser BigDecimal selon les [règles métier](../product/business-rules.md). Délimiter les mutations atomiques dans les cas d’utilisation. Traiter les erreurs sans exposer de secrets. En Angular, utiliser les composants standalone, des formulaires explicites et des services adaptés à la fonctionnalité.
