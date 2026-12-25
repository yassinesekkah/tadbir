# ProcureFlow — Règles métier du MVP V2

Ce document et le [périmètre fonctionnel V2](project-overview.md) constituent la référence métier validée. Les identifiants `RG-V2` sont propres à ce référentiel. Conserver un identifiant lorsque sa règle est précisée et ne jamais réutiliser un identifiant retiré. Les critères du backlog, les diagrammes et les documents techniques encore en cours de migration doivent être lus à la lumière de cette référence.

**Vocabulaire.** Un dossier réunit une demande d'achat et ses commandes. Le plafond est le montant total autorisé avant confirmation groupée. Une part engagée est le montant confirmé d'une commande qui reste à consommer ou à libérer. La clôture d'une commande est sa validation financière finale. La facture courante est la seule version soumise au contrôle à un instant donné.

## Organisation, comptes et responsabilités

| ID | Règle |
| --- | --- |
| RG-V2-ORG-01 | Une installation sert une seule entreprise. Chaque utilisateur appartient à un seul département et possède un seul rôle parmi ADMIN, MANAGER, FINANCE et BUYER. |
| RG-V2-ORG-02 | Un compte inactif ne peut ni accéder à l'application ni agir. Son identité et l'historique de ses actions restent conservés. ADMIN désactive et réactive par des actions dédiées. La désactivation révoque toutes les sessions. La réactivation respecte l'unicité du MANAGER actif et ne rouvre aucune ancienne session. |
| RG-V2-ORG-03 | ADMIN administre les comptes, leurs rôles, les départements et les catégories. Ce rôle n'accorde aucun droit de validation métier. |
| RG-V2-ORG-04 | Un département compte au plus un MANAGER actif. Le MANAGER actif consulte les dossiers du département et exerce les actions de ce rôle sur ce périmètre. |
| RG-V2-ORG-05 | Le département d'un dossier est fixé dès sa création. Un changement d'affectation ne déplace ni le dossier ni son historique. |
| RG-V2-ORG-06 | Le nouveau MANAGER actif reprend les brouillons et poursuit les actions autorisées sur les dossiers soumis. L'ancien perd les accès liés à son ancienne affectation. Sans MANAGER actif, les actions réservées à ce rôle attendent son remplacement. |
| RG-V2-ORG-07 | FINANCE consulte l'ensemble des demandes et des budgets. BUYER consulte les demandes approuvées financièrement et les dossiers de commande qui en découlent, historique compris. Une demande annulée sans commande sort de son périmètre. |
| RG-V2-ORG-08 | BUYER voit le plafond, les prix et totaux renseignés et le blocage éventuel pour dépassement, sans accès aux soldes budgétaires globaux ni aux projections réservées à FINANCE. |
| RG-V2-ORG-09 | Le rôle actif et le périmètre autorisé sont vérifiés à chaque consultation ou action. Les accès par identifiant, documents, historiques, listes, filtres, compteurs et tableaux de bord respectent les mêmes droits que les dossiers sources. |
| RG-V2-ORG-10 | FINANCE ne peut approuver une demande créée ou soumise par la même personne, y compris après changement de rôle. |
| RG-V2-ORG-11 | FINANCE ne peut autoriser une hausse demandée par la même personne. |
| RG-V2-ORG-12 | FINANCE ne peut valider une annulation que la même personne a demandée ou attestée. |
| RG-V2-ORG-13 | FINANCE ne peut clôturer une commande que la même personne a confirmée ou réceptionnée. |
| RG-V2-ORG-14 | FINANCE ne peut valider une facture dont la même personne a déposé la version examinée. |
| RG-V2-ORG-15 | Une même personne FINANCE peut prendre plusieurs décisions financières successives si aucun acte incompatible ne lui est attribué. Les incompatibilités s'appliquent à l'identité historique, avec les mêmes règles pour tous les dossiers. Le MVP ne prévoit ni configuration de ces incompatibilités ni approbation multiniveau. |

