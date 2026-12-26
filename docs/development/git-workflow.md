# Workflow Git

Le responsable de l’intégration synchronise develop avec son remote, puis crée une branche dédiée à la tâche. La tranche implémente le comportement validé avec ses vérifications. QA relit le diff et les preuves. Après QA PASS et validation humaine finale, le responsable de l’intégration effectue le commit conventionnel, pousse la branche puis l’intègre à develop. Suivre la protection du dépôt et passer par une PR si elle l’exige. Vérifier develop avant de le pousser. La tâche suivante démarre depuis develop synchronisé.

Sans remote, signaler le blocage de synchronisation et de push. Préserver les travaux locaux. En cas de conflit ou de divergence inattendue, demander l’arbitrage. Les force push, écrasements, opérations destructives et modifications directes sur main sont exclus.
