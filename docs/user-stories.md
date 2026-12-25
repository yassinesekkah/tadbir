# ProcureFlow — Backlog MVP V2

Le backlog s’appuie sur le [périmètre du MVP V2](project-overview.md) et les [règles métier V2](business-rules.md). Les 16 User Stories S01 à S16 sont toutes **Must**.

Les dépendances indiquées sont les prérequis fonctionnels directs. Les scénarios qui combinent plusieurs stories figurent dans les critères communs. Dans les références, RG ORG-01–02 désigne RG-V2-ORG-01 à RG-V2-ORG-02. Un numéro isolé reprend le dernier préfixe indiqué.

## Slice A — Préparer les accès, les référentiels et les crédits

### S01 — Accéder à son espace

Tous les rôles · accéder aux opérations autorisées. Dépendances fonctionnelles directes : Aucune.

Un compte actif avec des identifiants valides accède à son périmètre. Les identifiants invalides, le compte inactif et l’accès direct hors droits sont refusés sans divulgation ni modification. La désactivation reste effective après connexion et préserve l’historique. RG ORG-01–02, 09.

### S02 — Administrer les comptes et départements

ADMIN · assurer la continuité des affectations. Dépendances fonctionnelles directes : S01.

Chaque compte a exactement un rôle et un département. Une affectation créant deux MANAGER actifs dans le même département est refusée. Le successeur reprend les brouillons et les actions autorisées. L’ancien perd ses droits liés à l’affectation. Sans remplaçant actif, les actions MANAGER attendent. ADMIN ne peut pas valider un acte métier. RG ORG-01–06.

La désactivation et la réactivation sont des actions explicites. La désactivation révoque les sessions dans la même transaction. La réactivation vérifie l’unicité du MANAGER actif et ne restaure aucune ancienne session.

### S03 — Administrer les catégories d’achat

ADMIN · classer les besoins libres. Dépendances fonctionnelles directes : S01.

ADMIN peut créer, modifier et désactiver une catégorie. Une catégorie inactive bloque une nouvelle soumission. Une ligne déjà soumise conserve ses informations historiques. Une catégorie utilisée ne peut pas être supprimée physiquement. RG ORG-03, CAT-01–02, TRC-01–02.

### S04 — Gérer les fournisseurs

BUYER · identifier l’établissement facturant et réutiliser sa fiche. Dépendances fonctionnelles directes : S01.

Un établissement marocain exige un ICE unique de 15 chiffres. Un établissement étranger exige un couple pays–identifiant professionnel unique. L’identité reste stable après utilisation. Une fiche utilisée ne peut pas être supprimée physiquement. La désactivation bloque les nouvelles confirmations sans interrompre les commandes déjà confirmées. Le contrôle relève du référentiel interne. RG FOU-01–05, TRC-02.

### S05 — Créer et ajuster les budgets annuels

FINANCE · maîtriser les crédits par département et exercice. Dépendances fonctionnelles directes : S02.

Un seul budget est admis par département et exercice. Le disponible vaut alloué − engagé − consommé. Un ajustement distinct et motivé peut ramener l’allocation à engagé + consommé. Une valeur inférieure, même d’un centime, est refusée. L’ajustement conserve la trace des valeurs avant et après. RG BUD-01–03, 06, MON-05, TRC-03–04, INV-02.

## Slice B — Soumettre un besoin et décider de son financement

### S06 — Préparer, soumettre ou annuler une demande

MANAGER · Faire instruire un besoin justifié. Dépend de S02, S03 et S05. RG ORG-04–06, BUD-04–05, DEM-01–05, ANN-01–02, MON-01–05, TRC-01, 04.

Le brouillon conserve sa référence, son auteur, sa date, son objet et son département. La soumission exige une justification et au moins une ligne avec catégorie active, description, quantité, unité libre obligatoire et prix unitaire TTC estimé.

Le serveur valide une quantité positive à trois décimales significatives maximum, bornée à 999 999 999,999, et un prix positif à deux décimales significatives maximum. La borne de 999 999 999 999,99 MAD s’applique aussi aux résultats et aux sommes. Deux lignes à 0,005 MAD avant arrondi donnent 0,02 MAD après arrondi HALF_UP par ligne. Une ligne arrondie à zéro est refusée.

