# Tadbir — Conception technique prévisionnelle

> Document académique de référence. Les instructions métier actives sont dans [le périmètre MVP](../product/overview.md).

**Réalisé par** — Yassine Sekkah  
**Formation** — YouCode  
**Année de formation** — À compléter

---

## 1. Introduction

Ce document expose la conception technique de Tadbir, une plateforme de gestion des achats et de contrôle budgétaire. Il présente les choix qui structurent la réalisation et les éléments qui restent à valider. L’enjeu principal est de garantir des décisions financières cohérentes lorsque plusieurs personnes interviennent sur les mêmes dossiers ou budgets, tout en préservant la confidentialité des pièces et la traçabilité des actions.

## 2. Architecture générale

Tadbir suit une architecture client-serveur. Dans le navigateur, Angular appelle l’API REST du serveur Java et Spring Boot, qui contrôle les accès et exécute les cas d’utilisation. PostgreSQL conserve les données métier, les justificatifs et l’historique des décisions. En développement, la base s’exécute dans Docker Compose. Angular et Spring Boot peuvent s’exécuter directement sur le poste.

**Figure 1 — Architecture générale**

**Développement — Navigateur (Angular) → API REST (Spring Boot) → PostgreSQL (Docker Compose)**

**Production cible — Navigateur → Nginx (HTTPS, interface Angular) → API REST (Spring Boot) → PostgreSQL (réseau privé)**

Sur le VPS, Docker Compose exécute les services de production en conteneurs. Nginx sert l’interface et relaie les appels à l’API sous la même origine HTTPS.

## 3. Choix architecturaux

**Monolithe modulaire.** Le choix confirmé est un seul serveur Spring Boot déployable. La modularité désigne ici le regroupement logique de responsabilités métier cohérentes au sein de cette application. Cette organisation facilite un déploiement simple et permet de traiter, dans une même transaction, les décisions qui modifient à la fois un dossier et un budget.

**Conception pilotée par le domaine (DDD).** La modélisation s’appuie sur le vocabulaire métier partagé et sur les règles qui doivent rester vraies au fil d’un achat. Elle aide à déterminer où placer les décisions et les contrôles, en particulier ceux qui touchent aux engagements financiers. La validation de la modélisation du domaine reste nécessaire avant de fixer les modules, les contextes délimités et les agrégats.

**Architecture hexagonale.** L’organisation confirmée distingue trois zones à l’échelle du monolithe. Le domaine porte les comportements et les invariants. L’application coordonne les cas d’utilisation, les autorisations et les transactions. L’infrastructure adapte les échanges HTTP, la persistance et les autres dépendances techniques. Les ports définissent les opérations offertes par le cœur et les services dont il a besoin. Les regroupements métier suivent cette même organisation. Les règles peuvent ainsi être testées indépendamment du serveur web et de la base.

## 4. Stack technique

| Domaine technique | Technologie et statut | Rôle dans le projet | Justification |
| --- | --- | --- | --- |
| Interface | Angular 21.2, TypeScript et PrimeNG 21.1 · configurés | Interface web, formulaires et navigation. | Composants cohérents et formulaires typés. |
| Serveur | Java 17, Spring Boot et Maven · configurés | API REST et exécution des cas d’utilisation. | Socle commun pour construire, tester et livrer le serveur. |
| Persistance | PostgreSQL 18.7 conteneurisé avec Docker Compose en développement, Spring Data JPA et Flyway · configurés | Stockage relationnel, accès aux données et migrations. | Contraintes d’intégrité et évolution versionnée du schéma. |
| Sécurité | Spring Security, jetons JWT et sessions révocables · cible définie | Authentification et gestion des sessions côté serveur. | Les droits et la validité de la session peuvent être revérifiés sur chaque accès protégé. |
| Tests et couverture | JUnit Jupiter, Mockito, Testcontainers, Playwright et JaCoCo · socle configuré | Tests Java, intégration PostgreSQL, parcours navigateur et couverture. | Vérifications isolées et scénarios proches de l’usage réel. |
| Documentation API | OpenAPI, Springdoc et Swagger UI · prévus | Décrire le contrat et le consulter en développement. | Contrat partagé entre l’interface et le serveur. |
| Conteneurisation | Docker Compose · base configurée en développement, ensemble des services prévu en production | Exécuter PostgreSQL en développement et déployer les services conteneurisés sur VPS. | Environnements reproductibles et données persistantes. |
| Intégration continue | GitHub Actions · prévue | Exécuter les constructions et les contrôles du projet. | Détecter les régressions avant intégration. |
| Déploiement | VPS, Docker Compose et Nginx en HTTPS · cible approuvée | Servir l’interface et relayer l’API sous la même origine. | Simplifie les échanges du navigateur et la protection des sessions. |

