# Tadbir

> Document académique de référence. Les instructions métier actives sont dans [le périmètre MVP](../product/overview.md).

## Plateforme de gestion des achats et de contrôle budgétaire

### Livrable 1 — Présentation et conception métier

*« Vos achats, maîtrisés de bout en bout. »*

**Réalisé par** — Yassine Sekkah  
**Formation** — YouCode  
**Année de formation** — À compléter

---

## 1. Présentation du projet

Tadbir est une plateforme de gestion des achats internes et de contrôle budgétaire destinée aux entreprises industrielles, commerciales et de services. Son nom vient de l’arabe تدبير, qui évoque la gestion, l’organisation et la maîtrise des ressources. Le projet est réalisé individuellement dans le cadre du fil rouge de la formation YouCode.

L’application réunit dans un même dossier l’expression du besoin, la décision de financement, les commandes qui en découlent et les preuves nécessaires à leur clôture. Un département exprime et justifie son besoin, la finance vérifie les crédits et décide de leur engagement, puis les achats préparent et confirment les commandes. La réception et le contrôle de la facture permettent ensuite de statuer sur chaque commande.

La valeur apportée tient au lien entre le suivi opérationnel et la situation budgétaire. Pour un même dossier, l’entreprise peut retrouver le besoin approuvé, le montant autorisé, les commandes réellement confirmées et la dépense finalement imputée. Le périmètre fonctionnel et les règles métier du MVP V2 constituent le référentiel de cette conception.

## 2. Contexte et problématique

Lorsque les demandes, les devis et les validations circulent entre courriels, fichiers et échanges informels, les équipes peinent à retrouver l’état courant d’un achat. Le département demandeur dispose d’une visibilité incomplète sur l’avancement, les achats doivent rapprocher des informations dispersées et la finance peut manquer d’une vue à jour des engagements qui réduisent les crédits disponibles.

La coordination devient particulièrement difficile lorsqu’un besoin concerne plusieurs fournisseurs, qu’une offre dépasse le montant autorisé ou qu’une livraison présente un écart. Sans règles communes, l’entreprise s’expose à des dépassements budgétaires et peut avoir du mal à établir qui a pris une décision, sur quelles pièces et avec quel effet financier.

**Problématique.** Comment coordonner les départements, les achats et la finance dans un processus commun qui maîtrise les engagements dès l’approbation du besoin et permet de justifier chaque décision jusqu’à la clôture financière ?

## 3. Objectifs du projet

**Objectif général.** Donner à l’entreprise un cadre commun pour instruire ses achats, contrôler leurs effets sur le budget et suivre chaque dossier jusqu’à son issue financière.

Les objectifs spécifiques sont les suivants.

- Centraliser les demandes, commandes, justificatifs et décisions dans des dossiers accessibles selon les responsabilités de chacun.
- Coordonner le passage du besoin aux commandes, puis à la réception et au contrôle financier.
- Évaluer le disponible avant un nouvel engagement, vérifier le plafond autorisé et distinguer les montants réservés, libérés et consommés.
- Conserver l’origine des décisions, l’historique des pièces et les effets budgétaires pour permettre la relecture du dossier.
- Sécuriser le processus par des accès limités au rôle et au périmètre de l’utilisateur, des contrôles d’état et des incompatibilités entre certains actes d’une même personne.

## 4. Périmètre fonctionnel

Le MVP V2 couvre le cycle d’achat interne d’une seule entreprise par installation. Les tableaux de bord simples et l’historique rendent les dossiers visibles selon les mêmes droits que les opérations auxquelles ils se rapportent.

| Domaine | Fonctionnalités couvertes |
| --- | --- |
| Gestion des demandes d’achat | Brouillon départemental, besoin justifié, lignes libres de biens ou services, catégories, estimation TTC, choix du budget et soumission directe à la finance. |
| Validation financière | Aide à la décision avec soldes, ratios et projections, approbation humaine avec réservation, refus motivé et traitement des hausses de plafond. |
| Préparation et confirmation des commandes | Recherche d’offres, répartition des lignes entre fournisseurs, confirmation groupée, fixation des montants et production des bons PDF. |
| Gestion des fournisseurs | Référentiel, identification unique de l’établissement facturant, réutilisation et désactivation des fiches. |
| Suivi des commandes et réception | Consignation de la transmission réelle, réception complète et conforme ou acceptation d’une prestation, et annulation sous conditions. |
| Gestion des non-conformités | Signalement motivé, photo facultative, suivi auprès du fournisseur et confirmation des résolutions lors de la réception conforme. |
| Gestion des factures | Dépôt et correction avec justificatif, conservation des versions et prévention des doublons. |
| Clôture financière | Rapprochement individuel de la commande, de la réception et de la facture courante, puis imputation de la dépense au budget. |
| Gestion des budgets | Budget annuel par département, ajustements d’allocation justifiés, suivi des disponibilités et des mouvements d’engagement. |
| Authentification et autorisations | Accès des comptes actifs, gestion administrative des comptes, départements et catégories, et contrôle des rôles et des périmètres. |

Les notifications internes sont secondaires. Les courriels et les mises à jour en temps réel ne sont pas nécessaires à la première version.

