# ProcureFlow frontend

Utiliser Node.js 24 LTS et npm. Exécuter les commandes PowerShell depuis `frontend/`. Les scripts npm utilisent la CLI Angular du projet.

## Installer les dépendances

```powershell
npm.cmd ci
```

Si le premier accès au registre npm a été bloqué et que `package-lock.json` est absent, exécuter `npm.cmd install` sur une machine autorisée à accéder au registre. Cette installation génère le lockfile à conserver dans Git. Utiliser ensuite `npm.cmd ci`.

## Démarrer en HTTPS

Avec [mkcert](https://github.com/FiloSottile/mkcert), installer une fois l’autorité de développement locale, puis générer le certificat de `localhost`.

```powershell
mkcert -install
New-Item -ItemType Directory -Force .certs | Out-Null
mkcert -cert-file .certs/localhost.pem -key-file .certs/localhost-key.pem localhost
npm.cmd start
```

Si `mkcert` est installé dans `C:\tools\mkcert` et absent du `PATH`, remplacer `mkcert` par `& "C:\tools\mkcert\mkcert.exe"` dans les commandes PowerShell.

Ouvrir **https://localhost:4200**. Garder la clé et le certificat de développement dans `.certs/`, qui est ignoré par Git. Le proxy transmet les chemins relatifs `/api` et `/api/…` à Spring Boot sur `http://127.0.0.1:8080`, en conservant le chemin. La page technique et son test peuvent fonctionner sans backend. La validation du proxy avec une réponse API du projet attend le premier endpoint métier. [Proxy Angular](https://angular.dev/tools/cli/serve)

## Compiler et tester

```powershell
npm.cmd run typecheck
npm.cmd run build
npm.cmd exec -- playwright install chromium
$caRoot = & "C:\tools\mkcert\mkcert.exe" -CAROOT
$env:NODE_EXTRA_CA_CERTS = Join-Path $caRoot "rootCA.pem"
npm.cmd run test:e2e
```

L’installation de Chromium est à faire une fois par version de Playwright. Adapter le chemin de `mkcert.exe` à l’installation locale ou utiliser `$caRoot = mkcert -CAROOT` si `mkcert` est dans le `PATH`. Définir `NODE_EXTRA_CA_CERTS` dans le même terminal avant de lancer Playwright. Node charge ainsi l’autorité mkcert au démarrage et peut vérifier le certificat HTTPS du serveur Angular. Cette configuration a résolu le timeout initial sur le PC du propriétaire. [Serveur de test Playwright](https://playwright.dev/docs/test-webserver) · [Confiance Node avec mkcert](https://github.com/FiloSottile/mkcert#using-the-root-with-nodejs)

`npm run build` produit une SPA statique dans `dist/`. En production, le reverse proxy HTTPS sert la SPA et relaie `/api` sur la même origine. L’URL locale de Spring Boot appartient au proxy de développement.

## Validation locale

Résultats confirmés par le propriétaire du projet sur son PC Windows.

- `npm install` a réussi et généré `package-lock.json`. Les corrections compatibles proposées par npm audit ont été appliquées sans `--force`.
- `npm audit --omit=dev` a signalé **0 vulnérabilité** sur les dépendances de production. L’état des vulnérabilités résiduelles des dépendances de développement reste à confirmer par un nouvel audit complet.
- Le contrôle TypeScript et le build Angular ont réussi. Angular et le thème PrimeNG Aura fonctionnent sur `https://localhost:4200` avec l’autorité locale et le certificat mkcert installés.
- Playwright avec Chromium a réussi les deux tests **desktop et mobile** en **9,4 s**, après configuration de la confiance Node.js décrite ci-dessus.

L’initialisation technique du backend et du frontend est validée localement par le propriétaire. La validation du proxy `/api` avec une réponse réelle du backend reste prévue au premier endpoint métier.
