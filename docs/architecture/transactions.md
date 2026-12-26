# Transactions du MVP

Délimiter une transaction par décision métier. Relire sous verrou ciblé les lignes qui gouvernent une décision concurrente, dans un ordre constant. Pour une décision sur dossier et budget, verrouiller d’abord le dossier, puis le budget. Revérifier les droits et l’état après l’attente du verrou. Les garanties d’unicité reposent aussi sur PostgreSQL.

| Action | Effets atomiques |
| --- | --- |
| Approbation | Vérifier le disponible, fixer le plafond, engager le montant estimé et tracer la décision. |
| Confirmation | Vérifier la commande et le plafond, figer les données et libérer l’excédent. |
| Annulation | Vérifier l’état, le motif et la preuve requise, fermer le dossier et libérer l’engagement une fois. |
| Clôture | Vérifier la réception, la facture courante et l’engagement, puis consommer et clôturer. |

Les dépôts concurrents d’une même clé de facture sont arbitrés par une contrainte unique. Une facture remplacée depuis l’examen ne peut pas être validée. Tester les états durables après commit, les rollback et les effets des répétitions. La génération du bon exploite les données confirmées. Un échec d’affichage ou de génération ne répète aucun mouvement.
