ProcureFlow — Règles métier MVP
Version : 1.1 — choix B (plafond financier strict) validé par le porteur du projet ; remplace la V1.0 après revue Architect et QA. Les identifiants RG de la V0.1 sont conservés pour la traçabilité. Les précisions de conception signalées en section 7 doivent être confirmées avant implémentation.
1. Organisation et droits
   ID	Règle
   RG-ORG-01	Chaque utilisateur possède exactement un rôle et appartient à un département. Un compte inactif ne peut pas utiliser l'application ; son historique reste conservé.
   RG-ORG-02	Seul EMPLOYEE crée des demandes. Il accède uniquement à ses propres demandes et ne choisit ni un autre demandeur ni un autre département. Le département du dossier est fixé à sa création. Un changement ultérieur d'affectation n'altère pas les dossiers existants.
   RG-ORG-03	Un manager accède aux demandes de son département et ne valide que celles de ce département. Aucun utilisateur ne valide sa propre demande, même après un changement de rôle.
   RG-ORG-04	Finance consulte les demandes et budgets de tous les départements. BUYER accède uniquement aux demandes financièrement approuvées ou à leurs dossiers de commande (historique inclus), avec les données nécessaires à sa mission. ADMIN administre l'organisation, sans hériter des droits de validation métier.
   RG-ORG-05	Les contrôles de rôle et d'appartenance sont imposés par le backend pour toute opération, y compris les accès par ID, les listes, les filtres et les agrégats des tableaux de bord.
   RG-ORG-06	Un département possède au maximum un manager actif. La soumission exige un manager actif. En cas de remplacement, le manager actif du département concerné reprend les demandes en attente. Sans manager actif, aucune validation hiérarchique n'est possible.


Matrice des permissions métier
— signifie non autorisé. Toutes les actions exigent un compte actif et le respect des préconditions métier.
Action	EMPLOYEE	MANAGER	FINANCE	BUYER	ADMIN
Créer, modifier un brouillon, soumettre	Ses demandes	—	—	—	—
Consulter les demandes	Les siennes	Son département	Toutes	Approuvées financièrement / dossiers de commande	—
Valider / rejeter au stade manager	—	Son département	—	—	—
Valider / rejeter au stade Finance	—	—	Oui	—	—
Annuler avant approbation Finance	Ses demandes	—	—	—	—
Annuler après approbation, avant confirmation	—	—	Oui	—	—
Créer, modifier un brouillon de commande, confirmer	—	—	—	Oui	—
Annuler une commande confirmée / réceptionner	—	—	—	Oui	—
Gérer les budgets	—	—	Oui	—	—
Gérer les produits et fournisseurs	—	—	—	Oui	—
Gérer les utilisateurs et départements	—	—	—	—	Oui


