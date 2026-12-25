# ProcureFlow — Correspondance entre le backlog local et Jira

| Information | Valeur |
|---|---|
| Nom du projet | ProcureFlow |
| Clé du projet | `PROC` |
| URL | [Projet ProcureFlow](https://sekkah.atlassian.net/browse/PROC) |
| Dernière synchronisation vérifiée via MCP | 13 décembre 2026 (`Africa/Casablanca`) |

La liste des tickets, leurs titres et les rattachements des Stories ont été relus dans Jira. Les règles métier et les dépendances ont été comparées avec le [Product Backlog MVP V1.1](user-stories.md). **28 tickets vérifiés sur 28.** Aucun ticket manquant ni erreur d’importation relevés.

## Epics

| Identifiant local | Clé Jira | Titre | URL |
|---|---|---|---|
| EP-01 | PROC-1 | Organisation et accès | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-1) |
| EP-02 | PROC-2 | Catalogue et budgets | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-2) |
| EP-03 | PROC-3 | Demandes et décisions | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-3) |
| EP-04 | PROC-4 | Commandes, annulations et réception | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-4) |
| EP-05 | PROC-5 | Suivi et visibilité | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-5) |

## User Stories

Les références RG renvoient aux [règles métier V1.1](business-rules.md). Les dépendances sont reprises du backlog local, y compris les conditions et l’ordre de livraison des événements.

| Identifiant local | Clé Jira | Titre | Epic parent | Règles métier associées | Dépendances | URL |
|---|---|---|---|---|---|---|
| US-01 | PROC-6 | Accéder à l'application | EP-01 (PROC-1) | RG-ORG-01, RG-ORG-05 | Aucune | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-6) |
| US-02 | PROC-7 | Administrer les utilisateurs et les départements | EP-01 (PROC-1) | RG-ORG-01, RG-ORG-04, RG-ORG-05, RG-ORG-06 | US-01 | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-7) |
| US-03 | PROC-8 | Administrer les produits et les fournisseurs | EP-02 (PROC-2) | RG-ORG-04, RG-ORG-05, RG-CAT-01, RG-CAT-02 | US-01 | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-8) |
| US-04 | PROC-9 | Gérer les budgets annuels | EP-02 (PROC-2) | RG-ORG-04, RG-ORG-05, RG-BUD-01, RG-BUD-02, RG-BUD-03, RG-BUD-08, RG-BUD-09, RG-BUD-10, RG-TRC-02 | US-02 | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-9) |
| US-05 | PROC-10 | Préparer et soumettre une demande | EP-03 (PROC-3) | RG-ORG-02, RG-ORG-05, RG-ORG-06, RG-BUD-09, RG-BUD-10, RG-REQ-01, RG-REQ-02, RG-REQ-03, RG-REQ-04, RG-REQ-09, RG-CAT-01, RG-TRC-02 | US-02, US-03, US-04 | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-10) |
| US-06 | PROC-11 | Décider au stade manager | EP-03 (PROC-3) | RG-ORG-03, RG-ORG-05, RG-ORG-06, RG-REQ-04, RG-REQ-06, RG-REQ-09, RG-TRC-02 | US-05 | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-11) |
| US-07 | PROC-12 | Décider au stade Finance et fixer le plafond | EP-03 (PROC-3) | RG-ORG-03, RG-ORG-04, RG-ORG-05, RG-BUD-02, RG-BUD-04, RG-BUD-05, RG-BUD-08, RG-BUD-10, RG-REQ-05, RG-REQ-06, RG-REQ-09, RG-TRC-02 | US-06 | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-12) |
| US-08 | PROC-13 | Annuler avant approbation financière | EP-03 (PROC-3) | RG-ORG-02, RG-ORG-05, RG-BUD-06, RG-BUD-08, RG-REQ-06, RG-REQ-07, RG-REQ-09, RG-TRC-02 | US-05, US-06 | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-13) |
| US-09 | PROC-14 | Préparer la commande fournisseur | EP-04 (PROC-4) | RG-ORG-04, RG-ORG-05, RG-BUD-05, RG-BUD-09, RG-ORD-01, RG-ORD-02, RG-ORD-03, RG-ORD-08, RG-CAT-02, RG-TRC-02 | US-03, US-07 | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-14) |
| US-10 | PROC-15 | Confirmer la commande sous plafond | EP-04 (PROC-4) | RG-ORG-04, RG-ORG-05, RG-BUD-02, RG-BUD-05, RG-BUD-08, RG-BUD-09, RG-BUD-10, RG-REQ-09, RG-ORD-03, RG-ORD-04, RG-ORD-05, RG-ORD-08, RG-ORD-09, RG-CAT-01, RG-TRC-02 | US-09 | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-15) |
| US-11 | PROC-16 | Annuler un dossier approuvé avant confirmation | EP-04 (PROC-4) | RG-ORG-04, RG-ORG-05, RG-BUD-05, RG-BUD-06, RG-BUD-08, RG-BUD-10, RG-REQ-06, RG-REQ-07, RG-REQ-09, RG-ORD-07, RG-ORD-08, RG-ORD-09, RG-TRC-02 | US-07, US-09 pour le cas avec commande | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-16) |
| US-12 | PROC-17 | Annuler une commande confirmée | EP-04 (PROC-4) | RG-ORG-04, RG-ORG-05, RG-BUD-06, RG-BUD-08, RG-BUD-10, RG-REQ-06, RG-REQ-07, RG-REQ-09, RG-ORD-07, RG-ORD-09, RG-TRC-02 | US-10 | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-17) |
| US-13 | PROC-18 | Enregistrer la réception complète | EP-04 (PROC-4) | RG-ORG-04, RG-ORG-05, RG-BUD-07, RG-BUD-08, RG-BUD-10, RG-REQ-08, RG-REQ-09, RG-ORD-06, RG-ORD-07, RG-ORD-09, RG-CAT-01, RG-TRC-02 | US-10 | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-18) |
| US-14 | PROC-19 | Consulter les dossiers et leur historique | EP-05 (PROC-5) | RG-ORG-01, RG-ORG-02, RG-ORG-03, RG-ORG-04, RG-ORG-05, RG-ORG-06, RG-REQ-08, RG-CAT-02, RG-TRC-02 | US-05 pour la première liste, puis US-04 et US-06 à US-13 pour les événements concernés | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-19) |
| US-15 | PROC-20 | Consulter les tableaux de bord par rôle | EP-05 (PROC-5) | RG-ORG-02, RG-ORG-03, RG-ORG-04, RG-ORG-05, RG-TRC-01 | US-04, US-14 | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-20) |

