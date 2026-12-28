# RTICPZ Backend — private owner-testing phase

This backend is for private owner development and controlled testing only. Public-user launch, ads, payments, gifts and payouts are not enabled.

## Database migration status

- The connected live Supabase migration ledger was checked on 2026-12-28 and contains the complete canonical set through `022_move_rls_identity_helper_out_of_public_rpc` (25 total ledger entries, including legacy setup and the private-media insert grant). Check the live ledger before applying anything; never replay a migration that is already recorded.
- The exact SQL for live migrations `010`–`015` has been recovered from the connected Supabase migration ledger and checked into `server/db/migrations/`. Live migrations `020` and `021` restore the caller-identity helper and add media-event aggregation plus comment/reaction notification triggers; migration `022` moves the helper out of the exposed public RPC schema while retaining its RLS use. The canonical source set is `001`–`022`.
- Server CI applies canonical migrations `001`–`022` in order to a disposable PostgreSQL fixture. This validates the tracked source sequence only; it does not deploy to or modify the live Supabase project.
- The top-level `supabase/migrations/` directory is an older, separate feature set; it is not a substitute for the canonical private-cloud migration history.

## Local development

Requires Docker Engine and Compose on a development computer:
1. Copy `.env.example` to `.env` and set a strong local-only `DATABASE_PASSWORD`.
2. Run `docker compose up --build -d` from this directory.
3. Check `/health/live` (API process) and `/health/ready` (API plus configured Supabase gateway).
4. Never delete a database volume without a verified backup.

The API binds to localhost by default; it is not configured here as a public production deployment. There is no verified public API base URL for the Android client yet, so do not point the app at a placeholder endpoint. Do not commit passwords or Supabase service-role keys.

## Current implementation

- Ktor API runtime with liveness/readiness endpoints and Supabase gateway configuration.
- Authenticated starter API routes for own-profile/settings, private feed query, comments, BOOM/BOOMER reactions, Connect/Disconnect, comment deletion, signed private-media upload initialization (`POST /v1/media/uploads`) and completion (`POST /v1/media/uploads/complete`).
- Android private-test client path for Supabase Auth, own-profile/settings sync, own-media listing and Ktor-mediated private upload. Android now requests a signed upload from the Ktor API, validates the HTTPS Supabase host/private bucket path, streams the file with the signed token, and calls the authenticated completion route. The app fails closed when no real HTTPS Ktor API origin is configured; no placeholder endpoint is shipped.
- Android cloud session and project settings use AndroidX EncryptedSharedPreferences backed by Android Keystore. This improves at-rest protection but does not replace a complete production session lifecycle.
- GitHub Server Earlier Server CI runs passed compilation, route source-contract checks and migration fixtures, but the latest recovered-migration run exposed an RLS identity-helper permission failure in the two-account smoke test. Migration `020` and an explicit anonymous helper check were added; the new CI result is pending. Runs #127 and #128 also passed source-contract checks that upload initialization does not create metadata before the object exists and completion verifies the private object first. Later Server CI #158 passed the migration-source and backend contract checks.  This is fixture evidence, not live Auth/Storage E2E or production deployment.
- Android CI runs lint/unit tests, dependency checks, APK assembly, archive checks and APK signature verification. Android Build #365 passed for the signed-token upload URL handling change; this remains a build/source-contract result, not a real-device upload test.

## Release limitations — not yet complete

- The CI database is disposable. CI does not provision or migrate the owner's live Supabase project. Live migrations `020` and `021` have been applied after SQL/security review and verified through live catalog checks. This is not a substitute for live Auth/API/Storage end-to-end tests.
- Refresh-token rotation/revocation, account recovery and a complete production-grade session lifecycle are not complete.
- Private media upload is a single-request owner-test path with a 100 MB cap. Android is wired to the signed-upload initialization and completion routes, but the Ktor API is not deployed as a public service. Processing, malware scanning, transcoding, thumbnails, playback delivery, publishing and CDN are not implemented.
- Feed/comments/reactions endpoints are starter private-test APIs, not a complete social platform. Online search, recommendations, Connect/subscriptions, notifications, moderation workflows and creator analytics are not end-to-end complete.
- Rate limiting, robust abuse prevention, export/deletion workflows, backup/restore drills and independent security review remain release gates.
- Keep public users, ads, gifts, purchases, payouts and memberships disabled during private owner testing.

Never put service-role keys, database passwords, JWT signing secrets, OTPs or recovery codes in the Android app, source control or chat.
## Live media contract audit — 2026-12-26