Un budget existant du département, courant ou futur à la date de soumission à Casablanca, est éligible même si son disponible est insuffisant. Un exercice passé, un budget inexistant ou d’un autre département est refusé. La soumission directe à FINANCE ne réserve rien. Les données soumises et le budget restent figés après changement d’année.

Le MANAGER actif peut annuler le brouillon ou la demande soumise avant approbation. Le motif est obligatoire hors brouillon. L’annulation ne produit aucun mouvement.

### S07 — Décider une demande avec projection budgétaire

FINANCE · Arbitrer le besoin et réserver le montant exact. Dépend de S06. RG ORG-07–10, 15, FIN-01–08, BUD-06, ENG-01, TRC-03–05, INV-01–02.

La consultation affiche l’alloué, l’engagé, le consommé, le disponible, le demandé, les deux ratios et la projection d’engagé et de disponible, avec graphique avant/après. Un dénominateur nul affiche « Non applicable ». Sur 200 000 MAD alloués, 120 000 consommés et 30 000 engagés, une demande de 23 000 affiche 11,5 %, 46 %, 53 000 engagés et 27 000 disponibles en prévision. La consultation ne réserve rien.

Une approbation explicite réserve exactement l’estimation et fixe le plafond. Un montant égal au disponible est admissible. Aucun seuil de montant ou de ratio ne prend la décision et l’allocation ne s’ajuste pas automatiquement.

Si seuls les soldes ont changé et suffisent toujours, afficher le résultat du recalcul transactionnel. Si le contenu examiné a changé, exiger une nouvelle décision. Si les fonds manquent, afficher le manque et laisser la demande en attente sans mouvement. Un refus explicite et motivé est terminal.

Le créateur ou le soumetteur devenu FINANCE ne peut pas approuver sa propre demande.

## Slice C — Préparer, confirmer ou abandonner le groupe

### S08 — Préparer les commandes multifournisseurs

BUYER · Répartir le besoin approuvé entre les fournisseurs. Dépend de S04 et S07. RG ORG-07–09, CMD-01–03, MON-01–05, TRC-04.

Créer plusieurs brouillons avec références uniques et un fournisseur par commande. Une ligne est affectée entière, avec besoin, unité et quantité inchangés. Le regroupement par fournisseur reste préférable. Le fournisseur et les prix réels peuvent évoluer en brouillon. Un prix encore absent ou un total provisoire supérieur au plafond laisse le dossier en préparation, sans modifier l’estimation, le plafond ni l’engagement. Avant confirmation groupée, BUYER peut supprimer uniquement un brouillon vide. Le retrait laisse le budget inchangé et reste traçable.

### S09 — Demander et décider une hausse de plafond

BUYER et FINANCE · Autoriser un surcoût justifié en réservant uniquement l’écart. Dépend de S07. RG ORG-11, 15, AUT-01–08, FIN-03–04, 06–08, BUD-06, ENG-01, DOC-01, TRC-03–05, INV-01–03.

Avant confirmation, admettre une seule hausse en attente, avec plafond de référence, nouveau total supérieur, motif et devis. La comparaison avant/après affiche les deux plafonds, l’engagement du dossier et l’impact du seul écart. De 23 000 à 30 000 MAD, sur 27 000 MAD disponibles, réserver 7 000 MAD laisse 20 000 MAD disponibles.

FINANCE revérifie le plafond, la demande, l’engagement et les fonds. Un plafond de référence périmé exige un nouvel examen sans recalage automatique. Des fonds inférieurs à l’écart bloquent la décision sans mouvement et le manque est affiché. L’auteur de la hausse ne peut pas l’autoriser après un changement de rôle.

Le refus motivé ou le retrait par BUYER laisse plafond et engagement inchangés. Les demandes, preuves et décisions restent visibles dans l’historique. Une meilleure offre est admissible si le besoin, les quantités et le plafond restent respectés. Une hausse en attente bloque la confirmation et toute nouvelle hausse est interdite après celle-ci.

