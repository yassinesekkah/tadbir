# Contrats REST de ProcureFlow V2

L’API utilise `/api`, des ressources plurielles en anglais et en kebab-case, des identifiants UUID et du JSON en camelCase. Les instants sont en ISO 8601 UTC et les dates civiles en `YYYY-MM-DD`. `GET` consulte, `PUT` remplace la partie éditable et `PATCH` modifie les champs explicitement autorisés. Une transition métier est une action `POST` dédiée. La suppression du brouillon de commande vide est l’opération `DELETE` définie dans S08.

Une création répond `201` avec `Location` vers son détail consultable. Une action qui renvoie l’état modifié, y compris un refus motivé enregistré, répond `200`. Un succès sans corps répond `204`. Les réponses de mutation sont émises après le commit. Les contraintes de rôle, de périmètre, d’état courant et de séparation des responsabilités s’appliquent côté serveur. [User Stories V2](../user-stories.md) · [Sécurité V2](security.md) · [Transactions V2](transactions.md)

## Endpoints et rôles

Chemins relatifs à `/api`. Les suffixes d’une ligne s’ajoutent au chemin de détail de la ressource indiquée. Les détails et sous-ressources qui servent de cible de `Location` disposent d’un `GET` soumis au périmètre du parent.

| Story | Endpoints et conditions |
| --- | --- |
| S01 · Accès | Tous les rôles. `GET /auth/csrf`, `POST /auth/login`, `POST /auth/session/refresh`, `POST /auth/session/logout`, `GET /current-actor` avec Bearer. |
| S02 · Comptes et départements | ADMIN. `GET/POST /admin/accounts`, `GET/PATCH /admin/accounts/{id}`, `POST /admin/accounts/{id}/deactivations` et `/reactivations`. `GET/POST /admin/departments`, `GET/PUT /admin/departments/{id}`, `POST /admin/departments/{id}/manager-replacements`. Le remplacement est atomique et vérifie le MANAGER attendu. |
| S03 · Catégories | ADMIN. `GET/POST /admin/purchase-categories`, `GET/PUT /admin/purchase-categories/{id}`, `POST /admin/purchase-categories/{id}/deactivations`. MANAGER. `GET /purchase-categories` pour le sélecteur des catégories actives. |
| S04 · Fournisseurs | BUYER. `GET/POST /suppliers`, `GET/PUT /suppliers/{id}`, `POST /suppliers/{id}/deactivations`. L'identité professionnelle figée reste protégée. |
| S05 · Budgets | FINANCE. `GET/POST /budgets`, `GET /budgets/{id}`, `GET /budgets/departments` pour le sélecteur, `POST /budgets/{id}/allocation-adjustments` avec motif. |
| S06 · Demande | MANAGER du département. `POST /purchase-requests`, `PUT /purchase-requests/{id}` en brouillon, `POST …/submissions` et `POST …/cancellations` avant approbation. `GET …/eligible-budgets` expose ID et exercice des budgets éligibles, sans soldes. |
| S07 · Décision initiale | FINANCE. Sur `/purchase-requests/{id}`, `GET …/budget-projection` et `POST …/finance-decisions`. |
| S08 · Brouillons de commande | BUYER. `GET/POST /purchase-requests/{id}/purchase-orders`, `PUT /purchase-orders/{id}` pour fournisseur, affectation des lignes approuvées et prix réels. `DELETE /purchase-orders/{id}` uniquement si le brouillon est vide et avant confirmation groupée. |
| S09 · Hausse de plafond | BUYER. `POST /purchase-requests/{id}/ceiling-increases` avec devis et `POST …/ceiling-increases/{increaseId}/withdrawals`. FINANCE. `GET …/ceiling-increases/{increaseId}/budget-projection` et `POST …/ceiling-increases/{increaseId}/finance-decisions`. |
| S10 · Confirmation groupée et bon PDF | BUYER. `POST /purchase-requests/{id}/order-confirmations` pour tout le groupe. `GET /purchase-orders/{id}/purchase-order-pdf` pour les lecteurs autorisés. |
| S11 · Annulation après approbation | FINANCE. `POST /purchase-requests/{id}/cancellations` avant confirmation groupée. |
| S12 · Réception et non-conformité | MANAGER du département. `POST /purchase-orders/{id}/receipts` pour la réception complète et conforme et la confirmation des résolutions, `POST …/non-conformities` pour signaler un incident. BUYER. `POST …/non-conformities/{incidentId}/notes` pour le suivi et `PATCH …/non-conformities/{incidentId}/follow-up` pour désigner le BUYER actif responsable. |
| S13 · Versions de facture | BUYER. `POST /purchase-orders/{id}/invoice-versions` avec justificatif. MANAGER, FINANCE et BUYER. `GET` collection et détail de version selon le périmètre. |
| S14 · Transmission et annulation de commande | BUYER. `POST /purchase-orders/{id}/transmissions` pour consigner la transmission réelle et `POST …/cancellation-requests/{cancellationId}/evidence` pour la preuve. MANAGER du département. `POST …/cancellation-requests` et `POST …/cancellation-requests/{cancellationId}/withdrawals`. FINANCE. `POST …/cancellation-requests/{cancellationId}/finance-decisions`. |
| S15 · Clôture financière | FINANCE. `POST /purchase-orders/{id}/closure-decisions`, avec l’identifiant de la version de facture examinée. |
| S16 · Visibilité | MANAGER, FINANCE et BUYER selon leur périmètre. `GET /purchase-requests` et `/purchase-orders`, détails par ID, historiques `…/{id}/history`, `GET /purchase-requests/summary` et documents contextualisés. FINANCE seule pour `GET /budgets/{id}/history` et `GET /budgets/summary`. |