## Catégories d'achat

| ID | Règle |
| --- | --- |
| RG-V2-CAT-01 | ADMIN crée, modifie et désactive les catégories d'achat. Chaque ligne de demande est rattachée à une catégorie. |
| RG-V2-CAT-02 | La catégorie de chaque ligne doit être active lors d'une nouvelle soumission. Sa désactivation ultérieure ne modifie pas une ligne déjà soumise. |

## Fournisseurs

| ID | Règle |
| --- | --- |
| RG-V2-FOU-01 | BUYER gère le référentiel des fournisseurs, réutilise une fiche existante et peut en créer une pour un nouvel établissement facturant. |
| RG-V2-FOU-02 | Un établissement marocain est identifié par un ICE obligatoire, unique et composé de 15 chiffres. Pour un établissement étranger, la combinaison du pays et de l'identifiant professionnel équivalent est obligatoire et unique. |
| RG-V2-FOU-03 | L'identifiant professionnel associé à l'établissement facturant reste stable après utilisation dans une commande. |
| RG-V2-FOU-04 | Un fournisseur désactivé empêche la confirmation d'une nouvelle commande qui le référence. Les commandes déjà confirmées poursuivent leur cycle normalement. |
| RG-V2-FOU-05 | Le MVP prévoit le contrôle du référentiel interne. Il ne comporte ni intégration avec une administration externe ni fusion automatique de fournisseurs. |

## Budgets et exercices

| ID | Règle |
| --- | --- |
| RG-V2-BUD-01 | FINANCE crée et gère un seul budget par département et par exercice annuel. Aucune allocation n'est définie par catégorie. |
| RG-V2-BUD-02 | Les montants alloués, engagés, consommés et disponibles sont non négatifs. Le disponible est égal à l'alloué moins l'engagé et le consommé. L'alloué est au moins égal à l'engagé plus le consommé. |
| RG-V2-BUD-03 | Toute modification de l'allocation par FINANCE constitue une opération distincte, justifiée et auditée. Une baisse respecte l'invariant d'allocation. Une approbation ne modifie jamais automatiquement l'allocation. |
| RG-V2-BUD-04 | MANAGER choisit un budget existant de son département pour l'exercice courant ou un exercice futur. Le système revérifie cette éligibilité à la soumission. L'année courante se lit selon la date de l'entreprise dans le fuseau `Africa/Casablanca`. |
| RG-V2-BUD-05 | Après la soumission, le budget choisi reste celui du dossier et de toutes ses commandes, hausses, libérations et consommations, même après changement d'année. Le MVP ne prévoit aucun transfert ou report budgétaire automatique. |
| RG-V2-BUD-06 | L'insuffisance du disponible bloque toute nouvelle réservation ou hausse. Elle ne bloque pas la consommation ni la libération d'un engagement existant et cohérent lorsque les autres conditions sont satisfaites. |

## Demandes d'achat

| ID | Règle |
| --- | --- |
| RG-V2-DEM-01 | Le MANAGER actif crée une demande pour son département. Elle naît en brouillon avec une référence unique, un auteur, un département, un objet et une date. |
| RG-V2-DEM-02 | Le MANAGER actif du département peut modifier et soumettre un brouillon, y compris après le remplacement de l'auteur. La soumission exige un besoin justifié, au moins une ligne valide et un budget éligible. |
| RG-V2-DEM-03 | Une ligne libre de bien ou de service comporte une catégorie, une description, une quantité, une unité de mesure et un prix unitaire estimé TTC. |
| RG-V2-DEM-04 | Le système calcule le total estimé à partir des lignes. La soumission directe à FINANCE ne réserve aucun fonds et reste possible si le budget éligible existe, même si son disponible est insuffisant. |
| RG-V2-DEM-05 | Les données soumises sont figées. Une demande refusée ou annulée est terminale. Si le besoin persiste, il fait l'objet d'une nouvelle demande. |