### S10 — Confirmer le groupe et obtenir les bons de commande

BUYER · Figer les commandes et rendre leur part budgétaire identifiable. Dépend de S08 et S09. RG CMD-04–10, ENG-02–03, AUT-08, MON-03–05, DOC-02–03, TRC-01, 04–05, INV-01, 03.

La disponibilité de S09 est un prérequis à la mise en service de la confirmation groupée. Un dossier peut être confirmé sans hausse effective si son total est inférieur ou égal au plafond courant, si aucune hausse n’est en attente et si les autres critères de confirmation sont satisfaits. Si le total reste supérieur au plafond courant, une hausse doit être autorisée avant la confirmation.

Confirmer toutes les commandes ensemble uniquement si le dossier est approuvé, les commandes sont non vides, chaque ligne est couverte exactement une fois, les fournisseurs sont actifs, les prix sont valides, l’engagement est cohérent et aucune hausse n’est en attente. Si un critère échoue ou si le plafond est dépassé, tout reste en brouillon sans mouvement.

À 65 000 MAD autorisés et 61 500 MAD confirmés, libérer 3 500 MAD et figer les parts par commande dans la même opération. À égalité, aucun ajustement. Conserver les montants estimé, autorisé et confirmé séparément. Après confirmation, aucun ajout ni remplacement de commande.

Chaque commande confirmée donne un PDF à partir de ses données historiques. Un échec ou une régénération ne répète aucun mouvement financier. La confirmation n’envoie pas le bon au fournisseur. BUYER consigne séparément la transmission réelle, avec sa date et l’identité de l’acteur qui l’enregistre.

### S11 — Annuler un dossier approuvé avant confirmation

FINANCE · Libérer la réservation d’un besoin abandonné. Dépend de S07. Couvrir avec S08 et S09 les cas comportant des brouillons ou une hausse. RG ANN-01–02, CMD-02, DEM-05, BUD-05, TRC-03–04, INV-01–03.

Avec un motif non vide, annuler dans la même opération le dossier, ses brouillons et la hausse en attente, puis libérer l’engagement courant une seule fois. Si le groupe est déjà confirmé, cette annulation est refusée. Un besoin à fractionner fait l’objet d’une nouvelle demande et d’une nouvelle approbation, sans reprise de l’ancien engagement.

## Slice D — Traiter chaque commande confirmée

### S12 — Réceptionner et suivre les non-conformités

MANAGER et BUYER · Établir le service fait et suivre les litiges. Dépend de S10. RG ORG-04, REC-01–05, ENG-04, DOC-01, ANN-06–07, TRC-04, INV-04.

Le MANAGER du département confirme et date une seule réception complète conforme, y compris l’acceptation d’une prestation. Une livraison incomplète ou non conforme exige un motif. La photo est facultative. BUYER suit le problème avec responsable, ancienneté et notes datées et attribuées. Lors de la réception complète et conforme, MANAGER confirme les résolutions effectives. La réception et les résolutions sont enregistrées ensemble, avec une trace par incident. Aucun incident ne reste ouvert après une réception conforme. Réception, incident et litige durable laissent l’engagement actif. Une non-conformité ouverte bloque la clôture.

### S13 — Déposer et corriger la facture d’une commande

BUYER · Fournir la version contrôlable de la facture et prévenir les doublons. Dépend de S10, sans dépendance vers S12. RG FOU-02–03, FAC-01–07, ENG-04, DOC-01, MON-05, ANN-06, TRC-04, INV-04–05.

Sur une commande confirmée non terminale, enregistrer établissement facturant, numéro original, date, TTC et justificatif PDF/JPG/PNG. Le dépôt est permis avant ou après réception et pendant une demande d’annulation. Une commande a au plus une facture courante et une seule finale valide. Une facture couvre une seule commande.

Avant clôture ou annulation, une correction conserve les versions, justificatifs, auteurs, dates et décisions. Aucun dépôt ni correction n’est admis après l’un de ces états terminaux.