Le périmètre exclut le catalogue de produits, les stocks, les appels d’offres, les contrats fournisseurs, la gestion avancée des retours et les approbations à plusieurs niveaux. Il exclut aussi les paiements, la comptabilité générale, l’émission de factures, les acomptes, les avoirs, la facturation partielle ou consolidée et la réception partielle validée. Les allocations par catégorie, les reports ou transferts automatiques, la gestion multi-entreprise et multidevise, la conversion d’unités et le calcul fiscal distinct sont également exclus. Les justificatifs sont contrôlés manuellement, sans reconnaissance optique de caractères ni intelligence artificielle. Le référentiel fournisseur fonctionne sans intégration avec une administration externe ni fusion automatique. Les litiges nécessitant pénalités, remboursements ou règlement juridique suivent un traitement hors application.

## 5. Acteurs et responsabilités

Les quatre rôles ci-dessous correspondent aux profils internes de l’application. Le fournisseur est une contrepartie commerciale externe. Les échanges qui le concernent sont suivis par les achats. Un compte possède un rôle et relève d’un département. Les décisions financières sont soumises aux incompatibilités d’identité détaillées en section 7.1.

| Acteur | Responsabilités et actions autorisées | Limites du périmètre |
| --- | --- | --- |
| **ADMIN — Administration** | Gère les comptes, leurs rôles et affectations, les départements et les catégories. Désactive et réactive les comptes par des actions dédiées. | Son rôle ne confère aucun droit de validation métier. |
| **MANAGER — Responsable de département** | Prépare, soumet et suit les demandes. Annule avant approbation. Signale les écarts, confirme les réceptions et les résolutions, demande ou retire une annulation de commande. | Agit comme responsable actif du département concerné. Le successeur reprend les brouillons et les actions admises sur les dossiers soumis. |
| **FINANCE — Finance** | Consulte toutes les demandes et tous les budgets, gère les allocations, décide des demandes, des hausses et des annulations qui lui sont soumises. Peut annuler un dossier approuvé avant confirmation et clôture les commandes admissibles. | Respecte l’état du dossier, les preuves, les crédits et les incompatibilités liées à ses actes antérieurs. |
| **BUYER — Achats** | Gère les fournisseurs, prépare et confirme les commandes, demande ou retire une hausse, consigne la transmission, suit les incidents, documente les annulations et dépose ou corrige les factures. | Accède aux demandes approuvées et aux dossiers de commande associés, avec leurs pièces et historiques autorisés. Voit le plafond, les prix, les totaux et les blocages de plafond. Une demande annulée sans commande sort de son périmètre. Les soldes budgétaires globaux et projections sont réservés à FINANCE. |

## 6. Processus métier global

1. **Expression et soumission du besoin.** Le responsable du département décrit et justifie le besoin, saisit ses lignes et sélectionne un budget départemental de l’exercice courant ou futur. La soumission fige les données et le budget de référence, puis transmet la demande à la finance, sans réservation de fonds. Le responsable peut annuler avant approbation, avec un motif si la demande est déjà soumise.
2. **Décision sur le financement.** La finance examine le dossier et l’impact prévisionnel sur le budget. Une approbation fixe le plafond initial à l’estimation et engage cette somme. Un refus motivé termine la demande. Une insuffisance laisse la demande en attente et indique le montant manquant.
3. **Préparation et confirmation groupée.** Les achats affectent chaque ligne entière à une commande. La couverture doit être exacte, les fournisseurs actifs et les prix valides. Le total cumulé doit respecter le plafond et aucune hausse ne peut être en attente. Une hausse approuvée engage seulement l’écart. Si une ligne doit être fractionnée, la finance annule le dossier avant confirmation et le responsable soumet une demande reformulée. Quand toutes les conditions sont réunies, le groupe est confirmé en une seule opération. L’excédent éventuel est libéré et une part engagée est fixée pour chaque commande.
4. **Transmission, réception et facturation.** Les achats consignent la transmission réelle du bon au fournisseur. La réception conforme par le responsable et le dépôt de facture par les achats peuvent intervenir dans les deux ordres. En cas de non-conformité, les achats suivent sa résolution auprès du fournisseur. La réception complète et conforme et la résolution des incidents concernés sont enregistrées ensemble.
5. **Contrôle final ou annulation.** La finance examine, pour chaque commande, la réception, la version courante de la facture et la part engagée. Une discordance ou un incident ouvert empêche la clôture. Une annulation en attente bloque aussi la clôture, tout en permettant l’enregistrement d’une livraison ou d’une facture réellement reçue. Si le responsable demande l’annulation d’une commande, les achats apportent la preuve adaptée à sa transmission et la finance statue. Une réception conforme ou une obligation non résolue exclut l’acceptation d’une annulation simple.
6. **Issue du dossier.** Chaque clôture consomme la part engagée de la commande et chaque annulation admissible libère sa seule part. Après confirmation groupée, le dossier reste ouvert jusqu’à ce que toutes ses commandes soient clôturées ou annulées. Il devient annulé si elles le sont toutes et clôturé si au moins une commande a été clôturée.

## 7. Règles métier

Les identifiants officiels permettent de relier chaque règle au référentiel V2. Dans cette section, le **dossier** réunit la demande et les commandes qui en découlent. Le **plafond** est le total autorisé avant la confirmation groupée. La **part engagée** correspond au montant confirmé d’une commande qui reste à consommer ou à libérer.

### 7.1. Organisation et utilisateurs

**RG-V2-ORG-01 — Entreprise, rattachement et rôle.** Une installation sert une seule entreprise. Tout utilisateur appartient à un seul département et dispose d’un seul rôle parmi ADMIN, MANAGER, FINANCE et BUYER.

