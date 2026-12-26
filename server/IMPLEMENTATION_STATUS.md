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


## Checkpoint refresh — 2026-12-27

- Latest observed GitHub runs on this branch: Android Build #52007255235 and Server CI #52007255250 completed successfully for commit `e9403500229dfcbc60c30758f0746ef66cb5ed37`. The preceding runs for commits `da684b494f02a5f331dbb996a10517ad7c1376d0` and `3bbe82a270df74769bc0e68d274632bcc2d7c9d0` also passed.
- Draft PR #5 remains open and unmerged. The owner-only playback URL endpoint and Android private preview action are present in the feature branch; Android hands off to an external viewer, not an embedded RTICPZ player.
- A fresh read-only Supabase migration-ledger query returned 22 entries. It confirms the exact live migration identities 010–015: `010_remove_definer_rpc_and_optimize_users_rls`, `011_align_private_storage_bucket_policies`, `012_index_uncovered_foreign_keys`, `013_constrain_legacy_media_bucket`, `014_secure_boom_boomer_reactions`, and `015_deduplicate_reaction_type_guard`. Their exact SQL files are still absent from the current canonical branch.
- Older branch `audit/cloud-only-cleanup-2026-12-24` contains a file named `010_media_client_publish_guard.sql`, but that is a different migration identity and cannot replace the live migration 010. It also contains a duplicate older `005_media_client_publish_guard.sql`; neither file is being replayed or renumbered.
- Supabase Security/Performance/Health checks returned no warning-or-higher issues in this read. The RLS inventory still shows the legacy preserved tables separately; do not confuse their policies with the canonical app tables.
- Deployment remains blocked: no production API service is deployed, the current Docker Compose file binds only to localhost for development, there are no live Auth users, and no live signup/upload/playback E2E evidence exists. Do not deploy with placeholder secrets from `.env.example`.
- No live schema, Storage bucket, policy, or data mutation was performed in this batch.