## Approbation financière et aide à la décision

| ID | Règle |
| --- | --- |
| RG-V2-FIN-01 | Seul FINANCE décide sur une demande soumise. Toute approbation est explicite et humaine, indépendamment du montant. Les petits achats ne sont pas approuvés automatiquement. |
| RG-V2-FIN-02 | L'approbation initiale fixe le plafond au total estimé de la demande et réserve exactement ce montant sur le budget du dossier. Le refus explicite exige un motif et ne réserve aucun fonds. |
| RG-V2-FIN-03 | À la décision financière, le système relit la situation courante et recalcule transactionnellement les soldes nécessaires. Si seuls les soldes ont changé et que l'approbation reste admissible, elle peut aboutir et les résultats actualisés sont affichés. Si le contenu métier examiné a changé, FINANCE le consulte de nouveau et prend une nouvelle décision explicite. |
| RG-V2-FIN-04 | Si les fonds manquent, le système bloque l'approbation, affiche le montant manquant et laisse la demande en attente et les montants inchangés. Ce blocage est distinct d'un refus explicite. |
| RG-V2-FIN-05 | Avant approbation, FINANCE voit sur le budget de référence l'alloué, le consommé, l'engagé, le disponible, le montant total demandé, l'engagé prévisionnel et le disponible prévisionnel. Une comparaison graphique avant et après illustre les montants. |
| RG-V2-FIN-06 | Les ratios affichent le montant demandé rapporté à l'alloué annuel puis au disponible. Pour chaque dénominateur nul, afficher « Non applicable ». Les pourcentages sont indicatifs et n'introduisent aucun seuil automatique d'approbation ou de refus. |
| RG-V2-FIN-07 | Pour un impact à engager de montant X, l'engagé prévisionnel est l'engagé actuel plus X et le disponible prévisionnel est le disponible actuel moins X. Lorsque le disponible ne couvre pas X, la comparaison indique l'insuffisance et le manque, sans présenter un solde négatif comme une situation autorisée. |
| RG-V2-FIN-08 | Les données affichées décrivent une situation prévisionnelle. Les consultations ne réservent rien et ne garantissent pas le disponible au moment de la décision. |

## Autorisations financières supplémentaires

| ID | Règle |
| --- | --- |
| RG-V2-AUT-01 | Sur un dossier approuvé, BUYER peut demander une hausse du plafond avant la confirmation groupée. Une seule demande de hausse peut être en attente par dossier. |
| RG-V2-AUT-02 | La demande identifie le plafond de référence, le nouveau plafond total strictement supérieur, un motif et un devis justificatif obligatoire. |
| RG-V2-AUT-03 | L'autorisation porte sur le besoin, les quantités approuvées et le plafond total. Le devis justifie la hausse. Après autorisation, un changement de fournisseur ou d'offre n'exige pas de nouvelle autorisation si le besoin, les quantités et le plafond restent respectés. |
| RG-V2-AUT-04 | FINANCE seul accepte ou refuse la hausse. L'acceptation exige une demande toujours en attente, un dossier admissible, un plafond de référence toujours courant, un engagement cohérent et un disponible suffisant pour la différence. Une base d'autorisation devenue caduque exige un nouvel examen, sans recalage automatique. |
| RG-V2-AUT-05 | Une hausse acceptée augmente le plafond et engage uniquement la différence avec le plafond courant. Un refus motivé laisse le plafond et l'engagement antérieurs inchangés. |
| RG-V2-AUT-06 | BUYER peut retirer sa demande de hausse en attente avant décision. Le retrait laisse les montants inchangés. Les demandes, décisions, retraits et devis restent historisés. |
| RG-V2-AUT-07 | La projection de hausse indique le plafond courant, l'engagement du dossier, le nouveau plafond demandé, la différence à engager, l'impact de cette différence sur le disponible et le disponible prévisionnel. La comparaison avant et après utilise uniquement la différence, puisque l'engagé courant inclut déjà l'engagement du dossier. |
| RG-V2-AUT-08 | Une hausse en attente bloque la confirmation groupée jusqu'à décision ou retrait. Une fois le groupe confirmé, aucune nouvelle hausse n'est possible. |