**RG-V2-ORG-02 — Désactivation et réactivation des comptes.** Un compte inactif perd l’accès et toute capacité d’action. Son identité et ses actions restent dans l’historique. ADMIN désactive ou réactive le compte par des opérations dédiées. La désactivation révoque toutes les sessions. La réactivation vérifie l’unicité du MANAGER actif et impose une nouvelle connexion.

**RG-V2-ORG-03 — Responsabilité administrative.** ADMIN administre les comptes, leurs rôles, les départements et les catégories. Ce rôle n’accorde aucun droit de validation métier.

**RG-V2-ORG-04 — Unicité et périmètre du responsable actif.** Un département compte au plus un MANAGER actif. Le MANAGER actif consulte les dossiers du département et exerce les actions de ce rôle sur ce périmètre.

**RG-V2-ORG-05 — Département d’origine du dossier.** Le département est fixé à la création du dossier. Une réaffectation d’utilisateur laisse en place le dossier et son historique.

**RG-V2-ORG-06 — Continuité lors d’un changement de responsable.** Le nouveau MANAGER actif reprend les brouillons et poursuit les actions autorisées sur les dossiers soumis. L’ancien perd les accès liés à son ancienne affectation. Sans MANAGER actif, les actions réservées à ce rôle attendent son remplacement.

**RG-V2-ORG-07 — Visibilité pour la finance et les achats.** FINANCE consulte l’ensemble des demandes et des budgets. BUYER consulte les demandes approuvées financièrement et les dossiers de commande qui en découlent, historique compris. Une demande annulée sans commande sort de son périmètre.

**RG-V2-ORG-08 — Informations financières accessibles aux achats.** BUYER voit le plafond, les prix et totaux renseignés et le blocage éventuel pour dépassement, sans accès aux soldes budgétaires globaux ni aux projections réservées à FINANCE.

**RG-V2-ORG-09 — Contrôle des accès et des actions.** Chaque consultation ou action vérifie le rôle actif et le périmètre de l’utilisateur. Les accès directs, pièces, historiques, listes, filtres, compteurs et tableaux de bord suivent les droits des dossiers sources.

**RG-V2-ORG-10 — Séparation entre création et approbation.** FINANCE ne peut approuver une demande créée ou soumise par la même personne, y compris après changement de rôle.

**RG-V2-ORG-11 — Séparation entre demande et autorisation de hausse.** FINANCE ne peut autoriser une hausse demandée par la même personne.

**RG-V2-ORG-12 — Séparation des actes d’annulation.** FINANCE ne peut valider une annulation que la même personne a demandée ou attestée.

**RG-V2-ORG-13 — Séparation des actes de confirmation, de réception et de clôture.** FINANCE ne peut clôturer une commande que la même personne a confirmée ou réceptionnée.

**RG-V2-ORG-14 — Indépendance de la validation de facture.** FINANCE ne peut valider une facture dont la même personne a déposé la version examinée.

**RG-V2-ORG-15 — Décisions successives et identité historique.** Une même personne FINANCE peut prendre plusieurs décisions financières successives si aucun acte incompatible ne lui est attribué. Les incompatibilités s’appliquent à l’identité historique, avec les mêmes règles pour tous les dossiers. Le MVP ne prévoit ni configuration de ces incompatibilités ni approbation multiniveau.

### 7.2. Demandes d’achat

**RG-V2-DEM-01 — Création du brouillon.** Le MANAGER actif crée une demande pour son département. Elle naît en brouillon avec une référence unique, un auteur, un département, un objet et une date.

**RG-V2-DEM-02 — Modification et soumission.** Le MANAGER actif du département peut modifier et soumettre un brouillon, y compris après le remplacement de l’auteur. La soumission exige un besoin justifié, au moins une ligne valide et un budget éligible.

**RG-V2-DEM-03 — Composition d’une ligne.** Une ligne libre de bien ou de service comporte une catégorie, une description, une quantité, une unité de mesure et un prix unitaire estimé TTC.

**RG-V2-DEM-04 — Estimation et absence de réservation à la soumission.** Le système calcule le total estimé à partir des lignes. La soumission directe à FINANCE ne réserve aucun fonds et reste possible si le budget éligible existe, même si son disponible est insuffisant.

**RG-V2-DEM-05 — Gel des données et fin de la demande.** Les données soumises sont figées. Une demande refusée ou annulée est terminale. Si le besoin persiste, il fait l’objet d’une nouvelle demande.

#### Catégories d’achat

**RG-V2-CAT-01 — Gestion des catégories.** ADMIN crée, modifie et désactive les catégories d’achat. Chaque ligne de demande est rattachée à une catégorie.

**RG-V2-CAT-02 — Activité de la catégorie à la soumission.** La catégorie de chaque ligne doit être active lors d’une nouvelle soumission. Sa désactivation ultérieure ne modifie pas une ligne déjà soumise.

#### Quantités, unités et calculs monétaires

**RG-V2-MON-01 — Quantité et unité de mesure.** Une quantité est strictement positive, avec au plus trois décimales significatives et un maximum de 999 999 999,999. L’unité de mesure est libre et obligatoire. Aucune conversion automatique n’est prévue.

**RG-V2-MON-02 — Prix unitaires TTC en MAD.** Les prix unitaires estimés et réels sont TTC, en MAD, strictement positifs et limités à deux décimales significatives. Les zéros décimaux non significatifs ne changent pas la valeur. Les prix trop précis sont refusés sans arrondi de la saisie.

