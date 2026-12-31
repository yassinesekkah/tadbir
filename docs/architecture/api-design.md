# API REST du MVP

Les ressources ci-dessous définissent la cible. Préciser les DTO, les filtres et les erreurs dans la tranche qui livre le contrat. Les contrôles suivent les [règles métier](../product/business-rules.md) et la [sécurité](security.md).

| Ressource sous /api | Opérations |
| --- | --- |
| /auth/csrf, /auth/login | Obtenir le jeton CSRF et se connecter. Le login retourne le JWT d’accès et pose le cookie de renouvellement. |
| /auth/session/refresh, /auth/session/logout | POST protégés par CSRF. Renouveler ou restaurer l’accès à partir du cookie, ou révoquer la session. |
| /current-actor | Identité et droits courants via JWT Bearer. |
| /users, /departments | Administration des comptes et départements. Actions explicites d’activation et de désactivation. |
| /suppliers, /budgets | Gestion des fournisseurs, création et consultation des budgets. |
| /purchase-requests | Brouillon, soumission, décision FINANCE, annulation, liste et détail. |
| /purchase-requests/{id}/order | Commande unique, préparation, confirmation, bon et réception. |
| /purchase-requests/{id}/order/invoice | Dépôt, justificatif, correction après refus et décision FINANCE sur une version identifiée. La validation clôture le dossier. |

Modéliser les transitions avec des actions explicites. Utiliser ProblemDetail pour les erreurs, avec un code stable pour les refus métier. Renvoyer une erreur d’état en cas de décision concurrente incompatible. Appliquer le filtre d’accès côté serveur avant tout retour de données. La consultation des pièces suit le même périmètre que le dossier.

## Contrat ADMIN pour TAD-8

Toutes les routes prennent le JWT Bearer d'un compte ADMIN. Les listes renvoient des tableaux JSON, triés par nom pour les départements et par identifiant de connexion pour les comptes.

| Méthode et route | Corps de requête | Succès |
| --- | --- | --- |
| `GET /api/departments`, `GET /api/departments/{id}` | — | `200`, département(s) `{id, name}` |
| `POST /api/departments` | `{name}` | `201`, département et en-tête `Location` |
| `PUT /api/departments/{id}` | `{name}` | `200`, département renommé |
| `GET /api/users`, `GET /api/users/{id}` | — | `200`, compte(s) `{id, username, fullName, role, departmentId, active}` |
| `POST /api/users` | `{username, fullName, role, departmentId, password}` | `201`, compte actif et en-tête `Location` |
| `PUT /api/users/{id}` | `{username, fullName, role, departmentId}` | `204` |
| `POST /api/users/{id}/activate`, `POST /api/users/{id}/deactivate` | — | `204`, y compris si le compte a déjà le statut demandé |

Les identifiants de ressources sont des UUID. Les rôles acceptés sont `ADMIN`, `MANAGER`, `FINANCE` et `BUYER`. Le mot de passe est fourni à la création, non blanc, limité à 72 octets UTF-8. La modification du profil conserve le mot de passe et le statut courant. La désactivation révoque toutes les sessions de renouvellement du compte et la réactivation exige une nouvelle connexion. Un JWT déjà émis conserve son échéance de 15 minutes maximum.

Le dernier ADMIN actif ne peut pas être désactivé ni se voir attribuer un autre rôle. Cette règle s'applique aussi en cas d'opérations concurrentes.

Les codes `ProblemDetail` sont `INVALID_REQUEST` (`400`), `AUTHENTICATION_REQUIRED` (`401`), `ACCESS_DENIED` (`403`), `ACCOUNT_NOT_FOUND` ou `DEPARTMENT_NOT_FOUND` (`404`) et `USERNAME_ALREADY_EXISTS` ou `LAST_ACTIVE_ADMIN` (`409`).