## Commandes multifournisseurs et confirmation groupée

| ID | Règle |
| --- | --- |
| RG-V2-CMD-01 | Sur une demande approuvée, BUYER recherche des offres et prépare une ou plusieurs commandes en brouillon. Chaque commande possède une référence unique, un seul fournisseur et ses propres lignes et montants. Les lignes d'un même fournisseur sont de préférence regroupées. |
| RG-V2-CMD-02 | Chaque ligne de demande est affectée entièrement à une seule commande, avec son besoin, son unité et sa quantité approuvés. Le fractionnement entre commandes est exclu. Si la répartition exige de fractionner une ligne déjà approuvée, FINANCE annule le dossier avant confirmation groupée et MANAGER soumet une demande reformulée. |
| RG-V2-CMD-03 | En brouillon, BUYER peut modifier le choix du fournisseur et les prix unitaires réels dans le respect du besoin approuvé. Des prix réels peuvent manquer tant que la commande est en brouillon. La préparation des commandes ne modifie pas l'engagement. Avant la confirmation groupée, BUYER peut supprimer uniquement un brouillon sans ligne, sans effet budgétaire. Le brouillon retiré ne participe plus au groupe et sa trace reste consultable dans le dossier. |
| RG-V2-CMD-04 | BUYER confirme ensemble toutes les commandes du dossier. La confirmation exige une demande approuvée, un groupe non vide de commandes en brouillon, des commandes non vides et la couverture exacte de chaque ligne approuvée. Une ligne absente, dupliquée, ajoutée ou modifiée bloque le groupe. |
| RG-V2-CMD-05 | La confirmation exige des fournisseurs actifs et des prix et montants valides sur toutes les lignes. Elle exige aussi un engagement actif cohérent avec le plafond courant et aucune hausse en attente. |
| RG-V2-CMD-06 | Le système recalcule le total cumulé des commandes. Le groupe ne peut être confirmé au-delà du plafond, même si le budget dispose de fonds. Si BUYER maintient un total au-dessus du plafond, il doit obtenir une autorisation supplémentaire avant de confirmer. |
| RG-V2-CMD-07 | La confirmation du groupe, la fixation de ses montants et l'ajustement de l'engagement sont atomiques. Si une condition échoue, toutes les commandes restent en brouillon et les montants métier restent inchangés. |
| RG-V2-CMD-08 | Après confirmation groupée, aucune commande n'est ajoutée ou remplacée. Les données et conditions confirmées sont immuables. Chaque commande poursuit indépendamment sa réception, sa facturation, son contrôle financier ou son annulation. |
| RG-V2-CMD-09 | La confirmation est interne. Elle ne constitue ni un envoi automatique du bon de commande ni une preuve de transmission au fournisseur. BUYER consigne la transmission réelle au fournisseur, avec sa date et l’identité de l’acteur qui l’enregistre. |
| RG-V2-CMD-10 | Le dossier conserve distinctement le total estimé, le plafond autorisé et le total des commandes effectivement confirmées. |

## Engagement, consommation et libération