**RG-V2-MON-03 — Calcul et arrondi des lignes.** Les calculs utilisent des valeurs décimales exactes. Le montant de chaque ligne est le produit de la quantité et du prix unitaire, arrondi une seule fois à deux décimales, avec arrondi au supérieur lorsque la valeur est exactement à mi-chemin. Un montant de ligne arrondi à zéro est refusé.

**RG-V2-MON-04 — Somme des lignes et comparaisons.** Le total d’un document est la somme des totaux de ligne déjà arrondis. L’estimation et les commandes appliquent la même convention. Le contrôle du plafond, du disponible et de la facture compare les montants exacts selon ces règles. L’arrondi d’un pourcentage affiché n’intervient pas dans la décision.

**RG-V2-MON-05 — Borne des montants.** La borne de 999 999 999 999,99 MAD s’applique aux saisies, aux résultats et aux sommes. Tout dépassement est refusé. Cette borne garantit la validité des montants et la décision d’approbation reste humaine.

### 7.3. Validation financière

**RG-V2-FIN-01 — Décision humaine obligatoire.** FINANCE décide seule sur une demande soumise. Toute approbation, y compris pour un petit achat, résulte d’une décision humaine explicite, quel que soit le montant.

**RG-V2-FIN-02 — Plafond initial, réservation et refus.** L’approbation initiale fixe le plafond au total estimé de la demande et réserve exactement ce montant sur le budget du dossier. Le refus explicite exige un motif et ne réserve aucun fonds.

**RG-V2-FIN-03 — Réexamen au moment de la décision.** Au moment de la décision, le système relit les données courantes et recalcule les soldes dans la même opération. Si seuls les soldes ont changé et restent suffisants, l’approbation peut aboutir et les résultats actualisés sont affichés. Un changement du contenu métier examiné exige une nouvelle consultation et une nouvelle décision explicite.

**RG-V2-FIN-04 — Blocage en cas de fonds insuffisants.** Si les fonds manquent, le système bloque l’approbation, affiche le montant manquant et laisse la demande en attente et les montants inchangés. Ce blocage est distinct d’un refus explicite.

**RG-V2-FIN-05 — Données d’aide à la décision.** Avant approbation, FINANCE voit sur le budget de référence l’alloué, le consommé, l’engagé, le disponible, le montant total demandé, l’engagé prévisionnel et le disponible prévisionnel. Une comparaison graphique avant et après illustre les montants.

**RG-V2-FIN-06 — Ratios d’impact.** Les ratios affichent le montant demandé rapporté à l’alloué annuel puis au disponible. Pour chaque dénominateur nul, afficher « Non applicable ». Les pourcentages sont indicatifs et n’introduisent aucun seuil automatique d’approbation ou de refus.

**RG-V2-FIN-07 — Calcul de la projection.** Pour un impact à engager de montant X, l’engagé prévisionnel est l’engagé actuel plus X et le disponible prévisionnel est le disponible actuel moins X. Lorsque le disponible ne couvre pas X, la comparaison indique l’insuffisance et le manque, sans présenter un solde négatif comme une situation autorisée.

**RG-V2-FIN-08 — Portée indicative de la consultation.** Les données affichées décrivent une situation prévisionnelle. Les consultations ne réservent rien et ne garantissent pas le disponible au moment de la décision.

### 7.4. Budgets et exercices budgétaires

**RG-V2-BUD-01 — Budget annuel départemental.** FINANCE crée et gère un seul budget par département et par exercice annuel. Aucune allocation n’est définie par catégorie.

**RG-V2-BUD-02 — Équilibre budgétaire.** Les montants alloués, engagés, consommés et disponibles sont non négatifs. Le disponible est égal à l’alloué moins l’engagé et le consommé. L’alloué est au moins égal à l’engagé plus le consommé.

**RG-V2-BUD-03 — Ajustement justifié de l’allocation.** Toute modification de l’allocation par FINANCE constitue une opération distincte, justifiée et auditée. Une baisse respecte l’invariant d’allocation. Une approbation ne modifie jamais automatiquement l’allocation.

**RG-V2-BUD-04 — Éligibilité de l’exercice.** MANAGER choisit un budget existant de son département pour l’exercice courant ou un exercice futur. Le système revérifie cette éligibilité à la soumission. L’année courante se lit selon la date de l’entreprise dans le fuseau Africa/Casablanca.

**RG-V2-BUD-05 — Budget de référence figé.** Après la soumission, le budget choisi reste celui du dossier et de toutes ses commandes, hausses, libérations et consommations, même après changement d’année. Le MVP ne prévoit aucun transfert ou report budgétaire automatique.

**RG-V2-BUD-06 — Insuffisance de fonds et opérations existantes.** L’insuffisance du disponible bloque toute nouvelle réservation ou hausse. Elle ne bloque pas la consommation ni la libération d’un engagement existant et cohérent lorsque les autres conditions sont satisfaites.

### 7.5. Engagements financiers

Le disponible diminue à l’engagement, augmente à la libération et reste identique lors du transfert d’une part engagée vers le consommé.

**RG-V2-ENG-01 — Engagement global avant confirmation.** Avant confirmation groupée, l’engagement est global pour le dossier. Après l’approbation initiale et après chaque hausse acceptée, l’engagement global est égal au plafond courant.

**RG-V2-ENG-02 — Libération de l’excédent à la confirmation.** À la confirmation groupée, l’engagement est ramené au total confirmé. L’excédent est libéré immédiatement. À égalité, aucun montant supplémentaire n’est engagé ou libéré.

