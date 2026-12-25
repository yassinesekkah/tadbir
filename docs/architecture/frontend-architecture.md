# Architecture Angular

Angular est organisé par feature avec des composants standalone, du lazy loading, TypeScript strict, Reactive Forms, Signals et RxJS. PrimeNG fournit les composants d’interface, SCSS porte les styles du projet. Node.js sert au tooling. Nginx sert la SPA et relaie `/api` sur la même origine HTTPS. [Diagramme éditable](frontend-backend.drawio) · [Contrats REST](api-design.md) · [Sécurité](security.md)

## Organisation et responsabilités

```text
src/app/
├── core/
│   ├── auth/
│   └── http/
├── shared/
│   └── ui/
├── layout/
├── features/
│   ├── auth/
│   ├── administration/
│   ├── catalog/
│   ├── budgets/
│   ├── purchase-requests/
│   ├── purchase-orders/
│   └── dashboard/
├── app.config.ts
└── app.routes.ts
```

Chaque feature regroupe ses pages, composants, modèles et appels HTTP selon ses besoins. `layout` héberge le shell, la navigation et le menu mobile. `shared/ui` accueille les éléments réellement réutilisés, comme les états de listes. La configuration centrale enregistre Router, HttpClient et les interceptors fonctionnels. Les formulaires sont typés, avec `FormArray` pour les lignes. En édition de demande, une ligne existante conserve son `lineId` et une nouvelle ligne est envoyée sans ID. Signals gère l’état d’écran et la session. RxJS porte les requêtes et annule les anciennes lectures quand les filtres changent. Aucun store global n’est requis pour le MVP.

