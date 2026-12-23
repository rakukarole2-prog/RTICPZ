# RTICPZ Server / Cloud Integration Status

## Code and CI foundation now in repository
- PostgreSQL base schema (001), Supabase owner-test RLS (002), Auth user bootstrap (003), private Storage bucket (004), explicit client column grants and pending-media guard (005), Auth verification status synchronization (006).
- Android private cloud test screen: Supabase connection test, email signup/login, internal UUID mapping, own profile/settings sync/read, file selection, private video/photo/audio upload up to 100 MB, and own-media list.
- Ktor server source, local Docker Compose, OpenAPI contract, server build workflow and Android APK build workflow.
- CI Android APK build and APK archive/payload validation passed on commit 51b8a8e0ea8987eea365e6fa373b6fbbeb74f0ea: https://github.com/rakukarole2-prog/RTICPZ/actions/runs/51230623434
- Server CI previously passed for migrations 001 and server build at commit 53c4529d5d73d29eedc98ab97ea90ed89996de91: https://github.com/rakukarole2-prog/RTICPZ/actions/runs/51230589639
- Expanded all-migration server CI passed after correcting PostgreSQL array-slice syntax in test fixture at commit 1d32b29f050dd21fce7f302b51ca4087f2fdd5c9 (run 51230966370), and passed again on commit 393ec99422f07070de554cce934216e91d322723 (run 51231358049). Current Android APK CI also passed on commit 563e428352e2914d1c833cda9711a90a70db9f48 (run 51419061807). These are automated compile/test checks only; they do not prove a live Supabase E2E test or physical-device QA.

## Not yet live / not complete
- Supabase project is not provisioned or connected because the owner has not yet entered their own project URL/client key and applied migrations.
- Full live end-to-end test (signup, email verify, login, profile/settings sync, upload, metadata, list, cross-account privacy denial) remains pending.
- Supabase RLS and column grants are starter private-test policy, not a security audit. Test policies against a real project before relying on them.
- App token persistence is app-private preferences, not production-grade encrypted storage. Refresh token rotation, server-side session revoke, recovery/deletion/export and rate limiting are incomplete.
- Uploaded media is private and pending; no server-side scanning/moderation, transcoding, thumbnails, streaming, public feed/publish.
- Online feed/search, comments, BOOM/BOOMER reactions, Connect relationships, push notifications, real creator analytics, moderation/admin runtime, advertising and creator monetization are not fully implemented.
- The Android starter/demo app itself is not a complete RTICPZ social/video platform. APK CI passing only proves it compiles and packages; it does not mean every app feature works or that the app has been device-tested.
- No public launch, real users, ads, payouts, or production claims until implementation, real cloud tests, security review and device QA are complete.

## Owner action only when code CI is clean
1. Create/select a Supabase Free project in owner's own account.
2. Apply migrations 001 through 006 in order on a fresh project.
3. Enter only project URL and publishable/anon client key in the app's Cloud Data private test screen.
4. Run the documented private owner-only E2E test and cross-account denial check.