| ID | Règle |
| --- | --- |
| RG-V2-ENG-01 | Avant confirmation groupée, l'engagement est global pour le dossier. Après l'approbation initiale et après chaque hausse acceptée, l'engagement global est égal au plafond courant. |
| RG-V2-ENG-02 | À la confirmation groupée, l'engagement est ramené au total confirmé. L'excédent est libéré immédiatement. À égalité, aucun montant supplémentaire n'est engagé ou libéré. |
| RG-V2-ENG-03 | Après confirmation, chaque commande porte une part engagée identifiable égale à son montant TTC confirmé. L'engagement restant du dossier correspond à la somme des parts encore actives sur le budget de référence. |
| RG-V2-ENG-04 | La réception, l'enregistrement d'une facture et l'ouverture d'un litige n'ont aucun effet de consommation ou de libération sur l'engagement. |
| RG-V2-ENG-05 | À la clôture financière d'une commande, la part active de cette commande est transférée de l'engagé au consommé une seule fois et à montant égal. Le disponible reste inchangé. |
| RG-V2-ENG-06 | Une annulation admissible après confirmation libère uniquement la part active de la commande concernée, une seule fois. Le disponible augmente de ce montant, sans modifier le consommé ni les parts des autres commandes. |

## Annulations

| ID | Règle |
| --- | --- |
| RG-V2-ANN-01 | Le MANAGER actif peut annuler un dossier en brouillon ou soumis avant approbation. Après approbation et avant confirmation groupée, seul FINANCE peut annuler le dossier. Toute annulation d'un dossier hors brouillon exige un motif non vide. |
| RG-V2-ANN-02 | Avant confirmation groupée, l'annulation du dossier met également fin à tous ses brouillons de commande et à sa demande de hausse éventuellement en attente. Ces effets et la libération intégrale de l'engagement actif, s'il existe, sont indissociables. Sans engagement, l'annulation n'a aucun effet budgétaire. |
| RG-V2-ANN-03 | Après confirmation groupée, le MANAGER actif du département demande l'annulation d'une commande précise avec un motif. Il peut retirer la demande tant que FINANCE n'a pas pris sa décision finale. |
| RG-V2-ANN-04 | Si le bon de commande n'a jamais été transmis, BUYER produit une attestation datée et motivée confirmant l'absence de transmission et d'obligation financière. |
| RG-V2-ANN-05 | Si la commande a été transmise, BUYER contacte le fournisseur et conserve une confirmation écrite et datée. Elle identifie le fournisseur et la commande et atteste son annulation effective sans obligation financière résiduelle. Un courriel ou un document justificatif peut servir de preuve. |
| RG-V2-ANN-06 | Une livraison ou une facture réellement reçue peut être enregistrée pendant l'examen d'une demande d'annulation. La clôture financière reste bloquée tant que la demande d'annulation est en attente. |
| RG-V2-ANN-07 | Une commande clôturée ou déjà réceptionnée conformément n'est pas éligible à l'annulation simple. Si une réception conforme intervient pendant l'examen, la demande ne peut plus être acceptée. Son retrait ou son refus lève le blocage lié à l'attente. |
| RG-V2-ANN-08 | FINANCE contrôle les preuves et l'état courant avant d'accepter ou de refuser l'annulation. Une livraison, une facture, des frais ou une obligation financière non résolus empêchent la libération de l'engagement. L'absence de réponse du fournisseur ou de facture ne suffit pas comme preuve. |
| RG-V2-ANN-09 | Une acceptation admissible annule la commande et libère atomiquement sa seule part active. Un refus motivé ou un retrait ne libère rien. Une commande annulée ne peut ni être réactivée ni être remplacée dans ce dossier. |

## Réception, non-conformités et litiges

