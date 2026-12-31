# Instello backend

The Spring Boot backend serves the Instello admin, organization, and institution apps. It handles authentication, onboarding, institution setup, academic patterns, programs, subject catalogs and allocations, faculty, and students. PostgreSQL stores application data, Redis stores sign-in challenges and access-request rate limits, and Mailpit captures email during local development.

## Start from a fresh checkout

1. Install JDK 25 and Docker with Compose v2. Start Docker and check that `java -version`, `docker info`, and `docker compose version` succeed. The repository includes Maven wrappers, and Maven provisions Bun for the email template build.
2. From the repository root, set up the local environment and start the dependencies. Keep your existing `.env` if you already have one.

   ```bash
   cd backend
   cp -n .env.example .env
   docker compose up -d --wait
   docker compose ps
   ```

   On Windows PowerShell, use `if (!(Test-Path .env)) { Copy-Item .env.example .env }` in place of `cp -n`.
3. From `backend/`, start the API with the `dev` profile.

   ```bash
   ./mvnw -Dspring-boot.run.profiles=dev spring-boot:run
   ```

   On Windows PowerShell, use `.\mvnw.cmd "-Dspring-boot.run.profiles=dev" spring-boot:run`. In IntelliJ, run `InstelloApplication` with JDK 25, set the working directory to `backend/`, and set `SPRING_PROFILES_ACTIVE=dev` in the run configuration.
