# RTICPZ Backend 50-Item Completion Register

Scope: database, Supabase Auth, Storage, backend APIs, server-side workflows and verification only.
Rule: a task is complete only with source change plus an appropriate automated or live test. CI fixture success is not proof of production Auth or Storage E2E.

## Batch A — 50 tracked backend tasks

### Migration integrity and database (1–10)
1. Recover exact live migration source 010 — OPEN
2. Recover exact live migration source 011 — OPEN
3. Recover exact live migration source 012 — OPEN
4. Recover exact live migration source 013 — OPEN
5. Recover exact live migration source 014 — OPEN
6. Recover exact live migration source 015 — OPEN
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
39. Implement notification generation/read APIs — OPEN
40. Implement creator metrics aggregation and query API — OPEN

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


## Batch checkpoint — 2026-12-27
- Latest confirmed Android Build #52007255235 and Server CI #52007255250 both completed successfully for commit `e9403500229dfcbc60c30758f0746ef66cb5ed37`; the server run passed Kotlin compile/package, upload and owner-playback contracts, migration-source integrity, disposable migration fixture, least-privilege grants, two-account RLS isolation, private-cloud baseline, RLS coverage, FK-index check and Compose syntax.
- Draft PR #5 remains open/unmerged. Private owner preview is implemented in the branch only; it hands off to an external viewer and is not a public feed or embedded player.
- Live Supabase migration ledger was re-read and confirms 22 versions. Exact names of the six missing SQL source files are now recorded in `server/IMPLEMENTATION_STATUS.md`; old branch file `010_media_client_publish_guard.sql` is a different migration and is not a valid substitute.
- Read-only live catalog audit reviewed policies, indexes and three security functions. All 27 public tables have RLS enabled; no warning-or-higher Supabase Security/Performance/Health findings were returned in this check. Query-plan review and live two-account testing remain open.
- Route inventory confirms health/readiness, profile/settings, feed, upload init/complete, owner playback preview, reports, connect/disconnect, comments and reactions routes. Publish/unpublish, search, comment update, notifications, metrics and moderation runtime are not complete.
- Deployment audit: repository workflow has no deployment job; Docker Compose binds API and database to localhost for development. No production API deployment or live Auth users exist.
- No live database, Storage policy, or data mutations were performed.


## Batch checkpoint — 2026-12-27 (legacy upload path cleanup)
- Removed the unreferenced 5.3 KB `uploadPrivateMedia()` implementation from Android `CloudDataActivity.kt`; a full-file reference scan returned zero remaining references. The visible upload action still calls `uploadViaRticpzApi()`, which requires a configured real HTTPS API origin and fails closed when absent.
- This is a cleanup-only source change; no live Supabase or Storage data was changed. It does not make upload available until the Ktor API is deployed and configured.
- Server CI `52010594901` passed for the preceding source checkpoint. The validation runs for the cleanup commit `f24bb89466d16420a9db2aec77694405e49b6bcc` are still in progress: Android Build `52010760722` and Server CI `52010760696`. Do not mark this cleanup CI-verified until Android Build completes successfully.
- The earlier Android/Server runs `52010501237` and `52010594901` succeeded; the draft PR #5 remains unmerged.
- The 50-item task register remains honest: source/fixture checks are not live Auth/Storage E2E. Publish/unpublish, search, notifications, creator metrics, live two-account tests, production deployment, and exact live migration sources 010–015 remain open or blocked.