| ID | Règle |
| --- | --- |
| RG-V2-REC-01 | Le MANAGER actif du département demandeur confirme, pour chaque commande confirmée, la réception complète et conforme. Pour une prestation, la confirmation atteste son acceptation. La réception est datée et ne peut être confirmée qu'une fois. |
| RG-V2-REC-02 | MANAGER signale une livraison incomplète ou non conforme avec un motif non vide. Une photo peut être jointe. Le signalement ne constitue pas une réception partielle validée. |
| RG-V2-REC-03 | BUYER suit la résolution auprès du fournisseur et peut ajouter des notes datées et attribuées. Le problème, son ancienneté et la personne chargée du suivi restent visibles selon les droits. |
| RG-V2-REC-04 | Lors de la réception complète et conforme, le MANAGER actif confirme la résolution des non-conformités concernées. La réception et les résolutions sont enregistrées ensemble, avec une trace par incident. Un incident encore ouvert empêche la réception conforme et la clôture financière. |
| RG-V2-REC-05 | Les litiges complexes impliquant pénalités, avoirs, remboursements ou règlement juridique sont traités hors MVP. Le dossier reste dans son état réel et son engagement reste actif en l'absence d'une issue métier admissible, sans expiration ni libération automatique. |

## Factures, corrections et doublons

| ID | Règle |
| --- | --- |
| RG-V2-FAC-01 | Pour une commande confirmée, non clôturée et non annulée, BUYER enregistre la facture avec le fournisseur facturant, le numéro original, la date, le montant TTC et le justificatif obligatoire. L'enregistrement reste possible pendant l'examen d'une demande d'annulation. La facture et la réception peuvent être enregistrées dans les deux ordres. |
| RG-V2-FAC-02 | Une commande possède au plus une facture courante et une seule facture finale valide. Une facture couvre une seule commande. Les factures consolidées, partielles, les acomptes et les avoirs restent hors MVP. |
| RG-V2-FAC-03 | BUYER peut corriger la version courante tant que la commande n'est ni clôturée ni annulée. Le numéro peut rester identique ou changer selon la correction réelle. |
| RG-V2-FAC-04 | Chaque version conserve les informations saisies, le justificatif original, l'auteur, la date et les décisions et motifs de refus associés. Une correction ne remplace pas ces preuves dans l'historique. |
| RG-V2-FAC-05 | La clé de doublon combine l'établissement facturant et le numéro comparé sans espaces extérieurs ni distinction de casse. Les zéros initiaux, espaces internes et signes de ponctuation sont significatifs. Le numéro original est conservé. |
| RG-V2-FAC-06 | L'enregistrement effectif d'une facture techniquement valide réserve sa clé pour la commande. Une version techniquement valide présente les champs requis, un numéro non vide après suppression des espaces extérieurs et un justificatif au format accepté. Une saisie qui n'est pas enregistrée ne réserve pas la clé. La réservation subsiste après refus FINANCE, correction ou annulation. |
| RG-V2-FAC-07 | La même clé peut être réutilisée pour une correction dans la commande à laquelle elle est réservée. Toute association à une autre commande est interdite, y compris en cas de dépôts concurrents. |

## Contrôle financier final et clôture globale

| ID | Règle |
| --- | --- |
| RG-V2-CLO-01 | FINANCE contrôle chaque commande individuellement. Elle doit être confirmée, avec une réception complète et conforme, aucune non-conformité ouverte et aucune demande d'annulation en attente. |
| RG-V2-CLO-02 | FINANCE vérifie manuellement le justificatif de la facture courante. La clôture exige le même fournisseur pour la commande et la facture, l'égalité exacte des montants TTC, l'absence de doublon et une part engagée active égale au montant confirmé. |
| RG-V2-CLO-03 | FINANCE valide explicitement la version qu'elle a effectivement examinée. Une nouvelle version déposée entre examen et décision bloque la clôture jusqu'à nouvel examen. |
| RG-V2-CLO-04 | La validation clôture la commande et consomme sa part engagée dans une seule opération non répétable. Un refus FINANCE exige un motif. Un refus ou une non-conformité laisse l'engagement actif et permet de corriger le dossier avant nouvelle décision. |
| RG-V2-CLO-05 | La clôture atteste une dépense validée et imputée au budget. Le paiement au fournisseur et les écritures comptables sont hors périmètre. |
| RG-V2-CLO-06 | Après confirmation groupée, la demande reste ouverte tant qu'au moins une commande n'est ni clôturée ni annulée. Lorsque toutes sont terminales, la demande est annulée si toutes sont annulées, sinon clôturée. La détermination de cet état tient compte des transitions concurrentes. |
| RG-V2-CLO-07 | Une demande clôturée ou annulée et une commande clôturée ou annulée sont terminales. Leur historique reste consultable dans le périmètre autorisé. |