Précision proposée : les employés peuvent consulter le catalogue actif pour préparer leurs demandes ; Finance consulte toutes les données nécessaires à son contrôle ; aucun solde budgétaire global n'est exposé par défaut aux autres rôles. L'acheteur voit notamment le plafond autorisé, le total réel et le blocage éventuel pour dépassement du plafond. Les vues détaillées seront précisées dans les User Stories.
2. Budget
   ID	Règle
   RG-BUD-01	Un seul budget existe par département et exercice. Finance crée et ajuste le montant alloué.
   RG-BUD-02	Disponible = alloué - engagé - consommé. Tous les montants sont non négatifs. Le disponible ne peut jamais être négatif.
   RG-BUD-03	L'allocation ne peut être diminuée en dessous de la somme engagée et consommée.
   RG-BUD-04	La validation financière initiale réserve le total estimé de la demande ; si le disponible est insuffisant, l'opération échoue et aucun état ni montant n'est modifié.
   RG-BUD-05	Une demande approuvée possède un seul engagement budgétaire. Il correspond initialement au montant estimé approuvé, qui constitue le plafond financier immuable du dossier ; à confirmation, il correspond au montant réel de la commande, inférieur ou égal au plafond. Les montants estimé, autorisé et réellement commandé sont conservés séparément, même lorsque les deux premiers sont égaux.
   RG-BUD-06	L'annulation avant approbation Finance n'a aucun effet budgétaire. Après approbation, l'annulation libère exactement l'engagement actif, une seule fois.
   RG-BUD-07	La réception complète transforme l'engagement actif en consommation : engagé diminue, consommé augmente du même montant ; le disponible reste inchangé.
   RG-BUD-08	Les validations, ajustements, annulations et réceptions sont atomiques avec les changements d'état associés. Des opérations concurrentes ne doivent jamais provoquer un dépassement, une double réservation, une double libération ou une double consommation.
   RG-BUD-09	Les montants sont exprimés en MAD TTC. Les prix unitaires estimés et réels sont strictement positifs ; les valeurs comportant plus de deux décimales significatives sont refusées (pas d'arrondi silencieux). Calculs décimaux exacts avec BigDecimal en Java, sans flottants binaires. Les valeurs comme 12,340 sont équivalentes à 12,34.
   RG-BUD-10	L'exercice est fixé à la soumission selon la date de référence de l'entreprise. La soumission est bloquée si le budget du département pour cet exercice n'existe pas. Toutes les opérations, y compris après changement d'année, utilisent ce même budget ; aucun transfert entre exercices. Finance peut ajuster ce budget selon RG-BUD-03.


Exemple : alloué 100 000 MAD, consommé 45 000 MAD, engagé 30 000 MAD, disponible 25 000 MAD. Une approbation de 20 000 MAD donne un engagé de 50 000 MAD et un disponible de 5 000 MAD. La réception de cette commande donne un engagé de 30 000 MAD, un consommé de 65 000 MAD et un disponible de 5 000 MAD, si son prix réel est identique à l'estimation.
3. Demande d'achat
   ID	Règle
   RG-REQ-01	Une demande naît en DRAFT, avec une référence unique, son demandeur, son département, son objet et sa date.
   RG-REQ-02	Seul le demandeur peut modifier son brouillon. La soumission exige un manager actif, un budget existant pour l'exercice, au moins une ligne, un produit actif par ligne, une quantité entière strictement positive et un prix unitaire estimé strictement positif conforme à RG-BUD-09.
   RG-REQ-03	Le total estimé est calculé par le système : somme des quantités multipliées par les prix unitaires estimés. Il n'est pas fourni comme valeur de confiance par le client.
   RG-REQ-04	Une demande soumise ne peut plus être modifiée directement. Seul le manager autorisé valide ou rejette une demande SUBMITTED.
   RG-REQ-05	Seul Finance valide ou rejette une demande MANAGER_APPROVED. La validation réserve le budget dans la même opération. Le montant approuvé constitue le plafond immuable du dossier ; aucune hausse ultérieure n’est autorisée (RG-ORD-08).
   RG-REQ-06	Tout rejet exige un motif non vide après suppression des espaces en début et fin. REJECTED et CANCELLED sont terminaux ; pour recommencer, créer une nouvelle demande.
   RG-REQ-07	Le demandeur peut annuler ses demandes DRAFT, SUBMITTED ou MANAGER_APPROVED. Finance peut annuler une demande APPROVED tant qu'aucune commande confirmée n'existe ; si une commande brouillon existe, elle est également annulée dans la même transaction. Après confirmation, seul l'acheteur peut annuler la commande avant réception. Toute annulation hors DRAFT exige un motif non vide.
   RG-REQ-08	Une demande clôturée est immuable. Les actions importantes conservent l'auteur, la date et le motif lorsque requis, selon RG-TRC-02.
   RG-REQ-09	Toute action de transition répétée ou incompatible avec l'état actuel est refusée sans effet métier supplémentaire. Le contrat HTTP sera défini ultérieurement.


Transitions autorisées
État initial	Action	État final	Acteur	Effet budgétaire
DRAFT	Soumettre	SUBMITTED	Demandeur	Aucun ; budget de référence fixé
SUBMITTED	Valider	MANAGER_APPROVED	Manager autorisé	Aucun
SUBMITTED	Rejeter	REJECTED	Manager autorisé	Aucun
MANAGER_APPROVED	Valider et réserver	APPROVED	Finance	Réservation du total estimé
MANAGER_APPROVED	Rejeter	REJECTED	Finance	Aucun
DRAFT / SUBMITTED / MANAGER_APPROVED	Annuler	CANCELLED	Demandeur	Aucun
APPROVED	Annuler avant confirmation	CANCELLED	Finance	Libération ; commande DRAFT annulée si présente
APPROVED	Confirmer la commande	ORDERED	Acheteur	Libération éventuelle de la différence
ORDERED	Annuler la commande avant réception	CANCELLED	Acheteur	Libération
ORDERED	Réception complète	CLOSED	Acheteur	Conversion en consommation


Toute transition non listée est interdite. CLOSED, REJECTED et CANCELLED sont terminaux. En cas d'échec, l'état et les montants restent inchangés.
4. Commandes fournisseurs et réception
   ID	Règle
   RG-ORD-01	Seul un acheteur crée une commande pour une demande APPROVED. Une demande génère au maximum une commande, avec référence unique et un fournisseur actif. L'acheteur choisit un fournisseur capable de livrer toutes les lignes ; aucun référencement produit-fournisseur n'est modélisé.
   RG-ORD-02	La commande reprend exactement les produits et quantités approuvés. L'acheteur peut modifier les prix unitaires réels et choisir un autre fournisseur actif tant que la commande est DRAFT. L'estimation initiale est conservée.
   RG-ORD-03	La création ou modification d'une commande DRAFT ne change pas l'engagement. Le plafond et l’engagement initial restent inchangés jusqu’à confirmation ou annulation. La confirmation exige une demande APPROVED, une commande DRAFT non vide, des produits et un fournisseur actifs, des quantités conformes et des prix unitaires réels valides.
   RG-ORD-04	À la confirmation, le total réel ne peut dépasser le plafond initial approuvé par Finance, même si le budget dispose d'un solde suffisant. Si le total réel est inférieur au plafond, la différence est libérée ; s'il est égal, aucun ajustement. Tout dépassement bloque la confirmation selon RG-ORD-08.
   RG-ORD-05	La confirmation rend la commande et ses lignes immuables hors transitions métier, et fait passer la demande à ORDERED. Le total réel est calculé par le système.
   RG-ORD-06	Seule une commande CONFIRMED peut être réceptionnée intégralement, une seule fois. La date de réception est enregistrée, l'état devient RECEIVED, la demande devient CLOSED et l'engagement devient CONSUMED. La désactivation ultérieure du fournisseur ou d'un produit ne bloque pas cette réception.
   RG-ORD-07	Une commande CONFIRMED peut être annulée par l'acheteur avant réception avec motif ; l'annulation rend la demande et la commande CANCELLED et libère l'engagement. Une commande DRAFT est annulée par Finance avec sa demande. Une commande RECEIVED ne peut pas être annulée.
   RG-ORD-08	Si le total réel d'une commande DRAFT dépasse le plafond financier initial, la confirmation est interdite, même si le budget disponible couvre la différence. Le brouillon peut conserver ce total pour permettre à l'acheteur de corriger les prix ou de choisir un autre fournisseur actif. Ni l'acheteur ni Finance ne peuvent augmenter le plafond de ce dossier. Si le dépassement ne peut pas être résolu, Finance annule la demande et son éventuelle commande DRAFT avec libération de l'engagement ; l'employé crée une nouvelle demande qui suit le circuit complet manager puis Finance. Le refus de confirmation ne change ni statut ni montant budgétaire.
   RG-ORD-09	Une confirmation ou réception répétée est refusée sans effet supplémentaire. En cas de confirmation et annulation concurrentes, ou de réception et annulation concurrentes, seule une transition incompatible peut réussir. Toute opération doit revérifier l'état courant au moment de sa validation.


Transitions commande
État initial	Action	État final	Acteur
Aucune commande	Créer (demande APPROVED)	DRAFT	Acheteur
DRAFT	Modifier prix / fournisseur	DRAFT	Acheteur
DRAFT	Confirmer (total ≤ plafond)	CONFIRMED	Acheteur
DRAFT	Annuler avec la demande	CANCELLED	Finance
CONFIRMED	Réception complète	RECEIVED	Acheteur
CONFIRMED	Annuler	CANCELLED	Acheteur


RECEIVED et CANCELLED sont terminaux. Une commande annulée n'est pas remplacée dans le même dossier.
Exemple de plafond financier strict (option B)
Finance approuve une estimation de 30 000 MAD. Le plafond et l'engagement initial valent 30 000 MAD.
Total réel de la commande	Résultat à la confirmation	Effet budgétaire
28 000 MAD	Autorisée si toutes les autres conditions sont satisfaites	Libération de 2 000 MAD ; engagement actif de 28 000 MAD.
30 000 MAD	Autorisée si toutes les autres conditions sont satisfaites	Engagement inchangé.
32 000 MAD	Bloquée, même si le budget disponible est suffisant	Aucun mouvement ; engagement de 30 000 MAD conservé.


La saisie d'un prix en DRAFT n'entraîne aucun mouvement budgétaire. L'acheteur peut corriger le total ou changer de fournisseur avant confirmation. Si cela ne suffit pas, Finance annule le dossier avec son éventuelle commande DRAFT et libère l'engagement ; l'employé crée une nouvelle demande soumise à toutes les validations normales. Aucune augmentation du plafond n'est autorisée sur le dossier initial. À la réception complète d'une commande confirmée, l'engagement réel devient consommé.
5. Catalogue et traçabilité
   ID	Règle
   RG-CAT-01	Les produits et fournisseurs utilisés dans des dossiers historiques ne sont pas supprimés physiquement ; ils sont désactivables. Un produit inactif bloque la soumission et, comme un fournisseur inactif, la confirmation de commande. Après confirmation, la réception reste possible.
   RG-CAT-02	Les références et prix historiques des demandes et commandes ne sont pas recalculés après une modification du catalogue.
   RG-TRC-01	Les tableaux de bord respectent les mêmes droits d'accès que les dossiers sources.
   RG-TRC-02	L'historique des actions importantes conserve l'action, l'identité de l'auteur, la date et l'heure, l'ancien et le nouveau statut si applicables, le motif lorsque requis et les montants avant/après pour les décisions budgétaires. Sont concernés au minimum : création et soumission de demande, validations, rejets, annulations, création et confirmation de commande, réception et ajustements d'allocation. L'historique métier des actions réussies est conservé avec leurs effets ; un refus financier explicite est également tracé. Le modèle technique sera décidé en conception.


6. Scénarios prioritaires pour validation
   Scénario	Règles	Attendu
   Demande de 25 000 MAD pour un disponible de 25 000 MAD	RG-BUD-04	Approbation réussie, disponible zéro.
   Demande de 25 000,01 MAD pour un disponible de 25 000 MAD	RG-BUD-04	Refus sans changement.
   Deux approbations concurrentes de 20 000 MAD pour un disponible de 30 000 MAD	RG-BUD-08	Une seule réussit ; disponible final 10 000 MAD.
   DRAFT vide, quantité nulle/négative, produit inactif ou prix nul/négatif à la soumission	RG-REQ-02	Refus de soumission.
   Prix 10,001 MAD / 10,010 MAD	RG-BUD-09	Premier refusé ; second accepté comme 10,01 MAD.
   Engagement 12 000 MAD, commande réelle 10 000 MAD	RG-ORD-04	Libération de 2 000 MAD à confirmation.
   Plafond 12 000 MAD, commande réelle 12 000,01 MAD, solde suffisant	RG-ORD-04	Confirmation bloquée même si le solde disponible couvre la différence ; plafond et engagement inchangés.
   Plafond 12 000 MAD, commande réelle 15 000 MAD, disponible 2 000 MAD	RG-ORD-08	Confirmation refusée ; commande DRAFT, plafond et engagement inchangés.
   Même hausse avec disponible 3 000 MAD ou davantage	RG-ORD-08	Confirmation toujours refusée ; aucune augmentation de plafond possible, même par Finance.
   Brouillon au-dessus du plafond, puis prix corrigé au plafond exact	RG-ORD-03, RG-ORD-04, RG-ORD-08	Confirmation autorisée si les autres conditions sont satisfaites ; aucun ajustement budgétaire.
   Prix supérieur au plafond sans alternative fournisseur ; annulation Finance puis nouvelle demande	RG-ORD-08, RG-REQ-07, RG-BUD-06	Ancien dossier et brouillon annulés, engagement libéré une fois ; nouvelle demande DRAFT distincte, sans réservation avant sa propre validation financière.
   Annulation avant approbation financière	RG-BUD-06	Aucun mouvement budgétaire.
   Annulation Finance avec commande DRAFT	RG-REQ-07	Demande et commande annulées ensemble ; engagement libéré une fois.
   Annulation et confirmation concurrentes / annulation et réception concurrentes	RG-BUD-08, RG-ORD-09	Une transition incompatible réussit ; aucun effet partiel.
   Double validation / double réception	RG-REQ-09, RG-ORD-09	Deuxième action refusée, aucun mouvement supplémentaire.
   Réception complète	RG-BUD-07	Engagé diminue, consommé augmente du même montant ; disponible inchangé.
   Manager d'un autre département / employé accédant au dossier d'un collègue par ID	RG-ORG-03, RG-ORG-05	Refus d'accès, aucune donnée non autorisée ni modification.
   Département sans manager actif ou sans budget de l'exercice	RG-ORG-06, RG-BUD-10	Soumission refusée.
   Demande soumise en décembre 2026 et reçue en janvier 2027	RG-BUD-10	Consommation imputée au budget 2026.
   Rejet ou annulation hors brouillon avec motif composé uniquement d'espaces	RG-REQ-06, RG-REQ-07	Refus.
   Produit / fournisseur désactivé avant confirmation, puis cas après confirmation	RG-CAT-01	Confirmation bloquée dans le premier cas ; réception possible dans le second.
   Remplacement du manager / désactivation de compte	RG-ORG-01, RG-ORG-06	Historique intact ; nouveau manager actif traite les dossiers en attente ; compte inactif sans accès.
   Tableau de bord d'un rôle à accès restreint	RG-TRC-01	Aucun total ni dossier hors périmètre autorisé.


7. Décisions et précisions à confirmer avant implémentation
   Arbitrages intégrés dans la V1.1
- Option B sélectionnée : plafond financier strict, fixé à l'approbation initiale et non révisable. Elle remplace l'option C de la V1.0 et la proposition V0.1 d'autonomie de l'acheteur. Une hausse nécessitant une validation financière supplémentaire sur le même dossier est hors périmètre du MVP.
- Annulations par état et rôle selon RG-REQ-07 ; rattachement permanent à l'exercice de soumission ; réception complète comme événement de consommation.
- MAD TTC, prix strictement positifs, deux décimales significatives maximum, conservation de l'historique et refus des transitions répétées.
- Un seul fournisseur et une seule commande par demande ; aucune gestion de factures ni de réceptions partielles.
  Précisions de conception proposées (à confirmer avec le porteur du projet)
- Droits de consultation du catalogue et données budgétaires minimales par rôle (section 1), accès historique en cas de remplacement ou changement d'affectation ; règles fines des tableaux de bord à décliner en User Stories.
- Choix de la date de référence de l'entreprise (fuseau métier à confirmer, proposition Africa/Casablanca) et contrat HTTP des refus ; conception technique de la traçabilité et stratégie de concurrence à définir en architecture.
  Les agents doivent signaler toute contradiction ou règle manquante au porteur du projet, sans inventer de règle ni modifier le périmètre de leur propre initiative. Les règles V1.1 remplacent les versions V1.0 et V0.1 ; aucune implémentation ne doit démarrer sur une précision encore non confirmée.