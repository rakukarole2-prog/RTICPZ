-- RTICPZ migration 009: tighten client-writable account fields after baseline migrations 002-008.
-- Supabase Auth remains the sole credential and verification authority.
BEGIN;
REVOKE SELECT, INSERT, UPDATE, DELETE ON TABLE public.users FROM anon, authenticated;
GRANT SELECT (id, auth_user_id) ON TABLE public.users TO authenticated;
GRANT UPDATE (email, phone_e164, username) ON TABLE public.users TO authenticated;
COMMIT;
