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
7. Reconcile live migration 017 name/version collision with repository migration 017 — OPEN
8. Add migration-ledger drift detection to CI — OPEN
9. Add schema snapshot comparison for production vs Git migrations — OPEN
10. Verify foreign-key/index coverage and query plans — OPEN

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
26. Verify storage MIME and file-size enforcement — CI PASS; LIVE E2E OPEN
27. Verify metadata insert is atomic/recoverable after upload — OPEN
28. Add orphan-object cleanup job — OPEN
29. Add media scan/moderation processing — OPEN
30. Add transcoding, thumbnail and streaming pipeline — OPEN

### Core social APIs (31–40)
31. Implement authenticated media create/update API — OPEN
32. Implement publish/unpublish workflow — OPEN
33. Implement visibility-aware feed query and pagination — OPEN
34. Implement media search and filtering — OPEN
35. Implement comment create/read/update/delete APIs — OPEN
36. Implement Like/reaction API with idempotency — OPEN
37. Implement BOOM/BOOMER API and count consistency — OPEN
38. Implement Connect/Disconnect API and block checks — OPEN
39. Implement notification generation/read APIs — OPEN
40. Implement creator metrics aggregation and query API — OPEN

### Trust, operations and release gates (41–50)
41. Implement report intake and case lifecycle — OPEN
42. Implement role-checked moderation actions — OPEN
43. Implement appeal workflow — OPEN
44. Add immutable admin audit events for sensitive operations — OPEN
45. Add admin role grant/revoke controls — OPEN
46. Add push notification delivery worker — OPEN
47. Add server health/readiness/metrics endpoints — OPEN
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
