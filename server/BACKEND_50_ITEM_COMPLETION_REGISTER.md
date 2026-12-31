# RTICPZ Backend 50-Item Completion Register

Scope: database, Supabase Auth, Storage, backend APIs, server-side workflows and verification only.
Rule: a task is complete only with source change plus an appropriate automated or live test. CI fixture success is not proof of production Auth or Storage E2E.

## Batch A — 50 tracked backend tasks

### Migration integrity and database (1–10)
1. Recover exact live migration source 010 — COMPLETE
2. Recover exact live migration source 011 — COMPLETE
3. Recover exact live migration source 012 — COMPLETE
4. Recover exact live migration source 013 — COMPLETE
5. Recover exact live migration source 014 — COMPLETE
6. Recover exact live migration source 015 — COMPLETE
7. Reconcile live migration 017 name/version collision with repository migration 017 — COMPLETE (misnumbered duplicate removed; canonical live 017 source retained)
8. Add migration-ledger drift detection to CI — OPEN
9. Add schema snapshot comparison for production vs Git migrations — OPEN
10. Verify foreign-key/index coverage and query plans — PARTIAL (live read-only catalog audit found supporting indexes for every public-schema foreign key; query-plan review remains pending)

### Auth and account lifecycle (11–20)
11. Verify Auth signup trigger with real disposable account — BLOCKED: no test account
12. Verify email confirmation state synchronization — OPEN
13. Verify login and session persistence — OPEN
14. Verify logout and refresh-token rotation — OPEN
15. Implement/verify server-side session revocation — OPEN
16. Verify password recovery flow — OPEN
17. Verify account deletion lifecycle — OPEN
18. Implement account data export — OPEN
19. Add Auth rate limits and abuse controls — OPEN
20. Verify profile/settings bootstrap idempotency — OPEN

