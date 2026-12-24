# RTICPZ Free Private Cloud Setup — Full owner test checklist

This repo contains cloud connection and private upload code, but a live cloud account is not provisioned by GitHub. Owner-only private testing, no public launch or monetization.

## One-time Supabase setup
1. Create/select a Supabase Free project in your own account. Choose a strong database password; keep it in your password manager. Do not paste it into ChatGPT or commit it.
2. On a fresh project, apply every migration in this exact order:
   - `server/db/migrations/001_initial_schema.sql`
   - `server/db/migrations/002_supabase_private_test_rls.sql`
   - `server/db/migrations/003_supabase_auth_user_bootstrap.sql`
   - `server/db/migrations/004_supabase_private_storage_bucket.sql`
   - `server/db/migrations/005_private_test_column_grants_and_pending_media.sql`
   - `server/db/migrations/006_auth_verification_status.sql`
   - `server/db/migrations/007_security_definer_function_hardening.sql`
   - `server/db/migrations/008_private_test_default_deny.sql`
   - `server/db/migrations/009_restrict_client_user_columns.sql`
   - `server/db/migrations/010_media_client_publish_guard.sql`
   Stop if any migration errors; do not continue with a partially applied schema. The CI fixture applies and tests 001–010 against a disposable PostgreSQL fixture; this does not deploy them to your project.
3. Supabase Auth: enable email/password for your own test account. If email confirmation is enabled, verify the message before login. Default mail sending can be rate-limit; do not disable verification just to bypass an error.
4. Supabase project Settings → API: copy Project URL and publishable key (legacy anon key also accepted). Only these client credentials go in the Android test screen. Never use service_role, database password or JWT signing secret in the app.
5. Build/install RTICPZ Android APK from a successful GitHub Actions artifact. In app More → Cloud Data — Private Server Test, enter URL + publishable/anon key and save.
6. Test in order: cloud connection → create account → confirm email if prompted → login → sync profile → read cloud profile → sync settings → select a non-sensitive small test file → private upload → list media.
7. In Supabase dashboard verify profile/settings rows, private bucket object and media metadata. Confirm the uploaded media remains private. With a separate test account, verify it cannot read or modify the first account's profile, settings, storage object or private media.
8. Keep a local backup. Free tier can pause, impose quotas, or change; video storage/transfer is limited. Delete test media and account when finished if no longer needed.

## Test-only caveats
- The app's token handling is simple app-private preferences, not production encrypted session management.
- Upload is direct to a private 100 MB bucket and creates pending media metadata. No processing, transcoding, thumbnails, playback feed, CDN or publishing.
- Migrations 002, 005, 007 and 008 form a starter owner-test security baseline. CI smoke tests are not a security certification; test policies against the exact live project and review them before relying on them.
- The Android app resolves the RTICPZ internal user UUID using the Auth UUID; account/profile bootstrap depends on migrations 003 and 006.
- No passwords, OTPs, service-role keys, database passwords, signing secrets or account recovery codes should be shared with the assistant.