Un outil configuré figure dans le socle du dépôt. Une cible définie décrit une orientation documentée dont la mise en œuvre reste à vérifier. Les éléments prévus relèvent de travaux à venir. Le socle utilise JUnit Jupiter 6 avec Mockito. Le brief mentionne JUnit 5 et l’accord du formateur sur cet écart reste à confirmer.

## 5. Sécurité et intégrité des données

Les mécanismes ci-dessous décrivent l’architecture cible du serveur. Ils seront intégrés et vérifiés avec les cas d’utilisation concernés.

**Authentification et autorisations.** La conception prévoit le hachage des mots de passe, des jetons d’accès de courte durée, le renouvellement des sessions par cookie sécurisé et une protection contre les requêtes intersites forgées. Le serveur vérifie le compte actif, la session, le rôle et le périmètre métier à chaque accès protégé, y compris pour les listes et les justificatifs. La séparation des responsabilités s’appuie sur l’identité historique de la personne, qui reste pertinente après un changement de rôle.

**Intégrité financière.** Une opération financière relit l’état courant et applique ensemble ses changements de statut, ses mouvements budgétaires et ses traces de succès. Les montants sont calculés en décimal exact. Des verrous ciblés sur les ressources partagées et des contraintes PostgreSQL garantissent la cohérence en présence d’accès concurrents. Les contrôles d’état et les contraintes d’unicité empêchent le double enregistrement ou le double mouvement. Si l’issue d’une opération est incertaine, l’état enregistré doit être relu avant toute nouvelle décision.

**Audit.** L’historique des actions sensibles identifie l’auteur, l’instant, la décision et, selon le cas, le motif et les valeurs avant et après. Un blocage métier audité conserve sa trace sans changer les états ni les montants. Les journaux techniques excluent les secrets d’authentification.

## 6. Stratégie de tests et qualité logicielle

- **Tests unitaires.** Vérifier les calculs, les transitions et les invariants métier en Java directement. Tester les composants Angular concernés lorsqu’ils portent des comportements observables.
- **Tests d’intégration.** Testcontainers démarre un PostgreSQL temporaire et isolé, sur la même version majeure qu’en développement. Flyway applique les migrations disponibles à cette base. Le test actuel vérifie la connexion. Les migrations métier et les scénarios transactionnels seront vérifiés à mesure de leur réalisation.
- **Tests fonctionnels.** Utiliser Playwright pour vérifier le parcours d’achat et les interactions entre rôles depuis le navigateur.
- **Tests de sécurité.** Vérifier les comptes inactifs, les accès hors rôle ou périmètre, les actes incompatibles d’une même personne et la révocation des sessions.
- **Tests des invariants métier.** Mettre en concurrence des décisions sur un même budget, répéter des opérations sensibles et contrôler l’unicité des effets et la cohérence des montants.

La stratégie prévoit un seuil global JaCoCo de 60 % de couverture des lignes du serveur. Les scénarios critiques restent prioritaires pour évaluer la qualité des contrôles.

## 7. Méthodologie de développement et déploiement

Le développement suit une approche agile par incréments fonctionnels. Chaque incrément relie un cas d’utilisation à ses critères d’acceptation et aux vérifications correspondantes. L’ordre de réalisation dépend des prérequis entre parcours. Git conserve l’historique du code et permet de relire les changements.

L’intégration continue prévue dans GitHub Actions doit construire l’interface et le serveur, exécuter les contrôles applicables et signaler les échecs avant intégration.

**Développement.** Docker Compose exécute PostgreSQL avec un volume nommé. Les paramètres sont fournis par variables d’environnement, les identifiants sensibles restent hors du dépôt et Flyway gère les migrations.

**Production.** La cible approuvée repose sur un VPS avec Docker Compose pour le backend, le frontend et PostgreSQL. La base utilise un volume persistant et reste accessible par le réseau privé de l’application, sans port public. Nginx assure l’accès HTTPS. La configuration et les secrets sont externalisés. Le déploiement reste à mettre en place et la stratégie de sauvegarde et de restauration reste à définir.

## 8. Conclusion

Le monolithe hexagonal associe une exploitation simple à une séparation explicite des responsabilités techniques. PostgreSQL et les transactions apportent les garanties nécessaires aux décisions financières concurrentes. La conception et les tests progressent par cas d’utilisation, avec un découpage métier à affiner lors de la validation de la modélisation du domaine.
