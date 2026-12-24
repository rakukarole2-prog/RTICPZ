# RTICPZ Backend — private owner-testing phase

This backend is for the owner's private development/testing only. No public accounts, ads, payments, gifts or payouts are enabled.

## Database migrations

The canonical, CI-tested Supabase migration sequence is in `server/db/migrations/`. Apply files `001_initial_schema.sql` through `009_users_identity_column_grant.sql` in numeric order to a fresh Supabase project. Stop on the first error. The similarly named top-level `supabase/migrations/` directory is not the canonical eight-step deployment sequence; do not use it as a substitute.

GitHub Actions applies all nine canonical migrations to an isolated PostgreSQL CI fixture and runs a two-account RLS isolation smoke test. This is not a deployment to the owner's live Supabase project and is not a security certification.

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
- Eight SQL migrations covering core schema, RLS, Auth user bootstrap/verification, private storage, constrained grants and default-deny hardening.
- CI compile/package, migration application, two-account RLS smoke test, core-table checks, private-bucket/security assertions and Compose syntax validation.

## Important limitations

- The CI database is a disposable fixture. The owner's live Supabase project is not provisioned or migrated automatically.
- Android session tokens currently use app-private preferences, not production-grade encrypted session storage. Refresh rotation/revocation and account recovery are not complete.
- Private media upload is a single-request test path with a 100 MB cap. Processing, malware scanning, transcoding, thumbnails, playback delivery, publishing and CDN are not implemented.
- The feed/comments/reactions endpoints are starter private-test APIs, not a complete social platform. Online search, recommendations, subscriptions/Connect, notifications, moderation workflows and creator analytics are not end-to-end complete.
- Rate limiting, robust abuse prevention, export/deletion workflows, backup/restore drills and independent security review remain release gates.
- Keep public users, ads, gifts, purchases, payouts and memberships disabled during private owner testing.

Never put service-role keys, database passwords, JWT signing secrets, OTPs or recovery codes in the Android app, source control or chat.