**RG-V2-ENG-03 — Parts engagées par commande.** Après confirmation, chaque commande porte une part engagée identifiable égale à son montant TTC confirmé. L’engagement restant du dossier correspond à la somme des parts encore actives sur le budget de référence.

**RG-V2-ENG-04 — Neutralité de la réception, de la facture et du litige.** La réception, l’enregistrement d’une facture et l’ouverture d’un litige n’ont aucun effet de consommation ou de libération sur l’engagement.

**RG-V2-ENG-05 — Consommation de la part à la clôture.** À la clôture financière d’une commande, la part active de cette commande est transférée de l’engagé au consommé une seule fois et à montant égal. Le disponible reste inchangé.

**RG-V2-ENG-06 — Libération de la part à l’annulation.** Une annulation admissible après confirmation libère uniquement la part active de la commande concernée, une seule fois. Le disponible augmente de ce montant, sans modifier le consommé ni les parts des autres commandes.

### 7.6. Plafonds financiers et demandes de hausse

**RG-V2-AUT-01 — Demande unique en attente.** Sur un dossier approuvé, BUYER peut demander une hausse du plafond avant la confirmation groupée. Une seule demande de hausse peut être en attente par dossier.

**RG-V2-AUT-02 — Contenu et devis obligatoire.** La demande identifie le plafond de référence, le nouveau plafond total strictement supérieur, un motif et un devis justificatif obligatoire.

**RG-V2-AUT-03 — Portée de l’autorisation.** L’autorisation porte sur le besoin, les quantités approuvées et le plafond total. Le devis justifie la hausse. Après autorisation, un changement de fournisseur ou d’offre n’exige pas de nouvelle autorisation si le besoin, les quantités et le plafond restent respectés.

**RG-V2-AUT-04 — Contrôle d’admissibilité de la hausse.** FINANCE seul accepte ou refuse la hausse. L’acceptation exige une demande toujours en attente, un dossier admissible, un plafond de référence toujours courant, un engagement cohérent et un disponible suffisant pour la différence. Une base d’autorisation devenue caduque exige un nouvel examen, sans recalage automatique.

**RG-V2-AUT-05 — Effets de la décision.** Une hausse acceptée augmente le plafond et engage uniquement la différence avec le plafond courant. Un refus motivé laisse le plafond et l’engagement antérieurs inchangés.

**RG-V2-AUT-06 — Retrait et conservation des preuves.** BUYER peut retirer sa demande de hausse en attente avant décision. Le retrait laisse les montants inchangés. Les demandes, décisions, retraits et devis restent historisés.

**RG-V2-AUT-07 — Projection du seul écart.** La projection de hausse indique le plafond courant, l’engagement du dossier, le nouveau plafond demandé, la différence à engager, l’impact de cette différence sur le disponible et le disponible prévisionnel. La comparaison avant et après utilise uniquement la différence, puisque l’engagé courant inclut déjà l’engagement du dossier.

**RG-V2-AUT-08 — Blocage et limite de la période de hausse.** Une hausse en attente bloque la confirmation groupée jusqu’à décision ou retrait. Une fois le groupe confirmé, aucune nouvelle hausse n’est possible.

### 7.7. Préparation et confirmation des commandes

**RG-V2-CMD-01 — Préparation multifournisseur.** Sur une demande approuvée, BUYER recherche des offres et prépare une ou plusieurs commandes en brouillon. Chaque commande possède une référence unique, un seul fournisseur et ses propres lignes et montants. Les lignes d’un même fournisseur sont de préférence regroupées.

**RG-V2-CMD-02 — Affectation entière des lignes.** Chaque ligne de demande est affectée entièrement à une seule commande, avec son besoin, son unité et sa quantité approuvés. Le fractionnement entre commandes est exclu. Si la répartition exige de fractionner une ligne déjà approuvée, FINANCE annule le dossier avant confirmation groupée et MANAGER soumet une demande reformulée.

**RG-V2-CMD-03 — Modification et retrait des brouillons.** En brouillon, BUYER peut modifier le choix du fournisseur et les prix unitaires réels dans le respect du besoin approuvé. Des prix réels peuvent manquer tant que la commande est en brouillon. La préparation des commandes ne modifie pas l’engagement. Avant la confirmation groupée, BUYER peut supprimer uniquement un brouillon sans ligne, sans effet budgétaire. Le brouillon retiré ne participe plus au groupe et sa trace reste consultable dans le dossier.

**RG-V2-CMD-04 — Couverture exacte du groupe.** BUYER confirme le groupe en une fois. La demande doit être approuvée et le groupe doit comprendre au moins une commande. Chacune est en brouillon, contient au moins une ligne et contribue à couvrir exactement les lignes approuvées. Toute ligne absente, dupliquée, ajoutée ou modifiée bloque l’ensemble.

**RG-V2-CMD-05 — Fournisseurs, prix et engagement admissibles.** La confirmation exige des fournisseurs actifs et des prix et montants valides sur toutes les lignes. Elle exige aussi un engagement actif cohérent avec le plafond courant et aucune hausse en attente.

**RG-V2-CMD-06 — Respect du plafond du dossier.** Le système recalcule le total cumulé des commandes. Le groupe ne peut être confirmé au-delà du plafond, même si le budget dispose de fonds. Si BUYER maintient un total au-dessus du plafond, il doit obtenir une autorisation supplémentaire avant de confirmer.

**RG-V2-CMD-07 — Confirmation indivisible.** La confirmation des commandes, le gel des montants et l’ajustement de l’engagement constituent une opération indivisible. Si une condition échoue, toutes les commandes restent en brouillon et les montants métier restent inchangés.

