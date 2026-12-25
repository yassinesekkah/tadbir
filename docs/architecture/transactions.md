# Transactions, concurrence et audit V2

Chaque mutation métier utilise une transaction PostgreSQL locale en **READ COMMITTED**, ouverte par `@Transactional` sur la méthode publique du service applicatif appelée via le proxy Spring. Les adaptateurs Spring Data JPA et l’audit utilisent cette transaction. Le contrôleur traite le résultat après le commit. Les lectures de consultation utilisent des projections autorisées. La génération des bons PDF intervient après confirmation, en dehors de la transaction financière, à partir des données figées.

Le **verrouillage pessimiste ciblé** sérialise les décisions qui partagent un dossier ou un budget. Un contrôle optimiste détecterait certaines collisions à l’écriture et obligerait à coordonner les versions de plusieurs ressources. Le protocole V2 acquiert les verrous avant la validation des données qui déterminent la décision. Spring et PostgreSQL assurent la gestion transactionnelle. [Architecture V2](overview.md) · [Persistance V2](persistence.md) · [Transactions Spring](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)

## Protocole de concurrence

Acquérir uniquement les ressources nécessaires, dans l’ordre suivant. Pour plusieurs lignes d’un même type, utiliser l’ordre croissant des UUID et prendre dès le départ le mode de verrou requis.

| Ordre | Ressource | Mode et rôle |
| --- | --- | --- |
| 1 | Dossier | `FOR UPDATE` sur la demande. Toute mutation d’un enfant, y compris réception, preuve, note d’incident et correction, prend d’abord ce verrou. |
| 2 | Comptes, puis sessions si le contrat T02 l’exige | Lecture protégée de l’acteur et des comptes concernés. Verrou d’écriture pour les comptes modifiés. Revérifier rôle actif, périmètre courant et incompatibilités d’identité historique. |
| 3 | Département, puis catégories, puis fournisseurs | Lecture protégée des références validées. Verrou d’écriture pour les références modifiées, notamment le gel de l’identité fournisseur à son premier usage dans une commande ou une facture enregistrée. |
| 4 | Budget | `FOR UPDATE` pour vérifier les soldes qui gouvernent un mouvement et mettre à jour les compteurs. Un ajustement d’allocation prend le compte puis le budget, sans verrou dossier. |
| 5 | Clé de facture | L’insertion sous contrainte unique arbitre la réservation. Une facture ne verrouille pas le budget. |

Une lecture protégée utilise `FOR SHARE` ou un verrou qui empêche aussi les modifications de colonnes non-clés, comme l’activité, le rôle ou l’affectation. Une opération limitée aux comptes, aux références ou au budget suit le même ordre relatif et ne retourne pas verrouiller un dossier. Les verrous explicites sont conservés jusqu’à la fin de la transaction.

Pour une action par ID de commande, une première lecture identifie le dossier parent. Après acquisition du verrou du dossier, revérifier le rattachement, les droits, les états et les enfants. Relire les valeurs qui font foi après toute attente. Un objet déjà chargé dans le contexte JPA doit être rechargé ou rafraîchi si ses valeurs déterminent la décision. Acquérir les verrous nécessaires avant les mutations ou un flush qui écrit en base. Le verrou commun du dossier couvre ses mutations d’enfants.

