# RTICPZ — 15 Chapter Work Batch 02

Work is isolated on branch rticpz-new-batch-12-chapters; the default main branch is unchanged.

## 15 chapters
1. Repository safety: work only on isolated branch; keep main intact.
2. Build baseline: latest recorded Android workflow passed lint, unit-test task, dependency graph, APK build and archive validation; verify each new commit separately.
3. Account privileges: migration 004 limits client access to users table columns and forbids client insert/delete.
4. Media publishing privilege: migration 005 makes uploads private/pending and prevents clients promoting content to public/ready.
5. Moderation boundary: trusted server processing should mark media ready/published; APK must not hold service-role credentials.
6. Private profile: owner-only Auth UID mapping path; live RLS tests pending.
7. Settings sync: account-owned preference row; online enforcement stays server-side.
8. Session storage: Android source uses EncryptedSharedPreferences and migrates legacy plain session preferences; physical device migration/key-loss tests pending.
9. Authentication UX: signup/login exists; verification, password reset and remote session revocation need verification before launch.
10. Private media upload: single request exists; progress, resumable retry, integrity and background recovery remain open.
11. Media processing: trusted transcoding/scanning not yet connected; public feed must exclude pending/rejected/failed media.
12. Draft and URI durability: draft persistence and URI grants exist; process restart/reboot/provider checks pending.
13. Editor honesty: trim export exists at source; crop, overlays, effects and audio mix are not rendered in export.
14. Settings honesty: active settings are a local subset; planned feature counts must not be advertised as live until routed to real screens/services.
15. Release gate: owner-only private testing; phone QA, owner Supabase migration, storage policy and cross-account RLS tests before release.

## Changes
- Added migration 005: only own-media private/pending upload; no client-set publication or deletion markers.
- Revoked broad media INSERT/UPDATE grants and granted only selected upload/edit columns.
- Moderation and publication fields remain server-controlled.

## Test status
- Change authored in isolated branch.
- SQL validation against Supabase/PostgreSQL pending.
- Migration application pending.
- Android CI on exact branch commit pending.
- Storage policy and cross-account RLS tests pending.
- Physical Android device QA pending.
- Signed release and public launch readiness not certified.
