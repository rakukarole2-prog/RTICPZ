# RTICPZ Resume Audit & 40-Item Completion Batch — 2026-12-26

## Verified live status (checked directly)
- Supabase project RTICPZ ref `yoetvqnwgyzrbmhrsuen` is `ACTIVE_HEALTHY`, region `ap-southeast-2`, PostgreSQL 17.
- Live migration history contains versions through `016_private_media_upload_rights_gate`, plus later owner-insert grant patches.
- Live public schema includes core server domains: users/auth linkage, sessions, profiles/settings, media, relationships, blocks, comments, reactions, events, reports, moderation actions, appeals, notifications, creator metrics, ad campaigns, eligibility, financial ledger, payouts, admin roles, audit log.
- Schema listing reports zero rows on the reviewed tables. This means schema presence is verified, but real-user end-to-end feature use is not.
- Supabase security linter flags six RLS-enabled tables without policies: `ad_campaigns`, `admin_roles`, `appeals`, `audit_log`, `moderation_actions`, `user_sessions`. These currently default-deny client access, but their intended server/admin workflows need carefully scoped privileged API handling; do not add broad client policies.
- GitHub main branch contains only migration source files 001–005. Live migrations 006–016 and later patches are not represented as matching repository SQL files, so clean reproducible deploy/drift audit is incomplete.
- Latest GitHub Server CI run #78 on main (commit `9dfe8c89b8ac96f5a4b24cae6e58cd64c72f4803`) completed successfully. CI success does not prove phone-level real login/upload/publish.

## 40-work batch — ordered release tasks
### Live DB / migration integrity
1. Export exact live migration SQL/history for 006–016 and owner-grant patches.
2. Add recovered SQL files to repo with canonical timestamp/name mapping.
3. Compare repo migrations vs live migration ledger.
4. Detect schema drift using generated schema snapshot.
5. Audit every public table for RLS enabled state.
6. Inventory all policies and policy predicates.
7. Review the six RLS-no-policy tables for intended service-only access.
8. Verify service-role credentials are never bundled in Android.
9. Check publishable key/config source for safe client use.
10. Check storage bucket name, privacy, file-size and MIME restrictions.
### Auth / identity
11. Test signup with email confirmation enabled.
12. Test login and invalid credentials behavior.
13. Test refresh-token rotation and expiry.
14. Test logout and server-side token/session revocation.
15. Test password reset request and link handling.
16. Test Auth user → RTICPZ internal user mapping.
17. Test profile bootstrap is idempotent.
18. Test username uniqueness and input validation.
19. Test account status gates (pending, active, limited, suspended).
20. Test deletion/export route and document any missing endpoint.
### Private media rights / upload
21. Verify rights declaration is mandatory in client flow.
22. Verify owner-only storage insert policy on live bucket.
23. Verify unauthorized upload denied by RLS/storage policy.
24. Verify allowed photo/video/audio MIME and size rules.
25. Test upload progress, interruption and retry behavior.
26. Verify metadata insert ties to authenticated owner.
27. Verify pending/unpublished media stays private.
28. Verify signed/controlled playback URL access.
29. Verify delete/unpublish behavior and object cleanup.
30. Verify public publishing is gated until rights/moderation requirements pass.
### Social / online behaviors
31. Test feed uses real media rows only (no demo/sample records).
32. Test search pagination and empty/error states.
33. Test comments/replies owner and visibility checks.
34. Test BOOM/BOOMER insert, duplicate guard and removal.
35. Test Connect/Disconnect idempotency and block exclusions.
36. Test report intake and reviewer-only case access.
37. Test moderation action and appeal persistence.
38. Test notifications are persisted and preferences honored.
### App / release gates
39. Run Android CI, lint, unit tests and APK signature/artifact verification after changes.
40. Require real-device login, private upload, read-own-media and unauthorized-access negative tests before calling the connected build complete.

## Truthful release status
Server schema and migration history are present and live project health is good. Real Android end-to-end user flows, policy negative tests, exact migration source parity, production moderation/admin endpoints, and phone testing remain unverified. Do not call the app production-ready or 100% complete yet.