**RG-V2-CMD-08 — Gel des commandes et traitement individuel.** Après confirmation groupée, aucune commande n’est ajoutée ou remplacée. Les données et conditions confirmées sont immuables. Chaque commande poursuit indépendamment sa réception, sa facturation, son contrôle financier ou son annulation.

**RG-V2-CMD-09 — Confirmation interne et transmission réelle.** La confirmation est interne. BUYER consigne séparément la transmission réelle au fournisseur, avec sa date et l’identité de la personne qui l’enregistre. La confirmation seule ne déclenche aucun envoi et ne prouve aucune transmission.

**RG-V2-CMD-10 — Distinction des trois totaux.** Le dossier conserve distinctement le total estimé, le plafond autorisé et le total des commandes effectivement confirmées.

### 7.8. Fournisseurs

**RG-V2-FOU-01 — Gestion du référentiel.** BUYER gère le référentiel des fournisseurs, réutilise une fiche existante et peut en créer une pour un nouvel établissement facturant.

**RG-V2-FOU-02 — Identité de l’établissement facturant.** Un établissement marocain est identifié par un ICE obligatoire, unique et composé de 15 chiffres. Pour un établissement étranger, la combinaison du pays et de l’identifiant professionnel équivalent est obligatoire et unique.

**RG-V2-FOU-03 — Stabilité de l’identifiant professionnel.** L’identifiant professionnel associé à l’établissement facturant reste stable après utilisation dans une commande.

**RG-V2-FOU-04 — Effet d’une désactivation.** Un fournisseur désactivé empêche la confirmation d’une nouvelle commande qui le référence. Les commandes déjà confirmées poursuivent leur cycle normalement.

**RG-V2-FOU-05 — Limites du référentiel interne.** Le MVP prévoit le contrôle du référentiel interne. Il ne comporte ni intégration avec une administration externe ni fusion automatique de fournisseurs.

### 7.9. Transmission des commandes et justificatifs

La consignation de la transmission réelle relève de **RG-V2-CMD-09**. Les règles suivantes précisent les justificatifs acceptés et le bon de commande établi après confirmation.

**RG-V2-DOC-01 — Formats et pièces requises.** Les formats de justificatif acceptés sont PDF, JPG et PNG. Leur contenu est contrôlé manuellement. Le devis est obligatoire pour demander une hausse et la facture est obligatoire pour clôturer. Le bon de livraison et la photo associée à un signalement sont facultatifs.

**RG-V2-DOC-02 — Bon de commande issu de données figées.** Une fois la commande confirmée, le système génère un bon de commande PDF à partir des informations immuables de la confirmation. Il restitue les informations historiques de l’entreprise et du fournisseur, les références, les lignes, les unités, les quantités et les prix.

**RG-V2-DOC-03 — Génération indépendante du mouvement financier.** La génération PDF est indépendante de la transaction financière. Un échec n’annule pas la confirmation. Le téléchargement ou la régénération peut être relancé sans modifier le dossier ni répéter un mouvement budgétaire.

### 7.10. Réception et non-conformités

**RG-V2-REC-01 — Réception complète et conforme.** Le MANAGER actif du département demandeur confirme, pour chaque commande confirmée, la réception complète et conforme. Pour une prestation, la confirmation atteste son acceptation. La réception est datée et ne peut être confirmée qu’une fois.

**RG-V2-REC-02 — Signalement d’un écart.** MANAGER signale une livraison incomplète ou non conforme avec un motif non vide. Une photo peut être jointe. Le signalement ne constitue pas une réception partielle validée.

**RG-V2-REC-03 — Suivi auprès du fournisseur.** BUYER suit la résolution auprès du fournisseur et peut ajouter des notes datées et attribuées. Le problème, son ancienneté et la personne chargée du suivi restent visibles selon les droits.

**RG-V2-REC-04 — Résolution et réception simultanées.** Lors de la réception complète et conforme, le MANAGER actif confirme la résolution des non-conformités concernées. La réception et les résolutions sont enregistrées ensemble, avec une trace par incident. Un incident encore ouvert empêche la réception conforme et la clôture financière.

**RG-V2-REC-05 — Traitement des litiges complexes.** Les litiges complexes impliquant pénalités, avoirs, remboursements ou règlement juridique sont traités hors MVP. Le dossier reste dans son état réel et son engagement reste actif en l’absence d’une issue métier admissible, sans expiration ni libération automatique.

### 7.11. Factures et corrections

**RG-V2-FAC-01 — Dépôt de la facture.** Pour une commande confirmée, non clôturée et non annulée, BUYER enregistre la facture avec le fournisseur facturant, le numéro original, la date, le montant TTC et le justificatif obligatoire. L’enregistrement reste possible pendant l’examen d’une demande d’annulation. La facture et la réception peuvent être enregistrées dans les deux ordres.

**RG-V2-FAC-02 — Facture courante et facture finale.** Une commande possède au plus une facture courante et une seule facture finale valide. Une facture couvre une seule commande. Les factures consolidées, partielles, les acomptes et les avoirs restent hors MVP.

**RG-V2-FAC-03 — Correction avant l’état terminal.** BUYER peut corriger la version courante tant que la commande n’est ni clôturée ni annulée. Le numéro peut rester identique ou changer selon la correction réelle.

