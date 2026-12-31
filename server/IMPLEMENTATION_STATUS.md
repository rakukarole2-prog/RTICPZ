# RTICPZ Server / Cloud Integration Status

## Verified against the connected Supabase project
- Project ref: `yoetvqnwgyzrbmhrsuen`; status reported `ACTIVE_HEALTHY`; region `ap-southeast-2`.
- The live project URL and publishable key match the Android `SupabaseConfig` source. Only a publishable client key is present in the Android app; never embed a service-role or secret key.
- The live migration ledger currently contains 22 entries, including legacy setup, canonical migrations 001–016, the private media insert grant, and later additive changes 017–019. Live migration definitions 010–015 are still missing from the repository source tree.
- The canonical Git migration directory currently contains 001–009 and 016–019. The definitions for live migrations 010–015 are not present in the repository tree. This remains migration-source drift and must be reconciled before treating Git as the reproducible source of truth; never invent or replay missing migrations.
- The live public schema includes the canonical RTICPZ tables and preserved legacy tables. The preserved legacy tables currently report zero rows.
- Supabase issue checks reported no warning-or-higher security or performance findings at the time of this check.
- Additive migration 017 added narrow self/role read policies for `ad_campaigns`, `admin_roles`, `appeals`, `audit_log`, and `moderation_actions`; only `user_sessions` remains without a client policy by design (server-controlled refresh-token/session data). The latest security check reports one informational no-policy finding for `user_sessions` only. The new policies still require authenticated integration tests before those workflows are considered fully validated.
- The Android private cloud screen uses encrypted Android preferences for session/configuration storage and supports owner-only auth, profile/settings sync, private media upload/list, Connect/Disconnect, and private BOOM/BOOMER testing. The app upload code and migration 004 both currently target the same private bucket ID `rticpz-private-media`; do not rename the bucket without a reviewed migration. The upload client now sends `rights_confirmed=true` only after the user checks the upload-rights confirmation. Live migration 016 restores column-scoped insert permission and requires `owner_id` to match the authenticated owner, `visibility='private'`, and `rights_confirmed=true`. This is still a private owner-test path, not a public platform.
- The private Storage bucket is not public. The Android upload path writes private objects and then inserts private metadata; orphan cleanup remains manual if metadata insertion fails.

## Current Android build evidence
- A previous Android CI attempt failed at Kotlin compilation because two `SupabaseConfig` declarations existed.
- The duplicate file at `app/src/main/java/com/rticpz/app/SupabaseConfig.kt` has been removed; the canonical declaration remains at `app/src/main/java/com/rticpz/SupabaseConfig.kt` with package `com.rticpz.app`.
- Android workflow run `51679389146` completed successfully for the commit containing the rights-confirmation metadata fix: source/manifest baseline, Android lint, unit tests, dependency graph, APK build, APK archive validation, APK signature verification, and artifact upload all passed. Its uploaded `RTICPZ-APK` artifact is present (1,830,993 bytes). This is the configured **debug** build; `app/build.gradle.kts` adds application ID suffix `.test` and version suffix `-test`, so it is a test-install package, not a production release. No physical-device installation, Play Protect clearance, or end-to-end Supabase upload test is implied.

## Latest server/database batch (2026-12-26)
- Live migration 017 `017_complete_missing_safe_read_policies` applied; role/owner read policies were added for ad campaigns, admin roles, appeals, audit log and moderation actions. `user_sessions` intentionally remains fail-closed.
- Live migration 018 `018_storage_owner_delete_policy` applied; authenticated users can delete objects only in their own UID folder in the two private RTICPZ buckets. The exact policy was queried after deployment.
- Live migration 019 `019_storage_mime_allowlist_both_private_buckets` applied; both existing RTICPZ buckets are constrained to a reviewed video/image/audio MIME allowlist and remain private. The migration asserts that both buckets exist and remain private.
- Matching migration files 018 and 019 are committed under `server/db/migrations/`. Migration 017 is already present in that directory as `017_private_storage_mime_allowlist.sql`; note that it predates the live 017 version number and is not the same migration. This filename/version collision needs reconciliation before fresh-install replay.
- Latest security lint returned one informational finding only: `public.user_sessions` has RLS enabled and no client policy. This is intentional because session hashes and revocation are server-managed.
- Auth triggers exist for user creation and verification updates. The project still has zero Auth users, so no live signup/login/profile-bootstrap flow has been exercised.
- Supabase Edge Function inventory returned an empty list; no Edge Functions are currently deployed. A previous SQL routine count is not an Edge Function inventory.

