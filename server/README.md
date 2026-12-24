# RTICPZ Backend — private owner-testing phase

This backend is for the owner's private development/testing only. Public accounts, ads, payments, gifts and payouts are not enabled.

## Database migrations

The canonical, CI-tested Supabase migration sequence is in `server/db/migrations/`. Apply files `001_initial_schema.sql` through `009_users_identity_column_grant.sql`, then apply additive migration `016_private_media_upload_rights_gate.sql` after verifying the live migration ledger. The intervening live migrations 010–015 must be recovered and checked in before a fresh project can be treated as fully reproducible. in numeric order to a fresh Supabase project. Stop on the first error. The top-level `supabase/migrations/` directory is a separate, older feature set and is not a substitute for this canonical private-cloud sequence.

GitHub Actions applies all nine canonical migrations to an isolated PostgreSQL CI fixture and runs a two-account RLS isolation smoke test. This is not a deployment to the owner's live Supabase project and is not a security certification.

## Local development

Requires Docker Engine and Compose on a development computer:
1. Copy `.env.example` to `.env` and set a strong local-only `DATABASE_PASSWORD`.
2. Run `docker compose up --build -d` from this directory.
3. Check `/health/live` (API process) and `/health/ready` (API + configured Supabase gateway).
4. Never delete a database volume without a verified backup.

The API binds to localhost by default; it is not configured here as a public production deployment. Do not commit passwords or Supabase service-role keys.

## Current implementation

- Ktor API runtime with liveness/readiness endpoints and Supabase gateway configuration.
- Authenticated API routes for own-profile and settings read/write, private feed query, comments and BOOM/BOOMER reactions.
- Android private-test client path for Supabase Auth, own-profile/settings sync, private media upload and own-media listing.
- Android cloud project settings and session tokens are stored using AndroidX EncryptedSharedPreferences backed by Android Keystore. This improves at-rest protection but does not replace a full production session lifecycle.
- Nine SQL migrations covering core schema, RLS, Auth user bootstrap/verification, private storage, constrained grants and default-deny hardening.
- CI compiles/packages the server, applies migrations to an isolated fixture, runs two-account RLS tests, checks core tables/private-bucket security and validates Compose syntax.
- Android CI runs lint/unit tests, dependency checks, APK assembly, archive checks and APK signature verification.

## Release limitations — not yet complete

- The CI database is disposable. The owner's live Supabase project has not been provisioned or migrated by this workflow.
- Refresh-token rotation/revocation, account recovery and a complete production-grade session lifecycle are not complete.
- Private media upload is a single-request test path with a 100 MB client cap. Processing, malware scanning, transcoding, thumbnails, playback delivery, publishing and CDN are not implemented.
- Feed/comments/reactions endpoints are starter private-test APIs, not a complete social platform. Online search, recommendations, Connect/subscriptions, notifications, moderation workflows and creator analytics are not end-to-end complete.
- Rate limiting, robust abuse prevention, export/deletion workflows, backup/restore drills and independent security review remain release gates.
- Keep public users, ads, gifts, purchases, payouts and memberships disabled during private owner testing.

Never put service-role keys, database passwords, JWT signing secrets, OTPs or recovery codes in the Android app, source control or chat.