Les montants restent des chaînes décimales dans les formulaires et le JSON. Utiliser un champ texte adapté au clavier décimal pour préserver la saisie exacte. Les valeurs affichées proviennent des chaînes retournées par le serveur. Les calculs financiers et les comparaisons autoritatives appartiennent au backend. [Contrat monétaire](api-design.md#montants-et-audit)

## Session et intégration de la sécurité

Un opérateur initialise le premier ADMIN hors HTTP, après les migrations et
avant l’ouverture du service, selon la [procédure de sécurité](security.md#premier-admin-et-récupération).
Angular utilise ensuite le parcours de connexion S01 pour ce compte.

- `AuthService` coordonne bootstrap XSRF, login, refresh et logout selon les routes exactes de [security.md](security.md#chaînes-de-sécurité-et-navigateur). `AuthState` garde le JWT en mémoire et charge `GET /api/current-actor` après connexion, restauration ou changement de droits observé. Cette réponse `no-store` contient uniquement `userId`, `role` et `departmentId`. Les guards fonctionnels guident l’utilisateur. Le backend contrôle chaque requête.
- L’interceptor Bearer cible uniquement les routes métier API autorisées de la même origine, dont `/api/current-actor`. Angular utilise des URLs relatives, le cookie `XSRF-TOKEN` et l’en-tête `X-XSRF-TOKEN` pour les POST d’authentification. Le cookie de refresh reste `HttpOnly`, `Secure`, `SameSite=Strict` et limité à `/api/auth/session`. Le développement utilise une origine HTTPS compatible avec ces cookies.
- Un refresh à la fois par onglet. Un Web Lock commun sérialise login, refresh et logout de l’envoi jusqu’au traitement de la réponse. Relire la génération et le marqueur non secret sous verrou. Un changement de génération invalide le token en mémoire et les actions en attente. Si l’onglet connaît son `sid`, il fournit `expectedSid` au refresh. Le logout l’exige. Une divergence de session n’émet aucun `Set-Cookie` et ne révoque aucune session. Les marqueurs partagés et `BroadcastChannel` ne transportent ni JWT, ni refresh token, ni mot de passe.
- Une réponse de refresh perdue, un commit incertain ou une coordination non fiable conduisent à une reconnexion explicite. Garder le marqueur incertain partagé au rechargement. Une `401` métier peut déclencher une tentative admissible de refresh puis au plus une relance de lecture. Aucune mutation n’est rejouée automatiquement. Une `403`, une erreur technique ou un refresh refusé ne déclenchent pas de boucle. [Courses navigateur](security.md#renouvellement-angular-et-courses-navigateur) · [Angular XSRF](https://v21.angular.dev/best-practices/security)

## Écrans, routes et contrat de lecture

Les listes montrent un état de chargement et un état vide. Les mutations affichent une confirmation après succès et les erreurs près des champs concernés. Après une issue de commit inconnue, relire l’état sans attribuer le résultat à une opération précise. Prévoir libellés, navigation clavier, annonces d’état, focus après fermeture des dialogues et présentation responsive.

| Écrans et routes | Rôles et opérations | API et composants PrimeNG |
|---|---|---|
| Connexion `/login`, shell et logout | Tous. Saisie, retour générique, menu selon le rôle courant. | `/auth/*`, `/current-actor`. `InputText`, `Password`, `Message`, `Drawer`. |
| Comptes `/admin/accounts`, départements `/admin/departments` | ADMIN. Créer, modifier, désactiver ou réactiver un compte par les actions prévues, voir le manager courant et remplacer son affectation. | `/admin/accounts` et `/admin/departments` avec leurs filtres et projections. `Table`, `Select`, `Dialog`. |
| Catégories et fournisseurs | ADMIN gère les catégories. MANAGER utilise le sélecteur des catégories actives. BUYER gère les fournisseurs. | `/admin/purchase-categories`, `/purchase-categories`, `/suppliers`. `Table`, `Tag`, `ConfirmDialog`. |
| Budgets `/budgets`, `/budgets/:id` | FINANCE. Sélection du département, création, allocation, engagé, consommé, disponible, ajustement et historique. | `/budgets`, `/budgets/departments` et routes de détail. `Table`, `Select`, `InputText`, `Message`. |
| Demandes `/purchase-requests`, `/purchase-requests/new`, `/purchase-requests/:id/edit` | Liste selon périmètre métier. MANAGER du département pour la création, l’édition et la soumission. | `/purchase-requests`, `/purchase-categories` et le sélecteur de budgets éligibles. `Table`, `Paginator`, `Select`, `InputText`. |
| Détail `/purchase-requests/:id` | MANAGER, FINANCE et BUYER selon visibilité. Historique, lignes, commandes associées et actions autorisées selon l’état. | `/purchase-requests/{id}` et historique/actions. `Tag`, `Timeline`, `Dialog`. |
| Commandes `/purchase-orders`, `/purchase-orders/:id` | BUYER prépare et confirme le groupe, peut supprimer uniquement un brouillon vide avant confirmation et consigne la transmission réelle. BUYER suit les incidents. MANAGER confirme leur résolution pendant la réception conforme. Les actions et pièces suivent le périmètre du dossier. | `/purchase-requests/{id}/purchase-orders`, `/purchase-orders` et actions, `/suppliers`. `Table`, `Select`, `ConfirmDialog`, `Message`. |
| Dashboard `/dashboard` | MANAGER, FINANCE et BUYER. Compteurs filtrés et liens vers les listes. Données Budget supplémentaires uniquement pour FINANCE. ADMIN arrive dans son espace d’administration. | `/purchase-requests/summary`, `/budgets/summary`. `Card`, `Table`, `Skeleton`. |

## Référence visuelle et écrans

L’[export Stitch](../design/maquette/) est la référence visuelle officielle.
Les règles de [validation du design](../design/DESIGN.md) s’appliquent aux adaptations
Angular, PrimeNG et SCSS. Prévoir la couverture desktop et mobile des écrans suivants.

1. Connexion et shell de navigation.
2. Dashboard par rôle.
3. Liste des demandes et filtres.
4. Création et édition d’une demande.
5. Détail de demande, historique et actions de décision.
6. Liste et détail des commandes, avec édition du brouillon et réception.
7. Listes et formulaires des catégories et fournisseurs.
8. Liste, détail, ajustement et historique des budgets.
9. Administration des comptes, départements et remplacement du manager.

## Versions de référence et tests

Angular `21.2.27` LTS, PrimeNG `21.1.10`, Node.js `24.x` LTS, TypeScript `5.9.3` et RxJS `7.8.2`. Ajouter Playwright pour l’E2E. Ces références seront vérifiées lors de l’initialisation, avec CLI et CDK du même majeur qu’Angular, patch Node exact, résolution npm et vérification de la CSP sur les composants PrimeNG. [Angular](https://angular.dev/reference/versions) · [PrimeNG](https://raw.githubusercontent.com/primefaces/primeng/21.1.10/packages/primeng/package.json) · [Node.js](https://nodejs.org/en/about/previous-releases)

- **Workflow et finance.** Parcours complet avec des contextes Playwright distincts pour les rôles. Tester budget insuffisant, brouillon au-dessus du plafond, blocage audité, correction au plafond exact puis confirmation. Tester réception partielle refusée, complète, puis répétée. Couvrir les erreurs, la pagination, les filtres et l’affichage desktop/mobile au clavier.
- **Autorisations et session.** Vérifier ressources hors périmètre dans détail, listes, historique et compteurs. Tester en deux onglets du même contexte le refresh concurrent, la réponse perdue, le logout, l’ancienne session face à une nouvelle, la révocation et la réaffectation. Vérifier le nombre d’envois pour détecter les boucles et replays de mutation. [Isolation Playwright](https://playwright.dev/docs/browser-contexts)
- **Contrat backend.** Vérifier les erreurs `ProblemDetail`, la borne des montants saisis et calculés, les traces visibles après commit, les projections et le cas de commit ambigu. Tester ajout, modification et retrait d’une ligne de demande en `DRAFT`, ainsi que les IDs dupliqués ou étrangers. [Stratégie transactionnelle](transactions.md)

## Décisions ouvertes

- [Choix JUnit du backend](../development/testing-strategy.md#version-junit-et-vérification-du-socle), avec validation du formateur encore non confirmée.
- Navigateurs cibles, validation Web Locks et parcours de reconnexion en cas d’absence de coordination fiable.
- Compléter et faire approuver les états et écrans desktop et mobile manquants avant leur implémentation. Valider le comportement effectif des composants à l’intégration.
