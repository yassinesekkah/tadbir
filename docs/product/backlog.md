# Backlog MVP

Livrer par petites tranches intégrées. Chaque story inclut les vérifications adaptées à son risque. La portée et les invariants sont décrits dans les [règles métier](business-rules.md).

## 1. Authentification et administration

### MVP-01 — Ouvrir et fermer une session
En tant qu’utilisateur actif, je souhaite me connecter et me déconnecter afin d’accéder à mon espace de travail.

- Des identifiants valides ouvrent l’espace autorisé. Un compte inactif ou des identifiants invalides sont refusés.
- Le JWT d’accès dure au plus 15 minutes. Le renouvellement et le rechargement restaurent une session valide sans ressaisie des identifiants. La session expire au plus tard 7 jours après sa création.
- Le JWT d’accès est vérifié de manière stateless par Spring Security (signature, claims et rôle sans consultation de la base). Le logout et la désactivation révoquent immédiatement la session et empêchent tout renouvellement ; un JWT déjà émis reste borné à son expiration (15 minutes au plus). Un renouvellement sans preuve CSRF est refusé. Deux renouvellements concurrents du même token produisent au plus un nouveau JWT ; le rejeu révoque la session et bloque tout renouvellement ultérieur. Un accès direct hors périmètre est refusé.

### MVP-02 — Gérer les comptes et les départements
En tant qu’ADMIN, je souhaite gérer les départements et les comptes afin d’affecter chaque utilisateur à son périmètre.

- Chaque compte a un rôle et un département. Deux MANAGER actifs peuvent appartenir au même département.
- La désactivation révoque les sessions actives et bloque toute connexion ou renouvellement ; un JWT déjà émis expire au plus tard sous 15 minutes. La réactivation exige une nouvelle connexion.
- La désactivation ou le changement de rôle du dernier ADMIN actif est refusé, y compris en cas d'opérations concurrentes.

## 2. Référentiels et budgets

### MVP-03 — Gérer les fournisseurs
En tant que BUYER, je souhaite gérer et réutiliser les fiches fournisseurs afin de renseigner le fournisseur de la commande et de la facture.

- BUYER peut créer, consulter et modifier une fiche. Une commande référence une fiche existante.
- Une modification de fiche conserve le rattachement historique des commandes et factures.

### MVP-04 — Créer et consulter les budgets
En tant que FINANCE, je souhaite créer un budget par département et exercice afin de suivre les crédits.

- Un second budget pour le même couple est refusé.
- La vue affiche l’alloué, l’engagé, le consommé et le disponible calculé.

## 3. Demandes d’achat

### MVP-05 — Préparer, soumettre et suivre une demande
En tant que MANAGER, je souhaite préparer et soumettre un besoin afin d’obtenir une décision financière.

- La demande contient des lignes libres et un budget éligible. Une demande vide ou une ligne invalide est refusée à la soumission.
- La soumission fige la demande et ne réserve aucun crédit. La liste et le détail restent limités au département.

### MVP-06 — Approuver ou refuser une demande
En tant que FINANCE, je souhaite décider d’une demande soumise afin de réserver les crédits nécessaires.

- L’approbation réserve exactement l’estimation. Un disponible insuffisant ne change ni l’état ni les soldes.
- Le refus exige un motif. Deux approbations concurrentes ne rendent jamais le disponible négatif.

## 4. Commandes et réception

### MVP-07 — Préparer et confirmer la commande
En tant que BUYER, je souhaite préparer et confirmer la commande afin de fixer l’achat et obtenir le bon.

- Une seule commande et un seul fournisseur sont autorisés par demande approuvée. Un total supérieur au plafond est refusé.
- La confirmation fige les données, libère l’excédent une fois et rend le bon consultable ou téléchargeable.

### MVP-08 — Annuler un achat avec libération sûre
En tant que FINANCE, je souhaite annuler un achat abandonné afin de libérer ses crédits lorsqu’aucun paiement ne reste dû.

- Avant confirmation, l’annulation motivée libère la réservation une fois et ferme le brouillon éventuel.
- Après confirmation, l’annulation exige le motif et la preuve datée. Une facture, une réception conforme ou une obligation ouverte la bloque.

### MVP-09 — Enregistrer la réception
En tant que MANAGER, je souhaite enregistrer une réception ou signaler un écart afin que FINANCE puisse établir le service fait.

- La réception conforme relève du département concerné et n’est confirmée qu’une fois.
- Un signalement ouvert et motivé bloque la clôture. La résolution est tracée avant la confirmation conforme.

## 5. Contrôle financier

### MVP-10 — Déposer et corriger la facture
En tant que BUYER, je souhaite déposer la facture et corriger un refus afin de présenter une pièce exploitable.

- Le dépôt exige une commande confirmée non terminale et un justificatif. Une clé fournisseur et numéro ne peut appartenir qu’à une commande.
- Après refus, une correction ouvre une version courante et laisse la version refusée et son motif accessibles.

### MVP-11 — Contrôler la facture et clôturer
En tant que FINANCE, je souhaite contrôler la facture et clôturer le dossier afin d’imputer la dépense.

- Sans réception conforme, version courante examinée, fournisseur et montant concordants, la validation échoue.
- Un refus motivé laisse l’engagement en place. Une validation consomme exactement cet engagement une seule fois et laisse le disponible inchangé.

## 6. Mise en production

### MVP-12 — Utiliser le parcours sur l’environnement de production
En tant que responsable de l’entreprise, je souhaite utiliser Tadbir sur un environnement sécurisé afin de suivre un achat complet avec les quatre rôles.

- Après installation sur une base vide, l’opérateur initialise ADMIN et coupe le bootstrap.
- Un scénario sous HTTPS couvre le parcours jusqu’à la clôture et un refus d’accès hors périmètre. Les instructions de sauvegarde et de restauration sont vérifiées.

## Tâches techniques

- Configurer le bootstrap mono-instance et la sécurité JWT, puis vérifier révocation et droits serveur.
- Adapter le schéma par migrations successives et vérifier sur PostgreSQL les rollback, doublons et décisions financières concurrentes.
- Intégrer les vues Angular au fil des stories et vérifier le parcours principal dans le navigateur.
- Préparer Docker, le pipeline CI/CD, la configuration HTTPS, l’injection de secrets, la sauvegarde et la restauration.
