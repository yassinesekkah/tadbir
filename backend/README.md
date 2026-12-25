# Démarrer le backend localement

Utiliser un JDK 17, le Maven Wrapper du projet et Docker Desktop avec le moteur démarré. PostgreSQL est exécuté dans Docker Compose sur le poste de développement. Lancer Spring Boot directement depuis IntelliJ. [Stratégie de conteneurisation](../docs/architecture/persistence.md#environnements-conteneurisation-et-migrations)

## PostgreSQL

Depuis le dossier `backend/`, copier `.env.example` vers `.env` et renseigner `POSTGRES_PASSWORD` avec un mot de passe local. `POSTGRES_PORT` vaut `5432` par défaut. Si ce port est occupé, en choisir un autre et utiliser le même port dans l’URL JDBC.

```powershell
docker compose config --quiet
docker compose up -d --wait
docker compose ps
```

Le service doit apparaître en état `healthy`. `docker compose down` arrête PostgreSQL en conservant les données dans le volume nommé.

## Spring Boot dans IntelliJ

1. Importer `backend/pom.xml` comme projet Maven, sélectionner un JDK 17 et créer une configuration d’exécution pour `com.procureflow.backend.BackendApplication`.
2. Ouvrir **Run → Edit Configurations**. Ajouter les variables dans **Environment variables**. Laisser **Store as project file** désactivé pour conserver la configuration et les identifiants en local. [Configuration IntelliJ](https://www.jetbrains.com/help/idea/program-arguments-and-environment-variables.html)

   | Variable | Valeur locale |
   | --- | --- |
   | `SPRING_PROFILES_ACTIVE` | `dev` |
   | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://127.0.0.1:5432/procureflow`, en adaptant le port et le nom de base à `.env` |
   | `SPRING_DATASOURCE_USERNAME` | La valeur de `POSTGRES_USER` |
   | `SPRING_DATASOURCE_PASSWORD` | La valeur de `POSTGRES_PASSWORD` |

3. Lancer l’application. Sur une base vierge, les logs Flyway doivent confirmer l’application des migrations S01 pour les départements, comptes, sessions et refresh tokens. Vérifier ensuite la réponse de santé.

```powershell
Invoke-RestMethod http://127.0.0.1:8080/actuator/health
```

Le statut attendu est `UP`. Compose utilise `.env` pour configurer son service PostgreSQL. Spring Boot reçoit les variables de son propre processus et ne charge pas automatiquement ce fichier. [Variables Docker Compose](https://docs.docker.com/compose/how-tos/environment-variables/variable-interpolation/) · [Configuration Spring Boot](https://docs.spring.io/spring-boot/reference/features/external-config.html)

Le profil `prod` reçoit les mêmes noms de variables de datasource, `SPRING_PROFILES_ACTIVE=prod`, ainsi que `SPRING_FLYWAY_USER` et `SPRING_FLYWAY_PASSWORD` pour un rôle de migration distinct. Dans le futur Compose de production, l’URL JDBC désignera le service PostgreSQL sur le réseau interne. L’exposition HTTP d’Actuator est désactivée dans ce profil en attendant une règle d’accès pour le déploiement. Les secrets sont injectés par l’environnement de déploiement. En local, conserver les fichiers sensibles éventuels sous `backend/secrets/` et les valeurs d’environnement dans les fichiers `.env` ignorés par Git.

## Initialiser le premier compte ADMIN

Un opérateur autorisé lance `bootstrap-admin` avec le JAR du backend avant d’ouvrir le service. Utiliser le profil et la configuration de datasource et de Flyway de l’installation cible. La commande attend les migrations Flyway, effectue l’initialisation et termine le processus sans démarrer de serveur HTTP. Le lancement normal du JAR ne déclenche pas cette commande et ne lit pas son fichier de mot de passe. [Sécurité V2](../docs/architecture/security.md#premier-admin-et-récupération)

1. Monter hors du dépôt un fichier secret en lecture seule dont la lecture est réservée au compte d’exécution autorisé. Son contenu exact est le mot de passe, encodé en UTF-8, non blanc et limité à 72 octets. Éviter le saut de ligne final si celui-ci ne fait pas partie du mot de passe. Fournir uniquement le chemin du fichier dans la commande.
2. Demander à l’administrateur PostgreSQL d’appliquer `log_error_verbosity=TERSE`, `log_parameter_max_length=0` et `log_parameter_max_length_on_error=0` aux nouvelles connexions du rôle utilisé pour le bootstrap. Il peut limiter ces réglages au rôle et à la base cible avec `ALTER ROLE … IN DATABASE … SET …`. La commande refuse de poursuivre si les réglages effectifs ne protègent pas les valeurs. Garder le protocole étendu de pgJDBC et désactiver toute trace des paramètres SQL dans les outils de diagnostic externes. [Réglages par rôle PostgreSQL](https://www.postgresql.org/docs/18/sql-alterrole.html) · [Journalisation PostgreSQL](https://www.postgresql.org/docs/18/runtime-config-logging.html) · [Paramètres pgJDBC](https://jdbc.postgresql.org/documentation/use/)
3. Depuis `backend/`, exécuter la commande avec un seul choix de département. Pour réutiliser un département, remplacer `--new-department-name=…` par `--department-id=<UUID existant>`. Le nom fourni pour une création ne sert pas à rechercher un département existant.

```powershell
java -jar target/backend-0.0.1-SNAPSHOT.jar bootstrap-admin `
  '--username=identifiant-operateur' '--full-name=Nom complet' `
  '--password-file=C:/chemin/prive/mot-de-passe' '--new-department-name=Administration'
$LASTEXITCODE
```

Les options prennent la forme `--nom=valeur` et ne se répètent pas. L’option `--lock-timeout-ms` accepte un entier strictement positif et vaut `5000` par défaut. La commande annonce la création uniquement après le commit.

| Code | Résultat |
| --- | --- |
| `0` | Création de l’ADMIN confirmée. |
| `1` | Échec technique ou réglages de journalisation incompatibles. Si le résultat du commit est incertain, vérifier l’état durable en base avant une nouvelle tentative. |
| `2` | Arguments ou configuration invalides, fichier secret inutilisable ou département référencé introuvable. |
| `3` | Refus car au moins un compte existe, même inactif. |
| `4` | Délai d’attente du verrou dépassé. |

Après la sortie `0`, retirer le montage du secret avant d’ouvrir le service. En cas de refus ou d’échec, traiter le résultat indiqué avant de relancer manuellement la commande.

Le verrou consultatif transactionnel sérialise les commandes qui prennent la même clé sur cette base. Il ne coordonne pas les écritures SQL directes ni tout autre chemin d’écriture qui ignore ce protocole. Garder le service fermé et éviter les écritures sur les comptes et les départements pendant l’opération. Aucun retry automatique. [Transactions V2](../docs/architecture/transactions.md#protocole-de-concurrence)

## Vérifications Maven

```powershell
.\mvnw.cmd -v
.\mvnw.cmd dependency:tree
.\mvnw.cmd compile
.\mvnw.cmd test
```

Les tests d’intégration lancent leur propre PostgreSQL temporaire avec Testcontainers, sur la même image que Compose. Flyway applique les migrations S01 au démarrage du contexte de test. Les tests vérifient la connexion et les contraintes du schéma. Docker doit être disponible. `.\mvnw.cmd verify` applique en plus le seuil JaCoCo global de 60 % de couverture des lignes.