## Not yet verified / not complete
- The repository does not yet contain source SQL for live migrations 010–015. Recover exact definitions from a trusted migration source or reconstruct and review them from live schema before committing; do not invent migration contents. The repository's existing `017_private_storage_mime_allowlist.sql` also collides by number with live migration 017; reconcile its filename/content history safely.
- Live upload-rights migration 016 is applied and its permissions/policy were queried after deployment. A two-account CI smoke test now checks that an upload without rights confirmation is rejected and a confirmed private upload is accepted.
- Full live end-to-end test (signup, email verification, login, profile/settings sync, upload, metadata, list, and cross-account read/write/storage denial) remains pending evidence.
- Supabase RLS and column grants are a starter private-test policy, not an independent security audit.
- Refresh-token rotation, server-side session revocation guarantees, account recovery/deletion/export, rate limiting, media scanning/moderation, transcoding, thumbnails, streaming and public feed/publishing remain incomplete.
- Online feed/search, public comments, public BOOM/BOOMER, public Connect discovery, push notifications, real creator analytics, moderation/admin runtime, advertising and creator monetization are not fully implemented.
- The Android app is not a complete RTICPZ social/video platform. APK CI passing proves only the checks configured in that workflow; it does not prove every feature works or that the app has been device-tested.
- No public launch, real users, ads, payouts or production claims until implementation, live tests, security review and device QA are complete.

## Safe next steps
1. Recover and check in the exact source for live migrations 010–015; do not replay them on the live database.
2. Keep `user_sessions` fail-closed; do not add client access to refresh-token/session hashes.
3. Keep the passing debug CI artifact for controlled installation testing only; perform device install, Play Protect observation, and owner-only end-to-end checks before any wider distribution.
4. Run owner-only E2E and second-account isolation tests before enabling any public feature.
5. Never paste passwords, OTPs, service-role keys or database secrets into chat or source control.


## Latest batch verification (2026-12-26)
- GitHub Server CI run #105 completed successfully. It compiled and packaged the Kotlin server, applied the configured migration set to the PostgreSQL test fixture, passed least-privilege user-column grant checks, passed the two-account RLS smoke test, passed private-cloud security baseline assertions, and validated Docker Compose syntax.
- This is a fixture-based CI test, not a live Supabase Auth/Storage E2E test. The live project still has zero Auth users and no deployed Edge Functions.
- A 50-item backend completion register is tracked in `server/BACKEND_50_ITEM_COMPLETION_REGISTER.md`. It separates verified CI items from tasks requiring live account testing or new backend implementation.


## API pagination batch (2026-12-26)
- Updated `GET /v1/feed` to accept bounded `limit=1..50` and `offset=0..10000`, with deterministic `published_at DESC, id DESC` ordering.
- Updated `GET /v1/media/{mediaId}/comments` to accept bounded `limit=1..100` and `offset=0..10000`, with deterministic `created_at ASC, id ASC` ordering.
- Invalid pagination values return HTTP 400. Source was re-read from GitHub after commit and both route markers were verified.
- Automated workflow run for this commit has not yet appeared in GitHub Actions; compile/CI verification is pending.


## Comments API batch (2026-12-26)
- Added authenticated `DELETE /v1/comments/{commentId}` route. It validates UUID and delegates deletion through caller's Supabase JWT; database RLS `comments_delete_self` restricts deletion to comment author.
- Existing comment listing now has bounded pagination and deterministic ordering; comment creation validates body length.
- GitHub source was re-read after commit and route presence verified. CI run is pending/has not yet been observed for this commit; do not treat as build-verified until workflow finishes.


