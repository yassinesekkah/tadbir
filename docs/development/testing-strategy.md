# Stratégie de tests

Tester les invariants et transitions en Java sans Spring lorsque possible. Utiliser l’intégration PostgreSQL pour les contraintes, les rollback et la concurrence. Vérifier les effets durables après commit, notamment sur le disponible, la clé de facture et la clôture répétée. Exercer l’authentification, la révocation et les accès hors périmètre au niveau HTTP.

Pour Angular, vérifier le build et les comportements touchés. Utiliser Playwright pour le parcours principal jusqu’à la clôture et les scénarios de droits utiles. En CI, exécuter les contrôles backend et frontend pertinents. Le seuil JaCoCo configuré est de 60 % des lignes backend. Le socle utilise JUnit Jupiter 6 et Mockito. L’accord du formateur sur Jupiter 6 reste à confirmer.
