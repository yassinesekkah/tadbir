# Architecture globale de ProcureFlow V2

ProcureFlow utilise un seul backend déployable, un monolithe Spring Boot en Java 17, construit avec Maven et relié à PostgreSQL. Le frontend Angular utilise PrimeNG et communique avec le backend via REST. L’architecture hexagonale s’applique à tous les cas d’utilisation, y compris les CRUD. Spring Modulith, les microservices et l’organisation hybride sont exclus.

Le [schéma Draw.io](architecture.drawio) montre le chemin d’une requête à l’exécution et la direction des dépendances dans le code Java. Les [règles métier V2](../business-rules.md), les [User Stories V2](../user-stories.md) et le [diagramme de classes validé](../uml/class-diagram.drawio) guident les choix par cas d’utilisation.

La [stratégie de persistance et de conteneurisation](persistence.md#environnements-conteneurisation-et-migrations) fixe le fonctionnement de PostgreSQL en développement et en tests ainsi que la cible de déploiement sur VPS.

## Organisation Architecture First

`BackendApplication` reste à la racine de `com.procureflow.backend`. Les trois packages d’architecture directs sont `domain`, `application` et `infrastructure`.

| Package relatif | Responsabilité |
| --- | --- |
| `domain.model` | Modèle métier en Java pur. Les racines d’agrégat protègent les invariants et contrôlent les transitions de leur état. |
| `application.port.in` | Interfaces Java explicites des cas d’utilisation, appelées par les adaptateurs entrants. Regrouper les opérations qui relèvent d’une même responsabilité. |
| `application.service` | Implémentations des ports entrants. Elles orchestrent le cas d’utilisation, contrôlent les droits et le périmètre côté serveur, invoquent le domaine et délimitent les transactions nécessaires. |
| `application.port.out` | Interfaces qui expriment les besoins sortants du cas d’utilisation, avec des types d’Application ou de Domain. |
| `infrastructure.adapter.in.web` | Contrôleurs, DTO HTTP, validation de la forme des requêtes et traduction des résultats et erreurs en réponses REST. |
| `infrastructure.adapter.out.persistence` | Adaptateurs qui implémentent les ports sortants de persistance, convertissent les modèles métier et JPA, et utilisent les repositories Spring Data pour accéder à PostgreSQL. |
| `infrastructure.security`, `infrastructure.config` | Authentification, configuration technique et assemblage Spring, selon les besoins. |

Ajouter des sous-packages métier dans ces zones lorsqu’ils aident à s’orienter, par exemple `domain.model.budget` ou `application.service.purchase`. Chaque User Story introduit les packages et les abstractions utiles à son parcours. Un mapper dédié ou un service de domaine se justifie par une responsabilité concrète. Privilégier l’injection par constructeur, des noms métier explicites et des classes simples.

## Direction des dépendances

- **Domain** dépend du JDK. Il porte les règles métier indépendamment de Spring, JPA, HTTP et des autres packages d’architecture.
- **Application** dépend de Domain. Ses services s’appuient sur les ports du cœur. Les annotations Spring usuelles pour l’assemblage et les transactions sont autorisées. Les types HTTP, JPA et les adaptateurs concrets restent dans Infrastructure.
- **Infrastructure** dépend des contrats d’Application et utilise les types du cœur nécessaires aux conversions. Le contrôleur appelle un port entrant. L’adaptateur de persistance implémente le port sortant et garde les entités JPA et les repositories Spring Data à sa frontière.

À l’exécution, Spring fournit l’adaptateur sortant au service par le port. Dans le code Java, la dépendance va de l’adaptateur vers cette interface d’Application. Les dépendances de code restent acycliques.

## Parcours d’une approbation FINANCE (S07)

1. Angular soumet une décision explicite par REST. La sécurité authentifie l’acteur. Le contrôleur valide le DTO et appelle le port entrant.
2. Le service applicatif ouvre la transaction, revérifie le rôle FINANCE actif et exclut l’auteur et le soumetteur de l’approbation. Il relit sous contrôle de concurrence la demande `SUBMITTED` et le budget choisi à la soumission, avec ses soldes à jour. Un changement du contenu examiné exige une nouvelle décision. Si seuls les soldes ont changé, la décision peut aboutir après recalcul si elle reste admissible.
3. Le domaine applique les règles de transition et de disponibilité. Les ports sortants passent par les adaptateurs JPA. La transaction PostgreSQL enregistre atomiquement l’approbation, le plafond égal au total estimé, la réservation exacte et l’audit. Une décision rejouée ou concurrente sur la même demande ne réserve qu’une fois. Les décisions concurrentes sur un même budget préservent le disponible.
4. Si les fonds manquent, seule la trace de blocage est enregistrée. La demande reste en attente et les montants restent inchangés. Le contrôleur indique le montant manquant après le commit de la trace. Un échec d’enregistrement ou de confirmation de la trace donne une erreur technique.

Les contrats REST détaillés, la stratégie de verrouillage, le schéma SQL et le traitement des pièces et PDF seront précisés dans les User Stories concernées.