Seul un enregistrement effectif techniquement valide réserve la clé. Vérifier les champs requis, le numéro non blanc et le format de pièce. La clé combine établissement et numéro comparé sans espaces extérieurs ni distinction de casse, en conservant zéros, espaces internes et ponctuation.

La même commande peut corriger sous le même numéro. Une autre commande ne peut pas réutiliser la clé, même après refus, correction ou annulation. Deux dépôts concurrents n’enregistrent au plus qu’une association valide entre cette clé et une commande. Aucun mouvement budgétaire.

### S14 — Annuler une commande confirmée avec preuve

MANAGER, BUYER et FINANCE · Libérer uniquement une part sans obligation résiduelle. Dépend de S10. Vérifier les interactions avec S12, S13 et S15. RG ORG-12, ANN-03–09, ENG-06, CLO-06–07, DOC-01, TRC-03–04, INV-01, 04–05.

Le MANAGER actif demande l’annulation avec motif et peut retirer la demande avant décision. BUYER consigne la transmission réelle au fournisseur, avec date et acteur. Si la commande n’a jamais été transmise, BUYER atteste de manière motivée et datée l’absence de transmission et d’obligation. Si elle a été transmise, la preuve écrite et datée identifie le fournisseur et la commande et atteste l’annulation effective sans obligation financière résiduelle.

Pendant l’attente, les faits réels restent enregistrables et la clôture est bloquée. Une réception conforme rend l’annulation inéligible. Le retrait ou le refus motivé lève l’attente sans libération.

FINANCE contrôle les preuves et l’état courant. Une commande clôturée, une obligation non résolue ou un acte incompatible de la même personne bloque l’acceptation. Une acceptation admissible libère la seule part active une fois, même si le disponible était nul. La commande annulée ne peut être remplacée ni réactivée.

### S15 — Clôturer une commande après rapprochement

FINANCE · Imputer la dépense validée et déterminer l’état global du dossier. Dépend de S12 et S13. Vérifier les issues mixtes avec S14. RG ORG-13–15, CLO-01–07, ENG-05, BUD-06, ANN-06, FAC-04, TRC-03–04, INV-01, 04–05.

Exiger une réception conforme, aucune non-conformité ouverte ni annulation en attente, le justificatif contrôlé manuellement, la version courante effectivement examinée, le même fournisseur, l’égalité exacte des TTC, l’absence de doublon et une part active au montant confirmé. Une facture corrigée depuis l’examen exige une nouvelle décision.

L’identité ayant confirmé, réceptionné ou déposé la version examinée ne peut pas valider cette clôture après passage en FINANCE. Un refus motivé laisse l’engagement actif. La validation explicite clôture et consomme une seule fois, à disponible inchangé, même s’il vaut zéro.

Le dossier reste ouvert tant qu’une commande est active. Quand toutes sont terminales, il devient annulé si toutes ont été annulées, et clôturé dans les autres cas. Aucun paiement n’est enregistré.

## Visibilité livrée progressivement

### S16 — Consulter les dossiers, pièces, historiques et tableaux de bord

MANAGER, FINANCE et BUYER · Suivre les dossiers et comprendre leurs décisions. Une première vue est exploitable après S06. La couverture complète se vérifie avec les événements de S07 à S15. RG ORG-02, 04–09, TRC-01–05, CLO-07.

MANAGER voit son département et FINANCE l’ensemble des demandes et budgets. BUYER voit les demandes approuvées et les commandes associées, avec plafond, prix, totaux et blocages éventuels. Les demandes annulées sans commande, les soldes globaux et les projections FINANCE sont exclus de son périmètre. Les mêmes droits s’appliquent aux documents, détails par identifiant, listes, filtres et agrégats. Les modifications des référentiels et les changements d’affectation préservent les informations historiques accessibles.

## Critères communs et scénarios entre slices

Les protections d’accès s’appliquent côté serveur. L’historique conserve l’auteur, l’heure, les états, le motif requis et les montants avant/après lorsque pertinents. Une action financière réussie et sa trace sont cohérentes. Un blocage budgétaire ou de plafond est tracé sans changement d’état ni de montant. Une action répétée ne produit aucun effet supplémentaire. RG ORG-09–15, TRC-03–05, INV-01–05.

