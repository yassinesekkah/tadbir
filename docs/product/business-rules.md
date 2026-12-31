# Règles métier du MVP

## Accès

Un compte a un rôle et un département. Plusieurs MANAGER actifs peuvent appartenir au même département. Un compte désactivé ne peut plus se connecter ni renouveler sa session, et ses sessions serveur sont immédiatement révoquées ; un JWT d’accès déjà émis expire au plus tard au bout de 15 minutes. La réactivation ne rétablit pas une ancienne session. ADMIN gère les comptes et départements. Le serveur contrôle le rôle et le périmètre dans chaque action, liste, détail, historique et document. MANAGER accède uniquement à son département. BUYER accède aux demandes approuvées et aux commandes de son périmètre, sans accès aux soldes globaux.

Le dernier ADMIN actif ne peut être désactivé ni changer de rôle. Ce contrôle s'applique aussi aux opérations concurrentes.

## Demande et budget

Un brouillon est modifiable. La soumission exige au moins une ligne libre avec description, quantité positive et prix unitaire estimé positif. Le dossier soumis et son budget de référence sont figés. FINANCE approuve ou refuse une demande soumise. Un refus est motivé.

Un seul budget existe par département et exercice. La demande utilise un budget de son département. Disponible = alloué − engagé − consommé. L’approbation réserve exactement l’estimation si le disponible suffit. Sinon, la demande reste soumise et le budget inchangé. Les montants utilisent BigDecimal, sont exprimés en MAD TTC et comparés au centime. Calculer le total en sommant les lignes arrondies à deux décimales avec HALF_UP. Refuser une ligne arrondie à zéro.

## Commande et annulation

BUYER prépare une seule commande par demande approuvée avec un fournisseur unique, les lignes et quantités approuvées et les prix réels. La confirmation vérifie le plafond et fixe les données. Elle ramène l’engagement au montant confirmé et libère l’excédent. Le bon reste consultable ou téléchargeable.

FINANCE peut annuler une demande approuvée avant confirmation avec un motif. Dossier, brouillon éventuel et libération de la réservation changent ensemble. Après confirmation, FINANCE peut exceptionnellement annuler avec motif et preuve datée qu’aucune obligation fournisseur ne subsiste. Une réception conforme, une facture déposée ou une obligation en cours empêche cette action. En cas de doute, garder la commande ouverte et le crédit engagé. Une annulation est terminale et ne libère le montant qu’une fois.

## Réception, facture et clôture

MANAGER confirme une réception complète et conforme ou signale une non-conformité motivée. Un seul signalement peut être ouvert. MANAGER trace sa résolution avant de confirmer la conformité.

BUYER dépose une facture avec fournisseur, numéro, date, TTC et justificatif pour une commande confirmée non terminale. Un refus motivé permet une correction en conservant la version refusée. Une seule version peut être contrôlée à la fois. La clé fournisseur et numéro normalisé, sans espaces extérieurs ni distinction de casse, est réservée à sa commande. Un doublon entre commandes est refusé, même en concurrence.

FINANCE contrôle le justificatif et exige la réception conforme, la version courante examinée, le même fournisseur et le même TTC. La validation clôture le dossier et transfère l’engagement au consommé à montant égal. Un refus laisse l’engagement actif. Une clôture répétée est sans effet financier.

## Intégrité et historique

Les opérations financières vérifient l’état courant sous contrôle de concurrence. Mise à jour métier, mouvement budgétaire et trace de l’action réussie sont atomiques. Le disponible reste non négatif. Tracer l’auteur, la date, l’action et le motif requis pour les décisions, confirmations, réceptions, corrections, annulations et clôtures.
