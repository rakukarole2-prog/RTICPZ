-- RTICPZ: restrict authenticated user-row lookup to the identity mapping only.
-- Apply after migrations 001-008. RLS must continue to enforce auth_user_id = auth.uid().
BEGIN;

-- Migration 008 grants table-wide SELECT on users. That would also expose
-- email, phone_e164, password_hash, birth_date and verification timestamps
-- to the row owner. The Android cloud client only needs id/auth_user_id.
REVOKE SELECT ON TABLE public.users FROM authenticated;
GRANT SELECT (id, auth_user_id) ON TABLE public.users TO authenticated;

-- Keep username updates constrained as defined by migration 008.
GRANT UPDATE (username) ON TABLE public.users TO authenticated;

COMMIT;
