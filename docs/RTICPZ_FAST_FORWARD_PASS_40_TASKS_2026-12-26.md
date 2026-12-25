# RTICPZ Fast Forward Pass — 2026-12-26

## New server migration committed
- Added `server/db/migrations/017_private_storage_mime_allowlist.sql`
- Tightens the private `rticpz-private-media` bucket to an explicit MIME list and keeps it private, capped at 100 MiB.
- This is additive; do not replay old migration 004 against live.
- Commit: `7a3f907d420966a02bdaeba411b35717c704c3c1`
- Server CI run #84 has been triggered; wait for final result before saying migration is CI-verified.
- The live migration 017 has NOT been applied yet. It is tracked SQL only.

## Build checks observed
- Android run #346 for MIME client commit and server run #83 for preceding source were still in progress at last poll.
- Previous Android run #345 passed.
- Latest code is not yet release verified.

## 40 next tasks, consolidated
1. Poll Android #346 result.
2. Poll Server #83 result.
3. Poll Server #84 result.
4. Fix any failing CI checks.
5. Run Android lint.
6. Run Android unit tests.
7. Verify APK assembly.
8. Verify APK checksum/signature.
9. Recover live 010–015 SQL from trusted backup/source.
10. Recover owner-grant patch SQL.
11. Reconcile live migration ledger with repository.
12. Add CI migration-gap guard.
13. Add CI RLS policy coverage report.
14. Add Storage MIME and private-bucket assertions.
15. Confirm bucket migration 017 is safe in clean DB.
16. Review migration 017 against live bucket exact ID/config.
17. Apply 017 only after project migration history and safe deployment path are confirmed.
18. Verify service-role secret absent from APK.
19. Verify publishable key only in Android.
20. Signup real account.
21. Confirm email verification flow.
22. Login and persist session securely.
23. Refresh session.
24. Logout and revoke.
25. Password reset deep link.
26. Test own profile/settings REST access.
27. Test private upload with supported video.
28. Test private upload with photo.
29. Test private upload with audio.
30. Test unsupported MIME rejection.
31. Test over-limit and zero-byte file rejection.
32. Test cross-user storage access denied.
33. Test cross-user media metadata access denied.
34. Test own-media listing.
35. Test upload retry without duplicate metadata.
36. Test interrupted upload cleanup.
37. Complete real feed with visibility rules.
38. Complete Connect/Disconnect client UX.
39. Complete comments and BOOM/BOOMER client UX.
40. Final real-device security pass and APK release gate.

## Release status
New server allowlist migration is committed, not applied. Public feed/publishing, full social UX, creator/admin features, migration parity and phone-level E2E remain outstanding. Keep APK labeled private owner-test; do not claim production complete.
