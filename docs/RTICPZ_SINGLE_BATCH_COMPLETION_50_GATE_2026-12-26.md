# RTICPZ Single-Batch Completion Pass — 2026-12-26

## Code changes committed
1. Android upload client now rejects unknown MIME types and allows only explicit common video/photo/audio types.
   Commit: `d0b91f91ce9ed4f02a5938a9ee967f65d583c100`
2. Supabase private Storage bucket migration now uses the same explicit MIME allowlist instead of broad wildcard `video/*, image/*, audio/*`.
   Commit: `a4db4e4e1c5f7f3462fdb886fd6c87a88d6f5c2d`

## Important rollout note
The edited 004 SQL is the tracked source for a migration already applied to the live project. Do not re-run migration 004 on production as a replay. The live bucket configuration must be changed through a new additive migration / reviewed dashboard change after confirming the current live policy and migration ledger. Current repo migration-source drift (live 010–015 plus grant patches not tracked) still blocks safe clean deploy. Android CI must be checked for the new client and SQL CI must be checked for the bucket change.

## One-batch 50-item release closure checklist
### Build / validation
1. Confirm Android CI run 346 status for MIME client commit.
2. Trigger and confirm Android CI after subsequent source commits.
3. Confirm server CI applies migrations in disposable PostgreSQL.
4. Confirm server package compiles.
5. Confirm all Android unit tests pass.
6. Confirm Android lint passes.
7. Confirm APK assemble succeeds.
8. Confirm APK archive check passes.
9. Confirm APK signature check passes.
10. Save final tested commit SHA and APK artifact/checksum.
### Migration / server integrity
11. Recover trusted SQL 010–015.
12. Recover owner-grant patch SQL.
13. Reconcile live ledger and repo migration source.
14. Consolidate canonical migration directory.
15. Label separate legacy Supabase migrations.
16. Produce schema drift report.
17. Verify RLS on every public table.
18. Verify policies for each user-owned table.
19. Verify service-role secret never exists in app source or APK.
20. Verify live storage allowlist matches app allowlist.
### Auth / account
21. Signup end-to-end.
22. Email confirmation end-to-end.
23. Login end-to-end.
24. Invalid-password safe response.
25. Refresh session.
26. Expired session response.
27. Logout and revocation.
28. Password reset flow.
29. Account/profile bootstrap.
30. Account suspension and access denial.
### Private media
31. Choose supported video and upload.
32. Choose supported photo and upload.
33. Choose supported audio and upload.
34. Reject generic/unsupported MIME.
35. Reject zero-byte file.
36. Reject over-100MB file.
37. Reject cross-account storage path.
38. Require rights checkbox.
39. Confirm private metadata row owner.
40. Confirm uploaded item remains private/pending.
### Online app workflows
41. Own media list reads real rows.
42. Connect/Disconnect API authorization.
43. BOOM insert/delete authorization.
44. BOOMER insert/delete authorization.
45. Comments API ownership.
46. Feed excludes private/pending content.
47. Creator Desk uses actual data only.
48. Reports/moderation are staff-restricted.
49. Monetization and public launch remain disabled until audited.
50. Real phone run and independent security review before public release.

## Honest current state
The app is still a private owner-test build. Code-level MIME hardening has been committed, but CI for the latest commits, live bucket change, Android real-device end-to-end testing, migration source parity, public publishing and full social/creator/admin features remain incomplete. Do not label as production-ready or hand out an unverified APK.
