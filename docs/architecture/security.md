# Sécurité, authentification et autorisations V2

Spring Security authentifie les requêtes, les services applicatifs contrôlent rôle, périmètre et séparation des responsabilités, et le domaine protège ses invariants. Les décisions s’appliquent au [monolithe hexagonal V2](overview.md) et suivent les [règles métier V2](../business-rules.md).

## Composants et frontières

| Zone | Responsabilité |
| --- | --- |
| `infrastructure.security` | Chaînes Spring Security, authentification locale, Resource Server JWT, émission et validation RS256, principal technique et adaptation du contexte de sécurité. |
| `infrastructure.adapter.in.web` | Entrées d’authentification et métier, cookies, réponses HTTP et téléchargement des documents. |
| `application.port.in`, `application.service`, `application.port.out` | Contrats et orchestration des cas d’utilisation. Les services contrôlent l’acteur courant, les droits, le périmètre et les identités historiques. Ils délimitent les transactions de login, rotation, révocation et mutations. |
| `domain` et `infrastructure.adapter.out.persistence` | Modèle et invariants en Java pur côté domaine. Entités JPA et repositories des comptes, sessions et refresh tokens confinés à l’adaptateur de persistance. |

Le socle prévu utilise Java 17 et Spring Boot avec les dépendances Resource Server et JOSE gérées par Boot. La résolution des dépendances de sécurité et le démarrage seront vérifiés dans T02. [Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html) · [Backlog T02](../user-stories.md#tâches-techniques-distinctes)

## Login et access token

Le login est protégé par CSRF et par limitation des tentatives. `DaoAuthenticationProvider` vérifie le mot de passe via BCrypt. Le compte conserve uniquement `password_hash`. Le coût BCrypt initial est **12**, configurable et vérifié par mesure du temps de hachage et de vérification sur la cible. Refuser les mots de passe dépassant **72 octets UTF-8**, sans troncature, avant toute vérification ou création de hash, y compris en bootstrap et en récupération. Les erreurs d'identifiants inconnus, invalides, trop longs ou de compte inactif ont le même rendu. Avant de créer la session, relire sous verrou le compte, son activité et l'état du credential qui vient d'être authentifié. Créer la session et le premier refresh dans la même transaction. Émettre la réponse avec les tokens seulement après commit. [Mesure du coût BCrypt](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html) · [Limite BCrypt](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html#input-limits-of-bcrypt) · [Login Draw.io](security/login-sequence.drawio) · [DaoAuthenticationProvider](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/dao-authentication-provider.html)

Le JWT contient `iss`, `aud`, `sub` (UUID stable du compte), `sid` (UUID de session), `jti`, `iat` et `exp`. Son expiration est au plus tôt des deux instants `iat + 15 minutes` et l'échéance fixe de la session. Épingler RS256, les clés de vérification, l'émetteur et l'audience. Valider présence et format des claims, `iat ≤ now`, `iat < exp`, la durée maximale et `nbf` s'il est présent.

### Expiration stricte

Sur Spring Security 7.2.0, `JwtTimestampValidator` utilise 60 secondes de tolérance et permet `exp` absent par défaut. Même avec `Duration.ZERO`, son test `isAfter(expiry)` accepte l'égalité. Configurer explicitement le validateur temporel à zéro, `exp` obligatoire et une `Clock` UTC injectée. Le passer à `JwtValidators.createDefaultWithValidators` avec les validateurs d'émetteur, d'audience et de claims permet de conserver les contrôles standard sans ajouter le validateur temporel implicite. Ajouter le prédicat strict `now.isBefore(exp)` avec la même horloge. À `now = exp`, le token est refusé. [Validateur temporel 7.2.0](https://github.com/spring-projects/spring-security/blob/7.2.0/oauth2/oauth2-jose/src/main/java/org/springframework/security/oauth2/jwt/JwtTimestampValidator.java) · [Composition 7.2.0](https://github.com/spring-projects/spring-security/blob/7.2.0/oauth2/oauth2-jose/src/main/java/org/springframework/security/oauth2/jwt/JwtValidators.java)

À chaque requête protégée, Identity vérifie que la session `sid` appartient au compte `sub`, que le compte est actif, que la session n'est ni expirée ni révoquée et que `exp` ne dépasse pas son échéance. Les autorisations sont construites à partir des données courantes côté serveur. Une panne de lecture suit le chemin d'erreur technique et l'accès n'est pas accordé. [Authentification JWT Draw.io](security/jwt-authentication-sequence.drawio) · [Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)

## Sessions et refresh tokens

Une session PostgreSQL expire **7 jours après sa création** (168 heures). Le refresh conserve cette échéance. Un seul refresh non consommé est admis par session. Chaque refresh est opaque, issu de 32 octets aléatoires produits par `SecureRandom`. Seul son hash SHA-256 est conservé en base. Conserver les hashes consommés au moins jusqu’à l’expiration de leur session, y compris après révocation. Si un nettoyage est introduit, supprimer les tokens avant les sessions, après leur échéance seulement. Les access tokens ne sont pas persistés. [Tables T02](persistence.md#comptes-et-sessions) · [Rotation des refresh tokens](https://www.rfc-editor.org/rfc/rfc9700.html#section-4.14.2)

## Rotation, révocation et ordre transactionnel

Dans l’ordre V2 **dossier → comptes → sessions → références métier → budget**, prendre les comptes avant les sessions et suivre l’ordre UUID stable dans chaque groupe. Les mutations métier reprennent les contrôles courants après l'attente du verrou, y compris l'expiration JWT et la validité de la session. Le verrou partagé empêche une modification concurrente du compte ou une révocation de la session jusqu'à la fin de la mutation. Refresh et logout verrouillent le compte puis la session sans verrouiller un dossier. La désactivation et la réinitialisation du mot de passe mettent à jour le compte et révoquent toutes ses sessions dans la même transaction. L’ADMIN désactive et réactive un compte par des actions dédiées. Le PATCH de compte ne peut ni modifier l’activité ni agir sur les sessions. La réactivation revérifie l’unicité du MANAGER actif et ne rouvre aucune session. Les changements de rôle ou de département s'appliquent aux lectures et revalidations suivantes. [Protocole de concurrence](transactions.md#protocole-de-concurrence)

- **Refresh courant.** Chercher le hash, prendre les verrous, relire token et session et revérifier l'heure courante. Marquer l'ancien token consommé et flusher avant l'insertion du successeur, pour respecter l'index partiel. Le remplacement est dans une seule transaction et conserve l'échéance. Envoyer le JWT et le cookie uniquement après commit.
- **Réutilisation.** Pour un hash consommé appartenant à une session encore active, révoquer cette session dans la transaction. Retourner un résultat interne explicite puis envoyer le `401` **après commit de la révocation**. Deux présentations concurrentes du même token donnent au plus une rotation. La seconde révoque la session et invalide aussi tout access token précédemment émis pour son `sid`. Un hash inconnu ne permet aucune révocation. Un échec technique suit la stratégie de rollback ou de commit inconnu. [Refresh Draw.io](security/refresh-sequence.drawio)
- **Logout.** Le cookie est la preuve. `expectedSid` est obligatoire pour le logout et sert uniquement à lier l'intention de l'onglet à la session prouvée. Contrôler la concordance sous les verrous avant toute révocation ou modification de cookie. Un `expectedSid` absent, invalide ou différent entraîne un refus **sans mutation et sans Set-Cookie**, y compris sans effacement XSRF. Si un refresh concurrent a consommé le cookie présenté, un hash connu peut encore révoquer sa propre famille active lorsqu'elle correspond à `expectedSid`. Ce parcours n'émet aucun token. Effacer les cookies avec leur périmètre d'origine seulement après la révocation confirmée ou le constat d'une révocation déjà effective pour cette même session. Un hash inconnu ne prouve aucune révocation. [Logout Draw.io](security/logout-sequence.drawio)

## Chaînes de sécurité et navigateur

| Périmètre | Configuration |
|---|---|
| Authentification | `STATELESS`. Routes exactes `GET /api/auth/csrf`, `POST /api/auth/login`, `POST /api/auth/session/refresh` et `POST /api/auth/session/logout`. CSRF actif pour chaque POST. Les opérations vérifient leur preuve propre. |
| API métier | `STATELESS`, Resource Server Bearer dans `Authorization` uniquement. Aucune authentification par cookie et aucun filtre JWT maison. L'exclusion CSRF se limite à ce périmètre exclusivement Bearer. `@PreAuthorize` apporte les gardes de rôle utiles, puis le service vérifie le périmètre. |
| Autres routes | Refus par défaut. Toute exposition Actuator nécessite une règle explicite. |

Cookie refresh `__Secure-pf-refresh`, host-only, `HttpOnly`, `Secure`, `SameSite=Strict`, `Path=/api/auth/session`. Sa durée est bornée par le temps restant de la session. Cookie CSRF distinct `XSRF-TOKEN`, lisible par Angular au chemin racine. Avec `csrf.spa()`, les URL relatives Angular envoient `X-XSRF-TOKEN` sur les requêtes de mutation. Amorcer CSRF au démarrage et prévoir la réémission après login/logout personnalisés. Tester le comportement navigateur. [CSRF Spring Security](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html#csrf-integration-javascript-spa) · [XSRF Angular](https://angular.dev/best-practices/security#http-level-vulnerabilities)

Sur les seuls POST refresh et logout, une garde de présence placée avant `CsrfFilter` lit le token existant depuis le même repository CSRF, sans déclencher sa génération. Elle refuse une requête sans cookie XSRF exploitable ou sans en-tête XSRF, sans émettre de `Set-Cookie`. Cela évite que le flux SPA de Spring génère un nouveau cookie à partir d'un POST refusé. Avec les deux valeurs présentes, Spring compare le token et reste responsable de la validation CSRF. Le bootstrap GET fournit le cookie initial. Les tests vérifient l'absence de tout `Set-Cookie` sur les requêtes de session rejetées pour preuve XSRF manquante et sur un logout dont la session attendue ne correspond pas. [CsrfFilter 7.2.0](https://github.com/spring-projects/spring-security/blob/7.2.0/web/src/main/java/org/springframework/security/web/csrf/CsrfFilter.java) · [Chargement différé CSRF 7.2.0](https://github.com/spring-projects/spring-security/blob/7.2.0/web/src/main/java/org/springframework/security/web/csrf/RepositoryDeferredCsrfToken.java)

En production, Nginx sert Angular et relaie l'API sur la même origine HTTPS. En développement, réutiliser l’origine HTTPS et le proxy Angular `/api` déjà configurés pour exercer les cookies `Secure`. [Configuration locale Angular](../../frontend/README.md) CORS fermé par défaut. Une exception limite explicitement origines, méthodes et headers. Prévoir CSP restrictive adaptée au build Angular, `frame-ancestors`, `nosniff`, HSTS en production et `Cache-Control: no-store` pour les réponses d'authentification.

### Renouvellement Angular et courses navigateur

- Conserver le JWT uniquement en mémoire. L'interceptor ajoute le Bearer aux routes métier de la même origine. Au rechargement, après bootstrap XSRF, un refresh peut restaurer une session valide lorsqu'aucune opération précédente ne reste incertaine.
- Une seule opération de refresh par onglet. Un Web Lock commun sérialise login, refresh et logout entre onglets, de l'envoi au traitement de la réponse. Partager uniquement un marqueur non secret d'opération et une génération de session. Les JWT, refresh et mots de passe restent hors du stockage navigateur et des messages `BroadcastChannel`.
- Relire génération et marqueur sous le verrou. Une rotation normale conserve la génération. Un changement connu de session invalide le token mémoire et les actions en attente de la génération précédente. Un onglet qui connaît son `sid` joint cette valeur comme garde de concordance pour le refresh de cette session. Si le cookie appartient à une nouvelle session, refuser la requête obsolète avant toute rotation, révocation ou modification de cookie.
- Marquer l'opération avant l'envoi. Si la réponse du refresh est perdue ou le commit incertain, le marqueur reste partagé et survit au rechargement. Demander une reconnexion explicite sans relancer le refresh. Sans coordination fiable, le fallback est aussi une reconnexion.
- Une `401` métier peut déclencher une seule tentative de refresh admissible, suivie d'au plus une relance de lecture. Aucune relance automatique de mutation. Une `403`, une erreur technique et un échec de refresh n'ouvrent aucune boucle.
- Si logout gagne la course serveur, refresh relit la révocation. Si refresh gagne, le logout lié à cette même famille peut la révoquer avec le hash reconnu, sans affecter une famille différente. Une réponse refresh tardive ne réactive pas la session révoquée. [Web Locks](https://developer.mozilla.org/en-US/docs/Web/API/Web_Locks_API)

## Matrice des autorisations

Chaque compte a exactement un rôle et un département. Le rôle et le département courants sont établis par le serveur à chaque accès protégé.

| Rôle | Autorisations V2 |
| --- | --- |
| ADMIN | Administre les comptes, rôles, affectations, départements et catégories. Aucun droit de validation métier. |
| MANAGER | Dans son département courant, crée, modifie et soumet les brouillons à FINANCE. Annule avant approbation, confirme les réceptions conformes et la résolution des non-conformités dans la même action, signale les non-conformités, demande ou retire une annulation de commande. Le successeur reprend les brouillons et les actions admissibles. Le prédécesseur perd les droits de son ancienne affectation. |
| FINANCE | Consulte l’ensemble des demandes et des budgets, administre les allocations, décide des demandes et des hausses, annule un dossier approuvé avant confirmation, décide des annulations de commande et valide la clôture financière. |
| BUYER | Administre les fournisseurs, prépare et confirme les groupes de commandes, demande ou retire une hausse, enregistre ou corrige les factures, assure le suivi des incidents, consigne la transmission réelle au fournisseur et documente les annulations. Seul BUYER peut retirer une commande en brouillon vide avant confirmation groupée. Consulte les demandes approuvées et les dossiers avec commandes qui en découlent, historique compris. Une demande annulée sans commande sort de son périmètre. Un brouillon retiré ne compte pas comme commande pour ce contrôle et reste masqué dans les lectures opérationnelles. |

Le département d’un dossier reste celui de sa création. Vérifier le rôle, le périmètre et l’état admissible sur les accès directs et avant filtrage, pagination, compteurs et agrégats. Les historiques, les documents et les tableaux de bord héritent des droits de leur source. BUYER voit plafond, prix, totaux et blocage éventuel pour dépassement. Les projections excluent les soldes budgétaires globaux, les projections FINANCE et toute donnée d’audit ou d’erreur permettant de les déduire. [Règles V2](../business-rules.md#organisation-comptes-et-responsabilités) · [S16](../user-stories.md#s16--consulter-les-dossiers-pièces-historiques-et-tableaux-de-bord)

### Incompatibilités d’identités historiques

Comparer les UUID historiques, même après changement de rôle ou d’affectation. Une personne FINANCE ne peut pas effectuer les décisions suivantes.

| Décision | Actes antérieurs incompatibles pour la même personne |
| --- | --- |
| Approuver une demande | Avoir créé ou soumis la demande. |
| Autoriser une hausse | Avoir demandé la hausse. |
| Valider une annulation | Avoir demandé ou attesté l’annulation. |
| Clôturer une commande | Avoir confirmé ou réceptionné la commande. |
| Valider la facture examinée | Avoir déposé cette version de facture. |

Les décisions FINANCE successives sont autorisées en l’absence d’acte incompatible. La clôture revérifie sous verrou l’identifiant de la version examinée et les identités historiques applicables. [Règles V2](../business-rules.md#contrôle-financier-final-et-clôture-globale) · [Transactions V2](transactions.md#matrice-transactionnelle)

## CurrentActor et frontière ADMIN

Le contexte applicatif `CurrentActor` contient `userId`, `role` et `departmentId` établis par le serveur. `sid` reste dans le principal technique pour les contrôles de session. `GET /api/current-actor` restitue uniquement ces trois champs métier, avec `Cache-Control: no-store`. Les gardes Spring Security sont des contrôles d’entrée. La frontière applicative ADMIN revérifie le rôle et le compte actif sous verrou, puis utilise ses ports ordinaires pour modifier un compte, un département ou une catégorie. Les identités et rôles fournis dans les requêtes ne servent pas de preuve d’autorisation.

## Justificatifs et bons PDF

Le serveur vérifie le lien entre pièce et ressource parente (dossier, commande ou version) et les droits courants **avant** de lire métadonnées ou octets. Un identifiant de document ne constitue pas une autorisation. Les justificatifs originaux sont privés et stockés en `BYTEA`. Vérifier côté serveur la taille et le format réel PDF, JPG ou PNG. La limite est configurable, à **10 Mo par fichier** par défaut. Les consultations de métadonnées sélectionnent explicitement leurs colonnes sans le contenu.

Le téléchargement autorisé utilise `Content-Disposition: attachment`, un nom de fichier sûr, le type validé, `X-Content-Type-Options: nosniff` et `Cache-Control: no-store`. Le bon de commande PDF suit le même contrôle de périmètre. [Persistance V2](persistence.md#factures-justificatifs-et-audit) · [OWASP File Upload](https://cheatsheetseries.owasp.org/cheatsheets/File_Upload_Cheat_Sheet.html)

## Limitation temporaire du login

Après **5 échecs par identifiant sur 15 minutes**, différer les nouvelles tentatives pour cet identifiant jusqu’à ce que le compteur redescende sous le seuil dans la fenêtre glissante. Les demandes déjà bloquées ne prolongent pas cette fenêtre. Appliquer la règle aussi aux identifiants inconnus, sans modifier l’état du compte. Une limite complémentaire par IP est configurable. L’IP provient de la connexion ou d’un proxy de confiance qui maîtrise les en-têtes de provenance. Les compteurs locaux sont bornés en taille et expirent. Le MVP utilise la mémoire du processus et ne déploie pas Redis. [Limitation du login OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html#login-throttling)

## Premier ADMIN et récupération

- **Initialisation.** L’opérateur autorisé lance le bootstrap hors HTTP après les migrations et avant l’ouverture du service. Une transaction prend un verrou consultatif PostgreSQL transactionnel réservé au bootstrap, libéré à la fin de cette transaction. Sous ce verrou, vérifier que la table des comptes est vide, créer ou réutiliser le département requis et enregistrer le premier ADMIN avec le hash BCrypt. Tout compte existant, même inactif, fait refuser l’initialisation. Le secret initial vient d’une saisie protégée ou d’un fichier secret monté. Il reste hors Git, des arguments CLI et des logs. Aucun lancement automatique ni compte prédéfini. [Verrous PostgreSQL](https://www.postgresql.org/docs/18/explicit-locking.html#ADVISORY-LOCKS)
- **Récupération.** Un opérateur identifié et habilité intervient manuellement hors HTTP après contrôle de l’identité du titulaire et de l’autorisation de récupération. Réinitialiser le mot de passe de l’ADMIN existant avec un canal de secret protégé, puis révoquer ses sessions dans la même transaction que le changement de hash. Conserver l’UUID historique et le rôle. Si le compte est inactif, sa réactivation exige une autorisation explicite dans la procédure de récupération et n’ouvre aucune ancienne session. Consigner l’ouverture de l’intervention, l’opérateur, le compte cible, le motif, l’horodatage et le résultat dans un journal de sécurité protégé. Si le commit est incertain, relire l’état durable avant de clore l’intervention. Le bootstrap ne sert pas à la récupération.

## Clés RSA et révocation d’urgence

La clé privée et les clés publiques de confiance sont configurées côté serveur. En rotation ordinaire, `kid` désigne une clé connue et l’ancienne clé publique reste acceptée jusqu’à expiration des JWT déjà émis.

En cas de compromission, passer en maintenance, bloquer les nouvelles requêtes et attendre la fin des opérations en cours, notamment les logins et rotations de refresh. Retirer sans période de recouvrement la clé compromise de la vérification, mettre en service une nouvelle paire et révoquer **toutes les sessions existantes**, de sorte que leurs refresh tokens deviennent inutilisables. Rouvrir après vérification du retrait de l’ancienne clé et du commit des révocations. Les utilisateurs se reconnectent. Journaliser l’intervention et son résultat. Les logs et traces excluent mots de passe, clés privées, JWT, cookies, refresh tokens et leurs hashes. [Bonnes pratiques JWT](https://www.rfc-editor.org/rfc/rfc8725.html)

## Limites du MVP

- La limitation locale se réinitialise au redémarrage et ne partage pas les compteurs entre instances. Une IP mutualisée peut limiter des utilisateurs légitimes. Le coût BCrypt 12 consomme du CPU et doit être mesuré sur la cible. La taille maximale des mots de passe se mesure en octets et peut correspondre à moins de 72 caractères.
- La vérification du compte et de la session ajoute une lecture PostgreSQL à chaque requête protégée. En cas d’indisponibilité de cette vérification, l’accès est refusé. Les hashes consommés occupent de l’espace jusqu’à expiration, et la rétention au-delà reste à définir.
- Un navigateur qui ne permet pas la coordination fiable entre onglets, une réponse de refresh perdue ou un commit de rotation incertain peuvent imposer une reconnexion. Une rotation d’urgence impose aussi une reconnexion générale. La récupération ADMIN dépend de la disponibilité d’un opérateur habilité.
- La validation de format et de taille des justificatifs et le téléchargement en pièce jointe limitent l’exposition. Le contrôle métier du contenu reste manuel.

## Vérifications et décisions ouvertes

| Niveau | Scénarios à vérifier lors de l’implémentation |
| --- | --- |
| Authentification | Mesurer BCrypt sur la cible. Tester les 72 octets UTF-8, seuil de 5 échecs, expiration du blocage, identifiants inconnus et limite par IP. Vérifier JWT signés, mauvais émetteur ou audience, expiration stricte et session appartenant à un autre compte. |
| PostgreSQL et opérations | Vérifier la rotation concurrente, la conservation du hash consommé, le `401` après commit de la révocation, la désactivation face à une mutation, le bootstrap concurrent, la récupération auditée et la rotation d’urgence avec invalidation des anciennes sessions. |
| Autorisations et pièces | Tester les quatre rôles, la succession MANAGER, les cinq incompatibilités historiques, les accès directs hors dossier, les projections BUYER et le téléchargement d’une pièce d’une version historique autorisée. Vérifier la lecture des métadonnées sans accès au contenu. |
| Navigateur | Exercer le HTTPS local et le proxy déjà configurés, le CSRF et les cookies. Couvrir deux onglets, session remplacée, réponse perdue, logout contre refresh et absence de mutation rejouée. |

Le seuil précis par IP, la rétention au-delà de l’échéance, les navigateurs cibles et le contrat HTTP détaillé restent à fixer dans les slices concernées.