## Quantités, unités et calculs monétaires

| ID | Règle |
| --- | --- |
| RG-V2-MON-01 | Une quantité est strictement positive, avec au plus trois décimales significatives et un maximum de 999 999 999,999. L'unité de mesure est libre et obligatoire. Aucune conversion automatique n'est prévue. |
| RG-V2-MON-02 | Les prix unitaires estimés et réels sont TTC, en MAD, strictement positifs et limités à deux décimales significatives. Les zéros décimaux non significatifs ne changent pas la valeur. Les prix trop précis sont refusés sans arrondi de la saisie. |
| RG-V2-MON-03 | Le système utilise le calcul décimal exact avec `BigDecimal`, sans `float` ni `double`. Chaque total de ligne est le produit de la quantité et du prix unitaire, arrondi une seule fois à deux décimales avec `RoundingMode.HALF_UP`. Un total de ligne arrondi à zéro est refusé. |
| RG-V2-MON-04 | Le total d'un document est la somme des totaux de ligne déjà arrondis. L'estimation et les commandes appliquent la même convention. Le contrôle du plafond, du disponible et de la facture compare les montants exacts selon ces règles. L'arrondi d'un pourcentage affiché n'intervient pas dans la décision. |
| RG-V2-MON-05 | Les montants sont bornés à 999 999 999 999,99 MAD. Le système contrôle les saisies, les résultats des calculs et les sommes et refuse un dépassement de borne. Les limites numériques ne définissent aucun seuil d'approbation. |

## Justificatifs et bons de commande PDF

| ID | Règle |
| --- | --- |
| RG-V2-DOC-01 | Les justificatifs acceptés sont PDF, JPG et PNG. Le contrôle du contenu est manuel, sans OCR. Le devis est obligatoire pour une demande de hausse, la facture pour la clôture. Le bon de livraison et la photo associée à un signalement sont facultatifs. |
| RG-V2-DOC-02 | Une fois la commande confirmée, le système génère un bon de commande PDF à partir des informations immuables de la confirmation. Il restitue les informations historiques de l'entreprise et du fournisseur, les références, les lignes, les unités, les quantités et les prix. |
| RG-V2-DOC-03 | La génération PDF est indépendante de la transaction financière. Un échec n'annule pas la confirmation. Le téléchargement ou la régénération peut être relancé sans modifier le dossier ni répéter un mouvement budgétaire. |

## Historisation et audit

| ID | Règle |
| --- | --- |
| RG-V2-TRC-01 | Conserver un instantané des informations utiles pour relire le besoin soumis et reproduire les documents confirmés. Les données de catégorie et de ligne à la soumission et les données du bon de commande à la confirmation restent compréhensibles après modification d'un référentiel. |
| RG-V2-TRC-02 | Une catégorie ou une fiche fournisseur utilisée historiquement ne peut pas être supprimée physiquement. Une modification ou désactivation ne change ni les pièces ni les informations historiques. |
| RG-V2-TRC-03 | L'audit d'une action sensible conserve l'action, l'identité de son auteur, la date et l'heure, les états avant et après si applicables, le motif lorsqu'il est requis et les montants avant et après pour les décisions budgétaires. |
| RG-V2-TRC-04 | L'historique couvre notamment la création et la soumission, les décisions FINANCE, les ajustements d'allocation, les hausses, les confirmations, le retrait des brouillons de commande vides, la transmission réelle au fournisseur, les demandes et décisions d'annulation avec leurs preuves, les réceptions, les incidents, leur suivi et la confirmation de leur résolution, les versions de facture et les clôtures. Les actions réussies et leurs traces métier sont conservées avec leurs effets. |
| RG-V2-TRC-05 | Les refus financiers explicites et les blocages pour budget insuffisant ou plafond dépassé sont tracés. Un blocage pour insuffisance ou dépassement ne change ni l'état ni les montants métier. |