### Actions et gardes de concurrence

- **Comptes.** `PATCH` accepte seulement les champs d’administration prévus par la slice et rejette `active` et les champs de session. Les actions dédiées de désactivation et de réactivation contrôlent le rôle ADMIN et l’état sous verrou. La désactivation et la révocation de toutes les sessions du compte sont atomiques. La réactivation revérifie l’unicité du MANAGER actif et ne rouvre aucune ancienne session. Un remplacement de MANAGER applique la même règle de révocation si son résultat désactive un compte.
- **Brouillon de commande.** La suppression répond `204` après commit. Sous le verrou du dossier, vérifier rôle BUYER, rattachement, brouillon vide et absence de confirmation groupée. Le brouillon est retiré du groupe par suppression logique et conservé pour l’audit. Il est masqué dans les listes et le détail opérationnel, et exclu de la couverture du groupe et du calcul de l’état global. La trace reste dans l’historique autorisé du dossier. Aucun effet budgétaire. Une commande non vide ou non éligible donne `409`.
- **Réception.** Le MANAGER confirme les non-conformités résolues lors de la réception complète et conforme. Sous le verrou du dossier, vérifier les incidents déclarés comme résolus et l’absence d’incident encore ouvert après l’opération. La réception, les résolutions et leurs traces par incident committent ensemble, sans consommation ni libération. BUYER ajoute les notes et désigne le responsable du suivi parmi les BUYER actifs. Le PATCH de suivi porte uniquement sur cette affectation. La vue d’incident expose le responsable et la date du signalement pour afficher son ancienneté.
- **Transmission.** Sur une commande confirmée éligible, BUYER fournit la date réelle de transmission. Le serveur fixe l’acteur qui la consigne et l’horodatage d’audit. Un rejeu conserve date et acteur d’origine, sans trace supplémentaire. La preuve d’annulation est contrôlée sur ce fait relu sous verrou. La confirmation, le téléchargement du PDF et l’action d’enregistrement n’envoient aucun bon au fournisseur.
- **Décisions FINANCE.** La projection S07/S09 renvoie une référence opaque du contenu métier examiné, liée à la ressource et à la base d’autorisation. La décision la restitue. Le serveur la vérifie sous verrou et recalcule les soldes courants. Un simple changement de soldes qui laisse l’opération admissible n’invalide pas la référence.
- **Factures.** Un premier dépôt exige l’absence de version courante. Une correction fournit `expectedCurrentVersionId` et une clôture `reviewedInvoiceVersionId`. Le serveur vérifie la version sous verrou. La preuve, la réservation unique, la version, le pointeur courant et la trace sont atomiques. [Transactions V2](transactions.md#réservation-des-numéros-de-facture)

## Données de sélection et DTOs principaux

Les DTO HTTP sont distincts des commandes applicatives et des entités JPA. Jakarta Bean Validation contrôle les formes, valeurs et tailles. Le service applicatif et le domaine valident les droits, l’intégrité et les transitions sous transaction lorsque nécessaire. Le serveur détermine l’identité de l’acteur, l’auteur et le département du dossier, ainsi que statuts, soldes et totaux. Le client sélectionne le département lorsque le cas d’utilisation le prévoit, par exemple pour un compte ou un budget. Un champ calculé ou protégé fourni par le client est rejeté dans une écriture qui ne l’autorise pas.

Les DTO détaillés, noms des champs métier, réponses et exemples sont complétés au fil des slices par Backend et Frontend. Le sélecteur de budget MANAGER reste une projection sans soldes. Les projections FINANCE contiennent les valeurs et ratios nécessaires à la décision. Un dénominateur nul donne un ratio non applicable.

## Montants et audit

Les montants MAD passent en chaînes décimales, avec deux décimales en réponse. Les quantités sont représentées en chaînes décimales exactes. Le serveur valide les bornes et les décimales significatives avant persistance, calcule chaque total de ligne avec `HALF_UP` à deux décimales et somme les lignes arrondies. Les bornes V2 sont de 999 999 999,999 pour les quantités et 999 999 999 999,99 MAD pour les montants. [Règles monétaires V2](../business-rules.md#quantités-unités-et-calculs-monétaires)

Les blocages `BUDGET_INSUFFICIENT` et `CEILING_EXCEEDED` répondent `409` après commit de la seule trace. FINANCE voit le manque budgétaire autorisé. BUYER voit le plafond, le total tenté et l’excès du dossier, sans solde global. Un échec de l’audit ou un commit incertain suit le chemin d’erreur technique. [Commit et audit](transactions.md#résultats-commit-et-vérifications)

## Pagination, filtres et tri

`page=0`, `size=20` par défaut, maximum `100`. Une page vide répond `200` avec la même structure `items`, `page`, `size`, `totalItems`, `totalPages`. Le tri accepte uniquement les champs et les directions prévus par la ressource. L’UUID départage les valeurs égales. Les filtres invalides, y compris une plage de dates inversée, donnent `400`.

| Ressource | Filtres de départ | Tri de départ |
| --- | --- | --- |
| Comptes et départements | Rôle, département, activité ou recherche selon la ressource | Identifiant de compte ou nom de département |
| Catégories et fournisseurs | Recherche, activité selon le rôle | Nom |
| Budgets | Département, exercice | Exercice |
| Demandes et commandes | Statut, référence, dates et département selon la liste et le rôle | Date de création de demande ou référence de commande |
| Historiques | Date et type d’événement autorisé | Horodatage décroissant |

Appliquer le périmètre avant filtres, pagination, compteurs et agrégats. Les résumés et projections héritent des mêmes droits. BUYER perd l’accès à un dossier annulé sans commande. Un brouillon retiré ne compte pas comme commande pour cette règle.

## Réponses d’erreur

Le web et les points d’entrée de Spring Security partagent `ProblemDetail` en `application/problem+json`, avec `type`, `title`, `status`, `detail`, `instance`, un `code` stable et, selon le cas, des erreurs par champ. Les détails ne divulguent ni valeurs sensibles ni propriétaire d’une ressource hors périmètre. [Spring MVC](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html) · [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457.html)

| HTTP | Cas |
| --- | --- |
| `400`, `413`, `415` | Requête, champ ou filtre invalide, taille de fichier dépassée, format ou type non pris en charge. |
| `401`, `403`, `404` | Authentification invalide avec challenge Bearer sur les routes protégées par Bearer, rôle ou CSRF refusé, et même réponse pour ressource absente ou hors périmètre. Une incompatibilité d’identité sur une ressource visible est un refus d’autorisation. |
| `409` | État incompatible, doublon, version obsolète, session attendue différente ou blocage audité. |
| `429` | Limitation du login, avec `Retry-After`. |
| `500`, `503` | Erreur technique ou indisponibilité transitoire. `503 OUTCOME_UNKNOWN` indique un commit incertain et invite à relire l’état. Aucun rejeu automatique de mutation. |

## Authentification et sessions

- `GET /auth/csrf` répond `204` et amorce `XSRF-TOKEN`. Les POST d’authentification utilisent le cookie et l’en-tête `X-XSRF-TOKEN` sur la même origine HTTPS.
- Le login utilise l’identifiant local `username` et le mot de passe. Login et refresh répondent `200` avec access token, échéance et `sessionId` pour la concordance côté client. Le JWT dure au plus 15 minutes, dans une session fixe de 7 jours. Le refresh est transmis uniquement dans le cookie sécurisé prévu et émis après commit.
- Refresh et logout vérifient le cookie de refresh. `expectedSid` est obligatoire pour logout et pour refresh si l’onglet connaît sa session. Il ne remplace pas la preuve par cookie. Un contexte de session différent donne `409`, une preuve CSRF absente ou invalide donne `403`, et un identifiant attendu requis mais invalide donne `400`. Ces rejets n’émettent aucun `Set-Cookie` ni mutation. Un refresh réutilisé dans une famille active concordante donne `401` après commit de la révocation. Le logout confirmé répond `204` et efface les cookies selon le contrat de sécurité.
- `GET /current-actor` utilise le Bearer et ne renvoie que `userId`, `role` et `departmentId`. Les réponses d’authentification et du contexte acteur sont `Cache-Control: no-store`. [Chaînes de sécurité](security.md#chaînes-de-sécurité-et-navigateur) · [Rotation et révocation](security.md#rotation-révocation-et-ordre-transactionnel)

## Justificatifs et bons PDF

Les actions avec dépôt acceptent `multipart/form-data`, une partie JSON et une partie fichier. Un devis de hausse, chaque version de facture et la preuve écrite requise pour l’annulation d’une commande transmise exigent leur pièce. Le bon de livraison et la photo restent facultatifs. Les formats autorisés sont PDF, JPG et PNG, avec limite configurable de **10 Mo par fichier** par défaut.

`GET /purchase-requests/{id}/documents/{documentId}` et `GET /purchase-orders/{id}/documents/{documentId}` contrôlent l’association au parent, y compris à une version historique, et le périmètre avant lecture. La réponse autorisée utilise `Content-Disposition: attachment`, un nom sûr, le type validé, `nosniff` et `no-store`. Les métadonnées restent distinctes du contenu. Le bon PDF utilise les instantanés de confirmation. Son téléchargement ou sa régénération reste indépendant de la transaction financière. [Sécurité des pièces](security.md#justificatifs-et-bons-pdf)

## OpenAPI et Swagger

Compléter OpenAPI par slice avec méthodes, paramètres, rôle et état requis, schémas effectivement livrés, pagination, `ProblemDetail`, Bearer, cookies et CSRF, parties multipart et réponses binaires. Swagger UI et `/v3/api-docs` sont accessibles uniquement en développement via une autorisation explicite. Les appels depuis Swagger suivent les règles d’authentification et de CSRF habituelles. [OpenAPI](https://spec.openapis.org/oas/v3.1.1.html) · [Springdoc](https://springdoc.org/properties.html)