## API request/response bounds (2026-12-26)
- Authenticated JSON write/report routes now cap request bodies at 16 KiB and return HTTP 413 for oversized bodies before parsing.
- Supabase gateway response reads are capped at 12 KiB to bound per-request memory use.
- Commit: `c2d08897a019b0521eee1c0a90472277dcd6b0dc`; GitHub Actions run #137 is queued, so CI validation is pending.
- No live database mutation or API deployment was performed.


## Private media contract guard — CI verified (2026-12-26)
- Commit `a5ec1bfe9b7382ef3673d1e2b129ea9d78805ee8` added `server/scripts/check_media_contract.py`; commit `28afd36d3ce0c446e683cf759745cd326e6efb9c` wired it into Server CI.
- GitHub Server CI runs #147 and #148 completed successfully. Run #148's build-server job passed all 18 steps, including Kotlin compile/package, migration fixture application, two-account RLS smoke test and the new cross-layer media contract guard.
- The guard checks that Android, Ktor upload init/completion, migration SQL and sample environment configuration consistently enforce the currently deployed 100 MiB private-media limit and bucket names.
- Live read-only inspection reconfirmed both buckets are private with 100 MiB limits and the reviewed MIME allowlist. Owner-folder Storage policies were inspected; no public read policy was found.
- This remains CI/source consistency evidence, not live upload E2E or public server deployment. Android still uses direct Supabase Storage upload; Ktor signed-upload routes are not yet wired into Android.


## Current verification correction — 2026-12-28 (CI #282)
- Current main branch now contains exact migration sources 010–015; older statements above saying these files are missing are historical and superseded. The live migration ledger has matching names for 010–015.
- Read-only live catalog checks verified the final effects of 010–015: caller identity helper remains SECURITY INVOKER with anon execution revoked; owner-scoped Storage policies are present; all public foreign-key columns are indexed; legacy media bucket remains private; temporary reaction constraint/index were removed by migration 015.
- Server CI #282 completed successfully, including Kotlin compile/package, notification and creator analytics route-contract guard, migration source integrity, PostgreSQL migration fixture, two-account RLS smoke test, private cloud security baseline, RLS coverage and Compose syntax.
- Notifications GET/PATCH and Creator Analytics GET routes now exist in server source. Live notification RLS restricts reads and updates to the owner's rows; only `read_at` is updateable by authenticated users. These routes have not been exercised with live Auth users.
- `creator_daily_metrics` currently contains zero rows and has no population triggers; the aggregation pipeline is still missing. `notifications` has no event-generation trigger; notification generation/delivery is still missing.
- Live migration ledger currently contains 21 entries through 019. Migration 020 exists in Git but is not applied live. It restores a SECURITY DEFINER public identity helper; do not deploy until its full security implications and policy dependency are reviewed.
- No live database changes, test-user creation, API deployment, or Storage E2E was performed.


## Live backend security batch — 2026-12-28 (migrations 020–021)
- Live Supabase migration 020 applied after reviewing exact SQL. `public.rticpz_current_user_id()` is SECURITY DEFINER, SQL/STABLE, fixed search_path `pg_catalog, public`, no args, and returns only the active internal user UUID mapped to `auth.uid()`; anon context resolves to NULL. EXECUTE is revoked from PUBLIC then granted narrowly to anon/authenticated so public-content RLS policies can call it.
- Live migration 021 applied. Verified media-event aggregation trigger and comment/reaction notification trigger (attached to comments and reactions), SECURITY DEFINER functions in private schema, direct function EXECUTE disabled for anon/authenticated, private schema USAGE denied to both, and validated watch_seconds range constraint.
- Read-only live checks confirm RLS enabled on comments, creator_daily_metrics, media, media_events, notifications, profiles, reactions, user_sessions and users. No fake rows were inserted.
- Live Auth user count is zero and notifications table has zero rows; real signup/login and two-account tests cannot yet be executed without real test accounts. This is a test limitation, not evidence flows pass.
- GitHub Server CI #292 (run 52178175761) passed migration fixture, migration-source integrity, least-privilege grant checks, anonymous public-content identity/RLS check, two-account RLS smoke test, media event/notification contracts, RLS coverage and Compose syntax. CI fixture success does not substitute for live Auth/Storage E2E.
- Remaining server blockers: no API deployment or live API endpoint tests; owner-only signup/email verification/login/profile bootstrap/upload/list/storage isolation E2E; API signed upload integration with Android; media scanning/transcoding/thumbnails/playback; public feed/publish/notifications; refresh-token rotation/session revocation, rate limiting, moderation, monitoring/backup/restore and production security review. No public launch readiness claim.