**RG-V2-FAC-04 — Conservation des versions.** Chaque version conserve les informations saisies, le justificatif original, l’auteur, la date et les décisions et motifs de refus associés. Une correction ne remplace pas ces preuves dans l’historique.

**RG-V2-FAC-05 — Clé de détection des doublons.** La clé de doublon combine l’établissement facturant et le numéro comparé sans espaces extérieurs ni distinction de casse. Les zéros initiaux, espaces internes et signes de ponctuation sont significatifs. Le numéro original est conservé.

**RG-V2-FAC-06 — Réservation persistante de la clé.** L’enregistrement effectif d’une facture techniquement valide réserve sa clé pour la commande. Une version techniquement valide présente les champs requis, un numéro non vide après suppression des espaces extérieurs et un justificatif au format accepté. Une saisie qui n’est pas enregistrée ne réserve pas la clé. La réservation subsiste après refus FINANCE, correction ou annulation.

**RG-V2-FAC-07 — Réutilisation limitée à la même commande.** La même clé peut être réutilisée pour une correction dans la commande à laquelle elle est réservée. Toute association à une autre commande est interdite, y compris en cas de dépôts concurrents.

### 7.12. Annulations

**RG-V2-ANN-01 — Acteur et motif avant confirmation.** Le MANAGER actif peut annuler un dossier en brouillon ou soumis avant approbation. Après approbation et avant confirmation groupée, seul FINANCE peut annuler le dossier. Toute annulation d’un dossier hors brouillon exige un motif non vide.

**RG-V2-ANN-02 — Effets de l’annulation du dossier.** Avant confirmation groupée, l’annulation du dossier met également fin à tous ses brouillons de commande et à sa demande de hausse éventuellement en attente. Ces effets et la libération intégrale de l’engagement actif, s’il existe, sont indissociables. Sans engagement, l’annulation n’a aucun effet budgétaire.

**RG-V2-ANN-03 — Demande et retrait après confirmation.** Après confirmation groupée, le MANAGER actif du département demande l’annulation d’une commande précise avec un motif. Il peut retirer la demande tant que FINANCE n’a pas pris sa décision finale.

**RG-V2-ANN-04 — Attestation en l’absence de transmission.** Si le bon de commande n’a jamais été transmis, BUYER produit une attestation datée et motivée confirmant l’absence de transmission et d’obligation financière.

**RG-V2-ANN-05 — Preuve du fournisseur après transmission.** Si la commande a été transmise, BUYER contacte le fournisseur et conserve une confirmation écrite et datée. Elle identifie le fournisseur et la commande et atteste son annulation effective sans obligation financière résiduelle. Un courriel ou un document justificatif peut servir de preuve.

**RG-V2-ANN-06 — Faits enregistrables pendant l’examen.** Une livraison ou une facture réellement reçue peut être enregistrée pendant l’examen d’une demande d’annulation. La clôture financière reste bloquée tant que la demande d’annulation est en attente.

**RG-V2-ANN-07 — Effet d’une réception conforme sur l’éligibilité.** Une commande clôturée ou déjà réceptionnée conformément n’est pas éligible à l’annulation simple. Si une réception conforme intervient pendant l’examen, la demande ne peut plus être acceptée. Son retrait ou son refus lève le blocage lié à l’attente.

**RG-V2-ANN-08 — Vérification de l’absence d’obligation résiduelle.** FINANCE contrôle les preuves et l’état courant avant d’accepter ou de refuser l’annulation. Une livraison, une facture, des frais ou une obligation financière non résolus empêchent la libération de l’engagement. L’absence de réponse du fournisseur ou de facture ne suffit pas comme preuve.

**RG-V2-ANN-09 — Effets de la décision ou du retrait.** Une acceptation admissible annule la commande et libère dans une seule opération sa seule part active. Un refus motivé ou un retrait ne libère rien. Une commande annulée ne peut ni être réactivée ni être remplacée dans ce dossier.

### 7.13. Clôture financière

**RG-V2-CLO-01 — Admissibilité de la commande.** FINANCE contrôle chaque commande individuellement. Elle doit être confirmée, avec une réception complète et conforme, aucune non-conformité ouverte et aucune demande d’annulation en attente.

**RG-V2-CLO-02 — Rapprochement de la facture et de l’engagement.** FINANCE vérifie manuellement le justificatif de la facture courante. La clôture exige le même fournisseur pour la commande et la facture, l’égalité exacte des montants TTC, l’absence de doublon et une part engagée active égale au montant confirmé.

**RG-V2-CLO-03 — Version effectivement examinée.** FINANCE valide explicitement la version qu’elle a effectivement examinée. Une nouvelle version déposée entre examen et décision bloque la clôture jusqu’à nouvel examen.

**RG-V2-CLO-04 — Validation, consommation et refus.** La validation clôture la commande et consomme sa part engagée dans une seule opération non répétable. Un refus FINANCE exige un motif. Un refus ou une non-conformité laisse l’engagement actif et permet de corriger le dossier avant nouvelle décision.

**RG-V2-CLO-05 — Portée de la clôture.** La clôture atteste la validation et l’imputation de la dépense au budget. Le paiement au fournisseur et les écritures comptables relèvent de processus hors périmètre.

**RG-V2-CLO-06 — Calcul de l’état final du dossier.** Après confirmation groupée, la demande reste ouverte tant qu’au moins une commande n’est ni clôturée ni annulée. Lorsque toutes sont terminales, la demande est annulée si toutes sont annulées, sinon clôturée. La détermination de cet état tient compte des transitions concurrentes.

