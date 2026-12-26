# Sécurité du MVP

## Connexion et JWT

La cible utilise Spring Security et son Resource Server pour la validation JWT. Protéger la connexion par une limitation de tentatives et des réponses génériques. Hacher les mots de passe avec BCrypt et refuser les entrées hors limite sans troncature. L’API métier reçoit le JWT Bearer dans l’en-tête Authorization. Vérifier la signature, l’algorithme configuré, l’émetteur, l’audience et l’expiration. Les clés et secrets viennent de la configuration d’exploitation.

Le JWT d’accès dure 15 minutes au maximum, bornées par l’échéance de sa session. La session serveur est révocable et expire au plus tard 7 jours après sa création, sans prolongation lors du renouvellement. Pour chaque requête protégée, vérifier ensemble le compte et sa session, leur état courant et les droits applicables.

Émettre un refresh token opaque et aléatoire dans un cookie HttpOnly, Secure et SameSite=Strict pour l’origine HTTPS commune. Limiter son chemin à /api/auth/session et sa durée à celle de la session. Conserver uniquement son empreinte en base. Sérialiser les renouvellements sur la même session. Sous verrou, vérifier le compte, la session et le token courant. Consommer le token et enregistrer son successeur dans la même transaction. Émettre le nouveau JWT et le cookie après commit. Un token déjà consommé ne permet aucun renouvellement. Pour une session active, révoquer la session et confirmer le commit avant de retourner le refus.

Le logout révoque la session côté serveur et efface le cookie avec les mêmes attributs de portée. La désactivation du compte révoque toutes ses sessions dans la même transaction. La réactivation exige une nouvelle connexion. Protéger contre CSRF le login, le renouvellement et le logout, avec un jeton CSRF distinct soumis dans un en-tête. Le cookie SameSite complète cette protection. Garder CORS fermé par défaut et refuser par défaut les routes non autorisées.

## Droits et pièces

Le service applicatif contrôle le rôle et le département ou périmètre de la ressource, y compris pour les accès directs, listes et téléchargements. Les guards Angular guident la navigation. Limiter et valider les pièces à l’entrée, les servir depuis un endpoint autorisé et éviter d’exposer secrets et justificatifs dans les logs.

## Premier ADMIN

Au premier démarrage sur une base sans compte, lancer **une seule instance** avec `APP_BOOTSTRAP_ENABLED=true` et les variables externes décrites dans le [README backend](../../backend/README.md#initialiser-le-premier-compte-admin). Le bootstrap est désactivé par défaut et vérifie que la base ne contient aucun compte avant de lire les paramètres. Département et compte sont créés dans une transaction. Après succès, désactiver le bootstrap et retirer les secrets avant l’exploitation normale. Cette procédure initialise le premier compte.

La [persistance](persistence.md) distingue les migrations présentes de la cible. La connexion et les contrôles JWT restent à implémenter.