Limiter l’attente avec `lock_timeout` au niveau de la transaction, à **5 secondes par acquisition de verrou** par défaut, valeur configurable. Un dépassement de délai ou un deadlock termine la transaction en erreur et déclenche le rollback. **Aucun retry automatique.** [Isolation PostgreSQL](https://www.postgresql.org/docs/18/transaction-iso.html) · [Verrous PostgreSQL](https://www.postgresql.org/docs/18/explicit-locking.html) · [Délai PostgreSQL](https://www.postgresql.org/docs/18/runtime-config-client.html#GUC-LOCK-TIMEOUT)

Les actions ADMIN de désactivation et de réactivation verrouillent le compte cible. La désactivation verrouille aussi ses sessions et révoque l’ensemble dans la même transaction. La réactivation conserve les révocations et revérifie l’unicité du MANAGER actif.

## Matrice transactionnelle

Chaque ligne décrit une frontière de cas d’utilisation. Les ressources apparaissent dans leur ordre d’acquisition. Ajouter les références nécessaires selon le protocole commun.

| Opération V2 | Ressources | Décision et effets atomiques |
| --- | --- | --- |
| S05 · Ajuster l’allocation | Compte → budget | FINANCE valide le motif et relit engagé et consommé. La nouvelle allocation couvre leur somme. Enregistrer allocation et audit avant/après. |
| S06 · Soumettre ou annuler avant approbation | Dossier → compte → catégories pour la soumission | Le MANAGER actif agit dans son département. Soumettre directement à FINANCE après validation des catégories et du budget éligible, courant ou futur selon `Africa/Casablanca`. Figer le budget et les données soumises. Enregistrer la transition et sa trace. Aucun fonds réservé. |
| S07 · Approbation ou refus FINANCE | Dossier → compte → budget pour l’approbation | Revérifier la demande soumise, le contenu examiné et l’identité de l’auteur et du soumetteur. Si le contenu métier a changé, exiger une nouvelle décision. Si seuls les soldes ont changé, recalculer sous verrou et autoriser si le disponible couvre l’estimation. Réserver l’estimation, fixer le plafond et tracer. Un refus explicite motive et clôt la décision sans réservation. |
| S08 · Préparer les commandes | Dossier → compte → fournisseurs concernés | Créer ou modifier les brouillons, avec gel de l’identité professionnelle du fournisseur dès son premier usage. Sous le verrou du dossier, BUYER peut retirer uniquement un brouillon vide avant confirmation groupée. Conserver le brouillon retiré pour l’audit et l’exclure du groupe opérationnel. L’engagement reste inchangé. |
| S09 · Demander, retirer, refuser ou accepter une hausse | Dossier → compte → budget pour l’acceptation | Conserver une seule hausse en attente avec son devis. À l’acceptation, revérifier dossier admissible, demande en attente, plafond de référence courant et engagement cohérent. Réserver seulement l’écart si le budget le permet. Un refus motivé ou un retrait conserve l’historique sans mouvement. |
| S10 · Confirmer le groupe | Dossier → compte → fournisseurs → budget | Revérifier que le dossier est approuvé, que le groupe est non vide et que chaque commande est en brouillon avec au moins une ligne. Contrôler la couverture exacte des lignes, les prix, les fournisseurs actifs, l’absence de hausse en attente, le plafond et l’engagement courant. Confirmer toutes les commandes, figer les instantanés et le total confirmé, libérer uniquement l’excédent et tracer. À égalité, aucun mouvement de budget. |
| S11 · Annuler avant confirmation groupée | Dossier → compte → budget si engagement actif | Annuler le dossier, ses brouillons et la hausse en attente. Libérer l’engagement actif en entier, une seule fois, avec les traces correspondantes. |
| S12 · Réception et non-conformité | Dossier → compte | Enregistrer les faits, justificatifs, affectations de suivi et notes attribuées. La réception conforme est unique par commande. MANAGER confirme les résolutions lors de la réception complète et conforme. Réception, résolutions et traces par incident committent ensemble, sans mouvement budgétaire. |
| S13 · Enregistrer ou corriger une facture | Dossier → compte → fournisseur facturant → clé de facture | Vérifier l’état de la commande et la version attendue. Enregistrer preuve, réservation, version, pointeur courant, gel fournisseur nécessaire et audit ensemble. Le dépôt reste possible pendant une annulation en attente et ne modifie pas le budget. |
| S14 · Consigner la transmission réelle | Dossier → compte | BUYER consigne la date réelle et son identité est enregistrée par le serveur. Enregistrer le fait et sa trace dans la même transaction, sans envoi ni effet sur le budget. Un rejeu conserve les date et acteur d’origine et n’ajoute pas de trace. |
| S14 · Annuler après confirmation | Dossier → compte → budget pour l’acceptation | Une demande d’annulation en attente au plus, historique conservé. Revérifier que la commande est confirmée et non terminale, que la demande est toujours en attente et que le décideur FINANCE est distinct du demandeur et de la personne qui a attesté. Contrôler les preuves adaptées à la transmission, l’absence de réception conforme et d’obligations non résolues. Une acceptation annule la commande et libère uniquement sa part active. Un refus motivé ou un retrait laisse la part inchangée. |
| S15 · Clôturer financièrement | Dossier → compte → budget pour la clôture | Revérifier la version exacte examinée, la réception conforme, l’absence de non-conformité ouverte et d’annulation en attente, le fournisseur, le TTC et la part active. Vérifier les incompatibilités d’identité. Clôturer, transférer la part vers le consommé à disponible inchangé et tracer la version validée. Un refus motivé trace la version examinée et conserve l’engagement. |

Après une clôture ou une annulation de commande, recalculer l’état du dossier avec tous ses états de commande à jour, hors brouillons retirés et en incluant la transition courante. Sous le verrou commun du dossier, il reste ouvert tant qu’une commande est active, devient annulé si toutes sont annulées, et clôturé si toutes sont terminales et au moins une est clôturée. Un rejeu ne produit aucun mouvement supplémentaire. [Règles métier V2](../business-rules.md) · [User Stories V2](../user-stories.md)

## Réservation des numéros de facture

1. Le dépôt initial exige un pointeur courant vide. La correction fournit l’identifiant de la version courante attendue. Sous le verrou du dossier, comparer cet identifiant au pointeur relu avant toute écriture. Une version attendue obsolète laisse preuve, réservation, versions et pointeur inchangés. La clôture FINANCE vérifie séparément l’identifiant de la version effectivement examinée.
2. Valider les champs et la pièce. Dans l’adaptateur de persistance, réserver la clé de l’établissement facturant et du numéro normalisé avec `INSERT ON CONFLICT DO NOTHING` ciblé sur la clé unique de `invoice_number_claims`. Si l’insertion a été ignorée, relire son propriétaire dans une **instruction séparée** en `READ COMMITTED`. Une commande peut réutiliser sa propre clé. Si la clé appartient à une autre commande, arrêter le dépôt avant toute écriture de preuve, version, pointeur, gel fournisseur ou audit de succès.
3. Enregistrer ensemble la réservation, la preuve, la nouvelle version immuable, le pointeur courant, le gel fournisseur nécessaire et l’audit. Après correction, refus ou annulation, la clé enregistrée reste liée à sa commande. Une autre erreur SQL fait échouer l’opération. Laisser Spring terminer le rollback avant toute traduction de l’échec. Une transaction en échec n’est jamais réutilisée. [Insertion PostgreSQL](https://www.postgresql.org/docs/18/sql-insert.html) · [Visibilité READ COMMITTED](https://www.postgresql.org/docs/18/transaction-iso.html#XACT-READ-COMMITTED)

## Résultats, commit et vérifications

- **Succès et refus explicites.** Écrire les effets métier applicables et leurs entrées `audit_entries` dans la même transaction. Conserver l’acteur, l’instant, le sujet, le motif, les états et les montants avant/après selon l’action. En consultation, appliquer le périmètre avant d’exposer les traces. Les projections BUYER excluent les soldes globaux réservés à FINANCE.
- **Blocages audités.** Pour fonds insuffisants à l’approbation ou à la hausse, ou dépassement du plafond à la confirmation, vérifier l’admissibilité sous verrou puis écrire uniquement la trace de blocage. Retourner un résultat métier normal au service appelant via le proxy. Le contrôleur traduit ce résultat après le commit de la trace. Les états, montants et engagements restent inchangés. Un flush ne prouve pas le commit.
- **Échecs techniques.** Laisser l’erreur remonter à la frontière transactionnelle avec les règles Spring nécessaires au rollback des erreurs techniques. Une panne d’écriture de l’audit annule les mutations et entraîne une erreur technique. Si l’issue du commit est inconnue, contrôler l’état durable et l’historique dans une nouvelle transaction autorisée avant toute nouvelle décision. Éviter d’annoncer un succès ou un rollback non établi. [Audit métier V2](../business-rules.md#historisation-et-audit)

### Scénarios de concurrence à vérifier

Les tests PostgreSQL utiliseront des connexions et transactions indépendantes, avec points de synchronisation déterministes et attentes bornées. Après la fin de chaque opération, relire états, compteurs, versions et traces dans une transaction distincte. Vérifier également les modes de verrou réellement émis par le mapping JPA et l’effet du délai configuré.

| Scénario | Preuve attendue |
| --- | --- |
| Deux réservations de 20 000 MAD sur 30 000 MAD disponibles, puis variante avec hausse ou ajustement | Une seule réservation de 20 000 MAD dans le premier cas, avec 10 000 MAD restants. Dans les variantes, relecture réelle des soldes et conservation de l’invariant d’allocation. |
| Retrait d’un brouillon vide face à une modification ou une confirmation de groupe | Relecture sous verrou du dossier. Le retrait ne passe que si le brouillon est encore vide et le groupe non confirmé, sans effet budgétaire. |
| Confirmation face à une modification du groupe, une hausse ou une annulation | Aucune confirmation partielle ou décision fondée sur des données périmées. |
| Désactivation ou transfert de l’acteur, désactivation du fournisseur, modification de son identité face à un premier usage | L’écriture et la décision sérialisées utilisent l’état relu. Le premier usage enregistré fige l’identité. |
| Réception avec résolution face à un incident concurrent ou à une clôture | Réception et résolutions tracées ensemble. Aucun incident ouvert ignoré et aucune clôture sur une réception périmée. |
| Deux demandes d’annulation, ou annulation face à réception conforme, facture ou clôture | Une seule demande en attente, historique conservé, aucune part consommée et libérée à la fois. |
| Deux dépôts de même clé sur des commandes distinctes, et réutilisation par la même commande | Un propriétaire durable, aucun effet du dépôt perdant et clé réutilisable seulement par le propriétaire, y compris après correction, refus ou annulation. |
| Rejeu de correction ou remplacement de facture face à la validation FINANCE | Aucune version supplémentaire au rejeu. Une version remplacée avant la décision ne peut pas être validée. |
| Clôture et annulation concurrentes des deux dernières commandes | Effets admissibles comptés une fois. État global recalculé sur les deux issues. |
| Blocage budgétaire ou dépassement, échec d’audit, attente expirée et commit incertain | Seule la trace du blocage métier est durable. Un rollback établi ne laisse ni trace ni effet partiel. Aucune réponse de succès ni rejeu automatique sur issue incertaine. |

[Scénarios V2](../user-stories.md#scénarios-de-concurrence) · [Stratégie de tests](../development/testing-strategy.md)
