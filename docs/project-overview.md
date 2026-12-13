ProcureFlow — Périmètre fonctionnel MVP
Version : 1.1 — référence fonctionnelle du MVP, choix B (plafond financier strict) validé par le porteur du projet ; à valider par le formateur. Remplace la V1.0.
1. Contexte et problématique
   Dans une entreprise, les demandes d'achat peuvent être dispersées entre e-mails, fichiers Excel et échanges informels. Cela peut compliquer le suivi des validations, des commandes et du budget restant. ProcureFlow propose un processus interne centralisé, depuis l'expression du besoin jusqu'à la réception complète de la commande.
2. Objectifs
- Centraliser les demandes d'achat et leur suivi.
- Appliquer une validation hiérarchique puis financière.
- Empêcher le dépassement des budgets et des montants autorisés par Finance.
- Suivre les commandes fournisseurs et leur réception.
- Donner une visibilité adaptée à chaque rôle sur les demandes et les budgets.
- Conserver un historique des décisions et des mouvements budgétaires.
3. Acteurs
   Rôle	Besoin principal
   EMPLOYEE	Créer, soumettre, suivre et annuler ses propres demandes avant approbation financière.
   MANAGER	Examiner, valider ou rejeter les demandes de son département.
   FINANCE	Administrer les budgets, valider les demandes, fixer le plafond financier initial et annuler les demandes approuvées non commandées.
   BUYER	Administrer les produits et fournisseurs, préparer et confirmer les commandes, annuler les commandes confirmées non reçues et confirmer leur réception.
   ADMIN	Administrer les utilisateurs, leurs rôles et les départements, sans droit de validation métier.


4. Fonctionnalités indispensables
- Authentification, autorisation par rôle et contrôle d'appartenance.
- Gestion des utilisateurs et départements, avec au maximum un manager actif par département.
- Gestion des produits et fournisseurs.
- Budgets annuels par département, engagements, consommation et solde disponible.
- Demandes d'achat comportant au moins une ligne à la soumission.
- Validation manager puis Finance, rejet et annulation selon les règles métier.
- Bon de commande associé à une demande approuvée, reprenant les produits et quantités autorisés.
- Confirmation de commande limitée au montant initial approuvé par Finance ; libération de la différence si le total réel est inférieur.
- Réception complète et clôture avec conversion de l'engagement en consommation.
- Historique des actions importantes, tableaux de bord simples et listes filtrées selon les droits de l'utilisateur.
  Parcours nominal
1. L'employé prépare puis soumet une demande. L'exercice budgétaire est fixé à la soumission.
2. Le manager actif du département valide le besoin.
3. Finance approuve le montant estimé et réserve le budget correspondant.
4. L'acheteur prépare une commande avec un seul fournisseur et les prix réels. Si le total dépasse le plafond financier initial, la confirmation est bloquée, même si le budget disponible suffit. L’acheteur peut réduire le total ou changer de fournisseur ; sinon Finance annule le dossier et l’employé crée une nouvelle demande.
5. L'acheteur confirme la commande ; le montant engagé est ramené au montant réel si celui-ci est inférieur au plafond ; sinon il reste inchangé.
6. L'acheteur confirme la réception complète ; la demande est clôturée et le montant engagé devient consommé.
5. Hors périmètre du MVP
   Réceptions partielles, facturation, rapprochement à trois pièces (three-way matching), gestion de stock, comptabilité générale, paiements, multi-entreprise, multi-devise, nouvelle validation financière ou augmentation du plafond sur un dossier déjà approuvé (option C, évolution éventuelle), appels d'offres, gestion fiscale et association de référencement produit-fournisseur. Les notifications par e-mail et l'export PDF des bons de commande restent optionnels et ne doivent pas retarder le MVP.
6. Hypothèses et conventions de simplification
- Une seule entreprise ; un département et un rôle par utilisateur ; un budget par département et exercice.
- Une demande génère au maximum une commande ; un fournisseur par commande. L'acheteur est responsable de choisir un fournisseur capable de livrer toutes les lignes.
- Réception complète uniquement. Les montants sont exprimés en MAD, TTC, sans calcul distinct de TVA.
- La consommation budgétaire à la réception est une convention interne du MVP, pas une écriture comptable ni une preuve de paiement.
- Un dossier reste rattaché à son budget de soumission, même si son traitement se termine l'année suivante. Aucun transfert entre exercices ni processus de clôture comptable.
- Le plafond financier est fixé par la validation initiale de Finance et ne peut plus être augmenté sur ce dossier. Une nouvelle demande, si nécessaire, suit le circuit complet de validation hiérarchique et financière. Les produits et quantités approuvés ne changent pas dans la commande.
7. Contraintes du fil rouge YouCode
   Travail individuel et historique Git régulier. Socle : Spring Boot, Spring Modulith, Spring Data JPA, Spring Security, JWT et refresh token, PostgreSQL (choix du projet), DTO, validation, ProblemDetail, pagination, Flyway, profils dev/prod, secrets hors Git, Actuator et auditing ; Angular responsive, guards, intercepteur et tests E2E ; tests backend unitaires et d'intégration avec Testcontainers, JaCoCo 60 % ; Docker, GitHub Actions et HTTPS sur hébergeur validé. Le brief demande JUnit 5 et Mockito : vérifier la compatibilité du socle installé avant de le figer. La présence actuelle de JUnit 6 et Spring Modulith 2.2.0-M1 reste un point technique à arbitrer ; aucune version n'est modifiée par ce document.

Le brief fixe les jalons suivants : cahier des charges 11/12/2026, conception 25/12/2026, backend 29/01/2027, frontend 26/02/2027, déploiement 12/03/2027, rapport et soutenance 17/03/2027. Confirmer tout calendrier actualisé auprès du formateur. Les wireframes desktop/mobile, backlog Jira/Trello, UML et schéma d'architecture sont des livrables distincts à produire.
8. Documents de référence
- business-rules.md : règles métier identifiées, transitions, permissions et scénarios de validation.
- À produire ensuite : backlog, UML, architecture, stratégie de tests et décisions d'architecture (ADR), puis configuration des agents et Skills.
  Source des contraintes pédagogiques : brief YouCode « Projet fil rouge », tel que repris dans la V0.1. Le périmètre ProcureFlow relève de la conception du projet, et non d'une exigence du brief.
9. Utilisation par les agents IA
   Le périmètre et les règles métier constituent la référence fonctionnelle. Une modification de périmètre, une contradiction ou une règle absente doit être signalée au porteur du projet avant implémentation. Les agents ne doivent pas inventer de comportement métier. Les détails techniques et critères d'acceptation seront précisés dans des documents séparés.