### Private media pipeline (21–30)
21. Test authenticated object upload with owner A — OPEN
22. Test owner A can read own private object — OPEN
23. Test owner B cannot read owner A object — OPEN
24. Test owner A can delete own object — OPEN
25. Test owner B cannot delete owner A object — OPEN
26. Verify storage MIME and file-size enforcement — PARTIAL (live private-bucket MIME allowlist and 100 MiB caps verified read-only; cross-layer CI guard passes; Android HEIC/HEIF signature validation added in commit 7144f6d; Android Build #362 and server CI #151 pending at last check; live upload-size E2E pending)
27. Verify metadata insert is atomic/recoverable after upload — OPEN
28. Add orphan-object cleanup job — OPEN
29. Add media scan/moderation processing — OPEN
30. Add transcoding, thumbnail and streaming pipeline — OPEN

### Core social APIs (31–40)
31. Implement authenticated media create/update API — PARTIAL (authenticated signed-upload initialization and completion routes exist; general media update API pending)
32. Implement publish/unpublish workflow — OPEN
33. Implement visibility-aware feed query and pagination — PARTIAL (bounded deterministic pagination exists; full visibility-aware public feed validation pending)
34. Implement media search and filtering — OPEN
35. Implement comment create/read/update/delete APIs — PARTIAL (create/read/delete routes exist with validation/pagination; update route and live two-account E2E pending)
36. Implement Like/reaction API with idempotency — PARTIAL (BOOM/BOOMER reaction endpoints and DB uniqueness safeguards exist; Like semantics/count consistency/live E2E pending)
37. Implement BOOM/BOOMER API and count consistency — PARTIAL (authenticated set/remove endpoint exists; verified count aggregation and live E2E pending)
38. Implement Connect/Disconnect API and block checks — PARTIAL (authenticated connect/disconnect endpoints exist; block/privacy enforcement and live E2E pending)
39. Implement notification generation/read APIs — PARTIAL (authenticated read and owner-scoped read-state API exist; event generation/delivery and live Auth E2E pending)
40. Implement creator metrics aggregation and query API — PARTIAL (authenticated owner-scoped query API exists; live aggregation pipeline is absent and metrics table currently has zero rows)

### Trust, operations and release gates (41–50)
41. Implement report intake and case lifecycle — PARTIAL (authenticated media-report intake route exists; moderation case lifecycle pending)
42. Implement role-checked moderation actions — OPEN
43. Implement appeal workflow — OPEN
44. Add immutable admin audit events for sensitive operations — OPEN
45. Add admin role grant/revoke controls — OPEN
46. Add push notification delivery worker — OPEN
47. Add server health/readiness/metrics endpoints — PARTIAL (live/readiness routes exist in source; metrics and public deployment/health verification pending)
48. Add backup/restore and recovery drill — OPEN
49. Run two-account live end-to-end security suite — OPEN
50. Complete backend security review and production readiness sign-off — OPEN

## Evidence recorded
- GitHub Server CI run #105 completed successfully: Gradle server build, migration fixture application, least-privilege column grant checks, two-account RLS smoke test, private-cloud baseline checks and Compose syntax.
- This CI run uses a minimal PostgreSQL/Supabase fixture. It is not a live Supabase Auth/Storage end-to-end test.
- The live Supabase project currently has zero Auth users; no disposable test user was created.
- Supabase Edge Function listing returned an empty list. No Edge Functions are currently deployed.
- All 27 public tables have RLS enabled; keep session/token material server-only.
- Live migrations 010–015 are missing from the repository. Never invent their contents or replay guessed migrations.


## Updated verification ledger (2026-12-26)
- GitHub Server CI runs #123–#131 are visible as completed successes for runs #123, #124, #125, #126, #127, #128, #129, #130 and #131; runs #120–#122 and #113 failed during earlier iterations. Latest run #131 is tied to commit 41198effaee9e626a0197151e648ea38123eb167.
- Recent server source work includes authenticated signed-upload initialization/completion, storage metadata finalization only after object verification, upload-rights CI contract assertions, server-only refresh-token storage checks, comment delete, bounded deterministic feed/comment pagination, and Supabase gateway environment wiring. These CI successes remain fixture-based and do not prove live Auth/Storage E2E.
- The live migration ledger currently reports 22 entries. Repository server migration files include canonical sources 001–009 and 016–019; exact source for live 010–015 is still absent. The duplicate/misnumbered 017 source was removed and the canonical 017 safe-read-policy source is retained; do not replay migration history to repair source drift.
- Live project remains ACTIVE_HEALTHY. Security checks currently show no warning-or-critical findings; informational findings include intentionally fail-closed public.user_sessions and unused-index notices. No Edge Functions are deployed.
- Auth users remain zero, so signup/login/session lifecycle and cross-account live storage tests are still unverified.


## Additional verification (2026-12-26, follow-up)
- Added `server/scripts/check_migration_sources.py` and wired it into Server CI. It verifies the 13 canonical checked-in migration files, rejects duplicate three-digit prefixes, checks CI applies each checked-in file, and explicitly preserves the unrecovered 010–015 gap without inventing SQL or replaying live history.
- The migration-source guard and workflow changes were committed as `4c671d7f9031c98f0c5990643fb7534895b848eb` and `46eb214cbe009aa67a815c37acc743da2301d473`; CI runs #133 and #134 were still in progress at last check, so the new guard is not yet marked verified.
- Live read-only catalog audit: all 27 public tables have RLS enabled; every public-schema foreign key has a supporting index. No database changes were made. Query-plan review is still open.


## Bounded API payload batch (2026-12-26)
- Added a 16 KiB maximum request-body reader to all seven authenticated JSON write/report routes. Oversized or incomplete bodies are rejected with HTTP 413 before JSON parsing.
- Replaced the Supabase gateway's unbounded response-body read with a 12 KiB bounded read to cap per-request memory use.
- Source commit: `c2d08897a019b0521eee1c0a90472277dcd6b0dc`.
- GitHub Actions run #137 was queued immediately after commit; Kotlin compile and workflow validation are pending. Do not mark this batch CI-verified until the run completes successfully.
- This change is source-side hardening only; it does not deploy the Ktor API or change live Supabase data.


## CI FK-index assertion correction (2026-12-26)
- Investigated run #136 failure from its job log: the new FK-index check used a PostgreSQL array cast/slice comparison that did not correctly account for index catalog key representation and reported a false missing-index result in the disposable CI database.
- Replaced it with an explicit leading-key comparison using `indnkeyatts` and `generate_subscripts(con.conkey, 1)`; no live database was changed.
- Workflow correction commit: `42d5d0e82779955c923263d1226624b66875a14a`. New CI run is pending; do not treat the gate as passed until rerun succeeds.


## Media contract CI verification (2026-12-26)
- Added a static cross-layer guard covering Android upload size checks, Ktor init/completion limits, private bucket IDs, both bucket migrations, and the example environment configuration.
- Wired the guard into Server CI. Workflow run #148 completed successfully; its build-server job passed all 18 steps, including Kotlin build, migration fixture application, two-account RLS smoke test, media contract guard and Compose validation.
- Run #147 (guard source commit) and #148 (workflow integration) both completed successfully.
- This confirms source/fixture consistency only. It does not prove a live file upload, Android-to-Ktor integration, API production deployment, malware scanning, media processing or playback.
- Live read-only inspection reconfirmed both RTICPZ buckets are private, each has a 100 MiB size cap and the reviewed video/image/audio MIME allowlist. Owner-folder Storage policies remain in place.
- The Android app currently uses direct authenticated Supabase Storage upload; Ktor signed-upload routes exist but are not yet integrated into the Android upload flow.


## Live verification batch B (2026-12-28)
- Connected directly to Supabase project `yoetvqnwgyzrbmhrsuen`: status ACTIVE_HEALTHY, PostgreSQL 17.12; read-only queries completed.
- Reconfirmed live migration ledger entries 010–019 (010–015 still have no checked-in source; do not fabricate or replay).
- Live catalog: 27/27 public tables have RLS enabled.
- `public.media`: RLS enabled with four policies. Insert requires authenticated owner identity, private visibility and `rights_confirmed=true`; visible reads exclude deleted media and public reads require processing_status=ready and visibility=public; update/delete are owner-bound.
- `public.profiles`: RLS enabled with self-insert/update and public-or-self read policies.
- `public.user_sessions`: RLS enabled, zero client policies; confirmed fail-closed and must remain server-managed, not exposed to app clients.
- Both `rticpz-media` and `rticpz-private-media` are private, set to 100 MiB, and have the same reviewed video/photo/audio MIME allowlist.
- Live Auth user count is 0; no signup/login, owner-vs-other-owner Storage E2E test can be honestly marked passed.
- No public-schema triggers were returned by the current catalog query. Auth-related functions exist, but trigger execution still requires disposable Auth-user testing.
- GitHub Server CI #224 on PR #5 completed successfully. It validates compile/package, source contracts, migration integrity and fixture-based tests only.
- PR #5 (private owner playback) is still OPEN/DRAFT and not merged into main; endpoint is not deployed. It is private owner preview only, not public playback or publishing.
- No live publish/playback/upload test, API deployment, Android device install, or production APK was performed in this batch.
- Batch outcome: live database and Storage configuration checks verified; major blockers remain migration-source recovery (010–015), Auth test account/E2E, API deployment and public publish/playback validation. No live schema or policy was changed.


## Verification batch C — 2026-12-28
This pass refreshed the live migration ledger, schema catalog, security advisor, Edge Function inventory and latest GitHub Actions state before continuing the 50-task backend register.

- Confirmed migration ledger has 22 entries, including exact live names 010–015 and additive 016–019; source SQL 010–015 remains unrecovered in Git.
- Confirmed live project ACTIVE_HEALTHY / PostgreSQL 17.12.
- Supabase security, performance and health checks report complete; only informational findings surfaced: `user_sessions` RLS/no-client-policy (expected server-only session table) and 41 unused-index notices. No indexes were dropped; low usage on a new project is not proof they are safe to remove.
- Confirmed Edge Function inventory is empty. Do not imply any Supabase Edge API is deployed.
- Confirmed 27 public tables are RLS-enabled; catalog details for `media`, `profiles`, and `user_sessions` were checked in prior live pass.
- Latest main-branch Server CI run #225 (commit `abc50ec2581f485020b4667e80e5cb74482af71a`) was still `in_progress` at time of check. Previous PR #5 CI #224 was successful but draft PR remains unmerged.
- No live database mutation, Auth account creation, Storage object upload, API deployment, APK build/install, or public media enablement performed in this pass.
- Batch result: refreshed 50-task register evidence; no task marked complete solely from a static source check or fixture CI.

## Batch D — owner media metadata edit API (2026-12-28)
- Added `PATCH /v1/media/{mediaId}` to Ktor server. It requires a validated Supabase bearer identity and constrains PostgREST update by media UUID, mapped owner UUID, and `deleted_at IS NULL`.
- Allowlisted mutable fields only: title, description, category, tags, language, comments_enabled, sharing_enabled. Rejects unknown keys and validates text bounds, tag count/length, and boolean types.
- Does not permit changing owner, Storage key, media type, visibility/publish state, processing status, rights confirmation, or deleted state through this endpoint.
- Added OpenAPI request/response contract and Server CI source-contract assertions.
- Source commits: API `35d3ba49c9ab208c3d7a63fe5e8d223569c81108`; OpenAPI `baf51798c034aeafd4d6cc80a92c3541d7874c31`; CI contract `d2e14907920dcb54eb7c6f817611021df6b2577b`.
- Validation status: static source and API-contract changes committed. GitHub Server CI run triggered by the final workflow change must pass before marking implementation tested. No live API deployment or owner/non-owner Auth E2E has been performed.

## Batch E — publish gate and feed visibility (2026-12-28)
- Added authenticated `POST /v1/media/{mediaId}/publish`: validates UUID, bounded JSON body, explicit `rights_confirmed=true`, owner ID, undeleted record, ready processing status, allowed media MIME, and a non-empty Storage key before changing visibility to public and setting published timestamp.
- Publish update is re-filtered by owner, undeleted, ready and rights-confirmed predicates; empty result returns a conflict rather than claiming published.
- Corrected PostgREST query parameter formatting after source review (removed accidental whitespace before `id` filter).
- Public feed query requires `visibility=public`, `processing_status=ready`, `deleted_at IS NULL`, and deliberately omits raw Storage key.
- OpenAPI publish contract added; CI source-contract checks added for publish gates and feed privacy.
- Commits: route `cec06edc6c6e1149483862ae910d72e64b6a0bf6`; query fix `c33a9ec1fbf3c5324b8c951cd3eac47a5578a1d6`; OpenAPI `f40b2dc337e708fe81377feb88d7fa698bc4197b`; CI checks `5bdc13165627992879456659d6bb17d4e9ed6a50`.
- Not yet verified by completed CI or live Auth tests. Note: publish route currently accepts existing `processing_status=ready` and rights confirmation, but actual transcoding/moderation/age-content pipeline is not implemented/validated here. No live API deployment or public publication occurred.

### CI failure triage — Batch E
- Server CI #229 failed only at newly added source-contract assertion; Gradle compile/package succeeded. Root cause: assertion expected exact `gateway.request(...)` source text but route builds request within a lambda and query string is split from the call. Updated assertion to test the owner/deleted filters as route-level contract instead.
- Publish CI runs #231/#232 also failed before later DB fixture steps; the job log review is pending for the exact failing step. These endpoints are NOT considered CI verified.
- Fix commit for #229 assertion: `55f99d791c03dbd5d3c69e6946c5f4374c79a609`; run #236 queued at the last check.
- Further caution: API routes are source commits on main, but no release tag/deployment and no live Supabase integration tests. Do not call them production-ready.

## Batch F — CI assertion fixes / verification status (2026-12-28)
- Checked Server CI #234/#235/#237 job steps: Kotlin server compile/package succeeded; new owner-media-update source contract check failed and skipped remaining test steps.
- Found the check incorrectly scoped its source slice through the next report route (capturing neighboring route code) and checked generic words `visibility`, `storage_key`, `owner_id` rather than actual payload mutation calls. Updated check to end at report endpoint and reject only `payload.put("visibility")`, `payload.put("processing_status")`, `payload.put("storage_key")`, `payload.put("owner_id")`.
- CI assertion correction commit `a1503fab3c9d46c16b4e8c6e0487ca381330ca0e`; run #239 queued. Runs #238 and #236 remain in progress/failed respectively at latest observation.
- This batch did not deploy API or touch live DB/Auth/Storage. Publish and metadata API remain pending full CI success and two-account live integration testing.

## Batch G — unpublish workflow (2026-12-28)
- Added authenticated `POST /v1/media/{mediaId}/unpublish`; validates UUID and bounded empty JSON request, updates only caller-owned, non-deleted media to private visibility, clears published timestamp, and returns not-found if owner-scoped update matched no row.
- Added OpenAPI endpoint contract and Server CI source check for owner/deleted guard, private visibility reset and no ownership/object-key mutation.
- Commits: route `da8c37e71e57d3fe4965ca19be5ad57bb8180225`; OpenAPI `90d2916dd60180405294c0c69055f014a228734c`; CI `296b44a8aabd7460ff3e5d966517f172017e46dc`.
- CI run triggered by last commit not yet completed; route not deployed; no live Auth test.

## Batch H — signed private playback API (2026-12-28)
- Added authenticated `GET /v1/media/{mediaId}/playback` for owner-only playback of ready private media.
- API verifies media UUID, owner mapping, record is not deleted, processing status ready, nonempty Storage key, and Storage key begins with caller's Auth UUID path segment; rejects traversal/backslash/absolute paths.
- Requests a 300-second signed URL from the private `rticpz-private-media` bucket using caller's bearer token, validates the signed URL path and builds project HTTPS URL; returns media ID, MIME type, playback URL and expiration. No service-role key used.
- Added OpenAPI schema and CI source-contract checks.
- Commits: endpoint `79e1afe2c503b6b9ba377b65cd0943a7f3994bab`; OpenAPI `00c390bf0030d90f34be4d9c377101be51e6bc56`; CI `53682e4944866a55608421aaf281789e51ad5853`.
- Caveat: route source has not yet passed completed CI; no real Auth user, signed URL fetch, playback, API deployment, or Android player integration tested. Public playback/CDN remains unimplemented.

## Batch I — playback CI triage (2026-12-28)
- Playback endpoint compile/package succeeded in Server CI #245, but CI stopped at pre-existing unpublish source assertion; no playback contract was evaluated in that run.
- Follow-up run #247 also compiled/package successfully and failed at the unpublish assertion. Root cause found: check searched generic `storage_key` / `owner_id` strings instead of detecting payload writes. Updated to assert no `put("storage_key")` / `put("owner_id")` mutation.
- Fix commit `ae3a520d5c19f6ba85568db5c988654fa038efe1`, CI #249 queued; full playback CI result pending.
- Playback endpoint remains undeployed and untested with real Auth user and private object. Supabase Auth user count currently 0.

## Batch K — playback URL validation CI repair (2026-12-28)
- Latest Server CI #252: server compile/package and upload, metadata update, publish, feed, unpublish and playback route checks all passed; only URL-helper source check failed.
- CI assertion expected Kotlin backslash literal escaping that differed from source. Simplified helper to check `relative.contains(92.toChar())` and aligned CI contract assertion to exact source. This preserves explicit backslash rejection without fragile escaping.
- Fix commits: server `df68948ea5928137a16d2972409d20cd44d0d880`; CI `3280dfb3415ce3605b2e1f396123668516127d52`. New run #255 triggered; awaiting result.
- Live Supabase Auth user count checked again: 0. Real Auth/Storage E2E still blocked until a test user and uploaded private object exist; do not create or publish test data without authorization.

## Batch L — cross-layer playback owner ID correction (2026-12-28)
- Code review compared live `media.owner_id` schema to Auth/storage path: media owner is the app's internal `public.users.id`, while private Storage object path is based on Supabase Auth UUID.
- Playback route previously used one `uid` for both and would likely reject valid owner's media or query the wrong owner. Updated it to use `authenticatedIdentity`, filter DB media by `identity.internalId`, and check Storage key prefix against `identity.authUserId`.
- Added CI source contract specifically to protect the distinction.
- Commits: route `50cab2484309246fb4aec30feddd110c366fabf8`; CI `312f684eb5716f63fc8f5d5ec1ec045f503a8a38`.
- This is a code-review correction, not a live test; new CI run pending. No Auth users exist yet, so owner A/B object access still needs live E2E.

## Batch L — verification update
- Server CI #256 passed end-to-end: Gradle clean build/installDist; private upload contract; metadata update; publish; feed visibility; unpublish; signed playback; URL helper; migration-source integrity; Android/API/Storage media contract; fixture migrations; least-privilege grants; two-account RLS smoke test; core tables/RLS/FK indexes and Compose syntax.
- Playback owner-ID correction and its new CI assertion are committed as route #257 and check #258; run #258 is currently in progress, so do not mark that newest correction as passed until its run completes.
- Live Supabase still has 0 Auth users. CI two-account test is fixture-based, not real Auth/Storage. API has not been deployed; upload/processing/moderation/transcoding and real playback E2E remain release blockers.

## Batch M — Android private playback integration
- Connected private cloud media cards to RTICPZ Server `GET /v1/media/{mediaId}/playback` endpoint. Android sends Supabase publishable key and current bearer token; API performs owner/auth identity checks and returns signed playback URL.
- Android validates HTTPS, configured Supabase host, no userinfo/port/fragment and 1–300 second expiry before opening native external player intent. Added Android CI source-contract check.
- Commits: Android `15bef7b546dd38dc82bfdfa4b7202e9284eb3b99`; workflow `e71b52e221b98c546af429026cf643fe3474432e`.
- Build/lint/Android CI run pending. Server API currently source-only and not deployed; feature cannot work on-device until API host is deployed/configured. No real media playback E2E yet.


## Current verification correction — 2026-12-28 (after CI #282)
- The exact canonical migration sources 010–015 are now present on main at `server/db/migrations/010_...sql` through `015_...sql`; this supersedes earlier stale notes that these sources were missing. Live migration ledger entries 010–015 have matching migration names.
- Read-only live checks matched the intended final effects: migration 010 function is SECURITY INVOKER, anon execute is false and authenticated execute is true; migration 011 owner-scoped Storage policies are present; migration 012 has zero uncovered public foreign-key columns; migration 013 keeps legacy bucket private; migration 015 final state has removed the temporary reaction constraint/index.
- Migration-source guard passed in Server CI #282. No live schema changes were made.
- Authenticated notifications GET/PATCH and creator analytics GET routes are present; Server CI #282 passed compile and route-contract checks. Live notifications policies are owner-scoped and permit only `read_at` column update. This is API/fixture evidence, not live Auth request testing.
- `creator_daily_metrics` currently has zero rows and no population triggers; metrics aggregation remains unimplemented. `notifications` has no event-generation trigger; generation/delivery remains unimplemented.
- Live migration ledger contains 21 entries through migration 019; migration 020 is checked into Git but is not applied live. Do not apply it until its SECURITY DEFINER function and policy dependencies receive a complete security review.
- No live database mutation or API deployment was performed.


## Backend deployment-readiness audit — 50-point checklist (2026-12-28)

This is an audit register, not a claim that all 50 implementation tasks are complete. Statuses below reflect evidence from GitHub source/CI and live Supabase inspection. No mock rows, test Auth accounts, or media objects were created.

### Verified in source/live metadata/CI
1. Live Supabase project reports ACTIVE_HEALTHY.
2. Live project URL resolves to RTICPZ project.
3. Live migration ledger includes canonical 001–021.
4. Migration 020 identity helper exists live.
5. Migration 021 media event metrics trigger exists live.
6. Migration 021 comment notification trigger exists live.
7. Migration 021 reaction notification trigger exists live.
8. Metrics trigger function is in private schema.
9. Notification trigger function is in private schema.
10. Private schema USAGE is revoked from anon.
11. Private schema USAGE is revoked from authenticated.
12. Trigger function EXECUTE is revoked from anon/authenticated.
13. Media event watch_seconds range constraint is validated.
14. Authenticated media-event insert grant is column-limited.
15. RLS enabled on comments.
16. RLS enabled on creator_daily_metrics.
17. RLS enabled on media.
18. RLS enabled on media_events.
19. RLS enabled on notifications.
20. RLS enabled on profiles.
21. RLS enabled on reactions.
22. RLS enabled on user_sessions.
23. RLS enabled on users.
24. Private Storage buckets were previously audited as non-public.
25. Owner-folder Storage policies were previously reviewed.
26. Upload request contract has source-level bounds.
27. Signed upload URL path/bucket validation exists in Android source.
28. Signed upload initialization route exists in server source.
29. Upload completion route exists in server source.
30. Completion source verifies object existence before metadata creation.
31. Media publishing route contract exists in source/CI.
32. Feed visibility contract exists in source/CI.
33. Owner-only unpublish contract exists in source/CI.
34. Signed playback contract exists in source/CI.
35. Playback auth UUID vs internal UUID distinction has a source correction.
36. Comment deletion endpoint contract exists in source/CI.
37. Notifications GET/PATCH endpoint contracts exist in source/CI.
38. Creator analytics GET endpoint contract exists in source/CI.
39. Server CI #292 completed successfully.
40. CI #292 included Kotlin compile/package.
41. CI #292 included canonical migration fixture.
42. CI #292 included migration source integrity checks.
43. CI #292 included least-privilege grant checks.
44. CI #292 included two-account fixture RLS smoke test.
45. CI #292 included migration 021 metrics/notification behavior checks.
46. CI #292 included private cloud security baseline checks.
47. CI #292 included core table/RLS/FK index coverage.
48. CI #292 included Compose syntax check.
49. README deployment limitation updated and reread from GitHub.
50. No fake user/media/test records were inserted in this audit.

### Remaining live deployment and E2E gates (not passed)
- Resolve the SECURITY DEFINER/RPC advisor warning with a least-exposure design that preserves intended RLS behavior; do not simply revoke permissions if public-content policies depend on the helper.
- Check CI #293 and #294 final conclusions.
- Deploy Ktor API to a real HTTPS host and verify health/readiness endpoints externally.
- Configure production secrets outside Git and mobile client; verify no service-role/database/JWT secret leakage.
- Perform real signup/email verification/login with an owner-approved test account.
- Test profile bootstrap, refresh/revocation and logout.
- Create a second real account only with user approval; test cross-account RLS isolation.
- Exercise signed upload, completion, media listing, publish, feed visibility, private playback and Storage owner isolation against live Supabase.
- Test event tracking, metrics aggregation and notification generation end-to-end.
- Add/review rate limiting, moderation/abuse protection, monitoring, backups/restore drill, deletion/export and independent security review.
- Keep public launch, monetization and broad distribution blocked until the above release gates pass.

## Security warning remediation — migration 022 proposal (2026-12-28)
- Supabase Advisor #0028/#0029 confirmed the public identity-helper SECURITY DEFINER RPC is callable by anon and authenticated; ACL query confirmed EXECUTE=true.
- Read-only policy inventory confirmed 30+ caller-identity RLS policies depend on this helper, so simply revoking EXECUTE or switching to INVOKER would break intended identity lookup under current grants.
- Added canonical migration 022 to move the function into the private schema (preserving policy dependencies through ALTER FUNCTION SET SCHEMA), explicitly grant private schema USAGE and helper EXECUTE to anon/authenticated for RLS policy evaluation, and keep PUBLIC revoked. The exposed public schema no longer offers the helper as an RPC endpoint.
- Added migration 022 to CI fixture order and a contract test requiring helper absent from public, present in private, correct private-schema usage/function grants, PUBLIC no execute, and successful anon-role null-safe invocation.
- Migration commit: 36b949806e443319d3b47685b08725b72e982527. CI workflow commit: 834d23301960e1609483ce07cf19d826865df534
- Source-only proposal. Do NOT apply to live Supabase until CI fixture passes and live migration can be applied then re-audited. Existing live Advisor warnings remain until safe application and advisor recheck.


## Live verification refresh (2026-12-28)
- Read-only Supabase project check: `ACTIVE_HEALTHY`, PostgreSQL 17.12, region `ap-southeast-2`.
- Live migration ledger now returns 23 entries. Live 010–015 migration names are present in the ledger, but exact SQL sources remain missing from Git; preserve the gap and do not invent/replay them.
- Live row counts: Auth users 0; app users 0; media 0; comments 0; profiles 0; user_settings 0; creator_daily_metrics 0; notifications 0.
- Live RLS audit: 0 public tables without RLS.
- Both RTICPZ media buckets are private with 100 MiB limits and the reviewed MIME allowlist.
- Edge Functions: 0 deployed.
- Supabase issue scan: no warning/critical findings; informational default-deny on user_sessions is intentional; 41 unused-index notices were returned.
- Server CI #302: success. Android Build #406: success. Neither proves live signup/login, cross-account privacy, upload/publish/playback, or Railway deployment.
- Railway API deployment remains unverified; the Android RTICPZ API base URL is blank until a deployed HTTPS origin is configured.
- This refresh was read-only. No production database, account, or storage data was changed.


## Resume checkpoint refresh — 2026-12-28 (after CI #304 / Android #406)
- Live Supabase migration listing and direct SQL count agree: 25 entries. The canonical Git migration directory contains 001–022, including `022_move_rls_identity_helper_out_of_public_rpc.sql`; earlier register notes claiming only 23 live entries or missing 010–015 are historical and superseded.
- Live project is ACTIVE_HEALTHY; 27 public tables are present and RLS-enabled; 47 public policies are present. Both `rticpz-media` and `rticpz-private-media` are private with a 100 MiB cap and reviewed MIME allowlist.
- Current Supabase Auth user count is 0. No live signup/login, email verification, refresh/revoke, or two-real-account isolation test can be claimed. Edge Functions: 0 deployed.
- GitHub Server CI #304 passed all listed steps, including Kotlin server build, API contract checks, canonical migrations 001–022 on disposable PostgreSQL fixture, least-privilege grants, two-account fixture RLS smoke test, RLS/FK-index coverage and Compose syntax.
- Android Build #406 passed manifest/source security checks, private-playback API source contract, lint, unit tests, dependency graph, APK build/archive checks and artifact upload. It remains a debug/test build; physical device install, Play Protect and real cloud E2E remain unverified.
- Android Cloud screen is linked from More and supports Supabase Auth/profile/settings/private media flows. Ktor API origin remains blank by default; API signed-upload, public feed and playback need a deployed HTTPS API host. No Railway deployment is verified.
- No production database mutation, account creation, or storage upload was performed during this refresh.


## Resume batch verification — 2026-12-31 (Server CI #307)
- GitHub Server CI run #307 (run ID 52971840086, commit b60e0f1fc7b1c79f20bcb4d551f378fff6dd517e) completed with conclusion SUCCESS; all 36 listed job steps passed.
- Verified steps include Kotlin compile/package, upload API contract, owner media update, publish/feed/unpublish, signed playback and identity mapping, playback URL validation, notifications/creator analytics contracts, media event/metrics/notification trigger checks, migration-source integrity, Android/API/Storage contract, canonical migration fixture, private-schema RLS helper, least-privilege grants, two-account fixture RLS smoke test, RLS coverage, FK-index coverage and Compose syntax.
- This run is source/CI fixture evidence only. It does not establish deployed public HTTPS API, live Supabase Auth user signup/login, real two-account isolation, actual Storage upload/playback, or Android device QA.
- Current live Auth user count remains 0 per latest audit; no live data, migration, account or Storage object was changed in this verification.