- Read-only inspection of the live `public.media` schema confirmed that the Ktor completion insert supplies all non-default required fields (`owner_id`, `media_type`, `storage_key`, `mime_type`, `size_bytes`, `title`, `description`, `visibility`, and `rights_confirmed`). Remaining required fields have database defaults: empty tags, general audience, all-age restriction, comments/sharing enabled, remix/AI label disabled, and `processing_status=pending`.
- Both `rticpz-media` and `rticpz-private-media` are confirmed private, capped at 100 MiB, with the same explicit video/photo/audio MIME allowlist.
- Live Storage object policies restrict authenticated read/insert/update/delete operations to the caller's own first path segment. The Ktor signed-upload path uses the authenticated Supabase Auth user UUID as that segment; media metadata uses the mapped internal RTICPZ user UUID.
- These checks validate schema and policy alignment only. No real object upload, playback, Ktor public deployment, or end-to-end Android upload has been demonstrated.
## Android signed-upload integration audit — 2026-12-26

- Android upload action now calls `/v1/media/uploads` and `/v1/media/uploads/complete` through a configurable API origin. The origin must be a bare HTTPS host; if it is unset, upload is rejected rather than using a placeholder.
- The client checks the signed URL host against the configured Supabase project, restricts the path to `rticpz-private-media`, validates the returned upload token, avoids adding a duplicate token query parameter, disables redirects, sends the current user bearer token and publishable key, disables overwrite, and verifies the streamed byte count.
- Server CI #157 passed after a preceding #156 run exposed one stale source-contract assertion that still expected the old token-less implementation. The assertion was updated to test the signed-token behavior. Server CI #158 subsequently passed.
- Android Build #364 and Build #365 passed for the API integration and signed-token URL handling changes.
- These are compile and source-contract checks only. The Ktor API has not been deployed and no real device upload or playback has been verified.

## Live deployment readiness audit — 2026-12-28

- Supabase project status is `ACTIVE_HEALTHY`; project URL resolves to the configured RTICPZ project.
- Live migration ledger confirms `020_restore_safe_public_rls_identity_helper` and `021_media_event_metrics_notifications` are applied; no migration replay was attempted.
- Supabase Edge Functions list is empty. There is no verified public Ktor API deployment/base URL. API routes are repository source and CI-tested only; don't configure a production client to an unverified endpoint.
- Supabase security advisor currently reports warnings for the intentional `public.rticpz_current_user_id()` SECURITY DEFINER helper because anon/authenticated roles can execute it via PostgREST RPC. The function has no args, fixed search_path, maps only `auth.uid()` to that same user's active internal ID, and anon resolves NULL; nonetheless this warning requires a dedicated review of whether public RPC exposure can be avoided while retaining RLS behavior. Also reported: `user_sessions` RLS has no policies (intentional fail-closed default deny) and 41 unused indexes (performance observations, not immediate security findings).
- CI #292 passed; #293 was observed in progress during this audit. Recheck its final result before claiming the latest commit is CI-verified.
- No live Auth account, mock row, test media, or upload was created. Signup/login, two real-account isolation, upload/publish/playback, API deployment and production hardening remain unverified.


## Resume checkpoint refresh — 2026-12-28 (verified)
- Live Supabase read-only SQL and migration listing both report 25 ledger entries. The final canonical source is migration 022, `022_move_rls_identity_helper_out_of_public_rpc.sql`; all canonical source files 001–022 are present in `server/db/migrations/`.
- Live project remains ACTIVE_HEALTHY. The public schema has 47 RLS policies and all 27 listed public tables have RLS enabled. Both media buckets remain private with 100 MiB limits and the reviewed MIME allowlist.
- Supabase Auth has zero users; no live account lifecycle or two-account Storage E2E test has been performed. Edge Function inventory remains empty.
- GitHub Server CI #304 passed, including server compilation, API contract checks, migration-source integrity, migrations 001–022 applied to the disposable CI PostgreSQL fixture, two-account fixture RLS isolation and migration 022 checks.
- Android Build #406 passed lint, unit tests, dependency checks, APK build/archive validation and artifact upload. This is still the debug/test APK, not a signed production release or physical-device/Play Protect verification.
- The Android client has a configurable RTICPZ API base URL that is blank by default. The Ktor API is not deployed to a verified HTTPS host; Railway remains deferred. Signed API upload/feed/playback therefore cannot be treated as live-ready.
- This refresh is read-only with respect to production Supabase data. No users, media, or test rows were created.
