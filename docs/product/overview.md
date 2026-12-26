# Tadbir — MVP

Tadbir suit les achats internes d’une entreprise, de la demande jusqu’à l’imputation de la facture. La première version vise un parcours utilisable en production, livré par tranches verticales.

| Rôle | Responsabilités |
| --- | --- |
| ADMIN | Gérer les comptes, leur statut, leur rôle, leur département et les départements. |
| MANAGER | Créer et soumettre les demandes de son département, suivre les dossiers, signaler une non-conformité et confirmer la réception conforme. |
| FINANCE | Créer et consulter les budgets, décider des demandes, contrôler les factures et imputer les dépenses. Autoriser les annulations admissibles. |
| BUYER | Gérer les fournisseurs, préparer et confirmer les commandes, consulter leurs bons et déposer ou corriger les factures. |

MANAGER soumet une demande à FINANCE. L’approbation réserve l’estimation. BUYER prépare une commande auprès d’un fournisseur. Sa confirmation libère l’écart avec la réservation. La réception conforme et la facture validée permettent à FINANCE de clôturer et de consommer le montant engagé. Chaque rôle dispose de listes et de détails adaptés.

Les commandes multiples, les hausses de plafond, les réceptions partielles, le suivi avancé des incidents, les tableaux de bord avancés et les notifications automatiques sont reportés.

Les [règles](business-rules.md) et le [backlog](backlog.md) complètent le périmètre actif. Les maquettes Stitch guident les choix visuels. Les livrables académiques documentent la formation.
