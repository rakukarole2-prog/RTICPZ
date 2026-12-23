# Free private cloud database test — setup checklist

RTICPZ is currently an owner-only test project. This guide prepares a free-tier Supabase PostgreSQL/Auth project; it does not mean a cloud project has already been created or the Android app connected.

1. Create a Supabase account/project using its free plan, choose a strong database password and keep it private.
2. In SQL Editor, apply migration 001 only if the project is a fresh database with no RTICPZ tables.
3. Then apply migration 002 Supabase RLS policies. It references Supabase Auth's `auth.users` and is specifically for Supabase.
4. Enable email auth in Supabase Auth. For private testing, use your own account only. Configure email verification before enabling normal login.
5. In Android, use only the Supabase project URL and publishable/anon key. Never place database password, service-role key, JWT signing secret or storage admin key in the APK.
6. Test a single account: create account, verify, create profile/settings row, read/write only own data, and confirm a second test account cannot access private rows.
7. Use private storage buckets and restrictive policies for uploads. Do not upload personal videos until access rules and deletion have been verified.
8. Free plans can pause, limit storage/requests, or change terms. Keep a local backup and avoid important/irreplaceable data.

## Important
Migration 002 is a starter RLS policy set, not a security certification. Review it with automated cross-account tests before storing sensitive data or opening the app to others. Public user/feed features, media uploads, moderation, notifications, analytics and payments are not activated by these SQL files alone.
