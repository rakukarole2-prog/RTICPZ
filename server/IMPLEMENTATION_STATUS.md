# RTICPZ Server / Cloud Integration Status

## Verified against the connected Supabase project
- Project ref: `yoetvqnwgyzrbmhrsuen`; status reported `ACTIVE_HEALTHY`; region `ap-southeast-2`.
- The live project URL and publishable key match the Android `SupabaseConfig` source. Only a publishable client key is present in the Android app; never embed a service-role or secret key.
- The live migration history contains 15 applied entries: the initial legacy hardening/archive entries, canonical schema migrations 001–009, and live migrations 010–015.
- The Git repository currently tracks source SQL only through migration 009. The definitions for live migrations 010–015 are not present in the repository tree. This is migration-source drift and must be reconciled before treating Git as the reproducible source of truth.
- The live public schema includes the canonical RTICPZ tables and preserved legacy tables. The preserved legacy tables currently report zero rows.
- Supabase issue checks reported no warning-or-higher security or performance findings at the time of this check.
- Informational RLS findings report six tables with RLS enabled and no policies: `ad_campaigns`, `admin_roles`, `appeals`, `audit_log`, `moderation_actions`, and `user_sessions`. This is fail-closed (clients cannot access them), but it also means those workflows are intentionally unavailable until narrow owner/role policies or server-only access paths are implemented. Do not add broad authenticated policies.
- The Android private cloud screen uses encrypted Android preferences for session/configuration storage and supports owner-only auth, profile/settings sync, private media upload/list, Connect/Disconnect, and private BOOM/BOOMER testing. The app upload code and migration 004 both currently target the same private bucket ID `rticpz-private-media`; do not rename the bucket without a reviewed migration. The upload UI requires the user to confirm upload rights, but the app currently does not persist a `rights_confirmed` metadata field. These are limited owner-test functions, not a public platform.
- The private Storage bucket is not public. The Android upload path writes private objects and then inserts private metadata; orphan cleanup remains manual if metadata insertion fails.

## Current Android build evidence
- A previous Android CI attempt failed at Kotlin compilation because two `SupabaseConfig` declarations existed.
- The duplicate file at `app/src/main/java/com/rticpz/app/SupabaseConfig.kt` has been removed; the canonical declaration remains at `app/src/main/java/com/rticpz/SupabaseConfig.kt` with package `com.rticpz.app`.
- Android workflow run `51676403983` completed successfully: source/manifest baseline, Android lint, unit tests, dependency graph, APK build, APK archive validation, APK signature verification, and artifact upload all passed. The uploaded `RTICPZ-APK` artifact is present (1,830,810 bytes). This is the configured **debug** build; `app/build.gradle.kts` adds application ID suffix `.test` and version suffix `-test`, so it is a test-install package, not a production release. No physical-device installation, Play Protect clearance, or end-to-end Supabase test is implied.

## Not yet verified / not complete
- The repository does not yet contain source SQL for live migrations 010–015. Recover the exact definitions from a trusted migration source or reconstruct and review them from live schema before committing; do not invent migration contents.
- Full live end-to-end test (signup, email verification, login, profile/settings sync, upload, metadata, list, and cross-account read/write/storage denial) remains pending evidence.
- Supabase RLS and column grants are a starter private-test policy, not an independent security audit.
- Refresh-token rotation, server-side session revocation guarantees, account recovery/deletion/export, rate limiting, media scanning/moderation, transcoding, thumbnails, streaming and public feed/publishing remain incomplete.
- Online feed/search, public comments, public BOOM/BOOMER, public Connect discovery, push notifications, real creator analytics, moderation/admin runtime, advertising and creator monetization are not fully implemented.
- The Android app is not a complete RTICPZ social/video platform. APK CI passing proves only the checks configured in that workflow; it does not prove every feature works or that the app has been device-tested.
- No public launch, real users, ads, payouts or production claims until implementation, live tests, security review and device QA are complete.

## Safe next steps
1. Recover and check in the exact source for live migrations 010–015; do not replay them on the live database.
2. Keep the six no-policy tables fail-closed until their intended access model is implemented and tested.
3. Keep the passing debug CI artifact for controlled installation testing only; perform device install, Play Protect observation, and owner-only end-to-end checks before any wider distribution.
4. Run owner-only E2E and second-account isolation tests before enabling any public feature.
5. Never paste passwords, OTPs, service-role keys or database secrets into chat or source control.
