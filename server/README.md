# RTICPZ Backend — private owner-testing phase

This backend is for private owner development and controlled testing only. Public-user launch, ads, payments, gifts and payouts are not enabled.

## Database migration status

- The connected live Supabase migration ledger was checked on 2026-12-26 and contains entries through `019_storage_mime_allowlist_both_private_buckets` (22 ledger entries including legacy setup and the private-media insert grant). Check the ledger before applying anything; never replay a migration that is already recorded.
- Git currently contains canonical migration files `001`–`009` and `016`–`019`. The live ledger confirms the exact missing source migration identities: `010_remove_definer_rpc_and_optimize_users_rls`, `011_align_private_storage_bucket_policies`, `012_index_uncovered_foreign_keys`, `013_constrain_legacy_media_bucket`, `014_secure_boom_boomer_reactions`, and `015_deduplicate_reaction_type_guard`. Their SQL source files are still missing from Git, so this remains migration-source drift. Do not treat this folder as a complete fresh-project installation sequence, and do not invent or replay the missing migrations.
- The server CI fixture applies `001`–`009` plus `016`–`019` to a disposable PostgreSQL database. It does not reproduce the missing `010`–`015` history and does not deploy to the live Supabase project.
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
- Latest Server CI run `52009868163` passed server compile/package, upload and owner-playback source contracts, migration-source integrity, Android/API/Storage media contract, disposable fixture migration application (`001`–`009`, `016`–`019`), least-privilege grants, two-account RLS isolation, core-table checks, private-cloud security baseline, RLS coverage, foreign-key index checks, and Compose syntax. This is fixture evidence, not live Auth/Storage E2E or production deployment.
- Latest Android Build run `52009868146` passed lint/unit tests, dependency checks, APK assembly, archive verification and APK signature verification. The uploaded `RTICPZ-APK` artifact is a debug build (1,847,632 bytes) and remains a build/source-contract result, not a real-device upload or playback test.
- A read-only scan of all 11 currently listed Git branches found no recoverable SQL sources for live migration versions `011`–`015`. The only `010_*.sql` found is `010_media_client_publish_guard.sql` on two old branches; it is not the live migration `010_remove_definer_rpc_and_optimize_users_rls` and must not be substituted. Migration-source recovery remains blocked.

## Release limitations — not yet complete

- The CI database is disposable. CI does not provision or migrate the owner's live Supabase project.
- Refresh-token rotation/revocation, account recovery and a complete production-grade session lifecycle are not complete.
- Private media upload is a single-request owner-test path with a 100 MB cap. Android is wired to signed-upload initialization and completion, but the Ktor API is not deployed as a public service. Processing, malware scanning, transcoding, thumbnails, public playback delivery, publishing and CDN are not implemented. An authenticated owner-only preview endpoint now issues a five-minute signed URL only for the owner's private, ready, non-deleted media; this is not public feed playback and has not been verified end-to-end on a live deployed API.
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


## Private owner playback preview — 2026-12-26

- `GET /v1/media/{mediaId}/playback-url` is available in the feature branch. It requires a valid Supabase Auth bearer token, confirms the media belongs to the caller's mapped RTICPZ user, rejects deleted/non-private/non-ready records, verifies the Storage object path starts with the caller's Auth UUID, and requests a five-minute signed URL from the private `rticpz-private-media` bucket.
- The Android cloud media list exposes a private preview action and validates the HTTPS Supabase project host, private bucket path, media ID, and maximum expiry before opening the link with a compatible device app. This is an external viewer handoff, not an embedded RTICPZ player.
- Server CI #172 and Android Build #368 passed compilation, source-contract, lint/unit, APK archive, and APK signature checks. The APK artifact is a debug build; passing CI does not establish production signing, API deployment, live Auth/Storage playback, or release readiness.
- The implementation remains in draft PR #5 and is not merged into `main`.


## API deployment and route-surface audit — 2026-12-27

- Read-only route enumeration of the current Ktor Application.kt found 18 implemented HTTP routes: liveness/readiness, own profile/settings, private feed query, private upload initialization/completion, owner-only private playback URL, media reports, Connect/Disconnect, comments read/create/delete, and BOOM/BOOMER reaction add/remove.
- OpenAPI currently describes additional planned endpoints that are not implemented as Ktor routes: registration/verification/session lifecycle, account export/deletion, public profile, user block, media publish/update/delete, public feed/search, reports/appeals, notifications, creator analytics/eligibility/ledger/payout profile, and ad campaigns. Treat the OpenAPI file as a design contract, not proof those routes exist.
- The Android API base URL is intentionally blank by default and the upload flow fails closed until a real HTTPS Ktor origin is configured. No production API origin or hosting provider deployment has been verified; no deployment was attempted because a provider account, production secrets, and an approved deployment target are not available in the repository evidence.
- Android source still contains an unreferenced legacy direct-Storage upload method (uploadPrivateMedia; declaration only, no call sites found). The active upload button calls the Ktor-mediated signed-upload flow. Keep the legacy method classified as cleanup debt until it can be removed with a tested change; do not treat it as an active path.
- Latest validation triggered by the checkpoint commit is still running: Android Build 52010501237 and Server CI 52010501299. Do not mark these runs successful until their final conclusions are reported.
