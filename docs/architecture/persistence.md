# Persistance PostgreSQL

Spring Data JPA reste dans les adapters de persistance. Les types métier sont distincts des entités JPA. Flyway ajoute des migrations successives selon les tranches livrées.

- Organisation : départements, comptes et sessions révocables.
- Référentiels : fournisseurs et budgets, avec unicité département et exercice.
- Achat : demande et lignes libres, une commande par demande, fournisseur référencé, réception et version de facture examinée.
- Factures : versions et justificatifs protégés, unicité durable du numéro normalisé par fournisseur entre commandes. Une correction peut réutiliser la clé de sa commande.
- Historique : informations nécessaires à la consultation des dossiers, des décisions et des documents figés.

Stocker les montants en décimal et conserver les clés étrangères et contraintes d’unicité. Les données historiques utiles au bon de commande et à la facture restent consultables après modification d’une fiche.

Réutiliser auth_sessions et refresh_tokens de la migration Flyway V2. Le schéma conserve une échéance fixe de 168 heures, la révocation, l’empreinte des tokens et un seul token non consommé par session. Persister la consommation de l’ancien token avant d’insérer le suivant pour respecter l’index unique. Vérifier ce chemin sur PostgreSQL pendant la tranche d’authentification. La contrainte actuelle d’un MANAGER actif par département diffère de la cible et relève d’une migration ultérieure. [Règles métier](../product/business-rules.md)