## Tâches techniques

| Identifiant local | Clé Jira | Titre | URL |
|---|---|---|---|
| TECH-01 | PROC-21 | Préparer le socle backend | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-21) |
| TECH-02 | PROC-22 | Configurer la sécurité backend | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-22) |
| TECH-03 | PROC-23 | Normaliser les contrats API | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-23) |
| TECH-04 | PROC-24 | Réaliser l’interface Angular responsive | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-24) |
| TECH-05 | PROC-25 | Préparer les tests backend et de concurrence | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-25) |
| TECH-06 | PROC-26 | Mettre en place les tests E2E Angular | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-26) |
| TECH-07 | PROC-27 | Préparer Docker, CI et déploiement HTTPS | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-27) |
| TECH-08 | PROC-28 | Tenir l’historique Git du projet | [Ouvrir dans Jira](https://sekkah.atlassian.net/browse/PROC-28) |

## Règles de synchronisation

- Les [documents locaux](project-overview.md) constituent la source de vérité fonctionnelle.
- [Jira](https://sekkah.atlassian.net/browse/PROC) constitue la source de vérité pour le suivi opérationnel des tâches.
- Toute modification fonctionnelle doit être validée humainement avant synchronisation.
- Ce mapping doit être actualisé lorsque de nouveaux tickets sont créés ou que leurs références changent. Les clés et les rattachements sont vérifiés dans Jira avant la mise à jour.
- Aucun ticket ne doit être considéré comme terminé sans validation humaine.
