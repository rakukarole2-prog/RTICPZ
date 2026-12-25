# RTICPZ Continued Work — Release Gate and 50-Task Batch (2026-12-26)

## Latest confirmed CI
- Android workflow run #345 for commit `214faee225a16067ed2a1165b797b1837a60778e`: completed SUCCESS.
- This verifies the current CI build/test/package path, not real-device auth, upload, publishing or public-feed functionality.
- Live Supabase RTICPZ remains ACTIVE_HEALTHY on PostgreSQL 17.
- Supabase security checks report no current issues in the completed scan. App-level authorization and abuse testing still required.

## Migration-source mismatch — must be resolved carefully
Live ledger includes 010–015 and two private media owner-grant patch entries. Repository currently has SQL 001–009 and 016 in `server/db/migrations`, plus a separate older `supabase/migrations/001–005` set.
Do not copy guessed SQL or replay live migrations. The missing migration bodies must be recovered from a trusted source, or the current live schema must be documented and a clean canonical baseline created after review. A fresh install is not reproducible from current tracked SQL.

## 50 next work items (priority order)
### Migration / clean install
1. Obtain trusted SQL source for live 010–015.
2. Obtain trusted source for owner-insert grant patch.
3. Obtain trusted source for 016 and confirm dependency ordering.
4. Identify the legacy live migration entries before 001.
5. Establish one canonical migration folder.
6. Mark old supabase/migrations as legacy or archive it after checking references.
7. Create a schema snapshot from live DB.
8. Compare snapshot to clean CI fixture schema.
9. Build a safe migration-history reconciliation report.
10. Require human review before any production migration repair.
### Auth / account lifecycle
11. Signup integration test using Supabase Auth.
12. Email verification success test.
13. Unverified login behavior test.
14. Invalid credential test with safe generic message.
15. Token refresh success test.
16. Expired refresh token test.
17. Logout removes local encrypted session.
18. Test app restart session restoration.
19. Test password reset request and deep-link behavior.
20. Test auth UID/internal RTICPZ user mapping.
### Media rights and upload
21. Confirm rights attestation visible and mandatory.
22. Test private bucket remains private.
23. Test authenticated upload succeeds only under user's UID folder.
24. Test cross-account storage insert denied.
25. Test media row owner mismatch rejected.
26. Test no-rights metadata insert denied.
27. Test accepted private media metadata insert.
28. Test upload cancellation and cleanup.
29. Test 100 MB limit and oversize error.
30. Test MIME allowlist and filename validation.
### Media lifecycle
31. Ensure all new uploads remain pending/private.
32. Confirm no public playback URL generated for pending items.
33. Implement controlled own-media listing and empty state.
34. Add reliable upload progress state.
35. Add retry for transient failures only.
36. Prevent duplicate metadata insert on retry.
37. Add delete/unpublish with object cleanup safeguards.
38. Add safe title/description validation.
39. Test offline/no-network behavior.
40. Test server response parsing and error display.
### Social / release
41. Complete Connect/Disconnect real endpoint and client flow.
42. Complete feed with only authorized visible media.
43. Complete comments create/list and ownership policy.
44. Complete BOOM/BOOMER client integration and duplicate guard.
45. Add block/report workflows and privacy.
46. Keep creator metrics hidden until real event collection exists.
47. Keep ads, payouts, gifts and public signup disabled during owner-test phase.
48. Add backup/restore and account export/deletion release gate.
49. Run Android + server CI and archive APK checksum.
50. Real phone test: signup, verify, login, upload private media, list own media, prove cross-account denial, logout.

## Current release statement
The latest Android CI passed. The Supabase project is healthy and security advisor scan currently clean. The app remains a private owner-test build: no claim of production readiness, public publishing, complete social networking, creator analytics or monetization. Migration source parity and physical-device end-to-end verification are still blockers.