**RG-V2-CLO-07 — Caractère terminal et historique.** Une demande clôturée ou annulée et une commande clôturée ou annulée sont terminales. Leur historique reste consultable dans le périmètre autorisé.

### 7.14. Traçabilité et audit

**RG-V2-TRC-01 — Instantanés du besoin et de la commande.** Conserver un instantané des informations utiles pour relire le besoin soumis et reproduire les documents confirmés. Les données de catégorie et de ligne à la soumission et les données du bon de commande à la confirmation restent compréhensibles après modification d’un référentiel.

**RG-V2-TRC-02 — Protection des référentiels historiques.** Une catégorie ou une fiche fournisseur utilisée historiquement ne peut pas être supprimée physiquement. Une modification ou désactivation ne change ni les pièces ni les informations historiques.

**RG-V2-TRC-03 — Contenu d’une trace sensible.** L’audit d’une action sensible conserve l’action, l’identité de son auteur, la date et l’heure, les états avant et après si applicables, le motif lorsqu’il est requis et les montants avant et après pour les décisions budgétaires.

**RG-V2-TRC-04 — Événements couverts par l’historique.** L’historique couvre notamment la création et la soumission, les décisions FINANCE, les ajustements d’allocation, les hausses, les confirmations, le retrait des brouillons de commande vides, la transmission réelle au fournisseur, les demandes et décisions d’annulation avec leurs preuves, les réceptions, les incidents, leur suivi et la confirmation de leur résolution, les versions de facture et les clôtures. Les actions réussies et leurs traces métier sont conservées avec leurs effets.

**RG-V2-TRC-05 — Trace des refus et blocages.** Les refus financiers explicites et les blocages pour budget insuffisant ou plafond dépassé sont tracés. Un blocage pour insuffisance ou dépassement ne change ni l’état ni les montants métier.

#### Cohérence des opérations simultanées

**RG-V2-INV-01 — Contrôle à la décision et indivisibilité.** Au moment d’une opération financière, le système revérifie les droits de la personne et l’état courant. Les transitions et mouvements admissibles sont appliqués ensemble sur le dossier, les commandes et le budget concernés.

**RG-V2-INV-02 — Préservation des crédits et effet unique.** Les décisions et ajustements concurrents d’un même budget ne peuvent pas rendre le disponible négatif. Répéter une action déjà appliquée ou tenter une transition incompatible ne produit aucun effet supplémentaire.

**RG-V2-INV-03 — Décisions concurrentes avant confirmation.** Une modification du groupe, une hausse, une annulation du dossier et une confirmation groupée concurrentes sont appréciées sur l’état courant. Aucune confirmation partielle, hausse postérieure à la confirmation ou libération sur une base obsolète ne peut être appliquée.

**RG-V2-INV-04 — Décisions concurrentes sur une commande.** Une annulation, une réception, une correction de facture et une clôture financière concurrentes sur une commande respectent leurs conditions à l’instant de la décision. Une part engagée ne peut pas être à la fois consommée et libérée. Une validation ne peut pas utiliser une version de facture remplacée.

**RG-V2-INV-05 — Unicité des clés et état global concurrent.** Deux dépôts concurrents de la même clé de facture sur des commandes distinctes ne peuvent pas réserver cette clé deux fois. Deux opérations finales sur des commandes différentes du même dossier préservent leurs effets individuels et déterminent l’état global sur l’ensemble des commandes.

## 8. Conception du modèle métier

Le département relie l’organisation des utilisateurs au suivi des achats. Un compte relève d’un département et porte un rôle. Un budget appartient à un département pour un exercice annuel donné. La demande conserve le département d’origine et le budget retenu à la soumission. Ses lignes décrivent les biens ou services et se rattachent chacune à une catégorie d’achat.

Le modèle distingue la demande d’achat de la commande. Une demande approuvée peut conduire à plusieurs commandes, chacune associée à un fournisseur. Une ligne de commande renvoie à la ligne de demande qu’elle reprend. Une fois le groupe confirmé, chaque ligne approuvée est couverte par une seule ligne de commande. Les demandes de hausse se rattachent à la demande d’achat. Le plafond et les montants engagés rendent lisible le passage de l’autorisation globale aux parts propres aux commandes.

La commande sert de point de rattachement à la réception, aux non-conformités, aux versions de facture et aux demandes d’annulation. Une même commande peut avoir plusieurs versions de facture dans son historique, dont au plus une est courante à un instant donné. La version désigne son établissement facturant, que la finance rapproche du fournisseur de la commande. Les entrées d’audit permettent de relire les actions sensibles dans leur contexte et, lors d’une décision sur facture, de retrouver la version effectivement examinée.

*[Emplacement réservé pour le diagramme de classes final]*

**Figure 1 — Diagramme de classes de Tadbir**

## 9. Conclusion

Tadbir associe le déroulement d’un achat à ses conséquences budgétaires. L’entreprise dispose d’un dossier commun pour coordonner ses équipes, d’un plafond explicite lors de la préparation des commandes et de preuves pour rapprocher la réception et la facture. La distinction entre engagement, consommation et libération permet de suivre les crédits tout au long du processus.

Le MVP V2 fixe une frontière claire au contrôle financier interne. La clôture atteste une dépense validée et imputée au budget, tandis que l’exécution du paiement relève d’un processus distinct. Ce périmètre permet d’établir un cycle complet de décision, de suivi et de traçabilité, y compris lorsque plusieurs commandes d’un même dossier aboutissent à des issues différentes.
