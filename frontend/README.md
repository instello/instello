# Instello frontend

Turborepo (Bun workspaces) with four Next.js apps sharing one shadcn/ui package.
The backend lives in `../backend`.

| Workspace                    | Name                          | Port | Purpose                                                       |
| ---------------------------- | ----------------------------- | ---- | ------------------------------------------------------------- |
| `apps/www`                   | `@instello/www`               | 3000 | Public marketing website                                      |
| `apps/auth` (reserved)       | —                             | 3001 | Shared authentication app port                                |
| `apps/admin`                 | `@instello/admin`             | 3002 | Platform administration                                       |
| `apps/organization`          | `@instello/organization`      | 3003 | Organization workspace                                        |
| `apps/institution`           | `@instello/institution`       | 3004 | Per-institution app served on `<slug>.<root-domain>`          |
| `packages/ui`                | `@instello/ui`                | -    | shadcn components, theme/globals, fonts, `cn()`               |
| `packages/api-client`        | `@instello/api-client`        | -    | Versioned fetch client generated from the backend OpenAPI doc |
| `packages/typescript-config` | `@instello/typescript-config` | -    | Shared `tsconfig` bases                                       |

## Commands

Run from `frontend/`:

```bash
bun install
bun run dev        # all apps (turbo)
bun run build
bun run typecheck
bun run lint       # Biome check (lint + format + import order)
bun run format     # Biome check --write
bun run check      # lint + typecheck + build
bun run dev --filter=@instello/admin   # a single app
```

Run `bun run dev --filter=@instello/www` for the standalone marketing site. Owner access requests require the Spring API. Set `API_BASE_URL` before building if it differs from `http://localhost:8080`. Set `NEXT_PUBLIC_CONTACT_EMAIL` before building to override the default demo recipient (`hello@instello.in`).

## UI components

All components live in `packages/ui/src/components` and are imported by every app:

```tsx
import { Button } from "@instello/ui/components/button"
```

Add a component (installs into `packages/ui`, never into an app):

```bash
bun run ui:add dialog
```

Theme tokens, fonts and Tailwind setup are defined once in `packages/ui/src/styles/globals.css`
and `packages/ui/src/lib/fonts.ts`. Every app's `components.json` points at them, so apps stay visually
identical. Keep `style`, `iconLibrary` and `baseColor` equal in all `components.json` files.

## Institution subdomains

`apps/institution/proxy.ts` reads the request host, extracts the slug below
`NEXT_PUBLIC_ROOT_DOMAIN`, and rewrites `<slug>.<root>/path` to `/<slug>/path`, which is handled by
`app/[institutionSlug]/...`. Paths on the bare root domain such as `/acme/about` redirect to
`acme.<root>/about`, so the slug can only come from the host.

Local development needs no setup because browsers resolve `*.localhost` to loopback:

- `http://localhost:3004` - landing (no institution)
- `http://acme.localhost:3004` - institution `acme`
- `http://acme.localhost:3004/about` - nested route

Copy `apps/institution/.env.example` to `.env.local` to change the root domain. In production set
`NEXT_PUBLIC_ROOT_DOMAIN` to your domain (for example `instello.com`) and add a wildcard DNS record
(`*.instello.com`) and wildcard domain on the hosting platform.

## API client

`@instello/api-client` is generated with Orval from the local backend. The backend must be running before you regenerate. Set `OPENAPI_ORIGIN` to override `http://localhost:8080`.

```bash
bun run api:generate
```

`packages/api-client/versions.ts` is the only version list. It starts at `v1`, which reads `GET /api-docs/v1`. Import the fetch client from `@instello/api-client`, or pin a version with `@instello/api-client/v1`. TanStack Query hooks are `@instello/api-client/query` and `@instello/api-client/v1/query`. Browser requests default to the current origin. Admin proxies `/v1` to `API_BASE_URL` (default `http://localhost:8080`). State-changing calls attach the CSRF token from `GET /v1/auth/csrf-token`. Render the hooks under a `QueryClientProvider`.

To add a version after the backend publishes it:

1. Append `{ id: "v2", openApiPath: "/api-docs/v2" }` to `apiVersions`.
2. Set `latestApiVersion` to `"v2"` if that version should be the package default.
3. Run `bun run api:generate`.

The new client is imported as `@instello/api-client/v2`. Spec snapshots live in `packages/api-client/openapi/` and generated clients live in `packages/api-client/src/v1/` (and later version folders). Commit both.

## Adding an app

Copy an existing app folder under `apps/`, rename it in `package.json`, give it a unique dev port, and run
`bun install`. It automatically picks up the shared TypeScript config, UI package and Biome rules.
