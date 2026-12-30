# Démarrer le backend localement

Utiliser un JDK 17, le Maven Wrapper du projet et Docker Desktop avec le moteur démarré. PostgreSQL est exécuté dans Docker Compose sur le poste de développement. Lancer Spring Boot directement depuis IntelliJ. [Stratégie de conteneurisation](../docs/architecture/persistence.md)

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

Le premier compte `ADMIN` est créé au premier démarrage de l’application par un `ApplicationRunner` Spring Boot lorsque `APP_BOOTSTRAP_ENABLED=true` (désactivé par défaut). [Sécurité du MVP](../docs/architecture/security.md#premier-admin)

| Variable | Rôle |
| --- | --- |
| `APP_BOOTSTRAP_ENABLED` | Active l’initialisation (`true`). Désactivée par défaut (`false`). |
| `APP_BOOTSTRAP_ADMIN_USERNAME` | Identifiant du premier compte `ADMIN` (non blanc). |
| `APP_BOOTSTRAP_ADMIN_FULL_NAME` | Nom complet du premier compte `ADMIN` (non blanc). |
| `APP_BOOTSTRAP_ADMIN_PASSWORD` | Mot de passe initial (non blanc, 72 octets UTF-8 maximum, haché en BCrypt coût 12). |
| `APP_BOOTSTRAP_ADMIN_DEPARTMENT_NAME` | Nom du département initial créé avec le compte (non blanc). |

Fonctionnement :
- Si `APP_BOOTSTRAP_ENABLED` n’est pas à `true`, l’application démarre normalement sans lire les variables de bootstrap ni interroger la table des comptes.
- Avant de lire les identifiants de bootstrap, l’application vérifie s’il existe déjà un compte en base. Si au moins un compte existe (même inactif), le bootstrap est ignoré et aucun compte n’est recréé ni modifié.
- Sur une base sans compte, le département et le compte `ADMIN` actif sont créés dans une même transaction. Ni le mot de passe ni son hash BCrypt ne sont journalisés.

Procédure après le premier démarrage :
1. Vérifier dans les logs que le compte `ADMIN` initial a bien été créé.
2. Désactiver ou retirer `APP_BOOTSTRAP_ENABLED` ainsi que `APP_BOOTSTRAP_ADMIN_PASSWORD` et les autres variables de bootstrap de l’environnement (ou de la configuration IntelliJ) avant l’exploitation normale.

Limite MVP : le premier démarrage avec `APP_BOOTSTRAP_ENABLED=true` doit s’exécuter avec **une seule instance** de l’application (aucun mécanisme de verrouillage distribué ou consultatif n’est prévu dans le MVP).

## Authentification locale

Configurer `APP_JWT_SECRET` dans l’environnement du processus backend. Utiliser une clé Base64 de 32 octets aléatoires au minimum et la conserver hors du dépôt. Par exemple, pour le terminal PowerShell qui démarre Spring Boot :

```powershell
$jwtKeyBytes = New-Object byte[] 32
$jwtKeyRandom = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$jwtKeyRandom.GetBytes($jwtKeyBytes)
$jwtKeyRandom.Dispose()
$env:APP_JWT_SECRET = [Convert]::ToBase64String($jwtKeyBytes)
```

Les valeurs par défaut de `APP_JWT_ISSUER` et `APP_JWT_AUDIENCE` sont `tadbir` et `tadbir-api`. En production, la clé est obligatoire. Sans clé dans le profil local, la santé et le bootstrap restent disponibles, et l’authentification refuse les connexions. Utiliser le [frontend HTTPS](../frontend/README.md) et son proxy pour tester les cookies sécurisés.

## Vérifications Maven

```powershell
.\mvnw.cmd -v
.\mvnw.cmd dependency:tree
.\mvnw.cmd compile
.\mvnw.cmd test
```

Les tests d’intégration lancent leur propre PostgreSQL temporaire avec Testcontainers, sur la même image que Compose. Flyway applique les migrations S01 au démarrage du contexte de test. Les tests vérifient la connexion et les contraintes du schéma. Docker doit être disponible. `.\mvnw.cmd verify` applique en plus le seuil JaCoCo global de 60 % de couverture des lignes.
