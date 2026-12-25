# ProcureFlow — Périmètre fonctionnel du MVP V2

La V2 est la référence métier validée par le porteur du projet. Les [règles métier V2](business-rules.md) précisent les droits, les conditions de transition et les effets budgétaires. Le backlog, les diagrammes et les documents techniques suivent une migration distincte. Leurs descriptions antérieures ne font pas foi lorsqu'elles contredisent ces deux documents.

## Contexte et objectifs

Les besoins d'achat, devis, validations et factures sont souvent répartis entre plusieurs outils. Cette dispersion complique le suivi des dossiers, le rapprochement des pièces et la distinction entre les sommes déjà engagées et celles encore disponibles.

ProcureFlow centralise le processus d'achat interne, depuis l'expression du besoin par le département jusqu'au contrôle financier final de chaque commande. Il permet à FINANCE d'évaluer l'impact d'une décision, protège les crédits disponibles et conserve les preuves et décisions utiles au suivi. La plateforme convient aux entreprises industrielles, commerciales et de services. Une installation sert une seule entreprise.

## Acteurs

| Rôle | Responsabilités |
| --- | --- |
| **ADMIN** | Administre les comptes, les départements et les catégories d'achat. Il n'a pas de droit de validation métier. |
| **MANAGER** | Crée, soumet et suit les demandes de son département. Il annule avant approbation, demande si nécessaire l'annulation d'une commande confirmée, signale les non-conformités et confirme leur résolution lors d’une réception complète et conforme. |
| **FINANCE** | Gère les budgets annuels, décide de chaque demande et des hausses de plafond, contrôle les annulations qui lui sont soumises, rapproche les pièces et valide la clôture financière par commande. |
| **BUYER** | Gère les fournisseurs, recherche les offres, prépare et confirme le groupe de commandes. Il dépose et corrige les factures, suit les non-conformités, consigne la transmission réelle et documente les annulations. |

Les dossiers appartiennent au département. Le MANAGER actif reprend les dossiers et brouillons de son périmètre au changement de responsable. Les droits sont vérifiés à chaque action et l'identité historique reste opposable après un changement de rôle.

## Parcours principal

1. MANAGER décrit et justifie le besoin. Chaque ligne libre de bien ou de service reçoit une catégorie, une description, une quantité, une unité et un prix unitaire TTC estimé. MANAGER choisit un budget existant du département pour l'exercice courant ou un exercice futur et soumet la demande directement à FINANCE.
2. FINANCE consulte la situation budgétaire et la projection. Elle approuve explicitement ou refuse avec motif. L'approbation réserve le total estimé et fixe le plafond initial. Une insuffisance de fonds bloque cette décision et laisse la demande en attente.
3. BUYER prépare une ou plusieurs commandes. Chaque ligne approuvée est affectée en totalité à une seule commande, chaque commande concerne un fournisseur. Si le plafond doit augmenter, BUYER présente à FINANCE une demande motivée et un devis. L'autorisation couvre le besoin approuvé et le nouveau plafond total. BUYER peut supprimer un brouillon vide avant confirmation groupée, sans effet budgétaire.
4. BUYER confirme toutes les commandes ensemble après contrôle de leur couverture et de leur montant cumulé. L'engagement est ramené au total confirmé et l'excédent est libéré. Chaque commande devient immuable dans ses conditions, et son bon de commande PDF est généré indépendamment de la décision financière. La confirmation interne n'envoie pas la commande au fournisseur. BUYER enregistre séparément la transmission réelle, avec sa date et son identité.
5. Pour chaque commande, MANAGER confirme la réception complète et conforme ou l'acceptation de la prestation. BUYER dépose la facture. Ces deux actions peuvent intervenir dans les deux ordres. BUYER suit les non-conformités auprès du fournisseur. MANAGER confirme leur résolution avec trace dans la même opération que la réception conforme.
6. FINANCE rapproche chaque commande, sa réception et la version courante de sa facture. Elle contrôle le justificatif, le fournisseur, l'unicité du numéro et l'égalité exacte des TTC. La validation clôture la commande et consomme une seule fois sa part d'engagement. Une difficulté à résoudre laisse cette part engagée.
7. Une annulation après confirmation vise une commande et requiert une demande motivée du MANAGER, une preuve documentée par BUYER et une décision FINANCE. Le dossier se termine lorsque toutes ses commandes sont clôturées ou annulées. Si elles sont toutes annulées, le dossier devient annulé.

## Contrôle budgétaire et aide à la décision

Le budget est annuel et départemental. L'exercice choisi est figé à la soumission et reste celui du dossier jusqu'à la fin. Le disponible est égal à **alloué − engagé − consommé**. Il ne peut pas être négatif.

FINANCE voit les montants actuels, les ratios d'impact et une comparaison graphique avant et après approbation. Une demande de hausse affiche l'effet du seul montant supplémentaire. La consultation ne réserve aucun fonds. Toute approbation est humaine, indépendamment du montant ou du pourcentage, et repose sur un nouveau contrôle transactionnel des soldes. Un ajustement d'allocation est une décision distincte, justifiée et auditée.

Après confirmation groupée, une clôture transfère la part de la commande de l'engagé au consommé. Une annulation admissible libère sa part, sans modifier celles des autres commandes. Une dépense validée et imputée au budget ne signifie pas que le fournisseur a été payé.

## Périmètre du MVP

**Indispensable.** Authentification et autorisations, gestion des comptes, départements, catégories et fournisseurs, budgets et aide à la décision, demandes libres, décisions FINANCE, hausses justifiées, commandes multifournisseurs, confirmation groupée, annulations, réceptions, suivi des non-conformités, factures versionnées, contrôle final, justificatifs, bons de commande PDF, audit et tableaux de bord simples filtrés selon les droits.

**Secondaire.** Notifications internes après les fonctions indispensables. Les courriels et WebSockets ne sont pas nécessaires au MVP.

**Limites acceptées.** Un fournisseur par commande, une ligne de demande sans fractionnement entre commandes, une seule facture finale valide par commande et aucun rapprochement de facture consolidée. La réception validée est complète et conforme. Une livraison incomplète est signalée comme non-conformité. Les achats sont en MAD TTC, sans conversion d'unités ni calcul fiscal distinct. Les pièces PDF, JPG et PNG font l'objet d'un contrôle manuel.

**Hors périmètre.** Catalogue produits, stocks, paiements, comptabilité générale, facturation émise par ProcureFlow, acomptes, avoirs, facturation et réception partielles, gestion avancée des retours, appels d'offres, contrats fournisseurs, approbations multiniveaux, reports budgétaires, multi-entreprise, multidevise, OCR et IA. Les litiges nécessitant un règlement juridique, des pénalités ou des remboursements sont traités hors du MVP. Dans ProcureFlow, le dossier conserve son état réel et l'engagement reste actif tant qu'aucune issue métier admissible n'est établie.

## Architecture cible

Un seul monolithe Spring Boot déployable, entièrement hexagonal selon l'organisation **Architecture First** sous `domain`, `application` et `infrastructure`. Le socle utilise Java 17, Maven et PostgreSQL, avec Angular et PrimeNG pour l'interface. Spring Modulith, l'architecture hybride et les microservices sont exclus.

## Cadre pédagogique

ProcureFlow reste un projet individuel du fil rouge YouCode, avec un historique Git régulier et des livrables distincts de conception, de développement, de tests, de déploiement et de soutenance. Les contraintes de réalisation, le calendrier pédagogique et la validation du formateur se suivent séparément du périmètre métier.
