# RTICPZ Backend — private owner-testing phase

This backend is for private owner development and controlled testing only. Public-user launch, ads, payments, gifts and payouts are not enabled.

## Database migration status

- The live Supabase project has migration-ledger entries through `016_private_media_upload_rights_gate`, including legacy setup entries. Check the live ledger before applying anything; never replay a migration that is already recorded.
- Git currently contains canonical SQL files `001`–`009` and the additive `016_private_media_upload_rights_gate.sql`.
- The live definitions for migrations `010`–`015` have not yet been recovered into this repository. This is migration-source drift. Do not treat the checked-in SQL as a complete fresh-project installation sequence, and do not invent or replay the missing migrations.
- The server CI fixture applies `001`–`009` plus `016` to a disposable PostgreSQL database and runs the two-account RLS and private-media rights smoke tests. This verifies that fixture path only; it does not deploy to the live Supabase project or prove a fresh-project migration is reproducible.
- The top-level `supabase/migrations/` directory is an older, separate feature set; it is not a substitute for the canonical private-cloud migration history.

## Local development

Requires Docker Engine and Compose on a development computer:
1. Copy `.env.example` to `.env` and set a strong local-only `DATABASE_PASSWORD`.
2. Run `docker compose up --build -d` from this directory.
3. Check `/health/live` (API process) and `/health/ready` (API plus configured Supabase gateway).
4. Never delete a database volume without a verified backup.

The API binds to localhost by default; it is not configured here as a public production deployment. Do not commit passwords or Supabase service-role keys.

## Current implementation

- Ktor API runtime with liveness/readiness endpoints and Supabase gateway configuration.
- Authenticated starter API routes for own-profile/settings, private feed query, comments and BOOM/BOOMER reactions.
- Android private-test client path for Supabase Auth, own-profile/settings sync, private media upload and own-media listing.
- Android cloud session and project settings use AndroidX EncryptedSharedPreferences backed by Android Keystore. This improves at-rest protection but does not replace a complete production session lifecycle.
- CI compiles/packages the server, applies the tracked migration fixture, runs two-account RLS tests, checks core tables/private-bucket security and validates Compose syntax.
- Android CI runs lint/unit tests, dependency checks, APK assembly, archive checks and APK signature verification.

## Release limitations — not yet complete

- The CI database is disposable. CI does not provision or migrate the owner's live Supabase project.
- Refresh-token rotation/revocation, account recovery and a complete production-grade session lifecycle are not complete.
- Private media upload is a single-request test path with a 100 MB client cap. Processing, malware scanning, transcoding, thumbnails, playback delivery, publishing and CDN are not implemented.
- Feed/comments/reactions endpoints are starter private-test APIs, not a complete social platform. Online search, recommendations, Connect/subscriptions, notifications, moderation workflows and creator analytics are not end-to-end complete.
- Rate limiting, robust abuse prevention, export/deletion workflows, backup/restore drills and independent security review remain release gates.
- Keep public users, ads, gifts, purchases, payouts and memberships disabled during private owner testing.

Never put service-role keys, database passwords, JWT signing secrets, OTPs or recovery codes in the Android app, source control or chat.