4. Open [Scalar](http://localhost:8080/scalar) or the [OpenAPI JSON](http://localhost:8080/api-docs/v1). The API uses the `/v1` prefix. Import the live OpenAPI JSON into Apidog or Postman for the current endpoint paths and request bodies.

### Local services and configuration

- API at `http://localhost:8080`.
- PostgreSQL at `localhost:5432`, database `postgres`. The example JDBC URL is `jdbc:postgresql://localhost:5432/postgres`. Use `POSTGRES_USER` and `POSTGRES_PASSWORD` from your local `.env` in your database client.
- Redis at `localhost:6379`. Configure it with `REDIS_HOST` and `REDIS_PORT`.
- Mailpit SMTP at `127.0.0.1:1025`. Open the [Mailpit inbox](http://localhost:8025) to read messages. Configure the transport and sender with the `MAIL_*` settings.
- Admin email comes from `BOOTSTRAP_ADMIN_EMAIL`. Keep `.env` local and point development runs at a local database.

[.env.example](.env.example) lists the local defaults. [compose.yml](compose.yml) defines the services and volumes. [application.yaml](src/main/resources/application.yaml) defines the Spring configuration. Hibernate currently updates the schema at startup through `ddl-auto: update`.

## What the dev profile seeds

The first successful startup with `dev` creates two verified owners and two organizations. Each organization has an engineering institution and a diploma institution.

- **Mahishmathi Samrajyam** owns `mahishmathi-institute` and `mahishmathi-polytechnic`.
- **Cook Empire Buisness** owns `cook-empire-college` and `cook-empire-polytechnic`.

Each institution gets the built-in `theory` and `practical` subject types, programs with aliases `demo-program-1` and `demo-program-2`, two catalog subjects, and example subject allocations, including an archived allocation. Setup also creates the academic patterns and stages used by those allocations. Faker supplies descriptive fields such as institution names. Use the fixed slugs and aliases in API requests. Create program classes and students through the API when exercising those workflows.

The runners execute in dependency order at startup. Foundation fixtures run at order 0, programs and subject catalog at 100, and subject allocations at 200. They reuse existing fixtures on restart. The development seeders require `dev` and are excluded when either `prod` or `production` is active.

To check the institutions in PostgreSQL with the example configuration, run this from `backend/`.

```bash
docker compose exec postgres psql -U instello -d postgres -c "SELECT slug FROM institutions ORDER BY slug;"
```

Replace `instello` with your `POSTGRES_USER` if you changed it.

## Sign in with the local accounts

### Platform admin

- **Email** — `admin@instello.in` with the example `.env`, or the value of `BOOTSTRAP_ADMIN_EMAIL`.
- **Credential** — A fresh six-digit email code. The bootstrap runner creates or grants the admin role at startup when the email is configured, independently of the `dev` profile.

1. Open the [local admin app](http://localhost:3002) if you are running the frontend. For an API client, send `POST /v1/auth/otp` with `{"email":"admin@instello.in"}`.
2. Open the [Mailpit inbox](http://localhost:8025) and copy the latest code for that email. Codes expire after 5 minutes with the default configuration.
3. Enter the code in the app, or send `POST /v1/auth/verify-otp` with `{"email":"admin@instello.in","code":"123456"}`, substituting the actual code. Use the session cookie from the successful response.

### Organization owners

- **Mahishmathi Samrajyam** — `rajamatha+test@instello.in`
- **Cook Empire Buisness** — `jesse+test@instello.in`

Use the same OTP endpoints as the admin with either verified fixture email. For example, send `POST /v1/auth/otp` with `{"email":"rajamatha+test@instello.in"}`, then submit that email and the Mailpit code to `POST /v1/auth/verify-otp`. Both endpoints return 204 on success. The authorities come from the account.

For new owners, accept the invitation with only its token. Submit the invitation code to `POST /v1/auth/email-verification/verify` to activate the membership and start a session. Login codes and invitation codes are separate.

Set `OTP_HMAC_KEY` to the same random secret (at least 32 bytes) on all replicas. Without it the process generates a temporary key, so restarting invalidates outstanding codes. Never commit the secret.

### Passkeys and application lock

These endpoints use the current session cookie (`JSESSIONID`). Send the current `X-CSRF-TOKEN` on every `POST` and `DELETE` request. The application APIs use `/v1`; Spring Security's built-in WebAuthn endpoints are unversioned. The frontend uses a shared auth app at `auth.instello.in`; configure all app subdomains to share the session cookie with `SESSION_COOKIE_DOMAIN=.instello.in` and serve it securely with `SESSION_COOKIE_SECURE=true` in production. Local development uses host-only cookies on `localhost` and sets the secure flag to false.

| Method | Endpoint | OpenAPI operationId | Purpose | Success response |
| --- | --- | --- | --- | --- |
| `POST` | `/webauthn/register/options` | — | Start passkey registration; send the response to `navigator.credentials.create`. | `200` with WebAuthn creation options |
| `POST` | `/webauthn/register` | — | Finish registration with the browser credential result and the user's passkey label. | Spring Security WebAuthn response |
| `GET` | `/v1/auth/passkeys` | `listPasskeys` | List passkeys for the signed-in account. | `200` with an array of `{ credentialId, label, created, lastUsed }` |
| `DELETE` | `/v1/auth/passkeys/{credentialId}` | `deletePasskey` | Remove one of the signed-in account's passkeys. `credentialId` is the base64url ID from the list response. | `204` |
| `GET` | `/v1/auth/lock` | `getApplicationLockStatus` | Read the current session lock state and configured timeout. | `200` with `{ locked, webAuthnConfigured, inactivityTimeoutSeconds }` |
| `POST` | `/v1/auth/lock` | `lockApplication` | Lock the current session immediately. | `204` |
| `POST` | `/v1/auth/lock/activity` | `recordApplicationActivity` | Report browser activity for the current session. | `204` |
| `POST` | `/webauthn/authenticate/options` | — | Start passkey authentication; send the response to `navigator.credentials.get`. | `200` with WebAuthn request options |
| `POST` | `/login/webauthn` | — | Submit the browser assertion to unlock the current session. | Spring Security WebAuthn response |
| `GET` | `/v1/auth/csrf-token` | `getCsrfToken` | Get a CSRF token for state-changing requests. | `200` with `{ token, headerName, parameterName }` |
| `POST` | `/v1/auth/logout` | `logout` | End the current session, including while locked. | `204` |

The `—` entries are Spring Security filter endpoints; springdoc does not include them as MVC operations, so they have no OpenAPI `operationId` in the generated specification. The application controller operations use the explicit IDs shown above.

After OTP sign-in, register a passkey by calling the registration options endpoint, passing its result to `navigator.credentials.create`, then posting the returned credential and a user-selected label to the registration endpoint. Credentials, user handles, and labels are persisted in PostgreSQL; the challenge is held in the session between ceremony requests. Passkeys can be registered more than once. A user must keep at least one passkey registered to use application locking, so register a replacement before removing an existing one. Deleting the final passkey returns `409`; deleting an unknown or another account's passkey returns `404`.

`APP_LOCK_INACTIVITY_TIMEOUT` controls the backend-wide idle interval and defaults to 10 minutes. The browser must call `/v1/auth/lock/activity` when it observes user interaction; the backend cannot see pointer or keyboard activity inside a tab. Activity reports do not unlock a locked session. Accounts without a passkey are not auto-locked, and manual lock requests for those accounts return `409`.

While locked, only lock status, CSRF token retrieval, logout, and the WebAuthn assertion flow are allowed. Other authenticated API requests return `423 APPLICATION_LOCKED`. Successful unlock must authenticate as the same account that owns the locked session. The browser ceremony requires HTTPS outside localhost. Configure `WEBAUTHN_RP_ID` as the browser hostname without a scheme or port, and `WEBAUTHN_ALLOWED_ORIGINS` as the exact browser origins, comma-separated and aligned with `instello.cors.allowed-origins`. With the shared auth app, use `auth.instello.in` as the relying party ID and `https://auth.instello.in` as its origin in production. Use `localhost` and `http://localhost:3001` locally. The RP ID and origin must match the hostname where passkey ceremonies run.

### Use a session in an API client

1. Call `GET /v1/auth/csrf-token` before sending the login or OTP request. Keep cookies enabled and send the returned `token` as `X-CSRF-TOKEN` on each POST.
2. After signing in, keep the newest `JSESSIONID` cookie and fetch a fresh CSRF token. Send the session cookie on authenticated requests and the current token on state-changing requests.
3. Call `GET /v1/users/me` to confirm the active account. Use separate cookie jars or browser profiles when working as an admin and an owner at the same time.

Use the same host for all requests, including the CSRF request. The live backend advertises `v1`. If a frontend or imported collection sends `v0.1`, check its API client version and refresh it against the live specification. For the frontend workspace and generation commands, see the [frontend README](../frontend/README.md).

## Build, test, and format

Run these commands from `backend/`. On Windows, use `.\mvnw.cmd` and quote arguments that start with `-D`.

```bash
./mvnw test
./mvnw -Dgroups=database test
./mvnw spotless:check
./mvnw spotless:apply
./mvnw verify
```

The full suite includes the database tests. Testcontainers starts a disposable PostgreSQL 17 instance, so these tests work without a running API, local Compose services, or a `.env` file. Keep Docker running and allow it to pull the test images on the first run. Use `@PostgresJpaTest` for new JPA tests and see the [repository testing guide](../README.md#backend-database-tests) for IDE and platform details. The [backend CI workflow](../.github/workflows/backend-tests.yml) runs the Maven tests.

## Troubleshooting

- **The app cannot find `.env`.** Run Maven from `backend/` or set that directory as the IDE working directory. Create the file from `.env.example` on a fresh checkout.
- **The app cannot connect to PostgreSQL or Redis.** Check `docker compose ps` and `docker compose logs postgres redis`. Match the local ports and settings in `.env`. PostgreSQL applies its initial username and password when the data volume is first created.
- **The app starts with an empty database.** Check the startup log for the active `dev` profile and confirm the JDBC URL matches the database you are inspecting. If seeding fails, check the first exception for an existing fixture email or slug that conflicts with the seed.
- **No admin email arrives.** Check `BOOTSTRAP_ADMIN_EMAIL`, Redis, and Mailpit. The OTP request can return `204` without sending email, for example when there is no matching verified user. Public OTP requests queue delivery in the background. Use the newest code. By default each address can receive five codes per purpose in a five-minute window. Further requests return 204 and leave the latest code unchanged.
- **A request returns `401` or `403`.** Verify the current session with `GET /v1/users/me`, refresh the CSRF token for write requests, and confirm that you signed in with the role required by the endpoint.
- **A browser reports a CORS error.** The default backend configuration allows `http://localhost:3000`. If a frontend calls the API directly from another development origin, add that exact origin to `instello.cors.allowed-origins` in your local configuration.
- **Testcontainers cannot detect OrbStack.** Run the following in the terminal where you run Maven. For IDE tests, set the equivalent values in the JUnit configuration.

  ```bash
  export DOCKER_HOST="$(docker context inspect --format '{{.Endpoints.docker.Host}}')"
  export TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock
  ./mvnw test
  ```

Use `docker compose stop` to stop the local services and retain their data. For an intentional clean slate on a disposable local stack, stop the API and run `docker compose down -v`. This deletes the local PostgreSQL, Redis, and Mailpit volumes. Start Compose again, then start the API with `dev` to recreate the fixtures.

## Where to work

- [Module code](src/main/java/in/instello/module) contains feature controllers, services, entities, and repositories. [Common code](src/main/java/in/instello/common) contains shared API, pagination, and validation utilities.
- [Development foundation seeder](src/main/java/in/instello/bootstrap/DevelopmentFoundationSeeder.java) creates shared fixtures. Feature-specific seeders live with their modules.
- [API response standard](docs/api-response-standard.md) covers success responses and RFC 9457 error payloads.
- [Email template guide](emails/README.md) covers editing and building emails.
