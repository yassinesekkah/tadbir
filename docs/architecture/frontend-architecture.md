# Architecture Angular

Angular standalone, TypeScript, PrimeNG et SCSS. Organiser les routes et composants par fonctionnalité. Utiliser les formulaires réactifs et des services simples pour accéder à l’API relative via /api.

Le JWT d’accès reste en mémoire. L’interceptor l’ajoute aux requêtes métier de même origine. Au démarrage, obtenir le jeton CSRF puis tenter un renouvellement pour restaurer une session valide après rechargement. Renouveler l’accès avant d’envoyer une action si le JWT est expiré. Regrouper les renouvellements simultanés dans le même onglet. Si la session est absente, expirée ou révoquée, proposer la connexion. Ne pas rejouer automatiquement une mutation métier déjà envoyée. Les guards et le menu reflètent les droits courants du serveur.

Livrer les listes, détails et actions de chaque rôle avec la tranche concernée. Prévoir clavier, focus, libellés et retours de chargement, erreur et succès. Reprendre les compositions approuvées dans [DESIGN.md](../design/DESIGN.md) en suivant les [règles métier](../product/business-rules.md) et le [contrat REST](api-design.md).
