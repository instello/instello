# Application locking with WebAuthn

Email OTP starts a login. Once the application locks, the only way to resume that session is to verify a registered passkey. Signing out ends the session. A later login creates a new one.

Instello asks for a platform authenticator and requires user verification. The device chooses the available method, such as Touch ID, Face ID, Windows Hello, a PIN or a device password. Never enter a device password in an Instello form. The server receives a signed response and never sees biometric data or a device secret.

## Register and try it

1. Follow the [backend setup](../README.md). Start the admin app with `bun run dev` from `frontend/apps/admin`. Use a current browser on [localhost:3000](http://localhost:3000) with a screen lock configured.
2. Sign in using the email code. Within five minutes, choose **Register passkey** from the dashboard prompt or **Set up device unlock** from the account menu. Confirm the browser's native prompt. Repeat on another device if needed.
3. Open another tab in the same browser profile. Choose **Lock now**. Both tabs should show the lock screen. Reload one tab and confirm that `await fetch("/v1/users/me").then(r => r.status)` returns 423 in the browser console.
4. Choose **Unlock with device**. Cancel the prompt to confirm access stays locked. Try again and complete verification. Both tabs should regain access. No email should arrive for either attempt.
5. Set **Lock after** to one minute. Leave both tabs idle and confirm automatic locking. Restore your preferred timeout after unlocking.
6. Sign out while locked. The old session can no longer be unlocked. Sign in again and check that the preference and passkey survived.

If setup was skipped, the device is unavailable, or the browser lacks WebAuthn JSON support, sign out and start a new login. Register a passkey promptly on a supported device. A synced passkey may be available on multiple devices. Registration does not establish that a credential is hardware-bound.

## Configuration

| Variable | Local default | Deployment example |
| --- | --- | --- |
| `WEBAUTHN_RP_ID` | `localhost` | `admin.example.com` |
| `WEBAUTHN_ORIGIN` | `http://localhost:3000` | `https://admin.example.com` |

- Use the browser-facing host for the relying party ID and the exact trusted origin including scheme and non-default port, without a trailing slash. Use HTTPS outside localhost. The API server's internal URL does not belong here.
- The defaults work with localhost on port 3000. A different host or port needs matching settings. Changing the relying party ID requires new registrations.
- Hibernate update creates the nullable integer `users.lock_timeout_minutes` and the [webauthn_credentials table](../src/main/java/in/instello/module/auth/webauthn/Passkey.java). Managed schemas need the equivalent changes before deployment. The credential ID is unique. Each new registration stores a user reference, COSE public key, original attestation object, signature count and optimistic locking version.
- Use Redis 6.2 or later for atomic GETDEL. Existing sessions without application lock state must sign in again. Redis holds the lock and temporary challenges. Deployments with local servlet sessions still need session affinity or a shared servlet session repository.

## Upgrading an existing installation

Spring Security 7.1.2 reads the original attestation object when verifying an assertion. Earlier registrations saved only the public key and counter. Those rows remain in PostgreSQL but do not count as usable passkeys.

1. For a manually managed PostgreSQL schema, add the nullable column before deploying the backend. Hibernate update handles this in local development.

   ```sql
   ALTER TABLE webauthn_credentials ADD COLUMN IF NOT EXISTS attestation_object bytea;
   SELECT count(*) AS registrations_needing_setup
   FROM webauthn_credentials WHERE attestation_object IS NULL;
   ```

2. Deploy the updated backend across all replicas. Challenges started before the upgrade must be requested again. The client routes and credential JSON format are unchanged.
3. Ask affected users to sign in and choose **Set up device unlock** within five minutes. A user who is already locked must sign out and start a fresh login. The setup prompt disappears once the account has a usable passkey.
4. Test a manual lock and unlock with the new credential. The SQL count above measures historical rows, so it will not decrease when users register new credentials.

## How a lock works

```mermaid
sequenceDiagram
    participant App as Admin app
    participant Device as Authenticator
    participant API as Spring Security and WebAuthn
    participant Redis
    App->>API: Protected request after idle deadline
    API->>Redis: Check deadline and mark locked
    API-->>App: 423 APPLICATION_LOCKED
    App->>API: POST /v1/auth/unlock/options
    API->>Redis: Store challenge for two minutes
    API-->>App: Challenge, allowed credentials, verification required
    App->>Device: navigator.credentials.get
    Device-->>App: Verified, signed assertion
    App->>API: POST /v1/auth/unlock/verify
    API->>Redis: Consume challenge once
    API->>API: Verify assertion against account public key
    API->>Redis: Unlock only the same lock generation
    API-->>App: Updated status
```

1. [SessionAuthenticator](../src/main/java/in/instello/security/SessionAuthenticator.java) rotates the session ID at login. [ApplicationLock](../src/main/java/in/instello/security/ApplicationLock.java) saves the user ID and login time in the session and creates a Redis hash with an absolute seven-day lifetime. The HTTP session or cookie may expire earlier.
2. [ApplicationLockFilter](../src/main/java/in/instello/security/ApplicationLockFilter.java) checks session-backed requests before authorization. Locked sessions can only fetch CSRF, read status, lock again, request or verify an assertion, or sign out. Enrollment, login OTP and activity updates are blocked.
3. [The Redis script](../src/main/resources/redis/application-lock.lua) checks Redis time before accepting activity. A lock sets the last activity to zero and increments a generation counter once. A late activity signal cannot reopen the lock. Unlock and activity never extend the seven-day deadline.
4. [WebAuthnController](../src/main/java/in/instello/module/auth/webauthn/WebAuthnController.java) uses Spring Security’s `WebauthnJacksonModule` to exchange browser credential JSON. Redis stores a single-use challenge for two minutes under `webauthn:spring:<operation>:<login>:<generation>`. A newer challenge replaces the previous one for that operation. Verification consumes it with GETDEL, even on failure.
5. [AccountCredentials](../src/main/java/in/instello/module/auth/webauthn/AccountCredentials.java) builds request-local Spring Security repositories from the session user and that user's eligible PostgreSQL rows. The user handle is the UTF-8 encoding of the stable Instello user ID. Spring generates the options and rebuilds them at verification time with the saved challenge and server settings. Both ceremonies require user verification.
6. Instello calls [Spring Security’s WebAuthnRelyingPartyOperations](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/web/webauthn/management/WebAuthnRelyingPartyOperations.html) directly so that verification resumes the existing session. Its WebAuthn4J implementation verifies the challenge, origin, relying party, user verification and assertion signature. Instello checks the credential owner, any supplied user handle, the returned user identity and the signature counter before reopening the same lock generation. The existing Spring Security principal, authorities and login deadline remain in place.

## API contract

Paths are relative to `/v1/auth`. Keep the session cookie. Fetch `GET /csrf-token` and send its token under the returned header name on every write. The [browser helper](../../frontend/apps/admin/lib/passkey.ts) converts JSON options to browser objects and sends the resulting credential's `toJSON()` output.

| Method | Path | Request body | Success |
| --- | --- | --- | --- |
| GET | `/webauthn/registered` | None | Boolean indicating a usable registration for this account |
| POST | `/webauthn/registration/options` | None | Credential creation options |
| POST | `/webauthn/registration/verify` | Registration credential JSON | 204 |
| GET | `/lock/status` | None | Status without recording activity |
| POST | `/lock` | None | Locked status, safe to repeat |
| POST | `/lock/activity` | None | Updated status if still unlocked |
| PATCH | `/lock/settings` | `{"timeoutMinutes":5}` | Updated status |
| POST | `/unlock/options` | None | Credential request options |
| POST | `/unlock/verify` | Assertion credential JSON | Unlocked status |
| POST | `/logout` | None | 204 |

Example locked status

```json
{"timeoutMinutes":10,"remainingMillis":0,"generation":1}
```

- Zero remaining milliseconds means locked. A 423 response also tells the client to show the lock screen.
- A 400 response can indicate invalid settings, an invalid WebAuthn response or an expired challenge. Request fresh options before retrying.
- A 401 requires login. A 403 can indicate missing CSRF, failed verification or an expired enrollment window. A 409 indicates a state mismatch or no registered passkey.

## Activity and limits

- The default is 10 minutes. The API accepts 1–60 whole minutes. The menu offers 1, 5, 10, 15, 30 and 60 minutes. Changes apply to the current login and future logins. Other active logins keep their existing timeout.
- [The admin hook](../../frontend/apps/admin/lib/application-lock.tsx) reports trusted key presses, pointer presses and wheel events at most once every ten seconds. Idle time can start up to ten seconds before the last interaction. Status reads and polling do not count.
- BroadcastChannel tells same-origin tabs to recheck state. The dashboard reloads after unlock, so unsaved edits can be lost. Data already delivered to a browser cannot be withdrawn by locking.
- A client with an unlocked cookie and CSRF token can simulate activity. The absolute deadline limits this exposure. See [OWASP session timeout guidance](https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html#session-expiration).
- Run `./mvnw -Dtest=ApplicationLockHttpTest,OtpLoginSecurityTest test` from the backend directory with Docker available. The HTTP test uses PostgreSQL, Redis, a simulated ES256 authenticator and mocked login email. It checks legacy row exclusion, registration, missing user verification, a mismatched user handle, successful unlock, replay rejection, lock enforcement and logout. A physical-device test still requires the browser walkthrough above.
