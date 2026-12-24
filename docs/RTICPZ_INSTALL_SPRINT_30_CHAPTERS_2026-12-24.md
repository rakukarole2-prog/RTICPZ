# RTICPZ 30-Chapter Install-Ready Sprint — 24 Dec 2026

## Code changes made in this sprint
- Reaction DELETE is now scoped to the authenticated internal account ID in the PostgREST query (commit 2a130e0; CI success).
- Upstream API response reads are capped to 12 KB to reduce memory-exhaustion risk (commit a454971; CI running at last check).
- Added a 64 KB request-body validation helper that rejects oversized declared or actual request payloads with HTTP 413 (commit ec69f65; CI running at last check). It is a helper only until route handlers are switched to it and tests prove it; do not claim it protects all endpoints yet.

## 30 install/release gates
1. Confirm Android project and Gradle wrapper build from clean checkout.
2. Build debug APK from current exact branch commit, not an older artifact.
3. Verify APK package ID and app version match RTICPZ.
4. Verify launcher icon and app name are embedded in APK.
5. Verify Android minimum/target SDK and permissions are reasonable.
6. Verify internet permission exists for cloud usage.
7. Confirm cleartext HTTP is disabled for production network config.
8. Confirm Supabase URL and publishable key are runtime config, not hardcoded secrets.
9. Confirm service-role key is never in Android assets/source.
10. Confirm app has a visible cloud-not-configured state, not fake data.
11. Confirm login/auth token storage uses platform-secure storage.
12. Confirm token refresh and expired-session handling.
13. Confirm backend validates Supabase token before protected calls.
14. Confirm backend maps auth subject to exactly one internal user.
15. Confirm profile edits are limited to allowed user-editable fields.
16. Confirm private media upload creates pending, unpublished rows.
17. Confirm media cannot be client-published by changing REST fields.
18. Confirm private storage bucket and signed access path.
19. Confirm feed only returns eligible public/ready content.
20. Confirm comment create/read obey media visibility and RLS.
21. Confirm BOOM/BOOMER types and uniqueness are enforced.
22. Confirm reaction delete targets only current user's reaction.
23. Confirm request bodies are actually bounded in every write route.
24. Confirm upstream response cap and safe error mapping.
25. Confirm upload size, MIME, extension and media processing validations.
26. Confirm crash-free navigation and empty/loading/error states.
27. Confirm install/update works on target Android phone without Play Protect warning bypass.
28. Confirm two test accounts cannot read/edit/delete each other's private data.
29. Confirm live cloud project migrations and policies are applied and verified.
30. Sign off only after exact APK is installed and smoke-tested on the owner's phone.

## Honest status
- Backend code has been changed in the branch; latest server CI runs are pending at document time.
- The 64 KB helper is not yet wired into all routes; integration is still required.
- No current-branch Android APK artifact or device installation is certified here.
- No live Supabase credentials/project were supplied or configured, and no live migration was applied.
- Do not install an older APK as if it contains these latest server fixes. APK is Android client; server security changes only take effect after server deployment.
- The app can only be called install-ready after current Android CI artifact build and device checks.