### Scénarios de concurrence

| Scénario à vérifier | Résultat observable |
| --- | --- |
| Deux réservations concurrentes de 20 000 MAD avec 30 000 MAD disponibles, puis variante avec hausse ou baisse d’allocation | Une seule réservation complète réussit dans le premier cas. Il reste 10 000 MAD. Les autres variantes préservent l’invariant et chaque effet est compté une seule fois. |
| Confirmation groupée face à une modification, une hausse ou une annulation avant groupe | La décision utilise l’état courant. Aucune confirmation partielle, hausse après confirmation ni libération sur une base obsolète. |
| Annulation face à une réception conforme ou à une nouvelle facture | Les faits courants sont pris en compte. Aucune libération lorsqu’une obligation subsiste. Le contrôle final reste bloqué tant que la demande d’annulation est en attente. |
| Dépôt concurrent de la même clé, ou correction pendant le contrôle FINANCE | La clé reste liée à une seule commande. La version remplacée ne peut pas être validée. |
| Dernière clôture et dernière annulation concurrentes sur des commandes distinctes | Les deux effets admissibles sont comptabilisés une seule fois. Le dossier est clôturé si une commande a été clôturée, sinon annulé quand toutes le sont. |

## Tâches techniques distinctes

Ces travaux accompagnent les slices selon leurs prérequis. Les versions et conventions restent dans les documents dédiés.

| Tâche | Travail |
| --- | --- |
| T01 — Socle | Monolithe Spring Boot hexagonal Architecture First, PostgreSQL, migrations, profils, secrets, vérification de santé et audit. |
| T02 — Sécurité | Authentification, sessions, désactivation et contrôle serveur des rôles et périmètres. |
| T03 — Contrats et données | Contrats REST, validation, erreurs, pagination, confidentialité des pièces, audit et garanties transactionnelles et d’unicité. |
| T04 — Intégration Angular | Interface responsive et accessible conforme aux références validées, intégrée aux seuls contrats REST. |
| T05 — Vérifications backend | Tests unitaires, intégration PostgreSQL et concurrence. Conserver les obligations de couverture et les décisions d’outillage suivies dans la stratégie de tests. |
| T06 — Vérifications E2E | Parcours par rôle jusqu’à la clôture V2. Vérifier notamment une hausse, une correction de facture et un dossier aux issues mixtes. |
| T07 — Livraison | Conteneurs, CI et déploiement HTTPS selon les autorisations et prérequis. |
| T08 — Cadre pédagogique | Historique Git régulier et preuves des vérifications, selon les autorisations du projet. |

Les notifications internes restent secondaires, hors des 16 stories indispensables. Aucun sprint ni calendrier n’est imposé. Par exemple, S08 et S09 peuvent avancer après leurs prérequis respectifs. Une fois S10 disponible, réception et facture peuvent avancer en parallèle.

## Correspondance V1 → V2

| Backlog V1 | Destination V2 |
| --- | --- |
| US-01, US-02 | S01, S02. Accès et administration conservés, avec reprise départementale par le MANAGER actif. |
| US-03 | S03 et S04. Catalogue produits retiré, catégories et fournisseurs séparés. |
| US-04, US-05 | S05, S06. Budgets conservés, demande directe par MANAGER et exercice sélectionné. |
| US-06 | Retirée. L’approbation hiérarchique disparaît. |
| US-07 | S07 et S09. Projection FINANCE et hausse autorisée sous conditions. |
| US-08 | S06. Annulation par MANAGER avant approbation. |
| US-09, US-10 | S08, S10. Préparation multifournisseur, confirmation groupée et PDF indispensable. |
| US-11, US-12 | S11, S14. Annulation du dossier avant confirmation, puis annulation par commande avec preuve et décision FINANCE. |
| US-13 | S12 et S15, avec S13 pour la facture. Réception par MANAGER et consommation lors de la clôture FINANCE. |
| US-14, US-15 | S16. Consultation, historique et tableau de bord regroupés. |
| TECH-01 à TECH-08 | T01 à T08, alignées sur la V2. Le socle suit l’architecture hexagonale validée. |
