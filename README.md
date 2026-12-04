# Ariadari portfolio and CMS

Java 21 / Spring Boot 4.2 API and Nuxt 4 frontend. The frontend runs on Vercel; the API runs as an isolated systemd service behind Apache. The public API exposes published pages and images. Registration is disabled; administration requires authentication, CSRF protection and private SSH proxy access at the deployment.

## Build and test

Use Java 21, Node 24 and pnpm 12.26.0.

```sh
./gradlew :webapp:test :webapp:bootJar :cli:bootJar
cd nuxtfront
pnpm install --frozen-lockfile
pnpm test:sanitizer
pnpm typecheck
pnpm build
pnpm audit
```

Gradle dependencies are locked and the wrapper distribution checksum is pinned. Update dependency locks deliberately and run tests after upgrades. Transitive pnpm security overrides include major releases; review and rebuild before changing them.

## Frontend deployment

Vercel project root: `nuxtfront`; framework: Nuxt; Node: 24; build: `pnpm build`; install: `pnpm install --frozen-lockfile`. Link the main branch for production deployment.

Set `NUXT_PUBLIC_API_BASE=https://api.ariadari.com` if overriding the default. This is public configuration, never an API secret. The old `API_URL` setting is no longer used. Configure both `ariadari.com` and `www.ariadari.com` in Vercel and confirm valid HTTPS certificates.

Unavailable or invalid API data renders a status message instead of crashing server-side rendering. Public rich text is sanitized on both server and frontend. Browser tests should cover successful, null and unavailable API responses on desktop/mobile.

## API deployment

Build artifact: `webapp/build/libs/ariadari.jar`. Run with Java 21 and a protected environment file outside the repository:

- `DB_URL`: JDBC MySQL URL
- `DB_USERNAME`, `DB_PASSWORD`: dedicated database account
- `SERVER_ADDRESS=127.0.0.1`, `SERVER_PORT=8082`
- `UPLOAD_DIR`: private writable image directory outside the artifact
- `ALLOWED_ORIGINS`: comma-separated exact frontend HTTPS origins

Use MySQL 8.4 and `ddl-auto=validate`; take a database backup and validate against a clone before deploying. The application does not create or alter production tables. Legacy `page.created` is DATETIME and role storage remains VARCHAR for compatibility.

The runtime user needs read-only access to the root-owned artifact and write access only to its private state directory. Keep credentials root-owned mode 0600 and out of Git. The systemd service should apply filesystem, capability, memory/CPU and loopback network restrictions. Apache terminates TLS, overwrites forwarding headers and permits public reads only at `/get/allpages` and `/uimages/…`. Permit private administration only through the SSH proxy; enforce Spring authentication/authorization as well.

Preserve existing uploads and database records. Do not deploy the old WAR or compiled legacy Vue directories. `vuefront` and `vueadmin` are historical source and are excluded from this deployment; their dependency trees have not been modernized.

## Local administration

The CLI artifact is `cli/build/libs/adari-cli.jar`. Supply the same protected database environment. `register --password-stdin` reads a password from stdin; otherwise registration prompts interactively. Never pass passwords in command arguments, publish them in documentation, or enable public registration to create an administrator.

Keep database dumps, uploads and deployment configuration in protected off-server backups. Roll back the application artifact/configuration independently of the database; no automatic schema migration is performed. Do not overwrite newer data with an old dump without an explicit recovery decision.

### Vercel sanitizer compatibility

`pnpm-workspace.yaml` pins jsdom 25.0.1 and its parse5 7.3.0 dependency, following the isomorphic-dompurify maintainer workaround for CommonJS/ESM loading on Vercel: https://github.com/kkomelin/isomorphic-dompurify/issues/394 . Keep this pin until the platform loader supports the newer dependency chain; removing it requires production verification. Sanitization remains enabled during SSR and in the browser. The regression test disables Node's ESM require bridge deliberately.