## Concurrence et invariants

| ID | Règle |
| --- | --- |
| RG-V2-INV-01 | Une opération financière revérifie l'autorisation de la personne et l'état courant au moment de sa décision. Elle applique atomiquement les transitions et mouvements admissibles sur le dossier, les commandes et le budget concerné. |
| RG-V2-INV-02 | Les décisions et ajustements concurrents d'un même budget ne peuvent pas rendre le disponible négatif. Répéter une action déjà appliquée ou tenter une transition incompatible ne produit aucun effet supplémentaire. |
| RG-V2-INV-03 | Une modification du groupe, une hausse, une annulation du dossier et une confirmation groupée concurrentes sont appréciées sur l'état courant. Aucune confirmation partielle, hausse postérieure à la confirmation ou libération sur une base obsolète ne peut être appliquée. |
| RG-V2-INV-04 | Une annulation, une réception, une correction de facture et une clôture financière concurrentes sur une commande respectent leurs conditions à l'instant de la décision. Une part engagée ne peut pas être à la fois consommée et libérée. Une validation ne peut pas utiliser une version de facture remplacée. |
| RG-V2-INV-05 | Deux dépôts concurrents de la même clé de facture sur des commandes distinctes ne peuvent pas réserver cette clé deux fois. Deux opérations finales sur des commandes différentes du même dossier préservent leurs effets individuels et déterminent l'état global sur l'ensemble des commandes. |

## Exemples de vérification

### Projection avant approbation et hausse

Pour un budget alloué de 200 000 MAD, consommé à hauteur de 120 000 MAD et engagé à hauteur de 30 000 MAD, le disponible est de 50 000 MAD. Une demande de 23 000 MAD représente 11,5 % de l'alloué et 46 % du disponible. Après approbation, la projection donne 53 000 MAD engagés et 27 000 MAD disponibles. À partir de cette situation, une hausse du plafond de 23 000 à 30 000 MAD engage seulement 7 000 MAD, soit environ 25,93 % du disponible. Le nouvel engagé prévisionnel est de 60 000 MAD et le disponible de 20 000 MAD. Ces projections sont revérifiées lors de chaque décision.

### Confirmation groupée, clôture et annulation

Sur un budget de 100 000 MAD sans autre dépense, un dossier est approuvé pour 65 000 MAD. Ses commandes sont confirmées à 48 000, 4 500 et 9 000 MAD. La confirmation libère 3 500 MAD.

| Étape | Engagé (MAD) | Consommé (MAD) | Disponible (MAD) |
| --- | ---: | ---: | ---: |
| Approbation initiale | 65 000 | 0 | 35 000 |
| Confirmation groupée | 61 500 | 0 | 38 500 |
| Clôture de la commande à 48 000 MAD | 13 500 | 48 000 | 38 500 |
| Annulation admissible de la commande à 4 500 MAD | 9 000 | 48 000 | 43 000 |
| Clôture de la commande à 9 000 MAD | 0 | 57 000 | 43 000 |

Dans ce scénario mixte, le dossier est clôturé. Si les trois commandes sont clôturées, le consommé est de 61 500 MAD. Si les trois sont valablement annulées sans consommation, le disponible revient à 100 000 MAD et le dossier est annulé.

### Précision du total

Deux lignes de 0,500 unité à 0,01 MAD donnent chacune 0,005 MAD avant arrondi, puis 0,01 MAD par ligne et 0,02 MAD pour le document. Une ligne de 0,001 unité à 0,01 MAD aboutit à 0,00 MAD après arrondi et est refusée.
