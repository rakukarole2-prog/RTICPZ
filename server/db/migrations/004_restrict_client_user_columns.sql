-- RTICPZ migration 004: restrict client access to account identity columns.
-- Apply after migrations 001-003. Supabase Auth owns credentials and verification state.
-- The Android owner-cloud client only needs id/auth_user_id to resolve its own profile row.
BEGIN;

REVOKE SELECT, INSERT, UPDATE, DELETE ON TABLE public.users FROM anon, authenticated;

-- A signed-in user may resolve only the internal ID mapped to their own Supabase Auth UID.
GRANT SELECT (id, auth_user_id) ON TABLE public.users TO authenticated;

-- Allow self-service edits only to ordinary contact/handle fields.
-- Account status, age/birth data, verification timestamps and deletion state remain server-managed.
GRANT UPDATE (email, phone_e164, username) ON TABLE public.users TO authenticated;

-- RLS policies from migration 002 continue to constrain rows to auth.uid().
-- No client INSERT or DELETE permission is granted on users.
COMMIT;
