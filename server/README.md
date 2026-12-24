# RTICPZ Backend — private owner-testing phase

This backend is for the owner's private development/testing only. No public accounts, ads, payments, gifts or payouts are enabled.

## Canonical Supabase migration sequence

For a fresh Supabase project, apply the following files in this exact order from the repository root. Stop on the first SQL error; do not continue with a partially applied schema.

1. `server/db/migrations/001_initial_schema.sql`
2. `server/db/migrations/002_supabase_private_test_rls.sql`
3. `server/db/migrations/003_supabase_auth_user_bootstrap.sql`
4. `server/db/migrations/004_supabase_private_storage_bucket.sql`
5. `server/db/migrations/005_private_test_column_grants_and_pending_media.sql`
6. `server/db/migrations/006_auth_verification_status.sql`
7. `server/db/migrations/007_security_definer_function_hardening.sql`
8. `server/db/migrations/008_private_test_default_deny.sql`
9. `server/db/migrations/009_restrict_client_user_columns.sql`
10. `server/db/migrations/010_media_client_publish_guard.sql`

Do not substitute the similarly named top-level `supabase/migrations/` directory. GitHub Actions applies the canonical server migrations to a disposable PostgreSQL CI fixture; it does not deploy them to the owner's live Supabase project.

## Local development

Requires Docker Engine and Compose on a development computer:

1. Copy `.env.example` to `.env` and set a strong local-only `DATABASE_PASSWORD`.
2. Run `docker compose up --build -d` from this directory.
3. Check `http://127.0.0.1:8080/health/live` (API process) and `http://127.0.0.1:8080/health/ready` (API + PostgreSQL connection).
4. The local PostgreSQL initialization migration runs automatically only when the database volume is created for the first time. For an existing volume, apply the required migrations manually; never delete a volume without a backup.

The API binds to localhost only, so it is not exposed to the public internet. Keep the database port private. Do not commit passwords or Supabase service-role keys.

## Current implementation

- Ktor API runtime with live/readiness checks and Supabase gateway configuration.
- Authenticated API routes for own-profile and settings read/write, private feed query, comments and BOOM/BOOMER reactions.
- Android private-test client path for Supabase Auth, own-profile/settings sync, private media upload and own-media listing.
- Ten ordered SQL migrations covering core schema, Auth bootstrap/verification, private Storage, explicit column grants, default-deny access and pending-only media upload.
- CI compile/package, migration application, two-account RLS smoke test, core-table checks, private-bucket/security assertions and Compose syntax validation.
- Android private upload asks for an explicit rights confirmation and records that confirmation with the pending media metadata. Media remains private and pending.

## Important limitations

- The CI database is a disposable fixture. The owner's live Supabase project is not provisioned or migrated automatically.
- Android session tokens currently use app-private encrypted preferences, not a complete production session lifecycle. Refresh rotation is supported, but robust server-side revocation and account recovery are not complete.
- Private media upload is a single-request path with a 100 MB cap. Processing, malware scanning, transcoding, thumbnails, playback delivery, publishing and CDN are not implemented.
- The feed/comments/reactions endpoints are starter private-test APIs, not a complete social platform. Online search, recommendations, subscriptions/Connect, notifications, moderation workflows and creator analytics are not end-to-end complete.
- Rate limiting, robust abuse prevention, export/deletion workflows, backup/restore drills and independent security review remain release gates.
- Keep public users, ads, gifts, purchases, payouts and memberships disabled during private owner testing.

Never put service-role keys, database passwords, JWT signing secrets, OTPs or recovery codes in the Android app, source control or chat.
