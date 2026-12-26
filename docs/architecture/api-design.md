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