## Live verification refresh (2026-12-28)
Read-only verification was performed against the connected Supabase project `yoetvqnwgyzrbmhrsuen`:
- Project status: `ACTIVE_HEALTHY`; PostgreSQL 17.12; region `ap-southeast-2`.
- Migration ledger: 23 entries are currently visible. It includes the live migration names for 010–015, but their exact SQL source files are still absent from the repository; do not recreate or replay guessed SQL.
- Current later ledger entries include the safe identity-helper restoration, media event/metrics/notification migration, and moving the RLS helper out of the exposed public RPC schema.
- Read-only table counts: Auth users 0; app users 0; media 0; comments 0; profiles 0; user settings 0; creator metric rows 0; notifications 0.
- All public application tables returned by the live table inventory have RLS enabled; a separate catalog query found 0 public tables without RLS.
- Both `rticpz-media` and `rticpz-private-media` exist, are private, have a 100 MiB limit, and use the reviewed video/image/audio MIME allowlist.
- Supabase Edge Function inventory is empty. No Edge Functions are deployed.
- Supabase issues: no warning/critical finding was returned. Informational findings are the intentionally default-deny `public.user_sessions` table and unused-index notices (41 at this check).
- GitHub Server CI run #302 completed successfully after the earlier #301 failure. Android Build #406 completed successfully. These are CI results, not live account/media E2E tests.
- Railway deployment is not verified. Android cloud settings still have an empty RTICPZ API base URL by default; the real API must be deployed and its HTTPS origin configured before API-backed upload/feed can work.
- No database writes, migrations, account creation, or storage mutations were performed during this verification.

The live project is healthy and its private storage baseline is present, but the project currently contains no users or content. Account lifecycle, two-account isolation, media upload/publish/playback, feed delivery, metrics generation, and production deployment remain unverified or incomplete.


## Resume checkpoint refresh — 2026-12-31 (live read-only audit)
- Resume code: `RTICPZ-REAL-SERVER-241`. No migrations, test-user creation, media uploads, or destructive server changes were made.
- Live catalog SQL returned 27 public base tables; every one has PostgreSQL RLS enabled. A separate live `pg_policies` query returned 47 public policies.
- Android Build workflow #408 (run 52378850195, commit c1cbe4a52d02a72846ca1ae0a95ab2c52d7533c8) has a successful job. Steps passed: source/manifest security baseline, private playback contract, Android lint/unit tests, dependency graph, APK assembly, archive/payload verification, APK signature verification, and artifact upload.
- Build #408 is a **debug/test APK** per app Gradle config (`.test` application suffix and `-test` version suffix). This is not a production release or proof of Play Protect clearance/device install.
- Current server README and prior status audits confirm Ktor is source/CI tested but has no verified public HTTPS deployment/API base URL; API-mediated Android upload fails closed while the URL is blank. Live Auth has no test users; real signup/login, two-account isolation, upload/list/playback/publish E2E remain unverified.
- Live audit scope completed in this resume session: repository/backend status review; Android client review; workflow definition review; workflow run/job verification; live table/RLS inventory; live policy count; no-write/no-migration safety check.
- Release gates remain: public API hosting/deployment; account lifecycle and recovery/session hardening; live two-account Auth/RLS/Storage E2E; upload completion and playback; publishing/feed/social routes end-to-end; media scanning/processing/transcoding/thumbnails; event/notification/creator metrics generation; moderation/report/appeal/admin operations; rate limiting/abuse prevention; backup/restore and deletion/export; device install/accessibility/feature QA; signed release APK and Play Protect observation; independent security/legal review.
- Percentages are intentionally not stated as measured completion figures here: the current master gap register spans many screens/features, and a passing CI build or healthy database cannot quantify app-wide functional completion. Use the feature-by-feature gap register plus real device/E2E evidence before assigning a defensible percentage.
