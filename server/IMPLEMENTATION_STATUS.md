# RTICPZ Server / Cloud Integration Status

## Code and CI foundation in repository
- PostgreSQL schema and private-test security migrations 001–010 are present: base schema, owner-test RLS, Auth bootstrap, private Storage bucket, explicit client column grants/pending-media guard, Auth verification sync, security-definer function hardening, and default-deny grants/policies.
- Ktor API now rejects oversized profile/settings/comment/reaction JSON request bodies before parsing (16 KiB, 16 KiB, 8 KiB and 2 KiB limits respectively).
- Android private cloud test screen: connection test, email signup/login, internal UUID mapping, own-profile/settings sync/read, file selection, private video/photo/audio upload up to 100 MB, and own-media list.
- Ktor server source, local Docker Compose, OpenAPI contract, server build workflow and Android APK build workflow.
- Latest verified server CI run before this update: 51473784201, job `build-server`, completed successfully. It compiled/packaged the server, applied migrations 001–010 to a CI database fixture, ran a two-account RLS isolation smoke test, checked core tables/security baseline and validated Compose syntax. This is CI-fixture evidence only; it does not deploy migrations or prove a live Supabase project works.
- Android CI has previously built and validated a Debug APK artifact. Latest Android Actions run before this update: 51474166554 completed successfully; re-check after this server change before using a new APK. An earlier successful run is not proof of the current source build.

## Not yet verified / not complete
- The repository does not prove that the owner's actual Supabase project has been provisioned, configured or migrated. Treat live setup as unverified until confirmed in the owner's dashboard and through the app.
- Full live end-to-end test (signup, email verification, login, profile/settings sync, upload, metadata, list, and cross-account read/write/storage denial) remains pending evidence.
- Supabase RLS and column grants are a starter private-test policy, not a security audit. CI tests do not replace live policy review.
- App token persistence is app-private preferences, not production-grade encrypted storage. Refresh-token rotation, server-side session revocation, recovery/deletion/export and rate limiting are incomplete.
- Uploaded media is private and pending; no server-side scanning/moderation, transcoding, thumbnails, streaming or public feed/publishing.
- Online feed/search, comments, BOOM/BOOMER reactions, Connect relationships, push notifications, real creator analytics, moderation/admin runtime, advertising and creator monetization are not fully implemented.
- The Android app is not a complete RTICPZ social/video platform. APK CI passing proves only the checks configured in that workflow; it does not prove every feature works or that the app has been device-tested.
- No public launch, real users, ads, payouts or production claims until implementation, live tests, security review and device QA are complete.

## Owner-only verification sequence
1. Confirm/create the Supabase Free project in the owner's account.
2. On a fresh project, apply migrations 001–010 in order, stopping on any SQL error.
3. Enter only project URL and publishable/anon client key in the app's Cloud Data private test screen.
4. Run the documented owner-only E2E test and cross-account read/write/storage denial checks.
5. Do not paste passwords, OTPs, service-role keys or database secrets into chat or source control.
